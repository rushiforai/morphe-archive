/*
 * KazeXor Chess X0R — Original Board, Gameplay, Accessibility & Fair-Play Patches (GPL-3.0).
 */
package app.zaxor.patches.chess.x0r

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.chess.arrows.arrowsCorePatch
import app.zaxor.patches.chess.gamereview.gameReviewPatch
import app.zaxor.patches.chess.misc.settings.settingsPatch
import app.zaxor.patches.chess.shared.Constants
import app.zaxor.patches.chess.shared.markFeaturePatched
import app.zaxor.patches.chess.stockfish.boardPositionHookPatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val X0R = "${Constants.EXTENSION_PACKAGE}/x0r"
private const val ZEN_MODE = "$X0R/ZenMode;"
private const val DOUBLE_BACK = "$X0R/DoubleBackExit;"
private const val AUDIO_HAPTICS = "$X0R/AudioHapticsControl;"

private const val PLAYER_STATUS_VIEW = "Lcom/chess/features/playerstatus/views/PlayerStatusView;"
private const val HAPTICS_PLAYER = "Lcom/chess/soundandhaptics/impl/haptics/HapticsPlayer;"

internal fun MutableMethod.hasFreeLocal(): Boolean {
    val impl = implementation ?: return false
    var paramRegs = if (AccessFlags.STATIC.isSet(accessFlags)) 0 else 1
    for (p in parameterTypes) {
        val desc = p.toString()
        paramRegs += if (desc == "J" || desc == "D") 2 else 1
    }
    return impl.registerCount - paramRegs >= 1
}

@Suppress("unused")
val zenModePatch = patch(
    name = "Zen / Focus mode",
    description = "Hides opponent rating, trophies/leagues, and chat bubbles during matches so you focus purely on the board.",
) {
    compatibleWith(Constants.COMPATIBILITY)
    dependsOn(settingsPatch)

    execute {
        markFeaturePatched("zenModePatched")

        var hooked = 0
        mutableClassDefByOrNull(PLAYER_STATUS_VIEW)?.let { cls ->
            cls.methods.firstOrNull {
                !AccessFlags.STATIC.isSet(it.accessFlags) &&
                    it.name == "setRatingRangeString" &&
                    it.parameterTypes.size == 1 &&
                    it.parameterTypes[0].toString() == "Ljava/lang/String;" &&
                    it.implementation != null
            }?.apply {
                addInstructions(
                    0,
                    """
                        invoke-static/range { p1 .. p1 }, $ZEN_MODE->filterRatingRange(Ljava/lang/String;)Ljava/lang/String;
                        move-result-object p1
                    """,
                )
                hooked++
            }
            // Hook player/chat/league update methods right before RETURN_VOID so Zen visibility re-applies cleanly
            val hookTargets = cls.methods.filter { m ->
                m.returnType == "V" && m.implementation != null && (
                    m.name == "onFinishInflate" ||
                        (m.parameterTypes.size == 2 && m.parameterTypes[0].toString() == "Lcom/chess/entities/UserInfo;") ||
                        (m.parameterTypes.size == 2 && m.parameterTypes[0].toString() == "Lcom/chess/chat/sharedviews/a;") ||
                        (m.parameterTypes.size == 1 && m.parameterTypes[0].toString() == "Lcom/chess/entities/LeagueInfo;")
                    )
            }
            hookTargets.forEach { method ->
                method.instructions.withIndex()
                    .filter { it.value.opcode == Opcode.RETURN_VOID }
                    .map { it.index }
                    .reversed()
                    .forEach { idx ->
                        method.addInstructions(
                            idx,
                            "invoke-static/range { p0 .. p0 }, $ZEN_MODE->applyToPlayerStatus(Landroid/view/View;)V",
                        )
                        hooked++
                    }
            }
        }
        if (hooked == 0) throw PatchException("ZenMode: failed to hook PlayerStatusView")
    }
}

