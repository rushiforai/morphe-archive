package app.aj.cubes.patches.shared.gms

import app.aj.cubes.patches.shared.cert.autoSha1
import app.aj.cubes.patches.shared.cert.extractApkCertificatePatch
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21c
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction21c
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference
import org.w3c.dom.Element
import org.w3c.dom.Node
import java.net.URI

// Default vendor — MicroG RE / standard GmsCore. Pass a different value for other forks
// (e.g. "app.morphe.android.gms").
const val DEFAULT_GMS_CORE_VENDOR = "app.revanced.android.gms"

// Derive the vendor group prefix for com.google.* rewrites
// e.g. "app.revanced.android.gms" -> "app.revanced"
private fun gmsVendorGroup(vendor: String): String = when {
    vendor.endsWith(".android.gms") -> vendor.removeSuffix(".android.gms")
    vendor.endsWith(".manager") -> vendor.removeSuffix(".manager")
    else -> vendor
}

private const val EXTENSION_CLASS =
    "Lapp/aj/cubes/extension/extension/GmsCoreSupportPatch;"

private val GmsCoreSupportFingerprint = Fingerprint(
    custom = { method: Method, classDef: ClassDef ->
        classDef.type == EXTENSION_CLASS && method.name == "getGmsCoreVendorGroupId"
    },
)

private val OriginalPackageNameFingerprint = Fingerprint(
    custom = { method: Method, classDef: ClassDef ->
        classDef.type == EXTENSION_CLASS && method.name == "getOriginalPackageName"
    },
)

private var activityClassSuffix: String? = null

private val ActivityOnCreateFingerprint = Fingerprint(
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
    custom = { method: Method, classDef: ClassDef ->
        method.name == "onCreate" &&
            (activityClassSuffix?.let { classDef.type.endsWith(it) }
                ?: classDef.superclass?.endsWith("Activity;") == true)
    },
)

private val GMS_PERMISSIONS = setOf(
    "com.google.android.c2dm.permission.RECEIVE",
    "com.google.android.c2dm.permission.SEND",
    "com.google.android.gms.auth.api.phone.permission.SEND",
    "com.google.android.gms.permission.ACTIVITY_RECOGNITION",
    "com.google.android.gms.permission.AD_ID",
    "com.google.android.gms.permission.AD_ID_NOTIFICATION",
    "com.google.android.gms.permission.CAR_FUEL",
    "com.google.android.gms.permission.CAR_INFORMATION",
    "com.google.android.gms.permission.CAR_MILEAGE",
    "com.google.android.gms.permission.CAR_SPEED",
    "com.google.android.gms.permission.CAR_VENDOR_EXTENSION",
    "com.google.android.googleapps.permission.GOOGLE_AUTH",
    "com.google.android.googleapps.permission.GOOGLE_AUTH.cp",
    "com.google.android.googleapps.permission.GOOGLE_AUTH.local",
    "com.google.android.googleapps.permission.GOOGLE_AUTH.mail",
    "com.google.android.googleapps.permission.GOOGLE_AUTH.writely",
    "com.google.android.gms.auth.permission.GOOGLE_ACCOUNT_CHANGE",
    "com.google.android.gms.locationsharingreporter.periodic.STATUS_UPDATE",
    "com.google.android.gtalkservice.permission.GTALK_SERVICE",
    "com.google.android.providers.gsf.permission.READ_GSERVICES",
)

