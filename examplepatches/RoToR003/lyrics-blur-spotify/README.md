# spotify-patches (Morphe)

Репозиторій з [Morphe](https://morphe.software)-патчем для Android-застосунку **Spotify**. Підтримуваний застосунок: **Spotify 9.2.4.2644** (`.apkm`, APKMirror).

## Стан

- **Tactile feedback (патч тактильного відгуку) — готовий до тестування (2026-11-30).** Замість ледь відчутного стокового «тіку» кожне натискання кнопки у Spotify грає короткий, щільний вібраційний патерн, розрахований на амплітудні LRA-мотори (напр., AAC ESA1016): різкий атака-імпульс, щільне тіло, швидкий затух. Однаковий у всьому застосунку.
- **Lyrics blur повністю видалено (2026-11-29)** — ніколи не був підтверджений на пристрої. Історія у git.
- **Метадані перезавершено:** у бандлі — **лише наш патч** (див. «Що в бандлі»).

## Що в бандлі

`.mpp` містить **тільки цей репозиторій**:

- **Tactile feedback** — усе. Жодних чужих патчів (upstream southstar21-patches використовується як тулчейн збірки, його вихідні коди видаляються під час складання — див. `scripts/prepare-upstream.sh`).

## Як додати бандл у Morphe (Remote source)

1. Morphe → **Sources** → **Add** → **Remote**.
2. Вставте `https://github.com/RoToR003/lyrics-blur-spotify` (або відкрийте deep-link `https://morphe.software/add-source?github=RoToR003/lyrics-blur-spotify`).
3. Morphe читає `patches-bundle.json` у корені `main` і тягне `patches.mpp` з rolling prerelease [bundle-latest](https://github.com/RoToR003/lyrics-blur-spotify/releases/tag/bundle-latest).

Бандл **неофіційний**, без підпису; патч перевірений компіляцією на CI, але **не перевірений на пристрої проти чужих збірок** — тільки проти 9.2.4.2644.

## Налаштування патча (в Morphe)

При встановленні патча Morphe покаже дві опції:

| Опція | Значення | За замовчуванням | Примітки |
|---|---|---|---|
| **Haptic pattern** | `Tactile` / `Bloom` / `Double tap` | `Tactile` | Форма вібрації. Tactile — різкий атака + щільне тіло + швидкий спад; Bloom — наростання до удару з м'яким хвостом; Double tap — два чіткі імпульси. |
| **Vibration strength** | `Soft` / `Standard` / `Strong` | `Standard` | Амплітуда (0.72× / 0.88× / 1.0× від базових значень). На моторах без amplitude-control усе грає на повну гучність; на ESA1016 амплітуда повністю керована. |

Радимо почати з **Tactile + Standard** (на пристрої вже помітно і приємно), за потреби підняти до **Strong**.

⚠️ Патч поважає системне налаштування **«Тактильний відгук / Touch feedback»** (`Settings.System haptic_feedback_enabled`): якщо воно вимкнено — вібрації не буде. Увімкніть його (Налаштування → Звук і вібрація).

## Як протестувати на пристрої

1. Встановіть цільовий **Spotify 9.2.4.2644** (`.apkm`).
2. Додайте Remote source (див. вище), застосуйте патч **Tactile feedback** до APK, встановіть.
3. Перевірте:
   - нижня навігація (кілька вкладок поспіль — жодних «мертвих» тапів);
   - play/pause, next/previous, like/dislike, shuffle/repeat — усі мають «ударний» відгук;
   - свайпи/тапи в плеєрі, повноекранний плеєр, черга;
   - довге натискання та перемикання опцій — теж тактильно;
   - клавіатура/пошук — відгук не має зникнути й не має «залипати».
4. Якщо вібрації немає взагалі: (а) перевірте, що «Touch feedback» увімкнено в системі; (б) що застосовано правильний варіант патча (не skip); (в) що версія Spotify — саме 9.2.4.2644.
5. Якщо «сильніше» потрібне на слабкіших моторах — поставте **Strong**; якщо різко — **Soft** з Tactile.

## Як зібрати локально

```
GITHUB_ACTOR=<ви> GITHUB_TOKEN=<github-token read:packages> ./scripts/build-mpp.sh
```
(потрібні JDK 21, Android SDK, токен з `read:packages`; результат лише локально у `./out/`). CI на кожний push/PR робить те саме без локального оточення; публікація `bundle-latest` **лише вручну** (`gh workflow run build-mpp.yml --ref main`), див. `.github/workflows/build-mpp.yml`.

## Структура

- `patches/src/main/kotlin/app/southstar21/patches/spotify/haptics/HapticsPatch.kt` — сам патч: fingerprint'и на `Lp/d2z;->a(I)V` і `Lp/zdq1;->a(I)V` (обидва реалізатори LocalHapticFeedback у Compose), ін'єкція виклику `HapticsExtension.play(View,int)`, опції Pattern/Strength;
- `extensions/spotify/src/main/java/app/southstar21/extension/spotify/haptics/HapticsExtension.java` — двигун вібрації (амплітудні хвилі, перевірка amplitude-control, системний gate, fallback на `performHapticFeedback`);
- `scripts/prepare-upstream.sh` — зрізає вихідні апстріму, щоб у бандлі був лише наш патч (викликається і в CI, і локально);
- `scripts/add-app-target.py` — додає AppTarget 9.2.4.2644 до цільового списку апстріму;
- `scripts/build-mpp.sh` — локальна збірка (дзеркало CI);
- `patches-bundle.json` — метадані публікації для Morphe (оновлюється CI при публікації);
- `.github/workflows/build-mpp.yml` — CI: build + publish (dispatch-only).
