package app.voidhack.patches.applemusic.lyrics

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.voidhack.patches.applemusic.shared.appleMusicBytecodePatch
import app.voidhack.patches.applemusic.shared.appleMusicCompatibility
import app.voidhack.patches.applemusic.shared.appleMusicLyricsExtension
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val RECYCLER = "Landroidx/recyclerview/widget/RecyclerView;"
private const val ADAPTER = "Landroidx/recyclerview/widget/RecyclerView\$f;"
private const val VIEW = "Landroid/view/View;"
private const val GROUP = "Landroid/view/ViewGroup;"
private const val HOOK = "Lapp/voidhack/extension/applemusic/lyrics/LyricsBlur;"
private const val BRIDGE = "Lapp/voidhack/extension/applemusic/lyrics/LyricsBlur\$Adapter;"
private const val LINE = "Lcom/apple/android/music/ttml/javanative/model/LyricsLine\$LyricsLineNative;"

@Suppress("unused")
val lyricsBlurPatch = appleMusicBytecodePatch(
    name = "Blur unfocused lyrics",
    description = "Blurs unfocused synced lyrics during playback. Can be turned off in Lyrics settings. Requires Android 12 or later.",
    default = false,
) {
    category("Lyrics")
    dependsOn(appleMusicLyricsExtension)

    compatibleWith(appleMusicCompatibility)
    dependsOn(lyricsSettingsPatch)

    execute {
        val holderType = lyricsViewHolderType()
        enableLyricsFeature("blur")
        optimizeKaraokeMask()

        val karaoke = InlinePronunciation.classDef
        val timedBase = mutableClassDefBy(checkNotNull(karaoke.superclass))
        val activeLines = timedBase.blurMethod(emptyList(), "Ljava/util/TreeSet;")
        val lineIndex = timedBase.blurMethod(listOf("I", "Z"), "I")
        val setSong = timedBase.blurMethod(listOf(SONG_INFO_PTR), "V")
        val updateLines = timedBase.blurMethod(listOf("Ljava/util/List;", "I", "[Landroid/util/Pair;"), "V")
        val adapterBase = mutableClassDefBy(ADAPTER)
        val holderClass = mutableClassDefBy(holderType)
        val itemView = holderClass.fields.single { it.type == VIEW }
        val holderCallbacks = adapterBase.methods.filter {
            it.parameterTypes == listOf(holderType) && it.returnType == "V"
        }
        val createHolder = adapterBase.methods.single {
            it.parameterTypes == listOf(GROUP, "I") && it.returnType == holderType && it.implementation != null
        }
        val holderViewType = createHolder.instructions.filter { it.opcode == Opcode.IPUT }
            .map { (it as ReferenceInstruction).reference as FieldReference }
            .single { it.definingClass == holderType && it.type == "I" }
        val recycler = mutableClassDefBy(RECYCLER)
        val childPosition = recycler.methods.single {
            it.parameterTypes == listOf(VIEW) && it.returnType == "I" && AccessFlags.STATIC.isSet(it.accessFlags)
        }
        val childHolder = childPosition.calls().single {
            it.definingClass == RECYCLER && it.parameterTypes == listOf(VIEW) && it.returnType == holderType
        }
        val holderPosition = childPosition.calls().single {
            it.definingClass == holderType && it.parameterTypes.isEmpty() && it.returnType == "I"
        }
        val (detach, attach) = recycler.blurMethod(listOf(ADAPTER, "Z", "Z"), "V").calls().filter {
            it.definingClass == ADAPTER && it.parameterTypes == listOf(RECYCLER) && it.returnType == "V"
        }.also { check(it.size == 2) { "Expected RecyclerView adapter detach and attach callbacks" } }

        val timedAdapters = mutableListOf<String>()
        classDefForEach { clazz ->
            if (clazz.superclass == timedBase.type && clazz.methods.any { method ->
                method.parameterTypes == listOf("I") && method.returnType == "J" &&
                    method.implementation?.instructions?.any {
                        val call = (it as? ReferenceInstruction)?.reference as? MethodReference
                        call?.definingClass == LINE && call.name == "getLineId"
                    } == true
            }) {
                timedAdapters.add(clazz.type)
            }
        }
        check(timedAdapters.size == 2 && karaoke.type in timedAdapters) { "Expected both timed lyrics adapters" }

        for (type in timedAdapters) {
            val adapter = mutableClassDefBy(type)
            val rowType = adapter.blurMethod(listOf("I"), "J").calls().distinct().single {
                it.definingClass == type && it.parameterTypes == listOf("I") && it.returnType == "I"
            }
            val interlude = adapter.overrideOf(rowType).fieldsRead(Opcode.IGET, "I").single()
            val activeLineSet = adapter.overrideOf(activeLines).fieldsRead(Opcode.IGET_OBJECT, "Ljava/util/TreeSet;").single()
            val setBrowsing = adapter.methods.single { method ->
                method.parameterTypes == listOf("Z") && method.returnType == "V" &&
                    method.calls().any {
                        it.definingClass == ADAPTER && it.parameterTypes.isEmpty() && it.returnType == "V"
                    }
            }
            val browsingField = setBrowsing.fieldsRead(Opcode.IPUT_BOOLEAN, "Z").single()
            val lyricRowType = if (type == karaoke.type) 3 else 0

            adapter.interfaces.add(BRIDGE)
            adapter.addBlurMethod("lyricsBlurLineIndex", listOf(VIEW), "I", 4,
                """
                    invoke-static {p1}, $childHolder
                    move-result-object v0
                    if-eqz v0, :invalid
                    iget v1, v0, $holderViewType
                    const/4 p1, $lyricRowType
                    if-ne v1, p1, :invalid
                    invoke-virtual {v0}, $holderPosition
                    move-result v1
                    if-ltz v1, :invalid
                    const/4 v0, 0x1
                    invoke-virtual {p0, v1, v0}, $lineIndex
                    move-result v0
                    return v0
                    :invalid
                    const/4 v0, -0x1
                    return v0
                """)
            adapter.addBlurMethod("lyricsBlurFirstAnchor", emptyList(), "I", 3,
                """
                    iget v0, p0, $interlude
                    if-ltz v0, :active
                    return v0
                    :active
                    iget-object v0, p0, $activeLineSet
                    invoke-virtual {v0}, Ljava/util/TreeSet;->isEmpty()Z
                    move-result v1
                    if-nez v1, :empty
                    invoke-virtual {v0}, Ljava/util/TreeSet;->first()Ljava/lang/Object;
                    move-result-object v0
                    check-cast v0, Ljava/lang/Integer;
                    invoke-virtual {v0}, Ljava/lang/Integer;->intValue()I
                    move-result v0
                    return v0
                    :empty
                    const/high16 v0, -0x80000000
                    return v0
                """)
            adapter.addBlurMethod("lyricsBlurAnchor", emptyList(), "I", 3,
                """
                    iget v0, p0, $interlude
                    if-ltz v0, :active
                    add-int/lit8 v0, v0, -0x1
                    return v0
                    :active
                    iget-object v0, p0, $activeLineSet
                    invoke-virtual {v0}, Ljava/util/TreeSet;->isEmpty()Z
                    move-result v1
                    if-nez v1, :empty
                    invoke-virtual {v0}, Ljava/util/TreeSet;->last()Ljava/lang/Object;
                    move-result-object v0
                    check-cast v0, Ljava/lang/Integer;
                    invoke-virtual {v0}, Ljava/lang/Integer;->intValue()I
                    move-result v0
                    return v0
                    :empty
                    const/high16 v0, -0x80000000
                    return v0
                """)
            adapter.addBlurMethod("lyricsBlurIsBrowsing", emptyList(), "Z", 2,
                """
                    iget-boolean v0, p0, $browsingField
                    return v0
                """)
            adapter.addBlurMethod(attach.name, listOf(RECYCLER), "V", 2,
                """
                    invoke-super {p0, p1}, ${timedBase.type}->${attach.name}($RECYCLER)V
                    invoke-static {p0, p1}, $HOOK->attach($BRIDGE$GROUP)V
                    return-void
                """)
            adapter.overrideOf(detach)
                .addInstruction(0, "invoke-static/range {p0 .. p0}, $HOOK->detach($BRIDGE)V")
            adapter.overrideOf(setSong)
                .addInstruction(0, "invoke-static/range {p0 .. p0}, $HOOK->resetSong($BRIDGE)V")
            val bind = adapterBase.blurMethod(listOf(holderType, "I"), "V")
            val bindPayloads = adapterBase.blurMethod(listOf(holderType, "I", "Ljava/util/List;"), "V")
            adapter.overrideOf(updateLines).addInstruction(
                0, "invoke-static/range {p0 .. p0}, $HOOK->onLinesUpdated($BRIDGE)V",
            )
            setBrowsing.addInstruction(0, "invoke-static/range {p0 .. p1}, $HOOK->onBrowsingChanged(${BRIDGE}Z)V")
            for (method in listOf(adapter.overrideOf(bind), adapter.overrideOf(bindPayloads))) {
                method.addInstruction(0, "invoke-static/range {p0 .. p0}, $HOOK->onRowsChanged($BRIDGE)V")
            }
            val recycle = adapter.methods.single { method ->
                method.parameterTypes == listOf(holderType) && method.returnType == "V" && holderCallbacks.any { it.name == method.name }
            }
            recycle.addInstructions(0,
                """
                    iget-object v0, p1, $itemView
                    invoke-static {p0, v0}, $HOOK->recycle($BRIDGE$VIEW)V
                """)
            // A cached holder can detach and reattach without another bind.
            val attachAndDetachRow = holderCallbacks.filter { it.name != recycle.name }
            check(attachAndDetachRow.size == 2) { "Expected RecyclerView holder attach and detach callbacks" }
            for (callback in attachAndDetachRow) {
                adapter.addBlurMethod(callback.name, listOf(holderType), "V", 2,
                    """
                        invoke-super {p0, p1}, ${timedBase.type}->${callback.name}($holderType)V
                        invoke-static {p0}, $HOOK->onRowsChanged($BRIDGE)V
                        return-void
                    """)
            }
        }

        LyricsScrollStateListener.method.addInstruction(
            0, "invoke-static/range {p1 .. p2}, $HOOK->onScrollState(${GROUP}I)V",
        )
    }
}

