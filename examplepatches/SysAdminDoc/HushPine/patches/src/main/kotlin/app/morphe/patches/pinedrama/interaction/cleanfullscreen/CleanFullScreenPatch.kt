/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 */
package app.morphe.patches.pinedrama.interaction.cleanfullscreen

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patches.pinedrama.interaction.looping.LANDSCAPE_AUTOPLAY_HINT
import app.morphe.patches.pinedrama.interaction.videofit.videoFitPatch
import app.morphe.patches.pinedrama.misc.extension.sharedExtensionPatch
import app.morphe.patches.pinedrama.misc.settings.SettingsStatusLoadFingerprint
import app.morphe.patches.pinedrama.misc.settings.configurableBytecodePatch as bytecodePatch
import app.morphe.patches.pinedrama.misc.settings.settingsPatch
import app.morphe.patches.pinedrama.shared.guardAtEntry
import app.morphe.patches.pinedrama.shared.requireLocals
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.addInstruction
import app.morphe.util.addInstructions
import app.morphe.util.addInstructionsAtControlFlowLabel
import app.morphe.util.addInstructionsWithLabels
import app.morphe.util.getReference
import app.morphe.util.implementationOrPatchException
import app.morphe.util.singleOrPatchException
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.util.MethodUtil

private const val PATCH = "Clean full screen"
private const val EXTENSION = "Lapp/morphe/extension/pinedrama/interaction/CleanFullScreen;"

/** The full-screen viewer's part that decides what stays over the video; a real class name. */
internal const val LANDSCAPE_CLEAN_MODE =
    "Lcom/ss/android/ugc/aweme/feed/landscape/cell/assem/clean/LandscapeCellCleanModeAssem;"

/** The autoplay hint's progress handler, which shows "Up next in N" over a video's last seconds. */
internal const val COUNTDOWN_HANDLER = "onPlayerControllerVideoPlayProgressChange"

/** The value the viewer's clean mode takes while the title shows over a new episode. */
internal const val TITLE_CLEAN = "TITLE_CLEAN"

/** The value it takes with nothing over the video. */
internal const val FULL_CLEAN = "FULL_CLEAN"

/** The value it takes with everything over the video, which a flash shows before going clean. */
internal const val NO_CLEAN = "NO_CLEAN"

/** What the two clear display bars call themselves in their own log, and the line they build under. */
internal const val CLEAR_BAR = "ClearModeImmersiveBarController"
internal const val DRAMA_CLEAR_BAR = "MiniDramaClearModeImmersiveBarController"
internal const val CLEAR_BAR_BUILD = "createBottomView"

/**
 * The full screen viewer's cell; a real class name. While PineDrama's newer layout is switched off
 * on its side, the cell runs its own older controls and never reaches the clean mode part.
 */
internal const val LANDSCAPE_CELL = "Lcom/ss/android/ugc/aweme/feed/landscape/LandscapeVideoViewCell;"

/** What the older cell's hide calls itself in its own trace section. */
internal const val ENTER_PLAY_MODE = "sendEnterPlayModeMessage"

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
 * that reads [TITLE_CLEAN]; its own name is R8's (`kF` on 48.3.4).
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

/**
 * The view model's setter the episode start hands a clean mode to: the one call it makes that
 * takes nothing but a value of the mode's type and returns nothing. Its scheduling twin also
 * takes a delay, so it doesn't count.
 */
internal fun cleanModeSetterOf(start: Method): MethodReference {
    val code = start.implementationOrPatchException(PATCH).instructions
    val mode = code.firstNotNullOfOrNull { instruction ->
        instruction.takeIf { it.opcode == Opcode.SGET_OBJECT }?.getReference<FieldReference>()
            ?.takeIf { it.name == TITLE_CLEAN }?.type
    } ?: throw PatchException("$PATCH: ${start.definingClass}->${start.name} no longer reads $TITLE_CLEAN")
    return code.mapNotNull { it.getReference<MethodReference>() }
        .filter { it.returnType == "V" && it.parameterTypes.map(CharSequence::toString) == listOf(mode) }
        .distinctBy { "${it.definingClass}->${it.name}" }
        .singleOrPatchException("$PATCH: the clean mode setter ${start.definingClass}->${start.name} calls")
}

/**
 * The view model's flash: everything over the video for three seconds, then the mode it was
 * aimed at. Opening the viewer, each new episode, coming back from comments and a tap all ask
 * for it. It is the view model's one step that takes nothing and reads [NO_CLEAN].
 */
