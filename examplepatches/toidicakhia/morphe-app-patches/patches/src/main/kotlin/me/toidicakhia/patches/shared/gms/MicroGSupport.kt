// patches/src/main/kotlin/me/toidicakhia/patches/shared/gms/MicroGSupport.kt
package me.toidicakhia.patches.shared.gms

import app.morphe.patcher.patch.*

import app.morphe.patcher.*
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.findMutableMethodOf
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderInstruction
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11n
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21s
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction31c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction3rc
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10x
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference
import me.toidicakhia.patches.shared.gms.GmsConstants.QUERIES_PACKAGES
import me.toidicakhia.patches.util.addMetaData
import org.w3c.dom.Document
import org.w3c.dom.Element

private val PACKAGE_PREFIX_REGEX = Regex("""^[a-zA-Z][a-zA-Z0-9_]*(\.[a-zA-Z][a-zA-Z0-9_]*)+$""")
internal val CERT_SHA1_HEX = Regex("^[0-9A-Fa-f]{40}$")

internal const val ANDROID_GMS_PACKAGE_SUFFIX = ".android.gms"

internal fun isValidSha1Hex(value: String?): Boolean =
    CERT_SHA1_HEX.matches(value?.trim().orEmpty())

/**
 * Returns the vendor group ID for a configured GmsCore provider. Users may
 * enter either the short vendor group ID (for example `app.morphe`) or the
 * full GmsCore package name shown by the installed MicroG app (for example
 * `app.morphe.android.gms`). The latter is normalized to the vendor group ID
 * so every generated package, permission, action, authority and account type
 * uses the same prefix. Repeated `.android.gms` suffixes are folded as well.
 */
internal fun normalizeVendorGroupId(value: String?): String {
    var vendor = value?.trim().orEmpty()
    while (vendor.endsWith(ANDROID_GMS_PACKAGE_SUFFIX)) {
        vendor = vendor.removeSuffix(ANDROID_GMS_PACKAGE_SUFFIX)
    }
    return vendor
}

internal fun isValidVendorGroupId(value: String?): Boolean {
    val normalized = normalizeVendorGroupId(value)
    if (normalized.isEmpty()) return false
    if (!PACKAGE_PREFIX_REGEX.matches(normalized)) return false
    return normalized != "com.google" && !normalized.startsWith("com.google.")
}

internal fun rewriteGmsString(
    value: String,
    exactReplacements: Map<String, String>,
    authorityReplacements: Map<String, String>,
): String? = exactReplacements[value] ?: if (value.startsWith("content://")) {
    val authorityEnd = value.indexOfAny(charArrayOf('/', '?', '#'), startIndex = 10)
        .let { if (it == -1) value.length else it }
    val authority = value.substring(10, authorityEnd)
    val replacementAuthority = authorityReplacements[authority]
    if (replacementAuthority != null) {
        "content://$replacementAuthority${value.substring(authorityEnd)}"
    } else {
        null
    }
} else {
    null
}

/**
 * Hands the vendor group ID and permission rewrites from a MicroG bytecode
 * patch to its companion resource patch, plus the package name and signing
 * certificate SHA-1 the installed GmsCore should spoof for this app. Only
 * one app is patched per run, so a single holder serves every app using it.
 */
internal object MicroGResourceSession {
    @Volatile
    var pending: Pair<String, Map<String, String>>? = null

    @Volatile
    var spoofedPackageName: String = ""

    @Volatile
    var spoofedSignatureSha1: String = ""

    fun reset() {
        pending = null
        spoofedPackageName = ""
        spoofedSignatureSha1 = ""
    }
}

internal val microGResourcePatch = patch {
    execute {
        MicroGResourceSession.reset()
    }

    finalize {
        try {
            val (vendorGroupId, permissionReplacements) = MicroGResourceSession.pending ?: return@finalize
            document("AndroidManifest.xml").use { manifest ->
                applyMicroGManifestEdits(manifest, vendorGroupId, permissionReplacements,
                    MicroGResourceSession.spoofedPackageName, MicroGResourceSession.spoofedSignatureSha1)
            }
        } finally {
            MicroGResourceSession.reset()
        }
    }
}

