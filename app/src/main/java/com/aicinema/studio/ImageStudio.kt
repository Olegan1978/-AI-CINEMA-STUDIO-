package com.aicinema.studio

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

private val ImagePanel = Color(0xFF1B2130)
private val ImageAccent = Color(0xFF8B7CFF)

private data class SavedImagePrompt(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val prompt: String,
    val ratio: String
)

private object ImagePromptStore {
    private const val PREFS = "ai_cinema_image_prompts"
    private const val KEY = "saved_prompts"

    fun load(context: Context): List<SavedImagePrompt> = try {
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY, "[]") ?: "[]"
        val array = JSONArray(raw)
        (0 until array.length()).map { index ->
            val item = array.getJSONObject(index)
            SavedImagePrompt(
                id = item.optString("id", UUID.randomUUID().toString()),
                title = item.optString("title", "Промпт"),
                prompt = item.optString("prompt", ""),
                ratio = item.optString("ratio", "16:9")
            )
        }
    } catch (_: Exception) { emptyList() }

    fun save(context: Context, prompts: List<SavedImagePrompt>) {
        val array = JSONArray()
        prompts.forEach { prompt ->
            array.put(JSONObject().apply {
                put("id", prompt.id)
                put("title", prompt.title)
                put("prompt", prompt.prompt)
                put("ratio", prompt.ratio)
            })
        }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString(KEY, array.toString()).apply()
    }
}

