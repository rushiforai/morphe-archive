package app.morphe.patches.music.layout.miniplayer.m3navigation

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchFirst
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.checkCast
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resourceLiteral
import app.morphe.patcher.string
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.morphe.patcher.util.addPatchInterface
import app.morphe.util.cloneMutable
import app.morphe.util.findInstructionIndicesReversedOrThrow
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Field
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val PLAYLIST_LIKE_CLASS =
    "Lapp/morphe/extension/music/patches/miniplayer/PlaylistLikeButtonFilter;"
private const val COMMAND_EXECUTOR_INTERFACE =
    "Lapp/morphe/extension/music/patches/miniplayer/PlaylistLikeButtonFilter\$CommandExecutor;"
private const val TWO_COLUMN_BRIDGE_INTERFACE =
    "Lapp/morphe/extension/music/patches/miniplayer/PlaylistLikeButtonFilter\$TwoColumnPresenterBridge;"
private const val COMPONENT_HOST_BRIDGE_INTERFACE =
    "Lapp/morphe/extension/music/patches/miniplayer/PlaylistLikeButtonFilter\$ComponentHostBridge;"
private const val TEXT_CONTENT_BRIDGE_INTERFACE =
    "Lapp/morphe/extension/music/patches/miniplayer/PlaylistLikeButtonFilter\$TextContentBridge;"
private const val COMPONENT_HOST_CLASS = "Lcom/facebook/litho/ComponentHost;"
private const val TEXT_CONTENT_CLASS = "Lcom/facebook/litho/TextContent;"
private const val EXTENSION_REGISTRY_CLASS = "Lcom/google/protobuf/ExtensionRegistryLite;"
private const val SWIPE_LAYOUT_CLASS =
    "Lcom/google/android/libraries/youtube/common/ui/swipelayout/SwipeLayout;"
private const val ACCOUNT_SCOPE_ROUTER_FRAGMENT_TAG =
    "com.google.android.apps.youtube.app.endpoint.routers.AccountScopeCommandRouterFragment"

/**
 * Reflection helper in ProtoStuff used by Litho's element proto parser.
 */
private object PlaylistProtoStuffReflectionFingerprint : Fingerprint(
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
private object PlaylistNewElementProtoParserFingerprint : Fingerprint(
    classFingerprint = PlaylistProtoStuffReflectionFingerprint,
    isStatic = true,
    parameters = listOf("L"),
    returnType = "[B",
    filters = listOf(
        checkCast("[B")
    )
)

/**
 * Reads the single payload bytes of an EntityMutationPayload sent by the server.
 */
private object PlaylistEntityMutationPayloadFingerprint : Fingerprint(
    returnType = "[B",
    strings = listOf("There can be only one field in EntityMutationPayload")
)

/**
 * Service endpoint name field on InnerTube request base class.
 */
private object PlaylistEndpointServiceNameFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PROTECTED, AccessFlags.FINAL),
    parameters = listOf(),
    returnType = "L",
    filters = listOf(
        string("serviceName"),
        fieldAccess(
            opcode = Opcode.IGET_OBJECT,
            definingClass = "this",
            type = "Ljava/lang/String;"
        )
    )
)

/**
 * Dislike request constructor used to identify the shared like/dislike/removelike base class.
 */
private object PlaylistDislikeRequestFingerprint : Fingerprint(
    name = "<init>",
    returnType = "V",
    filters = listOf(
        string("like/dislike")
    )
)

/**
 * Parameter check reading playlistId and videoId fields on the LikeTarget proto.
 */
private object PlaylistLikeRequestParameterCheckFingerprint : Fingerprint(
    definingClass = { PlaylistDislikeRequestFingerprint.originalClassDef.superclass!! },
    accessFlags = listOf(AccessFlags.PROTECTED, AccessFlags.FINAL),
    parameters = listOf(),
    filters = listOf(
        fieldAccess(opcode = Opcode.IGET_OBJECT, type = "Ljava/lang/String;"),
        methodCall(opcode = Opcode.INVOKE_VIRTUAL, smali = "Ljava/lang/String;->isEmpty()Z"),
        fieldAccess(opcode = Opcode.IGET_OBJECT, type = "Ljava/lang/String;")
    )
)

/**
 * Parses the LikeTarget into a like/dislike/removelike InnerTube request.
 */
private object PlaylistLikeEndpointParserFingerprint : Fingerprint(
    definingClass = { PlaylistDislikeRequestFingerprint.originalClassDef.superclass!! },
    returnType = "V",
    filters = listOf(
        fieldAccess(opcode = Opcode.SGET_OBJECT, location = MatchFirst()),
        fieldAccess(opcode = Opcode.IPUT_OBJECT, definingClass = "this"),
        string("")
    )
)

/**
 * Builds a Command holding a WatchEndpoint; exposes GeneratedMessageLite and Command.DEFAULT_INSTANCE.
 */
