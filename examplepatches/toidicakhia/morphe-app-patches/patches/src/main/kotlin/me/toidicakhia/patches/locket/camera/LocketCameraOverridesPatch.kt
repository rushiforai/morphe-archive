package me.toidicakhia.patches.locket.camera

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.proxy.mutableTypes.encodedValue.MutableBooleanEncodedValue
import com.android.tools.smali.dexlib2.Opcode
import me.toidicakhia.patches.locket.*
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY
import me.toidicakhia.patches.util.hexToByteArray

/**
 * `CameraConfigModule.setCaptureOverrides` is marked
 * `@ReactMethod(isBlockingSynchronousMethod = true)`. Locket's Home screen
 * calls it from a `useMemo` while rendering, so the JavaScript thread waits
 * for the bridge on every camera-config change.
 *
 * The native method only stores five volatile fields. Making the React method
 * asynchronous is enough to stop the blocking call; the native module thread
 * applies the values before the camera output is created.
 */
internal val locketAsyncCameraOverridesPatch = resourcePatch(
    description = "Makes Locket's JS camera-config getter non-blocking."
) {
    compatibleWith(LOCKET_COMPATIBILITY)

    finalize {
        val bundle = get(HERMES_BUNDLE_PATH)
        val bytecode = bundle.readBytes()
        bytecode.requireHermes96(HERMES_BUNDLE_PATH)
        bytecode.replaceHermesFunctionBody(
            pattern = APPLY_CAPTURE_OVERRIDES,
            replacement = APPLY_CAPTURE_OVERRIDES_NON_BLOCKING,
            label = "applyCaptureOverrides()"
        )
        bundle.writeBytes(bytecode)
    }
}

/**
 * Stops Locket from synchronously blocking the JavaScript thread while it
 * applies its camera configuration.
 *
 * The Hermes wrapper still returns `true` after starting the asynchronous
 * native call, so Locket does not log its "native module unavailable" error.
 */
@Suppress("unused")
val locketNonBlockingCameraOverridesPatch = bytecodePatch(
    name = "Non-blocking camera overrides",
    description = "Stops Locket's camera configuration from blocking the JavaScript thread.",
    default = true
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.CAMERA)
    dependsOn(locketAsyncCameraOverridesPatch)

    execute {
        LocketCameraConfigSetOverridesFingerprint.matchSingle().method.apply {
            val annotation = annotations.firstOrNull {
                it.type == "Lcom/facebook/react/bridge/ReactMethod;"
            } ?: throw PatchException(
                "CameraConfig.setCaptureOverrides() has no @ReactMethod annotation."
            )
            val blocking = annotation.elements.firstOrNull {
                it.name == "isBlockingSynchronousMethod"
            } ?: throw PatchException(
                "CameraConfig.setCaptureOverrides() is already asynchronous."
            )
            val value = blocking.value
            if (value !is MutableBooleanEncodedValue || !value.value) {
                throw PatchException(
                    "Unexpected isBlockingSynchronousMethod value on " +
                        "CameraConfig.setCaptureOverrides()."
                )
            }
            value.value = false

            // React Native's TurboModule interop requires async methods to
            // return void. The method only writes the camera fields, so drop
            // the unused `return true`.
            val body = instructions
            if (body.size < 2 ||
                body[body.size - 2].opcode != Opcode.CONST_4 ||
                body.last().opcode != Opcode.RETURN
            ) {
                throw PatchException(
                    "CameraConfig.setCaptureOverrides() does not end with " +
                        "`const/4 ...; return ...`."
                )
            }
            removeInstructions(body.size - 2, 2)
            addInstruction("return-void")
            returnType = "V"
        }
    }
}

/**
 * `applyCaptureOverrides(config)` in the Locket 1.247.3 Hermes bundle. The
 * function validates the native module, normalises the five override values
 * and calls `CameraConfig.setCaptureOverrides`.
 */
private val APPLY_CAPTURE_OVERRIDES = (
    "6c00012901002e0201003702020167943706020232b42e0201017601530102010690070179015c013705" +
        "0603c29237040004167f7707ba0604077704370300058ff1ba0603077a03370200066efaba0602077a02" +
        "370100073ad9ba060107770137090008f5e6080e06080d04080c03080b02080a014f0005065c00"
    ).hexToByteArray()

/**
 * The same function with the override values loaded straight into the call
 * argument registers (r13..r9) and with `LoadConstTrue` before the return.
 * Removing the five register moves leaves enough room for the new instruction
 * inside the original function body; the remaining bytes are Unreachable.
 */
private val APPLY_CAPTURE_OVERRIDES_NON_BLOCKING = (
    "6c00012901002e0201003702020167943706020232b42e0201017601530102010690070179015c013705" +
        "0603c292370d0004167f7707ba060d07770d370b00058ff1ba060b077a0b370c00066efaba060c077a0c" +
        "370a00073ad9ba060a07770a37090008f5e6080e064f00050678005c0000000000000000000000"
    ).hexToByteArray()
