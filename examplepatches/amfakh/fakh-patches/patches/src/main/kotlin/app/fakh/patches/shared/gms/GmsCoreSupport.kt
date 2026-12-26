/*
 * Portions copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches
 *
 * The lists of GmsCore permissions, intent actions and content provider authorities, and the approach of
 * redirecting them, come from Morphe's GmsCore support patch (GPLv3):
 * https://github.com/MorpheApp/morphe-patches/blob/main/patches/src/main/kotlin/app/morphe/patches/shared/misc/gms/GmsCoreSupportPatch.kt
 */

package app.fakh.patches.shared.gms

import app.fakh.patches.shared.gms.GmsCoreStrings.ACTIONS
import app.fakh.patches.shared.gms.GmsCoreStrings.AUTHORITIES
import app.fakh.patches.shared.gms.GmsCoreStrings.PERMISSIONS
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.patch.PatchBuilder
import app.morphe.patcher.patch.Option
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import org.w3c.dom.Element

/** Selects the GmsCore provider for this app. */
fun PatchBuilder<*>.gmsCoreProviderOption() = stringOption(
    key = "gmsCoreProvider",
    default = "Morphe",
    title = "GmsCore provider",
    description = "Use Morphe for MicroG 8.0 or ReVanced for the legacy app.revanced.android.gms package.",
    required = true,
) { it == "Morphe" || it == "ReVanced" }

/** Returns the vendor prefix used in manifest entries and service bindings. */
private val Option<String>.vendor: String
    get() = if (value == "ReVanced") "app.revanced" else "app.morphe"

/**
 * Points the app at GmsCore and declares the package [packageName] and the signing certificate SHA-1 [signature]
 * that GmsCore presents to Google in place of the patched app's. The package is the one given, not the manifest's, so
 * an app whose package another patch renames still signs in as the original.
 */
fun gmsCoreSupportResourcePatch(packageName: String, signature: String, provider: Option<String>) =
    gmsCoreSupportResourcePatch(provider) { packageName to signature }

/**
 * Same as above for a patch that targets several apps: the package and certificate are picked by the package the
 * manifest declares.
 */
fun gmsCoreSupportResourcePatch(signatures: Map<String, String>, provider: Option<String>) = gmsCoreSupportResourcePatch(provider) { packageName ->
    packageName to (signatures[packageName] ?: throw PatchException("No certificate known for $packageName"))
}

/** [spoof] maps the package the manifest declares to the package and certificate GmsCore presents. */
private fun gmsCoreSupportResourcePatch(provider: Option<String>, spoof: (String) -> Pair<String, String>) = patch {
    execute {
        val gmsCoreVendor = provider.vendor
        val manifest = resourceFile("AndroidManifest.xml")
        manifest.writeText(manifest.readText().replace("com.google.android.c2dm", "$gmsCoreVendor.android.c2dm"))

        document("AndroidManifest.xml").use { document ->
            val root = document.documentElement
            val manifestPackage = root.getAttribute("package")
            val (packageName, signature) = spoof(manifestPackage)
            val application = document.getElementsByTagName("application").item(0) as Element
            fun Element.add(tag: String, vararg attributes: Pair<String, String>) {
                appendChild(document.createElement(tag).also { child ->
                    attributes.forEach { (name, value) -> child.setAttribute(name, value) }
                })
            }
            application.add(
                "meta-data",
                "android:name" to "$gmsCoreVendor.android.gms.SPOOFED_PACKAGE_NAME",
                "android:value" to packageName,
            )
            application.add(
                "meta-data",
                "android:name" to "$gmsCoreVendor.android.gms.SPOOFED_PACKAGE_SIGNATURE",
                "android:value" to signature,
            )
            application.add(
                "meta-data",
                "android:name" to "app.revanced.MICROG_PACKAGE_NAME",
                "android:value" to "$gmsCoreVendor.android.gms",
            )
            application.add(
                "provider",
                "android:name" to "app.fakh.extension.shared.GmsCoreInitProvider",
                "android:authorities" to "$manifestPackage.fakh.gmscore.init",
                "android:exported" to "false",
            )
            // Android 11+ hides packages the app doesn't declare.
            val queries = document.getElementsByTagName("queries").item(0) as? Element
                ?: document.createElement("queries").also { root.insertBefore(it, application) }
            queries.add("package", "android:name" to "$gmsCoreVendor.android.gms")
        }
    }
}