internal fun applyMicroGManifestEdits(
    doc: Document,
    vendorGroupId: String,
    permissionReplacements: Map<String, String>,
    spoofedPackageName: String,
    spoofedSignatureSha1: String,
) {
    val vendor = normalizeVendorGroupId(vendorGroupId)
    val gmsCorePackageName = "$vendor.android.gms"

    val allElements = doc.getElementsByTagName("*")
    for (i in 0 until allElements.length) {
        val element = allElements.item(i) as? Element ?: continue
        val attrs = element.attributes ?: continue
        for (j in 0 until attrs.length) {
            val attr = attrs.item(j) ?: continue
            val value = attr.nodeValue ?: continue
            val updated = permissionReplacements[value]
                ?: if (value.contains("com.google.android.c2dm")) {
                    value.replace("com.google.android.c2dm", "$vendor.android.c2dm")
                } else {
                    null
                }
            if (updated != null && updated != value) {
                attr.nodeValue = updated
            }
        }
    }

    val queries = doc.getElementsByTagName("queries").item(0) as? Element
        ?: doc.createElement("queries").also { doc.documentElement.appendChild(it) }
    val existingQueryPackages = mutableSetOf<String>()
    val queryChildren = queries.childNodes
    for (i in 0 until queryChildren.length) {
        val child = queryChildren.item(i) as? Element ?: continue
        if (child.tagName == "package") {
            child.getAttribute("android:name").takeIf { it.isNotEmpty() }?.let(existingQueryPackages::add)
        }
    }
    (listOf(gmsCorePackageName) + QUERIES_PACKAGES).distinct()
        .filterNot { it in existingQueryPackages }
        .forEach { packageName ->
            val pkgEl = doc.createElement("package")
            pkgEl.setAttribute("android:name", packageName)
            queries.appendChild(pkgEl)
        }

    // Older MicroG / Vanced builds and forks that keep the check gate
    // signature spoofing behind this requested permission (also requested
    // by WaggBR/Wagg13Patch_Morphe's ClaudeGmsCoreSupportPatch manifest).
    val fakeSignaturePermission = "org.microg.gms.permission.FAKE_PACKAGE_SIGNATURE"
    val usesPermissions = doc.getElementsByTagName("uses-permission")
    val hasFakeSignaturePermission = (0 until usesPermissions.length).any { index ->
        (usesPermissions.item(index) as? Element)?.getAttribute("android:name") == fakeSignaturePermission
    }
    if (!hasFakeSignaturePermission) {
        val permission = doc.createElement("uses-permission")
        permission.setAttribute("android:name", fakeSignaturePermission)
        doc.documentElement.appendChild(permission)
    }

    // Package and signature spoofing keys are built from the configured provider
    // package, so Morphe MicroG 8 (app.morphe.android.gms) reads the metadata
    // without the legacy app.revanced marker that makes MicroG 8 treat the app
    // as depending on old MicroG-RE (LegacyMicroG).
    doc.addMetaData("$gmsCorePackageName.SPOOFED_PACKAGE_NAME", spoofedPackageName)
    doc.addMetaData("$gmsCorePackageName.SPOOFED_PACKAGE_SIGNATURE", spoofedSignatureSha1)
    doc.addMetaData("$vendor.MICROG_PACKAGE_NAME", gmsCorePackageName)
}

/**
 * Exact string-literal replacements from stock GMS identifiers to the
 * GmsCore vendor group ID: the vendor package itself, permissions,
 * service actions, content authorities, and the AndroidX Credentials
 * Google ID token option type (see [GmsConstants.CREDENTIAL_TYPES]).
 */
internal fun microGExactStringReplacements(
    vendorGroupId: String,
    permissionReplacements: Map<String, String>,
): Map<String, String> = buildMap {
    val vendor = normalizeVendorGroupId(vendorGroupId)
    put("com.google", vendor)
    put("com.google.android.gms", "$vendor.android.gms")
    putAll(permissionReplacements)
    (GmsConstants.ACTIONS + GmsConstants.AUTHORITIES + GmsConstants.CREDENTIAL_TYPES).forEach { value ->
        put(value, value.replaceFirst("com.google", vendor))
    }
}

private const val PRE_U_MIN_GMS_APK_VERSION = 252400000
private const val GET_CREDENTIAL_RESPONSE_EXTRA =
    "android.service.credentials.extra.GET_CREDENTIAL_RESPONSE"
private const val GET_CREDENTIAL_EXCEPTION_EXTRA =
    "android.service.credentials.extra.GET_CREDENTIAL_EXCEPTION"
private const val CREDENTIAL_EXTRA_TYPE =
    "androidx.credentials.provider.extra.EXTRA_CREDENTIAL_TYPE"
private const val CREDENTIAL_EXTRA_DATA =
    "androidx.credentials.provider.extra.EXTRA_CREDENTIAL_DATA"
private const val CREDENTIAL_EXCEPTION_TYPE =
    "androidx.credentials.provider.extra.CREATE_CREDENTIAL_EXCEPTION_TYPE"
private const val CREDENTIAL_EXCEPTION_MESSAGE =
    "androidx.credentials.provider.extra.CREATE_CREDENTIAL_EXCEPTION_MESSAGE"
internal const val PENDING_INTENT_BAL_MIN_SDK = 34
internal const val PENDING_INTENT_BAL_START_MODE = 1
internal const val PENDING_INTENT_BAL_HELPER_NAME = "microgPendingIntentBalOptions"

