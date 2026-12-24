package app.tweakbox.patches.reddit.posts

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.newInstance
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.readXml
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.util.registersUsed
import app.tweakbox.patches.reddit.settings.tweakboxSettingsPatch
import app.tweakbox.patches.reddit.signedout.replaceSignedOutBridge
import app.tweakbox.patches.shared.Constants.COMPATIBILITY_REDDIT
import app.tweakbox.patches.shared.executeNamed
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val POST_TEXT = "Lapp/tweakbox/extension/reddit/PostText;"
private const val LINK = "Lcom/reddit/domain/model/Link;"
private const val ACTION_ITEM = "Lcom/reddit/sharing/actions/ActionItem;"
private const val ICONS = "Lcom/reddit/ui/compose/icons/IconEnum;"
private const val HANDLER = "Lcom/reddit/sharing/actions/handler/ActionsScreenEventHandler"

private object PostsResources

/** Builds the menu of a post once its details are loaded, starting with "Copy text". */
private object PostMenuFingerprint : Fingerprint(
    definingClass = "$HANDLER\$loadLink\$1;",
    name = "invokeSuspend",
    filters = listOf(
        methodCall(definingClass = LINK, name = "getPromoted"),
        fieldAccess(opcode = Opcode.SGET_OBJECT, definingClass = ICONS, name = "Duplicate"),
    ),
)

/** Adds an entry to a menu unless one with the same label is there. */
private object AddMenuEntryFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(ACTION_ITEM, "Ljava/util/ArrayList;", "Z"),
    filters = listOf(
        fieldAccess(opcode = Opcode.IGET_OBJECT, definingClass = ACTION_ITEM, type = "Ljava/lang/String;"),
    ),
)

private object MenuEntryTappedFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    filters = listOf(
        newInstance("$HANDLER\$onActionItemClicked\$1;"),
        fieldAccess(opcode = Opcode.IGET, definingClass = ACTION_ITEM, type = "I"),
    ),
)

@Suppress("unused")
val copyPostTextPatch = patch(
    name = "Copy post text",
    description = "Adds a menu option that copies the text of a post. Reddit's own option copies only the title of most posts.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_REDDIT)
    extendWith("extensions/reddit.mpe")
    dependsOn(tweakboxSettingsPatch)

    executeNamed("Copy post text") {
        checkNotNull(PostsResources::class.java.getResourceAsStream("/reddit/posts/values/strings.xml")).use { source ->
            readXml(source).use { strings ->
                resourceXml("res/values/strings.xml").use { destination ->
                    strings.elements("string").forEach { destination.root.appendCopy(it) }
                }
            }
        }
        val add = AddMenuEntryFingerprint.match()
        val label = (add.instructionMatches[0].instruction as ReferenceInstruction).reference
        wireEntry(label.toString())
        hookMenu(add.method.name)
        hookTap()
    }
}

private fun wireEntry(label: String) {
    replaceSignedOutBridge(POST_TEXT, "selftext", locals = 1) {
        """
            check-cast p0, $LINK
            invoke-virtual {p0}, $LINK->getSelftext()Ljava/lang/String;
            move-result-object v0
            return-object v0
        """
    }
    replaceSignedOutBridge(POST_TEXT, "crosspostParents", locals = 1) {
        """
            check-cast p0, $LINK
            invoke-virtual {p0}, $LINK->getCrossPostParentList()Ljava/util/List;
            move-result-object v0
            return-object v0
        """
    }
    replaceSignedOutBridge(POST_TEXT, "label", locals = 1) {
        """
            check-cast p0, $ACTION_ITEM
            iget-object v0, p0, $label
            return-object v0
        """
    }
    // Reddit's own constructor with defaults. The mask leaves everything but the id, label and icon to them.
    replaceSignedOutBridge(POST_TEXT, "newEntry", locals = 15) {
        """
            new-instance v0, $ACTION_ITEM
            move/from16 v1, p0
            const/4 v2, 0x0
            move-object/from16 v3, p1
            const/4 v4, 0x0
            const/4 v5, 0x0
            sget-object v6, $ICONS->Clipboard:$ICONS
            const/4 v7, 0x0
            const/4 v8, 0x0
            const/4 v9, 0x0
            const/4 v10, 0x2
            const/4 v11, 0x0
            const/4 v12, 0x0
            const/4 v13, 0x0
            const v14, 0x1f7da
            invoke-direct/range {v0 .. v14}, $ACTION_ITEM-><init>(IILjava/lang/String;Ljava/lang/String;Ljava/lang/Integer;${ICONS}ZZLjava/util/List;ILandroid/os/Bundle;ZLjava/lang/String;I)V
            return-object v0
        """
    }
}

private fun hookMenu(addName: String) {
    val match = PostMenuFingerprint.match()
    val method = match.method
    val insns = method.instructions.toList()
    val copyText = match.instructionMatches[1].index
    val post = (copyText downTo 0).first { index ->
        val call = (insns[index] as? ReferenceInstruction)?.reference as? MethodReference
        call?.definingClass == LINK && call.name == "getPromoted"
    }.let { insns[it].registersUsed[0] }
    val added = (copyText until insns.size).first { index ->
        val call = (insns[index] as? ReferenceInstruction)?.reference as? MethodReference
        call?.name == addName && call.parameterTypes.firstOrNull()?.toString() == ACTION_ITEM
    }
    val (entry, entries) = insns[added].registersUsed
    require(post < 16 && entry < 16 && entries < 16) { "Post menu registers moved" }
    method.addInstruction(
        added + 1,
        "invoke-static {v$post, v$entries, v$entry}, $POST_TEXT->offer(Ljava/lang/Object;Ljava/util/List;Ljava/lang/Object;)V",
    )
}

private fun hookTap() {
    val match = MenuEntryTappedFingerprint.match()
    val read = match.instructionMatches[1]
    val id = (read.instruction as TwoRegisterInstruction).registerA
    match.method.addInstruction(read.index + 1, "invoke-static/range {v$id .. v$id}, $POST_TEXT->tapped(I)V")
}
