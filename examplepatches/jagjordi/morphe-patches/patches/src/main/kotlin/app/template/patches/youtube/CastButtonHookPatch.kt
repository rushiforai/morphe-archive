package app.template.patches.youtube

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.template.patches.shared.Constants.YOUTUBE_COMPATIBILITY
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import java.util.logging.Logger

private const val HELPER = "Lapp/template/extension/extension/CastButton;"

private const val MEDIA_ROUTE_BUTTON = "Landroidx/mediarouter/app/MediaRouteButton;"
private const val MDX_MEDIA_ROUTE_BUTTON =
    "Lcom/google/android/libraries/youtube/mdx/mediaroute/MdxMediaRouteButton;"
private const val MDX_ENTRY_POINT_BUTTON =
    "Lcom/google/android/libraries/youtube/mdx/mediaroute/entrypoint/MdxEntryPointButton;"

// The Cast button of the toolbar and of the player. Its click decides between the Cast
// dialog, the connected device dialog and a few promotions.
val CastButtonPerformClickFingerprint = Fingerprint(
    definingClass = MDX_MEDIA_ROUTE_BUTTON,
    name = "performClick",
    returnType = "Z",
    parameters = listOf(),
)

// The Cast button the app uses in newer layouts is an image view. The method that attaches
// it to the controller installs a click listener through the superclass, as the button
// overrides setOnClickListener to only remember the listener of its owner.
val CastEntryPointSetListenerFingerprint = Fingerprint(
    definingClass = MDX_ENTRY_POINT_BUTTON,
    returnType = "V",
    parameters = listOf("L"),
    filters = listOf(
        opcode(Opcode.NEW_INSTANCE),
        methodCall(opcode = Opcode.INVOKE_SUPER, name = "setOnClickListener"),
    ),
)

// The controller of every Cast button asks the media router if a Cast device is available
// and shows or hides the buttons when the answer differs from the value it stored.
val CastButtonAvailabilityFingerprint = Fingerprint(
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        // MediaRouter.isRouteAvailable(selector, flags)
        methodCall(
            opcode = Opcode.INVOKE_STATIC,
            parameters = listOf("L", "I"),
            returnType = "Z",
        ),
        opcode(Opcode.MOVE_RESULT, location = MatchAfterImmediately()),
        // The stored value.
        fieldAccess(
            definingClass = "this",
            type = "Z",
            opcode = Opcode.IGET_BOOLEAN,
            location = MatchAfterImmediately(),
        ),
    ),
    custom = { _, classDef ->
        classDef.methods.any { it.parameterTypes.singleOrNull()?.toString() == MEDIA_ROUTE_BUTTON } &&
            classDef.methods.any { it.parameterTypes.singleOrNull()?.toString() == MDX_ENTRY_POINT_BUTTON }
    },
)

// The playback service stores the id of the video of every video stage event. The Morphe
// YouTube patches hook the same method right after the id is read, so the store is allowed
// to be some instructions away, and the hook of this patch goes after the store to leave
// the instructions those patches match untouched.
val VideoStageVideoIdFingerprint = Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL, AccessFlags.DECLARED_SYNCHRONIZED),
    returnType = "V",
    parameters = listOf("L"),
    filters = listOf(
        methodCall(opcode = Opcode.INVOKE_INTERFACE, parameters = listOf(), returnType = "Ljava/lang/String;"),
        opcode(Opcode.MOVE_RESULT_OBJECT, location = MatchAfterImmediately()),
        fieldAccess(
            definingClass = "this",
            type = "Ljava/lang/String;",
            opcode = Opcode.IPUT_OBJECT,
            location = MatchAfterWithin(40),
        ),
        opcode(Opcode.MONITOR_EXIT, location = MatchAfterImmediately()),
        opcode(Opcode.RETURN_VOID, location = MatchAfterImmediately()),
    ),
    custom = { method, classDef ->
        // Other synchronized listeners end the same way but are far longer.
        classDef.methods.count() in 16..17 &&
            (method.implementation?.instructions?.count() ?: Int.MAX_VALUE) < 100
    },
)

private const val MENU_HELPER = "Lapp/template/extension/extension/CastVideoMenu;"
private const val MESSAGE_LITE = "Lcom/google/protobuf/MessageLite;"
private const val MORPHE_FLYOUT_ACTIONS =
    "Lapp/morphe/extension/youtube/patches/queue/QueueFlyoutActions;"

// The Morphe YouTube patches replace the model of the menu of a video in a list to complete
// their queue items. This extension method of theirs returns the model the app shows.
val MorpheCompleteVideoMenuFingerprint = Fingerprint(
    definingClass = MORPHE_FLYOUT_ACTIONS,
    name = "completeQueueMenu",
    returnType = MESSAGE_LITE,
    parameters = listOf(MESSAGE_LITE),
)

// Extension method of the Morphe YouTube patches that every click on an item of that menu
// passes through. A click runs what it returns in place of the command of the item.
val MorpheVideoMenuItemActionFingerprint = Fingerprint(
    definingClass = MORPHE_FLYOUT_ACTIONS,
    name = "getPlaylistQueueAction",
    returnType = "Ljava/lang/Runnable;",
    parameters = listOf("Ljava/lang/Object;"),
)

