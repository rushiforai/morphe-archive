/*
 * Copyright 2026 Nyandex contributors.
 *
 * Nyandex: Yandex patches for Morphe Patcher.
 * Licensed under the GNU General Public License v3.0; see LICENSE and NOTICE.
 */

package app.nyandex.patches.yandexkeyboard.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import app.nyandex.patches.yandexmusic.util.instructionsList
import app.nyandex.patches.yandexmusic.util.methodReference
import app.nyandex.patches.yandexmusic.util.parameterRegisterCount
import app.nyandex.patches.yandexmusic.util.stringValue
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import java.util.logging.Logger

private val logger = Logger.getLogger("YandexKeyboardSettings")

private const val DISABLED_SETTINGS = "Lapp/nyandex/extension/yandexkeyboard/settings/DisabledSettings;"
private const val CALLBACK = "Lapp/nyandex/extension/yandexkeyboard/settings/DisabledSettings\$Callback;"
private const val STRING = "Ljava/lang/String;"
private const val FADE_METHOD = "nyandexFadeIfDisabled"

/** Alpha of disabled rows, as the keyboard's own disabled search results (0.48). */
private const val DISABLED_ALPHA_BITS = "0x3ef5c28f"

private val disabledTitles = linkedSetOf<String>()
private val blockedRoutes = linkedSetOf<String>()

/**
 * Settings of a feature a patch switched off: rows whose title is one of [titles] (string resource
 * names) are drawn faded without their description and only show a toast when tapped; the screens
 * of [routes] do not open. Call from the `execute` of a patch that `dependsOn(keyboardSettingsPatch)`.
 */
internal fun disableSettings(titles: Set<String> = emptySet(), routes: Set<String> = emptySet()) {
    disabledTitles += titles
    blockedRoutes += routes
}

internal val keyboardSettingsPatch = patch {
    extendWith("extensions/keyboard-settings.mpe")

    execute {
        disabledTitles.clear()
        blockedRoutes.clear()
    }

    finalize {
        if (disabledTitles.isEmpty() && blockedRoutes.isEmpty()) return@finalize

        fillNames("titleNames", disabledTitles)
        fillNames("routeNames", blockedRoutes)

        val switchRow = findSwitchRow()
        val navigationRow = findNavigationRow()
        val alpha = findAlphaModifier()

        // The toast callback serves as the switch callback (`invoke(Object)`) and the click callback (`invoke()`).
        val switchCallback = switchRow.parameterTypes[3].toString()
        val clickCallback = navigationRow.parameterTypes[4].toString()
        mutableClassDefBy(CALLBACK).interfaces.apply {
            if (switchCallback !in this) add(switchCallback)
            if (clickCallback !in this) add(clickCallback)
            val listCallback = findListRow().parameterTypes[3].toString()
            if (listCallback !in this) add(listCallback)
        }

        // Switch row (title, summary, checked, onChange, modifier, composer, changed, default).
        hookRow(switchRow, title = 0, summary = 1, callback = 3, callbackType = switchCallback, modifier = 4, alpha = alpha)
        // Navigation / action row (icon, color, color, title, onClick, modifier, summary, ...): wide colors
        // take two registers each.
        hookRow(navigationRow, title = 5, summary = 8, callback = 6, callbackType = clickCallback, modifier = 7, alpha = alpha)

        hookListRow(findListRow(), alpha)
        if (blockedRoutes.isNotEmpty()) hookNavigation()

        logger.info("Disabled settings: titles $disabledTitles, routes $blockedRoutes")
    }
}

private fun fillNames(methodName: String, names: Set<String>) {
    val method = mutableClassDefBy(DISABLED_SETTINGS).methods.single { it.name == methodName }
    val index = method.instructionsList().indexOfFirst { it.stringValue() == "" }
    if (index < 0) throw PatchException("DisabledSettings.$methodName has no placeholder")
    val register = (method.implementation!!.instructions.elementAt(index) as OneRegisterInstruction).registerA
    method.replaceInstruction(index, "const-string/jumbo v$register, \"${names.joinToString(",")}\"")
}

/**
 * At the entry of a row composable: when the title belongs to a disabled feature, drop the summary,
 * replace the callback with the toast callback and fade the modifier. The parameters are addressed
 * as `pN` (register slots), the locals v0 and v1 are free at the entry.
 */
