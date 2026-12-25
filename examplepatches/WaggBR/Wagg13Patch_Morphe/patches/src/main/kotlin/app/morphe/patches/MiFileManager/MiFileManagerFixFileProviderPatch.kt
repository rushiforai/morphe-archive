package app.morphe.patches.mifilemanager

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.util.findMutableMethodOf
import app.morphe.patcher.util.getReference
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

// ============================================================================
// Authorities dos content providers: usar a que está REALMENTE registrada.
//
// O app tem authorities fixas no código ("com.android.fileexplorer.myprovider",
// "...dao.filecontent.provider", "...miDriver", "...lazyfileprovider", "...provider.searchexport").
// Ao instalar com outro nome de pacote (o Morphe Manager renomeia o pacote para ...morphe e
// reescreve as authorities do MANIFEST, p.ex. "<pacote novo>_<authority original>"), o código
// continua usando o nome ORIGINAL, que agora pertence ao gerenciador de arquivos da Xiaomi
// instalado no aparelho. Resultado (logcats):
//  - FileProvider.getUriForFile: "Couldn't find meta-data for provider with authority ..."
//    -> URI nula -> apps destino mostram "Uri data is null!" / "arquivo inválido";
//  - "Failed to find provider ...dao.filecontent.provider" / "Permission Denial: opening provider
//    FileContentProvider" -> lista de Recentes carregando para sempre.
//
// Correção sem depender de como o manifest foi renomeado: um método auxiliar
// FileExplorerFileProvider.resolveAuthority(String) lê os providers do PRÓPRIO pacote em
// PackageManager e, se algum tem uma authority que contém "com.android.fileexplorer.<x>" com um
// prefixo, troca a authority original (também dentro de "content://.../") pela registrada.
// Se nada foi renomeado devolve a string original. O resultado fica em cache em System properties
// (chave "mfm.auth:<string>"). Todas as strings fixas de authority do dex passam por esse método.
//
// TIMING (crash em todo cold start, logcat 2026-12-13 no Moto G6 Play):
// o Android instala os ContentProviders DEPOIS do attachBaseContext mas ANTES do
// Application.onCreate. FileExplorerApplication.sInstance só era atribuído no onCreate,
// então o helper — chamado já em FileContentProvider.onCreate/processado via
// registerSubProvider -> getAuthority(), que o patch reescreve — explodia em
// getAppContext()/getInstance() ("Not support calling this, before create app...").
// Correção em duas camadas, ambas neste patch:
//  1. attachBaseContext atribui sInstance = this logo no início do método (antes da
//     instalação dos providers), mantendo o singleton disponível durante o onCreate
//     dos providers — inclusive para o UriMatcher registrar a authority RENOMEADA.
//  2. O helper pergunta à própria classe dona do campo, via um acessor público novo
//     isInstanceCreated() (sInstance é private: lê-lo de FileExplorerFileProvider lança
//     IllegalAccessError em runtime — erro real no Moto G6 Play, 2026-12-13). Se o app
//     ainda não existe, o helper devolve a string original SEM cachear (as chamadas
//     seguintes, já com o app criado, resolvem e cacheiam normalmente).
// ============================================================================

private const val APP_CLASS = "Lcom/android/fileexplorer/FileExplorerApplication;"
private const val PROVIDER_CLASS = "Lcom/android/fileexplorer/provider/FileExplorerFileProvider;"
private const val HELPER_NAME = "resolveAuthority"
private const val HELPER_REF = "$PROVIDER_CLASS->$HELPER_NAME(Ljava/lang/String;)Ljava/lang/String;"

private val AUTHORITIES = listOf(
    "com.android.fileexplorer.dao.filecontent.provider",
    "com.android.fileexplorer.provider.searchexport",
    "com.android.fileexplorer.miDriver",
    "com.android.fileexplorer.lazyfileprovider",
    "com.android.fileexplorer.myprovider",
)

// 11 registradores: v0..v9 locais + p0 (v10).
private const val RESOLVE_AUTHORITY_SMALI = """
    const-string v0, "mfm.auth:"
    invoke-virtual {v0, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;
    move-result-object v0
    invoke-static {v0}, Ljava/lang/System;->getProperty(Ljava/lang/String;)Ljava/lang/String;
    move-result-object v1
    if-eqz v1, :miss
    return-object v1
    :miss
    invoke-static {}, Lcom/android/fileexplorer/FileExplorerApplication;->isInstanceCreated()Z
    move-result v1
    if-eqz v1, :no_app
    invoke-static {}, Lcom/android/fileexplorer/FileExplorerApplication;->getAppContext()Landroid/content/Context;
    move-result-object v1
    invoke-virtual {v1}, Landroid/content/Context;->getPackageManager()Landroid/content/pm/PackageManager;
    move-result-object v2
    invoke-virtual {v1}, Landroid/content/Context;->getPackageName()Ljava/lang/String;
    move-result-object v3
    const/16 v4, 0x8
    invoke-virtual {v2, v3, v4}, Landroid/content/pm/PackageManager;->getPackageInfo(Ljava/lang/String;I)Landroid/content/pm/PackageInfo;
    move-result-object v2
    iget-object v2, v2, Landroid/content/pm/PackageInfo;->providers:[Landroid/content/pm/ProviderInfo;
    if-nez v2, :has_providers
    return-object p0
    :has_providers
    array-length v3, v2
    const/4 v4, 0x0
    :loop
    if-ge v4, v3, :done
    aget-object v5, v2, v4
    iget-object v5, v5, Landroid/content/pm/ProviderInfo;->authority:Ljava/lang/String;
    if-eqz v5, :next
    const-string v6, "com.android.fileexplorer."
    invoke-virtual {v5, v6}, Ljava/lang/String;->indexOf(Ljava/lang/String;)I
    move-result v6
    if-lez v6, :next
    invoke-virtual {v5, v6}, Ljava/lang/String;->substring(I)Ljava/lang/String;
    move-result-object v7
    invoke-virtual {p0, v7}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z
    move-result v8
    if-eqz v8, :next
    invoke-virtual {p0, v7, v5}, Ljava/lang/String;->replace(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Ljava/lang/String;
    move-result-object v9
    invoke-static {v0, v9}, Ljava/lang/System;->setProperty(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
    return-object v9
    :next
    add-int/lit8 v4, v4, 0x1
    goto :loop
    :done
    invoke-static {v0, p0}, Ljava/lang/System;->setProperty(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
    return-object p0
    :no_app
    return-object p0
"""

