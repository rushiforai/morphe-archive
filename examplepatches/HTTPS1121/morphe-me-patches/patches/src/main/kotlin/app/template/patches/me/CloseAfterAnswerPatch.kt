package app.template.patches.me

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.COMPATIBILITY_ME
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/*
 * "Close caller-ID window after answering"
 * (Settings > Caller ID settings > Caller ID display and settings) is
 * CallerSettings.minimizeAfterAnswer (CallerSettings$Keys.MinimizeAfterAnswer,
 * constructor parameter p3, getter h() in 7.22.5). Verified in Me 7.22.5:
 *
 * Settings UI (ee5.invoke, case 8): the third switch is bound with
 * setChecked(callerSettings.h()). Its click listener is the real toggle
 * (je5 case 2, copy mask 32763 = minimizeAfterAnswer, saved through
 * PatchCallerSettingsUseCase which persists h() as-is, both ways, with no
 * Pro check and no expiry) only when uje.r() (isPro) is true; otherwise
 * the listener is ws3 case 2, which forces the switch back off and shows
 * the DialogFeaturePro paywall bottom sheet. So a free user cannot change
 * the setting at all.
 *
 * Decision site (mvb.invokeSuspend, case 1, the caller-ID popup coroutine):
 * it does NOT read the CallerSettings model; it reads the stored value
 * directly and additionally gates on Pro:
 *
 *   if (!storage.get(Keys.MinimizeAfterAnswer)) return
 *   if (!isPro()) return                       // uje.r()
 *   if (callProgramme == Outgoing) return
 *   delay(200ms); minimize/close popup         // app's own action,
 *                                              // closeBehavior respected
 *
 * There is no expiry/due property for this feature (the only *Due
 * properties are the call-summary ones).
 *
 * Read mapping (the 1.5.0 persistence bug, found on a real phone:
 * toggle on, back, re-enter, toggle off again): the value IS saved
 * correctly (je5 case 2 -> copy mask 32763 -> PatchCallerSettingsUseCase
 * -> DataStore key "MinimizeAfterAnswer"), but both combine transforms
 * that build a CallerSettings from stored values (pte.g and
 * pte.invokeSuspend in 7.22.5 - the only two CallerSettings constructor
 * sites besides copy()) compute
 *
 *   minimizeAfterAnswer = storedValue && isPro()   // uje.r()
 *
 * so the model the settings UI binds (setChecked(callerSettings.h()))
 * always reads false for a free user, and any later settings save from
 * that model writes false back over the stored true. The decision site
 * reads the stored value directly, so the feature could work until
 * such a save overwrote it.
 *
 * 1.4.0 forced the flag always-on; the user wants the choice to be his.
 * This patch therefore does NOT force the value either way. It only
 * removes the Pro locks around it, without unlocking Pro generally:
 *  1. Settings UI: in the single method that wires the three caller-ID
 *     switches (identified by three constructions of the toggle listener
 *     whose constructor is (SwitchCompat, binding, FragmentCallerSettings,
 *     CallerSettings, int), plus exactly one static ()Z call), that
 *     static ()Z isPro check is replaced with `true`, so this switch
 *     always gets the real toggle listener. The other two switches were
 *     never Pro-locked and are untouched.
 *  2. Read mapping: in the two methods that reference
 *     Keys.MinimizeAfterAnswer and construct CallerSettings, the single
 *     static ()Z isPro check between the key reference and the
 *     constructor is replaced with `true`, so the model carries the
 *     stored choice as-is and the toggle state persists across
 *     re-entering the screen (and saves no longer overwrite it).
 *  3. Decision site: in the single method referencing both
 *     Keys.MinimizeAfterAnswer and MeCallService$CallProgramme.Outgoing,
 *     only the isPro check between those references is replaced with
 *     `true`. The stored-value check stays, so the user's on/off choice
 *     is respected; the outgoing-call exclusion and the close action
 *     itself are untouched, as is closeBehavior (bubble/full-close).
 *  4. Paywall popup: DialogFeaturePro is the "you need to pay" bottom
 *     sheet shown when a free user taps a Pro-locked feature. All six
 *     instantiation sites (caller-ID settings toggle, driving-mode
 *     toggle, deleted names, Me Web, main menu, discover) show it via
 *     the shared BaseBottomDialogLightFragment.m0(dialog, fragment,
 *     params) launcher, and every caller either reverts its switch
 *     before showing it or simply does nothing else; the params callback
 *     only fires from the dialog's own button (analytics + navigate to
 *     the Me Pro screen). So m0 is taught to silently drop
 *     DialogFeaturePro instances: tapping a locked feature now does
 *     nothing instead of popping the paywall. Other bottom dialogs are
 *     unaffected, the features themselves stay locked (Pro is not
 *     unlocked), and the dedicated Me Pro screen the user can navigate
 *     to intentionally (including its BottomDialogFeaturePro) remains.
 */

