package app.morphe.patches.vtmgo

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

internal const val VTMGO_EXTENSION_UI = "Lapp/morphe/extension/vtmgo/VtmGoUiHooks;"
internal const val VTMGO_EXTENSION_PLAYER = "Lapp/morphe/extension/vtmgo/VtmGoPlayerController;"
internal const val VTMGO_EXTENSION_SETTINGS = "Lapp/morphe/extension/vtmgo/VtmGoSettings;"

@Suppress("unused")
val vtmGoSettingsPatch = patch(
    name = "M-Patches settings",
    description = "Adds an in-app M-Patches settings menu (accessible via the M-Patches banner " +
            "in Profile/Settings or by long-pressing the Profile tab) to toggle player, UI, " +
            "theme, navigation, and QoL features at runtime."
) {
    compatibleWith(Constants.COMPATIBILITY_VTM_GO)
    extendWith("extensions/vtmgo.mpe")

    execute {
        // Insert at index 0 so R8 parameter register reuse later in onCreate never clobbers p0.
        VtmGoMainActivityOnCreateFingerprint.method.addInstruction(
            0,
            "invoke-static {p0}, $VTMGO_EXTENSION_UI->onMainActivityCreated(Landroid/app/Activity;)V"
        )

        // Wrap the returned ComposeView in ProfileFragment and SettingsFragment with our native
        // M-Patches banner card so it is always visible and clickable.
        wrapOnCreateViewReturn(ProfileFragmentOnCreateViewFingerprint.method)
        wrapOnCreateViewReturn(SettingsFragmentOnCreateViewFingerprint.method)
    }
}

private fun wrapOnCreateViewReturn(method: MutableMethod) {
    val instructions = method.implementation?.instructions?.toList()
        ?: throw PatchException("${method.name} has no implementation")
    val returnIndices = instructions.indices.filter { instructions[it].opcode == Opcode.RETURN_OBJECT }
    if (returnIndices.isEmpty()) {
        throw PatchException("return-object not found in ${method.definingClass}.${method.name}")
    }
    // Iterate in reverse so earlier indices don't shift
    for (idx in returnIndices.reversed()) {
        val reg = (instructions[idx] as? OneRegisterInstruction)?.registerA
            ?: throw PatchException("Unexpected return-object format in ${method.name}")
        method.addInstructions(
            idx,
            """
                invoke-static {v$reg}, $VTMGO_EXTENSION_UI->wrapWithMPatchesBanner(Landroid/view/View;)Landroid/view/View;
                move-result-object v$reg
            """
        )
    }
}
