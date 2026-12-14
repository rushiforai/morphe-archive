package app.template.patches.firefoxfocus.addons

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

/*
 * Since 162.0 R8 renames the Android Components classes the add-on menu reads (BrowserState,
 * WebExtensionState, Action, the Compose menu data classes). The extension no longer names them:
 * the patch resolves them here and writes the result into FocusSymbols.table() as
 * "key=value;key=value" (Java class names and member names).
 *
 * Anchors, none of them an R8 name:
 *  - BrowserMenu.menuGroupsFor (Focus, kept): parameter 0 is BrowserState; its first static call
 *    on p1 is SelectorsKt.getSelectedTab (returns TabSessionState); its new-instance types are the
 *    menu data classes, told apart by their Kotlin data-class toString() labels.
 *  - WebExtensionState.toString() (string "WebExtensionState(id=").
 *  - Kotlin data-class toString() labels name the fields: "..., extensions=" is followed by the
 *    field that holds it. R8 outlines StringBuilder appends into helpers, so the labels and field
 *    reads are ordered by the invoke arguments they feed, not by instruction order.
 * Every lookup must resolve exactly one member of the expected type, or the patch fails.
 */

internal object FocusSymbolKeys {
    const val BROWSER_STATE = "browserState"
    const val BROWSER_STATE_EXTENSIONS = "browserState.extensions"
    const val SELECTED_TAB_OWNER = "selectedTab.owner"
    const val SELECTED_TAB_NAME = "selectedTab.name"
    const val TAB = "tab"
    const val TAB_EXTENSION_STATE = "tab.extensionState"
    const val EXTENSION_STATE = "extensionState"
    const val EXTENSION_ID = "extensionState.id"
    const val EXTENSION_NAME = "extensionState.name"
    const val EXTENSION_ENABLED = "extensionState.enabled"
    const val EXTENSION_BUILT_IN = "extensionState.isBuiltIn"
    const val EXTENSION_BROWSER_ACTION = "extensionState.browserAction"
    const val ACTION = "action"
    const val ACTION_TITLE = "action.title"
    const val ACTION_ENABLED = "action.enabled"
    const val ACTION_ON_CLICK = "action.onClick"
    const val ACTION_ON_CLICK_INVOKE = "action.onClick.invoke"
    const val MENU_GROUP = "menu.group"
    const val MENU_GROUP_ID = "menu.group.id"
    const val MENU_ROW = "menu.row"
    const val MENU_ITEM = "menu.item"
    const val MENU_TITLE = "menu.title"
    const val MENU_TEXT_STRING = "menu.textString"
    const val MENU_ICON = "menu.icon"
    const val MENU_ICON_DRAWABLE = "menu.iconDrawable"
    const val MENU_EVENT = "menu.event"
    const val MENU_STATE = "menu.state"
}

private const val STRING = "Ljava/lang/String;"
private const val MAP = "Ljava/util/Map;"
private const val LIST = "Ljava/util/List;"
private const val OBJECT = "Ljava/lang/Object;"

/** Lfoo/Bar$Baz; -> foo.Bar$Baz (Class.forName form). */
internal fun javaName(descriptor: String): String {
    if (!descriptor.startsWith("L") || !descriptor.endsWith(";")) throw PatchException("Add-on support: $descriptor is not a class type")
    return descriptor.substring(1, descriptor.length - 1).replace('/', '.')
}

internal fun encodeSymbols(symbols: Map<String, String>): String =
    symbols.entries.joinToString(";") { (key, value) ->
        require(';' !in value && '=' !in value && ';' !in key && '=' !in key) { "unencodable symbol $key=$value" }
        "$key=$value"
    }

private fun Instruction.reference() = (this as? ReferenceInstruction)?.reference

private fun Instruction.argumentRegisters(): List<Int> = when (this) {
    is RegisterRangeInstruction -> (startRegister until startRegister + registerCount).toList()
    is FiveRegisterInstruction -> listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount)
    else -> emptyList()
}

// Not Opcode.name: dexlib2's Opcode has a `name` field holding the smali mnemonic ("invoke-direct").
private val INVOKES = setOf(
    Opcode.INVOKE_VIRTUAL, Opcode.INVOKE_SUPER, Opcode.INVOKE_DIRECT, Opcode.INVOKE_STATIC, Opcode.INVOKE_INTERFACE,
    Opcode.INVOKE_VIRTUAL_RANGE, Opcode.INVOKE_SUPER_RANGE, Opcode.INVOKE_DIRECT_RANGE, Opcode.INVOKE_STATIC_RANGE,
    Opcode.INVOKE_INTERFACE_RANGE,
)

