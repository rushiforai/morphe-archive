package app.lowmist.patches.telegramx.misc.menu

import app.lowmist.patches.telegramx.misc.extension.sharedExtensionPatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.patch

/**
 * Adds an item to the menu of messages.
 * Call this from the execute block of a patch that depends on [messageMenuHookPatch].
 *
 * @param extensionClass A class with an empty constructor that implements MessageMenuItem.
 */
internal fun addMessageMenuItem(extensionClass: String) {
    AddMessageMenuItemsExtensionFingerprint.method.apply {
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
 * Lets MessageMenuHook.java change the menu that opens when a message is tapped.
 */
internal val messageMenuHookPatch = patch {
    dependsOn(sharedExtensionPatch)

    execute {
        ShowMessageMenuFingerprint.let {
            val messageField = it.instructionMatches.single().fieldReference

            // Parameters: message, ids, titles, icons, two values for the items, and if it's the menu of "More".
            it.method.addInstructions(
                0,
                """
                    move-object/from16 t0, p1
                    iget-object t0, t0, $messageField
                    move/from16 t1, p7
                    invoke-static { t0, t1 }, $MESSAGE_MENU_EXTENSION_CLASS->onOpen(${MESSAGE_CLASS}Z)V
                    invoke-static/range { p2 .. p2 }, $MESSAGE_MENU_EXTENSION_CLASS->addIds([I)[I
                    move-result-object p2
                    invoke-static/range { p3 .. p3 }, $MESSAGE_MENU_EXTENSION_CLASS->addTitles([Ljava/lang/String;)[Ljava/lang/String;
                    move-result-object p3
                    invoke-static/range { p4 .. p4 }, $MESSAGE_MENU_EXTENSION_CLASS->addIcons([I)[I
                    move-result-object p4
                """
            )
        }

        MessageMenuItemPressedFingerprint.method.addInstructions(
            0,
            """
                invoke-static/range { p2 .. p2 }, $MESSAGE_MENU_EXTENSION_CLASS->onPressed(I)Z
                move-result t0
                if-eqz t0, :original
                return t0
                :original
                nop
            """
        )
    }
}
