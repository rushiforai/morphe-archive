package app.polishapps.patches.blix.telemetry

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.polishapps.patches.blix.shared.calls
import app.polishapps.patches.inpost.shared.constructorStrings
import app.polishapps.patches.inpost.shared.findClasses
import app.polishapps.patches.inpost.shared.methodsOf
import app.polishapps.patches.inpost.shared.parameterTypeNames
import app.polishapps.patches.inpost.shared.singleClass
import app.polishapps.patches.inpost.shared.singleMethod
import app.polishapps.patches.inpost.shared.strings
import app.polishapps.patches.poczta.shared.methodIn
import app.polishapps.patches.shared.Constants.COMPATIBILITY_BLIX
import app.polishapps.patches.shared.prependReturn
import app.polishapps.patches.shared.privacyManifestPatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import org.w3c.dom.Element

private const val PROXI_CLOUD = "Lcloud/proxi/ProxiCloudSdk;"
private const val TIKTOK = "Lcom/tiktok/TikTokBusinessSdk;"
private const val KOCHAVA = "Lcom/kochava/measurement/base/Measurement;"
private const val FACEBOOK_EXCEPTION = "Lcom/facebook/FacebookException;"
private const val LIST = "Ljava/util/List;"

private val manifestPatch = privacyManifestPatch(
    COMPATIBILITY_BLIX,
    extraFlags = mapOf(
        "firebase_sessions_enabled" to "false",
        "com.facebook.sdk.AutoInitEnabled" to "false",
        "com.facebook.sdk.AutoLogAppEventsEnabled" to "false",
        "com.facebook.sdk.AdvertiserIDCollectionEnabled" to "false",
        "CLEVERTAP_USE_GOOGLE_AD_ID" to "0",
    ),
)

/** Removes the receivers and the job that wake proxi.cloud after a restart, an update or a place visit. */
private val proxiCloudManifestPatch = resourcePatch {
    compatibleWith(COMPATIBILITY_BLIX)

    execute {
        document("AndroidManifest.xml").use { manifest ->
            val components = listOf("receiver", "service").flatMap { tag ->
                manifest.getElementsByTagName(tag).let { nodes ->
                    (0 until nodes.length).map { nodes.item(it) as Element }
                }
            }.filter { it.getAttribute("android:name").startsWith("cloud.proxi.") }
            if (components.isEmpty()) throw PatchException("No proxi.cloud components found in AndroidManifest.xml")
            components.forEach { it.parentNode.removeChild(it) }
        }
    }
}

