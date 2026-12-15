.class final Lpeh;
.super Lpeg;
.source "PG"


# virtual methods
.method public final A()Lpvz;
    .locals 0

    .line 1
    iget-object p0, p0, Lpeh;->a:Lpea;

    .line 2
    .line 3
    iget-object p0, p0, Lpea;->g:Lpeb;

    .line 4
    .line 5
    invoke-interface {p0}, Lpeb;->dJ()Lpvz;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    return-object p0
.end method

.method public final D()Lqhw;
    .locals 0

    .line 1
    iget-object p0, p0, Lpeh;->a:Lpea;

    .line 2
    .line 3
    invoke-virtual {p0}, Lpea;->n()Lqhw;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final E()Lqxf;
    .locals 0

    .line 1
    iget-object p0, p0, Lpeh;->a:Lpea;

    .line 2
    .line 3
    iget-object p0, p0, Lpea;->g:Lpeb;

    .line 4
    .line 5
    invoke-interface {p0}, Lpeb;->dL()Lqxf;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    return-object p0
.end method

.method public final F()Lrrc;
    .locals 0

    .line 1
    iget-object p0, p0, Lpeh;->a:Lpea;

    .line 2
    .line 3
    iget-object p0, p0, Lpea;->g:Lpeb;

    .line 4
    .line 5
    invoke-interface {p0}, Lpeb;->dM()Lrrc;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    return-object p0
.end method

.method public final I()Ljava/util/List;
    .locals 0

    .line 1
    iget-object p0, p0, Lpeh;->a:Lpea;

    .line 2
    .line 3
    iget-object p0, p0, Lpea;->g:Lpeb;

    .line 4
    .line 5
    invoke-interface {p0}, Lpeb;->dO()Ljava/util/List;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    return-object p0
.end method

