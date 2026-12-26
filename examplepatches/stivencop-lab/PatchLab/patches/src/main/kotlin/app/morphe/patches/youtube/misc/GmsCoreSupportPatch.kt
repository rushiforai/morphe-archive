/*
 * Ported from Morphe's "GmsCore support" patch (GPLv3):
 * https://github.com/MorpheApp/morphe-patches/blob/main/patches/src/main/kotlin/app/morphe/patches/shared/misc/gms/GmsCoreSupportPatch.kt
 *
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches
 *
 * Original hard forked code:
 * https://github.com/ReVanced/revanced-patches/commit/724e6d61b2ecd868c1a9a37d465a688e83a74799
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to Morphe contributions.
 *
 * Changes in PatchLab: no Morphe extension is used. The settings entries and the video stream
 * spoofing of the original are not included; push notification (GNP) fixes are ported directly.
 */

package app.morphe.patches.youtube.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.util.registersUsed
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.InstallerType
import app.morphe.patcher.patch.PatchAvailability
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.addInstruction
import app.morphe.util.indexOfFirstInstructionOrThrow
import app.morphe.util.addInstructions
import app.morphe.util.addInstructionsWithLabels
import app.morphe.util.getReference
import app.morphe.util.requireLocalRegisters
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21c
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference

/** Package prefix of Morphe MicroG (`app.morphe.android.gms`), the GmsCore build maintained by Morphe (v8.0.0+). */
private const val GMS_CORE_VENDOR_GROUP_ID = "app.morphe"

/** SHA-1 of the original YouTube signing certificate, which GmsCore reports to Google for the app. */
private const val YOUTUBE_PACKAGE_SIGNATURE = "24bb24c05e47e0aefa68a58a766179d9b613a600"

/**
 * `GooglePlayServicesUtil` availability check (`Ltph;->b(Landroid/content/Context;I)I` in 21.46.524).
 * Returning `0` (`ConnectionResult.SUCCESS`) makes the app accept GmsCore.
 */
internal object GooglePlayUtilityFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "I",
    parameters = listOf("L", "I"),
    strings = listOf("MetadataValueReader", "This should never happen.", "com.google.android.gms"),
)

/** Throws "Google Play Services not available" (`Ltph;->d(Landroid/content/Context;I)V` in 21.46.524). */
internal object ServiceCheckFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    parameters = listOf("L", "I"),
    strings = listOf("Google Play Services not available"),
)

/**
 * Device compliance check (`Lizi;->a(Lbwjs;)V` in 21.46.524). GmsCore answering "not compliant"
 * sends the app to the background and opens `UncertifiedDeviceActivity`. When the check is turned
 * off the method emits `Boolean.FALSE` to its Rx emitter, so the patch always does that.
 */
internal object GmsDeviceComplianceCheckFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("L"),
    strings = listOf("failsafe_enable_gms_device_compliance_check"),
)

/**
 * Account capability lookup (`Lnjk;->w(Landroid/accounts/Account;[Ljava/lang/String;)Ljava/lang/Integer;`
 * in 21.46.524). GmsCore allows the capabilities it cannot look up, which makes every account a
 * supervised account.
 */
internal object AccountHasCapabilitiesFingerprint : Fingerprint(
    returnType = "Ljava/lang/Integer;",
    parameters = listOf("Landroid/accounts/Account;", "[Ljava/lang/String;"),
    strings = listOf("This call can involve network request. It is unsafe to call from main thread."),
)

/** Where to download MicroG-RE, the GmsCore build that Morphe maintains. */
private const val MICROG_RE_DOWNLOAD_URL = "https://github.com/MorpheApp/MicroG-RE/releases/latest"

/**
 * A provider of GmsCore. It cannot be reached when GmsCore is not installed, or when it is not
 * allowed to run in the background. Morphe checks the same provider.
 */
private const val GMS_CORE_PROVIDER_URI = "content://$GMS_CORE_VENDOR_GROUP_ID.android.gsf.gservices/prefix"