private val GMS_ACTIONS = setOf(
    "com.google.android.c2dm.intent.RECEIVE",
    "com.google.android.c2dm.intent.REGISTER",
    "com.google.android.c2dm.intent.REGISTRATION",
    "com.google.android.c2dm.intent.UNREGISTER",
    "com.google.android.contextmanager.service.ContextManagerService.START",
    "com.google.android.gcm.intent.SEND",
    "com.google.android.gms.accounts.ACCOUNT_SERVICE",
    "com.google.android.gms.accountsettings.ACCOUNT_PREFERENCES_SETTINGS",
    "com.google.android.gms.accountsettings.action.BROWSE_SETTINGS",
    "com.google.android.gms.accountsettings.action.VIEW_SETTINGS",
    "com.google.android.gms.accountsettings.MY_ACCOUNT",
    "com.google.android.gms.accountsettings.PRIVACY_SETTINGS",
    "com.google.android.gms.accountsettings.SECURITY_SETTINGS",
    "com.google.android.gms.ads.gservice.START",
    "com.google.android.gms.ads.identifier.service.EVENT_ATTESTATION",
    "com.google.android.gms.ads.service.CACHE",
    "com.google.android.gms.ads.service.CONSENT_LOOKUP",
    "com.google.android.gms.ads.service.HTTP",
    "com.google.android.gms.analytics.service.START",
    "com.google.android.gms.app.settings.GoogleSettingsLink",
    "com.google.android.gms.appstate.service.START",
    "com.google.android.gms.appusage.service.START",
    "com.google.android.gms.asterism.service.START",
    "com.google.android.gms.audiomodem.service.AudioModemService.START",
    "com.google.android.gms.audit.service.START",
    "com.google.android.gms.auth.account.authapi.START",
    "com.google.android.gms.auth.account.authenticator.auto.service.START",
    "com.google.android.gms.auth.account.authenticator.chromeos.START",
    "com.google.android.gms.auth.account.authenticator.tv.service.START",
    "com.google.android.gms.auth.account.data.service.START",
    "com.google.android.gms.auth.api.credentials.PICKER",
    "com.google.android.gms.auth.api.credentials.service.START",
    "com.google.android.gms.auth.api.identity.service.authorization.START",
    "com.google.android.gms.auth.api.identity.service.credentialsaving.START",
    "com.google.android.gms.auth.api.identity.service.signin.START",
    "com.google.android.gms.auth.api.phone.service.InternalService.START",
    "com.google.android.gms.auth.api.signin.service.START",
    "com.google.android.gms.auth.be.appcert.AppCertService",
    "com.google.android.gms.auth.blockstore.service.START",
    "com.google.android.gms.auth.config.service.START",
    "com.google.android.gms.auth.cryptauth.cryptauthservice.START",
    "com.google.android.gms.auth.GOOGLE_SIGN_IN",
    "com.google.android.gms.auth.login.LOGIN",
    "com.google.android.gms.auth.proximity.devicesyncservice.START",
    "com.google.android.gms.auth.proximity.securechannelservice.START",
    "com.google.android.gms.auth.proximity.START",
    "com.google.android.gms.auth.service.START",
    "com.google.android.gms.backup.ACTION_BACKUP_SETTINGS",
    "com.google.android.gms.backup.G1_BACKUP",
    "com.google.android.gms.backup.G1_RESTORE",
    "com.google.android.gms.backup.GMS_MODULE_RESTORE",
    "com.google.android.gms.beacon.internal.IBleService.START",
    "com.google.android.gms.car.service.START",
    "com.google.android.gms.carrierauth.service.START",
    "com.google.android.gms.cast.firstparty.START",
    "com.google.android.gms.cast.remote_display.service.START",
    "com.google.android.gms.cast.service.BIND_CAST_DEVICE_CONTROLLER_SERVICE",
    "com.google.android.gms.cast_mirroring.service.START",
    "com.google.android.gms.checkin.BIND_TO_SERVICE",
    "com.google.android.gms.chromesync.service.START",
    "com.google.android.gms.clearcut.service.START",
    "com.google.android.gms.common.account.CHOOSE_ACCOUNT",
    "com.google.android.gms.common.download.START",
    "com.google.android.gms.common.service.START",
    "com.google.android.gms.common.telemetry.service.START",
    "com.google.android.gms.config.START",
    "com.google.android.gms.constellation.service.START",
    "com.google.android.gms.credential.manager.service.firstparty.START",
    "com.google.android.gms.deviceconnection.service.START",
    "com.google.android.gms.drive.ApiService.RESET_AFTER_BOOT",
    "com.google.android.gms.drive.ApiService.START",
    "com.google.android.gms.drive.ApiService.STOP",
    "com.google.android.gms.droidguard.service.INIT",
    "com.google.android.gms.droidguard.service.PING",
    "com.google.android.gms.droidguard.service.START",
    "com.google.android.gms.enterprise.loader.service.START",
    "com.google.android.gms.facs.cache.service.START",
    "com.google.android.gms.facs.internal.service.START",
    "com.google.android.gms.feedback.internal.IFeedbackService",
    "com.google.android.gms.fido.credentialstore.internal_service.START",
    "com.google.android.gms.fido.fido2.privileged.START",
    "com.google.android.gms.fido.fido2.regular.START",
    "com.google.android.gms.fido.fido2.zeroparty.START",
    "com.google.android.gms.fido.sourcedevice.service.START",
    "com.google.android.gms.fido.targetdevice.internal_service.START",
    "com.google.android.gms.fido.u2f.privileged.START",
    "com.google.android.gms.fido.u2f.thirdparty.START",
    "com.google.android.gms.fido.u2f.zeroparty.START",
    "com.google.android.gms.fitness.BleApi",
    "com.google.android.gms.fitness.ConfigApi",
    "com.google.android.gms.fitness.GoalsApi",
    "com.google.android.gms.fitness.GoogleFitnessService.START",
    "com.google.android.gms.fitness.HistoryApi",
    "com.google.android.gms.fitness.InternalApi",
    "com.google.android.gms.fitness.RecordingApi",
    "com.google.android.gms.fitness.SensorsApi",
    "com.google.android.gms.fitness.SessionsApi",
    "com.google.android.gms.fonts.service.START",
    "com.google.android.gms.freighter.service.START",
    "com.google.android.gms.games.internal.connect.service.START",
    "com.google.android.gms.games.PLAY_GAMES_UPGRADE",
    "com.google.android.gms.games.service.START",
    "com.google.android.gms.gass.START",
    "com.google.android.gms.gmscompliance.service.START",
    "com.google.android.gms.googlehelp.HELP",
    "com.google.android.gms.googlehelp.service.GoogleHelpService.START",
    "com.google.android.gms.growth.service.START",
    "com.google.android.gms.herrevad.services.LightweightNetworkQualityAndroidService.START",
    "com.google.android.gms.icing.INDEX_SERVICE",
    "com.google.android.gms.icing.LIGHTWEIGHT_INDEX_SERVICE",
    "com.google.android.gms.identity.service.BIND",
    "com.google.android.gms.inappreach.service.START",
    "com.google.android.gms.instantapps.START",
    "com.google.android.gms.kids.service.START",
    "com.google.android.gms.languageprofile.service.START",
    "com.google.android.gms.learning.internal.dynamitesupport.START",
    "com.google.android.gms.learning.intservice.START",
    "com.google.android.gms.learning.predictor.START",
    "com.google.android.gms.learning.trainer.START",
    "com.google.android.gms.learning.training.background.START",
    "com.google.android.gms.location.places.GeoDataApi",
    "com.google.android.gms.location.places.PlaceDetectionApi",
    "com.google.android.gms.location.places.PlacesApi",
    "com.google.android.gms.location.places.ui.PICK_PLACE",
    "com.google.android.gms.location.reporting.service.START",
    "com.google.android.gms.location.settings.LOCATION_HISTORY",
    "com.google.android.gms.location.settings.LOCATION_REPORTING_SETTINGS",
    "com.google.android.gms.locationsharing.api.START",
    "com.google.android.gms.locationsharingreporter.service.START",
    "com.google.android.gms.lockbox.service.START",
    "com.google.android.gms.matchstick.lighter.service.START",
    "com.google.android.gms.mdm.services.DeviceManagerApiService.START",
    "com.google.android.gms.mdm.services.START",
    "com.google.android.gms.mdns.service.START",
    "com.google.android.gms.measurement.START",
    "com.google.android.gms.nearby.bootstrap.service.NearbyBootstrapService.START",
    "com.google.android.gms.nearby.connection.service.START",
    "com.google.android.gms.nearby.fastpair.START",
    "com.google.android.gms.nearby.messages.service.NearbyMessagesService.START",
    "com.google.android.gms.nearby.sharing.service.NearbySharingService.START",
    "com.google.android.gms.nearby.sharing.START_SERVICE",
    "com.google.android.gms.notifications.service.START",
    "com.google.android.gms.ocr.service.internal.START",
    "com.google.android.gms.ocr.service.START",
    "com.google.android.gms.oss.licenses.service.START",
    "com.google.android.gms.payse.service.BIND",
    "com.google.android.gms.people.contactssync.service.START",
    "com.google.android.gms.people.service.START",
    "com.google.android.gms.phenotype.service.START",
    "com.google.android.gms.photos.autobackup.service.START",
    "com.google.android.gms.playlog.service.START",
    "com.google.android.gms.plus.service.default.INTENT",
    "com.google.android.gms.plus.service.image.INTENT",
    "com.google.android.gms.plus.service.internal.START",
    "com.google.android.gms.plus.service.START",
    "com.google.android.gms.potokens.service.START",
    "com.google.android.gms.pseudonymous.service.START",
    "com.google.android.gms.rcs.START",
    "com.google.android.gms.reminders.service.START",
    "com.google.android.gms.romanesco.MODULE_BACKUP_AGENT",
    "com.google.android.gms.romanesco.service.START",
    "com.google.android.gms.safetynet.service.START",
    "com.google.android.gms.scheduler.ACTION_PROXY_SCHEDULE",
    "com.google.android.gms.search.service.SEARCH_AUTH_START",
    "com.google.android.gms.semanticlocation.service.START_ODLH",
    "com.google.android.gms.sesame.service.BIND",
    "com.google.android.gms.settings.EXPOSURE_NOTIFICATION_SETTINGS",
    "com.google.android.gms.setup.auth.SecondDeviceAuth.START",
    "com.google.android.gms.signin.service.START",
    "com.google.android.gms.smartdevice.d2d.SourceDeviceService.START",
    "com.google.android.gms.smartdevice.d2d.TargetDeviceService.START",
    "com.google.android.gms.smartdevice.directtransfer.SourceDirectTransferService.START",
    "com.google.android.gms.smartdevice.directtransfer.TargetDirectTransferService.START",
    "com.google.android.gms.smartdevice.postsetup.PostSetupService.START",
    "com.google.android.gms.smartdevice.setup.accounts.AccountsService.START",
    "com.google.android.gms.smartdevice.wifi.START_WIFI_HELPER_SERVICE",
    "com.google.android.gms.social.location.activity.service.START",
    "com.google.android.gms.speech.service.START",
    "com.google.android.gms.statementservice.EXECUTE",
    "com.google.android.gms.stats.ACTION_UPLOAD_DROPBOX_ENTRIES",
    "com.google.android.gms.tapandpay.service.BIND",
    "com.google.android.gms.telephonyspam.service.START",
    "com.google.android.gms.testsupport.service.START",
    "com.google.android.gms.thunderbird.service.START",
    "com.google.android.gms.trustagent.BridgeApi.START",
    "com.google.android.gms.trustagent.StateApi.START",
    "com.google.android.gms.trustagent.trustlet.trustletmanagerservice.BIND",
    "com.google.android.gms.trustlet.bluetooth.service.BIND",
    "com.google.android.gms.trustlet.connectionlessble.service.BIND",
    "com.google.android.gms.trustlet.face.service.BIND",
    "com.google.android.gms.trustlet.nfc.service.BIND",
    "com.google.android.gms.trustlet.onbody.service.BIND",
    "com.google.android.gms.trustlet.place.service.BIND",
    "com.google.android.gms.trustlet.voiceunlock.service.BIND",
    "com.google.android.gms.udc.service.START",
    "com.google.android.gms.update.START_API_SERVICE",
    "com.google.android.gms.update.START_SERVICE",
    "com.google.android.gms.update.START_SINGLE_USER_API_SERVICE",
    "com.google.android.gms.update.START_TV_API_SERVICE",
    "com.google.android.gms.usagereporting.service.START",
    "com.google.android.gms.userlocation.service.START",
    "com.google.android.gms.vehicle.cabin.service.START",
    "com.google.android.gms.vehicle.climate.service.START",
    "com.google.android.gms.vehicle.info.service.START",
    "com.google.android.gms.wallet.service.BIND",
    "com.google.android.gms.walletp2p.service.firstparty.BIND",
    "com.google.android.gms.walletp2p.service.zeroparty.BIND",
    "com.google.android.gms.wearable.BIND",
    "com.google.android.gms.wearable.BIND_LISTENER",
    "com.google.android.gms.wearable.DATA_CHANGED",
    "com.google.android.gms.wearable.MESSAGE_RECEIVED",
    "com.google.android.gms.wearable.NODE_CHANGED",
    "com.google.android.gsf.action.GET_GLS",
    "com.google.android.location.settings.LOCATION_REPORTING_SETTINGS",
    "com.google.android.mdd.service.START",
    "com.google.android.mdh.service.listener.START",
    "com.google.android.mdh.service.START",
    "com.google.android.mobstore.service.START",
    "com.google.firebase.auth.api.gms.service.START",
    "com.google.firebase.dynamiclinks.service.START",
    "com.google.iid.TOKEN_REQUEST",
)

