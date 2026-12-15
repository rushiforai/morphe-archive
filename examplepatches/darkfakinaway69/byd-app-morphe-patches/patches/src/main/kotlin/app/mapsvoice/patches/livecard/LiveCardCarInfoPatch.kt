package app.mapsvoice.patches.livecard

import app.mapsvoice.patches.COMPATIBILITY_MAPS_AUTOMOTIVE
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.patch.resourceXml

// "Live card: Car info" (Google Maps Automotive) adds a page with the car's battery, fuel, fuel use, distance, doors,
// windows and tyres to the Live card, after the music apps' pages. The card itself is Now playing's, so that patch is
// applied too.
// - The data: the BYD Destroyer Services app's content provider (get_car_info, read only). The user allows Maps there
//   once. Android 11+ hides apps Maps doesn't declare: the manifest gets it under <queries>.
// - The page is drawn with Jetpack Compose (Material 3 1.5.0), which can't be merged into Maps like an extension:
//   prebuilt/livecards is a small package of its own, put in Maps' assets and loaded apart (the extension's
//   CardModule).

private const val CAR_INFO_CLASS = "Lapp/mapsvoice/extension/livecard/carinfo/CarInfo;"
private const val SERVICES_PACKAGE = "com.overlay.byd.destroyer.services"
private const val MODULE = "/livecards/livecards.bin"
private const val MODULE_ASSET = "assets/mapsvoice/livecards.bin"

@Suppress("unused")
val liveCardCarInfoPatch = patch(
    name = "Live card: Car info",
    description = "Adds the car's battery, fuel, fuel use, distance and more to the Live card on the map. " +
        "Needs the BYD Destroyer Services app. Turn it on in Morphe BYD Settings, Live cards.",
) {
    compatibleWith(COMPATIBILITY_MAPS_AUTOMOTIVE)
    dependsOn(liveCardNowPlayingPatch)
    extendWith("extensions/extension.mpe")

    execute {
        val module = object {}.javaClass.getResourceAsStream(MODULE)?.use { it.readBytes() }
            ?: throw PatchException("Live card: Car info: $MODULE is not in the patches file")
        resourceFile(MODULE_ASSET, copy = false).apply { parentFile?.mkdirs() }.writeBytes(module)

        resourceXml("AndroidManifest.xml").use { manifest ->
            val queries = manifest.elements("queries").firstOrNull() ?: manifest.root.appendChild("queries")
            if (queries.elements("package").none { it.attribute("android:name") == SERVICES_PACKAGE }) {
                queries.appendChild("package") { setAttribute("android:name", SERVICES_PACKAGE) }
            }
        }

        mutableClassDefBy(CAR_INFO_CLASS).methods.single { it.name == "patched" }
            .addInstructions(0, "const/4 v0, 0x1\nreturn v0")
    }
}
