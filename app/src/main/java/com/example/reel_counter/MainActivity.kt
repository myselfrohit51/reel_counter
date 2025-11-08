package com.example.reel_counter

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme = lightColorScheme(
                    primary = Color(0xFF6200EE),
                    secondary = Color(0xFF03DAC6),
                    background = Color(0xFFF2F2F2),
                    surface = Color.White,
                    onPrimary = Color.White,
                    onSecondary = Color.Black
                )
            ) {
                MainScreen()
            }
        }
    }
}

@Composable
fun MainScreen() {
    val context = LocalContext.current
    var todayCount by remember { mutableStateOf(getTodayCount()) }

    // Get screen height dynamically in meters (same approach you used)
    val metrics = LocalContext.current.resources.displayMetrics
    val screenHeightPx = metrics.heightPixels
    val screenHeightM = screenHeightPx * metrics.density * 0.000264583f // approx meters per px

    // Distance traveled
    val distanceMeters = todayCount * screenHeightM
    val distanceKm = distanceMeters / 1000f
    val distanceMiles = distanceKm * 0.621371f

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // App Name
        Text(
            text = "Reel Counter",
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Reels watched today
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(8.dp)
        ) {
            Text(
                text = "Reels watched today: $todayCount",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier
                    .padding(24.dp)
                    .fillMaxWidth(),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Distance travelled card
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
            elevation = CardDefaults.cardElevation(6.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Distance traveled by scrolling",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = String.format("%.2f km (%.2f mi)", distanceKm, distanceMiles),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                // Info button
                IconButton(onClick = {
                    Toast.makeText(
                        context,
                        "Approximate value based on your screen height and reels watched",
                        Toast.LENGTH_LONG
                    ).show()
                }) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "Info",
                        tint = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Buttons
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            val buttonModifier = Modifier.fillMaxWidth().height(50.dp)
            val buttonShape = RoundedCornerShape(12.dp)

            Button(
                onClick = {
                    val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
                    context.startActivity(intent)
                },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                modifier = buttonModifier,
                shape = buttonShape
            ) {
                Text(text = "Enable Reel Counter", fontSize = 16.sp, color = MaterialTheme.colorScheme.onPrimary)
            }

            Button(
                onClick = {
                    resetTodayCount()
                    todayCount = getTodayCount()
                },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                modifier = buttonModifier,
                shape = buttonShape
            ) {
                Text(text = "Reset Today's Count", fontSize = 16.sp, color = MaterialTheme.colorScheme.onSecondary)
            }

            Button(
                onClick = {
                    context.startActivity(Intent(context, StatsActivity::class.java))
                },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary),
                modifier = buttonModifier,
                shape = buttonShape
            ) {
                // Changed button label from "View Stats Graph" -> "View Stats"
                Text(text = "View Stats", fontSize = 16.sp, color = MaterialTheme.colorScheme.onTertiary)
            }
        }
    }
}



// --- SharedPreferences Helpers ---
fun getTodayCount(): Int {
    val prefs = App.instance.getSharedPreferences("reel_counter_prefs", android.content.Context.MODE_PRIVATE)
    val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    return prefs.getInt(today, 0)
}

fun resetTodayCount() {
    val prefs = App.instance.getSharedPreferences("reel_counter_prefs", android.content.Context.MODE_PRIVATE)
    val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    prefs.edit().putInt(today, 0).apply()
}
