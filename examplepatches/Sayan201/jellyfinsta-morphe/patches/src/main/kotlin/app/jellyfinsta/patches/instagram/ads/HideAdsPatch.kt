/*
 * Copyright (C) 2026 brosssh / Jellyfinsta / piko <https://github.com/Sayan201/jellyfinsta-morphe>
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.jellyfinsta.patches.instagram.ads

import app.jellyfinsta.patches.instagram.misc.mobileconfig.overrideMobileConfigBooleanFlag
import app.jellyfinsta.patches.instagram.utils.Constants.COMPATIBILITY_INSTAGRAM
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchFirst
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode

private const val MEDIA_CLASS = "Lcom/instagram/feed/media/Media;"

private object DisableAdsFingerprint : Fingerprint(
    strings = listOf("Is ad pod"),
)

private object ContextualFeedFilterFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(
        opcode(Opcode.CHECK_CAST, location = MatchFirst()),
        methodCall(smali = "Ljava/lang/String;->equals(Ljava/lang/Object;)Z"),
        methodCall(parameters = listOf(), returnType = MEDIA_CLASS),
        string("ig4a-instagram-schema"),
        string("itas-android"),
    ),
)

private object FeedAdInsertionFingerprint : Fingerprint(
    returnType = "Z",
    filters = listOf(
        string("instagram_ad_async_ad_controller_action_success"),
        string("timeline_request"),
        methodCall(definingClass = MEDIA_CLASS, parameters = listOf(), returnType = "Z"),
    ),
)

@Suppress("unused")
val hideAdsPatch =
    patch(
        name = "Hide ads",
        default = true,
    ) {
        compatibleWith(COMPATIBILITY_INSTAGRAM)

        dependsOn(
            // Legacy brosssh flag (removed in 435+, kept harmlessly) + active 456 story promo/midcard flags.
            overrideMobileConfigBooleanFlag(override = "110800::0" to false),
            overrideMobileConfigBooleanFlag(override = "114983::0" to false), // ig_stories_restyle_midcard::is_enabled
            overrideMobileConfigBooleanFlag(override = "95150::1" to false), // ig_stories_music_midcard::is_enabled
            overrideMobileConfigBooleanFlag(override = "84366::0" to false), // ig_stories_ayt_midcard::is_enabled
        )

        execute {
            DisableAdsFingerprint.method.addInstructions(
                0,
                """
                const/4 v0, 0x0
                return v0
                """.trimIndent(),
            )

            val isAd = FeedAdInsertionFingerprint.instructionMatches.last().methodReference
            ContextualFeedFilterFingerprint.let {
                val getMedia = it.instructionMatches[2].methodReference
                it.method.addInstructions(
                    1,
                    """
                    if-eqz p1, :jelly_original
                    invoke-virtual/range {p1 .. p1}, $getMedia
                    move-result-object v0
                    if-eqz v0, :jelly_original
                    invoke-virtual {v0}, $isAd
                    move-result v0
                    if-eqz v0, :jelly_original
                    const/4 v0, 0x0
                    return v0
                    """.trimIndent(),
                    ExternalLabel("jelly_original", it.method.getInstruction(1)),
                )
            }
        }
    }
