.class public final Laaus;
.super Lzxd;
.source "PG"


# static fields
.field static d:Z = true

.field private static final f:Lzxq;


# instance fields
.field public final e:Laatw;

.field private final g:Laaun;

.field private final h:Laate;

.field private final i:Laaqe;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    new-instance v0, Lzxq;

    .line 2
    .line 3
    invoke-direct {v0}, Lzxq;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Laaus;->f:Lzxq;

    .line 7
    .line 8
    return-void
.end method

.method public constructor <init>(Laate;Laaun;Laatw;)V
    .locals 1

    .line 1
    invoke-interface {p3}, Laatw;->h()V

    .line 2
    .line 3
    .line 4
    invoke-interface {p3}, Laatw;->h()V

    .line 5
    .line 6
    .line 7
    sget-object v0, Laaus;->f:Lzxq;

    .line 8
    .line 9
    invoke-direct {p0, v0}, Lzxd;-><init>(Lzxq;)V

    .line 10
    .line 11
    .line 12
    iput-object p1, p0, Laaus;->h:Laate;

    .line 13
    .line 14
    iput-object p2, p0, Laaus;->g:Laaun;

    .line 15
    .line 16
    invoke-static {}, Lzxg;->b()Lzxg;

    .line 17
    .line 18
    .line 19
    move-result-object p1

    .line 20
    invoke-virtual {p1}, Lzxg;->a()Landroid/content/Context;

    .line 21
    .line 22
    .line 23
    move-result-object p1

    .line 24
    new-instance p2, Laaqe;

    .line 25
    .line 26
    invoke-direct {p2, p1}, Laaqe;-><init>(Landroid/content/Context;)V

    .line 27
    .line 28
    .line 29
    iput-object p2, p0, Laaus;->i:Laaqe;

    .line 30
    .line 31
    iput-object p3, p0, Laaus;->e:Laatw;

    .line 32
    .line 33
    return-void
.end method

