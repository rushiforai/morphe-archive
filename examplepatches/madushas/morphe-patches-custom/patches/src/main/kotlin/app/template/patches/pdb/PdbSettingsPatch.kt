package app.template.patches.pdb

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.PDB_COMPATIBILITY
import app.template.patches.shared.patchLog

/**
 * Pdb's native Morphe settings entry:
 *
 *  1. A native `Morphe settings` `ActionCell` row at the top of Pdb's own
 *     Settings layout (`fragment_app_setting.xml` → `@id/contentLayout`). The
 *     settings fragment's `onViewCreated(View, Bundle)` wires it to
 *     `PdbSettingsActivity`; the fragment class is found by its stable
 *     ViewBinding debug literal and the method by its framework signature.
 *  2. The extension's settings/history activities and startup provider are
 *     registered in the manifest. The provider applies the mirrored preference
 *     choices before `pdb.app.App.onCreate()` and publishes the launcher
 *     long-press shortcut. No main-screen FAB and no shared FAB menu controller
 *     are registered for Pdb.
 */
@Suppress("unused")
val pdbSettingsPatch = patch(
    name = "Morphe settings",
    description = "Adds a native 'Morphe settings' row at the top of Pdb's Settings screen and " +
        "a launcher long-press shortcut. The settings screen provides runtime switches, hidden " +
        "app options, limit tools, Soul history, pause, backup/restore, diagnostics and " +
        "About/Telegram. No floating button is added to Pdb's main/home screen.",
    default = true,
) {
    category("Settings")
    compatibleWith(PDB_COMPATIBILITY)
    extendWith("extensions/extension.mpe")

    execute {
        document("AndroidManifest.xml").use(::installPdbSettingsManifest)
        var layoutInjected = false
        document("res/layout/fragment_app_setting.xml").use { doc ->
            layoutInjected = addPdbSettingsSection(doc)
        }
        if (!layoutInjected) {
            throw PatchException("Pdb settings layout @id/contentLayout not found — re-audit")
        }

        val fragment = PdbSettingsFragmentFingerprint.matchOrNull()?.classDef
            ?: throw PatchException("Pdb settings fragment (FragmentAppSettingBinding literal) not found — re-audit")
        val onViewCreated = fragment.methods.firstOrNull { method ->
            method.name == "onViewCreated" &&
                method.returnType == "V" &&
                method.parameterTypes == listOf("Landroid/view/View;", "Landroid/os/Bundle;")
        } ?: throw PatchException("Pdb settings fragment has no onViewCreated(View, Bundle) — re-audit")
        val mutableFragment = mutableClassDefBy(fragment.type)
        val mutableOnViewCreated = mutableFragment.methods.firstOrNull { method ->
            method.name == onViewCreated.name &&
                method.returnType == "V" &&
                method.parameterTypes == onViewCreated.parameterTypes
        } ?: throw PatchException("Mutable Pdb settings fragment onViewCreated missing — re-audit")
        mutableOnViewCreated.addInstructions(
            0,
            "invoke-static {p1}, ${PdbAnchors.EXTENSION_PREFIX}SettingsEntryHook;->wire(Landroid/view/View;)V",
        )
        patchLog("Pdb Morphe settings: entry row and manifest registration installed")
    }
}
