.class public Ladgg;
.super Ladbi;
.source "PG"

# interfaces
.implements Ladgf;


# instance fields
.field public final b:Ladgf;


# direct methods
.method public constructor <init>(Lacwc;Ladgf;)V
    .locals 1

    .line 1
    const/4 v0, 0x1

    .line 2
    invoke-direct {p0, p1, v0, v0}, Ladbi;-><init>(Lacwc;ZZ)V

    .line 3
    .line 4
    .line 5
    iput-object p2, p0, Ladgg;->b:Ladgf;

    .line 6
    .line 7
    return-void
.end method


# virtual methods
.method public final A()Ladfu;
    .locals 0

    .line 1
    iget-object p0, p0, Ladgg;->b:Ladgf;

    .line 2
    .line 3
    invoke-interface {p0}, Ladgf;->A()Ladfu;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final B()Ladng;
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public final K(Ljava/lang/Throwable;)V
    .locals 2

    .line 1
    iget-object v0, p0, Ladgg;->b:Ladgf;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-virtual {p0, p1, v1}, Ladef;->H(Ljava/lang/Throwable;Ljava/lang/String;)Ljava/util/concurrent/CancellationException;

    .line 5
    .line 6
    .line 7
    move-result-object p1

    .line 8
    invoke-interface {v0, p1}, Ladgf;->t(Ljava/util/concurrent/CancellationException;)V

    .line 9
    .line 10
    .line 11
    invoke-virtual {p0, p1, v1}, Ladef;->O(Ljava/lang/Object;Ladeq;)Z

    .line 12
    .line 13
    .line 14
    return-void
.end method

.method public final d(Lacvx;)Ljava/lang/Object;
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public final e(Lacvx;)Ljava/lang/Object;
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public final h(Ljava/lang/Object;Lacvx;)Ljava/lang/Object;
    .locals 0

    .line 1
    iget-object p0, p0, Ladgg;->b:Ladgf;

    .line 2
    .line 3
    invoke-interface {p0, p1, p2}, Ladgf;->h(Ljava/lang/Object;Lacvx;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final i()Ljava/lang/Object;
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public final j(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 0

    .line 1
    iget-object p0, p0, Ladgg;->b:Ladgf;

    .line 2
    .line 3
    invoke-interface {p0, p1}, Ladgf;->j(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final r(Lacxs;)V
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public final t(Ljava/util/concurrent/CancellationException;)V
    .locals 2

    .line 1
    invoke-virtual {p0}, Ladef;->v()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-nez v0, :cond_1

    .line 6
    .line 7
    if-nez p1, :cond_0

    .line 8
    .line 9
    new-instance p1, Laddt;

    .line 10
    .line 11
    invoke-virtual {p0}, Ladef;->jH()Ljava/lang/String;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    const/4 v1, 0x0

    .line 16
    invoke-direct {p1, v0, v1, p0}, Laddt;-><init>(Ljava/lang/String;Ljava/lang/Throwable;Ladds;)V

    .line 17
    .line 18
    .line 19
    :cond_0
    invoke-virtual {p0, p1}, Ladef;->K(Ljava/lang/Throwable;)V

    .line 20
    .line 21
    .line 22
    :cond_1
    return-void
.end method

.method public final u(Ljava/lang/Throwable;)Z
    .locals 0

    .line 1
    iget-object p0, p0, Ladgg;->b:Ladgf;

    .line 2
    .line 3
    invoke-interface {p0, p1}, Ladgf;->u(Ljava/lang/Throwable;)Z

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method

.method public final y()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method
