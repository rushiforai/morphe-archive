package io.github.kvmy666.gboardplus.patches.shared

/**
 * Shared constants and the exact insertion string for the P1 mount-safe settings host.
 *
 * Mount mode (and Morphe root installs) keep the original parsed manifest, so a manifest-added
 * Activity such as `GbpSettingsActivity` does not exist for `PackageManager`. The host is an
 * existing exported Activity Gboard already declares, and the hook is inserted after its
 * `onCreate` super call.
 *
 * Production (`P1SettingsHostPatch`) and the tests read this object, so the descriptor, the hook
 * ABI and the `invoke-static {p0}` shape cannot drift between them.
 */
object P1SettingsHost {
    /** The original-manifest settings Activity descriptor (the mount-safe host). */
    const val ACTIVITY = "Lcom/google/android/apps/inputmethod/latin/preference/SettingsActivity;"

    /** The same Activity as a binary class name, as `Intent.setClassName` takes it. */
    const val ACTIVITY_CLASS =
        "com.google.android.apps.inputmethod.latin.preference.SettingsActivity"

    /** The host method name. */
    const val ON_CREATE = "onCreate"

    /** The host method's single parameter descriptor. */
    const val ON_CREATE_PARAMETER = "Landroid/os/Bundle;"

    /** The host method's parameter descriptors. */
    @JvmField
    val ON_CREATE_PARAMETERS: List<String> = listOf(ON_CREATE_PARAMETER)

    /** The host method's return descriptor. */
    const val ON_CREATE_RETURN = "V"

    /** The extension class the hook calls. */
    const val HOST_CLASS = "Lio/github/kvmy666/gboardplus/extension/settings/GbpSettingsHost;"

    /** The hook method the insertion calls. */
    const val HOOK_SIGNATURE = "$HOST_CLASS->onSettingsActivityCreate(Landroid/app/Activity;)V"

    /** The exact smali insertion; `{p0}` is the Activity receiver, valid right after `super`. */
    const val INSERTION = "invoke-static {p0}, $HOOK_SIGNATURE"

    /** The super call suffix anchored on; prepend the measured superclass descriptor. */
    const val ON_CREATE_SUFFIX = "->onCreate($ON_CREATE_PARAMETER)$ON_CREATE_RETURN"

    /** The super `onCreate` signature for the given superclass descriptor. */
    fun superCall(superType: String): String = "$superType$ON_CREATE_SUFFIX"
}
