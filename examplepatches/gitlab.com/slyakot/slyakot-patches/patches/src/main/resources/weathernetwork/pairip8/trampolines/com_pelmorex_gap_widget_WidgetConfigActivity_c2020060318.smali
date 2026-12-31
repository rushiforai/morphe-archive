    invoke-static {p0}, Lcom/pelmorex/gap/widget/WidgetConfigActivity;->onResume$jt4XNWiu(Landroidx/fragment/app/v;)V
    iget-boolean v0, p0, Lcom/pelmorex/gap/widget/WidgetConfigActivity;->A:Z
    if-eqz v0, :cond_0
    const/4 v0, 0x0
    iput-boolean v0, p0, Lcom/pelmorex/gap/widget/WidgetConfigActivity;->A:Z
    invoke-static {p0}, Lcom/pelmorex/gap/widget/WidgetConfigActivity;->s0$ccClahrB(Lcom/pelmorex/gap/widget/WidgetConfigActivity;)Z
    move-result v0
    if-eqz v0, :cond_0
    invoke-static {p0}, Lcom/pelmorex/gap/widget/WidgetConfigActivity;->c0$GrhvUgah(Lcom/pelmorex/gap/widget/WidgetConfigActivity;)V
    :cond_0
    return-void
