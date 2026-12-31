    invoke-static {p0}, Lcom/pelmorex/gap/MainApplication;->onCreate$ibL8aNna(Landroid/app/Application;)V
    sget-object v0, Lnk/a;->a:Lnk/a$b;
    new-instance v1, Lvf/a;
    invoke-direct {v1}, Lvf/a;-><init>()V
    invoke-static {v0, v1}, Lcom/pelmorex/gap/MainApplication;->r$uXT0DSHp(Lnk/a$b;Lnk/a$c;)V
    invoke-static {p0}, Lsb/f;->u(Landroid/content/Context;)Lsb/f;
    sget-object v0, Luf/o;->a:Luf/o;
    invoke-static {v0, p0}, Lcom/pelmorex/gap/MainApplication;->a$AEdvWpx1(Luf/o;Landroid/content/Context;)V
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I
    const/16 v1, 0x1c
    if-lt v0, v1, :cond_0
    invoke-static {p0}, Lcom/pelmorex/gap/MainApplication;->getPackageName$06qo6BAe(Landroid/content/Context;)Ljava/lang/String;
    move-result-object v0
    invoke-static {}, Landroid/app/Application;->getProcessName()Ljava/lang/String;
    move-result-object v1
    invoke-static {v0, v1}, Lkotlin/jvm/internal/Intrinsics;->areEqual(Ljava/lang/Object;Ljava/lang/Object;)Z
    move-result v0
    if-eqz v0, :cond_1
    :cond_0
    sget-object v0, Lcom/pelmorex/gap/MainApplication;->b:Lcom/pelmorex/gap/MainApplication$a;
    invoke-static {v0}, Lcom/pelmorex/gap/MainApplication;->a$RUYJWUIY(Lcom/pelmorex/gap/MainApplication$a;)Lcj/L;
    move-result-object v1
    invoke-static {}, Lcj/a0;->b()Lcj/H;
    move-result-object v2
    new-instance v4, Lcom/pelmorex/gap/MainApplication$b;
    const/4 v0, 0x0
    invoke-direct {v4, p0, v0}, Lcom/pelmorex/gap/MainApplication$b;-><init>(Lcom/pelmorex/gap/MainApplication;LPi/b;)V
    const/4 v5, 0x2
    const/4 v6, 0x0
    const/4 v3, 0x0
    invoke-static/range {v1 .. v6}, Lkotlinx/coroutines/BuildersKt;->launch$default(Lcj/L;Lkotlin/coroutines/CoroutineContext;Lcj/N;Lkotlin/jvm/functions/Function2;ILjava/lang/Object;)Lcj/x0;
    new-instance v0, Lcom/pelmorex/gap/ads/u;
    invoke-direct {v0}, Lcom/pelmorex/gap/ads/u;-><init>()V
    invoke-static {p0, v0}, Lcom/pelmorex/gap/MainApplication;->registerActivityLifecycleCallbacks$9incg4tW(Landroid/app/Application;Landroid/app/Application$ActivityLifecycleCallbacks;)V
    sget-object v0, Lcom/pelmorex/gap/BreadcrumbsModule;->Companion:Lcom/pelmorex/gap/BreadcrumbsModule$b;
    invoke-static {v0, p0}, Lcom/pelmorex/gap/MainApplication;->b$XEWONi0b(Lcom/pelmorex/gap/BreadcrumbsModule$b;Landroid/content/Context;)V
    :cond_1
    sget-object v0, Lcom/facebook/react/defaults/DefaultNewArchitectureEntryPoint;->INSTANCE:Lcom/facebook/react/defaults/DefaultNewArchitectureEntryPoint;
    :try_start_0
    const-string v1, "stable"
    sget-object v2, Ljava/util/Locale;->ROOT:Ljava/util/Locale;
    invoke-static {v1, v2}, Lcom/pelmorex/gap/MainApplication;->toUpperCase$or83Yz2m(Ljava/lang/String;Ljava/util/Locale;)Ljava/lang/String;
    move-result-object v1
    const-string v2, "toUpperCase(...)"
    invoke-static {v1, v2}, Lkotlin/jvm/internal/Intrinsics;->checkNotNullExpressionValue(Ljava/lang/Object;Ljava/lang/String;)V
    invoke-static {v1}, LU7/d;->valueOf(Ljava/lang/String;)LU7/d;
    move-result-object v1
    :try_end_0
    goto :goto_0
    :catch_0
    sget-object v1, LU7/d;->c:LU7/d;
    :goto_0
    invoke-static {v0, v1}, Lcom/pelmorex/gap/MainApplication;->setReleaseLevel$REH2sZFT(Lcom/facebook/react/defaults/DefaultNewArchitectureEntryPoint;LU7/d;)V
    invoke-static {p0}, Lcom/facebook/react/H;->a(Landroid/content/Context;)V
    invoke-static {p0}, LYf/a;->b(Landroid/app/Application;)V
    return-void
