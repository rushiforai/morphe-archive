package app.morphe.patches.reddit.customclients.sync.syncforreddit.ui.swipe

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.returnEarly
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.reddit.customclients.sync.SyncForRedditCompatible
import app.morphe.patches.reddit.customclients.sync.syncforreddit.extension.sharedExtensionPatch
import app.morphe.patches.util.requireExtensionMethods
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

private const val EXTENSION_CLASS_DESCRIPTOR =
    "Lapp/morphe/extension/syncforreddit/ui/swipe/SwipeBack;"

private const val SHOW_METHOD = "showWhatIsBehind(Landroid/app/Activity;)Z"

private const val STOP_METHOD = "stopShowingIt(Landroid/app/Activity;)Z"

private const val WATCH_METHOD = "watch(Landroid/app/Application;)V"

private const val STARTING_METHOD = "startingAnother(Landroid/app/Activity;)V"

private const val ENTERED_METHOD = "entered(Landroid/app/Activity;)V"

private const val SCRIM_METHOD =
    "scrimAtStart(Landroid/widget/FrameLayout;Landroid/graphics/drawable/ColorDrawable;)V"

/**
 * Offers the supported call before Sync reaches for the hidden one, and leaves Sync's own attempt
 * in place behind it for the platforms where it still works.
 *
 * <p>The answer has to go somewhere, and nothing is free at the top of a method. What is free is
 * whatever the method writes into before it ever reads it, and both of these open by filling a
 * register — one with a class, the other with a builder — so that register is borrowed. It is
 * written again by the instruction this returns to, so nothing downstream can tell.
 */
private fun MutableMethod.offerOurOwnFirst(method: String) {
    val first = getInstruction<Instruction>(0)
    val free = (first as? OneRegisterInstruction)?.registerA
        ?: throw PatchException(
            "$name does not open by filling a register, so there is none to answer in",
        )

    addInstructionsWithLabels(
        0,
        """
        invoke-static       { p0 }, $EXTENSION_CLASS_DESCRIPTOR->$method
        move-result         v$free
        if-eqz              v$free, :the_way_it_was
        return-void
        """,
        ExternalLabel("the_way_it_was", first),
    )
}

