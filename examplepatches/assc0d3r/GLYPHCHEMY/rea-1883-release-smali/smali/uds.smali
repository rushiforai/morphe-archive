.class public final Luds;
.super Lybl;
.source "PG"


# direct methods
.method public static d(Lycb;)Luds;
    .locals 1

    .line 1
    instance-of v0, p0, Luds;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    check-cast p0, Luds;

    .line 6
    .line 7
    goto :goto_0

    .line 8
    :cond_0
    new-instance v0, Luds;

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
.method public final a(Ljava/lang/Class;Lwqz;Ljava/util/concurrent/Executor;)Luds;
    .locals 3

    .line 1
    new-instance v0, Luds;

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
    invoke-direct {v2, v1, p2}, Lwnv;-><init>(Lwnp;Lwqz;)V

    .line 12
    .line 13
    .line 14
    sget p2, Lxzi;->d:I

    .line 15
    .line 16
    iget-object p0, p0, Lybl;->c:Lycb;

    .line 17
    .line 18
    new-instance p2, Lxzh;

    .line 19
    .line 20
    invoke-direct {p2, p0, p1, v2}, Lxzh;-><init>(Lycb;Ljava/lang/Class;Lwqz;)V

    .line 21
    .line 22
    .line 23
    invoke-static {p3, p2}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 24
    .line 25
    .line 26
    move-result-object p1

    .line 27
    invoke-interface {p0, p2, p1}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 28
    .line 29
    .line 30
    invoke-direct {v0, p2}, Lybl;-><init>(Lycb;)V

    .line 31
    .line 32
    .line 33
    return-object v0
.end method

.method public final c(Ljava/lang/Class;Lyah;Ljava/util/concurrent/Executor;)Luds;
    .locals 4

    .line 1
    new-instance v0, Luds;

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
    new-instance v2, Lyaj;

    .line 10
    .line 11
    const/4 v3, 0x1

    .line 12
    invoke-direct {v2, v1, p2, v3}, Lyaj;-><init>(Lwnp;Lyah;I)V

    .line 13
    .line 14
    .line 15
    sget p2, Lxzi;->d:I

    .line 16
    .line 17
    iget-object p0, p0, Lybl;->c:Lycb;

    .line 18
    .line 19
    new-instance p2, Lxzg;

    .line 20
    .line 21
    invoke-direct {p2, p0, p1, v2}, Lxzg;-><init>(Lycb;Ljava/lang/Class;Lyah;)V

    .line 22
    .line 23
    .line 24
    invoke-static {p3, p2}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 25
    .line 26
    .line 27
    move-result-object p1

    .line 28
    invoke-interface {p0, p2, p1}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 29
    .line 30
    .line 31
    invoke-direct {v0, p2}, Lybl;-><init>(Lycb;)V

    .line 32
    .line 33
    .line 34
    return-object v0
.end method

.method public final e(Lwqz;Ljava/util/concurrent/Executor;)Luds;
    .locals 3

    .line 1
    new-instance v0, Luds;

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

.method public final g(Lyah;Ljava/util/concurrent/Executor;)Luds;
    .locals 4

    .line 1
    new-instance v0, Luds;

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
    new-instance v2, Lyaj;

    .line 10
    .line 11
    const/4 v3, 0x1

    .line 12
    invoke-direct {v2, v1, p1, v3}, Lyaj;-><init>(Lwnp;Lyah;I)V

    .line 13
    .line 14
    .line 15
    sget p1, Lyab;->c:I

    .line 16
    .line 17
    iget-object p0, p0, Lybl;->c:Lycb;

    .line 18
    .line 19
    new-instance p1, Lxzz;

    .line 20
    .line 21
    invoke-direct {p1, p0, v2}, Lxzz;-><init>(Lycb;Lyah;)V

    .line 22
    .line 23
    .line 24
    invoke-static {p2, p1}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 25
    .line 26
    .line 27
    move-result-object p2

    .line 28
    invoke-interface {p0, p1, p2}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 29
    .line 30
    .line 31
    invoke-direct {v0, p1}, Lybl;-><init>(Lycb;)V

    .line 32
    .line 33
    .line 34
    return-object v0
.end method
