package app.zdrgon.patches.pikaspot.misc

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructionsOrNull
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.zdrgon.patches.pikaspot.shared.Constants.COMPATIBILITY_PIKASPOT
import app.zdrgon.patches.pikaspot.shared.Strings
import app.zdrgon.util.getReference
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import java.util.logging.Logger

private const val HOLDER_CLASS = "Lvt/b;"
private const val BOOLEAN_STATE_CLASS = "Ljl/c;"
private const val MUTABLE_STATE_CLASS = "Lg1/l1;"
private const val USER_INFO_CLASS = "Llm/u;"
private const val LIFETIME_VALIDITY = "0x2dec1f42c00L"

@Suppress("unused")
val enableLifetimeVipPatch = bytecodePatch(
    name = Strings.UNLOCK_PREMIUM_NAME,
    description = Strings.UNLOCK_PREMIUM_DESCRIPTION,
    default = true
) {
    compatibleWith(COMPATIBILITY_PIKASPOT)

    execute {
        val logger = Logger.getLogger(this::class.java.name)

        VipTokenIngestFingerprint.method.addInstructions(
            0,
            """
                sget-object v0, $HOLDER_CLASS->g:$BOOLEAN_STATE_CLASS
                const/4 v1, 0x1
                invoke-virtual {v0, v1}, $BOOLEAN_STATE_CLASS->g(Z)V
                sget-object v0, $HOLDER_CLASS->h:$BOOLEAN_STATE_CLASS
                invoke-virtual {v0, v1}, $BOOLEAN_STATE_CLASS->g(Z)V
                const-wide v2, $LIFETIME_VALIDITY
                invoke-static {v2, v3}, $HOLDER_CLASS->g(J)V
                return-void
            """.trimIndent()
        )
        logger.info(Strings.UNLOCK_PREMIUM_LOG_INGEST)

        val userMethod = UserIngestFingerprint.method
        val insns = userMethod.instructionsOrNull?.toList()
            ?: throw PatchException(Strings.UNLOCK_PREMIUM_ERROR)
        val tokenReads = insns.mapIndexedNotNull { index, insn ->
            if (insn.opcode != Opcode.IGET_OBJECT) {
                null
            } else {
                val reference = insn.getReference<FieldReference>()
                if (reference?.definingClass == USER_INFO_CLASS && reference.name == "e") {
                    index
                } else {
                    null
                }
            }
        }
        if (tokenReads.size != 1) {
            throw PatchException(Strings.UNLOCK_PREMIUM_ERROR)
        }
        userMethod.addInstructions(
            tokenReads[0],
            """
                sget-object v0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
                sget-object v1, $HOLDER_CLASS->e:$MUTABLE_STATE_CLASS
                invoke-virtual {v1, v0}, $MUTABLE_STATE_CLASS->setValue(Ljava/lang/Object;)V
                sget-object v0, $HOLDER_CLASS->g:$BOOLEAN_STATE_CLASS
                const/4 v1, 0x1
                invoke-virtual {v0, v1}, $BOOLEAN_STATE_CLASS->g(Z)V
                sget-object v0, $HOLDER_CLASS->h:$BOOLEAN_STATE_CLASS
                invoke-virtual {v0, v1}, $BOOLEAN_STATE_CLASS->g(Z)V
                const-wide v2, $LIFETIME_VALIDITY
                invoke-static {v2, v3}, $HOLDER_CLASS->g(J)V
                return-void
            """.trimIndent()
        )
        logger.info(Strings.UNLOCK_PREMIUM_LOG_USER)
    }
}