// .registers 1 (static, sem parâmetros): v0 local. Lê o campo private de dentro da própria classe.
private const val IS_INSTANCE_CREATED_SMALI = """
    sget-object v0, Lcom/android/fileexplorer/FileExplorerApplication;->sInstance:Lcom/android/fileexplorer/FileExplorerApplication;
    if-eqz v0, :not_created
    const/4 v0, 0x1
    return v0
    :not_created
    const/4 v0, 0x0
    return v0
"""

// Sem `name`: fix essencial oculto. Todo patch visível do MiFileManager faz dependsOn
// nele, então ele é aplicado sempre (AGENTS.md, "Patch selection").
@Suppress("unused")
val miFileManagerFixFileProviderPatch = bytecodePatch(
    description = "Makes the app use the content provider authorities that are actually registered " +
        "(they get renamed when the package name changes), fixing the endless Recent loading and " +
        "'Uri data is null' when opening files with other apps.",
    default = true,
) {
    compatibleWith(MI_FILE_MANAGER_COMPATIBILITY)

    execute {
        // 0) sInstance disponível já no attachBaseContext (antes dos ContentProviders):
        //    só a atribuição, sem tocar no super.attachBaseContext que o método já chama.
        val applicationClass = mutableClassDefBy("Lcom/android/fileexplorer/FileExplorerApplication;")
        val attachMethod = applicationClass.methods.singleOrNull {
            it.name == "attachBaseContext" &&
                it.returnType == "V" &&
                it.parameterTypes.size == 1 &&
                it.parameterTypes[0].toString() == "Landroid/content/Context;"
        } ?: throw PatchException("Mi File Manager: attachBaseContext do FileExplorerApplication não encontrado.")
        if (attachMethod.implementation == null) {
            throw PatchException("Mi File Manager: attachBaseContext do FileExplorerApplication sem implementação.")
        }
        attachMethod.addInstructions(
            0,
            "sput-object p0, Lcom/android/fileexplorer/FileExplorerApplication;->sInstance:Lcom/android/fileexplorer/FileExplorerApplication;",
        )

        // 0b) Acessor público do sInstance, para o helper (outra classe) poder perguntar
        //     se o app já existe sem ler o campo private (IllegalAccessError em runtime).
        applicationClass.methods.add(
            MutableMethod(
                ImmutableMethod(
                    APP_CLASS,
                    "isInstanceCreated",
                    listOf(),
                    "Z",
                    AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
                    null,
                    null,
                    MutableMethodImplementation(1),
                ),
            ).apply { addInstructionsWithLabels(0, IS_INSTANCE_CREATED_SMALI) },
        )

        // 1) Método auxiliar na classe do FileProvider.
        val providerClass = mutableClassDefBy(PROVIDER_CLASS)
        val helper = MutableMethod(
            ImmutableMethod(
                PROVIDER_CLASS,
                HELPER_NAME,
                listOf(ImmutableMethodParameter("Ljava/lang/String;", null, null)),
                "Ljava/lang/String;",
                AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
                null,
                null,
                MutableMethodImplementation(11),
            ),
        ).apply { addInstructionsWithLabels(0, RESOLVE_AUTHORITY_SMALI) }
        providerClass.methods.add(helper)

        // 2) Toda string fixa de authority (exata ou dentro de "content://.../") passa pelo auxiliar.
        var patched = 0
        classDefForEach { classDef ->
            classDef.methods.forEach { method ->
                val instructions = method.implementation?.instructions ?: return@forEach
                val hits = mutableListOf<Pair<Int, Int>>() // índice, registrador
                instructions.forEachIndexed { index, instruction ->
                    if (instruction.opcode != Opcode.CONST_STRING && instruction.opcode != Opcode.CONST_STRING_JUMBO) {
                        return@forEachIndexed
                    }
                    val value = instruction.getReference<StringReference>()?.string ?: return@forEachIndexed
                    if (AUTHORITIES.none { value.contains(it) }) return@forEachIndexed
                    hits += index to (instruction as OneRegisterInstruction).registerA
                }
                if (hits.isEmpty()) return@forEach

                val mutableMethod = mutableClassDefBy(classDef).findMutableMethodOf(method)
                // De trás para frente, para os índices anteriores continuarem válidos.
                hits.asReversed().forEach { (index, register) ->
                    mutableMethod.addInstructions(
                        index + 1,
                        """
                            invoke-static/range {v$register .. v$register}, $HELPER_REF
                            move-result-object v$register
                        """,
                    )
                    patched++
                }
            }
        }
        if (patched == 0) throw PatchException("Mi File Manager: nenhuma string de authority encontrada no dex.")
    }
}
