package me.toidicakhia.patches.claude.system

import app.morphe.patcher.patch.*

import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.findMutableMethodOf
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import me.toidicakhia.patches.shared.Constants.CLAUDE_COMPATIBILITY
import me.toidicakhia.patches.shared.gms.*

private const val CLAUDE_PACKAGE_NAME = "com.anthropic.claude"

// Lowercase form of the signing certificate SHA-1 shared with
// SpoofFirebaseCertPatch: the original Claude signing-certificate SHA-1
// MicroG presents when Google Sign-In requests an ID token for this package.
internal const val CLAUDE_ORIGINAL_CERT_SHA1 = "a2fc9db5a6a9fe2e3694a33cf32aaa9941fd5a1d"

private const val GMS_PACKAGE_NAME = "com.google.android.gms"
private const val GMS_SERVICE_CHECK_NOTICE = "Google Play Services not available"
private const val GMS_AVAILABILITY_LOG_TAG = "GooglePlayServicesUtil"
private const val PLAY_INTEGRITY_FAIL_LOG = "Play Integrity request failed: "

private const val CONTEXT_TYPE = "Landroid/content/Context;"
private const val INTENT_TYPE = "Landroid/content/Intent;"
private const val INT_TYPE = "I"
private const val CREDENTIAL_MANAGER_TYPE = "Landroid/credentials/CredentialManager;"

private const val CREDENTIAL_RESPONSE_EXTRA =
    "android.service.credentials.extra.GET_CREDENTIAL_RESPONSE"
private const val CREDENTIAL_EXCEPTION_EXTRA =
    "android.service.credentials.extra.GET_CREDENTIAL_EXCEPTION"
private const val CREDENTIAL_EXTRA_TYPE =
    "androidx.credentials.provider.extra.EXTRA_CREDENTIAL_TYPE"
private const val CREDENTIAL_EXTRA_DATA =
    "androidx.credentials.provider.extra.EXTRA_CREDENTIAL_DATA"
private const val CREDENTIAL_EXCEPTION_MESSAGE =
    "androidx.credentials.provider.extra.CREATE_CREDENTIAL_EXCEPTION_MESSAGE"
private const val CREDENTIAL_EXCEPTION_TYPE =
    "androidx.credentials.provider.extra.CREATE_CREDENTIAL_EXCEPTION_TYPE"

private fun Method.instructionsOrNull() = implementation?.instructions?.toList()

private fun Method.hasStringLiteral(value: String): Boolean =
    implementation?.instructions?.any { it.getReference<StringReference>()?.string == value } == true

private fun Method.localRegisterCount(): Int {
    val implementation = implementation ?: return 0
    val parameterRegisters = parameterTypes.sumOf { type ->
        if (type.toString() == "J" || type.toString() == "D") 2 else 1
    } + if (AccessFlags.STATIC.isSet(accessFlags)) 0 else 1
    return implementation.registerCount - parameterRegisters
}

/**
 * GooglePlayServicesUtil.isGooglePlayServicesAvailable(Context, int):
 * returns SUCCESS (0) so every caller talks to the MicroG vendor package
 * (after the package-string rewrite) instead of requiring Google Play
 * services. Found by the log tag plus the (Context, int) -> int signature
 * instead of an obfuscated class name, which shifts every release.
 */
private fun patchGooglePlayServicesAvailability() {
    val candidates = classDefByStrings(GMS_AVAILABILITY_LOG_TAG, StringComparisonType.EQUALS).flatMap { classDef ->
        classDef.methods
            .filter { method ->
                method.returnType == INT_TYPE &&
                    method.parameterTypes.map { it.toString() } == listOf(CONTEXT_TYPE, INT_TYPE) &&
                    method.hasStringLiteral(GMS_AVAILABILITY_LOG_TAG) &&
                    method.hasStringLiteral(GMS_PACKAGE_NAME)
            }
            .map { classDef to it }
    }
    if (candidates.isEmpty()) {
        throw PatchException("Could not find GooglePlayServicesUtil.isGooglePlayServicesAvailable(Context, int).")
    }
    for ((classDef, method) in candidates) {
        mutableClassDefBy(classDef).findMutableMethodOf(method).returnEarly(0)
    }
}