internal val CREDENTIAL_HIDDEN_ACTIVITY_CLASSES = listOf("Landroidx/credentials/playservices/HiddenActivity;",
    "Landroidx/credentials/playservices/controllers/identityauth/HiddenActivity;",
    "Landroidx/credentials/playservices/controllers/identitycredentials/IdentityCredentialApiHiddenActivity;")

private val START_INTENT_SENDER_7ARG_PARAMS = listOf("Landroid/content/IntentSender;", "I", "Landroid/content/Intent;",
    "I", "I", "I", "Landroid/os/Bundle;")

/**
 * CredentialProviderPlayServicesImpl.onGetCredential routing gate in
 * AndroidX credentials-play-services: after checking
 * isAvailableOnDevice(252400000) the provider picks its flow from the
 * result register. Ported from upstream Morphe's GmsCore credential
 * routing (MorpheApp/morphe-patches, via hxreborn/morphe-patches
 * PlayServicesCredentialProviderPatch.kt): forcing the result to
 * false keeps routing on the Play Services sign-in path that GmsCore
 * implements instead of the gated path that fails without stock GMS.
 * Newer AndroidX credentials versions removed the literal/gate, so
 * this is a no-op there (matchOrNull); callers with pinned
 * fingerprints (Claude) cover those builds separately.
 */
internal object PlayServicesGetCredentialRoutingFingerprint : Fingerprint(
    name = "onGetCredential",
    returnType = "V",
    filters = listOf(
        literal(PRE_U_MIN_GMS_APK_VERSION),
        methodCall(name = "isAvailableOnDevice", parameters = listOf("I"), returnType = "Z"),
        opcode(Opcode.MOVE_RESULT, location = MatchAfterImmediately()),
    ),
)

internal fun zeroConstInstruction(register: Int): BuilderInstruction =
    if (register < 16) {
        BuilderInstruction11n(Opcode.CONST_4, register, 0)
    } else {
        BuilderInstruction21s(Opcode.CONST_16, register, 0)
    }

/**
 * Applies [PlayServicesGetCredentialRoutingFingerprint] and
 * [patchPendingIntentBalOptIn] when present.
 * Must run before [rewriteMicroGStrings], like the other GMS
 * availability/routing fingerprints that match on stock GMS shapes.
 */
internal fun patchPlayServicesCredentialRouting() {
    PlayServicesGetCredentialRoutingFingerprint.matchOrNull()?.let { match ->
        val (_, _, availabilityResult) = match.instructionMatches
        val register = (availabilityResult.instruction as OneRegisterInstruction).registerA
        match.method.implementation?.addInstruction(
            availabilityResult.index + 1,
            zeroConstInstruction(register),
        )
    }
    patchPendingIntentBalOptIn()
}

/**
 * Patches 7-arg `Activity.startIntentSenderForResult(..., Bundle)` calls in AndroidX Credential
 * Play Services hidden activities to merge Android 14+ PendingIntent BAL opt-in `ActivityOptions`
 * (`MODE_BACKGROUND_ACTIVITY_START_ALLOWED = 1`) into the options `Bundle` when
 * `Build.VERSION.SDK_INT >= 34`, returning the original `Bundle` unchanged on API < 34.
 *
 * Returns the number of patched callsites, or `0` safely when none of the target hidden
 * activities or 7-arg callsites are present in the APK.
 */
internal fun patchPendingIntentBalOptIn(): Int {
    var totalPatched = 0
    for (classDescriptor in CREDENTIAL_HIDDEN_ACTIVITY_CLASSES) {
        val classDef = classDefByOrNull(classDescriptor) ?: continue
        val hasTargetCall = classDef.methods.any { method ->
            method.implementation?.instructions?.any(::isStartIntentSender7ArgCall) == true
        }
        if (!hasTargetCall) continue

        val mutableClass = mutableClassDefBy(classDef)
        if (mutableClass.methods.none {
                it.name == PENDING_INTENT_BAL_HELPER_NAME &&
                    it.parameterTypes.map { param -> param.toString() } == listOf("Landroid/os/Bundle;")
            }
        ) {
            mutableClass.methods.add(createPendingIntentBalOptionsMethod(mutableClass.type))
        }

        for (method in mutableClass.methods) {
            if (method.name == PENDING_INTENT_BAL_HELPER_NAME) continue
            totalPatched += patchPendingIntentBalCallsites(method, mutableClass.type)
        }
    }
    return totalPatched
}

