/*
 * Adapted from HushPinterest's GmsCoreSupportPatch.kt, itself forked from MorpheApp/morphe-patches
 * at e72fe6e and ReVanced's revanced-patches at 724e6d6 (GPL-3.0). Modified for HushMessenger
 * (Messenger), 2026. See NOTICE.
 */
package app.hushmessenger.patches.misc

import app.hushmessenger.patches.MessengerTarget
import app.hushmessenger.patches.coexist.validateVersionCode
import app.hushmessenger.patches.controls.hookId
import app.hushmessenger.patches.controls.invokeArgs
import app.hushmessenger.patches.controls.jumpTargets
import app.hushmessenger.patches.controls.settingsExtension
import app.hushmessenger.patches.controls.writesRegister
import app.hushmessenger.patches.isExtension
import app.hushmessenger.patches.messengerClasses
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.Option
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.encodedValue.MutableStringEncodedValue
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction31c
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.value.StringEncodedValue
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference
import org.w3c.dom.Document
import org.w3c.dom.Element

internal const val GMS_CORE_PATCH = "GmsCore support"

/** microG-RE's package, which stands in for Google Play services. */
internal const val GMS_CORE_PACKAGE = "app.revanced.android.gms"

/** The vendor prefix microG-RE answers to wherever Play services would answer to com.google. */
internal const val GMS_CORE_VENDOR = "app.revanced"

/**
 * Morphe MicroG's vendor. MicroG-RE was renamed Morphe MicroG for 8.0 (2026-12-24, #423), under app.morphe.android.gms,
 * and installs beside microG-RE instead of updating it. It answers to app.morphe wherever microG-RE answers to app.revanced.
 * The MicroG option starts on it since 8.0.0 and morphe-patches 2.8.0 went stable (2026-12-25).
 */
internal const val MORPHE_MICROG_VENDOR = "app.morphe"

/** GmsCore support's option naming the MicroG on the phone. Morphe's own patches call this the vendor group id. */
internal const val GMS_CORE_VENDOR_OPTION = "gmsCoreVendorGroupId"

/** Each MicroG the option offers, by the name Manager shows, and the vendor its names take. */
internal val GMS_CORE_VENDORS = mapOf(
    "microG-RE (MicroG 7 and older)" to GMS_CORE_VENDOR,
    "Morphe MicroG (8.0 and newer)" to MORPHE_MICROG_VENDOR,
)

/** The MicroG package and Cloud Messaging prefix under [vendor]. */
internal fun gmsCorePackage(vendor: String) = "$vendor.android.gms"
private fun gmsCoreC2dm(vendor: String) = "$vendor.android.c2dm."

/** The application meta-data [SPOOFED_SIGNATURE_METADATA] names, under [vendor]. */
internal fun spoofedSignatureMetadata(vendor: String) = "${gmsCorePackage(vendor)}.SPOOFED_PACKAGE_SIGNATURE"

private const val GOOGLE_VENDOR = "com.google"
internal const val PLAY_SERVICES = "com.google.android.gms"

/** Cloud Messaging's manifest names, which MicroG takes under its own vendor ([gmsCoreC2dm]). */
internal const val GOOGLE_C2DM = "com.google.android.c2dm."

/**
 * The application meta-data microG-RE reads for the certificate its Google API checks use in place of the app's own.
 * Its cloud messaging registration (7.2.2) still sends the real one, and Google answers with a token all the same.
 */
internal const val SPOOFED_SIGNATURE_METADATA = "app.revanced.android.gms.SPOOFED_PACKAGE_SIGNATURE"

/**
 * SHA-1 of Messenger's original certificate (CN=Facebook Corporation, O=Facebook Mobile), the first in its signing
 * lineage. The 586 build is signed with it below Android 13 and with Meta's rotated key from Android 13 on, and
 * Android's GET_SIGNATURES answers the first certificate of a rotated lineage, so it's the one Google has always seen.
 */
internal const val MESSENGER_CERTIFICATE_SHA1 = "8a3c4b262d721acd49a4bf97d5213199c86fa2b9"

private const val CONTEXT = "Landroid/content/Context;"
private const val INTENT = "Landroid/content/Intent;"
private const val CREDENTIAL_MANAGER = "Landroid/credentials/CredentialManager;"

/** The extension's answer to the availability check: success while microG-RE is installed, missing without it. */
internal const val GMS_CORE_AVAILABILITY = "Lapp/hushmessenger/extension/GmsCore;->availability(${CONTEXT})I"

