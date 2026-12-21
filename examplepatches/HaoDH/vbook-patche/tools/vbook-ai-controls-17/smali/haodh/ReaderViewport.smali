.class public final Lhaodh/ReaderViewport;
.super Ljava/lang/Object;

.method public static prepare(Lvgj;ILusi;)V
    .locals 10
    iget v0, p0, Lvgj;->t1:I
    if-ne p1, v0, :done
    invoke-static {p0, p1}, Lhaodh/ReaderAnchor;->hasSource(Ljava/lang/Object;I)Z
    move-result v0
    if-eqz v0, :done
    invoke-virtual {p0}, Lvgj;->M0()Lemd;
    move-result-object v7
    if-eqz v7, :done
    iget-object v0, v7, Lemd;->a:Ljava/lang/Object;
    check-cast v0, Ljava/lang/Number;
    invoke-virtual {v0}, Ljava/lang/Number;->intValue()I
    move-result v0
    if-ne p1, v0, :done
    iget-object v0, v7, Lemd;->b:Ljava/lang/Object;
    check-cast v0, Ljava/lang/Number;
    invoke-virtual {v0}, Ljava/lang/Number;->intValue()I
    move-result v3
    if-ltz v3, :done
    iget-object v0, p0, Lvgj;->i1:Lcmb;
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;
    move-result-object v1
    invoke-virtual {v0, v1}, Lcmb;->b(Ljava/lang/Object;)Ljava/lang/Object;
    move-result-object v0
    check-cast v0, Lusi;
    if-eqz v0, :done
    iget-object v0, v0, Lusi;->d:Lzd0;
    invoke-virtual {v0}, Lzd0;->length()I
    move-result v4
    iget-object v2, p2, Lusi;->d:Lzd0;
    move-object v0, p0
    move v1, p1
    invoke-static {v0, v1, v2, v3, v4}, Lhaodh/ReaderAnchor;->viewport(Ljava/lang/Object;ILjava/lang/CharSequence;II)I
    move-result v2
    const/4 v3, 0x0
    const/4 v4, 0x0
    const/4 v5, 0x0
    const/16 v6, 0x1c
    invoke-static/range {v0 .. v6}, Lvgj;->j1(Lvgj;IIFIFI)Lv5j;
    move-result-object v7
    invoke-static {p0, v7}, Lhaodh/ReaderAnchor;->pending(Ljava/lang/Object;Ljava/lang/Object;)V
    :done
    return-void
.end method

.method public static choose(Lvgj;Lv5j;)Lv5j;
    .locals 2
    # Explicit navigation must not consume a delayed layout anchor.
    if-nez p1, :explicit
    invoke-static {p0}, Lhaodh/ReaderAnchor;->take(Ljava/lang/Object;)Ljava/lang/Object;
    move-result-object v0
    check-cast v0, Lv5j;
    iget v1, p0, Lvgj;->t1:I
    invoke-static {v0, p1, v1}, Lhaodh/ReaderAnchor;->choice(Ljava/lang/Object;Ljava/lang/Object;I)V
    if-nez p1, :explicit
    if-eqz v0, :explicit
    iget v1, v0, Lv5j;->a:I
    iget p0, p0, Lvgj;->t1:I
    if-ne v1, p0, :explicit
    return-object v0
    :explicit
    return-object p1
.end method


.method public static restore(Lvgj;Lv5j;)Lv5j;
    .locals 7
    invoke-static {p0}, Lhaodh/ReaderAnchor;->take(Ljava/lang/Object;)Ljava/lang/Object;
    move-result-object v0
    check-cast v0, Lv5j;
    if-eqz v0, :fallback
    iget v1, v0, Lv5j;->a:I
    iget v2, p0, Lvgj;->t1:I
    if-ne v1, v2, :fallback
    return-object v0
    :fallback
    invoke-static {p0}, Lhaodh/ReaderCold;->shown(Ljava/lang/Object;)Z
    move-result v0
    if-eqz v0, :original_fallback
    invoke-virtual {p0}, Lvgj;->M0()Lemd;
    move-result-object v6
    if-eqz v6, :original_fallback
    iget-object v0, v6, Lemd;->a:Ljava/lang/Object;
    check-cast v0, Ljava/lang/Number;
    invoke-virtual {v0}, Ljava/lang/Number;->intValue()I
    move-result v1
    iget v0, p0, Lvgj;->t1:I
    if-ne v0, v1, :original_fallback
    iget-object v0, v6, Lemd;->b:Ljava/lang/Object;
    check-cast v0, Ljava/lang/Number;
    invoke-virtual {v0}, Ljava/lang/Number;->intValue()I
    move-result v2
    if-ltz v2, :original_fallback
    move-object v0, p0
    const/4 v3, 0x0
    const/4 v4, 0x0
    const/4 v5, 0x0
    const/16 v6, 0x1c
    invoke-static/range {v0 .. v6}, Lvgj;->j1(Lvgj;IIFIFI)Lv5j;
    move-result-object v0
    return-object v0
    :original_fallback
    return-object p1
.end method

.method public static current(Lvgj;I)Z
    .locals 1
    invoke-static {p0, p1}, Lhaodh/ReaderAnchor;->hasSource(Ljava/lang/Object;I)Z
    move-result v0
    if-nez v0, :scoped
    # Navigation protection outlives the bounded text-alignment cache.
    iget-object v0, p0, Lx3k;->W:Lquh;
    invoke-virtual {v0}, Lquh;->getValue()Ljava/lang/Object;
    move-result-object v0
    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;
    move-result-object v0
    invoke-static {v0}, Lhaodh/BoundedAiQueue;->allowed(Ljava/lang/String;)Z
    move-result v0
    if-eqz v0, :yes
    :scoped
    iget v0, p0, Lvgj;->t1:I
    if-ne p1, v0, :no
    :yes
    const/4 v0, 0x1
    return v0
    :no
    const/4 v0, 0x0
    return v0
.end method
