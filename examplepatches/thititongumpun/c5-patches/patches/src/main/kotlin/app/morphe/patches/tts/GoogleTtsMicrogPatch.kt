package app.morphe.patches.tts

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patches.maps.uniqueMapsHook
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import org.w3c.dom.Element
import java.util.logging.Logger

// Derived from fangkampanat/google-tts-microg (GPL-3.0): PatchTts --tls-only + PatchLauncher, as Morphe patches.
private const val TTS_PACKAGE = "com.google.android.tts"
private const val MICROG_TLS = "Lapp/morphe/extension/tts/MicrogTls;"
private const val SSL_GUARD = "Blocked unpatched use of SSL stack."
private const val VOICE_ACTIVITY =
    "com.google.android.apps.speech.tts.googletts.local.voicepack.ui.VoiceDataInstallActivity"
/** MicrogTls.PACKAGES, in its order. */
private val MICROG_PACKAGES = listOf("app.morphe.android.gms", "app.revanced.android.gms")
private const val ANDROID_NS = "http://schemas.android.com/apk/res/android"
private val ttsLogger = Logger.getLogger("app.morphe.patches.tts.GoogleTtsMicrogPatch")

private val ttsCompatibility = Compatibility(
    name = "Google TTS",
    packageName = TTS_PACKAGE,
    apkFileType = ApkFileType.XAPK,
    appIconColor = 0x4285F4,
    signatures = setOf(
        "f0fd6c5b410f25cb25c3b53346c8972fae30f8ee7411df910480ad6b2d60db83",
        "7ce83c1b71f3d572fed04c8d40c5cb10ff75e6d87d9df6fbd53f0468c2905053",
    ),
    targets = listOf(AppTarget(version = null, isExperimental = false, minSdk = 28)),
)

private val launcherPatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { document ->
            val activities = document.getElementsByTagName("activity").let { list ->
                (0 until list.length).map { list.item(it) as Element }
                    .filter { it.getAttributeNS(ANDROID_NS, "name") == VOICE_ACTIVITY || it.getAttribute("android:name") == VOICE_ACTIVITY }
            }
            if (activities.size != 1) throw PatchException("Google TTS: ${activities.size} voice-download activities")
            val activity = activities[0]
            if (activity.getAttribute("android:exported") != "true") throw PatchException("Google TTS: voice activity not exported")
            val categories = activity.getElementsByTagName("category")
            if ((0 until categories.length).any { (categories.item(it) as Element).getAttribute("android:name") == "android.intent.category.LAUNCHER" }) {
                throw PatchException("Google TTS: input already has a launcher entry")
            }
            activity.setAttribute("android:label", "Google TTS")
            val filter = document.createElement("intent-filter")
            filter.appendChild(document.createElement("action").apply { setAttribute("android:name", "android.intent.action.MAIN") })
            filter.appendChild(document.createElement("category").apply { setAttribute("android:name", "android.intent.category.LAUNCHER") })
            activity.appendChild(filter)

            // The MicroG packages MicrogTls loads from, either one: visible on Android 11+, and read by C5 App and its store tool.
            val queries = document.createElement("queries")
            MICROG_PACKAGES.forEach { name ->
                queries.appendChild(document.createElement("package").apply { setAttribute("android:name", name) })
            }
            document.documentElement.insertBefore(queries, document.getElementsByTagName("application").item(0))
            document.getElementsByTagName("application").item(0).appendChild(document.createElement("meta-data").apply {
                setAttribute("android:name", "app.ojapp.NEEDS_ANY")
                setAttribute("android:value", MICROG_PACKAGES.joinToString(","))
            })
        }
    }
}

@Suppress("unused")
val googleTtsMicrogPatch = bytecodePatch(
    name = "Google TTS for MicroG-RE",
    description = "Voice downloads over the TLS provider of Morphe MicroG 8, or MicroG-RE 7 without it (signer-checked), and a Google TTS launcher icon.",
    default = true,
) {
    compatibleWith(ttsCompatibility)
    dependsOn(launcherPatch)
    extendWith("extensions/tts.mpe")

    execute {
        val method = uniqueMapsHook(Fingerprint(
            returnType = "V",
            strings = listOf(SSL_GUARD),
            custom = { m, _ -> !AccessFlags.STATIC.isSet(m.accessFlags) && m.parameterTypes.size == 1 },
        ), "Google TTS SSL provider install")!!
        val param = method.parameterTypes[0].toString()
        val fields = method.implementation!!.instructions.mapNotNull {
            (it as? ReferenceInstruction)?.reference as? FieldReference
        }.filter { it.definingClass == param && it.type == "Ljava/lang/Object;" }.distinctBy { it.toString() }
        if (fields.size != 1) throw PatchException("Google TTS: ${fields.size} context fields on $param")
        if (method.implementation!!.registerCount < 2) throw PatchException("Google TTS: no free register")
        method.addInstructions(0, """
            iget-object v0, p1, ${fields[0]}
            check-cast v0, Landroid/content/Context;
            invoke-static {v0}, $MICROG_TLS->install(Landroid/content/Context;)V
            return-void
        """.trimIndent())
        ttsLogger.info("Google TTS: SSL hook $method, context ${fields[0]}")
    }
}
