package app.template.patches.pdb.ui

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.PDB_COMPATIBILITY

private const val EXT_PREFIX = "Lapp/template/extension/pdb/"

/**
 * `pdb.app.HomeActivity.onCreate(Bundle)` — a kept class, so the anchor is the
 * declared type itself (no obfuscated-name lookup).
 */
val HomeActivityOnCreateFingerprint = Fingerprint(
    definingClass = "Lpdb/app/HomeActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)

/**
 * The app-scoped base activity, R8-obfuscated and renamed on every release:
 *
 *  * 2.134.6 — `pdb.app.base.ui.BaseActivity` (kept class name);
 *  * 2.135.1 — `Lez0;`;
 *  * 2.143.0 — `Ljd1;`, because `Lez0;` no longer declares `onCreate(Bundle)V`.
 *  * 2.144.0 — `Lje1;`, the app-scoped base activity (32 subclasses).
 *
 * Hooking its `onCreate` puts the bubble on the whole app, not just Home.
 *
 * Anchor risk: an obfuscated name that changes every release. When this
 * fingerprint misses, re-resolve by census: count `.super` declarations across
 * the `pdb/app` classes in the new apktool tree — the app-scoped base
 * activity is the one most of them extend (32 in 2.143.0) and it declares
 * `onCreate(Landroid/os/Bundle;)V`. See `PdbReanchorTest`.
 */
internal const val BASE_ACTIVITY_TYPE = "Lje1;"

val BaseActivityOnCreateFingerprint = Fingerprint(
    definingClass = BASE_ACTIVITY_TYPE,
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)

/**
 * "Floating power button" — injects a draggable quick-actions bubble into
 * Pdb's main window, giving one-tap access to the everyday switches (profile
 * IDs, receipts, pause), the signed-in profile id and the Extras screen from
 * anywhere in the app.
 *
 * The bubble lives in the extension ([PdbBubble.onHomeCreated]); this patch only
 * wires the call at the top of `HomeActivity.onCreate` — the bubble attaches
 * itself to the content view a moment later and removes itself entirely when
 * the `morphe_bubble` switch is off.
 */
@Suppress("unused")
val pdbHomeBubblePatch = bytecodePatch(
    name = "Floating power button",
    description = "Adds a draggable quick-actions bubble to the main screen " +
        "(profile IDs / receipts / pause toggles, copy your profile id, open " +
        "Pdb Extras). Toggle: Pdb Extras → Quick → 'Show floating power button'.",
    default = true,
) {
    compatibleWith(PDB_COMPATIBILITY)

    execute {
        val onCreate = HomeActivityOnCreateFingerprint.method
            ?: throw IllegalStateException("pdb.app.HomeActivity.onCreate not found")

        // p0 is valid in every frame (parameter registers sit at the top of the
        // locals window), so a plain invoke-static with p0 is frame-safe.
        onCreate.addInstruction(
            0,
            "invoke-static {p0}, ${EXT_PREFIX}PdbBubble;->onHomeCreated(Landroid/app/Activity;)V",
        )

        // Every other screen: BaseActivity is the shared base class. The bubble tags
        // itself, so Home (which fires both hooks) still gets exactly one.
        val baseOnCreate = BaseActivityOnCreateFingerprint.method
            ?: throw IllegalStateException(
                "Pdb app-scoped base activity onCreate not found — R8 re-renamed " +
                    "$BASE_ACTIVITY_TYPE again. RE-AUDIT: census `.super` over pdb/app/** " +
                    "in the new apktool tree and update BASE_ACTIVITY_TYPE.",
            )
        baseOnCreate.addInstruction(
            0,
            "invoke-static {p0}, ${EXT_PREFIX}PdbBubble;->onActivityCreated(Landroid/app/Activity;)V",
        )
    }
}
