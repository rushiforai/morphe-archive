package cv.nguoiquanli.nqlpatches.patches.soundcloud

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import cv.nguoiquanli.nqlpatches.patches.shared.uniqueMatch

/** Enables the client-side SoundCloud Go/Go+ plan flags for personal use. */
@Suppress("unused")
val enableSoundCloudGoPatch = bytecodePatch(
    name = "Enable SoundCloud Go",
    description = "Enables the client-side Go/Go+ plan flags, offline synchronization and ad-free playback. Server-side entitlements such as HQ audio may still be enforced.",
    default = true,
) {
    compatibleWith(soundcloud)
    category(PLAYBACK)
    dependsOn(soundCloudExtension, removeAdsPatch)
    execute {
        val root = "Lcom/soundcloud/android/"
        val feature = Fingerprint(
            definingClass = "${root}configuration/plans/Feature;",
            name = "<init>",
            parameters = listOf("Ljava/lang/String;", "Z", "Ljava/util/List;"),
            returnType = "V",
        ).uniqueMatch().method
        feature.addInstructions(0, """
            invoke-static/range {p1 .. p2}, Lcv/nguoiquanli/nqlpatches/extension/soundcloud/GoFeatures;->enabled(Ljava/lang/String;Z)Z
            move-result p2
        """.trimIndent())

        Fingerprint(
            definingClass = "${root}configuration/plans/UserConsumerPlan;",
            name = "<init>",
            returnType = "V",
            parameters = listOf("Ljava/lang/String;", "Z", "Ljava/lang/String;", "Ljava/util/List;", "Ljava/lang/String;", "Ljava/lang/String;"),
        ).uniqueMatch().method.addInstructions(0, """
            const-string p1, "high_tier"
            const-string p5, "go-plus"
            const-string p6, "SoundCloud Go+"
        """.trimIndent())

        val settings = Fingerprint(
            definingClass = "${root}configuration/data/ConfigurationSettingsStorage;",
            strings = listOf("pending_plan_downgrade"),
            returnType = "${root}configuration/plans/Tier;",
        ).uniqueMatch().method
        val tier = "${root}configuration/plans/Tier;"
        val highField = classDefBy(tier).fields.singleOrNull { it.type == tier && it.name.equals("HIGH", true) }
            ?: throw PatchException("SoundCloud plan tier HIGH field changed")
        settings.addInstructions(0, "sget-object v0, $tier->${highField.name}:$tier\nreturn-object v0")
    }
}
