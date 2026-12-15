.class final Laxv;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Laqf;


# instance fields
.field public final a:Layc;

.field private final b:Laqf;

.field private final c:Layb;

.field private final d:Lanr;


# direct methods
.method public constructor <init>(Laqf;Lanr;Lacjv;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Laxv;->b:Laqf;

    .line 5
    .line 6
    iput-object p2, p0, Laxv;->d:Lanr;

    .line 7
    .line 8
    new-instance p2, Layb;

    .line 9
    .line 10
    check-cast p1, Laph;

    .line 11
    .line 12
    iget-object v0, p1, Laph;->b:Lape;

    .line 13
    .line 14
    invoke-direct {p2, v0, p3}, Layb;-><init>(Lapz;Lacjv;)V

    .line 15
    .line 16
    .line 17
    iput-object p2, p0, Laxv;->c:Layb;

    .line 18
    .line 19
    new-instance p2, Layc;

    .line 20
    .line 21
    iget-object p1, p1, Laph;->a:Lapg;

    .line 22
    .line 23
    invoke-direct {p2, p1}, Layc;-><init>(Laqd;)V

    .line 24
    .line 25
    .line 26
    iput-object p2, p0, Laxv;->a:Layc;

    .line 27
    .line 28
    return-void
.end method


# virtual methods
.method public final synthetic a()Laks;
    .locals 0

    .line 1
    iget-object p0, p0, Laxv;->a:Layc;

    .line 2
    .line 3
    return-object p0
.end method

.method public final synthetic b()Lapt;
    .locals 0

    .line 1
    sget-object p0, Lapw;->a:Lapt;

    .line 2
    .line 3
    return-object p0
.end method

.method public final c()Lapz;
    .locals 0

    .line 1
    iget-object p0, p0, Laxv;->c:Layb;

    .line 2
    .line 3
    return-object p0
.end method

.method public final d()Laqd;
    .locals 0

    .line 1
    iget-object p0, p0, Laxv;->a:Layc;

    .line 2
    .line 3
    return-object p0
.end method

.method public final e()Lasb;
    .locals 0

    .line 1
    iget-object p0, p0, Laxv;->b:Laqf;

    .line 2
    .line 3
    invoke-interface {p0}, Laqf;->e()Lasb;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final f()Lycb;
    .locals 1

    .line 1
    new-instance p0, Ljava/lang/UnsupportedOperationException;

    .line 2
    .line 3
    const-string v0, "Operation not supported by VirtualCamera."

    .line 4
    .line 5
    invoke-direct {p0, v0}, Ljava/lang/UnsupportedOperationException;-><init>(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    throw p0
.end method

.method public final g(Ljava/util/Collection;)V
    .locals 0

    .line 1
    new-instance p0, Ljava/lang/UnsupportedOperationException;

    .line 2
    .line 3
    const-string p1, "Operation not supported by VirtualCamera."

    .line 4
    .line 5
    invoke-direct {p0, p1}, Ljava/lang/UnsupportedOperationException;-><init>(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    throw p0
.end method

.method public final h(Ljava/util/Collection;)V
    .locals 0

    .line 1
    new-instance p0, Ljava/lang/UnsupportedOperationException;

    .line 2
    .line 3
    const-string p1, "Operation not supported by VirtualCamera."

    .line 4
    .line 5
    invoke-direct {p0, p1}, Ljava/lang/UnsupportedOperationException;-><init>(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    throw p0
.end method

.method public final synthetic i()V
    .locals 0

    .line 1
    return-void
.end method

.method public final j(Lans;)V
    .locals 0

    .line 1
    invoke-static {}, Laus;->h()V

    .line 2
    .line 3
    .line 4
    iget-object p0, p0, Laxv;->d:Lanr;

    .line 5
    .line 6
    invoke-interface {p0, p1}, Lanr;->j(Lans;)V

    .line 7
    .line 8
    .line 9
    return-void
.end method

.method public final k(Lans;)V
    .locals 0

    .line 1
    invoke-static {}, Laus;->h()V

    .line 2
    .line 3
    .line 4
    iget-object p0, p0, Laxv;->d:Lanr;

    .line 5
    .line 6
    invoke-interface {p0, p1}, Lanr;->k(Lans;)V

    .line 7
    .line 8
    .line 9
    return-void
.end method

.method public final l(Lans;)V
    .locals 0

    .line 1
    invoke-static {}, Laus;->h()V

    .line 2
    .line 3
    .line 4
    iget-object p0, p0, Laxv;->d:Lanr;

    .line 5
    .line 6
    invoke-interface {p0, p1}, Lanr;->l(Lans;)V

    .line 7
    .line 8
    .line 9
    return-void
.end method

.method public final m(Lans;)V
    .locals 2

    .line 1
    invoke-static {}, Laus;->h()V

    .line 2
    .line 3
    .line 4
    invoke-static {}, Laus;->h()V

    .line 5
    .line 6
    .line 7
    iget-object p0, p0, Laxv;->d:Lanr;

    .line 8
    .line 9
    check-cast p0, Laxx;

    .line 10
    .line 11
    invoke-virtual {p0, p1}, Laxx;->i(Lans;)Z

    .line 12
    .line 13
    .line 14
    move-result v0

    .line 15
    if-eqz v0, :cond_2

    .line 16
    .line 17
    invoke-virtual {p0, p1}, Laxx;->n(Lans;)Z

    .line 18
    .line 19
    .line 20
    move-result v0

    .line 21
    if-eqz v0, :cond_0

    .line 22
    .line 23
    invoke-virtual {p0}, Laxx;->e()V

    .line 24
    .line 25
    .line 26
    goto :goto_0

    .line 27
    :cond_0
    invoke-virtual {p0, p1}, Laxx;->b(Lans;)Lawp;

    .line 28
    .line 29
    .line 30
    move-result-object v0

    .line 31
    invoke-static {p1}, Laxx;->a(Lans;)Lard;

    .line 32
    .line 33
    .line 34
    move-result-object v1

    .line 35
    if-eqz v1, :cond_1

    .line 36
    .line 37
    invoke-virtual {p0, v0, v1, p1}, Laxx;->d(Lawp;Lard;Lans;)V

    .line 38
    .line 39
    .line 40
    goto :goto_0

    .line 41
    :cond_1
    invoke-virtual {v0}, Lawp;->g()V

    .line 42
    .line 43
    .line 44
    :cond_2
    :goto_0
    return-void
.end method

.method public final synthetic n(Z)V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic o(Lapt;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic p(Z)V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic q(Laqz;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final r()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public final synthetic s()Z
    .locals 0

    .line 1
    invoke-static {p0}, Lauh;->P(Laqf;)Z

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    return p0
.end method

.method public final synthetic t()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public final synthetic u()Lycb;
    .locals 1

    .line 1
    new-instance p0, Lakk;

    .line 2
    .line 3
    const-string v0, "Dynamic UseCase switching is not supported"

    .line 4
    .line 5
    invoke-direct {p0, v0}, Lakk;-><init>(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    new-instance v0, Lava;

    .line 9
    .line 10
    invoke-direct {v0, p0}, Lava;-><init>(Ljava/lang/Throwable;)V

    .line 11
    .line 12
    .line 13
    return-object v0
.end method
