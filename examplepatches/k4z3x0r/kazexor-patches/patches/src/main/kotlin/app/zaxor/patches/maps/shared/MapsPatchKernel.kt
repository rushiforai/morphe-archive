/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/maps/shared/MapsPatchKernel.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / 100% Clean-Room KazeXor DEX, API Identity, Play Services & MicroG-RE Kernel for Google Maps

package app.zaxor.patches.maps.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.maps.shared.MapsConstants.API_IDENTITY_BRIDGE_CLASS
import app.zaxor.patches.maps.shared.MapsConstants.EXTENSION_PREFIX
import app.zaxor.patches.maps.shared.MapsConstants.PACKAGE_NAME
import app.zaxor.patches.maps.shared.MapsConstants.PREFS_CLASS
import app.zaxor.patches.maps.shared.MapsConstants.RUNTIME_CLASS
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import org.w3c.dom.Document
import org.w3c.dom.Element
import java.util.WeakHashMap

internal class MapsRunState {
    var lifecycleHooked = false
    var apiIdentityHooked = false
    var playServicesBypassed = false
    var phenotypeFlagRelaxed = false
    var applicationClassDesc: String? = null
    var cloneTargetPkg: String? = null
    val cloneRelocatedLiterals = linkedMapOf<String, String>()
    var microgRouteTable: MapsMicroGRouteTable? = null
    val markedPatched = mutableSetOf<String>()
    val appliedDefaults = mutableSetOf<String>()
}

private val mapsRunStates = WeakHashMap<Any, MapsRunState>()

internal fun currentMapsState(): MapsRunState = synchronized(mapsRunStates) {
    mapsRunStates.getOrPut(packageMetadata) { MapsRunState() }
}

internal fun Document.mapsEl(tag: String, vararg attrs: Pair<String, String>): Element =
    createElement(tag).apply {
        for ((k, v) in attrs) setAttribute(k, v)
    }

internal fun Instruction.mapsMethodRef(): MethodReference? =
    (this as? ReferenceInstruction)?.reference as? MethodReference

internal fun Instruction.mapsFieldRef(): FieldReference? =
    (this as? ReferenceInstruction)?.reference as? FieldReference

internal fun Instruction.mapsStringRef(): String? =
    ((this as? ReferenceInstruction)?.reference as? StringReference)?.string

internal fun Instruction.mapsIntLiteral(): Int? =
    (this as? NarrowLiteralInstruction)?.narrowLiteral

internal fun ClassDef.mapsHasString(needle: String): Boolean = methods.any { m ->
    m.implementation?.instructions?.any { it.mapsStringRef() == needle } == true
}

internal fun ClassDef.mapsHasStringIgnoreCase(needle: String): Boolean = methods.any { m ->
    m.implementation?.instructions?.any { insn ->
        insn.mapsStringRef()?.equals(needle, ignoreCase = true) == true
    } == true
}

internal fun Method.mapsLocalRegisterCount(): Int {
    val impl = implementation ?: return 0
    val paramWords = parameterTypes.sumOf { p -> if (p == "J" || p == "D") 2 else 1 } +
        if ((accessFlags and 0x8) != 0) 0 else 1
    return (impl.registerCount - paramWords).coerceAtLeast(0)
}

/**
 * 100% clean-room KazeXor MicroG-RE / Morphe GmsCore service, account, location, and Phenotype
 * routing table for Google Maps (verified directly against MicroG-RE manifest declarations).
 */
