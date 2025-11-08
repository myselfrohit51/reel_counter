package com.example.reel_counter

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.*

class HourlyStatsActivity : ComponentActivity() {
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
                HourlyStatsScreen()
            }
        }
    }
}

@Composable
fun HourlyStatsScreen() {
    val hourlyStats = remember { getHourlyStats() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = "Hourly Usage Breakdown", fontSize = 22.sp, color = MaterialTheme.colorScheme.primary)
        Spacer(modifier = Modifier.height(12.dp))

        LazyColumn(modifier = Modifier.fillMaxSize()) {
            items(hourlyStats) { pair ->
                HourRow(hour = pair.first, count = pair.second)
                Divider()
            }
        }
    }
}

@Composable
fun HourRow(hour: Int, count: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp, horizontal = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = String.format("%02d:00 - %02d:00", hour, (hour + 1) % 24), fontSize = 16.sp)
        Text(text = count.toString(), fontSize = 16.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
    }
}

// Generate hourly stats (0-23)
fun getHourlyStats(): List<Pair<Int, Int>> {
    val prefs = App.instance.getSharedPreferences("hourly_reel_stats", Context.MODE_PRIVATE)
    val stats = mutableListOf<Pair<Int, Int>>()
    for (hour in 0..23) {
        stats.add(Pair(hour, prefs.getInt(hour.toString(), 0)))
    }
    return stats
}
