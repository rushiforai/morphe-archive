/*
 * Copyright 2026 KazeXor Patches contributors (Threads X0R)
 * Licensed under GPL-3.0.
 */
package app.zaxor.patches.threads.feed.metaai

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.string
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.threads.ads.feedPageFilterPatch
import app.zaxor.patches.threads.compat.AppCompatibilities
import app.zaxor.patches.threads.misc.extension.EXTENSION_PACKAGE
import app.zaxor.patches.threads.misc.extension.enableStatus
import app.zaxor.patches.threads.misc.extension.requireLocals
import app.zaxor.patches.threads.misc.extension.requireStatusMethod
import app.zaxor.patches.threads.misc.extension.threadsExtensionPatch
import app.zaxor.patches.threads.misc.settings.settingsPatch

private const val PATCH = "Hide Meta AI prompts"
private const val META_AI_HOOK = "$EXTENSION_PACKAGE/feed/MetaAiPrompts;"

internal object MetaAiUpsellCheckFingerprint : Fingerprint(
    returnType = "Z",
    filters = listOf(
        string("ask_meta_ai_post_upsell_lifetime_count"),
        string("ask_meta_ai_post_upsell_last_seen_time_ms"),
    ),
)

@Suppress("unused")
val hideMetaAiPromptsPatch = bytecodePatch(
    name = PATCH,
    description = "Suppresses Ask Meta AI post upsells and Meta AI feed units. Starts off. Turn it on in Threads X0R settings > Feed.",
    default = true,
) {
    category("Feed")
    dependsOn(settingsPatch)
    dependsOn(feedPageFilterPatch)
    dependsOn(threadsExtensionPatch)
    compatibleWith(*AppCompatibilities.threads())

    execute {
        requireStatusMethod("hideMetaAiPrompts")

        val upsell = MetaAiUpsellCheckFingerprint.method
        upsell.requireLocals(PATCH, 1)
        upsell.addInstructionsWithLabels(
            0,
            """
                invoke-static { }, $META_AI_HOOK->hideUpsell()Z
                move-result v0
                if-eqz v0, :proceed
                const/4 v0, 0x0
                return v0
            """,
            ExternalLabel("proceed", upsell.getInstruction(0)),
        )

        enableStatus("hideMetaAiPrompts")
    }
}
