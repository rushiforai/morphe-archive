.class final Lpdw;
.super Lpdv;
.source "PG"


# virtual methods
.method public final G(I)V
    .locals 1

    .line 1
    iget-object p0, p0, Lpdw;->a:Lpea;

    .line 2
    .line 3
    iget-object p0, p0, Lpea;->m:Lpdq;

    .line 4
    .line 5
    const/4 v0, 0x1

    .line 6
    iput-boolean v0, p0, Lpdq;->f:Z

    .line 7
    .line 8
    iput p1, p0, Lpdq;->b:I

    .line 9
    .line 10
    iget-object p1, p0, Lpdq;->e:Lpds;

    .line 11
    .line 12
    invoke-interface {p1}, Lpds;->e()Z

    .line 13
    .line 14
    .line 15
    move-result p1

    .line 16
    if-nez p1, :cond_0

    .line 17
    .line 18
    invoke-virtual {p0}, Lpdq;->b()V

    .line 19
    .line 20
    .line 21
    :cond_0
    return-void
.end method

.method public final I()V
    .locals 2

    .line 1
    iget-object p0, p0, Lpdw;->a:Lpea;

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
    invoke-virtual {p0}, Lpea;->f()Lpfg;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    invoke-interface {p0}, Lpfg;->v()V

    .line 14
    .line 15
    .line 16
    :cond_0
    return-void
.end method

.method public final J()V
    .locals 0

    .line 1
    iget-object p0, p0, Lpdw;->a:Lpea;

    .line 2
    .line 3
    invoke-virtual {p0}, Lpea;->f()Lpfg;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    invoke-interface {p0}, Lpfg;->B()V

    .line 8
    .line 9
    .line 10
    return-void
.end method

