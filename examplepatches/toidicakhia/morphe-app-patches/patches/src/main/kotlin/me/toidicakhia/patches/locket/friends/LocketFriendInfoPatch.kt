package me.toidicakhia.patches.locket.friends

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import me.toidicakhia.patches.locket.*
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private object UserDeserializerFingerprint : Fingerprint(definingClass = "Lyc5;", name = "c",
    parameters = listOf("Lwz3;"), returnType = "Ljava/lang/Object;")

private object FirestoreProfileParserFingerprint : Fingerprint(definingClass = "Llz3;", name = "D",
    parameters = listOf("Ljava/lang/String;"), returnType = "Lmm0;")

private object CachedProfileParserFingerprint : Fingerprint(definingClass = "Lq5c;", name = "a",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;"), returnType = "Lad5;")

private const val FRIEND_INFO =
    "Lme/toidicakhia/extension/locket/friends/LocketFriendInfo;"

@Suppress("unused")
val locketFriendInfoPatch = bytecodePatch(
    name = "Friend list username, UID & user info",
    description = "Shows each friend's @username and UID in the Friends list; tap to view full user info and copy UID/username.",
    default = true,
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.FRIENDS)
    dependsOn(locketExtraMenuPatch)
    extendWith("extensions/extension.mpe")

    execute {
        val deser = UserDeserializerFingerprint.matchSingle().method
        val deserReturns = deser.instructions.toList()
            .mapIndexedNotNull { index, insn ->
                if (insn.opcode == Opcode.RETURN_OBJECT) {
                    index to (insn as OneRegisterInstruction).registerA
                } else {
                    null
                }
            }
        if (deserReturns.isEmpty()) {
            throw PatchException("Could not find return-object in Lyc5;->c.")
        }
        for ((index, retReg) in deserReturns.asReversed()) {
            deser.addInstructions(
                index,
                """
                    invoke-static/range {v$retReg .. v$retReg}, $FRIEND_INFO->recordUser(Ljava/lang/Object;)V
                """.trimIndent(),
            )
        }

        val parser = FirestoreProfileParserFingerprint.matchSingle().method
        val parserReturns = parser.instructions.toList()
            .mapIndexedNotNull { index, insn ->
                if (insn.opcode == Opcode.RETURN_OBJECT) {
                    index to (insn as OneRegisterInstruction).registerA
                } else {
                    null
                }
            }
        if (parserReturns.isEmpty()) {
            throw PatchException("Could not find return-object in Llz3;->D.")
        }
        for ((index, parsedReg) in parserReturns.asReversed()) {
            parser.addInstructions(
                index,
                """
                    invoke-static/range {v$parsedReg .. v$parsedReg}, $FRIEND_INFO->recordParsedUser(Ljava/lang/Object;)V
                """.trimIndent(),
            )
        }

        val cachedParser = CachedProfileParserFingerprint.matchSingle().method
        val cachedReturns = cachedParser.instructions.toList()
            .mapIndexedNotNull { index, insn ->
                if (insn.opcode == Opcode.RETURN_OBJECT) {
                    index to (insn as OneRegisterInstruction).registerA
                } else {
                    null
                }
            }
        if (cachedReturns.isEmpty()) {
            throw PatchException("Could not find return-object in Lq5c;->a.")
        }
        for ((index, register) in cachedReturns.asReversed()) {
            cachedParser.addInstructions(
                index,
                """
                    invoke-static/range {v$register .. v$register}, $FRIEND_INFO->recordUser(Ljava/lang/Object;)V
                """.trimIndent(),
            )
        }

        val onCreate = LocketMainActivityOnCreateFingerprint.matchSingle().method
        val onCreateRet = lastReturnVoidIndex(onCreate, "MainActivity.onCreate")
        onCreate.addInstruction(onCreateRet,
            "invoke-static/range {p0 .. p0}, $FRIEND_INFO->install(Landroid/app/Activity;)V")
    }
}
