package com.kutija.thinkdifferent

import android.os.SystemClock
import androidx.compose.foundation.Canvas
import androidx.compose.ui.geometry.Offset
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.roundToInt

@Composable fun MasterRoom(n:Int,modifier:Modifier,solved:Boolean,onAnswer:(String)->Boolean){
    val steps=remember(n){MasterRules.steps(n)}
    var index by remember(n){mutableIntStateOf(0)}
    val step=steps.getOrNull(index) ?: steps.last()
    val ink=Color(0xFF233449);val teal=Color(0xFF247E70);val gold=Color(0xFFFFC45C);val red=Color(0xFFD04D54)
    var input by remember(n,index){mutableStateOf("")}
    var wrong by remember(n,index){mutableStateOf(false)}
    var memory by remember(n,index){mutableStateOf(true)}
    var repeatMemory by remember(n,index){mutableIntStateOf(0)}
    var dragging by remember(n,index){mutableFloatStateOf(0f)}
    var wipe by remember(n,index){mutableFloatStateOf(0f)}
    var holding by remember(n,index){mutableStateOf(false)}
    var holdProgress by remember(n,index){mutableFloatStateOf(0f)}
    var elapsed by remember(n,index){mutableLongStateOf(0)}
    var keyX by remember(n,index){mutableFloatStateOf(0f)}
    var keyY by remember(n,index){mutableFloatStateOf(0f)}
    val finished by rememberUpdatedState(solved)
    val answer by rememberUpdatedState(onAnswer)
    val density=LocalDensity.current.density
    fun submit(value:String){if(!finished&&index<steps.size){if(answer(value)){index++;wrong=false}else wrong=true}}
    LaunchedEffect(n,index,repeatMemory){if(step.kind in setOf("memory","memoryText")){memory=true;delay(2800);memory=false}}
    LaunchedEffect(n,index){if(step.kind=="timing"){val start=SystemClock.elapsedRealtime();while(index<steps.size){elapsed=SystemClock.elapsedRealtime()-start;delay(40)}}}
    LaunchedEffect(n,index,holding){if(step.kind=="hold"){if(holding){val start=SystemClock.elapsedRealtime();while(holding&&!finished){holdProgress=((SystemClock.elapsedRealtime()-start)/2000f).coerceIn(0f,1f);if(holdProgress>=1){submit("hold");break};delay(40)}}else holdProgress=0f}}
    Column(modifier.verticalScroll(rememberScrollState()).padding(vertical=4.dp),horizontalAlignment=Alignment.CenterHorizontally){
        Text("LOCK ${(index+1).coerceAtMost(steps.size)} / ${steps.size}",fontWeight=FontWeight.Bold,color=teal,fontSize=13.sp)
        LinearProgressIndicator(progress={index.toFloat()/steps.size},modifier=Modifier.fillMaxWidth().padding(vertical=7.dp))
        Text(if(step.kind=="key")"One last thing…" else step.prompt,fontWeight=FontWeight.Black,fontSize=19.sp,textAlign=TextAlign.Center)
        Spacer(Modifier.height(8.dp))
        Surface(shape=RoundedCornerShape(20.dp),color=Color(0xFFFFF2D8),modifier=Modifier.fillMaxWidth()){
            Column(Modifier.padding(16.dp),horizontalAlignment=Alignment.CenterHorizontally){
                Text(if(solved)"✦" else "▯",fontSize=48.sp,color=teal,fontWeight=FontWeight.Black)
                when(step.kind){
                    "blow","dark","near","tilt","shake" -> SensorChallenge(step.kind,step.display,!solved){submit(step.kind)}
                    "key" -> BoxWithConstraints(Modifier.fillMaxWidth().height(220.dp)){
                        val w=with(LocalDensity.current){maxWidth.toPx()};val h=with(LocalDensity.current){maxHeight.toPx()}
                        val targetX=w/2;val targetY=h*.23f
                        Box(Modifier.align(Alignment.TopCenter).padding(top=20.dp).size(95.dp,115.dp).background(teal,RoundedCornerShape(12.dp)),contentAlignment=Alignment.Center){Text("◉",color=gold,fontSize=31.sp)}
                        Box(Modifier.align(Alignment.BottomCenter).offset{IntOffset(keyX.roundToInt(),keyY.roundToInt())}.size(65.dp).pointerInput(n,index){detectDragGestures(onDragEnd={val y=h-32.5f*density+keyY;if(hypot(keyX,y-targetY)<65*density)submit("key")else{keyX=0f;keyY=0f}},onDragCancel={keyX=0f;keyY=0f}){change,amount->change.consume();keyX=(keyX+amount.x).coerceIn(-w/2,w/2);keyY=(keyY+amount.y).coerceIn(-h,h/2)}},contentAlignment=Alignment.Center){Canvas(Modifier.size(52.dp)){val cy=size.height*.4f;drawCircle(gold,size.width*.23f,Offset(size.width*.23f,cy));drawCircle(ink,size.width*.10f,Offset(size.width*.23f,cy));drawLine(gold,Offset(size.width*.40f,cy),Offset(size.width*.92f,cy),8.dp.toPx());drawLine(gold,Offset(size.width*.76f,cy),Offset(size.width*.76f,cy+12.dp.toPx()),6.dp.toPx())}}
                    }
                    "drag","left" -> Box(Modifier.fillMaxWidth().height(100.dp),contentAlignment=Alignment.Center){
                        if(step.kind=="drag")Text("✦",color=teal,fontSize=32.sp)
                        Box(Modifier.offset{IntOffset(dragging.roundToInt(),0)}.background(ink,RoundedCornerShape(12.dp)).pointerInput(n,index){detectDragGestures(onDragEnd={dragging=0f},onDragCancel={dragging=0f}){change,amount->change.consume();dragging+=amount.x;if(step.kind=="drag"&&abs(dragging)>75*density||step.kind=="left"&&dragging< -65*density)submit(step.kind)}}.padding(20.dp)){Text(step.display,color=Color.White,fontWeight=FontWeight.Black,fontSize=22.sp)}
                    }
                    "wipe" -> Box(Modifier.fillMaxWidth().height(90.dp).background(Color(0xFFE0CCAA),RoundedCornerShape(12.dp)).pointerInput(n,index){detectDragGestures{change,amount->change.consume();wipe+=abs(amount.x)+abs(amount.y);if(wipe>250*density)submit("wipe")}},contentAlignment=Alignment.Center){Text(step.display,fontSize=32.sp,fontWeight=FontWeight.Black,color=ink.copy(alpha=(1f-wipe/(250*density)).coerceIn(0f,1f)))}
                    "hidden" -> Box(Modifier.fillMaxWidth().height(125.dp)){Text(step.display,fontSize=35.sp,color=red,fontWeight=FontWeight.Black,modifier=Modifier.align(Alignment.Center).clickable{wrong=true});Text("KEY",fontSize=12.sp,color=ink,modifier=Modifier.align(Alignment.BottomStart).clickable{submit("hidden")}.padding(12.dp))}
                    "corner" -> Box(Modifier.fillMaxWidth().height(130.dp)){Text(step.display,fontSize=18.sp,modifier=Modifier.align(Alignment.Center),color=ink);Box(Modifier.align(Alignment.BottomEnd).size(48.dp).clickable{submit("corner")},contentAlignment=Alignment.BottomEnd){Text("·",fontSize=18.sp,color=ink,modifier=Modifier.padding(6.dp))}}
                    "hold" -> Column(horizontalAlignment=Alignment.CenterHorizontally){Box(Modifier.size(100.dp).background(if(holding)teal else ink,CircleShape).pointerInput(n,index){detectTapGestures(onPress={holding=true;tryAwaitRelease();holding=false})},contentAlignment=Alignment.Center){Text(step.display,color=Color.White,fontWeight=FontWeight.Bold)};LinearProgressIndicator(progress={holdProgress},modifier=Modifier.fillMaxWidth().padding(top=8.dp))}
                    "timing" -> Box(Modifier.fillMaxWidth().height(90.dp).background(if(MasterRules.green(elapsed))teal else red,RoundedCornerShape(12.dp)).clickable(enabled=!solved){if(MasterRules.green(elapsed))submit("timing")else wrong=true},contentAlignment=Alignment.Center){Text(if(MasterRules.green(elapsed))"NOW!" else "WAIT",fontWeight=FontWeight.Black,color=Color.White,fontSize=26.sp)}
                    "connect" -> BoxWithConstraints(Modifier.fillMaxWidth().height(120.dp)){
                        val width=with(LocalDensity.current){maxWidth.toPx()}
                        var distance by remember(n,index){mutableFloatStateOf(0f)}
                        Box(Modifier.align(Alignment.CenterStart).size(48.dp).background(teal,CircleShape).pointerInput(n,index){detectDragGestures(onDragEnd={distance=0f},onDragCancel={distance=0f}){change,amount->change.consume();distance+=amount.x;if(distance>width-62*density)submit("connect")}},contentAlignment=Alignment.Center){Text("●",color=Color.White)}
                        Box(Modifier.align(Alignment.CenterEnd).size(48.dp).background(gold,CircleShape),contentAlignment=Alignment.Center){Text("◆",color=ink)}
                        if(distance>0)Box(Modifier.align(Alignment.CenterStart).width((distance/density).coerceIn(1f,maxWidth.value).dp).height(4.dp).background(teal))
                    }
                    else -> Text(if(step.kind in setOf("memory","memoryText")&&!memory)"•  •  •" else step.display,fontSize=if(step.display.length>60)17.sp else if(step.display.length>20)19.sp else 31.sp,fontWeight=FontWeight.Black,textAlign=TextAlign.Center,color=when(step.kind){"green"->teal;"red"->red;"blue"->Color(0xFF1565C0);else->ink})
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        if(step.kind=="text"||step.kind=="memoryText"){
            val enabled=!solved&&(step.kind!="memoryText"||!memory)
            OutlinedTextField(value=input,onValueChange={input=it.take(16);wrong=false},enabled=enabled,label={Text("Enter answer")},singleLine=true,modifier=Modifier.fillMaxWidth())
            Button(onClick={submit(input)},enabled=enabled&&input.isNotBlank(),modifier=Modifier.fillMaxWidth()){Text("Unlock")}
        }
        if(step.options.isNotEmpty()){
            val enabled=!solved&&(step.kind!="memory"||!memory)
            step.options.chunked(2).forEach{row->Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)){row.forEach{o->OutlinedButton(onClick={submit(o)},enabled=enabled,modifier=Modifier.weight(1f)){Text(o,fontSize=18.sp)}}}}
        }
        if(step.kind in setOf("memory","memoryText"))TextButton(onClick={repeatMemory++;input="";wrong=false},enabled=!solved){Text("Show again")}
        if(wrong&&!solved)Text("Not quite. Try this lock again.",color=red,fontSize=13.sp)
    }
}