/** The extension's answer for the framework provider: true while microG-RE is installed, so the provider steps aside. */
internal const val GMS_CORE_SIGNS_IN_THROUGH_MICROG = "Lapp/hushmessenger/extension/GmsCore;->signsInThroughMicroG()Z"

/** The extension's answer for Messenger's push receiver: true while this build's MicroG owns the send permission. */
internal const val GMS_CORE_TRUSTS_PUSH = "Lapp/hushmessenger/extension/GmsCore;->trustsPush(${CONTEXT})Z"

/**
 * Messenger's own receiver for Cloud Messaging pushes, a manifest component, so its name stays. Before handing a push on
 * to the Firebase receiver it extends, it checks the app owning the send permission is signed with one of Google's two
 * certificates, which MicroG never is.
 */
internal const val TRUSTED_PUSH_RECEIVER = "Lcom/facebook/push/fcm/TrustedFirebaseInstanceIdReceiver;"

/** The extension's stand-in for Firebase's put of the app version it saves with a push token. */
internal const val GMS_CORE_PUT_TOKEN_VERSION =
    "Lapp/hushmessenger/extension/GmsCore;->putTokenVersion(Lorg/json/JSONObject;Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;"

/** The extension's stand-in for Firebase's appVersion.equals(saved) on a cached push token. */
internal const val GMS_CORE_TOKEN_VERSION_CURRENT =
    "Lapp/hushmessenger/extension/GmsCore;->pushTokenVersionCurrent(Ljava/lang/String;Ljava/lang/String;)Z"

private const val STRING = "Ljava/lang/String;"
private const val JSON_OBJECT = "Lorg/json/JSONObject;"
private const val TOKEN_VERSION_KEY = "appVersion"

/** The extension's mark that GmsCore support is in. The patch makes it answer true, which holds where the manifest stayed stock (Root Mount). */
internal const val GMS_CORE_BUNDLED = "Lapp/hushmessenger/extension/GmsCore;->bundled()Z"

/** The extension's mark naming the MicroG vendor it was patched for. It answers microG-RE's until the patch picks another. */
internal const val GMS_CORE_VENDOR_MARK = "Lapp/hushmessenger/extension/GmsCore;->vendor()Ljava/lang/String;"

/** Play services permissions microG-RE defines under its own vendor. Morphe's list. */
internal val GMS_PERMISSIONS = setOf(
    "com.google.android.c2dm.permission.RECEIVE",
    "com.google.android.c2dm.permission.SEND",
    "com.google.android.gms.auth.api.phone.permission.SEND",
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
    "com.google.android.gtalkservice.permission.GTALK_SERVICE",
    "com.google.android.providers.gsf.permission.READ_GSERVICES",
)

/**
 * Play services intent actions microG-RE serves only under its own vendor. Morphe's list, and the last four, which
 * microG-RE 7.2.2 declares only as app.revanced actions: Credential Manager's identity credentials, App set ID, the SMS
 * retriever and ads.
 */
internal val GMS_ACTIONS = setOf(
    "com.google.android.c2dm.intent.RECEIVE",
    "com.google.android.c2dm.intent.REGISTER",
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
    "com.google.android.gms.location.reporting.service.START",
    "com.google.android.gms.location.settings.LOCATION_HISTORY",
    "com.google.android.gms.location.settings.LOCATION_REPORTING_SETTINGS",
    "com.google.android.location.internal.GoogleLocationManagerService",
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
    "com.google.android.gms.wallet.firstparty.ACTION_PURCHASE_MANAGER",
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
    "com.google.iid.TOKEN_REQUEST",
    "com.google.android.gms.location.places.ui.PICK_PLACE",
    "com.google.android.gms.identitycredentials.service.START",
    "com.google.android.gms.appset.service.START",
    "com.google.android.gms.auth.api.phone.service.SmsRetrieverApiService.START",
    "com.google.android.gms.ads.service.START",
)

/** Play services content provider authorities microG-RE serves under its own vendor. Morphe's list. */
internal val GMS_AUTHORITIES = setOf(
    "com.google.android.gms.auth.accounts",
    "com.google.android.gms.chimera",
    "com.google.android.gms.fonts",
    "com.google.android.gms.phenotype",
    "com.google.android.gsf.gservices",
    "com.google.android.gsf.subscribedfeeds",
    "com.google.settings",
)

/** Each exact text the reroute rewrites, and what it becomes, for each MicroG vendor. */
private val GMS_CORE_TEXTS: Map<String, Map<String, String>> = GMS_CORE_VENDORS.values.associateWith { vendor ->
    buildMap {
        put(GOOGLE_VENDOR, vendor)
        put(PLAY_SERVICES, gmsCorePackage(vendor))
        for (text in GMS_PERMISSIONS + GMS_ACTIONS + GMS_AUTHORITIES) put(text, vendor + text.removePrefix(GOOGLE_VENDOR))
    }
}

