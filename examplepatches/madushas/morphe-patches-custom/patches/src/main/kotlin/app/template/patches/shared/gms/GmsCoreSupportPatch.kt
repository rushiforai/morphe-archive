package app.template.patches.shared.gms


import app.template.patches.shared.patchLog
import app.template.patches.shared.optionalMethod
import app.template.patches.shared.requireMethod
import app.template.patches.shared.stringConstantOrNull
import app.template.patches.shared.stringConstantReplacement
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.cert.autoSha1
import app.template.patches.shared.cert.extractApkCertificatePatch
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.ResourcePatchContext
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.Document
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderInstruction
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference
import org.w3c.dom.Element
import org.w3c.dom.Node
import java.net.URI

// Default vendor — Morphe MicroG 8.0+. Pass a different value for other forks
// (e.g. "app.revanced.android.gms" for MicroG 7.x).
const val DEFAULT_GMS_CORE_VENDOR = "app.morphe.android.gms"

/**
 * MicroG RE's GServicesProvider checks the caller's MANIFEST for this literal
 * Google-named permission ("callerHasReadPermissionRequested"); non-Google apps can
 * never satisfy its callerIsGoogle() signature allow-list, so this entry must survive
 * the vendor rewrite in the manifest. The DEX-side rewrite is unaffected.
 */
private const val GSF_READ_PERMISSION_LITERAL = "com.google.android.providers.gsf.permission.READ_GSERVICES"

// Derive the vendor group prefix for com.google.* rewrites
// e.g. "app.morphe.android.gms" → "app.morphe"
internal fun gmsVendorGroup(vendor: String): String = when {
    vendor.endsWith(".android.gms") -> vendor.removeSuffix(".android.gms")
    vendor.endsWith(".manager") -> vendor.removeSuffix(".manager")
    else -> vendor
}

/**
 * Permission name used by the selected GmsCore fork for its extended account access.
 * Historically this was hard-coded to app.revanced.gms.EXTENDED_ACCESS even when the
 * user selected a different vendor; derive it from the vendor group instead.
 * Stock Google GMS has no such permission, and MicroG uses org.microg.gms.
 */
internal fun gmsExtendedAccessPermission(vendor: String): String? = when {
    vendor == "com.google.android.gms" -> null
    vendor.startsWith("org.microg.gms") -> "org.microg.gms.EXTENDED_ACCESS"
    else -> "${gmsVendorGroup(vendor)}.gms.EXTENDED_ACCESS"
}

/**
 * Permissions the patched app must request for MicroG RE / a GmsCore fork.
 * Derived from the selected vendor so a renamed fork gets its own permission name.
 */
internal fun gmsMicroGPermissions(vendor: String): List<String> = buildList {
    // Older MicroG declared org.microg.gms.permission.FAKE_PACKAGE_SIGNATURE;
    // MicroG-RE 7.5.0 (app.revanced.android.gms 255070329) uses the platform
    // android.permission.FAKE_PACKAGE_SIGNATURE instead. Request both so the
    // spoof grant resolves on old and current MicroG builds.
    add("org.microg.gms.permission.FAKE_PACKAGE_SIGNATURE")
    add("android.permission.FAKE_PACKAGE_SIGNATURE")
    gmsExtendedAccessPermission(vendor)?.let(::add)
    add(GSF_READ_PERMISSION_LITERAL)
    add("${gmsVendorGroup(vendor)}.android.providers.gsf.permission.READ_GSERVICES")
}

/** c2dm authority replacement for custom vendors; stock/microg vendor names are left alone. */
internal fun gmsC2dmReplacement(vendor: String): String? =
    if (!vendor.contains("microg") && !vendor.startsWith("com.google")) {
        "${gmsVendorGroup(vendor)}.android.c2dm"
    } else {
        null
    }

/** Action the Play Services location client uses to bind the fused-location manager. */
private const val GOOGLE_LOCATION_MANAGER_ACTION =
    "com.google.android.location.internal.GoogleLocationManagerService.START"

