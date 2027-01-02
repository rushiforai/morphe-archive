/*
 * Copyright (C) 2026 Lokesh Sparrow
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package app.loki.patches.universal

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import org.w3c.dom.Element

/** Vendor id GmsCore uses where the app would otherwise name "com.google". */
private const val GMS_CORE_VENDOR = "app.morphe"

private const val GMS_CORE_PACKAGE = "$GMS_CORE_VENDOR.android.gms"

/** MicroG-RE 7 and older; only looked up, to tell its users that they need version 8. */
private const val OLD_GMS_CORE_PACKAGE = "app.revanced.android.gms"

/** Credential Manager's type for a Sign in with Google ID token. */
private const val GOOGLE_ID_TOKEN_TYPE = "com.google.android.libraries.identity.googleid.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL"

/** Google's availability checks: they compare the signature of the Play services package. */
private const val PLAY_SERVICES_UTIL = "Lcom/google/android/gms/common/GooglePlayServicesUtilLight;"

/**
 * Names that have to move from the Google packages to GmsCore's: every permission, intent action and
 * content provider authority of Google Play services that the app references. One entry per line, where a
 * line that starts at the left margin is the shared prefix (a package or a provider path) of the indented
 * lines under it.
 */
private fun gmsNames(namespace: String): Set<String> = buildSet {
    var prefix = ""
    for (raw in namespace.lineSequence()) {
        if (raw.isBlank()) continue
        val name = raw.trim()
        if (raw.startsWith(" ")) add("$prefix.$name") else prefix = name
    }
}

private val REPLACED_PERMISSIONS = gmsNames(
    """
com.google.android.c2dm.permission
    RECEIVE
    SEND
com.google.android.gms.auth.api.phone.permission
    SEND
com.google.android.gms.permission
    AD_ID
    AD_ID_NOTIFICATION
    CAR_FUEL
    CAR_INFORMATION
    CAR_MILEAGE
    CAR_SPEED
    CAR_VENDOR_EXTENSION
com.google.android.googleapps.permission
    GOOGLE_AUTH
com.google.android.googleapps.permission.GOOGLE_AUTH
    cp
    local
    mail
    writely
com.google.android.gtalkservice.permission
    GTALK_SERVICE
com.google.android.providers.gsf.permission
    READ_GSERVICES
    """.trimIndent()
)

