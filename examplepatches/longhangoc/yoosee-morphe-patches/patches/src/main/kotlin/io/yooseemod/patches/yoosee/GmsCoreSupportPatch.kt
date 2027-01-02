package io.yooseemod.patches.yoosee

import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.replaceStrings
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.string
import io.yooseemod.patches.shared.Constants.COMPATIBILITY_YOOSEE
import io.yooseemod.patches.shared.Constants.EXTENSION_CLASS

private const val FROM_PACKAGE_NAME = "com.yoosee"
private const val DEFAULT_CLONE_PACKAGE_NAME = "app.morphe.com.yoosee"

// Verified via apksigner from com.yoosee 6.48.1 base APK
private const val SPOOFED_PACKAGE_SIGNATURE = "e93f3b95893e95674539c033f012746e019465be"

// Morphe MicroG-RE 8.0+ vendor group ID
private const val GMS_CORE_VENDOR_GROUP_ID = "app.morphe"

private val GMS_PERMISSIONS = setOf(
    "com.google.android.c2dm.permission.RECEIVE",
    "com.google.android.c2dm.permission.SEND",
    "com.google.android.gms.auth.api.signin.permission.REVOCATION_NOTIFICATION",
    "com.google.android.gms.auth.permission.GOOGLE_ACCOUNT_CHANGE",
    "com.google.android.gms.permission.AD_ID",
    "com.google.android.providers.gsf.permission.READ_GSERVICES",
    "com.google.android.providers.gsf.permission.WRITE_GSERVICES",
)

private val GMS_ACTIONS = setOf(
    "com.google.android.c2dm.intent.RECEIVE",
    "com.google.android.c2dm.intent.REGISTER",
    "com.google.android.c2dm.intent.REGISTRATION",
    "com.google.android.gms.accountsettings.action.VIEW_SETTINGS",
    "com.google.android.gms.auth.APISERVICE_START",
    "com.google.android.gms.auth.ACCOUNT_DATA_SERVICE_START",
    "com.google.android.gms.auth.GOOGLE_SIGN_IN",
    "com.google.android.gms.auth.NO_IMPL",
    "com.google.android.gms.auth.account.authapi.START",
    "com.google.android.gms.auth.account.workaccount.START",
    "com.google.android.gms.auth.api.credentials.PICKER",
    "com.google.android.gms.auth.api.credentials.service.START",
    "com.google.android.gms.auth.api.fallback",
    "com.google.android.gms.auth.api.identity.service.authorization.START",
    "com.google.android.gms.auth.api.identity.service.credentialsaving.START",
    "com.google.android.gms.auth.api.identity.service.signin.START",
    "com.google.android.gms.auth.api.signin.RevocationBoundService",
    "com.google.android.gms.auth.api.signin.service.START",
    "com.google.android.gms.auth.be.appcert.AppCertService",
    "com.google.android.gms.auth.login.LOGIN",
    "com.google.android.gms.auth.service.START",
    "com.google.android.gms.chimera",
    "com.google.android.gms.cloudmessaging.FINISHED_AFTER_HANDLED",
    "com.google.android.gms.common.account.CHOOSE_ACCOUNT",
    "com.google.android.gms.common.service.START",
    "com.google.android.gms.common.telemetry.service.START",
    "com.google.android.gms.credential.manager.service.firstparty.START",
    "com.google.android.gms.identitycredentials.service.START",
    "com.google.android.gms.measurement.START",
    "com.google.android.gms.phenotype.service.START",
    "com.google.android.gms.signin.service.START",
)

private val GMS_AUTHORITIES = setOf(
    "com.google.android.gms.auth.accounts",
    "com.google.android.gms.chimera",
    "com.google.android.gms.phenotype",
    "com.google.android.gsf.gservices",
    "com.google.settings",
)

