package app.template.patches.googlephotos

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.GOOGLE_PHOTOS_COMPATIBILITY
import app.template.patches.shared.gms.IsGooglePlayServicesAvailableFingerprint
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21c
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction21c
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference
import org.w3c.dom.Element

private const val ORIGINAL_PACKAGE_NAME = "com.google.android.apps.photos"
private const val DEFAULT_PATCHED_PACKAGE_NAME = "app.morphe.android.apps.photos"

// Package name prefix of Morphe MicroG 8.0 and later. Older versions use "app.revanced".
private const val GMS_CORE_VENDOR_GROUP = "app.morphe"
private const val GMS_CORE_PACKAGE = "$GMS_CORE_VENDOR_GROUP.android.gms"

private const val LEGACY_MARS_AUTHORITY = "app.revanced.android.apps.photos.api.mars"
private const val EXTENSION_CLASS = "Lapp/template/extension/extension/MicroGSupportPatch;"
private var resolvedPackageName = DEFAULT_PATCHED_PACKAGE_NAME
private var resolvedMarsAuthority = marsAuthorityFor(DEFAULT_PATCHED_PACKAGE_NAME)

// The Firebase auth and dynamic links services are not included, because MicroG declares them
// with their original com.google names.
private val GMS_STRING_REPLACEMENTS = mapOf(
    "com.google" to GMS_CORE_VENDOR_GROUP,
    "com.google.android.gms" to GMS_CORE_PACKAGE,
    "com.google.android.c2dm.permission.RECEIVE" to "app.morphe.android.c2dm.permission.RECEIVE",
    "com.google.android.c2dm.permission.SEND" to "app.morphe.android.c2dm.permission.SEND",
    "com.google.android.gms.auth.api.phone.permission.SEND" to "app.morphe.android.gms.auth.api.phone.permission.SEND",
    "com.google.android.gms.permission.ACTIVITY_RECOGNITION" to "app.morphe.android.gms.permission.ACTIVITY_RECOGNITION",
    "com.google.android.gms.permission.AD_ID" to "app.morphe.android.gms.permission.AD_ID",
    "com.google.android.gms.permission.AD_ID_NOTIFICATION" to "app.morphe.android.gms.permission.AD_ID_NOTIFICATION",
    "com.google.android.gms.auth.permission.GOOGLE_ACCOUNT_CHANGE" to "app.morphe.android.gms.auth.permission.GOOGLE_ACCOUNT_CHANGE",
    "com.google.android.gms.locationsharingreporter.periodic.STATUS_UPDATE" to "app.morphe.android.gms.locationsharingreporter.periodic.STATUS_UPDATE",
    "com.google.android.googleapps.permission.GOOGLE_AUTH" to "app.morphe.android.googleapps.permission.GOOGLE_AUTH",
    "com.google.android.googleapps.permission.GOOGLE_AUTH.cp" to "app.morphe.android.googleapps.permission.GOOGLE_AUTH.cp",
    "com.google.android.googleapps.permission.GOOGLE_AUTH.local" to "app.morphe.android.googleapps.permission.GOOGLE_AUTH.local",
    "com.google.android.googleapps.permission.GOOGLE_AUTH.mail" to "app.morphe.android.googleapps.permission.GOOGLE_AUTH.mail",
    "com.google.android.googleapps.permission.GOOGLE_AUTH.writely" to "app.morphe.android.googleapps.permission.GOOGLE_AUTH.writely",
    "com.google.android.gtalkservice.permission.GTALK_SERVICE" to "app.morphe.android.gtalkservice.permission.GTALK_SERVICE",
    "com.google.android.providers.gsf.permission.READ_GSERVICES" to "app.morphe.android.providers.gsf.permission.READ_GSERVICES",
    "com.google.android.gms.auth.accounts" to "app.morphe.android.gms.auth.accounts",
    "com.google.android.gms.chimera" to "app.morphe.android.gms.chimera",
    "com.google.android.gms.fonts" to "app.morphe.android.gms.fonts",
    "com.google.android.gms.phenotype" to "app.morphe.android.gms.phenotype",
    "com.google.android.gsf.gservices" to "app.morphe.android.gsf.gservices",
    "com.google.settings" to "app.morphe.settings",
    "com.google.android.c2dm.intent.RECEIVE" to "app.morphe.android.c2dm.intent.RECEIVE",
    "com.google.android.c2dm.intent.REGISTER" to "app.morphe.android.c2dm.intent.REGISTER",
    "com.google.android.c2dm.intent.REGISTRATION" to "app.morphe.android.c2dm.intent.REGISTRATION",
    "com.google.android.c2dm.intent.UNREGISTER" to "app.morphe.android.c2dm.intent.UNREGISTER",
    "com.google.android.contextmanager.service.ContextManagerService.START" to
        "app.morphe.android.contextmanager.service.ContextManagerService.START",
    "com.google.android.gcm.intent.SEND" to "app.morphe.android.gcm.intent.SEND",
    "com.google.android.gms.accounts.ACCOUNT_SERVICE" to "app.morphe.android.gms.accounts.ACCOUNT_SERVICE",
    "com.google.android.gms.accountsettings.ACCOUNT_PREFERENCES_SETTINGS" to
        "app.morphe.android.gms.accountsettings.ACCOUNT_PREFERENCES_SETTINGS",
    "com.google.android.gms.accountsettings.action.BROWSE_SETTINGS" to
        "app.morphe.android.gms.accountsettings.action.BROWSE_SETTINGS",
    "com.google.android.gms.accountsettings.action.VIEW_SETTINGS" to
        "app.morphe.android.gms.accountsettings.action.VIEW_SETTINGS",
    "com.google.android.gms.accountsettings.MY_ACCOUNT" to
        "app.morphe.android.gms.accountsettings.MY_ACCOUNT",
    "com.google.android.gms.accountsettings.PRIVACY_SETTINGS" to
        "app.morphe.android.gms.accountsettings.PRIVACY_SETTINGS",
    "com.google.android.gms.accountsettings.SECURITY_SETTINGS" to
        "app.morphe.android.gms.accountsettings.SECURITY_SETTINGS",
    "com.google.android.gms.ads.identifier.service.EVENT_ATTESTATION" to
        "app.morphe.android.gms.ads.identifier.service.EVENT_ATTESTATION",
    "com.google.android.gms.analytics.service.START" to "app.morphe.android.gms.analytics.service.START",
    "com.google.android.gms.auth.account.authapi.START" to
        "app.morphe.android.gms.auth.account.authapi.START",
    "com.google.android.gms.auth.account.authenticator.auto.service.START" to
        "app.morphe.android.gms.auth.account.authenticator.auto.service.START",
    "com.google.android.gms.auth.account.authenticator.tv.service.START" to
        "app.morphe.android.gms.auth.account.authenticator.tv.service.START",
    "com.google.android.gms.auth.account.data.service.START" to
        "app.morphe.android.gms.auth.account.data.service.START",
    "com.google.android.gms.auth.api.credentials.service.START" to
        "app.morphe.android.gms.auth.api.credentials.service.START",
    "com.google.android.gms.auth.api.identity.service.authorization.START" to
        "app.morphe.android.gms.auth.api.identity.service.authorization.START",
    "com.google.android.gms.auth.api.identity.service.credentialsaving.START" to
        "app.morphe.android.gms.auth.api.identity.service.credentialsaving.START",
    "com.google.android.gms.auth.api.identity.service.signin.START" to
        "app.morphe.android.gms.auth.api.identity.service.signin.START",
    "com.google.android.gms.auth.api.phone.service.InternalService.START" to
        "app.morphe.android.gms.auth.api.phone.service.InternalService.START",
    "com.google.android.gms.auth.api.signin.service.START" to
        "app.morphe.android.gms.auth.api.signin.service.START",
    "com.google.android.gms.auth.be.appcert.AppCertService" to
        "app.morphe.android.gms.auth.be.appcert.AppCertService",
    "com.google.android.gms.auth.blockstore.service.START" to
        "app.morphe.android.gms.auth.blockstore.service.START",
    "com.google.android.gms.auth.config.service.START" to
        "app.morphe.android.gms.auth.config.service.START",
    "com.google.android.gms.auth.cryptauth.cryptauthservice.START" to
        "app.morphe.android.gms.auth.cryptauth.cryptauthservice.START",
    "com.google.android.gms.auth.GOOGLE_SIGN_IN" to "app.morphe.android.gms.auth.GOOGLE_SIGN_IN",
    "com.google.android.gms.auth.login.LOGIN" to "app.morphe.android.gms.auth.login.LOGIN",
    "com.google.android.gms.auth.service.START" to "app.morphe.android.gms.auth.service.START",
    "com.google.android.gms.checkin.BIND_TO_SERVICE" to "app.morphe.android.gms.checkin.BIND_TO_SERVICE",
    "com.google.android.gms.clearcut.service.START" to "app.morphe.android.gms.clearcut.service.START",
    "com.google.android.gms.common.account.CHOOSE_ACCOUNT" to
        "app.morphe.android.gms.common.account.CHOOSE_ACCOUNT",
    "com.google.android.gms.common.download.START" to "app.morphe.android.gms.common.download.START",
    "com.google.android.gms.common.service.START" to "app.morphe.android.gms.common.service.START",
    "com.google.android.gms.config.START" to "app.morphe.android.gms.config.START",
    "com.google.android.gms.drive.ApiService.START" to "app.morphe.android.gms.drive.ApiService.START",
    "com.google.android.gms.droidguard.service.START" to "app.morphe.android.gms.droidguard.service.START",
    "com.google.android.gms.fido.fido2.privileged.START" to
        "app.morphe.android.gms.fido.fido2.privileged.START",
    "com.google.android.gms.fido.fido2.regular.START" to
        "app.morphe.android.gms.fido.fido2.regular.START",
    "com.google.android.gms.fonts.service.START" to "app.morphe.android.gms.fonts.service.START",
    "com.google.android.gms.games.service.START" to "app.morphe.android.gms.games.service.START",
    "com.google.android.gms.gass.START" to "app.morphe.android.gms.gass.START",
    "com.google.android.gms.googlehelp.HELP" to "app.morphe.android.gms.googlehelp.HELP",
    "com.google.android.gms.googlehelp.service.GoogleHelpService.START" to
        "app.morphe.android.gms.googlehelp.service.GoogleHelpService.START",
    "com.google.android.gms.identity.service.BIND" to "app.morphe.android.gms.identity.service.BIND",
    "com.google.android.gms.instantapps.START" to "app.morphe.android.gms.instantapps.START",
    "com.google.android.gms.location.reporting.service.START" to
        "app.morphe.android.gms.location.reporting.service.START",
    "com.google.android.gms.locationsharing.api.START" to
        "app.morphe.android.gms.locationsharing.api.START",
    "com.google.android.gms.measurement.START" to "app.morphe.android.gms.measurement.START",
    "com.google.android.gms.nearby.connection.service.START" to
        "app.morphe.android.gms.nearby.connection.service.START",
    "com.google.android.gms.nearby.messages.service.NearbyMessagesService.START" to
        "app.morphe.android.gms.nearby.messages.service.NearbyMessagesService.START",
    "com.google.android.gms.notifications.service.START" to
        "app.morphe.android.gms.notifications.service.START",
    "com.google.android.gms.people.service.START" to "app.morphe.android.gms.people.service.START",
    "com.google.android.gms.phenotype.service.START" to "app.morphe.android.gms.phenotype.service.START",
    "com.google.android.gms.safetynet.service.START" to "app.morphe.android.gms.safetynet.service.START",
    "com.google.android.gms.signin.service.START" to "app.morphe.android.gms.signin.service.START",
    "com.google.android.gms.tapandpay.service.BIND" to "app.morphe.android.gms.tapandpay.service.BIND",
    "com.google.android.gms.update.START_API_SERVICE" to "app.morphe.android.gms.update.START_API_SERVICE",
    "com.google.android.gms.update.START_SERVICE" to "app.morphe.android.gms.update.START_SERVICE",
    "com.google.android.gms.wallet.service.BIND" to "app.morphe.android.gms.wallet.service.BIND",
    "com.google.android.gms.wearable.BIND" to "app.morphe.android.gms.wearable.BIND",
    "com.google.android.gms.wearable.DATA_CHANGED" to "app.morphe.android.gms.wearable.DATA_CHANGED",
    "com.google.android.gsf.action.GET_GLS" to "app.morphe.android.gsf.action.GET_GLS",
    "com.google.iid.TOKEN_REQUEST" to "app.morphe.iid.TOKEN_REQUEST",
    "subscribedfeeds" to "app.morphe.android.gsf.subscribedfeeds",
)

