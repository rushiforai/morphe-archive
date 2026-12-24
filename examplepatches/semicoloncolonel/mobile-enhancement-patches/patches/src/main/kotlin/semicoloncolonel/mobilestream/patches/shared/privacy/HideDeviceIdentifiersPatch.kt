package semicoloncolonel.mobilestream.patches.shared.privacy

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatch
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.ResourcePatch
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import java.util.logging.Logger
import semicoloncolonel.mobilestream.patches.retailmenot.privacy.ExpoBackgroundLocation
import semicoloncolonel.mobilestream.patches.retailmenot.privacy.expoBackgroundLocation
import semicoloncolonel.mobilestream.patches.retailmenot.privacy.expoBackgroundLocationPatch

// ─────────────────────────────────────────────────────────────────────────────
// Hide device identifiers (OPT-IN, default OFF). Universal: Morphe Manager
// offers it for every app, including apps this project does not list.
//
// One patch with a checkbox per item, so each app lists one entry instead of
// nine. Every option rewrites calls to Android framework classes, whose names
// are the same in every app, so an app that never makes a call is left
// unchanged by that option. The app-specific parts run only in their app:
// Truth Social (layer 4, below), T-Life (layer 1 is skipped, below), and the
// Expo apps such as RetailMeNot (Background location).
//
// Each option runs the shared code it names and adds nothing when it is
// off:
//
//   Android ID and advertising ID   hideIds(), below (on by default)
//   Carrier, Carrier name           spoofCarrier(), SpoofCarrierPatch.kt
//   Report Wi-Fi connection, VPN    rewriteNetworkState(), SpoofNetworkStatePatch.kt
//   Nearby Wi-Fi networks,
//   Bluetooth scanning,
//   Cell tower info,
//   Background location             rewriteCalls() and the manifest helpers,
//                                   HideNearbyPatches.kt
//
// The manifest changes (Bluetooth's beacon wake-up receiver, background
// location) run in a resource patch this one depends on, which reads the same
// options.
//
// Android ID and advertising ID. Three layers, mapped in Tubi 10.42.0, Disney+ 26.20.0, Pluto TV 17.2.0 and
// Paramount+ 17.2.0:
//
//   1. ANDROID_ID: every Settings.Secure.getString(ContentResolver, String)
//      call outside our extension is pointed at DeviceIdSpoofer, which
//      answers ANDROID_ID with a random per-install value and passes every
//      other setting through (14 / 9 / 14 call sites).
//   2. Advertising ID through Google's client: AdvertisingIdClient.Info
//      reports the all-zeros ID with "limit ad tracking" on, which is what
//      apps see after the user deletes the ad ID in Android settings. Play
//      Services keeps these names, so they match in all three apps.
//   3. Advertising ID through a direct bind: some SDKs skip the client and
//      bind Google's ad-ID service themselves (Adjust and Google conversion
//      tracking in Tubi, comScore in Pluto). Their copy of the service action
//      is renamed so the bind finds no service and they get no ID, the same
//      as on a device without Play Services. Google's own client keeps the
//      real action, because layer 2 already zeroes what it returns.
//
//      A class that carries Google's own "main thread" warning is Google's
//      client under an R8-renamed name. It keeps the real action: renaming it
//      there makes the client throw an IOException that its caller may not
//      catch (seen in CNN for Android TV). Layer 2 cannot zero what a
//      renamed client returns, so in such an app the ad ID is not hidden.
//
//   4. Truth Social: the app sends Adjust's device ID to its own server
//      (/api/v1/attribution/device). Its request body is given a random
//      per-install ID from DeviceIdSpoofer.maskId instead.
//
// Not touched: the Widevine DRM device ID (faking it breaks playback) and IDs
// an app generates and stores itself (clearing the app's data resets those).
// ─────────────────────────────────────────────────────────────────────────────