private object PlaylistWatchEndpointCommandBuilderFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "L",
    parameters = listOf(
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "I",
        "F",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Z"
    ),
    filters = listOf(
        fieldAccess(opcode = Opcode.SGET_OBJECT),
        methodCall(name = "createBuilder", opcode = Opcode.INVOKE_VIRTUAL),
        fieldAccess(opcode = Opcode.IPUT_OBJECT, type = "Ljava/lang/String;"),
        fieldAccess(opcode = Opcode.IPUT_OBJECT, type = "Ljava/lang/String;"),
        fieldAccess(opcode = Opcode.IPUT_BOOLEAN),
        fieldAccess(opcode = Opcode.IPUT, type = "I"),
        fieldAccess(opcode = Opcode.IPUT, type = "I"),
        fieldAccess(opcode = Opcode.SGET_OBJECT),
        fieldAccess(opcode = Opcode.SGET_OBJECT),
        methodCall(opcode = Opcode.INVOKE_VIRTUAL, returnType = "V", parameters = listOf("L", "Ljava/lang/Object;"))
    )
)

/**
 * Scoped CommandMappingFactory dispatching commands in Activity and Account scopes.
 */
private object PlaylistCommandResolverFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("L", "Ljava/util/Map;"),
    filters = listOf(
        methodCall(definingClass = "Ljava/util/concurrent/Executor;", name = "execute"),
        string("Unknown command not resolved", StringComparisonType.CONTAINS)
    )
)

/**
 * Composite AccountScopeCommandRouter delegating authenticated commands (including LikeEndpoint)
 * to AccountScopeCommandRouterFragment.
 */
private object PlaylistAccountScopeCommandRouterFingerprint : Fingerprint(
    filters = listOf(
        string(ACCOUNT_SCOPE_ROUTER_FRAGMENT_TAG)
    )
)

/**
 * Classic XML presenter binding two_column_item_content_parent song rows in regular playlists.
 */
private object PlaylistTwoColumnItemParentIdFingerprint : Fingerprint(
    filters = listOf(
        resourceLiteral(ResourceType.ID, "two_column_item_content_parent")
    )
)

/**
 * Secondary resource ID unique to classic music_two_column_item playlist rows.
 */
private object PlaylistContributorAvatarsIdFingerprint : Fingerprint(
    filters = listOf(
        resourceLiteral(ResourceType.ID, "contributor_avatars_container")
    )
)

/**
 * Now Playing "Up Next" queue song row layout (PlaylistPanelVideoPresenter).
 */
private object PlaylistPanelVideoItemLayoutFingerprint : Fingerprint(
    filters = listOf(
        resourceLiteral(ResourceType.LAYOUT, "playlist_panel_video_item")
    )
)

/**
 * Now Playing "Up Next" queue drag handle indicator.
 */
private object PlaylistPanelDragHandleIdFingerprint : Fingerprint(
    filters = listOf(
        resourceLiteral(ResourceType.ID, "drag_handle_indicator")
    )
)

/**
 * Litho ComponentHost.onLayout override (not obfuscated).
 */
private object PlaylistComponentHostLayoutFingerprint : Fingerprint(
    definingClass = COMPONENT_HOST_CLASS,
    name = "onLayout",
    returnType = "V",
    parameters = listOf("Z", "I", "I", "I", "I")
)

/**
 * Litho ComponentHost.dispatchDraw override (not obfuscated).
 */
private object PlaylistComponentHostDispatchDrawFingerprint : Fingerprint(
    definingClass = COMPONENT_HOST_CLASS,
    name = "dispatchDraw",
    returnType = "V",
    parameters = listOf("Landroid/graphics/Canvas;")
)

/**
 * Litho ComponentHost.dispatchTouchEvent override (not obfuscated).
 */
private object PlaylistComponentHostTouchFingerprint : Fingerprint(
    definingClass = COMPONENT_HOST_CLASS,
    name = "dispatchTouchEvent",
    returnType = "Z",
    parameters = listOf("Landroid/view/MotionEvent;")
)

/**
 * Litho ComponentHost.getTextContent() (not obfuscated).
 */
private object PlaylistComponentHostTextContentFingerprint : Fingerprint(
    definingClass = COMPONENT_HOST_CLASS,
    name = "getTextContent",
    returnType = TEXT_CONTENT_CLASS,
    parameters = listOf()
)

/**
 * Litho TextContent.getTextItems() (not obfuscated).
 */
private object PlaylistTextContentGetTextItemsFingerprint : Fingerprint(
    definingClass = TEXT_CONTENT_CLASS,
    name = "getTextItems",
    returnType = "Ljava/util/List;",
    parameters = listOf()
)

private fun lookupAppClassDef(type: String): ClassDef? {
    if (!type.startsWith("L") || isFrameworkType(type)) return null
    return runCatching { classDefBy(type) }.getOrNull()
}

private fun isSubclassOf(type: String, targetSuperType: String): Boolean {
    if (type == targetSuperType) return true
    var current: String? = type
    var depth = 0
    while (current != null && depth < 10) {
        if (current == targetSuperType) return true
        val def = lookupAppClassDef(current) ?: return false
        current = def.superclass
        depth++
    }
    return false
}

