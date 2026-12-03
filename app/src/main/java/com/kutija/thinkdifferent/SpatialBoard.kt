package com.kutija.thinkdifferent

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.math.*

private val spatialInk=Color(0xFF51321F)
private val spatialGold=Color(0xFFD49D46)
private val spatialGreen=Color(0xFF247E70)
private val spatialCream=Color(0xFFE9D5AE)
private val pieceColors=listOf(Color(0xFFBD5D41),Color(0xFF278779),Color(0xFFD9A544),Color(0xFF7F72B5),Color(0xFF4085AD),Color(0xFFBE7864),Color(0xFF7D9253),Color(0xFF875836),Color(0xFF477E94),Color(0xFF9D7E50))
@Composable fun SpatialBoard(kind:String,n:Int,enabled:Boolean,onSuccess:()->Unit){
    val completion by rememberUpdatedState(onSuccess)
    var done by remember(n,kind){mutableStateOf(false)}
    val active=enabled&&!done
    fun finish(){if(active){done=true;completion()}}
    Column(Modifier.fillMaxWidth(),horizontalAlignment=Alignment.CenterHorizontally){
        when(kind){
            "blocks"->{
                val p=remember(n){SpatialRules.blocks(n)}
                var state by remember(n){mutableStateOf(p.start)}
                var history by remember(n){mutableStateOf(emptyList<List<Int>>())}
                var grabbed by remember(n){mutableIntStateOf(-1)}
                var displacement by remember(n){mutableFloatStateOf(0f)}
                LText("Slide blocks along their rails. Free the key block through the exit.",fontSize=13.sp,textAlign=TextAlign.Center)
                LText(tr("Moves")+": "+history.size,fontSize=12.sp)
                Canvas(Modifier.size(264.dp).background(spatialCream,RoundedCornerShape(10.dp)).pointerInput(n,active){
                    awaitEachGesture{
                        val down=awaitFirstDown(requireUnconsumed=false)
                        if(!active)return@awaitEachGesture
                        val cell=size.width/6f
                        val row=(down.position.y/cell).toInt();val col=(down.position.x/cell).toInt()
                        val i=state.indices.firstOrNull{row in 0..5&&col in 0..5&&row*6+col in SpatialRules.cells(p.blocks[it],state[it])}?:return@awaitEachGesture
                        grabbed=i;displacement=0f;down.consume()
                        try{
                            while(true){
                                val event=awaitPointerEvent();val change=event.changes.firstOrNull{it.id==down.id}?:break
                                if(event.changes.count{it.pressed}>1||change.isConsumed)break
                                val raw=if(p.blocks[i].vertical)change.position.y-down.position.y else change.position.x-down.position.x
                                val desired=(raw/cell).roundToInt().coerceIn(-5,5)
                                val preview=SpatialRules.move(p,state,i,desired)
                                val scale=if(p.blocks[i].vertical)6 else 1
                                displacement=(preview[i]-state[i])/scale*cell
                                change.consume()
                                if(!change.pressed){
                                    if(preview!=state){history=history+listOf(state);state=preview;if(SpatialRules.won(state))finish()}
                                    break
                                }
                            }
                        }finally{grabbed=-1;displacement=0f}
                    }
                }){
                    val cell=size.width/6f
                    for(i in 0..6){drawLine(spatialInk.copy(alpha=.20f),Offset(i*cell,0f),Offset(i*cell,size.height),1.dp.toPx());drawLine(spatialInk.copy(alpha=.20f),Offset(0f,i*cell),Offset(size.width,i*cell),1.dp.toPx())}
                    drawLine(spatialGreen,Offset(size.width-3.dp.toPx(),cell*2),Offset(size.width-3.dp.toPx(),cell*3),6.dp.toPx(),StrokeCap.Round)
                    for(i in state.indices.sortedBy{if(it==grabbed)1 else 0}){
                        val b=p.blocks[i];val pos=state[i];val x=pos%6*cell+(if(grabbed==i&&!b.vertical)displacement else 0f)
                        val y=pos/6*cell+(if(grabbed==i&&b.vertical)displacement else 0f)
                        val w=cell*(if(b.vertical)1 else b.length);val h=cell*(if(b.vertical)b.length else 1)
                        val pad=3.dp.toPx()
                        drawRoundRect(if(i==0)Color(0xFFBD4D37) else pieceColors[i%pieceColors.size],Offset(x+pad,y+pad),Size(w-2*pad,h-2*pad),CornerRadius(7.dp.toPx()))
                        drawLine(Color.White.copy(alpha=.45f),Offset(x+w*.23f,y+h*.25f),Offset(x+w*.77f,y+h*.25f),2.dp.toPx(),StrokeCap.Round)
                        if(i==0){val c=Offset(x+w*.36f,y+h*.54f);drawCircle(Color(0xFFFFDB76),cell*.15f,c,style=Stroke(cell*.065f));drawLine(Color(0xFFFFDB76),Offset(c.x+cell*.15f,c.y),Offset(x+w*.77f,c.y),cell*.07f,StrokeCap.Round)}
                    }
                }
                Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){
                    TextButton(onClick={state=history.last();history=history.dropLast(1)},enabled=active&&history.isNotEmpty()){LText("Undo")}
                    TextButton(onClick={state=p.start;history=emptyList()},enabled=active){LText("Reset mechanism")}
                }
            }
            "tangram"->{
                val pieces=remember(n){SpatialRules.target(n)}
                var turns by remember(n){mutableStateOf(SpatialRules.orientations(n))}
                var placed by remember(n){mutableStateOf(emptyMap<Int,Int>())}
                var selected by remember(n){mutableIntStateOf(0)}
                var grabbed by remember(n){mutableIntStateOf(-1)}
                var drag by remember(n){mutableStateOf(Offset.Zero)}
                var order by remember(n){mutableStateOf(emptyList<Int>())}
                LText("Fit all seven pieces into the outline. Rotate and drag them into place.",fontSize=13.sp,textAlign=TextAlign.Center)
                LText(tr("Pieces")+": "+placed.size+" / 7",fontSize=12.sp)
                Canvas(Modifier.fillMaxWidth().height(300.dp).pointerInput(n,active){
                    awaitEachGesture{
                        val down=awaitFirstDown(requireUnconsumed=false)
                        if(!active)return@awaitEachGesture
                        val unit=min(size.width*.85f,size.height*.68f)/4f
                        val left=(size.width-unit*4)/2
                        val top=4.dp.toPx()
                        val trayTop=top+unit*4+10.dp.toPx()
                        val trayHeight=(size.height-trayTop)/2
                        val col=(down.position.x/(size.width/4f)).toInt()
                        val row=((down.position.y-trayTop)/trayHeight).toInt()
                        val i=row*4+col
                        if(down.position.y<trayTop||row !in 0..1||col !in 0..3||i !in pieces.indices||i in placed)return@awaitEachGesture
                        selected=i;grabbed=i;drag=down.position;down.consume()
                        try{
                            while(true){
                                val event=awaitPointerEvent();val change=event.changes.firstOrNull{it.id==down.id}?:break
                                if(event.changes.count{it.pressed}>1||change.isConsumed)break
                                drag=change.position;change.consume()
                                if(!change.pressed){
                                    val slot=SpatialRules.placement(n,i,turns[i],SpatialRules.Point((drag.x-left)/unit,(drag.y-top)/unit),placed.values.toSet())
                                    if(slot!=null){placed=placed+(i to slot);order=order+i;selected=pieces.indices.firstOrNull{it !in placed}?:i;if(placed.size==7)finish()}
                                    break
                                }
                            }
                        }finally{grabbed=-1}
                    }
                }){
                    val unit=min(size.width*.85f,size.height*.68f)/4f
                    val left=(size.width-unit*4)/2;val top=4.dp.toPx();val trayTop=top+unit*4+10.dp.toPx();val trayHeight=(size.height-trayTop)/2
                    fun center(p:SpatialRules.Point)=Offset(left+p.x*unit,top+p.y*unit)
                    fun polygon(points:List<SpatialRules.Point>,origin:Offset,scale:Float):Path=Path().apply{
                        points.forEachIndexed{i,p->val x=origin.x+p.x*scale;val y=origin.y+p.y*scale;if(i==0)moveTo(x,y)else lineTo(x,y)};close()
                    }
                    drawRect(spatialCream,Offset(left,top),Size(unit*4,unit*4))
                    for(slot in pieces){
                        val outline=polygon(slot.relative,center(slot.center),unit)
                        drawPath(outline,spatialInk.copy(alpha=.24f),style=Stroke(1.dp.toPx()))
                    }
                    for((piece,slot) in placed){
                        val outline=polygon(pieces[piece].relative.map{SpatialRules.rotate(it,turns[piece])},center(pieces[slot].center),unit)
                        drawPath(outline,pieceColors[piece]);drawPath(outline,spatialInk,style=Stroke(1.dp.toPx()))
                    }
                    for(i in pieces.indices)if(i !in placed&&i!=grabbed){
                        val c=Offset(size.width*(.125f+.25f*(i%4)),trayTop+trayHeight*(.5f+i/4))
                        val scale=min(unit*.40f,trayHeight*.26f)
                        if(selected==i)drawRoundRect(spatialGold.copy(alpha=.36f),Offset(c.x-size.width*.115f,c.y-trayHeight*.45f),Size(size.width*.23f,trayHeight*.9f),CornerRadius(5.dp.toPx()))
                        val outline=polygon(pieces[i].relative.map{SpatialRules.rotate(it,turns[i])},c,scale)
                        drawPath(outline,pieceColors[i]);drawPath(outline,spatialInk,style=Stroke(1.dp.toPx()))
                    }
                    if(grabbed>=0){
                        val outline=polygon(pieces[grabbed].relative.map{SpatialRules.rotate(it,turns[grabbed])},drag,unit)
                        drawPath(outline,pieceColors[grabbed]);drawPath(outline,spatialInk,style=Stroke(1.dp.toPx()))
                    }
                }
                Row(horizontalArrangement=Arrangement.spacedBy(4.dp),verticalAlignment=Alignment.CenterVertically){
                    OutlinedButton(onClick={turns=turns.mapIndexed{i,v->if(i==selected)(v+3)%4 else v}},enabled=active&&selected !in placed,contentPadding=PaddingValues(7.dp)){LText("↺",fontSize=22.sp)}
                    FilledTonalButton(onClick={turns=turns.mapIndexed{i,v->if(i==selected)(v+1)%4 else v}},enabled=active&&selected !in placed,contentPadding=PaddingValues(7.dp)){LText("↻",fontSize=22.sp)}
                    TextButton(onClick={val last=order.last();placed=placed-last;order=order.dropLast(1);selected=last},enabled=active&&order.isNotEmpty()){LText("Undo")}
                    TextButton(onClick={placed=emptyMap();order=emptyList();turns=SpatialRules.orientations(n);selected=0},enabled=active){LText("Reset mechanism")}
                }
            }
        }
    }
}

