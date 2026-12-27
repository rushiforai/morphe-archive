package io.github.ayushtnm.microg.dex

import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.encodedValue.MutableStringEncodedValue
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderInstruction
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.builder.Label
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction10t
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction10x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11n
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction12x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction20t
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21s
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21t
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction22b
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction22c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction22t
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction23x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction31c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction31i
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction35c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction51l
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction11n
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction11x
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction12x
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction21c
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction22c
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction31i
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction51l
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableFieldReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableTypeReference
import com.android.tools.smali.dexlib2.immutable.value.ImmutableStringEncodedValue
import io.github.ayushtnm.microg.core.CLIENT_LOGIN
import io.github.ayushtnm.microg.core.SETTINGS_ADD_ACCOUNT
import io.github.ayushtnm.microg.core.Version
import io.github.ayushtnm.microg.core.version
import io.github.ayushtnm.microg.dex.CodeSites as Release

/*
 * The approved code edits, applied only after checkCode passed on the same input. Indexes are zero-based
 * decoded input instructions unless marked output. Replacements keep the labels and debug events of their
 * slot; insertions go before the location of the original instruction, so labels and debug events stay on
 * the original instruction. Within a method all in-place replacements come first, then insertions from the
 * highest index down, so every index below refers to the input.
 */

/** Applies the ledger renames, the split, the three route maps, the private account entry, W and the GCM lookup stop. */
internal fun editCode(view: CodeObservation) {
    renameSites()
    editHistory()
    editClient()
    editSharing()
    editProducers()
    editLoginActivity()
    removeAccountChangeBroadcast()
    // The pinned callback ignores this write's boolean. Keep the guards, argument loads and continuation intact.
    method(Release.LOGIN_CALLBACK, Release.LOGIN_RESPONSE).implementation!!.replaceInstruction(Release.GROUP_CALL, nop())
    removeAutomaticVisibilityRequests()
    trustSameKeyClients()
    editPush()
    editPayment()
    editGcm(view)
    editSplit()
    editSelfVersion()
}

/** Only after both broker checks reject: the controller (10) has no configuration API (161). */
internal fun reportDisabledCastApi() {
    val code = method(Release.BROKER, Release.GET_SERVICE).implementation!!
    val reject = code.newLabelForIndex(13)
    val service = "Lorg/microg/gms/common/GmsService;"
    val callbacks = "Lcom/google/android/gms/common/internal/IGmsCallbacks;"
    // v0 is the enum selected by the broker; v4 is still the callback. Never register 161 or handle its extras.
    code.addInstruction(BuilderInstruction21c(Opcode.SGET_OBJECT, 1, ImmutableFieldReference(service, "CAST_API", service)))
    code.addInstruction(BuilderInstruction22t(Opcode.IF_NE, 0, 1, reject))
    code.addInstruction(BuilderInstruction21t(Opcode.IF_EQZ, 4, reject))
    code.addInstruction(BuilderInstruction22c(Opcode.IGET_OBJECT, 1, 3, ImmutableFieldReference(Release.BROKER, "supportedServices", "Ljava/util/EnumSet;")))
    code.addInstruction(BuilderInstruction21c(Opcode.SGET_OBJECT, 2, ImmutableFieldReference(service, "CAST", service)))
    code.addInstruction(invoke(Opcode.INVOKE_VIRTUAL, "Ljava/util/EnumSet;", "contains", listOf("Ljava/lang/Object;"), "Z", 1, 2))
    code.addInstruction(BuilderInstruction11x(Opcode.MOVE_RESULT, 1))
    code.addInstruction(BuilderInstruction21t(Opcode.IF_EQZ, 1, reject))
    // DummyService's API_DISABLED response: no binder, no resolution bundle.
    code.addInstruction(BuilderInstruction21s(Opcode.CONST_16, 1, 23))
    code.addInstruction(BuilderInstruction11n(Opcode.CONST_4, 2, 0))
    code.addInstruction(invoke(Opcode.INVOKE_INTERFACE, callbacks, "onPostInitComplete", listOf("I", "Landroid/os/IBinder;", BUNDLE), "V", 4, 1, 2, 2))
    code.addInstruction(BuilderInstruction10x(Opcode.RETURN_VOID))
    code.replaceInstruction(11, BuilderInstruction21t(Opcode.IF_EQZ, 1, code.newLabelForIndex(32)))
}

/** None of the four runtime recipients is established as self. Leave the shared API stub and checks alone. */
private fun removeAutomaticVisibilityRequests() {
    for (member in listOf(Release.SET_TOKEN, Release.SET_PERMITTED)) {
        method(Release.AUTH_MANAGER, member).implementation!!.replaceInstruction(18, nop())
    }

    val service = method(Release.AUTH_SERVICE, Release.REQUEST_ACCESS).implementation!!
    service.replaceInstruction(32, nop())
    // Never report Error=Ok for a suppressed request. Return null as on the existing unsupported path (51–52).
    service.replaceInstruction(35, BuilderInstruction11n(Opcode.CONST_4, 8, 0))
    (36..39).forEach { service.replaceInstruction(it, nop()) }

    // Remove the account-bearing "Make account ... visible to ..." log with the write, not the list lookup.
    val provider = method(Release.ACCOUNT_PROVIDER, Release.PROVIDER_CALL).implementation!!
    (104..115).forEach { provider.replaceInstruction(it, nop()) }
    restrictAccountList(provider)
}

/**
 * Only get_accounts: a different UID gets the existing zero-length Account[] without a lookup, permission or not,
 * unless it is an account client, see [trustSameKeyClients].
 * YouTube takes an exception here for a child account on the device and closes itself.
 */
