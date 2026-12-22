package app.ezorith.patches.bing.wallpaper

import app.ezorith.patches.bing.shared.Constants.COMPATIBILITY_BING
import app.ezorith.patches.bing.settings.morpheSettingsExtensionPatch
import app.ezorith.patches.bing.settings.registerMorpheSetting
import app.ezorith.patches.bing.settings.skipIfDisabledSmali
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.findFreeRegister
import app.morphe.patcher.util.getReference
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val KEY = "always_show_todays_image"

@Suppress("unused")
val alwaysShowTodaysImagePatch = patch(
    name = "Always show today's image",
    description = "Makes the live wallpaper show Bing's image of the day, " +
        "instead of cycling back through the past week's images.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_BING)

    dependsOn(morpheSettingsExtensionPatch)

    execute {
        registerMorpheSetting(KEY)

        val method = WallpaperImageChosenFingerprint.method
        val implementation = method.implementation
            ?: throw PatchException("Wallpaper image selection method has no code")
        val instructions = implementation.instructions.toList()

        fun Instruction.stringOrNull() =
            if (opcode == Opcode.CONST_STRING || opcode == Opcode.CONST_STRING_JUMBO) {
                getReference<StringReference>()?.string
            } else {
                null
            }

        fun Instruction.fieldOrNull() =
            if (opcode == Opcode.IGET_OBJECT || opcode == Opcode.IGET_BOOLEAN) {
                getReference<FieldReference>()
            } else {
                null
            }

        // Both selection paths end by saving the chosen image's hash: the last "LastWallpaperHash".
        val saveHashIndex = instructions.indexOfLast { it.stringOrNull() == "LastWallpaperHash" }
        if (saveHashIndex < 0) throw PatchException("Could not find where the chosen image is saved")

        // Just before that, the hash is read from the chosen image: iget-object vX, vImage, Image->hash:String
        val readHashIndex = (saveHashIndex downTo 0).firstOrNull { index ->
            val instruction = instructions[index]
            instruction.opcode == Opcode.IGET_OBJECT &&
                instruction.fieldOrNull()?.type == "Ljava/lang/String;"
        } ?: throw PatchException("Could not find the chosen image")
        val imageRegister = (instructions[readHashIndex] as TwoRegisterInstruction).registerB
        val imageType = instructions[readHashIndex].fieldOrNull()!!.definingClass

        // The parameter (p1) holds the loaded images in a field that is cast to ArrayList on its first use.
        val p1 = implementation.registerCount - 1
        val listField = instructions.indices.firstNotNullOfOrNull { index ->
            val instruction = instructions[index]
            val field = instruction.fieldOrNull() ?: return@firstNotNullOfOrNull null
            val next = instructions.getOrNull(index + 1)
            val castsToList = next?.opcode == Opcode.CHECK_CAST &&
                next.getReference<TypeReference>()?.type ==
                "Ljava/util/ArrayList;"
            if (instruction.opcode == Opcode.IGET_OBJECT &&
                (instruction as TwoRegisterInstruction).registerB == p1 &&
                castsToList
            ) {
                field
            } else {
                null
            }
        } ?: throw PatchException("Could not find the loaded image list")
        val listFieldSmali = "${listField.definingClass}->${listField.name}:${listField.type}"

        // The image constructor stores Bing's "wp" flag (may be used as a wallpaper) in a boolean field.
        val constructor = WallpaperImageConstructorFingerprint.method
        if (constructor.definingClass != imageType) {
            throw PatchException("Image constructor is in ${constructor.definingClass}, expected $imageType")
        }
        val constructorInstructions = constructor.implementation!!.instructions.toList()
        val wpIndex = constructorInstructions.indexOfFirst {
            (it.opcode == Opcode.CONST_STRING || it.opcode == Opcode.CONST_STRING_JUMBO) &&
                it.getReference<StringReference>()?.string == "wp"
        }
        val eligibleField = constructorInstructions.drop(wpIndex).firstOrNull {
            it.opcode == Opcode.IPUT_BOOLEAN
        }?.getReference<FieldReference>()
            ?: throw PatchException("Could not find the image's wallpaper flag")
        val eligibleFieldSmali = "$imageType->${eligibleField.name}:Z"

        // Scratch registers that are not live where the code is inserted.
        // The instructions used here take 4-bit registers (v0-v15).
        val list = method.findFreeRegister(readHashIndex, imageRegister)
        val index = method.findFreeRegister(readHashIndex, imageRegister, list)
        val eligible = method.findFreeRegister(readHashIndex, imageRegister, list, index)
        val image = imageRegister
        if (listOf(list, index, eligible, image).any { it > 15 }) {
            throw PatchException("No free 4-bit registers where the wallpaper image is chosen")
        }

        // Replace the chosen image with the newest image that may be used as a wallpaper,
        // or the newest image if none may. When switched off in Morphe Settings, keep Bing's choice.
        method.addInstructions(
            readHashIndex,
            skipIfDisabledSmali(KEY, list, "done") + """
                iget-object v$list, p1, $listFieldSmali
                check-cast v$list, Ljava/util/ArrayList;
                invoke-virtual {v$list}, Ljava/util/ArrayList;->size()I
                move-result v$index

                :find_newest
                add-int/lit8 v$index, v$index, -0x1
                if-ltz v$index, :no_eligible_image
                invoke-virtual {v$list, v$index}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;
                move-result-object v$image
                check-cast v$image, $imageType
                iget-boolean v$eligible, v$image, $eligibleFieldSmali
                if-eqz v$eligible, :find_newest
                goto :done

                :no_eligible_image
                invoke-virtual {v$list}, Ljava/util/ArrayList;->size()I
                move-result v$index
                add-int/lit8 v$index, v$index, -0x1
                invoke-virtual {v$list, v$index}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;
                move-result-object v$image
                check-cast v$image, $imageType

                :done
                nop
            """,
        )
    }
}
