package io.github.jordanwoodson.patches.rumble.player

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import io.github.jordanwoodson.patches.rumble.fold.VIDEO_DETAILS
import io.github.jordanwoodson.patches.rumble.shared.RUMBLE
import io.github.jordanwoodson.patches.rumble.shared.RUMBLE_REMOTE
import io.github.jordanwoodson.patches.rumble.shared.enumConstant
import io.github.jordanwoodson.patches.rumble.shared.enumWith
import io.github.jordanwoodson.patches.rumble.shared.overwrittenNext
import io.github.jordanwoodson.patches.rumble.shared.requireNoBranchTo
import io.github.jordanwoodson.patches.rumble.shared.singleMethod
import io.github.jordanwoodson.patches.rumble.shared.videoPage
import io.github.jordanwoodson.patches.shared.Locators
import io.github.jordanwoodson.patches.shared.addInstructions
import io.github.jordanwoodson.patches.shared.addInstructionsWithLabels
import io.github.jordanwoodson.patches.shared.bridge
import io.github.jordanwoodson.patches.shared.compose.calls
import io.github.jordanwoodson.patches.shared.compose.parameters
import io.github.jordanwoodson.patches.shared.compose.staticFieldReads
import io.github.jordanwoodson.patches.shared.invokeStatic
import io.github.jordanwoodson.patches.shared.thisRegister

private const val COLLAPSE = "lurkCollapse"

/**
 * Back on a display that can't turn (issue #145, a TV box): a phone-class device opens a video in full screen when
 * it is in landscape, and Rumble's way out of full screen is to ask for portrait and wait for the display to turn.
 * Where that never happens, Back did nothing at all. The view model's Back asks the extension first, which closes
 * the page to the mini player once the display is known to stay in landscape. The method that picks the player's
 * screen type from the orientation then has to say "mini player" for the closed page instead of "full screen".
 */