private fun restrictAccountList(provider: MutableMethodImplementation) {
    // Inside the list branch, after Bundle construction. Both paths still restore the identity in v7:v8.
    val empty = provider.newLabelForIndex(119)
    val list = provider.newLabelForIndex(70)
    // v2 is the calling package, already checked against the calling UID. v9 is free until input 84.
    listOf(
        invoke(Opcode.INVOKE_STATIC, "Landroid/os/Process;", "myUid", listOf(), "I"),
        BuilderInstruction11x(Opcode.MOVE_RESULT, 9),
        BuilderInstruction22t(Opcode.IF_EQ, 11, 9, list),
        invoke(Opcode.INVOKE_VIRTUAL, Release.ACCOUNT_PROVIDER, "getContext", listOf(), CONTEXT, 12),
        BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, 9),
        invoke(Opcode.INVOKE_STATIC, Release.AUTH_MANAGER, "accountClient", listOf(CONTEXT, TEXT), TEXT, 9, 2),
        BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, 9),
        BuilderInstruction21t(Opcode.IF_EQZ, 9, empty),
    ).forEachIndexed { offset, instruction -> provider.addInstruction(70 + offset, instruction) }

    // A denied caller reaches 57 only through the branch at 55. Invert it and test the request before the throw.
    // Our own UID and every other method keep the SecurityException. v8 is free: 62 overwrites v7:v8.
    val clear = provider.newLabelForIndex(61)
    val deny = provider.newLabelForIndex(57)
    provider.replaceInstruction(55, BuilderInstruction21t(Opcode.IF_EQZ, 7, clear))
    provider.replaceInstruction(56, nop())
    listOf(
        invoke(Opcode.INVOKE_STATIC, "Landroid/os/Process;", "myUid", listOf(), "I"),
        BuilderInstruction11x(Opcode.MOVE_RESULT, 8),
        BuilderInstruction22t(Opcode.IF_EQ, 11, 8, deny),
        BuilderInstruction31c(Opcode.CONST_STRING_JUMBO, 8, string("get_accounts")),
        invoke(Opcode.INVOKE_VIRTUAL, TEXT, "equals", listOf("Ljava/lang/Object;"), "Z", 8, 13),
        BuilderInstruction11x(Opcode.MOVE_RESULT, 8),
        BuilderInstruction21t(Opcode.IF_NEZ, 8, clear),
    ).forEachIndexed { offset, instruction -> provider.addInstruction(57 + offset, instruction) }

    // Capture before the two permission paths diverge: both reach clearCallingIdentity at 61.
    provider.addInstruction(21, BuilderInstruction11x(Opcode.MOVE_RESULT, 11))
    provider.addInstruction(21, invoke(Opcode.INVOKE_STATIC, "Landroid/os/Binder;", "getCallingUid", listOf(), "I"))
}

/**
 * Morphe YouTube and YouTube Music may use the accounts, but only when their installed package has microG's own
 * signing certificate. The package metadata is self-declared, so it only selects which of the two apps it is.
 * No permission, manifest, visibility or other caller check changes. Every account edit asks "accountClient", which
 * answers null until [allowAccounts]; push asks "trustedClient".
 */
private fun trustSameKeyClients() {
    val manager = mutableClassDefBy(Release.AUTH_MANAGER)
    // Also called from the push package.
    manager.addStatic("trustedClient", listOf(CONTEXT, TEXT), TEXT, trustedClient(), PUBLIC)
    // Also called from the login package.
    manager.addStatic("accountClient", listOf(CONTEXT, TEXT), TEXT, noAccountClient(), PUBLIC)
    manager.addStatic("clientRequest", listOf(AUTH_REQUEST, Release.AUTH_MANAGER, TEXT, TEXT), AUTH_REQUEST, clientRequest())
    manager.addStatic("assertAccountAccess", listOf(CONTEXT, PERMISSION), "V", assertAccountAccess())
    manager.addStatic("accessResult", listOf(CONTEXT), BUNDLE, accessResult())

    // The token request names the original app and signature. Token keys keep the real package and certificate.
    method(Release.AUTH_MANAGER, Release.REQUEST_AUTH).implementation!!.replaceInstruction(
        Release.REQUEST_AUTH_APP,
        invoke(Opcode.INVOKE_STATIC, Release.AUTH_MANAGER, "clientRequest", listOf(AUTH_REQUEST, Release.AUTH_MANAGER, TEXT, TEXT), AUTH_REQUEST, 0, 3, 1, 2),
    )
    val access = invoke(Opcode.INVOKE_STATIC, Release.AUTH_MANAGER, "assertAccountAccess", listOf(CONTEXT, PERMISSION), "V", 0, 1)
    method(Release.AUTH_SERVICE, Release.GET_ACCOUNTS).implementation!!.replaceInstruction(2, access)
    val request = method(Release.AUTH_SERVICE, Release.REQUEST_ACCESS).implementation!!
    request.replaceInstruction(2, invoke(Opcode.INVOKE_STATIC, Release.AUTH_MANAGER, "assertAccountAccess", listOf(CONTEXT, PERMISSION), "V", 0, 1))
    // Ok only for a trusted client, whose certificate already makes the accounts visible. Others still get null.
    request.replaceInstruction(35, BuilderInstruction22c(Opcode.IGET_OBJECT, 8, 7, ImmutableFieldReference(Release.AUTH_SERVICE, "context", CONTEXT)))
    request.replaceInstruction(36, invoke(Opcode.INVOKE_STATIC, Release.AUTH_MANAGER, "accessResult", listOf(CONTEXT), BUNDLE, 8))
    request.replaceInstruction(37, BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, 8))
}

/** (context v1, package v2): no app may use the accounts. */
private fun noAccountClient() = assemble(3) {
    +BuilderInstruction11n(Opcode.CONST_4, 0, 0)
    +BuilderInstruction11x(Opcode.RETURN_OBJECT, 0)
}

/** Lets each trusted client use the accounts. False if the companion, which adds the method for that, didn't run. */
internal fun allowAccounts(): Boolean {
    if (classDefByOrNull(Release.AUTH_MANAGER)!!.methods.none { memberKey(it) == Release.ACCOUNT_CLIENT }) return false
    val code = method(Release.AUTH_MANAGER, Release.ACCOUNT_CLIENT).implementation!!
    code.replaceInstruction(0, BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, 0))
    code.addInstruction(0, invoke(Opcode.INVOKE_STATIC, Release.AUTH_MANAGER, "trustedClient", listOf(CONTEXT, TEXT), TEXT, 1, 2))
    return true
}

