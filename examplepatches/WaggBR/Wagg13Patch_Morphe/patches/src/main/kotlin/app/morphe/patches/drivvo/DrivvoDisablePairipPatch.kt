package app.morphe.patches.drivvo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

// ============================================================================
// Patch essencial OCULTO (sem `name`): sem ele o APK reassinado pelo Morphe
// morre na abertura — SIGSEGV em libpairipcore.so (confirmado no Moto G6 Play
// em 2026-12-11, com e sem SpoofSignature) e, se passar, a checagem de licença
// manda o usuário para a Play Store. Regra do repo (patcher-notes §19): fix de
// assinatura/instalação é obrigatório -> patch sem name, via dependsOn().
//
// Ordem real no Drivvo 14.3 (jadx do base.apk, manifest declara
// android:name="com.pairip.application.Application"):
//   AppApplication.<clinit> -> StartupLauncher.launch() -> VMRunner.invoke()
//                          -> libpairipcore.so  <- SIGSEGV em APK reassinado
//   Application.attachBaseContext -> SignatureCheck.verifyIntegrity() (lança
//                          SignatureTamperedException se o certificado difere)
//                          -> LicenseClient.checkLicense() (exige instalador
//                          com.android.vending; falha -> tela da Play Store)
//
// O VM nativo lê o certificado direto do APK (signing block), então o proxy de
// PackageManager do SpoofSignature NÃO o engana: testado no Moto G6 Play em
// 2026-12-11, mesmo SIGSEGV no mesmo pc. A única forma é não iniciar o VM —
// padrão do RastreioCorreiosDisablePairipPatch deste repo (mesma ordem medida
// no aparelho) e das referências (kareemlukitomo DisableTwitterPairIpPatch).
// O SpoofSignature continua no patch por causa do lado Java/servidor
// (validaAssinaturaPirata e leitores de PackageInfo.signatures).
//
// Custo: os campos estáticos "hoisted" que o VM preencheria ficam null e os
// ~22 métodos virtualizados (VMRunner.invoke) não executam. Os crashes de boot
// por campo null são corrigidos caso a caso neste patch, sempre com o valor
// real recuperado do DEX embutido nos assets PairIP ou do SDK (ver logcat).
// ============================================================================

private object PairIpStartupFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/StartupLauncher;",
    name = "launch",
    returnType = "V",
    parameters = listOf(),
)

private object PairIpSignatureCheckFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/SignatureCheck;",
    name = "verifyIntegrity",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
)

private object PairIpCheckLicenseFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "checkLicense",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
)

/**
 * Inicializa um campo String "hoisted" (que o VM preencheria) com o valor real,
 * criando o <clinit> da classe dona se ela não tiver um. Cada par é confirmado
 * no aparelho: o crash mostra o sget-object, e o valor vem do uso no SDK
 * (mesma string aparece como literal em outro ponto do mesmo SDK no dex).
 */
private fun MutableClass.initHoistedString(field: String, value: String) {
    val clinit = methods.firstOrNull { it.name == "<clinit>" && it.parameterTypes.isEmpty() }
    val body = """
        const-string v0, "$value"
        sput-object v0, $type->$field:Ljava/lang/String;
    """.trimIndent()
    if (clinit != null) {
        clinit.addInstructions(0, body)
    } else {
        val method = app.morphe.patcher.util.proxy.mutableTypes.MutableMethod(
            ImmutableMethod(
                type,
                "<clinit>",
                emptyList(),
                "V",
                AccessFlags.STATIC.value or AccessFlags.CONSTRUCTOR.value,
                null,
                null,
                MutableMethodImplementation(1),
            ),
        ).apply { addInstructions(0, "$body\nreturn-void") }
        methods.add(method)
    }
}

/** `fe3.doInBackground` é stub do VM (programa ZWt3gpSyKkx1qarM). */
private object Fe3DoInBackgroundFingerprint : Fingerprint(
    definingClass = "Lfe3;",
    name = "doInBackground",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("[Ljava/lang/Object;"),
)


/** `lm0.a()` monta o WsDispositivo do `versao/android` (plano em maiúsculas). */
private object DeviceInfoFingerprint : Fingerprint(
    definingClass = "Llm0;",
    name = "a",
    returnType = "Lbr/com/ctncardoso/ctncar/ws/model/models/WsDispositivo;",
    parameters = listOf(),
)

/** `yn2.s0()` monta o card de assinatura (selo/botão de renovação). */
private object PlanCardFingerprint : Fingerprint(
    definingClass = "Lyn2;",
    name = "s0",
    returnType = "V",
    parameters = listOf(),
)

// `VMRunner.invoke` é o gargalo de TODOS os stubs virtualizados: cada
// programa roda no nativo (libpairipcore), que valida o certificado e
// derruba o processo (SIGSEGV) no APK reassinado — inclusive em thread de
// coroutine (DefaultDispatch, ex.: Worker periódico AlterarTema). Retornar
// null aqui neutraliza todos os stubs de uma vez sem executar o nativo.
private object PairipVmInvokeFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/VMRunner;",
    name = "invoke",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/String;", "[Ljava/lang/Object;"),
)

