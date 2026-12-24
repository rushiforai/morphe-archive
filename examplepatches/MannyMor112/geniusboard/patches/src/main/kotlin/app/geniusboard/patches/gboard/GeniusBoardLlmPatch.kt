package app.geniusboard.patches.gboard

import app.geniusboard.patches.gboard.Constants.COMPATIBILITY_GBOARD
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import java.io.File

private const val SCREEN_SERVICE_CLASS = "app.geniusboard.extension.GeniusBoardScreenService"

/**
 * Optional accessibility service behind "Screen context". Android keeps it off until the user enables it.
 * It only receives app-switch events; screen text is read on demand.
 */
private const val SCREEN_SERVICE_CONFIG = """<?xml version="1.0" encoding="utf-8"?>
<accessibility-service xmlns:android="http://schemas.android.com/apk/res/android"
    android:accessibilityEventTypes="typeWindowStateChanged"
    android:accessibilityFeedbackType="feedbackGeneric"
    android:accessibilityFlags="flagRetrieveInteractiveWindows"
    android:canRetrieveWindowContent="true"
    android:description="@string/geniusboard_screen_description"
    android:notificationTimeout="200" />
"""

private const val SCREEN_SERVICE_DESCRIPTION =
    "Lets GeniusBoard read the text on your screen, such as the chat you are replying to, so its suggestions fit " +
        "what you mean. That text is sent to the AI provider you chose. It is only used while Screen context is on " +
        "in GeniusBoard settings. Password screens, banking and wallet apps are skipped."

private const val HOOK_CLASS = "Lapp/geniusboard/extension/GeniusBoardHook;"

private fun File.writeNew(text: String) {
    parentFile?.mkdirs()
    writeText(text)
}

