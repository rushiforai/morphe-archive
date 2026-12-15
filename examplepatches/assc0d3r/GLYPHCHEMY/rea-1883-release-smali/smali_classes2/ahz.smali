.class public final Lahz;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Ljava/util/List;

.field private final b:Lzy;

.field private final c:I

.field private final d:Ladbd;

.field private final e:Lacjv;


# direct methods
.method public constructor <init>(Lzy;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lahz;->b:Lzy;

    .line 5
    .line 6
    sget-object p1, Laia;->a:Ladbe;

    .line 7
    .line 8
    invoke-virtual {p1}, Ladbe;->c()I

    .line 9
    .line 10
    .line 11
    move-result p1

    .line 12
    iput p1, p0, Lahz;->c:I

    .line 13
    .line 14
    sget-object p1, Ladbh;->a:Ladbh;

    .line 15
    .line 16
    new-instance v0, Ladbd;

    .line 17
    .line 18
    const/4 v1, 0x0

    .line 19
    invoke-direct {v0, v1, p1}, Ladbd;-><init>(ZLacyz;)V

    .line 20
    .line 21
    .line 22
    iput-object v0, p0, Lahz;->d:Ladbd;

    .line 23
    .line 24
    new-instance p1, Ljava/util/ArrayList;

    .line 25
    .line 26
    invoke-direct {p1}, Ljava/util/ArrayList;-><init>()V

    .line 27
    .line 28
    .line 29
    iput-object p1, p0, Lahz;->a:Ljava/util/List;

    .line 30
    .line 31
    new-instance p1, Lacjv;

    .line 32
    .line 33
    const/4 v0, 0x0

    .line 34
    invoke-direct {p1, p0, v0}, Lacjv;-><init>(Ljava/lang/Object;[B)V

    .line 35
    .line 36
    .line 37
    iput-object p1, p0, Lahz;->e:Lacjv;

    .line 38
    .line 39
    return-void
.end method


# virtual methods
.method public final a()V
    .locals 12

    .line 1
    iget-object v0, p0, Lahz;->a:Ljava/util/List;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    invoke-static {v0}, Lzws;->bd(Ljava/lang/Iterable;)Ljava/util/List;

    .line 5
    .line 6
    .line 7
    move-result-object v1

    .line 8
    invoke-interface {v0}, Ljava/util/List;->clear()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 9
    .line 10
    .line 11
    monitor-exit v0

    .line 12
    invoke-interface {v1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 13
    .line 14
    .line 15
    move-result-object v0

    .line 16
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 17
    .line 18
    .line 19
    move-result v1

    .line 20
    if-eqz v1, :cond_4

    .line 21
    .line 22
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 23
    .line 24
    .line 25
    move-result-object v1

    .line 26
    check-cast v1, Ladc;

    .line 27
    .line 28
    const-string v2, "InvokeInternalListeners"

    .line 29
    .line 30
    invoke-static {v2}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 31
    .line 32
    .line 33
    iget-object v2, v1, Ladc;->c:Ljava/util/List;

    .line 34
    .line 35
    invoke-interface {v2}, Ljava/util/Collection;->size()I

    .line 36
    .line 37
    .line 38
    move-result v3

    .line 39
    const/4 v4, 0x0

    .line 40
    move v5, v4

    .line 41
    :goto_1
    if-ge v5, v3, :cond_1

    .line 42
    .line 43
    invoke-interface {v2, v5}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 44
    .line 45
    .line 46
    move-result-object v6

    .line 47
    check-cast v6, Labf;

    .line 48
    .line 49
    iget-object v7, v1, Ladc;->d:Ljava/util/List;

    .line 50
    .line 51
    invoke-interface {v7}, Ljava/util/Collection;->size()I

    .line 52
    .line 53
    .line 54
    move-result v8

    .line 55
    move v9, v4

    .line 56
    :goto_2
    if-ge v9, v8, :cond_0

    .line 57
    .line 58
    invoke-interface {v7, v9}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 59
    .line 60
    .line 61
    move-result-object v10

    .line 62
    check-cast v10, Labc;

    .line 63
    .line 64
    invoke-interface {v6}, Labf;->b()Labd;

    .line 65
    .line 66
    .line 67
    move-result-object v11

    .line 68
    invoke-interface {v10, v11}, Labc;->a(Labd;)V

    .line 69
    .line 70
    .line 71
    add-int/lit8 v9, v9, 0x1

    .line 72
    .line 73
    goto :goto_2

    .line 74
    :cond_0
    add-int/lit8 v5, v5, 0x1

    .line 75
    .line 76
    goto :goto_1

    .line 77
    :cond_1
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 78
    .line 79
    .line 80
    const-string v1, "InvokeRequestListeners"

    .line 81
    .line 82
    invoke-static {v1}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 83
    .line 84
    .line 85
    invoke-interface {v2}, Ljava/util/Collection;->size()I

    .line 86
    .line 87
    .line 88
    move-result v1

    .line 89
    move v3, v4

    .line 90
    :goto_3
    if-ge v3, v1, :cond_3

    .line 91
    .line 92
    invoke-interface {v2, v3}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 93
    .line 94
    .line 95
    move-result-object v5

    .line 96
    check-cast v5, Labf;

    .line 97
    .line 98
    invoke-interface {v5}, Labf;->b()Labd;

    .line 99
    .line 100
    .line 101
    move-result-object v6

    .line 102
    iget-object v6, v6, Labd;->d:Ljava/util/List;

    .line 103
    .line 104
    invoke-interface {v6}, Ljava/util/Collection;->size()I

    .line 105
    .line 106
    .line 107
    move-result v6

    .line 108
    move v7, v4

    .line 109
    :goto_4
    if-ge v7, v6, :cond_2

    .line 110
    .line 111
    invoke-interface {v5}, Labf;->b()Labd;

    .line 112
    .line 113
    .line 114
    move-result-object v8

    .line 115
    iget-object v8, v8, Labd;->d:Ljava/util/List;

    .line 116
    .line 117
    invoke-interface {v8, v7}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 118
    .line 119
    .line 120
    move-result-object v8

    .line 121
    check-cast v8, Labc;

    .line 122
    .line 123
    invoke-interface {v5}, Labf;->b()Labd;

    .line 124
    .line 125
    .line 126
    move-result-object v9

    .line 127
    invoke-interface {v8, v9}, Labc;->a(Labd;)V

    .line 128
    .line 129
    .line 130
    add-int/lit8 v7, v7, 0x1

    .line 131
    .line 132
    goto :goto_4

    .line 133
    :cond_2
    add-int/lit8 v3, v3, 0x1

    .line 134
    .line 135
    goto :goto_3

    .line 136
    :cond_3
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 137
    .line 138
    .line 139
    goto :goto_0

    .line 140
    :cond_4
    iget-object p0, p0, Lahz;->b:Lzy;

    .line 141
    .line 142
    move-object v0, p0

    .line 143
    check-cast v0, Lade;

    .line 144
    .line 145
    iget-object v0, v0, Lade;->f:Ljava/lang/Object;

    .line 146
    .line 147
    monitor-enter v0

    .line 148
    :try_start_1
    invoke-static {p0}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 149
    .line 150
    .line 151
    check-cast p0, Lade;

    .line 152
    .line 153
    iget-object p0, p0, Lade;->a:Laej;

    .line 154
    .line 155
    invoke-interface {p0}, Laej;->h()V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 156
    .line 157
    .line 158
    monitor-exit v0

    .line 159
    return-void

    .line 160
    :catchall_0
    move-exception p0

    .line 161
    monitor-exit v0

    .line 162
    throw p0

    .line 163
    :catchall_1
    move-exception p0

    .line 164
    monitor-exit v0

    .line 165
    throw p0
.end method

.method public final b()V
    .locals 1

    .line 1
    iget-object p0, p0, Lahz;->b:Lzy;

    .line 2
    .line 3
    move-object v0, p0

    .line 4
    check-cast v0, Lade;

    .line 5
    .line 6
    iget-object v0, v0, Lade;->f:Ljava/lang/Object;

    .line 7
    .line 8
    monitor-enter v0

    .line 9
    :try_start_0
    invoke-static {p0}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 10
    .line 11
    .line 12
    check-cast p0, Lade;

    .line 13
    .line 14
    iget-object p0, p0, Lade;->a:Laej;

    .line 15
    .line 16
    invoke-interface {p0}, Laej;->j()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 17
    .line 18
    .line 19
    monitor-exit v0

    .line 20
    return-void

    .line 21
    :catchall_0
    move-exception p0

    .line 22
    monitor-exit v0

    .line 23
    throw p0
.end method

.method public final c(ZLjava/util/List;Ljava/util/Map;Ljava/util/Map;Ljava/util/Map;Ljava/util/List;)Z
    .locals 32

    move-object/from16 v1, p0

    move-object/from16 v2, p2

    move-object/from16 v6, p3

    move-object/from16 v7, p5

    const-string v0, "requests"

    invoke-static {v2, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v0, "defaultParameters"

    invoke-static {v6, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v0, "requiredParameters"

    invoke-static {v7, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 1
    iget-object v0, v1, Lahz;->d:Ladbd;

    invoke-virtual {v0}, Ladbd;->a()Z

    move-result v0

    if-eqz v0, :cond_0

    const-string v0, "Failed to submit "

    const-string v3, ": "

    const-string v4, " is closed."

    .line 2
    invoke-static {v1, v2, v0, v3, v4}, La;->cg(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    move-result-object v0

    const-string v1, "CXCP"

    .line 3
    invoke-static {v1, v0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    goto/16 :goto_29

    :cond_0
    const-string v0, "CXCP#buildCaptureSequence"

    .line 4
    :try_start_0
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    iget-object v0, v1, Lahz;->b:Lzy;

    iget-object v14, v1, Lahz;->e:Lacjv;

    const-string v3, "requests"

    .line 5
    invoke-static {v2, v3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v3, "defaultParameters"

    invoke-static {v6, v3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v3, "requiredParameters"

    invoke-static {v7, v3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v3, "sequenceListener"

    invoke-static {v14, v3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    new-instance v15, Ljava/util/ArrayList;

    .line 6
    invoke-interface {v2}, Ljava/util/List;->size()I

    move-result v3

    invoke-direct {v15, v3}, Ljava/util/ArrayList;-><init>(I)V

    new-instance v3, Ljava/util/ArrayList;

    .line 7
    invoke-interface {v2}, Ljava/util/List;->size()I

    move-result v4

    invoke-direct {v3, v4}, Ljava/util/ArrayList;-><init>(I)V

    .line 8
    new-instance v4, Landroid/util/ArrayMap;

    invoke-direct {v4}, Landroid/util/ArrayMap;-><init>()V

    new-instance v5, Landroid/util/ArrayMap;

    .line 9
    invoke-direct {v5}, Landroid/util/ArrayMap;-><init>()V

    new-instance v8, Landroid/util/ArrayMap;

    .line 10
    invoke-direct {v8}, Landroid/util/ArrayMap;-><init>()V

    move-object v9, v0

    check-cast v9, Lade;

    iget-object v9, v9, Lade;->a:Laej;

    .line 11
    invoke-interface {v2}, Ljava/util/Collection;->isEmpty()Z

    move-result v10

    if-nez v10, :cond_68

    instance-of v10, v9, Labp;

    move-object/from16 v20, v14

    const/16 v25, 0x0

    if-eqz v10, :cond_14

    .line 12
    invoke-interface {v2}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object v10

    move-object/from16 v11, v25

    move-object v12, v11

    :goto_0
    invoke-interface {v10}, Ljava/util/Iterator;->hasNext()Z

    move-result v19

    if-eqz v19, :cond_14

    invoke-interface {v10}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v19

    move-object/from16 v13, v19

    check-cast v13, Labd;

    iget-object v13, v13, Labd;->a:Ljava/util/List;

    .line 13
    instance-of v14, v13, Ljava/util/Collection;

    if-eqz v14, :cond_1

    invoke-interface {v13}, Ljava/util/Collection;->isEmpty()Z

    move-result v14

    if-nez v14, :cond_7

    .line 14
    :cond_1
    invoke-interface {v13}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    move-result-object v14

    :goto_1
    invoke-interface {v14}, Ljava/util/Iterator;->hasNext()Z

    move-result v19

    if-eqz v19, :cond_7

    invoke-interface {v14}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v19

    move-object/from16 v23, v3

    move-object/from16 v3, v19

    check-cast v3, Labm;

    iget v3, v3, Labm;->a:I

    move-object v3, v0

    check-cast v3, Lade;

    iget-object v3, v3, Lade;->d:Labl;

    check-cast v3, Laih;

    iget-object v3, v3, Laih;->n:Ljava/util/List;

    move-object/from16 v19, v10

    .line 15
    instance-of v10, v3, Ljava/util/Collection;

    if-eqz v10, :cond_2

    invoke-interface {v3}, Ljava/util/Collection;->isEmpty()Z

    move-result v10

    if-nez v10, :cond_6

    .line 16
    :cond_2
    invoke-interface {v3}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    move-result-object v3

    :goto_2
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    move-result v10

    if-eqz v10, :cond_6

    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v10

    check-cast v10, Laig;

    move-object/from16 v24, v3

    iget-object v3, v10, Laig;->h:Laay;

    if-nez v3, :cond_3

    move-object v3, v14

    move-object/from16 v26, v15

    goto :goto_3

    :cond_3
    iget-wide v1, v3, Laay;->a:J

    move-object v3, v14

    move-object/from16 v26, v15

    const-wide/16 v14, 0x1

    invoke-static {v1, v2, v14, v15}, La;->q(JJ)Z

    move-result v1

    if-nez v1, :cond_4

    :goto_3
    iget-object v1, v10, Laig;->j:Laaz;

    if-eqz v1, :cond_4

    iget-wide v1, v1, Laaz;->a:J

    const-wide/16 v14, 0x0

    invoke-static {v1, v2, v14, v15}, La;->q(JJ)Z

    move-result v1

    if-eqz v1, :cond_5

    :cond_4
    const/4 v1, 0x1

    goto :goto_4

    :cond_5
    move-object v14, v3

    move-object/from16 v3, v24

    move-object/from16 v15, v26

    goto :goto_2

    :cond_6
    move-object v3, v14

    move-object/from16 v26, v15

    move-object v14, v3

    move-object/from16 v10, v19

    move-object/from16 v3, v23

    move-object/from16 v15, v26

    goto :goto_1

    :cond_7
    move-object/from16 v23, v3

    move-object/from16 v19, v10

    move-object/from16 v26, v15

    const/4 v1, 0x0

    .line 17
    :goto_4
    invoke-static {v1}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    move-result-object v1

    const/16 v2, 0x2e

    if-eqz v12, :cond_8

    .line 18
    invoke-static {v12, v1}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    move-result v3

    if-nez v3, :cond_8

    const-string v3, "The previous high speed request and the current high speed request must both have a preview stream use case or hint. Previous request contains preview stream use case or hint: "

    const-string v10, ". Current request contains preview stream use case or hint: "

    .line 19
    invoke-static {v2, v1, v12, v3, v10}, La;->cr(BLjava/lang/Object;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    move-result-object v3

    const-string v10, "CXCP"

    .line 20
    invoke-static {v10, v3}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 21
    :cond_8
    instance-of v3, v13, Ljava/util/Collection;

    if-eqz v3, :cond_9

    invoke-interface {v13}, Ljava/util/Collection;->isEmpty()Z

    move-result v3

    if-nez v3, :cond_f

    .line 22
    :cond_9
    invoke-interface {v13}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    move-result-object v3

    :goto_5
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    move-result v10

    if-eqz v10, :cond_f

    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v10

    check-cast v10, Labm;

    iget v10, v10, Labm;->a:I

    move-object v10, v0

    check-cast v10, Lade;

    iget-object v10, v10, Lade;->d:Labl;

    check-cast v10, Laih;

    iget-object v10, v10, Laih;->n:Ljava/util/List;

    .line 23
    instance-of v12, v10, Ljava/util/Collection;

    if-eqz v12, :cond_a

    invoke-interface {v10}, Ljava/util/Collection;->isEmpty()Z

    move-result v12

    if-nez v12, :cond_e

    .line 24
    :cond_a
    invoke-interface {v10}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    move-result-object v10

    :goto_6
    invoke-interface {v10}, Ljava/util/Iterator;->hasNext()Z

    move-result v12

    if-eqz v12, :cond_e

    invoke-interface {v10}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v12

    check-cast v12, Laig;

    iget-object v13, v12, Laig;->h:Laay;

    if-eqz v13, :cond_b

    iget-wide v13, v13, Laay;->a:J

    move-object/from16 v24, v3

    const-wide/16 v2, 0x3

    invoke-static {v13, v14, v2, v3}, La;->q(JJ)Z

    move-result v13

    if-nez v13, :cond_c

    goto :goto_7

    :cond_b
    move-object/from16 v24, v3

    :goto_7
    iget-object v2, v12, Laig;->j:Laaz;

    if-eqz v2, :cond_d

    iget-wide v2, v2, Laaz;->a:J

    const-wide/16 v12, 0x1

    invoke-static {v2, v3, v12, v13}, La;->q(JJ)Z

    move-result v2

    if-eqz v2, :cond_d

    :cond_c
    const/4 v2, 0x1

    goto :goto_8

    :cond_d
    move-object/from16 v3, v24

    goto :goto_6

    :cond_e
    move-object/from16 v24, v3

    move-object/from16 v3, v24

    goto :goto_5

    :cond_f
    const/4 v2, 0x0

    .line 25
    :goto_8
    invoke-static {v2}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    move-result-object v2

    if-eqz v11, :cond_10

    .line 26
    invoke-static {v11, v2}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    move-result v3

    if-nez v3, :cond_10

    const-string v3, "The previous high speed request and the current high speed request do not have the same video stream use case. Previous request contains video stream use case: "

    const-string v10, ". Current request contains video stream use case: "

    const/16 v15, 0x2e

    .line 27
    invoke-static {v15, v2, v11, v3, v10}, La;->cr(BLjava/lang/Object;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    move-result-object v3

    const-string v10, "CXCP"

    .line 28
    invoke-static {v10, v3}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    :cond_10
    move-object v3, v0

    check-cast v3, Lade;

    iget-object v3, v3, Lade;->d:Labl;

    check-cast v3, Laih;

    iget-object v3, v3, Laih;->n:Ljava/util/List;

    .line 29
    instance-of v10, v3, Ljava/util/Collection;

    if-eqz v10, :cond_11

    invoke-interface {v3}, Ljava/util/Collection;->isEmpty()Z

    move-result v10

    if-nez v10, :cond_13

    .line 30
    :cond_11
    invoke-interface {v3}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    move-result-object v3

    :goto_9
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    move-result v10

    if-eqz v10, :cond_13

    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v10

    check-cast v10, Laig;

    .line 31
    invoke-virtual {v10}, Laig;->b()Z

    move-result v10

    if-nez v10, :cond_12

    .line 32
    check-cast v0, Lade;

    iget-object v0, v0, Lade;->d:Labl;

    check-cast v0, Laih;

    iget-object v0, v0, Laih;->n:Ljava/util/List;

    .line 33
    const-string v1, "HIGH_SPEED CameraGraph must only contain Preview and/or Video streams. Configured outputs are "

    invoke-static {v0}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    move-result-object v0

    invoke-virtual {v1, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v0

    const-string v1, "CXCP"

    .line 34
    invoke-static {v1, v0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    goto/16 :goto_15

    :cond_12
    goto :goto_9

    :cond_13
    move-object v12, v1

    move-object v11, v2

    move-object/from16 v10, v19

    move-object/from16 v3, v23

    move-object/from16 v15, v26

    goto/16 :goto_0

    :cond_14
    move-object/from16 v23, v3

    move-object/from16 v26, v15

    .line 35
    invoke-interface/range {p2 .. p2}, Ljava/util/Collection;->isEmpty()Z

    move-result v1

    if-nez v1, :cond_67

    .line 36
    invoke-interface/range {p2 .. p2}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object v1

    :goto_a
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    move-result v2

    if-eqz v2, :cond_18

    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v2

    check-cast v2, Labd;

    iget-object v2, v2, Labd;->a:Ljava/util/List;

    .line 37
    invoke-interface {v2}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object v2

    :goto_b
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    move-result v3

    if-eqz v3, :cond_17

    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v3

    check-cast v3, Labm;

    iget v3, v3, Labm;->a:I

    new-instance v10, Labm;

    invoke-direct {v10, v3}, Labm;-><init>(I)V

    .line 38
    invoke-interface {v8, v10}, Ljava/util/Map;->containsKey(Ljava/lang/Object;)Z

    move-result v10

    if-nez v10, :cond_16

    move-object v10, v0

    check-cast v10, Lade;

    iget-object v10, v10, Lade;->b:Ljava/util/Map;

    new-instance v11, Labm;

    invoke-direct {v11, v3}, Labm;-><init>(I)V

    .line 39
    invoke-interface {v10, v11}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v10

    .line 40
    check-cast v10, Landroid/view/Surface;

    if-eqz v10, :cond_28

    new-instance v11, Labm;

    invoke-direct {v11, v3}, Labm;-><init>(I)V

    .line 41
    invoke-interface {v4, v10, v11}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    new-instance v11, Labm;

    invoke-direct {v11, v3}, Labm;-><init>(I)V

    .line 42
    invoke-interface {v8, v11, v10}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    move-object v10, v0

    check-cast v10, Lade;

    iget-object v10, v10, Lade;->d:Labl;

    .line 43
    invoke-static {v10, v3}, Ljz;->L(Labl;I)Lzt;

    move-result-object v3

    if-eqz v3, :cond_15

    .line 44
    iget-object v3, v3, Lzt;->b:Ljava/util/List;

    .line 45
    invoke-interface {v3}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object v3

    :goto_c
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    move-result v10

    if-eqz v10, :cond_16

    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v10

    check-cast v10, Laig;

    move-object v11, v0

    check-cast v11, Lade;

    iget-object v11, v11, Lade;->c:Ljava/util/Map;

    iget v10, v10, Laig;->a:I

    new-instance v12, Laap;

    invoke-direct {v12, v10}, Laap;-><init>(I)V

    .line 46
    invoke-interface {v11, v12}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v11

    check-cast v11, Landroid/view/Surface;

    if-eqz v11, :cond_28

    new-instance v12, Laap;

    invoke-direct {v12, v10}, Laap;-><init>(I)V

    .line 47
    invoke-interface {v5, v11, v12}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    goto :goto_c

    .line 48
    :cond_15
    new-instance v0, Ljava/lang/IllegalStateException;

    const-string v1, "Required value was null."

    .line 49
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    throw v0

    :cond_16
    goto :goto_b

    :cond_17
    goto/16 :goto_a

    .line 50
    :cond_18
    invoke-interface/range {p2 .. p2}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object v1

    :goto_d
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    move-result v2

    if-eqz v2, :cond_35

    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v2

    move-object v10, v2

    check-cast v10, Labd;

    .line 51
    invoke-static {v10}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    iget-object v2, v10, Labd;->e:Labh;

    if-eqz v2, :cond_19

    iget v2, v2, Labh;->a:I

    goto :goto_e

    :cond_19
    const/4 v2, 0x1

    :goto_e
    iget-object v3, v10, Labd;->f:Laal;

    if-eqz v3, :cond_1b

    iget-object v11, v3, Laal;->b:Laad;

    const-class v12, Landroid/hardware/camera2/TotalCaptureResult;

    .line 52
    invoke-interface {v11, v12}, Lakd;->k(Ljava/lang/Class;)Ljava/lang/Object;

    move-result-object v12

    .line 53
    check-cast v12, Landroid/hardware/camera2/TotalCaptureResult;

    if-eqz v12, :cond_1a

    .line 54
    invoke-interface {v9}, Laej;->c()Laek;

    move-result-object v11

    .line 55
    invoke-interface {v11, v12}, Laek;->b(Landroid/hardware/camera2/TotalCaptureResult;)Landroid/hardware/camera2/CaptureRequest$Builder;

    move-result-object v11

    goto :goto_f

    .line 56
    :cond_1a
    const-string v0, "Failed to unwrap FrameInfo "

    const-string v1, " as TotalCaptureResult"

    .line 57
    invoke-static {v11, v0, v1}, La;->ce(Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    move-result-object v0

    new-instance v1, Ljava/lang/IllegalStateException;

    .line 58
    invoke-direct {v1, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    throw v1

    .line 59
    :cond_1b
    invoke-interface {v9}, Laej;->c()Laek;

    move-result-object v11

    .line 60
    invoke-interface {v11, v2}, Laek;->a(I)Landroid/hardware/camera2/CaptureRequest$Builder;

    move-result-object v11

    :goto_f
    if-nez v11, :cond_1d

    const/16 v11, 0x21

    if-eqz v3, :cond_1c

    .line 61
    iget-object v2, v3, Laal;->b:Laad;

    new-instance v12, Ljava/lang/StringBuilder;

    .line 62
    invoke-direct {v12}, Ljava/lang/StringBuilder;-><init>()V

    const-string v13, "Failed to create a ReprocessingCaptureRequest.Builder from "

    invoke-virtual {v12, v13}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v12, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    invoke-virtual {v12, v11}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    invoke-virtual {v12}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v2

    const-string v11, "CXCP"

    .line 63
    invoke-static {v11, v2}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I

    goto :goto_10

    .line 64
    :cond_1c
    invoke-static {v2}, Labh;->b(I)Ljava/lang/String;

    move-result-object v2

    new-instance v12, Ljava/lang/StringBuilder;

    invoke-direct {v12}, Ljava/lang/StringBuilder;-><init>()V

    const-string v13, "Failed to create a CaptureRequest.Builder from "

    invoke-virtual {v12, v13}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v12, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v12, v11}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    invoke-virtual {v12}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v2

    const-string v11, "CXCP"

    .line 65
    invoke-static {v11, v2}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I

    :goto_10
    move-object/from16 v11, v25

    :cond_1d
    if-eqz v11, :cond_28

    .line 66
    sget-object v2, Lael;->a:Laka;

    sget-object v2, Lael;->b:Laka;

    invoke-interface {v7, v2}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v12

    if-nez v12, :cond_1e

    .line 67
    invoke-interface {v6, v2}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v12

    .line 68
    :cond_1e
    invoke-virtual {v11, v12}, Landroid/hardware/camera2/CaptureRequest$Builder;->setTag(Ljava/lang/Object;)V

    iget-object v2, v10, Labd;->a:Ljava/util/List;

    .line 69
    invoke-interface {v2}, Ljava/util/Collection;->size()I

    move-result v12

    const/4 v13, 0x0

    const/4 v14, 0x0

    :goto_11
    if-ge v13, v12, :cond_20

    .line 70
    invoke-interface {v2, v13}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v15

    invoke-virtual {v8, v15}, Landroid/util/ArrayMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v15

    check-cast v15, Landroid/view/Surface;

    if-eqz v15, :cond_1f

    .line 71
    invoke-virtual {v11, v15}, Landroid/hardware/camera2/CaptureRequest$Builder;->addTarget(Landroid/view/Surface;)V

    const/4 v14, 0x1

    :cond_1f
    add-int/lit8 v13, v13, 0x1

    goto :goto_11

    :cond_20
    if-eqz v14, :cond_34

    if-eqz v3, :cond_24

    move-object v12, v0

    check-cast v12, Lade;

    iget-object v12, v12, Lade;->i:Laji;

    if-nez v12, :cond_21

    const-string v0, "Failed to queue request to ImageWriter - No ImageWriter available!"

    const-string v1, "CXCP"

    .line 72
    invoke-static {v1, v0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    goto/16 :goto_15

    :cond_21
    iget-object v3, v3, Laal;->a:Lajz;

    move-object v13, v0

    check-cast v13, Lade;

    iget-object v13, v13, Lade;->f:Ljava/lang/Object;

    monitor-enter v13
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_d

    :try_start_1
    move-object v14, v0

    check-cast v14, Lade;

    iget-boolean v14, v14, Lade;->g:Z

    if-eqz v14, :cond_22

    const-string v1, "CXCP"

    new-instance v2, Ljava/lang/StringBuilder;

    .line 73
    invoke-direct {v2}, Ljava/lang/StringBuilder;-><init>()V

    invoke-virtual {v2, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    const-string v0, " disconnected. "

    invoke-virtual {v2, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v2, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    const-string v0, " can\'t be queued to "

    invoke-virtual {v2, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v2, v12}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v0

    .line 74
    invoke-static {v1, v0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 75
    :try_start_2
    monitor-exit v13

    goto/16 :goto_15

    :cond_22
    monitor-exit v13

    .line 76
    invoke-static {v3}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    invoke-static {v12}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_d

    :try_start_3
    const-class v13, Landroid/media/Image;

    .line 77
    invoke-interface {v3, v13}, Lakd;->k(Ljava/lang/Class;)Ljava/lang/Object;

    move-result-object v13

    .line 78
    check-cast v13, Landroid/media/Image;

    if-nez v13, :cond_23

    const-string v0, "CXCP"

    new-instance v1, Ljava/lang/StringBuilder;

    .line 79
    invoke-direct {v1}, Ljava/lang/StringBuilder;-><init>()V

    const-string v2, "Failed to unwrap image wrapper "

    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v1, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v1

    .line 80
    invoke-static {v0, v1}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    goto :goto_12

    .line 81
    :cond_23
    iget-object v14, v12, Laji;->a:Landroid/media/ImageWriter;

    .line 82
    invoke-virtual {v14, v13}, Landroid/media/ImageWriter;->queueInputImage(Landroid/media/Image;)V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    :try_start_4
    iget-object v3, v10, Labd;->b:Ljava/util/Map;

    .line 83
    invoke-static {v11, v3}, Ljz;->O(Landroid/hardware/camera2/CaptureRequest$Builder;Ljava/util/Map;)V

    move-object/from16 v19, v1

    move-object/from16 v24, v4

    goto/16 :goto_14

    :catchall_0
    move-exception v0

    .line 84
    invoke-virtual {v0}, Ljava/lang/Throwable;->getMessage()Ljava/lang/String;

    move-result-object v0

    new-instance v1, Ljava/lang/StringBuilder;

    .line 85
    invoke-direct {v1}, Ljava/lang/StringBuilder;-><init>()V

    const-string v2, "Failed to queue image to "

    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v1, v12}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    const-string v2, " due to error "

    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const-string v0, ". Ignoring failure and closing "

    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v1, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v0

    const-string v1, "CXCP"

    .line 86
    invoke-static {v1, v0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 87
    invoke-interface {v3}, Lajz;->close()V

    .line 88
    :goto_12
    invoke-static {v3}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    invoke-static {v12}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    goto/16 :goto_15

    :catchall_1
    move-exception v0

    .line 89
    monitor-exit v13

    throw v0

    .line 90
    :cond_24
    invoke-static {v11, v6}, Ljz;->O(Landroid/hardware/camera2/CaptureRequest$Builder;Ljava/util/Map;)V

    move-object/from16 v13, p4

    .line 91
    invoke-static {v11, v13}, Ljz;->O(Landroid/hardware/camera2/CaptureRequest$Builder;Ljava/util/Map;)V

    iget-object v3, v10, Labd;->b:Ljava/util/Map;

    .line 92
    invoke-static {v11, v3}, Ljz;->O(Landroid/hardware/camera2/CaptureRequest$Builder;Ljava/util/Map;)V

    new-instance v12, Ljava/util/LinkedHashMap;

    .line 93
    invoke-direct {v12}, Ljava/util/LinkedHashMap;-><init>()V

    .line 94
    invoke-interface {v7}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    move-result-object v14

    invoke-interface {v14}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    move-result-object v14

    :goto_13
    invoke-interface {v14}, Ljava/util/Iterator;->hasNext()Z

    move-result v15

    if-eqz v15, :cond_27

    invoke-interface {v14}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v15

    check-cast v15, Ljava/util/Map$Entry;

    move-object/from16 v19, v1

    .line 95
    invoke-interface {v15}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    move-result-object v1

    move-object/from16 v24, v4

    .line 96
    instance-of v4, v1, Landroid/hardware/camera2/CaptureRequest$Key;

    if-eqz v4, :cond_25

    sget v4, Lyz;->a:I

    sget-object v4, Lyy;->a:Ljava/util/Set;

    invoke-interface {v4, v1}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    move-result v4

    if-eqz v4, :cond_25

    .line 97
    invoke-interface {v6, v1}, Ljava/util/Map;->containsKey(Ljava/lang/Object;)Z

    move-result v4

    if-nez v4, :cond_26

    .line 98
    invoke-interface {v3, v1}, Ljava/util/Map;->containsKey(Ljava/lang/Object;)Z

    move-result v1

    if-nez v1, :cond_26

    .line 99
    :cond_25
    invoke-interface {v15}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    move-result-object v1

    invoke-interface {v15}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    move-result-object v4

    invoke-virtual {v12, v1, v4}, Ljava/util/LinkedHashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    :cond_26
    move-object/from16 v1, v19

    move-object/from16 v4, v24

    goto :goto_13

    :cond_27
    move-object/from16 v19, v1

    move-object/from16 v24, v4

    .line 100
    invoke-static {v11, v12}, Ljz;->O(Landroid/hardware/camera2/CaptureRequest$Builder;Ljava/util/Map;)V

    .line 101
    :goto_14
    sget-object v1, Ladf;->c:Ladbf;

    .line 102
    invoke-virtual {v1}, Ladbf;->c()J

    move-result-wide v3

    .line 103
    invoke-virtual {v11}, Landroid/hardware/camera2/CaptureRequest$Builder;->build()Landroid/hardware/camera2/CaptureRequest;

    move-result-object v1

    const-string v11, "build(...)"

    invoke-static {v1, v11}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    instance-of v11, v9, Labp;

    if-eqz v11, :cond_33

    .line 104
    move-object v11, v9

    check-cast v11, Labp;

    .line 105
    invoke-virtual {v11, v1}, Labp;->l(Landroid/hardware/camera2/CaptureRequest;)Ljava/util/List;

    move-result-object v1

    if-nez v1, :cond_29

    :cond_28
    :goto_15
    move-object/from16 v14, v25

    goto/16 :goto_1c

    .line 106
    :cond_29
    instance-of v11, v2, Ljava/util/Collection;

    if-eqz v11, :cond_2a

    invoke-interface {v2}, Ljava/util/Collection;->isEmpty()Z

    move-result v11

    if-nez v11, :cond_32

    .line 107
    :cond_2a
    invoke-interface {v2}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    move-result-object v2

    :goto_16
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    move-result v11

    if-eqz v11, :cond_32

    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v11

    check-cast v11, Labm;

    iget v11, v11, Labm;->a:I

    move-object v11, v0

    check-cast v11, Lade;

    iget-object v11, v11, Lade;->d:Labl;

    check-cast v11, Laih;

    iget-object v11, v11, Laih;->n:Ljava/util/List;

    .line 108
    instance-of v12, v11, Ljava/util/Collection;

    if-eqz v12, :cond_2b

    invoke-interface {v11}, Ljava/util/Collection;->isEmpty()Z

    move-result v12

    if-nez v12, :cond_31

    .line 109
    :cond_2b
    invoke-interface {v11}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    move-result-object v11

    :goto_17
    invoke-interface {v11}, Ljava/util/Iterator;->hasNext()Z

    move-result v12

    if-eqz v12, :cond_31

    invoke-interface {v11}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v12

    check-cast v12, Laig;

    iget-object v14, v12, Laig;->h:Laay;

    if-eqz v14, :cond_2c

    iget-wide v14, v14, Laay;->a:J

    move-wide/from16 v27, v3

    move-object v4, v2

    const-wide/16 v2, 0x3

    invoke-static {v14, v15, v2, v3}, La;->q(JJ)Z

    move-result v14

    if-nez v14, :cond_2e

    goto :goto_18

    :cond_2c
    move-wide/from16 v27, v3

    move-object v4, v2

    :goto_18
    iget-object v12, v12, Laig;->j:Laaz;

    if-nez v12, :cond_2d

    move-object/from16 v2, v23

    move-object/from16 v21, v24

    move-object/from16 v22, v5

    move-object v3, v9

    move-object/from16 v7, v26

    move-wide/from16 v5, v27

    goto/16 :goto_1a

    :cond_2d
    iget-wide v14, v12, Laaz;->a:J

    const-wide/16 v2, 0x1

    invoke-static {v14, v15, v2, v3}, La;->q(JJ)Z

    move-result v12

    if-eqz v12, :cond_30

    .line 110
    :cond_2e
    invoke-interface {v1}, Ljava/util/Collection;->size()I

    move-result v14

    const/4 v15, 0x0

    :goto_19
    if-ge v15, v14, :cond_2f

    new-instance v3, Laeg;

    .line 111
    invoke-interface {v1, v15}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v2

    check-cast v2, Landroid/hardware/camera2/CaptureRequest;

    move-object v4, v9

    move-wide/from16 v11, v27

    move/from16 v9, p1

    move-object/from16 v29, v5

    move-object v5, v2

    move-object/from16 v2, v23

    move-object/from16 v22, v29

    move-object/from16 v21, v24

    .line 112
    invoke-direct/range {v3 .. v12}, Laeg;-><init>(Laej;Landroid/hardware/camera2/CaptureRequest;Ljava/util/Map;Ljava/util/Map;Ljava/util/Map;ZLabd;J)V

    move-object v5, v4

    move-object v4, v3

    move-object v3, v5

    move-wide v5, v11

    .line 113
    invoke-interface {v1, v15}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v7

    invoke-virtual {v2, v7}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    move-object/from16 v7, v26

    .line 114
    invoke-virtual {v7, v4}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    add-int/lit8 v15, v15, 0x1

    move-object v9, v3

    move-wide/from16 v27, v5

    move-object/from16 v26, v7

    move-object/from16 v5, v22

    move-object/from16 v6, p3

    move-object/from16 v7, p5

    move-object/from16 v23, v2

    move-object/from16 v24, v21

    goto :goto_19

    :cond_2f
    move-object/from16 v22, v5

    move-object/from16 v21, v24

    move-object/from16 v2, v23

    move-object v4, v9

    move-object/from16 v15, v26

    goto/16 :goto_1b

    :cond_30
    move-object/from16 v21, v24

    move-object/from16 v2, v23

    move-object/from16 v22, v5

    move-object/from16 v7, v26

    move-wide/from16 v5, v27

    move-object v3, v9

    :goto_1a
    move-object/from16 v23, v2

    move-object v9, v3

    move-object v2, v4

    move-wide v3, v5

    move-object/from16 v26, v7

    move-object/from16 v24, v21

    move-object/from16 v5, v22

    move-object/from16 v6, p3

    move-object/from16 v7, p5

    goto/16 :goto_17

    :cond_31
    move-object/from16 v22, v5

    move-object/from16 v21, v24

    move-object/from16 v7, v26

    move-wide v5, v3

    move-object v3, v9

    move-object v4, v2

    move-object/from16 v2, v23

    move-object/from16 v23, v2

    move-object v9, v3

    move-object v2, v4

    move-wide v3, v5

    move-object/from16 v26, v7

    move-object/from16 v24, v21

    move-object/from16 v5, v22

    move-object/from16 v6, p3

    move-object/from16 v7, p5

    goto/16 :goto_16

    :cond_32
    move-object/from16 v22, v5

    move-object/from16 v2, v23

    move-object/from16 v21, v24

    move-object/from16 v7, v26

    move-wide v5, v3

    move-object v4, v9

    .line 115
    new-instance v3, Laeg;

    const/4 v14, 0x0

    .line 116
    invoke-interface {v1, v14}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v9

    check-cast v9, Landroid/hardware/camera2/CaptureRequest;

    move-wide v11, v5

    move-object v15, v7

    move-object v5, v9

    move/from16 v9, p1

    move-object/from16 v6, p3

    move-object/from16 v7, p5

    .line 117
    invoke-direct/range {v3 .. v12}, Laeg;-><init>(Laej;Landroid/hardware/camera2/CaptureRequest;Ljava/util/Map;Ljava/util/Map;Ljava/util/Map;ZLabd;J)V

    .line 118
    invoke-interface {v1, v14}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v1

    invoke-virtual {v2, v1}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 119
    invoke-virtual {v15, v3}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    goto :goto_1b

    :cond_33
    move-wide v11, v3

    move-object/from16 v22, v5

    move-object v4, v9

    move-object/from16 v2, v23

    move-object/from16 v21, v24

    move-object/from16 v15, v26

    .line 120
    new-instance v3, Laeg;

    move/from16 v9, p1

    move-object/from16 v6, p3

    move-object/from16 v7, p5

    move-object v5, v1

    .line 121
    invoke-direct/range {v3 .. v12}, Laeg;-><init>(Laej;Landroid/hardware/camera2/CaptureRequest;Ljava/util/Map;Ljava/util/Map;Ljava/util/Map;ZLabd;J)V

    .line 122
    invoke-virtual {v2, v5}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 123
    invoke-virtual {v15, v3}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    :goto_1b
    move-object/from16 v6, p3

    move-object/from16 v7, p5

    move-object/from16 v23, v2

    move-object v9, v4

    move-object/from16 v26, v15

    move-object/from16 v1, v19

    move-object/from16 v4, v21

    move-object/from16 v5, v22

    goto/16 :goto_d

    .line 124
    :cond_34
    const-string v0, "Check failed."

    new-instance v1, Ljava/lang/IllegalStateException;

    .line 125
    invoke-direct {v1, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    throw v1

    :cond_35
    move-object/from16 v21, v4

    move-object/from16 v22, v5

    move-object/from16 v2, v23

    move-object/from16 v15, v26

    .line 126
    new-instance v14, Ladc;

    move-object v1, v0

    check-cast v1, Lade;

    iget-object v1, v1, Lade;->a:Laej;

    invoke-interface {v1}, Laej;->c()Laek;

    move-result-object v1

    check-cast v1, Labq;

    iget-object v1, v1, Labq;->a:Ljava/lang/String;

    move-object v3, v0

    check-cast v3, Lade;

    iget-object v3, v3, Lade;->d:Labl;

    check-cast v0, Lade;

    iget-object v0, v0, Lade;->j:Ljz;

    move/from16 v16, p1

    move-object/from16 v19, p6

    move-object/from16 v24, v0

    move-object/from16 v17, v2

    move-object/from16 v23, v3

    move-object/from16 v18, v15

    move-object v15, v1

    .line 127
    invoke-direct/range {v14 .. v24}, Ladc;-><init>(Ljava/lang/String;ZLjava/util/List;Ljava/util/List;Ljava/util/List;Lacjv;Ljava/util/Map;Ljava/util/Map;Labl;Ljz;)V
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_d

    .line 128
    :goto_1c
    invoke-static {}, Landroid/os/Trace;->endSection()V

    if-nez v14, :cond_3c

    move-object/from16 v2, p2

    .line 129
    instance-of v0, v2, Ljava/util/Collection;

    if-eqz v0, :cond_36

    invoke-interface {v2}, Ljava/util/Collection;->isEmpty()Z

    move-result v0

    if-nez v0, :cond_3b

    .line 130
    :cond_36
    invoke-interface {v2}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    move-result-object v0

    :goto_1d
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    move-result v1

    if-eqz v1, :cond_3b

    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v1

    check-cast v1, Labd;

    iget-object v1, v1, Labd;->f:Laal;

    if-eqz v1, :cond_3a

    .line 131
    invoke-interface {v2}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object v0

    :goto_1e
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    move-result v1

    if-eqz v1, :cond_39

    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v1

    check-cast v1, Labd;

    iget-object v2, v1, Labd;->f:Laal;

    if-eqz v2, :cond_37

    iget-object v2, v2, Laal;->a:Lajz;

    .line 132
    invoke-interface {v2}, Lajz;->close()V

    :cond_37
    iget-object v2, v1, Labd;->d:Ljava/util/List;

    .line 133
    invoke-interface {v2}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object v2

    :goto_1f
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    move-result v3

    if-eqz v3, :cond_38

    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v3

    check-cast v3, Labc;

    .line 134
    invoke-interface {v3, v1}, Labc;->a(Labd;)V

    goto :goto_1f

    :cond_38
    goto :goto_1e

    :cond_39
    const/4 v13, 0x1

    return v13

    :cond_3a
    goto :goto_1d

    .line 135
    :cond_3b
    const-string v0, "Failed to submit "

    const-string v1, ": "

    const-string v3, " failed to build CaptureSequence."

    move-object/from16 v4, p0

    .line 136
    invoke-static {v4, v2, v0, v1, v3}, La;->cg(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    move-result-object v0

    const-string v1, "CXCP"

    .line 137
    invoke-static {v1, v0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    goto/16 :goto_29

    :cond_3c
    move-object/from16 v4, p0

    move-object/from16 v2, p2

    .line 138
    iget-object v0, v4, Lahz;->d:Ladbd;

    .line 139
    invoke-virtual {v0}, Ladbd;->a()Z

    move-result v0

    if-nez v0, :cond_65

    iget-boolean v0, v14, Ladc;->a:Z

    if-nez v0, :cond_3d

    iget-object v1, v4, Lahz;->a:Ljava/util/List;

    monitor-enter v1

    .line 140
    :try_start_5
    invoke-interface {v1, v14}, Ljava/util/List;->add(Ljava/lang/Object;)Z
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_2

    monitor-exit v1

    goto :goto_20

    :catchall_2
    move-exception v0

    monitor-exit v1

    throw v0

    .line 141
    :cond_3d
    :goto_20
    :try_start_6
    invoke-virtual {v4}, Ljava/lang/Object;->toString()Ljava/lang/String;

    invoke-static {v14}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    const-string v0, "InvokeInternalListeners"

    .line 142
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    iget-object v0, v14, Ladc;->c:Ljava/util/List;

    .line 143
    invoke-interface {v0}, Ljava/util/Collection;->size()I

    move-result v1

    const/4 v2, 0x0

    :goto_21
    if-ge v2, v1, :cond_3f

    .line 144
    invoke-interface {v0, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v3

    check-cast v3, Labf;

    iget-object v5, v14, Ladc;->d:Ljava/util/List;

    .line 145
    invoke-interface {v5}, Ljava/util/Collection;->size()I

    move-result v6

    const/4 v7, 0x0

    :goto_22
    if-ge v7, v6, :cond_3e

    .line 146
    invoke-interface {v5, v7}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v8

    check-cast v8, Labc;

    .line 147
    invoke-interface {v8, v3}, Labc;->j(Labf;)V

    add-int/lit8 v7, v7, 0x1

    goto :goto_22

    :cond_3e
    add-int/lit8 v2, v2, 0x1

    goto :goto_21

    .line 148
    :cond_3f
    invoke-static {}, Landroid/os/Trace;->endSection()V

    const-string v1, "InvokeRequestListeners"

    .line 149
    invoke-static {v1}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 150
    invoke-interface {v0}, Ljava/util/Collection;->size()I

    move-result v1

    const/4 v2, 0x0

    :goto_23
    if-ge v2, v1, :cond_41

    .line 151
    invoke-interface {v0, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v3

    check-cast v3, Labf;

    .line 152
    invoke-interface {v3}, Labf;->b()Labd;

    move-result-object v5

    iget-object v5, v5, Labd;->d:Ljava/util/List;

    invoke-interface {v5}, Ljava/util/Collection;->size()I

    move-result v5

    const/4 v6, 0x0

    :goto_24
    if-ge v6, v5, :cond_40

    .line 153
    invoke-interface {v3}, Labf;->b()Labd;

    move-result-object v7

    iget-object v7, v7, Labd;->d:Ljava/util/List;

    invoke-interface {v7, v6}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v7

    check-cast v7, Labc;

    .line 154
    invoke-interface {v7, v3}, Labc;->j(Labf;)V

    add-int/lit8 v6, v6, 0x1

    goto :goto_24

    :cond_40
    add-int/lit8 v2, v2, 0x1

    goto :goto_23

    .line 155
    :cond_41
    invoke-static {}, Landroid/os/Trace;->endSection()V

    monitor-enter v14
    :try_end_6
    .catch Lafl; {:try_start_6 .. :try_end_6} :catch_2
    .catch Landroid/hardware/camera2/CameraAccessException; {:try_start_6 .. :try_end_6} :catch_0
    .catchall {:try_start_6 .. :try_end_6} :catchall_b

    :try_start_7
    iget-object v0, v4, Lahz;->d:Ladbd;

    .line 156
    invoke-virtual {v0}, Ladbd;->a()Z

    move-result v0

    if-eqz v0, :cond_47

    const-string v0, "CXCP"

    const-string v1, "Failed to submit "

    const-string v2, ": "

    const-string v3, " is closed."

    .line 157
    invoke-static {v4, v14, v1, v2, v3}, La;->cg(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    move-result-object v1

    .line 158
    invoke-static {v0, v1}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_9

    .line 159
    :try_start_8
    monitor-exit v14
    :try_end_8
    .catch Lafl; {:try_start_8 .. :try_end_8} :catch_2
    .catch Landroid/hardware/camera2/CameraAccessException; {:try_start_8 .. :try_end_8} :catch_0
    .catchall {:try_start_8 .. :try_end_8} :catchall_b

    iget-boolean v0, v14, Ladc;->a:Z

    if-nez v0, :cond_46

    iget-object v0, v4, Lahz;->a:Ljava/util/List;

    monitor-enter v0

    .line 160
    invoke-interface {v0, v14}, Ljava/util/List;->remove(Ljava/lang/Object;)Z

    monitor-exit v0

    const-string v0, "InvokeInternalListeners"

    .line 161
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    iget-object v0, v14, Ladc;->c:Ljava/util/List;

    .line 162
    invoke-interface {v0}, Ljava/util/Collection;->size()I

    move-result v1

    const/4 v2, 0x0

    :goto_25
    if-ge v2, v1, :cond_43

    .line 163
    invoke-interface {v0, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v3

    check-cast v3, Labf;

    iget-object v4, v14, Ladc;->d:Ljava/util/List;

    .line 164
    invoke-interface {v4}, Ljava/util/Collection;->size()I

    move-result v5

    const/4 v6, 0x0

    :goto_26
    if-ge v6, v5, :cond_42

    .line 165
    invoke-interface {v4, v6}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v7

    check-cast v7, Labc;

    .line 166
    invoke-interface {v3}, Labf;->b()Labd;

    move-result-object v8

    invoke-interface {v7, v8}, Labc;->a(Labd;)V

    add-int/lit8 v6, v6, 0x1

    goto :goto_26

    :cond_42
    add-int/lit8 v2, v2, 0x1

    goto :goto_25

    .line 167
    :cond_43
    invoke-static {}, Landroid/os/Trace;->endSection()V

    const-string v1, "InvokeRequestListeners"

    .line 168
    invoke-static {v1}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 169
    invoke-interface {v0}, Ljava/util/Collection;->size()I

    move-result v1

    const/4 v2, 0x0

    :goto_27
    if-ge v2, v1, :cond_45

    .line 170
    invoke-interface {v0, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v3

    check-cast v3, Labf;

    .line 171
    invoke-interface {v3}, Labf;->b()Labd;

    move-result-object v4

    iget-object v4, v4, Labd;->d:Ljava/util/List;

    invoke-interface {v4}, Ljava/util/Collection;->size()I

    move-result v4

    const/4 v5, 0x0

    :goto_28
    if-ge v5, v4, :cond_44

    .line 172
    invoke-interface {v3}, Labf;->b()Labd;

    move-result-object v6

    iget-object v6, v6, Labd;->d:Ljava/util/List;

    invoke-interface {v6, v5}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v6

    check-cast v6, Labc;

    .line 173
    invoke-interface {v3}, Labf;->b()Labd;

    move-result-object v7

    invoke-interface {v6, v7}, Labc;->a(Labd;)V

    add-int/lit8 v5, v5, 0x1

    goto :goto_28

    :cond_44
    add-int/lit8 v2, v2, 0x1

    goto :goto_27

    .line 174
    :cond_45
    invoke-static {}, Landroid/os/Trace;->endSection()V

    :cond_46
    :goto_29
    const/4 v13, 0x0

    return v13

    :cond_47
    :try_start_9
    const-string v0, "CXCP#submit(CaptureSequence)"
    :try_end_9
    .catchall {:try_start_9 .. :try_end_9} :catchall_9

    .line 175
    :try_start_a
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    iget-object v0, v4, Lahz;->b:Lzy;

    move-object v1, v0

    check-cast v1, Lade;

    iget-object v1, v1, Lade;->f:Ljava/lang/Object;

    monitor-enter v1
    :try_end_a
    .catchall {:try_start_a .. :try_end_a} :catchall_7

    :try_start_b
    move-object v2, v0

    check-cast v2, Lade;

    iget-boolean v2, v2, Lade;->g:Z

    if-eqz v2, :cond_48

    const-string v2, "CXCP"

    new-instance v3, Ljava/lang/StringBuilder;

    .line 176
    invoke-direct {v3}, Ljava/lang/StringBuilder;-><init>()V

    invoke-virtual {v3, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    const-string v0, " disconnected. "

    invoke-virtual {v3, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v3, v14}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    const-string v0, " won\'t be submitted"

    invoke-virtual {v3, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v0

    .line 177
    invoke-static {v2, v0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I
    :try_end_b
    .catchall {:try_start_b .. :try_end_b} :catchall_5

    .line 178
    :try_start_c
    monitor-exit v1
    :try_end_c
    .catchall {:try_start_c .. :try_end_c} :catchall_7

    const/4 v5, 0x1

    const/4 v6, 0x0

    goto :goto_2c

    .line 179
    :cond_48
    :try_start_d
    iget-object v2, v14, Ladc;->b:Ljava/util/List;

    .line 180
    invoke-interface {v2}, Ljava/util/List;->size()I

    move-result v3

    const/4 v5, 0x1

    if-ne v3, v5, :cond_4b

    move-object v3, v0

    check-cast v3, Lade;

    iget-object v3, v3, Lade;->a:Laej;

    instance-of v6, v3, Labp;

    if-nez v6, :cond_4b

    iget-boolean v6, v14, Ladc;->a:Z

    if-eqz v6, :cond_4a

    move-object v6, v0

    check-cast v6, Lade;

    iget-boolean v6, v6, Lade;->e:Z

    if-eqz v6, :cond_49

    check-cast v0, Lade;

    iput-object v14, v0, Lade;->h:Ladc;

    :cond_49
    const/4 v6, 0x0

    .line 181
    invoke-interface {v2, v6}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v0

    check-cast v0, Landroid/hardware/camera2/CaptureRequest;

    .line 182
    invoke-interface {v3, v0, v14}, Laej;->g(Landroid/hardware/camera2/CaptureRequest;Landroid/hardware/camera2/CameraCaptureSession$CaptureCallback;)Ljava/lang/Integer;

    move-result-object v0
    :try_end_d
    .catchall {:try_start_d .. :try_end_d} :catchall_5

    move-object/from16 v25, v0

    const/4 v6, 0x0

    goto :goto_2b

    :cond_4a
    const/4 v6, 0x0

    .line 183
    :try_start_e
    invoke-interface {v2, v6}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v0

    check-cast v0, Landroid/hardware/camera2/CaptureRequest;

    invoke-interface {v3, v0, v14}, Laej;->d(Landroid/hardware/camera2/CaptureRequest;Landroid/hardware/camera2/CameraCaptureSession$CaptureCallback;)Ljava/lang/Integer;

    move-result-object v0

    goto :goto_2a

    :cond_4b
    const/4 v6, 0x0

    iget-boolean v3, v14, Ladc;->a:Z

    if-eqz v3, :cond_4c

    check-cast v0, Lade;

    iget-object v0, v0, Lade;->a:Laej;

    .line 184
    invoke-interface {v0, v2, v14}, Laej;->f(Ljava/util/List;Landroid/hardware/camera2/CameraCaptureSession$CaptureCallback;)Ljava/lang/Integer;

    move-result-object v0

    goto :goto_2a

    :cond_4c
    check-cast v0, Lade;

    iget-object v0, v0, Lade;->a:Laej;

    .line 185
    invoke-interface {v0, v2, v14}, Laej;->e(Ljava/util/List;Landroid/hardware/camera2/CameraCaptureSession$CaptureCallback;)Ljava/lang/Integer;

    move-result-object v0
    :try_end_e
    .catchall {:try_start_e .. :try_end_e} :catchall_4

    :goto_2a
    move-object/from16 v25, v0

    .line 186
    :goto_2b
    :try_start_f
    monitor-exit v1

    :goto_2c
    const/4 v0, -0x1

    if-eqz v25, :cond_4d

    .line 187
    invoke-virtual/range {v25 .. v25}, Ljava/lang/Integer;->intValue()I

    move-result v1

    goto :goto_2d

    :cond_4d
    move v1, v0

    .line 188
    :goto_2d
    invoke-virtual {v14, v1}, Ladc;->h(I)V
    :try_end_f
    .catchall {:try_start_f .. :try_end_f} :catchall_6

    .line 189
    :try_start_10
    invoke-static {}, Landroid/os/Trace;->endSection()V
    :try_end_10
    .catchall {:try_start_10 .. :try_end_10} :catchall_8

    .line 190
    :try_start_11
    monitor-exit v14

    if-eq v1, v0, :cond_52

    const-string v0, "InvokeInternalListeners"

    .line 191
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    iget-object v0, v14, Ladc;->c:Ljava/util/List;

    .line 192
    invoke-interface {v0}, Ljava/util/Collection;->size()I

    move-result v1

    move v2, v6

    :goto_2e
    if-ge v2, v1, :cond_4f

    .line 193
    invoke-interface {v0, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v3

    check-cast v3, Labf;

    iget-object v7, v14, Ladc;->d:Ljava/util/List;

    .line 194
    invoke-interface {v7}, Ljava/util/Collection;->size()I

    move-result v8

    move v9, v6

    :goto_2f
    if-ge v9, v8, :cond_4e

    .line 195
    invoke-interface {v7, v9}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v10

    check-cast v10, Labc;

    .line 196
    invoke-interface {v10, v3}, Labc;->k(Labf;)V

    add-int/lit8 v9, v9, 0x1

    goto :goto_2f

    :cond_4e
    add-int/lit8 v2, v2, 0x1

    goto :goto_2e

    .line 197
    :cond_4f
    invoke-static {}, Landroid/os/Trace;->endSection()V

    const-string v1, "InvokeRequestListeners"

    .line 198
    invoke-static {v1}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 199
    invoke-interface {v0}, Ljava/util/Collection;->size()I

    move-result v1

    move v2, v6

    :goto_30
    if-ge v2, v1, :cond_51

    .line 200
    invoke-interface {v0, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v3

    check-cast v3, Labf;

    .line 201
    invoke-interface {v3}, Labf;->b()Labd;

    move-result-object v7

    iget-object v7, v7, Labd;->d:Ljava/util/List;

    invoke-interface {v7}, Ljava/util/Collection;->size()I

    move-result v7

    move v8, v6

    :goto_31
    if-ge v8, v7, :cond_50

    .line 202
    invoke-interface {v3}, Labf;->b()Labd;

    move-result-object v9

    iget-object v9, v9, Labd;->d:Ljava/util/List;

    invoke-interface {v9, v8}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v9

    check-cast v9, Labc;

    .line 203
    invoke-interface {v9, v3}, Labc;->k(Labf;)V

    add-int/lit8 v8, v8, 0x1

    goto :goto_31

    :cond_50
    add-int/lit8 v2, v2, 0x1

    goto :goto_30

    .line 204
    :cond_51
    invoke-static {}, Landroid/os/Trace;->endSection()V
    :try_end_11
    .catch Lafl; {:try_start_11 .. :try_end_11} :catch_3
    .catch Landroid/hardware/camera2/CameraAccessException; {:try_start_11 .. :try_end_11} :catch_1
    .catchall {:try_start_11 .. :try_end_11} :catchall_a

    .line 205
    :try_start_12
    invoke-virtual {v4}, Ljava/lang/Object;->toString()Ljava/lang/String;

    invoke-static {v14}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;
    :try_end_12
    .catch Lafl; {:try_start_12 .. :try_end_12} :catch_4
    .catch Landroid/hardware/camera2/CameraAccessException; {:try_start_12 .. :try_end_12} :catch_4
    .catchall {:try_start_12 .. :try_end_12} :catchall_3

    goto :goto_32

    :catchall_3
    move-exception v0

    move v11, v5

    goto/16 :goto_3b

    .line 206
    :cond_52
    :try_start_13
    const-string v0, "CXCP"

    const-string v1, "Failed to submit "

    const-string v2, ": "

    const-string v3, " received -1 from submit."

    .line 207
    invoke-static {v4, v14, v1, v2, v3}, La;->cg(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    move-result-object v1

    .line 208
    invoke-static {v0, v1}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I
    :try_end_13
    .catch Lafl; {:try_start_13 .. :try_end_13} :catch_3
    .catch Landroid/hardware/camera2/CameraAccessException; {:try_start_13 .. :try_end_13} :catch_1
    .catchall {:try_start_13 .. :try_end_13} :catchall_a

    move v5, v6

    :goto_32
    move v11, v5

    if-nez v11, :cond_57

    .line 209
    iget-boolean v0, v14, Ladc;->a:Z

    if-nez v0, :cond_57

    iget-object v1, v4, Lahz;->a:Ljava/util/List;

    monitor-enter v1

    .line 210
    :try_start_14
    invoke-interface {v1, v14}, Ljava/util/List;->remove(Ljava/lang/Object;)Z
    :try_end_14
    .catchall {:try_start_14 .. :try_end_14} :catchall_c

    monitor-exit v1

    const-string v0, "InvokeInternalListeners"

    .line 211
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    iget-object v0, v14, Ladc;->c:Ljava/util/List;

    .line 212
    invoke-interface {v0}, Ljava/util/Collection;->size()I

    move-result v1

    move v2, v6

    :goto_33
    if-ge v2, v1, :cond_54

    .line 213
    invoke-interface {v0, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v3

    check-cast v3, Labf;

    iget-object v4, v14, Ladc;->d:Ljava/util/List;

    .line 214
    invoke-interface {v4}, Ljava/util/Collection;->size()I

    move-result v7

    move v8, v6

    :goto_34
    if-ge v8, v7, :cond_53

    .line 215
    invoke-interface {v4, v8}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v9

    check-cast v9, Labc;

    .line 216
    invoke-interface {v3}, Labf;->b()Labd;

    move-result-object v10

    invoke-interface {v9, v10}, Labc;->a(Labd;)V

    add-int/lit8 v8, v8, 0x1

    goto :goto_34

    :cond_53
    add-int/lit8 v2, v2, 0x1

    goto :goto_33

    .line 217
    :cond_54
    invoke-static {}, Landroid/os/Trace;->endSection()V

    const-string v1, "InvokeRequestListeners"

    .line 218
    invoke-static {v1}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 219
    invoke-interface {v0}, Ljava/util/Collection;->size()I

    move-result v1

    move v14, v6

    :goto_35
    if-ge v14, v1, :cond_56

    .line 220
    invoke-interface {v0, v14}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v2

    check-cast v2, Labf;

    .line 221
    invoke-interface {v2}, Labf;->b()Labd;

    move-result-object v3

    iget-object v3, v3, Labd;->d:Ljava/util/List;

    invoke-interface {v3}, Ljava/util/Collection;->size()I

    move-result v3

    move v4, v6

    :goto_36
    if-ge v4, v3, :cond_55

    .line 222
    invoke-interface {v2}, Labf;->b()Labd;

    move-result-object v7

    iget-object v7, v7, Labd;->d:Ljava/util/List;

    invoke-interface {v7, v4}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v7

    check-cast v7, Labc;

    .line 223
    invoke-interface {v2}, Labf;->b()Labd;

    move-result-object v8

    invoke-interface {v7, v8}, Labc;->a(Labd;)V

    add-int/lit8 v4, v4, 0x1

    goto :goto_36

    :cond_55
    add-int/lit8 v14, v14, 0x1

    goto :goto_35

    .line 224
    :cond_56
    invoke-static {}, Landroid/os/Trace;->endSection()V

    :cond_57
    move v13, v5

    return v13

    :catchall_4
    move-exception v0

    goto :goto_37

    :catchall_5
    move-exception v0

    const/4 v6, 0x0

    .line 225
    :goto_37
    :try_start_15
    monitor-exit v1

    throw v0
    :try_end_15
    .catchall {:try_start_15 .. :try_end_15} :catchall_6

    :catchall_6
    move-exception v0

    goto :goto_38

    :catchall_7
    move-exception v0

    const/4 v6, 0x0

    .line 226
    :goto_38
    :try_start_16
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 227
    throw v0
    :try_end_16
    .catchall {:try_start_16 .. :try_end_16} :catchall_8

    :catchall_8
    move-exception v0

    goto :goto_39

    :catchall_9
    move-exception v0

    const/4 v6, 0x0

    .line 228
    :goto_39
    :try_start_17
    monitor-exit v14

    throw v0
    :try_end_17
    .catch Lafl; {:try_start_17 .. :try_end_17} :catch_3
    .catch Landroid/hardware/camera2/CameraAccessException; {:try_start_17 .. :try_end_17} :catch_1
    .catchall {:try_start_17 .. :try_end_17} :catchall_a

    :catchall_a
    move-exception v0

    goto :goto_3a

    :catchall_b
    move-exception v0

    const/4 v6, 0x0

    :goto_3a
    move v11, v6

    :goto_3b
    if-nez v11, :cond_5c

    .line 229
    iget-boolean v1, v14, Ladc;->a:Z

    if-nez v1, :cond_5c

    iget-object v1, v4, Lahz;->a:Ljava/util/List;

    monitor-enter v1

    .line 230
    :try_start_18
    invoke-interface {v1, v14}, Ljava/util/List;->remove(Ljava/lang/Object;)Z
    :try_end_18
    .catchall {:try_start_18 .. :try_end_18} :catchall_c

    monitor-exit v1

    const-string v1, "InvokeInternalListeners"

    .line 231
    invoke-static {v1}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    iget-object v1, v14, Ladc;->c:Ljava/util/List;

    .line 232
    invoke-interface {v1}, Ljava/util/Collection;->size()I

    move-result v2

    move v3, v6

    :goto_3c
    if-ge v3, v2, :cond_59

    .line 233
    invoke-interface {v1, v3}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v4

    check-cast v4, Labf;

    iget-object v5, v14, Ladc;->d:Ljava/util/List;

    .line 234
    invoke-interface {v5}, Ljava/util/Collection;->size()I

    move-result v7

    move v8, v6

    :goto_3d
    if-ge v8, v7, :cond_58

    .line 235
    invoke-interface {v5, v8}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v9

    check-cast v9, Labc;

    .line 236
    invoke-interface {v4}, Labf;->b()Labd;

    move-result-object v10

    invoke-interface {v9, v10}, Labc;->a(Labd;)V

    add-int/lit8 v8, v8, 0x1

    goto :goto_3d

    :cond_58
    add-int/lit8 v3, v3, 0x1

    goto :goto_3c

    .line 237
    :cond_59
    invoke-static {}, Landroid/os/Trace;->endSection()V

    const-string v2, "InvokeRequestListeners"

    .line 238
    invoke-static {v2}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 239
    invoke-interface {v1}, Ljava/util/Collection;->size()I

    move-result v2

    move v14, v6

    :goto_3e
    if-ge v14, v2, :cond_5b

    .line 240
    invoke-interface {v1, v14}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v3

    check-cast v3, Labf;

    .line 241
    invoke-interface {v3}, Labf;->b()Labd;

    move-result-object v4

    iget-object v4, v4, Labd;->d:Ljava/util/List;

    invoke-interface {v4}, Ljava/util/Collection;->size()I

    move-result v4

    move v5, v6

    :goto_3f
    if-ge v5, v4, :cond_5a

    .line 242
    invoke-interface {v3}, Labf;->b()Labd;

    move-result-object v7

    iget-object v7, v7, Labd;->d:Ljava/util/List;

    invoke-interface {v7, v5}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v7

    check-cast v7, Labc;

    .line 243
    invoke-interface {v3}, Labf;->b()Labd;

    move-result-object v8

    invoke-interface {v7, v8}, Labc;->a(Labd;)V

    add-int/lit8 v5, v5, 0x1

    goto :goto_3f

    :cond_5a
    add-int/lit8 v14, v14, 0x1

    goto :goto_3e

    .line 244
    :cond_5b
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 245
    :cond_5c
    throw v0

    :catch_0
    const/4 v6, 0x0

    .line 246
    :catch_1
    iget-boolean v0, v14, Ladc;->a:Z

    if-nez v0, :cond_66

    iget-object v1, v4, Lahz;->a:Ljava/util/List;

    monitor-enter v1

    .line 247
    :try_start_19
    invoke-interface {v1, v14}, Ljava/util/List;->remove(Ljava/lang/Object;)Z
    :try_end_19
    .catchall {:try_start_19 .. :try_end_19} :catchall_c

    monitor-exit v1

    const-string v0, "InvokeInternalListeners"

    .line 248
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    iget-object v0, v14, Ladc;->c:Ljava/util/List;

    .line 249
    invoke-interface {v0}, Ljava/util/Collection;->size()I

    move-result v1

    move v2, v6

    :goto_40
    if-ge v2, v1, :cond_5e

    .line 250
    invoke-interface {v0, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v3

    check-cast v3, Labf;

    iget-object v4, v14, Ladc;->d:Ljava/util/List;

    .line 251
    invoke-interface {v4}, Ljava/util/Collection;->size()I

    move-result v5

    move v7, v6

    :goto_41
    if-ge v7, v5, :cond_5d

    .line 252
    invoke-interface {v4, v7}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v8

    check-cast v8, Labc;

    .line 253
    invoke-interface {v3}, Labf;->b()Labd;

    move-result-object v9

    invoke-interface {v8, v9}, Labc;->a(Labd;)V

    add-int/lit8 v7, v7, 0x1

    goto :goto_41

    :cond_5d
    add-int/lit8 v2, v2, 0x1

    goto :goto_40

    .line 254
    :cond_5e
    invoke-static {}, Landroid/os/Trace;->endSection()V

    const-string v1, "InvokeRequestListeners"

    .line 255
    invoke-static {v1}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 256
    invoke-interface {v0}, Ljava/util/Collection;->size()I

    move-result v1

    move v14, v6

    :goto_42
    if-ge v14, v1, :cond_60

    .line 257
    invoke-interface {v0, v14}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v2

    check-cast v2, Labf;

    .line 258
    invoke-interface {v2}, Labf;->b()Labd;

    move-result-object v3

    iget-object v3, v3, Labd;->d:Ljava/util/List;

    invoke-interface {v3}, Ljava/util/Collection;->size()I

    move-result v3

    move v4, v6

    :goto_43
    if-ge v4, v3, :cond_5f

    .line 259
    invoke-interface {v2}, Labf;->b()Labd;

    move-result-object v5

    iget-object v5, v5, Labd;->d:Ljava/util/List;

    invoke-interface {v5, v4}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v5

    check-cast v5, Labc;

    .line 260
    invoke-interface {v2}, Labf;->b()Labd;

    move-result-object v7

    invoke-interface {v5, v7}, Labc;->a(Labd;)V

    add-int/lit8 v4, v4, 0x1

    goto :goto_43

    :cond_5f
    add-int/lit8 v14, v14, 0x1

    goto :goto_42

    .line 261
    :cond_60
    invoke-static {}, Landroid/os/Trace;->endSection()V

    goto/16 :goto_48

    :catch_2
    const/4 v6, 0x0

    .line 262
    :catch_3
    iget-boolean v0, v14, Ladc;->a:Z

    if-nez v0, :cond_66

    iget-object v1, v4, Lahz;->a:Ljava/util/List;

    monitor-enter v1

    .line 263
    :try_start_1a
    invoke-interface {v1, v14}, Ljava/util/List;->remove(Ljava/lang/Object;)Z
    :try_end_1a
    .catchall {:try_start_1a .. :try_end_1a} :catchall_c

    monitor-exit v1

    const-string v0, "InvokeInternalListeners"

    .line 264
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    iget-object v0, v14, Ladc;->c:Ljava/util/List;

    .line 265
    invoke-interface {v0}, Ljava/util/Collection;->size()I

    move-result v1

    move v2, v6

    :goto_44
    if-ge v2, v1, :cond_62

    .line 266
    invoke-interface {v0, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v3

    check-cast v3, Labf;

    iget-object v4, v14, Ladc;->d:Ljava/util/List;

    .line 267
    invoke-interface {v4}, Ljava/util/Collection;->size()I

    move-result v5

    move v7, v6

    :goto_45
    if-ge v7, v5, :cond_61

    .line 268
    invoke-interface {v4, v7}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v8

    check-cast v8, Labc;

    .line 269
    invoke-interface {v3}, Labf;->b()Labd;

    move-result-object v9

    invoke-interface {v8, v9}, Labc;->a(Labd;)V

    add-int/lit8 v7, v7, 0x1

    goto :goto_45

    :cond_61
    add-int/lit8 v2, v2, 0x1

    goto :goto_44

    .line 270
    :cond_62
    invoke-static {}, Landroid/os/Trace;->endSection()V

    const-string v1, "InvokeRequestListeners"

    .line 271
    invoke-static {v1}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 272
    invoke-interface {v0}, Ljava/util/Collection;->size()I

    move-result v1

    move v14, v6

    :goto_46
    if-ge v14, v1, :cond_64

    .line 273
    invoke-interface {v0, v14}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v2

    check-cast v2, Labf;

    .line 274
    invoke-interface {v2}, Labf;->b()Labd;

    move-result-object v3

    iget-object v3, v3, Labd;->d:Ljava/util/List;

    invoke-interface {v3}, Ljava/util/Collection;->size()I

    move-result v3

    move v4, v6

    :goto_47
    if-ge v4, v3, :cond_63

    .line 275
    invoke-interface {v2}, Labf;->b()Labd;

    move-result-object v5

    iget-object v5, v5, Labd;->d:Ljava/util/List;

    invoke-interface {v5, v4}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v5

    check-cast v5, Labc;

    .line 276
    invoke-interface {v2}, Labf;->b()Labd;

    move-result-object v7

    invoke-interface {v5, v7}, Labc;->a(Labd;)V

    add-int/lit8 v4, v4, 0x1

    goto :goto_47

    :cond_63
    add-int/lit8 v14, v14, 0x1

    goto :goto_46

    .line 277
    :cond_64
    invoke-static {}, Landroid/os/Trace;->endSection()V

    goto :goto_48

    :catchall_c
    move-exception v0

    .line 278
    monitor-exit v1

    throw v0

    :cond_65
    const/4 v6, 0x0

    .line 279
    const-string v0, "Failed to submit "

    const-string v1, ": "

    const-string v3, " is closed."

    .line 280
    invoke-static {v4, v2, v0, v1, v3}, La;->cg(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    move-result-object v0

    const-string v1, "CXCP"

    .line 281
    invoke-static {v1, v0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    :catch_4
    :cond_66
    :goto_48
    move v13, v6

    return v13

    .line 282
    :cond_67
    :try_start_1b
    new-instance v0, Ljava/lang/IllegalStateException;

    const-string v1, "build(...) should never be called with an empty request list!"

    .line 283
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    throw v0

    .line 284
    :cond_68
    new-instance v0, Ljava/lang/IllegalStateException;

    const-string v1, "build(...) should never be called with an empty request list!"

    .line 285
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    throw v0
    :try_end_1b
    .catchall {:try_start_1b .. :try_end_1b} :catchall_d

    :catchall_d
    move-exception v0

    .line 286
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 287
    throw v0
.end method

.method public final d()Ljava/lang/Object;
    .locals 1

    .line 1
    invoke-virtual {p0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    iget-object v0, p0, Lahz;->d:Ladbd;

    .line 5
    .line 6
    invoke-virtual {v0}, Ladbd;->b()Z

    .line 7
    .line 8
    .line 9
    move-result v0

    .line 10
    if-eqz v0, :cond_0

    .line 11
    .line 12
    iget-object p0, p0, Lahz;->b:Lzy;

    .line 13
    .line 14
    check-cast p0, Lade;

    .line 15
    .line 16
    invoke-virtual {p0}, Lade;->a()V

    .line 17
    .line 18
    .line 19
    sget-object p0, Lactx;->a:Lactx;

    .line 20
    .line 21
    sget-object v0, Lacwf;->a:Lacwf;

    .line 22
    .line 23
    if-eq p0, v0, :cond_1

    .line 24
    .line 25
    :cond_0
    sget-object p0, Lactx;->a:Lactx;

    .line 26
    .line 27
    :cond_1
    return-object p0
.end method

.method public final toString()Ljava/lang/String;
    .locals 2

    .line 1
    new-instance v0, Ljava/lang/StringBuilder;

    .line 2
    .line 3
    const-string v1, "GraphRequestProcessor-"

    .line 4
    .line 5
    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    iget p0, p0, Lahz;->c:I

    .line 9
    .line 10
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 11
    .line 12
    .line 13
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    return-object p0
.end method