private val GMS_AUTHORITIES = setOf(
    "com.google.android.gms.fileprovider",
    "com.google.android.gms.auth.accounts",
    "com.google.android.gms.chimera",
    "com.google.android.gms.fonts",
    "com.google.android.gms.phenotype",
    "com.google.android.gsf.gservices",
    "com.google.settings",
    "subscribedfeeds",
)

private val GMS_CAPABILITIES = setOf(
    "com.google.android.libraries.identity.googleid.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL",
)

private val APP_PERMISSIONS = mutableSetOf(
    "org.microg.gms.STATUS_BROADCAST",
    "org.microg.gms.EXTENDED_ACCESS",
    "org.microg.gms.PROVISION",
)
private val APP_AUTHORITIES = mutableSetOf<String>()

fun gmsCoreSupportResourcePatch(
    originalPackageName: String,
    spoofedPackageSignature: String,
    patchedPackageName: String = originalPackageName,
    gmsCoreVendor: String = DEFAULT_GMS_CORE_VENDOR,
) = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { doc ->
            val manifestNode = doc.getElementsByTagName("manifest").item(0)
            val applicationNode = doc.getElementsByTagName("application").item(0)

            val existingPerms = doc.getElementsByTagName("uses-permission")
            val permAlreadyAdded = (0 until existingPerms.length).any { i ->
                existingPerms.item(i).attributes
                    ?.getNamedItem("android:name")
                    ?.nodeValue == "org.microg.gms.permission.FAKE_PACKAGE_SIGNATURE"
            }
            if (!permAlreadyAdded) {
                val permNode = doc.createElement("uses-permission")
                permNode.setAttribute("android:name", "org.microg.gms.permission.FAKE_PACKAGE_SIGNATURE")
                manifestNode.appendChild(permNode)
            }

            val vendorGroup = gmsVendorGroup(gmsCoreVendor)
            val manifestFile = get("AndroidManifest.xml")
            var manifestContent = manifestFile.readText()
            if ("</queries>" in manifestContent && "$gmsCoreVendor.android.gms" !in manifestContent) {
                manifestContent = manifestContent.replace(
                    "</queries>",
                    "<package android:name=\"$gmsCoreVendor.android.gms\"/></queries>",
                )
            }

            mapOf(
                "com.google.android.c2dm" to "$gmsCoreVendor.android.c2dm",
                "com.google.android.libraries.photos.api.mars" to "$vendorGroup.android.apps.photos.api.mars",
                "android:authorities=\"$originalPackageName" to "android:authorities=\"$patchedPackageName",
                "$originalPackageName.permission.C2D_MESSAGE" to "$patchedPackageName.permission.C2D_MESSAGE",
                "$originalPackageName.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION" to
                    "$patchedPackageName.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION",
            ).forEach { (from, to) ->
                manifestContent = manifestContent.replace(from, to)
            }
            manifestFile.writeText(manifestContent)

            fun Node.upsertMeta(name: String, value: String) {
                val existing = (0 until childNodes.length)
                    .map { childNodes.item(it) }
                    .firstOrNull { node ->
                        node.nodeName == "meta-data" &&
                            node.attributes?.getNamedItem("android:name")?.nodeValue == name
                    } as? Element
                if (existing != null) {
                    existing.setAttribute("android:value", value)
                    return
                }
                val meta = (ownerDocument ?: doc).createElement("meta-data") as Element
                meta.setAttribute("android:name", name)
                meta.setAttribute("android:value", value)
                appendChild(meta)
            }

            applicationNode.upsertMeta(
                "$gmsCoreVendor.android.gms.SPOOFED_PACKAGE_NAME",
                originalPackageName,
            )
            applicationNode.upsertMeta(
                "$gmsCoreVendor.android.gms.SPOOFED_PACKAGE_SIGNATURE",
                spoofedPackageSignature,
            )
            applicationNode.upsertMeta(
                "$gmsCoreVendor.MICROG_PACKAGE_NAME",
                "$gmsCoreVendor.android.gms",
            )
        }
    }
}

