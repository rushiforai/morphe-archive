package app.voidhack.patches.applemusic.fixes

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.voidhack.patches.applemusic.shared.appleMusicBytecodePatch
import app.voidhack.patches.applemusic.shared.appleMusicCompatibility
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val MEDIA_ENTITY = "Lcom/apple/android/music/mediaapi/models/MediaEntity;"
private const val MEDIA_ENTITY_ARRAY = "[Lcom/apple/android/music/mediaapi/models/MediaEntity;"
private const val ALBUM = "Lcom/apple/android/music/mediaapi/models/Album;"
private const val ATTRIBUTES = "Lcom/apple/android/music/mediaapi/models/internals/Attributes;"
private const val RELATIONSHIP = "Lcom/apple/android/music/mediaapi/models/internals/Relationship;"
private const val LIBRARY_ATTRIBUTES = "Lcom/apple/android/music/mediaapi/models/internals/LibraryAttributes;"
private const val SONG_LIBRARY_ATTRIBUTES = "Lcom/apple/android/music/mediaapi/models/internals/SongLibraryAttributes;"
private const val ITEM_LIBRARY_ATTRIBUTES = "Lcom/apple/android/music/mediaapi/models/internals/ItemLibraryAttributes;"
private const val BASE_CONTENT_ITEM = "Lcom/apple/android/music/model/BaseContentItem;"
private const val STRING = "Ljava/lang/String;"
private const val VIEW = "Landroid/view/View;"
private const val RESOLVER = "voidhackResolveAlbumArtistId"
private const val RELATIONSHIP_RESOLVER = "voidhackResolveRelationshipArtistId"
private const val TRACK_RESOLVER = "voidhackResolveTrackArtistId"
private const val TRACK_ARTIST_RESOLVER = "voidhackResolveTrackEntityArtistId"
private const val TRACK_MATCHER = "voidhackTrackMatchesAlbumArtist"
private const val NORMALIZER = "voidhackNormalizeAlbumContentType"

private fun Instruction.call() = (this as? ReferenceInstruction)?.reference as? MethodReference

private class AlbumArtistClick(
    definingClass: String,
    methodName: String,
) : Fingerprint(
    definingClass = definingClass,
    name = methodName,
    parameters = listOf(MEDIA_ENTITY, VIEW),
    returnType = "V",
)

private val albumArtistClicks = listOf(
    AlbumArtistClick("Lcom/apple/android/music/common/w0;", "A"),
    AlbumArtistClick("Lcom/apple/android/music/common/t0;", "A"),
    AlbumArtistClick("Lz5d;", "y"),
    AlbumArtistClick("Le7d;", "y"),
)

private fun MutableClass.addPrivateMethod(
    name: String,
    parameters: List<String>,
    returnType: String,
    registers: Int,
    body: String,
): MutableMethod {
    val method = ImmutableMethod(
        type,
        name,
        parameters.map { ImmutableMethodParameter(it, null, null) },
        returnType,
        AccessFlags.PRIVATE.value,
        null,
        null,
        MutableMethodImplementation(registers),
    ).toMutable()
    method.addInstructionsWithLabels(0, body)
    methods.add(method)
    return method
}

private fun MutableClass.addAlbumArtistResolver(
    relationshipResolver: MutableMethod,
    trackResolver: MutableMethod,
): MutableMethod = addPrivateMethod(
    name = RESOLVER,
    parameters = listOf(MEDIA_ENTITY, STRING),
    returnType = STRING,
    registers = 15,
    body = """
        if-eqz p2, :resolve
        invoke-virtual {p2}, Ljava/lang/String;->isEmpty()Z
        move-result v0
        if-eqz v0, :return_candidate

        :resolve
        # Only album entities participate in this recovery. Other click
        # branches also build BaseContentItem instances and must retain their
        # original candidate, including an empty candidate.
        instance-of v0, p1, $ALBUM
        if-eqz v0, :return_candidate
        invoke-direct {p0, p1}, $relationshipResolver
        move-result-object v1
        if-eqz v1, :resolve_tracks
        return-object v1

        :resolve_tracks
        check-cast p1, $ALBUM
        invoke-direct {p0, p1}, $trackResolver
        move-result-object v1
        return-object v1

        :return_candidate
        return-object p2
        :return_null
        const/4 v0, 0x0
        return-object v0
    """,
)

