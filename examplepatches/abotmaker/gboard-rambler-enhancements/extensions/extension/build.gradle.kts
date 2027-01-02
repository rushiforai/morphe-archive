import java.nio.charset.StandardCharsets
import javax.xml.parsers.DocumentBuilderFactory
import org.w3c.dom.Element
import org.w3c.dom.Node

private data class SettingsStringEntry(
    val name: String,
    val formatted: Boolean,
    val english: String,
)

private data class SettingsPluralEntry(
    val name: String,
    val englishQuantities: Map<String, String>,
)

private data class ParsedSettingsLocale(
    val qualifier: String,
    val languageTag: String,
    val strings: Map<String, String>,
    val plurals: Map<String, Map<String, String>>,
)

private val FORMAT_PLACEHOLDER_REGEX = Regex(
    """%(?:(\d+)\$)?([-+# 0,(]*)(?:\d+)?(?:\.\d+)?([bBhHsScCdoxXeEfgGaAtTn%])"""
)

private val VALID_PLURAL_QUANTITIES = setOf("zero", "one", "two", "few", "many", "other")

private val NATIVE_PATCH_ENTRY_KEYS = listOf(
    "rambler_section_hub",
    "rambler_enhancements_entry_title",
    "rambler_enhancements_entry_summary",
    "rambler_enh_pref_hub_title",
    "rambler_enh_pref_github_title",
    "rambler_enh_pref_github_summary",
    "rambler_enh_pref_x_title",
    "rambler_enh_pref_x_summary",
)

private fun Element.childElements(name: String? = null): List<Element> =
    (0 until childNodes.length)
        .map { childNodes.item(it) }
        .filter { node ->
            node.nodeType == Node.ELEMENT_NODE && (name == null || node.nodeName == name)
        }
        .map { it as Element }

private fun canonicalizePrimaryLanguage(code: String): String = when (code.lowercase()) {
    "in" -> "id"
    "iw" -> "he"
    "ji" -> "yi"
    else -> code.lowercase()
}

private fun qualifierToLanguageTag(qualifier: String): String {
    if (qualifier == "values") {
        return "en"
    }
    require(qualifier.startsWith("values-")) {
        "Unsupported settings-text resource directory: $qualifier"
    }
    val suffix = qualifier.removePrefix("values-")
    if (suffix.startsWith("b+")) {
        val parts = suffix.removePrefix("b+").split("+").filter { it.isNotBlank() }
        require(parts.isNotEmpty()) { "Invalid BCP-47 qualifier: $qualifier" }
        val normalized = parts.mapIndexed { idx, part ->
            when {
                idx == 0 -> canonicalizePrimaryLanguage(part)
                part.length == 4 -> part.lowercase().replaceFirstChar { it.uppercaseChar() }
                part.length == 2 || (part.length == 3 && part.all { it.isDigit() }) -> part.uppercase()
                else -> part
            }
        }
        return normalized.joinToString("-")
    }
    val regionMatch = Regex("^([a-zA-Z]{2,3})-r([a-zA-Z]{2}|\\d{3})$").matchEntire(suffix)
    if (regionMatch != null) {
        val lang = canonicalizePrimaryLanguage(regionMatch.groupValues[1])
        val region = regionMatch.groupValues[2].uppercase()
        return "$lang-$region"
    }
    require(Regex("^[a-zA-Z]{2,3}$").matches(suffix)) {
        "Unsupported settings-text locale qualifier: $qualifier"
    }
    return canonicalizePrimaryLanguage(suffix)
}