/**
 * Texts Messenger has to name for the reroute to mean anything: Play services itself and the two ways its Cloud
 * Messaging token is asked for, the old c2dm registration and the Instance ID token request. A build missing one has
 * moved on, so the patch refuses rather than half reroute it.
 */
internal val GMS_CORE_REQUIRED_TEXTS = listOf(PLAY_SERVICES, "com.google.android.c2dm.intent.REGISTER", "com.google.iid.TOKEN_REQUEST")

/**
 * What [text] becomes under the MicroG of [vendor], or null when it stays. An exact name from the lists, or a content://
 * address whose authority is one of [GMS_AUTHORITIES], followed by nothing or a path.
 */
internal fun gmsCoreText(text: String, vendor: String = GMS_CORE_VENDOR): String? {
    GMS_CORE_TEXTS.getValue(vendor)[text]?.let { return it }
    if (!text.startsWith("content://")) return null
    val rest = text.removePrefix("content://")
    val authority = GMS_AUTHORITIES.firstOrNull { rest == it || rest.startsWith("$it/") } ?: return null
    return "content://" + vendor + authority.removePrefix(GOOGLE_VENDOR) + rest.removePrefix(authority)
}

/** One const-string to rewrite: its method, its index, and the text it gets. */
internal data class GmsCoreText(val method: Method, val index: Int, val text: String)

/** One static String field whose value gets rewritten: its class, its name, and the text it gets. */
internal data class GmsCoreField(val type: String, val name: String, val text: String)

/** One invoke-virtual of Firebase's push token cache, and the registers the extension's stand-in takes in its place. */
internal data class GmsCoreTokenCall(val method: Method, val index: Int, val registers: List<Int>)

/**
 * Where Messenger's push receiver ([TRUSTED_PUSH_RECEIVER]) checks the sender's certificate: its onReceive, the index of
 * its one load of a List field (Google's certificates), and the index of its one call on to the receiver it extends,
 * which delivers the push.
 */
internal data class GmsCorePushTrust(val method: Method, val certificates: Int, val deliver: Int)

/** Everything the patch edits, found before any edit. */
internal data class GmsCorePlan(
    val availability: Method,
    val frameworkProvider: Method,
    val texts: List<GmsCoreText>,
    val fields: List<GmsCoreField>,
    /** Firebase's put of the app version saved with a push token: the JSONObject, key and version registers. */
    val tokenSave: GmsCoreTokenCall,
    /** Firebase's checks of a cached token's app version: Messenger's version, then the saved one. */
    val tokenChecks: List<GmsCoreTokenCall>,
    /** Messenger's push receiver's certificate check, which drops every push MicroG delivers unless the extension answers first. */
    val pushTrust: GmsCorePushTrust,
    /** The MicroG vendor every text was rewritten for. */
    val vendor: String = GMS_CORE_VENDOR,
)

/**
 * Finds the edits in [classes], refusing when any of them isn't where 586 has it (the push receiver's, 591):
 *
 * - Play services' availability check, the one method taking a Context and the minimum version that reads the
 *   version metadata ("MetadataValueReader") and Play services' package. It answers success while microG-RE is
 *   installed, so the library stops asking whether Google's own Play services is installed and signed by Google, and
 *   Play services' "missing" without it. A constant success sent androidx's sign-in helper on to ask the package
 *   manager for microG-RE's version, which Hushfacebook saw close the signed-out login screen.
 * - androidx Credential Manager's framework provider, the one class holding Android's CredentialManager. On Android 14
 *   and later androidx prefers it, and Android hands Google's requests to Google's own Play services whatever the app
 *   asks for, so while microG-RE is installed it answers unavailable and androidx falls back to the Play services
 *   provider the reroute points at microG-RE. Without microG-RE it answers for itself: the Play services provider is
 *   missing there too, and answering unavailable left androidx with no credential provider at all.
 * - Every const-string outside HushMessenger's own classes that [gmsCoreText] rewrites for [vendor], and every static
 *   String field value it rewrites.
 * - Firebase Instance ID's push token cache, which keeps a token until Messenger's version changes or it's a week old.
 *   A token works only with the MicroG install that gave it out, and patching again for the other MicroG keeps the
 *   version, so the version saved with a token and the one it's compared with carry MicroG's install time (#423,
 *   upstream morphe-patches #7036). The load (the one method naming "Failed to parse token: " and "appVersion")
 *   returns the token class, whose (String, String, long) constructor keeps the version in the field its second String
 *   goes to; every String.equals fed by a read of that field is a check, and the save is the JSONObject.put right after
 *   const-string "appVersion" in the method naming "Failed to encode token: ".
 * - Messenger's push receiver's certificate check ([pushTrust]). Its owner check passes once Play services' package is
 *   rewritten, but it then compares the owner's certificate with Google's two, and MicroG's never matches, so every
 *   push MicroG delivered was logged as "Dropping FCM broadcast" and went nowhere.
 */
