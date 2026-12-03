package com.kutija.thinkdifferent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.*

@Composable fun MechanicalBoard(kind:String,n:Int,enabled:Boolean,onSuccess:()->Unit){
    val complete by rememberUpdatedState(onSuccess)
    if(kind=="wire"){
        val colors=listOf(Color(0xFFBC4B4B),Color(0xFF2878BC),Color(0xFF31835B),Color(0xFFB88C23))
        val order=remember(n){listOf(2,0,3,1).map{(it+n)%4}}
        var connected by remember(n){mutableStateOf(emptySet<Int>())}
        var active by remember(n){mutableIntStateOf(-1)}
        var pos by remember(n){mutableStateOf(Offset.Zero)}
        Canvas(Modifier.fillMaxWidth().height(170.dp).pointerInput(n,enabled){
            fun left(i:Int)=Offset(size.width*.12f,size.height*(.15f+.23f*i))
            fun right(i:Int)=Offset(size.width*.88f,size.height*(.15f+.23f*i))
            detectDragGestures(onDragStart={p->if(enabled){active=(0..3).firstOrNull{it !in connected&&(left(it)-p).getDistance()<size.height*.16f}?:-1;pos=p}},onDragCancel={active=-1},onDragEnd={
                if(active>=0){val i=active;if((right(order.indexOf(i))-pos).getDistance()<size.height*.17f){connected=connected+i;if(connected.size==4)complete()}};active=-1
            }){change,_->if(active>=0){change.consume();pos=change.position}}
        }){
            fun left(i:Int)=Offset(size.width*.12f,size.height*(.15f+.23f*i))
            fun right(i:Int)=Offset(size.width*.88f,size.height*(.15f+.23f*i))
            connected.forEach{i->drawLine(colors[i],left(i),right(order.indexOf(i)),7.dp.toPx(),StrokeCap.Round)}
            if(active>=0)drawLine(colors[active],left(active),pos,7.dp.toPx(),StrokeCap.Round)
            for(i in 0..3){drawCircle(colors[i],13.dp.toPx(),left(i));drawCircle(colors[order[i]],13.dp.toPx(),right(i))}
        }
    }else{
        val targets=remember(n){List(3){(n/20+it*3)%8}}
        var angles by remember(n){mutableStateOf(List(3){0})}
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(4.dp)){
            for(i in 0..2)Column(Modifier.weight(1f),horizontalAlignment=androidx.compose.ui.Alignment.CenterHorizontally){
                Canvas(Modifier.fillMaxWidth().height(85.dp)){
                    val c=Offset(size.width/2,size.height/2);val r=min(size.width,size.height)*.36f
                    drawCircle(Color(0xFF99652F),r,c)
                    for(t in 0..7){val a=t*PI/4;val p=Offset(c.x+cos(a).toFloat()*r,c.y+sin(a).toFloat()*r);drawCircle(Color(0xFFB58248),r*.23f,p)}
                    drawCircle(Color(0xFFEACB8B),r*.66f,c)
                    val a=angles[i]*PI/4;val b=targets[i]*PI/4
                    drawLine(Color(0xFF713A20),c,Offset(c.x+cos(a).toFloat()*r*.8f,c.y+sin(a).toFloat()*r*.8f),5.dp.toPx())
                    drawCircle(Color(0xFF168568),r*.13f,Offset(c.x+cos(b).toFloat()*r*1.22f,c.y+sin(b).toFloat()*r*1.22f))
                }
                FilledTonalButton(onClick={angles=angles.mapIndexed{j,v->if(j==i)(v+1)%8 else v};if(angles==targets)complete()},enabled=enabled,contentPadding=PaddingValues(3.dp)){LText("↻",fontSize=22.sp)}
            }
        }
    }
}
