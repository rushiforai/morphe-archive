package app.voidhack.patches.applemusic.nowplaying

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.voidhack.patches.applemusic.lyrics.addBridge
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private object CollectionTitle : Fingerprint(
    strings = listOf("com.apple.android.music:id/collection_header_title"),
)

private object CollectionActions : Fingerprint(
    strings = listOf("com.apple.android.music:id/button_shuffle", "com.apple.android.music:id/button_play"),
)

private fun Instruction.field() = (this as? ReferenceInstruction)?.reference as? FieldReference
private fun Instruction.call() = (this as? ReferenceInstruction)?.reference as? MethodReference
private fun Instruction.literal() = (this as? NarrowLiteralInstruction)?.narrowLiteral

private fun MutableMethod.filterDp(index: Int, filter: String) {
    val reg = (instructions.elementAt(index) as OneRegisterInstruction).registerA
    addInstructions(index + 1, """
        invoke-static/range {v$reg .. v$reg}, $WINDOW_LAYOUT->$filter(F)F
        move-result v$reg
    """)
}

private const val OBJECT = "Ljava/lang/Object;"

// Reuse the fragment's mutableStateOf(null) factory. Its Parcelable result inherits
// SnapshotMutableStateImpl, including the public getter and setter used by Compose.
private fun BytecodePatchContext.bindAlbumState(fragment: MutableClass) {
    val init = fragment.methods.single { it.name == "<init>" && it.parameterTypes.isEmpty() }
    val code = init.instructions.toList()
    val factory = (0 until code.size - 2).single { i ->
        code[i].opcode == Opcode.INVOKE_STATIC && code[i].call()?.parameterTypes == listOf(OBJECT) &&
            code[i + 1].opcode == Opcode.MOVE_RESULT_OBJECT && code[i + 2].opcode == Opcode.IPUT_OBJECT &&
            code[i + 2].field()?.type == code[i].call()?.returnType
    }.let { checkNotNull(code[it].call()) }
    val factoryMethod = mutableClassDefBy(factory.definingClass).methods.single { it == factory }
    check(AccessFlags.PUBLIC.isSet(factoryMethod.accessFlags) && AccessFlags.STATIC.isSet(factoryMethod.accessFlags))
    val state = mutableClassDefBy(factory.returnType)
    val base = mutableClassDefBy(checkNotNull(state.superclass))
    val get = base.methods.single { it.name == "getValue" && it.parameterTypes.isEmpty() && it.returnType == OBJECT }
    val set = base.methods.single { it.name == "setValue" && it.parameterTypes == listOf(OBJECT) && it.returnType == "V" }
    check(listOf(get, set).all { AccessFlags.PUBLIC.isSet(it.accessFlags) && !AccessFlags.STATIC.isSet(it.accessFlags) })
    val window = mutableClassDefBy(WINDOW_LAYOUT)
    fun bind(name: String, body: String) {
        val stub = window.methods.single { it.name == name }
        check(AccessFlags.STATIC.isSet(stub.accessFlags))
        stub.removeInstructions(0, stub.instructions.count())
        stub.addInstructions(0, body)
    }
    bind("createAlbumState", """
        invoke-static {p0}, $factory
        move-result-object p0
        return-object p0
    """)
    bind("readAlbumState", """
        check-cast p0, ${base.type}
        invoke-virtual {p0}, $get
        move-result-object p0
        return-object p0
    """)
    bind("writeAlbumState", """
        check-cast p0, ${base.type}
        invoke-virtual {p0, p1}, $set
        return-void
    """)
}

private fun MethodReference.words(count: Int = parameterTypes.size) =
    count + parameterTypes.take(count).count { it == "J" || it == "D" }

private fun Instruction.staticArgument(index: Int): Int {
    val method = checkNotNull(call())
    check(opcode == Opcode.INVOKE_STATIC_RANGE && this is RegisterRangeInstruction)
    check(registerCount == method.words() && method.parameterTypes[index] == "I")
    return startRegister + method.words(index)
}

