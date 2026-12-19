package app.template.patches.mydialog.security

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.template.patches.shared.indexOfFirstInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.mydialog.isRebuiltNative
import app.template.patches.shared.Constants.MYDIALOG_COMPATIBILITY
import app.template.patches.shared.Constants.MYDIALOG_COMPATIBILITY_PROD
import app.template.patches.shared.returnEarly
import app.template.patches.shared.clearBody
import app.template.patches.shared.ensureRegisters

/**
 * MyDialog self-defends on every launch: a background thread runs root / Magisk /
 * Frida-file / debugger / QEmu / taint checks and on any hit shows a warning
 * dialog and calls `finish()` — the app closes. Even a normal developer device
 * trips it (`adb_enabled`, `development_settings_enabled` are checked), and an
 * emulator trips the QEmu probes, so nothing can be evaluated without this patch.
 *
 * Play Integrity failures funnel through the same kill path, so neutering it also
 * stops integrity-failure exits on devices without Play certification. The
 * integrity token request itself is left intact (server-side; not fakeable).
 *
 * 18.6.5 layout: the kill paths are `MainActivity.A1/B1`, the check threads are
 * `Z1/a2/c2`, aggregates live in SecurityManager / SecurityValidator.
 *
 * 18.7.0 layout (rebuilt): one lambda — `a/bs0.run()` case 1, started from
 * MainActivity.onResume — runs every probe and ends in dialog + `finish()`. A
 * single `return-void` at the first probe kills the whole flow; the probe
 * methods (MainActivity.s/q/r/l/m) stay but are never invoked. SecurityManager
 * still exists with the same public methods but has zero callers — neutered
 * anyway so no future caller can resurrect the checks.
 *
 * `SecurityManagerAdvance` (native Frida checks) is dead code in both targets —
 * it loads `libsecurity.so`, which is not shipped, and nothing references it.
 */
