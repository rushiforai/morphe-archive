// SPDX-License-Identifier: AGPL-3.0-or-later

package app.edbfi.patches.rifisfun.ads.disableads

import app.edbfi.behaviour.rifisfun.ads.AdSdks
import app.edbfi.behaviour.rifisfun.app.RifMembers
import app.edbfi.patches.rifisfun.RifPatchStrings
import app.edbfi.patches.rifisfun.rifIsFun
import app.edbfi.patches.shared.rootNode
import app.edbfi.patches.shared.target
import app.reseam.patch.alwaysReturn
import app.reseam.patch.dex.buildInstructions
import app.reseam.patch.patch

private const val IO_EXCEPTION = "Ljava/io/IOException;"

val disableAds = patch(RifPatchStrings.disableads) {
    description(RifPatchStrings.disableadsDescription)
    compatibleWith(rifIsFun)

    execute {
        // Revoking consent would start the SDK, then do nothing. Settings Search reads the same screen.
        resources.editXml("xml", AdSdks.PRIVACY_SCREEN) { AdSdks.removeConsentRow(rootNode()) }
        manifest.edit {
            val providers = findByTag("provider")
            AdSdks.INIT_PROVIDERS.forEach { name -> providers.single { it["android:name"] == name }.setBool("android:enabled", false) }
        }
        // The activity initializer only installs optional ad helpers. Leaving those fields null
        // takes the existing no-helper path without changing the stored ads/feature preference.
        RifMembers.AD_HELPERS.target().alwaysReturn()
        RifMembers.SHOWS_BANNER.target().alwaysReturn(false)
        // The listing loader inserts native ad rows independently of the activity's helper.
        RifMembers.SHOWS_FEED_AD.target().alwaysReturn(false)
        RifMembers.INIT_ADS_SDK.target().alwaysReturn()
        // A list saved before an update that added this patch can hold an ad row, for which rif's list would crash asking
        // the missing helper for its view. rif loads a list it can't read again.
        RifMembers.READ_SAVED_AD.target().method.insertInstructions(
            0,
            buildInstructions {
                // The method ends here, so any register is free.
                newInstance(0, IO_EXCEPTION)
                invokeDirect(IO_EXCEPTION, "<init>", "()V", 0)
                throwValue(0)
            },
        )
    }
}
