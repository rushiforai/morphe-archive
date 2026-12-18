package app.morphe.patches.mifilemanager

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.bytecodePatch

// ============================================================================
// Pedido de permissão "Acesso a todos os arquivos" ao abrir o app.
//
// Sintoma: com o patch "Run on non-Xiaomi devices" o app abria com a tela vazia e não pedia nada;
// só funcionava depois de conceder a permissão manualmente nas configurações.
//
// Causa: FileExplorerTabActivity.onCreateImpl só monta a UI se
// HomeBaseActivity.checkManageExternalStoragePermission() (Environment.isExternalStorageManager)
// for true; senão chama showRequestManageExternalStorageDialog() e retorna. Esse diálogo é um
// miuix TipsDialog que, fora da MIUI, não aparece (e depois de voltar das configurações o app
// também não reabre o diálogo se a permissão continuar negada).
//
// O patch:
//  1. showRequestManageExternalStorageDialog() passa a montar um android.app.AlertDialog padrão
//     com os MESMOS textos/botões localizados do app (strings 0x7f11059f título, 0x7f1102ce
//     mensagem, 0x7f1102af positivo, 0x7f1102b1 negativo) e os MESMOS listeners originais
//     (HomeBaseActivity$2 -> pede a permissão; $3 -> fecha o app). Um diálogo por vez
//     (guardado na tag da decorView da janela).
//  2. HomeBaseActivity.onResume() chama esse diálogo sempre que a UI ainda não foi criada
//     (mViewModel == null) e a permissão continua negada.
//  3. requestManageExternalStoragePermission() abre direto a tela do PRÓPRIO app
//     (ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION + package:), em vez da lista geral.
//     Ao voltar, o onActivityResult (requestCode 3) original já revalida e chama onCreateImpl.
//
// Só insere instruções no índice 0 (o corpo original fica inalcançável após o return).
// ============================================================================

private const val HOME_BASE = "Lcom/android/fileexplorer/activity/navigator/HomeBaseActivity"
private const val HOME_BASE_TYPE = "$HOME_BASE;"

private const val DIALOG_SMALI = """
    invoke-virtual {p0}, Landroid/app/Activity;->getWindow()Landroid/view/Window;
    move-result-object v0
    invoke-virtual {v0}, Landroid/view/Window;->getDecorView()Landroid/view/View;
    move-result-object v0
    invoke-virtual {v0}, Landroid/view/View;->getTag()Ljava/lang/Object;
    move-result-object v1
    instance-of v2, v1, Landroid/app/Dialog;
    if-eqz v2, :build
    check-cast v1, Landroid/app/Dialog;
    invoke-virtual {v1}, Landroid/app/Dialog;->isShowing()Z
    move-result v1
    if-eqz v1, :build
    return-void
    :build
    new-instance v1, Landroid/app/AlertDialog${'$'}Builder;
    invoke-direct {v1, p0}, Landroid/app/AlertDialog${'$'}Builder;-><init>(Landroid/content/Context;)V
    const v2, 0x7f11059f
    invoke-virtual {v1, v2}, Landroid/app/AlertDialog${'$'}Builder;->setTitle(I)Landroid/app/AlertDialog${'$'}Builder;
    const v2, 0x7f1102ce
    invoke-virtual {v1, v2}, Landroid/app/AlertDialog${'$'}Builder;->setMessage(I)Landroid/app/AlertDialog${'$'}Builder;
    const/4 v2, 0x0
    invoke-virtual {v1, v2}, Landroid/app/AlertDialog${'$'}Builder;->setCancelable(Z)Landroid/app/AlertDialog${'$'}Builder;
    new-instance v3, $HOME_BASE${'$'}2;
    invoke-direct {v3, p0}, $HOME_BASE${'$'}2;-><init>($HOME_BASE_TYPE)V
    const v2, 0x7f1102af
    invoke-virtual {v1, v2, v3}, Landroid/app/AlertDialog${'$'}Builder;->setPositiveButton(ILandroid/content/DialogInterface${'$'}OnClickListener;)Landroid/app/AlertDialog${'$'}Builder;
    new-instance v3, $HOME_BASE${'$'}3;
    invoke-direct {v3, p0}, $HOME_BASE${'$'}3;-><init>($HOME_BASE_TYPE)V
    const v2, 0x7f1102b1
    invoke-virtual {v1, v2, v3}, Landroid/app/AlertDialog${'$'}Builder;->setNegativeButton(ILandroid/content/DialogInterface${'$'}OnClickListener;)Landroid/app/AlertDialog${'$'}Builder;
    invoke-virtual {v1}, Landroid/app/AlertDialog${'$'}Builder;->create()Landroid/app/AlertDialog;
    move-result-object v1
    invoke-virtual {v0, v1}, Landroid/view/View;->setTag(Ljava/lang/Object;)V
    invoke-virtual {v1}, Landroid/app/Dialog;->show()V
    return-void
"""

private const val REQUEST_APP_ALL_FILES_SMALI = """
    new-instance v1, Landroid/content/Intent;
    const-string v0, "android.settings.MANAGE_APP_ALL_FILES_ACCESS_PERMISSION"
    invoke-direct {v1, v0}, Landroid/content/Intent;-><init>(Ljava/lang/String;)V
    const-string v0, "package:com.mi.android.globalFileexplorer"
    invoke-static {v0}, Landroid/net/Uri;->parse(Ljava/lang/String;)Landroid/net/Uri;
    move-result-object v0
    invoke-virtual {v1, v0}, Landroid/content/Intent;->setData(Landroid/net/Uri;)Landroid/content/Intent;
    const/4 v0, 0x3
    invoke-virtual {p0, v1, v0}, Landroid/app/Activity;->startActivityForResult(Landroid/content/Intent;I)V
    return-void
"""

private const val ON_RESUME_TRIGGER_SMALI = """
    iget-object v0, p0, $HOME_BASE_TYPE->mViewModel:Lcom/android/fileexplorer/viewmodel/FileExpolorerViewModel;
    if-nez v0, :skip_prompt
    invoke-virtual {p0}, $HOME_BASE_TYPE->checkManageExternalStoragePermission()Z
    move-result v0
    if-nez v0, :skip_prompt
    invoke-virtual {p0}, $HOME_BASE_TYPE->showRequestManageExternalStorageDialog()V
    :skip_prompt
    const/4 v0, 0x0
"""

@Suppress("unused")
val miFileManagerPermissionPromptPatch = bytecodePatch(
    name = "Permission prompt on start",
    description = "Shows the \"All files access\" permission dialog when the app starts and opens the app's own settings page.",
    default = true,
) {
    compatibleWith(MI_FILE_MANAGER_COMPATIBILITY)
    dependsOn(miFileManagerFixFileProviderPatch)
    dependsOn(miFileManagerFixOpenFilesPatch)

    execute {
        // .registers 9 (p0 = v8): v0..v3 livres.
        ShowRequestManageStorageDialogFingerprint.method.addInstructionsWithLabels(0, DIALOG_SMALI)

        // .registers 3 (p0 = v2): v0, v1 livres.
        RequestManageStoragePermissionFingerprint.method.addInstructions(0, REQUEST_APP_ALL_FILES_SMALI)

        // .registers 2 (p0 = v1): v0 livre.
        HomeBaseOnResumeFingerprint.method.addInstructionsWithLabels(0, ON_RESUME_TRIGGER_SMALI)
    }
}
