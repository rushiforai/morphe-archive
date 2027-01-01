package app.morphe.patches.lawnchair.discover

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val MARKET_PREFIX = "market://details?id="
private const val PLAY_STORE_PREFIX = "https://play.google.com/store/apps/details?id="
private const val ACTION_VOICE_COMMAND = "android.intent.action.VOICE_COMMAND"
private const val ACTION_VOICE_ASSIST = "android.intent.action.VOICE_ASSIST"
private const val ACTION_ASSIST = "android.intent.action.ASSIST"
private const val ACTION_AI_ASSIST = "com.samsung.android.intent.action.AI_ASSIST"
private const val ACTION_MAIN = "android.intent.action.MAIN"
private const val CATEGORY_LAUNCHER = "android.intent.category.LAUNCHER"

private const val GOOGLE_APP_PACKAGE = "com.google.android.googlequicksearchbox"
private const val GEMINI_APP_PACKAGE = "com.google.android.apps.bard"
private const val SET_PACKAGE_METHOD =
    "Landroid/content/Intent;->setPackage(Ljava/lang/String;)Landroid/content/Intent;"
private const val FLAG_NEW_TASK = 0x10000000

private val micModeOption = stringOption(
    key = "micMode",
    default = "gemini_gateway",
    values = mapOf(
        "Gemini gateway (AI_ASSIST)" to "gemini_gateway",
        "Google Voice Assist (VOICE_ASSIST)" to "voice_assist",
        "Google Assist (ASSIST)" to "assist",
        "Gemini app (com.google.android.apps.bard)" to "gemini_app",
    ),
    title = "Microphone target",
    description = "Intent fired when tapping the Lawnchair dock search bar mic with the Google provider. Defaults to Google App's exported GeminiGatewayActivity (AI_ASSIST). If that doesn't open Gemini on your device, switch to 'Gemini app' or 'Google Voice Assist'.",
    required = true,
)

/**
 * Upstream Lawnchair bug #7444 / #7673: QsbSearchProvider.handleCreateVoiceIntent() sends
 * ACTION_VOICE_COMMAND to com.google.android.googlequicksearchbox, which hits HandsFreeActivity
 * and immediately closes on modern Android with Gemini enabled.
 *
 * This patch intercepts handleCreateVoiceIntent() only when packageName is the stock Google App,
 * leaving all other QSB search providers untouched.
 */