@Suppress("unused")
val geniusBoardLlmPatch = patch(
    name = "GeniusBoard LLM",
    description = "Injects LLM autocomplete and autocorrect (OpenAI browser OAuth sign-in, direct Gemini/Claude API keys, or optional Termux backend) into Gboard's native suggestion bar with a native settings row.",
    default = true
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    extendWith("extensions/gboard.mpe")

    execute {
        // Allow localhost HTTP traffic (http://127.0.0.1:<port>) to the Termux/proot LLM daemon.
        resourceXml("AndroidManifest.xml").use { manifest ->
            manifest.elements("application").firstOrNull()
                ?.setAttribute("android:usesCleartextTraffic", "true")
        }

        resourceFile("res/xml/geniusboard_screen_service.xml", false).writeNew(SCREEN_SERVICE_CONFIG)
        resourceXml("res/values/strings.xml").use { strings ->
            strings.root.appendChild("string") {
                setAttribute("name", "geniusboard_screen_description")
                text = SCREEN_SERVICE_DESCRIPTION
            }
        }
        resourceXml("AndroidManifest.xml").use { manifest ->
            manifest.elements("application").first().appendChild("service") {
                setAttribute("android:name", SCREEN_SERVICE_CLASS)
                setAttribute("android:label", "GeniusBoard screen context")
                setAttribute("android:permission", "android.permission.BIND_ACCESSIBILITY_SERVICE")
                setAttribute("android:exported", "true")
                appendChild("intent-filter") {
                    appendChild("action") {
                        setAttribute("android:name", "android.accessibilityservice.AccessibilityService")
                    }
                }
                appendChild("meta-data") {
                    setAttribute("android:name", "android.accessibilityservice")
                    setAttribute("android:resource", "@xml/geniusboard_screen_service")
                }
            }
        }

        // Resolve Gboard's obfuscated Candidate, Candidate.Builder, and CandidatesHolder symbols dynamically.
        val candidateClassDef = CandidateToStringFingerprint.originalClassDef
        val candidateType = candidateClassDef.type
        val toStringInstructions = CandidateToStringFingerprint.method.implementation?.instructions
            ?: throw PatchException("Candidate.toString() has no implementation")

        var candTextField: String? = null
        var candContentDescField: String? = null
        var candAutoCorrectField: String? = null
        val candIntFields = mutableListOf<String>()

        for (ins in toStringInstructions) {
            if (ins !is ReferenceInstruction) continue
            val fieldRef = ins.reference as? FieldReference ?: continue
            if (fieldRef.definingClass != candidateType) continue
            when {
                ins.opcode == Opcode.IGET_OBJECT && fieldRef.type == "Ljava/lang/CharSequence;" && candTextField == null ->
                    candTextField = fieldRef.name
                ins.opcode == Opcode.IGET_OBJECT && fieldRef.type == "Ljava/lang/String;" && candContentDescField == null ->
                    candContentDescField = fieldRef.name
                ins.opcode == Opcode.IGET_BOOLEAN && fieldRef.type == "Z" && candAutoCorrectField == null ->
                    candAutoCorrectField = fieldRef.name
                ins.opcode == Opcode.IGET && fieldRef.type == "I" ->
                    candIntFields.add(fieldRef.name)
            }
        }

        if (candTextField == null || candContentDescField == null || candAutoCorrectField == null || candIntFields.size < 3) {
            throw PatchException(
                "Failed to resolve Candidate fields from toString(): text=$candTextField, " +
                    "desc=$candContentDescField, ac=$candAutoCorrectField, ints=$candIntFields"
            )
        }
        // Index 0 is renderStyle (used in packed-switch); index 1 is position; index 2 is rank.
        val candPosField = candIntFields[1]
        val candRankField = candIntFields[2]

        val builderType = CandidateBuilderBuildFingerprint.originalClassDef.type
        val builderBuildMethod = CandidateBuilderBuildFingerprint.method.name
        val builderJavaName = builderType.removePrefix("L").removeSuffix(";").replace('/', '.')

        val candidateInit = candidateClassDef.methods.firstOrNull {
            it.name == "<init>" && it.parameterTypes == listOf(builderType)
        } ?: throw PatchException("Failed to locate Candidate.<init>($builderType)V")

        val initInstructions = candidateInit.implementation?.instructions?.toList()
            ?: throw PatchException("Candidate.<init> has no implementation")

        val candToBuilderField = mutableMapOf<String, String>()
        for (i in 0 until initInstructions.size - 1) {
            val insGet = initInstructions[i]
            val insPut = initInstructions[i + 1]
            if (insGet !is ReferenceInstruction || insPut !is ReferenceInstruction) continue
            if (!insGet.opcode.name.startsWith("IGET") || !insPut.opcode.name.startsWith("IPUT")) continue
            val getRef = insGet.reference as? FieldReference ?: continue
            val putRef = insPut.reference as? FieldReference ?: continue
            if (getRef.definingClass == builderType && putRef.definingClass == candidateType) {
                candToBuilderField[putRef.name] = getRef.name
            }
        }

        val builderTextField = candToBuilderField[candTextField] ?: candTextField
        val builderContentDescField = candToBuilderField[candContentDescField] ?: candContentDescField
        val builderAutoCorrectField = candToBuilderField[candAutoCorrectField] ?: candAutoCorrectField
        val builderRankField = candToBuilderField[candRankField] ?: candRankField
        val builderPosField = candToBuilderField[candPosField] ?: candPosField

        val requiredBuilderFields = mapOf(
            "text" to builderTextField,
            "contentDesc" to builderContentDescField,
            "autoCorrect" to builderAutoCorrectField,
            "rank" to builderRankField,
            "position" to builderPosField
        )
        val actualBuilderFieldNames = CandidateBuilderBuildFingerprint.originalClassDef.fields.map { it.name }.toSet()
        for ((label, name) in requiredBuilderFields) {
            if (name !in actualBuilderFieldNames) {
                throw PatchException("Resolved builder field '$label' -> '$name' does not exist on $builderType")
            }
        }

        val holderClearMethod = HolderClearCandidatesFingerprint.method.name
        val holderSetMethod = HolderSetCandidatesFingerprint.method.name

        val controllerAppend = KeyboardAppendCandidatesFingerprint.method
        val controllerAvailable = KeyboardCandidatesUpdatedFingerprint.method

        val nativeBindings = listOf(
            builderJavaName,
            builderBuildMethod,
            builderTextField,
            builderContentDescField,
            builderAutoCorrectField,
            builderRankField,
            builderPosField,
            holderClearMethod,
            holderSetMethod,
            controllerAppend.name,
            controllerAvailable.name
        ).joinToString("|")

        // 1. onCreate(): initialize native reflection bridge
        InputMethodServiceOnCreateFingerprint.method.addInstructions(
            0,
            """
                const-string v0, "$nativeBindings"
                invoke-static { p0, v0 }, $HOOK_CLASS->onServiceCreate(Landroid/inputmethodservice/InputMethodService;Ljava/lang/String;)V
            """
        )

        // 2. LatinFixedCountCandidatesHolderView.appendCandidatesInternal(List, ArrayList): capture holder & preserve LLM results
        AppendCandidatesInternalFingerprint.method.addInstructions(
            0,
            """
                invoke-static { p0, p1 }, $HOOK_CLASS->onStockCandidatesBound(Landroid/view/View;Ljava/util/List;)V
            """
        )

        // 2b. The keyboard object that swaps the bar between suggestions and the toolbar
        controllerAppend.addInstructions(
            0,
            "invoke-static { p0 }, $HOOK_CLASS->onBarController(Ljava/lang/Object;)V"
        )
        controllerAvailable.addInstructions(
            0,
            "invoke-static { p0, p1 }, $HOOK_CLASS->onStockAvailability(Ljava/lang/Object;Z)V"
        )

        // 3. Intercept taps on synthetic GeniusBoard candidates inside Gboard's candidate-select handler
        CandidateSelectFingerprint.method.apply {
            val strIdx = CandidateSelectFingerprint.instructionMatches.first().index
            val instructions = implementation!!.instructions
            val startIdx = (strIdx - 60).coerceAtLeast(0)

            var igetIdx = -1
            for (i in strIdx - 1 downTo startIdx) {
                val ins = instructions[i]
                if (ins.opcode == Opcode.IGET_OBJECT && ins is ReferenceInstruction) {
                    val ref = ins.reference as? FieldReference
                    if (ref != null && ref.type == candidateType) {
                        igetIdx = i
                        break
                    }
                }
            }
            if (igetIdx < 0 || igetIdx + 1 >= instructions.size) {
                throw PatchException("Could not locate Candidate field read before CANDIDATE_SELECT log")
            }

            val candIns = instructions[igetIdx] as? TwoRegisterInstruction
                ?: throw PatchException("Unexpected instruction format for Candidate iget-object at $igetIdx")
            val nextIns = instructions[igetIdx + 1]
            val nextRef = (nextIns as? ReferenceInstruction)?.reference as? FieldReference
            if (nextIns.opcode != Opcode.IGET || nextRef == null || nextRef.definingClass != candidateType || nextRef.type != "I") {
                throw PatchException("Expected Candidate int iget immediately after $igetIdx, found ${nextIns.opcode} $nextRef")
            }
            val scratchIns = nextIns as? TwoRegisterInstruction
                ?: throw PatchException("Unexpected instruction format for Candidate int iget at ${igetIdx + 1}")

            val candReg = candIns.registerA
            val scratchReg = scratchIns.registerA
            if (candReg > 15 || scratchReg > 15) {
                throw PatchException("Candidate select registers out of 4-bit range: cand=v$candReg, scratch=v$scratchReg")
            }

            addInstructions(
                igetIdx + 1,
                """
                    invoke-static { v$candReg }, $HOOK_CLASS->onCandidateSelected(Ljava/lang/Object;)Z
                    move-result v$scratchReg
                    if-eqz v$scratchReg, :gb_stock_candidate
                    const/4 v$scratchReg, 0x1
                    return v$scratchReg
                """,
                ExternalLabel("gb_stock_candidate", getInstruction(igetIdx + 1))
            )
        }

        // 4. onStartInputView(EditorInfo, boolean)
        InputMethodServiceOnStartInputViewFingerprint.method.addInstructions(
            0,
            """
                invoke-static { p0, p1, p2 }, $HOOK_CLASS->onStartInputView(Landroid/inputmethodservice/InputMethodService;Landroid/view/inputmethod/EditorInfo;Z)V
            """
        )

        // 5. onUpdateSelection(int, int, int, int, int, int)
        InputMethodServiceOnUpdateSelectionFingerprint.method.addInstructions(
            0,
            """
                invoke-static/range { p0 .. p6 }, $HOOK_CLASS->onUpdateSelection(Landroid/inputmethodservice/InputMethodService;IIIIII)V
            """
        )

        // 6. onFinishInput()
        InputMethodServiceOnFinishInputFingerprint.method.addInstructions(
            0,
            """
                invoke-static { p0 }, $HOOK_CLASS->onFinishInput(Landroid/inputmethodservice/InputMethodService;)V
            """
        )

        // 7. onDestroy()
        InputMethodServiceOnDestroyFingerprint.method.addInstructions(
            0,
            """
                invoke-static { p0 }, $HOOK_CLASS->onServiceDestroy(Landroid/inputmethodservice/InputMethodService;)V
            """
        )

        // 8. SettingsActivity.onCreate(Bundle) -> remember Activity context for dialogs
        SettingsActivityOnCreateFingerprint.method.addInstructions(
            0,
            """
                invoke-static { p0 }, $HOOK_CLASS->onSettingsActivityCreate(Landroid/app/Activity;)V
            """
        )

        // 8b. Insert a native Gboard Settings row at the top of PreferenceHeaderFragment (no floating FAB!)
        val prefHeaderInstructions = PreferenceHeaderInitFingerprint.method.implementation?.instructions
            ?: throw PatchException("PreferenceHeaderFragment init has no implementation")

        var getPrefScreenMethod: String? = null
        var findPrefMethod: String? = null
        var clickFieldRef: FieldReference? = null
        for (ins in prefHeaderInstructions) {
            if (ins !is ReferenceInstruction) continue
            val ref = ins.reference
            if (ref is MethodReference && ref.returnType == "Landroidx/preference/PreferenceScreen;" && getPrefScreenMethod == null) {
                getPrefScreenMethod = ref.name
            }
            if (ref is MethodReference
                && ref.definingClass == "Landroidx/preference/PreferenceGroup;"
                && ref.returnType == "Landroidx/preference/Preference;"
                && ref.parameterTypes == listOf("Ljava/lang/CharSequence;")
                && findPrefMethod == null
            ) {
                findPrefMethod = ref.name
            }
            if (ins.opcode == Opcode.IPUT_OBJECT && ref is FieldReference && ref.definingClass == "Landroidx/preference/Preference;" && clickFieldRef == null) {
                clickFieldRef = ref
            }
        }
        if (getPrefScreenMethod == null || findPrefMethod == null || clickFieldRef == null) {
            throw PatchException(
                "Failed to resolve PreferenceHeaderFragment bindings: getPrefScreen=$getPrefScreenMethod, findPref=$findPrefMethod, clickField=$clickFieldRef"
            )
        }

        val setSummaryMethod = PreferenceSetSummaryFingerprint.method.name
        val setTitleMethod = PreferenceSetSummaryFingerprint.originalClassDef.methods.firstOrNull {
            it.parameterTypes == listOf("Ljava/lang/CharSequence;") && it.returnType == "V" && it.name != setSummaryMethod
        }?.name ?: throw PatchException("Failed to resolve Preference.setTitle(CharSequence)V")
        val setKeyMethod = PreferenceSetKeyFingerprint.method.name

        val addPrefMethod = PreferenceGroupAddFingerprint.method.name
        val clickInterfaceJava = clickFieldRef.type.removePrefix("L").removeSuffix(";").replace('/', '.')
        val prefBindings = listOf(
            getPrefScreenMethod,
            setTitleMethod,
            setSummaryMethod,
            setKeyMethod,
            findPrefMethod,
            addPrefMethod,
            clickFieldRef.name,
            clickInterfaceJava
        ).joinToString("|")

        PreferenceHeaderInitFingerprint.method.apply {
            val returnIndices = implementation!!.instructions
                .withIndex()
                .filter { it.value.opcode == Opcode.RETURN_VOID }
                .map { it.index }
                .reversed()
            for (idx in returnIndices) {
                addInstructions(
                    idx,
                    """
                        const-string v0, "$prefBindings"
                        invoke-static { p0, v0 }, $HOOK_CLASS->onPreferenceHeaderCreated(Ljava/lang/Object;Ljava/lang/String;)V
                    """
                )
            }
        }

        // 9. Bypass Gboard's internal APK signing certificate check so re-signed builds run cleanly
        ApkSignatureCheckFingerprint.method.replaceInstruction(
            ApkSignatureCheckFingerprint.instructionMatches.last().index,
            "return-void"
        )
    }
}
