package app.adebisi.patches.shared

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/** True when [type] sits under [prefixes] and is not in [keep]. */
internal fun doomedSdkType(
    prefixes: List<Pair<String, Int>>,
    keep: Set<String> = emptySet(),
): (String) -> Boolean = { type ->
    type !in keep && prefixes.any { type.startsWith(it.first) }
}

internal fun wrapperInners(outer: String): List<String> {
    val prefix = outer.removeSuffix(";") + "$"
    return buildList {
        classDefForEach { if (it.type.startsWith(prefix)) add(it.type) }
    }
}

internal fun removeWrapperInners(outer: String, expected: Int) {
    val inners = wrapperInners(outer)
    if (inners.size != expected) {
        throw PatchException("$outer expected $expected inner classes, found ${inners.size}")
    }
    if (inners.isNotEmpty()) removeExactClasses(inners)
}

internal fun stubAllMethodsExceptInit(type: String, expected: Int) {
    val c = mutableClassDefBy(type)
    var count = 0
    for (method in c.methods.toList()) {
        if (method.name == "<init>" || method.implementation == null) continue
        method.replaceBodyWithStub()
        count++
    }
    if (count != expected) {
        throw PatchException("$type expected $expected methods to stub, found $count")
    }
}

internal fun MutableClass.dropFieldsOf(isDoomed: (String) -> Boolean) {
    for (field in fields.toList()) {
        if (!isDoomed(field.type)) continue
        fields.remove(field)
        staticFields.remove(field)
        instanceFields.remove(field)
    }
}

internal fun methodProtoHits(method: MutableMethod, isDoomed: (String) -> Boolean): Boolean {
    val types = buildList {
        add(method.returnType)
        addAll(method.parameterTypes.map { it.toString() })
    }
    return types.any(isDoomed)
}

/**
 * Drops doomed fields and interfaces, deletes methods whose prototype still names
 * a doomed type, and stubs the rest except `<init>`. [stubExpected] / [removeExpected]
 * refuse an APK that does not match stock.
 */
internal fun rewriteWrapperDroppingDoomedProtos(
    type: String,
    stubExpected: Int,
    removeExpected: Int,
    isDoomed: (String) -> Boolean,
) {
    val c = mutableClassDefBy(type)
    c.dropFieldsOf(isDoomed)
    c.interfaces.removeAll { isDoomed(it) }
    var removed = 0
    var stubbed = 0
    for (method in c.methods.toList()) {
        if (method.name == "<init>") continue
        if (methodProtoHits(method, isDoomed)) {
            c.removeMethod(method)
            removed++
        } else if (method.implementation != null) {
            method.replaceBodyWithStub()
            stubbed++
        }
    }
    if (removed != removeExpected) {
        throw PatchException("$type expected $removeExpected doomed-proto methods, found $removed")
    }
    if (stubbed != stubExpected) {
        throw PatchException("$type expected $stubExpected methods to stub, found $stubbed")
    }
}

/** Same surface drop as [rewriteWrapperDroppingDoomedProtos] without locked counts. */
internal fun dropDoomedDelegateSurface(type: String, isDoomed: (String) -> Boolean) {
    val c = mutableClassDefBy(type)
    c.dropFieldsOf(isDoomed)
    c.interfaces.removeAll { isDoomed(it) }
    for (method in c.methods.toList()) {
        if (method.name == "<init>") continue
        if (methodProtoHits(method, isDoomed)) {
            c.removeMethod(method)
        } else if (method.implementation != null) {
            method.replaceBodyWithStub()
        }
    }
}

/** JNI still constructs [type]; every method except `<init>` and every interface go. */
internal fun stripClassToInit(type: String) {
    val c = mutableClassDefBy(type)
    c.interfaces.clear()
    for (method in c.methods.toList()) {
        if (method.name != "<init>") c.removeMethod(method)
    }
}

/**
 * Replaces the single `<init>` with `Object.<init>()` so a doomed superclass can
 * be deleted. Field writes in the old constructor are dropped with it.
 */
internal fun MutableClass.rewriteConstructorToObject() {
    setSuperClass(OBJECT_TYPE)
    val inits = methods.filter { it.name == "<init>" }
    if (inits.size != 1) {
        throw PatchException("$type expected 1 <init>, found ${inits.map { it.parameterTypes }}")
    }
    val init = inits.single()
    val access = init.accessFlags
    val parameters = init.parameterTypes.map { it.toString() }
    removeMethod(init)
    addStub(
        name = "<init>",
        parameters = parameters,
        access = access,
        registerCount = 1 + parameters.size,
        smali = """
            invoke-direct {p0}, $OBJECT_TYPE-><init>()V
            return-void
        """,
    )
}

/**
 * Keeps the rest of `<init>` (instance field writes, `sput` of `this`) and only
 * retargets the superclass invoke. Use when native or Java still reads those fields.
 */
internal fun MutableClass.retargetSuperToObject(from: String) {
    setSuperClass(OBJECT_TYPE)
    val inits = methods.filter { it.name == "<init>" }
    if (inits.size != 1) {
        throw PatchException("$type expected 1 <init>, found ${inits.map { it.parameterTypes }}")
    }
    inits.single().replaceSuperInit(from)
}

internal fun MutableMethod.replaceSuperInit(from: String, to: String = OBJECT_TYPE) {
    val impl = implementation ?: throw PatchException("$definingClass <init> has no code")
    var replaced = 0
    impl.instructions.forEachIndexed { index, ins ->
        if (ins.opcode != Opcode.INVOKE_DIRECT && ins.opcode != Opcode.INVOKE_DIRECT_RANGE) return@forEachIndexed
        val ref = (ins as ReferenceInstruction).reference as? MethodReference ?: return@forEachIndexed
        if (ref.name != "<init>" || ref.definingClass != from) return@forEachIndexed
        val dest = when (ins) {
            is FiveRegisterInstruction -> ins.registerC
            is RegisterRangeInstruction -> ins.startRegister
            else -> throw PatchException("$definingClass <init> super invoke is ${ins.opcode}")
        }
        replaceInstruction(index, "invoke-direct {v$dest}, $to-><init>()V")
        replaced++
    }
    if (replaced != 1) {
        throw PatchException("$definingClass expected 1 $from <init> invoke, found $replaced")
    }
}
