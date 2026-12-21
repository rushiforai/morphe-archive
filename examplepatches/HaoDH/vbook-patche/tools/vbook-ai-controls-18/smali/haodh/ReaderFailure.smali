.class public final Lhaodh/ReaderFailure;
.super Ljava/lang/Object;

.method public static preserve(Lwqk;ILjava/lang/String;)Z
    .locals 3
    invoke-static {p0, p1}, Lhaodh/ReaderAnchor;->hasSource(Ljava/lang/Object;I)Z
    move-result v0
    if-eqz v0, :no
    iget-object v0, p0, Lwqk;->k1:Lbac;
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;
    move-result-object v1
    invoke-virtual {v0, v1}, Lbac;->b(Ljava/lang/Object;)Ljava/lang/Object;
    move-result-object v0
    check-cast v0, Ld1k;
    if-eqz v0, :no
    move-object v2, v0
    iget-object v0, v0, Ld1k;->d:Lgf0;
    invoke-static {v0}, Lf8j;->o0(Ljava/lang/CharSequence;)Z
    move-result v0
    if-nez v0, :no
    invoke-static {p0, p1, v2}, Lhaodh/ReaderViewport;->prepare(Lwqk;ILd1k;)V
    :try_start
    sget-object v0, Lot0;->a:Lyoj;
    invoke-virtual {v0}, Lyoj;->getValue()Ljava/lang/Object;
    move-result-object v0
    check-cast v0, Lzx;
    iget-object v0, v0, Lzx;->a:Landroid/content/Context;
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
