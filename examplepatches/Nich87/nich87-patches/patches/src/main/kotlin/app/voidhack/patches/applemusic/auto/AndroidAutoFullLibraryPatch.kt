package app.voidhack.patches.applemusic.auto

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.smali.ExternalLabel
import app.voidhack.patches.applemusic.shared.appleMusicAutoExtension
import app.voidhack.patches.applemusic.shared.appleMusicBytecodePatch
import app.voidhack.patches.applemusic.shared.appleMusicCompatibility
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val LISTS = "Lapp/voidhack/extension/applemusic/auto/LibraryLists;"
private const val LIST = "Ljava/util/List;"
private const val ARRAY_LIST = "Ljava/util/ArrayList;"
private const val STRING = "Ljava/lang/String;"
private const val CONTEXT = "Landroid/content/Context;"
private const val LIBRARY_SECTION = "Lcom/apple/android/music/library/model/LibrarySections;"
private const val PLAYBACK_SERVICE = "Lcom/apple/android/music/player/MediaPlaybackService;"

private val Instruction.reference get() = (this as? ReferenceInstruction)?.reference
private val Instruction.methodRef get() = reference as? MethodReference

internal fun MutableClass.enableAutoFlag() {
    val method = methods.single { it.name == "enabled" && it.parameterTypes.isEmpty() && it.returnType == "Z" }
    val constant = method.instructions.first()
    check(constant.opcode == Opcode.CONST_4 && (constant as WideLiteralInstruction).wideLiteral == 0L)
    method.replaceInstruction(0, "const/4 v${(constant as OneRegisterInstruction).registerA}, 0x1")
}

internal fun MutableClass.groupAutoLibraryRows(rows: MutableMethod) {
    val service = fields.single { it.type == PLAYBACK_SERVICE }
    val code = rows.instructions
    fun hintIndex(hint: String) = code.indices.single {
        (code[it].reference as? StringReference)?.string == "android.media.browse.CONTENT_STYLE_${hint}_HINT"
    }
    val groupHint = hintIndex("GROUP_TITLE")
    val branch = code[groupHint - 1] as OneRegisterInstruction
    check(code[groupHint - 1].opcode == Opcode.IF_EQZ)
    val title = branch.registerA
    val path = (code[hintIndex("BROWSABLE")] as OneRegisterInstruction).registerA
    val context = (code[groupHint] as OneRegisterInstruction).registerA
    rows.addInstructions(groupHint - 1, """
        iget-object v$context, v0, $service
        move-object/from16 v$path, p4
        invoke-static {v$context, v$path, v$title}, $LISTS->groupTitle($CONTEXT$LIST$STRING)$STRING
        move-result-object v$title
    """)
}

private fun MutableMethod.removeQueryLimit() {
    val code = instructions
    val limit = code.indices.single {
        code[it].opcode == Opcode.CONST_16 && (code[it] as WideLiteralInstruction).wideLiteral == 500L
    }
    val constructor = checkNotNull(code[limit + 1].methodRef)
    val field = code[limit + 2].reference as FieldReference
    check(code[limit - 1].opcode == Opcode.NEW_INSTANCE && constructor.name == "<init>" &&
        constructor.parameterTypes == listOf("I") && code[limit + 2].opcode == Opcode.IPUT_OBJECT &&
        field.type == constructor.definingClass)
    removeInstructions(limit - 1, 4)
}

private fun MutableMethod.sortAllSongs(librarySort: MethodReference) {
    val code = instructions
    val sort = code.indices.single { (code[it].reference as? FieldReference)?.name == "BY_PLAYBACK_INFO" }
    val field = code[sort + 4].reference as FieldReference
    val store = code[sort + 4] as TwoRegisterInstruction
    check(code[sort + 4].opcode == Opcode.IPUT_OBJECT && field.type == librarySort.returnType)
    val scratch = (code[sort] as OneRegisterInstruction).registerA
    addInstructionsWithLabels(sort, """
        invoke-static {p1}, $LISTS->isAllSongs($LIST)Z
        move-result v$scratch
        if-eqz v$scratch, :native_sort
        sget-object v$scratch, $LIBRARY_SECTION->SONGS:$LIBRARY_SECTION
        invoke-static {v$scratch}, $librarySort
        move-result-object v$scratch
        iput-object v$scratch, v${store.registerB}, $field
        goto :after_sort
    """, ExternalLabel("native_sort", code[sort]), ExternalLabel("after_sort", code[sort + 5]))
}