.method private final e(Laamd;JLaatp;)V
    .locals 11

    .line 1
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 2
    .line 3
    .line 4
    move-result-wide v0

    .line 5
    sub-long v2, v0, p2

    .line 6
    .line 7
    new-instance v0, Laaur;

    .line 8
    .line 9
    move-object v1, p0

    .line 10
    move-object v4, p1

    .line 11
    move-object v5, p4

    .line 12
    invoke-direct/range {v0 .. v5}, Laaur;-><init>(Laaus;JLaamd;Laatp;)V

    .line 13
    .line 14
    .line 15
    iget-object v1, p0, Laaus;->h:Laate;

    .line 16
    .line 17
    sget-object p2, Laame;->f:Laame;

    .line 18
    .line 19
    invoke-virtual {v1, v0, p2}, Laate;->c(Laatd;Laame;)V

    .line 20
    .line 21
    .line 22
    new-instance p2, Laavh;

    .line 23
    .line 24
    const/4 p3, 0x0

    .line 25
    invoke-direct {p2, p3}, Laavh;-><init>([B)V

    .line 26
    .line 27
    .line 28
    iput-object p1, p2, Laavh;->a:Ljava/lang/Object;

    .line 29
    .line 30
    sget-boolean p3, Laaus;->d:Z

    .line 31
    .line 32
    invoke-static {p3}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 33
    .line 34
    .line 35
    move-result-object p3

    .line 36
    iput-object p3, p2, Laavh;->c:Ljava/lang/Object;

    .line 37
    .line 38
    new-instance p3, Labql;

    .line 39
    .line 40
    invoke-direct {p3}, Ljava/lang/Object;-><init>()V

    .line 41
    .line 42
    .line 43
    iget-object p4, p0, Laaus;->e:Laatw;

    .line 44
    .line 45
    invoke-interface {p4}, Laatw;->h()V

    .line 46
    .line 47
    .line 48
    sget-object v0, Laapf;->b:Laapf;

    .line 49
    .line 50
    iput-object v0, p3, Labql;->a:Ljava/lang/Object;

    .line 51
    .line 52
    new-instance v0, Laapg;

    .line 53
    .line 54
    invoke-direct {v0, p3}, Laapg;-><init>(Labql;)V

    .line 55
    .line 56
    .line 57
    iput-object v0, p2, Laavh;->b:Ljava/lang/Object;

    .line 58
    .line 59
    move-wide v4, v2

    .line 60
    new-instance v3, Lzzw;

    .line 61
    .line 62
    invoke-direct {v3, p2}, Lzzw;-><init>(Laavh;)V

    .line 63
    .line 64
    .line 65
    new-instance v6, Lacjv;

    .line 66
    .line 67
    invoke-direct {v6, p0}, Lacjv;-><init>(Ljava/lang/Object;)V

    .line 68
    .line 69
    .line 70
    sget-object v2, Laame;->bi:Laame;

    .line 71
    .line 72
    sget-object p2, Lzxe;->a:Lzxe;

    .line 73
    .line 74
    new-instance v0, Lfgj;

    .line 75
    .line 76
    const/4 v7, 0x4

    .line 77
    invoke-direct/range {v0 .. v7}, Lfgj;-><init>(Laate;Laame;Ljava/lang/Object;JLacjv;I)V

    .line 78
    .line 79
    .line 80
    move-wide v2, v4

    .line 81
    invoke-interface {p2, v0}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 82
    .line 83
    .line 84
    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    .line 85
    .line 86
    .line 87
    move-result-wide v9

    .line 88
    sub-long v7, v9, v2

    .line 89
    .line 90
    iget-object v4, p0, Laaus;->i:Laaqe;

    .line 91
    .line 92
    invoke-interface {p4}, Laatw;->a()I

    .line 93
    .line 94
    .line 95
    move-result v5

    .line 96
    iget v6, p1, Laamd;->bl:I

    .line 97
    .line 98
    invoke-virtual/range {v4 .. v10}, Laaqe;->a(IIJJ)V

    .line 99
    .line 100
    .line 101
    return-void
.end method


# virtual methods
.method public final declared-synchronized a()V
    .locals 1

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Laaus;->g:Laaun;

    .line 3
    .line 4
    invoke-interface {v0}, Laaun;->a()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 5
    .line 6
    .line 7
    monitor-exit p0

    .line 8
    return-void

    .line 9
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 10
    throw v0

    .line 11
    :catchall_0
    move-exception v0

    .line 12
    goto :goto_0
.end method

.method public final declared-synchronized b()V
    .locals 1

    .line 1
    monitor-enter p0

    .line 2
    const/4 v0, 0x1

    .line 3
    :try_start_0
    sput-boolean v0, Laaus;->d:Z

    .line 4
    .line 5
    iget-object v0, p0, Laaus;->g:Laaun;

    .line 6
    .line 7
    invoke-interface {v0}, Laaun;->b()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 8
    .line 9
    .line 10
    monitor-exit p0

    .line 11
    return-void

    .line 12
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 13
    throw v0

    .line 14
    :catchall_0
    move-exception v0

    .line 15
    goto :goto_0
.end method

.method public final declared-synchronized d(Laatp;)Laaqf;
    .locals 5

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 3
    .line 4
    .line 5
    move-result-wide v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 6
    :try_start_1
    iget-object v2, p0, Laaus;->g:Laaun;

    .line 7
    .line 8
    invoke-interface {v2, p1}, Laaun;->c(Laatp;)Laaqf;

    .line 9
    .line 10
    .line 11
    move-result-object v2

    .line 12
    sget-object v3, Laamd;->a:Laamd;

    .line 13
    .line 14
    invoke-direct {p0, v3, v0, v1, p1}, Laaus;->e(Laamd;JLaatp;)V

    .line 15
    .line 16
    .line 17
    const/4 v3, 0x0

    .line 18
    sput-boolean v3, Laaus;->d:Z
    :try_end_1
    .catch Lzwr; {:try_start_1 .. :try_end_1} :catch_0
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 19
    .line 20
    monitor-exit p0

    .line 21
    return-object v2

    .line 22
    :catch_0
    move-exception v2

    .line 23
    :try_start_2
    iget v3, v2, Lzwr;->a:I

    .line 24
    .line 25
    const/16 v4, 0xe

    .line 26
    .line 27
    if-ne v3, v4, :cond_0

    .line 28
    .line 29
    sget-object v3, Laamd;->k:Laamd;

    .line 30
    .line 31
    goto :goto_0

    .line 32
    :cond_0
    sget-object v3, Laamd;->bk:Laamd;

    .line 33
    .line 34
    :goto_0
    invoke-direct {p0, v3, v0, v1, p1}, Laaus;->e(Laamd;JLaatp;)V

    .line 35
    .line 36
    .line 37
    throw v2

    .line 38
    :goto_1
    monitor-exit p0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 39
    throw p1

    .line 40
    :catchall_0
    move-exception p1

    .line 41
    goto :goto_1
.end method
