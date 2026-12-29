package app.template.patches.glassdoor.pairip

import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.GLASSDOOR_COMPATIBILITY
import app.template.patches.shared.killPairIpFull
import app.template.patches.shared.pairIPManifestPatch
import app.template.patches.shared.restorePairIpHolders

/**
 * Bypasses Glassdoor's PairIP (Google Play application-integrity) protection.
 *
 * Glassdoor ships the **full-VM** variant: `com.pairip.VMRunner` + `StartupLauncher` +
 * `SignatureCheck` + `VmDecryptor` + the native `libpairipcore.so`, and 22 methods are
 * virtualized (their bodies live only in the encrypted VM programs under `assets/`).
 *
 * Two facts were proven on-device (RootEmu):
 *  - the **original** signed app runs (reaches the `com.pairip.licensecheck.LicenseActivity`
 *    paywall), so ARM translation is not the issue;
 *  - an **unmodified merged + re-signed** APK dies with `Fatal signal 11 (SIGSEGV)` in the
 *    native layer. So the VM cannot survive re-signing and must be neutralised.
 *
 * Therefore: [killPairIpFull] kills the licence/trial checks, the native signature check and
 * the VM, [pairIPManifestPatch] restores the real `com.glassdoor.app.MainApplication` and
 * drops `LicenseActivity`, and [restorePairIpHolders] bakes the ~1.5k strings + trampoline
 * `Method` bindings that the VM would have provided into the generated holder classes'
 * `<clinit>`s (captured from a root heap dump of the *original* signed app).
 *
 * Holder classes are renamed per release, so the capture is version-scoped: 13.18.1 uses
 * `glassdoor-13.18.1` (its holders share zero types with the legacy capture), and that
 * bake is fail-closed so a stale capture stops the patch instead of shipping
 * uninitialised holders that crash in `ahp.<clinit>` on first launch. Legacy targets keep
 * the existing fail-soft `glassdoor` resource untouched.
 */
@Suppress("unused")
val glassdoorBypassPairIpPatch = bytecodePatch(
    name = "Bypass PairIP",
    description = "Disables Glassdoor's PairIP integrity/licence verification (full VM + " +
        "native check), restores the real Application class, removes the licence activity, " +
        "and restores the runtime strings the VM would have provided.",
    default = true,
) {
    compatibleWith(GLASSDOOR_COMPATIBILITY)

    dependsOn(
        pairIPManifestPatch("com.glassdoor.app.MainApplication"),
        // The launcher's splash theme is swapped at runtime by a PairIP-VM-only call site,
        // so it must be pointed at the AppCompat theme directly.
        glassdoorFixSplashThemePatch,
    )

    execute {
        killPairIpFull()
        val resourceDir = glassdoorPairIpResourceDir(packageMetadata.versionName)
        restorePairIpHolders(
            resourceDir = resourceDir,
            failOnMissingHolder = resourceDir == "glassdoor-13.18.1",
        )
    }
}

/**
 * PairIP holder classes are R8-renamed per release, so each captured holder TSV is
 * valid for one build only (13.16.0 and 13.18.1 share zero holder types). Version
 * 13.18.1 gets its own capture; older targets keep the existing `glassdoor` capture.
 */
internal fun glassdoorPairIpResourceDir(versionName: String?): String =
    if (versionName != null && versionName.startsWith("13.18.1")) {
        "glassdoor-13.18.1"
    } else {
        "glassdoor"
    }
