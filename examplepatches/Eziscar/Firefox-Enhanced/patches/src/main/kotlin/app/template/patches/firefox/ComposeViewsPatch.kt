package app.template.patches.firefox

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * Not shown in Morphe. Tells the extension where Compose's AndroidView is, so that added
 * switches and sections can be part of Firefox's own scrolling pages.
 */
internal val composeViewsPatch = patch {
    extendWith("extensions/extension.mpe")

    execute {
        var holder = ""
        classDefForEach { classDef ->
            if (classDef.sourceFile == "AndroidView.android.kt" && classDef.methods.any {
                    AccessFlags.STATIC.isSet(it.accessFlags) && it.parameterTypes.size == 6 &&
                        it.parameterTypes[0].toString() == "Lkotlin/jvm/functions/Function1;" &&
                        it.parameterTypes[4].toString() == "I" && it.parameterTypes[5].toString() == "I"
                }
            ) {
                holder = classDef.type
            }
        }
        if (holder.isEmpty()) throw PatchException("Compose AndroidView not found.")
        val name = holder.removePrefix("L").removeSuffix(";").replace('/', '.')

        mutableClassDefBy("Lapp/template/extension/Compose;").methods
            .first { it.name == "androidView" }
            .addInstructions(
                0,
                """
                    const-string v0, "$name"
                    return-object v0
                """,
            )
    }
}