private fun MutableClass.addRelationshipResolver(): MutableMethod = addPrivateMethod(
    name = RELATIONSHIP_RESOLVER,
    parameters = listOf(MEDIA_ENTITY),
    returnType = STRING,
    registers = 15,
    body = """
        invoke-virtual {p1}, $MEDIA_ENTITY->getRelationships()Ljava/util/Map;
        move-result-object v0
        if-eqz v0, :return_null
        const-string v1, "artists"
        invoke-interface {v0, v1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;
        move-result-object v2
        check-cast v2, $RELATIONSHIP
        if-eqz v2, :return_null
        invoke-virtual {v2}, $RELATIONSHIP->getEntities()$MEDIA_ENTITY_ARRAY
        move-result-object v3
        if-eqz v3, :return_null
        array-length v4, v3
        const/4 v5, 0x0
        :artist_loop
        if-ge v5, v4, :return_null
        aget-object v6, v3, v5
        if-eqz v6, :artist_next
        invoke-virtual {v6}, $MEDIA_ENTITY->getId()$STRING
        move-result-object v7
        if-eqz v7, :artist_next
        invoke-virtual {v7}, Ljava/lang/String;->isEmpty()Z
        move-result v8
        if-eqz v8, :return_id
        :artist_next
        add-int/lit8 v5, v5, 0x1
        goto :artist_loop

        :return_id
        return-object v7
        :return_null
        const/4 v0, 0x0
        return-object v0
    """,
)

private fun MutableClass.addTrackMatcher(): MutableMethod = addPrivateMethod(
    name = TRACK_MATCHER,
    parameters = listOf(ALBUM, MEDIA_ENTITY),
    returnType = "Z",
    registers = 15,
    body = """
        invoke-virtual {p1}, $MEDIA_ENTITY->getAttributes()$ATTRIBUTES
        move-result-object v0
        if-eqz v0, :return_true
        invoke-virtual {v0}, $ATTRIBUTES->isCompilation()Ljava/lang/Boolean;
        move-result-object v1
        if-eqz v1, :return_true
        invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z
        move-result v2
        if-eqz v2, :return_true
        invoke-virtual {v0}, $ATTRIBUTES->getArtistName()$STRING
        move-result-object v3
        if-eqz v3, :return_false
        invoke-virtual {p2}, $MEDIA_ENTITY->getAttributes()$ATTRIBUTES
        move-result-object v4
        if-eqz v4, :return_false
        invoke-virtual {v4}, $ATTRIBUTES->getArtistName()$STRING
        move-result-object v5
        if-eqz v5, :return_false
        invoke-virtual {v3, v5}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
        move-result v6
        return v6

        :return_true
        const/4 v0, 0x1
        return v0
        :return_false
        const/4 v0, 0x0
        return v0
    """,
)

private fun MutableClass.addTrackEntityResolver(
    trackMatcher: MutableMethod,
    trackArtistResolver: MutableMethod,
): MutableMethod = addPrivateMethod(
    name = TRACK_RESOLVER,
    parameters = listOf(ALBUM),
    returnType = STRING,
    registers = 15,
    body = """
        invoke-virtual {p1}, $ALBUM->getTrackEntities()$MEDIA_ENTITY_ARRAY
        move-result-object v0
        if-eqz v0, :return_null
        array-length v1, v0
        const/4 v2, 0x0
        :track_loop
        if-ge v2, v1, :return_null
        aget-object v3, v0, v2
        if-eqz v3, :track_next
        invoke-direct {p0, p1, v3}, $trackMatcher
        move-result v4
        if-eqz v4, :track_next
        invoke-direct {p0, v3}, $trackArtistResolver
        move-result-object v5
        if-eqz v5, :track_next
        return-object v5
        :track_next
        add-int/lit8 v2, v2, 0x1
        goto :track_loop
        :return_null
        const/4 v0, 0x0
        return-object v0
    """,
)

private fun MutableClass.addTrackArtistResolver(
    relationshipResolver: MutableMethod,
): MutableMethod = addPrivateMethod(
    name = TRACK_ARTIST_RESOLVER,
    parameters = listOf(MEDIA_ENTITY),
    returnType = STRING,
    registers = 15,
    body = """
        invoke-direct {p0, p1}, $relationshipResolver
        move-result-object v0
        if-eqz v0, :library_artist
        return-object v0

        :library_artist
        invoke-virtual {p1}, $MEDIA_ENTITY->getLibraryAttributes()$LIBRARY_ATTRIBUTES
        move-result-object v1
        instance-of v2, v1, $SONG_LIBRARY_ATTRIBUTES
        if-eqz v2, :return_null
        check-cast v1, $SONG_LIBRARY_ATTRIBUTES
        invoke-virtual {v1}, $ITEM_LIBRARY_ATTRIBUTES->getArtistId()$STRING
        move-result-object v0
        if-eqz v0, :return_null
        invoke-virtual {v0}, Ljava/lang/String;->isEmpty()Z
        move-result v2
        if-eqz v2, :return_id
        :return_null
        const/4 v0, 0x0
        return-object v0
        :return_id
        return-object v0
    """,
)

