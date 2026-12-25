package app.template.patches.me

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.COMPATIBILITY_ME
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

/*
 * "Spam Shield" (AutoShield, Settings > Block) blocks spam calls before
 * the phone rings, via MeAppCallScreeningService. Levels: Off /
 * Confirmed spam only / Aggressive (CallerSettings$AutoShieldLevel,
 * stored as CallerSettings$Keys.AutoShieldEnabled + AutoShieldLevel).
 * Verified in Me 7.22.5, the Pro lock is threefold:
 *
 * 1. Turning it on: picking a level while Off opens DialogAutoShieldLevel
 *    with Params(level, isPro, onTurnOn, onGetPro) (pf3 in 7.22.5, built
 *    in hz5.invoke case 0 from BlockingSettings.isPro). Without Pro the
 *    dialog offers "get Pro" instead of turning on; onGetPro stashes the
 *    level in FragmentSettingsBlock.m ("level_awaiting_pro") and navigates
 *    to the Me Pro screen. Changing level while already on, and turning
 *    Off, are not gated. The call-screening role check that follows
 *    (FragmentSettingsBlock.I0 -> t77.t/u, role request dialog) has no
 *    Pro gate.
 * 2. Purchase return: FragmentSettingsBlock.onResume applies a stashed
 *    awaiting level only if uje.r() (isPro) || uje.n().
 * 3. Pro-end watcher: autoShieldProWatcher -> g80 ->
 *    ApplyAutoShieldProAccessUseCase.b(isPro). If !isPro and the shield
 *    is enabled it writes AutoShieldProEnded=true and
 *    AutoShieldEnabled=false and returns the level, which the watcher
 *    turns into a "shield turned off" notification. If isPro and
 *    AutoShieldProEnded is stored, it clears that flag. Otherwise no-op.
 *
 * The decision site itself (MeAppCallScreeningService.onScreenCall ->
 * f97.a) does NOT check isPro; it trusts the stored enabled flag/level
 * and the remote-config AutoShieldRemoteEnabled kill switch (left
 * untouched). Read mappings carry AutoShieldEnabled/AutoShieldLevel
 * as-is (no stored && isPro gate like minimizeAfterAnswer had), and
 * BlockingSettings.autoShieldEnabled comes straight from the model.
 * The spam verdict itself comes from the server
 * (GET contacts/spam-verdict/); whether the server checks Pro
 * entitlement there cannot be seen from the client.
 *
 * This patch does not force the shield on and does not unlock Pro. It:
 *  1. Forces Params.isPro=true in the dialog params constructor
 *     (identified structurally: fields (AutoShieldCardLevel, Z, X, X)
 *     and a toString mentioning "isPro="), so the dialog always offers
 *     the real turn-on path. The level choice is then saved by the
 *     app's own use cases and persists.
 *  2. In FragmentSettingsBlock.onResume, replaces the first static ()Z
 *     check (uje.r(), isPro) with `true`, so a stashed awaiting level
 *     is applied on return regardless of Pro.
 *  3. In ApplyAutoShieldProAccessUseCase's (Z, Continuation) method,
 *     forces the isPro parameter to true, so the watcher can never
 *     auto-disable the shield or set AutoShieldProEnded; a previously
 *     stored ProEnded flag is cleared by the app's own clear path.
 */

private const val AUTO_SHIELD_CARD_LEVEL =
    "Lcom/nfo/me/android/presentation/ui/settings/block/card/AutoShieldCardLevel;"
private const val FRAGMENT_SETTINGS_BLOCK =
    "Lcom/nfo/me/android/presentation/ui/settings/block/FragmentSettingsBlock;"
private const val APPLY_AUTO_SHIELD_PRO_ACCESS =
    "Lcom/nfo/me/android/domain/use_cases/settings_caller/" +
        "ApplyAutoShieldProAccessUseCase;"
private const val CALLER_SETTINGS_KEYS =
    "Lcom/nfo/me/android/domain/models/CallerSettings\$Keys;"
private const val CALL_SCREENING_SERVICE =
    "Lcom/nfo/me/android/subcomponents/receivers/MeAppCallScreeningService;"

