.class public final Lzxg;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field private static final a:Ljava/lang/Object;

.field private static b:Lzxg;


# instance fields
.field private c:Lyrs;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    new-instance v0, Ljava/lang/Object;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lzxg;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method

.method private constructor <init>()V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public static b()Lzxg;
    .locals 3

    .line 1
    sget-object v0, Lzxg;->a:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    sget-object v1, Lzxg;->b:Lzxg;

    .line 5
    .line 6
    if-eqz v1, :cond_0

    .line 7
    .line 8
    const/4 v1, 0x1

    .line 9
    goto :goto_0

    .line 10
    :cond_0
    const/4 v1, 0x0

    .line 11
    :goto_0
    const-string v2, "MlKitContext has not been initialized"

    .line 12
    .line 13
    invoke-static {v1, v2}, Llqe;->ar(ZLjava/lang/Object;)V

    .line 14
    .line 15
    .line 16
    sget-object v1, Lzxg;->b:Lzxg;

    .line 17
    .line 18
    invoke-static {v1}, Llqe;->av(Ljava/lang/Object;)V

    .line 19
    .line 20
    .line 21
    monitor-exit v0

    .line 22
    return-object v1

    .line 23
    :goto_1
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 24
    throw v1

    .line 25
    :catchall_0
    move-exception v1

    .line 26
    goto :goto_1
.end method

