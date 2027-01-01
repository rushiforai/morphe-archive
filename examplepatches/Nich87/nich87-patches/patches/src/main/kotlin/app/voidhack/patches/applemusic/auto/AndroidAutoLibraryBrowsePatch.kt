package app.voidhack.patches.applemusic.auto

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.string
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.smali.ExternalLabel
import app.voidhack.patches.applemusic.shared.appleMusicAutoExtension
import app.voidhack.patches.applemusic.shared.appleMusicBytecodePatch
import app.voidhack.patches.applemusic.shared.appleMusicCompatibility
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val BROWSE = "Lapp/voidhack/extension/applemusic/auto/LibraryBrowse;"
internal const val MEDIA_LIBRARY = "Lcom/apple/android/medialibrary/library/MediaLibrary;"
internal const val LIBRARY_IMPL = "Lcom/apple/android/medialibrary/library/a;"
private const val PATH = "Ljava/util/List;"
private const val ITEM = "Lcom/apple/android/music/model/CollectionItemView;"
private const val SELECTION = "Lapp/voidhack/extension/applemusic/auto/CollectionPlayback;"
private const val TRACKS = "Lapp/voidhack/extension/applemusic/auto/CollectionPlayback\$Tracks;"
private const val QUEUE = "Lcom/apple/android/music/playback/queue/PlaybackQueueItemProvider;"
private const val LIST_BUILDER = "Lcom/apple/android/music/playback/queue/LibraryItemListPlaybackQueueItemProvider\$Builder;"
private const val PLAYER_ITEM = "Lcom/apple/android/music/playback/model/PlayerMediaItem;"
private const val AUTO_STRING = "Ljava/lang/String;"
private const val SERIALIZABLE = "Ljava/io/Serializable;"

private object AutoPlayback : Fingerprint(
    name = "createProviderForMediaId",
    filters = listOf(string("offline_content"), string("library")),
)

internal object AutoLibraryRows : Fingerprint(
    returnType = "Ljava/io/Serializable;",
    filters = listOf(
        string("android.media.browse.CONTENT_STYLE_GROUP_TITLE_HINT"),
        methodCall(definingClass = ITEM, name = "isFolder"),
        methodCall(definingClass = ITEM, name = "getPersistentId"),
    ),
)

private object QueryAlbumItems : Fingerprint(
    definingClass = LIBRARY_IMPL,
    filters = listOf(string("queryItemsFromAlbum error, state = ")),
)

private object QueryArtistItems : Fingerprint(
    definingClass = LIBRARY_IMPL,
    filters = listOf(string("queryItemsFromArtist error, state = ")),
)

private val Instruction.ref get() = (this as? ReferenceInstruction)?.reference
private val Instruction.call get() = ref as? MethodReference

private fun MutableMethod.indexOfOne(predicate: (Instruction) -> Boolean) =
    instructions.indices.single { predicate(instructions[it]) }

private fun markBrowseRows(method: MutableMethod) {
    val code = method.instructions
    val idBuilder = method.indexOfOne {
        it.call?.parameterTypes == listOf("Ljava/lang/String;", PATH) && it.call?.returnType == "Ljava/lang/String;"
    }
    val path = (code[idBuilder] as FiveRegisterInstruction).registerD
    val getType = code.indexOfFirst { it.call?.name == "getContentType" }
    val type = (code[getType + 1] as OneRegisterInstruction).registerA
    val playable = method.indexOfOne { it.ref.toString() == "Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;" }
    val browsableField = code[playable - 1].ref as FieldReference
    val playableField = code[playable + 1].ref as FieldReference
    val store = code[playable + 1] as TwoRegisterInstruction
    check(code[playable - 1].opcode == Opcode.IPUT_OBJECT && code[playable + 1].opcode == Opcode.IPUT_OBJECT)
    val scratch = "v${store.registerA}"
    val metadata = "v${store.registerB}"
    method.addInstructionsWithLabels(
        playable + 2,
        """
            invoke-static {v$path, v$type}, $BROWSE->isCollection(${PATH}I)Z
            move-result $scratch
            if-eqz $scratch, :native_row
            sget-object $scratch, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
            iput-object $scratch, $metadata, $browsableField
            sget-object $scratch, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
            iput-object $scratch, $metadata, $playableField
        """,
        ExternalLabel("native_row", method.getInstruction(playable + 2)),
    )
}

