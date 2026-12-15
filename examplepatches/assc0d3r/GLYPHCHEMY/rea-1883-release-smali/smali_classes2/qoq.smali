.class public final Lqoq;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lwsj;


# static fields
.field static final a:Lomh;

.field static final b:Lomh;

.field private static final c:J

.field private static final d:Ljava/lang/Object;

.field private static e:Ladsw;

.field private static f:Lpmi;


# instance fields
.field private final g:Lqnq;

.field private final h:Ljava/util/concurrent/Executor;

.field private final i:Landroid/content/Context;

.field private j:Ladsw;


# direct methods
.method static constructor <clinit>()V
    .locals 3

    .line 1
    const-string v0, "http_client_shutdown_on_finish_input"

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    sput-object v0, Lqoq;->a:Lomh;

    .line 9
    .line 10
    const-string v0, "http_client_shutdown_on_finish_input_view"

    .line 11
    .line 12
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 13
    .line 14
    .line 15
    move-result-object v0

    .line 16
    sput-object v0, Lqoq;->b:Lomh;

    .line 17
    .line 18
    sget-object v0, Lnie;->f:Lnie;

    .line 19
    .line 20
    const-wide/16 v1, 0x2

    .line 21
    .line 22
    invoke-virtual {v0, v1, v2}, Lnie;->a(J)J

    .line 23
    .line 24
    .line 25
    move-result-wide v0

    .line 26
    sput-wide v0, Lqoq;->c:J

    .line 27
    .line 28
    new-instance v0, Ljava/lang/Object;

    .line 29
    .line 30
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 31
    .line 32
    .line 33
    sput-object v0, Lqoq;->d:Ljava/lang/Object;

    .line 34
    .line 35
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lqnq;)V
    .locals 1

    .line 1
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    iget-object v0, v0, Lnqa;->d:Lycf;

    .line 6
    .line 7
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 8
    .line 9
    .line 10
    iput-object p1, p0, Lqoq;->i:Landroid/content/Context;

    .line 11
    .line 12
    iput-object p2, p0, Lqoq;->g:Lqnq;

    .line 13
    .line 14
    iput-object v0, p0, Lqoq;->h:Ljava/util/concurrent/Executor;

    .line 15
    .line 16
    return-void
.end method

