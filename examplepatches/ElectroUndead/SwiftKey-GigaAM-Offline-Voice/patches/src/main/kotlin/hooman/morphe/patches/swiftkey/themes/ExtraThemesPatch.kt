package hooman.morphe.patches.swiftkey.themes

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import hooman.morphe.patches.swiftkey.swiftKeyCompatibility
import java.io.File
import java.nio.charset.StandardCharsets
import java.util.Locale
import java.util.zip.ZipInputStream

private val THEME_ID_REGEX = Regex(""""id"\s*:\s*"([^"]+)"""")
private val THEME_VERSION_REGEX = Regex(""""version"\s*:\s*(\d+)""")

/**
 * Extracts raw `{ ... }` objects from the top-level `"themes": [ ... ]` array in SwiftKey's
 * `themelist.json` without requiring external JSON libraries (works identically on JVM and Android DEX).
 */
private fun extractThemeObjects(json: String): List<String> {
    val themesKey = json.indexOf("\"themes\"")
    if (themesKey < 0) return emptyList()
    val arrayStart = json.indexOf('[', themesKey)
    if (arrayStart < 0) return emptyList()

    val result = ArrayList<String>()
    var i = arrayStart + 1
    val n = json.length
    var inString = false
    var escaped = false
    var depth = 0
    var objStart = -1

    while (i < n) {
        val c = json[i]
        if (inString) {
            if (escaped) {
                escaped = false
            } else if (c == '\\') {
                escaped = true
            } else if (c == '"') {
                inString = false
            }
        } else {
            when (c) {
                '"' -> inString = true
                '{' -> {
                    if (depth == 0) objStart = i
                    depth++
                }
                '}' -> {
                    depth--
                    if (depth == 0 && objStart >= 0) {
                        result.add(json.substring(objStart, i + 1).trim())
                        objStart = -1
                    }
                }
                ']' -> if (depth == 0) break
            }
        }
        i++
    }
    return result
}

/**
 * Merges an existing APK `themelist.json` (stock + any user-added themes) with the bundled pack:
 * preserves user-added themes and deduplicates by case-insensitive `id` (bundled entry overwrites
 * duplicate `id` so SwiftKey never breaks on duplicate theme IDs).
 */
private fun mergeThemeListJson(existingJson: String, bundledJson: String): String {
    val existingObjs = extractThemeObjects(existingJson)
    val bundledObjs = extractThemeObjects(bundledJson)
    if (existingObjs.isEmpty()) return bundledJson
    if (bundledObjs.isEmpty()) return existingJson

    val merged = LinkedHashMap<String, String>()
    var anonIdx = 0
    fun putEntry(obj: String) {
        val id = THEME_ID_REGEX.find(obj)?.groupValues?.getOrNull(1)
        val key = id?.lowercase(Locale.ROOT) ?: "__anon_${anonIdx++}"
        merged[key] = obj
    }

    // Start with bundled order (keeps stock + bundled curated order), then add any extra themes
    // that already existed in the input APK (e.g. user-added custom/Tufi themes), without duplicates.
    val bundledKeys = HashSet<String>(bundledObjs.size * 2)
    for (obj in bundledObjs) {
        val id = THEME_ID_REGEX.find(obj)?.groupValues?.getOrNull(1)
        if (id != null) bundledKeys.add(id.lowercase(Locale.ROOT))
        putEntry(obj)
    }
    for (obj in existingObjs) {
        val id = THEME_ID_REGEX.find(obj)?.groupValues?.getOrNull(1)
        val key = id?.lowercase(Locale.ROOT)
        if (key == null || !bundledKeys.contains(key)) {
            putEntry(obj)
        }
    }

    val version = THEME_VERSION_REGEX.find(existingJson)?.groupValues?.getOrNull(1)
        ?: THEME_VERSION_REGEX.find(bundledJson)?.groupValues?.getOrNull(1)
        ?: "7"

    return buildString(bundledJson.length + existingJson.length / 2) {
        append("{\n  \"version\": ").append(version).append(",\n  \"themes\": [\n")
        val entries = merged.values.toList()
        for (idx in entries.indices) {
            append("    ").append(entries[idx].replace("\n", "\n    "))
            if (idx < entries.lastIndex) append(',')
            append('\n')
        }
        append("  ]\n}\n")
    }
}

private val extraThemesResourcesPatch = resourcePatch(
    description = "Adds extra SwiftKey keyboard themes from the themes.zip bundle.",
) {
    compatibleWith(swiftKeyCompatibility)

    execute {
        val cl = object {}.javaClass.classLoader
        val stream = cl.getResourceAsStream("swiftkey/themes.zip")
            ?: error("Missing bundled themes archive: swiftkey/themes.zip")
        ZipInputStream(stream).use { zip ->
            var entry = zip.nextEntry
            while (entry != null) {
                val name = entry.name
                if (!entry.isDirectory) {
                    if (name == "themes/themelist.json") {
                        val bundledJson = zip.readBytes().toString(StandardCharsets.UTF_8)
                        val outFile: File = get("assets/$name", copy = true)
                        val finalJson = if (outFile.isFile && outFile.length() > 0L) {
                            val existing = outFile.readText(StandardCharsets.UTF_8)
                            mergeThemeListJson(existing, bundledJson)
                        } else {
                            bundledJson
                        }
                        outFile.parentFile?.mkdirs()
                        outFile.writeText(finalJson, StandardCharsets.UTF_8)
                    } else {
                        val outFile: File = get("assets/$name", copy = false)
                        outFile.parentFile?.mkdirs()
                        outFile.outputStream().use { out -> zip.copyTo(out) }
                    }
                }
                zip.closeEntry()
                entry = zip.nextEntry
            }
        }
    }
}

private const val THEMES_GALLERY_TIMEOUT_HOOK =
    "Lapp/morphe/extension/swiftkey/mods/theme/ThemesGalleryTimeoutHook;"

private object ThemeGalleryIndexFingerprint : Fingerprint(
    strings = listOf("https://assets.swiftkey.com/themes/", "Empty response body", "ui_category"),
)

@Suppress("unused")
val extraThemesPatch = bytecodePatch(
    name = "Extra keyboard themes",
    description = "Adds full SwiftKey theme packs (66 extra themes, including Black Glossy Tight) and refreshes the theme list.",
    default = true,
) {
    compatibleWith(swiftKeyCompatibility)
    dependsOn(extraThemesResourcesPatch)
    extendWith("extensions/swiftkey.mpe")
    execute {
        val indexMethod = runCatching { ThemeGalleryIndexFingerprint.method }.getOrNull() ?: return@execute
        val targetClass = runCatching { mutableClassDefBy(indexMethod.definingClass) }.getOrNull() ?: return@execute
        val method = targetClass.methods.singleOrNull { it.toString() == indexMethod.toString() } ?: return@execute
        val insns = method.instructions.toList()

        val urlIdx = insns.indexOfFirst { insn ->
            insn.opcode == Opcode.CONST_STRING &&
                (((insn as? ReferenceInstruction)?.reference as? StringReference)?.string
                    ?.startsWith("https://assets.swiftkey.com/themes/") == true)
        }
        if (urlIdx < 0) return@execute

        val executeIdx = (urlIdx + 1 until insns.size).firstOrNull { idx ->
            val insn = insns[idx]
            if (insn.opcode != Opcode.INVOKE_VIRTUAL) return@firstOrNull false
            val mr = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: return@firstOrNull false
            if (mr.parameterTypes.isNotEmpty() || !mr.returnType.startsWith("L")) return@firstOrNull false
            val prevMove = insns.getOrNull(idx - 1) ?: return@firstOrNull false
            if (prevMove.opcode != Opcode.MOVE_RESULT_OBJECT) return@firstOrNull false
            val callReg = (prevMove as? OneRegisterInstruction)?.registerA ?: return@firstOrNull false
            val invokeReg = (insn as? FiveRegisterInstruction)?.registerC ?: return@firstOrNull false
            if (callReg != invokeReg) return@firstOrNull false
            val callClass = runCatching { mutableClassDefBy(mr.definingClass) }.getOrNull()
            callClass?.methods?.any { it.name == "cancel" && it.parameterTypes.isEmpty() && it.returnType == "V" } == true
        } ?: return@execute

        val callReg = (insns[executeIdx] as FiveRegisterInstruction).registerC
        val armInvoke = if (callReg < 16) {
            "invoke-static { v$callReg }, $THEMES_GALLERY_TIMEOUT_HOOK->arm(Ljava/lang/Object;)V"
        } else {
            "invoke-static/range { v$callReg .. v$callReg }, $THEMES_GALLERY_TIMEOUT_HOOK->arm(Ljava/lang/Object;)V"
        }
        val disarmInvoke = if (callReg < 16) {
            "invoke-static { v$callReg }, $THEMES_GALLERY_TIMEOUT_HOOK->disarm(Ljava/lang/Object;)V"
        } else {
            "invoke-static/range { v$callReg .. v$callReg }, $THEMES_GALLERY_TIMEOUT_HOOK->disarm(Ljava/lang/Object;)V"
        }

        val afterExecuteIdx = if (insns.getOrNull(executeIdx + 1)?.opcode == Opcode.MOVE_RESULT_OBJECT) {
            executeIdx + 2
        } else {
            executeIdx + 1
        }
        // Insert after execute() first so executeIdx remains valid for inserting arm() before it.
        method.addInstructions(afterExecuteIdx, disarmInvoke)
        method.addInstructions(executeIdx, armInvoke)
    }
}
