.class public final Lofa;
.super Lqco;
.source "PG"


# virtual methods
.method public final a(I)V
    .locals 2

    .line 1
    sget-object p0, Lodt;->b:Lodt;

    .line 2
    .line 3
    const/4 p1, 0x0

    .line 4
    if-eqz p0, :cond_1

    .line 5
    .line 6
    const-class p0, Lodt;

    .line 7
    .line 8
    monitor-enter p0

    .line 9
    :try_start_0
    sget-object v0, Lodt;->b:Lodt;

    .line 10
    .line 11
    if-eqz v0, :cond_0

    .line 12
    .line 13
    sget-object v1, Lohu;->c:Lomh;

    .line 14
    .line 15
    invoke-interface {v1, v0}, Lomh;->k(Lomf;)V

    .line 16
    .line 17
    .line 18
    sput-object p1, Lodt;->b:Lodt;

    .line 19
    .line 20
    :cond_0
    monitor-exit p0

    .line 21
    goto :goto_1

    .line 22
    :goto_0
    monitor-exit p0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 23
    throw p1

    .line 24
    :catchall_0
    move-exception p1

    .line 25
    goto :goto_0

    .line 26
    :cond_1
    :goto_1
    sget-object p0, Loia;->b:Loia;

    .line 27
    .line 28
    const-class p0, Loia;

    .line 29
    .line 30
    monitor-enter p0

    .line 31
    :try_start_1
    sput-object p1, Loia;->b:Loia;

    .line 32
    .line 33
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_2

    .line 34
    new-instance p0, Lohy;

    .line 35
    .line 36
    const/4 v0, 0x0

    .line 37
    invoke-direct {p0, v0}, Lohy;-><init>(I)V

    .line 38
    .line 39
    .line 40
    sput-object p0, Loia;->c:Ljava/util/function/Supplier;

    .line 41
    .line 42
    new-instance p0, Lohz;

    .line 43
    .line 44
    invoke-direct {p0}, Ljava/lang/ThreadLocal;-><init>()V

    .line 45
    .line 46
    .line 47
    sput-object p0, Loia;->d:Ljava/lang/ThreadLocal;

    .line 48
    .line 49
    const-class v0, Lodz;

    .line 50
    .line 51
    monitor-enter v0

    .line 52
    :try_start_2
    sput-object p1, Lodz;->b:Lodz;

    .line 53
    .line 54
    monitor-exit v0

    .line 55
    return-void

    .line 56
    :goto_2
    monitor-exit v0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 57
    throw p0

    .line 58
    :catchall_1
    move-exception p0

    .line 59
    goto :goto_2

    .line 60
    :goto_3
    :try_start_3
    monitor-exit p0
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_2

    .line 61
    throw p1

    .line 62
    :catchall_2
    move-exception p1

    .line 63
    goto :goto_3
.end method