private fun hookRow(
    method: Method,
    title: Int,
    summary: Int,
    callback: Int,
    callbackType: String,
    modifier: Int,
    alpha: Method,
) {
    val owner = mutableClassDefBy(method.definingClass)
    val mutable = owner.methods.single { it.name == method.name && it.parameterTypes == method.parameterTypes }
    requireLocals(mutable, 2)
    // The modifier is the first parameter after the callback (register slots differ from indices: longs take two).
    val modifierType = method.parameterTypes[method.parameterTypes.indexOfFirst { it.toString() == callbackType } + 1].toString()

    ensureFade(owner, modifierType, alpha)

    // The rows build their own root modifier (`fillMaxWidth(...)` of the parameter or of the empty
    // modifier) first; it is faded right there. No labels: inserted before the entry block below.
    val instructions = mutable.instructionsList()
    val rootIndex = instructions.indexOfFirst { insn ->
        insn.opcode == Opcode.INVOKE_STATIC && insn.methodReference()?.let {
            it.returnType == modifierType && it.parameterTypes.map(Any::toString) == listOf(modifierType)
        } == true && instructions.getOrNull(instructions.indexOf(insn) + 1)?.opcode == Opcode.MOVE_RESULT_OBJECT
    }
    if (rootIndex < 0) throw PatchException("Root modifier of ${method.definingClass}->${method.name} was not found")
    val result = (instructions[rootIndex + 1] as OneRegisterInstruction).registerA
    mutable.addInstructions(
        rootIndex + 2,
        """
            invoke-static/range {v$result .. v$result}, ${owner.type}->$FADE_METHOD($modifierType)$modifierType
            move-result-object v$result
        """,
    )

    // Entry: remember whether the row is disabled; if so drop the summary and swap the callback.
    mutable.addInstructions(
        0,
        """
            move-object/from16 v0, p$title
            invoke-static {v0}, $DISABLED_SETTINGS->isDisabledTitle($STRING)Z
            move-result v0
            sput-boolean v0, $DISABLED_SETTINGS->lastDisabled:Z
            if-eqz v0, :keep
            const/4 v0, 0x0
            move-object/from16 p$summary, v0
            invoke-static {}, $DISABLED_SETTINGS->callback()Ljava/lang/Object;
            move-result-object v0
            check-cast v0, $callbackType
            move-object/from16 p$callback, v0
            :keep
            nop
        """,
    )
}

/** A static helper on [owner]: fades the modifier when the row being composed is disabled. */
private fun ensureFade(owner: app.morphe.patcher.util.proxy.mutableTypes.MutableClass, modifierType: String, alpha: Method) {
    if (owner.methods.any { it.name == FADE_METHOD }) return
    val fade = ImmutableMethod(
        owner.type,
        FADE_METHOD,
        listOf(ImmutableMethodParameter(modifierType, null, null)),
        modifierType,
        AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
        null,
        null,
        MutableMethodImplementation(2),
    ).toMutable()
    // p0 is v1.
    fade.addInstructions(
        0,
        """
            sget-boolean v0, $DISABLED_SETTINGS->lastDisabled:Z
            if-eqz v0, :plain
            const v0, $DISABLED_ALPHA_BITS
            invoke-static {p0, v0}, ${alpha.definingClass}->${alpha.name}(${alpha.parameterTypes[0]}F)${alpha.returnType}
            move-result-object p0
            :plain
            return-object p0
        """,
    )
    owner.methods.add(fade)
}

/**
 * List row with a choice dialog: `(title, options, selected, onSelect, modifier, showValue, summary,
 * composer, changed, default)`. Disabled: the selected value is hidden, choosing an option only shows
 * the toast, and the modifier it passes on to the inner row is faded.
 */
private fun hookListRow(method: Method, alpha: Method) {
    val owner = mutableClassDefBy(method.definingClass)
    val mutable = owner.methods.single { it.name == method.name && it.parameterTypes == method.parameterTypes }
    requireLocals(mutable, 2)
    val callbackType = method.parameterTypes[3].toString()
    val modifierType = method.parameterTypes[4].toString()
    ensureFade(owner, modifierType, alpha)

    // The inner row call: `h(title, options, selected, onSelect, modifier, ...)`, a range invoke.
    val instructions = mutable.instructionsList()
    val innerIndex = instructions.indexOfFirst { insn ->
        insn.opcode == Opcode.INVOKE_STATIC_RANGE && insn.methodReference()?.let {
            it.definingClass == owner.type && it.parameterTypes.size > 4 &&
                it.parameterTypes[0].toString() == STRING && it.parameterTypes[4].toString() == modifierType
        } == true
    }
    if (innerIndex < 0) throw PatchException("Inner list row call was not found")
    val range = instructions[innerIndex] as com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
    val modifierRegister = range.startRegister + 4
    mutable.addInstructions(
        innerIndex,
        """
            invoke-static/range {v$modifierRegister .. v$modifierRegister}, ${owner.type}->$FADE_METHOD($modifierType)$modifierType
            move-result-object v$modifierRegister
        """,
    )

    mutable.addInstructions(
        0,
        """
            move-object/from16 v0, p0
            invoke-static {v0}, $DISABLED_SETTINGS->isDisabledTitle($STRING)Z
            move-result v0
            sput-boolean v0, $DISABLED_SETTINGS->lastDisabled:Z
            if-eqz v0, :keep
            const/4 v0, 0x0
            move/from16 p5, v0
            move/from16 v1, p9
            and-int/lit16 v1, v1, -0x21
            move/from16 p9, v1
            invoke-static {}, $DISABLED_SETTINGS->callback()Ljava/lang/Object;
            move-result-object v0
            check-cast v0, $callbackType
            move-object/from16 p3, v0
            :keep
            nop
        """,
    )
}

