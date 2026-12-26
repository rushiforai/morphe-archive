package app.noam.patches.bump.chat

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.noam.patches.bump.misc.extension.extensionHookPatch
import app.noam.patches.bump.shared.Constants
import app.noam.patches.bump.shared.Found
import app.noam.patches.bump.shared.code
import app.noam.patches.bump.shared.deadFrom
import app.noam.patches.bump.shared.fieldReference
import app.noam.patches.bump.shared.findMethods
import app.noam.patches.bump.shared.key
import app.noam.patches.bump.shared.literal
import app.noam.patches.bump.shared.methodReference
import app.noam.patches.bump.shared.mutable
import app.noam.patches.bump.shared.stringReference
import app.noam.patches.bump.shared.typeReference
import app.noam.patches.bump.shared.typeWithString
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction

private const val TEXT = "Ljava/lang/CharSequence;"

/** The bit that leaves the bubble's autoSize argument at its default. */
private const val AUTO_SIZE_DEFAULT = 0x2000

private val Method.isStatic get() = AccessFlags.STATIC.isSet(accessFlags)

@Suppress("unused")
val rightToLeftPatch = bytecodePatch(
    name = "Hebrew in chat",
    description = "Hebrew and Arabic messages run from the right, start at the right, and keep their words whole. " +
        "Messages in English stay as they are.",
) {
    compatibleWith(Constants.COMPATIBILITY)

    dependsOn(extensionHookPatch)

    execute {
        // A bubble style: its text style and, for a plain bubble text, the smaller config made of it.
        val textStyle = typeWithString("TextStyle(color=")
        val bubbleStyle = typeWithString("BubbleStyleConfiguration(style=")
        val bubbleText = typeWithString("BubbleTextConfiguration(textStyle=")
        fun styleOf(type: String) = classDefBy(type).fields.single { !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == textStyle }.name
        val styles = listOf(bubbleStyle, bubbleText).associateWith { styleOf(it) }
        fun Instruction.readsStyle(of: Collection<String>) = opcode == Opcode.IGET_OBJECT && fieldReference!!.let {
            it.definingClass in of && it.name == styles[it.definingClass]
        }
        fun readers(vararg of: String, which: (Method) -> Boolean) =
            findMethods { _, method, code -> which(method) && code.any { it.readsStyle(of.toList()) } }
        fun List<Found>.one(what: String) = singleOrNull() ?: throw PatchException("Found $size of $what")

        // The text of a message in its bubble: (text, bubble style, modifier, font, size, align, ...). A label drawn by
        // another function takes the same first two, but not a font.
        val message = readers(bubbleStyle) {
            it.isStatic && it.parameterTypes.size > 12 && it.parameterTypes[0].toString() == TEXT &&
                it.parameterTypes[1].toString() == bubbleStyle && it.parameterTypes[4].toString() == "J" && it.parameterTypes[5].toString() == "I"
        }.one("message texts")
        mutable(message).apply {
            followText(this, indexOfStyle { it.readsStyle(listOf(bubbleStyle)) }.single(), textStyle, always = false)
            val font = parameterTypes[3].toString()
            addInstructions(
                0,
                """
                    invoke-static/range { p0 .. p6 }, ${Constants.MESSAGES}->align(${"Ljava/lang/Object;".repeat(4)}JI)I
                    move-result p6
                    invoke-static/range { p0 .. p3 }, ${Constants.MESSAGES}->font(${"Ljava/lang/Object;".repeat(4)})Ljava/lang/Object;
                    move-result-object p3
                    check-cast p3, $font
                """,
            )
        }

        // The same text without a bubble of its own, as on the map.
        val plain = readers(bubbleText) { it.isStatic && it.parameterTypes.firstOrNull()?.toString() == TEXT }.one("plain message texts")
        mutable(plain).apply {
            indexOfStyle { it.readsStyle(listOf(bubbleText)) }.reversed().forEach { followText(this, it, textStyle, always = false) }
        }

        // The text box of a chat, and the one of quick replies.
        val alignments = typeWithString("StyledTextNodeContent(content=").let { node ->
            classDefBy(node).fields.map { it.type }.single { type -> classDefByOrNull(type)?.superclass == "Ljava/lang/Enum;" }
        }
        fun Instruction.givesAlign() = methodReference?.let {
            opcode == Opcode.INVOKE_STATIC && it.returnType == "I" && it.parameterTypes.map { type -> type.toString() } == listOf(alignments)
        } == true
        val box = findMethods { _, _, code -> code.any { it.readsStyle(listOf(bubbleStyle)) } && code.any { it.givesAlign() } }.one("chat text boxes")
        mutable(box).apply {
            code().indices.reversed().filter { code()[it].givesAlign() }.forEach { index ->
                val align = (code()[index + 1] as OneRegisterInstruction).registerA
                addInstructions(
                    index + 2,
                    """
                        invoke-static/range { v$align .. v$align }, ${Constants.MESSAGES}->alignInBox(I)I
                        move-result v$align
                    """,
                )
            }
            indexOfStyle { it.readsStyle(listOf(bubbleStyle)) }.reversed().forEach { followText(this, it, textStyle, always = true) }
        }
        val reply = readers(bubbleStyle) {
            it.isStatic && it.parameterTypes.size > 12 && it.parameterTypes[1].toString() == bubbleStyle &&
                it.parameterTypes[0].toString() !in listOf(TEXT, "Ljava/lang/String;")
        }.one("reply text boxes")
        // The box itself is drawn by a lambda that reads the style again.
        val lambdas = classDefBy(reply.type).methods.single { it.key() == reply.key }.code()
            .filter { it.opcode == Opcode.NEW_INSTANCE }.mapNotNull { it.typeReference }.toSet()
        findMethods { classDef, _, code -> classDef.type in lambdas && code.any { it.readsStyle(listOf(bubbleStyle)) } }.forEach { lambda ->
            mutable(lambda).apply {
                indexOfStyle { it.readsStyle(listOf(bubbleStyle)) }.reversed().forEach { followText(this, it, textStyle, always = true) }
            }
        }
        mutable(reply).apply {
            // (state, bubble style, modifier, enabled, font, size, align, ...)
            if (parameterTypes.subList(5, 7).map { it.toString() } != listOf("J", "I")) throw PatchException("The reply text box takes $parameterTypes")
            indexOfStyle { it.readsStyle(listOf(bubbleStyle)) }.reversed().forEach { followText(this, it, textStyle, always = true) }
            addInstructions(
                0,
                """
                    invoke-static/range { p7 .. p7 }, ${Constants.MESSAGES}->alignInBox(I)I
                    move-result p7
                """,
            )
        }

        // A message carries the size its sender's phone gave its bubble: sized(modifier, transform) sets that as the
        // least and, one pixel wider, the most. Then the message goes to its bubble, which can fit its text.
        val transform = typeWithString("Transform(center=")
        val modifier = classDefBy(message.type).methods.single { it.key() == message.key }.parameterTypes[2].toString()
        val autoSize = findMethods { _, method, code ->
            method.name == "<init>" && code.any { it.stringReference?.startsWith("AutoSize.StepBased: stepSize must be") == true }
        }.one("auto sizes").type
        fun Instruction.takes() = methodReference!!.parameterTypes.map { it.toString() }
        fun Instruction.sizes() = opcode == Opcode.INVOKE_STATIC && methodReference!!.returnType == modifier &&
            takes().let { it.size == 3 && it[0] == modifier && it[1] == transform }
        fun Instruction.bubble() = opcode == Opcode.INVOKE_STATIC_RANGE &&
            takes().let { it.size > 12 && it[0] == TEXT && it[2] == modifier && it[4] == "J" && autoSize in it }
        val messages = findMethods { _, _, code -> code.any { it.sizes() } && code.any { it.bubble() } }
        if (messages.size != 3) throw PatchException("Found ${messages.size} places that draw messages")
        val sizing = messages.map { found ->
            classDefBy(found.type).methods.single { it.key() == found.key }.code().first { it.sizes() }.methodReference!!
        }.distinctBy { it.definingClass + it.name }.singleOrNull() ?: throw PatchException("Messages are sized in several ways")
        val sizeIn = mutableClassDefBy(sizing.definingClass).methods.single {
            it.name == sizing.name && it.parameterTypes.map { type -> type.toString() } == sizing.parameterTypes.map { type -> type.toString() }
        }.run {
            val at = code().indexOfFirst { it.methodReference?.parameterTypes?.map { type -> type.toString() } == listOf(modifier, "F", "F", "F", "F") }
            if (at < 0) throw PatchException("No limits in ${sizing.definingClass}")
            // sizeIn(modifier, minWidth, minHeight, maxWidth, maxHeight)
            val height = (code()[at] as FiveRegisterInstruction).registerE
            val reference = code()[at].methodReference!!
            addInstruction(at, "invoke-static { v$height }, ${Constants.MESSAGES}->height(F)V")
            reference
        }
        fun String.dotted() = removePrefix("L").removeSuffix(";").replace('/', '.')
        mutableClassDefBy(Constants.MESSAGES).methods.forEach { method ->
            val value = when (method.name) {
                "autoSizeClass" -> autoSize.dotted()
                "sizeInClass" -> sizeIn.definingClass.dotted()
                "sizeInMethod" -> sizeIn.name
                else -> return@forEach
            }
            method.replaceInstruction(0, "const-string v0, \"$value\"")
        }

        messages.forEach { found ->
            mutable(found).apply {
                val at = code().indexOfFirst { it.bubble() }
                val call = code()[at] as RegisterRangeInstruction
                val parameters = code()[at].methodReference!!.parameterTypes.map { it.toString() }
                val first = call.startRegister
                var register = first
                var size = -1
                parameters.forEach { type ->
                    if (type == autoSize) size = register
                    register += if (type == "J" || type == "D") 2 else 1
                }
                // The last argument says which of the others to leave at their defaults.
                val defaults = first + call.registerCount - 1
                val set = (at - 1 downTo 0).first { (code()[it] as? OneRegisterInstruction)?.registerA == defaults }
                val mask = code()[set].literal ?: throw PatchException("${found.type}: the defaults aren't a constant")
                if (mask and AUTO_SIZE_DEFAULT == 0) throw PatchException("${found.type} already fits its text")
                val arguments = "{ v$first .. v${first + 5} }"
                val types = "${"Ljava/lang/Object;".repeat(4)}J"
                addInstructions(
                    at,
                    """
                        invoke-static/range $arguments, ${Constants.MESSAGES}->autoSize($types)Ljava/lang/Object;
                        move-result-object v$size
                        check-cast v$size, $autoSize
                        invoke-static/range $arguments, ${Constants.MESSAGES}->modifier($types)Ljava/lang/Object;
                        move-result-object v${first + 2}
                        check-cast v${first + 2}, $modifier
                    """,
                )
                replaceInstruction(set, "const/16 v$defaults, ${mask and AUTO_SIZE_DEFAULT.inv()}")
            }
        }
    }
}