/**
 * Fused-location action rewrite for GmsCore forks that namespace GmsService actions.
 *
 * MicroG-RE declares its location manager under the vendor package
 * (`app.revanced.android.location.internal.GoogleLocationManagerService.START`), while
 * official MicroG keeps Google's literal. The Play Services client bundled in a patched
 * app always builds the intent with the Google literal, so only the package rewrite would
 * leave the action unresolvable: `ActivityManager: Unable to start service Intent { ... }
 * not found`, `GmsClient: unable to connect`, and finally `API_UNAVAILABLE` from
 * `LocationServices.API`. Returns the DEX string replacement for fork vendors, or null for
 * stock GMS and official MicroG, whose manifests keep the Google action.
 */
internal fun gmsLocationManagerActionReplacement(vendor: String): Pair<String, String>? {
    if (vendor == "com.google.android.gms" || vendor.startsWith("org.microg.gms")) return null
    return GOOGLE_LOCATION_MANAGER_ACTION to
        GOOGLE_LOCATION_MANAGER_ACTION.replace("com.google", gmsVendorGroup(vendor))
}

private const val EXTENSION_CLASS =
    "Lapp/template/extension/extension/GmsCoreSupportPatch;"

/** Injects the MicroG availability check and the one-time account-permission prompt. */
internal fun MutableMethod.instrumentGmsCoreActivity() {
    addInstruction(
        0,
        "invoke-static/range { p0 .. p0 }, $EXTENSION_CLASS->checkGmsCore(Landroid/content/Context;)V",
    )
    addInstruction(
        0,
        "invoke-static/range { p0 .. p0 }, " +
            "Lapp/template/extension/phaseai/PhaseAiMicrogPermissions;->onCreate(Landroid/app/Activity;)V",
    )
}

// Patches getGmsCoreVendorGroupId() in the extension to return the user's chosen vendor group.
private val GmsCoreSupportFingerprint = Fingerprint(
    custom = { method: Method, classDef: ClassDef ->
        classDef.type == EXTENSION_CLASS && method.name == "getGmsCoreVendorGroupId"
    },
)

// Patches getOriginalPackageName() in the extension to return the original app package name.
private val OriginalPackageNameFingerprint = Fingerprint(
    custom = { method: Method, classDef: ClassDef ->
        classDef.type == EXTENSION_CLASS && method.name == "getOriginalPackageName"
    },
)

// Matches the main Activity's onCreate(Bundle) to inject checkGmsCore().
// Takes Bundle param — distinguishes Activity.onCreate from Application.onCreate.
// activityClassSuffix is e.g. "/MainActivity;" or "/EntryActivity;" — we match by suffix
// so it works even if the package is obfuscated. Falls back to any Activity.onCreate if not set.
internal var activityClassSuffix: String? = null

/**
 * Exact class type whose onCreate receives checkGmsCore. Normally the launcher Activity itself,
 * but some launchers inherit onCreate from a base class (e.g. MiniMax's MainSplashActivity ->
 * BaseActivity); walking up avoids a zero-match anchor failure.
 */
private var activityOnCreateType: String? = null

private fun BytecodePatchContext.resolveActivityOnCreateType(suffix: String?): String? {
    if (suffix == null || !suffix.startsWith("/") || !suffix.endsWith(";")) return null
    var def = classDefByOrNull { it.type.endsWith(suffix) } ?: return null
    repeat(16) {
        val hasOnCreate = def.methods.any { method ->
            method.name == "onCreate" && method.returnType == "V" &&
                method.parameterTypes.joinToString("") { it.toString() } == "Landroid/os/Bundle;"
        }
        if (hasOnCreate) return def.type
        val superType = def.superclass ?: return null
        def = classDefByOrNull { it.type == superType } ?: return null
    }
    return null
}

/**
 * Per-package launcher override for hosts whose stock manifest has no MAIN/LAUNCHER
 * activity. VPN by Google ships only a MAIN/INFO settings activity, and the launcher
 * alias added by the Morphe settings patch may not exist yet when the shared GmsCore
 * resource half runs; pin the screen the user actually launches so the MicroG init
 * hook always lands in the active Activity.
 */
private val GMS_MAIN_ACTIVITY_OVERRIDES = mapOf(
    "com.google.android.apps.privacy.wildlife" to "/MainSettingsComposeActivity;",
)

