package org.ungoogled.patches.maps.car

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val ICON = "Landroidx/core/graphics/drawable/IconCompat;"

/** The Car App Library uses public AndroidX names. Maps kept the class but renamed its methods. */
internal fun BytecodePatchContext.bridgeCarIconCompat() {
    val icon = mutableClassDefBy(ICON)

    fun bridge(name: String, stockName: String, returns: String, vararg parameters: String) {
        if (icon.methods.any { it.name == name && it.parameterTypes == parameters.toList() && it.returnType == returns }) return
        val stock = icon.methods.singleOrNull {
            it.name == stockName && it.parameterTypes == parameters.toList() && it.returnType == returns
        } ?: throw PatchException("Maps' IconCompat method for $name not found")
        val static = AccessFlags.STATIC.isSet(stock.accessFlags)
        val argumentCount = parameters.size + if (static) 0 else 1
        val registers = (0 until argumentCount).joinToString { "p$it" }
        val opcode = if (static) "invoke-static" else "invoke-virtual"
        val suffix = if (returns == "I") "" else "-object"
        val access = AccessFlags.PUBLIC.value or if (static) AccessFlags.STATIC.value else 0
        icon.methods.add(
            ImmutableMethod(
                ICON, name, parameters.map { ImmutableMethodParameter(it, null, null) }, returns,
                access, null, null, MutableMethodImplementation(argumentCount + 1),
            ).toMutable().apply {
                addInstructions(
                    0,
                    """
                        $opcode {$registers}, $ICON->$stockName(${parameters.joinToString("")})$returns
                        move-result$suffix v0
                        return$suffix v0
                    """,
                )
            },
        )
    }

    bridge("createWithResource", "g", ICON, "Landroid/content/Context;", "I")
    bridge("createFromBundle", "e", ICON, "Landroid/os/Bundle;")
    bridge("getResId", "a", "I")
    bridge("getType", "b", "I")
    bridge("getUri", "c", "Landroid/net/Uri;")
    bridge("getResPackage", "j", "Ljava/lang/String;")
    bridge("toBundle", "d", "Landroid/os/Bundle;")
}