private fun extractFormatPlaceholders(value: String): Map<Int, Char> {
    val result = sortedMapOf<Int, Char>()
    var implicitIndex = 1
    for (match in FORMAT_PLACEHOLDER_REGEX.findAll(value)) {
        val conversion = match.groupValues[3][0]
        if (conversion == '%' || conversion == 'n') {
            continue
        }
        val explicitIndex = match.groupValues[1].toIntOrNull()
        val position = explicitIndex ?: implicitIndex++
        val normalizedType = when (conversion.lowercaseChar()) {
            'd', 'o', 'x' -> 'd'
            'e', 'f', 'g', 'a' -> 'f'
            's', 'h' -> 's'
            'c' -> 'c'
            'b' -> 'b'
            else -> conversion.lowercaseChar()
        }
        val previous = result[position]
        if (previous != null) {
            require(previous == normalizedType) {
                "Conflicting format conversions for position $position in: $value"
            }
        } else {
            result[position] = normalizedType
        }
    }
    return result
}

private fun escapeXmlText(value: String): String = value
    .replace("&", "&amp;")
    .replace("<", "&lt;")
    .replace(">", "&gt;")

private fun decodeAndroidEscapes(value: String): String = value
    .replace("\\n", "\n")
    .replace("\\t", "\t")
    .replace("\\'", "'")
    .replace("\\\"", "\"")
    .replace("\\?", "?")
    .replace("\\@", "@")

private fun escapeJavaString(value: String): String = decodeAndroidEscapes(value)
    .replace("\\", "\\\\")
    .replace("\"", "\\\"")
    .replace("\r", "\\r")
    .replace("\n", "\\n")
    .replace("\t", "\\t")

private fun escapeJsonString(value: String): String = buildString {
    for (ch in decodeAndroidEscapes(value)) {
        when (ch) {
            '\\' -> append("\\\\")
            '"' -> append("\\\"")
            '\n' -> append("\\n")
            '\r' -> append("\\r")
            '\t' -> append("\\t")
            else -> append(ch)
        }
    }
}

private fun localeMethodSuffix(languageTag: String): String =
    languageTag.replace(Regex("[^A-Za-z0-9]"), "_")

extension {
    name = "extensions/rambler-enhancements.rve"
}

val extensionNamespace = "dev.abotmaker.ramblerenhancements"
val settingsTextDir = layout.projectDirectory.dir("src/main/settings-text")
val generatedSettingsTextResDir = layout.buildDirectory.dir("generated/settingsText/res")
val generatedSettingsTextJavaDir = layout.buildDirectory.dir("generated/source/settingsText/java")
val generatedPatchStringsDir = layout.buildDirectory.dir("generated/settingsText/patch-strings")

android {
    namespace = extensionNamespace

    defaultConfig {
        minSdk = 26
        buildConfigField("String", "PATCH_VERSION", "\"${project.version}\"")
    }

    buildFeatures {
        buildConfig = true
    }

    sourceSets.named("main") {
        java.directories.add(generatedSettingsTextJavaDir.get().asFile.absolutePath)
        res.directories.add(generatedSettingsTextResDir.get().asFile.absolutePath)
    }

    lint {
        abortOnError = true
        checkReleaseBuilds = false
        checkOnly += "NewApi"
    }
}

// Robolectric normally downloads Android itself in the middle of a test run, without a retry or a cache,
// so one network hiccup fails the build. Let Gradle fetch it instead, like every other dependency.
// These are the Android versions named in the tests' @Config(sdk = ...) plus the newest one Robolectric knows,
// which it always loads. The build numbers belong to Robolectric 4.14.1, so update them together with it.
// Each one gets its own configuration, because Gradle would otherwise keep only the newest.
val robolectricAndroid = listOf(
    "13-robolectric-9030017-i7",
    "14-robolectric-10818077-i7",
    "15-robolectric-12650502-i7",
).map { version ->
    configurations.detachedConfiguration(
        dependencies.create("org.robolectric:android-all-instrumented:$version"),
    ).apply { isTransitive = false }
}

dependencies {
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.robolectric:robolectric:4.14.1")
}

