// From Piracola/Pixiv-Patched v1.9.4 (https://github.com/Piracola/Pixiv-Patched), GPL-3.0.
// Modified for SledgeSune patches since 2026-12-25.
package app.sledgesune.patches.pixiv.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/** Calls the extension class [installer]'s `install(OkHttpClient.Builder)` for every HTTP client the app creates. */
internal fun BytecodePatchContext.installInterceptor(installer: String) {
    val clientClass = mutableClassDefBy("Lokhttp3/OkHttpClient;")

    val constructor = clientClass.methods.first {
        it.name == "<init>" &&
            it.parameterTypes.size == 1 &&
            it.parameterTypes[0].toString() == "Lokhttp3/OkHttpClient\$Builder;"
    }

    val instructions = constructor.implementation?.instructions
        ?: error("OkHttpClient.<init>(Builder) has no body")

    val superCallIndex = instructions.indexOfFirst { instruction ->
        (instruction as? ReferenceInstruction)?.reference
            .let { it is MethodReference && it.name == "<init>" && it.definingClass == "Ljava/lang/Object;" }
    }
    check(superCallIndex >= 0) { "OkHttpClient.<init>(Builder): super() call not found" }

    constructor.addInstructions(
        superCallIndex + 1,
        "invoke-static {p1}, $installer->install(Lokhttp3/OkHttpClient\$Builder;)V"
    )
}
