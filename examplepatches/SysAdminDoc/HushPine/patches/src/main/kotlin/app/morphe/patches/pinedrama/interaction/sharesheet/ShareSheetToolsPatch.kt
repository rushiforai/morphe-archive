/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 *
 * Built on icysymmetra/tiktok-patches-for-morphe (GPL-3.0).
 */
package app.morphe.patches.pinedrama.interaction.sharesheet

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.pinedrama.misc.extension.sharedExtensionPatch
import app.morphe.patches.pinedrama.misc.settings.SettingsStatusLoadFingerprint
import app.morphe.patches.pinedrama.misc.settings.configurableBytecodePatch as bytecodePatch
import app.morphe.patches.pinedrama.misc.settings.settingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.addInstruction
import app.morphe.util.addInstructions
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private const val SHARE_MODEL_FILTER = "Lapp/morphe/extension/pinedrama/share/ShareModelFilter;"
private const val SHARE_MODEL_PACKAGE = "Lcom/ss/android/ugc/aweme/share/base/model/BaseSharePackage;"
private const val SHARE_SHEET_TOOLS = "Share sheet tools"

/** A builder field the share model copies one of its rows from, and the filter that row goes through. */
internal data class ShareModelRow(val callback: String, val type: String)

/**
 * The share model builder's three rows on 48.2.3 (X.0KIU), the same names Hushfeed reads on
 * TikTok: the Share via row, PineDrama's actions row and whether the Send to row shows. The
 * builder's fields are laid out as 48.0.4's were (X.0WJa), with one more field at the end.
 */
internal val SHARE_MODEL_ROWS = mapOf(
    "LIZ" to ShareModelRow("channels", "Ljava/util/List;"),
    SHARE_BUILDER_ACTIONS to ShareModelRow("actions", "Ljava/util/List;"),
    "LJJIIJZLJL" to ShareModelRow("contacts", "Z"),
)

/** One read of a row off the builder in the snapshot's constructor. */
internal data class ShareModelRead(val index: Int, val register: Int, val field: String)

/** The builder holds the one BaseSharePackage the sheet is built from, which is what makes it the share model's. */
internal fun ClassDef.checkShareModelBuilder() {
    val packages = fields.filter { !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == SHARE_MODEL_PACKAGE }
    if (packages.size != 1) {
        throw PatchException("$SHARE_SHEET_TOOLS: $type holds ${packages.size} BaseSharePackage fields, so it isn't the share model builder.")
    }
}

/** Every read of the three rows in the snapshot's constructor; each row is read at least once. */
internal fun Method.shareModelReads(): List<ShareModelRead> {
    val builder = parameterTypes.singleOrNull()?.toString()
        ?: throw PatchException("$SHARE_SHEET_TOOLS: the share sheet snapshot no longer takes one builder.")
    val reads = implementation!!.instructions.withIndex().mapNotNull { (index, instruction) ->
        val field = (instruction as? ReferenceInstruction)?.reference as? FieldReference ?: return@mapNotNull null
        if (field.definingClass != builder) return@mapNotNull null
        val row = SHARE_MODEL_ROWS[field.name] ?: return@mapNotNull null
        val opcode = if (row.type == "Z") Opcode.IGET_BOOLEAN else Opcode.IGET_OBJECT
        if (instruction.opcode != opcode) return@mapNotNull null
        if (field.type != row.type) {
            throw PatchException("$SHARE_SHEET_TOOLS: the builder's ${field.name} is ${field.type}, not ${row.type}.")
        }
        ShareModelRead(index, (instruction as TwoRegisterInstruction).registerA, field.name)
    }
    val missing = SHARE_MODEL_ROWS.keys - reads.map { it.field }.toSet()
    if (missing.isNotEmpty()) {
        throw PatchException("$SHARE_SHEET_TOOLS: the share sheet snapshot never reads the builder's $missing.")
    }
    return reads
}

/**
 * Each row goes through its filter right after it's read, in the register it was read into.
 * The filter hands back the list it was given unless something is hidden, and the snapshot's
 * own store follows, so the owned actions (Save cover, Make sticker) still find the finished
 * row where they add themselves at its returns. The Send to flag goes in as an int and comes
 * back as a boolean, so whatever the snapshot does with it next still takes it.
 */
internal fun MutableMethod.filterShareModelRows(reads: List<ShareModelRead>) {
    reads.sortedByDescending { it.index }.forEach { read ->
        val row = SHARE_MODEL_ROWS.getValue(read.field)
        val call = if (row.type == "Z") "contacts(I)Z" else "${row.callback}(${row.type})${row.type}"
        val result = if (row.type == "Z") "move-result" else "move-result-object"
        addInstructions(
            read.index + 1,
            """
                invoke-static/range { v${read.register} .. v${read.register} }, $SHARE_MODEL_FILTER->$call
                $result v${read.register}
            """,
        )
    }
}

@Suppress("unused")
val shareSheetToolsPatch = bytecodePatch(
    name = "Share sheet tools",
    description = "Lets you hide the sharing apps, PineDrama's actions row, Not interested and " +
        "the Send to row from the share sheet. Starts off. Turn it on in HushPine settings > " +
        "Share sheet.",
) {
    category("Interaction")
    dependsOn(settingsPatch, sharedExtensionPatch)
    compatibleWith(*AppCompatibilities.pineDrama())

    execute {
        val snapshot = ShareSnapshotFingerprint.method
        classDefBy(snapshot.parameterTypes.single().toString()).checkShareModelBuilder()
        snapshot.filterShareModelRows(snapshot.shareModelReads())
        SettingsStatusLoadFingerprint.method.addInstruction(
            0,
            "invoke-static {}, Lapp/morphe/extension/pinedrama/settings/SettingsStatus;->enableShareSheet()V",
        )
    }
}
