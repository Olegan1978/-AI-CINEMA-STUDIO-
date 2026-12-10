package com.aicinema.studio

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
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

private val Night = Color(0xFF10131B)
private val Panel = Color(0xFF1B2130)
private val Accent = Color(0xFF8B7CFF)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { CinemaApp() }
    }
}

@Composable
fun CinemaApp() {
    var page by remember { mutableStateOf("Главная") }
    var projectName by remember { mutableStateOf("") }
    var showCreate by remember { mutableStateOf(false) }
    MaterialTheme(colorScheme = darkColorScheme(
        background = Night, surface = Panel, primary = Accent,
        onBackground = Color.White, onSurface = Color.White
    )) {
        Scaffold(containerColor = Night, bottomBar = {
            NavigationBar(containerColor = Panel) {
                listOf("Главная", "Проекты", "Персонажи", "Настройки").forEach { item ->
                    NavigationBarItem(
                        selected = page == item, onClick = { page = item },
                        icon = { Icon(
                            when(item) {
                                "Главная" -> Icons.Default.Home
                                "Проекты" -> Icons.Default.Movie
                                "Персонажи" -> Icons.Default.People
                                else -> Icons.Default.Settings
                            }, contentDescription = item
                        ) },
                        label = { Text(item) }
                    )
                }
            }
        }) { padding ->
            when(page) {
                "Проекты" -> ProjectsScreen(projectName, { projectName = it }, { showCreate = true }, padding)
                "Персонажи" -> SimpleScreen("Character Studio", "Здесь будет библиотека персонажей и закрепление внешности.", padding)
                "Настройки" -> SimpleScreen("Настройки студии", "Формат экспорта: 1920 × 1080 (16:9)\nКачество: Full HD\nЯзык интерфейса: Русский", padding)
                else -> HomeScreen(padding, onCreate = { showCreate = true }, onOpenProjects = { page = "Проекты" })
            }
            if (showCreate) {
                AlertDialog(
                    onDismissRequest = { showCreate = false },
                    title = { Text("Новый фильм") },
                    text = { OutlinedTextField(value = projectName, onValueChange = { projectName = it }, label = { Text("Название проекта") }) },
                    confirmButton = { TextButton(onClick = { showCreate = false; page = "Проекты" }) { Text("Создать") } },
                    dismissButton = { TextButton(onClick = { showCreate = false }) { Text("Отмена") } }
                )
            }
        }
    }
}

@Composable
fun HomeScreen(padding: PaddingValues, onCreate: () -> Unit, onOpenProjects: () -> Unit) {
    LazyColumn(Modifier.fillMaxSize().padding(padding).padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item {
            Text("AI CINEMA STUDIO", color = Accent, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Text("Твоя персональная\nAI-киностудия", color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold)
            Text("От идеи до готового фильма.", color = Color.LightGray)
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(22.dp)) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("НОВЫЙ ПРОЕКТ", color = Accent, fontWeight = FontWeight.Bold)
                    Text("Создай историю, собери сцены и подготовь фильм к монтажу.")
                    Button(onClick = onCreate, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Default.Add, null); Spacer(Modifier.width(8.dp)); Text("Создать фильм") }
                }
            }
        }
        item { Text("РАБОЧИЕ МОДУЛИ", color = Color.LightGray, fontWeight = FontWeight.Bold) }
        item { ModuleCard("Cinema Director", "Сценарий, сюжет, диалоги", Icons.Default.EditNote) }
        item { ModuleCard("Character Studio", "Персонажи и постоянная внешность", Icons.Default.Face) }
        item { ModuleCard("Scene Generator", "Раскадровка и план сцен", Icons.Default.ViewCarousel) }
        item { ModuleCard("Video Engine", "Подключение AI-видеомоделей", Icons.Default.Videocam) }
        item { ModuleCard("Cinema Editor", "Монтаж, звук и экспорт Full HD", Icons.Default.Movie) }
        item { OutlinedButton(onClick = onOpenProjects, modifier = Modifier.fillMaxWidth()) { Text("Открыть мои проекты") } }
    }
}

@Composable
fun ModuleCard(title: String, subtitle: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(16.dp)) {
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = Accent, modifier = Modifier.size(30.dp))
            Spacer(Modifier.width(14.dp))
            Column { Text(title, fontWeight = FontWeight.Bold); Text(subtitle, color = Color.LightGray, fontSize = 12.sp) }
        }
    }
}

@Composable
fun ProjectsScreen(name: String, onName: (String) -> Unit, onCreate: () -> Unit, padding: PaddingValues) {
    Column(Modifier.fillMaxSize().padding(padding).padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("Мои фильмы", fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Text("Проекты будут сохраняться на устройстве.", color = Color.LightGray)
        OutlinedTextField(value = name, onValueChange = onName, label = { Text("Название нового проекта") }, modifier = Modifier.fillMaxWidth())
        Button(onClick = onCreate, modifier = Modifier.fillMaxWidth()) { Text("Создать проект") }
        Text("Пока проектов нет", color = Color.Gray)
    }
}

@Composable
fun SimpleScreen(title: String, description: String, padding: PaddingValues) {
    Column(Modifier.fillMaxSize().padding(padding).padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(title, fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Text(description, color = Color.LightGray)
    }
}
