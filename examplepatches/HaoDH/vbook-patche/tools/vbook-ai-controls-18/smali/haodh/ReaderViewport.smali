.class public final Lhaodh/ReaderViewport;
.super Ljava/lang/Object;

.method public static prepare(Lwqk;ILd1k;)V
    .locals 10
    iget v0, p0, Lwqk;->y1:I
    if-ne p1, v0, :done
    invoke-static {p0, p1}, Lhaodh/ReaderAnchor;->hasSource(Ljava/lang/Object;I)Z
    move-result v0
    if-eqz v0, :done
    invoke-virtual {p0}, Lwqk;->O0()Ldne;
    move-result-object v7
    if-eqz v7, :done
    iget-object v0, v7, Ldne;->a:Ljava/lang/Object;
    check-cast v0, Ljava/lang/Number;
    invoke-virtual {v0}, Ljava/lang/Number;->intValue()I
    move-result v0
    if-ne p1, v0, :done
    iget-object v0, v7, Ldne;->b:Ljava/lang/Object;
    check-cast v0, Ljava/lang/Number;
    invoke-virtual {v0}, Ljava/lang/Number;->intValue()I
    move-result v3
    if-ltz v3, :done
    iget-object v0, p0, Lwqk;->k1:Lbac;
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;
    move-result-object v1
    invoke-virtual {v0, v1}, Lbac;->b(Ljava/lang/Object;)Ljava/lang/Object;
    move-result-object v0
    check-cast v0, Ld1k;
    if-eqz v0, :done
    iget-object v0, v0, Ld1k;->d:Lgf0;
    invoke-virtual {v0}, Lgf0;->length()I
    move-result v4
    iget-object v2, p2, Ld1k;->d:Lgf0;
    move-object v0, p0
    move v1, p1
    invoke-static {v0, v1, v2, v3, v4}, Lhaodh/ReaderAnchor;->viewport(Ljava/lang/Object;ILjava/lang/CharSequence;II)I
    move-result v2
    const/4 v3, 0x0
    const/4 v4, 0x0
    const/4 v5, 0x0
    const/16 v6, 0x1c
    invoke-static/range {v0 .. v6}, Lwqk;->n1(Lwqk;IIFIFI)Lhfk;
    move-result-object v7
    invoke-static {p0, v7}, Lhaodh/ReaderAnchor;->pending(Ljava/lang/Object;Ljava/lang/Object;)V
    :done
    return-void
.end method

.method public static choose(Lwqk;Lhfk;)Lhfk;
    .locals 2
    # Explicit navigation must not consume a delayed layout anchor.
    if-nez p1, :explicit
    invoke-static {p0}, Lhaodh/ReaderAnchor;->take(Ljava/lang/Object;)Ljava/lang/Object;
    move-result-object v0
    check-cast v0, Lhfk;
    iget v1, p0, Lwqk;->y1:I
    invoke-static {v0, p1, v1}, Lhaodh/ReaderAnchor;->choice(Ljava/lang/Object;Ljava/lang/Object;I)V
    if-nez p1, :explicit
    if-eqz v0, :explicit
    iget v1, v0, Lhfk;->a:I
    iget p0, p0, Lwqk;->y1:I
    if-ne v1, p0, :explicit
    return-object v0
    :explicit
    return-object p1
.end method


.method public static restore(Lwqk;Lhfk;)Lhfk;
    .locals 7
    invoke-static {p0}, Lhaodh/ReaderAnchor;->take(Ljava/lang/Object;)Ljava/lang/Object;
    move-result-object v0
    check-cast v0, Lhfk;
    if-eqz v0, :fallback
    iget v1, v0, Lhfk;->a:I
    iget v2, p0, Lwqk;->y1:I
    if-ne v1, v2, :fallback
    return-object v0
    :fallback
    invoke-static {p0}, Lhaodh/ReaderCold;->shown(Ljava/lang/Object;)Z
    move-result v0
    if-eqz v0, :original_fallback
    invoke-virtual {p0}, Lwqk;->O0()Ldne;
    move-result-object v6
    if-eqz v6, :original_fallback
    iget-object v0, v6, Ldne;->a:Ljava/lang/Object;
    check-cast v0, Ljava/lang/Number;
    invoke-virtual {v0}, Ljava/lang/Number;->intValue()I
    move-result v1
    iget v0, p0, Lwqk;->y1:I
    if-ne v0, v1, :original_fallback
    iget-object v0, v6, Ldne;->b:Ljava/lang/Object;
    check-cast v0, Ljava/lang/Number;
    invoke-virtual {v0}, Ljava/lang/Number;->intValue()I
    move-result v2
    if-ltz v2, :original_fallback
    move-object v0, p0
    const/4 v3, 0x0
    const/4 v4, 0x0
    const/4 v5, 0x0
    const/16 v6, 0x1c
    invoke-static/range {v0 .. v6}, Lwqk;->n1(Lwqk;IIFIFI)Lhfk;
    move-result-object v0
    return-object v0
    :original_fallback
    return-object p1
.end method

.method public static current(Lwqk;I)Z
    .locals 1
    invoke-static {p0, p1}, Lhaodh/ReaderAnchor;->hasSource(Ljava/lang/Object;I)Z
    move-result v0
    if-nez v0, :scoped
    # Navigation protection outlives the bounded text-alignment cache.
    iget-object v0, p0, Lrel;->X:Lw0j;
    invoke-virtual {v0}, Lw0j;->getValue()Ljava/lang/Object;
    move-result-object v0
    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;
    move-result-object v0
    invoke-static {v0}, Lhaodh/BoundedAiQueue;->allowed(Ljava/lang/String;)Z
    move-result v0
    if-eqz v0, :yes
    :scoped
    iget v0, p0, Lwqk;->y1:I
    if-ne p1, v0, :no
    :yes
    const/4 v0, 0x1
    return v0
    :no
    const/4 v0, 0x0
    return v0
.end method
