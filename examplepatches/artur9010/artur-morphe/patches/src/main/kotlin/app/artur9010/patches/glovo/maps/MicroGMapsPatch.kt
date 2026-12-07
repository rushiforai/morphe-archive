package app.artur9010.patches.glovo.maps

import app.artur9010.patches.shared.Constants.COMPATIBILITY_GLOVO
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import org.w3c.dom.Element
import org.w3c.dom.Node

/** MicroG-RE's application id. Its Java namespace stays `com.google.android.gms`. */
private const val MICROG_PACKAGE = "app.revanced.android.gms"

private const val EXTENSION_CLASS = "Lapp/artur9010/extension/glovo/MicroGMaps;"
private const val CONTEXT_TYPE = "Landroid/content/Context;"

/**
 * Glovo's Maps SDK module loader. It tries the Maps Dynamite modules in turn, falls back to Play
 * Services' own context and caches the result. Every map surface goes through it.
 */
private const val MAPS_LOADER_CLASS = "Lms30;"
private const val MAPS_LOADER_METHOD = "b"

private const val MAPS_DYNAMITE = "com.google.android.gms.maps_dynamite"
private const val MAPS_CORE_DYNAMITE = "com.google.android.gms.maps_core_dynamite"

/**
 * Glovo's GoogleMap wrapper. Its `j(MapStyleOptions)` is `setMapStyle`, which crashes MicroG-RE's
 * Mapbox renderer when annotations already exist. Skipping the custom style lets Mapbox use its
 * default OpenFreeMap style instead.
 */
private const val MAP_WRAPPER_CLASS = "Lrrc;"
private const val MAP_STYLE_METHOD = "j"
private const val MAP_STYLE_OPTIONS = "Lhlh;"

/**
 * Glovo's map-options callback. Its `setMapType` branch calls the delegate directly, so it is not
 * covered by the wrapper above and needs its own guard.
 */
private const val MAP_OPTIONS_CALLBACK = "Lfmh;"
private const val MAP_TYPE_ARGUMENT = "Lrlh;"

/**
 * Lets the app see MicroG-RE. Apps targeting SDK 30+ get "package not found" for packages that are
 * not declared in `<queries>`, so without this the extension cannot even create MicroG-RE's context.
 *
 * Nameless, so it stays an internal dependency and not an entry of its own in the patch list.
 */
private val microGPackageVisibilityPatch = patch {
    execute {
        document("AndroidManifest.xml").use { document ->
            val manifest = document.getElementsByTagName("manifest").item(0) as Element

            fun Node.hasPackage(name: String) =
                (0 until childNodes.length)
                    .map { childNodes.item(it) }
                    .any { it is Element && it.tagName == "package" && it.getAttribute("android:name") == name }

            val queries = (0 until manifest.childNodes.length)
                .map { manifest.childNodes.item(it) }
                .firstOrNull { it is Element && it.tagName == "queries" }
                ?: manifest.appendChild(document.createElement("queries"))

            // Other patches may add the same entry, so check before appending.
            if (!queries.hasPackage(MICROG_PACKAGE)) {
                queries.appendChild(
                    document.createElement("package").apply {
                        setAttribute("android:name", MICROG_PACKAGE)
                    },
                )
            }
        }
    }
}

/**
 * Draws Google Maps with MicroG-RE's Mapbox renderer instead of the Google one, which needs no API
 * key and does not check the app's signing certificate. Fixes the black map in a re-signed app.
 *
 * MicroG-RE must be installed. If it is missing or too old, the extension lets the original loader
 * run, so the app falls back to Play Services and the map stays black rather than crashing.
 *
 * Glovo's custom map style crashes MicroG-RE's Mapbox renderer (`reorderTileOverlays` dereferences
 * an annotation layer that was never created), so the client's `setMapStyle` call is left out.
 */
