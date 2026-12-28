package com.example.focustimer

import android.content.Context
import android.os.Bundle
import android.os.CountDownTimer
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

private val Bg = Color(0xFF050607)
private val Panel = Color(0xFF141719)
private val Accent = Color(0xFFB8F36B)
private val Muted = Color(0xFF8B9295)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(5, 6, 7)
        window.navigationBarColor = android.graphics.Color.rgb(5, 6, 7)
        setContent { FocusTimerApp(this) }
    }
}

@Composable
private fun FocusTimerApp(context: Context) {
    var selected by remember { mutableIntStateOf(25) }
    var remaining by remember { mutableIntStateOf(25 * 60) }
    var running by remember { mutableStateOf(false) }
    var finished by remember { mutableStateOf(false) }

    LaunchedEffect(running) {
        while (running && remaining > 0) {
            delay(1000)
            remaining--
        }
        if (running && remaining == 0) {
            running = false
            finished = true
            vibrate(context)
        }
    }

    val total = selected * 60
    val progress = if (total == 0) 0f else 1f - remaining.toFloat() / total
    val minutes = remaining / 60
    val seconds = remaining % 60

    MaterialTheme(colorScheme = darkColorScheme(
        background = Bg, surface = Panel, primary = Accent,
        onBackground = Color.White, onSurface = Color.White
    )) {
        Column(
            modifier = Modifier.fillMaxSize().background(Bg).padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("FOCUS TIMER", color = Accent, fontSize = 13.sp, fontWeight = FontWeight.Bold, letterSpacing = 3.sp)
                Spacer(Modifier.height(8.dp))
                Text("Stay present. Get things done.", color = Muted, fontSize = 14.sp)
            }

            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(280.dp)) {
                Canvas(Modifier.fillMaxSize()) {
                    drawArc(Panel, -90f, 360f, false, style = androidx.compose.ui.graphics.drawscope.Stroke(12.dp.toPx(), cap = StrokeCap.Round))
                    drawArc(Accent, -90f, 360f * progress, false, style = androidx.compose.ui.graphics.drawscope.Stroke(12.dp.toPx(), cap = StrokeCap.Round))
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(if (finished) "COMPLETE" else if (running) "FOCUS SESSION" else "READY WHEN YOU ARE",
                        color = Muted, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.5.sp)
                    Spacer(Modifier.height(12.dp))
                    Text("%02d:%02d".format(minutes, seconds), color = Color.White, fontSize = 54.sp, fontWeight = FontWeight.Light)
                    Text(if (finished) "Well done!" else "TIME REMAINING", color = Muted, fontSize = 11.sp, letterSpacing = 1.5.sp)
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Text("SESSION LENGTH", color = Muted, fontSize = 11.sp, letterSpacing = 2.sp)
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                    listOf(15, 25, 45, 60).forEach { value ->
                        val active = selected == value
                        Surface(
                            onClick = {
                                if (!running) {
                                    selected = value
                                    remaining = value * 60
                                    finished = false
                                }
                            },
                            color = if (active) Accent else Panel,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("${value}m", color = if (active) Bg else Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(22.dp))
                Button(
                    onClick = {
                        if (finished) {
                            remaining = selected * 60
                            finished = false
                            running = true
                        } else running = !running
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Accent, contentColor = Bg),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().height(58.dp)
                ) {
                    Text(if (running) "PAUSE" else if (remaining < total) "RESUME" else "START FOCUS", fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                }
                Spacer(Modifier.height(10.dp))
                TextButton(onClick = {
                    running = false
                    remaining = selected * 60
                    finished = false
                }) {
                    Text("RESET SESSION", color = Muted, letterSpacing = 1.sp, fontSize = 12.sp)
                }
            }
        }
    }
}

private fun vibrate(context: Context) {
    val vibrator = if (android.os.Build.VERSION.SDK_INT >= 31) {
        (context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager).defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
    }
    if (android.os.Build.VERSION.SDK_INT >= 26) {
        vibrator.vibrate(VibrationEffect.createOneShot(500, VibrationEffect.DEFAULT_AMPLITUDE))
    } else {
        @Suppress("DEPRECATION")
        vibrator.vibrate(500)
    }
}
