package io.github.sabopura.violatv.registry

/**
 * How ViolaTV's settings word things (decided 2026-12-01): the words they don't use, each with what to write instead,
 * and how a feature's title starts. A viewer can't tell Twitch's inner parts apart on screen, so a text names what
 * they see; each thing goes by one name, and Twitch's things by the words Twitch's own screens use (in 32.2.0). Words
 * quoted from a screen or a feature's title (in 「」 or "") are those names and are left alone.
 */
object Wording {
    /** English words the settings don't use (matched as the start of a word, in any case), and what to write instead. */
    val en: Map<String, String> = mapOf(
        "React Native" to "Twitch's newer screens (the Home you get signed in) or the newer player",
        "Compose" to "some of Twitch's newer buttons",
        "GQL" to "what it asks Twitch",
        "IRC" to "chat",
        "native" to "the Android player",
        "hook" to "base",
        "manifest" to "what the app declares",
        "VOD" to "video",
        "colour" to "color",
        "minimise" to "minimize",
        "favourite" to "favorite",
        "multiview" to "\"Keep beside\"",
        "director strip" to "\"Watch together\"",
    )

    /** Japanese words the settings don't use, and what to write instead. */
    val ja: Map<String, String> = mapOf(
        "React Native" to "Twitch の新しい画面（ログインしたときのホーム）か新しいプレイヤー",
        "Compose" to "Twitch の新しい一部のボタン",
        "GQL" to "Twitch に聞く",
        "IRC" to "チャット",
        "ネイティブ" to "Android 版のプレイヤー",
        "フック" to "土台",
        "差し込み口" to "土台",
        "マニフェスト" to "アプリの宣言",
        "VOD" to "動画",
        "アーカイブ" to "動画",
        "メッセージ" to "発言",
        "コメント" to "発言",
        "返事" to "返信",
        "スタンプ" to "エモート",
        "スマホ" to "端末",
        "電話" to "端末",
        "マルチビュー" to "「横に残す」",
        "視点" to "並べた配信",
        "ディレクター" to "「一緒に見る」",
        "遅れ" to "遅延",
        "時間差" to "遅延",
        "共有チャット" to "統合チャット（Twitch の言葉）",
        "視聴ストリーク" to "連続視聴記録（Twitch の言葉）",
        "Bits" to "ビッツ（Twitch の言葉）",
        "Power-ups" to "パワーアップ（Twitch の言葉）",
        "数え下げ" to "カウントダウン",
        "一行" to "1 行",
        "2つ目" to "2 つ目",
    )

    /**
     * The words an English title starts with (after a name and a colon, as in "Clear Stage: put …"): what turning it
     * on does, said first.
     */
    val verbs: Set<String> = setOf(
        "Add", "Avoid", "Block", "Change", "Check", "Claim", "Clean", "Close", "Cover", "Don't", "Even", "Fetch", "Fill",
        "Fly", "Gather", "Get", "Hide", "Highlight", "Hold", "Install", "Keep", "Make", "Open", "Pinch", "Play", "Put",
        "Receive", "Reload", "Remember", "Ride", "Save", "Say", "Search", "Set", "Show", "Skip", "Sort", "Start", "Stay",
        "Stop", "Tap", "Tidy", "Tint", "Translate", "Turn", "Use", "Watch",
    )

    /** How a Japanese title ends once a name before "：" and a note in （） at its end are set aside: a verb, as in 〜を隠す. */
    val jaEnding = Regex("(る|す|う|く|ぐ|む|ぶ|つ|ない)$")

    private val enQuoted = Regex("\"[^\"]*\"")
    private val jaQuoted = Regex("「[^「」]*」")
    private val jaNote = Regex("（[^（）]*）$")
    private val enWords = en.keys.associateWith { Regex("\\b" + Regex.escape(it), RegexOption.IGNORE_CASE) }

    /** The words of [text] that aren't quoted: 「」 can nest, so the innermost go first. */
    fun unquotedJa(text: String): String {
        var left = text
        while (true) {
            val next = jaQuoted.replace(left, " ")
            if (next == left) return left
            left = next
        }
    }

    fun unquotedEn(text: String): String = enQuoted.replace(text, " ")

    /** The words of [text] the settings don't use, each with what to write instead. */
    fun avoidedIn(text: Text): List<String> =
        enWords.filter { (_, word) -> word.containsMatchIn(unquotedEn(text.en)) }.map { (key, _) -> "\"$key\" (write ${en.getValue(key)})" } +
            ja.filter { (key, _) -> key in unquotedJa(text.ja) }.map { (key, instead) -> "\"$key\" (write $instead)" }

    /** Whether [title] says first what turning the feature on does, in both languages. */
    fun saysWhatItDoes(title: Text): Boolean {
        val en = title.en.substringAfter(": ")
        val ja = jaNote.replace(title.ja.substringAfter("："), "")
        return en.substringBefore(' ').replaceFirstChar { it.uppercaseChar() } in verbs && jaEnding.containsMatchIn(ja)
    }
}

/**
 * Problems with the wording of [features], [presets] and [starts], one sentence each (see [Wording]): a word the settings
 * don't use in any text a viewer reads, and the title of a feature the settings list that doesn't say what it does.
 */
fun validateWording(features: List<Feature>, presets: List<Preset> = listOf(), starts: List<Start> = listOf()): List<String> {
    val problems = mutableListOf<String>()
    fun look(owner: String, name: String, text: Text) {
        for (word in Wording.avoidedIn(text)) problems += "$owner: $name uses $word"
    }
    for (group in Group.entries) {
        look("group ${group.name}", "title", group.title)
        look("group ${group.name}", "summary", group.summary)
        look("group ${group.name}", "description", Text(group.description, ""))
    }
    for (feature in features) {
        val id = feature.id
        look(id, "title", feature.title)
        look(id, "does", feature.does)
        look(id, "doesNot", feature.doesNot)
        for (destination in feature.destinations) look(id, "purpose of ${destination.host}", destination.purpose)
        for (choice in feature.choices) {
            look(choice.key, "title", choice.title)
            for (option in choice.options) look(choice.key, "label of ${option.value}", option.label)
        }
        for (list in feature.lists) {
            look(list.key, "title", list.title)
            look(list.key, "hint", list.hint)
        }
        for (check in feature.checks) look(check.key, "title", check.title)
        if (!feature.internal && !Wording.saysWhatItDoes(feature.title)) {
            problems += "$id: the title doesn't say first what it does (\"${feature.title.en}\" / 「${feature.title.ja}」)"
        }
    }
    for (preset in presets) {
        look(preset.id, "title", preset.title)
        look(preset.id, "does", preset.does)
        look(preset.id, "doesNot", preset.doesNot)
    }
    for (start in starts) look(start.preset.id, "its line", start.line)
    return problems
}
