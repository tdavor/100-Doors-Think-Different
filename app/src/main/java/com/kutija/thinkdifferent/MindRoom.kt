package com.kutija.thinkdifferent

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable fun MindRoom(n:Int,modifier:Modifier,solved:Boolean,onAnswer:(String)->Boolean){
    var input by remember(n){mutableStateOf("")}
    var wrong by remember(n){mutableStateOf(false)}
    var showMemory by remember(n){mutableStateOf(true)}
    var memoryRound by remember(n){mutableIntStateOf(0)}
    var drag by remember(n){mutableFloatStateOf(0f)}
    var wipe by remember(n){mutableFloatStateOf(0f)}
    var order by remember(n){mutableStateOf("")}
    val answer by rememberUpdatedState(onAnswer)
    val finished by rememberUpdatedState(solved)
    fun submit(value:String){if(!finished){wrong=!answer(value)}}
    val ink=Color(0xFF233449);val teal=Color(0xFF247E70);val muted=Color(0xFF637180)
    LaunchedEffect(n,memoryRound){if(n==77){showMemory=true;delay(2800);showMemory=false}}
    val options:List<Pair<String,String>> = when(n){
        61->listOf("RED" to "RED","GREEN" to "GREEN","BLUE" to "BLUE")
        62->listOf("■" to "square","▲" to "triangle","●" to "circle","◆" to "diamond")
        66->listOf("RIGHT" to "left","WRONG" to "right")
        67->listOf("8" to "8","-4" to "-4","0" to "0","12" to "12")
        68->listOf("■" to "square","●" to "circle","▲" to "triangle")
        71->listOf("K" to "K","N" to "N","I" to "I","F" to "F","E" to "E")
        72->listOf("TOP" to "TOP","BOTTOM" to "BOTTOM","SAME" to "SAME")
        73->listOf("0" to "0","8" to "8","O" to "O","6" to "6")
        76->listOf("2 + 2 = 4" to "2+2=4","3 + 3 = 9" to "3+3=9","5 - 2 = 3" to "5-2=3")
        else->emptyList()
    }
    Column(modifier.verticalScroll(rememberScrollState()).padding(vertical=4.dp),horizontalAlignment=Alignment.CenterHorizontally){
        Surface(shape=RoundedCornerShape(20.dp),color=Color(0xFFFFF2D8),modifier=Modifier.fillMaxWidth()){
            Column(Modifier.padding(18.dp),horizontalAlignment=Alignment.CenterHorizontally){
                Text(if(solved)"✦" else "▯",fontSize=48.sp,color=teal,fontWeight=FontWeight.Black)
                when(n){
                    61->Text("RED",fontSize=42.sp,fontWeight=FontWeight.Black,color=Color(0xFF1565C0))
                    63->Text("2   4   8   16   ?",fontSize=25.sp,fontWeight=FontWeight.Bold)
                    64->Text("JAN  ·  FEB  ·  MAR  ·  …",color=ink,fontWeight=FontWeight.Bold)
                    65->Text("NEPO",fontSize=42.sp,letterSpacing=5.sp,fontWeight=FontWeight.Black)
                    68->Text("●  ■  ●  ■  ?",fontSize=33.sp,color=teal)
                    69->Row(verticalAlignment=Alignment.CenterVertically){
                        Box(Modifier.offset{IntOffset(drag.roundToInt(),0)}.background(Color(0xFFE55760),RoundedCornerShape(8.dp)).pointerInput(n){detectDragGestures{change,amount->change.consume();drag+=amount.x;if(abs(drag)>100f)submit("drag")}}.padding(9.dp)){Text("IM",fontSize=26.sp,color=Color.White,fontWeight=FontWeight.Black)}
                        Text("POSSIBLE",fontSize=26.sp,color=ink,fontWeight=FontWeight.Black)
                    }
                    70->Text("B O O B",fontSize=37.sp,fontWeight=FontWeight.Black,letterSpacing=2.sp)
                    72->Canvas(Modifier.fillMaxWidth().height(100.dp)){
                        val l=size.width*.22f;val r=size.width*.78f;val d=size.width*.10f
                        for(i in 0..1){val y=size.height*(.28f+i*.43f);drawLine(ink,Offset(l,y),Offset(r,y),4.dp.toPx());val sign=if(i==0)1 else -1
                            drawLine(ink,Offset(l,y),Offset(l+sign*d,y-d*.5f),3.dp.toPx());drawLine(ink,Offset(l,y),Offset(l+sign*d,y+d*.5f),3.dp.toPx());drawLine(ink,Offset(r,y),Offset(r-sign*d,y-d*.5f),3.dp.toPx());drawLine(ink,Offset(r,y),Offset(r-sign*d,y+d*.5f),3.dp.toPx())
                        }
                    }
                    74->Box(Modifier.fillMaxWidth().height(70.dp),contentAlignment=Alignment.Center){Box(Modifier.size(120.dp,50.dp).border(1.dp,Color(0xFFD8CDB5),RoundedCornerShape(9.dp)).clickable(enabled=!solved){submit("hidden")})}
                    75->Box(Modifier.fillMaxWidth().height(82.dp).background(Color(0xFFE8D6B2),RoundedCornerShape(12.dp)).pointerInput(n){detectDragGestures{change,amount->change.consume();wipe+=abs(amount.x)+abs(amount.y);if(wipe>600f)submit("erase")}},contentAlignment=Alignment.Center){Text("BLOCKED",fontWeight=FontWeight.Black,fontSize=32.sp,color=ink.copy(alpha=(1f-wipe/600f).coerceIn(0f,1f)))}
                    77->Text(if(showMemory)"7  2  9" else "•  •  •",fontSize=38.sp,fontWeight=FontWeight.Black)
                    78->Text("● ● ● :",fontSize=39.sp,color=ink,fontWeight=FontWeight.Black)
                    79->Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(25.dp)){
                        Text("⚿",fontSize=55.sp,color=Color(0xFFC38921),modifier=Modifier.clickable{wrong=true})
                        Text("KEY",fontSize=22.sp,fontWeight=FontWeight.Bold,modifier=Modifier.clickable(enabled=!solved){submit("word")}.padding(12.dp))
                    }
                    80->Text(order.padEnd(4,'·').toCharArray().joinToString(" "),fontSize=30.sp,fontWeight=FontWeight.Black)
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        if(options.isNotEmpty()){
            options.chunked(if(n==76)1 else 2).forEach{row->Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)){row.forEach{(label,value)->OutlinedButton(onClick={submit(value)},enabled=!solved,modifier=Modifier.weight(1f)){Text(label,fontSize=if(n==62||n==68)26.sp else 17.sp)}}}}
        }
        if(n in setOf(63,64,65,70,77,78)){
            OutlinedTextField(value=input,onValueChange={input=it.take(12);wrong=false},enabled=!solved&&(n!=77||!showMemory),label={Text("Your answer")},singleLine=true,modifier=Modifier.fillMaxWidth())
            Button(onClick={submit(input)},enabled=!solved&&input.isNotBlank()&&(n!=77||!showMemory),modifier=Modifier.fillMaxWidth()){Text("Unlock")}
            if(n==77)TextButton(onClick={memoryRound++;input="";wrong=false},enabled=!solved){Text("Show sequence again")}
        }
        if(n==80){Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(6.dp)){listOf("N","E","O","P").forEach{letter->OutlinedButton(onClick={order+=letter;if(order.length==4){submit(order);if(wrong)order=""}},enabled=!solved&&letter !in order,modifier=Modifier.weight(1f),contentPadding=PaddingValues(0.dp)){Text(letter,fontSize=20.sp)}}};TextButton(onClick={order="";wrong=false}){Text("Clear letters")}}
        if(n in setOf(69,75))Text("Touch and move the obstacle.",color=muted,fontSize=12.sp)
        if(wrong&&!solved)Text("Not quite. Think differently!",color=Color(0xFFB63D45),fontSize=14.sp)
    }
}
