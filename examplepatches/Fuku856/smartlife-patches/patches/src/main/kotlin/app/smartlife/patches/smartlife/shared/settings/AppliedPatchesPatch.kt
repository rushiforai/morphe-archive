package app.smartlife.patches.smartlife.shared.settings

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.smartlife.patches.smartlife.misc.fix.signature.spoofSignaturePatch
import app.smartlife.patches.smartlife.shared.logInfo
import app.smartlife.patches.smartlife.shared.logWarning
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val EXTENSION_CLASS = "Lapp/smartlife/extension/SmartLifeSettings;"
private const val APPLIED_MARKER = "@smartlife-applied-patches@"

// Patch IDs written into SmartLifeSettings.appliedPatchesSpec(); keep in sync with SmartLifeSettings.java.
internal const val PATCH_HIDE_AI = "hide_ai"
internal const val PATCH_HIDE_AI_PLUS_BADGE = "hide_ai_plus_badge"
internal const val PATCH_HIDE_HOME_RECOMMENDATIONS = "hide_home_recommendations"
internal const val PATCH_HIDE_SMART_APP_TAB = "hide_smart_app_tab"
internal const val PATCH_HIDE_SCENE_RECOMMENDATIONS = "hide_scene_recommendations"
internal const val PATCH_HIDE_NAVIGATION_TABS = "hide_navigation_tabs"
internal const val PATCH_LIQUID_GLASS = "liquid_glass_navigation"

/** Runtime-configurable patches that succeeded in this session, written into the extension in `finalize`. */
private val appliedPatches = linkedSetOf<String>()

/**
 * Mark a runtime-configurable patch as applied so the in-app settings screen shows its controls
 * and shared hooks (such as AI keys in ConfigOverrides) know it is active.
 * Call from the `execute` block of a patch that depends on [appliedPatchesPatch].
 */
internal fun markPatchApplied(id: String) {
    appliedPatches += id
}

/**
 * Records which runtime-configurable patches were applied into [SmartLifeSettings] (extension).
 * Shared dependency of those patches and the settings entry / config override patches; not shown to users.
 */
internal val appliedPatchesPatch = bytecodePatch(
    description = "Records which runtime-configurable patches were applied.",
) {
    // Provides the extension (SmartLifeSettings).
    dependsOn(spoofSignaturePatch)

    execute {
        // Dependents register themselves after this runs (they execute later).
        appliedPatches.clear()
    }

    finalize {
        if (appliedPatches.isEmpty()) return@finalize

        // Append ";id" entries to the marker string returned by SmartLifeSettings.appliedPatchesSpec().
        val method = mutableClassDefBy(EXTENSION_CLASS).methods.firstOrNull { it.name == "appliedPatchesSpec" }
        if (method == null) {
            logWarning("SmartLifeSettings.appliedPatchesSpec not found: applied patches not recorded")
            return@finalize
        }
        val index = method.instructions.indexOfFirst { instruction ->
            instruction.opcode == Opcode.CONST_STRING &&
                ((instruction as ReferenceInstruction).reference as StringReference)
                    .string.startsWith(APPLIED_MARKER)
        }
        if (index < 0) {
            logWarning("SmartLifeSettings.appliedPatchesSpec marker not found: applied patches not recorded")
            return@finalize
        }
        val register = (method.instructions[index] as OneRegisterInstruction).registerA
        val spec = APPLIED_MARKER + appliedPatches.joinToString("") { ";$it" }
        method.replaceInstruction(index, "const-string v$register, \"$spec\"")
        logInfo("Applied runtime patches: $appliedPatches")
    }
}
