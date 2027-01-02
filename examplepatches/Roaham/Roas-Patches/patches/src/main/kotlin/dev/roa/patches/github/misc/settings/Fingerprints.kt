package dev.roa.patches.github.misc.settings

import app.morphe.patcher.Fingerprint

internal object MainActivityOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/github/android/main/MainActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)

internal object MainActivityOnResumeFingerprint : Fingerprint(
    definingClass = "Lcom/github/android/main/MainActivity;",
    name = "onResume",
    returnType = "V",
    parameters = emptyList(),
)

internal object SettingsFragmentOnCreatePreferencesFingerprint : Fingerprint(
    definingClass = "Lcom/github/android/settings/SettingsFragment;",
    name = "r3",
    returnType = "V",
    parameters = emptyList(),
)

internal object PreferencePerformClickFingerprint : Fingerprint(
    definingClass = "Landroidx/preference/Preference;",
    name = "s",
    returnType = "V",
    parameters = listOf("Landroid/view/View;"),
)

internal object GetIncludedSettingsExtensionFingerprint : Fingerprint(
    definingClass = "Ldev/roa/extension/github/RoaSettings;",
    name = "getIncludedSettings",
    returnType = "Ljava/lang/String;",
)