internal fun createPendingIntentBalOptionsMethod(definingClass: String): MutableMethod {
    val minSdkHex = "0x${PENDING_INTENT_BAL_MIN_SDK.toString(16)}"
    val modeHex = "0x${PENDING_INTENT_BAL_START_MODE.toString(16)}"
    val smaliBody =
        """
        sget v0, Landroid/os/Build${'$'}VERSION;->SDK_INT:I
        const/16 v1, $minSdkHex
        if-lt v0, v1, :legacy
        invoke-static {}, Landroid/app/ActivityOptions;->makeBasic()Landroid/app/ActivityOptions;
        move-result-object v0
        const/4 v1, $modeHex
        invoke-virtual {v0, v1}, Landroid/app/ActivityOptions;->setPendingIntentBackgroundActivityStartMode(I)Landroid/app/ActivityOptions;
        move-result-object v0
        invoke-virtual {v0}, Landroid/app/ActivityOptions;->toBundle()Landroid/os/Bundle;
        move-result-object v0
        if-eqz p0, :return_bal
        new-instance v1, Landroid/os/Bundle;
        invoke-direct {v1, p0}, Landroid/os/Bundle;-><init>(Landroid/os/Bundle;)V
        invoke-virtual {v1, v0}, Landroid/os/Bundle;->putAll(Landroid/os/Bundle;)V
        return-object v1
        :return_bal
        return-object v0
        :legacy
        return-object p0
        """.trimIndent()

    val method = MutableMethod(
        ImmutableMethod(
            definingClass,
            PENDING_INTENT_BAL_HELPER_NAME,
            listOf(ImmutableMethodParameter("Landroid/os/Bundle;", emptySet(), null)),
            "Landroid/os/Bundle;",
            AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
            emptySet(),
            emptySet(),
            ImmutableMethodImplementation(
                3,
                listOf(ImmutableInstruction10x(Opcode.NOP)),
                emptyList(),
                emptyList(),
            ),
        ),
    )
    method.addInstructions(0, smaliBody)
    val lastIdx = method.implementation!!.instructions.lastIndex
    method.removeInstruction(lastIdx)
    return method
}

internal fun patchPendingIntentBalCallsites(method: MutableMethod, definingClass: String): Int {
    val impl = method.implementation ?: return 0
    val insns = impl.instructions.toList()
    val matchIndices = insns.indices.filter { isStartIntentSender7ArgCall(insns[it]) }
    if (matchIndices.isEmpty()) return 0

    val helperRef = ImmutableMethodReference(definingClass, PENDING_INTENT_BAL_HELPER_NAME,
        listOf("Landroid/os/Bundle;"), "Landroid/os/Bundle;")

    for (callIndex in matchIndices.asReversed()) {
        val rangeInsn = insns[callIndex] as RegisterRangeInstruction
        val optionsReg = rangeInsn.startRegister + 7
        if (optionsReg !in 0..255) {
            throw PatchException(
                "Unsupported options register v$optionsReg in $definingClass->${method.name}",
            )
        }

        if (shouldRestoreZeroAfterCall(insns, callIndex, optionsReg)) {
            impl.addInstruction(callIndex + 1, zeroConstInstruction(optionsReg))
        }

        impl.addInstruction(callIndex, BuilderInstruction3rc(Opcode.INVOKE_STATIC_RANGE, optionsReg, 1, helperRef))
        impl.addInstruction(callIndex + 1, BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, optionsReg))
    }

    return matchIndices.size
}

private fun isStartIntentSender7ArgCall(insn: Instruction): Boolean {
    if (insn.opcode != Opcode.INVOKE_VIRTUAL_RANGE && insn.opcode != Opcode.INVOKE_SUPER_RANGE) {
        return false
    }
    val rangeInsn = insn as? RegisterRangeInstruction ?: return false
    if (rangeInsn.registerCount != 8) return false
    val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: return false
    return ref.name == "startIntentSenderForResult" &&
        ref.returnType == "V" &&
        ref.parameterTypes.map { it.toString() } == START_INTENT_SENDER_7ARG_PARAMS
}

private fun isBasicBlockTerminator(opcode: Opcode): Boolean = when (opcode) {
    Opcode.GOTO,
    Opcode.GOTO_16,
    Opcode.GOTO_32,
    Opcode.PACKED_SWITCH,
    Opcode.SPARSE_SWITCH,
    Opcode.RETURN_VOID,
    Opcode.RETURN,
    Opcode.RETURN_WIDE,
    Opcode.RETURN_OBJECT,
    Opcode.THROW,
    Opcode.IF_EQ,
    Opcode.IF_NE,
    Opcode.IF_LT,
    Opcode.IF_GE,
    Opcode.IF_GT,
    Opcode.IF_LE,
    Opcode.IF_EQZ,
    Opcode.IF_NEZ,
    Opcode.IF_LTZ,
    Opcode.IF_GEZ,
    Opcode.IF_GTZ,
    Opcode.IF_LEZ,
    -> true
    else -> false
}