/** (context v4, package v5): the original name of a client signed like this app, else null. */
private fun trustedClient() = MutableMethodImplementation(6).apply {
    val equals = { a: Int, b: Int -> invoke(Opcode.INVOKE_VIRTUAL, TEXT, "equals", listOf("Ljava/lang/Object;"), "Z", a, b) }
    listOf(
        BuilderInstruction11n(Opcode.CONST_4, 0, 0),
        nop(), // 1: no package
        invoke(Opcode.INVOKE_VIRTUAL, CONTEXT, "getPackageManager", listOf(), PACKAGES, 4),
        BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, 1),
        invoke(Opcode.INVOKE_VIRTUAL, CONTEXT, "getPackageName", listOf(), TEXT, 4),
        BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, 2),
        invoke(Opcode.INVOKE_VIRTUAL, PACKAGES, "checkSignatures", listOf(TEXT, TEXT), "I", 1, 2, 5),
        BuilderInstruction11x(Opcode.MOVE_RESULT, 2),
        nop(), // 8: SIGNATURE_MATCH is 0
        BuilderInstruction21s(Opcode.CONST_16, 2, 128), // GET_META_DATA
        invoke(Opcode.INVOKE_VIRTUAL, PACKAGES, "getApplicationInfo", listOf(TEXT, "I"), APPLICATION, 1, 5, 2),
        BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, 1),
        BuilderInstruction22c(Opcode.IGET_OBJECT, 1, 1, ImmutableFieldReference(APPLICATION, "metaData", BUNDLE)),
        nop(), // 13: no metadata
        BuilderInstruction31c(Opcode.CONST_STRING_JUMBO, 2, string("app.revanced.android.gms.SPOOFED_PACKAGE_NAME")),
        invoke(Opcode.INVOKE_VIRTUAL, BUNDLE, "getString", listOf(TEXT), TEXT, 1, 2),
        BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, 1),
        BuilderInstruction31c(Opcode.CONST_STRING_JUMBO, 2, string(YOUTUBE)),
        equals(2, 1),
        BuilderInstruction11x(Opcode.MOVE_RESULT, 3),
        nop(), // 20
        BuilderInstruction31c(Opcode.CONST_STRING_JUMBO, 2, string(MUSIC)),
        equals(2, 1),
        BuilderInstruction11x(Opcode.MOVE_RESULT, 3),
        nop(), // 24
        BuilderInstruction11x(Opcode.RETURN_OBJECT, 0),
        BuilderInstruction11x(Opcode.RETURN_OBJECT, 2),
        BuilderInstruction11x(Opcode.MOVE_EXCEPTION, 1),
        BuilderInstruction11x(Opcode.RETURN_OBJECT, 0),
    ).forEach(::addInstruction)
    replaceInstruction(1, BuilderInstruction21t(Opcode.IF_EQZ, 5, newLabelForIndex(25)))
    replaceInstruction(8, BuilderInstruction21t(Opcode.IF_NEZ, 2, newLabelForIndex(25)))
    replaceInstruction(13, BuilderInstruction21t(Opcode.IF_EQZ, 1, newLabelForIndex(25)))
    replaceInstruction(20, BuilderInstruction21t(Opcode.IF_NEZ, 3, newLabelForIndex(26)))
    replaceInstruction(24, BuilderInstruction21t(Opcode.IF_NEZ, 3, newLabelForIndex(26)))
    // The package can disappear between the two calls.
    addCatch("Landroid/content/pm/PackageManager\$NameNotFoundException;", newLabelForIndex(10), newLabelForIndex(11), newLabelForIndex(27))
}

/** (request v2, manager v3, package v4, signature v5): AuthRequest.app with the original identity of a trusted client. */
private fun clientRequest() = MutableMethodImplementation(6).apply {
    listOf(
        BuilderInstruction22c(Opcode.IGET_OBJECT, 0, 3, ImmutableFieldReference(Release.AUTH_MANAGER, "context", CONTEXT)),
        invoke(Opcode.INVOKE_STATIC, Release.AUTH_MANAGER, "accountClient", listOf(CONTEXT, TEXT), TEXT, 0, 4),
        BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, 0),
        nop(), // 3: every other caller keeps its own identity
        BuilderInstruction12x(Opcode.MOVE_OBJECT, 4, 0),
        BuilderInstruction31c(Opcode.CONST_STRING_JUMBO, 5, string(YOUTUBE_SIGNATURE)),
        BuilderInstruction31c(Opcode.CONST_STRING_JUMBO, 1, string(YOUTUBE)),
        invoke(Opcode.INVOKE_VIRTUAL, TEXT, "equals", listOf("Ljava/lang/Object;"), "Z", 1, 0),
        BuilderInstruction11x(Opcode.MOVE_RESULT, 1),
        nop(), // 9
        BuilderInstruction31c(Opcode.CONST_STRING_JUMBO, 5, string(MUSIC_SIGNATURE)),
        invoke(Opcode.INVOKE_VIRTUAL, AUTH_REQUEST, "app", listOf(TEXT, TEXT), AUTH_REQUEST, 2, 4, 5),
        BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, 2),
        BuilderInstruction11x(Opcode.RETURN_OBJECT, 2),
    ).forEach(::addInstruction)
    replaceInstruction(3, BuilderInstruction21t(Opcode.IF_EQZ, 0, newLabelForIndex(11)))
    replaceInstruction(9, BuilderInstruction21t(Opcode.IF_NEZ, 1, newLabelForIndex(11)))
}

/** The caller's trusted identity in v0, from the context in [context]. */
private fun callingClient(context: Int): List<BuilderInstruction> = listOf(
    invoke(Opcode.INVOKE_STATIC, PACKAGE_UTILS, "getCallingPackage", listOf(CONTEXT), TEXT, context),
    BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, 0),
    invoke(Opcode.INVOKE_STATIC, Release.AUTH_MANAGER, "accountClient", listOf(CONTEXT, TEXT), TEXT, context, 0),
    BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, 0),
)

/** (context v1, permission v2): the original check for everyone except a trusted client. */
private fun assertAccountAccess() = MutableMethodImplementation(3).apply {
    callingClient(1).forEach(::addInstruction)
    addInstruction(invoke(Opcode.INVOKE_STATIC, PACKAGE_UTILS, "assertGooglePackagePermission", listOf(CONTEXT, PERMISSION), "V", 1, 2))
    addInstruction(BuilderInstruction10x(Opcode.RETURN_VOID))
    addInstruction(4, BuilderInstruction21t(Opcode.IF_NEZ, 0, newLabelForIndex(5)))
}