@Suppress("unused")
val doubleBackExitPatch = patch(
    name = "Double-back exit guard",
    description = "Requires pressing Back twice within 2 seconds on Home and live games to prevent accidental exits.",
) {
    compatibleWith(Constants.COMPATIBILITY)
    dependsOn(settingsPatch)

    execute {
        markFeaturePatched("doubleBackExitPatched")

        var hookedDispatch = 0
        var hookedFallback = 0

        // Hook androidx.activity.ComponentActivity & its unified NavigationEventInput dispatch method structurally:
        // 1) Resolve the no-arg void dispatch method called by ComponentActivity.onBackPressed() (handles BOTH
        //    legacy Android 9–12 Back AND Android 13–16 OnBackInvokedCallback on live/daily games!).
        // 2) Hook ComponentActivity's static super.onBackPressed() fallback lambda so HomeActivity is guarded
        //    ONLY at root tab, preserving normal More -> Home tab Back navigation.
        val componentActivity = mutableClassDefBy("Landroidx/activity/ComponentActivity;")

        val onBackPressed = componentActivity.methods.firstOrNull {
            !AccessFlags.STATIC.isSet(it.accessFlags) &&
                it.name == "onBackPressed" &&
                it.parameterTypes.isEmpty() &&
                it.implementation != null
        } ?: throw PatchException("DoubleBackExit: ComponentActivity.onBackPressed() not found")

        // Follow ComponentActivity.onBackPressed() -> invoke-virtual <NavigationEventInput>.dispatch()V
        val dispatchRef = onBackPressed.implementation!!.instructions.firstNotNullOfOrNull { insn ->
            if (insn.opcode != Opcode.INVOKE_VIRTUAL) return@firstNotNullOfOrNull null
            val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: return@firstNotNullOfOrNull null
            if (ref.parameterTypes.isEmpty() && ref.returnType == "V" && ref.definingClass != componentActivity.type) ref else null
        }
        if (dispatchRef != null) {
            mutableClassDefByOrNull(dispatchRef.definingClass)?.methods?.firstOrNull {
                !AccessFlags.STATIC.isSet(it.accessFlags) &&
                    it.name == dispatchRef.name &&
                    it.parameterTypes.isEmpty() &&
                    it.returnType == "V" &&
                    it.hasFreeLocal()
            }?.apply {
                addInstructionsWithLabels(
                    0,
                    """
                        invoke-static { }, ${Constants.UTILS}->resumedActivity()Landroid/app/Activity;
                        move-result-object v0
                        invoke-static { v0 }, $DOUBLE_BACK->shouldInterceptImmediate(Landroid/app/Activity;)Z
                        move-result v0
                        if-eqz v0, :proceed_dispatch_back
                        return-void
                    """,
                    ExternalLabel("proceed_dispatch_back", getInstruction(0)),
                )
                hookedDispatch++
            }
        }
        // Fallback: if older AndroidX inlines directly inside ComponentActivity.onBackPressed()
        if (hookedDispatch == 0 && onBackPressed.hasFreeLocal()) {
            onBackPressed.addInstructionsWithLabels(
                0,
                """
                    invoke-static/range { p0 .. p0 }, $DOUBLE_BACK->shouldInterceptImmediate(Landroid/app/Activity;)Z
                    move-result v0
                    if-eqz v0, :proceed_immediate_back
                    return-void
                """,
                ExternalLabel("proceed_immediate_back", onBackPressed.getInstruction(0)),
            )
            hookedDispatch++
        }

        // Structurally locate ComponentActivity's fallback super.onBackPressed() lambda (must have >=1 local register)
        componentActivity.methods.firstOrNull { m ->
            val impl = m.implementation ?: return@firstOrNull false
            AccessFlags.STATIC.isSet(m.accessFlags) &&
                m.returnType == "V" &&
                m.parameterTypes.size == 1 &&
                m.parameterTypes[0].toString() == "Landroidx/activity/ComponentActivity;" &&
                m.hasFreeLocal() &&
                impl.instructions.any { insn ->
                    insn.opcode == Opcode.INVOKE_SUPER &&
                        ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.name == "onBackPressed"
                }
        }?.apply {
            addInstructionsWithLabels(
                0,
                """
                    invoke-static/range { p0 .. p0 }, $DOUBLE_BACK->shouldInterceptFallback(Landroid/app/Activity;)Z
                    move-result v0
                    if-eqz v0, :proceed_fallback_back
                    return-void
                """,
                ExternalLabel("proceed_fallback_back", getInstruction(0)),
            )
            hookedFallback++
        }

        if (hookedDispatch == 0 || hookedFallback == 0) {
            throw PatchException(
                "DoubleBackExit: expected both back-dispatch hook ($hookedDispatch) and fallback super.onBackPressed lambda ($hookedFallback)",
            )
        }
    }
}