internal fun BytecodePatchContext.leaveFixedLandscape() {
    val page = videoPage()
    val viewModel = mutableClassDefBy(VIDEO_DETAILS)

    // Back: closes the chat's or description's popup, else leaves full screen, else closes the page to the mini
    // player with setPlace(Collapsed), else more. The only method without parameters that asks for full screen and
    // sets that place.
    fun MethodReference.takes(type: String) =
        definingClass == VIDEO_DETAILS && returnType == "V" && parameterTypes.map(CharSequence::toString) == listOf(type)
    val back = viewModel.singleMethod("video page Back") { method ->
        method.parameterTypes.isEmpty() && method.returnType == "V" && method.calls(page.fullScreen) &&
            method.staticFieldReads().any { it.toString() == page.collapsed } &&
            method.implementation!!.instructions.any {
                ((it as? ReferenceInstruction)?.reference as? MethodReference)?.takes(page.placeType) == true
            }
    }
    val code = back.implementation!!.instructions.toList()
    val setPlace = code.mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
        .filter { it.takes(page.placeType) }.map { it.name }.distinct().singleOrNull()
        ?: throw RUMBLE.error("the video page's Back no longer sets the page's place through one method")
    // isFullScreen(), its result, the check, then setFullScreen(false) and return.
    val asks = code.indices.filter { (code[it] as? ReferenceInstruction)?.reference.toString() == page.fullScreen }
    val ask = asks.singleOrNull() ?: throw RUMBLE.error("the video page's Back asks for full screen ${asks.size} times")
    val fullScreen = (code[ask + 1] as? OneRegisterInstruction)?.registerA
    val leaves = code.drop(ask + 3).take(3)
    if (code[ask + 1].opcode != Opcode.MOVE_RESULT || code[ask + 2].opcode != Opcode.IF_EQZ ||
        (code[ask + 2] as OneRegisterInstruction).registerA != fullScreen || leaves[0].opcode != Opcode.CONST_4 ||
        ((leaves[1] as? ReferenceInstruction)?.reference as? MethodReference)?.takes("Z") != true ||
        leaves[2].opcode != Opcode.RETURN_VOID
    ) {
        throw RUMBLE.error("the video page's Back no longer leaves full screen the way the patch expects")
    }
    back.requireNoBranchTo(ask + 3, "leaving full screen in the video page's Back")
    val scratch = back.overwrittenNext(ask + 3)
    back.addInstructionsWithLabels(
        ask + 3,
        """
            ${invokeStatic("$RUMBLE_REMOTE->onFullScreenBack(Ljava/lang/Object;)Z", back.thisRegister())}
            move-result v$scratch
            if-eqz v$scratch, :leave
            return-void
        """,
        ExternalLabel("leave", back.getInstruction(ask + 3)),
    )

    // The screen type by orientation: PIP, else FULL_SCREEN_LANDSCAPE in landscape, else MINIMIZED or EMBEDDED by
    // the page's place, with the full screen flag to match. It asks isLandscape(orientation) once.
    val screenType = enumWith("EMBEDDED", "FULL_SCREEN_LANDSCAPE", "FULL_SCREEN_PORTRAIT", "MINIMIZED")
    val types = listOf("PIP", "FULL_SCREEN_LANDSCAPE", "MINIMIZED", "EMBEDDED").map { screenType.enumConstant(it) }
    val updateType = viewModel.singleMethod("video page screen type update") { method ->
        AccessFlags.PRIVATE.isSet(method.accessFlags) && method.parameterTypes.isEmpty() && method.returnType == "V" &&
            method.staticFieldReads().map { it.toString() }.containsAll(types)
    }
    val update = updateType.implementation!!.instructions.toList()
    val landscapes = update.indices.filter { index ->
        val call = (update[index] as? ReferenceInstruction)?.reference as? MethodReference ?: return@filter false
        update[index].opcode == Opcode.INVOKE_DIRECT && call.definingClass == VIDEO_DETAILS && call.returnType == "Z" &&
            call.parameterTypes.map(CharSequence::toString) == listOf("I")
    }
    val landscape = landscapes.singleOrNull()
        ?: throw RUMBLE.error("the screen type update asks for the orientation ${landscapes.size} times")
    val isLandscape = viewModel.singleMethod("landscape check") {
        it.name == ((update[landscape] as ReferenceInstruction).reference as MethodReference).name && it.parameters() == listOf("I")
    }
    val two = isLandscape.implementation!!.instructions.any {
        it.opcode == Opcode.CONST_4 && (it as NarrowLiteralInstruction).narrowLiteral == 2
    }
    if (!two || update[landscape + 1].opcode != Opcode.MOVE_RESULT) {
        throw RUMBLE.error("the screen type update no longer asks whether the orientation is landscape")
    }
    val self = (update[landscape] as FiveRegisterInstruction).registerC
    val answer = (update[landscape + 1] as OneRegisterInstruction).registerA
    updateType.addInstructions(
        landscape + 2,
        """
            ${invokeStatic("$RUMBLE_REMOTE->landscape(Ljava/lang/Object;Z)Z", self, answer)}
            move-result v$answer
        """,
    )

    // Closing the page: its place, then the screen type, which is private to the view model.
    viewModel.methods.add(
        ImmutableMethod(
            VIDEO_DETAILS,
            COLLAPSE,
            listOf(ImmutableMethodParameter("Ljava/lang/Object;", null, null)),
            "V",
            AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
            null,
            null,
            MutableMethodImplementation(2),
        ).toMutable().apply {
            addInstructions(
                0,
                """
                    check-cast p0, $VIDEO_DETAILS
                    sget-object v0, ${page.collapsed}
                    invoke-virtual { p0, v0 }, $VIDEO_DETAILS->$setPlace(${page.placeType})V
                    invoke-direct { p0 }, $VIDEO_DETAILS->${updateType.name}()V
                    return-void
                """,
            )
        },
    )
    bridge(RUMBLE_REMOTE, "collapse", "invoke-static { p0 }, $VIDEO_DETAILS->$COLLAPSE(Ljava/lang/Object;)V\nreturn-void")
    bridge(
        RUMBLE_REMOTE,
        "fullScreen",
        "${page.readState}\ninvoke-virtual { v0 }, ${page.fullScreen}\nmove-result v0\nreturn v0",
        locals = 1,
    )
    bridge(
        RUMBLE_REMOTE,
        "collapsed",
        "${page.readState}\ninvoke-virtual { v0 }, ${page.place}\nmove-result-object v0\n" +
            "instance-of v0, v0, ${page.collapsedType}\nreturn v0",
        locals = 1,
    )
    Locators.record("rumble.remote_keys.page_back", back)
    Locators.record("rumble.remote_keys.screen_type_update", updateType)
}
