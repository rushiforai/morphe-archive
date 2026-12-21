package app.mrcool.patches.wallpaperstudio.pro

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.mrcool.patches.wallpaperstudio.wallpaperStudio
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction22c
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

@Suppress("unused")
val unlockProPatch = bytecodePatch(
    name = "Unlock Pro",
    description = "Unlocks Pro features, removes the paywall and disables analytics tracking."
) {
    compatibleWith(wallpaperStudio)

    execute {
        // The repository ORs the lifetime and subscription licenses. Play Billing
        // has no purchases for a sideloaded app, so force the shared getter.
        HasProAccessFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """.trimIndent()
        )

        // Screens that observe the license flow read the status data class
        // instead of the getter. Force its hasProAccess field at construction.
        LicenseStatusCtorFingerprint.method.addInstructions(0, "const/4 v1, 0x1")

        // Several screens and flows bypass the repository and read the two
        // license keys straight from shared preferences. Report both keys as
        // owned at the preferences layer so those checks see Pro as well.
        val preferencesGet = LicensePreferencesGetFingerprint.method
        val keyField = preferencesGet.instructions.filterIsInstance<Instruction22c>()
            .firstOrNull {
                it.opcode == Opcode.IGET_OBJECT &&
                    (it.reference as? FieldReference)?.type == "Ljava/lang/String;"
            }?.reference as? FieldReference
            ?: throw PatchException("License preference key field not found")
        preferencesGet.addInstructionsWithLabels(
            0,
            """
                iget-object v0, p0, $keyField
                const-string v1, "ws_lifetime_license"
                invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
                move-result v2
                const-string v1, "ws_subscription_license"
                invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
                move-result v3
                or-int/2addr v2, v3
                if-eqz v2, :original
                const/4 v0, 0x1
                invoke-static {v0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;
                move-result-object v0
                return-object v0
            """.trimIndent(),
            ExternalLabel("original", preferencesGet.instructions[0])
        )

        // Close the paywall before its UI is built so any leftover upgrade
        // entry point cannot show an upsell. Keep the delegated onCreate call.
        PaywallOnCreateFingerprint.method.addInstructions(
            1,
            """
                invoke-virtual {p0}, Landroid/app/Activity;->finish()V
                return-void
            """.trimIndent()
        )

        // The app enables Firebase Analytics at startup. Force the switch off
        // so events, screen views and automatic session data are not collected.
        SetAnalyticsCollectionFingerprint.method.addInstructions(0, "const/4 p1, 0x0")
    }
}