// Workers virtualizados: doWork()Lo22; (ListenableWorker.Result). Com o
// invoke retornando null, o WorkManager receberia null — devolver o
// Result.Success (n22) diretamente em cada um.
private object AlterarTemaFingerprint : Fingerprint(
    definingClass = "Lbr/com/ctncardoso/ctncar/inc/worker/AlterarTema;",
    name = "doWork",
    returnType = "Lo22;",
    parameters = listOf(),
)

private object LembretesWidgetWorkFingerprint : Fingerprint(
    definingClass = "Lbr/com/ctncardoso/ctncar/widget/LembretesWidgetWork;",
    name = "doWork",
    returnType = "Lo22;",
    parameters = listOf(),
)

private object DiagnosticsWorkerFingerprint : Fingerprint(
    definingClass = "Landroidx/work/impl/workers/DiagnosticsWorker;",
    name = "doWork",
    returnType = "Lo22;",
    parameters = listOf(),
)

// `zl7.g()` dispara o POST versao/android (payload WsDispositivo sem token).
private object VersionCheckFingerprint : Fingerprint(
    definingClass = "Lzl7;",
    name = "g",
    returnType = "V",
    parameters = listOf(),
)

// Telemetria identificável: k7.b() é o setUserId do Crashlytics (case 17 do
// Runnable postado por z52.a0 com o idWeb); op6.a() despacha setUserId/
// setUserProperty do Analytics (va7/AppMeasurement). vg9.{k,m,j,l,f,e} são os
// reportes de erro/rede do app ao Firebase. Neutralizar os três canais corta o
// vínculo conta<->crash/telemetria no Firebase do desenvolvedor (conta banida
// em 2026-12-23 após a janela de crashes dos builds iniciais).
private object CrashlyticsUserIdFingerprint : Fingerprint(
    definingClass = "Lk7;",
    name = "b",
    returnType = "V",
    parameters = listOf(),
)

private object AnalyticsDispatchFingerprint : Fingerprint(
    definingClass = "Lop6;",
    name = "a",
    returnType = "V",
    parameters = listOf(),
)

private object Vg9KFingerprint : Fingerprint(
    definingClass = "Lvg9;",
    name = "k",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Ljava/lang/String;", "Ljava/lang/Throwable;"),
)

private object Vg9MFingerprint : Fingerprint(
    definingClass = "Lvg9;",
    name = "m",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Ljava/lang/String;", "Ljava/lang/Throwable;"),
)

private object Vg9JFingerprint : Fingerprint(
    definingClass = "Lvg9;",
    name = "j",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Ljava/lang/String;", "Ljava/lang/String;"),
)

private object Vg9LFingerprint : Fingerprint(
    definingClass = "Lvg9;",
    name = "l",
    returnType = "V",
    parameters = listOf(
        "Landroid/content/Context;",
        "Ljava/lang/String;",
        "Ljava/io/IOException;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
    ),
)

private object Vg9FFingerprint : Fingerprint(
    definingClass = "Lvg9;",
    name = "f",
    returnType = "V",
    parameters = listOf(
        "Landroid/content/Context;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Z",
        "Ljava/lang/String;",
    ),
)

private object Vg9EFingerprint : Fingerprint(
    definingClass = "Lvg9;",
    name = "e",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Lez0;"),
)

/** `AppApplication.onCreate` chama por reflexão o Method hoisted do VM. */
private object AppOnCreateFingerprint : Fingerprint(
    definingClass = "Lbr/com/ctncardoso/ctncar/inc/AppApplication;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf(),
)

private const val APP_APPLICATION = "Lbr/com/ctncardoso/ctncar/inc/AppApplication;"

