# Music Quiz Builder

![Kotlin](https://img.shields.io/badge/Kotlin-2.2-7F52FF?logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white)
![Offline](https://img.shields.io/badge/100%25%20Offline-No%20Internet%20Permission-10B981)
![License: MIT](https://img.shields.io/badge/License-MIT-F59E0B)

**Music Quiz Builder** — полностью автономное оффлайн Android-приложение (конструктор музыкальных викторин) для проведения игр с друзьями, вечеринок и домашних квизов.

> **Важно:** репозиторий и APK **не содержат музыки, названий песен или готовых сценариев**. Приложение запускается чистым — все треки, категории, подсказки, правила и аудиофайлы с устройства добавляет сам пользователь.

## Скачать готовый APK

- **Релиз v1.0:** [Releases v1.0](https://github.com/OnlyVybe/music-quiz-builder/releases/tag/v1.0)
- **Прямая ссылка (`app-debug.apk`, 15,9 МБ):** [Скачать app-debug.apk](https://github.com/OnlyVybe/music-quiz-builder/releases/download/v1.0/app-debug.apk)

---

## Основные возможности

- **100% оффлайн:** в `AndroidManifest.xml` нет `INTERNET` и `ACCESS_NETWORK_STATE`, нет GMS, Firebase, рекламы или аналитики.
- **Конструктор треков (встроенный редактор):** добавление, редактирование, удаление и изменение порядка раундов (`↑ / ↓`), поля для названия, исполнителя, года, категории/тега и текстовой подсказки.
- **Локальное аудио через Android SAF:** привязывайте аудиофайлы вопроса и ответа прямо с телефона (`OpenDocument`, `takePersistableUriPermission`) с предпрослушиванием и безопасной очисткой битых ссылок.
- **Экспорт / импорт сценариев (JSON):** сохраняйте и передавайте структуру квиза (название, правила, треки, категории и подсказки) без аудиофайлов.
- **Настраиваемые название и правила:** редактируйте заголовок, подзаголовок и текст правил, которые показываются при первом запуске, перед стартом игры и из меню.
- **Плавный звук и удобное управление:** `MediaPlayer` с **fade-out (~600 мс)** при паузе и переходах, `AudioFocusRequest`, пауза при отключении наушников/колонки (`ACTION_AUDIO_BECOMING_NOISY`) и в `onStop()`.
- **Независимый ползунок громкости:** прямо в раунде (popover по кнопке громкости) и в настройках — меняет громкость живого плеера без перезапуска трека.
- **Полноценный подсчёт очков:** честная система `votesByRound`, массовые кнопки **«Отметить всех» / «Снять все»**, учёт ответов **«Без подсказки»**, **«Лучшая серия»** подряд, автоматические номинации по категориям и график **«Гонка лидеров»** (Топ-5) на чистом Compose `Canvas`.
- **Две темы оформления:** современная тёмная (графит/индиго) и чистая светлая (белая).

---

## Скриншоты

> На скриншотах используются только вымышленные демонстрационные данные (`Demo Track 1..6`, `Demo Artist`, `Player 1..5`). В самом приложении и в APK нет встроенных песен или аудиофайлов.

### Главный экран — тёмная и светлая темы

| Тёмная тема | Светлая тема |
| :---: | :---: |
| <img src="docs/screenshots/01_home_dark.png" width="260" alt="Главный экран — тёмная тема" /> | <img src="docs/screenshots/02_home_light.png" width="260" alt="Главный экран — светлая тема" /> |

### Правила игры, раунд «Угадываем» и громкость

| Всплывающие правила | Фаза «Угадываем» | Ползунок громкости |
| :---: | :---: | :---: |
| <img src="docs/screenshots/03_rules_popup.png" width="240" alt="Всплывающее окно правил" /> | <img src="docs/screenshots/04_round_guess.png" width="240" alt="Фаза Угадываем" /> | <img src="docs/screenshots/05_volume_popover.png" width="240" alt="Ползунок громкости" /> |

### Ответ, голосование и полноэкранный показ

| Правильный ответ и голосование | На весь экран для комнаты |
| :---: | :---: |
| <img src="docs/screenshots/06_round_answer_voting.png" width="260" alt="Правильный ответ и голосование" /> | <img src="docs/screenshots/07_round_fullscreen.png" width="260" alt="Полноэкранный показ ответа" /> |

### Конструктор треков, сетка раундов и итоги

| Конструктор треков | Сетка раундов | Итоги, Топ-3 и номинации |
| :---: | :---: | :---: |
| <img src="docs/screenshots/08_tracks_editor.png" width="240" alt="Конструктор треков" /> | <img src="docs/screenshots/09_players_and_grid.png" width="240" alt="Сетка раундов" /> | <img src="docs/screenshots/10_results_top3_chart.png" width="240" alt="Итоги и Топ-3" /> |

---

## Как собрать APK

### Требования
- Android Studio (или JDK 17–25 + Android SDK Platform 34)
- `minSdk = 26` (Android 8.0+), `compileSdk = 34`, `targetSdk = 34`

### Сборка из терминала
```bash
git clone https://github.com/OnlyVybe/music-quiz-builder.git
cd music-quiz-builder
./gradlew assembleDebug
```
Готовый APK появится по пути:
```text
app/build/outputs/apk/debug/app-debug.apk
```

### Подписанная release-сборка (опционально)
Если файла ключей нет, проект продолжает собираться без ошибок (unsigned release / debug). Для подписания release APK создайте локально `keystore.properties` в корне проекта (он добавлен в `.gitignore`):
```properties
storeFile=path/to/your-release.keystore
storePassword=YOUR_STORE_PASSWORD
keyAlias=YOUR_KEY_ALIAS
keyPassword=YOUR_KEY_PASSWORD
```
Либо задайте переменные окружения `ANDROID_KEYSTORE_PATH`, `ANDROID_KEYSTORE_PASSWORD`, `ANDROID_KEY_ALIAS`, `ANDROID_KEY_PASSWORD` (удобно для CI/CD). После этого выполните:
```bash
./gradlew assembleRelease
```

---

## Как добавить свои треки, аудио и правила

1. Откройте **«Конструктор треков»** → **«Добавить раунд»**.
2. Введите **название трека** (обязательно), а при желании — исполнителя, год, **категорию/тег** (используется для автоматических номинаций) и **текстовую подсказку**.
3. Нажмите **«Выбрать аудиофайл с телефона»** отдельно для вопроса и для ответа (поддерживаются стандартные аудиоформаты Android: `.mp3`, `.m4a`, `.wav`, `.ogg` и др.). При необходимости можно играть и **без** прикреплённого аудио — с внешнего плеера.
4. В разделе **«Правила и настройки»** можно изменить **название игры**, **подзаголовок**, **текст правил**, переключить **тёмную / светлую тему**, а также **экспортировать или импортировать** текстовый сценарий квиза в формате `JSON`.
5. В разделе **«Игроки»** добавьте участников по одному или кнопкой **«Добавить 10 игроков»**.

---

## Стек технологий

- **Kotlin** + **Jetpack Compose** + **Material 3**
- **MVVM** + `StateFlow`
- **Android Storage Access Framework (SAF)** для безопасного доступа к локальным аудиофайлам и JSON-файлам
- **`MediaPlayer`** + `AudioFocusRequest` + плавный fade-out
- **Compose `Canvas`** для графика «Гонка лидеров» (без сторонних библиотек)
- Атомарное локальное хранение состояния в `filesDir/music_quiz_state.json`

---

## Лицензия

Проект распространяется под лицензией [MIT](LICENSE) — © 2026 OnlyVybe.
