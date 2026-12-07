package app.dutchpharaoh.patches.gearslip.music

import app.dutchpharaoh.patches.shared.Constants.COMPATIBILITY_GEARSLIP
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/**
 * Based on JohninNL's "Keep music player entries" patch (nl-morphe-patches),
 * rewritten for Gearslip 0.4.0-alpha.
 *
 * Gearslip 0.4.0-alpha builds the drawer tiles per package. When a package has a car
 * template service of the Settings category (such as YT Music Morphe, which adds a car
 * settings screen) and also a MediaBrowserService, Gearslip treats the template service
 * as the app's only screen and never adds the music player tile.
 *
 * This patch drops the Settings template service whenever the same package also has a
 * media browser, so the drawer shows the player instead.
 */
@Suppress("unused")
val keepMusicPlayerEntriesPatch = patch(
    name = "Keep music player entries",
    description = "Shows only the music player when an app also provides a car Settings service, " +
        "including YT Music Morphe.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GEARSLIP)

    execute {
        CarDrawerTilesFingerprint.method.apply {
            val templateAppType = parameterTypes[0].toString()

            // TemplateApp.getKind(): the first String getter called on the template app.
            val getKind = instructions.firstNotNullOfOrNull { instruction ->
                if (instruction.opcode != Opcode.INVOKE_VIRTUAL) return@firstNotNullOfOrNull null
                instruction.getReference<MethodReference>()?.takeIf { reference ->
                    reference.definingClass == templateAppType &&
                        reference.returnType == "Ljava/lang/String;" &&
                        reference.parameterTypes.isEmpty()
                }
            } ?: throw PatchException("TemplateApp kind getter not found")

            // Static method with 4 parameters: p0 = TemplateApp, p1 = MediaApp.
            // v0 and v1 are free at index 0.
            addInstructionsWithLabels(
                0,
                """
                    if-eqz p0, :keep
                    if-eqz p1, :keep
                    invoke-virtual { p0 }, $getKind
                    move-result-object v0
                    const-string v1, "settings"
                    invoke-virtual { v0, v1 }, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z
                    move-result v0
                    if-eqz v0, :keep
                    const/4 p0, 0x0
                """,
                ExternalLabel("keep", getInstruction(0)),
            )
        }
    }
}