private fun findListRow(): Method = uniqueStatic("list row") { m ->
    m.parameterTypes.map(Any::toString).let {
        it.size == 10 && it[0] == STRING && it[1] == "Ljava/util/List;" && it[2] == "I" && it[5] == "Z" &&
            it[6] == STRING && it[8] == "I" && it[9] == "I"
    }
}

/** `y99.i(controller, route, options, flags)`: the navigation helper; blocked routes only toast. */
private fun hookNavigation() {
    var navigation: Method? = null
    classDefForEach { classDef ->
        if (classDef.methods.none { m -> m.instructionsList().any { it.stringValue() == "android-app://androidx.navigation/" } }) {
            return@classDefForEach
        }
        classDef.methods.firstOrNull { m ->
            AccessFlags.STATIC.isSet(m.accessFlags) && m.returnType == "V" &&
                m.parameterTypes.map(Any::toString).let {
                    it.size == 4 && it[0] == classDef.type && it[1] == STRING && it[3] == "I"
                }
        }?.let { navigation = it }
    }
    val method = navigation ?: throw PatchException("Navigation helper was not found")
    val mutable = mutableClassDefBy(method.definingClass).methods.single { it.name == method.name && it.parameterTypes == method.parameterTypes }
    requireLocals(mutable, 1)
    mutable.addInstructions(
        0,
        """
            move-object/from16 v0, p1
            invoke-static {v0}, $DISABLED_SETTINGS->isBlockedRoute($STRING)Z
            move-result v0
            if-eqz v0, :go
            invoke-static {}, $DISABLED_SETTINGS->toast()V
            return-void
            :go
            nop
        """,
    )
}

private fun requireLocals(method: MutableMethod, count: Int) {
    val implementation = method.implementation ?: throw PatchException("${method.name} has no code")
    if (implementation.registerCount - method.parameterRegisterCount() < count) {
        throw PatchException("${method.definingClass}->${method.name} has too few registers")
    }
}

/** `(String title, String summary, boolean checked, onChange, modifier, composer, int, int)V`, static. */
private fun findSwitchRow(): Method = uniqueStatic("switch row") { m ->
    m.parameterTypes.map(Any::toString).let {
        it.size == 8 && it[0] == STRING && it[1] == STRING && it[2] == "Z" && it[6] == "I" && it[7] == "I" &&
            it[3].startsWith("L") && it[4].startsWith("L") && it[5].startsWith("L") && !it[3].startsWith("Ljava")
    }
}

/** `(icon, long, long, String title, onClick, modifier, String summary, Float, onLongClick, composer, int, int)V`. */
private fun findNavigationRow(): Method = uniqueStatic("navigation row") { m ->
    m.parameterTypes.map(Any::toString).let {
        it.size == 12 && it[1] == "J" && it[2] == "J" && it[3] == STRING && it[6] == STRING &&
            it[7] == "Ljava/lang/Float;" && it[10] == "I" && it[11] == "I"
    }
}

/** `(modifier, float)modifier`: returns the modifier itself for 1.0, else a graphics layer with that alpha. */
private fun findAlphaModifier(): Method = uniqueStatic("alpha modifier") { m ->
    val types = m.parameterTypes.map(Any::toString)
    types.size == 2 && types[1] == "F" && types[0] == m.returnType && !m.returnType.startsWith("Ljava") &&
        m.instructionsList().let { list ->
            list.firstOrNull()?.let { it.opcode == Opcode.CONST_HIGH16 && (it as? NarrowLiteralInstruction)?.narrowLiteral == 0x3f800000 } == true &&
                list.any { insn ->
                    insn.opcode == Opcode.INVOKE_STATIC_RANGE && insn.methodReference()?.parameterTypes?.map(Any::toString) ==
                        listOf(types[0], "F", "F", "F", "F", "F", insn.methodReference()!!.parameterTypes[6].toString(), "I")
                }
        }
}

private fun uniqueStatic(what: String, predicate: (Method) -> Boolean): Method {
    val found = mutableListOf<Method>()
    classDefForEach { classDef: ClassDef ->
        classDef.methods.filterTo(found) { AccessFlags.STATIC.isSet(it.accessFlags) && it.returnType.let { r -> r == "V" || r.startsWith("L") } && predicate(it) }
    }
    return found.singleOrNull() ?: throw PatchException("Expected one $what, found ${found.size}")
}
