package app.morphe.patches.addatimes.content

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.p0Register
import app.morphe.patches.shared.Type
import app.morphe.patches.shared.morphe.okhttp3.OkHttpClient
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction35c
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableTypeReference

private const val EXTENSION_CLASS =
    "Lapp/morphe/extension/addatimes/interceptors/PlayVideoInterceptor;"

fun accessContentPatch(
    compatibility: Compatibility,
    sharedExtensionPatch: Patch,
) = patch(
    name = "Access content",
    description = "Enables access to content.",
    default = true,
) {
    compatibleWith(compatibility)

    dependsOn(sharedExtensionPatch)

    execute {
        OkHttpClient.Builder.BuildFingerprint.matchSingle().method.apply {
            addInstructions(
                0,
                listOf(
                    BuilderInstruction21c(
                        Opcode.NEW_INSTANCE,
                        0,
                        ImmutableTypeReference(EXTENSION_CLASS),
                    ),
                    BuilderInstruction35c(
                        Opcode.INVOKE_DIRECT,
                        1,
                        0,
                        0,
                        0,
                        0,
                        0,
                        ImmutableMethodReference(
                            EXTENSION_CLASS,
                            "<init>",
                            emptyList(),
                            Type.void,
                        ),
                    ),
                    BuilderInstruction35c(
                        Opcode.INVOKE_VIRTUAL,
                        2,
                        p0Register,
                        0,
                        0,
                        0,
                        0,
                        OkHttpClient.Builder.AddInterceptorFingerprint
                            .matchSingle()
                            .originalMethod,
                    ),
                ),
            )
        }
    }
}
