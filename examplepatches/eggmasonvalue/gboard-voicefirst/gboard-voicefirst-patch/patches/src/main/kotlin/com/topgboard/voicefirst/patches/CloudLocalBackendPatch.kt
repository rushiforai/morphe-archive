package com.topgboard.voicefirst.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.ResourcePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import org.w3c.dom.Element

private const val ANDROID_NS = "http://schemas.android.com/apk/res/android"
private const val SELECTOR_TAG =
    "com.google.android.libraries.inputmethod.preferencewidgets.CustomSelectorWithWidgetPreference"

internal val cloudLocalBackendResourcesPatch = resourcePatch(
    description = "Inject Cloud/On-device selector rows into Rambler voice typing settings XMLs.",
) {
    compatibleWith(Constants.COMPATIBILITY_GBOARD)

    execute {
        addBackendStrings()
        for (path in listOf("res/xml/setting_rambler_voice_typing.xml", "res/xml/setting_jetson_voice.xml")) {
            addBackendSelectors(path)
        }
    }
}


/**
 * Adds a native Cloud/On-device selector pair (the same CustomSelectorWithWidgetPreference
 * rows Gboard uses for its Rambler/Standard dictation-type selector) at the bottom of the
 * Rambler voice typing settings pages. Clicks are handled by VoiceFirstRuntime, which
 * writes the stock `pref_key_ad_backend_override` pref ("1" = S3 cloud, "3" = MUSE_LITE
 * on-device) that AgenticDictationExtensionProvider reads ahead of the
 * `agentic_dictation_backend_type` flag. On-device Lite model download/offline fallback
 * is enabled via the `jetson_no_network_fallback_strategy=1` flag in VoiceFirstRuntime.
 */
val cloudLocalBackendPatch = bytecodePatch(
    name = "Cloud/Local Dictation Backend",
    description = "Adds a native Cloud/On-device selector pair to Rambler voice typing settings (stock pref_key_ad_backend_override: 1=S3 cloud, 3=MUSE_LITE on-device via AICore) and enables on-device Lite model download/offline fallback. Defaults to Cloud.",
) {
    compatibleWith(Constants.COMPATIBILITY_GBOARD)
    dependsOn(cloudLocalBackendResourcesPatch, voiceFirstExtensionCarrierPatch)

    execute {
        // 1. Intercept selector-row clicks in JetsonVoiceSettingsFragment.onPreferenceTreeClick
        val jetsonClass = findClassByPredicate("JetsonVoiceSettingsFragment") { cls ->
            cls.type.contains("JetsonVoiceSettingsFragment") ||
                (cls.containsString("ClearAllCorrectedWords") &&
                    cls.methods.any { m -> m.returnType == "I" && m.parameterTypes.isEmpty() })
        }
        val onPrefClick = jetsonClass.findMethod("JetsonVoiceSettingsFragment.onPreferenceTreeClick(Preference)") { m ->
            m.returnType == "Z" &&
                m.parameterTypes.map { it.toString() } == listOf("Landroidx/preference/Preference;")
        }
        val insns = onPrefClick.implementation!!.instructions
        val keyFieldRef = insns.mapNotNull { it.fieldRefOrNull() }
            .firstOrNull { it.definingClass == "Landroidx/preference/Preference;" && it.type == "Ljava/lang/String;" }
            ?.toString() ?: error("Preference key field not found in JetsonVoiceSettingsFragment.onPreferenceTreeClick")
        val firstInst = insns.first()
        checkRegisterDeadFrom(
            insns,
            0,
            0,
            "${jetsonClass.type}->${onPrefClick.name} entry scratch v0",
        )
        onPrefClick.addInstructionsWithLabels(
            0,
            """
            iget-object v0, p1, $keyFieldRef
            invoke-static {v0, p0}, ${Constants.RUNTIME_CLASS}->onBackendPreferenceClicked(Ljava/lang/String;Ljava/lang/Object;)Z
            move-result v0
            if-eqz v0, :vf_stock_click
            const/4 v0, 0x1
            return v0
            """.trimIndent(),
            ExternalLabel("vf_stock_click", firstInst),
        )

        // 2. Sync checked state once right after inflation at the end of CommonPreferenceFragment.bf()
        //    (identified dynamically as the ()V method calling (ILandroidx/preference/PreferenceGroup;)V).
        val commonClass = findClassByPredicate("CommonPreferenceFragment") { cls ->
            cls.type == "Lcom/google/android/libraries/inputmethod/preferencewidgets/CommonPreferenceFragment;"
        }
        val inflateMethod = commonClass.findMethod("CommonPreferenceFragment.bf()") { m ->
            m.returnType == "V" &&
                m.parameterTypes.isEmpty() &&
                m.implementation?.instructions?.any { insn ->
                    insn.methodRefOrNull()?.let { ref ->
                        ref.definingClass == commonClass.type &&
                            ref.parameterTypes.map { p -> p.toString() } ==
                            listOf("I", "Landroidx/preference/PreferenceGroup;")
                    } == true
                } == true
        }
        val retIndices = inflateMethod.returnIndices().filter { idx ->
            inflateMethod.implementation!!.instructions[idx].opcode == Opcode.RETURN_VOID
        }
        check(retIndices.isNotEmpty()) {
            "No RETURN_VOID found in ${commonClass.type}->${inflateMethod.name}"
        }
        for (retIdx in retIndices.asReversed()) {
            inflateMethod.replaceInstruction(
                retIdx,
                "invoke-static {p0}, ${Constants.RUNTIME_CLASS}->syncBackendSelectors(Ljava/lang/Object;)V",
            )
            inflateMethod.addInstructions(retIdx + 1, "return-void")
        }

        // 3. Rewrite VoiceFirstRuntime.setSelectorCheckedHost(Object, boolean) with a direct
        //    typed invoke on TwoStatePreference's single (Z)V method.
        val twoStateClass = mutableClassDefBy("Landroidx/preference/TwoStatePreference;")
        val setCheckedMethods = twoStateClass.methods.filter { m ->
            m.returnType == "V" && m.parameterTypes.map { it.toString() } == listOf("Z")
        }
        check(setCheckedMethods.size == 1) {
            "Expected single (Z)V method on TwoStatePreference, found: ${setCheckedMethods.map { it.name }}"
        }
        val setCheckedRef = "Landroidx/preference/TwoStatePreference;->${setCheckedMethods.single().name}(Z)V"
        val runtimeClass = mutableClassDefBy(Constants.RUNTIME_CLASS)
        val setCheckedHost = runtimeClass.findMethod("setSelectorCheckedHost") {
            it.name == "setSelectorCheckedHost" && it.parameterTypes.size == 2
        }
        replaceMethodBody(
            runtimeClass,
            setCheckedHost,
            registerCount = 2,
            smali = """
                check-cast p0, Landroidx/preference/TwoStatePreference;
                invoke-virtual {p0, p1}, $setCheckedRef
                return-void
            """.trimIndent(),
        )
    }
}


