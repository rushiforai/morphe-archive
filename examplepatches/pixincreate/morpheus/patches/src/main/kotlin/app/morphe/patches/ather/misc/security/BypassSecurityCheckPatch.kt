/*
 * Ather Morphe patches.
 * Copyright 2026 pixincreate.
 * SPDX-License-Identifier: Apache-2.0
 */

package app.morphe.patches.ather.misc.security

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.bytecodePatch

/**
 * Neutralises Ather's client-side environment gate.
 *
 * The 13.5.1 build hides the check behind obfuscated names. `w.b(Z)` returns the
 * check result `v` and normally returns:
 *  - `t` (`DeveloperOptionsEnabled`) when Settings.Global `development_settings_enabled` is 1,
 *  - `s` (`Compromised`) when root, LSPosed or Frida indicators are found,
 *  - `u` (`Secure`) otherwise.
 *
 * `MainActivity.s()` stores that result in the Compose state behind the
 * `developerOptionsGate` screen. This patch rewrites the method to return `Secure`
 * unconditionally, so the app stops nagging about Developer Options and no longer
 * refuses to run on rooted / GrapheneOS devices.
 *
 * Equivalent smali (verified against 13.5.1, versionCode 324):
 * ```
 * .method public static b(Z)Lcom/ather/common/utils/coreUtils/v;
 *     .locals 0
 *     sget-object v0, Lcom/ather/common/utils/coreUtils/u;->a:Lcom/ather/common/utils/coreUtils/u;
 *     return-object v0
 * .end method
 * ```
 *
 * Ather 13.6.0 moved the factory to `i0.b(Z)`, which returns `i0$a`; the `Secure`
 * singleton is `i0$a$c.a`.
 */
@Suppress("unused")
val bypassSecurityCheckPatch = bytecodePatch(
    name = "Bypass security check",
    description = "Stops the Developer Options warning and the root / Frida detection " +
        "that otherwise block the app from starting.",
) {
    compatibleWith(Compatibility(name = "Ather", packageName = "com.athermobileapp"))

    execute {
        val current1400 = SecurityCheck1400Fingerprint.matchOrNull()
        if (current1400 != null) {
            current1400.method.addInstructions(
                0,
                """
                    sget-object v0, Lcom/ather/common/utils/coreUtils/o0${'$'}a${'$'}c;->a:Lcom/ather/common/utils/coreUtils/o0${'$'}a${'$'}c;
                    return-object v0
                """,
            )
            return@execute
        }

        val current = SecurityCheck1360Fingerprint.matchOrNull()
        if (current != null) {
            current.method.addInstructions(
                0,
                """
                    sget-object v0, Lcom/ather/common/utils/coreUtils/i0${'$'}a${'$'}c;->a:Lcom/ather/common/utils/coreUtils/i0${'$'}a${'$'}c;
                    return-object v0
                """,
            )
            return@execute
        }

        val modern = SecurityCheckFingerprint.matchOrNull()
        if (modern != null) {
            modern.method.addInstructions(
                0,
                """
                    sget-object v0, Lcom/ather/common/utils/coreUtils/u;->a:Lcom/ather/common/utils/coreUtils/u;
                    return-object v0
                """,
            )
        } else {
            // Ather 13.5.0 keeps the class and the enum under their real names.
            PerformSecurityCheckFingerprint.method.addInstructions(
                0,
                """
                    sget-object v0, Lcom/ather/common/utils/coreUtils/SecurityCheck${'$'}CheckResult${'$'}Secure;->INSTANCE:Lcom/ather/common/utils/coreUtils/SecurityCheck${'$'}CheckResult${'$'}Secure;
                    return-object v0
                """,
            )
        }
    }
}
