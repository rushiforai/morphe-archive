package io.github.forsigh.waze

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

/*
 * Waze 5.29's settings tree. A page or section is a group (`tree.g`) built from an id and a list of
 * rows; every node (`tree.f`) keeps its id and hands its view out through `k(page)`; the plain row
 * (`tree.d.i`) is the one Waze uses for a title with a subtitle; the page entry (`tree.d.o`) is a row
 * with an icon (`tree.b` from a Drawable, `tree.c.a` for none) that opens a page of its own rows;
 * `bh.d(String)` turns a raw string into Waze's text type. Checked by shape at patch time: a build
 * that moved them fails here, not on the device.
 */
private const val SETTINGS_GROUP = "Lcom/waze/settings/tree/g;"
private const val SETTINGS_NODE = "Lcom/waze/settings/tree/f;"
private const val PLAIN_ROW = "Lcom/waze/settings/tree/d/i;"
private const val PAGE = "Lcom/waze/settings/tree/d/o;"
private const val ICON = "Lcom/waze/settings/tree/d;"
private const val DRAWABLE_ICON = "Lcom/waze/settings/tree/b;"
private const val NO_ICON = "Lcom/waze/settings/tree/c;"
private const val TEXT = "Lcom/waze/ui/aa/n;"

/**
 * Classes that carry `static (String) -> n`: 5.29.0.0 `ui/x/bh.d`, 5.29.5.0 `ui/ab/b.a`. The factory
 * moved letter-for-letter in the 5.29.5.0 build; the shape is the same, so try each and take the one
 * whose method matches instead of pinning a name that a release can re-letter.
 */
private val TEXT_FACTORIES = listOf(
    "Lcom/waze/ui/t/h;",
    "Lcom/waze/ui/x/bh;",
    "Lcom/waze/ui/ab/b;",
)

/** `static (String) -> n`: a raw string as Waze's settings text. */
private fun BytecodePatchContext.textFactory(): String {
    val tried = mutableListOf<String>()
    for (type in TEXT_FACTORIES) {
        val factory = runCatching { mutableClassDefBy(type) }.getOrNull()?.methods?.firstOrNull {
            AccessFlags.STATIC.isSet(it.accessFlags) &&
                it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;") &&
                it.returnType == TEXT
        }
        if (factory != null) {
            return "$type->${factory.name}(Ljava/lang/String;)$TEXT"
        }
        tried += type
    }
    throw PatchException("settings tree: no static (String)$TEXT factory in ${tried.joinToString()}")
}

/** Writes `newRow(id, label, subtitle)` of [extension]: Waze's plain row with no icon. */
internal fun BytecodePatchContext.writeRowStub(extension: MutableClass) {
    val text = textFactory()
    val rowParameters = listOf("Ljava/lang/String;", "Ljava/lang/String;", TEXT, TEXT, ICON, "I")
    requireConstructor(PLAIN_ROW, rowParameters)
    // i(id, analytic, title, subtitle, icon, mask): mask 16 = Waze's default (no) icon.
    extension.replaceStub(
        "newRow", 7,
        """
            invoke-static {p1}, $text
            move-result-object v3
            const/4 v4, 0x0
            if-eqz p2, :plain
            invoke-static {p2}, $text
            move-result-object v4
            :plain
            new-instance v0, $PLAIN_ROW
            move-object v1, p0
            move-object v2, v1
            const/4 v5, 0x0
            const/16 v6, 0x10
            invoke-direct/range {v0 .. v6}, $PLAIN_ROW-><init>(${rowParameters.joinToString("")})V
            return-object v0
        """,
    )
}

/**
 * Writes `newPage(id, title, icon, rows)` of [extension]: an entry with an icon that opens a page of
 * its own, like Voice & sound. A null icon draws none. [analytic] is the name Waze logs it under.
 */
internal fun BytecodePatchContext.writePageStub(extension: MutableClass, analytic: String) {
    val text = textFactory()
    val pageConstructor = mutableClassDefBy(PAGE).methods.firstOrNull {
        it.name == "<init>" && it.parameterTypes.size == 6 &&
            it.parameterTypes.firstOrNull()?.toString() == "Ljava/lang/String;" &&
            it.parameterTypes.lastOrNull()?.toString() == "Ljava/util/List;"
    } ?: throw PatchException("settings tree: $PAGE has no (id, ..., rows) constructor")
    val pageType = pageConstructor.parameterTypes[4].toString()
    val pageParameters = listOf("Ljava/lang/String;", "Ljava/lang/String;", TEXT, ICON, pageType, "Ljava/util/List;")
    requireConstructor(PAGE, pageParameters)
    requireConstructor(DRAWABLE_ICON, listOf("Landroid/graphics/drawable/Drawable;"))
    mutableClassDefBy(NO_ICON).fields.firstOrNull { it.name == "a" && it.type == NO_ICON }
        ?: throw PatchException("settings tree: $NO_ICON.a (no icon) is gone")
    mutableClassDefBy(pageType).fields.firstOrNull { it.name == "a" && it.type == pageType }
        ?: throw PatchException("settings tree: $pageType.a (plain page type) is gone")
    extension.replaceStub(
        "newPage", 7,
        """
            new-instance v0, $PAGE
            move-object v1, p0
            const-string v2, "$analytic"
            invoke-static {p1}, $text
            move-result-object v3
            if-eqz p2, :no_icon
            new-instance v4, $DRAWABLE_ICON
            invoke-direct {v4, p2}, $DRAWABLE_ICON-><init>(Landroid/graphics/drawable/Drawable;)V
            goto :typed
            :no_icon
            sget-object v4, $NO_ICON->a:$NO_ICON
            :typed
            sget-object v5, $pageType->a:$pageType
            move-object v6, p3
            invoke-direct/range {v0 .. v6}, $PAGE-><init>(${pageParameters.joinToString("")})V
            return-object v0
        """,
    )
}