/** Finds the launcher Activity/alias target instead of guessing from every Activity in the APK. */
internal fun detectMainActivitySuffix(document: org.w3c.dom.Document): String? {
    val application = document.getElementsByTagName("application").item(0) as? Element ?: return null
    val manifest = document.getElementsByTagName("manifest").item(0) as? Element
    manifest?.getAttribute("package")?.let { packageName ->
        GMS_MAIN_ACTIVITY_OVERRIDES[packageName]?.let { return it }
    }
    val children = application.childNodes
    for (i in 0 until children.length) {
        val element = children.item(i) as? Element ?: continue
        if (element.tagName != "activity" && element.tagName != "activity-alias") continue
        val filters = element.getElementsByTagName("intent-filter")
        val launcher = (0 until filters.length).any { index ->
            val filter = filters.item(index) as Element
            val main = (0 until filter.getElementsByTagName("action").length).any { actionIndex ->
                (filter.getElementsByTagName("action").item(actionIndex) as Element)
                    .getAttribute("android:name") == "android.intent.action.MAIN"
            }
            val launcherCategory = (0 until filter.getElementsByTagName("category").length).any { categoryIndex ->
                (filter.getElementsByTagName("category").item(categoryIndex) as Element)
                    .getAttribute("android:name") == "android.intent.category.LAUNCHER"
            }
            main && launcherCategory
        }
        if (!launcher) continue
        val className = if (element.tagName == "activity-alias") {
            element.getAttribute("android:targetActivity")
        } else {
            element.getAttribute("android:name")
        }
        if (className.isNotBlank()) return "/${className.substringAfterLast('.')};"
    }
    return null
}

private val ActivityOnCreateFingerprint = Fingerprint(
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
    custom = { method: Method, classDef: ClassDef ->
        // Extension activities are merged into the same patch context; never let the
        // blank-suffix fallback match them instead of the host app's launch Activity.
        method.name == "onCreate" &&
            !classDef.type.startsWith("Lapp/template/extension/") &&
            (activityOnCreateType?.let { classDef.type == it }
                ?: activityClassSuffix?.let { classDef.type.endsWith(it) }
                ?: (classDef.superclass?.endsWith("Activity;") == true))
    },
)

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

// App-declared permissions/authorities, seeded with the MicroG-era names and extended with
// whatever the manifest declares (collected in the resource phase). DEX references to these are
// rewritten to match the (optionally renamed) package, mirroring ReVanced's APP_* handling.
// Reset at the start of every patch run so state from a previous app cannot leak across runs.
private val INITIAL_APP_PERMISSIONS = setOf(
    "org.microg.gms.STATUS_BROADCAST",
    "org.microg.gms.EXTENDED_ACCESS",
    "org.microg.gms.PROVISION",
)
internal val APP_PERMISSIONS = mutableSetOf<String>()
internal val APP_AUTHORITIES = mutableSetOf<String>()

/** Reset every mutable GmsCore global to its declaration-time value. */
internal fun resetGmsCoreRunState() {
    activityClassSuffix = null
    activityOnCreateType = null
    APP_PERMISSIONS.clear()
    APP_PERMISSIONS.addAll(INITIAL_APP_PERMISSIONS)
    APP_AUTHORITIES.clear()
}

