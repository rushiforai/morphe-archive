/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 *
 * Adapted for Melo. See the included NOTICE file for GPLv3 §7(b) terms.
 */

package app.crimera.patches.instagram.utils.bytecode

import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.HiddenApiRestriction
import com.android.tools.smali.dexlib2.base.reference.BaseMethodReference
import com.android.tools.smali.dexlib2.iface.Annotation
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.MethodImplementation
import com.android.tools.smali.dexlib2.iface.MethodParameter

/**
 * Returns a read-only view of this method's body without materializing an editable mutable
 * implementation unless it was already created.
 */
internal fun Method.readOnly(): Method =
    if (this is MutableMethod && PatcherBodies.available) ReadOnlyMethod(this) else this

private object PatcherBodies {
    private val built = member("isImplementationCreated")
    private val source = member("getSourceMethod")
    val available = built != null && source != null

    fun isBuilt(method: MutableMethod) = built!!.invoke(method) as Boolean

    fun sourceOf(method: MutableMethod) = source!!.invoke(method) as Method

    private fun member(name: String) = try {
        MutableMethod::class.java.getMethod("$name\$morphe_patcher")
    } catch (_: NoSuchMethodException) {
        null
    }
}

private class ReadOnlyMethod(private val method: MutableMethod) : BaseMethodReference(), Method {
    override fun getDefiningClass(): String = method.definingClass

    override fun getName(): String = method.name

    override fun getParameterTypes(): List<CharSequence> = method.parameterTypes

    override fun getReturnType(): String = method.returnType

    override fun getParameters(): List<MethodParameter> = method.parameters

    override fun getAccessFlags(): Int = method.accessFlags

    override fun getAnnotations(): Set<Annotation> = method.annotations

    override fun getHiddenApiRestrictions(): Set<HiddenApiRestriction> = method.hiddenApiRestrictions

    override fun getImplementation(): MethodImplementation? =
        if (PatcherBodies.isBuilt(method)) method.implementation else PatcherBodies.sourceOf(method).implementation
}