private val REPLACED_ACTIONS = gmsNames(
    """
com.google.android.c2dm.intent
    RECEIVE
    REGISTER
    UNREGISTER
com.google.android.contextmanager.service.ContextManagerService
    START
com.google.android.gcm.intent
    SEND
com.google.android.gms.accounts
    ACCOUNT_SERVICE
com.google.android.gms.accountsettings
    ACCOUNT_PREFERENCES_SETTINGS
    MY_ACCOUNT
    PRIVACY_SETTINGS
    SECURITY_SETTINGS
com.google.android.gms.accountsettings.action
    BROWSE_SETTINGS
    VIEW_SETTINGS
com.google.android.gms.ads.gservice
    START
com.google.android.gms.ads.identifier.service
    EVENT_ATTESTATION
com.google.android.gms.ads.service
    CACHE
    CONSENT_LOOKUP
    HTTP
com.google.android.gms.analytics.service
    START
com.google.android.gms.appstate.service
    START
com.google.android.gms.appusage.service
    START
com.google.android.gms.asterism.service
    START
com.google.android.gms.audiomodem.service.AudioModemService
    START
com.google.android.gms.audit.service
    START
com.google.android.gms.auth.aang.events.services
    START
com.google.android.gms.auth.account.authapi
    START
com.google.android.gms.auth.account.authenticator.auto.service
    START
com.google.android.gms.auth.account.authenticator.chromeos
    START
com.google.android.gms.auth.account.authenticator.tv.service
    START
com.google.android.gms.auth.account.data.service
    START
com.google.android.gms.auth.account.workaccount
    START
com.google.android.gms.auth.api.credentials
    PICKER
com.google.android.gms.auth.api.credentials.service
    START
com.google.android.gms.auth.api.identity.service.authorization
    START
com.google.android.gms.auth.api.identity.service.credentialsaving
    START
com.google.android.gms.auth.api.identity.service.signin
    START
com.google.android.gms.auth.api.phone.service.InternalService
    START
com.google.android.gms.auth.api.phone.service.SmsRetrieverApiService
    START
com.google.android.gms.auth.api.signin.service
    START
com.google.android.gms.auth.be.appcert
    AppCertService
com.google.android.gms.auth.blockstore.service
    START
com.google.android.gms.auth.config.service
    START
com.google.android.gms.auth.cryptauth.cryptauthservice
    START
com.google.android.gms.auth
    GOOGLE_SIGN_IN
com.google.android.gms.auth.login
    LOGIN
com.google.android.gms.auth.proximity.devicesyncservice
    START
com.google.android.gms.auth.proximity.securechannelservice
    START
com.google.android.gms.auth.proximity
    START
com.google.android.gms.auth.service
    START
com.google.android.gms.backup
    ACTION_BACKUP_SETTINGS
    G1_BACKUP
    G1_RESTORE
    GMS_MODULE_RESTORE
com.google.android.gms.beacon.internal.IBleService
    START
com.google.android.gms.car.service
    START
com.google.android.gms.carrierauth.service
    START
com.google.android.gms.cast.firstparty
    START
com.google.android.gms.cast.remote_display.service
    START
com.google.android.gms.cast.service
    BIND_CAST_DEVICE_CONTROLLER_SERVICE
com.google.android.gms.cast_mirroring.service
    START
com.google.android.gms.checkin
    BIND_TO_SERVICE
com.google.android.gms.chromesync.service
    START
com.google.android.gms.clearcut.service
    START
com.google.android.gms.common.account
    CHOOSE_ACCOUNT
com.google.android.gms.common.download
    START
com.google.android.gms.common.service
    START
com.google.android.gms.common.telemetry.service
    START
com.google.android.gms.config
    START
com.google.android.gms.constellation.service
    START
com.google.android.gms.credential.manager.service.firstparty
    START
com.google.android.gms.deviceconnection.service
    START
com.google.android.gms.drive.ApiService
    RESET_AFTER_BOOT
    START
    STOP
com.google.android.gms.droidguard.service
    INIT
    PING
    START
com.google.android.gms.enterprise.loader.service
    START
com.google.android.gms.facs.cache.service
    START
com.google.android.gms.facs.internal.service
    START
com.google.android.gms.feedback.internal
    IFeedbackService
com.google.android.gms.fido.credentialstore.internal_service
    START
com.google.android.gms.fido.fido2.privileged
    START
com.google.android.gms.fido.fido2.regular
    START
com.google.android.gms.fido.fido2.zeroparty
    START
com.google.android.gms.fido.sourcedevice.service
    START
com.google.android.gms.fido.targetdevice.internal_service
    START
com.google.android.gms.fido.u2f.privileged
    START
com.google.android.gms.fido.u2f.thirdparty
    START
com.google.android.gms.fido.u2f.zeroparty
    START
com.google.android.gms.fitness
    BleApi
    ConfigApi
    GoalsApi
    HistoryApi
    InternalApi
    RecordingApi
    SensorsApi
    SessionsApi
com.google.android.gms.fitness.GoogleFitnessService
    START
com.google.android.gms.fonts.service
    START
com.google.android.gms.freighter.service
    START
com.google.android.gms.games.internal.connect.service
    START
com.google.android.gms.games
    PLAY_GAMES_UPGRADE
com.google.android.gms.games.service
    START
com.google.android.gms.gass
    START
com.google.android.gms.gmscompliance.service
    START
com.google.android.gms.googlehelp
    HELP
com.google.android.gms.googlehelp.service.GoogleHelpService
    START
com.google.android.gms.growth.service
    START
com.google.android.gms.herrevad.services.LightweightNetworkQualityAndroidService
    START
com.google.android.gms.icing
    INDEX_SERVICE
    LIGHTWEIGHT_INDEX_SERVICE
com.google.android.gms.identity.service
    BIND
com.google.android.gms.identitycredentials.service
    START
com.google.android.gms.inappreach.service
    START
com.google.android.gms.instantapps
    START
com.google.android.gms.kids.service
    START
com.google.android.gms.languageprofile.service
    START
com.google.android.gms.learning.internal.dynamitesupport
    START
com.google.android.gms.learning.intservice
    START
com.google.android.gms.learning.predictor
    START
com.google.android.gms.learning.trainer
    START
com.google.android.gms.learning.training.background
    START
com.google.android.gms.location.places
    GeoDataApi
    PlaceDetectionApi
    PlacesApi
com.google.android.gms.location.reporting.service
    START
com.google.android.gms.location.settings
    LOCATION_HISTORY
    LOCATION_REPORTING_SETTINGS
com.google.android.location.internal
    GoogleLocationManagerService
com.google.android.gms.locationsharing.api
    START
com.google.android.gms.locationsharingreporter.service
    START
com.google.android.gms.lockbox.service
    START
com.google.android.gms.matchstick.lighter.service
    START
com.google.android.gms.mdm.services.DeviceManagerApiService
    START
com.google.android.gms.mdisync.service
    START
com.google.android.gms.mdm.services
    START
com.google.android.gms.mdns.service
    START
com.google.android.gms.measurement
    START
com.google.android.gms.nearby.bootstrap.service.NearbyBootstrapService
    START
com.google.android.gms.nearby.connection.service
    START
com.google.android.gms.nearby.fastpair
    START
com.google.android.gms.nearby.messages.service.NearbyMessagesService
    START
com.google.android.gms.nearby.sharing.service.NearbySharingService
    START
com.google.android.gms.nearby.sharing
    START_SERVICE
com.google.android.gms.notifications.service
    START
com.google.android.gms.ocr.service.internal
    START
com.google.android.gms.ocr.service
    START
com.google.android.gms.oss.licenses.service
    START
com.google.android.gms.payse.service
    BIND
com.google.android.gms.people.contactssync.service
    START
com.google.android.gms.people.service
    START
com.google.android.gms.phenotype.service
    START
com.google.android.gms.photos.autobackup.service
    START
com.google.android.gms.playlog.service
    START
com.google.android.gms.plus.service.default
    INTENT
com.google.android.gms.plus.service.image
    INTENT
com.google.android.gms.plus.service.internal
    START
com.google.android.gms.plus.service
    START
com.google.android.gms.potokens.service
    START
com.google.android.gms.pseudonymous.service
    START
com.google.android.gms.rcs
    START
com.google.android.gms.reminders.service
    START
com.google.android.gms.romanesco
    MODULE_BACKUP_AGENT
com.google.android.gms.romanesco.service
    START
com.google.android.gms.safetynet.service
    START
com.google.android.gms.scheduler
    ACTION_PROXY_SCHEDULE
com.google.android.gms.search.service
    SEARCH_AUTH_START
com.google.android.gms.semanticlocation.service
    START_ODLH
com.google.android.gms.sesame.service
    BIND
com.google.android.gms.settings
    EXPOSURE_NOTIFICATION_SETTINGS
com.google.android.gms.setup.auth.SecondDeviceAuth
    START
com.google.android.gms.signin.service
    START
com.google.android.gms.smartdevice.d2d.SourceDeviceService
    START
com.google.android.gms.smartdevice.d2d.TargetDeviceService
    START
com.google.android.gms.smartdevice.directtransfer.SourceDirectTransferService
    START
com.google.android.gms.smartdevice.directtransfer.TargetDirectTransferService
    START
com.google.android.gms.smartdevice.postsetup.PostSetupService
    START
com.google.android.gms.smartdevice.setup.accounts.AccountsService
    START
com.google.android.gms.smartdevice.wifi
    START_WIFI_HELPER_SERVICE
com.google.android.gms.social.location.activity.service
    START
com.google.android.gms.speech.service
    START
com.google.android.gms.statementservice
    EXECUTE
com.google.android.gms.stats
    ACTION_UPLOAD_DROPBOX_ENTRIES
com.google.android.gms.tapandpay.service
    BIND
com.google.android.gms.telephonyspam.service
    START
com.google.android.gms.testsupport.service
    START
com.google.android.gms.thunderbird.service
    START
com.google.android.gms.trustagent.BridgeApi
    START
com.google.android.gms.trustagent.StateApi
    START
com.google.android.gms.trustagent.trustlet.trustletmanagerservice
    BIND
com.google.android.gms.trustlet.bluetooth.service
    BIND
com.google.android.gms.trustlet.connectionlessble.service
    BIND
com.google.android.gms.trustlet.face.service
    BIND
com.google.android.gms.trustlet.nfc.service
    BIND
com.google.android.gms.trustlet.onbody.service
    BIND
com.google.android.gms.trustlet.place.service
    BIND
com.google.android.gms.trustlet.voiceunlock.service
    BIND
com.google.android.gms.udc.service
    START
com.google.android.gms.update
    START_API_SERVICE
    START_SERVICE
    START_SINGLE_USER_API_SERVICE
    START_TV_API_SERVICE
com.google.android.gms.usagereporting.service
    START
com.google.android.gms.userlocation.service
    START
com.google.android.gms.vehicle.cabin.service
    START
com.google.android.gms.vehicle.climate.service
    START
com.google.android.gms.vehicle.info.service
    START
com.google.android.gms.wallet.firstparty
    ACTION_PURCHASE_MANAGER
com.google.android.gms.wallet.service
    BIND
com.google.android.gms.walletp2p.service.firstparty
    BIND
com.google.android.gms.walletp2p.service.zeroparty
    BIND
com.google.android.gms.wearable
    BIND
    BIND_LISTENER
    DATA_CHANGED
    MESSAGE_RECEIVED
    NODE_CHANGED
com.google.android.gsf.action
    GET_GLS
com.google.android.location.settings
    LOCATION_REPORTING_SETTINGS
com.google.android.mdd.service
    START
com.google.android.mdh.service.listener
    START
com.google.android.mdh.service
    START
com.google.android.mobstore.service
    START
com.google.iid
    TOKEN_REQUEST
com.google.android.gms.location.places.ui
    PICK_PLACE
    """.trimIndent()
)

