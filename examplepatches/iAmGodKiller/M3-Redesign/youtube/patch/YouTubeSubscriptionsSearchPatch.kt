package app.morphe.patches.youtube.layout.fullscreen

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.InstructionLocation.MatchFirst
import app.morphe.patcher.checkCast
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resourceLiteral
import app.morphe.patcher.string
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.morphe.patcher.util.getReference
import app.morphe.util.cloneMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val SUBS_SEARCH_EXTENSION_CLASS =
    "Lapp/morphe/extension/youtube/patches/fullscreen/YouTubeSubscriptionsSearchHelper;"

private const val SUBS_SEARCH_DRAWABLE_PATH =
    "res/drawable/morphe_subscriptions_search_button.xml"

private const val GET_PAGE_ID_STRING = ", getPageId="
private const val IS_INCOGNITO_STRING = ", isIncognito="

/**
 * Toolbar icon matching official Morphe's Channel Search and Playlist Search vector geometry
 * (24dp magnifying glass with YouTube's Subscriptions tab icon centered inside the lens).
 */
private val SUBS_SEARCH_ICON_VECTOR_XML = """
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:pathData="M3,11a8,8 0,1 0,16 0a8,8 0,1 0,-16 0M16.66,16.66L21,21"
        android:strokeWidth="2"
        android:strokeColor="@android:color/white"
        android:strokeLineCap="round" />
    <path
        android:pathData="M8.5,6.8L13.5,6.8M7.5,8.4L14.5,8.4"
        android:strokeWidth="1.2"
        android:strokeColor="@android:color/white"
        android:strokeLineCap="round" />
    <path
        android:fillColor="@android:color/white"
        android:fillType="evenOdd"
        android:pathData="M7.6,9.9H14.4A0.9,0.9 0,0 1,15.3 10.8V14.3A0.9,0.9 0,0 1,14.4 15.2H7.6A0.9,0.9 0,0 1,6.7 14.3V10.8A0.9,0.9 0,0 1,7.6 9.9ZM10.0,11.15V13.95L12.55,12.55Z" />
</vector>
""".trimIndent()

/**
 * Matches YouTube's toolbar button binder (same fingerprint as official Morphe's ToolBarButtonFingerprint).
 */
private object YtSubsToolBarButtonFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    filters = listOf(
        resourceLiteral(ResourceType.ID, "menu_item_view"),
        methodCall(smali = "Landroid/view/MenuItem;->setShowAsAction(I)V"),
        methodCall(
            opcode = Opcode.INVOKE_STATIC,
            returnType = "L",
            parameters = listOf("I")
        ),
        opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
        methodCall(
            opcode = Opcode.INVOKE_INTERFACE,
            returnType = "I",
            parameters = listOf("L")
        ),
        opcode(Opcode.MOVE_RESULT, MatchAfterImmediately()),
        fieldAccess(
            opcode = Opcode.IGET_OBJECT,
            type = "Landroid/widget/ImageView;",
            location = MatchAfterWithin(6)
        ),
        methodCall(
            definingClass = "Landroid/content/res/Resources;",
            name = "getDrawable",
            location = MatchAfterWithin(8)
        ),
        methodCall(
            definingClass = "Landroid/widget/ImageView;",
            name = "setImageDrawable",
            location = MatchAfterWithin(4)
        )
    )
)

/**
 * Matches YouTube's BrowseFragment.onCreateView to identify every browse page (e.g. FEsubscriptions).
 */
private object YtSubsBrowseFragmentOnCreateViewFingerprint : Fingerprint(
    returnType = "Landroid/view/View;",
    parameters = listOf(
        "Landroid/view/LayoutInflater;",
        "Landroid/view/ViewGroup;",
        "Landroid/os/Bundle;"
    ),
    filters = listOf(
        string("Browse Fragment was given a navigation endpoint without browse data.")
    )
)

/**
 * Matches SearchResultsFragment.onCreateView so returning to Search clears the active browse ID.
 */
