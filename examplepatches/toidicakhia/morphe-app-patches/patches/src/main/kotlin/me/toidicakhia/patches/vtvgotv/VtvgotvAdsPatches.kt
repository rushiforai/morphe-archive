package me.toidicakhia.patches.vtvgotv

import app.morphe.patcher.patch.*

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.matchSingle
import app.morphe.util.indexOfFirstInstructionOrThrow
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import me.toidicakhia.patches.shared.Constants.VTVGOTV_COMPATIBILITY

/**
 * Skips the startup/welcome video ad before its IMA session is created and
 * makes the VAST ad-config repository return no tag, so in-player pre-roll
 * and mid-roll breaks are never scheduled either.
 */
@Suppress("unused")
val vtvgotvRemoveVideoAdsPatch = patch(
    name = "Remove video ads",
    description = "Removes the startup video ad and in-player pre-roll/mid-roll ads.",
    default = true,
) {
    compatibleWith(VTVGOTV_COMPATIBILITY)

    execute {
        StartupAdControllerConstructorFingerprint.matchSingle().method.apply {
            // Finish the startup ad state machine with HAS_ACTIVE_PLAN
            // (uq7.x) before the constructor launches its event collector.
            // i() releases the IMA player and emits the terminal event
            // buffered on the channel, so the splash screen advances straight
            // to the app.
            val launchIndex = indexOfFirstInstructionOrThrow {
                opcode == Opcode.INVOKE_STATIC &&
                    getReference<MethodReference>()?.let { reference ->
                        reference.definingClass == "Lyo8;" && reference.name == "a"
                    } == true
            }
            addInstructions(
                launchIndex,
                """
                    sget-object p1, Luq7;->x:Luq7;
                    invoke-virtual {p0, p1}, Lm9;->i(Luq7;)V
                    return-void
                """.trimIndent(),
            )
        }

        DisplayAdConfigFingerprint.matchSingle().method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return-object v0
            """.trimIndent(),
        )
    }
}

/**
 * Blocks the advertiser/v21.0/ads commerce request and returns an empty
 * product list, so the player's product ad slots never get populated.
 */
@Suppress("unused")
val vtvgotvBlockProductAdsPatch = patch(
    name = "Block product ad banners",
    description = "Blocks in-player shopping/product ad overlays and banners. Promotional rows returned by content APIs are not affected.",
    default = true,
) {
    compatibleWith(VTVGOTV_COMPATIBILITY)

    execute {
        CommerceAdFetcherFingerprint.matchSingle().method.addInstructions(
            0,
            """
                invoke-static {}, Ljava/util/Collections;->emptyList()Ljava/util/List;
                move-result-object v0
                return-object v0
            """.trimIndent(),
        )
    }
}
