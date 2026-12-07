package app.zaxor.patches.maps.misc

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.maps.shared.Constants.COMPATIBILITY_MAPS
import app.zaxor.patches.maps.ui.activityContextHookPatch
import app.zaxor.patches.maps.ui.applicationStartHookPatch
import app.zaxor.patches.maps.ui.markZaxorPatched
import app.zaxor.patches.maps.ui.ownExtensionClass
import app.zaxor.patches.maps.ui.sharedExtensionPatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val DOUBLE_BACK = "Lapp/zaxor/extension/maps/MapsDoubleBackExit;"
private const val SAVE_INSTANCE_MSG = "Can not perform this action after onSaveInstanceState"

/**
 * Double-Back to Exit confirmation on MapsActivity root screen.
 * Hooks ComponentActivity's OnBackPressedDispatcher fallback (called only when Maps' own
 * internal sheets/search/fragment back stack has nothing left to pop). Starts OFF in Customization.
 */
@Suppress("unused")
val doubleBackExitPatch = bytecodePatch(
    name = "Double-back to exit",
    description = "Adds an optional Customization toggle requiring two Back presses within 2 seconds " +
        "at Maps' root screen before exiting, preventing accidental exits while driving (off by default).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    dependsOn(sharedExtensionPatch, applicationStartHookPatch, activityContextHookPatch)

    execute {
        val matches = mutableListOf<Pair<String, Method>>()
        classDefForEach { cls ->
            if (ownExtensionClass(cls.type)) return@classDefForEach
            for (m in cls.methods) {
                if (!AccessFlags.STATIC.isSet(m.accessFlags) || m.returnType != "V" || m.parameterTypes.size != 1) continue
                if (m.parameterTypes.first().toString() != cls.type) continue
                val ins = m.implementation?.instructions ?: continue
                var hasSuperBack = false
                var hasSaveMsg = false
                for (i in ins) {
                    if (i.opcode == Opcode.INVOKE_SUPER &&
                        ((i as ReferenceInstruction).reference as? MethodReference)?.name == "onBackPressed"
                    ) {
                        hasSuperBack = true
                    }
                    if (i.opcode == Opcode.CONST_STRING &&
                        ((i as ReferenceInstruction).reference as? StringReference)?.string == SAVE_INSTANCE_MSG
                    ) {
                        hasSaveMsg = true
                    }
                }
                if (hasSuperBack && hasSaveMsg) {
                    matches += cls.type to m
                }
            }
        }
        val (ownerType, found) = matches.singleOrNull()
            ?: throw PatchException("Double-back to exit: expected 1 ComponentActivity back fallback, found ${matches.size}")

        val mut = mutableClassDefBy(ownerType).methods.single {
            it.name == found.name && AccessFlags.STATIC.isSet(it.accessFlags) &&
                it.returnType == "V" && it.parameterTypes.map(CharSequence::toString) == listOf(ownerType)
        }
        val impl = mut.implementation!!
        val freeLocals = impl.registerCount - 1
        if (freeLocals < 1) {
            throw PatchException("Double-back to exit: back fallback $ownerType->${mut.name} lacks free local register")
        }
        mut.addInstructionsWithLabels(
            0,
            """
                invoke-static/range { p0 .. p0 }, $DOUBLE_BACK->shouldBlockExit(Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :zaxor_allow_back_exit
                return-void
            """.trimIndent(),
            ExternalLabel("zaxor_allow_back_exit", impl.instructions.first()),
        )

        markZaxorPatched("doubleBackExitPatched")
    }
}
