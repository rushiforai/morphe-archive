/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */

package app.mix.patches.reddit.sync.fixes

import app.mix.patches.reddit.sync.extension.sharedExtensionPatch
import app.mix.patches.reddit.sync.shared.Constants.COMPATIBILITY_SYNC
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.replaceStrings
import app.morphe.patcher.string
import app.morphe.patcher.util.smali.ExternalLabel

private const val DELETED_AUTHOR = "Lapp/mix/extension/syncforreddit/profile/DeletedAuthor;->handled(Ljava/lang/String;)Z"
private const val PROFILE_URL = """http(s)*://(www\.|m\.)*reddit\.com/u(ser)*/([\.\+a-zA-Z0-9_-])+"""

/** A hyphen isn't a word character, so the stock word boundary never matches after one. */
@Suppress("unused")
val fixProfileLinksPatch = patch(
    name = "Fix profile links",
    description = "Opens usernames ending with a hyphen in Sync, and stops deleted authors from opening the browser.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SYNC)
    dependsOn(sharedExtensionPatch)

    execute {
        replaceStrings(
            string("""$PROFILE_URL(\b|/|\?)""", StringComparisonType.EQUALS) to """$PROFILE_URL(\b|${'$'}|/|\?)""",
        )

        OpenLinkFingerprint.method.apply {
            addInstructions(0, """
                invoke-static/range { p3 .. p3 }, $DELETED_AUTHOR
                move-result t0
                if-eqz t0, :open
                return t0
            """, ExternalLabel("open", getInstruction(0)))
        }
        OpenProfileFingerprint.method.apply {
            addInstructions(0, """
                invoke-static { p1 }, $DELETED_AUTHOR
                move-result t0
                if-eqz t0, :open
                return-void
            """, ExternalLabel("open", getInstruction(0)))
        }
    }
}