private fun implementsInterface(classDef: ClassDef, targetInterface: String): Boolean {
    var current: ClassDef? = classDef
    var depth = 0
    while (current != null && depth < 6) {
        if (targetInterface in current.interfaces) return true
        val sup = current.superclass ?: break
        current = lookupAppClassDef(sup)
        depth++
    }
    return false
}

private fun findCommandResolverInterface(
    startClassDef: ClassDef,
    resolveMethodName: String,
    commandClass: String
): String? {
    var current: ClassDef? = startClassDef
    var depth = 0
    while (current != null && depth < 4) {
        for (iface in current.interfaces) {
            val ifaceDef = lookupAppClassDef(iface) ?: continue
            val declaresResolve = ifaceDef.methods.any { m ->
                m.name == resolveMethodName &&
                    m.returnType == "V" &&
                    m.parameterTypes.size == 2 &&
                    m.parameterTypes[0].toString() == commandClass &&
                    m.parameterTypes[1].toString() == "Ljava/util/Map;"
            }
            if (declaresResolve) return iface
        }
        val sup = current.superclass ?: break
        current = lookupAppClassDef(sup)
        depth++
    }
    return null
}

private fun findProtoFieldInWrapper(wrapperType: String, messageClass: String): Field? {
    val wrapperDef = lookupAppClassDef(wrapperType) ?: return null
    return wrapperDef.instanceFields.firstOrNull { field ->
        !AccessFlags.PRIVATE.isSet(field.accessFlags) &&
            field.type.startsWith("L") &&
            isSubclassOf(field.type, messageClass)
    }
}

private fun findViewAccessor(classDef: ClassDef): Pair<Method?, Field?> {
    val viewReturnTypes = setOf(
        "Landroid/view/View;",
        "Landroid/view/ViewGroup;",
        "Landroid/widget/RelativeLayout;",
        "Landroid/widget/FrameLayout;",
        SWIPE_LAYOUT_CLASS
    )

    var current: ClassDef? = classDef
    var depth = 0
    while (current != null && depth < 4) {
        val sameClass = current.type == classDef.type
        val getter = current.methods.firstOrNull { m ->
            !AccessFlags.STATIC.isSet(m.accessFlags) &&
                !AccessFlags.ABSTRACT.isSet(m.accessFlags) &&
                !AccessFlags.SYNTHETIC.isSet(m.accessFlags) &&
                (sameClass || !AccessFlags.PRIVATE.isSet(m.accessFlags)) &&
                m.name != "<init>" &&
                m.parameterTypes.isEmpty() &&
                m.returnType in viewReturnTypes
        }
        if (getter != null) return getter to null
        val sup = current.superclass ?: break
        current = lookupAppClassDef(sup)
        depth++
    }

    current = classDef
    depth = 0
    while (current != null && depth < 4) {
        val sameClass = current.type == classDef.type
        val accessibleFields = current.instanceFields.filter {
            sameClass || !AccessFlags.PRIVATE.isSet(it.accessFlags)
        }
        val preferredField = accessibleFields.firstOrNull { it.type == SWIPE_LAYOUT_CLASS }
            ?: accessibleFields.firstOrNull { it.type == "Landroid/widget/FrameLayout;" }
            ?: accessibleFields.firstOrNull { it.type == "Landroid/view/ViewGroup;" }
            ?: accessibleFields.firstOrNull { it.type == "Landroid/widget/RelativeLayout;" }
            ?: accessibleFields.firstOrNull { it.type == "Landroid/view/View;" }
        if (preferredField != null) return null to preferredField
        val sup = current.superclass ?: break
        current = lookupAppClassDef(sup)
        depth++
    }
    return null to null
}

private fun findFieldOfType(classDef: ClassDef, targetType: String): Field? {
    var current: ClassDef? = classDef
    var depth = 0
    while (current != null && depth < 4) {
        val sameClass = current.type == classDef.type
        val field = current.instanceFields.firstOrNull {
            (sameClass || !AccessFlags.PRIVATE.isSet(it.accessFlags)) && it.type == targetType
        }
        if (field != null) return field
        val sup = current.superclass ?: break
        current = lookupAppClassDef(sup)
        depth++
    }
    return null
}

private data class TwoColumnBindTarget(
    val method: Method,
    val itemParamIndex: Int,
    val protoWrapperField: Field?
)

private fun areLeadingParamsRefTypes(method: Method, upToIndex: Int): Boolean {
    if (upToIndex < 0 || upToIndex > 2 || upToIndex >= method.parameterTypes.size) return false
    for (i in 0..upToIndex) {
        if (!method.parameterTypes[i].toString().startsWith("L")) return false
    }
    return true
}

