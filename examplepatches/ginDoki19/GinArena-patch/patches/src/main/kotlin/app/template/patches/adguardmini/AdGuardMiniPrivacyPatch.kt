package app.template.patches.adguardmini

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.Opcode
import app.template.patches.shared.Constants

/**
 * AdGuard Mini — analytics / crash-reporting opt-out.
 *
 * The mod applies this uniformly ("Analytics disabled", "Native Sentry code
 * removed"); here it is a separate opt-in patch. Three layers, mirroring the
 * audited mod exactly:
 *
 *   1. settings storage: CrashReportingSettingsStorage / TelemetrySettingsStorage
 *      getters always read FALSE, setters can never write TRUE
 *      (interfaces L/v and L/v0 are asserted as a guard);
 *   2. Sentry client: isEnabled() always false;
 *   3. Sentry entry points: SentryInitProvider.attachInfo and the three
 *      SentryNdk init, close and initialization entry points become no-ops.
 *
 * Sentry class names are library names, so they survive R8 untouched. The
 * settings storages are pinned names with interface-shape guards.
 */
@Suppress("unused")
/** Settings-storage class holding the crash-reporting getter. */
private const val CRASH_STORAGE_TYPE = "LL/w;"
private const val CRASH_GETTER_METHOD = "c"

/**
 * True when this getter already begins `sget-object <Boolean>.FALSE; return-object`.
 *
 * Read-only: this is the re-patch marker, so it must not use Fingerprint or any Mutable* type.
 */
private fun Method.alreadyReturnsFalse(): Boolean {
    val insns = implementation?.instructions?.toList() ?: return false
    if (insns.size < 2) return false
    val field = (insns[0] as? ReferenceInstruction)?.reference as? FieldReference ?: return false
    return insns[0].opcode == Opcode.SGET_OBJECT &&
        field.definingClass == "Ljava/lang/Boolean;" &&
        field.name == "FALSE" &&
        insns[1].opcode == Opcode.RETURN_OBJECT
}

val adGuardMiniPrivacyPatch = bytecodePatch(
    name = "Disable AdGuard Mini analytics",
    description = "Disables crash-reporting and telemetry settings and Sentry entry points. Optional.",
    default = false,
) {
    compatibleWith(Constants.COMPATIBILITY_ADGUARD_MINI)
    dependsOn(miniSessionPatch)

    execute {
        miniSelections.add("privacy")
        val falseRef = "Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;"

        // Re-patch guard, entirely read-only: resolve by class name and inspect the body directly.
        // Touching CrashReportingGetter.classDef/.method (or any Fingerprint) binds the class for
        // mutation, which makes the patcher emit a fresh dex on every run even when nothing changes.
        // The forged getter always begins `sget-object FALSE; return-object`, which stock never does.
        val crashStorage = classDefByOrNull(CRASH_STORAGE_TYPE)
        val crashGetter = crashStorage?.methods?.firstOrNull {
            it.name == CRASH_GETTER_METHOD && it.parameterTypes.isEmpty() && it.returnType == "Ljava/lang/Boolean;"
        }
        if (crashGetter != null && crashGetter.alreadyReturnsFalse()) {
            return@execute
        }

        // Guard: the settings storages must implement their settings interfaces.
        if ("LL/v;" !in CrashReportingGetter.classDef.interfaces) {
            throw PatchException("LL/w; no longer implements LL/v; (CrashReportingSettingsStorage)")
        }
        if ("LL/v0;" !in TelemetryGetter.classDef.interfaces) {
            throw PatchException("LL/w0; no longer implements LL/v0; (TelemetrySettingsStorage)")
        }

        // 1. settings storage: getter reads FALSE, setter cannot write TRUE.
        forge(CrashReportingGetter.method, ForgeEdit.ReturnNow(ForgeValue.StaticField(falseRef)))
        forge(CrashReportingSetter.method, ForgeEdit.OverwriteParam(1, ForgeValue.StaticField(falseRef)))
        forge(TelemetryGetter.method, ForgeEdit.ReturnNow(ForgeValue.StaticField(falseRef)))
        forge(TelemetrySetter.method, ForgeEdit.OverwriteParam(1, ForgeValue.StaticField(falseRef)))

        // 2. Sentry client always reports disabled.
        forge(SentryClientEnabled.method, ForgeEdit.ReturnNow(ForgeValue.Num(0)))

        // 3. Sentry entry points become no-ops.
        forge(SentryProviderAttach.method, ForgeEdit.ReturnVoid)
        forge(SentryNdkInit.method, ForgeEdit.ReturnVoid)
        // clinit is skipped, so stock close() would dereference a null loadLibraryLatch.
        forge(SentryNdkClose.method, ForgeEdit.ReturnVoid)
        forge(SentryNdkClinit.method, ForgeEdit.ReturnVoid)
        forge(SentryNdkLambda.method, ForgeEdit.ReturnVoid)
    }
}
