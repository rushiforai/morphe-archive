package io.github.sabopura.violatv.registry

import java.io.File

/** Writes the extension's `Features` class into args[0] and the feature list into args[1]; args[2] is ViolaTV's version. */
fun main(args: Array<String>) {
    val (sources, docs) = args.take(2).map(::File)
    val problems = validate(Registry.features) + validatePresets(Presets.presets, Registry.features) +
        validateStarts(Presets.starts, Presets.presets) + validateWording(Registry.features, Presets.presets, Presets.starts)
    if (problems.isNotEmpty()) {
        System.err.println(problems.joinToString("\n", prefix = "The registry has problems:\n"))
        kotlin.system.exitProcess(1)
    }
    sources.resolve(FEATURES_PATH).writeFresh(featuresJava(Registry.features, args[2], Presets.presets, Presets.starts))
    docs.resolve("features.md").writeFresh(featuresMarkdown(Registry.features, Presets.presets, Presets.starts))
}

const val FEATURES_PATH = "io/github/sabopura/violatv/core/Features.java"

private fun File.writeFresh(text: String) {
    parentFile.mkdirs()
    writeText(text)
}

/**
 * The extension's view of the registry as plain Java: each feature's index, settings key, switch,
 * default, restart and texts, and each group's texts, icon and hue for the settings screen, and the version of the bundle.
 * Gate G5 fails on a generated field nothing reads, so this holds only what the extension uses.
 */
