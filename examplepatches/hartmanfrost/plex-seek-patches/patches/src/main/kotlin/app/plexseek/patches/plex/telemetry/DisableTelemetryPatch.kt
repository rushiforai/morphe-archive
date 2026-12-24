package app.plexseek.patches.plex.telemetry

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.matchAllMethodIndicesForEach
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.returnEarly
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patcher.string
import app.plexseek.patches.shared.Constants.COMPATIBILITY_PLEX
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.w3c.dom.Element

private const val EXTENSION_CLASS = "Lapp/plexseek/extension/TelemetryBlocker;"

private const val URL_CLASS = "Ljava/net/URL;"
private const val INET_ADDRESS_CLASS = "Ljava/net/InetAddress;"
private const val URL_CONNECTION = "Ljava/net/URLConnection;"

// Class and method names kept by R8: React Native and Nitro call them by name.
private const val RN_NETWORKING_MODULE = "Lcom/facebook/react/modules/network/NetworkingModule;"
private const val NITRO_REQUEST = "Lcom/margelo/nitro/nitrofetch/NitroRequest;"
private const val NITRO_CRONET = "Lcom/margelo/nitro/nitrofetch/HybridNitroCronet;"

private const val AD_ID_PERMISSION = "com.google.android.gms.permission.AD_ID"

// The error Firebase Messaging reports when Google Play services cannot take a registration.
private const val MISSING_SERVICE_ERROR = "MISSING_INSTANCEID_SERVICE"

/**
 * `GmsRpc.startRpc(String, Bundle, boolean)` of Firebase Messaging: sends a token registration
 * to Google Play services and returns its task. The method takes the sender id and the request
 * extras and needs a local register for the hook.
 */
private object PushRegistrationRpcFingerprint : Fingerprint(
    parameters = listOf("Ljava/lang/String;", "Landroid/os/Bundle;", "Z"),
    filters = listOf(string(MISSING_SERVICE_ERROR)),
    custom = { method, _ -> (method.implementation?.registerCount ?: 0) > 4 },
)

