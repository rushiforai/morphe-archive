package app.morphe.patches.tinder

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction

/**
 * Resolução por âncoras estáveis para a 17.46.1 (R8 renomeou quase tudo; ver docs/tinder-notes.md).
 * Resource ids, strings e tipos sem ofuscação sobrevivem; nomes curtos (`Lsxo;`, `Lyd40;`) não.
 */
internal class MethodHit(val classDef: ClassDef, val method: Method)

/** Métodos cujo corpo contém TODOS os literais `const` dados (ex.: resource ids). */
internal fun BytecodePatchContext.findMethodsWithLiterals(
    vararg literals: Int,
    accept: (ClassDef, Method) -> Boolean = { _, _ -> true },
): List<MethodHit> {
    val hits = mutableListOf<MethodHit>()
    classDefForEach { classDef ->
        classDef.methods.forEach { method ->
            val impl = method.implementation ?: return@forEach
            if (!accept(classDef, method)) return@forEach
            val present = impl.instructions
                .mapNotNull { (it as? NarrowLiteralInstruction)?.narrowLiteral }
                .toSet()
            if (literals.all { it in present }) hits += MethodHit(classDef, method)
        }
    }
    return hits
}

/** Igual a [findMethodsWithLiterals], mas exige exatamente 1 método (falha com mensagem útil). */
internal fun BytecodePatchContext.requireMethodWithLiterals(
    what: String,
    vararg literals: Int,
    accept: (ClassDef, Method) -> Boolean = { _, _ -> true },
): MutableMethod {
    val hits = findMethodsWithLiterals(*literals, accept = accept)
    check(hits.size == 1) {
        "$what: esperava 1 método com ${literals.map { "0x" + it.toString(16) }}, achei ${hits.size}: " +
            hits.map { "${it.classDef.type}->${it.method.name}" }
    }
    return mutable(hits.single())
}

internal fun BytecodePatchContext.mutable(hit: MethodHit): MutableMethod =
    mutableClassDefBy(hit.classDef).methods.first {
        it.name == hit.method.name && it.parameterTypes == hit.method.parameterTypes &&
            it.returnType == hit.method.returnType
    }

/** Métodos que referenciam (campo/método/tipo) cujo `toString()` contém [needle]. */
internal fun BytecodePatchContext.findMethodsReferencing(
    needle: String,
    accept: (ClassDef, Method) -> Boolean = { _, _ -> true },
): List<MethodHit> {
    val hits = mutableListOf<MethodHit>()
    classDefForEach { classDef ->
        classDef.methods.forEach { method ->
            val impl = method.implementation ?: return@forEach
            if (!accept(classDef, method)) return@forEach
            if (impl.instructions.any {
                    (it as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)
                        ?.reference?.toString()?.contains(needle) == true
                }
            ) {
                hits += MethodHit(classDef, method)
            }
        }
    }
    return hits
}

/**
 * Classes Kotlin (data class etc.) cujo `toString()` começa com [prefix], ex.: `"AdRec{id="`.
 * O nome original sobrevive em string mesmo com R8 (técnica validada na 17.46.1).
 */
internal fun BytecodePatchContext.findClassesByToStringPrefix(prefix: String): List<ClassDef> {
    val result = mutableListOf<ClassDef>()
    classDefForEach { classDef ->
        val hit = classDef.methods.any { m ->
            m.name == "toString" && m.parameterTypes.isEmpty() &&
                m.implementation?.instructions?.firstOrNull { it.opcode == com.android.tools.smali.dexlib2.Opcode.CONST_STRING }
                    ?.let { ((it as com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction).reference as com.android.tools.smali.dexlib2.iface.reference.StringReference).string.startsWith(prefix) } == true
        }
        if (hit) result += classDef
    }
    return result
}
