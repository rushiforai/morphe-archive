import java.nio.charset.StandardCharsets
import java.security.MessageDigest
import java.util.Base64
import javax.xml.parsers.DocumentBuilderFactory
import groovy.json.JsonSlurper
import org.w3c.dom.Element
import org.w3c.dom.Node

private data class LocalizedSettingsText(
    val type: String,
    val name: String,
    val formatted: Boolean,
    val translations: Map<String, String>,
    val quantities: List<Pair<String, Map<String, String>>>,
)

private fun Element.childElements(name: String? = null): List<Element> =
    (0 until childNodes.length)
        .map { childNodes.item(it) }
        .filter { node ->
            node.nodeType == Node.ELEMENT_NODE && (name == null || node.nodeName == name)
        }
        .map { it as Element }

private fun Element.requiredTranslations(
    entryName: String,
    requiredLocales: Set<String>,
): Map<String, String> {
    val translations = childElements("translation").associate { translation ->
        translation.getAttribute("locale") to translation.textContent
    }
    require(translations.keys == requiredLocales) {
        "$entryName must define exactly ${requiredLocales.joinToString()}"
    }
    return translations
}

private fun escapeXmlText(value: String): String {
    val unescaped = decodeAndroidEscapes(value)
    val sb = StringBuilder(unescaped.length + 8)
    for (i in unescaped.indices) {
        when (val ch = unescaped[i]) {
            '&' -> sb.append("&amp;")
            '<' -> sb.append("&lt;")
            '>' -> sb.append("&gt;")
            '\'' -> sb.append("\\'")
            '"' -> sb.append("\\\"")
            '\n' -> sb.append("\\n")
            '?', '@' -> {
                if (i == 0) sb.append('\\')
                sb.append(ch)
            }
            else -> sb.append(ch)
        }
    }
    return sb.toString()
}

private fun decodeAndroidEscapes(value: String): String = value
    .replace("\\n", "\n")
    .replace("\\'", "'")
    .replace("\\\"", "\"")
    .replace("\\?", "?")
    .replace("\\@", "@")

private fun escapeJavaString(value: String): String = decodeAndroidEscapes(value)
    .replace("\\", "\\\\")
    .replace("\"", "\\\"")
    .replace("\r", "\\r")
    .replace("\n", "\\n")

extension {
    name = "extensions/gboard-patches.rve"
}