internal fun planGmsCore(classes: Iterable<ClassDef>, vendor: String = GMS_CORE_VENDOR): GmsCorePlan {
    val availability = mutableListOf<Method>()
    val providers = mutableListOf<Method>()
    val texts = mutableListOf<GmsCoreText>()
    val fields = mutableListOf<GmsCoreField>()
    val tokenLoads = mutableListOf<Method>()
    val tokenSaves = mutableListOf<GmsCoreTokenCall>()
    val versionFields = mutableMapOf<String, String>()
    val fieldEquals = mutableListOf<Pair<String, GmsCoreTokenCall>>()
    val receivers = mutableListOf<Method>()
    for (owner in classes) {
        if (owner.isExtension()) continue
        for (field in owner.staticFields) {
            val text = (field.initialValue as? StringEncodedValue)?.value ?: continue
            gmsCoreText(text, vendor)?.let { fields += GmsCoreField(owner.type, field.name, it) }
        }
        val holdsCredentialManager = owner.fields.any { it.type == CREDENTIAL_MANAGER && !AccessFlags.STATIC.isSet(it.accessFlags) }
        for (method in owner.methods) {
            val body = method.implementation?.instructions?.toList() ?: continue
            val strings = mutableSetOf<String>()
            body.forEachIndexed { index, instruction ->
                if (instruction.opcode == Opcode.INVOKE_VIRTUAL) fieldEquals(method, body, index)?.let { fieldEquals += it }
                val text = ((instruction as? ReferenceInstruction)?.reference as? StringReference)?.string ?: return@forEachIndexed
                strings += text
                if (instruction.opcode != Opcode.CONST_STRING && instruction.opcode != Opcode.CONST_STRING_JUMBO) return@forEachIndexed
                gmsCoreText(text, vendor)?.let { texts += GmsCoreText(method, index, it) }
            }
            if (method.returnType == "I" && method.parameterTypes.map(CharSequence::toString) == listOf(CONTEXT, "I") &&
                "MetadataValueReader" in strings && "This should never happen." in strings && PLAY_SERVICES in strings
            ) availability += method
            if (holdsCredentialManager && method.name == "isAvailableOnDevice" && method.returnType == "Z" &&
                method.parameterTypes.isEmpty() && !AccessFlags.STATIC.isSet(method.accessFlags)
            ) providers += method
            if (owner.type == TRUSTED_PUSH_RECEIVER && method.name == "onReceive" && method.returnType == "V" &&
                method.parameterTypes.map(CharSequence::toString) == listOf(CONTEXT, INTENT)
            ) receivers += method
            if (TOKEN_VERSION_KEY in strings) {
                if ("Failed to parse token: " in strings) tokenLoads += method
                if ("Failed to encode token: " in strings) tokenSaves += tokenVersionPuts(method, body)
            }
            if (method.name == "<init>" && method.parameterTypes.map(CharSequence::toString) == listOf(STRING, STRING, "J")) {
                // this, two Strings and a long fill the last five registers, so the second String is three from the end.
                val second = method.implementation!!.registerCount - 3
                body.singleOrNull { it.opcode == Opcode.IPUT_OBJECT && (it as TwoRegisterInstruction).registerA == second }
                    ?.let { versionFields[owner.type] = ((it as ReferenceInstruction).reference as FieldReference).name }
            }
        }
    }
    shape(availability.size == 1, "Play services' availability check has ${availability.size} matches")
    shape(providers.size == 1, "Credential Manager's framework provider has ${providers.size} matches")
    // Its only parameter is this, so any register past it is a local the answer can borrow on entry.
    shape(providers.single().implementation!!.registerCount > 1, "Credential Manager's framework provider has no local register")
    val rewritten = texts.map { text -> text.method.texts()[text.index] }.toSet()
    GMS_CORE_REQUIRED_TEXTS.firstOrNull { it !in rewritten }?.let { shape(false, "Messenger no longer names $it") }
    shape(tokenLoads.size == 1, "Firebase's push token load has ${tokenLoads.size} matches")
    val token = tokenLoads.single().returnType
    val version = versionFields[token] ?: throw PatchException("$GMS_CORE_PATCH: Firebase's push token $token keeps no app version. Nothing was changed.")
    val tokenChecks = fieldEquals.filter { it.first == "$token->$version" }.map { it.second }
    shape(tokenChecks.isNotEmpty(), "Firebase's push token check has no match")
    shape(tokenSaves.size == 1, "Firebase's push token save has ${tokenSaves.size} matches")
    shape(receivers.size == 1, "Messenger's push receiver has ${receivers.size} matches")
    return GmsCorePlan(availability.single(), providers.single(), texts, fields, tokenSaves.single(), tokenChecks,
        pushTrust(receivers.single()), vendor)
}