private fun MutableClass.addSongsEntry(router: MutableMethod) {
    val code = router.instructions
    val shuffle = code.indices.single { (code[it].reference as? StringReference)?.string == "songs" }
    val factoryCall = (shuffle + 1 until code.size).first { code[it].opcode == Opcode.INVOKE_STATIC_RANGE }
    val args = code[factoryCall] as RegisterRangeInstruction
    val shuffleFactory = checkNotNull(code[factoryCall].methodRef)
    check(shuffleFactory.parameterTypes.drop(1) == listOf(LIST, STRING, STRING, "Ljava/lang/Integer;", "I"))
    val add = code[factoryCall + 2] as FiveRegisterInstruction
    check(code[factoryCall + 2].methodRef?.let { it.definingClass == ARRAY_LIST && it.name == "add" } == true)
    val labelCall = (shuffle - 1 downTo 0).first { code[it].methodRef?.name == "getString" }
    val context = (code[labelCall] as FiveRegisterInstruction).registerC
    val factory = code.mapNotNull { it.methodRef }.distinct().single {
        it.definingClass == shuffleFactory.definingClass &&
            it.parameterTypes == listOf("Landroid/os/Bundle;", LIST, STRING, STRING, "I", "I", "I", STRING)
    }
    val parameters = listOf(CONTEXT, LIST, ARRAY_LIST)
    val bridge = ImmutableMethod(type, "voidhackAddLibrarySongs",
        parameters.map { ImmutableMethodParameter(it, null, null) }, "V",
        AccessFlags.PRIVATE.value or AccessFlags.STATIC.value, null, null, MutableMethodImplementation(11)).toMutable()
    bridge.addInstructions(0, """
        const/4 v0, 0x0
        move-object v1, p1
        const-string v2, "all_songs"
        invoke-static {p0}, $LISTS->songsLabel($CONTEXT)$STRING
        move-result-object v3
        const/4 v4, 0x1
        const/4 v5, 0x1
        const/4 v6, 0x0
        const/4 v7, 0x0
        invoke-static/range {v0 .. v7}, $factory
        move-result-object v0
        invoke-virtual {p2, v0}, $ARRAY_LIST->add(Ljava/lang/Object;)Z
        return-void
    """)
    methods.add(bridge)
    router.addInstructions(factoryCall + 3, """
        invoke-static {v$context, v${args.startRegister + 1}, v${add.registerC}}, $bridge
    """)
}

private fun MutableMethod.routeSongs(songs: MutableMethod) {
    val library = instructions.mapNotNull { it.methodRef }.distinct().single { it.returnType == MEDIA_LIBRARY }
    val ready = instructions.mapNotNull { it.methodRef }.distinct().single {
        it.definingClass == LIBRARY_IMPL && it.returnType == "Z"
    }
    addInstructionsWithLabels(0, """
        invoke-static {p3}, $LISTS->isAllSongs($LIST)Z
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
        const/4 v2, 0x0
        invoke-virtual {p0, p3, v1, v2, p2}, $songs
        move-result-object v0
        return-object v0
    """, ExternalLabel("native_dispatch", getInstruction(0)))
}

@Suppress("unused")
val androidAutoFullLibraryPatch = appleMusicBytecodePatch(
    name = "Android Auto full library lists",
    description = "Adds Songs to the Android Auto library and shows complete song, album, artist, and playlist lists.",
    default = false,
) {
    category("Android Auto")
    dependsOn(appleMusicAutoExtension)

    compatibleWith(appleMusicCompatibility)
    dependsOn(androidAutoTrackSelectionPatch)
    execute {
        val provider = mutableClassDefBy(AutoLibraryRows.method.definingClass)
        val sections = listOf("ALBUMS", "ARTISTS", "PLAYLISTS")
        val queries = sections.map { section ->
            provider.methods.single { method ->
                method.instructions.any { instruction ->
                    val field = instruction.reference as? FieldReference
                    field?.definingClass == LIBRARY_SECTION && field.name == section
                }
            }
        }
        val librarySort = queries.first().instructions.mapNotNull { it.methodRef }.single {
            it.name == "getLibrarySectionSortDescriptor" && it.parameterTypes == listOf(LIBRARY_SECTION)
        }
        val songs = provider.autoSongsQuery()
        for (query in queries + songs) query.removeQueryLimit()
        songs.sortAllSongs(librarySort)
        val router = provider.autoLibraryRouter()
        provider.addSongsEntry(router)
        router.routeSongs(songs)
        mutableClassDefBy(LISTS).enableAutoFlag()
    }
}
