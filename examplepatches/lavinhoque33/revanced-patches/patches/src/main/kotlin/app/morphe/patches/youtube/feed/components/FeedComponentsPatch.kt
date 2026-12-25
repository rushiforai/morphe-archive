/*
 * Portions of this file are ported from Morphe:
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches
 *
 * Portions of this file are modified by anddea:
 * Copyright (C) 2026 anddea
 * https://github.com/anddea/revanced-patches
 *
 * Original hard forked code:
 * https://github.com/ReVanced/revanced-patches/commit/724e6d61b2ecd868c1a9a37d465a688e83a74799
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to Morphe contributions.
 *
 * Modified by lavinhoque33, 2026-12-04, 2026-12-08, 2026-12-11.
 * Modified by lavin33, 2026-12-04
 */

package app.morphe.patches.youtube.feed.components

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.string
import app.morphe.patcher.util.findFreeRegister
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.shared.litho.ComponentCreateFingerprint
import app.morphe.patches.shared.litho.addLithoFilter
import app.morphe.patches.shared.litho.hookElementDecode
import app.morphe.patches.shared.litho.relayout.lithoRelayoutPatch
import app.morphe.patches.shared.mainactivity.onCreateMethod
import app.morphe.patches.shared.mapping.ResourceType
import app.morphe.patches.shared.textcomponent.hookSpannableStringResult
import app.morphe.patches.shared.textcomponent.hookTextComponent
import app.morphe.patches.shared.textcomponent.textComponentPatch
import app.morphe.patches.youtube.layout.originaltitles.hookNativeVideoTitles
import app.morphe.patches.shared.mapping.hasResourceId
import app.morphe.patches.youtube.utils.compatibility.Constants.COMPATIBILITY_YOUTUBE
import app.morphe.patches.youtube.utils.engagement.engagementPanelHookPatch
import app.morphe.patches.youtube.utils.extension.Constants.COMPONENTS_PATH
import app.morphe.patches.youtube.utils.extension.Constants.FEED_CLASS_DESCRIPTOR
import app.morphe.patches.youtube.utils.extension.Constants.PATCHES_PATH
import app.morphe.patches.youtube.utils.extension.Constants.SUBSCRIPTIONS_RAIL_CLASS_DESCRIPTOR
import app.morphe.patches.youtube.utils.mainactivity.mainActivityResolvePatch
import app.morphe.patches.youtube.utils.navigation.navigationBarHookPatch
import app.morphe.patches.youtube.utils.patch.PatchList.HIDE_FEED_COMPONENTS
import app.morphe.patches.youtube.utils.playertype.playerTypeHookPatch
import app.morphe.patches.youtube.utils.playservice.is_20_02_or_greater
import app.morphe.patches.youtube.utils.playservice.is_20_10_or_greater
import app.morphe.patches.youtube.utils.playservice.is_20_21_or_greater
import app.morphe.patches.youtube.utils.playservice.is_20_22_or_greater
import app.morphe.patches.youtube.utils.playservice.is_20_26_or_greater
import app.morphe.patches.youtube.utils.playservice.is_20_28_or_greater
import app.morphe.patches.youtube.utils.playservice.is_21_13_or_greater
import app.morphe.patches.youtube.utils.playservice.is_21_41_or_greater
import app.morphe.patches.youtube.utils.playservice.versionCheckPatch
import app.morphe.patches.youtube.utils.resourceid.bar
import app.morphe.patches.youtube.utils.resourceid.captionToggleContainer
import app.morphe.patches.youtube.utils.resourceid.channelListSubMenu
import app.morphe.patches.youtube.utils.resourceid.contentPill
import app.morphe.patches.youtube.utils.resourceid.horizontalCardList
import app.morphe.patches.youtube.utils.resourceid.relatedChipCloudMargin
import app.morphe.patches.youtube.utils.resourceid.sharedResourceIdPatch
import app.morphe.patches.youtube.utils.sectionlist.isSectionListHooked
import app.morphe.patches.youtube.utils.sectionlist.sectionListHookPatch
import app.morphe.patches.youtube.utils.settings.ResourceUtils.addPreference
import app.morphe.patches.youtube.utils.toolbar.hookToolBarWithImageView
import app.morphe.patches.youtube.utils.toolbar.toolBarHookPatch
import app.morphe.patches.youtube.utils.proto.elementProtoParserHookPatch
import app.morphe.patches.youtube.utils.proto.hookElement
import app.morphe.patches.youtube.utils.navigation.addBrowseIdHook
import app.morphe.patches.youtube.utils.navigation.addBrowseRailOwnerHook
import app.morphe.patches.youtube.utils.navigation.addBrowseRailSeedHook
import app.morphe.patches.youtube.utils.navigation.addSearchResultsHook
import app.morphe.patches.youtube.utils.navigation.browseIdHookPatch
import app.morphe.patches.youtube.utils.navigation.planBrowseRailSeedHook
import app.morphe.patches.youtube.utils.settings.settingsPatch
import app.morphe.util.REGISTER_TEMPLATE_REPLACEMENT
import app.morphe.util.ResourceGroup
import app.morphe.util.Utils.printWarn
import app.morphe.util.addInstructionsAtControlFlowLabel
import app.morphe.util.cloneMutable
import app.morphe.util.copyResources
import app.morphe.util.findMutableClassOrThrow
import app.morphe.util.fingerprint.injectLiteralInstructionViewCall
import app.morphe.util.fingerprint.matchOrThrow
import app.morphe.util.fingerprint.methodOrThrow
import app.morphe.util.indexOfFirstInstructionOrThrow
import app.morphe.util.indexOfFirstInstructionReversed
import app.morphe.util.indexOfFirstInstructionReversedOrThrow
import app.morphe.util.indexOfFirstLiteralInstructionOrThrow
import app.morphe.util.isRegisterWritten
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Field
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val FEED_COMPONENTS_FILTER_CLASS_DESCRIPTOR =
    "$COMPONENTS_PATH/FeedComponentsFilter;"
private const val FEED_VIDEO_VIEWS_FILTER_CLASS_DESCRIPTOR =
    "$COMPONENTS_PATH/FeedVideoViewsFilter;"