internal class MapsMicroGRouteTable(
    val vendorNamespace: String = DEFAULT_VENDOR_NAMESPACE,
) {
    val gmsPackage: String = "$vendorNamespace.android.gms"
    val c2dmNamespace: String = "$vendorNamespace.android.c2dm"

    val permissionMap: Map<String, String> = mapOf(
        "com.google.android.c2dm.permission.RECEIVE" to "$c2dmNamespace.permission.RECEIVE",
        "com.google.android.c2dm.permission.SEND" to "$c2dmNamespace.permission.SEND",
        "com.google.android.providers.gsf.permission.READ_GSERVICES" to
            "$vendorNamespace.android.providers.gsf.permission.READ_GSERVICES",
        "com.google.android.gtalkservice.permission.GTALK_SERVICE" to
            "$vendorNamespace.android.gtalkservice.permission.GTALK_SERVICE",
        "com.google.android.googleapps.permission.GOOGLE_AUTH" to
            "$vendorNamespace.android.googleapps.permission.GOOGLE_AUTH",
        "com.google.android.googleapps.permission.GOOGLE_AUTH.cp" to
            "$vendorNamespace.android.googleapps.permission.GOOGLE_AUTH.cp",
        "com.google.android.googleapps.permission.GOOGLE_AUTH.local" to
            "$vendorNamespace.android.googleapps.permission.GOOGLE_AUTH.local",
        "com.google.android.googleapps.permission.GOOGLE_AUTH.mail" to
            "$vendorNamespace.android.googleapps.permission.GOOGLE_AUTH.mail",
        "com.google.android.googleapps.permission.GOOGLE_AUTH.writely" to
            "$vendorNamespace.android.googleapps.permission.GOOGLE_AUTH.writely",
        "com.google.android.gms.auth.permission.GOOGLE_ACCOUNT_CHANGE" to
            "$gmsPackage.auth.permission.GOOGLE_ACCOUNT_CHANGE",
    )

    val actionMap: Map<String, String> = mapOf(
        "com.google.android.c2dm.intent.REGISTER" to "$c2dmNamespace.intent.REGISTER",
        "com.google.android.c2dm.intent.REGISTRATION" to "$c2dmNamespace.intent.REGISTRATION",
        "com.google.android.c2dm.intent.RECEIVE" to "$c2dmNamespace.intent.RECEIVE",
        "com.google.android.c2dm.intent.UNREGISTER" to "$c2dmNamespace.intent.UNREGISTER",
        "com.google.iid.TOKEN_REQUEST" to "$vendorNamespace.iid.TOKEN_REQUEST",
    )

    /**
     * Verified Google Maps-relevant Auth, Account, Location, Places, Sharing, Timeline, Phenotype,
     * MDD, People, Clearcut, Car, Help, DroidGuard, Checkin & Wearable service/intent actions.
     * Deliberately excludes AIDL interface descriptors and `phenotype.UPDATE`.
     */
    val serviceAndIntentMap: Map<String, String> = mapOf(
        // Account & Auth (required for Google account discovery & sign-in in Maps)
        "com.google.android.gms.accounts.ACCOUNT_SERVICE" to "$gmsPackage.accounts.ACCOUNT_SERVICE",
        "com.google.android.gms.auth.service.START" to "$gmsPackage.auth.service.START",
        "com.google.android.gms.auth.account.authapi.START" to "$gmsPackage.auth.account.authapi.START",
        "com.google.android.gms.auth.account.data.service.START" to "$gmsPackage.auth.account.data.service.START",
        "com.google.android.gms.auth.api.signin.service.START" to "$gmsPackage.auth.api.signin.service.START",
        "com.google.android.gms.auth.api.credentials.service.START" to "$gmsPackage.auth.api.credentials.service.START",
        "com.google.android.gms.auth.api.identity.service.signin.START" to
            "$gmsPackage.auth.api.identity.service.signin.START",
        "com.google.android.gms.auth.api.identity.service.authorization.START" to
            "$gmsPackage.auth.api.identity.service.authorization.START",
        "com.google.android.gms.auth.api.identity.service.credentialsaving.START" to
            "$gmsPackage.auth.api.identity.service.credentialsaving.START",
        "com.google.android.gms.auth.config.service.START" to "$gmsPackage.auth.config.service.START",
        "com.google.android.gms.auth.be.appcert.AppCertService" to "$gmsPackage.auth.be.appcert.AppCertService",
        "com.google.android.gms.auth.GOOGLE_SIGN_IN" to "$gmsPackage.auth.GOOGLE_SIGN_IN",
        "com.google.android.gms.auth.login.LOGIN" to "$gmsPackage.auth.login.LOGIN",
        "com.google.android.gms.signin.service.START" to "$gmsPackage.signin.service.START",
        "com.google.android.gms.common.account.CHOOSE_ACCOUNT" to "$gmsPackage.common.account.CHOOSE_ACCOUNT",
        "com.google.android.gms.common.account.CHOOSE_ACCOUNT_USERTILE" to
            "$gmsPackage.common.account.CHOOSE_ACCOUNT_USERTILE",
        "com.google.android.gms.accountsettings.action.VIEW_SETTINGS" to
            "$gmsPackage.accountsettings.action.VIEW_SETTINGS",
        "com.google.android.gms.accountsettings.action.BROWSE_SETTINGS" to
            "$gmsPackage.accountsettings.action.BROWSE_SETTINGS",
        "com.google.android.gms.accountsettings.MY_ACCOUNT" to "$gmsPackage.accountsettings.MY_ACCOUNT",
        "com.google.android.gms.accountsettings.PRIVACY_SETTINGS" to "$gmsPackage.accountsettings.PRIVACY_SETTINGS",
        "com.google.android.gms.accountsettings.SECURITY_SETTINGS" to "$gmsPackage.accountsettings.SECURITY_SETTINGS",
        // Location, Fused Location, Places, Sharing & Semantic Timeline
        "com.google.android.location.internal.GoogleLocationManagerService.START" to
            "$vendorNamespace.android.location.internal.GoogleLocationManagerService.START",
        "com.google.android.location.reporting.service.START" to
            "$vendorNamespace.android.location.reporting.service.START",
        "com.google.android.gms.location.reporting.service.START" to "$gmsPackage.location.reporting.service.START",
        "com.google.android.gms.semanticlocationhistory.service.START" to
            "$gmsPackage.semanticlocationhistory.service.START",
        "com.google.android.gms.semanticlocation.service.START_ODLH" to
            "$gmsPackage.semanticlocation.service.START_ODLH",
        "com.google.android.gms.userlocation.service.START" to "$gmsPackage.userlocation.service.START",
        "com.google.android.gms.locationsharing.api.START" to "$gmsPackage.locationsharing.api.START",
        "com.google.android.gms.locationsharingreporter.service.START" to
            "$gmsPackage.locationsharingreporter.service.START",
        "com.google.android.gms.location.places.GeoDataApi" to "$gmsPackage.location.places.GeoDataApi",
        "com.google.android.gms.location.places.PlaceDetectionApi" to "$gmsPackage.location.places.PlaceDetectionApi",
        "com.google.android.gms.location.places.PlacesApi" to "$gmsPackage.location.places.PlacesApi",
        "com.google.android.gms.location.settings.CHECK_SETTINGS" to "$gmsPackage.location.settings.CHECK_SETTINGS",
        "com.google.android.gms.location.settings.GOOGLE_LOCATION_SETTINGS" to
            "$gmsPackage.location.settings.GOOGLE_LOCATION_SETTINGS",
        "com.google.android.location.settings.GOOGLE_LOCATION_SETTINGS" to
            "$vendorNamespace.android.location.settings.GOOGLE_LOCATION_SETTINGS",
        "com.google.android.gms.location.settings.LOCATION_HISTORY" to "$gmsPackage.location.settings.LOCATION_HISTORY",
        "com.google.android.gms.location.settings.LOCATION_REPORTING_SETTINGS" to
            "$gmsPackage.location.settings.LOCATION_REPORTING_SETTINGS",
        "com.google.android.location.settings.LOCATION_REPORTING_SETTINGS" to
            "$vendorNamespace.android.location.settings.LOCATION_REPORTING_SETTINGS",
        "com.google.android.gms.location.settings.LOCATION_SHARING" to "$gmsPackage.location.settings.LOCATION_SHARING",
        "com.google.android.gms.social.location.activity.service.START" to
            "$gmsPackage.social.location.activity.service.START",
        // Phenotype, MDD, People, Clearcut, Car, Help, DroidGuard, Checkin, Fonts & Wearable
        "com.google.android.gms.phenotype.service.START" to "$gmsPackage.phenotype.service.START",
        "com.google.android.mdd.service.START" to "$vendorNamespace.android.mdd.service.START",
        "com.google.android.mobstore.service.START" to "$vendorNamespace.android.mobstore.service.START",
        "com.google.android.gms.people.service.START" to "$gmsPackage.people.service.START",
        "com.google.android.gms.clearcut.service.START" to "$gmsPackage.clearcut.service.START",
        "com.google.android.gms.clearcut.bootcount.service.START" to "$gmsPackage.clearcut.bootcount.service.START",
        "com.google.android.gms.common.service.START" to "$gmsPackage.common.service.START",
        "com.google.android.gms.common.telemetry.service.START" to "$gmsPackage.common.telemetry.service.START",
        "com.google.android.gms.chimera.container.moduleinstall.ModuleInstallService.START" to
            "$gmsPackage.chimera.container.moduleinstall.ModuleInstallService.START",
        "com.google.android.gms.droidguard.service.START" to "$gmsPackage.droidguard.service.START",
        "com.google.android.gms.gmscompliance.service.START" to "$gmsPackage.gmscompliance.service.START",
        "com.google.android.gms.pseudonymous.service.START" to "$gmsPackage.pseudonymous.service.START",
        "com.google.android.gms.usagereporting.service.START" to "$gmsPackage.usagereporting.service.START",
        "com.google.android.gms.inappreach.service.START" to "$gmsPackage.inappreach.service.START",
        "com.google.android.gms.googlehelp.HELP" to "$gmsPackage.googlehelp.HELP",
        "com.google.android.gms.googlehelp.service.GoogleHelpService.START" to
            "$gmsPackage.googlehelp.service.GoogleHelpService.START",
        "com.google.android.gms.car.service.START" to "$gmsPackage.car.service.START",
        "com.google.android.gms.checkin.BIND_TO_SERVICE" to "$gmsPackage.checkin.BIND_TO_SERVICE",
        "com.google.android.gms.fonts.service.START" to "$gmsPackage.fonts.service.START",
        "com.google.android.gms.search.service.SEARCH_AUTH_START" to "$gmsPackage.search.service.SEARCH_AUTH_START",
        "com.google.android.gms.udc.service.START" to "$gmsPackage.udc.service.START",
        "com.google.android.gms.audit.service.START" to "$gmsPackage.audit.service.START",
        "com.google.android.gms.notifications.service.START" to "$gmsPackage.notifications.service.START",
        "com.google.android.gms.wearable.BIND" to "$gmsPackage.wearable.BIND",
        "com.google.android.gms.wearable.BIND_LISTENER" to "$gmsPackage.wearable.BIND_LISTENER",
        "com.google.android.gms.wearable.DATA_CHANGED" to "$gmsPackage.wearable.DATA_CHANGED",
        "com.google.android.gms.wearable.MESSAGE_RECEIVED" to "$gmsPackage.wearable.MESSAGE_RECEIVED",
    )

    private val exactLiterals: Map<String, String> = permissionMap + actionMap + serviceAndIntentMap + mapOf(
        "com.google" to vendorNamespace,
        "subscribedfeeds" to "$vendorNamespace.subscribedfeeds",
        "com.google.android.gms" to gmsPackage,
        "com.google.android.gsf" to "$vendorNamespace.android.gsf",
        "com.google.android.gsf.login" to "$vendorNamespace.android.gsf.login",
        "com.google.android.gms.auth.accounts" to "$gmsPackage.auth.accounts",
        "com.google.android.gms.chimera" to "$gmsPackage.chimera",
        "com.google.android.gms.fonts" to "$gmsPackage.fonts",
        "com.google.android.gms.phenotype" to "$gmsPackage.phenotype",
    )

    private val contentUriPrefixes: List<Pair<String, String>> = listOf(
        "content://com.google.android.gms.phenotype" to "content://$gmsPackage.phenotype",
        "content://com.google.android.gms." to "content://$gmsPackage.",
        "content://com.google.android.gsf.gservices" to "content://$vendorNamespace.android.gsf.gservices",
        "content://com.google.settings" to "content://$vendorNamespace.settings",
        "content://subscribedfeeds" to "content://$vendorNamespace.subscribedfeeds",
    )

    fun mapDexString(raw: String): String? {
        exactLiterals[raw]?.let { return it }
        for ((srcPrefix, dstPrefix) in contentUriPrefixes) {
            if (raw.startsWith(srcPrefix)) {
                return dstPrefix + raw.substring(srcPrefix.length)
            }
        }
        return null
    }

    companion object {
        const val DEFAULT_VENDOR_NAMESPACE = "app.revanced"
        const val MORPHE_VENDOR_NAMESPACE = "app.morphe"
        const val REVANCED_GMS_PACKAGE = "$DEFAULT_VENDOR_NAMESPACE.android.gms"
        const val MORPHE_GMS_PACKAGE = "$MORPHE_VENDOR_NAMESPACE.android.gms"
    }
}

