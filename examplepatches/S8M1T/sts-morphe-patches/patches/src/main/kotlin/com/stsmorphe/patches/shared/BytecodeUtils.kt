package com.stsmorphe.patches.shared

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod

internal fun findMutableMethod(
    classDescriptor: String,
    methodName: String,
    parameterTypes: List<String>? = null,
    returnType: String? = null,
): MutableMethod {
    val mutableClass = mutableClassDefBy(classDescriptor)
    return mutableClass.methods.firstOrNull { method ->
        method.name == methodName &&
            (parameterTypes == null || method.parameterTypes.map { it.toString() } == parameterTypes) &&
            (returnType == null || method.returnType == returnType)
    } ?: throw PatchException(
        "Method $classDescriptor->$methodName(${parameterTypes?.joinToString("") ?: "*"})${returnType ?: "*"} not found.",
    )
}