@Suppress("unused")
val gmsCoreSupportPatch = patch(
    name = "GmsCore support",
    description = "Redirects Google Play Services & Google Sign-In (AndroidX Credential Manager -> IdentitySignInService) to Morphe MicroG-RE (app.morphe.android.gms) with signature spoofing.",
    default = true
) {
    compatibleWith(COMPATIBILITY_YOOSEE)

    dependsOn(yooseeModSettingsPatch)

    val packageNameOption by stringOption(
        key = "packageName",
        default = DEFAULT_CLONE_PACKAGE_NAME,
        title = "Package name",
        description = "Target package name when patching. Keep 'app.morphe.com.yoosee' to install alongside the official Yoosee app, or set to 'com.yoosee' to replace it."
    )

    execute {
        val rawPackageName = packageNameOption?.trim().takeUnless { it.isNullOrEmpty() }
            ?: DEFAULT_CLONE_PACKAGE_NAME

        val toPackageName = if (
            rawPackageName == FROM_PACKAGE_NAME ||
            rawPackageName.startsWith("$GMS_CORE_VENDOR_GROUP_ID.")
        ) {
            rawPackageName
        } else {
            "$GMS_CORE_VENDOR_GROUP_ID.$rawPackageName"
        }

        // 1. Force Android 14+ (API 34+) CredentialManager to fall back from the OS Framework
        //    provider (which only talks to real Google Play Services) to CredentialProviderPlayServicesImpl,
        //    which binds to MicroG-RE's IdentitySignInService.
        CredentialProviderFactoryTryCreatePostUProviderFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return-object v0
            """
        )

        // 2. Accept Morphe MicroG-RE's signing certificate in GoogleSignatureVerifier.
        val returnTrueSmali = """
            const/4 v0, 0x1
            return v0
        """.trimIndent()

        listOf(
            GoogleSignatureVerifierZzaFingerprint,
            GoogleSignatureVerifierIsPublicSignedFingerprint,
            GoogleSignatureVerifierIsPackageSignedFingerprint,
            GoogleSignatureVerifierIsUidSignedFingerprint
        ).forEach { fp ->
            fp.method.addInstructions(0, returnTrueSmali)
        }

        // 3. Report Play Services as available (ConnectionResult.SUCCESS = 0) whenever
        //    app.morphe.android.gms is installed, bypassing versionCode/Play Store checks.
        GooglePlayServicesUtilIsAvailableFingerprint.method.addInstructions(
            0,
            """
                invoke-static { p0 }, $EXTENSION_CLASS->checkMicroGAvailable(Landroid/content/Context;)I
                move-result v0
                return v0
            """
        )

        // 3b. When the user taps Google Sign-In without Morphe MicroG-RE installed,
        //     show a clear dialog guiding them to download MicroG-RE instead of failing silently.
        ComposeGoogleLoginStrategyFingerprint.method.addInstructions(
            0,
            """
                invoke-virtual { p0 }, Lcom/jwkj/account/compose/thirdlogin/a;->d()Landroid/app/Activity;
                move-result-object v0
                invoke-static { v0 }, $EXTENSION_CLASS->ensureMicroGOrPrompt(Landroid/content/Context;)Z
                move-result v0
                if-nez v0, :morphe_microg_ok_compose
                sget-object v0, Lcom/yoosee/kmpbase/common/result/GWResult;->Companion:Lcom/yoosee/kmpbase/common/result/GWResult${'$'}Companion;
                new-instance v1, Ljava/lang/UnsupportedOperationException;
                const-string v2, "Morphe MicroG-RE is not installed"
                invoke-direct { v1, v2 }, Ljava/lang/UnsupportedOperationException;-><init>(Ljava/lang/String;)V
                invoke-virtual { v0, v1 }, Lcom/yoosee/kmpbase/common/result/GWResult${'$'}Companion;->failure(Ljava/lang/Throwable;)Lcom/yoosee/kmpbase/common/result/GWResult;
                move-result-object v0
                invoke-virtual { p0, v0 }, Lcom/jwkj/account/compose/thirdlogin/a;->b(Lcom/yoosee/kmpbase/common/result/GWResult;)V
                return-void
                :morphe_microg_ok_compose
                nop
            """
        )

        LegacyGoogleLoginStrategyFingerprint.method.addInstructions(
            0,
            """
                invoke-static { p1 }, $EXTENSION_CLASS->ensureMicroGOrPrompt(Landroid/content/Context;)Z
                move-result v0
                if-nez v0, :morphe_microg_ok_legacy
                invoke-interface { p2 }, Lfk/a;->onCancel()V
                return-void
                :morphe_microg_ok_legacy
                nop
            """
        )

        // 4. Rewrite GMS / C2DM / Auth / Identity strings inside DEX bytecode.
        val exactReplacements = listOf(
            "com.google" to GMS_CORE_VENDOR_GROUP_ID,
            "com.google.android.gms" to "$GMS_CORE_VENDOR_GROUP_ID.android.gms",
            "com.google.android.c2dm" to "$GMS_CORE_VENDOR_GROUP_ID.android.c2dm",
            "$FROM_PACKAGE_NAME.fileprovider" to "$toPackageName.fileprovider",
            "$FROM_PACKAGE_NAME.SensorsDataContentProvider" to "$toPackageName.SensorsDataContentProvider",
        ) + (GMS_PERMISSIONS + GMS_ACTIONS + GMS_AUTHORITIES).map { fromString ->
            fromString to fromString.replace("com.google", GMS_CORE_VENDOR_GROUP_ID)
        }

        replaceStrings(
            exactReplacements.map { (fromString, toString) -> string(fromString) to toString }
        )

        val authoritiesPrefix = GMS_AUTHORITIES.map { it to "content://$it" }
        replaceStrings(string("content://", StringComparisonType.STARTS_WITH)) { _, _, value ->
            for ((authority, uriPrefix) in authoritiesPrefix) {
                if (value.startsWith(uriPrefix)) {
                    return@replaceStrings value.replace(
                        uriPrefix,
                        "content://${authority.replace("com.google", GMS_CORE_VENDOR_GROUP_ID)}"
                    )
                }
            }
            null
        }

        // 5. Patch AndroidManifest.xml (package rename, C2DM/GMS rewrite, MicroG queries, signature spoofing).
        val manifestTransforms = mapOf(
            "$FROM_PACKAGE_NAME.permission.C2D_MESSAGE" to "$toPackageName.permission.C2D_MESSAGE",
            "$FROM_PACKAGE_NAME.push.permission.MESSAGE" to "$toPackageName.push.permission.MESSAGE",
            "$FROM_PACKAGE_NAME.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION" to "$toPackageName.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION",
            "com.google.android.c2dm" to "$GMS_CORE_VENDOR_GROUP_ID.android.c2dm",
        )

        resourceXml("AndroidManifest.xml").use { manifest ->
            manifest.elements().forEach { element ->
                element.attributeNames.forEach attributes@{ name ->
                    val value = element.attribute(name) ?: return@attributes
                    var replaced = if (
                        (name == "package" || name == "android:authorities") &&
                        value.startsWith(FROM_PACKAGE_NAME)
                    ) {
                        toPackageName + value.removePrefix(FROM_PACKAGE_NAME)
                    } else {
                        value
                    }
                    manifestTransforms.forEach { (from, to) ->
                        replaced = replaced.replace(from, to)
                    }
                    if (replaced != value) {
                        element.setAttribute(name, replaced)
                    }
                }
            }

            // Declare MicroG-RE package visibility for Android 11+.
            val queries = manifest.elements("queries").firstOrNull()
                ?: manifest.elements("manifest").first().appendChild("queries")
            queries.appendChild("package") {
                setAttribute("android:name", "$GMS_CORE_VENDOR_GROUP_ID.android.gms")
            }

            // Add spoofing metadata expected by Morphe MicroG-RE.
            val application = manifest.elements("application").first()
            application.appendChild("meta-data") {
                setAttribute("android:name", "$GMS_CORE_VENDOR_GROUP_ID.android.gms.SPOOFED_PACKAGE_NAME")
                setAttribute("android:value", FROM_PACKAGE_NAME)
            }
            application.appendChild("meta-data") {
                setAttribute("android:name", "$GMS_CORE_VENDOR_GROUP_ID.android.gms.SPOOFED_PACKAGE_SIGNATURE")
                setAttribute("android:value", SPOOFED_PACKAGE_SIGNATURE)
            }
        }
    }
}