fun featuresJava(features: List<Feature>, version: String = "0.0.0", presets: List<Preset> = listOf(), starts: List<Start> = listOf()): String = buildString {
    appendLine("// Generated from registry/ by :registry:generateExtensionSources. Do not edit.")
    appendLine("package io.github.sabopura.violatv.core;")
    appendLine()
    appendLine("public final class Features {")
    appendLine("    private Features() {")
    appendLine("    }")
    appendLine()
    // The bundle's own version, for the report and the new version notice.
    appendLine("    public static final String VERSION = ${javaString(version)};")
    appendLine("    public static final int COUNT = ${features.size};")
    features.forEachIndexed { index, feature ->
        appendLine("    public static final int ${constantName(feature.id)} = $index;")
    }
    appendLine()
    array("String", "KEYS", features.map { javaString(it.id) })
    array("int", "GROUP", features.map { it.group.ordinal.toString() })
    array("boolean", "SWITCH", features.map { (it.control == Control.SWITCH).toString() })
    array("boolean", "INTERNAL", features.map { it.internal.toString() })
    array("boolean", "DEFAULT_ON", features.map { it.defaultOn.toString() })
    array("boolean", "NEEDS_RESTART", features.map { (it.restart == Restart.APP).toString() })
    array("String", "TITLE_EN", features.map { javaString(it.title.en) })
    array("String", "TITLE_JA", features.map { javaString(it.title.ja) })
    array("String", "DOES_EN", features.map { javaString(it.does.en) })
    array("String", "DOES_JA", features.map { javaString(it.does.ja) })
    array("String", "DOES_NOT_EN", features.map { javaString(it.doesNot.en) })
    array("String", "DOES_NOT_JA", features.map { javaString(it.doesNot.ja) })
    // More words the settings' search finds each feature by (Twitch's words, earlier titles); empty where there are none.
    array("String", "SEARCH_EN", features.map { javaString(it.searchTerms?.en ?: "") })
    array("String", "SEARCH_JA", features.map { javaString(it.searchTerms?.ja ?: "") })
    // The parts the features work without: each one's key in the ledger ("<feature>.<part>"), its feature, its name, and
    // the other features that work through it (indices), which the health list tells too.
    val parts = features.flatMap { feature -> feature.parts.map { feature to it } }
    appendLine("    public static final int PART_COUNT = ${parts.size};")
    array("String", "PART_KEYS", parts.map { (feature, part) -> javaString("${feature.id}.${part.key}") })
    array("int", "PART_FEATURE", parts.map { features.indexOf(it.first).toString() })
    array("String", "PART_TITLE_EN", parts.map { javaString(it.second.title.en) })
    array("String", "PART_TITLE_JA", parts.map { javaString(it.second.title.ja) })
    array("int[]", "PART_ALSO_FOR", parts.map { (_, part) ->
        part.alsoFor.joinToString(", ", "{", "}") { id -> features.indexOfFirst { it.id == id }.toString() }
    })
    appendLine()
    val choices = features.flatMap { feature -> feature.choices.map { feature to it } }
    appendLine("    public static final int CHOICE_COUNT = ${choices.size};")
    choices.forEachIndexed { index, (_, choice) ->
        appendLine("    public static final int CHOICE_${constantName(choice.key)} = $index;")
    }
    array("String", "CHOICE_KEYS", choices.map { javaString(it.second.key) })
    array("int", "CHOICE_FEATURE", choices.map { features.indexOf(it.first).toString() })
    array("String", "CHOICE_TITLE_EN", choices.map { javaString(it.second.title.en) })
    array("String", "CHOICE_TITLE_JA", choices.map { javaString(it.second.title.ja) })
    array("String", "CHOICE_DEFAULT", choices.map { javaString(it.second.default) })
    array("boolean", "CHOICE_SLIDER", choices.map { it.second.slider.toString() })
    // A choice shown only while another choice has a value: the choice's index (-1 for always) and the value.
    array("int", "CHOICE_SHOWN_BY", choices.map { (_, c) -> c.onlyWhen?.let { w -> choices.indexOfFirst { it.second.key == w.choice } }.toString().replace("null", "-1") })
    array("String", "CHOICE_SHOWN_WHEN", choices.map { (_, c) -> c.onlyWhen?.let { javaString(it.value) } ?: "null" })
    array("String[]", "CHOICE_VALUES", choices.map { (_, c) -> c.options.joinToString(", ", "{", "}") { javaString(it.value) } })
    array("String[]", "CHOICE_LABELS_EN", choices.map { (_, c) -> c.options.joinToString(", ", "{", "}") { javaString(it.label.en) } })
    array("String[]", "CHOICE_LABELS_JA", choices.map { (_, c) -> c.options.joinToString(", ", "{", "}") { javaString(it.label.ja) } })
    val lists = features.flatMap { feature -> feature.lists.map { feature to it } }
    appendLine("    public static final int LIST_COUNT = ${lists.size};")
    lists.forEachIndexed { index, (_, list) ->
        appendLine("    public static final int LIST_${constantName(list.key)} = $index;")
    }
    array("String", "LIST_KEYS", lists.map { javaString(it.second.key) })
    array("int", "LIST_FEATURE", lists.map { features.indexOf(it.first).toString() })
    array("String", "LIST_TITLE_EN", lists.map { javaString(it.second.title.en) })
    array("String", "LIST_TITLE_JA", lists.map { javaString(it.second.title.ja) })
    array("String", "LIST_HINT_EN", lists.map { javaString(it.second.hint.en) })
    array("String", "LIST_HINT_JA", lists.map { javaString(it.second.hint.ja) })
    // A list shown only while a choice has a value: the choice's index (-1 for always) and the value.
    array("int", "LIST_SHOWN_BY", lists.map { (_, list) -> list.onlyWhen?.let { w -> choices.indexOfFirst { it.second.key == w.choice } }.toString().replace("null", "-1") })
    array("String", "LIST_SHOWN_WHEN", lists.map { (_, list) -> list.onlyWhen?.let { javaString(it.value) } ?: "null" })
    array("boolean", "LIST_SECRET", lists.map { it.second.secret.toString() })
    val checks = features.flatMap { feature -> feature.checks.map { feature to it } }
    appendLine("    public static final int CHECK_COUNT = ${checks.size};")
    checks.forEachIndexed { index, (_, check) ->
        appendLine("    public static final int CHECK_${constantName(check.key)} = $index;")
    }
    array("String", "CHECK_KEYS", checks.map { javaString(it.second.key) })
    array("int", "CHECK_FEATURE", checks.map { features.indexOf(it.first).toString() })
    array("String", "CHECK_TITLE_EN", checks.map { javaString(it.second.title.en) })
    array("String", "CHECK_TITLE_JA", checks.map { javaString(it.second.title.ja) })
    array("boolean", "CHECK_DEFAULT", checks.map { it.second.default.toString() })
    // Every host a feature talks to, for the settings screen's list of destinations (goals U6, T1).
    val destinations = features.flatMap { feature -> feature.destinations.map { feature to it } }
    array("int", "DESTINATION_FEATURE", destinations.map { features.indexOf(it.first).toString() })
    array("String", "DESTINATION_HOST", destinations.map { javaString(it.second.host) })
    array("String", "DESTINATION_PURPOSE_EN", destinations.map { javaString(it.second.purpose.en) })
    array("String", "DESTINATION_PURPOSE_JA", destinations.map { javaString(it.second.purpose.ja) })
    // Rows that turn several switches on at once: each one's group, features, checks (indices) and texts.
    appendLine("    public static final int PRESET_COUNT = ${presets.size};")
    presets.forEachIndexed { index, preset ->
        appendLine("    public static final int PRESET_${constantName(preset.id)} = $index;")
    }
    array("int", "PRESET_GROUP", presets.map { it.group.ordinal.toString() })
    array("int[]", "PRESET_FEATURES", presets.map { p -> p.features.joinToString(", ", "{", "}") { features.indexOf(it).toString() } })
    array("int[]", "PRESET_CHECKS", presets.map { p ->
        p.checks.joinToString(", ", "{", "}") { key -> checks.indexOfFirst { it.second.key == key }.toString() }
    })
    // The choices each preset sets (indices) and the value it sets each to, in the same order.
    array("int[]", "PRESET_CHOICES", presets.map { p ->
        p.choices.keys.joinToString(", ", "{", "}") { key -> choices.indexOfFirst { it.second.key == key }.toString() }
    })
    array("String[]", "PRESET_CHOICE_VALUES", presets.map { p -> p.choices.values.joinToString(", ", "{", "}") { javaString(it) } })
    array("String", "PRESET_TITLE_EN", presets.map { javaString(it.title.en) })
    array("String", "PRESET_TITLE_JA", presets.map { javaString(it.title.ja) })
    array("String", "PRESET_DOES_EN", presets.map { javaString(it.does.en) })
    array("String", "PRESET_DOES_JA", presets.map { javaString(it.does.ja) })
    // The ways to start the settings offer at their top: each one's preset and short line.
    array("int", "START_PRESETS", starts.map { presets.indexOf(it.preset).toString() })
    array("String", "START_LINE_EN", starts.map { javaString(it.line.en) })
    array("String", "START_LINE_JA", starts.map { javaString(it.line.ja) })
    appendLine()
    appendLine("    public static final int GROUP_COUNT = ${Group.entries.size};")
    appendLine("    public static final int GROUP_CORE = ${Group.CORE.ordinal};")
    array("String", "GROUP_TITLE_EN", Group.entries.map { javaString(it.title.en) })
    array("String", "GROUP_TITLE_JA", Group.entries.map { javaString(it.title.ja) })
    array("String", "GROUP_SUMMARY_EN", Group.entries.map { javaString(it.summary.en) })
    array("String", "GROUP_SUMMARY_JA", Group.entries.map { javaString(it.summary.ja) })
    array("int", "GROUP_ICON", Group.entries.map { it.icon.ordinal.toString() })
    array("int", "GROUP_HUE", Group.entries.map { it.hue.ordinal.toString() })
    appendLine()
    Icon.entries.forEach { appendLine("    public static final int ICON_${it.name} = ${it.ordinal};") }
    Hue.entries.forEach { appendLine("    public static final int HUE_${it.name} = ${it.ordinal};") }
    appendLine("}")
}