.method public static b()V
    .locals 7

    .line 1
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-virtual {v0}, Lj$/time/Instant;->toEpochMilli()J

    .line 6
    .line 7
    .line 8
    sget-object v0, Lqoq;->d:Ljava/lang/Object;

    .line 9
    .line 10
    monitor-enter v0

    .line 11
    const/4 v1, 0x0

    .line 12
    :try_start_0
    sput-object v1, Lqoq;->f:Lpmi;

    .line 13
    .line 14
    sget-object v2, Lqoq;->e:Ladsw;

    .line 15
    .line 16
    if-eqz v2, :cond_4

    .line 17
    .line 18
    iget-object v3, v2, Ladsw;->c:Ladsk;

    .line 19
    .line 20
    invoke-virtual {v3}, Ladsk;->b()Ljava/util/concurrent/ExecutorService;

    .line 21
    .line 22
    .line 23
    move-result-object v3

    .line 24
    invoke-interface {v3}, Ljava/util/concurrent/ExecutorService;->shutdown()V

    .line 25
    .line 26
    .line 27
    iget-object v3, v2, Ladsw;->C:Lzxb;

    .line 28
    .line 29
    iget-object v3, v3, Lzxb;->a:Ljava/lang/Object;

    .line 30
    .line 31
    move-object v4, v3

    .line 32
    check-cast v4, Laduy;

    .line 33
    .line 34
    iget-object v4, v4, Laduy;->d:Ljava/lang/Object;

    .line 35
    .line 36
    check-cast v4, Lj$/util/concurrent/ConcurrentLinkedQueue;

    .line 37
    .line 38
    invoke-virtual {v4}, Lj$/util/concurrent/ConcurrentLinkedQueue;->iterator()Ljava/util/Iterator;

    .line 39
    .line 40
    .line 41
    move-result-object v4

    .line 42
    const-string v5, "iterator(...)"

    .line 43
    .line 44
    invoke-static {v4, v5}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 45
    .line 46
    .line 47
    :goto_0
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    .line 48
    .line 49
    .line 50
    move-result v5

    .line 51
    if-eqz v5, :cond_2

    .line 52
    .line 53
    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 54
    .line 55
    .line 56
    move-result-object v5

    .line 57
    check-cast v5, Laduw;

    .line 58
    .line 59
    invoke-static {v5}, Lacyo;->c(Ljava/lang/Object;)V

    .line 60
    .line 61
    .line 62
    monitor-enter v5
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 63
    :try_start_1
    iget-object v6, v5, Laduw;->m:Ljava/util/List;

    .line 64
    .line 65
    invoke-interface {v6}, Ljava/util/List;->isEmpty()Z

    .line 66
    .line 67
    .line 68
    move-result v6

    .line 69
    if-eqz v6, :cond_0

    .line 70
    .line 71
    invoke-interface {v4}, Ljava/util/Iterator;->remove()V

    .line 72
    .line 73
    .line 74
    invoke-virtual {v5}, Laduw;->i()V

    .line 75
    .line 76
    .line 77
    iget-object v6, v5, Laduw;->c:Ljava/net/Socket;
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 78
    .line 79
    goto :goto_1

    .line 80
    :cond_0
    move-object v6, v1

    .line 81
    :goto_1
    :try_start_2
    monitor-exit v5

    .line 82
    if-eqz v6, :cond_1

    .line 83
    .line 84
    invoke-static {v6}, Ladtq;->i(Ljava/net/Socket;)V

    .line 85
    .line 86
    .line 87
    const-string v6, "connection"

    .line 88
    .line 89
    invoke-static {v5, v6}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 90
    .line 91
    .line 92
    :cond_1
    goto :goto_0

    .line 93
    :catchall_0
    move-exception v1

    .line 94
    monitor-exit v5

    .line 95
    throw v1

    .line 96
    :cond_2
    move-object v4, v3

    .line 97
    check-cast v4, Laduy;

    .line 98
    .line 99
    iget-object v4, v4, Laduy;->d:Ljava/lang/Object;

    .line 100
    .line 101
    check-cast v4, Lj$/util/concurrent/ConcurrentLinkedQueue;

    .line 102
    .line 103
    invoke-virtual {v4}, Lj$/util/concurrent/ConcurrentLinkedQueue;->isEmpty()Z

    .line 104
    .line 105
    .line 106
    move-result v4

    .line 107
    if-eqz v4, :cond_3

    .line 108
    .line 109
    check-cast v3, Laduy;

    .line 110
    .line 111
    iget-object v3, v3, Laduy;->c:Ljava/lang/Object;

    .line 112
    .line 113
    check-cast v3, Ladue;

    .line 114
    .line 115
    invoke-virtual {v3}, Ladue;->a()V

    .line 116
    .line 117
    .line 118
    :cond_3
    iget-object v2, v2, Ladsw;->j:Ladrx;

    .line 119
    .line 120
    invoke-static {v2}, Lnia;->a(Ljava/lang/AutoCloseable;)V

    .line 121
    .line 122
    .line 123
    sput-object v1, Lqoq;->e:Ladsw;

    .line 124
    .line 125
    :cond_4
    monitor-exit v0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 126
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 127
    .line 128
    .line 129
    move-result-object v0

    .line 130
    invoke-virtual {v0}, Lj$/time/Instant;->toEpochMilli()J

    .line 131
    .line 132
    .line 133
    return-void

    .line 134
    :goto_2
    :try_start_3
    monitor-exit v0
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 135
    throw v1

    .line 136
    :catchall_1
    move-exception v1

    .line 137
    goto :goto_2
.end method