internal fun shouldRestoreZeroAfterCall(insns: List<Instruction>, callIndex: Int, optionsReg: Int): Boolean {
    val nextOpcode = insns.getOrNull(callIndex + 1)?.opcode ?: return false
    if (nextOpcode == Opcode.RETURN_VOID ||
        nextOpcode == Opcode.RETURN ||
        nextOpcode == Opcode.RETURN_OBJECT ||
        nextOpcode == Opcode.RETURN_WIDE ||
        nextOpcode == Opcode.THROW
    ) {
        return false
    }
    if ((insns[callIndex] as? BuilderInstruction)?.location?.labels?.isNotEmpty() == true) {
        return false
    }
    for (i in (callIndex - 1) downTo 0) {
        val prev = insns[i]
        if (isBasicBlockTerminator(prev.opcode)) {
            return false
        }
        if ((prev.opcode == Opcode.CONST_4 || prev.opcode == Opcode.CONST_16 || prev.opcode == Opcode.CONST) &&
            (prev as? OneRegisterInstruction)?.registerA == optionsReg
        ) {
            return (prev as? NarrowLiteralInstruction)?.narrowLiteral == 0
        }
        if (prev.opcode.setsRegister() && (prev as? OneRegisterInstruction)?.registerA == optionsReg) {
            return false
        }
        if (prev.opcode.setsWideRegister() && (prev as? OneRegisterInstruction)?.registerA == optionsReg - 1) {
            return false
        }
        if ((prev as? BuilderInstruction)?.location?.labels?.isNotEmpty() == true) {
            return false
        }
    }
    return false
}

/**
 * Rewrites every GMS package, permission, service-action and content
 * authority string literal in the dex from `com.google.*` to the GmsCore
 * vendor group ID. Callers should resolve their GMS-availability
 * fingerprints first: those match on the original package string.
 *
 * Returns the permission replacements for the manifest companion patch.
 */
internal fun rewriteMicroGStrings(vendorGroupId: String): Map<String, String> {
    val vendor = normalizeVendorGroupId(vendorGroupId)
    val permissionReplacements: Map<String, String> = GmsConstants.PERMISSIONS.associateWith { perm ->
        perm.replaceFirst("com.google", vendor)
    }
    val exactReplacements = microGExactStringReplacements(vendor, permissionReplacements)
    val authorityReplacements: Map<String, String> = GmsConstants.AUTHORITIES.associateWith { authority ->
        authority.replaceFirst("com.google", vendor)
    }

    val candidateTypes = LinkedHashSet<String>()
    for (key in exactReplacements.keys) {
        classDefByStrings(key, StringComparisonType.EQUALS).forEach { candidateTypes.add(it.type) }
    }
    for (authority in GmsConstants.AUTHORITIES) {
        classDefByStrings("content://$authority", StringComparisonType.STARTS_WITH)
            .forEach { candidateTypes.add(it.type) }
    }

    for (type in candidateTypes) {
        val classDef = classDefBy(type)
        val hitsByMethod = ArrayList<Pair<Method, List<Pair<Int, String>>>>()
        for (method in classDef.methods) {
            val insns = method.implementation?.instructions ?: continue
            var methodHits: ArrayList<Pair<Int, String>>? = null
            insns.forEachIndexed { index, ins ->
                if (ins.opcode != Opcode.CONST_STRING && ins.opcode != Opcode.CONST_STRING_JUMBO) return@forEachIndexed
                val value =
                    ((ins as ReferenceInstruction).reference as? StringReference)?.string ?: return@forEachIndexed
                val replacement = rewriteGmsString(value, exactReplacements, authorityReplacements)
                if (replacement != null && replacement != value) {
                    val hits = methodHits ?: ArrayList<Pair<Int, String>>().also { methodHits = it }
                    hits.add(index to replacement)
                }
            }
            methodHits?.let { hitsByMethod.add(method to it) }
        }
        if (hitsByMethod.isEmpty()) continue

        val mutCls = mutableClassDefBy(type)
        for ((origMethod, replacements) in hitsByMethod) {
            val mutMethod = mutCls.findMutableMethodOf(origMethod)
            val insns = mutMethod.implementation?.instructions ?: continue
            for ((index, replacement) in replacements) {
                val ins = insns[index]
                val reg = (ins as OneRegisterInstruction).registerA
                val replacementIns = if (ins.opcode == Opcode.CONST_STRING_JUMBO) {
                    BuilderInstruction31c(Opcode.CONST_STRING_JUMBO, reg, ImmutableStringReference(replacement))
                } else {
                    BuilderInstruction21c(Opcode.CONST_STRING, reg, ImmutableStringReference(replacement))
                }
                mutMethod.replaceInstruction(index, replacementIns)
            }
        }
    }

    return permissionReplacements
}

/**
 * Matches Google Play services availability check (`public int (Context, int)`).
 * Matched as a public instance method without requiring `STATIC`.
 */
internal object GooglePlayServicesAvailableFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC),
    parameters = listOf("Landroid/content/Context;", "I"),
    returnType = "I",
    strings = listOf(
        "GooglePlayServicesUtil",
        "com.google.android.gms",
        "com.google.android.gms.version",
    ),
)

