package app.laftel.patches.misc.settings

import app.morphe.patcher.Fingerprint

/**
 * `IntentModule.openURL(String, Promise)`: RN core TurboModule (JS `IntentAndroid`, used by
 * `Linking.openURL`). The patched settings row calls it with the marker URL "NOTICE".
 * RN public API: names are kept by R8.
 */
internal object IntentModuleOpenUrlFingerprint : Fingerprint(
    definingClass = "Lcom/facebook/react/modules/intent/IntentModule;",
    name = "openURL",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Lcom/facebook/react/bridge/Promise;"),
)

/** Extension stub `PatchSettings.getAppliedPatches()`; its body is replaced with the patch names. */
internal object AppliedPatchesStubFingerprint : Fingerprint(
    definingClass = "Lapp/laftel/extension/settings/PatchSettings;",
    name = "getAppliedPatches",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
)