internal fun ClassDef.controlsFlash(): Method =
    methods.filter { it.isPlainStep() && it.readsField(NO_CLEAN) }
        .singleOrPatchException("$PATCH: the controls flash in $type")

/** The flash's end, which goes to the aimed-at mode now: the step that drops what's pending. */
internal fun ClassDef.cleanNow(): Method =
    methods.filter { method ->
        method.isPlainStep() && method.implementation?.instructions?.any {
            it.getReference<MethodReference>()?.let { called ->
                called.definingClass == "Landroid/os/Handler;" && called.name == "removeCallbacksAndMessages"
            } == true
        } == true
    }.singleOrPatchException("$PATCH: the clean-now step in $type")

/**
 * The older cell's delayed hide: the one plain step that posts a runnable to a handler with a
 * delay. The video starting and every tap ask for it.
 */
internal fun ClassDef.delayedHide(): Method =
    methods.filter { method ->
        method.isPlainStep() && method.implementation?.instructions?.any { it.postsDelayed() } == true
    }.singleOrPatchException("$PATCH: the delayed hide in $type")

private fun Instruction.postsDelayed(): Boolean =
    opcode == Opcode.INVOKE_STATIC && getReference<MethodReference>()?.parameterTypes
        ?.map(CharSequence::toString) == listOf("Landroid/os/Handler;", "Ljava/lang/Runnable;", "J")

/** The runnable the delayed hide posts, the only thing it builds. */
internal fun Method.postedRunnable(): String =
    implementationOrPatchException(PATCH).instructions
        .filter { it.opcode == Opcode.NEW_INSTANCE }
        .singleOrPatchException("$PATCH: what $definingClass->$name posts")
        .getReference<TypeReference>()!!.type

/** Where the older cell's video starts: the one step that takes an int and asks for the delayed hide. */
internal fun ClassDef.playStart(hide: Method): Method =
    methods.filter { method ->
        method.parameterTypes.map(CharSequence::toString) == listOf("I") &&
            method.implementation?.instructions?.any { it.calls(hide) } == true
    }.singleOrPatchException("$PATCH: where $type starts its video")

/**
 * The older cell's play mode, which fades its title, uploader and controls out: the cell step
 * taking a boolean that the posted runnable's [ENTER_PLAY_MODE] section calls.
 */
internal fun ClassDef.playModeCall(): MethodReference =
    methods.filter { method ->
        method.implementation?.instructions?.any {
            it.getReference<StringReference>()?.string?.contains(ENTER_PLAY_MODE) == true
        } == true
    }.flatMap { method -> method.implementation!!.instructions.mapNotNull { it.getReference<MethodReference>() } }
        .filter {
            it.definingClass == LANDSCAPE_CELL && it.returnType == "V" &&
                it.parameterTypes.map(CharSequence::toString) == listOf("Z")
        }
        .distinctBy { it.name }
        .singleOrPatchException("$PATCH: the play mode $type's $ENTER_PLAY_MODE asks for")

private fun Method.isPlainStep(): Boolean =
    name != "<init>" && parameterTypes.isEmpty() && returnType == "V" && !AccessFlags.STATIC.isSet(accessFlags)

/** Whether an instruction calls [target]. */
internal fun Instruction.calls(target: Method): Boolean =
    getReference<MethodReference>()?.let {
        it.definingClass == target.definingClass && MethodUtil.methodSignaturesMatch(it, target)
    } == true

/**
 * The tap on the viewer: clean, it flashes everything, and with everything showing it goes clean.
 * It is the one method outside the view model that reads [NO_CLEAN] and calls both steps.
 */
