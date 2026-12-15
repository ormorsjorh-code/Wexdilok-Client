package com.wexdilok.client

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Bg = Color(0xFF090811)
private val Panel = Color(0xFF151222)
private val Purple = Color(0xFF9B5CFF)
private val Muted = Color(0xFFAAA3BC)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { WexdilokApp({ launchMinecraft() }, { importPack(it) }) }
    }
    private fun launchMinecraft() {
        val launch = packageManager.getLaunchIntentForPackage("com.mojang.minecraftpe")
        if (launch != null) startActivity(launch)
        else Toast.makeText(this, "Minecraft Bedrock не найден.", Toast.LENGTH_LONG).show()
    }
    private fun importPack(uri: Uri) {
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, contentResolver.getType(uri) ?: "*/*")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        try { startActivity(intent) } catch (_: ActivityNotFoundException) {
            Toast.makeText(this, "Не найдено приложение для импорта.", Toast.LENGTH_LONG).show()
        }
    }
}

@Composable
private fun WexdilokApp(onLaunch: () -> Unit, onImport: (Uri) -> Unit) {
    var tab by remember { mutableStateOf(0) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { if (it != null) onImport(it) }
    MaterialTheme(colorScheme = darkColorScheme(background = Bg, surface = Panel, primary = Purple, onBackground = Color.White, onSurface = Color.White)) {
        Scaffold(containerColor = Bg, bottomBar = {
            NavigationBar(containerColor = Panel) {
                listOf("Главная", "Модули", "Импорт").forEachIndexed { i, label ->
                    NavigationBarItem(selected = tab == i, onClick = { tab = i },
                        icon = { Icon(when (i) { 0 -> Icons.Default.Home; 1 -> Icons.Default.Tune; else -> Icons.Default.FolderOpen }, label) },
                        label = { Text(label) },
                        colors = NavigationBarItemDefaults.colors(selectedIconColor = Purple, selectedTextColor = Purple, indicatorColor = Color(0xFF302044), unselectedIconColor = Muted, unselectedTextColor = Muted))
                }
            }
        }) { padding ->
            LazyColumn(Modifier.fillMaxSize().padding(padding).padding(horizontal = 18.dp), verticalArrangement = Arrangement.spacedBy(14.dp), contentPadding = PaddingValues(top = 22.dp, bottom = 24.dp)) {
                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(42.dp).background(Purple, RoundedCornerShape(13.dp)), contentAlignment = Alignment.Center) { Text("W", fontSize = 25.sp, fontWeight = FontWeight.Black) }
                        Spacer(Modifier.width(12.dp))
                        Column { Text("WEXDILOK", fontSize = 20.sp, fontWeight = FontWeight.Black, letterSpacing = 2.sp); Text("BEDROCK CLIENT • ANDROID", color = Muted, fontSize = 10.sp) }
                    }
                }
                when (tab) {
                    0 -> {
                        item {
                            Column(Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(22.dp)).padding(20.dp)) {
                                Text("ТВОЯ ИГРА.\nТВОИ ПРАВИЛА.", fontSize = 27.sp, fontWeight = FontWeight.ExtraBold, lineHeight = 31.sp)
                                Spacer(Modifier.height(8.dp)); Text("Компаньон-лаунчер для Minecraft Bedrock / PE", color = Muted, fontSize = 13.sp)
                                Spacer(Modifier.height(20.dp))
                                Button(onClick = onLaunch, Modifier.fillMaxWidth().height(52.dp), colors = ButtonDefaults.buttonColors(containerColor = Purple), shape = RoundedCornerShape(14.dp)) {
                                    Icon(Icons.Default.PlayArrow, null); Spacer(Modifier.width(8.dp)); Text("ЗАПУСТИТЬ MINECRAFT", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                        item { SectionTitle("БЫСТРЫЙ ДОСТУП") }
                        item {
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                QuickCard("Импорт пака", "mcpack / mcaddon", Icons.Default.FileDownload, Modifier.weight(1f)) { picker.launch(arrayOf("*/*")) }
                                QuickCard("Модули", "Совместимость", Icons.Default.Tune, Modifier.weight(1f)) { tab = 1 }
                            }
                        }
                        item { InfoCard("Важно", "Лаунчер не внедряется в процесс игры и не изменяет APK Minecraft. Игровые функции подключаются только через совместимые Bedrock-паки.") }
                    }
                    1 -> {
                        item { SectionTitle("МОДУЛИ") }
                        item { ModuleInfo("X-Ray", "Требуется отдельный ресурс-пак. Универсальный X-Ray не гарантируется.", "Ресурс-пак") }
                        item { ModuleInfo("Подсветка мобов", "Возможна только если конкретный пак поддерживает нужные визуальные изменения.", "Ограниченная поддержка") }
                        item { ModuleInfo("Координаты", "Включаются штатной настройкой отображения координат в настройках мира Bedrock.", "В игре") }
                        item { ModuleInfo("FPS", "Внешнее приложение не может надёжно считывать FPS Minecraft без поддержки самой игры.", "Недоступно извне") }
                        item { ModuleInfo("HUD / Keystrokes", "Экранные клавиши и HUD для сенсорного Bedrock не предоставляются обычным ресурс-паком.", "Ограничение API") }
                    }
                    else -> {
                        item { SectionTitle("ИМПОРТ ПАКА") }
                        item {
                            Column(Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(18.dp)).padding(18.dp)) {
                                Text("Добавь файл Bedrock", fontSize = 18.sp, fontWeight = FontWeight.Bold); Spacer(Modifier.height(6.dp))
                                Text("Выбери .mcpack или .mcaddon. Android передаст файл Minecraft, если игра поддерживает этот тип импорта.", color = Muted, fontSize = 13.sp)
                                Spacer(Modifier.height(16.dp))
                                Button(onClick = { picker.launch(arrayOf("*/*")) }, colors = ButtonDefaults.buttonColors(containerColor = Purple), modifier = Modifier.fillMaxWidth()) {
                                    Icon(Icons.Default.FolderOpen, null); Spacer(Modifier.width(8.dp)); Text("ВЫБРАТЬ ФАЙЛ")
                                }
                            }
                        }
                        item { InfoCard("Поддерживаемые форматы", ".mcpack — ресурс-пак или пакет поведения. .mcaddon — набор дополнений. Совместимость зависит от версии Minecraft.") }
                    }
                }
                item { Text("Wexdilok Client 1.0.0 • Неофициальный companion launcher", color = Color(0xFF6E687C), fontSize = 10.sp, modifier = Modifier.padding(top = 10.dp)) }
            }
        }
    }
}
@Composable private fun SectionTitle(text: String) { Text(text, color = Purple, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp) }
@Composable private fun InfoCard(title: String, body: String) {
    Column(Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(16.dp)).padding(16.dp)) {
        Text(title, fontWeight = FontWeight.Bold); Spacer(Modifier.height(5.dp)); Text(body, color = Muted, fontSize = 12.sp, lineHeight = 18.sp)
    }
}
@Composable private fun QuickCard(title: String, subtitle: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier, onClick: () -> Unit) {
    Column(modifier.background(Panel, RoundedCornerShape(16.dp)).clickable(onClick = onClick).padding(14.dp)) {
        Icon(icon, null, tint = Purple, modifier = Modifier.size(23.dp)); Spacer(Modifier.height(12.dp)); Text(title, fontWeight = FontWeight.Bold, fontSize = 13.sp); Text(subtitle, color = Muted, fontSize = 10.sp)
    }
}
@Composable private fun ModuleInfo(title: String, description: String, status: String) {
    Column(Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(16.dp)).padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) { Text(title, fontWeight = FontWeight.Bold, fontSize = 16.sp); Spacer(Modifier.weight(1f)); Text(status, color = Purple, fontSize = 10.sp, fontWeight = FontWeight.SemiBold) }
        Spacer(Modifier.height(6.dp)); Text(description, color = Muted, fontSize = 12.sp, lineHeight = 18.sp)
    }
}
