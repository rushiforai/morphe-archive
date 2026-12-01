package dev.zioyre.ramblercustomendpoint.patches

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

/**
 * Minimal class lookup used by [DynamicResolver] so the very same resolver runs against the live
 * Morphe [BytecodePatchContext], a synthetic DEX in unit tests, and the real Gboard APK in the
 * (optional) real-APK verification test.
 */
internal interface ClassIndex {
    fun classesWithString(literal: String): List<ClassDef>
    fun classByType(type: String): ClassDef?
    fun mutable(type: String): MutableClass
}

internal class PatchContextClassIndex(private val context: BytecodePatchContext) : ClassIndex {
    override fun classesWithString(literal: String): List<ClassDef> =
        context.classDefByStrings(literal)
            .filterNot { it.type.startsWith("Ldev/") }
            .distinctBy { it.type }

    override fun classByType(type: String): ClassDef? =
        runCatching { context.classDefByOrNull(type) }.getOrNull()

    override fun mutable(type: String): MutableClass = context.mutableClassDefBy(type)
}

/** In-memory index over plain [ClassDef]s (wrapped into [MutableClass] proxies on demand). */
internal class ListClassIndex(classes: Iterable<ClassDef>) : ClassIndex {
    private val byType = LinkedHashMap<String, ClassDef>()
    private val mutables = HashMap<String, MutableClass>()

    init {
        classes.forEach { byType[it.type] = it }
    }

    override fun classesWithString(literal: String): List<ClassDef> =
        byType.values.filter { cls -> current(cls.type).containsStringLiteral(literal) }

    override fun classByType(type: String): ClassDef? =
        mutables[type] ?: byType[type]

    override fun mutable(type: String): MutableClass =
        mutables.getOrPut(type) {
            val def = byType[type] ?: throw NoSuchElementException("No class $type")
            def as? MutableClass ?: MutableClass(def)
        }

    private fun current(type: String): ClassDef = mutables[type] ?: byType.getValue(type)
}

internal fun ClassDef.containsStringLiteral(literal: String): Boolean =
    methods.any { m ->
        m.implementation?.instructions?.any { insn ->
            ((insn as? ReferenceInstruction)?.reference as? StringReference)?.string == literal
        } == true
    }