val settingsTextAuthority = layout.projectDirectory.file(
    "src/main/settings-text/gboard_settings_text.xml"
)
val generatedSettingsTextResDir = layout.buildDirectory.dir(
    "generated/settingsText/res"
)
val generatedSettingsTextJavaDir = layout.buildDirectory.dir(
    "generated/source/settingsText/java"
)
val generatedCustomThemeBindingsJavaDir = layout.buildDirectory.dir(
    "generated/source/customThemeBindings/java"
)
val generatedSpacebarImageDir = layout.buildDirectory.dir(
    "generated/source/spacebarImage/java"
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
        buildConfigField("String", "PATCH_AUTHOR", "\"Jason Wu\"")
        buildConfigField("String", "PATCH_AUTHOR_URL", "\"\"")
        buildConfigField("String", "PATCH_ADAPTER", "\"Vortex Node\"")
        buildConfigField("String", "PATCH_ADAPTER_URL", "\"https://github.com/vortexnode\"")
        buildConfigField(
            "String",
            "PATCH_REPOSITORY_URL",
            "\"https://github.com/vortexnode/GboardSamsung\""
        )
        buildConfigField("String", "PATCH_VERSION", "\"${project.version}\"")
    }

    sourceSets.named("main") {
        java.directories.add(generatedSettingsTextJavaDir.get().asFile.absolutePath)
        java.directories.add(generatedCustomThemeBindingsJavaDir.get().asFile.absolutePath)
        java.directories.add(generatedSpacebarImageDir.get().asFile.absolutePath)
        res.directories.add(generatedSettingsTextResDir.get().asFile.absolutePath)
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

val generateSettingsText = tasks.register("generateSettingsText") {
    inputs.file(settingsTextAuthority)
    outputs.dir(generatedSettingsTextResDir)
    outputs.dir(generatedSettingsTextJavaDir)

    doLast {
        val requiredLocales = linkedSetOf("en", "ru", "uk", "es", "pt", "de", "fr", "it", "pl", "tr", "ar", "fa", "hi", "zh", "ja", "ko", "id", "vi", "nl", "sw")
        val documentBuilderFactory = DocumentBuilderFactory.newInstance().apply {
            setFeature("http://apache.org/xml/features/disallow-doctype-decl", true)
            setFeature("http://xml.org/sax/features/external-general-entities", false)
            setFeature("http://xml.org/sax/features/external-parameter-entities", false)
            isExpandEntityReferences = false
        }
        val document = documentBuilderFactory.newDocumentBuilder()
            .parse(settingsTextAuthority.asFile)
        val root = document.documentElement
        require(root.nodeName == "settings-text") {
            "Settings text authority must use a <settings-text> root"
        }
        require(root.getAttribute("locales").split(Regex("\\s+")).toSet() == requiredLocales) {
            "Settings text authority must declare exactly ${requiredLocales.joinToString()}"
        }

        val seenNames = linkedSetOf<String>()
        val entries = root.childElements().map { entry ->
            val type = entry.nodeName
            require(type == "string" || type == "plurals") {
                "Unsupported settings text type: $type"
            }
            val name = entry.getAttribute("name")
            require(name.isNotBlank() && seenNames.add(name)) {
                "Settings text names must be non-blank and unique: $name"
            }
            if (type == "string") {
                LocalizedSettingsText(
                    type = type,
                    name = name,
                    formatted = entry.getAttribute("formatted") != "false",
                    translations = entry.requiredTranslations(name, requiredLocales),
                    quantities = emptyList(),
                )
            } else {
                val quantities = entry.childElements("item").map { item ->
                    val quantity = item.getAttribute("quantity")
                    require(quantity.isNotBlank()) { "$name has a plural item without quantity" }
                    quantity to item.requiredTranslations("$name[$quantity]", requiredLocales)
                }
                require(quantities.isNotEmpty() && quantities.map { it.first }.distinct().size == quantities.size) {
                    "$name must define unique plural quantities"
                }
                LocalizedSettingsText(
                    type = type,
                    name = name,
                    formatted = true,
                    translations = emptyMap(),
                    quantities = quantities,
                )
            }
        }
        require(entries.isNotEmpty()) { "Settings text authority must not be empty" }

        val resRoot = generatedSettingsTextResDir.get().asFile
        linkedMapOf(
            "en" to "values",
            "ru" to "values-ru",
            "uk" to "values-uk",
            "es" to "values-es",
            "pt" to "values-pt",
            "de" to "values-de",
            "fr" to "values-fr",
            "it" to "values-it",
            "pl" to "values-pl",
            "tr" to "values-tr",
            "ar" to "values-ar",
            "fa" to "values-fa",
            "hi" to "values-hi",
            "zh" to "values-zh",
            "ja" to "values-ja",
            "ko" to "values-ko",
            "id" to "values-in",
            "vi" to "values-vi",
            "nl" to "values-nl",
            "sw" to "values-sw",
        ).forEach { (locale, qualifier) ->
            val output = resRoot.resolve("$qualifier/gboard_settings_strings.xml")
            output.parentFile.mkdirs()
            output.writeText(buildString {
                appendLine("<?xml version=\"1.0\" encoding=\"utf-8\"?>")
                appendLine("<resources>")
                entries.forEach { entry ->
                    if (entry.type == "string") {
                        append("    <string name=\"")
                        append(entry.name)
                        if (!entry.formatted) {
                            append("\" formatted=\"false")
                        }
                        append("\">")
                        append(escapeXmlText(entry.translations.getValue(locale)))
                        appendLine("</string>")
                    } else {
                        append("    <plurals name=\"")
                        append(entry.name)
                        appendLine("\">")
                        entry.quantities.forEach { (quantity, translations) ->
                            append("        <item quantity=\"")
                            append(quantity)
                            append("\">")
                            append(escapeXmlText(translations.getValue(locale)))
                            appendLine("</item>")
                        }
                        appendLine("    </plurals>")
                    }
                }
                appendLine("</resources>")
            }, StandardCharsets.UTF_8)
        }

        val stringEntries = entries.filter { it.type == "string" }
        val pluralEntries = entries.filter { it.type == "plurals" }
        val javaOutput = generatedSettingsTextJavaDir.get().asFile.resolve(
            "dev/jason/gboardpatches/extension/settings/GboardSettingsTextCatalog.java"
        )
        javaOutput.parentFile.mkdirs()
        val localeMethods = listOf(
            "En" to "en", "Ru" to "ru", "Uk" to "uk", "Es" to "es", "Pt" to "pt",
            "De" to "de", "Fr" to "fr", "It" to "it", "Pl" to "pl", "Tr" to "tr",
            "Ar" to "ar", "Fa" to "fa", "Hi" to "hi", "Zh" to "zh", "Ja" to "ja",
            "Ko" to "ko", "Id" to "id", "Vi" to "vi", "Nl" to "nl", "Sw" to "sw",
        )
        javaOutput.writeText(buildString {
            appendLine("package dev.jason.gboardpatches.extension.settings;")
            appendLine()
            appendLine("import java.util.Map;")
            appendLine()
            appendLine("import dev.jason.gboardpatches.extension.R;")
            appendLine()
            appendLine("final class GboardSettingsTextCatalog {")
            appendLine("    private static final Object CACHE_LOCK = new Object();")
            appendLine("    private static volatile String cachedLanguageTag;")
            appendLine("    private static volatile Map<Integer, String> cachedTemplates;")
            appendLine()
            appendLine("    private GboardSettingsTextCatalog() {")
            appendLine("    }")
            appendLine()
            appendLine("    static String template(int resId, String languageTag) {")
            appendLine("        String tag = languageTag == null ? \"en\" : languageTag;")
            appendLine("        Map<Integer, String> map = getOrLoadTemplates(tag);")
            appendLine("        String value = map.get(resId);")
            appendLine("        if (value == null && !\"en\".equals(tag)) {")
            appendLine("            value = getOrLoadTemplates(\"en\").get(resId);")
            appendLine("        }")
            appendLine("        return value;")
            appendLine("    }")
            appendLine()
            appendLine("    private static Map<Integer, String> getOrLoadTemplates(String tag) {")
            appendLine("        Map<Integer, String> current = cachedTemplates;")
            appendLine("        if (current != null && tag.equals(cachedLanguageTag)) {")
            appendLine("            return current;")
            appendLine("        }")
            appendLine("        synchronized (CACHE_LOCK) {")
            appendLine("            if (cachedTemplates != null && tag.equals(cachedLanguageTag)) {")
            appendLine("                return cachedTemplates;")
            appendLine("            }")
            appendLine("            Map<Integer, String> loaded = loadLocale(tag);")
            appendLine("            cachedLanguageTag = tag;")
            appendLine("            cachedTemplates = loaded;")
            appendLine("            return loaded;")
            appendLine("        }")
            appendLine("    }")
            appendLine()
            appendLine("    private static Map<Integer, String> loadLocale(String tag) {")
            appendLine("        switch (tag) {")
            localeMethods.forEach { (suffix, loc) ->
                if (loc != "en") {
                    appendLine("            case \"$loc\": return GboardSettingsTextLocale_$suffix.create();")
                }
            }
            appendLine("            default: return GboardSettingsTextLocale_En.create();")
            appendLine("        }")
            appendLine("    }")
            appendLine()
            appendLine("    static String quantityTemplate(int resId, String languageTag, int quantity) {")
            appendLine("        String tag = languageTag == null ? \"en\" : languageTag;")
            pluralEntries.forEach { entry ->
                val one = entry.quantities.firstOrNull { it.first == "one" }?.second ?: entry.quantities.first().second
                val other = entry.quantities.firstOrNull { it.first == "other" }?.second ?: entry.quantities.last().second
                val few = entry.quantities.firstOrNull { it.first == "few" }?.second ?: other
                val many = entry.quantities.firstOrNull { it.first == "many" }?.second ?: other
                appendLine("        if (resId == R.plurals.${entry.name}) {")
                appendLine("            switch (tag) {")
                requiredLocales.forEach { loc ->
                    val sOne = escapeJavaString(one.getValue(loc))
                    val sFew = escapeJavaString(few.getValue(loc))
                    val sMany = escapeJavaString(many.getValue(loc))
                    val sOther = escapeJavaString(other.getValue(loc))
                    when (loc) {
                        "ru", "uk" -> appendLine("                case \"$loc\": return slavicQuantity(quantity, \"$sOne\", \"$sFew\", \"$sMany\");")
                        "pl" -> appendLine("                case \"$loc\": return polishQuantity(quantity, \"$sOne\", \"$sFew\", \"$sMany\");")
                        "ar" -> appendLine("                case \"$loc\": return arabicQuantity(quantity, \"$sOne\", \"$sFew\", \"$sMany\", \"$sOther\");")
                        "zh", "ja", "ko", "id", "vi", "tr" -> appendLine("                case \"$loc\": return \"$sOther\";")
                        "en" -> Unit
                        else -> appendLine("                case \"$loc\": return quantity == 1 ? \"$sOne\" : \"$sOther\";")
                    }
                }
                val enOne = escapeJavaString(one.getValue("en"))
                val enOther = escapeJavaString(other.getValue("en"))
                appendLine("                default: return quantity == 1 ? \"$enOne\" : \"$enOther\";")
                appendLine("            }")
                appendLine("        }")
            }
            appendLine("        return null;")
            appendLine("    }")
            appendLine()
            appendLine("    private static String slavicQuantity(int quantity, String one, String few, String many) {")
            appendLine("        int abs = Math.abs(quantity);")
            appendLine("        int mod10 = abs % 10;")
            appendLine("        int mod100 = abs % 100;")
            appendLine("        if (mod10 == 1 && mod100 != 11) return one;")
            appendLine("        if (mod10 >= 2 && mod10 <= 4 && (mod100 < 12 || mod100 > 14)) return few;")
            appendLine("        return many;")
            appendLine("    }")
            appendLine()
            appendLine("    private static String polishQuantity(int quantity, String one, String few, String many) {")
            appendLine("        int abs = Math.abs(quantity);")
            appendLine("        if (abs == 1) return one;")
            appendLine("        int mod10 = abs % 10;")
            appendLine("        int mod100 = abs % 100;")
            appendLine("        if (mod10 >= 2 && mod10 <= 4 && (mod100 < 12 || mod100 > 14)) return few;")
            appendLine("        return many;")
            appendLine("    }")
            appendLine()
            appendLine("    private static String arabicQuantity(int quantity, String one, String few, String many, String other) {")
            appendLine("        int abs = Math.abs(quantity);")
            appendLine("        if (abs == 1) return one;")
            appendLine("        int mod100 = abs % 100;")
            appendLine("        if (mod100 >= 3 && mod100 <= 10) return few;")
            appendLine("        if (mod100 >= 11 && mod100 <= 99) return many;")
            appendLine("        return other;")
            appendLine("    }")
            appendLine("}")
        }, StandardCharsets.UTF_8)

        localeMethods.forEach { (methodSuffix, locale) ->
            val localeOutput = generatedSettingsTextJavaDir.get().asFile.resolve(
                "dev/jason/gboardpatches/extension/settings/GboardSettingsTextLocale_$methodSuffix.java"
            )
            localeOutput.parentFile.mkdirs()
            localeOutput.writeText(buildString {
                appendLine("package dev.jason.gboardpatches.extension.settings;")
                appendLine()
                appendLine("import java.util.HashMap;")
                appendLine("import java.util.Map;")
                appendLine()
                appendLine("import dev.jason.gboardpatches.extension.R;")
                appendLine()
                appendLine("final class GboardSettingsTextLocale_$methodSuffix {")
                appendLine("    private GboardSettingsTextLocale_$methodSuffix() {")
                appendLine("    }")
                appendLine()
                appendLine("    static Map<Integer, String> create() {")
                appendLine("        Map<Integer, String> templates = new HashMap<Integer, String>(${stringEntries.size * 2});")
                stringEntries.forEach { entry ->
                    append("        templates.put(R.string.")
                    append(entry.name)
                    append(", \"")
                    append(escapeJavaString(entry.translations.getValue(locale)))
                    appendLine("\");")
                }
                appendLine("        return templates;")
                appendLine("    }")
                appendLine("}")
            }, StandardCharsets.UTF_8)
        }
    }
}

// Settings assertions use English unless a test explicitly selects another locale.
// -PupdateSettingsSearchIndex=true lets the snapshot test rewrite the packaged search index.
tasks.withType<org.gradle.api.tasks.testing.Test>().configureEach {
    maxHeapSize = "2g"
    maxParallelForks = 1
    forkEvery = 40
    systemProperty("user.language", "en")
    systemProperty("user.country", "US")
    systemProperty(
        "gboard.updateSettingsSearchIndex",
        providers.gradleProperty("updateSettingsSearchIndex").getOrElse("false")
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

tasks.named("preBuild") {
    dependsOn(generateSettingsText)
    dependsOn(generateCustomThemeVersionBindings)
    dependsOn(generateSpacebarImage)
}

tasks.named("syncExtension") {
    dependsOn("lintDebug")
}

tasks.named("syncExtension") {
    doLast {
        val extensionDex = layout.buildDirectory.file(
            "morphe/extensions/gboard-patches.rve"
        ).get().asFile
        check(extensionDex.isFile) {
            "Morphe extension dex was not generated: $extensionDex"
        }
        val dexText = String(extensionDex.readBytes(), StandardCharsets.ISO_8859_1)
        check(!dexText.contains("Lcom/android/tools/r8/RecordTag;")) {
            "Morphe extension dex contains record classes without the required D8 global synthetic"
        }
    }
}