private fun dispatchCollection(router: MutableMethod, songs: MutableMethod) {
    val library = router.instructions.mapNotNull { it.call }.single { it.returnType == MEDIA_LIBRARY }
    val ready = router.instructions.mapNotNull { it.call }.single {
        it.definingClass == LIBRARY_IMPL && it.returnType == "Z"
    }
    // Tail-call with the caller's continuation. Each native child provider owns its suspension and resume.
    router.addInstructionsWithLabels(
        0,
        """
            invoke-static {p3}, $BROWSE->collectionType($PATH)I
            move-result v0
            if-eqz v0, :native_dispatch
            invoke-static {}, $library
            move-result-object v1
            if-eqz v1, :native_dispatch
            move-object v2, v1
            check-cast v2, $LIBRARY_IMPL
            invoke-virtual {v2}, $ready
            move-result v2
            if-eqz v2, :native_dispatch
            invoke-static {p3}, $BROWSE->downloaded($PATH)Z
            move-result v2
            invoke-virtual {p0, p3, v1, v2, p2}, $songs
            move-result-object v0
            return-object v0
        """,
        ExternalLabel("native_dispatch", router.getInstruction(0)),
    )
}

private fun queryCollectionTracks(
    songs: MutableMethod,
    artistAlbums: MutableMethod,
    albumQuery: MutableMethod,
    artistQuery: MutableMethod,
) {
    val code = songs.instructions
    val sort = songs.indexOfOne { (it.ref as? FieldReference)?.name == "BY_PLAYBACK_INFO" }
    val restrictions = (sort until code.size).first {
        code[it].opcode == Opcode.IPUT_OBJECT && (code[it] as TwoRegisterInstruction).registerA == 1
    }
    val query = songs.indexOfOne { it.call?.definingClass == MEDIA_LIBRARY }
    val parameters = (code[query] as FiveRegisterInstruction).registerD
    val entityId = artistAlbums.instructions.mapNotNull { it.call }.single { it.parameterTypes == listOf("I", "J") }
    fun scopedQuery(method: MutableMethod) =
        "$MEDIA_LIBRARY->${method.name}(${method.parameterTypes.joinToString("")})${method.returnType}"
    check(albumQuery.parameterTypes == artistQuery.parameterTypes && albumQuery.returnType == artistQuery.returnType)
    val result = (code[query + 1] as OneRegisterInstruction).registerA
    songs.addInstructionsWithLabels(
        query,
        """
            invoke-static {p1}, $BROWSE->collectionType($PATH)I
            move-result p4
            if-eqz p4, :library_songs
            invoke-static {p1}, $BROWSE->persistentId($PATH)J
            move-result-wide v4
            invoke-static {p4, v4, v5}, $entityId
            move-result-object p4
            invoke-static {p1}, $BROWSE->collectionType($PATH)I
            move-result v4
            const/4 v5, 0x6
            if-ne v4, v5, :album_tracks
            invoke-interface {p2, p4, v$parameters}, ${scopedQuery(artistQuery)}
            move-result-object v$result
            goto :scoped_result
            :album_tracks
            invoke-interface {p2, p4, v$parameters}, ${scopedQuery(albumQuery)}
            move-result-object v$result
            :scoped_result
            const/4 v4, 0x0
            goto :have_query
        """,
        ExternalLabel("library_songs", songs.getInstruction(query)),
        ExternalLabel("have_query", songs.getInstruction(query + 2)),
    )
    // A selected collection uses its native ordering and full track list. Keep the car's song
    // restrictions and downloaded predicate, omitting only the library-wide songs sort and cap.
    val scratch = (code[sort] as OneRegisterInstruction).registerA
    songs.addInstructionsWithLabels(
        sort,
        """
            invoke-static {p1}, $BROWSE->collectionType($PATH)I
            move-result v$scratch
            if-nez v$scratch, :apply_restrictions
        """,
        ExternalLabel("apply_restrictions", songs.getInstruction(restrictions)),
    )
}

