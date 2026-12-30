package app.template.patches.smartlauncher.lock

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.template.patches.shared.addInstructionsAtControlFlowLabelChecked
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.addInstructionsWithLabelsChecked
import app.template.patches.shared.hevalcontrols.HevalFeature
import app.template.patches.shared.hevalcontrols.HevalGroup
import app.template.patches.shared.hevalcontrols.featurePatch
import app.template.patches.shared.requireNoBranchTargetAt
import app.template.patches.smartlauncher.controls.SmartLauncherControlsCategory
import app.template.patches.smartlauncher.controls.fieldRef
import app.template.patches.smartlauncher.controls.loads
import app.template.patches.smartlauncher.controls.methodRef
import app.template.patches.smartlauncher.controls.smali
import app.template.patches.smartlauncher.controls.smartLauncherControls
import app.template.patches.smartlauncher.controls.typeRef
import app.template.patches.smartlauncher.misc.SettingsRegistryFingerprint
import app.template.patches.smartlauncher.misc.argumentRegisters
import app.template.patches.smartlauncher.misc.settingConstructor
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val NAME = "App menu while locked"
private const val LOCKED_MENU = "Lapp/template/extension/smartlauncher/LockedMenu;"
private const val LIST = "Ljava/util/List;"

/** The app's lock setting: true while home screen editing is locked. The extension's HomeLock writes the same key. */
internal const val LOCK_SETTING = "PreventChanges"

/** The menu rows a locked home screen may show: they change nothing on the home screen or in the drawer. */
internal val LOCKED_MENU_ROWS = listOf("appdetails", "share", "rate_on_play_store", "uninstall")

internal val APP_MENU_WHILE_LOCKED = HevalFeature(
    id = "smartlauncher.menu_while_locked",
    name = NAME,
    description = "Opens an app's menu with a long press while home screen editing is locked.",
    category = SmartLauncherControlsCategory.HOME_LOCK,
    default = false,
    icon = "lock",
    group = HevalGroup.NAVIGATION,
    keywords = "long press app info uninstall shortcuts edit",
)

private fun fail(message: String): Nothing = throw PatchException("$NAME: $message")

private fun Instruction.reads(field: FieldReference) =
    fieldRef()?.let { it.definingClass == field.definingClass && it.name == field.name && it.type == field.type } == true

private fun Instruction.writes(register: Int) = opcode.setsRegister() && this is OneRegisterInstruction &&
    (registerA == register || (opcode.setsWideRegister() && registerA + 1 == register))

/** The static field that holds the lock setting, set right after its constructor in the settings registry. */
private fun lockField(registry: MutableMethod): FieldReference {
    val stored = registry.instructions.toList().getOrNull(registry.settingConstructor(LOCK_SETTING, "Z", NAME) + 1)
    return stored?.takeIf { it.opcode == Opcode.SPUT_OBJECT }?.fieldRef()
        ?: fail("the \"$LOCK_SETTING\" setting is not stored in a static field right after its constructor")
}

/**
 * The gates in [code], as the index of `if-eqz <locked>, <open the menu>`: the lock setting is read and unboxed, and when it
 * is on, the shortcuts (Android 7.1 and later, hence SDK_INT) and notifications of the app decide between menu and lock sheet.
 */
private fun menuGates(code: List<Instruction>, lock: FieldReference): List<Int> = code.indices.filter { read ->
    code[read].opcode == Opcode.SGET_OBJECT && code[read].reads(lock)
}.mapNotNull { read ->
    (read + 1..minOf(code.size - 3, read + 6)).firstOrNull { code[it].methodRef()?.name == "booleanValue" }?.let { it + 2 }
}.filter { gate ->
    code[gate - 1].opcode == Opcode.MOVE_RESULT && code[gate].opcode == Opcode.IF_EQZ &&
        (code[gate] as OneRegisterInstruction).registerA == (code[gate - 1] as OneRegisterInstruction).registerA &&
        code[gate + 1].opcode == Opcode.SGET && code[gate + 1].fieldRef()?.name == "SDK_INT"
}

