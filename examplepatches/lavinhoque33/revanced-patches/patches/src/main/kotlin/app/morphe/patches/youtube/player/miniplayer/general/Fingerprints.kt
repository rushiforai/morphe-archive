/*
 * Portions of this file are ported from Morphe:
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 *
 * Modified by lavinhoque33, 2026-12-04
 */

@file:Suppress("SpellCheckingInspection")

package app.morphe.patches.youtube.player.miniplayer.general

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.OpcodesFilter
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.anyInstruction
import app.morphe.patcher.checkCast
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.util.getReference
import app.morphe.patcher.string
import app.morphe.patches.shared.mapping.ResourceType
import app.morphe.patches.shared.mapping.resourceLiteral
import app.morphe.patches.youtube.utils.resourceid.floatyBarTopMargin
import app.morphe.patches.youtube.utils.resourceid.miniplayerMaxSize
import app.morphe.patches.youtube.utils.resourceid.modernMiniPlayerClose
import app.morphe.patches.youtube.utils.resourceid.modernMiniPlayerExpand
import app.morphe.patches.youtube.utils.resourceid.modernMiniPlayerForwardButton
import app.morphe.patches.youtube.utils.resourceid.modernMiniPlayerOverlayActionButton
import app.morphe.patches.youtube.utils.resourceid.modernMiniPlayerRewindButton
import app.morphe.patches.youtube.utils.resourceid.scrimOverlay
import app.morphe.patches.youtube.utils.resourceid.ytOutlinePictureInPictureWhite
import app.morphe.util.containsLiteralInstruction
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.Opcode

// region legacy miniplayer

internal val miniplayerDimensionsCalculatorParentFingerprint = Fingerprint(
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf("L"),
    filters = listOf(literal(floatyBarTopMargin)),
)

/**
 * Matches using the class found in [miniplayerDimensionsCalculatorParentFingerprint].
 */
internal val miniplayerOverrideNoContextFingerprint = Fingerprint(
    classFingerprint = miniplayerDimensionsCalculatorParentFingerprint,
    accessFlags = listOf(AccessFlags.PRIVATE, AccessFlags.FINAL),
    returnType = "Z",
    filters = OpcodesFilter.opcodesToFilters(Opcode.IGET_BOOLEAN), // anchor to insert the instruction
)

internal val miniplayerOverrideFingerprint = Fingerprint(
    returnType = "L",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    filters = listOf(string("appName", StringComparisonType.CONTAINS))
)

internal val miniplayerResponseModelSizeCheckFingerprint = Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "L",
    parameters = listOf("Ljava/lang/Object;", "Ljava/lang/Object;"),
    filters = OpcodesFilter.opcodesToFilters(
        Opcode.RETURN_OBJECT,
        Opcode.CHECK_CAST,
        Opcode.CHECK_CAST,
        Opcode.INVOKE_STATIC,
        Opcode.MOVE_RESULT,
        Opcode.IF_NEZ,
    )
)

// endregion

// region modern miniplayer

internal const val MINIPLAYER_MODERN_FEATURE_KEY = 45622882L

// In later targets this feature flag does nothing and is dead code.
internal const val MINIPLAYER_MODERN_FEATURE_LEGACY_KEY = 45630429L
internal const val MINIPLAYER_DOUBLE_TAP_FEATURE_KEY = 45628823L
internal const val MINIPLAYER_DRAG_DROP_FEATURE_KEY = 45628752L
internal const val MINIPLAYER_HORIZONTAL_DRAG_FEATURE_KEY = 45658112L
internal const val MINIPLAYER_ROUNDED_CORNERS_FEATURE_KEY = 45652224L
internal const val MINIPLAYER_INITIAL_SIZE_FEATURE_KEY = 45640023L
internal const val MINIPLAYER_DISABLED_FEATURE_KEY = 45657015L
internal const val MINIPLAYER_DISABLED_SEARCH_FEATURE_KEY = 45649493L
internal const val MINIPLAYER_ANIMATED_EXPAND_FEATURE_KEY = 45644360L

// If the value of this flag is FALSE, dismissing the miniplayer via swipe down is allowed.
// Currently, only YouTube 19.16.39 requires overriding this flag.
internal const val MINIPLAYER_SWIPE_TO_DISMISS_FEATURE_KEY = 45622882L

