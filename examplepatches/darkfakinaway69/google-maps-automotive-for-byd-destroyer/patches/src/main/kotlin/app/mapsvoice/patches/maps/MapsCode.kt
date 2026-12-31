package app.mapsvoice.patches.maps

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.xml.XmlElement
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderInstruction
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction35c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction3rc
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.util.MethodUtil

// Shared helpers of the Google Maps Automotive patches (MicroG support, Android 10 support).

internal const val MAPS_PACKAGE = "com.google.android.apps.maps"

/** The patched app's package, named the way Morphe names its YouTube Music (com.google -> app.morphe). */
internal const val PATCHED_MAPS_PACKAGE = "app.morphe.android.apps.maps"

/** Class of the main extension with the runtime side of the Maps patches. */
internal const val MAPS_SUPPORT = "Lapp/mapsvoice/extension/maps/MapsSupport;"

/** Code of any patch bundle's extension, which the Maps patches leave alone. */
internal fun isExtensionCode(type: String) =
    type.startsWith("Lapp/mapsvoice/") || type.startsWith("Lapp/morphe/extension/")

/** Framework classes (and the Android 10 stand-ins for them), not app code. */
internal fun isFramework(type: String) = type.startsWith("Landroid/") || type.startsWith("Ljava/") ||
    type.startsWith("Ljavax/") || type.startsWith("Ldalvik/")

/** Maps' own code: everything but framework classes and extensions. */
internal fun isPartOfMaps(type: String) = !isFramework(type) && !isExtensionCode(type)

internal fun Instruction.methodRef(): MethodReference? = (this as? ReferenceInstruction)?.reference as? MethodReference
internal fun Instruction.fieldRef(): FieldReference? = (this as? ReferenceInstruction)?.reference as? FieldReference
internal fun Instruction.stringRef(): String? = ((this as? ReferenceInstruction)?.reference as? StringReference)?.string

/** "Lowner;->name(params)result", as smali writes a method. */
internal fun MethodReference.key(): String = buildString {
    append(definingClass).append("->").append(name)
    parameterTypes.joinTo(this, separator = "", prefix = "(", postfix = ")")
    append(returnType)
}

/** The registers a call passes, in order (both of a long or double); empty for anything but a call. */
internal val Instruction.arguments: List<Int>
    get() {
        if (this is RegisterRangeInstruction) return List(registerCount) { startRegister + it }
        val call = this as? FiveRegisterInstruction ?: return emptyList()
        return listOf(call.registerC, call.registerD, call.registerE, call.registerF, call.registerG).subList(0, call.registerCount)
    }

/** The register an instruction writes, or null: a wide value also takes the next one. */
internal val Instruction.written: Int?
    get() = if (opcode.setsRegister()) (this as? OneRegisterInstruction)?.registerA else null

/** A static call of [target] in place of [call]: the same registers, without the first [skip]. */
internal fun callInstead(call: Instruction, target: MethodReference, skip: Int = 0): BuilderInstruction {
    val passed = call.arguments.drop(skip)
    if (call is RegisterRangeInstruction) {
        return BuilderInstruction3rc(Opcode.INVOKE_STATIC_RANGE, call.startRegister + skip, passed.size, target)
    }
    if (call !is FiveRegisterInstruction) throw PatchException("${call.opcode} is no call")
    val (c, d, e, f, g) = List(5) { passed.getOrElse(it) { 0 } }
    return BuilderInstruction35c(Opcode.INVOKE_STATIC, passed.size, c, d, e, f, g, target)
}

/** The same for a method of the extension, written as smali does ("Lowner;->name(params)result"). */
internal fun callInstead(call: Instruction, target: String): String = call.arguments.let { passed ->
    if (call is RegisterRangeInstruction) "invoke-static/range { v${passed.first()} .. v${passed.last()} }, $target"
    else passed.joinToString(", ", "invoke-static { ", " }, $target") { "v$it" }
}

