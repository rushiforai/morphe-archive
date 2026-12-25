// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.patches.rifisfun.ads.disableads

import app.edbfi.behaviour.rifisfun.ads.AdSdks
import app.edbfi.behaviour.rifisfun.app.RifMembers
import app.edbfi.patches.rifisfun.Catalog
import app.edbfi.patches.rifisfun.RIF_IS_FUN
import app.edbfi.patches.shared.alwaysReturn
import app.edbfi.patches.shared.catalogPatch
import app.edbfi.patches.shared.disableProvider
import app.edbfi.patches.shared.editXml
import app.edbfi.patches.shared.insert
import app.edbfi.patches.shared.mutable
import app.edbfi.patches.shared.provider
import app.morphe.patcher.patch.document

// Not the app's ADS_ENABLED setting: on the free app it also unlocks the "pro" features (galleries, Imgur albums, theme
// scripts, moderator tools, notifications). Each ad path is turned off where it starts instead.
@Suppress("unused")
val disableAdsPatch =
    catalogPatch(Catalog.DISABLEADS) {
        compatibleWith(RIF_IS_FUN)

        execute {
            // The SDKs' manifest providers start them at process start, before the app runs any code of its own.
            document("AndroidManifest.xml").use { manifest -> AdSdks.INIT_PROVIDERS.forEach { manifest.provider(it).disableProvider() } }
            // Revoking consent would start the SDK too, and then do nothing: the setting goes, and with it the result in
            // Settings Search, which reads the same screen.
            RifMembers.INIT_ADS_SDK.mutable().alwaysReturn()
            editXml("res/xml/${AdSdks.PRIVACY_SCREEN}.xml", AdSdks::removeConsentRow)
            // No feed or album ad helper, and so no consent form, ad loader or SDK, and albums keep their own adapter. The
            // app goes on without a helper it couldn't make.
            RifMembers.AD_HELPERS.mutable().alwaysReturn()
            // No feed ad row: the list would crash asking the missing helper for its view.
            RifMembers.SHOWS_FEED_AD.mutable().alwaysReturn(false)
            // Nor one from a list saved before an update that added this patch. The app loads a list it can't read again.
            RifMembers.READ_SAVED_AD.mutable().insert(
                0,
                """
                    new-instance p1, Ljava/io/IOException;
                    invoke-direct { p1 }, Ljava/io/IOException;-><init>()V
                    throw p1
                """,
            )
            // No banner: the pane layout then hides the banner's frame, as it does on a layout without room for it.
            RifMembers.SHOWS_BANNER.mutable().alwaysReturn(false)
        }
    }
