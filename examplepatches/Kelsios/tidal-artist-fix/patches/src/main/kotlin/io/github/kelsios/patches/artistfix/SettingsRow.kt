/*
 * How TIDAL's settings are built was worked out by the authors of MaterialTidal
 * (https://github.com/ninocss/MaterialTidal, GPL-3.0). This does the same in its own way.
 */
package io.github.kelsios.patches.artistfix

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

private const val ROW = "Lio/github/kelsios/artistfix/SettingsRow;"
private const val CLICK = "Lio/github/kelsios/artistfix/SettingsClick;"
private const val HOOKS_CLASS = "Lio/github/kelsios/artistfix/Hooks;"

/** The classes of TIDAL that a row in its settings is made of. Their names change with every version. */
internal class SettingsTypes(
    /** The interface of a row: one method that gives its state, and one that brings the state up to date. */
    val item: String,
    val getState: Method,
    val refresh: Method,
    /** Title, subtitle, value, four switches and what happens on a tap. */
    val createState: MethodReference,
)

internal fun findSettingsTypes(settings: ClassDef): SettingsTypes {
    val offlineMode = classDefBy(OFFLINE_MODE_ITEM)
    val item = generateSequence<ClassDef>(offlineMode) { it.superclass?.let(::classDefByOrNull) }
        .flatMap { it.interfaces }
        .mapNotNull(::classDefByOrNull)
        .firstOrNull { type ->
            type.methods.count() == 2 && type.methods.all { it.parameterTypes.isEmpty() } &&
                type.methods.count { it.returnType == "V" } == 1
        } ?: throw PatchException("Could not find out what a row in TIDAL's settings is")
    val getState = item.methods.single { it.returnType != "V" }

    // A row that can be tapped has eight parts. Some of TIDAL's own rows hold one, themselves or in what they extend.
    val createState = settings.fields.asSequence()
        .mapNotNull { classDefByOrNull(it.type) }
        .flatMap { row -> sequenceOf(row, row.superclass?.let(::classDefByOrNull)) }
        .filterNotNull()
        .flatMap { it.fields }
        .mapNotNull { classDefByOrNull(it.type) }
        .filter { getState.returnType in it.interfaces }
        .flatMap { it.methods }
        .firstOrNull { method ->
            val types = method.parameterTypes.map { it.toString() }
            method.name == "<init>" && types.size == 8 &&
                types.take(3).all { it == "Ljava/lang/CharSequence;" } && types.subList(3, 7).all { it == "Z" }
        } ?: throw PatchException("Could not find out what a row in TIDAL's settings shows")

    return SettingsTypes(item.type, getState, item.methods.single { it.returnType == "V" }, createState)
}

/** Makes the classes of the extension fit to those of TIDAL. */
internal fun connectSettingsRow(types: SettingsTypes) {
    val onClick = types.createState.parameterTypes[7].toString()
    mutableClassDefBy(CLICK).interfaces.add(onClick)

    mutableClassDefBy(ROW).apply {
        interfaces.add(types.item)
        addMethod(
            types.getState.name, types.getState.returnType,
            """
                invoke-virtual { p0 }, $ROW->getViewStateImpl()Ljava/lang/Object;
                move-result-object v0
                check-cast v0, ${types.getState.returnType}
                return-object v0
            """,
        )
        addMethod(
            types.refresh.name, "V",
            """
                invoke-virtual { p0 }, $ROW->refreshImpl()V
                return-void
            """,
        )
    }

    mutableClassDefBy(HOOKS_CLASS).apply {
        replaceBody(
            "createRow",
            """
                check-cast p3, $onClick
                new-instance v0, ${types.createState.definingClass}
                move-object v1, p0
                move-object v2, p1
                move-object v3, p2
                const/4 v4, 0x1
                const/4 v5, 0x1
                const/4 v6, 0x0
                const/4 v7, 0x1
                move-object v8, p3
                invoke-direct/range { v0 .. v8 }, ${types.createState}
                return-object v0
            """,
        )
        replaceBody(
            "createNothing",
            """
                invoke-static { }, Lio/reactivex/Maybe;->empty()Lio/reactivex/Maybe;
                move-result-object v0
                return-object v0
            """,
        )
    }
}

private fun MutableClass.addMethod(name: String, returnType: String, smali: String) {
    val method = ImmutableMethod(
        type, name, emptyList(), returnType, AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
        null, null, MutableMethodImplementation(2),
    ).toMutable()
    method.addInstructions(0, smali.trimIndent())
    methods.add(method)
}

private fun MutableClass.replaceBody(name: String, smali: String) {
    val old = methods.single { it.name == name }
    val method = ImmutableMethod(
        type, old.name, old.parameters, old.returnType, old.accessFlags, old.annotations, old.hiddenApiRestrictions,
        // Nine for the row, and the parameters, none of which is wide.
        MutableMethodImplementation(9 + old.parameters.size),
    ).toMutable()
    method.addInstructions(0, smali.trimIndent())
    methods.remove(old)
    methods.add(method)
}