private fun findTwoColumnBindTarget(classDef: ClassDef, messageClass: String): TwoColumnBindTarget? {
    val candidates = classDef.methods
        .filter { m ->
            !AccessFlags.STATIC.isSet(m.accessFlags) &&
                !AccessFlags.ABSTRACT.isSet(m.accessFlags) &&
                !AccessFlags.NATIVE.isSet(m.accessFlags) &&
                m.name != "<init>" &&
                m.returnType == "V" &&
                m.implementation != null &&
                m.parameterTypes.size in 1..4
        }
        .sortedWith(
            compareBy<Method> { AccessFlags.PRIVATE.isSet(it.accessFlags) }
                .thenByDescending { it.implementation?.instructions?.count() ?: 0 }
        )

    // Priority 1: Non-synthetic 2-arg Presenter.bind(PresentContext, ItemRendererProto)
    for (m in candidates) {
        if (m.parameterTypes.size != 2 || !areLeadingParamsRefTypes(m, 1)) continue
        if (AccessFlags.SYNTHETIC.isSet(m.accessFlags) || AccessFlags.BRIDGE.isSet(m.accessFlags)) continue
        val p1 = m.parameterTypes[1].toString()
        if (isSubclassOf(p1, messageClass)) {
            return TwoColumnBindTarget(m, 1, null)
        }
        val wrapperField = findProtoFieldInWrapper(p1, messageClass)
        if (wrapperField != null) {
            return TwoColumnBindTarget(m, 1, wrapperField)
        }
    }

    // Priority 2: R8-inlined Presenter.present(PresentContext, Object) containing check-cast to proto
    for (m in candidates) {
        if (m.parameterTypes.size != 2 || !areLeadingParamsRefTypes(m, 1)) continue
        val p1 = m.parameterTypes[1].toString()
        if (p1 != "Ljava/lang/Object;") continue
        val castTypes = m.implementation?.instructions
            ?.filter { it.opcode == Opcode.CHECK_CAST }
            ?.mapNotNull { ((it as? ReferenceInstruction)?.reference as? TypeReference)?.type }
            ?: emptyList()
        for (castType in castTypes) {
            if (isSubclassOf(castType, messageClass)) {
                return TwoColumnBindTarget(m, 1, null)
            }
            val wrapperField = findProtoFieldInWrapper(castType, messageClass)
            if (wrapperField != null) {
                return TwoColumnBindTarget(m, 1, wrapperField)
            }
        }
    }

    // Priority 3: 1..4-arg non-synthetic bind method receiving the item proto at param index 0..2
    // (all params up to itemParamIndex must be reference types for DEX-safe invoke-static/range).
    for (m in candidates) {
        if (AccessFlags.SYNTHETIC.isSet(m.accessFlags) || AccessFlags.BRIDGE.isSet(m.accessFlags)) continue
        for (idx in m.parameterTypes.indices) {
            if (!areLeadingParamsRefTypes(m, idx)) break
            val pt = m.parameterTypes[idx].toString()
            if (isSubclassOf(pt, messageClass)) {
                return TwoColumnBindTarget(m, idx, null)
            }
            val wrapperField = findProtoFieldInWrapper(pt, messageClass)
            if (wrapperField != null) {
                return TwoColumnBindTarget(m, idx, wrapperField)
            }
        }
    }

    return null
}

