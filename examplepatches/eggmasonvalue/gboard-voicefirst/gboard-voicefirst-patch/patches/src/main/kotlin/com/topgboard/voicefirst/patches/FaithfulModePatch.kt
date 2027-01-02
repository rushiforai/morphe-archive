package com.topgboard.voicefirst.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.ResourcePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import org.w3c.dom.Element

private const val VF_ANDROID_NS = "http://schemas.android.com/apk/res/android"
private const val FAITHFUL_PREF_KEY = "vf_faithful_mode"
private const val CUSTOM_INSTRUCTION_PREF_KEY = "pref_key_rambler_custom_instruction"

internal val faithfulModeResourcesPatch = resourcePatch(
    description = "Inject the Faithful Mode switch into the Rambler voice typing settings.",
) {
    compatibleWith(Constants.COMPATIBILITY_GBOARD)

    execute {
        addFaithfulStrings()
        addFaithfulSwitch("res/xml/setting_rambler_voice_typing.xml", rambler = true)
        addFaithfulSwitch("res/xml/setting_jetson_voice.xml", rambler = false)
    }
}

/**
 * Faithful Mode (default ON, Smart Verbatim):
 *  - Hooks AgenticDictationExtension's session Bundle builder (return Bundle,
 *    "session_type" + "user_preferences") so every RETURN_OBJECT passes through
 *    VoiceFirstRuntime.applyFaithfulSessionPreferences(Bundle).
 *  - No onVoiceText proto surgery or reverse-chip code: Gboard keeps its native
 *    pipeline and Full Transcript chip (backed by universal ThreadLocal raw-ASR
 *    capture in FullTranscriptChipPatch).
 */
val faithfulModePatch = bytecodePatch(
    name = "Faithful Mode",
    description = "Faithful Mode (default ON) for Rambler: sends a Smart Verbatim directive in the Cloud session Bundle to preserve exact wording and full detail while cleaning only pure filler words and applying local self-corrections. Adds a toggle switch and exposes Rambler's native Custom instructions field in Rambler voice typing settings.",
) {
    compatibleWith(Constants.COMPATIBILITY_GBOARD)
    dependsOn(
        faithfulModeResourcesPatch,
        voiceFirstExtensionCarrierPatch,
        voiceFirstFlagsPatch,
        fullTranscriptChipPatch,
    )

    execute {
        val extClass = findAgenticDictationExtension()
        patchSessionBundle(extClass)
    }
}

context(context: BytecodePatchContext)
private fun findAgenticDictationExtension(): MutableClass = with(context) {
    fun MutableClass?.hasSessionBundleBuilder(): Boolean =
        this != null && methods.any { m ->
            m.returnType == "Landroid/os/Bundle;" &&
                m.containsString("session_type") && m.containsString("user_preferences")
        }

    findClassByStringOrNull(
        "com/google/android/apps/inputmethod/libs/agenticdictation/extension/AgenticDictationExtension",
    )?.takeIf { it.hasSessionBundleBuilder() }
        ?: findClassByPredicate("AgenticDictationExtension") { cls ->
            cls.methods.any { m ->
                m.returnType == "Landroid/os/Bundle;" &&
                    m.containsString("session_type") && m.containsString("user_preferences")
            }
        }
}

/**
 * Replaces every RETURN_OBJECT in the session Bundle builder in place so branches
 * targeting the return instruction directly still execute the Faithful Mode hook.
 */
context(context: BytecodePatchContext)
private fun patchSessionBundle(extClass: MutableClass) = with(context) {
    val runtime = Constants.RUNTIME_CLASS
    val bundleMethod = extClass.findMethod("AgenticDictationExtension session Bundle builder") { m ->
        m.returnType == "Landroid/os/Bundle;" &&
            m.containsString("user_preferences") && m.containsString("session_type")
    }
    val insns = bundleMethod.implementation!!.instructions
    val retIndices = bundleMethod.returnIndices().filter { idx ->
        insns[idx].opcode == Opcode.RETURN_OBJECT
    }
    check(retIndices.isNotEmpty()) {
        "No RETURN_OBJECT found in ${extClass.type}->${bundleMethod.name}"
    }
    for (retIdx in retIndices.asReversed()) {
        val retReg = (insns[retIdx] as OneRegisterInstruction).registerA
        check(retReg in 0..15) {
            "${extClass.type}->${bundleMethod.name} return register v$retReg is not a low register"
        }
        bundleMethod.replaceInstruction(
            retIdx,
            "invoke-static {v$retReg}, $runtime->applyFaithfulSessionPreferences(Landroid/os/Bundle;)Landroid/os/Bundle;",
        )
        bundleMethod.addInstructions(
            retIdx + 1,
            """
            move-result-object v$retReg
            return-object v$retReg
            """.trimIndent(),
        )
    }
}

