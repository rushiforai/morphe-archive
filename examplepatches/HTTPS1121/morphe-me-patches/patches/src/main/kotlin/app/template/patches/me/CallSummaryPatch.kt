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
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

/*
 * "Call summary > Call summary display preferences > Calls from unknown
 * numbers" is CallerSettings.summaryUnknownCallsDisabled
 * (CallerSettings$Keys.SummaryUnknownCallsDisabled, constructor parameter
 * p7, getter p() in 7.22.5). The switch is checked = show summary, i.e.
 * checked = !summaryUnknownCallsDisabled effectively. Turning it OFF is
 * locked behind Me Pro. Verified in Me 7.22.5:
 *
 * Settings UI binding (pi1.invoke case 3, FragmentSettingsSummary):
 *   disabledEffective = settings.p() &&
 *       (isPro() || !duePassed(properties.SummaryUnknownCallsDisabledDue))
 *   unknownSwitch.setChecked(!disabledEffective)
 *   contactsSwitch.setChecked(!settings.o())   // summaryKnown, untouched
 * The same binding shape exists in the caller-profile dialog (re3).
 *
 * Toggle handlers (a26.invoke case 2 for FragmentSettingsSummary, and
 * ck3.invoke case 3 for DialogDeleteCaller - the two places this switch
 * exists): turning the switch ON, or OFF as a Pro user, sends the real
 * toggle event (gve / n73) to the view model. Turning it OFF as a free
 * user instead reverts the switch to checked and shows
 * DialogDisableSummaryCall via BaseBottomDialogLightFragment.m0 - a
 * dedicated paywall ("go Pro" / "disable for 7 days" callbacks), NOT
 * DialogFeaturePro, which is why suppressing DialogFeaturePro in the
 * close-after-answer patch did not stop this banner. Choosing
 * "disable for 7 days" sends the same toggle event as Pro.
 * A third dialog, DialogDisableSummaryCallPro, is shown after returning
 * from the Pro screen with a pending disable (a26 case 0, re3): the
 * disable event is sent before it is shown and its params callback is
 * empty.
 *
 * View models (jve.n gve / q73.n n73): write
 * SummaryUnknownCallsDisabledDue = now + 7 days, then copy() the settings
 * with summaryUnknownCallsDisabled = !enabled (mask 32703) and save via
 * PatchCallerSettingsUseCase, which persists p() as-is, both ways, with
 * no Pro check.
 *
 * Read mapping (pte.g / pte.invokeSuspend): summaryKnownCallsDisabled and
 * summaryUnknownCallsDisabled are carried from the stored values as-is
 * (unlike minimizeAfterAnswer, there is no stored && isPro() gate), so
 * no read-mapping change is needed.
 *
 * Decision sites (post-call summary launcher pk4/ag1,
 * WillShowCallSummaryUseCase, plus the two UI bindings above): all read
 * SummaryUnknownCallsDisabledDue and call duePassed(ServerFormatDate);
 * the disabled state is effective only while isPro() or the due date has
 * not passed, so a free user's disable silently expires after 7 days.
 *
 * Up to 1.5.1 this patch forced p7 = true in the CallerSettings
 * constructor. On a real phone that backfired: with the due check
 * neutralized the binding computed checked = false and setChecked(false)
 * fired the still-locked toggle handler, which reverted the switch to
 * checked and popped DialogDisableSummaryCall - the user could not turn
 * the summary off and only got the 7-day offer. The user wants the
 * choice to be his, so this patch no longer forces the value either
 * way. It only removes the Pro locks around it, without unlocking Pro:
 *  1. Toggle handlers: in the two methods that construct
 *     DialogDisableSummaryCall (identified by that type reference plus
 *     exactly one static ()Z call), that isPro check is replaced with
 *     `true`, so turning the switch off always sends the real toggle
 *     event and saves, with no banner and no revert.
 *  2. Expiry: in every method that reads SummaryUnknownCallsDisabledDue
 *     and calls duePassed(ServerFormatDate): Boolean (identified by the
 *     ServerFormatDate value class, found by its unique toString prefix
 *     "ServerFormatDate(value="), that call is replaced with `false`
 *     ("due date has not passed"), so a disable never expires after
 *     7 days and the UI binding shows the stored choice as-is. Only the
 *     unknown-numbers due property is touched; the contacts due
 *     property and summaryKnownCallsDisabled are untouched.
 *  3. Paywall dialogs: BaseBottomDialogLightFragment.m0 silently drops
 *     DialogDisableSummaryCall and DialogDisableSummaryCallPro. After
 *     step 1 the first is unreachable from the toggles; its callbacks
 *     only fire from the dialog's own buttons. The second is shown only
 *     after the disable event was already sent, with an empty callback.
 *     Other bottom dialogs are unaffected and Pro is not unlocked.
 *
 * Initial state: the switch shows the stored value. If a forced save
 * from <=1.5.1 already persisted summaryUnknownCallsDisabled = true, the
 * switch starts off (summary disabled) and the user can turn it back
 * on; otherwise he turns it off once and it stays off.
 */

