package app.morphe.patches.mapsautomotive

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import java.util.logging.Logger

// Maps shows the battery on arrival as a percentage beside an upright battery icon ("66%" and the icon) in the
// guidance card, the stops, the search and suggested-destination rows and the place cards. Each of them shows one
// value made by one constructor, BatteryOnArrivalInfo: the icon (Maps' drawable value), the percentage text, the state,
// logging and layout flags. BatteryIcon changes the text and the icon at the start of that constructor: with "Number in
// battery" chosen, the text becomes the same text drawn as a horizontal battery with the number inside, and the icon
// none (Maps' layouts skip a missing icon). Sentences such as "Arrive with 79%" do not go through it and stay.
// Maps' equals compares the icons null-safely, its hashCode does not, so hashCode's call on the icon becomes
// Objects.hashCode (the same value for an icon, 0 for none).
// Required: one class whose toString starts "BatteryOnArrivalInfo(icon=" and reads the icon and ", percentText=" fields,
// the icon's type an abstract drawable value (Context -> Drawable), one constructor taking that type and a CharSequence
// first that only stores them in those fields before it overwrites them, an equals passing both icons to one static
// (Object, Object) test and a hashCode calling hashCode() on the icon right after reading it.
//
// A charger's battery on departure (charging stop details: arrive with, leave with) has its own view model: an icon
// getter (the departure's battery through Maps' icon helper) and a text getter (the departure's percentage). Its text
// passes through BatteryIcon.departureText at the return, and the icon getter returns none first when
// BatteryIcon.numberedText says that text becomes a battery. Required: one class whose toString starts
// "BatteryOnDeparture(batteryLevel=" with one ()String text method, and one view model with one field of that type, one
// ()drawable getter reading it into a static (departure) -> drawable helper, one ()CharSequence getter calling the text
// method and returning once.
//
// The speed and battery on the map: BatteryIcon.install at the start of MapsActivity's onCreate (the floating window's
// hook point), which follows Maps' screens from then on.

private const val BATTERY_ICON_CLASS = "Lapp/morphe/extension/mapsautomotive/patches/BatteryIcon;"
private const val INFO_TITLE = "BatteryOnArrivalInfo(icon="
private const val PERCENT_TEXT = ", percentText="
private const val DEPARTURE_TITLE = "BatteryOnDeparture(batteryLevel="
private const val CHAR_SEQUENCE = "Ljava/lang/CharSequence;"
private const val OBJECT = "Ljava/lang/Object;"
private const val DRAWABLE_OF_CONTEXT = "(Landroid/content/Context;)Landroid/graphics/drawable/Drawable;"
private val batteryIconLogger = Logger.getLogger("app.morphe.patches.mapsautomotive.BatteryIconPatch")

@Suppress("unused")
val batteryIconPatch = bytecodePatch(
    name = "Battery icon",
    description = "Shows the battery on arrival and at chargers as a horizontal battery with the percentage inside, green, " +
        "yellow or red by level, where Maps shows the percentage beside its battery icon (guidance card, stops, search " +
        "results). On BYD the map also shows the car's speed and battery, and a plug-in hybrid's fuel level, in a bottom " +
        "corner. A Battery icon row in " +
        "Settings switches back to Maps' icon, moves the speed and battery to the top or turns them off.",
    default = true,
) {
    compatibleWith(compatibility)
    dependsOn(automotiveMicroGPatch)

    execute {
        requireExtensionMethod(BATTERY_ICON_CLASS, "arrivalText", listOf(OBJECT, CHAR_SEQUENCE), CHAR_SEQUENCE)
        requireExtensionMethod(BATTERY_ICON_CLASS, "arrivalIcon", listOf(OBJECT, CHAR_SEQUENCE), OBJECT)
        requireExtensionMethod(BATTERY_ICON_CLASS, "departureText", listOf(CHAR_SEQUENCE), CHAR_SEQUENCE)
        requireExtensionMethod(BATTERY_ICON_CLASS, "numberedText", listOf(CHAR_SEQUENCE), "Z")
        requireExtensionMethod(BATTERY_ICON_CLASS, "install", listOf("Landroid/app/Activity;"), "V")
        requireExtensionMethod(BATTERY_ICON_CLASS, "getSettingsTitle", listOf("Landroid/content/Context;"), "Ljava/lang/String;")
        requireExtensionMethod(BATTERY_ICON_CLASS, "getSettingsSummary", listOf("Landroid/content/Context;"), "Ljava/lang/String;")
        requireExtensionMethod(
            BATTERY_ICON_CLASS, "getSettingsAction",
            listOf("Landroid/content/Context;", "Landroid/view/View;"), "Ljava/lang/Runnable;",
        )
        val drawableValue = hookArrivalInfo()
        hookDepartureBattery(drawableValue)
        installMapChip()
        IncludedFeatures.settingsRows += BATTERY_ICON_CLASS
        IncludedFeatures.features += "battery_icon"
    }
}