private class Gate(val method: MutableMethod, val index: Int) {
    val code = method.instructions.toList()
    val locked = (code[index] as OneRegisterInstruction).registerA
}

private fun BytecodePatchContext.mutable(owner: String, method: Method): MutableMethod =
    mutableClassDefBy(owner).methods.single {
        it.name == method.name && it.returnType == method.returnType &&
            it.parameterTypes.map(CharSequence::toString) == method.parameterTypes.map(CharSequence::toString)
    }

/** The class of a drawer item that is an app: the first type the drawer menu builder tests, before it adds the app rows. */
private fun BytecodePatchContext.drawerAppType(): String {
    val rows = LOCKED_MENU_ROWS.map { resourceId(ResourceType.STRING, it).toInt() }
    val builders = mutableListOf<Method>()
    classDefForEach { classDef ->
        classDef.methods.forEach { method ->
            val code = method.implementation?.instructions
            if (method.returnType == "V" && code != null && rows.all { row -> code.any { it.loads(row) } }) builders += method
        }
    }
    val builder = builders.singleOrNull() ?: fail("expected one drawer menu builder, found ${builders.map { it.smali }}")
    val code = builder.implementation!!.instructions.toList()
    val test = code.indexOfFirst { it.opcode == Opcode.INSTANCE_OF }
    val next = (test + 1 until code.size).firstOrNull { code[it].opcode == Opcode.INSTANCE_OF } ?: code.size
    if (test < 0 || code.getOrNull(test + 1)?.opcode != Opcode.IF_EQZ || code.subList(test, next).none { it.loads(rows[0]) }) {
        fail("the first type test of ${builder.smali} does not guard the app rows")
    }
    return code[test].typeRef()!!
}

/** The register of the drawer handler's item: the parameter whose type is [itemType], the app item's base class. */
private fun drawerItemRegister(gate: Gate, itemType: String): Int {
    val parameters = gate.method.parameterTypes.map(CharSequence::toString)
    if (!AccessFlags.STATIC.isSet(gate.method.accessFlags) || parameters.count { it == itemType } != 1 || parameters.any { it == "J" || it == "D" }) {
        fail("${gate.method.smali} does not take one $itemType")
    }
    val register = gate.method.implementation!!.registerCount - parameters.size + parameters.indexOf(itemType)
    if (gate.code.take(gate.index).any { it.writes(register) }) fail("the drawer item is overwritten before the lock is read")
    return register
}

/** The home handler's item, with the method that returns its action and the action's field that says what it opens. */
private class HomeItem(val register: Int, val action: MethodReference, val data: FieldReference)

/** Found by `item.action().data instanceof <app action>`, a few lines above the gate. */
private fun homeItem(gate: Gate, appAction: String): HomeItem {
    val code = gate.code
    val test = (gate.index - 1 downTo 3).firstOrNull { code[it].opcode == Opcode.INSTANCE_OF && code[it].typeRef() == appAction }
        ?: fail("the home handler does not test for $appAction before it reads the lock")
    val action = code[test - 3].methodRef()
    val read = code[test - 1]
    val data = read.fieldRef()
    if (code[test - 3].opcode != Opcode.INVOKE_VIRTUAL || action == null || action.parameterTypes.isNotEmpty() ||
        read.opcode != Opcode.IGET_OBJECT || data == null || data.definingClass != action.returnType ||
        (code[test] as TwoRegisterInstruction).registerB != (read as TwoRegisterInstruction).registerA
    ) {
        fail("the home handler no longer reads the item's action before its $appAction test")
    }
    val register = code[test - 3].argumentRegisters().single()
    if (code.subList(test - 3, gate.index).any { it.writes(register) }) fail("the home item is overwritten before the lock is read")
    return HomeItem(register, action, data)
}