val generateSettingsText = tasks.register("generateSettingsText") {
    inputs.dir(settingsTextDir)
    inputs.property("namespace", extensionNamespace)
    outputs.dir(generatedSettingsTextResDir)
    outputs.dir(generatedSettingsTextJavaDir)
    outputs.dir(generatedPatchStringsDir)

    doLast {
        val baseDir = settingsTextDir.asFile
        val baseFile = baseDir.resolve("values/rambler_settings_strings.xml")
        require(baseFile.isFile) {
            "Missing English settings text authority at ${baseFile.absolutePath}"
        }

        val documentBuilderFactory = DocumentBuilderFactory.newInstance().apply {
            setFeature("http://apache.org/xml/features/disallow-doctype-decl", true)
            setFeature("http://xml.org/sax/features/external-general-entities", false)
            setFeature("http://xml.org/sax/features/external-parameter-entities", false)
            isExpandEntityReferences = false
        }

        fun parseResourceXml(file: java.io.File): Element {
            val document = documentBuilderFactory.newDocumentBuilder().parse(file)
            val root = document.documentElement
            require(root.nodeName == "resources") {
                "${file.absolutePath} must use a <resources> root"
            }
            return root
        }

        val baseRoot = parseResourceXml(baseFile)
        val seenNames = linkedSetOf<String>()
        val stringEntries = mutableListOf<SettingsStringEntry>()
        val pluralEntries = mutableListOf<SettingsPluralEntry>()
        for (entry in baseRoot.childElements()) {
            val type = entry.nodeName
            require(type == "string" || type == "plurals") {
                "Unsupported settings text type in ${baseFile.name}: $type"
            }
            val name = entry.getAttribute("name")
            require(name.isNotBlank() && seenNames.add(name)) {
                "Settings text names must be non-blank and unique: $name"
            }
            if (type == "string") {
                stringEntries.add(
                    SettingsStringEntry(
                        name = name,
                        formatted = entry.getAttribute("formatted") != "false",
                        english = entry.textContent,
                    )
                )
            } else {
                val quantities = linkedMapOf<String, String>()
                for (item in entry.childElements("item")) {
                    val quantity = item.getAttribute("quantity")
                    require(quantity in VALID_PLURAL_QUANTITIES && !quantities.containsKey(quantity)) {
                        "$name has invalid or duplicate plural quantity: $quantity"
                    }
                    quantities[quantity] = item.textContent
                }
                require(quantities.isNotEmpty() && quantities.containsKey("other")) {
                    "$name must define at least an 'other' plural quantity"
                }
                pluralEntries.add(SettingsPluralEntry(name = name, englishQuantities = quantities))
            }
        }
        require(stringEntries.isNotEmpty()) { "English settings text authority must not be empty" }

        val stringEntryByName = stringEntries.associateBy { it.name }
        val pluralEntryByName = pluralEntries.associateBy { it.name }

        val translatedLocales = mutableListOf<ParsedSettingsLocale>()
        val seenLanguageTags = linkedSetOf("en")
        val localeDirs = (baseDir.listFiles() ?: emptyArray())
            .filter { it.isDirectory && it.name.startsWith("values-") }
            .sortedBy { it.name }

        for (dir in localeDirs) {
            val file = dir.resolve("rambler_settings_strings.xml")
            if (!file.isFile) {
                continue
            }
            val languageTag = qualifierToLanguageTag(dir.name)
            require(seenLanguageTags.add(languageTag)) {
                "Duplicate settings text language tag '$languageTag' from ${dir.name}"
            }
            val root = parseResourceXml(file)
            val strings = linkedMapOf<String, String>()
            val plurals = linkedMapOf<String, Map<String, String>>()
            val seenLocalNames = linkedSetOf<String>()
            for (entry in root.childElements()) {
                val type = entry.nodeName
                if (type != "string" && type != "plurals") {
                    continue
                }
                val name = entry.getAttribute("name")
                require(name.isNotBlank() && seenLocalNames.add(name)) {
                    "${dir.name}/${file.name} has blank or duplicate name: $name"
                }
                if (type == "string") {
                    val baseEntry = stringEntryByName[name] ?: continue
                    val value = entry.textContent
                    if (baseEntry.formatted) {
                        val expected = extractFormatPlaceholders(baseEntry.english)
                        val actual = extractFormatPlaceholders(value)
                        require(expected == actual) {
                            "${dir.name}/${file.name} '$name' format placeholders mismatch: " +
                                "expected $expected, got $actual"
                        }
                    }
                    strings[name] = value
                } else {
                    val basePlural = pluralEntryByName[name] ?: continue
                    val expected = extractFormatPlaceholders(basePlural.englishQuantities.getValue("other"))
                    val quantities = linkedMapOf<String, String>()
                    for (item in entry.childElements("item")) {
                        val quantity = item.getAttribute("quantity")
                        require(quantity in VALID_PLURAL_QUANTITIES && !quantities.containsKey(quantity)) {
                            "${dir.name}/${file.name} '$name' has invalid/duplicate plural quantity: $quantity"
                        }
                        val value = item.textContent
                        val actual = extractFormatPlaceholders(value)
                        require(expected == actual) {
                            "${dir.name}/${file.name} '$name[$quantity]' format placeholders mismatch: " +
                                "expected $expected, got $actual"
                        }
                        quantities[quantity] = value
                    }
                    if (quantities.isNotEmpty()) {
                        plurals[name] = quantities
                    }
                }
            }
            translatedLocales.add(
                ParsedSettingsLocale(
                    qualifier = dir.name,
                    languageTag = languageTag,
                    strings = strings,
                    plurals = plurals,
                )
            )
        }

        // 1. Write Android res XML files (for R.string/R.plurals generation & Robolectric tests).
        val resRoot = generatedSettingsTextResDir.get().asFile
        if (resRoot.exists()) {
            resRoot.deleteRecursively()
        }
        val englishOut = resRoot.resolve("values/rambler_settings_strings.xml")
        englishOut.parentFile.mkdirs()
        englishOut.writeText(buildString {
            appendLine("<?xml version=\"1.0\" encoding=\"utf-8\"?>")
            appendLine("<resources>")
            stringEntries.forEach { entry ->
                append("    <string name=\"")
                append(entry.name)
                if (!entry.formatted) {
                    append("\" formatted=\"false")
                }
                append("\">")
                append(escapeXmlText(entry.english))
                appendLine("</string>")
            }
            pluralEntries.forEach { entry ->
                append("    <plurals name=\"")
                append(entry.name)
                appendLine("\">")
                entry.englishQuantities.forEach { (quantity, text) ->
                    append("        <item quantity=\"")
                    append(quantity)
                    append("\">")
                    append(escapeXmlText(text))
                    appendLine("</item>")
                }
                appendLine("    </plurals>")
            }
            appendLine("</resources>")
        }, StandardCharsets.UTF_8)

        translatedLocales.forEach { locale ->
            val out = resRoot.resolve("${locale.qualifier}/rambler_settings_strings.xml")
            out.parentFile.mkdirs()
            out.writeText(buildString {
                appendLine("<?xml version=\"1.0\" encoding=\"utf-8\"?>")
                appendLine("<resources>")
                stringEntries.forEach { entry ->
                    val translated = locale.strings[entry.name] ?: return@forEach
                    append("    <string name=\"")
                    append(entry.name)
                    if (!entry.formatted) {
                        append("\" formatted=\"false")
                    }
                    append("\">")
                    append(escapeXmlText(translated))
                    appendLine("</string>")
                }
                pluralEntries.forEach { entry ->
                    val quantities = locale.plurals[entry.name] ?: return@forEach
                    append("    <plurals name=\"")
                    append(entry.name)
                    appendLine("\">")
                    quantities.forEach { (quantity, text) ->
                        append("        <item quantity=\"")
                        append(quantity)
                        append("\">")
                        append(escapeXmlText(text))
                        appendLine("</item>")
                    }
                    appendLine("    </plurals>")
                }
                appendLine("</resources>")
            }, StandardCharsets.UTF_8)
        }

        // 2. Write in-code Java catalog packaged inside the Morphe extension dex.
        val allLanguageTags = listOf("en") + translatedLocales.map { it.languageTag }
        val chunkSize = 200
        val javaOutput = generatedSettingsTextJavaDir.get().asFile.resolve(
            "${extensionNamespace.replace('.', '/')}/RamblerTextCatalog.java"
        )
        javaOutput.parentFile.mkdirs()
        javaOutput.writeText(buildString {
            appendLine("package $extensionNamespace;")
            appendLine()
            appendLine("import java.util.Collections;")
            appendLine("import java.util.HashMap;")
            appendLine("import java.util.Map;")
            appendLine("import java.util.concurrent.ConcurrentHashMap;")
            appendLine()
            appendLine("/** Generated by :extensions:extension:generateSettingsText. Do not edit by hand. */")
            appendLine("final class RamblerTextCatalog {")
            append("    private static final String[] SUPPORTED_LANGUAGE_TAGS = {")
            append(allLanguageTags.joinToString(", ") { "\"${escapeJavaString(it)}\"" })
            appendLine("};")
            appendLine("    private static final Map<Integer, String> ENGLISH = createLocale_en();")
            appendLine("    private static final Map<String, Map<Integer, String>> LOCALE_CACHE =")
            appendLine("            new ConcurrentHashMap<String, Map<Integer, String>>();")
            appendLine()
            appendLine("    private RamblerTextCatalog() {")
            appendLine("    }")
            appendLine()
            appendLine("    static String[] supportedLanguageTags() {")
            appendLine("        return SUPPORTED_LANGUAGE_TAGS.clone();")
            appendLine("    }")
            appendLine()
            appendLine("    static boolean isSupportedLanguageTag(String languageTag) {")
            appendLine("        if (languageTag == null) {")
            appendLine("            return false;")
            appendLine("        }")
            appendLine("        for (String tag : SUPPORTED_LANGUAGE_TAGS) {")
            appendLine("            if (tag.equals(languageTag)) {")
            appendLine("                return true;")
            appendLine("            }")
            appendLine("        }")
            appendLine("        return false;")
            appendLine("    }")
            appendLine()
            appendLine("    static String template(int resId, String languageTag) {")
            appendLine("        if (languageTag != null && !\"en\".equals(languageTag)) {")
            appendLine("            Map<Integer, String> localized = templatesFor(languageTag);")
            appendLine("            String value = localized.get(resId);")
            appendLine("            if (value != null) {")
            appendLine("                return value;")
            appendLine("            }")
            appendLine("        }")
            appendLine("        return ENGLISH.get(resId);")
            appendLine("    }")
            appendLine()
            appendLine("    private static Map<Integer, String> templatesFor(String languageTag) {")
            appendLine("        Map<Integer, String> cached = LOCALE_CACHE.get(languageTag);")
            appendLine("        if (cached != null) {")
            appendLine("            return cached;")
            appendLine("        }")
            appendLine("        Map<Integer, String> created;")
            appendLine("        switch (languageTag) {")
            translatedLocales.forEach { locale ->
                val suffix = localeMethodSuffix(locale.languageTag)
                appendLine("            case \"${escapeJavaString(locale.languageTag)}\":")
                appendLine("                created = createLocale_$suffix();")
                appendLine("                break;")
            }
            appendLine("            default:")
            appendLine("                created = Collections.emptyMap();")
            appendLine("                break;")
            appendLine("        }")
            appendLine("        Map<Integer, String> existing = LOCALE_CACHE.putIfAbsent(languageTag, created);")
            appendLine("        return existing != null ? existing : created;")
            appendLine("    }")
            appendLine()
            appendLine("    static String quantityTemplate(int resId, String languageTag, String category) {")
            pluralEntries.forEach { entry ->
                append("        if (resId == R.plurals.")
                append(entry.name)
                appendLine(") {")
                if (translatedLocales.any { it.plurals.containsKey(entry.name) }) {
                    appendLine("            if (languageTag != null && !\"en\".equals(languageTag)) {")
                    appendLine("                switch (languageTag) {")
                    translatedLocales.forEach { locale ->
                        val quantities = locale.plurals[entry.name] ?: return@forEach
                        appendLine("                    case \"${escapeJavaString(locale.languageTag)}\":")
                        quantities.forEach { (qtyKey, text) ->
                            if (qtyKey != "other") {
                                appendLine("                        if (\"$qtyKey\".equals(category)) {")
                                appendLine("                            return \"${escapeJavaString(text)}\";")
                                appendLine("                        }")
                            }
                        }
                        val fallbackOther = quantities["other"] ?: quantities.values.first()
                        appendLine("                        return \"${escapeJavaString(fallbackOther)}\";")
                    }
                    appendLine("                    default:")
                    appendLine("                        break;")
                    appendLine("                }")
                    appendLine("            }")
                }
                entry.englishQuantities.forEach { (qtyKey, text) ->
                    if (qtyKey != "other") {
                        appendLine("            if (\"$qtyKey\".equals(category)) {")
                        appendLine("                return \"${escapeJavaString(text)}\";")
                        appendLine("            }")
                    }
                }
                appendLine("            return \"${escapeJavaString(entry.englishQuantities.getValue("other"))}\";")
                appendLine("        }")
            }
            appendLine("        return null;")
            appendLine("    }")

            fun emitLocaleFactory(methodSuffix: String, pairs: List<Pair<String, String>>) {
                val capacity = (pairs.size * 4 / 3) + 1
                appendLine()
                appendLine("    private static Map<Integer, String> createLocale_$methodSuffix() {")
                appendLine("        Map<Integer, String> templates = new HashMap<Integer, String>($capacity);")
                val chunks = pairs.chunked(chunkSize)
                chunks.forEachIndexed { idx, _ ->
                    appendLine("        fillLocale_${methodSuffix}_$idx(templates);")
                }
                appendLine("        return Collections.unmodifiableMap(templates);")
                appendLine("    }")
                chunks.forEachIndexed { idx, chunk ->
                    appendLine()
                    appendLine("    private static void fillLocale_${methodSuffix}_$idx(Map<Integer, String> templates) {")
                    chunk.forEach { (name, text) ->
                        append("        templates.put(R.string.")
                        append(name)
                        append(", \"")
                        append(escapeJavaString(text))
                        appendLine("\");")
                    }
                    appendLine("    }")
                }
            }

            emitLocaleFactory("en", stringEntries.map { it.name to it.english })
            translatedLocales.forEach { locale ->
                val suffix = localeMethodSuffix(locale.languageTag)
                val pairs = stringEntries.mapNotNull { entry ->
                    locale.strings[entry.name]?.let { entry.name to it }
                }
                emitLocaleFactory(suffix, pairs)
            }
            appendLine("}")
        }, StandardCharsets.UTF_8)

        // 3. Emit native Gboard Voice Typing preference strings for RamblerSharedPatches.kt.
        val patchStringsDir = generatedPatchStringsDir.get().asFile
        if (patchStringsDir.exists()) {
            patchStringsDir.deleteRecursively()
        }
        val patchJson = patchStringsDir.resolve("rambler-patch-strings.json")
        patchJson.parentFile.mkdirs()
        val patchFolders = linkedMapOf<String, Map<String, String>>()
        val englishPatchPairs = linkedMapOf<String, String>()
        NATIVE_PATCH_ENTRY_KEYS.forEach { key ->
            stringEntryByName[key]?.let { englishPatchPairs[key] = it.english }
        }
        if (englishPatchPairs.isNotEmpty()) {
            patchFolders["values"] = englishPatchPairs
        }
        translatedLocales.forEach { locale ->
            val localizedPairs = linkedMapOf<String, String>()
            NATIVE_PATCH_ENTRY_KEYS.forEach { key ->
                locale.strings[key]?.let { localizedPairs[key] = it }
            }
            if (localizedPairs.isNotEmpty()) {
                patchFolders[locale.qualifier] = localizedPairs
                if (locale.qualifier == "values-b+zh+Hant") {
                    patchFolders.putIfAbsent("values-zh-rTW", localizedPairs)
                } else if (locale.qualifier == "values-b+zh+Hans") {
                    patchFolders.putIfAbsent("values-zh-rCN", localizedPairs)
                }
            }
        }
        patchJson.writeText(buildString {
            appendLine("{")
            val folderEntries = patchFolders.entries.toList()
            folderEntries.forEachIndexed { fIdx, (folder, pairs) ->
                append("  \"${escapeJsonString(folder)}\": {")
                val pairList = pairs.entries.toList()
                if (pairList.isNotEmpty()) {
                    appendLine()
                    pairList.forEachIndexed { pIdx, (k, v) ->
                        val comma = if (pIdx + 1 < pairList.size) "," else ""
                        appendLine("    \"${escapeJsonString(k)}\": \"${escapeJsonString(v)}\"$comma")
                    }
                    append("  }")
                } else {
                    append("}")
                }
                val fComma = if (fIdx + 1 < folderEntries.size) "," else ""
                appendLine(fComma)
            }
            appendLine("}")
        }, StandardCharsets.UTF_8)
    }
}

