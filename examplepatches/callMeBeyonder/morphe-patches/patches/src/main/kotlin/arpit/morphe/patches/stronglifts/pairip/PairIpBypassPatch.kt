package arpit.morphe.patches.stronglifts.pairip

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import java.util.Base64

/*
 * =============================================================================
 * PAIRIP NEUTRALIZATION — RE-SIGNED SIDELOAD ONLY
 * =============================================================================
 *
 * StrongLifts 4.4.2 ships with Google Play PairIP (variant C, full DEX VM):
 * signature/licence/key-import checks plus a native VM that materializes relocated
 * string literals in 32 "holder" classes and owns 20 virtualized lifecycle methods.
 * A re-signed sideload has no Play-provisioned keystore key and fails every check,
 * so the VM has to be disabled and everything it would have produced restored from
 * the capture:
 *
 * - 1,416 static `String` fields across 32 holder classes, captured from the genuine
 *   Play-signed 4.4.2 build (`resources/stronglifts/depairip_strings.tsv`, heap dump
 *   `analysis/stronglifts/captures/sl-32018.hprof`), restored via synthetic
 *   `<clinit>`s on the holders.
 * - 20 virtualized lifecycle methods in 12 activity/service classes, replaced with
 *   the in-DEX `$00x` super-call thunks (PairIP leaves them as static synthetics) or
 *   a safe default return where no thunk exists.
 * - `VMRunner.<clinit>` / `VMRunner.invoke` / `StartupLauncher.launch` disabled so
 *   `libpairipcore` is never loaded and the 22 VM call sites become no-ops.
 * - `SignatureCheck.verifyIntegrity`, `LicenseClient.checkLicense` and
 *   `KeyImportAppComponentFactory.isEncryptionKeyPresent` neutralized.
 *
 * NEVER apply this under root + mount: there the genuine Play-signed install stays
 * underneath, the VM runs and must keep running. The mount path uses the separate
 * "Unlock Pro (Root)" patch, which has no PairIP dependency.
 */

private const val VM_RUNNER = "Lcom/pairip/VMRunner;"
private const val STARTUP_LAUNCHER = "Lcom/pairip/StartupLauncher;"

private const val INTENT = "Landroid/content/Intent;"
private const val BUNDLE = "Landroid/os/Bundle;"

private const val SHORTCUTS_SERVICE =
    "Lcom/stronglifts/app/service/StrongliftsShortcutsService;"
private const val REMINDERS_ACTIVITY =
    "Lcom/stronglifts/app/stronglifts2/activity/reminders/RemindersActivity;"
private const val DEEPLINK_ACTIVITY =
    "Lcom/stronglifts/app/stronglifts3/activity/deeplink/DeepLinkRoutingActivity;"
private const val LOG_WORKOUT_ACTIVITY =
    "Lcom/stronglifts/app/stronglifts3/activity/logworkout/api/activity/LogWorkoutActivity;"
private const val REDEMPTION_ACTIVITY =
    "Lcom/stronglifts/app/stronglifts3/activity/redemption/" +
        "WebPurchaseRedemptionActivity;"
private const val TIMERS_ACTIVITY =
    "Lcom/stronglifts/app/stronglifts3/activity/timers/api/activity/timers/TimersActivity;"
private const val TIMER_SERVICE =
    "Lcom/stronglifts/lib/core/api/timer/TimerService;"
private const val HEALTH_SDK_SERVICE =
    "Landroidx/health/platform/client/impl/sdkservice/HealthDataSdkService;"
private const val CUSTOM_TAB_ACTIVITY = "Lcom/facebook/CustomTabActivity;"
private const val REVOCATION_SERVICE =
    "Lcom/google/android/gms/auth/api/signin/RevocationBoundService;"
private const val GENERIC_IDP_ACTIVITY =
    "Lcom/google/firebase/auth/internal/GenericIdpActivity;"
private const val RECAPTCHA_ACTIVITY =
    "Lcom/google/firebase/auth/internal/RecaptchaActivity;"

/**
 * Escapes a value for a smali string literal.
 */
private fun escapeSmali(value: String): String = buildString {
    for (ch in value) {
        when (ch) {
            '\\' -> append("\\\\")
            '"' -> append("\\\"")
            '\n' -> append("\\n")
            '\r' -> append("\\r")
            '\t' -> append("\\t")
            else -> if (ch.code < 0x20) append("\\u%04x".format(ch.code)) else append(ch)
        }
    }
}

/**
 * Restores the string literals PairIP's VM would have written into holder fields.
 *
 * The TSV is `class<TAB>field<TAB>base64(value)`, captured from the genuine
 * Play-signed 4.4.2 build (all 1,416 values across 32 holder classes). Each holder
 * gets a synthetic `<clinit>` that seeds its static String fields, so consumers see
 * the real values with the VM disabled.
 */
