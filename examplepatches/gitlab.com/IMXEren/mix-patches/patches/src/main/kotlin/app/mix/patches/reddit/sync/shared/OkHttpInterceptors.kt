/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.patches.reddit.sync.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.util.indexOfFirstInstructionOrThrow
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/**
 * Passes the OkHttp client builder the method creates through the extension class's
 * `install(OkHttpClient$Builder)`, which adds its interceptors. Defaults to Sync's shared client.
 */
internal fun installOkHttpInterceptor(
    extensionClass: String,
    clientMethod: MutableMethod = CreateOkHttpClientFingerprint.method,
) = clientMethod.apply {
    val index = indexOfFirstInstructionOrThrow {
        getReference<MethodReference>()?.toString() == "Lokhttp3/OkHttpClient\$Builder;-><init>()V"
    }
    val register = getInstruction<FiveRegisterInstruction>(index).registerC
    addInstructions(
        index + 1,
        "invoke-static {v$register}, $extensionClass->install(Lokhttp3/OkHttpClient\$Builder;)Lokhttp3/OkHttpClient\$Builder;",
    )
}
