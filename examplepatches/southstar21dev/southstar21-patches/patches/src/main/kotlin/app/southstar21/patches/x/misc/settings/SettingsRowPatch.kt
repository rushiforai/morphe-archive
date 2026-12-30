package app.southstar21.patches.x.misc.settings

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.southstar21.patches.x.layout.navbar.findEmptyModifier
import app.southstar21.patches.x.misc.extension.xSharedExtensionPatch
import app.southstar21.patches.x.shared.COMPOSER
import app.southstar21.patches.x.shared.FUNCTION0
import app.southstar21.patches.x.shared.MODIFIER
import app.southstar21.patches.x.shared.call
import app.southstar21.patches.x.shared.classOf
import app.southstar21.patches.x.shared.classWithString
import app.southstar21.patches.x.shared.code
import app.southstar21.patches.x.shared.fieldOfType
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
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

private const val SETTINGS_ROW = "Lapp/southstar21/extension/x/settings/SettingsRow;"
private const val LIST = "Ljava/util/List;"
private const val CARD_HOOK = "$SETTINGS_ROW->card(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I)Z"

private const val SIDEBAR_ROW = "Lapp/southstar21/extension/x/settings/SidebarRow;"
private const val BIG_BEGUN = "$SIDEBAR_ROW->begunBig(Ljava/lang/Object;)V"
private const val SMALL_BEGUN = "$SIDEBAR_ROW->begunSmall(Ljava/lang/Object;)V"
private const val STRING = "Ljava/lang/String;"
private const val FUNCTION = "Lkotlin/Function;"

/** Where Compose's class for a composable that's handed on is. X renames the class itself. */
private const val COMPOSABLES = "Landroidx/compose/runtime/internal/"

/**
 * Puts our card at the top of X's own Settings, and a row into its sidebar. In the settings the card stands for a
 * row in the list X draws, so patches that add theirs to the same list keep them, and the row is there should the
 * card fail.
 */
