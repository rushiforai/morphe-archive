package app.hagiahaya.patches.slack.featureflags

import app.hagiahaya.patches.shared.Constants.COMPATIBILITY_SLACK
import app.hagiahaya.patches.shared.requireExtensionMethods
import app.hagiahaya.patches.slack.settings.addPatchedFeature
import app.hagiahaya.patches.slack.settings.settingsPatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.findFreeRegister

private const val EXTENSION_CLASS = "Lapp/hagiahaya/extension/slack/FeatureFlagsPatch;"

@Suppress("unused")
val featureFlagsPatch = patch(
    name = "Feature flags",
    description = "Adds a screen to the patch settings to turn the feature flags of Slack on or off, " +
        "which can enable features and experiments Slack has not released yet.",
    default = true
) {
    compatibleWith(COMPATIBILITY_SLACK)

    dependsOn(settingsPatch)

    execute {
        requireExtensionMethods(EXTENSION_CLASS, "onStoreCreated", "override")
        addPatchedFeature("featureFlags")

        // Keep the store once it is initialized as an object. The flags it loads afterwards
        // are read only when the settings are opened.
        FeatureFlagStoreConstructorFingerprint.let {
            val superConstructorIndex = it.instructionMatches.first().index
            it.method.addInstruction(
                superConstructorIndex + 1,
                "invoke-static/range { p0 .. p0 }, $EXTENSION_CLASS->onStoreCreated($FEATURE_FLAG_STORE_CLASS)V"
            )
        }

        // An overridden flag skips the check of its dependencies, as a flag forced on in Slack does.
        ResolveFeatureFlagFingerprint.method.apply {
            val register = findFreeRegister(0)
            addInstructionsWithLabels(
                0,
                """
                    invoke-static/range { p1 .. p1 }, $EXTENSION_CLASS->override(Lslack/featureflag/FeatureFlagEnum;)I
                    move-result v$register
                    if-ltz v$register, :check
                    return v$register
                    :check
                    nop
                """
            )
        }
    }
}