/**
 * GooglePlayServicesUtil.ensureAllServicesAvailable equivalent: runs the
 * check above and throws GooglePlayServicesNotAvailableException /
 * RepairableException when it reports an error. Stubbed to a no-op so a
 * path that bypasses the check above cannot crash the app.
 */
private fun patchGooglePlayServicesServiceCheck() {
    var patched = 0
    for (classDef in classDefByStrings(GMS_SERVICE_CHECK_NOTICE, StringComparisonType.EQUALS)) {
        val mutableClass by lazy { mutableClassDefBy(classDef) }
        for (method in classDef.methods) {
            if (method.returnType != "V") continue
            val parameters = method.parameterTypes.map { it.toString() }
            if (parameters.isEmpty() || parameters[0] != CONTEXT_TYPE) continue
            if (parameters.size > 2 || (parameters.size == 2 && parameters[1] != INT_TYPE)) continue
            if (!method.hasStringLiteral(GMS_SERVICE_CHECK_NOTICE)) continue
            mutableClass.findMutableMethodOf(method).addInstructions(0, "return-void")
            patched++
        }
    }
    if (patched == 0) {
        throw PatchException("Could not find the GooglePlayServicesUtil service check thrower.")
    }
}

/**
 * AndroidX CredentialProviderFrameworkImpl.isAvailableOnDevice: returning
 * false forces the credential provider factory back to
 * CredentialProviderPlayServicesImpl, whose GMS intents are rewritten to
 * the MicroG vendor package. The Android 14+ framework path requires a
 * system provider (CredentialOption.isSystemProviderRequired), which a
 * user-installed GmsCore never is. Anchored on the class holding a
 * CredentialManager field whose constructor resolves the "credential"
 * system service, so obfuscation renaming the class does not break it.
 */
private fun patchFrameworkCredentialProvider() {
    var patched = 0
    classDefForEach { classDef ->
        if (classDef.fields.none { it.type.toString() == CREDENTIAL_MANAGER_TYPE }) return@classDefForEach
        val ctorReadsCredentialService = classDef.methods.any { method ->
            method.name == "<init>" && method.hasStringLiteral("credential")
        }
        if (!ctorReadsCredentialService) return@classDefForEach
        classDef.methods.forEach { method ->
            if (method.name == "isAvailableOnDevice" && method.returnType == "Z" && method.parameterTypes.isEmpty()) {
                mutableClassDefBy(classDef).findMutableMethodOf(method).returnEarly(false)
                patched++
            }
        }
    }
    if (patched == 0) {
        throw PatchException("Could not find the framework credential provider availability check.")
    }
}

/**
 * Play Integrity gate: when the mint fails, the app logs
 * "Play Integrity request failed: " and aborts sign-in before Credential
 * Manager is consulted. Returning a dummy success token from the method
 * that emits that log keeps the flow alive; the success wrapper type is
 * discovered from the new-instance/(String) constructor pair inside the
 * method, so no obfuscated name is pinned.
 */
private fun patchPlayIntegrityGate() {
    var patched = 0
    for (classDef in classDefByStrings(PLAY_INTEGRITY_FAIL_LOG, StringComparisonType.EQUALS)) {
        val mutableClass by lazy { mutableClassDefBy(classDef) }
        for (method in classDef.methods) {
            val instructions = method.instructionsOrNull() ?: continue
            if (instructions.none { it.getReference<StringReference>()?.string == PLAY_INTEGRITY_FAIL_LOG }) continue
            if (method.localRegisterCount() < 2) continue

            val successType = instructions.withIndex().firstNotNullOfOrNull { (index, instruction) ->
                if (instruction.opcode != Opcode.NEW_INSTANCE) return@firstNotNullOfOrNull null
                val type = instruction.getReference<TypeReference>()?.type ?: return@firstNotNullOfOrNull null
                val register = (instruction as? OneRegisterInstruction)?.registerA
                    ?: return@firstNotNullOfOrNull null
                val ctor = instructions.getOrNull(index + 1) as? FiveRegisterInstruction
                    ?: return@firstNotNullOfOrNull null
                if (ctor.opcode != Opcode.INVOKE_DIRECT || ctor.registerC != register) {
                    return@firstNotNullOfOrNull null
                }
                val reference = ctor.getReference<MethodReference>() ?: return@firstNotNullOfOrNull null
                if (reference.name != "<init>" ||
                    reference.definingClass != type ||
                    reference.parameterTypes.map { it.toString() } != listOf("Ljava/lang/String;")
                ) {
                    return@firstNotNullOfOrNull null
                }
                type
            } ?: continue

            mutableClass.findMutableMethodOf(method).addInstructions(
                0,
                """
                    const-string v0, "morphe"
                    new-instance v1, $successType
                    invoke-direct {v1, v0}, $successType-><init>(Ljava/lang/String;)V
                    return-object v1
                """.trimIndent(),
            )
            patched++
        }
    }
    if (patched == 0) {
        println("MicroG-RE support: Play Integrity gate not found — Google sign-in may abort on re-signed builds.")
    }
}