private val REPLACED_AUTHORITIES = gmsNames(
    """
com.google.android.gms.auth
    accounts
com.google.android.gms
    chimera
    fonts
    phenotype
com.google.android.gsf
    gservices
    subscribedfeeds
com.google
    settings
    """.trimIndent()
)

/** Certificate SHA-1 of the unpatched app, handed from the manifest step to the bytecode step. */
private var originalSignatureSha1 = ""

/** Neither side of the redirect is a plain rename, so the manifest is patched separately from the dex. */
private val gmsCoreSupportResourcePatch = resourcePatch {
    dependsOn(recordOriginalAppPatch)

    val signatureOverride by stringOption(
        key = "signature",
        default = "",
        title = "Original signature (SHA-1)",
        description = "Leave empty to use the certificate the unpatched app was signed with.",
        required = false,
    )

    execute {
        val signature = signatureOverride?.takeIf { it.isNotBlank() } ?: OriginalApp.signatureSha1
        // Nothing to hand to microG without it; the patch then leaves the app as it is instead of failing.
        if (signature.isEmpty()) return@execute
        originalSignatureSha1 = signature
        val manifest = get("AndroidManifest.xml")
        manifest.writeText(manifest.readText().replace("com.google.android.c2dm", "$GMS_CORE_VENDOR.android.c2dm"))

        document("AndroidManifest.xml").use { document ->
            val application = document.getElementsByTagName("application").item(0) as Element
            fun metaData(name: String, value: String) = document.createElement("meta-data").also { entry ->
                entry.setAttribute("android:name", name)
                entry.setAttribute("android:value", value)
                application.appendChild(entry)
            }
            // GmsCore reads these to know which package and certificate it should present to Google.
            metaData("$GMS_CORE_PACKAGE.SPOOFED_PACKAGE_NAME", OriginalApp.packageName)
            metaData("$GMS_CORE_PACKAGE.SPOOFED_PACKAGE_SIGNATURE", signature)
            metaData("$GMS_CORE_VENDOR.MICROG_PACKAGE_NAME", GMS_CORE_PACKAGE)
            metaData("app.loki.menu.gmscore", "true")

            // Package visibility: without this entry Android 11+ hides GmsCore from the app.
            val queries = document.getElementsByTagName("queries").item(0) as? Element
                ?: document.createElement("queries").also { document.documentElement.insertBefore(it, application) }
            for (name in listOf(GMS_CORE_PACKAGE, OLD_GMS_CORE_PACKAGE)) {
                queries.appendChild(document.createElement("package").also { it.setAttribute("android:name", name) })
            }
        }
    }
}

