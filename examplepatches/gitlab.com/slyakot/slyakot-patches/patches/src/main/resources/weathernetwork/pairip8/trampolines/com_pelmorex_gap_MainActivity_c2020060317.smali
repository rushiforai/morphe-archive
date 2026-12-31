    invoke-static {p0}, Lcom/pelmorex/gap/MainActivity;->getResources$goc8vZZp(Landroidx/appcompat/app/d;)Landroid/content/res/Resources;
    move-result-object p1
    invoke-static {p1}, Lcom/pelmorex/gap/MainActivity;->getConfiguration$GKyx6hyF(Landroid/content/res/Resources;)Landroid/content/res/Configuration;
    move-result-object p1
    const-string v0, "getConfiguration(...)"
    invoke-static {p1, v0}, Lkotlin/jvm/internal/Intrinsics;->checkNotNullExpressionValue(Ljava/lang/Object;Ljava/lang/String;)V
    invoke-static {p0, p1}, Lcom/pelmorex/gap/MainActivity;->R$yzfzlugq(Lcom/pelmorex/gap/MainActivity;Landroid/content/res/Configuration;)V
    invoke-static {p0}, Lcom/pelmorex/gap/MainActivity;->V$8HKouGkS(Lcom/pelmorex/gap/MainActivity;)V
    sget-object p1, LSh/d;->a:LSh/d;
    invoke-static {p1, p0}, Lcom/pelmorex/gap/MainActivity;->k$UgqGLVV8(LSh/d;Landroid/app/Activity;)V
    const/4 p1, 0x0
    invoke-static {p0, p1}, Lcom/pelmorex/gap/MainActivity;->onCreate$gkz5aBtL(Lcom/facebook/react/ReactActivity;Landroid/os/Bundle;)V
    invoke-static {p0}, Lcom/pelmorex/gap/MainActivity;->U$yfBT6dtw(Lcom/pelmorex/gap/MainActivity;)V
    sget-object v0, Luf/m;->a:Luf/m;
    invoke-static {p0}, Lcom/pelmorex/gap/MainActivity;->getIntent$fKdkvUxP(Landroid/app/Activity;)Landroid/content/Intent;
    move-result-object v1
    invoke-static {v0, p0, v1, p1}, Lcom/pelmorex/gap/MainActivity;->c$7F6hxIK9(Luf/m;Landroid/content/Context;Landroid/content/Intent;Lcom/facebook/react/bridge/ReactContext;)V
    return-void