/**
 * Finds where [receiver], Messenger's push receiver, compares the sender's certificate with Google's, refusing unless
 * it's the shape 591 has: one load of a List field (the certificates) before one call on to the onReceive it extends.
 * The extension's answer goes in right before that load, so nothing may branch onto it. It reads the Context from p1,
 * so nothing before it may write that register, and a yes skips straight to the call, so nothing between the two may
 * write a register the call passes on.
 */
private fun pushTrust(receiver: Method): GmsCorePushTrust {
    val implementation = receiver.implementation!!
    val code = implementation.instructions.toList()
    val certificates = code.indices.filter { code[it].opcode == Opcode.SGET_OBJECT &&
        ((code[it] as ReferenceInstruction).reference as FieldReference).type == "Ljava/util/List;" }
    val delivers = code.indices.filter { (code[it].opcode == Opcode.INVOKE_SUPER || code[it].opcode == Opcode.INVOKE_SUPER_RANGE) &&
        ((code[it] as ReferenceInstruction).reference as MethodReference).name == "onReceive" }
    shape(certificates.size == 1 && delivers.size == 1 && certificates.single() < delivers.single(),
        "Messenger's push receiver no longer checks certificates the way 591 does")
    val at = certificates.single()
    val deliver = delivers.single()
    shape(at !in receiver.jumpTargets(), "something in Messenger's push receiver branches onto its certificate check")
    // this, a Context and an Intent fill the last three registers, so the Context is two from the end.
    val context = implementation.registerCount - 2
    shape(code.take(at).none { it.writesRegister(context) },
        "Messenger's push receiver reuses its Context register before the certificate check")
    val passed = code[deliver].invokeArgs()
    shape(code.subList(at, deliver).none { instruction -> passed.any { instruction.writesRegister(it) } },
        "Messenger's push receiver changes what it passes on after its certificate load")
    return GmsCorePushTrust(receiver, at, deliver)
}

/**
 * The String.equals at [index] when the instruction before it reads a String field into one of its two registers: the
 * field ("class->name") and the call with Messenger's register first and the field's second, whichever way round the
 * original compares them.
 */
private fun fieldEquals(method: Method, body: List<Instruction>, index: Int): Pair<String, GmsCoreTokenCall>? {
    val call = (body[index] as ReferenceInstruction).reference as? MethodReference ?: return null
    if (call.name != "equals" || call.definingClass != STRING) return null
    val read = body.getOrNull(index - 1)?.takeIf { it.opcode == Opcode.IGET_OBJECT } ?: return null
    val field = (read as ReferenceInstruction).reference as FieldReference
    if (field.type != STRING) return null
    val saved = (read as TwoRegisterInstruction).registerA
    val args = body[index].invokeArgs()
    val app = args.singleOrNull { it != saved }?.takeIf { saved in args } ?: return null
    return "${field.definingClass}->${field.name}" to GmsCoreTokenCall(method, index, listOf(app, saved))
}

/** Every JSONObject.put(String, Object) right after const-string "appVersion" in [body], with that string as its key. */
private fun tokenVersionPuts(method: Method, body: List<Instruction>): List<GmsCoreTokenCall> = body.indices.drop(1).mapNotNull { index ->
    val key = body[index - 1]
    val put = body[index]
    if (key.opcode != Opcode.CONST_STRING && key.opcode != Opcode.CONST_STRING_JUMBO) return@mapNotNull null
    if (((key as ReferenceInstruction).reference as StringReference).string != TOKEN_VERSION_KEY) return@mapNotNull null
    val call = (put as? ReferenceInstruction)?.reference as? MethodReference
    if (put.opcode != Opcode.INVOKE_VIRTUAL || call?.definingClass != JSON_OBJECT || call.name != "put" ||
        call.parameterTypes.map(CharSequence::toString) != listOf(STRING, "Ljava/lang/Object;")) return@mapNotNull null
    val args = put.invokeArgs()
    if (args.getOrNull(1) != (key as OneRegisterInstruction).registerA) return@mapNotNull null
    GmsCoreTokenCall(method, index, args)
}