/**
 * AndroidX credentials response conversion (Intent -> GetCredentialResponse
 * wrapper): reads the framework parcelable extra and, when MicroG's
 * IdentityCredentialChooserActivity returned a plain Bundle instead (keys
 * EXTRA_CREDENTIAL_TYPE / EXTRA_CREDENTIAL_DATA), rebuilds the wrapper from
 * it. Factory and wrapper ctor are taken from the method's own bytecode, so
 * no obfuscated class or method name is pinned.
 */
private fun patchCredentialResponseConversion() {
    var patched = 0
    for (classDef in classDefByStrings(CREDENTIAL_RESPONSE_EXTRA, StringComparisonType.EQUALS)) {
        for (method in classDef.methods) {
            if (method.parameterTypes.map { it.toString() } != listOf(INTENT_TYPE)) continue
            if (!method.hasStringLiteral(CREDENTIAL_RESPONSE_EXTRA)) continue
            val instructions = method.instructionsOrNull() ?: continue
            if (method.localRegisterCount() < 3) continue
            val wrapperType = method.returnType

            val factory = instructions.firstNotNullOfOrNull { instruction ->
                if (instruction.opcode != Opcode.INVOKE_STATIC) return@firstNotNullOfOrNull null
                val reference = instruction.getReference<MethodReference>() ?: return@firstNotNullOfOrNull null
                val parameters = reference.parameterTypes.map { it.toString() }
                val expected = listOf("Ljava/lang/String;", "Landroid/os/Bundle;")
                if ((parameters != expected && parameters != expected.reversed()) ||
                    reference.returnType == "V" || reference.returnType == wrapperType
                ) {
                    return@firstNotNullOfOrNull null
                }
                reference
            } ?: continue

            val factoryMethod = "${factory.definingClass}->${factory.name}" +
                "(${factory.parameterTypes.joinToString("") { it.toString() }})${factory.returnType}"
            val factoryArgs = if (factory.parameterTypes.first().toString() == "Ljava/lang/String;") {
                "{v1, v0}"
            } else {
                "{v0, v1}"
            }

            val hasWrapperNewInstance = instructions.any { instruction ->
                instruction.opcode == Opcode.NEW_INSTANCE &&
                    instruction.getReference<TypeReference>()?.type == wrapperType
            }
            val hasWrapperCtor = instructions.any { instruction ->
                if (instruction.opcode != Opcode.INVOKE_DIRECT) return@any false
                val reference = instruction.getReference<MethodReference>() ?: return@any false
                reference.name == "<init>" && reference.definingClass == wrapperType &&
                    reference.parameterTypes.map { it.toString() } == listOf(factory.returnType.toString())
            }
            if (!hasWrapperNewInstance || !hasWrapperCtor) continue

            mutableClassDefBy(classDef).findMutableMethodOf(method).addInstructions(
                0,
                """
                    const-string v0, "$CREDENTIAL_RESPONSE_EXTRA"
                    const-class v1, Landroid/credentials/GetCredentialResponse;
                    invoke-virtual {p0, v0, v1}, Landroid/content/Intent;->getParcelableExtra(Ljava/lang/String;Ljava/lang/Class;)Ljava/lang/Object;
                    move-result-object v0
                    check-cast v0, Landroid/credentials/GetCredentialResponse;
                    if-nez v0, :microg_parcel
                    const-string v1, "$CREDENTIAL_RESPONSE_EXTRA"
                    invoke-virtual {p0, v1}, Landroid/content/Intent;->getBundleExtra(Ljava/lang/String;)Landroid/os/Bundle;
                    move-result-object v0
                    if-nez v0, :microg_bundle
                    const/4 v0, 0x0
                    return-object v0
                    :microg_bundle
                    const-string v1, "$CREDENTIAL_EXTRA_TYPE"
                    invoke-virtual {v0, v1}, Landroid/os/Bundle;->getString(Ljava/lang/String;)Ljava/lang/String;
                    move-result-object v1
                    invoke-virtual {v1}, Ljava/lang/Object;->getClass()Ljava/lang/Class;
                    const-string v2, "$CREDENTIAL_EXTRA_DATA"
                    invoke-virtual {v0, v2}, Landroid/os/Bundle;->getBundle(Ljava/lang/String;)Landroid/os/Bundle;
                    move-result-object v0
                    invoke-virtual {v0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;
                    invoke-static $factoryArgs, $factoryMethod
                    move-result-object v0
                    new-instance v2, $wrapperType
                    invoke-direct {v2, v0}, $wrapperType-><init>(${factory.returnType})V
                    move-object v0, v2
                    return-object v0
                    :microg_parcel
                """.trimIndent(),
            )
            patched++
        }
    }
    if (patched == 0) {
        throw PatchException("Could not find the credential response intent conversion.")
    }
}

