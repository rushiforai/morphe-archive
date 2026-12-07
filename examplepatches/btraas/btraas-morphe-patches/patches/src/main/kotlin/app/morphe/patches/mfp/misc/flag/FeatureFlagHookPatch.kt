package app.morphe.patches.mfp.misc.flag

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.string
import app.morphe.patches.mfp.misc.settings.settingsPatch
import com.android.tools.smali.dexlib2.AccessFlags

private const val EXTENSION_CLASS =
    "Lapp/morphe/extension/mfp/patches/FeatureFlagPatch;"

/**
 * Remote feature flag lookup by flag name, e.g. "today-ad-roadblock-android-2026-09".
 * Returns a treatment wrapper ("on", "off", "control", ...).
 */
internal object FeatureFlagLookupFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf("Ljava/lang/String;", "Ljava/util/Map;"),
    filters = listOf(
        string("control")
    )
)

/**
 * Lets the extension override remote feature flag treatments.
 */
val featureFlagHookPatch = bytecodePatch(
    description = "Hooks remote feature flag lookups."
) {
    dependsOn(settingsPatch)

    execute {
        FeatureFlagLookupFingerprint.method.apply {
            val treatmentType = returnType

            addInstructionsWithLabels(
                0,
                """
                    invoke-static { p1 }, $EXTENSION_CLASS->overrideFlag(Ljava/lang/String;)Ljava/lang/String;
                    move-result-object v0
                    if-eqz v0, :original
                    new-instance v1, $treatmentType
                    invoke-direct { v1, v0 }, $treatmentType-><init>(Ljava/lang/String;)V
                    return-object v1
                    :original
                    nop
                """
            )
        }
    }
}
