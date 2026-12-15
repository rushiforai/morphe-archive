.class public final Ltb;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Ljava/lang/Object;

.field public b:Z

.field private final c:Lta;

.field private final d:Lup;

.field private final e:Lsl;

.field private final f:Lqu;

.field private final g:Lsd;

.field private final h:Lzk;

.field private final i:Lalb;

.field private final j:Landroid/hardware/camera2/params/DynamicRangeProfiles;

.field private k:Z

.field private final l:Lagb;

.field private final m:Lsl;

.field private final n:Laxn;


# direct methods
.method public constructor <init>(Lta;Lup;Lsl;Laxn;Lqu;Lsd;Lzk;Lalb;Lagb;)V
    .locals 1

    .line 1
    const-string v0, "callbackMap"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v0, "requestListener"

    .line 7
    .line 8
    invoke-static {p2, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    const-string v0, "cameraQuirks"

    .line 12
    .line 13
    invoke-static {p4, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 14
    .line 15
    .line 16
    const-string v0, "zslControl"

    .line 17
    .line 18
    invoke-static {p5, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 19
    .line 20
    .line 21
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 22
    .line 23
    .line 24
    iput-object p1, p0, Ltb;->c:Lta;

    .line 25
    .line 26
    iput-object p2, p0, Ltb;->d:Lup;

    .line 27
    .line 28
    iput-object p3, p0, Ltb;->e:Lsl;

    .line 29
    .line 30
    iput-object p4, p0, Ltb;->n:Laxn;

    .line 31
    .line 32
    iput-object p5, p0, Ltb;->f:Lqu;

    .line 33
    .line 34
    iput-object p6, p0, Ltb;->g:Lsd;

    .line 35
    .line 36
    iput-object p7, p0, Ltb;->h:Lzk;

    .line 37
    .line 38
    iput-object p8, p0, Ltb;->i:Lalb;

    .line 39
    .line 40
    iput-object p9, p0, Ltb;->l:Lagb;

    .line 41
    .line 42
    new-instance p1, Lsl;

    .line 43
    .line 44
    const/4 p2, 0x0

    .line 45
    invoke-direct {p1, p2}, Lsl;-><init>([S)V

    .line 46
    .line 47
    .line 48
    iput-object p1, p0, Ltb;->m:Lsl;

    .line 49
    .line 50
    sget p1, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 51
    .line 52
    const/16 p3, 0x21

    .line 53
    .line 54
    if-lt p1, p3, :cond_1

    .line 55
    .line 56
    if-eqz p7, :cond_1

    .line 57
    .line 58
    invoke-static {p7}, Ljz;->I(Lzk;)Lsl;

    .line 59
    .line 60
    .line 61
    move-result-object p1

    .line 62
    sget p2, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 63
    .line 64
    if-lt p2, p3, :cond_0

    .line 65
    .line 66
    iget-object p1, p1, Lsl;->a:Ljava/lang/Object;

    .line 67
    .line 68
    invoke-interface {p1}, Lrb;->a()Landroid/hardware/camera2/params/DynamicRangeProfiles;

    .line 69
    .line 70
    .line 71
    move-result-object p2

    .line 72
    goto :goto_0

    .line 73
    :cond_0
    sget p0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 74
    .line 75
    new-instance p1, Ljava/lang/StringBuilder;

    .line 76
    .line 77
    const-string p2, "DynamicRangesCompat can only be converted to DynamicRangeProfiles on API 33 or higher. is not supported on API "

    .line 78
    .line 79
    invoke-direct {p1, p2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 80
    .line 81
    .line 82
    invoke-virtual {p1, p0}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 83
    .line 84
    .line 85
    const-string p0, " (requires API 33)"

    .line 86
    .line 87
    invoke-virtual {p1, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 88
    .line 89
    .line 90
    invoke-virtual {p1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 91
    .line 92
    .line 93
    move-result-object p0

    .line 94
    new-instance p1, Ljava/lang/IllegalStateException;

    .line 95
    .line 96
    invoke-direct {p1, p0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 97
    .line 98
    .line 99
    throw p1

    .line 100
    :cond_1
    :goto_0
    iput-object p2, p0, Ltb;->j:Landroid/hardware/camera2/params/DynamicRangeProfiles;

    .line 101
    .line 102
    new-instance p1, Ljava/lang/Object;

    .line 103
    .line 104
    invoke-direct {p1}, Ljava/lang/Object;-><init>()V

    .line 105
    .line 106
    .line 107
    iput-object p1, p0, Ltb;->a:Ljava/lang/Object;

    .line 108
    .line 109
    const/4 p1, 0x1

    .line 110
    iput-boolean p1, p0, Ltb;->b:Z

    .line 111
    .line 112
    return-void
.end method

.method private static final c(Lasu;)Lsy;
    .locals 2

    .line 1
    new-instance v0, Lsy;

    .line 2
    .line 3
    invoke-virtual {p0}, Lasu;->d()Laqz;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    const-string v1, "getImplementationOptions(...)"

    .line 8
    .line 9
    invoke-static {p0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 10
    .line 11
    .line 12
    invoke-direct {v0, p0}, Lsy;-><init>(Laqz;)V

    .line 13
    .line 14
    .line 15
    return-object v0
.end method


# virtual methods
.method public final a()V
    .locals 2

    .line 1
    iget-object v0, p0, Ltb;->a:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    const/4 v1, 0x0

    .line 5
    :try_start_0
    iput-boolean v1, p0, Ltb;->b:Z

    .line 6
    .line 7
    iget-object v1, p0, Ltb;->l:Lagb;

    .line 8
    .line 9
    if-eqz v1, :cond_0

    .line 10
    .line 11
    iget-object p0, p0, Ltb;->e:Lsl;

    .line 12
    .line 13
    iget-object p0, p0, Lsl;->a:Ljava/lang/Object;

    .line 14
    .line 15
    check-cast p0, Ljava/lang/String;

    .line 16
    .line 17
    invoke-virtual {v1, p0}, Lagb;->c(Ljava/lang/String;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 18
    .line 19
    .line 20
    :cond_0
    monitor-exit v0

    .line 21
    return-void

    .line 22
    :catchall_0
    move-exception p0

    .line 23
    monitor-exit v0

    .line 24
    throw p0
.end method

.method public final b(ILasu;ZLbfo;Ljava/lang/Integer;Ljava/util/Map;)Lvm;
    .locals 40

    move-object/from16 v0, p0

    move/from16 v8, p1

    move-object/from16 v1, p2

    move-object/from16 v2, p6

    const-string v3, "surfaceConfigOptionsMap"

    invoke-static {v2, v3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 1
    iget-object v3, v0, Ltb;->n:Laxn;

    invoke-virtual {v3}, Laxn;->t()Lya;

    move-result-object v4

    const-class v5, Landroidx/camera/camera2/compat/quirk/CaptureSessionStuckQuirk;

    invoke-virtual {v4, v5}, Lya;->m(Ljava/lang/Class;)Z

    move-result v4

    if-eqz v4, :cond_0

    const-string v4, "CXCP"

    const/4 v5, 0x3

    .line 2
    invoke-static {v4, v5}, Lamq;->f(Ljava/lang/String;I)Z

    :cond_0
    const/4 v4, 0x2

    invoke-static {v8, v4}, Lrfl;->T(II)Z

    move-result v5

    sget-object v6, Landroid/os/Build;->MODEL:Ljava/lang/String;

    const-string v7, "MODEL"

    .line 3
    invoke-static {v6, v7}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    invoke-static {}, Ljava/util/Locale;->getDefault()Ljava/util/Locale;

    move-result-object v7

    const-string v9, "getDefault(...)"

    invoke-static {v7, v9}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    invoke-virtual {v6, v7}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;

    move-result-object v6

    const-string v7, "toLowerCase(...)"

    invoke-static {v6, v7}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v7, "cph"

    const/4 v9, 0x0

    .line 4
    invoke-static {v6, v7, v9}, Lacyo;->Y(Ljava/lang/String;Ljava/lang/String;Z)Z

    move-result v13

    iget-object v6, v0, Ltb;->m:Lsl;

    iget-object v6, v6, Lsl;->a:Ljava/lang/Object;

    const/4 v7, 0x1

    if-eqz v6, :cond_3

    .line 5
    invoke-static {}, Ljz;->w()Z

    move-result v6

    if-nez v6, :cond_2

    .line 6
    invoke-static {}, Ljz;->u()Z

    move-result v6

    if-eqz v6, :cond_1

    .line 7
    invoke-static {}, Ljz;->v()Z

    move-result v6

    if-eqz v6, :cond_2

    :cond_1
    move v15, v7

    goto :goto_0

    :cond_2
    move v15, v5

    goto :goto_0

    :cond_3
    move v15, v9

    :goto_0
    if-eqz v5, :cond_4

    .line 8
    sget-object v6, Lro;->a:Lya;

    const-class v6, Landroidx/camera/camera2/compat/quirk/DisableAbortCapturesOnStopWithSessionProcessorQuirk;

    invoke-static {v6}, Lro;->a(Ljava/lang/Class;)Lase;

    move-result-object v6

    if-nez v6, :cond_5

    .line 9
    :cond_4
    sget-object v6, Lro;->a:Lya;

    const-class v6, Landroidx/camera/camera2/compat/quirk/DisableAbortCapturesOnStopQuirk;

    invoke-static {v6}, Lro;->a(Ljava/lang/Class;)Lase;

    move-result-object v6

    if-nez v6, :cond_5

    sget v6, Landroid/os/Build$VERSION;->SDK_INT:I

    const/16 v10, 0x1e

    if-lt v6, v10, :cond_5

    move v11, v7

    goto :goto_1

    :cond_5
    move v11, v9

    .line 10
    :goto_1
    invoke-virtual {v3}, Laxn;->t()Lya;

    move-result-object v3

    const-class v6, Landroidx/camera/camera2/compat/quirk/QuickSuccessiveImageCaptureFailsRepeatingRequestQuirk;

    .line 11
    invoke-virtual {v3, v6}, Lya;->m(Ljava/lang/Class;)Z

    move-result v3

    new-instance v12, Laie;

    const/4 v6, 0x0

    .line 12
    invoke-direct {v12, v3, v7, v6}, Laie;-><init>(II[B)V

    new-instance v10, Lzd;

    const/16 v16, 0x1

    const/16 v17, 0x9

    const/4 v14, 0x1

    .line 13
    invoke-direct/range {v10 .. v17}, Lzd;-><init>(ZLaie;IZZZI)V

    new-instance v3, Ljava/util/LinkedHashMap;

    .line 14
    invoke-direct {v3}, Ljava/util/LinkedHashMap;-><init>()V

    new-instance v11, Ljava/util/ArrayList;

    .line 15
    invoke-direct {v11}, Ljava/util/ArrayList;-><init>()V

    new-instance v12, Ljava/util/LinkedHashMap;

    .line 16
    invoke-direct {v12}, Ljava/util/LinkedHashMap;-><init>()V

    new-instance v13, Ljava/util/LinkedHashMap;

    .line 17
    invoke-direct {v13}, Ljava/util/LinkedHashMap;-><init>()V

    iget-object v14, v0, Ltb;->a:Ljava/lang/Object;

    monitor-enter v14

    :try_start_0
    iget-boolean v15, v0, Ltb;->b:Z

    if-eqz v15, :cond_10

    iget-boolean v15, v0, Ltb;->k:Z

    iget-boolean v4, v10, Lzd;->d:Z

    iput-boolean v4, v0, Ltb;->k:Z

    .line 18
    iget-object v4, v0, Ltb;->l:Lagb;

    if-eqz v1, :cond_f

    if-eqz v4, :cond_10

    .line 19
    iget-object v7, v0, Ltb;->e:Lsl;

    iget-object v7, v7, Lsl;->a:Ljava/lang/Object;

    new-instance v9, Lapc;

    iget-object v6, v1, Lasu;->c:Ljava/util/List;

    move/from16 v19, v5

    const-string v5, "getDeviceStateCallbacks(...)"

    .line 20
    invoke-static {v6, v5}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    invoke-static {v6}, Lzws;->bd(Ljava/lang/Iterable;)Ljava/util/List;

    move-result-object v5

    iget-object v6, v1, Lasu;->d:Ljava/util/List;

    move-object/from16 v20, v10

    const-string v10, "getSessionStateCallbacks(...)"

    .line 21
    invoke-static {v6, v10}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    invoke-static {v6}, Lzws;->bd(Ljava/lang/Iterable;)Ljava/util/List;

    move-result-object v6

    .line 22
    invoke-direct {v9, v5, v6}, Lapc;-><init>(Ljava/util/List;Ljava/util/List;)V

    iget-object v5, v4, Lagb;->c:Ljava/lang/Object;

    monitor-enter v5
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    :try_start_1
    iget-object v6, v4, Lagb;->f:Ljava/lang/Object;

    if-eqz v7, :cond_6

    new-instance v10, Laju;

    move/from16 v21, v15

    move-object v15, v7

    check-cast v15, Ljava/lang/String;

    invoke-direct {v10, v15}, Laju;-><init>(Ljava/lang/String;)V

    goto :goto_2

    :cond_6
    move/from16 v21, v15

    const/4 v10, 0x0

    .line 23
    :goto_2
    invoke-interface {v6, v10, v9}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    iget-object v4, v4, Lagb;->d:Ljava/lang/Object;

    .line 24
    invoke-interface {v4}, Ljava/util/Map;->values()Ljava/util/Collection;

    move-result-object v4

    invoke-interface {v4}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    move-result-object v4

    :goto_3
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    move-result v6

    if-eqz v6, :cond_e

    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v6

    check-cast v6, Ltf;

    iget-object v10, v6, Ltf;->a:Ljava/lang/String;

    if-nez v10, :cond_7

    if-nez v7, :cond_8

    goto :goto_4

    :cond_7
    if-eqz v7, :cond_8

    .line 25
    invoke-static {v10, v7}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    move-result v15

    if-nez v15, :cond_9

    :cond_8
    if-eqz v7, :cond_9

    if-nez v10, :cond_d

    :cond_9
    :goto_4
    if-nez v21, :cond_b

    .line 26
    iget-boolean v10, v6, Ltf;->d:Z

    if-nez v10, :cond_b

    iget-object v10, v6, Ltf;->c:Ljava/util/List;

    if-nez v10, :cond_a

    iget-object v10, v6, Ltf;->b:Ljava/util/List;

    iput-object v10, v6, Ltf;->c:Ljava/util/List;

    :cond_a
    iget-object v10, v9, Lapc;->a:Ljava/lang/Object;

    .line 27
    invoke-virtual {v6, v10}, Ltf;->a(Ljava/util/List;)V

    goto :goto_5

    :cond_b
    iget-object v10, v6, Ltf;->c:Ljava/util/List;

    if-eqz v10, :cond_c

    .line 28
    invoke-virtual {v6, v10}, Ltf;->a(Ljava/util/List;)V

    :cond_c
    const/4 v10, 0x0

    iput-object v10, v6, Ltf;->c:Ljava/util/List;

    .line 29
    invoke-virtual {v6}, Ltf;->b()V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    :cond_d
    :goto_5
    goto :goto_3

    .line 30
    :cond_e
    :try_start_2
    monitor-exit v5

    goto :goto_6

    :catchall_0
    move-exception v0

    monitor-exit v5

    throw v0

    :cond_f
    move/from16 v19, v5

    move-object/from16 v20, v10

    if-eqz v4, :cond_11

    .line 31
    iget-object v5, v0, Ltb;->e:Lsl;

    iget-object v5, v5, Lsl;->a:Ljava/lang/Object;

    check-cast v5, Ljava/lang/String;

    .line 32
    invoke-virtual {v4, v5}, Lagb;->c(Ljava/lang/String;)V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    goto :goto_6

    :cond_10
    move/from16 v19, v5

    move-object/from16 v20, v10

    .line 33
    :cond_11
    :goto_6
    monitor-exit v14

    if-eqz v1, :cond_35

    .line 34
    invoke-static {v1}, Ltb;->c(Lasu;)Lsy;

    move-result-object v4

    invoke-virtual {v1}, Lasu;->b()I

    move-result v5

    .line 35
    invoke-virtual {v4, v5}, Lsy;->a(I)I

    move-result v4

    const/4 v5, -0x1

    if-ne v4, v5, :cond_12

    const/4 v4, 0x1

    :cond_12
    iget-object v6, v0, Ltb;->g:Lsd;

    new-instance v7, Labh;

    invoke-direct {v7, v4}, Labh;-><init>(I)V

    .line 36
    invoke-interface {v6, v7}, Lsd;->a(Labh;)Ljava/util/Map;

    move-result-object v6

    invoke-interface {v12, v6}, Ljava/util/Map;->putAll(Ljava/util/Map;)V

    invoke-virtual {v1}, Lasu;->d()Laqz;

    move-result-object v6

    const-string v7, "getImplementationOptions(...)"

    .line 37
    invoke-static {v6, v7}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    invoke-static {v6}, La;->bO(Laqz;)Ljava/util/Map;

    move-result-object v6

    invoke-interface {v12, v6}, Ljava/util/Map;->putAll(Ljava/util/Map;)V

    iget-object v6, v1, Lasu;->g:Laqv;

    iget-object v6, v6, Laqv;->e:Laqz;

    const-string v7, "getImplementationOptions(...)"

    .line 38
    invoke-static {v6, v7}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v7, "<this>"

    .line 39
    invoke-static {v6, v7}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    new-instance v7, Ljava/util/LinkedHashMap;

    .line 40
    invoke-direct {v7}, Ljava/util/LinkedHashMap;-><init>()V

    .line 41
    invoke-interface {v6}, Laqz;->t()Ljava/util/Set;

    move-result-object v9

    invoke-interface {v9}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    move-result-object v9

    :goto_7
    invoke-interface {v9}, Ljava/util/Iterator;->hasNext()Z

    move-result v10

    if-eqz v10, :cond_15

    invoke-interface {v9}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v10

    check-cast v10, Laqw;

    iget-object v14, v10, Laqw;->a:Ljava/lang/String;

    const-string v15, "camera2.sessionParameter.option."

    const/4 v5, 0x0

    .line 42
    invoke-static {v14, v15, v5}, Lacyo;->Y(Ljava/lang/String;Ljava/lang/String;Z)Z

    move-result v14

    if-eqz v14, :cond_14

    iget-object v5, v10, Laqw;->b:Ljava/lang/Object;

    .line 43
    instance-of v14, v5, Landroid/hardware/camera2/CaptureRequest$Key;

    const/4 v15, 0x1

    if-eq v15, v14, :cond_13

    const/4 v5, 0x0

    :cond_13
    if-eqz v5, :cond_14

    .line 44
    invoke-interface {v6, v10}, Laqz;->m(Laqw;)Ljava/lang/Object;

    move-result-object v10

    if-eqz v10, :cond_14

    .line 45
    invoke-interface {v7, v5, v10}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    :cond_14
    goto :goto_7

    .line 46
    :cond_15
    invoke-interface {v12, v7}, Ljava/util/Map;->putAll(Ljava/util/Map;)V

    const/4 v5, 0x2

    invoke-static {v8, v5}, Lrfl;->T(II)Z

    move-result v6

    if-eqz v6, :cond_16

    .line 47
    sget-object v5, Lael;->a:Laka;

    sget-object v5, Lael;->a:Laka;

    invoke-static/range {p5 .. p5}, Lacyo;->c(Ljava/lang/Object;)V

    move-object/from16 v6, p5

    invoke-interface {v12, v5, v6}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 48
    :cond_16
    invoke-static {v1}, Ltb;->c(Lasu;)Lsy;

    move-result-object v5

    .line 49
    invoke-virtual {v5}, Lsy;->f()Ljava/lang/String;

    move-result-object v5

    iget-object v6, v1, Lasu;->a:Ljava/util/List;

    .line 50
    invoke-interface {v6}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object v6

    const/4 v10, 0x0

    :goto_8
    invoke-interface {v6}, Ljava/util/Iterator;->hasNext()Z

    move-result v7

    if-eqz v7, :cond_33

    invoke-interface {v6}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v7

    check-cast v7, Lass;

    iget-object v9, v7, Lass;->a:Lard;

    const-string v14, "getSurface(...)"

    .line 51
    invoke-static {v9, v14}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    if-nez v5, :cond_17

    iget-object v14, v7, Lass;->c:Ljava/lang/String;

    goto :goto_9

    :cond_17
    move-object v14, v5

    :goto_9
    iget-object v15, v7, Lass;->f:Lalf;

    move/from16 v22, v4

    const-string v4, "getDynamicRange(...)"

    .line 52
    invoke-static {v15, v4}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    iget v4, v7, Lass;->d:I

    .line 53
    invoke-interface {v2, v9}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v23

    move-object/from16 v2, v23

    check-cast v2, Lqs;

    move-object/from16 p5, v5

    if-eqz v2, :cond_18

    iget-object v5, v2, Lqs;->e:Ljava/lang/Long;

    move-object/from16 v23, v5

    iget-object v5, v2, Lqs;->f:Ljava/lang/Integer;

    move-object/from16 v24, v5

    iget-object v5, v2, Lqs;->d:Ljava/lang/Integer;

    goto :goto_a

    :cond_18
    const/4 v5, 0x0

    const/16 v23, 0x0

    const/16 v24, 0x0

    :goto_a
    move-object/from16 v25, v5

    if-eqz v2, :cond_19

    iget-object v5, v2, Lqs;->c:Ljava/lang/Integer;

    if-eqz v5, :cond_19

    .line 54
    invoke-virtual {v5}, Ljava/lang/Integer;->intValue()I

    move-result v5

    goto :goto_b

    .line 55
    :cond_19
    iget v5, v7, Lass;->e:I

    :goto_b
    move-object/from16 v26, v6

    move-object/from16 v27, v7

    if-eqz v23, :cond_1a

    .line 56
    invoke-virtual/range {v23 .. v23}, Ljava/lang/Number;->longValue()J

    move-result-wide v6

    new-instance v15, Laau;

    invoke-direct {v15, v6, v7}, Laau;-><init>(J)V

    move-object/from16 v35, v15

    goto :goto_c

    .line 57
    :cond_1a
    sget v6, Landroid/os/Build$VERSION;->SDK_INT:I

    const/16 v7, 0x21

    if-lt v6, v7, :cond_1d

    new-instance v6, Laau;

    const-wide/16 v7, 0x1

    invoke-direct {v6, v7, v8}, Laau;-><init>(J)V

    iget-object v7, v0, Ltb;->j:Landroid/hardware/camera2/params/DynamicRangeProfiles;

    if-eqz v7, :cond_1c

    .line 58
    sget v8, Lxw;->a:I

    .line 59
    invoke-static {v15, v7}, Lxw;->a(Lalf;Landroid/hardware/camera2/params/DynamicRangeProfiles;)Ljava/lang/Long;

    move-result-object v7

    if-eqz v7, :cond_1b

    .line 60
    invoke-virtual {v7}, Ljava/lang/Long;->longValue()J

    move-result-wide v6

    new-instance v8, Laau;

    invoke-direct {v8, v6, v7}, Laau;-><init>(J)V

    move-object/from16 v35, v8

    goto :goto_c

    :cond_1b
    const-string v7, "CXCP"

    const/4 v8, 0x6

    .line 61
    invoke-static {v7, v8}, Lamq;->f(Ljava/lang/String;I)Z

    move-result v7

    if-eqz v7, :cond_1c

    .line 62
    const-string v7, "Requested dynamic range is not supported. Defaulting to STANDARD dynamic range profile.\nRequested dynamic range:\n "

    invoke-static {v15}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    invoke-static {v15}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    move-result-object v8

    const-string v15, "CXCP"

    invoke-virtual {v7, v8}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v7

    .line 63
    invoke-static {v15, v7}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    :cond_1c
    move-object/from16 v35, v6

    goto :goto_c

    :cond_1d
    const/16 v35, 0x0

    .line 64
    :goto_c
    iget-object v6, v9, Lard;->l:Landroid/util/Size;

    const-string v7, "getPrescribedSize(...)"

    .line 65
    invoke-static {v6, v7}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    iget v7, v9, Lard;->m:I

    if-nez v14, :cond_1e

    const/16 v31, 0x0

    goto :goto_d

    .line 66
    :cond_1e
    invoke-static {v14}, Laki;->k(Ljava/lang/String;)V

    move-object/from16 v31, v14

    :goto_d
    if-eqz v24, :cond_1f

    .line 67
    invoke-virtual/range {v24 .. v24}, Ljava/lang/Integer;->intValue()I

    move-result v4

    new-instance v8, Laav;

    invoke-direct {v8, v4}, Laav;-><init>(I)V

    move-object/from16 v33, v8

    goto :goto_f

    :cond_1f
    const/4 v15, 0x1

    if-eqz v4, :cond_21

    if-eq v4, v15, :cond_20

    const/16 v33, 0x0

    goto :goto_f

    .line 68
    :cond_20
    new-instance v4, Laav;

    const/4 v8, 0x2

    invoke-direct {v4, v8}, Laav;-><init>(I)V

    goto :goto_e

    :cond_21
    new-instance v4, Laav;

    invoke-direct {v4, v15}, Laav;-><init>(I)V

    :goto_e
    move-object/from16 v33, v4

    :goto_f
    if-eqz v25, :cond_22

    .line 69
    invoke-virtual/range {v25 .. v25}, Ljava/lang/Number;->intValue()I

    move-result v4

    new-instance v8, Laba;

    invoke-direct {v8, v4}, Laba;-><init>(I)V

    move-object/from16 v34, v8

    goto :goto_10

    :cond_22
    const/16 v34, 0x0

    :goto_10
    if-eqz p3, :cond_25

    iget-object v4, v9, Lard;->n:Ljava/lang/Class;

    const-class v8, Landroid/media/MediaCodec;

    .line 70
    invoke-static {v4, v8}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    move-result v8

    if-eqz v8, :cond_23

    sget-object v4, Laaw;->e:Laaw;

    goto :goto_11

    .line 71
    :cond_23
    const-class v8, Landroid/view/SurfaceHolder;

    .line 72
    invoke-static {v4, v8}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    move-result v8

    if-eqz v8, :cond_24

    sget-object v4, Laaw;->b:Laaw;

    goto :goto_11

    :cond_24
    const-class v8, Landroid/graphics/SurfaceTexture;

    .line 73
    invoke-static {v4, v8}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    move-result v4

    if-eqz v4, :cond_25

    sget-object v4, Laaw;->c:Laaw;

    goto :goto_11

    :cond_25
    sget-object v4, Laaw;->a:Laaw;

    :goto_11
    move-object/from16 v32, v4

    if-nez v19, :cond_2a

    .line 74
    iget-object v4, v0, Ltb;->h:Lzk;

    if-eqz v2, :cond_26

    iget-object v8, v2, Lqs;->a:Ljava/lang/Long;

    if-eqz v8, :cond_26

    .line 75
    invoke-virtual {v8}, Ljava/lang/Number;->longValue()J

    move-result-wide v14

    new-instance v8, Laay;

    invoke-direct {v8, v14, v15}, Laay;-><init>(J)V

    goto :goto_12

    :cond_26
    const/4 v8, 0x0

    :goto_12
    sget v14, Landroid/os/Build$VERSION;->SDK_INT:I

    const/16 v15, 0x21

    if-lt v14, v15, :cond_28

    if-eqz v8, :cond_28

    if-eqz v4, :cond_28

    .line 76
    invoke-static {}, Lan$$ExternalSyntheticApiModelOutline0;->m$1()Landroid/hardware/camera2/CameraCharacteristics$Key;

    move-result-object v14

    const-string v15, "SCALER_AVAILABLE_STREAM_USE_CASES"

    invoke-static {v14, v15}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    invoke-interface {v4, v14}, Lzk;->ds(Landroid/hardware/camera2/CameraCharacteristics$Key;)Ljava/lang/Object;

    move-result-object v4

    check-cast v4, [J

    if-eqz v4, :cond_28

    iget-wide v14, v8, Laay;->a:J

    move-object/from16 v29, v6

    move/from16 v30, v7

    const/4 v6, 0x0

    :goto_13
    array-length v7, v4

    if-ge v6, v7, :cond_29

    .line 77
    aget-wide v23, v4, v6

    cmp-long v7, v14, v23

    if-nez v7, :cond_27

    if-ltz v6, :cond_29

    move-object/from16 v36, v8

    goto :goto_15

    :cond_27
    add-int/lit8 v6, v6, 0x1

    goto :goto_13

    :cond_28
    move-object/from16 v29, v6

    move/from16 v30, v7

    :cond_29
    const-string v4, "CXCP"

    const/4 v6, 0x5

    .line 78
    invoke-static {v4, v6}, Lamq;->f(Ljava/lang/String;I)Z

    move-result v4

    if-eqz v4, :cond_2b

    const-string v4, "Expected stream use case for "

    const-string v6, ", "

    const-string v7, " cannot be set!"

    .line 79
    invoke-static {v8, v9, v4, v6, v7}, La;->cg(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    move-result-object v4

    const-string v6, "CXCP"

    .line 80
    invoke-static {v6, v4}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    goto :goto_14

    :cond_2a
    move-object/from16 v29, v6

    move/from16 v30, v7

    :cond_2b
    :goto_14
    const/16 v36, 0x0

    :goto_15
    if-nez v19, :cond_2c

    if-eqz v2, :cond_2c

    iget-object v4, v2, Lqs;->b:Ljava/lang/Long;

    if-eqz v4, :cond_2c

    .line 81
    invoke-virtual {v4}, Ljava/lang/Number;->longValue()J

    move-result-wide v6

    new-instance v4, Laaz;

    invoke-direct {v4, v6, v7}, Laaz;-><init>(J)V

    move-object/from16 v37, v4

    goto :goto_16

    :cond_2c
    const/16 v37, 0x0

    :goto_16
    if-eqz v2, :cond_2d

    iget-object v2, v2, Lqs;->g:Ljava/util/Set;

    if-eqz v2, :cond_2d

    new-instance v4, Ljava/util/ArrayList;

    const/16 v6, 0xa

    .line 82
    invoke-static {v2, v6}, Lzws;->aw(Ljava/lang/Iterable;I)I

    move-result v6

    invoke-direct {v4, v6}, Ljava/util/ArrayList;-><init>(I)V

    .line 83
    invoke-interface {v2}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    move-result-object v2

    :goto_17
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    move-result v6

    if-eqz v6, :cond_2e

    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v6

    .line 84
    check-cast v6, Ljava/lang/Number;

    invoke-virtual {v6}, Ljava/lang/Number;->intValue()I

    move-result v6

    new-instance v7, Laax;

    invoke-direct {v7, v6}, Laax;-><init>(I)V

    invoke-interface {v4, v7}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    goto :goto_17

    .line 85
    :cond_2d
    sget-object v4, Lacuo;->a:Lacuo;

    :cond_2e
    move-object/from16 v38, v4

    const/16 v39, 0x400

    .line 86
    invoke-static/range {v29 .. v39}, Ljz;->P(Landroid/util/Size;ILjava/lang/String;Laaw;Laav;Laba;Laau;Laay;Laaz;Ljava/util/List;I)Laat;

    move-result-object v2

    move-object/from16 v7, v27

    iget-object v4, v7, Lass;->b:Ljava/util/List;

    const-string v6, "getSharedSurfaces(...)"

    .line 87
    invoke-static {v4, v6}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    invoke-static {v4, v9}, Lzws;->aX(Ljava/util/Collection;Ljava/lang/Object;)Ljava/util/List;

    move-result-object v4

    .line 88
    invoke-interface {v4}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object v4

    :goto_18
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    move-result v6

    if-eqz v6, :cond_32

    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v6

    check-cast v6, Lard;

    .line 89
    invoke-static {v2}, Ljz;->Q(Laat;)Lzs;

    move-result-object v7

    .line 90
    invoke-interface {v13, v7, v6}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    const/4 v8, -0x1

    if-eq v5, v8, :cond_30

    .line 91
    invoke-static {v5}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v14

    invoke-interface {v3, v14}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v15

    check-cast v15, Ljava/util/List;

    if-nez v15, :cond_2f

    const/4 v8, 0x1

    new-array v15, v8, [Lzs;

    const/16 v18, 0x0

    aput-object v7, v15, v18

    .line 92
    invoke-static {v15}, Lzws;->ao([Ljava/lang/Object;)Ljava/util/List;

    move-result-object v8

    invoke-interface {v3, v14, v8}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    goto :goto_19

    .line 93
    :cond_2f
    invoke-interface {v15, v7}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 94
    :cond_30
    :goto_19
    invoke-static {v6, v9}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    move-result v8

    if-eqz v8, :cond_31

    iget-object v8, v0, Ltb;->f:Lqu;

    .line 95
    invoke-static {v6}, Lacyo;->c(Ljava/lang/Object;)V

    invoke-interface {v8, v6, v1}, Lqu;->i(Lard;Lasu;)Z

    move-result v6

    if-eqz v6, :cond_31

    move-object v10, v7

    :cond_31
    goto :goto_18

    :cond_32
    move-object/from16 v5, p5

    move-object/from16 v2, p6

    move/from16 v4, v22

    move-object/from16 v6, v26

    goto/16 :goto_8

    :cond_33
    move/from16 v22, v4

    .line 96
    iget-object v2, v1, Lasu;->i:Landroid/hardware/camera2/params/InputConfiguration;

    if-eqz v2, :cond_34

    if-eqz v10, :cond_34

    iget-object v2, v10, Lzs;->a:Ljava/util/List;

    new-instance v4, Laekn;

    .line 97
    invoke-static {v2}, Lzws;->aT(Ljava/util/List;)Ljava/lang/Object;

    move-result-object v2

    check-cast v2, Laat;

    iget v2, v2, Laat;->c:I

    invoke-direct {v4, v10, v2}, Laekn;-><init>(Ljava/lang/Object;I)V

    .line 98
    invoke-interface {v11, v4}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    :cond_34
    move/from16 v6, v22

    goto :goto_1a

    :cond_35
    const/4 v6, 0x1

    :goto_1a
    if-eqz v1, :cond_38

    iget-object v2, v1, Lasu;->g:Laqv;

    .line 99
    invoke-virtual {v2}, Laqv;->a()I

    move-result v4

    .line 100
    invoke-virtual {v2}, Laqv;->b()I

    move-result v2

    const/4 v15, 0x1

    if-eq v4, v15, :cond_37

    if-eq v2, v15, :cond_37

    const/4 v5, 0x2

    if-ne v4, v5, :cond_36

    .line 101
    invoke-static {v5}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v10

    goto :goto_1b

    :cond_36
    if-ne v2, v5, :cond_38

    .line 102
    invoke-static {v15}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v10

    goto :goto_1b

    :cond_37
    const/16 v18, 0x0

    .line 103
    invoke-static/range {v18 .. v18}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v10

    goto :goto_1b

    :cond_38
    const/4 v10, 0x0

    :goto_1b
    if-eqz v1, :cond_39

    .line 104
    invoke-virtual {v1}, Lasu;->c()Landroid/util/Range;

    move-result-object v2

    goto :goto_1c

    :cond_39
    const/4 v2, 0x0

    .line 105
    :goto_1c
    sget-object v4, Lasz;->a:Landroid/util/Range;

    invoke-static {v2, v4}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    move-result v4

    const/4 v15, 0x1

    if-ne v15, v4, :cond_3a

    const/4 v2, 0x0

    .line 106
    :cond_3a
    new-instance v4, Lacvj;

    const/16 v5, 0x8

    .line 107
    invoke-direct {v4, v5}, Lacvj;-><init>(I)V

    if-eqz v19, :cond_3b

    .line 108
    sget-object v5, Lael;->a:Laka;

    sget-object v5, Lael;->c:Laka;

    sget-object v7, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    invoke-interface {v4, v5, v7}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    :cond_3b
    if-eqz v10, :cond_3c

    .line 109
    invoke-virtual {v10}, Ljava/lang/Number;->intValue()I

    move-result v5

    .line 110
    sget-object v7, Landroid/hardware/camera2/CaptureRequest;->CONTROL_VIDEO_STABILIZATION_MODE:Landroid/hardware/camera2/CaptureRequest$Key;

    invoke-static {v5}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v5

    invoke-interface {v4, v7, v5}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 111
    :cond_3c
    sget-object v5, Lael;->a:Laka;

    sget-object v5, Lael;->b:Laka;

    const-string v7, "android.hardware.camera2.CaptureRequest.setTag.CX"

    .line 112
    invoke-interface {v4, v5, v7}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    if-eqz v2, :cond_3d

    .line 113
    sget-object v5, Landroid/hardware/camera2/CaptureRequest;->CONTROL_AE_TARGET_FPS_RANGE:Landroid/hardware/camera2/CaptureRequest$Key;

    invoke-interface {v4, v5, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 114
    :cond_3d
    invoke-virtual {v4}, Lacvj;->e()Ljava/util/Map;

    move-result-object v9

    if-eqz v2, :cond_3e

    .line 115
    sget-object v4, Landroid/hardware/camera2/CaptureRequest;->CONTROL_AE_TARGET_FPS_RANGE:Landroid/hardware/camera2/CaptureRequest$Key;

    invoke-interface {v12, v4, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    :cond_3e
    if-eqz v10, :cond_3f

    .line 116
    invoke-virtual {v10}, Ljava/lang/Number;->intValue()I

    .line 117
    sget-object v2, Landroid/hardware/camera2/CaptureRequest;->CONTROL_VIDEO_STABILIZATION_MODE:Landroid/hardware/camera2/CaptureRequest$Key;

    .line 118
    invoke-interface {v12, v2, v10}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    :cond_3f
    if-eqz v1, :cond_44

    .line 119
    invoke-static {v1}, Ltb;->c(Lasu;)Lsy;

    move-result-object v2

    .line 120
    invoke-virtual {v2}, Lsy;->f()Ljava/lang/String;

    move-result-object v2

    iget-object v4, v1, Lasu;->b:Lass;

    if-eqz v4, :cond_44

    iget-object v5, v4, Lass;->a:Lard;

    const-string v7, "getSurface(...)"

    .line 121
    invoke-static {v5, v7}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    if-nez v2, :cond_40

    iget-object v2, v4, Lass;->c:Ljava/lang/String;

    :cond_40
    move-object v10, v2

    iget v2, v4, Lass;->d:I

    iget-object v4, v5, Lard;->l:Landroid/util/Size;

    const-string v7, "getPrescribedSize(...)"

    .line 122
    invoke-static {v4, v7}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    iget v7, v5, Lard;->m:I

    if-nez v10, :cond_41

    const/16 v23, 0x0

    goto :goto_1d

    .line 123
    :cond_41
    invoke-static {v10}, Laki;->k(Ljava/lang/String;)V

    move-object/from16 v23, v10

    :goto_1d
    const/4 v15, 0x1

    if-eqz v2, :cond_43

    if-eq v2, v15, :cond_42

    const/16 v25, 0x0

    goto :goto_1f

    .line 124
    :cond_42
    new-instance v10, Laav;

    const/4 v8, 0x2

    invoke-direct {v10, v8}, Laav;-><init>(I)V

    goto :goto_1e

    :cond_43
    new-instance v10, Laav;

    invoke-direct {v10, v15}, Laav;-><init>(I)V

    :goto_1e
    move-object/from16 v25, v10

    :goto_1f
    const/16 v30, 0x0

    const/16 v31, 0x7e8

    const/16 v24, 0x0

    const/16 v26, 0x0

    const/16 v27, 0x0

    const/16 v28, 0x0

    const/16 v29, 0x0

    move-object/from16 v21, v4

    move/from16 v22, v7

    .line 125
    invoke-static/range {v21 .. v31}, Ljz;->P(Landroid/util/Size;ILjava/lang/String;Laaw;Laav;Laba;Laau;Laay;Laaz;Ljava/util/List;I)Laat;

    move-result-object v2

    .line 126
    invoke-static {v2}, Ljz;->Q(Laat;)Lzs;

    move-result-object v10

    .line 127
    invoke-interface {v13, v10, v5}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    move-object v5, v10

    goto :goto_20

    :cond_44
    const/4 v5, 0x0

    :goto_20
    iget-object v2, v0, Ltb;->i:Lalb;

    if-eqz v2, :cond_45

    .line 128
    invoke-static {v2}, Lyc;->a(Lalb;)Lyb;

    move-result-object v2

    if-eqz v2, :cond_45

    .line 129
    invoke-static {v2, v12}, Lyc;->b(Lyb;Ljava/util/Map;)V

    :cond_45
    sget v2, Landroid/os/Build$VERSION;->SDK_INT:I

    const/16 v4, 0x22

    if-lt v2, v4, :cond_4a

    if-eqz v1, :cond_46

    .line 130
    invoke-static {v1}, Ltb;->c(Lasu;)Lsy;

    move-result-object v2

    invoke-virtual {v2}, Lsy;->d()Ljava/lang/Integer;

    move-result-object v10

    if-nez v10, :cond_47

    iget-object v1, v1, Lasu;->g:Laqv;

    iget-object v1, v1, Laqv;->e:Laqz;

    if-eqz v1, :cond_46

    .line 131
    new-instance v2, Lsy;

    invoke-direct {v2, v1}, Lsy;-><init>(Laqz;)V

    invoke-virtual {v2}, Lsy;->d()Ljava/lang/Integer;

    move-result-object v10

    goto :goto_21

    :cond_46
    const/4 v10, 0x0

    :cond_47
    :goto_21
    if-eqz v10, :cond_4a

    .line 132
    invoke-virtual {v10}, Ljava/lang/Integer;->intValue()I

    move-result v1

    if-ltz v1, :cond_4a

    .line 133
    invoke-virtual {v10}, Ljava/lang/Integer;->intValue()I

    move-result v1

    invoke-static {}, Lk$$ExternalSyntheticApiModelOutline1;->m()[Landroid/graphics/ColorSpace$Named;

    move-result-object v2

    array-length v2, v2

    if-ge v1, v2, :cond_4a

    .line 134
    invoke-static {}, Lk$$ExternalSyntheticApiModelOutline1;->m()[Landroid/graphics/ColorSpace$Named;

    move-result-object v1

    invoke-virtual {v10}, Ljava/lang/Integer;->intValue()I

    move-result v2

    aget-object v1, v1, v2

    const-string v2, "colorSpaceNamed"

    .line 135
    invoke-static {v1, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 136
    sget-object v2, Lyl;->a:[I

    invoke-static {v1}, Lk$$ExternalSyntheticApiModelOutline1;->m(Landroid/graphics/ColorSpace$Named;)I

    move-result v7

    aget v7, v2, v7

    packed-switch v7, :pswitch_data_0

    sget v7, Landroid/os/Build$VERSION;->SDK_INT:I

    if-ge v7, v4, :cond_48

    goto :goto_23

    .line 137
    :pswitch_0
    const-string v10, "CIE_LAB"

    goto :goto_22

    :pswitch_1
    const-string v10, "CIE_XYZ"

    goto :goto_22

    :pswitch_2
    const-string v10, "ACESCG"

    goto :goto_22

    :pswitch_3
    const-string v10, "ACES"

    goto :goto_22

    :pswitch_4
    const-string v10, "PRO_PHOTO_RGB"

    goto :goto_22

    :pswitch_5
    const-string v10, "ADOBE_RGB"

    goto :goto_22

    :pswitch_6
    const-string v10, "SMPTE_C"

    goto :goto_22

    :pswitch_7
    const-string v10, "NTSC_1953"

    goto :goto_22

    :pswitch_8
    const-string v10, "DISPLAY_P3"

    goto :goto_22

    :pswitch_9
    const-string v10, "DCI_P3"

    goto :goto_22

    :pswitch_a
    const-string v10, "BT2020"

    goto :goto_22

    :pswitch_b
    const-string v10, "BT709"

    goto :goto_22

    :pswitch_c
    const-string v10, "LINEAR_EXTENDED_SRGB"

    goto :goto_22

    :pswitch_d
    const-string v10, "EXTENDED_SRGB"

    goto :goto_22

    :pswitch_e
    const-string v10, "LINEAR_SRGB"

    goto :goto_22

    :pswitch_f
    const-string v10, "SRGB"

    goto :goto_22

    :cond_48
    invoke-static {v1}, Lk$$ExternalSyntheticApiModelOutline1;->m(Landroid/graphics/ColorSpace$Named;)I

    move-result v1

    aget v1, v2, v1

    const/16 v2, 0x11

    if-eq v1, v2, :cond_49

    const/16 v2, 0x12

    if-ne v1, v2, :cond_4a

    const-string v10, "BT2020_PQ"

    goto :goto_22

    :cond_49
    const-string v10, "BT2020_HLG"

    :goto_22
    move-object v15, v10

    goto :goto_24

    :cond_4a
    :goto_23
    const/4 v15, 0x0

    .line 138
    :goto_24
    iget-object v1, v0, Ltb;->e:Lsl;

    .line 139
    invoke-interface {v13}, Ljava/util/Map;->keySet()Ljava/util/Set;

    move-result-object v2

    invoke-static {v2}, Lzws;->bd(Ljava/lang/Iterable;)Ljava/util/List;

    move-result-object v2

    .line 140
    invoke-interface {v3}, Ljava/util/Map;->values()Ljava/util/Collection;

    move-result-object v3

    invoke-static {v3}, Lzws;->bd(Ljava/lang/Iterable;)Ljava/util/List;

    move-result-object v3

    .line 141
    invoke-interface {v11}, Ljava/util/List;->isEmpty()Z

    move-result v4

    const/4 v8, 0x1

    if-eq v8, v4, :cond_4b

    move-object v4, v11

    goto :goto_25

    :cond_4b
    const/4 v4, 0x0

    :goto_25
    const/4 v7, 0x2

    new-array v7, v7, [Labc;

    iget-object v10, v0, Ltb;->c:Lta;

    const/16 v18, 0x0

    aput-object v10, v7, v18

    iget-object v0, v0, Ltb;->d:Lup;

    aput-object v0, v7, v8

    .line 142
    invoke-static {v7}, Lzws;->al([Ljava/lang/Object;)Ljava/util/List;

    move-result-object v10

    .line 143
    invoke-static/range {p4 .. p4}, Lzws;->am(Ljava/lang/Object;)Ljava/util/List;

    move-result-object v11

    new-instance v0, Lzb;

    move-object v7, v12

    sget-object v12, Lacup;->a:Lacup;

    move-object v8, v13

    new-instance v13, Laao;

    const/4 v14, 0x0

    .line 144
    invoke-direct {v13, v14}, Laao;-><init>([B)V

    iget-object v1, v1, Lsl;->a:Ljava/lang/Object;

    check-cast v1, Ljava/lang/String;

    move-object/from16 v16, v8

    move-object/from16 v14, v20

    move/from16 v8, p1

    .line 145
    invoke-direct/range {v0 .. v15}, Lzb;-><init>(Ljava/lang/String;Ljava/util/List;Ljava/util/List;Ljava/util/List;Lzs;ILjava/util/Map;ILjava/util/Map;Ljava/util/List;Ljava/util/List;Ljava/util/Map;Laao;Lzd;Ljava/lang/String;)V

    new-instance v1, Lvm;

    .line 146
    invoke-static/range {v16 .. v16}, Lzws;->af(Ljava/util/Map;)Ljava/util/Map;

    move-result-object v2

    .line 147
    invoke-direct {v1, v0, v2}, Lvm;-><init>(Lzb;Ljava/util/Map;)V

    return-object v1

    :catchall_1
    move-exception v0

    .line 148
    monitor-exit v14

    throw v0

    :pswitch_data_0
    .packed-switch 0x1
        :pswitch_f
        :pswitch_e
        :pswitch_d
        :pswitch_c
        :pswitch_b
        :pswitch_a
        :pswitch_9
        :pswitch_8
        :pswitch_7
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method

.method public final toString()Ljava/lang/String;
    .locals 2

    .line 1
    new-instance v0, Ljava/lang/StringBuilder;

    .line 2
    .line 3
    const-string v1, "CameraGraphConfigProvider<"

    .line 4
    .line 5
    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    iget-object p0, p0, Ltb;->e:Lsl;

    .line 9
    .line 10
    iget-object p0, p0, Lsl;->a:Ljava/lang/Object;

    .line 11
    .line 12
    check-cast p0, Ljava/lang/String;

    .line 13
    .line 14
    invoke-static {p0}, Laju;->a(Ljava/lang/String;)Ljava/lang/String;

    .line 15
    .line 16
    .line 17
    move-result-object p0

    .line 18
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 19
    .line 20
    .line 21
    const/16 p0, 0x3e

    .line 22
    .line 23
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 24
    .line 25
    .line 26
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    return-object p0
.end method