private fun dispatchTrackPlayback(dispatch: MutableMethod, songs: MutableMethod, library: MethodReference) {
    val code = dispatch.instructions.toList()
    val native = dispatch.indexOfOne {
        it.call?.definingClass == songs.definingClass && it.call?.parameterTypes?.take(3) ==
            listOf(AUTO_STRING, AUTO_STRING, "Z")
    }
    val feature = native - 2
    val pathFactory = checkNotNull(code[feature].call)
    check(pathFactory.parameterTypes == listOf("Ljava/util/ArrayList;") && pathFactory.returnType == AUTO_STRING)
    val path = (code[feature] as FiveRegisterInstruction).registerC
    val args = code[native] as FiveRegisterInstruction
    val used = setOf(path, args.registerC, args.registerD, args.registerE, args.registerF, args.registerG)
    val (selection, temp) = (0 until dispatch.implementation!!.registerCount - 3).filter { it !in used }.take(2)
    val continuation = songs.parameterTypes.last()
    // 7.0.x overwrites the full path with the feature name. Save it before the native name lookup.
    dispatch.addInstructionsWithLabels(native, """
        invoke-static {v$selection, v${args.registerE}}, $SELECTION->selection($PATH$AUTO_STRING)$SELECTION
        move-result-object v$selection
        if-eqz v$selection, :native_queue
        instance-of v$temp, v${args.registerG}, $continuation
        if-eqz v$temp, :native_queue
        check-cast v${args.registerG}, $continuation
        invoke-static {}, $library
        move-result-object v$temp
        if-eqz v$temp, :no_library
        invoke-virtual {v${args.registerC}, v$selection, v$temp, v${args.registerF}, v${args.registerG}}, $songs
        move-result-object v$temp
        :no_library
        return-object v$temp
    """, ExternalLabel("native_queue", dispatch.getInstruction(native)))
    dispatch.addInstructions(feature, "move-object v$selection, v$path")
}

private fun buildCollectionQueue(results: MutableClass, dataSource: MethodReference) {
    results.interfaces.add(TRACKS)
    val method = ImmutableMethod(results.type, "voidhackQueueForTrack",
        listOf(ImmutableMethodParameter("J", null, null), ImmutableMethodParameter(AUTO_STRING, null, null)),
        SERIALIZABLE, AccessFlags.PUBLIC.value, null, null, MutableMethodImplementation(10)).toMutable()
    // dataSource copies playable library items in query order. Locate the PID in that actual queue
    // so a missing/unplayable row cannot shift the start index or accidentally select the first song.
    method.addInstructions(0, """
        new-instance v0, $LIST_BUILDER
        invoke-direct {v0}, $LIST_BUILDER-><init>()V
        const/4 v1, 0x0
        invoke-virtual {v0, p0, v1}, $dataSource
        invoke-virtual {v0, v1}, $LIST_BUILDER->globalShuffleMode(I)$LIST_BUILDER
        invoke-virtual {v0, p3}, $LIST_BUILDER->playActivityFeatureName($AUTO_STRING)$LIST_BUILDER
        invoke-virtual {v0}, $LIST_BUILDER->build()$QUEUE
        move-result-object v0
        invoke-interface {v0}, $QUEUE->getItemCount()I
        move-result v2
        :next
        if-ge v1, v2, :missing
        invoke-interface {v0, v1}, $QUEUE->getItemAtIndex(I)$PLAYER_ITEM
        move-result-object v3
        if-eqz v3, :advance
        invoke-interface {v3}, $PLAYER_ITEM->getPersistentId()J
        move-result-wide v3
        cmp-long v5, v3, p1
        if-eqz v5, :found
        :advance
        add-int/lit8 v1, v1, 0x1
        goto :next
        :found
        invoke-interface {v0, v1}, $QUEUE->setStartItemIndex(I)V
        return-object v0
        :missing
        const/4 v1, 0x0
        invoke-interface {v0, v1}, $QUEUE->release(Z)V
        const/4 v0, 0x0
        return-object v0
    """)
    results.methods.add(method)
}