.method public static d(Landroid/content/Context;)V
    .locals 9

    .line 1
    sget-object v0, Lzxg;->a:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    sget-object v1, Lzxg;->b:Lzxg;

    .line 5
    .line 6
    if-nez v1, :cond_2

    .line 7
    .line 8
    monitor-enter v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_2

    .line 9
    :try_start_1
    sget-object v1, Lmgw;->a:Ljava/util/concurrent/Executor;

    .line 10
    .line 11
    monitor-enter v0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 12
    :try_start_2
    sget-object v1, Lzxg;->b:Lzxg;

    .line 13
    .line 14
    const-string v2, "MlKitContext is already initialized"

    .line 15
    .line 16
    if-nez v1, :cond_1

    .line 17
    .line 18
    new-instance v1, Lzxg;

    .line 19
    .line 20
    invoke-direct {v1}, Ljava/lang/Object;-><init>()V

    .line 21
    .line 22
    .line 23
    sput-object v1, Lzxg;->b:Lzxg;

    .line 24
    .line 25
    invoke-virtual {p0}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 26
    .line 27
    .line 28
    move-result-object v2

    .line 29
    if-eqz v2, :cond_0

    .line 30
    .line 31
    move-object p0, v2

    .line 32
    :cond_0
    const-class v2, Lcom/google/mlkit/common/internal/MlKitComponentDiscoveryService;

    .line 33
    .line 34
    new-instance v3, Lzww;

    .line 35
    .line 36
    invoke-direct {v3, v2}, Lzww;-><init>(Ljava/lang/Object;)V

    .line 37
    .line 38
    .line 39
    invoke-static {p0, v3}, Lxku;->T(Ljava/lang/Object;Lzww;)Ljava/util/List;

    .line 40
    .line 41
    .line 42
    move-result-object v2

    .line 43
    new-instance v3, Ljava/util/ArrayList;

    .line 44
    .line 45
    invoke-direct {v3}, Ljava/util/ArrayList;-><init>()V

    .line 46
    .line 47
    .line 48
    new-instance v4, Ljava/util/ArrayList;

    .line 49
    .line 50
    invoke-direct {v4}, Ljava/util/ArrayList;-><init>()V

    .line 51
    .line 52
    .line 53
    sget-object v5, Lyro;->a:Lyro;

    .line 54
    .line 55
    invoke-interface {v3, v2}, Ljava/util/List;->addAll(Ljava/util/Collection;)Z

    .line 56
    .line 57
    .line 58
    const-class v2, Landroid/content/Context;

    .line 59
    .line 60
    const/4 v6, 0x0

    .line 61
    new-array v7, v6, [Ljava/lang/Class;

    .line 62
    .line 63
    new-instance v8, Lyrk;

    .line 64
    .line 65
    invoke-direct {v8, v2, v7}, Lyrk;-><init>(Ljava/lang/Class;[Ljava/lang/Class;)V

    .line 66
    .line 67
    .line 68
    new-instance v2, Lyrj;

    .line 69
    .line 70
    invoke-direct {v2, p0, v6}, Lyrj;-><init>(Ljava/lang/Object;I)V

    .line 71
    .line 72
    .line 73
    iput-object v2, v8, Lyrk;->d:Ljava/lang/Object;

    .line 74
    .line 75
    invoke-virtual {v8}, Lyrk;->a()Lyrl;

    .line 76
    .line 77
    .line 78
    move-result-object p0

    .line 79
    invoke-interface {v4, p0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 80
    .line 81
    .line 82
    const-class p0, Lzxg;

    .line 83
    .line 84
    new-array v2, v6, [Ljava/lang/Class;

    .line 85
    .line 86
    new-instance v7, Lyrk;

    .line 87
    .line 88
    invoke-direct {v7, p0, v2}, Lyrk;-><init>(Ljava/lang/Class;[Ljava/lang/Class;)V

    .line 89
    .line 90
    .line 91
    new-instance p0, Lyrj;

    .line 92
    .line 93
    invoke-direct {p0, v1, v6}, Lyrj;-><init>(Ljava/lang/Object;I)V

    .line 94
    .line 95
    .line 96
    iput-object p0, v7, Lyrk;->d:Ljava/lang/Object;

    .line 97
    .line 98
    invoke-virtual {v7}, Lyrk;->a()Lyrl;

    .line 99
    .line 100
    .line 101
    move-result-object p0

    .line 102
    invoke-interface {v4, p0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 103
    .line 104
    .line 105
    new-instance p0, Lyrs;

    .line 106
    .line 107
    invoke-direct {p0, v3, v4, v5}, Lyrs;-><init>(Ljava/lang/Iterable;Ljava/util/Collection;Lyro;)V

    .line 108
    .line 109
    .line 110
    iput-object p0, v1, Lzxg;->c:Lyrs;

    .line 111
    .line 112
    const/4 v1, 0x1

    .line 113
    invoke-virtual {p0, v1}, Lyrs;->g(Z)V

    .line 114
    .line 115
    .line 116
    monitor-exit v0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 117
    :try_start_3
    monitor-exit v0
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 118
    goto :goto_2

    .line 119
    :cond_1
    :try_start_4
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 120
    .line 121
    invoke-direct {p0, v2}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 122
    .line 123
    .line 124
    throw p0

    .line 125
    :goto_0
    monitor-exit v0
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_0

    .line 126
    :try_start_5
    throw p0

    .line 127
    :catchall_0
    move-exception p0

    .line 128
    goto :goto_0

    .line 129
    :goto_1
    monitor-exit v0
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_1

    .line 130
    :try_start_6
    throw p0

    .line 131
    :catchall_1
    move-exception p0

    .line 132
    goto :goto_1

    .line 133
    :cond_2
    :goto_2
    monitor-exit v0

    .line 134
    return-void

    .line 135
    :goto_3
    monitor-exit v0
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_2

    .line 136
    throw p0

    .line 137
    :catchall_2
    move-exception p0

    .line 138
    goto :goto_3
.end method


# virtual methods
.method public final a()Landroid/content/Context;
    .locals 1

    .line 1
    const-class v0, Landroid/content/Context;

    .line 2
    .line 3
    invoke-virtual {p0, v0}, Lzxg;->c(Ljava/lang/Class;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    check-cast p0, Landroid/content/Context;

    .line 8
    .line 9
    return-object p0
.end method

.method public final c(Ljava/lang/Class;)Ljava/lang/Object;
    .locals 2

    .line 1
    sget-object v0, Lzxg;->b:Lzxg;

    .line 2
    .line 3
    if-ne v0, p0, :cond_0

    .line 4
    .line 5
    const/4 v0, 0x1

    .line 6
    goto :goto_0

    .line 7
    :cond_0
    const/4 v0, 0x0

    .line 8
    :goto_0
    const-string v1, "MlKitContext has been deleted"

    .line 9
    .line 10
    invoke-static {v0, v1}, Llqe;->ar(ZLjava/lang/Object;)V

    .line 11
    .line 12
    .line 13
    iget-object v0, p0, Lzxg;->c:Lyrs;

    .line 14
    .line 15
    invoke-static {v0}, Llqe;->av(Ljava/lang/Object;)V

    .line 16
    .line 17
    .line 18
    iget-object p0, p0, Lzxg;->c:Lyrs;

    .line 19
    .line 20
    new-instance v0, Lysf;

    .line 21
    .line 22
    const-class v1, Lyse;

    .line 23
    .line 24
    invoke-direct {v0, v1, p1}, Lysf;-><init>(Ljava/lang/Class;Ljava/lang/Class;)V

    .line 25
    .line 26
    .line 27
    invoke-static {p0, v0}, Lxku;->U(Lyrm;Lysf;)Ljava/lang/Object;

    .line 28
    .line 29
    .line 30
    move-result-object p0

    .line 31
    return-object p0
.end method
