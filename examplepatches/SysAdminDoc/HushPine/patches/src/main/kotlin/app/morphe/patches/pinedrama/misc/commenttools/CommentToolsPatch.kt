/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 *
 * Built on icysymmetra/tiktok-patches-for-morphe (GPL-3.0).
 */
package app.morphe.patches.pinedrama.misc.commenttools

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.PatchException
import app.morphe.patches.pinedrama.misc.extension.sharedExtensionPatch
import app.morphe.patches.pinedrama.misc.settings.SettingsStatusLoadFingerprint
import app.morphe.patches.pinedrama.misc.settings.configurableBytecodePatch as bytecodePatch
import app.morphe.patches.pinedrama.misc.settings.settingsPatch
import app.morphe.patches.pinedrama.misc.translation.BaseCommentCellBindFingerprint
import app.morphe.patches.pinedrama.misc.translation.CommentListLoadedFingerprint
import app.morphe.patches.pinedrama.shared.callThroughLocals
import app.morphe.patches.pinedrama.shared.objectIn
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.addInstruction
import app.morphe.util.addInstructions
import app.morphe.util.getFreeRegisterProvider
import app.morphe.util.getReference
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val COMMENT_TOOLS_DESCRIPTOR = "Lapp/morphe/extension/pinedrama/comment/CommentTools;"
private const val COMMENT_DESCRIPTOR = "Lcom/ss/android/ugc/aweme/comment/model/Comment;"
private const val COMMENT_LIST_DESCRIPTOR = "Lcom/ss/android/ugc/aweme/comment/model/CommentItemList;"

/**
 * PineDrama's block endpoint, the one its own block button calls. The thumbs down block goes
 * through it by reflection (BlockAuthorService), so the build fails here rather than ship a
 * gesture that does nothing.
 */
internal object CommentBlockServiceFingerprint : Fingerprint(
    definingClass = "Lcom/ss/android/ugc/aweme/profile/api/BlockApi\$BlockService;",
    name = "block",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;", "I", "I"),
)

/**
 * Where the comment cell bind has its comment in hand on every bind: the index just past the
 * move-result of the first Comment-returning call after the PowerCell's own bind, and the
 * register that move-result writes. Nothing above it branches, so no comment skips it, and the
 * comment comes off the item this bind was handed (`Kb` on 48.2.3, reading `LX/0IU9;->LIZ`).
 */
internal fun Method.commentBindSite(): Pair<Int, Int> {
    val instructions = implementation?.instructions?.toList().orEmpty()
    val superBind = instructions.indexOfFirst {
        it.opcode in setOf(Opcode.INVOKE_SUPER, Opcode.INVOKE_SUPER_RANGE) &&
            it.getReference<MethodReference>()?.name == "onBindItemView"
    }
    if (superBind < 0) {
        throw PatchException("Comment tools: the comment cell bind no longer starts with the PowerCell's own bind.")
    }
    val getter = (superBind + 1 until instructions.lastIndex).firstOrNull {
        instructions[it].getReference<MethodReference>()?.returnType == COMMENT_DESCRIPTOR &&
            instructions[it + 1].opcode == Opcode.MOVE_RESULT_OBJECT
    } ?: throw PatchException("Comment tools: the comment cell bind no longer reads its comment.")
    // Ifs, gotos and switches are all offset instructions; returns and throws don't continue.
    val branch = instructions.subList(0, getter).firstOrNull {
        it is OffsetInstruction || !it.opcode.canContinue()
    }
    if (branch != null) {
        throw PatchException("Comment tools: the comment cell bind branches (${branch.opcode}) before reading its comment.")
    }
    // A comment the cell kept from an earlier bind would hand every row the previous row's comment:
    // the getter's receiver must be the bound item (the last parameter) or a plain copy of it.
    val item = implementation!!.registerCount - 1
    val receiver = when (val call = instructions[getter]) {
        is FiveRegisterInstruction -> call.registerC
        is RegisterRangeInstruction -> call.startRegister
        else -> -1
    }
    val copied = instructions.subList(0, getter).any {
        it.opcode in setOf(Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_OBJECT_16) &&
            (it as TwoRegisterInstruction).registerA == receiver && it.registerB == item
    }
    if (receiver != item && !copied) {
        throw PatchException("Comment tools: the comment cell bind reads its comment off v$receiver, not the bound item.")
    }
    val moveResult = instructions[getter + 1] as OneRegisterInstruction
    return getter + 2 to moveResult.registerA
}

