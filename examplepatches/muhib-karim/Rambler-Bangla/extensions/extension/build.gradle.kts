import java.io.ByteArrayOutputStream
import java.io.DataOutputStream
import java.nio.charset.StandardCharsets
import java.security.MessageDigest
import java.util.Base64
import java.util.zip.CRC32
import java.util.zip.Deflater
import javax.xml.parsers.DocumentBuilderFactory
import groovy.json.JsonSlurper
import org.gradle.api.GradleException
import org.w3c.dom.Element
import org.w3c.dom.Node

val extensionNamespace = "dev.jason.gboardpatches.extension"

// ---------------------------------------------------------------------------------------------
// Settings text. src/main/settings-text/values/gboard_settings_strings.xml is the English
// authority; sibling values-*/gboard_settings_strings.xml files hold per-locale translations
// (standard Android resource XML, partial translations allowed with automatic English fallback).
// Both Android string resources and the in-code catalog are generated from them.
// ---------------------------------------------------------------------------------------------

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
        require(parts.isNotEmpty()) { "Invalid BCP-47 resource directory: $qualifier" }
        val primary = canonicalizePrimaryLanguage(parts[0])
        return (listOf(primary) + parts.drop(1)).joinToString("-")
    }
    val regionMatch = Regex("^([a-zA-Z]{2,3})-r([a-zA-Z0-9]{2,3})$").matchEntire(suffix)
    if (regionMatch != null) {
        val lang = canonicalizePrimaryLanguage(regionMatch.groupValues[1])
        val region = regionMatch.groupValues[2].uppercase()
        return "$lang-$region"
    }
    val langMatch = Regex("^([a-zA-Z]{2,3})$").matchEntire(suffix)
    if (langMatch != null) {
        return canonicalizePrimaryLanguage(langMatch.groupValues[1])
    }
    throw IllegalArgumentException("Unsupported settings-text locale qualifier: $qualifier")
}

private val formatPlaceholderRegex =
    Regex("""%(?:(\d+)\$)?([-+0#]*)(\d+)?(?:\.(\d+))?([sdfoxXeEgGcCbBhH%])""")

private fun extractFormatPlaceholders(value: String): Set<Pair<Int, String>> {
    val result = linkedSetOf<Pair<Int, String>>()
    var implicitIndex = 1
    for (match in formatPlaceholderRegex.findAll(value)) {
        val conversion = match.groupValues[5]
        if (conversion == "%") {
            continue
        }
        val explicit = match.groupValues[1]
        val index = if (explicit.isNotEmpty()) explicit.toInt() else implicitIndex++
        result.add(index to conversion.lowercase())
    }
    return result
}

private fun escapeXmlText(value: String): String = value
    .replace("&", "&amp;")
    .replace("<", "&lt;")
    .replace(">", "&gt;")

private fun decodeAndroidEscapes(value: String): String = value
    .replace("\\n", "\n")
    .replace("\\'", "'")
    .replace("\\\"", "\"")
    .replace("\\?", "?")

private fun escapeJavaString(value: String): String = decodeAndroidEscapes(value)
    .replace("\\", "\\\\")
    .replace("\"", "\\\"")
    .replace("\r", "\\r")
    .replace("\n", "\\n")

private val pluralQuantityBits = mapOf(
    "zero" to 0,
    "one" to 1,
    "two" to 2,
    "few" to 3,
    "many" to 4,
    "other" to 5,
)

private fun gzipLevel9Deterministic(input: ByteArray): ByteArray {
    val out = ByteArrayOutputStream(maxOf(64, input.size / 2))
    // RFC 1952 GZIP header with mtime = 0, xfl = 2 (best compression), os = 255 (unknown).
    out.write(0x1f)
    out.write(0x8b)
    out.write(0x08)
    out.write(0x00)
    out.write(0x00)
    out.write(0x00)
    out.write(0x00)
    out.write(0x00)
    out.write(0x02)
    out.write(0xff)

    val deflater = Deflater(Deflater.BEST_COMPRESSION, true)
    try {
        deflater.setInput(input)
        deflater.finish()
        val buffer = ByteArray(16384)
        while (!deflater.finished()) {
            val count = deflater.deflate(buffer)
            if (count > 0) {
                out.write(buffer, 0, count)
            } else if (deflater.needsInput()) {
                break
            }
        }
    } finally {
        deflater.end()
    }

    val crc = CRC32().apply { update(input) }.value
    out.write((crc and 0xff).toInt())
    out.write(((crc ushr 8) and 0xff).toInt())
    out.write(((crc ushr 16) and 0xff).toInt())
    out.write(((crc ushr 24) and 0xff).toInt())
    val size = input.size
    out.write(size and 0xff)
    out.write((size ushr 8) and 0xff)
    out.write((size ushr 16) and 0xff)
    out.write((size ushr 24) and 0xff)
    return out.toByteArray()
}

extension {
    name = "extensions/gboard-patches.rve"
}

