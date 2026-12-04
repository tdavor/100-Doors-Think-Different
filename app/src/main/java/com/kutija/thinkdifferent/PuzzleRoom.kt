package com.kutija.thinkdifferent

import android.content.Context
import android.graphics.*
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.SystemClock
import android.view.MotionEvent
import android.view.View
import kotlin.math.*

/** A scalable, self-contained puzzle surface; coordinates are in logical room units. */
class PuzzleRoom(context: Context, private val puzzle: Puzzle, private val onSolved: () -> Unit) : View(context), SensorEventListener {
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val alternativeControls=MicrophonePreferences.useTouch(context)
    private val accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    private val level get() = puzzle.level
    private var start = SystemClock.uptimeMillis()
    private var lastTouch = start
    private var touching = false
    private var downX = 0f; private var downY = 0f
    private var signX = 0f; private var signY = 0f
    private var doorX = 0f; private var brightness = .10f
    private var draggingKey=false;private var keyX=180f;private var keyY=356f
    private fun keyOriginX()=if(level==15)273f else 180f
    private fun keyOriginY()=if(level==15)330f else if(level==13)352f else 356f
    private var dragSign = false; private var dragDoor = false; private var dragBrightness = false
    private var buttonCount = 0; private var redDown = false; private var greenDown = false
    private var scale = 1f; private var ox = 0f; private var oy = 0f
    private var lastShake = 0L; private var shakeHits = 0; private var upsideSince = 0L
    private val ink = Color.rgb(35, 52, 73); private val teal = Color.rgb(44, 155, 137)
    private val paper = Color.rgb(255, 247, 226); private val gold = Color.rgb(249, 193, 91)
    private val red = Color.rgb(225, 85, 91); private val white = Color.WHITE
    private var opened = false
    private var openedAt=0L
    init { isClickable = true; contentDescription = tr("Interactive puzzle room. Use hints for instructions.") }
    private fun finish(action: Action) {
        if (puzzle.act(action)) { sensorManager.unregisterListener(this);performHapticFeedback(android.view.HapticFeedbackConstants.VIRTUAL_KEY); onSolved() }
        if(level==13&&puzzle.revealed)sensorManager.unregisterListener(this)
        invalidate()
    }
    override fun onAttachedToWindow() { super.onAttachedToWindow(); start = SystemClock.uptimeMillis(); lastTouch = start; register() }
    override fun onDetachedFromWindow() { sensorManager.unregisterListener(this); super.onDetachedFromWindow() }
    override fun onWindowFocusChanged(hasWindowFocus: Boolean) {
        super.onWindowFocusChanged(hasWindowFocus)
        if (hasWindowFocus) { start = SystemClock.uptimeMillis(); lastTouch = start; register(); invalidate() }
        else { sensorManager.unregisterListener(this); upsideSince = 0L; shakeHits = 0; touching = false;draggingKey=false;invalidate() }
    }
    private fun register() { if (level in 12..13 && !puzzle.solved && !(level==13&&puzzle.revealed) && !alternativeControls && accelerometer != null) { sensorManager.unregisterListener(this); sensorManager.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_GAME) } }
    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
    override fun onSensorChanged(e: SensorEvent) {
        if (puzzle.solved || (level==13&&puzzle.revealed) || !hasWindowFocus()) return
        val (x,y,z) = e.values
        val now = SystemClock.uptimeMillis()
        if (level == 12) {
            val force = sqrt(x*x+y*y+z*z)
            if (force > 16.5f && now-lastShake > 110L) {
                shakeHits = if (now-lastShake < 1100L) shakeHits+1 else 1
                lastShake = now
                if (shakeHits >= 2) finish(Action.SHAKE)
            }
        }
        if (level == 13) {
            if (y < -7f && abs(x) < 5f) { if (upsideSince == 0L) upsideSince = now; if (now-upsideSince > 400L) finish(Action.ROTATE) }
            else upsideSince = 0L
        }
    }
    private fun box(c: Canvas, l: Float,t: Float,r: Float,b: Float,color: Int, radius: Float=12f) { p.color=color; p.style=Paint.Style.FILL; c.drawRoundRect(l,t,r,b,radius,radius,p) }
    private fun circle(c: Canvas,x:Float,y:Float,r:Float,color:Int) { p.color=color; p.style=Paint.Style.FILL; c.drawCircle(x,y,r,p) }
    private fun line(c:Canvas,x:Float,y:Float,a:Float,b:Float,color:Int,width:Float=3f) { p.color=color;p.strokeWidth=width;p.strokeCap=Paint.Cap.ROUND;c.drawLine(x,y,a,b,p) }
    private fun text(c:Canvas,s:String,x:Float,y:Float,size:Float=18f,color:Int=ink,bold:Boolean=true) { p.color=color;p.style=Paint.Style.FILL;p.textSize=size;p.typeface=if(bold) Typeface.create("sans-serif",Typeface.BOLD) else Typeface.create("sans-serif",Typeface.NORMAL);p.textAlign=Paint.Align.CENTER;c.drawText(tr(s),x,y,p) }
    private fun door(c:Canvas,x:Float=100f,y:Float=60f,w:Float=160f,h:Float=244f, open:Boolean=false, knob:Boolean=true) {
        val q=if(!open)0f else if(puzzle.solved){if(openedAt==0L)openedAt=SystemClock.uptimeMillis();((SystemClock.uptimeMillis()-openedAt)/380f).coerceIn(0f,1f)}else 1f
        FantasyArt.door(c,x,y,w,h,q,knob)
        if(puzzle.solved&&q<1f)postInvalidateOnAnimation()
    }
    private fun key(c:Canvas,x:Float=180f,y:Float=356f) { circle(c,x-25,y,17f,ink);circle(c,x-25,y,13f,gold);circle(c,x-25,y,6f,paper);box(c,x-13,y-5,x+30,y+5,ink,3f);box(c,x-12,y-3,x+28,y+3,gold,2f);box(c,x+9,y,x+15,y+12,gold,2f);box(c,x+22,y,x+28,y+11,gold,2f) }
    private fun button(c:Canvas,label:String,l:Float,t:Float,r:Float,b:Float,color:Int) { box(c,l,t+5,r,b+5,ink,16f);box(c,l,t,r,b,color,16f);text(c,label,(l+r)/2,(t+b)/2+6,19f,white) }
    private fun room(c:Canvas) { FantasyArt.room(c,360f,440f,315f/440f) }
    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        scale = min(width/360f,height/440f).coerceAtLeast(.01f); ox=(width-360*scale)/2; oy=(height-440*scale)/2
        canvas.save();canvas.translate(ox,oy);canvas.scale(scale,scale)
        canvas.clipRect(0f,0f,360f,440f); room(canvas)
        val now=SystemClock.uptimeMillis()
        opened = level==18 && (now-start).mod(4000L) in 2600L..3550L
        when(level) {
            8 -> { door(canvas,42f,44f,105f,146f); door(canvas,212f,44f,105f,146f);door(canvas,75f,222f,83f,117f);door(canvas,216f,245f,63f,90f) }
            9 -> { door(canvas,open=puzzle.solved,knob=false); circle(canvas,14f,422f,3f,Color.rgb(211,190,152)) }
            else -> door(canvas, x=100f+doorX, open=puzzle.solved || opened, knob=level!=4)
        }
        when(level) {
            1 -> Unit
            2,11 -> {
                if (!puzzle.revealed || dragSign) {
                    if(level==2) { box(canvas,81f+signX,323f+signY,279f+signX,389f+signY,ink,13f);text(canvas,"NOTHING HERE",180f+signX,363f+signY,18f,white) }
                    else button(canvas,"OPEN",103f+signX,326f+signY,257f+signX,383f+signY,red)
                }
            }
            3 -> text(canvas,"2580",180f,35f,22f)
            4 -> line(canvas,146f,343f,214f,343f,ink,3f)
            5 -> {button(canvas,"●",42f,342f,155f,399f,if(redDown) ink else red);button(canvas,"●",205f,342f,318f,399f,if(greenDown) ink else teal)}
            6 -> button(canvas,"DON'T PRESS",55f,340f,305f,401f,red)
            7 -> {box(canvas,0f,0f,360f,440f,Color.argb(((1-brightness)*240).toInt(),10,20,30),20f);box(canvas,39f,367f,321f,420f,ink,17f);text(canvas,"☀",63f,400f,20f,gold);line(canvas,92f,393f,294f,393f,white,5f);circle(canvas,92f+202f*brightness,393f,12f,gold)}
            12 -> { text(canvas,"STUCK!",180f,357f,22f,red); if(alternativeControls) button(canvas,"GENTLE SHAKE",50f,375f,310f,423f,teal) else if(accelerometer==null)text(canvas,"Check Settings",180f,405f,15f,ink) }
            13 -> if(!puzzle.revealed){canvas.save();canvas.rotate(180f,180f,352f);key(canvas,180f,352f);canvas.restore();if(alternativeControls) button(canvas,"TURN OVER",65f,378f,295f,425f,teal) else if(accelerometer==null)text(canvas,"Check Settings",180f,405f,15f,ink)}
            14 -> {text(canvas,"2 + 2 =",148f,365f,30f);text(canvas,"?",239f,365f,30f,red)}
            15 -> if(!draggingKey&&!puzzle.solved)text(canvas,"KEY",273f,322f,8f,ink)
            17 -> text(canvas,"_  _  _  _",180f,365f,22f)
            18 -> text(canvas,if(opened) "NOW!" else "WATCH CLOSELY",180f,369f,19f,if(opened) teal else ink)
            19 -> text(canvas,"→",180f,380f,65f,red)
            20 -> {button(canvas,"TAP  $buttonCount / 100",57f,335f,303f,390f,red);text(canvas,"SKIP",180f,421f,12f,Color.rgb(126,112,92))}
        }
        if(puzzle.keyAvailable){
            if(draggingKey)key(canvas,keyX,keyY)
            else if(level==15){canvas.save();canvas.scale(.26f,.26f,keyOriginX(),keyOriginY());key(canvas,keyOriginX(),keyOriginY());canvas.restore()}
            else key(canvas,keyOriginX(),keyOriginY())
        }
        canvas.restore()
        if (!puzzle.solved && hasWindowFocus() && level in listOf(10,18)) {
            if(level==10 && !touching && now-lastTouch>=10000L) post { if(!puzzle.solved && !touching && hasWindowFocus() && SystemClock.uptimeMillis()-lastTouch>=10000L) finish(Action.WAIT) }
            else if(level==18){
                // The reaction window changes at only two boundaries in each cycle.
                val phase=(now-start).mod(4000L)
                val next=when{phase<2600L->2600L;phase<3550L->3550L;else->6600L}
                postInvalidateDelayed((next-phase).coerceAtLeast(1L))
            }else if(level==10&&!touching){
                postInvalidateDelayed((10000L-(now-lastTouch)).coerceAtLeast(1L))
            } // Other rooms redraw only on interaction or a finite opening animation.
        }
    }
    private fun x(e:MotionEvent,i:Int=0)=(e.getX(i)-ox)/scale
    private fun y(e:MotionEvent,i:Int=0)=(e.getY(i)-oy)/scale
    private fun hit(x:Float,y:Float,l:Float,t:Float,r:Float,b:Float)=x in l..r && y in t..b
    override fun performClick():Boolean { super.performClick(); return true }
    override fun onTouchEvent(e:MotionEvent):Boolean {
        if(puzzle.solved) return true
        val x=x(e);val y=y(e)
        // A key must be picked up by a real drag and released near the lock. A tap never opens it.
        if(e.actionMasked==MotionEvent.ACTION_DOWN&&puzzle.keyAvailable&&KeyDragRules.near(x,y,keyOriginX(),keyOriginY(),if(level==15)24f else 49f)){
            parent?.requestDisallowInterceptTouchEvent(true);draggingKey=true;downX=x;downY=y;keyX=keyOriginX();keyY=keyOriginY();invalidate();return true
        }
        if(draggingKey){
            when(e.actionMasked){
                MotionEvent.ACTION_MOVE->{keyX=keyOriginX()+x-downX;keyY=keyOriginY()+y-downY}
                MotionEvent.ACTION_UP->{keyX=keyOriginX()+x-downX;keyY=keyOriginY()+y-downY;val ok=KeyDragRules.drop(keyOriginX(),keyOriginY(),keyX,keyY,100f+160f*.82f,60f+244f*.52f,39f,20f);draggingKey=false;parent?.requestDisallowInterceptTouchEvent(false);if(ok)finish(Action.KEY_DRAG)}
                MotionEvent.ACTION_CANCEL,MotionEvent.ACTION_POINTER_DOWN->{draggingKey=false;parent?.requestDisallowInterceptTouchEvent(false)}
            };invalidate();return true
        }
        if(level==10) { touching=e.actionMasked !in listOf(MotionEvent.ACTION_UP,MotionEvent.ACTION_CANCEL);lastTouch=SystemClock.uptimeMillis();invalidate();return true }
        if(level==5) {
            redDown=false;greenDown=false
            for(i in 0 until e.pointerCount) { if(e.actionMasked in listOf(MotionEvent.ACTION_UP,MotionEvent.ACTION_CANCEL) || (e.actionMasked==MotionEvent.ACTION_POINTER_UP && i==e.actionIndex)) continue; if(hit(x(e,i),y(e,i),42f,342f,155f,405f)) redDown=true;if(hit(x(e,i),y(e,i),205f,342f,318f,405f)) greenDown=true }
            if(redDown&&greenDown) finish(Action.BOTH); invalidate(); return true
        }
        when(e.actionMasked) {
            MotionEvent.ACTION_DOWN -> { downX=x;downY=y;dragSign=level in listOf(2,11)&&!puzzle.revealed&&hit(x,y,81f,323f,279f,393f);dragDoor=level==4&&hit(x,y,85f,45f,275f,315f);dragBrightness=level==7&&hit(x,y,77f,360f,322f,425f); if(dragBrightness) { brightness=((x-92)/202).coerceIn(0f,1f); if(brightness>=.93f) finish(Action.BRIGHT) };invalidate();return true }
            MotionEvent.ACTION_MOVE -> { if(dragSign) { signX=x-downX;signY=y-downY };if(dragDoor) doorX=(x-downX).coerceIn(0f,110f);if(dragBrightness) {brightness=((x-92)/202).coerceIn(0f,1f);if(brightness>=.93f) finish(Action.BRIGHT)};invalidate();return true }
            MotionEvent.ACTION_UP -> {
                val dx=x-downX;val dy=y-downY;val moved=hypot(dx,dy)>20f
                if(dragSign && hypot(dx,dy)>65f) finish(Action.MOVE_SIGN)
                else if(dragDoor && dx>70f) finish(Action.PULL)
                else if(level==19&&dx < -70f && abs(dx)>abs(dy)) finish(Action.LEFT)
                else if(!moved) {performClick(); when(level) {
                    6 -> if(hit(x,y,55f,340f,305f,406f)) finish(Action.RED)
                    9 -> if(hit(x,y,0f,385f,58f,440f)) finish(Action.CORNER)
                    12 -> if(alternativeControls&&hit(x,y,50f,375f,310f,425f)) finish(Action.SHAKE)
                    13 -> if(alternativeControls&&hit(x,y,65f,378f,295f,425f)) finish(Action.ROTATE)
                    14 -> if(hit(x,y,217f,333f,262f,380f)) finish(Action.QUESTION)
                    18 -> if((SystemClock.uptimeMillis()-start).mod(4000L) in 2600L..3550L && hit(x,y,92f,50f,268f,312f)) finish(Action.OPEN_DOOR)
                    20 -> if(hit(x,y,145f,400f,215f,440f)) finish(Action.SKIP) else if(hit(x,y,57f,335f,303f,395f)) buttonCount=(buttonCount+1).coerceAtMost(100)
                } }
                dragSign=false;dragDoor=false;dragBrightness=false;signX=0f;signY=0f;doorX=0f;invalidate();return true
            }
            MotionEvent.ACTION_CANCEL -> {dragSign=false;dragDoor=false;dragBrightness=false;signX=0f;signY=0f;doorX=0f;invalidate();return true}
        }
        return true
    }
}