private fun MutableClass.addContentTypeNormalizer(): MutableMethod = addPrivateMethod(
    name = NORMALIZER,
    parameters = listOf(MEDIA_ENTITY, "I"),
    returnType = "I",
    registers = 3,
    body = """
        const/4 v0, 0x5
        if-ne p2, v0, :return_original
        instance-of v0, p1, $ALBUM
        if-eqz v0, :return_original
        const/4 p2, 0x3
        :return_original
        return p2
    """,
)

private fun Instruction.callArgument(index: Int): Int {
    return when (this) {
        is RegisterRangeInstruction -> startRegister + index
        is FiveRegisterInstruction -> when (index) {
            0 -> registerC
            1 -> registerD
            2 -> registerE
            3 -> registerF
            4 -> registerG
            else -> error("Unexpected invoke argument index $index")
        }
        is TwoRegisterInstruction -> when (index) {
            0 -> registerA
            1 -> registerB
            else -> error("Unexpected invoke instruction format for argument $index")
        }
        else -> error("Unexpected invoke instruction format for argument $index")
    }
}

private fun BytecodePatchContext.patchAlbumArtistNavigation() {
    val click = albumArtistClicks.firstNotNullOfOrNull { it.methodOrNull }
        ?: error("Album artist click method was not found in this Apple Music version")
    val owner = mutableClassDefBy(click.definingClass)
    check(owner.methods.none { it.name in setOf(RESOLVER, RELATIONSHIP_RESOLVER, TRACK_RESOLVER, TRACK_MATCHER, TRACK_ARTIST_RESOLVER, NORMALIZER) }) {
        "Album artist resolver was already added"
    }
    val relationshipResolver = owner.addRelationshipResolver()
    val trackMatcher = owner.addTrackMatcher()
    val trackArtistResolver = owner.addTrackArtistResolver(relationshipResolver)
    val trackResolver = owner.addTrackEntityResolver(trackMatcher, trackArtistResolver)
    val resolver = owner.addAlbumArtistResolver(relationshipResolver, trackResolver)
    val normalizer = owner.addContentTypeNormalizer()

    val contentType = click.instructions.withIndex().firstOrNull { (_, instruction) ->
        val call = instruction.call()
        call?.definingClass == MEDIA_ENTITY &&
            call.name == "getContentType" &&
            call.parameterTypes.isEmpty() &&
            call.returnType == "I"
    } ?: error("MediaEntity.getContentType() was not found in album artist click")
    val moveResult = click.instructions.getOrNull(contentType.index + 1) as? OneRegisterInstruction
        ?: error("getContentType() is not followed by move-result in album artist click")
    val contentTypeRegister = moveResult.registerA
    check(contentTypeRegister <= 15) { "Unexpected content type register v$contentTypeRegister" }
    click.addInstructionsWithLabels(contentType.index + 2, """
        invoke-direct {p0, p1, v$contentTypeRegister}, $normalizer
        move-result v$contentTypeRegister
    """)

    val setIds = click.instructions.withIndex()
        .filter { (_, instruction) ->
            val call = instruction.call()
            call?.definingClass == BASE_CONTENT_ITEM &&
                call.name == "setId" &&
                call.parameterTypes == listOf(STRING) &&
                call.returnType == "V"
        }
        .sortedByDescending { it.index }
    check(setIds.isNotEmpty()) { "Album artist setId() was not found in album artist click" }
    for ((index, instruction) in setIds) {
        val candidate = instruction.callArgument(1)
        check(candidate <= 15) { "Unexpected artist ID register v$candidate" }
        click.addInstructionsWithLabels(index, """
            invoke-direct {p0, p1, v$candidate}, $resolver
            move-result-object v$candidate
        """)
    }
}

@Suppress("unused")
val albumArtistNavigationPatch = appleMusicBytecodePatch(
    name = "Fix album artist navigation",
    description = "Recovers the artist ID for album headers when Apple Music returns incomplete artist relationships, so tapping the artist name consistently opens the artist profile.",
    default = true,
) {
    category("Fixes")

    compatibleWith(appleMusicCompatibility)
    execute { patchAlbumArtistNavigation() }
}
