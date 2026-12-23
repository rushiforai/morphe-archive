package app.v1b3harshal.patches.imou.google

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.xml.XmlElement
import app.v1b3harshal.patches.imou.shared.Constants.COMPATIBILITY_IMOU
import app.v1b3harshal.patches.imou.shared.mutableImouMethod
import app.v1b3harshal.patches.imou.shared.replaceImouBody
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderInstruction
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction31c
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference
import java.net.URI

private const val PACKAGE_NAME = "com.mm.android.smartlifeiot"

/** SHA-1 of Imou's original Google Play signing certificate (10.10.0). */
private const val ORIGINAL_CERT_SHA1 = "109a1c07668d09687eb6cbae693d811cae4bd03b"
private const val ORIGINAL_CERT_SHA1_UPPER = "109A1C07668D09687EB6CBAE693D811CAE4BD03B"

/** MicroG RE / GmsCore package the patched app talks to instead of stock GMS. */
private const val GMS_VENDOR = "app.revanced.android.gms"
private const val GMS_VENDOR_GROUP = "app.revanced"

/**
 * MicroG RE's GServicesProvider checks the caller's manifest for this literal
 * Google-named permission; keep it alongside the vendor-named twin.
 */
private const val GSF_READ_PERMISSION_LITERAL = "com.google.android.providers.gsf.permission.READ_GSERVICES"

private const val GOOGLE_LOCATION_MANAGER_ACTION =
    "com.google.android.location.internal.GoogleLocationManagerService.START"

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
    "com.google.android.gms.ads.identifier.service.EVENT_ATTESTATION",
    "com.google.android.gms.analytics.service.START",
    "com.google.android.gms.auth.account.authapi.START",
    "com.google.android.gms.auth.account.authenticator.auto.service.START",
    "com.google.android.gms.auth.account.authenticator.tv.service.START",
    "com.google.android.gms.auth.account.data.service.START",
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
    "com.google.android.gms.auth.service.START",
    "com.google.android.gms.checkin.BIND_TO_SERVICE",
    "com.google.android.gms.clearcut.service.START",
    "com.google.android.gms.common.account.CHOOSE_ACCOUNT",
    "com.google.android.gms.common.download.START",
    "com.google.android.gms.common.service.START",
    "com.google.android.gms.config.START",
    "com.google.android.gms.drive.ApiService.START",
    "com.google.android.gms.droidguard.service.START",
    "com.google.android.gms.fido.fido2.privileged.START",
    "com.google.android.gms.fido.fido2.regular.START",
    "com.google.android.gms.fonts.service.START",
    "com.google.android.gms.games.service.START",
    "com.google.android.gms.gass.START",
    "com.google.android.gms.googlehelp.HELP",
    "com.google.android.gms.googlehelp.service.GoogleHelpService.START",
    "com.google.android.gms.identity.service.BIND",
    "com.google.android.gms.instantapps.START",
    "com.google.android.gms.location.reporting.service.START",
    "com.google.android.gms.locationsharing.api.START",
    "com.google.android.gms.measurement.START",
    "com.google.android.gms.nearby.connection.service.START",
    "com.google.android.gms.nearby.messages.service.NearbyMessagesService.START",
    "com.google.android.gms.notifications.service.START",
    "com.google.android.gms.people.service.START",
    "com.google.android.gms.phenotype.service.START",
    "com.google.android.gms.safetynet.service.START",
    "com.google.android.gms.signin.service.START",
    "com.google.android.gms.tapandpay.service.BIND",
    "com.google.android.gms.update.START_API_SERVICE",
    "com.google.android.gms.update.START_SERVICE",
    "com.google.android.gms.wallet.service.BIND",
    "com.google.android.gms.wearable.BIND",
    "com.google.android.gms.wearable.DATA_CHANGED",
    "com.google.android.gsf.action.GET_GLS",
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

/**
 * Routes Google Play Services calls to the installed MicroG RE / GmsCore so classic
 * Google Sign-In works after Morphe re-signs Imou. The stock GMS stack rejects the
 * re-signed caller certificate; MicroG spoofs Imou's original package name and
 * certificate from the manifest metadata injected here, and answers the classic
 * SignInHubActivity flow used by fl/k.
 *
 * Also restores the original SHA-1 that Firebase Installations sends as
 * X-Android-Cert, matching the custom repo's "Fix Firebase after re-signing" patch.
 */
