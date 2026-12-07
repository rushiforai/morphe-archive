package app.zaxor.patches.maps.ui

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.maps.shared.Constants.COMPATIBILITY_MAPS
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val UI_TWEAKS = "Lapp/zaxor/extension/maps/MapsMapUiTweaks;"
private const val LIVE_VIEW_VM_TAG = "LiveViewEntryViewModelImpl"

/**
 * Hides the floating AR Live View / Lens camera button inside Google Maps' search bar.
 * Locates LiveViewEntryViewModelImpl by its debug tag string and gates its visibility getter.
 */
@Suppress("unused")
val hideLiveViewButtonPatch = bytecodePatch(
    name = "Hide Live View AR button",
    description = "Adds a Customization toggle to hide the AR Live View / Lens camera button " +
        "from the Google Maps search bar for a cleaner map UI (off by default).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    dependsOn(sharedExtensionPatch, applicationStartHookPatch, activityContextHookPatch)

    execute {
        var vmClass: ClassDef? = null
        classDefForEach { cls ->
            if (vmClass != null || ownExtensionClass(cls.type)) return@classDefForEach
            val matches = cls.methods.any { m ->
                m.name == "<clinit>" && m.implementation?.instructions?.any { ins ->
                    ins.opcode == Opcode.CONST_STRING &&
                        ((ins as ReferenceInstruction).reference as? StringReference)?.string == LIVE_VIEW_VM_TAG
                } == true
            }
            if (matches) vmClass = cls
        }
        val targetClass = vmClass
            ?: throw PatchException("Hide Live View AR button: $LIVE_VIEW_VM_TAG class not found")

        // The visibility method is public non-static ()Z (26.47+) or ()Ljava/lang/Boolean; (26.44)
        // with runnable/pref sync logic (>= 15 instructions, >= 2 registers).
        val mutClass = mutableClassDefBy(targetClass.type)
        val visibilityMethod = mutClass.methods.singleOrNull { m ->
            AccessFlags.PUBLIC.isSet(m.accessFlags) &&
                !AccessFlags.STATIC.isSet(m.accessFlags) &&
                m.parameterTypes.isEmpty() &&
                (m.returnType == "Z" || m.returnType == "Ljava/lang/Boolean;") &&
                m.implementation != null &&
                m.implementation!!.instructions.count() >= 15 &&
                (m.implementation!!.registerCount - 1) >= 1
        } ?: throw PatchException("Hide Live View AR button: visibility getter not found in ${targetClass.type}")

        val first = visibilityMethod.implementation!!.instructions.first()
        val returnFalseSmali = if (visibilityMethod.returnType == "Ljava/lang/Boolean;") {
            """
                sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
                return-object v0
            """.trimIndent()
        } else {
            """
                const/4 v0, 0x0
                return v0
            """.trimIndent()
        }
        visibilityMethod.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $UI_TWEAKS->shouldHideLiveViewButton()Z
                move-result v0
                if-eqz v0, :zaxor_stock_live_view
                $returnFalseSmali
            """.trimIndent(),
            ExternalLabel("zaxor_stock_live_view", first),
        )

        markZaxorPatched("hideLiveViewPatched")
    }
}
