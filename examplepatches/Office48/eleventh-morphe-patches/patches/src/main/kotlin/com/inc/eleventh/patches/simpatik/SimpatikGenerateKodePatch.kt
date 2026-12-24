package com.inc.eleventh.patches.simpatik

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.mutableClassDefBy
import com.inc.eleventh.patches.shared.Constants

private const val GENERATE_KODE_TYPE =
    "Lid/rafly/simpatikmobile/Activity/GenerateKodeActivity;"

// Helper NIP yang di APK saat ini. Kalau obfuscation berubah di versi
// lain, sesuaikan string ini. Format: "<class>;-><method>(<params>)<ret>"
private const val NIP_HELPER_CALL =
    "Lbq;->w(Landroid/widget/EditText;Ljava/util/HashMap;Ljava/lang/String;)V"

val simpatikGenerateKodePatch = bytecodePatch(
    name = "Generate Kode Bypass",
    description = "Paksa parameter generate kode: super_admin=YA, " +
        "admin_opd/korwilcam/super_user/is_generate/is_puskesmas=TIDAK, " +
        "created_by/unker/unkersub=spasi. NIP tetap diambil dari EditText.",
    default = false
) {
    compatibleWith(Constants.COMPATIBILITY_SIMPATIK)

    execute {
        runCatching {
            val clazz = mutableClassDefBy(GENERATE_KODE_TYPE)
            val method = clazz.methods.firstOrNull {
                it.name == "generateKode" &&
                    it.returnType == "V" &&
                    it.parameterTypes.isEmpty()
            } ?: error("generateKode()V tidak ditemukan di $GENERATE_KODE_TYPE")

            val impl = method.implementation
                ?: error("generateKode()V tidak punya body")

            method.removeInstructions(0, impl.instructions.size)
            method.addInstructions(
                0,
                """
                const-string v0, "Proses generate kode Simpatik Mobile ..."
                invoke-virtual {p0, v0}, Lid/rafly/simpatikmobile/Core/CoreActivity;->showLoading(Ljava/lang/String;)V
                new-instance v0, Ljava/util/HashMap;
                invoke-direct {v0}, Ljava/util/HashMap;-><init>()V
                iget-object v1, p0, Lid/rafly/simpatikmobile/Activity/GenerateKodeActivity;->v:Lid/rafly/simpatikmobile/databinding/ActivityGenerateKodeBinding;
                iget-object v1, v1, Lid/rafly/simpatikmobile/databinding/ActivityGenerateKodeBinding;->etNIP:Landroid/widget/EditText;
                const-string v2, "nip"
                invoke-static {v1, v0, v2}, $NIP_HELPER_CALL
                const-string v1, "created_by"
                const-string v2, " "
                invoke-virtual {v0, v1, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                const-string v1, "unker"
                const-string v2, " "
                invoke-virtual {v0, v1, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                const-string v1, "unkersub"
                const-string v2, " "
                invoke-virtual {v0, v1, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                const-string v1, "super_admin"
                const-string v2, "YA"
                invoke-virtual {v0, v1, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                const-string v1, "admin_opd"
                const-string v2, "TIDAK"
                invoke-virtual {v0, v1, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                const-string v1, "korwilcam"
                const-string v2, "TIDAK"
                invoke-virtual {v0, v1, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                const-string v1, "super_user"
                const-string v2, "TIDAK"
                invoke-virtual {v0, v1, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                const-string v1, "is_generate"
                const-string v2, "TIDAK"
                invoke-virtual {v0, v1, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                const-string v1, "is_puskesmas"
                const-string v2, "TIDAK"
                invoke-virtual {v0, v1, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                invoke-static {}, Lid/rafly/simpatikmobile/Core/App;->getContext()Landroid/content/Context;
                move-result-object v1
                const-class v2, Lid/rafly/simpatikmobile/Service/Repo;
                invoke-static {v1, v2}, Lid/rafly/simpatikmobile/Service/Api;->createService(Landroid/content/Context;Ljava/lang/Class;)Ljava/lang/Object;
                move-result-object v1
                check-cast v1, Lid/rafly/simpatikmobile/Service/Repo;
                invoke-interface {v1, v0}, Lid/rafly/simpatikmobile/Service/Repo;->generateKode(Ljava/util/Map;)Lretrofit2/Call;
                move-result-object v0
                new-instance v1, Lid/rafly/simpatikmobile/Activity/GenerateKodeActivity$1;
                invoke-direct {v1, p0}, Lid/rafly/simpatikmobile/Activity/GenerateKodeActivity$1;-><init>(Lid/rafly/simpatikmobile/Activity/GenerateKodeActivity;)V
                invoke-interface {v0, v1}, Lretrofit2/Call;->enqueue(Lretrofit2/Callback;)V
                return-void
                """.trimIndent()
            )
            println("[GenerateKode] patched: super_admin=YA, lainnya=TIDAK")
        }.onFailure { e ->
            println("[GenerateKode] GAGAL: ${e::class.simpleName}: ${e.message}")
        }
    }
}