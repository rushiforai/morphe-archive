package app.southstar21.patches.youtubemusic.misc.litho

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.southstar21.patches.youtubemusic.misc.extension.youTubeMusicSharedExtensionPatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val FILTER_CLASS =
    "Lapp/southstar21/extension/youtubemusic/litho/ComponentFilter;"

/**
 * Lets the extension swap Litho components for empty ones, by their path and data. One hook
 * for every patch that needs it (the extension's ComponentFilter asks each), as two hooks
 * before the same return would skip each other.
 */
val youTubeMusicComponentFilterPatch = bytecodePatch {
    dependsOn(youTubeMusicSharedExtensionPatch)

    execute {
        val emptyBuilder = EmptyComponentBuilderFingerprint.method
        val emptyField = classDefBy(emptyBuilder.returnType).fields.singleOrNull()
            ?: throw PatchException("Couldn't find the empty component")
        val encode = ElementEncodeFingerprint.method

        // Each component YouTube Music builds from its server data, once built: the extension
        // sees its path (from the conversion context) and its component context (which knows the
        // activity, so the page being built) and, when a patch may hide it or wants to read it,
        // its data. A component it hides is swapped for an empty one. YouTube Music's
        // own code still runs in full, so nothing it keeps track of goes missing. The method
        // keeps its one return, where Morphe's Litho filter hooks it too.
        ComponentCreateFingerprint.method.apply {
            val returnIndex = instructions.indexOfLast { it.opcode == Opcode.RETURN_OBJECT }
            if (returnIndex < 0) throw PatchException("Couldn't find where components are returned")
            val returned = (instructions[returnIndex] as OneRegisterInstruction).registerA
            val (context, buffer) = (0..15).filter { it != returned }.take(2)
            val setEmpty = if (returned < 16) {
                "iget-object v$returned, v$buffer, $emptyField"
            } else {
                "iget-object v$buffer, v$buffer, $emptyField\nmove-object/from16 v$returned, v$buffer"
            }
            // Branches jump right to the return, so it's replaced in place: they run this too.
            replaceInstruction(returnIndex, "move-object/from16 v$context, p2")
            addInstructions(
                returnIndex + 1,
                """
                    move-object/from16 v$buffer, p1
                    invoke-static { v$context, v$buffer }, $FILTER_CLASS->mayHide(Ljava/lang/Object;Ljava/lang/Object;)Z
                    move-result v$buffer
                    if-eqz v$buffer, :keep

                    move-object/from16 v$buffer, p3
                    instance-of v$context, v$buffer, ${encode.definingClass}
                    if-eqz v$context, :no_data
                    check-cast v$buffer, ${encode.definingClass}
                    invoke-virtual { v$buffer }, $encode
                    move-result-object v$buffer
                    goto :check
                    :no_data
                    const/4 v$buffer, 0x0
                    :check
                    move-object/from16 v$context, p2
                    invoke-static { v$context, v$buffer }, $FILTER_CLASS->hide(Ljava/lang/Object;[B)Z
                    move-result v$buffer
                    if-eqz v$buffer, :keep

                    move-object/from16 v$buffer, p1
                    invoke-static { v$buffer }, $emptyBuilder
                    move-result-object v$buffer
                    $setEmpty
                    :keep
                    return-object v$returned
                """,
            )
        }
    }
}
