package dev.custom.gboardpatches.patches.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

private const val COMMON_PREF_FRAGMENT =
    "Lcom/google/android/libraries/inputmethod/preferencewidgets/CommonPreferenceFragment;"
private const val ABOUT_SETTINGS_FRAGMENT =
    "Lcom/google/android/apps/inputmethod/latin/preference/AboutSettingsFragment;"
private const val GESTURE_SETTINGS_FRAGMENT =
    "Lcom/google/android/apps/inputmethod/latin/preference/GesturePreferenceSettingsFragment;"
private const val ENCARNIAN_SETTINGS_FRAGMENT =
    "Ldev/custom/gboardpatches/ui/EncarnianSettingsFragment;"
private const val PREFERENCE_TYPE = "Landroidx/preference/Preference;"
private const val PREFERENCE_GROUP_TYPE = "Landroidx/preference/PreferenceGroup;"
private const val TWO_STATE_PREF_TYPE = "Landroidx/preference/TwoStatePreference;"
private const val UI_BRIDGE_CLASS = "Ldev/custom/gboardpatches/ui/GlideTrailPreferences;"

/**
 * Shared internal bytecode patch that injects our custom settings dialog DEX (`gboard_ui.dex`),
 * dynamically resolves obfuscated AndroidX Preference / Fragment symbols from the target Gboard APK,
 * and hooks PreferenceFragmentCompat click dispatch & CommonPreferenceFragment summary initialization.
 *
 * Depended upon by both Glide Trail Customization and Backspace Repeat Haptic Feedback so each
 * patch works independently or together with zero duplicated hooks.
 */
