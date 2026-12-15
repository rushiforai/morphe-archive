package app.template.patches.brave

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.ResourcePatchContext
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import java.io.File

internal const val ANDROID_NS = "http://schemas.android.com/apk/res/android"
private const val PREFERENCE = "Landroidx/preference/Preference;"

/** Preference.setSummary(CharSequence); the only method that throws this message. */
internal object PreferenceSetSummaryFingerprint : Fingerprint(
    definingClass = PREFERENCE,
    returnType = "V",
    parameters = listOf("Ljava/lang/CharSequence;"),
    strings = listOf("Preference already has a SummaryProvider set."),
)

/** AppearancePreferences.onCreatePreferences(String, Bundle). */
internal object AppearancePreferencesCreateFingerprint : Fingerprint(
    definingClass = "Lorg/chromium/chrome/browser/settings/AppearancePreferences;",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Landroid/os/Bundle;"),
    strings = listOf("homepage", "brave_android_dynamic_colors_enabled"),
)

/**
 * When Settings > Appearance opens, sets the summary of the preference [key] to the String
 * returned by the static, argument-free extension method [summaryMethod].
 */
internal fun BytecodePatchContext.setAppearanceSummary(key: String, summaryMethod: String) {
    val method = AppearancePreferencesCreateFingerprint.match().method
    val instructions = method.implementation!!.instructions.toList()
    // findPreference(String) is the call right after loading the "homepage" key.
    val homepage = instructions.indexOfFirst {
        ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "homepage"
    }
    val findPreference = instructions.drop(homepage + 1).firstOrNull {
        it.opcode == Opcode.INVOKE_VIRTUAL &&
            ((it as ReferenceInstruction).reference as MethodReference).returnType == PREFERENCE
    }?.let { (it as ReferenceInstruction).reference as MethodReference }
        ?: throw PatchException("Appearance findPreference call not found")
    val setSummary = PreferenceSetSummaryFingerprint.match().method

    val returns = instructions.indices.filter { instructions[it].opcode == Opcode.RETURN_VOID }
    val exit = returns.singleOrNull() ?: throw PatchException("Expected one Appearance exit: ${returns.size}")
    val implementation = method.implementation!!
    if (implementation.registerCount - method.parameterTypes.size - 1 < 2 || implementation.registerCount > 16) {
        throw PatchException("Unexpected Appearance register layout")
    }
    val label = "summary_" + key.replace(Regex("[^A-Za-z0-9]"), "_")
    method.addInstructions(
        exit,
        """
            const-string v0, "$key"
            invoke-virtual {p0, v0}, ${findPreference.definingClass}->${findPreference.name}(${findPreference.parameterTypes.joinToString("")})$PREFERENCE
            move-result-object v0
            if-eqz v0, :$label
            invoke-static {}, $summaryMethod
            move-result-object v1
            invoke-virtual {v0, v1}, $PREFERENCE->${setSummary.name}(Ljava/lang/CharSequence;)V
            :$label
            nop
        """,
    )
}

/** The XML resource behind Settings > Appearance (it holds the Theme entry). */
internal fun ResourcePatchContext.appearanceSettingsPath(): String {
    decode("res/xml")
    val candidates = get("res/xml").listFiles { file ->
        if (!file.isFile || file.extension != "xml") return@listFiles false
        val content = file.readText()
        content.contains("android:key=\"ui_theme\"") &&
            content.contains("android:key=\"toolbar_shortcut\"") &&
            content.contains("android:key=\"bookmark_bar\"")
    }.orEmpty()
    val appearance = candidates.singleOrNull() ?: throw PatchException(
        "Brave Appearance settings resource fingerprint mismatch: candidates=${candidates.map(File::getName)}",
    )
    return "res/xml/${appearance.name}"
}

/** Adds a non-exported activity to the manifest unless it is already declared. */
internal fun ResourcePatchContext.ensureActivity(className: String, theme: String, process: String? = null) {
    document("AndroidManifest.xml").use { manifest ->
        val exists = manifest.getElementsByTagName("activity").let { nodes ->
            (0 until nodes.length).any { index ->
                val attributes = nodes.item(index).attributes
                attributes?.getNamedItemNS(ANDROID_NS, "name")?.nodeValue == className ||
                    attributes?.getNamedItem("android:name")?.nodeValue == className
            }
        }
        if (exists) return@use
        val application = manifest.getElementsByTagName("application").item(0)
            ?: throw PatchException("Brave application element not found")
        manifest.createElement("activity").also { activity ->
            activity.setAttributeNS(ANDROID_NS, "android:name", className)
            activity.setAttributeNS(ANDROID_NS, "android:exported", "false")
            activity.setAttributeNS(ANDROID_NS, "android:theme", theme)
            activity.setAttributeNS(ANDROID_NS, "android:excludeFromRecents", "true")
            process?.let { activity.setAttributeNS(ANDROID_NS, "android:process", it) }
            application.appendChild(activity)
        }
    }
}

/**
 * Adds string resources in English and Korean; Android picks the one that matches the app's
 * language (per-app language included).
 */
internal fun ResourcePatchContext.addStrings(vararg strings: Triple<String, String, String>) {
    listOf("res/values" to Triple<String, String, String>::second, "res/values-ko" to Triple<String, String, String>::third)
        .forEach { (directory, text) ->
            decode(directory)
            val path = "$directory/strings.xml"
            if (!get(path).isFile) get(path).writeText("<?xml version=\"1.0\" encoding=\"utf-8\"?>\n<resources>\n</resources>\n")
            document(path).use { document ->
                val existing = document.getElementsByTagName("string").let { nodes ->
                    (0 until nodes.length).mapNotNull { nodes.item(it).attributes?.getNamedItem("name")?.nodeValue }.toSet()
                }
                strings.filter { it.first !in existing }.forEach { string ->
                    document.documentElement.appendChild(document.createElement("string").apply {
                        setAttribute("name", string.first)
                        textContent = text(string)
                    })
                }
            }
        }
}