val quickJsPayloadSourceDir = layout.projectDirectory.dir("native-payload/arm64-v8a")
val generatedQuickJsPayloadDir = layout.buildDirectory.dir(
    "generated/source/quickJsPayload/java"
)
val generatedQuickJsAssetsDir = layout.buildDirectory.dir("generated/quickJsAssets")
val generatedSpacebarImageDir = layout.buildDirectory.dir("generated/source/spacebarImage/java")
val settingsTextDir = layout.projectDirectory.dir("src/main/settings-text")
val generatedSettingsTextResDir = layout.buildDirectory.dir(
    "generated/settingsText/res"
)
val generatedSettingsTextJavaDir = layout.buildDirectory.dir(
    "generated/source/settingsText/java"
)
val generatedSettingsTextAssetsDir = layout.buildDirectory.dir("generated/settingsTextAssets")
val generatedCustomThemeBindingsJavaDir = layout.buildDirectory.dir(
    "generated/source/customThemeBindings/java"
)
val customThemeBindingsOverride = providers.gradleProperty("gboardReviewedBindingsFile")
val customThemeBindingsAuthority = objects.fileProperty().apply {
    set(rootProject.layout.projectDirectory.file(
        "patches/src/main/resources/gboard/gboard-version-bindings.json"
    ))
    if (customThemeBindingsOverride.isPresent) {
        set(layout.file(customThemeBindingsOverride.map { path -> file(path) }))
    }
}

android {
    namespace = "dev.jason.gboardpatches.extension"

    buildFeatures {
        buildConfig = true
    }

    defaultConfig {
        minSdk = 26
        buildConfigField("String", "PATCH_AUTHOR", "\"muhib-karim\"")
        buildConfigField("String", "PATCH_AUTHOR_URL", "\"https://github.com/muhib-karim\"")
        buildConfigField(
            "String",
            "PATCH_REPOSITORY_URL",
            "\"https://github.com/muhib-karim/Rambler-Bangla\""
        )
        buildConfigField("String", "PATCH_VERSION", "\"${project.version}\"")
    }

    sourceSets.named("main") {
        java.directories.add(generatedQuickJsPayloadDir.get().asFile.absolutePath)
        java.directories.add(generatedSpacebarImageDir.get().asFile.absolutePath)
        java.directories.add(generatedSettingsTextJavaDir.get().asFile.absolutePath)
        java.directories.add(generatedCustomThemeBindingsJavaDir.get().asFile.absolutePath)
        res.directories.add(generatedSettingsTextResDir.get().asFile.absolutePath)
        assets.directories.add(generatedQuickJsAssetsDir.get().asFile.absolutePath)
        assets.directories.add(generatedSettingsTextAssetsDir.get().asFile.absolutePath)
    }

    sourceSets.named("test") {
        resources.directories.add(generatedQuickJsAssetsDir.get().asFile.absolutePath)
        resources.directories.add(generatedSettingsTextAssetsDir.get().asFile.absolutePath)
    }

    lint {
        abortOnError = true
        checkReleaseBuilds = false
        checkOnly += "NewApi"
    }
}

dependencies {
    compileOnly("androidx.annotation:annotation:1.9.1")
    implementation(libs.hidden.api.bypass)
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.robolectric:robolectric:4.14.1")
}

configurations.configureEach {
    if (!name.contains("Test", ignoreCase = true) && !name.contains("Lint", ignoreCase = true)) {
        exclude(group = "org.jetbrains.kotlin")
        exclude(group = "org.jetbrains", module = "annotations")
    }
}

val generateSpacebarImage = tasks.register("generateSpacebarImage") {
    val imageFile = layout.projectDirectory.file("image-payload/google-g-color.png")
    val outputFile = generatedSpacebarImageDir.map {
        it.file("dev/jason/gboardpatches/extension/spacebarlogo/GboardSpacebarLogoImageData.java")
    }
    inputs.file(imageFile)
    outputs.file(outputFile)
    doLast {
        val bytes = imageFile.asFile.readBytes()
        val digest = MessageDigest.getInstance("SHA-256").digest(bytes)
            .joinToString("") { "%02x".format(it) }
        check(digest == "cfd1b005ed53dc782bf7de9696a057529343ba62eb17cc7ad9fc1266732f03da") {
            "Unexpected Google color image content"
        }
        val output = outputFile.get().asFile
        output.parentFile.mkdirs()
        output.writeText("""
            package dev.jason.gboardpatches.extension.spacebarlogo;
            public final class GboardSpacebarLogoImageData {
                private GboardSpacebarLogoImageData() { }
                public static String base64() { return "${Base64.getEncoder().encodeToString(bytes)}"; }
            }
        """.trimIndent())
    }
}

val generateQuickJsNativePayload = tasks.register("generateQuickJsNativePayload") {
    val payloadFile = quickJsPayloadSourceDir.file("libgboardpatches_quickjs.so")
    val outputFile = generatedQuickJsPayloadDir.map { directory ->
        directory.file(
            "dev/jason/gboardpatches/extension/toprowswipe/quickjs/QuickJsNgNativePayload.java"
        )
    }
    val assetRelativePath = "gboardpatches/libgboardpatches_quickjs.so.gz"
    val assetOutputFile = generatedQuickJsAssetsDir.map { directory ->
        directory.file(assetRelativePath)
    }

    inputs.file(payloadFile)
    outputs.file(outputFile)
    outputs.file(assetOutputFile)

    doLast {
        val sourceFile = payloadFile.asFile
        if (!sourceFile.exists()) {
            throw GradleException("QuickJS payload not found: $sourceFile")
        }

        val bytes = sourceFile.readBytes()
        val sha256 = MessageDigest.getInstance("SHA-256")
            .digest(bytes)
            .joinToString("") { value -> "%02x".format(value) }

        val assetOut = assetOutputFile.get().asFile
        assetOut.parentFile.mkdirs()
        assetOut.writeBytes(gzipLevel9Deterministic(bytes))

        val output = outputFile.get().asFile
        output.parentFile.mkdirs()
        output.writeText(
            """
            package dev.jason.gboardpatches.extension.toprowswipe.quickjs;

            public final class QuickJsNgNativePayload {
                private QuickJsNgNativePayload() {
                }

                public static String abi() {
                    return "arm64-v8a";
                }

                public static String libraryName() {
                    return "libgboardpatches_quickjs.so";
                }

                public static String sha256() {
                    return "$sha256";
                }

                public static String assetPath() {
                    return "$assetRelativePath";
                }
            }
            """.trimIndent()
        )
    }
}

