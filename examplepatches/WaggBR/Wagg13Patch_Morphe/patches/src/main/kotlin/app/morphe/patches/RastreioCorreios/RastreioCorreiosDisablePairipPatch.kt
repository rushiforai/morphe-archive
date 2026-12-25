package app.morphe.patches.rastreiocorreios

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patcher.util.getReference
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

// ============================================================================
// VERSÃO SUPORTADA: 1.8.21 (versionCode 127).
// VERIFICADO em 2026-11-29 no Poco X6 (garnet, Android 16/arm64): MainActivity
// abre, Configurações navega, inclusão de encomenda não derruba o processo.
// O proxy dos Correios exige app-check-token, um JWT derivado de
// SHA-256(key_token + salt). A Remote Config grava key_token="keydev"; sem ela
// o default "" falha e o /v4/app-validation/liberacao devolve 403. O patch
// força "keydev". (O backend HTTP do app está no ar; o teste HTTPS era falso.)
// Em falha real de rede a inclusão fecha o diálogo e mostra SEM_CONEXAO.
//
// O app é protegido pelo PairIP com VM nativa (libpairipcore.so). A ordem real
// medida no device é:
//
//   MyApplication.<clinit> -> StartupLauncher.launch() -> VMRunner.invoke()
//                          -> libpairipcore.so  <- SIGSEGV em APK reassinado
//
// SignatureCheck.verifyIntegrity e LicenseClient.checkLicense rodam DEPOIS,
// dentro de Application.attachBaseContext. Ou seja: um patch só da checagem de
// assinatura Java nunca é alcançado. A única forma sem root de passar pelo crash
// nativo é não iniciar o VM - padrão confirmado em Referencias (kareemlukitomo
// @ 8eabfaf, DisableTwitterPairIpPatch) e no build que chegou ao Firebase no
// Poco X6 em 2026-11-28 22:35.
//
// Custo: os ~1500 campos estaticos "hoisted" que o VM preencheria ficam null.
// Este patch preenche os que são lidos antes/durante o boot e substitui os dois
// métodos virtualizados que o app chama por reflexão (MyApplication.onCreate e
// SplashScreen.onCreate) pelo corpo real recuperado do DEX embutido no asset
// bKxSk3bs0Bb6HLMs. O restante é tratado caso a caso, sempre com o valor real
// quando ele é conhecido (connectivity, Content-Type, colunas do WorkManager).
//
// Se um novo crash aparecer, NÃO invente placeholder: ache o sget-object do
// campo, veja o valor esperado no código original e só então substitua.
//
// REGRA: so ADICIONA instrucoes no indice 0, nunca apaga (ver docs/patcher-notes).
// ============================================================================

private object StartupLauncherFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/StartupLauncher;",
    name = "launch",
    returnType = "V",
    parameters = listOf(),
)

private object SignatureCheckFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/SignatureCheck;",
    name = "verifyIntegrity",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
)

private object LicenseClientFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "checkLicense",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
)

/** `Lzg.<init>` e o unico lugar que lanca "Null version" nesta versao. */
private object FirebaseVersionFingerprint : Fingerprint(
    definingClass = "Lzg;",
    name = "<init>",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;"),
    strings = listOf("Null version"),
)

/** ThreadFactory do Firebase: o VM injetava o prefixo do nome da thread. */
private object ThreadFactoryFingerprint : Fingerprint(
    definingClass = "Lj03;",
    name = "<init>",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "I"),
)

/** `<clinit>` do filtro de eventos do Analytics; tres nomes eram injetados pelo VM. */
private object AnalyticsFilterFingerprint : Fingerprint(
    definingClass = "Lhf4;",
    name = "<clinit>",
    returnType = "V",
    parameters = listOf(),
)

