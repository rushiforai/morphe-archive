/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 */
package app.morphe.patches.pinedrama.interaction.cleanfullscreen

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.PatchException
import app.morphe.patches.pinedrama.interaction.looping.LANDSCAPE_AUTOPLAY_HINT
import app.morphe.patches.pinedrama.misc.extension.sharedExtensionPatch
import app.morphe.patches.pinedrama.misc.settings.SettingsStatusLoadFingerprint
import app.morphe.patches.pinedrama.misc.settings.configurableBytecodePatch as bytecodePatch
import app.morphe.patches.pinedrama.misc.settings.settingsPatch
import app.morphe.patches.pinedrama.shared.guardAtEntry
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.addInstruction
import app.morphe.util.addInstructions
import app.morphe.util.addInstructionsAtControlFlowLabel
import app.morphe.util.getReference
import app.morphe.util.implementationOrPatchException
import app.morphe.util.singleOrPatchException
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val PATCH = "Clean full screen"
private const val EXTENSION = "Lapp/morphe/extension/pinedrama/interaction/CleanFullScreen;"

/** The full-screen viewer's part that decides what stays over the video; a real class name. */
internal const val LANDSCAPE_CLEAN_MODE =
    "Lcom/ss/android/ugc/aweme/feed/landscape/cell/assem/clean/LandscapeCellCleanModeAssem;"

/** The autoplay hint's progress handler, which shows "Up next in N" over a video's last seconds. */
internal const val COUNTDOWN_HANDLER = "onPlayerControllerVideoPlayProgressChange"

/** The value the viewer's clean mode takes while the title shows over a new episode. */
internal const val TITLE_CLEAN = "TITLE_CLEAN"

/** What the two clear display bars call themselves in their own log, and the line they build under. */
internal const val CLEAR_BAR = "ClearModeImmersiveBarController"
internal const val DRAMA_CLEAR_BAR = "MiniDramaClearModeImmersiveBarController"
internal const val CLEAR_BAR_BUILD = "createBottomView"

/**
 * The hint's progress handler. All it does is show the countdown over the last five seconds and
 * take it away again, so leaving at its start leaves the countdown hidden as it was built.
 */
internal object LandscapeCountdownFingerprint : Fingerprint(
    definingClass = LANDSCAPE_AUTOPLAY_HINT,
    name = COUNTDOWN_HANDLER,
    returnType = "V",
)

/**
 * What the viewer runs as an episode starts: it asks one static question, and on yes shows the
 * title and the uploader for three seconds before going clean. It is the only method of the class
 * that reads [TITLE_CLEAN]; its own name is R8's (`qE` on 48.2.4).
 */
internal object LandscapeEpisodeStartFingerprint : Fingerprint(
    definingClass = LANDSCAPE_CLEAN_MODE,
    returnType = "V",
    custom = { method, _ -> method.parameterTypes.isEmpty() && method.readsField(TITLE_CLEAN) },
)

/** The constructor of clear display's bottom bar on ordinary videos. */
internal object ClearBarFingerprint : Fingerprint(
    name = "<init>",
    returnType = "V",
    strings = listOf(CLEAR_BAR),
    custom = { method, _ -> method.holdsString(CLEAR_BAR) },
)

/** The constructor of clear display's bottom bar on dramas, the one with the episode picker. */
internal object DramaClearBarFingerprint : Fingerprint(
    name = "<init>",
    returnType = "V",
    strings = listOf(DRAMA_CLEAR_BAR),
    custom = { method, _ -> method.holdsString(DRAMA_CLEAR_BAR) },
)

internal fun Method.readsField(name: String): Boolean =
    implementation?.instructions?.any {
        it.opcode == Opcode.SGET_OBJECT && it.getReference<FieldReference>()?.name == name
    } == true

/**
 * Whether the method holds exactly [text]. A fingerprint matches its strings by part, so the
 * ordinary bar's name would also find the drama bar, whose name ends with it.
 */