// AlbumPageFragment uses Compose, independently of the XML collection/playlist header.
// Restrict changes to the Wide configuration and the controls used by its action row.
internal fun BytecodePatchContext.fitCollectionHeader() {
    val fragment = mutableClassDefBy("Lcom/apple/android/music/collection2/fragment/AlbumPageFragment;")
    bindAlbumState(fragment)
    val config = fragment.methods.single { method ->
        method.instructions.any { it.field()?.name == "Wide" }
    }
    val code = config.instructions.toList()
    val start = code.indexOfFirst { it.field()?.name == "Wide" }
    val end = code.indexOfFirst { it.field()?.name == "Compact" }
    val wide = start + 1 until end
    val legacy = wide.any { code[it].literal() == 300 && code[it + 1].opcode == Opcode.INT_TO_FLOAT }
    val sizes = mutableMapOf<Int, String>()
    sizes[wide.single { code[it].opcode == Opcode.IGET && code[it].field()?.type == "F" }] = "albumEdge"
    // 7.0.x constructs Dp values from ints. 7.1 inlines the artwork and button sizes
    // at their Modifier call sites, leaving only spacing in the Wide config.
    fun size(dp: Int, filter: String) {
        val index = wide.single {
            if (legacy) code[it].literal() == dp && code[it + 1].opcode == Opcode.INT_TO_FLOAT
            else code[it].literal() == dp.toFloat().toRawBits()
        }
        sizes[if (legacy) index + 1 else index] = filter
    }
    size(32, "albumEdge")
    size(16, "albumTop")
    size(46, "albumBottom")
    if (legacy) {
        size(300, "albumArtwork")
        size(168, "albumMetadataHeight")
        size(12, "albumButtonGap")
        size(14, "albumActionSpacing")
    } else {
        val header = mutableClassDefBy(CollectionTitle.method.definingClass)
        val row = header.methods.single { method ->
            method.instructions.any { it.literal() == 300f.toRawBits() }
        }
        row.filterDp(row.instructions.indexOfFirst { it.literal() == 300f.toRawBits() }, "albumArtwork")
    }
    sizes.keys.sortedDescending().forEach { config.filterDp(it, sizes.getValue(it)) }
    fitAlbumText(config, start + 1 until config.instructions.indexOfFirst { it.field()?.name == "Compact" })

    val buttons = CollectionActions.method
    val playCall = buttons.instructions.mapNotNull { it.call() }.single {
        it.returnType == "V" && it.parameterTypes.take(2) == listOf("I", "J")
    }
    val controls = mutableClassDefBy(playCall.definingClass)
    val play = controls.methods.single { it == playCall }
    val playCode = play.instructions.toList()
    val sizeCall = playCode.indices.single {
        val method = playCode[it].call()
        method != null && method.parameterTypes == listOf(method.returnType, "F", "F")
    }
    val height = playCode[sizeCall - 1].field()
    if (legacy) {
        check(height?.type == "F" && playCode[sizeCall - 2].field()?.type == "F")
    } else {
        check(playCode[sizeCall - 2].literal() == 160f.toRawBits() && playCode[sizeCall - 1].literal() == 48f.toRawBits())
        val spacing = buttons.instructions.withIndex().filter { it.value.literal() == 12f.toRawBits() }
        check(spacing.isNotEmpty())
        spacing.asReversed().forEach { buttons.filterDp(it.index, "albumButtonGap") }
    }
    val actions = buttons.instructions.mapNotNull { it.call() }.filter { it.definingClass == controls.type }.toSet()
    check(actions.size == 3)
    for (action in controls.methods.filter { it in actions }) {
        val diameter = action.instructions.withIndex().single { (_, insn) ->
            if (legacy) insn.field() == height else insn.literal() == 48f.toRawBits()
        }
        action.filterDp(diameter.index, "albumButtonSize")
    }
    play.filterDp(sizeCall - 2, "albumPlayWidth")
    fitAlbumContent(legacy)
}

internal fun BytecodePatchContext.fitTopNavPadding() {
    val tabs = mutableClassDefBy("Lcom/apple/android/music/common/fragment/MusicContentFragment;")
    val item = tabs.methods.single { method ->
        method.parameterTypes.size == 5 && method.parameterTypes[1] == "J" &&
            method.instructions.any { it.call()?.name == "getSelectedTab" }
    }
    val code = item.instructions.toList()
    // GridSize.guttersMargin passed to the tab's horizontal PaddingValues.
    val padding = code.indices.single {
        code[it].opcode == Opcode.IGET && code[it].field()?.type == "F" &&
            (code[it + 1].call() ?: code[it + 2].call())?.parameterTypes?.firstOrNull() == "F"
    }
    item.filterDp(padding, "topNavPadding")
}

private object AlbumList : Fingerprint(
    strings = listOf("banner", "header"),
    custom = { method, _ ->
        method.implementation?.instructions?.any {
            it.opcode == Opcode.FILLED_NEW_ARRAY && (it as ReferenceInstruction).reference.toString() == "[Lkotlin/Pair;"
        } == true
    },
)

