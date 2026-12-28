/*
 * Adapted from Morphe Patches shared/misc/gms/MicroGSupportPatch.kt:
 * https://github.com/MorpheApp/morphe-patches
 */

package app.morphe.patches.splitwise.misc.gms

import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.InstallerType
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchAvailability
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.replaceStrings
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.string
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.all.misc.gms.gmsCorePackageQueriesPatch
import app.morphe.patches.shared.Constants as AppConstants
import app.morphe.patches.shared.misc.gms.CredentialProviderFrameworkImplFingerprint
import app.morphe.patches.shared.misc.gms.CredentialProviderPlayServicesImplFingerprint
import app.morphe.patches.shared.misc.gms.CredentialProviderPlayServicesImplMinApkFingerprint
import app.morphe.patches.shared.misc.gms.GMS_CORE_EXTENSION_CLASS
import app.morphe.patches.shared.misc.gms.GmsConstants
import app.morphe.patches.shared.misc.gms.GmsCoreSupportVendorFingerprint
import app.morphe.patches.shared.misc.gms.GoogleApiAvailabilityLightDefaultFingerprint
import app.morphe.patches.shared.misc.gms.GoogleApiAvailabilityLightFingerprint
import app.morphe.patches.shared.misc.gms.GooglePlayServicesUtilLightFingerprint
import app.morphe.patches.shared.misc.gms.GooglePlayUtilityFingerprint
import app.morphe.patches.shared.misc.gms.LEGACY_GSI_EXTENSION_CLASS
import app.morphe.patches.shared.misc.gms.LegacyGsiServerClientIdFingerprint
import app.morphe.patches.shared.misc.gms.ServiceCheckFingerprint
import app.morphe.patches.splitwise.misc.gms.Constants.GMS_CORE_VENDOR_GROUP_ID
import app.morphe.patches.splitwise.misc.gms.Constants.MORPHE_SPLITWISE_PACKAGE_NAME
import app.morphe.patches.splitwise.misc.gms.Constants.SPLITWISE_PACKAGE_NAME
import app.morphe.patches.splitwise.misc.gms.Constants.SPLITWISE_PACKAGE_SIGNATURE
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.value.StringEncodedValue
import com.android.tools.smali.dexlib2.util.MethodUtil
import java.util.logging.Logger

private val logger = Logger.getLogger(Patch::class.java.name)

private val VALID_PACKAGE_NAME_REGEX = Regex("^[a-zA-Z][a-zA-Z0-9_]*(\\.[a-zA-Z][a-zA-Z0-9_]*)+$")

private const val DEFAULT_SPLASH_ACTIVITY =
    "com.Splitwise.SplitwiseMobile.views.SplitwiseSplashScreen"

private const val LEGACY_GSI_ACTIVITY_NAME =
    "app.morphe.extension.shared.patches.LegacyGoogleSignInActivity"

private const val SPLITWISE_GOOGLE_SIGN_IN_SERVICE_CLASS =
    "Lcom/Splitwise/SplitwiseMobile/features/login/CredentialManagerGoogleSignInService;"

private const val SIGN_IN_CANCELLED_CLASS =
    "Lcom/Splitwise/SplitwiseMobile/features/login/GoogleSignInService\$SignInResult\$SignInCancelled;"

private const val DEFAULT_SERVER_CLIENT_ID = "914255498415"

private var launcherActivityClassName: String? = null

