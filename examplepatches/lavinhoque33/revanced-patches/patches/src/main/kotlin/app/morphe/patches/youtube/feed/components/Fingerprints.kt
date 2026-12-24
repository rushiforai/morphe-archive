/*
 * Copyright (C) 2026 anddea
 * https://github.com/anddea/revanced-patches
 *
 * Original hard forked code:
 * https://github.com/ReVanced/revanced-patches/commit/724e6d61b2ecd868c1a9a37d465a688e83a74799
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to Morphe contributions.
 * Modified by lavinhoque33, 2026-11-14, 2026-12-08.
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.patches.youtube.feed.components

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.InstructionLocation.MatchFirst
import app.morphe.patcher.OpcodesFilter
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.anyInstruction
import app.morphe.patcher.checkCast
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import app.morphe.patches.shared.mapping.ResourceType
import app.morphe.patches.shared.mapping.resourceLiteral
import app.morphe.patches.youtube.utils.resourceid.bar
import app.morphe.patches.youtube.utils.resourceid.barContainerHeight
import app.morphe.patches.youtube.utils.resourceid.captionToggleContainer
import app.morphe.patches.youtube.utils.resourceid.channelListSubMenu
import app.morphe.patches.youtube.utils.resourceid.contentPill
import app.morphe.patches.youtube.utils.resourceid.drawerResults
import app.morphe.patches.youtube.utils.resourceid.expandButtonDown
import app.morphe.patches.youtube.utils.resourceid.filterBarHeight
import app.morphe.patches.youtube.utils.resourceid.horizontalCardList
import app.morphe.patches.youtube.utils.resourceid.relatedChipCloudMargin
import app.morphe.util.containsLiteralInstruction
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

/**
 * Builds the layouts of Litho texts.
 */
internal object LithoTextLayoutFingerprint : Fingerprint(
    returnType = "Landroid/text/Layout;",
    parameters = listOf(),
    filters = listOf(
        methodCall(definingClass = "Landroid/text/StaticLayout\$Builder;", name = "obtain"),
        methodCall(definingClass = "Landroid/text/StaticLayout\$Builder;", name = "setMaxLines"),
        methodCall(definingClass = "Landroid/text/StaticLayout\$Builder;", name = "build")
    ),
    strings = listOf(
        "TextLayoutBuilder",
        "Hit bug #35412, retrying with Spannables removed"
    )
)

/**
 * Matches the two RenderNext paragraph implementations. Each chooses between a single-line
 * BoringLayout and a StaticLayout.
 */
internal object RenderNextParagraphLayoutFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PRIVATE, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "Landroid/text/Layout;",
    parameters = listOf(
        "Ljava/lang/CharSequence;",
        "Landroid/text/TextPaint;",
        "I",
        "Landroid/text/Layout\$Alignment;",
        "Landroid/text/TextDirectionHeuristic;",
        "Z",
        "Z",
        "Landroid/text/TextUtils\$TruncateAt;",
        "I",
        "Z",
        "L",
        "L",
        "Ljava/lang/Integer;"
    ),
    filters = listOf(
        methodCall(definingClass = "Landroid/text/StaticLayout\$Builder;", name = "obtain"),
        methodCall(definingClass = "Landroid/text/StaticLayout\$Builder;", name = "setMaxLines"),
        methodCall(definingClass = "Landroid/text/StaticLayout\$Builder;", name = "build")
    )
)

internal val breakingNewsFingerprint = "breakingNewsFingerprint" to Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    filters = listOf(
        literal(horizontalCardList),
    ),
)

internal val captionsButtonFingerprint = "captionsButtonFingerprint" to Fingerprint(
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        literal(captionToggleContainer),
    ),
)

internal val captionsButtonSyntheticFingerprint = "captionsButtonSyntheticFingerprint" to Fingerprint(
    returnType = "Landroid/view/View;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL, AccessFlags.BRIDGE, AccessFlags.SYNTHETIC),
    parameters = listOf("Landroid/content/Context;"),
    filters = listOf(
        literal(captionToggleContainer),
    ),
)

/**
 * Matches the 21.13+ feed overlay state update that guards the captions container.
 */