private val analyticsHoistedFields = listOf(
    "Landroidx/appcompat/widget/smb/xLQov;->MSllZAuAChPPOk:Ljava/lang/String;" to "_x1",
    "Lcom/bykv/vk/openvk/preload/a/YcE/tPLenvmTI;->yHq:Ljava/lang/String;" to "_x2",
    "Lcom/bytedance/sdk/openadsdk/lo/pcc/RPgw/suRUkpLlbuz;->AJoRdazrEBlcAW:Ljava/lang/String;" to "_x3",
)

/** `rr2.<clinit>` monta o array de nomes reservados; um deles era injetado pelo VM. */
private object AnalyticsReservedFingerprint : Fingerprint(
    definingClass = "Lrr2;",
    name = "<clinit>",
    returnType = "V",
    parameters = listOf(),
)

private val reservedHoistedFields = listOf(
    "Lcom/facebook/ads/internal/dynamicloading/unN/TQtgqKUcweFnv;->rGNKOuIu:Ljava/lang/String;" to "_x4",
)

/** Construtor do scheduler do WorkManager; o VM injetava o nome do servico do sistema. */
private object WorkManagerSchedulerFingerprint : Fingerprint(
    definingClass = "Lpa4;",
    name = "<init>",
    returnType = "V",
    parameters = listOf("Lx9;"),
)

private val systemServiceHoistedFields = listOf(
    // Context.CONNECTIVITY_SERVICE - o valor real, nao um placeholder.
    "Lcom/bytedance/sdk/openadsdk/api/init/zH/bXcFKG;->opalrklz:Ljava/lang/String;" to "connectivity",
)

/**
 * O JWT do proxy dos Correios e derivado de SHA-256(key_token + salt).
 * A Remote Config do app grava "keydev"; sem ela o default e "" e o
 * /v4/app-validation/liberacao devolve 403. Forca o valor conhecido.
 */
private object CorreiosKeyTokenFingerprint : Fingerprint(
    definingClass = "Lcom/devplank/rastreiocorreios/models/configApp/ConfigRastreioBlack\$General;",
    name = "getKey_token",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
)

/**
 * Preferencias antigas podem ter consultar_api_correio=false. O caminho
 * provado com keydev/JWT e o proxy dos Correios; forca true para nao cair
 * na API propria com headers incompletos.
 */
private object ConsultarApiCorreioFingerprint : Fingerprint(
    definingClass = "Lcom/devplank/rastreiocorreios/models/configApp/ConfigRastreioBlack\$General;",
    name = "isConsultar_api_correio",
    returnType = "Z",
    parameters = listOf(),
)

/** `MyApplication.onCreate` chama por reflexao um Method que o VM injetava. */
private object MyApplicationOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/devplank/rastreiocorreios/MyApplication;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf(),
)

private const val MY_APPLICATION = "Lcom/devplank/rastreiocorreios/MyApplication;"

/** `SplashScreen.onCreate` tambem chamava um Method injetado pelo VM. */
private object SplashOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/devplank/rastreiocorreios/SplashScreen;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)

private const val SPLASH_SCREEN_CLASS = "Lcom/devplank/rastreiocorreios/SplashScreen;"

/** Serializer do Firebase Sessions `Time`; o VM injetava o nome do campo. */
private object FirebaseTimeSerializerFingerprint : Fingerprint(
    definingClass = "Lfb2;",
    name = "<clinit>",
    returnType = "V",
    parameters = listOf(),
)

private val firebaseTimeHoistedFields = listOf(
    "Lcom/google/android/gms/maps/nl/wfVAiGpLDrDXkV;->rcRVqz:Ljava/lang/String;" to "nanos",
)

/** Checagem de fabricante no MainActivity; o VM injetava "xiaomi". */
private object DeviceBrandFingerprint : Fingerprint(
    definingClass = "Lc50;",
    name = "q",
    returnType = "Z",
    parameters = listOf(),
)

private val deviceBrandHoistedFields = listOf(
    "Lcom/bykv/vk/openvk/preload/geckox/e/OkCv/mdUBNQ;->PrzLhQvq:Ljava/lang/String;" to "xiaomi",
)

