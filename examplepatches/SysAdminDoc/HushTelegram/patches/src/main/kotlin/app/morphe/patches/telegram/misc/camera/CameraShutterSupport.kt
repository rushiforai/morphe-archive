/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.camera

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.telegram.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlHook
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.util.names.origName
import app.morphe.util.names.origString
import app.morphe.util.names.replaceInstruction
import app.morphe.util.names.tgClassDefByOrNull
import app.morphe.util.names.tgMutableClassDefBy
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

internal const val CAMERA_SHUTTER = "$EXTENSION_PACKAGE/misc/CameraShutter;"
internal const val SHUTTER_CONTROLLER = "Lorg/telegram/messenger/camera/CameraController;"
private const val CAMERA = "Landroid/hardware/Camera;"
internal val CAMERA_TAKE_PARAMETERS = listOf("ShutterCallback", "PictureCallback", "PictureCallback").map { "Landroid/hardware/Camera\$$it;" }
/** Android's photo call, where the camera service plays the shutter sound. */
internal val CAMERA_TAKE_PICTURE = "$CAMERA->takePicture(${CAMERA_TAKE_PARAMETERS.joinToString("")})V"
/** The runtime's stand-in: the camera first, then Telegram's three callbacks. */
internal val CAMERA_SHUTTER_TAKE = "$CAMERA_SHUTTER->takePicture($CAMERA${CAMERA_TAKE_PARAMETERS.joinToString("")})V"

/**
 * The shutter sound's hook: the call to Camera.takePicture at [index] in [method], Telegram's
 * CameraController.takePicture, or [missing], why this build can't take it and nothing to hook.
 */
internal class CameraShutterHook(val method: MutableMethod?, val index: Int, val missing: String?) {
    /** The same swap on a copy, so a smali problem refuses before the app is touched. */
    fun rehearse() = swap(MutableMethod(ImmutableMethod.of(method!!)))

    fun apply() = swap(method!!)

    /**
     * Swaps the call for the runtime's, with the same registers in the same order and at the same
     * index, so the try block around it and every branch stay as Telegram built them.
     */
    private fun swap(target: MutableMethod) {
        val call = target.getInstruction(index)
        val smali = when (call) {
            is FiveRegisterInstruction -> {
                val registers = listOf(call.registerC, call.registerD, call.registerE, call.registerF).take(call.registerCount)
                "invoke-static {${registers.joinToString(", ") { "v$it" }}}, $CAMERA_SHUTTER_TAKE"
            }
            is RegisterRangeInstruction ->
                "invoke-static/range {v${call.startRegister} .. v${call.startRegister + call.registerCount - 1}}, $CAMERA_SHUTTER_TAKE"
            else -> throw IllegalStateException("the photo call takes no registers")
        }
        target.replaceInstruction(index, smali)
    }

    companion object {
        fun missing(why: String) = CameraShutterHook(null, -1, why)
    }
}

/**
 * Telegram's in-app camera takes every photo through CameraController.takePicture, which calls
 * Camera.takePicture once, with no shutter callback of its own (13.4.6 on all three builds). Android
 * plays the shutter sound for that call. Nothing in Telegram calls Camera.enableShutterSound or plays
 * a camera sound itself, and its videos record through its own encoder (each recordVideo caller
 * hands over a camera view), so this one call is the only place the sound comes from.
 *
 * A build whose photo call changed keeps Start the camera on the rear lens and gets no shutter switch.
 */
internal fun BytecodePatchContext.resolveCameraShutter(): CameraShutterHook {
    controlHook(CAMERA_SHUTTER, "takePicture", listOf(CAMERA) + CAMERA_TAKE_PARAMETERS, "V")
    val controller = tgClassDefByOrNull(SHUTTER_CONTROLLER) ?: return CameraShutterHook.missing("CameraController is missing")
    val takes = controller.methods.filter { it.origName == "takePicture" && !AccessFlags.STATIC.isSet(it.accessFlags) && it.implementation != null }
    if (takes.size != 1) return CameraShutterHook.missing("CameraController no longer has one takePicture (${takes.size})")
    val body = takes.single().controlBody()
    val calls = body.indices.filter {
        body[it].opcode in setOf(Opcode.INVOKE_VIRTUAL, Opcode.INVOKE_VIRTUAL_RANGE) && body[it].controlRef() == CAMERA_TAKE_PICTURE
    }
    if (calls.size != 1) return CameraShutterHook.missing("CameraController.takePicture no longer calls Camera.takePicture once (${calls.size})")
    val key = takes.single().origString()
    return CameraShutterHook(tgMutableClassDefBy(SHUTTER_CONTROLLER).methods.single { it.origString() == key }, calls.single(), null)
}
