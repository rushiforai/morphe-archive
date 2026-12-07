/*
 * Copyright 2026 KazeXor Patches contributors (Threads X0R)
 * Licensed under GPL-3.0.
 */
package app.zaxor.patches.threads.misc.sharelinks

import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.threads.compat.AppCompatibilities
import app.zaxor.patches.threads.misc.extension.enableStatus
import app.zaxor.patches.threads.misc.extension.requireStatusMethod
import app.zaxor.patches.threads.misc.extension.threadsExtensionPatch
import app.zaxor.patches.threads.misc.settings.settingsPatch

private const val PATCH = "Custom share domain"

@Suppress("unused")
val customShareDomainPatch = bytecodePatch(
    name = PATCH,
    description = "Rewrites shared Threads post domains to embed-friendly or custom hosts (vxthreads.net, fixthreads.net, " +
        "threads.net, or your own host) after stripping tracking parameters. Starts off in Threads X0R settings > Privacy.",
    default = true,
) {
    category("Privacy")
    dependsOn(settingsPatch)
    dependsOn(sanitizeSharingLinksPatch)
    dependsOn(threadsExtensionPatch)
    compatibleWith(*AppCompatibilities.threads())

    execute {
        requireStatusMethod("customShareDomain")
        enableStatus("customShareDomain")
    }
}