/** Indent do renderizador Markdown usado pelo reCAPTCHA/Firebase. */
private object MarkdownIndentFingerprint : Fingerprint(
    definingClass = "Ldn0;",
    name = "<clinit>",
    returnType = "V",
    parameters = listOf(),
)

private val markdownIndentHoistedFields = listOf(
    "Lcom/google/android/recaptcha/internal/JBuZ/tZgpzCQRDVI;->auLtsbkFGAkLFT:Ljava/lang/String;" to "  ",
)

/** Descriptor Binder do AppMeasurement do GMS; null gerava SIGABRT no Parcel. */
private object GmsMeasurementInterfaceFingerprint : Fingerprint(
    definingClass = "Lfo4;",
    name = "asInterface",
    returnType = "Lro4;",
    parameters = listOf("Landroid/os/IBinder;"),
)

private val gmsMeasurementHoistedFields = listOf(
    "Lcom/google/common/base/KT/ugYEwmAeQLDb;->idWgiZLqPkhILk:Ljava/lang/String;" to
        "com.google.android.gms.measurement.api.internal.IAppMeasurementDynamiteService",
)

/**
 * Colunas do WorkSpec (WorkManager 2.11.2) que o VM injetava. Ficam nas classes
 * donas para valer em TODOS os DAOs, não só no primeiro que estourou.
 * Schema: WorkSpec.kt — backoff_delay_duration, requires_battery_not_low,
 * generation, stop_reason.
 */
private val hoistedStringFields = listOf(
    // WorkManager 2.11.2 (WorkSpec).
    Triple("Lokhttp3/internal/connection/vIsg/seRbfTiItenANr;", "pxkBhlRufCsrl", "backoff_delay_duration"),
    Triple("Lcom/google/android/gms/vision/clearcut/lRo/yrZf;", "GYpgGMDRZ", "requires_battery_not_low"),
    Triple("Lcom/bytedance/sdk/openadsdk/api/init/zH/bXcFKG;", "ICGTbPBq", "generation"),
    Triple("Lokhttp3/internal/platform/Tspo/YeQGtB;", "HuvQsYe", "stop_reason"),

    // Banco proprio (c30): insert/consulta de encomenda e eventos.
    Triple(
        "Lcom/bytedance/sdk/openadsdk/core/settings/Umn/EgpaT;",
        "zyRKiUGnb",
        "even_tx_unidade_ende_codigo",
    ),
    Triple(
        "Lcom/bytedance/sdk/openadsdk/component/reward/pcc/keew/MJvGjqp;",
        "lLumBcFSxIREUd",
        "even_tx_unidade_ende_cep",
    ),
    Triple(
        "Lcom/bytedance/sdk/component/adexpress/dynamic/animation/view/iuWg/qfXoyxDoIPRc;",
        "ObRYXWGju",
        "enco_id",
    ),
    Triple("Lokhttp3/internal/connection/vIsg/seRbfTiItenANr;", "zHHVhpMls", "even_tx_criacao"),

    // Classificacao de status em ee0 (contains sobre a descricao em uppercase).
    Triple(
        "Lcom/google/android/gms/ads/internal/util/client/pUs/iHNNSnHIBE;",
        "nhvXPOaouBPI",
        "SAIU PARA ENTREGA",
    ),
    Triple(
        "Lokhttp3/internal/platform/Tspo/YeQGtB;",
        "apSNDxAjDHV",
        "PAGAMENTO EFETUADO",
    ),
    Triple(
        "Lcom/apm/insight/e/a/Bp/OHIFKVbunaipt;",
        "CTaDQlhfjtuQOsO",
        "AGUARDANDO RETIRADA",
    ),
)

/** AsyncTask de encomendas: resultado null derrubava o app no onPostExecute. */
private object EncomendaAsyncFingerprint : Fingerprint(
    definingClass = "Llv0;",
    name = "onPostExecute",
    returnType = "V",
    parameters = listOf("Ljava/lang/Object;"),
)