val gmsCorePatch = bytecodePatch(
    name = "MicroG integration",
    description = """
        Allows the app to work without root by using MicroG instead of Google Play Services.

        Rewrites GMS permissions, actions, authorities, capabilities, and content URIs, bypasses GMS availability and Credential Manager system-provider checks, injects manifest spoofing metadata, and checks MicroG installation, version, battery optimization, and background service at startup.

        Works best with MicroG RE and the Original app certificate patch. Does not bypass Play Integrity / SafetyNet hardware attestation or custom auth.
    """.trimIndent(),
    default = false,
) {
    extendWith("extensions/extension.mpe")

    val gmsCoreVendorOption by stringOption(
        key = "gmsCoreVendor",
        default = "app.revanced.android.gms",
        values = mapOf(
            "app.revanced.android.gms (default)" to "app.revanced.android.gms",
            "app.morphe.android.gms" to "app.morphe.android.gms",
            "app.morphe.manager" to "app.morphe.manager",
            "app.revanced.manager" to "app.revanced.manager",
            "app.rvx.manager" to "app.rvx.manager",
            "com.google.android.gms" to "com.google.android.gms",
            "org.microg.gms" to "org.microg.gms",
        ),
        title = "MicroG package name",
        description = "Which MicroG / GmsCore app is installed on your device. " +
            "Check your device's app list for \"MicroG\" or \"GmsCore\" if unsure — " +
            "most users should leave this as the default.",
        required = true,
    )

    val mainActivityName by stringOption(
        key = "mainActivityName",
        default = null,
        title = "Main activity class (optional)",
        description = "The app's main Activity class name ending with a semicolon, e.g. /MainActivity; " +
            "Used to inject the MicroG check at startup. Leave blank for auto-detection.",
        required = false,
    ) { it == null || it.endsWith(";") }

    val customPackageName by stringOption(
        key = "packageName",
        default = null,
        title = "Custom package name (optional)",
        description = "Rename the app to this package name. Leave blank to keep the original. " +
            "Must be a valid package name (e.g. com.example.myapp).",
        required = false,
    ) { it == null || it.matches(Regex("^[a-z]\\w*(\\.[a-z]\\w*)+$")) }

    lateinit var originalPackageName: String
    var resolvedPackageName: String = ""

    dependsOn(
        extractApkCertificatePatch,
        resourcePatch {
            execute {
                document("AndroidManifest.xml").use { doc ->
                    originalPackageName = (doc.getElementsByTagName("manifest").item(0) as Element)
                        .getAttribute("package")

                    (0 until doc.getElementsByTagName("permission").length)
                        .mapNotNull { doc.getElementsByTagName("permission").item(it) as? Element }
                        .mapNotNull { it.getAttribute("android:name").takeIf { n -> n.isNotBlank() } }
                        .forEach { APP_PERMISSIONS += it }
                    (0 until doc.getElementsByTagName("provider").length)
                        .mapNotNull { doc.getElementsByTagName("provider").item(it) as? Element }
                        .flatMap { it.getAttribute("android:authorities").split(";") }
                        .filter { it.isNotBlank() }
                        .forEach { APP_AUTHORITIES += it }
                }

                val vendor = gmsCoreVendorOption ?: DEFAULT_GMS_CORE_VENDOR
                val vendorGroup = gmsVendorGroup(vendor)
                val sig = autoSha1
                resolvedPackageName = customPackageName?.takeIf { it.isNotBlank() }
                    ?: originalPackageName

                document("AndroidManifest.xml").use { doc ->
                    val manifestNode = doc.getElementsByTagName("manifest").item(0)
                    val applicationNode = doc.getElementsByTagName("application").item(0)

                    val existingPerms = doc.getElementsByTagName("uses-permission")
                    val permAdded = (0 until existingPerms.length).any { i ->
                        existingPerms.item(i).attributes
                            ?.getNamedItem("android:name")
                            ?.nodeValue == "org.microg.gms.permission.FAKE_PACKAGE_SIGNATURE"
                    }
                    if (!permAdded) {
                        val perm = doc.createElement("uses-permission")
                        perm.setAttribute("android:name", "org.microg.gms.permission.FAKE_PACKAGE_SIGNATURE")
                        manifestNode.appendChild(perm)
                    }

                    fun Node.upsertMeta(name: String, value: String) {
                        val existing = (0 until childNodes.length)
                            .map { childNodes.item(it) }
                            .firstOrNull { node ->
                                node.nodeName == "meta-data" &&
                                    node.attributes?.getNamedItem("android:name")?.nodeValue == name
                            } as? Element
                        if (existing != null) {
                            existing.setAttribute("android:value", value)
                            return
                        }
                        val meta = (ownerDocument ?: doc).createElement("meta-data") as Element
                        meta.setAttribute("android:name", name)
                        meta.setAttribute("android:value", value)
                        appendChild(meta)
                    }

                    applicationNode.upsertMeta("$vendor.SPOOFED_PACKAGE_NAME", originalPackageName)
                    if (sig != null) applicationNode.upsertMeta("$vendor.SPOOFED_PACKAGE_SIGNATURE", sig)
                    applicationNode.upsertMeta("$vendor.MICROG_PACKAGE_NAME", vendor)

                    fun String.prefixOrReplace(from: String, to: String): String =
                        if (startsWith(from)) replace(from, to) else "$to.$this"

                    val isCustomVendor = !vendor.contains("microg") && !vendor.startsWith("com.google")
                    val isRenaming = resolvedPackageName != originalPackageName

                    (0 until doc.getElementsByTagName("permission").length)
                        .mapNotNull { doc.getElementsByTagName("permission").item(it) as? Element }
                        .forEach { el ->
                            val name = el.getAttribute("android:name").takeIf { it.isNotBlank() } ?: return@forEach
                            if (isRenaming) {
                                el.setAttribute("android:name", name.prefixOrReplace(originalPackageName, resolvedPackageName))
                            }
                        }
                    (0 until doc.getElementsByTagName("uses-permission").length)
                        .mapNotNull { doc.getElementsByTagName("uses-permission").item(it) as? Element }
                        .forEach { el ->
                            val name = el.getAttribute("android:name").takeIf { it.isNotBlank() } ?: return@forEach
                            when {
                                isCustomVendor && name in GMS_PERMISSIONS ->
                                    el.setAttribute("android:name", name.replace("com.google", vendorGroup))
                                isRenaming && name in APP_PERMISSIONS ->
                                    el.setAttribute("android:name", name.prefixOrReplace(originalPackageName, resolvedPackageName))
                            }
                        }
                    (0 until doc.getElementsByTagName("provider").length)
                        .mapNotNull { doc.getElementsByTagName("provider").item(it) as? Element }
                        .forEach { el ->
                            val authorities = el.getAttribute("android:authorities").takeIf { it.isNotBlank() } ?: return@forEach
                            if (isRenaming) {
                                el.setAttribute(
                                    "android:authorities",
                                    authorities.split(";").joinToString(";") { auth ->
                                        auth.prefixOrReplace(originalPackageName, resolvedPackageName)
                                    },
                                )
                            }
                        }
                }

                val manifestFile = get("AndroidManifest.xml")
                var text = manifestFile.readText()
                if ("</queries>" in text && vendor !in text)
                    text = text.replace("</queries>", "<package android:name=\"$vendor\"/></queries>")
                if ("com.google.android.libraries.photos.api.mars" in text)
                    text = text.replace(
                        "com.google.android.libraries.photos.api.mars",
                        "$vendorGroup.android.apps.photos.api.mars",
                    )
                if (!vendor.contains("microg") && !vendor.startsWith("com.google"))
                    text = text.replace("com.google.android.c2dm", "${vendor.substringBeforeLast(".")}.c2dm")
                text = text.replace("android:authorities=\"$originalPackageName", "android:authorities=\"$resolvedPackageName")
                text = text.replace("$originalPackageName.permission.C2D_MESSAGE", "$resolvedPackageName.permission.C2D_MESSAGE")
                text = text.replace(
                    "$originalPackageName.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION",
                    "$resolvedPackageName.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION",
                )
                manifestFile.writeText(text)
            }
        },
    )

    execute {
        val vendor = gmsCoreVendorOption ?: DEFAULT_GMS_CORE_VENDOR
        val vendorGroup = gmsVendorGroup(vendor)
        val isRenaming = resolvedPackageName.isNotEmpty() && resolvedPackageName != originalPackageName

        val rewriteStrings = buildMap<String, String> {
            put("com.google", vendorGroup)
            put("com.google.android.gms", vendor)
            put("subscribedfeeds", "$vendorGroup.android.gsf.subscribedfeeds")
            (GMS_PERMISSIONS + GMS_ACTIONS + GMS_AUTHORITIES + GMS_CAPABILITIES).forEach { s ->
                if (s != "subscribedfeeds") put(s, s.replace("com.google", vendorGroup))
            }
        }

        fun String.prefixOrReplace(from: String, to: String): String =
            if (startsWith(from)) replace(from, to) else "$to.$this"

        fun transformContentUri(str: String): String? {
            if (!str.startsWith("content://")) return null
            return runCatching { URI.create(str) }.getOrNull()?.let { uri ->
                when (uri.authority) {
                    in GMS_AUTHORITIES -> when {
                        uri.authority == "subscribedfeeds" ->
                            str.replace("subscribedfeeds", "$vendorGroup.android.gsf.subscribedfeeds")
                        uri.authority.startsWith("com.google") -> str.replace("com.google", vendorGroup)
                        else -> str.replace(uri.authority, "$vendorGroup.${uri.authority}")
                    }
                    in APP_AUTHORITIES -> if (isRenaming && uri.authority.startsWith(originalPackageName)) {
                        str.replace(uri.authority, uri.authority.replace(originalPackageName, resolvedPackageName))
                    } else {
                        null
                    }
                    else -> null
                }
            }
        }

        fun transform(str: String): String? {
            rewriteStrings[str]?.let { return it }
            if (isRenaming) {
                if (str in APP_PERMISSIONS) return str.prefixOrReplace(originalPackageName, resolvedPackageName)
                if (str in APP_AUTHORITIES) return str.prefixOrReplace(originalPackageName, resolvedPackageName)
            }
            return transformContentUri(str)
        }

        getAllClassesWithStrings().forEach { classDef ->
            val hasMatch = classDef.methods.any { method ->
                method.implementation?.instructions?.any { instr ->
                    val s = ((instr as? Instruction21c)?.reference as? StringReference)?.string
                    s != null && transform(s) != null
                } == true
            }
            if (!hasMatch) return@forEach

            val mutableClass = mutableClassDefBy(classDef)
            for (mutableMethod in mutableClass.methods) {
                val impl = mutableMethod.implementation ?: continue
                val replacements = mutableListOf<Pair<Int, BuilderInstruction21c>>()
                impl.instructions.forEachIndexed { index, instr ->
                    val s = ((instr as? Instruction21c)?.reference as? StringReference)?.string
                        ?: return@forEachIndexed
                    val transformed = transform(s) ?: return@forEachIndexed
                    replacements += index to BuilderInstruction21c(
                        Opcode.CONST_STRING,
                        instr.registerA,
                        ImmutableStringReference(transformed),
                    )
                }
                replacements.forEach { (idx, replacement) ->
                    mutableMethod.replaceInstruction(idx, replacement)
                }
            }
        }

        activityClassSuffix = mainActivityName

        ServiceCheckFingerprint.methodOrNull?.addInstruction(0, "return-void")

        listOf(
            GooglePlayUtilityFingerprint,
            IsGooglePlayServicesAvailableFingerprint,
            IsGooglePlayServicesAvailableProguardFingerprint,
            IsGooglePlayServicesAvailableLightFingerprint,
            IsGooglePlayServicesAvailableObfuscatedFingerprint,
        ).forEach { fp ->
            fp.methodOrNull?.let { method ->
                method.addInstruction(0, "return v0")
                method.addInstruction(0, "const/4 v0, 0x0")
            }
        }

        SetIsSystemProviderRequiredFingerprint.matchAllOrNull()?.forEach { match ->
            val setIndex = match.instructionMatches.first().index
            val sysReqReg = match.method.getInstruction<Instruction35c>(setIndex).registerD
            match.method.addInstruction(setIndex, "const/4 v$sysReqReg, 0x0")
        }

        GmsCoreSupportFingerprint.methodOrNull?.apply {
            addInstruction(0, "return-object v0")
            addInstruction(0, "const-string v0, \"$vendorGroup\"")
            println("GmsCore extension: getGmsCoreVendorGroupId() patched -> \"$vendorGroup\"")
        } ?: println("GmsCore extension: getGmsCoreVendorGroupId() NOT FOUND — extension may not be merged.")

        OriginalPackageNameFingerprint.methodOrNull?.apply {
            addInstruction(0, "return-object v0")
            addInstruction(0, "const-string v0, \"$originalPackageName\"")
            println("GmsCore extension: getOriginalPackageName() patched -> \"$originalPackageName\"")
        } ?: println("GmsCore extension: getOriginalPackageName() NOT FOUND — extension may not be merged.")

        val onCreate = ActivityOnCreateFingerprint.methodOrNull
        if (onCreate != null) {
            onCreate.addInstruction(
                0,
                "invoke-static/range { p0 .. p0 }, $EXTENSION_CLASS->checkGmsCore(Landroid/content/Context;)V",
            )
            println("GmsCore extension: checkGmsCore() injected into Activity.onCreate().")
        } else {
            println("GmsCore extension: Activity.onCreate() NOT FOUND — checkGmsCore() not injected.")
        }
    }
}
