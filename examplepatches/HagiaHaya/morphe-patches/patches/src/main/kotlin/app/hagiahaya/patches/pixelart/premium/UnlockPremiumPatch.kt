package app.hagiahaya.patches.pixelart.premium

import app.hagiahaya.patches.shared.Constants.COMPATIBILITY_PIXEL_ART
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile

/**
 * Per-architecture description of IAPWrapper.get_Subscribed() in libil2cpp.so of Pixel Art 10.10.0
 * (il2cpp metadata v39): the file path for that ABI, a unique prologue-signature anchor, and a
 * "return true" stub to copy over the first bytes of the function. IAPWrapper.get_NoAds is just a
 * four-byte tail-call trampoline to get_Subscribed, so one patch covers both.
 *
 * ABI differences: the APK ships as a split bundle whose one ABI config APK is either arm64-v8a
 * (APKMirror) or armeabi-v7a (APKPure). The Java-side Remove ads patch is architecture-neutral.
 */
private data class SubscribedTarget(
    val libPath: String,
    val signature: ByteArray,
    val stub: ByteArray,
)

/**
 * ARM 32-bit variant.
 *
 * Signature: 40 bytes of the function's prologue ending at the first `bl <lazy-init>`, whose
 * PC-relative displacement depends on the function's own position in the binary and makes the
 * sequence occur exactly once.
 *
 * Stub: `mov r0, #1 ; bx lr`.
 */
private val ARMV7A = SubscribedTarget(
    libPath = "lib/armeabi-v7a/libil2cpp.so",
    signature = intArrayOf(
        // push {r4, r5, r6, lr}
        0x70, 0x40, 0x2d, 0xe9,
        // ldr r5, [pc, #0xd0]
        0xd0, 0x50, 0x9f, 0xe5,
        // mov r4, r0
        0x00, 0x40, 0xa0, 0xe1,
        // add r5, pc, r5
        0x05, 0x50, 0x8f, 0xe0,
        // ldrb r0, [r5]
        0x00, 0x00, 0xd5, 0xe5,
        // cmp r0, #0
        0x00, 0x00, 0x50, 0xe3,
        // bne +0x10
        0x04, 0x00, 0x00, 0x1a,
        // ldr r0, [pc, #0xbc]
        0xbc, 0x00, 0x9f, 0xe5,
        // ldr r0, [pc, r0]
        0x00, 0x00, 0x9f, 0xe7,
        // bl <lazy init> (PC-relative, unique to this function)
        0xa7, 0xad, 0xf7, 0xeb,
    ).map { it.toByte() }.toByteArray(),
    stub = intArrayOf(
        0x01, 0x00, 0xa0, 0xe3, // mov r0, #1
        0x1e, 0xff, 0x2f, 0xe1, // bx lr
    ).map { it.toByte() }.toByteArray(),
)

/**
 * ARM 64-bit variant.
 *
 * Signature: 16 bytes of the prologue are already unique in this binary (the ADRP that loads a
 * nearby page address makes the fingerprint position-dependent).
 *
 * Stub: `movz x0, #1 ; ret`.
 */
private val ARM64_V8A = SubscribedTarget(
    libPath = "lib/arm64-v8a/libil2cpp.so",
    signature = intArrayOf(
        0xfe, 0x0f, 0x1e, 0xf8, // str  x30, [sp, #-0x20]!
        0xf4, 0x4f, 0x01, 0xa9, // stp  x20, x19, [sp, #0x10]
        0x14, 0x3d, 0x01, 0x90, // adrp x20, +0x27a000 (static page)
        0xf3, 0x03, 0x00, 0xaa, // mov  x19, x0
    ).map { it.toByte() }.toByteArray(),
    stub = intArrayOf(
        0x20, 0x00, 0x80, 0xd2, // movz x0, #1
        0xc0, 0x03, 0x5f, 0xd6, // ret
    ).map { it.toByte() }.toByteArray(),
)

private val TARGETS = listOf(ARM64_V8A, ARMV7A)

/**
 * Pixel Art gates every paid feature (premium pictures, premium books, the no-ads state, trial
 * perks, no-watermark export) behind one flag in its C# code: IAPWrapper.get_NoAds /
 * IAPWrapper.get_Subscribed. get_NoAds is just a four-byte tail-call trampoline to get_Subscribed,
 * so patching get_Subscribed to always return true propagates to every caller.
 *
 * All of that is C# compiled by il2cpp into libil2cpp.so, so this patch edits the AOT code
 * directly: the first bytes of the function (a unique prologue-anchor signature) are replaced
 * with a "return true" stub, and the rest of the body is left untouched (now dead code).
 *
 * The APK ships as a split bundle whose single ABI config APK is either arm64-v8a (APKMirror) or
 * armeabi-v7a (APKPure). The patch finds whichever libil2cpp.so is present and patches that one.
 *
 * Fingerprints only find methods of the bytecode, so the native code is found by its bytes, and
 * the patch fails if the signature is not present exactly once in the matching libil2cpp.so.
 */
@Suppress("unused")
val unlockPremiumPatch = patch(
    name = "Unlock premium",
    description = "Unlocks every premium feature of the game (premium pictures and books, " +
        "no-ads state, trial perks) by making IAPWrapper.get_Subscribed return true in " +
        "libil2cpp.so. Works on arm64-v8a and armeabi-v7a builds.",
    default = true
) {
    compatibleWith(COMPATIBILITY_PIXEL_ART)

    execute {
        val target = TARGETS.firstOrNull { resourceFile(it.libPath).exists() }
            ?: throw PatchException(
                "No libil2cpp.so found at any supported ABI path (${TARGETS.joinToString { it.libPath }})."
            )

        val lib = resourceFile(target.libPath)
        val bytes = lib.readBytes()

        val index = bytes.indexOf(target.signature)
        if (index == -1) {
            throw PatchException(
                "IAPWrapper.get_Subscribed prologue not found in ${target.libPath}. Unsupported app version."
            )
        }
        if (bytes.indexOf(target.signature, index + 1) != -1) {
            throw PatchException(
                "IAPWrapper.get_Subscribed prologue signature is not unique in ${target.libPath}."
            )
        }

        target.stub.copyInto(bytes, index)
        lib.writeBytes(bytes)
    }
}

private fun ByteArray.indexOf(pattern: ByteArray, from: Int = 0): Int {
    outer@ for (i in from..size - pattern.size) {
        for (j in pattern.indices) {
            if (this[i + j] != pattern[j]) continue@outer
        }
        return i
    }
    return -1
}
