package app.morphe.patches.mapsautomotive

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Element

// Location in the background: while no Maps activity is started (Maps in a launcher frame or on the
// cluster, another app full screen), a foreground service of type location keeps Android 10 delivering
// Maps' GPS fixes and sensor events. See LocationKeeper.
// - declares the service (foregroundServiceType="location"; FOREGROUND_SERVICE is already requested by Maps);
// - starts LocationKeeper from Maps' Application.onCreate;
// - adds the Settings row "Location in the background" (on by default).

private const val LOCATION_KEEPER = "Lapp/morphe/extension/mapsautomotive/patches/LocationKeeper;"
private const val LOCATION_KEEPER_SERVICE = "app.morphe.extension.mapsautomotive.patches.LocationKeeper\$Service"

internal val locationKeeperManifestPatch = resourcePatch {
    dependsOn(manifestPatch)
    execute {
        document("AndroidManifest.xml").use { document ->
            val application = document.getElementsByTagName("application").item(0) as Element
            val services = document.getElementsByTagName("service")
            for (i in 0 until services.length) {
                if ((services.item(i) as Element).getAttribute("android:name") == LOCATION_KEEPER_SERVICE) return@use
            }
            application.appendChild(
                document.createElement("service").apply {
                    setAttribute("android:name", LOCATION_KEEPER_SERVICE)
                    setAttribute("android:exported", "false")
                    setAttribute("android:foregroundServiceType", "location")
                },
            )
        }
    }
}

@Suppress("unused")
val locationKeeperPatch = bytecodePatch(
    name = "Location in the background",
    description = "On Android 10, keeps Maps' GPS working while another app covers Maps during guidance or with Maps " +
        "in a launcher's frame, with a notification. A switch in the Position and arrow row in Settings.",
    default = true,
) {
    compatibleWith(compatibility)
    dependsOn(automotiveMicroGPatch, locationKeeperManifestPatch)

    execute {
        requireExtensionMethod(LOCATION_KEEPER, "onApplicationCreate", listOf("Landroid/app/Application;"), "V")
        findHierarchyHook(APPLICATION_CLASS, "Maps application onCreate") {
            it.name == "onCreate" && it.returnType == "V" && it.parameterTypes.isEmpty()
        }.addInstruction(0, "invoke-static/range { p0 .. p0 }, $LOCATION_KEEPER->onApplicationCreate(Landroid/app/Application;)V")
        IncludedFeatures.features += "location_keeper"
        addPositionArrowRow()
    }
}
