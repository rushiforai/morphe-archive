.class public final Lhaodh/QueueMenu;
.super Ljava/lang/Object;
.method public static start(Ls04;)Lf9d;
    .locals 3
    move-object v0, p0
    check-cast v0, Lzh8;
    const v1, 0x48445101
    invoke-virtual {v0, v1}, Lzh8;->g0(I)V
    invoke-virtual {v0}, Lzh8;->R()Ljava/lang/Object;
    move-result-object v1
    sget-object v2, Lq04;->a:Lz11;
    if-ne v1, v2, :remembered
    const/4 v1, 0x0
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;
    move-result-object v1
    invoke-static {v1}, Lv2h;->l(Ljava/lang/Object;)Lbpe;
    move-result-object v1
    invoke-virtual {v0, v1}, Lzh8;->q0(Ljava/lang/Object;)V
    :remembered
    const/4 v2, 0x0
    invoke-virtual {v0, v2}, Lzh8;->r(Z)V
    check-cast v1, Lf9d;
    return-object v1
.end method
.method public static row(ILf9d;Ls04;)V
    .locals 10
    invoke-static {p0}, Lhaodh/QueueUi;->title(I)Ljava/lang/String;
    move-result-object v0
    invoke-static {p0, p1}, Lhaodh/QueueUi;->subtitle(ILjava/lang/Object;)Ljava/lang/String;
    move-result-object v1
    const/4 v2, 0x0
    invoke-static {p0}, Lhaodh/QueueUi;->checked(I)Ljava/lang/Boolean;
    move-result-object v3
    const/4 v4, 0x0
    const/4 v5, 0x0
    new-instance v6, Lhaodh/QueueAction;
    invoke-direct {v6, p1, p0}, Lhaodh/QueueAction;-><init>(Lf9d;I)V
    move-object v7, p2
    const/4 v8, 0x0
    const/16 v9, 0x34
    invoke-static/range {v0 .. v9}, Lsd;->c(Ljava/lang/String;Ljava/lang/String;Lcg8;Ljava/lang/Boolean;La2d;Luw3;Lkf8;Ls04;II)V
    return-void
.end method
.method public static entry(Lf9d;Ls04;)V
    .locals 1
    const/4 v0, 0x0
    invoke-static {v0, p0, p1}, Lhaodh/QueueMenu;->row(ILf9d;Ls04;)V
    return-void
.end method
.method public static render(Lf9d;Ls04;)Z
    .locals 3
    invoke-interface {p0}, Lf9d;->getValue()Ljava/lang/Object;
    move-result-object v0
    check-cast v0, Ljava/lang/Number;
    invoke-virtual {v0}, Ljava/lang/Number;->intValue()I
    move-result v0
    if-eqz v0, :closed
    move-object v1, p1
    check-cast v1, Lzh8;
    const v0, 0x48445102
    invoke-virtual {v1, v0}, Lzh8;->g0(I)V
    invoke-virtual {v1}, Lzh8;->R()Ljava/lang/Object;
    move-result-object v0
    sget-object v2, Lq04;->a:Lz11;
    if-ne v0, v2, :watch_ready
    new-instance v0, Lhaodh/QueueWatch;
    invoke-direct {v0, p0}, Lhaodh/QueueWatch;-><init>(Lf9d;)V
    invoke-virtual {v1, v0}, Lzh8;->q0(Ljava/lang/Object;)V
    :watch_ready
    const/16 v0, -0x1
    invoke-static {v0, p0, p1}, Lhaodh/QueueMenu;->row(ILf9d;Ls04;)V
    invoke-static {p0}, Lhaodh/QueueUi;->screen(Ljava/lang/Object;)I
    move-result v2
    if-eqz v2, :queue_controls
    const/16 v0, 0xe
    invoke-static {v0, p0, p1}, Lhaodh/QueueMenu;->row(ILf9d;Ls04;)V
    const/16 v0, 0xa
    if-ne v2, v0, :statistics_controls
    const/16 v0, 0xc
    invoke-static {v0, p0, p1}, Lhaodh/QueueMenu;->row(ILf9d;Ls04;)V
    goto :finish_controls
    :statistics_controls
    const/16 v0, 0xf
    invoke-static {v0, p0, p1}, Lhaodh/QueueMenu;->row(ILf9d;Ls04;)V
    goto :finish_controls
    :queue_controls
    const/16 v0, 0x9
    invoke-static {v0, p0, p1}, Lhaodh/QueueMenu;->row(ILf9d;Ls04;)V
    const/16 v0, 0x1
    invoke-static {v0, p0, p1}, Lhaodh/QueueMenu;->row(ILf9d;Ls04;)V
    const/16 v0, 0x3
    invoke-static {v0, p0, p1}, Lhaodh/QueueMenu;->row(ILf9d;Ls04;)V
    const/16 v0, 0x5
    invoke-static {v0, p0, p1}, Lhaodh/QueueMenu;->row(ILf9d;Ls04;)V
    const/16 v0, 0x6
    invoke-static {v0, p0, p1}, Lhaodh/QueueMenu;->row(ILf9d;Ls04;)V
    const/16 v0, 0x7
    invoke-static {v0, p0, p1}, Lhaodh/QueueMenu;->row(ILf9d;Ls04;)V
    const/16 v0, 0x8
    invoke-static {v0, p0, p1}, Lhaodh/QueueMenu;->row(ILf9d;Ls04;)V
    :finish_controls
    const/4 v0, 0x0
    invoke-virtual {v1, v0}, Lzh8;->r(Z)V
    const/4 v0, 0x1
    return v0
    :closed
    const/4 v0, 0x0
    return v0