internal object ModernCaptionsButtonFingerprint : Fingerprint(
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        opcode(Opcode.IF_EQZ),
        literal(captionToggleContainer, location = MatchAfterWithin(4)),
    ),
)

/**
 * Matches the 21.13+ feed overlay setup that initializes the captions' container.
 */
internal object ModernCaptionsButtonSyntheticFingerprint : Fingerprint(
    filters = listOf(
        literal(captionToggleContainer),
        checkCast(
            "Landroid/view/ViewGroup;",
            location = MatchAfterWithin(10),
        ),
    ),
)

internal val channelListSubMenuFingerprint = "channelListSubMenuFingerprint" to Fingerprint(
    filters = listOf(
        literal(channelListSubMenu),
    ),
)

internal val channelListSubMenuTabletFingerprint = "channelListSubMenuTabletFingerprint" to Fingerprint(
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = emptyList(),
    filters = listOf(
        literal(drawerResults),
    ),
)

internal val channelListSubMenuTabletSyntheticFingerprint = "channelListSubMenuTabletSyntheticFingerprint" to Fingerprint(
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL, AccessFlags.SYNTHETIC),
    strings = listOf("is_horizontal_drawer_context")
)

internal val channelTabBuilderFingerprint = "channelTabBuilderFingerprint" to Fingerprint(
    returnType = "Landroid/view/View;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf("Ljava/lang/CharSequence;", "Ljava/lang/CharSequence;", "Z", "L")
)

internal val channelTabRendererFingerprint = "channelTabRendererFingerprint" to Fingerprint(
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    filters = listOf(
        opcode(Opcode.IF_EQ),
        anyInstruction(
            methodCall(
                opcode = Opcode.INVOKE_INTERFACE,
                returnType = "V",
                parameters = listOf("I", "Z", "Z", "Z")
            ),
            methodCall( // ~21.25
                opcode = Opcode.INVOKE_INTERFACE,
                returnType = "V",
                parameters = listOf("I", "Z", "Z")
            ),
            methodCall( // ~21.16 and older
                opcode = Opcode.INVOKE_INTERFACE,
                returnType = "V",
                parameters = listOf("I")
            ),
            location = MatchAfterWithin(3)
        ),
        opcode(
            Opcode.RETURN_VOID,
            MatchAfterImmediately()
        )
    ),
    strings = listOf(
        "TabRenderer.content contains SectionListRenderer but the tab does not have a section list controller."
    ),
    custom = { method, _ ->
        val parameters = method.parameterTypes
        parameters.size in 3..4 &&
                parameters[0].startsWith("L") &&
                parameters[1] == "Ljava/util/List;" &&
                parameters[2] == "I" &&
                (parameters.size == 3 || parameters[3].startsWith("L"))
    },
)

internal val contentPillFingerprint = "contentPillFingerprint" to Fingerprint(
    returnType = "V",
    filters = listOf(
        literal(contentPill),
    ),
)

internal object ParseElementFromBufferModernFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf("L", "L", "[B", "L", "L"),
    filters = listOf(
        string("Failed to parse Element", StringComparisonType.STARTS_WITH),
        methodCall(
            opcode = Opcode.INVOKE_STATIC,
            parameters = listOf("L"),
            returnType = "L"
        ),
        opcode(Opcode.RETURN_OBJECT, location = MatchAfterWithin(4))
    )
)

internal object ParseElementFromBufferFingerprint : Fingerprint(
    parameters = listOf("L", "L", "[B", "L", "L"),
    filters = listOf(
        opcode(Opcode.IGET_OBJECT),
        // IGET_BOOLEAN // 20.07+
        opcode(Opcode.INVOKE_INTERFACE, location = MatchAfterWithin(1)),
        opcode(Opcode.MOVE_RESULT_OBJECT, location = MatchAfterImmediately()),
        string("Failed to parse Element", StringComparisonType.STARTS_WITH),
        methodCall(
            opcode = Opcode.INVOKE_STATIC,
            parameters = listOf("L"),
            returnType = "L"
        ),
        opcode(Opcode.RETURN_OBJECT, location = MatchAfterWithin(4))
    )
)

