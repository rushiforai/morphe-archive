/*
 * Copyright 2026 wchill, IMXEren.
 * https://github.com/wchill/patcheddit
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */

package app.mix.patches.reddit.sync.upstream.wchill.fix.slink

import app.mix.patches.reddit.sync.extension.sharedExtensionPatch
import app.mix.patches.reddit.sync.shared.Constants.COMPATIBILITY_SYNC
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel

private const val EXTENSION = "Lapp/mix/extension/syncforreddit/links/FixSLinksPatch;"

@Suppress("unused")
val fixSLinksPatch = patch(
    name = "Fix /s/ links",
    default = true,
) {
    dependsOn(sharedExtensionPatch)
    compatibleWith(COMPATIBILITY_SYNC)

    execute {
        LinkHelperOpenLinkFingerprint.method.apply {
            addInstructions(
                0,
                """
                    invoke-static { p3 }, $EXTENSION->patchResolveSLink(Ljava/lang/String;)Z
                    move-result t0
                    if-eqz t0, :continue
                    return t0
                """,
                ExternalLabel("continue", getInstruction(0)),
            )
        }
        SetAuthorizationHeaderFingerprint.method.addInstruction(
            0,
            "invoke-static { p0 }, $EXTENSION->patchSetAccessToken(Ljava/lang/String;)V",
        )
    }
}
