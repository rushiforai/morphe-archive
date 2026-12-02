/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 *
 * Built on icysymmetra/tiktok-patches-for-morphe (GPL-3.0).
 */
package app.czyeru.util

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.MethodImplementation

/** Selects one bytecode match, with a patch-specific failure instead of Collection.single(). */
internal fun <T> Iterable<T>.singleOrPatchException(contract: String): T {
    val matches = if (this is Collection<T>) this else toList()
    return matches.singleOrNull()
        ?: throw PatchException("$contract: expected exactly one match, found ${matches.size}.")
}

/**
 * Every match, when they are all the same body, and a refusal when they are not.
 *
 * <p>For a boundary where a duplicate is the host repeating itself rather than the selector
 * losing its grip. R8 outlines a lambda body once per call site, so 46.9.3 carries the playback
 * speed menu's list factory twice on one class, `invoke$328` and `invoke$851`, with identical
 * instructions. Refusing on the count takes the patch down over a copy of the thing it wanted.
 * Two bodies that differ are the other case, and still refuse, because then which one the caller
 * means is a guess.
 *
 * <p>Opcodes only. Registers and references differ between two copies of one body in ways that
 * say nothing about whether they do the same thing.
 */
internal fun <T : Method> Iterable<T>.sameBodiedOrPatchException(contract: String): List<T> {
    val matches = toList()
    if (matches.isEmpty()) {
        throw PatchException("$contract: expected at least one match, found 0.")
    }
    val bodies = matches.map { match ->
        match.implementationOrPatchException(contract).instructions.map { it.opcode }
    }.distinct()
    if (bodies.size > 1) {
        throw PatchException(
            "$contract: found ${matches.size} matches with different bodies, so which one is " +
                "meant is a guess: " +
                matches.joinToString { it.definingClass + "->" + it.name },
        )
    }
    return matches
}

/** Reads a method body, naming the patch and bytecode boundary if the method became abstract. */
internal fun Method.implementationOrPatchException(patch: String): MethodImplementation =
    implementation ?: throw PatchException(
        "$patch: $definingClass->$name(${parameterTypes.joinToString("")})$returnType has no implementation.",
    )

/**
 * The class and its superclasses, nearest first, as far as this context can resolve them and no
 * further than [maxDepth] steps. A cycle, which a damaged dex can carry, ends the walk.
 */
fun BytecodePatchContext.superclassChain(type: String, maxDepth: Int = 20): Sequence<String> = sequence {
    val seen = mutableSetOf<String>()
    var at: String? = type
    var depth = 0
    while (at != null && depth++ < maxDepth && seen.add(at)) {
        yield(at)
        at = classDefByOrNull(at)?.superclass
    }
}

/** Whether [type] is [target] or extends it within [maxDepth] superclasses (Hushfeed's BytecodeUtils). */
fun BytecodePatchContext.extendsClass(type: String, target: String, maxDepth: Int = 20): Boolean =
    superclassChain(type, maxDepth).any { it == target }