private fun BytecodePatchContext.optimizeKaraokeMask() {
    val paint = "Landroid/graphics/Paint;"
    val gradient = "Landroid/graphics/LinearGradient;"
    val tile = "Landroid/graphics/Shader\$TileMode;"
    val layout = mutableClassDefBy("Lcom/apple/android/music/common/views/FullWidthAlphaGradientFlexboxLayout;")
    val draw = layout.methods.single {
        it.name == "dispatchDraw" && it.parameterTypes == listOf("Landroid/graphics/Canvas;") && it.returnType == "V"
    }
    val ops = draw.instructions.toList()
    val init = ops.indices.single { i ->
        val call = (ops[i] as? ReferenceInstruction)?.reference as? MethodReference
        call?.definingClass == gradient && call.name == "<init>" &&
            call.parameterTypes == listOf("F", "F", "F", "F", "[I", "[F", tile)
    }
    val create = ops.take(init).indexOfLast {
        it.opcode == Opcode.NEW_INSTANCE && (it as ReferenceInstruction).reference.toString() == gradient
    }
    check(create > 0 && ops[create - 1].opcode == Opcode.IGET_OBJECT &&
        ops[init].opcode == Opcode.INVOKE_DIRECT_RANGE && ops[init + 1].opcode == Opcode.INVOKE_VIRTUAL)
    val maskPaint = (ops[create - 1] as ReferenceInstruction).reference as FieldReference
    val mask = mutableClassDefBy(maskPaint.definingClass)
    val constructor = mask.methods.single { it.name == "<init>" }
    check(maskPaint.type == paint && constructor.instructions.any {
        val field = (it as? ReferenceInstruction)?.reference as? FieldReference
        it.opcode == Opcode.SGET_OBJECT && field?.definingClass == "Landroid/graphics/PorterDuff\$Mode;" && field.name == "DST_IN"
    })
    val parent = constructor.fieldsRead(Opcode.IPUT_OBJECT, layout.type).single()
    val maskLocal = (ops[create - 1] as TwoRegisterInstruction).registerB
    check(maskLocal < 16 && ops.take(create).any {
        it.opcode == Opcode.CHECK_CAST && (it as OneRegisterInstruction).registerA == maskLocal &&
            ((it as ReferenceInstruction).reference as TypeReference).type == mask.type
    })
    val setShader = ops[init + 1] as FiveRegisterInstruction
    val method = (ops[init + 1] as ReferenceInstruction).reference as MethodReference
    val args = ops[init] as RegisterRangeInstruction
    val first = args.startRegister
    check(method.definingClass == paint && method.name == "setShader" &&
        method.parameterTypes == listOf("Landroid/graphics/Shader;") && setShader.registerCount == 2 &&
        setShader.registerC == (ops[create - 1] as OneRegisterInstruction).registerA &&
        setShader.registerD == first && (ops[create] as OneRegisterInstruction).registerA == first && args.registerCount == 8)

    val hook = "Lapp/voidhack/extension/applemusic/lyrics/LyricsMask;"
    // Reuse the constructor's register range. The mask supplies both its paint and its attached view.
    mask.addBlurMethod("lyricsBlurSetMaskGradient", listOf("F", "F", "F", "F", "[I", "[F", tile), "V", 9, """
        move-object v0, p0
        iget-object p0, v0, $maskPaint
        iget-object v0, v0, $parent
        invoke-static/range {v0 .. v8}, $hook->setGradient(${VIEW}${paint}FFFF[I[F${tile})V
        return-void
    """)
    draw.removeInstruction(init + 1)
    draw.replaceInstruction(init, "invoke-virtual/range {v$first .. v${first + 7}}, ${mask.type}->lyricsBlurSetMaskGradient(FFFF[I[F${tile})V")
    draw.removeInstruction(create)
    draw.replaceInstruction(create - 1, "move-object/from16 v$first, v$maskLocal")
}