private fun stringOf(i: Instruction) = ((i as? ReferenceInstruction)?.reference as? StringReference)?.string
private fun fieldOf(i: Instruction) = (i as? ReferenceInstruction)?.reference as? FieldReference
private fun methodOf(i: Instruction) = (i as? ReferenceInstruction)?.reference as? MethodReference
private fun registersOf(i: Instruction): List<Int> = when (i) {
    is FiveRegisterInstruction -> listOf(i.registerC, i.registerD, i.registerE, i.registerF, i.registerG).take(i.registerCount)
    is RegisterRangeInstruction -> (i.startRegister until i.startRegister + i.registerCount).toList()
    is ThreeRegisterInstruction -> listOf(i.registerA, i.registerB, i.registerC)
    is TwoRegisterInstruction -> listOf(i.registerA, i.registerB)
    is OneRegisterInstruction -> listOf(i.registerA)
    else -> emptyList()
}

// Whether [this] writes [register] (a wide write covers two registers).
private fun Instruction.writes(register: Int): Boolean {
    if (!opcode.setsRegister()) return false
    val a = (this as? OneRegisterInstruction)?.registerA ?: return false
    return a == register || opcode.setsWideRegister() && a + 1 == register
}

private fun BytecodePatchContext.classWithString(title: String): ClassDef {
    val found = mutableListOf<ClassDef>()
    classDefForEach { classDef ->
        if (classDef.type.startsWith("Lapp/morphe/extension/")) return@classDefForEach
        if (classDef.methods.any { m -> m.implementation?.instructions?.any { stringOf(it)?.startsWith(title) == true } == true }) {
            found += classDef
        }
    }
    return found.singleOrNull()
        ?: throw PatchException("Expected one class with '$title', found ${found.joinToString { it.type }}")
}

// The field of [owner] that toString reads first after the label [label].
private fun fieldAfter(toString: List<Instruction>, owner: String, label: String): FieldReference {
    val at = toString.indexOfFirst { stringOf(it)?.let { s -> s == label || s.startsWith(label) } == true }
    if (at < 0) throw PatchException("$owner toString lacks '$label'")
    return toString.drop(at + 1).firstOrNull { it.opcode == Opcode.IGET_OBJECT && fieldOf(it)?.definingClass == owner }
        ?.let { fieldOf(it) } ?: throw PatchException("$owner toString reads no field after '$label'")
}

// The register a parameter arrives in: parameters fill the last registers, after "this".
private fun parameterRegister(method: Method, parameter: Int): Int {
    val sizes = method.parameterTypes.map { if (it.toString() == "J" || it.toString() == "D") 2 else 1 }
    val first = method.implementation!!.registerCount - sizes.sum() - 1
    return first + 1 + sizes.take(parameter).sum()
}