context(context: ResourcePatchContext)
private fun addBackendStrings() = with(context) {
    document("res/values/strings.xml").use { doc ->
        val resources = doc.documentElement
        val existing = mutableSetOf<String>()
        val strings = resources.getElementsByTagName("string")
        for (i in 0 until strings.length) {
            (strings.item(i) as? Element)?.getAttribute("name")?.let { existing.add(it) }
        }
        for ((name, value) in listOf(
            "vf_backend_cloud_title" to "Cloud",
            "vf_backend_ondevice_title" to "On-device",
        )) {
            if (name !in existing) {
                val title = doc.createElement("string")
                title.setAttribute("name", name)
                title.textContent = value
                resources.appendChild(title)
            }
        }
    }
}

context(context: ResourcePatchContext)
private fun addBackendSelectors(path: String) = with(context) {
    val file = get(path, false)
    check(file.exists()) { "Settings XML not found: $path" }
    document(path).use { doc ->
        val screen = doc.documentElement
        val prefs = screen.getElementsByTagName("*")
        for (i in 0 until prefs.length) {
            val el = prefs.item(i) as? Element ?: continue
            val key = el.getAttributeNS(ANDROID_NS, "key")
                .ifBlank { el.getAttribute("android:key") }
            if (key == "vf_backend_cloud" || key == "vf_backend_ondevice") return@use
        }
        fun selectorRow(key: String, titleRes: String) {
            val row = doc.createElement(SELECTOR_TAG)
            row.setAttributeNS(ANDROID_NS, "android:key", key)
            row.setAttributeNS(ANDROID_NS, "android:title", titleRes)
            row.setAttributeNS(ANDROID_NS, "android:persistent", "false")
            screen.appendChild(row)
        }
        selectorRow("vf_backend_cloud", "@string/vf_backend_cloud_title")
        selectorRow("vf_backend_ondevice", "@string/vf_backend_ondevice_title")
    }
}
