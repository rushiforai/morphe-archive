package app.southstar21.patches.x.layout.navbar

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.southstar21.patches.x.shared.COMPOSER
import app.southstar21.patches.x.shared.FUNCTION0
import app.southstar21.patches.x.shared.FUNCTION3
import app.southstar21.patches.x.shared.MODIFIER
import app.southstar21.patches.x.shared.OBJECT
import app.southstar21.patches.x.shared.call
import app.southstar21.patches.x.shared.classOf
import app.southstar21.patches.x.shared.classWithString
import app.southstar21.patches.x.shared.code
import app.southstar21.patches.x.shared.field
import app.southstar21.patches.x.shared.fillStub
import app.southstar21.patches.x.shared.hasString
import app.southstar21.patches.x.shared.isStatic
import app.southstar21.patches.x.shared.method
import app.southstar21.patches.x.shared.orChanged
import app.southstar21.patches.x.shared.parameters1
import app.southstar21.patches.x.shared.takes
import app.southstar21.patches.x.shared.theOnly
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

private const val NAV_BAR = "Lapp/southstar21/extension/x/navbar/NavBar;"
private const val BRIDGE = "Lapp/southstar21/extension/x/navbar/Bridge;"
private const val BUTTON_ANCHOR = "Lapp/southstar21/extension/x/navbar/ButtonAnchor;"
private const val INTEGER = "Ljava/lang/Integer;"

/**
 * X's round button for a new post, message or list, which every page shows with the same function [row]. It is
 * put beside a folded glass bar by what an [anchor] says of that bar.
 */
internal class PostButton(
    val row: Method,
    /** Where [row] has got its anchor, in register [anchorRegister]. */
    val anchorAt: Int,
    val anchorRegister: Int,
    val anchor: ClassDef,
    /** The call that shows it or not, with whether and its modifier in [shownRegister] and the next. */
    val shownAt: Int,
    val shownRegister: Int,
    /** What X's anchor answers with, by what our own has for it: `center`, `bottom` and `size`. */
    val answers: Map<String, Method>,
    /** Notes that a button is there. */
    val notes: Method,
    val icon: Method,
    /** What all of X's floating buttons are filled with, and what color is on that. */
    val fill: Method,
    val ink: Method,
    val layer: List<Method>,
    /** Keeps touches at the end of the page from it while the glass bar is open, [shieldHeight] of its parameters px high. */
    val shield: Method,
    val shieldHeight: Int,
)

context(patchContext: BytecodePatchContext)
internal fun findPostButton(look: TabLook, pill: Pill): PostButton {
    val name = "ComposerFabDockRow"
    val home = classWithString(name)
    val row = home.method("post button") { it.hasString(name) }
    val code = row.code
    val anchorAt = code.withIndex().filter { (_, one) ->
        val call = one.call
        call != null && one.opcode == Opcode.INVOKE_INTERFACE && call.parameterTypes.isEmpty() &&
            call.returnType.startsWith("L") && call.returnType != OBJECT
    }.theOnly("anchor of the post button").index
    val anchor = classOf(code[anchorAt].call!!.returnType)
    val result = code[anchorAt + 1]
    if (result.opcode != Opcode.MOVE_RESULT_OBJECT) null.orChanged("the anchor of the post button")

    val shown = code.withIndex().filter { (_, one) ->
        val types = one.call?.parameterTypes?.map(CharSequence::toString).orEmpty()
        one.opcode == Opcode.INVOKE_STATIC_RANGE && types.take(2) == listOf("Z", MODIFIER) && FUNCTION3 in types && COMPOSER in types
    }.theOnly("call that shows the post button")

    // Beside the bar in the same class, and called where the bar is.
    val glass = classOf(pill.method.definingClass)
    val shield = glass.method("touch shield under the glass bar") { method ->
        method.isStatic && method.returnType == "V" && method.takes("I", COMPOSER, MODIFIER, FUNCTION0)
    }
    val whole = glass.methods.filter { method ->
        method.implementation != null && method.code.any { it.call?.toString() == pill.method.toString() } &&
            method.code.any { it.call?.toString() == shield.toString() }
    }
    if (whole.size != 1) null.orChanged("the glass bar with its touch shield")

    val (answers, notes) = findAnswers(anchor)
    return PostButton(
        row, anchorAt, (result as OneRegisterInstruction).registerA, anchor,
        shown.index, (shown.value as RegisterRangeInstruction).startRegister,
        answers, notes, findIconDrawer(look.iconId.definingClass),
        findColor(home, look.palette.brand), findColor(home, look.palette.onBrand),
        findLayerSetters(), shield, shield.parameters1.indexOf(FUNCTION0),
    )
}

