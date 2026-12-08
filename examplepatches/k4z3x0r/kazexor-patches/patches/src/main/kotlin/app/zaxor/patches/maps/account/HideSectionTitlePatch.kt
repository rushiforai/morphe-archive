package app.zaxor.patches.maps.account

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import app.zaxor.patches.maps.shared.Constants.COMPATIBILITY_MAPS
import app.zaxor.patches.maps.ui.sharedExtensionPatch

internal val hideSectionTitlePatch = bytecodePatch(
    description = "Removes the \"More from this app\" label from the account sheet.",
) {
    compatibleWith(COMPATIBILITY_MAPS)
    dependsOn(sharedExtensionPatch)

    execute {
        // Several account-sheet layouts bind the same section-title model through
        // different binder methods (modern list adapter, legacy adapter, and the
        // empty-list variant). Hide the title after setText in each of them.
        // Supports 26.44 (Lbsgx;->D), 26.47 (Lbsqa;->y), 26.49 (Lbuqi;->aP).
        // Intentionally fail-loud on unmapped versions rather than running an unconstrained fallback
        // that could blank unrelated TextViews app-wide.
        val (titleOwner, titleName) = when (packageMetadata.versionName) {
            "26.47.00.1022347503" -> "Lbsqa;" to "y"
            "26.49.00.1032234246" -> "Lbuqi;" to "aP"
            else -> "Lbsgx;" to "D"
        }
        var patched = 0
        classDefForEach { classDef ->
            if (classDef.type.startsWith("Lorg/ungoogled/")) return@classDefForEach
            for (method in classDef.methods) {
                if (method.returnType != "V" ||
                    method.parameterTypes.map(CharSequence::toString) != listOf("Ljava/lang/Object;", "Ljava/lang/Object;")
                ) continue
                val instructions = method.implementation?.instructions ?: continue
                val bindsTitle = instructions.any { insn ->
                    ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.let { ref ->
                        ref.definingClass == titleOwner && ref.name == titleName && ref.returnType == "Ljava/lang/String;"
                    } == true
                }
                if (!bindsTitle) continue
                val mutable = mutableClassDefBy(classDef.type).methods.single {
                    it.name == method.name && it.returnType == method.returnType && it.parameterTypes == method.parameterTypes
                }
                var changed = false
                val original = mutable.implementation!!.instructions.toList()
                for (index in original.indices.reversed()) {
                    val setText = original[index] as? ReferenceInstruction ?: continue
                    val ref = setText.reference as? MethodReference ?: continue
                    if (ref.definingClass != "Landroid/widget/TextView;" || ref.name != "setText") continue
                    val textView = when (setText) {
                        is FiveRegisterInstruction -> setText.registerC
                        is com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction -> setText.startRegister
                        else -> continue
                    }
                    mutable.addInstructions(
                        index + 1,
                        "invoke-static/range { v$textView .. v$textView }, Lorg/ungoogled/ui/Shapes;->hideView(Landroid/view/View;)V",
                    )
                    changed = true
                }
                if (changed) patched++
            }
        }
        if (patched == 0) {
            throw PatchException("account sheet section-title binder not found for version ${packageMetadata.versionName}")
        }
    }
}
