package app.smartlife.patches.smartlife.layout.navigation

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.smartlife.patches.smartlife.misc.fix.signature.spoofSignaturePatch
import app.smartlife.patches.smartlife.shared.Constants.COMPATIBILITY_SMARTLIFE
import app.smartlife.patches.smartlife.shared.localRegisterCount
import app.smartlife.patches.smartlife.shared.logInfo
import app.smartlife.patches.smartlife.shared.logWarning
import app.smartlife.patches.smartlife.shared.matchAllLogged
import app.smartlife.patches.smartlife.shared.settings.PATCH_HIDE_NAVIGATION_TABS
import app.smartlife.patches.smartlife.shared.settings.appliedPatchesPatch
import app.smartlife.patches.smartlife.shared.settings.markPatchApplied
import app.smartlife.patches.smartlife.shared.signature
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private const val EXTENSION_CLASS = "Lapp/smartlife/extension/SmartLifeSettings;"

@Suppress("unused")
val hideNavigationTabsPatch = bytecodePatch(
    name = "Hide navigation tabs",
    description = "Lets you remove the Explore, Smart and Mall tabs from the bottom navigation bar. " +
        "Each tab is a runtime toggle in the in-app \"SmartLife Patches\" settings screen. " +
        "Home and Profile always stay. All tabs are shown by default.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SMARTLIFE)

    // Provides the extension and the captured app context.
    dependsOn(spoofSignaturePatch, appliedPatchesPatch)

    execute {
        // R8 may duplicate the builder between releases, so every copy is filtered.
        val matches = matchAllLogged(TabListBuilderFingerprint, "Navigation tab builder")
        val hooked = matches.count { hookTabListBuilder(it.method) }
        if (hooked == 0) {
            throw PatchException(
                "Hide navigation tabs: no navigation tab builder could be hooked " +
                    "(matches: ${matches.map { it.originalMethod.signature }})"
            )
        }
        markPatchApplied(PATCH_HIDE_NAVIGATION_TABS)
    }
}

/**
 * Replace the builder's tab list field with the filtered list at method entry.
 *
 * @return false (with a warning) when [method] is not shaped like the builder.
 */
private fun hookTabListBuilder(method: MutableMethod): Boolean {
    if (AccessFlags.STATIC.isSet(method.accessFlags)) {
        logWarning("Navigation tab builder ${method.signature}: is static, skipped")
        return false
    }
    // At index 0 every local register is free; with none, p0 (`this`) would be v0.
    if (localRegisterCount(method) < 1) {
        logWarning("Navigation tab builder ${method.signature}: no free register, skipped")
        return false
    }
    val thisRegister = localRegisterCount(method)

    // The tab list field is the List the builder reads from `this`; its name is obfuscated,
    // so take it from the code instead of hard-coding it.
    val tabListField = method.implementation!!.instructions
        .filter { it.opcode == Opcode.IGET_OBJECT }
        .firstOrNull {
            (it as TwoRegisterInstruction).registerB == thisRegister &&
                ((it as ReferenceInstruction).reference as FieldReference).let { field ->
                    field.definingClass == method.definingClass && field.type == "Ljava/util/List;"
                }
        }
        ?.let { (it as ReferenceInstruction).reference as FieldReference }
    if (tabListField == null) {
        logWarning("Navigation tab builder ${method.signature}: no List field read from this, skipped")
        return false
    }

    val field = "${tabListField.definingClass}->${tabListField.name}:${tabListField.type}"
    method.addInstructions(
        0,
        """
            iget-object v0, p0, $field
            invoke-static { v0 }, $EXTENSION_CLASS->filterNavigationTabs(Ljava/util/List;)Ljava/util/List;
            move-result-object v0
            iput-object v0, p0, $field
        """,
    )
    logInfo("Navigation tab builder hooked: ${method.signature} (field $field)")
    return true
}