/**
 * Matches GoogleSignatureVerifier package certificate verification helper
 * (`static boolean (PackageInfo, boolean)`).
 */
internal object GoogleSignatureVerifierFingerprint : Fingerprint(
    parameters = listOf("Landroid/content/pm/PackageInfo;", "Z"),
    returnType = "Z",
    strings = listOf(
        "com.android.vending",
        "com.google.android.gms",
        "Unable to obtain package certificate history.",
    ),
    custom = { method, _ -> AccessFlags.STATIC.isSet(method.accessFlags) },
)

/**
 * Matches AndroidX `CredentialProviderFrameworkImpl.isAvailableOnDevice()`.
 */
internal object FrameworkCredentialProviderAvailableFingerprint : Fingerprint(
    name = "isAvailableOnDevice",
    parameters = emptyList(),
    returnType = "Z",
    filters = listOf(
        fieldAccess(definingClass = "Landroid/os/Build\$VERSION;", name = "SDK_INT"),
        fieldAccess(type = "Landroid/credentials/CredentialManager;"),
    ),
)

/**
 * Matches AndroidX Credential Manager response intent conversion helper.
 */
internal object GetCredentialResponseFromIntentFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    parameters = listOf("Landroid/content/Intent;"),
    strings = listOf(GET_CREDENTIAL_RESPONSE_EXTRA),
)

/**
 * Matches AndroidX Credential Manager exception intent conversion helper.
 */
internal object GetCredentialExceptionFromIntentFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    parameters = listOf("Landroid/content/Intent;"),
    strings = listOf(GET_CREDENTIAL_EXCEPTION_EXTRA),
)

/**
 * Matches Firebase/GMS package SHA-1 certificate digest helper (`public static byte[] (Context, String)`).
 */
internal object FirebaseCertDigestFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    parameters = listOf("Landroid/content/Context;", "Ljava/lang/String;"),
    returnType = "[B",
    custom = { method, _ ->
        val instructions = method.implementation?.instructions
        if (instructions == null) {
            false
        } else {
            var hasSha1String = false
            var hasPackageInfoSignatures = false
            for (instruction in instructions) {
                val reference = (instruction as? ReferenceInstruction)?.reference ?: continue
                if (reference is StringReference && reference.string == "SHA1") {
                    hasSha1String = true
                } else if (
                    reference is FieldReference &&
                    reference.definingClass == "Landroid/content/pm/PackageInfo;" &&
                    reference.name == "signatures"
                ) {
                    hasPackageInfoSignatures = true
                }
                if (hasSha1String && hasPackageInfoSignatures) break
            }
            hasSha1String && hasPackageInfoSignatures
        }
    },
)

/**
 * Verifies that [method] has at least [minRegisters] registers and that every smali parameter
 * index in [smaliParamIndices] maps to a 4-bit register (`v0..v15`).
 */
internal fun requireMethodRegistersAndParamBelow16(
    method: MutableMethod,
    minRegisters: Int,
    vararg smaliParamIndices: Int,
) {
    val descriptor = "${method.definingClass}->${method.name}(${method.parameterTypes.joinToString("")})${method.returnType}"
    val impl = method.implementation
        ?: throw PatchException("Method $descriptor has no implementation")
    if (impl.registerCount < minRegisters) {
        throw PatchException(
            "Method $descriptor has ${impl.registerCount} registers, expected at least $minRegisters",
        )
    }
    val totalParamWords = (if (AccessFlags.STATIC.isSet(method.accessFlags)) 0 else 1) +
        method.parameterTypes.sumOf { if (it.toString() == "J" || it.toString() == "D") 2 else 1 }
    for (index in smaliParamIndices) {
        if (index !in 0 until totalParamWords) {
            throw PatchException(
                "Method $descriptor param p$index is out of bounds " +
                    "(registerCount=${impl.registerCount}, totalParamWords=$totalParamWords)",
            )
        }
        val reg = impl.registerCount - totalParamWords + index
        if (reg !in 0..15) {
            throw PatchException(
                "Method $descriptor param p$index resolves to v$reg " +
                    "(registerCount=${impl.registerCount}, totalParamWords=$totalParamWords), " +
                    "which is outside 0..15",
            )
        }
    }
}

/**
 * Applies the standard MicroG-RE hooks (Play Services availability, signature verifier,
 * Credential Manager framework bypass, routing gate + PendingIntent BAL opt-in, response/exception
 * intent Bundle fallbacks), rewrites GMS string literals, and populates [MicroGResourceSession].
 */
