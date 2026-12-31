/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 *
 * Modified for HushPine (PineDrama), 2026.
 */
package app.morphe.patches.pinedrama.interaction.pausedbuttons

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.pinedrama.interaction.blockauthor.blockAuthorPatch
import app.morphe.patches.pinedrama.interaction.videooverlays.PLAY_BUTTON_CLASSES
import app.morphe.patches.pinedrama.interaction.videooverlays.pauseIconFadeIn
import app.morphe.patches.pinedrama.misc.extension.sharedExtensionPatch
import app.morphe.patches.pinedrama.misc.navigation.branchTargets
import app.morphe.patches.pinedrama.misc.settings.SettingsStatusLoadFingerprint
import app.morphe.patches.pinedrama.misc.settings.configurableBytecodePatch as bytecodePatch
import app.morphe.patches.pinedrama.misc.settings.settingsPatch
import app.morphe.util.addInstruction
import app.morphe.util.getReference
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val PAUSED_BUTTONS = "Paused video buttons"
private const val EXTENSION = "Lapp/morphe/extension/pinedrama/interaction/PausedVideoButtons;"

/**
 * Where one play button class starts the fade that shows the icon on a pause: the last
 * `View.animate()` before the fade's alpha, whose view is the icon. The icon is VISIBLE by then.
 */
internal fun pauseIconAnimated(method: Method): Int? {
    val alpha = pauseIconFadeIn(method) ?: return null
    val code = method.implementation!!.instructions.toList()
    val at = (alpha - 1 downTo 0).firstOrNull { i ->
        code[i].opcode == Opcode.INVOKE_VIRTUAL && code[i].getReference<MethodReference>()?.let {
            it.definingClass == "Landroid/view/View;" && it.name == "animate"
        } == true
    } ?: return null
    // The hook goes in front of the call, so nothing may jump straight to it.
    return at.takeIf { it !in method.branchTargets() }
}

/** Finds where one play button class shows its icon, before anything is hooked. */
internal fun MutableClass.pauseIconShown(): MutableMethod = methods.singleOrNull { pauseIconAnimated(it) != null }
    ?: throw PatchException("$PAUSED_BUTTONS: $type no longer fades its play icon in where it did.")

internal fun hookPauseIconShown(method: MutableMethod) {
    val at = pauseIconAnimated(method)!!
    val icon = (method.implementation!!.instructions.elementAt(at) as FiveRegisterInstruction).registerC
    method.addInstruction(at, "invoke-static/range {v$icon .. v$icon}, $EXTENSION->shown(Landroid/view/View;)V")
}

@Suppress("unused")
val pausedVideoButtonsPatch = bytecodePatch(
    name = "Paused video buttons",
    description = "Adds a Translate button beside the play icon while a video is paused. It opens " +
        "the frame in Google Translate or Google Lens, so you can read a drama's subtitles in " +
        "your language. Starts off. Turn it on in HushPine settings > Feed screen.",
) {
    category("Interface")
    // Block author keeps track of the video on screen, whose size the frame is read at.
    dependsOn(settingsPatch, sharedExtensionPatch, blockAuthorPatch)
    compatibleWith(*AppCompatibilities.pineDrama())

    execute {
        val shown = PLAY_BUTTON_CLASSES.map { mutableClassDefBy(it).pauseIconShown() }
        shown.forEach(::hookPauseIconShown)
        SettingsStatusLoadFingerprint.method.addInstruction(
            0,
            "invoke-static {}, Lapp/morphe/extension/pinedrama/settings/SettingsStatus;->enablePausedVideoButtons()V",
        )
    }
}
