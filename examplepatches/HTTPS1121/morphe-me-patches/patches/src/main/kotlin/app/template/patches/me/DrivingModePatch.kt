package app.template.patches.me

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.COMPATIBILITY_ME
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

/*
 * "Driving Mode" (Settings > Driving mode, plus a Quick Settings tile)
 * is DrivingModeSettings (IsDrivingModeEnabled / IsInDrivingMode /
 * IsAutoDrivingModeEnabled / IsManuallySettingEnabled / templates).
 * Verified in Me 7.22.5, the Pro lock is threefold:
 *
 * 1. Settings toggle: bu0.onCheckedChanged case 5 - turning the switch
 *    on without Pro (uje.r()) reverts it to off and shows the
 *    DialogFeaturePro paywall. The intent is still sent to the
 *    ViewModel (ppe), which has no Pro gate and saves
 *    IsDrivingModeEnabled as-is; the activity-recognition permission
 *    flow after it is not Pro-gated either.
 * 2. QS tile state: DrivingModeTileService.onStartListening forces the
 *    tile to STATE_UNAVAILABLE when !uje.r(), before the collectors
 *    that drive the tile from IsManuallySettingEnabled/IsInDrivingMode.
 * 3. QS tile click while unavailable: e44.invokeSuspend case 0 opens
 *    MainActivity with go_to=go_to_pro when !uje.r(). Clicking an
 *    available tile toggles IsInDrivingMode locally with no Pro check.
 *
 * Read mapping (pte.invokeSuspend) carries the DrivingModeSettings
 * values as-is; its only isPro check belongs to the CallerSettings
 * minimizeAfterAnswer mapping. Driving templates/summary read
 * IsInDrivingMode locally.
 *
 * This patch does not force driving mode on and does not unlock Pro.
 * It replaces each of the three isPro checks above with `true`, so the
 * settings toggle and the QS tile work and persist as the app designed.
 */

private const val FRAGMENT_SETTINGS_DRIVING_MODE =
    "Lcom/nfo/me/android/presentation/ui/settings/driving_mode/" +
        "FragmentSettingsDrivingMode;"
private const val DIALOG_FEATURE_PRO =
    "Lcom/nfo/me/android/presentation/views/dialogs/DialogFeaturePro;"
private const val DRIVING_MODE_TILE_SERVICE =
    "Lcom/nfo/me/android/presentation/ui/main/driving_mode/" +
        "DrivingModeTileService;"
private const val ON_CHECKED_CHANGE_LISTENER =
    "Landroid/widget/CompoundButton\$OnCheckedChangeListener;"

private data class DrivingMethodId(
    val classType: String,
    val name: String,
    val parameterTypes: List<String>,
    val returnType: String,
)