// Returns the drawable value type (the icon's type).
private fun BytecodePatchContext.hookArrivalInfo(): String {
    val info = classWithString(INFO_TITLE)
    val toString = info.methods.singleOrNull { it.name == "toString" && it.parameterTypes.isEmpty() && it.returnType == "Ljava/lang/String;" }
        ?.implementation?.instructions?.toList() ?: throw PatchException("${info.type} has no toString code")
    val iconField = fieldAfter(toString, info.type, INFO_TITLE)
    val textField = fieldAfter(toString, info.type, PERCENT_TEXT)
    if (textField.type != CHAR_SEQUENCE || iconField == textField) {
        throw PatchException("${info.type}: percentText $textField is not a CharSequence field apart from the icon $iconField")
    }

    // The icon's type: Maps' abstract drawable value, Context -> Drawable.
    val drawableValue = classDefByOrNull(iconField.type) ?: throw PatchException("Icon type ${iconField.type} not found")
    if (!AccessFlags.ABSTRACT.isSet(drawableValue.accessFlags) || drawableValue.methods.none {
            AccessFlags.ABSTRACT.isSet(it.accessFlags) && it.parameterTypes.size == 1 &&
                "(${it.parameterTypes[0]})${it.returnType}" == DRAWABLE_OF_CONTEXT
        }
    ) {
        throw PatchException("Icon type ${iconField.type} is not an abstract drawable value $DRAWABLE_OF_CONTEXT")
    }

    val constructors = info.methods.filter { it.name == "<init>" }
    val found = constructors.singleOrNull() ?: throw PatchException("Expected one ${info.type} constructor, found ${constructors.size}")
    val parameters = found.parameterTypes.map { it.toString() }
    if (parameters.size < 2 || parameters[0] != iconField.type || parameters[1] != CHAR_SEQUENCE) {
        throw PatchException("${info.type} constructor $found does not take the icon and the text first")
    }
    val code = found.implementation?.instructions?.toList() ?: throw PatchException("$found has no code")
    val icon = parameterRegister(found, 0)
    val text = parameterRegister(found, 1)
    if (text != icon + 1) throw PatchException("$found: icon v$icon and text v$text are not adjacent")

    // Each parameter goes straight into its field: until the constructor overwrites the register, the store is the only
    // instruction naming it (so the hook's value is stored and nothing else in Maps' constructor sees it).
    fun store(register: Int, field: FieldReference): Int {
        val stores = code.indices.filter {
            code[it].opcode == Opcode.IPUT_OBJECT && fieldOf(code[it]) == field &&
                (code[it] as TwoRegisterInstruction).registerA == register
        }
        val at = stores.singleOrNull() ?: throw PatchException("$found stores v$register into $field ${stores.size} times")
        val overwritten = code.indices.firstOrNull { code[it].writes(register) } ?: code.size
        val uses = (0 until overwritten).filter { register in registersOf(code[it]) }
        if (uses != listOf(at)) {
            throw PatchException("$found uses v$register at $uses before overwriting it, not only the store into $field at $at")
        }
        return at
    }
    val iconStore = store(icon, iconField)
    val textStore = store(text, textField)
    if (code.indices.any { (code[it] as? OffsetInstruction)?.let { branch -> landsOnStart(code, it, branch) } == true }) {
        throw PatchException("A branch lands on the start of $found")
    }

    val method = mutableClassDefBy(info.type).methods.single {
        it.name == "<init>" && it.parameterTypes.map { p -> p.toString() } == parameters
    }
    method.addInstructions(0, """
        invoke-static/range { v$icon .. v$text }, $BATTERY_ICON_CLASS->arrivalText($OBJECT$CHAR_SEQUENCE)$CHAR_SEQUENCE
        move-result-object v$text
        invoke-static/range { v$icon .. v$text }, $BATTERY_ICON_CLASS->arrivalIcon($OBJECT$CHAR_SEQUENCE)$OBJECT
        move-result-object v$icon
        check-cast v$icon, ${iconField.type}
    """.trimIndent())
    requireNullSafeIconEquals(info, iconField)
    val hash = nullSafeIconHash(info, iconField)
    batteryIconLogger.info(
        "Battery icon: $found, icon v$icon (stored at $iconStore into $iconField), text v$text " +
            "(stored at $textStore into $textField), drawable value ${drawableValue.type}; hashCode's icon call at $hash " +
            "made null-safe",
    )
    return drawableValue.type
}