/** Adds GET_ACCOUNTS + the vendor's MicroG permissions, package visibility and identity metadata. */
internal fun applyGmsCoreIdentityMetadata(
    document: org.w3c.dom.Document,
    originalPackageName: String,
    spoofedPackageSignature: String?,
    gmsCoreVendor: String,
) {
    // Callers pass either a vendor group ("app.morphe") or a full package
    // ("app.morphe.android.gms"); normalise to the full package for metadata.
    val fullVendor = if (gmsCoreVendor.endsWith(".android.gms") ||
        gmsCoreVendor.endsWith(".manager") || gmsCoreVendor.endsWith(".gms")
    ) gmsCoreVendor else "$gmsCoreVendor.android.gms"
    val manifestNode = document.getElementsByTagName("manifest").item(0)
    val applicationNode = document.getElementsByTagName("application").item(0)
    val vendorGroup = gmsVendorGroup(fullVendor)

    val requiredPermissions = listOf("android.permission.GET_ACCOUNTS") + gmsMicroGPermissions(fullVendor)
    val declaredPermissions = (0 until document.getElementsByTagName("uses-permission").length)
        .mapNotNull {
            document.getElementsByTagName("uses-permission").item(it)
                .attributes?.getNamedItem("android:name")?.nodeValue
        }
        .toSet()
    requiredPermissions.filter { it !in declaredPermissions }.forEach { name ->
        val permission = document.createElement("uses-permission")
        permission.setAttribute("android:name", name)
        manifestNode.appendChild(permission)
    }
    // Some apps cap GET_ACCOUNTS at old SDK levels (maxSdkVersion), which stops the
    // runtime request on modern Android; drop the cap so the permission hook can ask.
    (0 until document.getElementsByTagName("uses-permission").length)
        .map { document.getElementsByTagName("uses-permission").item(it) as Element }
        .filter { it.getAttribute("android:name") == "android.permission.GET_ACCOUNTS" }
        .forEach { it.removeAttribute("android:maxSdkVersion") }

    val queries = (0 until document.getElementsByTagName("queries").length)
        .map { document.getElementsByTagName("queries").item(it) as Element }
        .firstOrNull()
        ?: document.createElement("queries").also {
            manifestNode.insertBefore(it, applicationNode)
        }
    val visiblePackages = (0 until queries.getElementsByTagName("package").length)
        .map { queries.getElementsByTagName("package").item(it) as Element }
    if (visiblePackages.none { it.getAttribute("android:name") == fullVendor }) {
        val packageElement = document.createElement("package")
        packageElement.setAttribute("android:name", fullVendor)
        queries.appendChild(packageElement)
    }

    fun Node.upsertMeta(name: String, value: String) {
        val existing = (0 until childNodes.length)
            .map { childNodes.item(it) }
            .firstOrNull { node ->
                node.nodeName == "meta-data" &&
                    node.attributes?.getNamedItem("android:name")?.nodeValue == name
            } as? Element
        if (existing != null) {
            existing.setAttribute("android:value", value)
            return
        }
        val meta = (ownerDocument ?: document).createElement("meta-data") as Element
        meta.setAttribute("android:name", name)
        meta.setAttribute("android:value", value)
        appendChild(meta)
    }

    applicationNode.upsertMeta("$fullVendor.SPOOFED_PACKAGE_NAME", originalPackageName)
    if (spoofedPackageSignature != null) {
        applicationNode.upsertMeta("$fullVendor.SPOOFED_PACKAGE_SIGNATURE", spoofedPackageSignature)
    }
    // MicroG reads the MICROG_PACKAGE_NAME key from the vendor GROUP, not the
    // full package: app.revanced.MICROG_PACKAGE_NAME.
    applicationNode.upsertMeta("$vendorGroup.MICROG_PACKAGE_NAME", fullVendor)
}

internal const val GMS_CORE_INIT_PROVIDER =
    "app.template.extension.extension.GmsCoreInitProvider"

/**
 * Registers the process-start ContentProvider that arms the MicroG location permission
 * lifecycle hook before any Activity is created. Idempotent.
 */
internal fun installGmsCoreStartupProvider(doc: org.w3c.dom.Document) {
    val manifest = doc.documentElement
    val application = doc.getElementsByTagName("application").item(0) as? Element ?: return
    val packageName = manifest?.getAttribute("package")?.takeIf { it.isNotBlank() } ?: return
    val providers = doc.getElementsByTagName("provider")
    val present = (0 until providers.length).any {
        (providers.item(it) as? Element)?.getAttribute("android:name") == GMS_CORE_INIT_PROVIDER
    }
    if (present) return
    val provider = doc.createElement("provider")
    provider.setAttribute("android:name", GMS_CORE_INIT_PROVIDER)
    provider.setAttribute("android:authorities", "$packageName.morphe.gmscore.init")
    provider.setAttribute("android:exported", "false")
    provider.setAttribute("android:initOrder", "99")
    application.appendChild(provider)
}

/**
 * Shared manifest rewrite used by both [gmsCoreSupportResourcePatch] and the
 * inline resource patch of [gmsCorePatch]. Previously these ~100 lines existed
 * twice and drifted (EXTENDED_ACCESS vendor, c2dm replacement, queries check,
 * and text edits being overwritten by the DOM writer on close).
 */