@Suppress("unused")
val lawnchairMicAssistantPatch = patch(
    name = "Fix search bar mic for Gemini",
    description = "Fixes the Lawnchair dock search bar microphone (upstream #7444/#7673) by replacing the broken ACTION_VOICE_COMMAND intent for Google with Gemini or Voice Assist.",
    default = false,
) {
    compatibleWith(
        Compatibility(packageName = "app.lawnchair", name = "Lawnchair"),
        Compatibility(packageName = "app.lawnchair.nightly", name = "Lawnchair Nightly"),
        Compatibility(packageName = "app.lawnchair.play", name = "Lawnchair"),
        Compatibility(packageName = "app.lawnchair.debug", name = "Lawnchair Debug"),
    )

    micModeOption()

    execute {
        val micMode = micModeOption.value!!

        val qsbClassDef = classDefByStrings(MARKET_PREFIX).firstOrNull { classDef ->
            classDef.methods.any { it.hasString(MARKET_PREFIX) && it.hasString(PLAY_STORE_PREFIX) } &&
                classDef.methods.any { method ->
                    method.returnType == "Landroid/content/Intent;" &&
                        method.parameterTypes.isEmpty() &&
                        method.hasString(ACTION_VOICE_COMMAND) &&
                        method.hasVirtualMethodRef(SET_PACKAGE_METHOD)
                }
        } ?: throw PatchException("Could not find Lawnchair QsbSearchProvider.handleCreateVoiceIntent()")

        val qsbClass = mutableClassDefBy(qsbClassDef)
        val voiceMethod = qsbClass.methods.firstOrNull { m ->
            m.returnType == "Landroid/content/Intent;" &&
                m.parameterTypes.isEmpty() &&
                m.instructions.any { it.stringOrNull() == ACTION_VOICE_COMMAND } &&
                m.instructions.any { it.virtualMethodRefOrNull() == SET_PACKAGE_METHOD }
        } ?: throw PatchException("Could not locate handleCreateVoiceIntent() in ${qsbClassDef.type}")

        val insns = voiceMethod.instructions
        val pkgGetIdx = insns.indexOfFirst { insn ->
            insn.opcode == Opcode.IGET_OBJECT &&
                ((insn as? ReferenceInstruction)?.reference as? FieldReference)?.type == "Ljava/lang/String;"
        }
        if (pkgGetIdx < 0) {
            throw PatchException("Could not find packageName field in ${qsbClassDef.type}.${voiceMethod.name}")
        }
        val pkgField = (insns[pkgGetIdx] as ReferenceInstruction).reference as FieldReference

        val smaliBlock = if (micMode == "gemini_app") {
            """
                iget-object t0, p0, ${pkgField.definingClass}->${pkgField.name}:${pkgField.type}
                const-string t1, "$GOOGLE_APP_PACKAGE"
                invoke-virtual {t1, t0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
                move-result t0
                if-eqz t0, :skip_mic_gemini_fix
                new-instance t0, Landroid/content/Intent;
                const-string t1, "$ACTION_MAIN"
                invoke-direct {t0, t1}, Landroid/content/Intent;-><init>(Ljava/lang/String;)V
                const-string t1, "$CATEGORY_LAUNCHER"
                invoke-virtual {t0, t1}, Landroid/content/Intent;->addCategory(Ljava/lang/String;)Landroid/content/Intent;
                const-string t1, "$GEMINI_APP_PACKAGE"
                invoke-virtual {t0, t1}, Landroid/content/Intent;->setPackage(Ljava/lang/String;)Landroid/content/Intent;
                const t1, 0x${FLAG_NEW_TASK.toString(16)}
                invoke-virtual {t0, t1}, Landroid/content/Intent;->addFlags(I)Landroid/content/Intent;
                return-object t0
                :skip_mic_gemini_fix
                nop
            """.trimIndent()
        } else {
            val targetAction = when (micMode) {
                "voice_assist" -> ACTION_VOICE_ASSIST
                "assist" -> ACTION_ASSIST
                "gemini_gateway" -> ACTION_AI_ASSIST
                else -> throw PatchException("Unknown micMode option: $micMode")
            }
            """
                iget-object t0, p0, ${pkgField.definingClass}->${pkgField.name}:${pkgField.type}
                const-string t1, "$GOOGLE_APP_PACKAGE"
                invoke-virtual {t1, t0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
                move-result t0
                if-eqz t0, :skip_mic_gemini_fix
                new-instance t0, Landroid/content/Intent;
                const-string t1, "$targetAction"
                invoke-direct {t0, t1}, Landroid/content/Intent;-><init>(Ljava/lang/String;)V
                const t1, 0x${FLAG_NEW_TASK.toString(16)}
                invoke-virtual {t0, t1}, Landroid/content/Intent;->addFlags(I)Landroid/content/Intent;
                const-string t1, "$GOOGLE_APP_PACKAGE"
                invoke-virtual {t0, t1}, Landroid/content/Intent;->setPackage(Ljava/lang/String;)Landroid/content/Intent;
                return-object t0
                :skip_mic_gemini_fix
                nop
            """.trimIndent()
        }

        voiceMethod.addInstructions(0, smaliBlock)

        // Upstream Lawnchair bug: in search_container_all_apps.xml, FallbackSearchInputView (EditText)
        // sits on top of qsb_shell with only 16dp + 28dp = 44dp end clearance, while MIC occupies
        // 56dp..112dp from the right edge (next to 56dp LENS at 6dp..62dp). Raise marginEnd to 100dp
        // (116dp total) on both input and hint so taps on MIC (and LENS/CLEAR) reach qsb_shell.
        val allAppsClassDef = classDefByOrNull("Lapp/lawnchair/allapps/AllAppsSearchInput;")
        if (allAppsClassDef != null) {
            val inputField = allAppsClassDef.instanceFields.firstOrNull {
                it.type == "Lapp/lawnchair/allapps/FallbackSearchInputView;"
            }
            val hintField = allAppsClassDef.instanceFields.firstOrNull {
                it.type == "Landroid/widget/TextView;"
            }
            val allAppsClass = mutableClassDefBy(allAppsClassDef)
            val onFinishInflate = allAppsClass.methods.firstOrNull {
                it.name == "onFinishInflate" && it.parameterTypes.isEmpty() && it.returnType == "V"
            }
            if (inputField != null && onFinishInflate != null) {
                // Insert right after input (and hint) are assigned — NOT before return-void, where R8
                // reuses p0 for LayoutParams (VerifyError) and hideSearchBar == false jumps over it.
                val insns = onFinishInflate.instructions
                val inputPutIdx = insns.indexOfFirst { insn ->
                    insn.opcode == Opcode.IPUT_OBJECT &&
                        ((insn as? ReferenceInstruction)?.reference as? FieldReference)?.let {
                            it.definingClass == inputField.definingClass && it.name == inputField.name
                        } == true
                }
                val hintPutIdx = if (hintField != null) {
                    insns.indexOfFirst { insn ->
                        insn.opcode == Opcode.IPUT_OBJECT &&
                            ((insn as? ReferenceInstruction)?.reference as? FieldReference)?.let {
                                it.definingClass == hintField.definingClass && it.name == hintField.name
                            } == true
                    }
                } else {
                    -1
                }
                val insertIdx = maxOf(inputPutIdx, hintPutIdx) + 1
                if (inputPutIdx >= 0 && insertIdx > 0 && insertIdx < insns.size) {
                    val hintBlock = if (hintField != null && hintPutIdx >= 0) {
                        """
                            iget-object t1, p0, ${hintField.definingClass}->${hintField.name}:${hintField.type}
                            if-eqz t1, :skip_hint_margin
                            invoke-virtual {t1}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup${'$'}LayoutParams;
                            move-result-object t2
                            instance-of t3, t2, Landroid/view/ViewGroup${'$'}MarginLayoutParams;
                            if-eqz t3, :skip_hint_margin
                            check-cast t2, Landroid/view/ViewGroup${'$'}MarginLayoutParams;
                            invoke-virtual {t2, t0}, Landroid/view/ViewGroup${'$'}MarginLayoutParams;->setMarginEnd(I)V
                            invoke-virtual {t1, t2}, Landroid/view/View;->setLayoutParams(Landroid/view/ViewGroup${'$'}LayoutParams;)V
                            :skip_hint_margin
                            nop
                        """.trimIndent()
                    } else {
                        ""
                    }
                    onFinishInflate.addInstructions(
                        insertIdx,
                        """
                            invoke-virtual {p0}, Landroid/view/View;->getResources()Landroid/content/res/Resources;
                            move-result-object t0
                            invoke-virtual {t0}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;
                            move-result-object t0
                            const/4 t1, 0x1
                            const/high16 t2, 0x42c80000
                            invoke-static {t1, t2, t0}, Landroid/util/TypedValue;->applyDimension(IFLandroid/util/DisplayMetrics;)F
                            move-result t0
                            float-to-int t0, t0
                            iget-object t1, p0, ${inputField.definingClass}->${inputField.name}:${inputField.type}
                            if-eqz t1, :skip_input_margin
                            invoke-virtual {t1}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup${'$'}LayoutParams;
                            move-result-object t2
                            instance-of t3, t2, Landroid/view/ViewGroup${'$'}MarginLayoutParams;
                            if-eqz t3, :skip_input_margin
                            check-cast t2, Landroid/view/ViewGroup${'$'}MarginLayoutParams;
                            invoke-virtual {t2, t0}, Landroid/view/ViewGroup${'$'}MarginLayoutParams;->setMarginEnd(I)V
                            invoke-virtual {t1, t2}, Landroid/view/View;->setLayoutParams(Landroid/view/ViewGroup${'$'}LayoutParams;)V
                            :skip_input_margin
                            $hintBlock
                        """.trimIndent(),
                    )
                }
            }
        }
    }
}

private fun com.android.tools.smali.dexlib2.iface.Method.hasString(value: String): Boolean {
    val insns = implementation?.instructions ?: return false
    return insns.any { it.stringOrNull() == value }
}

private fun com.android.tools.smali.dexlib2.iface.Method.hasVirtualMethodRef(value: String): Boolean {
    val insns = implementation?.instructions ?: return false
    return insns.any { it.virtualMethodRefOrNull() == value }
}

private fun com.android.tools.smali.dexlib2.iface.instruction.Instruction.stringOrNull(): String? {
    if (opcode != Opcode.CONST_STRING && opcode != Opcode.CONST_STRING_JUMBO) return null
    return ((this as? ReferenceInstruction)?.reference as? StringReference)?.string
}

private fun com.android.tools.smali.dexlib2.iface.instruction.Instruction.virtualMethodRefOrNull(): String? {
    if (opcode != Opcode.INVOKE_VIRTUAL && opcode != Opcode.INVOKE_VIRTUAL_RANGE) return null
    return ((this as? ReferenceInstruction)?.reference as? MethodReference)?.toString()
}
