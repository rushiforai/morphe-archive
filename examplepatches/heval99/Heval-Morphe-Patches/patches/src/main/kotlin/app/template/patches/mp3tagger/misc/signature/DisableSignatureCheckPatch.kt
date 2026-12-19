package app.template.patches.mp3tagger.misc.signature

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.rawResourcePatch
import app.template.patches.shared.Constants.COMPATIBILITY_MP3TAGGER
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val AUTH = "Lhelpers/Auth;"
private const val IS_ORIGINAL = "isOriginal"
private const val CONTEXT = "Landroid/content/Context;"

private const val TAGLIB_ARM64 = "lib/arm64-v8a/libtaglib.so"
private const val TAGLIB_ARM64_LENGTH = 1_259_320

// libtaglib.so 2.4.8/810, file offset 0xf37e4 (FUN_001f37e4, the write-process license gate; its
// only caller is FUN_001f699c). The gate reads the APK signer certificate SHA-256 from
// ApplicationInfo.sourceDir and compares it with the original 538fbf04...f6d8; when it differs,
// every tag write stops with errorCode 24, which the app surfaces as the unlicensed save dialog
// (issue #261). The first six instructions of the function are unique in this library:
// stp x29,x30,[sp,#-0x40]!; stp x24,x23,[sp,#0x10]; stp x22,x21,[sp,#0x20];
// stp x20,x19,[sp,#0x30]; mov x29,sp; cbz x1,0x1f3894
private val WRITE_GATE_PROLOGUE = hexBytes("fd7bbca9f85f01a9f65702a9f44f03a9fd030091e10400b4")
private const val WRITE_GATE_OFFSET = 0x0F37E4

// mov w0, #1; ret -- the gate always answers true, and the stack frame is never built.
private val WRITE_GATE_ALWAYS_ALLOW = hexBytes("20008052c0035fd6")

private fun hexBytes(hex: String): ByteArray {
    require(hex.length % 2 == 0) { "odd hex length" }
    return ByteArray(hex.length / 2) { hex.substring(it * 2, it * 2 + 2).toInt(16).toByte() }
}

private fun ByteArray.indexOfSequence(sequence: ByteArray): List<Int> {
    val hits = mutableListOf<Int>()
    var i = 0
    while (i + sequence.size <= size) {
        if (sequence.indices.all { this[i + it] == sequence[it] }) hits += i
        i += 4
    }
    return hits
}

// The Java call-site patch clears the launch dialog, but tag saving runs a separate native gate in
// libtaglib.so (helpers.Auth.isOriginal is handled by the bytecode patch below). The native gate
// hashes the signing certificate straight from the APK file, so it cannot be reached from DEX and
// must be rewritten in the library itself; the patch pins the library length, uniqueness and exact
// file offset before touching any byte.
private val disableNativeSignatureCheckPatch = rawResourcePatch {
    compatibleWith(COMPATIBILITY_MP3TAGGER)

    execute {
        val lib = get(TAGLIB_ARM64)
        if (!lib.exists()) {
            throw PatchException("$TAGLIB_ARM64 not found. Patch the arm64 APK, not another split.")
        }
        val bytes = lib.readBytes()
        if (bytes.size != TAGLIB_ARM64_LENGTH) {
            throw PatchException(
                "$TAGLIB_ARM64 has ${bytes.size} bytes, expected $TAGLIB_ARM64_LENGTH. " +
                    "This library is not the build the patch was written for.",
            )
        }
        val hits = bytes.indexOfSequence(WRITE_GATE_PROLOGUE)
        val hit = hits.singleOrNull()
            ?: throw PatchException(
                "Expected exactly one native write-signature gate site in $TAGLIB_ARM64, " +
                    "found ${hits.size}. This library is not the build the patch was written for.",
            )
        if (hit != WRITE_GATE_OFFSET) {
            throw PatchException(
                "Native write-signature gate in $TAGLIB_ARM64 matched at file offset " +
                    "0x${hit.toString(16)}, expected 0x${WRITE_GATE_OFFSET.toString(16)}. " +
                    "This library is not the build the patch was written for.",
            )
        }
        val patched = bytes.copyOf()
        WRITE_GATE_ALWAYS_ALLOW.copyInto(patched, hit)
        lib.writeBytes(patched)
    }
}

