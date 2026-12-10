package com.aicinema.studio

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun OnePromptStudioScreen(
    onBack: () -> Unit,
    onCreateProject: (String, String, String) -> Unit,
    padding: PaddingValues
) {
    val context = LocalContext.current
    var brief by remember { mutableStateOf("") }
    var ratio by remember { mutableStateOf("16:9") }
    var duration by remember { mutableStateOf("10 минут") }
    var genre by remember { mutableStateOf("Определить по описанию") }
    var copied by remember { mutableStateOf(false) }

    val title = brief.lineSequence().firstOrNull()?.trim()
        ?.take(48)?.ifBlank { "Новый фильм" } ?: "Новый фильм"

    val masterPrompt = """
Ты — профессиональная команда кинопроизводства: сценарист, режиссёр, кастинг-директор и художник-постановщик.
На основе единого описания ниже подготовь полный производственный пакет фильма.

ИСХОДНОЕ ОПИСАНИЕ:
$brief

ПАРАМЕТРЫ:
Жанр: $genre
Целевая длительность: $duration
Формат кадра: $ratio

СОЗДАЙ РЕЗУЛЬТАТ СТРОГО ПО РАЗДЕЛАМ:
1. КОНЦЕПЦИЯ: название, логлайн, жанр, атмосфера и краткий синопсис.
2. ПЕРСОНАЖИ: полный список главных и второстепенных героев. Для каждого укажи имя, роль, возраст, неизменные черты лица и телосложения, причёску, одежду, голос, манеру речи, характер и мотивацию. Не меняй внешность одного персонажа между сценами.
3. СЦЕНАРИЙ: последовательный сценарий с действиями и естественными диалогами.
4. СПИСОК СЦЕН: разбей фильм на логичные сцены в правильном порядке. Для каждой укажи номер, название, длительность, место, время суток, атмосферу, участвующих персонажей, действие, диалоги, план камеры, движение камеры, свет и визуальные эффекты.
5. НЕПРЕРЫВНОСТЬ: отдельная таблица/список постоянных деталей внешности, одежды, реквизита и локаций, которые нельзя менять.
6. ЗВУК: музыка, фоновые шумы, эффекты и требования к голосам.
7. ПРОИЗВОДСТВЕННЫЕ ПРОМПТЫ: отдельный готовый визуальный промпт для каждой сцены, с повторением неизменных описаний персонажей для сохранения их внешности.

Не пропускай разделы. Не ограничивайся общими фразами. Сохраняй причинно-следственную связь, непрерывность сюжета и единый визуальный стиль. Если исходных деталей недостаточно, придумай подходящие решения, не задавая дополнительных вопросов.
""".trimIndent()

    fun copyPrompt() {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("AI CINEMA STUDIO — master prompt", masterPrompt))
        copied = true
    }

    Column(Modifier.fillMaxSize().padding(padding)) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Назад") }
            Column(Modifier.weight(1f)) {
                Text("Фильм одним промптом", fontSize = 21.sp, fontWeight = FontWeight.Bold)
                Text("Одна идея — весь план производства", color = Color.LightGray, fontSize = 12.sp)
            }
        }
        LazyColumn(
            Modifier.fillMaxSize().padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF1B2130)), shape = RoundedCornerShape(18.dp)) {
                    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("ОПИШИ СВОЙ ФИЛЬМ", color = Color(0xFF8B7CFF), fontWeight = FontWeight.Bold)
                        OutlinedTextField(
                            value = brief,
                            onValueChange = { brief = it; copied = false },
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 7,
                            placeholder = { Text("Напиши своими словами: о чём фильм, кто герои, что происходит, какие эмоции и события ты хочешь увидеть. Можно подробно, можно коротко — остальное дополним.") },
                            label = { Text("Единый промпт фильма") }
                        )
                        Text("Не нужно отдельно заводить персонажей и расписывать каждую сцену на этом этапе.", color = Color.LightGray, fontSize = 12.sp)
                    }
                }
            }
            item {
                Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF1B2130)), shape = RoundedCornerShape(18.dp)) {
                    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("ПАРАМЕТРЫ ФИЛЬМА", color = Color(0xFF8B7CFF), fontWeight = FontWeight.Bold)
                        Text("Длительность")
                        listOf("5 минут", "10 минут", "30 минут", "60 минут").forEach { value ->
                            FilterChip(selected = duration == value, onClick = { duration = value }, label = { Text(value) })
                        }
                        Text("Формат кадра")
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("16:9", "9:16").forEach { value ->
                                FilterChip(selected = ratio == value, onClick = { ratio = value }, label = { Text(value) })
                            }
                        }
                        OutlinedTextField(
                            value = genre,
                            onValueChange = { genre = it },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("Жанр (необязательно)") },
                            singleLine = true
                        )
                    }
                }
            }
            item {
                Button(
                    onClick = { copyPrompt() },
                    enabled = brief.isNotBlank(),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.ContentCopy, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(if (copied) "Мастер-промпт скопирован" else "Скопировать единый мастер-промпт")
                }
                OutlinedButton(
                    onClick = { onCreateProject(title, brief, ratio) },
                    enabled = brief.isNotBlank(),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Movie, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Сохранить как проект фильма")
                }
            }
            item {
                Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF1B2130)), shape = RoundedCornerShape(14.dp)) {
                    Text(
                        "Честно о текущем этапе: экран сохраняет твою идею и формирует единый подробный запрос, который можно отправить AI-модели. Автоматически создавать карточки персонажей и сцены прямо внутри приложения он начнёт после подключения AI-провайдера и импорта структурированного ответа. Я не буду выдавать обычный шаблон за работающую AI-генерацию.",
                        Modifier.padding(14.dp),
                        color = Color.LightGray,
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}