/**
 * GmsCore support for one app, built the same way for every app that signs in with Google: Google sign-in and Drive
 * go to MicroG-RE instead of Google Play services, ML Kit stays on real Play services, and (when the app uses it)
 * Firebase push is registered with the app's original certificate so notifications arrive on a re-signed build.
 * Each app declares its own patch with this, named "GmsCore support (<App>)". LinkedIn and Truecaller keep their own
 * copies, which carry extra app-specific steps.
 */
internal fun appGmsCoreSupportPatch(
    name: String,
    description: String,
    compatibility: Compatibility,
    default: Boolean = false,
    /** Heading in Morphe Manager; only apps whose patches are grouped pass one. */
    category: String? = null,
    /** Steps only this app needs; they belong to this patch, never to a separate tick the user could remove. */
    extra: (BytecodePatchContext.() -> Unit)? = null,
) = bytecodePatch(
    name = name,
    description = description,
    default = default,
) {
    if (category != null) category(category)
    compatibleWith(compatibility)
    dependsOn(gmsCoreSupportResourcePatch)
    dependsOn(menuPatch)

    execute {
        val renamed = buildMap {
            put("com.google", GMS_CORE_VENDOR)
            put("com.google.android.gms", GMS_CORE_PACKAGE)
            for (name in REPLACED_PERMISSIONS + REPLACED_ACTIONS + REPLACED_AUTHORITIES) {
                put(name, name.replace("com.google", GMS_CORE_VENDOR))
            }
            // GmsCore's credential chooser only answers the Google ID token type under its own vendor name
            // ("Unsupported type" otherwise, issue #29); the app's library compares against the same constant.
            put(GOOGLE_ID_TOKEN_TYPE, GOOGLE_ID_TOKEN_TYPE.replace("com.google", GMS_CORE_VENDOR))
        }
        // Content URIs carry an authority followed by a path, so they are matched by prefix instead.
        fun gmsCoreName(string: String): String? {
            // ML Kit keeps its OCR engine on real Play services: Google loads it through the chimera
            // module loader, and microG has no ML Kit modules to answer with. Auth still goes to microG.
            if (string.contains("chimera") || string.contains("dynamite")) return null
            return renamed[string]
                ?: REPLACED_AUTHORITIES.firstOrNull { string.startsWith("content://$it") }?.let { authority ->
                    string.replace("content://$authority", "content://${authority.replace("com.google", GMS_CORE_VENDOR)}")
                }
        }

        // An app with no Google Play services strings has nothing to redirect: leave it untouched.
        if (replaceStrings(::gmsCoreName) == 0) return@execute

        // The patched app is signed with another key, so Google's signature checks on the Play services package
        // would fail. Report Play services as present and current instead; GmsCore answers the actual calls.
        val util = mutableClassOrNull(PLAY_SERVICES_UTIL)
        util?.methods?.forEach { method ->
            when (method.name) {
                "isGooglePlayServicesAvailable" -> method.addInstructions(
                    0,
                    """
                        const/4 v0, 0x0
                        return v0
                    """
                )
                "ensurePlayServicesAvailable" -> method.addInstructions(0, "return-void")
            }
        }
        // Google's own apps (Photos) ship the same check fully obfuscated, so it has no name to find. It is found by
        // what it reads instead, the way Morphe finds it for YouTube; without this the app sees GmsCore as invalid
        // Play services and refuses the account GmsCore holds.
        if (util == null) patchObfuscatedAvailabilityCheck()

        // GmsCore answers Google's device-certification question with "not compliant", and the app then hides itself
        // behind "This device isn't Play Protect certified". When the check cannot be answered Google's code already
        // continues, so a GmsCore answer is read the same way (Morphe's YouTube GmsCore fix, #2977, does likewise).
        ignoreComplianceVerdict()

        // Sign in with Google through Jetpack Credential Manager goes to Android's own Credential Manager on Android 14
        // and later, which asks the real Play services and never GmsCore; Google then refuses the re-signed app and
        // the account picker just closes (issue #29). The library's Play services path, the one it uses up to
        // Android 13, binds the renamed Google actions, so it reaches GmsCore: every Android version now takes it.
        usePlayServicesCredentialPath()
        readPlayServicesCredentialResponse()
        allowAccountChooser()

        // Push needs a Firebase installation first, and Google only issues one when the request names the
        // certificate the app's API key is bound to. The patched app is signed with another key, so the request is
        // refused (API_KEY_ANDROID_APP_BLOCKED), push registration then fails with FIS_AUTH_ERROR, and the app never
        // gets notifications. The header gets the original certificate, the same one GmsCore already presents.
        if (originalSignatureSha1.isNotEmpty()) spoofFirebaseCertificate(originalSignatureSha1.uppercase())

        extra?.invoke(this)
    }
}