internal object MapsPatchKernel {

    private val URL_CONNECTION_SUBTYPES = setOf(
        "Ljava/net/URLConnection;",
        "Ljava/net/HttpURLConnection;",
        "Ljavax/net/ssl/HttpsURLConnection;",
        "Ljava/net/JarURLConnection;",
    )

    private val CONTEXT_SUBTYPES = setOf(
        "Landroid/content/Context;",
        "Landroid/content/ContextWrapper;",
        "Landroid/view/ContextThemeWrapper;",
        "Landroid/app/Application;",
        "Landroid/app/Activity;",
        "Landroid/app/Service;",
        "Landroid/app/IntentService;",
    )

    private val GLOBAL_HEADER_WRITER_NAMES = setOf(
        "addHeader",
        "header",
    )

    private val UNSAFE_PKG_SPOOF_CALLEES = setOf(
        "getPackageInfo",
        "getApplicationInfo",
        "resolveContentProvider",
        "getSharedPreferences",
        "getResources",
        "setPackage",
        "getPackageManager",
        "getFilesDir",
        "getCacheDir",
        "getDatabasePath",
        "openFileOutput",
        "checkPermission",
        "checkSelfPermission",
    )

    private val OBJECT_PRODUCING_OPCODES = setOf(
        Opcode.CONST_STRING,
        Opcode.CONST_STRING_JUMBO,
        Opcode.MOVE_RESULT_OBJECT,
        Opcode.IGET_OBJECT,
        Opcode.SGET_OBJECT,
        Opcode.AGET_OBJECT,
        Opcode.CHECK_CAST,
        Opcode.MOVE_OBJECT,
        Opcode.MOVE_OBJECT_FROM16,
        Opcode.MOVE_OBJECT_16,
    )

