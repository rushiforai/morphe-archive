.class public final Lfmw;
.super Lflt;
.source "PG"


# instance fields
.field public final n:Z


# direct methods
.method public constructor <init>(Loki;Ljava/lang/Runnable;Ljava/util/function/Consumer;)V
    .locals 3

    .line 1
    new-instance v0, Lfna;

    .line 2
    .line 3
    sget-object v1, Lndf;->at:Lomh;

    .line 4
    .line 5
    invoke-interface {v1}, Lomh;->g()Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    move-result-object v2

    .line 9
    check-cast v2, Ljava/lang/Boolean;

    .line 10
    .line 11
    invoke-virtual {v2}, Ljava/lang/Boolean;->booleanValue()Z

    .line 12
    .line 13
    .line 14
    move-result v2

    .line 15
    invoke-direct {v0, p1, p2, p3, v2}, Lfna;-><init>(Loki;Ljava/lang/Runnable;Ljava/util/function/Consumer;Z)V

    .line 16
    .line 17
    .line 18
    invoke-direct {p0, p1, v0}, Lflt;-><init>(Loki;Lfmf;)V

    .line 19
    .line 20
    .line 21
    invoke-interface {v1}, Lomh;->g()Ljava/lang/Object;

    .line 22
    .line 23
    .line 24
    move-result-object p1

    .line 25
    check-cast p1, Ljava/lang/Boolean;

    .line 26
    .line 27
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 28
    .line 29
    .line 30
    move-result p1

    .line 31
    iput-boolean p1, p0, Lfmw;->n:Z

    .line 32
    .line 33
    return-void
.end method


# virtual methods
.method public final e(Lqgi;Landroid/view/View;)V
    .locals 0

    .line 1
    sget-object p2, Lqgi;->b:Lqgi;

    .line 2
    .line 3
    if-ne p1, p2, :cond_1

    .line 4
    .line 5
    iget-boolean p1, p0, Lfmw;->n:Z

    .line 6
    .line 7
    if-nez p1, :cond_0

    .line 8
    .line 9
    iget-object p1, p0, Lfmw;->e:Ljava/util/concurrent/atomic/AtomicReference;

    .line 10
    .line 11
    sget-object p2, Lfmg;->a:Lfmg;

    .line 12
    .line 13
    invoke-virtual {p1, p2}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 14
    .line 15
    .line 16
    :cond_0
    invoke-virtual {p0}, Lflt;->i()V

    .line 17
    .line 18
    .line 19
    invoke-virtual {p0}, Lflt;->k()V

    .line 20
    .line 21
    .line 22
    iget-object p1, p0, Lflt;->l:Lndy;

    .line 23
    .line 24
    if-eqz p1, :cond_1

    .line 25
    .line 26
    invoke-virtual {p1}, Lndy;->h()V

    .line 27
    .line 28
    .line 29
    const/4 p1, 0x0

    .line 30
    iput-object p1, p0, Lflt;->l:Lndy;

    .line 31
    .line 32
    :cond_1
    return-void
.end method

.method public final gw(Lqge;Lqgi;Landroid/view/View;)V
    .locals 0

    .line 1
    sget-object p1, Lqgi;->a:Lqgi;

    .line 2
    .line 3
    if-eq p2, p1, :cond_0

    .line 4
    .line 5
    sget-object p1, Lqgi;->d:Lqgi;

    .line 6
    .line 7
    if-ne p2, p1, :cond_1

    .line 8
    .line 9
    invoke-static {}, Lmtq;->u()Z

    .line 10
    .line 11
    .line 12
    move-result p1

    .line 13
    if-eqz p1, :cond_1

    .line 14
    .line 15
    :cond_0
    iget-object p0, p0, Lfmw;->d:Lfmf;

    .line 16
    .line 17
    invoke-static {}, Lfna;->g()Lqgi;

    .line 18
    .line 19
    .line 20
    move-result-object p1

    .line 21
    check-cast p0, Lfna;

    .line 22
    .line 23
    iput-object p1, p0, Lfna;->j:Lqgi;

    .line 24
    .line 25
    invoke-virtual {p0}, Lfna;->a()Lflz;

    .line 26
    .line 27
    .line 28
    move-result-object p1

    .line 29
    iget-object p0, p0, Lfna;->e:Lfmg;

    .line 30
    .line 31
    invoke-interface {p1, p0}, Lflz;->l(Lfmg;)V

    .line 32
    .line 33
    .line 34
    :cond_1
    return-void
.end method

.method public final gx(Lqge;Lqgi;Landroid/view/View;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final t()V
    .locals 2

    .line 1
    invoke-virtual {p0}, Lflt;->k()V

    .line 2
    .line 3
    .line 4
    invoke-virtual {p0}, Lflt;->j()V

    .line 5
    .line 6
    .line 7
    iget-object v0, p0, Lflt;->d:Lfmf;

    .line 8
    .line 9
    invoke-virtual {v0}, Lfmf;->b()V

    .line 10
    .line 11
    .line 12
    invoke-virtual {v0}, Lfmf;->a()Lflz;

    .line 13
    .line 14
    .line 15
    move-result-object v1

    .line 16
    iget-object v0, v0, Lfmf;->f:Lfmg;

    .line 17
    .line 18
    invoke-static {v0}, Lfmf;->f(Lfmg;)Z

    .line 19
    .line 20
    .line 21
    move-result v0

    .line 22
    invoke-interface {v1, v0}, Lflz;->k(Z)V

    .line 23
    .line 24
    .line 25
    iget-object v0, p0, Lflt;->g:Lflk;

    .line 26
    .line 27
    if-eqz v0, :cond_0

    .line 28
    .line 29
    invoke-virtual {v0}, Lflk;->a()V

    .line 30
    .line 31
    .line 32
    const/4 v0, 0x0

    .line 33
    iput-object v0, p0, Lflt;->g:Lflk;

    .line 34
    .line 35
    :cond_0
    iget-boolean v0, p0, Lfmw;->n:Z

    .line 36
    .line 37
    if-eqz v0, :cond_1

    .line 38
    .line 39
    iget-object p0, p0, Lfmw;->e:Ljava/util/concurrent/atomic/AtomicReference;

    .line 40
    .line 41
    sget-object v0, Lfmg;->a:Lfmg;

    .line 42
    .line 43
    invoke-virtual {p0, v0}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 44
    .line 45
    .line 46
    :cond_1
    return-void
.end method