.method public final K(Lqgi;Lpnu;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lpeh;->a:Lpea;

    .line 2
    .line 3
    iget-object p0, p0, Lpea;->g:Lpeb;

    .line 4
    .line 5
    invoke-interface {p0}, Lpeb;->dE()Lpdr;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    invoke-interface {p0, p1, p2}, Lpdr;->v(Lqgi;Lpnu;)V

    .line 10
    .line 11
    .line 12
    return-void
.end method

.method public final T(JJ)V
    .locals 2

    .line 1
    iget-object p0, p0, Lpeh;->a:Lpea;

    .line 2
    .line 3
    iget-object v0, p0, Lpea;->s:Lpdy;

    .line 4
    .line 5
    sget-object v1, Lpdy;->b:Lpdy;

    .line 6
    .line 7
    if-ne v0, v1, :cond_0

    .line 8
    .line 9
    invoke-virtual {p0}, Lpea;->c()Lozy;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    invoke-interface {v0, p1, p2, p3, p4}, Lozy;->fR(JJ)V

    .line 14
    .line 15
    .line 16
    :cond_0
    iget-object p0, p0, Lpea;->g:Lpeb;

    .line 17
    .line 18
    invoke-interface {p0, p1, p2, p3, p4}, Lpeb;->dV(JJ)V

    .line 19
    .line 20
    .line 21
    return-void
.end method

.method public final U(Lqgi;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lpeh;->a:Lpea;

    .line 2
    .line 3
    iget-object p0, p0, Lpea;->k:Lpep;

    .line 4
    .line 5
    invoke-virtual {p0, p1}, Lpep;->k(Lqgi;)V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public final Z(Lqxg;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lpeh;->a:Lpea;

    .line 2
    .line 3
    iget-object p0, p0, Lpea;->g:Lpeb;

    .line 4
    .line 5
    invoke-interface {p0, p1}, Lpeb;->dW(Lqxg;)V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public final a(Lpou;Landroid/view/ViewGroup;I)Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;
    .locals 1

    .line 1
    iget-object p0, p0, Lpeh;->a:Lpea;

    .line 2
    .line 3
    iget-object v0, p0, Lpea;->h:Lcom/google/android/libraries/inputmethod/metadata/ImeDef;

    .line 4
    .line 5
    iget-object v0, v0, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->h:Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;

    .line 6
    .line 7
    iget v0, v0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;->i:I

    .line 8
    .line 9
    iget-object p0, p0, Lpea;->g:Lpeb;

    .line 10
    .line 11
    invoke-interface {p0, p1, p2, p3, v0}, Lpeb;->ef(Lpou;Landroid/view/ViewGroup;II)Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    return-object p0
.end method

.method public final aa(Lqgi;Lpnu;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lpeh;->a:Lpea;

    .line 2
    .line 3
    iget-object p0, p0, Lpea;->g:Lpeb;

    .line 4
    .line 5
    invoke-interface {p0}, Lpeb;->dE()Lpdr;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    invoke-interface {p0, p1, p2}, Lpdr;->B(Lqgi;Lpnu;)V

    .line 10
    .line 11
    .line 12
    return-void
.end method

.method public final ab(IZ)V
    .locals 2

    .line 1
    iget-object p0, p0, Lpeh;->a:Lpea;

    .line 2
    .line 3
    iget-object v0, p0, Lpea;->s:Lpdy;

    .line 4
    .line 5
    sget-object v1, Lpdy;->b:Lpdy;

    .line 6
    .line 7
    if-ne v0, v1, :cond_0

    .line 8
    .line 9
    invoke-virtual {p0}, Lpea;->c()Lozy;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    invoke-interface {p0, p1, p2}, Lozy;->l(IZ)V

    .line 14
    .line 15
    .line 16
    :cond_0
    return-void
.end method

.method public final ad(Lozm;Z)V
    .locals 2

    .line 1
    iget-object v0, p1, Lozm;->a:Ljava/lang/CharSequence;

    .line 2
    .line 3
    iget-object p0, p0, Lpeh;->a:Lpea;

    .line 4
    .line 5
    iget-object v0, p0, Lpea;->s:Lpdy;

    .line 6
    .line 7
    sget-object v1, Lpdy;->b:Lpdy;

    .line 8
    .line 9
    if-ne v0, v1, :cond_2

    .line 10
    .line 11
    iget-object v0, p0, Lpea;->t:Lozm;

    .line 12
    .line 13
    invoke-static {v0, p1}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 14
    .line 15
    .line 16
    move-result v0

    .line 17
    if-nez v0, :cond_2

    .line 18
    .line 19
    sget-boolean v0, Lmqs;->a:Z

    .line 20
    .line 21
    if-nez v0, :cond_1

    .line 22
    .line 23
    iget-object v0, p0, Lpea;->h:Lcom/google/android/libraries/inputmethod/metadata/ImeDef;

    .line 24
    .line 25
    iget-boolean v0, v0, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->l:Z

    .line 26
    .line 27
    if-nez v0, :cond_0

    .line 28
    .line 29
    if-eqz p2, :cond_1

    .line 30
    .line 31
    :cond_0
    invoke-virtual {p0}, Lpea;->b()Lmrd;

    .line 32
    .line 33
    .line 34
    move-result-object v0

    .line 35
    iget-object v1, p1, Lozm;->c:Ljava/lang/String;

    .line 36
    .line 37
    invoke-interface {v0, v1}, Lmrd;->d(Ljava/lang/CharSequence;)V

    .line 38
    .line 39
    .line 40
    :cond_1
    iput-object p1, p0, Lpea;->t:Lozm;

    .line 41
    .line 42
    invoke-virtual {p0}, Lpea;->c()Lozy;

    .line 43
    .line 44
    .line 45
    move-result-object p0

    .line 46
    const/4 v0, 0x0

    .line 47
    invoke-interface {p0, p1, v0, p2}, Lozy;->u(Lozm;ZZ)V

    .line 48
    .line 49
    .line 50
    :cond_2
    return-void
.end method

.method public final ah(Lqgi;Z)V
    .locals 0

    .line 1
    iget-object p0, p0, Lpeh;->a:Lpea;

    .line 2
    .line 3
    iget-object p0, p0, Lpea;->g:Lpeb;

    .line 4
    .line 5
    invoke-interface {p0}, Lpeb;->dE()Lpdr;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    invoke-interface {p0, p1, p2}, Lpdr;->F(Lqgi;Z)V

    .line 10
    .line 11
    .line 12
    return-void
.end method

.method public final am(Lqxg;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lpeh;->a:Lpea;

    .line 2
    .line 3
    iget-object p0, p0, Lpea;->g:Lpeb;

    .line 4
    .line 5
    invoke-interface {p0, p1}, Lpeb;->eb(Lqxg;)V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public final ao(Lpvj;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lpeh;->a:Lpea;

    .line 2
    .line 3
    iget-object p0, p0, Lpea;->g:Lpeb;

    .line 4
    .line 5
    invoke-interface {p0, p1}, Lpeb;->G(Lpvj;)V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public final ap()Z
    .locals 0

    .line 1
    iget-object p0, p0, Lpeh;->a:Lpea;

    .line 2
    .line 3
    iget-object p0, p0, Lpea;->g:Lpeb;

    .line 4
    .line 5
    invoke-interface {p0}, Lpeb;->I()Z

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    return p0
.end method

.method public final as()Z
    .locals 0

    .line 1
    iget-object p0, p0, Lpeh;->a:Lpea;

    .line 2
    .line 3
    iget-boolean p0, p0, Lpea;->i:Z

    .line 4
    .line 5
    return p0
.end method

.method public final at()Z
    .locals 0

    .line 1
    iget-object p0, p0, Lpeh;->a:Lpea;

    .line 2
    .line 3
    iget-object p0, p0, Lpea;->g:Lpeb;

    .line 4
    .line 5
    invoke-interface {p0}, Lpeb;->ed()Z

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    return p0
.end method

.method public final ax(Lqge;Lqgi;)Z
    .locals 3

    .line 1
    iget-object p0, p0, Lpeh;->a:Lpea;

    .line 2
    .line 3
    iget-object p0, p0, Lpea;->k:Lpep;

    .line 4
    .line 5
    iget-object p0, p0, Lpep;->c:Lpeo;

    .line 6
    .line 7
    iget-object p0, p0, Lpeo;->b:Lbar;

    .line 8
    .line 9
    invoke-virtual {p0, p1}, Lbar;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    check-cast p0, Lpnv;

    .line 14
    .line 15
    if-nez p0, :cond_0

    .line 16
    .line 17
    sget-object p0, Lpeo;->a:Lxhg;

    .line 18
    .line 19
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 20
    .line 21
    .line 22
    move-result-object p0

    .line 23
    check-cast p0, Lxhd;

    .line 24
    .line 25
    const/16 p2, 0x204

    .line 26
    .line 27
    const-string v0, "KeyboardManager.java"

    .line 28
    .line 29
    const-string v1, "com/google/android/libraries/inputmethod/inputbundle/KeyboardManager"

    .line 30
    .line 31
    const-string v2, "shouldShowKeyboardView"

    .line 32
    .line 33
    invoke-interface {p0, v1, v2, p2, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 34
    .line 35
    .line 36
    move-result-object p0

    .line 37
    check-cast p0, Lxhd;

    .line 38
    .line 39
    const-string p2, "No keyboard found for: %s"

    .line 40
    .line 41
    invoke-interface {p0, p2, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 42
    .line 43
    .line 44
    const/4 p0, 0x0

    .line 45
    goto :goto_0

    .line 46
    :cond_0
    iget-object p0, p0, Lpnv;->a:Lpnp;

    .line 47
    .line 48
    invoke-interface {p0, p2}, Lpnp;->q(Lqgi;)Z

    .line 49
    .line 50
    .line 51
    move-result p0

    .line 52
    :goto_0
    return p0
.end method

.method public final ay()Z
    .locals 0

    .line 1
    iget-object p0, p0, Lpeh;->a:Lpea;

    .line 2
    .line 3
    iget-object p0, p0, Lpea;->g:Lpeb;

    .line 4
    .line 5
    invoke-interface {p0}, Lpeb;->N()Z

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    return p0
.end method

.method public final b(Lnzf;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lpeh;->a:Lpea;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Lpea;->t(Lnzf;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final c(Lnzf;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lpeh;->a:Lpea;

    .line 2
    .line 3
    iget-object p0, p0, Lpea;->g:Lpeb;

    .line 4
    .line 5
    invoke-interface {p0}, Lpeb;->dC()Lnzh;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    invoke-interface {p0, p1}, Lnzh;->c(Lnzf;)V

    .line 10
    .line 11
    .line 12
    return-void
.end method

.method public final d(Lnzf;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lpeh;->a:Lpea;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Lpea;->B(Lnzf;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final dB()Lmrd;
    .locals 0

    .line 1
    iget-object p0, p0, Lpeh;->a:Lpea;

    .line 2
    .line 3
    invoke-virtual {p0}, Lpea;->b()Lmrd;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final dump(Landroid/util/Printer;Z)V
    .locals 0

    .line 8
    iget-object p0, p0, Lpeh;->a:Lpea;

    invoke-virtual {p0, p1, p2}, Lpea;->dump(Landroid/util/Printer;Z)V

    return-void
.end method

.method public final dump(Loby;Landroid/util/Printer;Z)V
    .locals 0

    .line 1
    iget-object p0, p0, Lpeh;->a:Lpea;

    .line 2
    .line 3
    const/4 p1, 0x0

    .line 4
    invoke-interface {p0, p2, p1}, Lobz;->dump(Landroid/util/Printer;Z)V

    .line 5
    .line 6
    .line 7
    return-void
.end method

.method public final e()F
    .locals 0

    .line 1
    iget-object p0, p0, Lpeh;->a:Lpea;

    .line 2
    .line 3
    iget-object p0, p0, Lpea;->g:Lpeb;

    .line 4
    .line 5
    invoke-interface {p0}, Lpeb;->a()F

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    return p0
.end method

.method public final ea(Lngt;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lpeh;->a:Lpea;

    .line 2
    .line 3
    iget-object p0, p0, Lpea;->g:Lpeb;

    .line 4
    .line 5
    invoke-interface {p0, p1}, Lpeb;->ea(Lngt;)V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public final eh(Lngt;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lpeh;->a:Lpea;

    .line 2
    .line 3
    iget-object p0, p0, Lpea;->g:Lpeb;

    .line 4
    .line 5
    invoke-interface {p0, p1}, Lpeb;->eh(Lngt;)V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public final f()I
    .locals 0

    .line 1
    iget-object p0, p0, Lpeh;->a:Lpea;

    .line 2
    .line 3
    iget-object p0, p0, Lpea;->g:Lpeb;

    .line 4
    .line 5
    invoke-interface {p0}, Lpeb;->b()I

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    return p0
.end method

.method public final getDumpableTag()Ljava/lang/String;
    .locals 0

    .line 1
    iget-object p0, p0, Lpeh;->a:Lpea;

    .line 2
    .line 3
    invoke-static {p0}, Lrfl;->B(Lobz;)Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final h()I
    .locals 0

    .line 1
    iget-object p0, p0, Lpeh;->a:Lpea;

    .line 2
    .line 3
    invoke-virtual {p0}, Lpea;->a()I

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method

.method public final hn(Lnzf;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lpeh;->a:Lpea;

    .line 2
    .line 3
    iget-object p0, p0, Lpea;->g:Lpeb;

    .line 4
    .line 5
    invoke-interface {p0}, Lpeb;->dC()Lnzh;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    invoke-interface {p0, p1}, Lnzh;->hn(Lnzf;)V

    .line 10
    .line 11
    .line 12
    return-void
.end method

.method public final i()J
    .locals 2

    .line 1
    iget-object p0, p0, Lpeh;->a:Lpea;

    .line 2
    .line 3
    iget-object p0, p0, Lpea;->g:Lpeb;

    .line 4
    .line 5
    invoke-interface {p0}, Lpeb;->c()J

    .line 6
    .line 7
    .line 8
    move-result-wide v0

    .line 9
    return-wide v0
.end method

.method public final k()Landroid/view/View;
    .locals 0

    .line 1
    iget-object p0, p0, Lpeh;->a:Lpea;

    .line 2
    .line 3
    iget-object p0, p0, Lpea;->g:Lpeb;

    .line 4
    .line 5
    invoke-interface {p0}, Lpeb;->dE()Lpdr;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    invoke-interface {p0}, Lpdr;->d()Landroid/view/View;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    return-object p0
.end method

.method public final m(Lqgi;Z)Landroid/view/ViewGroup;
    .locals 0

    .line 1
    iget-object p0, p0, Lpeh;->a:Lpea;

    .line 2
    .line 3
    iget-object p0, p0, Lpea;->g:Lpeb;

    .line 4
    .line 5
    invoke-interface {p0}, Lpeb;->dE()Lpdr;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    invoke-interface {p0, p1}, Lpdr;->e(Lqgi;)Landroid/view/ViewGroup;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    return-object p0
.end method

.method public final supportDumpOnWorkerThread()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public final y()Lpho;
    .locals 0

    .line 1
    iget-object p0, p0, Lpeh;->a:Lpea;

    .line 2
    .line 3
    invoke-virtual {p0}, Lpea;->g()Lpho;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final z()Lpnt;
    .locals 0

    .line 1
    iget-object p0, p0, Lpeh;->a:Lpea;

    .line 2
    .line 3
    iget-object p0, p0, Lpea;->g:Lpeb;

    .line 4
    .line 5
    invoke-interface {p0}, Lpeb;->dI()Lpnt;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    return-object p0
.end method