@Composable fun GestureBoard(kind:String,n:Int,enabled:Boolean,onSuccess:()->Unit){
    val ctx=LocalContext.current
    val alternative=remember(ctx){MicrophonePreferences.useTouch(ctx)}
    val complete by rememberUpdatedState(onSuccess)
    var done by remember(n,kind){mutableStateOf(false)}
    var held by remember(n,kind){mutableStateOf(false)}
    var progress by remember(n,kind){mutableFloatStateOf(0f)}
    var expansion by remember(n,kind){mutableFloatStateOf(1f)}
    var touches by remember(n,kind){mutableStateOf(emptyList<Offset>())}
    val active=enabled&&!done
    fun finish(){if(active){done=true;complete()}}
    LaunchedEffect(held,active){
        if(!held||!active||kind=="expand"){if(!done)progress=0f;return@LaunchedEffect}
        val duration=if(kind=="frost")1600L else 550L
        val start=withFrameNanos{it}
        while(held&&!done){val elapsed=withFrameNanos{(it-start)/1_000_000L};progress=(elapsed.toFloat()/duration).coerceIn(0f,1f);if(progress>=1f){finish();break}}
    }
    Canvas(Modifier.fillMaxWidth().height(195.dp).background(spatialCream,RoundedCornerShape(12.dp)).pointerInput(n,kind,active,alternative){
        if(!active||alternative)return@pointerInput
        awaitEachGesture{
            val down=awaitFirstDown(requireUnconsumed=false);down.consume()
            var initial=0f
            try{
                while(true){
                    val event=awaitPointerEvent()
                    val fingers=event.changes.filter{it.pressed}
                    if(fingers.isEmpty())break
                    touches=fingers.map{it.position}
                    if(fingers.size==2){
                        val a=fingers[0].position;val b=fingers[1].position
                        if(kind=="expand"){
                            val distance=(a-b).getDistance()
                            if(initial<=0f&&distance>8.dp.toPx())initial=distance
                            if(initial>0f){expansion=(distance/initial).coerceIn(.75f,1.8f);if(SpatialRules.expanded(initial,distance))finish()}
                        }else held=SpatialRules.dualReady(a.x/size.width,a.y/size.height,b.x/size.width,b.y/size.height)
                    }else{held=false;initial=0f;if(!done)expansion=1f}
                    event.changes.forEach{it.consume()}
                    if(done)break
                }
            }finally{held=false;touches=emptyList();if(!done)expansion=1f}
        }
    }){
        val w=size.width;val h=size.height
        if(kind=="expand"){
            val scale=expansion
            val width=w*.34f*scale;val height=h*.50f*scale;val x=(w-width)/2;val y=(h-height)/2
            drawRoundRect(spatialInk,Offset(x-5.dp.toPx(),y-5.dp.toPx()),Size(width+10.dp.toPx(),height+10.dp.toPx()),CornerRadius(13.dp.toPx()))
            drawRoundRect(spatialGold,Offset(x,y),Size(width,height),CornerRadius(10.dp.toPx()))
            for(i in 1..3)drawLine(spatialInk.copy(alpha=.4f),Offset(x+i*width/4,y+4.dp.toPx()),Offset(x+i*width/4,y+height-4.dp.toPx()),2.dp.toPx())
            drawCircle(spatialInk,width*.07f,Offset(x+width*.80f,y+height*.56f))
        }else{
            for(x in listOf(w*.275f,w*.725f)){
                val c=Offset(x,h*.5f);val radius=min(w*.16f,h*.27f)
                if(kind=="frost"){
                    drawCircle(Color(0xFF8FCEE6).copy(alpha=1f-progress*.65f),radius,c)
                    for(i in 0..5){val angle=i*PI/3;drawLine(Color.White.copy(alpha=1f-progress),c,Offset(c.x+cos(angle).toFloat()*radius*.87f,c.y+sin(angle).toFloat()*radius*.87f),3.dp.toPx(),StrokeCap.Round)}
                    if(progress>0f)drawCircle(spatialGreen,radius*progress*.35f,c)
                }else{
                    drawCircle(spatialInk,radius,c);drawCircle(if(held)spatialGreen else spatialGold,radius*.81f,c)
                    drawCircle(Color.White.copy(alpha=.6f),radius*.33f,Offset(c.x-radius*.24f,c.y-radius*.24f))
                }
            }
            drawLine(if(held)spatialGreen else spatialInk,Offset(w*.435f,h*.5f),Offset(w*.565f,h*.5f),4.dp.toPx(),StrokeCap.Round)
        }
        for(touch in touches)drawCircle(Color.White.copy(alpha=.35f),12.dp.toPx(),touch)
    }
    if(kind!="expand"&&progress>0f)LinearProgressIndicator(progress={progress},modifier=Modifier.fillMaxWidth().padding(top=5.dp))
    if(alternative){
        LText("Alternative control",fontSize=12.sp)
        if(kind=="expand"){Slider(value=expansion,onValueChange={expansion=it},valueRange=1f..1.8f);Button(onClick={if(expansion>=1.65f)finish()},enabled=active){LText("Apply")}}
        else Button(onClick={finish()},enabled=active){LText("Apply")}
    }
}
