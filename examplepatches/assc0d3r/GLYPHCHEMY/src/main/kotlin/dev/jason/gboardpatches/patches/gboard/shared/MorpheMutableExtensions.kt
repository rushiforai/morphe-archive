package dev.jason.gboardpatches.patches.gboard.shared

import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableField
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation

fun MutableClass.getMutableFields(): MutableSet<MutableField> = getFields()

fun MutableClass.getMutableMethods(): MutableSet<MutableMethod> = getMethods()

fun MutableMethod.getMutableImplementation(): MutableMethodImplementation? = getImplementation()