@Suppress("unused")
val microGMapsPatch = patch(
    name = "MicroG-RE maps support",
    description = "Draws Google Maps with MicroG-RE's Mapbox renderer, which needs no API key and " +
        "does not check the app's signing certificate. Fixes the black map in a re-signed app. " +
        "Needs MicroG-RE 7.0.0 or later installed. Without it the app keeps using Google Play Services.",
) {
    compatibleWith(COMPATIBILITY_GLOVO)

    dependsOn(microGPackageVisibilityPatch)

    extendWith("extensions/extension.mpe")

    execute {
        val loader = mutableClassDefBy(MAPS_LOADER_CLASS).methods.singleOrNull { method ->
            method.name == MAPS_LOADER_METHOD &&
                method.returnType == CONTEXT_TYPE &&
                method.parameterTypes.map { it.toString() } == listOf(CONTEXT_TYPE, "Laoh;")
        } ?: throw PatchException(
            "Could not find the Maps module loader $MAPS_LOADER_CLASS->$MAPS_LOADER_METHOD($CONTEXT_TYPE, Laoh;)$CONTEXT_TYPE. " +
                "The app version is probably not supported.",
        )

        if (!loader.containsString(MAPS_DYNAMITE) && !loader.containsString(MAPS_CORE_DYNAMITE)) {
            throw PatchException(
                "The Maps module loader $MAPS_LOADER_CLASS->$MAPS_LOADER_METHOD does not reference the Maps " +
                    "Dynamite modules. The app version is probably not supported.",
            )
        }

        // p0 is the Context parameter and v0 is free: the original body assigns it before reading it.
        loader.addInstructionsWithLabels(
            0,
            """
                invoke-static { p0 }, $EXTENSION_CLASS->getMapsContext($CONTEXT_TYPE)$CONTEXT_TYPE
                move-result-object v0
                if-eqz v0, :original
                return-object v0
            """.trimIndent(),
            ExternalLabel("original", loader.getInstruction(0)),
        )

        // Glovo applies a custom map style; MicroG-RE's Mapbox renderer crashes in that path when
        // markers or other annotations already exist. Leaving it out makes Mapbox use its default.
        val setMapStyle = mutableClassDefBy(MAP_WRAPPER_CLASS).methods.singleOrNull { method ->
            method.name == MAP_STYLE_METHOD &&
                method.returnType == "V" &&
                method.parameterTypes.map { it.toString() } == listOf(MAP_STYLE_OPTIONS)
        } ?: throw PatchException(
            "Could not find $MAP_WRAPPER_CLASS->$MAP_STYLE_METHOD($MAP_STYLE_OPTIONS)V. " +
                "The app version is probably not supported.",
        )
        setMapStyle.addInstructions(0, "    return-void")

        // setMapType also calls applyMapStyle and hits the same Mapbox crash. The callback writes
        // the int and sends the transaction directly; return the callback's sentinel before it does.
        val mapOptions = mutableClassDefBy(MAP_OPTIONS_CALLBACK).methods.singleOrNull { method ->
            method.name == "invoke" &&
                method.parameterTypes.map { it.toString() } == listOf("Ljava/lang/Object;", "Ljava/lang/Object;")
        } ?: throw PatchException(
            "Could not find $MAP_OPTIONS_CALLBACK->invoke(Object, Object)Object. " +
                "The app version is probably not supported.",
        )
        val mapTypeIndex = mapOptions.implementation!!.instructions.indexOfFirst { instruction ->
            instruction.opcode == Opcode.CHECK_CAST &&
                ((instruction as? ReferenceInstruction)?.reference as? TypeReference)?.type == MAP_TYPE_ARGUMENT
        }
        if (mapTypeIndex < 0) {
            throw PatchException(
                "Could not find the setMapType branch in $MAP_OPTIONS_CALLBACK->invoke. " +
                    "The app version is probably not supported.",
            )
        }
        mapOptions.addInstructions(mapTypeIndex, "    return-object v4")
    }
}

private fun MutableMethod.containsString(value: String) =
    implementation?.instructions?.any { instruction ->
        (instruction as? ReferenceInstruction)?.reference.let { reference ->
            reference is StringReference && reference.string == value
        }
    } == true