internal val filterBarHeightFingerprint = "filterBarHeightFingerprint" to Fingerprint(
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    filters = OpcodesFilter.opcodesToFilters(
        Opcode.CONST,
        Opcode.INVOKE_VIRTUAL,
        Opcode.MOVE_RESULT,
        Opcode.IPUT,
    ),
    custom = { method, _ -> method.containsLiteralInstruction(filterBarHeight) },
)

internal val latestVideosButtonFingerprint = "latestVideosButtonFingerprint" to Fingerprint(
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf("L", "Z"),
    filters = listOf(
        literal(bar),
    ),
)

internal val relatedChipCloudFingerprint = "relatedChipCloudFingerprint" to Fingerprint(
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    filters = listOf(
        literal(relatedChipCloudMargin),
    ),
)

internal val searchResultsChipBarFingerprint = "searchResultsChipBarFingerprint" to Fingerprint(
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    filters = OpcodesFilter.opcodesToFilters(
        Opcode.CONST,
        Opcode.INVOKE_VIRTUAL,
        Opcode.MOVE_RESULT,
        Opcode.INVOKE_VIRTUAL,
        Opcode.MOVE_RESULT_OBJECT,
    ),
    custom = { method, _ -> method.containsLiteralInstruction(barContainerHeight) },
)

internal val showMoreButtonParentFingerprint = "showMoreButtonParentFingerprint" to Fingerprint(
    returnType = "V",
    filters = listOf(
        literal(expandButtonDown),
    ),
)

internal val showMoreButtonFingerprint = "showMoreButtonFingerprint" to Fingerprint(
    returnType = "Landroid/view/View;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = emptyList(),
)

/**
 * Sets the width of the parent pane in the wide layout, which is the vertical rail of the Subscriptions page.
 * The width is read from a dimen in the one method of the rail that has no parameters and returns nothing.
 * The same dimen is read once more by the browse fragment, in a method that has parameters.
 */
internal object SubscriptionsRailWidthFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        resourceLiteral(ResourceType.DIMEN, "parent_view_width_in_wide_mode"),
        methodCall(
            opcode = Opcode.INVOKE_VIRTUAL,
            name = "getDimensionPixelSize",
            location = MatchAfterImmediately()
        ),
        opcode(Opcode.MOVE_RESULT, location = MatchAfterImmediately()),
    )
)

/**
 * Converts the items of a list of the feed into elements, in the app versions before YouTube 20.22. It gets the
 * items and the objects that convert them, and returns a task that converts them one after the other. The match
 * is the call that builds the task.
 */
internal object LegacyElementListFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Ljava/util/List;",
    parameters = listOf("Ljava/util/List;"),
    filters = listOf(
        methodCall(
            opcode = Opcode.INVOKE_DIRECT,
            name = "<init>",
            parameters = listOf("I", "Ljava/util/List;", "Ljava/util/List;", "I")
        ),
        methodCall(
            opcode = Opcode.INVOKE_STATIC,
            parameters = listOf("Ljava/util/concurrent/Callable;")
        ),
    )
)

/**
 * Converts an item of a list into an element, in the class that the objects of the list conversion extend. The
 * item is turned into a message by an abstract method of the class, which is the first match.
 */
internal object LegacyElementConverterFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("Ljava/lang/Object;", "L"),
    filters = listOf(
        methodCall(
            opcode = Opcode.INVOKE_VIRTUAL,
            parameters = listOf("Ljava/lang/Object;"),
            returnType = "L",
            location = MatchFirst()
        ),
        opcode(Opcode.MOVE_RESULT_OBJECT, location = MatchAfterImmediately()),
        opcode(Opcode.IF_EQZ, location = MatchAfterImmediately()),
        opcode(Opcode.IGET_OBJECT, location = MatchAfterImmediately()),
        methodCall(
            opcode = Opcode.INVOKE_VIRTUAL,
            parameters = listOf("L"),
            returnType = "L",
            location = MatchAfterImmediately()
        ),
        opcode(Opcode.MOVE_RESULT_OBJECT, location = MatchAfterImmediately()),
        methodCall(
            opcode = Opcode.INVOKE_INTERFACE,
            parameters = listOf("Ljava/lang/Object;"),
            returnType = "V",
            location = MatchAfterImmediately()
        ),
    ),
    custom = { _, classDef ->
        AccessFlags.ABSTRACT.isSet(classDef.accessFlags)
    }
)
