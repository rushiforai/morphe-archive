/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.theme

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.telegram.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.telegram.misc.extension.enableStatus
import app.morphe.patches.telegram.misc.extension.freeLocalsAt
import app.morphe.patches.telegram.misc.extension.requireStatusMethod
import app.morphe.patches.telegram.misc.extension.telegramExtensionPatch
import app.morphe.patches.telegram.misc.extension.writeStub
import app.morphe.patches.telegram.misc.localcontrols.Mention
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlField
import app.morphe.patches.telegram.misc.localcontrols.controlHook
import app.morphe.patches.telegram.misc.localcontrols.controlShape
import app.morphe.patches.telegram.misc.localcontrols.controlSingle
import app.morphe.patches.telegram.misc.localcontrols.controlString
import app.morphe.patches.telegram.misc.localcontrols.forEachClassMentioning
import app.morphe.patches.telegram.misc.localcontrols.requireReachable
import app.morphe.patches.telegram.misc.settings.settingsPatch
import app.morphe.util.ControlFlow
import app.morphe.util.call
import app.morphe.util.namedRegisters
import app.morphe.util.names.addInstructions
import app.morphe.util.names.addInstructionsWithLabels
import app.morphe.util.names.origType
import app.morphe.util.names.tgMutableClassDefBy
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

internal const val DYNAMIC_COLORS = "$EXTENSION_PACKAGE/misc/DynamicColors;"
private const val SPARSE_ARRAY = "Landroid/util/SparseArray;"
private const val STRING = "Ljava/lang/String;"
private const val WHAT = "Dynamic colors"

/** The four greens Telegram draws the classic chat background from. */
internal val CLASSIC_WALLPAPER = listOf(0xFFDBDDBB, 0xFF6BA587, 0xFFD5D88D, 0xFF88B884).map { it.toInt() }

@Suppress("unused")
val dynamicColorsPatch = bytecodePatch(
    name = "Dynamic colors",
    description = "Gives Telegram's built-in themes the colors your phone takes from its wallpaper, on Android 12 and up. " +
        "Text stays as easy to read as before, and themes you installed keep their own colors. Starts off. Turn it on in " +
        "HushTelegram settings > Look and feel, then restart Telegram.",
    default = true,
) {
    category("Theme")
    dependsOn(settingsPatch, telegramExtensionPatch)
    // Plus Messenger has themes of its own in the phone's colors.
    compatibleWith(*AppCompatibilities.telegramOnly())
    execute {
        val site = resolveDynamicColors()
        // Everything is built on copies first, so a refusal leaves the app untouched.
        site.rehearse()
        site.writeStubs(this, install = false)
        site.writeStubs(this, install = true)
        site.insert()
        enableStatus("dynamicColors")
    }
}

/** Where Telegram finishes its colors, where it looks one up, and where it makes the classic chat background. */
internal class DynamicColorsSite(
    val refresh: MutableMethod,
    /** The instruction that puts the finished set to use, and the register holding the set. */
    val publish: Int,
    val set: Int,
    /** The theme in use, and its built-in asset's name, null for a theme file. */
    val theme: FieldReference,
    val asset: FieldReference,
    val lookup: MutableMethod,
    val wallpaper: MutableMethod,
    /** The call that takes the four greens, and the registers they're in. */
    val drawn: Int,
    val greens: List<Int>,
    val names: Method,
) {
    fun rehearse() = insert(copy(refresh), copy(lookup), copy(wallpaper))

    private fun copy(method: MutableMethod) = MutableMethod(ImmutableMethod.of(method))

    fun insert(refreshTarget: MutableMethod = refresh, lookupTarget: MutableMethod = lookup, wallpaperTarget: MutableMethod = wallpaper) {
        val name = refreshTarget.freeLocalsAt(WHAT, publish, 1).single()
        refreshTarget.addInstructions(publish, """
            sget-object v$name, $theme
            iget-object v$name, v$name, $asset
            invoke-static {v$set, v$name}, $DYNAMIC_COLORS->recolor($SPARSE_INT_ARRAY$STRING)V
        """)

        val answer = lookupTarget.freeLocalsAt(WHAT, 0, 1).single()
        lookupTarget.addInstructionsWithLabels(0, """
            invoke-static {p0, p1}, $DYNAMIC_COLORS->color(${SPARSE_INT_ARRAY}I)I
            move-result v$answer
            if-eqz v$answer, :telegram
            return v$answer
        """, ExternalLabel("telegram", lookupTarget.getInstruction(0)))

        wallpaperTarget.addInstructions(drawn, greens.joinToString("\n") { """
            invoke-static {v$it}, $DYNAMIC_COLORS->wallpaper(I)I
            move-result v$it
        """ })
    }

    fun writeStubs(context: BytecodePatchContext, install: Boolean) = with(context) {
        writeStub(DYNAMIC_COLORS, "colorNames", 1, """
            invoke-static {}, ${names.reference()}
            move-result-object v0
            return-object v0
        """, install)
        writeStub(DYNAMIC_COLORS, "telegramColor", 3, """
            const/4 v0, 0x0
            invoke-static {p0, p1, v0}, ${lookup.reference()}
            move-result v0
            return v0
        """, install)
        // Colors and the chat background both, since the classic one is made from the greens above.
        writeStub(DYNAMIC_COLORS, "refresh", 1, """
            const/4 v0, 0x0
            invoke-static {v0, v0}, ${refresh.reference()}
            return-void
        """, install)
    }
}