/** [method] of [classDef], open for changes. */
internal fun mutable(classDef: ClassDef, method: Method): MutableMethod =
    mutableClassDefBy(classDef.type).methods.first { MethodUtil.methodSignaturesMatch(it, method) }

/** The registers of [method]'s parameters as smali names them (p0 is `this`), in order. */
internal fun parameterNames(method: Method): List<String> {
    var next = if (AccessFlags.STATIC.isSet(method.accessFlags)) 0 else 1
    return method.parameterTypes.map { type -> "p$next".also { next += if (type.toString() in listOf("J", "D")) 2 else 1 } }
}

/** Writes a static method the extension leaves open: [code] with [locals] registers of its own beside the parameters. */
internal fun fillIn(type: String, name: String, locals: Int, code: String) {
    val owner = mutableClassDefBy(type)
    val open = owner.methods.singleOrNull { it.name == name && AccessFlags.STATIC.isSet(it.accessFlags) }
        ?: throw PatchException("$type has no single static $name")
    val filled = ImmutableMethod(
        type, name, open.parameters, open.returnType, open.accessFlags, null, null,
        MutableMethodImplementation(locals + MethodUtil.getParameterRegisterCount(open)),
    ).toMutable()
    owner.methods.remove(open)
    owner.methods.add(filled)
    filled.addInstructions(0, code)
}

/** Every class of Maps itself. */
internal fun forEachMapsClass(visit: (ClassDef) -> Unit) = classDefForEach { if (isPartOfMaps(it.type)) visit(it) }

internal fun mapsClassesWhere(test: (ClassDef) -> Boolean): List<ClassDef> =
    buildList { forEachMapsClass { if (test(it)) add(it) } }

/** Its methods with an instruction like [wanted], and the class each is in. */
internal fun mapsMethodsWhere(wanted: (Instruction) -> Boolean): List<Pair<ClassDef, Method>> = buildList {
    forEachMapsClass { owner -> owner.methods.filter { it.implementation?.instructions?.any(wanted) == true }.mapTo(this) { owner to it } }
}

/** The [tag] named [name] in this element, added if it isn't there yet. */
internal fun XmlElement.named(tag: String, name: String): XmlElement =
    children(tag).find { it.attribute("android:name") == name } ?: appendChild(tag) { setAttribute("android:name", name) }

/** The classes Android starts Maps through: its Application and the screen its icon opens, as the manifest names them. */
internal class EntryClasses(val application: String?, val launcher: String?)

internal fun mapsEntryClasses(): EntryClasses = resourceXml("AndroidManifest.xml").use { xml ->
    val app = xml.elements("application").first()
    val base = xml.root.attribute("package").orEmpty()
    fun absolute(name: String?) = name?.let { if (it.startsWith('.')) base + it else it }
    // The icon can belong to an activity or to an alias of one.
    fun opensFromIcon(entry: XmlElement) =
        entry.elements("category").any { it.attribute("android:name") == "android.intent.category.LAUNCHER" }
    val icons = app.children.filter { it.attribute("android:name") != null && opensFromIcon(it) }
        .map { it.attribute("android:targetActivity") ?: it.attribute("android:name") }
    EntryClasses(absolute(app.attribute("android:name")), absolute(icons.firstOrNull()))
}

private fun Method.receivesBaseContext() =
    name == "attachBaseContext" && implementation != null && parameterTypes.singleOrNull()?.toString() == "Landroid/content/Context;"

/**
 * Puts [code] at the start of attachBaseContext (p1: the context) of [className], or of the class it inherits it from.
 * Returns that class.
 */
internal fun atBaseContext(className: String, code: String): String {
    val family = generateSequence(classDefByOrNull("L" + className.replace('.', '/') + ";")) { child ->
        child.superclass?.let(::classDefByOrNull)
    }
    val owner = family.firstOrNull { it.methods.any(Method::receivesBaseContext) }
        ?: throw PatchException("$className and the classes above it have no attachBaseContext")
    mutable(owner, owner.methods.first(Method::receivesBaseContext)).addInstructions(0, code)
    return owner.type
}