@Suppress("unused")
val swipeBackPatch = bytecodePatch(
    name = "Show the feed while a post is swiped away",
    description = "Draws the screen behind a post as it is dragged aside, which is otherwise " +
            "left black.",
    default = true
) {
    category("4. Feed")

    dependsOn(sharedExtensionPatch)

    compatibleWith(*SyncForRedditCompatible)

    execute {
        Fingerprint(
            definingClass = EXTENSION_CLASS_DESCRIPTOR,
            name = "isPatchIncluded",
        ).method.returnEarly(true)

        requireExtensionMethods(
            "$EXTENSION_CLASS_DESCRIPTOR->$SHOW_METHOD",
            "$EXTENSION_CLASS_DESCRIPTOR->$STOP_METHOD",
            "$EXTENSION_CLASS_DESCRIPTOR->$WATCH_METHOD",
            "$EXTENSION_CLASS_DESCRIPTOR->$STARTING_METHOD",
            "$EXTENSION_CLASS_DESCRIPTOR->$ENTERED_METHOD",
            "$EXTENSION_CLASS_DESCRIPTOR->$SCRIM_METHOD",
        )

        becomeTranslucentFingerprint.method.offerOurOwnFirst(SHOW_METHOD)
        becomeOpaqueFingerprint.method.offerOurOwnFirst(STOP_METHOD)

        // A subreddit opened in a window of its own is see-through only where the feed is known
        // to be beneath it, which takes knowing what it was opened over -- so the activities are
        // watched from before the first of them exists. Index 0 is reached by every path, and the
        // call takes nothing but the application itself.
        applicationStartsFingerprint.method.addInstruction(
            0,
            "invoke-static { p0 }, $EXTENSION_CLASS_DESCRIPTOR->$WATCH_METHOD",
        )

        // Each change of translucency is a window transition, and two of Sync's landed on the
        // ones that open screens -- see the extension. The first is the opaque window Sync asks
        // for just before it starts another screen: the window is noted as starting, right in
        // front of the call that asks, and the request it makes is declined.
        startsAnotherFingerprint.method.apply {
            val all = implementation!!.instructions.toList()
            val asks = all.indexOfFirst {
                it.getReference<MethodReference>()?.let { called ->
                    called.definingClass == DRAG_ACTIVITY && called.parameterTypes.isEmpty() &&
                        called.returnType == "V"
                } == true
            }
            val window = (all[asks] as FiveRegisterInstruction).registerC
            addInstruction(
                asks,
                "invoke-static { v$window }, $EXTENSION_CLASS_DESCRIPTOR->$STARTING_METHOD",
            )
        }

        // The same opaque window is asked for by Sync's `finish`, which then finishes on the next
        // frame -- so every close was collected into the transition that request started and
        // was never a close of its own. The request is declined the same way.
        val opaque = becomeOpaqueFingerprint.method
        Fingerprint(
            definingClass = DRAG_ACTIVITY,
            name = "finish",
            parameters = emptyList(),
            returnType = "V",
        ).method.apply {
            val all = implementation!!.instructions.toList()
            val asks = all.indexOfFirst {
                it.getReference<MethodReference>()?.let { called ->
                    called.definingClass == opaque.definingClass && called.name == opaque.name &&
                        called.parameterTypes == opaque.parameterTypes
                } == true
            }
            if (asks < 0) throw PatchException("Sync's finish no longer asks to be opaque")
            val window = (all[asks] as FiveRegisterInstruction).registerC
            addInstruction(
                asks,
                "invoke-static { v$window }, $EXTENSION_CLASS_DESCRIPTOR->$STARTING_METHOD",
            )
        }

        // The second is the window asking to be see-through while it is still entering. Android
        // says when an entry is over through `onEnterAnimationComplete`, which none of Sync's
        // screens override, so the drag activity both kinds of screen share is given one.
        val dragActivity = mutableClassDefBy(DRAG_ACTIVITY)
        if (dragActivity.methods.any { it.name == "onEnterAnimationComplete" }) {
            throw PatchException("Sync's drag activity already says when its entry is over")
        }
        dragActivity.methods.add(
            ImmutableMethod(
                DRAG_ACTIVITY,
                "onEnterAnimationComplete",
                emptyList(),
                "V",
                AccessFlags.PUBLIC.value,
                null,
                null,
                MutableMethodImplementation(1),
            ).toMutable().apply {
                addInstructions(
                    0,
                    """
                    invoke-super { p0 }, ${dragActivity.superclass}->onEnterAnimationComplete()V
                    invoke-static { p0 }, $EXTENSION_CLASS_DESCRIPTOR->$ENTERED_METHOD
                    return-void
                    """,
                )
            },
        )
        // The shade a drag lays behind the screen is opaque black until the drag first moves:
        // Sync works its alpha out only as the screen scrolls, and puts it behind the screen as
        // the drag starts. A window that is see-through therefore showed a black band for a
        // frame or two before the screen beneath. Its alpha is settled before it goes behind.
        Fingerprint(
            returnType = "V",
            parameters = emptyList(),
            strings = listOf("Starting drag"),
        ).method.apply {
            val at = instructions.indexOfFirst {
                it.getReference<MethodReference>()?.name == "setBackgroundDrawable"
            }
            if (at < 0) {
                throw PatchException("A drag no longer puts a shade behind the screen")
            }
            val call = getInstruction<FiveRegisterInstruction>(at)
            addInstruction(
                at,
                "invoke-static { v${call.registerC}, v${call.registerD} }, " +
                    "$EXTENSION_CLASS_DESCRIPTOR->$SCRIM_METHOD",
            )
        }
    }
}
