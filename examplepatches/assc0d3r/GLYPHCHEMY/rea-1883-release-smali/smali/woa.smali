.class public final Lwoa;
.super Lybl;
.source "PG"


# direct methods
.method public static c(Lycb;)Lwoa;
    .locals 1

    .line 1
    instance-of v0, p0, Lwoa;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    check-cast p0, Lwoa;

    .line 6
    .line 7
    goto :goto_0

    .line 8
    :cond_0
    new-instance v0, Lwoa;

    .line 9
    .line 10
    invoke-direct {v0, p0}, Lybl;-><init>(Lycb;)V

    .line 11
    .line 12
    .line 13
    move-object p0, v0

    .line 14
    :goto_0
    return-object p0
.end method


# virtual methods
.method public final a(Ljava/lang/Class;Lwqz;Ljava/util/concurrent/Executor;)Lwoa;
    .locals 1

    .line 1
    iget-object p0, p0, Lybl;->c:Lycb;

    .line 2
    .line 3
    new-instance v0, Lwoa;

    .line 4
    .line 5
    invoke-static {p0, p1, p2, p3}, Lwcs;->E(Lycb;Ljava/lang/Class;Lwqz;Ljava/util/concurrent/Executor;)Lycb;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    invoke-direct {v0, p0}, Lybl;-><init>(Lycb;)V

    .line 10
    .line 11
    .line 12
    return-object v0
.end method

.method public final d(Lwqz;Ljava/util/concurrent/Executor;)Lwoa;
    .locals 3

    .line 1
    new-instance v0, Lwoa;

    .line 2
    .line 3
    sget v1, Lwnx;->a:I

    .line 4
    .line 5
    invoke-static {}, Lwmz;->b()Lwnp;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    new-instance v2, Lwnv;

    .line 10
    .line 11
    invoke-direct {v2, v1, p1}, Lwnv;-><init>(Lwnp;Lwqz;)V

    .line 12
    .line 13
    .line 14
    sget p1, Lyab;->c:I

    .line 15
    .line 16
    iget-object p0, p0, Lybl;->c:Lycb;

    .line 17
    .line 18
    new-instance p1, Lyaa;

    .line 19
    .line 20
    invoke-direct {p1, p0, v2}, Lyaa;-><init>(Lycb;Lwqz;)V

    .line 21
    .line 22
    .line 23
    invoke-static {p2, p1}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 24
    .line 25
    .line 26
    move-result-object p2

    .line 27
    invoke-interface {p0, p1, p2}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 28
    .line 29
    .line 30
    invoke-direct {v0, p1}, Lybl;-><init>(Lycb;)V

    .line 31
    .line 32
    .line 33
    return-object v0
.end method
