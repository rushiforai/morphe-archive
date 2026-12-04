package me.toidicakhia.patches.locket.camera

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import me.toidicakhia.patches.locket.*
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY
import me.toidicakhia.patches.util.HermesBytecodeBuilder
import me.toidicakhia.patches.util.Label
import me.toidicakhia.patches.util.hexToByteArray
import me.toidicakhia.patches.util.readUInt32
import me.toidicakhia.patches.util.uniqueOffset
import me.toidicakhia.patches.util.writeUInt32

/** Thrown by `snapshotToFile` when there is no preview frame to save. */
private const val NO_SNAPSHOT_MESSAGE = "Camera is not ready for a snapshot"

private const val CATCH_OPCODE = 0x5D
private const val OUTER_CATCH_REGISTER = 4

/**
 * The catch block of Locket 1.247.3's anonymous capture handler. The handler
 * runs `snapshotToFile()` and catches every failure to call `capturePhoto()`:
 *
 *   try:    takeSnapshot() -> saveToTemporaryFileAsync()
 *   catch:  capturePhoto()  // full-resolution native photo
 *
 * `snapshotToFile` throws [NO_SNAPSHOT_MESSAGE] when `takeSnapshot` returned
 * no frame, but it can also fail while saving a frame that was captured
 * successfully. The stock catch does not distinguish the two, so a failed
 * save starts a second full capture even though the first one already used
 * the camera.
 */
private val SNAPSHOT_CATCH_PATTERN = (
    "5d0c2e0c0425360e0c0d5c360d0e0e75740cb71a0100530c0d0e0c2e0e0259370c0e0c1f72740dbc" +
        "1a0100530c0c0e0d2e0f04502e0e024e08"
    ).hexToByteArray()

/**
 * Keeps the `capturePhoto` fallback only for a missing snapshot frame. Any
 * other error, including a failed JPEG save, goes to the handler's normal
 * failure path, which logs the exception and shows the capture-error toast
 * instead of running the camera a second time.
 */
