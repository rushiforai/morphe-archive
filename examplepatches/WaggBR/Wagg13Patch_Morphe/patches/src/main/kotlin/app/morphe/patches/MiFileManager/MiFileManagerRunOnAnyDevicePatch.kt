package app.morphe.patches.mifilemanager

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.util.findMutableMethodOf
import app.morphe.patcher.util.getReference
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.w3c.dom.Element

// ============================================================================
// Porte do Mi File Manager Global para aparelhos que NÃO são Xiaomi / MIUI / HyperOS.
//
// Quatro coisas impedem o app de funcionar fora da Xiaomi:
//
// 1. INSTALAÇÃO. O manifest declara <uses-library android:name="micloud-sdk"> (obrigatória).
//    Essa biblioteca de sistema só existe em ROM Xiaomi; nos outros aparelhos a instalação
//    falha com INSTALL_FAILED_MISSING_SHARED_LIBRARY. As classes do SDK (com.xiaomi.micloudsdk,
//    miui.cloud.*) já vêm empacotadas no próprio dex, então basta marcar como opcional.
//
// 2. "ESTE APARELHO É GLOBAL?". O app decide isso em miuix.os.Build.<clinit>:
//      IS_INTERNATIONAL_BUILD = SystemProperties.get("ro.product.mod_device").contains("_global")
//    Fora da Xiaomi a propriedade não existe, o valor é false e o app cai no fluxo "China":
//    permissões pela Central de Segurança da MIUI (intent miui.intent.action.APP_PERM_EDITOR,
//    BaseActivity.requestPermission -> startNecessaryPermissionPage), política de privacidade
//    chinesa (HandlePrivacyPolicy), serviços de nuvem e telemetria chineses etc.
//    Config.IS_GLOBAL, Config.IS_GLOBAL_PHONE/TABLET, Build.isGlobalPhone() e
//    RomUtils.isInternationalBuild() derivam todos desse campo. Forçar true no final do
//    <clinit> coloca o app no fluxo Global (permissão padrão do Android, tela de
//    "Acesso a todos os arquivos", privacidade global).
//
// 3. CLASSES DO FRAMEWORK MIUI. As bibliotecas de nuvem empacotadas (midrive Config.<clinit>,
//    PrivacyManager, CloudInfoUtils, miui.cloud.*, maml...) leem campos estáticos da classe
//    do framework miui.os.Build (IS_INTERNATIONAL_BUILD, IS_STABLE_VERSION, IS_TABLET,
//    IS_ALPHA_BUILD, IS_DEVELOPMENT_VERSION, DEVICE). Fora da MIUI essa classe não existe e
//    o acesso lança NoClassDefFoundError (crash ao abrir Mi Drive / privacidade). Cada leitura
//    é trocada por uma constante.
//
// 4. CONTA XIAOMI (miui.accounts.ExtraAccountManager). Toda a pilha de nuvem empacotada busca
//    a conta Xiaomi via ExtraAccountManager.getXiaomiAccount(Context) — classe de framework
//    que não existe fora da MIUI (no dex só esse método é referenciado, conferido nas tabelas
//    dos 5 dexes). Fora da MIUI a chamada lança NoClassDefFoundError, que nenhum catch de
//    Exception pega: mover/copiar arquivo fechava o app na hora, porque FileActivity.
//    onCreateImpl chama CloudDriveManager.checkAccountIfInvalid() em toda abertura (incl.
//    FileMoveOrCopyActivity) -> ... -> AccountUtils.getAccount() -> ExtraAccountManager.
//    Cada invoke-static vira null ("nenhuma conta Xiaomi"), que é exatamente o retorno de um
//    aparelho MIUI sem conta logada e que todos os chamadores já tratam (null-checks em
//    checkAccountIfInvalid, CloudPreferenceUtil, SyncSettingHelper etc.).
//
// O que NÃO muda: Mi Drive, Mi Share, Limpeza e outros recursos que dependem de apps e de
// conta Xiaomi continuam sem funcionar fora da Xiaomi (o app só os esconde/ignora).
// ============================================================================

private const val MIUI_FRAMEWORK_BUILD = "Lmiui/os/Build;"
private const val MIUIX_BUILD = "Lmiuix/os/Build;"
private const val EXTRA_ACCOUNT_MANAGER = "Lmiui/accounts/ExtraAccountManager;"
private const val MICLOUD_SDK_LIBRARY = "micloud-sdk"

// Valor que o campo do framework passa a ter. Se aparecer um campo novo, falha de propósito
// em vez de ficar com um sget para uma classe que não existe.
private val FRAMEWORK_FIELD_CONSTANTS = mapOf(
    "IS_INTERNATIONAL_BUILD" to "0x1",
    "IS_STABLE_VERSION" to "0x1",
    "IS_ALPHA_BUILD" to "0x0",
    "IS_DEVELOPMENT_VERSION" to "0x0",
    "IS_TABLET" to "0x0",
)

private val micloudLibraryOptionalPatch = resourcePatch(
    description = "Makes the Xiaomi system library 'micloud-sdk' optional.",
) {
    compatibleWith(MI_FILE_MANAGER_COMPATIBILITY)

    execute {
        document("AndroidManifest.xml").use { doc ->
            val libraries = doc.getElementsByTagName("uses-library")
            var changed = false
            for (i in 0 until libraries.length) {
                val element = libraries.item(i) as? Element ?: continue
                if (element.getAttribute("android:name") == MICLOUD_SDK_LIBRARY) {
                    element.setAttribute("android:required", "false")
                    changed = true
                }
            }
            if (!changed) throw PatchException("Mi File Manager: <uses-library micloud-sdk> não encontrado no manifest.")
        }
    }
}