@Suppress("unused")
val audioControlPatch = patch(
    name = "Audio volume & quiet study mode",
    description = "Independent software volume control (0%–100%) for chess move sounds without changing system or music volume.",
) {
    compatibleWith(Constants.COMPATIBILITY)
    dependsOn(settingsPatch)

    execute {
        markFeaturePatched("audioControlPatched")

        val expectedParams = listOf("I", "F", "F", "I", "I", "F")
        // Structurally scan every class under com/chess/soundandhaptics/ for SoundPool.play(I,F,F,I,I,F)I
        val targetTypes = mutableListOf<String>()
        classDefForEach { cls ->
            if (!cls.type.startsWith("Lcom/chess/soundandhaptics/")) return@classDefForEach
            val hasPlay = cls.methods.any { m ->
                m.implementation?.instructions?.any { insn ->
                    insn.opcode == Opcode.INVOKE_VIRTUAL_RANGE &&
                        (insn as? RegisterRangeInstruction)?.registerCount == 7 &&
                        ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.let { ref ->
                            ref.definingClass == "Landroid/media/SoundPool;" &&
                                ref.name == "play" &&
                                ref.parameterTypes.map(CharSequence::toString) == expectedParams
                        } == true
                } == true
            }
            if (hasPlay) targetTypes += cls.type
        }

        var hookedCalls = 0
        targetTypes.forEach { clsName ->
            val cls = mutableClassDefBy(clsName)
            cls.methods.forEach { method ->
                val impl = method.implementation ?: return@forEach
                val insns = impl.instructions.toList()
                insns.forEachIndexed { idx, insn ->
                    if (insn.opcode == Opcode.INVOKE_VIRTUAL_RANGE) {
                        val rangeInsn = insn as RegisterRangeInstruction
                        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
                        if (rangeInsn.registerCount == 7 &&
                            ref?.definingClass == "Landroid/media/SoundPool;" &&
                            ref.name == "play" &&
                            ref.parameterTypes.map(CharSequence::toString) == expectedParams
                        ) {
                            val start = rangeInsn.startRegister
                            // Direct 1-for-1 replacement: preserves branch labels, try/catch ranges, and all registers.
                            method.replaceInstruction(
                                idx,
                                "invoke-static/range { v$start .. v${start + 6} }, $AUDIO_HAPTICS->play(Landroid/media/SoundPool;IFFIIF)I",
                            )
                            hookedCalls++
                        }
                    }
                }
            }
        }
        if (hookedCalls == 0) {
            throw PatchException("AudioVolume: no SoundPool.play(IFFIIF)I call sites found in com/chess/soundandhaptics/")
        }
    }
}

@Suppress("unused")
val hapticControlPatch = patch(
    name = "Disable move haptics",
    description = "Independently disables move, capture, and check vibrations inside Chess.com without affecting system haptics.",
) {
    compatibleWith(Constants.COMPATIBILITY)
    dependsOn(settingsPatch)

    execute {
        markFeaturePatched("hapticControlPatched")

        var hooked = 0
        mutableClassDefByOrNull(HAPTICS_PLAYER)?.methods?.firstOrNull {
            !AccessFlags.STATIC.isSet(it.accessFlags) &&
                it.returnType == "V" &&
                it.parameterTypes.size == 1 &&
                it.parameterTypes[0].toString().startsWith("Lcom/chess/soundandhaptics/api/haptics/") &&
                it.hasFreeLocal()
        }?.apply {
            addInstructionsWithLabels(
                0,
                """
                    invoke-static { }, $AUDIO_HAPTICS->isHapticsDisabled()Z
                    move-result v0
                    if-eqz v0, :proceed_haptics
                    return-void
                """,
                ExternalLabel("proceed_haptics", getInstruction(0)),
            )
            hooked++
        }
        if (hooked == 0) throw PatchException("HapticsControl: failed to hook HapticsPlayer")
    }
}

@Suppress("unused")
val sessionStatsPatch = patch(
    name = "Local session stats & Tilt Guard",
    description = "100% offline local tracker for play time, game/puzzle/review counts, and configurable Tilt-Guard break reminders.",
) {
    compatibleWith(Constants.COMPATIBILITY)
    dependsOn(settingsPatch)

    execute {
        markFeaturePatched("sessionStatsPatched")
    }
}

@Suppress("unused")
val speakMovesTtsPatch = patch(
    name = "Speak coordinates & move notation (TTS)",
    description = "Speaks tapped squares and played moves aloud in English or Vietnamese via Android TextToSpeech.",
) {
    compatibleWith(Constants.COMPATIBILITY)
    dependsOn(settingsPatch, arrowsCorePatch, boardPositionHookPatch)

    execute {
        markFeaturePatched("speakMovesPatched")
    }
}

@Suppress("unused")
val pgnExportPatch = patch(
    name = "Post-game FEN & Lichess export",
    description = "One-tap FEN copy and Open-in-Lichess-Analysis pill on finished/archived/analysis screens only (never active in live games).",
) {
    compatibleWith(Constants.COMPATIBILITY)
    dependsOn(settingsPatch, boardPositionHookPatch)

    execute {
        markFeaturePatched("pgnExportPatched")
    }
}

@Suppress("unused")
val cloudEvalPatch = patch(
    name = "Lichess Cloud Eval & Syzygy Tablebase",
    description = "Enables fast Lichess Cloud Eval (depth 30+) and 7-piece Syzygy endgame tablebase lookup for post-game analysis.",
) {
    compatibleWith(Constants.COMPATIBILITY)
    dependsOn(settingsPatch, gameReviewPatch, arrowsCorePatch, boardPositionHookPatch)

    execute {
        markFeaturePatched("cloudEvalPatched")
    }
}
