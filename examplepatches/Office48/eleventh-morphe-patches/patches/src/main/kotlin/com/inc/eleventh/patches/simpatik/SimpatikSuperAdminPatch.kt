package com.inc.eleventh.patches.simpatik

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.inc.eleventh.patches.shared.Constants

private const val SUPER_ADMIN_VALUE = "YA"
private const val SUPER_ADMIN_KEY = "spSuperAdmin"

val simpatikSuperAdminPatch = bytecodePatch(
    name = "Super Admin Bypass",
    description = "Paksa getSuperAdmin() mengembalikan \"YA\" dan ganti hasil " +
        "SharedPreferences.getString(\"spSuperAdmin\") menjadi \"YA\".",
    default = false
) {
    compatibleWith(Constants.COMPATIBILITY_SIMPATIK)

    execute {
        // ── 1) getSuperAdmin()Ljava/lang/String; → return "YA" ──────────
        // Setara MATCH_REPLACE pertama pada APK Editor.
        // Class dicari lewat nama yang berakhiran "LoginResponseModel;"
        // karena package-nya tidak di-hardcode di patch lama.
        runCatching {
            var hooked = 0
            classDefForEach { classDef ->
                if (!classDef.type.endsWith("LoginResponseModel;")) return@classDefForEach

                val mutableClass = mutableClassDefBy(classDef.type)
                val method = mutableClass.methods.firstOrNull {
                    it.name == "getSuperAdmin" &&
                        it.returnType == "Ljava/lang/String;" &&
                        it.parameterTypes.isEmpty()
                } ?: return@classDefForEach

                val impl = method.implementation
                    ?: error("getSuperAdmin() tidak punya body di ${classDef.type}")

                // Ganti body: 'const-string v0, "YA"' + 'return-object v0'.
                // Tidak ada try/catch di getter ini, jadi aman di-clear.
                method.removeInstructions(0, impl.instructions.size)
                method.addInstructions(
                    0,
                    """
                    const-string v0, "$SUPER_ADMIN_VALUE"
                    return-object v0
                    """.trimIndent()
                )
                hooked++
                println("[SuperAdmin] getSuperAdmin() di ${classDef.type} → \"$SUPER_ADMIN_VALUE\"")
            }

            if (hooked == 0) {
                println("[SuperAdmin] getSuperAdmin() tidak ditemukan (mungkin versi app berbeda)")
            }
        }.onFailure { e ->
            println("[SuperAdmin] GAGAL patch getSuperAdmin: ${e::class.simpleName}: ${e.message}")
        }

        // ── 2) getString("spSuperAdmin") → "YA" ─────────────────────────
        // Setara MATCH_REPLACE kedua pada APK Editor.
        // Alur: const-string "spSuperAdmin" → invoke-interface
        // SharedPreferences.getString → move-result-object.
        // Kita ganti move-result-object menjadi const-string "YA"
        // pada register yang sama, sehingga tidak perlu menghapus
        // invoke-interface (menghapusnya berisiko merusak stack verifier
        // jika ada argumen lain di register sebelum move-result).
        runCatching {
            var hooked = 0
            val classes = classDefByStrings(SUPER_ADMIN_KEY)

            classes.forEach { classDef ->
                val mutableClass = mutableClassDefBy(classDef.type)
                mutableClass.methods.forEach { method ->
                    val impl = method.implementation ?: return@forEach
                    val instructions = impl.instructions.toList()

                    var i = 0
                    while (i < instructions.size) {
                        val insn = instructions[i]
                        if (insn.opcode == Opcode.CONST_STRING) {
                            val strRef = (insn as? ReferenceInstruction)?.reference as? StringReference
                            if (strRef?.string == SUPER_ADMIN_KEY) {
                                // Cari invoke-interface SharedPreferences.getString
                                var j = i + 1
                                var invokeIndex = -1
                                while (j < instructions.size) {
                                    val insn2 = instructions[j]
                                    if (insn2.opcode == Opcode.INVOKE_INTERFACE) {
                                        val methodRef = (insn2 as? ReferenceInstruction)
                                            ?.reference as? MethodReference
                                        if (methodRef?.name == "getString" &&
                                            methodRef.definingClass ==
                                                "Landroid/content/SharedPreferences;"
                                        ) {
                                            invokeIndex = j
                                            break
                                        }
                                    }
                                    // Batasi pencarian agar tidak lari ke method call lain
                                    if (insn2.opcode == Opcode.RETURN_OBJECT ||
                                        insn2.opcode == Opcode.RETURN_VOID
                                    ) break
                                    j++
                                }

                                if (invokeIndex != -1) {
                                    // Cari move-result-object setelah invoke
                                    var k = invokeIndex + 1
                                    var moveResultIndex = -1
                                    while (k < instructions.size) {
                                        val insn3 = instructions[k]
                                        if (insn3.opcode == Opcode.MOVE_RESULT_OBJECT) {
                                            moveResultIndex = k
                                            break
                                        }
                                        k++
                                    }

                                    if (moveResultIndex != -1) {
                                        val register = (instructions[moveResultIndex]
                                            as OneRegisterInstruction).registerA
                                        method.replaceInstruction(
                                            moveResultIndex,
                                            "const-string v$register, \"$SUPER_ADMIN_VALUE\""
                                        )
                                        hooked++
                                        println(
                                            "[SuperAdmin] getString(\"$SUPER_ADMIN_KEY\") di " +
                                                "${classDef.type}->${method.name} → \"$SUPER_ADMIN_VALUE\""
                                        )
                                        i = moveResultIndex // lompati sisa blok
                                        continue
                                    }
                                }
                            }
                        }
                        i++
                    }
                }
            }

            if (hooked == 0) {
                println("[SuperAdmin] getString(\"$SUPER_ADMIN_KEY\") tidak ditemukan")
            }
        }.onFailure { e ->
            println("[SuperAdmin] GAGAL patch spSuperAdmin: ${e::class.simpleName}: ${e.message}")
        }
    }
}