/**
 * Modelos internos do Gson. Sao inner classes (this$0) sem construtor no-args;
 * no Android 16 o Unsafe do Gson nao consegue alocar, entao o parse do
 * lista-objetos falha. Um <init>()V vazio resolve.
 */
private val gsonModelClasses = listOf(
    "Lcom/devplank/rastreiocorreios/services/objetos/ResultadoConsulta\$Objetos;",
    "Lcom/devplank/rastreiocorreios/services/objetos/ResultadoConsulta\$Objetos\$Eventos;",
    "Lcom/devplank/rastreiocorreios/services/objetos/ResultadoConsulta\$Objetos\$Eventos\$Unidade;",
    "Lcom/devplank/rastreiocorreios/services/objetos/ResultadoConsulta\$Objetos\$Eventos\$Unidade\$Endereco;",
    "Lcom/devplank/rastreiocorreios/services/objetos/ResultadoConsulta\$Objetos\$Eventos\$UnidadeDestino;",
    "Lcom/devplank/rastreiocorreios/services/objetos/ResultadoConsulta\$Objetos\$Eventos\$UnidadeDestino\$Endereco;",
    "Lcom/devplank/rastreiocorreios/services/objetos/ResultadoConsulta\$Objetos\$TipoPostal;",
)

/** Cliente HTTP da API propria; o nome do header vinha do VM. */
private object HttpPostFingerprint : Fingerprint(
    definingClass = "Lox;",
    name = "c",
    returnType = "Ljava/util/ArrayList;",
    parameters = listOf("Ljava/lang/String;"),
)

private val httpPostHoistedFields = listOf(
    "Lcom/iab/omid/library/bytedance2/devicevolume/lI/AScwqU;->ggzDN:Ljava/lang/String;" to
        "Content-Type",
)

/** Caminho Correios: busca o JWT de app-validation antes de montar o header. */
private object HttpCorreiosFingerprint : Fingerprint(
    definingClass = "Lox;",
    name = "b",
    returnType = "Ljava/util/ArrayList;",
    parameters = listOf("Ljava/lang/String;"),
)

/** Mensagem de erro HTTP; null virava "null" ou NPE. */
private object HttpResultFingerprint : Fingerprint(
    definingClass = "Lox;",
    name = "d",
    returnType = "Lcom/devplank/rastreiocorreios/services/objetos/ResultadoConsulta;",
    parameters = listOf("Ljava/net/HttpURLConnection;"),
)

private val httpResultHoistedFields = listOf(
    "Lcom/bykv/vk/openvk/preload/geckox/e/OkCv/mdUBNQ;->gGPR:Ljava/lang/String;" to "HTTP ",
)

private fun replaceHoistedReads(
    method: MutableMethod,
    fields: List<Pair<String, String>>,
) {
    val code = method.implementation!!
    fields.forEach { (field, placeholder) ->
        val index = code.instructions.indexOfFirst {
            it.opcode == Opcode.SGET_OBJECT &&
                it.getReference<FieldReference>()?.toString() == field
        }
        if (index >= 0) {
            val register = (method.getInstruction(index) as OneRegisterInstruction).registerA
            method.replaceInstruction(index, "const-string v$register, \"$placeholder\"")
        }
    }
}

