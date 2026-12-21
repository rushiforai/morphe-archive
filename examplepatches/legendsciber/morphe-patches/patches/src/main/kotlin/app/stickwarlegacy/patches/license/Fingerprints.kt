package app.stickwarlegacy.patches.license

import app.morphe.patcher.Fingerprint

/** Google Play's PairIP application wrapper in Stick War: Legacy 2026.1.3480. */
object PairIpApplicationAttachFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/application/Application;",
    name = "attachBaseContext",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
)

/** Encrypted PairIP startup program invoked before Application.attachBaseContext(). */
object PairIpStartupLauncherFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/StartupLauncher;",
    name = "launch",
    returnType = "V",
    parameters = emptyList(),
)

/** Loads libpairipcore.so, whose native integrity checks terminate a repacked app. */
object PairIpVmRunnerClinitFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/VMRunner;",
    name = "<clinit>",
    returnType = "V",
    parameters = emptyList(),
)

/** Entry point for PairIP-instrumented callbacks; stubbed because libpairipcore is not loaded. */
object PairIpVmRunnerInvokeFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/VMRunner;",
    name = "invoke",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/String;", "[Ljava/lang/Object;"),
)
