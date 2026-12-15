# Waze: how the patches work

Developer notes, back to [README](../README.md).

The extension uses obfuscated Waze names that were checked against the supported version only. Re-check them (see the "Obfuscated names" regions in the extension) before adding another Waze version.

**Favorites on map** adds three small hooks; all logic lives in `FavoritesOnMapPatch.java` in the extension. If the stars do not show, check `adb logcat -s WazeFavoritesOnMap`.

**Alerts bar in Android Auto**: Waze's map engine renders and swaps the car map natively, so the bar cannot be drawn into its frames. Instead the patch hooks Waze's Android Auto `SurfaceCallback` and hands Waze an intermediate surface; the extension copies each map frame onto the real car surface with the bar on top (one extra GPU copy per frame; touch input is unaffected). The bar is only shown while navigating, because without a route Waze puts extra buttons where the bar would go. Its size is in dp, and it follows the right edge of the visible area that Android Auto reports, so it stays in the button column in split screen too.

The reports come from `RtAlertsNativeManager.getRtAlertsOnRoute()`, polled every 2 seconds while the car map is visible; speed cameras (types 1000 and up) are included too. Code: `RouteAlertsBarPatch.java` (hooks, data and painting) and `BarGl.java` (compositor and layout).

The average speed pill (`AverageSpeedZone.java`) uses Waze's zone callbacks (`NavigationInfoNativeManagerBase.onAverageSpeedCamZone*JNI` and the segment insights) for the distance left. Waze does not report the average, so it is the distance driven since the zone started divided by the time. The speed limit comes from Waze's speedometer state. The compositor draws the pill too.

To simulate a zone: `adb shell setprop log.tag.DeWazeAlertsBar DEBUG`, restart Waze, then `adb shell am broadcast -a app.dewaze.ZONE_TEST -p com.waze --ei left 5000 --ei limit 100` (send a lower `left` a few seconds later; `--ez clear true` ends it). Test without a car with the Android Auto Desktop Head Unit (DHU) from the Android SDK. Logs: `adb logcat -s DeWazeAlertsBar`.

In Gearslip the bar is laid out apart (see the Gearslip constants in `BarGl.java`). Gearslip draws its buttons over the map, so nothing in Waze's frames can cover them; the bar keeps out of their way instead. In full screen the bar starts in the free right corner of the top button row, and the distance labels of reports up there move down below that row. With the music player docked on the right (split screen), the map keeps its full width under the player and Gearslip reports a smaller visible area; the bar then follows the button column, from the top corner down to the +/- button. The "Waze hide sound button" Gearslip patch moves the three-dots button (the top row folded) one place left to keep that corner free. Split screen is recognised by the visible area ending a player's width (one part in 3.6 of the width, 240 to 340 dp) plus the button column (12 + 54 dp) before the right edge.