/**
 * Hooks the comment cell being bound (for the thumbs down block, links, the search box and the
 * translated-comment filter) and the comment list response being handled (to filter it). The
 * fingerprints are shared with Translate comments, which hooks the list in the same place; the
 * injection is repeated here so this patch works without it.
 *
 * Hushfeed's version also reaches the comment sheet's header, the comment box's buttons, the
 * caption row, the long-press menu, polls before voting and the sheet's size. Those need
 * extension code PineDrama's copy doesn't carry yet, so they stay out of this port.
 */
@Suppress("unused")
val commentToolsPatch = bytecodePatch(
    name = "Comment tools",
    description = "Hides comments with words you pick or from accounts you pick, and adds a " +
        "search box for a video's comments. It can also make links tappable and block a commenter " +
        "from the thumbs down. Starts off. Turn it on in HushPine settings > Comments.",
) {
    category("Comments")
    dependsOn(settingsPatch, sharedExtensionPatch)

    compatibleWith(*AppCompatibilities.pineDrama())

    execute {
        // Every contract is resolved before the first write: the patcher keeps writes made by a
        // patch that later fails.
        CommentBlockServiceFingerprint.method
        val bind = BaseCommentCellBindFingerprint.method
        val (commentReadyIndex, commentRegister) = bind.commentBindSite()
        // Plain invoke-static cannot encode a register above v15.
        if (commentRegister > 15) {
            throw PatchException("Comment tools: the bound comment's register v$commentRegister is above v15.")
        }
        // A register nothing is holding here: the bind's own locals are still to come.
        val cellRegister = bind.getFreeRegisterProvider(commentReadyIndex, 1, listOf(commentRegister))
            .getFreeRegister4Bit()

        val listLoaded = CommentListLoadedFingerprint.method
        val responseReadyIndex = listLoaded.implementation!!.instructions.withIndex()
            .firstOrNull { (_, instruction) ->
                instruction.getReference<FieldReference>()?.let { reference ->
                    reference.definingClass == COMMENT_LIST_DESCRIPTOR && reference.name == "lazySplitItemsParseTask"
                } == true
            }?.index ?: throw PatchException("Comment tools: could not locate the loaded comment list response.")
        val responseRegister = (listLoaded.implementation!!.instructions.elementAt(responseReadyIndex)
            as? TwoRegisterInstruction)?.registerB
            ?: throw PatchException("Comment tools: the loaded comment list is not read from a register.")
        val listBridge = listLoaded.callThroughLocals(
            "Comment tools",
            "invoke-static",
            "$COMMENT_TOOLS_DESCRIPTOR->onCommentListLoaded(Ljava/lang/Object;)V",
            false,
            objectIn("v$responseRegister"),
        )

        bind.addInstructions(
            commentReadyIndex,
            """
                move-object/from16 v$cellRegister, p0
                iget-object v$cellRegister, v$cellRegister, Landroidx/recyclerview/widget/RecyclerView${'$'}ViewHolder;->itemView:Landroid/view/View;
                invoke-static {v$cellRegister, v$commentRegister}, $COMMENT_TOOLS_DESCRIPTOR->registerCommentCell(Landroid/view/View;Ljava/lang/Object;)V
            """,
        )
        listLoaded.addInstructions(responseReadyIndex, listBridge)

        SettingsStatusLoadFingerprint.method.addInstruction(
            0,
            "invoke-static {}, Lapp/morphe/extension/pinedrama/settings/SettingsStatus;->enableCommentTools()V",
        )
    }
}