/**
 * `isGooglePlayServicesAvailable(Context, int)` in an obfuscated app: the only (Context, int) -> int method that
 * reads both the "com.google.app.id" and "com.google.android.gms.version" manifest entries. It then checks that the
 * Play services package is signed by Google, which GmsCore is not. The answer is now SUCCESS, except for the Maps library when
 * GmsCore is missing: it would load its code from a package that is not there and crash the app.
 */
private fun BytecodePatchContext.patchObfuscatedAvailabilityCheck() {
    fun Method.isAvailabilityCheck(): Boolean {
        if (returnType != "I" || parameterTypes.map { it.toString() } != listOf("Landroid/content/Context;", "I")) {
            return false
        }
        val strings = implementation?.instructions?.mapNotNull { it.stringConstant() }?.toSet() ?: return false
        return "com.google.app.id" in strings && "com.google.android.gms.version" in strings
    }
    val holders = mutableListOf<ClassDef>()
    classDefForEach { classDef -> if (classDef.methods.any { it.isAvailabilityCheck() }) holders += classDef }
    holders.forEach { classDef ->
        mutableClassDefBy(classDef).methods.filter { it.isAvailabilityCheck() }.forEach { method ->
            // ChatGPT 1.2026.363 made this an instance method, where p0 is `this` and the arguments start at p1.
            val arguments = if (AccessFlags.STATIC.isSet(method.accessFlags)) "p0 .. p1" else "p1 .. p2"
            method.addInstructions(
                0,
                """
                    invoke-static/range { $arguments }, Lapp/loki/extension/MicroG;->status(Landroid/content/Context;I)I
                    move-result v0
                    return v0
                """,
            )
        }
    }
}

