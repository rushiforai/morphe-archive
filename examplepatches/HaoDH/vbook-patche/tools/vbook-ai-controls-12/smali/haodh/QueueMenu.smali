.class public final Lhaodh/QueueMenu;
.super Ljava/lang/Object;
.method public static start(Ljq3;)Ls9c;
    .locals 3
    move-object v0, p0
    check-cast v0, Ltv7;
    const v1, 0x48445101
    invoke-virtual {v0, v1}, Ltv7;->h0(I)V
    invoke-virtual {v0}, Ltv7;->S()Ljava/lang/Object;
    move-result-object v1
    sget-object v2, Lhq3;->a:Lkx0;
    if-ne v1, v2, :remembered
    const/4 v1, 0x0
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;
    move-result-object v1
    invoke-static {v1}, Lisb;->D(Ljava/lang/Object;)Ladd;
    move-result-object v1
    invoke-virtual {v0, v1}, Ltv7;->r0(Ljava/lang/Object;)V
    :remembered
    const/4 v2, 0x0
    invoke-virtual {v0, v2}, Ltv7;->r(Z)V
    check-cast v1, Ls9c;
    return-object v1
.end method
.method public static row(ILs9c;Ljq3;)V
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
    invoke-direct {v6, p1, p0}, Lhaodh/QueueAction;-><init>(Ls9c;I)V
    move-object v7, p2
    const/4 v8, 0x0
    const/16 v9, 0x34
    invoke-static/range {v0 .. v9}, Ldd;->c(Ljava/lang/String;Ljava/lang/String;Lgu7;Ljava/lang/Boolean;Lq2c;Ltm3;Lqt7;Ljq3;II)V
    return-void
.end method
.method public static entry(Ls9c;Ljq3;)V
    .locals 1
    const/4 v0, 0x0
    invoke-static {v0, p0, p1}, Lhaodh/QueueMenu;->row(ILs9c;Ljq3;)V
    return-void
.end method
.method public static render(Ls9c;Ljq3;)Z
    .locals 3
    invoke-interface {p0}, Ls9c;->getValue()Ljava/lang/Object;
    move-result-object v0
    check-cast v0, Ljava/lang/Number;
    invoke-virtual {v0}, Ljava/lang/Number;->intValue()I
    move-result v0
    if-eqz v0, :closed
    move-object v1, p1
    check-cast v1, Ltv7;
    const v0, 0x48445102
    invoke-virtual {v1, v0}, Ltv7;->h0(I)V
    invoke-virtual {v1}, Ltv7;->S()Ljava/lang/Object;
    move-result-object v0
    sget-object v2, Lhq3;->a:Lkx0;
    if-ne v0, v2, :watch_ready
    new-instance v0, Lhaodh/QueueWatch;
    invoke-direct {v0, p0}, Lhaodh/QueueWatch;-><init>(Ls9c;)V
    invoke-virtual {v1, v0}, Ltv7;->r0(Ljava/lang/Object;)V
    :watch_ready
    const/16 v0, -0x1
    invoke-static {v0, p0, p1}, Lhaodh/QueueMenu;->row(ILs9c;Ljq3;)V
    invoke-static {p0}, Lhaodh/QueueUi;->screen(Ljava/lang/Object;)I
    move-result v2
    if-eqz v2, :queue_controls
    const/16 v0, 0xe
    invoke-static {v0, p0, p1}, Lhaodh/QueueMenu;->row(ILs9c;Ljq3;)V
    const/16 v0, 0xa
    if-ne v2, v0, :statistics_controls
    const/16 v0, 0xc
    invoke-static {v0, p0, p1}, Lhaodh/QueueMenu;->row(ILs9c;Ljq3;)V
    goto :finish_controls
    :statistics_controls
    const/16 v0, 0xf
    invoke-static {v0, p0, p1}, Lhaodh/QueueMenu;->row(ILs9c;Ljq3;)V
    goto :finish_controls
    :queue_controls
    const/16 v0, 0x9
    invoke-static {v0, p0, p1}, Lhaodh/QueueMenu;->row(ILs9c;Ljq3;)V
    const/16 v0, 0x1
    invoke-static {v0, p0, p1}, Lhaodh/QueueMenu;->row(ILs9c;Ljq3;)V
    const/16 v0, 0x3
    invoke-static {v0, p0, p1}, Lhaodh/QueueMenu;->row(ILs9c;Ljq3;)V
    const/16 v0, 0x5
    invoke-static {v0, p0, p1}, Lhaodh/QueueMenu;->row(ILs9c;Ljq3;)V
    const/16 v0, 0x6
    invoke-static {v0, p0, p1}, Lhaodh/QueueMenu;->row(ILs9c;Ljq3;)V
    const/16 v0, 0x7
    invoke-static {v0, p0, p1}, Lhaodh/QueueMenu;->row(ILs9c;Ljq3;)V
    const/16 v0, 0x8
    invoke-static {v0, p0, p1}, Lhaodh/QueueMenu;->row(ILs9c;Ljq3;)V
    :finish_controls
    const/4 v0, 0x0
    invoke-virtual {v1, v0}, Ltv7;->r(Z)V
    const/4 v0, 0x1
    return v0
    :closed
    const/4 v0, 0x0
    return v0