private const val SPOOFER = "Lsemicoloncolonel/mobilestream/extension/shared/privacy/DeviceIdSpoofer;"
private const val EXTENSION_PACKAGE = "Lsemicoloncolonel/mobilestream/extension/"
private const val AD_ID_CLIENT_PACKAGE = "Lcom/google/android/gms/ads/identifier/"
private const val AD_ID_SERVICE_ACTION = "com.google.android.gms.ads.identifier.service.START"
private const val ZERO_AD_ID = "00000000-0000-0000-0000-000000000000"
private const val TRUTH_ATTRIBUTION_BODY = "Lcom/truthsocial/app/data/api/service/attribution/AttributionDeviceBody;"

internal object AdvertisingIdInfoGetIdFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/gms/ads/identifier/AdvertisingIdClient\$Info;",
    name = "getId",
    parameters = listOf(),
    returnType = "Ljava/lang/String;",
)

internal object AdvertisingIdInfoLimitTrackingFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/gms/ads/identifier/AdvertisingIdClient\$Info;",
    name = "isLimitAdTrackingEnabled",
    parameters = listOf(),
    returnType = "Z",
)

private fun Instruction.isSecureGetString(): Boolean {
    if (opcode != Opcode.INVOKE_STATIC && opcode != Opcode.INVOKE_STATIC_RANGE) return false
    val reference = (this as ReferenceInstruction).reference as? MethodReference ?: return false
    return reference.definingClass == "Landroid/provider/Settings\$Secure;" &&
        reference.name == "getString" &&
        reference.parameterTypes.map { it.toString() } ==
        listOf("Landroid/content/ContentResolver;", "Ljava/lang/String;")
}

// Google's AdvertisingIdClient passes this to its not-on-main-thread check.
// String literals survive R8, so it also marks a renamed copy of the client.
private const val AD_ID_CLIENT_MARKER = "Calling this from your main thread can lead to deadlock"

private fun Instruction.isAdIdClientMarker(): Boolean =
    (opcode == Opcode.CONST_STRING || opcode == Opcode.CONST_STRING_JUMBO) &&
        ((this as ReferenceInstruction).reference as? StringReference)?.string == AD_ID_CLIENT_MARKER

private fun Instruction.isAdIdServiceAction(): Boolean =
    (opcode == Opcode.CONST_STRING || opcode == Opcode.CONST_STRING_JUMBO) &&
        ((this as ReferenceInstruction).reference as? StringReference)?.string == AD_ID_SERVICE_ACTION

