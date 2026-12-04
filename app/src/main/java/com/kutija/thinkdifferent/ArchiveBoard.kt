package com.kutija.thinkdifferent

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable fun ArchiveBoard(n:Int,enabled:Boolean,onSuccess:()->Unit){
    val p=remember(n){ArchiveRules.spec(n)}
    val completed by rememberUpdatedState(onSuccess)
    var state by remember(n){mutableStateOf(p.initial)}
    var history by remember(n){mutableStateOf(emptyList<List<Int>>())}
    var error by remember(n){mutableStateOf("")}
    var done by remember(n){mutableStateOf(false)}
    val sv=GameLanguage.swedish
    val active=enabled&&!done
    fun act(a:Int){
        if(!active||done||a !in p.tiles(state).indices)return
        val next=p.move(state,a)
        if(next==state){if(n!=34)error="That move is not available.";return}
        history=history+listOf(state);state=next;error=""
        if(p.won(state)){done=true;completed()}else if(p.initial==listOf(-1))error="Not quite. Try another."
    }
    Column(Modifier.fillMaxWidth(),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(8.dp)){
        Text(p.instruction.get(sv),fontSize=14.sp,textAlign=TextAlign.Center,color=Color(0xFF51321F))
        val status=p.status(state,sv)
        if(status.isNotBlank())Surface(color=Color(0xFF51321F),shape=RoundedCornerShape(11.dp),modifier=Modifier.fillMaxWidth()){
            Text(status,modifier=Modifier.padding(12.dp),fontFamily=FontFamily.Monospace,fontSize=if(status.length>180)13.sp else if(status.length>90)15.sp else 20.sp,color=Color(0xFFFFE6B1),textAlign=TextAlign.Center,lineHeight=if(status.length>180)19.sp else 24.sp)
        }
        val tiles=p.tiles(state)
        if(n==53){
            SkylineBoard(state,active,::act)
        }else if(n==34){
            // Tap or rub across the soot-covered surface. The same validated state
            // transition is used by both gestures; no additional sensor permission.
            Column(Modifier.fillMaxWidth().pointerInput(n,active){
                detectDragGestures(onDragStart={pos->if(active){val col=(pos.x/(size.width/3f)).toInt();val row=(pos.y/(size.height/3f)).toInt();if(col in 0..2&&row in 0..2)act(row*3+col)}}){change,_->if(active){val col=(change.position.x/(size.width/3f)).toInt();val row=(change.position.y/(size.height/3f)).toInt();if(col in 0..2&&row in 0..2){change.consume();act(row*3+col)}}}
            },verticalArrangement=Arrangement.spacedBy(3.dp)){
                tiles.chunked(3).forEachIndexed{row,labels->Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(3.dp)){
                    labels.forEachIndexed{col,label->Box(Modifier.weight(1f).height(62.dp).background(if(state[row*3+col]==1)Color(0xFFEACD96)else Color(0xFF3B332C),RoundedCornerShape(5.dp)).clickable(enabled=active,role=Role.Button){act(row*3+col)},contentAlignment=Alignment.Center){Text(label,fontSize=26.sp,color=if(state[row*3+col]==1)Color(0xFF684223)else Color(0xFF76685D))}}
                }}
            }
        }else{
            val columns=if(p.columns==7&&n==72)4 else p.columns
            tiles.chunked(columns).forEachIndexed{row,labels->
                Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(4.dp)){
                    labels.forEachIndexed{col,label->
                        val selected=label.startsWith("★")||label.startsWith("✓")||label=="■"||label=="⚑"
                        val background=if(selected)Color(0xFF247E70) else Color(0xFFE9D5AE)
                        Box(Modifier.weight(1f).heightIn(min=48.dp).background(background,RoundedCornerShape(7.dp)).border(1.dp,Color(0xFFB88C58),RoundedCornerShape(7.dp)).clickable(enabled=active,role=Role.Button){act(row*columns+col)}.padding(horizontal=3.dp,vertical=8.dp),contentAlignment=Alignment.Center){
                            Text(label,fontSize=if(columns>=5)16.sp else if(label.length>18)12.sp else if(label.length>8)14.sp else 20.sp,color=if(selected)Color.White else Color(0xFF51321F),textAlign=TextAlign.Center,fontWeight=FontWeight.Bold)
                        }
                    }
                    repeat(columns-labels.size){Spacer(Modifier.weight(1f))}
                }
            }
        }
        if(error.isNotBlank())LText(error,fontSize=12.sp,color=Color(0xFFAD493C))
        Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){
            TextButton(onClick={state=history.last();history=history.dropLast(1);error=""},enabled=active&&history.isNotEmpty()){LText("Undo")}
            TextButton(onClick={state=p.initial;history=emptyList();error=""},enabled=active){LText("Reset mechanism")}
        }
    }
}