@Composable
fun ImageStudioScreen(
    onBack: () -> Unit,
    padding: PaddingValues
) {
    val context = LocalContext.current
    val savedPrompts = remember {
        mutableStateListOf<SavedImagePrompt>().apply { addAll(ImagePromptStore.load(context)) }
    }
    var subject by remember { mutableStateOf("") }
    var action by remember { mutableStateOf("") }
    var environment by remember { mutableStateOf("") }
    var visualStyle by remember { mutableStateOf("Кинематографичный реализм") }
    var camera by remember { mutableStateOf("Средний план, объектив 35 мм") }
    var lighting by remember { mutableStateOf("Объёмный кинематографичный свет") }
    var ratio by remember { mutableStateOf("16:9") }
    var notice by remember { mutableStateOf("") }

    val prompt = listOf(
        subject.takeIf { it.isNotBlank() }?.let { "Главный объект: $it" },
        action.takeIf { it.isNotBlank() }?.let { "Действие: $it" },
        environment.takeIf { it.isNotBlank() }?.let { "Окружение: $it" },
        "Визуальный стиль: $visualStyle",
        "Камера: $camera",
        "Освещение: $lighting",
        "Формат кадра: $ratio",
        "Высокая детализация, цельная композиция, профессиональное качество изображения."
    ).filterNotNull().joinToString(". ")

    fun persistPrompts() = ImagePromptStore.save(context, savedPrompts)
    fun copyText(text: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("AI CINEMA STUDIO prompt", text))
        notice = "Промпт скопирован. Его можно вставить в выбранную AI-модель."
    }

    Column(Modifier.fillMaxSize().padding(padding)) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Назад")
            }
            Column(Modifier.weight(1f)) {
                Text("Image Studio", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text("Подготовка кадров и визуальных референсов", color = Color.LightGray, style = MaterialTheme.typography.bodySmall)
            }
        }

        LazyColumn(
            Modifier.fillMaxSize().padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = ImagePanel), shape = RoundedCornerShape(18.dp)) {
                    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("СОЗДАНИЕ КАДРА", color = ImageAccent, fontWeight = FontWeight.Bold)
                        OutlinedTextField(
                            value = subject,
                            onValueChange = { subject = it },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("Кто или что в кадре?") },
                            placeholder = { Text("Например: главный герой в кожаной куртке") }
                        )
                        OutlinedTextField(
                            value = action,
                            onValueChange = { action = it },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("Что происходит?") },
                            placeholder = { Text("Например: идёт по мокрой ночной улице") }
                        )
                        OutlinedTextField(
                            value = environment,
                            onValueChange = { environment = it },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("Место и окружение") },
                            placeholder = { Text("Например: старый город, неоновые вывески, дождь") }
                        )
                    }
                }
            }
            item {
                Card(colors = CardDefaults.cardColors(containerColor = ImagePanel), shape = RoundedCornerShape(18.dp)) {
                    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("ВИЗУАЛЬНЫЕ НАСТРОЙКИ", color = ImageAccent, fontWeight = FontWeight.Bold)
                        Text("Стиль изображения", fontWeight = FontWeight.Medium)
                        listOf("Кинематографичный реализм", "3D-анимация", "Аниме", "Фэнтези", "Неоновый нуар").forEach { option ->
                            FilterChip(
                                selected = visualStyle == option,
                                onClick = { visualStyle = option },
                                label = { Text(option) }
                            )
                        }
                        OutlinedTextField(
                            value = camera,
                            onValueChange = { camera = it },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("План и камера") }
                        )
                        OutlinedTextField(
                            value = lighting,
                            onValueChange = { lighting = it },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("Освещение") }
                        )
                        Text("Формат кадра", fontWeight = FontWeight.Medium)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("16:9", "9:16", "1:1").forEach { option ->
                                FilterChip(
                                    selected = ratio == option,
                                    onClick = { ratio = option },
                                    label = { Text(option) }
                                )
                            }
                        }
                    }
                }
            }
            item {
                Card(colors = CardDefaults.cardColors(containerColor = ImagePanel), shape = RoundedCornerShape(18.dp)) {
                    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("ГОТОВЫЙ ПРОМПТ", color = ImageAccent, fontWeight = FontWeight.Bold)
                        Text(prompt, color = Color.White, style = MaterialTheme.typography.bodyMedium)
                        Button(onClick = { copyText(prompt) }, modifier = Modifier.fillMaxWidth()) {
                            Icon(Icons.Default.ContentCopy, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Копировать промпт")
                        }
                        OutlinedButton(
                            onClick = {
                                val item = SavedImagePrompt(
                                    title = subject.trim().take(48).ifBlank { "Новый кадр" },
                                    prompt = prompt,
                                    ratio = ratio
                                )
                                savedPrompts.add(0, item)
                                persistPrompts()
                                notice = "Промпт сохранён в библиотеке."
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Save, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Сохранить в библиотеку")
                        }
                        if (notice.isNotBlank()) Text(notice, color = ImageAccent, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
            item {
                Text("БИБЛИОТЕКА ПРОМПТОВ · ${savedPrompts.size}", color = ImageAccent, fontWeight = FontWeight.Bold)
            }
            if (savedPrompts.isEmpty()) {
                item { Text("Сохранённые промпты появятся здесь.", color = Color.LightGray) }
            } else {
                items(savedPrompts, key = { it.id }) { saved ->
                    Card(colors = CardDefaults.cardColors(containerColor = ImagePanel), shape = RoundedCornerShape(14.dp)) {
                        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(saved.title, fontWeight = FontWeight.Bold)
                                    Text("Формат ${saved.ratio}", color = Color.LightGray, style = MaterialTheme.typography.bodySmall)
                                }
                                IconButton(onClick = {
                                    savedPrompts.removeAll { it.id == saved.id }
                                    persistPrompts()
                                }) {
                                    Icon(Icons.Default.DeleteOutline, contentDescription = "Удалить", tint = Color.LightGray)
                                }
                            }
                            Text(saved.prompt, maxLines = 4, color = Color.LightGray, style = MaterialTheme.typography.bodySmall)
                            OutlinedButton(onClick = { copyText(saved.prompt) }, modifier = Modifier.fillMaxWidth()) {
                                Icon(Icons.Default.ContentCopy, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text("Копировать")
                            }
                        }
                    }
                }
            }
            item {
                Card(colors = CardDefaults.cardColors(containerColor = ImagePanel), shape = RoundedCornerShape(14.dp)) {
                    Text(
                        "Важно: эта версия собирает, копирует и хранит промпты. Само создание изображений пока не подключено. Для него нужен выбранный AI-провайдер и защищённый сервер — секретные ключи нельзя встраивать в APK.",
                        Modifier.padding(14.dp),
                        color = Color.LightGray,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }
}
