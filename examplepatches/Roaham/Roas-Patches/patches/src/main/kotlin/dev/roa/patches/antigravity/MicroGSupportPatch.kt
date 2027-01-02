package dev.roa.patches.antigravity

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.replaceStrings
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.string
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.all.misc.gms.gmsCorePackageQueriesPatch
import com.android.tools.smali.dexlib2.AccessFlags
import dev.roa.patches.shared.Constants.COMPATIBILITY_ANTIGRAVITY

private const val ORIGINAL_PACKAGE_NAME = "com.google.android.apps.antigravity"
private const val DEFAULT_TARGET_PACKAGE_NAME = "app.morphe.android.apps.antigravity"
private const val SPOOFED_PACKAGE_SIGNATURE = "23508e20330e66922857b7be3ad8a227a147ff11"
private const val MICROG_EXTENSION_CLASS = "Ldev/roa/extension/antigravity/MicroGSupport;"

internal object GooglePlayUtilityFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "I",
    parameters = listOf("L", "I"),
    filters = listOf(
        string("MetadataValueReader"),
        string("This should never happen."),
        string("com.google.android.gms"),
    ),
)

internal object ServiceCheckFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    parameters = listOf("L", "I"),
    strings = listOf("Google Play Services not available"),
)

internal object GoogleSignatureVerifierPackageInfoFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = listOf("Landroid/content/pm/PackageInfo;", "Z"),
    strings = listOf("com.android.vending", "com.google.android.gms"),
)

internal object MicroGVendorGroupIdFingerprint : Fingerprint(
    definingClass = MICROG_EXTENSION_CLASS,
    name = "getGmsCoreVendorGroupId",
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
)

private val GMS_PERMISSIONS = setOf(
    "com.google.android.c2dm.permission.RECEIVE",
    "com.google.android.c2dm.permission.SEND",
    "com.google.android.providers.gsf.permission.READ_GSERVICES",
    "com.google.android.googleapps.permission.GOOGLE_AUTH",
    "com.google.android.googleapps.permission.GOOGLE_AUTH.cp",
    "com.google.android.googleapps.permission.GOOGLE_AUTH.local",
    "com.google.android.googleapps.permission.GOOGLE_AUTH.mail",
    "com.google.android.googleapps.permission.GOOGLE_AUTH.writely",
    "com.google.android.gtalkservice.permission.GTALK_SERVICE",
    "com.google.android.gms.permission.AD_ID",
)

private val GMS_ACTIONS = setOf(
    "com.google.android.c2dm.intent.RECEIVE",
    "com.google.android.c2dm.intent.REGISTER",
    "com.google.android.c2dm.intent.UNREGISTER",
    "com.google.android.c2dm.intent.REGISTRATION",
    "com.google.iid.TOKEN_REQUEST",
    "com.google.android.gsf.action.GET_GLS",
    "com.google.android.gms.auth.aang.events.services.START",
    "com.google.android.gms.auth.service.START",
    "com.google.android.gms.auth.account.data.service.START",
    "com.google.android.gms.auth.account.authapi.START",
    "com.google.android.gms.auth.api.signin.service.START",
    "com.google.android.gms.auth.api.identity.service.signin.START",
    "com.google.android.gms.auth.api.identity.service.authorization.START",
    "com.google.android.gms.auth.api.identity.service.credentialsaving.START",
    "com.google.android.gms.signin.service.START",
    "com.google.android.gms.accounts.ACCOUNT_SERVICE",
    "com.google.android.gms.accountsettings.action.VIEW_SETTINGS",
    "com.google.android.gms.mdisync.service.START",
    "com.google.android.gms.inappreach.service.START",
    "com.google.android.mobstore.service.START",
    "com.google.android.gms.phenotype.service.START",
    "com.google.android.gms.phenotype.UPDATE",
    "com.google.android.gms.chimera.container.moduleinstall.ModuleInstallService.START",
    "com.google.android.gms.audit.service.START",
    "com.google.android.gms.clearcut.service.START",
    "com.google.android.gms.common.telemetry.service.START",
    "com.google.android.gms.common.telemetry.notification.service.START",
    "com.google.android.gms.common.telemetry.throttling.service.START",
    "com.google.android.gms.droidguard.service.START",
    "com.google.android.gms.people.service.START",
    "com.google.android.gms.people.contactssync.service.START",
    "com.google.android.gms.people.contactssync.service.THIRD_PARTY_START",
    "com.google.android.gms.pseudonymous.service.START",
    "com.google.android.gms.usagereporting.service.START",
    "com.google.android.gms.fonts.service.START",
    "com.google.android.gms.common.account.CHOOSE_ACCOUNT",
    "com.google.android.gms.common.service.START",
)