/** (context v3): the original Error=Ok result for a trusted client, else null. */
private fun accessResult() = MutableMethodImplementation(4).apply {
    callingClient(3).forEach(::addInstruction)
    listOf(
        // v0 is still typed String here, which ART rejects as a Bundle result even when it is null.
        BuilderInstruction11n(Opcode.CONST_4, 0, 0),
        BuilderInstruction11x(Opcode.RETURN_OBJECT, 0),
        BuilderInstruction21c(Opcode.NEW_INSTANCE, 0, ImmutableTypeReference(BUNDLE)),
        invoke(Opcode.INVOKE_DIRECT, BUNDLE, "<init>", listOf(), "V", 0),
        BuilderInstruction31c(Opcode.CONST_STRING_JUMBO, 1, string("Error")),
        BuilderInstruction31c(Opcode.CONST_STRING_JUMBO, 2, string("Ok")),
        invoke(Opcode.INVOKE_VIRTUAL, BUNDLE, "putString", listOf(TEXT, TEXT), "V", 0, 1, 2),
        BuilderInstruction11x(Opcode.RETURN_OBJECT, 0),
    ).forEach(::addInstruction)
    addInstruction(4, BuilderInstruction21t(Opcode.IF_NEZ, 0, newLabelForIndex(6)))
}

internal fun MutableClass.addStatic(
    name: String,
    parameters: List<String>,
    returnType: String,
    body: MutableMethodImplementation,
    access: Int = 0,
) {
    methods.add(MutableMethod(ImmutableMethod(type, name, parameters.map { ImmutableMethodParameter(it, null, null) }, returnType, access or STATIC or SYNTHETIC, null, null, body)))
}

/** The runtime package no longer names the BuildConfig class. Both Settings and About use this overload. */
private fun editSelfVersion() {
    val code = method(Release.ABOUT, Release.SELF_VERSION).implementation!!
    // Use the verified input's version, not the patch bundle version. Keep line 78 and the original return.
    code.replaceInstruction(0, BuilderInstruction31c(Opcode.CONST_STRING_JUMBO, 0, string(version.versionName)))
    for (index in 3 downTo 1) code.removeInstruction(index)
}

/** Remove only the standalone Intent and send. The null-response branch at 7 follows the label to the original return. */
private fun removeAccountChangeBroadcast() {
    val code = method(Release.LOGIN, Release.LOGIN_SUCCESS).implementation!!
    for (index in 28 downTo 20) {
        code.instructions[index].location.debugItems.clear()
        code.removeInstruction(index)
    }
}

/** Each surviving physical rename row: the load or annotation element gets its Namespace target. */
private fun renameSites() {
    Release.SITES.filter { it.rename && it !in Release.ERASED_SITES }.forEach { site ->
        when (site.kind) {
            "const-string" -> {
                val implementation = method(site.type, site.member).implementation!!
                val index = instructionIndex(site.locator)
                val register = (implementation.instructions[index] as OneRegisterInstruction).registerA
                implementation.replaceInstruction(index, BuilderInstruction21c(Opcode.CONST_STRING, register, string(site.after)))
            }
            "annotation" -> {
                val parts = site.locator.split("/").map { it.replace("~1", "/").replace("~0", "~") }
                val annotation = mutableClassDefBy(site.type).annotations.single { it.type == parts[2] }
                annotation.elements.single { it.name == parts[3] }
                    .setValue(MutableStringEncodedValue(ImmutableStringEncodedValue(site.after)))
            }
            // Constructed observations change only through the physical substitutions; the split is applied separately.
            "constructed", "split" -> Unit
        }
    }
}

/** History end-history: one nop per input instruction of [1,27). */
private fun editHistory() {
    val implementation = method(Release.HISTORY, Release.HISTORY_MEMBER).implementation!!
    (1 until 27).forEach { implementation.replaceInstruction(it, nop()) }
}

/** Sharing end-sharing: one nop per input instruction of [11,37). */
private fun editSharing() {
    val implementation = method(Release.SHARING, Release.SHARING_MEMBER).implementation!!
    (11 until 37).forEach { implementation.replaceInstruction(it, nop()) }
}

private const val FILTER = "Landroid/content/IntentFilter;"
internal const val TEXT = "Ljava/lang/String;"

/**
 * The shared client, composed into its single output (276 instructions for 0.3.18): Page (ignore-case scheme test at 16,
 * nop at 44, `return v9` at 50), View (nops at 189–193), Filters (the 36-instruction matcher after 169 and the
 * two gates before 183 and 198) and the only widening, the goto at 165. From 166 on the numbers are those of 0.3.18,
 * see [CodeSites.CLIENT_ADDED].
 */
private fun editClient() {
    val implementation = method(Release.CLIENT, Release.CLIENT_MEMBER).implementation!!
    val startsWith = (implementation.instructions[16] as ReferenceInstruction).reference
    implementation.replaceInstruction(16, BuilderInstruction35c(Opcode.INVOKE_STATIC, 5, 14, 2, 1, 8, 4, startsWith))
    implementation.replaceInstruction(44, nop())
    implementation.replaceInstruction(50, BuilderInstruction11x(Opcode.RETURN, 9))
    val joined = (implementation.instructions[165] as BuilderOffsetInstruction).target
    implementation.replaceInstruction(165, BuilderInstruction20t(Opcode.GOTO_16, joined))
    val added = Release.CLIENT_ADDED
    (189..193).forEach { implementation.replaceInstruction(it + added, nop()) }

    val view = implementation.newLabelForIndex(170 + added)
    val finish = implementation.newLabelForIndex(204 + added)
    implementation.addInstruction(198 + added, BuilderInstruction21t(Opcode.IF_GEZ, 6, finish))
    implementation.addInstruction(183 + added, BuilderInstruction21t(Opcode.IF_GEZ, 6, finish))
    matcher(view).forEachIndexed { offset, instruction -> implementation.addInstruction(170 + added + offset, instruction) }
    implementation.addInstruction(16, BuilderInstruction11n(Opcode.CONST_4, 1, 1))
}

