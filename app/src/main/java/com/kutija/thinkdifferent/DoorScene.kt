package com.kutija.thinkdifferent

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import kotlin.math.hypot
import kotlin.math.min

/** One vector room: the drawn lock is also the key's actual drop target. */
@Composable fun DoorScene(solved:Boolean,hasKey:Boolean,modifier:Modifier,paperProgress:Float?=null,breathProp:String?=null,breathProgress:Float=0f,airflow:Float=0f,turns:Float=0f,onKey:()->Unit={}){
    val done by rememberUpdatedState(onKey)
    var keyPosition by remember(hasKey){mutableStateOf<Offset?>(null)}
    val density=LocalDensity.current.density
    val interaction=if(hasKey&&!solved) Modifier.pointerInput(hasKey,solved){
        var grabbing=false
        detectDragGestures(onDragStart={p->
            val start=Offset(size.width*.5f,size.height*.84f)
            grabbing=hypot(p.x-start.x,p.y-start.y)<44*density
            if(grabbing)keyPosition=start
        },onDragCancel={grabbing=false;keyPosition=null},onDragEnd={
            val pos=keyPosition
            val h=size.height*.68f;val w=min(size.width*.42f,h*.63f);val x=(size.width-w)/2
            val lock=Offset(x+w*.82f,size.height*.09f+h*.52f)
            if(grabbing&&pos!=null&&hypot(pos.x-lock.x,pos.y-lock.y)<38*density)done()
            grabbing=false;keyPosition=null
        }){change,amount->if(grabbing){change.consume();val at=keyPosition?:Offset.Zero;keyPosition=at+amount}}
    }else Modifier
    Canvas(modifier.then(interaction).semantics{contentDescription=tr(if(solved)"Open door" else if(hasKey)"Locked door and key in inventory tray" else "Locked door")}){
        val ink=Color(0xFF233449);val gold=Color(0xFFFFC45C);val teal=Color(0xFF247E70)
        drawRoundRect(Color(0xFFF7E9CD),cornerRadius=CornerRadius(15.dp.toPx()))
        drawRect(Color(0xFFDCC49D),Offset(0f,size.height*.77f),Size(size.width,size.height*.23f))
        val h=size.height*.68f;val w=min(size.width*.42f,h*.63f);val x=(size.width-w)/2;val y=size.height*.09f;val b=6.dp.toPx()
        drawRoundRect(ink,Offset(x-b,y-b),Size(w+2*b,h+2*b),CornerRadius(10.dp.toPx()))
        drawRoundRect(if(solved)gold else teal,Offset(x,y),Size(w,h),CornerRadius(5.dp.toPx()))
        if(solved)drawRoundRect(teal,Offset(x,y),Size(w*.3f,h),CornerRadius(5.dp.toPx()))
        else{
            drawRoundRect(Color(0xFF55AB98),Offset(x+w*.11f,y+h*.09f),Size(w*.78f,h*.33f),CornerRadius(4.dp.toPx()))
            drawRoundRect(Color(0xFF1E6A62),Offset(x+w*.11f,y+h*.60f),Size(w*.78f,h*.31f),CornerRadius(4.dp.toPx()))
            val lock=Offset(x+w*.82f,y+h*.52f)
            drawCircle(gold,8.dp.toPx(),lock);drawCircle(ink,2.4.dp.toPx(),lock)
        }
        // Wall shelves and lamps establish a real room, not a font glyph.
        for(side in listOf(.13f,.87f)){
            val px=size.width*side
            drawRoundRect(ink,Offset(px-16.dp.toPx(),size.height*.32f),Size(32.dp.toPx(),5.dp.toPx()),CornerRadius(2.dp.toPx()))
            drawCircle(gold,8.dp.toPx(),Offset(px,size.height*.25f))
        }
        if(breathProp!=null&&breathProp!="PAPER"&&!solved){drawBreathProp(breathProp,breathProgress,airflow,turns)}
        if(paperProgress!=null&&!solved){
            // Distinct cream sheets with folded corners, ink lines and shadows.
            val q=paperProgress.coerceIn(0f,1f)
            val u=1.dp.toPx()
            val pw=min(size.width*.23f,76*u);val ph=pw*.69f
            for(i in 0..5){
                val spread=(i-2.5f)*pw*.31f
                val direction=if(i%2==0)-1f else 1f
                val motion=(q*1.35f-i*.065f).coerceIn(0f,1f)
                val x0=size.width*.50f+spread+direction*motion*size.width*.74f
                val y0=size.height*.85f+(i%3-1)*ph*.23f-motion*size.height*.25f
                val alpha=(1f-motion*.70f).coerceIn(0f,1f)
                rotate((i-2.5f)*12f+direction*motion*90f,Offset(x0,y0)){
                    val left=x0-pw/2;val top=y0-ph/2;val right=left+pw;val bottom=top+ph;val fold=pw*.20f
                    val path=Path().apply{moveTo(left,top);lineTo(right-fold,top);lineTo(right,top+fold);lineTo(right,bottom);lineTo(left,bottom);close()}
                    drawRoundRect(Color(0xFF80684B),Offset(left+2*u,top+3*u),Size(pw,ph),CornerRadius(3*u),alpha=alpha*.32f)
                    drawPath(path,Color(0xFFFFFEF5),alpha=alpha)
                    drawPath(path,Color(0xFF9A8B70),alpha=alpha,style=Stroke(1.1f*u))
                    val corner=Path().apply{moveTo(right-fold,top);lineTo(right-fold,top+fold);lineTo(right,top+fold);close()}
                    drawPath(corner,Color(0xFFD8CCB4),alpha=alpha)
                    for(line in 1..3)drawLine(Color(0xFF9BA49E),Offset(left+pw*.14f,top+ph*(.19f+line*.16f)),Offset(right-pw*(if(line==3).38f else .18f),top+ph*(.19f+line*.16f)),1.5f*u,alpha=alpha)
                }
            }
        }
        if(hasKey&&!solved){
            val pos=keyPosition?:Offset(size.width*.5f,size.height*.84f)
            val u=1.dp.toPx()
            drawRoundRect(Color(0xFFAB916C),Offset(size.width*.31f,size.height*.77f),Size(size.width*.38f,size.height*.20f),CornerRadius(7*u))
            drawCircle(ink,13*u,Offset(pos.x-14*u,pos.y));drawCircle(gold,10*u,Offset(pos.x-14*u,pos.y));drawCircle(ink,4*u,Offset(pos.x-14*u,pos.y))
            drawLine(ink,Offset(pos.x-4*u,pos.y),Offset(pos.x+25*u,pos.y),8*u,StrokeCap.Round)
            drawLine(gold,Offset(pos.x-4*u,pos.y),Offset(pos.x+25*u,pos.y),5*u,StrokeCap.Round)
            drawLine(gold,Offset(pos.x+19*u,pos.y),Offset(pos.x+19*u,pos.y+9*u),5*u,StrokeCap.Round)
        }
    }
}
