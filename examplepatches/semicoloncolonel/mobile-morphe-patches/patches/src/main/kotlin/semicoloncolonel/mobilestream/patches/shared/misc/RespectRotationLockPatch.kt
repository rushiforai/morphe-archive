package semicoloncolonel.mobilestream.patches.shared.misc

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Element
import semicoloncolonel.mobilestream.patches.fawesome.shared.Constants as Fawesome
import semicoloncolonel.mobilestream.patches.mgm.shared.Constants as Mgm
import semicoloncolonel.mobilestream.patches.starz.shared.Constants as Starz
import semicoloncolonel.mobilestream.patches.sundancenow.shared.Constants as SundanceNow

// Video players often ask for a sensor orientation, most often
// sensorLandscape (6). Sensor orientations follow the phone's position even
// when auto-rotate is off, so the video flips between the two landscape sides
// while the phone is locked. The matching user orientation (userLandscape,
// 11) turns the screen only when auto-rotate is on.
//
// Two places set the orientation:
//   - the manifest, as android:screenOrientation on an activity. Starz 6.12.3
//     (AVideoPlayer, QuickPlayActivity), the three MGM+ 243 players for live
//     TV, trailers, and downloads, the Sundance Now 5.0.30.1 player, and the
//     Fawesome 21.6 player and portrait screens use sensor values. Each one is
//     swapped for its user value.
//   - Activity.setRequestedOrientation. MGM+ asks for 6 in
//     AmazonPlayerActivity and MoviePlayerActivity, and Sundance Now's
//     Brightcove player passes on the value of its fullscreen event. Every such
//     call on an activity now goes through RotationLock, which swaps sensor
//     values the same way. Every getRequestedOrientation call goes through it
//     too, so an app that compares the value with the one it asked for still
//     sees its own value.


// Sensor orientations and their user counterparts, by manifest name and by
// value.
private val USER_ORIENTATIONS = mapOf(
    "sensorLandscape" to "userLandscape",
    "sensorPortrait" to "userPortrait",
    "sensor" to "user",
    "fullSensor" to "fullUser",
    "6" to "11",
    "7" to "12",
    "4" to "2",
    "10" to "13",
)

private val userOrientationManifestPatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { document ->
            listOf("activity", "activity-alias").forEach { tag ->
                val activities = document.getElementsByTagName(tag)
                for (index in 0 until activities.length) {
                    val activity = activities.item(index) as Element
                    val user = USER_ORIENTATIONS[activity.getAttribute("android:screenOrientation")] ?: continue
                    activity.setAttribute("android:screenOrientation", user)
                }
            }
        }
    }
}

@Suppress("unused")
val respectRotationLockPatch = bytecodePatch(
    name = "Respect rotation lock (experimental)",
    description = "Stops the player from flipping upside down when you turn the phone with " +
        "auto-rotate off. Experimental and not yet confirmed on a device.",
    default = false,
) {
    category("Playback")
    compatibleWith(
        Starz.PLAYER_FEATURES_COMPATIBILITY,
        Mgm.PLAYER_FEATURES_COMPATIBILITY,
        SundanceNow.PLAYER_FEATURES_COMPATIBILITY,
        Fawesome.PLAYER_FEATURES_COMPATIBILITY,
    )

    dependsOn(userOrientationManifestPatch)
    extendWith("extensions/extension.mpe")

    execute {
        // These apps call setRequestedOrientation on their own activity
        // types, so calls that name a subclass are routed too. The manifest
        // covers each app's player, so no call is required.
        routeOrientationCalls(required = emptySet(), includeSubclasses = true)
    }
}
