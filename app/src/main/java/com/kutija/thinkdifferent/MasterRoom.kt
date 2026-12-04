package com.kutija.thinkdifferent

import android.os.SystemClock
import androidx.compose.foundation.background
import androidx.compose.ui.draw.clipToBounds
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
import androidx.compose.ui.geometry.Offset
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
import kotlin.math.roundToInt

@Composable fun MasterRoom(n:Int,modifier:Modifier,solved:Boolean,onDoorCenter:(Offset)->Unit={},onAnswer:(String)->Boolean){
    val steps=remember(n){MasterRules.steps(n)}
    var index by remember(n){mutableIntStateOf(0)}
    val currentStage=index
    val step=steps.getOrNull(index) ?: steps.last()
    val ink=Color(0xFF233449);val teal=Color(0xFF247E70);val red=Color(0xFFD04D54)
    var wrong by remember(n,index){mutableStateOf(false)}
    var memory by remember(n,index){mutableStateOf(true)}
    var repeatMemory by remember(n,index){mutableIntStateOf(0)}
    var dragging by remember(n,index){mutableFloatStateOf(0f)}
    var holding by remember(n,index){mutableStateOf(false)}
    var holdProgress by remember(n,index){mutableFloatStateOf(0f)}
    var selected by remember(n,index){mutableStateOf(emptyList<String>())}
    var hour by remember(n,index){mutableIntStateOf(12)}
    var minute by remember(n,index){mutableIntStateOf(12)}
    val finished by rememberUpdatedState(solved)
    val answer by rememberUpdatedState(onAnswer)
    val density=LocalDensity.current.density
    val view=androidx.compose.ui.platform.LocalView.current
    fun submit(value:String){if(!finished&&index==currentStage&&index<steps.size){if(answer(value)){view.performHapticFeedback(android.view.HapticFeedbackConstants.VIRTUAL_KEY);index++;wrong=false}else wrong=true}}
    val paperStorm=if(MasterRules.usesMicrophone(n))rememberPaperStorm(!solved,step.kind=="blow"){submit("blow")} else null
    LaunchedEffect(n,index,repeatMemory){if(step.kind=="memorySequence"){memory=true;delay(if(n>=90)3200 else 3000);memory=false}}
    LaunchedEffect(n,index,holding){if(step.kind=="hold"){if(holding){val start=SystemClock.elapsedRealtime();while(holding&&!finished){holdProgress=((SystemClock.elapsedRealtime()-start)/2000f).coerceIn(0f,1f);if(holdProgress>=1){submit("hold");break};delay(40)}}else holdProgress=0f}}
    BoxWithConstraints(modifier){
        val sceneHeight=if(n==53)(maxHeight*.19f).coerceIn(65.dp,100.dp) else if(step.kind=="key")(maxHeight*.72f).coerceIn(110.dp,300.dp) else if(step.kind=="blow")(maxHeight*.58f).coerceIn(110.dp,260.dp) else if(n in ArchiveRules.levels||step.kind in CuriosityRules.kinds||step.kind in setOf("gears","deduce","grid","route","lights","slide","pipes","laser","rings","balance","combine","blocks","tangram","frost","dual","expand"))(maxHeight*.25f).coerceIn(75.dp,135.dp) else (maxHeight*.40f).coerceIn(95.dp,205.dp)
        Column(Modifier.fillMaxSize(),horizontalAlignment=Alignment.CenterHorizontally){
        DoorScene(solved=solved,hasKey=step.kind=="key"&&!solved,modifier=Modifier.fillMaxWidth().height(sceneHeight).clipToBounds(),handle=n!=60,world=AdventureRules.world(n),onDoorCenter=onDoorCenter,paperProgress=if(step.kind=="blow"&&step.display=="PAPER")paperStorm?.progress else null,breathProp=if(step.kind=="blow")step.display else null,breathProgress=paperStorm?.progress?:0f,airflow=paperStorm?.airflow?:0f,turns=paperStorm?.turns?:0f){submit("key")}
        Spacer(Modifier.height(5.dp))
        if(n in AdventureRules.bosses)LText("BOSS DOOR",fontWeight=FontWeight.Black,color=Color(0xFF885022),fontSize=12.sp)

        key(n,index){
            Column(Modifier.weight(1f).fillMaxWidth().clipToBounds().verticalScroll(rememberScrollState()).padding(bottom=4.dp),horizontalAlignment=Alignment.CenterHorizontally){
                if(step.kind=="key"){
                    Row(verticalAlignment=Alignment.CenterVertically){LText("Inventory",fontSize=12.sp,color=teal);Spacer(Modifier.width(6.dp));LText("🗝",fontSize=20.sp)}
                    LText("The key is yours.",fontSize=18.sp,fontWeight=FontWeight.Bold,color=teal)
                    LText("Drag it from the tray to the door lock.",fontSize=13.sp,textAlign=TextAlign.Center)
                }else if(step.kind=="device"){
                    DeviceRoom(n,Modifier.fillMaxWidth(),solved,embedded=true){submit("device")}
                }else{
                    LText(step.prompt,fontWeight=FontWeight.Bold,fontSize=16.sp,textAlign=TextAlign.Center)
                    Spacer(Modifier.height(6.dp))
                    if(step.kind=="blow"&&paperStorm?.deviceUnavailable==true)LText("A device feature is unavailable. Check Settings.",fontSize=12.sp)
                    if(step.kind!="blow"||paperStorm?.needsAlternative==true)Surface(shape=RoundedCornerShape(14.dp),color=Color(0xFFFFF2D8),modifier=Modifier.fillMaxWidth()){
                        Column(Modifier.padding(10.dp),horizontalAlignment=Alignment.CenterHorizontally){
                            if(n in ArchiveRules.levels)ArchiveBoard(n,!solved){submit(step.kind)} else when(step.kind){
                                "blow","dark","near","tilt","shake","faceup","facedown","rotate" -> if(step.kind=="blow"&&paperStorm!=null)PaperStormControls(paperStorm){submit("blow")} else SensorChallenge(step.kind,step.display,!solved){submit(step.kind)}
                                "drag" -> Box(Modifier.fillMaxWidth().height(74.dp),contentAlignment=Alignment.Center){
                                    LText("✦",color=teal,fontSize=27.sp)
                                    Box(Modifier.offset{IntOffset(dragging.roundToInt(),0)}.background(ink,RoundedCornerShape(9.dp)).pointerInput(n,index){detectDragGestures(onDragEnd={if(abs(dragging)>75*density)submit("drag");dragging=0f},onDragCancel={dragging=0f}){change,amount->change.consume();dragging+=amount.x}}.padding(14.dp)){LText(step.display,color=Color.White,fontWeight=FontWeight.Black,fontSize=18.sp)}
                                }
                                "hidden","corner" -> Box(Modifier.fillMaxWidth().height(96.dp)){
                                    LText(step.display,fontSize=20.sp,color=if(step.kind=="hidden")red else ink,modifier=Modifier.align(Alignment.Center).clickable{wrong=true})
                                    Box(Modifier.align(if(step.kind=="hidden")Alignment.BottomStart else Alignment.BottomEnd).size(48.dp).clickable{submit(step.kind)},contentAlignment=Alignment.Center){LText(if(step.kind=="hidden")"CLUE" else "·",fontSize=12.sp,color=ink)}
                                }
                                "hold" -> Column(horizontalAlignment=Alignment.CenterHorizontally){Box(Modifier.size(76.dp).background(if(holding)teal else ink,CircleShape).pointerInput(n,index){detectTapGestures(onPress={holding=true;tryAwaitRelease();holding=false})},contentAlignment=Alignment.Center){LText(step.display,color=Color.White,fontWeight=FontWeight.Bold)};LinearProgressIndicator(progress={holdProgress},modifier=Modifier.fillMaxWidth().padding(top=4.dp))}
                                "lens","panels","overlay","alchemy","domino","logicgate","statues","crates","gravity" -> CuriosityBoard(step.kind,n,!solved){submit(step.kind)}
                                "blocks","tangram" -> SpatialBoard(step.kind,n,!solved){submit(step.kind)}
                                "frost","dual","expand" -> GestureBoard(step.kind,n,!solved){submit(step.kind)}
                                "pipes","laser","rings","balance","combine" -> WorkshopBoard(step.kind,n,!solved){submit(step.kind)}
                                "deduce","grid" -> DeductionBoard(step.kind,n,!solved){submit(step.kind)}
                                "wire","gears" -> MechanicalBoard(step.kind,n,!solved){submit(step.kind)}
                                "route","lights","slide","river","jug" -> LogicBoard(step.kind,n,!solved){submit(step.kind)}
                                "clock" -> {if(step.display.isNotBlank())LText(step.display,textAlign=TextAlign.Center,fontSize=15.sp);ClockBoard(hour,minute,{hour=it},{minute=it});Button(onClick={submit("$hour|$minute")}){LText("Set clock")}}
                                "tool" -> {LText(step.display,fontSize=16.sp,textAlign=TextAlign.Center);Spacer(Modifier.height(6.dp));Box(Modifier.fillMaxWidth().height(56.dp).background(if(selected.isEmpty())Color(0xFFD8C6A7) else teal,RoundedCornerShape(10.dp)).clickable(enabled=selected.isNotEmpty()&&!solved){submit(selected.first())},contentAlignment=Alignment.Center){LText(if(selected.isEmpty())"OBJECT" else "Use ${selected.first()} on object",color=if(selected.isEmpty())ink else Color.White,fontWeight=FontWeight.Bold)}}
                                else -> LText(if(step.kind=="memorySequence"&&!memory)"•  •  •" else step.display,fontSize=if(step.display.length>45)16.sp else 23.sp,fontWeight=FontWeight.Bold,textAlign=TextAlign.Center,color=when(step.kind){"green"->teal;"red"->red;"blue"->Color(0xFF1565C0);else->ink})
                            }
                        }
                    }
                    if(step.kind in setOf("sequence","memorySequence","switch","collect","tool")){
                        val active=!solved&&(step.kind!="memorySequence"||!memory)
                        val needed=step.answer.split("|").size
                        if(step.kind in setOf("sequence","memorySequence"))LText(selected.joinToString("  "){tr(it)}.ifBlank{"•  ".repeat(needed)},fontWeight=FontWeight.Bold,modifier=Modifier.padding(4.dp))
                        step.options.chunked(3).forEach{row->Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(4.dp)){row.forEach{o->
                            val chosen=o in selected
                            FilledTonalButton(onClick={
                                wrong=false
                                when(step.kind){
                                    "switch","collect"->{selected=if(chosen)selected-o else selected+o;if(step.kind=="collect"&&selected.size==step.options.size)submit("collect")}
                                    "tool"->selected=listOf(o)
                                    else->{selected=selected+o;if(selected.size==needed){submit(selected.joinToString("|"));if(wrong)selected=emptyList()}}
                                }
                            },enabled=active,modifier=Modifier.weight(1f).heightIn(min=44.dp),colors=ButtonDefaults.filledTonalButtonColors(containerColor=if(chosen&&step.kind in setOf("switch","collect","tool"))teal else Color(0xFFE6DED0),contentColor=if(chosen&&step.kind in setOf("switch","collect","tool"))Color.White else ink),contentPadding=PaddingValues(3.dp)){LText(o,fontSize=16.sp,textAlign=TextAlign.Center)}
                        }}}
                        if(step.kind=="switch")Button(onClick={submit(selected.sorted().joinToString("|"))},enabled=active&&selected.isNotEmpty(),modifier=Modifier.fillMaxWidth()){LText("Test circuit")}
                        if(step.kind in setOf("sequence","memorySequence","switch"))TextButton(onClick={selected=emptyList();wrong=false}){LText("Clear")}
                        if(step.kind=="memorySequence")TextButton(onClick={repeatMemory++;selected=emptyList();wrong=false}){LText("Show again")}
                        if(step.kind=="tool"){LText("Inventory",fontSize=12.sp,color=teal);LText(selected.firstOrNull()?.let{tr(it)}?:"—",fontWeight=FontWeight.Bold);LText("INVENTORY  •  Choose a tool, then touch the object.",fontSize=11.sp,color=teal)}
                    }else if(step.options.isNotEmpty()){
                        step.options.chunked(2).forEach{row->Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(5.dp)){row.forEach{o->OutlinedButton(onClick={submit(o)},enabled=!solved,modifier=Modifier.weight(1f),contentPadding=PaddingValues(4.dp)){LText(o,textAlign=TextAlign.Center)}}}}
                    }
                    if(wrong&&!solved)LText("Not quite. Inspect the clues again.",color=red,fontSize=12.sp)
                }
            }
        }
    }
}
}
