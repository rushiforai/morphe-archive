/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/3769
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Modified by lavinhoque33, 2026-11-24
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.patches.youtube.feed.cardlayout

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

/**
 * Opens a regular video with the command of the tapped element.
 * The parameters are (command, Map), and the map has the view that was tapped.
 */
internal object VideoPlaybackIntentFingerprint : Fingerprint(
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf("L", "Ljava/util/Map;"),
    filters = listOf(
        methodCall(opcode = Opcode.INVOKE_VIRTUAL, parameters = listOf(), returnType = "L"),
        opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
        string("PLAYBACK_START_DESCRIPTOR_MUTATOR", MatchAfterImmediately()),
        string("force_fullscreen"),
        string("VideoPresenterConstants.VIDEO_THUMBNAIL_BITMAP_KEY")
    )
)

/**
 * Runs the command of the watch next response for when the watch page is ready,
 * with the parameters (command, Map, watch next response).
 */
internal object PlayerPopupPanelsFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("L", "Ljava/util/Map;", "L"),
    filters = listOf(
        string(
            "triggered_on_ui_ready",
            location = MatchAfterWithin(6)
        ),
        methodCall(
            smali = "Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;",
            location = MatchAfterWithin(3)
        ),
        methodCall(
            smali = "Ljava/util/Iterator;->hasNext()Z",
            location = MatchAfterWithin(4)
        )
    )
)

/**
 * Runs the command of the watch next response for when the watch page is ready.
 *
 * @param uiReadyCommandMethod Method that runs the command, with the parameters (command, Map, watch next response).
 */
internal class WatchNextUiReadyFingerprint(uiReadyCommandMethod: MethodReference) : Fingerprint(
    returnType = "V",
    parameters = listOf("L"),
    filters = listOf(
        fieldAccess(
            opcode = Opcode.IGET_OBJECT,
            type = uiReadyCommandMethod.parameterTypes[2].toString()
        ),
        string("com.google.android.libraries.youtube.innertube.endpoint.tag"),
        string("sectionListController"),
        fieldAccess(
            opcode = Opcode.IGET_OBJECT,
            type = uiReadyCommandMethod.definingClass
        ),
        methodCall(
            reference = uiReadyCommandMethod,
            location = MatchAfterWithin(2)
        )
    )
)

/**
 * toString of the spacing above and below a list item, which the lists add with an item decoration.
 * Not available on 20.29 and older.
 */
internal object DividerInfoToStringFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
    filters = listOf(
        string("DividerInfo(topPadding=")
    )
)

/**
 * Returns the spacing of a list item, or null if the item has no spacing.
 *
 * @param dividerInfoType Class of [DividerInfoToStringFingerprint].
 */
internal class DividerInfoLookupFingerprint(dividerInfoType: String) : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = dividerInfoType,
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(
        methodCall(
            definingClass = "Ljava/util/HashMap;",
            name = "get"
        )
    )
)

/**
 * Sets the spacing above and below the view of a list item, which is looked up with the item of the view.
 *
 * @param dividerInfoLookupMethod Method of [DividerInfoLookupFingerprint].
 */
internal class DividerItemOffsetsFingerprint(dividerInfoLookupMethod: MethodReference) : Fingerprint(
    returnType = "V",
    parameters = listOf(
        "Landroid/graphics/Rect;",
        "Landroid/view/View;",
        "Landroid/support/v7/widget/RecyclerView;",
        "L"
    ),
    filters = listOf(
        methodCall(reference = dividerInfoLookupMethod)
    )
)

/**
 * The descriptor stores separate row and column gaps. Follow the fields read after their labels.
 * The descriptor is absent on 21.13 and older.
 */
internal object SectionLayoutDescriptorToStringFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
    filters = listOf(
        string("SectionLayoutDescriptor(columnCount="),
        fieldAccess(opcode = Opcode.IGET, type = "I", location = MatchAfterWithin(4)),
        string(", rowGapDp=", location = MatchAfterWithin(4)),
        fieldAccess(opcode = Opcode.IGET, type = "F", location = MatchAfterWithin(4)),
    ),
)

/**
 * The flow layout's row gap provider reads the descriptor for an adapter position. Its other gap
 * lookup reads the default descriptor for the same list.
 */
internal class SectionRowGapLookupFingerprint(rowGap: FieldReference) : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "I",
    parameters = listOf("I"),
    filters = listOf(
        fieldAccess(reference = rowGap, opcode = Opcode.IGET),
        opcode(Opcode.FLOAT_TO_INT, MatchAfterImmediately()),
    ),
)

/**
 * List item of an element, which keeps the bytes of the element.
 */
internal object ElementItemConstructorFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    returnType = "V",
    parameters = listOf("L"),
    filters = listOf(
        methodCall(
            opcode = Opcode.INVOKE_STATIC,
            returnType = "[B"
        ),
        fieldAccess(
            opcode = Opcode.IPUT_OBJECT,
            type = "[B",
            location = MatchAfterWithin(1)
        ),
        opcode(Opcode.CONST_4, MatchAfterImmediately()),
        opcode(Opcode.IPUT_OBJECT, MatchAfterImmediately()),
        opcode(Opcode.RETURN_VOID, MatchAfterImmediately())
    )
)


/**
 * Finishes a shared element transition of the Elements library. The manager of the transitions is the class
 * with the tag "ContinuityAnimationManager", which zooms the picture of a tapped element, such as the avatar of
 * a feed video, into the page that the element opens. Not available on 21.13 and older.
 */
internal object ContinuityAnimationFinishFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Landroid/view/View;", "Ljava/lang/String;"),
    filters = listOf(
        string("ContinuityAnimationManager"),
        string("finishTransition: ")
    )
)

/**
 * Remembers the tapped element that starts a transition of the manager, and forgets it after 5 seconds.
 * The transition is only started when the target page finds this element.
 *
 * @param managerType Class of [ContinuityAnimationFinishFingerprint].
 */
internal class ContinuityAnimationSourceFingerprint(managerType: String) : Fingerprint(
    definingClass = managerType,
    returnType = "V",
    parameters = listOf("L"),
    filters = listOf(
        methodCall(smali = "Landroid/os/Handler;->removeCallbacks(Ljava/lang/Runnable;)V"),
        literal(5000L),
        methodCall(smali = "Landroid/os/Handler;->postDelayed(Ljava/lang/Runnable;J)Z")
    )
)