private fun BytecodePatchContext.hookDepartureBattery(drawableValue: String) {
    val departure = classWithString(DEPARTURE_TITLE)
    val texts = departure.methods.filter {
        it.name != "toString" && it.parameterTypes.isEmpty() && it.returnType == "Ljava/lang/String;" &&
            !AccessFlags.STATIC.isSet(it.accessFlags)
    }
    val percent = texts.singleOrNull()
        ?: throw PatchException("Expected one percentage text method in ${departure.type}, found ${texts.joinToString()}")

    // The view model: one field of the departure type; the icon getter reads it into a static (departure) -> drawable
    // helper; the text getter calls the departure's text method.
    class Candidate(val type: String, val field: FieldReference, val icon: Method, val text: Method)
    val found = mutableListOf<Candidate>()
    classDefForEach { classDef ->
        if (classDef.type.startsWith("Lapp/morphe/extension/")) return@classDefForEach
        val fields = classDef.fields.filter { it.type == departure.type && !AccessFlags.STATIC.isSet(it.accessFlags) }
        if (fields.size != 1) return@classDefForEach
        fun getter(it: Method, type: String) = it.parameterTypes.isEmpty() && it.returnType == type && it.implementation != null &&
            !AccessFlags.STATIC.isSet(it.accessFlags)
        val icons = classDef.methods.filter { getter(it, drawableValue) }
        val textGetters = classDef.methods.filter { getter(it, CHAR_SEQUENCE) }
        if (icons.size != 1 || textGetters.size != 1) return@classDefForEach
        val field = fields.single()
        val iconCode = icons.single().implementation!!.instructions.toList()
        val readsField = iconCode.any {
            it.opcode == Opcode.IGET_OBJECT && fieldOf(it)?.let { f -> f.definingClass == classDef.type && f.name == field.name && f.type == field.type } == true
        }
        val helper = iconCode.any {
            it.opcode == Opcode.INVOKE_STATIC && methodOf(it)?.let { m ->
                m.returnType == drawableValue && m.parameterTypes.map { p -> p.toString() } == listOf(departure.type)
            } == true
        }
        val callsText = textGetters.single().implementation!!.instructions.any {
            it.opcode == Opcode.INVOKE_VIRTUAL && methodOf(it)?.let { m ->
                m.definingClass == departure.type && m.name == percent.name && m.returnType == "Ljava/lang/String;" && m.parameterTypes.isEmpty()
            } == true
        }
        if (readsField && helper && callsText) {
            val iconField = iconCode.first {
                it.opcode == Opcode.IGET_OBJECT && fieldOf(it)?.let { f -> f.definingClass == classDef.type && f.name == field.name } == true
            }
            found += Candidate(classDef.type, fieldOf(iconField)!!, icons.single(), textGetters.single())
        }
    }
    val model = found.singleOrNull()
        ?: throw PatchException("Expected one battery-on-departure view model, found ${found.joinToString { it.type }}")
    val owner = mutableClassDefBy(model.type)

    // The text getter: its one return goes through departureText (the call takes the return's place, so a branch to
    // the return reaches it).
    val text = owner.methods.single { it.name == model.text.name && it.returnType == CHAR_SEQUENCE && it.parameterTypes.isEmpty() }
    val textCode = text.implementation!!.instructions.toList()
    val returns = textCode.indices.filter { textCode[it].opcode == Opcode.RETURN_OBJECT }
    val textReturn = returns.singleOrNull() ?: throw PatchException("$text returns ${returns.size} times")
    val value = (text.getInstruction(textReturn) as OneRegisterInstruction).registerA
    if (value > 15) throw PatchException("$text returns v$value, too high for the hook")
    // The getter returns the departure's percentage itself or a constant, never a sentence made from it: every way into
    // the return comes from the text call's result or a const-string (through at most one goto).
    for (way in waysInto(textCode, textReturn)) {
        val last = if (textCode[way].opcode == Opcode.GOTO || textCode[way].opcode == Opcode.GOTO_16) way - 1 else way
        val writer = textCode.getOrNull(last)
        val fromText = writer?.opcode == Opcode.MOVE_RESULT_OBJECT && (writer as OneRegisterInstruction).registerA == value &&
            textCode.getOrNull(last - 1)?.let { call ->
                call.opcode == Opcode.INVOKE_VIRTUAL && methodOf(call)?.let { m -> m.definingClass == departure.type && m.name == percent.name } == true
            } == true
        val constant = (writer?.opcode == Opcode.CONST_STRING || writer?.opcode == Opcode.CONST_STRING_JUMBO) &&
            (writer as OneRegisterInstruction).registerA == value
        if (!fromText && !constant) throw PatchException("$text returns something other than the departure's percentage (via $way)")
    }
    text.replaceInstruction(textReturn, "invoke-static { v$value }, $BATTERY_ICON_CLASS->departureText($CHAR_SEQUENCE)$CHAR_SEQUENCE")
    text.addInstructions(textReturn + 1, """
        move-result-object v$value
        return-object v$value
    """.trimIndent())

    // The icon getter: none first when the departure's text becomes a battery. No parameters: "this" is the last
    // register, v0 a local that is free at the start.
    val icon = owner.methods.single { it.name == model.icon.name && it.returnType == drawableValue && it.parameterTypes.isEmpty() }
    // Maps' own getter already gives no icon on a path (its binder takes none): a const/4 0 into the returned register.
    val iconCode = icon.implementation!!.instructions.toList()
    val iconReturns = iconCode.filter { it.opcode == Opcode.RETURN_OBJECT }.map { (it as OneRegisterInstruction).registerA }
    if (iconReturns.size != 1 || iconCode.none {
            it.opcode == Opcode.CONST_4 && (it as OneRegisterInstruction).registerA == iconReturns.single() &&
                (it as NarrowLiteralInstruction).narrowLiteral == 0
        }
    ) {
        throw PatchException("$icon has no path returning no icon")
    }
    val registers = icon.implementation!!.registerCount
    val self = registers - 1
    if (registers < 2 || self > 15) throw PatchException("$icon has $registers registers, no free local for the hook")
    icon.addInstructionsWithLabels(
        0,
        """
            iget-object v0, v$self, ${model.field.definingClass}->${model.field.name}:${model.field.type}
            if-eqz v0, :morphe_maps_icon
            invoke-virtual { v0 }, ${departure.type}->${percent.name}()Ljava/lang/String;
            move-result-object v0
            invoke-static { v0 }, $BATTERY_ICON_CLASS->numberedText($CHAR_SEQUENCE)Z
            move-result v0
            if-eqz v0, :morphe_maps_icon
            const/4 v0, 0x0
            return-object v0
        """.trimIndent(),
        ExternalLabel("morphe_maps_icon", icon.getInstruction(0)),
    )
    batteryIconLogger.info(
        "Battery icon: departure ${departure.type} (text ${percent.name}), view model ${model.type}: text getter " +
            "${model.text.name} return at $textReturn (v$value), icon getter ${model.icon.name} via ${model.field.name}",
    )
}