private fun planGmsCore(vendor: String) = planGmsCore(messengerClasses(), vendor)

/**
 * Rewrites every planned text and field, then answers the two checks and the push receiver's certificate check. Texts
 * go first: they keep every index.
 */
internal fun applyGmsCore(plan: GmsCorePlan) {
    for ((type, sites) in plan.texts.groupBy { it.method.definingClass }) {
        val owner = mutableClassDefBy(type)
        for (site in sites) {
            val method = owner.methods.single { it.same(site.method) }
            val original = method.implementation!!.instructions[site.index]
            val register = (original as OneRegisterInstruction).registerA
            val reference = ImmutableStringReference(site.text)
            method.replaceInstruction(site.index, when (original.opcode) {
                Opcode.CONST_STRING -> BuilderInstruction21c(Opcode.CONST_STRING, register, reference)
                else -> BuilderInstruction31c(Opcode.CONST_STRING_JUMBO, register, reference)
            })
        }
    }
    for ((type, held) in plan.fields.groupBy { it.type }) {
        val owner = mutableClassDefBy(type)
        for (field in held) (owner.staticFields.single { it.name == field.name }.initialValue as MutableStringEncodedValue).value = field.text
    }
    // Same size and registers as the invoke-virtual each replaces, so no index or register moves.
    plan.tokenSave.callExtension(GMS_CORE_PUT_TOKEN_VERSION)
    for (check in plan.tokenChecks) check.callExtension(GMS_CORE_TOKEN_VERSION_CURRENT)
    mutableClassDefBy(plan.availability.definingClass).methods.single { it.same(plan.availability) }.answerFromMicroG()
    mutableClassDefBy(plan.frameworkProvider.definingClass).methods.single { it.same(plan.frameworkProvider) }.stepAsideForMicroG()
    val trust = plan.pushTrust
    mutableClassDefBy(trust.method.definingClass).methods.single { it.same(trust.method) }.trustMicroGPushes(trust)
    val gmsCore = mutableClassDefBy(GMS_CORE_BUNDLED.substringBefore("->"))
    gmsCore.methods.single { it.hookId() == GMS_CORE_BUNDLED }.markGmsCoreBundled()
    // The extension answers microG-RE's vendor as built, so only another MicroG rewrites it.
    if (plan.vendor != GMS_CORE_VENDOR) {
        (gmsCore.methods.singleOrNull { it.hookId() == GMS_CORE_VENDOR_MARK }
            ?: throw PatchException("GmsCore support: the extension has no MicroG mark")).markGmsCoreVendor(plan.vendor)
    }
}

private fun GmsCoreTokenCall.callExtension(target: String) {
    val owner = mutableClassDefBy(method.definingClass)
    val edited = owner.methods.single { it.same(method) }
    if (edited.implementation!!.instructions[index].opcode != Opcode.INVOKE_VIRTUAL) {
        throw PatchException("$GMS_CORE_PATCH: Firebase's push token call moved before it was edited")
    }
    edited.replaceInstruction(index, "invoke-static {${registers.joinToString { "v$it" }}}, $target")
}

/** The extension's `return "app.revanced"` mark answers [vendor], so its checks and Copy setup look for that MicroG. */
internal fun MutableMethod.markGmsCoreVendor(vendor: String) {
    val instructions = implementation?.instructions?.toList().orEmpty()
    val constant = instructions.getOrNull(0)
    val register = (constant as? OneRegisterInstruction)?.registerA
    if (hookId() != GMS_CORE_VENDOR_MARK || instructions.size != 2 || constant?.opcode != Opcode.CONST_STRING ||
        ((constant as ReferenceInstruction).reference as? StringReference)?.string != GMS_CORE_VENDOR ||
        instructions[1].opcode != Opcode.RETURN_OBJECT || register != (instructions[1] as? OneRegisterInstruction)?.registerA) {
        throw PatchException("GmsCore support: the extension's MicroG mark differs from this patch version")
    }
    replaceInstruction(0, BuilderInstruction21c(Opcode.CONST_STRING, register!!, ImmutableStringReference(vendor)))
}

/** The extension's `return false` mark answers true, so its settings know GmsCore support is in. */
internal fun MutableMethod.markGmsCoreBundled() {
    val instructions = implementation?.instructions?.toList().orEmpty()
    val constant = instructions.getOrNull(0) as? OneRegisterInstruction
    if (hookId() != GMS_CORE_BUNDLED || instructions.size != 2 || instructions[0].opcode != Opcode.CONST_4 ||
        instructions[1].opcode != Opcode.RETURN || constant == null ||
        constant.registerA != (instructions[1] as? OneRegisterInstruction)?.registerA) {
        throw PatchException("GmsCore support: the extension's GmsCore mark differs from this patch version")
    }
    replaceInstruction(0, "const/4 v${constant.registerA}, 0x1")
}