internal fun Method.holdsString(text: String): Boolean =
    implementation?.instructions?.any { it.getReference<StringReference>()?.string == text } == true

/** A static question that takes nothing, the shape of the viewer's "show the title" check. */
internal fun Instruction.isStaticQuestion(): Boolean =
    opcode == Opcode.INVOKE_STATIC && getReference<MethodReference>()?.let {
        it.parameterTypes.isEmpty() && it.returnType == "Z"
    } == true

/** The method of a bar's controller that inflates the bar and hands it to the bar's container. */
internal fun Method.buildsClearBar(): Boolean =
    returnType == "Landroid/view/View;" && parameterTypes.size == 2 &&
        parameterTypes[1].toString() == "Landroid/view/ViewGroup;" && holdsString(CLEAR_BAR_BUILD)

@Suppress("unused")
val cleanFullScreenPatch = bytecodePatch(
    name = "Clean full screen",
    description = "In PineDrama's full screen view, takes away the Up next countdown and the " +
        "title that shows over each new episode. In clear display, the bottom bar stays hidden " +
        "until you tap the video, and Android's status and navigation bars hide too. Starts " +
        "off. Turn it on in HushPine settings > Playback.",
    default = true,
) {
    category("Playback")
    dependsOn(settingsPatch, sharedExtensionPatch)
    compatibleWith(*AppCompatibilities.pineDrama())

    execute {
        SettingsStatusLoadFingerprint.method.addInstruction(
            0,
            "invoke-static {}, Lapp/morphe/extension/pinedrama/settings/SettingsStatus;->enableCleanFullScreen()V",
        )

        LandscapeCountdownFingerprint.method.guardAtEntry(
            PATCH,
            "invoke-static {}, $EXTENSION->hideCountdown()Z",
            "return-void",
        )

        // The title question's answer goes through the extension before the viewer branches on it.
        val start = LandscapeEpisodeStartFingerprint.method
        val code = start.implementationOrPatchException(PATCH).instructions.toList()
        val question = code.indices.filter {
            code[it].isStaticQuestion() && code.getOrNull(it + 1)?.opcode == Opcode.MOVE_RESULT
        }.singleOrPatchException("$PATCH: the title question in $LANDSCAPE_CLEAN_MODE->${start.name}")
        val answer = (code[question + 1] as OneRegisterInstruction).registerA
        start.addInstructions(
            question + 2,
            """
                invoke-static/range { v$answer .. v$answer }, $EXTENSION->titleOverNewEpisode(I)Z
                move-result v$answer
            """,
        )

        // Each bar is handed to the extension as its controller finishes building it.
        listOf(ClearBarFingerprint to CLEAR_BAR, DramaClearBarFingerprint to DRAMA_CLEAR_BAR).forEach { (found, tag) ->
            val build = mutableClassDefBy(found.method.definingClass).methods
                .filter { it.buildsClearBar() }
                .singleOrPatchException("$PATCH: where $tag builds its bar")
            val body = build.implementationOrPatchException(PATCH)
            // A call in front of a return inside a try range is what ART's verifier refuses.
            if (body.tryBlocks.isNotEmpty()) {
                throw PatchException("$PATCH: ${build.definingClass}->${build.name} builds its bar inside a try")
            }
            val returns = body.instructions.withIndex()
                .filter { it.value.opcode == Opcode.RETURN_OBJECT }
                .map { it.index to (it.value as OneRegisterInstruction).registerA }
            if (returns.isEmpty()) {
                throw PatchException("$PATCH: ${build.definingClass}->${build.name} never returns its bar")
            }
            returns.asReversed().forEach { (index, register) ->
                build.addInstructionsAtControlFlowLabel(
                    index,
                    "invoke-static/range { v$register .. v$register }, $EXTENSION->clearBar(Landroid/view/View;)V",
                )
            }
        }
    }
}