@Suppress("unused")
val gmsCoreSupportPatch = patch(
    name = "GmsCore support",
    description = "Allows Splitwise to work without root and use Google login by using a different " +
        "package name with GmsCore (MicroG) instead of Google Play Services.",
    default = true,
) {
    compatibleWith(AppConstants.SPLITWISE)

    availability { installer, _ ->
        when (installer) {
            InstallerType.MOUNT -> PatchAvailability.UNAVAILABLE
            InstallerType.STANDARD, InstallerType.SHIZUKU -> PatchAvailability.ENABLED
        }
    }

    val packageNameOption = stringOption(
        key = "packageName",
        default = MORPHE_SPLITWISE_PACKAGE_NAME,
        values = mapOf(
            "Default" to MORPHE_SPLITWISE_PACKAGE_NAME,
            "Original" to SPLITWISE_PACKAGE_NAME,
        ),
        title = "Package name",
        description = "Package name for the patched Splitwise app. " +
            "Morphe MicroG requires names starting with \"$GMS_CORE_VENDOR_GROUP_ID.\" " +
            "unless keeping the original package name.",
        required = true,
    ) { value ->
        value != null && value.matches(VALID_PACKAGE_NAME_REGEX)
    }

    dependsOn(gmsCorePackageQueriesPatch)

    extendWith("extensions/extension.mpe")

    execute {
        val fromPackageName = SPLITWISE_PACKAGE_NAME
        val toPackageName = packageNameOption.value!!
        val gmsCorePackageName = "$GMS_CORE_VENDOR_GROUP_ID.android.gms"

        // 1. Patch AndroidManifest.xml (package name, authorities, permissions, spoofing metadata, queries).
        resourceXml("AndroidManifest.xml").use { manifest ->
            fun resolveName(rawName: String?): String? {
                if (rawName.isNullOrBlank()) return null
                return when {
                    rawName.startsWith('.') -> fromPackageName + rawName
                    !rawName.contains('.') -> "$fromPackageName.$rawName"
                    else -> rawName
                }
            }

            launcherActivityClassName =
                manifest.elements("activity").firstOrNull { element ->
                    element.elements("intent-filter").any { filter ->
                        filter.elements("action").any {
                            it.attribute("android:name") == "android.intent.action.MAIN"
                        } && filter.elements("category").any {
                            it.attribute("android:name") == "android.intent.category.LAUNCHER"
                        }
                    }
                }?.let {
                    resolveName(it.attribute("android:name"))
                } ?: manifest.elements("activity-alias").firstOrNull { element ->
                    element.elements("intent-filter").any { filter ->
                        filter.elements("action").any {
                            it.attribute("android:name") == "android.intent.action.MAIN"
                        } && filter.elements("category").any {
                            it.attribute("android:name") == "android.intent.category.LAUNCHER"
                        }
                    }
                }?.let {
                    resolveName(it.attribute("android:targetActivity"))
                }

            val transformations = mapOf(
                "$fromPackageName.permission.C2D_MESSAGE" to "$toPackageName.permission.C2D_MESSAGE",
                "$fromPackageName.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION" to
                    "$toPackageName.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION",
                "com.google.android.c2dm" to "$GMS_CORE_VENDOR_GROUP_ID.android.c2dm",
                "com.google.android.libraries.photos.api.mars" to
                    "$GMS_CORE_VENDOR_GROUP_ID.android.apps.photos.api.mars",
            )

            // Replace package name, provider authorities, and GMS permission/provider names.
            manifest.elements().forEach { element ->
                element.attributeNames.forEach attributes@{ attrName ->
                    val value = element.attribute(attrName) ?: return@attributes
                    var replaced = if (
                        (attrName == "package" || attrName == "android:authorities") &&
                        value.startsWith(fromPackageName)
                    ) {
                        toPackageName + value.removePrefix(fromPackageName)
                    } else {
                        value
                    }
                    transformations.forEach { (from, to) -> replaced = replaced.replace(from, to) }
                    if (replaced != value) element.setAttribute(attrName, replaced)
                }
            }

            // Ensure GmsCore spoofing metadata is declared on <application>.
            val application = manifest.elements("application").first()
            application.appendChild("meta-data") {
                setAttribute("android:name", "$GMS_CORE_VENDOR_GROUP_ID.android.gms.SPOOFED_PACKAGE_NAME")
                setAttribute("android:value", fromPackageName)
            }
            application.appendChild("meta-data") {
                setAttribute(
                    "android:name",
                    "$GMS_CORE_VENDOR_GROUP_ID.android.gms.SPOOFED_PACKAGE_SIGNATURE",
                )
                setAttribute("android:value", SPLITWISE_PACKAGE_SIGNATURE)
            }

            // Register translucent bridge activity for legacy GoogleSignInClient (Morphe MicroG 8.0).
            val hasLegacyGsiActivity = application.elements("activity").any {
                it.attribute("android:name") == LEGACY_GSI_ACTIVITY_NAME
            }
            if (!hasLegacyGsiActivity) {
                application.appendChild("activity") {
                    setAttribute("android:name", LEGACY_GSI_ACTIVITY_NAME)
                    setAttribute("android:exported", "false")
                    setAttribute("android:excludeFromRecents", "true")
                    setAttribute("android:theme", "@android:style/Theme.Translucent.NoTitleBar")
                }
            }

            // Make Morphe MicroG visible on Android 11+.
            val existingQueries = manifest.elements("queries").firstOrNull()
            if (existingQueries != null) {
                val hasGmsQuery = existingQueries.elements("package").any {
                    it.attribute("android:name") == gmsCorePackageName
                }
                if (!hasGmsQuery) {
                    existingQueries.appendChild("package") {
                        setAttribute("android:name", gmsCorePackageName)
                    }
                }
            } else {
                manifest.root.appendChild("queries") {
                    appendChild("package") {
                        setAttribute("android:name", gmsCorePackageName)
                    }
                }
            }
        }

        // 2. Bypass Google Play Services availability checks BEFORE replaceStrings rewrites
        //    "com.google.android.gms".
        var availabilityPatched = false
        listOf(
            "GooglePlayServicesUtilLight" to GooglePlayServicesUtilLightFingerprint,
            "GoogleApiAvailabilityLight(Context, Int)" to GoogleApiAvailabilityLightFingerprint,
            "GoogleApiAvailabilityLight(Context)" to GoogleApiAvailabilityLightDefaultFingerprint,
        ).forEach { (label, fp) ->
            fp.matchOrNull()?.method?.let {
                it.returnEarly(0)
                availabilityPatched = true
                logger.info("$label.isGooglePlayServicesAvailable bypassed.")
            }
        }
        if (!availabilityPatched) {
            GooglePlayUtilityFingerprint.matchOrNull()?.method?.let {
                it.returnEarly(0)
                availabilityPatched = true
                logger.info("GooglePlayUtilityFingerprint matched and bypassed.")
            } ?: logger.warning("No Google Play Services availability check matched; availability override skipped.")
        }

        ServiceCheckFingerprint.matchOrNull()?.method?.let {
            it.returnEarly()
            logger.info("ServiceCheckFingerprint matched and bypassed.")
        } ?: logger.warning("ServiceCheckFingerprint did not match; skipping service check override.")

        // 3. Route Android 14+ Credential Manager away from the OS framework provider
        //    (real Google Play Services) and disable newer identitycredentials APIs
        //    (unsupported by Morphe MicroG 8.0).
        CredentialProviderFrameworkImplFingerprint.matchOrNull()?.method?.let {
            it.returnEarly(false)
            logger.info("CredentialProviderFrameworkImpl.isAvailableOnDevice bypassed.")
        } ?: logger.warning(
            "CredentialProviderFrameworkImpl did not match; skipping CredentialManager framework override."
        )

        var playServicesProviderPatched = false
        CredentialProviderPlayServicesImplFingerprint.matchOrNull()?.method?.let {
            it.returnEarly(true)
            playServicesProviderPatched = true
            logger.info("CredentialProviderPlayServicesImpl.isAvailableOnDevice() forced true.")
        }
        CredentialProviderPlayServicesImplMinApkFingerprint.matchOrNull()?.method?.let {
            // Returning false skips GetDigitalCredentialController, GetRestoreCredentialController,
            // and GetCredentialController (identitycredentials.service.START), which fail on Morphe MicroG 8.0.
            it.returnEarly(false)
            playServicesProviderPatched = true
            logger.info("CredentialProviderPlayServicesImpl.isAvailableOnDevice(Int) forced false.")
        }
        if (!playServicesProviderPatched) {
            logger.warning(
                "CredentialProviderPlayServicesImpl.isAvailableOnDevice did not match."
            )
        }

        // Ensure CredentialProviderFactory falls back to the pre-U Play Services provider on API 34+.
        val factoryClass = classDefByOrNull("Landroidx/credentials/CredentialProviderFactory;")
        if (factoryClass != null) {
            val mutableFactory = mutableClassDefBy(factoryClass)
            mutableFactory.methods.filter {
                it.name == "getBestAvailableProvider" && !it.name.contains('$')
            }.forEach { method ->
                val params = method.parameterTypes.joinToString(",")
                if (
                    method.returnType == "Landroidx/credentials/CredentialProvider;" &&
                    method.parameterTypes.lastOrNull() == "Z" &&
                    method.implementation != null
                ) {
                    val isStatic = AccessFlags.STATIC.isSet(method.accessFlags)
                    val pSlot = (if (isStatic) 0 else 1) +
                        method.parameterTypes.dropLast(1).sumOf { if (it == "J" || it == "D") 2 else 1 }
                    method.addInstruction(0, "const/16 p$pSlot, 0x1")
                    logger.info("CredentialProviderFactory.getBestAvailableProvider($params) fallback forced.")
                } else {
                    logger.info("CredentialProviderFactory.getBestAvailableProvider($params) -> ${method.returnType}")
                }
            }
        } else {
            logger.warning("CredentialProviderFactory class not found.")
        }

        // 4. Rewrite Google Play Services bytecode strings and content:// URIs to GmsCore.
        val exactReplacements = listOf(
            "com.google" to GMS_CORE_VENDOR_GROUP_ID,
            "com.google.android.gms" to gmsCorePackageName,
            "$fromPackageName.SuggestionProvider" to "$toPackageName.SuggestionProvider",
            "$fromPackageName.fileprovider" to "$toPackageName.fileprovider",
        ) + (GmsConstants.PERMISSIONS + GmsConstants.ACTIONS + GmsConstants.AUTHORITIES).map { entry ->
            entry to entry.replace("com.google", GMS_CORE_VENDOR_GROUP_ID)
        }

        replaceStrings(exactReplacements.map { (from, to) -> string(from) to to })

        val authorityUriPrefixes = GmsConstants.AUTHORITIES.map { it to "content://$it" }
        replaceStrings(string("content://", StringComparisonType.STARTS_WITH)) { _, _, value ->
            for ((_, uriPrefix) in authorityUriPrefixes) {
                if (value.startsWith(uriPrefix)) {
                    return@replaceStrings value.replace(
                        uriPrefix,
                        uriPrefix.replace("com.google", GMS_CORE_VENDOR_GROUP_ID),
                    )
                }
            }
            null
        }

        // 5. Configure the vendor group ID and server client ID inside the injected extension.
        GmsCoreSupportVendorFingerprint.method.returnEarly(GMS_CORE_VENDOR_GROUP_ID)

        // 5b. Bridge Splitwise's CredentialManagerGoogleSignInService to legacy GoogleSignInClient
        //     (com.google.android.gms.auth.GOOGLE_SIGN_IN / auth.api.signin.service.START)
        //     because Morphe MicroG 8.0 does not implement identitycredentials / One Tap Identity sign-in.
        val signInServiceClass = classDefByOrNull(SPLITWISE_GOOGLE_SIGN_IN_SERVICE_CLASS)
        if (signInServiceClass != null) {
            val serverClientId = signInServiceClass.staticFields
                .firstOrNull { it.name == "SERVER_ID" }
                ?.initialValue
                ?.let { it as? StringEncodedValue }
                ?.value
                ?: DEFAULT_SERVER_CLIENT_ID

            LegacyGsiServerClientIdFingerprint.method.returnEarly(serverClientId)

            val mutableService = mutableClassDefBy(signInServiceClass)
            mutableService.methods.forEach { method ->
                when (method.name) {
                    "signInWithGoogle" -> {
                        if (
                            method.parameterTypes == listOf(
                                "Landroid/app/Activity;",
                                "Lkotlin/coroutines/Continuation;",
                            )
                        ) {
                            method.addInstruction(
                                0,
                                "invoke-static { p1, p2 }, $LEGACY_GSI_EXTENSION_CLASS->" +
                                    "startSignIn(Landroid/app/Activity;Ljava/lang/Object;)Ljava/lang/Object;",
                            )
                            method.addInstruction(1, "move-result-object v0")
                            method.addInstruction(2, "return-object v0")
                            logger.info("CredentialManagerGoogleSignInService.signInWithGoogle bridged to legacy GoogleSignIn (serverClientId=$serverClientId).")
                        }
                    }

                    "attemptSeamlessSignIn" -> {
                        if (
                            method.parameterTypes == listOf(
                                "Landroid/app/Activity;",
                                "Lkotlin/coroutines/Continuation;",
                            )
                        ) {
                            method.addInstruction(0, "sget-object v0, $SIGN_IN_CANCELLED_CLASS->INSTANCE:$SIGN_IN_CANCELLED_CLASS")
                            method.addInstruction(1, "return-object v0")
                            logger.info("CredentialManagerGoogleSignInService.attemptSeamlessSignIn bypassed.")
                        }
                    }

                    "clearCredentialState" -> {
                        if (method.parameterTypes == listOf("Lkotlin/coroutines/Continuation;")) {
                            method.addInstruction(0, "sget-object v0, Lkotlin/Unit;->INSTANCE:Lkotlin/Unit;")
                            method.addInstruction(1, "return-object v0")
                            logger.info("CredentialManagerGoogleSignInService.clearCredentialState bypassed.")
                        }
                    }
                }
            }
        } else {
            logger.warning("CredentialManagerGoogleSignInService not found; legacy GoogleSignIn bridge skipped.")
        }

        // 6. Hook the launcher activity's onCreate(Bundle) to verify MicroG at startup.
        val targetActivity = launcherActivityClassName ?: DEFAULT_SPLASH_ACTIVITY
        var hooked = false
        var type: String? = "L${targetActivity.replace('.', '/')};"
        while (type != null) {
            if (
                type.startsWith("Landroid/") ||
                type.startsWith("Landroidx/") ||
                type.startsWith("Ljava/") ||
                type.startsWith("Lkotlin/")
            ) {
                break
            }

            val classDef = classDefByOrNull(type) ?: break
            val onCreate = classDef.methods.firstOrNull {
                it.name == "onCreate" &&
                    it.parameterTypes.size == 1 &&
                    it.parameterTypes[0] == "Landroid/os/Bundle;" &&
                    it.returnType == "V"
            }
            if (onCreate != null) {
                mutableClassDefBy(classDef).methods.first {
                    MethodUtil.methodSignaturesMatch(it, onCreate)
                }.addInstruction(
                    0,
                    "invoke-static { p0 }, $GMS_CORE_EXTENSION_CLASS->" +
                        "checkGmsCore(Landroid/app/Activity;)V",
                )
                hooked = true
                break
            }
            type = classDef.superclass
        }
        if (!hooked) {
            logger.warning(
                "Could not locate onCreate(Bundle) on launcher activity '$targetActivity'; " +
                    "startup MicroG check will be skipped."
            )
        }
    }
}
