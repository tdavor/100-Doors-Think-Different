package com.kutija.thinkdifferent

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val paper=Color(0xFFFFF1D1)
private val brown=Color(0xFF684223)
private val amber=Color(0xFFB77D36)
private val seal=Color(0xFF993F32)
private val faded=Color(0xFFAD9678)

@Composable private fun LetterSeal(open:Boolean,modifier:Modifier=Modifier){
    Canvas(modifier){
        val w=size.width;val h=size.height
        drawRoundRect(if(open)paper else Color(0xFFE2D0B3),Offset(w*.08f,h*.19f),Size(w*.84f,h*.62f),androidx.compose.ui.geometry.CornerRadius(w*.06f))
        val flap=Path().apply{moveTo(w*.08f,h*.23f);lineTo(w*.5f,h*.57f);lineTo(w*.92f,h*.23f)}
        drawPath(flap,if(open)amber else faded,style=Stroke(w*.035f,cap=StrokeCap.Round))
        drawCircle(if(open)seal else faded,w*.13f,Offset(w*.5f,h*.55f))
        drawCircle(if(open)Color(0xFFEFC27C) else paper,w*.07f,Offset(w*.5f,h*.55f),style=Stroke(w*.02f))
    }
}

@Composable internal fun StoryEntry(save:Save,onOpen:()->Unit){
    val count=ArchitectStory.unlocked(save.done).size
    Surface(color=paper,shape=RoundedCornerShape(15.dp),modifier=Modifier.fillMaxWidth()){
        Column(Modifier.padding(12.dp),verticalArrangement=Arrangement.spacedBy(5.dp)){
            Row(verticalAlignment=Alignment.CenterVertically){
                LetterSeal(count>0,Modifier.size(42.dp))
                Column(Modifier.weight(1f).padding(start=8.dp)){
                    LText("The Architect's Secret",fontWeight=FontWeight.Black,color=brown,fontSize=17.sp)
                    LText(tr("Letter fragments")+": $count / 10",fontSize=12.sp,color=brown)
                }
                LText("$count/10",fontWeight=FontWeight.Bold,color=amber)
            }
            LinearProgressIndicator(progress={count/10f},modifier=Modifier.fillMaxWidth())
            Button(onClick=onOpen,modifier=Modifier.fillMaxWidth(),contentPadding=PaddingValues(7.dp)){LText("Open the story collection")}
        }
    }
}

