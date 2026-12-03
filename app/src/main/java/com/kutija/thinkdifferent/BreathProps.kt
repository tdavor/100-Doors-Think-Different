package com.kutija.thinkdifferent

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import kotlin.math.*

/** Objects appear directly in the room. All movement follows measured breath, not a timer. */
fun DrawScope.drawBreathProp(prop:String,progress:Float,airflow:Float,turns:Float){
    val p=progress.coerceIn(0f,1f);val wind=airflow.coerceIn(0f,1f)
    val u=min(size.width/340f,size.height/200f)
    val cx=size.width*.50f;val cy=size.height*.78f
    val ink=Color(0xFF233449);val gold=Color(0xFFFFC45C);val teal=Color(0xFF247E70)
    when(prop){
        "DUST"->{
            val w=160f*u;val h=56f*u;val l=cx-w/2;val t=cy-h/2
            drawRoundRect(ink,Offset(l-3*u,t-3*u),Size(w+6*u,h+6*u),CornerRadius(7*u))
            drawRoundRect(Color(0xFFE9DBAE),Offset(l,t),Size(w,h),CornerRadius(4*u))
            // Engraved symbols underneath the opaque dust layer.
            for(i in 0..4){
                val x=l+(i+1)*w/6
                if(i%2==0){val tri=Path().apply{moveTo(x,t+13*u);lineTo(x-9*u,t+38*u);lineTo(x+9*u,t+38*u);close()};drawPath(tri,teal)}
                else drawCircle(teal,9*u,Offset(x,t+28*u))
            }
            drawRoundRect(Color(0xFF92765A),Offset(l,t),Size(w,h),CornerRadius(4*u),alpha=(1f-p).coerceIn(0f,1f)*.96f)
            // Deterministic dust specks and clouds travel sideways and upward.
            for(i in 0..65){
                val startX=l+((i*37)%157)*u;val startY=t+((i*19)%53)*u
                val q=(p*1.35f-(i%11)*.035f).coerceIn(0f,1f)
                val dir=if(i%2==0)1f else -1f
                val x=startX+dir*q*(55+(i%9)*11)*u+sin(turns*6f+i)*wind*5*u
                val y=startY-q*(20+(i%7)*7)*u
                drawCircle(if(i%3==0)Color(0xFF6E5744) else Color(0xFFC0A17A),(1.6f+(i%5)*.8f)*u,Offset(x,y),alpha=(1f-q)*.85f)
            }
        }
        "CANDLE"->{
            val base=cy+23*u;val top=base-52*u
            drawOval(Color(0xFF7C6850),Offset(cx-32*u,base-3*u),Size(64*u,10*u))
            drawRoundRect(Color(0xFFFFF8D9),Offset(cx-14*u,top),Size(28*u,52*u),CornerRadius(5*u))
            drawLine(Color(0xFFB5A47B),Offset(cx+9*u,top+8*u),Offset(cx+9*u,base-8*u),3*u,StrokeCap.Round)
            drawLine(ink,Offset(cx,top),Offset(cx,top-6*u),2.5f*u)
            val h=34*u*(1f-p);val bend=wind*18*u+sin(turns*8f)*wind*6*u
            if(h>1f){
                val flame=Path().apply{moveTo(cx,top-5*u);cubicTo(cx-19*u,top-14*u,cx+bend-9*u,top-5*u-h*.75f,cx+bend,top-5*u-h);cubicTo(cx+bend+13*u,top-5*u-h*.45f,cx+15*u,top-8*u,cx,top-5*u);close()}
                drawCircle(gold,20*u*(1f-p),Offset(cx+bend*.5f,top-5*u-h*.5f),alpha=.18f)
                drawPath(flame,Color(0xFFEF8533));drawOval(gold,Offset(cx-5*u+bend*.25f,top-6*u-h*.5f),Size(10*u,h*.5f))
            }
            if(p>.45f)for(i in 0..4){val a=((p-.45f)/.55f).coerceIn(0f,1f);drawCircle(Color(0xFF8C8980),(3+i)*u,Offset(cx+i*5*u,top-(12+i*9)*u),alpha=a*(1f-i*.13f)*.5f)}
        }
        "FAN"->{
            val center=Offset(cx,cy-12*u);val r=39*u
            drawRoundRect(ink,Offset(cx-52*u,cy+25*u),Size(104*u,12*u),CornerRadius(5*u))
            drawLine(ink,center,Offset(cx,cy+27*u),8*u,StrokeCap.Round)
            drawCircle(ink,r+5*u,center);drawCircle(Color(0xFFD9DDD2),r,center)
            rotate(turns*360f,center){
                for(i in 0..3)rotate(i*90f,center){
                    val blade=Path().apply{moveTo(center.x,center.y);quadraticBezierTo(center.x-26*u,center.y-11*u,center.x-7*u,center.y-34*u);quadraticBezierTo(center.x+25*u,center.y-35*u,center.x+12*u,center.y-10*u);close()}
                    drawPath(blade,teal)
                }
            }
            drawCircle(ink,8*u,center);drawCircle(gold,4*u,center)
            drawCircle(ink,r,center,style=Stroke(2*u))
            drawRoundRect(ink,Offset(cx+48*u,cy-37*u),Size(13*u,27*u),CornerRadius(3*u))
            drawRoundRect(if(p>.85f)teal else gold,Offset(cx+51*u,cy-34*u),Size(7*u,21*u*p),CornerRadius(2*u))
        }
    }
    if(wind>.05f){
        for(i in 0..5){
            val q=(turns*.7f+i*.17f)%1f;val x=size.width*(.08f+q*.82f);val y=cy-(15+i*8)*u
            drawLine(Color(0xFFFDFBF0),Offset(x,y),Offset(x+18*u,y-4*u),2*u,StrokeCap.Round,alpha=wind*.8f)
        }
    }
}
