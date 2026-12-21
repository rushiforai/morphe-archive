/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/5082
 * https://github.com/MorpheApp/morphe-patches/pull/6651
 *
 * Modified by lavin33, 2026-12-04
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.morphe.patches.music.layout.animatedartwork

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.checkCast
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resourceLiteral
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

private const val AUTO_CROP_IMAGE_VIEW_CLASS_TYPE =
    "Lcom/google/android/apps/youtube/music/ui/image/AutoCropImageView;"

internal const val TYPED_ARRAY_CLASS = "Landroid/content/res/TypedArray;"
internal const val RESOURCES_CLASS = "Landroid/content/res/Resources;"

/**
 * Constructor of the player controls overlay, which stores the player artwork view.
 */
internal object PlayerThumbnailFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    filters = listOf(
        resourceLiteral(ResourceType.ID, "player_thumbnail"),
        checkCast(AUTO_CROP_IMAGE_VIEW_CLASS_TYPE),
        fieldAccess(opcode = Opcode.IPUT_OBJECT, type = AUTO_CROP_IMAGE_VIEW_CLASS_TYPE)
    )
)

/**
 * Constructor of the player layout. Reads the corner radius of the full size player card
 * from the layout attributes.
 */
internal object WatchWhileLayoutConstructorFingerprint : Fingerprint(
    definingClass = "WatchWhileLayout;",
    name = "<init>",
    parameters = listOf("Landroid/content/Context;", "Landroid/util/AttributeSet;"),
    filters = listOf(
        methodCall(
            definingClass = "Landroid/content/Context;",
            name = "obtainStyledAttributes"
        ),
        methodCall(
            definingClass = TYPED_ARRAY_CLASS,
            name = "getDimensionPixelSize"
        )
    )
)

/**
 * Constructor of the adapter of the artwork pages that are swiped to change the track.
 * Reads the corner radius of the full size player.
 */
internal object SwipeableThumbnailAdapterConstructorFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    filters = listOf(
        resourceLiteral(ResourceType.DIMEN, "watch_fragment_corner_radius_maximized_large"),
        methodCall(
            definingClass = RESOURCES_CLASS,
            name = "getDimensionPixelSize",
            location = MatchAfterWithin(5)
        )
    )
)