private const val CALLER_SETTINGS =
    "Lcom/nfo/me/android/domain/models/CallerSettings;"
private const val MINIMIZE_KEY =
    "Lcom/nfo/me/android/domain/models/CallerSettings\$Keys;"
private const val CALL_PROGRAMME =
    "Lcom/nfo/me/android/presentation/calls/MeCallService\$CallProgramme;"
private const val FRAGMENT_CALLER_SETTINGS =
    "Lcom/nfo/me/android/presentation/ui/settings/caller_settings/FragmentCallerSettings;"
private const val SWITCH_COMPAT =
    "Landroidx/appcompat/widget/SwitchCompat;"
private const val BASE_BOTTOM_DIALOG =
    "Lcom/nfo/me/android/presentation/base/BaseBottomDialogLightFragment;"
private const val DIALOG_FEATURE_PRO =
    "Lcom/nfo/me/android/presentation/views/dialogs/DialogFeaturePro;"

private data class MethodId(
    val classType: String,
    val name: String,
    val parameterTypes: List<String>,
    val returnType: String,
)

@Suppress("unused")
val closeCallerIdAfterAnsweringPatch = bytecodePatch(
    name = "Unlock close caller ID after answering",
    description = "Makes the \"close caller-ID window after answering\" settings toggle " +
        "work without Me Pro, so you can turn it on or off yourself; the stored choice " +
        "is respected. Also removes the Pro paywall popup that appears when tapping " +
        "locked features. Pro itself is not unlocked, and the bubble/full-close " +
        "behavior choice is unchanged.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_ME)

    execute {
        // Sanity: the setting we are unlocking must still exist.
        val callerSettings = mutableClassDefBy(CALLER_SETTINGS)
        if (callerSettings.fields.none { it.name == "minimizeAfterAnswer" }) {
            throw IllegalStateException(
                "CallerSettings.minimizeAfterAnswer field not found"
            )
        }

        // 1. Settings UI: force the isPro check that picks this switch's
        // click listener to true, so the real toggle is always installed.
        data class UiCandidate(val method: MethodId, val isProIndex: Int)

        val uiCandidates = mutableListOf<UiCandidate>()
        classDefForEach { classDef ->
            classDef.methods.forEach { method ->
                val instructions = method.implementation?.instructions
                    ?: return@forEach
                var toggleListenerCtors = 0
                val staticBoolIndices = mutableListOf<Int>()
                instructions.forEachIndexed { index, insn ->
                    val ref = (insn as? ReferenceInstruction)?.reference
                        as? MethodReference ?: return@forEachIndexed
                    val params = ref.parameterTypes.map { it.toString() }
                    // Toggle listener ctor:
                    // (SwitchCompat, binding, FragmentCallerSettings,
                    //  CallerSettings, int)
                    if (ref.name == "<init>" && params.size == 5 &&
                        params[0] == SWITCH_COMPAT &&
                        params[2] == FRAGMENT_CALLER_SETTINGS &&
                        params[3] == CALLER_SETTINGS &&
                        params[4] == "I"
                    ) {
                        toggleListenerCtors++
                    }
                    if (insn.opcode == Opcode.INVOKE_STATIC &&
                        params.isEmpty() && ref.returnType == "Z"
                    ) {
                        staticBoolIndices += index
                    }
                }
                if (toggleListenerCtors == 3 && staticBoolIndices.size == 1) {
                    uiCandidates += UiCandidate(
                        MethodId(
                            classDef.type,
                            method.name,
                            method.parameterTypes.map { it.toString() },
                            method.returnType,
                        ),
                        staticBoolIndices.single(),
                    )
                }
            }
        }
        if (uiCandidates.size != 1) {
            throw IllegalStateException(
                "Expected exactly one caller-ID settings UI method, " +
                    "found ${uiCandidates.size}"
            )
        }

        val ui = uiCandidates.single()
        val uiMethod = mutableClassDefBy(ui.method.classType).methods.first {
            it.name == ui.method.name &&
                it.parameterTypes.map { p -> p.toString() } ==
                ui.method.parameterTypes &&
                it.returnType == ui.method.returnType
        }
        val uiInstructions = uiMethod.implementation!!.instructions.toList()
        val uiMoveResult = uiInstructions.getOrNull(ui.isProIndex + 1)
            ?: throw IllegalStateException("UI isPro check without move-result")
        if (uiMoveResult.opcode != Opcode.MOVE_RESULT ||
            uiMoveResult !is OneRegisterInstruction
        ) {
            throw IllegalStateException("UI isPro check not followed by move-result")
        }
        uiMethod.replaceInstruction(
            ui.isProIndex,
            "const/4 v${uiMoveResult.registerA}, 0x1",
        )
        uiMethod.replaceInstruction(ui.isProIndex + 1, "nop")

        // 2. Read mapping: stored value must reach the model as-is.
        // Both combine transforms that build CallerSettings from stored
        // values compute minimizeAfterAnswer = stored && isPro(); without
        // this the toggle reads off on re-entry and the next settings
        // save overwrites the stored true with false.
        data class MappingCandidate(val method: MethodId, val isProIndex: Int)

        val mappingCandidates = mutableListOf<MappingCandidate>()
        classDefForEach { classDef ->
            classDef.methods.forEach { method ->
                val instructions = method.implementation?.instructions?.toList()
                    ?: return@forEach
                var keyIndex = -1
                var ctorIndex = -1
                instructions.forEachIndexed { index, insn ->
                    val ref = (insn as? ReferenceInstruction)?.reference
                        ?: return@forEachIndexed
                    if (ref is FieldReference &&
                        ref.definingClass == MINIMIZE_KEY &&
                        ref.name == "MinimizeAfterAnswer" && keyIndex < 0
                    ) {
                        keyIndex = index
                    }
                    if (ref is MethodReference &&
                        ref.definingClass == CALLER_SETTINGS &&
                        ref.name == "<init>" && ctorIndex < 0
                    ) {
                        ctorIndex = index
                    }
                }
                if (keyIndex < 0 || ctorIndex <= keyIndex) return@forEach
                val isProIndices = mutableListOf<Int>()
                for (index in keyIndex + 1 until ctorIndex) {
                    val insn = instructions[index]
                    if (insn.opcode != Opcode.INVOKE_STATIC) continue
                    val ref = (insn as? ReferenceInstruction)?.reference
                        as? MethodReference ?: continue
                    if (ref.parameterTypes.isEmpty() && ref.returnType == "Z") {
                        isProIndices += index
                    }
                }
                if (isProIndices.size != 1) {
                    throw IllegalStateException(
                        "Expected one isPro check in CallerSettings read " +
                            "mapping ${classDef.type}->${method.name}, " +
                            "found ${isProIndices.size}"
                    )
                }
                mappingCandidates += MappingCandidate(
                    MethodId(
                        classDef.type,
                        method.name,
                        method.parameterTypes.map { it.toString() },
                        method.returnType,
                    ),
                    isProIndices.single(),
                )
            }
        }
        if (mappingCandidates.size != 2) {
            throw IllegalStateException(
                "Expected exactly two CallerSettings read-mapping methods, " +
                    "found ${mappingCandidates.size}"
            )
        }
        mappingCandidates.forEach { candidate ->
            val mappingMethod = mutableClassDefBy(candidate.method.classType)
                .methods.first {
                    it.name == candidate.method.name &&
                        it.parameterTypes.map { p -> p.toString() } ==
                        candidate.method.parameterTypes &&
                        it.returnType == candidate.method.returnType
                }
            val mappingInstructions =
                mappingMethod.implementation!!.instructions.toList()
            val mappingMoveResult =
                mappingInstructions.getOrNull(candidate.isProIndex + 1)
                    ?: throw IllegalStateException(
                        "Read-mapping isPro check without move-result"
                    )
            if (mappingMoveResult.opcode != Opcode.MOVE_RESULT ||
                mappingMoveResult !is OneRegisterInstruction
            ) {
                throw IllegalStateException(
                    "Read-mapping isPro check not followed by move-result"
                )
            }
            mappingMethod.replaceInstruction(
                candidate.isProIndex,
                "const/4 v${mappingMoveResult.registerA}, 0x1",
            )
            mappingMethod.replaceInstruction(candidate.isProIndex + 1, "nop")
        }

        // 3. Decision site: neutralize only the Pro gate; the stored
        // user value keeps deciding.
        val decisionMethods = mutableListOf<MethodId>()
        classDefForEach { classDef ->
            classDef.methods.forEach { method ->
                val instructions = method.implementation?.instructions
                    ?: return@forEach
                var readsMinimizeKey = false
                var readsOutgoing = false
                instructions.forEach { insn ->
                    val ref = (insn as? ReferenceInstruction)?.reference
                        as? FieldReference ?: return@forEach
                    if (ref.definingClass == MINIMIZE_KEY &&
                        ref.name == "MinimizeAfterAnswer"
                    ) {
                        readsMinimizeKey = true
                    }
                    if (ref.definingClass == CALL_PROGRAMME &&
                        ref.name == "Outgoing"
                    ) {
                        readsOutgoing = true
                    }
                }
                if (readsMinimizeKey && readsOutgoing) {
                    decisionMethods += MethodId(
                        classDef.type,
                        method.name,
                        method.parameterTypes.map { it.toString() },
                        method.returnType,
                    )
                }
            }
        }
        if (decisionMethods.size != 1) {
            throw IllegalStateException(
                "Expected exactly one minimize-after-answer decision method, " +
                    "found ${decisionMethods.size}"
            )
        }

        val decision = decisionMethods.single()
        val method = mutableClassDefBy(decision.classType).methods.first {
            it.name == decision.name &&
                it.parameterTypes.map { p -> p.toString() } ==
                decision.parameterTypes &&
                it.returnType == decision.returnType
        }
        val instructions = method.implementation!!.instructions.toList()

        val keyIndex = instructions.indexOfFirst { insn ->
            val ref = (insn as? ReferenceInstruction)?.reference
                as? FieldReference
            ref != null && ref.definingClass == MINIMIZE_KEY &&
                ref.name == "MinimizeAfterAnswer"
        }
        val outgoingIndex = instructions.indexOfFirst { insn ->
            val ref = (insn as? ReferenceInstruction)?.reference
                as? FieldReference
            ref != null && ref.definingClass == CALL_PROGRAMME &&
                ref.name == "Outgoing"
        }
        if (keyIndex < 0 || outgoingIndex <= keyIndex) {
            throw IllegalStateException(
                "MinimizeAfterAnswer/Outgoing references not in expected order"
            )
        }

        // Between the two references: exactly one Boolean.booleanValue()
        // (the stored setting - kept) and exactly one static ()Z (isPro -
        // neutralized).
        var storedValueChecks = 0
        val isProIndices = mutableListOf<Int>()
        for (index in keyIndex + 1 until outgoingIndex) {
            val insn = instructions[index]
            val ref = (insn as? ReferenceInstruction)?.reference
                as? MethodReference ?: continue
            if (insn.opcode == Opcode.INVOKE_VIRTUAL &&
                ref.definingClass == "Ljava/lang/Boolean;" &&
                ref.name == "booleanValue" && ref.returnType == "Z"
            ) {
                storedValueChecks++
            }
            if (insn.opcode == Opcode.INVOKE_STATIC &&
                ref.parameterTypes.isEmpty() && ref.returnType == "Z"
            ) {
                isProIndices += index
            }
        }
        if (storedValueChecks != 1 || isProIndices.size != 1) {
            throw IllegalStateException(
                "Expected one stored-value and one isPro check in decision " +
                    "method, found $storedValueChecks and ${isProIndices.size}"
            )
        }

        val isProIndex = isProIndices.single()
        val moveResult = instructions.getOrNull(isProIndex + 1)
            ?: throw IllegalStateException("Decision isPro check without move-result")
        if (moveResult.opcode != Opcode.MOVE_RESULT ||
            moveResult !is OneRegisterInstruction
        ) {
            throw IllegalStateException(
                "Decision isPro check not followed by move-result"
            )
        }
        method.replaceInstruction(
            isProIndex,
            "const/4 v${moveResult.registerA}, 0x1",
        )
        method.replaceInstruction(isProIndex + 1, "nop")

        // 4. Paywall popup: drop DialogFeaturePro at the shared launcher.
        val dialogFeaturePro = mutableClassDefBy(DIALOG_FEATURE_PRO)
        if (dialogFeaturePro.superclass != BASE_BOTTOM_DIALOG) {
            throw IllegalStateException(
                "DialogFeaturePro no longer extends BaseBottomDialogLightFragment"
            )
        }

        val launchers = mutableClassDefBy(BASE_BOTTOM_DIALOG).methods.filter {
            AccessFlags.STATIC.isSet(it.accessFlags) &&
                it.returnType == "V" &&
                it.parameterTypes.map { p -> p.toString() }.let { params ->
                    params.size == 3 &&
                        params[0] == BASE_BOTTOM_DIALOG &&
                        params[1] == "Landroidx/fragment/app/Fragment;"
                }
        }
        if (launchers.size != 1) {
            throw IllegalStateException(
                "Expected exactly one bottom-dialog launcher, " +
                    "found ${launchers.size}"
            )
        }
        val launcher = launchers.single()
        val launcherImpl = launcher.implementation
            ?: throw IllegalStateException("Bottom-dialog launcher has no body")
        if (launcherImpl.registerCount <= launcher.parameterTypes.size) {
            throw IllegalStateException(
                "Bottom-dialog launcher has no local register for the check"
            )
        }
        launcher.addInstructions(
            0,
            """
                instance-of v0, p0, $DIALOG_FEATURE_PRO
                if-eqz v0, :show_dialog
                return-void
                :show_dialog
            """,
        )
    }
}