@Suppress("unused")
val locketCameraFallbackPatch = resourcePatch(
    name = "Avoid duplicate camera capture",
    description = "Only falls back to a full photo when the camera has no snapshot frame, so a " +
        "failed snapshot save cannot start a second capture.",
    default = true
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.CAMERA)

    finalize {
        val bundle = get(HERMES_BUNDLE_PATH)
        val bytecode = bundle.readBytes()
        bytecode.requireHermes96(HERMES_BUNDLE_PATH)

        val catchOffset = bytecode.uniqueOffset(SNAPSHOT_CATCH_PATTERN, "the snapshot catch block")
        val headerOffset = bytecode.findHermesFunctionContainingOffset(catchOffset)

        val word0 = bytecode.readUInt32(headerOffset)
        val word1 = bytecode.readUInt32(headerOffset + 4)
        val word2 = bytecode.readUInt32(headerOffset + 8)
        val word3 = bytecode.readUInt32(headerOffset + 12)
        val functionOffset = word0 and 0x01FFFFFF
        val functionSize = word1 and 0x7FFF
        val parameterCount = (word0 ushr 25) and 0x7F
        val functionName = (word1 ushr 15) and 0x1FFFF
        val exceptionTableOffset = word2 and 0x01FFFFFF
        val catchRelativeOffset = catchOffset - functionOffset
        if (catchRelativeOffset < 0 || catchRelativeOffset >= functionSize) {
            throw PatchException("The snapshot catch block is outside its Hermes function.")
        }

        val handlerCount = bytecode.readUInt32(exceptionTableOffset)
        val handlerTargets = ArrayList<Int>(handlerCount)
        var catchHandlerEntry = -1
        for (index in 0 until handlerCount) {
            val entryOffset = exceptionTableOffset + 4 + index * 12
            val start = bytecode.readUInt32(entryOffset)
            val end = bytecode.readUInt32(entryOffset + 4)
            val target = bytecode.readUInt32(entryOffset + 8)
            if (start > end || end > functionSize) {
                throw PatchException("Unexpected snapshot exception handler range.")
            }
            handlerTargets += target
            if (target != catchRelativeOffset) continue
            if (catchHandlerEntry != -1) {
                throw PatchException("Multiple exception handlers target the snapshot catch block.")
            }
            catchHandlerEntry = entryOffset
        }
        if (catchHandlerEntry == -1) {
            throw PatchException("Could not find the exception handler for the snapshot catch block.")
        }

        // The outer catch handles every capture failure by calling the error
        // reporter, so reuse its body when the snapshot error is not a missing
        // frame. It has to be the shared target; the fallback handler is not.
        val outerTargets = handlerTargets.distinct().filter { target ->
            target != catchRelativeOffset && handlerTargets.count { it == target } > 1
        }
        if (outerTargets.size != 1) {
            throw PatchException("Could not find a unique capture failure handler.")
        }
        val outerCatchTarget = outerTargets.single()
        if (outerCatchTarget < 0 || outerCatchTarget + 1 >= functionSize) {
            throw PatchException("The capture failure handler is outside its Hermes function.")
        }
        val outerCatchOffset = functionOffset + outerCatchTarget
        if (bytecode[outerCatchOffset].toInt() and 0xFF != CATCH_OPCODE ||
            bytecode[outerCatchOffset + 1].toInt() and 0xFF != OUTER_CATCH_REGISTER
        ) {
            throw PatchException("Unexpected capture failure handler body.")
        }
        val outerCatchBodyOffset = outerCatchTarget + 2

        val messageId = bytecode.hermesStringId("message")
        if (messageId > 0xFFFF) {
            throw PatchException("The Hermes message string ID does not fit in TryGetById.")
        }
        val noSnapshotMessageId = bytecode.hermesStringId(NO_SNAPSHOT_MESSAGE)
        val cacheIndex = ((word3 ushr 8) and 0xFF) + 1
        if (cacheIndex > 0xFF) {
            throw PatchException("The snapshot handler has no free inline-cache slot.")
        }

        val fallback = Label().apply { position = catchRelativeOffset }
        val failure = Label().apply { position = outerCatchBodyOffset }
        val handler = HermesBytecodeBuilder().apply {
            origin = functionSize
            catchException(12)
            tryGetById(13, 12, cacheIndex, messageId)
            loadConstStringLongIndex(14, noSnapshotMessageId)
            strictEq(15, 13, 14)
            jmpTrueLong(fallback, 15)
            mov(OUTER_CATCH_REGISTER, 12)
            jmpLong(failure)
        }.build()

        val newFunctionSize = functionSize + handler.size
        if (newFunctionSize > 0x7FFF) {
            throw PatchException("The patched capture handler is too large for its Hermes header.")
        }

        // Copy the stock body before the SHA-1 footer, append the new catch
        // handler and point the function header at the relocated copy. Internal
        // branches stay valid because Hermes offsets are instruction-relative.
        val footerOffset = bytecode.size - HERMES_SHA1_SIZE
        val patched = bytecode.copyOf(bytecode.size + newFunctionSize)
        bytecode.copyInto(patched, 0, 0, footerOffset)
        bytecode.copyInto(patched, patched.size - HERMES_SHA1_SIZE, footerOffset)
        bytecode.copyInto(patched, footerOffset, functionOffset, functionOffset + functionSize)
        handler.copyInto(patched, footerOffset + functionSize)

        patched.writeUInt32(
            headerOffset,
            (footerOffset and 0x01FFFFFF) or (parameterCount shl 25)
        )
        patched.writeUInt32(
            headerOffset + 4,
            (newFunctionSize and 0x7FFF) or (functionName shl 15)
        )
        // The handler reads error.message through a new inline-cache slot.
        patched.writeUInt32(
            headerOffset + 12,
            (word3 and 0xFFFF00FF.toInt()) or (cacheIndex shl 8)
        )
        patched.writeUInt32(catchHandlerEntry + 8, functionSize)
        patched.writeUInt32(32, patched.size)

        patched.rehashHermes()
        bundle.writeBytes(patched)
    }
}