internal fun Method.isTapToggle(flash: Method, cleanNow: Method): Boolean {
    if (definingClass == flash.definingClass || !readsField(NO_CLEAN)) return false
    val code = implementation?.instructions ?: return false
    return code.any { it.calls(flash) } && code.any { it.calls(cleanNow) }
}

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
        "title and uploader that show as it opens and over each new episode, so only a tap " +
        "brings them up. In clear display, the bottom bar and the " +
        "progress bar stay hidden until you tap the video, Android's status and navigation bars " +
        "hide too, and the whole video fits the screen instead of stretching. Starts off. Turn " +
        "it on in HushPine settings > Playback.",
    default = true,
) {
    category("Playback")
    // Clear display fits the video through Fit the video to the screen's hook (#15).
    dependsOn(settingsPatch, sharedExtensionPatch, videoFitPatch)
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

        // Every mode the viewer takes goes through one setter, so the title-only mode is also
        // swapped for the fully clean one there, whatever path asked for it.
        val found = cleanModeSetterOf(start)
        val viewModel = mutableClassDefBy(found.definingClass)
        val setter = viewModel.methods.first { MethodUtil.methodSignaturesMatch(it, found) }
        val mode = setter.parameterTypes.single().toString()
        setter.requireLocals(PATCH, 1)
        setter.addInstructionsWithLabels(
            0,
            """
                invoke-static/range { p1 .. p1 }, $EXTENSION->dropTitleMode(Ljava/lang/Enum;)Z
                move-result v0
                if-eqz v0, :morphe_keep_clean_mode
                sget-object p1, $mode->$FULL_CLEAN:$mode
                :morphe_keep_clean_mode
                nop
            """,
        )

        // Opening the viewer and each new episode flash everything over the video on the way to
        // clean, which leaves the title and uploader up for three seconds (#15). A tap marks its
        // own flash as it asks for it, and every other flash goes straight to its end.
        val flash = viewModel.controlsFlash().let { step ->
            viewModel.methods.first { MethodUtil.methodSignaturesMatch(it, step) }
        }
        val cleanNow = viewModel.cleanNow()
        val toggles = mutableListOf<Method>()
        classDefForEach { definition -> definition.methods.filterTo(toggles) { it.isTapToggle(flash, cleanNow) } }
        val toggle = toggles.singleOrPatchException("$PATCH: the tap that flashes the viewer").let { tap ->
            mutableClassDefBy(tap.definingClass).methods.first { MethodUtil.methodSignaturesMatch(it, tap) }
        }
        val tapCode = toggle.implementationOrPatchException(PATCH).instructions.toList()
        tapCode.indices.filter { tapCode[it].calls(flash) }.asReversed().forEach { index ->
            toggle.addInstructionsAtControlFlowLabel(index, "invoke-static {}, $EXTENSION->tapShowsControls()V")
        }
        val flashCode = flash.implementationOrPatchException(PATCH).instructions.toList()
        val shown = flashCode.indexOfFirst {
            it.opcode == Opcode.SGET_OBJECT && it.getReference<FieldReference>()?.name == NO_CLEAN
        }
        flash.requireLocals(PATCH, 1)
        flash.addInstructionsWithLabels(
            shown,
            """
                invoke-static {}, $EXTENSION->skipControlsFlash()Z
                move-result v0
                if-eqz v0, :morphe_flash
                invoke-virtual { p0 }, ${cleanNow.definingClass}->${cleanNow.name}()V
                return-void
                :morphe_flash
                nop
            """,
        )

        // While PineDrama's newer layout is off, the viewer's cell runs its own older controls.
        // They show as it opens and fade a few seconds after the video starts (#15), so with the
        // switch on the start fades them at once. A tap still asks for the delayed hide.
        val cell = mutableClassDefBy(LANDSCAPE_CELL)
        val hide = cell.delayedHide()
        val playMode = (classDefByOrNull(hide.postedRunnable())
            ?: throw PatchException("$PATCH: no ${hide.postedRunnable()}")).playModeCall()
        val playStart = cell.playStart(hide).let { found ->
            cell.methods.first { MethodUtil.methodSignaturesMatch(it, found) }
        }
        val startCode = playStart.implementationOrPatchException(PATCH).instructions.toList()
        val askedAt = startCode.indices.filter { startCode[it].calls(hide) }
            .singleOrPatchException("$PATCH: the delayed hide in ${playStart.name}")
        if (startCode.getOrNull(askedAt + 1)?.opcode != Opcode.RETURN_VOID) {
            throw PatchException("$PATCH: ${playStart.name} does more after asking for the delayed hide")
        }
        val self = playStart.implementation!!.registerCount - 2
        if (self > 15) throw PatchException("$PATCH: ${playStart.name} keeps this in v$self")
        playStart.requireLocals(PATCH, 1)
        playStart.addInstructionsAtControlFlowLabel(
            askedAt,
            """
                invoke-static {}, $EXTENSION->playModeNow()Z
                move-result v0
                if-eqz v0, :morphe_hide_later
                const/4 v0, 0x1
                invoke-virtual { p0, v0 }, $LANDSCAPE_CELL->${playMode.name}(Z)V
                return-void
                :morphe_hide_later
                nop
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
