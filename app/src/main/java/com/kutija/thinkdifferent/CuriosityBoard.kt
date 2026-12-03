package com.kutija.thinkdifferent

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.*

private val ink=Color(0xFF51321F)
private val amber=Color(0xFFD59A42)
private val teal=Color(0xFF247E70)
private val cream=Color(0xFFE9D5AE)
private val ruby=Color(0xFFAD493C)
private val gems=listOf(Color(0xFFB44F42),Color(0xFF357CA6),Color(0xFF278779))
private val arrows=listOf("↑","→","↓","←")
private val marks=listOf("","☀","☾","✦","◆","✿","▲","✚","♠","♣","♥","☁","◉")
private fun symbol(i:Int)=CuriosityRules.glyphs[i]
private fun swap(order:List<Int>,a:Int,b:Int)=order.toMutableList().apply{val temp=this[a];this[a]=this[b];this[b]=temp}.toList()
@Composable private fun Directions(enabled:Boolean,onMove:(Int)->Unit){
    Column(horizontalAlignment=Alignment.CenterHorizontally){
        FilledTonalButton(onClick={onMove(0)},enabled=enabled,contentPadding=PaddingValues(3.dp),modifier=Modifier.width(58.dp)){LText("↑",fontSize=24.sp)}
        Row(horizontalArrangement=Arrangement.spacedBy(4.dp)){
            for(d in listOf(3,2,1))FilledTonalButton(onClick={onMove(d)},enabled=enabled,contentPadding=PaddingValues(3.dp),modifier=Modifier.width(58.dp)){LText(arrows[d],fontSize=24.sp)}
        }
    }
}
@Composable private fun ResetUndo(active:Boolean,canUndo:Boolean,onUndo:()->Unit,onReset:()->Unit){
    Row(horizontalArrangement=Arrangement.spacedBy(6.dp)){
        TextButton(onClick=onUndo,enabled=active&&canUndo){LText("Undo")}
        TextButton(onClick=onReset,enabled=active){LText("Reset mechanism")}
    }
}
@Composable fun CuriosityBoard(kind:String,n:Int,enabled:Boolean,onSuccess:()->Unit){
    val completion by rememberUpdatedState(onSuccess)
    var done by remember(n,kind){mutableStateOf(false)}
    val active=enabled&&!done
    fun finish(){if(!done&&enabled){done=true;completion()}}
    Column(Modifier.fillMaxWidth(),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(5.dp)){
        when(kind){
            "lens"->{
                var lens by remember(n){mutableStateOf(Offset(.23f,.23f))}
                val target=Offset(.74f,.62f)
                var found by remember(n){mutableStateOf(false)}
                fun move(pos:Offset){lens=Offset(pos.x.coerceIn(0f,1f),pos.y.coerceIn(0f,1f));found=(lens-target).getDistance()<.13f}
                Canvas(Modifier.fillMaxWidth().height(220.dp).background(ink,RoundedCornerShape(12.dp))
                    .pointerInput(n,active){detectTapGestures{p->if(active)move(Offset(p.x/size.width,p.y/size.height))}}
                    .pointerInput(n,active){detectDragGestures(onDragStart={p->if(active)move(Offset(p.x/size.width,p.y/size.height))}){change,_->if(active){change.consume();move(Offset(change.position.x/size.width,change.position.y/size.height))}}}){
                    val w=size.width;val h=size.height
                    for(i in 0..15)drawLine(Color(0xFF775132),Offset(w*.07f,h*(.05f+i*.059f)),Offset(w*.93f,h*(.05f+i*.059f)),2.dp.toPx())
                    val c=Offset(lens.x*w,lens.y*h);val radius=min(w,h)*.15f
                    drawCircle(Color(0xFFBBD5CE),radius,c)
                    drawCircle(amber,radius,c,style=Stroke(5.dp.toPx()))
                    val t=Offset(target.x*w,target.y*h)
                    if(found){
                        drawCircle(teal,12.dp.toPx(),t,style=Stroke(4.dp.toPx()))
                        drawLine(teal,t+Offset(12.dp.toPx(),0f),t+Offset(29.dp.toPx(),0f),4.dp.toPx(),StrokeCap.Round)
                    }else for(i in 0..3)drawLine(Color(0xFF8DAAA1),c+Offset(-radius*.6f,-radius*.6f+i*radius*.4f),c+Offset(radius*.6f,-radius*.6f+i*radius*.4f),1.dp.toPx())
                    drawLine(amber,c+Offset(radius*.7f,radius*.7f),c+Offset(radius*1.35f,radius*1.35f),9.dp.toPx(),StrokeCap.Round)
                }
                if(found)Button(onClick={finish()},enabled=active){LText("Take the hidden key")}
            }
            "panels"->{
                val p=remember(n){CuriosityRules.panels(n)}
                var order by remember(n){mutableStateOf(p.start)}
                var selected by remember(n){mutableIntStateOf(-1)}
                var history by remember(n){mutableStateOf(emptyList<List<Int>>())}
                LText("Swap two panels to reconnect every broken seam.",fontSize=13.sp,textAlign=TextAlign.Center)
                repeat(p.rows){r->Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(3.dp)){
                    repeat(p.cols){c->val i=r*p.cols+c;val tile=p.tiles[order[i]]
                        Box(Modifier.weight(1f).aspectRatio(1f).background(if(selected==i)Color(0xFFFFCF64) else cream,RoundedCornerShape(6.dp))
                            .border(if(selected==i)2.dp else 1.dp,amber,RoundedCornerShape(6.dp))
                            .clickable(enabled=active){
                                if(selected<0)selected=i else{if(selected!=i){history=history+listOf(order);order=swap(order,selected,i);if(CuriosityRules.panelSolved(p,order))finish()};selected=-1}
                            }){
                            Canvas(Modifier.fillMaxSize()){
                                val x=size.width/2;val y=size.height/2
                                for((j,tag) in listOf(tile.n,tile.e,tile.s,tile.w).withIndex()){
                                    val edge=listOf(Offset(x,0f),Offset(size.width,y),Offset(x,size.height),Offset(0f,y))[j]
                                    if(tag!=0)drawLine(teal.copy(alpha=.45f),Offset(x,y),edge,3.dp.toPx())
                                }
                                drawCircle(amber.copy(alpha=.6f),min(x,y)*.42f,Offset(x,y),style=Stroke(3.dp.toPx()))
                            }
                            LText(marks[tile.n],modifier=Modifier.align(Alignment.TopCenter),fontSize=17.sp,color=ink)
                            LText(marks[tile.e],modifier=Modifier.align(Alignment.CenterEnd),fontSize=17.sp,color=ink)
                            LText(marks[tile.s],modifier=Modifier.align(Alignment.BottomCenter),fontSize=17.sp,color=ink)
                            LText(marks[tile.w],modifier=Modifier.align(Alignment.CenterStart),fontSize=17.sp,color=ink)
                        }
                    }
                }}
                ResetUndo(active,history.isNotEmpty(),{order=history.last();history=history.dropLast(1);selected=-1},{order=p.start;history=emptyList();selected=-1})
            }
            "overlay"->{
                val p=remember(n){CuriosityRules.overlay(n)}
                var t by remember(n){mutableStateOf(CuriosityRules.Transform(0,0,0))}
                var history by remember(n){mutableStateOf(emptyList<CuriosityRules.Transform>())}
                val shifted=remember(t){CuriosityRules.transformed(p.size,p.b,t)}
                val match=remember(t){CuriosityRules.overlap(p,t)}
                fun change(next:CuriosityRules.Transform){if(active&&next!=t){history=history+t;t=next;if(CuriosityRules.overlap(p,t)==p.target)finish()}}
                LText("Move and rotate the blue stencil. The overlap must match the engraved symbol.",fontSize=13.sp,textAlign=TextAlign.Center)
                Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(9.dp)){
                    for(target in listOf(true,false))Column(Modifier.weight(1f),horizontalAlignment=Alignment.CenterHorizontally){
                        LText(if(target)"Engraving" else "Stencils",fontWeight=FontWeight.Bold,fontSize=12.sp)
                        Canvas(Modifier.fillMaxWidth().aspectRatio(1f)){
                            val cell=size.width/p.size
                            for(i in 0 until p.size*p.size){
                                val c=if(target){if(i in p.target)teal else cream}else when{ i in match->teal;i in shifted->Color(0xFF599CCB);i in p.a->amber;else->cream}
                                drawRoundRect(c,Offset((i%p.size)*cell+1.dp.toPx(),(i/p.size)*cell+1.dp.toPx()),Size(cell-2.dp.toPx(),cell-2.dp.toPx()),androidx.compose.ui.geometry.CornerRadius(3.dp.toPx()))
                            }
                        }
                    }
                }
                LText("Gold + blue = green",fontSize=12.sp)
                Directions(active){d->change(t.copy(x=(t.x+listOf(0,1,0,-1)[d]).coerceIn(-2,2),y=(t.y+listOf(-1,0,1,0)[d]).coerceIn(-2,2)))}
                OutlinedButton(onClick={change(t.copy(rotation=(t.rotation+1)%4))},enabled=active){LText("↻ Rotate stencil")}
                ResetUndo(active,history.isNotEmpty(),{t=history.last();history=history.dropLast(1)},{t=CuriosityRules.Transform(0,0,0);history=emptyList()})
            }
            "alchemy"->{
                val p=remember(n){CuriosityRules.alchemy(n)}
                var row by remember(n){mutableStateOf(p.start)}
                var history by remember(n){mutableStateOf(emptyList<List<Int>>())}
                var selected by remember(n){mutableIntStateOf(-1)}
                var wrong by remember(n){mutableStateOf(false)}
                LText("Fuse adjacent different runes. The order matters.",fontSize=13.sp,textAlign=TextAlign.Center)
                LText(tr("Target rune")+": "+symbol(p.target),fontSize=22.sp,fontWeight=FontWeight.Black,color=teal)
                Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(3.dp)){
                    row.forEachIndexed{i,v->Box(Modifier.weight(1f).height(45.dp).background(if(i==selected)amber else ink,RoundedCornerShape(7.dp)).clickable(enabled=active){
                        wrong=false
                        if(selected<0)selected=i else if(abs(i-selected)==1){
                            val next=CuriosityRules.merge(row,min(i,selected))
                            if(next==null)wrong=true else {history=history+listOf(row);row=next;if(row==listOf(p.target))finish()else if(row.size==1)wrong=true}
                            selected=-1
                        }else selected=i
                    },contentAlignment=Alignment.Center){LText(symbol(v),fontSize=22.sp,color=Color.White)}}
                }
                LText("Fusion table",fontWeight=FontWeight.Bold,fontSize=13.sp)
                for(a in 0..3){
                    LText((0..3).filter{it!=a}.joinToString("   "){b->symbol(a)+symbol(b)+"→"+symbol(CuriosityRules.fuse(a,b)!!)},fontSize=16.sp)
                }
                if(wrong)LText("That fusion cannot finish the seal. Undo and try another.",fontSize=12.sp,color=ruby)
                ResetUndo(active,history.isNotEmpty(),{row=history.last();history=history.dropLast(1);selected=-1;wrong=false},{row=p.start;history=emptyList();selected=-1;wrong=false})
            }
            "domino"->{
                val p=remember(n){CuriosityRules.domino(n)}
                var order by remember(n){mutableStateOf(emptyList<Int>())}
                var placedFlips by remember(n){mutableStateOf(emptyList<Boolean>())}
                var flips by remember(n){mutableStateOf(List(p.tiles.size){false})}
                var selected by remember(n){mutableIntStateOf(-1)}
                val required=if(order.isEmpty())p.first else CuriosityRules.oriented(p,order.last(),placedFlips.last()).b
                LText("Build one continuous rune chain using every tablet.",fontSize=13.sp,textAlign=TextAlign.Center)
                LText(symbol(p.first)+" → "+symbol(p.last),fontSize=24.sp,fontWeight=FontWeight.Black,color=teal)
                LText(tr("Next rune")+": "+symbol(required),fontSize=14.sp)
                if(order.isNotEmpty())order.chunked(3).forEachIndexed{r,items->Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(3.dp)){
                    items.forEachIndexed{c,i->val tile=CuriosityRules.oriented(p,i,placedFlips[r*3+c]);Surface(color=teal,shape=RoundedCornerShape(6.dp),modifier=Modifier.weight(1f)){LText(symbol(tile.a)+"│"+symbol(tile.b),modifier=Modifier.padding(7.dp),textAlign=TextAlign.Center,color=Color.White,fontSize=20.sp)}}
                }}
                LText("Select any tablet, then rotate or add it.",fontSize=13.sp,fontWeight=FontWeight.Bold)
                p.tiles.indices.filter{it !in order}.chunked(3).forEach{items->Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(5.dp)){
                    items.forEach{i->val tile=CuriosityRules.oriented(p,i,flips[i])
                        Box(Modifier.weight(1f).heightIn(min=56.dp).background(if(selected==i)Color(0xFFFFCF64) else cream,RoundedCornerShape(8.dp)).border(if(selected==i)3.dp else 1.dp,amber,RoundedCornerShape(8.dp)).clickable(enabled=active){selected=i}.padding(9.dp),contentAlignment=Alignment.Center){
                            LText(symbol(tile.a)+"│"+symbol(tile.b),fontSize=21.sp,color=ink,fontWeight=FontWeight.Bold)
                        }
                    }
                    repeat(3-items.size){Spacer(Modifier.weight(1f))}
                }}
                val picked=selected.takeIf{it in p.tiles.indices&&it !in order}
                val pickedTile=picked?.let{CuriosityRules.oriented(p,it,flips[it])}
                Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(6.dp)){
                    OutlinedButton(onClick={picked?.let{i->flips=CuriosityRules.flipTablet(flips,i)}},enabled=active&&picked!=null,modifier=Modifier.weight(1f),contentPadding=PaddingValues(5.dp)){LText("↔ "+tr("Rotate tablet"))}
                    Button(onClick={
                        picked?.let{i->order=order+i;placedFlips=placedFlips+flips[i];selected=-1;if(CuriosityRules.dominoSolved(p,order,placedFlips))finish()}
                    },enabled=active&&pickedTile?.a==required,modifier=Modifier.weight(1f),contentPadding=PaddingValues(5.dp)){LText("Add tablet")}
                }
                if(pickedTile!=null&&pickedTile.a!=required)LText("This end does not match the chain.",fontSize=12.sp,color=ruby)
                if(order.size==p.tiles.size&&!done)LText("The last rune does not match the seal.",fontSize=12.sp,color=ruby)
                ResetUndo(active,order.isNotEmpty(),{selected=order.last();order=order.dropLast(1);placedFlips=placedFlips.dropLast(1)},{order=emptyList();placedFlips=emptyList();flips=List(p.tiles.size){false};selected=-1})
            }
            "logicgate"->{
                val p=remember(n){CuriosityRules.gates(n)}
                var mask by remember(n){mutableIntStateOf(0)}
                LText("Power the circuit so every output lamp matches its target.",fontSize=13.sp,textAlign=TextAlign.Center)
                LText("AND = both • OR = either • XOR = exactly one",fontSize=12.sp,textAlign=TextAlign.Center)
                Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(3.dp)){
                    repeat(p.count){i->val on=mask and (1 shl i)!=0
                        FilledTonalButton(onClick={mask=mask xor (1 shl i);if(CuriosityRules.gateSolved(p,mask))finish()},enabled=active,modifier=Modifier.weight(1f),contentPadding=PaddingValues(1.dp),colors=ButtonDefaults.filledTonalButtonColors(containerColor=if(on)teal else cream,contentColor=if(on)Color.White else ink)){LText(('A'+i).toString()+" "+if(on)"1" else "0",fontSize=12.sp,maxLines=1)}
                    }
                }
                p.gates.forEach{g->val actual=CuriosityRules.gateValue(mask,g)
                    Row(Modifier.fillMaxWidth().background(cream,RoundedCornerShape(8.dp)).padding(8.dp),verticalAlignment=Alignment.CenterVertically){
                        LText("${'A'+g.a}  ${listOf("AND","OR","XOR")[g.op]}  ${'A'+g.b}",modifier=Modifier.weight(1f),fontWeight=FontWeight.Bold,fontSize=14.sp)
                        LText(if(actual)"1" else "0",fontWeight=FontWeight.Black,color=if(actual==g.target)teal else ruby)
                        LText(" → "+if(g.target)"1" else "0",fontSize=14.sp,color=ink)
                        LText(if(actual==g.target)"  ✓" else "  ×",color=if(actual==g.target)teal else ruby)
                    }
                }
                TextButton(onClick={mask=0},enabled=active){LText("Reset mechanism")}
            }
            "statues"->{
                val p=remember(n){CuriosityRules.statues(n)}
                var order by remember(n){mutableStateOf(p.start)}
                var selected by remember(n){mutableIntStateOf(-1)}
                var history by remember(n){mutableStateOf(emptyList<List<Int>>())}
                LText("Arrange the guardians so that every inscription is true.",fontSize=13.sp,textAlign=TextAlign.Center)
                Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(3.dp)){
                    order.forEachIndexed{i,v->Box(Modifier.weight(1f).height(58.dp).background(if(selected==i)amber else ink,RoundedCornerShape(7.dp)).clickable(enabled=active){
                        if(selected<0)selected=i else{if(selected!=i){history=history+listOf(order);order=swap(order,selected,i);if(CuriosityRules.statuesSolved(p,order))finish()};selected=-1}
                    },contentAlignment=Alignment.Center){LText(symbol(v),fontSize=24.sp,color=Color.White)}}
                }
                p.clues.forEach{clue->
                    val label=when(clue.kind){0->"immediately before";1->"somewhere before";2->"not next to";else->"next to"}
                    val valid=CuriosityRules.clue(order,clue)
                    Row(Modifier.fillMaxWidth().padding(3.dp),verticalAlignment=Alignment.CenterVertically){
                        LText(symbol(clue.a)+"  "+tr(label)+"  "+symbol(clue.b),modifier=Modifier.weight(1f),fontSize=14.sp)
                        LText(if(valid)"✓" else "×",color=if(valid)teal else ruby)
                    }
                }
                ResetUndo(active,history.isNotEmpty(),{order=history.last();history=history.dropLast(1);selected=-1},{order=p.start;history=emptyList();selected=-1})
            }
            "crates"->{
                val p=remember(n){CuriosityRules.crates(n)}
                var state by remember(n){mutableStateOf(p.start)}
                var history by remember(n){mutableStateOf(emptyList<CuriosityRules.CrateState>())}
                LText("Push the crates onto the seals. You cannot pull them.",fontSize=13.sp,textAlign=TextAlign.Center)
                Canvas(Modifier.size(264.dp).background(cream,RoundedCornerShape(10.dp))){
                    val c=size.width/6;val pad=2.dp.toPx()
                    for(i in 0..35){val x=(i%6)*c;val y=(i/6)*c;val center=Offset(x+c/2,y+c/2)
                        drawRect(if(i in p.walls)ink else cream,Offset(x+pad,y+pad),Size(c-2*pad,c-2*pad))
                        if(i in p.goals)drawCircle(teal,c*.31f,center,style=Stroke(3.dp.toPx()))
                        if(i in state.boxes){drawRoundRect(if(i in p.goals)teal else amber,Offset(x+c*.12f,y+c*.12f),Size(c*.76f,c*.76f),androidx.compose.ui.geometry.CornerRadius(5.dp.toPx()));drawLine(ink,Offset(x+c*.2f,y+c*.2f),Offset(x+c*.8f,y+c*.8f),2.dp.toPx());drawLine(ink,Offset(x+c*.8f,y+c*.2f),Offset(x+c*.2f,y+c*.8f),2.dp.toPx())}
                        if(i==state.player){drawCircle(ruby,c*.28f,center);drawCircle(Color.White,c*.08f,center-Offset(c*.06f,c*.08f))}
                    }
                }
                Directions(active){d->val next=CuriosityRules.push(p,state,d);if(next!=state){history=history+state;state=next;if(CuriosityRules.cratesSolved(p,state))finish()}}
                ResetUndo(active,history.isNotEmpty(),{state=history.last();history=history.dropLast(1)},{state=p.start;history=emptyList()})
            }
            "gravity"->{
                val p=remember(n){CuriosityRules.gravity(n)}
                var state by remember(n){mutableStateOf(p.start)}
                var history by remember(n){mutableStateOf(emptyList<List<Int>>())}
                LText("Change gravity. Every gem slides until blocked. Match all three sockets.",fontSize=13.sp,textAlign=TextAlign.Center)
                Canvas(Modifier.size(245.dp).background(cream,RoundedCornerShape(10.dp))){
                    val c=size.width/5;val pad=2.dp.toPx()
                    for(i in 0..24){val x=(i%5)*c;val y=(i/5)*c;val center=Offset(x+c/2,y+c/2)
                        drawRect(if(i in p.walls)ink else cream,Offset(x+pad,y+pad),Size(c-2*pad,c-2*pad))
                        val goal=p.target.indexOf(i);val gem=state.indexOf(i)
                        if(goal>=0){drawCircle(gems[goal],c*.43f,center,style=Stroke(4.dp.toPx()))
                            for(j in 0..goal)drawCircle(gems[goal],c*.045f,Offset(x+c*.30f+j*c*.18f,y+c*.86f))}
                        if(gem>=0){drawCircle(gems[gem],c*.29f,center);for(j in 0..gem)drawCircle(Color.White,c*.047f,Offset(center.x-c*.12f+j*c*.12f,center.y))}
                    }
                }
                Directions(active){d->val next=CuriosityRules.tilt(p,state,d);if(next!=state){history=history+listOf(state);state=next;if(state==p.target)finish()}}
                ResetUndo(active,history.isNotEmpty(),{state=history.last();history=history.dropLast(1)},{state=p.start;history=emptyList()})
            }
        }
    }
}