val xSettingsRowPatch = bytecodePatch {
    dependsOn(xSharedExtensionPatch)

    execute {
        val row = classWithString("SettingsListItem(title=")
        val section = classWithString("SettingsListSection(title=")
        val public = AccessFlags.PUBLIC
        val newRow = row.method("full constructor") {
            it.name == "<init>" && public.isSet(it.accessFlags) && it.parameterTypes.size == 9
        }
        val types = newRow.parameters1
        // (title, description, icon, value, opens a tray, on click, where it leads, dialog, loading)
        val text = types[0]
        if (types[1] != text || types[3] != text || types[4] != "Z" || types[5] != FUNCTION0 || types[8] != "Z") {
            null.orChanged("the settings row's constructor")
        }
        val newSection = section.method("full constructor") { it.name == "<init>" && it.takes(text, text, LIST) }
        val literal = classWithString("Literal(text=") { it.superclass == text }
        val newLiteral = literal.method("constructor from a text") {
            it.name == "<init>" && it.takes("Ljava/lang/String;") && public.isSet(it.accessFlags)
        }

        // The list on the first settings page: made without parameters, of rows in a section, with a row
        // for subscriptions only where they're on. The pages it leads to have lists of their own.
        val pages = mutableListOf<Pair<String, String>>()
        classDefForEach { classDef ->
            classDef.methods.forEach { method ->
                if (method.implementation == null || method.isStatic || method.returnType != LIST) return@forEach
                if (method.parameterTypes.isNotEmpty() || !method.hasString("subscriptions_enabled")) return@forEach
                val calls = method.code.mapNotNull { it.call }.filter { it.name == "<init>" }.map { it.definingClass }
                if (calls.count { it == row.type } > 5 && section.type in calls) {
                    pages += classDef.type to method.name
                }
            }
        }
        val (pageType, pageMethod) = pages.theOnly("list of X's settings")

        // What draws one section: (section, its rows as a composable, composer, changed).
        val drawers = mutableListOf<Method>()
        classDefForEach { classDef ->
            drawers += classDef.methods.filter {
                it.isStatic && it.returnType == "V" && it.parameterTypes.size == 4 &&
                    it.parameters1.let { types -> types[0] == section.type && types[2] == COMPOSER && types[3] == "I" }
            }
        }
        val drawer = drawers.theOnly("function that draws a section of X's settings")
        if (drawer.implementation!!.registerCount <= 4) null.orChanged("a free register where X draws a section")
        // Before its first line, so Compose sees either our card or X's section.
        mutableClassDefBy(classOf(drawer.definingClass)).methods
            .filter { it.name == drawer.name && it.parameters1 == drawer.parameters1 }
            .theOnly("function that draws a section of X's settings").addInstructionsWithLabels(
                0,
                """
                    invoke-static/range { p0 .. p3 }, $CARD_HOOK
                    move-result v0
                    if-eqz v0, :original
                    return-void
                    :original
                    nop
                """,
            )
        fillStub(
            SETTINGS_ROW,
            "rows",
            1,
            """
                check-cast p0, ${section.type}
                iget-object v0, p0, ${section.fieldOfType(LIST)}
                return-object v0
            """,
        )

        mutableClassDefBy(classOf(pageType)).methods
            .filter { it.name == pageMethod && it.parameterTypes.isEmpty() && it.returnType == LIST }
            .theOnly("list of X's settings").apply {
                val at = instructions.withIndex().filter { it.value.opcode == Opcode.RETURN_OBJECT }
                    .map { it.index }.theOnly("return of the list of X's settings")
                val register = (instructions[at] as OneRegisterInstruction).registerA
                // Replaced in place, so jumps to the return go through the hook too.
                replaceInstruction(
                    at,
                    "invoke-static/range { v$register .. v$register }, " +
                        "$SETTINGS_ROW->sections(Ljava/util/List;)Ljava/util/List;",
                )
                addInstructions(
                    at + 1,
                    """
                        move-result-object v$register
                        return-object v$register
                    """,
                )
            }

        // Object newRow(String title, String description, Function0 onClick). The constructor takes ten
        // registers in a row: the new row and its nine parameters.
        fillStub(
            SETTINGS_ROW,
            "newRow",
            10,
            """
                new-instance v0, ${row.type}
                new-instance v1, ${literal.type}
                invoke-direct { v1, p0 }, $newLiteral
                new-instance v2, ${literal.type}
                invoke-direct { v2, p1 }, $newLiteral
                const/4 v3, 0x0
                const/4 v4, 0x0
                const/4 v5, 0x0
                move-object v6, p2
                const/4 v7, 0x0
                const/4 v8, 0x0
                const/4 v9, 0x0
                invoke-direct/range { v0 .. v9 }, $newRow
                return-object v0
            """,
        )
        // Object newSection(List rows)
        fillStub(
            SETTINGS_ROW,
            "newSection",
            2,
            """
                new-instance v0, ${section.type}
                const/4 v1, 0x0
                invoke-direct { v0, v1, v1, p0 }, $newSection
                return-object v0
            """,
        )

        addToSidebar()
    }
}

/**
 * The rows of X's sidebar are all drawn by two functions, one for each of its lists. Ours is drawn
 * by the same function as the row it belongs above, and becomes a part of that one, right after Compose has decided
 * that this row is drawn. Before the row has begun, X drawing it again by itself would find something there that
 * isn't its own. Between the two, X skipping a row that hasn't changed would find something drawn already, and
 * Compose stops the app for that. A skipped row keeps what it drew last, ours with it.
 */
