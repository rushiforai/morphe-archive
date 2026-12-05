package org.ungoogled.patches.vietmap

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.w3c.dom.Element

private val telemetryManifestPatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { manifest ->
            val application = manifest.getElementsByTagName("application").item(0) as Element
            val metadata = application.childNodes.let { nodes ->
                (0 until nodes.length).mapNotNull { nodes.item(it) as? Element }.filter { it.tagName == "meta-data" }
            }
            val settings = mapOf(
                "firebase_analytics_collection_deactivated" to "true",
                "firebase_crashlytics_collection_enabled" to "false",
                "com.facebook.sdk.AutoLogAppEventsEnabled" to "false",
                "com.facebook.sdk.AdvertiserIDCollectionEnabled" to "false",
            )
            for ((name, value) in settings) {
                val element = metadata.firstOrNull { it.getAttribute("android:name") == name }
                    ?: manifest.createElement("meta-data").apply {
                        setAttribute("android:name", name)
                        application.appendChild(this)
                    }
                element.removeAttribute("android:resource")
                element.setAttribute("android:value", value)
            }

            val advertisingIds = setOf(
                "com.google.android.gms.permission.AD_ID",
                "android.permission.ACCESS_ADSERVICES_AD_ID",
            )
            val root = manifest.documentElement
            for (i in root.childNodes.length - 1 downTo 0) {
                val permission = root.childNodes.item(i) as? Element ?: continue
                if ((permission.tagName == "uses-permission" || permission.tagName == "uses-permission-sdk-23") &&
                    permission.getAttribute("android:name") in advertisingIds
                ) root.removeChild(permission)
            }
        }
    }
}

@Suppress("unused")
val vietmapReduceTelemetryPatch = bytecodePatch(
    name = "VIETMAP LIVE Reduce Telemetry",
    description = "Deactivates Firebase Analytics, turns off automatic Crashlytics reports and Meta App Events by default, " +
        "removes advertising ID permissions, and drops AppsFlyer in-app event logging. " +
        "Vietmap Live Pro or Plus account required.",
    default = false,
) {
    compatibleWith(vietmapCompatibility)
    dependsOn(telemetryManifestPatch)

    execute {
        val plugin = mutableClassDefBy("Lcom/appsflyer/appsflyersdk/AppsflyerSdkPlugin;")
        val flutterCall = listOf("Lio/flutter/plugin/common/i;", "Lio/flutter/plugin/common/j\$d;")
        val handler = plugin.methods.singleOrNull { it.name == "logEvent" && it.returnType == "V" &&
            it.parameterTypes.map(CharSequence::toString) == flutterCall
        } ?: throw PatchException("AppsFlyer Flutter logEvent handler not found")
        val instructions = handler.implementation?.instructions
            ?: throw PatchException("AppsFlyer Flutter logEvent has no implementation")
        val index = instructions.indices.singleOrNull { i ->
            val instruction = instructions[i]
            val target = (instruction as? ReferenceInstruction)?.reference as? MethodReference
            instruction.opcode == Opcode.INVOKE_VIRTUAL && target?.definingClass == "Lcom/appsflyer/AppsFlyerLib;" &&
                target.name == "logEvent" && target.returnType == "V" &&
                target.parameterTypes.map(CharSequence::toString) ==
                listOf("Landroid/content/Context;", "Ljava/lang/String;", "Ljava/util/Map;")
        } ?: throw PatchException("Unexpected AppsFlyer Flutter event sender")
        // Preserve the existing Flutter reply and AppsFlyer's separate deep-link handling.
        handler.replaceInstruction(index, "nop")
    }
}
