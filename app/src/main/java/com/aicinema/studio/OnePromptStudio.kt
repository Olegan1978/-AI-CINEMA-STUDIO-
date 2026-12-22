package com.aicinema.studio

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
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
import kotlinx.coroutines.launch

@Composable
fun OnePromptStudioScreen(
    onBack: () -> Unit,
    onCreateProject: (String, String, String, String) -> String,
    padding: PaddingValues
) {
    val context = LocalContext.current
    var brief by remember { mutableStateOf("") }
    var ratio by remember { mutableStateOf("16:9") }
    var duration by remember { mutableStateOf("10 минут") }
    var genre by remember { mutableStateOf("Определить по описанию") }
    var copied by remember { mutableStateOf(false) }
    var productionJson by remember { mutableStateOf("") }
    var importStatus by remember { mutableStateOf("") }
    var endpoint by remember { mutableStateOf("https://api.openai.com/v1/chat/completions") }
    var model by remember { mutableStateOf("gpt-4o-mini") }
    var apiKey by remember { mutableStateOf("") }
    var generating by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    LaunchedEffect(Unit) {
        AiProviderStore.load(context)?.let {
            endpoint = it.endpoint
            model = it.model
            apiKey = it.apiKey
        }
    }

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

СОЗДАЙ ПОЛНЫЙ ПРОИЗВОДСТВЕННЫЙ ПАКЕТ. ВАЖНО: верни ТОЛЬКО валидный JSON, без Markdown, пояснений и тройных кавычек.
Структура ответа:
{
  "title": "Название фильма",
  "logline": "Краткий логлайн",
  "genre": "Жанр",
  "synopsis": "Синопсис",
  "script": "Полный сценарий с действиями и диалогами",
  "characters": [
    {
      "name": "Имя",
      "role": "Роль в фильме",
      "age": "Возраст",
      "appearance": "Неизменное подробное описание лица, телосложения, волос и особых примет",
      "clothing": "Постоянная одежда и аксессуары",
      "voice": "Тембр и манера речи",
      "personality": "Характер и мотивация",
      "notes": "Дополнительные детали непрерывности"
    }
  ],
  "scenes": [
    {
      "title": "Название сцены",
      "location": "Место действия",
      "timeOfDay": "Время суток и атмосфера",
      "duration": "Длительность сцены",
      "action": "Подробное действие и события",
      "dialogue": "Диалоги с именами говорящих",
      "camera": "План, объектив, движение камеры, свет и эффекты",
      "shots": [
        {
          "shotNumber": 1,
          "title": "Название кадра",
          "duration": "5 сек",
          "startTime": "00:00-00:05",
          "action": "Что конкретно происходит в этом кадре",
          "composition": "Расположение персонажей и объектов в кадре, передний и задний план",
          "camera": "Движение камеры, объектив и фокусировка",
          "angle": "Крупность и ракурс",
          "lighting": "Свет, цвет и атмосфера",
          "imagePrompt": "Самостоятельный подробный промпт для создания исходного изображения кадра",
          "videoPrompt": "Самостоятельный промпт для анимации кадра: движение персонажей, объектов и камеры",
          "dialogue": "Реплика или пустая строка",
          "sound": "Музыка, шумы и звуковые эффекты"
        }
      ]
    }
  ]
}
Требования к содержанию:
- Создай достаточно сцен, чтобы покрыть выбранную длительность фильма; не ограничивайся 3–5 сценами для длинного фильма.
- Персонажи должны сохранять одну и ту же внешность, одежду, голос и характер во всех сценах.
- Соблюдай причинно-следственную связь, развитие конфликта и завершённую концовку.
- В каждой сцене подробно укажи участвующих персонажей внутри поля action или dialogue.
- ОБЯЗАТЕЛЬНО создай массив shots внутри КАЖДОЙ сцены. Не оставляй сцену без раскадровки.
- Разбей фильм на последовательные кинематографические кадры: обычно 3–8 кадров на сцену, для длинных сцен больше; количество кадров должно соответствовать длительности и сложности действия.
- Для каждого кадра обязательно заполни shotNumber, duration, startTime, action, composition, camera, angle, lighting, imagePrompt и videoPrompt. Не используй общие или одинаковые промпты для всех кадров.
- Таймкоды кадров должны идти последовательно без пропусков и пересечений, а сумма длительности кадров сцены должна быть близка к duration этой сцены.
- В imagePrompt подробно зафиксируй внешность и одежду участвующих персонажей, окружение, композицию, формат $ratio и визуальный стиль.
- В videoPrompt укажи конкретное движение, направление, темп, мимику, физику объектов и движение камеры; не описывай только статичную картинку.
- Сохраняй непрерывность персонажей, реквизита, освещения и географии локации между соседними кадрами.
- Не пропускай ключевые события и не заменяй сценарий общими фразами.
- Если деталей недостаточно, придумай логичные решения самостоятельно.
""".trimIndent()

    fun copyPrompt() {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("AI CINEMA STUDIO — master prompt", masterPrompt))
        copied = true
    }

    fun sharePrompt() {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "Создание фильма — AI CINEMA STUDIO")
            putExtra(Intent.EXTRA_TEXT, masterPrompt)
        }
        context.startActivity(Intent.createChooser(intent, "Передать промпт в ИИ"))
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
                        Text("ПОДКЛЮЧЕНИЕ AI API", color = Color(0xFF8B7CFF), fontWeight = FontWeight.Bold)
                        OutlinedTextField(value = endpoint, onValueChange = { endpoint = it }, modifier = Modifier.fillMaxWidth(), label = { Text("HTTPS endpoint /v1/chat/completions") }, singleLine = true)
                        OutlinedTextField(value = model, onValueChange = { model = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Модель") }, singleLine = true)
                        OutlinedTextField(value = apiKey, onValueChange = { apiKey = it }, modifier = Modifier.fillMaxWidth(), label = { Text("API-ключ") }, singleLine = true)
                        Text("Ключ шифруется Android Keystore на устройстве. Нужен провайдер с совместимым Chat Completions API; видеогенерация подключается отдельным модулем.", color = Color.LightGray, fontSize = 12.sp)
                        OutlinedButton(onClick = {
                            try {
                                AiProviderStore.save(context, AiProviderConfig(endpoint, model, apiKey))
                                importStatus = "Настройки API сохранены в зашифрованном виде."
                            } catch (e: Exception) { importStatus = "Не удалось сохранить настройки: " + (e.message ?: "ошибка") }
                        }, modifier = Modifier.fillMaxWidth()) { Text("Сохранить настройки API") }
                        Button(
                            onClick = {
                                generating = true
                                importStatus = "Отправляю идею модели..."
                                scope.launch {
                                    try {
                                        val config = AiProviderConfig(endpoint, model, apiKey)
                                        AiProviderStore.save(context, config)
                                        val answer = AiProductionClient.generate(config, masterPrompt)
                                        productionJson = answer
                                        importStatus = "Ответ получен. Автоматически создаю фильм, персонажей и раскадровку..."
                                        val result = onCreateProject(title, brief, ratio, answer)
                                        importStatus = result
                                    } catch (e: Exception) {
                                        importStatus = e.message ?: "Не удалось получить ответ от API."
                                    } finally { generating = false }
                                }
                            },
                            enabled = brief.isNotBlank() && apiKey.isNotBlank() && model.isNotBlank() && !generating,
                            modifier = Modifier.fillMaxWidth()
                        ) { Text(if (generating) "Генерирую сценарий..." else "Сгенерировать сценарий в приложении") }
                    }
                }
            }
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
                        Text("Это описание идеи, а не команда для встроенного генератора. Ниже есть кнопка передачи готового мастер-промпта во внешнее приложение ИИ.", color = Color.LightGray, fontSize = 12.sp)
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
                Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF1B2130)), shape = RoundedCornerShape(18.dp)) {
                    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("ИМПОРТ РЕЗУЛЬТАТА AI", color = Color(0xFF8B7CFF), fontWeight = FontWeight.Bold)
                        Text("Скопируй JSON-ответ модели и вставь сюда. Персонажи, сцены и покадровая раскадровка будут созданы автоматически и привязаны к этому фильму.", color = Color.LightGray, fontSize = 12.sp)
                        OutlinedTextField(
                            value = productionJson,
                            onValueChange = { productionJson = it; importStatus = "" },
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 6,
                            label = { Text("JSON-ответ AI") },
                            placeholder = { Text("{ \"title\": \"...\", \"characters\": [...], \"scenes\": [...] }") }
                        )
                        if (importStatus.isNotBlank()) {
                            Text(importStatus, color = Color(0xFFB8AFFF), fontSize = 12.sp)
                        }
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
                    onClick = { sharePrompt() },
                    enabled = brief.isNotBlank(),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Movie, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Отправить промпт в ChatGPT / другой ИИ")
                }
                OutlinedButton(
                    onClick = {
                        importStatus = onCreateProject(title, brief, ratio, productionJson.trim())
                    },
                    enabled = brief.isNotBlank(),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Movie, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(if (productionJson.isBlank()) "Сохранить только проект (без генерации)" else "Импортировать фильм, персонажей и раскадровку")
                }
            }
            item {
                Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF1B2130)), shape = RoundedCornerShape(14.dp)) {
                    Text(
                        "ВАЖНО: простая вставка текста в верхнее поле ничего не генерирует. Нажми «Отправить промпт в ChatGPT / другой ИИ» и выбери приложение ИИ в меню отправки. Получи от него полный ответ в формате JSON, скопируй ответ, вернись сюда и вставь его в поле «JSON-ответ AI». Затем нажми «Импортировать сценарий, героев и сцены». Кнопка сохранения проекта без JSON только создаёт пустую заготовку. Прямая генерация внутри этой версии ещё не подключена.",
                        Modifier.padding(14.dp),
                        color = Color.LightGray,
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}
