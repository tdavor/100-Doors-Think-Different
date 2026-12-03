package com.kutija.thinkdifferent

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable fun DeductionBoard(kind:String,n:Int,enabled:Boolean,onSuccess:()->Unit){
    val ink=Color(0xFF51321F);val brown=Color(0xFF885022);val teal=Color(0xFF247E70)
    var error by remember(n,kind){mutableStateOf(false)}
    if(kind=="deduce"){
        val p=remember(n){AdvancedLogic.code(n)}
        var entered by remember(n){mutableStateOf(emptyList<Int>())}
        Column(horizontalAlignment=Alignment.CenterHorizontally){
            LText("All digits are different. Each clue gives exact and misplaced digits.",fontSize=13.sp,textAlign=TextAlign.Center)
            Spacer(Modifier.height(6.dp))
            Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){
                LText("Code",modifier=Modifier.weight(1.4f),fontWeight=FontWeight.Bold)
                LText("Exact",modifier=Modifier.weight(1f),textAlign=TextAlign.Center,fontSize=12.sp)
                LText("Misplaced",modifier=Modifier.weight(1.2f),textAlign=TextAlign.Center,fontSize=12.sp)
            }
            p.clues.forEach{clue->
                Row(Modifier.fillMaxWidth().padding(vertical=2.dp).background(Color(0xFFE9D5AE),RoundedCornerShape(8.dp)).padding(8.dp),verticalAlignment=Alignment.CenterVertically){
                    LText(clue.digits.joinToString(" "),modifier=Modifier.weight(1.4f),fontWeight=FontWeight.Black,fontSize=19.sp)
                    LText(clue.exact.toString(),modifier=Modifier.weight(1f),color=teal,fontWeight=FontWeight.Bold,textAlign=TextAlign.Center)
                    LText(clue.misplaced.toString(),modifier=Modifier.weight(1.2f),color=brown,fontWeight=FontWeight.Bold,textAlign=TextAlign.Center)
                }
            }
            LText("Exact = correct digit and position. Misplaced = correct digit, wrong position.",fontSize=11.sp,textAlign=TextAlign.Center)
            Row(Modifier.padding(vertical=8.dp),horizontalArrangement=Arrangement.spacedBy(5.dp)){
                repeat(p.digits){i->Box(Modifier.size(42.dp).background(ink,RoundedCornerShape(8.dp)),contentAlignment=Alignment.Center){LText(entered.getOrNull(i)?.toString()?:"—",fontSize=22.sp,color=Color.White,fontWeight=FontWeight.Bold)}}
            }
            (0..5).toList().chunked(3).forEach{row->Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(5.dp)){
                row.forEach{d->FilledTonalButton(onClick={entered=entered+d;error=false},enabled=enabled&&entered.size<p.digits&&d !in entered,modifier=Modifier.weight(1f),contentPadding=PaddingValues(3.dp)){LText(d.toString(),fontSize=19.sp)}}
            }}
            Row(horizontalArrangement=Arrangement.spacedBy(5.dp)){
                OutlinedButton(onClick={entered=entered.dropLast(1);error=false},enabled=enabled&&entered.isNotEmpty()){LText("⌫")}
                Button(onClick={if(entered==p.secret)onSuccess()else error=true},enabled=enabled&&entered.size==p.digits){LText("Test code")}
                TextButton(onClick={entered=emptyList();error=false},enabled=enabled){LText("Clear")}
            }
        }
    }else{
        val p=remember(n){AdvancedLogic.grid(n)}
        var values by remember(n){mutableStateOf(p.given)}
        var selected by remember(n){mutableIntStateOf(-1)}
        Column(horizontalAlignment=Alignment.CenterHorizontally){
            LText("Each row and column must contain every number exactly once.",fontSize=13.sp,textAlign=TextAlign.Center)
            repeat(p.size){row->Row(horizontalArrangement=Arrangement.spacedBy(4.dp)){
                repeat(p.size){col->
                    val i=row*p.size+col;val fixed=p.given[i]!=0;val value=values[i]
                    Box(Modifier.padding(vertical=2.dp).size(if(p.size==4)43.dp else 53.dp).background(if(fixed)ink else if(i==selected)Color(0xFFFFCF64) else Color(0xFFE9D5AE),RoundedCornerShape(6.dp)).border(if(i==selected)2.dp else 0.dp,brown,RoundedCornerShape(6.dp)).clickable(enabled=enabled&&!fixed){selected=i;error=false},contentAlignment=Alignment.Center){
                        LText(if(value==0)"·" else value.toString(),color=if(fixed)Color.White else ink,fontSize=22.sp,fontWeight=FontWeight.Black)
                    }
                }
            }}
            LText("Select an empty cell, then a number.",fontSize=11.sp)
            Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(4.dp)){
                for(value in 1..p.size)FilledTonalButton(onClick={if(selected>=0){values=values.toMutableList().apply{this[selected]=value};error=false}},enabled=enabled&&selected>=0,modifier=Modifier.weight(1f),contentPadding=PaddingValues(2.dp)){LText(value.toString(),fontSize=20.sp)}
            }
            Row(horizontalArrangement=Arrangement.spacedBy(5.dp)){
                TextButton(onClick={if(selected>=0){values=values.toMutableList().apply{this[selected]=0};error=false}},enabled=enabled&&selected>=0){LText("⌫")}
                Button(onClick={if(AdvancedLogic.validGrid(p,values))onSuccess()else error=true},enabled=enabled&&values.none{it==0}){LText("Test grid")}
                TextButton(onClick={values=p.given;selected=-1;error=false},enabled=enabled){LText("Clear")}
            }
        }
    }
    if(error)LText("The clues do not agree. Try again.",color=Color(0xFFB63D45),fontSize=12.sp)
}
