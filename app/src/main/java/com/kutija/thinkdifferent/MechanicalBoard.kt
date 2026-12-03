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
        val puzzle=remember(n){AdvancedLogic.gears(n)}
        var angles by remember(n){mutableStateOf(puzzle.start)}
        var history by remember(n){mutableStateOf(emptyList<List<Int>>())}
        var done by remember(n){mutableStateOf(false)}
        val active=enabled&&!done&&history.size<puzzle.budget
        fun turn(i:Int,direction:Int){
            if(!active)return
            history=history+listOf(angles)
            angles=AdvancedLogic.rotate(angles,i,direction)
            if(angles==puzzle.target){done=true;complete()}
        }
        LText("Linked gears turn neighbouring gears in the opposite direction.",fontSize=13.sp)
        LText("Align every pointer with its mark before the move limit.",fontSize=12.sp)
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween){
            LText(tr("Moves")+": "+history.size+" / "+puzzle.budget,fontSize=14.sp)
            LText("${angles.indices.count{angles[it]==puzzle.target[it]}} / ${angles.size}",fontSize=14.sp)
        }
        Canvas(Modifier.fillMaxWidth().height(116.dp)){
            val cell=size.width/angles.size
            val radius=min(cell*.37f,size.height*.32f)
            val cy=size.height*.51f
            for(i in 0 until angles.lastIndex){
                val x=(i+.5f)*cell
                drawLine(Color(0xFF805329),Offset(x+radius,cy),Offset(x+cell-radius,cy),5.dp.toPx(),StrokeCap.Round)
            }
            for(i in angles.indices){
                val c=Offset((i+.5f)*cell,cy);val r=radius
                val matched=angles[i]==puzzle.target[i]
                val rotation=angles[i]*PI/4
                drawCircle(if(matched)Color(0xFF39835D) else Color(0xFF99652F),r,c)
                for(t in 0..7){
                    val a=t*PI/4+rotation;val point=Offset(c.x+cos(a).toFloat()*r,c.y+sin(a).toFloat()*r)
                    drawCircle(Color(0xFFB58248),r*.22f,point)
                }
                drawCircle(Color(0xFFEACB8B),r*.64f,c)
                val a=rotation-PI/2;val b=puzzle.target[i]*PI/4-PI/2
                drawLine(Color(0xFF713A20),c,Offset(c.x+cos(a).toFloat()*r*.81f,c.y+sin(a).toFloat()*r*.81f),4.dp.toPx(),StrokeCap.Round)
                drawCircle(Color(0xFF168568),r*.13f,Offset(c.x+cos(b).toFloat()*r*1.35f,c.y+sin(b).toFloat()*r*1.35f))
                if(matched)drawCircle(Color(0xFF168568),r*.15f,c)
            }
        }
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(3.dp)){
            for(i in angles.indices)Column(Modifier.weight(1f),horizontalAlignment=androidx.compose.ui.Alignment.CenterHorizontally){
                LText(('A'+i).toString(),fontSize=12.sp)
                FilledTonalButton(onClick={turn(i,1)},enabled=active,modifier=Modifier.fillMaxWidth(),contentPadding=PaddingValues(2.dp)){LText("↻",fontSize=23.sp)}
                OutlinedButton(onClick={turn(i,-1)},enabled=active,modifier=Modifier.fillMaxWidth(),contentPadding=PaddingValues(2.dp)){LText("↺",fontSize=23.sp)}
            }
        }
        if(!done&&history.size>=puzzle.budget)LText("Move limit reached. Undo or reset.",fontSize=12.sp,color=Color(0xFFB63D45))
        Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){
            TextButton(onClick={angles=history.last();history=history.dropLast(1)},enabled=enabled&&!done&&history.isNotEmpty()){LText("Undo")}
            TextButton(onClick={angles=puzzle.start;history=emptyList()},enabled=enabled&&!done){LText("Reset mechanism")}
        }
    }
}
