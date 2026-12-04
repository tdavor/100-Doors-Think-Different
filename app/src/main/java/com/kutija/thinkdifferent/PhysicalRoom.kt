package com.kutija.thinkdifferent

import android.content.Context
import android.graphics.*
import android.hardware.*
import android.os.SystemClock
import android.view.MotionEvent
import android.view.View
import kotlin.math.*

class PhysicalRoom(context:Context,private val puzzle:Puzzle,private val onSolved:()->Unit):View(context),SensorEventListener {
    private val n=puzzle.level
    private val sm=context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val alternativeControls=MicrophonePreferences.useTouch(context)
    private val accel=sm.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    private val sensorLevels=setOf(26,27,28,29,34,35,40)
    private val paint=Paint(Paint.ANTI_ALIAS_FLAG)
    private val ink=Color.rgb(35,52,73);private val teal=Color.rgb(44,155,137);private val gold=Color.rgb(249,193,91);private val red=Color.rgb(225,85,91);private val cream=Color.rgb(255,247,226)
    private var openedAt=0L
    private var scale=1f;private var ox=0f;private var oy=0f
    private var dx=0f;private var dy=0f;private var xNow=0f;private var yNow=0f;private var down=0L
    private var lastTap=0L;private var taps=0;private var order=0;private var span=0f;private var multi=false
    private var since=0L;private var lastShake=0L;private var shakes=0;private var roll=0f;private var hold=false;private var wipe=0f;private var lastX=0f
    private var prevX=0f;private var prevY=0f;private var prevZ=0f;private var gotSample=false
    init {isClickable=true;contentDescription=tr("Physical puzzle room")}
    private fun act(a:Action){if(puzzle.act(a)){sm.unregisterListener(this);performHapticFeedback(android.view.HapticFeedbackConstants.VIRTUAL_KEY);onSolved()};invalidate()}
    private fun register(){if(n in sensorLevels&&!alternativeControls&&accel!=null&&!puzzle.solved){sm.unregisterListener(this);sm.registerListener(this,accel,SensorManager.SENSOR_DELAY_GAME)}}
    override fun onAttachedToWindow(){super.onAttachedToWindow();register()}
    override fun onDetachedFromWindow(){sm.unregisterListener(this);super.onDetachedFromWindow()}
    override fun onWindowFocusChanged(focus:Boolean){super.onWindowFocusChanged(focus);if(focus)register()else{sm.unregisterListener(this);since=0;gotSample=false;hold=false}}
    override fun onAccuracyChanged(s:Sensor?,a:Int){}
    override fun onSensorChanged(e:SensorEvent){
        if(puzzle.solved||!hasWindowFocus())return
        val (x,y,z)=e.values;val now=SystemClock.uptimeMillis()
        roll=(-x/9.81f).coerceIn(-1f,1f)
        val stable=gotSample&&abs(x-prevX)+abs(y-prevY)+abs(z-prevZ)<.35f
        prevX=x;prevY=y;prevZ=z;gotSample=true
        val a=when(n){26->if(x>6.5f)Action.TILT_LEFT else null;27->if(x< -6.5f)Action.TILT_RIGHT else null;28->if(z>8.5f&&abs(x)<3&&abs(y)<3)Action.FACE_UP else null;29->if(z< -8.5f&&abs(x)<3&&abs(y)<3)Action.FACE_DOWN else null;35->if(y< -7f&&abs(x)<5f)Action.ROTATE_DOOR else null;40->if(z>9f&&abs(x)<2&&abs(y)<2&&stable)Action.STILL else null;else->null}
        if(a!=null){if(since==0L)since=now;if(now-since >= if(n==40)3000L else 850L)act(a)}else since=0
        if(n==34&&!puzzle.revealed&&sqrt(x*x+y*y+z*z)>16.5f&&now-lastShake>110L){shakes=if(now-lastShake<1100)shakes+1 else 1;lastShake=now;if(shakes>=2)act(Action.SHAKE_KEY)}
        invalidate()
    }
    private fun rect(c:Canvas,l:Float,t:Float,r:Float,b:Float,col:Int){paint.color=col;c.drawRoundRect(l,t,r,b,12f,12f,paint)}
    private fun dot(c:Canvas,x:Float,y:Float,r:Float,col:Int){paint.color=col;c.drawCircle(x,y,r,paint)}
    private fun label(c:Canvas,s:String,x:Float,y:Float,size:Float=20f,col:Int=ink){paint.color=col;paint.textSize=size;paint.typeface=Typeface.DEFAULT_BOLD;paint.textAlign=Paint.Align.CENTER;c.drawText(tr(s),x,y,paint)}
    private fun line(c:Canvas,x:Float,y:Float,a:Float,b:Float,col:Int){paint.color=col;paint.strokeWidth=5f;paint.strokeCap=Paint.Cap.ROUND;c.drawLine(x,y,a,b,paint)}
    private fun key(c:Canvas,x:Float,y:Float){dot(c,x-20,y,15f,gold);dot(c,x-20,y,6f,ink);line(c,x-5,y,x+27,y,gold);line(c,x+18,y,x+18,y+12,gold)}
    override fun onDraw(c:Canvas){
        super.onDraw(c);scale=min(width/360f,height/440f).coerceAtLeast(.01f);ox=(width-360*scale)/2;oy=(height-440*scale)/2;c.save();c.translate(ox,oy);c.scale(scale,scale)
        FantasyArt.room(c,360f,440f,315f/440f,AdventureRules.world(n))
        if(puzzle.solved&&openedAt==0L)openedAt=SystemClock.uptimeMillis()
        val q=if(puzzle.solved)((SystemClock.uptimeMillis()-openedAt)/380f).coerceIn(0f,1f) else 0f
        FantasyArt.door(c,100f,60f,160f,244f,q,world=AdventureRules.world(n))
        if(puzzle.solved&&q<1f)postInvalidateOnAnimation()
        when(n){
            21,39->label(c,if(n==21)"KNOCK KNOCK" else "KNOCK × 3",180f,370f)
            22->label(c,"HOLD",180f,370f)
            23,24->label(c,if(n==23)"↑" else "↓",180f,385f,50f)
            25->{listOf(70f,180f,290f).forEachIndexed{i,x->dot(c,x,370f,31f,listOf(red,gold,teal)[i]);label(c,"${i+1}",x,377f)}}
            26,27->{line(c,55f,380f,305f,380f,ink);dot(c,180f+roll*112,363f,16f,gold);label(c,if(n==26)"←" else "→",180f,423f)}
            28,29,40->label(c,if(n==29)"NO PEEKING" else "REST",180f,375f)
            30->key(c,if(hold)xNow else 180f,if(hold)yNow else 365f)
            31->{dot(c,67f,372f,16f,if(order>0)teal else gold);dot(c,180f,372f,35f,if(order>2)teal else gold);dot(c,292f,372f,25f,if(order>1)teal else gold)}
            32,33->label(c,if(n==32)"→   ←" else "←   →",180f,380f,35f)
            34->if(puzzle.revealed){if(!puzzle.hasKey)key(c,180f,365f)else label(c,"KEY ✓",180f,375f)}else label(c,"RATTLE!",180f,375f)
            35->label(c,if(puzzle.revealed)"NOW TAP THE DOOR" else "↻",180f,375f,22f)
            36->{rect(c,112f,337f,248f,407f,red);label(c,"HOLD RED",180f,379f,18f,Color.WHITE)}
            37->{dot(c,65f,370f,23f,teal);dot(c,295f,370f,23f,gold);if(hold)line(c,65f,370f,xNow,yNow,teal)}
            38->{paint.color=Color.argb((220*(1-wipe/360f).coerceIn(0f,1f)).toInt(),120,102,75);c.drawCircle(232f,181f,25f,paint);label(c,"DUSTY LOCK",180f,375f)}
        }
        if(n in sensorLevels&&alternativeControls){rect(c,40f,397f,320f,437f,ink);label(c,"Sensor unavailable • simulate",180f,422f,14f,Color.WHITE)}
        c.restore()
        if(n==22&&hold&&!puzzle.solved&&SystemClock.uptimeMillis()-down>=2000L)post{if(hold&&hasWindowFocus())act(Action.HOLD)}else if(n==22&&hold&&!puzzle.solved)postInvalidateDelayed(60)
    }
    private fun x(e:MotionEvent,i:Int=0)=(e.getX(i)-ox)/scale
    private fun y(e:MotionEvent,i:Int=0)=(e.getY(i)-oy)/scale
    private fun inside(x:Float,y:Float)=x in 92f..268f&&y in 52f..312f
    override fun performClick():Boolean{super.performClick();return true}
    override fun onTouchEvent(e:MotionEvent):Boolean{
        if(puzzle.solved)return true
        val x=x(e);val y=y(e);val now=SystemClock.uptimeMillis()
        if(e.actionMasked==MotionEvent.ACTION_DOWN){dx=x;dy=y;down=now;xNow=x;yNow=y;lastX=x;multi=false;span=0f;hold=when(n){22->inside(x,y);30->hypot(x-180,y-365)<50;37->hypot(x-65,y-370)<35;else->false};invalidate();return true}
        if(e.actionMasked==MotionEvent.ACTION_POINTER_DOWN||e.actionMasked==MotionEvent.ACTION_MOVE){
            xNow=x;yNow=y
            if(e.pointerCount>=2){multi=true
                if(n==25&&e.pointerCount>=3&&listOf(70f,180f,290f).all{cx->(0 until e.pointerCount).any{i->hypot(x(e,i)-cx,y(e,i)-370f)<35}})act(Action.THREE)
                if(n==36&&(0 until e.pointerCount).any{i->x(e,i) in 112f..248f&&y(e,i) in 337f..407f}&&(0 until e.pointerCount).any{i->inside(x(e,i),y(e,i))})act(Action.HOLD_TAP)
                if(n in 32..33){val d=hypot(x(e,1)-x,y(e,1)-y);if(span==0f)span=d;else if(n==32&&span-d>55f)act(Action.PINCH)else if(n==33&&d-span>55f)act(Action.SPREAD)}
            }
            if(n==22&&hypot(x-dx,y-dy)>25)hold=false
            if(n==38&&hypot(x-232,y-181)<45&&hypot(dx-232,dy-181)<50){wipe+=abs(x-lastX);if(wipe>=360)act(Action.WIPE)};lastX=x
            invalidate();return true
        }
        if(e.actionMasked==MotionEvent.ACTION_UP){
            val mx=x-dx;val my=y-dy;val tap=hypot(mx,my)<20&&!multi
            if(tap)performClick()
            when(n){
                21,39->if(tap&&inside(x,y)){taps=if(now-lastTap<450)taps+1 else 1;lastTap=now;if(taps>=if(n==21)2 else 3)act(if(n==21)Action.DOUBLE else Action.TRIPLE)}
                22->if(hold&&now-down>=2000)act(Action.HOLD)
                23,24->if(inside(dx,dy)&&abs(my)>75&&abs(my)>abs(mx)&&((n==23&&my<0)||(n==24&&my>0)))act(if(n==23)Action.UP else Action.DOWN)
                30->if(hold&&hypot(x-232,y-181)<35)act(Action.KEY_DRAG)
                31->if(tap){val i=when{hypot(x-67,y-372)<27->0;hypot(x-292,y-372)<33->1;hypot(x-180,y-372)<40->2;else->-1};if(i==order){order++;if(order==3)act(Action.ORDER)}else order=0}
                34->if(tap&&puzzle.revealed){if(hypot(x-180,y-365)<50)act(Action.KEY)else if(inside(x,y))act(Action.DOOR)}
                35->if(tap&&inside(x,y)&&puzzle.revealed)act(Action.DOOR)
                37->if(hold&&hypot(x-295,y-370)<35)act(Action.CONNECT)
            }
            if(tap&&alternativeControls&&n in sensorLevels&&y in 397f..437f&&x in 40f..320f)act(when(n){26->Action.TILT_LEFT;27->Action.TILT_RIGHT;28->Action.FACE_UP;29->Action.FACE_DOWN;34->Action.SHAKE_KEY;35->Action.ROTATE_DOOR;else->Action.STILL})
            hold=false;invalidate();return true
        }
        if(e.actionMasked==MotionEvent.ACTION_CANCEL){hold=false;invalidate()}
        return true
    }
}
