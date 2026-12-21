package app.template.patches.brave.telemetry

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.template.patches.brave.braveCompatibility
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.MethodParameter
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation

private const val LOCAL_STATE_PREFS =
    "Lorg/chromium/chrome/browser/prefs/LocalStatePrefs;"
private const val PREF_SERVICE = "Lorg/chromium/components/prefs/PrefService;"
private const val CRASH_CONSENT_PREF =
    "Chrome.Privacy.UsageAndCrashReportingPermittedByUser"
private const val CRASH_SAMPLE_PREF =
    "Chrome.Privacy.InSampleForCrashReporting"
private const val BRAVE_REFERRER =
    "Lorg/chromium/chrome/browser/referrer/BraveReferrer;"
private const val TELEMETRY_HELPER = "morpheDisableTelemetry"

private const val P3A_ENABLED_PREF = "brave.p3a.enabled"
private const val P3A_NOTICE_ACKNOWLEDGED_PREF = "brave.p3a.notice_acknowledged"
private const val STATS_REPORTING_ENABLED_PREF = "brave.stats.reporting_enabled"
private const val UMA_REPORTING_ENABLED_PREF = "user_experience_metrics.reporting_enabled"

/** LocalStatePrefs.a(): the local-state PrefService, or null until native prefs are loaded. */
internal object LocalStatePrefsGetterFingerprint : Fingerprint(
    definingClass = LOCAL_STATE_PREFS,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = PREF_SERVICE,
    parameters = emptyList(),
)

/** PrefService setBoolean(String, boolean): the only (String, Z)V method on the class. */
internal object PrefServiceSetBooleanFingerprint : Fingerprint(
    definingClass = PREF_SERVICE,
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Z"),
)

/** LocalStatePrefs.setNativePrefsLoaded(): called once native local-state prefs are ready. */
internal object LocalStatePrefsLoadedFingerprint : Fingerprint(
    definingClass = LOCAL_STATE_PREFS,
    name = "setNativePrefsLoaded",
    returnType = "V",
    parameters = emptyList(),
)

/**
 * Reads the user's usage/crash-reporting consent from SharedPreferences. It is the only
 * no-argument boolean method that spells the pref key.
 */
internal object CrashConsentReaderFingerprint : Fingerprint(
    returnType = "Z",
    parameters = emptyList(),
    strings = listOf(CRASH_CONSENT_PREF),
)

/** Writes the usage/crash consent pref and syncs native consent. */
internal object CrashConsentWriterFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    parameters = listOf("I", "Z"),
    strings = listOf(CRASH_CONSENT_PREF),
)

/** Crash-upload sampling decision (InSampleForCrashReporting). */
internal object CrashSampleReaderFingerprint : Fingerprint(
    returnType = "Z",
    parameters = emptyList(),
    strings = listOf(CRASH_SAMPLE_PREF),
)

/** BraveReferrer.c(Uri, String): maps referrer query params to a promo/attribution code. */
internal object BraveReferrerCodeFingerprint : Fingerprint(
    definingClass = BRAVE_REFERRER,
    returnType = "Ljava/lang/String;",
    parameters = listOf("Landroid/net/Uri;", "Ljava/lang/String;"),
    strings = listOf("urpc", "gclid"),
)