@Suppress("unused")
val imouGoogleSignInPatch = patch(
    name = "Google Sign-In support",
    description = "Routes Google Play Services to MicroG RE (app.revanced.android.gms) and " +
        "injects Imou's original-certificate metadata, package visibility, account permissions " +
        "and GMS availability answers so classic Google Sign-In works after re-signing. " +
        "Also restores the original cert hash sent by Firebase Installations. Requires MicroG RE " +
        "installed on the device; Google and Imou server-side account checks still apply.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_IMOU)

    dependsOn(
        resourcePatch {
            execute {
                resourceXml("AndroidManifest.xml").use { manifest ->
                    val root = manifest.root
                    val application = manifest.elements("application").first()

                    val existingPermissions = manifest.elements("uses-permission").toList()
                    existingPermissions.forEach { permission ->
                        val name = permission.attribute("android:name")
                        if (name == "android.permission.GET_ACCOUNTS") {
                            permission.removeAttribute("android:maxSdkVersion")
                        }
                        when {
                            name == GSF_READ_PERMISSION_LITERAL -> Unit
                            name != null && name in GMS_PERMISSIONS -> permission.setAttribute(
                                "android:name",
                                name.replace("com.google", GMS_VENDOR_GROUP),
                            )
                        }
                    }

                    val requiredPermissions = listOf(
                        "android.permission.GET_ACCOUNTS",
                        "org.microg.gms.permission.FAKE_PACKAGE_SIGNATURE",
                        "android.permission.FAKE_PACKAGE_SIGNATURE",
                        "$GMS_VENDOR_GROUP.gms.EXTENDED_ACCESS",
                        GSF_READ_PERMISSION_LITERAL,
                        "$GMS_VENDOR_GROUP.android.providers.gsf.permission.READ_GSERVICES",
                    )
                    val declaredPermissions = manifest.elements("uses-permission")
                        .mapNotNull { it.attribute("android:name")?.takeIf(String::isNotBlank) }
                        .toSet()
                    requiredPermissions.filter { it !in declaredPermissions }.forEach { name ->
                        root.appendChild("uses-permission") {
                            setAttribute("android:name", name)
                        }
                    }

                    // Package visibility for Android 11+ so GMS client can bind MicroG.
                    val queries = manifest.elements("queries").firstOrNull()
                        ?: root.insertChild(application.index, "queries") {}
                    val visiblePackages = queries.children("package")
                        .mapNotNull { it.attribute("android:name") }
                    if (GMS_VENDOR !in visiblePackages) {
                        queries.appendChild("package") {
                            setAttribute("android:name", GMS_VENDOR)
                        }
                    }

                    fun upsertMeta(name: String, value: String) {
                        val existing = application.children("meta-data")
                            .firstOrNull { it.attribute("android:name") == name }
                        if (existing != null) {
                            existing.setAttribute("android:value", value)
                            return
                        }
                        application.appendChild("meta-data") {
                            setAttribute("android:name", name)
                            setAttribute("android:value", value)
                        }
                    }
                    upsertMeta("$GMS_VENDOR.SPOOFED_PACKAGE_NAME", PACKAGE_NAME)
                    upsertMeta("$GMS_VENDOR.SPOOFED_PACKAGE_SIGNATURE", ORIGINAL_CERT_SHA1)
                    upsertMeta("$GMS_VENDOR_GROUP.MICROG_PACKAGE_NAME", GMS_VENDOR)

                    // Remaining c2dm actions/receivers/authorities follow the vendor namespace.
                    fun rewriteC2dm(element: XmlElement) {
                        element.attributeNames.toList().forEach { attr ->
                            val value = element.attribute(attr)
                            if (value != null && value.contains("com.google.android.c2dm")) {
                                element.setAttribute(
                                    attr,
                                    value.replace("com.google.android.c2dm", "$GMS_VENDOR_GROUP.android.c2dm"),
                                )
                            }
                        }
                        element.children.forEach(::rewriteC2dm)
                    }
                    rewriteC2dm(root)
                }
            }
        },
        bytecodePatch {
            execute {
                val rewriteStrings = buildMap<String, String> {
                    put("com.google", GMS_VENDOR_GROUP)
                    put("com.google.android.gms", GMS_VENDOR)
                    put("subscribedfeeds", "$GMS_VENDOR_GROUP.android.gsf.subscribedfeeds")
                    (GMS_PERMISSIONS + GMS_ACTIONS + GMS_AUTHORITIES).forEach { value ->
                        if (value != "subscribedfeeds") {
                            put(value, value.replace("com.google", GMS_VENDOR_GROUP))
                        }
                    }
                    put(
                        GOOGLE_LOCATION_MANAGER_ACTION,
                        GOOGLE_LOCATION_MANAGER_ACTION.replace("com.google", GMS_VENDOR_GROUP),
                    )
                }

                fun transformContentUri(value: String): String? {
                    if (!value.startsWith("content://")) return null
                    return runCatching { URI.create(value) }.getOrNull()?.let { uri ->
                        when (uri.authority) {
                            in GMS_AUTHORITIES -> when {
                                uri.authority == "subscribedfeeds" ->
                                    value.replace("subscribedfeeds", "$GMS_VENDOR_GROUP.android.gsf.subscribedfeeds")
                                uri.authority.startsWith("com.google") ->
                                    value.replace("com.google", GMS_VENDOR_GROUP)
                                else -> value.replace(uri.authority, "$GMS_VENDOR_GROUP.${uri.authority}")
                            }
                            else -> null
                        }
                    }
                }

                fun transform(value: String): String? =
                    rewriteStrings[value] ?: transformContentUri(value)

                getAllClassesWithStrings().forEach { classDef ->
                    val hasMatch = classDef.methods.any { method ->
                        method.implementation?.instructions?.any { instruction ->
                            val value = instruction.stringConstantOrNull()
                            value != null && transform(value) != null
                        } == true
                    }
                    if (!hasMatch) return@forEach

                    val mutableClass = mutableClassDefBy(classDef)
                    for (method in mutableClass.methods) {
                        val impl = method.implementation ?: continue
                        val replacements = mutableListOf<Pair<Int, BuilderInstruction>>()
                        impl.instructions.forEachIndexed { index, instruction ->
                            val value = instruction.stringConstantOrNull() ?: return@forEachIndexed
                            val rewritten = transform(value) ?: return@forEachIndexed
                            replacements += index to instruction.stringConstantReplacement(rewritten)
                        }
                        replacements.forEach { (index, replacement) ->
                            method.replaceInstruction(index, replacement)
                        }
                    }
                }

                // Return CONNECTION_SUCCESS (0) so bundled GMS availability gates accept MicroG.
                val availabilityTargets = listOf(
                    "Lcom/google/android/gms/common/GoogleApiAvailability;" to "Landroid/content/Context;",
                    "Lcom/google/android/gms/common/GoogleApiAvailability;" to "Landroid/content/Context;I",
                    "Lcom/google/android/gms/common/GoogleApiAvailabilityLight;" to "Landroid/content/Context;",
                    "Lcom/google/android/gms/common/GoogleApiAvailabilityLight;" to "Landroid/content/Context;I",
                    "Lcom/google/android/gms/common/GooglePlayServicesUtil;" to "Landroid/content/Context;",
                    "Lcom/google/android/gms/common/GooglePlayServicesUtil;" to "Landroid/content/Context;I",
                    "Lcom/google/android/gms/common/GooglePlayServicesUtilLight;" to "Landroid/content/Context;",
                    "Lcom/google/android/gms/common/GooglePlayServicesUtilLight;" to "Landroid/content/Context;I",
                )
                for ((descriptor, params) in availabilityTargets) {
                    mutableImouMethod(descriptor, "isGooglePlayServicesAvailable", params, "I")
                        .replaceImouBody("const/4 v0, 0x0\nreturn v0")
                }
                mutableImouMethod(
                    "Lcom/google/android/gms/common/GooglePlayServicesUtilLight;",
                    "ensurePlayServicesAvailable",
                    "Landroid/content/Context;I",
                    "V",
                ).replaceImouBody("return-void")

                // Firebase Installations sends the current signing cert hash in X-Android-Cert;
                // keep the original Imou certificate hash after Morphe re-signing.
                mutableImouMethod(
                    "Lcom/google/firebase/installations/remote/c;",
                    "f",
                    "",
                    "Ljava/lang/String;",
                ).replaceImouBody(
                    "const-string v0, \"$ORIGINAL_CERT_SHA1_UPPER\"\nreturn-object v0",
                )
            }
        },
    )
}

private fun Opcode.isStringConstant(): Boolean =
    this == Opcode.CONST_STRING || this == Opcode.CONST_STRING_JUMBO

private fun com.android.tools.smali.dexlib2.iface.instruction.Instruction.stringConstantOrNull(): String? {
    if (!opcode.isStringConstant()) return null
    return ((this as? ReferenceInstruction)?.reference as? StringReference)?.string
}

private fun com.android.tools.smali.dexlib2.iface.instruction.Instruction.stringConstantReplacement(
    value: String,
): BuilderInstruction {
    val register = (this as? OneRegisterInstruction)?.registerA
        ?: throw IllegalArgumentException("Expected a string constant instruction, got $opcode")
    val reference = ImmutableStringReference(value)
    return when (opcode) {
        Opcode.CONST_STRING_JUMBO -> BuilderInstruction31c(Opcode.CONST_STRING_JUMBO, register, reference)
        Opcode.CONST_STRING -> BuilderInstruction21c(Opcode.CONST_STRING, register, reference)
        else -> throw IllegalArgumentException("Expected const-string, got $opcode")
    }
}