private fun MutableMethod.calls() =
    implementation?.instructions.orEmpty().mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }

private fun MutableMethod.fieldsRead(opcode: Opcode, fieldType: String) = instructions.mapNotNull {
    ((it as? ReferenceInstruction)?.reference as? FieldReference)?.takeIf { field ->
        it.opcode == opcode && field.definingClass == definingClass && field.type == fieldType
    }
}.distinct()

private fun MutableClass.blurMethod(parameters: List<String>, returnType: String) =
    methods.single { it.parameterTypes == parameters && it.returnType == returnType }

private fun MutableClass.overrideOf(method: MethodReference) = methods.single {
    it.name == method.name && it.parameterTypes == method.parameterTypes && it.returnType == method.returnType
}

private fun MutableClass.addBlurMethod(
    name: String,
    parameters: List<String>,
    returnType: String,
    registers: Int,
    code: String,
) {
    check(methods.none { it.name == name && it.parameterTypes == parameters })
    val method = ImmutableMethod(
        type,
        name,
        parameters.map { ImmutableMethodParameter(it, emptySet(), null) },
        returnType,
        AccessFlags.PUBLIC.value,
        null,
        null,
        MutableMethodImplementation(registers),
    ).toMutable()
    method.addInstructions(0, code)
    methods.add(method)
}