private fun BytecodePatchContext.restorePairIpStrings(resource: String) {
    val stream = object {}.javaClass.getResourceAsStream(resource)
        ?: error("Missing resource $resource")

    val entries = stream.bufferedReader(Charsets.UTF_8).use { it.readLines() }
        .filter { it.isNotBlank() }
        .map { line ->
            val parts = line.split('\t')
            check(parts.size == 3) { "Malformed depairip row: $line" }
            Triple(parts[0], parts[1], parts[2])
        }
        .groupBy { it.first }

    for ((type, rows) in entries) {
        val holder = mutableClassDefByOrNull(type) ?: error("PairIP holder $type not found")
        check(holder.methods.none { it.name == "<clinit>" }) {
            "$type already has a <clinit>; cannot seed PairIP strings."
        }

        val body = buildString {
            for ((_, field, encoded) in rows) {
                check(holder.fields.any { it.name == field }) { "Missing field $type->$field" }
                val value = String(Base64.getDecoder().decode(encoded), Charsets.UTF_8)
                append("const-string v0, \"")
                append(escapeSmali(value))
                append("\"\n")
                append("sput-object v0, $type->$field:Ljava/lang/String;\n")
            }
            append("return-void")
        }

        val clinit = ImmutableMethod(
            type,
            "<clinit>",
            emptyList(),
            "V",
            AccessFlags.STATIC.value or AccessFlags.CONSTRUCTOR.value,
            null,
            null,
            ImmutableMethodImplementation(1, emptyList(), null, null),
        ).toMutable()

        holder.methods.add(clinit)
        clinit.addInstructions(0, body)
    }
}

/**
 * Replaces the 20 VM-virtualized method stubs with their in-DEX equivalents.
 *
 * PairIP left every virtualized lifecycle override as a body that reads a static
 * `java.lang.reflect.Method` field from a method holder and invokes it. With the VM
 * dead those fields stay null, so the reads are NPEs as soon as the component runs.
 *
 * `onCreate$001` / `onDestroy$001` / ... are PairIP's own static super-call thunks in
 * the same class (they survive in the DEX). Calling the thunk restores the original
 * `super` call; the rest of the virtualized body (app logic) was in the VM payload
 * and cannot be reconstructed statically. Where no thunk exists (`onBind`,
 * `onStartCommand`) a safe default return is used.
 *
 * Every stub keeps its original unreachable code after the injected return.
 */