@Suppress("unused")
val unlockSpamShieldPatch = bytecodePatch(
    name = "Unlock spam shield",
    description = "Makes the Spam Shield (AutoShield) level picker in Settings > Block " +
        "work without Me Pro: pick Off, Confirmed spam only, or Aggressive yourself; " +
        "the choice is saved and the shield is never auto-disabled for not having Pro. " +
        "Pro itself is not unlocked. Note the spam verdict comes from Me's server, " +
        "so blocking depends on the server answering for your account.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_ME)

    execute {
        // Sanity: decision service must still exist.
        mutableClassDefBy(CALL_SCREENING_SERVICE)

        // 1. Dialog params: force isPro=true so turn-on is offered.
        val paramsCandidates = mutableListOf<String>()
        classDefForEach { classDef ->
            val fieldTypes = classDef.fields.map { it.type }
            if (fieldTypes.size != 4 ||
                fieldTypes[0] != AUTO_SHIELD_CARD_LEVEL ||
                fieldTypes[1] != "Z" ||
                fieldTypes[2] != fieldTypes[3]
            ) {
                return@classDefForEach
            }
            val mentionsIsPro = classDef.methods.any { method ->
                method.implementation?.instructions?.any { insn ->
                    val ref = (insn as? ReferenceInstruction)?.reference
                        as? StringReference
                    ref?.string?.contains("isPro=") == true
                } == true
            }
            if (mentionsIsPro) paramsCandidates += classDef.type
        }
        if (paramsCandidates.size != 1) {
            throw IllegalStateException(
                "Expected exactly one AutoShield dialog params class, " +
                    "found ${paramsCandidates.size}"
            )
        }
        val paramsClass = mutableClassDefBy(paramsCandidates.single())
        val paramsCtor = paramsClass.methods.firstOrNull {
            it.name == "<init>" &&
                it.parameterTypes.map { p -> p.toString() }.let { params ->
                    params.size == 4 &&
                        params[0] == AUTO_SHIELD_CARD_LEVEL &&
                        params[1] == "Z" &&
                        params[2] == params[3]
                }
        } ?: throw IllegalStateException("AutoShield dialog params ctor not found")
        // p0 = this, p1 = level, p2 = isPro.
        paramsCtor.addInstructions(0, "const/4 p2, 0x1")

        // 2. Purchase return: apply stashed level without Pro.
        val fragment = mutableClassDefBy(FRAGMENT_SETTINGS_BLOCK)
        val mentionsAwaiting = fragment.methods.any { method ->
            method.implementation?.instructions?.any { insn ->
                val ref = (insn as? ReferenceInstruction)?.reference
                    as? StringReference
                ref?.string == "level_awaiting_pro"
            } == true
        }
        if (!mentionsAwaiting) {
            throw IllegalStateException(
                "FragmentSettingsBlock no longer stashes level_awaiting_pro"
            )
        }
        val onResume = fragment.methods.firstOrNull {
            it.name == "onResume" && it.parameterTypes.isEmpty()
        } ?: throw IllegalStateException("FragmentSettingsBlock.onResume not found")
        val resumeInstructions = onResume.implementation!!.instructions.toList()
        val staticBoolIndices = resumeInstructions.indices.filter { index ->
            val insn = resumeInstructions[index]
            if (insn.opcode != Opcode.INVOKE_STATIC) return@filter false
            val ref = (insn as? ReferenceInstruction)?.reference
                as? MethodReference ?: return@filter false
            ref.parameterTypes.isEmpty() && ref.returnType == "Z"
        }
        if (staticBoolIndices.size != 2) {
            throw IllegalStateException(
                "Expected two static ()Z checks in FragmentSettingsBlock." +
                    "onResume (isPro, then uje.n), found ${staticBoolIndices.size}"
            )
        }
        val isProIndex = staticBoolIndices.first()
        val moveResult = resumeInstructions.getOrNull(isProIndex + 1)
            ?: throw IllegalStateException("onResume isPro check without move-result")
        if (moveResult.opcode != Opcode.MOVE_RESULT ||
            moveResult !is OneRegisterInstruction
        ) {
            throw IllegalStateException(
                "onResume isPro check not followed by move-result"
            )
        }
        onResume.replaceInstruction(
            isProIndex,
            "const/4 v${moveResult.registerA}, 0x1",
        )
        onResume.replaceInstruction(isProIndex + 1, "nop")

        // 3. Watcher: never auto-disable. Force isPro=true inside the
        // AutoShield-only access use case; the stored ProEnded flag, if
        // any, is cleared by the app's own clear path.
        val applyUseCase = mutableClassDefBy(APPLY_AUTO_SHIELD_PRO_ACCESS)
        val applyMethod = applyUseCase.methods.firstOrNull {
            it.parameterTypes.map { p -> p.toString() } == listOf(
                "Z",
                "Lkotlin/coroutines/Continuation;",
            ) && it.returnType == "Ljava/lang/Object;"
        } ?: throw IllegalStateException(
            "ApplyAutoShieldProAccessUseCase (Z, Continuation) method not found"
        )
        val referencedKeys = applyMethod.implementation!!.instructions
            .mapNotNull { insn ->
                (insn as? ReferenceInstruction)?.reference as? FieldReference
            }
            .filter { it.definingClass == CALLER_SETTINGS_KEYS }
            .map { it.name }
            .toSet()
        if (!referencedKeys.containsAll(
                listOf("AutoShieldProEnded", "AutoShieldEnabled")
            )
        ) {
            throw IllegalStateException(
                "ApplyAutoShieldProAccessUseCase no longer writes " +
                    "AutoShieldProEnded/AutoShieldEnabled: $referencedKeys"
            )
        }
        // p0 = this, p1 = isPro.
        applyMethod.addInstructions(0, "const/4 p1, 0x1")
    }
}
