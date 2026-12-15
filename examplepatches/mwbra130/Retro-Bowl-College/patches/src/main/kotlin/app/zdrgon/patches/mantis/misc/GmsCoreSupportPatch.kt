package app.zdrgon.patches.mantis.misc

import app.morphe.patcher.extensions.InstructionExtensions.instructionsOrNull
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.AvailabilityResolver
import app.morphe.patcher.patch.InstallerType
import app.morphe.patcher.patch.PatchAvailability
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.zdrgon.patches.mantis.shared.Constants.COMPATIBILITY_MANTIS
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import java.util.logging.Logger
import org.w3c.dom.Element
import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction

private const val PACKAGE_NAME = "app.mantispro.gamepad"
private const val GMS_PACKAGE = "app.revanced.android.gms"
private const val VENDOR = "app.revanced"
private const val SPOOFED_SIGNATURE = "670cc5f5e2860ea1bb3df75b1d422390b703be9e"

private val PERMISSIONS = setOf(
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

private val ACTIONS = setOf(
    "com.google.android.c2dm.intent.RECEIVE",
    "com.google.android.c2dm.intent.REGISTER",
    "com.google.android.c2dm.intent.UNREGISTER",
    "com.google.android.contextmanager.service.ContextManagerService.START",
    "com.google.android.gcm.intent.SEND",
    "com.google.android.gms.accounts.ACCOUNT_SERVICE",
    "com.google.android.gms.accountsettings.ACCOUNT_PREFERENCES_SETTINGS",
    "com.google.android.gms.accountsettings.MY_ACCOUNT",
    "com.google.android.gms.accountsettings.PRIVACY_SETTINGS",
    "com.google.android.gms.accountsettings.SECURITY_SETTINGS",
    "com.google.android.gms.accountsettings.action.BROWSE_SETTINGS",
    "com.google.android.gms.accountsettings.action.VIEW_SETTINGS",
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
    "com.google.android.gms.auth.GOOGLE_SIGN_IN",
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
    "com.google.android.gms.auth.login.LOGIN",
    "com.google.android.gms.auth.proximity.START",
    "com.google.android.gms.auth.proximity.devicesyncservice.START",
    "com.google.android.gms.auth.proximity.securechannelservice.START",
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
    "com.google.android.gms.games.PLAY_GAMES_UPGRADE",
    "com.google.android.gms.games.internal.connect.service.START",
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
    "com.google.android.gms.identitycredentials.service.START",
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
    "com.google.android.gms.nearby.sharing.START_SERVICE",
    "com.google.android.gms.nearby.sharing.service.NearbySharingService.START",
    "com.google.android.gms.notifications.service.START",
    "com.google.android.gms.ocr.service.START",
    "com.google.android.gms.ocr.service.internal.START",
    "com.google.android.gms.oss.licenses.service.START",
    "com.google.android.gms.payse.service.BIND",
    "com.google.android.gms.people.contactssync.service.START",
    "com.google.android.gms.people.service.START",
    "com.google.android.gms.phenotype.service.START",
    "com.google.android.gms.photos.autobackup.service.START",
    "com.google.android.gms.playlog.service.START",
    "com.google.android.gms.plus.service.START",
    "com.google.android.gms.plus.service.default.INTENT",
    "com.google.android.gms.plus.service.image.INTENT",
    "com.google.android.gms.plus.service.internal.START",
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
    "com.google.android.location.internal.GoogleLocationManagerService",
    "com.google.android.location.settings.LOCATION_REPORTING_SETTINGS",
    "com.google.android.mdd.service.START",
    "com.google.android.mdh.service.START",
    "com.google.android.mdh.service.listener.START",
    "com.google.android.mobstore.service.START",
    "com.google.iid.TOKEN_REQUEST",
)

private val AUTHORITIES = setOf(
    "com.google.android.gms.auth.accounts",
    "com.google.android.gms.chimera",
    "com.google.android.gms.fonts",
    "com.google.android.gms.phenotype",
    "com.google.android.gsf.gservices",
    "com.google.android.gsf.subscribedfeeds",
    "com.google.settings",
)

private const val DELEGATE_CLASS = "Lio/flutter/plugins/googlesignin/GoogleSignInPlugin\$Delegate;"

private object DelegateGetCredentialFingerprint : Fingerprint(
    definingClass = DELEGATE_CLASS,
    name = "getCredential",
    returnType = "V",
    parameters = listOf(
        "Lio/flutter/plugins/googlesignin/GetCredentialRequestParams;",
        "Lkotlin/jvm/functions/Function1;",
    ),
)

private object CredentialProviderFactoryFingerprint : Fingerprint(
    definingClass = "Landroidx/credentials/CredentialProviderFactory;",
    name = "getBestAvailableProvider",
    returnType = "Landroidx/credentials/CredentialProvider;",
    parameters = listOf("Z"),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
)

private object PlayServicesGetCredentialFingerprint : Fingerprint(
    definingClass = "Landroidx/credentials/playservices/CredentialProviderPlayServicesImpl;",
    name = "onGetCredential",
    returnType = "V",
    parameters = listOf(
        "Landroid/content/Context;",
        "Landroidx/credentials/GetCredentialRequest;",
        "Landroid/os/CancellationSignal;",
        "Ljava/util/concurrent/Executor;",
        "Landroidx/credentials/CredentialManagerCallback;",
    ),
)

private object PlayServicesCreateCredentialFingerprint : Fingerprint(
    definingClass = "Landroidx/credentials/playservices/CredentialProviderPlayServicesImpl;",
    name = "onCreateCredential",
    returnType = "V",
    parameters = listOf(
        "Landroid/content/Context;",
        "Landroidx/credentials/CreateCredentialRequest;",
        "Landroid/os/CancellationSignal;",
        "Ljava/util/concurrent/Executor;",
        "Landroidx/credentials/CredentialManagerCallback;",
    ),
)

private object PlayServicesClearCredentialFingerprint : Fingerprint(
    definingClass = "Landroidx/credentials/playservices/CredentialProviderPlayServicesImpl;",
    name = "onClearCredential",
    returnType = "V",
    parameters = listOf(
        "Landroidx/credentials/ClearCredentialStateRequest;",
        "Landroid/os/CancellationSignal;",
        "Ljava/util/concurrent/Executor;",
        "Landroidx/credentials/CredentialManagerCallback;",
    ),
)

private object PlayServicesAvailabilityFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/gms/common/GooglePlayServicesUtilLight;",
    name = "isGooglePlayServicesAvailable",
    returnType = "I",
    parameters = listOf("Landroid/content/Context;", "I"),
)