private fun BytecodePatchContext.devirtualizePairIpMethods() {
    data class Stub(
        val type: String,
        val name: String,
        val returnType: String,
        val params: List<String>,
        val body: String,
    )

    fun superCall(type: String, name: String, helperParams: List<String>, hasBundle: Boolean): String {
        val fullParams = helperParams.joinToString("")
        val registers = if (hasBundle) "{p0, p1}" else "{p0}"
        return "invoke-static $registers, $type->$name($fullParams)V\nreturn-void"
    }

    val service = "Landroid/app/Service;"
    val componentActivity = "Landroidx/activity/ComponentActivity;"
    val activity = "Landroid/app/Activity;"
    val fragmentActivity = "Landroidx/fragment/app/FragmentActivity;"
    val baseActivity = "Lcom/stronglifts/app/stronglifts3/activity/BaseActivity;"

    val nullObject = "const/4 v0, 0x0\nreturn-object v0"

    val stubs = listOf(
        // StrongliftsShortcutsService: onBind / onStartCommand have no thunk.
        Stub(
            SHORTCUTS_SERVICE, "onBind", "Ljava/lang/Void;", listOf(INTENT),
            nullObject,
        ),
        Stub(
            SHORTCUTS_SERVICE, "onCreate", "V", emptyList(),
            superCall(SHORTCUTS_SERVICE, "onCreate$001", listOf(service), hasBundle = false),
        ),
        Stub(
            SHORTCUTS_SERVICE, "onDestroy", "V", emptyList(),
            superCall(SHORTCUTS_SERVICE, "onDestroy$001", listOf(service), hasBundle = false),
        ),
        Stub(
            SHORTCUTS_SERVICE, "onStartCommand", "I", listOf(INTENT, "I", "I"),
            "const/4 v0, 0x2\nreturn v0", // START_NOT_STICKY
        ),
        // RemindersActivity.
        Stub(
            REMINDERS_ACTIVITY, "onResume", "V", emptyList(),
            superCall(REMINDERS_ACTIVITY, "onResume$001", listOf(componentActivity), false),
        ),
        // DeepLinkRoutingActivity.
        Stub(
            DEEPLINK_ACTIVITY, "onCreate", "V", listOf(BUNDLE),
            superCall(DEEPLINK_ACTIVITY, "onCreate$001", listOf(activity, BUNDLE), true),
        ),
        // LogWorkoutActivity.
        Stub(
            LOG_WORKOUT_ACTIVITY, "onDestroy", "V", emptyList(),
            superCall(LOG_WORKOUT_ACTIVITY, "onDestroy$001", listOf(componentActivity), false),
        ),
        Stub(
            LOG_WORKOUT_ACTIVITY, "onPause", "V", emptyList(),
            superCall(LOG_WORKOUT_ACTIVITY, "onPause$001", listOf(componentActivity), false),
        ),
        Stub(
            LOG_WORKOUT_ACTIVITY, "onStop", "V", emptyList(),
            superCall(LOG_WORKOUT_ACTIVITY, "onStop$001", listOf(componentActivity), false),
        ),
        // WebPurchaseRedemptionActivity.
        Stub(
            REDEMPTION_ACTIVITY, "onCreate", "V", listOf(BUNDLE),
            superCall(REDEMPTION_ACTIVITY, "onCreate$001", listOf(baseActivity, BUNDLE), true),
        ),
        // TimersActivity.
        Stub(
            TIMERS_ACTIVITY, "onResume", "V", emptyList(),
            superCall(TIMERS_ACTIVITY, "onResume$001", listOf(componentActivity), false),
        ),
        // TimerService: onBind has no thunk.
        Stub(
            TIMER_SERVICE, "onBind", "Landroid/os/IBinder;", listOf(INTENT),
            nullObject,
        ),
        Stub(
            TIMER_SERVICE, "onCreate", "V", emptyList(),
            superCall(TIMER_SERVICE, "onCreate$001", listOf(service), false),
        ),
        Stub(
            TIMER_SERVICE, "onDestroy", "V", emptyList(),
            superCall(TIMER_SERVICE, "onDestroy$001", listOf(service), false),
        ),
        // Health Connect SDK service: bind returns null (unbindable).
        Stub(
            HEALTH_SDK_SERVICE, "onBind", "Landroid/os/IBinder;", listOf(INTENT),
            nullObject,
        ),
        // Facebook CustomTabActivity.
        Stub(
            CUSTOM_TAB_ACTIVITY, "onCreate", "V", listOf(BUNDLE),
            superCall(CUSTOM_TAB_ACTIVITY, "onCreate$001", listOf(activity, BUNDLE), true),
        ),
        Stub(
            CUSTOM_TAB_ACTIVITY, "onDestroy", "V", emptyList(),
            superCall(CUSTOM_TAB_ACTIVITY, "onDestroy$002", listOf(activity), false),
        ),
        // GMS RevocationBoundService: bind returns null (unbinded).
        Stub(
            REVOCATION_SERVICE, "onBind", "Landroid/os/IBinder;", listOf(INTENT),
            nullObject,
        ),
        // Firebase auth activities.
        Stub(
            GENERIC_IDP_ACTIVITY, "onCreate", "V", listOf(BUNDLE),
            superCall(GENERIC_IDP_ACTIVITY, "onCreate$001", listOf(fragmentActivity, BUNDLE), true),
        ),
        Stub(
            RECAPTCHA_ACTIVITY, "onCreate", "V", listOf(BUNDLE),
            superCall(RECAPTCHA_ACTIVITY, "onCreate$001", listOf(fragmentActivity, BUNDLE), true),
        ),
    )

    check(stubs.size == 20) { "Expected 20 PairIP method stubs, got ${stubs.size}." }

    for (stub in stubs) {
        val holder = mutableClassDefByOrNull(stub.type)
            ?: error("Missing PairIP method consumer ${stub.type}")
        val method = holder.methods.firstOrNull {
            it.name == stub.name &&
                it.returnType == stub.returnType &&
                it.parameterTypes.map(CharSequence::toString) == stub.params
        } ?: error(
            "Missing PairIP stub ${stub.type}->${stub.name}(${stub.params.joinToString("")})" +
                "${stub.returnType}"
        )

        method.addInstructions(0, stub.body)
    }
}

/**
 * Disables PairIP for a re-signed sideload and restores what the VM would have produced.
 *
 * Called from "Unlock Pro (Sideload)" only. Must not run for the root + mount patch:
 * there PairIP's VM works and has to keep running.
 */
internal fun BytecodePatchContext.pairIpSideloadBypass() {
    // 1. Never load libpairipcore.
    val vmRunner = mutableClassDefBy(VM_RUNNER)
    val vmClinit = vmRunner.methods.firstOrNull { it.name == "<clinit>" }
        ?: error("PairIP VMRunner.<clinit> not found.")
    vmClinit.returnEarly()

    // 2. VM entry point returns null; every call site discards it or handles null.
    VmRunnerInvokeFingerprint.method.addInstructions(
        0,
        """
            const/4 v0, 0x0
            return-object v0
        """.trimIndent()
    )

    // 3. Startup VM program (redundant after invoke no-op, makes intent explicit).
    val launch = mutableClassDefBy(STARTUP_LAUNCHER).methods.firstOrNull {
        it.name == "launch" && it.parameterTypes.isEmpty() && it.returnType == "V"
    } ?: error("PairIP StartupLauncher.launch() not found.")
    launch.returnEarly()

    // 4. Signature / licence / key-import gates.
    SignatureCheckVerifyIntegrityFingerprint.method.returnEarly()
    LicenseClientCheckLicenseFingerprint.method.returnEarly()
    KeyImportIsEncryptionKeyPresentFingerprint.method.addInstructions(
        0,
        """
            const/4 v0, 0x1
            return v0
        """.trimIndent()
    )

    // 5. Restore the VM-relocated string literals captured from the genuine build.
    restorePairIpStrings("/stronglifts/depairip_strings.tsv")

    // 6. Replace the VM-virtualized lifecycle stubs with in-DEX super-call thunks.
    devirtualizePairIpMethods()
}