private object YtSubsSearchResultsFragmentOnCreateViewFingerprint : Fingerprint(
    returnType = "Landroid/view/View;",
    parameters = listOf(
        "Landroid/view/LayoutInflater;",
        "Landroid/view/ViewGroup;",
        "Landroid/os/Bundle;"
    ),
    filters = listOf(
        string("search_cache_key")
    )
)

/**
 * Matches YouTube's bottom navigation bar enum class containing PIVOT_SUBSCRIPTIONS.
 */
private object YtSubsNavigationEnumFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.STATIC, AccessFlags.CONSTRUCTOR),
    strings = listOf(
        "PIVOT_HOME",
        "TAB_SHORTS",
        "CREATION_TAB_LARGE",
        "PIVOT_SUBSCRIPTIONS",
        "TAB_ACTIVITY",
        "VIDEO_LIBRARY_WHITE",
        "INCOGNITO_CIRCLE"
    )
)

/**
 * Matches the PivotBar controller constructor anchoring tab creation.
 */
private object YtSubsPivotBarConstructorFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    filters = listOf(
        string("com.google.android.apps.youtube.app.endpoint.flags")
    )
)

/**
 * Matches the method that binds navigation enum entries to inflated PivotBar tab views.
 */
private object YtSubsInitializeButtonsFingerprint : Fingerprint(
    classFingerprint = YtSubsPivotBarConstructorFingerprint,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    filters = listOf(
        string("FEvideo_picker")
    )
)

/**
 * Matches PivotBar's tab selection method that updates the selected state on a tab view.
 */
private object YtSubsPivotBarSetSelectedFingerprint : Fingerprint(
    definingClass = PIVOT_BAR_CLASS,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("I", "Z"),
    filters = listOf(
        methodCall(name = "setSelected")
    )
)

/**
 * Matches YouTube's TabListController (detects A/B layout where Subscriptions is a top tab).
 */
private object YtSubsTabListControllerFingerprint : Fingerprint(
    filters = listOf(
        string("Tab's description cannot be generated due to a formatting error.")
    )
)

/**
 * Matches TabListController tab selection carrying the selected tab identifier string.
 */
private object YtSubsTabListControllerTabSelectedFingerprint : Fingerprint(
    classFingerprint = YtSubsTabListControllerFingerprint,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("I", "Z", "Z"),
    filters = listOf(
        fieldAccess(
            opcode = Opcode.IGET_OBJECT,
            type = "Ljava/lang/String;"
        ),
        methodCall(
            opcode = Opcode.INVOKE_VIRTUAL,
            returnType = "V",
            parameters = listOf("Ljava/lang/String;"),
            location = MatchAfterImmediately()
        )
    )
)

/**
 * Matches Cronet UrlRequest builder to capture Authorization and X-Goog-Visitor-Id headers
 * (same fingerprint as official Morphe's BuildRequestFingerprint).
 */
private object YtSubsBuildRequestFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Lorg/chromium/net/UrlRequest",
    filters = listOf(
        methodCall(
            opcode = Opcode.INVOKE_VIRTUAL,
            name = "newUrlRequestBuilder",
            parameters = listOf(
                "Ljava/lang/String;",
                "Lorg/chromium/net/UrlRequest\$Callback;",
                "Ljava/util/concurrent/Executor;"
            )
        ),
        methodCall(
            smali = "Lorg/chromium/net/UploadDataProviders;->create([B)Lorg/chromium/net/UploadDataProvider;",
            location = MatchAfterWithin(6)
        ),
        methodCall(
            opcode = Opcode.INVOKE_INTERFACE,
            smali = "Ljava/util/Map;->entrySet()Ljava/util/Set;",
            location = MatchAfterWithin(10)
        ),
        methodCall(
            opcode = Opcode.INVOKE_VIRTUAL,
            name = "ordinal"
        ),
        methodCall(
            opcode = Opcode.INVOKE_VIRTUAL,
            name = "setPriority"
        )
    )
)

