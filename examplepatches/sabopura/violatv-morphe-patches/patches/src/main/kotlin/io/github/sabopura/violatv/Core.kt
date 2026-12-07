package io.github.sabopura.violatv

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.packageMetadata
import io.github.sabopura.violatv.hooks.Ledger
import io.github.sabopura.violatv.hooks.writeApplied
import io.github.sabopura.violatv.registry.Feature
import io.github.sabopura.violatv.registry.Registry

/**
 * A Twitch version ViolaTV supports, and the features that don't work on it because Twitch's code there differs
 * from what their targets find. The newest version leaves nothing out.
 */
class TwitchVersion(val version: String, val leftOut: List<Feature> = listOf()) {
    /** What Morphe Manager shows beside the version: the features this version goes without, by their settings titles. */
    val description: String?
        get() = leftOut.filterNot { it.internal }.takeIf { it.isNotEmpty() }?.let { features ->
            "Works without: " + features.joinToString(", ") { it.title.en } + ". Every feature works on ${supportedTwitch.first().version}."
        }
}

/**
 * The Twitch versions ViolaTV supports, newest first (S2, 2026-11-29): the newest Twitch and the one before it, so a
 * viewer can stay on the version they have while Twitch updates. Morphe Manager recommends the newest and offers the
 * other with the features it goes without; the app's settings and report name the same ones. Gate S2 patches each
 * version and fails when what is left out there differs from [TwitchVersion.leftOut].
 */
val supportedTwitch = listOf(
    TwitchVersion("32.3.0"),
    TwitchVersion("32.2.0"),
)

internal val TWITCH = Compatibility(
    name = "Twitch",
    packageName = "tv.twitch.android.app",
    apkFileType = ApkFileType.APKM,
    appIconColor = 0x9146FF,
    targets = supportedTwitch.map { AppTarget(version = it.version, description = it.description) },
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
