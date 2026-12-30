package com.beautifulmorning.alarm

import android.Manifest
import android.app.NotificationManager
import android.app.TimePickerDialog
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.time.*
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.ceil

private val Cream = Color(0xFFFFF8ED)
private val Ink = Color(0xFF243B35)
private val Muted = Color(0xFF6F766C)
private val White = Color(0xFFFFFDF8)
private val Gold = Color(0xFFE7AC62)
private val cardShape = RoundedCornerShape(28.dp)
private val clockFormat = DateTimeFormatter.ofPattern("h:mm", Locale.getDefault())
private val periodFormat = DateTimeFormatter.ofPattern("a", Locale.getDefault())
private val dateFormat = DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale.getDefault())

data class MorningTheme(val name: String,val quote: String,val top: Color,val horizon: Color,val back: Color,val mid: Color,val front: Color,val sun: Color)
private val themes = listOf(
    MorningTheme("Sunrise","Every morning is a chance to begin again.",Color(0xFF35495A),Color(0xFFF0B679),Color(0xFFB97E76),Color(0xFF6D786C),Color(0xFF304B45),Color(0xFFFFE8B8)),
    MorningTheme("Mountain mist","Small steps today create a stronger tomorrow.",Color(0xFF263D51),Color(0xFF9AB9B2),Color(0xFF6B8E8F),Color(0xFF466B70),Color(0xFF203F48),Color(0xFFF2EED3)),
    MorningTheme("Golden fields","Grow at your own pace. Just keep growing.",Color(0xFF69534F),Color(0xFFF0BE6B),Color(0xFFCA9463),Color(0xFF8B8050),Color(0xFF46583A),Color(0xFFFFE6AE))
)

class MainActivity : ComponentActivity() {
    private var alarm by mutableStateOf(AlarmState())
    private var exactAllowed by mutableStateOf(true)
    private var notificationsAllowed by mutableStateOf(true)
    private var fullScreenAllowed by mutableStateOf(true)
    private val notificationRequest = registerForActivityResult(ActivityResultContracts.RequestPermission()) { refresh() }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        AlarmEngine.restore(this)
        refresh()
        setContent {
            MorningStyle {
                Home(alarm, exactAllowed, notificationsAllowed, fullScreenAllowed,
                    onTime = {
                        TimePickerDialog(this, { _, h, m -> update(alarm.copy(hour=h,minute=m,enabled=true)) },
                            alarm.hour, alarm.minute, android.text.format.DateFormat.is24HourFormat(this)).show()
                    },
                    onToggle = { update(alarm.copy(enabled=it)) },
                    onDaily = { update(alarm.copy(daily=it)) },
                    onTheme = {
                        AlarmStore.write(this,alarm.copy(theme=it))
                        refresh()
                    },
                    onExact = { startActivity(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,Uri.parse("package:$packageName"))) },
                    onNotifications = {
                        if(Build.VERSION.SDK_INT >= 33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED)
                            notificationRequest.launch(Manifest.permission.POST_NOTIFICATIONS)
                        else startActivity(Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE,packageName))
                    },
                    onFullScreen = {
                        if(Build.VERSION.SDK_INT>=34) startActivity(Intent(Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT,Uri.parse("package:$packageName")))
                    },
                    onPreview = { startActivity(Intent(this,RingActivity::class.java).putExtra("preview",true)) })
            }
        }
    }
    private val changeListener = android.content.SharedPreferences.OnSharedPreferenceChangeListener { _, _ -> refresh() }
    override fun onStart() {
        super.onStart()
        getSharedPreferences("morning", MODE_PRIVATE).registerOnSharedPreferenceChangeListener(changeListener)
    }
    override fun onStop() {
        getSharedPreferences("morning", MODE_PRIVATE).unregisterOnSharedPreferenceChangeListener(changeListener)
        super.onStop()
    }
    override fun onResume() { super.onResume(); refresh() }
    private fun refresh() {
        alarm=AlarmStore.read(this)
        exactAllowed=AlarmEngine.permitted(this)
        val nm=getSystemService(NotificationManager::class.java)
        notificationsAllowed=nm.areNotificationsEnabled()
        fullScreenAllowed=Build.VERSION.SDK_INT<34 || nm.canUseFullScreenIntent()
    }
    private fun update(s: AlarmState) {
        if(s.enabled && !AlarmEngine.permitted(this)) {
            Toast.makeText(this,"Allow exact alarms, then enable your alarm.",Toast.LENGTH_LONG).show()
            refresh();return
        }
        if(s.enabled && !getSystemService(NotificationManager::class.java).areNotificationsEnabled()) {
            Toast.makeText(this,"Enable notifications to dismiss your alarm.",Toast.LENGTH_LONG).show()
            if(Build.VERSION.SDK_INT>=33) notificationRequest.launch(Manifest.permission.POST_NOTIFICATIONS)
            refresh();return
        }
        if(!AlarmEngine.configure(this,s)) Toast.makeText(this,"Alarm could not be scheduled.",Toast.LENGTH_LONG).show()
        refresh()
    }
}