/**
 * Google's device-compliance verdict (`gmscompliance` client): a small value class whose toString names its states
 * ENFORCE / DO_NOT_ENFORCE / NOT_SET / UNKNOWN, with one no-argument boolean getter that is true for ENFORCE. That getter
 * now answers false, which is what the app already does when the check fails. Apps without the client are untouched.
 */
private fun BytecodePatchContext.ignoreComplianceVerdict() {
    fun ClassDef.isVerdict(): Boolean {
        val strings = methods.firstOrNull { it.name == "toString" && it.parameterTypes.isEmpty() }
            ?.implementation?.instructions?.mapNotNull { it.stringConstant() }?.toSet() ?: return false
        return "DO_NOT_ENFORCE" in strings && "ENFORCE" in strings && "NOT_SET" in strings
    }
    val holders = mutableListOf<ClassDef>()
    classDefForEach { classDef -> if (classDef.isVerdict()) holders += classDef }
    holders.forEach { classDef ->
        mutableClassDefBy(classDef).methods.filter {
            it.returnType == "Z" && it.parameterTypes.isEmpty() && !AccessFlags.STATIC.isSet(it.accessFlags) &&
                it.implementation != null
        }.forEach { method ->
            method.addInstructions(
                0,
                """
                    const/4 v0, 0x0
                    return v0
                """,
            )
        }
    }
}

/**
 * `androidx.credentials.CredentialProviderFactory.getBestAvailableProvider(boolean)` returns the provider the library
 * declares in its manifest (the Play services one) on every Android version, as it already does up to Android 13.
 * Apps without the library, or a build where the names are obfuscated, are left as they are.
 */
private fun BytecodePatchContext.usePlayServicesCredentialPath() {
    val factory = mutableClassOrNull("Landroidx/credentials/CredentialProviderFactory;") ?: return
    val manifestProvider = factory.methods.firstOrNull {
        it.name in setOf("tryCreateClosedSourceProviderFromManifest", "tryCreatePreUOemProvider") &&
            it.parameterTypes.isEmpty() && it.returnType == "Landroidx/credentials/CredentialProvider;"
    } ?: return
    val best = factory.methods.firstOrNull {
        it.name == "getBestAvailableProvider" && it.parameterTypes.map { p -> p.toString() } == listOf("Z") &&
            it.implementation != null
    } ?: return
    val implementation = best.implementation!!
    if (implementation.registerCount - 2 < 1) return // needs one local register besides this and the boolean
    val invoke = if (AccessFlags.PRIVATE.isSet(manifestProvider.accessFlags)) "invoke-direct" else "invoke-virtual"
    best.addInstructions(
        0,
        """
            $invoke {p0}, Landroidx/credentials/CredentialProviderFactory;->${manifestProvider.name}()Landroidx/credentials/CredentialProvider;
            move-result-object v0
            return-object v0
        """,
    )
}