/** The menu's two list setters: `rows = unlocked ? rows : emptyList()`, with `unlocked` filled from [lock]. */
private fun BytecodePatchContext.menuListSetters(lock: FieldReference): List<MutableMethod> {
    val menu = AppMenuFingerprint.classDef
    val setters = mutableClassDefBy(menu.type).methods.filter { method ->
        val code = method.implementation?.instructions?.toList().orEmpty()
        method.returnType == "V" && method.parameterTypes.map(CharSequence::toString) == listOf(LIST) && code.size > 5 &&
            code[0].opcode == Opcode.IGET_BOOLEAN && code[0].fieldRef()?.definingClass == menu.type &&
            code[1].opcode == Opcode.IF_EQZ && code[2].opcode == Opcode.GOTO && code[3].opcode == Opcode.SGET_OBJECT
    }
    if (setters.size != 2) fail("expected two list setters that ask the lock in ${menu.type}, found ${setters.size}")
    val unlocked = setters.map { it.getInstruction<Instruction>(0).fieldRef()!!.name }.distinct().singleOrNull()
        ?: fail("the list setters read different fields")
    val menuCode = AppMenuFingerprint.method.instructions.toList()
    val unlockedStore = menuCode.indexOfFirst { it.opcode == Opcode.IPUT_BOOLEAN && it.fieldRef()?.name == unlocked }
    if (unlockedStore < 9 || menuCode.subList(unlockedStore - 9, unlockedStore).none { it.reads(lock) }) {
        fail("the menu does not fill $unlocked from the lock")
    }
    for (setter in setters) {
        val code = setter.instructions.toList()
        val list = setter.implementation!!.registerCount - 1
        val flag = (code[0] as OneRegisterInstruction).registerA
        val usesFlag = code.drop(4).any { it.writes(flag) || flag in it.argumentRegisters() || (it as? TwoRegisterInstruction)?.registerB == flag }
        if ((code[3] as OneRegisterInstruction).registerA != list || flag == list || list > 15 || usesFlag) {
            fail("${setter.smali} no longer swaps its list for an empty one")
        }
    }
    return setters
}

/** The field of a menu row's label: the second int that its toString joins, after "icon". */
private fun entryLabel(entry: String, describe: List<Instruction>): FieldReference {
    val join = describe.firstOrNull { it.opcode == Opcode.INVOKE_STATIC && it.methodRef()?.parameterTypes?.take(2)?.map(CharSequence::toString) == listOf("I", "I") }
        ?: fail("$entry.toString no longer joins two ints")
    val register = join.argumentRegisters()[1]
    return describe.firstOrNull { it.opcode == Opcode.IGET && (it as OneRegisterInstruction).registerA == register }?.fieldRef()
        ?.takeIf { it.definingClass == entry } ?: fail("$entry.toString does not read its label")
}

/** One of the extension's placeholders, with a free local register to work in. */
private fun BytecodePatchContext.placeholder(name: String): MutableMethod {
    val method = mutableClassDefBy(LOCKED_MENU).methods.singleOrNull {
        it.name == name && it.parameterTypes.size == 1 && AccessFlags.STATIC.isSet(it.accessFlags)
    } ?: fail("the extension has no $name")
    if ((method.implementation?.registerCount ?: 0) < 2) fail("$name has no free local register")
    return method
}

/**
 * Lets a long press open an app's menu while home screen editing is locked. Stock shows the lock sheet instead, or the
 * app's shortcuts alone when it has some.
 *
 * Two handlers decide that, one for home, dock and folder icons and one for the drawer (and the search results); both read
 * the lock and skip the sheet when it is off. The extension answers that question for apps only. The menu then drops its own
 * rows because it read the lock too; the extension hands back the ones in [LOCKED_MENU_ROWS], and makes a title icon a row when
 * nothing else is left, because the menu draws no title icon without a row. The lock setting itself is not
 * changed, so the icon's drag, which the home handler starts only after reading the lock again once the menu is open and the
 * drawer's touch listener only after reading it at each touch, stays blocked, as do widgets, folders and categories.
 */