@Composable
private fun MorningStyle(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme=lightColorScheme(primary=Ink,onPrimary=White,secondary=Gold,
        background=Cream,surface=White,onSurface=Ink,onBackground=Ink,surfaceVariant=Color(0xFFF0E9DB)),content=content)
}

@Composable
private fun Home(s: AlarmState, exact: Boolean, notifications: Boolean, fullScreen: Boolean,
    onTime: ()->Unit,onToggle:(Boolean)->Unit,onDaily:(Boolean)->Unit,onTheme:(Int)->Unit,
    onExact:()->Unit,onNotifications:()->Unit,onFullScreen:()->Unit,onPreview:()->Unit) {
    var now by remember { mutableStateOf(ZonedDateTime.now()) }
    LaunchedEffect(Unit) { while(true) { now=ZonedDateTime.now();delay(1000) } }
    val theme=themes[s.theme]
    Column(Modifier.fillMaxSize().background(Cream).systemBarsPadding().verticalScroll(rememberScrollState())
        .padding(horizontal=20.dp,vertical=16.dp),verticalArrangement=Arrangement.spacedBy(20.dp)) {
        Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.SpaceBetween) {
            Column {
                Text("Beautiful Morning",fontSize=25.sp,fontWeight=FontWeight.Bold,color=Ink,letterSpacing=(-0.9).sp)
                Text(now.format(dateFormat),fontSize=13.sp,color=Muted)
            }
            Box(Modifier.size(46.dp).clip(CircleShape).background(Color(0xFFF5E5C9)),contentAlignment=Alignment.Center) {
                Canvas(Modifier.size(28.dp)) {
                    drawCircle(Ink,radius=size.width*.23f)
                    for(i in 0..7) {
                        val a=i*Math.PI/4
                        val x=kotlin.math.cos(a).toFloat();val y=kotlin.math.sin(a).toFloat()
                        drawLine(Ink,Offset(center.x+x*size.width*.32f,center.y+y*size.width*.32f),
                            Offset(center.x+x*size.width*.44f,center.y+y*size.width*.44f),strokeWidth=2.dp.toPx())
                    }
                }
            }
        }
        Box(Modifier.fillMaxWidth().height(298.dp).clip(cardShape)) {
            Landscape(theme,s.theme,Modifier.matchParentSize())
            Column(Modifier.fillMaxSize().padding(24.dp),verticalArrangement=Arrangement.SpaceBetween) {
                Column {
                    Text(if(now.hour<12) "Good morning" else if(now.hour<18) "Good afternoon" else "Good evening",color=White,fontSize=15.sp)
                    Row(verticalAlignment=Alignment.Bottom) {
                        Text(now.format(clockFormat),color=White,fontSize=60.sp,fontWeight=FontWeight.Light,letterSpacing=(-3).sp)
                        Text(now.format(periodFormat),Modifier.padding(start=7.dp,bottom=13.dp),color=White,fontSize=15.sp)
                    }
                }
                Text(theme.quote,color=White,fontSize=23.sp,fontFamily=FontFamily.Serif,lineHeight=28.sp,modifier=Modifier.widthIn(max=285.dp))
            }
        }
        if(!exact || !notifications || !fullScreen) {
            Surface(shape=RoundedCornerShape(20.dp),color=Color(0xFFFFE9CE)) {
                Column(Modifier.fillMaxWidth().padding(16.dp)) {
                    Text("Set up your wake-up alarm",fontWeight=FontWeight.SemiBold,color=Ink)
                    if(!exact) TextButton(onClick=onExact){Text("Allow exact alarms")}
                    if(!notifications) TextButton(onClick=onNotifications){Text("Allow alarm notifications")}
                    if(!fullScreen) TextButton(onClick=onFullScreen){Text("Allow full-screen wake-up")}
                }
            }
        }
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically) {
            Text("Your alarm",fontSize=21.sp,fontWeight=FontWeight.SemiBold,color=Ink)
            Text(if(s.snoozeUntil>now.toInstant().toEpochMilli()) "Snoozed" else if(s.enabled) "On" else "Off",fontSize=13.sp,color=Muted)
        }
        Surface(shape=cardShape,color=White) {
            Column(Modifier.fillMaxWidth().padding(20.dp),verticalArrangement=Arrangement.spacedBy(14.dp)) {
                Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically) {
                    Column(Modifier.weight(1f).clickable(onClick=onTime)) {
                        val time=LocalTime.of(s.hour,s.minute)
                        Row(verticalAlignment=Alignment.Bottom) {
                            Text(time.format(clockFormat),fontSize=43.sp,fontWeight=FontWeight.Medium,letterSpacing=(-1.7).sp)
                            Text(time.format(periodFormat),Modifier.padding(start=6.dp,bottom=7.dp),color=Muted,fontSize=14.sp)
                        }
                        Text(if(s.daily) "Every day" else "Once",color=Muted,fontSize=14.sp)
                    }
                    Switch(checked=s.enabled,onCheckedChange=onToggle)
                }
                HorizontalDivider(color=Color(0xFFF0E9DC))
                Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.SpaceBetween) {
                    Column(Modifier.weight(1f)) {
                        Text("Repeat daily",fontWeight=FontWeight.Medium)
                        Text("Make mornings a habit",fontSize=12.sp,color=Muted)
                    }
                    Switch(checked=s.daily,onCheckedChange=onDaily)
                }
                val next=listOf(s.scheduledAt,s.snoozeUntil).filter { it>now.toInstant().toEpochMilli() }.minOrNull()
                if(next!=null) {
                    val mins=ceil((next-now.toInstant().toEpochMilli())/60000.0).toLong()
                    Text("Next alarm in ${mins/60}h ${mins%60}m",fontSize=13.sp,color=Ink,fontWeight=FontWeight.Medium)
                }
                Button(onClick=onTime,modifier=Modifier.fillMaxWidth().height(52.dp),shape=RoundedCornerShape(16.dp)) {
                    Text("Set alarm",fontWeight=FontWeight.SemiBold)
                }
            }
        }
        Text("Morning mood",fontSize=21.sp,fontWeight=FontWeight.SemiBold,color=Ink)
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(10.dp)) {
            themes.forEachIndexed { index,item ->
                Column(Modifier.weight(1f).clip(RoundedCornerShape(18.dp)).clickable { onTheme(index) }
                    .border(if(s.theme==index) 2.dp else 0.dp,if(s.theme==index) Ink else Color.Transparent,RoundedCornerShape(18.dp))
                    .padding(5.dp),horizontalAlignment=Alignment.CenterHorizontally) {
                    Box(Modifier.fillMaxWidth().height(72.dp).clip(RoundedCornerShape(13.dp))) {
                        Landscape(item,index,Modifier.matchParentSize())
                        if(s.theme==index) Box(Modifier.align(Alignment.TopEnd).padding(5.dp).size(19.dp).background(White,CircleShape),contentAlignment=Alignment.Center) {
                            Text("✓",color=Ink,fontSize=12.sp,fontWeight=FontWeight.Bold)
                        }
                    }
                    Text(item.name,Modifier.padding(top=7.dp,bottom=4.dp),fontSize=11.sp,fontWeight=FontWeight.Medium,maxLines=2,textAlign=TextAlign.Center)
                }
            }
        }
        OutlinedButton(onClick=onPreview,modifier=Modifier.fillMaxWidth().height(49.dp),shape=RoundedCornerShape(16.dp)) {
            Text("Preview wake-up screen")
        }
        Spacer(Modifier.height(3.dp))
    }
}