internal val miniplayerModernConstructorFingerprint = Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    filters = listOf(literal(45623000L)),
)

/**
 * Matches the animation callback used when horizontal drag moves the miniplayer off-screen.
 */
internal object MiniplayerHorizontalDragPlaybackFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        methodCall(
            opcode = Opcode.INVOKE_VIRTUAL,
            smali = $$"Landroid/animation/ValueAnimator;->addUpdateListener(Landroid/animation/ValueAnimator$AnimatorUpdateListener;)V",
        ),
        opcode(
            opcode = Opcode.NEW_INSTANCE,
            location = MatchAfterWithin(4)
        ),
        methodCall(
            opcode = Opcode.INVOKE_DIRECT,
            name = "<init>",
            location = MatchAfterWithin(4)
        ),
        methodCall(
            opcode = Opcode.INVOKE_VIRTUAL,
            smali = $$"Landroid/animation/ValueAnimator;->addListener(Landroid/animation/Animator$AnimatorListener;)V",
            location = MatchAfterWithin(4)
        ),
        opcode(
            opcode = Opcode.IGET_OBJECT,
            location = MatchAfterWithin(4)
        ),
        methodCall(
            opcode = Opcode.INVOKE_INTERFACE,
            returnType = "Ljava/lang/Object;",
            location = MatchAfterWithin(4)
        )
    )
)

/**
 * Matches the Rect drag method so its previous bounds and screen width fields can be reused.
 * 21.47+ inlines this into a method of another class, so the method signature is not matched.
 */
internal object MiniplayerRectDragFieldsNameFingerprint : Fingerprint(
    filters = listOf(
        opcode(opcode = Opcode.IF_GEZ),
        fieldAccess(
            opcode = Opcode.IGET_OBJECT,
            type = "Landroid/graphics/Rect;",
            location = MatchAfterImmediately()
        ),
        methodCall(
            opcode = Opcode.INVOKE_VIRTUAL,
            smali = "Landroid/graphics/Rect;->width()I",
            location = MatchAfterImmediately()
        ),
        opcode(
            opcode = Opcode.MOVE_RESULT,
            location = MatchAfterImmediately()
        ),
        opcode(
            opcode = Opcode.NEG_INT,
            location = MatchAfterImmediately()
        ),
        opcode(
            opcode = Opcode.GOTO,
            location = MatchAfterImmediately()
        ),
        fieldAccess(
            opcode = Opcode.IGET,
            type = "I",
            location = MatchAfterImmediately()
        )
    )
)

/**
 * Class that positions the floating miniplayer, which is the class that has the method that moves it to a Rect:
 * `reposition(rect) { if (rect.equals(previousRect)) ...; rect.left ... }`.
 * 21.47+ has the Rect drag logic in a method of another class, so that logic does not identify the class.
 */
internal val isInMiniplayerController: (Method, ClassDef) -> Boolean = { _, classDef ->
    classDef.methods.any { method ->
        method.returnType == "V" &&
            method.parameterTypes.singleOrNull() == "Landroid/graphics/Rect;" &&
            AccessFlags.PUBLIC.isSet(method.accessFlags) && AccessFlags.FINAL.isSet(method.accessFlags) &&
            method.implementation?.instructions?.any {
                it.getReference<MethodReference>()?.toString() ==
                    "Landroid/graphics/Rect;->equals(Ljava/lang/Object;)Z"
            } == true
    }
}

internal object MiniplayerHorizontalRepositionFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("Landroid/graphics/Rect;"),
    filters = listOf(
        fieldAccess(
            opcode = Opcode.IGET,
            definingClass = "Landroid/graphics/Rect;",
            name = "left"
        )
    ),
    custom = isInMiniplayerController
)

/**
 * Moves the miniplayer to a corner, such as after it is dropped:
 * `snap(corner) { rect.set(cornerRect(corner)); animator.start(); }`
 *
 * Newer versions animate to the corner rect without setting a rect first, and are matched by
 * [MiniplayerSnapToCornerModernFingerprint] from 21.49.
 */
internal object MiniplayerSnapToCornerFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("L"),
    filters = listOf(
        methodCall(
            definingClass = "this",
            parameters = listOf("L"),
            returnType = "Landroid/graphics/Rect;"
        ),
        opcode(
            opcode = Opcode.MOVE_RESULT_OBJECT,
            location = MatchAfterImmediately()
        ),
        methodCall(
            smali = "Landroid/graphics/Rect;->set(Landroid/graphics/Rect;)V",
            location = MatchAfterWithin(5)
        ),
        methodCall(
            smali = "Landroid/animation/ValueAnimator;->start()V",
            location = MatchAfterWithin(10)
        )
    ),
    custom = isInMiniplayerController
)

/**
 * [MiniplayerSnapToCornerFingerprint] for 21.49+, which hands the corner rect to a method
 * that sets it and animates to it, with the parameters of the rect, whether it is animated and a flag.
 */
internal object MiniplayerSnapToCornerModernFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("L"),
    filters = listOf(
        methodCall(
            definingClass = "this",
            parameters = listOf("L"),
            returnType = "Landroid/graphics/Rect;"
        ),
        opcode(
            opcode = Opcode.MOVE_RESULT_OBJECT,
            location = MatchAfterImmediately()
        ),
        methodCall(
            definingClass = "this",
            parameters = listOf("Landroid/graphics/Rect;", "Z", "Z"),
            returnType = "V",
            location = MatchAfterWithin(5)
        )
    ),
    custom = isInMiniplayerController
)

/**
 * Sets the size of the area the miniplayer is in, and moves the miniplayer to its corner.
 */
internal object MiniplayerLayoutFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("I", "I"),
    filters = listOf(
        methodCall(
            definingClass = "this",
            parameters = listOf(),
            returnType = "Landroid/graphics/Rect;"
        ),
        opcode(
            opcode = Opcode.MOVE_RESULT_OBJECT,
            location = MatchAfterImmediately()
        ),
        methodCall(
            definingClass = "this",
            parameters = listOf("Landroid/graphics/Rect;"),
            returnType = "V",
            location = MatchAfterImmediately()
        )
    ),
    custom = isInMiniplayerController
)

/**
 * Moves the miniplayer to its corner again, such as after the navigation bar
 * hides or shows while scrolling.
 */
internal object MiniplayerBottomBarChangeFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        fieldAccess(
            opcode = Opcode.IGET_OBJECT,
            definingClass = "this",
            type = $$"Lj$/util/Optional;"
        ),
        checkCast("Landroid/graphics/Rect;")
    ),
    custom = isInMiniplayerController
)

/**
 * Fling of the miniplayer, which chooses the corner to move to from the fling direction.
 * Some versions have it in onFling, and others in a method that onFling calls.
 * The last two parameters are the fling velocity.
 */
internal object MiniplayerFlingFingerprint : Fingerprint(
    filters = listOf(
        methodCall(smali = "Ljava/lang/Math;->atan2(DD)D"),
        literal(-135.0), // Fling angle of a corner.
        methodCall(smali = $$"Lj$/util/Optional;->empty()Lj$/util/Optional;")
    )
)

internal object NextGenWatchLayoutOnInterceptTouchEventFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/apps/youtube/app/watch/nextgenwatch/ui/NextGenWatchLayout;",
    name = "onInterceptTouchEvent",
    parameters = listOf("Landroid/view/MotionEvent;")
)

private object MiniplayerModernViewParentFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
    filters = listOf(
        string("player_overlay_modern_mini_player_controls")
    )
)

internal object MiniplayerModernCloseButtonFingerprint : Fingerprint(
    classFingerprint = MiniplayerModernViewParentFingerprint,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "L",
    parameters = listOf(),
    filters = listOf(
        resourceLiteral(ResourceType.ID, "modern_miniplayer_close"),
        checkCast("Landroid/widget/ImageView;")
    )
)

internal object MiniplayerModernExpandButtonFingerprint : Fingerprint(
    classFingerprint = MiniplayerModernViewParentFingerprint,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "L",
    parameters = listOf(),
    filters = listOf(
        resourceLiteral(ResourceType.ID, "modern_miniplayer_expand"),
        checkCast("Landroid/widget/ImageView;")
    )
)

