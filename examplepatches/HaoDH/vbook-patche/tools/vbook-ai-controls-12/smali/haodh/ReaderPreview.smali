.class public final Lhaodh/ReaderPreview;
.super Ljava/lang/Object;

.method public static publish(Lq1j;ILtd0;)V
    .locals 10
    invoke-static {p0, p1}, Lhaodh/SavedReader;->shown(Ljava/lang/Object;I)Z
    move-result v0
    if-nez v0, :done
    iget v0, p0, Lq1j;->t1:I
    if-ne p1, v0, :done
    invoke-virtual {p0}, Lqoj;->F()Z
    move-result v0
    if-eqz v0, :done
    iget-object v0, p0, Lqoj;->W:Lveh;
    invoke-virtual {v0}, Lveh;->getValue()Ljava/lang/Object;
    move-result-object v0
    const-string v1, "197de470c37763badfff4eac96dd2e1b"
    invoke-virtual {v1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
    move-result v1
    if-nez v1, :eligible
    const-string v1, "6910cba463b7d84ec5281da0045facb2"
    invoke-virtual {v1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
    move-result v1
    if-eqz v1, :done
    :eligible
    new-instance v9, Ljava/lang/Integer;
    invoke-direct {v9, p1}, Ljava/lang/Integer;-><init>(I)V
    iget-object v0, p0, Lq1j;->i1:Lbdb;
    invoke-virtual {v0, v9}, Lbdb;->b(Ljava/lang/Object;)Ljava/lang/Object;
    move-result-object v0
    check-cast v0, Lldi;
    if-eqz v0, :publish
    iget-boolean v0, v0, Lldi;->a:Z
    if-eqz v0, :done
    :publish
    invoke-static {p0, p1, p2}, Lhaodh/ReaderAnchor;->remember(Ljava/lang/Object;ILjava/lang/CharSequence;)V
    new-instance v0, Lldi;
    const/4 v1, 0x0
    const/4 v2, 0x0
    const/4 v3, 0x0
    move-object v4, p2
    const/4 v5, 0x0
    const/4 v6, 0x0
    const/4 v7, 0x0
    const/16 v8, 0xe4
    invoke-direct/range {v0 .. v8}, Lldi;-><init>(ZZLjava/lang/String;Ltd0;Ljava/util/ArrayList;Ljava/util/List;Ljava/util/List;I)V
    iget-object v1, p0, Lq1j;->i1:Lbdb;
    invoke-virtual {v1, v9, v0}, Lbdb;->e(Ljava/lang/Object;Ljava/lang/Object;)V
    iget-boolean v0, p0, Lq1j;->p1:Z
    if-nez v0, :refresh
    invoke-virtual {p2}, Ltd0;->length()I
    move-result v0
    invoke-static {p0, p1, v0}, Lhaodh/ReaderCold;->position(Ljava/lang/Object;II)I
    move-result v2
    if-ltz v2, :refresh
    move-object v0, p0
    move v1, p1
    const/4 v3, 0x0
    const/4 v4, 0x0
    const/4 v5, 0x0
    const/16 v6, 0x1c
    invoke-static/range {v0 .. v6}, Lq1j;->j1(Lq1j;IIFIFI)Luqi;
    move-result-object v0
    invoke-static {p0, v0}, Lhaodh/ReaderAnchor;->pending(Ljava/lang/Object;Ljava/lang/Object;)V
    const/4 v0, 0x1
    iput-boolean v0, p0, Lq1j;->p1:Z
    :refresh
    invoke-virtual {p0}, Lq1j;->B1()V
    invoke-static {p0, p1}, Lhaodh/ReaderReady;->publish(Ljava/lang/Object;I)V
    const-string v0, "HaoDHReader"
    const-string v1, "Original preview published"
    invoke-static {v0, v1}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I
    :done
    return-void
.end method