    /**
     * Resolves the host `<application android:name="...">` class from `AndroidManifest.xml`,
     * walks its superclass chain to find `onCreate()V`, and injects a single clean-room
     * bootstrap call into [RUNTIME_CLASS] `->onApplicationCreate(Landroid/app/Application;)V`.
     */
    fun ensureMapsLifecycleHooked() {
        val state = currentMapsState()
        if (state.lifecycleHooked) return

        var appName = ""
        document("AndroidManifest.xml").use { manifest ->
            val appEl = manifest.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException("Maps X0R: AndroidManifest.xml missing <application> element.")
            appName = appEl.getAttribute("android:name").trim()
        }
        if (appName.isEmpty()) {
            throw PatchException("Maps X0R: <application> has no android:name class to hook.")
        }
        val fqcn = when {
            appName.startsWith(".") -> "$PACKAGE_NAME$appName"
            !appName.contains('.') -> "$PACKAGE_NAME.$appName"
            else -> appName
        }
        var curDesc: String? = "L${fqcn.replace('.', '/')};"
        var targetDesc: String? = null
        var hops = 0
        while (curDesc != null && hops < 12) {
            val cls = classDefByOrNull(curDesc) ?: break
            val hasOnCreate = cls.methods.any { m ->
                m.name == "onCreate" && m.parameterTypes.isEmpty() && m.returnType == "V" && m.implementation != null
            }
            if (hasOnCreate) {
                targetDesc = curDesc
                break
            }
            curDesc = cls.superclass
            hops++
        }
        val resolvedDesc = targetDesc
            ?: throw PatchException("Maps X0R: could not locate Application.onCreate()V starting from $fqcn")

        val mutableCls = mutableClassDefBy(resolvedDesc)
        val onCreate = mutableCls.methods.first {
            it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V" && it.implementation != null
        }
        val impl = onCreate.implementation!!
        val superIdx = impl.instructions.indexOfFirst { insn ->
            insn.opcode == Opcode.INVOKE_SUPER && insn.mapsMethodRef()?.name == "onCreate"
        }
        val insertAt = if (superIdx >= 0) superIdx + 1 else 0
        onCreate.addInstructions(
            insertAt,
            "invoke-static/range { p0 .. p0 }, $RUNTIME_CLASS->onApplicationCreate(Landroid/app/Application;)V",
        )
        state.lifecycleHooked = true
        state.applicationClassDesc = resolvedDesc
    }