/**
 * Matches AccountIdentity.toString() to locate the X-Goog-PageId getter (same as official AuthHookPatch).
 */
private object YtSubsAccountIdentityToStringFingerprint : Fingerprint(
    name = "toString",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
    strings = listOf(
        GET_PAGE_ID_STRING,
        IS_INCOGNITO_STRING
    )
)

private fun findFieldFromToStringOrNull(method: Method, fieldPrefix: String): FieldReference? {
    val instrs = method.implementation?.instructions?.toList() ?: return null
    val strIndex = instrs.indexOfFirst { insn ->
        val ref = (insn as? ReferenceInstruction)?.getReference<StringReference>()
        ref != null && ref.string.contains(fieldPrefix)
    }
    if (strIndex < 0) return null
    val end = minOf(strIndex + 12, instrs.size)
    for (i in (strIndex + 1) until end) {
        val insn = instrs[i]
        if (insn.opcode == Opcode.IGET_OBJECT || insn.opcode == Opcode.IGET_BOOLEAN) {
            val fieldRef = (insn as? ReferenceInstruction)?.getReference<FieldReference>()
            if (fieldRef != null && fieldRef.definingClass == method.definingClass) {
                return fieldRef
            }
        }
    }
    return null
}

private fun Instruction.argRegisterAt(position: Int): Int? = when (this) {
    is FiveRegisterInstruction -> when (position) {
        0 -> if (registerCount > 0) registerC else null
        1 -> if (registerCount > 1) registerD else null
        2 -> if (registerCount > 2) registerE else null
        3 -> if (registerCount > 3) registerF else null
        4 -> if (registerCount > 4) registerG else null
        else -> null
    }
    is RegisterRangeInstruction ->
        if (position in 0 until registerCount) startRegister + position else null
    else -> null
}

/**
 * Reflection helper in ProtoStuff used by Litho's element protobuf parser (local offline fallback).
 */
private object YtSubsProtoStuffReflectionFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PRIVATE, AccessFlags.STATIC),
    parameters = listOf(),
    returnType = "Ljava/lang/reflect/Field;",
    filters = listOf(
        string("buf"),
        methodCall(opcode = Opcode.INVOKE_VIRTUAL, name = "getDeclaredField"),
        methodCall(opcode = Opcode.INVOKE_VIRTUAL, name = "setAccessible")
    )
)

/**
 * Extracts raw Element protobuf bytes before Litho converts them into UI components.
 */
private object YtSubsNewElementProtoParserFingerprint : Fingerprint(
    classFingerprint = YtSubsProtoStuffReflectionFingerprint,
    isStatic = true,
    parameters = listOf("L"),
    returnType = "[B",
    filters = listOf(
        checkCast("[B")
    )
)

