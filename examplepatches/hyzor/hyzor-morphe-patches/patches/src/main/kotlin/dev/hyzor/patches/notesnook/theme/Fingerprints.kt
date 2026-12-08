package dev.hyzor.patches.notesnook.theme

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall

/**
 * `RNMMKVModule.install()Z`, the synchronous JS entry that initialises the
 * `react-native-mmkv-storage` module: it calls `migrate()` (which runs `MMKV.initialize`)
 * and then the native `nativeInstall(J, String)` binding.
 *
 * No defining class is pinned — the module's generated spec also declares an abstract
 * `install()Z` that never calls `nativeInstall`, so the filter alone resolves exactly one
 * concrete method.
 */
internal object MmkvInstallFingerprint : Fingerprint(
    name = "install",
    returnType = "Z",
    parameters = emptyList(),
    filters = listOf(
        methodCall(
            name = "nativeInstall",
            parameters = listOf("J", "Ljava/lang/String;"),
            returnType = "V",
        ),
    ),
)