/**
 * The library reads the provider's answer by Android version: on 14+ it expects the framework's GetCredentialResponse,
 * but GmsCore answers the way its Play services path does on Android 13 and older (a Bundle), so the ID token Google
 * issued was dropped with a ClassCastException (issue #29). `PendingIntentHandler.Companion`'s readers of that answer
 * now always take the Android 13 branch (its Api23Impl), which is what the Play services path is written against.
 */
private fun BytecodePatchContext.readPlayServicesCredentialResponse() {
    val companion = mutableClassOrNull("Landroidx/credentials/provider/PendingIntentHandler\$Companion;") ?: return
    companion.methods.filter {
        it.name in setOf("retrieveGetCredentialResponse", "retrieveGetCredentialException") &&
            it.parameterTypes.map { p -> p.toString() } == listOf("Landroid/content/Intent;") && it.implementation != null
    }.forEach { method ->
        val implementation = method.implementation!!
        if (implementation.registerCount - 2 < 1) return@forEach
        // The Android 13 reader: `sget-object <holder>` then `invoke-virtual <holder>->extract...(Intent)`, where the
        // holder is Api23Impl's INSTANCE or its Companion depending on the library version.
        val instructions = implementation.instructions.toList()
        val call = instructions.indexOfFirst {
            val ref = (it as? ReferenceInstruction)?.reference as? MethodReference
            ref != null && ref.definingClass.contains("PendingIntentHandler\$Api23Impl") && ref.name.startsWith("extract")
        }
        if (call < 0) return@forEach
        val legacy = (instructions[call] as ReferenceInstruction).reference as MethodReference
        val holder = instructions.subList(0, call).lastOrNull {
            it.opcode == Opcode.SGET_OBJECT &&
                ((it as ReferenceInstruction).reference as FieldReference).type == legacy.definingClass
        }?.let { (it as ReferenceInstruction).reference as FieldReference } ?: return@forEach
        val params = legacy.parameterTypes.joinToString("")
        method.addInstructions(
            0,
            """
                sget-object v0, ${holder.definingClass}->${holder.name}:${holder.type}
                invoke-virtual {v0, p1}, ${legacy.definingClass}->${legacy.name}($params)${legacy.returnType}
                move-result-object v0
                return-object v0
            """,
        )
    }
}

/**
 * The library's Play services screens open the account chooser with `startIntentSenderForResult(..., null)`. On Android
 * 14 and newer that null means "do not let the other app open a screen": Play services is exempt, GmsCore is not, and
 * Android blocked its chooser (BAL_BLOCK), so the sign-in button did nothing. The call now goes through [GmsSignIn],
 * which allows it. The registers stay the same, as the activity simply becomes the first argument.
 */
internal fun BytecodePatchContext.allowAccountChooser() {
    fun Instruction.opensChooser(): Boolean {
        val target = (this as? ReferenceInstruction)?.reference as? MethodReference ?: return false
        return this is RegisterRangeInstruction && registerCount == 8 && target.name == "startIntentSenderForResult" &&
            target.definingClass == "Landroid/app/Activity;"
    }
    val holders = mutableListOf<ClassDef>()
    classDefForEach { classDef ->
        if (classDef.type.startsWith("Landroidx/credentials/playservices/") &&
            classDef.methods.any { it.implementation?.instructions?.any { code -> code.opensChooser() } == true }
        ) holders += classDef
    }
    holders.forEach { classDef ->
        mutableClassDefBy(classDef).methods.forEach { method ->
            val code = method.implementation?.instructions?.toList() ?: return@forEach
            code.forEachIndexed { index, instruction ->
                if (!instruction.opensChooser()) return@forEachIndexed
                val first = (instruction as RegisterRangeInstruction).startRegister
                method.replaceInstruction(
                    index,
                    "invoke-static/range {v$first .. v${first + 7}}, Lapp/loki/extension/GmsSignIn;->startForResult(" +
                        "Landroid/app/Activity;Landroid/content/IntentSender;ILandroid/content/Intent;III" +
                        "Landroid/os/Bundle;)V",
                )
            }
        }
    }
}

