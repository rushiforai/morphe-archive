package app.lowmist.patches.telegramx.misc.menu

import app.lowmist.patches.telegramx.misc.extension.sharedExtensionPatch
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.registersUsed

private const val CHAT_CLASS = $$"Lorg/drinkless/tdlib/TdApi$Chat;"
private const val USER_CLASS = $$"Lorg/drinkless/tdlib/TdApi$User;"

/**
 * Adds an item to the menu of chats and profiles.
 * Call this from the execute block of a patch that depends on [menuHookPatch].
 *
 * @param extensionClass A class with an empty constructor that implements MenuItem.
 */
internal fun addMenuItem(extensionClass: String) {
    AddMenuItemsExtensionFingerprint.method.apply {
        addInstructions(
            // Before the return, so the items are in the order the patches are applied.
            instructions.lastIndex,
            """
                new-instance t0, $extensionClass
                invoke-direct { t0 }, $extensionClass-><init>()V
                invoke-interface { p0, t0 }, Ljava/util/List;->add(Ljava/lang/Object;)Z
            """
        )
    }
}

/**
 * Lets MenuHook.java change the menu at the top right of a chat and of the profile of a person.
 */
internal val menuHookPatch = patch {
    dependsOn(sharedExtensionPatch)

    execute {
        fun hookMenu(showMenu: Fingerprint, itemPressed: Fingerprint, dataClass: String) {
            // The open chat or person is a field of the class that creates the menu.
            val dataField = showMenu.originalClassDef.fields.single { it.type == dataClass }

            val call = showMenu.instructionMatches.last()
            val (controller, ids, titles) = call.instruction.registersUsed
            showMenu.method.addInstructions(
                call.index,
                """
                    iget-object t0, v$controller, $dataField
                    invoke-static { v$ids, t0 }, $MENU_EXTENSION_CLASS->addIds([I$dataClass)[I
                    move-result-object v$ids
                    invoke-static { v$titles, t0 }, $MENU_EXTENSION_CLASS->addTitles([Ljava/lang/String;$dataClass)[Ljava/lang/String;
                    move-result-object v$titles
                """
            )

            itemPressed.method.addInstructions(
                0,
                """
                    move-object/from16 t0, p0
                    iget-object t1, t0, $dataField
                    move/from16 t2, p1
                    invoke-static { t2, t0, t1 }, $MENU_EXTENSION_CLASS->onPressed(ILjava/lang/Object;$dataClass)Z
                    move-result t0
                    if-eqz t0, :original
                    return-void
                    :original
                    nop
                """
            )
        }

        hookMenu(ShowChatMenuFingerprint, ChatMenuItemPressedFingerprint, CHAT_CLASS)
        hookMenu(ShowProfileMenuFingerprint, ProfileMenuItemPressedFingerprint, USER_CLASS)
    }
}
