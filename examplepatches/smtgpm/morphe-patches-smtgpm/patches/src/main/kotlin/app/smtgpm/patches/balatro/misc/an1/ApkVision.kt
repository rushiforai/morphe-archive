/*
 * Copyright 2026 smtgpm.
 * https://github.com/smtgpm/morphe-patches-smtgpm
 *
 * See the included NOTICE file for GPLv3 Section 7 terms.
 */

package app.smtgpm.patches.balatro.misc.an1

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation

private const val ACTIVITY = "Lorg/love2d/android/PlatformActivity;"
private const val STARTUP = "Lorg/love2d/android/PlatformActivity\$c2020060320;"
private const val BUNDLE = "Landroid/os/Bundle;"

internal fun BytecodePatchContext.removeApkVision() {
    // The native wrapper replaced onCreate, but the original activity body is still in the DEX.
    val startup = classDefBy(STARTUP).methods.single()
    if (startup.name != "onCreate" || startup.returnType != "V" || !AccessFlags.STATIC.isSet(startup.accessFlags) ||
        startup.parameterTypes != listOf(ACTIVITY, BUNDLE) || startup.implementation == null
    ) throw PatchException("Unexpected Balatro startup method")

    val activity = mutableClassDefBy(ACTIVITY)
    val native = activity.methods.single { it.name == "onCreate" }
    if (!AccessFlags.NATIVE.isSet(native.accessFlags) || native.parameterTypes != listOf(BUNDLE)) {
        throw PatchException("Unexpected APKVision activity")
    }
    activity.methods.removeAll { it.name == "<clinit>" || it == native }
    val replacement = MutableMethod(
        ImmutableMethod(
            ACTIVITY, native.name, native.parameters, native.returnType,
            native.accessFlags and AccessFlags.NATIVE.value.inv(), native.annotations, native.hiddenApiRestrictions,
            ImmutableMethodImplementation(2, emptyList(), emptyList(), emptyList()),
        ),
    )
    replacement.addInstructions(
        0,
        """
        invoke-static {p0, p1}, $STARTUP->onCreate($ACTIVITY$BUNDLE)V
        return-void
        """.trimIndent(),
    )
    activity.methods.add(replacement)

    // Morphe exposes mutable members but no class deletion API. Leave only empty type definitions.
    val prefixes = listOf("Lnp/dcc/", "Lcom/android/support/", "Landroidx/loader/app/services/")
    val injected = mutableListOf<String>()
    classDefForEach { cls -> if (prefixes.any { cls.type.startsWith(it) }) injected += cls.type }
    if (injected.size != 71) throw PatchException("Unexpected APKVision class set")
    injected.forEach {
        val cls = mutableClassDefBy(it)
        cls.methods.clear()
        cls.fields.clear()
    }
}
