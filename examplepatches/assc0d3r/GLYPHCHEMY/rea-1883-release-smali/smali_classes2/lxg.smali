.class public final Llxg;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field private static d:Llxg;


# instance fields
.field public final a:Ljava/lang/Object;

.field public final b:Ljava/lang/Object;

.field public final c:Ljava/lang/Object;


# direct methods
.method private constructor <init>()V
    .locals 3

    .line 50
    new-instance v0, Lixn;

    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    new-instance v1, Ljava/util/EnumMap;

    const-class v2, Lixk;

    invoke-direct {v1, v2}, Ljava/util/EnumMap;-><init>(Ljava/lang/Class;)V

    iput-object v1, p0, Llxg;->a:Ljava/lang/Object;

    new-instance v1, Lwxl;

    .line 51
    invoke-direct {v1, v2}, Lwxl;-><init>(Ljava/lang/Class;)V

    iput-object v1, p0, Llxg;->b:Ljava/lang/Object;

    iput-object v0, p0, Llxg;->c:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Landroid/content/Context;)V
    .locals 4

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Lepn;

    .line 5
    .line 6
    const/16 v1, 0xa

    .line 7
    .line 8
    invoke-direct {v0, v1}, Lepn;-><init>(I)V

    .line 9
    .line 10
    .line 11
    invoke-static {v0}, Lwcs;->bc(Lwsj;)Lwsj;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    iput-object v0, p0, Llxg;->c:Ljava/lang/Object;

    .line 16
    .line 17
    new-instance v0, Ljava/util/concurrent/atomic/AtomicLong;

    .line 18
    .line 19
    const-wide/16 v1, -0x1

    .line 20
    .line 21
    invoke-direct {v0, v1, v2}, Ljava/util/concurrent/atomic/AtomicLong;-><init>(J)V

    .line 22
    .line 23
    .line 24
    iput-object v0, p0, Llxg;->b:Ljava/lang/Object;

    .line 25
    .line 26
    new-instance v0, Llof;

    .line 27
    .line 28
    const-string v1, "auth:gau"

    .line 29
    .line 30
    invoke-direct {v0, v1}, Llof;-><init>(Ljava/lang/String;)V

    .line 31
    .line 32
    .line 33
    new-instance v1, Lhnm;

    .line 34
    .line 35
    const/4 v2, 0x2

    .line 36
    const/4 v3, 0x0

    .line 37
    invoke-direct {v1, p1, v0, v2, v3}, Lhnm;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 38
    .line 39
    .line 40
    invoke-static {v1}, Lwcs;->bc(Lwsj;)Lwsj;

    .line 41
    .line 42
    .line 43
    move-result-object p1

    .line 44
    iput-object p1, p0, Llxg;->a:Ljava/lang/Object;

    .line 45
    .line 46
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;)V
    .locals 0

    .line 49
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Llxg;->b:Ljava/lang/Object;

    iput-object p2, p0, Llxg;->a:Ljava/lang/Object;

    const p1, 0x7f0b05da

    invoke-virtual {p2, p1}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->findViewById(I)Landroid/view/View;

    move-result-object p1

    check-cast p1, Lcom/google/android/apps/inputmethod/libs/expression/header/ShortHeaderView;

    iput-object p1, p0, Llxg;->c:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Ljava/lang/Class;Ljava/lang/Class;Leen;)V
    .locals 0

    .line 53
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Llxg;->c:Ljava/lang/Object;

    iput-object p2, p0, Llxg;->a:Ljava/lang/Object;

    iput-object p3, p0, Llxg;->b:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V
    .locals 0

    .line 47
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Llxg;->c:Ljava/lang/Object;

    iput-object p2, p0, Llxg;->b:Ljava/lang/Object;

    iput-object p3, p0, Llxg;->a:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Llch;Llcs;Llct;)V
    .locals 0

    .line 52
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    invoke-virtual {p1}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    iput-object p1, p0, Llxg;->c:Ljava/lang/Object;

    iput-object p2, p0, Llxg;->b:Ljava/lang/Object;

    iput-object p3, p0, Llxg;->a:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Llwo;Lycb;Llug;)V
    .locals 0

    .line 48
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Llxg;->a:Ljava/lang/Object;

    iput-object p2, p0, Llxg;->b:Ljava/lang/Object;

    iput-object p3, p0, Llxg;->c:Ljava/lang/Object;

    return-void
