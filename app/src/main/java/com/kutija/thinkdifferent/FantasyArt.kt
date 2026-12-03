package com.kutija.thinkdifferent

import android.graphics.Canvas as ACanvas
import android.graphics.Color as AColor
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.LinearGradient
import android.graphics.RadialGradient
import android.graphics.Shader
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import kotlin.math.*

/** Scalable warm illustrated art; door geometry is shared by every puzzle and the door grid. */
object FantasyArt {
    private fun rgb(r:Int,g:Int,b:Int)=AColor.rgb(r,g,b)
    private val dark=rgb(76,43,29)
    private val bronze=rgb(151,86,26)
    private val gold=rgb(255,201,57)
    private val pale=rgb(255,245,199)
    private val paint=Paint(Paint.ANTI_ALIAS_FLAG)
    private fun fill(color:Int){paint.shader=null;paint.style=Paint.Style.FILL;paint.color=color;paint.alpha=255}
    private fun rect(c:ACanvas,l:Float,t:Float,r:Float,b:Float,col:Int,round:Float=0f){fill(col);c.drawRoundRect(l,t,r,b,round,round,paint)}
    private fun circle(c:ACanvas,x:Float,y:Float,r:Float,col:Int){fill(col);c.drawCircle(x,y,r,paint)}
    private fun line(c:ACanvas,x:Float,y:Float,xx:Float,yy:Float,width:Float,col:Int){fill(col);paint.strokeWidth=width;paint.strokeCap=Paint.Cap.ROUND;c.drawLine(x,y,xx,yy,paint)}
    private fun arch(x:Float,y:Float,w:Float,h:Float):Path=Path().apply{
        val a=w*.48f
        moveTo(x,y+h);lineTo(x,y+a)
        cubicTo(x,y+a*.43f,x+w*.22f,y,x+w*.5f,y)
        cubicTo(x+w*.78f,y,x+w,y+a*.43f,x+w,y+a)
        lineTo(x+w,y+h);close()
    }
    fun door(c:ACanvas,x:Float,y:Float,w:Float,h:Float,opening:Float=0f,knob:Boolean=true,locked:Boolean=false,world:Int=0){
        val q=opening.coerceIn(0f,1f)
        val stone=listOf(rgb(220,190,151),rgb(222,185,112),rgb(129,158,174),rgb(174,151,204),rgb(89,133,165))[world.coerceIn(0,4)]
        val shade=listOf(rgb(198,163,125),rgb(171,126,69),rgb(77,106,126),rgb(112,91,157),rgb(47,76,120))[world.coerceIn(0,4)]
        val panelColor=listOf(rgb(186,112,59),rgb(193,145,67),rgb(101,154,176),rgb(133,83,166),rgb(57,163,189))[world.coerceIn(0,4)]
        val b=w*.105f
        c.save()
        val outer=arch(x-b,y-b,w+2*b,h+b)
        fill(rgb(97,68,51));c.drawPath(outer,paint)
        // Warm stone blocks following the arch and two pillars.
        val a=w*.5f
        val archRect=RectF(x-b*.5f,y-b*.5f,x+w+b*.5f,y+a*2+b*.5f)
        for(i in 0..6){
            fill(if(i%2==0)stone else shade)
            paint.style=Paint.Style.STROKE;paint.strokeWidth=b;paint.strokeCap=Paint.Cap.BUTT
            c.drawArc(archRect,180f+i*(180f/7f)+1.4f,180f/7f-2.8f,false,paint)
        }
        paint.style=Paint.Style.FILL
        for(side in 0..1)for(i in 0..4){
            val xx=if(side==0)x-b else x+w
            val top=y+a+(h-a)*i/5f
            rect(c,xx,top+b*.07f,xx+b,top+(h-a)/5f-b*.07f,if((side+i)%2==0)stone else shade,b*.14f)
        }
        val shape=arch(x,y,w,h)
        c.save();c.clipPath(shape)
        fill(dark)
        paint.shader=LinearGradient(x,y,x+w,y+h,intArrayOf(rgb(107,55,26),rgb(255,218,87),rgb(255,250,195)),null,Shader.TileMode.CLAMP)
        if(q<=.001f){paint.shader=null;paint.color=dark}
        c.drawPath(shape,paint);paint.shader=null
        if(q>0f){
            fill(AColor.WHITE);paint.shader=RadialGradient(x+w*.82f,y+h*.55f,w*.9f,intArrayOf(rgb(255,255,224),rgb(255,205,54),rgb(168,99,36)),null,Shader.TileMode.CLAMP)
            c.drawPath(shape,paint);paint.shader=null
            for(i in 0..4){val ray=Path().apply{moveTo(x+w*.88f,y+h*.5f);lineTo(x+w,y+h*(i*.23f));lineTo(x+w,y+h*(i*.23f+.09f));close()};fill(AColor.argb((q*100).toInt(),255,255,218));paint.alpha=(q*100).toInt();c.drawPath(ray,paint);paint.alpha=255}
        }
        // The door opens from its left hinge; the original knob coordinates are unchanged when closed.
        c.save();c.scale(1f-.76f*q,1f,x,y)
        val panel=arch(x+w*.018f,y+w*.018f,w*.964f,h-w*.018f)
        fill(dark);c.drawPath(panel,paint)
        c.save();c.clipPath(panel)
        for(i in 0..5){
            val xx=x+w*i/6f;val ww=w/6f
            fill(if(locked)rgb(136,114,92) else rgb(162+i%2*13,91+i%2*9,45+i%2*7))
            paint.shader=LinearGradient(xx,0f,xx+ww,0f,intArrayOf(rgb(104,54,30),if(locked)rgb(170,148,121) else panelColor,shade),null,Shader.TileMode.CLAMP)
            c.drawRect(xx,y,xx+ww-1f,h+y,paint);paint.shader=null
            line(c,xx+ww*.25f,y+w*.32f,xx+ww*.25f,y+h*.91f,w*.009f,rgb(202,131,75))
            line(c,xx+ww*.69f,y+w*.55f,xx+ww*.65f,y+h*.82f,w*.006f,rgb(116,64,34))
        }
        if(world>0){
            for(i in 0..3){
                val yy=y+h*(.25f+i*.17f)
                when(world){
                    1->{line(c,x+w*.24f,yy,x+w*.76f,yy,w*.018f,gold);circle(c,x+w*.5f,yy,w*.042f,gold)}
                    2->{rect(c,x+w*.18f,yy-w*.035f,x+w*.82f,yy+w*.035f,shade,w*.016f);for(j in 0..2)circle(c,x+w*(.25f+j*.25f),yy,w*.021f,pale)}
                    3->{val rune=Path().apply{moveTo(x+w*.5f,yy-w*.075f);lineTo(x+w*.62f,yy);lineTo(x+w*.5f,yy+w*.075f);lineTo(x+w*.38f,yy);close()};fill(pale);paint.style=Paint.Style.STROKE;paint.strokeWidth=w*.018f;c.drawPath(rune,paint);paint.style=Paint.Style.FILL}
                    4->{line(c,x+w*.2f,yy,x+w*.8f,yy,w*.023f,rgb(120,241,255));circle(c,x+w*.5f,yy,w*.027f,pale)}
                }
            }
        }
        fill(bronze);paint.style=Paint.Style.STROKE;paint.strokeWidth=w*.038f;c.drawPath(panel,paint);paint.style=Paint.Style.FILL
        rect(c,x+w*.04f,y+h*.88f,x+w*.96f,y+h*.975f,rgb(123,66,34),w*.02f)
        for(i in 0..4)circle(c,x+w*(.12f+.19f*i),y+h*.925f,w*.018f,gold)
        for(yy in listOf(y+h*.31f,y+h*.72f)){
            rect(c,x+w*.035f,yy-w*.08f,x+w*.15f,yy+w*.08f,bronze,w*.019f)
            rect(c,x+w*.045f,yy-w*.07f,x+w*.13f,yy+w*.06f,gold,w*.014f)
            circle(c,x+w*.087f,yy,w*.017f,bronze)
        }
        if(knob){
            val kx=x+w*.82f;val ky=y+h*.52f;val rad=w*.067f
            circle(c,kx,ky,rad*1.25f,dark);circle(c,kx,ky,rad,gold);circle(c,kx-rad*.19f,ky-rad*.23f,rad*.62f,pale)
            if(!locked){line(c,kx,ky,kx-w*.19f,ky,w*.039f,bronze);line(c,kx,ky-w*.008f,kx-w*.18f,ky-w*.008f,w*.026f,gold)}
            else{rect(c,kx-rad,ky-rad*.2f,kx+rad,ky+rad*1.3f,dark,rad*.3f);circle(c,kx,ky+rad*.35f,rad*.25f,pale)}
        }
        c.restore();c.restore();c.restore();c.restore()
    }
    fun room(c:ACanvas,width:Float,height:Float,floor:Float=.77f,world:Int=0){
        fill(pale);paint.shader=LinearGradient(0f,0f,0f,height,when(world){1->intArrayOf(rgb(255,230,161),rgb(228,186,115),rgb(176,126,65));2->intArrayOf(rgb(225,243,246),rgb(173,209,221),rgb(106,149,169));3->intArrayOf(rgb(239,221,255),rgb(190,163,224),rgb(124,92,168));4->intArrayOf(rgb(203,233,251),rgb(117,165,204),rgb(53,78,129));else->intArrayOf(rgb(255,237,196),rgb(248,215,166),rgb(221,174,128))},null,Shader.TileMode.CLAMP)
        c.drawRect(0f,0f,width,height,paint);paint.shader=null
        val fy=height*floor
        rect(c,0f,fy,width,height,when(world){1->rgb(190,145,90);2->rgb(130,159,176);3->rgb(137,113,168);4->rgb(75,107,153);else->rgb(206,168,132)})
        for(i in 0..6)line(c,width*i/6f,height,width*(.5f+(i-3)*.10f),fy,width*.004f,rgb(174,132,105))
        for(i in 0..3){val yy=fy+(height-fy)*(i/3f).pow(1.6f);line(c,0f,yy,width,yy,width*.003f,rgb(180,141,108))}
        // Side greenery stays out of interactive hit zones.
        for(side in 0..1){
            val sx=if(side==0)width*.045f else width*.955f
            if(world!=0){for(i in 0..5){val yy=height*(.13f+i*.095f);when(world){1->rect(c,sx-width*.035f,yy,sx+width*.035f,yy+height*.065f,rgb(162,116,66),width*.01f);2-> {line(c,sx,yy,sx,yy+height*.08f,width*.012f,rgb(50,101,122));circle(c,sx,yy,width*.018f,rgb(112,244,218))};3->sparkle(c,sx,yy,width*.027f);4-> {circle(c,sx,yy,width*.012f,rgb(180,245,255));line(c,sx,yy,sx+width*.035f,yy+height*.04f,width*.006f,rgb(114,197,245))}}};continue}
            for(i in 0..5){
                val yy=height*(.13f+i*.095f);val xx=sx+(if(side==0)1 else -1)*width*.015f*sin(i.toFloat()*1.7f)
                line(c,xx,yy,xx,yy+height*.09f,width*.008f,rgb(79,106,38))
                c.save();c.rotate(if((i+side)%2==0)38f else -38f,xx,yy)
                fill(if(i%2==0)rgb(113,153,49) else rgb(69,118,48))
                c.drawOval(xx-width*.042f,yy-height*.028f,xx+width*.042f,yy+height*.026f,paint);c.restore()
            }
        }
    }
    fun coin(c:ACanvas,x:Float,y:Float,r:Float,turn:Float=0f){
        c.save();c.translate(x,y);c.scale(max(.19f,abs(cos(turn))),1f)
        circle(c,0f,r*.12f,r,bronze);circle(c,0f,0f,r,gold);circle(c,0f,0f,r*.79f,pale);circle(c,0f,0f,r*.68f,rgb(246,173,27))
        val crown=Path().apply{moveTo(-r*.44f,-r*.24f);lineTo(-r*.18f,-r*.05f);lineTo(0f,-r*.39f);lineTo(r*.18f,-r*.05f);lineTo(r*.44f,-r*.24f);lineTo(r*.29f,r*.29f);lineTo(-r*.29f,r*.29f);close()}
        fill(pale);c.drawPath(crown,paint);c.restore()
    }
    fun sparkle(c:ACanvas,x:Float,y:Float,r:Float){
        val star=Path().apply{moveTo(x,y-r);lineTo(x+r*.16f,y-r*.16f);lineTo(x+r,y);lineTo(x+r*.16f,y+r*.16f);lineTo(x,y+r);lineTo(x-r*.16f,y+r*.16f);lineTo(x-r,y);lineTo(x-r*.16f,y-r*.16f);close()}
        fill(pale);c.drawPath(star,paint)
    }
    fun splash(c:ACanvas,w:Float,h:Float,progress:Float){
        room(c,w,h,.83f)
        val unit=min(w/360f,h/690f)
        val doorW=min(w*.64f,h*.34f);val doorH=min(h*.42f,doorW*1.5f)
        val dx=(w-doorW)/2;val dy=h*.76f-doorH
        val q=((progress-.59f)/.38f).coerceIn(0f,1f)
        door(c,dx,dy,doorW,doorH,q)
        val textPaint=Paint(Paint.ANTI_ALIAS_FLAG).apply{textAlign=Paint.Align.CENTER;typeface=android.graphics.Typeface.create("sans-serif-black",android.graphics.Typeface.BOLD)}
        fun title(value:String,y:Float,sz:Float,color:Int){
            textPaint.textSize=sz;textPaint.strokeJoin=Paint.Join.ROUND;textPaint.strokeWidth=sz*.12f;textPaint.style=Paint.Style.STROKE;textPaint.color=dark;c.drawText(value,w/2,y+unit*3,textPaint)
            textPaint.style=Paint.Style.FILL;textPaint.color=color;c.drawText(value,w/2,y,textPaint)
        }
        title("100",h*.17f,91*unit,gold);title("Doors",h*.255f,68*unit,pale)
        rect(c,w*.17f,h*.275f,w*.83f,h*.323f,bronze,10*unit)
        rect(c,w*.18f,h*.278f,w*.82f,h*.32f,pale,8*unit)
        textPaint.textSize=20*unit;textPaint.color=dark;c.drawText("Think Different",w/2,h*.308f,textPaint)
        for(i in 0..4){
            val t=(progress*1.6f-i*.10f).coerceIn(0f,1f)
            val direction=if(i%2==0)-1f else 1f
            val xx=w*(.5f+direction*(.12f+.055f*i)*t)
            val yy=h*(.84f-.23f*sin(t*PI).toFloat()+.016f*i)
            coin(c,xx,yy,(18f-i*.7f)*unit,t*9f+i)
            if(t in .15f.. .87f)sparkle(c,xx+18*unit,yy-15*unit,7*unit)
        }
        if(q>.05f)sparkle(c,dx+doorW*.89f,dy+doorH*.35f,(10+q*7)*unit)
    }
}