private fun BytecodePatchContext.fitAlbumContent(legacy: Boolean) {
    // The signed-out call to action is an ordinary keyed item above the collection.
    // Keep both items and put playback first when the two cannot share the viewport.
    val list = AlbumList.method
    val pairs = list.instructions.withIndex().single { (_, it) ->
        it.opcode == Opcode.FILLED_NEW_ARRAY && (it as ReferenceInstruction).reference.toString() == "[Lkotlin/Pair;"
    }
    val array = (list.instructions.elementAt(pairs.index + 1) as OneRegisterInstruction).registerA
    list.addInstruction(pairs.index + 2, "invoke-static/range {v$array .. v$array}, $WINDOW_LAYOUT->orderAlbumItems([Ljava/lang/Object;)V")

    val header = mutableClassDefBy(CollectionTitle.method.definingClass)
    val layout = header.methods.single { method ->
        method.parameterTypes.getOrNull(2) == "Z" && method.instructions.any { it.field()?.name == "Wide" }
    }
    check(AccessFlags.STATIC.isSet(layout.accessFlags) && layout.words() == layout.parameterTypes.size)
    val layoutCode = layout.instructions.toList()
    val wide = layoutCode.indexOfFirst { it.field()?.name == "Wide" }
    val callIndex = (wide + 1 until layoutCode.size).first { layoutCode[it].call()?.definingClass == header.type }
    val rowCall = layoutCode[callIndex]
    val row = header.methods.single { it == rowCall.call() }
    val args = row.parameterTypes
    check(AccessFlags.STATIC.isSet(row.accessFlags) && row.returnType == "V")
    check(args.size == (if (legacy) 8 else 10) && args.last() == "I" && args.dropLast(1).all { it.startsWith("L") })
    check(rowCall.opcode == Opcode.INVOKE_STATIC_RANGE && rowCall is RegisterRangeInstruction &&
        rowCall.registerCount == row.words() && row.words() == args.size)
    // Filter the outgoing copy only. The restart lambda must retain the original notes.
    val notesArg = if (legacy) 5 else 6
    val reg = rowCall.startRegister + row.words(notesArg)
    check(reg < checkNotNull(layout.implementation).registerCount - layout.words())
    layout.addInstructions(callIndex, """
        invoke-static/range {v$reg .. v$reg}, $WINDOW_LAYOUT->albumNotes($OBJECT)$OBJECT
        move-result-object v$reg
        check-cast v$reg, ${args[notesArg]}
    """)
    header.limitAlbumHeight(row, legacy)
    val notes = header.methods.single { method ->
        method.instructions.any {
            it.call()?.parameterTypes?.drop(2)?.take(4) == listOf("J", "J", "J", "I")
        }
    }
    check(AccessFlags.STATIC.isSet(notes.accessFlags))
    val text = notes.instructions.toList()
    val call = text.indexOfFirst { it.call()?.parameterTypes?.drop(2)?.take(4) == listOf("J", "J", "J", "I") }
    val maxLines = text[call].staticArgument(5)
    check(maxLines < checkNotNull(notes.implementation).registerCount)
    val limit = (0 until call).last { text[it].literal() == 2 && (text[it] as OneRegisterInstruction).registerA == maxLines }
    notes.addInstructions(limit + 1, """
        invoke-static/range {v$maxLines .. v$maxLines}, $WINDOW_LAYOUT->albumMaxLines(I)I
        move-result v$maxLines
    """)
}