private const val MICROG_RE_MISSING_MESSAGE =
    "YouTube (PatchLab) ahora usa Morphe MicroG (app.morphe.android.gms, antes MicroG-RE app.revanced.android.gms). " +
        "Instálalo o actualízalo desde la página que se abre. Si ya está instalado, ábrelo, añade tu cuenta y quita su optimización de batería."

/** [MICROG_RE_MISSING_MESSAGE] for a device whose language is not Spanish. */
private const val MICROG_RE_MISSING_MESSAGE_ENGLISH =
    "YouTube (PatchLab) now uses Morphe MicroG (app.morphe.android.gms, replacing app.revanced.android.gms). " +
        "Install or update it from the page that opens. If it is already installed, open it, add your account and turn off battery optimization for it."

private const val CHECK_GMS_CORE_METHOD = "patchlab_checkGmsCore"

/** GNP registration coroutine (`Lljn;` / `Lijn;` in 21.46.524) expects the original package name. */
internal object GnpRegistrationTargetSuspendFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(
        methodCall(
            opcode = Opcode.INVOKE_VIRTUAL,
            smali = "Landroid/content/Context;->getPackageName()Ljava/lang/String;",
        ),
        opcode(Opcode.MOVE_RESULT_OBJECT, location = MatchAfterImmediately()),
        methodCall(
            opcode = Opcode.INVOKE_STATIC,
            parameters = listOf("Ljava/lang/String;", "L"),
            returnType = "V",
            location = MatchAfterWithin(3),
        ),
        methodCall(opcode = Opcode.INVOKE_STATIC, parameters = listOf("J", "L"), returnType = "V"),
        methodCall(opcode = Opcode.INVOKE_STATIC, parameters = listOf("Ljava/lang/String;", "L"), returnType = "V"),
        methodCall(opcode = Opcode.INVOKE_STATIC, parameters = listOf("J", "L"), returnType = "V"),
    ),
)

private fun gnpAndroidHeadersFilters() = listOf(
    methodCall(smali = "Landroid/content/Context;->getPackageName()Ljava/lang/String;"),
    opcode(Opcode.MOVE_RESULT_OBJECT, location = MatchAfterImmediately()),
    methodCall(
        parameters = listOf("L", "Ljava/lang/String;"),
        returnType = "V",
        location = MatchAfterWithin(3),
    ),
    methodCall(
        parameters = listOf("L", "Ljava/lang/String;"),
        returnType = "V",
        location = MatchAfterWithin(5),
    ),
)

/** Adds X-Android-Package and X-Android-Cert headers for GNP registration requests. */
internal object GnpRegistrationHeadersFingerprint : Fingerprint(
    filters = gnpAndroidHeadersFilters(),
    strings = listOf("One of Account Name, Zwieback or API Key must be set."),
)

private object GnpRequestHeadersClassFingerprint : Fingerprint(
    strings = listOf("One of Account representation or API Key must be set."),
)

/** Adds X-Android-Package and X-Android-Cert headers for other GNP requests. */
internal object GnpRequestHeadersFingerprint : Fingerprint(
    classFingerprint = GnpRequestHeadersClassFingerprint,
    filters = gnpAndroidHeadersFilters(),
)

internal object MainActivityOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/apps/youtube/app/watchwhile/MainActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)

/** Capabilities of supervised accounts, which GmsCore must not grant. */
private val SUPERVISED_ACCOUNT_CAPABILITIES = listOf(
    "gmydglldmfya",
    "gezdimrnmnqxa",
    "ge3tqnrnmnqxa",
    "gmzdelldmfya",
)