internal val gboardSettingsUiBridgePatch = bytecodePatch(
    description = "Shared settings UI bridge for custom Gboard preference dialogs."
) {
    compatibleWith(GBOARD_COMPATIBILITY)
    extendWith("extensions/colorwheel.dex")

    execute {
        // 1. Dynamically discover obfuscated AndroidX Preference fields & methods
        val prefClass = classDefByOrNull(PREFERENCE_TYPE)
        val groupClass = classDefByOrNull(PREFERENCE_GROUP_TYPE)
        val twoStateClass = classDefByOrNull(TWO_STATE_PREF_TYPE)

        // 1a. Preference.mKey (String) — read in PreferenceGroup.findPreference (contains "Key cannot be null")
        val prefKeyField = groupClass?.methods?.firstNotNullOfOrNull { m ->
            val instrs = m.implementation?.instructions?.toList() ?: return@firstNotNullOfOrNull null
            val hasMarker = instrs.any { ins ->
                ((ins as? ReferenceInstruction)?.reference as? StringReference)?.string == "Key cannot be null"
            }
            if (!hasMarker) return@firstNotNullOfOrNull null
            instrs.firstNotNullOfOrNull { ins ->
                if (ins.opcode == Opcode.IGET_OBJECT) {
                    val fRef = (ins as? ReferenceInstruction)?.reference as? FieldReference
                    if (fRef != null && fRef.definingClass == PREFERENCE_TYPE && fRef.type == "Ljava/lang/String;") {
                        fRef.name
                    } else null
                } else null
            }
        } ?: "r"

        // 1b. Preference.mContext (Context) — unique Context field on Preference
        val prefContextField = prefClass?.fields?.firstOrNull {
            it.type == "Landroid/content/Context;"
        }?.name ?: "j"

        // 1c. Preference.setSummary(CharSequence)V — contains "Preference already has a SummaryProvider set."
        val setSummaryMethod = prefClass?.methods?.firstOrNull { m ->
            m.returnType == "V" &&
                m.parameterTypes.size == 1 &&
                m.parameterTypes[0].toString() == "Ljava/lang/CharSequence;" &&
                m.implementation?.instructions?.any { ins ->
                    ((ins as? ReferenceInstruction)?.reference as? StringReference)?.string
                        ?.contains("SummaryProvider") == true
                } == true
        }?.name ?: "n"

        // 1d. Preference.findPreferenceInHierarchy(String)Preference
        val findPrefMethod = prefClass?.methods?.firstOrNull { m ->
            m.returnType == PREFERENCE_TYPE &&
                m.parameterTypes.size == 1 &&
                m.parameterTypes[0].toString() == "Ljava/lang/String;"
        }?.name ?: "t"

        // 1e. PreferenceGroup.getPreferenceCount()I
        val groupCountMethod = groupClass?.methods?.firstOrNull { m ->
            m.returnType == "I" && m.parameterTypes.isEmpty()
        }?.name ?: "k"

        // 1f. PreferenceGroup.getPreference(I)Preference
        val groupGetMethod = groupClass?.methods?.firstOrNull { m ->
            m.returnType == PREFERENCE_TYPE &&
                m.parameterTypes.size == 1 &&
                m.parameterTypes[0].toString() == "I"
        }?.name ?: "o"

        // 1g. TwoStatePreference.setChecked(Z)V
        val setCheckedMethod = twoStateClass?.methods?.firstOrNull { m ->
            m.returnType == "V" &&
                m.parameterTypes.size == 1 &&
                m.parameterTypes[0].toString() == "Z"
        }?.name ?: "k"

        // 2. Inject discovered bindings into GlideTrailPreferences.initPatchBindings()
        val bridgeClass = mutableClassDefBy(UI_BRIDGE_CLASS)
        val oldInitBindings = bridgeClass.methods.firstOrNull { it.name == "initPatchBindings" }
        if (oldInitBindings != null) {
            bridgeClass.methods.remove(oldInitBindings)
        }
        val newInitBindings = ImmutableMethod(
            bridgeClass.type,
            "initPatchBindings",
            emptyList(),
            "V",
            AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
            null,
            null,
            MutableMethodImplementation(2)
        ).toMutable()
        newInitBindings.addInstructions(
            0,
            """
            const-string v0, "$prefKeyField"
            sput-object v0, $UI_BRIDGE_CLASS->FIELD_PREF_KEY:Ljava/lang/String;
            const-string v0, "$prefContextField"
            sput-object v0, $UI_BRIDGE_CLASS->FIELD_PREF_CONTEXT:Ljava/lang/String;
            const-string v0, "$setSummaryMethod"
            sput-object v0, $UI_BRIDGE_CLASS->METHOD_SET_SUMMARY:Ljava/lang/String;
            const-string v0, "$findPrefMethod"
            sput-object v0, $UI_BRIDGE_CLASS->METHOD_FIND_PREF:Ljava/lang/String;
            const-string v0, "$groupCountMethod"
            sput-object v0, $UI_BRIDGE_CLASS->METHOD_GROUP_COUNT:Ljava/lang/String;
            const-string v0, "$groupGetMethod"
            sput-object v0, $UI_BRIDGE_CLASS->METHOD_GROUP_GET:Ljava/lang/String;
            const-string v0, "$setCheckedMethod"
            sput-object v0, $UI_BRIDGE_CLASS->METHOD_SET_CHECKED:Ljava/lang/String;
            return-void
            """.trimIndent()
        )
        bridgeClass.methods.add(newInitBindings)

        // 3. Walk CommonPreferenceFragment superclass hierarchy to hook click & summary traversal
        var hookedClick = false
        var hookedSummaries = false

        var curType: String? = COMMON_PREF_FRAGMENT
        var depth = 0
        while (curType != null && curType != "Ljava/lang/Object;" && depth < 8) {
            val curClass = classDefByOrNull(curType) ?: break

            // 3a. Summary traversal hook: method(PreferenceGroup)V on base of CommonPreferenceFragment
            if (!hookedSummaries && curType != COMMON_PREF_FRAGMENT) {
                val summaryMethod = curClass.methods.firstOrNull { m ->
                    m.returnType == "V" &&
                        m.parameterTypes.size == 1 &&
                        m.parameterTypes[0].toString() == PREFERENCE_GROUP_TYPE &&
                        m.implementation != null
                }
                if (summaryMethod != null) {
                    val mutableCls = mutableClassDefBy(curType)
                    val target = mutableCls.methods.first {
                        it.name == summaryMethod.name && it.parameterTypes == summaryMethod.parameterTypes
                    }
                    target.addInstructions(
                        0,
                        """
                        :try_start_summaries
                        invoke-static {p1}, $UI_BRIDGE_CLASS->initSummaries(Ljava/lang/Object;)V
                        :try_end_summaries
                        .catch Ljava/lang/Throwable; {:try_start_summaries .. :try_end_summaries} :catch_summaries
                        :catch_summaries
                        """.trimIndent()
                    )
                    hookedSummaries = true
                }
            }

            // 3b. Click dispatch hook: method(Preference)Z on PreferenceFragmentCompat
            if (!hookedClick) {
                val clickMethod = curClass.methods.firstOrNull { m ->
                    m.returnType == "Z" &&
                        m.parameterTypes.size == 1 &&
                        m.parameterTypes[0].toString() == PREFERENCE_TYPE &&
                        m.implementation != null
                }
                if (clickMethod != null) {
                    val mutableCls = mutableClassDefBy(curType)
                    val target = mutableCls.methods.first {
                        it.name == clickMethod.name && it.parameterTypes == clickMethod.parameterTypes
                    }
                    target.addInstructions(
                        0,
                        """
                        :try_start_click
                        invoke-static {p1}, $UI_BRIDGE_CLASS->onPreferenceClick(Ljava/lang/Object;)Z
                        move-result v0
                        if-eqz v0, :cond_click_orig
                        const/4 v0, 0x1
                        return v0
                        :cond_click_orig
                        :try_end_click
                        .catch Ljava/lang/Throwable; {:try_start_click .. :try_end_click} :catch_click
                        :catch_click
                        """.trimIndent()
                    )
                    hookedClick = true
                }
            }

            if (hookedClick && hookedSummaries) break
            curType = curClass.superclass
            depth++
        }

        if (!hookedClick) {
            error("Could not locate PreferenceFragmentCompat click handler (Preference)Z above $COMMON_PREF_FRAGMENT")
        }
        if (!hookedSummaries) {
            error("Could not locate CommonPreferenceFragment summary init handler (PreferenceGroup)V above $COMMON_PREF_FRAGMENT")
        }

        // 4. Wire EncarnianSettingsFragment's screen-XML resource ID method to the target build's
        //    obfuscated CommonPreferenceFragment override (e.g., aD()I on 18.8.3, aB()I on 18.0.3).
        val screenXmlMethodName = listOf(ABOUT_SETTINGS_FRAGMENT, GESTURE_SETTINGS_FRAGMENT)
            .firstNotNullOfOrNull { fragType ->
                classDefByOrNull(fragType)?.methods?.firstOrNull { m ->
                    m.returnType == "I" &&
                        m.parameterTypes.isEmpty() &&
                        (m.accessFlags and AccessFlags.STATIC.value) == 0 &&
                        !m.name.startsWith("<")
                }?.name
            } ?: error("Could not discover CommonPreferenceFragment screen XML ID method on Gboard")

        val encFragmentClass = mutableClassDefBy(ENCARNIAN_SETTINGS_FRAGMENT)
        encFragmentClass.methods.removeAll { it.name == "morpheScreenXmlResId" || it.name == screenXmlMethodName }
        val screenXmlOverride = ImmutableMethod(
            encFragmentClass.type,
            screenXmlMethodName,
            emptyList(),
            "I",
            AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
            null,
            null,
            MutableMethodImplementation(2)
        ).toMutable()
        screenXmlOverride.addInstructions(
            0,
            """
            invoke-static {p0}, $ENCARNIAN_SETTINGS_FRAGMENT->resolveScreenXmlId(Ljava/lang/Object;)I
            move-result v0
            return v0
            """.trimIndent()
        )
        encFragmentClass.methods.add(screenXmlOverride)
    }
}
