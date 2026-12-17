package app.template.patches.movinglife

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.MOVINGLIFE_COMPATIBILITY

private const val THEME_ENGINE_SKIP_CLASS = "Lapp/template/extension/MovingLifeThemeEngine;"

private val FourGuideActivityInitFingerprint = Fingerprint(
    definingClass = "Lcom/moving/movinglife/ui/home/FourGuideActivity;",
    name = "init",
    returnType = "V",
    parameters = emptyList(),
)

/**
 * Skips MovingLife's repetitive onboarding/guide screen once the user already has
 * local weigh-in history stored on the device.
 */
@Suppress("unused")
val movingLifeCleanUiPatch = bytecodePatch(
    name = "Skip onboarding & nags",
    description = "Skips MovingLife's repetitive guide/onboarding screen when local weigh-in history already exists on the device.",
    default = true,
) {
    compatibleWith(MOVINGLIFE_COMPATIBILITY)
    extendWith("extensions/extension.mpe")

    execute {
        val method = FourGuideActivityInitFingerprint.methodOrNull ?: return@execute
        val impl = method.implementation ?: return@execute
        val localCount = impl.registerCount - method.parameterTypes.size - 1
        if (localCount >= 1) {
            method.addInstructions(
                0,
                """
                    invoke-static/range { p0 .. p0 }, $THEME_ENGINE_SKIP_CLASS->maybeSkipOnboarding(Landroid/app/Activity;)Z
                    move-result v0
                    if-eqz v0, :ml_keep_guide
                    return-void
                    :ml_keep_guide
                    nop
                """.trimIndent(),
            )
        } else {
            method.addInstructions(
                0,
                "invoke-static/range { p0 .. p0 }, $THEME_ENGINE_SKIP_CLASS->maybeSkipOnboarding(Landroid/app/Activity;)Z",
            )
        }
    }
}
