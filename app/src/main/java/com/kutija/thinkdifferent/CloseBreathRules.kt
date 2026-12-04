package com.kutija.thinkdifferent

import kotlin.math.*

data class WindFrame(val rms:Double,val low:Double,val high:Double,val periodicity:Double,val continuity:Double,val crest:Double,val lowRms:Double)
object CloseBreathRules {
    const val FRAME=1600
    const val RATE=16000
    const val CALIBRATION_FRAMES=8
    const val REQUIRED_FRAMES=15
    private val hann=DoubleArray(FRAME){i->.5-.5*cos(2*PI*i/(FRAME-1))}
    class Workspace {
        internal val x=DoubleArray(FRAME)
        internal val part=DoubleArray(5)
        internal val re=DoubleArray(2048)
        internal val im=DoubleArray(2048)
        internal val diff=DoubleArray(FRAME-1)
    }
    fun measure(samples:ShortArray):WindFrame=measure(samples,Workspace())
    fun measure(samples:ShortArray,work:Workspace,skipQuietPeriodicity:Boolean=false):WindFrame {
        require(samples.size>=FRAME)
        var mean=0.0
        for(i in 0 until FRAME)mean+=samples[i].toDouble()
        mean/=FRAME
        val x=work.x
        val part=work.part;part.fill(0.0)
        var power=0.0;var peak=0.0
        for(i in x.indices){val v=samples[i]-mean;x[i]=v;val e=v*v;power+=e;part[i/320]+=e;peak=max(peak,abs(v))}
        val rms=sqrt(power/FRAME)
        if(rms<1.0)return WindFrame(rms,0.0,0.0,1.0,0.0,0.0,0.0)
        // 2048-point radix-2 FFT with Hann window. Direct air turbulence strongly excites
        // low frequencies near the microphone, unlike distant acoustic speech and music.
        val re=work.re;val im=work.im;re.fill(0.0);im.fill(0.0)
        for(i in x.indices)re[i]=x[i]*hann[i]
        var j=0
        for(i in 1 until re.size){
            var bit=re.size shr 1
            while(j and bit !=0){j=j xor bit;bit=bit shr 1}
            j=j xor bit
            if(i<j){val t=re[i];re[i]=re[j];re[j]=t}
        }
        var len=2
        while(len<=re.size){
            val a=-2*PI/len;val wr=cos(a);val wi=sin(a)
            for(start in re.indices step len){
                var r=1.0;var s=0.0
                for(k in 0 until len/2){
                    val i=start+k;val h=i+len/2
                    val u=re[h]*r-im[h]*s;val v=re[h]*s+im[h]*r
                    re[h]=re[i]-u;im[h]=im[i]-v;re[i]+=u;im[i]+=v
                    val nr=r*wr-s*wi;s=r*wi+s*wr;r=nr
                }
            }
            len*=2
        }
        var low=0.0;var high=0.0;var total=0.0
        for(k in 3..1023){
            val hz=k*RATE.toDouble()/re.size
            val e=re[k]*re[k]+im[k]*im[k]
            total+=e
            if(hz<300)low+=e
            if(hz>=1800)high+=e
        }
        // Reject tonal / voiced sounds using normalized autocorrelation of the
        // first difference; this reduces correlation caused by broadband low-frequency drift.
        val lowRatio=low/max(total,1.0)
        val highRatio=high/max(total,1.0)
        val lowRms=rms*sqrt(lowRatio)
        val continuity=part.minOrNull()!!/max(part.maxOrNull()!!,1.0)
        val crest=peak/rms
        // These frames cannot pass qualifies() regardless of periodicity.
        // Keep all ambient-profile inputs exact, but avoid the costly correlation.
        if(skipQuietPeriodicity&&(rms<1800.0||lowRms<1400.0||lowRatio<.66||highRatio>.16||continuity<.13||crest>6.5))
            return WindFrame(rms,lowRatio,highRatio,1.0,continuity,crest,lowRms)
        val diff=work.diff
        for(i in diff.indices)diff[i]=x[i+1]-x[i]
        var periodic=0.0
        for(lag in 24..320){
            var xy=0.0;var a=0.0;var b=0.0
            for(i in 0 until diff.size-lag step 2){
                val v=diff[i];val w=diff[i+lag];xy+=v*w;a+=v*v;b+=w*w
            }
            if(a>0&&b>0)periodic=max(periodic,xy/sqrt(a*b))
        }
        return WindFrame(rms,lowRatio,highRatio,periodic,continuity,crest,lowRms)
    }
    fun qualifies(f:WindFrame,noiseRms:Double,noiseLow:Double):Boolean =
        f.rms>=max(1800.0,noiseRms*4.5)&&
        f.lowRms>=max(1400.0,noiseLow*5.0)&&
        f.low>=.66&&f.high<=.16&&f.periodicity<=.48&&f.continuity>=.13&&f.crest<=6.5

    /** Initial background profile, then only slow updates on non-wind frames.
     * A rejected frame breaks the continuous gesture; no accumulation of unrelated noise. */
    class Gate {
        private var frames=0
        private var ambient=0.0
        private var ambientLow=0.0
        var streak=0;private set
        val calibrating get()=frames<CALIBRATION_FRAMES
        fun accept(frame:WindFrame):Boolean{
            if(calibrating){
                ambient+=frame.rms/CALIBRATION_FRAMES
                ambientLow+=frame.lowRms/CALIBRATION_FRAMES
                frames++
                return false
            }
            val wind=qualifies(frame,ambient,ambientLow)
            if(wind)streak=(streak+1).coerceAtMost(REQUIRED_FRAMES)
            else{
                streak=0
                // Do not let a near-miss wind gust poison the ambient baseline.
                if(frame.rms<max(1800.0,ambient*3.0)){
                    ambient=(ambient*.985+frame.rms*.015).coerceAtMost(2200.0)
                    ambientLow=(ambientLow*.985+frame.lowRms*.015).coerceAtMost(1600.0)
                }
            }
            return wind
        }
        val progress get()=streak.toFloat()/REQUIRED_FRAMES
        val complete get()=streak>=REQUIRED_FRAMES
    }
}
