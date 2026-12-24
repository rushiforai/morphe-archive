package app.sanket.patches.muse.glasses

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.sanket.patches.shared.Constants.COMPATIBILITY_META_AI
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Field

private const val CONTROLLER =
    "Lcom/facebook/aura/partners/wearables/glassesconnect/GlassesCommsFeatureController;"

/**
 * Muse decides whether its glasses-connect feature is offerable and hides the whole thing when the
 * answer is UNAVAILABLE. The state is an enum returned by
 * GlassesCommsFeatureController.A02(LX/2Sm;)Ljava/lang/Enum; with the constants
 * LOADING, HIDDEN, UNAVAILABLE, NOT_SET_UP and SET_UP.
 *
 * This patch makes that method return NOT_SET_UP, so the UI offers setup instead of hiding the
 * feature, independently of the wearables connector catalog entry.
 *
 * The enum class name is obfuscated (LX/1iB on 1062601612), so the constant is resolved by the
 * static field named NOT_SET_UP on whichever java.lang.Enum subclass declares it.
 */
@Suppress("unused")
val forceGlassesAssistantPatch = patch(
    name = "Force glasses connect as offered",
    description = "Makes the glasses feature report NOT_SET_UP instead of hidden or unavailable, " +
        "so the setup flow can be started outside the US beta.",
) {
    compatibleWith(COMPATIBILITY_META_AI)

    execute {
        // Morphe has no `classes` list like ReVanced; classDefForEach iterates every class.
        var enumClass: ClassDef? = null
        classDefForEach { classDef: ClassDef ->
            if (enumClass == null &&
                classDef.superclass == "Ljava/lang/Enum;" &&
                classDef.fields.any { field: Field ->
                    field.name == "NOT_SET_UP" && AccessFlags.STATIC.isSet(field.accessFlags)
                }
            ) {
                enumClass = classDef
            }
        }
        val resolvedEnumClass = enumClass
            ?: throw PatchException("Could not find the glasses feature state enum")

        val constantField = resolvedEnumClass.fields.first {
            it.name == "NOT_SET_UP" && AccessFlags.STATIC.isSet(it.accessFlags)
        }

        val controller = classDefByOrNull { it.type == CONTROLLER }
            ?: throw PatchException("Could not find GlassesCommsFeatureController")

        val method = mutableClassDefBy(controller).methods.firstOrNull { candidate ->
            candidate.returnType == "Ljava/lang/Enum;" &&
                candidate.parameterTypes.map { it.toString() } == listOf("LX/2Sm;")
        } ?: throw PatchException("Could not find the glasses state method")

        val instructionCount = method.implementation!!.instructions.size
        method.removeInstructions(0, instructionCount)
        method.addInstructions(
            0,
            """
                sget-object v0, ${resolvedEnumClass.type}->NOT_SET_UP:${constantField.type}
                return-object v0
            """,
        )
    }
}
