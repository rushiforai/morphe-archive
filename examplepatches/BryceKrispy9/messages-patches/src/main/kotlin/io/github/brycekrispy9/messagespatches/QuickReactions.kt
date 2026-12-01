package io.github.brycekrispy9.messagespatches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import java.util.regex.Pattern

private val stockReactions = listOf("👍", "❤️", "😂", "😮", "😢", "😡", "👎")
private val oneGrapheme = Pattern.compile("\\X")
private const val RENDERER = "Lio/github/brycekrispy9/messagespatches/EmojiRenderer;"
private const val MAKE_ROW = "messagesPatchesCreateReactionRow"
private const val SLOTS = 5

private fun isSingleEmoji(value: String?): Boolean {
    if (value == null || value.length !in 1..32 || !oneGrapheme.matcher(value).matches()) return false
    val first = value.codePointAt(0)
    return first in 0x1F000..0x1FAFF || first in 0x2194..0x27BF ||
        first in 0x2934..0x2935 || first in 0x2B00..0x2BFF ||
        first in setOf(0xA9, 0xAE, 0x203C, 0x2049, 0x2122, 0x2139, 0x3030, 0x303D, 0x3297, 0x3299) ||
        (first.toChar() in "#*0123456789" && value.endsWith("\u20E3"))
}

// Emit only escaped UTF-16 code units so the user's text cannot change the instruction syntax.
private fun smaliString(value: String) = value.map { "\\u" + it.code.toString(16).padStart(4, '0') }
    .joinToString(prefix = "\"", postfix = "\"", separator = "")

@Suppress("unused")
val customizeQuickReactions = patch(
    name = "Customize quick reactions",
    description = "Choose five emojis for the long-press reaction row in individual and group chats.",
    default = false,
) {
    compatibleWith(messagesTarget)
    extendWith("extensions/emoji-renderer.mpe")

    val choices = stockReactions.take(SLOTS).mapIndexed { index, default ->
        stringOption(
            key = "slot${index + 1}",
            default = default,
            title = "Emoji ${index + 1}",
            description = "Paste one emoji to use in position ${index + 1}, counting from the left.",
            required = true,
            validator = { isSingleEmoji(it) },
        )
    }

    execute {
        checkMessagesBuild()
        val selected = choices.map { checkNotNull(it.value) }
        check(selected.distinct().size == SLOTS) { "Choose five different emoji for the reaction row." }
        if (selected != stockReactions.take(SLOTS)) {
            replaceReactionRow(selected)
            addTextEmojiFallback()
        }
    }
}

private fun replaceReactionRow(selected: List<String>) {
    val reactionLists = mutableClassDefBy("Laorg;")
    val initializer = reactionLists.methods.single { it.name == "<clinit>" }
    val instructions = initializer.implementation!!.instructions
    val store = instructions.withIndex().single {
        val field = (it.value as? ReferenceInstruction)?.reference as? FieldReference
        it.value.opcode == Opcode.SPUT_OBJECT && field?.definingClass == "Laorg;" &&
            field.name == "a" && field.type == "Lgekr;"
    }.index
    val factory = (instructions[store - 2] as ReferenceInstruction).reference as MethodReference
    check(factory.definingClass == "Lgekr;" && factory.name == "x" &&
        factory.returnType == "Lgekr;" && factory.parameterTypes.size == stockReactions.size &&
        instructions[store - 2].opcode == Opcode.INVOKE_STATIC_RANGE &&
        instructions[store - 1].opcode == Opcode.MOVE_RESULT_OBJECT) {
        "Could not identify the default emoji row."
    }

    // Keep the two extra stock entries available on layouts with a wider reaction row.
    val additional = (stockReactions.drop(SLOTS) + stockReactions.take(SLOTS))
        .filterNot(selected::contains).take(stockReactions.size - SLOTS)
    val allReactions = selected + additional
    val makeRow = MutableMethod(ImmutableMethod(
        "Laorg;", MAKE_ROW, emptyList(), "Lgekr;",
        AccessFlags.PRIVATE.value or AccessFlags.STATIC.value, emptySet(), emptySet(),
        ImmutableMethodImplementation(8, emptyList(), emptyList(), emptyList()),
    ))
    makeRow.addInstructions(0, buildString {
        allReactions.forEachIndexed { index, emoji ->
            appendLine("new-instance v$index, Lbjyv;")
            appendLine("const-string v7, ${smaliString(emoji)}")
            appendLine("invoke-direct {v$index, v7}, Lbjyv;-><init>(Ljava/lang/String;)V")
        }
        appendLine("invoke-static/range {v0 .. v6}, Lgekr;->x(${factory.parameterTypes.joinToString("")})Lgekr;")
        appendLine("move-result-object v0")
        appendLine("return-object v0")
    })
    reactionLists.methods.add(makeRow)
    initializer.replaceInstruction(store - 2, "invoke-static {}, Laorg;->$MAKE_ROW()Lgekr;")
}

private fun addTextEmojiFallback() {
    val mapper = mutableClassDefBy("Laosl;").methods.single {
        it.name == "a" && it.parameterTypes.firstOrNull() == "Lgekr;" &&
            it.returnType == "Ljava/util/List;"
    }
    val instructions = mapper.implementation!!.instructions
    val animation = instructions.withIndex().single {
        val method = (it.value as? ReferenceInstruction)?.reference as? MethodReference
        method?.definingClass == "Ljava/util/Map;" && method.name == "get"
    }.index + 2
    val append = instructions.withIndex().single {
        val method = (it.value as? ReferenceInstruction)?.reference as? MethodReference
        method?.definingClass == "Ljava/util/Collection;" && method.name == "add"
    }.index
    check(mapper.implementation!!.registerCount == 19 &&
        instructions[animation - 1].opcode == Opcode.MOVE_RESULT_OBJECT &&
        instructions[animation].opcode == Opcode.INVOKE_VIRTUAL && animation < append) {
        "Could not identify the reaction renderer's animation branch."
    }

    // Preserve stock animations. For custom emoji, reuse the existing image button and its
    // original click handler, selection state and accessibility label.
    mapper.addInstructionsWithLabels(
        animation,
        """
            if-nez v3, :stock_animation
            new-instance v3, Lezhn;
            invoke-static {v7}, $RENDERER->modelKey(Ljava/lang/String;)Ljava/lang/String;
            move-result-object v8
            invoke-direct {v12, v7, v2}, Laosl;->f(Ljava/lang/String;Z)Ljava/lang/String;
            move-result-object v2
            const/4 v7, 0x0
            invoke-direct {v3, v8, v2, v5, v7}, Lezhn;-><init>(Ljava/lang/String;Ljava/lang/String;Lheio;Ljava/lang/String;)V
            goto :append_reaction
        """.trimIndent(),
        ExternalLabel("stock_animation", animation),
        ExternalLabel("append_reaction", append),
    )

    val image = mutableClassDefBy("Lezib;").methods.single {
        it.name == "a" && it.parameterTypes.size == 3 && it.returnType == "Ljava/lang/Object;"
    }
    val parseUri = image.implementation!!.instructions.withIndex().single {
        val method = (it.value as? ReferenceInstruction)?.reference as? MethodReference
        method?.definingClass == "Landroid/net/Uri;" && method.name == "parse"
    }.index
    check(image.implementation!!.registerCount == 27) {
        "Could not identify the reaction image renderer."
    }
    image.replaceInstruction(
        parseUri,
        "invoke-static {v1, v2}, $RENDERER->imageModel(Ljava/lang/String;I)Ljava/lang/Object;",
    )
}