/** The mutable class with [type], or null when the app does not contain it. */
private fun BytecodePatchContext.mutableClassOrNull(type: String): MutableClass? {
    var found: MutableClass? = null
    classDefForEach { if (it.type == type) found = mutableClassDefBy(it) }
    return found
}

/** Rewrites every string constant [rename] knows; returns how many were rewritten. */
internal fun BytecodePatchContext.replaceStrings(rename: (String) -> String?): Int {
    val holders = mutableListOf<ClassDef>()
    classDefForEach { classDef ->
        // The module loader talks to the Play services package by name; leaving it alone keeps ML Kit
        // (which loads its OCR engine through it) on real Play services instead of microG.
        if (classDef.type.startsWith("Lcom/google/android/gms/dynamite/")) return@classDefForEach
        val holds = classDef.methods.any { method ->
            method.implementation?.instructions?.any { it.stringConstant()?.let(rename) != null } == true
        }
        if (holds) holders += classDef
    }
    var rewritten = 0
    holders.forEach { classDef ->
        mutableClassDefBy(classDef).methods.forEach { method ->
            val code = method.implementation?.instructions?.toList() ?: return@forEach
            // Backwards: jumbo strings that grow must not shift the indexes still to visit.
            code.indices.reversed().forEach { index ->
                val instruction = code[index]
                val new = instruction.stringConstant()?.let(rename) ?: return@forEach
                val register = (instruction as OneRegisterInstruction).registerA
                val opcode = if (instruction.opcode == Opcode.CONST_STRING_JUMBO) "const-string/jumbo" else "const-string"
                method.replaceInstruction(index, "$opcode v$register, \"$new\"")
                rewritten++
            }
        }
    }
    return rewritten
}

/** The string this instruction loads, if it is a string constant. */
private fun Instruction.stringConstant(): String? =
    if (opcode != Opcode.CONST_STRING && opcode != Opcode.CONST_STRING_JUMBO) null
    else ((this as ReferenceInstruction).reference as StringReference).string

/**
 * Sets the value of every "X-Android-Cert" request header to [sha1]. Firebase names the header with a string
 * constant and passes it straight to URLConnection, so the value register is found from that call, whatever the
 * obfuscated class around it is called.
 */
private fun BytecodePatchContext.spoofFirebaseCertificate(sha1: String) {
    val holders = mutableListOf<ClassDef>()
    classDefForEach { classDef ->
        if (classDef.methods.any { method ->
                method.implementation?.instructions?.any { it.stringConstant() == "X-Android-Cert" } == true
            }) holders += classDef
    }
    holders.forEach { classDef ->
        mutableClassDefBy(classDef).methods.forEach { method ->
            val code = method.implementation?.instructions?.toList() ?: return@forEach
            code.indices.reversed().forEach { index ->
                if (code[index].stringConstant() != "X-Android-Cert") return@forEach
                val name = (code[index] as OneRegisterInstruction).registerA
                val call = (index + 1 until minOf(index + 6, code.size)).firstOrNull { at ->
                    val instruction = code[at]
                    val target = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                    instruction is FiveRegisterInstruction && instruction.registerCount == 3 &&
                        instruction.registerD == name &&
                        target?.definingClass == "Ljava/net/URLConnection;" &&
                        target.name.endsWith("RequestProperty")
                } ?: return@forEach
                val value = (code[call] as FiveRegisterInstruction).registerE
                method.addInstructions(call, "const-string ${method.registerName(value)}, \"$sha1\"")
            }
        }
    }
}

/**
 * The smali name of [register]: the first `registerCount - parameters` registers are `v`, the parameters after
 * them are `p`. Writing `v18` for what the assembler calls `p2` is invalid, and the value being replaced above
 * can be either.
 */
private fun Method.registerName(register: Int): String {
    val implementation = implementation ?: return "v$register"
    val parameters = parameterTypes.size + if (AccessFlags.STATIC.isSet(accessFlags)) 0 else 1
    val locals = implementation.registerCount - parameters
    return if (register < locals) "v$register" else "p${register - locals}"
}