// helpers.Auth.isOriginal(Context) is native, so the shared "Spoof signature" patch (which rewrites
// PackageManager.getPackageInfo call sites) cannot make it answer true. The app calls it from
// exactly one place, the startup coroutine's state machine; replacing that call with a true result
// clears the "not an original version" dialog. The dependent native patch does the same for the
// libtaglib.so tag-write gate.
@Suppress("unused")
val disableSignatureCheckPatch = bytecodePatch(
    name = "Disable signature check",
    description = "Stops the \"not an original version\" launch block and the license error when saving tags.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MP3TAGGER)

    dependsOn(disableNativeSignatureCheckPatch)

    execute {
        val auth = classDefBy(AUTH)
        val nativeCheck = auth.methods.singleOrNull {
            it.name == IS_ORIGINAL && it.returnType == "Z" &&
                it.parameterTypes.map(CharSequence::toString) == listOf(CONTEXT)
        } ?: throw PatchException("$AUTH has no $IS_ORIGINAL($CONTEXT)Z")
        if (!AccessFlags.NATIVE.isSet(nativeCheck.accessFlags)) {
            throw PatchException(
                "$AUTH->$IS_ORIGINAL is no longer native; use the shared Spoof signature patch instead",
            )
        }

        // Collect first: mutable classes cannot be mutated while they are being iterated.
        val calls = mutableListOf<Pair<String, Method>>()
        classDefForEach { classDef ->
            for (method in classDef.methods) {
                val implementation = method.implementation ?: continue
                if (implementation.instructions.any { it.isOriginalityCall() }) {
                    calls += classDef.type to method
                }
            }
        }
        if (calls.size != 1) {
            throw PatchException(
                "expected exactly one $AUTH->$IS_ORIGINAL call, found ${calls.size}" +
                    calls.joinToString("") { " ${it.first}->${it.second.name}" },
            )
        }

        val (owner, stockMethod) = calls.single()
        val method = mutableClassDefBy(owner).methods.singleOrNull {
            it.name == stockMethod.name && it.returnType == stockMethod.returnType &&
                it.parameterTypes.map(CharSequence::toString) ==
                stockMethod.parameterTypes.map(CharSequence::toString)
        } ?: throw PatchException("$owner->${stockMethod.name} disappeared")

        val instructions = method.implementation?.instructions?.toList()
            ?: throw PatchException("$owner->${method.name} has no code")
        val callSites = instructions.withIndex().filter { (_, instruction) -> instruction.isOriginalityCall() }
        if (callSites.size != 1) {
            throw PatchException("$owner->${method.name} has ${callSites.size} $IS_ORIGINAL calls, expected one")
        }
        val at = callSites.single().index
        val next = instructions.getOrNull(at + 1)
        if (next?.opcode != Opcode.MOVE_RESULT) {
            throw PatchException("$owner->${method.name}: the $IS_ORIGINAL call is not followed by move-result")
        }
        val result = (next as OneRegisterInstruction).registerA
        if (result > 255) {
            throw PatchException("$owner->${method.name}: result register v$result is too high")
        }
        method.replaceInstruction(at, if (result < 16) "const/4 v$result, 0x1" else "const/16 v$result, 0x1")
        method.replaceInstruction(at + 1, "nop")
    }
}

private fun Instruction.isOriginalityCall(): Boolean {
    val call = (this as? ReferenceInstruction)?.reference as? MethodReference ?: return false
    return (opcode == Opcode.INVOKE_STATIC || opcode == Opcode.INVOKE_STATIC_RANGE) &&
        call.definingClass == AUTH && call.name == IS_ORIGINAL && call.returnType == "Z" &&
        call.parameterTypes.map(CharSequence::toString) == listOf(CONTEXT)
}