private fun StringBuilder.array(type: String, name: String, values: List<String>) {
    if (values.isEmpty()) {
        appendLine("    public static final $type[] $name = {};")
        return
    }
    appendLine("    public static final $type[] $name = {")
    values.forEach { appendLine("        $it,") }
    appendLine("    };")
}

/** `ads.stitched` becomes `ADS_STITCHED`. */
fun constantName(id: String) = id.replace('.', '_').uppercase()

fun javaString(value: String): String = buildString {
    append('"')
    for (c in value) {
        when {
            c == '"' -> append("\\\"")
            c == '\\' -> append("\\\\")
            c == '\n' -> append("\\n")
            c < ' ' -> append("\\u%04x".format(c.code))
            else -> append(c)
        }
    }
    append('"')
}

/** The user-facing list of features: the five facts of each, in English and Japanese. */
fun featuresMarkdown(features: List<Feature>, presets: List<Preset> = listOf(), starts: List<Start> = listOf()): String = buildString {
    appendLine("# ViolaTV features")
    appendLine()
    appendLine("Generated from the registry. Each feature lists what it does, what it does not do, where it connects,")
    appendLine("whether it starts on, and whether a change needs a restart.")
    for (group in Group.entries) {
        val inGroup = features.filter { it.group == group }
        if (inGroup.isEmpty()) continue
        appendLine()
        appendLine("## ${group.patchName}")
        appendLine()
        appendLine(group.description)
        for (preset in presets.filter { it.group == group }) {
            appendLine()
            appendLine("### ${preset.title.en} / ${preset.title.ja} (one tap turns several on)")
            appendLine()
            appendLine("- Does: ${preset.does.en} / ${preset.does.ja}")
            appendLine("- Does not: ${preset.doesNot.en} / ${preset.doesNot.ja}")
            appendLine("- Turns on: ${preset.features.joinToString(", ") { "${it.title.en} / ${it.title.ja}" }} (those this app was patched with)")
            if (preset.choices.isNotEmpty()) {
                val all = preset.features.flatMap { it.choices }
                appendLine("- Sets, where you haven't picked one: " + preset.choices.entries.joinToString(", ") { (key, value) ->
                    val choice = all.first { it.key == key }
                    val option = choice.options.first { it.value == value }
                    "${choice.title.en} ${option.label.en} / ${choice.title.ja} ${option.label.ja}"
                })
            }
            if (starts.any { it.preset == preset }) appendLine("- Offered as a way to start at the top of the settings / 設定の最初の「始め方」に出る")
            val destinations = preset.features.flatMap { it.destinations }.map { it.host }.distinct()
            appendLine("- Connects to: ${if (destinations.isEmpty()) "nothing / 通信しない" else destinations.joinToString(", ") + " (through the features it turns on)"}")
            appendLine("- Starts: changes nothing until tapped / 押すまで何も変えない")
            appendLine("- Restart: ${if (preset.features.any { it.restart == Restart.APP }) "needed when it turns one of those on / それらのどれかをオンにしたときは必要" else "not needed / 不要"}")
        }
        for (feature in inGroup) {
            appendLine()
            appendLine("### ${feature.title.en} / ${feature.title.ja}")
            appendLine()
            appendLine("- Does: ${feature.does.en} / ${feature.does.ja}")
            appendLine("- Does not: ${feature.doesNot.en} / ${feature.doesNot.ja}")
            val destinations = feature.destinations.joinToString("; ") { "${it.host} (${it.purpose.en} / ${it.purpose.ja})" }
            appendLine("- Connects to: ${destinations.ifEmpty { "nothing / 通信しない" }}")
            appendLine("- Starts: ${if (feature.defaultOn) "on / オン" else "off / オフ"}")
            appendLine("- Restart: ${if (feature.restart == Restart.APP) "needed / 必要" else "not needed / 不要"}")
            for (choice in feature.choices) {
                val default = choice.options.first { it.value == choice.default }.label
                val options = choice.options.joinToString(", ") { if (it.label.en == it.label.ja) it.label.en else "${it.label.en} / ${it.label.ja}" }
                appendLine("- ${choice.title.en} / ${choice.title.ja}: $options (starts at ${default.en} / ${default.ja})")
            }
            for (check in feature.checks) {
                appendLine("- ${check.title.en} / ${check.title.ja}: a check box, ${if (check.default) "ticked / チェックあり" else "not ticked / チェックなし"} at first")
            }
            for (list in feature.lists) {
                val shown = list.onlyWhen?.let { w ->
                    val label = feature.choices.first { it.key == w.choice }.options.first { it.value == w.value }.label
                    ", shown for ${label.en} / ${label.ja}"
                } ?: ""
                appendLine("- ${list.title.en} / ${list.title.ja}: a list, one per line, empty at first (${list.hint.en} / ${list.hint.ja})$shown")
            }
        }
    }
}