@Suppress("unused")
val braveDisableTelemetryPatch = bytecodePatch(
    name = "Brave disable telemetry",
    description = "Disables usage analytics, crash reports, Brave's P3A telemetry, the daily usage ping and install-referrer attribution.",
    default = true,
) {
    compatibleWith(braveCompatibility())

    execute {
        // ── 1. Local-state telemetry prefs ────────────────────────────────────────────────
        // P3A, the daily usage ping and Chromium UMA are read by native uploaders, so the
        // Java lever is writing their local-state prefs off as soon as prefs are loaded.
        val getter = LocalStatePrefsGetterFingerprint.matchAll(1..1).single().method
        val setter = PrefServiceSetBooleanFingerprint.matchAll(1..1).single().method
        val setBoolean = "$PREF_SERVICE->${setter.name}(Ljava/lang/String;Z)V"
        val loaded = LocalStatePrefsLoadedFingerprint.matchAll(1..1).single()
        if (loaded.classDef.methods.any { it.name == TELEMETRY_HELPER }) {
            throw PatchException("Brave telemetry helper already present")
        }

        val helper = MutableMethod(
            ImmutableMethod(
                loaded.classDef.type,
                TELEMETRY_HELPER,
                emptyList<MethodParameter>(),
                "V",
                AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
                null,
                null,
                ImmutableMethodImplementation(3, emptyList(), emptyList(), emptyList()),
            ),
        )
        helper.addInstructions(
            0,
            """
                invoke-static {}, ${getter.definingClass}->${getter.name}()${getter.returnType}
                move-result-object v0
                if-eqz v0, :done
                const/4 v2, 0x0
                const-string v1, "$P3A_ENABLED_PREF"
                invoke-virtual {v0, v1, v2}, $setBoolean
                const-string v1, "$STATS_REPORTING_ENABLED_PREF"
                invoke-virtual {v0, v1, v2}, $setBoolean
                const-string v1, "$UMA_REPORTING_ENABLED_PREF"
                invoke-virtual {v0, v1, v2}, $setBoolean
                const/4 v2, 0x1
                const-string v1, "$P3A_NOTICE_ACKNOWLEDGED_PREF"
                invoke-virtual {v0, v1, v2}, $setBoolean
                :done
                return-void
            """,
        )
        loaded.classDef.methods.add(helper)

        val loadedMethod = loaded.method
        val loadedImpl = loadedMethod.implementation
            ?: throw PatchException("LocalStatePrefs.setNativePrefsLoaded has no implementation")
        val storeIndex = loadedImpl.instructions.withIndex().firstOrNull { (_, instruction) ->
            val field = (instruction as? ReferenceInstruction)?.reference as? FieldReference
            instruction.opcode == Opcode.SPUT_BOOLEAN &&
                field?.definingClass == loaded.classDef.type
        }?.index
        // On 1.101.x LocalStatePrefs.a() checks the loaded flag this method stores, so the
        // helper must run after the store instead of at entry (where a() returns null).
        // Newer builds drop the flag and leave this method as a bare return-void.
        val isStub = loadedImpl.instructions.all {
            it.opcode == Opcode.RETURN_VOID || it.opcode == Opcode.NOP
        }
        val insertIndex = when {
            storeIndex != null -> storeIndex + 1
            isStub -> 0
            else -> throw PatchException(
                "LocalStatePrefs.setNativePrefsLoaded does not set its loaded flag",
            )
        }
        loadedMethod.addInstructions(
            insertIndex,
            "invoke-static {}, ${loaded.classDef.type}->$TELEMETRY_HELPER()V",
        )

        // ── 2. Crash reporting consent and upload sampling ───────────────────────────────
        // The user-facing consent reader returns false, and the writer ignores a true value;
        // both the UI switch and the crash upload job see consent as not permitted.
        val consentReader = CrashConsentReaderFingerprint.matchAll(1..1).single().method
        requireReturnRegister(consentReader, "crash consent reader")
        consentReader.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """,
        )

        val consentWriter = CrashConsentWriterFingerprint.matchAll(1..1).single().method
        val consentWriterImpl = consentWriter.implementation
            ?: throw PatchException("Crash consent writer has no implementation")
        if (!AccessFlags.STATIC.isSet(consentWriter.accessFlags)) {
            throw PatchException("Crash consent writer is not static")
        }
        if (consentWriterImpl.registerCount < consentWriter.parameterTypes.size) {
            throw PatchException("Crash consent writer register layout is unexpected")
        }
        consentWriter.addInstructions(0, "const/4 p1, 0x0")

        val sampleReader = CrashSampleReaderFingerprint.matchAll(1..1).single().method
        requireReturnRegister(sampleReader, "crash sample reader")
        sampleReader.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """,
        )

        // ── 3. Install-referrer attribution ──────────────────────────────────────────────
        // BraveReferrer.c maps gclid/gbraid/urpc to a promo code sent to the referral API and
        // usage ping. Returning null leaves the referrer unconverted; normal browsing is intact.
        val referrer = BraveReferrerCodeFingerprint.matchAll(1..1).single().method
        requireReturnRegister(referrer, "Brave referrer parser")
        referrer.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return-object v0
            """,
        )
    }
}

private fun requireReturnRegister(method: MutableMethod, label: String) {
    val implementation = method.implementation ?: throw PatchException("$label has no code")
    if (implementation.registerCount < 1) throw PatchException("$label has no local register")
}