@Suppress("unused")
val subscriptionsTabSearchPatch = patch(
    name = "Subscriptions tab search",
    description = "Adds a dedicated Subscriptions search icon to YouTube's toolbar on the Subscriptions tab to search your subscription feed videos and subscribed channels.",
    default = false
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_ANY)
    extendWith("extensions/ytfullscreen.mpe")

    execute {
        registerYouTubeStringArrays(
            entriesName = "morphe_yt_subs_search_default_mode_entries",
            entries = listOf("Videos first", "Channels first"),
            valuesName = "morphe_yt_subs_search_default_mode_values",
            values = listOf("VIDEOS", "CHANNELS")
        )
        registerYouTubeAddonScreen(
            targetScreenKey = "morphe_feed_screen",
            screenKey = "morphe_yt_subs_search_screen",
            title = "Subscriptions tab search",
            summary = "Search videos and channels strictly within your Subscriptions feed"
        ) {
            appendCategory(
                key = "morphe_yt_subs_search_main_cat",
                title = "Subscriptions search"
            ) {
                appendSwitch(
                    key = "morphe_yt_subs_search_enabled",
                    title = "Enable Subscriptions tab search",
                    summary = "Open scoped Subscriptions search when tapping the search icon on the Subscriptions tab"
                )
                appendList(
                    key = "morphe_yt_subs_search_default_mode",
                    title = "Default results filter",
                    entriesArray = "morphe_yt_subs_search_default_mode_entries",
                    entryValuesArray = "morphe_yt_subs_search_default_mode_values"
                )
                appendSwitch(
                    key = "morphe_yt_subs_search_include_shorts",
                    title = "Include Shorts in results",
                    summary = "Show Shorts uploaded by subscribed channels in Subscriptions search results"
                )
                appendSeekBar(
                    key = "morphe_yt_subs_search_max_pages",
                    title = "Max feed pages to index",
                    summary = "How many Subscriptions feed pages to index for search (2 to 15 pages)"
                )
            }
            appendCategory(
                key = "morphe_yt_subs_search_reset_cat",
                title = "Reset"
            ) {
                appendResetPreference(
                    key = "morphe_yt_subs_search_reset",
                    title = "Reset Subscriptions search settings",
                    summary = "Restore Subscriptions search defaults"
                )
            }
        }
        val iconFile = resourceFile(SUBS_SEARCH_DRAWABLE_PATH)
        iconFile.parentFile?.mkdirs()
        iconFile.writeText(SUBS_SEARCH_ICON_VECTOR_XML)
    }

    finalize {
        hookYouTubePreferenceFragmentIfNeeded()

        // 1. Register MainActivity lifecycle tracking.
        YtFullscreenMainActivityOnCreateFingerprint.clearMatch()
        YtFullscreenMainActivityOnCreateFingerprint.method.addInstruction(
            0,
            "invoke-static/range { p0 .. p0 }, " +
                "$SUBS_SEARCH_EXTENSION_CLASS->onMainActivityCreated(Landroid/app/Activity;)V"
        )

        // 2. Hook YouTube's top toolbar button binding (same pattern as official ToolBarHookPatch
        //    + ChannelSearchPatch) to add our dedicated Subscriptions search icon beside global search.
        YtSubsToolBarButtonFingerprint.clearMatch()
        val toolbarMatches = runCatching { YtSubsToolBarButtonFingerprint.matchAll() }
            .getOrElse { emptyList() }
        if (toolbarMatches.isEmpty()) {
            throw PatchException(
                "Failed to locate YouTube toolbar button binding method for Subscriptions tab search."
            )
        }
        toolbarMatches.forEach { match ->
            match.method.apply {
                val instrs = implementation?.instructions?.toList() ?: return@apply
                val alreadyHooked = instrs.any { insn ->
                    val ref = (insn as? ReferenceInstruction)?.getReference<MethodReference>()
                    ref != null
                        && ref.definingClass == SUBS_SEARCH_EXTENSION_CLASS
                        && ref.name == "setToolbarImageView"
                }
                if (alreadyHooked) {
                    return@apply
                }

                val enumIndex = match.instructionMatches[3].index
                val enumRegister = getInstruction<OneRegisterInstruction>(enumIndex).registerA
                val imageViewIndex = match.instructionMatches[6].index
                val imageViewRegister = getInstruction<OneRegisterInstruction>(imageViewIndex).registerA

                // Insert higher index first so enumIndex stays valid, matching official ToolbarHookPatch.
                addInstructionsAtControlFlowLabel(
                    imageViewIndex + 1,
                    "invoke-static/range { v$imageViewRegister .. v$imageViewRegister }, " +
                        "$SUBS_SEARCH_EXTENSION_CLASS->setToolbarImageView(Landroid/widget/ImageView;)V"
                )
                addInstructionsAtControlFlowLabel(
                    enumIndex + 1,
                    "invoke-static/range { v$enumRegister .. v$enumRegister }, " +
                        "$SUBS_SEARCH_EXTENSION_CLASS->setToolbarIconEnum(Ljava/lang/Enum;)V"
                )
            }
        }

        // 3. Hook BrowseFragment browse IDs and SearchResultsFragment (same pattern as official
        //    BrowseIdHookPatch) so the toolbar icon only shows on Subscriptions (FEsubscriptions/FEchannels).
        YtSubsBrowseFragmentOnCreateViewFingerprint.clearMatch()
        runCatching { YtSubsBrowseFragmentOnCreateViewFingerprint.matchAll() }
            .getOrElse { emptyList() }
            .firstOrNull()
            ?.let { browseMatch ->
                browseMatch.method.apply {
                    val instrs = implementation?.instructions?.toList() ?: return@let
                    val errorStrIndex = browseMatch.instructionMatches.first().index

                    // Find the navigation endpoint IGET_OBJECT field read on `this` preceding the error string.
                    val endpointIndex = (errorStrIndex - 1 downTo 0).firstOrNull { idx ->
                        val insn = instrs[idx]
                        if (insn.opcode != Opcode.IGET_OBJECT) return@firstOrNull false
                        val ref = (insn as? ReferenceInstruction)?.getReference<FieldReference>()
                        ref != null && ref.definingClass == definingClass
                    } ?: return@let

                    val endpointInsn = getInstruction<TwoRegisterInstruction>(endpointIndex)
                    val endpointReg = endpointInsn.registerA
                    val endpointField = getInstruction<ReferenceInstruction>(endpointIndex)
                        .getReference<FieldReference>() ?: return@let

                    val browseDataExtensionIndex = (endpointIndex + 1 until instrs.size).firstOrNull { idx ->
                        instrs[idx].opcode == Opcode.SGET_OBJECT
                    } ?: return@let
                    val browseDataExtensionField = getInstruction<ReferenceInstruction>(browseDataExtensionIndex)
                        .getReference<FieldReference>() ?: return@let

                    val browseIdMethod = runCatching {
                        Fingerprint(
                            accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
                            returnType = "Ljava/lang/String;",
                            parameters = listOf(endpointField.type),
                            filters = listOf(
                                fieldAccess(
                                    opcode = Opcode.SGET_OBJECT,
                                    definingClass = browseDataExtensionField.definingClass,
                                    name = browseDataExtensionField.name,
                                    type = browseDataExtensionField.type
                                ),
                                fieldAccess(opcode = Opcode.IGET_OBJECT, type = "Ljava/lang/String;")
                            )
                        ).matchAll().first().method
                    }.getOrNull() ?: return@let

                    // Report browseId whenever BrowseFragment creates its view.
                    addInstructionsAtControlFlowLabel(
                        endpointIndex + 1,
                        """
                            if-eqz v$endpointReg, :subs_skip_view_browse
                            invoke-static/range { v$endpointReg .. v$endpointReg }, $browseIdMethod
                            move-result-object t0
                            invoke-static { t0 }, $SUBS_SEARCH_EXTENSION_CLASS->setBrowseId(Ljava/lang/String;)V
                            :subs_skip_view_browse
                        """.trimIndent()
                    )

                    // Also report browseId whenever BrowseFragment is handed a new/cached endpoint.
                    runCatching {
                        Fingerprint(
                            definingClass = definingClass,
                            returnType = "V",
                            parameters = listOf(endpointField.type),
                            filters = listOf(
                                fieldAccess(
                                    opcode = Opcode.IPUT_OBJECT,
                                    definingClass = endpointField.definingClass,
                                    name = endpointField.name,
                                    type = endpointField.type
                                )
                            )
                        ).matchAll()
                    }.getOrElse { emptyList() }.forEach { setterMatch ->
                        setterMatch.method.addInstructionsAtControlFlowLabel(
                            0,
                            """
                                move-object/from16 t0, p1
                                if-eqz t0, :subs_skip_set_browse
                                invoke-static { t0 }, $browseIdMethod
                                move-result-object t0
                                invoke-static { t0 }, $SUBS_SEARCH_EXTENSION_CLASS->setBrowseId(Ljava/lang/String;)V
                                :subs_skip_set_browse
                            """.trimIndent()
                        )
                    }
                }
            }

        YtSubsSearchResultsFragmentOnCreateViewFingerprint.clearMatch()
        runCatching { YtSubsSearchResultsFragmentOnCreateViewFingerprint.matchAll() }
            .getOrElse { emptyList() }
            .forEach { searchMatch ->
                searchMatch.method.addInstruction(
                    0,
                    "invoke-static { }, $SUBS_SEARCH_EXTENSION_CLASS->clearBrowseId()V"
                )
            }

        // 4. Hook PivotBar tab creation & selection (+ 21.35+ top tab controller) so returning to
        //    a kept Subscriptions tab immediately restores the toolbar icon.
        YtSubsNavigationEnumFingerprint.clearMatch()
        val navigationEnumClassName = runCatching { YtSubsNavigationEnumFingerprint.matchAll() }
            .getOrElse { emptyList() }
            .firstOrNull { !it.originalClassDef.type.startsWith("Lapp/morphe") }
            ?.originalClassDef
            ?.type

        if (navigationEnumClassName != null) {
            YtSubsPivotBarConstructorFingerprint.clearMatch()
            YtSubsInitializeButtonsFingerprint.clearMatch()
            runCatching { YtSubsInitializeButtonsFingerprint.matchAll() }
                .getOrElse { emptyList() }
                .forEach { initMatch ->
                    initMatch.method.apply {
                        val instrs = implementation?.instructions?.toList() ?: return@apply
                        val alreadyHooked = instrs.any { insn ->
                            val ref = (insn as? ReferenceInstruction)?.getReference<MethodReference>()
                            ref != null
                                && ref.definingClass == SUBS_SEARCH_EXTENSION_CLASS
                                && ref.name == "onNavigationEnumLoaded"
                        }
                        if (alreadyHooked) {
                            return@apply
                        }

                        for (i in instrs.indices.reversed()) {
                            if (i + 1 >= instrs.size || instrs[i + 1].opcode != Opcode.MOVE_RESULT_OBJECT) {
                                continue
                            }
                            val insn = instrs[i]
                            val ref = (insn as? ReferenceInstruction)?.getReference<MethodReference>() ?: continue
                            val resultReg = (instrs[i + 1] as OneRegisterInstruction).registerA

                            if ((insn.opcode == Opcode.INVOKE_STATIC || insn.opcode == Opcode.INVOKE_STATIC_RANGE)
                                && ref.definingClass == navigationEnumClassName
                                && ref.returnType == navigationEnumClassName
                            ) {
                                addInstruction(
                                    i + 2,
                                    "invoke-static/range { v$resultReg .. v$resultReg }, " +
                                        "$SUBS_SEARCH_EXTENSION_CLASS->onNavigationEnumLoaded(Ljava/lang/Enum;)V"
                                )
                            } else if ((insn.opcode == Opcode.INVOKE_VIRTUAL || insn.opcode == Opcode.INVOKE_VIRTUAL_RANGE)
                                && ref.definingClass == PIVOT_BAR_CLASS
                                && ref.returnType == "Landroid/view/View;"
                            ) {
                                val params = ref.parameterTypes
                                val isImageResourceStyledTab = params.size == 4
                                    && params[1].toString() == "Z"
                                    && params[2].toString() == "I"
                                val isStandardTab = params.firstOrNull()?.toString() == "Landroid/graphics/drawable/Drawable;"
                                    || params.firstOrNull()?.toString() == "I"

                                if (isImageResourceStyledTab || isStandardTab) {
                                    addInstruction(
                                        i + 2,
                                        "invoke-static/range { v$resultReg .. v$resultReg }, " +
                                            "$SUBS_SEARCH_EXTENSION_CLASS->onNavigationTabLoaded(Landroid/view/View;)V"
                                    )
                                }
                            }
                        }
                    }
                }
        }

        YtSubsPivotBarSetSelectedFingerprint.clearMatch()
        runCatching { YtSubsPivotBarSetSelectedFingerprint.matchAll() }
            .getOrElse { emptyList() }
            .forEach { match ->
                match.method.apply {
                    val instrs = implementation?.instructions?.toList() ?: return@apply
                    val alreadyHooked = instrs.any { insn ->
                        val ref = (insn as? ReferenceInstruction)?.getReference<MethodReference>()
                        ref != null
                            && ref.definingClass == SUBS_SEARCH_EXTENSION_CLASS
                            && ref.name == "onPivotTabSelected"
                    }
                    if (alreadyHooked) {
                        return@apply
                    }

                    val index = match.instructionMatches.first().index
                    val callInsn = implementation?.instructions?.elementAtOrNull(index)
                    when (callInsn) {
                        is FiveRegisterInstruction -> {
                            addInstruction(
                                index + 1,
                                "invoke-static { v${callInsn.registerC}, v${callInsn.registerD} }, " +
                                    "$SUBS_SEARCH_EXTENSION_CLASS->onPivotTabSelected(Landroid/view/View;Z)V"
                            )
                        }
                        is RegisterRangeInstruction -> {
                            val start = callInsn.startRegister
                            val end = start + 1
                            addInstruction(
                                index + 1,
                                "invoke-static/range { v$start .. v$end }, " +
                                    "$SUBS_SEARCH_EXTENSION_CLASS->onPivotTabSelected(Landroid/view/View;Z)V"
                            )
                        }
                    }
                }
            }

        YtSubsTabListControllerFingerprint.clearMatch()
        YtSubsTabListControllerTabSelectedFingerprint.clearMatch()
        runCatching { YtSubsTabListControllerTabSelectedFingerprint.matchAll() }
            .getOrElse { emptyList() }
            .forEach { tabMatch ->
                tabMatch.method.apply {
                    val index = tabMatch.instructionMatches.first().index
                    val tabIdRegister = getInstruction<TwoRegisterInstruction>(index).registerA
                    addInstruction(
                        index + 1,
                        "invoke-static/range { v$tabIdRegister .. v$tabIdRegister }, " +
                            "$SUBS_SEARCH_EXTENSION_CLASS->onBrowseTabSelected(Ljava/lang/String;)V"
                    )
                }
            }

        // 5. Hook InnerTube request headers & account pageId (same pattern as official AuthHookPatch
        //    + BuildRequestPatch) so Subscriptions search can paginate FEsubscriptions & FEchannels.
        YtSubsBuildRequestFingerprint.clearMatch()
        runCatching { YtSubsBuildRequestFingerprint.matchAll() }
            .getOrElse { emptyList() }
            .forEach { reqMatch ->
                reqMatch.method.apply {
                    val builderMatch = reqMatch.instructionMatches.first()
                    val urlReg = builderMatch.instruction.argRegisterAt(1) ?: return@apply
                    val mapReg = reqMatch.instructionMatches[2].instruction.argRegisterAt(0) ?: return@apply
                    if (urlReg < 16 && mapReg < 16) {
                        addInstructionsAtControlFlowLabel(
                            builderMatch.index,
                            "invoke-static { v$urlReg, v$mapReg }, " +
                                "$SUBS_SEARCH_EXTENSION_CLASS->setRequestHeaders(Ljava/lang/String;Ljava/util/Map;)V"
                        )
                    }
                }
            }

        YtSubsAccountIdentityToStringFingerprint.clearMatch()
        runCatching { YtSubsAccountIdentityToStringFingerprint.matchAll() }
            .getOrElse { emptyList() }
            .firstOrNull()
            ?.let { identityMatch ->
                val identityClass = identityMatch.originalClassDef.type
                val toStringMethod = identityMatch.method

                findFieldFromToStringOrNull(toStringMethod, GET_PAGE_ID_STRING)?.let { pageIdField ->
                    runCatching {
                        Fingerprint(
                            definingClass = identityClass,
                            returnType = "Ljava/lang/String;",
                            accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
                            parameters = listOf(),
                            filters = listOf(
                                fieldAccess(
                                    opcode = Opcode.IGET_OBJECT,
                                    definingClass = pageIdField.definingClass,
                                    name = pageIdField.name,
                                    type = pageIdField.type,
                                    location = MatchFirst()
                                ),
                                opcode(
                                    opcode = Opcode.RETURN_OBJECT,
                                    location = MatchAfterImmediately()
                                )
                            )
                        ).matchAll()
                    }.getOrElse { emptyList() }.forEach { pageMatch ->
                        pageMatch.method.apply {
                            val index = pageMatch.instructionMatches.first().index
                            val reg = getInstruction<TwoRegisterInstruction>(index).registerA
                            addInstruction(
                                index + 1,
                                "invoke-static/range { v$reg .. v$reg }, " +
                                    "$SUBS_SEARCH_EXTENSION_CLASS->setPageId(Ljava/lang/String;)V"
                            )
                        }
                    }
                }

                findFieldFromToStringOrNull(toStringMethod, IS_INCOGNITO_STRING)?.let { incognitoField ->
                    runCatching {
                        Fingerprint(
                            definingClass = identityClass,
                            returnType = "Z",
                            accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
                            parameters = listOf(),
                            filters = listOf(
                                fieldAccess(
                                    opcode = Opcode.IGET_BOOLEAN,
                                    definingClass = incognitoField.definingClass,
                                    name = incognitoField.name,
                                    type = incognitoField.type,
                                    location = MatchFirst()
                                ),
                                opcode(
                                    opcode = Opcode.RETURN,
                                    location = MatchAfterImmediately()
                                )
                            )
                        ).matchAll()
                    }.getOrElse { emptyList() }.forEach { incogMatch ->
                        incogMatch.method.apply {
                            val index = incogMatch.instructionMatches.first().index
                            val reg = getInstruction<TwoRegisterInstruction>(index).registerA
                            addInstruction(
                                index + 1,
                                "invoke-static/range { v$reg .. v$reg }, " +
                                    "$SUBS_SEARCH_EXTENSION_CLASS->setIncognitoStatus(Z)V"
                            )
                        }
                    }
                }
            }

        // 6. Tap Litho Element protobuf bytes on Subscriptions as an instant local supplement/fallback.
        //    Clone the matched parser verbatim (preserving its try/catch blocks and register types)
        //    and wrap at index 0 outside all try blocks using local v0 when available so ART never
        //    sees an exception edge merging p0 (bdci) with [B (fixes VerifyError in patch_parseNewElement).
        YtSubsProtoStuffReflectionFingerprint.clearMatch()
        YtSubsNewElementProtoParserFingerprint.clearMatch()
        runCatching { YtSubsNewElementProtoParserFingerprint.matchAll() }
            .getOrElse { emptyList() }
            .forEach { parserMatch ->
                parserMatch.method.apply {
                    val impl = implementation ?: return@apply
                    val instrs = impl.instructions.toList()
                    val alreadyHooked = instrs.any { insn ->
                        val ref = (insn as? ReferenceInstruction)?.getReference<MethodReference>()
                        ref != null
                            && ref.definingClass == SUBS_SEARCH_EXTENSION_CLASS
                            && ref.name == "onElementProtoBytes"
                    }
                    if (alreadyHooked) {
                        return@apply
                    }

                    var helperName = "patch_parseSubsElement"
                    var suffix = 0
                    while (parserMatch.classDef.methods.any { it.name == helperName }) {
                        suffix++
                        helperName = "patch_parseSubsElement_$suffix"
                    }
                    val helperMethod = cloneMutable(name = helperName)
                    parserMatch.classDef.methods.add(helperMethod)
                    val resultReg = if (impl.registerCount > parameterTypes.size) "v0" else "p0"
                    addInstructions(
                        0,
                        """
                            invoke-static/range { p0 .. p0 }, $helperMethod
                            move-result-object $resultReg
                            invoke-static/range { $resultReg .. $resultReg }, $SUBS_SEARCH_EXTENSION_CLASS->onElementProtoBytes([B)V
                            return-object $resultReg
                        """
                    )
                }
            }
    }
}