.end method

.method public static declared-synchronized d()Llxg;
    .locals 2

    .line 1
    const-class v0, Llxg;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    sget-object v1, Llxg;->d:Llxg;

    .line 5
    .line 6
    if-nez v1, :cond_0

    .line 7
    .line 8
    new-instance v1, Llxg;

    .line 9
    .line 10
    invoke-direct {v1}, Llxg;-><init>()V

    .line 11
    .line 12
    .line 13
    sput-object v1, Llxg;->d:Llxg;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 14
    .line 15
    :cond_0
    monitor-exit v0

    .line 16
    return-object v1

    .line 17
    :goto_0
    :try_start_1
    monitor-exit v0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 18
    throw v1

    .line 19
    :catchall_0
    move-exception v1

    .line 20
    goto :goto_0
.end method


# virtual methods
.method public final declared-synchronized a(IJJJ)V
    .locals 19

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    monitor-enter p0

    .line 4
    :try_start_0
    iget-object v0, v1, Llxg;->c:Ljava/lang/Object;

    .line 5
    .line 6
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 7
    .line 8
    .line 9
    move-result-wide v2

    .line 10
    invoke-interface {v0}, Lwsj;->get()Ljava/lang/Object;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    check-cast v0, Ljava/lang/Double;

    .line 15
    .line 16
    invoke-virtual {v0}, Ljava/lang/Double;->doubleValue()D

    .line 17
    .line 18
    .line 19
    move-result-wide v4

    .line 20
    new-instance v0, Ljava/util/Random;

    .line 21
    .line 22
    invoke-direct {v0}, Ljava/util/Random;-><init>()V

    .line 23
    .line 24
    .line 25
    invoke-virtual {v0}, Ljava/util/Random;->nextFloat()F

    .line 26
    .line 27
    .line 28
    move-result v0

    .line 29
    float-to-double v6, v0

    .line 30
    cmpl-double v0, v6, v4

    .line 31
    .line 32
    if-gtz v0, :cond_1

    .line 33
    .line 34
    iget-object v0, v1, Llxg;->b:Ljava/lang/Object;

    .line 35
    .line 36
    move-object v4, v0

    .line 37
    check-cast v4, Ljava/util/concurrent/atomic/AtomicLong;

    .line 38
    .line 39
    invoke-virtual {v4}, Ljava/util/concurrent/atomic/AtomicLong;->get()J

    .line 40
    .line 41
    .line 42
    move-result-wide v4

    .line 43
    const-wide/16 v6, -0x1

    .line 44
    .line 45
    cmp-long v4, v4, v6

    .line 46
    .line 47
    if-eqz v4, :cond_0

    .line 48
    .line 49
    check-cast v0, Ljava/util/concurrent/atomic/AtomicLong;

    .line 50
    .line 51
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicLong;->get()J

    .line 52
    .line 53
    .line 54
    move-result-wide v4

    .line 55
    sub-long v4, v2, v4

    .line 56
    .line 57
    sget-object v0, Ljava/util/concurrent/TimeUnit;->MINUTES:Ljava/util/concurrent/TimeUnit;

    .line 58
    .line 59
    const-wide/32 v6, 0x1b7740

    .line 60
    .line 61
    .line 62
    cmp-long v0, v4, v6

    .line 63
    .line 64
    if-lez v0, :cond_1

    .line 65
    .line 66
    :cond_0
    iget-object v0, v1, Llxg;->a:Ljava/lang/Object;

    .line 67
    .line 68
    invoke-interface {v0}, Lwsj;->get()Ljava/lang/Object;

    .line 69
    .line 70
    .line 71
    move-result-object v0

    .line 72
    check-cast v0, Lloe;

    .line 73
    .line 74
    new-instance v4, Llod;

    .line 75
    .line 76
    const/4 v5, 0x1

    .line 77
    new-array v6, v5, [Llnu;

    .line 78
    .line 79
    new-instance v7, Llnu;

    .line 80
    .line 81
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 82
    .line 83
    .line 84
    move-result-wide v8

    .line 85
    sub-long v8, v8, p6

    .line 86
    .line 87
    long-to-int v8, v8

    .line 88
    move/from16 v18, v8

    .line 89
    .line 90
    const/16 v8, 0x6ad

    .line 91
    .line 92
    const/4 v10, 0x0

    .line 93
    const/4 v15, 0x0

    .line 94
    const/16 v16, 0x0

    .line 95
    .line 96
    const/16 v17, 0x0

    .line 97
    .line 98
    move/from16 v9, p1

    .line 99
    .line 100
    move-wide/from16 v11, p2

    .line 101
    .line 102
    move-wide/from16 v13, p4

    .line 103
    .line 104
    invoke-direct/range {v7 .. v18}, Llnu;-><init>(IIIJJLjava/lang/String;Ljava/lang/String;II)V

    .line 105
    .line 106
    .line 107
    const/4 v8, 0x0

    .line 108
    aput-object v7, v6, v8

    .line 109
    .line 110
    invoke-static {v6}, Ljava/util/Arrays;->asList([Ljava/lang/Object;)Ljava/util/List;

    .line 111
    .line 112
    .line 113
    move-result-object v6

    .line 114
    invoke-direct {v4, v8, v6}, Llod;-><init>(ILjava/util/List;)V

    .line 115
    .line 116
    .line 117
    invoke-interface {v0, v4}, Lloe;->a(Llod;)Lmgt;

    .line 118
    .line 119
    .line 120
    move-result-object v0

    .line 121
    new-instance v4, Lmiq;

    .line 122
    .line 123
    invoke-direct {v4, v1, v2, v3, v5}, Lmiq;-><init>(Ljava/lang/Object;JI)V

    .line 124
    .line 125
    .line 126
    invoke-virtual {v0, v4}, Lmgt;->m(Lmgo;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 127
    .line 128
    .line 129
    monitor-exit p0

    .line 130
    goto :goto_0

    .line 131
    :cond_1
    monitor-exit p0

    .line 132
    :goto_0
    return-void

    .line 133
    :goto_1
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 134
    throw v0

    .line 135
    :catchall_0
    move-exception v0

    .line 136
    goto :goto_1
.end method

.method public final b(Ljava/lang/Throwable;)V
    .locals 2

    .line 1
    const-class v0, Llcs;

    .line 2
    .line 3
    new-instance v1, Landroid/os/Bundle;

    .line 4
    .line 5
    invoke-virtual {v0}, Ljava/lang/Class;->getClassLoader()Ljava/lang/ClassLoader;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    invoke-direct {v1, v0}, Landroid/os/Bundle;-><init>(Ljava/lang/ClassLoader;)V

    .line 10
    .line 11
    .line 12
    const-string v0, "throwable"

    .line 13
    .line 14
    invoke-virtual {v1, v0, p1}, Landroid/os/Bundle;->putSerializable(Ljava/lang/String;Ljava/io/Serializable;)V

    .line 15
    .line 16
    .line 17
    :try_start_0
    new-instance p1, Llcv;

    .line 18
    .line 19
    iget-object p0, p0, Llxg;->c:Ljava/lang/Object;

    .line 20
    .line 21
    invoke-direct {p1, p0}, Llcv;-><init>(Llch;)V

    .line 22
    .line 23
    .line 24
    invoke-virtual {p1, v1}, Llcr;->makeBundleCall(Landroid/os/Bundle;)Landroid/os/Bundle;
    :try_end_0
    .catch Llcp; {:try_start_0 .. :try_end_0} :catch_0

    .line 25
    .line 26
    .line 27
    goto :goto_0

    .line 28
    :catch_0
    const-string p0, "FutureResult"

    .line 29
    .line 30
    const-string p1, "Connection was dropped before response"

    .line 31
    .line 32
    invoke-static {p0, p1}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 33
    .line 34
    .line 35
    :goto_0
    return-void
.end method

.method public final c(Landroid/content/Context;Lixk;)Lixr;
    .locals 8

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    sget-object v0, Lixk;->d:Lixk;

    .line 3
    .line 4
    const/4 v1, 0x0

    .line 5
    if-ne p2, v0, :cond_0

    .line 6
    .line 7
    monitor-exit p0

    .line 8
    goto :goto_1

    .line 9
    :cond_0
    iget-object v0, p0, Llxg;->a:Ljava/lang/Object;

    .line 10
    .line 11
    invoke-interface {v0, p2}, Ljava/util/Map;->containsKey(Ljava/lang/Object;)Z

    .line 12
    .line 13
    .line 14
    move-result v2

    .line 15
    const/4 v3, 0x1

    .line 16
    if-nez v2, :cond_4

    .line 17
    .line 18
    const-string v2, "DataTrackerFactory.java"

    .line 19
    .line 20
    invoke-virtual {p2}, Lixk;->ordinal()I

    .line 21
    .line 22
    .line 23
    move-result v4

    .line 24
    if-eqz v4, :cond_3

    .line 25
    .line 26
    if-eq v4, v3, :cond_2

    .line 27
    .line 28
    const/4 v5, 0x2

    .line 29
    if-eq v4, v5, :cond_1

    .line 30
    .line 31
    sget-object v4, Lixn;->a:Lxhg;

    .line 32
    .line 33
    invoke-virtual {v4}, Lxgw;->d()Lxhu;

    .line 34
    .line 35
    .line 36
    move-result-object v4

    .line 37
    check-cast v4, Lxhd;

    .line 38
    .line 39
    const-string v5, "com/google/android/apps/inputmethod/libs/personalizationfilter/dataretriever/DataTrackerFactory"

    .line 40
    .line 41
    const-string v6, "createTracker"

    .line 42
    .line 43
    const/16 v7, 0x19

    .line 44
    .line 45
    invoke-interface {v4, v5, v6, v7, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 46
    .line 47
    .line 48
    move-result-object v2

    .line 49
    check-cast v2, Lxhd;

    .line 50
    .line 51
    const-string v4, "Failed to create data tracker for: %s"

    .line 52
    .line 53
    invoke-interface {v2, v4, p2}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 54
    .line 55
    .line 56
    goto :goto_0

    .line 57
    :cond_1
    new-instance v1, Lixt;

    .line 58
    .line 59
    invoke-direct {v1}, Lixt;-><init>()V

    .line 60
    .line 61
    .line 62
    goto :goto_0

    .line 63
    :cond_2
    new-instance v1, Lixq;

    .line 64
    .line 65
    invoke-direct {v1}, Lixq;-><init>()V

    .line 66
    .line 67
    .line 68
    goto :goto_0

    .line 69
    :cond_3
    new-instance v1, Lixm;

    .line 70
    .line 71
    invoke-direct {v1}, Lixm;-><init>()V

    .line 72
    .line 73
    .line 74
    :goto_0
    if-eqz v1, :cond_4

    .line 75
    .line 76
    invoke-interface {v1, p1}, Lixo;->b(Landroid/content/Context;)V

    .line 77
    .line 78
    .line 79
    invoke-interface {v0, p2, v1}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 80
    .line 81
    .line 82
    :cond_4
    iget-object p1, p0, Llxg;->b:Ljava/lang/Object;

    .line 83
    .line 84
    check-cast p1, Lwvt;

    .line 85
    .line 86
    invoke-virtual {p1, p2, v3}, Lwvt;->f(Ljava/lang/Object;I)V

    .line 87
    .line 88
    .line 89
    new-instance v1, Lixr;

    .line 90
    .line 91
    invoke-direct {v1, p0, p2}, Lixr;-><init>(Llxg;Lixk;)V

    .line 92
    .line 93
    .line 94
    monitor-exit p0

    .line 95
    :goto_1
    return-object v1

    .line 96
    :goto_2
    monitor-exit p0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 97
    throw p1

    .line 98
    :catchall_0
    move-exception p1

    .line 99
    goto :goto_2
.end method

.method public final e()Lorm;
    .locals 2

    .line 1
    new-instance v0, Ldef;

    .line 2
    .line 3
    const/16 v1, 0xb

    .line 4
    .line 5
    invoke-direct {v0, p0, v1}, Ldef;-><init>(Ljava/lang/Object;I)V

    .line 6
    .line 7
    .line 8
    iget-object p0, p0, Llxg;->a:Ljava/lang/Object;

    .line 9
    .line 10
    invoke-static {v0, p0}, Lorm;->n(Ljava/util/concurrent/Callable;Ljava/util/concurrent/Executor;)Lorm;

    .line 11
    .line 12
    .line 13
    move-result-object p0

    .line 14
    return-object p0
.end method

.method public final f()Lorn;
    .locals 2

    .line 1
    invoke-static {}, Lhbp;->a()Lccz;

    .line 2
    .line 3
    .line 4
    invoke-static {}, Lrpc;->l()Lrpb;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    invoke-virtual {v0}, Lrpb;->a()Lrpc;

    .line 9
    .line 10
    .line 11
    move-result-object v0

    .line 12
    iget-object p0, p0, Llxg;->c:Ljava/lang/Object;

    .line 13
    .line 14
    check-cast p0, Lrpv;

    .line 15
    .line 16
    invoke-virtual {p0, v0}, Lrpv;->e(Lrpm;)Lorn;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    new-instance v0, Lgaz;

    .line 21
    .line 22
    const/16 v1, 0xd

    .line 23
    .line 24
    invoke-direct {v0, v1}, Lgaz;-><init>(I)V

    .line 25
    .line 26
    .line 27
    sget-object v1, Lyav;->a:Lyav;

    .line 28
    .line 29
    invoke-static {p0, v0, v1}, Lpjh;->C(Lorn;Lwqz;Ljava/util/concurrent/Executor;)Lorn;

    .line 30
    .line 31
    .line 32
    move-result-object p0

    .line 33
    return-object p0
.end method

.method public final g(Lgnf;)Lorn;
    .locals 2

    .line 1
    invoke-static {}, Lhbp;->a()Lccz;

    .line 2
    .line 3
    .line 4
    sget v0, Lrpf;->m:I

    .line 5
    .line 6
    new-instance v0, Lror;

    .line 7
    .line 8
    invoke-direct {v0}, Lror;-><init>()V

    .line 9
    .line 10
    .line 11
    invoke-static {}, Lccz;->N()Ljava/lang/String;

    .line 12
    .line 13
    .line 14
    move-result-object v1

    .line 15
    if-eqz v1, :cond_4

    .line 16
    .line 17
    iput-object v1, v0, Lror;->a:Ljava/lang/String;

    .line 18
    .line 19
    const-string v1, "gboard"

    .line 20
    .line 21
    iput-object v1, v0, Lror;->b:Ljava/lang/String;

    .line 22
    .line 23
    sget-object v1, Lrpd;->d:Lomh;

    .line 24
    .line 25
    invoke-interface {v1}, Lomh;->g()Ljava/lang/Object;

    .line 26
    .line 27
    .line 28
    move-result-object v1

    .line 29
    check-cast v1, Ljava/lang/String;

    .line 30
    .line 31
    if-eqz v1, :cond_3

    .line 32
    .line 33
    iput-object v1, v0, Lror;->c:Ljava/lang/String;

    .line 34
    .line 35
    sget-object v1, Lrpd;->a:Lomh;

    .line 36
    .line 37
    invoke-interface {v1}, Lomh;->g()Ljava/lang/Object;

    .line 38
    .line 39
    .line 40
    move-result-object v1

    .line 41
    check-cast v1, Ljava/lang/String;

    .line 42
    .line 43
    if-eqz v1, :cond_2

    .line 44
    .line 45
    iput-object v1, v0, Lror;->g:Ljava/lang/String;

    .line 46
    .line 47
    sget-object v1, Lqnt;->d:Lqnt;

    .line 48
    .line 49
    iput-object v1, v0, Lror;->h:Lqnt;

    .line 50
    .line 51
    iget-object v1, p1, Lgnf;->a:Ljava/lang/String;

    .line 52
    .line 53
    iput-object v1, v0, Lror;->d:Ljava/lang/String;

    .line 54
    .line 55
    iget-object v1, p1, Lgnf;->b:Lwrk;

    .line 56
    .line 57
    if-eqz v1, :cond_1

    .line 58
    .line 59
    iput-object v1, v0, Lror;->e:Lwrk;

    .line 60
    .line 61
    iget-object v1, p1, Lgnf;->c:Lwrk;

    .line 62
    .line 63
    if-eqz v1, :cond_0

    .line 64
    .line 65
    iget-object p0, p0, Llxg;->c:Ljava/lang/Object;

    .line 66
    .line 67
    iput-object v1, v0, Lror;->f:Lwrk;

    .line 68
    .line 69
    iget-object p1, p1, Lgnf;->d:Lqnt;

    .line 70
    .line 71
    iput-object p1, v0, Lror;->h:Lqnt;

    .line 72
    .line 73
    invoke-virtual {v0}, Lrpe;->a()Lrpf;

    .line 74
    .line 75
    .line 76
    move-result-object p1

    .line 77
    check-cast p0, Lrpv;

    .line 78
    .line 79
    invoke-virtual {p0, p1}, Lrpv;->e(Lrpm;)Lorn;

    .line 80
    .line 81
    .line 82
    move-result-object p0

    .line 83
    new-instance p1, Lgaz;

    .line 84
    .line 85
    const/16 v0, 0xd

    .line 86
    .line 87
    invoke-direct {p1, v0}, Lgaz;-><init>(I)V

    .line 88
    .line 89
    .line 90
    sget-object v0, Lyav;->a:Lyav;

    .line 91
    .line 92
    invoke-static {p0, p1, v0}, Lpjh;->C(Lorn;Lwqz;Ljava/util/concurrent/Executor;)Lorn;

    .line 93
    .line 94
    .line 95
    move-result-object p0

    .line 96
    return-object p0

    .line 97
    :cond_0
    new-instance p0, Ljava/lang/NullPointerException;

    .line 98
    .line 99
    const-string p1, "Null limit"

    .line 100
    .line 101
    invoke-direct {p0, p1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 102
    .line 103
    .line 104
    throw p0

    .line 105
    :cond_1
    new-instance p0, Ljava/lang/NullPointerException;

    .line 106
    .line 107
    const-string p1, "Null component"

    .line 108
    .line 109
    invoke-direct {p0, p1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 110
    .line 111
    .line 112
    throw p0

    .line 113
    :cond_2
    new-instance p0, Ljava/lang/NullPointerException;

    .line 114
    .line 115
    const-string p1, "Null contentFilterLevel"

    .line 116
    .line 117
    invoke-direct {p0, p1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 118
    .line 119
    .line 120
    throw p0

    .line 121
    :cond_3
    new-instance p0, Ljava/lang/NullPointerException;

    .line 122
    .line 123
    const-string p1, "Null baseUrl"

    .line 124
    .line 125
    invoke-direct {p0, p1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 126
    .line 127
    .line 128
    throw p0

    .line 129
    :cond_4
    new-instance p0, Ljava/lang/NullPointerException;

    .line 130
    .line 131
    const-string p1, "Null apiKey"

    .line 132
    .line 133
    invoke-direct {p0, p1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 134
    .line 135
    .line 136
    throw p0
.end method

.method public final h(Ljava/lang/Class;Ljava/lang/Class;)Z
    .locals 1

    .line 1
    iget-object v0, p0, Llxg;->c:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast v0, Ljava/lang/Class;

    .line 4
    .line 5
    invoke-virtual {v0, p1}, Ljava/lang/Class;->isAssignableFrom(Ljava/lang/Class;)Z

    .line 6
    .line 7
    .line 8
    move-result p1

    .line 9
    if-eqz p1, :cond_0

    .line 10
    .line 11
    iget-object p0, p0, Llxg;->a:Ljava/lang/Object;

    .line 12
    .line 13
    check-cast p0, Ljava/lang/Class;

    .line 14
    .line 15
    invoke-virtual {p2, p0}, Ljava/lang/Class;->isAssignableFrom(Ljava/lang/Class;)Z

    .line 16
    .line 17
    .line 18
    move-result p0

    .line 19
    if-eqz p0, :cond_0

    .line 20
    .line 21
    const/4 p0, 0x1

    .line 22
    goto :goto_0

    .line 23
    :cond_0
    const/4 p0, 0x0

    .line 24
    :goto_0
    return p0
.end method