private const val KEYWORD_FILTER_CLASS_DESCRIPTOR =
    "$COMPONENTS_PATH/KeywordContentFilter;"
private const val AISLIST_FILTER_CLASS_DESCRIPTOR =
    "$COMPONENTS_PATH/AiSListFilter;"
private const val VIDEO_DURATION_FILTER_CLASS_DESCRIPTOR =
    "$COMPONENTS_PATH/VideoDurationFilter;"
private const val PREMIUM_EXCLUSIVE_VIDEO_FILTER_CLASS_DESCRIPTOR =
    "$COMPONENTS_PATH/PremiumExclusiveVideoFilter;"
private const val CHANNEL_GRID_REFLOW_CLASS_DESCRIPTOR =
    "$COMPONENTS_PATH/ChannelGridReflow;"
private const val LEGACY_ELEMENT_FILTER_CLASS_DESCRIPTOR =
    "$COMPONENTS_PATH/LegacyElementFilter;"
private const val WATCHED_VIDEO_FILTER_CLASS_DESCRIPTOR =
    "$COMPONENTS_PATH/WatchedVideoFilter;"
private const val UNWATCHED_VIDEOS_BUTTON_CLASS_DESCRIPTOR =
    "$PATCHES_PATH/UnwatchedVideosButton;"
private const val UNWATCHED_CHANNEL_BUTTON_CLASS_DESCRIPTOR =
    "$PATCHES_PATH/UnwatchedChannelButton;"
private const val SUBSCRIPTIONS_RAIL_OWNER_HOOK =
    "$SUBSCRIPTIONS_RAIL_CLASS_DESCRIPTOR->onRailOwner(Ljava/lang/Object;Ljava/lang/String;)V"
private const val SUBSCRIPTIONS_RAIL_WIDTH_HOOK =
    "$SUBSCRIPTIONS_RAIL_CLASS_DESCRIPTOR->getRailWidth(ILandroid/view/View;Ljava/lang/Object;)I"
private const val SUBSCRIPTIONS_RAIL_SEED_HOOK =
    "$SUBSCRIPTIONS_RAIL_CLASS_DESCRIPTOR->getSeedRailWidth(ILjava/lang/String;)I"
private const val SUBSCRIPTIONS_LIST_MAX_WIDTH_HOOK =
    "$SUBSCRIPTIONS_RAIL_CLASS_DESCRIPTOR->getVerticalListMaxWidth(Ljava/lang/Object;IF)I"
private const val SUBSCRIPTIONS_LIST_CAP_HELPER = "patch_capSubscriptionsList"

// The bits of a style that say which values are set, its percent width and its maximum width in pixels.
private const val STYLE_BITS_FIELD = "a"
private const val STYLE_PERCENT_WIDTH_FIELD = "c"
private const val STYLE_MAX_WIDTH_FIELD = "f"
private const val STYLE_MAX_WIDTH_BIT = 0x10

/**
 * The fields that lead from a component to its style, with their types. The names are not derived: they were
 * read from the stock apks of the versions that narrow the rail, and every one of them is checked before the
 * apk is changed.
 */
private class StyleFields(val props: String, val propsType: String, val style: String, val styleType: String)

private val SUBSCRIPTIONS_RAIL_STYLE_FIELDS = mapOf(
    "21.39.525" to StyleFields("n", "Lhco;", "d", "Lhcm;"),
    "21.45.90" to StyleFields("m", "Lhgm;", "d", "Lhgk;"),
    "21.49.128" to StyleFields("n", "Lhdx;", "d", "Lhdv;"),
)

/**
 * Where the converter builds the component of the list of channels of the rail, and the code of the helper that
 * gives the style of that component its maximum width. The helper gets the builder, which is in [builderRegister]
 * at the call that builds, and the conversion context of the converter, which is copied to [freeRegister].
 */
private class ListCapPlan(
    val converterClass: MutableClass,
    val converter: MutableMethod,
    val buildIndex: Int,
    val builderType: String,
    val builderRegister: Int,
    val freeRegister: Int,
    val helper: String,
)

/**
 * Narrows the vertical rail of the Subscriptions page in the wide layout when the channel names are hidden.
 * The rail gets its width from a dimen in a method of its own, which is hooked to return the compact width
 * when the rail belongs to the Subscriptions page. The browse fragment gives each rail its page when it
 * creates and binds the rail, and the width never gives a page.
 * <p>
 * The list of channels in the rail is 100% wide, as wide as the stock rail, so it needs a maximum width of the
 * narrow rail, which is set to its style right before the converter builds its component. The width of the rail
 * and the maximum width of the list only work together, so both are installed, or none is: the rail keeps the
 * stock width when either one cannot be found, and in the versions that were not checked.
 * <p>
 * The browse fragment also sizes its feed from the width of its container minus the stock rail until the feed has
 * a width of its own, which is the first layout of the page. That read gets the compact width too, as a third
 * hook that is installed with the other two, or not at all.
 */