/**
 * AndroidX credentials exception conversion (Intent -> GetCredentialException):
 * MicroG's chooser returns the exception as a plain Bundle holding
 * CREATE_CREDENTIAL_EXCEPTION_TYPE / _MESSAGE strings, which the typed
 * getSerializableExtra cannot cast. Falls back to the exception factory found
 * by its (String, CharSequence) -> GetCredentialException shape in the
 * method's own bytecode.
 */
private fun patchCredentialExceptionConversion() {
    var patched = 0
    for (classDef in classDefByStrings(CREDENTIAL_EXCEPTION_EXTRA, StringComparisonType.EQUALS)) {
        for (method in classDef.methods) {
            if (method.parameterTypes.map { it.toString() } != listOf(INTENT_TYPE)) continue
            if (!method.hasStringLiteral(CREDENTIAL_EXCEPTION_EXTRA)) continue
            val instructions = method.instructionsOrNull() ?: continue
            if (method.localRegisterCount() < 2) continue

            val factory = instructions.firstNotNullOfOrNull { instruction ->
                if (instruction.opcode != Opcode.INVOKE_STATIC) return@firstNotNullOfOrNull null
                val reference = instruction.getReference<MethodReference>() ?: return@firstNotNullOfOrNull null
                val parameters = reference.parameterTypes.map { it.toString() }
                val expected = listOf("Ljava/lang/String;", "Ljava/lang/CharSequence;")
                if ((parameters != expected && parameters != expected.reversed()) ||
                    reference.returnType != method.returnType
                ) {
                    return@firstNotNullOfOrNull null
                }
                reference
            } ?: continue

            val factoryMethod = "${factory.definingClass}->${factory.name}" +
                "(${factory.parameterTypes.joinToString("") { it.toString() }})${factory.returnType}"
            val factoryArgs = if (factory.parameterTypes.first().toString() == "Ljava/lang/String;") {
                "{v1, p0}"
            } else {
                "{p0, v1}"
            }

            mutableClassDefBy(classDef).findMutableMethodOf(method).addInstructions(
                0,
                """
                    const-string v0, "$CREDENTIAL_EXCEPTION_EXTRA"
                    const-class v1, Landroid/credentials/GetCredentialException;
                    invoke-virtual {p0, v0, v1}, Landroid/content/Intent;->getSerializableExtra(Ljava/lang/String;Ljava/lang/Class;)Ljava/io/Serializable;
                    move-result-object v0
                    check-cast v0, Landroid/credentials/GetCredentialException;
                    if-nez v0, :microg_orig
                    const-string v1, "$CREDENTIAL_EXCEPTION_EXTRA"
                    invoke-virtual {p0, v1}, Landroid/content/Intent;->getBundleExtra(Ljava/lang/String;)Landroid/os/Bundle;
                    move-result-object v0
                    if-nez v0, :microg_exc_bundle
                    const/4 v0, 0x0
                    return-object v0
                    :microg_exc_bundle
                    const-string p0, "$CREDENTIAL_EXCEPTION_MESSAGE"
                    invoke-virtual {v0, p0}, Landroid/os/Bundle;->getString(Ljava/lang/String;)Ljava/lang/String;
                    move-result-object p0
                    const-string v1, "$CREDENTIAL_EXCEPTION_TYPE"
                    invoke-virtual {v0, v1}, Landroid/os/Bundle;->getString(Ljava/lang/String;)Ljava/lang/String;
                    move-result-object v1
                    invoke-virtual {v1}, Ljava/lang/Object;->getClass()Ljava/lang/Class;
                    invoke-static $factoryArgs, $factoryMethod
                    move-result-object v0
                    return-object v0
                    :microg_orig
                """.trimIndent(),
            )
            patched++
        }
    }
    if (patched == 0) {
        throw PatchException("Could not find the credential exception intent conversion.")
    }
}

