package app.noam.patches.bump.features

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.noam.patches.bump.misc.settings.settingsPatch
import app.noam.patches.bump.shared.Constants
import app.noam.patches.bump.shared.code
import app.noam.patches.bump.shared.fieldReference
import app.noam.patches.bump.shared.findMethods
import app.noam.patches.bump.shared.markFeature
import app.noam.patches.bump.shared.methodsWithString
import app.noam.patches.bump.shared.mutable
import app.noam.patches.bump.shared.typeReference
import app.noam.patches.bump.shared.typeWithString
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

@Suppress("unused")
val hiddenFeaturesPatch = bytecodePatch(
    name = "Hidden features",
    description = "Adds switches in Noam's Patches for features Bump has but keeps off.",
) {
    compatibleWith(Constants.COMPATIBILITY)

    dependsOn(settingsPatch)

    execute {
        markFeature("hiddenFeatures")

        // Every feature has a key, and one function turns that into a value and where the value came from.
        val features = methodsWithString("Key must not be blank").map { it.type }.toSet()
        val value = typeWithString("OriginValue(value=")
        val lookup = findMethods { _, method, _ ->
            !AccessFlags.STATIC.isSet(method.accessFlags) && method.returnType == value &&
                method.parameterTypes.singleOrNull()?.toString() in features
        }.singleOrNull() ?: throw PatchException("No single lookup of features")
        val feature = lookup.key.substringAfter("(").substringBefore(")")
        mutable(lookup).apply {
            // The key is the field it looks up in the maps of values, a String.
            val code = code()
            val read = code.indices.firstOrNull {
                code[it].fieldReference?.definingClass == feature && code[it + 1].opcode == Opcode.CHECK_CAST && code[it + 1].typeReference == "Ljava/lang/String;"
            } ?: throw PatchException("No feature key in ${lookup.type}")
            val key = code[read].fieldReference!!
            addInstructionsWithLabels(
                0,
                """
                    iget-object v0, p1, $feature->${key.name}:${key.type}
                    invoke-static { v0 }, ${Constants.HIDDEN}->on(Ljava/lang/Object;)Z
                    move-result v0
                    if-eqz v0, :noam_as_it_was
                    sget-object v0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
                    new-instance v1, $value
                    const/4 v2, 0x0
                    invoke-direct { v1, v2, v0 }, $value-><init>(ILjava/lang/Object;)V
                    return-object v1
                """,
                ExternalLabel("noam_as_it_was", getInstruction(0)),
            )
        }
    }
}
