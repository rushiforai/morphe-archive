package app.morphe.patches.happymod

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.shared.misc.smali.descriptor
import app.morphe.patcher.util.returnEarly

// Residuos de telemetria/ads que o network_security_config nao para de discar
// (gate de trafego 2026-12-12, modo Pcapdroid: PASS do classificador, mas dois
// SDKs ainda tentavam conectar -- o NSC barra o TLS, nao a tentativa):
//
// 1) Bangcle bsdk: com.bsdk.stime.STimeReportUtil.report/sendOnce fazem POST para
//    https://bugreport.bangcle.com/bug/report (HttpURLConnection). No-op nos dois
//    metodos mata a fonte sem tocar em quem chama.
// 2) OpenMediation: LaunchActivity/JumpProtocolActivity chamam OmAds.isInit() e,
//    se falso, inicializam via La7/a.h() -- dai as tentativas a om-server.btc42.com.
//    Forcar isInit() == true faz o app pular a inicializacao; sao os unicos dois
//    usos de OmAds no codigo do app.
//
// As classes vivem nos dexes dumpados (extensao), por isso este patch depende
// dos patches de unpack. Ver IA-Tools\docs\happymod-notes.md (secao de trafego).
//
// Sem `name`: parte da remocao de ads/trackers dos patches visiveis.
@Suppress("unused")
internal val happyModResidualSdkPatch = bytecodePatch {
    compatibleWith(HAPPYMOD_COMPATIBILITY)
    dependsOn(happyModUnpackDexPatch, happyModUnpackResourcesPatch)

    execute {
        fun methodByDescriptor(classDescriptor: String, methodDescriptor: String): MutableMethod {
            val cls = try {
                mutableClassDefBy(classDescriptor)
            } catch (e: Exception) {
                throw PatchException("HappyMod: classe $classDescriptor não encontrada nos dexes: ${e.message}")
            }
            return cls.methods.firstOrNull { descriptor(it) == methodDescriptor }
                ?: throw PatchException("HappyMod: método $methodDescriptor não encontrado.")
        }

        methodByDescriptor(
            "Lcom/bsdk/stime/STimeReportUtil;",
            "Lcom/bsdk/stime/STimeReportUtil;->report(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V",
        ).returnEarly()

        methodByDescriptor(
            "Lcom/bsdk/stime/STimeReportUtil;",
            "Lcom/bsdk/stime/STimeReportUtil;->sendOnce(Ljava/lang/String;Lcom/bsdk/stime/STCallBack;)V",
        ).returnEarly()

        methodByDescriptor(
            "Lcom/openmediation/sdk/OmAds;",
            "Lcom/openmediation/sdk/OmAds;->isInit()Z",
        ).returnEarly(true)
    }
}
