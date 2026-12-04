package app.template.patches.fishingpoints.misc.gms

import app.template.patches.fishingpoints.misc.signature.spoofSignaturePatch
import app.template.patches.shared.Constants.COMPATIBILITY_FISHINGPOINTS
import app.template.patches.shared.misc.gms.gmsCoreSupportPatch

// The base map is drawn by Google Play services' Maps module, which checks the app's Maps key
// against the real installed certificate, so a re-signed build shows a blank map ("Authorization
// failure"); "Spoof signature" cannot reach that check. With this patch the app loads the Maps
// module from MicroG RE, which draws its own map without Google's key check. Off by default: the
// rest of the app works without it, and the extension asks the user to install MicroG RE on every
// launch until it is installed. Pulls in "Spoof signature", which Firebase and place search need.
@Suppress("unused")
val gmsCoreSupportPatch = gmsCoreSupportPatch(
    fromPackageName = "com.gregacucnik.fishingpoints",
    // SHA-1 of the developer's signing certificate (see FISHINGPOINTS_CERTIFICATE).
    spoofedPackageSignature = "0e6e3acf6b52462299401dd92c76e77043c0fe42",
    mainActivityOnCreateFingerprint = WelcomeActivityOnCreateFingerprint,
    compatibility = COMPATIBILITY_FISHINGPOINTS,
    default = false,
    dependencies = setOf(spoofSignaturePatch),
    // No clone: the keys are tied to the original package name.
    allowClone = false,
    extraDescription = "Needed to show the map.",
)