internal object MiniplayerModernOverlayViewFingerprint : Fingerprint(
    classFingerprint = MiniplayerModernViewParentFingerprint,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf(),
    filters = listOf(
        resourceLiteral(ResourceType.ID, "scrim_overlay"),
        opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterWithin(5))
    )
)

internal object MiniplayerModernActionButtonFingerprint : Fingerprint(
    classFingerprint = MiniplayerModernViewParentFingerprint,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "L",
    parameters = listOf(),
    filters = listOf(
        resourceLiteral(ResourceType.ID, "modern_miniplayer_overlay_action_button"),
        opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterWithin(5))
    )
)

internal val miniplayerModernViewParentFingerprint = Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
    filters = listOf(string("player_overlay_modern_mini_player_controls", StringComparisonType.CONTAINS))
)

/**
 * Matches using the class found in [miniplayerModernViewParentFingerprint].
 */
internal val miniplayerModernAddViewListenerFingerprint = Fingerprint(
    classFingerprint = miniplayerModernViewParentFingerprint,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("Landroid/view/View;")
)

/**
 * Matches using the class found in [miniplayerModernViewParentFingerprint].
 */
internal val miniplayerModernExpandCloseDrawablesFingerprint = Fingerprint(
    classFingerprint = miniplayerModernViewParentFingerprint,
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf("L"),
    filters = listOf(literal(ytOutlinePictureInPictureWhite)),
)

internal val miniplayerMinimumSizeFingerprint = Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    // These literals may appear in any order, as in the legacy fingerprint.
    custom = { method, _ ->
        listOf(192L, 128L, miniplayerMaxSize).all { method.containsLiteralInstruction(it) }
    },
)

internal val miniplayerOnCloseHandlerFingerprint = Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Z",
    filters = listOf(literal(MINIPLAYER_DISABLED_FEATURE_KEY)),
)

internal val miniplayerModernSwipeToDismissFingerprint = Fingerprint(
    filters = listOf(literal(MINIPLAYER_SWIPE_TO_DISMISS_FEATURE_KEY)),
)

internal const val YOUTUBE_PLAYER_OVERLAYS_LAYOUT_CLASS_NAME =
    "Lcom/google/android/apps/youtube/app/common/player/overlay/YouTubePlayerOverlaysLayout;"

internal val youTubePlayerOverlaysLayoutFingerprint = Fingerprint(
    definingClass = YOUTUBE_PLAYER_OVERLAYS_LAYOUT_CLASS_NAME
)

/**
 * The search results page does not use [MINIPLAYER_DISABLED_FEATURE_KEY], and minimizes
 * the player when going back to the page unless this flag is on.
 */
internal object SearchMiniplayerOnCloseHandlerFingerprint : Fingerprint(
    filters = listOf(
        literal(MINIPLAYER_DISABLED_SEARCH_FEATURE_KEY)
    )
)

// 21.17+
internal object MiniplayerSetIconsFingerprint : Fingerprint(
    classFingerprint = Fingerprint(
        accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
        returnType = "Landroid/graphics/drawable/Drawable;",
        filters = listOf(
            resourceLiteral(ResourceType.DIMEN, "shadow_icon_offset_x"),
            resourceLiteral(ResourceType.DIMEN, "shadow_icon_offset_y")
        )
    ),
    returnType = "V",
    parameters = listOf("Landroid/graphics/drawable/Drawable;", "I"),
    filters = listOf(
        methodCall(smali = "Landroid/widget/ImageView;->setImageDrawable(Landroid/graphics/drawable/Drawable;)V")
    )
)

// 21.16 and lower
internal object MiniplayerSetIconsLegacyFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("I", "Ljava/lang/Runnable;"),
    filters = listOf(
        resourceLiteral(ResourceType.DRAWABLE, "yt_fill_pause_white_36"),
        resourceLiteral(ResourceType.DRAWABLE, "yt_fill_pause_black_36")
    )
)

internal object ModernMiniplayerMinimumSizeFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    filters = listOf(
        resourceLiteral(ResourceType.DIMEN, "miniplayer_max_size"),
        anyInstruction(
            literal(192),
            literal(192.0f),
        ),
        anyInstruction(
            literal(128),
            literal(128.0f),
        ),
    ),
)