@Suppress("unused")
val appMenuWhileLockedPatch = smartLauncherControls.featurePatch(
    APP_MENU_WHILE_LOCKED,
    description = "Opens an app's menu with a long press while home screen editing is locked. Turn it on in Patch settings.",
) {
    // 1. The two long press handlers.
    val lock = lockField(SettingsRegistryFingerprint.method)
    val found = mutableListOf<Pair<String, Method>>()
    classDefForEach { classDef ->
        classDef.methods.forEach { method ->
            val code = method.implementation?.instructions ?: return@forEach
            if (code.none { it.reads(lock) }) return@forEach
            menuGates(code.toList(), lock).forEach { _ -> found += classDef.type to method }
        }
    }
    val (home, drawer) = found.partition { (_, method) -> method.name == "invokeSuspend" }
    if (home.size != 1 || drawer.size != 1) {
        fail("expected one home and one drawer long press handler, found ${found.map { it.second.smali }}")
    }
    fun gate(site: Pair<String, Method>) = mutable(site.first, site.second).let { Gate(it, menuGates(it.instructions.toList(), lock).single()) }
    val homeGate = gate(home.single())
    val drawerGate = gate(drawer.single())

    // 2. What they pass to the extension, the menu's two list setters and the label of its rows.
    val drawerApp = drawerAppType()
    val drawerRegister = drawerItemRegister(drawerGate, classDefBy(drawerApp).superclass ?: fail("$drawerApp has no superclass"))
    val appAction = AppActionToStringFingerprint.classDef.type
    val pressed = homeItem(homeGate, appAction)
    val setters = menuListSetters(lock)
    val entry = MenuEntryToStringFingerprint.classDef.type
    val label = entryLabel(entry, MenuEntryToStringFingerprint.method.instructions.toList())

    val gates = listOf(homeGate to pressed.register, drawerGate to drawerRegister)
    for ((gate, item) in gates) {
        if (gate.locked > 15 || item > 15 || gate.locked == item) fail("${gate.method.smali}: v${gate.locked} and v$item do not fit the call")
        gate.method.requireNoBranchTargetAt(gate.index, NAME)
    }
    val isApp = placeholder("isApp")
    val labelOf = placeholder("label")
    val isAllowed = placeholder("isAllowed")

    // --- Edits. --------------------------------------------------------------------------------------------------------
    isApp.addInstructionsWithLabelsChecked(
        0,
        """
            instance-of v0, p0, $drawerApp
            if-nez v0, :done
            instance-of v0, p0, ${pressed.action.definingClass}
            if-eqz v0, :done
            check-cast p0, ${pressed.action.definingClass}
            invoke-virtual {p0}, ${pressed.action.smali}
            move-result-object v0
            iget-object v0, v0, ${pressed.data.smali}
            instance-of v0, v0, $appAction
            :done
            return v0
        """,
    )
    labelOf.addInstructionsWithLabelsChecked(
        0,
        """
            instance-of v0, p0, $entry
            if-eqz v0, :done
            check-cast p0, $entry
            iget v0, p0, ${label.smali}
            :done
            return v0
        """,
    )
    isAllowed.addInstructionsWithLabelsChecked(
        0,
        LOCKED_MENU_ROWS.joinToString("\n") { "const v0, ${resourceId(ResourceType.STRING, it).toInt()}\nif-eq p0, v0, :allowed" } +
            "\nconst/4 v0, 0x0\nreturn v0\n:allowed\nconst/4 v0, 0x1\nreturn v0",
    )

    for ((gate, item) in gates) {
        gate.method.addInstructionsChecked(
            gate.index,
            """
                invoke-static {v${gate.locked}, v$item}, $LOCKED_MENU->staysLocked(ZLjava/lang/Object;)Z
                move-result v${gate.locked}
            """,
        )
    }

    // Only the locked branch is touched: it asks for the rows to keep, loads the stock empty list, and swaps it when there
    // was an answer. The unlocked branch still jumps straight to the code behind it.
    for (setter in setters) {
        val flag = setter.getInstruction<OneRegisterInstruction>(0).registerA
        setter.addInstructionsWithLabelsChecked(
            4,
            """
                if-eqz v$flag, :stock
                move-object p1, v$flag
            """,
            ExternalLabel("stock", setter.getInstruction(4)),
        )
        setter.addInstructionsAtControlFlowLabelChecked(
            3,
            """
                invoke-static {p0, p1}, $LOCKED_MENU->keep(Ljava/lang/Object;$LIST)$LIST
                move-result-object v$flag
            """,
        )
    }
}