class RingActivity : ComponentActivity() {
    private var preview=false
    private val ended=object: BroadcastReceiver(){override fun onReceive(c:Context,i:Intent){finish()}}
    override fun onCreate(savedInstanceState:Bundle?) {
        super.onCreate(savedInstanceState)
        preview=intent.getBooleanExtra("preview",false)
        if(!preview) { setShowWhenLocked(true);setTurnScreenOn(true) }
        enableEdgeToEdge(statusBarStyle=SystemBarStyle.dark(android.graphics.Color.TRANSPARENT), navigationBarStyle=SystemBarStyle.dark(android.graphics.Color.TRANSPARENT))
        if(Build.VERSION.SDK_INT>=33) registerReceiver(ended,IntentFilter(RingService.RING_ENDED),Context.RECEIVER_NOT_EXPORTED)
        else { @Suppress("UnspecifiedRegisterReceiverFlag") registerReceiver(ended,IntentFilter(RingService.RING_ENDED)) }
        setContent {
            MorningStyle {
                val s=AlarmStore.read(this)
                var now by remember {mutableStateOf(ZonedDateTime.now())}
                LaunchedEffect(Unit) {while(true){now=ZonedDateTime.now();delay(1000)}}
                Box(Modifier.fillMaxSize()) {
                    Landscape(themes[s.theme],s.theme,Modifier.matchParentSize())
                    Column(Modifier.fillMaxSize().systemBarsPadding().padding(30.dp),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.SpaceBetween) {
                        Column(horizontalAlignment=Alignment.CenterHorizontally,modifier=Modifier.padding(top=35.dp)) {
                            Text(if(preview) "Wake-up preview" else "Good morning",color=White,fontSize=18.sp)
                            Text(now.format(clockFormat),color=White,fontSize=82.sp,fontWeight=FontWeight.Light,letterSpacing=(-4).sp)
                            Text(now.format(periodFormat)+" · "+now.format(dateFormat),color=White,fontSize=14.sp)
                        }
                        Text(themes[s.theme].quote,color=White,fontFamily=FontFamily.Serif,fontSize=33.sp,lineHeight=41.sp,textAlign=TextAlign.Center)
                        Column(Modifier.fillMaxWidth(),verticalArrangement=Arrangement.spacedBy(12.dp)) {
                            Button(onClick={ action(RingService.STOP) },modifier=Modifier.fillMaxWidth().height(58.dp),shape=RoundedCornerShape(20.dp),
                                colors=ButtonDefaults.buttonColors(containerColor=White,contentColor=Ink)) {Text(if(preview) "Back to alarm" else "I'm awake",fontSize=17.sp,fontWeight=FontWeight.Bold)}
                            if(!preview) OutlinedButton(onClick={action(RingService.SNOOZE)},modifier=Modifier.fillMaxWidth().height(54.dp),shape=RoundedCornerShape(20.dp),
                                colors=ButtonDefaults.outlinedButtonColors(contentColor=White),border=androidx.compose.foundation.BorderStroke(1.dp,White.copy(alpha=.7f))) {Text("Snooze 5 minutes")}
                        }
                    }
                }
            }
        }
    }
    private fun action(value:String) {
        if(!preview) startService(Intent(this,RingService::class.java).setAction(value))
        finish()
    }
    override fun onDestroy(){unregisterReceiver(ended);super.onDestroy()}
}