private fun ResourcePatchContext.applyGmsCoreManifest(
    originalPackageName: String,
    patchedPackageName: String,
    vendor: String,
    spoofedPackageSignature: String?,
    appPermissions: Set<String> = emptySet(),
    appAuthorities: Set<String> = emptySet(),
    withStartupProvider: Boolean = false,
) {
    val vendorGroup = gmsVendorGroup(vendor)
    val isCustomVendor = !vendor.contains("microg") && !vendor.startsWith("com.google")
    val isRenaming = patchedPackageName != originalPackageName

    // Phase 1: DOM edits. Document.close() serializes the DOM to the file.
    document("AndroidManifest.xml").use { doc ->
        applyGmsCoreIdentityMetadata(doc, originalPackageName, spoofedPackageSignature, vendor)
        if (withStartupProvider) {
            installGmsCoreStartupProvider(doc)
        }

        fun String.prefixOrReplace(from: String, to: String): String =
            if (startsWith(from)) replace(from, to) else "$to.$this"

        if (isRenaming) {
            (0 until doc.getElementsByTagName("permission").length)
                .mapNotNull { doc.getElementsByTagName("permission").item(it) as? Element }
                .forEach { el ->
                    val name = el.getAttribute("android:name").takeIf { it.isNotBlank() } ?: return@forEach
                    el.setAttribute("android:name", name.prefixOrReplace(originalPackageName, patchedPackageName))
                }
        }
        (0 until doc.getElementsByTagName("uses-permission").length)
            .mapNotNull { doc.getElementsByTagName("uses-permission").item(it) as? Element }
            .forEach { el ->
                val name = el.getAttribute("android:name").takeIf { it.isNotBlank() } ?: return@forEach
                when {
                    // GServicesProvider matches this literal name in the caller's
                    // manifest; the vendor-named twin is injected separately.
                    isCustomVendor && name == GSF_READ_PERMISSION_LITERAL -> Unit
                    isCustomVendor && name in GMS_PERMISSIONS ->
                        el.setAttribute("android:name", name.replace("com.google", vendorGroup))
                    isRenaming && name in appPermissions ->
                        el.setAttribute("android:name", name.prefixOrReplace(originalPackageName, patchedPackageName))
                }
            }
        if (isRenaming) {
            (0 until doc.getElementsByTagName("provider").length)
                .mapNotNull { doc.getElementsByTagName("provider").item(it) as? Element }
                .forEach { el ->
                    val authorities = el.getAttribute("android:authorities").takeIf { it.isNotBlank() } ?: return@forEach
                    el.setAttribute(
                        "android:authorities",
                        authorities.split(";").joinToString(";") { auth ->
                            auth.prefixOrReplace(originalPackageName, patchedPackageName)
                        },
                    )
                }
        }
    }

    // Phase 2: manifest text rewrites on the serialized DOM. These must run after
    // Document.close(), otherwise the writer overwrites them with the DOM state.
    val manifestFile = get("AndroidManifest.xml")
    var text = manifestFile.readText()
    if ("</queries>" in text && vendor !in text) {
        text = text.replace("</queries>", "<package android:name=\"$vendor\"/></queries>")
    }
    gmsC2dmReplacement(vendor)?.let { c2dm ->
        text = text.replace("com.google.android.c2dm", c2dm)
    }
    text = text.replace(
        "android:authorities=\"$originalPackageName",
        "android:authorities=\"$patchedPackageName",
    )
    text = text.replace(
        "$originalPackageName.permission.C2D_MESSAGE",
        "$patchedPackageName.permission.C2D_MESSAGE",
    )
    text = text.replace(
        "$originalPackageName.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION",
        "$patchedPackageName.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION",
    )
    manifestFile.writeText(text)
}

/**
 * Resource-only half of GmsCore support. Injects spoofing metadata into AndroidManifest so
 * MicroG RE (or any GmsCore fork) can present itself as Google Play Services to this app.
 *
 * Works for any app — not just Google apps. If the app just needs signature spoofing and
 * doesn't have GMS string constants in its DEX, use this alone instead of [gmsCoreSupportPatch].
 *
 * @param originalPackageName Original (Google) package name this app should impersonate.
 * @param spoofedPackageSignature SHA-256 of Google's release signing cert for [originalPackageName].
 * @param patchedPackageName New package name in the patched build (defaults to [originalPackageName]).
 * @param gmsCoreVendor Vendor group ID or package name of the GmsCore build installed on the device.
 *   - `"app.morphe.android.gms"` (default) — Morphe MicroG 8.0+
 *   - `"app.revanced.android.gms"` — MicroG RE 7.x / legacy GmsCore
 *   - Any other fork's package name or group ID
 */