/** `StartActivity.onCreate` idem (Method hoisted CzKxbCEqiquGZ). */
private object StartActivityOnCreateFingerprint : Fingerprint(
    definingClass = "Lbr/com/ctncardoso/ctncar/StartActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)

/**
 * Menu "Mais opções" (`e52.z0()`): monta os itens da lista. O item
 * "Restaurar backup" (importação local de CSV de outros apps, incl. o
 * "Drivvo CSV") só entra se `ma9.d()` (bool DevUpload) for true — no build
 * release é false, então a tela existe mas é inalcançável. Forçar true só
 * neste call-site: virar o bool global desligaria o sync (`e.java` usa o
 * mesmo `ma9.d()` como condição de bloqueio).
 */
private object MenuBuilderFingerprint : Fingerprint(
    definingClass = "Le52;",
    name = "z0",
    returnType = "Ljava/util/ArrayList;",
    parameters = listOf(),
)

private const val START_ACTIVITY = "Lbr/com/ctncardoso/ctncar/StartActivity;"

// Sem `name`: dependência interna (AGENTS.md, "Patch selection").
@Suppress("unused")
val drivvoDisablePairipPatch = bytecodePatch {
    compatibleWith(DrivvoCompatibility.DRIVVO)

    execute {

        // Nunca executa programa do VM: retorno null encerra todos os stubs
        // virtualizados (receivers AsyncTasks etc.) sem tocar o nativo.
        PairipVmInvokeFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return-object v0
            """,
        )

        // Workers: sucesso direto (o invoke retornaria null, inválido p/ WM).
        val workerSuccess = """
            new-instance v0, Ln22;
            invoke-direct {v0}, Ln22;-><init>()V
            return-object v0
        """
        AlterarTemaFingerprint.method.addInstructions(0, workerSuccess)
        LembretesWidgetWorkFingerprint.method.addInstructions(0, workerSuccess)
        DiagnosticsWorkerFingerprint.method.addInstructions(0, workerSuccess)

        // Não inicia o VM nativo: é ele que derruba o APK reassinado (SIGSEGV).
        PairIpStartupFingerprint.method.addInstructions(0, "return-void")

        // Java nunca é alcançado no build reassinado sem o passo acima, mas
        // neutralize as duas entradas para não lançar nem abrir a Play Store.
        PairIpSignatureCheckFingerprint.method.addInstructions(0, "return-void")
        PairIpCheckLicenseFingerprint.method.addInstructions(0, "return-void")

        // Anti-detecção (conta de teste banida em 2026-12-23): nunca enviar o
        // WsDispositivo ao servidor. zl7.g() é o único disparador do
        // versao/android (abertura via i() é throttled a 10 dias, worker
        // diário e tela de atualização chamam o mesmo g()).
        VersionCheckFingerprint.method.addInstructions(0, "return-void")

        // Telemetria identificável: sem userId (Crashlytics/Analytics) e sem
        // os reportes do vg9, crash/network-failure não vincula mais a conta.
        CrashlyticsUserIdFingerprint.method.addInstructions(0, "return-void")
        AnalyticsDispatchFingerprint.method.apply {
            val impl = implementation ?: throw PatchException("op6.a() sem implementação")
            var replaced = 0
            for (index in impl.instructions.indices) {
                val instruction = impl.instructions[index]
                if (
                    (instruction.opcode == Opcode.INVOKE_INTERFACE ||
                        instruction.opcode == Opcode.INVOKE_INTERFACE_RANGE) &&
                    instruction.getReference<MethodReference>()?.name in setOf("setUserId", "setUserProperty")
                ) {
                    replaceInstruction(index, "nop")
                    replaced++
                }
            }
            if (replaced != 2) throw PatchException("Esperados setUserId+setUserProperty em op6.a(), foram $replaced")
        }
        Vg9KFingerprint.method.addInstructions(0, "return-void")
        Vg9MFingerprint.method.addInstructions(0, "return-void")
        Vg9JFingerprint.method.addInstructions(0, "return-void")
        Vg9LFingerprint.method.addInstructions(0, "return-void")
        Vg9FFingerprint.method.addInstructions(0, "return-void")
        Vg9EFingerprint.method.addInstructions(0, "return-void")

        // Restaurar backup local (CSV model) alcançável no menu: forçar true
        // só no teste do e52.z0() (única chamada ma9.d do método). Inserir o
        // const/4 logo após o move-result, antes do if-eqz.
        MenuBuilderFingerprint.method.apply {
            val impl = implementation ?: throw PatchException("e52.z0() sem implementação")
            val invokeIndex = impl.instructions.indexOfFirst { instruction ->
                instruction.opcode == Opcode.INVOKE_STATIC &&
                    instruction.getReference<MethodReference>()?.toString() ==
                    "Lma9;->d(Landroid/content/Context;)Z"
            }
            if (invokeIndex < 0) throw PatchException("Chamada ma9.d() não encontrada em e52.z0()")
            val resultRegister = getInstruction<OneRegisterInstruction>(invokeIndex + 1).registerA
            addInstructions(invokeIndex + 2, "const/4 v$resultRegister, 0x1")
        }

        // Endurecimento anti-detecção: o POST versao/android (sem token) leva a
        // tier de plano local (lm0.a: l7.c ? l7.q().toUpperCase() : "FREE").
        // Com o hook do unlock, reportaria sempre "PRO" sem compra — sinal
        // correlacionável no servidor. Trocar o resultado do l7.q() por "FREE"
        // (o toUpperCase seguinte mantém "FREE"). Bônus: plataforma do
        // WsDispositivo também é hoisted (null sem VM) — "Android", mesmo
        // literal dos outros DTOs.
        mutableClassDefBy("Landroidx/constraintlayout/helper/widget/pAYc/vYdDqABAomr;")
            .initHoistedString("XpDGFRE", "Android")
        DeviceInfoFingerprint.method.apply {
            val impl = implementation ?: throw PatchException("lm0.a() sem implementação")
            val invokeIndex = impl.instructions.indexOfFirst { instruction ->
                instruction.opcode == Opcode.INVOKE_STATIC &&
                    instruction.getReference<MethodReference>()?.toString() ==
                    "Ll7;->q(Landroid/content/Context;)Ljava/lang/String;"
            }
            if (invokeIndex < 0) throw PatchException("Chamada l7.q() não encontrada em lm0.a()")
            val resultRegister = getInstruction<OneRegisterInstruction>(invokeIndex + 1).registerA
            replaceInstruction(invokeIndex + 1, "const-string v$resultRegister, \"FREE\"")

            // Esvaziar os campos de hardware restantes (fabricante/modelo/
            // dimensoes/versaoAndroid/numeroVersao): o mesmo WsDispositivo vai
            // em contato/app e contato/importacao — sem eles, o payload vira
            // genérico (versao/package/versões/idioma) e não correlaciona o
            // aparelho. Inserir de trás p/ frente p/ não deslocar os índices.
            val hardwareFields = setOf("versaoAndroid", "numeroVersao", "fabricante", "modelo", "dimensoes")
            val targets = impl.instructions.withIndex()
                .filter { (_, instruction) ->
                    instruction.opcode == Opcode.IPUT_OBJECT &&
                        instruction.getReference<FieldReference>()?.name in hardwareFields
                }
                .map { (index, instruction) -> index to (instruction as TwoRegisterInstruction).registerA }
                .sortedByDescending { it.first }
            if (targets.size != hardwareFields.size) {
                throw PatchException("Esperados ${hardwareFields.size} iputs de hardware em lm0.a(), foram ${targets.size}")
            }
            targets.forEach { (index, register) ->
                addInstructions(index, "const-string v$register, \"\"")
            }
        }

        // Cosmético: card "Sua assinatura" lê a pref RenovacaoAutomatica duas
        // vezes em yn2.s0() para selo/botão; sem plano do servidor ela é false
        // e a tela mostra "RENOVAÇÃO DESLIGADA" + "REATIVAR RENOVAÇÃO" mesmo
        // com o plano PRO ativo pelos hooks. Forçar true só nesses dois
        // resultados (selo vira "renovação automática ativa" e o botão vira
        // "Gerenciar assinatura", como num assinante legítimo com renovação).
        PlanCardFingerprint.method.apply {
            val impl = implementation ?: throw PatchException("yn2.s0() sem implementação")
            // A chave é carregada uma vez e reutilizada nas duas chamadas;
            // rastrear por registrador (const-string -> registrador de destino).
            val stringByRegister = mutableMapOf<Int, String>()
            var replaced = 0
            for (index in impl.instructions.indices) {
                val instruction = impl.instructions[index]
                if (instruction.opcode == Opcode.CONST_STRING) {
                    val reg = (instruction as OneRegisterInstruction).registerA
                    val value = ((instruction as com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)
                        .reference as? com.android.tools.smali.dexlib2.iface.reference.StringReference)?.string
                    if (value != null) stringByRegister[reg] = value
                } else if (
                    instruction.opcode == Opcode.INVOKE_STATIC &&
                    instruction.getReference<MethodReference>()?.toString() ==
                    "Lge2;->f(Landroid/content/Context;Ljava/lang/String;)Z" &&
                    stringByRegister[(instruction as com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c).registerD] ==
                    "PlanoDrivvoServerRenovacaoAutomatica"
                ) {
                    val resultRegister = getInstruction<OneRegisterInstruction>(index + 1).registerA
                    replaceInstruction(index + 1, "const/4 v$resultRegister, 0x1")
                    replaced++
                }
            }
            if (replaced != 2) throw PatchException("Esperadas 2 leituras de RenovacaoAutomatica em yn2.s0(), foram $replaced")
        }

        // Hoisted fields lidos no boot (confirmados um a um no logcat do
        // Moto G6 Play; valor real = mesmo literal usado no SDK no mesmo dex).
        // 1) va7.<init> (AppMeasurement) faz Class.forName(NvFXbAMO) e o
        //    FirebaseInitProvider morria com NPE em Class.forName(null).
        // 2) bh0.g (CrashlyticsRegistrar) faz new File(dir, xBIUEIIkwdsC) para a
        //    pasta de settings (p31.c() monta settings.json dentro dela).
        val xcPnq = mutableClassDefBy("Landroidx/core/app/ensS/xcPnq;")
        xcPnq.initHoistedString("NvFXbAMO", "com.google.firebase.analytics.FirebaseAnalytics")
        xcPnq.initHoistedString("xBIUEIIkwdsC", "com.crashlytics.settings")
        // 3b) FragmentManager (d.b): chave do ActivityResultRegistry do contrato
        //     StartActivityForResult (p3 case 3), vizinha de
        //     "StartIntentSenderForResult"/"RequestPermissions" no mesmo método.
        xcPnq.initHoistedString("RlveaftH", "StartActivityForResult")

        // 3) x76.<clinit> monta a lista de eventos reservados do Firebase
        //    (jp1.m(... "_ug", CPyojboJOHEBAY.laCnROC, "_exp_set" ...)) e morria
        //    com NPE "at index 9" no ImmutableSet. O slot é um nome reservado
        //    curto do SDK (só bloqueia log do mesmo nome no analytics; o app
        //    não loga esse evento) — "_ud" é o nome do slot no SDK.
        mutableClassDefBy("Landroidx/media/zAbE/CPyojboJOHEBAY;")
            .initHoistedString("laCnROC", "_ud")

        // 3c) WorkSpecDao (or0.e case 8) lê a coluna required_network_type via
        //     pm5.c(..., cqDAnJII.QmJMAps); nome confirmado no CREATE TABLE
        //     `WorkSpec` (c64.java) entre backoff_on_system_interruptions e
        //     required_network_request.
        mutableClassDefBy("Landroid/support/v4/app/tcn/cqDAnJII;")
            .initHoistedString("QmJMAps", "required_network_type")

        // 3d) ai3.<clinit> (tabela de escapes do Gson/JsonWriter) monta
        //     "\\u00" + hex(i) para i<32; o prefixo é mQpVeKkODgs.szF.
        //     Valor escapado para o smali: "\\u00" no arquivo = string \u00.
        mutableClassDefBy("Lcom/google/android/gms/auth/blockstore/restorecredential/aR/mQpVeKkODgs;")
            .initHoistedString("szF", "\\\\u00")

        // 3e) ud3.<clinit> (mapas de unidades EN/RU/AR): galao_us/galao_imp usam
        //     SKIDsTGX.iRZao e galao_*_100km usam wEoDfCXfv.cGD. Sem eles, o
        //     s81.<clinit> (disparado no clique de LOGIN, LoginActivity.j0 ->
        //     s81.t) morria ao ordenar os valores com null. Valores pelo padrão
        //     do próprio mapa: "gal" (km_galao_us="km/gal") e "gal/100km"
        //     (l_100km="L/100km", galao_us_100milha="gal/100mi").
        mutableClassDefBy("Lcom/google/android/gms/location/HLxm/SKIDsTGX;")
            .initHoistedString("iRZao", "gal")
        mutableClassDefBy("Lcom/google/firebase/analytics/SwV/wEoDfCXfv;")
            .initHoistedString("cGD", "gal/100km")

        // 3f) Retrofit.Builder.baseUrl (ni.b) compara o último path segment com
        //     MOnSHS.PkjPLfcOyJ -> NPE em String.equals ao montar o cliente
        //     (si5.i), matando TODO login (E000221 -> erro_login genérico).
        //     No Retrofit original o literal é "" (segmento vazio da barra
        //     final de "https://api.drivvo.com/").
        mutableClassDefBy("Lcom/google/android/material/datepicker/uWsJ/MOnSHS;")
            .initHoistedString("PkjPLfcOyJ", "")

        // 3g) OkHttp HttpUrl.uri() (xl1.i) compila vYdDqABAomr.HyCnOWROuRVOCz
        //     para limpar username/password -> Pattern.compile(null) na thread
        //     do dispatcher, derrubando o login. No OkHttp original o literal
        //     é "[/@:]" (INVALID_USERNAME_PASSWORD_PATTERN).
        mutableClassDefBy("Landroidx/constraintlayout/helper/widget/pAYc/vYdDqABAomr;")
            .initHoistedString("HyCnOWROuRVOCz", "[/@:]")

        // 3h) k60.<clinit> é a blocklist de chaves públicas comprometidas do
        //     OkHttp (jd0.j rejeita se o SPKI do certificado estiver no set).
        //     Um dos hashes SHA-256 é rWPna.ODedxltJlWlmT (null -> tw0.m NPE na
        //     thread do dispatcher durante o handshake). Como é blocklist, um
        //     hash dummy válido (64 hex não correspondente) preserva a checagem.
        mutableClassDefBy("Lcom/google/android/gms/common/annotation/ZcP/rWPna;")
            .initHoistedString(
                "ODedxltJlWlmT",
                "0000000000000000000000000000000000000000000000000000000000000000",
            )

        // 3i) qk1.<clinit> (headers comuns do Cache do OkHttp) monta
        //     oh1(jLeyQhSOog.ryQTeVHRHItLsyc, "") entre "from" e "if-match" ->
        //     tw0.n(null) no handshake. Na lista do OkHttp o nome é "host".
        mutableClassDefBy("Landroidx/customview/view/NvH/jLeyQhSOog;")
            .initHoistedString("ryQTeVHRHItLsyc", "host")

        // 3j) dm0.b (39 CREATE INDEX do Room manual, cm0.f) tem 3 elementos
        //     hoisted null -> execSQL(null) na criação do banco (logo após o
        //     login OK, z52.H -> dm0.c). Reconstruídos dos schemas em cm0.f e
        //     da posição na série: TbAbastecimento/IdUnico (entre TbArquivo e
        //     TbDespesa_IdUnico), TbLembrete/IdUnico (entre Checklist e
        //     Conquista) e um índice válido em TbParcela/IdTabela (a série de
        //     IdVeiculo já cobre todas as tabelas com essa coluna; índice é
        //     só performance, qualquer coluna real é segura).
        mutableClassDefBy("Lcom/android/billingclient/api/XnZw/dtfuStumFdaEM;")
            .initHoistedString(
                "VHtBEFiMO",
                "CREATE INDEX IF NOT EXISTS parcela_idtabela_idx ON TbParcela (IdTabela);",
            )
        mutableClassDefBy("Landroidx/core/graphics/drawable/niyP/EWcuESrRPnOVCb;")
            .initHoistedString(
                "ndXCGxqCykWDa",
                "CREATE INDEX IF NOT EXISTS TbAbastecimento_IdUnico_idx ON TbAbastecimento (IdUnico);",
            )
        mutableClassDefBy("Landroid/support/v4/os/ZgX/kkISuXJKaqgx;")
            .initHoistedString(
                "mIKyEDy",
                "CREATE INDEX IF NOT EXISTS TbLembrete_IdUnico_idx ON TbLembrete (IdUnico);",
            )

        // 3k) SincronizacaoIntroducaoActivity.onResume registra receiver com
        //     addCategory(xHPoccBL.LCLGIm) -> intern() em null a cada abertura
        //     pós-login. O remetente (SyncService) e as outras activities usam
        //     o literal "android.intent.category.DEFAULT".
        mutableClassDefBy("Landroidx/work/ZtL/xHPoccBL;")
            .initHoistedString("LCLGIm", "android.intent.category.DEFAULT")

        // 3l) FirebaseApp.getInstance (z31.b) busca o app default pela chave
        //     kkISuXJKaqgx.EAbwbpNLetXiy; null -> "Default FirebaseApp is not
        //     initialized" em todo a41.a() (Crashlytics), inclusive no save do
        //     usuário logado (z52.a0, E000326). Nome padrão do FirebaseApp:
        //     "[DEFAULT]".
        mutableClassDefBy("Landroid/support/v4/os/ZgX/kkISuXJKaqgx;")
            .initHoistedString("EAbwbpNLetXiy", "[DEFAULT]")

        // 3m) UsuarioDTO: colunas hoisted. f() grava TokenValidade via
        //     mQpVeKkODgs.gBJNppPwGkR — null vira chave null no ContentValues e
        //     o insert falha em silêncio (return -1): TbUsuario vazia, H()
        //     devolve null e o sync nunca anda. p() lê UsoCorporativo
        //     (kkISuXJKaqgx.hGCCIrDZHd) e AdmLevel3 (KRwYrBQLyRdy.ZBDaVYNYnLYFoS)
        //     também hoisted. Literais dos campos vizinhos no mesmo arquivo.
        mutableClassDefBy("Lcom/google/android/gms/auth/blockstore/restorecredential/aR/mQpVeKkODgs;")
            .initHoistedString("gBJNppPwGkR", "TokenValidade")
        mutableClassDefBy("Landroid/support/v4/os/ZgX/kkISuXJKaqgx;")
            .initHoistedString("hGCCIrDZHd", "UsoCorporativo")
        mutableClassDefBy("Lcom/google/android/gms/auth/api/signin/internal/VP/KRwYrBQLyRdy;")
            .initHoistedString("ZBDaVYNYnLYFoS", "AdmLevel3")

        // 3n) Retrofit: o ramo @GET (vl1) passa o nome do método como campo
        //     hoisted CPyojboJOHEBAY.ZJfTaUvvkjEcQG em vez do literal "GET".
        //     Null -> "HTTP method annotation is required for method e84.a" e
        //     todo GET (configuracao/sync) morre; POST (login) funcionava.
        mutableClassDefBy("Landroidx/media/zAbE/CPyojboJOHEBAY;")
            .initHoistedString("ZJfTaUvvkjEcQG", "GET")

        // 3o) Colunas hoisted dos DTOs do banco local (arrays e() de colunas e
        //     chaves de f()/p()): sem elas as queries montam SQL com null
        //     (getColumnIndex -> -1, UPDATE ... SET null=?) e todo sync por
        //     tabela falha em silêncio. Valores inferidos pela posição no
        //     array vs. CREATE TABLE (cm0.f/onCreate) e pelo par f()<->p() do
        //     mesmo campo (literais no outro lado). Padrão de data do zc9.g:
        //     mesmo literal de zc9.f/h.
        mutableClassDefBy("Landroidx/media/zAbE/CPyojboJOHEBAY;")
            .initHoistedString("BPaLgQWurXjhniJ", "IdCombustivelDois")
        mutableClassDefBy("Landroidx/work/impl/workers/hQg/wHfrkXbrlS;")
            .initHoistedString("UKtMpSR", "IdArquivoWeb")
        mutableClassDefBy("Landroid/support/v4/app/tcn/cqDAnJII;")
            .initHoistedString("RNwzYSkKKA", "IdChecklistWeb")
        mutableClassDefBy("Lcom/google/android/gms/ads/internal/adaptersettings/cR/otKUVU;")
            .initHoistedString("pGUPHGSdAFvOC", "CnhCategoria")
        mutableClassDefBy("Lcom/google/android/gms/auth/api/signin/internal/VP/KRwYrBQLyRdy;")
            .initHoistedString("mlj", "Valor")
        mutableClassDefBy("Lcom/android/billingclient/api/XnZw/wNSoFW;")
            .initHoistedString("Ojo", "IdLocalOrigem")
        mutableClassDefBy("Lcom/google/android/gms/common/annotation/ZcP/rWPna;")
            .initHoistedString("zvjlj", "ValorDistancia")
        mutableClassDefBy("Lbr/com/ctncardoso/ctncar/qh/WKTdZpEid;")
            .initHoistedString("DQntAVgzlW", "IdUnico")
        mutableClassDefBy("Lbr/com/ctncardoso/ctncar/qh/TBhqOPt;")
            .initHoistedString("KkWJYPfvxls", "Valor")
        mutableClassDefBy("Lcom/google/firebase/analytics/SwV/wEoDfCXfv;")
            .initHoistedString("ojoJEnLIMJFqy", "Nome")
        mutableClassDefBy("Lcom/google/android/gms/internal/mlkit_vision_text_bundled_common/wea/SubOWJyjcQEfIp;")
            .initHoistedString("axXzZnMnJFcws", "IdVeiculo")
        mutableClassDefBy("Landroid/support/v4/os/ZgX/kkISuXJKaqgx;")
            .initHoistedString("nbqejbNrRtWryw", "LembreteHoraNotificacao")
        mutableClassDefBy("Landroid/support/v4/os/ZgX/kkISuXJKaqgx;")
            .initHoistedString("Osd", "IdUnico")
        mutableClassDefBy("Landroid/support/v4/os/ZgX/kkISuXJKaqgx;")
            .initHoistedString("JREHA", "Ativo")
        mutableClassDefBy("Lcom/android/billingclient/api/XnZw/wNSoFW;")
            .initHoistedString("fIAOGtzt", "Permissoes")
        mutableClassDefBy("Lcom/google/android/gms/common/internal/safeparcel/Ajq/lkSBfFTV;")
            .initHoistedString("LjZFvMBY", "IdCombustivelEmpresa")
        mutableClassDefBy("Landroid/support/v4/app/tcn/cqDAnJII;")
            .initHoistedString("gDTLvNbDoomGPs", "MediaSeparada")
        mutableClassDefBy("Landroid/support/v4/app/tcn/cqDAnJII;")
            .initHoistedString("dBTXlfdeZuurKX", "LembreteDias")
        mutableClassDefBy("Landroidx/core/graphics/drawable/niyP/EWcuESrRPnOVCb;")
            .initHoistedString("yQePV", "Ativo")
        mutableClassDefBy("Lbr/com/ctncardoso/ctncar/qh/WKTdZpEid;")
            .initHoistedString("Wqv", "Odometro")
        mutableClassDefBy("Landroidx/constraintlayout/helper/widget/pAYc/vYdDqABAomr;")
            .initHoistedString("upquIJBTFRdvbLz", "Eventos")
        mutableClassDefBy("Lcom/google/android/material/internal/xlH/OypxbbBQvnfvIo;")
            .initHoistedString("GzBkjjCXp", "yyyy-MM-dd HH:mm:ss")

        // 3p) yo1.q (DAO genérico, lista por veículo) monta o WHERE com
        //     jLeyQhSOog.jmmxCR entre a coluna Web duas vezes; os métodos
        //     irmãos (yo1 linhas 158/360) usam o literal " IS NULL OR ".
        mutableClassDefBy("Landroidx/customview/view/NvH/jLeyQhSOog;")
            .initHoistedString("jmmxCR", " IS NULL OR ")

        // 3q) Proto do BillingClient (w19, ClientInitializationLogger): o array
        //     de nomes de campo do schema (protobuf-lite) tem dois elementos
        //     hoisted — entre "zzk" e "zzm" falta "zzl"; entre "zzn" e "zzp"
        //     falta "zzo" (os únicos campos declarados em w19 não citados como
        //     literal). Sem eles, getDeclaredField(null) derruba o
        //     InicioActivity na criação do BillingClient.
        mutableClassDefBy("Landroidx/appcompat/widget/Qs/gxpwBCsnKoQx;")
            .initHoistedString("XzDJsrlupJO", "zzl")
        mutableClassDefBy("Lcom/android/billingclient/api/XnZw/dtfuStumFdaEM;")
            .initHoistedString("fyyfBWMnHUnt", "zzo")

        // 3s) v71.a (normalização de categorias de despesa/serviço, chamada
        //     pela aba "Lembretes" via ge2.a/ge2.r -> v02.n0 -> bp0.D) usa
        //     wNSoFW.HePqzErXmn como replacement de
        //     replaceAll("\\s*\\([^)]*\\)", str): null -> NPE ao abrir a aba.
        //     A normalização remove o sufixo entre parênteses => "".
        mutableClassDefBy("Lcom/android/billingclient/api/XnZw/wNSoFW;")
            .initHoistedString("HePqzErXmn", "")

        // 3t) Nome da seção de serviços do importador CSV (q50.m compara a
        //     seção ao campo TBhqOPt.RwOgwLZ em vez do literal). Sem VM o
        //     campo fica null e as linhas ##Service são descartadas no
        //     Restaurar backup. Valor é o mesmo literal da lista de seções
        //     de q50.i().
        mutableClassDefBy("Lbr/com/ctncardoso/ctncar/qh/TBhqOPt;")
            .initHoistedString("RwOgwLZ", "##Service")

        // 3r) Nomes de marcas hoisted na lista do seletor de marca do cadastro
        //     de veículo (qt6.r()): o sort por nome (da4.compare -> toLowerCase)
        //     morria com um elemento null. Nome inferido do drawable
        //     marca_<slug> de cada item (mesma convenção dos literais vizinhos).
        mutableClassDefBy("Lcom/google/android/gms/common/annotation/ZcP/rWPna;")
            .initHoistedString("jwTSZYsia", "Aprilia")
        mutableClassDefBy("Lcom/android/billingclient/api/XnZw/wNSoFW;")
            .initHoistedString("coCZPF", "Aro")
        mutableClassDefBy("Lcom/google/android/material/datepicker/uWsJ/MOnSHS;")
            .initHoistedString("WhXLECW", "Bentley")
        mutableClassDefBy("Lcom/google/android/gms/internal/ads/JXJT/buDqcTVb;")
            .initHoistedString("RkFHNRJAZ", "General Motors")
        mutableClassDefBy("Lcom/google/android/gms/auth/api/identity/KHCP/IaprENbgWkNBZo;")
            .initHoistedString("qpVumjByrGJPv", "Jeep")
        mutableClassDefBy("Lcom/google/android/gms/auth/api/signin/internal/VP/KRwYrBQLyRdy;")
            .initHoistedString("CbNvhb", "Land Rover")
        mutableClassDefBy("Lcom/google/firebase/datatransport/XOm/GFjFqyFehMGp;")
            .initHoistedString("ImSByhRJtvvD", "Nash")
        mutableClassDefBy("Landroidx/work/impl/workers/hQg/wHfrkXbrlS;")
            .initHoistedString("tdobdsrItcoHfmU", "Orion")
        mutableClassDefBy("Landroid/support/v4/os/ZgX/kkISuXJKaqgx;")
            .initHoistedString("QyyFjrezGtIezcr", "Pontiac")
        mutableClassDefBy("Lcom/google/android/material/internal/xlH/OypxbbBQvnfvIo;")
            .initHoistedString("zeT", "Western Star")
        mutableClassDefBy("Lcom/google/android/material/internal/xlH/OypxbbBQvnfvIo;")
            .initHoistedString("pOzArHzl", "Avelloz")
        mutableClassDefBy("Lcom/google/android/gms/location/HLxm/SKIDsTGX;")
            .initHoistedString("gEmGBPZSfJEjXej", "Royal Enfield")
        mutableClassDefBy("Lcom/google/android/gms/common/annotation/ZcP/rWPna;")
            .initHoistedString("bLrh", "MZ")

        // 4) u63.<clinit> (WorkManager) chama f42.e(WUBKmXFwu) -> NPE em
        //    String.length(). É a tag do WorkManager (prefixo "WM-" em f42.e);
        //    o resultado é descartado no <clinit>, só precisa ser não-null.
        mutableClassDefBy("Landroidx/work/impl/workers/hQg/wHfrkXbrlS;")
            .initHoistedString("WUBKmXFwu", "WorkManager")

        // 5) AppApplication.onCreate faz OegfRSwKDSg.MgeYCEwwxlD.invoke(null, this)
        //    com o Method hoisted null (sem VM) -> NPE na abertura. O corpo real
        //    está no synthetic onCreate$0eAfdsJT (só super.onCreate(), conferido
        //    no smali): chamar direto e retornar, padrão RastreioCorreios.
        // 7) fe3.doInBackground é 100% VMRunner.invoke: sem VM iniciado, o
        //    invoke executa o nativo, que valida o certificado e derruba o
        //    processo (SIGSEGV em libpairipcore.so na thread do AsyncTask,
        //    confirmado no logcat). O trabalho de fundo desse passo na tela de
        //    sincronização é popular o banco local (seed de tipos/padrões em
        //    cm0.e, o mesmo método chamado pelo reset dm0.a) antes de seguir
        //    para wy5.d/g0 no onPostExecute. Substituir pelo seed direto.
        Fe3DoInBackgroundFingerprint.method.addInstructions(
            0,
            """
                iget-object v0, p0, Lfe3;->b:Lbr/com/ctncardoso/ctncar/activity/SincronizacaoIntroducaoActivity;
                iget-object v0, v0, Lbr/com/ctncardoso/ctncar/activity/b;->M0:Lbr/com/ctncardoso/ctncar/activity/b;
                invoke-static {v0}, Ldm0;->c(Landroid/content/Context;)Landroid/database/sqlite/SQLiteDatabase;
                move-result-object v0
                sget-object v1, Ldm0;->a:Lcm0;
                invoke-virtual {v1, v0}, Lcm0;->e(Landroid/database/sqlite/SQLiteDatabase;)V
                const/4 v0, 0x0
                return-object v0
            """,
        )

        AppOnCreateFingerprint.method.addInstructions(
            0,
            """
                invoke-static {p0}, $APP_APPLICATION->onCreate${'$'}0eAfdsJT(Landroid/app/Application;)V
                return-void
            """,
        )

        // 6) StartActivity.onCreate idem (Method hoisted null): o synthetic
        //    onCreate$agw2YMfr é só o super.onCreate(Bundle) — o restante do
        //    corpo (checagem de versão + roteamento) vivia no programa do VM e
        //    não está em synthetic nenhum. Reconstruído a partir das evidências
        //    do dex: synthetics i$Hg1ZIunP(Lzl7;) em StartActivity + fluxo de
        //    zl7.i()/g() (checagem síncrona de versão, mesmo padrão do
        //    NotificacaoWorker) + wy5.b (destino de quem sai da tela de
        //    atualização, od.java, e da resposta de versão, x33 case 5):
        //    super.onCreate(); new zl7(this,false).i(); wy5.b(this).
        StartActivityOnCreateFingerprint.method.addInstructions(
            0,
            """
                invoke-static {p0, p1}, $START_ACTIVITY->onCreate${'$'}agw2YMfr(Ll91;Landroid/os/Bundle;)V
                new-instance v0, Lzl7;
                const/4 v1, 0x0
                invoke-direct {v0, p0, v1}, Lzl7;-><init>(Landroid/content/Context;Z)V
                invoke-virtual {v0}, Lzl7;->i()V
                invoke-static {p0}, Lwy5;->b(Lk9;)V
                return-void
            """,
        )
    }
}
