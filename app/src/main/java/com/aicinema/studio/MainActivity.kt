package com.aicinema.studio

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

private val Night = Color(0xFF10131B)
private val Panel = Color(0xFF1B2130)
private val Accent = Color(0xFF8B7CFF)

data class FilmProject(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val idea: String = "",
    val script: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)

private object ProjectStore {
    private const val PREFS = "ai_cinema_projects"
    private const val KEY = "projects"

    fun load(context: Context): List<FilmProject> {
        return try {
            val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, "[]") ?: "[]"
            val array = JSONArray(raw)
            (0 until array.length()).map { i ->
                val item = array.getJSONObject(i)
                FilmProject(
                    id = item.optString("id", UUID.randomUUID().toString()),
                    title = item.optString("title", "Без названия"),
                    idea = item.optString("idea", ""),
                    script = item.optString("script", ""),
                    updatedAt = item.optLong("updatedAt", System.currentTimeMillis())
                )
            }
        } catch (_: Exception) { emptyList() }
    }

    fun save(context: Context, projects: List<FilmProject>) {
        val array = JSONArray()
        projects.forEach { project ->
            array.put(JSONObject().apply {
                put("id", project.id)
                put("title", project.title)
                put("idea", project.idea)
                put("script", project.script)
                put("updatedAt", project.updatedAt)
            })
        }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString(KEY, array.toString()).apply()
    }
}


data class FilmCharacter(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val role: String = "",
    val age: String = "",
    val appearance: String = "",
    val clothing: String = "",
    val voice: String = "",
    val personality: String = "",
    val notes: String = ""
)

private object CharacterStore {
    private const val PREFS = "ai_cinema_characters"
    private const val KEY = "characters"

    fun load(context: Context): List<FilmCharacter> = try {
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, "[]") ?: "[]"
        val array = JSONArray(raw)
        (0 until array.length()).map { i ->
            val item = array.getJSONObject(i)
            FilmCharacter(
                id = item.optString("id", UUID.randomUUID().toString()),
                name = item.optString("name", "Персонаж"),
                role = item.optString("role", ""),
                age = item.optString("age", ""),
                appearance = item.optString("appearance", ""),
                clothing = item.optString("clothing", ""),
                voice = item.optString("voice", ""),
                personality = item.optString("personality", ""),
                notes = item.optString("notes", "")
            )
        }
    } catch (_: Exception) { emptyList() }

    fun save(context: Context, characters: List<FilmCharacter>) {
        val array = JSONArray()
        characters.forEach { character ->
            array.put(JSONObject().apply {
                put("id", character.id)
                put("name", character.name)
                put("role", character.role)
                put("age", character.age)
                put("appearance", character.appearance)
                put("clothing", character.clothing)
                put("voice", character.voice)
                put("personality", character.personality)
                put("notes", character.notes)
            })
        }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString(KEY, array.toString()).apply()
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { CinemaApp() }
    }
}