private fun Opcode.isInvoke() = this in INVOKES

private val INSTANCE_GETS = setOf(
    Opcode.IGET, Opcode.IGET_WIDE, Opcode.IGET_OBJECT, Opcode.IGET_BOOLEAN,
    Opcode.IGET_BYTE, Opcode.IGET_CHAR, Opcode.IGET_SHORT,
)

/**
 * Kotlin data-class toString(): property name -> the field of this class it prints. Follows which
 * label and which field read feed each invoke argument (StringBuilder.append or an outlined R8
 * helper), in argument order; a label "..., name=" binds the next field read. Labels whose value
 * R8 folded into the string (", restoreComplete=false, x=") bind nothing but their last name.
 */
internal fun dataClassProperties(toString: Method, expectedPrefix: String): Map<String, FieldReference> {
    val where = "${toString.definingClass}->toString()"
    val implementation = toString.implementation ?: throw PatchException("Add-on support: $where has no code")
    var thisRegister: Int? = implementation.registerCount - 1
    val registers = HashMap<Int, Any>()
    val sequence = mutableListOf<Any>()
    for (instruction in implementation.instructions) {
        val reference = instruction.reference()
        when {
            instruction.opcode == Opcode.CONST_STRING || instruction.opcode == Opcode.CONST_STRING_JUMBO ->
                registers[(instruction as OneRegisterInstruction).registerA] = (reference as StringReference).string
            instruction.opcode in INSTANCE_GETS && (instruction as TwoRegisterInstruction).registerB == thisRegister &&
                (reference as FieldReference).definingClass == toString.definingClass -> {
                val target = instruction.registerA
                registers[target] = reference
                if (instruction.opcode == Opcode.IGET_WIDE) registers[target + 1] = reference
                if (target == thisRegister || (instruction.opcode == Opcode.IGET_WIDE && target + 1 == thisRegister)) thisRegister = null
            }
            instruction.opcode.isInvoke() -> {
                var last: Any? = null
                for (register in instruction.argumentRegisters()) {
                    val source = registers[register]
                    if (source != null && source !== last) sequence += source
                    last = source
                }
            }
            instruction.opcode.setsRegister() && instruction is OneRegisterInstruction -> {
                val target = instruction.registerA
                registers.remove(target)
                if (instruction.opcode.setsWideRegister()) registers.remove(target + 1)
                if (target == thisRegister || (instruction.opcode.setsWideRegister() && target + 1 == thisRegister)) thisRegister = null
            }
        }
    }
    val first = sequence.firstOrNull() as? String
    if (first == null || !first.startsWith(expectedPrefix)) {
        throw PatchException("Add-on support: $where does not start with \"$expectedPrefix\" (first: $first)")
    }
    val properties = LinkedHashMap<String, FieldReference>()
    var pending: String? = null
    for (item in sequence) {
        if (item is String) {
            pending = if (item.endsWith("=")) item.removeSuffix("=").substringAfterLast(", ").substringAfterLast("(") else null
        } else if (pending != null) {
            if (properties.put(pending, item as FieldReference) != null) {
                throw PatchException("Add-on support: $where prints $pending twice")
            }
            pending = null
        }
    }
    return properties
}

