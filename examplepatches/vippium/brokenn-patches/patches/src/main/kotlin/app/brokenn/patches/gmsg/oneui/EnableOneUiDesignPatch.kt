package app.brokenn.patches.gmsg.oneui

import app.brokenn.patches.gmsg.shared.Constants.COMPATIBILITY_GMSG
import app.brokenn.patches.shared.instrs
import app.brokenn.patches.shared.isStatic
import app.brokenn.patches.shared.referenceText
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.Opcode

private const val SAMSUNG_FEATURE = "com.samsung.feature.SAMSUNG_EXPERIENCE_AM"
private const val MANUFACTURER = "Landroid/os/Build;->MANUFACTURER:Ljava/lang/String;"
private const val BRAND = "Landroid/os/Build;->BRAND:Ljava/lang/String;"

@Suppress("unused")
val enableOneUiDesignPatch = bytecodePatch(
    name = "Enable One UI Conversation Design",
    description = "Unlocks Samsung's exclusive One UI conversation design and one-handed layout " +
        "on any Android phone."
) {
    compatibleWith(COMPATIBILITY_GMSG)

    execute {
        samsungDeviceCheck().returnEarly(true)

        samsungFeatureCheck().addInstructions(
            0,
            """
                sget-object v0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
                return-object v0
            """
        )
    }
}

private fun BytecodePatchContext.samsungFeatureCheck(): MutableMethod {
    val candidates = mutableListOf<MutableMethod>()
    classDefForEach { classDef ->
        mutableClassDefBy(classDef).methods.forEach { method ->
            if (method.instrs().any { it.referenceText() == SAMSUNG_FEATURE }) candidates += method
        }
    }
    return candidates.singleOrNull()
        ?: throw PatchException("Expected one Samsung feature check, found ${candidates.size}")
}

private fun BytecodePatchContext.samsungDeviceCheck(): MutableMethod {
    val candidates = mutableListOf<MutableMethod>()
    classDefForEach { classDef ->
        val mapFields = classDef.fields.count { it.type == "Ljava/util/Map;" }
        if (mapFields < 2) return@classDefForEach
        mutableClassDefBy(classDef).methods.forEach { method ->
            if (!method.isStatic() || method.parameterTypes.isNotEmpty() || method.returnType != "Z") {
                return@forEach
            }
            val refs = method.instrs().mapNotNull { it.referenceText() }
            if (MANUFACTURER in refs && BRAND in refs &&
                method.instrs().count { it.opcode == Opcode.INVOKE_INTERFACE } >= 2
            ) {
                candidates += method
            }
        }
    }
    return candidates.singleOrNull()
        ?: throw PatchException("Expected one Samsung device check, found ${candidates.size}")
}