// Hooks of the Cast button shared by the patches that add their own targets to it. Tapping
// the button while a video is open shows the entries of the targets that are patched in and
// set up, followed by an entry for the Cast dialog of the app. Each of those patches turns
// its entries on in the extension, so this patch alone changes nothing the user can see.
// The same entries are added to the menu of a video in a list when the Morphe YouTube patches
// are applied as well, through two methods of their extension.
val castButtonHookPatch = bytecodePatch(
    description = "Hooks the Cast button for the patches that add targets to it.",
) {
    compatibleWith(YOUTUBE_COMPATIBILITY)

    extendWith("extensions/extension.mpe")

    execute {
        val logger = Logger.getLogger("Cast button")

        // Show the list instead of the Cast dialog. The list has an entry for the dialog.
        CastButtonPerformClickFingerprint.method.addInstructionsWithLabels(
            0,
            """
                invoke-static/range { p0 .. p0 }, $HELPER->onCastButtonClick(Landroid/view/View;)Z
                move-result v0
                if-eqz v0, :open_cast_dialog
                return v0
                :open_cast_dialog
                nop
            """,
        )

        // The extension sets a long click listener on new buttons.
        CastButtonPerformClickFingerprint.classDef.methods.filter { it.name == "<init>" }.forEach { constructor ->
            val returnIndex = constructor.instructions.indexOfLast { it.opcode == Opcode.RETURN_VOID }
            constructor.addInstruction(
                returnIndex,
                "invoke-static/range { p0 .. p0 }, $HELPER->onCastButtonCreated(Landroid/view/View;)V",
            )
        }

        // Not every version has the image view button or reaches it the same way, and the
        // media route button above is the one the player uses, so this hook is optional.
        CastEntryPointSetListenerFingerprint.matchOrNull()?.let {
            val setListenerIndex = it.instructionMatches.last().index
            val setListener = it.method.getInstruction<FiveRegisterInstruction>(setListenerIndex)
            val buttonRegister = setListener.registerC
            val listenerRegister = setListener.registerD

            it.method.addInstructions(
                setListenerIndex,
                """
                    invoke-static { v$buttonRegister, v$listenerRegister }, $HELPER->wrapClickListener(Landroid/view/View;Landroid/view/View${'$'}OnClickListener;)Landroid/view/View${'$'}OnClickListener;
                    move-result-object v$listenerRegister
                """,
            )
        } ?: logger.warning("The image view Cast button was not found, it keeps its usual click")

        // Show the Cast button without a Cast device, as the targets do not have to be one.
        CastButtonAvailabilityFingerprint.matchOrNull()?.let {
            val availableRegister =
                it.method.getInstruction<OneRegisterInstruction>(it.instructionMatches[1].index).registerA

            // Other code paths that decide the value also jump to this instruction.
            it.method.addInstructionsAtControlFlowLabel(
                it.instructionMatches[2].index,
                """
                    invoke-static { v$availableRegister }, $HELPER->isCastButtonAvailable(Z)Z
                    move-result v$availableRegister
                """,
            )
        } ?: logger.warning("The Cast availability check was not found, the Cast button is only shown with a Cast device on the network")

        // The extension prefers the video information of the Morphe YouTube patches when they
        // are in the app, so without this hook the patch still works together with them.
        VideoStageVideoIdFingerprint.matchOrNull()?.let {
            val videoIdRegister =
                it.method.getInstruction<OneRegisterInstruction>(it.instructionMatches[1].index).registerA

            it.method.addInstruction(
                it.instructionMatches[2].index + 1,
                "invoke-static { v$videoIdRegister }, $HELPER->setVideoId(Ljava/lang/String;)V",
            )
        } ?: logger.warning("The video id hook was not found, the Morphe YouTube patches are needed to know the open video")

        // The menu of a video in a list. The methods are only in the app when the Morphe
        // patches with the native queue were applied before this patch.
        val completeMenu = MorpheCompleteVideoMenuFingerprint.matchOrNull()
        val itemAction = MorpheVideoMenuItemActionFingerprint.matchOrNull()
        if (completeMenu == null || itemAction == null) {
            logger.warning("The Morphe native queue patch was not found, the entries are not added to the menu of videos in lists")
        } else {
            // Every model the method returns goes through the extension, also the original.
            completeMenu.method.apply {
                instructions.withIndex()
                    .filter { it.value.opcode == Opcode.RETURN_OBJECT }
                    .map { it.index }
                    .reversed()
                    .forEach { returnIndex ->
                        val register = getInstruction<OneRegisterInstruction>(returnIndex).registerA
                        addInstructionsAtControlFlowLabel(
                            returnIndex,
                            """
                                invoke-static/range { v$register .. v$register }, $MENU_HELPER->addItems(Ljava/lang/Object;)Ljava/lang/Object;
                                move-result-object v$register
                                check-cast v$register, $MESSAGE_LITE
                            """,
                        )
                    }
            }

            itemAction.method.addInstructionsWithLabels(
                0,
                """
                    invoke-static/range { p0 .. p0 }, $MENU_HELPER->getItemAction(Ljava/lang/Object;)Ljava/lang/Runnable;
                    move-result-object v0
                    if-eqz v0, :not_a_cast_item
                    return-object v0
                    :not_a_cast_item
                    nop
                """,
            )
        }
    }
}
