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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import kotlin.math.hypot
import kotlin.math.min

/** One vector room: the drawn lock is also the key's actual drop target. */
@Composable fun DoorScene(solved:Boolean,hasKey:Boolean,modifier:Modifier,onKey:()->Unit={}){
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
