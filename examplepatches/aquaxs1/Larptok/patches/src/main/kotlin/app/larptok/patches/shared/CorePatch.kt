package app.larptok.patches.shared

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch

private const val LARPTOK = "Lapp/larptok/extension/Larptok;"

internal object MainActivityOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/ss/android/ugc/aweme/main/MainActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)

/**
 * Larptok's start: MainActivity.onCreate tells the extension the app is up, so whole-window
 * customizations (effects, backgrounds, profile animations) can follow every screen.
 */
internal val larptokCorePatch = bytecodePatch {
    extendWith("extensions/extension.mpe")

    execute {
        MainActivityOnCreateFingerprint.method.addInstructions(
            0,
            "invoke-static/range { p0 .. p0 }, $LARPTOK->onMainActivity(Landroid/app/Activity;)V",
        )
    }
}
