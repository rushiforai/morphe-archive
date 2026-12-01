package app.template.patches.youtube

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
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

private const val HELPER = "Lapp/template/extension/extension/TubeBeamCast;"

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

@Suppress("unused")
val tubeBeamCastPatch = bytecodePatch(
    name = "TubeBeam Cast",
    description = "Adds TubeBeam to the Cast button. With the TubeBeam app installed, tapping " +
        "the Cast button while a video is open offers to send the video to SmartTube on an " +
        "Android TV or to add it to the queue of the TV, next to the usual Cast dialog. The " +
        "Cast button is also shown when no Cast device is on the network.",
    default = false,
) {
    compatibleWith(YOUTUBE_COMPATIBILITY)

    extendWith("extensions/extension.mpe")

    execute {
        val logger = Logger.getLogger("TubeBeam Cast")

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

        // Show the Cast button without a Cast device, as the TV does not have to be one.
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
        } ?: logger.warning("The video id hook was not found, the patch needs the Morphe YouTube patches to know the open video")
    }
}