@Composable
private fun Landscape(theme:MorningTheme,index:Int,modifier:Modifier=Modifier) {
    Canvas(modifier) {
        val w=size.width;val h=size.height
        drawRect(Brush.verticalGradient(listOf(theme.top,theme.horizon),endY=h*.76f))
        val sun=Offset(w*.73f,h*.46f)
        drawCircle(Brush.radialGradient(listOf(theme.sun.copy(alpha=.35f),Color.Transparent),center=sun,radius=w*.43f),radius=w*.43f,center=sun)
        drawCircle(theme.sun,radius=w*.15f,center=sun)
        // Original curved, layered silhouettes scaled to every screen.
        if(index==1) {
            ridge(theme.back,listOf(0f to .69f,.14f to .49f,.25f to .63f,.43f to .34f,.62f to .64f,.8f to .43f,1f to .65f))
            ridge(theme.mid,listOf(0f to .72f,.18f to .58f,.38f to .74f,.61f to .52f,.82f to .75f,1f to .6f))
        } else {
            hill(theme.back,.72f,.47f,.86f,.62f)
            hill(theme.mid,.79f,.69f,.52f,.76f)
        }
        hill(theme.front,.84f,.96f,.7f,.79f)
        if(index==2) {
            for(i in 0..13) {
                val x=w*(i/13f);val y=h*(.87f+(i%4)*.03f)
                drawLine(theme.sun.copy(alpha=.2f),Offset(x,y),Offset(x-w*.04f,y+h*.11f),strokeWidth=w*.003f)
            }
        }
        if(index==1) {
            for(i in 0..9) {
                val x=w*(.04f+i*.055f);val base=h*(.92f+(i%3)*.018f)
                val th=h*(.07f+(i%4)*.015f)
                val tree=Path().apply {moveTo(x,base-th);lineTo(x-th*.26f,base);lineTo(x+th*.26f,base);close()}
                drawPath(tree,Color(0xFF17333A))
            }
        }
        drawRect(Brush.verticalGradient(listOf(Color.Black.copy(alpha=.20f),Color.Transparent,Color.Black.copy(alpha=.45f)),endY=h))
    }
}
private fun DrawScope.ridge(color:Color,points:List<Pair<Float,Float>>) {
    val p=Path().apply {
        moveTo(0f,size.height)
        points.forEach { (x,y)->lineTo(x*size.width,y*size.height) }
        lineTo(size.width,size.height);close()
    }
    drawPath(p,color)
}
private fun DrawScope.hill(color:Color,left:Float,c1:Float,c2:Float,right:Float) {
    val w=size.width;val h=size.height
    drawPath(Path().apply {
        moveTo(0f,h*left)
        cubicTo(w*.33f,h*c1,w*.66f,h*c2,w,h*right)
        lineTo(w,h);lineTo(0f,h);close()
    },color)
}