/** The anchor's questions all have names without a meaning: X's own anchor tells them apart. */
context(patchContext: BytecodePatchContext)
private fun findAnswers(anchor: ClassDef): Pair<Map<String, Method>, Method> {
    val known = anchor.methods.toList()
    if (known.any { it.parameterTypes.isNotEmpty() || it.returnType == "J" || it.returnType == "D" }) {
        null.orChanged("the anchor of the post button with questions alone")
    }
    val question = { what: String, type: String -> known.filter { it.returnType == type }.theOnly(what) }
    question("answer how far the glass bar is folded", "F")
    val above = question("answer what the post button stays above", INTEGER)

    // The others only pass on what this one says: they hold another anchor.
    val found = mutableListOf<ClassDef>()
    patchContext.classDefForEach { classDef ->
        if (anchor.type in classDef.interfaces && classDef.instanceFields.none { it.type == anchor.type }) found += classDef
    }
    val real = found.theOnly("anchor of the glass bar")
    fun own(method: Method) = real.method("answer ${method.name}") { it.name == method.name && it.takes() && it.returnType == method.returnType }
    fun fields(method: Method) = own(method).code.filter { it.opcode == Opcode.IGET_OBJECT }.mapNotNull { it.field }

    val fromBottom = fields(above).first { it.definingClass == real.type }.name
    val (bottom, rest) = known.filter { it.returnType == "I" }.partition { method -> fields(method).any { it.name == fromBottom } }
    val (size, center) = rest.partition { fields(it).size == 1 }

    // Two take notes: of what X shows beside the bar, which the anchor asks about itself, and of the buttons.
    val shows = question("answer what X shows beside the bar", "Lkotlin/jvm/functions/Function2;")
    val asked = fields(shows).map { it.toString() }
    val notes = known.filter { method ->
        val states = fields(method).filter { it.definingClass != real.type }.map { it.toString() }
        patchContext.classDefByOrNull(method.returnType)?.methods?.any { it.name == "dispose" } == true &&
            states.isNotEmpty() && states.none { it in asked }
    }.theOnly("note of a post button")
    return mapOf(
        "bottom" to bottom.theOnly("answer how far up the post button goes"),
        "size" to size.theOnly("answer how large the post button gets"),
        "center" to center.theOnly("answer how far in the post button goes"),
    ) to notes
}

/** What draws any of X's icons. */
context(patchContext: BytecodePatchContext)
private fun findIconDrawer(icon: String): Method {
    val found = mutableListOf<Method>()
    patchContext.classDefForEach { classDef ->
        if (!classDef.type.startsWith("Lcom/x/compose/core/")) return@classDefForEach
        found += classDef.methods.filter {
            it.isStatic && it.takes(icon, "Ljava/lang/String;", MODIFIER, "J", "Z", COMPOSER, "I", "I")
        }
    }
    return found.theOnly("function that draws an icon")
}

/** The function beside the button's row that answers with one of X's colors. */
context(_: BytecodePatchContext)
private fun findColor(beside: ClassDef, color: FieldReference) = beside.method("color ${color.name} of the post button") { method ->
    method.isStatic && method.returnType == "J" && method.takes(COMPOSER) && method.code.any { it.field?.toString() == color.toString() }
}

/** The sizes and the opacity of a graphicsLayer: each notes its change with a bit of its own. */
context(patchContext: BytecodePatchContext)
private fun findLayerSetters(): List<Method> {
    fun ClassDef.setters(bit: Int) = virtualMethods.filter { method ->
        method.takes("F") && method.returnType == "V" && method.implementation != null &&
            method.code.any { it.opcode == Opcode.OR_INT_LIT8 && (it as NarrowLiteralInstruction).narrowLiteral == bit }
    }
    val found = mutableListOf<ClassDef>()
    patchContext.classDefForEach { classDef ->
        if (classDef.type.startsWith("Landroidx/compose/ui/graphics/") && listOf(1, 2, 4).all { classDef.setters(it).size == 1 }) {
            found += classDef
        }
    }
    val scope = found.theOnly("layer whose size and opacity can be set")
    return listOf(1, 2, 4).map { scope.setters(it).single() }
}

context(_: BytecodePatchContext)
internal fun fillPostButtonStubs(button: PostButton) {
    val (wide, high, opacity) = button.layer
    fillStub(
        BRIDGE,
        "layer",
        0,
        """
            check-cast p0, ${wide.definingClass}
            invoke-virtual { p0, p1 }, $wide
            invoke-virtual { p0, p1 }, $high
            invoke-virtual { p0, p2 }, $opacity
            return-void
        """,
    )
}

