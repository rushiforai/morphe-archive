.method static refreshHistory(Ljava/lang/Object;)Z
    .registers 8

    instance-of v0, p0, Lcom/sauzask/nicoid/NicoidVideoListFragment;
    if-eqz v0, :unhandled
    move-object v1, p0
    check-cast v1, Lcom/sauzask/nicoid/NicoidVideoListFragment;
    iget v0, v1, Lcom/sauzask/nicoid/NicoidVideoListFragment;->g0:I
    const/16 v2, 0x8
    if-ne v0, v2, :unhandled

    iget-boolean v0, v1, Lcom/sauzask/nicoid/NicoidVideoListFragment;->l0:Z
    if-eqz v0, :unhandled
    iget-object v2, v1, Lcom/sauzask/nicoid/NicoidVideoListFragment;->o0:Landroid/app/Activity;
    if-eqz v2, :unhandled
    iget-object v3, v1, Lcom/sauzask/nicoid/NicoidVideoListFragment;->b0:Landroid/widget/ListView;
    if-eqz v3, :unhandled
    iget-boolean v0, v1, Lcom/sauzask/nicoid/NicoidVideoListFragment;->k0:Z
    if-nez v0, :handled

    new-instance v0, Le/e/a/LocalReload244$Job;
    const/4 v4, 0x0
    const/4 v5, 0x0
    invoke-direct/range {v0 .. v5}, Le/e/a/LocalReload244$Job;-><init>(Lcom/sauzask/nicoid/NicoidVideoListFragment;Landroid/app/Activity;Landroid/widget/ListView;Le/e/a/SearchSwipe;Le/e/a/LocalReload244$CachePull;)V
    invoke-static {v0}, Le/e/a/LocalReload244;->launch(Le/e/a/LocalReload244$Job;)V

    :handled
    const/4 v0, 0x1
    return v0

    :unhandled
    const/4 v0, 0x0
    return v0
.end method