/** The availability check answers whatever the extension says about microG-RE, in the Context register it's handed. */
internal fun MutableMethod.answerFromMicroG() {
    val context = if (AccessFlags.STATIC.isSet(accessFlags)) "p0" else "p1"
    addInstructions(0, """
        invoke-static/range {$context .. $context}, $GMS_CORE_AVAILABILITY
        move-result $context
        return $context
    """)
}

/**
 * The framework provider answers false while microG-RE is installed, so androidx uses microG-RE's provider, and
 * otherwise runs its own body. v0 is a local the plan checked for, unread before its first write.
 */
internal fun MutableMethod.stepAsideForMicroG() = addInstructionsWithLabels(0, """
    invoke-static {}, $GMS_CORE_SIGNS_IN_THROUGH_MICROG
    move-result v0
    if-eqz v0, :framework
    const/4 v0, 0x0
    return v0
""", ExternalLabel("framework", getInstruction(0)))

/**
 * Messenger's push receiver asks the extension right before comparing the sender's certificate with Google's, with the
 * Context from p1. True while this build's MicroG owns the send permission, and the push goes straight on to the
 * receiver it extends; otherwise Messenger's own check runs. The load's register is written next anyway, so it holds
 * the answer.
 */
internal fun MutableMethod.trustMicroGPushes(trust: GmsCorePushTrust) {
    val code = implementation!!.instructions
    if (code[trust.certificates].opcode != Opcode.SGET_OBJECT ||
        code[trust.deliver].opcode.let { it != Opcode.INVOKE_SUPER && it != Opcode.INVOKE_SUPER_RANGE }) {
        throw PatchException("$GMS_CORE_PATCH: Messenger's push receiver moved before it was edited")
    }
    val answer = (code[trust.certificates] as OneRegisterInstruction).registerA
    addInstructionsWithLabels(trust.certificates, """
        invoke-static/range {p1 .. p1}, $GMS_CORE_TRUSTS_PUSH
        move-result v$answer
        if-nez v$answer, :deliver
    """, ExternalLabel("deliver", getInstruction(trust.deliver)))
}

/**
 * Sends Cloud Messaging's manifest names to microG-RE: the receive permission Messenger asks for, the send permission
 * its Firebase receiver demands of a sender, and the receive action that receiver listens for. microG-RE's package
 * joins the first query block, which a manifest without one gets, so Messenger can see it on Android 11 and later, and
 * the application names Messenger's original certificate for microG-RE to show Google. Everything is checked before
 * the first edit: a manifest that doesn't ask for the receive permission, or already names microG-RE or a spoofed
 * certificate, refuses unchanged.
 */
internal fun rerouteManifestToGmsCore(document: Document, vendor: String = GMS_CORE_VENDOR) {
    val manifest = document.documentElement
    val elements = mutableListOf<Element>()
    fun walk(element: Element) {
        elements += element
        val children = element.childNodes
        for (index in 0 until children.length) (children.item(index) as? Element)?.let(::walk)
    }
    walk(manifest)
    val attributes = elements.flatMap { element -> (0 until element.attributes.length).map { element.attributes.item(it) } }
    val requested = elements.any { it.tagName == "uses-permission" &&
        it.getAttribute("android:name") == "com.google.android.c2dm.permission.RECEIVE" }
    if (!requested) throw PatchException("$GMS_CORE_PATCH: AndroidManifest.xml doesn't ask for Cloud Messaging's receive permission")
    val named = GMS_CORE_VENDORS.values.flatMap { listOf(gmsCorePackage(it), spoofedSignatureMetadata(it)) }.toSet()
    attributes.firstOrNull { attribute ->
        GMS_CORE_VENDORS.values.any { attribute.nodeValue.startsWith(gmsCoreC2dm(it)) } ||
            (attribute.nodeName == "android:name" && attribute.nodeValue in named)
    }?.let { throw PatchException("$GMS_CORE_PATCH: AndroidManifest.xml already names ${it.nodeValue}") }
    val application = elements.firstOrNull { it.tagName == "application" && it.parentNode === manifest }
        ?: throw PatchException("$GMS_CORE_PATCH: AndroidManifest.xml has no application element")

    attributes.filter { it.nodeValue.startsWith(GOOGLE_C2DM) }.forEach { it.nodeValue = gmsCoreC2dm(vendor) + it.nodeValue.removePrefix(GOOGLE_C2DM) }
    val queries = elements.firstOrNull { it.tagName == "queries" && it.parentNode === manifest }
        ?: document.createElement("queries").also { manifest.insertBefore(it, application) }
    queries.appendChild(document.createElement("package").apply { setAttribute("android:name", gmsCorePackage(vendor)) })
    application.appendChild(document.createElement("meta-data").apply {
        setAttribute("android:name", spoofedSignatureMetadata(vendor))
        setAttribute("android:value", MESSENGER_CERTIFICATE_SHA1)
    })
}