val generateSettingsText = tasks.register("generateSettingsText") {
    inputs.dir(settingsTextDir)
    inputs.property("namespace", extensionNamespace)
    outputs.dir(generatedSettingsTextResDir)
    outputs.dir(generatedSettingsTextJavaDir)
    outputs.dir(generatedSettingsTextAssetsDir)

    doLast {
        val baseDir = settingsTextDir.asFile
        val baseFile = baseDir.resolve("values/gboard_settings_strings.xml")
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
                    require(
                        quantity.isNotBlank() &&
                            pluralQuantityBits.containsKey(quantity) &&
                            !quantities.containsKey(quantity)
                    ) {
                        "$name must define valid unique plural quantities: $quantity"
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
            val file = dir.resolve("gboard_settings_strings.xml")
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
                        val expectedPlaceholders = extractFormatPlaceholders(baseEntry.english)
                        val actualPlaceholders = extractFormatPlaceholders(value)
                        require(expectedPlaceholders == actualPlaceholders) {
                            "${dir.name}/${file.name} '$name' format placeholders mismatch: " +
                                "expected $expectedPlaceholders, got $actualPlaceholders"
                        }
                    }
                    strings[name] = value
                } else {
                    val basePlural = pluralEntryByName[name] ?: continue
                    val expectedPlaceholders = extractFormatPlaceholders(
                        basePlural.englishQuantities.getValue("other")
                    )
                    val quantities = linkedMapOf<String, String>()
                    for (item in entry.childElements("item")) {
                        val quantity = item.getAttribute("quantity")
                        require(
                            quantity.isNotBlank() &&
                                pluralQuantityBits.containsKey(quantity) &&
                                !quantities.containsKey(quantity)
                        ) {
                            "${dir.name}/${file.name} '$name' has invalid/duplicate plural quantity: $quantity"
                        }
                        val value = item.textContent
                        val actualPlaceholders = extractFormatPlaceholders(value)
                        require(expectedPlaceholders == actualPlaceholders) {
                            "${dir.name}/${file.name} '$name[$quantity]' format placeholders mismatch: " +
                                "expected $expectedPlaceholders, got $actualPlaceholders"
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

        val resRoot = generatedSettingsTextResDir.get().asFile
        if (resRoot.exists()) {
            resRoot.deleteRecursively()
        }
        // Write English base resource file.
        val englishOut = resRoot.resolve("values/gboard_settings_strings.xml")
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

        // Write per-locale translated resource files (partial translations rely on Android fallback).
        translatedLocales.forEach { locale ->
            val out = resRoot.resolve("${locale.qualifier}/gboard_settings_strings.xml")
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

        // Write compact deterministic GZIP binary locale files into assets.
        val assetsRoot = generatedSettingsTextAssetsDir.get().asFile
        if (assetsRoot.exists()) {
            assetsRoot.deleteRecursively()
        }
        val localeAssetsDir = assetsRoot.resolve("gboard-settings-text")
        localeAssetsDir.mkdirs()

        val orderedQuantityNames = listOf("zero", "one", "two", "few", "many", "other")
        fun writeLocaleBinaryAsset(
            languageTag: String,
            stringsByIndex: List<Pair<Int, String>>,
            pluralsByIndex: List<Pair<Int, Map<String, String>>>,
        ) {
            val rawOut = ByteArrayOutputStream(16 * 1024)
            DataOutputStream(rawOut).use { dos ->
                dos.writeInt(0x47535431)
                dos.writeInt(stringsByIndex.size)
                for ((index, value) in stringsByIndex) {
                    dos.writeInt(index)
                    dos.writeUTF(decodeAndroidEscapes(value))
                }
                dos.writeInt(pluralsByIndex.size)
                for ((index, quantities) in pluralsByIndex) {
                    var qtyMask = 0
                    for (key in quantities.keys) {
                        qtyMask = qtyMask or (1 shl pluralQuantityBits.getValue(key))
                    }
                    dos.writeInt(index)
                    dos.writeInt(qtyMask)
                    for (qtyName in orderedQuantityNames) {
                        val text = quantities[qtyName] ?: continue
                        dos.writeUTF(decodeAndroidEscapes(text))
                    }
                }
            }
            localeAssetsDir.resolve("$languageTag.bin.gz")
                .writeBytes(gzipLevel9Deterministic(rawOut.toByteArray()))
        }

        writeLocaleBinaryAsset(
            languageTag = "en",
            stringsByIndex = stringEntries.mapIndexed { index, entry -> index to entry.english },
            pluralsByIndex = pluralEntries.mapIndexed { index, entry -> index to entry.englishQuantities },
        )
        translatedLocales.forEach { locale ->
            val localizedStrings = buildList {
                stringEntries.forEachIndexed { index, entry ->
                    val text = locale.strings[entry.name] ?: return@forEachIndexed
                    add(index to text)
                }
            }
            val localizedPlurals = buildList {
                pluralEntries.forEachIndexed { index, entry ->
                    val quantities = locale.plurals[entry.name] ?: return@forEachIndexed
                    add(index to quantities)
                }
            }
            writeLocaleBinaryAsset(
                languageTag = locale.languageTag,
                stringsByIndex = localizedStrings,
                pluralsByIndex = localizedPlurals,
            )
        }

        val allLanguageTags = listOf("en") + translatedLocales.map { it.languageTag }
        var tableSize = 1
        while (tableSize < stringEntries.size * 2) {
            tableSize = tableSize shl 1
        }
        val tableMask = tableSize - 1
        val chunkSize = 500
        val chunkCount = (stringEntries.size + chunkSize - 1) / chunkSize

        val javaOutput = generatedSettingsTextJavaDir.get().asFile.resolve(
            "${extensionNamespace.replace('.', '/')}/settings/GboardSettingsTextCatalog.java"
        )
        javaOutput.parentFile.mkdirs()
        javaOutput.writeText(buildString {
            appendLine("package $extensionNamespace.settings;")
            appendLine()
            appendLine("import android.content.Context;")
            appendLine("import android.os.Build;")
            appendLine()
            appendLine("import java.io.BufferedInputStream;")
            appendLine("import java.io.DataInputStream;")
            appendLine("import java.io.IOException;")
            appendLine("import java.io.InputStream;")
            appendLine("import java.lang.reflect.Method;")
            appendLine("import java.util.Arrays;")
            appendLine("import java.util.concurrent.ConcurrentHashMap;")
            appendLine("import java.util.zip.GZIPInputStream;")
            appendLine()
            appendLine("import $extensionNamespace.R;")
            appendLine()
            appendLine("final class GboardSettingsTextCatalog {")
            appendLine("    private static final int MAGIC = 0x47535431;")
            appendLine("    private static final int PLURAL_CATEGORY_COUNT = 6;")
            appendLine("    private static final int QTY_ONE = 1;")
            appendLine("    private static final int QTY_FEW = 3;")
            appendLine("    private static final int QTY_MANY = 4;")
            appendLine("    private static final int QTY_OTHER = 5;")
            appendLine("    private static final int STRING_COUNT = ${stringEntries.size};")
            appendLine("    private static final int PLURAL_COUNT = ${pluralEntries.size};")
            appendLine("    private static final int INDEX_TABLE_SIZE = $tableSize;")
            appendLine("    private static final int INDEX_TABLE_MASK = $tableMask;")
            appendLine("    private static final String ASSET_DIR = \"gboard-settings-text/\";")
            appendLine("    private static final String ASSET_EXT = \".bin.gz\";")
            append("    private static final String[] SUPPORTED_LANGUAGE_TAGS = {")
            append(allLanguageTags.joinToString(", ") { "\"${escapeJavaString(it)}\"" })
            appendLine("};")
            appendLine("    private static final int[] STRING_RES_IDS = createStringResIds();")
            append("    private static final int[] PLURAL_RES_IDS = {")
            append(pluralEntries.joinToString(", ") { "R.plurals.${it.name}" })
            appendLine("};")
            appendLine("    private static final ConcurrentHashMap<String, LocaleData> LOCALE_CACHE =")
            appendLine("            new ConcurrentHashMap<String, LocaleData>();")
            appendLine("    private static final Object NO_METHOD = new Object();")
            appendLine("    private static volatile int[] stringIndexKeys;")
            appendLine("    private static volatile int[] stringIndexValues;")
            appendLine("    private static volatile Object activityThreadMethod;")
            appendLine("    private static volatile Object appGlobalsMethod;")
            appendLine("    private static volatile Context cachedApplicationContext;")
            appendLine()
            appendLine("    private static final class LocaleData {")
            appendLine("        final String[] strings;")
            appendLine("        final String[][] plurals;")
            appendLine()
            appendLine("        LocaleData(String[] strings, String[][] plurals) {")
            appendLine("            this.strings = strings;")
            appendLine("            this.plurals = plurals;")
            appendLine("        }")
            appendLine("    }")
            appendLine()
            appendLine("    private GboardSettingsTextCatalog() {")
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
            appendLine("        int index = indexOfString(resId);")
            appendLine("        if (index < 0) {")
            appendLine("            return null;")
            appendLine("        }")
            appendLine("        if (languageTag != null && !\"en\".equals(languageTag)) {")
            appendLine("            LocaleData localized = localeFor(languageTag);")
            appendLine("            if (localized != null) {")
            appendLine("                String value = localized.strings[index];")
            appendLine("                if (value != null) {")
            appendLine("                    return value;")
            appendLine("                }")
            appendLine("            }")
            appendLine("        }")
            appendLine("        LocaleData english = localeFor(\"en\");")
            appendLine("        return english != null ? english.strings[index] : null;")
            appendLine("    }")
            appendLine()
            appendLine("    static String quantityTemplate(int resId, String languageTag, int quantity) {")
            appendLine("        int index = indexOfPlural(resId);")
            appendLine("        if (index < 0) {")
            appendLine("            return null;")
            appendLine("        }")
            appendLine("        if (languageTag != null && !\"en\".equals(languageTag)) {")
            appendLine("            LocaleData localized = localeFor(languageTag);")
            appendLine("            if (localized != null) {")
            appendLine("                String[] forms = localized.plurals[index];")
            appendLine("                if (forms != null) {")
            appendLine("                    int category = pluralCategoryIndex(languageTag, quantity);")
            appendLine("                    if (category != QTY_OTHER && forms[category] != null) {")
            appendLine("                        return forms[category];")
            appendLine("                    }")
            appendLine("                    if (forms[QTY_OTHER] != null) {")
            appendLine("                        return forms[QTY_OTHER];")
            appendLine("                    }")
            appendLine("                    for (String form : forms) {")
            appendLine("                        if (form != null) {")
            appendLine("                            return form;")
            appendLine("                        }")
            appendLine("                    }")
            appendLine("                }")
            appendLine("            }")
            appendLine("        }")
            appendLine("        LocaleData english = localeFor(\"en\");")
            appendLine("        if (english == null) {")
            appendLine("            return null;")
            appendLine("        }")
            appendLine("        String[] forms = english.plurals[index];")
            appendLine("        if (forms == null) {")
            appendLine("            return null;")
            appendLine("        }")
            appendLine("        String enOther = forms[QTY_OTHER];")
            appendLine("        String enOne = forms[QTY_ONE] != null ? forms[QTY_ONE] : enOther;")
            appendLine("        return quantity == 1 ? enOne : enOther;")
            appendLine("    }")
            appendLine()
            appendLine("    private static LocaleData localeFor(String languageTag) {")
            appendLine("        if (!isSupportedLanguageTag(languageTag)) {")
            appendLine("            return null;")
            appendLine("        }")
            appendLine("        LocaleData cached = LOCALE_CACHE.get(languageTag);")
            appendLine("        if (cached != null) {")
            appendLine("            return cached;")
            appendLine("        }")
            appendLine("        LocaleData loaded = loadLocale(languageTag);")
            appendLine("        if (loaded == null) {")
            appendLine("            return null;")
            appendLine("        }")
            appendLine("        LocaleData existing = LOCALE_CACHE.putIfAbsent(languageTag, loaded);")
            appendLine("        return existing != null ? existing : loaded;")
            appendLine("    }")
            appendLine()
            appendLine("    private static LocaleData loadLocale(String languageTag) {")
            appendLine("        String relativePath = ASSET_DIR + languageTag + ASSET_EXT;")
            appendLine("        try (InputStream stream = openLocaleStream(relativePath)) {")
            appendLine("            if (stream == null) {")
            appendLine("                return null;")
            appendLine("            }")
            appendLine("            return readLocaleBinary(stream);")
            appendLine("        } catch (Throwable ignored) {")
            appendLine("            return null;")
            appendLine("        }")
            appendLine("    }")
            appendLine()
            appendLine("    private static InputStream openLocaleStream(String relativePath) {")
            appendLine("        InputStream resource = GboardSettingsTextCatalog.class")
            appendLine("                .getResourceAsStream(\"/\" + relativePath);")
            appendLine("        if (resource != null) {")
            appendLine("            return resource;")
            appendLine("        }")
            appendLine("        Context context = applicationContext();")
            appendLine("        if (context == null) {")
            appendLine("            return null;")
            appendLine("        }")
            appendLine("        try {")
            appendLine("            return context.getAssets().open(relativePath);")
            appendLine("        } catch (Throwable ignored) {")
            appendLine("            return null;")
            appendLine("        }")
            appendLine("    }")
            appendLine()
            appendLine("    private static LocaleData readLocaleBinary(InputStream raw) throws IOException {")
            appendLine("        try (DataInputStream in = new DataInputStream(")
            appendLine("                new BufferedInputStream(new GZIPInputStream(raw, 8192)))) {")
            appendLine("            int magic = in.readInt();")
            appendLine("            if (magic != MAGIC) {")
            appendLine("                throw new IOException(\"Invalid settings text magic\");")
            appendLine("            }")
            appendLine("            int stringCount = in.readInt();")
            appendLine("            if (stringCount < 0 || stringCount > STRING_COUNT) {")
            appendLine("                throw new IOException(\"Invalid settings text string count\");")
            appendLine("            }")
            appendLine("            String[] strings = new String[STRING_COUNT];")
            appendLine("            for (int i = 0; i < stringCount; i++) {")
            appendLine("                int index = in.readInt();")
            appendLine("                String value = in.readUTF();")
            appendLine("                if (index >= 0 && index < STRING_COUNT) {")
            appendLine("                    strings[index] = value;")
            appendLine("                }")
            appendLine("            }")
            appendLine("            int pluralCount = in.readInt();")
            appendLine("            if (pluralCount < 0 || pluralCount > PLURAL_COUNT) {")
            appendLine("                throw new IOException(\"Invalid settings text plural count\");")
            appendLine("            }")
            appendLine("            String[][] plurals = new String[PLURAL_COUNT][];")
            appendLine("            for (int i = 0; i < pluralCount; i++) {")
            appendLine("                int index = in.readInt();")
            appendLine("                int qtyMask = in.readInt();")
            appendLine("                String[] forms = new String[PLURAL_CATEGORY_COUNT];")
            appendLine("                for (int cat = 0; cat < PLURAL_CATEGORY_COUNT; cat++) {")
            appendLine("                    if ((qtyMask & (1 << cat)) != 0) {")
            appendLine("                        forms[cat] = in.readUTF();")
            appendLine("                    }")
            appendLine("                }")
            appendLine("                if (index >= 0 && index < PLURAL_COUNT) {")
            appendLine("                    plurals[index] = forms;")
            appendLine("                }")
            appendLine("            }")
            appendLine("            return new LocaleData(strings, plurals);")
            appendLine("        }")
            appendLine("    }")
            appendLine()
            appendLine("    private static Context applicationContext() {")
            appendLine("        Context cached = cachedApplicationContext;")
            appendLine("        if (cached != null) {")
            appendLine("            return cached;")
            appendLine("        }")
            appendLine("        Context resolved = invokeApplicationGetter(activityThreadCurrentApplicationMethod());")
            appendLine("        if (resolved == null) {")
            appendLine("            resolved = invokeApplicationGetter(appGlobalsInitialApplicationMethod());")
            appendLine("        }")
            appendLine("        if (resolved == null) {")
            appendLine("            return null;")
            appendLine("        }")
            appendLine("        Context app = resolved.getApplicationContext();")
            appendLine("        Context normalized = app != null ? app : resolved;")
            appendLine("        if (Build.FINGERPRINT != null && !\"robolectric\".equals(Build.FINGERPRINT)) {")
            appendLine("            cachedApplicationContext = normalized;")
            appendLine("        }")
            appendLine("        return normalized;")
            appendLine("    }")
            appendLine()
            appendLine("    private static Method activityThreadCurrentApplicationMethod() {")
            appendLine("        Object ref = activityThreadMethod;")
            appendLine("        if (ref == null) {")
            appendLine("            ref = resolveStaticMethod(\"android.app.ActivityThread\", \"currentApplication\");")
            appendLine("            activityThreadMethod = ref;")
            appendLine("        }")
            appendLine("        return ref instanceof Method m ? m : null;")
            appendLine("    }")
            appendLine()
            appendLine("    private static Method appGlobalsInitialApplicationMethod() {")
            appendLine("        Object ref = appGlobalsMethod;")
            appendLine("        if (ref == null) {")
            appendLine("            ref = resolveStaticMethod(\"android.app.AppGlobals\", \"getInitialApplication\");")
            appendLine("            appGlobalsMethod = ref;")
            appendLine("        }")
            appendLine("        return ref instanceof Method m ? m : null;")
            appendLine("    }")
            appendLine()
            appendLine("    private static Object resolveStaticMethod(String className, String methodName) {")
            appendLine("        try {")
            appendLine("            return Class.forName(className).getDeclaredMethod(methodName);")
            appendLine("        } catch (Throwable ignored) {")
            appendLine("            return NO_METHOD;")
            appendLine("        }")
            appendLine("    }")
            appendLine()
            appendLine("    private static Context invokeApplicationGetter(Method method) {")
            appendLine("        if (method == null) {")
            appendLine("            return null;")
            appendLine("        }")
            appendLine("        try {")
            appendLine("            Object value = method.invoke(null);")
            appendLine("            return value instanceof Context c ? c : null;")
            appendLine("        } catch (Throwable ignored) {")
            appendLine("            return null;")
            appendLine("        }")
            appendLine("    }")
            appendLine()
            appendLine("    private static int indexOfString(int resId) {")
            appendLine("        int[] values = stringIndexValues;")
            appendLine("        if (values == null) {")
            appendLine("            ensureStringIndexTable();")
            appendLine("            values = stringIndexValues;")
            appendLine("        }")
            appendLine("        int[] keys = stringIndexKeys;")
            appendLine("        int slot = mix32(resId) & INDEX_TABLE_MASK;")
            appendLine("        while (true) {")
            appendLine("            int index = values[slot];")
            appendLine("            if (index < 0) {")
            appendLine("                return -1;")
            appendLine("            }")
            appendLine("            if (keys[slot] == resId) {")
            appendLine("                return index;")
            appendLine("            }")
            appendLine("            slot = (slot + 1) & INDEX_TABLE_MASK;")
            appendLine("        }")
            appendLine("    }")
            appendLine()
            appendLine("    private static synchronized void ensureStringIndexTable() {")
            appendLine("        if (stringIndexValues != null) {")
            appendLine("            return;")
            appendLine("        }")
            appendLine("        int[] keys = new int[INDEX_TABLE_SIZE];")
            appendLine("        int[] values = new int[INDEX_TABLE_SIZE];")
            appendLine("        Arrays.fill(values, -1);")
            appendLine("        for (int index = 0; index < STRING_RES_IDS.length; index++) {")
            appendLine("            int resId = STRING_RES_IDS[index];")
            appendLine("            int slot = mix32(resId) & INDEX_TABLE_MASK;")
            appendLine("            while (values[slot] >= 0) {")
            appendLine("                slot = (slot + 1) & INDEX_TABLE_MASK;")
            appendLine("            }")
            appendLine("            keys[slot] = resId;")
            appendLine("            values[slot] = index;")
            appendLine("        }")
            appendLine("        stringIndexKeys = keys;")
            appendLine("        stringIndexValues = values;")
            appendLine("    }")
            appendLine()
            appendLine("    private static int mix32(int value) {")
            appendLine("        int h = value * 0x9E3779B9;")
            appendLine("        return h ^ (h >>> 16);")
            appendLine("    }")
            appendLine()
            appendLine("    private static int indexOfPlural(int resId) {")
            appendLine("        for (int index = 0; index < PLURAL_RES_IDS.length; index++) {")
            appendLine("            if (PLURAL_RES_IDS[index] == resId) {")
            appendLine("                return index;")
            appendLine("            }")
            appendLine("        }")
            appendLine("        return -1;")
            appendLine("    }")
            appendLine()
            appendLine("    private static int pluralCategoryIndex(String languageTag, int quantity) {")
            appendLine("        int abs = quantity == Integer.MIN_VALUE ? 0 : Math.abs(quantity);")
            appendLine("        if (languageTag == null) {")
            appendLine("            return abs == 1 ? QTY_ONE : QTY_OTHER;")
            appendLine("        }")
            appendLine("        String primary = languageTag;")
            appendLine("        int dash = primary.indexOf('-');")
            appendLine("        if (dash >= 0) {")
            appendLine("            primary = primary.substring(0, dash);")
            appendLine("        }")
            appendLine("        if (\"zh\".equals(primary) || \"ja\".equals(primary) || \"ko\".equals(primary)")
            appendLine("                || \"vi\".equals(primary) || \"id\".equals(primary) || \"th\".equals(primary)) {")
            appendLine("            return QTY_OTHER;")
            appendLine("        }")
            appendLine("        if (\"fr\".equals(primary) || \"pt\".equals(primary)) {")
            appendLine("            return (abs == 0 || abs == 1) ? QTY_ONE : QTY_OTHER;")
            appendLine("        }")
            appendLine("        if (\"ru\".equals(primary) || \"uk\".equals(primary)) {")
            appendLine("            int mod10 = abs % 10;")
            appendLine("            int mod100 = abs % 100;")
            appendLine("            if (mod10 == 1 && mod100 != 11) {")
            appendLine("                return QTY_ONE;")
            appendLine("            }")
            appendLine("            if (mod10 >= 2 && mod10 <= 4 && (mod100 < 12 || mod100 > 14)) {")
            appendLine("                return QTY_FEW;")
            appendLine("            }")
            appendLine("            return QTY_MANY;")
            appendLine("        }")
            appendLine("        if (\"pl\".equals(primary)) {")
            appendLine("            if (abs == 1) {")
            appendLine("                return QTY_ONE;")
            appendLine("            }")
            appendLine("            int mod10 = abs % 10;")
            appendLine("            int mod100 = abs % 100;")
            appendLine("            if (mod10 >= 2 && mod10 <= 4 && (mod100 < 12 || mod100 > 14)) {")
            appendLine("                return QTY_FEW;")
            appendLine("            }")
            appendLine("            return QTY_MANY;")
            appendLine("        }")
            appendLine("        return abs == 1 ? QTY_ONE : QTY_OTHER;")
            appendLine("    }")
            appendLine()
            appendLine("    private static int[] createStringResIds() {")
            appendLine("        int[] ids = new int[STRING_COUNT];")
            for (chunkIndex in 0 until chunkCount) {
                appendLine("        initStringResIds$chunkIndex(ids);")
            }
            appendLine("        return ids;")
            appendLine("    }")
            for (chunkIndex in 0 until chunkCount) {
                val start = chunkIndex * chunkSize
                val end = minOf(start + chunkSize, stringEntries.size)
                appendLine()
                appendLine("    private static void initStringResIds$chunkIndex(int[] ids) {")
                for (idx in start until end) {
                    appendLine("        ids[$idx] = R.string.${stringEntries[idx].name};")
                }
                appendLine("    }")
            }
            appendLine("}")
        }, StandardCharsets.UTF_8)
    }
}

// Settings assertions use English unless a test explicitly selects another locale.
// -PupdateSettingsSearchIndex=true lets the snapshot test rewrite the packaged search index.
// Robolectric's runtime SDK jars are downloaded by MavenArtifactFetcher outside
// Gradle's repositories. Use Google's Maven Central mirror to avoid repo1 429s.
tasks.withType<org.gradle.api.tasks.testing.Test>().configureEach {
    maxHeapSize = "2g"
    // Independent test classes run in parallel JVMs; each JVM is recycled to bound the native
    // graphics workers that Robolectric accumulates.
    maxParallelForks = (Runtime.getRuntime().availableProcessors() / 4).coerceIn(1, 4)
    forkEvery = 150
    jvmArgs("--add-opens=java.base/java.net=ALL-UNNAMED")
    systemProperty("user.language", "en")
    systemProperty("user.country", "US")
    systemProperty(
        "gboard.updateSettingsSearchIndex",
        providers.gradleProperty("updateSettingsSearchIndex").getOrElse("false")
    )
    systemProperty(
        "robolectric.dependency.repo.url",
        providers.gradleProperty("robolectricDependencyRepoUrl")
            .orElse("https://maven-central.storage-download.googleapis.com/maven2")
            .get(),
    )
}

val generateCustomThemeVersionBindings = tasks.register("generateCustomThemeVersionBindings") {
    val outputFile = generatedCustomThemeBindingsJavaDir.map { directory ->
        directory.file(
            "dev/jason/gboardpatches/extension/customtheme/" +
                "GboardCustomThemeVersionBindings.java"
        )
    }
    inputs.file(customThemeBindingsAuthority)
    outputs.file(outputFile)

    doLast {
        val authority = customThemeBindingsAuthority.get().asFile
        @Suppress("UNCHECKED_CAST")
        val profile = JsonSlurper().parse(authority) as Map<String, Any>
        @Suppress("UNCHECKED_CAST")
        val bindings = profile.getValue("bindings") as Map<String, Map<String, Any>>

        fun binding(name: String, kind: String): Map<String, Any> =
            bindings[name]?.also { value ->
                require(value["kind"] == kind) { "$name must be a $kind binding" }
            } ?: throw GradleException("Missing Custom Theme binding: $name")

        fun binaryClass(binding: Map<String, Any>): String {
            val descriptor = binding.getValue("class_type") as String
            require(descriptor.startsWith("L") && descriptor.endsWith(";")) {
                "Invalid Custom Theme class descriptor: $descriptor"
            }
            return descriptor.substring(1, descriptor.length - 1).replace('/', '.')
        }

        fun javaString(value: String): String = value
            .replace("\\", "\\\\")
            .replace("\"", "\\\"")

        val plus = binding("custom_theme_plus_handler", "method")
        @Suppress("UNCHECKED_CAST")
        val plusParameters = plus.getValue("parameter_types") as List<String>
        fun binaryDescriptor(descriptor: String): String {
            require(descriptor.startsWith("L") && descriptor.endsWith(";")) {
                "Invalid Custom Theme type descriptor: $descriptor"
            }
            return descriptor.substring(1, descriptor.length - 1).replace('/', '.')
        }
        val result = binding("custom_theme_result_handler", "method")
        val fragmentPeer = binding("custom_theme_fragment_peer_field", "field")
        val peerContext = binding("custom_theme_peer_context_field", "field")
        val peerLauncher = binding("custom_theme_peer_launcher_field", "field")
        val peerResult = binding("custom_theme_peer_result_handler", "method")
        val launcherLaunch = binding("custom_theme_launcher_launch", "method")
        val validator = binding("custom_theme_validator", "method")
        fun parameters(binding: Map<String, Any>): List<String> {
            @Suppress("UNCHECKED_CAST")
            return binding.getValue("parameter_types") as List<String>
        }
        require(plusParameters.size == 3 && plusParameters[2] == "I" &&
            plus["return_type"] == "V") {
            "Custom Theme plus binding has an unexpected method shape"
        }
        val peerDescriptor = plusParameters[0]
        require(fragmentPeer["class_type"] == result["class_type"] &&
            fragmentPeer["field_type"] == peerDescriptor) {
            "Custom Theme fragment peer binding is inconsistent with the patched handlers"
        }
        require(listOf(peerContext, peerLauncher, peerResult).all {
            it["class_type"] == peerDescriptor
        }) {
            "Custom Theme peer bindings must share the plus-handler peer type"
        }
        require(peerContext["field_type"] == "Landroid/content/Context;" &&
            peerLauncher["field_type"] == launcherLaunch["class_type"] &&
            parameters(peerResult) == listOf("Landroid/content/Intent;") &&
            peerResult["return_type"] == "V") {
            "Custom Theme peer runtime binding shape is inconsistent"
        }
        require(parameters(result) == listOf("I", "I", "Landroid/content/Intent;") &&
            result["return_type"] == "V" &&
            parameters(launcherLaunch) == listOf(
                "Landroid/content/Intent;", "I", "Landroid/os/Bundle;"
            ) && launcherLaunch["return_type"] == "V") {
            "Custom Theme result or launcher binding has an unexpected method shape"
        }
        require(parameters(validator) == listOf("Ljava/io/File;") &&
            validator["return_type"] == "Z") {
            "Custom Theme validator binding has an unexpected method shape"
        }
        val output = outputFile.get().asFile
        output.parentFile.mkdirs()
        output.writeText(
            """
            package dev.jason.gboardpatches.extension.customtheme;

            /** Generated from the reviewed Gboard target binding profile. */
            final class GboardCustomThemeVersionBindings {
                static final String TARGET_VERSION = "${javaString(profile.getValue("target_version") as String)}";
                static final String PLUS_CLASS = "${javaString(binaryClass(plus))}";
                static final String PLUS_METHOD = "${javaString(plus.getValue("method_name") as String)}";
                static final String ADAPTER_CLASS = "${javaString(binaryDescriptor(plusParameters[1]))}";
                static final String RESULT_CLASS = "${javaString(binaryClass(result))}";
                static final String RESULT_METHOD = "${javaString(result.getValue("method_name") as String)}";
                static final String FRAGMENT_PEER_FIELD = "${javaString(fragmentPeer.getValue("field_name") as String)}";
                static final String PEER_CLASS = "${javaString(binaryClass(peerContext))}";
                static final String PEER_CONTEXT_FIELD = "${javaString(peerContext.getValue("field_name") as String)}";
                static final String PEER_LAUNCHER_FIELD = "${javaString(peerLauncher.getValue("field_name") as String)}";
                static final String PEER_RESULT_METHOD = "${javaString(peerResult.getValue("method_name") as String)}";
                static final String LAUNCHER_CLASS = "${javaString(binaryClass(launcherLaunch))}";
                static final String LAUNCHER_METHOD = "${javaString(launcherLaunch.getValue("method_name") as String)}";
                static final String VALIDATOR_CLASS = "${javaString(binaryClass(validator))}";
                static final String VALIDATOR_METHOD = "${javaString(validator.getValue("method_name") as String)}";

                private GboardCustomThemeVersionBindings() {
                }
            }
            """.trimIndent()
        )
    }
}

tasks.named("preBuild") {
    dependsOn(generateSpacebarImage)
    dependsOn(generateQuickJsNativePayload)
    dependsOn(generateSettingsText)
    dependsOn(generateCustomThemeVersionBindings)
}

tasks.configureEach {
    if ((name.startsWith("merge") && name.endsWith("Assets")) ||
        (name.startsWith("process") && name.endsWith("UnitTestJavaRes"))
    ) {
        dependsOn(generateQuickJsNativePayload, generateSettingsText)
    }
}

tasks.named("syncExtension") {
    dependsOn("lintDebug")
    val extensionDexFile = layout.buildDirectory.file("morphe/extensions/gboard-patches.rve")
    doLast {
        val extensionDex = extensionDexFile.get().asFile
        check(extensionDex.isFile) {
            "Morphe extension dex was not generated: $extensionDex"
        }
        val dexText = String(extensionDex.readBytes(), StandardCharsets.ISO_8859_1)
        val requiredLanFtpTypes = listOf(
            "Ldev/jason/gboardpatches/extension/lanftp/android/LanFtpServerConfigSnapshot;",
            "Ldev/jason/gboardpatches/extension/lanftp/android/LanFtpServerState;",
            "Ldev/jason/gboardpatches/extension/lanftp/runtime/LanFtpServerConfig;",
            "Ldev/jason/gboardpatches/extension/lanftp/runtime/LanFtpSessionInfo;",
        )
        requiredLanFtpTypes.forEach { descriptor ->
            check(dexText.contains(descriptor)) {
                "Morphe extension dex is missing required LAN FTP type: $descriptor"
            }
        }
        check(!dexText.contains("Lcom/android/tools/r8/RecordTag;")) {
            "Morphe extension dex contains record classes without the required D8 global synthetic"
        }
    }
}
