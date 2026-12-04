.class public final Lhaodh/ReaderFailure;
.super Ljava/lang/Object;

.method public static preserve(Lq1j;ILjava/lang/String;)Z
    .locals 3
    invoke-static {p0, p1}, Lhaodh/ReaderAnchor;->hasSource(Ljava/lang/Object;I)Z
    move-result v0
    if-eqz v0, :no
    iget-object v0, p0, Lq1j;->i1:Lbdb;
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;
    move-result-object v1
    invoke-virtual {v0, v1}, Lbdb;->b(Ljava/lang/Object;)Ljava/lang/Object;
    move-result-object v0
    check-cast v0, Lldi;
    if-eqz v0, :no
    move-object v2, v0
    iget-object v0, v0, Lldi;->d:Ltd0;
    invoke-static {v0}, Ldmh;->A0(Ljava/lang/CharSequence;)Z
    move-result v0
    if-nez v0, :no
    invoke-static {p0, p1, v2}, Lhaodh/ReaderViewport;->prepare(Lq1j;ILldi;)V
    :try_start
    sget-object v0, Lpp0;->a:Ll2i;
    invoke-virtual {v0}, Ll2i;->getValue()Ljava/lang/Object;
    move-result-object v0
    check-cast v0, Lsw;
    iget-object v0, v0, Lsw;->a:Landroid/content/Context;
    invoke-static {v0}, Lhaodh/ReaderNotice;->failed(Landroid/content/Context;)V
    :try_end
    .catch Ljava/lang/Exception; {:try_start .. :try_end} :notice_failed
    goto :preserved
    :notice_failed
    move-exception v0
    :preserved
    const/4 v0, 0x1
    return v0
    :no
    const/4 v0, 0x0
    return v0
.end method
