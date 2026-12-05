package io.github.jordanwoodson.patches.kick.fold

import app.morphe.patcher.Fingerprint

// React Native and Expo keep their class and method names in Kick, so these match by name and full signature.
internal const val ORIENTATION = "Lexpo/modules/screenorientation/enums/Orientation;"
internal const val DEVICE_INFO = "Lcom/facebook/react/modules/deviceinfo/DeviceInfoModule;"
internal const val DISPLAY_METRICS = "Landroid/util/DisplayMetrics;"

/** Smali descriptor of the extension's tabletop class. */
internal const val KICK_FOLD = "Lio/github/jordanwoodson/extension/shared/kick/KickFold;"

/** expo-screen-orientation's answer to JavaScript's getOrientationAsync, from the display's rotation and size. */
internal object ScreenOrientationFingerprint : Fingerprint(
    definingClass = "Lexpo/modules/screenorientation/ScreenOrientationModule;", name = "getScreenOrientation",
    returnType = ORIENTATION, parameters = listOf("Landroid/app/Activity;"),
)

/** React Native's Dimensions, as the device info module builds them for JavaScript. */
internal object DisplayMetricsMapFingerprint : Fingerprint(
    definingClass = DEVICE_INFO, name = "getDisplayMetricsWritableMap\$ReactAndroid",
    returnType = "Lcom/facebook/react/bridge/WritableMap;", parameters = emptyList(),
)

/** expo-sensors' device motion event: acceleration, rotation and rotation rate, as a bundle for JavaScript. */
internal object DeviceMotionEventFingerprint : Fingerprint(
    definingClass = "Lexpo/modules/sensors/modules/DeviceMotionModule;", name = "eventsToMap",
    returnType = "Landroid/os/Bundle;", parameters = emptyList(),
)
