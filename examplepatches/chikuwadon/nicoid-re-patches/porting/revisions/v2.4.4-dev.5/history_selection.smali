.method private restoreLocalSelection()V
    .registers 8

    iget-object v0, p0, Le/e/a/LocalReload244$Job;->list:Landroid/widget/ListView;
    iget-object v1, p0, Le/e/a/LocalReload244$Job;->fragment:Lcom/sauzask/nicoid/NicoidVideoListFragment;
    iget v2, p0, Le/e/a/LocalReload244$Job;->type:I
    const/16 v3, 0x8
    if-eq v2, v3, :history

    invoke-static {v1, v0}, Le/e/a/LocalReload244;->top(Ljava/lang/Object;Landroid/widget/ListView;)V
    return-void

    :history
    invoke-static {v0}, Le/e/a/SmoothTabRestore204;->cancel244(Landroid/widget/ListView;)V
    iget-object v1, v1, Lcom/sauzask/nicoid/NicoidVideoListFragment;->a0:Ljava/util/ArrayList;
    invoke-virtual {v1}, Ljava/util/ArrayList;->isEmpty()Z
    move-result v2
    if-nez v2, :done

    iget-object v2, p0, Le/e/a/LocalReload244$Job;->historyAnchor:[Ljava/lang/Object;
    const/4 v3, 0x0
    const/4 v4, 0x0
    if-eqz v2, :apply

    aget-object v5, v2, v3
    check-cast v5, Ljava/lang/String;
    const/4 v6, 0x1
    aget-object v6, v2, v6
    check-cast v6, Ljava/lang/Integer;
    invoke-virtual {v6}, Ljava/lang/Integer;->intValue()I
    move-result v6
    invoke-static {v1, v5, v6}, Le/e/a/TabMotion241;->findRow246(Ljava/util/ArrayList;Ljava/lang/String;I)I
    move-result v3
    if-ltz v3, :done
    invoke-virtual {v0}, Landroid/widget/ListView;->getHeaderViewsCount()I
    move-result v1
    add-int/2addr v3, v1
    const/4 v4, 0x2
    aget-object v4, v2, v4
    check-cast v4, Ljava/lang/Integer;
    invoke-virtual {v4}, Ljava/lang/Integer;->intValue()I
    move-result v4

    :apply
    invoke-virtual {v0, v3, v4}, Landroid/widget/ListView;->setSelectionFromTop(II)V

    :done
    return-void
.end method