@Suppress("unused")
val unlockDrivingModePatch = bytecodePatch(
    name = "Unlock driving mode",
    description = "Makes Driving Mode work without Me Pro: the Settings toggle stays " +
        "on instead of reverting with a paywall popup, and the Quick Settings tile " +
        "is available and toggles driving mode instead of opening the Pro screen. " +
        "Your on/off choice is saved as the app designed. Pro itself is not unlocked.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_ME)

    execute {
        // Helper: replace the single static ()Z isPro check in a method
        // with `true`, failing loudly on any other shape.
        fun neutralizeSingleIsPro(methodId: DrivingMethodId, what: String) {
            val method = mutableClassDefBy(methodId.classType).methods.first {
                it.name == methodId.name &&
                    it.parameterTypes.map { p -> p.toString() } ==
                    methodId.parameterTypes &&
                    it.returnType == methodId.returnType
            }
            val instructions = method.implementation!!.instructions.toList()
            val staticBoolIndices = instructions.indices.filter { index ->
                val insn = instructions[index]
                if (insn.opcode != Opcode.INVOKE_STATIC) return@filter false
                val ref = (insn as? ReferenceInstruction)?.reference
                    as? MethodReference ?: return@filter false
                ref.parameterTypes.isEmpty() && ref.returnType == "Z"
            }
            if (staticBoolIndices.size != 1) {
                throw IllegalStateException(
                    "Expected exactly one isPro check in $what, " +
                        "found ${staticBoolIndices.size}"
                )
            }
            val isProIndex = staticBoolIndices.single()
            val moveResult = instructions.getOrNull(isProIndex + 1)
                ?: throw IllegalStateException("$what isPro check without move-result")
            if (moveResult.opcode != Opcode.MOVE_RESULT ||
                moveResult !is OneRegisterInstruction
            ) {
                throw IllegalStateException(
                    "$what isPro check not followed by move-result"
                )
            }
            method.replaceInstruction(
                isProIndex,
                "const/4 v${moveResult.registerA}, 0x1",
            )
            method.replaceInstruction(isProIndex + 1, "nop")
        }

        // 1. Settings toggle listener: the OnCheckedChangeListener that
        // references both the driving-mode settings fragment and the
        // paywall dialog.
        val toggleCandidates = mutableListOf<DrivingMethodId>()
        classDefForEach { classDef ->
            if (ON_CHECKED_CHANGE_LISTENER !in classDef.interfaces) {
                return@classDefForEach
            }
            classDef.methods.forEach { method ->
                if (method.name != "onCheckedChanged") return@forEach
                val instructions = method.implementation?.instructions
                    ?: return@forEach
                var refsFragment = false
                var refsPaywall = false
                instructions.forEach { insn ->
                    val ref = (insn as? ReferenceInstruction)?.reference
                        ?: return@forEach
                    val text = ref.toString()
                    if (text.contains(FRAGMENT_SETTINGS_DRIVING_MODE)) {
                        refsFragment = true
                    }
                    if (text.contains(DIALOG_FEATURE_PRO)) {
                        refsPaywall = true
                    }
                }
                if (refsFragment && refsPaywall) {
                    toggleCandidates += DrivingMethodId(
                        classDef.type,
                        method.name,
                        method.parameterTypes.map { it.toString() },
                        method.returnType,
                    )
                }
            }
        }
        if (toggleCandidates.size != 1) {
            throw IllegalStateException(
                "Expected exactly one driving-mode toggle listener, " +
                    "found ${toggleCandidates.size}"
            )
        }
        neutralizeSingleIsPro(
            toggleCandidates.single(),
            "driving-mode settings toggle listener",
        )

        // 2. QS tile state: don't force STATE_UNAVAILABLE without Pro.
        val tileService = mutableClassDefBy(DRIVING_MODE_TILE_SERVICE)
        val onStartListening = tileService.methods.firstOrNull {
            it.name == "onStartListening" && it.parameterTypes.isEmpty()
        } ?: throw IllegalStateException(
            "DrivingModeTileService.onStartListening not found"
        )
        neutralizeSingleIsPro(
            DrivingMethodId(
                DRIVING_MODE_TILE_SERVICE,
                onStartListening.name,
                emptyList(),
                onStartListening.returnType,
            ),
            "DrivingModeTileService.onStartListening",
        )

        // 3. QS tile click while unavailable: don't route to Pro screen.
        // The coroutine class holding the tile service whose
        // invokeSuspend mentions "go_to_pro".
        val tileClickCandidates = mutableListOf<DrivingMethodId>()
        classDefForEach { classDef ->
            if (classDef.fields.none { it.type == DRIVING_MODE_TILE_SERVICE }) {
                return@classDefForEach
            }
            classDef.methods.forEach { method ->
                if (method.name != "invokeSuspend") return@forEach
                val instructions = method.implementation?.instructions
                    ?: return@forEach
                val mentionsGoToPro = instructions.any { insn ->
                    val ref = (insn as? ReferenceInstruction)?.reference
                        as? StringReference
                    ref?.string == "go_to_pro"
                }
                if (mentionsGoToPro) {
                    tileClickCandidates += DrivingMethodId(
                        classDef.type,
                        method.name,
                        method.parameterTypes.map { it.toString() },
                        method.returnType,
                    )
                }
            }
        }
        if (tileClickCandidates.size != 1) {
            throw IllegalStateException(
                "Expected exactly one driving-mode tile click coroutine, " +
                    "found ${tileClickCandidates.size}"
            )
        }
        neutralizeSingleIsPro(
            tileClickCandidates.single(),
            "driving-mode tile click coroutine",
        )
    }
}