.end method

.method public static chapterRow(Ls9c;Ljq3;ILjava/lang/String;)V
    .locals 8
    sget-object v0, Ln2c;->a:Ln2c;
    const/high16 v1, 0x3f800000    # 1.0f
    invoke-static {v0, v1}, Lwsg;->f(Lq2c;F)Lq2c;
    move-result-object v0
    const/4 v1, 0x0
    const/4 v2, 0x0
    const/4 v3, 0x0
    new-instance v4, Lhaodh/QueueAction;
    move v6, p2
    invoke-direct {v4, p0, v6}, Lhaodh/QueueAction;-><init>(Ls9c;I)V
    const/16 v5, 0xf
    invoke-static/range {v0 .. v5}, Lj8g;->L(Lq2c;ZLjava/lang/String;Lqhf;Lqt7;I)Lq2c;
    move-result-object v0
    const/high16 v1, 0x41000000    # 8.0f
    const/4 v2, 0x0
    const/4 v3, 0x0
    const/4 v4, 0x0
    const/16 v5, 0xe
    invoke-static/range {v0 .. v5}, Lj8g;->T0(Lq2c;FFFFI)Lq2c;
    move-result-object v2
    const/high16 v0, 0x41400000    # 12.0f
    invoke-static {v2, v0, v0}, Lj8g;->Q0(Lq2c;FF)Lq2c;
    move-result-object v2
    const/4 v0, 0x0
    move-object v1, p1
    move-object v3, p3
    invoke-static {v0, v1, v2, v3}, Lq6g;->b(ILjq3;Lq2c;Ljava/lang/String;)V
    return-void
.end method

.method public static chapterEntry(Ls9c;Ljq3;)V
    .locals 2
    const/4 v0, 0x0
    const-string v1, "H\u00e0ng \u0111\u1ee3i AI"
    invoke-static {p0, p1, v0, v1}, Lhaodh/QueueMenu;->chapterRow(Ls9c;Ljq3;ILjava/lang/String;)V
    const/16 v0, 0xa
    const-string v1, "Bi\u00ean t\u1eadp l\u1ea1i ch\u01b0\u01a1ng n\u00e0y"
    invoke-static {p0, p1, v0, v1}, Lhaodh/QueueMenu;->chapterRow(Ls9c;Ljq3;ILjava/lang/String;)V
    const/16 v0, 0xb
    const-string v1, "L\u1ed7i / th\u1ed1ng k\u00ea AI"
    invoke-static {p0, p1, v0, v1}, Lhaodh/QueueMenu;->chapterRow(Ls9c;Ljq3;ILjava/lang/String;)V
    return-void
.end method
