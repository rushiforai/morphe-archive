    invoke-static {p0, p1}, Lcom/pelmorex/gap/widget/WidgetConfigActivity;->onCreate$dkdB8Neq(Landroidx/fragment/app/v;Landroid/os/Bundle;)V
    const/4 p1, 0x0
    invoke-static {p0, p1}, Lcom/pelmorex/gap/widget/WidgetConfigActivity;->setResult$IP7IjwYR(Landroid/app/Activity;I)V
    invoke-static {p0}, Lcom/pelmorex/gap/widget/WidgetConfigActivity;->getIntent$5xsKsZZJ(Landroid/app/Activity;)Landroid/content/Intent;
    move-result-object v0
    if-eqz v0, :cond_0
    invoke-static {v0}, Lcom/pelmorex/gap/widget/WidgetConfigActivity;->getExtras$GtQwDOVW(Landroid/content/Intent;)Landroid/os/Bundle;
    move-result-object v0
    if-eqz v0, :cond_0
    const-string v1, "appWidgetId"
    invoke-static {v0, v1, p1}, Lcom/pelmorex/gap/widget/WidgetConfigActivity;->getInt$R2z29aBs(Landroid/os/BaseBundle;Ljava/lang/String;I)I
    move-result p1
    :cond_0
    iput p1, p0, Lcom/pelmorex/gap/widget/WidgetConfigActivity;->o:I
    if-nez p1, :cond_1
    invoke-static {p0}, Lcom/pelmorex/gap/widget/WidgetConfigActivity;->finish$S6cp5OzS(Landroid/app/Activity;)V
    return-void
    :cond_1
    sget p1, Luf/D;->e:I
    invoke-static {p0, p1}, Lcom/pelmorex/gap/widget/WidgetConfigActivity;->setContentView$8VBTF7U3(Landroidx/appcompat/app/d;I)V
    sget p1, Luf/C;->f:I
    invoke-static {p0, p1}, Lcom/pelmorex/gap/widget/WidgetConfigActivity;->findViewById$4qZ7DPQT(Landroidx/appcompat/app/d;I)Landroid/view/View;
    move-result-object p1
    new-instance v0, Lxf/k;
    invoke-direct {v0}, Lxf/k;-><init>()V
    invoke-static {p1, v0}, Landroidx/core/view/S;->y0(Landroid/view/View;Landroidx/core/view/D;)V
    invoke-static {p0}, Lcom/pelmorex/gap/widget/WidgetConfigActivity;->F0$kqTddu1w(Lcom/pelmorex/gap/widget/WidgetConfigActivity;)V
    sget-object p1, Lxf/H;->a:Lxf/H;
    iget v0, p0, Lcom/pelmorex/gap/widget/WidgetConfigActivity;->o:I
    invoke-static {p1, p0, v0}, Lcom/pelmorex/gap/widget/WidgetConfigActivity;->w$bw9kewVK(Lxf/H;Landroid/content/Context;I)Lcom/pelmorex/gap/widget/i;
    move-result-object p1
    if-nez p1, :cond_2
    sget-object p1, Lcom/pelmorex/gap/widget/i;->j:Lcom/pelmorex/gap/widget/i$a;
    invoke-static {p1}, Lcom/pelmorex/gap/widget/WidgetConfigActivity;->a$f0ALut52(Lcom/pelmorex/gap/widget/i$a;)Lcom/pelmorex/gap/widget/i;
    move-result-object p1
    :cond_2
    invoke-static {p1}, Lcom/pelmorex/gap/widget/WidgetConfigActivity;->i$uhhBwDkW(Lcom/pelmorex/gap/widget/i;)Z
    move-result v0
    iput-boolean v0, p0, Lcom/pelmorex/gap/widget/WidgetConfigActivity;->u:Z
    invoke-static {p0, p1}, Lcom/pelmorex/gap/widget/WidgetConfigActivity;->j0$UJGvNeAQ(Lcom/pelmorex/gap/widget/WidgetConfigActivity;Lcom/pelmorex/gap/widget/i;)V
    invoke-static {p0, p1}, Lcom/pelmorex/gap/widget/WidgetConfigActivity;->e0$geMSbGzC(Lcom/pelmorex/gap/widget/WidgetConfigActivity;Lcom/pelmorex/gap/widget/i;)V
    invoke-static {p0, p1}, Lcom/pelmorex/gap/widget/WidgetConfigActivity;->i0$CoG8wZh8(Lcom/pelmorex/gap/widget/WidgetConfigActivity;Lcom/pelmorex/gap/widget/i;)V
    sget p1, Luf/C;->i:I
    invoke-static {p0, p1}, Lcom/pelmorex/gap/widget/WidgetConfigActivity;->findViewById$QZkwa4Vz(Landroidx/appcompat/app/d;I)Landroid/view/View;
    move-result-object p1
    new-instance v0, Lxf/l;
    invoke-direct {v0, p0}, Lxf/l;-><init>(Lcom/pelmorex/gap/widget/WidgetConfigActivity;)V
    invoke-static {p1, v0}, Lcom/pelmorex/gap/widget/WidgetConfigActivity;->setOnClickListener$Qkk4Q71j(Landroid/view/View;Landroid/view/View$OnClickListener;)V
    return-void