internal fun applyStandardMicroGHooks(
    vendorGroupId: String,
    spoofedPackageName: String,
    spoofedSignatureSha1: String,
) {
    val normalizedVendor = normalizeVendorGroupId(vendorGroupId)
    if (!isValidVendorGroupId(normalizedVendor)) {
        throw PatchException("Invalid GmsCore vendor group ID: '$normalizedVendor'.")
    }
    val normalizedSha1 = spoofedSignatureSha1.trim().lowercase()
    if (!isValidSha1Hex(normalizedSha1)) {
        throw PatchException("The signing certificate SHA-1 must be exactly 40 hex characters.")
    }

    GooglePlayServicesAvailableFingerprint.match().method.returnEarly(0)
    injectGoogleSignatureVerifier(GoogleSignatureVerifierFingerprint.match().method, normalizedVendor)
    FrameworkCredentialProviderAvailableFingerprint.match().method.returnEarly(false)
    patchPlayServicesCredentialRouting()
    resolveAndInjectCredentialResponseFromIntent(GetCredentialResponseFromIntentFingerprint.match().method)
    resolveAndInjectCredentialExceptionFromIntent(GetCredentialExceptionFromIntentFingerprint.match().method)

    val permissionReplacements = rewriteMicroGStrings(normalizedVendor)
    MicroGResourceSession.pending = normalizedVendor to permissionReplacements
    MicroGResourceSession.spoofedPackageName = spoofedPackageName
    MicroGResourceSession.spoofedSignatureSha1 = normalizedSha1
}

/**
 * Prepends a null-safe package check to the `GoogleSignatureVerifier` helper so the
 * configured MicroG provider package (`$vendorGroupId.android.gms`) passes signature
 * verification while every other package falls through to `:microg_orig`.
 */
internal fun injectGoogleSignatureVerifier(
    method: MutableMethod,
    vendorGroupId: String,
) {
    requireMethodRegistersAndParamBelow16(method, minRegisters = 4, 0)
    val gmsCorePackageName = "${normalizeVendorGroupId(vendorGroupId)}.android.gms"
    method.addInstructions(
        0,
        """
            if-eqz p0, :microg_orig
            iget-object v0, p0, Landroid/content/pm/PackageInfo;->packageName:Ljava/lang/String;
            const-string v1, "$gmsCorePackageName"
            invoke-virtual {v1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
            move-result v0
            if-eqz v0, :microg_orig
            const/4 v0, 0x1
            return v0
            :microg_orig
            nop
        """.trimIndent(),
    )
}

/**
 * Structurally resolves the `(String, Bundle)` credential parser invoked inside [method]
 * and prepends a `Build.VERSION.SDK_INT >= 34` guarded Bundle fallback for MicroG's
 * `GetCredentialResponse` intent results.
 */
internal fun resolveAndInjectCredentialResponseFromIntent(method: MutableMethod) {
    val responseType = method.returnType
    val parserRef = method.implementation?.instructions
        ?.filter { it.opcode == Opcode.INVOKE_STATIC }
        ?.mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
        ?.firstOrNull { ref ->
            ref.parameterTypes.map { it.toString() } == listOf("Ljava/lang/String;", "Landroid/os/Bundle;") &&
                ref.returnType != "V" &&
                ref.returnType != responseType
        }
        ?: throw PatchException("Failed to resolve Credential parser helper in getCredentialResponse")

    requireMethodRegistersAndParamBelow16(method, minRegisters = 3, 0)
    val credentialBaseType = parserRef.returnType
    method.addInstructions(
        0,
        """
            sget v0, Landroid/os/Build${'$'}VERSION;->SDK_INT:I
            const/16 v1, 0x22
            if-lt v0, v1, :microg_orig
            const-string v0, "$GET_CREDENTIAL_RESPONSE_EXTRA"
            const-class v1, Landroid/credentials/GetCredentialResponse;
            invoke-virtual {p0, v0, v1}, Landroid/content/Intent;->getParcelableExtra(Ljava/lang/String;Ljava/lang/Class;)Ljava/lang/Object;
            move-result-object v0
            if-nez v0, :microg_orig
            const-string v0, "$GET_CREDENTIAL_RESPONSE_EXTRA"
            invoke-virtual {p0, v0}, Landroid/content/Intent;->getBundleExtra(Ljava/lang/String;)Landroid/os/Bundle;
            move-result-object v0
            if-eqz v0, :microg_orig
            const-string v1, "$CREDENTIAL_EXTRA_TYPE"
            invoke-virtual {v0, v1}, Landroid/os/BaseBundle;->getString(Ljava/lang/String;)Ljava/lang/String;
            move-result-object v1
            if-eqz v1, :microg_ret_null
            const-string p0, "$CREDENTIAL_EXTRA_DATA"
            invoke-virtual {v0, p0}, Landroid/os/Bundle;->getBundle(Ljava/lang/String;)Landroid/os/Bundle;
            move-result-object v0
            if-eqz v0, :microg_ret_null
            invoke-static {v1, v0}, ${parserRef.definingClass}->${parserRef.name}(Ljava/lang/String;Landroid/os/Bundle;)$credentialBaseType
            move-result-object v0
            new-instance v1, $responseType
            invoke-direct {v1, v0}, $responseType-><init>($credentialBaseType)V
            return-object v1
            :microg_ret_null
            const/4 v0, 0x0
            return-object v0
            :microg_orig
            nop
        """.trimIndent(),
    )
}

