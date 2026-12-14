package io.github.jordanwoodson.patches.rumble.shared

import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import io.github.jordanwoodson.patches.shared.FieldGetter
import io.github.jordanwoodson.patches.shared.compose.constructorParameterType
import io.github.jordanwoodson.patches.shared.fieldGetter
import io.github.jordanwoodson.patches.shared.freeRegister
import io.github.jordanwoodson.patches.shared.overwrittenNext
import io.github.jordanwoodson.patches.shared.requireFreeRegister
import io.github.jordanwoodson.patches.shared.requireNoBranchTo
import io.github.jordanwoodson.patches.shared.requireUnwritten

// Register checks from patches/shared/RegisterFlow.kt, with Rumble's name in their errors.

internal fun MutableMethod.requireUnwritten(register: Int, from: Int, to: Int, what: String) =
    requireUnwritten(RUMBLE, register, from, to, what)

internal fun MutableMethod.overwrittenNext(index: Int): Int = overwrittenNext(RUMBLE, index)

internal fun MutableMethod.requireNoBranchTo(index: Int, what: String) = requireNoBranchTo(RUMBLE, index, what)

internal fun MutableMethod.requireFreeRegister(index: Int, register: Int, what: String) =
    requireFreeRegister(RUMBLE, index, register, what)

internal fun MutableMethod.freeRegister(index: Int, exclude: Collection<Int>, what: String): Int =
    freeRegister(RUMBLE, index, exclude, what)

internal fun MutableMethod.fieldGetter(what: String): FieldGetter = fieldGetter(RUMBLE, what)

internal fun MutableMethod.constructorParameterType(name: String): String = constructorParameterType(RUMBLE, name)
