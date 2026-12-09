.class public final Lcom/xiaomi/music/opensdk/account/AccountChoiceFragment;
.super Landroid/app/Fragment;
.implements Ljava/lang/Runnable;
.source "AccountChoiceFragment.smali"

.field private static active:Lcom/xiaomi/music/opensdk/account/AccountChoiceFragment;

.field private host:Landroid/app/Activity;
.field private callback:Lcom/xiaomi/music/opensdk/account/MusicAccountManager$LoginCallback;

.method public constructor <init>()V
    .registers 1
    invoke-direct {p0}, Landroid/app/Fragment;-><init>()V
    return-void
.end method

.method private constructor <init>(Landroid/app/Activity;Lcom/xiaomi/music/opensdk/account/MusicAccountManager$LoginCallback;)V
    .registers 3
    invoke-direct {p0}, Lcom/xiaomi/music/opensdk/account/AccountChoiceFragment;-><init>()V
    iput-object p1, p0, Lcom/xiaomi/music/opensdk/account/AccountChoiceFragment;->host:Landroid/app/Activity;
    iput-object p2, p0, Lcom/xiaomi/music/opensdk/account/AccountChoiceFragment;->callback:Lcom/xiaomi/music/opensdk/account/MusicAccountManager$LoginCallback;
    return-void
.end method

.method private complete(Z)V
    .registers 5
    iget-object v0, p0, Lcom/xiaomi/music/opensdk/account/AccountChoiceFragment;->callback:Lcom/xiaomi/music/opensdk/account/MusicAccountManager$LoginCallback;
    const/4 v1, 0x0
    iput-object v1, p0, Lcom/xiaomi/music/opensdk/account/AccountChoiceFragment;->callback:Lcom/xiaomi/music/opensdk/account/MusicAccountManager$LoginCallback;
    iput-object v1, p0, Lcom/xiaomi/music/opensdk/account/AccountChoiceFragment;->host:Landroid/app/Activity;
    :try_start
    invoke-virtual {p0}, Landroid/app/Fragment;->getFragmentManager()Landroid/app/FragmentManager;
    move-result-object v1
    if-eqz v1, :try_end
    invoke-virtual {p0}, Landroid/app/Fragment;->isAdded()Z
    move-result v2
    if-eqz v2, :try_end
    invoke-virtual {v1}, Landroid/app/FragmentManager;->beginTransaction()Landroid/app/FragmentTransaction;
    move-result-object v1
    invoke-virtual {v1, p0}, Landroid/app/FragmentTransaction;->remove(Landroid/app/Fragment;)Landroid/app/FragmentTransaction;
    move-result-object v1
    invoke-virtual {v1}, Landroid/app/FragmentTransaction;->commitAllowingStateLoss()I
    :try_end
    .catch Ljava/lang/RuntimeException; {:try_start .. :try_end} :cleanup_error
    goto :notify
    :cleanup_error
    move-exception v1
    :notify
    invoke-direct {p0}, Lcom/xiaomi/music/opensdk/account/AccountChoiceFragment;->release()V
    if-eqz v0, :end
    if-eqz p1, :failure
    invoke-interface {v0}, Lcom/xiaomi/music/opensdk/account/MusicAccountManager$LoginCallback;->onSuccess()V
    goto :end
    :failure
    const/4 v1, 0x1
    invoke-interface {v0, v1}, Lcom/xiaomi/music/opensdk/account/MusicAccountManager$LoginCallback;->onFail(I)V
    :end
    return-void
.end method

