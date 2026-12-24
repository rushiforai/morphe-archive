package com.inc.eleventh.patches.simpatik

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.inc.eleventh.patches.shared.Constants

@Suppress("unused")
val simpatikDeviceSyncPatch = patch(
    name = "Simpatik Device Sync",
    description = "Sync data perangkat terdaftar dari server saat MainActivity dibuka, " +
        "lalu inject ke HashMap request presensi (createPresensiRequest).",
    default = false, // biar user aktifkan sadar; lokasi spoof tetap default terpisah
) {
    compatibleWith(Constants.COMPATIBILITY_SIMPATIK)
    extendWith("extensions/extension.mpe")

    execute {
        var hooks = 0

        // 1) MainActivity.onPostResume → sync setelah runSecurityChecks lolos
        runCatching {
            val mainClass = mutableClassDefBy("Lid/rafly/simpatikmobile/Activity/MainActivity;")
            val onPostResume = mainClass.methods.firstOrNull {
                it.name == "onPostResume" &&
                    it.parameterTypes.isEmpty() &&
                    it.returnType == "V"
            } ?: error("MainActivity.onPostResume tidak ditemukan")

            val instructions = onPostResume.implementation?.instructions?.toList()
                ?: error("onPostResume implementation kosong")

            /*
            * Pola asli:
            *   invoke-direct {p0}, runSecurityChecks()Z
            *   move-result v0
            *   if-eqz v0, :cond_0
            *   invoke-direct {p0}, cekCredential()V
            *   :cond_0
            *   return-void
            *
            * Kita sisipkan sync tepat SEBELUM cekCredential (hanya jika checks lolos).
            */
            val cekCredentialIndex = instructions.indexOfFirst { instruction ->
                if (instruction.opcode != Opcode.INVOKE_DIRECT &&
                    instruction.opcode != Opcode.INVOKE_DIRECT_RANGE
                ) return@indexOfFirst false
                val ref = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                    ?: return@indexOfFirst false
                ref.definingClass == "Lid/rafly/simpatikmobile/Activity/MainActivity;" &&
                    ref.name == "cekCredential" &&
                    ref.parameterTypes.isEmpty()
            }
            if (cekCredentialIndex < 0) error("cekCredential call tidak ditemukan di onPostResume")

            onPostResume.addInstructions(
                cekCredentialIndex,
                """
                invoke-static {p0}, ${Constants.DEVICE_SYNC_CLASS_DESCRIPTOR}->sync(Landroid/content/Context;)V
                """.trimIndent(),
            )
            hooks++
            println("[DeviceSync] sync di-hook di onPostResume sebelum cekCredential")
        }.onFailure {
            println("[DeviceSync] MainActivity hook gagal: ${it.message}")
        }

        // ── 2) createPresensiRequest → injectDeviceData sebelum return ────
        runCatching {
            val presensiClass = mutableClassDefBy("Lid/rafly/simpatikmobile/Activity/PresensiActivity;")
            val method = presensiClass.methods.firstOrNull {
                it.name == "createPresensiRequest" &&
                    it.parameterTypes.size == 1 &&
                    it.parameterTypes[0].toString() == "Landroid/location/Location;"
            } ?: error("createPresensiRequest tidak ditemukan")

            val instructions = method.implementation?.instructions?.toList()
                ?: error("implementation kosong")

            val returnIndex = instructions.indexOfLast { it.opcode == Opcode.RETURN_OBJECT }
            if (returnIndex < 0) error("return-object tidak ditemukan")

            val mapReg = (instructions[returnIndex] as? OneRegisterInstruction)?.registerA
                ?: error("register return-object tidak terbaca")

            method.addInstructions(
                returnIndex,
                """
                invoke-static {v$mapReg}, ${Constants.DEVICE_SYNC_CLASS_DESCRIPTOR}->injectDeviceData(Ljava/util/HashMap;)V
                """.trimIndent(),
            )
            hooks++
            println("[DeviceSync] injectDeviceData di-hook di createPresensiRequest (v$mapReg)")
        }.onFailure {
            println("[DeviceSync] createPresensiRequest hook gagal: ${it.message}")
        }

        println("[DeviceSync] total hooks=$hooks")
        if (hooks == 0) {
            println("[DeviceSync] Peringatan: tidak ada hook yang berhasil dipasang.")
        }
    }
}