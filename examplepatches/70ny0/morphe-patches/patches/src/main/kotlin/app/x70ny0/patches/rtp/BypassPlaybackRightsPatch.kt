package app.x70ny0.patches.rtp

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.matchAllMethodIndicesForEach
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

// Removes the client-side rights checks that show the "Sem direitos de transmissao online" screen
// and route playback to the error image. ag/d is the app's rights/VAST helper (obfuscated, pinned
// to 1.0.70): b builds the VAST ad URL (now empty) and d returns the rights result (now allowed).
// ag/d.k is the global "rights blocked" flag, forced false at every read site.
@Suppress("unused")
val bypassPlaybackRightsPatch = patch(
    name = "Bypass playback rights check",
    description = "Treats every title as having online broadcast rights, so playback is never " +
        "blocked by the client-side rights screen.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_RTP_TV)

    execute {
        // VAST ad URL builder returns an empty string.
        Fingerprint(
            definingClass = "Lag/d;",
            name = "b",
            returnType = "Ljava/lang/String;",
            parameters = listOf(
                "Ljava/lang/String;",
                "Ljava/lang/String;",
                "Ljava/lang/String;",
                "Ljava/lang/String;",
                "Ljava/util/HashMap;",
            ),
        ).method.addInstructions(0, "const-string v0, \"\"\nreturn-object v0")

        // Rights helper returns a result marked allowed (a = true) with an empty message.
        Fingerprint(
            definingClass = "Lag/d;",
            name = "d",
            returnType = "Lag/j;",
            parameters = listOf("Ljava/lang/String;"),
        ).method.addInstructions(
            0,
            """
                new-instance v0, Lag/j;
                invoke-direct {v0}, Ljava/lang/Object;-><init>()V
                const/4 v1, 0x1
                iput-boolean v1, v0, Lag/j;->a:Z
                const-string v1, ""
                iput-object v1, v0, Lag/j;->b:Ljava/lang/String;
                return-object v0
            """.trimIndent(),
        )

        // Force the global "rights blocked" flag to false wherever it is read.
        fieldAccess(
            definingClass = "Lag/d;",
            name = "k",
            type = "Z",
            opcode = Opcode.SGET_BOOLEAN,
        ).matchAllMethodIndicesForEach { index ->
            val register = getInstruction<OneRegisterInstruction>(index).registerA
            replaceInstruction(index, "const/16 v$register, 0x0")
        }
    }
}