/**
 * Play services version from which Credential Manager uses the Identity Credentials API, which GmsCore doesn't
 * implement (androidx.credentials' PRE_U_MIN_GMS_APK_VERSION).
 */
private const val GMS_CORE_MAX_APK_VERSION = 252400000

/** Google Play services availability checks, which verify the signature of the Play services package. */
private const val PLAY_SERVICES_UTIL = "Lcom/google/android/gms/common/GooglePlayServicesUtilLight;"

/**
 * Sends every Google Play services call of the app to GmsCore and makes GmsCore pass the availability checks.
 * [signature] is the SHA-1 of the app's own signing certificate, which Firebase gets in place of the patched app's.
 */
fun redirectToGmsCore(signature: String, provider: Option<String>, patchPlayServicesUtil: Boolean = true) {
    val gmsCoreVendor = provider.vendor
    val replacements = buildMap {
        put("com.google", gmsCoreVendor)
        put("com.google.android.gms", "$gmsCoreVendor.android.gms")
        (PERMISSIONS + ACTIONS + AUTHORITIES).forEach { put(it, it.replace("com.google", gmsCoreVendor)) }
    }
    fun replacement(string: String): String? = replacements[string]
        ?: AUTHORITIES.firstOrNull { string.startsWith("content://$it") }?.let {
            string.replace("content://$it", "content://${it.replace("com.google", gmsCoreVendor)}")
        }

    // The patcher's string index finds the classes that hold one of the strings, a scan of every method takes a second.
    val classes = (
        replacements.keys.flatMap { classDefByStrings(it) } +
            AUTHORITIES.flatMap { classDefByStrings("content://$it", StringComparisonType.STARTS_WITH) }
        ).distinctBy { it.type }
    if (replaceStrings(classes, ::replacement) == 0) throw PatchException("No Google Play services strings found")

    if (patchPlayServicesUtil) {
        // GmsCore is signed with its own key, so the signature checks of the availability calls would fail. It
        // reports as too old for the APIs that need Play services 25.24 or newer (Credential Manager's Identity
        // Credentials API, which GmsCore lacks), so the Google sign-in falls back to the one GmsCore implements.
        // Only the (Context, int) overloads: the (Context) one delegates to them and has no version parameter.
        playServicesUtil().methods.filter { it.parameterTypes.size == 2 }.forEach { method ->
            when (method.name) {
                "isGooglePlayServicesAvailable" -> method.addInstructions(
                    0,
                    """
                        const v0, $GMS_CORE_MAX_APK_VERSION
                        if-ge p1, v0, :too_old
                        const/4 v0, 0x0
                        return v0
                        :too_old
                        const/4 v0, 0x2
                        return v0
                    """
                )
                "ensurePlayServicesAvailable" -> method.addInstructions(0, "return-void")
            }
        }
    }

    spoofFirebaseCertificate(signature.uppercase())
}

/**
 * Push needs a Firebase installation first, and Google only issues one when the request names the certificate the
 * app's API key is bound to. The patched app is signed with another key, so the request is refused with 403, the
 * FCM token is never fetched and no notification arrives. The "X-Android-Cert" header gets the app's own certificate
 * [sha1] instead. Firebase names the header with a string constant and passes it straight to URLConnection, so the
 * value register is found from that call, whatever the obfuscated class around it is called.
 */
