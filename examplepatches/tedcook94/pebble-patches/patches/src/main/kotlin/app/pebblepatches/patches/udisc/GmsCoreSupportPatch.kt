package app.pebblepatches.patches.udisc

import app.pebblepatches.patches.shared.Constants.COMPATIBILITY_UDISC
import app.pebblepatches.patches.shared.gms.gmsCoreSupportPatch

@Suppress("unused")
val udiscGmsCoreSupportPatch = gmsCoreSupportPatch(
    packageName = "com.regasoftware.udisc",
    // CN=Matthew Krueger, OU=Rega Software LLC (UDisc's Play Store signing certificate).
    originalSignatureSha1 = "35a8427554858bef8183bdcc2a56e2061b6a9c9a",
    compatibility = COMPATIBILITY_UDISC,
    extension = "extensions/udisc.mpe",
    applicationOnCreate = UDiscApplicationOnCreateFingerprint,
    usesComposeMaps = true,
)