context(context: ResourcePatchContext)
private fun addFaithfulStrings() = with(context) {
    document("res/values/strings.xml").use { doc ->
        val resources = doc.documentElement
        val existing = mutableSetOf<String>()
        val strings = resources.getElementsByTagName("string")
        for (i in 0 until strings.length) {
            (strings.item(i) as? Element)?.getAttribute("name")?.let { existing.add(it) }
        }
        for ((name, value) in listOf(
            "vf_faithful_mode_title" to "Faithful mode",
            "vf_faithful_mode_summary" to "Preserve exact wording and full detail; clean only fillers and self-corrections",
            "vf_custom_instruction_title" to "Custom instructions",
            "vf_custom_instruction_summary" to "Spelling, vocabulary, and style rules",
            "vf_custom_instruction_dialog_message" to "e.g. Write spoken CLI/code terms accurately; spell 'kubectl', not 'cube control'.",
        )) {
            if (name !in existing) {
                val el = doc.createElement("string")
                el.setAttribute("name", name)
                el.textContent = value
                resources.appendChild(el)
            }
        }
    }
}

context(context: ResourcePatchContext)
private fun addFaithfulSwitch(path: String, rambler: Boolean) = with(context) {
    val file = get(path, false)
    check(file.exists()) { "Settings XML not found: $path" }
    document(path).use { doc ->
        val screen = doc.documentElement
        var hasFaithful = false
        var hasCustomInstruction = false
        val all = screen.getElementsByTagName("*")
        for (i in 0 until all.length) {
            val el = all.item(i) as? Element ?: continue
            val key = el.getAttributeNS(VF_ANDROID_NS, "key")
                .ifBlank { el.getAttribute("android:key") }
            if (key == FAITHFUL_PREF_KEY) hasFaithful = true
            if (key == CUSTOM_INSTRUCTION_PREF_KEY) hasCustomInstruction = true
        }
        if (hasFaithful && hasCustomInstruction) return@use
        val row = doc.createElement("SwitchPreferenceCompat")
        row.setAttributeNS(VF_ANDROID_NS, "android:key", FAITHFUL_PREF_KEY)
        row.setAttributeNS(VF_ANDROID_NS, "android:title", "@string/vf_faithful_mode_title")
        row.setAttributeNS(VF_ANDROID_NS, "android:summary", "@string/vf_faithful_mode_summary")
        row.setAttributeNS(VF_ANDROID_NS, "android:persistent", "true")
        row.setAttributeNS(VF_ANDROID_NS, "android:defaultValue", "true")

        val customRow = doc.createElement("androidx.preference.EditTextPreference")
        customRow.setAttributeNS(VF_ANDROID_NS, "android:key", CUSTOM_INSTRUCTION_PREF_KEY)
        customRow.setAttributeNS(VF_ANDROID_NS, "android:title", "@string/vf_custom_instruction_title")
        customRow.setAttributeNS(VF_ANDROID_NS, "android:summary", "@string/vf_custom_instruction_summary")
        customRow.setAttributeNS(VF_ANDROID_NS, "android:dialogTitle", "@string/vf_custom_instruction_title")
        customRow.setAttributeNS(VF_ANDROID_NS, "android:dialogMessage", "@string/vf_custom_instruction_dialog_message")
        customRow.setAttributeNS(VF_ANDROID_NS, "android:persistent", "true")

        for (iconName in listOf(
            "drawable_0x7f080411",
            "_0_resource_name_obfuscated_res_0x7f080411",
        )) {
            val iconExists = runCatching {
                get("res/drawable/$iconName.xml", false).exists()
            }.getOrDefault(false)
            if (iconExists) {
                row.setAttributeNS(VF_ANDROID_NS, "android:icon", "@drawable/$iconName")
                break
            }
        }

        if (rambler) {
            var stockSwitch: Element? = null
            val categories = screen.getElementsByTagName("*")
            for (i in 0 until categories.length) {
                val el = categories.item(i) as? Element ?: continue
                if (!el.tagName.endsWith("PreferenceCategory")) continue
                for (j in 0 until el.childNodes.length) {
                    val child = el.childNodes.item(j) as? Element ?: continue
                    if (child.tagName == "SwitchPreferenceCompat") {
                        stockSwitch = child
                        break
                    }
                }
                if (stockSwitch != null) break
            }
            val stock = stockSwitch
                ?: error("Stock SwitchPreferenceCompat not found in $path")
            val parent = stock.parentNode
                ?: error("Stock SwitchPreferenceCompat has no parent in $path")
            var anchor: org.w3c.dom.Node? = stock.nextSibling
            if (!hasFaithful) {
                parent.insertBefore(row, anchor)
            }
            if (!hasCustomInstruction) {
                parent.insertBefore(customRow, anchor)
            }
        } else {
            var category: Element? = null
            for (j in 0 until screen.childNodes.length) {
                val child = screen.childNodes.item(j) as? Element ?: continue
                if (child.tagName.endsWith("PreferenceCategory")) {
                    category = child
                    break
                }
            }
            val cat = category ?: error("PreferenceCategory not found in $path")
            if (!hasFaithful) {
                screen.insertBefore(row, cat)
            }
            if (!hasCustomInstruction) {
                screen.insertBefore(customRow, cat)
            }
        }
    }
}
