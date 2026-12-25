package app.morphe.patches.torquelite.misc.extension

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.torque.shared.methodReference
import com.android.tools.smali.dexlib2.Opcode

internal const val EXTENSION_PACKAGE = "Lapp/morphe/extension/torquelite"
private const val HOOKS_CLASS = "$EXTENSION_PACKAGE/Hooks;"
internal const val MAIN_ACTIVITY = "Lorg/prowl/torquefree/Torque;"

/** Adds the extension, and calls it when the main screen is created. */
internal val torqueLiteExtensionPatch = bytecodePatch {
    extendWith("extensions/torquelite.mpe")

    execute {
        mutableClassDefBy(MAIN_ACTIVITY).methods.single {
            it.name == "onCreate" && it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/os/Bundle;")
        }.apply {
            val superCall = implementation!!.instructions.indexOfFirst {
                it.opcode == Opcode.INVOKE_SUPER && it.methodReference()?.name == "onCreate"
            }
            check(superCall >= 0) { "No super.onCreate() in the main screen" }

            addInstruction(
                superCall + 1,
                "invoke-static/range { p0 .. p0 }, $HOOKS_CLASS->onMainCreated(Landroid/app/Activity;)V"
            )
        }
    }
}
