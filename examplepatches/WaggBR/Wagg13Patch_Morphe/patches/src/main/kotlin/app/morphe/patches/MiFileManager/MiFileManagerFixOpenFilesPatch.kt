package app.morphe.patches.mifilemanager

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch

// ============================================================================
// Fecha ao abrir arquivos .xml (e outros de texto/código).
//
// Caminho (IntentBuilder$3.onPostExecute): extensões de ExtensionGroupConstant.CODE_FILE_EXTENSIONS
// viram "text/plain" e passam por IntentBuilder.grantWpsWritePermissionIfNeed(), que em Android 11+
// faz Context.grantUriPermission(WPS_PACKAGE_NAME, uri, flags) para o pacote do WPS Office.
// Fora da Xiaomi o WPS normalmente não existe (ou não é visível ao app) e essa chamada é feita sem
// try/catch, na thread principal; uma exceção ali derruba o app. O restante do fluxo
// (startViewIntent) já checa se há app capaz de abrir e só mostra um toast.
//
// Tornar o método um no-op remove a concessão ao WPS (irrelevante sem o WPS) e mantém o resto.
//
// Segundo crash (logcat, Android 16): SecurityException "UID ... does not have permission to
// content://com.android.fileexplorer.myprovider/..." vindo de IntentBuilder.startWithWPS ->
// Activity.startActivity (sem try/catch). A causa provável é a autoridade do FileProvider
// (ver MiFileManagerFixFileProviderPatch); aqui o startWithWPS deixa de ser um ponto de crash.
// ============================================================================

// Sem `name`: fix essencial oculto. Todo patch visível do MiFileManager faz dependsOn
// nele, então ele é aplicado sempre (AGENTS.md, "Patch selection").
@Suppress("unused")
val miFileManagerFixOpenFilesPatch = bytecodePatch(
    description = "Skips the WPS Office URI-permission grant that can crash the app when opening .xml and other text files.",
    default = true,
) {
    compatibleWith(MI_FILE_MANAGER_COMPATIBILITY)

    execute {
        GrantWpsWritePermissionFingerprint.method.addInstructions(0, "return-void")

        // startWithWPS chama Activity.startActivity sem try/catch (SecurityException/ActivityNotFound
        // derrubam o app). Passa a abrir sem forçar o WPS, via IntentBuilder.startViewIntent, que
        // já checa se há app capaz de abrir e captura exceções (mostra um aviso em vez de fechar).
        // .registers 8 (p0 = v6, p1 = v7): v0 livre.
        StartWithWpsFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                invoke-virtual {p1, v0}, Landroid/content/Intent;->setPackage(Ljava/lang/String;)Landroid/content/Intent;
                invoke-static {p0, p1}, Lcom/android/fileexplorer/controller/IntentBuilder;->startViewIntent(Landroid/content/Context;Landroid/content/Intent;)V
                return-void
            """,
        )
    }
}