context(context: BytecodePatchContext)
private fun narrowSubscriptionsRail() {
    val styleFields = SUBSCRIPTIONS_RAIL_STYLE_FIELDS[context.packageMetadata.versionName]
        ?: return skipSubscriptionsRail(
            "Only YouTube 21.39.525, 21.45.90 and 21.49.128 can limit the list of channels."
        )

    if (!hasResourceId(ResourceType.DIMEN, "parent_view_width_in_wide_mode")) {
        return skipSubscriptionsRail("The app has no rail width for the wide layout.")
    }

    val match = SubscriptionsRailWidthFingerprint.matchOrNull()
        ?: return skipSubscriptionsRail("The method that sets the rail width was not found.")
    val method = match.method
    val dimenIndex = match.instructionMatches.first().index
    val widthIndex = match.instructionMatches.last().index
    val widthRegister = method.getInstruction<OneRegisterInstruction>(widthIndex).registerA

    // The rail is the object that holds the frame, which is read just before its context gives the resources.
    val contextIndex = method.indexOfFirstInstructionReversed(dimenIndex) {
        opcode == Opcode.INVOKE_VIRTUAL && getReference<MethodReference>()?.let {
            it.definingClass == "Landroid/widget/FrameLayout;" && it.name == "getContext"
        } == true
    }
    if (contextIndex < 1 || AccessFlags.STATIC.isSet(method.accessFlags)) {
        return skipSubscriptionsRail("The frame of the rail was not found.")
    }
    val frameRegister = method.getInstruction<FiveRegisterInstruction>(contextIndex).registerC
    val frameLoad = method.getInstruction(contextIndex - 1)
    val frameField = frameLoad.getReference<FieldReference>()
    if (frameLoad !is TwoRegisterInstruction || frameLoad.opcode != Opcode.IGET_OBJECT ||
        frameLoad.registerA != frameRegister || frameField == null ||
        frameField.definingClass != match.originalClassDef.type ||
        frameField.type != "Landroid/widget/FrameLayout;"
    ) {
        return skipSubscriptionsRail("The rail that holds the frame was not found.")
    }
    val railRegister = frameLoad.registerB

    // The rail and the frame are only used from the load of the frame to the width, in one straight line.
    val instructions = method.implementation!!.instructions
    val hasJoin = (contextIndex..widthIndex).any { instructions[it].location.labels.isNotEmpty() }
    val frameIsOverwritten = method.isRegisterWritten(frameRegister, contextIndex + 1, widthIndex + 1)
    val railIsOverwritten = method.isRegisterWritten(railRegister, contextIndex - 1, widthIndex + 1)
    val registersFit = maxOf(widthRegister, frameRegister, railRegister) <= 15
    if (hasJoin || frameIsOverwritten || railIsOverwritten || !registersFit) {
        return skipSubscriptionsRail("The rail and its frame are not available where the width is set.")
    }

    val listCap = planSubscriptionsListCap(styleFields)
        ?: return skipSubscriptionsRail("The list of channels was not found where its component is built.")
    val seed = planBrowseRailSeedHook("parent_view_width_in_wide_mode")
        ?: return skipSubscriptionsRail("The first layout of the feed does not read the rail width in a known way.")

    // Nothing has been changed so far, and the first change can still be refused.
    if (!addBrowseRailOwnerHook(match.originalClassDef.type, SUBSCRIPTIONS_RAIL_OWNER_HOOK)) {
        return skipSubscriptionsRail("The page that owns the rail cannot be told when the rail is bound.")
    }

    method.addInstructions(
        widthIndex + 1,
        """
            invoke-static { v$widthRegister, v$frameRegister, v$railRegister }, $SUBSCRIPTIONS_RAIL_WIDTH_HOOK
            move-result v$widthRegister
        """
    )

    installSubscriptionsListCap(listCap)
    addBrowseRailSeedHook(seed, SUBSCRIPTIONS_RAIL_SEED_HOOK)
}

/**
 * Finds the call that builds a component in the converter, which is followed by the clear of the builder that the
 * converter keeps in a field, and checks every field between the builder and the style of the component.
 * Nothing is changed.
 */
context(context: BytecodePatchContext)
private fun planSubscriptionsListCap(styleFields: StyleFields): ListCapPlan? {
    val match = ComponentCreateFingerprint.matchOrNull() ?: return null
    val converter = match.method
    val parameters = converter.parameterTypes.map { it.toString() }
    if (AccessFlags.STATIC.isSet(converter.accessFlags) || parameters.size < 2) return null

    // The call is found by its shape, not as the first return: the Litho filter adds a return before the stock one.
    val instructions = converter.implementation!!.instructions
    val buildIndex = instructions.indices.singleOrNull {
        instructions.isComponentBuild(it, converter.returnType, parameters.first())
    } ?: return null
    val resultRegister = converter.getInstruction<OneRegisterInstruction>(buildIndex + 1).registerA
    val nullRegister = converter.getInstruction<OneRegisterInstruction>(buildIndex + 2).registerA
    val clear = converter.getInstruction<TwoRegisterInstruction>(buildIndex + 3)
    val builderField = converter.getInstruction(buildIndex + 3).getReference<FieldReference>() ?: return null
    val builderRegister = clear.registerB
    if (clear.registerA != nullRegister || builderRegister == resultRegister || builderRegister == nullRegister) {
        return null
    }

    val freeRegister = runCatching { converter.findFreeRegister(buildIndex, builderRegister) }.getOrNull()
    if (builderRegister > 15 || freeRegister == null || freeRegister > 15) return null

    val builderClass = context.classDefByOrNull(builderField.type) ?: return null
    val componentClass = context.classDefByOrNull(converter.returnType) ?: return null
    val propsClass = context.classDefByOrNull(styleFields.propsType) ?: return null
    val styleClass = context.classDefByOrNull(styleFields.styleType) ?: return null

    val component = builderClass.fields.singleOrNull {
        it.type == converter.returnType && it.isPublicInstanceField()
    }?.descriptor() ?: return null
    val props = componentClass.fieldDescriptor(styleFields.props, styleFields.propsType) ?: return null
    val style = propsClass.fieldDescriptor(styleFields.style, styleFields.styleType) ?: return null
    val bits = styleClass.fieldDescriptor(STYLE_BITS_FIELD, "I") ?: return null
    val percentWidth = styleClass.fieldDescriptor(STYLE_PERCENT_WIDTH_FIELD, "F") ?: return null
    val maxWidth = styleClass.fieldDescriptor(STYLE_MAX_WIDTH_FIELD, "I") ?: return null

    // The props of a component and the style of the props are created when a value is set, so they can be missing.
    // The helper has the builder and the conversion context as parameters, and three registers for the rest.
    val helper = """
        iget-object v0, p0, $builderField
        iget-object v0, v0, $component
        iget-object v0, v0, $props
        if-eqz v0, :keep
        iget-object v0, v0, $style
        if-eqz v0, :keep
        iget v1, v0, $bits
        iget v2, v0, $percentWidth
        invoke-static { p1, v1, v2 }, $SUBSCRIPTIONS_LIST_MAX_WIDTH_HOOK
        move-result v2
        if-lez v2, :keep
        or-int/lit8 v1, v1, $STYLE_MAX_WIDTH_BIT
        iput v1, v0, $bits
        iput v2, v0, $maxWidth
        :keep
        return-void
    """

    return ListCapPlan(
        match.classDef,
        converter,
        buildIndex,
        builderField.definingClass,
        builderRegister,
        freeRegister,
        helper,
    )
}

