.class public final Lhaodh/ReaderPreview;
.super Ljava/lang/Object;

.method public static publish(Lybj;ILud0;)V
    .locals 10
    invoke-static {p0, p1}, Lhaodh/SavedReader;->shown(Ljava/lang/Object;I)Z
    move-result v0
    if-nez v0, :done
    iget v0, p0, Lybj;->t1:I
    if-ne p1, v0, :done
    invoke-virtual {p0}, Ltyj;->G()Z
    move-result v0
    if-eqz v0, :done
    iget-object v0, p0, Ltyj;->W:Luph;
    invoke-virtual {v0}, Luph;->getValue()Ljava/lang/Object;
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
    iget-object v0, p0, Lybj;->i1:Lmjb;
    invoke-virtual {v0, v9}, Lmjb;->b(Ljava/lang/Object;)Ljava/lang/Object;
    move-result-object v0
    check-cast v0, Lcoi;
    if-eqz v0, :publish
    iget-boolean v0, v0, Lcoi;->a:Z
    if-eqz v0, :done
    :publish
    invoke-static {p0, p1, p2}, Lhaodh/ReaderAnchor;->remember(Ljava/lang/Object;ILjava/lang/CharSequence;)V
    new-instance v0, Lcoi;
    const/4 v1, 0x0
    const/4 v2, 0x0
    const/4 v3, 0x0
    move-object v4, p2
    const/4 v5, 0x0
    const/4 v6, 0x0
    const/4 v7, 0x0
    const/16 v8, 0xe4
    invoke-direct/range {v0 .. v8}, Lcoi;-><init>(ZZLjava/lang/String;Lud0;Ljava/util/ArrayList;Ljava/util/List;Ljava/util/List;I)V
    iget-object v1, p0, Lybj;->i1:Lmjb;
    invoke-virtual {v1, v9, v0}, Lmjb;->e(Ljava/lang/Object;Ljava/lang/Object;)V
    iget-boolean v0, p0, Lybj;->p1:Z
    if-nez v0, :refresh
    invoke-virtual {p2}, Lud0;->length()I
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
    invoke-static/range {v0 .. v6}, Lybj;->j1(Lybj;IIFIFI)Ld1j;
    move-result-object v0
    invoke-static {p0, v0}, Lhaodh/ReaderAnchor;->pending(Ljava/lang/Object;Ljava/lang/Object;)V
    const/4 v0, 0x1
    iput-boolean v0, p0, Lybj;->p1:Z
    :refresh
    invoke-virtual {p0}, Lybj;->B1()V
    invoke-static {p0, p1}, Lhaodh/ReaderReady;->publish(Ljava/lang/Object;I)V
    const-string v0, "HaoDHReader"
    const-string v1, "Original preview published"
    invoke-static {v0, v1}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I
    :done
    return-void
.end method