private object ApiAvailabilityFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/gms/common/GoogleApiAvailabilityLight;",
    name = "isGooglePlayServicesAvailable",
    returnType = "I",
    parameters = listOf("Landroid/content/Context;", "I"),
)

private object EnsurePlayServicesFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/gms/common/GooglePlayServicesUtilLight;",
    name = "ensurePlayServicesAvailable",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "I"),
)

private object SignatureVerifierFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/gms/common/GoogleSignatureVerifier;",
    returnType = "Z",
    parameters = listOf("Landroid/content/pm/PackageInfo;", "Z"),
)

@Suppress("unused")
val gmsCoreSupportPatch = bytecodePatch(
    name = "GmsCore support",
    description = "Signs in with Google through MicroG-RE instead of Google Play services, so Google sign-in works in this patched build. MicroG-RE must be installed first. Push notifications and other Google services also go through MicroG-RE while this patch is on.",
    default = true
) {
    compatibleWith(COMPATIBILITY_MANTIS)
    extendWith("extensions/extension.mpe")
    availability(AvailabilityResolver { installer, _ ->
        if (installer == InstallerType.MOUNT) PatchAvailability.UNAVAILABLE else PatchAvailability.ENABLED
    })
    dependsOn(
        resourcePatch(
            name = "GmsCore support (manifest)",
            description = "Manifest half of GmsCore support.",
            default = true
        ) {
            compatibleWith(COMPATIBILITY_MANTIS)
            execute {
                document("AndroidManifest.xml").use { doc ->
                    val manifest = doc.documentElement
                        ?: throw PatchException("mantis GmsCore support: manifest has no root element.")
                    var retargeted = 0
                    val all = doc.getElementsByTagName("*")
                    for (i in 0 until all.length) {
                        val element = all.item(i) as Element
                        val attrs = element.attributes
                        for (j in 0 until attrs.length) {
                            val attr = attrs.item(j)
                            if (attr.nodeValue.contains("com.google.android.c2dm")) {
                                attr.nodeValue = attr.nodeValue.replace("com.google.android.c2dm", "$VENDOR.android.c2dm")
                                retargeted++
                            }
                        }
                    }
                    val applications = doc.getElementsByTagName("application")
                    if (applications.length != 1) throw PatchException("mantis GmsCore support: expected one application element.")
                    val application = applications.item(0) as Element
                    fun addMetaData(name: String, value: String) {
                        val meta = doc.createElement("meta-data")
                        meta.setAttribute("android:name", name)
                        meta.setAttribute("android:value", value)
                        application.appendChild(meta)
                    }
                    addMetaData("$GMS_PACKAGE.SPOOFED_PACKAGE_NAME", PACKAGE_NAME)
                    addMetaData("$GMS_PACKAGE.SPOOFED_PACKAGE_SIGNATURE", SPOOFED_SIGNATURE)
                    addMetaData("app.revanced.MICROG_PACKAGE_NAME", GMS_PACKAGE)
                    addMetaData("$GMS_PACKAGE.MICROG_PACKAGE_NAME", GMS_PACKAGE)
                    var queries = doc.getElementsByTagName("queries").let {
                        if (it.length > 0) it.item(0) as Element else null
                    }
                    if (queries == null) {
                        queries = doc.createElement("queries")
                        manifest.appendChild(queries)
                    }
                    val existing = queries.getElementsByTagName("package")
                    val visible = (0 until existing.length).any {
                        (existing.item(it) as Element).getAttribute("android:name") == GMS_PACKAGE
                    }
                    if (!visible) {
                        val queryPackage = doc.createElement("package")
                        queryPackage.setAttribute("android:name", GMS_PACKAGE)
                        queries.appendChild(queryPackage)
                    }
                    Logger.getLogger("GmsCoreSupport").info("mantis GmsCore support: $retargeted c2dm attribute(s) retargeted.")
                }
            }
        }
    )
    execute {
        DelegateGetCredentialFingerprint.method.addInstructions(
            0,
            """
                invoke-virtual { p0 }, ${DELEGATE_CLASS}->getActivity()Landroid/app/Activity;
                move-result-object v0
                invoke-virtual { p1 }, Lio/flutter/plugins/googlesignin/GetCredentialRequestParams;->getServerClientId()Ljava/lang/String;
                move-result-object v1
                if-nez v1, :has_client_id
                invoke-virtual { p0 }, ${DELEGATE_CLASS}->getGoogleServicesJsonServerClientId()Ljava/lang/String;
                move-result-object v1
                :has_client_id
                invoke-static { v0, v1, p2 }, Lapp/template/extension/mantis/GmsCoreSignIn;->getCredential(Landroid/app/Activity;Ljava/lang/String;Ljava/lang/Object;)V
                return-void
            """,
        )
        PlayServicesAvailabilityFingerprint.method.addInstructions(0, "const/4 v0, 0x0\nreturn v0")
        ApiAvailabilityFingerprint.method.addInstructions(0, "const/4 v0, 0x0\nreturn v0")
        EnsurePlayServicesFingerprint.method.addInstructions(0, "return-void")
        SignatureVerifierFingerprint.method.addInstructions(0, "const/4 v0, 0x1\nreturn v0")
        CredentialProviderFactoryFingerprint.method.apply {
            val instructions = implementation!!.instructions.toList()
            fun check(index: Int, literal: Int, register: Int, opcode: Opcode) {
                val insn = instructions[index]
                if (insn.opcode != Opcode.CONST_16 ||
                    (insn as NarrowLiteralInstruction).narrowLiteral != literal ||
                    (insn as OneRegisterInstruction).registerA != register ||
                    instructions[index + 1].opcode != opcode
                ) throw PatchException("mantis GmsCore support: credential provider shape changed.")
            }
            if (instructions.size != 31) throw PatchException("mantis GmsCore support: credential provider shape changed.")
            check(10, 34, 1, Opcode.IF_LT)
            check(21, 33, 0, Opcode.IF_GT)
            replaceInstruction(21, "const/16 v0, 99")
            replaceInstruction(10, "const/16 v1, 99")
        }

        for (fingerprint in listOf(
            PlayServicesGetCredentialFingerprint,
            PlayServicesCreateCredentialFingerprint,
            PlayServicesClearCredentialFingerprint,
        )) {
            fingerprint.method.apply {
                val instructions = implementation!!.instructions.toList()
                val index = instructions.indexOfFirst {
                    it.opcode == Opcode.CONST &&
                        (it as? WideLiteralInstruction)?.wideLiteral == 252400000L
                }
                if (index < 0) throw PatchException("mantis GmsCore support: identity credentials version check not found.")
                val register = (instructions[index] as OneRegisterInstruction).registerA
                replaceInstruction(index + 2, "nop")
                replaceInstruction(index + 1, "nop")
                replaceInstruction(index, "const/4 v$register, 0x0")
            }
        }

        val replacements = mutableMapOf<String, String>()
        replacements["com.google"] = VENDOR
        replacements["com.google.android.gms"] = "$VENDOR.android.gms"
        for (s in PERMISSIONS + ACTIONS + AUTHORITIES) replacements[s] = s.replace("com.google", VENDOR)

        fun replacementFor(value: String): String? {
            replacements[value]?.let { return it }
            for (authority in AUTHORITIES) {
                val prefix = "content://$authority"
                if (value == prefix || value.startsWith("$prefix/")) {
                    return "content://" + authority.replace("com.google", VENDOR) + value.removePrefix(prefix)
                }
            }
            return null
        }
        var rewritten = 0
        classDefForEach { classDef ->
            val hasTarget = classDef.methods.any { method ->
                method.instructionsOrNull?.any { insn ->
                    val ref = (insn as? ReferenceInstruction)?.reference as? StringReference
                    ref != null && replacementFor(ref.string) != null
                } == true
            }
            if (!hasTarget) return@classDefForEach
            mutableClassDefBy(classDef).methods.forEach { method ->
                val insns = method.instructionsOrNull?.toList() ?: return@forEach
                insns.forEachIndexed { index, insn ->
                    if (insn.opcode != Opcode.CONST_STRING && insn.opcode != Opcode.CONST_STRING_JUMBO) return@forEachIndexed
                    val ref = (insn as? ReferenceInstruction)?.reference as? StringReference ?: return@forEachIndexed
                    val newValue = replacementFor(ref.string) ?: return@forEachIndexed
                    val register = (insn as OneRegisterInstruction).registerA
                    val opcode = if (insn.opcode == Opcode.CONST_STRING) "const-string" else "const-string/jumbo"
                    method.replaceInstruction(index, "$opcode v$register, \"$newValue\"")
                    rewritten++
                }
            }
        }
        if (rewritten == 0) throw PatchException("mantis GmsCore support: no Google services strings were rewritten.")
        Logger.getLogger("GmsCoreSupport").info("mantis GmsCore support: rewrote $rewritten Google services string(s).")
    }
}
