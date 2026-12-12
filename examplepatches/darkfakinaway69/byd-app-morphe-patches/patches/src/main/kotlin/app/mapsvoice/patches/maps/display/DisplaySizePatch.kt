package app.mapsvoice.patches.maps.display

import app.mapsvoice.patches.COMPATIBILITY_MAPS_AUTOMOTIVE
import app.mapsvoice.patches.settings.addToBydSettings
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import java.util.logging.Logger

// Display size (Maps). Based on fangkampanat's "UI density" (github.com/fangkampanat/google-maps-automotive-patches,
// GPL-3.0); thanks to him for it.
//
// Maps' own density (dpi), for Maps only, chosen in Morphe BYD Settings → Display size (DisplaySize in the extension).
// Maps' Application (the manifest's) and its launcher activity: walking up from each, the first class of Maps' code
// that has attachBaseContext(Context) passes its context through DisplaySize first (wrap / wrapActivity), so Maps'
// resources use the chosen density. For the activities that is AppCompatActivity, shared by Maps' activities.

private const val DISPLAY_SIZE = "Lapp/mapsvoice/extension/maps/display/DisplaySize;"
private val logger = Logger.getLogger("app.mapsvoice.patches.maps.display.DisplaySizePatch")

@Suppress("unused")
val displaySizePatch = patch(
    name = "Display size",
    description = "Lets you choose Maps' display density (dpi) for Maps only, in Settings → Morphe BYD Settings → " +
        "Display size: smaller text and buttons and more map, or the system's size. Based on fangkampanat's UI density.",
) {
    compatibleWith(COMPATIBILITY_MAPS_AUTOMOTIVE)
    extendWith("extensions/extension.mpe")

    execute {
        addToBydSettings(DISPLAY_SIZE)

        var application: String? = null
        var launcher: String? = null
        resourceXml("AndroidManifest.xml").use { manifest ->
            val app = manifest.elements("application").first()
            val pkg = manifest.root.attribute("package") ?: ""
            fun full(name: String?) = name?.let { if (it.startsWith(".")) pkg + it else it }
            application = full(app.attribute("android:name"))
            launcher = full(app.children("activity").firstOrNull { activity ->
                activity.children("intent-filter").any { filter ->
                    filter.children("action").any { it.attribute("android:name") == "android.intent.action.MAIN" } &&
                        filter.children("category").any { it.attribute("android:name") == "android.intent.category.LAUNCHER" }
                }
            }?.attribute("android:name"))
                ?: app.children("activity-alias").firstNotNullOfOrNull { it.attribute("android:targetActivity") }
                    .let(::full)
        }

        listOf(application to "wrap", launcher to "wrapActivity").forEach { (name, entry) ->
            name ?: throw PatchException("Display size: Maps' manifest has no ${if (entry == "wrap") "Application" else "launcher activity"}")
            var type: String? = "L" + name.replace('.', '/') + ";"
            while (type != null) {
                val def = classDefByOrNull(type) ?: break
                val method = def.methods.firstOrNull {
                    it.name == "attachBaseContext" && it.returnType == "V" && it.implementation != null &&
                        it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/content/Context;")
                }
                if (method != null) {
                    mutableClassDefBy(type).methods.single {
                        it.name == "attachBaseContext" && it.returnType == "V" &&
                            it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/content/Context;")
                    }
                        .addInstructions(
                            0,
                            """
                                invoke-static { p1 }, $DISPLAY_SIZE->$entry(Landroid/content/Context;)Landroid/content/Context;
                                move-result-object p1
                            """,
                        )
                    logger.info("Display size: $entry in $type->attachBaseContext (from $name)")
                    return@forEach
                }
                type = def.superclass
            }
            throw PatchException("Display size: no attachBaseContext in Maps' code above $name")
        }
    }
}
