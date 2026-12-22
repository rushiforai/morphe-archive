package app.ahmedyarub.patches.instagram.stories

import app.ahmedyarub.patches.shared.Constants.COMPATIBILITY_INSTAGRAM
import app.morphe.library.instagram.patches.instagramExtensionPatch
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.util.getReference
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private const val STORY_VIEWER = "Linstagram/features/stories/fragment/ReelViewerFragment;"
private const val EXTENSION = "Lapp/ahmedyarub/extension/instagram/FloatingKeyboard;"

/** The story viewer's keyboard callback: (height, whether the reply panel is opaque at once). */
private object KeyboardHeightChangedFingerprint : Fingerprint(
    definingClass = STORY_VIEWER,
    returnType = "V",
    parameters = listOf("I", "Z"),
)

private object StoryViewCreatedFingerprint : Fingerprint(
    definingClass = STORY_VIEWER,
    name = "onViewCreated",
)

private object CallbackStubFingerprint : Fingerprint(
    definingClass = EXTENSION,
    name = "onKeyboardHeightChanged",
)

@Suppress("unused")
val floatingKeyboardRepliesPatch = bytecodePatch(
    name = "Story replies with floating keyboard",
    description = "Opens the story reply box, with its emoji reactions and send button, when the keyboard is floating.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    dependsOn(instagramExtensionPatch)

    execute {
        val callback = KeyboardHeightChangedFingerprint.method

        // The callback takes the keyboard for open when it is taller than this, the navigation
        // bar's height. It is the first static int the callback reads.
        val closedHeight = callback.instructions.firstOrNull { it.opcode == Opcode.SGET }
            ?.getReference<FieldReference>()
            ?.takeIf { it.type == "I" }
            ?: throw PatchException("The keyboard callback compares the height with no static int")
        // Two locals are used below, on entry, where none holds a value yet.
        if (callback.implementation!!.registerCount - 3 < 2) {
            throw PatchException("The keyboard callback has too few registers")
        }

        callback.addInstructions(
            0,
            """
                move/from16 v0, p1
                sget v1, $closedHeight
                invoke-static { v0, v1 }, $EXTENSION->keyboardHeight(II)I
                move-result v0
                move/from16 p1, v0
                move/from16 v0, p2
                invoke-static { v0 }, $EXTENSION->showAtOnce(Z)Z
                move-result v0
                move/from16 p2, v0
            """,
        )

        CallbackStubFingerprint.method.addInstructions(
            0,
            """
                check-cast p0, $STORY_VIEWER
                invoke-virtual { p0, p1, p2 }, $STORY_VIEWER->${callback.name}(IZ)V
                return-void
            """,
        )

        StoryViewCreatedFingerprint.method.addInstructions(
            0,
            "invoke-static/range { p0 .. p1 }, $EXTENSION->watch(Ljava/lang/Object;Landroid/view/View;)V",
        )
    }
}
