package app.zaxor.patches.maps.ui

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.maps.shared.Constants.COMPATIBILITY_MAPS
import app.zaxor.patches.maps.shared.addInstructionsAtLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val UI_TWEAKS = "Lapp/zaxor/extension/maps/MapsMapUiTweaks;"

/**
 * Hides the floating Google watermark logo over the map canvas when enabled in Customization Hub.
 * Hooks both WatermarkLogoState(isVisible=...) and WatermarkOverlay's visibility updater structurally.
 */
@Suppress("unused")
val hideMapWatermarkPatch = bytecodePatch(
    name = "Hide map watermark",
    description = "Adds a Customization toggle to hide the floating Google watermark logo on the map canvas " +
        "(off by default; live-toggleable and respects Master Pause).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    dependsOn(sharedExtensionPatch, applicationStartHookPatch, activityContextHookPatch)

    execute {
        // 1. Hook WatermarkLogoState.<init>(ZZ)V so `isVisible` (p1) is filtered through MapsMapUiTweaks.
        var stateClass: ClassDef? = null
        classDefForEach { cls ->
            if (stateClass != null || ownExtensionClass(cls.type)) return@classDefForEach
            val hasToString = cls.methods.any { m ->
                m.name == "toString" && m.implementation?.instructions?.any { ins ->
                    ins.opcode == Opcode.CONST_STRING &&
                        ((ins as ReferenceInstruction).reference as? StringReference)?.string == "WatermarkLogoState(isVisible="
                } == true
            }
            if (hasToString) stateClass = cls
        }
        val logoState = stateClass
            ?: throw PatchException("Hide map watermark: WatermarkLogoState class not found")
        val logoCtor = mutableClassDefBy(logoState.type).methods.singleOrNull { m ->
            m.name == "<init>" && m.parameterTypes.map(CharSequence::toString) == listOf("Z", "Z")
        } ?: throw PatchException("Hide map watermark: WatermarkLogoState.<init>(ZZ)V not found in ${logoState.type}")
        // Insert at index 0 (primitive p1 does not touch uninitialized p0, safe even if super ctor consumes p1).
        logoCtor.addInstructionsAtLabel(
            0,
            """
                invoke-static/range { p1 .. p1 }, $UI_TWEAKS->filterWatermarkVisible(Z)Z
                move-result p1
            """.trimIndent(),
        )

        // 2. Also hook the WatermarkOverlay View updater identified by "watermarkView visibility: ".
        var overlayClass: ClassDef? = null
        var watermarkViewField: FieldReference? = null
        classDefForEach { cls ->
            if (overlayClass != null || ownExtensionClass(cls.type)) return@classDefForEach
            for (m in cls.methods) {
                if (m.parameterTypes.map(CharSequence::toString) != listOf("Ljava/lang/String;", "Ljava/io/PrintWriter;")) continue
                val ins = m.implementation?.instructions?.toList() ?: continue
                val strIdx = ins.indexOfFirst {
                    it.opcode == Opcode.CONST_STRING &&
                        ((it as ReferenceInstruction).reference as? StringReference)?.string == "watermarkView visibility: "
                }
                if (strIdx < 0) continue
                val getVisIdx = (strIdx - 1 downTo maxOf(0, strIdx - 10)).firstOrNull { idx ->
                    val ref = (ins[idx] as? ReferenceInstruction)?.reference as? MethodReference
                    ref?.definingClass == "Landroid/view/View;" && ref.name == "getVisibility"
                } ?: continue
                val fieldIdx = (getVisIdx - 1 downTo maxOf(0, getVisIdx - 4)).firstOrNull { idx ->
                    ins[idx].opcode == Opcode.IGET_OBJECT &&
                        ((ins[idx] as ReferenceInstruction).reference as? FieldReference)?.type == "Landroid/view/View;"
                } ?: continue
                overlayClass = cls
                watermarkViewField = (ins[fieldIdx] as ReferenceInstruction).reference as FieldReference
                break
            }
        }
        val overlay = overlayClass
            ?: throw PatchException("Hide map watermark: WatermarkOverlay class not found")
        val viewField = watermarkViewField
            ?: throw PatchException("Hide map watermark: watermarkView field not found in ${overlay.type}")
        val updater = mutableClassDefBy(overlay.type).methods.singleOrNull { m ->
            !AccessFlags.STATIC.isSet(m.accessFlags) &&
                m.returnType == "V" &&
                m.parameterTypes.map(CharSequence::toString) == listOf("Z") &&
                m.implementation != null &&
                (m.implementation!!.registerCount - 2) >= 1 &&
                m.implementation!!.instructions.any { ins ->
                    ins.opcode == Opcode.IGET_OBJECT &&
                        (ins as ReferenceInstruction).reference.toString() == viewField.toString()
                }
        } ?: throw PatchException("Hide map watermark: visibility updater (Z)V not found in ${overlay.type}")

        val returns = updater.implementation!!.instructions.withIndex()
            .filter { it.value.opcode == Opcode.RETURN_VOID }
            .map { it.index }
        if (returns.isEmpty()) throw PatchException("Hide map watermark: updater has no return-void")
        // Capture p0->watermarkView at index 0 before D8/R8 reuses p0 for unrelated locals
        // (e.g., `iget-object v6, v6, Lrio;->e:Lrhf;` in Maps 26.49), then invoke the zero-arg
        // exit helper at every return-void label so ART verification passes with 0 VerifyErrors.
        for (retIdx in returns.asReversed()) {
            updater.addInstructionsAtLabel(
                retIdx,
                "invoke-static {}, $UI_TWEAKS->applyPendingWatermarkVisibility()V",
            )
        }
        updater.addInstructionsAtLabel(
            0,
            """
                move-object/from16 v0, p0
                iget-object v0, v0, ${viewField.definingClass}->${viewField.name}:Landroid/view/View;
                invoke-static/range { v0 .. v0 }, $UI_TWEAKS->pushPendingWatermarkView(Landroid/view/View;)V
            """.trimIndent(),
        )

        markZaxorPatched("hideWatermarkPatched")
    }
}
