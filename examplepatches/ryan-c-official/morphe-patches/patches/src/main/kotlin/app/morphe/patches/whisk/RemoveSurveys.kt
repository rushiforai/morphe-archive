/*
 * Google Flow (com.google.android.apps.labs.whisk) - remove Google Play surveys.
 *
 * The app ships Google's in-app survey library (com.google.android.libraries.surveys)
 * with SurveyActivity (com.google.android.libraries.surveys.internal.view.SurveyActivity).
 * This is separate from the HATS channel — SurveyActivity is the Google Play / Hat
 * survey overlay that renders a rating/satisfaction popup.
 *
 * ANCHORING: direct class name — com.google.android.libraries.surveys is a Google
 * SDK package, not obfuscated by R8.
 *
 * Stubbing onCreate to finish() prevents the survey overlay from ever rendering.
 */
package app.morphe.patches.whisk

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod

private const val COMPATIBLE_PACKAGE = "com.google.android.apps.labs.whisk"

private const val SURVEY_ACTIVITY =
    "Lcom/google/android/libraries/surveys/internal/view/SurveyActivity;"


private fun MutableMethod.clearTryBlocks() {
    val impl = this.implementation ?: return
    try {
        var cls: Class<*>? = impl::class.java
        while (cls != null) {
            try {
                val f = cls.getDeclaredField("tryBlocks")
                f.isAccessible = true
                (f.get(impl) as? MutableList<*>)?.clear()
                return
            } catch (nsf: NoSuchFieldException) {
                cls = cls.superclass
            }
        }
    } catch (e: Exception) {
        // best effort
    }
}

@Suppress("unused")
val removeSurveys: Patch = bytecodePatch(
    name = "Remove Google Play surveys",
    description = "Stubs SurveyActivity.onCreate to immediately finish(). Prevents the Google " +
        "Play in-app survey overlay (satisfaction/rating popup) from ever rendering. " +
        "Complementary to 'Disable HATS surveys' which kills the HATS plugin channel.",
) {
    compatibleWith(
        Compatibility(
            packageName = COMPATIBLE_PACKAGE,
            name = "Google Flow",
            apkFileType = ApkFileType.APK,
        ),
    )

    execute {
        val cls = mutableClassDefByOrNull(SURVEY_ACTIVITY)
            ?: error("SurveyActivity not found in this build")

        val onCreate = cls.methods.firstOrNull {
            it.name == "onCreate" && it.parameterTypes.size == 1 &&
                it.parameterTypes[0] == "Landroid/os/Bundle;"
        } ?: error("onCreate not found on $SURVEY_ACTIVITY")

        val total = onCreate.instructions.size
        onCreate.removeInstructions(0, total)
        onCreate.clearTryBlocks()
        // Use invoke-virtual/range because .locals may be high (p0 > v15).
        onCreate.addInstruction(0, "invoke-virtual/range {p0 .. p0}, Landroid/app/Activity;->finish()V")
        onCreate.addInstruction(1, "return-void")
    }
}
