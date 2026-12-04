package com.kutija.thinkdifferent

import android.graphics.Movie
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import kotlin.math.min

/** 1500 ms art, then 500 ms dissolve. Native vector fallback is entirely offline.
 * If the approved GIF is bundled as assets/splash.gif, it takes precedence. */
@Composable fun GameLaunch(content:@Composable (Boolean)->Unit){
    var completed by rememberSaveable{mutableStateOf(false)}
    var elapsed by remember{mutableLongStateOf(if(completed)2000L else 0L)}
    val ctx=LocalContext.current
    val foreground=rememberGameForeground()
    LaunchedEffect(completed,foreground){
        if(!completed&&foreground){
            val offset=elapsed;val start=withFrameNanos{it}
            while(elapsed<2000L){elapsed=withFrameNanos{(offset+(it-start)/1_000_000L).coerceAtMost(2000L)}}
            completed=true
        }
    }
    BackHandler(!completed){}
    Box(Modifier.fillMaxSize()){
        content(completed)
        if(!completed){
            val movie=remember{runCatching{ctx.assets.open("splash.gif").use{Movie.decodeStream(it)}}.getOrNull()}
            val fade=((elapsed-1500L)/500f).coerceIn(0f,1f)
            Canvas(Modifier.fillMaxSize().graphicsLayer{alpha=1f-fade;scaleX=1f+fade*.035f;scaleY=1f+fade*.035f}.background(Color(0xFFFFE7BB)).pointerInput(Unit){awaitPointerEventScope{while(true){awaitPointerEvent().changes.forEach{it.consume()}}}}){
                val c=drawContext.canvas.nativeCanvas
                val q=(elapsed/1500f).coerceIn(0f,1f)
                if(movie!=null&&movie.width()>0&&movie.height()>0){
                    val f=min(size.width/movie.width(),size.height/movie.height())
                    c.save();c.translate((size.width-movie.width()*f)/2,(size.height-movie.height()*f)/2);c.scale(f,f)
                    movie.setTime((q*(movie.duration().coerceAtLeast(1)-1)).toInt());movie.draw(c,0f,0f);c.restore()
                }else FantasyArt.splash(c,size.width,size.height,q)
            }
        }
    }
}