private fun MutableMethod.indexOfStyle(reads: (Instruction) -> Boolean) = code().indices.filter { reads(code()[it]) }

/** The text style read at [index] goes through the extension, with the method's first parameter as the text. */
private fun BytecodePatchContext.followText(method: MutableMethod, index: Int, textStyle: String, always: Boolean) = method.run {
    val code = code()
    val style = (code[index] as OneRegisterInstruction).registerA
    if (always) {
        addInstructions(
            index + 1,
            """
                invoke-static/range { v$style .. v$style }, ${Constants.MESSAGES}->followText(Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object v$style
                check-cast v$style, $textStyle
            """,
        )
        return@run
    }
    val text = implementation!!.registerCount - parameterTypes.sumOf { type -> if (type.toString() in listOf("J", "D")) 2L else 1L }.toInt()
    if (code.any { it.opcode.setsRegister() && (it as? OneRegisterInstruction)?.registerA == text }) throw PatchException("$definingClass->$name reuses its text")
    val free = (0..15).firstOrNull { it != style && code.deadFrom(it, index + 1) } ?: throw PatchException("$definingClass->$name: no free register")
    addInstructions(
        index + 1,
        """
            move-object/from16 v$free, v$text
            invoke-static { v$style, v$free }, ${Constants.MESSAGES}->style(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
            move-result-object v$style
            check-cast v$style, $textStyle
        """,
    )
}
