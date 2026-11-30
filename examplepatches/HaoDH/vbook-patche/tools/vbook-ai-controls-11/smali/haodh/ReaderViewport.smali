.class public final Lhaodh/ReaderViewport;
.super Ljava/lang/Object;

.method public static prepare(Liri;ILy3i;)V
    .locals 10
    iget v0, p0, Liri;->u1:I
    if-ne p1, v0, :done
    invoke-static {p0, p1}, Lhaodh/ReaderAnchor;->hasSource(Ljava/lang/Object;I)Z
    move-result v0
    if-eqz v0, :done
    invoke-virtual {p0}, Liri;->K0()Lr6d;
    move-result-object v7
    if-eqz v7, :done
    iget-object v0, v7, Lr6d;->a:Ljava/lang/Object;
    check-cast v0, Ljava/lang/Number;
    invoke-virtual {v0}, Ljava/lang/Number;->intValue()I
    move-result v0
    if-ne p1, v0, :done
    iget-object v0, v7, Lr6d;->b:Ljava/lang/Object;
    check-cast v0, Ljava/lang/Number;
    invoke-virtual {v0}, Ljava/lang/Number;->intValue()I
    move-result v3
    if-ltz v3, :done
    iget-object v0, p0, Liri;->j1:Lq9b;
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;
    move-result-object v1
    invoke-virtual {v0, v1}, Lq9b;->b(Ljava/lang/Object;)Ljava/lang/Object;
    move-result-object v0
    check-cast v0, Ly3i;
    if-eqz v0, :done
    invoke-virtual {v0}, Ly3i;->c()Lid0;
    move-result-object v0
    invoke-virtual {v0}, Lid0;->length()I
    move-result v4
    invoke-virtual {p2}, Ly3i;->c()Lid0;
    move-result-object v2
    move-object v0, p0
    move v1, p1
    invoke-static {v0, v1, v2, v3, v4}, Lhaodh/ReaderAnchor;->viewport(Ljava/lang/Object;ILjava/lang/CharSequence;II)I
    move-result v2
    const/4 v3, 0x0
    const/4 v4, 0x0
    const/4 v5, 0x0
    const/16 v6, 0x1c
    invoke-static/range {v0 .. v6}, Liri;->h1(Liri;IIFIFI)Lugi;
    move-result-object v7
    invoke-static {p0, v7}, Lhaodh/ReaderAnchor;->pending(Ljava/lang/Object;Ljava/lang/Object;)V
    :done
    return-void
.end method

.method public static choose(Liri;Lugi;)Lugi;
    .locals 2
    # Explicit navigation must not consume a delayed layout anchor.
    if-nez p1, :explicit
    invoke-static {p0}, Lhaodh/ReaderAnchor;->take(Ljava/lang/Object;)Ljava/lang/Object;
    move-result-object v0
    check-cast v0, Lugi;
    iget v1, p0, Liri;->u1:I
    invoke-static {v0, p1, v1}, Lhaodh/ReaderAnchor;->choice(Ljava/lang/Object;Ljava/lang/Object;I)V
    if-nez p1, :explicit
    if-eqz v0, :explicit
    invoke-virtual {v0}, Lugi;->b()I
    move-result v1
    iget p0, p0, Liri;->u1:I
    if-ne v1, p0, :explicit
    return-object v0
    :explicit
    return-object p1
.end method


.method public static restore(Liri;Lugi;)Lugi;
    .locals 7
    invoke-static {p0}, Lhaodh/ReaderAnchor;->take(Ljava/lang/Object;)Ljava/lang/Object;
    move-result-object v0
    check-cast v0, Lugi;
    if-eqz v0, :fallback
    invoke-virtual {v0}, Lugi;->b()I
    move-result v1
    iget v2, p0, Liri;->u1:I
    if-ne v1, v2, :fallback
    return-object v0
    :fallback
    invoke-static {p0}, Lhaodh/ReaderCold;->shown(Ljava/lang/Object;)Z
    move-result v0
    if-eqz v0, :original_fallback
    invoke-virtual {p0}, Liri;->K0()Lr6d;
    move-result-object v6
    if-eqz v6, :original_fallback
    iget-object v0, v6, Lr6d;->a:Ljava/lang/Object;
    check-cast v0, Ljava/lang/Number;
    invoke-virtual {v0}, Ljava/lang/Number;->intValue()I
    move-result v1
    iget v0, p0, Liri;->u1:I
    if-ne v0, v1, :original_fallback
    iget-object v0, v6, Lr6d;->b:Ljava/lang/Object;
    check-cast v0, Ljava/lang/Number;
    invoke-virtual {v0}, Ljava/lang/Number;->intValue()I
    move-result v2
    if-ltz v2, :original_fallback
    move-object v0, p0
    const/4 v3, 0x0
    const/4 v4, 0x0
    const/4 v5, 0x0
    const/16 v6, 0x1c
    invoke-static/range {v0 .. v6}, Liri;->h1(Liri;IIFIFI)Lugi;
    move-result-object v0
    return-object v0
    :original_fallback
    return-object p1
.end method

.method public static current(Liri;I)Z
    .locals 1
    invoke-static {p0, p1}, Lhaodh/ReaderAnchor;->hasSource(Ljava/lang/Object;I)Z
    move-result v0
    if-nez v0, :scoped
    # Navigation protection outlives the bounded text-alignment cache.
    iget-object v0, p0, Ljdj;->X:Ly5h;
    invoke-virtual {v0}, Ly5h;->getValue()Ljava/lang/Object;
    move-result-object v0
    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;
    move-result-object v0
    invoke-static {v0}, Lhaodh/BoundedAiQueue;->allowed(Ljava/lang/String;)Z
    move-result v0
    if-eqz v0, :yes
    :scoped
    iget v0, p0, Liri;->u1:I
    if-ne p1, v0, :no
    :yes
    const/4 v0, 0x1
    return v0
    :no
    const/4 v0, 0x0
    return v0
.end method
