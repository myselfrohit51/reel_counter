package com.example.reel_counter

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.*

class StatsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme = lightColorScheme(
                    primary = androidx.compose.ui.graphics.Color(0xFF6200EE),
                    secondary = androidx.compose.ui.graphics.Color(0xFF03DAC6),
                    background = androidx.compose.ui.graphics.Color(0xFFF2F2F2),
                    surface = androidx.compose.ui.graphics.Color.White
                )
            ) {
                StatsScreen()
            }
        }
    }
}

@Composable
fun StatsScreen() {
    val context = LocalContext.current

    // Recompute values when coming back to screen
    var monthReels by remember { mutableStateOf(getMonthCount()) }
    var monthDistance by remember { mutableStateOf(getMonthDistanceKm(context)) }
    var allTimeReels by remember { mutableStateOf(getAllTimeCount()) }
    var allTimeDistance by remember { mutableStateOf(getAllTimeDistanceKm(context)) }

    // If you want to refresh on resume, you can use LaunchedEffect(Unit) with some mechanism. For simplicity we keep this reactive.

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Title
        Text(
            text = "Reelify Stats",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Month reels card
        Card(
            modifier = Modifier.fillMaxWidth().height(100.dp),
            shape = MaterialTheme.shapes.large,
            elevation = CardDefaults.cardElevation(8.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize().padding(16.dp),
                horizontalAlignment = Alignment.Start,
                verticalArrangement = Arrangement.Center
            ) {
                Text(text = "This month - Reels watched", fontWeight = FontWeight.Medium)
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = monthReels.toString(), fontSize = 22.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Month distance card
        Card(
            modifier = Modifier.fillMaxWidth().height(100.dp),
            shape = MaterialTheme.shapes.large,
            elevation = CardDefaults.cardElevation(8.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize().padding(16.dp),
                horizontalAlignment = Alignment.Start,
                verticalArrangement = Arrangement.Center
            ) {
                Text(text = "This month - Distance travelled", fontWeight = FontWeight.Medium)
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = String.format("%.2f km", monthDistance), fontSize = 22.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // All-time reels card
        Card(
            modifier = Modifier.fillMaxWidth().height(100.dp),
            shape = MaterialTheme.shapes.large,
            elevation = CardDefaults.cardElevation(8.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize().padding(16.dp),
                horizontalAlignment = Alignment.Start,
                verticalArrangement = Arrangement.Center
            ) {
                Text(text = "All-time - Reels watched", fontWeight = FontWeight.Medium)
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = allTimeReels.toString(), fontSize = 22.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // All-time distance card
        Card(
            modifier = Modifier.fillMaxWidth().height(100.dp),
            shape = MaterialTheme.shapes.large,
            elevation = CardDefaults.cardElevation(8.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize().padding(16.dp),
                horizontalAlignment = Alignment.Start,
                verticalArrangement = Arrangement.Center
            ) {
                Text(text = "All-time - Distance travelled", fontWeight = FontWeight.Medium)
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = String.format("%.2f km", allTimeDistance), fontSize = 22.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Button to hourly breakdown (keeps the older Hourly screen but without charts)
        Button(
            onClick = { context.startActivity(Intent(context, HourlyStatsActivity::class.java)) },
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = "View Hourly Breakdown", color = androidx.compose.ui.graphics.Color.White)
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Refresh button (useful when returning)
        Button(
            onClick = {
                monthReels = getMonthCount()
                monthDistance = getMonthDistanceKm(context)
                allTimeReels = getAllTimeCount()
                allTimeDistance = getAllTimeDistanceKm(context)
            },
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = "Refresh", color = androidx.compose.ui.graphics.Color.White)
        }
    }
}



/* ---------------------- Helpers ---------------------- */

// Get month total (uses key yyyy-MM)
fun getMonthCount(): Int {
    val prefs = App.instance.getSharedPreferences("reel_counter_prefs", Context.MODE_PRIVATE)
    val monthKey = SimpleDateFormat("yyyy-MM", Locale.getDefault()).format(Date())
    return prefs.getInt(monthKey, 0)
}

// Get all-time total
fun getAllTimeCount(): Int {
    val prefs = App.instance.getSharedPreferences("reel_counter_prefs", Context.MODE_PRIVATE)
    return prefs.getInt("all_time_reels", 0)
}

// Calculate month distance in km (based on device screen height approximation)
fun getMonthDistanceKm(context: android.content.Context): Float {
    val count = getMonthCount()
    val metrics = context.resources.displayMetrics
    val screenHeightPx = metrics.heightPixels
    val screenHeightM = screenHeightPx * metrics.density * 0.000264583f
    val meters = count * screenHeightM
    return meters / 1000f
}

// Calculate all-time distance in km
fun getAllTimeDistanceKm(context: android.content.Context): Float {
    val count = getAllTimeCount()
    val metrics = context.resources.displayMetrics
    val screenHeightPx = metrics.heightPixels
    val screenHeightM = screenHeightPx * metrics.density * 0.000264583f
    val meters = count * screenHeightM
    return meters / 1000f
}
