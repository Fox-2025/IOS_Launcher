package com.fox.ioslauncher

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas as AndroidCanvas
import android.graphics.drawable.Drawable
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

private data class LaunchableApp(val label: String, val packageName: String, val icon: Bitmap)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.TRANSPARENT
        window.navigationBarColor = android.graphics.Color.TRANSPARENT
        setContent {
            MaterialTheme {
                LauncherScreen { packageName ->
                    packageManager.getLaunchIntentForPackage(packageName)?.let(::startActivity)
                }
            }
        }
    }
}

@Composable
private fun LauncherScreen(onOpenApp: (String) -> Unit) {
    val context = LocalContext.current
    var apps by remember { mutableStateOf(emptyList<LaunchableApp>()) }
    var searchMode by remember { mutableStateOf(false) }
    var searchText by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        @Suppress("DEPRECATION")
        apps = context.packageManager.queryIntentActivities(intent, 0)
            .mapNotNull { info ->
                runCatching {
                    LaunchableApp(
                        info.loadLabel(context.packageManager).toString(),
                        info.activityInfo.packageName,
                        drawableToBitmap(info.loadIcon(context.packageManager))
                    )
                }.getOrNull()
            }
            .distinctBy { it.packageName }
            .filterNot { it.packageName == context.packageName }
            .sortedBy { it.label.lowercase(Locale.getDefault()) }
    }

    val filteredApps = apps.filter { it.label.contains(searchText, ignoreCase = true) }

    Box(
        Modifier.fillMaxSize().background(
            Brush.linearGradient(listOf(Color(0xFF6D8FC4), Color(0xFFB9C9D9), Color(0xFFE6C6B7)))
        )
    ) {
        Column(Modifier.fillMaxSize().padding(horizontal = 20.dp).padding(top = 42.dp, bottom = 18.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text(
                        LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale("tr"))),
                        color = Color.White.copy(alpha = .92f), fontSize = 15.sp, fontWeight = FontWeight.Medium
                    )
                    LiveDigitalClock()
                }
                Icon(
                    Icons.Default.Settings, contentDescription = "Ayarlar", tint = Color.White,
                    modifier = Modifier.size(26.dp).clickable { onOpenApp("com.android.settings") }
                )
            }

            Spacer(Modifier.height(24.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                LiveCalendarTile(Modifier.weight(1f))
                WeatherTile(Modifier.weight(1f))
            }
            Spacer(Modifier.height(24.dp))
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Uygulamalar", color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
                Text("Ara  ⌕", color = Color.White, modifier = Modifier.clickable { searchMode = !searchMode })
            }
            if (searchMode) {
                OutlinedTextField(
                    value = searchText, onValueChange = { searchText = it },
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    placeholder = { Text("Uygulama ara") }, singleLine = true
                )
            }
            Spacer(Modifier.height(12.dp))
            LazyVerticalGrid(
                columns = GridCells.Fixed(4), modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                items(filteredApps, key = { it.packageName }) { app ->
                    AppIcon(app) { onOpenApp(app.packageName) }
                }
            }
            DockBar(
                onSearch = { searchMode = !searchMode },
                onCalendar = { onOpenApp("com.google.android.calendar") },
                onWeather = { onOpenApp("com.google.android.apps.weather") },
                onSettings = { onOpenApp("com.android.settings") }
            )
        }
    }
}

@Composable
private fun LiveDigitalClock() {
    var now by remember { mutableStateOf(LocalTime.now()) }
    LaunchedEffect(Unit) {
        while (true) { now = LocalTime.now(); delay(1_000) }
    }
    Text(
        now.format(DateTimeFormatter.ofPattern("HH:mm")), color = Color.White,
        fontSize = 48.sp, fontWeight = FontWeight.Light, letterSpacing = (-1).sp
    )
}

@Composable
private fun LiveCalendarTile(modifier: Modifier = Modifier) {
    var date by remember { mutableStateOf(LocalDate.now()) }
    LaunchedEffect(Unit) {
        while (true) { date = LocalDate.now(); delay(60_000) }
    }
    Surface(modifier.height(132.dp), shape = RoundedCornerShape(26.dp), color = Color.White.copy(alpha = .9f), shadowElevation = 8.dp) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.SpaceBetween) {
            Text("TAKVİM", color = Color(0xFFEB4D4B), fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Text(date.dayOfMonth.toString(), color = Color(0xFF20232A), fontSize = 42.sp, fontWeight = FontWeight.Light)
            Text(date.format(DateTimeFormatter.ofPattern("EEEE, MMMM", Locale("tr"))), color = Color.DarkGray, fontSize = 12.sp)
        }
    }
}

@Composable
private fun WeatherTile(modifier: Modifier = Modifier) {
    Surface(modifier.height(132.dp), shape = RoundedCornerShape(26.dp), color = Color(0xFF4E9ED8), shadowElevation = 8.dp) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.SpaceBetween) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Cloud, contentDescription = null, tint = Color.White)
                Spacer(Modifier.width(6.dp))
                Text("HAVA DURUMU", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
            Text("--°", color = Color.White, fontSize = 38.sp, fontWeight = FontWeight.Light)
            Text("Canlı hava verisi sonraki adımda", color = Color.White.copy(alpha = .92f), fontSize = 10.sp)
        }
    }
}

@Composable
private fun AppIcon(app: LaunchableApp, onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable(onClick = onClick)) {
        Image(
            bitmap = app.icon.asImageBitmap(), contentDescription = app.label,
            modifier = Modifier.size(58.dp).clip(RoundedCornerShape(17.dp)).shadow(5.dp, RoundedCornerShape(17.dp))
        )
        Spacer(Modifier.height(6.dp))
        Text(app.label, color = Color.White, fontSize = 11.sp, textAlign = TextAlign.Center, maxLines = 1)
    }
}

@Composable
private fun DockBar(
    onSearch: () -> Unit, onCalendar: () -> Unit, onWeather: () -> Unit, onSettings: () -> Unit
) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(30.dp))
            .background(Color.White.copy(alpha = .28f)).padding(horizontal = 18.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Default.Search, "Ara", tint = Color.White, modifier = Modifier.size(28.dp).clickable { onSearch() })
        Icon(Icons.Default.CalendarMonth, "Takvim", tint = Color.White, modifier = Modifier.size(28.dp).clickable { onCalendar() })
        Icon(Icons.Default.Cloud, "Hava durumu", tint = Color.White, modifier = Modifier.size(28.dp).clickable { onWeather() })
        Icon(Icons.Default.Settings, "Ayarlar", tint = Color.White, modifier = Modifier.size(28.dp).clickable { onSettings() })
    }
}

private fun drawableToBitmap(drawable: Drawable): Bitmap {
    val bitmap = Bitmap.createBitmap(
        drawable.intrinsicWidth.coerceAtLeast(1),
        drawable.intrinsicHeight.coerceAtLeast(1),
        Bitmap.Config.ARGB_8888
    )
    val canvas = AndroidCanvas(bitmap)
    drawable.setBounds(0, 0, canvas.width, canvas.height)
    drawable.draw(canvas)
    return bitmap
}