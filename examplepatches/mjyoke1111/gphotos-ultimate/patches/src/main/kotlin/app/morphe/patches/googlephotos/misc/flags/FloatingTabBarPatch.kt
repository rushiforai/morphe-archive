package app.morphe.patches.googlephotos.misc.flags

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.stringOption
import app.morphe.patches.googlephotos.misc.extension.sharedExtensionPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.returnEarly
import app.morphe.util.setExtensionIsPatchIncluded
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

@Suppress("unused")
val floatingTabBarPatch = bytecodePatch(
    name = "Floating tab bar",
    description = "Enables Floating Menu Bar style switching (Stock / Compact / Minimal), " +
        "adjustable both at patch time and inside Morphe Settings.",
    default = true,
) {
    compatibleWith(AppCompatibilities.GOOGLE_PHOTOS)
    dependsOn(sharedExtensionPatch)

    val defaultModeOption = stringOption(
        key = "default-mode",
        default = "stock",
        values = mapOf(
            "Stock (Classic text labels)" to "stock",
            "Compact (Unselected tabs as icons)" to "compact",
            "Minimal (Icon only)" to "icon_only",
        ),
        title = "Default floating bar style",
        description = "Select the initial navigation bar style before or without Morphe Settings customization.",
        required = false,
    )

    execute {
        val selectedMode = defaultModeOption.value
            ?.trim()
            ?.takeIf { it in setOf("stock", "compact", "icon_only") }
            ?: "stock"

        mutableClassDefBy("Lapp/morphe/extension/shared/patches/FloatingTabBarHelper;").apply {
            methods.firstOrNull { it.name == "getDefaultMode" }?.returnEarly(selectedMode)
        }
        // Hook FloatingTabBarLayout.onMeasure to enable dynamic Floating Menu Bar style switching
        val layoutClassDef = mutableClassDefBy("Lcom/google/android/apps/photos/tabbar/FloatingTabBarLayout;")
        val onMeasureMethod = layoutClassDef.methods.firstOrNull { it.name == "onMeasure" }
        if (onMeasureMethod != null) {
            val instructions = onMeasureMethod.instructions.toList()
            var hookIndex = -1
            var enumType: String? = null
            var reg: Int? = null

            for (i in instructions.indices) {
                val instr = instructions[i]
                if (instr.opcode == Opcode.INVOKE_VIRTUAL || instr.opcode == Opcode.INVOKE_VIRTUAL_RANGE) {
                    val methodRef = (instr as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                    if (methodRef.definingClass == "Lcom/google/android/apps/photos/tabbar/FloatingTabBarLayout;" &&
                        methodRef.parameterTypes.size == 1 &&
                        methodRef.returnType == "V"
                    ) {
                        enumType = methodRef.parameterTypes[0].toString()
                        for (j in (i - 1) downTo maxOf(0, i - 4)) {
                            val prevInstr = instructions[j]
                            if (prevInstr.opcode == Opcode.SGET_OBJECT) {
                                reg = (prevInstr as OneRegisterInstruction).registerA
                                hookIndex = i
                                break
                            }
                        }
                        break
                    }
                }
            }

            if (hookIndex != -1 && enumType != null && reg != null) {
                onMeasureMethod.addInstructions(
                    hookIndex,
                    """
                    invoke-static { v$reg, p0 }, Lapp/morphe/extension/shared/patches/FloatingTabBarHelper;->getInitialMode(Ljava/lang/Enum;Landroid/view/View;)Ljava/lang/Enum;
                    move-result-object v$reg
                    check-cast v$reg, $enumType
                    """.trimIndent(),
                )
            }
        }

        setExtensionIsPatchIncluded("Lapp/morphe/extension/shared/patches/FloatingTabBarHelper;")
    }
}