@Suppress("unused")
val playlistLikeButtonPatch = patch(
    name = "Playlist song like button",
    description = "Adds a native like/unlike button alongside the menu button for every song in YouTube Music playlists.",
    default = false
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_MUSIC_ANY)
    extendWith("extensions/m3navigation.mpe")

    execute {
        val iconStyleEntriesArray = "morphe_music_playlist_like_icon_style_entries"
        val iconStyleValuesArray = "morphe_music_playlist_like_icon_style_entry_values"
        registerMusicStringArrays(
            entriesName = iconStyleEntriesArray,
            entries = listOf("YouTube thumbs-up", "Heart"),
            valuesName = iconStyleValuesArray,
            values = listOf("THUMB", "HEART")
        )

        val colorEntriesArray = "morphe_music_playlist_like_color_entries"
        val colorValuesArray = "morphe_music_playlist_like_color_entry_values"
        registerMusicStringArrays(
            entriesName = colorEntriesArray,
            entries = listOf(
                "White (YouTube default)",
                "YouTube Pink-Red",
                "Warm Coral",
                "Gold",
                "Mint Green"
            ),
            valuesName = colorValuesArray,
            values = listOf("WHITE", "YOUTUBE_RED", "CORAL", "GOLD", "MINT")
        )

        registerMusicAddonScreen(
            targetScreenKey = "morphe_feed_screen",
            screenKey = "morphe_music_playlist_like_screen",
            title = "Playlist song like button",
            summary = "Add a quick like/unlike button to every track row in playlists and Up Next"
        ) {
            appendMusicCategory("morphe_music_playlist_like_cat_general", "General") {
                appendMusicSwitch(
                    key = "morphe_music_playlist_like_enabled",
                    title = "Enable playlist song like button",
                    summary = "Show a native like/unlike button alongside the menu button on song rows"
                )
            }

            appendMusicCategory("morphe_music_playlist_like_cat_placement", "Placement") {
                appendMusicSwitch(
                    key = "morphe_music_playlist_like_show_playlists",
                    title = "Show in playlists and albums",
                    summary = "Display the like button on standard playlist and album track rows"
                )
                appendMusicSwitch(
                    key = "morphe_music_playlist_like_show_queue",
                    title = "Show in Up Next queue",
                    summary = "Display the like button on songs in the Now Playing Up Next queue"
                )
                appendMusicSwitch(
                    key = "morphe_music_playlist_like_show_litho",
                    title = "Show in Litho playlists",
                    summary = "Display the like button on modern Litho playlist rows such as Recap"
                )
                appendMusicSwitch(
                    key = "morphe_music_playlist_like_hide_in_liked",
                    title = "Hide in Liked Music playlist",
                    summary = "Omit the like button inside the Liked Music playlist where every track is already liked"
                )
            }

            appendMusicCategory("morphe_music_playlist_like_cat_appearance", "Appearance") {
                appendMusicList(
                    key = "morphe_music_playlist_like_icon_style",
                    title = "Button icon style",
                    entriesArray = iconStyleEntriesArray,
                    entryValuesArray = iconStyleValuesArray
                )
                appendMusicList(
                    key = "morphe_music_playlist_like_color",
                    title = "Liked icon color",
                    entriesArray = colorEntriesArray,
                    entryValuesArray = colorValuesArray
                )
                appendMusicSeekBar(
                    key = "morphe_music_playlist_like_icon_size_dp",
                    title = "Icon size",
                    summary = "Size of the like button icon on song rows"
                )
            }

            appendMusicCategory("morphe_music_playlist_like_cat_feedback", "Feedback & Animation") {
                appendMusicSwitch(
                    key = "morphe_music_playlist_like_animate",
                    title = "Animate button taps",
                    summary = "Play a spring bounce animation when liking or unliking a track"
                )
                appendMusicSwitch(
                    key = "morphe_music_playlist_like_sparkles",
                    title = "Show like sparkles",
                    summary = "Burst subtle sparkle particles when marking a track as liked"
                )
                appendMusicSwitch(
                    key = "morphe_music_playlist_like_haptics",
                    title = "Haptic feedback",
                    summary = "Trigger light haptic feedback when tapping the like button"
                )
            }

            appendMusicCategory("morphe_music_playlist_like_cat_reset", "Reset") {
                appendMusicResetPreference(
                    key = "morphe_music_playlist_like_reset",
                    title = "Reset playlist like button settings",
                    summary = "Restore all Playlist song like button options to their default values"
                )
            }
        }

        // Attach bridge interfaces to Litho classes so extensions do not depend on upstream Litho stubs
        // and fail fast if the target APK obfuscates them.
        PlaylistComponentHostTextContentFingerprint.clearMatch()
        PlaylistComponentHostTextContentFingerprint.let {
            it.classDef.addPatchInterface(
                COMPONENT_HOST_BRIDGE_INTERFACE,
                "patch_playlistLikeGetTextContent",
                it.method
            )
        }
        PlaylistTextContentGetTextItemsFingerprint.clearMatch()
        PlaylistTextContentGetTextItemsFingerprint.let {
            it.classDef.addPatchInterface(
                TEXT_CONTENT_BRIDGE_INTERFACE,
                "patch_playlistLikeGetTextItems",
                it.method
            )
        }

        // 1. Inspect Litho Element protobufs to catalog Litho playlist song rows (e.g. Recap)
        //    and detect playlist page headers without touching Cronet or network sockets.
        PlaylistNewElementProtoParserFingerprint.clearMatch()
        PlaylistNewElementProtoParserFingerprint.let { match ->
            match.method.apply {
                val helperMethod = cloneMutable(name = "patch_parsePlaylistElement")
                match.classDef.methods.add(helperMethod)
                addInstructions(
                    0,
                    """
                        invoke-static/range { p0 .. p0 }, $helperMethod
                        move-result-object p0
                        invoke-static/range { p0 .. p0 }, $PLAYLIST_LIKE_CLASS->onElementParsed([B)V
                        return-object p0
                    """
                )
            }
        }

        // 2. Observe server EntityMutationPayload updates for authoritative LikeStatusEntity state.
        PlaylistEntityMutationPayloadFingerprint.clearMatch()
        PlaylistEntityMutationPayloadFingerprint.method.apply {
            findInstructionIndicesReversedOrThrow(Opcode.RETURN_OBJECT).forEach { index ->
                val register = getInstruction<OneRegisterInstruction>(index).registerA
                addInstructionsAtControlFlowLabel(
                    index,
                    "invoke-static/range { v$register .. v$register }, " +
                        "$PLAYLIST_LIKE_CLASS->onEntityMutationPayload([B)V"
                )
            }
        }

        // 3. Synchronize live like/dislike/removelike actions triggered anywhere in YouTube Music.
        PlaylistEndpointServiceNameFingerprint.clearMatch()
        PlaylistDislikeRequestFingerprint.clearMatch()
        PlaylistLikeRequestParameterCheckFingerprint.clearMatch()
        PlaylistLikeEndpointParserFingerprint.clearMatch()

        val serviceNameField = PlaylistEndpointServiceNameFingerprint.instructionMatches.last().fieldReference
        val videoIdField = PlaylistLikeRequestParameterCheckFingerprint.instructionMatches.last().fieldReference

        PlaylistLikeEndpointParserFingerprint.let { match ->
            match.method.apply {
                val insertIndex = match.instructionMatches[1].index + 1
                val targetRegister = getInstruction<TwoRegisterInstruction>(insertIndex - 1).registerA
                addInstructions(
                    insertIndex,
                    """
                        iget-object t0, p0, $serviceNameField
                        iget-object t1, v$targetRegister, $videoIdField
                        invoke-static { t0, t1 }, $PLAYLIST_LIKE_CLASS->onLikeEndpointSent(Ljava/lang/String;Ljava/lang/String;)V
                    """
                )
            }
        }

        // 4. Bridge YouTube Music's CommandResolver (both scoped CommandMappingFactory instances
        //    and the composite AccountScopeCommandRouter) so LikeEndpoint (63158558) always routes
        //    through the authenticated Account-scoped handler with a mutable Map.
        PlaylistWatchEndpointCommandBuilderFingerprint.clearMatch()
        PlaylistCommandResolverFingerprint.clearMatch()

        val builderMatches = PlaylistWatchEndpointCommandBuilderFingerprint.instructionMatches
        val messageClass = builderMatches[1].getMethodCalled().definingClass
        val commandDefaultInstanceField = builderMatches[7].fieldReference
        val commandClass = commandDefaultInstanceField.definingClass

        val resolverMatch = PlaylistCommandResolverFingerprint
        val resolveMethod = resolverMatch.originalMethod
        val commandResolverInterface = findCommandResolverInterface(
            resolverMatch.originalClassDef,
            resolveMethod.name,
            commandClass
        )

        val executeOnResolverBody = if (commandResolverInterface != null) {
            """
                if-eqz p1, :skip
                instance-of v0, p1, $commandResolverInterface
                if-eqz v0, :skip
                sget-object v0, $commandDefaultInstanceField
                invoke-static { }, $EXTENSION_REGISTRY_CLASS->getGeneratedRegistry()$EXTENSION_REGISTRY_CLASS
                move-result-object v1
                invoke-static { v0, p2, v1 }, $messageClass->parseFrom($messageClass[B$EXTENSION_REGISTRY_CLASS)$messageClass
                move-result-object v0
                check-cast v0, $commandClass
                new-instance v1, Ljava/util/HashMap;
                invoke-direct { v1 }, Ljava/util/HashMap;-><init>()V
                check-cast p1, $commandResolverInterface
                invoke-interface { p1, v0, v1 }, $commandResolverInterface->${resolveMethod.name}($commandClass;Ljava/util/Map;)V
                const/4 v0, 0x1
                return v0
                :skip
                const/4 v0, 0x0
                return v0
            """
        } else {
            """
                const/4 v0, 0x0
                return v0
            """
        }

        resolverMatch.classDef.apply {
            addPatchInterface(
                COMMAND_EXECUTOR_INTERFACE,
                "patch_playlistLikeExecuteCommand",
                """
                    sget-object v0, $commandDefaultInstanceField
                    invoke-static { }, $EXTENSION_REGISTRY_CLASS->getGeneratedRegistry()$EXTENSION_REGISTRY_CLASS
                    move-result-object v1
                    invoke-static { v0, p1, v1 }, $messageClass->parseFrom($messageClass[B$EXTENSION_REGISTRY_CLASS)$messageClass
                    move-result-object v0
                    check-cast v0, $commandClass
                    new-instance v1, Ljava/util/HashMap;
                    invoke-direct { v1 }, Ljava/util/HashMap;-><init>()V
                    invoke-virtual { p0, v0, v1 }, $resolveMethod
                    return-void
                """
            )
            addPatchInterface(
                COMMAND_EXECUTOR_INTERFACE,
                "patch_playlistLikeExecuteOnResolver",
                executeOnResolverBody
            )
            addPatchInterface(
                COMMAND_EXECUTOR_INTERFACE,
                "patch_playlistLikeSerializeCommand",
                """
                    if-eqz p1, :null_ret
                    instance-of v0, p1, $messageClass
                    if-eqz v0, :null_ret
                    check-cast p1, $messageClass
                    invoke-virtual { p1 }, $messageClass->toByteArray()[B
                    move-result-object v0
                    return-object v0
                    :null_ret
                    const/4 v0, 0x0
                    return-object v0
                """
            )

            // Capture EVERY CommandMappingFactory instance (Activity-scoped AND Account-scoped)
            // immediately upon construction.
            methods
                .filter { it.name == "<init>" && it.implementation != null }
                .forEach { ctor ->
                    ctor.findInstructionIndicesReversedOrThrow(Opcode.RETURN_VOID).forEach { index ->
                        ctor.addInstructionsAtControlFlowLabel(
                            index,
                            "invoke-static/range { p0 .. p0 }, " +
                                "$PLAYLIST_LIKE_CLASS->onCommandExecutorCreated($COMMAND_EXECUTOR_INTERFACE)V"
                        )
                    }
                }
        }

        // Insert higher index ("Unknown command not resolved") BEFORE index 0 so indices stay valid.
        val unknownCommandIndex = resolverMatch.instructionMatches.last().index
        resolverMatch.method.apply {
            addInstructionsAtControlFlowLabel(
                unknownCommandIndex,
                "invoke-static { }, $PLAYLIST_LIKE_CLASS->onCommandNotResolved()V"
            )
            addInstruction(
                0,
                "invoke-static/range { p0 .. p1 }, " +
                    "$PLAYLIST_LIKE_CLASS->onCommandResolved(${COMMAND_EXECUTOR_INTERFACE}Ljava/lang/Object;)V"
            )
        }

        // Capture composite AccountScopeCommandRouter instances (which implement the same
        // CommandResolver interface and delegate LikeEndpoint to AccountScopeCommandRouterFragment).
        if (commandResolverInterface != null) {
            PlaylistAccountScopeCommandRouterFingerprint.clearMatch()
            val hookedRouterClasses = HashSet<String>()
            PlaylistAccountScopeCommandRouterFingerprint.matchAll().forEach { routerMatch ->
                val routerClass = routerMatch.classDef
                if (routerClass.type == resolverMatch.originalClassDef.type) return@forEach
                if (!implementsInterface(routerClass, commandResolverInterface)) return@forEach
                if (!hookedRouterClasses.add(routerClass.type)) return@forEach

                routerClass.methods
                    .filter { it.name == "<init>" && it.implementation != null }
                    .forEach { ctor ->
                        ctor.findInstructionIndicesReversedOrThrow(Opcode.RETURN_VOID).forEach { index ->
                            ctor.addInstructionsAtControlFlowLabel(
                                index,
                                "invoke-static/range { p0 .. p0 }, " +
                                    "$PLAYLIST_LIKE_CLASS->onCompositeResolverCreated(Ljava/lang/Object;)V"
                            )
                        }
                    }
            }
        }

        // 5. Hook classic XML playlist song rows (MusicTwoColumnItemPresenter binding
        //    two_column_item_content_parent) AND Now Playing "Up Next" queue rows
        //    (PlaylistPanelVideoPresenter binding playlist_panel_video_item) so both regular
        //    playlists and Up Next display a native clickable ImageView like button with clean
        //    title ellipsizing and native scrolling/swiping/reordering.
        val requiredPresenterFingerprints = listOf(
            PlaylistTwoColumnItemParentIdFingerprint,
            PlaylistPanelVideoItemLayoutFingerprint
        )
        val supplementaryPresenterFingerprints = listOf(
            PlaylistContributorAvatarsIdFingerprint,
            PlaylistPanelDragHandleIdFingerprint
        )

        val hookedPresenterClasses = HashSet<String>()
        var classicPresenterHooksInstalled = 0

        val presenterMatches = buildList {
            requiredPresenterFingerprints.forEach { fp ->
                fp.clearMatch()
                addAll(fp.matchAll())
            }
            supplementaryPresenterFingerprints.forEach { fp ->
                fp.clearMatch()
                try {
                    addAll(fp.matchAll())
                } catch (_: PatchException) {
                    // Supplementary resource ID may not be referenced in bytecode on every version.
                }
            }
        }

        presenterMatches.forEach { presenterMatch ->
            val presenterClass = presenterMatch.classDef
            if (!hookedPresenterClasses.add(presenterClass.type)) return@forEach

            val (getViewMethod, viewField) = findViewAccessor(presenterClass)
            if (getViewMethod == null && viewField == null) return@forEach

            val bindTarget = findTwoColumnBindTarget(presenterClass, messageClass) ?: return@forEach
            val resolverField = commandResolverInterface?.let { findFieldOfType(presenterClass, it) }

            val getViewBody = when {
                getViewMethod != null -> {
                    val invokeOp = if (AccessFlags.PRIVATE.isSet(getViewMethod.accessFlags)) {
                        "invoke-direct"
                    } else {
                        "invoke-virtual"
                    }
                    """
                        $invokeOp { p0 }, $getViewMethod
                        move-result-object v0
                        return-object v0
                    """
                }
                viewField != null -> """
                    iget-object v0, p0, $viewField
                    return-object v0
                """
                else -> """
                    const/4 v0, 0x0
                    return-object v0
                """
            }

            val getResolverBody = if (resolverField != null) {
                """
                    iget-object v0, p0, $resolverField
                    return-object v0
                """
            } else {
                """
                    const/4 v0, 0x0
                    return-object v0
                """
            }

            val wrapperField = bindTarget.protoWrapperField
            val serializeItemBody = if (wrapperField != null) {
                """
                    if-eqz p1, :null_ret
                    instance-of v0, p1, ${wrapperField.definingClass}
                    if-eqz v0, :check_direct
                    check-cast p1, ${wrapperField.definingClass}
                    iget-object p1, p1, $wrapperField
                    :check_direct
                    if-eqz p1, :null_ret
                    instance-of v0, p1, $messageClass
                    if-eqz v0, :null_ret
                    check-cast p1, $messageClass
                    invoke-virtual { p1 }, $messageClass->toByteArray()[B
                    move-result-object v0
                    return-object v0
                    :null_ret
                    const/4 v0, 0x0
                    return-object v0
                """
            } else {
                """
                    if-eqz p1, :null_ret
                    instance-of v0, p1, $messageClass
                    if-eqz v0, :null_ret
                    check-cast p1, $messageClass
                    invoke-virtual { p1 }, $messageClass->toByteArray()[B
                    move-result-object v0
                    return-object v0
                    :null_ret
                    const/4 v0, 0x0
                    return-object v0
                """
            }

            presenterClass.apply {
                addPatchInterface(
                    TWO_COLUMN_BRIDGE_INTERFACE,
                    "patch_playlistLikeGetView",
                    getViewBody
                )
                addPatchInterface(
                    TWO_COLUMN_BRIDGE_INTERFACE,
                    "patch_playlistLikeGetCommandResolver",
                    getResolverBody
                )
                addPatchInterface(
                    TWO_COLUMN_BRIDGE_INTERFACE,
                    "patch_playlistLikeSerializeItem",
                    serializeItemBody
                )
            }

            val mutableBindMethod = presenterClass.methods.first {
                it.name == bindTarget.method.name &&
                    it.returnType == bindTarget.method.returnType &&
                    it.parameterTypes == bindTarget.method.parameterTypes
            }

            // Capture p0 .. pN at index 0 (guaranteed valid parameter types) and trigger zero-arg
            // End() before every return-void so R8 parameter register reuse can never fail ART verify.
            val bindStartInsn = when (bindTarget.itemParamIndex) {
                0 -> "invoke-static/range { p0 .. p1 }, " +
                    "$PLAYLIST_LIKE_CLASS->onTwoColumnItemBindStart1(${TWO_COLUMN_BRIDGE_INTERFACE}Ljava/lang/Object;)V"
                1 -> "invoke-static/range { p0 .. p2 }, " +
                    "$PLAYLIST_LIKE_CLASS->onTwoColumnItemBindStart2(${TWO_COLUMN_BRIDGE_INTERFACE}Ljava/lang/Object;Ljava/lang/Object;)V"
                else -> "invoke-static/range { p0 .. p3 }, " +
                    "$PLAYLIST_LIKE_CLASS->onTwoColumnItemBindStart3(${TWO_COLUMN_BRIDGE_INTERFACE}Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V"
            }
            val bindEndInsn = "invoke-static { }, $PLAYLIST_LIKE_CLASS->onTwoColumnItemBindEnd()V"

            // Insert higher return-void indices BEFORE index 0 so instruction indices stay valid.
            mutableBindMethod.findInstructionIndicesReversedOrThrow(Opcode.RETURN_VOID).forEach { index ->
                mutableBindMethod.addInstructionsAtControlFlowLabel(index, bindEndInsn)
            }
            mutableBindMethod.addInstruction(0, bindStartInsn)
            classicPresenterHooksInstalled++
        }

        if (classicPresenterHooksInstalled == 0) {
            throw PatchException("Playlist song like button: failed to hook classic playlist/queue presenters")
        }

        // 6. Attach the like button drawable directly to Litho playlist row ComponentHosts
        //    (e.g. Recap playlists), apply a smooth trailing fade mask in dispatchDraw so long
        //    titles never extend behind the like button, and handle taps in dispatchTouchEvent.
        PlaylistComponentHostLayoutFingerprint.clearMatch()
        PlaylistComponentHostLayoutFingerprint.method.apply {
            findInstructionIndicesReversedOrThrow(Opcode.RETURN_VOID).forEach { index ->
                addInstructionsAtControlFlowLabel(
                    index,
                    "invoke-static/range { p0 .. p0 }, $PLAYLIST_LIKE_CLASS->onComponentHostLayout(Landroid/view/ViewGroup;)V"
                )
            }
        }

        PlaylistComponentHostDispatchDrawFingerprint.clearMatch()
        PlaylistComponentHostDispatchDrawFingerprint.method.apply {
            findInstructionIndicesReversedOrThrow(Opcode.RETURN_VOID).forEach { index ->
                addInstructionsAtControlFlowLabel(
                    index,
                    "invoke-static { }, $PLAYLIST_LIKE_CLASS->onComponentHostDispatchDrawEnd()V"
                )
            }
            addInstruction(
                0,
                "invoke-static/range { p0 .. p1 }, " +
                    "$PLAYLIST_LIKE_CLASS->onComponentHostDispatchDrawStart(Landroid/view/ViewGroup;Landroid/graphics/Canvas;)V"
            )
        }

        PlaylistComponentHostTouchFingerprint.clearMatch()
        PlaylistComponentHostTouchFingerprint.method.addInstructions(
            0,
            """
                invoke-static/range { p0 .. p1 }, $PLAYLIST_LIKE_CLASS->onComponentHostTouch(Landroid/view/ViewGroup;Landroid/view/MotionEvent;)Z
                move-result t0
                if-eqz t0, :original
                return t0
                :original
                nop
            """
        )
    }

    finalize {
        hookMusicPreferenceFragmentIfNeeded()
    }
}