@Composable fun GoldCoinIcon(modifier:Modifier=Modifier.size(24.dp)){
    Canvas(modifier){FantasyArt.coin(drawContext.canvas.nativeCanvas,size.width*.5f,size.height*.47f,min(size.width,size.height)*.43f)}
}
@Composable fun CoinPill(balance:Int,onClick:()->Unit,modifier:Modifier=Modifier,highlight:Boolean=false){
    androidx.compose.material3.Surface(onClick=onClick,modifier=modifier,shape=androidx.compose.foundation.shape.RoundedCornerShape(24.dp),color=androidx.compose.ui.graphics.Color(if(highlight)0xFFFFDC7A else 0xFFFFE9AE),border=androidx.compose.foundation.BorderStroke(1.dp,androidx.compose.ui.graphics.Color(0xFFD49D3C))){
        Row(Modifier.padding(horizontal=9.dp,vertical=5.dp),verticalAlignment=androidx.compose.ui.Alignment.CenterVertically){GoldCoinIcon(Modifier.size(22.dp));Spacer(Modifier.width(5.dp));LText(balance.toString(),fontWeight=androidx.compose.ui.text.font.FontWeight.Black,color=androidx.compose.ui.graphics.Color(0xFF65391F))}
    }
}

@Composable fun RewardFlight(progress:Float,origin:Offset,target:Offset,modifier:Modifier=Modifier){
    if(progress<=0f||progress>=1f)return
    Canvas(modifier){
        val c=drawContext.canvas.nativeCanvas
        val t=progress.coerceIn(0f,1f)
        // Several visual sparks/coins converge, but the economy awards exactly ONE coin.
        for(i in 0..3){
            val q=((t-i*.045f)/.84f).coerceIn(0f,1f)
            if(t<i*.045f)continue
            val a=(q*q*(3f-2f*q))
            val spread=(i-1.5f)*size.width*.15f*sin(q*PI).toFloat()
            val x=origin.x+(target.x-origin.x)*a+spread
            val y=origin.y+(target.y-origin.y)*a-size.height*.17f*sin(q*PI).toFloat()
            val radius=(15f-5f*q).dp.toPx()
            FantasyArt.coin(c,x,y,radius,q*12f+i)
            if(q in .15f.. .9f)FantasyArt.sparkle(c,x-radius,y-radius,5.dp.toPx())
        }
        if(t>.8f){val r=sin(((t-.8f)/.2f)*PI).toFloat()*21.dp.toPx();if(r>0)FantasyArt.sparkle(c,target.x,target.y,r)}
    }
}
