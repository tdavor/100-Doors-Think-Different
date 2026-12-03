package com.kutija.thinkdifferent

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.*

private val ink=Color(0xFF51321F)
private val gold=Color(0xFFD49D46)
private val green=Color(0xFF247E70)
private val cream=Color(0xFFE9D5AE)
@Composable fun WorkshopBoard(kind:String,n:Int,enabled:Boolean,onSuccess:()->Unit){
    var done by remember(n,kind){mutableStateOf(false)}
    val active=enabled&&!done
    fun finish(){if(active){done=true;onSuccess()}}
    Column(Modifier.fillMaxWidth(),horizontalAlignment=Alignment.CenterHorizontally){
        when(kind){
            "pipes"->{
                val p=remember(n){WorkshopRules.pipes(n)}
                var board by remember(n){mutableStateOf(p.start)}
                val wet=remember(board){WorkshopRules.wet(p,board)}
                LText("Connect the inlet to the outlet without any leaks. Every pipe must carry water.",fontSize=13.sp,textAlign=TextAlign.Center)
                repeat(p.size){r->Row(horizontalArrangement=Arrangement.spacedBy(3.dp)){
                    repeat(p.size){c->val i=r*p.size+c
                        Canvas(Modifier.padding(vertical=2.dp).size(if(p.size==5)42.dp else 49.dp).background(cream,RoundedCornerShape(6.dp)).clickable(enabled=active){
                            board=board.mapIndexed{j,m->if(i==j)WorkshopRules.rotate(m) else m}
                            if(WorkshopRules.pipesSolved(p,board))finish()
                        }){
                            val center=Offset(size.width/2,size.height/2)
                            val color=if(i in wet)Color(0xFF1879A9) else ink
                            val ends=listOf(Offset(center.x,0f),Offset(size.width,center.y),Offset(center.x,size.height),Offset(0f,center.y))
                            for(j in 0..3)if(board[i] and (1 shl j)!=0)drawLine(color,center,ends[j],8.dp.toPx(),StrokeCap.Round)
                            drawCircle(color,4.dp.toPx(),center)
                            for(code in listOf(p.inlet,p.outlet))if(code/16==i){
                                val dir=Integer.numberOfTrailingZeros(code%16)
                                drawCircle(if(code==p.inlet)Color(0xFF32C6EC) else Color(0xFF198350),5.dp.toPx(),ends[dir])
                            }
                        }
                    }
                }}
                LText(tr("Connected pipes")+": "+wet.size+" / "+board.size,fontSize=12.sp)
                TextButton(onClick={board=p.start},enabled=active){LText("Reset mechanism")}
            }
            "laser"->{
                val p=remember(n){WorkshopRules.laser(n)}
                var board by remember(n){mutableStateOf(p.start)}
                val ray=remember(board){WorkshopRules.ray(p,board)}
                LText("Rotate the mirrors until the beam reaches the green receiver.",fontSize=13.sp,textAlign=TextAlign.Center)
                val cell=if(p.size==6)35.dp else 42.dp
                repeat(p.size){r->Row(horizontalArrangement=Arrangement.spacedBy(3.dp)){
                    repeat(p.size){c->val i=r*p.size+c;val mirror=p.cells.indexOf(i)
                        Canvas(Modifier.padding(vertical=2.dp).size(cell).background(if(i in ray.cells)Color(0xFFF9D1A3) else cream,RoundedCornerShape(5.dp)).clickable(enabled=active&&mirror>=0){
                            board=board.mapIndexed{j,value->if(j==mirror)!value else value}
                            if(WorkshopRules.ray(p,board).won)finish()
                        }){
                            val center=Offset(size.width/2,size.height/2)
                            val red=Color(0xFFD23F39)
                            fun edge(other:Int):Offset=when(other-i){1->Offset(size.width,center.y);-1->Offset(0f,center.y);p.size->Offset(center.x,size.height);else->Offset(center.x,0f)}
                            ray.cells.forEachIndexed{j,v->if(v==i){
                                val prev=ray.cells.getOrNull(j-1);val next=ray.cells.getOrNull(j+1)
                                if(prev!=null)drawLine(red,edge(prev),center,3.dp.toPx()) else if(j==0)drawLine(red,Offset(0f,center.y),center,3.dp.toPx())
                                if(next!=null)drawLine(red,center,edge(next),3.dp.toPx()) else if(ray.exitsRow==r&&c==p.size-1)drawLine(red,center,Offset(size.width,center.y),3.dp.toPx())
                            }}
                            if(mirror>=0){
                                val a=if(board[mirror])Offset(size.width*.18f,size.height*.82f) else Offset(size.width*.18f,size.height*.18f)
                                val b=if(board[mirror])Offset(size.width*.82f,size.height*.18f) else Offset(size.width*.82f,size.height*.82f)
                                drawLine(ink,a,b,5.dp.toPx(),StrokeCap.Round)
                                drawLine(Color(0xFFF8F4D6),a,b,2.dp.toPx(),StrokeCap.Round)
                            }
                            if(c==0&&r==p.sourceRow)drawCircle(red,5.dp.toPx(),Offset(3.dp.toPx(),center.y))
                            if(c==p.size-1&&r==p.targetRow)drawCircle(green,6.dp.toPx(),Offset(size.width-4.dp.toPx(),center.y))
                        }
                    }
                }}
                TextButton(onClick={board=p.start},enabled=active){LText("Reset mechanism")}
            }
            "rings"->{
                val p=remember(n){WorkshopRules.rings(n)}
                var values by remember(n){mutableStateOf(p.start)}
                LText("Set the rings so that every engraved sum is true.",fontSize=13.sp,textAlign=TextAlign.Center)
                LText(p.equations.joinToString("    "){(a,b,total)->"${'A'+a}+${'A'+b}=$total"},fontWeight=FontWeight.Bold,textAlign=TextAlign.Center,fontSize=15.sp)
                Canvas(Modifier.size(208.dp)){
                    val center=Offset(size.width/2,size.height/2);val step=size.width/(2f*(values.size+.5f))
                    val paint=android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply{textAlign=android.graphics.Paint.Align.CENTER;textSize=step*.55f;typeface=android.graphics.Typeface.DEFAULT_BOLD;color=android.graphics.Color.WHITE}
                    for(i in values.indices){
                        val radius=step*(values.size-i)
                        drawCircle(if(i%2==0)ink else gold,radius,center,style=androidx.compose.ui.graphics.drawscope.Stroke(step*.86f))
                        for(j in 0..5){
                            val a=j*PI/3-PI/2;val x=center.x+cos(a).toFloat()*radius;val y=center.y+sin(a).toFloat()*radius
                            drawContext.canvas.nativeCanvas.drawText(((values[i]+j-1)%6+1).toString(),x,y+paint.textSize*.33f,paint)
                        }
                    }
                    drawLine(green,Offset(center.x,2.dp.toPx()),Offset(center.x,center.y-step*.5f),2.dp.toPx())
                }
                Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(3.dp)){
                    values.indices.forEach{i->Column(Modifier.weight(1f),horizontalAlignment=Alignment.CenterHorizontally){
                        LText("${'A'+i}: ${values[i]}",fontWeight=FontWeight.Bold)
                        FilledTonalButton(onClick={values=values.mapIndexed{j,v->if(j==i)v%6+1 else v};if(WorkshopRules.ringsSolved(p,values))finish()},enabled=active,modifier=Modifier.fillMaxWidth(),contentPadding=PaddingValues(2.dp)){LText("↻",fontSize=22.sp)}
                    }}
                }
                TextButton(onClick={values=p.start},enabled=active){LText("Reset mechanism")}
            }
            "balance"->{
                val p=remember(n){WorkshopRules.balance(n)}
                var selected by remember(n){mutableStateOf(emptySet<Int>())}
                var grabbed by remember(n){mutableIntStateOf(-1)}
                var pos by remember(n){mutableStateOf(Offset.Zero)}
                val total=selected.sumOf{p.weights[it]}
                LText(tr("Balance the scale using exactly")+ " "+p.count+" "+tr("weights")+".",fontSize=13.sp,textAlign=TextAlign.Center)
                LText(tr("Target")+": "+p.target,fontWeight=FontWeight.Bold)
                Canvas(Modifier.fillMaxWidth().height(205.dp).pointerInput(n,active){
                    fun origin(i:Int)=Offset(size.width*(.125f+.25f*(i%4)),size.height*(.65f+.22f*(i/4)))
                    detectDragGestures(onDragStart={point->
                        grabbed=if(active)(p.weights.indices.firstOrNull{(point-origin(it)).getDistance()<size.width*.115f}?:-1) else -1
                        pos=point
                    },onDragCancel={grabbed=-1},onDragEnd={
                        if(grabbed>=0){
                            selected=if(pos.y<size.height*.47f&&pos.x<size.width*.55f)selected+grabbed else selected-grabbed
                            if(WorkshopRules.balanceSolved(p,selected))finish()
                        };grabbed=-1
                    }){change,_->if(grabbed>=0){change.consume();pos=change.position}}
                }){
                    val w=size.width;val h=size.height;val center=Offset(w*.5f,h*.23f)
                    val tilt=((total-p.target).coerceIn(-12,12))*h*.009f
                    val left=Offset(w*.2f,center.y+tilt);val right=Offset(w*.8f,center.y-tilt)
                    drawLine(ink,center,Offset(center.x,h*.5f),7.dp.toPx(),StrokeCap.Round)
                    drawLine(ink,left,right,5.dp.toPx(),StrokeCap.Round)
                    for(pan in listOf(left,right)){drawLine(ink,pan,Offset(pan.x,pan.y+h*.12f),2.dp.toPx());drawLine(gold,Offset(pan.x-w*.12f,pan.y+h*.12f),Offset(pan.x+w*.12f,pan.y+h*.12f),6.dp.toPx(),StrokeCap.Round)}
                    val paint=android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply{textSize=16.sp.toPx();textAlign=android.graphics.Paint.Align.CENTER;typeface=android.graphics.Typeface.DEFAULT_BOLD;color=android.graphics.Color.WHITE}
                    fun weight(at:Offset,value:Int,chosen:Boolean){
                        drawRoundRect(if(chosen)green else ink,topLeft=Offset(at.x-w*.075f,at.y-h*.075f),size=Size(w*.15f,h*.15f),cornerRadius=androidx.compose.ui.geometry.CornerRadius(6.dp.toPx()))
                        drawContext.canvas.nativeCanvas.drawText(value.toString(),at.x,at.y+paint.textSize*.35f,paint)
                    }
                    for(i in p.weights.indices)if(i!=grabbed)weight(Offset(w*(.125f+.25f*(i%4)),h*(.65f+.22f*(i/4))),p.weights[i],i in selected)
                    weight(Offset(right.x,right.y+h*.06f),p.target,false)
                    if(grabbed>=0)weight(pos,p.weights[grabbed],true)
                }
                LText(tr("On scale")+": "+total+"  •  "+selected.size+" / "+p.count,fontSize=13.sp)
                LText("Drag weights onto the left pan. Drag away to remove them.",fontSize=12.sp)
                // Tap controls mirror the drag operation for screen readers and precision.
                p.weights.indices.toList().chunked(4).forEach{row->Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(3.dp)){
                    row.forEach{i->FilterChip(selected=i in selected,onClick={if(active){selected=if(i in selected)selected-i else selected+i;if(WorkshopRules.balanceSolved(p,selected))finish()}},label={LText(p.weights[i].toString(),fontSize=11.sp)},modifier=Modifier.weight(1f),enabled=active)}
                }}
                TextButton(onClick={selected=emptySet()},enabled=active){LText("Reset mechanism")}
            }
            "combine"->{
                val p=remember(n){WorkshopRules.recipe(n)}
                var collected by remember(n){mutableStateOf(emptySet<String>())}
                var selected by remember(n){mutableStateOf(emptySet<String>())}
                var crafted by remember(n){mutableStateOf<String?>(null)}
                var wrong by remember(n){mutableStateOf(false)}
                LText(p.clue,fontSize=14.sp,textAlign=TextAlign.Center)
                if(crafted==null){
                    LText("Collect objects",fontWeight=FontWeight.Bold)
                    p.items.chunked(2).forEach{row->Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(4.dp)){
                        row.forEach{item->OutlinedButton(onClick={collected=collected+item},enabled=active&&item !in collected,modifier=Modifier.weight(1f),contentPadding=PaddingValues(4.dp)){LText(item,fontSize=13.sp)}}
                    }}
                    LText("Inventory",fontWeight=FontWeight.Bold)
                    collected.toList().chunked(2).forEach{row->Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(4.dp)){
                        row.forEach{item->FilterChip(selected=item in selected,onClick={wrong=false;selected=if(item in selected)selected-item else if(selected.size<2)selected+item else selected},label={LText(item,fontSize=13.sp)},modifier=Modifier.weight(1f),enabled=active)}
                    }}
                    Button(onClick={crafted=WorkshopRules.combine(p,selected);wrong=crafted==null},enabled=active&&selected.size==2){LText("Combine")}
                    if(wrong)LText("These objects do not fit together.",color=Color(0xFFB63D45),fontSize=12.sp)
                }else{
                    LText(crafted!!,fontWeight=FontWeight.Black,color=green,fontSize=19.sp)
                    Button(onClick={finish()},enabled=active,modifier=Modifier.fillMaxWidth()){LText("Use combined object")}
                }
                TextButton(onClick={collected=emptySet();selected=emptySet();crafted=null;wrong=false},enabled=active){LText("Reset mechanism")}
            }
        }
    }
}