private fun List<Instruction>.isComponentBuild(index: Int, componentType: String, parameterType: String): Boolean {
    val build = this[index]
    val call = build.getReference<MethodReference>()

    return build.opcode == Opcode.INVOKE_INTERFACE && call != null && call.returnType == componentType &&
            call.parameterTypes.map { it.toString() } == listOf(parameterType) && index + 3 < size &&
            this[index + 1].opcode == Opcode.MOVE_RESULT_OBJECT && this[index + 2].opcode == Opcode.CONST_4 &&
            this[index + 3].opcode == Opcode.IPUT_OBJECT
}

private fun Field.isPublicInstanceField() =
    AccessFlags.PUBLIC.isSet(accessFlags) && !AccessFlags.STATIC.isSet(accessFlags)

private fun Field.descriptor() = "$definingClass->$name:$type"

/** The descriptor of the public instance field with the name and the type, which is not final if it is written. */
private fun ClassDef.fieldDescriptor(name: String, type: String) = fields.singleOrNull {
    it.name == name && it.type == type && it.isPublicInstanceField() && !AccessFlags.FINAL.isSet(it.accessFlags)
}?.descriptor()

private fun installSubscriptionsListCap(plan: ListCapPlan) {
    val helperType = plan.converterClass.type
    val parameters = listOf(plan.builderType, "Ljava/lang/Object;")
    val helperDescriptor = "$helperType->$SUBSCRIPTIONS_LIST_CAP_HELPER(${parameters.joinToString("")})V"

    plan.converterClass.methods.add(
        ImmutableMethod(
            helperType,
            SUBSCRIPTIONS_LIST_CAP_HELPER,
            parameters.map { ImmutableMethodParameter(it, null, null) },
            "V",
            AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
            null,
            null,
            MutableMethodImplementation(5),
        ).toMutable().also { it.addInstructions(0, plan.helper) }
    )

    plan.converter.addInstructionsAtControlFlowLabel(
        plan.buildIndex,
        """
            move-object/from16 v${plan.freeRegister}, p2
            invoke-static { v${plan.builderRegister}, v${plan.freeRegister} }, $helperDescriptor
        """
    )
}

/**
 * Regroups the cards of the grid of the channel Videos tab when 'Hide Members only videos' hides some, so the
 * public cards fill the freed places. The rows are rewritten in the response, which needs the bytes of the
 * elements before they are decoded, a hook that only YouTube 20.22+ has. Before that the app reads the
 * elements of a list in a loop, so the list is read once before it, to have all the rows of a page together.
 */
context(context: BytecodePatchContext)
private fun addChannelGridReflow() {
    if (!is_20_22_or_greater) {
        if (!addLegacyGridPrefetch()) {
            printWarn(
                "Hide Members only videos does not hide the cards of the grid of the channel Videos tab: " +
                        "the list of the rows of the grid was not found."
            )
        }
        return
    }

    if (!hookElementDecode("$CHANNEL_GRID_REFLOW_CLASS_DESCRIPTOR->rewrite([B)[B")) {
        printWarn(
            "Hidden Members only videos leave empty places in the grid of the channel Videos tab: " +
                    "the hook that fills them was not found."
        )
        return
    }

    hookElement("$CHANNEL_GRID_REFLOW_CLASS_DESCRIPTOR->recordElement([B)[B")
}

/**
 * Hides the Premium videos, the videos by duration and the videos and comments by keywords before YouTube 20.21.
 * The buffers of the Litho components are not protocol buffers there and hold no texts of a video, so the filters
 * of the newer versions cannot read them. The same filters read the element of the video instead, which has them.
 */
private fun addLegacyElementFilter() {
    hookElement("$LEGACY_ELEMENT_FILTER_CLASS_DESCRIPTOR->filterElement([B)[B")
    addLithoFilter(LEGACY_ELEMENT_FILTER_CLASS_DESCRIPTOR)

    printWarn(
        "Before YouTube 20.21 the filters skip Shorts inside shelves, Premium badges in search results " +
                "and comment author names."
    )
}

/**
 * Hides the watched videos of the feeds and of the channel pages, which needs the videos as protocol buffers.
 * Before YouTube 20.22 the buffer of a Litho component is the backing array of a ByteBuffer, which is
 * not a video that can be read, so the filter is not added there.
 */
private fun addWatchedVideosFilter() {
    if (!is_20_22_or_greater) {
        printWarn(
            "Hide watched videos is not supported before YouTube 20.22: " +
                    "the progress of the videos cannot be read from the buffers of that version."
        )
        return
    }

    hookElement("$WATCHED_VIDEO_FILTER_CLASS_DESCRIPTOR->filterElement([B)[B")
    addLithoFilter(WATCHED_VIDEO_FILTER_CLASS_DESCRIPTOR)

    addPreference(arrayOf("PREFERENCE_SCREEN: FEED", "SETTINGS: UNWATCHED_VIDEOS_FILTER"))

    addUnwatchedVideosToggle()
}

/**
 * The toolbar toggle and the channel chip of the watched videos filter reload the section list of the page,
 * so they are added only if the section list hook is available. The filter does not depend on them.
 */
private fun addUnwatchedVideosToggle() {
    if (!isSectionListHooked) {
        printWarn(
            "Unwatched videos: the toolbar toggle and the channel chip need the section list hook, " +
                    "which was not found. The watched videos filter works without them."
        )
        return
    }

    hookToolBarWithImageView("$UNWATCHED_VIDEOS_BUTTON_CLASS_DESCRIPTOR->onToolbarIcon")
    hookElement("$UNWATCHED_CHANNEL_BUTTON_CLASS_DESCRIPTOR->onElementLoaded([B)[B")

    addPreference(arrayOf("PREFERENCE_SCREEN: FEED", "SETTINGS: UNWATCHED_VIDEOS_TOGGLE"))
}