// Sem `name`: dependência interna. O loader só lista patches com nome, então este some da
// seleção; os patches visíveis fazem dependsOn nele (AGENTS.md, "Patch selection").
@Suppress("unused")
val rastreioCorreiosDisablePairipPatch = bytecodePatch {
    compatibleWith(RastreioCorreiosCompatibility.RASTREIO_CORREIOS)

    execute {
        // Nao chama VMRunner.invoke: o native morre com qualquer certificado novo.
        StartupLauncherFingerprint.method.addInstructions(0, "return-void")

        // Java nunca e alcancado no build reassinado, mas neutralize as duas
        // entradas para nao abrir a Play Store nem lancar SignatureTampered.
        SignatureCheckFingerprint.method.addInstructions(0, "return-void")
        LicenseClientFingerprint.method.addInstructions(0, "return-void")

        // Campo hoisted nulo -> placeholder, so quando o VM nao preencheu.
        // ExternalLabel aponta para a instrucao original (ver docs/patcher-notes.md §3).
        FirebaseVersionFingerprint.method.apply {
            val original = getInstruction(0)
            addInstructionsWithLabels(
                0,
                """
                    if-nez p2, :have_version
                    const-string p2, "0"
                """,
                ExternalLabel("have_version", original),
            )
        }

        // Outro campo hoisted: Thread.setName(null) derruba o Firebase Messaging.
        ThreadFactoryFingerprint.method.apply {
            val original = getInstruction(0)
            addInstructionsWithLabels(
                0,
                """
                    if-nez p1, :have_name
                    const-string p1, "Firebase"
                """,
                ExternalLabel("have_name", original),
            )
        }

        // Nomes de eventos/reservados do Analytics usados em Set/matches:
        // null estoura no <clinit> antes de qualquer tela.
        replaceHoistedReads(AnalyticsFilterFingerprint.method, analyticsHoistedFields)
        replaceHoistedReads(AnalyticsReservedFingerprint.method, reservedHoistedFields)
        replaceHoistedReads(WorkManagerSchedulerFingerprint.method, systemServiceHoistedFields)

        // A chave que a Remote Config grava; sem ela o JWT dos Correios falha.
        CorreiosKeyTokenFingerprint.method.addInstructions(
            0,
            """
                const-string p0, "keydev"
                return-object p0
            """,
        )
        ConsultarApiCorreioFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """,
        )

        // Corpo real recuperado do DEX embutido no asset bKxSk3bs0Bb6HLMs.
        // Substitui o sget de TsQYNdP + Method.invoke por chamadas diretas.
        MyApplicationOnCreateFingerprint.method.addInstructions(
            0,
            """
                invoke-static {p0}, $MY_APPLICATION->onCreate${'$'}001(Landroid/app/Application;)V
                invoke-static {p0}, $MY_APPLICATION->getApplicationContext${'$'}002(Landroid/content/Context;)Landroid/content/Context;
                move-result-object v0
                sput-object v0, $MY_APPLICATION->a:Landroid/content/Context;
                new-instance v1, Loa;
                invoke-direct {v1, p0}, Loa;-><init>(Lcom/devplank/rastreiocorreios/MyApplication;)V
                return-void
            """,
        )

        // Corpo essencial de SplashScreen$c2020060317.onCreate, sem o bloco de
        // Remote Config/FirebaseMessaging que dependia de metodos do VM.
        SplashOnCreateFingerprint.method.addInstructions(
            0,
            """
                invoke-static {p0, p1}, $SPLASH_SCREEN_CLASS->onCreate${'$'}001(Lvn0;Landroid/os/Bundle;)V
                const p1, 0x7f0c0023
                invoke-static {p0, p1}, $SPLASH_SCREEN_CLASS->setContentView${'$'}002(Lb7;I)V
                invoke-static {p0}, $SPLASH_SCREEN_CLASS->getSupportActionBar${'$'}008(Lb7;)Lm2;
                move-result-object p1
                invoke-static {p1}, $SPLASH_SCREEN_CLASS->f${'$'}009(Lm2;)V
                new-instance p1, Luz1;
                invoke-direct {p1, p0, p0}, Luz1;-><init>(Lb7;Lp51;)V
                iput-object p1, p0, $SPLASH_SCREEN_CLASS->a:Luz1;
                invoke-static {p1}, $SPLASH_SCREEN_CLASS->z${'$'}010(Luz1;)V
                return-void
            """,
        )

        replaceHoistedReads(FirebaseTimeSerializerFingerprint.method, firebaseTimeHoistedFields)
        replaceHoistedReads(DeviceBrandFingerprint.method, deviceBrandHoistedFields)
        replaceHoistedReads(MarkdownIndentFingerprint.method, markdownIndentHoistedFields)
        replaceHoistedReads(GmsMeasurementInterfaceFingerprint.method, gmsMeasurementHoistedFields)
        replaceHoistedReads(HttpPostFingerprint.method, httpPostHoistedFields)
        replaceHoistedReads(HttpResultFingerprint.method, httpResultHoistedFields)

        // ox.b dispara o fetch do JWT em um Executor e lê o prefs na linha
        // seguinte. Roda o mesmo Runnable na thread atual, antes do header.
        HttpCorreiosFingerprint.method.apply {
            val code = implementation!!
            val executeIndex = code.instructions.indexOfFirst {
                it.opcode == Opcode.INVOKE_INTERFACE &&
                    it.getReference<MethodReference>()?.toString() ==
                    "Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V"
            }
            if (executeIndex >= 0) {
                replaceInstruction(executeIndex, "invoke-virtual {v8}, Ll3;->run()V")
            }
        }

        // Cria um <clinit> por classe "holder" pura (nenhuma tem método nesta versão).
        // Agrupa por dono: algumas classes recebem mais de uma coluna.
        hoistedStringFields
            .groupBy({ it.first }, { it.second to it.third })
            .forEach { (owner, fields) ->
                val classDef = mutableClassDefBy(owner)
                check(classDef.methods.none { it.name == "<clinit>" && it.parameterTypes.isEmpty() }) {
                    "$owner ja tem <clinit>; nao sobrescrever"
                }
                val body = fields.joinToString("\n") { (field, value) ->
                    """
                        const-string v0, "$value"
                        sput-object v0, $owner->$field:Ljava/lang/String;
                    """.trimIndent()
                }
                val method = MutableMethod(
                    ImmutableMethod(
                        owner,
                        "<clinit>",
                        emptyList(),
                        "V",
                        AccessFlags.STATIC.value or AccessFlags.CONSTRUCTOR.value,
                        null,
                        null,
                        MutableMethodImplementation(1),
                    ),
                ).apply {
                    addInstructions(0, "$body\nreturn-void")
                }
                classDef.methods.add(method)
            }

        // Gson no Android 16 nao aloca inner classes sem no-args (Unsafe).
        gsonModelClasses.forEach { owner ->
            val classDef = mutableClassDefBy(owner)
            if (classDef.methods.none { it.name == "<init>" && it.parameterTypes.isEmpty() }) {
                val method = MutableMethod(
                    ImmutableMethod(
                        owner,
                        "<init>",
                        emptyList(),
                        "V",
                        AccessFlags.PUBLIC.value or AccessFlags.CONSTRUCTOR.value,
                        null,
                        null,
                        MutableMethodImplementation(1),
                    ),
                ).apply {
                    addInstructions(0, "invoke-direct {p0}, Ljava/lang/Object;-><init>()V\nreturn-void")
                }
                classDef.methods.add(method)
            }
        }

        // Se a consulta falhar (backend fora do ar, token, parse), o AsyncTask
        // devolve null. O caso List do onPostExecute faz p1.iterator() e/ou deixa
        // o dialogo "Incluindo encomenda..." para sempre. Usa o proprio caminho
        // de erro do app (d90.i): fecha o dialogo u10 e mostra o aviso.
        EncomendaAsyncFingerprint.method.apply {
            val code = implementation!!
            val listCastIndex = code.instructions.indexOfFirst {
                it.opcode == Opcode.CHECK_CAST &&
                    it.getReference<TypeReference>()?.toString() == "Ljava/util/List;"
            }
            if (listCastIndex >= 0) {
                val original = getInstruction(listCastIndex + 1)
                addInstructionsWithLabels(
                    listCastIndex + 1,
                    """
                        if-nez p1, :have_result
                        iget-object v0, p0, Llv0;->f:Ljava/lang/Object;
                        check-cast v0, Lti1;
                        sget-object v1, Lmv0;->SEM_CONEXAO:Lmv0;
                        invoke-interface {v0, v1}, Lti1;->i(Lmv0;)V
                        return-void
                    """,
                    ExternalLabel("have_result", original),
                )
            }
        }

    }
}