@Suppress("unused")
val blockTelemetryPatch = bytecodePatch(
    name = "Block telemetry",
    description = "Blocks proxi.cloud location tracking, Kochava, CleverTap, TikTok, Facebook, Firebase Analytics, " +
        "Crashlytics, Performance and Sessions, the tracking pixels in leaflets and the ad blocker check, and removes " +
        "the advertising ID permissions. Marketing messages sent through CleverTap stop as well.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_BLIX)

    dependsOn(manifestPatch, proxiCloudManifestPatch)

    execute {
        // The app hands every event to a list of trackers (Firebase, Facebook, TikTok, proxi.cloud, Kochava and
        // CleverTap) that share one interface. The class that forwards to TikTok leads to it.
        val tikTokTracker = singleClass("TikTok tracker") { classDef ->
            !classDef.type.startsWith("Lcom/tiktok/") && classDef.methods.any { method ->
                method.calls { it.definingClass == TIKTOK && it.name == "trackTTEvent" }
            }
        }
        val tracker = tikTokTracker.interfaces.singleOrNull()
            ?: throw PatchException("${tikTokTracker.type}: tracker interface not found")
        val track = classDefByOrNull(tracker)?.methods?.singleOrNull()
            ?: throw PatchException("$tracker: track method not found")
        findClasses { tracker in it.interfaces }.forEach { classDef ->
            methodsOf(classDef) { method ->
                method.name == track.name && method.parameterTypeNames() == track.parameterTypeNames() ||
                    // Kochava events are also sent past the interface.
                    method.returnType == "V" && method.calls { it.definingClass == KOCHAVA }
            }.forEach { it.prependReturn("return-void") }
        }

        methodIn(TIKTOK, "start") { method ->
            method.name == "initializeSdk" && method.parameterTypes.size == 2
        }.prependReturn("return-void")

        methodIn(KOCHAVA, "start") { method ->
            method.returnType == "V" &&
                method.parameterTypeNames() == listOf("Landroid/content/Context;", "Ljava/lang/String;")
        }.prependReturn("return-void")

        // proxi.cloud has an implementation that does nothing, meant for the app's secondary processes.
        methodIn(PROXI_CLOUD, "factory") { it.name == "create" }.apply {
            val code = instructions.toList()
            val check = code.indexOfFirst { instruction ->
                instruction.opcode == Opcode.INVOKE_STATIC &&
                    ((instruction as ReferenceInstruction).reference as MethodReference).returnType == "Z"
            }
            val result = code.getOrNull(check + 1)
            if (check < 0 || result?.opcode != Opcode.MOVE_RESULT) throw PatchException("$PROXI_CLOUD: process check not found")
            replaceInstruction(check + 1, "const/4 v${(result as OneRegisterInstruction).registerA}, 0x0")
        }

        // What CleverTap returns when the manifest holds no account. The app checks for it before every use.
        singleMethod("CleverTap default instance") { classDef, method ->
            method.returnType == classDef.type && method.parameterTypeNames() == listOf("Landroid/content/Context;") &&
                method.strings().any { it.startsWith("Account ID or Account token is missing from AndroidManifest.xml") }
        }.prependReturn(
            """
                const/4 v0, 0x0
                return-object v0
            """,
        )

        // Facebook is used only for its statistics. Its SDK downloads settings on every start, whatever the
        // manifest says, and treats this exception like a lost connection.
        singleMethod("Facebook connection") { _, method ->
            method.returnType == "Ljava/net/HttpURLConnection;" &&
                "could not construct request body" in method.strings()
        }.prependReturn(
            """
                new-instance v0, $FACEBOOK_EXCEPTION
                const-string v1, "Blocked"
                invoke-direct { v0, v1 }, $FACEBOOK_EXCEPTION-><init>(Ljava/lang/String;)V
                throw v0
            """,
        )

        // On Android 16 the app switches Crashlytics on at startup, which overrides the manifest flag. Every
        // upload asks this method first.
        val crashlytics = singleClass("Crashlytics data collection arbiter") { classDef ->
            "firebase_crashlytics_collection_enabled" in classDef.constructorStrings()
        }
        methodIn(crashlytics.type, "data collection check") { method ->
            method.returnType == "Z" && method.parameterTypes.isEmpty() && "FirebaseCrashlytics" in method.strings()
        }.prependReturn(
            """
                const/4 v0, 0x0
                return v0
            """,
        )

        // Fires the tracking addresses that come with leaflets and ads. The ad server client creates it.
        val client = singleMethod("ad server client") { _, method ->
            method.name == "<init>" && "https://api.adsrvr.io/1.1/" in method.strings()
        }
        val created = client.instructions.filter { it.opcode == Opcode.NEW_INSTANCE }
            .map { ((it as ReferenceInstruction).reference as TypeReference).type }.toSet()
        val pixels = singleClass("tracking pixel sender") { classDef ->
            classDef.type in created && classDef.methods.count { it.name != "<init>" } == 1 &&
                classDef.methods.any { it.returnType == "V" && it.parameterTypeNames() == listOf(LIST) }
        }
        methodIn(pixels.type, "send") { it.parameterTypeNames() == listOf(LIST) }.prependReturn("return-void")

        // Tries to reach the ad and tracking servers and reports to Blix which of them are blocked. End it the way
        // it ends when the report was already sent: by returning Unit, the last constant the method reads.
        singleMethod("ad blocker check") { _, method ->
            method.returnType == "Ljava/lang/Object;" && method.parameterTypes.size == 1 &&
                "adblockDetected" in method.strings() &&
                // It goes through the servers one by one, unlike the code that later sends the stored answer.
                method.calls { it.definingClass == "Ljava/util/Iterator;" && it.name == "hasNext" }
        }.apply {
            val unit = instructions.last { it.opcode == Opcode.SGET_OBJECT }
                .let { (it as ReferenceInstruction).reference as FieldReference }
            if (unit.type != unit.definingClass) throw PatchException("$definingClass->$name: Unit not found")
            prependReturn(
                """
                    sget-object v0, ${unit.definingClass}->${unit.name}:${unit.type}
                    return-object v0
                """,
            )
        }
    }
}