/**
 * Structurally resolves the `GetCredentialException` factory invoked inside [method]
 * (handling both `(String, CharSequence)` and R8-swapped `(CharSequence, String)` orders)
 * and prepends a `Build.VERSION.SDK_INT >= 34` guarded Bundle fallback.
 */
internal fun resolveAndInjectCredentialExceptionFromIntent(method: MutableMethod) {
    val returnType = method.returnType
    val factoryRef = method.implementation?.instructions
        ?.filter { it.opcode == Opcode.INVOKE_STATIC }
        ?.mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
        ?.firstOrNull { ref ->
            val paramTypes = ref.parameterTypes.map { it.toString() }
            ref.returnType == returnType &&
                paramTypes.size == 2 &&
                paramTypes.toSet() == setOf("Ljava/lang/CharSequence;", "Ljava/lang/String;")
        }
        ?: throw PatchException("Failed to resolve Credential exception helper in getCredentialException")

    val invokeArgs = if (factoryRef.parameterTypes.first().toString() == "Ljava/lang/String;") {
        "v1, v0"
    } else {
        "v0, v1"
    }
    requireMethodRegistersAndParamBelow16(method, minRegisters = 3, 0)
    val paramTypesDescriptor = factoryRef.parameterTypes.joinToString("")
    method.addInstructions(
        0,
        """
            sget v0, Landroid/os/Build${'$'}VERSION;->SDK_INT:I
            const/16 v1, 0x22
            if-lt v0, v1, :microg_orig
            const-string v0, "$GET_CREDENTIAL_EXCEPTION_EXTRA"
            const-class v1, Landroid/credentials/GetCredentialException;
            invoke-virtual {p0, v0, v1}, Landroid/content/Intent;->getSerializableExtra(Ljava/lang/String;Ljava/lang/Class;)Ljava/io/Serializable;
            move-result-object v0
            if-nez v0, :microg_orig
            const-string v0, "$GET_CREDENTIAL_EXCEPTION_EXTRA"
            invoke-virtual {p0, v0}, Landroid/content/Intent;->getBundleExtra(Ljava/lang/String;)Landroid/os/Bundle;
            move-result-object v0
            if-eqz v0, :microg_orig
            const-string v1, "$CREDENTIAL_EXCEPTION_TYPE"
            invoke-virtual {v0, v1}, Landroid/os/BaseBundle;->getString(Ljava/lang/String;)Ljava/lang/String;
            move-result-object v1
            if-eqz v1, :microg_ret_null
            const-string p0, "$CREDENTIAL_EXCEPTION_MESSAGE"
            invoke-virtual {v0, p0}, Landroid/os/Bundle;->getCharSequence(Ljava/lang/String;)Ljava/lang/CharSequence;
            move-result-object v0
            invoke-static {$invokeArgs}, ${factoryRef.definingClass}->${factoryRef.name}($paramTypesDescriptor)$returnType
            move-result-object v0
            return-object v0
            :microg_ret_null
            const/4 v0, 0x0
            return-object v0
            :microg_orig
            nop
        """.trimIndent(),
    )
}

/**
 * Prepends a pure-smali guard to [method] that returns the 20-byte SHA-1 digest decoded
 * from [sha1Hex] when `p1` equals [packageName], and falls through to `:cert_original`
 * (terminated with `nop`) with unmodified `p0`/`p1` for any other package.
 *
 * `p0` and `p1` are reused as scratch registers only after the package check passes and the
 * spoof branch unconditionally returns `v0`.
 */
internal fun injectFirebaseCertSpoof(
    method: MutableMethod,
    packageName: String,
    sha1Hex: String,
) {
    if (!isValidSha1Hex(sha1Hex)) {
        throw PatchException("The certificate SHA-1 must be exactly 40 hex characters.")
    }
    requireMethodRegistersAndParamBelow16(method, minRegisters = 3, 0, 1)

    val normalizedSha1 = sha1Hex.trim().uppercase()
    val prologue = buildString {
        appendLine("const-string v0, \"$packageName\"")
        appendLine("invoke-virtual {v0, p1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z")
        appendLine("move-result v0")
        appendLine("if-eqz v0, :cert_original")
        appendLine("const/16 p0, 0x14")
        appendLine("new-array v0, p0, [B")
        normalizedSha1.chunked(2).forEachIndexed { index, byteHex ->
            appendLine("const/16 p0, 0x$byteHex")
            appendLine("const/16 p1, 0x${index.toString(16)}")
            appendLine("aput-byte p0, v0, p1")
        }
        appendLine("return-object v0")
        appendLine(":cert_original")
        append("nop")
    }

    method.addInstructions(0, prologue)
}
