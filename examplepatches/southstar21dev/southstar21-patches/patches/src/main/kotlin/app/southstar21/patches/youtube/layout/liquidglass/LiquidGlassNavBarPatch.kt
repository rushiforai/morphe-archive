package app.southstar21.patches.youtube.layout.liquidglass

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.southstar21.patches.youtube.misc.extension.requireMicroGSupport
import app.southstar21.patches.youtube.misc.extension.youTubeSharedExtensionPatch
import app.southstar21.patches.youtube.misc.flags.hookFlagReads
import app.southstar21.patches.youtube.misc.flags.hookSizeReads
import app.southstar21.patches.youtube.shared.Constants.COMPATIBILITY_YOUTUBE
import app.southstar21.util.markExtensionIncluded
import app.southstar21.util.reportHook
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private const val PATCH_NAME = "Liquid Glass navigation bar"
private const val EXTENSION_CLASS = "Lapp/southstar21/extension/youtube/bar/NavigationBarPatch;"

/** What Morphe Patches do with the bar, in their extension. */
private const val MORPHE_BAR_CLASS = "Lapp/morphe/extension/youtube/patches/NavigationBarPatch;"

@Suppress("unused")
val youTubeLiquidGlassNavBarPatch = bytecodePatch(
    name = PATCH_NAME,
    description = "Turns the bottom tab bar into a floating bar the pages scroll behind: Solid, iOS 26 style " +
        "Liquid Glass or Material 3 Expressive, picked in southstar21 Patches at the top of YouTube's settings. " +
        "Requires Morphe Patches with MicroG support, applied together in Expert mode.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE)

    dependsOn(youTubeSharedExtensionPatch)

    execute {
        BarRoomFingerprint.method.addInstructions(
            0,
            """
                invoke-static/range { p1 .. p2 }, $EXTENSION_CLASS->onRoom(IZ)V
            """,
        )

        // Lists, players and messages read the bar's height by themselves, the bar and what slides it keep it.
        if (hookSizeReads(resourceId(ResourceType.DIMEN, BAR_HEIGHT_SIZE), HEIGHT_HOOK) == 0) {
            throw PatchException("YouTube doesn't read $BAR_HEIGHT_SIZE")
        }
        val setHeight = BarHeightFingerprint.method
        val height = setHeight.getInstruction<ReferenceInstruction>(
            BarHeightFingerprint.instructionMatches.first().index,
        ).reference as FieldReference
        if (BarSetUpFingerprint.method.hookFieldWrites { it.toString() == height.toString() } == 0) {
            throw PatchException("YouTube's bar doesn't get a height")
        }
        val slide = BarSlideFingerprint.instructionMatches.last().getInstruction<ReferenceInstruction>().reference.toString()
        BarSlideFingerprint.method.hookFieldWrites { it.toString() == slide }
        mutableClassDefBy(EXTENSION_CLASS).methods.single { it.name == "setBarHeight" }.addInstructions(
            0,
            """
                check-cast p0, $PIVOT_BAR
                iput p1, p0, $height
                invoke-virtual { p0 }, $setHeight
            """,
        )

        // The mini player and messages stand on the bar: they go down when it hides itself.
        val setBottomHeight = BottomHeightFingerprint.method
        setBottomHeight.addInstructions(
            0,
            """
                invoke-static/range { p0 .. p2 }, $EXTENSION_CLASS->bottomHeight(Ljava/lang/Object;Ljava/lang/Enum;I)I
                move-result p2
            """,
        )
        mutableClassDefBy(EXTENSION_CLASS).methods.single { it.name == "setBottomHeight" }.addInstructions(
            0,
            """
                check-cast p0, ${setBottomHeight.definingClass}
                check-cast p1, ${setBottomHeight.parameterTypes.first()}
                invoke-virtual { p0, p1, p2 }, $setBottomHeight
            """,
        )

        // Ours follows the lists themselves.
        ListScrolledFingerprint.method.addInstruction(
            0,
            "invoke-static { p0, p2 }, $EXTENSION_CLASS->onListScrolled(Landroid/view/View;I)V",
        )

        // YouTube's own sliding away while scrolling: ours has its own way of making room.
        val slop = FeedScrolledFingerprint.matchOrNull()
        slop?.method?.apply {
            val index = slop.instructionMatches.last().index
            val register = getInstruction<OneRegisterInstruction>(index).registerA
            addInstructions(
                index + 1,
                """
                    invoke-static/range { v$register .. v$register }, $EXTENSION_CLASS->hidesAfter(I)I
                    move-result v$register
                """,
            )
        }
        reportHook(PATCH_NAME, "hiding while scrolling", slop != null, "YouTube's feeds scroll differently")

        markExtensionIncluded(EXTENSION_CLASS)
    }

    // After every patch, so these come after what Morphe Patches do with the same flags.
    finalize {
        requireMicroGSupport()

        // First of all, whatever other patches do with a touch: nobody touches a bar they don't see.
        BarTouchFingerprint.method.addInstructionsWithLabels(
            0,
            """
                invoke-static/range { p0 .. p0 }, $EXTENSION_CLASS->takesTouches(Landroid/view/View;)Z
                move-result v0
                if-nez v0, :takes
                const/4 v0, 0x0
                return v0
                :takes
                nop
            """,
        )

        // Morphe Patches slide the bar away themselves, whenever any list scrolls. They hear of it through us, in
        // their own method: whichever bundle comes first, it's there by now.
        val scrolled = mutableClassDefByOrNull(MORPHE_BAR_CLASS)?.methods?.singleOrNull {
            it.name == "onListScrolled" && it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/view/View;", "I")
        }
        scrolled?.addInstructions(
            0,
            """
                invoke-static/range { p1 .. p1 }, $EXTENSION_CLASS->scrolledBy(I)I
                move-result p1
            """,
        )
        reportHook(PATCH_NAME, "Morphe Patches hiding the bar", scrolled != null, "Morphe Patches hide the bar differently")

        fun hook(name: String, flag: Long, hook: String, required: Boolean) {
            val reads = hookFlagReads(flag, hook)
            reportHook(PATCH_NAME, name, reads > 0, "YouTube doesn't read flag $flag")
            if (required && reads == 0) throw PatchException("YouTube doesn't read flag $flag ($name)")
        }
        hook("pages behind the bar", PAGES_BEHIND_BAR_FLAG, "$EXTENSION_CLASS->pagesBehindBar(Z)Z", true)
        hook("see-through style", TRANSLUCENT_STYLE_FLAG, "$EXTENSION_CLASS->translucentStyle(Z)Z", true)
        hook("frosted background", FROSTED_BACKGROUND_FLAG, "$EXTENSION_CLASS->frostedBackground(Z)Z", false)
        hook("system buttons", COVERS_SYSTEM_BUTTONS_FLAG, "$EXTENSION_CLASS->coversSystemButtons(Z)Z", false)
    }
}

private const val HEIGHT_HOOK = "$EXTENSION_CLASS->barHeight(I)I"

/** Passes what is written to the int fields [wanted] through the height hook, on every way there. Returns how many. */
private fun MutableMethod.hookFieldWrites(wanted: (FieldReference) -> Boolean): Int {
    val writes = instructions.withIndex().filter { (_, instruction) ->
        instruction.opcode == Opcode.IPUT && wanted((instruction as ReferenceInstruction).reference as FieldReference)
    }.toList()
    writes.asReversed().forEach { (index, instruction) ->
        val write = instruction as TwoRegisterInstruction
        // The write itself is replaced, so the branches to it run this too.
        replaceInstruction(index, "invoke-static/range { v${write.registerA} .. v${write.registerA} }, $HEIGHT_HOOK")
        addInstructions(
            index + 1,
            """
                move-result v${write.registerA}
                iput v${write.registerA}, v${write.registerB}, ${(instruction as ReferenceInstruction).reference}
            """,
        )
    }
    return writes.size
}