.method public final K(IILjava/lang/CharSequence;Z)V
    .locals 6

    .line 1
    iget-object v0, p0, Lpdw;->a:Lpea;

    .line 2
    .line 3
    const/4 v5, 0x0

    .line 4
    move v1, p1

    .line 5
    move v2, p2

    .line 6
    move-object v3, p3

    .line 7
    move v4, p4

    .line 8
    invoke-virtual/range {v0 .. v5}, Lpea;->C(IILjava/lang/CharSequence;ZZ)V

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method public final L(Ljava/lang/String;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lpdw;->a:Lpea;

    .line 2
    .line 3
    iget-object p0, p0, Lpea;->g:Lpeb;

    .line 4
    .line 5
    invoke-interface {p0, p1}, Lpeb;->dX(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public final N(Ljava/util/List;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lpdw;->a:Lpea;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Lpea;->F(Ljava/util/List;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final O(Lqgf;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lpdw;->a:Lpea;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Lpea;->I(Lqgf;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final P(Lpgc;)Lpfg;
    .locals 0

    .line 1
    iget-object p0, p0, Lpdw;->a:Lpea;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Lpea;->e(Lpgc;)Lpfg;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final Q()Lxaf;
    .locals 0

    .line 1
    iget-object p0, p0, Lpdw;->a:Lpea;

    .line 2
    .line 3
    invoke-virtual {p0}, Lpea;->g()Lpho;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    if-eqz p0, :cond_0

    .line 8
    .line 9
    invoke-interface {p0}, Lpho;->j()Lxaf;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    goto :goto_0

    .line 14
    :cond_0
    sget-object p0, Lxej;->a:Lxej;

    .line 15
    .line 16
    :goto_0
    return-object p0
.end method

.method public final R()Lqhw;
    .locals 0

    .line 1
    iget-object p0, p0, Lpdw;->a:Lpea;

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

.method public final a(Ljava/util/List;Lozm;Z)V
    .locals 2

    .line 1
    if-eqz p1, :cond_0

    .line 2
    .line 3
    invoke-interface {p1}, Ljava/util/List;->isEmpty()Z

    .line 4
    .line 5
    .line 6
    :cond_0
    iget-object p0, p0, Lpdw;->a:Lpea;

    .line 7
    .line 8
    iget-object p0, p0, Lpea;->k:Lpep;

    .line 9
    .line 10
    invoke-virtual {p0}, Lpep;->p()Z

    .line 11
    .line 12
    .line 13
    move-result v0

    .line 14
    if-eqz v0, :cond_1

    .line 15
    .line 16
    iget-object v0, p0, Lpep;->s:Lpni;

    .line 17
    .line 18
    if-eqz v0, :cond_1

    .line 19
    .line 20
    invoke-interface {v0, p1, p2, p3}, Lpni;->c(Ljava/util/List;Lozm;Z)V

    .line 21
    .line 22
    .line 23
    invoke-virtual {p0}, Lpep;->d()Lqhw;

    .line 24
    .line 25
    .line 26
    move-result-object p0

    .line 27
    sget-object p3, Lpee;->j:Lpee;

    .line 28
    .line 29
    const/4 v0, 0x2

    .line 30
    new-array v0, v0, [Ljava/lang/Object;

    .line 31
    .line 32
    const/4 v1, 0x0

    .line 33
    aput-object p1, v0, v1

    .line 34
    .line 35
    const/4 p1, 0x1

    .line 36
    aput-object p2, v0, p1

    .line 37
    .line 38
    invoke-interface {p0, p3, v0}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 39
    .line 40
    .line 41
    :cond_1
    return-void
.end method

.method public final b()V
    .locals 2

    .line 1
    iget-object p0, p0, Lpdw;->a:Lpea;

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
    invoke-virtual {p0}, Lpea;->f()Lpfg;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    invoke-interface {p0}, Lpfg;->n()V

    .line 14
    .line 15
    .line 16
    :cond_0
    return-void
.end method

.method public final d(Ljava/lang/CharSequence;I)V
    .locals 1

    .line 1
    iget-object p0, p0, Lpdw;->a:Lpea;

    .line 2
    .line 3
    const/4 v0, 0x1

    .line 4
    invoke-virtual {p0, p1, p2, v0}, Lpea;->v(Ljava/lang/CharSequence;IZ)V

    .line 5
    .line 6
    .line 7
    return-void
.end method

.method public final dB()Lmrd;
    .locals 0

    .line 1
    iget-object p0, p0, Lpdw;->a:Lpea;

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

.method public final e(Ljava/lang/CharSequence;I)V
    .locals 1

    .line 1
    iget-object p0, p0, Lpdw;->a:Lpea;

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    invoke-virtual {p0, p1, p2, v0}, Lpea;->v(Ljava/lang/CharSequence;IZ)V

    .line 5
    .line 6
    .line 7
    return-void
.end method

.method public final f()V
    .locals 2

    .line 1
    iget-object p0, p0, Lpdw;->a:Lpea;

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
    invoke-virtual {p0}, Lpea;->f()Lpfg;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    invoke-interface {v0}, Lpfg;->s()V

    .line 14
    .line 15
    .line 16
    iget-object p0, p0, Lpea;->m:Lpdq;

    .line 17
    .line 18
    invoke-virtual {p0}, Lpdq;->a()V

    .line 19
    .line 20
    .line 21
    :cond_0
    return-void
.end method

.method public final g(II)V
    .locals 2

    .line 1
    iget-object p0, p0, Lpdw;->a:Lpea;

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
    invoke-virtual {p0}, Lpea;->f()Lpfg;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    invoke-interface {v0, p1, p2}, Lpfg;->t(II)V

    .line 14
    .line 15
    .line 16
    iget-object p0, p0, Lpea;->m:Lpdq;

    .line 17
    .line 18
    invoke-virtual {p0}, Lpdq;->a()V

    .line 19
    .line 20
    .line 21
    :cond_0
    return-void
.end method

.method public final gq(III)Lpgo;
    .locals 0

    .line 1
    iget-object p0, p0, Lpdw;->a:Lpea;

    .line 2
    .line 3
    invoke-virtual {p0}, Lpea;->f()Lpfg;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    invoke-interface {p0, p1, p2, p3}, Lpfg;->m(III)Lpgo;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    return-object p0
.end method

.method public final gr(JZ)V
    .locals 2

    .line 1
    const-wide/16 v0, -0x64

    .line 2
    .line 3
    and-long/2addr p1, v0

    .line 4
    const-wide/16 v0, 0x0

    .line 5
    .line 6
    cmp-long v0, p1, v0

    .line 7
    .line 8
    if-eqz v0, :cond_1

    .line 9
    .line 10
    iget-object p0, p0, Lpdw;->a:Lpea;

    .line 11
    .line 12
    iget-object p0, p0, Lpea;->k:Lpep;

    .line 13
    .line 14
    invoke-virtual {p0}, Lpep;->p()Z

    .line 15
    .line 16
    .line 17
    move-result v0

    .line 18
    if-eqz v0, :cond_1

    .line 19
    .line 20
    iget-object v0, p0, Lpep;->d:Lpnp;

    .line 21
    .line 22
    invoke-interface {v0, p1, p2}, Lpnp;->eK(J)Z

    .line 23
    .line 24
    .line 25
    move-result v0

    .line 26
    if-eqz v0, :cond_0

    .line 27
    .line 28
    iget-object v0, p0, Lpep;->d:Lpnp;

    .line 29
    .line 30
    invoke-interface {v0, p1, p2, p3}, Lpnp;->eE(JZ)V

    .line 31
    .line 32
    .line 33
    :cond_0
    iget-object p0, p0, Lpep;->r:Lpey;

    .line 34
    .line 35
    invoke-virtual {p0, p1, p2, p3}, Lpey;->b(JZ)V

    .line 36
    .line 37
    .line 38
    :cond_1
    return-void
.end method

.method public final gs(Landroid/view/inputmethod/CompletionInfo;)V
    .locals 1

    .line 1
    iget-object p0, p0, Lpdw;->a:Lpea;

    .line 2
    .line 3
    invoke-virtual {p0}, Lpea;->f()Lpfg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-interface {v0, p1}, Lpfg;->q(Landroid/view/inputmethod/CompletionInfo;)V

    .line 8
    .line 9
    .line 10
    iget-object p0, p0, Lpea;->m:Lpdq;

    .line 11
    .line 12
    invoke-virtual {p0}, Lpdq;->a()V

    .line 13
    .line 14
    .line 15
    return-void
.end method

.method public final gt(Lozm;Z)Z
    .locals 1

    .line 1
    iget-object p0, p0, Lpdw;->a:Lpea;

    .line 2
    .line 3
    iget-object p0, p0, Lpea;->k:Lpep;

    .line 4
    .line 5
    invoke-virtual {p0}, Lpep;->p()Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    iget-object p0, p0, Lpep;->s:Lpni;

    .line 12
    .line 13
    if-eqz p0, :cond_0

    .line 14
    .line 15
    invoke-interface {p0, p1, p2}, Lpni;->o(Lozm;Z)Z

    .line 16
    .line 17
    .line 18
    move-result p0

    .line 19
    goto :goto_0

    .line 20
    :cond_0
    const/4 p0, 0x0

    .line 21
    :goto_0
    return p0
.end method

.method public final gu(I)Ljava/lang/CharSequence;
    .locals 0

    .line 1
    iget-object p0, p0, Lpdw;->a:Lpea;

    .line 2
    .line 3
    invoke-virtual {p0}, Lpea;->f()Lpfg;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    invoke-interface {p0, p1}, Lpfg;->K(I)Ljava/lang/CharSequence;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    invoke-static {p0}, Lpjh;->bL(Ljava/lang/CharSequence;)Ljava/lang/CharSequence;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    return-object p0
.end method

.method public final gv(I)Ljava/lang/CharSequence;
    .locals 0

    .line 1
    iget-object p0, p0, Lpdw;->a:Lpea;

    .line 2
    .line 3
    invoke-virtual {p0}, Lpea;->f()Lpfg;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    invoke-interface {p0, p1}, Lpfg;->L(I)Ljava/lang/CharSequence;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    invoke-static {p0}, Lpjh;->bL(Ljava/lang/CharSequence;)Ljava/lang/CharSequence;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    return-object p0
.end method

.method public final i()V
    .locals 2

    .line 1
    iget-object p0, p0, Lpdw;->a:Lpea;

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
    invoke-virtual {p0}, Lpea;->f()Lpfg;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    invoke-interface {p0}, Lpfg;->u()V

    .line 14
    .line 15
    .line 16
    :cond_0
    return-void
.end method

.method public final j()V
    .locals 2

    .line 1
    iget-object p0, p0, Lpdw;->a:Lpea;

    .line 2
    .line 3
    iget-object v0, p0, Lpea;->s:Lpdy;

    .line 4
    .line 5
    sget-object v1, Lpdy;->b:Lpdy;

    .line 6
    .line 7
    if-ne v0, v1, :cond_2

    .line 8
    .line 9
    iget v0, p0, Lpea;->y:I

    .line 10
    .line 11
    const/4 v1, 0x3

    .line 12
    if-ne v0, v1, :cond_1

    .line 13
    .line 14
    iget-object v0, p0, Lpea;->r:Lozy;

    .line 15
    .line 16
    instance-of v0, v0, Lcom/google/android/libraries/inputmethod/ime/processor/AsyncProcessorBasedIme;

    .line 17
    .line 18
    const-string v1, ""

    .line 19
    .line 20
    if-eqz v0, :cond_0

    .line 21
    .line 22
    iget-boolean v0, p0, Lpea;->p:Z

    .line 23
    .line 24
    if-eqz v0, :cond_0

    .line 25
    .line 26
    invoke-virtual {p0}, Lpea;->f()Lpfg;

    .line 27
    .line 28
    .line 29
    move-result-object v0

    .line 30
    invoke-interface {v0, v1}, Lpfg;->d(Ljava/lang/CharSequence;)V

    .line 31
    .line 32
    .line 33
    invoke-virtual {p0}, Lpea;->f()Lpfg;

    .line 34
    .line 35
    .line 36
    move-result-object v0

    .line 37
    invoke-interface {v0}, Lpfg;->b()V

    .line 38
    .line 39
    .line 40
    :cond_0
    iget-object v0, p0, Lpea;->k:Lpep;

    .line 41
    .line 42
    invoke-virtual {v0, v1}, Lpep;->q(Ljava/lang/CharSequence;)Z

    .line 43
    .line 44
    .line 45
    goto :goto_0

    .line 46
    :cond_1
    invoke-virtual {p0}, Lpea;->f()Lpfg;

    .line 47
    .line 48
    .line 49
    move-result-object v0

    .line 50
    invoke-interface {v0}, Lpfg;->b()V

    .line 51
    .line 52
    .line 53
    iget-object v0, p0, Lpea;->m:Lpdq;

    .line 54
    .line 55
    invoke-virtual {v0}, Lpdq;->a()V

    .line 56
    .line 57
    .line 58
    :goto_0
    const/4 v0, 0x1

    .line 59
    invoke-virtual {p0, v0}, Lpea;->Q(I)V

    .line 60
    .line 61
    .line 62
    :cond_2
    return-void
.end method

.method public final n(II)V
    .locals 2

    .line 1
    iget-object p0, p0, Lpdw;->a:Lpea;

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
    invoke-virtual {p0}, Lpea;->f()Lpfg;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    invoke-interface {v0, p1, p2}, Lpfg;->w(II)V

    .line 14
    .line 15
    .line 16
    iget-object p0, p0, Lpea;->m:Lpdq;

    .line 17
    .line 18
    invoke-virtual {p0}, Lpdq;->a()V

    .line 19
    .line 20
    .line 21
    :cond_0
    return-void
.end method

.method public final r(IILjava/lang/CharSequence;ZZ)V
    .locals 0

    .line 1
    iget-object p0, p0, Lpdw;->a:Lpea;

    .line 2
    .line 3
    invoke-virtual/range {p0 .. p5}, Lpea;->C(IILjava/lang/CharSequence;ZZ)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final t(IILjava/lang/CharSequence;)V
    .locals 1

    .line 1
    iget-object p0, p0, Lpdw;->a:Lpea;

    .line 2
    .line 3
    iget-object p3, p0, Lpea;->s:Lpdy;

    .line 4
    .line 5
    sget-object v0, Lpdy;->b:Lpdy;

    .line 6
    .line 7
    if-ne p3, v0, :cond_1

    .line 8
    .line 9
    iget-object p3, p0, Lpea;->h:Lcom/google/android/libraries/inputmethod/metadata/ImeDef;

    .line 10
    .line 11
    iget-boolean p3, p3, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->j:Z

    .line 12
    .line 13
    if-eqz p3, :cond_1

    .line 14
    .line 15
    invoke-virtual {p0}, Lpea;->f()Lpfg;

    .line 16
    .line 17
    .line 18
    move-result-object p3

    .line 19
    invoke-interface {p3, p1, p2}, Lpfg;->G(II)Z

    .line 20
    .line 21
    .line 22
    move-result p1

    .line 23
    const/4 p2, 0x1

    .line 24
    if-ne p2, p1, :cond_0

    .line 25
    .line 26
    const/4 p2, 0x2

    .line 27
    :cond_0
    invoke-virtual {p0, p2}, Lpea;->Q(I)V

    .line 28
    .line 29
    .line 30
    iget-object p0, p0, Lpea;->m:Lpdq;

    .line 31
    .line 32
    invoke-virtual {p0}, Lpdq;->a()V

    .line 33
    .line 34
    .line 35
    :cond_1
    return-void
.end method

.method public final u(Ljava/lang/CharSequence;I)V
    .locals 1

    .line 1
    iget-object p0, p0, Lpdw;->a:Lpea;

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    invoke-virtual {p0, p1, p2, v0}, Lpea;->E(Ljava/lang/CharSequence;ILjava/lang/Object;)V

    .line 5
    .line 6
    .line 7
    return-void
.end method

.method public final v(Ljava/lang/CharSequence;ILjava/lang/Object;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lpdw;->a:Lpea;

    .line 2
    .line 3
    invoke-virtual {p0, p1, p2, p3}, Lpea;->E(Ljava/lang/CharSequence;ILjava/lang/Object;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final x(Z)V
    .locals 0

    .line 1
    iget-object p0, p0, Lpdw;->a:Lpea;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Lpea;->K(Z)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final z(IILjava/lang/CharSequence;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Ljava/lang/CharSequence;)V
    .locals 12

    .line 1
    iget-object p0, p0, Lpdw;->a:Lpea;

    .line 2
    .line 3
    iget-object v0, p0, Lpea;->s:Lpdy;

    .line 4
    .line 5
    sget-object v1, Lpdy;->b:Lpdy;

    .line 6
    .line 7
    if-ne v0, v1, :cond_3

    .line 8
    .line 9
    const/4 v0, 0x2

    .line 10
    new-array v2, v0, [Ljava/lang/CharSequence;

    .line 11
    .line 12
    const/4 v3, 0x0

    .line 13
    aput-object p6, v2, v3

    .line 14
    .line 15
    const/4 v3, 0x1

    .line 16
    aput-object p7, v2, v3

    .line 17
    .line 18
    invoke-static {v2}, Landroid/text/TextUtils;->concat([Ljava/lang/CharSequence;)Ljava/lang/CharSequence;

    .line 19
    .line 20
    .line 21
    move-result-object v2

    .line 22
    invoke-static {v2}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 23
    .line 24
    .line 25
    move-result v4

    .line 26
    if-nez v4, :cond_1

    .line 27
    .line 28
    iget-object v3, p0, Lpea;->h:Lcom/google/android/libraries/inputmethod/metadata/ImeDef;

    .line 29
    .line 30
    iget-boolean v3, v3, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->j:Z

    .line 31
    .line 32
    if-nez v3, :cond_0

    .line 33
    .line 34
    iget-object v3, p0, Lpea;->k:Lpep;

    .line 35
    .line 36
    iget-object v4, v3, Lpep;->h:Lpdy;

    .line 37
    .line 38
    if-ne v4, v1, :cond_0

    .line 39
    .line 40
    invoke-virtual {v3, v2}, Lpep;->q(Ljava/lang/CharSequence;)Z

    .line 41
    .line 42
    .line 43
    move-result v1

    .line 44
    if-eqz v1, :cond_0

    .line 45
    .line 46
    invoke-virtual {p0}, Lpea;->f()Lpfg;

    .line 47
    .line 48
    .line 49
    move-result-object v0

    .line 50
    move v1, p1

    .line 51
    move v2, p2

    .line 52
    move-object v3, p3

    .line 53
    move-object/from16 v4, p4

    .line 54
    .line 55
    move-object/from16 v5, p5

    .line 56
    .line 57
    move-object/from16 v6, p6

    .line 58
    .line 59
    move-object/from16 v7, p7

    .line 60
    .line 61
    invoke-interface/range {v0 .. v7}, Lpfg;->H(IILjava/lang/CharSequence;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 62
    .line 63
    .line 64
    move-result p1

    .line 65
    if-eqz p1, :cond_2

    .line 66
    .line 67
    const/4 p2, 0x3

    .line 68
    invoke-virtual {p0, p2}, Lpea;->Q(I)V

    .line 69
    .line 70
    .line 71
    goto :goto_0

    .line 72
    :cond_0
    invoke-virtual {p0}, Lpea;->f()Lpfg;

    .line 73
    .line 74
    .line 75
    move-result-object v1

    .line 76
    move v2, p1

    .line 77
    move v3, p2

    .line 78
    move-object v4, p3

    .line 79
    move-object/from16 v5, p4

    .line 80
    .line 81
    move-object/from16 v6, p5

    .line 82
    .line 83
    move-object/from16 v7, p6

    .line 84
    .line 85
    move-object/from16 v8, p7

    .line 86
    .line 87
    invoke-interface/range {v1 .. v8}, Lpfg;->H(IILjava/lang/CharSequence;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 88
    .line 89
    .line 90
    move-result p1

    .line 91
    if-eqz p1, :cond_2

    .line 92
    .line 93
    invoke-virtual {p0, v0}, Lpea;->Q(I)V

    .line 94
    .line 95
    .line 96
    goto :goto_0

    .line 97
    :cond_1
    invoke-virtual {p0}, Lpea;->f()Lpfg;

    .line 98
    .line 99
    .line 100
    move-result-object v4

    .line 101
    move v5, p1

    .line 102
    move v6, p2

    .line 103
    move-object v7, p3

    .line 104
    move-object/from16 v8, p4

    .line 105
    .line 106
    move-object/from16 v9, p5

    .line 107
    .line 108
    move-object/from16 v10, p6

    .line 109
    .line 110
    move-object/from16 v11, p7

    .line 111
    .line 112
    invoke-interface/range {v4 .. v11}, Lpfg;->H(IILjava/lang/CharSequence;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 113
    .line 114
    .line 115
    move-result p1

    .line 116
    if-eqz p1, :cond_2

    .line 117
    .line 118
    invoke-virtual {p0, v3}, Lpea;->Q(I)V

    .line 119
    .line 120
    .line 121
    :cond_2
    :goto_0
    if-eqz p1, :cond_3

    .line 122
    .line 123
    iget-object p0, p0, Lpea;->m:Lpdq;

    .line 124
    .line 125
    invoke-virtual {p0}, Lpdq;->a()V

    .line 126
    .line 127
    .line 128
    :cond_3
    return-void
.end method