@Composable
fun CinemaApp() {
    val context = androidx.compose.ui.platform.LocalContext.current
    val projects = remember { mutableStateListOf<FilmProject>().apply { addAll(ProjectStore.load(context)) } }
    var page by remember { mutableStateOf("Главная") }
    var selectedId by remember { mutableStateOf<String?>(null) }
    var draftName by remember { mutableStateOf("") }
    var showCreate by remember { mutableStateOf(false) }
    val characters = remember { mutableStateListOf<FilmCharacter>().apply { addAll(CharacterStore.load(context)) } }
    var selectedCharacterId by remember { mutableStateOf<String?>(null) }
    var draftCharacterName by remember { mutableStateOf("") }
    var showCreateCharacter by remember { mutableStateOf(false) }


    fun persist() = ProjectStore.save(context, projects)
    fun persistCharacters() = CharacterStore.save(context, characters)
    fun createCharacter() {
        val character = FilmCharacter(name = draftCharacterName.trim().ifBlank { "Новый персонаж" })
        characters.add(0, character)
        persistCharacters()
        selectedCharacterId = character.id
        draftCharacterName = ""
        showCreateCharacter = false
        page = "Карточка персонажа"
    }
    fun updateCharacter(updated: FilmCharacter) {
        val index = characters.indexOfFirst { it.id == updated.id }
        if (index >= 0) characters[index] = updated
        persistCharacters()
    }

    fun createProject() {
        val title = draftName.trim().ifBlank { "Новый фильм" }
        val project = FilmProject(title = title)
        projects.add(0, project)
        persist()
        selectedId = project.id
        draftName = ""
        showCreate = false
        page = "Редактор"
    }
    fun updateProject(updated: FilmProject) {
        val index = projects.indexOfFirst { it.id == updated.id }
        if (index >= 0) projects[index] = updated.copy(updatedAt = System.currentTimeMillis())
        persist()
    }

    MaterialTheme(colorScheme = darkColorScheme(
        background = Night, surface = Panel, primary = Accent,
        onBackground = Color.White, onSurface = Color.White
    )) {
        Scaffold(containerColor = Night, bottomBar = {
            NavigationBar(containerColor = Panel) {
                listOf("Главная", "Проекты", "Персонажи", "Настройки").forEach { item ->
                    NavigationBarItem(
                        selected = page == item || (page == "Редактор" && item == "Проекты"),
                        onClick = { page = item; selectedId = null },
                        icon = { Icon(when(item) {
                            "Главная" -> Icons.Default.Home
                            "Проекты" -> Icons.Default.Movie
                            "Персонажи" -> Icons.Default.People
                            else -> Icons.Default.Settings
                        }, contentDescription = item) },
                        label = { Text(item) }
                    )
                }
            }
        }) { padding ->
            when (page) {
                "Проекты" -> ProjectsScreen(
                    projects = projects,
                    onCreate = { showCreate = true },
                    onOpen = { selectedId = it; page = "Редактор" },
                    onDelete = { id -> projects.removeAll { it.id == id }; persist() },
                    padding = padding
                )
                "Редактор" -> {
                    val current = projects.firstOrNull { it.id == selectedId }
                    if (current != null) ProjectEditor(
                        project = current,
                        onChange = ::updateProject,
                        onBack = { page = "Проекты"; selectedId = null },
                        padding = padding
                    ) else {
                        SimpleScreen("Проект не найден", "Вернитесь к списку проектов.", padding)
                    }
                }
                "Персонажи" -> CharactersScreen(
                    characters = characters,
                    onCreate = { showCreateCharacter = true },
                    onOpen = { selectedCharacterId = it; page = "Карточка персонажа" },
                    onDelete = { id -> characters.removeAll { it.id == id }; persistCharacters() },
                    padding = padding
                )
                "Карточка персонажа" -> {
                    val current = characters.firstOrNull { it.id == selectedCharacterId }
                    if (current != null) CharacterEditor(
                        character = current,
                        onChange = ::updateCharacter,
                        onBack = { page = "Персонажи"; selectedCharacterId = null },
                        padding = padding
                    ) else SimpleScreen("Персонаж не найден", "Вернитесь в библиотеку персонажей.", padding)
                }
                "Настройки" -> SimpleScreen(
                    "Настройки студии",
                    "Формат проекта: 16:9\nЦелевое разрешение: 1920 × 1080 (Full HD)\nЯзык интерфейса: Русский\n\nПроекты сохраняются локально на этом устройстве.",
                    padding
                )
                else -> HomeScreen(
                    padding = padding,
                    projectCount = projects.size,
                    onCreate = { showCreate = true },
                    onOpenProjects = { page = "Проекты" }
                )
            }

            if (showCreateCharacter) {
                AlertDialog(
                    onDismissRequest = { showCreateCharacter = false },
                    title = { Text("Новый персонаж") },
                    text = {
                        OutlinedTextField(
                            value = draftCharacterName,
                            onValueChange = { draftCharacterName = it },
                            singleLine = true,
                            label = { Text("Имя персонажа") }
                        )
                    },
                    confirmButton = { TextButton(onClick = ::createCharacter) { Text("Создать") } },
                    dismissButton = { TextButton(onClick = { showCreateCharacter = false }) { Text("Отмена") } }
                )
            }

            if (showCreate) {
                AlertDialog(
                    onDismissRequest = { showCreate = false },
                    title = { Text("Новый фильм") },
                    text = {
                        OutlinedTextField(
                            value = draftName,
                            onValueChange = { draftName = it },
                            singleLine = true,
                            label = { Text("Название проекта") }
                        )
                    },
                    confirmButton = { TextButton(onClick = ::createProject) { Text("Создать") } },
                    dismissButton = { TextButton(onClick = { showCreate = false }) { Text("Отмена") } }
                )
            }
        }
    }
}

