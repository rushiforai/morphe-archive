/*
 * Copyright © 2026 Arvind Ji (Jigar Morphe)
 * https://github.com/official-Arvind/Jigar-Morphe
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.linkedin.patches.feed

import app.linkedin.patches.shared.Constants.COMPATIBILITY_LINKEDIN
import app.linkedin.patches.shared.Constants.EXTENSION_PACKAGE
import app.linkedin.patches.shared.markIncluded
import app.linkedin.patches.shared.settingsPatch
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch

private const val BOTTOM_MANAGER = "Lcom/linkedin/android/feed/pages/shareactions/UpdateScreenCaptureManagerImpl\$"

/** Registers the Activity screen-capture callback that opens the share sheet after a screenshot of a post. */
private val registerScreenCapture = Fingerprint(
    definingClass = "Lcom/linkedin/android/feed/pages/shareactions/UpdateScreenCaptureManagerImpl;",
    name = "register",
)

@Suppress("unused")
val disableScreenshotSheetPatch = bytecodePatch(
    name = "Disable screenshot share sheet",
    description = "Taking a screenshot of a post no longer opens LinkedIn's share sheet.",
    default = true
) {
    category("Privacy")
    compatibleWith(COMPATIBILITY_LINKEDIN)
    dependsOn(settingsPatch)

    execute {
        markIncluded("isDisableScreenshotSheetIncluded")

        registerScreenCapture.method.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $EXTENSION_PACKAGE/ScreenshotPatch;->skipRegistration()Z
                move-result v0
                if-eqz v0, :register
                return-void
                :register
                nop
            """
        )

        // The callback itself, in case a LinkedIn update registers it somewhere else: a capture then opens nothing.
        var captures = 0
        classDefForEach { def ->
            if (!def.type.startsWith(BOTTOM_MANAGER)) return@classDefForEach
            mutableClassDefBy(def).methods.forEach { method ->
                if (method.name != "onScreenCaptured" || method.parameterTypes.isNotEmpty()) return@forEach
                if (method.returnType != "V") return@forEach
                method.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static {}, $EXTENSION_PACKAGE/ScreenshotPatch;->skipCapture()Z
                        move-result v0
                        if-eqz v0, :capture
                        return-void
                        :capture
                        nop
                    """,
                )
                captures++
            }
        }
        if (captures == 0) throw PatchException("LinkedIn: the screen capture callback was not found")

        // 4.1.1276 registers the capture callback on the SDUI fragment, not on the feed manager hooked above: this
        // is the callback that actually runs when a screenshot is taken on this version.
        classDefForEach { def ->
            if (!def.type.startsWith("Lcom/linkedin/android/infra/sdui/view/SduiFragment$")) return@classDefForEach
            mutableClassDefBy(def).methods.forEach { method ->
                if (method.name != "onScreenCaptured" || method.parameterTypes.isNotEmpty()) return@forEach
                if (method.returnType != "V") return@forEach
                method.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static {}, $EXTENSION_PACKAGE/ScreenshotPatch;->skipCapture()Z
                        move-result v0
                        if-eqz v0, :capture
                        return-void
                        :capture
                        nop
                    """,
                )
            }
        }
    }
}