    /**
     * Installs KazeXor's clean-room Maps API identity bridge (fixes #84 & #85):
     * 1. Redirects `URLConnection.setRequestProperty`/`addRequestProperty` to normalize
     *    `X-Android-Package` & `X-Android-Cert`.
     * 2. Redirects `MessageDigest` (`digest`/`update`/`reset`) so SHA-1/SHA-256 digests computed
     *    strictly over this APK's own signing cert DER bytes yield Google Maps' official fingerprint.
     * 3. Instruments Cronet / OkHttp / obfuscated `(String, String)` HTTP header writers with
     *    ART-verifier-safe `MapsApiIdentityBridge.normalizeHeaderValue`.
     * 4. Rewrites isolated `Context.getPackageName()` calls inside `X-Android-Package` header
     *    builders that do not invoke local PackageManager/storage APIs.
     */
    fun ensureMapsApiIdentityBridged() {
        val state = currentMapsState()
        if (state.apiIdentityHooked) return
        ensureMapsLifecycleHooked()

        redirectVirtualCalls(
            listOf(
                VirtualCallRedirect(
                    ownerClass = "Ljava/net/URLConnection;",
                    methodName = "setRequestProperty",
                    parameterTypes = listOf("Ljava/lang/String;", "Ljava/lang/String;"),
                    returnType = "V",
                    staticBridge = "$API_IDENTITY_BRIDGE_CLASS->interceptSetRequestProperty(Ljava/net/URLConnection;Ljava/lang/String;Ljava/lang/String;)V",
                ),
                VirtualCallRedirect(
                    ownerClass = "Ljava/net/URLConnection;",
                    methodName = "addRequestProperty",
                    parameterTypes = listOf("Ljava/lang/String;", "Ljava/lang/String;"),
                    returnType = "V",
                    staticBridge = "$API_IDENTITY_BRIDGE_CLASS->interceptAddRequestProperty(Ljava/net/URLConnection;Ljava/lang/String;Ljava/lang/String;)V",
                ),
                VirtualCallRedirect(
                    ownerClass = "Ljava/security/MessageDigest;",
                    methodName = "digest",
                    parameterTypes = listOf("[B"),
                    returnType = "[B",
                    staticBridge = "$API_IDENTITY_BRIDGE_CLASS->interceptDigestBytes(Ljava/security/MessageDigest;[B)[B",
                ),
                VirtualCallRedirect(
                    ownerClass = "Ljava/security/MessageDigest;",
                    methodName = "digest",
                    parameterTypes = emptyList(),
                    returnType = "[B",
                    staticBridge = "$API_IDENTITY_BRIDGE_CLASS->interceptDigestFinal(Ljava/security/MessageDigest;)[B",
                ),
                VirtualCallRedirect(
                    ownerClass = "Ljava/security/MessageDigest;",
                    methodName = "update",
                    parameterTypes = listOf("[B"),
                    returnType = "V",
                    staticBridge = "$API_IDENTITY_BRIDGE_CLASS->interceptUpdateBytes(Ljava/security/MessageDigest;[B)V",
                ),
                VirtualCallRedirect(
                    ownerClass = "Ljava/security/MessageDigest;",
                    methodName = "update",
                    parameterTypes = listOf("[B", "I", "I"),
                    returnType = "V",
                    staticBridge = "$API_IDENTITY_BRIDGE_CLASS->interceptUpdateSlice(Ljava/security/MessageDigest;[BII)V",
                ),
                VirtualCallRedirect(
                    ownerClass = "Ljava/security/MessageDigest;",
                    methodName = "reset",
                    parameterTypes = emptyList(),
                    returnType = "V",
                    staticBridge = "$API_IDENTITY_BRIDGE_CLASS->interceptReset(Ljava/security/MessageDigest;)V",
                ),
            ),
        )

        instrumentHttpHeaderWriters()
        instrumentScopedApiPackageBuilders()
        state.apiIdentityHooked = true
    }

