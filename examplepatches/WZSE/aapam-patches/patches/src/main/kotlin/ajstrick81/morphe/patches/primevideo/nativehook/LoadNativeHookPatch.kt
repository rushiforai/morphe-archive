package ajstrick81.morphe.patches.primevideo.nativehook

import ajstrick81.morphe.patches.primevideo.misc.extension.primeVideoExtensionPatch
import ajstrick81.morphe.patches.primevideo.shared.Constants
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction35c
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference

private fun injectNativeHookLoader() {
    ApplicationOnCreateFingerprint.method.addInstruction(
        0,
        BuilderInstruction35c(
            Opcode.INVOKE_STATIC,
            0,
            0,
            0,
            0,
            0,
            0,
            ImmutableMethodReference(
                "Lajstrick81/morphe/extension/primevideo/nativehook/NativeHookLoader;",
                "load",
                emptyList(),
                "V",
            ),
        ),
    )
}

@Suppress("unused")
val loadNativeHookPatchV6_23 = patch(
    name = "Load native ad-strip hook",
    description = "Loads libpvhook.so at startup before Prime Video constructs its media pipeline.",
) {
    compatibleWith(Constants.COMPATIBILITY_6_23)
    dependsOn(bundleNativeHookPatchV6_23, primeVideoExtensionPatch)
    execute { injectNativeHookLoader() }
}

@Suppress("unused")
val loadNativeHookPatchV6_24 = patch(
    name = "Load native ad-strip hook",
    description = "Loads libpvhook.so at startup before Prime Video constructs its media pipeline.",
) {
    compatibleWith(Constants.COMPATIBILITY_6_24)
    dependsOn(bundleNativeHookPatchV6_24, primeVideoExtensionPatch)
    execute { injectNativeHookLoader() }
}