/** Writes `nodeId(Object)` of [extension]: a settings node's id, null for anything else. */
internal fun BytecodePatchContext.writeNodeIdStub(extension: MutableClass) {
    // A node's id: the field its constructor fills from its first parameter, read by its getter.
    val node = mutableClassDefBy(SETTINGS_NODE)
    val nodeConstructor = node.methods.firstOrNull {
        it.name == "<init>" && it.parameterTypes.firstOrNull()?.toString() == "Ljava/lang/String;" &&
            it.implementation?.instructions?.any { i -> i.opcode == Opcode.INVOKE_DIRECT } == true &&
            it.implementation?.instructions?.none { i -> i.opcode == Opcode.INVOKE_DIRECT_RANGE } == true
    } ?: throw PatchException("settings tree: $SETTINGS_NODE has no (id, ...) constructor")
    val firstParameter = nodeConstructor.implementation!!.registerCount - nodeConstructor.parameterTypes.size
    val idField = nodeConstructor.implementation!!.instructions.firstNotNullOfOrNull { instruction ->
        if (instruction.opcode != Opcode.IPUT_OBJECT) return@firstNotNullOfOrNull null
        val field = (instruction as ReferenceInstruction).reference as FieldReference
        field.takeIf { (instruction as TwoRegisterInstruction).registerA == firstParameter && it.type == "Ljava/lang/String;" }
    } ?: throw PatchException("settings tree: $SETTINGS_NODE no longer stores its id")
    val idGetter = node.methods.firstOrNull { method ->
        method.parameterTypes.isEmpty() && method.returnType == "Ljava/lang/String;" &&
            !AccessFlags.STATIC.isSet(method.accessFlags) &&
            method.implementation?.instructions?.toList()?.let { body ->
                body.size == 2 && body[0].opcode == Opcode.IGET_OBJECT &&
                    ((body[0] as ReferenceInstruction).reference as FieldReference).name == idField.name &&
                    body[1].opcode == Opcode.RETURN_OBJECT
            } == true
    } ?: throw PatchException("settings tree: no getter returns $SETTINGS_NODE.${idField.name}")
    extension.replaceStub(
        "nodeId", 1,
        """
            instance-of v0, p0, $SETTINGS_NODE
            if-eqz v0, :none
            check-cast p0, $SETTINGS_NODE
            invoke-virtual {p0}, $SETTINGS_NODE->${idGetter.name}()Ljava/lang/String;
            move-result-object v0
            return-object v0
            :none
            const/4 v0, 0x0
            return-object v0
        """,
    )
}

/**
 * Group constructor (id, type, analytic, title, icon, rows): the rows go through
 * `[extension].children(id, rows)` first, which may add entries of its own.
 */
internal fun BytecodePatchContext.hookGroupRows(extension: String) {
    val constructor = mutableClassDefBy(SETTINGS_GROUP).methods.firstOrNull {
        val types = it.parameterTypes.map(CharSequence::toString)
        it.name == "<init>" && types.size == 6 && types.first() == "Ljava/lang/String;" && types.last() == "Ljava/util/List;"
    } ?: throw PatchException("settings tree: $SETTINGS_GROUP has no (id, ..., rows) constructor")
    if (constructor.implementation!!.registerCount - 1 > 15) {
        throw PatchException("settings tree: the rows register of the group constructor is out of reach")
    }
    constructor.addInstructions(
        0,
        """
            invoke-static {p1, p6}, $extension->children(Ljava/lang/String;Ljava/util/List;)Ljava/util/List;
            move-result-object p6
        """.trimIndent(),
    )
}

/** Node view: `k(page) { return z() ? O(page) : null }`. The built view goes through `[extension].decorate()`. */
internal fun BytecodePatchContext.hookNodeView(extension: String) {
    val viewMethod = mutableClassDefBy(SETTINGS_NODE).methods.singleOrNull {
        it.returnType == "Landroid/view/View;" && it.parameterTypes.size == 1 &&
            !AccessFlags.ABSTRACT.isSet(it.accessFlags) && AccessFlags.FINAL.isSet(it.accessFlags)
    } ?: throw PatchException("settings tree: $SETTINGS_NODE has no single final view getter")
    val instructions = viewMethod.implementation!!.instructions.toList()
    val returns = instructions.indices.filter { instructions[it].opcode == Opcode.RETURN_OBJECT }
    if (returns.size != 1) throw PatchException(
        "settings tree: ${viewMethod.name}() has ${returns.size} returns, expected 1",
    )
    val viewRegister = (instructions[returns.single()] as OneRegisterInstruction).registerA
    viewMethod.addInstructions(
        returns.single(),
        "invoke-static {v$viewRegister}, $extension->decorate(Landroid/view/View;)V",
    )
}

private fun BytecodePatchContext.requireConstructor(type: String, parameters: List<String>) {
    mutableClassDefBy(type).methods.firstOrNull {
        it.name == "<init>" && it.parameterTypes.map(CharSequence::toString) == parameters
    } ?: throw PatchException("settings tree: $type no longer takes $parameters")
}