/**
 * Repacked Claude is signed with a different key, so Google Sign-In fails
 * with DEVELOPER_ERROR on a stock build, and the Credential Manager flow
 * cannot work at all on devices without Google Play services: on
 * Android 14+ the provider factory picks the system Credential Manager,
 * whose Google ID option requires a system provider that a
 * user-installed GmsCore never is. Redirecting the GMS package,
 * permissions, service actions, content authorities and the AndroidX
 * Google ID credential type to the installed MicroG vendor (plus the
 * spoofed package / signature metadata MicroG reads from the manifest)
 * lets MicroG answer with an ID token issued for the original package
 * and certificate, which Anthropic's sign-in endpoint accepts (the token
 * is requested with the google_sign_in_web_client_id server client ID).
 * The AndroidX response/exception conversions additionally read MicroG's
 * Bundle-shaped credential-manager results, and the Play Integrity mint is
 * short-circuited so the client does not abort before Credential Manager.
 * Every hook is located structurally (signature + string literal) so
 * obfuscation renames between releases do not break the patch.
 *
 * Reference: WaggBR/Wagg13Patch_Morphe ClaudeGmsCoreSupportPatch
 * https://github.com/WaggBR/Wagg13Patch_Morphe/blob/main/patches/src/main/kotlin/app/morphe/patches/Claude/ClaudeGmsCoreSupportPatch.kt
 */
@Suppress("unused")
val claudeMicroGSupportPatch = patch(
    name = "MicroG-RE support",
    description = "Redirects Google Play Services and Credential Manager to MicroG (Morphe MicroG 8 / MicroG-RE, or a custom GmsCore vendor group ID) " +
        "with package and signature spoofing so Google Sign-In works on re-signed builds without Google Play services. " +
        "Requires a MicroG provider app to be installed. Applied at APK build time (not runtime-toggleable).",
    default = false,
) {
    compatibleWith(CLAUDE_COMPATIBILITY)

    val microG = microGOptions(
        defaultCertSha1 = CLAUDE_ORIGINAL_CERT_SHA1,
        certDescription = "SHA-1 of Claude's original signing certificate, presented by MicroG for Google Sign-In. " +
            "Keep in sync with the Spoof Firebase signing certificate patch.",
        certValidator = { isValidSha1Hex(it) },
    )
    val gmsCoreVendorGroupId by microG.vendorGroupId
    val spoofedSignatureSha1 by microG.spoofedSignatureSha1

    microGAvailability()

    dependsOn(microGResourcePatch)

    execute {
        val vendorGroupId = gmsCoreVendorGroupId
        val sha1 = spoofedSignatureSha1
            ?: throw PatchException("Enter the original signing certificate SHA-1.")
        if (!isValidSha1Hex(sha1)) {
            throw PatchException("The signing certificate SHA-1 must be exactly 40 hex characters.")
        }

        // Resolve and patch all hooks before rewriting "com.google.android.gms" strings:
        // the availability and routing hooks match on that literal.
        patchGooglePlayServicesAvailability()
        patchGooglePlayServicesServiceCheck()
        patchFrameworkCredentialProvider()
        patchPlayServicesCredentialRouting()
        patchPlayIntegrityGate()
        patchCredentialResponseConversion()
        patchCredentialExceptionConversion()

        val permissionReplacements = rewriteMicroGStrings(vendorGroupId)

        MicroGResourceSession.pending = vendorGroupId to permissionReplacements
        MicroGResourceSession.spoofedPackageName = CLAUDE_PACKAGE_NAME
        MicroGResourceSession.spoofedSignatureSha1 = sha1
    }
}