// The speed and battery on the map follow Maps' screens from MapsActivity's creation on (the floating window's hook).
// They stay clear of Maps' speed sign and Google logo, which MapChip finds by these ids.
private fun BytecodePatchContext.installMapChip() {
    listOf("speed_limit_view", "watermark_view").forEach { resourceId(ResourceType.ID, it) }
    val method = findHierarchyHook(MAIN_CLASS, "Maps activity onCreate") {
        it.name == "onCreate" && it.returnType == "V" &&
            it.parameterTypes.map { type -> type.toString() } == listOf("Landroid/os/Bundle;")
    }
    method.addInstruction(0, "invoke-static/range { p0 .. p0 }, $BATTERY_ICON_CLASS->install(Landroid/app/Activity;)V")
    batteryIconLogger.info("Battery icon: speed and battery on the map installed from $method")
}

// equals reads both icons and passes them, right away, to one static (Object, Object) test (Maps' Objects.equals).
private fun requireNullSafeIconEquals(info: ClassDef, iconField: FieldReference) {
    val equals = info.methods.singleOrNull {
        it.name == "equals" && it.returnType == "Z" && it.parameterTypes.map { p -> p.toString() } == listOf(OBJECT)
    } ?: throw PatchException("${info.type} has no equals")
    val code = equals.implementation?.instructions?.toList() ?: throw PatchException("$equals has no code")
    val reads = code.indices.filter { code[it].opcode == Opcode.IGET_OBJECT && fieldOf(code[it]) == iconField }
    if (reads.size != 2 || reads[1] != reads[0] + 1) throw PatchException("$equals does not read both icons together: $reads")
    val pair = reads.map { (code[it] as TwoRegisterInstruction).registerA }
    val test = code.getOrNull(reads[1] + 1)
    val callee = test?.let { methodOf(it) }
    if (test?.opcode != Opcode.INVOKE_STATIC || registersOf(test) != pair || callee?.returnType != "Z" ||
        callee.parameterTypes.map { it.toString() } != listOf(OBJECT, OBJECT)
    ) {
        throw PatchException("$equals does not compare the icons with a static (Object, Object) test")
    }
}