context(patchContext: BytecodePatchContext)
private fun addToSidebar() {
    // X's own Settings among what the sidebar can show, and the function that has the icon for each of those.
    val settings = classWithString("Settings") { classDef ->
        classDef.interfaces.isNotEmpty() && classDef.staticFields.count { it.type == classDef.type } == 1 &&
            classDef.methods.any { it.name == "toString" && it.hasString("Settings") } &&
            findIconOf(classDef).isNotEmpty()
    }
    val iconOf = findIconOf(settings).theOnly("icon of a row in X's sidebar")
    val instance = settings.staticFields.filter { it.type == settings.type }.theOnly("Settings in X's sidebar")
    fillStub(
        SIDEBAR_ROW,
        "settingsIcon",
        1,
        """
            sget-object v0, $instance
            invoke-static { v0 }, $iconOf
            move-result-object v0
            return-object v0
        """,
    )

    val icon = iconOf.returnType
    val newIcon = classOf(icon).method("constructor") { it.name == "<init>" && it.takes("I", "Z") }
    fillStub(
        SIDEBAR_ROW,
        "newIcon",
        2,
        """
            new-instance v0, $icon
            const/4 v1, 0x0
            invoke-direct { v0, p0, v1 }, $newIcon
            return-object v0
        """,
    )

    val home = iconOf.definingClass.substringBeforeLast('/') + "/"
    val rows = mutableListOf<Method>()
    patchContext.classDefForEach { classDef ->
        if (!classDef.type.startsWith(home)) return@classDefForEach
        rows += classDef.methods.filter { method ->
            method.isStatic && method.implementation != null && method.returnType == "V" &&
                listOf(iconOf.returnType, STRING, FUNCTION0, MODIFIER, COMPOSER).all { type ->
                    method.parameters1.count { it == type } == 1
                }
        }
    }
    if (rows.size != 2) null.orChanged("the two kinds of rows in X's sidebar (found ${rows.size})")
    // The rows for X's pages can have a dot on their icon, the small ones below them can't.
    val (big, small) = rows.partition { "Z" in it.parameters1 }
    drawBySidebarRow(big.theOnly("big row in X's sidebar"), icon, "bigRow", BIG_BEGUN)
    drawBySidebarRow(small.theOnly("small row in X's sidebar"), icon, "smallRow", SMALL_BEGUN)
}

