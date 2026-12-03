package com.kutija.thinkdifferent
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import kotlin.math.min
@Composable fun DoorTileIcon(done:Boolean,available:Boolean,modifier:Modifier){
    Canvas(modifier.semantics{contentDescription=tr(if(done)"Open door" else "Locked door")}){
        val h=size.height*.93f;val w=min(size.width*.72f,h*.67f);val x=(size.width-w)/2;val y=(size.height-h)/2
        val frame=if(available||done)Color(0xFF233449) else Color(0xFF88857E)
        val door=if(available||done)Color(0xFF247E70) else Color(0xFFB6B1A8)
        val b=w*.07f
        drawRoundRect(frame,Offset(x,y),Size(w,h),CornerRadius(b*1.6f))
        drawRoundRect(if(done)Color(0xFFFFC45C) else door,Offset(x+b,y+b),Size(w-2*b,h-2*b),CornerRadius(b))
        val dw=if(done)w*.30f else w-2*b
        drawRoundRect(door,Offset(x+b,y+b),Size(dw,h-2*b),CornerRadius(b))
        if(!done){
            drawRoundRect(if(available)Color(0xFF54AE98) else Color(0xFFCFCAC1),Offset(x+w*.19f,y+h*.15f),Size(w*.62f,h*.26f),CornerRadius(b))
            drawRoundRect(if(available)Color(0xFF196B61) else Color(0xFFA29E96),Offset(x+w*.19f,y+h*.58f),Size(w*.62f,h*.26f),CornerRadius(b))
            drawCircle(if(available)Color(0xFFFFC45C) else frame,w*.075f,Offset(x+w*.78f,y+h*.50f))
            if(!available){val c=Offset(x+w*.5f,y+h*.5f);drawRoundRect(frame,Offset(c.x-w*.18f,c.y),Size(w*.36f,h*.19f),CornerRadius(b));drawArc(frame,180f,180f,false,Offset(c.x-w*.13f,c.y-h*.15f),Size(w*.26f,h*.24f),style=androidx.compose.ui.graphics.drawscope.Stroke(w*.07f))}
        }else{val c=Offset(x+w*.68f,y+h*.5f);drawLine(frame,Offset(c.x-w*.10f,c.y),Offset(c.x-w*.02f,c.y+h*.07f),w*.055f,StrokeCap.Round);drawLine(frame,Offset(c.x-w*.02f,c.y+h*.07f),Offset(c.x+w*.13f,c.y-h*.09f),w*.055f,StrokeCap.Round)}
    }
}
