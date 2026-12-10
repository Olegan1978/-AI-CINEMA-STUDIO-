package com.aicinema.studio

import android.content.Context
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
    val aspectRatio: String = "16:9",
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
                    aspectRatio = item.optString("aspectRatio", "16:9"),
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
                put("aspectRatio", project.aspectRatio)
                put("updatedAt", project.updatedAt)
            })
        }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString(KEY, array.toString()).apply()
    }
}


data class FilmCharacter(
    val id: String = UUID.randomUUID().toString(),
    val projectId: String = "",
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
                projectId = item.optString("projectId", ""),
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
                put("projectId", character.projectId)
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


data class FilmMedia(
    val id: String = UUID.randomUUID().toString(),
    val projectId: String,
    val uri: String,
    val name: String,
    val mimeType: String = ""
)

private object MediaStore {
    private const val PREFS = "ai_cinema_media"
    private const val KEY = "media"
    fun load(context: Context): List<FilmMedia> = try {
        val array = JSONArray(context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, "[]") ?: "[]")
        (0 until array.length()).map { i ->
            val item = array.getJSONObject(i)
            FilmMedia(
                id = item.optString("id", UUID.randomUUID().toString()),
                projectId = item.optString("projectId", ""),
                uri = item.optString("uri", ""),
                name = item.optString("name", "Медиафайл"),
                mimeType = item.optString("mimeType", "")
            )
        }.filter { it.uri.isNotBlank() }
    } catch (_: Exception) { emptyList() }
    fun save(context: Context, media: List<FilmMedia>) {
        val array = JSONArray()
        media.forEach { asset ->
            array.put(JSONObject().apply {
                put("id", asset.id); put("projectId", asset.projectId)
                put("uri", asset.uri); put("name", asset.name); put("mimeType", asset.mimeType)
            })
        }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY, array.toString()).apply()
    }
}

data class FilmScene(
    val id: String = UUID.randomUUID().toString(),
    val projectId: String,
    val title: String,
    val location: String = "",
    val timeOfDay: String = "",
    val action: String = "",
    val dialogue: String = "",
    val camera: String = "",
    val duration: String = "10 сек",
    val order: Int = 1
)

data class StoryboardFrame(
    val id: String = UUID.randomUUID().toString(),
    val projectId: String,
    val sceneId: String,
    val sceneOrder: Int,
    val shotNumber: Int,
    val title: String = "",
    val duration: String = "5 сек",
    val startTime: String = "",
    val action: String = "",
    val composition: String = "",
    val camera: String = "",
    val angle: String = "",
    val lighting: String = "",
    val imagePrompt: String = "",
    val videoPrompt: String = "",
    val dialogue: String = "",
    val sound: String = ""
)

private object StoryboardStore {
    private const val PREFS = "ai_cinema_storyboard"
    private const val KEY = "frames"
    fun load(context: Context): List<StoryboardFrame> = try {
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, "[]") ?: "[]"
        val array = JSONArray(raw)
        (0 until array.length()).mapNotNull { i ->
            val item = array.optJSONObject(i) ?: return@mapNotNull null
            val projectId = item.optString("projectId")
            val sceneId = item.optString("sceneId")
            if (projectId.isBlank() || sceneId.isBlank()) return@mapNotNull null
            StoryboardFrame(
                id = item.optString("id", UUID.randomUUID().toString()),
                projectId = projectId, sceneId = sceneId,
                sceneOrder = item.optInt("sceneOrder", 1),
                shotNumber = item.optInt("shotNumber", i + 1),
                title = item.optString("title", ""),
                duration = item.optString("duration", "5 сек"),
                startTime = item.optString("startTime", ""),
                action = item.optString("action", ""),
                composition = item.optString("composition", ""),
                camera = item.optString("camera", ""),
                angle = item.optString("angle", ""),
                lighting = item.optString("lighting", ""),
                imagePrompt = item.optString("imagePrompt", ""),
                videoPrompt = item.optString("videoPrompt", ""),
                dialogue = item.optString("dialogue", ""),
                sound = item.optString("sound", "")
            )
        }
    } catch (_: Exception) { emptyList() }
    fun save(context: Context, frames: List<StoryboardFrame>) {
        val array = JSONArray()
        frames.forEach { frame -> array.put(JSONObject().apply {
            put("id", frame.id); put("projectId", frame.projectId); put("sceneId", frame.sceneId)
            put("sceneOrder", frame.sceneOrder); put("shotNumber", frame.shotNumber)
            put("title", frame.title); put("duration", frame.duration); put("startTime", frame.startTime)
            put("action", frame.action); put("composition", frame.composition); put("camera", frame.camera)
            put("angle", frame.angle); put("lighting", frame.lighting); put("imagePrompt", frame.imagePrompt)
            put("videoPrompt", frame.videoPrompt); put("dialogue", frame.dialogue); put("sound", frame.sound)
        }) }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY, array.toString()).apply()
    }
}