@Composable
fun HomeScreen(
    padding: PaddingValues,
    projectCount: Int,
    onCreate: () -> Unit,
    onOpenProjects: () -> Unit
) {
    LazyColumn(
        Modifier.fillMaxSize().padding(padding).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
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
                    Button(onClick = onCreate, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Default.Add, null)
                        Spacer(Modifier.width(8.dp))
                        Text("Создать фильм")
                    }
                }
            }
        }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("МОИ ПРОЕКТЫ", color = Color.LightGray, fontWeight = FontWeight.Bold)
                Text("$projectCount", color = Accent, fontWeight = FontWeight.Bold)
            }
        }
        item { OutlinedButton(onClick = onOpenProjects, modifier = Modifier.fillMaxWidth()) { Text("Открыть проекты") } }
        item { Text("РАБОЧИЕ МОДУЛИ", color = Color.LightGray, fontWeight = FontWeight.Bold) }
        item { ModuleCard("Cinema Director", "Сценарий, сюжет, диалоги", Icons.Default.EditNote) }
        item { ModuleCard("Character Studio", "Персонажи и постоянная внешность", Icons.Default.Face) }
        item { ModuleCard("Scene Generator", "Раскадровка и план сцен", Icons.Default.ViewCarousel) }
        item { ModuleCard("Video Engine", "Подключение AI-видеомоделей", Icons.Default.Videocam) }
        item { ModuleCard("Cinema Editor", "Монтаж, звук и экспорт Full HD", Icons.Default.Movie) }
    }
}

@Composable
fun ModuleCard(title: String, subtitle: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(16.dp)) {
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = Accent, modifier = Modifier.size(30.dp))
            Spacer(Modifier.width(14.dp))
            Column {
                Text(title, fontWeight = FontWeight.Bold)
                Text(subtitle, color = Color.LightGray, fontSize = 12.sp)
            }
        }
    }
}