/** The union matcher of the three own VIEW filters, carrying a nonnegative v6 iff the data matches one of them. */
private fun matcher(view: Label): List<BuilderInstruction> {
    val tokens = ArrayList<BuilderInstruction>()
    tokens += invoke(Opcode.INVOKE_VIRTUAL, "Landroid/net/Uri;", "getScheme", listOf(), TEXT, 2)
    tokens += BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, 3)
    for ((index, group) in FILTERS.withIndex()) {
        val (schemes, authorities, paths) = group
        tokens += BuilderInstruction21c(Opcode.NEW_INSTANCE, 0, ImmutableTypeReference(FILTER))
        tokens += invoke(Opcode.INVOKE_DIRECT, FILTER, "<init>", listOf(), "V", 0)
        schemes.forEach {
            tokens += BuilderInstruction31c(Opcode.CONST_STRING_JUMBO, 11, string(it))
            tokens += invoke(Opcode.INVOKE_VIRTUAL, FILTER, "addDataScheme", listOf(TEXT), "V", 0, 11)
        }
        authorities.forEach {
            tokens += BuilderInstruction31c(Opcode.CONST_STRING_JUMBO, 11, string(it))
            tokens += invoke(Opcode.INVOKE_VIRTUAL, FILTER, "addDataAuthority", listOf(TEXT, TEXT), "V", 0, 11, 4)
        }
        paths.forEach {
            tokens += BuilderInstruction31c(Opcode.CONST_STRING_JUMBO, 11, string(it))
            tokens += invoke(Opcode.INVOKE_VIRTUAL, FILTER, "addDataPath", listOf(TEXT, "I"), "V", 0, 11, 9)
        }
        tokens += invoke(Opcode.INVOKE_VIRTUAL, FILTER, "matchData", listOf(TEXT, TEXT, "Landroid/net/Uri;"), "I", 0, 4, 3, 2)
        tokens += BuilderInstruction11x(Opcode.MOVE_RESULT, 6)
        if (index < FILTERS.size - 1) tokens += BuilderInstruction21t(Opcode.IF_GEZ, 6, view)
    }
    return tokens
}

/** The three own VIEW filters in table order: schemes, authorities and path prefixes. */
private val FILTERS =
    listOf(
        Triple(listOf("https", "http"), listOf("*.app.goo.gl"), listOf("/")),
        Triple(listOf("https"), listOf("recaptcha.net", "recaptcha.google.com"), listOf("/qr")),
        Triple(listOf("fido", "FIDO"), listOf(), listOf()),
    )

private const val BUNDLE = "Landroid/os/Bundle;"

/** P1 and P2 hand the decision to [offerLogin]: the login screen for a trusted caller, else the canceled error. */
private fun editProducers() {
    val offer = { v: IntArray -> invoke(Opcode.INVOKE_STATIC, Release.LOGIN, "offerLogin", OFFER, "V", *v) }
    val p1 = method(Release.AUTHENTICATOR, Release.P1).implementation!!
    p1.replaceInstruction(6, nop())
    p1.replaceInstruction(8, BuilderInstruction11n(Opcode.CONST_4, 0, 0)) // no account to sign in again
    p1.replaceInstruction(9, offer(intArrayOf(5, 6, 2, 0, 4)))
    (10..17).forEach { p1.replaceInstruction(it, nop()) }
    val p2 = method(Release.AUTHENTICATOR, Release.P2).implementation!!
    p2.replaceInstruction(2, nop())
    p2.replaceInstruction(4, offer(intArrayOf(2, 7, 5, 6, 0)))
    (5..18).forEach { p2.replaceInstruction(it, nop()) }
}

/** Keep upstream's sign-in and re-authentication, after [admit] replaced the launch intent. Drop the token import. */
private fun editLoginActivity() {
    val create = method(Release.LOGIN, Release.A2).implementation!!
    // 0.3.19 dropped it upstream.
    if (version < Version.V0_3_19) {
        for (index in 109 downTo 67) {
            create.instructions[index].location.debugItems.clear()
            create.removeInstruction(index)
        }
    }
    val self = Release.LOGIN_SELF
    val admitted = create.newLabelForIndex(1)
    listOf(
        invoke(Opcode.INVOKE_STATIC, Release.LOGIN, "admit", listOf(Release.LOGIN), "Z", self),
        BuilderInstruction11x(Opcode.MOVE_RESULT, 0),
        BuilderInstruction21t(Opcode.IF_NEZ, 0, admitted),
        finish(self),
        BuilderInstruction10x(Opcode.RETURN_VOID),
    ).forEachIndexed { index, instruction -> create.addInstruction(index + 1, instruction) }

    // Keep the upstream path check and consumed result for /signup, without opening account settings.
    method(Release.LOGIN_CLIENT, Release.CLIENT_MEMBER).implementation!!.replaceInstruction(39, nop())

    val login = mutableClassDefBy(Release.LOGIN)
    login.addStatic("admit", listOf(Release.LOGIN), "Z", admit())
    login.addStatic("loginTicket", listOf(CONTEXT, "I"), TICKET, loginTicket())
    // Called by the authenticator, in another package.
    login.addStatic("offerLogin", OFFER, "V", offerLogin(), PUBLIC)
}

/**
 * (context v5, options v6, response v7, account v8 or null, result v9): puts either the login intent or the canceled
 * error in the result. Android itself writes the calling UID into the options. Accepted are the Android system, which
 * is where its own "add account" screen runs, and an account client.
 */