// spoofAndroidId chooses whether Layer 1 (the ANDROID_ID rewrite) runs. The
// advertising-ID layers (2, 3 and 4) always run, because the ad ID is a
// resettable marketing identifier, not a device-integrity signal. T-Life's
// "Mask device identity" patch calls this with spoofAndroidId = false for its
// Relaxed mode, so a carrier fraud check still reads the genuine ANDROID_ID.
internal fun BytecodePatchContext.hideIds(spoofAndroidId: Boolean = true) {
    // Layer 2. Both getters are plain field reads, so p0 (this) is free
    // to hold the return value.
    AdvertisingIdInfoGetIdFingerprint.methodOrNull?.addInstructions(
        0,
        """
            const-string p0, "$ZERO_AD_ID"
            return-object p0
        """.trimIndent(),
    )
    AdvertisingIdInfoLimitTrackingFingerprint.methodOrNull?.addInstructions(
        0,
        """
            const/4 p0, 0x1
            return p0
        """.trimIndent(),
    )

    // Layers 1 and 3. Collect first, mutate after: mutableClassDefBy swaps
    // the class map entry, which must not happen mid-iteration.
    val idTargets = mutableListOf<String>()
    val actionTargets = mutableListOf<String>()
    classDefForEach { classDef ->
        if (classDef.type.startsWith(EXTENSION_PACKAGE)) return@classDefForEach
        val instructions = classDef.methods.flatMap { it.implementation?.instructions ?: emptyList() }
        if (spoofAndroidId && instructions.any { it.isSecureGetString() }) idTargets += classDef.type
        if (!classDef.type.startsWith(AD_ID_CLIENT_PACKAGE) &&
            instructions.any { it.isAdIdServiceAction() } &&
            instructions.none { it.isAdIdClientMarker() }
        ) {
            actionTargets += classDef.type
        }
    }

    val replacement = "$SPOOFER->getSecureString(Landroid/content/ContentResolver;Ljava/lang/String;)Ljava/lang/String;"
    idTargets.forEach { type ->
        mutableClassDefBy(type).methods.forEach { method ->
            // Snapshot: replaceInstruction mutates the live list.
            val instructions = method.implementation?.instructions?.toList() ?: return@forEach
            instructions.forEachIndexed { index, instruction ->
                if (!instruction.isSecureGetString()) return@forEachIndexed
                // Same registers, same order: only the target changes.
                val smali = when (instruction) {
                    is FiveRegisterInstruction ->
                        "invoke-static { v${instruction.registerC}, v${instruction.registerD} }, $replacement"
                    is RegisterRangeInstruction ->
                        "invoke-static/range { v${instruction.startRegister} .. v${instruction.startRegister + 1} }, $replacement"
                    else -> return@forEachIndexed
                }
                method.replaceInstruction(index, smali)
            }
        }
    }

    actionTargets.forEach { type ->
        mutableClassDefBy(type).methods.forEach { method ->
            val instructions = method.implementation?.instructions?.toList() ?: return@forEach
            instructions.forEachIndexed { index, instruction ->
                if (!instruction.isAdIdServiceAction()) return@forEachIndexed
                val register = (instruction as OneRegisterInstruction).registerA
                method.replaceInstruction(
                    index,
                    "const-string v$register, \"semicoloncolonel.mobilestream.no-ad-id-service\"",
                )
            }
        }
    }

    // Layer 4 (Truth Social). AttributionDeviceBody(String adjustDeviceId).
    classDefByOrNull(TRUTH_ATTRIBUTION_BODY)?.let {
        mutableClassDefBy(TRUTH_ATTRIBUTION_BODY).methods
            .filter { it.name == "<init>" && it.parameterTypes.map { p -> p.toString() } == listOf("Ljava/lang/String;") }
            .forEach { constructor ->
                constructor.addInstructions(
                    0,
                    """
                        invoke-static { p1 }, $SPOOFER->maskId(Ljava/lang/String;)Ljava/lang/String;
                        move-result-object p1
                    """.trimIndent(),
                )
            }
    }
}

private val logger = Logger.getLogger("MobileStreamPatches")

// T-Mobile's sign-in fraud check in T-Life reads the Android ID, and a random
// one can force identity verification at sign-in. On T-Life the Android ID
// option zeroes only the advertising ID. T-Life's own Mask device identity
// patch can also replace the Android ID.
private const val TLIFE = "com.tmobile.tuesdays"

// False for an option that is not declared.
private fun option(key: String): Boolean =
    runCatching { hideDeviceIdentifiersPatch.options[key].value == true }.getOrDefault(false)

// Runs after expoBackgroundLocationPatch, which it depends on, so it knows
// whether the app uses Expo's permission module. Expo rejects calls about a
// permission the manifest does not declare, and RetailMeNot 10.1.0 showed a
// blank screen when background location was removed. In an Expo app the
// permission stays, and Expo reports it as denied instead.
internal val deviceIdentifiersManifestPatch: ResourcePatch = resourcePatch {
    dependsOn(expoBackgroundLocationPatch)

    execute {
        if (option("bluetooth")) removeBeaconWakeup()
        if (option("backgroundLocation")) {
            when (expoBackgroundLocation) {
                ExpoBackgroundLocation.NO_EXPO -> removeBackgroundLocation()
                ExpoBackgroundLocation.DENIED_THROUGH_EXPO ->
                    logger.info("Hide device identifiers: background location is denied through Expo.")
                ExpoBackgroundLocation.LEFT_UNCHANGED ->
                    logger.warning(
                        "Hide device identifiers: this app uses Expo, whose permission methods were not found, " +
                            "so background location was left unchanged.",
                    )
            }
        }
    }
}

