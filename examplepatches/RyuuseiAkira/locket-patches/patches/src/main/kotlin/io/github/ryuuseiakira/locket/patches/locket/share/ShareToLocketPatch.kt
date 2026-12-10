// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/locket/share/ShareToLocketPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Android Share Sheet (ACTION_SEND) to Locket composer patch

package io.github.ryuuseiakira.locket.patches.locket.share

import app.morphe.patcher.patch.patch
import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import io.github.ryuuseiakira.locket.patches.shared.Constants.CATEGORY_CAMERA_MEDIA
import io.github.ryuuseiakira.locket.patches.shared.Constants.COMPATIBILITY_LOCKET
import io.github.ryuuseiakira.locket.patches.shared.PatchFeatureId
import io.github.ryuuseiakira.locket.patches.shared.ensureMainActivityShareIntentFilter
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesMutation
import io.github.ryuuseiakira.locket.patches.shared.markFeatureAppliedInMainApplication
import io.github.ryuuseiakira.locket.patches.shared.queueBundleMutations
import io.github.ryuuseiakira.locket.patches.shared.withManifestApplication

/**
 * Attachment: `AndroidManifest.xml` (`ACTION_SEND` `<intent-filter>` for image and video MIME types
 * on `MainActivity`), existing `MainActivity` launch/new-intent hooks (`LocketShareReceiver`), and
 * deduplicated Hermes singletons (`CommandChannel` + `HomeDraftsBridge`).
 * Mechanism: Lets users share any photo or video directly from Gallery, Chrome, Discord, or other
 * Android apps into Locket's `POSTCAPTURE` composer with optional `EXTRA_TEXT` caption prefilled.
 * Stages `content://` streams immediately on a background daemon I/O thread (50 MiB safety cap)
 * and defers JS delivery until both `Home` mounts and `LocketAppLock` is unlocked.
 * Constraint: Works standalone even when `Moment drafts` is deselected; leaves `Home` (`fn#52236`)
 * untouched (`0` bytes modified). Toggleable live in Akira Patches Settings.
 */
@Suppress("unused")
val shareToLocketPatch = patch(
    name = "Share to Locket",
    description = "Adds Locket to Android's system Share sheet so you can share photos and videos from Gallery, Chrome, or other apps straight into Locket's post-capture composer. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)

    dependsOn(spoofSignaturePatch, locketSettingsMenuPatch)

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.SHARE_TO_LOCKET)

        withManifestApplication {
            ensureMainActivityShareIntentFilter()
        }

        queueBundleMutations(
            "Share to Locket",
            HermesMutation.CommandChannel,
            HermesMutation.HomeDraftsBridge,
        )
    }
}