private fun selectQueueOrRows(rows: MutableMethod) {
    rows.addInstructionsWithLabels(0, """
        move-object/from16 v0, p4
        instance-of v1, v0, $SELECTION
        if-eqz v1, :browse
        check-cast v0, $SELECTION
        move-object/from16 v1, p1
        check-cast v1, $TRACKS
        invoke-virtual {v0, v1}, $SELECTION->queue($TRACKS)$SERIALIZABLE
        move-result-object v0
        return-object v0
    """, ExternalLabel("browse", rows.getInstruction(0)))
}

internal fun MutableClass.autoLibraryRouter() = methods.single {
    it.parameterTypes.size == 3 && it.parameterTypes.first() == "I" && it.parameterTypes.last() == PATH
}

internal fun MutableClass.autoSongsQuery() = methods.single { method ->
    method.parameterTypes.take(3) == listOf(PATH, MEDIA_LIBRARY, "Z") &&
        method.instructions.any { (it.ref as? FieldReference)?.name == "BY_PLAYBACK_INFO" }
}

internal val androidAutoTrackSelectionPatch = bytecodePatch {
    dependsOn(appleMusicAutoExtension, androidAutoLibraryTransport)

    execute {
        val rows = AutoLibraryRows.method
        val provider = mutableClassDefBy(rows.definingClass)
        val library = provider.autoLibraryRouter().instructions.mapNotNull { it.call }.single { it.returnType == MEDIA_LIBRARY }
        dispatchTrackPlayback(AutoPlayback.method, provider.autoSongsQuery(), library)
        val dataSource = classDefBy(LIST_BUILDER).methods.single {
            it.name == "dataSource" && it.parameterTypes.last() == ITEM
        }
        buildCollectionQueue(mutableClassDefBy(rows.parameterTypes.first().toString()), dataSource)
        selectQueueOrRows(rows)
        provider.groupAutoLibraryRows(rows)
    }
}

@Suppress("unused")
val androidAutoLibraryBrowsePatch = appleMusicBytecodePatch(
    name = "Android Auto album and artist browsing",
    description = "Browse a library album or artist in Android Auto and play its songs in order starting at the selected track.",
    default = false,
) {
    category("Android Auto")
    dependsOn(appleMusicAutoExtension)

    compatibleWith(appleMusicCompatibility)
    dependsOn(androidAutoTrackSelectionPatch)
    execute {
        val rows = AutoLibraryRows.method
        val provider = mutableClassDefBy(rows.definingClass)
        val artistAlbums = provider.methods.single {
            it.parameterTypes.take(2) == listOf(PATH, MEDIA_LIBRARY) && it.returnType == "Ljava/io/Serializable;"
        }
        val songs = provider.autoSongsQuery()
        markBrowseRows(rows)
        dispatchCollection(provider.autoLibraryRouter(), songs)
        queryCollectionTracks(songs, artistAlbums, QueryAlbumItems.method, QueryArtistItems.method)

        // Honor the collection boundary even when the previous queue had infinity autoplay enabled.
        val manager = mutableClassDefBy("Lcom/apple/android/music/playback/queue/LocalPlaybackQueueManager;")
        val active = manager.fields.single { it.name == "softQueueProvider" && it.type == QUEUE }
        val listProvider = LIST_BUILDER.substringBefore('$') + ";"
        manager.methods.single { it.name == "canSetContinuousPlaybackMode" }.apply {
            addInstructionsWithLabels(0, """
                iget-object v0, p0, $active
                instance-of v1, v0, $listProvider
                if-eqz v1, :native_autoplay
                invoke-interface {v0}, $QUEUE->getFeatureName()$AUTO_STRING
                move-result-object v0
                invoke-static {v0}, $SELECTION->isCollectionFeature($AUTO_STRING)Z
                move-result v0
                if-eqz v0, :native_autoplay
                const/4 v0, 0x0
                return v0
            """, ExternalLabel("native_autoplay", getInstruction(0)))
        }
        mutableClassDefBy(BROWSE).enableAutoFlag()
    }
}