/** Ours in front of what [row] draws, and drawn by it: [stub] and [begun] are its two on our side. */
context(patchContext: BytecodePatchContext)
private fun drawBySidebarRow(row: Method, icon: String, stub: String, begun: String) {
    val types = row.parameters1
    // What X measures its sidebar with: the only thing besides the icon that's a class of X's own.
    val metrics = types.filter { it.startsWith("Lcom/x/") && it != icon }.theOnly("sizes of a row in X's sidebar")
    val known = setOf(STRING, icon, FUNCTION0, metrics, MODIFIER, COMPOSER)
    // The rest is what a row can have besides: nothing of it on ours.
    if (types.any { it !in known && it != "Z" && it != "I" && !it.startsWith(COMPOSABLES) }) null.orChanged("what a row in X's sidebar is given")
    if (types.size > 11) null.orChanged("how much a row in X's sidebar is given")
    // Each parameter is given: X keeps only the defaults it uses itself.
    val given = types.withIndex().joinToString("\n") { (at, type) ->
        when (type) {
            STRING -> "move-object/from16 v$at, p0"
            icon -> "move-object/from16 v$at, p1\ncheck-cast v$at, $icon"
            FUNCTION0 -> "move-object/from16 v$at, p2"
            metrics -> "move-object/from16 v$at, p3\ncheck-cast v$at, $metrics"
            MODIFIER -> "sget-object v$at, ${findEmptyModifier()}"
            COMPOSER -> "move-object/from16 v$at, p4\ncheck-cast v$at, $COMPOSER"
            else -> "const/16 v$at, 0x0"
        }
    }
    fillStub(
        SIDEBAR_ROW,
        stub,
        types.size,
        "$given\ninvoke-static/range { v0 .. v${types.size - 1} }, $row\nreturn-void",
    )

    patchContext.mutableClassDefBy(row.definingClass).methods
        .filter { it.name == row.name && it.parameters1 == types }.theOnly("row of X's sidebar").apply {
            val begin = instructions.indexOfFirst {
                it.opcode == Opcode.INVOKE_VIRTUAL && it.call?.returnType == COMPOSER && it.call?.parameterTypes?.map(CharSequence::toString) == listOf("I")
            }
            if (begin < 0) null.orChanged("the start of a row in X's sidebar")
            // Whether Compose draws the row or skips it, and the jump to where it's skipped.
            val composer = instructions[begin].call!!.definingClass
            val decision = instructions.withIndex().filter { (at, one) ->
                val call = one.call
                at > begin && one.opcode == Opcode.INVOKE_VIRTUAL && call?.definingClass == composer && call.returnType == "Z" &&
                    call.parameterTypes.map(CharSequence::toString) == listOf("I", "Z")
            }.theOnly("decision to draw a row in X's sidebar").index
            val drawn = instructions.getOrNull(decision + 1)
            val skip = instructions.getOrNull(decision + 2)
            if (drawn?.opcode != Opcode.MOVE_RESULT || skip?.opcode != Opcode.IF_EQZ ||
                (drawn as OneRegisterInstruction).registerA != (skip as OneRegisterInstruction).registerA
            ) {
                null.orChanged("the way X skips a row in its sidebar")
            }
            val draws = decision + 3
            val firstOfThem = implementation!!.registerCount - types.size
            val overwritten = instructions.take(draws).any {
                it.opcode.setsRegister() && it is OneRegisterInstruction && it.registerA >= firstOfThem
            }
            if (overwritten) null.orChanged("what a row in X's sidebar is given")

            // The composable that draws the icon is made from it, and then handed to Compose.
            val iconAt = firstOfThem + types.indexOf(icon)
            val holdIcon = instructions.filter {
                it is TwoRegisterInstruction && it.opcode.name.startsWith("move-object") && it.registerB == iconAt
            }.map { (it as TwoRegisterInstruction).registerA } + iconAt
            val made = instructions.withIndex().filter { (_, one) ->
                one is FiveRegisterInstruction && one.opcode == Opcode.INVOKE_DIRECT && one.call?.name == "<init>" &&
                    listOf(one.registerD, one.registerE, one.registerF, one.registerG).take(one.registerCount - 1).any { it in holdIcon }
            }.theOnly("picture of a row in X's sidebar")
            // Ours goes in before it, so this place mustn't move.
            if (made.index < draws) null.orChanged("where X draws the icon of a row in its sidebar")
            val making = made.value as FiveRegisterInstruction
            val held = listOf(making.registerD, making.registerE, making.registerF, making.registerG).first { it in holdIcon }
            val picture = making.registerC
            val used = instructions.drop(made.index + 1).take(3).any {
                it is FiveRegisterInstruction && it.registerD == picture &&
                    it.call?.parameterTypes?.map(CharSequence::toString) == listOf("I", FUNCTION, COMPOSER)
            }
            if (!used) null.orChanged("the way X draws the icon of a row in its sidebar")
            addInstructions(
                made.index + 1,
                """
                    invoke-static { v$picture, v$held }, $SIDEBAR_ROW->picture(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                    move-result-object v$picture
                    check-cast v$picture, $FUNCTION
                """,
            )

            // One call for each: what the row is given isn't in registers next to each other, and none is free.
            val parameter = { type: String -> "p${types.indexOf(type)}".let { "$it .. $it" } }
            addInstructions(
                draws,
                """
                    invoke-static/range { ${parameter(icon)} }, $SIDEBAR_ROW->icon(Ljava/lang/Object;)V
                    invoke-static/range { ${parameter(STRING)} }, $SIDEBAR_ROW->title(Ljava/lang/String;)V
                    invoke-static/range { ${parameter(metrics)} }, $SIDEBAR_ROW->metrics(Ljava/lang/Object;)V
                    invoke-static/range { ${parameter(COMPOSER)} }, $begun
                """,
            )
        }
}

/** The functions that have an icon of X's for what [shown] is one of. */
context(patchContext: BytecodePatchContext)
private fun findIconOf(shown: ClassDef): List<Method> {
    val kinds = allInterfaces(shown)
    val found = mutableListOf<Method>()
    patchContext.classDefForEach { classDef ->
        if (!classDef.type.startsWith("Lcom/x/main/")) return@classDefForEach
        found += classDef.methods.filter {
            it.isStatic && it.parameterTypes.size == 1 && it.parameters1[0] in kinds && it.returnType.startsWith("Lcom/x/icons/")
        }
    }
    return found
}

context(patchContext: BytecodePatchContext)
private fun allInterfaces(classDef: ClassDef): Set<String> = classDef.interfaces.map(CharSequence::toString).flatMapTo(mutableSetOf()) {
    setOf(it) + (patchContext.classDefByOrNull(it)?.let { type -> allInterfaces(type) } ?: emptySet())
}