// Apple's heightIn only sets a minimum. Add the corresponding maximum to the
// metadata column so an extra text line cannot push Play below the visible list.
private fun MutableClass.limitAlbumHeight(row: MutableMethod, legacy: Boolean) {
    val modifier = row.parameterTypes.first().toString()
    val code = row.instructions.toList()
    val heights = code.indices.filter { i ->
        val call = code[i].call()
        code[i].opcode == Opcode.INVOKE_STATIC && call?.returnType == modifier &&
            call.parameterTypes == listOf(modifier, "F", "F", "I")
    }
    // The final call is horizontal padding, implemented by a different class.
    check(heights.size == (if (legacy) 3 else 2))
    val heightIn = checkNotNull(code[heights.first()].call())
    check(heights.dropLast(1).all { code[it].call() == heightIn } && code[heights.last()].call() != heightIn)

    fun bound(method: MutableMethod, callIndex: Int, metadata: Boolean) {
        val result = method.instructions.elementAt(callIndex + 1)
        check(result.opcode == Opcode.MOVE_RESULT_OBJECT)
        val reg = (result as OneRegisterInstruction).registerA
        val name = if (metadata) "voidhackLimitMetadata" else "voidhackLimitColumn"
        val bridge = ImmutableMethod(type, name, listOf(ImmutableMethodParameter(modifier, null, null)), modifier,
            AccessFlags.PRIVATE.value or AccessFlags.STATIC.value, null, null, MutableMethodImplementation(4)).toMutable()
        bridge.addInstructions(0, """
            const/4 v0, ${if (metadata) 1 else 0}
            invoke-static {v0}, $WINDOW_LAYOUT->albumHeightLimit(Z)F
            move-result v1
            const/4 v0, 0x0
            cmpl-float v2, v1, v0
            if-eqz v2, :done
            const/4 v2, 0x1
            invoke-static {p0, v0, v1, v2}, $heightIn
            move-result-object p0
            :done
            return-object p0
        """)
        methods.add(bridge)
        method.addInstructions(callIndex + 2, """
            invoke-static/range {v$reg .. v$reg}, $type->$name($modifier)$modifier
            move-result-object v$reg
        """)
    }
    if (legacy) {
        bound(row, heights[1], true)
    } else {
        bound(row, heights.first(), false)
        val column = methods.single { method ->
            method.instructions.any { it.field()?.name == "Metadata" } &&
                method.instructions.any { it.field()?.name == "Bottom" }
        }
        val body = column.instructions.toList()
        val metadata = body.indexOfFirst { it.field()?.name == "Metadata" }
        val fill = (metadata + 1 until body.size).first {
            body[it].call()?.definingClass == heightIn.definingClass &&
                body[it].call()?.parameterTypes == listOf(modifier, "F")
        }
        bound(column, fill, true)
        // When notes are absent the custom measure policy uses a literal gap.
        val space = (0 until metadata).first { body[it].literal() == 14f.toRawBits() }
        column.filterDp(space, "albumActionSpacing")
    }
}

private object CollectionArtist : Fingerprint(
    strings = listOf("com.apple.android.music:id/artist_name"),
)

// Use the theme's existing smaller heading and body styles. Resolve the obfuscated
// typography fields by their constructor arguments, leaving global styles untouched.
private fun BytecodePatchContext.fitAlbumText(config: MutableMethod, wide: IntRange) {
    val code = config.instructions.toList()
    val styles = wide.filter { code[it].opcode == Opcode.IGET_OBJECT }.takeLast(3)
    val theme = mutableClassDefBy(checkNotNull(code[styles.first()].field()).definingClass)
    val init = theme.methods.single { it.name == "<init>" && it.parameterTypes.size >= 13 }
    check(init.words() == init.parameterTypes.size)
    val first = checkNotNull(init.implementation).registerCount - init.words() - 1
    fun style(argument: Int) = checkNotNull(init.instructions.single {
        it.opcode == Opcode.IPUT_OBJECT && (it as TwoRegisterInstruction).registerA == first + argument
    }.field())
    for ((index, arg) in styles.zip(listOf(6, 3, 5)).asReversed()) {
        val normal = style(arg)
        check(code[index].field() == normal)
        val tight = style(if (arg == 6) 10 else 13)
        val name = "voidhackAlbumStyle$arg"
        theme.addBridge(name, emptyList(), normal.type, 2, """
            invoke-static {}, $WINDOW_LAYOUT->tightAlbumText()Z
            move-result v0
            if-eqz v0, :normal
            iget-object v0, p0, $tight
            return-object v0
            :normal
            iget-object v0, p0, $normal
            return-object v0
        """)
        val field = code[index] as TwoRegisterInstruction
        config.replaceInstruction(index, "invoke-virtual {v${field.registerB}}, ${theme.type}->$name()${normal.type}")
        config.addInstruction(index + 1, "move-result-object v${field.registerA}")
    }
    val artist = CollectionArtist.method
    val text = artist.instructions.toList()
    val call = text.indexOfFirst {
        val parameters = it.call()?.parameterTypes
        parameters?.firstOrNull() == "Ljava/lang/String;" &&
            parameters.drop(10).take(5) == listOf("J", "I", "Z", "I", "I")
    }
    // Text's maxLines follows the overflow and softWrap arguments.
    val reg = text[call].staticArgument(13)
    check(reg < checkNotNull(artist.implementation).registerCount)
    val lines = (0 until call).last { text[it].literal() == 3 && (text[it] as OneRegisterInstruction).registerA == reg }
    artist.addInstructions(lines + 1, """
        invoke-static/range {v$reg .. v$reg}, $WINDOW_LAYOUT->albumMaxLines(I)I
        move-result v$reg
    """)
}