@Suppress("unused")
val myDialogDisableSecurityChecksPatch = bytecodePatch(
    name = "Disable security checks",
    description = "Stops MyDialog from exiting itself on root/debug/emulator/adb " +
        "detection and on Play Integrity failure. Signature verification is " +
        "reported clean so patched builds pass.",
    default = true,
) {
    category("Security")
    compatibleWith(MYDIALOG_COMPATIBILITY, MYDIALOG_COMPATIBILITY_PROD)

    execute {
        if (isRebuiltNative()) {
            // 18.7.0: the whole check thread is a/bs0.run() — case 0 is an AdMob
            // beacon, case 1 is the rooted-device dialog + finish(). Killing the
            // entire run() method is both simpler and safer than an index anchor:
            // case-0/1 share MainActivity.s() probes, so an index anchor can
            // (and did) land in the ad case while the security case lived on.
            val run = mutableClassDefBy(SECURITY_THREAD_CLASS).methods.firstOrNull {
                it.name == SECURITY_THREAD_METHOD && it.parameterTypes.isEmpty()
            } ?: throw app.morphe.patcher.patch.PatchException("MyDialog 18.7.0: a/bs0.run() not found")
            run.returnEarly()

            // Killing the thread is NOT enough: the probes are also invoked from
            // other helpers (a/nY0 -> a/lY0.r() etc.), so RootBeer kept running
            // after the thread died. Neuter the probes themselves — every Z
            // returning check answers "not detected" regardless of the caller.
            val probes = mutableClassDefBy("Lnet/omobio/dialogsc/MainActivity;")
            for (m in probes.methods) {
                if (m.returnType == "Z" && m.parameterTypes.isEmpty() && m.name in setOf("s", "q", "r", "l", "m") ) {
                    m.returnEarly(false)
                }
            }
            // The RootBeer wrapper: every Z-returning probe on a/lY0 (a/b/c/.../r).
            val rootbeer = mutableClassDefBy("La/lY0;")
            for (m in rootbeer.methods) {
                if (m.returnType == "Z") m.returnEarly(false)
            }

            // Dead-code aggregates: same public names, zero callers today —
            // neutered so a future caller inherits "clean".
            ComprehensiveSecurityCheck.method.returnEarly(true)
            VerifyAppSignature.method.returnEarly(true)
            IsSslPinningBypassed.method.returnEarly(false)

            // Diagnosis: MainActivity.onCreate wraps its body in try/catch and,
            // on ANY exception, shows an error dialog and finishes. The caught
            // exception was previously swallowed — print it to logcat so the
            // real failure (not the security thread) is visible. We also STOP
            // the catch from calling finish(): the activity stays alive so the
            // real error can be read from logcat (onCreate returns normally).
            val onCreate = probes.methods.first {
                it.name == "onCreate" && it.parameterTypes == listOf("Landroid/os/Bundle;")
            }
            val finishIdx = onCreate.indexOfFirstInstruction {
                (this as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)
                    ?.reference.let { it as? com.android.tools.smali.dexlib2.iface.reference.MethodReference }
                    ?.let { "${it.definingClass}->${it.name}(${it.parameterTypes.joinToString("")})${it.returnType}" } ==
                    "Landroid/app/Activity;->finish()V"
            }
            if (finishIdx >= 0) {
                onCreate.addInstructions(finishIdx, "invoke-virtual {p1}, Ljava/lang/Throwable;->printStackTrace()V")
                onCreate.addInstructions(finishIdx + 1, "return-void")
            }

            // The RP0 error dialog (a/x1.run): shown when the integrity/server
            // verdict is bad, then MainActivity finishes. Neuter the dialog so
            // the app stays up for evaluation. The integrity token itself is
            // NOT forged — a real device with certified Play services keeps
            // working normally; only the fatal error dialog is suppressed.
            val x1 = mutableClassDefBy("La/x1;")
            val x1run = x1.methods.firstOrNull {
                it.name == "run" && it.parameterTypes.isEmpty()
            }
            if (x1run != null) x1run.returnEarly()

            // Diagnosis: log a stack trace on EVERY MainActivity.finish() so the
            // exact killer (JS exitApp vs integrity flow vs a check) is visible
            // in logcat instead of a silent exit.
            val finishOverride = com.android.tools.smali.dexlib2.immutable.ImmutableMethod(
                "Lnet/omobio/dialogsc/MainActivity;",
                "finish",
                emptyList(),
                "V",
                com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value,
                emptySet(),
                emptySet(),
                com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation(2, emptyList(), emptyList(), emptyList()),
            ).toMutable()
            finishOverride.addInstructions(
                0,
                """
                new-instance v0, Ljava/lang/Throwable;
                invoke-direct {v0}, Ljava/lang/Throwable;-><init>()V
                invoke-virtual {v0}, Ljava/lang/Throwable;->printStackTrace()V
                invoke-super {p0}, Landroid/app/Activity;->finish()V
                return-void
                """.trimIndent(),
            )
            probes.methods.add(finishOverride)

            // `a/mb0` handles verifyIntegrityToken's response and schedules
            // `a/Ja.run()` case 3. That case shows `token_failed` and finishes
            // MainActivity. Suppress only this case; the other Ja cases and the
            // integrity result itself are left untouched.
            val integrityKill = mutableClassDefBy("La/Ja;").methods.firstOrNull {
                it.name == "run" && it.parameterTypes.isEmpty()
            }
            if (integrityKill != null) {
                val killIdx = integrityKill.indexOfFirstInstruction {
                    (this as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)
                        ?.reference.let { it as? com.android.tools.smali.dexlib2.iface.reference.FieldReference }
                        ?.let { "${it.definingClass}->${it.name}:${it.type}" } ==
                        "Lnet/omobio/dialogsc/MainActivity;->b:I"
                }
                if (killIdx >= 0) {
                    integrityKill.addInstructions(killIdx, "return-void")
                } else {
                    throw app.morphe.patcher.patch.PatchException(
                        "MyDialog 18.7.0: token_failed finish branch not found")
                }
            }

            // Play Integrity: on a rooted emulator the token request itself
            // fails (device not certified) and the JS shows a fatal dialog and
            // exits. We do NOT forge a token (that would be faking integrity
            // evidence to the server). Instead the failure resolves with an
            // empty result — "no token available" — so the app continues past
            // the fatal dialog. On a certified device the normal token path is
            // untouched.
            val ih = mutableClassDefBy("Lnet/omobio/dialogsc/IntegrityHelper;")
            val err = ih.methods.firstOrNull {
                it.name == "lambda\$getIntegrityToken\$1" &&
                    it.parameterTypes == listOf("Lcom/facebook/react/bridge/Promise;", "Ljava/lang/Exception;")
            }
            if (err != null) {
                err.clearBody()
                err.ensureRegisters(2)
                err.addInstructions(
                    0,
                    """
                    const-string v0, ""
                    invoke-interface {p0, v0}, Lcom/facebook/react/bridge/Promise;->resolve(Ljava/lang/Object;)V
                    return-void
                    """.trimIndent(),
                )
            }
        } else {
            // 18.6.5: the two finish() paths + the three check threads.
            MainActivityKillA1.method.returnEarly()
            MainActivityKillB1.method.returnEarly()
            MainActivitySecurityThreadZ1.method.returnEarly()
            MainActivitySecurityThreadA2.method.returnEarly()
            MainActivityContinuousMonitorC2.method.returnEarly()

            ComprehensiveSecurityCheck.method.returnEarly(true)
            VerifyAppSignature.method.returnEarly(true)
            SecurityValidatorIsSecure.method.returnEarly(true)
            IsSslPinningBypassed.method.returnEarly(false)
        }
    }
}
