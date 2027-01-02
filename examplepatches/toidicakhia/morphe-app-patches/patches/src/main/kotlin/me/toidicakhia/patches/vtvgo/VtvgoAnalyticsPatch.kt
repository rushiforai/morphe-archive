package me.toidicakhia.patches.vtvgo

import app.morphe.patcher.patch.*

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.matchSingle
import app.morphe.util.indexOfFirstInstructionOrThrow
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import me.toidicakhia.patches.shared.Constants.VTVGO_COMPATIBILITY

@Suppress("unused")
val vtvgoDisableAnalyticsPatch = patch(name = "Disable analytics / telemetry",
    description = "Disables Firebase, Sentry and Facebook analytics and telemetry.", default = true) {
    compatibleWith(VTVGO_COMPATIBILITY)
    dependsOn(vtvgoAnalyticsManifestPatch)
    dependsOn(vtvgoSentryDsnHexPatch)

    execute {
        // The Firebase Flutter plugin funnels every set*CollectionEnabled call
        // through one synthetic Runnable. Its constructor argument is copied to
        // the boolean field "I"; overwriting that register with 0 keeps
        // Analytics, Crashlytics and Performance disabled for the whole process.
        FirebaseCollectionToggleFingerprint.matchSingle().method.apply {
            val flagIndex = indexOfFirstInstructionOrThrow {
                opcode == Opcode.IGET_BOOLEAN &&
                    getReference<FieldReference>()?.let { reference ->
                        reference.definingClass == "Lvs1;" && reference.name == "I"
                    } == true
            }
            val flagRegister = getInstruction<OneRegisterInstruction>(flagIndex).registerA
            val instruction = if (flagRegister < 16) {
                "const/4 v$flagRegister, 0x0"
            } else {
                "const/16 v$flagRegister, 0x0"
            }
            addInstruction(flagIndex + 1, instruction)
        }

        // Firebase DataTransport's CCT backend uploads queued batches
        // (Firebase Analytics/Crashlytics sessions and Play Billing logs) to
        // firebaselogging.googleapis.com. Returning a local 200 BackendResponse
        // (Lmb0) from the merged HTTP uploader makes the scheduler drop the
        // queue without opening a connection, like the CctTransportBackend stub
        // in the Cloudflare WARP analytics patch.
        VtvgoCctUploadFingerprint.matchSingle().method.addInstructions(
            0,
            """
                new-instance v0, Lmb0;
                const/16 v1, 0xc8
                const/4 v2, 0x0
                const-wide/16 v3, 0x0
                invoke-direct {v0, v1, v2, v3, v4}, Lmb0;-><init>(ILjava/net/URL;J)V
                return-object v0
            """.trimIndent(),
        )
    }
}
