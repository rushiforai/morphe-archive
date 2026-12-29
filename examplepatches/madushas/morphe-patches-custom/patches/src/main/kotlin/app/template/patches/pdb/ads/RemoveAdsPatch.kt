package app.template.patches.pdb.ads

import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.template.patches.pdb.PdbAnchors
import app.template.patches.pdb.applyPdbAdDisables
import app.template.patches.shared.Constants.PDB_COMPATIBILITY
import app.template.patches.shared.enablePhaseAiStatus
import app.template.patches.shared.patchLog

/**
 * Removes Pdb's ad delivery at both layers that belong to the app:
 *
 *  1. Manifest — disables the auto-initialisation providers of Google Mobile
 *     Ads, AppLovin, Vungle and Yandex Ads, disables the GMS AdService and the
 *     Unity Ads `androidx.startup` initializer, and turns `AD_MANAGER_APP` off.
 *  2. Runtime — when this patch is installed, `PdbStartup` writes the app's own
 *     `isADLibDisabled=true` preference, which makes Pdb's `yads` ad module skip
 *     SDK initialisation and ad loading. The preference is only written when
 *     the extension's installed-status flag (rewritten here) is true.
 *
 * This does not touch account/billing, push or chat; server-side rewards and
 * subscriptions remain server-authoritative.
 */
@Suppress("unused")
val pdbRemoveAdsPatch = patch(
    name = "Remove ads",
    description = "Disables Pdb's ad SDK auto-initialisation providers and services " +
        "(Google Mobile Ads, AppLovin, Vungle, Yandex, Unity Ads) and sets Pdb's own " +
        "isADLibDisabled preference at startup. Does not alter account, push or billing.",
    default = true,
) {
    category("Ads")
    compatibleWith(PDB_COMPATIBILITY)
    extendWith("extensions/extension.mpe")

    execute {
        enablePhaseAiStatus("${PdbAnchors.EXTENSION_PREFIX}PdbSettingsStatus;", "removeAds")
        val handled = mutableListOf<String>()
        document("AndroidManifest.xml").use { doc ->
            handled += applyPdbAdDisables(doc)
        }
        val missing = PdbAnchors.AD_INIT_PROVIDERS.filterNot { it in handled }
        if (missing.isNotEmpty()) {
            throw IllegalStateException(
                "Pdb ad init providers not found: ${missing.joinToString()} — re-audit the 2.145.0 manifest",
            )
        }
        patchLog("Pdb Remove ads: disabled ${handled.joinToString()}")
    }
}
