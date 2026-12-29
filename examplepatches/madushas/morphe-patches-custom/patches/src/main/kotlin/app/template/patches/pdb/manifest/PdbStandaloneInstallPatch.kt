package app.template.patches.pdb.manifest

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import app.template.patches.pdb.applyPdbStandaloneSplitRemoval
import app.template.patches.shared.Constants.PDB_COMPATIBILITY
import app.template.patches.shared.patchLog

/**
 * Makes the rebuilt base APK installable without the Play split bundle.
 *
 * Pdb 2.145.0 is distributed as an APKS whose base `<manifest>` carries
 * `android:requiredSplitTypes="base__abi,base__density"`. Android rejects a
 * single-APK install of that base with INSTALL_FAILED_MISSING_SPLIT. Pdb's
 * native libraries (MMKV) ship in `assets/` and the base already carries the
 * default-density resources, so removing the split requirements is sufficient
 * for a standalone patched APK.
 */
@Suppress("unused")
val pdbStandaloneInstallPatch = resourcePatch(
    name = "Allow standalone install (split-less APK)",
    description = "Removes Pdb's base-APK split requirement " +
        "(requiredSplitTypes=base__abi,base__density) so the single patched APK installs. " +
        "Required when patching the APKS/base APK outside Play.",
    default = true,
) {
    category("Compatibility")
    compatibleWith(PDB_COMPATIBILITY)

    execute {
        var removed = emptyList<String>()
        document("AndroidManifest.xml").use { doc ->
            removed = applyPdbStandaloneSplitRemoval(doc)
        }
        if (removed.isEmpty()) {
            throw PatchException(
                "Pdb split requirement not found — re-audit the 2.145.0 base manifest before shipping",
            )
        }
        patchLog("Pdb standalone install: removed ${removed.joinToString()}")
    }
}