    /**
     * Bypasses Google Maps' bundled `GoogleSignatureVerifier` and `GooglePlayServicesUtilLight`
     * checks so re-signed, side-by-side Clone, and MicroG-RE builds never abort tile/account init.
     */
    fun ensurePlayServicesSelfCheckBypassed() {
        val state = currentMapsState()
        if (state.playServicesBypassed) return

        var sigVerifierCls: String? = null
        var sigVerifierMethod: String? = null
        var gmsAvailCls: String? = null
        var gmsAvailMethod: String? = null

        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                val insns = m.implementation?.instructions ?: continue
                if (sigVerifierCls == null && m.returnType == "Z" &&
                    m.parameterTypes.size == 2 &&
                    m.parameterTypes[0].toString() == "Landroid/content/pm/PackageInfo;" &&
                    m.parameterTypes[1].toString() == "Z" &&
                    insns.any { it.mapsStringRef() == "Unable to obtain package certificate history." }
                ) {
                    sigVerifierCls = cls.type
                    sigVerifierMethod = m.name
                }
                if (gmsAvailCls == null && m.returnType == "I" &&
                    m.parameterTypes.size == 2 &&
                    m.parameterTypes[0].toString() == "Landroid/content/Context;" &&
                    m.parameterTypes[1].toString() == "I" &&
                    insns.any { it.mapsStringRef() == "com.google.android.gms.version" }
                ) {
                    gmsAvailCls = cls.type
                    gmsAvailMethod = m.name
                }
            }
        }

        if (sigVerifierCls != null && sigVerifierMethod != null) {
            val mutCls = mutableClassDefBy(sigVerifierCls!!)
            val mut = mutCls.methods.firstOrNull {
                it.name == sigVerifierMethod && it.returnType == "Z" &&
                    it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/content/pm/PackageInfo;", "Z")
            }
            if (mut != null && mut.mapsLocalRegisterCount() >= 1) {
                mut.addInstructions(0, "const/4 v0, 0x1\nreturn v0")
            }
        }

        if (gmsAvailCls != null && gmsAvailMethod != null) {
            val mutCls = mutableClassDefBy(gmsAvailCls!!)
            val mut = mutCls.methods.firstOrNull {
                it.name == gmsAvailMethod && it.returnType == "I" &&
                    it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/content/Context;", "I")
            }
            if (mut != null && mut.mapsLocalRegisterCount() >= 1) {
                mut.addInstructions(0, "const/4 v0, 0x0\nreturn v0")
            }
        }

        state.playServicesBypassed = true
    }

    /**
     * Relaxes Google's PhenotypeClientHelper `ApplicationInfo.FLAG_SYSTEM` (0x81 / 0x1) gate so
     * non-root user-installed MicroG-RE Phenotype ContentProvider is accepted cleanly.
     */
    fun ensurePhenotypeSystemFlagRelaxed(): Int {
        val state = currentMapsState()
        if (state.phenotypeFlagRelaxed) return 0

        val candidateTypes = mutableListOf<String>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            if (cls.mapsHasString("Must call PhenotypeFlagInitializer.maybeInit() first") &&
                cls.mapsHasString("com.google.android.gms.phenotype")
            ) {
                candidateTypes += cls.type
            }
        }

        var relaxed = 0
        for (clsType in candidateTypes) {
            val mutCls = mutableClassDefBy(clsType)
            for (mutMethod in mutCls.methods) {
                val insns = mutMethod.implementation?.instructions?.toList() ?: continue
                val hasInitMsg = insns.any { it.mapsStringRef() == "Must call PhenotypeFlagInitializer.maybeInit() first" }
                val hasResolveProvider = insns.any {
                    val r = it.mapsMethodRef()
                    r != null && r.definingClass == "Landroid/content/pm/PackageManager;" && r.name == "resolveContentProvider"
                }
                if (!hasInitMsg || !hasResolveProvider) continue
                for (i in 1 until insns.size) {
                    val insn = insns[i]
                    val prev = insns[i - 1]
                    if ((insn.opcode == Opcode.AND_INT_LIT16 || insn.opcode == Opcode.AND_INT_LIT8) &&
                        insn.mapsIntLiteral() in setOf(0x81, 0x1) &&
                        prev.opcode == Opcode.IGET &&
                        prev.mapsFieldRef()?.definingClass == "Landroid/content/pm/ApplicationInfo;" &&
                        prev.mapsFieldRef()?.name == "flags"
                    ) {
                        val reg = (insn as? TwoRegisterInstruction)?.registerA ?: continue
                        val constOp = if (reg < 16) "const/4 v$reg, 0x1" else "const/16 v$reg, 0x1"
                        mutMethod.replaceInstruction(i, constOp)
                        relaxed++
                    }
                }
            }
        }
        state.phenotypeFlagRelaxed = true
        return relaxed
    }

    private fun instrumentHttpHeaderWriters(): Int {
        val candidateTypes = mutableListOf<Pair<String, Boolean>>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            val hasAndroidHeaderConst = cls.mapsHasStringIgnoreCase("X-Android-Package") ||
                cls.mapsHasStringIgnoreCase("X-Android-Cert")
            val hit = cls.methods.any { m ->
                m.implementation?.instructions?.any { insn ->
                    isHeaderWriterInvoke(insn, hasAndroidHeaderConst)
                } == true
            }
            if (hit) candidateTypes += (cls.type to hasAndroidHeaderConst)
        }

        var instrumented = 0
        for ((clsType, hasAndroidHeaderConst) in candidateTypes) {
            val mutCls = mutableClassDefBy(clsType)
            for (mutMethod in mutCls.methods) {
                val insns = mutMethod.implementation?.instructions?.toList() ?: continue
                for (i in insns.indices.reversed()) {
                    val insn = insns[i]
                    if (!isHeaderWriterInvoke(insn, hasAndroidHeaderConst)) continue
                    when (insn) {
                        is FiveRegisterInstruction -> {
                            if (insn.registerCount != 3) continue
                            val keyReg = insn.registerD
                            val valReg = insn.registerE
                            if (keyReg == valReg || !isSafeStringRegisterForRewrite(insns, i, valReg)) continue
                            mutMethod.addInstructions(
                                i,
                                """
                                    invoke-static { v$keyReg, v$valReg }, $API_IDENTITY_BRIDGE_CLASS->normalizeHeaderValue(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
                                    move-result-object v$valReg
                                """.trimIndent(),
                            )
                            instrumented++
                        }
                        is RegisterRangeInstruction -> {
                            if (insn.registerCount != 3) continue
                            val keyReg = insn.startRegister + 1
                            val valReg = insn.startRegister + 2
                            if (valReg >= 256 || !isSafeStringRegisterForRewrite(insns, i, valReg)) continue
                            mutMethod.addInstructions(
                                i,
                                """
                                    invoke-static/range { v$keyReg .. v$valReg }, $API_IDENTITY_BRIDGE_CLASS->normalizeHeaderValue(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
                                    move-result-object v$valReg
                                """.trimIndent(),
                            )
                            instrumented++
                        }
                    }
                }
            }
        }
        return instrumented
    }

    private fun isHeaderWriterInvoke(insn: Instruction, allowAnyTwoStringMethod: Boolean): Boolean {
        val op = insn.opcode
        if (op != Opcode.INVOKE_VIRTUAL && op != Opcode.INVOKE_VIRTUAL_RANGE &&
            op != Opcode.INVOKE_INTERFACE && op != Opcode.INVOKE_INTERFACE_RANGE
        ) {
            return false
        }
        val ref = insn.mapsMethodRef() ?: return false
        if (ref.parameterTypes.size != 2 ||
            ref.parameterTypes[0].toString() != "Ljava/lang/String;" ||
            ref.parameterTypes[1].toString() != "Ljava/lang/String;"
        ) {
            return false
        }
        if (isMapsSubtypeOf(ref.definingClass, "Ljava/net/URLConnection;")) return false
        if (ref.name in GLOBAL_HEADER_WRITER_NAMES) return true
        return allowAnyTwoStringMethod
    }

    private fun instrumentScopedApiPackageBuilders(): Int {
        val candidateTypes = mutableListOf<String>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            if (cls.mapsHasStringIgnoreCase("X-Android-Package")) {
                candidateTypes += cls.type
            }
        }
        var rewritten = 0
        for (clsType in candidateTypes) {
            val mutCls = mutableClassDefBy(clsType)
            for (mutMethod in mutCls.methods) {
                val insns = mutMethod.implementation?.instructions?.toList() ?: continue
                val mentionsHeader = insns.any { it.mapsStringRef()?.equals("X-Android-Package", ignoreCase = true) == true }
                if (!mentionsHeader) continue
                val callsLocalApi = insns.any { it.mapsMethodRef()?.name in UNSAFE_PKG_SPOOF_CALLEES }
                if (callsLocalApi) continue
                for (i in insns.indices.reversed()) {
                    val insn = insns[i]
                    if (insn.opcode != Opcode.INVOKE_VIRTUAL && insn.opcode != Opcode.INVOKE_VIRTUAL_RANGE) continue
                    val ref = insn.mapsMethodRef() ?: continue
                    if (ref.name != "getPackageName" || ref.parameterTypes.isNotEmpty() || ref.returnType != "Ljava/lang/String;") {
                        continue
                    }
                    if (!isMapsSubtypeOf(ref.definingClass, "Landroid/content/Context;")) continue
                    val replacement = formatStaticReplacement(
                        insn,
                        "$API_IDENTITY_BRIDGE_CLASS->getApiPackageName(Landroid/content/Context;)Ljava/lang/String;",
                    ) ?: continue
                    mutMethod.replaceInstruction(i, replacement)
                    rewritten++
                }
            }
        }
        return rewritten
    }

    private fun hasAnyConstZeroWriteTo(insns: List<Instruction>, reg: Int): Boolean = insns.any { insn ->
        (insn.opcode == Opcode.CONST_4 || insn.opcode == Opcode.CONST_16 ||
            insn.opcode == Opcode.CONST || insn.opcode == Opcode.CONST_HIGH16) &&
            (insn as? OneRegisterInstruction)?.registerA == reg &&
            insn.mapsIntLiteral() == 0
    }

    private fun isSafeStringRegisterForRewrite(insns: List<Instruction>, callIdx: Int, reg: Int): Boolean {
        if (!hasAnyConstZeroWriteTo(insns, reg)) return true
        val floor = maxOf(0, callIdx - 24)
        for (j in (callIdx - 1) downTo floor) {
            val prev = insns[j]
            val op = prev.opcode
            if (prev is OffsetInstruction || op == Opcode.RETURN_VOID || op == Opcode.RETURN ||
                op == Opcode.RETURN_WIDE || op == Opcode.RETURN_OBJECT || op == Opcode.THROW
            ) {
                return false
            }
            if (op in OBJECT_PRODUCING_OPCODES && (prev as? OneRegisterInstruction)?.registerA == reg) {
                return true
            }
            if ((op == Opcode.CONST_4 || op == Opcode.CONST_16 || op == Opcode.CONST || op == Opcode.CONST_HIGH16) &&
                (prev as? OneRegisterInstruction)?.registerA == reg
            ) {
                return false
            }
        }
        return false
    }

    /** Flips a `public static boolean <methodName>()` marker in `ZaxorMapsPrefs` to return `true`. */
    fun markMapsPatched(vararg markerNames: String) {
        val state = currentMapsState()
        val missing = markerNames.filter { it !in state.markedPatched }
        if (missing.isEmpty()) return
        val prefsCls = mutableClassDefBy(PREFS_CLASS)
        for (name in missing) {
            val m = prefsCls.methods.firstOrNull {
                it.name == name && it.parameterTypes.isEmpty() && it.returnType == "Z"
            } ?: throw PatchException("Maps X0R: marker $PREFS_CLASS->$name()Z not found")
            m.addInstructions(
                0,
                """
                    const/4 v0, 0x1
                    return v0
                """.trimIndent(),
            )
            state.markedPatched.add(name)
        }
    }

    /** Injects a default key/value into `MapsX0RRuntime.onApplicationCreate(Application)`. */
    fun applyMapsDefault(key: String, value: String) {
        val state = currentMapsState()
        val token = "$key=$value"
        if (!state.appliedDefaults.add(token)) return
        ensureMapsLifecycleHooked()
        val appDesc = state.applicationClassDesc ?: return
        val appCls = mutableClassDefBy(appDesc)
        val onCreate = appCls.methods.first {
            it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V" && it.implementation != null
        }
        val hookIdx = onCreate.implementation!!.instructions.indexOfFirst { insn ->
            insn.mapsMethodRef()?.let { it.definingClass == RUNTIME_CLASS && it.name == "onApplicationCreate" } == true
        }
        if (hookIdx >= 0 && onCreate.mapsLocalRegisterCount() >= 2) {
            val escKey = escapeSmaliString(key)
            val escVal = escapeSmaliString(value)
            onCreate.addInstructions(
                hookIdx + 1,
                """
                    const-string v0, "$escKey"
                    const-string v1, "$escVal"
                    invoke-static { p0, v0, v1 }, $RUNTIME_CLASS->applyDefault(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;)V
                """.trimIndent(),
            )
        }
    }

    data class VirtualCallRedirect(
        val ownerClass: String,
        val methodName: String,
        val parameterTypes: List<String>,
        val returnType: String,
        val staticBridge: String,
    )

    private fun isMapsSubtypeOf(subType: String, superType: String): Boolean {
        if (subType == superType) return true
        if (superType == "Ljava/net/URLConnection;" && subType in URL_CONNECTION_SUBTYPES) return true
        if (superType == "Landroid/content/Context;" && subType in CONTEXT_SUBTYPES) return true
        var cur: String? = subType
        var hops = 0
        while (cur != null && hops < 16) {
            if (cur == superType) return true
            if (superType == "Ljava/net/URLConnection;" && cur in URL_CONNECTION_SUBTYPES) return true
            if (superType == "Landroid/content/Context;" && cur in CONTEXT_SUBTYPES) return true
            val def = classDefByOrNull(cur) ?: break
            if (superType in def.interfaces) return true
            cur = def.superclass
            hops++
        }
        return false
    }

    private fun formatStaticReplacement(insn: Instruction, staticBridge: String): String? = when (insn) {
        is FiveRegisterInstruction -> {
            val regs = listOf(
                insn.registerC, insn.registerD, insn.registerE, insn.registerF, insn.registerG,
            ).take(insn.registerCount).joinToString(", ") { "v$it" }
            "invoke-static { $regs }, $staticBridge"
        }
        is RegisterRangeInstruction -> {
            val start = insn.startRegister
            val end = start + insn.registerCount - 1
            "invoke-static/range { v$start .. v$end }, $staticBridge"
        }
        else -> null
    }

    /**
     * Redirects matching Android/Java SDK virtual/interface call sites (including subtypes) across
     * all non-extension DEX classes to a static bridge method taking `(receiver, args...) -> returnType`.
     * Preserves `invoke-super` to avoid wrapper recursion.
     */
    fun redirectVirtualCalls(redirects: List<VirtualCallRedirect>): Int {
        if (redirects.isEmpty()) return 0
        val rulesByName = redirects.groupBy { it.methodName }
        val candidateTypes = mutableListOf<String>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            val hit = cls.methods.any { m ->
                m.implementation?.instructions?.any { insn ->
                    val op = insn.opcode
                    if (op != Opcode.INVOKE_VIRTUAL && op != Opcode.INVOKE_VIRTUAL_RANGE &&
                        op != Opcode.INVOKE_INTERFACE && op != Opcode.INVOKE_INTERFACE_RANGE
                    ) {
                        return@any false
                    }
                    val r = insn.mapsMethodRef() ?: return@any false
                    val cands = rulesByName[r.name] ?: return@any false
                    cands.any { it.matches(r) }
                } == true
            }
            if (hit) candidateTypes.add(cls.type)
        }
        var total = 0
        for (type in candidateTypes) {
            val mCls = mutableClassDefBy(type)
            for (m in mCls.methods) {
                val impl = m.implementation ?: continue
                val insns = impl.instructions.toList()
                for (i in insns.indices.reversed()) {
                    val insn = insns[i]
                    val op = insn.opcode
                    if (op != Opcode.INVOKE_VIRTUAL && op != Opcode.INVOKE_VIRTUAL_RANGE &&
                        op != Opcode.INVOKE_INTERFACE && op != Opcode.INVOKE_INTERFACE_RANGE
                    ) {
                        continue
                    }
                    val ref = insn.mapsMethodRef() ?: continue
                    val target = rulesByName[ref.name]?.firstOrNull { it.matches(ref) } ?: continue
                    val replacement = formatStaticReplacement(insn, target.staticBridge) ?: continue
                    m.replaceInstruction(i, replacement)
                    total++
                }
            }
        }
        return total
    }

    private fun VirtualCallRedirect.matches(ref: MethodReference): Boolean =
        ref.name == methodName &&
            ref.returnType == returnType &&
            ref.parameterTypes.size == parameterTypes.size &&
            ref.parameterTypes.zip(parameterTypes).all { (a, b) -> a.toString() == b } &&
            isMapsSubtypeOf(ref.definingClass, ownerClass)

    /**
     * Prepends a double-back exit guard into `onBackPressed()V` on `MapsActivity` subclasses
     * (standard public Android Activity callback — zero obfuscated names).
     */
    fun hookMapsActivityOnBackPressed(): Int {
        val candidates = mutableListOf<String>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            if (!cls.type.endsWith("MapsActivity;")) return@classDefForEach
            if (cls.methods.any { it.name == "onBackPressed" && it.parameterTypes.isEmpty() && it.returnType == "V" && it.implementation != null }) {
                candidates.add(cls.type)
            }
        }
        var hooked = 0
        for (type in candidates) {
            val mCls = mutableClassDefBy(type)
            val m: MutableMethod = mCls.methods.first {
                it.name == "onBackPressed" && it.parameterTypes.isEmpty() && it.returnType == "V" && it.implementation != null
            }
            if (m.mapsLocalRegisterCount() < 1) continue
            val orig = m.getInstruction(0)
            m.addInstructionsWithLabels(
                0,
                """
                    invoke-static/range { p0 .. p0 }, $RUNTIME_CLASS->shouldConsumeBackPress(Landroid/app/Activity;)Z
                    move-result v0
                    if-eqz v0, :maps_allow_back
                    return-void
                """.trimIndent(),
                ExternalLabel("maps_allow_back", orig),
            )
            hooked++
        }
        return hooked
    }

    /**
     * Rewrites matching `const-string` / `const-string/jumbo` literals across all non-extension
     * DEX classes using [mapper], returning total rewritten sites.
     */
    fun rewriteDexStringLiterals(
        skipMethod: (Method) -> Boolean = { false },
        mapper: (String) -> String?,
    ): Int {
        val candidates = mutableListOf<String>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            val hit = cls.methods.any { m ->
                !skipMethod(m) &&
                    m.implementation?.instructions?.any { insn ->
                        (insn.opcode == Opcode.CONST_STRING || insn.opcode == Opcode.CONST_STRING_JUMBO) &&
                            insn.mapsStringRef()?.let(mapper) != null
                    } == true
            }
            if (hit) candidates.add(cls.type)
        }
        var count = 0
        for (type in candidates) {
            val mCls = mutableClassDefBy(type)
            for (m in mCls.methods) {
                if (skipMethod(m)) continue
                val impl = m.implementation ?: continue
                val insns = impl.instructions.toList()
                for (i in insns.indices.reversed()) {
                    val insn = insns[i]
                    if (insn.opcode != Opcode.CONST_STRING && insn.opcode != Opcode.CONST_STRING_JUMBO) continue
                    val orig = insn.mapsStringRef() ?: continue
                    val mapped = mapper(orig) ?: continue
                    val reg = (insn as OneRegisterInstruction).registerA
                    val op = if (insn.opcode == Opcode.CONST_STRING_JUMBO) "const-string/jumbo" else "const-string"
                    m.replaceInstruction(i, "$op v$reg, \"${escapeSmaliString(mapped)}\"")
                    count++
                }
            }
        }
        return count
    }

    private fun escapeSmaliString(s: String): String = buildString(s.length) {
        for (ch in s) {
            when (ch) {
                '\\' -> append("\\\\")
                '"' -> append("\\\"")
                '\n' -> append("\\n")
                '\r' -> append("\\r")
                '\t' -> append("\\t")
                else -> append(ch)
            }
        }
    }
}