private fun Method.reference() = "$definingClass->$name(${parameterTypes.joinToString("")})$returnType"

/**
 * Finds every target, or throws naming the first one missing, before anything is changed.
 *
 * Telegram numbers its color keys at start-up, and one static method makes the list from number to
 * name. It reads each number from the theme class, which is where the rest is:
 *
 * refreshThemeColors(background, messages), the (ZZ)V that copies the theme's own colors, applies the
 * accent and puts the copy to use. getColor's lookup of a key in a set. The classic chat background, the
 * (II) builder that hands four greens to a drawable. And the theme file reader's caller, which hands the
 * reader the asset's name from the theme it's applying.
 */
internal fun BytecodePatchContext.resolveDynamicColors(): DynamicColorsSite {
    requireStatusMethod("dynamicColors")
    controlHook(DYNAMIC_COLORS, "recolor", listOf(SPARSE_INT_ARRAY, STRING), "V")
    controlHook(DYNAMIC_COLORS, "color", listOf(SPARSE_INT_ARRAY, "I"), "I")
    controlHook(DYNAMIC_COLORS, "wallpaper", listOf("I"), "I")
    controlHook(DYNAMIC_COLORS, "colorNames", emptyList(), SPARSE_ARRAY)
    controlHook(DYNAMIC_COLORS, "telegramColor", listOf(SPARSE_INT_ARRAY, "I"), "I")
    controlHook(DYNAMIC_COLORS, "refresh", emptyList(), "V")

    val lists = mutableListOf<Method>()
    forEachClassMentioning(Mention.string("wallpaperFileOffset") and Mention.string("featuredStickers_addButton")) { cls ->
        if (cls.origType.startsWith("Lapp/hushtelegram/")) return@forEachClassMentioning
        lists += cls.methods.filter { method ->
            AccessFlags.STATIC.isSet(method.accessFlags) && method.parameterTypes.isEmpty() && method.returnType == SPARSE_ARRAY &&
                method.controlBody().mapNotNull { it.controlString() }.containsAll(listOf("wallpaperFileOffset", "featuredStickers_addButton", "chat_outBubble"))
        }
    }
    val names = lists.controlSingle("theme color list")
    requireReachable(names.reference(), static = true)
    val owner = names.controlBody().filter { it.opcode == Opcode.SGET }.mapNotNull { it.controlField()?.definingClass }.distinct()
        .controlSingle("theme class")
    val theme = tgMutableClassDefBy(owner)

    fun static(method: Method, result: String, vararg parameters: String) = AccessFlags.STATIC.isSet(method.accessFlags) &&
        method.returnType == result && method.parameterTypes.map { it.toString() } == parameters.toList()

    val lookup = theme.methods.filter { static(it, "I", SPARSE_INT_ARRAY, "I", "[Z") }.controlSingle("theme color lookup")
    requireReachable(lookup.reference(), static = true)
    controlShape(ControlFlow.of(lookup).normal.none { 0 in it }, "something jumps back to the start of the theme color lookup")

    // The refresh puts a copy of the theme's own set to use: the copy's register goes into another set field, once.
    val refreshes = theme.methods.filter { static(it, "V", "Z", "Z") }.mapNotNull { method ->
        val body = method.controlBody()
        val clone = body.indices.filter { body[it].call()?.let { c -> c.name == "clone" && c.definingClass == SPARSE_INT_ARRAY } == true }.singleOrNull()
            ?: return@mapNotNull null
        val copy = body.getOrNull(clone + 1)?.takeIf { it.opcode == Opcode.MOVE_RESULT_OBJECT }?.namedRegisters()?.single() ?: return@mapNotNull null
        val puts = body.indices.filter { body[it].opcode == Opcode.SPUT_OBJECT && body[it].controlField()?.type == SPARSE_INT_ARRAY }
        val put = puts.singleOrNull()?.takeIf { it > clone && body[it].namedRegisters() == listOf(copy) } ?: return@mapNotNull null
        Triple(method, clone to copy, put)
    }
    val (refresh, copied, publish) = refreshes.controlSingle("theme color refresh")
    val (clone, set) = copied
    requireReachable(refresh.reference(), static = true)
    val body = refresh.controlBody()
    controlShape((clone + 2 until publish).none { body[it].opcode.setsRegister() && (body[it] as? OneRegisterInstruction)?.registerA == set },
        "the theme color refresh no longer keeps its copy")
    val flow = ControlFlow.of(refresh)
    controlShape(set < 16 && flow.normal.withIndex().none { (at, next) -> at != publish - 1 && publish in next } && flow.exceptional.none { publish in it },
        "something jumps to where the theme color refresh puts its copy to use")

    // The theme it works for: the one other object it reads from the theme class before that.
    val current = (clone until publish).filter { body[it].opcode == Opcode.SGET_OBJECT }.mapNotNull { body[it].controlField() }
        .filter { it.type != SPARSE_INT_ARRAY && it.definingClass == theme.type }.distinctBy { it.toString() }.controlSingle("theme in use")
    // Every path to the hook has already called a method on that theme, so it isn't null there.
    val called = (clone until publish).firstOrNull { body[it].call()?.definingClass == current.type }
    controlShape(called != null && (0 until called).all { flow.normal[it].size <= 1 }, "the theme color refresh no longer starts from the theme in use")

    // Its asset's name, from where the theme file reader is handed it.
    val readers = theme.methods.filter { AccessFlags.STATIC.isSet(it.accessFlags) && it.returnType == SPARSE_INT_ARRAY && takesThemeFile(it) }
    val reader = readers.controlSingle("theme file reader").reference()
    val asset = theme.methods.flatMap { method ->
        val code = method.controlBody()
        code.indices.mapNotNull { i ->
            val name = code[i].takeIf { it.call()?.toString() == reader }?.namedRegisters()?.get(1) ?: return@mapNotNull null
            val written = (i - 1 downTo maxOf(0, i - 3)).firstOrNull { code[it].opcode.setsRegister() && (code[it] as? OneRegisterInstruction)?.registerA == name }
            written?.let { code[it].takeIf { read -> read.opcode == Opcode.IGET_OBJECT }?.controlField() }
        }
    }.filter { it.definingClass == current.type && it.type == STRING }.distinctBy { it.toString() }.controlSingle("built-in theme's asset name")

    // The classic chat background: four greens, then the call that takes them.
    val wallpaper = theme.methods.filter { method ->
        AccessFlags.STATIC.isSet(method.accessFlags) && method.parameterTypes.map { it.toString() } == listOf("I", "I") && method.returnType.startsWith("L") &&
            method.controlBody().mapNotNull { (it as? WideLiteralInstruction)?.wideLiteral?.toInt() }.containsAll(CLASSIC_WALLPAPER)
    }.controlSingle("classic chat background")
    val made = wallpaper.controlBody()
    val drawn = made.indices.filter { made[it].call()?.let { c -> c.name == "<init>" && c.parameterTypes.map { p -> p.toString() } == listOf("Z", "I", "I", "I", "I") } == true }
        .controlSingle("classic chat background's colors")
    val greens = made[drawn].namedRegisters().takeLast(4)
    val set4 = greens.map { green -> (made.take(drawn).lastOrNull { it.opcode.setsRegister() && (it as? OneRegisterInstruction)?.registerA == green } as? WideLiteralInstruction)?.wideLiteral?.toInt() }
    controlShape(set4 == CLASSIC_WALLPAPER && greens.distinct().size == 4 && greens.all { it < 16 } &&
        ControlFlow.of(wallpaper).let { f -> (0 until drawn).all { f.normal[it] == listOf(it + 1) } },
        "the classic chat background no longer starts from its four greens")

    return DynamicColorsSite(refresh, publish, set, current, asset, lookup, wallpaper, drawn, greens, names)
}
