package app.ytvr.patches.playability

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.extensions.newLabel
import app.morphe.patcher.patch.bytecodePatch
import app.ytvr.patches.shared.Constants.COMPATIBILITY_YOUTUBE_XR
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction20t
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

/**
 * The binder token GMS's `IGmsServiceBroker` answers to, and the two string literals that make the
 * one client method holding them unambiguous inside the app. Both are framework-owned literals, so
 * R8 cannot rename them across versions.
 */
private const val BROKER_TOKEN = "com.google.android.gms.common.internal.IGmsServiceBroker"
private const val BROKER_FAILURE_LOG = "IGmsServiceBroker.getService failed"
private const val CLIENT_TAG = "GmsClient"

/**
 * Matches the single method that performs `IGmsServiceBroker` transaction `0x2e`
 * (`getService`) and logs the graceful-failure line. Measured on stock XR 1.91.10
 * (`smali_classes2/hdk.smali`, method `r(Lhel;Ljava/util/Set;)V`, the decode of the store base
 * APK): it is the only method in all five dex files holding both strings, and the only one
 * pairing them with the adjacent `move-exception vX` / `throw vX` handler described below.
 */
private val gmsServiceBrokerFingerprint = Fingerprint(
    strings = listOf(BROKER_TOKEN, BROKER_FAILURE_LOG),
)

/**
 * Keeps a refused Play-services package check from killing playback.
 *
 * YouTube asks `IGmsServiceBroker.getService` for GMS services, and GMS answers the request for the
 * attestation-adjacent client with a `SecurityException` whose message carries the caller's APK hash
 * (`PackageVerificationRslt: not allowed: pkg=..., sha256=..., atk=false`) when that hash is not
 * Google's own. The stock client's own handler table makes this fatal on purpose: the
 * `SecurityException` catch is exactly `move-exception v0` / `throw v0`, which rethrows onto the
 * handler thread and crashes the process at the start of playback. Every other failure the same
 * method already handles gracefully — `RemoteException` and generic `RuntimeException` log
 * "IGmsServiceBroker.getService failed" and mark the client disconnected, which is the state a
 * device without Play services is in anyway.
 *
 * This patch turns the rethrow into a branch to that already-existing graceful handler, so a
 * refused verification costs only the GMS-backed feature, the same as on Quest where no Play
 * services answers at all. It changes one instruction and adds no code path: the target handler
 * releases the method's monitor through its normal fall-through, so the branch cannot leak the
 * lock the way stubbing the handler into a plain `return-void` would.
 */
@Suppress("unused")
val packageVerificationBypassPatch = bytecodePatch(
    name = "Bypass package verification",
    description = "Keeps the app playing when Play services refuses this build's signature. " +
        "A patched clone is signed differently from Google's build, and YouTube's client treats " +
        "that refusal as a crash. With this patch it costs only the Play-services-backed extras, " +
        "like on devices without Play services.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_XR)

    execute {
        val method = gmsServiceBrokerFingerprint.method
        val instructions = method.implementation!!.instructions.toList()

        fun isSuppressedRethrow(i: Int): Boolean = instructions[i].opcode == Opcode.MOVE_EXCEPTION &&
            i + 1 < instructions.size &&
            instructions[i + 1].opcode == Opcode.THROW &&
            (instructions[i] as OneRegisterInstruction).registerA ==
            (instructions[i + 1] as OneRegisterInstruction).registerA

        val rethrows = instructions.indices.filter(::isSuppressedRethrow)
        require(rethrows.size == 1) {
            "expected exactly one move-exception/throw pair in the GMS broker method, found " +
                "${rethrows.size}: the handler table changed shape, refusing to guess"
        }
        val throwIndex = rethrows[0] + 1

        // The graceful path is the first `move-exception` whose next instruction loads the
        // "GmsClient" tag for the failure log. On stock 1.91.10 that is `catch_0`, which the dead-object
        // handler shares the log with — the pair above always sits behind it.
        val gracefulIndex = instructions.indices.firstOrNull { i ->
            instructions[i].opcode == Opcode.MOVE_EXCEPTION &&
                i + 1 < instructions.size &&
                instructions[i + 1].opcode == Opcode.CONST_STRING &&
                ((instructions[i + 1] as ReferenceInstruction).reference as StringReference).string == CLIENT_TAG
        } ?: error("no GmsClient-tagged failure handler in the GMS broker method")
        require(gracefulIndex < throwIndex) {
            "graceful handler at $gracefulIndex is not ahead of the rethrow at $throwIndex"
        }

        // Branch to the instruction AFTER that handler's `move-exception`, not its entry: the verifier
        // rejects a `move-exception` reached by ordinary control flow ("invalid use of move-exception",
        // measured as a VerifyError rejecting the whole class on the device 2026-11-20 — a green patch
        // run shipped a dead app). Landing past it is safe: our own handler has already run its
        // `move-exception` into the same register the log call reads, so the Throwable is in place
        // either way, and the rest of the handler body overwrites its other registers before use.
        method.replaceInstruction(
            throwIndex,
            BuilderInstruction20t(Opcode.GOTO_16, method.newLabel(gracefulIndex + 1)),
        )
    }
}
