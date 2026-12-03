package com.kutija.thinkdifferent
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import kotlin.math.min
@Composable fun DoorTileIcon(done:Boolean,available:Boolean,modifier:Modifier,handle:Boolean=true,world:Int=0){
    Canvas(modifier.semantics{contentDescription=tr(if(done)"Open door" else "Locked door")}){
        val h=size.height*.86f;val w=min(size.width*.65f,h*.67f);val x=(size.width-w)/2;val y=(size.height-h)/2
        FantasyArt.door(drawContext.canvas.nativeCanvas,x,y,w,h,if(done)1f else 0f,knob=handle,locked=!available&&!done,world=world)
        if(done)FantasyArt.sparkle(drawContext.canvas.nativeCanvas,x+w*.80f,y+h*.36f,w*.12f)
    }
}