.method public run()V
    .registers 8
    :try_start
    iget-object v0, p0, Lcom/xiaomi/music/opensdk/account/AccountChoiceFragment;->host:Landroid/app/Activity;
    if-eqz v0, :fail
    invoke-virtual {v0}, Landroid/app/Activity;->isFinishing()Z
    move-result v1
    if-nez v1, :fail
    invoke-virtual {v0}, Landroid/app/Activity;->isDestroyed()Z
    move-result v1
    if-nez v1, :fail
    invoke-virtual {v0}, Landroid/app/Activity;->getFragmentManager()Landroid/app/FragmentManager;
    move-result-object v1
    invoke-virtual {v1}, Landroid/app/FragmentManager;->isStateSaved()Z
    move-result v2
    if-nez v2, :fail
    sget-object v3, Lcom/xiaomi/music/opensdk/account/AccountChoiceFragment;->active:Lcom/xiaomi/music/opensdk/account/AccountChoiceFragment;
    if-nez v3, :fail
    const-string v2, "MiAccountChoice"
    invoke-virtual {v1, v2}, Landroid/app/FragmentManager;->findFragmentByTag(Ljava/lang/String;)Landroid/app/Fragment;
    move-result-object v3
    if-nez v3, :fail
    invoke-virtual {v1}, Landroid/app/FragmentManager;->beginTransaction()Landroid/app/FragmentTransaction;
    move-result-object v1
    invoke-virtual {v1, p0, v2}, Landroid/app/FragmentTransaction;->add(Landroid/app/Fragment;Ljava/lang/String;)Landroid/app/FragmentTransaction;
    move-result-object v1
    sput-object p0, Lcom/xiaomi/music/opensdk/account/AccountChoiceFragment;->active:Lcom/xiaomi/music/opensdk/account/AccountChoiceFragment;
    invoke-virtual {v1}, Landroid/app/FragmentTransaction;->commitNow()V
    invoke-static {v0}, Lcom/xiaomi/music/opensdk/account/AccountChoiceFragment;->markAttempted(Landroid/app/Activity;)V

    const-string v2, "com.xiaomi"
    filled-new-array {v2}, [Ljava/lang/String;
    move-result-object v2
    const/4 v0, 0x0
    const/4 v1, 0x0
    const/4 v3, 0x0
    const/4 v4, 0x0
    const/4 v5, 0x0
    const/4 v6, 0x0
    invoke-static/range {v0 .. v6}, Landroid/accounts/AccountManager;->newChooseAccountIntent(Landroid/accounts/Account;Ljava/util/List;[Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;[Ljava/lang/String;Landroid/os/Bundle;)Landroid/content/Intent;
    move-result-object v0
    const/16 v1, 0x4d1
    invoke-virtual {p0, v0, v1}, Landroid/app/Fragment;->startActivityForResult(Landroid/content/Intent;I)V
    :try_end
    .catch Ljava/lang/RuntimeException; {:try_start .. :try_end} :launch_error
    .catch Ljava/lang/LinkageError; {:try_start .. :try_end} :launch_error
    return-void
    :launch_error
    move-exception v0
    :fail
    const/4 v0, 0x0
    invoke-direct {p0, v0}, Lcom/xiaomi/music/opensdk/account/AccountChoiceFragment;->complete(Z)V
    return-void
.end method

.method public onActivityResult(IILandroid/content/Intent;)V
    .registers 5
    invoke-super {p0, p1, p2, p3}, Landroid/app/Fragment;->onActivityResult(IILandroid/content/Intent;)V
    const/16 v0, 0x4d1
    if-ne p1, v0, :end
    const/4 v0, -0x1
    if-ne p2, v0, :not_granted
    invoke-virtual {p0}, Landroid/app/Fragment;->getActivity()Landroid/app/Activity;
    move-result-object v0
    if-eqz v0, :not_granted
    :try_refresh_start
    invoke-static {}, Lcom/xiaomi/music/account/AccountUtils;->onAccountChanged()V
    invoke-static {v0}, Lcom/xiaomi/music/account/AccountUtils;->isLogin(Landroid/content/Context;)Z
    move-result v0
    :try_refresh_end
    .catch Ljava/lang/RuntimeException; {:try_refresh_start .. :try_refresh_end} :refresh_error
    .catch Ljava/lang/LinkageError; {:try_refresh_start .. :try_refresh_end} :refresh_error
    goto :complete
    :refresh_error
    move-exception v0
    :not_granted
    const/4 v0, 0x0
    :complete
    invoke-direct {p0, v0}, Lcom/xiaomi/music/opensdk/account/AccountChoiceFragment;->complete(Z)V
    :end
    return-void
.end method

.method private release()V
    .registers 2
    sget-object v0, Lcom/xiaomi/music/opensdk/account/AccountChoiceFragment;->active:Lcom/xiaomi/music/opensdk/account/AccountChoiceFragment;
    if-ne v0, p0, :end
    const/4 v0, 0x0
    sput-object v0, Lcom/xiaomi/music/opensdk/account/AccountChoiceFragment;->active:Lcom/xiaomi/music/opensdk/account/AccountChoiceFragment;
    :end
    return-void
.end method

.method public onDestroy()V
    .registers 2
    invoke-direct {p0}, Lcom/xiaomi/music/opensdk/account/AccountChoiceFragment;->release()V
    const/4 v0, 0x0
    iput-object v0, p0, Lcom/xiaomi/music/opensdk/account/AccountChoiceFragment;->callback:Lcom/xiaomi/music/opensdk/account/MusicAccountManager$LoginCallback;
    iput-object v0, p0, Lcom/xiaomi/music/opensdk/account/AccountChoiceFragment;->host:Landroid/app/Activity;
    invoke-super {p0}, Landroid/app/Fragment;->onDestroy()V
    return-void
.end method

.method public static request(Landroid/app/Activity;Lcom/xiaomi/music/opensdk/account/MusicAccountManager$LoginCallback;)Z
    .registers 4
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I
    const/16 v1, 0x1a
    if-lt v0, v1, :original
    if-eqz p0, :original
    invoke-static {p0}, Lcom/xiaomi/music/miui/ExtraAccountManager;->getXiaomiAccount(Landroid/content/Context;)Landroid/accounts/Account;
    move-result-object v0
    if-nez v0, :original
    new-instance v0, Lcom/xiaomi/music/opensdk/account/AccountChoiceFragment;
    invoke-direct {v0, p0, p1}, Lcom/xiaomi/music/opensdk/account/AccountChoiceFragment;-><init>(Landroid/app/Activity;Lcom/xiaomi/music/opensdk/account/MusicAccountManager$LoginCallback;)V
    invoke-virtual {p0, v0}, Landroid/app/Activity;->runOnUiThread(Ljava/lang/Runnable;)V
    const/4 v0, 0x1
    return v0
    :original
    const/4 v0, 0x0
    return v0
.end method

.method private static markAttempted(Landroid/app/Activity;)V
    .registers 4
    const-string v0, "morphe_xiaomi_account_choice"
    const/4 v1, 0x0
    invoke-virtual {p0, v0, v1}, Landroid/content/Context;->getSharedPreferences(Ljava/lang/String;I)Landroid/content/SharedPreferences;
    move-result-object v0
    invoke-interface {v0}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences$Editor;
    move-result-object v0
    const-string v1, "auto_requested"
    const/4 v2, 0x1
    invoke-interface {v0, v1, v2}, Landroid/content/SharedPreferences$Editor;->putBoolean(Ljava/lang/String;Z)Landroid/content/SharedPreferences$Editor;
    move-result-object v0
    invoke-interface {v0}, Landroid/content/SharedPreferences$Editor;->apply()V
    return-void
.end method

.method public static maybeStart(Landroid/app/Activity;)V
    .registers 4
    :try_start
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I
    const/16 v1, 0x1a
    if-lt v0, v1, :end
    if-eqz p0, :end
    invoke-virtual {p0}, Landroid/app/Activity;->isFinishing()Z
    move-result v0
    if-nez v0, :end
    invoke-virtual {p0}, Landroid/app/Activity;->isDestroyed()Z
    move-result v0
    if-nez v0, :end
    sget-object v0, Lcom/xiaomi/music/opensdk/account/AccountChoiceFragment;->active:Lcom/xiaomi/music/opensdk/account/AccountChoiceFragment;
    if-nez v0, :end
    const-string v0, "morphe_xiaomi_account_choice"
    const/4 v1, 0x0
    invoke-virtual {p0, v0, v1}, Landroid/content/Context;->getSharedPreferences(Ljava/lang/String;I)Landroid/content/SharedPreferences;
    move-result-object v0
    const-string v2, "auto_requested"
    invoke-interface {v0, v2, v1}, Landroid/content/SharedPreferences;->getBoolean(Ljava/lang/String;Z)Z
    move-result v0
    if-nez v0, :end

    sget-object v0, Lcom/tencent/qqmusiclite/dagger/Components;->INSTANCE:Lcom/tencent/qqmusiclite/dagger/Components;
    invoke-virtual {v0}, Lcom/tencent/qqmusiclite/dagger/Components;->getDagger()Lcom/tencent/qqmusiclite/dagger/DataComponent;
    move-result-object v0
    invoke-interface {v0}, Lcom/tencent/qqmusiclite/dagger/DataComponent;->appModeManager()Lcom/tencent/qqmusiclite/manager/AppModeManager;
    move-result-object v0
    invoke-virtual {v0}, Lcom/tencent/qqmusiclite/manager/AppModeManager;->getOffline()Z
    move-result v0
    if-nez v0, :end
    invoke-static {p0}, Lcom/xiaomi/music/miui/ExtraAccountManager;->getXiaomiAccount(Landroid/content/Context;)Landroid/accounts/Account;
    move-result-object v0
    if-nez v0, :end

    invoke-static {p0}, Lcom/xiaomi/music/opensdk/account/AccountChoiceFragment;->markAttempted(Landroid/app/Activity;)V
    new-instance v0, Landroid/content/Intent;
    const-class v1, Lcom/tencent/qqmusiclite/activity/LoginActivity;
    invoke-direct {v0, p0, v1}, Landroid/content/Intent;-><init>(Landroid/content/Context;Ljava/lang/Class;)V
    invoke-virtual {p0, v0}, Landroid/app/Activity;->startActivity(Landroid/content/Intent;)V
    :try_end
    .catch Ljava/lang/RuntimeException; {:try_start .. :try_end} :error
    .catch Ljava/lang/LinkageError; {:try_start .. :try_end} :error
    :end
    return-void
    :error
    move-exception v0
    return-void
.end method