fun gmsCoreSupportResourcePatch(
    originalPackageName: String,
    spoofedPackageSignature: String,
    patchedPackageName: String = originalPackageName,
    gmsCoreVendor: String = DEFAULT_GMS_CORE_VENDOR,
) = resourcePatch {
    execute {
        applyGmsCoreManifest(
            originalPackageName = originalPackageName,
            patchedPackageName = patchedPackageName,
            vendor = gmsCoreVendor,
            spoofedPackageSignature = spoofedPackageSignature,
        )
    }
}

/**
 * Universal GmsCore / MicroG support patch — shows in Morphe for **any** app, no wrapper needed.
 *
 * Works like `changePackageNamePatch`: no `compatibleWith()` restriction, no per-app declaration.
 * The user picks it from the patch list and fills in two options.
 *
 * The factory [gmsCoreSupportResourcePatch] still exists for app-specific patches that
 * want to hardcode values in code instead of relying on user options.
 *
 * Options exposed to the user in Morphe:
 * - **spoofedPackageSignature** — SHA-256 of Google's release cert for this app.
 * - **gmsCoreVendor** — which GmsCore fork is installed on the device.
 *
 * `originalPackageName` is read directly from AndroidManifest at patch time — no code needed.
 */
val gmsCorePatch = bytecodePatch(
    name = "GmsCore support (MicroG)",
    description = """
        Routes Google Play Services calls through MicroG instead of real GPS.

        Works for: Google apps (YouTube, Maps, News, Photos) and third-party apps using classic Google Sign-In (Android 13 and below).

        Does not work for: Android 14+ Credential Manager sign-in (most modern third-party apps), Play Integrity / SafetyNet checks, or apps with custom auth.

        Requires MicroG RE installed. Apply with Original app certificate patch.
    """.trimIndent(),
    default = false,
) {
    extendWith("extensions/extension.mpe")

    // Optional — if left blank, SPOOFED_PACKAGE_SIGNATURE meta-data is not injected.
val gmsCoreVendorOption by stringOption(
        key = "gmsCoreVendor",
        default = DEFAULT_GMS_CORE_VENDOR,
        values = mapOf(
            "app.morphe.android.gms (default)" to "app.morphe.android.gms",
            "app.revanced.android.gms" to "app.revanced.android.gms",
            "app.morphe.manager" to "app.morphe.manager",
            "app.revanced.manager" to "app.revanced.manager",
            "app.rvx.manager" to "app.rvx.manager",
            "com.google.android.gms" to "com.google.android.gms",
            "org.microg.gms" to "org.microg.gms",
        ),
        title = "MicroG package name",
        description = "Which MicroG / GmsCore app is installed on your device. " +
            "Check your device's app list for \"MicroG\" or \"GmsCore\" if unsure — " +
            "most users should leave this as the default.",
        required = true,
    )

    // Optional — specify the main activity class suffix for checkGmsCore injection.
    // e.g. "/MainActivity;" or "/EntryActivity;"
    // Leave blank to auto-detect any Activity.onCreate(Bundle).
    val mainActivityName by stringOption(
        key = "mainActivityName",
        default = null,
        title = "Main activity class (optional)",
        description = "The app's main Activity class name ending with a semicolon, e.g. /MainActivity; " +
            "Used to inject the MicroG check at startup. Leave blank for auto-detection.",
        required = false,
    ) { it == null || it.endsWith(";") }

    // Optional — blank keeps the original package name unchanged.
    val customPackageName by stringOption(
        key = "packageName",
        default = null,
        title = "Custom package name (optional)",
        description = "Rename the app to this package name. Leave blank to keep the original. " +
            "Must be a valid package name (e.g. com.example.myapp).",
        required = false,
    ) { it == null || it.matches(Regex("^[a-z]\\w*(\\.[a-z]\\w*)+$")) }

    // Read original package name from the manifest before execute runs.
    lateinit var originalPackageName: String
    // Resolved (renamed) package name — computed in the resource phase so the bytecode phase
    // can keep DEX references consistent with the manifest rename. Same as original when no
    // custom package name is set (in which case app-level rewrites are skipped).
    var resolvedPackageName: String = ""

    dependsOn(extractApkCertificatePatch,
        resourcePatch {
            execute {
                resetGmsCoreRunState()
                document("AndroidManifest.xml").use { doc ->
                    originalPackageName = (doc.getElementsByTagName("manifest").item(0) as Element)
                        .getAttribute("package")
                    activityClassSuffix = mainActivityName ?: detectMainActivitySuffix(doc)

                    // Collect app-declared permissions and provider authorities so the bytecode
                    // phase rewrites DEX references consistently (ReVanced-style APP_* sets).
                    (0 until doc.getElementsByTagName("permission").length)
                        .mapNotNull { doc.getElementsByTagName("permission").item(it) as? Element }
                        .mapNotNull { it.getAttribute("android:name").takeIf { n -> n.isNotBlank() } }
                        .forEach { APP_PERMISSIONS += it }
                    (0 until doc.getElementsByTagName("provider").length)
                        .mapNotNull { doc.getElementsByTagName("provider").item(it) as? Element }
                        .flatMap { it.getAttribute("android:authorities").split(";") }
                        .filter { it.isNotBlank() }
                        .forEach { APP_AUTHORITIES += it }
                }

                val vendor = gmsCoreVendorOption ?: DEFAULT_GMS_CORE_VENDOR
                // MicroG's SPOOFED_PACKAGE_SIGNATURE is the **SHA-1** of the app's original
                // (Google-signed) certificate. Confirmed against the official bundle: YouTube
                // uses "24bb24c05e47e0aefa68a58a766179d9b613a600" and YT Music
                // "afb0fed5eeaebdd86f56a97742f4b6b33ef59875" — both 40-char SHA-1.
                val sig = PHASE_AI_ORIGINAL_CERT_SHA1[originalPackageName]?.also {
                    patchLog("GmsCore identity: using current Phase AI certificate SHA-1")
                } ?: autoSha1
                // Resolve package name: user custom > <original>.revanced
                resolvedPackageName = customPackageName?.takeIf { it.isNotBlank() }
                    ?: originalPackageName

                applyGmsCoreManifest(
                    originalPackageName = originalPackageName,
                    patchedPackageName = resolvedPackageName,
                    vendor = vendor,
                    spoofedPackageSignature = sig,
                    appPermissions = APP_PERMISSIONS.toSet(),
                    appAuthorities = APP_AUTHORITIES.toSet(),
                    withStartupProvider = true,
                )
            }
        }
    )

    execute {
        val vendor = gmsCoreVendorOption ?: DEFAULT_GMS_CORE_VENDOR
        // Derive the vendor group prefix for com.google.* rewrites
        // e.g. "app.revanced.android.gms" → "app.revanced"
        val vendorGroup = gmsVendorGroup(vendor)
        val isRenaming = resolvedPackageName.isNotEmpty() && resolvedPackageName != originalPackageName

        val rewriteStrings = buildMap<String, String> {
            put("com.google", vendorGroup)
            put("com.google.android.gms", vendor)
            // MicroG RE registers the subscribedfeeds provider under <vendor>.android.gsf.subscribedfeeds.
            put("subscribedfeeds", "$vendorGroup.android.gsf.subscribedfeeds")
            (GMS_PERMISSIONS + GMS_ACTIONS + GMS_AUTHORITIES).forEach { s ->
                if (s != "subscribedfeeds") put(s, s.replace("com.google", vendorGroup))
            }
            // The location client's service action is only namespaced by some forks; see
            // gmsLocationManagerActionReplacement for why stock GMS / official MicroG keep it.
            gmsLocationManagerActionReplacement(vendor)?.let { (from, to) -> put(from, to) }
        }

        fun String.prefixOrReplace(from: String, to: String): String =
            if (startsWith(from)) replace(from, to) else "$to.$this"

        fun transformContentUri(str: String): String? {
            if (!str.startsWith("content://")) return null
            return runCatching { URI.create(str) }.getOrNull()?.let { uri ->
                when (uri.authority) {
                    in GMS_AUTHORITIES -> when {
                        uri.authority == "subscribedfeeds" ->
                            str.replace("subscribedfeeds", "$vendorGroup.android.gsf.subscribedfeeds")
                        uri.authority.startsWith("com.google") -> str.replace("com.google", vendorGroup)
                        else -> str.replace(uri.authority, "$vendorGroup.${uri.authority}")
                    }
                    in APP_AUTHORITIES -> if (isRenaming && uri.authority.startsWith(originalPackageName)) {
                        str.replace(uri.authority, uri.authority.replace(originalPackageName, resolvedPackageName))
                    } else {
                        null
                    }
                    else -> null
                }
            }
        }

        fun transform(str: String): String? {
            rewriteStrings[str]?.let { return it }
            if (isRenaming) {
                if (str in APP_PERMISSIONS) return str.prefixOrReplace(originalPackageName, resolvedPackageName)
                if (str in APP_AUTHORITIES) return str.prefixOrReplace(originalPackageName, resolvedPackageName)
            }
            return transformContentUri(str)
        }

        getAllClassesWithStrings().forEach { classDef ->
            val hasMatch = classDef.methods.any { method ->
                method.implementation?.instructions?.any { instr ->
                    val s = instr.stringConstantOrNull()
                    s != null && transform(s) != null
                } == true
            }
            if (!hasMatch) return@forEach

            val mutableClass = mutableClassDefBy(classDef)
            for (mutableMethod in mutableClass.methods) {
                val impl = mutableMethod.implementation ?: continue
                val replacements = mutableListOf<Pair<Int, BuilderInstruction>>()
                impl.instructions.forEachIndexed { index, instr ->
                    val s = instr.stringConstantOrNull() ?: return@forEachIndexed
                    val transformed = transform(s) ?: return@forEachIndexed
                    replacements += index to instr.stringConstantReplacement(transformed)
                }
                replacements.forEach { (idx, replacement) ->
                    mutableMethod.replaceInstruction(idx, replacement)
                }
            }
        }

        // Set activity class suffix for fingerprint (must be before fingerprint matching runs,
        // but fingerprints are evaluated lazily on first access so we set this in execute).
        val preferredSuffix = mainActivityName ?: activityClassSuffix
        activityClassSuffix = preferredSuffix
        activityOnCreateType = resolveActivityOnCreateType(preferredSuffix)
        activityOnCreateType?.let { type ->
            patchLog("GmsCore extension: checkGmsCore target onCreate owner $type")
        }

        // Optional app-shape anchors: some apps do not embed these GMS helper classes.
        ServiceCheckFingerprint.optionalMethod("ServiceCheckFingerprint")
            ?.addInstruction(0, "return-void")

        // Return CONNECTION_SUCCESS (0) for GPS availability checks.
        GooglePlayUtilityFingerprint.optionalMethod("GooglePlayUtilityFingerprint")?.let { method ->
            method.addInstruction(0, "return v0")
            method.addInstruction(0, "const/4 v0, 0x0")
        }
        IsGooglePlayServicesAvailableFingerprint
            .optionalMethod("IsGooglePlayServicesAvailableFingerprint")?.let { method ->
                method.addInstruction(0, "return v0")
                method.addInstruction(0, "const/4 v0, 0x0")
            }

        // Required extension methods: the extension is merged with this patch, so a
        // missing method means the extension payload was not merged or was reshaped.
        val gmsVendorGroupMethod = GmsCoreSupportFingerprint.requireMethod(
            "GmsCoreSupportFingerprint(getGmsCoreVendorGroupId)",
        )
        gmsVendorGroupMethod.addInstruction(0, "return-object v0")
        gmsVendorGroupMethod.addInstruction(0, "const-string v0, \"$vendorGroup\"")
        patchLog("GmsCore extension: getGmsCoreVendorGroupId() patched → \"$vendorGroup\"")

        val originalPackageMethod = OriginalPackageNameFingerprint.requireMethod(
            "OriginalPackageNameFingerprint(getOriginalPackageName)",
        )
        originalPackageMethod.addInstruction(0, "return-object v0")
        originalPackageMethod.addInstruction(0, "const-string v0, \"$originalPackageName\"")
        patchLog("GmsCore extension: getOriginalPackageName() patched → \"$originalPackageName\"")

        // Required: inject checkGmsCore(context) and the account-permission prompt into the
        // app's launch Activity.onCreate(). Without this the app boots with no MicroG check.
        val onCreate = ActivityOnCreateFingerprint.requireMethod("ActivityOnCreateFingerprint")
        onCreate.instrumentGmsCoreActivity()
        patchLog("GmsCore extension: checkGmsCore() and PhaseAiMicrogPermissions injected into Activity.onCreate().")
    }
}