private fun offerLogin() = assemble(10) {
    jump("deny") { BuilderInstruction21t(Opcode.IF_EQZ, 6, it) }
    +text(0, "callerUid")
    +BuilderInstruction11n(Opcode.CONST_4, 1, -1)
    +invoke(Opcode.INVOKE_VIRTUAL, BUNDLE, "getInt", listOf(TEXT, "I"), "I", 6, 0, 1)
    +BuilderInstruction11x(Opcode.MOVE_RESULT, 0)
    +BuilderInstruction31i(Opcode.CONST, 1, 100_000) // UIDs per Android user
    +BuilderInstruction23x(Opcode.REM_INT, 1, 0, 1)
    +BuilderInstruction21s(Opcode.CONST_16, 2, 1000) // Process.SYSTEM_UID
    jump("allow") { BuilderInstruction22t(Opcode.IF_EQ, 1, 2, it) }
    +invoke(Opcode.INVOKE_VIRTUAL, CONTEXT, "getPackageManager", listOf(), PACKAGES, 5)
    +BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, 1)
    +invoke(Opcode.INVOKE_VIRTUAL, PACKAGES, "getPackagesForUid", listOf("I"), "[$TEXT", 1, 0)
    +BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, 1)
    jump("deny") { BuilderInstruction21t(Opcode.IF_EQZ, 1, it) }
    +BuilderInstruction12x(Opcode.ARRAY_LENGTH, 2, 1)
    +BuilderInstruction11n(Opcode.CONST_4, 3, 0)
    label("next")
    jump("deny") { BuilderInstruction22t(Opcode.IF_GE, 3, 2, it) }
    +BuilderInstruction23x(Opcode.AGET_OBJECT, 4, 1, 3)
    +invoke(Opcode.INVOKE_STATIC, Release.AUTH_MANAGER, "accountClient", listOf(CONTEXT, TEXT), TEXT, 5, 4)
    +BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, 4)
    jump("allow") { BuilderInstruction21t(Opcode.IF_NEZ, 4, it) }
    +BuilderInstruction22b(Opcode.ADD_INT_LIT8, 3, 3, 1)
    jump("next") { BuilderInstruction10t(Opcode.GOTO, it) }

    label("allow")
    +BuilderInstruction21c(Opcode.NEW_INSTANCE, 0, ImmutableTypeReference(INTENT))
    +invoke(Opcode.INVOKE_DIRECT, INTENT, "<init>", listOf(), "V", 0)
    +invoke(Opcode.INVOKE_VIRTUAL, CONTEXT, "getPackageName", listOf(), TEXT, 5)
    +BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, 1)
    +text(2, CLIENT_LOGIN)
    +invoke(Opcode.INVOKE_VIRTUAL, INTENT, "setClassName", listOf(TEXT, TEXT), INTENT, 0, 1, 2)
    +BuilderInstruction31i(Opcode.CONST, 1, IMMUTABLE)
    +invoke(Opcode.INVOKE_STATIC, Release.LOGIN, "loginTicket", listOf(CONTEXT, "I"), TICKET, 5, 1)
    +BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, 1)
    +text(2, TICKET_ACTION)
    +putExtra(0, 2, 1)
    +text(1, AUTHENTICATOR_RESPONSE)
    +putExtra(0, 1, 7)
    jump("offer") { BuilderInstruction21t(Opcode.IF_EQZ, 8, it) }
    +text(1, RE_AUTH)
    +putExtra(0, 1, 8)
    label("offer")
    +text(1, "intent")
    +invoke(Opcode.INVOKE_VIRTUAL, BUNDLE, "putParcelable", listOf(TEXT, PARCELABLE), "V", 9, 1, 0)
    +BuilderInstruction10x(Opcode.RETURN_VOID)

    label("deny")
    +BuilderInstruction11n(Opcode.CONST_4, 0, 4) // AccountManager.ERROR_CODE_CANCELED
    +text(1, "errorCode")
    +invoke(Opcode.INVOKE_VIRTUAL, BUNDLE, "putInt", listOf(TEXT, "I"), "V", 9, 1, 0)
    +text(0, "errorMessage")
    +text(1, "Canceled")
    +invoke(Opcode.INVOKE_VIRTUAL, BUNDLE, "putString", listOf(TEXT, TEXT), "V", 9, 0, 1)
    +BuilderInstruction10x(Opcode.RETURN_VOID)
}

/**
 * (context v3, flags v4): the login ticket, a pending broadcast without a receiver. Only this app can create it, and
 * equal pending intents compare equal in every process, so it needs no storage. [admit] cancels it on first use.
 */
private fun loginTicket() = assemble(5) {
    +BuilderInstruction21c(Opcode.NEW_INSTANCE, 0, ImmutableTypeReference(INTENT))
    +text(1, TICKET_ACTION)
    +invoke(Opcode.INVOKE_DIRECT, INTENT, "<init>", listOf(TEXT), "V", 0, 1)
    +invoke(Opcode.INVOKE_VIRTUAL, CONTEXT, "getPackageName", listOf(), TEXT, 3)
    +BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, 1)
    +invoke(Opcode.INVOKE_VIRTUAL, INTENT, "setPackage", listOf(TEXT), INTENT, 0, 1)
    +BuilderInstruction11n(Opcode.CONST_4, 1, 0)
    +invoke(Opcode.INVOKE_STATIC, TICKET, "getBroadcast", listOf(CONTEXT, "I", INTENT, "I"), TICKET, 3, 1, 0, 4)
    +BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, 0)
    +BuilderInstruction11x(Opcode.RETURN_OBJECT, 0)
}

/**
 * (login activity v6): whether this launch may show the login screen. Upstream then only sees a new intent with the
 * response and the account to sign in again, never the token, e-mail or template a caller may have added.
 * The exported alias needs the ticket. Direct launches come from this app: Settings, or an account to sign in again.
 * Android restarts the activity with the new intent when, for example, dark mode changes. Its action admits it again.
 */
private fun admit() = assemble(7) {
    +invoke(Opcode.INVOKE_VIRTUAL, Release.LOGIN, "getIntent", listOf(), INTENT, 6)
    +BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, 0)
    +BuilderInstruction21c(Opcode.NEW_INSTANCE, 1, ImmutableTypeReference(INTENT))
    +invoke(Opcode.INVOKE_DIRECT, INTENT, "<init>", listOf(), "V", 1)
    +invoke(Opcode.INVOKE_VIRTUAL, INTENT, "getComponent", listOf(), COMPONENT, 0)
    +BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, 2)
    jump("deny") { BuilderInstruction21t(Opcode.IF_EQZ, 2, it) }
    +invoke(Opcode.INVOKE_VIRTUAL, COMPONENT, "getClassName", listOf(), TEXT, 2)
    +BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, 2)
    +text(3, CLIENT_LOGIN)
    +same(3, 2)
    +BuilderInstruction11x(Opcode.MOVE_RESULT, 2)
    jump("direct") { BuilderInstruction21t(Opcode.IF_EQZ, 2, it) }

    +text(3, TICKET_ACTION)
    +parcelable(0, 3)
    +BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, 2)
    +BuilderInstruction31i(Opcode.CONST, 3, IMMUTABLE or NO_CREATE)
    +invoke(Opcode.INVOKE_STATIC, Release.LOGIN, "loginTicket", listOf(CONTEXT, "I"), TICKET, 6, 3)
    +BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, 3)
    jump("deny") { BuilderInstruction21t(Opcode.IF_EQZ, 3, it) }
    +invoke(Opcode.INVOKE_VIRTUAL, TICKET, "equals", listOf("Ljava/lang/Object;"), "Z", 3, 2)
    +BuilderInstruction11x(Opcode.MOVE_RESULT, 2)
    jump("deny") { BuilderInstruction21t(Opcode.IF_EQZ, 2, it) }
    +invoke(Opcode.INVOKE_VIRTUAL, TICKET, "cancel", listOf(), "V", 3)
    +text(2, AUTHENTICATOR_RESPONSE)
    +parcelable(0, 2)
    +BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, 3)
    +putExtra(1, 2, 3)
    jump("account") { BuilderInstruction10t(Opcode.GOTO, it) }

    label("direct")
    +invoke(Opcode.INVOKE_VIRTUAL, INTENT, "getAction", listOf(), TEXT, 0)
    +BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, 2)
    +text(3, ADMITTED)
    +same(3, 2)
    +BuilderInstruction11x(Opcode.MOVE_RESULT, 4)
    jump("again") { BuilderInstruction21t(Opcode.IF_NEZ, 4, it) }
    +text(3, SETTINGS_ADD_ACCOUNT)
    +same(3, 2)
    +BuilderInstruction11x(Opcode.MOVE_RESULT, 2)
    jump("admit") { BuilderInstruction21t(Opcode.IF_NEZ, 2, it) }
    +text(2, RE_AUTH)
    +invoke(Opcode.INVOKE_VIRTUAL, INTENT, "hasExtra", listOf(TEXT), "Z", 0, 2)
    +BuilderInstruction11x(Opcode.MOVE_RESULT, 2)
    jump("deny") { BuilderInstruction21t(Opcode.IF_EQZ, 2, it) }

    label("account")
    +text(2, RE_AUTH)
    +parcelable(0, 2)
    +BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, 3)
    jump("admit") { BuilderInstruction21t(Opcode.IF_EQZ, 3, it) }
    +putExtra(1, 2, 3)

    label("admit")
    +text(2, ADMITTED)
    +invoke(Opcode.INVOKE_VIRTUAL, INTENT, "setAction", listOf(TEXT), INTENT, 1, 2)
    +invoke(Opcode.INVOKE_VIRTUAL, CONTEXT, "getPackageName", listOf(), TEXT, 6)
    +BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, 2)
    +text(3, Release.LOGIN.removePrefix("L").removeSuffix(";").replace('/', '.'))
    +invoke(Opcode.INVOKE_VIRTUAL, INTENT, "setClassName", listOf(TEXT, TEXT), INTENT, 1, 2, 3)
    +invoke(Opcode.INVOKE_VIRTUAL, Release.LOGIN, "setIntent", listOf(INTENT), "V", 6, 1)
    label("again")
    +BuilderInstruction11n(Opcode.CONST_4, 0, 1)
    +BuilderInstruction11x(Opcode.RETURN, 0)

    label("deny")
    +BuilderInstruction11n(Opcode.CONST_4, 0, 0)
    +BuilderInstruction11x(Opcode.RETURN, 0)
}