@Suppress("unused")
val miFileManagerRunOnAnyDevicePatch = bytecodePatch(
    name = "Run on non-Xiaomi devices",
    description = "Lets the app install and run outside MIUI/HyperOS: forces the Global build flow, " +
        "uses the standard Android storage permission and removes the dependency on Xiaomi framework classes.",
    default = true,
) {
    compatibleWith(MI_FILE_MANAGER_COMPATIBILITY)
    dependsOn(micloudLibraryOptionalPatch)
    dependsOn(miFileManagerFixFileProviderPatch)
    dependsOn(miFileManagerFixOpenFilesPatch)

    execute {
        // --- 2. IS_INTERNATIONAL_BUILD = true no fim do <clinit> de miuix.os.Build -----------
        val miuixBuildInit = mutableClassDefBy(MIUIX_BUILD)
            .methods.singleOrNull { it.name == "<clinit>" }
            ?: throw PatchException("Mi File Manager: <clinit> de $MIUIX_BUILD não encontrado.")
        val returnIndex = miuixBuildInit.implementation!!.instructions
            .indexOfLast { it.opcode == Opcode.RETURN_VOID }
        if (returnIndex < 0) throw PatchException("Mi File Manager: return-void do <clinit> não encontrado.")
        // .registers 6, nenhum parâmetro: v0 é local e já foi usado, pode ser sobrescrito.
        miuixBuildInit.addInstructions(
            returnIndex,
            """
                const/4 v0, 0x1
                sput-boolean v0, $MIUIX_BUILD->IS_INTERNATIONAL_BUILD:Z
            """,
        )

        // --- 3. leituras de miui.os.Build (classe de framework que não existe fora da MIUI) --
        var replaced = 0
        classDefForEach { classDef ->
            classDef.methods.forEach { method ->
                val instructions = method.implementation?.instructions ?: return@forEach
                val mutableMethod by lazy {
                    mutableClassDefBy(classDef).findMutableMethodOf(method)
                }

                instructions.forEachIndexed { index, instruction ->
                    if (instruction.opcode != Opcode.SGET_BOOLEAN && instruction.opcode != Opcode.SGET_OBJECT) {
                        return@forEachIndexed
                    }
                    val field = instruction.getReference<FieldReference>() ?: return@forEachIndexed
                    if (field.definingClass != MIUI_FRAMEWORK_BUILD) return@forEachIndexed

                    val register = (instruction as OneRegisterInstruction).registerA
                    val replacement = when {
                        field.type == "Ljava/lang/String;" -> "const-string v$register, \"\""
                        else -> {
                            val value = FRAMEWORK_FIELD_CONSTANTS[field.name]
                                ?: throw PatchException(
                                    "Mi File Manager: campo inesperado ${field.name} em $MIUI_FRAMEWORK_BUILD " +
                                        "(${classDef.type}). Versão do app diferente de V1-250221?",
                                )
                            "const/16 v$register, $value"
                        }
                    }
                    mutableMethod.replaceInstruction(index, replacement)
                    replaced++
                }
            }
        }
        if (replaced == 0) {
            println("Mi File Manager: nenhuma leitura de $MIUI_FRAMEWORK_BUILD encontrada (já removidas nesta versão?).")
        }

        // --- 4. chamadas a ExtraAccountManager.getXiaomiAccount (framework que não existe) ---
        // Cada invoke-static vira const/4 0; o move-result-object seguinte vira move-object
        // dele mesmo, porque move-result* só é válido logo após um invoke.
        var accountCallsReplaced = 0
        classDefForEach { classDef ->
            classDef.methods.forEach { method ->
                val instructions = method.implementation?.instructions?.toList() ?: return@forEach
                val mutableMethod by lazy {
                    mutableClassDefBy(classDef).findMutableMethodOf(method)
                }

                instructions.forEachIndexed { index, instruction ->
                    if (instruction.opcode != Opcode.INVOKE_STATIC && instruction.opcode != Opcode.INVOKE_STATIC_RANGE) {
                        return@forEachIndexed
                    }
                    val ref = instruction.getReference<MethodReference>() ?: return@forEachIndexed
                    if (ref.definingClass != EXTRA_ACCOUNT_MANAGER || ref.name != "getXiaomiAccount") {
                        return@forEachIndexed
                    }

                    val next = instructions.getOrNull(index + 1)
                    val destRegister = if (next?.opcode == Opcode.MOVE_RESULT_OBJECT) {
                        (next as OneRegisterInstruction).registerA
                    } else {
                        null
                    }
                    if (destRegister != null) {
                        mutableMethod.replaceInstruction(index, "const/4 v$destRegister, 0x0")
                        mutableMethod.replaceInstruction(index + 1, "move-object v$destRegister, v$destRegister")
                    } else {
                        mutableMethod.replaceInstruction(index, "nop")
                    }
                    accountCallsReplaced++
                }
            }
        }
        if (accountCallsReplaced == 0) {
            throw PatchException(
                "Mi File Manager: nenhuma chamada a $EXTRA_ACCOUNT_MANAGER->getXiaomiAccount encontrada. " +
                    "Versão do app diferente de V1-250221?",
            )
        }
        println("Mi File Manager: $accountCallsReplaced chamadas a getXiaomiAccount neutralizadas.")
    }
}