context(_: BytecodePatchContext)
internal fun hookPostButton(button: PostButton) {
    makeAnchor(button)
    mutable(button.row).apply {
        // From the last to the first, so that each leaves the places before it as they were.
        val shown = button.shownRegister
        addInstructions(button.shownAt + 1, "invoke-static { }, $NAV_BAR->posted()V")
        addInstructions(
            button.shownAt,
            """
                invoke-static/range { v$shown .. v${shown + 1} }, $NAV_BAR->post(ZLjava/lang/Object;)Ljava/lang/Object;
                move-result-object v${shown + 1}
                check-cast v${shown + 1}, $MODIFIER
            """,
        )
        val anchor = button.anchorRegister
        addInstructions(
            button.anchorAt + 2,
            """
                invoke-static/range { v$anchor .. v$anchor }, $NAV_BAR->anchor(Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object v$anchor
                check-cast v$anchor, ${button.anchor.type}
            """,
        )
    }
    val height = button.shieldHeight
    mutable(button.shield).addInstructions(
        0,
        """
            invoke-static/range { p$height .. p$height }, $NAV_BAR->shield(Ljava/lang/Object;)Ljava/lang/Object;
            move-result-object p$height
            check-cast p$height, $FUNCTION0
        """,
    )
    hookColor(button.fill, "$NAV_BAR->buttonFill(J)J")
    hookColor(button.ink, "$NAV_BAR->buttonInk(J)J")
    mutable(button.icon).addInstructions(0, "invoke-static/range { p0 .. p0 }, $NAV_BAR->icon(Ljava/lang/Object;)V")
}

context(_: BytecodePatchContext)
private fun hookColor(color: Method, hook: String) = mutable(color).apply {
    val at = instructions.withIndex().filter { it.value.opcode == Opcode.RETURN_WIDE }.theOnly("end of ${color.name}").index
    val register = (instructions[at] as OneRegisterInstruction).registerA
    addInstructions(
        at,
        """
            invoke-static/range { v$register .. v${register + 1} }, $hook
            move-result-wide v$register
        """,
    )
}

/** Makes our anchor one of X's: it asks X's own first, and may put its own answer in the place of that one's. */
context(patchContext: BytecodePatchContext)
private fun makeAnchor(button: PostButton) {
    val type = button.anchor.type
    val ours = patchContext.mutableClassDefBy(BUTTON_ANCHOR)
    val note = classOf(button.notes.returnType)
    val dispose = note.methods.filter { it.name == "dispose" }.theOnly("end of a note")
    if (note.methods.count() != 1) null.orChanged("a note that can only be ended")
    ours.interfaces.add(type)
    ours.interfaces.add(note.type)

    fun add(method: Method, smali: String) {
        if (ours.methods.any { it.name == method.name && it.parameters1 == method.parameters1 }) {
            null.orChanged("the name of ${method.name} in the anchor")
        }
        ours.methods.add(
            ImmutableMethod(
                ours.type,
                method.name,
                emptyList(),
                method.returnType,
                AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
                null,
                null,
                MutableMethodImplementation(3),
            ).toMutable().apply { addInstructionsWithLabels(0, smali) },
        )
    }

    val names = button.answers.entries.associate { it.value.name to it.key }
    button.anchor.methods.forEach { method ->
        val wide = method.returnType.startsWith("L")
        val result = if (wide) "move-result-object v0" else "move-result v0"
        val ask = """
            iget-object v0, p0, $BUTTON_ANCHOR->theirs:$OBJECT
            check-cast v0, $type
            invoke-interface { v0 }, $method
            $result
        """
        val change = when {
            method.name == button.notes.name -> "invoke-virtual { p0, v0 }, $BUTTON_ANCHOR->appeared($OBJECT)V\nreturn-object p0"

            method.returnType == "F" -> "invoke-virtual { p0, v0 }, $BUTTON_ANCHOR->docked(F)F\nmove-result v0\nreturn v0"

            method.returnType == INTEGER ->
                "invoke-virtual { p0, v0 }, $BUTTON_ANCHOR->above($INTEGER)$INTEGER\nmove-result-object v0\nreturn-object v0"

            method.returnType == "I" -> when (names[method.name]) {
                "center" -> "invoke-virtual { p0, v0 }, $BUTTON_ANCHOR->center(I)I\nmove-result v0\nreturn v0"
                "bottom" -> "invoke-virtual { p0, v0 }, $BUTTON_ANCHOR->bottom(I)I\nmove-result v0\nreturn v0"
                "size" -> "invoke-virtual { p0, v0 }, $BUTTON_ANCHOR->size(I)I\nmove-result v0\nreturn v0"
                else -> null.orChanged("the meaning of ${method.name} in the anchor")
            }

            wide -> "return-object v0"

            else -> "return v0"
        }
        add(method, "$ask\n$change")
    }
    add(
        dispose,
        """
            invoke-virtual { p0 }, $BUTTON_ANCHOR->gone()$OBJECT
            move-result-object v0
            if-eqz v0, :none
            check-cast v0, ${note.type}
            invoke-interface { v0 }, $dispose
            :none
            return-void
        """,
    )
}