internal fun text(
    register: Int,
    value: String,
) = BuilderInstruction31c(Opcode.CONST_STRING_JUMBO, register, string(value))

internal fun same(
    a: Int,
    b: Int,
) = invoke(Opcode.INVOKE_VIRTUAL, TEXT, "equals", listOf("Ljava/lang/Object;"), "Z", a, b)

private fun parcelable(
    intent: Int,
    name: Int,
) = invoke(Opcode.INVOKE_VIRTUAL, INTENT, "getParcelableExtra", listOf(TEXT), PARCELABLE, intent, name)

private fun putExtra(
    intent: Int,
    name: Int,
    value: Int,
) = invoke(Opcode.INVOKE_VIRTUAL, INTENT, "putExtra", listOf(TEXT, PARCELABLE), INTENT, intent, name, value)

/** A new method body with named jump targets. */
internal class Assembly(
    registers: Int,
) {
    val body = MutableMethodImplementation(registers)
    private val labels = HashMap<String, Int>()
    private val jumps = ArrayList<Triple<Int, String, (Label) -> BuilderInstruction>>()

    operator fun BuilderInstruction.unaryPlus() = body.addInstruction(this)

    fun label(name: String) = check(labels.put(name, body.instructions.size) == null)

    fun jump(
        target: String,
        instruction: (Label) -> BuilderInstruction,
    ) {
        jumps.add(Triple(body.instructions.size, target, instruction))
        body.addInstruction(nop())
    }

    fun finish() = body.also { jumps.forEach { (at, target, make) -> it.replaceInstruction(at, make(it.newLabelForIndex(labels.getValue(target)))) } }
}

internal fun assemble(
    registers: Int,
    write: Assembly.() -> Unit,
) = Assembly(registers).apply(write).finish()

private fun finish(self: Int) = invoke(Opcode.INVOKE_VIRTUAL, Release.LOGIN, "finish", listOf(), "V", self)

/** W: the PaymentContext warning keeps its guard, level and tag, with one constant message and no throwable. */
private fun editPayment() {
    val implementation = method(Release.PAYMENT, Release.W).implementation!!
    (30..35).forEach { implementation.replaceInstruction(it, nop()) }
    replaceAll(implementation, 36, listOf(BuilderInstruction21c(Opcode.CONST_STRING, 0, string("Failed to acquire OAuth token"))))
    replaceAll(implementation, 38, listOf(invoke(Opcode.INVOKE_STATIC, "Landroid/util/Log;", "w", listOf(TEXT, TEXT), "I", 2, 0)))
}

private const val OPERATION_CANCELED = "Landroid/accounts/OperationCanceledException;"
private const val RESPONSE = "Lorg/microg/gms/gcm/FetchByIdentifierResponse;"

/** GCM lookup stop: the added G, K1 calling G with its identity test, and the S1 guard before the response cast. */
private fun editGcm(view: CodeObservation) {
    val request = view.method(Release.SERVICE, Release.GCM_R)!!
    val client = instructions(view.method(Release.SERVICE, Release.GCM_C)!!)

    val g = MutableMethodImplementation(request.implementation!!)
    g.instructions.forEach { it.location.debugItems.clear() }
    g.removeInstruction(2)
    g.removeInstruction(1)
    val copied = ArrayList<BuilderInstruction>()
    copied += copy(client[0]) { it }
    copied += copy(client[1]) { it }
    copied += BuilderInstruction35c(Opcode.INVOKE_VIRTUAL, 4, 6, 7, 0, 1, 0, (client[2] as ReferenceInstruction).reference)
    (3..29).forEach { index -> copied += copy(client[index]) { register -> GCM_REGISTERS[register] ?: register } }
    copied.forEachIndexed { offset, instruction -> g.addInstruction(1 + offset, instruction) }
    g.addInstruction(BuilderInstruction11x(Opcode.MOVE_EXCEPTION, 0))
    g.addInstruction(BuilderInstruction11x(Opcode.RETURN_OBJECT, 5))
    g.addCatch(OPERATION_CANCELED, g.newLabelForIndex(3), g.newLabelForIndex(4), g.newLabelForIndex(95))
    val parameters = listOf(Release.SERVICE, "Landroid/accounts/AccountManager;", "Landroid/accounts/Account;", "Lorg/microg/gms/gcm/NotificationData;")
    val lookup =
        ImmutableMethod(
            Release.SERVICE,
            Release.GCM_G_NAME,
            parameters.map { ImmutableMethodParameter(it, null, null) },
            "Ljava/lang/Object;",
            STATIC or SYNTHETIC,
            null,
            null,
            g,
        )
    mutableClassDefBy(Release.SERVICE).methods.add(MutableMethod(lookup))

    val k1 = method(Release.LOOKUP, Release.GCM_K1).implementation!!
    k1.replaceInstruction(36, invoke(Opcode.INVOKE_STATIC, Release.SERVICE, Release.GCM_G_NAME, parameters, "Ljava/lang/Object;", 8, 7, 6, 5))
    k1.addInstruction(38, BuilderInstruction21c(Opcode.CHECK_CAST, 9, ImmutableTypeReference(RESPONSE)))
    val cast = k1.newLabelForIndex(38)
    k1.addInstruction(38, BuilderInstruction11x(Opcode.RETURN_OBJECT, 8))
    k1.addInstruction(38, BuilderInstruction22t(Opcode.IF_NE, 9, 8, cast))

    val s1 = method(Release.SERVICE, Release.GCM_S1).implementation!!
    val end = s1.newLabelForIndex(271)
    s1.addInstruction(221, BuilderInstruction22t(Opcode.IF_EQ, 14, 13, end))
}

