package com.kutija.thinkdifferent

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.*

@Composable fun ClockBoard(hour:Int,minute:Int,setHour:(Int)->Unit,setMinute:(Int)->Unit){
    val ink=Color(0xFF233449);val teal=Color(0xFF247E70)
    Canvas(Modifier.size(90.dp)){
        val c=Offset(size.width/2,size.height/2);val r=size.width*.45f
        drawCircle(ink,r,c,style=androidx.compose.ui.graphics.drawscope.Stroke(2.dp.toPx()))
        for(i in 0..11){val a=i*PI/6-PI/2;drawCircle(ink,2.dp.toPx(),Offset(c.x+cos(a).toFloat()*r*.87f,c.y+sin(a).toFloat()*r*.87f))}
        val a=hour*PI/6+(minute%12)*PI/72-PI/2;val b=minute*PI/6-PI/2
        drawLine(ink,c,Offset(c.x+cos(a).toFloat()*r*.55f,c.y+sin(a).toFloat()*r*.55f),4.dp.toPx(),StrokeCap.Round)
        drawLine(teal,c,Offset(c.x+cos(b).toFloat()*r*.82f,c.y+sin(b).toFloat()*r*.82f),3.dp.toPx(),StrokeCap.Round)
    }
    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceEvenly,verticalAlignment=Alignment.CenterVertically){TextButton(onClick={setHour(if(hour==1)12 else hour-1)}){LText("−")};LText("Hour $hour");TextButton(onClick={setHour(hour%12+1)}){LText("+")}}
    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceEvenly,verticalAlignment=Alignment.CenterVertically){TextButton(onClick={setMinute(if(minute==1)12 else minute-1)}){LText("−")};LText("Minute %02d".format((minute%12)*5));TextButton(onClick={setMinute(minute%12+1)}){LText("+")}}
}