private fun skipSubscriptionsRail(reason: String) =
    printWarn("Subscriptions rail: $reason The rail keeps the stock width.")

private const val FEED_TITLE_CLASS = "Lapp/morphe/extension/youtube/patches/components/FeedTitlePatch;"

context(context: BytecodePatchContext)
private fun hookFeedTitles() {
    val layout = LithoTextLayoutFingerprint.matchOrNull() ?: return printWarn("Feed title layout not found")
    val obtain = layout.instructionMatches.first()
    val text = when (val call = obtain.instruction) {
        is RegisterRangeInstruction -> call.startRegister
        is FiveRegisterInstruction -> call.registerC
        else -> return
    }
    val lines = layout.instructionMatches[1].getInstruction<FiveRegisterInstruction>().registerD
    val maxLines = "$FEED_TITLE_CLASS->getMaxLines(Ljava/lang/CharSequence;I)I"
    if (text > 15 || lines > 15) return printWarn("Feed title layout registers out of range")
    layout.method.addInstructionsAtControlFlowLabel(
        obtain.index,
        """
            invoke-static { v$text, v$lines }, $maxLines
            move-result v$lines
        """
    )
    hookElement("$FEED_TITLE_CLASS->onElementLoaded([B)[B")
    hookSpannableStringResult(FEED_TITLE_CLASS)
    hookTextComponent(FEED_TITLE_CLASS)
    hookNativeVideoTitles(
        "$FEED_TITLE_CLASS->onVideoTitleBound(Landroid/widget/TextView;Ljava/lang/String;)V",
        "$FEED_TITLE_CLASS->onPlaylistTitleBound(Landroid/widget/TextView;Ljava/lang/Object;)V",
    )
    if (is_21_13_or_greater) {
        val truncate = "Landroid/text/TextUtils\$TruncateAt;"
        val ellipsize = "$FEED_TITLE_CLASS->getEllipsize(Ljava/lang/CharSequence;$truncate)$truncate"
        // Earlier targets only have the Litho layout builder.
        RenderNextParagraphLayoutFingerprint.matchAllOrNull()?.forEach { match ->
            match.method.apply {
                // Use locals for the high parameter registers of the paragraph layout method.
                val locals = implementation!!.registerCount - parameterTypes.size
                if (locals < 2) return@apply
                addInstructions(
                    0,
                    """
                        move-object/from16 v0, p0
                        move-object/from16 v1, p7
                        invoke-static { v0, v1 }, $ellipsize
                        move-result-object v1
                        move-object/16 p7, v1
                        move/from16 v1, p8
                        invoke-static { v0, v1 }, $maxLines
                        move-result v1
                        move/16 p8, v1
                    """
                )
            }
        }
    }
    addPreference(arrayOf("SETTINGS: SHOW_FULL_FEED_TITLES"))
}