// hashCode: the icon read, then hashCode() on it; the call becomes Objects.hashCode. Returns its index.
private fun BytecodePatchContext.nullSafeIconHash(info: ClassDef, iconField: FieldReference): Int {
    fun isHash(method: Method) = method.name == "hashCode" && method.parameterTypes.isEmpty() && method.returnType == "I"
    val hash = info.methods.singleOrNull(::isHash) ?: throw PatchException("${info.type} has no hashCode")
    val code = hash.implementation?.instructions?.toList() ?: throw PatchException("$hash has no code")
    val reads = code.indices.filter { code[it].opcode == Opcode.IGET_OBJECT && fieldOf(code[it]) == iconField }
    val read = reads.singleOrNull() ?: throw PatchException("$hash reads the icon ${reads.size} times")
    val register = (code[read] as TwoRegisterInstruction).registerA
    val call = code.getOrNull(read + 1)
    val callee = call?.let { methodOf(it) }
    if (call?.opcode != Opcode.INVOKE_VIRTUAL || registersOf(call) != listOf(register) || callee?.name != "hashCode" ||
        callee.parameterTypes.isNotEmpty() || callee.returnType != "I" || register > 15
    ) {
        throw PatchException("$hash does not call hashCode() on the icon right after reading it")
    }
    mutableClassDefBy(info.type).methods.single(::isHash)
        .replaceInstruction(read + 1, "invoke-static { v$register }, Ljava/util/Objects;->hashCode(Ljava/lang/Object;)I")
    return read + 1
}

// Whether the branch at [index] lands on the first instruction (a loop back to the start would skip the hook).
// The instructions that lead into [target]: the one before it when it falls through, and the branches landing on it.
private fun waysInto(code: List<Instruction>, target: Int): List<Int> {
    val offsets = IntArray(code.size + 1)
    for (i in code.indices) offsets[i + 1] = offsets[i] + code[i].codeUnits
    val ways = mutableListOf<Int>()
    val before = code.getOrNull(target - 1)
    if (before != null && before.opcode !in setOf(Opcode.GOTO, Opcode.GOTO_16, Opcode.GOTO_32) &&
        !before.opcode.name.startsWith("return") && before.opcode != Opcode.THROW
    ) {
        ways += target - 1
    }
    code.forEachIndexed { i, instruction ->
        if (instruction is OffsetInstruction && instruction.opcode !in setOf(Opcode.PACKED_SWITCH, Opcode.SPARSE_SWITCH, Opcode.FILL_ARRAY_DATA) &&
            offsets[i] + instruction.codeOffset == offsets[target]
        ) {
            ways += i
        }
    }
    return ways
}

private fun landsOnStart(code: List<Instruction>, index: Int, branch: OffsetInstruction): Boolean {
    if (branch.opcode in setOf(Opcode.PACKED_SWITCH, Opcode.SPARSE_SWITCH, Opcode.FILL_ARRAY_DATA)) return false
    val position = code.take(index).sumOf { it.codeUnits }
    return position + branch.codeOffset == 0
}