private const val PROPERTIES =
    "Lcom/nfo/me/android/data/repositories/shared_preferences/PropertiesStorage\$Properties;"
private const val CALLER_SETTINGS =
    "Lcom/nfo/me/android/domain/models/CallerSettings;"
private const val BASE_BOTTOM_DIALOG =
    "Lcom/nfo/me/android/presentation/base/BaseBottomDialogLightFragment;"
private const val DIALOG_DISABLE_SUMMARY =
    "Lcom/nfo/me/android/presentation/ui/settings/summary/DialogDisableSummaryCall;"
private const val DIALOG_DISABLE_SUMMARY_PRO =
    "Lcom/nfo/me/android/presentation/ui/settings/summary/DialogDisableSummaryCallPro;"

private data class SummaryMethodId(
    val classType: String,
    val name: String,
    val parameterTypes: List<String>,
    val returnType: String,
)

@Suppress("unused")
val disableUnknownCallSummaryPatch = bytecodePatch(
    name = "Unlock unknown call summary toggle",
    description = "Makes the \"calls from unknown numbers\" call-summary settings " +
        "toggle work without Me Pro, so you can turn the post-call summary for " +
        "numbers that are not saved contacts on or off yourself; the choice is " +
        "respected and does not expire after 7 days, and the paywall banner for " +
        "this toggle is removed. Call summary for contacts is unchanged and " +
        "Pro itself is not unlocked.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_ME)

    execute {
        // Sanity: the setting we are unlocking must still exist. The
        // constructor parameter p7 is deliberately NOT forced anymore.
        val callerSettings = mutableClassDefBy(CALLER_SETTINGS)
        if (callerSettings.fields.none { it.name == "summaryUnknownCallsDisabled" }) {
            throw IllegalStateException(
                "CallerSettings.summaryUnknownCallsDisabled field not found"
            )
        }

        // 1. Toggle handlers: force the isPro check that decides between
        // the real toggle event and DialogDisableSummaryCall to true.
        data class HandlerCandidate(
            val method: SummaryMethodId,
            val isProIndex: Int,
        )

        val handlerCandidates = mutableListOf<HandlerCandidate>()
        classDefForEach { classDef ->
            classDef.methods.forEach { method ->
                val instructions = method.implementation?.instructions?.toList()
                    ?: return@forEach
                var constructsDialog = false
                val staticBoolIndices = mutableListOf<Int>()
                instructions.forEachIndexed { index, insn ->
                    val ref = (insn as? ReferenceInstruction)?.reference
                        ?: return@forEachIndexed
                    if (insn.opcode == Opcode.NEW_INSTANCE &&
                        ref is TypeReference && ref.type == DIALOG_DISABLE_SUMMARY
                    ) {
                        constructsDialog = true
                    }
                    if (ref is MethodReference &&
                        ref.definingClass == DIALOG_DISABLE_SUMMARY &&
                        ref.name == "<init>"
                    ) {
                        constructsDialog = true
                    }
                    if (insn.opcode == Opcode.INVOKE_STATIC && ref is MethodReference &&
                        ref.parameterTypes.isEmpty() && ref.returnType == "Z"
                    ) {
                        staticBoolIndices += index
                    }
                }
                if (!constructsDialog) return@forEach
                if (staticBoolIndices.size != 1) {
                    throw IllegalStateException(
                        "Expected one isPro check in summary toggle handler " +
                            "${classDef.type}->${method.name}, " +
                            "found ${staticBoolIndices.size}"
                    )
                }
                handlerCandidates += HandlerCandidate(
                    SummaryMethodId(
                        classDef.type,
                        method.name,
                        method.parameterTypes.map { it.toString() },
                        method.returnType,
                    ),
                    staticBoolIndices.single(),
                )
            }
        }
        if (handlerCandidates.size != 2) {
            throw IllegalStateException(
                "Expected exactly two unknown-summary toggle handlers, " +
                    "found ${handlerCandidates.size}"
            )
        }
        handlerCandidates.forEach { candidate ->
            val handlerMethod = mutableClassDefBy(candidate.method.classType)
                .methods.first {
                    it.name == candidate.method.name &&
                        it.parameterTypes.map { p -> p.toString() } ==
                        candidate.method.parameterTypes &&
                        it.returnType == candidate.method.returnType
                }
            val handlerInstructions =
                handlerMethod.implementation!!.instructions.toList()
            val moveResult = handlerInstructions.getOrNull(candidate.isProIndex + 1)
                ?: throw IllegalStateException(
                    "Summary toggle isPro check without move-result"
                )
            if (moveResult.opcode != Opcode.MOVE_RESULT ||
                moveResult !is OneRegisterInstruction
            ) {
                throw IllegalStateException(
                    "Summary toggle isPro check not followed by move-result"
                )
            }
            handlerMethod.replaceInstruction(
                candidate.isProIndex,
                "const/4 v${moveResult.registerA}, 0x1",
            )
            handlerMethod.replaceInstruction(candidate.isProIndex + 1, "nop")
        }

        // 2. Neutralize the 7-day expiry of the disabled state.
        // Find the ServerFormatDate value class by its unique toString prefix.
        val serverDateTypes = mutableListOf<String>()
        classDefForEach { classDef ->
            val isServerDate = classDef.methods.any { method ->
                method.implementation?.instructions?.any { insn ->
                    val ref = (insn as? ReferenceInstruction)?.reference as? StringReference
                    ref?.string == "ServerFormatDate(value="
                } == true
            }
            if (isServerDate) serverDateTypes += classDef.type
        }
        if (serverDateTypes.size != 1) {
            throw IllegalStateException(
                "Expected exactly one ServerFormatDate class, found ${serverDateTypes.size}"
            )
        }
        val serverDateType = serverDateTypes.single()

        // Decision/binding methods: read SummaryUnknownCallsDisabledDue and
        // call duePassed(ServerFormatDate): Boolean (obfuscated static).
        val decisionMethods = mutableListOf<SummaryMethodId>()
        classDefForEach { classDef ->
            classDef.methods.forEach { method ->
                val instructions = method.implementation?.instructions ?: return@forEach
                val readsUnknownDue = instructions.any { insn ->
                    val ref = (insn as? ReferenceInstruction)?.reference as? FieldReference
                    ref != null && ref.definingClass == PROPERTIES &&
                        ref.name == "SummaryUnknownCallsDisabledDue"
                }
                val callsDueCheck = instructions.any { insn ->
                    if (insn.opcode != Opcode.INVOKE_STATIC) return@any false
                    val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
                    ref != null && ref.returnType == "Z" &&
                        ref.parameterTypes.map { it.toString() } == listOf(serverDateType)
                }
                if (readsUnknownDue && callsDueCheck) {
                    decisionMethods += SummaryMethodId(
                        classDef.type,
                        method.name,
                        method.parameterTypes.map { it.toString() },
                        method.returnType,
                    )
                }
            }
        }
        if (decisionMethods.isEmpty()) {
            throw IllegalStateException(
                "Call summary decision methods (SummaryUnknownCallsDisabledDue) not found"
            )
        }

        var replaced = 0
        decisionMethods.forEach { decision ->
            val method = mutableClassDefBy(decision.classType).methods.first {
                it.name == decision.name &&
                    it.parameterTypes.map { p -> p.toString() } == decision.parameterTypes &&
                    it.returnType == decision.returnType
            }
            val instructions = method.implementation!!.instructions.toList()
            // Replace from last to first so indices stay valid.
            instructions.indices.reversed().forEach { index ->
                val insn = instructions[index]
                if (insn.opcode != Opcode.INVOKE_STATIC) return@forEach
                val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
                    ?: return@forEach
                if (ref.returnType != "Z" ||
                    ref.parameterTypes.map { it.toString() } != listOf(serverDateType)
                ) {
                    return@forEach
                }
                val moveResult = instructions.getOrNull(index + 1)
                    ?: throw IllegalStateException("Due-date check without move-result")
                if (moveResult.opcode != Opcode.MOVE_RESULT ||
                    moveResult !is OneRegisterInstruction
                ) {
                    throw IllegalStateException("Due-date check not followed by move-result")
                }
                // duePassed(...) -> false: the disabled state never expires.
                method.replaceInstruction(index, "const/4 v${moveResult.registerA}, 0x0")
                method.replaceInstruction(index + 1, "nop")
                replaced++
            }
        }
        if (replaced == 0) {
            throw IllegalStateException("No due-date check calls were replaced")
        }

        // 3. Paywall dialogs: drop both disable-summary dialogs at the
        // shared launcher (same launcher the close-after-answer patch
        // teaches to drop DialogFeaturePro; insertion order is irrelevant).
        listOf(DIALOG_DISABLE_SUMMARY, DIALOG_DISABLE_SUMMARY_PRO).forEach { dialog ->
            if (mutableClassDefBy(dialog).superclass != BASE_BOTTOM_DIALOG) {
                throw IllegalStateException(
                    "$dialog no longer extends BaseBottomDialogLightFragment"
                )
            }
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
                instance-of v0, p0, $DIALOG_DISABLE_SUMMARY
                if-nez v0, :drop_dialog
                instance-of v0, p0, $DIALOG_DISABLE_SUMMARY_PRO
                if-eqz v0, :show_dialog
                :drop_dialog
                return-void
                :show_dialog
            """,
        )
    }
}
