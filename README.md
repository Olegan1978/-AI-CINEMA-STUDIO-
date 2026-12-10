# AI CINEMA STUDIO — Android

Стартовый каркас Android-приложения для создания AI-фильмов.

## Зафиксированные параметры
- Android APK
- Русский интерфейс
- Экспортная цель: Full HD 1920×1080, 16:9
- Архитектура модульная: сценарий, персонажи, сцены, AI-видео, монтаж и экспорт

## Сборка
Откройте проект в Android Studio (JDK 17), дождитесь синхронизации Gradle и соберите:
`Build > Build Bundle(s) / APK(s) > Build APK(s)`

## Важно
Это начальный интерфейсный каркас, а не законченная киностудия. Генерация видео требует подключения выбранного AI-провайдера и защищённого серверного API. Не храните секретные API-ключи в APK.

## Следующие этапы
1. Локальная база проектов и автосохранение.
2. Редактор сценария и структуры фильма.
3. Библиотека персонажей с референсами.
4. Раскадровка и очередь сцен.
5. Серверный адаптер AI-видеопровайдера, статусы задач и загрузка результата.
6. Монтажная шкала, звук и сборка MP4 1080p.
7. Обработка ошибок, отмена задач и восстановление после перезапуска.

## Film project character organization

Characters can be stored in the general library or attached to a specific film project. Each film has its own character list, while the general library contains reusable unassigned characters. Removing a film also removes its project-owned scenes and characters.

## Structured AI production import

The one-prompt workflow accepts a structured JSON production package. The app imports the film title and script, creates project-owned character records, and creates ordered scenes linked to the new project. AI generation itself is provider-driven; the app does not claim that a prompt template is an AI model.


## Character continuity prompts

Each character card can produce a reusable identity prompt from the saved appearance, clothing, voice, personality, and continuity notes. Each scene can produce a scene prompt that includes the project's characters and the film's selected aspect ratio. These prompts are copied to the clipboard for use with a connected generation provider.

## Project media library

Each film has a separate media library. Users can import multiple images, video clips, and audio files through Android's document picker. The app persists document URI permissions and stores references in the project, without duplicating the original files. Assets can be opened with a compatible Android app or removed from the project.


## Scene timeline foundation

The scene list now shows an estimated combined duration and a proportional sequence bar. Scene order can be changed with up/down controls; the new order is saved with the project and is reflected in the scene sequence.