@Suppress("unused")
val hideDeviceIdentifiersPatch: BytecodePatch = bytecodePatch(
    name = "Hide device identifiers",
    description = "Hides details about your phone from the app. " +
        "Choose which ones in the patch options. Works on any app.",
    default = false,
) {
    category("Universal")

    dependsOn(deviceIdentifiersManifestPatch)

    extendWith("extensions/extension.mpe")

    val deviceIds by booleanOption(
        key = "deviceIds",
        default = true,
        title = "Android ID and advertising ID",
        description = "Gives the app a random Android ID and a zeroed advertising ID. The DRM ID is left alone, " +
            "so playback works. On T-Life, only the advertising ID is zeroed, so sign-in keeps working.",
    )
    val carrier = booleanOption(
        key = "carrier",
        default = false,
        title = "Carrier",
        description = "Hides your mobile carrier, or reports the name set in Carrier name. Carrier deals, such as " +
            "League Pass with a phone plan, stop working.",
    )
    val carrierName = stringOption(
        key = "carrierName",
        default = "",
        values = mapOf(
            "Hidden (blank)" to "",
            "AT&T" to "AT&T",
            "Google Fi" to "Google Fi",
            "Mint Mobile" to "Mint Mobile",
            "T-Mobile" to "T-Mobile",
            "US Mobile" to "US Mobile",
            "Verizon" to "Verizon",
            "Visible" to "Visible",
        ),
        title = "Carrier name",
        description = "The carrier name the app sees when Carrier is on. Pick one from the list or type any name. " +
            "Blank hides the carrier.",
        required = false,
    )
    val reportWifi = booleanOption(
        key = "reportWifi",
        default = false,
        title = "Report Wi-Fi connection",
        description = "Shows mobile data as Wi-Fi, so Wi-Fi-only downloads and mobile quality limits do not apply. " +
            "This can use a lot of data.",
    )
    val hideVpn by booleanOption(
        key = "hideVpn",
        default = false,
        title = "VPN connection",
        description = "Hides an active VPN from the app's checks on the phone. " +
            "The app's servers can still detect a VPN from your IP address.",
    )
    val wifiNetworks by booleanOption(
        key = "wifiNetworks",
        default = false,
        title = "Nearby Wi-Fi networks",
        description =
            "Hides nearby Wi-Fi networks and the name of yours. Store detection, smart-home setup, and " +
                "checkout fraud checks can be affected.",
    )
    val bluetooth by booleanOption(
        key = "bluetooth",
        default = false,
        title = "Bluetooth scanning",
        description =
            "Stops scans for Bluetooth devices and beacons, and hides paired devices. In-store maps, " +
                "kiosk check-in, smart-home setup, and accessory pairing stop working.",
    )
    val cellTowers = booleanOption(
        key = "cellTowers",
        default = false,
        title = "Cell tower info",
        description = "Hides the cell towers your phone sees, which can place you within a few blocks.",
    )
    // Read by deviceIdentifiersManifestPatch through option().
    booleanOption(
        key = "backgroundLocation",
        default = false,
        title = "Background location",
        description =
            "Removes the app's access to your location while it is closed or in the background. " +
                "Store-arrival features and pickup check-in can stop working.",
    )

    execute {
        if (deviceIds == true) hideIds(spoofAndroidId = packageMetadata.packageName != TLIFE)
        if (carrier?.value == true) spoofCarrier(carrierName?.value ?: "")
        // Before the Wi-Fi networks rewrite, which also covers the calls this
        // one rewrote.
        if (reportWifi?.value == true || hideVpn == true) rewriteNetworkState()
        if (reportWifi?.value == true) reportWifi()
        if (hideVpn == true) hideVpn()
        if (wifiNetworks == true) rewriteCalls(WIFI_REWRITES)
        if (bluetooth == true) rewriteCalls(BLUETOOTH_REWRITES)
        if (cellTowers?.value == true) rewriteCalls(CELL_REWRITES)
    }
}
