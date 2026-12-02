package app.morphe.patches.google.workprofile

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.google.common.HookId
import app.morphe.patches.google.common.VersionHookRegistry

/**
 * Forces the central managed-profile check ("#FCF: Managed profile check status : %s")
 * to return false, preventing error 900009 ("use your personal profile") inside work profiles.
 * Adapted from Johannes7k75/gemini-work-profile-patches (GPLv3).
 */
val managedProfileCheckPatch = bytecodePatch(
    name = "Bypass Managed Profile Check (900009)",
    description = "Forces the central managed-profile check to return false so Gemini works in work profiles without error 900009.",
    default = true
) {
    compatibleWith("com.google.android.googlequicksearchbox")

    execute {
        val profile = VersionHookRegistry.requireProfile(packageMetadata)
        val spec = profile.hooks[HookId.MANAGED_PROFILE_CHECK] ?: run {
            println("[ManagedProfileCheck] Not configured for ${profile.versionName}; skipping")
            return@execute
        }
        val anchor = spec.anchorStrings.single()
        val clazz = getAllClassesWithString(anchor).single()
        check(clazz.type == spec.className) { "Unexpected managed profile class: ${clazz.type}" }
        val method = mutableClassDefBy(clazz).methods.single { spec.matches(it) }
        val regs = checkNotNull(method.implementation).registerCount
        check(regs >= 1) { "Managed profile check requires v0" }
        method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """
        )
        VersionHookRegistry.logHook(
            HookId.MANAGED_PROFILE_CHECK,
            "Bytecode",
            "SUCCESS",
            "Forced ${clazz.type}->${method.name}()Z to return false"
        )
    }
}
