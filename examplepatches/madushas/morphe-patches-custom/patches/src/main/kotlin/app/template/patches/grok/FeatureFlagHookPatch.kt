package app.template.patches.grok

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.template.patches.shared.Constants.GROK_COMPATIBILITY
import app.template.patches.shared.ensureRegisters

private const val GROK_FLAG_HOOKS = "Lapp/template/extension/phaseai/grok/GrokHooks;"

/** Installed once for every visible flag patch; visible patches only enable their own status. */
internal val grokFeatureFlagHookPatch = patch {
    compatibleWith(GROK_COMPATIBILITY)
    dependsOn(grokRuntimePatch)

    execute { grokBooleanFlagReader.method.installGrokFlagDispatcher() }
}

/** AUTO falls through to the original reader; a selected ON/OFF answer returns immediately. */
internal fun MutableMethod.installGrokFlagDispatcher() {
    ensureRegisters(1)
    addInstructions(
        0,
        """
        invoke-static {p2}, $GROK_FLAG_HOOKS->flagOverride(Ljava/lang/String;)Ljava/lang/Boolean;
        move-result-object v0
        if-eqz v0, :morphe_original_flag_reader
        invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z
        move-result v0
        return v0
        :morphe_original_flag_reader
        """.trimIndent(),
    )
}
