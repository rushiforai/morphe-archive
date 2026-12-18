package app.laftel.patches.shared.misc.extension

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.patch

/** Smali descriptor of the extension helper (extensions/extension/.../shared/Utils.java). */
internal const val EXTENSION_UTILS_CLASS = "Lapp/laftel/extension/shared/Utils;"

/**
 * Matches `laftel.net.laftel.MainApplication.onCreate()`. This is the earliest app entry point.
 * The first-party class name is not obfuscated by R8, so it stays stable across releases.
 */
internal object MainApplicationOnCreateFingerprint : Fingerprint(
    definingClass = "Llaftel/net/laftel/MainApplication;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf(),
)

/**
 * Internal patch (no name: hidden in Morphe Manager / CLI lists).
 *
 * Merges the extension DEX (`extensions/extension.mpe`) into the app and passes the Application
 * context to [EXTENSION_UTILS_CLASS]. Every patch that calls extension code must
 * `dependsOn(sharedExtensionPatch)`.
 */
val sharedExtensionPatch = patch {
    extendWith("extensions/extension.mpe")

    execute {
        // Fail early with a clear error if the extension DEX was not merged.
        classDefBy(EXTENSION_UTILS_CLASS)
    }

    finalize {
        // Run in finalize, which runs in reverse dependency order. The context is then set
        // before any instruction that other patches insert at index 0 of the same method.
        MainApplicationOnCreateFingerprint.method.addInstruction(
            0,
            "invoke-static/range { p0 .. p0 }, $EXTENSION_UTILS_CLASS->setContext(Landroid/content/Context;)V",
        )
    }
}