@Suppress("unused")
val disableTelemetryPatch = patch(
    name = "Disable telemetry",
    description = "Keeps analytics, crash reports and attribution from leaving the device. " +
        "Each channel can be turned back on in the patch options.",
    default = true
) {
    compatibleWith(COMPATIBILITY_PLEX)

    extendWith("extensions/plexseek.mpe")

    val blockPlexAnalytics by booleanOption(
        key = "blockPlexAnalytics",
        default = true,
        title = "Block Plex analytics",
        description = "Usage events and impressions sent to analytics.plex.tv: app start and stop, screens " +
            "viewed, clicks, sign-in, playback start and end, with device and account identifiers."
    )

    val blockSentry by booleanOption(
        key = "blockSentry",
        default = true,
        title = "Block Sentry",
        description = "Crash reports, performance traces and session replays sent to sentry.io."
    )

    val blockStatsigEvents by booleanOption(
        key = "blockStatsigEvents",
        default = true,
        title = "Block Statsig event logging",
        description = "Reports of which feature variants you were shown, and the lookup of fallback hosts " +
            "the Statsig client would retry them on. Feature flags keep working."
    )

    val blockStatsigConfig by booleanOption(
        key = "blockStatsigConfig",
        default = true,
        title = "Block Statsig feature flags",
        description = "Stops the app from asking Statsig for its feature flags. That request carries " +
            "your Plex account id, a device id, subscription and server ownership facts and device details. " +
            "Without it every server controlled feature stays at its built-in default, so the new player " +
            "has to be chosen with the Next Player setting."
    )

    val blockKochava by booleanOption(
        key = "blockKochava",
        default = true,
        title = "Block Kochava",
        description = "Install attribution: install, sessions, identity link and push token."
    )

    val blockVizbee by booleanOption(
        key = "blockVizbee",
        default = true,
        title = "Block Vizbee and Mixpanel analytics",
        description = "Analytics of the cast SDK. Casting itself keeps working."
    )

    val blockGiphy by booleanOption(
        key = "blockGiphy",
        default = true,
        title = "Block Giphy analytics",
        description = "Reports of which GIFs were shown. GIF search keeps working."
    )

    val blockAdMeasurement by booleanOption(
        key = "blockAdMeasurement",
        default = true,
        title = "Block ad measurement",
        description = "Click and campaign tracking at adsmeasurement.com."
    )

    val blockAds by booleanOption(
        key = "blockAds",
        default = true,
        title = "Block ad delivery",
        description = "Blocks the Google ad servers. Ad supported films and live channels may stop playing; " +
            "turn this off if they do."
    )

    val blockFirebase by booleanOption(
        key = "blockFirebase",
        default = true,
        title = "Block Firebase",
        description = "Firebase registers the app with Google using the package name and the fingerprint of " +
            "the certificate the APK is signed with, which shows that it was re-signed. Push notifications " +
            "stop working; with a re-signed APK Google most likely rejects them anyway."
    )

    val removeAdvertisingId by booleanOption(
        key = "removeAdvertisingId",
        default = true,
        title = "Remove advertising ID access",
        description = "Removes the permission to read the device advertising ID, so every SDK gets zeros."
    )

    execute {
        fun setExtensionOption(name: String, value: Boolean) = Fingerprint(
            definingClass = EXTENSION_CLASS,
            name = name,
            returnType = "Z",
        ).method.returnEarly(value)

        setExtensionOption("optBlockPlexAnalytics", blockPlexAnalytics!!)
        setExtensionOption("optBlockSentry", blockSentry!!)
        setExtensionOption("optBlockStatsigEvents", blockStatsigEvents!!)
        setExtensionOption("optBlockStatsigConfig", blockStatsigConfig!!)
        setExtensionOption("optBlockKochava", blockKochava!!)
        setExtensionOption("optBlockVizbee", blockVizbee!!)
        setExtensionOption("optBlockGiphy", blockGiphy!!)
        setExtensionOption("optBlockAdMeasurement", blockAdMeasurement!!)
        setExtensionOption("optBlockAds", blockAds!!)
        setExtensionOption("optBlockFirebase", blockFirebase!!)

        // 1. JavaScript requests through React Native's networking module (OkHttp).
        //    sendRequest(method, url, requestId, headers, data, responseType, ...)
        mutableClassDefBy(RN_NETWORKING_MODULE).methods.filter {
            it.name == "sendRequest" && it.parameterTypes.size >= 2 &&
                it.parameterTypes[1].toString() == "Ljava/lang/String;"
        }.ifEmpty {
            throw PatchException("NetworkingModule.sendRequest not found")
        }.forEach { method ->
            method.addInstructions(
                0,
                """
                    invoke-static { p2 }, $EXTENSION_CLASS->filterUrl(Ljava/lang/String;)Ljava/lang/String;
                    move-result-object p2
                """
            )
        }

        // 2. JavaScript requests through nitrofetch (Cronet, which resolves hosts in native code).
        //    Requests carry their URL in NitroRequest; filter it where the constructor stores it.
        val nitroRequest = mutableClassDefBy(NITRO_REQUEST)
        var nitroStores = 0
        nitroRequest.methods.filter { it.name == "<init>" }.forEach { constructor ->
            val instructions = constructor.implementation?.instructions ?: return@forEach
            instructions.indices.reversed().forEach { index ->
                val instruction = instructions[index]
                if (instruction.opcode != Opcode.IPUT_OBJECT) return@forEach
                val field = (instruction as ReferenceInstruction).reference as FieldReference
                if (field.name != "url" || field.type != "Ljava/lang/String;") return@forEach

                val register = (instruction as TwoRegisterInstruction).registerA
                constructor.addInstructions(
                    index,
                    """
                        invoke-static/range { v$register .. v$register }, $EXTENSION_CLASS->filterUrl(Ljava/lang/String;)Ljava/lang/String;
                        move-result-object v$register
                    """
                )
                nitroStores++
            }
        }
        if (nitroStores == 0) throw PatchException("NitroRequest url field store not found")

        //    The streaming API takes the URL directly.
        mutableClassDefBy(NITRO_CRONET).methods.single {
            it.name == "newUrlRequestBuilder" && it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;")
        }.addInstructions(
            0,
            """
                invoke-static { p1 }, $EXTENSION_CLASS->filterUrl(Ljava/lang/String;)Ljava/lang/String;
                move-result-object p1
            """
        )

        // 3. Every URL.openConnection() in the app: the Java SDKs that use HttpURLConnection.
        fun redirectCalls(
            definingClass: String,
            name: String,
            parameters: List<String>,
            returnType: String,
            static: Boolean,
        ) {
            // The replacement is static, so an instance call passes its receiver as the first argument.
            val replacementParameters = (if (static) emptyList() else listOf(definingClass)) + parameters
            val replacement = "$EXTENSION_CLASS->$name(${replacementParameters.joinToString("")})$returnType"

            methodCall(
                definingClass = definingClass,
                name = name,
                parameters = parameters,
                returnType = returnType,
            ).matchAllMethodIndicesForEach { index ->
                // The extension makes the real calls itself.
                if (this.definingClass == EXTENSION_CLASS) return@matchAllMethodIndicesForEach
                replaceCall(index, replacement)
            }
        }

        redirectCalls(URL_CLASS, "openConnection", emptyList(), URL_CONNECTION, static = false)
        redirectCalls(URL_CLASS, "openConnection", listOf("Ljava/net/Proxy;"), URL_CONNECTION, static = false)

        // 4. Every InetAddress lookup in the app: this is how OkHttp resolves hosts, which covers
        //    the SDKs that bring their own OkHttp client.
        redirectCalls(INET_ADDRESS_CLASS, "getAllByName", listOf("Ljava/lang/String;"), "[$INET_ADDRESS_CLASS", static = true)
        redirectCalls(INET_ADDRESS_CLASS, "getByName", listOf("Ljava/lang/String;"), INET_ADDRESS_CLASS, static = true)

        // 5. Push token registration. It is not an HTTP request of the app: Firebase Messaging hands
        //    it to Google Play services over IPC, with the app's package and certificate. Answer it
        //    the way the SDK does when Google Play services are missing.
        PushRegistrationRpcFingerprint.match().let { match ->
            val method = match.method
            val errorIndex = match.instructionMatches.first().index
            val failedTask = (errorIndex + 1..errorIndex + 4).firstNotNullOfOrNull { index ->
                val reference = (method.implementation!!.instructions.getOrNull(index) as? ReferenceInstruction)
                    ?.reference as? MethodReference
                reference?.takeIf { it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/Exception;") }
            } ?: throw PatchException("Failed task factory not found in the push registration call")

            method.addInstructionsWithLabels(
                0,
                """
                    invoke-static { }, $EXTENSION_CLASS->blockPushRegistration()Z
                    move-result v0
                    if-eqz v0, :send
                    new-instance p1, Ljava/io/IOException;
                    const-string p2, "$MISSING_SERVICE_ERROR"
                    invoke-direct { p1, p2 }, Ljava/io/IOException;-><init>(Ljava/lang/String;)V
                    invoke-static { p1 }, $failedTask
                    move-result-object p1
                    return-object p1
                """,
                ExternalLabel("send", method.implementation!!.instructions.first())
            )
        }

        if (removeAdvertisingId!!) {
            document("AndroidManifest.xml").use { manifest ->
                val permissions = manifest.getElementsByTagName("uses-permission")
                (0 until permissions.length).map { permissions.item(it) as Element }
                    .filter { it.getAttribute("android:name") == AD_ID_PERMISSION }
                    .forEach { it.parentNode.removeChild(it) }
            }
        }
    }
}

/** Replaces the call at [index] with a static call to [replacement], keeping its arguments. */
private fun MutableMethod.replaceCall(index: Int, replacement: String) {
    val registers = when (val instruction = implementation!!.instructions[index]) {
        is FiveRegisterInstruction -> listOf(
            instruction.registerC,
            instruction.registerD,
            instruction.registerE,
            instruction.registerF,
            instruction.registerG,
        ).take(instruction.registerCount).joinToString { "v$it" }.let { "invoke-static { $it }" }

        is RegisterRangeInstruction -> instruction.startRegister.let { start ->
            "invoke-static/range { v$start .. v${start + instruction.registerCount - 1} }"
        }

        else -> throw PatchException("$definingClass->$name: unexpected call form at $index")
    }
    replaceInstruction(index, "$registers, $replacement")
}