@Suppress("unused")
val gmsCoreSupportPatch = patch(
    name = "GmsCore support",
    description = "Lets YouTube use Morphe MicroG (GmsCore, package `app.morphe.android.gms`, v8.0.0+, replacing `app.revanced.android.gms`) instead of " +
        "Google Play services, so you can sign in with a Google account. Required for non-root installs; " +
        "Morphe MicroG must be installed (https://github.com/MorpheApp/MicroG-RE/releases/latest). If it cannot " +
        "be reached on launch, the app shows a migration notice and opens that page. Works with or without " +
        "\"Change package name\"; without it, the app keeps the original package name.",
    default = true,
) {
    category("Misc")
    compatibleWith(*AppCompatibilities.youtube())

    // Required whenever the app is installed as a separate, re-signed app: Google Play services
    // rejects it, so Google sign-in only works through GmsCore. A mount install keeps the
    // original package name and uses Google Play services.
    availability { installer, _ ->
        when (installer) {
            InstallerType.MOUNT -> PatchAvailability.UNAVAILABLE
            InstallerType.STANDARD, InstallerType.SHIZUKU -> PatchAvailability.REQUIRED
        }
    }

    execute {
        // Bytecode changes located by strings first, before those strings are replaced below.
        GooglePlayUtilityFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """.trimIndent(),
        )

        ServiceCheckFingerprint.method.addInstructions(0, "return-void")

        GmsDeviceComplianceCheckFingerprint.method.apply {
            val emitter = instructions.firstNotNullOfOrNull { instruction ->
                if (instruction.opcode != Opcode.INVOKE_VIRTUAL) return@firstNotNullOfOrNull null
                instruction.getReference<MethodReference>()?.takeIf { reference ->
                    reference.returnType == "V" &&
                        reference.parameterTypes.map { it.toString() } == listOf("Ljava/lang/Object;")
                }
            } ?: throw PatchException("Rx emitter call not found in $definingClass->$name")
            val emitterReference = "${emitter.definingClass}->${emitter.name}(Ljava/lang/Object;)V"
            addInstructions(
                0,
                """
                    sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
                    invoke-virtual { p1, v0 }, $emitterReference
                    return-void
                """.trimIndent(),
            )
        }

        AccountHasCapabilitiesFingerprint.method.apply {
            val checks = SUPERVISED_ACCOUNT_CAPABILITIES.joinToString("\n") { capability ->
                """
                    const-string v3, "$capability"
                    invoke-virtual { v3, v2 }, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
                    move-result v3
                    if-nez v3, :deny_capability
                """.trimIndent()
            }
            // Same answer as Google Play services for an account without the capability.
            requireLocalRegisters(4)
            addInstructionsWithLabels(
                0,
                """
                    if-eqz p2, :ask_gms_core
                    array-length v0, p2
                    const/4 v1, 0x0
                    :next_capability
                    if-ge v1, v0, :ask_gms_core
                    aget-object v2, p2, v1
                """.trimIndent() + "\n" + checks + "\n" + """
                    add-int/lit8 v1, v1, 0x1
                    goto :next_capability
                    :deny_capability
                    const/4 v0, 0x2
                    invoke-static { v0 }, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;
                    move-result-object v0
                    return-object v0
                    :ask_gms_core
                    nop
                """.trimIndent(),
            )
        }

        // On launch, if MicroG-RE cannot be reached, say so and open its download page.
        MainActivityOnCreateFingerprint.let { fingerprint ->
            val mainActivity = fingerprint.classDef
            val checkMethod = ImmutableMethod(
                mainActivity.type,
                CHECK_GMS_CORE_METHOD,
                listOf(ImmutableMethodParameter("Landroid/app/Activity;", null, null)),
                "V",
                AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
                null,
                null,
                MutableMethodImplementation(4),
            ).toMutable()
            checkMethod.addInstructionsWithLabels(
                0,
                """
                    invoke-virtual { p0 }, Landroid/content/Context;->getContentResolver()Landroid/content/ContentResolver;
                    move-result-object v0
                    const-string v1, "$GMS_CORE_PROVIDER_URI"
                    invoke-static { v1 }, Landroid/net/Uri;->parse(Ljava/lang/String;)Landroid/net/Uri;
                    move-result-object v1
                    invoke-virtual { v0, v1 }, Landroid/content/ContentResolver;->acquireContentProviderClient(Landroid/net/Uri;)Landroid/content/ContentProviderClient;
                    move-result-object v0
                    if-eqz v0, :gms_core_missing
                    invoke-virtual { v0 }, Landroid/content/ContentProviderClient;->close()V
                    const-string v0, "PatchLab"
                    const-string v1, "Morphe MicroG OK: el provider gservices responde"
                    invoke-static { v0, v1 }, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I
                    return-void
                    :gms_core_missing
                    const-string v0, "PatchLab"
                    const-string v1, "Morphe MicroG NO responde (app.morphe.android.gms): no instalado o sin permiso en segundo plano"
                    invoke-static { v0, v1 }, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I
                    invoke-static { }, Ljava/util/Locale;->getDefault()Ljava/util/Locale;
                    move-result-object v0
                    invoke-virtual { v0 }, Ljava/util/Locale;->getLanguage()Ljava/lang/String;
                    move-result-object v0
                    const-string v1, "es"
                    invoke-virtual { v1, v0 }, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
                    move-result v1
                    const-string v0, "$MICROG_RE_MISSING_MESSAGE"
                    if-nez v1, :gms_core_message
                    const-string v0, "$MICROG_RE_MISSING_MESSAGE_ENGLISH"
                    :gms_core_message
                    const/4 v1, 0x1
                    invoke-static { p0, v0, v1 }, Landroid/widget/Toast;->makeText(Landroid/content/Context;Ljava/lang/CharSequence;I)Landroid/widget/Toast;
                    move-result-object v0
                    invoke-virtual { v0 }, Landroid/widget/Toast;->show()V
                    new-instance v0, Landroid/content/Intent;
                    const-string v1, "android.intent.action.VIEW"
                    const-string v2, "$MICROG_RE_DOWNLOAD_URL"
                    invoke-static { v2 }, Landroid/net/Uri;->parse(Ljava/lang/String;)Landroid/net/Uri;
                    move-result-object v2
                    invoke-direct { v0, v1, v2 }, Landroid/content/Intent;-><init>(Ljava/lang/String;Landroid/net/Uri;)V
                    invoke-virtual { p0, v0 }, Landroid/app/Activity;->startActivity(Landroid/content/Intent;)V
                    return-void
                """.trimIndent(),
            )
            mainActivity.methods.add(checkMethod)

            // MainActivity.onCreate uses more than 16 registers, so the call uses the range form.
            fingerprint.method.apply {
                val superOnCreateIndex = indexOfFirstInstructionOrThrow {
                    (opcode == Opcode.INVOKE_SUPER || opcode == Opcode.INVOKE_SUPER_RANGE) &&
                        getReference<MethodReference>()?.name == "onCreate"
                }
                addInstruction(
                    superOnCreateIndex + 1,
                    "invoke-static/range { p0 .. p0 }, ${mainActivity.type}->$CHECK_GMS_CORE_METHOD(Landroid/app/Activity;)V",
                )
            }
        }

        // GNP expects the original Google package and signing cert even when renamed or re-signed.
        GnpRegistrationTargetSuspendFingerprint.let { match ->
            val result = match.instructionMatches[1]
            match.method.replaceInstruction(
                result.index,
                BuilderInstruction21c(
                    Opcode.CONST_STRING,
                    (result.instruction as OneRegisterInstruction).registerA,
                    ImmutableStringReference(AppCompatibilities.YOUTUBE_PACKAGE),
                ),
            )
        }

        val originalSignatureUpper = YOUTUBE_PACKAGE_SIGNATURE.uppercase()
        arrayOf(GnpRegistrationHeadersFingerprint, GnpRequestHeadersFingerprint).forEach { fingerprint ->
            fingerprint.method.apply {
                val certHeaderMatch = fingerprint.instructionMatches[3]
                val certRegister = certHeaderMatch.instruction.registersUsed[2]
                addInstruction(
                    certHeaderMatch.index,
                    "const-string v$certRegister, \"$originalSignatureUpper\"",
                )

                val packageNameMatch = fingerprint.instructionMatches[1]
                val packageNameRegister = packageNameMatch.instruction.registersUsed.first()
                addInstruction(
                    packageNameMatch.index + 1,
                    "const-string v$packageNameRegister, \"${AppCompatibilities.YOUTUBE_PACKAGE}\"",
                )
            }
        }

        // Point Google Play services names in the code at GmsCore.
        val exactReplacements = mapOf(
            "com.google" to GMS_CORE_VENDOR_GROUP_ID,
            "com.google.android.gms" to "$GMS_CORE_VENDOR_GROUP_ID.android.gms",
        ) + (GmsCoreConstants.PERMISSIONS + GmsCoreConstants.ACTIONS + GmsCoreConstants.AUTHORITIES)
            .associateWith { it.replace("com.google", GMS_CORE_VENDOR_GROUP_ID) }

        fun contentUriReplacement(string: String): String? {
            for (authority in GmsCoreConstants.AUTHORITIES) {
                val prefix = "content://$authority"
                if (string.startsWith(prefix)) {
                    return "content://" + authority.replace("com.google", GMS_CORE_VENDOR_GROUP_ID) +
                        string.removePrefix(prefix)
                }
            }
            return null
        }

        fun replaceStrings(classDefs: Collection<ClassDef>, replacement: (String) -> String?) {
            classDefs.forEach { classDef ->
                mutableClassDefBy(classDef).methods.forEach { method ->
                    val instructions = method.implementation?.instructions?.toList() ?: return@forEach
                    instructions.forEachIndexed { index, instruction ->
                        if (instruction.opcode != Opcode.CONST_STRING && instruction.opcode != Opcode.CONST_STRING_JUMBO) {
                            return@forEachIndexed
                        }
                        val string = ((instruction as ReferenceInstruction).reference as StringReference).string
                        val replaced = replacement(string) ?: return@forEachIndexed
                        method.replaceInstruction(
                            index,
                            BuilderInstruction21c(
                                Opcode.CONST_STRING,
                                (instruction as OneRegisterInstruction).registerA,
                                ImmutableStringReference(replaced),
                            ),
                        )
                    }
                }
            }
        }

        exactReplacements.forEach { (from, to) ->
            replaceStrings(classDefByStrings(from)) { string -> to.takeIf { string == from } }
        }
        replaceStrings(classDefByStrings("content://", StringComparisonType.STARTS_WITH)) { contentUriReplacement(it) }

        resourceXml("AndroidManifest.xml").use { manifest ->
            // GCM permissions and actions of Google Play services.
            manifest.elements().forEach { element ->
                element.attributeNames.toList().forEach { name ->
                    val value = element.attribute(name) ?: return@forEach
                    val replaced = value.replace("com.google.android.c2dm", "$GMS_CORE_VENDOR_GROUP_ID.android.c2dm")
                    if (replaced != value) element.setAttribute(name, replaced)
                }
            }

            // GmsCore reports the original package name and signature to Google.
            val application = manifest.elements("application").first()
            application.appendChild("meta-data") {
                setAttribute("android:name", "$GMS_CORE_VENDOR_GROUP_ID.android.gms.SPOOFED_PACKAGE_NAME")
                setAttribute("android:value", AppCompatibilities.YOUTUBE_PACKAGE)
            }
            application.appendChild("meta-data") {
                setAttribute("android:name", "$GMS_CORE_VENDOR_GROUP_ID.android.gms.SPOOFED_PACKAGE_SIGNATURE")
                setAttribute("android:value", YOUTUBE_PACKAGE_SIGNATURE)
            }
            application.appendChild("meta-data") {
                setAttribute("android:name", "$GMS_CORE_VENDOR_GROUP_ID.MICROG_PACKAGE_NAME")
                setAttribute("android:value", "$GMS_CORE_VENDOR_GROUP_ID.android.gms")
            }

            // Android 11+ only lets the app bind to packages it declares in <queries>.
            val queries = manifest.elements("queries").firstOrNull()
                ?: manifest.root.appendChild("queries")
            queries.appendChild("package") {
                setAttribute("android:name", "$GMS_CORE_VENDOR_GROUP_ID.android.gms")
            }
        }
    }
}

/**
 * Permissions, intent actions and content provider authorities of Google Play services that
 * GmsCore provides under its own package prefix. Copied from Morphe's GmsCore support patch.
 */
private object GmsCoreConstants {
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