/** Resolves the Android Components symbols the extension needs, from Focus 162.0-style code. */
internal fun BytecodePatchContext.resolveFocusSymbols(menuGroupsFor: Method, extensionStateToString: Method): LinkedHashMap<String, String> {
    fun fail(message: String): Nothing = throw PatchException("Add-on support: $message")
    fun def(type: String): ClassDef = classDefByOrNull(type) ?: fail("$type is not in the APK")
    fun toStringOf(type: String): Method = def(type).methods.singleOrNull {
        it.name == "toString" && it.parameterTypes.isEmpty() && it.returnType == STRING && it.implementation != null
    } ?: fail("$type has no toString()")
    fun Map<String, FieldReference>.field(owner: String, property: String, type: String? = null): FieldReference {
        val field = this[property] ?: fail("$owner.toString() prints no $property (has ${keys.joinToString()})")
        if (type != null && field.type != type) fail("$owner.$property is ${field.type}, not $type")
        if (type == null && !field.type.startsWith("L")) fail("$owner.$property is ${field.type}, not a class type")
        return field
    }

    val symbols = LinkedHashMap<String, String>()
    val menu = "BrowserMenu.menuGroupsFor"
    val implementation = menuGroupsFor.implementation ?: fail("$menu has no code")
    val instructions = implementation.instructions.toList()
    val browserState = menuGroupsFor.parameterTypes[0].toString()
    val p1 = implementation.registerCount - 2

    // BrowserState and SelectorsKt.getSelectedTab(BrowserState): TabSessionState.
    val selector = instructions.firstOrNull { instruction ->
        val reference = instruction.reference() as? MethodReference
        (instruction.opcode == Opcode.INVOKE_STATIC || instruction.opcode == Opcode.INVOKE_STATIC_RANGE) &&
            reference != null && reference.parameterTypes.map(CharSequence::toString) == listOf(browserState) &&
            reference.returnType.startsWith("L") && instruction.argumentRegisters() == listOf(p1)
    }?.reference() as? MethodReference ?: fail("$menu calls no static selector on p1 ($browserState)")
    val tab = selector.returnType
    symbols[FocusSymbolKeys.BROWSER_STATE] = javaName(browserState)
    symbols[FocusSymbolKeys.SELECTED_TAB_OWNER] = javaName(selector.definingClass)
    symbols[FocusSymbolKeys.SELECTED_TAB_NAME] = selector.name
    symbols[FocusSymbolKeys.TAB] = javaName(tab)

    val stateProperties = dataClassProperties(toStringOf(browserState), "BrowserState(")
    symbols[FocusSymbolKeys.BROWSER_STATE_EXTENSIONS] = stateProperties.field("BrowserState", "extensions", MAP).name
    val tabProperties = dataClassProperties(toStringOf(tab), "TabSessionState(")
    symbols[FocusSymbolKeys.TAB_EXTENSION_STATE] = tabProperties.field("TabSessionState", "extensionState", MAP).name

    // WebExtensionState and its browser Action.
    val extensionState = extensionStateToString.definingClass
    val extensionProperties = dataClassProperties(extensionStateToString, "WebExtensionState(")
    symbols[FocusSymbolKeys.EXTENSION_STATE] = javaName(extensionState)
    symbols[FocusSymbolKeys.EXTENSION_ID] = extensionProperties.field("WebExtensionState", "id", STRING).name
    symbols[FocusSymbolKeys.EXTENSION_NAME] = extensionProperties.field("WebExtensionState", "name", STRING).name
    symbols[FocusSymbolKeys.EXTENSION_ENABLED] = extensionProperties.field("WebExtensionState", "enabled", "Z").name
    symbols[FocusSymbolKeys.EXTENSION_BUILT_IN] = extensionProperties.field("WebExtensionState", "isBuiltIn", "Z").name
    val browserAction = extensionProperties.field("WebExtensionState", "browserAction")
    symbols[FocusSymbolKeys.EXTENSION_BROWSER_ACTION] = browserAction.name

    val action = browserAction.type
    val actionProperties = dataClassProperties(toStringOf(action), "Action(")
    symbols[FocusSymbolKeys.ACTION] = javaName(action)
    symbols[FocusSymbolKeys.ACTION_TITLE] = actionProperties.field("Action", "title", STRING).name
    symbols[FocusSymbolKeys.ACTION_ENABLED] = actionProperties.field("Action", "enabled", "Ljava/lang/Boolean;").name
    val onClick = actionProperties.field("Action", "onClick")
    symbols[FocusSymbolKeys.ACTION_ON_CLICK] = onClick.name
    // Function0.invoke(): the one no-argument instance method returning Object (R8 may narrow the
    // field to the lambda class, which still implements it).
    val invoke = def(onClick.type).methods.filter {
        it.parameterTypes.isEmpty() && it.returnType == OBJECT && !AccessFlags.STATIC.isSet(it.accessFlags) &&
            AccessFlags.PUBLIC.isSet(it.accessFlags)
    }.singleOrNull() ?: fail("Action.onClick (${onClick.type}) has no single public ()Object method")
    symbols[FocusSymbolKeys.ACTION_ON_CLICK_INVOKE] = invoke.name

    // Compose menu data classes, from the objects menuGroupsFor creates.
    val created = instructions.filter { it.opcode == Opcode.NEW_INSTANCE }
        .map { (it.reference() as TypeReference).type }
        .distinct()
    fun createdWithLabel(prefix: String): String {
        val matches = created.filter { type ->
            val toString = classDefByOrNull(type)?.methods?.singleOrNull {
                it.name == "toString" && it.parameterTypes.isEmpty() && it.returnType == STRING && it.implementation != null
            } ?: return@filter false
            // Outlined toStrings may load later labels first: any label of the method may be the prefix.
            toString.implementation!!.instructions.any { (it.reference() as? StringReference)?.string?.startsWith(prefix) == true }
        }
        return matches.singleOrNull() ?: fail("$menu creates ${matches.size} classes printing \"$prefix\": $matches")
    }
    val row = createdWithLabel("Row(id=")
    val item = createdWithLabel("StandardMenuItem(title=")
    val title = createdWithLabel("MenuItemTitle(text=")
    val textString = createdWithLabel("String(value=")
    val iconDrawable = createdWithLabel("MenuItemIconDrawable(icon=")

    val rowDef = def(row)
    if (rowDef.methods.none { it.name == "<init>" && it.parameterTypes.map(CharSequence::toString) == listOf(STRING, LIST) }) {
        fail("Row ($row) has no <init>(String, List)")
    }
    val group = rowDef.superclass ?: fail("Row ($row) has no superclass")
    val groupId = def(group).methods.filter {
        AccessFlags.ABSTRACT.isSet(it.accessFlags) && it.parameterTypes.isEmpty() && it.returnType == STRING
    }.singleOrNull() ?: fail("MenuItemsGroup ($group) has no single abstract ()String id getter")
    if (def(textString).methods.none { it.name == "<init>" && it.parameterTypes.map(CharSequence::toString) == listOf(STRING) }) {
        fail("Text.String ($textString) has no <init>(String)")
    }
    val iconDef = def(iconDrawable)
    if (iconDef.methods.none { it.name == "<init>" && it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/graphics/drawable/Drawable;") }) {
        fail("MenuItemIconDrawable ($iconDrawable) has no <init>(Drawable)")
    }
    val icon = iconDef.superclass ?: fail("MenuItemIconDrawable has no superclass")

    // StandardMenuItem's constructor as menuGroupsFor calls it: title, MenuEvent, icon, state.
    val itemConstructor = instructions.mapNotNull { it.reference() as? MethodReference }
        .filter { it.definingClass == item && it.name == "<init>" }
        .map { reference -> reference.parameterTypes.map(CharSequence::toString) }
        .distinct()
        .singleOrNull() ?: fail("$menu calls no single StandardMenuItem ($item) constructor")
    if (title !in itemConstructor || icon !in itemConstructor) {
        fail("StandardMenuItem($itemConstructor) takes no title ($title) or icon ($icon)")
    }
    val tappedInterfaces = def(MENU_ITEM_TAPPED).interfaces.toSet()
    val event = itemConstructor.filter { it in tappedInterfaces }.singleOrNull()
        ?: fail("StandardMenuItem($itemConstructor) takes no single MenuEvent that MenuItemTapped implements ($tappedInterfaces)")
    val state = itemConstructor.filter { type ->
        val enum = classDefByOrNull(type) ?: return@filter false
        val names = enum.methods.singleOrNull { it.name == "<clinit>" }?.implementation?.instructions
            ?.mapNotNull { (it.reference() as? StringReference)?.string }?.toSet().orEmpty()
        AccessFlags.ENUM.isSet(enum.accessFlags) && "DEFAULT" in names && "DISABLED" in names
    }.singleOrNull() ?: fail("StandardMenuItem($itemConstructor) takes no single MenuItemState enum (DEFAULT, DISABLED)")

    symbols[FocusSymbolKeys.MENU_GROUP] = javaName(group)
    symbols[FocusSymbolKeys.MENU_GROUP_ID] = groupId.name
    symbols[FocusSymbolKeys.MENU_ROW] = javaName(row)
    symbols[FocusSymbolKeys.MENU_ITEM] = javaName(item)
    symbols[FocusSymbolKeys.MENU_TITLE] = javaName(title)
    symbols[FocusSymbolKeys.MENU_TEXT_STRING] = javaName(textString)
    symbols[FocusSymbolKeys.MENU_ICON] = javaName(icon)
    symbols[FocusSymbolKeys.MENU_ICON_DRAWABLE] = javaName(iconDrawable)
    symbols[FocusSymbolKeys.MENU_EVENT] = javaName(event)
    symbols[FocusSymbolKeys.MENU_STATE] = javaName(state)
    return symbols
}
