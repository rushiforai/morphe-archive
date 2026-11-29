package io.github.sabopura.violatv.registry

/** A sentence in every language ViolaTV ships. Japanese is never optional (quality goal U2). */
data class Text(val en: String, val ja: String)

/** Whether a change of the feature's switch takes effect at once or after a restart of the app. */
enum class Restart { NONE, APP }

/** What the patches do when a fingerprint of the feature does not match exactly one place. */
enum class Mismatch {
    /** Leave the whole feature out, record why, and keep patching the rest. */
    SKIP,

    /** Stop patching: the app would break or turn unsafe without this feature. */
    FAIL,
}

/** How the user turns a feature on or off. */
enum class Control {
    /** A switch in ViolaTV's settings; [Feature.defaultOn] is its starting value. */
    SWITCH,

    /** Only by selecting its patch in Morphe Manager; [Feature.defaultOn] is the patch's default. */
    PATCH,
}

/** One value a [Choice] can take, and its name on the settings screen. */
data class Option(val value: String, val label: Text)

/**
 * A setting that picks one of [options], shown under its feature's switch while the switch is on.
 * [key] is the feature's id and one more part (`playback.default_quality.wifi`); [default] is the
 * value of one of the options. Like an id, a released key or value is never reused or renamed.
 */
data class Choice(val key: String, val title: Text, val options: List<Option>, val default: String)

/**
 * A setting that keeps a list of words or names, one per line, shown under its feature's switch while
 * the switch is on (and, with [onlyWhen], only while that choice of the same feature has that value).
 * [key] is the feature's id and one more part; the list starts empty. [hint] says what goes in it. Like an
 * id, a released key is never reused or renamed.
 */
data class WordList(val key: String, val title: Text, val hint: Text, val onlyWhen: When? = null)

/** A choice of the same feature ([choice], its key) and the [value] it must have for a setting to show. */
data class When(val choice: String, val value: String)

/**
 * A setting that is on or off on its own, shown as a check box under its feature's switch while the switch
 * is on. A feature that hides or changes several things gives each its own check, so any of them can be
 * picked without a choice that names their combinations. [key] is the feature's id and one more part.
 * Like an id, a released key is never reused or renamed.
 */
data class Check(val key: String, val title: Text, val default: Boolean)

/** A host the feature talks to, and why. Every destination is listed to the user (goals U6, T1). */
data class Destination(val host: String, val purpose: Text)

/** The line drawing that marks a group in ViolaTV's settings. */
enum class Icon { SHIELD, LOCK, PLAY, CHAT, SMILE, DANMAKU, GIFT, HOME, PERSON, APP, INFO }

/** The muted colour a group's icon is tinted with in ViolaTV's settings (decided 2026-11-24, design "G+F"). */
enum class Hue { RED, BLUE, ORANGE, VIOLET, PINK, TEAL, GOLD, GREEN, CYAN, GREY }

/**
 * One patch as Morphe Manager lists it ([patchName], [description], in English as Manager shows
 * them), and one entry of ViolaTV's settings ([title], [summary], [icon], [hue]). Each feature
 * belongs to exactly one.
 */
enum class Group(
    val patchName: String,
    val description: String,
    val title: Text,
    val summary: Text,
    val icon: Icon,
    val hue: Hue,
) {
    CORE("ViolaTV", "The ViolaTV settings screen, self-repair, and the fixes every other patch relies on.",
        Text("About this patch", "このパッチについて"), Text("Self-repair, records, reset", "自己修復・記録・初期化"), Icon.INFO, Hue.GREY),
    ADS("Block ads", "Removes stream, video, banner and picture-by-picture ads without losing points, Drops or watch time.",
        Text("Ads", "広告"), Text("Video, stream and display ads", "動画・配信・表示の広告"), Icon.SHIELD, Hue.RED),
    PRIVACY("Privacy", "Stops analytics and tracking, and removes tracking from shared links.",
        Text("Privacy", "プライバシー"), Text("Analytics, tracking, shared links", "解析・追跡・共有リンク"), Icon.LOCK, Hue.BLUE),
    PLAYBACK("Playback", "Video quality, latency, background audio, gestures and other player controls.",
        Text("Player", "プレイヤー"), Text("Playback, gestures, layout", "再生・画面と操作・レイアウト"), Icon.PLAY, Hue.ORANGE),
    CHAT("Chat", "Chat appearance, highlights, filters, timestamps and deleted messages, live and in VODs.",
        Text("Chat", "チャット"), Text("Look, highlights, filters", "表示・強調・フィルター"), Icon.CHAT, Hue.VIOLET),
    EMOTES("Third-party emotes", "7TV, BetterTTV and FrankerFaceZ emotes in chat, the emote picker and suggestions.",
        Text("Emotes", "外部のエモート"), Text("7TV, BetterTTV, FrankerFaceZ", "7TV・BetterTTV・FrankerFaceZ"), Icon.SMILE, Hue.PINK),
    DANMAKU("Danmaku chat", "Shows chat messages flying across the video.",
        Text("Danmaku", "弾幕"), Text("Show, size, speed, muted words", "表示・大きさ・速さ・NG ワード"), Icon.DANMAKU, Hue.TEAL),
    REWARDS("Channel points and Drops", "Claims channel points and Drops automatically.",
        Text("Points and Drops", "ポイントと Drops"), Text("Claim automatically", "自動で受け取る"), Icon.GIFT, Hue.GOLD),
    INTERFACE("Interface", "Hides upsells and clutter, and adjusts navigation, colors and numbers.",
        Text("Home and layout", "ホームと表示"), Text("Home, clutter, navigation", "ホーム・表示の整理"), Icon.HOME, Hue.GREEN),
    SIGNED_OUT("Watch without signing in", "Lets you watch streams without a Twitch account.",
        Text("Without signing in", "ログインせずに見る"), Text("Watch without an account", "アカウントなしで見る"), Icon.PERSON, Hue.CYAN),
    SEPARATE_APP("Separate app", "Installs ViolaTV next to the official Twitch app.",
        Text("Separate app", "別のアプリとして入れる"), Text("Next to the official app", "公式のアプリと並べて入れる"), Icon.APP, Hue.GREY),
    APP_NAME("App name and icon", "Changes the app's name and icon.",
        Text("Name and icon", "名前とアイコン"), Text("The app's name and icon", "アプリの名前とアイコン"), Icon.APP, Hue.GREY),
}

/**
 * One feature. Every field is required, so a feature cannot exist without the five facts each
 * description owes the user (goal U6): what it does, what it does not do, where it connects,
 * whether it starts on, and whether a change needs a restart.
 */
data class Feature(
    /** Stable settings key, such as `ads.stitched`. Never reuse or rename a released key. */
    val id: String,
    val group: Group,
    val title: Text,
    val does: Text,
    val doesNot: Text,
    val destinations: List<Destination>,
    val control: Control,
    val defaultOn: Boolean,
    val restart: Restart,
    val onMismatch: Mismatch,
    val choices: List<Choice> = listOf(),
    val lists: List<WordList> = listOf(),
    val checks: List<Check> = listOf(),
    /**
     * Plumbing other features share (the player's or Home's shared hooks, the settings screen itself): it has no
     * effect of its own the viewer could notice, so the settings never list it. Reports and the log still name it.
     */
    val internal: Boolean = false,
)