private val GMS_AUTHORITIES = setOf(
    "com.google.android.gms.auth.accounts",
    "com.google.android.gms.auth.accountstate",
    "com.google.android.gms.chimera",
    "com.google.android.gms.fonts",
    "com.google.android.gms.phenotype",
    "com.google.android.gsf.gservices",
    "com.google.android.gsf.subscribedfeeds",
    "com.google.settings",
)

private val COMPONENT_TAGS = setOf(
    "application",
    "activity",
    "activity-alias",
    "service",
    "receiver",
    "provider",
)

@Suppress("unused")
val antigravityMicroGSupportPatch = patch(
    name = "MicroG support",
    description = "Routes Google Play Services and Google account auth calls in Google Antigravity to Morphe MicroG (8.0.2+ recommended for GoogleAuthAangService) with package signature spoofing.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_ANTIGRAVITY)

    extendWith("extensions/extension.mpe")

    dependsOn(gmsCorePackageQueriesPatch)

    val gmsCoreVendorGroupId by stringOption(
        key = "gmsCoreVendorGroupId",
        default = "app.morphe",
        values = mapOf(
            "Morphe MicroG (8.0+)" to "app.morphe",
            "ReVanced GmsCore" to "app.revanced",
        ),
        title = "MicroG / GmsCore vendor",
        description = "Package prefix of the installed GmsCore fork (app.morphe for Morphe MicroG 8.0+).",
        required = true,
    )

    val targetPackageName by stringOption(
        key = "packageName",
        default = DEFAULT_TARGET_PACKAGE_NAME,
        title = "Target package name",
        description = "Package name for the patched app (must start with app.morphe. for Morphe MicroG or match the original package name).",
        required = true,
    )

    execute {
        val vendor = gmsCoreVendorGroupId!!.trim()
        val rawTarget = targetPackageName!!.trim()
        val toPackageName = if (rawTarget == ORIGINAL_PACKAGE_NAME || rawTarget.startsWith("$vendor.")) {
            rawTarget
        } else {
            "$vendor.$rawTarget"
        }

        // 1. Bypass Play Services availability & signature verifier checks so Morphe MicroG is accepted cleanly.
        GooglePlayUtilityFingerprint.method.returnEarly(0)
        ServiceCheckFingerprint.matchOrNull()?.method?.returnEarly()
        GoogleSignatureVerifierPackageInfoFingerprint.matchOrNull()?.method?.returnEarly(true)
        MicroGVendorGroupIdFingerprint.method.returnEarly(vendor)

        // 2. Warn gently if MicroG isn't installed on launch.
        MobileMainActivityOnCreateFingerprint.method.addInstructions(
            0,
            "invoke-static { p0 }, $MICROG_EXTENSION_CLASS->checkMicroG(Landroid/app/Activity;)V",
        )

        // 3. Rewrite exact GMS / account / provider strings in DEX.
        val exactReplacements = mutableListOf(
            "com.google" to vendor,
            "com.google.android.gms" to "$vendor.android.gms",
        )
        if (toPackageName != ORIGINAL_PACKAGE_NAME) {
            listOf(
                ".workspace.files",
                ".shared.image",
                ".composer.camera",
                ".mlkitinitprovider",
                ".fileprovider",
            ).forEach { suffix ->
                exactReplacements.add("$ORIGINAL_PACKAGE_NAME$suffix" to "$toPackageName$suffix")
            }
        }
        (GMS_PERMISSIONS + GMS_ACTIONS + GMS_AUTHORITIES).forEach { fromStr ->
            exactReplacements.add(fromStr to fromStr.replace("com.google", vendor))
        }
        replaceStrings(exactReplacements.map { (fromStr, toStr) -> string(fromStr) to toStr })

        val authorityPrefixes = GMS_AUTHORITIES.map { it to "content://$it" }
        replaceStrings(string("content://", StringComparisonType.STARTS_WITH)) { _, _, str ->
            for ((authority, prefix) in authorityPrefixes) {
                if (str.startsWith(prefix)) {
                    return@replaceStrings str.replace(prefix, "content://${authority.replace("com.google", vendor)}")
                }
            }
            null
        }

        // 4. Patch AndroidManifest.xml: expand relative component names, update package/authorities/permissions,
        //    add Morphe MicroG spoofing metadata, and ensure <queries> exposes GmsCore on Android 11+.
        val manifestTransforms = mapOf(
            "$ORIGINAL_PACKAGE_NAME.permission.C2D_MESSAGE" to "$toPackageName.permission.C2D_MESSAGE",
            "$ORIGINAL_PACKAGE_NAME.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION" to "$toPackageName.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION",
            "com.google.android.c2dm" to "$vendor.android.c2dm",
            "com.google.android.providers.gsf" to "$vendor.android.providers.gsf",
        )

        resourceXml("AndroidManifest.xml").use { manifest ->
            // Expand leading-dot class names before changing manifest package.
            manifest.elements().forEach { elem ->
                if (elem.tag in COMPONENT_TAGS) {
                    val compName = elem.attribute("android:name")
                    if (compName != null && compName.startsWith(".")) {
                        elem.setAttribute("android:name", "$ORIGINAL_PACKAGE_NAME$compName")
                    }
                    val targetAct = elem.attribute("android:targetActivity")
                    if (targetAct != null && targetAct.startsWith(".")) {
                        elem.setAttribute("android:targetActivity", "$ORIGINAL_PACKAGE_NAME$targetAct")
                    }
                }
            }

            manifest.elements().forEach { elem ->
                elem.attributeNames.forEach attributes@{ attrName ->
                    val value = elem.attribute(attrName) ?: return@attributes
                    var replaced = value
                    if (toPackageName != ORIGINAL_PACKAGE_NAME && attrName == "package" && elem.tag == "manifest" && value == ORIGINAL_PACKAGE_NAME) {
                        replaced = toPackageName
                    } else if (toPackageName != ORIGINAL_PACKAGE_NAME && attrName == "android:authorities" && value.startsWith(ORIGINAL_PACKAGE_NAME)) {
                        replaced = toPackageName + value.removePrefix(ORIGINAL_PACKAGE_NAME)
                    } else if (attrName == "android:name" && (elem.tag == "permission" || elem.tag == "uses-permission" || elem.tag == "uses-permission-sdk-23")) {
                        manifestTransforms.forEach { (from, to) -> replaced = replaced.replace(from, to) }
                    } else if (attrName == "android:permission" || attrName == "android:readPermission" || attrName == "android:writePermission") {
                        manifestTransforms.forEach { (from, to) -> replaced = replaced.replace(from, to) }
                    } else if (attrName == "android:name" && elem.tag == "action") {
                        if (value in GMS_ACTIONS) {
                            replaced = value.replace("com.google", vendor)
                        }
                    }
                    if (replaced != value) {
                        elem.setAttribute(attrName, replaced)
                    }
                }
            }

            // MicroG's GoogleAuthAangService and AccountContentProvider require GET_ACCOUNTS on callers.
            val hasGetAccounts = manifest.elements("uses-permission")
                .any { it.attribute("android:name") == "android.permission.GET_ACCOUNTS" }
            if (!hasGetAccounts) {
                manifest.root.insertChild(0, "uses-permission") {
                    setAttribute("android:name", "android.permission.GET_ACCOUNTS")
                }
            }

            val application = manifest.elements("application").first()
            application.appendChild("meta-data") {
                setAttribute("android:name", "$vendor.android.gms.SPOOFED_PACKAGE_NAME")
                setAttribute("android:value", ORIGINAL_PACKAGE_NAME)
            }
            application.appendChild("meta-data") {
                setAttribute("android:name", "$vendor.android.gms.SPOOFED_PACKAGE_SIGNATURE")
                setAttribute("android:value", SPOOFED_PACKAGE_SIGNATURE)
            }

            val existingQueries = manifest.elements("queries").firstOrNull()
            val gmsPkg = "$vendor.android.gms"
            if (existingQueries != null) {
                val hasGms = existingQueries.elements("package").any { it.attribute("android:name") == gmsPkg }
                if (!hasGms) {
                    existingQueries.appendChild("package") {
                        setAttribute("android:name", gmsPkg)
                    }
                }
            } else {
                manifest.root.appendChild("queries") {
                    appendChild("package") {
                        setAttribute("android:name", gmsPkg)
                    }
                }
            }
        }
    }
}