@Suppress("unused")
val feedComponentsPatch = bytecodePatch(
    HIDE_FEED_COMPONENTS.title,
    HIDE_FEED_COMPONENTS.summary,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE)

    dependsOn(
        mainActivityResolvePatch,
        navigationBarHookPatch,
        browseIdHookPatch,
        playerTypeHookPatch,
        sharedResourceIdPatch,
        settingsPatch,
        elementProtoParserHookPatch,
        lithoRelayoutPatch,
        textComponentPatch,
        engagementPanelHookPatch,
        sectionListHookPatch,
        toolBarHookPatch,
        versionCheckPatch,
        // The icon of the toolbar toggle.
        resourcePatch {
            execute {
                copyResources(
                    "unwatchedvideos",
                    ResourceGroup("drawable", "morphe_unwatched_videos_button.xml")
                )
            }
        },
    )
    execute {
        hookFeedTitles()
        hookElement("$FEED_COMPONENTS_FILTER_CLASS_DESCRIPTOR->hidePageHeaderButtons([B)[B")
        hookElement("$FEED_COMPONENTS_FILTER_CLASS_DESCRIPTOR->hideMembersOnlyChip([B)[B")
        addChannelGridReflow()

        // region patch for hide carousel shelf, subscriptions channel section, latest videos button

        listOf(
            // carousel shelf, only used to tablet layout.
            Triple(
                breakingNewsFingerprint,
                "hideBreakingNewsShelf",
                horizontalCardList
            ),
            // subscriptions channel section.
            Triple(
                channelListSubMenuFingerprint,
                "hideSubscriptionsChannelSection",
                channelListSubMenu
            ),
            // latest videos button
            Triple(
                contentPillFingerprint,
                "hideLatestVideosButton",
                contentPill
            ),
            Triple(
                latestVideosButtonFingerprint,
                "hideLatestVideosButton",
                bar
            ),
        ).forEach { (fingerprint, methodName, literal) ->
            val smaliInstruction = """
                invoke-static {v$REGISTER_TEMPLATE_REPLACEMENT}, $FEED_CLASS_DESCRIPTOR->$methodName(Landroid/view/View;)V
                """
            fingerprint.injectLiteralInstructionViewCall(literal, smaliInstruction)
        }

        // endregion

        // region patch for hide caption button

        if (!is_21_13_or_greater) {
            captionsButtonFingerprint.methodOrThrow().apply {
                val constIndex = indexOfFirstLiteralInstructionOrThrow(captionToggleContainer)
                val insertIndex = indexOfFirstInstructionReversedOrThrow(constIndex, Opcode.IF_EQZ)
                val insertRegister = getInstruction<OneRegisterInstruction>(insertIndex).registerA

                addInstructions(
                    insertIndex, """
                        invoke-static {v$insertRegister}, $FEED_CLASS_DESCRIPTOR->hideCaptionsButton(Landroid/view/View;)Landroid/view/View;
                        move-result-object v$insertRegister
                        """
                )
            }

            captionsButtonSyntheticFingerprint.methodOrThrow().apply {
                val constIndex = indexOfFirstLiteralInstructionOrThrow(captionToggleContainer)
                val targetIndex = indexOfFirstInstructionOrThrow(constIndex, Opcode.MOVE_RESULT_OBJECT)
                val targetRegister = getInstruction<OneRegisterInstruction>(targetIndex).registerA

                addInstruction(
                    targetIndex + 1,
                    "invoke-static {v$targetRegister}, $FEED_CLASS_DESCRIPTOR->hideCaptionsButtonContainer(Landroid/view/View;)V"
                )
            }
        } else {
            ModernCaptionsButtonFingerprint.let {
                it.method.apply {
                    val insertIndex = it.instructionMatches.first().index
                    val insertRegister = getInstruction<OneRegisterInstruction>(insertIndex).registerA

                    addInstructions(
                        insertIndex, """
                            invoke-static {v$insertRegister}, $FEED_CLASS_DESCRIPTOR->hideCaptionsButton(Landroid/view/View;)Landroid/view/View;
                            move-result-object v$insertRegister
                            """
                    )
                }
            }

            ModernCaptionsButtonSyntheticFingerprint.let {
                it.method.apply {
                    val checkCastIndex = it.instructionMatches.last().index
                    val insertRegister = getInstruction<OneRegisterInstruction>(checkCastIndex).registerA

                    addInstruction(
                        checkCastIndex + 1,
                        "invoke-static {v$insertRegister}, $FEED_CLASS_DESCRIPTOR->hideCaptionsButtonContainer(Landroid/view/View;)V"
                    )
                }
            }
        }

        // endregion

        // region patch for hide floating button

        if (!is_20_28_or_greater) {
            onCreateMethod.apply {
                val stringIndex = indexOfFirstInstructionOrThrow {
                    opcode == Opcode.CONST_STRING &&
                            getReference<StringReference>()?.string == "fab"
                }
                val stringRegister = getInstruction<OneRegisterInstruction>(stringIndex).registerA
                val insertIndex = indexOfFirstInstructionOrThrow(stringIndex) {
                    opcode == Opcode.INVOKE_DIRECT &&
                            getReference<MethodReference>()?.name == "<init>"
                }
                val jumpIndex = indexOfFirstInstructionOrThrow(insertIndex, Opcode.CONST_STRING)

                addInstructionsWithLabels(
                    insertIndex, """
                        invoke-static {v$stringRegister}, $FEED_CLASS_DESCRIPTOR->hideFloatingButton(Ljava/lang/String;)Ljava/lang/String;
                        move-result-object v$stringRegister
                        if-eqz v$stringRegister, :hide
                        """, ExternalLabel("hide", getInstruction(jumpIndex))
                )
            }
        }

        if (is_20_28_or_greater) {
            val hideFloatingButtonFingerprint = Fingerprint(
                accessFlags = listOf(AccessFlags.STATIC, AccessFlags.CONSTRUCTOR),
                returnType = "V",
                parameters = listOf(),
                filters = listOf(
                    string("fab"),
                ),
                custom = { method, _ ->
                    method.name == "<clinit>"
                }
            )

            hideFloatingButtonFingerprint.let {
                it.method.apply {
                    val stringIndex = indexOfFirstInstructionOrThrow {
                        opcode == Opcode.CONST_STRING &&
                                getReference<StringReference>()?.string == "fab"
                    }
                    val stringRegister = getInstruction<OneRegisterInstruction>(stringIndex).registerA
                    val insertIndex = indexOfFirstInstructionOrThrow(stringIndex) {
                        opcode == Opcode.CONST_STRING &&
                                getReference<StringReference>()?.string == "initFloatingActionButton"
                    }

                    addInstructions(
                        insertIndex, """
                            invoke-static {v$stringRegister}, $FEED_CLASS_DESCRIPTOR->hideFloatingButton(Ljava/lang/String;)Ljava/lang/String;
                            move-result-object v$stringRegister
                            """
                    )
                }
            }
        }

        // endregion

        // region patch for hide subscriptions channel section for tablet

        // Integrated as a litho component since YouTube 20.02.
        if (!is_20_02_or_greater) {
            arrayOf(
                channelListSubMenuTabletFingerprint,
                channelListSubMenuTabletSyntheticFingerprint
            ).forEach { fingerprint ->
                fingerprint.methodOrThrow().apply {
                    addInstructionsWithLabels(
                        0, """
                            invoke-static {}, $FEED_CLASS_DESCRIPTOR->hideSubscriptionsChannelSection()Z
                            move-result v0
                            if-eqz v0, :show
                            return-void
                            """, ExternalLabel("show", getInstruction(0))
                    )
                }
            }
        }

        // endregion

        // region patch for hide category bar

        fun <RegisterInstruction : OneRegisterInstruction> Pair<String, Fingerprint>.patch(
            insertIndexOffset: Int = 0,
            hookRegisterOffset: Int = 0,
            instructions: (Int) -> String
        ) =
            matchOrThrow().let {
                it.method.apply {
                    val endIndex = it.instructionMatches.last().index

                    val insertIndex = endIndex + insertIndexOffset
                    val register =
                        getInstruction<RegisterInstruction>(endIndex + hookRegisterOffset).registerA

                    addInstructions(insertIndex, instructions(register))
                }
            }

        filterBarHeightFingerprint.patch<TwoRegisterInstruction> { register ->
            """
                invoke-static { v$register }, $FEED_CLASS_DESCRIPTOR->hideCategoryBarInFeed(I)I
                move-result v$register
            """
        }

        searchResultsChipBarFingerprint.patch<OneRegisterInstruction>(-1, -2) { register ->
            """
                invoke-static { v$register }, $FEED_CLASS_DESCRIPTOR->hideCategoryBarInSearch(I)I
                move-result v$register
            """
        }

        relatedChipCloudFingerprint.methodOrThrow().apply {
            val literalIndex =
                indexOfFirstLiteralInstructionOrThrow(relatedChipCloudMargin)
            val viewIndex =
                indexOfFirstInstructionOrThrow(literalIndex, Opcode.MOVE_RESULT_OBJECT)
            val viewRegister =
                getInstruction<OneRegisterInstruction>(viewIndex).registerA

            addInstruction(
                viewIndex + 1,
                "invoke-static { v$viewRegister }, " +
                        "$FEED_CLASS_DESCRIPTOR->hideCategoryBarInRelatedVideos(Landroid/view/View;)V"
            )

            if (is_20_10_or_greater) {
                val heightIndex = indexOfFirstInstructionOrThrow {
                    opcode == Opcode.INVOKE_VIRTUAL &&
                            getReference<MethodReference>()?.name == "setMinimumHeight"
                }
                val heightRegister =
                    getInstruction<FiveRegisterInstruction>(heightIndex).registerD

                addInstructions(
                    heightIndex, """
                        invoke-static { v$heightRegister }, $FEED_CLASS_DESCRIPTOR->hideCategoryBarInRelatedVideos(I)I
                        move-result v$heightRegister
                        """
                )

                val experimentalFlagIndex =
                    indexOfFirstLiteralInstructionOrThrow(45682279L)
                val booleanIndex =
                    indexOfFirstInstructionOrThrow(experimentalFlagIndex, Opcode.MOVE_RESULT)
                val booleanRegister =
                    getInstruction<OneRegisterInstruction>(booleanIndex).registerA

                addInstructions(
                    booleanIndex + 1, """
                        invoke-static { v$booleanRegister }, $FEED_CLASS_DESCRIPTOR->hideCategoryBarInRelatedVideos(Z)Z
                        move-result v$booleanRegister
                        """
                )
            }
        }

        // endregion

        // region patch for hide mix playlists

        (if (is_21_41_or_greater) ParseElementFromBufferModernFingerprint
        else ParseElementFromBufferFingerprint).let {
            it.method.apply {
                val insertIndex = if (is_21_41_or_greater) 0 else it.instructionMatches.first().index
                val byteArrayParameter = "p3"
                val returnMatchIndex = if (is_21_41_or_greater) 1 else 4
                val returnEmptyComponentIndex = it.instructionMatches[returnMatchIndex].index
                val returnEmptyComponentInstruction = getInstruction(returnEmptyComponentIndex)
                val returnEmptyComponentRegister =
                    (returnEmptyComponentInstruction as FiveRegisterInstruction).registerC
                val freeRegister = findFreeRegister(insertIndex, returnEmptyComponentRegister)

                addInstructionsAtControlFlowLabel(
                    insertIndex,
                    """
                        invoke-static { $byteArrayParameter }, $FEED_COMPONENTS_FILTER_CLASS_DESCRIPTOR->filterMixPlaylists([B)Z
                        move-result v$freeRegister
                        if-eqz v$freeRegister, :show
                        move-object v$returnEmptyComponentRegister, p1
                        goto :return_empty_component
                        :show
                        nop
                    """,
                    ExternalLabel("return_empty_component", returnEmptyComponentInstruction),
                )

            }
        }

        // endregion

        // region patch for hide show more button

        showMoreButtonFingerprint.methodOrThrow(
            showMoreButtonParentFingerprint
        ).apply {
            val targetIndex = implementation!!.instructions.size - 1
            val targetRegister = getInstruction<OneRegisterInstruction>(targetIndex).registerA

            addInstruction(
                targetIndex,
                "invoke-static {v$targetRegister}, $FEED_CLASS_DESCRIPTOR->hideShowMoreButton(Landroid/view/View;)V"
            )
        }

        // endregion

        // region patch for hide channel tab

        // 21.39: the 4-parameter tab builder no longer exists (now has 5+ params), so it is optional.
        val channelTabBuilderMethod = runCatching {
            channelTabBuilderFingerprint.methodOrThrow()
        }.getOrNull()

        channelTabRendererFingerprint.matchOrThrow().let {
            it.method.apply {
                val channelTabMatch = it.instructionMatches[1]
                val selectedIndexRegister = channelTabMatch.getInstruction<FiveRegisterInstruction>().registerD

                addInstructions(
                    channelTabMatch.index,
                    """
                        invoke-static { v$selectedIndexRegister }, $FEED_CLASS_DESCRIPTOR->getChannelTabSelectedIndex(I)I
                        move-result v$selectedIndexRegister
                    """
                )

                val iteratorIndex = if (is_21_13_or_greater) {
                    indexOfFirstInstructionReversedOrThrow {
                        getReference<MethodReference>()?.name == "hasNext"
                    }
                } else {
                    indexOfFirstInstructionOrThrow {
                        getReference<MethodReference>()?.name == "hasNext"
                    }
                }
                val iteratorRegister =
                    getInstruction<FiveRegisterInstruction>(iteratorIndex).registerC

                if (channelTabBuilderMethod != null) {
                    val targetIndex = indexOfFirstInstructionOrThrow {
                        val reference = ((this as? ReferenceInstruction)?.reference as? MethodReference)

                        opcode == Opcode.INVOKE_INTERFACE &&
                                reference?.returnType == channelTabBuilderMethod.returnType &&
                                reference.parameterTypes == channelTabBuilderMethod.parameterTypes
                    }

                    val objectIndex =
                        indexOfFirstInstructionReversedOrThrow(targetIndex, Opcode.IGET_OBJECT)
                    val objectInstruction = getInstruction<TwoRegisterInstruction>(objectIndex)
                    val objectReference = getInstruction<ReferenceInstruction>(objectIndex).reference

                    addInstructionsWithLabels(
                        objectIndex + 1, """
                            invoke-static {v${objectInstruction.registerA}}, $FEED_CLASS_DESCRIPTOR->hideChannelTab(Ljava/lang/String;)Z
                            move-result v${objectInstruction.registerA}
                            if-eqz v${objectInstruction.registerA}, :ignore
                            invoke-interface {v$iteratorRegister}, Ljava/util/Iterator;->remove()V
                            goto :next_iterator
                            :ignore
                            iget-object v${objectInstruction.registerA}, v${objectInstruction.registerB}, $objectReference
                            """, ExternalLabel("next_iterator", getInstruction(iteratorIndex))
                    )
                } else {
                    // 21.39: the tab view builder call moved out of this method into a per-tab
                    // handler method `handler(TabItem, int, X)V` that is invoked inside the iterator loop.
                    // The builder signature also changed, so hook the loop call site instead.
                    val handlerCallIndex = indexOfFirstInstructionOrThrow {
                        val ref = getReference<MethodReference>()
                        opcode == Opcode.INVOKE_VIRTUAL &&
                                ref?.definingClass == definingClass &&
                                ref.returnType == "V" &&
                                ref.parameterTypes.size == 3 &&
                                ref.parameterTypes[1].toString() == "I"
                    }
                    val handlerRef = getInstruction<ReferenceInstruction>(handlerCallIndex).reference as MethodReference
                    val handlerMethod = findMutableClassOrThrow(definingClass).methods.first { m ->
                        m.name == handlerRef.name &&
                                m.parameterTypes.map { p -> p.toString() } ==
                                handlerRef.parameterTypes.map { p -> p.toString() }
                    }

                    val builderCallIndex = handlerMethod.indexOfFirstInstructionOrThrow {
                        val ref = getReference<MethodReference>()
                        (opcode == Opcode.INVOKE_INTERFACE || opcode == Opcode.INVOKE_INTERFACE_RANGE) &&
                                ref?.returnType == "Landroid/view/View;" &&
                                ref.parameterTypes.size >= 3 &&
                                ref.parameterTypes[0].toString() == "Ljava/lang/CharSequence;" &&
                                ref.parameterTypes[1].toString() == "Ljava/lang/CharSequence;" &&
                                ref.parameterTypes[2].toString() == "Z"
                    }
                    val nameFieldIndex = handlerMethod.indexOfFirstInstructionReversedOrThrow(
                        builderCallIndex,
                        Opcode.IGET_OBJECT
                    )
                    val nameFieldRef = handlerMethod
                        .getInstruction<ReferenceInstruction>(nameFieldIndex).reference as FieldReference

                    val tabRegister = getInstruction<FiveRegisterInstruction>(handlerCallIndex).registerD
                    val tabType = nameFieldRef.definingClass
                    val typedTabFieldIndex = implementation!!.instructions.indexOfFirst {
                        val reference = it.getReference<FieldReference>()
                        it.opcode == Opcode.IGET_OBJECT &&
                                reference?.type == tabType &&
                                (it as TwoRegisterInstruction).registerB == tabRegister
                    }
                    val tabFieldIndex = if (typedTabFieldIndex >= 0) {
                        typedTabFieldIndex
                    } else {
                        // 21.45 stores the protobuf as Object and casts it inside the loop.
                        val castIndex = indexOfFirstInstructionOrThrow {
                            opcode == Opcode.CHECK_CAST && getReference<TypeReference>()?.type == tabType
                        }
                        indexOfFirstInstructionReversedOrThrow(castIndex, Opcode.IGET_OBJECT)
                    }
                    val tabFieldReference = getInstruction<ReferenceInstruction>(tabFieldIndex).reference
                    val scratchRegister = findFreeRegister(handlerCallIndex, tabRegister, iteratorRegister)
                    val tabCastInstruction = if (typedTabFieldIndex >= 0) {
                        ""
                    } else {
                        "check-cast v$scratchRegister, $tabType"
                    }

                    addInstructionsWithLabels(
                        handlerCallIndex, """
                            iget-object v$scratchRegister, v$tabRegister, $tabFieldReference
                            $tabCastInstruction
                            iget-object v$scratchRegister, v$scratchRegister, $nameFieldRef
                            invoke-static {v$scratchRegister}, $FEED_CLASS_DESCRIPTOR->hideChannelTab(Ljava/lang/String;)Z
                            move-result v$scratchRegister
                            if-eqz v$scratchRegister, :ignore
                            invoke-interface {v$iteratorRegister}, Ljava/util/Iterator;->remove()V
                            goto :next_iterator
                            :ignore
                            nop
                            """, ExternalLabel("next_iterator", getInstruction(iteratorIndex))
                    )
                }

                val addAllIndex = indexOfFirstInstructionOrThrow {
                    val ref = getReference<MethodReference>()
                    ref?.name == "addAll" && ref.parameterTypes.size == 1
                }
                val addAllInstruction = getInstruction<FiveRegisterInstruction>(addAllIndex)

                addInstruction(
                    addAllIndex,
                    "invoke-static { v${addAllInstruction.registerC}, v${addAllInstruction.registerD} }, " +
                            "$FEED_CLASS_DESCRIPTOR->setChannelTabs(Ljava/util/List;Ljava/util/List;)V"
                )
            }
        }

        // endregion

        // region patch for narrow subscriptions rail

        narrowSubscriptionsRail()

        // endregion

        addLithoFilter(FEED_COMPONENTS_FILTER_CLASS_DESCRIPTOR)

        // The community posts are not hidden on the community page of a channel.
        addBrowseIdHook("$FEED_COMPONENTS_FILTER_CLASS_DESCRIPTOR->setBrowseId(Ljava/lang/String;)V")
        addSearchResultsHook("$FEED_COMPONENTS_FILTER_CLASS_DESCRIPTOR->clearBrowseId()V")

        addLithoFilter(FEED_VIDEO_VIEWS_FILTER_CLASS_DESCRIPTOR)
        if (is_20_21_or_greater) {
            addLithoFilter(KEYWORD_FILTER_CLASS_DESCRIPTOR)
        }
        addLithoFilter(AISLIST_FILTER_CLASS_DESCRIPTOR)
        if (is_20_21_or_greater) {
            addLithoFilter(VIDEO_DURATION_FILTER_CLASS_DESCRIPTOR)
            addLithoFilter(PREMIUM_EXCLUSIVE_VIDEO_FILTER_CLASS_DESCRIPTOR)
        } else {
            addLegacyElementFilter()
        }
        addWatchedVideosFilter()

        // region add settings

        val hideExpandableCard = if (is_20_26_or_greater) {
            "SETTINGS: HIDE_EXPANDABLE_CARD"
        } else {
            "SETTINGS: LEGACY_HIDE_EXPANDABLE_CARD"
        }

        addPreference(
            arrayOf(
                "PREFERENCE_SCREEN: FEED",
                "SETTINGS: HIDE_FEED_COMPONENTS",
                hideExpandableCard
            ),
            HIDE_FEED_COMPONENTS
        )

        // endregion

    }
}
