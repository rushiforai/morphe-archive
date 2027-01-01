package me.toidicakhia.patches.cloudflare.warp

import app.morphe.patcher.patch.*

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import me.toidicakhia.patches.shared.Constants.WARP_COMPATIBILITY
import me.toidicakhia.patches.shared.option.choiceOption

private const val PATCH = "Post-quantum toggle"
private const val PQ_OPTION_KEY = "postQuantum"
private const val PQ_DISABLED = "disabled"
private const val PQ_ENABLED = "enabled"
private const val PQ_ENABLED_WITH_DOWNGRADES = "enabled_with_downgrades"

private val PQ_ENUM = mapOf(
    PQ_DISABLED to "DISABLED",
    PQ_ENABLED to "ENABLED",
    PQ_ENABLED_WITH_DOWNGRADES to "ENABLED_WITH_DOWNGRADES",
)

@Suppress("unused")
val postQuantumPatch = patch(
    name = PATCH,
    description = "Forces the AppConfiguration postQuantum field to the selected PostQuantumSupport value.",
    default = false,
) {
    compatibleWith(WARP_COMPATIBILITY)
    dependsOn(warpAboutPatch)
    dependsOn(warpExtraPatch)

    val postQuantum by choiceOption(
        key = PQ_OPTION_KEY,
        default = PQ_ENABLED_WITH_DOWNGRADES,
        values = mapOf(
            "Disabled" to PQ_DISABLED,
            "Enabled" to PQ_ENABLED,
            "Enabled with downgrades" to PQ_ENABLED_WITH_DOWNGRADES,
        ),
        title = "Post-quantum support",
        description = "Value written to AppConfiguration.postQuantum (p24).",
        required = true,
    )

    execute {
        val enumField = PQ_ENUM[postQuantum]
            ?: throw PatchException("$PATCH: unknown post-quantum option $postQuantum")
        // p24=post_quantum, boxed enum PostQuantumSupport.
        AppConfigurationConstructorFingerprint.method.addInstructions(
            0,
            "sget-object p24, Lcom/cloudflare/app/data/warpapi/PostQuantumSupport;->$enumField:Lcom/cloudflare/app/data/warpapi/PostQuantumSupport;",
        )
    }
}
