package io.github.sabopura.violatv

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.packageMetadata
import io.github.sabopura.violatv.hooks.Ledger
import io.github.sabopura.violatv.hooks.writeApplied

/** The one Twitch build ViolaTV supports until 1.0.0 (decided 2026-11-24). */
internal val TWITCH = Compatibility(
    name = "Twitch",
    packageName = "tv.twitch.android.app",
    apkFileType = ApkFileType.APKM,
    appIconColor = 0x9146FF,
    targets = listOf(AppTarget(version = "32.2.0")),
)

/**
 * Every ViolaTV patch depends on this one. It runs first and finishes last: it brings the extension,
 * starts a fresh ledger, and after all patches ran writes what they applied and skipped into the app.
 */
internal val ledgerPatch = bytecodePatch {
    compatibleWith(TWITCH)
    extendWith("extensions/extension.mpe")

    execute {
        Ledger.reset()
    }

    finalize {
        writeApplied(Ledger.json(packageMetadata.versionName))
    }
}