@Composable
fun ProjectsScreen(
    projects: List<FilmProject>,
    onCreate: () -> Unit,
    onOpen: (String) -> Unit,
    onDelete: (String) -> Unit,
    padding: PaddingValues
) {
    Column(Modifier.fillMaxSize().padding(padding).padding(20.dp)) {
        Text("Мои фильмы", fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Text("Проекты автоматически сохраняются на устройстве.", color = Color.LightGray)
        Spacer(Modifier.height(16.dp))
        Button(onClick = onCreate, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Default.Add, null)
            Spacer(Modifier.width(8.dp))
            Text("Создать проект")
        }
        Spacer(Modifier.height(16.dp))
        if (projects.isEmpty()) {
            Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                Text("Пока проектов нет. Создай свой первый фильм!", color = Color.Gray)
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(projects, key = { it.id }) { project ->
                    Card(
                        modifier = Modifier.fillMaxWidth().clickable { onOpen(project.id) },
                        colors = CardDefaults.cardColors(containerColor = Panel),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Row(
                            Modifier.fillMaxWidth().padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Movie, null, tint = Accent, modifier = Modifier.size(30.dp))
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(project.title, fontWeight = FontWeight.Bold)
                                Text(
                                    "Изменён: " + SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()).format(Date(project.updatedAt)),
                                    color = Color.LightGray,
                                    fontSize = 11.sp
                                )
                            }
                            IconButton(onClick = { onDelete(project.id) }) {
                                Icon(Icons.Default.DeleteOutline, contentDescription = "Удалить", tint = Color.LightGray)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProjectEditor(
    project: FilmProject,
    onChange: (FilmProject) -> Unit,
    onBack: () -> Unit,
    padding: PaddingValues
) {
    Column(Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp, vertical = 10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Назад") }
            Text("Редактор фильма", fontSize = 23.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.weight(1f))
            Icon(Icons.Default.CloudDone, contentDescription = "Сохранено", tint = Accent)
        }
        Text("Изменения сохраняются автоматически", color = Color.LightGray, fontSize = 12.sp)
        Spacer(Modifier.height(12.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            item {
                OutlinedTextField(
                    value = project.title,
                    onValueChange = { onChange(project.copy(title = it)) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text("Название фильма") }
                )
            }
            item {
                Text("ИДЕЯ И СИНОПСИС", color = Accent, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                OutlinedTextField(
                    value = project.idea,
                    onValueChange = { onChange(project.copy(idea = it)) },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 120.dp),
                    placeholder = { Text("О чём будет фильм? Опиши главную идею, жанр и сюжет...") },
                    minLines = 4
                )
            }
            item {
                Text("СЦЕНАРИЙ", color = Accent, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                OutlinedTextField(
                    value = project.script,
                    onValueChange = { onChange(project.copy(script = it)) },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 240.dp),
                    placeholder = { Text("Сцена 1 — место и время\nОписание действия...\n\nПерсонаж: реплика...") },
                    minLines = 8
                )
            }
            item {
                Card(colors = CardDefaults.cardColors(containerColor = Panel)) {
                    Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Info, null, tint = Accent)
                        Spacer(Modifier.width(10.dp))
                        Text("Это первая рабочая версия редактора. Генерация видео и AI-сценарист будут подключаться отдельными модулями.")
                    }
                }
            }
        }
    }
}


@Composable
fun CharactersScreen(
    characters: List<FilmCharacter>,
    onCreate: () -> Unit,
    onOpen: (String) -> Unit,
    onDelete: (String) -> Unit,
    padding: PaddingValues
) {
    Column(Modifier.fillMaxSize().padding(padding).padding(20.dp)) {
        Text("Библиотека персонажей", fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Text("Сохраняй внешность, одежду и голос героев для единообразия в сценах.", color = Color.LightGray)
        Spacer(Modifier.height(16.dp))
        Button(onClick = onCreate, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Default.PersonAdd, null)
            Spacer(Modifier.width(8.dp))
            Text("Добавить персонажа")
        }
        Spacer(Modifier.height(14.dp))
        if (characters.isEmpty()) {
            Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                Text("Пока персонажей нет. Создай первого героя фильма.", color = Color.Gray)
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(characters, key = { it.id }) { character ->
                    Card(
                        modifier = Modifier.fillMaxWidth().clickable { onOpen(character.id) },
                        colors = CardDefaults.cardColors(containerColor = Panel),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Person, null, tint = Accent, modifier = Modifier.size(32.dp))
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(character.name, fontWeight = FontWeight.Bold)
                                Text(character.role.ifBlank { "Роль не указана" }, color = Color.LightGray, fontSize = 12.sp)
                                if (character.appearance.isNotBlank()) {
                                    Text(character.appearance, color = Color.Gray, fontSize = 11.sp, maxLines = 2)
                                }
                            }
                            IconButton(onClick = { onDelete(character.id) }) {
                                Icon(Icons.Default.DeleteOutline, contentDescription = "Удалить", tint = Color.LightGray)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CharacterEditor(
    character: FilmCharacter,
    onChange: (FilmCharacter) -> Unit,
    onBack: () -> Unit,
    padding: PaddingValues
) {
    Column(Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp, vertical = 10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Назад") }
            Text("Карточка персонажа", fontSize = 21.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.weight(1f))
            Icon(Icons.Default.CloudDone, contentDescription = "Сохранено", tint = Accent)
        }
        Text("Все поля сохраняются автоматически на устройстве.", color = Color.LightGray, fontSize = 12.sp)
        Spacer(Modifier.height(10.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                OutlinedTextField(
                    value = character.name,
                    onValueChange = { onChange(character.copy(name = it)) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text("Имя персонажа") }
                )
            }
            item {
                OutlinedTextField(
                    value = character.role,
                    onValueChange = { onChange(character.copy(role = it)) },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Роль в фильме") },
                    placeholder = { Text("Главный герой, антагонист, эпизодический герой...") }
                )
            }
            item {
                OutlinedTextField(
                    value = character.age,
                    onValueChange = { onChange(character.copy(age = it)) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text("Возраст") }
                )
            }
            item {
                CharacterTextField("ВНЕШНОСТЬ И ПОСТОЯННЫЕ ЧЕРТЫ", character.appearance, { onChange(character.copy(appearance = it)) },
                    "Рост, телосложение, лицо, волосы, глаза, особые приметы...")
            }
            item {
                CharacterTextField("ОДЕЖДА И АКСЕССУАРЫ", character.clothing, { onChange(character.copy(clothing = it)) },
                    "Основной костюм, обувь, украшения и предметы...")
            }
            item {
                CharacterTextField("ГОЛОС И МАНЕРА РЕЧИ", character.voice, { onChange(character.copy(voice = it)) },
                    "Тембр, акцент, скорость речи, эмоциональная подача...")
            }
            item {
                CharacterTextField("ХАРАКТЕР", character.personality, { onChange(character.copy(personality = it)) },
                    "Черты характера, привычки, страхи, мотивация...")
            }
            item {
                CharacterTextField("ЗАМЕТКИ", character.notes, { onChange(character.copy(notes = it)) },
                    "Дополнительная информация для сценария и будущих сцен...")
            }
            item {
                Card(colors = CardDefaults.cardColors(containerColor = Panel)) {
                    Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.Top) {
                        Icon(Icons.Default.Info, null, tint = Accent)
                        Spacer(Modifier.width(10.dp))
                        Text("Эта карточка хранит текстовое описание образа. Генерация портретов и автоматическое закрепление внешности в видеомоделях будут подключены позже через Video Engine.")
                    }
                }
            }
        }
    }
}

@Composable
private fun CharacterTextField(
    heading: String,
    value: String,
    onValueChange: (String) -> Unit,
    hint: String
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(heading, color = Accent, fontWeight = FontWeight.Bold, fontSize = 11.sp)
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth().heightIn(min = 105.dp),
            placeholder = { Text(hint) },
            minLines = 3
        )
    }
}

@Composable
fun SimpleScreen(title: String, description: String, padding: PaddingValues) {
    Column(
        Modifier.fillMaxSize().padding(padding).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(title, fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Text(description, color = Color.LightGray)
    }
}