.method private final c()Ladsw;
    .locals 6

    .line 1
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-virtual {v0}, Lj$/time/Instant;->toEpochMilli()J

    .line 6
    .line 7
    .line 8
    sget-object v0, Lqoq;->d:Ljava/lang/Object;

    .line 9
    .line 10
    monitor-enter v0

    .line 11
    :try_start_0
    sget-object v1, Lqoq;->e:Ladsw;

    .line 12
    .line 13
    if-nez v1, :cond_2

    .line 14
    .line 15
    new-instance v1, Ladsv;

    .line 16
    .line 17
    invoke-direct {v1}, Ladsv;-><init>()V

    .line 18
    .line 19
    .line 20
    new-instance v2, Ljava/io/File;

    .line 21
    .line 22
    iget-object v3, p0, Lqoq;->i:Landroid/content/Context;

    .line 23
    .line 24
    invoke-virtual {v3}, Landroid/content/Context;->getCacheDir()Ljava/io/File;

    .line 25
    .line 26
    .line 27
    move-result-object v3

    .line 28
    const-string v4, "okhttp3_cache"

    .line 29
    .line 30
    invoke-direct {v2, v3, v4}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 31
    .line 32
    .line 33
    new-instance v3, Ladrx;

    .line 34
    .line 35
    sget-wide v4, Lqoq;->c:J

    .line 36
    .line 37
    invoke-direct {v3, v2, v4, v5}, Ladrx;-><init>(Ljava/io/File;J)V

    .line 38
    .line 39
    .line 40
    iput-object v3, v1, Ladsv;->h:Ladrx;

    .line 41
    .line 42
    new-instance v2, Ladsk;

    .line 43
    .line 44
    invoke-direct {v2}, Ladsk;-><init>()V

    .line 45
    .line 46
    .line 47
    invoke-virtual {v2}, Ladsk;->a()I

    .line 48
    .line 49
    .line 50
    move-result v3

    .line 51
    if-lez v3, :cond_1

    .line 52
    .line 53
    monitor-enter v2
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 54
    :try_start_1
    iput v3, v2, Ladsk;->a:I
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 55
    .line 56
    :try_start_2
    monitor-exit v2

    .line 57
    const/4 v3, 0x0

    .line 58
    invoke-virtual {v2, v3, v3, v3}, Ladsk;->c(Ladus;Laduv;Ladus;)V

    .line 59
    .line 60
    .line 61
    iput-object v2, v1, Ladsv;->a:Ladsk;

    .line 62
    .line 63
    const/4 v2, 0x1

    .line 64
    iput-boolean v2, v1, Ladsv;->f:Z

    .line 65
    .line 66
    invoke-virtual {v1}, Ladsv;->c()V

    .line 67
    .line 68
    .line 69
    new-instance v2, Lqop;

    .line 70
    .line 71
    invoke-static {}, Ljavax/net/SocketFactory;->getDefault()Ljavax/net/SocketFactory;

    .line 72
    .line 73
    .line 74
    move-result-object v4

    .line 75
    invoke-direct {v2, v4}, Lqop;-><init>(Ljavax/net/SocketFactory;)V

    .line 76
    .line 77
    .line 78
    iget-object v4, v1, Ladsv;->m:Ljavax/net/SocketFactory;

    .line 79
    .line 80
    invoke-static {v2, v4}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 81
    .line 82
    .line 83
    move-result v4

    .line 84
    if-nez v4, :cond_0

    .line 85
    .line 86
    iput-object v3, v1, Ladsv;->z:Lzxb;

    .line 87
    .line 88
    :cond_0
    iput-object v2, v1, Ladsv;->m:Ljavax/net/SocketFactory;

    .line 89
    .line 90
    new-instance v2, Ladsw;

    .line 91
    .line 92
    invoke-direct {v2, v1}, Ladsw;-><init>(Ladsv;)V

    .line 93
    .line 94
    .line 95
    sput-object v2, Lqoq;->e:Ladsw;

    .line 96
    .line 97
    new-instance v1, Lqoo;

    .line 98
    .line 99
    invoke-direct {v1, p0}, Lqoo;-><init>(Lqoq;)V

    .line 100
    .line 101
    .line 102
    iget-object p0, p0, Lqoq;->h:Ljava/util/concurrent/Executor;

    .line 103
    .line 104
    invoke-virtual {v1, p0}, Lpmi;->e(Ljava/util/concurrent/Executor;)V

    .line 105
    .line 106
    .line 107
    sput-object v1, Lqoq;->f:Lpmi;

    .line 108
    .line 109
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 110
    .line 111
    .line 112
    move-result-object p0

    .line 113
    invoke-virtual {p0}, Lj$/time/Instant;->toEpochMilli()J

    .line 114
    .line 115
    .line 116
    move-object v1, v2

    .line 117
    goto :goto_0

    .line 118
    :catchall_0
    move-exception p0

    .line 119
    monitor-exit v2

    .line 120
    throw p0

    .line 121
    :cond_1
    const-string p0, "max < 1: "

    .line 122
    .line 123
    const/4 v1, 0x0

    .line 124
    invoke-static {v1, p0}, La;->cd(ILjava/lang/String;)Ljava/lang/String;

    .line 125
    .line 126
    .line 127
    move-result-object p0

    .line 128
    new-instance v1, Ljava/lang/IllegalArgumentException;

    .line 129
    .line 130
    invoke-direct {v1, p0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 131
    .line 132
    .line 133
    throw v1

    .line 134
    :cond_2
    :goto_0
    monitor-exit v0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 135
    new-instance p0, Ladsv;

    .line 136
    .line 137
    invoke-direct {p0, v1}, Ladsv;-><init>(Ladsw;)V

    .line 138
    .line 139
    .line 140
    new-instance v0, Ladsw;

    .line 141
    .line 142
    invoke-direct {v0, p0}, Ladsw;-><init>(Ladsv;)V

    .line 143
    .line 144
    .line 145
    return-object v0

    .line 146
    :goto_1
    :try_start_3
    monitor-exit v0
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 147
    throw p0

    .line 148
    :catchall_1
    move-exception p0

    .line 149
    goto :goto_1
.end method


# virtual methods
.method public final a()Ladsw;
    .locals 3

    .line 1
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-virtual {v0}, Lj$/time/Instant;->toEpochMilli()J

    .line 6
    .line 7
    .line 8
    sget-object v0, Lqoq;->d:Ljava/lang/Object;

    .line 9
    .line 10
    monitor-enter v0

    .line 11
    :try_start_0
    iget-object v1, p0, Lqoq;->j:Ladsw;

    .line 12
    .line 13
    if-nez v1, :cond_0

    .line 14
    .line 15
    invoke-direct {p0}, Lqoq;->c()Ladsw;

    .line 16
    .line 17
    .line 18
    move-result-object v1

    .line 19
    iput-object v1, p0, Lqoq;->j:Ladsw;

    .line 20
    .line 21
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 22
    .line 23
    .line 24
    move-result-object v1

    .line 25
    invoke-virtual {v1}, Lj$/time/Instant;->toEpochMilli()J

    .line 26
    .line 27
    .line 28
    goto :goto_0

    .line 29
    :cond_0
    iget-object v2, v1, Ladsw;->j:Ladrx;

    .line 30
    .line 31
    if-eqz v2, :cond_3

    .line 32
    .line 33
    iget-object v2, v2, Ladrx;->a:Ladua;

    .line 34
    .line 35
    invoke-virtual {v2}, Ladua;->g()Z

    .line 36
    .line 37
    .line 38
    move-result v2

    .line 39
    if-nez v2, :cond_1

    .line 40
    .line 41
    iget-object v1, v1, Ladsw;->c:Ladsk;

    .line 42
    .line 43
    invoke-virtual {v1}, Ladsk;->b()Ljava/util/concurrent/ExecutorService;

    .line 44
    .line 45
    .line 46
    move-result-object v1

    .line 47
    invoke-interface {v1}, Ljava/util/concurrent/ExecutorService;->isShutdown()Z

    .line 48
    .line 49
    .line 50
    move-result v1

    .line 51
    if-eqz v1, :cond_2

    .line 52
    .line 53
    :cond_1
    invoke-direct {p0}, Lqoq;->c()Ladsw;

    .line 54
    .line 55
    .line 56
    move-result-object v1

    .line 57
    iput-object v1, p0, Lqoq;->j:Ladsw;

    .line 58
    .line 59
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 60
    .line 61
    .line 62
    move-result-object v1

    .line 63
    invoke-virtual {v1}, Lj$/time/Instant;->toEpochMilli()J

    .line 64
    .line 65
    .line 66
    :cond_2
    :goto_0
    iget-object p0, p0, Lqoq;->j:Ladsw;

    .line 67
    .line 68
    monitor-exit v0

    .line 69
    return-object p0

    .line 70
    :cond_3
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 71
    .line 72
    const-string v1, "Client must have a cache"

    .line 73
    .line 74
    invoke-direct {p0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 75
    .line 76
    .line 77
    throw p0

    .line 78
    :goto_1
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 79
    throw p0

    .line 80
    :catchall_0
    move-exception p0

    .line 81
    goto :goto_1
.end method

.method public final bridge synthetic get()Ljava/lang/Object;
    .locals 0

    .line 1
    invoke-virtual {p0}, Lqoq;->a()Ladsw;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method
