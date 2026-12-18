package app.logm1lo.patches.mtools.premium

import app.logm1lo.patches.shared.COMPATIBILITY_MTOOLS
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch

/**
 * Pro Unlock: grant MTools Pro on the free version without a Play purchase or server
 * entitlement.
 *
 * MTools is a native Kotlin/Java app (the libapp.so is NFC native code, not Flutter), so the
 * gating lives in the DEX. Two force-true edits:
 *
 *  1. Common.E() — the premium gate used by every Pro feature. Force it to return true.
 *  2. ac.s.b()   — the signing-cert SHA-1 check. MainActivity.onCreate calls finish() when a
 *                  re-signed APK fails it, so without this the patched app closes on launch.
 *                  Force it to return true so the tamper guard passes.
 *  3. MainActivity.initAnnouncementDialog() — the server returns an "unverified version" (status
 *                  "3") announcement for a re-signed APK, whose button calls finish() every
 *                  launch. No-op this builder so the popup is never created or shown.
 */
@Suppress("unused")
val mtoolsPremiumPatch = bytecodePatch(
    name = "Pro Unlock",
    description = "Unlocks all MTools Pro features.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MTOOLS)

    execute {
        MToolsPremiumGateFingerprint.let { fp ->
            val m = fp.matchOrNull() ?: return@let
            m.method.addInstructions(0, """
                const/4 v0, 0x1
                return v0
            """)
        }
        MToolsSignatureCheckFingerprint.let { fp ->
            val m = fp.matchOrNull() ?: return@let
            m.method.addInstructions(0, """
                const/4 v0, 0x1
                return v0
            """)
        }
        MToolsAnnouncementDialogFingerprint.let { fp ->
            val m = fp.matchOrNull() ?: return@let
            m.method.addInstructions(0, "return-void")
        }
    }
}