private object SceneStore {
    private const val PREFS = "ai_cinema_scenes"
    private const val KEY = "scenes"

    fun load(context: Context): List<FilmScene> = try {
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, "[]") ?: "[]"
        val array = JSONArray(raw)
        (0 until array.length()).map { i ->
            val item = array.getJSONObject(i)
            FilmScene(
                id = item.optString("id", UUID.randomUUID().toString()),
                projectId = item.optString("projectId", ""),
                title = item.optString("title", "Новая сцена"),
                location = item.optString("location", ""),
                timeOfDay = item.optString("timeOfDay", ""),
                action = item.optString("action", ""),
                dialogue = item.optString("dialogue", ""),
                camera = item.optString("camera", ""),
                duration = item.optString("duration", "10 сек"),
                order = item.optInt("order", i + 1)
            )
        }
    } catch (_: Exception) { emptyList() }

    fun save(context: Context, scenes: List<FilmScene>) {
        val array = JSONArray()
        scenes.forEach { scene ->
            array.put(JSONObject().apply {
                put("id", scene.id)
                put("projectId", scene.projectId)
                put("title", scene.title)
                put("location", scene.location)
                put("timeOfDay", scene.timeOfDay)
                put("action", scene.action)
                put("dialogue", scene.dialogue)
                put("camera", scene.camera)
                put("duration", scene.duration)
                put("order", scene.order)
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
    val scenes = remember { mutableStateListOf<FilmScene>().apply { addAll(SceneStore.load(context)) } }
    var selectedSceneId by remember { mutableStateOf<String?>(null) }
    val storyboardFrames = remember { mutableStateListOf<StoryboardFrame>().apply { addAll(StoryboardStore.load(context)) } }
    val media = remember { mutableStateListOf<FilmMedia>().apply { addAll(MediaStore.load(context)) } }
    fun persistMedia() = MediaStore.save(context, media)
    val mediaPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris ->
        val projectId = selectedId
        if (projectId != null) {
            uris.forEach { uri ->
                try {
                    context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
                } catch (_: Exception) { }
                val name = context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
                    if (cursor.moveToFirst()) cursor.getString(0) else null
                } ?: uri.lastPathSegment ?: "Медиафайл"
                val mime = context.contentResolver.getType(uri) ?: ""
                if (media.none { it.projectId == projectId && it.uri == uri.toString() }) {
                    media.add(FilmMedia(projectId = projectId, uri = uri.toString(), name = name, mimeType = mime))
                }
            }
            persistMedia()
        }
    }

    fun persist() = ProjectStore.save(context, projects)
    fun persistCharacters() = CharacterStore.save(context, characters)
    fun persistScenes() = SceneStore.save(context, scenes)
    fun persistStoryboard() = StoryboardStore.save(context, storyboardFrames)
    fun createScene() {
        val projectId = selectedId ?: return
        val nextOrder = scenes.count { it.projectId == projectId } + 1
        val scene = FilmScene(projectId = projectId, title = "Сцена $nextOrder", order = nextOrder)
        scenes.add(scene)
        persistScenes()
        selectedSceneId = scene.id
        page = "Редактор сцены"
    }
    fun updateScene(updated: FilmScene) {
        val index = scenes.indexOfFirst { it.id == updated.id }
        if (index >= 0) scenes[index] = updated
        persistScenes()
    }
    fun moveScene(sceneId: String, direction: Int) {
        val target = scenes.firstOrNull { it.id == sceneId } ?: return
        val ordered = scenes.filter { it.projectId == target.projectId }.sortedBy { it.order }.toMutableList()
        val from = ordered.indexOfFirst { it.id == sceneId }
        val to = from + direction
        if (from !in ordered.indices || to !in ordered.indices) return
        val first = ordered[from]
        val second = ordered[to]
        ordered[from] = second.copy(order = first.order)
        ordered[to] = first.copy(order = second.order)
        ordered.forEach { scene ->
            val index = scenes.indexOfFirst { it.id == scene.id }
            if (index >= 0) scenes[index] = scene
        }
        persistScenes()
    }
    fun createCharacter() {
        val character = FilmCharacter(
            projectId = if (page == "Персонажи фильма") selectedId ?: "" else "",
            name = draftCharacterName.trim().ifBlank { "Новый персонаж" }
        )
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
    fun createProjectFromPrompt(title: String, brief: String, ratio: String, productionJson: String): String {
        val production = if (productionJson.isBlank()) null else try {
            val cleaned = productionJson
                .trim()
                .removePrefix("```json")
                .removePrefix("```")
                .removeSuffix("```")
                .trim()
            val jsonStart = cleaned.indexOf('{')
            val jsonEnd = cleaned.lastIndexOf('}')
            if (jsonStart < 0 || jsonEnd <= jsonStart) {
                return "В ответе не найден JSON-объект. Вставь полный ответ ИИ, содержащий поля title, characters и scenes."
            }
            JSONObject(cleaned.substring(jsonStart, jsonEnd + 1))
        } catch (_: Exception) {
            return "JSON повреждён или неполный. Попроси ИИ выдать только один полный JSON без пояснений и вставь ответ ещё раз."
        }

        val project = FilmProject(
            title = production?.optString("title")?.takeIf { !it.isNullOrBlank() }
                ?: title.ifBlank { "Новый фильм" },
            idea = brief,
            script = production?.optString("script", "") ?: "",
            aspectRatio = ratio
        )
        projects.add(0, project)
        persist()

        var importedCharacters = 0
        var importedScenes = 0
        if (production != null) {
            val characterArray = production.optJSONArray("characters") ?: JSONArray()
            for (i in 0 until characterArray.length()) {
                val item = characterArray.optJSONObject(i) ?: continue
                val name = item.optString("name").trim()
                if (name.isBlank()) continue
                characters.add(
                    FilmCharacter(
                        projectId = project.id,
                        name = name,
                        role = item.optString("role", ""),
                        age = item.optString("age", ""),
                        appearance = item.optString("appearance", ""),
                        clothing = item.optString("clothing", ""),
                        voice = item.optString("voice", ""),
                        personality = item.optString("personality", ""),
                        notes = item.optString("notes", "")
                    )
                )
                importedCharacters++
            }

            val sceneArray = production.optJSONArray("scenes") ?: JSONArray()
            for (i in 0 until sceneArray.length()) {
                val item = sceneArray.optJSONObject(i) ?: continue
                val sceneTitle = item.optString("title").trim()
                if (sceneTitle.isBlank()) continue
                val importedScene = FilmScene(
                    projectId = project.id,
                    title = sceneTitle,
                    location = item.optString("location", ""),
                    timeOfDay = item.optString("timeOfDay", ""),
                    action = item.optString("action", ""),
                    dialogue = item.optString("dialogue", ""),
                    camera = item.optString("camera", ""),
                    duration = item.optString("duration", "10 сек"),
                    order = importedScenes + 1
                )
                scenes.add(importedScene)
                val shotArray = item.optJSONArray("shots") ?: item.optJSONArray("storyboard") ?: JSONArray()
                for (shotIndex in 0 until shotArray.length()) {
                    val shot = shotArray.optJSONObject(shotIndex) ?: continue
                    storyboardFrames.add(StoryboardFrame(
                        projectId = project.id, sceneId = importedScene.id, sceneOrder = importedScene.order,
                        shotNumber = shot.optInt("shotNumber", shot.optInt("number", shotIndex + 1)),
                        title = shot.optString("title", "Кадр ${shotIndex + 1}"),
                        duration = shot.optString("duration", "5 сек"),
                        startTime = shot.optString("startTime", ""),
                        action = shot.optString("action", ""),
                        composition = shot.optString("composition", ""),
                        camera = shot.optString("camera", ""),
                        angle = shot.optString("angle", ""),
                        lighting = shot.optString("lighting", ""),
                        imagePrompt = shot.optString("imagePrompt", ""),
                        videoPrompt = shot.optString("videoPrompt", ""),
                        dialogue = shot.optString("dialogue", ""),
                        sound = shot.optString("sound", "")
                    ))
                }
                importedScenes++
            }
            persistCharacters()
            persistScenes()
            persistStoryboard()
        }

        selectedId = project.id
        page = "Редактор"
        return if (production == null) {
            "Проект сохранён. Когда будет готов ответ AI, вставь его JSON для импорта персонажей и сцен."
        } else {
            "Проект создан. Импортировано персонажей: $importedCharacters, сцен: $importedScenes, кадров раскадровки: ${storyboardFrames.count { it.projectId == project.id }}."
        }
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
                    onDelete = { id ->
                        projects.removeAll { it.id == id }
                        scenes.removeAll { it.projectId == id }
                        characters.removeAll { it.projectId == id }
                        media.removeAll { it.projectId == id }
                        storyboardFrames.removeAll { it.projectId == id }
                        persist()
                        persistScenes()
                        persistCharacters()
                        persistMedia()
                        persistStoryboard()
                    },
                    padding = padding
                )
                "Раскадровка" -> {
                    val project = projects.firstOrNull { it.id == selectedId }
                    if (project != null) StoryboardScreen(
                        projectTitle = project.title,
                        scenes = scenes.filter { it.projectId == project.id }.sortedBy { it.order },
                        frames = storyboardFrames.filter { it.projectId == project.id }
                            .sortedWith(compareBy<StoryboardFrame> { it.sceneOrder }.thenBy { it.shotNumber }),
                        onBack = { page = "Редактор" },
                        padding = padding
                    ) else SimpleScreen("Проект не найден", "Вернитесь к списку проектов.", padding)
                }
                "Сцены" -> {
                    val project = projects.firstOrNull { it.id == selectedId }
                    if (project != null) ScenesScreen(
                        projectTitle = project.title,
                        scenes = scenes.filter { it.projectId == project.id }.sortedBy { it.order },
                        onCreate = ::createScene,
                        onOpen = { selectedSceneId = it; page = "Редактор сцены" },
                        onMove = ::moveScene,
                        onDelete = { id ->
                            scenes.removeAll { it.id == id }
                            storyboardFrames.removeAll { it.sceneId == id }
                            persistStoryboard()
                            scenes.filter { it.projectId == project.id }.sortedBy { it.order }.forEachIndexed { index, scene ->
                                val sceneIndex = scenes.indexOfFirst { it.id == scene.id }
                                if (sceneIndex >= 0) scenes[sceneIndex] = scene.copy(order = index + 1)
                            }
                            persistScenes()
                        },
                        onBack = { page = "Редактор" },
                        padding = padding
                    ) else SimpleScreen("Проект не найден", "Вернитесь к списку проектов.", padding)
                }
                "Редактор сцены" -> {
                    val current = scenes.firstOrNull { it.id == selectedSceneId }
                    if (current != null) SceneEditor(
                        scene = current,
                        aspectRatio = projects.firstOrNull { it.id == current.projectId }?.aspectRatio ?: "16:9",
                        characters = characters.filter { it.projectId == current.projectId },
                        onChange = ::updateScene,
                        onBack = { page = "Сцены"; selectedSceneId = null },
                        padding = padding
                    ) else SimpleScreen("Сцена не найдена", "Вернитесь к списку сцен.", padding)
                }
                "Медиа проекта" -> {
                    val project = projects.firstOrNull { it.id == selectedId }
                    if (project != null) MediaLibraryScreen(
                        projectTitle = project.title,
                        media = media.filter { it.projectId == project.id },
                        onAdd = { mediaPicker.launch(arrayOf("image/*", "video/*", "audio/*")) },
                        onRemove = { id ->
                            media.removeAll { it.id == id }
                            persistMedia()
                        },
                        onOpen = { asset ->
                            try {
                                val intent = Intent(Intent.ACTION_VIEW).apply {
                                    setDataAndType(android.net.Uri.parse(asset.uri), asset.mimeType.ifBlank { "*/*" })
                                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                }
                                context.startActivity(intent)
                            } catch (_: Exception) { }
                        },
                        onBack = { page = "Редактор" },
                        padding = padding
                    ) else SimpleScreen("Проект не найден", "Вернитесь к списку проектов.", padding)
                }
                "Редактор" -> {
                    val current = projects.firstOrNull { it.id == selectedId }
                    if (current != null) ProjectEditor(
                        project = current,
                        onChange = ::updateProject,
                        onOpenScenes = { page = "Сцены" },
                        onOpenStoryboard = { page = "Раскадровка" },
                        onOpenCharacters = { page = "Персонажи фильма" },
                        onOpenMedia = { page = "Медиа проекта" },
                        onBack = { page = "Проекты"; selectedId = null },
                        padding = padding
                    ) else {
                        SimpleScreen("Проект не найден", "Вернитесь к списку проектов.", padding)
                    }
                }
                "Персонажи" -> CharactersScreen(
                    title = "Библиотека персонажей",
                    characters = characters.filter { it.projectId.isBlank() },
                    onCreate = { showCreateCharacter = true },
                    onOpen = { selectedCharacterId = it; page = "Карточка персонажа" },
                    onDelete = { id -> characters.removeAll { it.id == id }; persistCharacters() },
                    onBack = null,
                    padding = padding
                )
                "Персонажи фильма" -> {
                    val project = projects.firstOrNull { it.id == selectedId }
                    if (project != null) CharactersScreen(
                        title = "Персонажи: ${project.title}",
                        characters = characters.filter { it.projectId == project.id },
                        onCreate = { showCreateCharacter = true },
                        onOpen = { selectedCharacterId = it; page = "Карточка персонажа" },
                        onDelete = { id -> characters.removeAll { it.id == id }; persistCharacters() },
                        onBack = { page = "Редактор" },
                        padding = padding
                    ) else SimpleScreen("Проект не найден", "Вернитесь к списку проектов.", padding)
                }
                "Карточка персонажа" -> {
                    val current = characters.firstOrNull { it.id == selectedCharacterId }
                    if (current != null) CharacterEditor(
                        character = current,
                        onChange = ::updateCharacter,
                        onBack = {
                            page = if (current.projectId.isNotBlank()) "Персонажи фильма" else "Персонажи"
                            selectedCharacterId = null
                        },
                        padding = padding
                    ) else SimpleScreen("Персонаж не найден", "Вернитесь в библиотеку персонажей.", padding)
                }
                "Настройки" -> SimpleScreen(
                    "Настройки студии",
                    "Форматы проектов: 16:9 (горизонтальный) и 9:16 (вертикальный)\nРазрешение экспорта зависит от выбранного формата.\nЯзык интерфейса: Русский\n\nФормат сохраняется отдельно в каждом проекте. Проекты хранятся локально на этом устройстве.",
                    padding
                )
                "Image Studio" -> ImageStudioScreen(
                    onBack = { page = "Главная" },
                    padding = padding
                )
                "Один промпт" -> OnePromptStudioScreen(
                    onBack = { page = "Главная" },
                    onCreateProject = { title, brief, ratio, productionJson ->
                        createProjectFromPrompt(title, brief, ratio, productionJson)
                    },
                    padding = padding
                )
                else -> HomeScreen(
                    padding = padding,
                    projectCount = projects.size,
                    onCreate = { showCreate = true },
                    onOpenProjects = { page = "Проекты" },
                    onOpenImageStudio = { page = "Image Studio" },
                    onOpenOnePrompt = { page = "Один промпт" }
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
    onOpenProjects: () -> Unit,
    onOpenImageStudio: () -> Unit,
    onOpenOnePrompt: () -> Unit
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
                    Text("Опиши идею один раз — студия подготовит единый план персонажей, сценария и сцен.")
                    Button(onClick = onOpenOnePrompt, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Default.AutoAwesome, null)
                        Spacer(Modifier.width(8.dp))
                        Text("Создать фильм одним промптом")
                    }
                    OutlinedButton(onClick = onCreate, modifier = Modifier.fillMaxWidth()) {
                        Text("Создать пустой проект вручную")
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
        item { ModuleCard("Image Studio", "Подготовка кадров и визуальных промптов", Icons.Default.Image, onOpenImageStudio) }
        item { ModuleCard("Video Engine", "Подключение AI-видеомоделей", Icons.Default.Videocam) }
        item { ModuleCard("Cinema Editor", "Монтаж, звук и экспорт Full HD", Icons.Default.Movie) }
    }
}

@Composable
fun ModuleCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: (() -> Unit)? = null
) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(enabled = onClick != null) { onClick?.invoke() },
        colors = CardDefaults.cardColors(containerColor = Panel),
        shape = RoundedCornerShape(16.dp)
    ) {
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
fun MediaLibraryScreen(
    projectTitle: String,
    media: List<FilmMedia>,
    onAdd: () -> Unit,
    onRemove: (String) -> Unit,
    onOpen: (FilmMedia) -> Unit,
    onBack: () -> Unit,
    padding: PaddingValues
) {
    Column(Modifier.fillMaxSize().padding(padding).padding(20.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Назад") }
            Column(Modifier.weight(1f)) {
                Text("Медиатека фильма", fontSize = 23.sp, fontWeight = FontWeight.Bold)
                Text(projectTitle, color = Color.LightGray, fontSize = 12.sp)
            }
        }
        Spacer(Modifier.height(12.dp))
        Button(onClick = onAdd, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Default.Add, null)
            Spacer(Modifier.width(8.dp))
            Text("Добавить фото, видео или аудио")
        }
        Text("Файлы остаются в исходном месте на устройстве; студия хранит доступ к ним в проекте.", color = Color.LightGray, fontSize = 12.sp)
        Spacer(Modifier.height(12.dp))
        if (media.isEmpty()) {
            Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                Text("Медиатека пока пуста. Добавь исходники для будущего монтажа.", color = Color.Gray)
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(media, key = { it.id }) { asset ->
                    Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(14.dp)) {
                        Row(Modifier.fillMaxWidth().clickable { onOpen(asset) }.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                when {
                                    asset.mimeType.startsWith("video/") -> Icons.Default.VideoFile
                                    asset.mimeType.startsWith("audio/") -> Icons.Default.AudioFile
                                    else -> Icons.Default.Image
                                },
                                contentDescription = null, tint = Accent, modifier = Modifier.size(30.dp)
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(asset.name, fontWeight = FontWeight.SemiBold, maxLines = 2)
                                Text(asset.mimeType.ifBlank { "Файл" }, color = Color.LightGray, fontSize = 11.sp)
                            }
                            IconButton(onClick = { onRemove(asset.id) }) {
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
    onOpenScenes: () -> Unit,
    onOpenStoryboard: () -> Unit,
    onOpenCharacters: () -> Unit,
    onOpenMedia: () -> Unit,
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
        Spacer(Modifier.height(10.dp))
        OutlinedButton(onClick = onOpenCharacters, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Default.People, null)
            Spacer(Modifier.width(8.dp))
            Text("Персонажи этого фильма")
        }
        Spacer(Modifier.height(6.dp))
        OutlinedButton(onClick = onOpenScenes, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Default.ViewCarousel, null)
            Spacer(Modifier.width(8.dp))
            Text("Сцены фильма")
        }
        Spacer(Modifier.height(6.dp))
        OutlinedButton(onClick = onOpenStoryboard, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Default.Collections, null)
            Spacer(Modifier.width(8.dp))
            Text("Покадровая раскадровка")
        }
        Spacer(Modifier.height(6.dp))
        OutlinedButton(onClick = onOpenMedia, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Default.FolderOpen, null)
            Spacer(Modifier.width(8.dp))
            Text("Медиатека проекта")
        }
        Spacer(Modifier.height(8.dp))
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
                Text("ФОРМАТ КАДРА", color = Accent, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                Text("Выбери ориентацию будущего фильма. Настройка сохраняется в проекте.", color = Color.LightGray, fontSize = 12.sp)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (project.aspectRatio == "16:9") {
                        Button(onClick = { onChange(project.copy(aspectRatio = "16:9")) }, modifier = Modifier.weight(1f)) { Text("16:9  •  Горизонтальный") }
                    } else {
                        OutlinedButton(onClick = { onChange(project.copy(aspectRatio = "16:9")) }, modifier = Modifier.weight(1f)) { Text("16:9  •  Горизонтальный") }
                    }
                    if (project.aspectRatio == "9:16") {
                        Button(onClick = { onChange(project.copy(aspectRatio = "9:16")) }, modifier = Modifier.weight(1f)) { Text("9:16  •  Вертикальный") }
                    } else {
                        OutlinedButton(onClick = { onChange(project.copy(aspectRatio = "9:16")) }, modifier = Modifier.weight(1f)) { Text("9:16  •  Вертикальный") }
                    }
                }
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
fun ScenesScreen(
    projectTitle: String,
    scenes: List<FilmScene>,
    onCreate: () -> Unit,
    onOpen: (String) -> Unit,
    onMove: (String, Int) -> Unit,
    onDelete: (String) -> Unit,
    onBack: () -> Unit,
    padding: PaddingValues
) {
    Column(Modifier.fillMaxSize().padding(padding).padding(20.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Назад") }
            Column(Modifier.weight(1f)) {
                Text("Сцены фильма", fontSize = 25.sp, fontWeight = FontWeight.Bold)
                Text(projectTitle, color = Color.LightGray, fontSize = 12.sp)
            }
        }
        val totalSeconds = scenes.sumOf { scene ->
            val amount = Regex("\\d+").find(scene.duration)?.value?.toIntOrNull() ?: 0
            when {
                scene.duration.contains("ч", ignoreCase = true) -> amount * 3600
                scene.duration.contains("мин", ignoreCase = true) -> amount * 60
                else -> amount
            }
        }
        val totalLabel = if (totalSeconds >= 60) "${totalSeconds / 60} мин ${totalSeconds % 60} сек" else "${totalSeconds} сек"
        Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(14.dp)) {
            Column(Modifier.fillMaxWidth().padding(12.dp)) {
                Text("МОНТАЖНАЯ ПОСЛЕДОВАТЕЛЬНОСТЬ", color = Accent, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                Text("${scenes.size} сцен • ориентировочная длительность: $totalLabel", color = Color.LightGray, fontSize = 12.sp)
                if (scenes.isNotEmpty()) {
                    Spacer(Modifier.height(8.dp))
                    Row(Modifier.fillMaxWidth().height(8.dp), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        scenes.forEach { scene ->
                            Box(Modifier.weight((Regex("\\d+").find(scene.duration)?.value?.toFloatOrNull() ?: 1f).coerceAtLeast(1f)).fillMaxHeight().background(Accent, RoundedCornerShape(4.dp)))
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        Button(onClick = onCreate, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Default.Add, null)
            Spacer(Modifier.width(8.dp))
            Text("Добавить сцену")
        }
        Spacer(Modifier.height(14.dp))
        if (scenes.isEmpty()) {
            Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                Text("В этом фильме пока нет сцен. Добавь первую сцену.", color = Color.Gray)
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(scenes, key = { it.id }) { scene ->
                    Card(
                        modifier = Modifier.fillMaxWidth().clickable { onOpen(scene.id) },
                        colors = CardDefaults.cardColors(containerColor = Panel),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(scene.order.toString().padStart(2, '0'), color = Accent, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.width(14.dp))
                            Column(Modifier.weight(1f)) {
                                Text(scene.title, fontWeight = FontWeight.Bold)
                                Text(
                                    listOf(scene.location, scene.timeOfDay, scene.duration).filter { it.isNotBlank() }.joinToString(" • ").ifBlank { "Место и время не заданы" },
                                    color = Color.LightGray, fontSize = 11.sp
                                )
                                if (scene.action.isNotBlank()) Text(scene.action, color = Color.Gray, fontSize = 11.sp, maxLines = 2)
                            }
                            Column {
                                IconButton(onClick = { onMove(scene.id, -1) }, enabled = scene.order > 1) {
                                    Icon(Icons.Default.KeyboardArrowUp, contentDescription = "Выше", tint = Color.LightGray)
                                }
                                IconButton(onClick = { onMove(scene.id, 1) }) {
                                    Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Ниже", tint = Color.LightGray)
                                }
                                IconButton(onClick = { onDelete(scene.id) }) {
                                    Icon(Icons.Default.DeleteOutline, contentDescription = "Удалить", tint = Color.LightGray)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StoryboardScreen(
    projectTitle: String,
    scenes: List<FilmScene>,
    frames: List<StoryboardFrame>,
    onBack: () -> Unit,
    padding: PaddingValues
) {
    val totalShots = frames.size
    val totalSeconds = frames.sumOf { Regex("\\d+").find(it.duration)?.value?.toIntOrNull() ?: 0 }
    LazyColumn(Modifier.fillMaxSize().padding(padding).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Назад") }
                Column(Modifier.weight(1f)) {
                    Text("Покадровая раскадровка", fontSize = 21.sp, fontWeight = FontWeight.Bold)
                    Text(projectTitle, color = Color.LightGray, fontSize = 12.sp)
                }
            }
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Panel)) {
                Column(Modifier.fillMaxWidth().padding(14.dp)) {
                    Text("ТАЙМЛАЙН КАДРОВ", color = Accent, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    Text("$totalShots кадров • ориентировочная сумма длительности: $totalSeconds сек", color = Color.LightGray, fontSize = 12.sp)
                    Text("Кадры связаны со сценами и отсортированы по порядку фильма.", color = Color.Gray, fontSize = 11.sp)
                }
            }
        }
        if (scenes.isEmpty()) {
            item { Text("Сначала импортируй сценарий и сцены фильма.", color = Color.LightGray) }
        } else if (frames.isEmpty()) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = Panel)) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Раскадровка ещё не импортирована", fontWeight = FontWeight.Bold)
                        Text("Для каждого объекта в scenes добавь массив shots. Каждый элемент массива станет отдельным кадром таймлайна.", color = Color.LightGray)
                        Text("Поля кадра: shotNumber, duration, startTime, action, composition, camera, angle, lighting, imagePrompt, videoPrompt, dialogue, sound.", color = Color.Gray, fontSize = 11.sp)
                    }
                }
            }
        } else {
            scenes.forEach { scene ->
                val sceneFrames = frames.filter { it.sceneId == scene.id }.sortedBy { it.shotNumber }
                if (sceneFrames.isNotEmpty()) {
                    item(key = "scene_${scene.id}") {
                        Text("СЦЕНА ${scene.order}: ${scene.title}", color = Accent, fontWeight = FontWeight.Bold)
                    }
                    items(sceneFrames, key = { it.id }) { frame ->
                        Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(14.dp)) {
                            Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("КАДР ${frame.shotNumber.toString().padStart(2, '0')}", color = Accent, fontWeight = FontWeight.Bold)
                                    Spacer(Modifier.weight(1f))
                                    Text("${frame.startTime.ifBlank { "без таймкода" }} • ${frame.duration}", color = Color.LightGray, fontSize = 11.sp)
                                }
                                if (frame.title.isNotBlank()) Text(frame.title, fontWeight = FontWeight.Bold)
                                if (frame.action.isNotBlank()) Text("Действие: ${frame.action}")
                                if (frame.composition.isNotBlank()) Text("Композиция: ${frame.composition}", color = Color.LightGray, fontSize = 12.sp)
                                if (frame.camera.isNotBlank()) Text("Камера: ${frame.camera}", color = Color.LightGray, fontSize = 12.sp)
                                if (frame.angle.isNotBlank()) Text("Ракурс: ${frame.angle}", color = Color.LightGray, fontSize = 12.sp)
                                if (frame.lighting.isNotBlank()) Text("Свет: ${frame.lighting}", color = Color.LightGray, fontSize = 12.sp)
                                if (frame.dialogue.isNotBlank()) Text("Реплика: ${frame.dialogue}", color = Color.LightGray, fontSize = 12.sp)
                                if (frame.sound.isNotBlank()) Text("Звук: ${frame.sound}", color = Color.LightGray, fontSize = 12.sp)
                                if (frame.imagePrompt.isNotBlank()) Text("Промпт изображения: ${frame.imagePrompt}", color = Color.Gray, fontSize = 11.sp)
                                if (frame.videoPrompt.isNotBlank()) Text("Промпт видео: ${frame.videoPrompt}", color = Color.Gray, fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SceneEditor(
    scene: FilmScene,
    aspectRatio: String,
    characters: List<FilmCharacter>,
    onChange: (FilmScene) -> Unit,
    onBack: () -> Unit,
    padding: PaddingValues
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val scenePrompt = buildString {
        appendLine("Создай кинематографичный видеокадр для сцены «${scene.title}».")
        appendLine("Локация: ${scene.location}. Время и атмосфера: ${scene.timeOfDay}.")
        appendLine("Действие: ${scene.action}. Диалоги: ${scene.dialogue}.")
        appendLine("Камера и визуальный стиль: ${scene.camera}.")
        appendLine("Длительность сцены: ${scene.duration}. Формат кадра: ${aspectRatio}.")
        if (characters.isNotEmpty()) {
            appendLine("СТРОГО СОБЛЮДАЙ ПОСТОЯНСТВО ПЕРСОНАЖЕЙ:")
            characters.forEach { ch ->
                appendLine("${ch.name}: роль ${ch.role}; возраст ${ch.age}; внешность ${ch.appearance}; одежда ${ch.clothing}; голос ${ch.voice}; характер ${ch.personality}.")
            }
        }
        appendLine("Не меняй лица, возраст, причёску, телосложение и одежду персонажей между кадрами. Реалистичная кинематографическая постановка, логичное движение, профессиональный свет. Строго соблюдай формат кадра ${aspectRatio}.")
    }
    Column(Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp).padding(vertical = 10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Назад") }
            Text("Редактор сцены", fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.weight(1f))
            Icon(Icons.Default.CloudDone, contentDescription = "Сохранено", tint = Accent)
        }
        Text("Сцена автоматически сохраняется в проекте.", color = Color.LightGray, fontSize = 12.sp)
        Spacer(Modifier.height(8.dp))
        OutlinedButton(onClick = {
            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            clipboard.setPrimaryClip(ClipData.newPlainText("AI CINEMA — scene prompt", scenePrompt))
        }, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Default.ContentCopy, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Скопировать промпт сцены с персонажами")
        }
        Spacer(Modifier.height(10.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                OutlinedTextField(
                    value = scene.title,
                    onValueChange = { onChange(scene.copy(title = it)) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text("Название сцены") }
                )
            }
            item {
                OutlinedTextField(
                    value = scene.location,
                    onValueChange = { onChange(scene.copy(location = it)) },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Место действия") },
                    placeholder = { Text("Например: заброшенный завод, квартира...") }
                )
            }
            item {
                OutlinedTextField(
                    value = scene.timeOfDay,
                    onValueChange = { onChange(scene.copy(timeOfDay = it)) },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Время и атмосфера") },
                    placeholder = { Text("Ночь, дождь, туман, рассвет...") }
                )
            }
            item {
                OutlinedTextField(
                    value = scene.duration,
                    onValueChange = { onChange(scene.copy(duration = it)) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text("Длительность сцены") }
                )
            }
            item {
                SceneTextField("ДЕЙСТВИЕ И СОБЫТИЯ", scene.action, { onChange(scene.copy(action = it)) },
                    "Что происходит в кадре? Движения героев, события, эмоции, детали...")
            }
            item {
                SceneTextField("ДИАЛОГИ", scene.dialogue, { onChange(scene.copy(dialogue = it)) },
                    "Персонаж: реплика...")
            }
            item {
                SceneTextField("КАМЕРА И ВИЗУАЛЬНЫЙ СТИЛЬ", scene.camera, { onChange(scene.copy(camera = it)) },
                    "Общий план, крупный план, движение камеры, объектив, освещение, стиль...")
            }
            item {
                Card(colors = CardDefaults.cardColors(containerColor = Panel)) {
                    Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.Top) {
                        Icon(Icons.Default.Info, null, tint = Accent)
                        Spacer(Modifier.width(10.dp))
                        Text("Сцены и кадры раскадровки хранятся отдельно и привязаны к этому фильму. Каждый кадр содержит собственные параметры изображения и движения.")
                    }
                }
            }
        }
    }
}

@Composable
private fun SceneTextField(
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
            modifier = Modifier.fillMaxWidth().heightIn(min = 115.dp),
            placeholder = { Text(hint) },
            minLines = 3
        )
    }
}

@Composable
fun CharactersScreen(
    title: String,
    characters: List<FilmCharacter>,
    onCreate: () -> Unit,
    onOpen: (String) -> Unit,
    onDelete: (String) -> Unit,
    onBack: (() -> Unit)?,
    padding: PaddingValues
) {
    Column(Modifier.fillMaxSize().padding(padding).padding(20.dp)) {
        if (onBack != null) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Назад") }
                Text(title, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            }
        } else {
            Text(title, fontSize = 26.sp, fontWeight = FontWeight.Bold)
        }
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
    val context = androidx.compose.ui.platform.LocalContext.current
    val characterPrompt = """
Постоянный визуальный паспорт персонажа «${character.name}».
Роль: ${character.role}
Возраст: ${character.age}
Внешность (не менять): ${character.appearance}
Одежда и аксессуары (не менять без сюжетной причины): ${character.clothing}
Голос и манера речи: ${character.voice}
Характер: ${character.personality}
Дополнительные детали непрерывности: ${character.notes}

Во всех изображениях и видеосценах сохраняй одного и того же персонажа: идентичные черты лица, возраст, причёску, телосложение, цвет кожи, одежду и узнаваемые детали. Не создавай альтернативную внешность и не меняй дизайн между кадрами.
""".trimIndent()
    Column(Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp).padding(vertical = 10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Назад") }
            Text("Карточка персонажа", fontSize = 21.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.weight(1f))
            Icon(Icons.Default.CloudDone, contentDescription = "Сохранено", tint = Accent)
        }
        Text("Все поля сохраняются автоматически на устройстве.", color = Color.LightGray, fontSize = 12.sp)
        Spacer(Modifier.height(8.dp))
        OutlinedButton(onClick = {
            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            clipboard.setPrimaryClip(ClipData.newPlainText("AI CINEMA — character identity", characterPrompt))
        }, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Default.ContentCopy, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Скопировать паспорт внешности персонажа")
        }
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