@Composable fun LogicBoard(kind:String,n:Int,enabled:Boolean,onSuccess:()->Unit){
    val teal=Color(0xFF247E70);val ink=Color(0xFF233449);val gold=Color(0xFFFFC45C)
    var mask by remember(n,kind){mutableIntStateOf(EscapeLogic.lampStart(n))}
    var tiles by remember(n,kind){mutableStateOf(EscapeLogic.slidingStart(n))}
    var river by remember(n,kind){mutableIntStateOf(0)}
    var jug by remember(n,kind){mutableStateOf(0 to 0)}
    var path by remember(n,kind){mutableStateOf(listOf(0))}
    var warning by remember(n,kind){mutableStateOf("")}
    var complete by remember(n,kind){mutableStateOf(false)}
    fun finish(){if(!complete&&enabled){complete=true;onSuccess()}}
    Column(horizontalAlignment=Alignment.CenterHorizontally){
        when(kind){
            "lights"->{
                LText("A tap flips itself and its neighbours.",fontSize=13.sp)
                repeat(3){r->Row(horizontalArrangement=Arrangement.spacedBy(5.dp)){repeat(3){c->val i=r*3+c;val lit=(mask and (1 shl i))!=0
                    Box(Modifier.padding(vertical=3.dp).size(48.dp).background(if(lit)gold else ink,RoundedCornerShape(9.dp)).clickable(enabled=enabled&&!complete){mask=EscapeLogic.flip(mask,i);if(mask==0)finish()},contentAlignment=Alignment.Center){LText(if(lit)"ON" else "OFF",fontSize=11.sp,color=if(lit)ink else Color.White,fontWeight=FontWeight.Bold)}
                }}}
            }
            "slide"->{
                LText("Slide adjacent tiles into the empty space.",fontSize=13.sp)
                repeat(3){r->Row(horizontalArrangement=Arrangement.spacedBy(5.dp)){repeat(3){c->val i=r*3+c;val tile=tiles[i]
                    Box(Modifier.padding(vertical=3.dp).size(48.dp).background(if(tile==0)Color(0xFFCEB894) else teal,RoundedCornerShape(8.dp)).clickable(enabled=enabled&&!complete){tiles=EscapeLogic.slide(tiles,i);if(tiles==EscapeLogic.solvedTiles)finish()},contentAlignment=Alignment.Center){LText(if(tile==0)"" else tile.toString(),fontSize=22.sp,fontWeight=FontWeight.Bold,color=Color.White)}
                }}}
            }
            "route"->{
                val allowed=EscapeLogic.route(n).toSet()
                LText("Connect S to E through adjacent open tiles.",fontSize=13.sp)
                repeat(4){r->Row(horizontalArrangement=Arrangement.spacedBy(4.dp)){repeat(4){c->val i=r*4+c
                    Box(Modifier.padding(vertical=2.dp).size(39.dp).background(if(i in path)teal else if(i in allowed)Color(0xFFD8C6A7) else ink,RoundedCornerShape(5.dp)).clickable(enabled=enabled&&!complete){
                        if(i==path.lastOrNull())return@clickable
                        if(path.size>1&&i==path[path.lastIndex-1])path=path.dropLast(1)
                        else if(i in allowed&&i !in path&&EscapeLogic.adjacent(path.last(),i)){path=path+i;if(i==15)finish()}
                        else warning="Only adjacent open tiles can be joined."
                    },contentAlignment=Alignment.Center){LText(when(i){0->"S";15->"E";else->if(i in path)"•" else ""},fontWeight=FontWeight.Bold,color=Color.White)}
                }}}
            }
            "jug"->{
                LText("Leave exactly 4 L in the large jug.",fontSize=13.sp)
                Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceEvenly,verticalAlignment=Alignment.Bottom){
                    for((amount,capacity) in listOf(jug.first to 5,jug.second to 3)){
                        Column(horizontalAlignment=Alignment.CenterHorizontally){
                            Box(Modifier.width(64.dp).height((capacity*20).dp).background(Color(0xFFD8C6A7),RoundedCornerShape(8.dp)),contentAlignment=Alignment.BottomCenter){
                                if(amount>0)Box(Modifier.fillMaxWidth().fillMaxHeight(amount.toFloat()/capacity).background(teal,RoundedCornerShape(bottomStart=8.dp,bottomEnd=8.dp)))
                                LText("$amount L",fontWeight=FontWeight.Bold,color=if(amount>0)Color.White else ink,modifier=Modifier.align(Alignment.Center))
                            }
                            LText("$capacity L jug",fontSize=12.sp)
                        }
                    }
                }
                listOf("Fill 5 L","Fill 3 L","Empty 5 L","Empty 3 L","Pour 5 → 3","Pour 3 → 5").withIndex().chunked(2).forEach{row->
                    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(4.dp)){row.forEach{(i,name)->OutlinedButton(onClick={jug=EscapeLogic.jug(jug.first,jug.second,i);if(jug.first==4)finish()},enabled=enabled&&!complete,modifier=Modifier.weight(1f),contentPadding=PaddingValues(3.dp)){LText(name)}}}
                }
            }
            "river"->{
                val names=listOf("You","Wolf","Goat","Cabbage")
                Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(6.dp)){repeat(2){side->Column(Modifier.weight(1f).background(Color(0xFFD8C6A7),RoundedCornerShape(9.dp)).padding(8.dp)){LText(if(side==0)"NEAR BANK" else "FAR BANK",fontWeight=FontWeight.Bold,fontSize=11.sp);names.forEachIndexed{i,name->if(((river shr i) and 1)==side)LText(name,fontSize=13.sp)}}}}
                LText("Who travels with you?",fontSize=13.sp)
                names.withIndex().chunked(2).forEach{row->Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(4.dp)){row.forEach{(i,name)->OutlinedButton(onClick={val next=EscapeLogic.ferry(river,i);if(next==null)warning="Unsafe crossing or item on the other bank." else{river=next;warning="";if(river==15)finish()}},enabled=enabled&&!complete&&(i==0||((river shr i) and 1)==(river and 1)),modifier=Modifier.weight(1f),contentPadding=PaddingValues(3.dp)){LText(if(i==0)"Alone" else name)}}}}
            }
        }
        if(warning.isNotBlank())LText(warning,fontSize=11.sp,color=Color(0xFFB63D45))
        TextButton(onClick={mask=EscapeLogic.lampStart(n);tiles=EscapeLogic.slidingStart(n);river=0;jug=0 to 0;path=listOf(0);warning=""},enabled=enabled&&!complete){LText("Reset mechanism")}
    }
}
