package app.morphe.patches.nicovideo.player

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.intOption
import app.morphe.patcher.patch.patch
import app.morphe.patches.nicovideo.shared.Constants.COMPATIBILITY_NICOVIDEO
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/**
 * The per-frame comment state updater (`q01.f(J)V` in 9.22.1) that adds
 * newly active comments to each layer's display list and evicts the oldest
 * active comment whenever the list exceeds 40 entries:
 *
 *     list.add(comment);
 *     if (list.size() > 40) {
 *         evicted.add(list.get(0));
 *         list.remove(0);
 *     }
 *
 * Anchor design: zero obfuscated names — combines the `(J)V` instance
 * signature with the ordered standard-library calls and literal `40` +
 * `if-le` of the eviction block.
 */
object CommentDisplayLimitFingerprint : Fingerprint(
    isStatic = false,
    returnType = "V",
    parameters = listOf("J"),
    filters = listOf(
        methodCall(
            definingClass = "Ljava/util/List;",
            name = "add",
            parameters = listOf("Ljava/lang/Object;"),
            returnType = "Z",
        ),
        methodCall(
            definingClass = "Ljava/util/List;",
            name = "size",
            parameters = listOf(),
            returnType = "I",
        ),
        literal(40),
        opcode(Opcode.IF_LE),
        methodCall(
            definingClass = "Ljava/util/List;",
            name = "get",
            parameters = listOf("I"),
            returnType = "Ljava/lang/Object;",
        ),
        methodCall(
            definingClass = "Ljava/util/ArrayList;",
            name = "add",
            parameters = listOf("Ljava/lang/Object;"),
            returnType = "Z",
        ),
        methodCall(
            definingClass = "Ljava/util/List;",
            name = "remove",
            parameters = listOf("I"),
            returnType = "Ljava/lang/Object;",
        ),
    ),
)

/**
 * Adjustable max displayed comments.
 *
 * Stock Niconico Android caps each comment layer's active display list at
 * 40 items (`if (list.size() > 40)`), evicting the oldest comment before it
 * finishes scrolling off the left edge whenever more than 40 comments arrive
 * within a ~4-5s window.
 *
 * This patch replaces the hardcoded literal `40` with the user-configured
 * limit (default 100, matching the desktop web player's standard cap).
 */
@Suppress("unused")
val maxDisplayedCommentsPatch = patch(
    name = "Adjustable max displayed comments",
    description = "Allows the number of comments displayed on the screen (default: 40) to be changed.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_NICOVIDEO)

    val maxCommentsOption = intOption(
        key = "maxComments",
        default = 100,
        title = "Max displayed comments",
        description = "Maximum number of comments displayed on the screen (default: 40). Excessively high values may cause performance issues.",
        required = false,
    ) {
        it != null && it in 1..200
    }

    execute {
        val maxComments = maxCommentsOption.value ?: 100
        if (maxComments !in 1..200) {
            throw PatchException(
                "Max displayed comments must be between 1 and 200, but was $maxComments",
            )
        }

        val method = CommentDisplayLimitFingerprint.method
        val instructions = method.implementation!!.instructions

        fun methodRefAt(i: Int): MethodReference? =
            (instructions[i] as? ReferenceInstruction)?.reference as? MethodReference

        // Match the exact eviction pattern:
        //   invoke-interface { vList }, Ljava/util/List;->size()I
        //   move-result vSize
        //   const/16 vCap, 0x28          (or const vCap, 0x28)
        //   if-le vSize, vCap, :skip
        // followed by List.get(I) and List.remove(I).
        val capSites = mutableListOf<Pair<Int, Int>>()
        for (i in 0 until instructions.size - 3) {
            val sizeRef = methodRefAt(i) ?: continue
            if (sizeRef.definingClass != "Ljava/util/List;" ||
                sizeRef.name != "size" ||
                sizeRef.parameterTypes.isNotEmpty() ||
                sizeRef.returnType != "I"
            ) {
                continue
            }

            val moveRes = instructions[i + 1]
            if (moveRes.opcode != Opcode.MOVE_RESULT) continue
            val sizeReg = (moveRes as OneRegisterInstruction).registerA

            val constInstr = instructions[i + 2]
            val lit = (constInstr as? WideLiteralInstruction)?.wideLiteral ?: continue
            if (lit != 40L) continue
            val capReg = (constInstr as OneRegisterInstruction).registerA

            val branch = instructions[i + 3]
            if (branch.opcode != Opcode.IF_LE) continue
            val twoReg = branch as TwoRegisterInstruction
            if (twoReg.registerA != sizeReg || twoReg.registerB != capReg) continue

            val windowEnd = minOf(i + 12, instructions.size)
            val hasGet = (i + 4 until windowEnd).any { j ->
                val ref = methodRefAt(j)
                ref?.definingClass == "Ljava/util/List;" &&
                    ref.name == "get" &&
                    ref.parameterTypes == listOf("I")
            }
            val hasRemove = (i + 4 until windowEnd).any { j ->
                val ref = methodRefAt(j)
                ref?.definingClass == "Ljava/util/List;" &&
                    ref.name == "remove" &&
                    ref.parameterTypes == listOf("I")
            }
            if (!hasGet || !hasRemove) continue

            capSites += (i + 2) to capReg
        }

        if (capSites.size != 1) {
            throw PatchException(
                "expected exactly 1 active-comment cap (40) site in comment update method, found ${capSites.size}",
            )
        }

        val (constIdx, capReg) = capSites.single()
        method.replaceInstruction(constIdx, "const v$capReg, $maxComments")
    }
}