fun spoofFirebaseCertificate(sha1: String) {
    val holders = mutableListOf<ClassDef>()
    classDefForEach { classDef ->
        if (classDef.methods.any { method ->
                method.implementation?.instructions?.any { it.stringConstant() == "X-Android-Cert" } == true
            }) holders += classDef
    }
    var spoofed = 0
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
                        target?.definingClass in setOf("Ljava/net/URLConnection;", "Ljava/net/HttpURLConnection;") &&
                        target?.name?.endsWith("RequestProperty") == true
                } ?: return@forEach
                val value = (code[call] as FiveRegisterInstruction).registerE
                method.addInstructions(call, "const-string v$value, \"$sha1\"")
                spoofed++
            }
        }
    }
    // An app without Firebase has no header to spoof; one that has it must get every call site.
    if (holders.isNotEmpty() && spoofed == 0) throw PatchException("Firebase certificate header not found")
}

/**
 * Calls [hook], a static no-argument method of the app's extension that tells the user GmsCore is missing, first thing
 * in each method of [entries] (class type to method name), where the app starts its Google sign-in.
 */
fun warnWithoutGmsCore(hook: String, vararg entries: Pair<String, String>) {
    var hooked = 0
    classDefForEach { classDef ->
        val names = entries.filter { it.first == classDef.type }.map { it.second }
        if (names.isEmpty()) return@classDefForEach
        mutableClassDefBy(classDef).methods.filter { it.name in names && it.implementation != null }.forEach {
            it.addInstructions(0, "invoke-static { }, $hook")
            hooked++
        }
    }
    if (hooked == 0) throw PatchException("No Google sign-in entry point found")
}

/**
 * Play services' availability class: by its public name when the app keeps it, otherwise (R8 moved it to the default
 * package but kept the public method names) the class with both static `(Context, int)` availability methods.
 */
private fun playServicesUtil(): MutableClass {
    mutableClassDefByOrNull(PLAY_SERVICES_UTIL)?.let { return it }
    var found: ClassDef? = null
    classDefForEach { classDef ->
        val names = classDef.methods.filter {
            AccessFlags.STATIC.isSet(it.accessFlags) && it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/content/Context;", "I")
        }.map { it.name }
        if ("isGooglePlayServicesAvailable" in names && "ensurePlayServicesAvailable" in names) found = classDef
    }
    return found?.let { mutableClassDefBy(it) } ?: throw PatchException("$PLAY_SERVICES_UTIL not found")
}

/** The class with type [type]. */
internal fun mutableClass(type: String): MutableClass =
    mutableClassDefByOrNull(type) ?: throw PatchException("$type not found")

/**
 * Replaces every string constant in [classes] for which [replacement] returns a value. Returns how many were replaced.
 */
private fun replaceStrings(classes: List<ClassDef>, replacement: (String) -> String?): Int {
    var replaced = 0
    classes.forEach { classDef ->
        mutableClassDefBy(classDef).methods.forEach { method ->
            val instructions = method.implementation?.instructions?.toList() ?: return@forEach
            instructions.withIndex().forEach { (index, instruction) ->
                val to = instruction.stringConstant()?.let(replacement) ?: return@forEach
                val register = (instruction as OneRegisterInstruction).registerA
                val opcode = if (instruction.opcode == Opcode.CONST_STRING_JUMBO) "const-string/jumbo" else "const-string"
                method.replaceInstruction(index, "$opcode v$register, \"$to\"")
                replaced++
            }
        }
    }
    return replaced
}

private fun Instruction.stringConstant(): String? =
    if (opcode == Opcode.CONST_STRING || opcode == Opcode.CONST_STRING_JUMBO) {
        ((this as ReferenceInstruction).reference as StringReference).string
    } else null

/**
 * A collection of permissions, intents and content provider authorities
 * that are present in GmsCore which need to be transformed.
 */
private object GmsCoreStrings {
    /**
     * All permissions.
     */
    val PERMISSIONS = setOf(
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
     * All intent actions.
     */
    val ACTIONS = setOf(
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
        "com.google.android.location.internal.GoogleLocationManagerService.START",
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
    )

    /**
     * All content provider authorities.
     */
    val AUTHORITIES = setOf(
        "com.google.android.gms.auth.accounts",
        "com.google.android.gms.chimera",
        "com.google.android.gms.fonts",
        "com.google.android.gms.phenotype",
        "com.google.android.gsf.gservices",
        "com.google.android.gsf.subscribedfeeds",
        "com.google.settings",
    )
}