@Composable private fun SkylineBoard(state:List<Int>,active:Boolean,onTap:(Int)->Unit){
    val ink=Color(0xFF51321F)
    val bronze=Color(0xFFB88C58)
    val cream=Color(0xFFE9D5AE)
    val good=Color(0xFF247E70)
    val actualColumns=listOf(maxOf(state[0],state[2]),maxOf(state[1],state[3]))
    val actualRows=listOf(maxOf(state[0],state[1]),maxOf(state[2],state[3]))
    Column(Modifier.fillMaxWidth(),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(4.dp)){
        LText("Column maxima",fontSize=12.sp,color=ink,fontWeight=FontWeight.Bold)
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(5.dp),verticalAlignment=Alignment.CenterVertically){
            Spacer(Modifier.width(42.dp))
            for(c in 0..1)Surface(modifier=Modifier.weight(1f),shape=RoundedCornerShape(6.dp),color=if(actualColumns[c]==ArchiveRules.skylineColumns[c])good else ink){
                Text("↓  "+ArchiveRules.skylineColumns[c],modifier=Modifier.padding(5.dp),color=Color.White,textAlign=TextAlign.Center,fontSize=17.sp,fontWeight=FontWeight.Bold)
            }
        }
        for(row in 0..1)Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(5.dp),verticalAlignment=Alignment.CenterVertically){
            Surface(modifier=Modifier.width(42.dp),shape=RoundedCornerShape(6.dp),color=if(actualRows[row]==ArchiveRules.skylineRows[row])good else ink){
                Text("→ "+ArchiveRules.skylineRows[row],modifier=Modifier.padding(vertical=8.dp),color=Color.White,textAlign=TextAlign.Center,fontSize=15.sp,fontWeight=FontWeight.Bold)
            }
            for(col in 0..1){
                val index=row*2+col
                val height=state[index]
                val sv=GameLanguage.swedish
                val description=(if(sv)"Rad " else "Row ")+(row+1)+(if(sv)", kolumn " else ", column ")+(col+1)+(if(sv)", höjd " else ", height ")+height
                Column(Modifier.weight(1f).background(cream,RoundedCornerShape(8.dp)).border(1.dp,bronze,RoundedCornerShape(8.dp)).clickable(enabled=active,role=Role.Button){onTap(index)}.semantics{contentDescription=description}.padding(5.dp),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(1.dp)){
                    Canvas(Modifier.fillMaxWidth().height(64.dp)){
                        val w=size.width;val h=size.height
                        val blockWidth=w*.54f;val blockHeight=h*.22f;val x=(w-blockWidth)/2;val floor=h*.91f
                        drawLine(bronze,Offset(w*.12f,floor),Offset(w*.88f,floor),2.dp.toPx())
                        for(k in 0 until height){
                            val y=floor-(k+1)*blockHeight
                            drawRoundRect(Brush.horizontalGradient(listOf(Color(0xFFD8B67E),Color(0xFF8F5C2C))),Offset(x,y+1.dp.toPx()),Size(blockWidth,blockHeight-2.dp.toPx()),CornerRadius(3.dp.toPx()))
                            drawLine(Color(0xFFFFE6B1),Offset(x+3.dp.toPx(),y+3.dp.toPx()),Offset(x+blockWidth-3.dp.toPx(),y+3.dp.toPx()),1.dp.toPx())
                        }
                        if(height==0)drawCircle(bronze,3.dp.toPx(),Offset(w/2,floor-7.dp.toPx()))
                    }
                    Text(height.toString(),fontSize=18.sp,fontWeight=FontWeight.Black,color=ink)
                }
            }
        }
        LText("Row maxima",fontSize=12.sp,color=ink,fontWeight=FontWeight.Bold)
        LText("Top-left = 1 • Bottom-right = 0",fontSize=12.sp,color=ink)
    }
}
