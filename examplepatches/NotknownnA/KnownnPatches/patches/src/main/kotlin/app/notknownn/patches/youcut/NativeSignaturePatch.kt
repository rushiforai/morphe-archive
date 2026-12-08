package app.notknownn.patches.youcut

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.notknownn.patches.youcut.Constants.COMPATIBILITY_YOUCUT

// The library ships only in the arm64 split, but Morphe merges the split set before patching, so
// inside the merged APK it is the plain archive path. resourceFile() extracts archive entries that
// were never decoded to the working directory, native libraries included.
private const val ENGINE_LIBRARY = "lib/arm64-v8a/libisvideoengine.so"

// Size of the library in the 1.730.1226 build (`libisvideoengine.so`, SHA-256
// 912EF568...36F28EE). Used only as an identity check next to the opcode guard below.
private const val ENGINE_LIBRARY_SIZE = 793_424

// File offset of the instruction this patch overwrites. The ELF file offset equals the virtual
// address here, so the value is the same one the disassembly shows.
//
// JNI_OnLoad starts at 0x633F8 and, before returning JNI_VERSION_* at 0x634DC, calls the
// anti-tamper gate at 0x6F744:
//
//   0x634A8  ldr x0, [sp, #0x18]
//   0x634AC  bl  0x6F740          <- unrelated neighbour call, bytes A5 30 00 94
//   0x634B0  ldur x0, [x29, #-0x10]
//   0x634B4  bl  0x6F744          <- the gate call this patch neutralises
//   0x634B8  ldr x0, [sp, #0x18]  <- x0 is reloaded, the gate's result is never read
//
// The gate reads PackageManager.getPackageInfo(...).signatures, builds an X.509 certificate, MD5s
// it, compares the digest against a hardcoded allow-list and, on a mismatch, does
// kill(getpid(), SIGKILL) (0x6F790 -> 0x6F794 getpid, 0x6F798 mov w1, #9, 0x6F79C kill).
// Re-signing the APK always misses that allow-list, so System.loadLibrary("isvideoengine") kills
// the process from inside JNI_OnLoad, before any Java code could intervene.
private const val ANTI_TAMPER_CALL_OFFSET = 0x634B4

// `bl 0x6F744` as it appears in the file: little-endian ARM64 word 0x940030A4, i.e. bytes
// A4 30 00 94. The immediate is +0xC290 words, which resolves to 0x634B4 + 0x30A4 * 4 = 0x6F744.
// The exact bytes also tell this call apart from the adjacent `bl 0x6F740` at 0x634AC (A5 ...).
private val ANTI_TAMPER_CALL = byteArrayOf(0xA4.toByte(), 0x30, 0x00, 0x94.toByte())

// `nop` = word 0xD503201F, i.e. bytes 1F 20 03 D5.
//
// NOP is safe here because the gate call is a pure check: it returns nothing that JNI_OnLoad uses
// (x0 is overwritten on the very next instruction), and its only observable effect on a mismatch is
// the SIGKILL. With the call removed, JNI_OnLoad falls through to its normal epilogue and returns
// JNI_VERSION_*, exactly as on an officially signed build. Verified on a real device: the engine
// loads and plays video with these 4 bytes NOPed.
private val NOP = byteArrayOf(0x1F, 0x20, 0x03, 0xD5.toByte())

@Suppress("unused")
val youcutNativeSignaturePatch = patch(
    name = "Bypass native signature check",
    description = "Disables the anti-tamper gate inside libisvideoengine.so that kills the app " +
        "when the APK is re-signed.",
    default = true
) {
    compatibleWith(COMPATIBILITY_YOUCUT)

    execute {
        // Fetch the library. It is left in the archive by the patcher and only extracted on
        // request, which is what resourceFile() does for a native library.
        val engineLibrary = resourceFile(ENGINE_LIBRARY)

        // A missing entry means the arm64 split was not merged for this target, so there is no
        // arm64 gate to neutralise. Fail instead of skipping: a silently unpatched build still
        // gets SIGKILLed by the gate, and the user has no way to tell the difference.
        if (!engineLibrary.isFile) {
            throw PatchException(
                "Could not find $ENGINE_LIBRARY in the merged APK, so the native anti-tamper " +
                    "check cannot be bypassed. This patch needs the arm64-v8a build of YouCut."
            )
        }

        // Read the whole library (about 775 KiB) into memory, patch the copy, write it back once.
        val engineBytes = engineLibrary.readBytes()

        // Identity check. Another build, or one whose layout moved, must not be patched blindly.
        if (engineBytes.size != ENGINE_LIBRARY_SIZE) {
            throw PatchException(
                "Unexpected $ENGINE_LIBRARY size: expected $ENGINE_LIBRARY_SIZE bytes, found " +
                    "${engineBytes.size}. This patch was written for YouCut 1.730.1226."
            )
        }

        // Guard the call site: only overwrite the exact instruction the analysis identified.
        val antiTamperCall = engineBytes.copyOfRange(
            ANTI_TAMPER_CALL_OFFSET,
            ANTI_TAMPER_CALL_OFFSET + ANTI_TAMPER_CALL.size
        )

        if (!antiTamperCall.contentEquals(ANTI_TAMPER_CALL)) {
            val offset = ANTI_TAMPER_CALL_OFFSET.toString(16).uppercase()
            throw PatchException(
                "Unexpected bytes at file offset 0x$offset of $ENGINE_LIBRARY: expected " +
                    "${ANTI_TAMPER_CALL.toHexPairs()} (bl 0x6F744), found " +
                    "${antiTamperCall.toHexPairs()}. Refusing to patch a build where the " +
                    "anti-tamper call moved; re-verify the offset first."
            )
        }

        // Replace `bl 0x6F744` with `nop`, so JNI_OnLoad never runs the gate, then write the
        // library back into the APK.
        NOP.copyInto(engineBytes, ANTI_TAMPER_CALL_OFFSET)
        engineLibrary.writeBytes(engineBytes)
    }
}

/** Space-separated uppercase hex pairs, as used in the guard's error message. */
private fun ByteArray.toHexPairs(): String =
    joinToString(" ") { byte -> (byte.toInt() and 0xFF).toString(16).padStart(2, '0').uppercase() }