/** In the copied client slice, the client's scratch registers v3 and v4 become v6 and v7. */
private val GCM_REGISTERS = mapOf(3 to 6, 4 to 7)

/** The split row: one `const-string` of the target into the source register immediately before input N. */
private fun editSplit() {
    Release.SITES.filter { it.kind == "split" }.forEach { site ->
        val parts = site.locator.split("/")
        val implementation = method(site.type, site.member).implementation!!
        val register = (implementation.instructions[parts[3].toInt()] as OneRegisterInstruction).registerA
        implementation.addInstruction(parts[1].toInt(), BuilderInstruction21c(Opcode.CONST_STRING, register, string(site.after)))
    }
}

internal fun method(
    type: String,
    member: String,
): MutableMethod = mutableClassDefBy(type).methods.single { memberKey(it) == member }

internal fun nop() = BuilderInstruction10x(Opcode.NOP)

internal fun string(value: String) = ImmutableStringReference(value)

internal fun invoke(
    opcode: Opcode,
    owner: String,
    name: String,
    parameters: List<String>,
    returnType: String,
    vararg registers: Int,
): BuilderInstruction35c {
    val r = registers + IntArray(5 - registers.size)
    return BuilderInstruction35c(opcode, registers.size, r[0], r[1], r[2], r[3], r[4], ImmutableMethodReference(owner, name, parameters, returnType))
}

/** Replaces the instructions from [start] with [replacements] and drops the debug events of those newly populated slots. */
private fun replaceAll(
    implementation: MutableMethodImplementation,
    start: Int,
    replacements: List<BuilderInstruction>,
) {
    replacements.forEachIndexed { offset, instruction ->
        implementation.instructions[start + offset].location.debugItems.clear()
        implementation.replaceInstruction(start + offset, instruction)
    }
}

/** A builder copy of [instruction] with its registers mapped. Only the formats of the copied client slice are supported. */
private fun copy(
    instruction: Instruction,
    map: (Int) -> Int,
): BuilderInstruction {
    val opcode = instruction.opcode
    return when (instruction) {
        is Instruction11n -> BuilderInstruction11n(opcode, map(instruction.registerA), instruction.narrowLiteral)
        is Instruction11x -> BuilderInstruction11x(opcode, map(instruction.registerA))
        is Instruction12x -> BuilderInstruction12x(opcode, map(instruction.registerA), map(instruction.registerB))
        is Instruction21c -> BuilderInstruction21c(opcode, map(instruction.registerA), instruction.reference)
        is Instruction22c -> BuilderInstruction22c(opcode, map(instruction.registerA), map(instruction.registerB), instruction.reference)
        is Instruction31i -> BuilderInstruction31i(opcode, map(instruction.registerA), instruction.narrowLiteral)
        is Instruction51l -> BuilderInstruction51l(opcode, map(instruction.registerA), instruction.wideLiteral)
        is Instruction35c ->
            BuilderInstruction35c(
                opcode,
                instruction.registerCount,
                map(instruction.registerC),
                map(instruction.registerD),
                map(instruction.registerE),
                map(instruction.registerF),
                map(instruction.registerG),
                instruction.reference,
            )
        else -> throw IllegalStateException("Unsupported instruction format in the copied slice")
    }
}

internal const val CONTEXT = "Landroid/content/Context;"
private const val PACKAGES = "Landroid/content/pm/PackageManager;"
private const val APPLICATION = "Landroid/content/pm/ApplicationInfo;"
private const val PERMISSION = "Lorg/microg/gms/common/GooglePackagePermission;"
private const val PACKAGE_UTILS = "Lorg/microg/gms/common/PackageUtils;"
private const val AUTH_REQUEST = "Lorg/microg/gms/auth/AuthRequest;"

// The original apps, as declared by Morphe and listed in MicroG-RE's KNOWN_GOOGLE_PACKAGES.
internal const val YOUTUBE = "com.google.android.youtube"
internal const val YOUTUBE_SIGNATURE = "24bb24c05e47e0aefa68a58a766179d9b613a600"
internal const val MUSIC = "com.google.android.apps.youtube.music"
internal const val MUSIC_SIGNATURE = "afb0fed5eeaebdd86f56a97742f4b6b33ef59875"
private const val INTENT = "Landroid/content/Intent;"
private const val PARCELABLE = "Landroid/os/Parcelable;"
private const val COMPONENT = "Landroid/content/ComponentName;"
private const val TICKET = "Landroid/app/PendingIntent;"
private const val TICKET_ACTION = "app.revanced.android.gms.auth.login.TICKET"
private const val ADMITTED = "app.revanced.android.gms.auth.login.ADMITTED"
private const val AUTHENTICATOR_RESPONSE = "accountAuthenticatorResponse"
private const val RE_AUTH = "re_auth_account"
private const val IMMUTABLE = 0x04000000 // PendingIntent.FLAG_IMMUTABLE, ignored before API 23
private const val NO_CREATE = 0x20000000
private val OFFER = listOf(CONTEXT, BUNDLE, "Landroid/accounts/AccountAuthenticatorResponse;", "Landroid/accounts/Account;", BUNDLE)
internal const val PUBLIC = 0x1
private const val STATIC = 0x8
private const val SYNTHETIC = 0x1000
