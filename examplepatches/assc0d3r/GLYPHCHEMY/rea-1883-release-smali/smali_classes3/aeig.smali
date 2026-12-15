.class public final Laeig;
.super Laedy;
.source "PG"


# instance fields
.field private final a:Ljava/util/concurrent/atomic/AtomicInteger;

.field private final b:Laeij;


# direct methods
.method static constructor <clinit>()V
    .locals 0

    .line 1
    return-void
.end method

.method public constructor <init>()V
    .locals 2

    .line 1
    new-instance v0, Laeij;

    .line 2
    .line 3
    invoke-direct {v0}, Laeij;-><init>()V

    .line 4
    .line 5
    .line 6
    invoke-direct {p0}, Laedy;-><init>()V

    .line 7
    .line 8
    .line 9
    new-instance v1, Ljava/util/concurrent/atomic/AtomicInteger;

    .line 10
    .line 11
    invoke-direct {v1}, Ljava/util/concurrent/atomic/AtomicInteger;-><init>()V

    .line 12
    .line 13
    .line 14
    iput-object v1, p0, Laeig;->a:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 15
    .line 16
    iput-object v0, p0, Laeig;->b:Laeij;

    .line 17
    .line 18
    return-void
.end method

.method static e(J)J
    .locals 2

    .line 1
    const-wide/16 v0, 0x0

    .line 2
    .line 3
    cmp-long v0, p0, v0

    .line 4
    .line 5
    if-gez v0, :cond_0

    .line 6
    .line 7
    const-wide/16 p0, -0x1

    .line 8
    .line 9
    goto :goto_0

    .line 10
    :cond_0
    const-wide/16 v0, 0x3e7

    .line 11
    .line 12
    add-long/2addr p0, v0

    .line 13
    const-wide/16 v0, 0x3e8

    .line 14
    .line 15
    div-long/2addr p0, v0

    .line 16
    :goto_0
    return-wide p0
.end method

.method private static f(Laedv;)I
    .locals 1

    .line 1
    sget-object v0, Laedv;->a:Laedv;

    .line 2
    .line 3
    invoke-virtual {p0}, Laedv;->ordinal()I

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    if-lez p0, :cond_0

    .line 8
    .line 9
    const/4 v0, 0x4

    .line 10
    if-le p0, v0, :cond_1

    .line 11
    .line 12
    :cond_0
    const/4 p0, 0x0

    .line 13
    :cond_1
    return p0
.end method


# virtual methods
.method public final a()J
    .locals 4

    .line 1
    invoke-static {}, Lj$/util/concurrent/ThreadLocalRandom;->current()Lj$/util/concurrent/ThreadLocalRandom;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    const-wide v0, -0x7fffffffffffffffL    # -4.9E-324

    .line 6
    .line 7
    .line 8
    .line 9
    .line 10
    const-wide v2, 0x7ffffffffffffffdL

    .line 11
    .line 12
    .line 13
    .line 14
    .line 15
    invoke-virtual {p0, v0, v1, v2, v3}, Lj$/util/concurrent/ThreadLocalRandom;->nextLong(JJ)J

    .line 16
    .line 17
    .line 18
    move-result-wide v0

    .line 19
    const-wide/16 v2, -0x1

    .line 20
    .line 21
    cmp-long p0, v0, v2

    .line 22
    .line 23
    if-ltz p0, :cond_0

    .line 24
    .line 25
    const-wide/16 v2, 0x2

    .line 26
    .line 27
    add-long/2addr v0, v2

    .line 28
    :cond_0
    return-wide v0
.end method