tasks.named("preBuild") {
    dependsOn(generateSettingsText)
}

val robolectricAndroidDir = layout.buildDirectory.dir("robolectric-android")
val prepareRobolectricAndroid = tasks.register<Sync>("prepareRobolectricAndroid") {
    from(robolectricAndroid)
    into(robolectricAndroidDir)
}

tasks.withType<org.gradle.api.tasks.testing.Test>().configureEach {
    dependsOn(prepareRobolectricAndroid)
    systemProperty("robolectric.offline", "true")
    systemProperty("robolectric.dependency.dir", robolectricAndroidDir.get().asFile.absolutePath)
    // Keep unit test assertions deterministic in English unless a test selects another locale.
    systemProperty("user.language", "en")
    systemProperty("user.country", "US")
}

tasks.named("syncExtension") {
    dependsOn("lintDebug")
    doLast {
        val extensionDex = layout.buildDirectory.file(
            "morphe/extensions/rambler-enhancements.rve"
        ).get().asFile
        check(extensionDex.isFile) {
            "Morphe extension dex was not generated: $extensionDex"
        }
        val dexText = String(extensionDex.readBytes(), StandardCharsets.ISO_8859_1)
        listOf(
            "Ldev/abotmaker/ramblerenhancements/RamblerDynamicConfig;",
            "Ldev/abotmaker/ramblerenhancements/RamblerFlagRuntime;",
            "Ldev/abotmaker/ramblerenhancements/RamblerMuseStatsBridge;",
            "Ldev/abotmaker/ramblerenhancements/RamblerContactsRuntime;",
            "Ldev/abotmaker/ramblerenhancements/RamblerWaveformRuntime;",
            "Ldev/abotmaker/ramblerenhancements/RamblerEnhancementsActivity;",
            "Ldev/abotmaker/ramblerenhancements/RamblerText;",
            "Ldev/abotmaker/ramblerenhancements/RamblerTextCatalog;",
        ).forEach { descriptor ->
            check(dexText.contains(descriptor)) {
                "Morphe extension dex is missing required type: $descriptor"
            }
        }
        // Java records are turned into subclasses of a helper that isn't packaged here, so the
        // first use crashes on a phone while the unit tests pass.
        listOf("Lcom/android/tools/r8/", "Ljava/lang/Record;").forEach { helper ->
            check(!dexText.contains(helper)) {
                "Morphe extension dex uses a type that isn't packaged: $helper"
            }
        }
    }
}

// The tests open many settings screens and need about 550 MB. Gradle's own limit is 512 MB.
tasks.withType<Test>().configureEach {
    maxHeapSize = "2g"
}
