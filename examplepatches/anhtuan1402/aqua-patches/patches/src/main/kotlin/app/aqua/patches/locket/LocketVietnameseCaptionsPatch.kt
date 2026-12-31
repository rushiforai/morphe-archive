package app.aqua.patches.locket

import app.aqua.patches.shared.Constants.COMPATIBILITY_LOCKET
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val FACTORY = "Ljo9;->Z(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/util/List;Ljava/lang/String;)Lve2;"
private const val SECTION = "Lqf2;-><init>(Ljava/lang/String;Ljava/util/List;)V"
private const val LIST = "Ljava/util/ArrayList;"
private const val APPEND = "aquaAppendCaptions"

private data class Note(val id: String, val emoji: String, val text: String)
private data class Group(val title: String, val start: String, val end: String, val notes: List<Note>)

private val groups = listOf(
    Group("Chuyện hôm nay", "#155E75", "#4338CA", listOf(
        Note("ping", "📍", "Điểm danh cái nè"),
        Note("pov", "📸", "POV bạn là camera"),
        Note("sidequest", "🛵", "Đi làm nhiệm vụ phụ"),
        Note("soft", "☁️", "Nay sống chậm xíu"),
        Note("plot", "🎬", "Tập này hơi lạ"),
        Note("healing", "🌿", "Đi trốn một tí"),
    )),
    Group("Hội bạn thân", "#6D28D9", "#A21CAF", listOf(
        Note("hold", "✋", "Khoan, để tui chụp"),
        Note("witness", "👀", "Có ảnh làm chứng"),
        Note("roll", "📣", "Ai còn thức giơ tay"),
        Note("chaos", "🤡", "Lại là chúng tôi"),
        Note("tea", "🫖", "Có trà, vào nhóm"),
        Note("five", "⏳", "5 phút nữa tới"),
    )),
    Group("Ăn gì đây", "#9A3412", "#BE123C", listOf(
        Note("first", "🍜", "Máy ăn trước"),
        Note("diet", "🍕", "Mai ăn kiêng nha"),
        Note("matcha", "🍵", "Hệ điều hành matcha"),
        Note("cafe", "☕", "Chạy bằng cà phê"),
        Note("bite", "🥢", "Gắp cho một miếng"),
        Note("night", "🌙", "Bữa phụ lúc nửa đêm"),
    )),
    Group("Gửi một người", "#BE185D", "#9F1239", listOf(
        Note("you", "💌", "Chụp cho cậu xem"),
        Note("here", "🫶", "Ước gì có cậu ở đây"),
        Note("signal", "📡", "Phát tín hiệu nhớ"),
        Note("date", "🌷", "Hẹn cậu lần tới"),
        Note("moon", "🌙", "Ngủ ngon nhé cậu"),
        Note("reserved", "🧸", "Chỗ này để dành"),
    )),
    Group("Chế độ sinh tồn", "#334155", "#312E81", listOf(
        Note("battery", "🪫", "Pin xã hội còn 1%"),
        Note("deadline", "🏃", "Deadline dí sát nút"),
        Note("study", "📚", "Học thật, có bằng chứng"),
        Note("loading", "🌀", "Não đang tải lại"),
        Note("off", "🫠", "Xin phép tan ca"),
        Note("sleep", "💤", "Ngủ tí rồi tính"),
    )),
)