.method public final b(Laedu;)V
    .locals 16

    .line 1
    move-object/from16 v0, p1

    .line 2
    .line 3
    new-instance v1, Laecf;

    .line 4
    .line 5
    const-string v2, "CronetLoggerImpl#logCronetEngineBuilderInitializedInfo"

    .line 6
    .line 7
    const/4 v3, 0x0

    .line 8
    invoke-direct {v1, v2, v3}, Laecf;-><init>(Ljava/lang/String;I)V

    .line 9
    .line 10
    .line 11
    :try_start_0
    iget-wide v1, v0, Laedu;->a:J

    .line 12
    .line 13
    iget v4, v0, Laedu;->h:I

    .line 14
    .line 15
    sget-object v5, Laedv;->a:Laedv;

    .line 16
    .line 17
    add-int/lit8 v5, v4, -0x1

    .line 18
    .line 19
    if-eqz v4, :cond_6

    .line 20
    .line 21
    const/4 v4, 0x1

    .line 22
    if-eqz v5, :cond_0

    .line 23
    .line 24
    if-ne v5, v4, :cond_1

    .line 25
    .line 26
    const/4 v3, 0x2

    .line 27
    goto :goto_0

    .line 28
    :cond_0
    move v3, v4

    .line 29
    :cond_1
    :goto_0
    iget v5, v0, Laedu;->b:I

    .line 30
    .line 31
    iget-object v6, v0, Laedu;->c:Laedv;

    .line 32
    .line 33
    invoke-static {v6}, Laeig;->f(Laedv;)I

    .line 34
    .line 35
    .line 36
    move-result v6

    .line 37
    iget-object v7, v0, Laedu;->d:Ljava/lang/Boolean;

    .line 38
    .line 39
    invoke-static {v7}, Laajw;->i(Ljava/lang/Boolean;)I

    .line 40
    .line 41
    .line 42
    move-result v7

    .line 43
    const/4 v8, -0x1

    .line 44
    add-int/2addr v7, v8

    .line 45
    iget-object v9, v0, Laedu;->e:Laedx;

    .line 46
    .line 47
    iget v10, v9, Laedx;->a:I

    .line 48
    .line 49
    iget v11, v9, Laedx;->b:I

    .line 50
    .line 51
    iget v12, v9, Laedx;->c:I

    .line 52
    .line 53
    iget v9, v9, Laedx;->d:I

    .line 54
    .line 55
    iget-object v13, v0, Laedu;->f:Laedx;

    .line 56
    .line 57
    if-nez v13, :cond_2

    .line 58
    .line 59
    move v14, v8

    .line 60
    goto :goto_1

    .line 61
    :cond_2
    iget v14, v13, Laedx;->a:I

    .line 62
    .line 63
    :goto_1
    if-nez v13, :cond_3

    .line 64
    .line 65
    move v15, v8

    .line 66
    goto :goto_2

    .line 67
    :cond_3
    iget v15, v13, Laedx;->b:I

    .line 68
    .line 69
    :goto_2
    if-eqz v13, :cond_4

    .line 70
    .line 71
    iget v8, v13, Laedx;->c:I

    .line 72
    .line 73
    :cond_4
    if-nez v13, :cond_5

    .line 74
    .line 75
    const/4 v13, -0x1

    .line 76
    goto :goto_3

    .line 77
    :cond_5
    iget v13, v13, Laedx;->d:I

    .line 78
    .line 79
    :goto_3
    iget v0, v0, Laedu;->g:I

    .line 80
    .line 81
    invoke-static {}, Landroid/util/StatsEvent;->newBuilder()Landroid/util/StatsEvent$Builder;

    .line 82
    .line 83
    .line 84
    move-result-object v4

    .line 85
    move/from16 p1, v0

    .line 86
    .line 87
    const/16 v0, 0x2fa

    .line 88
    .line 89
    invoke-virtual {v4, v0}, Landroid/util/StatsEvent$Builder;->setAtomId(I)Landroid/util/StatsEvent$Builder;

    .line 90
    .line 91
    .line 92
    invoke-virtual {v4, v1, v2}, Landroid/util/StatsEvent$Builder;->writeLong(J)Landroid/util/StatsEvent$Builder;

    .line 93
    .line 94
    .line 95
    invoke-virtual {v4, v3}, Landroid/util/StatsEvent$Builder;->writeInt(I)Landroid/util/StatsEvent$Builder;

    .line 96
    .line 97
    .line 98
    invoke-virtual {v4, v5}, Landroid/util/StatsEvent$Builder;->writeInt(I)Landroid/util/StatsEvent$Builder;

    .line 99
    .line 100
    .line 101
    invoke-virtual {v4, v6}, Landroid/util/StatsEvent$Builder;->writeInt(I)Landroid/util/StatsEvent$Builder;

    .line 102
    .line 103
    .line 104
    invoke-virtual {v4, v7}, Landroid/util/StatsEvent$Builder;->writeInt(I)Landroid/util/StatsEvent$Builder;

    .line 105
    .line 106
    .line 107
    invoke-virtual {v4, v10}, Landroid/util/StatsEvent$Builder;->writeInt(I)Landroid/util/StatsEvent$Builder;

    .line 108
    .line 109
    .line 110
    invoke-virtual {v4, v11}, Landroid/util/StatsEvent$Builder;->writeInt(I)Landroid/util/StatsEvent$Builder;

    .line 111
    .line 112
    .line 113
    invoke-virtual {v4, v12}, Landroid/util/StatsEvent$Builder;->writeInt(I)Landroid/util/StatsEvent$Builder;

    .line 114
    .line 115
    .line 116
    invoke-virtual {v4, v9}, Landroid/util/StatsEvent$Builder;->writeInt(I)Landroid/util/StatsEvent$Builder;

    .line 117
    .line 118
    .line 119
    invoke-virtual {v4, v14}, Landroid/util/StatsEvent$Builder;->writeInt(I)Landroid/util/StatsEvent$Builder;

    .line 120
    .line 121
    .line 122
    invoke-virtual {v4, v15}, Landroid/util/StatsEvent$Builder;->writeInt(I)Landroid/util/StatsEvent$Builder;

    .line 123
    .line 124
    .line 125
    invoke-virtual {v4, v8}, Landroid/util/StatsEvent$Builder;->writeInt(I)Landroid/util/StatsEvent$Builder;

    .line 126
    .line 127
    .line 128
    invoke-virtual {v4, v13}, Landroid/util/StatsEvent$Builder;->writeInt(I)Landroid/util/StatsEvent$Builder;

    .line 129
    .line 130
    .line 131
    move/from16 v0, p1

    .line 132
    .line 133
    invoke-virtual {v4, v0}, Landroid/util/StatsEvent$Builder;->writeInt(I)Landroid/util/StatsEvent$Builder;

    .line 134
    .line 135
    .line 136
    const/4 v0, 0x1

    .line 137
    invoke-virtual {v4, v0, v0}, Landroid/util/StatsEvent$Builder;->addBooleanAnnotation(BZ)Landroid/util/StatsEvent$Builder;

    .line 138
    .line 139
    .line 140
    invoke-virtual {v4}, Landroid/util/StatsEvent$Builder;->usePooledBuffer()Landroid/util/StatsEvent$Builder;

    .line 141
    .line 142
    .line 143
    invoke-virtual {v4}, Landroid/util/StatsEvent$Builder;->build()Landroid/util/StatsEvent;

    .line 144
    .line 145
    .line 146
    move-result-object v0

    .line 147
    invoke-static {v0}, Landroid/util/StatsLog;->write(Landroid/util/StatsEvent;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 148
    .line 149
    .line 150
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 151
    .line 152
    .line 153
    return-void

    .line 154
    :cond_6
    const/4 v0, 0x0

    .line 155
    :try_start_1
    throw v0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 156
    :catchall_0
    move-exception v0

    .line 157
    move-object v1, v0

    .line 158
    :try_start_2
    invoke-static {}, Landroid/os/Trace;->endSection()V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 159
    .line 160
    .line 161
    goto :goto_4

    .line 162
    :catchall_1
    move-exception v0

    .line 163
    invoke-virtual {v1, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 164
    .line 165
    .line 166
    :goto_4
    throw v1
.end method

.method public final c(JLaedt;Laedx;Laedv;)V
    .locals 39

    move-object/from16 v0, p3

    move-object/from16 v1, p4

    .line 1
    const-string v2, "QUIC"

    :try_start_0
    const-string v3, "CronetLoggerImpl#writeCronetEngineCreation"

    new-instance v4, Laecf;

    const/4 v5, 0x0

    invoke-direct {v4, v3, v5}, Laecf;-><init>(Ljava/lang/String;I)V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_1

    .line 2
    :try_start_1
    new-instance v3, Laeih;

    iget-object v4, v0, Laedt;->f:Ljava/lang/String;

    .line 3
    invoke-direct {v3, v4}, Laeih;-><init>(Ljava/lang/String;)V

    iget v4, v1, Laedx;->a:I

    iget v6, v1, Laedx;->b:I

    iget v7, v1, Laedx;->c:I

    iget v1, v1, Laedx;->d:I

    .line 4
    invoke-virtual/range {p5 .. p5}, Laedv;->ordinal()I

    move-result v8

    const/4 v9, 0x4

    const/4 v10, 0x3

    const/4 v11, 0x2

    const/4 v12, 0x1

    if-eqz v8, :cond_3

    if-eq v8, v12, :cond_2

    if-eq v8, v11, :cond_1

    if-eq v8, v10, :cond_0

    if-ne v8, v9, :cond_3

    move v8, v9

    goto :goto_0

    :cond_0
    move v8, v10

    goto :goto_0

    :cond_1
    move v8, v11

    goto :goto_0

    :cond_2
    move v8, v12

    goto :goto_0

    :cond_3
    move v8, v5

    :goto_0
    iget-boolean v13, v0, Laedt;->d:Z

    iget-boolean v14, v0, Laedt;->c:Z

    iget v15, v0, Laedt;->e:I

    if-eqz v15, :cond_5

    if-eq v15, v12, :cond_4

    if-ne v15, v11, :cond_6

    move v9, v10

    goto :goto_1

    :cond_4
    move v9, v11

    goto :goto_1

    :cond_5
    move v9, v12

    :cond_6
    :goto_1
    iget-boolean v10, v0, Laedt;->a:Z

    iget-boolean v11, v0, Laedt;->b:Z

    iget-boolean v15, v0, Laedt;->g:Z

    const-string v12, "connection_options"

    const-class v5, Ljava/lang/String;

    move/from16 p4, v15

    const/4 v15, 0x0

    .line 5
    invoke-virtual {v3, v2, v12, v15, v5}, Laeih;->f(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Class;)Ljava/lang/Object;

    move-result-object v5

    check-cast v5, Ljava/lang/String;

    invoke-static {v5}, Laeih;->h(Ljava/lang/String;)Z

    move-result v12

    const/4 v15, -0x1

    if-nez v12, :cond_9

    new-instance v12, Ljava/util/ArrayList;

    .line 6
    invoke-direct {v12}, Ljava/util/ArrayList;-><init>()V

    move/from16 v16, v11

    const-string v11, ","

    .line 7
    invoke-virtual {v5, v11, v15}, Ljava/lang/String;->split(Ljava/lang/String;I)[Ljava/lang/String;

    move-result-object v5

    array-length v11, v5

    move/from16 v17, v15

    const/4 v15, 0x0

    :goto_2
    if-ge v15, v11, :cond_8

    move-object/from16 v18, v5

    aget-object v5, v18, v15

    move/from16 v19, v11

    sget-object v11, Laeih;->a:Ljava/util/Set;

    move/from16 v20, v15

    sget-object v15, Ljava/util/Locale;->ROOT:Ljava/util/Locale;

    .line 8
    invoke-virtual {v5, v15}, Ljava/lang/String;->toUpperCase(Ljava/util/Locale;)Ljava/lang/String;

    move-result-object v15

    invoke-virtual {v15}, Ljava/lang/String;->trim()Ljava/lang/String;

    move-result-object v15

    invoke-interface {v11, v15}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    move-result v11

    if-eqz v11, :cond_7

    .line 9
    invoke-virtual {v12, v5}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    :cond_7
    add-int/lit8 v15, v20, 0x1

    move-object/from16 v5, v18

    move/from16 v11, v19

    goto :goto_2

    .line 10
    :cond_8
    invoke-static {v12}, La;->a(Ljava/lang/Iterable;)Ljava/lang/String;

    move-result-object v5

    goto :goto_3

    :cond_9
    move/from16 v16, v11

    move/from16 v17, v15

    :goto_3
    const-string v11, "store_server_configs_in_properties"

    const-class v12, Ljava/lang/Boolean;

    const/4 v15, 0x0

    .line 11
    invoke-virtual {v3, v2, v11, v15, v12}, Laeih;->f(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Class;)Ljava/lang/Object;

    move-result-object v11

    check-cast v11, Ljava/lang/Boolean;

    .line 12
    invoke-static {v11}, Laajw;->i(Ljava/lang/Boolean;)I

    move-result v11

    add-int/lit8 v11, v11, -0x1

    .line 13
    invoke-virtual {v3}, Laeih;->b()I

    move-result v15

    move/from16 v18, v15

    .line 14
    invoke-virtual {v3}, Laeih;->a()I

    move-result v15

    move/from16 v19, v15

    const-string v15, "goaway_sessions_on_ip_change"

    move/from16 v20, v11

    const/4 v11, 0x0

    .line 15
    invoke-virtual {v3, v2, v15, v11, v12}, Laeih;->f(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Class;)Ljava/lang/Object;

    move-result-object v15

    check-cast v15, Ljava/lang/Boolean;

    .line 16
    invoke-static {v15}, Laajw;->i(Ljava/lang/Boolean;)I

    move-result v15

    add-int/lit8 v15, v15, -0x1

    move/from16 v21, v15

    const-string v15, "close_sessions_on_ip_change"

    .line 17
    invoke-virtual {v3, v2, v15, v11, v12}, Laeih;->f(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Class;)Ljava/lang/Object;

    move-result-object v15

    check-cast v15, Ljava/lang/Boolean;

    .line 18
    invoke-static {v15}, Laajw;->i(Ljava/lang/Boolean;)I

    move-result v11

    add-int/lit8 v11, v11, -0x1

    .line 19
    invoke-virtual {v3}, Laeih;->k()I

    move-result v15

    add-int/lit8 v15, v15, -0x1

    .line 20
    invoke-virtual {v3}, Laeih;->j()I

    move-result v22

    move/from16 v23, v15

    add-int/lit8 v15, v22, -0x1

    move/from16 v22, v15

    const-string v15, "disable_bidirectional_streams"

    move/from16 v24, v11

    const/4 v11, 0x0

    .line 21
    invoke-virtual {v3, v2, v15, v11, v12}, Laeih;->f(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Class;)Ljava/lang/Object;

    move-result-object v15

    check-cast v15, Ljava/lang/Boolean;

    .line 22
    invoke-static {v15}, Laajw;->i(Ljava/lang/Boolean;)I

    move-result v11

    add-int/lit8 v11, v11, -0x1

    const-string v15, "max_time_before_crypto_handshake_seconds"

    move/from16 v25, v11

    .line 23
    invoke-static/range {v17 .. v17}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v11

    move-object/from16 v26, v5

    const-class v5, Ljava/lang/Integer;

    .line 24
    invoke-virtual {v3, v2, v15, v11, v5}, Laeih;->f(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Class;)Ljava/lang/Object;

    move-result-object v15

    check-cast v15, Ljava/lang/Integer;

    invoke-virtual {v15}, Ljava/lang/Integer;->intValue()I

    move-result v15

    move/from16 v27, v15

    const-string v15, "max_idle_time_before_crypto_handshake_seconds"

    .line 25
    invoke-virtual {v3, v2, v15, v11, v5}, Laeih;->f(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Class;)Ljava/lang/Object;

    move-result-object v15

    check-cast v15, Ljava/lang/Integer;

    invoke-virtual {v15}, Ljava/lang/Integer;->intValue()I

    move-result v15

    move/from16 v28, v15

    const-string v15, "enable_socket_recv_optimization"

    move/from16 v29, v10

    const/4 v10, 0x0

    .line 26
    invoke-virtual {v3, v2, v15, v10, v12}, Laeih;->f(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Class;)Ljava/lang/Object;

    move-result-object v2

    check-cast v2, Ljava/lang/Boolean;

    .line 27
    invoke-static {v2}, Laajw;->i(Ljava/lang/Boolean;)I

    move-result v2

    add-int/lit8 v2, v2, -0x1

    .line 28
    invoke-virtual {v3}, Laeih;->i()I

    move-result v15

    add-int/lit8 v15, v15, -0x1

    .line 29
    invoke-virtual {v3}, Laeih;->m()I

    move-result v30

    add-int/lit8 v10, v30, -0x1

    move/from16 v30, v10

    .line 30
    invoke-virtual {v3}, Laeih;->c()I

    move-result v10

    move/from16 v31, v10

    .line 31
    invoke-virtual {v3}, Laeih;->d()I

    move-result v10

    move/from16 v32, v10

    const-string v10, "StaleDNS"

    move/from16 v33, v15

    const-string v15, "max_stale_uses"

    .line 32
    invoke-virtual {v3, v10, v15, v11, v5}, Laeih;->f(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Class;)Ljava/lang/Object;

    move-result-object v5

    check-cast v5, Ljava/lang/Integer;

    invoke-virtual {v5}, Ljava/lang/Integer;->intValue()I

    move-result v5

    .line 33
    invoke-virtual {v3}, Laeih;->l()I

    move-result v10

    add-int/lit8 v10, v10, -0x1

    .line 34
    invoke-virtual {v3}, Laeih;->n()I

    move-result v11

    add-int/lit8 v11, v11, -0x1

    .line 35
    invoke-virtual {v3}, Laeih;->e()I

    move-result v15

    .line 36
    invoke-virtual {v3}, Laeih;->o()I

    move-result v34

    move/from16 v35, v15

    add-int/lit8 v15, v34, -0x1

    move/from16 v34, v15

    const-string v15, "disable_ipv6_on_wifi"

    move/from16 v36, v11

    iget-object v11, v3, Laeih;->b:Lorg/json/JSONObject;

    .line 37
    invoke-virtual {v11}, Lorg/json/JSONObject;->length()I

    move-result v11
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    if-eqz v11, :cond_a

    .line 38
    :try_start_2
    iget-object v3, v3, Laeih;->b:Lorg/json/JSONObject;

    .line 39
    invoke-virtual {v3, v15}, Lorg/json/JSONObject;->get(Ljava/lang/String;)Ljava/lang/Object;

    move-result-object v3

    invoke-virtual {v12, v3}, Ljava/lang/Class;->cast(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v15
    :try_end_2
    .catch Lorg/json/JSONException; {:try_start_2 .. :try_end_2} :catch_0
    .catch Ljava/lang/ClassCastException; {:try_start_2 .. :try_end_2} :catch_0
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    goto :goto_4

    :catch_0
    :cond_a
    const/4 v15, 0x0

    .line 40
    :goto_4
    :try_start_3
    check-cast v15, Ljava/lang/Boolean;

    .line 41
    invoke-static {v15}, Laajw;->i(Ljava/lang/Boolean;)I

    move-result v3

    add-int/lit8 v3, v3, -0x1

    iget-wide v11, v0, Laedt;->h:J

    .line 42
    invoke-static {}, Landroid/os/Process;->myUid()I

    move-result v0

    .line 43
    invoke-static {}, Landroid/util/StatsEvent;->newBuilder()Landroid/util/StatsEvent$Builder;

    move-result-object v15

    move/from16 p3, v0

    const/16 v0, 0x2bf

    .line 44
    invoke-virtual {v15, v0}, Landroid/util/StatsEvent$Builder;->setAtomId(I)Landroid/util/StatsEvent$Builder;

    move-wide/from16 v37, v11

    move-wide/from16 v11, p1

    .line 45
    invoke-virtual {v15, v11, v12}, Landroid/util/StatsEvent$Builder;->writeLong(J)Landroid/util/StatsEvent$Builder;

    .line 46
    invoke-virtual {v15, v4}, Landroid/util/StatsEvent$Builder;->writeInt(I)Landroid/util/StatsEvent$Builder;

    .line 47
    invoke-virtual {v15, v6}, Landroid/util/StatsEvent$Builder;->writeInt(I)Landroid/util/StatsEvent$Builder;

    .line 48
    invoke-virtual {v15, v7}, Landroid/util/StatsEvent$Builder;->writeInt(I)Landroid/util/StatsEvent$Builder;

    .line 49
    invoke-virtual {v15, v1}, Landroid/util/StatsEvent$Builder;->writeInt(I)Landroid/util/StatsEvent$Builder;

    .line 50
    invoke-virtual {v15, v8}, Landroid/util/StatsEvent$Builder;->writeInt(I)Landroid/util/StatsEvent$Builder;

    .line 51
    invoke-virtual {v15, v13}, Landroid/util/StatsEvent$Builder;->writeBoolean(Z)Landroid/util/StatsEvent$Builder;

    .line 52
    invoke-virtual {v15, v14}, Landroid/util/StatsEvent$Builder;->writeBoolean(Z)Landroid/util/StatsEvent$Builder;

    .line 53
    invoke-virtual {v15, v9}, Landroid/util/StatsEvent$Builder;->writeInt(I)Landroid/util/StatsEvent$Builder;

    move/from16 v0, v29

    .line 54
    invoke-virtual {v15, v0}, Landroid/util/StatsEvent$Builder;->writeBoolean(Z)Landroid/util/StatsEvent$Builder;

    move/from16 v0, v16

    .line 55
    invoke-virtual {v15, v0}, Landroid/util/StatsEvent$Builder;->writeBoolean(Z)Landroid/util/StatsEvent$Builder;

    move/from16 v0, p4

    .line 56
    invoke-virtual {v15, v0}, Landroid/util/StatsEvent$Builder;->writeBoolean(Z)Landroid/util/StatsEvent$Builder;

    const/4 v0, 0x0

    .line 57
    invoke-virtual {v15, v0}, Landroid/util/StatsEvent$Builder;->writeInt(I)Landroid/util/StatsEvent$Builder;

    move-object/from16 v0, v26

    .line 58
    invoke-virtual {v15, v0}, Landroid/util/StatsEvent$Builder;->writeString(Ljava/lang/String;)Landroid/util/StatsEvent$Builder;

    move/from16 v11, v20

    .line 59
    invoke-virtual {v15, v11}, Landroid/util/StatsEvent$Builder;->writeInt(I)Landroid/util/StatsEvent$Builder;

    move/from16 v0, v18

    .line 60
    invoke-virtual {v15, v0}, Landroid/util/StatsEvent$Builder;->writeInt(I)Landroid/util/StatsEvent$Builder;

    move/from16 v0, v19

    .line 61
    invoke-virtual {v15, v0}, Landroid/util/StatsEvent$Builder;->writeInt(I)Landroid/util/StatsEvent$Builder;

    move/from16 v0, v21

    .line 62
    invoke-virtual {v15, v0}, Landroid/util/StatsEvent$Builder;->writeInt(I)Landroid/util/StatsEvent$Builder;

    move/from16 v11, v24

    .line 63
    invoke-virtual {v15, v11}, Landroid/util/StatsEvent$Builder;->writeInt(I)Landroid/util/StatsEvent$Builder;

    move/from16 v0, v23

    .line 64
    invoke-virtual {v15, v0}, Landroid/util/StatsEvent$Builder;->writeInt(I)Landroid/util/StatsEvent$Builder;

    move/from16 v0, v22

    .line 65
    invoke-virtual {v15, v0}, Landroid/util/StatsEvent$Builder;->writeInt(I)Landroid/util/StatsEvent$Builder;

    move/from16 v11, v25

    .line 66
    invoke-virtual {v15, v11}, Landroid/util/StatsEvent$Builder;->writeInt(I)Landroid/util/StatsEvent$Builder;

    move/from16 v0, v27

    .line 67
    invoke-virtual {v15, v0}, Landroid/util/StatsEvent$Builder;->writeInt(I)Landroid/util/StatsEvent$Builder;

    move/from16 v0, v28

    .line 68
    invoke-virtual {v15, v0}, Landroid/util/StatsEvent$Builder;->writeInt(I)Landroid/util/StatsEvent$Builder;

    .line 69
    invoke-virtual {v15, v2}, Landroid/util/StatsEvent$Builder;->writeInt(I)Landroid/util/StatsEvent$Builder;

    move/from16 v0, v33

    .line 70
    invoke-virtual {v15, v0}, Landroid/util/StatsEvent$Builder;->writeInt(I)Landroid/util/StatsEvent$Builder;

    move/from16 v0, v30

    .line 71
    invoke-virtual {v15, v0}, Landroid/util/StatsEvent$Builder;->writeInt(I)Landroid/util/StatsEvent$Builder;

    move/from16 v0, v31

    .line 72
    invoke-virtual {v15, v0}, Landroid/util/StatsEvent$Builder;->writeInt(I)Landroid/util/StatsEvent$Builder;

    move/from16 v0, v32

    .line 73
    invoke-virtual {v15, v0}, Landroid/util/StatsEvent$Builder;->writeInt(I)Landroid/util/StatsEvent$Builder;

    .line 74
    invoke-virtual {v15, v5}, Landroid/util/StatsEvent$Builder;->writeInt(I)Landroid/util/StatsEvent$Builder;

    .line 75
    invoke-virtual {v15, v10}, Landroid/util/StatsEvent$Builder;->writeInt(I)Landroid/util/StatsEvent$Builder;

    move/from16 v11, v36

    .line 76
    invoke-virtual {v15, v11}, Landroid/util/StatsEvent$Builder;->writeInt(I)Landroid/util/StatsEvent$Builder;

    move/from16 v0, v35

    .line 77
    invoke-virtual {v15, v0}, Landroid/util/StatsEvent$Builder;->writeInt(I)Landroid/util/StatsEvent$Builder;

    move/from16 v0, v34

    .line 78
    invoke-virtual {v15, v0}, Landroid/util/StatsEvent$Builder;->writeInt(I)Landroid/util/StatsEvent$Builder;

    .line 79
    invoke-virtual {v15, v3}, Landroid/util/StatsEvent$Builder;->writeInt(I)Landroid/util/StatsEvent$Builder;

    move-wide/from16 v0, v37

    .line 80
    invoke-virtual {v15, v0, v1}, Landroid/util/StatsEvent$Builder;->writeLong(J)Landroid/util/StatsEvent$Builder;

    move/from16 v0, p3

    .line 81
    invoke-virtual {v15, v0}, Landroid/util/StatsEvent$Builder;->writeInt(I)Landroid/util/StatsEvent$Builder;

    const/4 v0, 0x1

    .line 82
    invoke-virtual {v15, v0, v0}, Landroid/util/StatsEvent$Builder;->addBooleanAnnotation(BZ)Landroid/util/StatsEvent$Builder;

    .line 83
    invoke-virtual {v15}, Landroid/util/StatsEvent$Builder;->usePooledBuffer()Landroid/util/StatsEvent$Builder;

    .line 84
    invoke-virtual {v15}, Landroid/util/StatsEvent$Builder;->build()Landroid/util/StatsEvent;

    move-result-object v0

    invoke-static {v0}, Landroid/util/StatsLog;->write(Landroid/util/StatsEvent;)V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 85
    :try_start_4
    invoke-static {}, Landroid/os/Trace;->endSection()V
    :try_end_4
    .catch Ljava/lang/Exception; {:try_start_4 .. :try_end_4} :catch_1

    goto :goto_6

    :catchall_0
    move-exception v0

    move-object v1, v0

    .line 86
    :try_start_5
    invoke-static {}, Landroid/os/Trace;->endSection()V
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_1

    goto :goto_5

    :catchall_1
    move-exception v0

    .line 87
    :try_start_6
    invoke-virtual {v1, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    :goto_5
    throw v1
    :try_end_6
    .catch Ljava/lang/Exception; {:try_start_6 .. :try_end_6} :catch_1

    :catch_1
    :goto_6
    return-void
.end method

.method public final d(JLaedw;)V
    .locals 32

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p3

    .line 4
    .line 5
    iget-object v2, v0, Laeig;->b:Laeij;

    .line 6
    .line 7
    iget-object v3, v2, Laeij;->a:Ljava/lang/Object;

    .line 8
    .line 9
    monitor-enter v3

    .line 10
    :try_start_0
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 11
    .line 12
    .line 13
    move-result-wide v4

    .line 14
    iget-wide v6, v2, Laeij;->c:J

    .line 15
    .line 16
    const-wide/16 v8, 0x3e8

    .line 17
    .line 18
    add-long/2addr v6, v8

    .line 19
    cmp-long v6, v6, v4

    .line 20
    .line 21
    const/4 v7, 0x1

    .line 22
    if-gtz v6, :cond_0

    .line 23
    .line 24
    iput v7, v2, Laeij;->b:I

    .line 25
    .line 26
    iput-wide v4, v2, Laeij;->c:J

    .line 27
    .line 28
    monitor-exit v3

    .line 29
    goto :goto_0

    .line 30
    :cond_0
    iget v4, v2, Laeij;->b:I

    .line 31
    .line 32
    if-gtz v4, :cond_1b

    .line 33
    .line 34
    iput v7, v2, Laeij;->b:I

    .line 35
    .line 36
    monitor-exit v3
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_2

    .line 37
    :goto_0
    iget-object v0, v0, Laeig;->a:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 38
    .line 39
    const/4 v2, 0x0

    .line 40
    invoke-virtual {v0, v2}, Ljava/util/concurrent/atomic/AtomicInteger;->getAndSet(I)I

    .line 41
    .line 42
    .line 43
    move-result v0

    .line 44
    new-instance v3, Laecf;

    .line 45
    .line 46
    const-string v4, "CronetLoggerImpl#writeCronetTrafficReported"

    .line 47
    .line 48
    invoke-direct {v3, v4, v2}, Laecf;-><init>(Ljava/lang/String;I)V

    .line 49
    .line 50
    .line 51
    :try_start_1
    iget-wide v3, v1, Laedw;->a:J

    .line 52
    .line 53
    const-string v5, "Request header size is negative"

    .line 54
    .line 55
    invoke-static {v3, v4, v5}, Laajw;->g(JLjava/lang/String;)V

    .line 56
    .line 57
    .line 58
    long-to-double v3, v3

    .line 59
    const-wide/high16 v5, 0x4090000000000000L    # 1024.0

    .line 60
    .line 61
    div-double/2addr v3, v5

    .line 62
    invoke-static {v3, v4, v2, v7}, Laajw;->h(DII)Z

    .line 63
    .line 64
    .line 65
    move-result v8

    .line 66
    const/16 v9, 0x64

    .line 67
    .line 68
    const/16 v14, 0x19

    .line 69
    .line 70
    move-wide/from16 v16, v5

    .line 71
    .line 72
    const/16 v5, 0xa

    .line 73
    .line 74
    const/16 v6, 0x32

    .line 75
    .line 76
    if-eqz v8, :cond_1

    .line 77
    .line 78
    move v3, v7

    .line 79
    goto :goto_1

    .line 80
    :cond_1
    invoke-static {v3, v4, v7, v5}, Laajw;->h(DII)Z

    .line 81
    .line 82
    .line 83
    move-result v8

    .line 84
    if-eqz v8, :cond_2

    .line 85
    .line 86
    const/4 v3, 0x2

    .line 87
    goto :goto_1

    .line 88
    :cond_2
    invoke-static {v3, v4, v5, v14}, Laajw;->h(DII)Z

    .line 89
    .line 90
    .line 91
    move-result v8

    .line 92
    if-eqz v8, :cond_3

    .line 93
    .line 94
    const/4 v3, 0x3

    .line 95
    goto :goto_1

    .line 96
    :cond_3
    invoke-static {v3, v4, v14, v6}, Laajw;->h(DII)Z

    .line 97
    .line 98
    .line 99
    move-result v8

    .line 100
    if-eqz v8, :cond_4

    .line 101
    .line 102
    const/4 v3, 0x4

    .line 103
    goto :goto_1

    .line 104
    :cond_4
    invoke-static {v3, v4, v6, v9}, Laajw;->h(DII)Z

    .line 105
    .line 106
    .line 107
    move-result v3

    .line 108
    if-eqz v3, :cond_5

    .line 109
    .line 110
    const/4 v3, 0x5

    .line 111
    goto :goto_1

    .line 112
    :cond_5
    const/4 v3, 0x6

    .line 113
    :goto_1
    const-string v4, "Request body size is negative"

    .line 114
    .line 115
    const-wide/16 v10, -0x1

    .line 116
    .line 117
    invoke-static {v10, v11, v4}, Laajw;->g(JLjava/lang/String;)V

    .line 118
    .line 119
    .line 120
    const-wide/high16 v12, -0x40b0000000000000L    # -9.765625E-4

    .line 121
    .line 122
    invoke-static {v12, v13, v5, v6}, Laajw;->h(DII)Z

    .line 123
    .line 124
    .line 125
    move-result v19

    .line 126
    const/16 v20, 0x7

    .line 127
    .line 128
    const/16 v21, 0x8

    .line 129
    .line 130
    const/16 v4, 0x1388

    .line 131
    .line 132
    const/16 v8, 0x3e8

    .line 133
    .line 134
    const/16 v15, 0x1f4

    .line 135
    .line 136
    move-wide/from16 v25, v10

    .line 137
    .line 138
    const/16 v10, 0xc8

    .line 139
    .line 140
    if-eqz v19, :cond_6

    .line 141
    .line 142
    const/4 v11, 0x3

    .line 143
    goto :goto_2

    .line 144
    :cond_6
    invoke-static {v12, v13, v6, v10}, Laajw;->h(DII)Z

    .line 145
    .line 146
    .line 147
    move-result v11

    .line 148
    if-eqz v11, :cond_7

    .line 149
    .line 150
    const/4 v11, 0x4

    .line 151
    goto :goto_2

    .line 152
    :cond_7
    invoke-static {v12, v13, v10, v15}, Laajw;->h(DII)Z

    .line 153
    .line 154
    .line 155
    move-result v11

    .line 156
    if-eqz v11, :cond_8

    .line 157
    .line 158
    const/4 v11, 0x5

    .line 159
    goto :goto_2

    .line 160
    :cond_8
    invoke-static {v12, v13, v15, v8}, Laajw;->h(DII)Z

    .line 161
    .line 162
    .line 163
    move-result v11

    .line 164
    if-eqz v11, :cond_9

    .line 165
    .line 166
    const/4 v11, 0x6

    .line 167
    goto :goto_2

    .line 168
    :cond_9
    invoke-static {v12, v13, v8, v4}, Laajw;->h(DII)Z

    .line 169
    .line 170
    .line 171
    move-result v11

    .line 172
    if-eqz v11, :cond_a

    .line 173
    .line 174
    move/from16 v11, v20

    .line 175
    .line 176
    goto :goto_2

    .line 177
    :cond_a
    move/from16 v11, v21

    .line 178
    .line 179
    :goto_2
    iget-wide v12, v1, Laedw;->b:J

    .line 180
    .line 181
    const-string v4, "Response header size is negative"

    .line 182
    .line 183
    invoke-static {v12, v13, v4}, Laajw;->g(JLjava/lang/String;)V

    .line 184
    .line 185
    .line 186
    long-to-double v12, v12

    .line 187
    div-double v12, v12, v16

    .line 188
    .line 189
    invoke-static {v12, v13, v2, v7}, Laajw;->h(DII)Z

    .line 190
    .line 191
    .line 192
    move-result v4

    .line 193
    if-eqz v4, :cond_b

    .line 194
    .line 195
    move v4, v7

    .line 196
    goto :goto_3

    .line 197
    :cond_b
    invoke-static {v12, v13, v7, v5}, Laajw;->h(DII)Z

    .line 198
    .line 199
    .line 200
    move-result v4

    .line 201
    if-eqz v4, :cond_c

    .line 202
    .line 203
    const/4 v4, 0x2

    .line 204
    goto :goto_3

    .line 205
    :cond_c
    invoke-static {v12, v13, v5, v14}, Laajw;->h(DII)Z

    .line 206
    .line 207
    .line 208
    move-result v4

    .line 209
    if-eqz v4, :cond_d

    .line 210
    .line 211
    const/4 v4, 0x3

    .line 212
    goto :goto_3

    .line 213
    :cond_d
    invoke-static {v12, v13, v14, v6}, Laajw;->h(DII)Z

    .line 214
    .line 215
    .line 216
    move-result v4

    .line 217
    if-eqz v4, :cond_e

    .line 218
    .line 219
    const/4 v4, 0x4

    .line 220
    goto :goto_3

    .line 221
    :cond_e
    invoke-static {v12, v13, v6, v9}, Laajw;->h(DII)Z

    .line 222
    .line 223
    .line 224
    move-result v4

    .line 225
    if-eqz v4, :cond_f

    .line 226
    .line 227
    const/4 v4, 0x5

    .line 228
    goto :goto_3

    .line 229
    :cond_f
    const/4 v4, 0x6

    .line 230
    :goto_3
    iget-wide v12, v1, Laedw;->c:J

    .line 231
    .line 232
    const-string v9, "Response body size is negative"

    .line 233
    .line 234
    invoke-static {v12, v13, v9}, Laajw;->g(JLjava/lang/String;)V

    .line 235
    .line 236
    .line 237
    move v14, v3

    .line 238
    long-to-double v2, v12

    .line 239
    div-double v2, v2, v16

    .line 240
    .line 241
    const-wide/16 v16, 0x0

    .line 242
    .line 243
    cmpl-double v16, v2, v16

    .line 244
    .line 245
    if-nez v16, :cond_10

    .line 246
    .line 247
    move v10, v7

    .line 248
    goto :goto_4

    .line 249
    :cond_10
    if-lez v16, :cond_11

    .line 250
    .line 251
    const-wide/high16 v16, 0x4024000000000000L    # 10.0

    .line 252
    .line 253
    cmpg-double v16, v2, v16

    .line 254
    .line 255
    if-gez v16, :cond_11

    .line 256
    .line 257
    const/4 v10, 0x2

    .line 258
    goto :goto_4

    .line 259
    :cond_11
    invoke-static {v2, v3, v5, v6}, Laajw;->h(DII)Z

    .line 260
    .line 261
    .line 262
    move-result v5

    .line 263
    if-eqz v5, :cond_12

    .line 264
    .line 265
    const/4 v10, 0x3

    .line 266
    goto :goto_4

    .line 267
    :cond_12
    invoke-static {v2, v3, v6, v10}, Laajw;->h(DII)Z

    .line 268
    .line 269
    .line 270
    move-result v5

    .line 271
    if-eqz v5, :cond_13

    .line 272
    .line 273
    const/4 v10, 0x4

    .line 274
    goto :goto_4

    .line 275
    :cond_13
    invoke-static {v2, v3, v10, v15}, Laajw;->h(DII)Z

    .line 276
    .line 277
    .line 278
    move-result v5

    .line 279
    if-eqz v5, :cond_14

    .line 280
    .line 281
    const/4 v10, 0x5

    .line 282
    goto :goto_4

    .line 283
    :cond_14
    invoke-static {v2, v3, v15, v8}, Laajw;->h(DII)Z

    .line 284
    .line 285
    .line 286
    move-result v5

    .line 287
    if-eqz v5, :cond_15

    .line 288
    .line 289
    const/4 v10, 0x6

    .line 290
    goto :goto_4

    .line 291
    :cond_15
    const/16 v5, 0x1388

    .line 292
    .line 293
    invoke-static {v2, v3, v8, v5}, Laajw;->h(DII)Z

    .line 294
    .line 295
    .line 296
    move-result v2

    .line 297
    if-eqz v2, :cond_16

    .line 298
    .line 299
    move/from16 v10, v20

    .line 300
    .line 301
    goto :goto_4

    .line 302
    :cond_16
    move/from16 v10, v21

    .line 303
    .line 304
    :goto_4
    iget v2, v1, Laedw;->d:I

    .line 305
    .line 306
    iget-object v3, v1, Laedw;->f:Ljava/lang/String;

    .line 307
    .line 308
    sget-object v5, Laeii;->a:Ljava/security/MessageDigest;

    .line 309
    .line 310
    const-wide/16 v15, 0x0

    .line 311
    .line 312
    if-eqz v5, :cond_17

    .line 313
    .line 314
    if-eqz v3, :cond_17

    .line 315
    .line 316
    invoke-virtual {v3}, Ljava/lang/String;->isEmpty()Z

    .line 317
    .line 318
    .line 319
    move-result v6

    .line 320
    if-nez v6, :cond_17

    .line 321
    .line 322
    sget-object v6, Ljava/nio/charset/StandardCharsets;->UTF_8:Ljava/nio/charset/Charset;

    .line 323
    .line 324
    invoke-virtual {v3, v6}, Ljava/lang/String;->getBytes(Ljava/nio/charset/Charset;)[B

    .line 325
    .line 326
    .line 327
    move-result-object v3

    .line 328
    if-eqz v3, :cond_17

    .line 329
    .line 330
    array-length v6, v3

    .line 331
    if-eqz v6, :cond_17

    .line 332
    .line 333
    invoke-virtual {v5, v3}, Ljava/security/MessageDigest;->digest([B)[B

    .line 334
    .line 335
    .line 336
    move-result-object v3

    .line 337
    invoke-static {v3}, Ljava/nio/ByteBuffer;->wrap([B)Ljava/nio/ByteBuffer;

    .line 338
    .line 339
    .line 340
    move-result-object v3

    .line 341
    invoke-virtual {v3}, Ljava/nio/ByteBuffer;->getLong()J

    .line 342
    .line 343
    .line 344
    move-result-wide v5

    .line 345
    move-wide v15, v5

    .line 346
    :cond_17
    move-wide v5, v15

    .line 347
    iget-object v3, v1, Laedw;->e:Lj$/time/Duration;

    .line 348
    .line 349
    move v8, v10

    .line 350
    invoke-virtual {v3}, Lj$/time/Duration;->toMillis()J

    .line 351
    .line 352
    .line 353
    move-result-wide v9

    .line 354
    long-to-int v3, v9

    .line 355
    iget v9, v1, Laedw;->m:I

    .line 356
    .line 357
    sget-object v10, Laedv;->a:Laedv;

    .line 358
    .line 359
    const/4 v10, -0x1

    .line 360
    add-int/2addr v9, v10

    .line 361
    if-eqz v9, :cond_19

    .line 362
    .line 363
    if-eq v9, v7, :cond_18

    .line 364
    .line 365
    const/4 v15, 0x3

    .line 366
    goto :goto_5

    .line 367
    :cond_18
    const/4 v15, 0x2

    .line 368
    goto :goto_5

    .line 369
    :cond_19
    move v15, v7

    .line 370
    :goto_5
    iget v9, v1, Laedw;->g:I

    .line 371
    .line 372
    move/from16 v16, v10

    .line 373
    .line 374
    iget v10, v1, Laedw;->h:I

    .line 375
    .line 376
    iget v7, v1, Laedw;->i:I

    .line 377
    .line 378
    sget-object v18, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 379
    .line 380
    invoke-static/range {v18 .. v18}, Laajw;->i(Ljava/lang/Boolean;)I

    .line 381
    .line 382
    .line 383
    move-result v19

    .line 384
    move/from16 v20, v8

    .line 385
    .line 386
    add-int/lit8 v8, v19, -0x1

    .line 387
    .line 388
    move/from16 v19, v9

    .line 389
    .line 390
    iget-boolean v9, v1, Laedw;->j:Z

    .line 391
    .line 392
    invoke-static {v9}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 393
    .line 394
    .line 395
    move-result-object v9

    .line 396
    invoke-static {v9}, Laajw;->i(Ljava/lang/Boolean;)I

    .line 397
    .line 398
    .line 399
    move-result v9

    .line 400
    add-int/lit8 v9, v9, -0x1

    .line 401
    .line 402
    move/from16 v21, v9

    .line 403
    .line 404
    iget v9, v1, Laedw;->k:I

    .line 405
    .line 406
    invoke-static/range {v18 .. v18}, Laajw;->i(Ljava/lang/Boolean;)I

    .line 407
    .line 408
    .line 409
    move-result v22

    .line 410
    move-wide/from16 v23, v12

    .line 411
    .line 412
    add-int/lit8 v12, v22, -0x1

    .line 413
    .line 414
    iget-object v13, v1, Laedw;->l:Laedv;

    .line 415
    .line 416
    invoke-static {v13}, Laeig;->f(Laedv;)I

    .line 417
    .line 418
    .line 419
    move-result v13

    .line 420
    const/16 v22, 0x0

    .line 421
    .line 422
    invoke-static/range {v22 .. v22}, Laajw;->i(Ljava/lang/Boolean;)I

    .line 423
    .line 424
    .line 425
    move-result v22

    .line 426
    move/from16 v27, v14

    .line 427
    .line 428
    add-int/lit8 v14, v22, -0x1

    .line 429
    .line 430
    invoke-static/range {v18 .. v18}, Laajw;->i(Ljava/lang/Boolean;)I

    .line 431
    .line 432
    .line 433
    move-result v18

    .line 434
    move/from16 v22, v14

    .line 435
    .line 436
    add-int/lit8 v14, v18, -0x1

    .line 437
    .line 438
    move/from16 v18, v13

    .line 439
    .line 440
    move/from16 v28, v14

    .line 441
    .line 442
    invoke-static/range {v25 .. v26}, Laeig;->e(J)J

    .line 443
    .line 444
    .line 445
    move-result-wide v13

    .line 446
    move-wide/from16 v29, v13

    .line 447
    .line 448
    invoke-static/range {v23 .. v24}, Laeig;->e(J)J

    .line 449
    .line 450
    .line 451
    move-result-wide v13

    .line 452
    iget v1, v1, Laedw;->n:I

    .line 453
    .line 454
    add-int/lit8 v1, v1, -0x1

    .line 455
    .line 456
    move-wide/from16 v23, v13

    .line 457
    .line 458
    const/4 v13, 0x1

    .line 459
    if-eq v1, v13, :cond_1a

    .line 460
    .line 461
    const/4 v13, 0x0

    .line 462
    goto :goto_6

    .line 463
    :cond_1a
    const/4 v13, 0x1

    .line 464
    :goto_6
    const-string v1, "158.0.8127.36"

    .line 465
    .line 466
    invoke-static {}, Landroid/util/StatsEvent;->newBuilder()Landroid/util/StatsEvent$Builder;

    .line 467
    .line 468
    .line 469
    move-result-object v14

    .line 470
    move/from16 p3, v13

    .line 471
    .line 472
    const/16 v13, 0x2c0

    .line 473
    .line 474
    invoke-virtual {v14, v13}, Landroid/util/StatsEvent$Builder;->setAtomId(I)Landroid/util/StatsEvent$Builder;

    .line 475
    .line 476
    .line 477
    move/from16 v31, v12

    .line 478
    .line 479
    move-wide/from16 v12, p1

    .line 480
    .line 481
    invoke-virtual {v14, v12, v13}, Landroid/util/StatsEvent$Builder;->writeLong(J)Landroid/util/StatsEvent$Builder;

    .line 482
    .line 483
    .line 484
    move/from16 v12, v27

    .line 485
    .line 486
    invoke-virtual {v14, v12}, Landroid/util/StatsEvent$Builder;->writeInt(I)Landroid/util/StatsEvent$Builder;

    .line 487
    .line 488
    .line 489
    invoke-virtual {v14, v11}, Landroid/util/StatsEvent$Builder;->writeInt(I)Landroid/util/StatsEvent$Builder;

    .line 490
    .line 491
    .line 492
    invoke-virtual {v14, v4}, Landroid/util/StatsEvent$Builder;->writeInt(I)Landroid/util/StatsEvent$Builder;

    .line 493
    .line 494
    .line 495
    move/from16 v4, v20

    .line 496
    .line 497
    invoke-virtual {v14, v4}, Landroid/util/StatsEvent$Builder;->writeInt(I)Landroid/util/StatsEvent$Builder;

    .line 498
    .line 499
    .line 500
    invoke-virtual {v14, v2}, Landroid/util/StatsEvent$Builder;->writeInt(I)Landroid/util/StatsEvent$Builder;

    .line 501
    .line 502
    .line 503
    invoke-virtual {v14, v5, v6}, Landroid/util/StatsEvent$Builder;->writeLong(J)Landroid/util/StatsEvent$Builder;

    .line 504
    .line 505
    .line 506
    move/from16 v2, v16

    .line 507
    .line 508
    invoke-virtual {v14, v2}, Landroid/util/StatsEvent$Builder;->writeInt(I)Landroid/util/StatsEvent$Builder;

    .line 509
    .line 510
    .line 511
    invoke-virtual {v14, v3}, Landroid/util/StatsEvent$Builder;->writeInt(I)Landroid/util/StatsEvent$Builder;

    .line 512
    .line 513
    .line 514
    const/4 v2, 0x0

    .line 515
    invoke-virtual {v14, v2}, Landroid/util/StatsEvent$Builder;->writeBoolean(Z)Landroid/util/StatsEvent$Builder;

    .line 516
    .line 517
    .line 518
    invoke-virtual {v14, v2}, Landroid/util/StatsEvent$Builder;->writeBoolean(Z)Landroid/util/StatsEvent$Builder;

    .line 519
    .line 520
    .line 521
    move/from16 v2, v19

    .line 522
    .line 523
    move/from16 v3, v21

    .line 524
    .line 525
    invoke-virtual {v14, v0}, Landroid/util/StatsEvent$Builder;->writeInt(I)Landroid/util/StatsEvent$Builder;

    .line 526
    .line 527
    .line 528
    invoke-virtual {v14, v15}, Landroid/util/StatsEvent$Builder;->writeInt(I)Landroid/util/StatsEvent$Builder;

    .line 529
    .line 530
    .line 531
    invoke-virtual {v14, v2}, Landroid/util/StatsEvent$Builder;->writeInt(I)Landroid/util/StatsEvent$Builder;

    .line 532
    .line 533
    .line 534
    move-wide/from16 v5, v25

    .line 535
    .line 536
    invoke-virtual {v14, v5, v6}, Landroid/util/StatsEvent$Builder;->writeLong(J)Landroid/util/StatsEvent$Builder;

    .line 537
    .line 538
    .line 539
    invoke-virtual {v14, v5, v6}, Landroid/util/StatsEvent$Builder;->writeLong(J)Landroid/util/StatsEvent$Builder;

    .line 540
    .line 541
    .line 542
    invoke-virtual {v14, v10}, Landroid/util/StatsEvent$Builder;->writeInt(I)Landroid/util/StatsEvent$Builder;

    .line 543
    .line 544
    .line 545
    invoke-virtual {v14, v7}, Landroid/util/StatsEvent$Builder;->writeInt(I)Landroid/util/StatsEvent$Builder;

    .line 546
    .line 547
    .line 548
    invoke-virtual {v14, v8}, Landroid/util/StatsEvent$Builder;->writeInt(I)Landroid/util/StatsEvent$Builder;

    .line 549
    .line 550
    .line 551
    invoke-virtual {v14, v3}, Landroid/util/StatsEvent$Builder;->writeInt(I)Landroid/util/StatsEvent$Builder;

    .line 552
    .line 553
    .line 554
    invoke-virtual {v14, v9}, Landroid/util/StatsEvent$Builder;->writeInt(I)Landroid/util/StatsEvent$Builder;

    .line 555
    .line 556
    .line 557
    const/4 v13, 0x1

    .line 558
    invoke-virtual {v14, v13, v13}, Landroid/util/StatsEvent$Builder;->addBooleanAnnotation(BZ)Landroid/util/StatsEvent$Builder;

    .line 559
    .line 560
    .line 561
    const/4 v2, 0x0

    .line 562
    invoke-virtual {v14, v2}, Landroid/util/StatsEvent$Builder;->writeInt(I)Landroid/util/StatsEvent$Builder;

    .line 563
    .line 564
    .line 565
    invoke-virtual {v14, v2}, Landroid/util/StatsEvent$Builder;->writeInt(I)Landroid/util/StatsEvent$Builder;

    .line 566
    .line 567
    .line 568
    invoke-virtual {v14, v2}, Landroid/util/StatsEvent$Builder;->writeInt(I)Landroid/util/StatsEvent$Builder;

    .line 569
    .line 570
    .line 571
    invoke-virtual {v14, v2}, Landroid/util/StatsEvent$Builder;->writeInt(I)Landroid/util/StatsEvent$Builder;

    .line 572
    .line 573
    .line 574
    move/from16 v0, v31

    .line 575
    .line 576
    invoke-virtual {v14, v0}, Landroid/util/StatsEvent$Builder;->writeInt(I)Landroid/util/StatsEvent$Builder;

    .line 577
    .line 578
    .line 579
    invoke-virtual {v14, v1}, Landroid/util/StatsEvent$Builder;->writeString(Ljava/lang/String;)Landroid/util/StatsEvent$Builder;

    .line 580
    .line 581
    .line 582
    move/from16 v0, v18

    .line 583
    .line 584
    invoke-virtual {v14, v0}, Landroid/util/StatsEvent$Builder;->writeInt(I)Landroid/util/StatsEvent$Builder;

    .line 585
    .line 586
    .line 587
    const-wide/16 v5, -0x1

    .line 588
    .line 589
    invoke-virtual {v14, v5, v6}, Landroid/util/StatsEvent$Builder;->writeLong(J)Landroid/util/StatsEvent$Builder;

    .line 590
    .line 591
    .line 592
    invoke-virtual {v14, v5, v6}, Landroid/util/StatsEvent$Builder;->writeLong(J)Landroid/util/StatsEvent$Builder;

    .line 593
    .line 594
    .line 595
    invoke-virtual {v14, v5, v6}, Landroid/util/StatsEvent$Builder;->writeLong(J)Landroid/util/StatsEvent$Builder;

    .line 596
    .line 597
    .line 598
    invoke-virtual {v14, v5, v6}, Landroid/util/StatsEvent$Builder;->writeLong(J)Landroid/util/StatsEvent$Builder;

    .line 599
    .line 600
    .line 601
    invoke-virtual {v14, v5, v6}, Landroid/util/StatsEvent$Builder;->writeLong(J)Landroid/util/StatsEvent$Builder;

    .line 602
    .line 603
    .line 604
    invoke-virtual {v14, v5, v6}, Landroid/util/StatsEvent$Builder;->writeLong(J)Landroid/util/StatsEvent$Builder;

    .line 605
    .line 606
    .line 607
    invoke-virtual {v14, v5, v6}, Landroid/util/StatsEvent$Builder;->writeLong(J)Landroid/util/StatsEvent$Builder;

    .line 608
    .line 609
    .line 610
    invoke-virtual {v14, v5, v6}, Landroid/util/StatsEvent$Builder;->writeLong(J)Landroid/util/StatsEvent$Builder;

    .line 611
    .line 612
    .line 613
    invoke-virtual {v14, v5, v6}, Landroid/util/StatsEvent$Builder;->writeLong(J)Landroid/util/StatsEvent$Builder;

    .line 614
    .line 615
    .line 616
    move/from16 v0, v22

    .line 617
    .line 618
    invoke-virtual {v14, v0}, Landroid/util/StatsEvent$Builder;->writeInt(I)Landroid/util/StatsEvent$Builder;

    .line 619
    .line 620
    .line 621
    move/from16 v0, v28

    .line 622
    .line 623
    invoke-virtual {v14, v0}, Landroid/util/StatsEvent$Builder;->writeInt(I)Landroid/util/StatsEvent$Builder;

    .line 624
    .line 625
    .line 626
    move-wide/from16 v0, v29

    .line 627
    .line 628
    invoke-virtual {v14, v0, v1}, Landroid/util/StatsEvent$Builder;->writeLong(J)Landroid/util/StatsEvent$Builder;

    .line 629
    .line 630
    .line 631
    move-wide/from16 v0, v23

    .line 632
    .line 633
    invoke-virtual {v14, v0, v1}, Landroid/util/StatsEvent$Builder;->writeLong(J)Landroid/util/StatsEvent$Builder;

    .line 634
    .line 635
    .line 636
    invoke-virtual {v14, v5, v6}, Landroid/util/StatsEvent$Builder;->writeLong(J)Landroid/util/StatsEvent$Builder;

    .line 637
    .line 638
    .line 639
    invoke-virtual {v14, v5, v6}, Landroid/util/StatsEvent$Builder;->writeLong(J)Landroid/util/StatsEvent$Builder;

    .line 640
    .line 641
    .line 642
    move/from16 v0, p3

    .line 643
    .line 644
    invoke-virtual {v14, v0}, Landroid/util/StatsEvent$Builder;->writeInt(I)Landroid/util/StatsEvent$Builder;

    .line 645
    .line 646
    .line 647
    invoke-virtual {v14}, Landroid/util/StatsEvent$Builder;->usePooledBuffer()Landroid/util/StatsEvent$Builder;

    .line 648
    .line 649
    .line 650
    invoke-virtual {v14}, Landroid/util/StatsEvent$Builder;->build()Landroid/util/StatsEvent;

    .line 651
    .line 652
    .line 653
    move-result-object v0

    .line 654
    invoke-static {v0}, Landroid/util/StatsLog;->write(Landroid/util/StatsEvent;)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 655
    .line 656
    .line 657
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 658
    .line 659
    .line 660
    goto :goto_8

    .line 661
    :catchall_0
    move-exception v0

    .line 662
    move-object v1, v0

    .line 663
    :try_start_2
    invoke-static {}, Landroid/os/Trace;->endSection()V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 664
    .line 665
    .line 666
    goto :goto_7

    .line 667
    :catchall_1
    move-exception v0

    .line 668
    invoke-virtual {v1, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 669
    .line 670
    .line 671
    :goto_7
    throw v1

    .line 672
    :cond_1b
    :try_start_3
    monitor-exit v3
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_2

    .line 673
    iget-object v0, v0, Laeig;->a:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 674
    .line 675
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicInteger;->incrementAndGet()I

    .line 676
    .line 677
    .line 678
    :goto_8
    return-void

    .line 679
    :goto_9
    :try_start_4
    monitor-exit v3
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_2

    .line 680
    throw v0

    .line 681
    :catchall_2
    move-exception v0

    .line 682
    goto :goto_9
.end method
