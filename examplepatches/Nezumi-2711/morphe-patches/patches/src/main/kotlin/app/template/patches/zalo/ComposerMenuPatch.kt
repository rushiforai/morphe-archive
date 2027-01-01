package app.template.patches.zalo

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel

// The composer's more menu (•••). Names are 26.12.01: m64 builds the items (n34), g82 gets the taps.
private const val COMPOSE_PANEL = "Lcom/zing/zalo/ui/widget/ChatComposePanelNew;"
private const val QUICK_PICKER = "Lcom/zing/zalo/ui/picker/QuickPickerView;"
private const val CONVERSATION = "Lcom/zing/zalo/data/chat/model/tabmessage/Conversation;"

/** Hidden dependency of every patch that calls [hookComposerMenu]. */
internal val composerMenuPatch = patch {
    extendWith("extensions/extension.mpe")

    execute {
        rewriteCheckedBridge("newItem", 2, """
            new-instance v0, Ln34;
            const-string v1, ""
            invoke-direct {v0, p0, p1, p2, v1}, Ln34;-><init>(IILjava/lang/String;Ljava/lang/String;)V
            return-object v0
        """, COMPOSER_MENU_BRIDGE)
        rewriteCheckedBridge("itemId", 1, """
            check-cast p0, Ln34;
            iget v0, p0, Ln34;->a:I
            return v0
        """, COMPOSER_MENU_BRIDGE)
        rewriteCheckedBridge("chatId", 1, """
            check-cast p0, Lg82;
            iget-object v0, p0, Lg82;->b:Ljava/lang/Object;
            check-cast v0, $COMPOSE_PANEL
            iget-object v0, v0, $COMPOSE_PANEL->f:$QUICK_PICKER
            if-eqz v0, :none
            iget-object v0, v0, $QUICK_PICKER->M1:$CONVERSATION
            if-eqz v0, :none
            iget-object v0, v0, $CONVERSATION->b:Ljava/lang/String;
            return-object v0
            :none
            const/4 v0, 0x0
            return-object v0
        """, COMPOSER_MENU_BRIDGE)
    }
}

/**
 * Lets the extension class [hooks] add items with `addItem(ArrayList, Object kind, boolean myDocuments)` and take
 * taps with `onItem(Object menu, int id)`, which returns true for its own item.
 */
internal fun hookComposerMenu(patchId: String, hooks: String) {
    val items = mutableClassDefBy("Lm64;").methods.single {
        it.name == "e" && it.parameterTypes.map(CharSequence::toString) == listOf("Li64;", "Z", "Z", "Z", "I", "Lgb4;", "Z")
    }
    // The third flag is n230.d(uid): the chat is My Documents.
    items.hookReturnedObject("move-object/from16 v0, p1", "move/from16 v1, p4") {
        check(it > 1) { "m64.e returns v$it" }
        "invoke-static {v$it, v0, v1}, $hooks->addItem(Ljava/util/ArrayList;Ljava/lang/Object;Z)V"
    }
    val click = mutableClassDefBy("Lg82;").methods.single {
        it.name == "k" && it.parameterTypes.map(CharSequence::toString) == listOf("I", "Ln34;")
    }
    check(click.implementation!!.registerCount >= 5)
    click.addInstructionsWithLabels(0, """
        move-object/from16 v0, p0
        move/from16 v1, p1
        invoke-static {v0, v1}, $hooks->onItem(Ljava/lang/Object;I)Z
        move-result v0
        if-eqz v0, :nezumi_original
        return-void
    """.trimIndent(), ExternalLabel("nezumi_original", click.getInstruction(0)))
    registerHooks(patchId, click)
    registerTouched(patchId, items)
}
