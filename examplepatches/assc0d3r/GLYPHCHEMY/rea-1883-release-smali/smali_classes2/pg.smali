.class public final Lpg;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Laqb;


# virtual methods
.method public final a(Landroid/content/Context;Laqp;Laku;JLalb;Lavp;)Lpe;
    .locals 10

    .line 1
    const-string p0, "context"

    .line 2
    .line 3
    invoke-static {p1, p0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string p0, "streamSpecsCalculator"

    .line 7
    .line 8
    move-object/from16 v6, p7

    .line 9
    .line 10
    invoke-static {v6, p0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 11
    .line 12
    .line 13
    const-wide/16 v2, -0x1

    .line 14
    .line 15
    cmp-long p0, p4, v2

    .line 16
    .line 17
    if-nez p0, :cond_0

    .line 18
    .line 19
    const/4 p0, 0x0

    .line 20
    goto :goto_0

    .line 21
    :cond_0
    sget p0, Ladba;->b:I

    .line 22
    .line 23
    sget-object p0, Ladbc;->c:Ladbc;

    .line 24
    .line 25
    invoke-static {p4, p5, p0}, Lacyo;->N(JLadbc;)J

    .line 26
    .line 27
    .line 28
    move-result-wide v0

    .line 29
    new-instance p0, Ladba;

    .line 30
    .line 31
    invoke-direct {p0, v0, v1}, Ladba;-><init>(J)V

    .line 32
    .line 33
    .line 34
    :goto_0
    move-object v4, p0

    .line 35
    iget-object p0, p2, Laqp;->a:Ljava/util/concurrent/Executor;

    .line 36
    .line 37
    invoke-static {}, Laul;->a()Ljava/util/concurrent/Executor;

    .line 38
    .line 39
    .line 40
    move-result-object v0

    .line 41
    const/4 v1, 0x1

    .line 42
    if-eq p0, v0, :cond_1

    .line 43
    .line 44
    invoke-static {}, Ljava/lang/Thread;->currentThread()Ljava/lang/Thread;

    .line 45
    .line 46
    .line 47
    move-result-object v0

    .line 48
    new-instance v2, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 49
    .line 50
    invoke-direct {v2, v1}, Ljava/util/concurrent/atomic/AtomicBoolean;-><init>(Z)V

    .line 51
    .line 52
    .line 53
    new-instance v1, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 54
    .line 55
    const/4 v3, 0x0

    .line 56
    invoke-direct {v1, v3}, Ljava/util/concurrent/atomic/AtomicBoolean;-><init>(Z)V

    .line 57
    .line 58
    .line 59
    :try_start_0
    new-instance v5, Lpf;

    .line 60
    .line 61
    invoke-direct {v5, v0, v2, v1, v3}, Lpf;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 62
    .line 63
    .line 64
    invoke-interface {p0, v5}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 65
    .line 66
    .line 67
    invoke-virtual {v2, v3}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 68
    .line 69
    .line 70
    invoke-virtual {v1}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 71
    .line 72
    .line 73
    move-result v1

    .line 74
    :cond_1
    move v8, v1

    .line 75
    goto :goto_1

    .line 76
    :catchall_0
    move-exception v0

    .line 77
    move-object p0, v0

    .line 78
    invoke-virtual {v2, v3}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 79
    .line 80
    .line 81
    throw p0

    .line 82
    :catch_0
    invoke-virtual {v2, v3}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 83
    .line 84
    .line 85
    move v8, v3

    .line 86
    :goto_1
    iget-object p0, p2, Laqp;->a:Ljava/util/concurrent/Executor;

    .line 87
    .line 88
    new-instance v9, Laut;

    .line 89
    .line 90
    invoke-direct {v9, p0}, Laut;-><init>(Ljava/util/concurrent/Executor;)V

    .line 91
    .line 92
    .line 93
    invoke-static {p1}, Latu;->b(Landroid/content/Context;)Landroid/content/Context;

    .line 94
    .line 95
    .line 96
    move-result-object v1

    .line 97
    const-string p0, "getPersistentApplicationContext(...)"

    .line 98
    .line 99
    invoke-static {v1, p0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 100
    .line 101
    .line 102
    new-instance v3, Lagb;

    .line 103
    .line 104
    invoke-direct {v3}, Lagb;-><init>()V

    .line 105
    .line 106
    .line 107
    new-instance v0, Lss;

    .line 108
    .line 109
    const/4 v5, 0x1

    .line 110
    move-object v2, v9

    .line 111
    invoke-direct/range {v0 .. v5}, Lss;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 112
    .line 113
    .line 114
    new-instance p0, Lacto;

    .line 115
    .line 116
    invoke-direct {p0, v0}, Lacto;-><init>(Lacxh;)V

    .line 117
    .line 118
    .line 119
    new-instance v0, Lpe;

    .line 120
    .line 121
    move-object v5, p3

    .line 122
    move-object/from16 v7, p6

    .line 123
    .line 124
    move-object v2, v1

    .line 125
    move-object v4, v3

    .line 126
    move-object v1, p0

    .line 127
    move-object v3, p2

    .line 128
    invoke-direct/range {v0 .. v9}, Lpe;-><init>(Lacth;Landroid/content/Context;Laqp;Lagb;Laku;Lavp;Lalb;ZLjava/util/concurrent/Executor;)V

    .line 129
    .line 130
    .line 131
    return-object v0
.end method