@Composable internal fun StoryPage(save:Save,onContinue:()->Unit,onAwards:()->Unit){
    val unlocked=ArchitectStory.unlocked(save.done)
    val ids=unlocked.map{it.door}.toSet()
    val finished=ArchitectStory.complete(save.done)
    var selected by remember(save.done){mutableIntStateOf(unlocked.lastOrNull()?.door?:0)}
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(10.dp)){
        Surface(shape=RoundedCornerShape(22.dp),color=paper,modifier=Modifier.fillMaxWidth()){
            Column(Modifier.background(Brush.verticalGradient(listOf(Color(0xFFFFF4D6),Color(0xFFF0D6AA)))).padding(18.dp),horizontalAlignment=Alignment.CenterHorizontally){
                LetterSeal(true,Modifier.size(76.dp))
                LText("The Architect's Secret",fontSize=25.sp,fontWeight=FontWeight.Black,color=brown,textAlign=TextAlign.Center)
                Spacer(Modifier.height(6.dp))
                LText("A mysterious architect left ten letters behind the doors. Find their marked words and uncover the secret.",color=brown,textAlign=TextAlign.Center,fontSize=14.sp)
                Spacer(Modifier.height(10.dp))
                LText(tr("Letter fragments")+": ${unlocked.size} / 10",fontWeight=FontWeight.Bold,color=brown)
                LinearProgressIndicator(progress={unlocked.size/10f},modifier=Modifier.fillMaxWidth().padding(top=7.dp))
            }
        }
        ArchitectStory.letters.forEachIndexed{i,letter->
            val open=letter.door in ids
            val expanded=open&&selected==letter.door
            Surface(shape=RoundedCornerShape(14.dp),color=if(open)paper else Color(0xFFE9DAC1),modifier=Modifier.fillMaxWidth()){
                Column(Modifier.padding(11.dp),verticalArrangement=Arrangement.spacedBy(8.dp)){
                    Row(verticalAlignment=Alignment.CenterVertically){
                        LetterSeal(open,Modifier.size(40.dp))
                        Column(Modifier.weight(1f).padding(horizontal=8.dp)){
                            LText(tr("Fragment")+" %02d".format(i+1),fontWeight=FontWeight.Bold,color=brown,fontSize=12.sp)
                            LText(if(open)letter.title(save.swedish) else tr("Sealed letter"),fontSize=17.sp,fontWeight=FontWeight.Black,color=brown)
                            if(!open)LText(tr("Complete doors")+" 1–${letter.door}",color=brown,fontSize=12.sp)
                        }
                        if(open)TextButton(onClick={selected=if(expanded)0 else letter.door},contentPadding=PaddingValues(6.dp)){LText(if(expanded)"Close" else "Read")}
                        else LText("🔒",fontSize=18.sp)
                    }
                    if(expanded){
                        HorizontalDivider(color=amber.copy(alpha=.30f))
                        LText(letter.body(save.swedish),color=brown,fontSize=15.sp,lineHeight=22.sp)
                        Row(verticalAlignment=Alignment.CenterVertically){
                            LText("Marked word",color=brown,fontSize=12.sp)
                            Spacer(Modifier.weight(1f))
                            Surface(color=seal,shape=RoundedCornerShape(7.dp)){LText(letter.word(save.swedish),modifier=Modifier.padding(horizontal=14.dp,vertical=6.dp),color=Color.White,fontWeight=FontWeight.Black)}
                        }
                        LText(if(save.swedish)"— Arkitekten" else "— The Architect",color=amber,fontSize=12.sp,textAlign=TextAlign.End,modifier=Modifier.fillMaxWidth())
                    }
                }
            }
        }
        Surface(color=if(finished)paper else Color(0xFFE9DAC1),shape=RoundedCornerShape(18.dp),modifier=Modifier.fillMaxWidth()){
            Column(Modifier.padding(16.dp),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(8.dp)){
                LText("The final secret",fontWeight=FontWeight.Black,fontSize=21.sp,color=brown,textAlign=TextAlign.Center)
                if(finished){
                    LText("All ten letters have been found.",fontSize=13.sp,color=brown)
                    LText(ArchitectStory.finalMessage(save.done,save.swedish).orEmpty(),fontSize=22.sp,fontWeight=FontWeight.Black,color=seal,textAlign=TextAlign.Center)
                    LText("The Architect's journey is complete. Yours can continue.",fontSize=14.sp,color=brown,textAlign=TextAlign.Center)
                    Button(onClick=onAwards,modifier=Modifier.fillMaxWidth()){LText("View awards")}
                }else{
                    LText("Open all 100 doors to assemble the final message.",fontSize=14.sp,color=brown,textAlign=TextAlign.Center)
                    Button(onClick=onContinue,modifier=Modifier.fillMaxWidth()){LText("CONTINUE  →")}
                }
            }
        }
        Spacer(Modifier.height(8.dp))
    }
}

@Composable internal fun StoryMilestone(letter:ArchitectStory.Letter,swedish:Boolean,onOpen:()->Unit){
    Surface(color=paper,shape=RoundedCornerShape(14.dp),modifier=Modifier.fillMaxWidth().border(1.dp,amber.copy(alpha=.4f),RoundedCornerShape(14.dp))){
        Column(Modifier.padding(10.dp),horizontalAlignment=Alignment.CenterHorizontally){
            LetterSeal(true,Modifier.size(42.dp))
            LText("New letter discovered!",fontWeight=FontWeight.Black,color=seal,fontSize=17.sp)
            LText(letter.title(swedish),color=brown,fontSize=13.sp,textAlign=TextAlign.Center)
            TextButton(onClick=onOpen){LText("Read letter")}
        }
    }
}
