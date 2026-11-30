package app.morphe.patches.mapsautomotive

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import java.util.logging.Logger

// The home screen's search card (search box, category buttons, suggested destinations) has a
// chevron that collapses it to the search box. Its state is a small interface of six methods
// (ird in 26.10.120003.E: reset()V, toggle()V, two (Z)V updates, collapsed()Z, expanded()Z) with two
// implementations, one per card layout (ire, iqu). Each has one boolean field, false when created and
// after a reset, so the card always opens expanded: in ire it is "collapsed" itself; in iqu the state is
// an int and the boolean is the choice it takes when the card shows. The patch stores
// SearchCard.startCollapsed() (true while the switch is on) into that field at the end of the
// constructor and of the reset, so the card opens collapsed; the chevron still expands it. With the
// switch off the stored value is false, as Maps' own. The card's view model (irg) holds three fields of
// the interface's type, which tells it apart from other interfaces of the same shape. The reset is the
// ()V method that reads no field in either implementation (the toggle reads the state).
// Required anchors: a missing or ambiguous interface, reset or an implementation of another shape fails the patch.

private const val SEARCH_CARD_CLASS = "Lapp/morphe/extension/mapsautomotive/patches/SearchCard;"
private val FIELD_READS = setOf(
    Opcode.IGET, Opcode.IGET_WIDE, Opcode.IGET_OBJECT, Opcode.IGET_BOOLEAN, Opcode.IGET_BYTE, Opcode.IGET_CHAR,
    Opcode.IGET_SHORT,
)
private val searchCardLogger = Logger.getLogger("app.morphe.patches.mapsautomotive.SearchCardCollapsedPatch")

@Suppress("unused")
val searchCardCollapsedPatch = bytecodePatch(
    name = "Search card starts collapsed",
    description = "The home screen's search card opens collapsed to the search box; the chevron expands it.",
    default = false,
) {
    compatibleWith(compatibility)
    dependsOn(automotiveMicroGPatch)

    execute {
        requireExtensionMethod(SEARCH_CARD_CLASS, "startCollapsed", emptyList(), "Z")
        val state = searchCardStateInterface()
        val implementations = mutableListOf<ClassDef>()
        classDefForEach { classDef ->
            if (state.type in classDef.interfaces) implementations += classDef
        }
        if (implementations.size != 2) {
            throw PatchException("Expected 2 search card states implementing ${state.type}, found ${implementations.joinToString { it.type }}")
        }
        val resetName = searchCardResetName(state, implementations)
        implementations.forEach { impl ->
            val flags = impl.fields.filter { it.type == "Z" && !AccessFlags.STATIC.isSet(it.accessFlags) }
            val flag = flags.singleOrNull()
                ?: throw PatchException("Expected one boolean field in ${impl.type}, found ${flags.size}")
            val field = "${impl.type}->${flag.name}:Z"
            val constructor = impl.methods.singleOrNull { it.name == "<init>" && it.parameterTypes.isEmpty() }
                ?: throw PatchException("Expected a no-argument constructor in ${impl.type}")
            val reset = impl.methods.singleOrNull { it.name == resetName && it.returnType == "V" && it.parameterTypes.isEmpty() }
                ?: throw PatchException("Missing $resetName()V in ${impl.type}")
            if (reset.writes(field).not() || constructor.writes(field).not()) {
                throw PatchException("$field is not set in ${impl.type}'s constructor and $resetName()")
            }
            setCollapsedBeforeReturns(constructor, field)
            setCollapsedBeforeReturns(reset, field)
            searchCardLogger.info("Search card state ${impl.type}: $field from SearchCard.startCollapsed in <init> and $resetName()")
        }
        IncludedFeatures.features += "search_card_collapsed"
    }
}

// The interface of the card state: six methods, ()V x2, (Z)V x2, ()Z x2, used as the type of at least
// three instance fields of one class (the card's view model).
private fun BytecodePatchContext.searchCardStateInterface(): ClassDef {
    val shape = listOf("()V", "()V", "()Z", "()Z", "(Z)V", "(Z)V")
    val candidates = mutableMapOf<String, ClassDef>()
    classDefForEach { classDef ->
        if (!AccessFlags.INTERFACE.isSet(classDef.accessFlags)) return@classDefForEach
        if (classDef.type.startsWith("Lapp/morphe/")) return@classDefForEach
        val methods = classDef.methods.toList()
        val signature = methods.map { "(" + it.parameterTypes.joinToString("") + ")" + it.returnType }.sorted()
        if (signature == shape) candidates[classDef.type] = classDef
    }
    val holders = mutableMapOf<String, MutableList<String>>()
    classDefForEach { classDef ->
        classDef.fields.filter { !AccessFlags.STATIC.isSet(it.accessFlags) && it.type in candidates }
            .groupBy { it.type }
            .filter { it.value.size >= 3 }
            .forEach { (type, _) -> holders.getOrPut(type) { mutableListOf() } += classDef.type }
    }
    val matches = holders.filter { it.value.size == 1 }.keys
    val type = matches.singleOrNull()
        ?: throw PatchException("Expected one search card state interface, found ${matches.joinToString()} of ${candidates.keys.joinToString()}")
    searchCardLogger.info("Search card state interface $type, view model ${holders.getValue(type).single()}")
    return candidates.getValue(type)
}

// The reset: of the interface's two ()V methods, the one that reads no field in every implementation
// (it stores constants; the toggle reads the state it flips). Exactly one, or the patch fails.
private fun searchCardResetName(state: ClassDef, implementations: List<ClassDef>): String {
    val names = state.methods.filter { it.returnType == "V" && it.parameterTypes.isEmpty() }.map { it.name }
    val resets = names.filter { name ->
        implementations.all { impl ->
            val code = impl.methods.singleOrNull { it.name == name && it.returnType == "V" && it.parameterTypes.isEmpty() }
                ?.implementation?.instructions ?: return@all false
            code.none { it.opcode in FIELD_READS }
        }
    }
    return resets.singleOrNull()
        ?: throw PatchException("Expected one search card reset among ${names.joinToString()} of ${state.type}, found ${resets.joinToString()}")
}

private fun Method.writes(field: String): Boolean =
    implementation?.instructions?.any { instruction ->
        instruction.opcode == Opcode.IPUT_BOOLEAN &&
            ((instruction as ReferenceInstruction).reference as FieldReference).let {
                "${it.definingClass}->${it.name}:${it.type}" == field
            }
    } == true

private fun BytecodePatchContext.setCollapsedBeforeReturns(method: Method, field: String) {
    val implementation = method.implementation ?: throw PatchException("No code in $method")
    // Instance method without parameters: p0 is the last register, v0 is a local only when there are two.
    if (implementation.registerCount < 2) throw PatchException("No local register in $method")
    val returns = implementation.instructions.withIndex()
        .filter { it.value.opcode == Opcode.RETURN_VOID }
        .map { it.index }
    if (returns.isEmpty()) throw PatchException("No return-void in $method")
    val mutable = mutableMethodOf(method)
    val code = mutable.implementation!!.instructions
    // Code inserted before a branch target would be skipped by that branch.
    if (returns.any { code[it].location.labels.isNotEmpty() }) throw PatchException("A return-void in $method is a branch target")
    returns.sortedDescending().forEach { index ->
        mutable.addInstructions(
            index,
            """
                invoke-static { }, $SEARCH_CARD_CLASS->startCollapsed()Z
                move-result v0
                iput-boolean v0, p0, $field
            """,
        )
    }
}