private val APP_PERMISSIONS = setOf(
    "$ORIGINAL_PACKAGE_NAME.permission.C2D_MESSAGE",
    "$ORIGINAL_PACKAGE_NAME.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION",
)

private val APP_AUTHORITIES = setOf(
    "$ORIGINAL_PACKAGE_NAME.cloudpicker",
    "$ORIGINAL_PACKAGE_NAME.contentprovider",
    "$ORIGINAL_PACKAGE_NAME.freeable_space",
    "$ORIGINAL_PACKAGE_NAME.editor.contentprovider",
    "$ORIGINAL_PACKAGE_NAME.fileprovider",
    "$ORIGINAL_PACKAGE_NAME.mars.contentprovider.local_locked_media",
    "$ORIGINAL_PACKAGE_NAME.memories",
    "$ORIGINAL_PACKAGE_NAME.partnercontentprovider",
    "$ORIGINAL_PACKAGE_NAME.photoeditor.cachedfileprovider",
    "$ORIGINAL_PACKAGE_NAME.photoeditor.localeditcontentprovider",
    "$ORIGINAL_PACKAGE_NAME.photoeditor.renderedimagecontentprovider",
    "$ORIGINAL_PACKAGE_NAME.photoprovider",
    "$ORIGINAL_PACKAGE_NAME.SharouselContentProvider",
    "$ORIGINAL_PACKAGE_NAME.mlkitinitprovider",
    "$ORIGINAL_PACKAGE_NAME.chime_sdk_file_provider",
)

