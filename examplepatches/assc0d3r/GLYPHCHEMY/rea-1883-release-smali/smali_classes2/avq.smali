.class public final Lavq;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lavp;


# instance fields
.field public a:Lpo;

.field private final b:Lato;


# direct methods
.method public constructor <init>(Lato;)V
    .locals 1

    .line 1
    const-string v0, "useCaseConfigFactory"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object p1, p0, Lavq;->b:Lato;

    .line 10
    .line 11
    const/4 p1, 0x0

    .line 12
    iput-object p1, p0, Lavq;->a:Lpo;

    .line 13
    .line 14
    return-void
.end method


# virtual methods
.method public final a(Laqd;Ljava/util/List;Ljava/util/List;Lapt;Landroid/util/Range;ZLjava/util/Map;)Lavo;
    .locals 29

    move-object/from16 v0, p0

    move-object/from16 v2, p2

    move-object/from16 v3, p5

    const-string v4, "targetFrameRate"

    invoke-static {v3, v4}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 1
    new-instance v4, Ljava/util/ArrayList;

    invoke-direct {v4}, Ljava/util/ArrayList;-><init>()V

    .line 2
    invoke-interface/range {p1 .. p1}, Laqd;->l()Ljava/lang/String;

    move-result-object v5

    const-string v6, "getCameraId(...)"

    invoke-static {v5, v6}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    new-instance v6, Ljava/util/LinkedHashMap;

    .line 3
    invoke-direct {v6}, Ljava/util/LinkedHashMap;-><init>()V

    new-instance v7, Ljava/util/LinkedHashMap;

    .line 4
    invoke-direct {v7}, Ljava/util/LinkedHashMap;-><init>()V

    .line 5
    invoke-interface/range {p3 .. p3}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object v8

    :goto_0
    invoke-interface {v8}, Ljava/util/Iterator;->hasNext()Z

    move-result v9

    if-eqz v9, :cond_7

    invoke-interface {v8}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v9

    check-cast v9, Lans;

    iget-object v11, v9, Lans;->k:Lasz;

    if-eqz v11, :cond_6

    .line 6
    iget-object v12, v0, Lavq;->a:Lpo;

    if-eqz v12, :cond_5

    .line 7
    invoke-virtual {v9}, Lans;->w()I

    move-result v13

    .line 8
    invoke-virtual {v9}, Lans;->A()Landroid/util/Size;

    move-result-object v14

    if-eqz v14, :cond_4

    iget-object v15, v9, Lans;->j:Latk;

    .line 9
    invoke-interface {v15}, Latk;->k()Lata;

    move-result-object v15

    const-string v10, "cameraId"

    .line 10
    invoke-static {v5, v10}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v10, "streamUseCase"

    invoke-static {v15, v10}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    invoke-static {v5}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    move-result-object v10

    move-object/from16 v16, v8

    .line 11
    invoke-virtual {v12, v5}, Lpo;->b(Ljava/lang/String;)Z

    move-result v8

    const-string v1, "No such camera id in supported combination list: "

    invoke-virtual {v1, v10}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v1

    .line 12
    invoke-static {v8, v1}, Lbou;->h(ZLjava/lang/Object;)V

    iget-object v1, v12, Lpo;->a:Ljava/lang/Object;

    monitor-enter v1

    :try_start_0
    iget-object v8, v12, Lpo;->b:Ljava/util/Map;

    .line 13
    invoke-interface {v8, v5}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v8

    check-cast v8, Lqr;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    monitor-exit v1

    if-eqz v8, :cond_3

    const/4 v1, 0x0

    .line 14
    invoke-virtual {v8, v13, v14, v15, v1}, Lqr;->k(ILandroid/util/Size;Lata;Lqp;)Latd;

    move-result-object v18

    .line 15
    invoke-virtual {v9}, Lans;->w()I

    move-result v19

    .line 16
    invoke-virtual {v9}, Lans;->A()Landroid/util/Size;

    move-result-object v20

    invoke-static/range {v20 .. v20}, Lacyo;->c(Ljava/lang/Object;)V

    iget-object v1, v11, Lasz;->d:Lalf;

    new-instance v8, Ljava/util/ArrayList;

    .line 17
    invoke-direct {v8}, Ljava/util/ArrayList;-><init>()V

    instance-of v10, v9, Laxs;

    if-eqz v10, :cond_0

    .line 18
    move-object v10, v9

    check-cast v10, Laxs;

    invoke-virtual {v10}, Laxs;->h()Ljava/util/Set;

    move-result-object v10

    invoke-interface {v10}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    move-result-object v10

    :goto_1
    invoke-interface {v10}, Ljava/util/Iterator;->hasNext()Z

    move-result v12

    if-eqz v12, :cond_1

    invoke-interface {v10}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v12

    check-cast v12, Lans;

    iget-object v12, v12, Lans;->j:Latk;

    .line 19
    invoke-interface {v12}, Latk;->l()Latm;

    move-result-object v12

    invoke-interface {v8, v12}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    goto :goto_1

    .line 20
    :cond_0
    iget-object v10, v9, Lans;->j:Latk;

    .line 21
    invoke-interface {v10}, Latk;->l()Latm;

    move-result-object v10

    invoke-interface {v8, v10}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 22
    :cond_1
    iget-object v10, v11, Lasz;->g:Laqz;

    iget-object v12, v9, Lans;->j:Latk;

    .line 23
    invoke-interface {v12}, Latk;->B()I

    move-result v24

    iget-object v12, v9, Lans;->j:Latk;

    sget-object v13, Lasz;->a:Landroid/util/Range;

    .line 24
    invoke-interface {v12, v13}, Latk;->f(Landroid/util/Range;)Landroid/util/Range;

    move-result-object v25

    if-eqz v25, :cond_2

    iget-object v12, v9, Lans;->j:Latk;

    .line 25
    invoke-interface {v12}, Latk;->x()Z

    move-result v26

    iget-object v12, v9, Lans;->j:Latk;

    .line 26
    invoke-virtual {v9}, Lans;->A()Landroid/util/Size;

    move-result-object v13

    invoke-static {v13}, Lacyo;->c(Ljava/lang/Object;)V

    .line 27
    invoke-interface {v12, v13}, Latk;->a(Landroid/util/Size;)I

    move-result v27

    new-instance v17, Lapi;

    move-object/from16 v21, v1

    move-object/from16 v22, v8

    move-object/from16 v23, v10

    .line 28
    invoke-direct/range {v17 .. v27}, Lapi;-><init>(Latd;ILandroid/util/Size;Lalf;Ljava/util/List;Laqz;ILandroid/util/Range;ZI)V

    move-object/from16 v1, v17

    .line 29
    invoke-interface {v4, v1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 30
    invoke-interface {v7, v1, v9}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 31
    invoke-interface {v6, v9, v11}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    move-object/from16 v8, v16

    goto/16 :goto_0

    .line 32
    :cond_2
    new-instance v0, Ljava/lang/IllegalArgumentException;

    const-string v1, "Required value was null."

    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    throw v0

    .line 33
    :cond_3
    invoke-static {v5}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    move-result-object v0

    const-string v1, "No such camera id in supported combination list: "

    new-instance v2, Ljava/lang/IllegalArgumentException;

    invoke-virtual {v1, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v0

    .line 34
    invoke-direct {v2, v0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    throw v2

    :catchall_0
    move-exception v0

    .line 35
    monitor-exit v1

    throw v0

    .line 36
    :cond_4
    new-instance v0, Ljava/lang/IllegalArgumentException;

    const-string v1, "Attached surface resolution cannot be null for already attached use cases."

    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    throw v0

    .line 37
    :cond_5
    new-instance v0, Ljava/lang/IllegalStateException;

    const-string v1, "Required value was null."

    .line 38
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    throw v0

    .line 39
    :cond_6
    new-instance v0, Ljava/lang/IllegalArgumentException;

    const-string v1, "Attached stream spec cannot be null for already attached use cases."

    .line 40
    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    throw v0

    .line 41
    :cond_7
    new-instance v1, Landroid/util/Pair;

    .line 42
    invoke-direct {v1, v6, v7}, Landroid/util/Pair;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 43
    iget-object v4, v1, Landroid/util/Pair;->second:Ljava/lang/Object;

    const-string v5, "second"

    invoke-static {v4, v5}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    check-cast v4, Ljava/util/Map;

    .line 44
    invoke-interface/range {p4 .. p4}, Lapt;->a()Lato;

    move-result-object v5

    iget-object v6, v0, Lavq;->b:Lato;

    move-object/from16 v7, p7

    .line 45
    invoke-static {v2, v5, v6, v3, v7}, Lavj;->n(Ljava/util/Collection;Lato;Lato;Landroid/util/Range;Ljava/util/Map;)Ljava/util/Map;

    move-result-object v3

    .line 46
    invoke-interface/range {p1 .. p1}, Laqd;->l()Ljava/lang/String;

    move-result-object v5

    const-string v6, "getCameraId(...)"

    invoke-static {v5, v6}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    new-instance v6, Ljava/util/LinkedHashMap;

    .line 47
    invoke-direct {v6}, Ljava/util/LinkedHashMap;-><init>()V

    .line 48
    invoke-interface {v2}, Ljava/util/List;->isEmpty()Z

    move-result v7

    if-nez v7, :cond_42

    new-instance v7, Ljava/util/LinkedHashMap;

    .line 49
    invoke-direct {v7}, Ljava/util/LinkedHashMap;-><init>()V

    new-instance v8, Ljava/util/LinkedHashMap;

    .line 50
    invoke-direct {v8}, Ljava/util/LinkedHashMap;-><init>()V

    .line 51
    :try_start_1
    invoke-interface/range {p1 .. p1}, Laqd;->e()Landroid/graphics/Rect;

    move-result-object v9
    :try_end_1
    .catch Ljava/lang/NullPointerException; {:try_start_1 .. :try_end_1} :catch_0

    goto :goto_2

    :catch_0
    const/4 v9, 0x0

    :goto_2
    new-instance v10, Laxn;

    if-eqz v9, :cond_8

    .line 52
    invoke-static {v9}, Lauk;->f(Landroid/graphics/Rect;)Landroid/util/Size;

    move-result-object v9

    goto :goto_3

    :cond_8
    const/4 v9, 0x0

    :goto_3
    move-object/from16 v11, p1

    .line 53
    invoke-direct {v10, v11, v9}, Laxn;-><init>(Laqd;Landroid/util/Size;)V

    .line 54
    invoke-interface {v2}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object v9

    :goto_4
    invoke-interface {v9}, Ljava/util/Iterator;->hasNext()Z

    move-result v12

    if-eqz v12, :cond_a

    invoke-interface {v9}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v12

    check-cast v12, Lans;

    .line 55
    invoke-interface {v3, v12}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v13

    if-eqz v13, :cond_9

    .line 56
    check-cast v13, Lbxi;

    iget-object v14, v13, Lbxi;->b:Ljava/lang/Object;

    iget-object v13, v13, Lbxi;->a:Ljava/lang/Object;

    .line 57
    invoke-virtual {v12, v11, v14, v13}, Lans;->E(Laqd;Latk;Latk;)Latk;

    move-result-object v13

    .line 58
    invoke-interface {v7, v13, v12}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 59
    invoke-virtual {v10, v13}, Laxn;->c(Latk;)Ljava/util/List;

    move-result-object v12

    invoke-interface {v8, v13, v12}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    goto :goto_4

    .line 60
    :cond_9
    new-instance v0, Ljava/lang/IllegalArgumentException;

    const-string v1, "Required value was null."

    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    throw v0

    .line 61
    :cond_a
    new-instance v9, Lpw;

    const/4 v10, 0x6

    const/4 v12, 0x0

    invoke-direct {v9, v3, v11, v10, v12}, Lpw;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 62
    invoke-static {v2, v9}, Laus;->b(Ljava/util/Collection;Lacxs;)Latp;

    move-result-object v12

    iget-object v0, v0, Lavq;->a:Lpo;

    if-eqz v0, :cond_41

    .line 63
    new-instance v3, Ljava/util/ArrayList;

    .line 64
    invoke-interface {v4}, Ljava/util/Map;->keySet()Ljava/util/Set;

    move-result-object v9

    invoke-direct {v3, v9}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

    .line 65
    invoke-static {v2}, Laus;->c(Ljava/util/Collection;)Z

    move-result v11

    const-string v2, "cameraId"

    .line 66
    invoke-static {v5, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 67
    invoke-virtual {v0, v5}, Lpo;->b(Ljava/lang/String;)Z

    move-result v2

    invoke-static {v5}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    move-result-object v9

    const-string v10, "No such camera id in supported combination list: "

    invoke-virtual {v10, v9}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v9

    .line 68
    invoke-static {v2, v9}, Lbou;->h(ZLjava/lang/Object;)V

    iget-object v2, v0, Lpo;->a:Ljava/lang/Object;

    monitor-enter v2

    :try_start_2
    iget-object v0, v0, Lpo;->b:Ljava/util/Map;

    .line 69
    invoke-interface {v0, v5}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v0

    check-cast v0, Lqr;
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_2

    monitor-exit v2

    if-eqz v0, :cond_40

    .line 70
    iget-object v2, v0, Lqr;->d:Lva;

    iget-object v5, v2, Lva;->b:Ljava/lang/Object;

    monitor-enter v5

    .line 71
    :try_start_3
    invoke-virtual {v2}, Lva;->a()Landroid/util/Size;

    move-result-object v9

    iput-object v9, v2, Lva;->d:Landroid/util/Size;
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    monitor-exit v5

    iget-object v2, v0, Lqr;->c:Late;

    if-nez v2, :cond_b

    .line 72
    invoke-virtual {v0}, Lqr;->c()V

    goto :goto_5

    .line 73
    :cond_b
    iget-object v2, v0, Lqr;->d:Lva;

    .line 74
    invoke-virtual {v2}, Lva;->b()Landroid/util/Size;

    move-result-object v16

    .line 75
    invoke-virtual {v0}, Lqr;->a()Late;

    move-result-object v2

    iget-object v14, v2, Late;->a:Landroid/util/Size;

    .line 76
    invoke-virtual {v0}, Lqr;->a()Late;

    move-result-object v2

    iget-object v15, v2, Late;->b:Ljava/util/Map;

    .line 77
    invoke-virtual {v0}, Lqr;->a()Late;

    move-result-object v2

    iget-object v2, v2, Late;->d:Ljava/util/Map;

    .line 78
    invoke-virtual {v0}, Lqr;->a()Late;

    move-result-object v5

    iget-object v5, v5, Late;->e:Landroid/util/Size;

    .line 79
    invoke-virtual {v0}, Lqr;->a()Late;

    move-result-object v9

    iget-object v9, v9, Late;->f:Ljava/util/Map;

    .line 80
    invoke-virtual {v0}, Lqr;->a()Late;

    move-result-object v10

    iget-object v10, v10, Late;->g:Ljava/util/Map;

    .line 81
    invoke-virtual {v0}, Lqr;->a()Late;

    move-result-object v13

    iget-object v13, v13, Late;->h:Ljava/util/Map;

    move-object/from16 v17, v2

    .line 82
    invoke-virtual {v0}, Lqr;->a()Late;

    move-result-object v2

    iget-object v2, v2, Late;->i:Ljava/util/Map;

    move-object/from16 v21, v13

    new-instance v13, Late;

    move-object/from16 v22, v2

    move-object/from16 v18, v5

    move-object/from16 v19, v9

    move-object/from16 v20, v10

    .line 83
    invoke-direct/range {v13 .. v22}, Late;-><init>(Landroid/util/Size;Ljava/util/Map;Landroid/util/Size;Ljava/util/Map;Landroid/util/Size;Ljava/util/Map;Ljava/util/Map;Ljava/util/Map;Ljava/util/Map;)V

    iput-object v13, v0, Lqr;->c:Late;

    .line 84
    :goto_5
    sget-object v2, Lxx;->a:Landroid/util/Range;

    .line 85
    invoke-interface {v8}, Ljava/util/Map;->keySet()Ljava/util/Set;

    move-result-object v2

    const-string v5, "newUseCaseConfigs"

    .line 86
    invoke-static {v2, v5}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    new-instance v5, Ljava/util/ArrayList;

    const/16 v9, 0xa

    .line 87
    invoke-static {v3, v9}, Lzws;->aw(Ljava/lang/Iterable;I)I

    move-result v10

    invoke-direct {v5, v10}, Ljava/util/ArrayList;-><init>(I)V

    .line 88
    invoke-interface {v3}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    move-result-object v10

    :goto_6
    invoke-interface {v10}, Ljava/util/Iterator;->hasNext()Z

    move-result v13

    if-eqz v13, :cond_c

    invoke-interface {v10}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v13

    .line 89
    check-cast v13, Lapi;

    iget v13, v13, Lapi;->g:I

    .line 90
    invoke-static {v13}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v13

    .line 91
    invoke-interface {v5, v13}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    goto :goto_6

    :cond_c
    new-instance v10, Ljava/util/ArrayList;

    .line 92
    invoke-static {v2, v9}, Lzws;->aw(Ljava/lang/Iterable;I)I

    move-result v13

    invoke-direct {v10, v13}, Ljava/util/ArrayList;-><init>(I)V

    .line 93
    invoke-interface {v2}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    move-result-object v2

    :goto_7
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    move-result v13

    if-eqz v13, :cond_d

    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v13

    .line 94
    check-cast v13, Latk;

    .line 95
    invoke-interface {v13}, Latk;->B()I

    move-result v13

    invoke-static {v13}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v13

    .line 96
    invoke-interface {v10, v13}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    goto :goto_7

    .line 97
    :cond_d
    invoke-static {v5, v10}, Lzws;->aW(Ljava/util/Collection;Ljava/lang/Iterable;)Ljava/util/List;

    move-result-object v2

    .line 98
    invoke-interface {v2}, Ljava/util/Collection;->isEmpty()Z

    move-result v5

    const/4 v13, 0x1

    if-nez v5, :cond_f

    .line 99
    invoke-interface {v2}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    move-result-object v5

    :goto_8
    invoke-interface {v5}, Ljava/util/Iterator;->hasNext()Z

    move-result v14

    if-eqz v14, :cond_f

    invoke-interface {v5}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v14

    check-cast v14, Ljava/lang/Number;

    invoke-virtual {v14}, Ljava/lang/Number;->intValue()I

    move-result v14

    if-ne v14, v13, :cond_e

    move v14, v13

    goto :goto_9

    :cond_e
    goto :goto_8

    :cond_f
    const/4 v14, 0x0

    :goto_9
    if-eqz v14, :cond_11

    .line 100
    invoke-interface {v2}, Ljava/util/Collection;->isEmpty()Z

    move-result v5

    if-nez v5, :cond_11

    .line 101
    invoke-interface {v2}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    move-result-object v2

    :goto_a
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    move-result v5

    if-eqz v5, :cond_11

    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v5

    check-cast v5, Ljava/lang/Number;

    invoke-virtual {v5}, Ljava/lang/Number;->intValue()I

    move-result v5

    if-ne v5, v13, :cond_10

    goto :goto_a

    :cond_10
    new-instance v0, Ljava/lang/IllegalArgumentException;

    const-string v1, "All sessionTypes should be high-speed when any of them is high-speed"

    .line 102
    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    throw v0

    :cond_11
    if-eqz v14, :cond_16

    .line 103
    iget-object v2, v0, Lqr;->e:Lxx;

    .line 104
    invoke-interface {v8}, Ljava/util/Map;->values()Ljava/util/Collection;

    move-result-object v5

    invoke-static {v5}, Lzws;->bd(Ljava/lang/Iterable;)Ljava/util/List;

    move-result-object v5

    invoke-static {v5}, Lxx;->e(Ljava/util/List;)Ljava/util/List;

    move-result-object v5

    new-instance v15, Ljava/util/ArrayList;

    .line 105
    invoke-direct {v15}, Ljava/util/ArrayList;-><init>()V

    .line 106
    invoke-interface {v5}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    move-result-object v5

    :goto_b
    invoke-interface {v5}, Ljava/util/Iterator;->hasNext()Z

    move-result v16

    if-eqz v16, :cond_13

    invoke-interface {v5}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v10

    move-object v13, v10

    check-cast v13, Landroid/util/Size;

    .line 107
    invoke-virtual {v2}, Lxx;->b()Ljava/util/List;

    move-result-object v9

    invoke-interface {v9, v13}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    move-result v9

    if-eqz v9, :cond_12

    .line 108
    invoke-interface {v15, v10}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    :cond_12
    goto :goto_b

    :cond_13
    new-instance v2, Ljava/util/LinkedHashMap;

    .line 109
    invoke-interface {v8}, Ljava/util/Map;->size()I

    move-result v5

    invoke-static {v5}, Lzws;->Y(I)I

    move-result v5

    invoke-direct {v2, v5}, Ljava/util/LinkedHashMap;-><init>(I)V

    .line 110
    invoke-interface {v8}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    move-result-object v5

    .line 111
    invoke-interface {v5}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    move-result-object v5

    :goto_c
    invoke-interface {v5}, Ljava/util/Iterator;->hasNext()Z

    move-result v9

    if-eqz v9, :cond_17

    invoke-interface {v5}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v9

    .line 112
    check-cast v9, Ljava/util/Map$Entry;

    .line 113
    invoke-interface {v9}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    move-result-object v10

    .line 114
    invoke-interface {v9}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    move-result-object v9

    check-cast v9, Ljava/util/List;

    new-instance v13, Ljava/util/ArrayList;

    .line 115
    invoke-direct {v13}, Ljava/util/ArrayList;-><init>()V

    .line 116
    invoke-interface {v9}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    move-result-object v9

    :goto_d
    invoke-interface {v9}, Ljava/util/Iterator;->hasNext()Z

    move-result v16

    if-eqz v16, :cond_15

    move-object/from16 p4, v5

    invoke-interface {v9}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v5

    move-object/from16 p5, v7

    move-object v7, v5

    check-cast v7, Landroid/util/Size;

    .line 117
    invoke-interface {v15, v7}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    move-result v7

    if-eqz v7, :cond_14

    .line 118
    invoke-interface {v13, v5}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    :cond_14
    move-object/from16 v5, p4

    move-object/from16 v7, p5

    goto :goto_d

    .line 119
    :cond_15
    invoke-interface {v2, v10, v13}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    goto :goto_c

    :cond_16
    move-object v2, v8

    :cond_17
    move-object/from16 p5, v7

    .line 120
    sget-object v5, Lxy;->a:Laqw;

    .line 121
    invoke-interface {v8}, Ljava/util/Map;->keySet()Ljava/util/Set;

    move-result-object v5

    invoke-static {v5}, Lzws;->bd(Ljava/lang/Iterable;)Ljava/util/List;

    move-result-object v5

    .line 122
    invoke-static {v3, v5}, Lxy;->d(Ljava/util/List;Ljava/util/List;)Z

    move-result v5

    iget-object v7, v0, Lqr;->f:Ljava/util/List;

    .line 123
    invoke-interface {v7}, Ljava/util/Collection;->isEmpty()Z

    move-result v8

    const/4 v9, 0x2

    if-nez v8, :cond_1c

    if-eqz v5, :cond_1c

    new-instance v5, Ljava/util/LinkedHashMap;

    .line 124
    invoke-interface {v2}, Ljava/util/Map;->size()I

    move-result v8

    invoke-static {v8}, Lzws;->Y(I)I

    move-result v8

    invoke-direct {v5, v8}, Ljava/util/LinkedHashMap;-><init>(I)V

    .line 125
    invoke-interface {v2}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    move-result-object v2

    .line 126
    invoke-interface {v2}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    move-result-object v2

    :goto_e
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    move-result v8

    if-eqz v8, :cond_1b

    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v8

    .line 127
    check-cast v8, Ljava/util/Map$Entry;

    .line 128
    invoke-interface {v8}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    move-result-object v10

    .line 129
    invoke-interface {v8}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    move-result-object v13

    check-cast v13, Latk;

    invoke-interface {v8}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    move-result-object v8

    check-cast v8, Ljava/util/List;

    instance-of v15, v13, Larn;

    if-eqz v15, :cond_1a

    .line 130
    check-cast v13, Larn;

    invoke-virtual {v13}, Larn;->I()Z

    move-result v15

    if-eqz v15, :cond_1a

    .line 131
    invoke-virtual {v13}, Larn;->G()I

    move-result v15

    if-ne v15, v9, :cond_1a

    .line 132
    invoke-static {v13}, Lauh;->x(Latk;)Z

    move-result v13

    if-nez v13, :cond_1a

    new-instance v13, Ljava/util/ArrayList;

    .line 133
    invoke-direct {v13}, Ljava/util/ArrayList;-><init>()V

    .line 134
    invoke-interface {v8}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    move-result-object v8

    :goto_f
    invoke-interface {v8}, Ljava/util/Iterator;->hasNext()Z

    move-result v15

    if-eqz v15, :cond_19

    invoke-interface {v8}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v15

    move-object v9, v15

    check-cast v9, Landroid/util/Size;

    .line 135
    invoke-interface {v7, v9}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    move-result v9

    if-eqz v9, :cond_18

    .line 136
    invoke-interface {v13, v15}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    :cond_18
    goto :goto_f

    :cond_19
    move-object v8, v13

    .line 137
    :cond_1a
    invoke-interface {v5, v10, v8}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    const/4 v9, 0x2

    goto :goto_e

    :cond_1b
    move-object v2, v5

    .line 138
    :cond_1c
    invoke-interface {v2}, Ljava/util/Map;->keySet()Ljava/util/Set;

    move-result-object v5

    invoke-static {v5}, Lzws;->bd(Ljava/lang/Iterable;)Ljava/util/List;

    move-result-object v5

    new-instance v7, Ljava/util/ArrayList;

    .line 139
    invoke-direct {v7}, Ljava/util/ArrayList;-><init>()V

    new-instance v8, Ljava/util/ArrayList;

    .line 140
    invoke-direct {v8}, Ljava/util/ArrayList;-><init>()V

    .line 141
    invoke-interface {v5}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object v9

    :goto_10
    invoke-interface {v9}, Ljava/util/Iterator;->hasNext()Z

    move-result v10

    if-eqz v10, :cond_1e

    invoke-interface {v9}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v10

    check-cast v10, Latk;

    .line 142
    invoke-interface {v10}, Latk;->C()I

    move-result v10

    .line 143
    invoke-static {v10}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v10

    invoke-interface {v8, v10}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    move-result v13

    if-nez v13, :cond_1d

    .line 144
    invoke-interface {v8, v10}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    :cond_1d
    goto :goto_10

    .line 145
    :cond_1e
    invoke-static {v8}, Lzws;->ax(Ljava/util/List;)V

    .line 146
    invoke-static {v8}, Ljava/util/Collections;->reverse(Ljava/util/List;)V

    .line 147
    invoke-interface {v8}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object v8

    :goto_11
    invoke-interface {v8}, Ljava/util/Iterator;->hasNext()Z

    move-result v9

    if-eqz v9, :cond_21

    invoke-interface {v8}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v9

    check-cast v9, Ljava/lang/Number;

    invoke-virtual {v9}, Ljava/lang/Number;->intValue()I

    move-result v9

    .line 148
    invoke-interface {v5}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object v10

    :goto_12
    invoke-interface {v10}, Ljava/util/Iterator;->hasNext()Z

    move-result v13

    if-eqz v13, :cond_20

    invoke-interface {v10}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v13

    check-cast v13, Latk;

    .line 149
    invoke-interface {v13}, Latk;->C()I

    move-result v15

    if-ne v9, v15, :cond_1f

    .line 150
    invoke-interface {v5, v13}, Ljava/util/List;->indexOf(Ljava/lang/Object;)I

    move-result v13

    invoke-static {v13}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v13

    invoke-interface {v7, v13}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    :cond_1f
    goto :goto_12

    :cond_20
    goto :goto_11

    :cond_21
    iget-object v8, v0, Lqr;->g:Lryf;

    .line 151
    invoke-virtual {v8, v3, v5, v7}, Lryf;->a(Ljava/util/List;Ljava/util/List;Ljava/util/List;)Ljava/util/Map;

    move-result-object v19

    const-string v8, "CXCP"

    const/4 v9, 0x3

    .line 152
    invoke-static {v8, v9}, Lamq;->f(Ljava/lang/String;I)Z

    move-result v8

    if-eqz v8, :cond_22

    .line 153
    invoke-static/range {v19 .. v19}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 154
    :cond_22
    invoke-interface {v3}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object v8

    :goto_13
    invoke-interface {v8}, Ljava/util/Iterator;->hasNext()Z

    move-result v10

    const/16 v13, 0x1005

    if-eqz v10, :cond_23

    invoke-interface {v8}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v10

    check-cast v10, Lapi;

    iget v10, v10, Lapi;->b:I

    if-eq v10, v13, :cond_24

    goto :goto_13

    .line 155
    :cond_23
    invoke-interface {v2}, Ljava/util/Map;->keySet()Ljava/util/Set;

    move-result-object v8

    invoke-interface {v8}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    move-result-object v8

    :goto_14
    invoke-interface {v8}, Ljava/util/Iterator;->hasNext()Z

    move-result v10

    if-eqz v10, :cond_26

    invoke-interface {v8}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v10

    check-cast v10, Latk;

    .line 156
    invoke-interface {v10}, Latk;->b()I

    move-result v10

    if-ne v10, v13, :cond_25

    :cond_24
    const/4 v13, 0x1

    goto :goto_15

    :cond_25
    goto :goto_14

    :cond_26
    const/4 v13, 0x0

    .line 157
    :goto_15
    invoke-interface {v3}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object v8

    const/4 v10, 0x0

    :goto_16
    invoke-interface {v8}, Ljava/util/Iterator;->hasNext()Z

    move-result v15

    if-eqz v15, :cond_27

    invoke-interface {v8}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v15

    check-cast v15, Lapi;

    iget-boolean v15, v15, Lapi;->i:Z

    .line 158
    invoke-static {v15, v10}, Lqr;->f(ZLjava/lang/Boolean;)V

    .line 159
    invoke-static {v15}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    move-result-object v10

    goto :goto_16

    .line 160
    :cond_27
    invoke-interface {v5}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object v8

    :goto_17
    invoke-interface {v8}, Ljava/util/Iterator;->hasNext()Z

    move-result v15

    if-eqz v15, :cond_28

    invoke-interface {v8}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v15

    check-cast v15, Latk;

    .line 161
    invoke-interface {v15}, Latk;->x()Z

    move-result v15

    .line 162
    invoke-static {v15, v10}, Lqr;->f(ZLjava/lang/Boolean;)V

    .line 163
    invoke-static {v15}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    move-result-object v10

    goto :goto_17

    :cond_28
    if-eqz v10, :cond_29

    .line 164
    invoke-virtual {v10}, Ljava/lang/Boolean;->booleanValue()Z

    move-result v8

    goto :goto_18

    :cond_29
    const/4 v8, 0x0

    .line 165
    :goto_18
    sget-object v10, Lasz;->a:Landroid/util/Range;

    const-string v15, "FRAME_RATE_RANGE_UNSPECIFIED"

    invoke-static {v10, v15}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 166
    invoke-interface {v3}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object v15

    move-object v9, v10

    :goto_19
    invoke-interface {v15}, Ljava/util/Iterator;->hasNext()Z

    move-result v16

    if-eqz v16, :cond_2a

    invoke-interface {v15}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v16

    move-object/from16 v20, v2

    move-object/from16 v2, v16

    check-cast v2, Lapi;

    iget-object v2, v2, Lapi;->h:Landroid/util/Range;

    .line 167
    invoke-static {v2, v9, v8}, Lqr;->h(Landroid/util/Range;Landroid/util/Range;Z)Landroid/util/Range;

    move-result-object v9

    move-object/from16 v2, v20

    goto :goto_19

    :cond_2a
    move-object/from16 v20, v2

    .line 168
    invoke-interface {v7}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object v2

    :goto_1a
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    move-result v15

    if-eqz v15, :cond_2b

    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v15

    check-cast v15, Ljava/lang/Number;

    invoke-virtual {v15}, Ljava/lang/Number;->intValue()I

    move-result v15

    .line 169
    invoke-interface {v5, v15}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v15

    check-cast v15, Latk;

    invoke-interface {v15, v10}, Latk;->f(Landroid/util/Range;)Landroid/util/Range;

    move-result-object v15

    invoke-static {v15}, Lacyo;->c(Ljava/lang/Object;)V

    .line 170
    invoke-static {v15, v9, v8}, Lqr;->h(Landroid/util/Range;Landroid/util/Range;Z)Landroid/util/Range;

    move-result-object v9

    goto :goto_1a

    .line 171
    :cond_2b
    invoke-static {v8}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    move-result-object v2

    new-instance v8, Lactk;

    invoke-direct {v8, v2, v9}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    iget-object v2, v8, Lactk;->a:Ljava/lang/Object;

    .line 172
    check-cast v2, Ljava/lang/Boolean;

    invoke-virtual {v2}, Ljava/lang/Boolean;->booleanValue()Z

    move-result v18

    iget-object v2, v8, Lactk;->b:Ljava/lang/Object;

    move-object/from16 v17, v2

    check-cast v17, Landroid/util/Range;

    sget-object v2, Latp;->d:Latp;

    const-string v8, "CXCP"

    const/4 v9, 0x3

    .line 173
    invoke-static {v8, v9}, Lamq;->f(Ljava/lang/String;I)Z

    if-ne v12, v2, :cond_2c

    iget-boolean v8, v0, Lqr;->b:Z

    if-nez v8, :cond_2c

    if-eqz p6, :cond_2c

    .line 174
    new-instance v0, Ljava/lang/IllegalArgumentException;

    const-string v1, "Preview stabilization is not supported by the camera."

    .line 175
    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    throw v0

    .line 176
    :cond_2c
    invoke-static/range {v17 .. v17}, Lacyo;->c(Ljava/lang/Object;)V

    .line 177
    invoke-interface/range {v19 .. v19}, Ljava/util/Map;->values()Ljava/util/Collection;

    move-result-object v8

    invoke-interface {v8}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    move-result-object v8

    :goto_1b
    invoke-interface {v8}, Ljava/util/Iterator;->hasNext()Z

    move-result v15

    if-eqz v15, :cond_2d

    invoke-interface {v8}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v15

    check-cast v15, Lalf;

    iget v15, v15, Lalf;->j:I

    const/16 v9, 0xa

    if-eq v15, v9, :cond_2e

    goto :goto_1b

    :cond_2d
    const/16 v9, 0x8

    :cond_2e
    new-instance v8, Lqp;

    const/16 v16, 0x0

    move/from16 v15, p6

    move-object/from16 v28, v10

    move v10, v9

    move-object v9, v8

    const/4 v8, 0x1

    .line 178
    invoke-direct/range {v9 .. v18}, Lqp;-><init>(IZLatp;ZZZZLandroid/util/Range;Z)V

    .line 179
    invoke-virtual {v0, v9}, Lqr;->j(Lqp;)V

    .line 180
    invoke-interface/range {v19 .. v19}, Ljava/util/Map;->values()Ljava/util/Collection;

    move-result-object v10

    if-eqz p6, :cond_34

    .line 181
    sget-object v11, Lalf;->d:Lalf;

    .line 182
    invoke-interface {v10, v11}, Ljava/util/Collection;->contains(Ljava/lang/Object;)Z

    move-result v10

    if-eqz v17, :cond_2f

    .line 183
    invoke-virtual/range {v17 .. v17}, Landroid/util/Range;->getUpper()Ljava/lang/Comparable;

    move-result-object v11

    check-cast v11, Ljava/lang/Integer;

    if-eqz v11, :cond_2f

    invoke-virtual {v11}, Ljava/lang/Integer;->intValue()I

    move-result v11

    const/16 v14, 0x3c

    if-ne v11, v14, :cond_2f

    add-int/lit8 v10, v10, 0x1

    :cond_2f
    sget-object v11, Latp;->c:Latp;

    if-eq v12, v11, :cond_30

    if-ne v12, v2, :cond_31

    :cond_30
    add-int/lit8 v10, v10, 0x1

    :cond_31
    if-eqz v13, :cond_32

    add-int/lit8 v10, v10, 0x1

    :cond_32
    if-le v10, v8, :cond_33

    const/4 v13, 0x2

    goto :goto_1c

    :cond_33
    if-ne v10, v8, :cond_34

    const/4 v13, 0x3

    goto :goto_1c

    :cond_34
    move v13, v8

    .line 184
    :goto_1c
    const-string v2, "CXCP"

    const/4 v10, 0x3

    .line 185
    invoke-static {v2, v10}, Lamq;->f(Ljava/lang/String;I)Z

    move-result v2

    if-eqz v2, :cond_37

    if-eq v13, v8, :cond_36

    const/4 v2, 0x2

    if-eq v13, v2, :cond_35

    .line 186
    const-string v2, "WITHOUT_FEATURE_COMBO_FIRST_AND_THEN_WITH_IT"

    goto :goto_1d

    .line 187
    :cond_35
    const-string v2, "WITH_FEATURE_COMBO"

    goto :goto_1d

    :cond_36
    const-string v2, "WITHOUT_FEATURE_COMBO"

    .line 188
    :goto_1d
    invoke-virtual {v2}, Ljava/lang/Object;->toString()Ljava/lang/String;

    :cond_37
    add-int/lit8 v13, v13, -0x1

    const/16 v2, 0x37f

    if-eqz v13, :cond_3b

    if-eq v13, v8, :cond_38

    const/4 v11, 0x0

    const/4 v12, 0x0

    .line 189
    :try_start_4
    invoke-static {v9, v11, v12, v2}, Lqp;->a(Lqp;ZLandroid/util/Range;I)Lqp;

    move-result-object v14

    invoke-virtual {v0, v14}, Lqr;->j(Lqp;)V
    :try_end_4
    .catch Ljava/lang/IllegalArgumentException; {:try_start_4 .. :try_end_4} :catch_1

    move-object v13, v0

    move-object v15, v3

    move-object/from16 v17, v5

    move-object/from16 v18, v7

    move-object/from16 v16, v20

    .line 190
    :try_start_5
    invoke-virtual/range {v13 .. v19}, Lqr;->i(Lqp;Ljava/util/List;Ljava/util/Map;Ljava/util/List;Ljava/util/List;Ljava/util/Map;)Latf;

    move-result-object v0
    :try_end_5
    .catch Ljava/lang/IllegalArgumentException; {:try_start_5 .. :try_end_5} :catch_2

    goto :goto_1f

    :catch_1
    move-object v13, v0

    move-object v15, v3

    move-object/from16 v17, v5

    move-object/from16 v18, v7

    move-object/from16 v16, v20

    .line 191
    :catch_2
    const-string v0, "CXCP"

    .line 192
    invoke-static {v0, v10}, Lamq;->f(Ljava/lang/String;I)Z

    const/4 v12, 0x0

    .line 193
    invoke-static {v9, v8, v12, v2}, Lqp;->a(Lqp;ZLandroid/util/Range;I)Lqp;

    move-result-object v14

    invoke-virtual {v13, v14}, Lqr;->j(Lqp;)V

    .line 194
    invoke-virtual/range {v13 .. v19}, Lqr;->i(Lqp;Ljava/util/List;Ljava/util/Map;Ljava/util/List;Ljava/util/List;Ljava/util/Map;)Latf;

    move-result-object v0

    goto :goto_1f

    :cond_38
    move-object v13, v0

    move-object v15, v3

    move-object/from16 v17, v5

    move-object/from16 v18, v7

    move-object/from16 v16, v20

    .line 195
    iget-boolean v0, v9, Lqp;->g:Z

    if-eqz v0, :cond_39

    iget-object v0, v9, Lqp;->i:Landroid/util/Range;

    move-object/from16 v2, v28

    if-ne v0, v2, :cond_39

    iget-boolean v2, v9, Lqp;->h:Z

    if-eqz v2, :cond_3a

    .line 196
    sget-object v0, Laob;->a:Landroid/util/Range;

    goto :goto_1e

    .line 197
    :cond_39
    iget-object v0, v9, Lqp;->i:Landroid/util/Range;

    :cond_3a
    :goto_1e
    const/16 v2, 0x27f

    .line 198
    invoke-static {v9, v8, v0, v2}, Lqp;->a(Lqp;ZLandroid/util/Range;I)Lqp;

    move-result-object v14

    .line 199
    invoke-virtual {v13, v14}, Lqr;->j(Lqp;)V

    .line 200
    invoke-virtual/range {v13 .. v19}, Lqr;->i(Lqp;Ljava/util/List;Ljava/util/Map;Ljava/util/List;Ljava/util/List;Ljava/util/Map;)Latf;

    move-result-object v0

    goto :goto_1f

    :cond_3b
    move-object v13, v0

    move-object v15, v3

    move-object/from16 v17, v5

    move-object/from16 v18, v7

    move-object/from16 v16, v20

    const/4 v11, 0x0

    const/4 v12, 0x0

    .line 201
    invoke-static {v9, v11, v12, v2}, Lqp;->a(Lqp;ZLandroid/util/Range;I)Lqp;

    move-result-object v14

    invoke-virtual {v13, v14}, Lqr;->j(Lqp;)V

    .line 202
    invoke-virtual/range {v13 .. v19}, Lqr;->i(Lqp;Ljava/util/List;Ljava/util/Map;Ljava/util/List;Ljava/util/List;Ljava/util/Map;)Latf;

    move-result-object v0

    .line 203
    :goto_1f
    invoke-interface/range {p5 .. p5}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    move-result-object v2

    invoke-interface {v2}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    move-result-object v2

    :goto_20
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    move-result v3

    if-eqz v3, :cond_3d

    iget-object v3, v0, Latf;->a:Ljava/util/Map;

    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v5

    check-cast v5, Ljava/util/Map$Entry;

    .line 204
    invoke-interface {v5}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    move-result-object v7

    .line 205
    invoke-interface {v5}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    move-result-object v5

    invoke-interface {v3, v5}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v3

    if-eqz v3, :cond_3c

    .line 206
    invoke-interface {v6, v7, v3}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    goto :goto_20

    .line 207
    :cond_3c
    new-instance v0, Ljava/lang/IllegalArgumentException;

    const-string v1, "Required value was null."

    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    throw v0

    .line 208
    :cond_3d
    iget-object v0, v0, Latf;->b:Ljava/util/Map;

    .line 209
    invoke-interface {v0}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    move-result-object v0

    invoke-interface {v0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    move-result-object v0

    :goto_21
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    move-result v2

    if-eqz v2, :cond_42

    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v2

    check-cast v2, Ljava/util/Map$Entry;

    .line 210
    invoke-interface {v2}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    move-result-object v3

    invoke-interface {v4, v3}, Ljava/util/Map;->containsKey(Ljava/lang/Object;)Z

    move-result v3

    if-eqz v3, :cond_3f

    .line 211
    invoke-interface {v2}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    move-result-object v3

    invoke-interface {v4, v3}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v3

    if-eqz v3, :cond_3e

    .line 212
    invoke-interface {v2}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    move-result-object v2

    .line 213
    invoke-interface {v6, v3, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    goto :goto_22

    .line 214
    :cond_3e
    new-instance v0, Ljava/lang/IllegalArgumentException;

    const-string v1, "Required value was null."

    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    throw v0

    :cond_3f
    :goto_22
    goto :goto_21

    :catchall_1
    move-exception v0

    .line 215
    monitor-exit v5

    throw v0

    .line 216
    :cond_40
    invoke-static {v5}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    move-result-object v0

    const-string v1, "No such camera id in supported combination list: "

    new-instance v2, Ljava/lang/IllegalArgumentException;

    invoke-virtual {v1, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v0

    .line 217
    invoke-direct {v2, v0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    throw v2

    :catchall_2
    move-exception v0

    .line 218
    monitor-exit v2

    throw v0

    .line 219
    :cond_41
    new-instance v0, Ljava/lang/IllegalStateException;

    const-string v1, "Required value was null."

    .line 220
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    throw v0

    .line 221
    :cond_42
    new-instance v0, Lavo;

    invoke-direct {v0, v6}, Lavo;-><init>(Ljava/util/Map;)V

    new-instance v2, Lavo;

    .line 222
    iget-object v1, v1, Landroid/util/Pair;->first:Ljava/lang/Object;

    const-string v3, "first"

    invoke-static {v1, v3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    check-cast v1, Ljava/util/Map;

    iget-object v0, v0, Lavo;->a:Ljava/util/Map;

    invoke-static {v1, v0}, Lzws;->ac(Ljava/util/Map;Ljava/util/Map;)Ljava/util/Map;

    move-result-object v0

    invoke-direct {v2, v0}, Lavo;-><init>(Ljava/util/Map;)V

    return-object v2
.end method