// Use the same decorative option factory as Good morning and OOTD. Only the
// localized display strings change; IDs stay stable across edits and reordering.
private fun captionBody() = buildString {
    for (group in groups) {
        appendLine("new-instance v0, $LIST")
        appendLine("invoke-direct {v0}, $LIST-><init>()V")
        appendLine("const-string v1, \"${group.start}\"")
        appendLine("const-string v2, \"${group.end}\"")
        appendLine("filled-new-array {v1, v2}, [Ljava/lang/String;")
        appendLine("move-result-object v4")
        appendLine("invoke-static {v4}, Ljava/util/Arrays;->asList([Ljava/lang/Object;)Ljava/util/List;")
        appendLine("move-result-object v4")
        appendLine("const-string v5, \"#FFFFFFE6\"")
        for (note in group.notes) {
            appendLine("const-string v1, \"aqua_vi_${note.id}\"")
            appendLine("const-string v2, \"${note.text}\"")
            appendLine("const-string v3, \"${note.emoji}\"")
            appendLine("invoke-static {v1, v2, v3, v4, v5}, $FACTORY")
            appendLine("move-result-object v6")
            appendLine("invoke-virtual {v0, v6}, $LIST->add(Ljava/lang/Object;)Z")
        }
        appendLine("new-instance v1, Lqf2;")
        appendLine("const-string v2, \"${group.title}\"")
        appendLine("invoke-direct {v1, v2, v0}, $SECTION")
        appendLine("invoke-virtual {p0, v1}, $LIST->add(Ljava/lang/Object;)Z")
    }
    // Build custom options using the same factory. The loop uses v7..v10 for
    // the options array, index, length and current row. p0 is v11.
    appendLine("""
        new-instance v0, $LIST
        invoke-direct {v0}, $LIST-><init>()V
        invoke-static {}, $LOCKET_EXT/settings/CaptionStudio;->options()[[Ljava/lang/String;
        move-result-object v7
        const/4 v8, 0x0
        array-length v9, v7
        :studio_next
        if-ge v8, v9, :studio_done
        aget-object v10, v7, v8
        const/4 v6, 0x0
        aget-object v1, v10, v6
        const/4 v6, 0x1
        aget-object v2, v10, v6
        const/4 v6, 0x2
        aget-object v3, v10, v6
        const/4 v6, 0x3
        aget-object v4, v10, v6
        const/4 v6, 0x4
        aget-object v5, v10, v6
        filled-new-array {v4, v5}, [Ljava/lang/String;
        move-result-object v4
        invoke-static {v4}, Ljava/util/Arrays;->asList([Ljava/lang/Object;)Ljava/util/List;
        move-result-object v4
        const-string v5, "#FFFFFFE6"
        invoke-static {v1, v2, v3, v4, v5}, $FACTORY
        move-result-object v6
        invoke-virtual {v0, v6}, $LIST->add(Ljava/lang/Object;)Z
        add-int/lit8 v8, v8, 0x1
        goto :studio_next
        :studio_done
        new-instance v1, Lqf2;
        const-string v2, "Của tôi"
        invoke-direct {v1, v2, v0}, $SECTION
        invoke-virtual {p0, v1}, $LIST->add(Ljava/lang/Object;)Z
        return-void
    """.trimIndent())
}

@Suppress("unused")
val locketVietnameseCaptionsPatch = patch(
    name = "Vietnamese photo captions",
    description = "Adds Caption Studio with personal notes, gradients, dates, battery, music settings and 30 Vietnamese captions.",
    default = true,
) {
    compatibleWith(Compatibility(
        name = "Locket Widget",
        packageName = "com.locket.Locket",
        apkFileType = app.morphe.patcher.patch.ApkFileType.APKM,
        appIconColor = 0xFFB000,
        targets = listOf(COMPATIBILITY_LOCKET.targets.single { it.version == "2.6.2" }),
    ))
    dependsOn(locketSettingsCorePatch)
    extendWith("extensions/extension.mpe")
    execute {
        registerLocketSetting("captionPatchRegistered")
        val owner = mutableClassDefBy("Lfc2;")
        val method = owner.methods.single { it.name == "invokeSuspend" }
        val code = method.implementation!!.instructions.toList()
        fun ref(i: Int) = (code.getOrNull(i) as? ReferenceInstruction)?.reference?.toString()
        // This coroutine has unrelated return paths. Only the final section
        // collection loop returns a fresh ArrayList after filtering empty sections.
        val end = code.indices.singleOrNull { i ->
            code[i].opcode == Opcode.RETURN_OBJECT &&
                ref(i - 2) == "$LIST->add(Ljava/lang/Object;)Z" &&
                ref(i - 5) == "Ljava/util/Collection;->isEmpty()Z" &&
                ref(i - 6) == "Lqf2;->b:Ljava/util/List;"
        } ?: throw PatchException("Locket caption list return not found")
        val reg = (code[end] as OneRegisterInstruction).registerA
        if ((code[end - 2] as FiveRegisterInstruction).registerC != reg ||
            code.indices.none { ref(it) == FACTORY } || code.indices.none { ref(it) == SECTION }
        ) throw PatchException("Unexpected Locket caption factory or list")
        val helper = MutableMethod(ImmutableMethod(
            owner.type, APPEND, listOf(ImmutableMethodParameter(LIST, null, null)), "V",
            AccessFlags.PRIVATE.value or AccessFlags.STATIC.value, null, null,
            ImmutableMethodImplementation(12, emptyList(), null, null),
        )).apply { addInstructions(0, captionBody()) }
        owner.methods.add(helper)
        owner.directMethods.add(helper)
        // The empty-list branch jumps directly to this return. Keep its label.
        method.replaceInstruction(end, "invoke-static/range {v$reg .. v$reg}, ${owner.type}->$APPEND($LIST)V")
        method.addInstruction(end + 1, "return-object v$reg")
    }
}