private val GooglePhotosHomeActivityOnCreateFingerprint = Fingerprint(
    definingClass = "Lcom/google/android/apps/photos/home/HomeActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)

private val GmsCoreVendorGroupFingerprint = Fingerprint(
    definingClass = EXTENSION_CLASS,
    name = "getGmsCoreVendorGroupId"
)

private val OriginalPackageNameFingerprint = Fingerprint(
    definingClass = EXTENSION_CLASS,
    name = "getOriginalPackageName"
)

// NOTE: GooglePlayUtilityFingerprint was removed in 7.86 — the "MetadataValueReader" and
// "This should never happen." string anchors are no longer present in the DEX.
// The method was already guarded with methodOrNull so its absence was safe; it has been
// deleted entirely to avoid a misleading dead declaration.

private val ServiceCheckFingerprint = Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    parameters = listOf("L", "I"),
    strings = listOf("Google Play Services not available"),
)

// Based on RookieEnough/De-Vanced Google Photos GmsCore support patch.
@Suppress("unused")
val googlePhotosMicroGSupportPatch = bytecodePatch(
    name = "MicroG support",
    description = "Adds MicroG support metadata for Google Photos. Requires Morphe MicroG 8.0 or newer.",
) {
    compatibleWith(GOOGLE_PHOTOS_COMPATIBILITY)
    extendWith("extensions/extension.mpe")

    dependsOn(
        deviceComplianceCheckPatch,
        resourcePatch {
            finalize {
                document("AndroidManifest.xml").use { document ->
                    val manifestPackage = (document.getElementsByTagName("manifest").item(0) as Element)
                        .getAttribute("package")
                    resolvedPackageName = if (manifestPackage == ORIGINAL_PACKAGE_NAME) {
                        DEFAULT_PATCHED_PACKAGE_NAME
                    } else {
                        manifestPackage
                    }
                    resolvedMarsAuthority = marsAuthorityFor(resolvedPackageName)
                }

                val manifest = get("AndroidManifest.xml")

                // Only replace ORIGINAL_PACKAGE_NAME occurrences when the manifest still contains
                // the original package name.  If ChangePackageNamePatch ran first it already
                // rewrote every occurrence to resolvedPackageName; doing the replacement again
                // would produce a doubled suffix (e.g. "…photos.xl" → "…photos.xl.xl") because
                // resolvedPackageName itself starts with ORIGINAL_PACKAGE_NAME.
                val packageAlreadyChanged = resolvedPackageName != ORIGINAL_PACKAGE_NAME &&
                    resolvedPackageName != DEFAULT_PATCHED_PACKAGE_NAME

                val transformations = buildMap {
                    if (!packageAlreadyChanged) {
                        // ChangePackageNamePatch did not run — we handle the renaming here.
                        put("package=\"$ORIGINAL_PACKAGE_NAME", "package=\"$resolvedPackageName")
                        put("android:authorities=\"$ORIGINAL_PACKAGE_NAME", "android:authorities=\"$resolvedPackageName")
                        put("$ORIGINAL_PACKAGE_NAME.permission.C2D_MESSAGE", "$resolvedPackageName.permission.C2D_MESSAGE")
                        put(
                            "$ORIGINAL_PACKAGE_NAME.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION",
                            "$resolvedPackageName.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION",
                        )
                    }
                    // GMS / c2dm / mars rewrites are always applied regardless of package-rename state.
                    put("com.google.android.c2dm", "$GMS_CORE_VENDOR_GROUP.android.c2dm")
                    put("com.google.android.libraries.photos.api.mars", resolvedMarsAuthority)
                    put(LEGACY_MARS_AUTHORITY, resolvedMarsAuthority)
                    put("</queries>", "<package android:name=\"$GMS_CORE_PACKAGE\"/></queries>")
                }

                manifest.writeText(
                    transformations.entries.fold(manifest.readText()) { acc, (from, to) ->
                        acc.replace(from, to)
                    },
                )

                document("AndroidManifest.xml").use { document ->
                    val manifestNode = document.getElementsByTagName("manifest").item(0) as Element
                    val applicationNode = document.getElementsByTagName("application").item(0) as Element

                    // Rewrite GMS uses-permissions in the manifest to the vendor namespace so they
                    // match the DEX rewrite (ReVanced parity — previously only c2dm was rewritten).
                    (0 until document.getElementsByTagName("uses-permission").length)
                        .mapNotNull { document.getElementsByTagName("uses-permission").item(it) as? Element }
                        .forEach { el ->
                            val name = el.getAttribute("android:name").takeIf { it.isNotBlank() } ?: return@forEach
                            GMS_STRING_REPLACEMENTS[name]?.let { el.setAttribute("android:name", it) }
                        }

                    val queryPackages = document.getElementsByTagName("package")
                    for (index in 0 until queryPackages.length) {
                        val queryPackage = queryPackages.item(index) as? Element ?: continue
                        val name = queryPackage.getAttribute("android:name")
                        if (name == "com.google.android.gms" || name.startsWith("com.google.android.gms.")) {
                            queryPackage.setAttribute("android:name", name.replace("com.google", GMS_CORE_VENDOR_GROUP))
                        }
                    }

                    val hasFakeSignaturePermission = (0 until document.getElementsByTagName("uses-permission").length)
                        .mapNotNull { document.getElementsByTagName("uses-permission").item(it) as? Element }
                        .any { it.getAttribute("android:name") == "org.microg.gms.permission.FAKE_PACKAGE_SIGNATURE" }
                    if (!hasFakeSignaturePermission) {
                        manifestNode.appendChild(
                            document.createElement("uses-permission").apply {
                                setAttribute("android:name", "org.microg.gms.permission.FAKE_PACKAGE_SIGNATURE")
                            },
                        )
                    }

                    applicationNode.appendChild(
                        document.createElement("meta-data").apply {
                            setAttribute("android:name", "$GMS_CORE_PACKAGE.SPOOFED_PACKAGE_NAME")
                            setAttribute("android:value", ORIGINAL_PACKAGE_NAME)
                        },
                    )
                    applicationNode.appendChild(
                        document.createElement("meta-data").apply {
                            setAttribute("android:name", "$GMS_CORE_PACKAGE.SPOOFED_PACKAGE_SIGNATURE")
                            setAttribute("android:value", "24bb24c05e47e0aefa68a58a766179d9b613a600")
                        },
                    )
                }
            }
        },
    )

    execute {
        OriginalPackageNameFingerprint.method.addInstructions(
            0,
            "const-string v0, \"$ORIGINAL_PACKAGE_NAME\"\nreturn-object v0",
        )

        GmsCoreVendorGroupFingerprint.method.addInstructions(
            0,
            "const-string v0, \"$GMS_CORE_VENDOR_GROUP\"\nreturn-object v0",
        )

        GooglePhotosHomeActivityOnCreateFingerprint.method.addInstruction(
            0,
            "invoke-static/range { p0 .. p0 }, $EXTENSION_CLASS->checkGmsCore(Landroid/app/Activity;)V",
        )

        ServiceCheckFingerprint.method.addInstruction(0, "return-void")

        // Maps SDK availability check (GoogleApiAvailabilityLight.isGooglePlayServicesAvailable) —
        // return 0 (SUCCESS) so map/place features initialize under MicroG (ReVanced parity;
        // verified to resolve on 7.90.0 as Lbnut->b(Context, I)I).
        IsGooglePlayServicesAvailableFingerprint.methodOrNull?.let { method ->
            method.addInstruction(0, "return v0")
            method.addInstruction(0, "const/4 v0, 0x0")
        }

        AccountValidityMonitorCheckFingerprint.method.addInstruction(0, "return-void")

        FrictionlessEligibilityFingerprint.method.apply {
            val instructions = implementation?.instructions
                ?: throw PatchException("Frictionless eligibility method has no implementation.")
            val clearSelectedAccountIndex = instructions.indexOfFirst { instruction ->
                ((instruction as? ReferenceInstruction)?.reference as? MethodReference)?.let { ref ->
                    ref.name == "o" && ref.returnType == "V" && ref.parameterTypes.toList() == listOf("I")
                } == true
            }
            if (clearSelectedAccountIndex < 0) throw PatchException("Could not find selected account clear call.")

            val accountHandlerClass = ((instructions[clearSelectedAccountIndex] as ReferenceInstruction)
                .reference as MethodReference).definingClass

            replaceInstruction(clearSelectedAccountIndex, "invoke-virtual {p0}, $accountHandlerClass->p()V")
        }

        fun transform(string: String): String? =
            GMS_STRING_REPLACEMENTS[string]
                ?: transformAppPackageString(string)
                ?: when {
                    string == "com.google.android.libraries.photos.api.mars" -> resolvedMarsAuthority
                    string == LEGACY_MARS_AUTHORITY -> resolvedMarsAuthority
                    string.startsWith("content://") -> transformContentUri(string)
                    else -> null
                }

        getAllClassesWithStrings().forEach { classDef ->
            if (classDef.type == EXTENSION_CLASS) return@forEach

            val hasMatch = classDef.methods.any { method ->
                method.implementation?.instructions?.any { instruction ->
                    val string = ((instruction as? Instruction21c)?.reference as? StringReference)?.string
                    string != null && transform(string) != null
                } == true
            }
            if (!hasMatch) return@forEach

            val mutableClass by lazy { mutableClassDefBy(classDef) }
            classDef.methods.forEach { method ->
                val mutableMethod = mutableClass.methods.firstOrNull {
                    it.name == method.name &&
                        it.returnType == method.returnType &&
                        it.parameterTypes.toList() == method.parameterTypes.toList()
                } ?: return@forEach

                val replacements = mutableMethod.implementation?.instructions
                    ?.mapIndexedNotNull { index, instruction ->
                        val string = ((instruction as? Instruction21c)?.reference as? StringReference)?.string
                            ?: return@mapIndexedNotNull null
                        val transformed = transform(string) ?: return@mapIndexedNotNull null

                        index to BuilderInstruction21c(
                            Opcode.CONST_STRING,
                            instruction.registerA,
                            ImmutableStringReference(transformed),
                        )
                    }
                    .orEmpty()

                replacements.forEach { (index, replacement) ->
                    mutableMethod.replaceInstruction(index, replacement)
                }
            }
        }
    }
}