/**
 * What the preflight planned, until GmsCore support applies it. Only the manifest reroute runs between the two, since
 * the patcher runs a patch's dependencies in order right before it, and that edits no class. Cleared once applied, and
 * at the end of every run, as it holds Messenger's methods.
 */
internal var plannedGmsCore: GmsCorePlan? = null

/**
 * GmsCore support's MicroG option. Its preflight and manifest patches run before it and read the choice here; the
 * patch sets this when it's built, which is before any patch runs.
 */
private lateinit var gmsCoreVendorOption: Option<String>

/** The MicroG vendor the option picked, refusing one it doesn't offer. */
private fun chosenGmsCoreVendor(): String = gmsCoreVendorOption.value.let { vendor ->
    vendor?.takeIf { it in GMS_CORE_VENDORS.values }
        ?: throw PatchException("$GMS_CORE_PATCH: $vendor isn't a MicroG this patch knows. Pick ${GMS_CORE_VENDORS.values.joinToString(" or ")}")
}

/** Checks every bytecode edit first, so nothing refuses after the manifest changed. */
internal val gmsCorePreflightPatch = patch(description = "Check GmsCore support's bytecode edits before the manifest changes") {
    execute {
        validateVersionCode(packageMetadata.versionCode)
        plannedGmsCore = planGmsCore(chosenGmsCoreVendor())
    }
    finalize { plannedGmsCore = null }
}

internal val gmsCoreManifestPatch = patch(description = "Point Messenger's manifest at MicroG") {
    dependsOn(gmsCorePreflightPatch)
    execute {
        val vendor = chosenGmsCoreVendor()
        document("AndroidManifest.xml").use { rerouteManifestToGmsCore(it, vendor) }
    }
}

@Suppress("unused")
val gmsCoreSupportPatch = patch(
    name = GMS_CORE_PATCH,
    description = "Gets Messenger's push notifications through microG-RE or Morphe MicroG instead of Google Play services. It also gives MicroG the signature of Meta's own Messenger for the Google services that check one. Only for phones with MicroG installed, since Messenger stops asking Google Play services. Install MicroG before you open the patched app, and pick which one under MicroG. Pick it in Morphe Manager's Expert mode. Works as soon as you patch it in, with no switch.",
    default = false,
) {
    category("Fixes")
    compatibleWith(MessengerTarget.COMPATIBILITY)
    // The checks call GmsCore, which comes with the extension, and read the Context its settings provider stores.
    dependsOn(settingsExtension, gmsCoreManifestPatch)

    gmsCoreVendorOption = stringOption(
        key = GMS_CORE_VENDOR_OPTION,
        default = MORPHE_MICROG_VENDOR,
        values = GMS_CORE_VENDORS,
        title = "MicroG",
        description = "Which MicroG the phone has. Morphe MicroG (app.morphe.android.gms) is 8.0 and newer, and what MicroG's download page gives now. microG-RE (app.revanced.android.gms) is MicroG 7 and older. Morphe MicroG installs beside microG-RE instead of updating it. Patch again if you move from one to the other.",
        required = true,
    ) { it in GMS_CORE_VENDORS.values }

    execute {
        // The preflight's plan, found right before the manifest reroute, which is all that ran since.
        val plan = plannedGmsCore ?: planGmsCore(chosenGmsCoreVendor())
        plannedGmsCore = null
        applyGmsCore(plan)
    }
}

private fun Method.texts(): List<String?> = implementation?.instructions?.map {
    ((it as? ReferenceInstruction)?.reference as? StringReference)?.string
}.orEmpty()

private fun Method.same(other: Method) = definingClass == other.definingClass && name == other.name &&
    returnType == other.returnType && parameterTypes.map(CharSequence::toString) == other.parameterTypes.map(CharSequence::toString)

private fun shape(valid: Boolean, reason: String) {
    if (!valid) throw PatchException("$GMS_CORE_PATCH: $reason. Nothing was changed.")
}
