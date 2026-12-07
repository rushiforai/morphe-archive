package app.zaxor.patches.maps.navigation

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.string
import app.zaxor.patches.maps.shared.Constants.COMPATIBILITY_MAPS
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import org.w3c.dom.Element

private const val ANDROID_NS = "http://schemas.android.com/apk/res/android"

private object NavigationMediaProvidersFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    filters = listOf(
        string("com.google.android.apps.youtube.music"),
        string("android.media.browse.MediaBrowserService"),
    ),
)

/**
 * Enables modded YouTube Music (Morphe / ReVanced / RVX / custom package) as a first-class
 * navigation media mini-player without requiring QUERY_ALL_PACKAGES.
 * Based on bartlomiejfornalczyk/morphe-patches (GPL-3.0).
 */
@Suppress("unused")
val allowMorpheYouTubeMusicPatch = bytecodePatch(
    name = "Allow Morphe YouTube Music mini player",
    description = "Redirects Maps' built-in YouTube Music navigation mini-player to your modded YouTube Music " +
        "package (Morphe / ReVanced / RVX) with clean scoped <queries> package visibility.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)

    val targetPackage by stringOption(
        key = "targetPackage",
        default = "app.morphe.android.apps.youtube.music",
        title = "YouTube Music package name",
        description = "Package name of your modded YouTube Music app.",
        required = true,
    ) { it != null && it.matches(Regex("^[a-zA-Z][a-zA-Z0-9_]*(\\.[a-zA-Z][a-zA-Z0-9_]*)+$")) }

    dependsOn(
        resourcePatch(
            description = "Adds targeted <queries> visibility for modded YouTube Music (including custom package option) and MediaBrowserService apps.",
        ) {
            execute {
                document("AndroidManifest.xml").use { doc ->
                    val manifest = doc.documentElement
                    val queriesNodes = doc.getElementsByTagName("queries")
                    val queries = if (queriesNodes.length > 0) {
                        queriesNodes.item(0) as Element
                    } else {
                        doc.createElement("queries").also { manifest.appendChild(it) }
                    }

                    val existingPackages = (0 until queries.getElementsByTagName("package").length)
                        .map {
                            val el = queries.getElementsByTagName("package").item(it) as Element
                            el.getAttributeNS(ANDROID_NS, "name").ifEmpty { el.getAttribute("android:name") }
                        }
                        .toMutableSet()

                    val packagesToAdd = linkedSetOf(
                        targetPackage!!,
                        "app.morphe.android.apps.youtube.music",
                        "app.revanced.android.apps.youtube.music",
                        "app.rvx.android.apps.youtube.music",
                        "app.zaxor.android.apps.youtube.music",
                        "com.google.android.apps.youtube.music",
                        "com.spotify.music",
                    )
                    for (pkg in packagesToAdd) {
                        if (existingPackages.add(pkg)) {
                            queries.appendChild(doc.createElement("package").apply {
                                setAttributeNS(ANDROID_NS, "android:name", pkg)
                            })
                        }
                    }

                    val hasMediaBrowserIntent = (0 until queries.getElementsByTagName("action").length).any { i ->
                        val el = queries.getElementsByTagName("action").item(i) as Element
                        el.getAttributeNS(ANDROID_NS, "name") == "android.media.browse.MediaBrowserService" ||
                            el.getAttribute("android:name") == "android.media.browse.MediaBrowserService"
                    }
                    if (!hasMediaBrowserIntent) {
                        val intentElem = doc.createElement("intent")
                        intentElem.appendChild(doc.createElement("action").apply {
                            setAttributeNS(ANDROID_NS, "android:name", "android.media.browse.MediaBrowserService")
                        })
                        queries.appendChild(intentElem)
                    }
                }
            }
        },
    )

    execute {
        val match = NavigationMediaProvidersFingerprint.instructionMatches.first()
        val reg = match.getInstruction<OneRegisterInstruction>().registerA
        NavigationMediaProvidersFingerprint.method.replaceInstruction(
            match.index,
            "const-string v$reg, \"${targetPackage!!}\"",
        )
    }
}