private fun transformAppPackageString(string: String): String? =
    when (string) {
        in APP_PERMISSIONS, in APP_AUTHORITIES -> string.prefixOrReplaceAppPackage()
        else -> null
    }

private fun transformContentUri(string: String): String? {
    val authorityStart = "content://".length
    val authorityEnd = string.indexOf('/', authorityStart).let { if (it == -1) string.length else it }
    val authority = string.substring(authorityStart, authorityEnd)

    val replacement = when {
        authority in APP_AUTHORITIES -> authority.prefixOrReplaceAppPackage()
        authority == "com.google.android.libraries.photos.api.mars" -> resolvedMarsAuthority
        authority == LEGACY_MARS_AUTHORITY -> resolvedMarsAuthority
        authority == "com.google.android.gms" -> GMS_CORE_PACKAGE
        authority == "com.google.android.gsf.gservices" -> "app.morphe.android.gsf.gservices"
        authority == "com.google.settings" -> "app.morphe.settings"
        authority == "subscribedfeeds" -> "app.morphe.android.gsf.subscribedfeeds"
        else -> return null
    }

    return string.replaceRange(authorityStart, authorityEnd, replacement)
}

private fun String.prefixOrReplaceAppPackage(): String =
    if (startsWith(ORIGINAL_PACKAGE_NAME)) {
        replace(ORIGINAL_PACKAGE_NAME, resolvedPackageName)
    } else {
        "$resolvedPackageName.$this"
    }

private fun marsAuthorityFor(packageName: String) = "$packageName.api.mars"