// 21.39: the miniplayer subtitle TextView is looked up lazily by the modern controls class,
// replacing the old (View)V view listener used for hiding subtexts.
internal object MiniplayerModernSubtitleTextFingerprint : Fingerprint(
    filters = listOf(
        resourceLiteral(ResourceType.ID, "modern_miniplayer_subtitle_text"),
        checkCast("Landroid/widget/TextView;")
    )
)

// 21.39: the drag and drop flag is gone. The drag recogniser class is the only one with a (Context, L)
// constructor that creates a GestureDetector with long press disabled and computes touch slop squares.
internal object MiniplayerDragRecognizerFingerprint : Fingerprint(
    classFingerprint = Fingerprint(
        accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
        parameters = listOf("Landroid/content/Context;", "L"),
        filters = listOf(
            methodCall(smali = "Landroid/view/GestureDetector;->setIsLongpressEnabled(Z)V"),
            methodCall(smali = "Ljava/lang/Math;->pow(DD)D")
        )
    ),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = listOf("Landroid/view/View;", "Landroid/view/MotionEvent;")
)

// 21.39: the rounded corners flag is gone. Matches the method of the corner applier class that clips
// a view to an outline and sets the outline provider, `(View, L)V` (the sibling with the same signature
// does not call these directly).
internal object MiniplayerRoundedCornersFingerprint : Fingerprint(
    classFingerprint = Fingerprint(
        accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
        filters = listOf(
            resourceLiteral(ResourceType.DIMEN, "miniplayer_corner_radius")
        )
    ),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("Landroid/view/View;", "L"),
    filters = listOf(
        methodCall(smali = "Landroid/view/View;->setClipToOutline(Z)V"),
        methodCall(smali = "Landroid/view/View;->setOutlineProvider(Landroid/view/ViewOutlineProvider;)V")
    )
)

/**
 * 21.45+ passes the transition state as booleans to a private outline setter.
 */
internal object MiniplayerRoundedCornersModernFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PRIVATE, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("Landroid/view/View;", "Z", "Z"),
    filters = listOf(
        methodCall(smali = "Landroid/view/View;->setClipToOutline(Z)V"),
        methodCall(smali = "Landroid/view/View;->setOutlineProvider(Landroid/view/ViewOutlineProvider;)V")
    )
)

/**
 * The method that starts the maximize animation of the miniplayer.
 * 21.38+ also read the animated expand feature flag here, 21.30 to 21.35 do not.
 */
internal object MiniplayerAnimatedExpandFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("I"),
    filters = listOf(
        opcode(opcode = Opcode.IF_NE),
        fieldAccess(
            opcode = Opcode.IGET_OBJECT,
            definingClass = "this",
            type = "L",
            location = MatchAfterImmediately()
        ),
        opcode(opcode = Opcode.MOVE, location = MatchAfterWithin(7)),
        fieldAccess(
            opcode = Opcode.IGET_OBJECT,
            definingClass = "this",
            type = "L",
            location = MatchAfterWithin(7)
        )
    )
)

private object TopBarControllerFingerprint : Fingerprint(
    returnType = "Landroid/os/Parcelable;",
    parameters = listOf(),
    filters = listOf(
        string("instance-offset")
    )
)

/**
 * If the top bars of the home and other pages can be laid out behind the status bar.
 * Returns false while the player is maximized, in fullscreen or sliding between them.
 *
 * @param playerTypeEnumType Class type of the player type enum.
 */
internal fun getTopBarBehindStatusBarFingerprint(
    playerTypeEnumType: String
) = object : Fingerprint(
    classFingerprint = TopBarControllerFingerprint,
    returnType = "Z",
    parameters = listOf(),
    filters = listOf(
        methodCall( // Player is sliding.
            definingClass = playerTypeEnumType,
            returnType = "Z"
        ),
        opcode(Opcode.MOVE_RESULT, location = MatchAfterImmediately()),
        methodCall( // Player is maximized or in fullscreen.
            definingClass = playerTypeEnumType,
            returnType = "Z",
            location = MatchAfterWithin(5)
        ),
        opcode(Opcode.MOVE_RESULT, location = MatchAfterImmediately())
    )
) {}