.end method

.method public static chapterRow(Lf9d;Ls04;ILjava/lang/String;)V
    .locals 8
    sget-object v0, Lx1d;->a:Lx1d;
    const/high16 v1, 0x3f800000    # 1.0f
    invoke-static {v0, v1}, Lyai;->f(La2d;F)La2d;
    move-result-object v0
    const/4 v1, 0x0
    const/4 v2, 0x0
    const/4 v3, 0x0
    new-instance v4, Lhaodh/QueueAction;
    move v6, p2
    invoke-direct {v4, p0, v6}, Lhaodh/QueueAction;-><init>(Lf9d;I)V
    const/16 v5, 0xf
    invoke-static/range {v0 .. v5}, Lrpg;->V(La2d;ZLjava/lang/String;Lpvg;Lkf8;I)La2d;
    move-result-object v0
    const/high16 v1, 0x41000000    # 8.0f
    const/4 v2, 0x0
    const/4 v3, 0x0
    const/4 v4, 0x0
    const/16 v5, 0xe
    invoke-static/range {v0 .. v5}, Ldu3;->c0(La2d;FFFFI)La2d;
    move-result-object v2
    const/high16 v0, 0x41400000    # 12.0f
    invoke-static {v2, v0, v0}, Ldu3;->Z(La2d;FF)La2d;
    move-result-object v2
    const/4 v0, 0x0
    move-object v1, p1
    move-object v3, p3
    invoke-static {v0, v1, v2, v3}, Lzoc;->b(ILs04;La2d;Ljava/lang/String;)V
    return-void
.end method

.method public static chapterEntry(Lf9d;Ls04;)V
    .locals 2
    const/4 v0, 0x0
    const-string v1, "H\u00e0ng \u0111\u1ee3i AI"
    invoke-static {p0, p1, v0, v1}, Lhaodh/QueueMenu;->chapterRow(Lf9d;Ls04;ILjava/lang/String;)V
    const/16 v0, 0xa
    const-string v1, "Bi\u00ean t\u1eadp l\u1ea1i ch\u01b0\u01a1ng n\u00e0y"
    invoke-static {p0, p1, v0, v1}, Lhaodh/QueueMenu;->chapterRow(Lf9d;Ls04;ILjava/lang/String;)V
    const/16 v0, 0xb
    const-string v1, "L\u1ed7i / th\u1ed1ng k\u00ea AI"
    invoke-static {p0, p1, v0, v1}, Lhaodh/QueueMenu;->chapterRow(Lf9d;Ls04;ILjava/lang/String;)V
    return-void
.end method
