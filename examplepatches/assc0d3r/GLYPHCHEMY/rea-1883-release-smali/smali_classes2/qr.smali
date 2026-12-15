.class public final Lqr;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field private A:Z

.field private final B:Ljava/util/List;

.field private final C:Lsl;

.field private final D:Lagb;

.field private final E:Lmqe;

.field private final F:Laxn;

.field public final a:Lzk;

.field public b:Z

.field public c:Late;

.field public final d:Lva;

.field public final e:Lxx;

.field public final f:Ljava/util/List;

.field public final g:Lryf;

.field private final h:Lare;

.field private final i:Lanx;

.field private final j:Lrt;

.field private final k:Ljava/lang/String;

.field private final l:I

.field private final m:Ljava/util/List;

.field private final n:Ljava/util/List;

.field private final o:Ljava/util/List;

.field private final p:Ljava/util/List;

.field private final q:Ljava/util/List;

.field private final r:Ljava/util/List;

.field private final s:Ljava/util/Map;

.field private final t:Ljava/util/List;

.field private final u:Ljava/util/List;

.field private v:Z

.field private w:Z

.field private final x:Z

.field private final y:Z

.field private z:Z


# direct methods
.method public constructor <init>(Landroid/content/Context;Lzk;Lare;Lanx;Lrt;)V
    .locals 22

    move-object/from16 v0, p0

    move-object/from16 v1, p1

    move-object/from16 v2, p2

    move-object/from16 v3, p3

    move-object/from16 v4, p5

    const-string v5, "context"

    invoke-static {v1, v5}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v5, "cameraMetadata"

    invoke-static {v2, v5}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v6, "encoderProfilesProvider"

    invoke-static {v3, v6}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v6, "extraSupportedSurfaceCombinationsContainer"

    invoke-static {v4, v6}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 1
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    iput-object v2, v0, Lqr;->a:Lzk;

    iput-object v3, v0, Lqr;->h:Lare;

    move-object/from16 v3, p4

    iput-object v3, v0, Lqr;->i:Lanx;

    iput-object v4, v0, Lqr;->j:Lrt;

    invoke-interface {v2}, Lzk;->b()Ljava/lang/String;

    move-result-object v3

    iput-object v3, v0, Lqr;->k:Ljava/lang/String;

    .line 2
    sget-object v6, Landroid/hardware/camera2/CameraCharacteristics;->INFO_SUPPORTED_HARDWARE_LEVEL:Landroid/hardware/camera2/CameraCharacteristics$Key;

    const-string v7, "INFO_SUPPORTED_HARDWARE_LEVEL"

    invoke-static {v6, v7}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    invoke-interface {v2, v6}, Lzk;->ds(Landroid/hardware/camera2/CameraCharacteristics$Key;)Ljava/lang/Object;

    move-result-object v6

    check-cast v6, Ljava/lang/Integer;

    const/4 v7, 0x2

    if-eqz v6, :cond_0

    invoke-virtual {v6}, Ljava/lang/Integer;->intValue()I

    move-result v6

    goto :goto_0

    :cond_0
    move v6, v7

    :goto_0
    iput v6, v0, Lqr;->l:I

    new-instance v8, Ljava/util/ArrayList;

    .line 3
    invoke-direct {v8}, Ljava/util/ArrayList;-><init>()V

    iput-object v8, v0, Lqr;->m:Ljava/util/List;

    new-instance v8, Ljava/util/ArrayList;

    .line 4
    invoke-direct {v8}, Ljava/util/ArrayList;-><init>()V

    iput-object v8, v0, Lqr;->n:Ljava/util/List;

    new-instance v9, Ljava/util/ArrayList;

    .line 5
    invoke-direct {v9}, Ljava/util/ArrayList;-><init>()V

    iput-object v9, v0, Lqr;->o:Ljava/util/List;

    new-instance v9, Ljava/util/ArrayList;

    .line 6
    invoke-direct {v9}, Ljava/util/ArrayList;-><init>()V

    iput-object v9, v0, Lqr;->p:Ljava/util/List;

    new-instance v9, Ljava/util/ArrayList;

    .line 7
    invoke-direct {v9}, Ljava/util/ArrayList;-><init>()V

    iput-object v9, v0, Lqr;->q:Ljava/util/List;

    new-instance v9, Ljava/util/ArrayList;

    .line 8
    invoke-direct {v9}, Ljava/util/ArrayList;-><init>()V

    iput-object v9, v0, Lqr;->r:Ljava/util/List;

    new-instance v9, Ljava/util/LinkedHashMap;

    .line 9
    invoke-direct {v9}, Ljava/util/LinkedHashMap;-><init>()V

    iput-object v9, v0, Lqr;->s:Ljava/util/Map;

    new-instance v9, Ljava/util/ArrayList;

    .line 10
    invoke-direct {v9}, Ljava/util/ArrayList;-><init>()V

    iput-object v9, v0, Lqr;->t:Ljava/util/List;

    new-instance v9, Ljava/util/ArrayList;

    .line 11
    invoke-direct {v9}, Ljava/util/ArrayList;-><init>()V

    iput-object v9, v0, Lqr;->u:Ljava/util/List;

    .line 12
    const-string v9, "<this>"

    invoke-static {v2, v9}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    sget v10, Landroid/os/Build$VERSION;->SDK_INT:I

    const/16 v11, 0x21

    if-lt v10, v11, :cond_2

    .line 13
    invoke-static {v2, v5}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 14
    invoke-static {v2, v9}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 15
    sget-object v9, Landroid/hardware/camera2/CameraCharacteristics;->CONTROL_AVAILABLE_VIDEO_STABILIZATION_MODES:Landroid/hardware/camera2/CameraCharacteristics$Key;

    const-string v10, "CONTROL_AVAILABLE_VIDEO_STABILIZATION_MODES"

    invoke-static {v9, v10}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    invoke-interface {v2, v9}, Lzk;->ds(Landroid/hardware/camera2/CameraCharacteristics$Key;)Ljava/lang/Object;

    move-result-object v9

    check-cast v9, [I

    if-nez v9, :cond_1

    sget-object v9, Lzj;->b:[I

    .line 16
    :cond_1
    invoke-static {v9, v7}, Lacsp;->v([II)Z

    move-result v9

    goto :goto_1

    :cond_2
    const/4 v9, 0x0

    :goto_1
    iput-boolean v9, v0, Lqr;->b:Z

    new-instance v9, Ljava/util/ArrayList;

    .line 17
    invoke-direct {v9}, Ljava/util/ArrayList;-><init>()V

    iput-object v9, v0, Lqr;->B:Ljava/util/List;

    .line 18
    sget-object v9, Landroid/hardware/camera2/CameraCharacteristics;->SCALER_STREAM_CONFIGURATION_MAP:Landroid/hardware/camera2/CameraCharacteristics$Key;

    const-string v10, "SCALER_STREAM_CONFIGURATION_MAP"

    invoke-static {v9, v10}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    invoke-interface {v2, v9}, Lzk;->ds(Landroid/hardware/camera2/CameraCharacteristics$Key;)Ljava/lang/Object;

    move-result-object v9

    check-cast v9, Landroid/hardware/camera2/params/StreamConfigurationMap;

    if-eqz v9, :cond_19

    .line 19
    new-instance v10, Lagb;

    .line 20
    invoke-direct {v10, v9, v2}, Lagb;-><init>(Landroid/hardware/camera2/params/StreamConfigurationMap;Lzk;)V

    iput-object v10, v0, Lqr;->D:Lagb;

    new-instance v9, Laxn;

    .line 21
    invoke-direct {v9, v2, v10}, Laxn;-><init>(Lzk;Lagb;)V

    iput-object v9, v0, Lqr;->F:Laxn;

    new-instance v10, Lmqe;

    .line 22
    invoke-virtual {v9}, Laxn;->t()Lya;

    move-result-object v9

    invoke-direct {v10, v9}, Lmqe;-><init>(Lya;)V

    iput-object v10, v0, Lqr;->E:Lmqe;

    .line 23
    sget-object v9, Lva;->e:La;

    invoke-virtual {v9, v1}, La;->bG(Landroid/content/Context;)Lva;

    move-result-object v9

    iput-object v9, v0, Lqr;->d:Lva;

    new-instance v9, Lsl;

    .line 24
    invoke-direct {v9}, Lsl;-><init>()V

    iput-object v9, v0, Lqr;->C:Lsl;

    new-instance v9, Lryf;

    .line 25
    invoke-direct {v9, v2}, Lryf;-><init>(Lzk;)V

    iput-object v9, v0, Lqr;->g:Lryf;

    .line 26
    new-instance v9, Lxx;

    invoke-direct {v9, v2}, Lxx;-><init>(Lzk;)V

    iput-object v9, v0, Lqr;->e:Lxx;

    .line 27
    invoke-static {v2}, Lqx;->a(Lzk;)Ljava/util/List;

    move-result-object v9

    iput-object v9, v0, Lqr;->f:Ljava/util/List;

    .line 28
    sget-object v9, Landroid/hardware/camera2/CameraCharacteristics;->REQUEST_AVAILABLE_CAPABILITIES:Landroid/hardware/camera2/CameraCharacteristics$Key;

    const-string v10, "REQUEST_AVAILABLE_CAPABILITIES"

    invoke-static {v9, v10}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    invoke-interface {v2, v9}, Lzk;->ds(Landroid/hardware/camera2/CameraCharacteristics$Key;)Ljava/lang/Object;

    move-result-object v2

    .line 29
    check-cast v2, [I

    const/4 v9, 0x6

    const/4 v10, 0x1

    const/4 v13, 0x3

    if-eqz v2, :cond_3

    .line 30
    invoke-static {v2, v13}, Lacsp;->v([II)Z

    move-result v14

    iput-boolean v14, v0, Lqr;->v:Z

    .line 31
    invoke-static {v2, v9}, Lacsp;->v([II)Z

    move-result v14

    iput-boolean v14, v0, Lqr;->w:Z

    const/16 v14, 0x10

    .line 32
    invoke-static {v2, v14}, Lacsp;->v([II)Z

    move-result v14

    iput-boolean v14, v0, Lqr;->z:Z

    .line 33
    invoke-static {v2, v10}, Lacsp;->v([II)Z

    move-result v2

    iput-boolean v2, v0, Lqr;->A:Z

    :cond_3
    iget-boolean v2, v0, Lqr;->v:Z

    iget-boolean v14, v0, Lqr;->w:Z

    new-instance v15, Ljava/util/ArrayList;

    .line 34
    invoke-direct {v15}, Ljava/util/ArrayList;-><init>()V

    move/from16 p3, v7

    new-instance v7, Ljava/util/ArrayList;

    .line 35
    invoke-direct {v7}, Ljava/util/ArrayList;-><init>()V

    move/from16 p2, v9

    new-instance v9, Lya;

    const/16 p4, 0x0

    const/4 v12, 0x0

    .line 36
    invoke-direct {v9, v12, v12}, Lya;-><init>([C[B)V

    .line 37
    sget-object v16, Latd;->a:Lata;

    sget-object v11, Latc;->a:Latc;

    sget-object v13, Latb;->k:Latb;

    invoke-static {v11, v13}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v10

    invoke-virtual {v9, v10}, Lya;->j(Latd;)V

    .line 38
    invoke-interface {v7, v9}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    new-instance v9, Lya;

    .line 39
    invoke-direct {v9, v12, v12}, Lya;-><init>([C[B)V

    sget-object v10, Latc;->c:Latc;

    .line 40
    invoke-static {v10, v13}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v12

    invoke-virtual {v9, v12}, Lya;->j(Latd;)V

    .line 41
    invoke-interface {v7, v9}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    new-instance v9, Lya;

    const/4 v12, 0x0

    .line 42
    invoke-direct {v9, v12, v12}, Lya;-><init>([C[B)V

    sget-object v12, Latc;->b:Latc;

    .line 43
    invoke-static {v12, v13}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v1

    invoke-virtual {v9, v1}, Lya;->j(Latd;)V

    .line 44
    invoke-interface {v7, v9}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    new-instance v1, Lya;

    const/4 v9, 0x0

    .line 45
    invoke-direct {v1, v9, v9}, Lya;-><init>([C[B)V

    sget-object v9, Latb;->d:Latb;

    move/from16 v19, v2

    .line 46
    invoke-static {v11, v9}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v2

    invoke-virtual {v1, v2}, Lya;->j(Latd;)V

    .line 47
    invoke-static {v10, v13}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v2

    invoke-virtual {v1, v2}, Lya;->j(Latd;)V

    .line 48
    invoke-interface {v7, v1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    new-instance v1, Lya;

    const/4 v2, 0x0

    .line 49
    invoke-direct {v1, v2, v2}, Lya;-><init>([C[B)V

    .line 50
    invoke-static {v12, v9}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v2

    invoke-virtual {v1, v2}, Lya;->j(Latd;)V

    .line 51
    invoke-static {v10, v13}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v2

    invoke-virtual {v1, v2}, Lya;->j(Latd;)V

    .line 52
    invoke-interface {v7, v1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    new-instance v1, Lya;

    const/4 v2, 0x0

    .line 53
    invoke-direct {v1, v2, v2}, Lya;-><init>([C[B)V

    .line 54
    invoke-static {v11, v9}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v2

    invoke-virtual {v1, v2}, Lya;->j(Latd;)V

    .line 55
    invoke-static {v11, v9}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v2

    invoke-virtual {v1, v2}, Lya;->j(Latd;)V

    .line 56
    invoke-interface {v7, v1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    new-instance v1, Lya;

    const/4 v2, 0x0

    .line 57
    invoke-direct {v1, v2, v2}, Lya;-><init>([C[B)V

    .line 58
    invoke-static {v11, v9}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v2

    invoke-virtual {v1, v2}, Lya;->j(Latd;)V

    .line 59
    invoke-static {v12, v9}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v2

    invoke-virtual {v1, v2}, Lya;->j(Latd;)V

    .line 60
    invoke-interface {v7, v1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    new-instance v1, Lya;

    const/4 v2, 0x0

    .line 61
    invoke-direct {v1, v2, v2}, Lya;-><init>([C[B)V

    .line 62
    invoke-static {v11, v9}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v2

    invoke-virtual {v1, v2}, Lya;->j(Latd;)V

    .line 63
    invoke-static {v12, v9}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v2

    invoke-virtual {v1, v2}, Lya;->j(Latd;)V

    .line 64
    invoke-static {v10, v13}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v2

    invoke-virtual {v1, v2}, Lya;->j(Latd;)V

    .line 65
    invoke-interface {v7, v1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 66
    invoke-interface {v15, v7}, Ljava/util/List;->addAll(Ljava/util/Collection;)Z

    const/4 v1, 0x4

    if-eqz v6, :cond_4

    const/4 v2, 0x1

    if-eq v6, v2, :cond_4

    const/4 v2, 0x3

    if-eq v6, v2, :cond_4

    if-eq v6, v1, :cond_4

    move/from16 v20, v1

    move/from16 v21, v14

    goto/16 :goto_2

    .line 67
    :cond_4
    new-instance v2, Ljava/util/ArrayList;

    .line 68
    invoke-direct {v2}, Ljava/util/ArrayList;-><init>()V

    new-instance v7, Lya;

    move/from16 v20, v1

    const/4 v1, 0x0

    .line 69
    invoke-direct {v7, v1, v1}, Lya;-><init>([C[B)V

    .line 70
    invoke-static {v11, v9}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v1

    invoke-virtual {v7, v1}, Lya;->j(Latd;)V

    sget-object v1, Latb;->j:Latb;

    move/from16 v21, v14

    .line 71
    invoke-static {v11, v1}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v14

    invoke-virtual {v7, v14}, Lya;->j(Latd;)V

    .line 72
    invoke-interface {v2, v7}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    new-instance v7, Lya;

    const/4 v14, 0x0

    .line 73
    invoke-direct {v7, v14, v14}, Lya;-><init>([C[B)V

    .line 74
    invoke-static {v11, v9}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v14

    invoke-virtual {v7, v14}, Lya;->j(Latd;)V

    .line 75
    invoke-static {v12, v1}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v14

    invoke-virtual {v7, v14}, Lya;->j(Latd;)V

    .line 76
    invoke-interface {v2, v7}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    new-instance v7, Lya;

    const/4 v14, 0x0

    .line 77
    invoke-direct {v7, v14, v14}, Lya;-><init>([C[B)V

    .line 78
    invoke-static {v12, v9}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v14

    invoke-virtual {v7, v14}, Lya;->j(Latd;)V

    .line 79
    invoke-static {v12, v1}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v14

    invoke-virtual {v7, v14}, Lya;->j(Latd;)V

    .line 80
    invoke-interface {v2, v7}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    new-instance v7, Lya;

    const/4 v14, 0x0

    .line 81
    invoke-direct {v7, v14, v14}, Lya;-><init>([C[B)V

    .line 82
    invoke-static {v11, v9}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v14

    invoke-virtual {v7, v14}, Lya;->j(Latd;)V

    .line 83
    invoke-static {v11, v1}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v14

    invoke-virtual {v7, v14}, Lya;->j(Latd;)V

    .line 84
    invoke-static {v10, v1}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v14

    invoke-virtual {v7, v14}, Lya;->j(Latd;)V

    .line 85
    invoke-interface {v2, v7}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    new-instance v7, Lya;

    const/4 v14, 0x0

    .line 86
    invoke-direct {v7, v14, v14}, Lya;-><init>([C[B)V

    .line 87
    invoke-static {v11, v9}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v14

    invoke-virtual {v7, v14}, Lya;->j(Latd;)V

    .line 88
    invoke-static {v12, v1}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v14

    invoke-virtual {v7, v14}, Lya;->j(Latd;)V

    .line 89
    invoke-static {v10, v1}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v1

    invoke-virtual {v7, v1}, Lya;->j(Latd;)V

    .line 90
    invoke-interface {v2, v7}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    new-instance v1, Lya;

    const/4 v14, 0x0

    .line 91
    invoke-direct {v1, v14, v14}, Lya;-><init>([C[B)V

    .line 92
    invoke-static {v12, v9}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v7

    invoke-virtual {v1, v7}, Lya;->j(Latd;)V

    .line 93
    invoke-static {v12, v9}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v7

    invoke-virtual {v1, v7}, Lya;->j(Latd;)V

    .line 94
    invoke-static {v10, v13}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v7

    invoke-virtual {v1, v7}, Lya;->j(Latd;)V

    .line 95
    invoke-interface {v2, v1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 96
    invoke-interface {v15, v2}, Ljava/util/List;->addAll(Ljava/util/Collection;)Z

    :goto_2
    const/4 v2, 0x1

    if-eq v6, v2, :cond_5

    const/4 v2, 0x3

    if-ne v6, v2, :cond_6

    .line 97
    :cond_5
    new-instance v1, Ljava/util/ArrayList;

    .line 98
    invoke-direct {v1}, Ljava/util/ArrayList;-><init>()V

    new-instance v2, Lya;

    const/4 v14, 0x0

    .line 99
    invoke-direct {v2, v14, v14}, Lya;-><init>([C[B)V

    .line 100
    invoke-static {v11, v9}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v7

    invoke-virtual {v2, v7}, Lya;->j(Latd;)V

    .line 101
    invoke-static {v11, v13}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v7

    invoke-virtual {v2, v7}, Lya;->j(Latd;)V

    .line 102
    invoke-interface {v1, v2}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    new-instance v2, Lya;

    .line 103
    invoke-direct {v2, v14, v14}, Lya;-><init>([C[B)V

    .line 104
    invoke-static {v11, v9}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v7

    invoke-virtual {v2, v7}, Lya;->j(Latd;)V

    .line 105
    invoke-static {v12, v13}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v7

    invoke-virtual {v2, v7}, Lya;->j(Latd;)V

    .line 106
    invoke-interface {v1, v2}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    new-instance v2, Lya;

    .line 107
    invoke-direct {v2, v14, v14}, Lya;-><init>([C[B)V

    .line 108
    invoke-static {v12, v9}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v7

    invoke-virtual {v2, v7}, Lya;->j(Latd;)V

    .line 109
    invoke-static {v12, v13}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v7

    invoke-virtual {v2, v7}, Lya;->j(Latd;)V

    .line 110
    invoke-interface {v1, v2}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    new-instance v2, Lya;

    .line 111
    invoke-direct {v2, v14, v14}, Lya;-><init>([C[B)V

    .line 112
    invoke-static {v11, v9}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v7

    invoke-virtual {v2, v7}, Lya;->j(Latd;)V

    .line 113
    invoke-static {v11, v9}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v7

    invoke-virtual {v2, v7}, Lya;->j(Latd;)V

    .line 114
    invoke-static {v10, v13}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v7

    invoke-virtual {v2, v7}, Lya;->j(Latd;)V

    .line 115
    invoke-interface {v1, v2}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    new-instance v2, Lya;

    .line 116
    invoke-direct {v2, v14, v14}, Lya;-><init>([C[B)V

    sget-object v7, Latb;->a:Latb;

    .line 117
    invoke-static {v12, v7}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v14

    invoke-virtual {v2, v14}, Lya;->j(Latd;)V

    .line 118
    invoke-static {v11, v9}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v14

    invoke-virtual {v2, v14}, Lya;->j(Latd;)V

    .line 119
    invoke-static {v12, v13}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v14

    invoke-virtual {v2, v14}, Lya;->j(Latd;)V

    .line 120
    invoke-interface {v1, v2}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    new-instance v2, Lya;

    const/4 v14, 0x0

    .line 121
    invoke-direct {v2, v14, v14}, Lya;-><init>([C[B)V

    .line 122
    invoke-static {v12, v7}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v7

    invoke-virtual {v2, v7}, Lya;->j(Latd;)V

    .line 123
    invoke-static {v12, v9}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v7

    invoke-virtual {v2, v7}, Lya;->j(Latd;)V

    .line 124
    invoke-static {v12, v13}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v7

    invoke-virtual {v2, v7}, Lya;->j(Latd;)V

    .line 125
    invoke-interface {v1, v2}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 126
    invoke-interface {v15, v1}, Ljava/util/List;->addAll(Ljava/util/Collection;)Z

    :cond_6
    if-eqz v19, :cond_7

    .line 127
    new-instance v1, Ljava/util/ArrayList;

    .line 128
    invoke-direct {v1}, Ljava/util/ArrayList;-><init>()V

    new-instance v2, Lya;

    const/4 v14, 0x0

    .line 129
    invoke-direct {v2, v14, v14}, Lya;-><init>([C[B)V

    sget-object v7, Latc;->e:Latc;

    .line 130
    invoke-static {v7, v13}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v14

    invoke-virtual {v2, v14}, Lya;->j(Latd;)V

    .line 131
    invoke-interface {v1, v2}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    new-instance v2, Lya;

    const/4 v14, 0x0

    .line 132
    invoke-direct {v2, v14, v14}, Lya;-><init>([C[B)V

    .line 133
    invoke-static {v11, v9}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v14

    invoke-virtual {v2, v14}, Lya;->j(Latd;)V

    .line 134
    invoke-static {v7, v13}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v14

    invoke-virtual {v2, v14}, Lya;->j(Latd;)V

    .line 135
    invoke-interface {v1, v2}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    new-instance v2, Lya;

    const/4 v14, 0x0

    .line 136
    invoke-direct {v2, v14, v14}, Lya;-><init>([C[B)V

    .line 137
    invoke-static {v12, v9}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v14

    invoke-virtual {v2, v14}, Lya;->j(Latd;)V

    .line 138
    invoke-static {v7, v13}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v14

    invoke-virtual {v2, v14}, Lya;->j(Latd;)V

    .line 139
    invoke-interface {v1, v2}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    new-instance v2, Lya;

    const/4 v14, 0x0

    .line 140
    invoke-direct {v2, v14, v14}, Lya;-><init>([C[B)V

    .line 141
    invoke-static {v11, v9}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v14

    invoke-virtual {v2, v14}, Lya;->j(Latd;)V

    .line 142
    invoke-static {v11, v9}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v14

    invoke-virtual {v2, v14}, Lya;->j(Latd;)V

    .line 143
    invoke-static {v7, v13}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v14

    invoke-virtual {v2, v14}, Lya;->j(Latd;)V

    .line 144
    invoke-interface {v1, v2}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    new-instance v2, Lya;

    const/4 v14, 0x0

    .line 145
    invoke-direct {v2, v14, v14}, Lya;-><init>([C[B)V

    .line 146
    invoke-static {v11, v9}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v14

    invoke-virtual {v2, v14}, Lya;->j(Latd;)V

    .line 147
    invoke-static {v12, v9}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v14

    invoke-virtual {v2, v14}, Lya;->j(Latd;)V

    .line 148
    invoke-static {v7, v13}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v14

    invoke-virtual {v2, v14}, Lya;->j(Latd;)V

    .line 149
    invoke-interface {v1, v2}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    new-instance v2, Lya;

    const/4 v14, 0x0

    .line 150
    invoke-direct {v2, v14, v14}, Lya;-><init>([C[B)V

    .line 151
    invoke-static {v12, v9}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v14

    invoke-virtual {v2, v14}, Lya;->j(Latd;)V

    .line 152
    invoke-static {v12, v9}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v14

    invoke-virtual {v2, v14}, Lya;->j(Latd;)V

    .line 153
    invoke-static {v7, v13}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v14

    invoke-virtual {v2, v14}, Lya;->j(Latd;)V

    .line 154
    invoke-interface {v1, v2}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    new-instance v2, Lya;

    const/4 v14, 0x0

    .line 155
    invoke-direct {v2, v14, v14}, Lya;-><init>([C[B)V

    .line 156
    invoke-static {v11, v9}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v14

    invoke-virtual {v2, v14}, Lya;->j(Latd;)V

    .line 157
    invoke-static {v10, v13}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v14

    invoke-virtual {v2, v14}, Lya;->j(Latd;)V

    .line 158
    invoke-static {v7, v13}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v14

    invoke-virtual {v2, v14}, Lya;->j(Latd;)V

    .line 159
    invoke-interface {v1, v2}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    new-instance v2, Lya;

    const/4 v14, 0x0

    .line 160
    invoke-direct {v2, v14, v14}, Lya;-><init>([C[B)V

    .line 161
    invoke-static {v12, v9}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v14

    invoke-virtual {v2, v14}, Lya;->j(Latd;)V

    .line 162
    invoke-static {v10, v13}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v14

    invoke-virtual {v2, v14}, Lya;->j(Latd;)V

    .line 163
    invoke-static {v7, v13}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v7

    invoke-virtual {v2, v7}, Lya;->j(Latd;)V

    .line 164
    invoke-interface {v1, v2}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 165
    invoke-interface {v15, v1}, Ljava/util/List;->addAll(Ljava/util/Collection;)Z

    :cond_7
    if-eqz v21, :cond_8

    if-nez v6, :cond_8

    new-instance v1, Ljava/util/ArrayList;

    .line 166
    invoke-direct {v1}, Ljava/util/ArrayList;-><init>()V

    new-instance v2, Lya;

    const/4 v14, 0x0

    .line 167
    invoke-direct {v2, v14, v14}, Lya;-><init>([C[B)V

    .line 168
    invoke-static {v11, v9}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v6

    invoke-virtual {v2, v6}, Lya;->j(Latd;)V

    .line 169
    invoke-static {v11, v13}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v6

    invoke-virtual {v2, v6}, Lya;->j(Latd;)V

    .line 170
    invoke-interface {v1, v2}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    new-instance v2, Lya;

    .line 171
    invoke-direct {v2, v14, v14}, Lya;-><init>([C[B)V

    .line 172
    invoke-static {v11, v9}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v6

    invoke-virtual {v2, v6}, Lya;->j(Latd;)V

    .line 173
    invoke-static {v12, v13}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v6

    invoke-virtual {v2, v6}, Lya;->j(Latd;)V

    .line 174
    invoke-interface {v1, v2}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    new-instance v2, Lya;

    .line 175
    invoke-direct {v2, v14, v14}, Lya;-><init>([C[B)V

    .line 176
    invoke-static {v12, v9}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v6

    invoke-virtual {v2, v6}, Lya;->j(Latd;)V

    .line 177
    invoke-static {v12, v13}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v6

    invoke-virtual {v2, v6}, Lya;->j(Latd;)V

    .line 178
    invoke-interface {v1, v2}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 179
    invoke-interface {v15, v1}, Ljava/util/List;->addAll(Ljava/util/Collection;)Z

    goto :goto_3

    :cond_8
    const/4 v2, 0x3

    if-ne v6, v2, :cond_9

    .line 180
    new-instance v1, Ljava/util/ArrayList;

    .line 181
    invoke-direct {v1}, Ljava/util/ArrayList;-><init>()V

    new-instance v2, Lya;

    const/4 v14, 0x0

    .line 182
    invoke-direct {v2, v14, v14}, Lya;-><init>([C[B)V

    .line 183
    invoke-static {v11, v9}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v6

    invoke-virtual {v2, v6}, Lya;->j(Latd;)V

    sget-object v6, Latb;->a:Latb;

    .line 184
    invoke-static {v11, v6}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v7

    invoke-virtual {v2, v7}, Lya;->j(Latd;)V

    .line 185
    invoke-static {v12, v13}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v7

    invoke-virtual {v2, v7}, Lya;->j(Latd;)V

    sget-object v7, Latc;->e:Latc;

    .line 186
    invoke-static {v7, v13}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v14

    invoke-virtual {v2, v14}, Lya;->j(Latd;)V

    .line 187
    invoke-interface {v1, v2}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    new-instance v2, Lya;

    const/4 v14, 0x0

    .line 188
    invoke-direct {v2, v14, v14}, Lya;-><init>([C[B)V

    .line 189
    invoke-static {v11, v9}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v14

    invoke-virtual {v2, v14}, Lya;->j(Latd;)V

    .line 190
    invoke-static {v11, v6}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v6

    invoke-virtual {v2, v6}, Lya;->j(Latd;)V

    .line 191
    invoke-static {v10, v13}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v6

    invoke-virtual {v2, v6}, Lya;->j(Latd;)V

    .line 192
    invoke-static {v7, v13}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v6

    invoke-virtual {v2, v6}, Lya;->j(Latd;)V

    .line 193
    invoke-interface {v1, v2}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 194
    invoke-interface {v15, v1}, Ljava/util/List;->addAll(Ljava/util/Collection;)Z

    .line 195
    :cond_9
    :goto_3
    invoke-interface {v8, v15}, Ljava/util/List;->addAll(Ljava/util/Collection;)Z

    .line 196
    const-string v1, "cameraId"

    invoke-static {v3, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    new-instance v2, Ljava/util/ArrayList;

    .line 197
    invoke-direct {v2}, Ljava/util/ArrayList;-><init>()V

    iget-object v6, v4, Lrt;->a:Landroidx/camera/camera2/compat/quirk/ExtraSupportedSurfaceCombinationsQuirk;

    if-eqz v6, :cond_d

    .line 198
    invoke-static {v3, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 199
    invoke-static {}, Lkz;->E()Z

    move-result v1

    if-eqz v1, :cond_a

    new-instance v1, Ljava/util/ArrayList;

    .line 200
    invoke-direct {v1}, Ljava/util/ArrayList;-><init>()V

    const-string v6, "1"

    .line 201
    invoke-static {v3, v6}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    move-result v6

    if-eqz v6, :cond_c

    sget-object v6, Landroidx/camera/camera2/compat/quirk/ExtraSupportedSurfaceCombinationsQuirk;->c:Lya;

    .line 202
    invoke-interface {v1, v6}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    goto :goto_4

    .line 203
    :cond_a
    invoke-static {}, Lkz;->F()Z

    move-result v1

    if-nez v1, :cond_b

    .line 204
    invoke-static {}, Lkz;->G()Z

    move-result v1

    if-nez v1, :cond_b

    .line 205
    sget-object v1, Lacuo;->a:Lacuo;

    goto :goto_4

    .line 206
    :cond_b
    sget-object v1, Landroidx/camera/camera2/compat/quirk/ExtraSupportedSurfaceCombinationsQuirk;->d:Lya;

    .line 207
    invoke-static {v1}, Lzws;->aj(Ljava/lang/Object;)Ljava/util/List;

    move-result-object v1

    :cond_c
    :goto_4
    if-eqz v1, :cond_d

    .line 208
    invoke-interface {v2, v1}, Ljava/util/List;->addAll(Ljava/util/Collection;)Z

    :cond_d
    iget-object v1, v4, Lrt;->b:Ljava/util/List;

    new-instance v4, Ljava/util/ArrayList;

    .line 209
    invoke-direct {v4}, Ljava/util/ArrayList;-><init>()V

    .line 210
    invoke-interface {v1}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    move-result-object v1

    :goto_5
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    move-result v6

    if-eqz v6, :cond_10

    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v6

    move-object v7, v6

    check-cast v7, Lrs;

    iget-object v7, v7, Lrs;->a:Ljava/lang/String;

    if-eqz v7, :cond_e

    .line 211
    invoke-static {v7, v3}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    move-result v7

    if-eqz v7, :cond_f

    .line 212
    :cond_e
    invoke-interface {v4, v6}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    :cond_f
    goto :goto_5

    .line 213
    :cond_10
    invoke-interface {v4}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    move-result-object v1

    :goto_6
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    move-result v3

    if-eqz v3, :cond_12

    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v3

    check-cast v3, Lrs;

    iget-object v4, v3, Lrs;->b:Lya;

    .line 214
    invoke-interface {v2, v4}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    const-string v4, "CXCP"

    const/4 v6, 0x3

    .line 215
    invoke-static {v4, v6}, Lamq;->f(Ljava/lang/String;I)Z

    move-result v4

    if-eqz v4, :cond_11

    iget-object v3, v3, Lrs;->b:Lya;

    .line 216
    invoke-static {v3}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    :cond_11
    goto :goto_6

    .line 217
    :cond_12
    invoke-interface {v8, v2}, Ljava/util/List;->addAll(Ljava/util/Collection;)Z

    iget-boolean v1, v0, Lqr;->z:Z

    if-eqz v1, :cond_13

    iget-object v1, v0, Lqr;->p:Ljava/util/List;

    new-instance v2, Ljava/util/ArrayList;

    .line 218
    invoke-direct {v2}, Ljava/util/ArrayList;-><init>()V

    new-instance v3, Lya;

    const/4 v14, 0x0

    .line 219
    invoke-direct {v3, v14, v14}, Lya;-><init>([C[B)V

    sget-object v4, Latb;->n:Latb;

    .line 220
    invoke-static {v12, v4}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v6

    invoke-virtual {v3, v6}, Lya;->j(Latd;)V

    .line 221
    invoke-static {v11, v9}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v6

    invoke-virtual {v3, v6}, Lya;->j(Latd;)V

    sget-object v6, Latb;->j:Latb;

    .line 222
    invoke-static {v11, v6}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v7

    invoke-virtual {v3, v7}, Lya;->j(Latd;)V

    .line 223
    invoke-interface {v2, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    new-instance v3, Lya;

    .line 224
    invoke-direct {v3, v14, v14}, Lya;-><init>([C[B)V

    .line 225
    invoke-static {v10, v4}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v7

    invoke-virtual {v3, v7}, Lya;->j(Latd;)V

    .line 226
    invoke-static {v11, v9}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v7

    invoke-virtual {v3, v7}, Lya;->j(Latd;)V

    .line 227
    invoke-static {v11, v6}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v7

    invoke-virtual {v3, v7}, Lya;->j(Latd;)V

    .line 228
    invoke-interface {v2, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    new-instance v3, Lya;

    .line 229
    invoke-direct {v3, v14, v14}, Lya;-><init>([C[B)V

    sget-object v7, Latc;->e:Latc;

    .line 230
    invoke-static {v7, v4}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v8

    invoke-virtual {v3, v8}, Lya;->j(Latd;)V

    .line 231
    invoke-static {v11, v9}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v8

    invoke-virtual {v3, v8}, Lya;->j(Latd;)V

    .line 232
    invoke-static {v11, v6}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v6

    invoke-virtual {v3, v6}, Lya;->j(Latd;)V

    .line 233
    invoke-interface {v2, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    new-instance v3, Lya;

    .line 234
    invoke-direct {v3, v14, v14}, Lya;-><init>([C[B)V

    .line 235
    invoke-static {v12, v4}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v6

    invoke-virtual {v3, v6}, Lya;->j(Latd;)V

    .line 236
    invoke-static {v11, v9}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v6

    invoke-virtual {v3, v6}, Lya;->j(Latd;)V

    .line 237
    invoke-static {v10, v13}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v6

    invoke-virtual {v3, v6}, Lya;->j(Latd;)V

    .line 238
    invoke-interface {v2, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    new-instance v3, Lya;

    .line 239
    invoke-direct {v3, v14, v14}, Lya;-><init>([C[B)V

    .line 240
    invoke-static {v10, v4}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v6

    invoke-virtual {v3, v6}, Lya;->j(Latd;)V

    .line 241
    invoke-static {v11, v9}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v6

    invoke-virtual {v3, v6}, Lya;->j(Latd;)V

    .line 242
    invoke-static {v10, v13}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v6

    invoke-virtual {v3, v6}, Lya;->j(Latd;)V

    .line 243
    invoke-interface {v2, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    new-instance v3, Lya;

    .line 244
    invoke-direct {v3, v14, v14}, Lya;-><init>([C[B)V

    .line 245
    invoke-static {v7, v4}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v6

    invoke-virtual {v3, v6}, Lya;->j(Latd;)V

    .line 246
    invoke-static {v11, v9}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v6

    invoke-virtual {v3, v6}, Lya;->j(Latd;)V

    .line 247
    invoke-static {v10, v13}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v6

    invoke-virtual {v3, v6}, Lya;->j(Latd;)V

    .line 248
    invoke-interface {v2, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    new-instance v3, Lya;

    .line 249
    invoke-direct {v3, v14, v14}, Lya;-><init>([C[B)V

    .line 250
    invoke-static {v12, v4}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v6

    invoke-virtual {v3, v6}, Lya;->j(Latd;)V

    .line 251
    invoke-static {v11, v9}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v6

    invoke-virtual {v3, v6}, Lya;->j(Latd;)V

    .line 252
    invoke-static {v12, v13}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v6

    invoke-virtual {v3, v6}, Lya;->j(Latd;)V

    .line 253
    invoke-interface {v2, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    new-instance v3, Lya;

    .line 254
    invoke-direct {v3, v14, v14}, Lya;-><init>([C[B)V

    .line 255
    invoke-static {v10, v4}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v6

    invoke-virtual {v3, v6}, Lya;->j(Latd;)V

    .line 256
    invoke-static {v11, v9}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v6

    invoke-virtual {v3, v6}, Lya;->j(Latd;)V

    .line 257
    invoke-static {v12, v13}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v6

    invoke-virtual {v3, v6}, Lya;->j(Latd;)V

    .line 258
    invoke-interface {v2, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    new-instance v3, Lya;

    .line 259
    invoke-direct {v3, v14, v14}, Lya;-><init>([C[B)V

    .line 260
    invoke-static {v7, v4}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v6

    invoke-virtual {v3, v6}, Lya;->j(Latd;)V

    .line 261
    invoke-static {v11, v9}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v6

    invoke-virtual {v3, v6}, Lya;->j(Latd;)V

    .line 262
    invoke-static {v12, v13}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v6

    invoke-virtual {v3, v6}, Lya;->j(Latd;)V

    .line 263
    invoke-interface {v2, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    new-instance v3, Lya;

    .line 264
    invoke-direct {v3, v14, v14}, Lya;-><init>([C[B)V

    .line 265
    invoke-static {v12, v4}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v6

    invoke-virtual {v3, v6}, Lya;->j(Latd;)V

    .line 266
    invoke-static {v11, v9}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v6

    invoke-virtual {v3, v6}, Lya;->j(Latd;)V

    .line 267
    invoke-static {v7, v13}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v6

    invoke-virtual {v3, v6}, Lya;->j(Latd;)V

    .line 268
    invoke-interface {v2, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    new-instance v3, Lya;

    .line 269
    invoke-direct {v3, v14, v14}, Lya;-><init>([C[B)V

    .line 270
    invoke-static {v10, v4}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v6

    invoke-virtual {v3, v6}, Lya;->j(Latd;)V

    .line 271
    invoke-static {v11, v9}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v6

    invoke-virtual {v3, v6}, Lya;->j(Latd;)V

    .line 272
    invoke-static {v7, v13}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v6

    invoke-virtual {v3, v6}, Lya;->j(Latd;)V

    .line 273
    invoke-interface {v2, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    new-instance v3, Lya;

    .line 274
    invoke-direct {v3, v14, v14}, Lya;-><init>([C[B)V

    .line 275
    invoke-static {v7, v4}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v4

    invoke-virtual {v3, v4}, Lya;->j(Latd;)V

    .line 276
    invoke-static {v11, v9}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v4

    invoke-virtual {v3, v4}, Lya;->j(Latd;)V

    .line 277
    invoke-static {v7, v13}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v4

    invoke-virtual {v3, v4}, Lya;->j(Latd;)V

    .line 278
    invoke-interface {v2, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 279
    invoke-interface {v1, v2}, Ljava/util/List;->addAll(Ljava/util/Collection;)Z

    .line 280
    :cond_13
    invoke-virtual/range {p1 .. p1}, Landroid/content/Context;->getPackageManager()Landroid/content/pm/PackageManager;

    move-result-object v1

    const-string v2, "android.hardware.camera.concurrent"

    invoke-virtual {v1, v2}, Landroid/content/pm/PackageManager;->hasSystemFeature(Ljava/lang/String;)Z

    move-result v1

    iput-boolean v1, v0, Lqr;->x:Z

    if-eqz v1, :cond_14

    iget-object v1, v0, Lqr;->m:Ljava/util/List;

    new-instance v2, Ljava/util/ArrayList;

    .line 281
    invoke-direct {v2}, Ljava/util/ArrayList;-><init>()V

    new-instance v3, Lya;

    const/4 v14, 0x0

    .line 282
    invoke-direct {v3, v14, v14}, Lya;-><init>([C[B)V

    sget-object v4, Latb;->g:Latb;

    .line 283
    invoke-static {v12, v4}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v6

    invoke-virtual {v3, v6}, Lya;->j(Latd;)V

    .line 284
    invoke-interface {v2, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    new-instance v3, Lya;

    .line 285
    invoke-direct {v3, v14, v14}, Lya;-><init>([C[B)V

    .line 286
    invoke-static {v11, v4}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v6

    invoke-virtual {v3, v6}, Lya;->j(Latd;)V

    .line 287
    invoke-interface {v2, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    new-instance v3, Lya;

    .line 288
    invoke-direct {v3, v14, v14}, Lya;-><init>([C[B)V

    .line 289
    invoke-static {v10, v4}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v6

    invoke-virtual {v3, v6}, Lya;->j(Latd;)V

    .line 290
    invoke-interface {v2, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    new-instance v3, Lya;

    .line 291
    invoke-direct {v3, v14, v14}, Lya;-><init>([C[B)V

    sget-object v6, Latb;->c:Latb;

    .line 292
    invoke-static {v12, v6}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v7

    invoke-virtual {v3, v7}, Lya;->j(Latd;)V

    .line 293
    invoke-static {v10, v4}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v7

    invoke-virtual {v3, v7}, Lya;->j(Latd;)V

    .line 294
    invoke-interface {v2, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    new-instance v3, Lya;

    .line 295
    invoke-direct {v3, v14, v14}, Lya;-><init>([C[B)V

    .line 296
    invoke-static {v11, v6}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v7

    invoke-virtual {v3, v7}, Lya;->j(Latd;)V

    .line 297
    invoke-static {v10, v4}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v7

    invoke-virtual {v3, v7}, Lya;->j(Latd;)V

    .line 298
    invoke-interface {v2, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    new-instance v3, Lya;

    .line 299
    invoke-direct {v3, v14, v14}, Lya;-><init>([C[B)V

    .line 300
    invoke-static {v12, v6}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v7

    invoke-virtual {v3, v7}, Lya;->j(Latd;)V

    .line 301
    invoke-static {v12, v4}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v7

    invoke-virtual {v3, v7}, Lya;->j(Latd;)V

    .line 302
    invoke-interface {v2, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    new-instance v3, Lya;

    .line 303
    invoke-direct {v3, v14, v14}, Lya;-><init>([C[B)V

    .line 304
    invoke-static {v12, v6}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v7

    invoke-virtual {v3, v7}, Lya;->j(Latd;)V

    .line 305
    invoke-static {v11, v4}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v7

    invoke-virtual {v3, v7}, Lya;->j(Latd;)V

    .line 306
    invoke-interface {v2, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    new-instance v3, Lya;

    .line 307
    invoke-direct {v3, v14, v14}, Lya;-><init>([C[B)V

    .line 308
    invoke-static {v11, v6}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v7

    invoke-virtual {v3, v7}, Lya;->j(Latd;)V

    .line 309
    invoke-static {v12, v4}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v7

    invoke-virtual {v3, v7}, Lya;->j(Latd;)V

    .line 310
    invoke-interface {v2, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    new-instance v3, Lya;

    .line 311
    invoke-direct {v3, v14, v14}, Lya;-><init>([C[B)V

    .line 312
    invoke-static {v11, v6}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v6

    invoke-virtual {v3, v6}, Lya;->j(Latd;)V

    .line 313
    invoke-static {v11, v4}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v4

    invoke-virtual {v3, v4}, Lya;->j(Latd;)V

    .line 314
    invoke-interface {v2, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 315
    invoke-interface {v1, v2}, Ljava/util/List;->addAll(Ljava/util/Collection;)Z

    :cond_14
    iget-object v1, v0, Lqr;->g:Lryf;

    iget-boolean v1, v1, Lryf;->a:Z

    if-eqz v1, :cond_15

    iget-object v1, v0, Lqr;->t:Ljava/util/List;

    const/16 v2, 0x8

    new-array v2, v2, [Lya;

    new-instance v3, Lya;

    const/4 v14, 0x0

    .line 316
    invoke-direct {v3, v14, v14}, Lya;-><init>([C[B)V

    .line 317
    invoke-static {v11, v13}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v4

    invoke-virtual {v3, v4}, Lya;->j(Latd;)V

    aput-object v3, v2, p4

    new-instance v3, Lya;

    .line 318
    invoke-direct {v3, v14, v14}, Lya;-><init>([C[B)V

    .line 319
    invoke-static {v12, v13}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v4

    invoke-virtual {v3, v4}, Lya;->j(Latd;)V

    const/16 v18, 0x1

    aput-object v3, v2, v18

    new-instance v3, Lya;

    .line 320
    invoke-direct {v3, v14, v14}, Lya;-><init>([C[B)V

    .line 321
    invoke-static {v11, v9}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v4

    invoke-virtual {v3, v4}, Lya;->j(Latd;)V

    .line 322
    invoke-static {v10, v13}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v4

    invoke-virtual {v3, v4}, Lya;->j(Latd;)V

    aput-object v3, v2, p3

    new-instance v3, Lya;

    .line 323
    invoke-direct {v3, v14, v14}, Lya;-><init>([C[B)V

    .line 324
    invoke-static {v11, v9}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v4

    invoke-virtual {v3, v4}, Lya;->j(Latd;)V

    .line 325
    invoke-static {v12, v13}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v4

    invoke-virtual {v3, v4}, Lya;->j(Latd;)V

    const/16 v17, 0x3

    aput-object v3, v2, v17

    new-instance v3, Lya;

    .line 326
    invoke-direct {v3, v14, v14}, Lya;-><init>([C[B)V

    .line 327
    invoke-static {v12, v9}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v4

    invoke-virtual {v3, v4}, Lya;->j(Latd;)V

    .line 328
    invoke-static {v12, v13}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v4

    invoke-virtual {v3, v4}, Lya;->j(Latd;)V

    aput-object v3, v2, v20

    new-instance v3, Lya;

    .line 329
    invoke-direct {v3, v14, v14}, Lya;-><init>([C[B)V

    .line 330
    invoke-static {v11, v9}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v4

    invoke-virtual {v3, v4}, Lya;->j(Latd;)V

    sget-object v4, Latb;->j:Latb;

    .line 331
    invoke-static {v11, v4}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v6

    invoke-virtual {v3, v6}, Lya;->j(Latd;)V

    const/4 v6, 0x5

    aput-object v3, v2, v6

    new-instance v3, Lya;

    .line 332
    invoke-direct {v3, v14, v14}, Lya;-><init>([C[B)V

    .line 333
    invoke-static {v11, v9}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v6

    invoke-virtual {v3, v6}, Lya;->j(Latd;)V

    .line 334
    invoke-static {v11, v4}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v6

    invoke-virtual {v3, v6}, Lya;->j(Latd;)V

    .line 335
    invoke-static {v12, v4}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v6

    invoke-virtual {v3, v6}, Lya;->j(Latd;)V

    aput-object v3, v2, p2

    new-instance v3, Lya;

    .line 336
    invoke-direct {v3, v14, v14}, Lya;-><init>([C[B)V

    .line 337
    invoke-static {v11, v9}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v6

    invoke-virtual {v3, v6}, Lya;->j(Latd;)V

    .line 338
    invoke-static {v11, v4}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v6

    invoke-virtual {v3, v6}, Lya;->j(Latd;)V

    .line 339
    invoke-static {v10, v4}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v4

    invoke-virtual {v3, v4}, Lya;->j(Latd;)V

    const/4 v4, 0x7

    aput-object v3, v2, v4

    .line 340
    invoke-static {v2}, Lzws;->al([Ljava/lang/Object;)Ljava/util/List;

    move-result-object v2

    .line 341
    invoke-interface {v1, v2}, Ljava/util/List;->addAll(Ljava/util/Collection;)Z

    goto :goto_7

    :cond_15
    const/16 v18, 0x1

    :goto_7
    iget-boolean v1, v0, Lqr;->b:Z

    if-eqz v1, :cond_16

    iget-object v1, v0, Lqr;->q:Ljava/util/List;

    new-instance v2, Ljava/util/ArrayList;

    .line 342
    invoke-direct {v2}, Ljava/util/ArrayList;-><init>()V

    new-instance v3, Lya;

    const/4 v14, 0x0

    .line 343
    invoke-direct {v3, v14, v14}, Lya;-><init>([C[B)V

    sget-object v4, Latb;->g:Latb;

    .line 344
    invoke-static {v11, v4}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v6

    invoke-virtual {v3, v6}, Lya;->j(Latd;)V

    .line 345
    invoke-interface {v2, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    new-instance v3, Lya;

    .line 346
    invoke-direct {v3, v14, v14}, Lya;-><init>([C[B)V

    .line 347
    invoke-static {v12, v4}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v6

    invoke-virtual {v3, v6}, Lya;->j(Latd;)V

    .line 348
    invoke-interface {v2, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    new-instance v3, Lya;

    .line 349
    invoke-direct {v3, v14, v14}, Lya;-><init>([C[B)V

    .line 350
    invoke-static {v11, v4}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v6

    invoke-virtual {v3, v6}, Lya;->j(Latd;)V

    .line 351
    invoke-static {v10, v13}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v6

    invoke-virtual {v3, v6}, Lya;->j(Latd;)V

    .line 352
    invoke-interface {v2, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    new-instance v3, Lya;

    .line 353
    invoke-direct {v3, v14, v14}, Lya;-><init>([C[B)V

    .line 354
    invoke-static {v12, v4}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v6

    invoke-virtual {v3, v6}, Lya;->j(Latd;)V

    .line 355
    invoke-static {v10, v13}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v6

    invoke-virtual {v3, v6}, Lya;->j(Latd;)V

    .line 356
    invoke-interface {v2, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    new-instance v3, Lya;

    .line 357
    invoke-direct {v3, v14, v14}, Lya;-><init>([C[B)V

    .line 358
    invoke-static {v11, v4}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v6

    invoke-virtual {v3, v6}, Lya;->j(Latd;)V

    .line 359
    invoke-static {v12, v13}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v6

    invoke-virtual {v3, v6}, Lya;->j(Latd;)V

    .line 360
    invoke-interface {v2, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    new-instance v3, Lya;

    .line 361
    invoke-direct {v3, v14, v14}, Lya;-><init>([C[B)V

    .line 362
    invoke-static {v12, v4}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v6

    invoke-virtual {v3, v6}, Lya;->j(Latd;)V

    .line 363
    invoke-static {v12, v13}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v6

    invoke-virtual {v3, v6}, Lya;->j(Latd;)V

    .line 364
    invoke-interface {v2, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    new-instance v3, Lya;

    .line 365
    invoke-direct {v3, v14, v14}, Lya;-><init>([C[B)V

    .line 366
    invoke-static {v11, v9}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v6

    invoke-virtual {v3, v6}, Lya;->j(Latd;)V

    .line 367
    invoke-static {v11, v4}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v6

    invoke-virtual {v3, v6}, Lya;->j(Latd;)V

    .line 368
    invoke-interface {v2, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    new-instance v3, Lya;

    .line 369
    invoke-direct {v3, v14, v14}, Lya;-><init>([C[B)V

    .line 370
    invoke-static {v12, v9}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v6

    invoke-virtual {v3, v6}, Lya;->j(Latd;)V

    .line 371
    invoke-static {v11, v4}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v6

    invoke-virtual {v3, v6}, Lya;->j(Latd;)V

    .line 372
    invoke-interface {v2, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    new-instance v3, Lya;

    .line 373
    invoke-direct {v3, v14, v14}, Lya;-><init>([C[B)V

    .line 374
    invoke-static {v11, v9}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v6

    invoke-virtual {v3, v6}, Lya;->j(Latd;)V

    .line 375
    invoke-static {v12, v4}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v6

    invoke-virtual {v3, v6}, Lya;->j(Latd;)V

    .line 376
    invoke-interface {v2, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    new-instance v3, Lya;

    .line 377
    invoke-direct {v3, v14, v14}, Lya;-><init>([C[B)V

    .line 378
    invoke-static {v12, v9}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v6

    invoke-virtual {v3, v6}, Lya;->j(Latd;)V

    .line 379
    invoke-static {v12, v4}, Lauh;->A(Latc;Latb;)Latd;

    move-result-object v4

    invoke-virtual {v3, v4}, Lya;->j(Latd;)V

    .line 380
    invoke-interface {v2, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 381
    invoke-interface {v1, v2}, Ljava/util/List;->addAll(Ljava/util/Collection;)Z

    .line 382
    :cond_16
    sget-object v1, Lxy;->a:Laqw;

    iget-object v1, v0, Lqr;->a:Lzk;

    .line 383
    invoke-static {v1, v5}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    sget v2, Landroid/os/Build$VERSION;->SDK_INT:I

    const/16 v3, 0x21

    if-lt v2, v3, :cond_17

    .line 384
    invoke-static {}, Lan$$ExternalSyntheticApiModelOutline0;->m$1()Landroid/hardware/camera2/CameraCharacteristics$Key;

    move-result-object v2

    const-string v3, "SCALER_AVAILABLE_STREAM_USE_CASES"

    .line 385
    invoke-static {v2, v3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    invoke-interface {v1, v2}, Lzk;->ds(Landroid/hardware/camera2/CameraCharacteristics$Key;)Ljava/lang/Object;

    move-result-object v1

    .line 386
    check-cast v1, [J

    if-eqz v1, :cond_17

    array-length v1, v1

    if-eqz v1, :cond_17

    move/from16 v12, v18

    goto :goto_8

    :cond_17
    move/from16 v12, p4

    .line 387
    :goto_8
    iput-boolean v12, v0, Lqr;->y:Z

    if-eqz v12, :cond_18

    sget v1, Landroid/os/Build$VERSION;->SDK_INT:I

    const/16 v3, 0x21

    if-lt v1, v3, :cond_18

    iget-object v1, v0, Lqr;->o:Ljava/util/List;

    sget-object v2, Lqd;->a:Lqd;

    iget-object v3, v0, Lqr;->F:Laxn;

    .line 388
    invoke-virtual {v3}, Laxn;->t()Lya;

    move-result-object v3

    .line 389
    invoke-virtual {v2, v3}, Lqd;->b(Lya;)Ljava/util/List;

    move-result-object v2

    .line 390
    invoke-interface {v1, v2}, Ljava/util/List;->addAll(Ljava/util/Collection;)Z

    .line 391
    :cond_18
    invoke-virtual {v0}, Lqr;->c()V

    return-void

    .line 392
    :cond_19
    new-instance v0, Ljava/lang/IllegalArgumentException;

    const-string v1, "Cannot retrieve SCALER_STREAM_CONFIGURATION_MAP"

    .line 393
    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    throw v0
.end method

.method public static synthetic e(Lqr;Lqp;Ljava/util/List;)Z
    .locals 6

    .line 1
    sget-object v3, Lacup;->a:Lacup;

    .line 2
    .line 3
    sget-object v4, Lacuo;->a:Lacuo;

    .line 4
    .line 5
    move-object v5, v4

    .line 6
    move-object v0, p0

    .line 7
    move-object v1, p1

    .line 8
    move-object v2, p2

    .line 9
    invoke-virtual/range {v0 .. v5}, Lqr;->d(Lqp;Ljava/util/List;Ljava/util/Map;Ljava/util/List;Ljava/util/List;)Z

    .line 10
    .line 11
    .line 12
    move-result p0

    .line 13
    return p0
.end method

.method public static final f(ZLjava/lang/Boolean;)V
    .locals 0

    .line 1
    if-eqz p1, :cond_0

    .line 2
    .line 3
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    invoke-static {p1, p0}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    if-nez p0, :cond_0

    .line 12
    .line 13
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 14
    .line 15
    const-string p1, "All isStrictFpsRequired should be the same"

    .line 16
    .line 17
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 18
    .line 19
    .line 20
    throw p0

    .line 21
    :cond_0
    return-void
.end method

.method public static final g(Landroid/hardware/camera2/params/StreamConfigurationMap;IZLandroid/util/Rational;)Landroid/util/Size;
    .locals 9

    .line 1
    const/16 v0, 0x22

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-ne p1, v0, :cond_0

    .line 5
    .line 6
    if-eqz p0, :cond_1

    .line 7
    .line 8
    :try_start_0
    const-class v0, Landroid/graphics/SurfaceTexture;

    .line 9
    .line 10
    invoke-virtual {p0, v0}, Landroid/hardware/camera2/params/StreamConfigurationMap;->getOutputSizes(Ljava/lang/Class;)[Landroid/util/Size;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    goto :goto_0

    .line 15
    :cond_0
    if-eqz p0, :cond_1

    .line 16
    .line 17
    invoke-virtual {p0, p1}, Landroid/hardware/camera2/params/StreamConfigurationMap;->getOutputSizes(I)[Landroid/util/Size;

    .line 18
    .line 19
    .line 20
    move-result-object v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 21
    goto :goto_0

    .line 22
    :catchall_0
    move-exception v0

    .line 23
    invoke-static {v0}, Lacsp;->O(Ljava/lang/Throwable;)Ljava/lang/Object;

    .line 24
    .line 25
    .line 26
    move-result-object v0

    .line 27
    goto :goto_0

    .line 28
    :cond_1
    move-object v0, v1

    .line 29
    :goto_0
    instance-of v2, v0, Lactl;

    .line 30
    .line 31
    const/4 v3, 0x1

    .line 32
    if-ne v3, v2, :cond_2

    .line 33
    .line 34
    move-object v0, v1

    .line 35
    :cond_2
    check-cast v0, [Landroid/util/Size;

    .line 36
    .line 37
    const/4 v2, 0x0

    .line 38
    if-eqz v0, :cond_5

    .line 39
    .line 40
    if-eqz p3, :cond_6

    .line 41
    .line 42
    new-instance v4, Ljava/util/ArrayList;

    .line 43
    .line 44
    invoke-direct {v4}, Ljava/util/ArrayList;-><init>()V

    .line 45
    .line 46
    .line 47
    array-length v5, v0

    .line 48
    move v6, v2

    .line 49
    :goto_1
    if-ge v6, v5, :cond_4

    .line 50
    .line 51
    aget-object v7, v0, v6

    .line 52
    .line 53
    invoke-static {v7, p3}, Latr;->a(Landroid/util/Size;Landroid/util/Rational;)Z

    .line 54
    .line 55
    .line 56
    move-result v8

    .line 57
    if-eqz v8, :cond_3

    .line 58
    .line 59
    invoke-interface {v4, v7}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 60
    .line 61
    .line 62
    :cond_3
    add-int/lit8 v6, v6, 0x1

    .line 63
    .line 64
    goto :goto_1

    .line 65
    :cond_4
    new-array p3, v2, [Landroid/util/Size;

    .line 66
    .line 67
    invoke-interface {v4, p3}, Ljava/util/Collection;->toArray([Ljava/lang/Object;)[Ljava/lang/Object;

    .line 68
    .line 69
    .line 70
    move-result-object p3

    .line 71
    move-object v0, p3

    .line 72
    check-cast v0, [Landroid/util/Size;

    .line 73
    .line 74
    goto :goto_2

    .line 75
    :cond_5
    move-object v0, v1

    .line 76
    :cond_6
    :goto_2
    if-eqz v0, :cond_9

    .line 77
    .line 78
    array-length p3, v0

    .line 79
    if-eqz p3, :cond_9

    .line 80
    .line 81
    new-instance p3, Latt;

    .line 82
    .line 83
    invoke-direct {p3, v2}, Latt;-><init>(Z)V

    .line 84
    .line 85
    .line 86
    invoke-static {v0}, Lacsp;->g([Ljava/lang/Object;)Ljava/util/List;

    .line 87
    .line 88
    .line 89
    move-result-object v0

    .line 90
    invoke-static {v0, p3}, Ljava/util/Collections;->max(Ljava/util/Collection;Ljava/util/Comparator;)Ljava/lang/Object;

    .line 91
    .line 92
    .line 93
    move-result-object v0

    .line 94
    check-cast v0, Landroid/util/Size;

    .line 95
    .line 96
    sget-object v4, Lavx;->a:Landroid/util/Size;

    .line 97
    .line 98
    if-eqz p2, :cond_8

    .line 99
    .line 100
    if-eqz p0, :cond_7

    .line 101
    .line 102
    invoke-virtual {p0, p1}, Landroid/hardware/camera2/params/StreamConfigurationMap;->getHighResolutionOutputSizes(I)[Landroid/util/Size;

    .line 103
    .line 104
    .line 105
    move-result-object v1

    .line 106
    :cond_7
    if-eqz v1, :cond_8

    .line 107
    .line 108
    array-length p0, v1

    .line 109
    if-eqz p0, :cond_8

    .line 110
    .line 111
    invoke-static {v1}, Lacsp;->g([Ljava/lang/Object;)Ljava/util/List;

    .line 112
    .line 113
    .line 114
    move-result-object p0

    .line 115
    invoke-static {p0, p3}, Ljava/util/Collections;->max(Ljava/util/Collection;Ljava/util/Comparator;)Ljava/lang/Object;

    .line 116
    .line 117
    .line 118
    move-result-object p0

    .line 119
    move-object v4, p0

    .line 120
    check-cast v4, Landroid/util/Size;

    .line 121
    .line 122
    :cond_8
    const/4 p0, 0x2

    .line 123
    new-array p0, p0, [Landroid/util/Size;

    .line 124
    .line 125
    aput-object v0, p0, v2

    .line 126
    .line 127
    aput-object v4, p0, v3

    .line 128
    .line 129
    invoke-static {p0}, Lzws;->al([Ljava/lang/Object;)Ljava/util/List;

    .line 130
    .line 131
    .line 132
    move-result-object p0

    .line 133
    invoke-static {p0, p3}, Ljava/util/Collections;->max(Ljava/util/Collection;Ljava/util/Comparator;)Ljava/lang/Object;

    .line 134
    .line 135
    .line 136
    move-result-object p0

    .line 137
    move-object v1, p0

    .line 138
    check-cast v1, Landroid/util/Size;

    .line 139
    .line 140
    :cond_9
    return-object v1
.end method

.method public static final h(Landroid/util/Range;Landroid/util/Range;Z)Landroid/util/Range;
    .locals 2

    .line 1
    sget-object v0, Lasz;->a:Landroid/util/Range;

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    invoke-static {p0, v0}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 10
    .line 11
    .line 12
    move-result v1

    .line 13
    if-eqz v1, :cond_0

    .line 14
    .line 15
    const-string p0, "FRAME_RATE_RANGE_UNSPECIFIED"

    .line 16
    .line 17
    invoke-static {v0, p0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 18
    .line 19
    .line 20
    move-object p0, v0

    .line 21
    goto :goto_0

    .line 22
    :cond_0
    invoke-static {p1, v0}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 23
    .line 24
    .line 25
    move-result v1

    .line 26
    if-nez v1, :cond_3

    .line 27
    .line 28
    invoke-static {p0, v0}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 29
    .line 30
    .line 31
    move-result v0

    .line 32
    if-nez v0, :cond_2

    .line 33
    .line 34
    if-eqz p2, :cond_1

    .line 35
    .line 36
    invoke-static {p0, p1}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 37
    .line 38
    .line 39
    move-result p1

    .line 40
    const-string p2, "All targetFrameRate should be the same if strict fps is required"

    .line 41
    .line 42
    invoke-static {p1, p2}, Lbou;->i(ZLjava/lang/String;)V

    .line 43
    .line 44
    .line 45
    goto :goto_0

    .line 46
    :cond_1
    :try_start_0
    invoke-virtual {p1, p0}, Landroid/util/Range;->intersect(Landroid/util/Range;)Landroid/util/Range;

    .line 47
    .line 48
    .line 49
    move-result-object p0

    .line 50
    invoke-static {p0}, Lacyo;->c(Ljava/lang/Object;)V
    :try_end_0
    .catch Ljava/lang/IllegalArgumentException; {:try_start_0 .. :try_end_0} :catch_0

    .line 51
    .line 52
    .line 53
    goto :goto_0

    .line 54
    :catch_0
    :cond_2
    move-object p0, p1

    .line 55
    :cond_3
    :goto_0
    return-object p0
.end method

.method private final l(IILandroid/util/Size;ZI)I
    .locals 0

    .line 1
    invoke-direct {p0, p2, p3, p4, p5}, Lqr;->m(ILandroid/util/Size;ZI)I

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    invoke-static {p1, p0}, Ljava/lang/Math;->min(II)I

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    return p0
.end method

.method private final m(ILandroid/util/Size;ZI)I
    .locals 7

    .line 1
    const-string v0, "CXCP"

    .line 2
    .line 3
    const-string v1, "size"

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    if-eqz p3, :cond_6

    .line 7
    .line 8
    const/16 p3, 0x22

    .line 9
    .line 10
    if-ne p1, p3, :cond_5

    .line 11
    .line 12
    iget-object p0, p0, Lqr;->e:Lxx;

    .line 13
    .line 14
    invoke-static {p2, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 15
    .line 16
    .line 17
    invoke-virtual {p0, p2}, Lxx;->a(Landroid/util/Size;)Ljava/util/List;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    const/4 p1, 0x1

    .line 22
    invoke-interface {p0}, Ljava/util/Collection;->isEmpty()Z

    .line 23
    .line 24
    .line 25
    move-result p3

    .line 26
    if-ne p1, p3, :cond_0

    .line 27
    .line 28
    const/4 p0, 0x0

    .line 29
    :cond_0
    if-nez p0, :cond_1

    .line 30
    .line 31
    invoke-static {p2}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 32
    .line 33
    .line 34
    invoke-static {p2}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 35
    .line 36
    .line 37
    move-result-object p0

    .line 38
    const-string p1, "HighSpeedResolver"

    .line 39
    .line 40
    const-string p2, "No supported high speed  fps for "

    .line 41
    .line 42
    invoke-virtual {p2, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 43
    .line 44
    .line 45
    move-result-object p0

    .line 46
    invoke-static {p1, p0}, Lamq;->d(Ljava/lang/String;Ljava/lang/String;)V

    .line 47
    .line 48
    .line 49
    goto/16 :goto_2

    .line 50
    .line 51
    :cond_1
    invoke-interface {p0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 52
    .line 53
    .line 54
    move-result-object p0

    .line 55
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 56
    .line 57
    .line 58
    move-result p1

    .line 59
    if-eqz p1, :cond_4

    .line 60
    .line 61
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 62
    .line 63
    .line 64
    move-result-object p1

    .line 65
    check-cast p1, Landroid/util/Range;

    .line 66
    .line 67
    invoke-virtual {p1}, Landroid/util/Range;->getUpper()Ljava/lang/Comparable;

    .line 68
    .line 69
    .line 70
    move-result-object p1

    .line 71
    check-cast p1, Ljava/lang/Integer;

    .line 72
    .line 73
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 74
    .line 75
    .line 76
    move-result p2

    .line 77
    if-eqz p2, :cond_3

    .line 78
    .line 79
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 80
    .line 81
    .line 82
    move-result-object p2

    .line 83
    check-cast p2, Landroid/util/Range;

    .line 84
    .line 85
    invoke-virtual {p2}, Landroid/util/Range;->getUpper()Ljava/lang/Comparable;

    .line 86
    .line 87
    .line 88
    move-result-object p2

    .line 89
    check-cast p2, Ljava/lang/Integer;

    .line 90
    .line 91
    invoke-interface {p1, p2}, Ljava/lang/Comparable;->compareTo(Ljava/lang/Object;)I

    .line 92
    .line 93
    .line 94
    move-result p3

    .line 95
    if-gez p3, :cond_2

    .line 96
    .line 97
    move-object p1, p2

    .line 98
    :cond_2
    goto :goto_0

    .line 99
    :cond_3
    const-string p0, "maxOf(...)"

    .line 100
    .line 101
    invoke-static {p1, p0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 102
    .line 103
    .line 104
    invoke-virtual {p1}, Ljava/lang/Number;->intValue()I

    .line 105
    .line 106
    .line 107
    move-result v2

    .line 108
    goto/16 :goto_2

    .line 109
    .line 110
    :cond_4
    new-instance p0, Ljava/util/NoSuchElementException;

    .line 111
    .line 112
    invoke-direct {p0}, Ljava/util/NoSuchElementException;-><init>()V

    .line 113
    .line 114
    .line 115
    throw p0

    .line 116
    :cond_5
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 117
    .line 118
    const-string p1, "Check failed."

    .line 119
    .line 120
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 121
    .line 122
    .line 123
    throw p0

    .line 124
    :cond_6
    iget-object p3, p0, Lqr;->D:Lagb;

    .line 125
    .line 126
    invoke-static {p2, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 127
    .line 128
    .line 129
    const/4 v1, 0x5

    .line 130
    const-wide/16 v3, 0x0

    .line 131
    .line 132
    :try_start_0
    iget-object p3, p3, Lagb;->e:Ljava/lang/Object;

    .line 133
    .line 134
    check-cast p3, Lrk;

    .line 135
    .line 136
    invoke-virtual {p3, p1, p2}, Lrk;->a(ILandroid/util/Size;)J

    .line 137
    .line 138
    .line 139
    move-result-wide v5
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_0

    .line 140
    goto :goto_1

    .line 141
    :catch_0
    move-exception p3

    .line 142
    invoke-static {v0, v1}, Lamq;->f(Ljava/lang/String;I)Z

    .line 143
    .line 144
    .line 145
    move-result v5

    .line 146
    if-eqz v5, :cond_7

    .line 147
    .line 148
    new-instance v5, Ljava/lang/StringBuilder;

    .line 149
    .line 150
    const-string v6, "Unable to get min frame duration for format = "

    .line 151
    .line 152
    invoke-direct {v5, v6}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 153
    .line 154
    .line 155
    invoke-virtual {v5, p1}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 156
    .line 157
    .line 158
    const-string v6, " and size = "

    .line 159
    .line 160
    invoke-virtual {v5, v6}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 161
    .line 162
    .line 163
    invoke-virtual {v5, p2}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 164
    .line 165
    .line 166
    invoke-virtual {v5}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 167
    .line 168
    .line 169
    move-result-object v5

    .line 170
    invoke-static {v0, v5, p3}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 171
    .line 172
    .line 173
    :cond_7
    move-wide v5, v3

    .line 174
    :goto_1
    cmp-long p3, v5, v3

    .line 175
    .line 176
    if-gtz p3, :cond_9

    .line 177
    .line 178
    iget-boolean p0, p0, Lqr;->A:Z

    .line 179
    .line 180
    if-eqz p0, :cond_8

    .line 181
    .line 182
    invoke-static {v0, v1}, Lamq;->f(Ljava/lang/String;I)Z

    .line 183
    .line 184
    .line 185
    move-result p0

    .line 186
    if-eqz p0, :cond_a

    .line 187
    .line 188
    new-instance p0, Ljava/lang/StringBuilder;

    .line 189
    .line 190
    const-string p3, "minFrameDuration: "

    .line 191
    .line 192
    invoke-direct {p0, p3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 193
    .line 194
    .line 195
    invoke-virtual {p0, v5, v6}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    .line 196
    .line 197
    .line 198
    const-string p3, " is invalid for imageFormat = "

    .line 199
    .line 200
    invoke-virtual {p0, p3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 201
    .line 202
    .line 203
    invoke-virtual {p0, p1}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 204
    .line 205
    .line 206
    const-string p1, ", size = "

    .line 207
    .line 208
    invoke-virtual {p0, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 209
    .line 210
    .line 211
    invoke-virtual {p0, p2}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 212
    .line 213
    .line 214
    invoke-virtual {p0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 215
    .line 216
    .line 217
    move-result-object p0

    .line 218
    invoke-static {v0, p0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 219
    .line 220
    .line 221
    goto :goto_2

    .line 222
    :cond_8
    const v2, 0x7fffffff

    .line 223
    .line 224
    .line 225
    goto :goto_2

    .line 226
    :cond_9
    const-wide p0, 0x41cdcd6500000000L    # 1.0E9

    .line 227
    .line 228
    .line 229
    .line 230
    .line 231
    long-to-double p2, v5

    .line 232
    div-double/2addr p0, p2

    .line 233
    const-wide/high16 p2, 0x3fe0000000000000L    # 0.5

    .line 234
    .line 235
    add-double/2addr p0, p2

    .line 236
    double-to-int v2, p0

    .line 237
    :cond_a
    :goto_2
    invoke-static {p4, v2}, Ljava/lang/Math;->min(II)I

    .line 238
    .line 239
    .line 240
    move-result p0

    .line 241
    return p0
.end method

.method private final n(Lqp;)Lqq;
    .locals 9

    .line 1
    iget-object v0, p0, Lqr;->s:Ljava/util/Map;

    .line 2
    .line 3
    invoke-interface {v0, p1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    check-cast v1, Lqq;

    .line 8
    .line 9
    if-nez v1, :cond_b

    .line 10
    .line 11
    new-instance v1, Ljava/util/ArrayList;

    .line 12
    .line 13
    invoke-direct {v1}, Ljava/util/ArrayList;-><init>()V

    .line 14
    .line 15
    .line 16
    iget-boolean v2, p1, Lqp;->h:Z

    .line 17
    .line 18
    if-eqz v2, :cond_3

    .line 19
    .line 20
    iget-object p0, p0, Lqr;->a:Lzk;

    .line 21
    .line 22
    iget-object v2, p1, Lqp;->d:Latp;

    .line 23
    .line 24
    const-string v3, "cameraMetadata"

    .line 25
    .line 26
    invoke-static {p0, v3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 27
    .line 28
    .line 29
    const-string v3, "videoStabilization"

    .line 30
    .line 31
    invoke-static {v2, v3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 32
    .line 33
    .line 34
    new-instance v3, Ljava/util/ArrayList;

    .line 35
    .line 36
    invoke-direct {v3}, Ljava/util/ArrayList;-><init>()V

    .line 37
    .line 38
    .line 39
    sget v4, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 40
    .line 41
    const/16 v5, 0x23

    .line 42
    .line 43
    if-lt v4, v5, :cond_2

    .line 44
    .line 45
    invoke-static {}, Lmr$$ExternalSyntheticApiModelOutline1;->m()Landroid/hardware/camera2/CameraCharacteristics$Key;

    .line 46
    .line 47
    .line 48
    move-result-object v4

    .line 49
    const-string v6, "INFO_SESSION_CONFIGURATION_QUERY_VERSION"

    .line 50
    .line 51
    invoke-static {v4, v6}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 52
    .line 53
    .line 54
    invoke-interface {p0, v4}, Lzk;->ds(Landroid/hardware/camera2/CameraCharacteristics$Key;)Ljava/lang/Object;

    .line 55
    .line 56
    .line 57
    move-result-object p0

    .line 58
    if-eqz p0, :cond_1

    .line 59
    .line 60
    check-cast p0, Ljava/lang/Number;

    .line 61
    .line 62
    invoke-virtual {p0}, Ljava/lang/Number;->intValue()I

    .line 63
    .line 64
    .line 65
    move-result p0

    .line 66
    if-lt p0, v5, :cond_0

    .line 67
    .line 68
    sget-object v4, Latp;->c:Latp;

    .line 69
    .line 70
    if-eq v2, v4, :cond_0

    .line 71
    .line 72
    sget-object v4, Lqd;->b:Lacth;

    .line 73
    .line 74
    invoke-interface {v4}, Lacth;->a()Ljava/lang/Object;

    .line 75
    .line 76
    .line 77
    move-result-object v4

    .line 78
    check-cast v4, Ljava/util/List;

    .line 79
    .line 80
    invoke-interface {v3, v4}, Ljava/util/List;->addAll(Ljava/util/Collection;)Z

    .line 81
    .line 82
    .line 83
    :cond_0
    const/16 v4, 0x24

    .line 84
    .line 85
    if-lt p0, v4, :cond_2

    .line 86
    .line 87
    sget-object p0, Latp;->d:Latp;

    .line 88
    .line 89
    if-eq v2, p0, :cond_2

    .line 90
    .line 91
    sget-object p0, Lqd;->c:Lacth;

    .line 92
    .line 93
    invoke-interface {p0}, Lacth;->a()Ljava/lang/Object;

    .line 94
    .line 95
    .line 96
    move-result-object p0

    .line 97
    check-cast p0, Ljava/util/List;

    .line 98
    .line 99
    invoke-interface {v3, p0}, Ljava/util/List;->addAll(Ljava/util/Collection;)Z

    .line 100
    .line 101
    .line 102
    goto :goto_0

    .line 103
    :cond_1
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 104
    .line 105
    const-string p1, "Required value was null."

    .line 106
    .line 107
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 108
    .line 109
    .line 110
    throw p0

    .line 111
    :cond_2
    :goto_0
    invoke-interface {v1, v3}, Ljava/util/List;->addAll(Ljava/util/Collection;)Z

    .line 112
    .line 113
    .line 114
    const/4 p0, 0x1

    .line 115
    goto/16 :goto_3

    .line 116
    .line 117
    :cond_3
    iget-boolean v2, p1, Lqp;->e:Z

    .line 118
    .line 119
    const/4 v3, 0x2

    .line 120
    const/4 v4, 0x0

    .line 121
    if-eqz v2, :cond_5

    .line 122
    .line 123
    iget-object p0, p0, Lqr;->u:Ljava/util/List;

    .line 124
    .line 125
    invoke-interface {p0}, Ljava/util/List;->isEmpty()Z

    .line 126
    .line 127
    .line 128
    move-result v2

    .line 129
    if-eqz v2, :cond_4

    .line 130
    .line 131
    new-instance v2, Ljava/util/ArrayList;

    .line 132
    .line 133
    invoke-direct {v2}, Ljava/util/ArrayList;-><init>()V

    .line 134
    .line 135
    .line 136
    new-instance v5, Lya;

    .line 137
    .line 138
    invoke-direct {v5, v4, v4}, Lya;-><init>([C[B)V

    .line 139
    .line 140
    .line 141
    sget-object v6, Latd;->a:Lata;

    .line 142
    .line 143
    sget-object v6, Latc;->d:Latc;

    .line 144
    .line 145
    sget-object v7, Latb;->k:Latb;

    .line 146
    .line 147
    invoke-static {v6, v7}, Lauh;->A(Latc;Latb;)Latd;

    .line 148
    .line 149
    .line 150
    move-result-object v8

    .line 151
    invoke-virtual {v5, v8}, Lya;->j(Latd;)V

    .line 152
    .line 153
    .line 154
    invoke-interface {v2, v5}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 155
    .line 156
    .line 157
    new-instance v5, Lya;

    .line 158
    .line 159
    invoke-direct {v5, v4, v4}, Lya;-><init>([C[B)V

    .line 160
    .line 161
    .line 162
    sget-object v4, Latc;->a:Latc;

    .line 163
    .line 164
    sget-object v8, Latb;->d:Latb;

    .line 165
    .line 166
    invoke-static {v4, v8}, Lauh;->A(Latc;Latb;)Latd;

    .line 167
    .line 168
    .line 169
    move-result-object v4

    .line 170
    invoke-virtual {v5, v4}, Lya;->j(Latd;)V

    .line 171
    .line 172
    .line 173
    invoke-static {v6, v7}, Lauh;->A(Latc;Latb;)Latd;

    .line 174
    .line 175
    .line 176
    move-result-object v4

    .line 177
    invoke-virtual {v5, v4}, Lya;->j(Latd;)V

    .line 178
    .line 179
    .line 180
    invoke-interface {v2, v5}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 181
    .line 182
    .line 183
    invoke-interface {p0, v2}, Ljava/util/List;->addAll(Ljava/util/Collection;)Z

    .line 184
    .line 185
    .line 186
    :cond_4
    invoke-interface {v1, p0}, Ljava/util/List;->addAll(Ljava/util/Collection;)Z

    .line 187
    .line 188
    .line 189
    goto/16 :goto_2

    .line 190
    .line 191
    :cond_5
    iget-boolean v2, p1, Lqp;->f:Z

    .line 192
    .line 193
    if-eqz v2, :cond_7

    .line 194
    .line 195
    iget-object v2, p0, Lqr;->r:Ljava/util/List;

    .line 196
    .line 197
    invoke-interface {v2}, Ljava/util/List;->isEmpty()Z

    .line 198
    .line 199
    .line 200
    move-result v5

    .line 201
    if-eqz v5, :cond_6

    .line 202
    .line 203
    iget-object v5, p0, Lqr;->e:Lxx;

    .line 204
    .line 205
    invoke-virtual {v5}, Lxx;->c()Z

    .line 206
    .line 207
    .line 208
    move-result v6

    .line 209
    if-eqz v6, :cond_6

    .line 210
    .line 211
    invoke-interface {v2}, Ljava/util/List;->clear()V

    .line 212
    .line 213
    .line 214
    iget-object v5, v5, Lxx;->c:Lacth;

    .line 215
    .line 216
    invoke-interface {v5}, Lacth;->a()Ljava/lang/Object;

    .line 217
    .line 218
    .line 219
    move-result-object v5

    .line 220
    check-cast v5, Landroid/util/Size;

    .line 221
    .line 222
    if-eqz v5, :cond_6

    .line 223
    .line 224
    const/16 v6, 0x22

    .line 225
    .line 226
    invoke-virtual {p0, v6}, Lqr;->b(I)Late;

    .line 227
    .line 228
    .line 229
    move-result-object p0

    .line 230
    const-string v7, "surfaceSizeDefinition"

    .line 231
    .line 232
    invoke-static {p0, v7}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 233
    .line 234
    .line 235
    new-instance v7, Ljava/util/ArrayList;

    .line 236
    .line 237
    invoke-direct {v7}, Ljava/util/ArrayList;-><init>()V

    .line 238
    .line 239
    .line 240
    sget-object v8, Latd;->a:Lata;

    .line 241
    .line 242
    invoke-static {v6, v5, p0, v3, v8}, Lauh;->B(ILandroid/util/Size;Late;ILata;)Latd;

    .line 243
    .line 244
    .line 245
    move-result-object p0

    .line 246
    new-instance v5, Lya;

    .line 247
    .line 248
    invoke-direct {v5, v4, v4}, Lya;-><init>([C[B)V

    .line 249
    .line 250
    .line 251
    invoke-virtual {v5, p0}, Lya;->j(Latd;)V

    .line 252
    .line 253
    .line 254
    invoke-interface {v7, v5}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 255
    .line 256
    .line 257
    new-instance v5, Lya;

    .line 258
    .line 259
    invoke-direct {v5, v4, v4}, Lya;-><init>([C[B)V

    .line 260
    .line 261
    .line 262
    invoke-virtual {v5, p0}, Lya;->j(Latd;)V

    .line 263
    .line 264
    .line 265
    invoke-virtual {v5, p0}, Lya;->j(Latd;)V

    .line 266
    .line 267
    .line 268
    invoke-interface {v7, v5}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 269
    .line 270
    .line 271
    invoke-interface {v2, v7}, Ljava/util/List;->addAll(Ljava/util/Collection;)Z

    .line 272
    .line 273
    .line 274
    :cond_6
    invoke-interface {v1, v2}, Ljava/util/List;->addAll(Ljava/util/Collection;)Z

    .line 275
    .line 276
    .line 277
    goto :goto_2

    .line 278
    :cond_7
    iget v2, p1, Lqp;->b:I

    .line 279
    .line 280
    const/16 v4, 0x8

    .line 281
    .line 282
    if-ne v2, v4, :cond_9

    .line 283
    .line 284
    iget-object v2, p1, Lqp;->d:Latp;

    .line 285
    .line 286
    sget-object v4, Latp;->d:Latp;

    .line 287
    .line 288
    if-ne v2, v4, :cond_8

    .line 289
    .line 290
    iget-object p0, p0, Lqr;->q:Ljava/util/List;

    .line 291
    .line 292
    goto :goto_1

    .line 293
    :cond_8
    iget-object p0, p0, Lqr;->n:Ljava/util/List;

    .line 294
    .line 295
    :goto_1
    invoke-interface {v1, p0}, Ljava/util/List;->addAll(Ljava/util/Collection;)Z

    .line 296
    .line 297
    .line 298
    if-ne v2, v4, :cond_a

    .line 299
    .line 300
    const/4 p0, 0x3

    .line 301
    goto :goto_3

    .line 302
    :cond_9
    const/16 v4, 0xa

    .line 303
    .line 304
    if-ne v2, v4, :cond_a

    .line 305
    .line 306
    iget-object p0, p0, Lqr;->t:Ljava/util/List;

    .line 307
    .line 308
    invoke-interface {v1, p0}, Ljava/util/List;->addAll(Ljava/util/Collection;)Z

    .line 309
    .line 310
    .line 311
    :cond_a
    :goto_2
    move p0, v3

    .line 312
    :goto_3
    new-instance v2, Lqq;

    .line 313
    .line 314
    invoke-direct {v2, p0, v1}, Lqq;-><init>(ILjava/util/List;)V

    .line 315
    .line 316
    .line 317
    invoke-interface {v0, p1, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 318
    .line 319
    .line 320
    move-object v1, v2

    .line 321
    :cond_b
    return-object v1
.end method

.method private final o(Lqp;Ljava/util/List;Ljava/util/Map;Ljava/util/Map;)Ljava/util/List;
    .locals 11

    .line 1
    sget-object v0, Lxy;->a:Laqw;

    .line 2
    .line 3
    iget v0, p1, Lqp;->b:I

    .line 4
    .line 5
    const/16 v1, 0x8

    .line 6
    .line 7
    const/4 v2, 0x0

    .line 8
    if-ne v0, v1, :cond_7

    .line 9
    .line 10
    iget-boolean p1, p1, Lqp;->f:Z

    .line 11
    .line 12
    if-nez p1, :cond_7

    .line 13
    .line 14
    iget-object p1, p0, Lqr;->o:Ljava/util/List;

    .line 15
    .line 16
    invoke-interface {p1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 17
    .line 18
    .line 19
    move-result-object p1

    .line 20
    :goto_0
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 21
    .line 22
    .line 23
    move-result v0

    .line 24
    if-eqz v0, :cond_7

    .line 25
    .line 26
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 27
    .line 28
    .line 29
    move-result-object v0

    .line 30
    check-cast v0, Lya;

    .line 31
    .line 32
    invoke-virtual {v0, p2}, Lya;->i(Ljava/util/List;)Ljava/util/List;

    .line 33
    .line 34
    .line 35
    move-result-object v0

    .line 36
    if-eqz v0, :cond_6

    .line 37
    .line 38
    invoke-interface {v0}, Ljava/util/Collection;->size()I

    .line 39
    .line 40
    .line 41
    move-result v1

    .line 42
    const/4 v3, 0x0

    .line 43
    move v4, v3

    .line 44
    :goto_1
    const/4 v5, 0x1

    .line 45
    if-ge v4, v1, :cond_5

    .line 46
    .line 47
    invoke-interface {v0, v4}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 48
    .line 49
    .line 50
    move-result-object v6

    .line 51
    check-cast v6, Latd;

    .line 52
    .line 53
    iget-object v6, v6, Latd;->f:Lata;

    .line 54
    .line 55
    iget-wide v6, v6, Lata;->h:J

    .line 56
    .line 57
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 58
    .line 59
    .line 60
    move-result-object v8

    .line 61
    invoke-interface {p3, v8}, Ljava/util/Map;->containsKey(Ljava/lang/Object;)Z

    .line 62
    .line 63
    .line 64
    move-result v9

    .line 65
    if-eqz v9, :cond_1

    .line 66
    .line 67
    invoke-interface {p3, v8}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 68
    .line 69
    .line 70
    move-result-object v8

    .line 71
    check-cast v8, Lapi;

    .line 72
    .line 73
    invoke-static {v8}, Lacyo;->c(Ljava/lang/Object;)V

    .line 74
    .line 75
    .line 76
    iget-object v8, v8, Lapi;->e:Ljava/util/List;

    .line 77
    .line 78
    invoke-interface {v8}, Ljava/util/List;->size()I

    .line 79
    .line 80
    .line 81
    move-result v9

    .line 82
    if-ne v9, v5, :cond_0

    .line 83
    .line 84
    invoke-interface {v8, v3}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 85
    .line 86
    .line 87
    move-result-object v5

    .line 88
    check-cast v5, Latm;

    .line 89
    .line 90
    goto :goto_2

    .line 91
    :cond_0
    sget-object v5, Latm;->e:Latm;

    .line 92
    .line 93
    :goto_2
    invoke-static {v5}, Lacyo;->c(Ljava/lang/Object;)V

    .line 94
    .line 95
    .line 96
    invoke-static {v5, v6, v7, v8}, Lxy;->b(Latm;JLjava/util/List;)Z

    .line 97
    .line 98
    .line 99
    move-result v5

    .line 100
    if-nez v5, :cond_3

    .line 101
    .line 102
    goto :goto_4

    .line 103
    :cond_1
    invoke-interface {p4, v8}, Ljava/util/Map;->containsKey(Ljava/lang/Object;)Z

    .line 104
    .line 105
    .line 106
    move-result v5

    .line 107
    if-eqz v5, :cond_4

    .line 108
    .line 109
    invoke-interface {p4, v8}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 110
    .line 111
    .line 112
    move-result-object v5

    .line 113
    invoke-static {v5}, Lacyo;->c(Ljava/lang/Object;)V

    .line 114
    .line 115
    .line 116
    check-cast v5, Latk;

    .line 117
    .line 118
    invoke-interface {v5}, Latk;->l()Latm;

    .line 119
    .line 120
    .line 121
    move-result-object v8

    .line 122
    const-string v9, "getCaptureType(...)"

    .line 123
    .line 124
    invoke-static {v8, v9}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 125
    .line 126
    .line 127
    invoke-interface {v5}, Latk;->l()Latm;

    .line 128
    .line 129
    .line 130
    move-result-object v9

    .line 131
    sget-object v10, Latm;->e:Latm;

    .line 132
    .line 133
    if-ne v9, v10, :cond_2

    .line 134
    .line 135
    check-cast v5, Laxu;

    .line 136
    .line 137
    invoke-virtual {v5}, Laxu;->G()Ljava/util/List;

    .line 138
    .line 139
    .line 140
    move-result-object v5

    .line 141
    const-string v9, "getCaptureTypes(...)"

    .line 142
    .line 143
    invoke-static {v5, v9}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 144
    .line 145
    .line 146
    goto :goto_3

    .line 147
    :cond_2
    sget-object v5, Lacuo;->a:Lacuo;

    .line 148
    .line 149
    :goto_3
    invoke-static {v8, v6, v7, v5}, Lxy;->b(Latm;JLjava/util/List;)Z

    .line 150
    .line 151
    .line 152
    move-result v5

    .line 153
    if-nez v5, :cond_3

    .line 154
    .line 155
    :goto_4
    move v5, v3

    .line 156
    goto :goto_5

    .line 157
    :cond_3
    add-int/lit8 v4, v4, 0x1

    .line 158
    .line 159
    goto :goto_1

    .line 160
    :cond_4
    new-instance p0, Ljava/lang/AssertionError;

    .line 161
    .line 162
    const-string p1, "SurfaceConfig does not map to any use case"

    .line 163
    .line 164
    invoke-direct {p0, p1}, Ljava/lang/AssertionError;-><init>(Ljava/lang/Object;)V

    .line 165
    .line 166
    .line 167
    throw p0

    .line 168
    :cond_5
    :goto_5
    new-instance v1, Lqm;

    .line 169
    .line 170
    invoke-direct {v1, p0, v0, v3}, Lqm;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 171
    .line 172
    .line 173
    new-instance v3, Lacto;

    .line 174
    .line 175
    invoke-direct {v3, v1}, Lacto;-><init>(Lacxh;)V

    .line 176
    .line 177
    .line 178
    if-eqz v5, :cond_6

    .line 179
    .line 180
    invoke-interface {v3}, Lacth;->a()Ljava/lang/Object;

    .line 181
    .line 182
    .line 183
    move-result-object v1

    .line 184
    check-cast v1, Ljava/lang/Boolean;

    .line 185
    .line 186
    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 187
    .line 188
    .line 189
    move-result v1

    .line 190
    if-eqz v1, :cond_6

    .line 191
    .line 192
    move-object v2, v0

    .line 193
    goto :goto_6

    .line 194
    :cond_6
    goto/16 :goto_0

    .line 195
    .line 196
    :cond_7
    :goto_6
    return-object v2
.end method

.method private final p(Ljava/util/Map;ILandroid/util/Rational;)V
    .locals 1

    .line 1
    iget-object p0, p0, Lqr;->D:Lagb;

    .line 2
    .line 3
    invoke-virtual {p0}, Lagb;->d()Landroid/hardware/camera2/params/StreamConfigurationMap;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    const/4 v0, 0x1

    .line 8
    invoke-static {p0, p2, v0, p3}, Lqr;->g(Landroid/hardware/camera2/params/StreamConfigurationMap;IZLandroid/util/Rational;)Landroid/util/Size;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    if-eqz p0, :cond_0

    .line 13
    .line 14
    invoke-static {p2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 15
    .line 16
    .line 17
    move-result-object p2

    .line 18
    invoke-interface {p1, p2, p0}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 19
    .line 20
    .line 21
    :cond_0
    return-void
.end method

.method private final q(Ljava/util/Map;Landroid/util/Size;I)V
    .locals 2

    .line 1
    iget-boolean v0, p0, Lqr;->x:Z

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    iget-boolean v0, p0, Lqr;->b:Z

    .line 6
    .line 7
    if-eqz v0, :cond_2

    .line 8
    .line 9
    :cond_0
    iget-object p0, p0, Lqr;->D:Lagb;

    .line 10
    .line 11
    invoke-virtual {p0}, Lagb;->d()Landroid/hardware/camera2/params/StreamConfigurationMap;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    const/4 v0, 0x0

    .line 16
    const/4 v1, 0x0

    .line 17
    invoke-static {p0, p3, v1, v0}, Lqr;->g(Landroid/hardware/camera2/params/StreamConfigurationMap;IZLandroid/util/Rational;)Landroid/util/Size;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    invoke-static {p3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 22
    .line 23
    .line 24
    move-result-object p3

    .line 25
    if-eqz p0, :cond_1

    .line 26
    .line 27
    const/4 v0, 0x2

    .line 28
    new-array v0, v0, [Landroid/util/Size;

    .line 29
    .line 30
    aput-object p2, v0, v1

    .line 31
    .line 32
    const/4 p2, 0x1

    .line 33
    aput-object p0, v0, p2

    .line 34
    .line 35
    invoke-static {v0}, Lzws;->al([Ljava/lang/Object;)Ljava/util/List;

    .line 36
    .line 37
    .line 38
    move-result-object p0

    .line 39
    new-instance p2, Latt;

    .line 40
    .line 41
    invoke-direct {p2, v1}, Latt;-><init>(Z)V

    .line 42
    .line 43
    .line 44
    invoke-static {p0, p2}, Ljava/util/Collections;->min(Ljava/util/Collection;Ljava/util/Comparator;)Ljava/lang/Object;

    .line 45
    .line 46
    .line 47
    move-result-object p0

    .line 48
    move-object p2, p0

    .line 49
    check-cast p2, Landroid/util/Size;

    .line 50
    .line 51
    :cond_1
    invoke-interface {p1, p3, p2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 52
    .line 53
    .line 54
    :cond_2
    return-void
.end method

.method private static final r(Landroid/util/Range;Landroid/util/Range;)I
    .locals 3

    .line 1
    invoke-virtual {p1}, Landroid/util/Range;->getUpper()Ljava/lang/Comparable;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-virtual {p0, v0}, Landroid/util/Range;->contains(Ljava/lang/Comparable;)Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-nez v0, :cond_1

    .line 10
    .line 11
    invoke-virtual {p1}, Landroid/util/Range;->getLower()Ljava/lang/Comparable;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    invoke-virtual {p0, v0}, Landroid/util/Range;->contains(Ljava/lang/Comparable;)Z

    .line 16
    .line 17
    .line 18
    move-result v0

    .line 19
    if-nez v0, :cond_1

    .line 20
    .line 21
    invoke-virtual {p0}, Landroid/util/Range;->getLower()Ljava/lang/Comparable;

    .line 22
    .line 23
    .line 24
    move-result-object v0

    .line 25
    check-cast v0, Ljava/lang/Number;

    .line 26
    .line 27
    invoke-virtual {v0}, Ljava/lang/Number;->intValue()I

    .line 28
    .line 29
    .line 30
    move-result v0

    .line 31
    invoke-virtual {p1}, Landroid/util/Range;->getUpper()Ljava/lang/Comparable;

    .line 32
    .line 33
    .line 34
    move-result-object v1

    .line 35
    check-cast v1, Ljava/lang/Number;

    .line 36
    .line 37
    invoke-virtual {v1}, Ljava/lang/Number;->intValue()I

    .line 38
    .line 39
    .line 40
    move-result v1

    .line 41
    const-string v2, "getUpper(...)"

    .line 42
    .line 43
    if-le v0, v1, :cond_0

    .line 44
    .line 45
    invoke-virtual {p0}, Landroid/util/Range;->getLower()Ljava/lang/Comparable;

    .line 46
    .line 47
    .line 48
    move-result-object p0

    .line 49
    check-cast p0, Ljava/lang/Number;

    .line 50
    .line 51
    invoke-virtual {p0}, Ljava/lang/Number;->intValue()I

    .line 52
    .line 53
    .line 54
    move-result p0

    .line 55
    invoke-virtual {p1}, Landroid/util/Range;->getUpper()Ljava/lang/Comparable;

    .line 56
    .line 57
    .line 58
    move-result-object p1

    .line 59
    invoke-static {p1, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 60
    .line 61
    .line 62
    check-cast p1, Ljava/lang/Number;

    .line 63
    .line 64
    invoke-virtual {p1}, Ljava/lang/Number;->intValue()I

    .line 65
    .line 66
    .line 67
    move-result p1

    .line 68
    sub-int/2addr p0, p1

    .line 69
    goto :goto_0

    .line 70
    :cond_0
    invoke-virtual {p1}, Landroid/util/Range;->getLower()Ljava/lang/Comparable;

    .line 71
    .line 72
    .line 73
    move-result-object p1

    .line 74
    check-cast p1, Ljava/lang/Number;

    .line 75
    .line 76
    invoke-virtual {p1}, Ljava/lang/Number;->intValue()I

    .line 77
    .line 78
    .line 79
    move-result p1

    .line 80
    invoke-virtual {p0}, Landroid/util/Range;->getUpper()Ljava/lang/Comparable;

    .line 81
    .line 82
    .line 83
    move-result-object p0

    .line 84
    invoke-static {p0, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 85
    .line 86
    .line 87
    check-cast p0, Ljava/lang/Number;

    .line 88
    .line 89
    invoke-virtual {p0}, Ljava/lang/Number;->intValue()I

    .line 90
    .line 91
    .line 92
    move-result p0

    .line 93
    sub-int p0, p1, p0

    .line 94
    .line 95
    :goto_0
    return p0

    .line 96
    :cond_1
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 97
    .line 98
    const-string p1, "Ranges must not intersect"

    .line 99
    .line 100
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 101
    .line 102
    .line 103
    throw p0
.end method

.method private static final s(Landroid/util/Range;)I
    .locals 2

    .line 1
    invoke-virtual {p0}, Landroid/util/Range;->getUpper()Ljava/lang/Comparable;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    check-cast v0, Ljava/lang/Number;

    .line 6
    .line 7
    invoke-virtual {v0}, Ljava/lang/Number;->intValue()I

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    invoke-virtual {p0}, Landroid/util/Range;->getLower()Ljava/lang/Comparable;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    const-string v1, "getLower(...)"

    .line 16
    .line 17
    invoke-static {p0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 18
    .line 19
    .line 20
    check-cast p0, Ljava/lang/Number;

    .line 21
    .line 22
    invoke-virtual {p0}, Ljava/lang/Number;->intValue()I

    .line 23
    .line 24
    .line 25
    move-result p0

    .line 26
    sub-int/2addr v0, p0

    .line 27
    add-int/lit8 v0, v0, 0x1

    .line 28
    .line 29
    return v0
.end method

.method private static final t(Landroid/util/Range;I[Landroid/util/Range;)Landroid/util/Range;
    .locals 18

    .line 1
    move/from16 v0, p1

    .line 2
    .line 3
    move-object/from16 v1, p2

    .line 4
    .line 5
    const-string v2, "intersect(...)"

    .line 6
    .line 7
    sget-object v3, Lasz;->a:Landroid/util/Range;

    .line 8
    .line 9
    move-object/from16 v4, p0

    .line 10
    .line 11
    invoke-static {v4, v3}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 12
    .line 13
    .line 14
    move-result v5

    .line 15
    const-string v6, "FRAME_RATE_RANGE_UNSPECIFIED"

    .line 16
    .line 17
    if-eqz v5, :cond_0

    .line 18
    .line 19
    invoke-static {v3, v6}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 20
    .line 21
    .line 22
    return-object v3

    .line 23
    :cond_0
    if-nez v1, :cond_1

    .line 24
    .line 25
    invoke-static {v3, v6}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 26
    .line 27
    .line 28
    return-object v3

    .line 29
    :cond_1
    new-instance v5, Landroid/util/Range;

    .line 30
    .line 31
    invoke-virtual {v4}, Landroid/util/Range;->getLower()Ljava/lang/Comparable;

    .line 32
    .line 33
    .line 34
    move-result-object v6

    .line 35
    const-string v7, "getLower(...)"

    .line 36
    .line 37
    invoke-static {v6, v7}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 38
    .line 39
    .line 40
    check-cast v6, Ljava/lang/Number;

    .line 41
    .line 42
    invoke-virtual {v6}, Ljava/lang/Number;->intValue()I

    .line 43
    .line 44
    .line 45
    move-result v6

    .line 46
    invoke-static {v6, v0}, Ljava/lang/Math;->min(II)I

    .line 47
    .line 48
    .line 49
    move-result v6

    .line 50
    invoke-static {v6}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 51
    .line 52
    .line 53
    move-result-object v6

    .line 54
    invoke-virtual {v4}, Landroid/util/Range;->getUpper()Ljava/lang/Comparable;

    .line 55
    .line 56
    .line 57
    move-result-object v4

    .line 58
    const-string v7, "getUpper(...)"

    .line 59
    .line 60
    invoke-static {v4, v7}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 61
    .line 62
    .line 63
    check-cast v4, Ljava/lang/Number;

    .line 64
    .line 65
    invoke-virtual {v4}, Ljava/lang/Number;->intValue()I

    .line 66
    .line 67
    .line 68
    move-result v4

    .line 69
    invoke-static {v4, v0}, Ljava/lang/Math;->min(II)I

    .line 70
    .line 71
    .line 72
    move-result v4

    .line 73
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 74
    .line 75
    .line 76
    move-result-object v4

    .line 77
    invoke-direct {v5, v6, v4}, Landroid/util/Range;-><init>(Ljava/lang/Comparable;Ljava/lang/Comparable;)V

    .line 78
    .line 79
    .line 80
    const/4 v4, 0x0

    .line 81
    move-object v7, v3

    .line 82
    move v6, v4

    .line 83
    :goto_0
    array-length v8, v1

    .line 84
    if-ge v4, v8, :cond_b

    .line 85
    .line 86
    aget-object v8, v1, v4

    .line 87
    .line 88
    invoke-virtual {v8}, Landroid/util/Range;->getLower()Ljava/lang/Comparable;

    .line 89
    .line 90
    .line 91
    move-result-object v9

    .line 92
    check-cast v9, Ljava/lang/Number;

    .line 93
    .line 94
    invoke-virtual {v9}, Ljava/lang/Number;->intValue()I

    .line 95
    .line 96
    .line 97
    move-result v9

    .line 98
    if-lt v0, v9, :cond_a

    .line 99
    .line 100
    invoke-static {v7, v3}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 101
    .line 102
    .line 103
    move-result v9

    .line 104
    const/4 v10, 0x1

    .line 105
    if-ne v10, v9, :cond_2

    .line 106
    .line 107
    move-object v7, v8

    .line 108
    :cond_2
    invoke-static {v8, v5}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 109
    .line 110
    .line 111
    move-result v9

    .line 112
    if-eqz v9, :cond_3

    .line 113
    .line 114
    move-object v3, v8

    .line 115
    goto/16 :goto_3

    .line 116
    .line 117
    :cond_3
    :try_start_0
    invoke-virtual {v8, v5}, Landroid/util/Range;->intersect(Landroid/util/Range;)Landroid/util/Range;

    .line 118
    .line 119
    .line 120
    move-result-object v9

    .line 121
    invoke-static {v9}, Lacyo;->c(Ljava/lang/Object;)V

    .line 122
    .line 123
    .line 124
    invoke-static {v9}, Lqr;->s(Landroid/util/Range;)I

    .line 125
    .line 126
    .line 127
    move-result v9

    .line 128
    if-nez v6, :cond_4

    .line 129
    .line 130
    move-object v7, v8

    .line 131
    move v6, v9

    .line 132
    goto/16 :goto_2

    .line 133
    .line 134
    :cond_4
    if-lt v9, v6, :cond_a

    .line 135
    .line 136
    invoke-static {v7}, Lacyo;->c(Ljava/lang/Object;)V

    .line 137
    .line 138
    .line 139
    invoke-virtual {v7, v5}, Landroid/util/Range;->intersect(Landroid/util/Range;)Landroid/util/Range;

    .line 140
    .line 141
    .line 142
    move-result-object v9

    .line 143
    invoke-static {v9, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 144
    .line 145
    .line 146
    invoke-static {v9}, Lqr;->s(Landroid/util/Range;)I

    .line 147
    .line 148
    .line 149
    move-result v9

    .line 150
    int-to-double v9, v9

    .line 151
    invoke-virtual {v8, v5}, Landroid/util/Range;->intersect(Landroid/util/Range;)Landroid/util/Range;

    .line 152
    .line 153
    .line 154
    move-result-object v11

    .line 155
    invoke-static {v11, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 156
    .line 157
    .line 158
    invoke-static {v11}, Lqr;->s(Landroid/util/Range;)I

    .line 159
    .line 160
    .line 161
    move-result v11

    .line 162
    int-to-double v11, v11

    .line 163
    invoke-static {v8}, Lqr;->s(Landroid/util/Range;)I

    .line 164
    .line 165
    .line 166
    move-result v13

    .line 167
    int-to-double v13, v13

    .line 168
    div-double v13, v11, v13

    .line 169
    .line 170
    invoke-static {v7}, Lqr;->s(Landroid/util/Range;)I

    .line 171
    .line 172
    .line 173
    move-result v15

    .line 174
    int-to-double v0, v15

    .line 175
    div-double v0, v9, v0

    .line 176
    .line 177
    cmpl-double v15, v11, v9

    .line 178
    .line 179
    const-wide/high16 v16, 0x3fe0000000000000L    # 0.5

    .line 180
    .line 181
    if-lez v15, :cond_5

    .line 182
    .line 183
    cmpl-double v9, v13, v16

    .line 184
    .line 185
    if-gez v9, :cond_7

    .line 186
    .line 187
    cmpl-double v0, v13, v0

    .line 188
    .line 189
    if-ltz v0, :cond_8

    .line 190
    .line 191
    goto :goto_1

    .line 192
    :cond_5
    cmpg-double v9, v11, v9

    .line 193
    .line 194
    if-nez v9, :cond_6

    .line 195
    .line 196
    cmpl-double v9, v13, v0

    .line 197
    .line 198
    if-gtz v9, :cond_7

    .line 199
    .line 200
    cmpg-double v0, v13, v0

    .line 201
    .line 202
    if-nez v0, :cond_8

    .line 203
    .line 204
    invoke-virtual {v8}, Landroid/util/Range;->getLower()Ljava/lang/Comparable;

    .line 205
    .line 206
    .line 207
    move-result-object v0

    .line 208
    check-cast v0, Ljava/lang/Number;

    .line 209
    .line 210
    invoke-virtual {v0}, Ljava/lang/Number;->intValue()I

    .line 211
    .line 212
    .line 213
    move-result v0

    .line 214
    invoke-virtual {v7}, Landroid/util/Range;->getLower()Ljava/lang/Comparable;

    .line 215
    .line 216
    .line 217
    move-result-object v1

    .line 218
    check-cast v1, Ljava/lang/Number;

    .line 219
    .line 220
    invoke-virtual {v1}, Ljava/lang/Number;->intValue()I

    .line 221
    .line 222
    .line 223
    move-result v1

    .line 224
    if-le v0, v1, :cond_8

    .line 225
    .line 226
    goto :goto_1

    .line 227
    :cond_6
    cmpg-double v9, v0, v16

    .line 228
    .line 229
    if-gez v9, :cond_8

    .line 230
    .line 231
    cmpl-double v0, v13, v0

    .line 232
    .line 233
    if-lez v0, :cond_8

    .line 234
    .line 235
    :cond_7
    :goto_1
    move-object v7, v8

    .line 236
    :cond_8
    invoke-virtual {v5, v7}, Landroid/util/Range;->intersect(Landroid/util/Range;)Landroid/util/Range;

    .line 237
    .line 238
    .line 239
    move-result-object v0

    .line 240
    invoke-static {v0, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 241
    .line 242
    .line 243
    invoke-static {v0}, Lqr;->s(Landroid/util/Range;)I

    .line 244
    .line 245
    .line 246
    move-result v0
    :try_end_0
    .catch Ljava/lang/IllegalArgumentException; {:try_start_0 .. :try_end_0} :catch_0

    .line 247
    move v6, v0

    .line 248
    goto :goto_2

    .line 249
    :catch_0
    if-nez v6, :cond_a

    .line 250
    .line 251
    invoke-static {v8, v5}, Lqr;->r(Landroid/util/Range;Landroid/util/Range;)I

    .line 252
    .line 253
    .line 254
    move-result v0

    .line 255
    invoke-static {v7}, Lacyo;->c(Ljava/lang/Object;)V

    .line 256
    .line 257
    .line 258
    invoke-static {v7, v5}, Lqr;->r(Landroid/util/Range;Landroid/util/Range;)I

    .line 259
    .line 260
    .line 261
    move-result v1

    .line 262
    if-lt v0, v1, :cond_9

    .line 263
    .line 264
    invoke-static {v8, v5}, Lqr;->r(Landroid/util/Range;Landroid/util/Range;)I

    .line 265
    .line 266
    .line 267
    move-result v0

    .line 268
    invoke-static {v7}, Lacyo;->c(Ljava/lang/Object;)V

    .line 269
    .line 270
    .line 271
    invoke-static {v7, v5}, Lqr;->r(Landroid/util/Range;Landroid/util/Range;)I

    .line 272
    .line 273
    .line 274
    move-result v1

    .line 275
    if-ne v0, v1, :cond_a

    .line 276
    .line 277
    invoke-virtual {v8}, Landroid/util/Range;->getLower()Ljava/lang/Comparable;

    .line 278
    .line 279
    .line 280
    move-result-object v0

    .line 281
    check-cast v0, Ljava/lang/Number;

    .line 282
    .line 283
    invoke-virtual {v0}, Ljava/lang/Number;->intValue()I

    .line 284
    .line 285
    .line 286
    move-result v0

    .line 287
    invoke-virtual {v7}, Landroid/util/Range;->getUpper()Ljava/lang/Comparable;

    .line 288
    .line 289
    .line 290
    move-result-object v1

    .line 291
    check-cast v1, Ljava/lang/Number;

    .line 292
    .line 293
    invoke-virtual {v1}, Ljava/lang/Number;->intValue()I

    .line 294
    .line 295
    .line 296
    move-result v1

    .line 297
    if-gt v0, v1, :cond_9

    .line 298
    .line 299
    invoke-static {v8}, Lqr;->s(Landroid/util/Range;)I

    .line 300
    .line 301
    .line 302
    move-result v0

    .line 303
    invoke-static {v7}, Lacyo;->c(Ljava/lang/Object;)V

    .line 304
    .line 305
    .line 306
    invoke-static {v7}, Lqr;->s(Landroid/util/Range;)I

    .line 307
    .line 308
    .line 309
    move-result v1

    .line 310
    if-ge v0, v1, :cond_a

    .line 311
    .line 312
    :cond_9
    move-object v7, v8

    .line 313
    :cond_a
    :goto_2
    add-int/lit8 v4, v4, 0x1

    .line 314
    .line 315
    move/from16 v0, p1

    .line 316
    .line 317
    move-object/from16 v1, p2

    .line 318
    .line 319
    goto/16 :goto_0

    .line 320
    .line 321
    :cond_b
    move-object v3, v7

    .line 322
    :goto_3
    invoke-static {v3}, Lacyo;->c(Ljava/lang/Object;)V

    .line 323
    .line 324
    .line 325
    return-object v3
.end method

.method private final u(Ljava/util/List;Ljava/util/List;Ljava/util/List;Ljava/util/List;Ljava/util/Map;Ljava/util/Map;I)Ljava/util/List;
    .locals 5

    .line 1
    new-instance v0, Ljava/util/ArrayList;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 4
    .line 5
    .line 6
    invoke-interface {p1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 7
    .line 8
    .line 9
    move-result-object p1

    .line 10
    :goto_0
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 11
    .line 12
    .line 13
    move-result v1

    .line 14
    if-eqz v1, :cond_0

    .line 15
    .line 16
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 17
    .line 18
    .line 19
    move-result-object v1

    .line 20
    check-cast v1, Lapi;

    .line 21
    .line 22
    iget-object v2, v1, Lapi;->a:Latd;

    .line 23
    .line 24
    invoke-interface {v0, v2}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 25
    .line 26
    .line 27
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 28
    .line 29
    .line 30
    move-result v2

    .line 31
    add-int/lit8 v2, v2, -0x1

    .line 32
    .line 33
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 34
    .line 35
    .line 36
    move-result-object v2

    .line 37
    invoke-interface {p5, v2, v1}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 38
    .line 39
    .line 40
    goto :goto_0

    .line 41
    :cond_0
    invoke-interface {p2}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 42
    .line 43
    .line 44
    move-result-object p1

    .line 45
    const/4 p2, 0x0

    .line 46
    :goto_1
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 47
    .line 48
    .line 49
    move-result p5

    .line 50
    if-eqz p5, :cond_1

    .line 51
    .line 52
    add-int/lit8 p5, p2, 0x1

    .line 53
    .line 54
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 55
    .line 56
    .line 57
    move-result-object v1

    .line 58
    check-cast v1, Landroid/util/Size;

    .line 59
    .line 60
    invoke-interface {p4, p2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 61
    .line 62
    .line 63
    move-result-object p2

    .line 64
    check-cast p2, Ljava/lang/Number;

    .line 65
    .line 66
    invoke-virtual {p2}, Ljava/lang/Number;->intValue()I

    .line 67
    .line 68
    .line 69
    move-result p2

    .line 70
    invoke-interface {p3, p2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 71
    .line 72
    .line 73
    move-result-object p2

    .line 74
    check-cast p2, Latk;

    .line 75
    .line 76
    invoke-interface {p2}, Latk;->b()I

    .line 77
    .line 78
    .line 79
    move-result v2

    .line 80
    invoke-interface {p2}, Latk;->k()Lata;

    .line 81
    .line 82
    .line 83
    move-result-object v3

    .line 84
    const-string v4, "getStreamUseCase(...)"

    .line 85
    .line 86
    invoke-static {v3, v4}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 87
    .line 88
    .line 89
    sget-object v4, Latd;->a:Lata;

    .line 90
    .line 91
    invoke-virtual {p0, v2}, Lqr;->b(I)Late;

    .line 92
    .line 93
    .line 94
    move-result-object v4

    .line 95
    invoke-static {v2, v1, v4, p7, v3}, Lauh;->B(ILandroid/util/Size;Late;ILata;)Latd;

    .line 96
    .line 97
    .line 98
    move-result-object v1

    .line 99
    invoke-interface {v0, v1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 100
    .line 101
    .line 102
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 103
    .line 104
    .line 105
    move-result v1

    .line 106
    add-int/lit8 v1, v1, -0x1

    .line 107
    .line 108
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 109
    .line 110
    .line 111
    move-result-object v1

    .line 112
    invoke-interface {p6, v1, p2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 113
    .line 114
    .line 115
    move p2, p5

    .line 116
    goto :goto_1

    .line 117
    :cond_1
    return-object v0
.end method


# virtual methods
.method public final a()Late;
    .locals 0

    .line 1
    iget-object p0, p0, Lqr;->c:Late;

    .line 2
    .line 3
    if-nez p0, :cond_0

    .line 4
    .line 5
    const-string p0, "surfaceSizeDefinition"

    .line 6
    .line 7
    invoke-static {p0}, Lacyo;->j(Ljava/lang/String;)V

    .line 8
    .line 9
    .line 10
    const/4 p0, 0x0

    .line 11
    :cond_0
    return-object p0
.end method

.method public final b(I)Late;
    .locals 7

    .line 1
    iget-object v0, p0, Lqr;->B:Ljava/util/List;

    .line 2
    .line 3
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    invoke-interface {v0, v1}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 8
    .line 9
    .line 10
    move-result v2

    .line 11
    if-nez v2, :cond_1

    .line 12
    .line 13
    invoke-virtual {p0}, Lqr;->a()Late;

    .line 14
    .line 15
    .line 16
    move-result-object v2

    .line 17
    iget-object v2, v2, Late;->b:Ljava/util/Map;

    .line 18
    .line 19
    sget-object v3, Lavx;->d:Landroid/util/Size;

    .line 20
    .line 21
    const-string v4, "RESOLUTION_720P"

    .line 22
    .line 23
    invoke-static {v3, v4}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 24
    .line 25
    .line 26
    invoke-direct {p0, v2, v3, p1}, Lqr;->q(Ljava/util/Map;Landroid/util/Size;I)V

    .line 27
    .line 28
    .line 29
    invoke-virtual {p0}, Lqr;->a()Late;

    .line 30
    .line 31
    .line 32
    move-result-object v2

    .line 33
    iget-object v2, v2, Late;->d:Ljava/util/Map;

    .line 34
    .line 35
    sget-object v3, Lavx;->f:Landroid/util/Size;

    .line 36
    .line 37
    const-string v4, "RESOLUTION_1440P"

    .line 38
    .line 39
    invoke-static {v3, v4}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 40
    .line 41
    .line 42
    invoke-direct {p0, v2, v3, p1}, Lqr;->q(Ljava/util/Map;Landroid/util/Size;I)V

    .line 43
    .line 44
    .line 45
    invoke-virtual {p0}, Lqr;->a()Late;

    .line 46
    .line 47
    .line 48
    move-result-object v2

    .line 49
    iget-object v2, v2, Late;->f:Ljava/util/Map;

    .line 50
    .line 51
    const/4 v3, 0x0

    .line 52
    invoke-direct {p0, v2, p1, v3}, Lqr;->p(Ljava/util/Map;ILandroid/util/Rational;)V

    .line 53
    .line 54
    .line 55
    invoke-virtual {p0}, Lqr;->a()Late;

    .line 56
    .line 57
    .line 58
    move-result-object v2

    .line 59
    iget-object v2, v2, Late;->g:Ljava/util/Map;

    .line 60
    .line 61
    sget-object v4, Latr;->a:Landroid/util/Rational;

    .line 62
    .line 63
    invoke-direct {p0, v2, p1, v4}, Lqr;->p(Ljava/util/Map;ILandroid/util/Rational;)V

    .line 64
    .line 65
    .line 66
    invoke-virtual {p0}, Lqr;->a()Late;

    .line 67
    .line 68
    .line 69
    move-result-object v2

    .line 70
    iget-object v2, v2, Late;->h:Ljava/util/Map;

    .line 71
    .line 72
    sget-object v4, Latr;->c:Landroid/util/Rational;

    .line 73
    .line 74
    invoke-direct {p0, v2, p1, v4}, Lqr;->p(Ljava/util/Map;ILandroid/util/Rational;)V

    .line 75
    .line 76
    .line 77
    invoke-virtual {p0}, Lqr;->a()Late;

    .line 78
    .line 79
    .line 80
    move-result-object v2

    .line 81
    iget-object v2, v2, Late;->i:Ljava/util/Map;

    .line 82
    .line 83
    sget v4, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 84
    .line 85
    const/16 v5, 0x1f

    .line 86
    .line 87
    if-lt v4, v5, :cond_0

    .line 88
    .line 89
    iget-boolean v4, p0, Lqr;->z:Z

    .line 90
    .line 91
    if-eqz v4, :cond_0

    .line 92
    .line 93
    iget-object v4, p0, Lqr;->a:Lzk;

    .line 94
    .line 95
    invoke-static {}, Lpz$$ExternalSyntheticApiModelOutline6;->m()Landroid/hardware/camera2/CameraCharacteristics$Key;

    .line 96
    .line 97
    .line 98
    move-result-object v5

    .line 99
    const-string v6, "SCALER_STREAM_CONFIGURATION_MAP_MAXIMUM_RESOLUTION"

    .line 100
    .line 101
    invoke-static {v5, v6}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 102
    .line 103
    .line 104
    invoke-interface {v4, v5}, Lzk;->ds(Landroid/hardware/camera2/CameraCharacteristics$Key;)Ljava/lang/Object;

    .line 105
    .line 106
    .line 107
    move-result-object v4

    .line 108
    check-cast v4, Landroid/hardware/camera2/params/StreamConfigurationMap;

    .line 109
    .line 110
    if-eqz v4, :cond_0

    .line 111
    .line 112
    const/4 v5, 0x1

    .line 113
    invoke-static {v4, p1, v5, v3}, Lqr;->g(Landroid/hardware/camera2/params/StreamConfigurationMap;IZLandroid/util/Rational;)Landroid/util/Size;

    .line 114
    .line 115
    .line 116
    move-result-object p1

    .line 117
    if-eqz p1, :cond_0

    .line 118
    .line 119
    invoke-interface {v2, v1, p1}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 120
    .line 121
    .line 122
    :cond_0
    invoke-interface {v0, v1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 123
    .line 124
    .line 125
    :cond_1
    invoke-virtual {p0}, Lqr;->a()Late;

    .line 126
    .line 127
    .line 128
    move-result-object p0

    .line 129
    return-object p0
.end method

.method public final c()V
    .locals 17

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    iget-object v0, v1, Lqr;->d:Lva;

    .line 4
    .line 5
    invoke-virtual {v0}, Lva;->b()Landroid/util/Size;

    .line 6
    .line 7
    .line 8
    move-result-object v5

    .line 9
    const/4 v2, 0x0

    .line 10
    const/4 v3, 0x0

    .line 11
    const/4 v4, 0x1

    .line 12
    :try_start_0
    iget-object v0, v1, Lqr;->k:Ljava/lang/String;

    .line 13
    .line 14
    invoke-static {v0}, Ljava/lang/Integer;->parseInt(Ljava/lang/String;)I

    .line 15
    .line 16
    .line 17
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    const/16 v6, 0xd

    .line 22
    .line 23
    invoke-static {v6}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 24
    .line 25
    .line 26
    move-result-object v6

    .line 27
    const/16 v7, 0xa

    .line 28
    .line 29
    invoke-static {v7}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 30
    .line 31
    .line 32
    move-result-object v7

    .line 33
    const/16 v8, 0x8

    .line 34
    .line 35
    invoke-static {v8}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 36
    .line 37
    .line 38
    move-result-object v9

    .line 39
    const/16 v10, 0xc

    .line 40
    .line 41
    invoke-static {v10}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 42
    .line 43
    .line 44
    move-result-object v10

    .line 45
    const/4 v11, 0x6

    .line 46
    invoke-static {v11}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 47
    .line 48
    .line 49
    move-result-object v12

    .line 50
    const/4 v13, 0x5

    .line 51
    invoke-static {v13}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 52
    .line 53
    .line 54
    move-result-object v14

    .line 55
    const/4 v15, 0x4

    .line 56
    invoke-static {v15}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 57
    .line 58
    .line 59
    move-result-object v16

    .line 60
    new-array v8, v8, [Ljava/lang/Integer;

    .line 61
    .line 62
    aput-object v0, v8, v2

    .line 63
    .line 64
    aput-object v6, v8, v4

    .line 65
    .line 66
    const/4 v0, 0x2

    .line 67
    aput-object v7, v8, v0

    .line 68
    .line 69
    const/4 v0, 0x3

    .line 70
    aput-object v9, v8, v0

    .line 71
    .line 72
    aput-object v10, v8, v15

    .line 73
    .line 74
    aput-object v12, v8, v13

    .line 75
    .line 76
    aput-object v14, v8, v11

    .line 77
    .line 78
    const/4 v0, 0x7

    .line 79
    aput-object v16, v8, v0

    .line 80
    .line 81
    invoke-static {v8}, Lzws;->al([Ljava/lang/Object;)Ljava/util/List;

    .line 82
    .line 83
    .line 84
    move-result-object v0

    .line 85
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 86
    .line 87
    .line 88
    move-result-object v0

    .line 89
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 90
    .line 91
    .line 92
    move-result v6

    .line 93
    if-eqz v6, :cond_1

    .line 94
    .line 95
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 96
    .line 97
    .line 98
    move-result-object v6

    .line 99
    check-cast v6, Ljava/lang/Number;

    .line 100
    .line 101
    invoke-virtual {v6}, Ljava/lang/Number;->intValue()I

    .line 102
    .line 103
    .line 104
    move-result v6

    .line 105
    iget-object v7, v1, Lqr;->h:Lare;

    .line 106
    .line 107
    invoke-interface {v7, v6}, Lare;->a(I)Z

    .line 108
    .line 109
    .line 110
    move-result v8

    .line 111
    if-eqz v8, :cond_0

    .line 112
    .line 113
    invoke-interface {v7, v6}, Lare;->b(I)Larg;

    .line 114
    .line 115
    .line 116
    move-result-object v6

    .line 117
    if-eqz v6, :cond_0

    .line 118
    .line 119
    iget-object v6, v6, Larg;->a:Ljava/util/List;

    .line 120
    .line 121
    invoke-interface {v6}, Ljava/util/Collection;->isEmpty()Z

    .line 122
    .line 123
    .line 124
    move-result v7

    .line 125
    if-nez v7, :cond_0

    .line 126
    .line 127
    invoke-interface {v6, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 128
    .line 129
    .line 130
    move-result-object v0

    .line 131
    invoke-static {v0}, Lacyo;->c(Ljava/lang/Object;)V

    .line 132
    .line 133
    .line 134
    check-cast v0, Larh;

    .line 135
    .line 136
    invoke-virtual {v0}, Larh;->a()Landroid/util/Size;

    .line 137
    .line 138
    .line 139
    move-result-object v0
    :try_end_0
    .catch Ljava/lang/NumberFormatException; {:try_start_0 .. :try_end_0} :catch_0

    .line 140
    goto :goto_1

    .line 141
    :cond_0
    goto :goto_0

    .line 142
    :cond_1
    move-object v0, v3

    .line 143
    :goto_1
    if-nez v0, :cond_6

    .line 144
    .line 145
    :catch_0
    iget-object v0, v1, Lqr;->D:Lagb;

    .line 146
    .line 147
    invoke-virtual {v0}, Lagb;->d()Landroid/hardware/camera2/params/StreamConfigurationMap;

    .line 148
    .line 149
    .line 150
    move-result-object v0

    .line 151
    if-eqz v0, :cond_2

    .line 152
    .line 153
    :try_start_1
    const-class v6, Landroid/media/MediaRecorder;

    .line 154
    .line 155
    invoke-virtual {v0, v6}, Landroid/hardware/camera2/params/StreamConfigurationMap;->getOutputSizes(Ljava/lang/Class;)[Landroid/util/Size;

    .line 156
    .line 157
    .line 158
    move-result-object v0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 159
    goto :goto_2

    .line 160
    :catchall_0
    move-exception v0

    .line 161
    invoke-static {v0}, Lacsp;->O(Ljava/lang/Throwable;)Ljava/lang/Object;

    .line 162
    .line 163
    .line 164
    move-result-object v0

    .line 165
    goto :goto_2

    .line 166
    :cond_2
    move-object v0, v3

    .line 167
    :goto_2
    instance-of v6, v0, Lactl;

    .line 168
    .line 169
    if-ne v4, v6, :cond_3

    .line 170
    .line 171
    move-object v0, v3

    .line 172
    :cond_3
    check-cast v0, [Landroid/util/Size;

    .line 173
    .line 174
    if-eqz v0, :cond_5

    .line 175
    .line 176
    new-instance v6, Latt;

    .line 177
    .line 178
    invoke-direct {v6, v4}, Latt;-><init>(Z)V

    .line 179
    .line 180
    .line 181
    invoke-static {v0, v6}, Ljava/util/Arrays;->sort([Ljava/lang/Object;Ljava/util/Comparator;)V

    .line 182
    .line 183
    .line 184
    :goto_3
    array-length v4, v0

    .line 185
    if-ge v2, v4, :cond_5

    .line 186
    .line 187
    aget-object v4, v0, v2

    .line 188
    .line 189
    invoke-virtual {v4}, Landroid/util/Size;->getWidth()I

    .line 190
    .line 191
    .line 192
    move-result v6

    .line 193
    sget-object v7, Lavx;->e:Landroid/util/Size;

    .line 194
    .line 195
    invoke-virtual {v7}, Landroid/util/Size;->getWidth()I

    .line 196
    .line 197
    .line 198
    move-result v8

    .line 199
    if-gt v6, v8, :cond_4

    .line 200
    .line 201
    invoke-virtual {v4}, Landroid/util/Size;->getHeight()I

    .line 202
    .line 203
    .line 204
    move-result v6

    .line 205
    invoke-virtual {v7}, Landroid/util/Size;->getHeight()I

    .line 206
    .line 207
    .line 208
    move-result v7

    .line 209
    if-gt v6, v7, :cond_4

    .line 210
    .line 211
    move-object v3, v4

    .line 212
    goto :goto_4

    .line 213
    :cond_4
    add-int/lit8 v2, v2, 0x1

    .line 214
    .line 215
    goto :goto_3

    .line 216
    :cond_5
    :goto_4
    if-nez v3, :cond_7

    .line 217
    .line 218
    sget-object v0, Lavx;->c:Landroid/util/Size;

    .line 219
    .line 220
    const-string v2, "RESOLUTION_480P"

    .line 221
    .line 222
    invoke-static {v0, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 223
    .line 224
    .line 225
    :cond_6
    move-object v7, v0

    .line 226
    goto :goto_5

    .line 227
    :cond_7
    move-object v7, v3

    .line 228
    :goto_5
    sget-object v3, Lavx;->b:Landroid/util/Size;

    .line 229
    .line 230
    new-instance v4, Ljava/util/LinkedHashMap;

    .line 231
    .line 232
    invoke-direct {v4}, Ljava/util/LinkedHashMap;-><init>()V

    .line 233
    .line 234
    .line 235
    new-instance v6, Ljava/util/LinkedHashMap;

    .line 236
    .line 237
    invoke-direct {v6}, Ljava/util/LinkedHashMap;-><init>()V

    .line 238
    .line 239
    .line 240
    new-instance v8, Ljava/util/LinkedHashMap;

    .line 241
    .line 242
    invoke-direct {v8}, Ljava/util/LinkedHashMap;-><init>()V

    .line 243
    .line 244
    .line 245
    new-instance v9, Ljava/util/LinkedHashMap;

    .line 246
    .line 247
    invoke-direct {v9}, Ljava/util/LinkedHashMap;-><init>()V

    .line 248
    .line 249
    .line 250
    new-instance v10, Ljava/util/LinkedHashMap;

    .line 251
    .line 252
    invoke-direct {v10}, Ljava/util/LinkedHashMap;-><init>()V

    .line 253
    .line 254
    .line 255
    new-instance v11, Ljava/util/LinkedHashMap;

    .line 256
    .line 257
    invoke-direct {v11}, Ljava/util/LinkedHashMap;-><init>()V

    .line 258
    .line 259
    .line 260
    new-instance v2, Late;

    .line 261
    .line 262
    invoke-direct/range {v2 .. v11}, Late;-><init>(Landroid/util/Size;Ljava/util/Map;Landroid/util/Size;Ljava/util/Map;Landroid/util/Size;Ljava/util/Map;Ljava/util/Map;Ljava/util/Map;Ljava/util/Map;)V

    .line 263
    .line 264
    .line 265
    iput-object v2, v1, Lqr;->c:Late;

    .line 266
    .line 267
    return-void
.end method

.method public final d(Lqp;Ljava/util/List;Ljava/util/Map;Ljava/util/List;Ljava/util/List;)Z
    .locals 17

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    move-object/from16 v2, p2

    .line 6
    .line 7
    move-object/from16 v3, p3

    .line 8
    .line 9
    move-object/from16 v4, p4

    .line 10
    .line 11
    const-string v5, "newUseCaseConfigs"

    .line 12
    .line 13
    invoke-static {v4, v5}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 14
    .line 15
    .line 16
    invoke-direct/range {p0 .. p1}, Lqr;->n(Lqp;)Lqq;

    .line 17
    .line 18
    .line 19
    move-result-object v5

    .line 20
    iget-object v5, v5, Lqq;->a:Ljava/util/List;

    .line 21
    .line 22
    invoke-interface {v5}, Ljava/util/Collection;->isEmpty()Z

    .line 23
    .line 24
    .line 25
    move-result v6

    .line 26
    const/4 v7, 0x0

    .line 27
    if-nez v6, :cond_1

    .line 28
    .line 29
    invoke-interface {v5}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 30
    .line 31
    .line 32
    move-result-object v5

    .line 33
    :goto_0
    invoke-interface {v5}, Ljava/util/Iterator;->hasNext()Z

    .line 34
    .line 35
    .line 36
    move-result v6

    .line 37
    if-eqz v6, :cond_1

    .line 38
    .line 39
    invoke-interface {v5}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 40
    .line 41
    .line 42
    move-result-object v6

    .line 43
    check-cast v6, Lya;

    .line 44
    .line 45
    invoke-virtual {v6, v2}, Lya;->i(Ljava/util/List;)Ljava/util/List;

    .line 46
    .line 47
    .line 48
    move-result-object v6

    .line 49
    if-eqz v6, :cond_0

    .line 50
    .line 51
    const/4 v5, 0x1

    .line 52
    goto :goto_1

    .line 53
    :cond_0
    goto :goto_0

    .line 54
    :cond_1
    move v5, v7

    .line 55
    :goto_1
    if-eqz v5, :cond_6

    .line 56
    .line 57
    iget-object v9, v0, Lqr;->E:Lmqe;

    .line 58
    .line 59
    iget-object v10, v1, Lqp;->d:Latp;

    .line 60
    .line 61
    new-instance v11, Ljava/util/ArrayList;

    .line 62
    .line 63
    invoke-direct {v11}, Ljava/util/ArrayList;-><init>()V

    .line 64
    .line 65
    .line 66
    invoke-interface {v2}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 67
    .line 68
    .line 69
    move-result-object v12

    .line 70
    :goto_2
    invoke-interface {v12}, Ljava/util/Iterator;->hasNext()Z

    .line 71
    .line 72
    .line 73
    move-result v13

    .line 74
    if-eqz v13, :cond_4

    .line 75
    .line 76
    invoke-interface {v12}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 77
    .line 78
    .line 79
    move-result-object v13

    .line 80
    check-cast v13, Latd;

    .line 81
    .line 82
    invoke-interface {v3, v13}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 83
    .line 84
    .line 85
    move-result-object v14

    .line 86
    check-cast v14, Lalf;

    .line 87
    .line 88
    if-eqz v14, :cond_2

    .line 89
    .line 90
    iget v15, v13, Latd;->g:I

    .line 91
    .line 92
    invoke-virtual {v0, v15}, Lqr;->b(I)Late;

    .line 93
    .line 94
    .line 95
    move-result-object v15

    .line 96
    invoke-virtual {v13, v15}, Latd;->a(Late;)Landroid/util/Size;

    .line 97
    .line 98
    .line 99
    move-result-object v13

    .line 100
    new-instance v15, Lactk;

    .line 101
    .line 102
    invoke-direct {v15, v13, v14}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 103
    .line 104
    .line 105
    goto :goto_3

    .line 106
    :cond_2
    const/4 v15, 0x0

    .line 107
    :goto_3
    if-eqz v15, :cond_3

    .line 108
    .line 109
    invoke-interface {v11, v15}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 110
    .line 111
    .line 112
    :cond_3
    goto :goto_2

    .line 113
    :cond_4
    const-string v12, "videoStabilization"

    .line 114
    .line 115
    invoke-static {v10, v12}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 116
    .line 117
    .line 118
    iget-boolean v9, v9, Lmqe;->a:Z

    .line 119
    .line 120
    if-eqz v9, :cond_6

    .line 121
    .line 122
    sget-object v9, Latp;->c:Latp;

    .line 123
    .line 124
    if-ne v10, v9, :cond_6

    .line 125
    .line 126
    invoke-interface {v11}, Ljava/util/Collection;->isEmpty()Z

    .line 127
    .line 128
    .line 129
    move-result v9

    .line 130
    if-nez v9, :cond_6

    .line 131
    .line 132
    invoke-interface {v11}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 133
    .line 134
    .line 135
    move-result-object v9

    .line 136
    :goto_4
    invoke-interface {v9}, Ljava/util/Iterator;->hasNext()Z

    .line 137
    .line 138
    .line 139
    move-result v10

    .line 140
    if-eqz v10, :cond_6

    .line 141
    .line 142
    invoke-interface {v9}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 143
    .line 144
    .line 145
    move-result-object v10

    .line 146
    check-cast v10, Lactk;

    .line 147
    .line 148
    iget-object v11, v10, Lactk;->a:Ljava/lang/Object;

    .line 149
    .line 150
    check-cast v11, Landroid/util/Size;

    .line 151
    .line 152
    iget-object v10, v10, Lactk;->b:Ljava/lang/Object;

    .line 153
    .line 154
    check-cast v10, Lalf;

    .line 155
    .line 156
    sget-object v12, Lalf;->d:Lalf;

    .line 157
    .line 158
    invoke-static {v10, v12}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 159
    .line 160
    .line 161
    move-result v10

    .line 162
    if-eqz v10, :cond_5

    .line 163
    .line 164
    invoke-virtual {v11}, Landroid/util/Size;->getWidth()I

    .line 165
    .line 166
    .line 167
    move-result v10

    .line 168
    int-to-long v12, v10

    .line 169
    invoke-virtual {v11}, Landroid/util/Size;->getHeight()I

    .line 170
    .line 171
    .line 172
    move-result v10

    .line 173
    int-to-long v10, v10

    .line 174
    mul-long/2addr v12, v10

    .line 175
    const-wide/32 v10, 0x7e9000

    .line 176
    .line 177
    .line 178
    cmp-long v10, v12, v10

    .line 179
    .line 180
    if-gez v10, :cond_16

    .line 181
    .line 182
    :cond_5
    goto :goto_4

    .line 183
    :cond_6
    if-eqz v5, :cond_15

    .line 184
    .line 185
    iget-boolean v9, v1, Lqp;->h:Z

    .line 186
    .line 187
    if-eqz v9, :cond_15

    .line 188
    .line 189
    new-instance v5, Last;

    .line 190
    .line 191
    invoke-direct {v5}, Last;-><init>()V

    .line 192
    .line 193
    .line 194
    invoke-interface {v2}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 195
    .line 196
    .line 197
    move-result-object v9

    .line 198
    :goto_5
    invoke-interface {v9}, Ljava/util/Iterator;->hasNext()Z

    .line 199
    .line 200
    .line 201
    move-result v10

    .line 202
    if-eqz v10, :cond_14

    .line 203
    .line 204
    invoke-interface {v9}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 205
    .line 206
    .line 207
    move-result-object v10

    .line 208
    add-int/lit8 v11, v7, 0x1

    .line 209
    .line 210
    if-gez v7, :cond_7

    .line 211
    .line 212
    invoke-static {}, Lzws;->as()V

    .line 213
    .line 214
    .line 215
    :cond_7
    check-cast v10, Latd;

    .line 216
    .line 217
    iget v12, v10, Latd;->g:I

    .line 218
    .line 219
    invoke-virtual {v0, v12}, Lqr;->b(I)Late;

    .line 220
    .line 221
    .line 222
    move-result-object v12

    .line 223
    invoke-virtual {v10, v12}, Latd;->a(Late;)Landroid/util/Size;

    .line 224
    .line 225
    .line 226
    move-result-object v12

    .line 227
    move-object/from16 v13, p5

    .line 228
    .line 229
    invoke-interface {v13, v7}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 230
    .line 231
    .line 232
    move-result-object v7

    .line 233
    check-cast v7, Ljava/lang/Number;

    .line 234
    .line 235
    invoke-virtual {v7}, Ljava/lang/Number;->intValue()I

    .line 236
    .line 237
    .line 238
    move-result v7

    .line 239
    invoke-interface {v4, v7}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 240
    .line 241
    .line 242
    move-result-object v7

    .line 243
    check-cast v7, Latk;

    .line 244
    .line 245
    invoke-interface {v3, v10}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 246
    .line 247
    .line 248
    move-result-object v14

    .line 249
    if-eqz v14, :cond_13

    .line 250
    .line 251
    check-cast v14, Lalf;

    .line 252
    .line 253
    const-string v15, "<this>"

    .line 254
    .line 255
    invoke-static {v7, v15}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 256
    .line 257
    .line 258
    const-string v6, "resolution"

    .line 259
    .line 260
    invoke-static {v12, v6}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 261
    .line 262
    .line 263
    invoke-interface {v7}, Latk;->b()I

    .line 264
    .line 265
    .line 266
    move-result v6

    .line 267
    new-instance v8, Lanw;

    .line 268
    .line 269
    invoke-direct {v8, v12, v6}, Lard;-><init>(Landroid/util/Size;I)V

    .line 270
    .line 271
    .line 272
    sget-object v6, Lany;->a:Lany;

    .line 273
    .line 274
    invoke-static {v7, v15}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 275
    .line 276
    .line 277
    invoke-interface {v7}, Latk;->l()Latm;

    .line 278
    .line 279
    .line 280
    move-result-object v6

    .line 281
    sget v15, Laoa;->a:I

    .line 282
    .line 283
    invoke-virtual {v6}, Latm;->ordinal()I

    .line 284
    .line 285
    .line 286
    move-result v6

    .line 287
    const/4 v15, 0x2

    .line 288
    if-eqz v6, :cond_c

    .line 289
    .line 290
    const/4 v3, 0x1

    .line 291
    if-eq v6, v3, :cond_b

    .line 292
    .line 293
    if-eq v6, v15, :cond_a

    .line 294
    .line 295
    const/4 v3, 0x3

    .line 296
    if-eq v6, v3, :cond_9

    .line 297
    .line 298
    const/4 v3, 0x4

    .line 299
    if-eq v6, v3, :cond_8

    .line 300
    .line 301
    sget-object v3, Lany;->f:Lany;

    .line 302
    .line 303
    goto :goto_6

    .line 304
    :cond_8
    sget-object v3, Lany;->e:Lany;

    .line 305
    .line 306
    goto :goto_6

    .line 307
    :cond_9
    sget-object v3, Lany;->d:Lany;

    .line 308
    .line 309
    goto :goto_6

    .line 310
    :cond_a
    sget-object v3, Lany;->c:Lany;

    .line 311
    .line 312
    goto :goto_6

    .line 313
    :cond_b
    sget-object v3, Lany;->a:Lany;

    .line 314
    .line 315
    goto :goto_6

    .line 316
    :cond_c
    sget-object v3, Lany;->b:Lany;

    .line 317
    .line 318
    :goto_6
    iget-object v3, v3, Lany;->g:Ljava/lang/Class;

    .line 319
    .line 320
    if-eqz v3, :cond_d

    .line 321
    .line 322
    iput-object v3, v8, Lard;->n:Ljava/lang/Class;

    .line 323
    .line 324
    :cond_d
    invoke-static {v7, v12}, Lasn;->b(Latk;Landroid/util/Size;)Lasn;

    .line 325
    .line 326
    .line 327
    move-result-object v3

    .line 328
    const/4 v6, -0x1

    .line 329
    const/4 v12, 0x0

    .line 330
    invoke-virtual {v3, v8, v14, v12, v6}, Lasn;->j(Lard;Lalf;Ljava/lang/String;I)V

    .line 331
    .line 332
    .line 333
    iget-object v6, v1, Lqp;->i:Landroid/util/Range;

    .line 334
    .line 335
    sget-object v8, Lasz;->a:Landroid/util/Range;

    .line 336
    .line 337
    invoke-static {v6, v8}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 338
    .line 339
    .line 340
    move-result v8

    .line 341
    const/4 v14, 0x1

    .line 342
    xor-int/2addr v8, v14

    .line 343
    invoke-static {v8}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 344
    .line 345
    .line 346
    move-result-object v16

    .line 347
    invoke-virtual/range {v16 .. v16}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 348
    .line 349
    .line 350
    if-eq v14, v8, :cond_e

    .line 351
    .line 352
    move-object v6, v12

    .line 353
    :cond_e
    if-nez v6, :cond_f

    .line 354
    .line 355
    sget-object v6, Laob;->a:Landroid/util/Range;

    .line 356
    .line 357
    :cond_f
    invoke-virtual {v3, v6}, Lasn;->k(Landroid/util/Range;)V

    .line 358
    .line 359
    .line 360
    iget-object v6, v1, Lqp;->d:Latp;

    .line 361
    .line 362
    sget-object v8, Latp;->d:Latp;

    .line 363
    .line 364
    if-ne v6, v8, :cond_10

    .line 365
    .line 366
    invoke-virtual {v3, v15}, Lasn;->l(I)V

    .line 367
    .line 368
    .line 369
    goto :goto_7

    .line 370
    :cond_10
    sget-object v8, Latp;->c:Latp;

    .line 371
    .line 372
    if-ne v6, v8, :cond_11

    .line 373
    .line 374
    invoke-virtual {v3, v15}, Lasn;->n(I)V

    .line 375
    .line 376
    .line 377
    :cond_11
    :goto_7
    invoke-virtual {v3}, Lasn;->a()Lasu;

    .line 378
    .line 379
    .line 380
    move-result-object v3

    .line 381
    invoke-virtual {v5, v3}, Last;->q(Lasu;)V

    .line 382
    .line 383
    .line 384
    invoke-virtual {v5}, Last;->r()Z

    .line 385
    .line 386
    .line 387
    move-result v3

    .line 388
    iget-boolean v6, v5, Last;->k:Z

    .line 389
    .line 390
    if-nez v6, :cond_12

    .line 391
    .line 392
    const-string v6, "Template is not set"

    .line 393
    .line 394
    goto :goto_8

    .line 395
    :cond_12
    iget-object v6, v5, Last;->j:Ljava/lang/StringBuilder;

    .line 396
    .line 397
    invoke-virtual {v6}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 398
    .line 399
    .line 400
    move-result-object v6

    .line 401
    :goto_8
    new-instance v8, Ljava/lang/StringBuilder;

    .line 402
    .line 403
    const-string v15, "Cannot create a combined SessionConfig for feature combo after adding "

    .line 404
    .line 405
    invoke-direct {v8, v15}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 406
    .line 407
    .line 408
    invoke-virtual {v8, v7}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 409
    .line 410
    .line 411
    const-string v7, " with "

    .line 412
    .line 413
    invoke-virtual {v8, v7}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 414
    .line 415
    .line 416
    invoke-virtual {v8, v10}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 417
    .line 418
    .line 419
    const-string v7, " due to ["

    .line 420
    .line 421
    invoke-virtual {v8, v7}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 422
    .line 423
    .line 424
    invoke-virtual {v8, v6}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 425
    .line 426
    .line 427
    const-string v6, "]; surfaceConfigList = "

    .line 428
    .line 429
    invoke-virtual {v8, v6}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 430
    .line 431
    .line 432
    invoke-virtual {v8, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 433
    .line 434
    .line 435
    const-string v6, ", featureSettings = "

    .line 436
    .line 437
    invoke-virtual {v8, v6}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 438
    .line 439
    .line 440
    invoke-virtual {v8, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 441
    .line 442
    .line 443
    const-string v6, ", newUseCaseConfigs = "

    .line 444
    .line 445
    invoke-virtual {v8, v6}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 446
    .line 447
    .line 448
    invoke-virtual {v8, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 449
    .line 450
    .line 451
    invoke-virtual {v8}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 452
    .line 453
    .line 454
    move-result-object v6

    .line 455
    invoke-static {v3, v6}, Lbou;->i(ZLjava/lang/String;)V

    .line 456
    .line 457
    .line 458
    move-object/from16 v3, p3

    .line 459
    .line 460
    move v7, v11

    .line 461
    goto/16 :goto_5

    .line 462
    .line 463
    :cond_13
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 464
    .line 465
    const-string v1, "Required value was null."

    .line 466
    .line 467
    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 468
    .line 469
    .line 470
    throw v0

    .line 471
    :cond_14
    invoke-virtual {v5}, Lasn;->a()Lasu;

    .line 472
    .line 473
    .line 474
    move-result-object v1

    .line 475
    iget-object v0, v0, Lqr;->i:Lanx;

    .line 476
    .line 477
    invoke-interface {v0, v1}, Lanx;->a(Lasu;)Z

    .line 478
    .line 479
    .line 480
    move-result v7

    .line 481
    invoke-virtual {v1}, Lasu;->g()Ljava/util/List;

    .line 482
    .line 483
    .line 484
    move-result-object v0

    .line 485
    const-string v1, "getSurfaces(...)"

    .line 486
    .line 487
    invoke-static {v0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 488
    .line 489
    .line 490
    invoke-interface {v0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 491
    .line 492
    .line 493
    move-result-object v0

    .line 494
    :goto_9
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 495
    .line 496
    .line 497
    move-result v1

    .line 498
    if-eqz v1, :cond_16

    .line 499
    .line 500
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 501
    .line 502
    .line 503
    move-result-object v1

    .line 504
    check-cast v1, Lard;

    .line 505
    .line 506
    invoke-virtual {v1}, Lard;->d()V

    .line 507
    .line 508
    .line 509
    goto :goto_9

    .line 510
    :cond_15
    move v7, v5

    .line 511
    :cond_16
    return v7
.end method

.method public final i(Lqp;Ljava/util/List;Ljava/util/Map;Ljava/util/List;Ljava/util/List;Ljava/util/Map;)Latf;
    .locals 40

    move-object/from16 v0, p0

    move-object/from16 v8, p1

    move-object/from16 v1, p2

    move-object/from16 v2, p3

    move-object/from16 v3, p4

    .line 1
    const-string v10, "CXCP"

    const/4 v11, 0x3

    invoke-static {v10, v11}, Lamq;->f(Ljava/lang/String;I)Z

    move-result v4

    if-eqz v4, :cond_0

    .line 2
    invoke-static {v8}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    :cond_0
    iget-boolean v12, v8, Lqp;->g:Z

    const-string v13, ". New configs: "

    const-string v14, "No supported surface combination is found for camera device - Id : "

    const-string v4, "getStreamUseCase(...)"

    const/4 v5, 0x0

    if-nez v12, :cond_4

    new-instance v6, Ljava/util/ArrayList;

    .line 3
    invoke-direct {v6}, Ljava/util/ArrayList;-><init>()V

    .line 4
    invoke-interface {v1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object v7

    :goto_0
    invoke-interface {v7}, Ljava/util/Iterator;->hasNext()Z

    move-result v16

    if-eqz v16, :cond_1

    invoke-interface {v7}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v16

    move-object/from16 v11, v16

    check-cast v11, Lapi;

    iget-object v11, v11, Lapi;->a:Latd;

    .line 5
    invoke-interface {v6, v11}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    goto :goto_0

    :cond_1
    new-instance v7, Latt;

    invoke-direct {v7, v5}, Latt;-><init>(Z)V

    .line 6
    invoke-interface {v2}, Ljava/util/Map;->keySet()Ljava/util/Set;

    move-result-object v11

    invoke-interface {v11}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    move-result-object v11

    :goto_1
    invoke-interface {v11}, Ljava/util/Iterator;->hasNext()Z

    move-result v16

    if-eqz v16, :cond_3

    invoke-interface {v11}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v16

    move-object/from16 v5, v16

    check-cast v5, Latk;

    .line 7
    invoke-interface {v2, v5}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v16

    move-object/from16 v15, v16

    check-cast v15, Ljava/util/List;

    if-eqz v15, :cond_2

    .line 8
    invoke-interface {v15}, Ljava/util/Collection;->isEmpty()Z

    move-result v16

    if-nez v16, :cond_2

    .line 9
    invoke-static {v15, v7}, Ljava/util/Collections;->min(Ljava/util/Collection;Ljava/util/Comparator;)Ljava/lang/Object;

    move-result-object v15

    check-cast v15, Landroid/util/Size;

    move-object/from16 v16, v7

    .line 10
    invoke-interface {v5}, Latk;->b()I

    move-result v7

    .line 11
    invoke-interface {v5}, Latk;->k()Lata;

    move-result-object v5

    invoke-static {v5, v4}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 12
    sget-object v18, Latd;->a:Lata;

    .line 13
    invoke-static {v15}, Lacyo;->c(Ljava/lang/Object;)V

    move-object/from16 v18, v11

    .line 14
    invoke-virtual {v0, v7}, Lqr;->b(I)Late;

    move-result-object v11

    move/from16 v19, v12

    .line 15
    invoke-direct/range {p0 .. p1}, Lqr;->n(Lqp;)Lqq;

    move-result-object v12

    iget v12, v12, Lqq;->b:I

    .line 16
    invoke-static {v7, v15, v11, v12, v5}, Lauh;->B(ILandroid/util/Size;Late;ILata;)Latd;

    move-result-object v5

    .line 17
    invoke-interface {v6, v5}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    move-object/from16 v7, v16

    move-object/from16 v11, v18

    move/from16 v12, v19

    goto :goto_1

    .line 18
    :cond_2
    const-string v0, "No available output size is found for "

    const/16 v1, 0x2e

    .line 19
    invoke-static {v1, v5, v0}, La;->ck(BLjava/lang/Object;Ljava/lang/String;)Ljava/lang/String;

    move-result-object v0

    new-instance v1, Ljava/lang/IllegalArgumentException;

    .line 20
    invoke-direct {v1, v0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    throw v1

    :cond_3
    move/from16 v19, v12

    .line 21
    invoke-static {v0, v8, v6}, Lqr;->e(Lqr;Lqp;Ljava/util/List;)Z

    move-result v5

    if-nez v5, :cond_5

    .line 22
    iget-object v0, v0, Lqr;->k:Ljava/lang/String;

    new-instance v2, Ljava/lang/StringBuilder;

    .line 23
    invoke-direct {v2, v14}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v2, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const-string v0, ". May be attempting to bind too many use cases. Existing surfaces: "

    invoke-virtual {v2, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v2, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    invoke-virtual {v2, v13}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v2, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    const-string v0, ". GroupableFeature settings: "

    invoke-virtual {v2, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v2, v8}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    const/16 v1, 0x2e

    invoke-virtual {v2, v1}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v0

    new-instance v1, Ljava/lang/IllegalArgumentException;

    .line 24
    invoke-direct {v1, v0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    throw v1

    :cond_4
    move/from16 v19, v12

    .line 25
    :cond_5
    iget-boolean v11, v8, Lqp;->f:Z

    if-nez v11, :cond_b

    new-instance v5, Ljava/util/LinkedHashMap;

    .line 26
    invoke-direct {v5}, Ljava/util/LinkedHashMap;-><init>()V

    .line 27
    invoke-interface {v2}, Ljava/util/Map;->keySet()Ljava/util/Set;

    move-result-object v6

    invoke-interface {v6}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    move-result-object v6

    :goto_2
    invoke-interface {v6}, Ljava/util/Iterator;->hasNext()Z

    move-result v7

    if-eqz v7, :cond_c

    invoke-interface {v6}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v7

    check-cast v7, Latk;

    new-instance v15, Ljava/util/ArrayList;

    .line 28
    invoke-direct {v15}, Ljava/util/ArrayList;-><init>()V

    new-instance v12, Ljava/util/LinkedHashMap;

    .line 29
    invoke-direct {v12}, Ljava/util/LinkedHashMap;-><init>()V

    .line 30
    invoke-interface {v2, v7}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v18

    invoke-static/range {v18 .. v18}, Lacyo;->c(Ljava/lang/Object;)V

    check-cast v18, Ljava/util/List;

    invoke-interface/range {v18 .. v18}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object v18

    :goto_3
    invoke-interface/range {v18 .. v18}, Ljava/util/Iterator;->hasNext()Z

    move-result v20

    if-eqz v20, :cond_a

    invoke-interface/range {v18 .. v18}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v20

    move-object/from16 v2, v20

    check-cast v2, Landroid/util/Size;

    move-object/from16 v20, v6

    .line 31
    invoke-interface {v7}, Latk;->b()I

    move-result v6

    move/from16 v21, v11

    .line 32
    invoke-interface {v7, v2}, Latk;->a(Landroid/util/Size;)I

    move-result v11

    move-object/from16 v22, v13

    .line 33
    invoke-interface {v7}, Latk;->k()Lata;

    move-result-object v13

    invoke-static {v13, v4}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 34
    sget-object v23, Latd;->a:Lata;

    move-object/from16 v23, v4

    .line 35
    invoke-virtual {v0, v6}, Lqr;->b(I)Late;

    move-result-object v4

    move-object/from16 v24, v14

    .line 36
    invoke-direct/range {p0 .. p1}, Lqr;->n(Lqp;)Lqq;

    move-result-object v14

    iget v14, v14, Lqq;->b:I

    .line 37
    invoke-static {v6, v2, v4, v14, v13}, Lauh;->B(ILandroid/util/Size;Late;ILata;)Latd;

    move-result-object v4

    iget-object v4, v4, Latd;->e:Latb;

    iget-object v13, v8, Lqp;->i:Landroid/util/Range;

    .line 38
    sget-object v14, Lasz;->a:Landroid/util/Range;

    invoke-static {v13, v14}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    move-result v25

    if-eqz v25, :cond_6

    const v6, 0x7fffffff

    goto :goto_4

    :cond_6
    const/4 v9, 0x0

    .line 39
    invoke-direct {v0, v6, v2, v9, v11}, Lqr;->m(ILandroid/util/Size;ZI)I

    move-result v6

    :goto_4
    if-eqz v19, :cond_7

    .line 40
    sget-object v9, Latb;->o:Latb;

    if-eq v4, v9, :cond_9

    .line 41
    invoke-static {v13, v14}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    move-result v9

    if-nez v9, :cond_7

    .line 42
    invoke-virtual {v13}, Landroid/util/Range;->getUpper()Ljava/lang/Comparable;

    move-result-object v9

    check-cast v9, Ljava/lang/Number;

    invoke-virtual {v9}, Ljava/lang/Number;->intValue()I

    move-result v9

    if-lt v6, v9, :cond_9

    .line 43
    :cond_7
    invoke-interface {v12, v4}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v9

    check-cast v9, Ljava/util/Set;

    if-nez v9, :cond_8

    new-instance v9, Ljava/util/LinkedHashSet;

    .line 44
    invoke-direct {v9}, Ljava/util/LinkedHashSet;-><init>()V

    .line 45
    invoke-interface {v12, v4, v9}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 46
    :cond_8
    invoke-static {v6}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v4

    invoke-interface {v9, v4}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    move-result v6

    if-nez v6, :cond_9

    .line 47
    invoke-interface {v15, v2}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 48
    invoke-interface {v9, v4}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    :cond_9
    move-object/from16 v6, v20

    move/from16 v11, v21

    move-object/from16 v13, v22

    move-object/from16 v4, v23

    move-object/from16 v14, v24

    goto/16 :goto_3

    .line 49
    :cond_a
    invoke-interface {v5, v7, v15}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    move-object/from16 v2, p3

    goto/16 :goto_2

    :cond_b
    move-object/from16 v5, p3

    :cond_c
    move/from16 v21, v11

    move-object/from16 v22, v13

    move-object/from16 v24, v14

    new-instance v2, Ljava/util/ArrayList;

    .line 50
    invoke-direct {v2}, Ljava/util/ArrayList;-><init>()V

    .line 51
    invoke-interface/range {p5 .. p5}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object v4

    :goto_5
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    move-result v6

    const-string v9, "cameraMetadata"

    if-eqz v6, :cond_15

    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v6

    check-cast v6, Ljava/lang/Number;

    invoke-virtual {v6}, Ljava/lang/Number;->intValue()I

    move-result v6

    .line 52
    invoke-interface {v3, v6}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v7

    invoke-interface {v5, v7}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v7

    invoke-static {v7}, Lacyo;->c(Ljava/lang/Object;)V

    check-cast v7, Ljava/util/List;

    .line 53
    invoke-interface {v3, v6}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v6

    check-cast v6, Latk;

    invoke-interface {v6}, Latk;->b()I

    move-result v6

    const-string v12, "sizeList"

    .line 54
    invoke-static {v7, v12}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    iget-object v12, v0, Lqr;->a:Lzk;

    iget-object v13, v0, Lqr;->D:Lagb;

    .line 55
    invoke-static {v12, v9}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    new-instance v9, Laxn;

    .line 56
    invoke-direct {v9, v12, v13}, Laxn;-><init>(Lzk;Lagb;)V

    .line 57
    sget-object v12, Lro;->a:Lya;

    const-class v12, Landroidx/camera/camera2/compat/quirk/Nexus4AndroidLTargetAspectRatioQuirk;

    invoke-static {v12}, Lro;->a(Ljava/lang/Class;)Lase;

    move-result-object v12

    .line 58
    check-cast v12, Landroidx/camera/camera2/compat/quirk/Nexus4AndroidLTargetAspectRatioQuirk;

    if-nez v12, :cond_d

    .line 59
    invoke-virtual {v9}, Laxn;->t()Lya;

    move-result-object v9

    const-class v12, Landroidx/camera/camera2/compat/quirk/AspectRatioLegacyApi21Quirk;

    invoke-virtual {v9, v12}, Lya;->k(Ljava/lang/Class;)Lase;

    move-result-object v9

    .line 60
    check-cast v9, Landroidx/camera/camera2/compat/quirk/AspectRatioLegacyApi21Quirk;

    if-eqz v9, :cond_e

    :cond_d
    const/16 v9, 0x100

    .line 61
    invoke-virtual {v0, v9}, Lqr;->b(I)Late;

    move-result-object v12

    .line 62
    invoke-virtual {v12, v9}, Late;->a(I)Landroid/util/Size;

    move-result-object v9

    if-eqz v9, :cond_e

    .line 63
    new-instance v11, Landroid/util/Rational;

    invoke-virtual {v9}, Landroid/util/Size;->getWidth()I

    move-result v12

    invoke-virtual {v9}, Landroid/util/Size;->getHeight()I

    move-result v9

    invoke-direct {v11, v12, v9}, Landroid/util/Rational;-><init>(II)V

    goto :goto_6

    :cond_e
    const/4 v11, 0x0

    :goto_6
    if-nez v11, :cond_f

    .line 64
    invoke-static {v7}, Lzws;->bf(Ljava/util/Collection;)Ljava/util/List;

    move-result-object v7

    goto :goto_9

    .line 65
    :cond_f
    new-instance v9, Ljava/util/ArrayList;

    .line 66
    invoke-direct {v9}, Ljava/util/ArrayList;-><init>()V

    new-instance v12, Ljava/util/ArrayList;

    .line 67
    invoke-direct {v12}, Ljava/util/ArrayList;-><init>()V

    .line 68
    invoke-interface {v7}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object v7

    :goto_7
    invoke-interface {v7}, Ljava/util/Iterator;->hasNext()Z

    move-result v13

    if-eqz v13, :cond_11

    invoke-interface {v7}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v13

    check-cast v13, Landroid/util/Size;

    .line 69
    invoke-static {v13, v11}, Latr;->a(Landroid/util/Size;Landroid/util/Rational;)Z

    move-result v14

    if-eqz v14, :cond_10

    .line 70
    invoke-interface {v9, v13}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    goto :goto_8

    .line 71
    :cond_10
    invoke-interface {v12, v13}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    :goto_8
    goto :goto_7

    :cond_11
    const/4 v13, 0x0

    .line 72
    invoke-interface {v12, v13, v9}, Ljava/util/List;->addAll(ILjava/util/Collection;)Z

    move-object v7, v12

    .line 73
    :goto_9
    iget-object v9, v0, Lqr;->C:Lsl;

    .line 74
    sget-object v11, Latd;->a:Lata;

    invoke-static {v6}, Lauh;->z(I)Latc;

    move-result-object v6

    iget-object v9, v9, Lsl;->a:Ljava/lang/Object;

    if-eqz v9, :cond_14

    .line 75
    invoke-interface {v7}, Ljava/util/List;->isEmpty()Z

    move-result v9

    if-nez v9, :cond_14

    .line 76
    invoke-static {v6}, Landroidx/camera/camera2/compat/quirk/ExtraCroppingQuirk;->a(Latc;)Landroid/util/Size;

    move-result-object v6

    if-eqz v6, :cond_14

    new-instance v9, Ljava/util/ArrayList;

    .line 77
    invoke-direct {v9}, Ljava/util/ArrayList;-><init>()V

    .line 78
    invoke-interface {v9, v6}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 79
    invoke-interface {v7}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object v7

    :goto_a
    invoke-interface {v7}, Ljava/util/Iterator;->hasNext()Z

    move-result v11

    if-eqz v11, :cond_13

    invoke-interface {v7}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v11

    check-cast v11, Landroid/util/Size;

    .line 80
    invoke-static {v11, v6}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    move-result v12

    if-nez v12, :cond_12

    .line 81
    invoke-interface {v9, v11}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    :cond_12
    goto :goto_a

    :cond_13
    move-object v7, v9

    .line 82
    :cond_14
    invoke-interface {v2, v7}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    goto/16 :goto_5

    .line 83
    :cond_15
    new-instance v5, Ljava/util/LinkedHashMap;

    .line 84
    invoke-direct {v5}, Ljava/util/LinkedHashMap;-><init>()V

    new-instance v6, Ljava/util/LinkedHashMap;

    .line 85
    invoke-direct {v6}, Ljava/util/LinkedHashMap;-><init>()V

    const/16 v12, 0xa

    if-eqz v21, :cond_19

    .line 86
    invoke-interface {v2}, Ljava/util/List;->isEmpty()Z

    move-result v4

    if-eqz v4, :cond_16

    sget-object v2, Lacuo;->a:Lacuo;

    move-object/from16 v27, v2

    goto/16 :goto_11

    .line 87
    :cond_16
    invoke-static {v2}, Lxx;->e(Ljava/util/List;)Ljava/util/List;

    move-result-object v4

    new-instance v7, Ljava/util/ArrayList;

    .line 88
    invoke-static {v4, v12}, Lzws;->aw(Ljava/lang/Iterable;I)I

    move-result v14

    invoke-direct {v7, v14}, Ljava/util/ArrayList;-><init>(I)V

    .line 89
    invoke-interface {v4}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    move-result-object v4

    :goto_b
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    move-result v14

    if-eqz v14, :cond_18

    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v14

    .line 90
    check-cast v14, Landroid/util/Size;

    .line 91
    invoke-interface {v2}, Ljava/util/List;->size()I

    move-result v15

    new-instance v11, Ljava/util/ArrayList;

    invoke-direct {v11, v15}, Ljava/util/ArrayList;-><init>(I)V

    const/4 v13, 0x0

    :goto_c
    if-ge v13, v15, :cond_17

    invoke-virtual {v11, v14}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    add-int/lit8 v13, v13, 0x1

    goto :goto_c

    .line 92
    :cond_17
    invoke-interface {v7, v11}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    goto :goto_b

    :cond_18
    move-object/from16 v23, v5

    move-object/from16 v27, v7

    goto/16 :goto_12

    .line 93
    :cond_19
    invoke-interface {v2}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object v4

    const/4 v7, 0x1

    :goto_d
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    move-result v11

    if-eqz v11, :cond_1a

    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v11

    check-cast v11, Ljava/util/List;

    .line 94
    invoke-interface {v11}, Ljava/util/List;->size()I

    move-result v11

    mul-int/2addr v7, v11

    goto :goto_d

    :cond_1a
    if-eqz v7, :cond_62

    new-instance v4, Ljava/util/ArrayList;

    .line 95
    invoke-direct {v4}, Ljava/util/ArrayList;-><init>()V

    const/4 v11, 0x0

    :goto_e
    if-ge v11, v7, :cond_1b

    new-instance v13, Ljava/util/ArrayList;

    .line 96
    invoke-direct {v13}, Ljava/util/ArrayList;-><init>()V

    .line 97
    invoke-interface {v4, v13}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    add-int/lit8 v11, v11, 0x1

    goto :goto_e

    :cond_1b
    const/4 v13, 0x0

    .line 98
    invoke-interface {v2, v13}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v11

    check-cast v11, Ljava/util/List;

    invoke-interface {v11}, Ljava/util/List;->size()I

    move-result v11

    div-int v11, v7, v11

    .line 99
    invoke-interface {v2}, Ljava/util/Collection;->size()I

    move-result v14

    move/from16 v17, v7

    move v15, v11

    move v11, v13

    :goto_f
    if-ge v11, v14, :cond_1e

    add-int/lit8 v13, v11, 0x1

    .line 100
    invoke-interface {v2, v11}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v23

    move-object/from16 v12, v23

    check-cast v12, Ljava/util/List;

    move-object/from16 v23, v5

    const/4 v5, 0x0

    :goto_10
    if-ge v5, v7, :cond_1c

    .line 101
    invoke-interface {v4, v5}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v26

    move-object/from16 v27, v4

    move-object/from16 v4, v26

    check-cast v4, Ljava/util/List;

    .line 102
    rem-int v26, v5, v17

    move/from16 v28, v5

    div-int v5, v26, v15

    invoke-interface {v12, v5}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v5

    invoke-interface {v4, v5}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    add-int/lit8 v5, v28, 0x1

    move-object/from16 v4, v27

    goto :goto_10

    :cond_1c
    move-object/from16 v27, v4

    .line 103
    invoke-interface {v2}, Ljava/util/List;->size()I

    move-result v4

    add-int/lit8 v4, v4, -0x1

    if-ge v11, v4, :cond_1d

    .line 104
    invoke-interface {v2, v13}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v4

    check-cast v4, Ljava/util/List;

    invoke-interface {v4}, Ljava/util/List;->size()I

    move-result v4

    div-int v4, v15, v4

    move/from16 v17, v15

    move v15, v4

    :cond_1d
    move v11, v13

    move-object/from16 v5, v23

    move-object/from16 v4, v27

    goto :goto_f

    :cond_1e
    move-object/from16 v27, v4

    :goto_11
    move-object/from16 v23, v5

    .line 105
    :goto_12
    sget-object v2, Lxy;->a:Laqw;

    .line 106
    invoke-static {v1, v3}, Lxy;->d(Ljava/util/List;Ljava/util/List;)Z

    move-result v2

    iget-boolean v4, v0, Lqr;->y:Z

    if-eqz v4, :cond_22

    if-nez v2, :cond_22

    .line 107
    invoke-interface/range {v27 .. v27}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object v11

    const/4 v2, 0x0

    :goto_13
    invoke-interface {v11}, Ljava/util/Iterator;->hasNext()Z

    move-result v4

    if-eqz v4, :cond_1f

    invoke-interface {v11}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v2

    check-cast v2, Ljava/util/List;

    const/4 v7, 0x2

    move-object/from16 v4, p5

    move-object/from16 v5, v23

    const/16 v17, 0x0

    .line 108
    invoke-direct/range {v0 .. v7}, Lqr;->u(Ljava/util/List;Ljava/util/List;Ljava/util/List;Ljava/util/List;Ljava/util/Map;Ljava/util/Map;I)Ljava/util/List;

    move-result-object v2

    move-object v12, v5

    move-object v13, v6

    .line 109
    invoke-direct {v0, v8, v2, v12, v13}, Lqr;->o(Lqp;Ljava/util/List;Ljava/util/Map;Ljava/util/Map;)Ljava/util/List;

    move-result-object v2

    if-nez v2, :cond_20

    .line 110
    invoke-interface {v12}, Ljava/util/Map;->clear()V

    .line 111
    invoke-interface {v13}, Ljava/util/Map;->clear()V

    move-object/from16 v1, p2

    move-object/from16 v3, p4

    move-object/from16 v23, v12

    move-object v6, v13

    goto :goto_13

    :cond_1f
    move-object v13, v6

    move-object/from16 v12, v23

    const/16 v17, 0x0

    :cond_20
    const/4 v1, 0x3

    .line 112
    invoke-static {v10, v1}, Lamq;->f(Ljava/lang/String;I)Z

    move-result v3

    if-eqz v3, :cond_21

    .line 113
    invoke-static {v2}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    :cond_21
    move-object v11, v2

    goto :goto_14

    :cond_22
    move-object v13, v6

    move-object/from16 v12, v23

    const/16 v17, 0x0

    const/4 v11, 0x0

    .line 114
    :goto_14
    invoke-interface/range {p2 .. p2}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object v6

    const v1, 0x7fffffff

    :goto_15
    invoke-interface {v6}, Ljava/util/Iterator;->hasNext()Z

    move-result v2

    if-eqz v2, :cond_23

    invoke-interface {v6}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v2

    check-cast v2, Lapi;

    iget v3, v2, Lapi;->b:I

    move v4, v3

    iget-object v3, v2, Lapi;->c:Landroid/util/Size;

    iget v5, v2, Lapi;->j:I

    move v2, v4

    move/from16 v4, v21

    .line 115
    invoke-direct/range {v0 .. v5}, Lqr;->l(IILandroid/util/Size;ZI)I

    move-result v1

    move-object/from16 v0, p0

    goto :goto_15

    :cond_23
    move v14, v1

    new-instance v0, Ljava/util/LinkedHashSet;

    .line 116
    invoke-direct {v0}, Ljava/util/LinkedHashSet;-><init>()V

    .line 117
    invoke-direct/range {p0 .. p1}, Lqr;->n(Lqp;)Lqq;

    move-result-object v0

    iget v7, v0, Lqq;->b:I

    .line 118
    invoke-interface/range {v27 .. v27}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object v15

    move/from16 v20, v17

    move/from16 v23, v20

    const v0, 0x7fffffff

    const v1, 0x7fffffff

    const/16 v26, 0x0

    const/16 v27, 0x0

    :goto_16
    invoke-interface {v15}, Ljava/util/Iterator;->hasNext()Z

    move-result v2

    const-string v3, "CONTROL_AE_AVAILABLE_TARGET_FPS_RANGES"

    const-string v4, "Required value was null."

    if-eqz v2, :cond_39

    invoke-interface {v15}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v2

    check-cast v2, Ljava/util/List;

    new-instance v5, Ljava/util/LinkedHashMap;

    .line 119
    invoke-direct {v5}, Ljava/util/LinkedHashMap;-><init>()V

    new-instance v6, Ljava/util/LinkedHashMap;

    .line 120
    invoke-direct {v6}, Ljava/util/LinkedHashMap;-><init>()V

    move-object/from16 v31, v11

    move-object/from16 v30, v12

    move-object/from16 v29, v13

    move-object/from16 v28, v15

    move v15, v0

    move v13, v1

    move-object v12, v3

    move-object v11, v4

    move-object/from16 v0, p0

    move-object/from16 v1, p2

    move-object/from16 v3, p4

    move-object/from16 v4, p5

    .line 121
    invoke-direct/range {v0 .. v7}, Lqr;->u(Ljava/util/List;Ljava/util/List;Ljava/util/List;Ljava/util/List;Ljava/util/Map;Ljava/util/Map;I)Ljava/util/List;

    move-result-object v32

    move-object v0, v4

    move/from16 v33, v7

    move-object v7, v1

    move-object v1, v6

    move-object v6, v3

    .line 122
    invoke-interface {v2}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    move-result-object v34

    move-object v4, v1

    move v1, v14

    move/from16 v3, v17

    :goto_17
    invoke-interface/range {v34 .. v34}, Ljava/util/Iterator;->hasNext()Z

    move-result v35

    if-eqz v35, :cond_24

    add-int/lit8 v35, v3, 0x1

    invoke-interface/range {v34 .. v34}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v36

    move/from16 v37, v1

    move-object/from16 v1, v36

    check-cast v1, Landroid/util/Size;

    .line 123
    invoke-interface {v0, v3}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v3

    check-cast v3, Ljava/lang/Number;

    invoke-virtual {v3}, Ljava/lang/Number;->intValue()I

    move-result v3

    invoke-interface {v6, v3}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v3

    check-cast v3, Latk;

    move-object/from16 v36, v2

    .line 124
    invoke-interface {v3}, Latk;->b()I

    move-result v2

    .line 125
    invoke-interface {v3, v1}, Latk;->a(Landroid/util/Size;)I

    move-result v3

    move v0, v3

    move-object v3, v1

    move/from16 v1, v37

    move/from16 v37, v13

    move-object v13, v4

    move/from16 v4, v21

    move-object/from16 v21, v9

    move-object/from16 v9, v36

    move-object/from16 v36, v10

    move-object v10, v5

    move v5, v0

    move-object/from16 v0, p0

    .line 126
    invoke-direct/range {v0 .. v5}, Lqr;->l(IILandroid/util/Size;ZI)I

    move-result v1

    move-object/from16 v0, p5

    move-object v2, v9

    move-object v5, v10

    move-object/from16 v9, v21

    move/from16 v3, v35

    move-object/from16 v10, v36

    move/from16 v21, v4

    move-object v4, v13

    move/from16 v13, v37

    goto :goto_17

    :cond_24
    move-object/from16 v0, p0

    move-object/from16 v36, v10

    move/from16 v37, v13

    move-object v13, v4

    move-object v10, v5

    move/from16 v4, v21

    move-object/from16 v21, v9

    move-object v9, v2

    new-instance v2, Ljava/util/ArrayList;

    const/16 v3, 0xa

    .line 127
    invoke-static {v7, v3}, Lzws;->aw(Ljava/lang/Iterable;I)I

    move-result v5

    invoke-direct {v2, v5}, Ljava/util/ArrayList;-><init>(I)V

    .line 128
    invoke-interface {v7}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    move-result-object v5

    :goto_18
    invoke-interface {v5}, Ljava/util/Iterator;->hasNext()Z

    move-result v25

    if-eqz v25, :cond_25

    invoke-interface {v5}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v25

    .line 129
    move-object/from16 v3, v25

    check-cast v3, Lapi;

    iget-object v3, v3, Lapi;->c:Landroid/util/Size;

    invoke-interface {v2, v3}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    goto :goto_18

    .line 130
    :cond_25
    invoke-static {v2, v9}, Lzws;->aW(Ljava/util/Collection;Ljava/lang/Iterable;)Ljava/util/List;

    move-result-object v2

    if-eqz v4, :cond_26

    iget-object v3, v0, Lqr;->e:Lxx;

    .line 131
    invoke-virtual {v3, v2}, Lxx;->d(Ljava/util/List;)[Landroid/util/Range;

    move-result-object v2

    goto :goto_19

    .line 132
    :cond_26
    iget-object v2, v0, Lqr;->a:Lzk;

    .line 133
    sget-object v3, Landroid/hardware/camera2/CameraCharacteristics;->CONTROL_AE_AVAILABLE_TARGET_FPS_RANGES:Landroid/hardware/camera2/CameraCharacteristics$Key;

    invoke-static {v3, v12}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    invoke-interface {v2, v3}, Lzk;->ds(Landroid/hardware/camera2/CameraCharacteristics$Key;)Ljava/lang/Object;

    move-result-object v2

    check-cast v2, [Landroid/util/Range;

    :goto_19
    if-eqz v2, :cond_28

    .line 134
    new-instance v3, Ljava/util/ArrayList;

    .line 135
    invoke-direct {v3}, Ljava/util/ArrayList;-><init>()V

    move/from16 v5, v17

    :goto_1a
    array-length v0, v2

    if-ge v5, v0, :cond_29

    .line 136
    aget-object v0, v2, v5

    .line 137
    invoke-virtual {v0}, Landroid/util/Range;->getUpper()Ljava/lang/Comparable;

    move-result-object v25

    check-cast v25, Ljava/lang/Number;

    move-object/from16 v35, v2

    invoke-virtual/range {v25 .. v25}, Ljava/lang/Number;->intValue()I

    move-result v2

    if-gt v2, v1, :cond_27

    .line 138
    invoke-interface {v3, v0}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    :cond_27
    add-int/lit8 v5, v5, 0x1

    move-object/from16 v2, v35

    goto :goto_1a

    .line 139
    :cond_28
    sget-object v3, Lacuo;->a:Lacuo;

    .line 140
    :cond_29
    iget-object v0, v8, Lqp;->i:Landroid/util/Range;

    .line 141
    sget-object v2, Lasz;->a:Landroid/util/Range;

    invoke-static {v0, v2}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    move-result v2

    if-nez v2, :cond_2b

    .line 142
    iget-boolean v2, v8, Lqp;->j:Z

    if-eqz v2, :cond_2a

    .line 143
    invoke-interface {v3, v0}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    move-result v5

    move v0, v4

    move/from16 v25, v5

    goto :goto_1b

    .line 144
    :cond_2a
    invoke-virtual {v0}, Landroid/util/Range;->getUpper()Ljava/lang/Comparable;

    move-result-object v0

    check-cast v0, Ljava/lang/Number;

    invoke-virtual {v0}, Ljava/lang/Number;->intValue()I

    move-result v0

    if-le v14, v1, :cond_2b

    if-le v0, v1, :cond_2b

    move v0, v4

    move/from16 v25, v17

    goto :goto_1b

    :cond_2b
    move v0, v4

    const/16 v25, 0x1

    .line 145
    :goto_1b
    new-instance v4, Ljava/util/LinkedHashMap;

    .line 146
    invoke-direct {v4}, Ljava/util/LinkedHashMap;-><init>()V

    .line 147
    invoke-interface/range {v32 .. v32}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    move-result-object v2

    move/from16 v5, v17

    :goto_1c
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    move-result v3

    if-eqz v3, :cond_2f

    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v3

    add-int/lit8 v35, v5, 0x1

    if-gez v5, :cond_2c

    invoke-static {}, Lzws;->as()V

    :cond_2c
    check-cast v3, Latd;

    .line 148
    invoke-static {v5}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v5

    invoke-interface {v10, v5}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v38

    move/from16 v39, v0

    move-object/from16 v0, v38

    check-cast v0, Lapi;

    if-eqz v0, :cond_2d

    iget-object v0, v0, Lapi;->d:Lalf;

    goto :goto_1d

    .line 149
    :cond_2d
    invoke-interface {v13, v5}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v0

    move-object/from16 v5, p6

    invoke-interface {v5, v0}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v0

    if-eqz v0, :cond_2e

    check-cast v0, Lalf;

    .line 150
    :goto_1d
    invoke-interface {v4, v3, v0}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    move/from16 v5, v35

    move/from16 v0, v39

    goto :goto_1c

    .line 151
    :cond_2e
    new-instance v0, Ljava/lang/IllegalArgumentException;

    invoke-direct {v0, v11}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    throw v0

    :cond_2f
    move-object/from16 v5, p6

    move/from16 v39, v0

    new-instance v0, Lqn;

    move-object v2, v8

    move/from16 v34, v14

    move-object/from16 v3, v32

    move v14, v1

    move-object v8, v5

    move-object v5, v6

    move-object/from16 v32, v9

    move/from16 v9, v39

    move-object/from16 v1, p0

    move-object/from16 v6, p5

    invoke-direct/range {v0 .. v6}, Lqn;-><init>(Lqr;Lqp;Ljava/util/List;Ljava/util/Map;Ljava/util/List;Ljava/util/List;)V

    move-object v4, v5

    move-object v5, v0

    move-object v0, v1

    move-object v1, v3

    move-object v3, v4

    move-object v4, v6

    const/4 v6, 0x3

    .line 152
    invoke-static {v6, v5}, Lacsp;->Q(ILacxh;)Lacth;

    move-result-object v5

    if-nez v20, :cond_33

    .line 153
    invoke-interface {v5}, Lacth;->a()Ljava/lang/Object;

    move-result-object v5

    check-cast v5, Ljava/lang/Boolean;

    invoke-virtual {v5}, Ljava/lang/Boolean;->booleanValue()Z

    move-result v5

    if-eqz v5, :cond_33

    const v5, 0x7fffffff

    if-eq v15, v5, :cond_30

    if-ge v15, v14, :cond_31

    :cond_30
    move v15, v14

    move-object/from16 v26, v32

    :cond_31
    if-eqz v25, :cond_33

    move v15, v14

    if-eqz v23, :cond_32

    move-object/from16 v6, v27

    move-object/from16 v5, v32

    move/from16 v1, v37

    goto/16 :goto_21

    :cond_32
    move/from16 v5, v17

    move-object/from16 v26, v32

    const/16 v20, 0x1

    goto :goto_1e

    :cond_33
    move/from16 v5, v23

    :goto_1e
    if-eqz v31, :cond_37

    if-nez v5, :cond_37

    .line 154
    invoke-direct {v0, v2, v1, v10, v13}, Lqr;->o(Lqp;Ljava/util/List;Ljava/util/Map;Ljava/util/Map;)Ljava/util/List;

    move-result-object v1

    if-eqz v1, :cond_37

    move/from16 v13, v37

    const v5, 0x7fffffff

    if-eq v13, v5, :cond_34

    if-ge v13, v14, :cond_35

    :cond_34
    move v1, v14

    move-object/from16 v27, v32

    goto :goto_1f

    :cond_35
    move v1, v13

    :goto_1f
    if-eqz v25, :cond_38

    move v1, v14

    if-eqz v20, :cond_36

    move-object/from16 v5, v26

    move-object/from16 v6, v32

    goto :goto_21

    :cond_36
    move-object/from16 v27, v32

    const/16 v23, 0x1

    goto :goto_20

    :cond_37
    move/from16 v13, v37

    move v1, v13

    :cond_38
    :goto_20
    move-object/from16 v0, v21

    move/from16 v21, v9

    move-object v9, v0

    move-object v8, v2

    move v0, v15

    move-object/from16 v15, v28

    move-object/from16 v13, v29

    move-object/from16 v12, v30

    move-object/from16 v11, v31

    move/from16 v7, v33

    move/from16 v14, v34

    move-object/from16 v10, v36

    goto/16 :goto_16

    :cond_39
    move/from16 v2, v21

    move-object/from16 v21, v9

    move v9, v2

    move-object/from16 v7, p2

    move v15, v0

    move-object v2, v8

    move-object/from16 v36, v10

    move-object/from16 v31, v11

    move-object/from16 v30, v12

    move-object/from16 v29, v13

    move-object/from16 v0, p0

    move-object/from16 v8, p6

    move-object v12, v3

    move-object v11, v4

    move-object/from16 v3, p4

    move-object/from16 v4, p5

    move-object/from16 v5, v26

    move-object/from16 v6, v27

    :goto_21
    if-eqz v5, :cond_3a

    if-eqz v19, :cond_3b

    .line 155
    iget-object v10, v2, Lqp;->i:Landroid/util/Range;

    .line 156
    sget-object v13, Lasz;->a:Landroid/util/Range;

    invoke-static {v10, v13}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    move-result v13

    if-nez v13, :cond_3b

    const v13, 0x7fffffff

    if-eq v15, v13, :cond_3a

    .line 157
    invoke-virtual {v10}, Landroid/util/Range;->getUpper()Ljava/lang/Comparable;

    move-result-object v10

    check-cast v10, Ljava/lang/Number;

    invoke-virtual {v10}, Ljava/lang/Number;->intValue()I

    move-result v10

    if-ge v15, v10, :cond_3b

    :cond_3a
    const/4 v10, 0x0

    goto :goto_22

    :cond_3b
    new-instance v10, Lqo;

    invoke-direct {v10, v5, v6, v15, v1}, Lqo;-><init>(Ljava/util/List;Ljava/util/List;II)V

    :goto_22
    if-eqz v10, :cond_61

    move-object/from16 v1, v36

    const/4 v6, 0x3

    .line 158
    invoke-static {v1, v6}, Lamq;->f(Ljava/lang/String;I)Z

    move-result v1

    if-eqz v1, :cond_3c

    .line 159
    invoke-static {v10}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    :cond_3c
    new-instance v1, Ljava/util/LinkedHashMap;

    .line 160
    invoke-direct {v1}, Ljava/util/LinkedHashMap;-><init>()V

    iget-object v5, v2, Lqp;->i:Landroid/util/Range;

    .line 161
    sget-object v6, Lasz;->a:Landroid/util/Range;

    .line 162
    invoke-static {v5, v6}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    move-result v13

    if-nez v13, :cond_3f

    if-eqz v9, :cond_3d

    iget-object v12, v0, Lqr;->e:Lxx;

    iget-object v13, v10, Lqo;->a:Ljava/util/List;

    .line 163
    invoke-virtual {v12, v13}, Lxx;->d(Ljava/util/List;)[Landroid/util/Range;

    move-result-object v12

    goto :goto_23

    .line 164
    :cond_3d
    iget-object v13, v0, Lqr;->a:Lzk;

    .line 165
    sget-object v14, Landroid/hardware/camera2/CameraCharacteristics;->CONTROL_AE_AVAILABLE_TARGET_FPS_RANGES:Landroid/hardware/camera2/CameraCharacteristics$Key;

    invoke-static {v14, v12}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    invoke-interface {v13, v14}, Lzk;->ds(Landroid/hardware/camera2/CameraCharacteristics$Key;)Ljava/lang/Object;

    move-result-object v12

    check-cast v12, [Landroid/util/Range;

    .line 166
    :goto_23
    iget v13, v10, Lqo;->c:I

    .line 167
    invoke-static {v5, v13, v12}, Lqr;->t(Landroid/util/Range;I[Landroid/util/Range;)Landroid/util/Range;

    move-result-object v14

    if-nez v19, :cond_3e

    iget-boolean v15, v2, Lqp;->j:Z

    if-eqz v15, :cond_41

    .line 168
    :cond_3e
    invoke-static {v14, v5}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    move-result v15

    if-nez v15, :cond_41

    .line 169
    invoke-static {v12}, Ljava/util/Arrays;->toString([Ljava/lang/Object;)Ljava/lang/String;

    move-result-object v0

    const-string v1, "toString(...)"

    invoke-static {v0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    new-instance v1, Ljava/lang/StringBuilder;

    const-string v2, "Target FPS range "

    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v1, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    const-string v2, " is not supported. Max FPS supported by the calculated best combination: "

    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v1, v13}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    const-string v2, ". Calculated best FPS range for device: "

    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v1, v14}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    const-string v2, ". Device supported FPS ranges: "

    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const/16 v0, 0x2e

    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v0

    new-instance v1, Ljava/lang/IllegalArgumentException;

    .line 170
    invoke-direct {v1, v0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    throw v1

    :cond_3f
    if-eqz v9, :cond_40

    .line 171
    iget-object v5, v0, Lqr;->e:Lxx;

    iget-object v12, v10, Lqo;->a:Ljava/util/List;

    iget v13, v10, Lqo;->c:I

    .line 172
    invoke-virtual {v5, v12}, Lxx;->d(Ljava/util/List;)[Landroid/util/Range;

    move-result-object v5

    sget-object v12, Lxx;->a:Landroid/util/Range;

    .line 173
    invoke-static {v12, v13, v5}, Lqr;->t(Landroid/util/Range;I[Landroid/util/Range;)Landroid/util/Range;

    move-result-object v14

    goto :goto_24

    :cond_40
    move-object v14, v6

    .line 174
    :cond_41
    :goto_24
    invoke-interface {v3}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    move-result-object v3

    move/from16 v5, v17

    :goto_25
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    move-result v12

    if-eqz v12, :cond_48

    add-int/lit8 v12, v5, 0x1

    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v13

    check-cast v13, Latk;

    iget-object v15, v10, Lqo;->a:Ljava/util/List;

    .line 175
    invoke-static {v5}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v5

    invoke-interface {v4, v5}, Ljava/util/List;->indexOf(Ljava/lang/Object;)I

    move-result v5

    invoke-interface {v15, v5}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v5

    .line 176
    check-cast v5, Landroid/util/Size;

    .line 177
    invoke-static {v5}, Lasz;->a(Landroid/util/Size;)Laaqb;

    move-result-object v5

    .line 178
    invoke-virtual {v5, v9}, Laaqb;->f(I)V

    .line 179
    invoke-interface {v8, v13}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v15

    if-eqz v15, :cond_47

    check-cast v15, Lalf;

    iput-object v15, v5, Laaqb;->f:Ljava/lang/Object;

    const-string v15, "useCaseConfig"

    .line 180
    invoke-static {v13, v15}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 181
    invoke-static {}, Larz;->a()Larz;

    move-result-object v15

    move-object/from16 p3, v3

    .line 182
    sget-object v3, Lsy;->f:Laqw;

    invoke-interface {v13, v3}, Latk;->v(Laqw;)Z

    move-result v16

    if-eqz v16, :cond_42

    .line 183
    invoke-interface {v13, v3}, Latk;->m(Laqw;)Ljava/lang/Object;

    move-result-object v4

    .line 184
    invoke-virtual {v15, v3, v4}, Larz;->c(Laqw;Ljava/lang/Object;)V

    :cond_42
    sget-object v3, Latk;->y:Laqw;

    .line 185
    invoke-interface {v13, v3}, Latk;->v(Laqw;)Z

    move-result v4

    if-eqz v4, :cond_43

    .line 186
    invoke-interface {v13, v3}, Latk;->m(Laqw;)Ljava/lang/Object;

    move-result-object v4

    .line 187
    invoke-virtual {v15, v3, v4}, Larz;->c(Laqw;Ljava/lang/Object;)V

    .line 188
    :cond_43
    sget-object v3, Larn;->a:Laqw;

    invoke-interface {v13, v3}, Latk;->v(Laqw;)Z

    move-result v4

    if-eqz v4, :cond_44

    .line 189
    invoke-interface {v13, v3}, Latk;->m(Laqw;)Ljava/lang/Object;

    move-result-object v4

    .line 190
    invoke-virtual {v15, v3, v4}, Larz;->c(Laqw;Ljava/lang/Object;)V

    :cond_44
    sget-object v3, Latk;->l:Laqw;

    .line 191
    invoke-interface {v13, v3}, Latk;->v(Laqw;)Z

    move-result v4

    if-eqz v4, :cond_45

    .line 192
    invoke-interface {v13, v3}, Latk;->m(Laqw;)Ljava/lang/Object;

    move-result-object v4

    .line 193
    invoke-virtual {v15, v3, v4}, Larz;->c(Laqw;Ljava/lang/Object;)V

    :cond_45
    new-instance v3, Lsy;

    .line 194
    invoke-direct {v3, v15}, Lsy;-><init>(Laqz;)V

    iput-object v3, v5, Laaqb;->c:Ljava/lang/Object;

    iget-boolean v3, v2, Lqp;->c:Z

    .line 195
    invoke-virtual {v5, v3}, Laaqb;->g(Z)V

    .line 196
    invoke-static {v14, v6}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    move-result v3

    if-nez v3, :cond_46

    .line 197
    invoke-virtual {v5, v14}, Laaqb;->c(Landroid/util/Range;)V

    .line 198
    :cond_46
    invoke-virtual {v5}, Laaqb;->b()Lasz;

    move-result-object v3

    invoke-interface {v1, v13, v3}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    move-object/from16 v3, p3

    move-object/from16 v4, p5

    move v5, v12

    goto/16 :goto_25

    .line 199
    :cond_47
    new-instance v0, Ljava/lang/IllegalStateException;

    invoke-direct {v0, v11}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    throw v0

    .line 200
    :cond_48
    new-instance v2, Ljava/util/LinkedHashMap;

    .line 201
    invoke-direct {v2}, Ljava/util/LinkedHashMap;-><init>()V

    if-eqz v31, :cond_60

    iget v3, v10, Lqo;->c:I

    iget v4, v10, Lqo;->d:I

    if-ne v3, v4, :cond_60

    iget-object v3, v10, Lqo;->a:Ljava/util/List;

    iget-object v4, v10, Lqo;->b:Ljava/util/List;

    .line 202
    invoke-interface {v3}, Ljava/util/List;->size()I

    move-result v5

    .line 203
    invoke-static {v4}, Lacyo;->c(Ljava/lang/Object;)V

    invoke-interface {v4}, Ljava/util/List;->size()I

    move-result v6

    if-ne v5, v6, :cond_60

    .line 204
    invoke-static {v3, v4}, Lzws;->bg(Ljava/lang/Iterable;Ljava/lang/Iterable;)Ljava/util/List;

    move-result-object v3

    .line 205
    invoke-interface {v3}, Ljava/util/Collection;->isEmpty()Z

    move-result v4

    if-nez v4, :cond_49

    .line 206
    invoke-interface {v3}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    move-result-object v3

    :goto_26
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    move-result v4

    if-eqz v4, :cond_49

    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v4

    check-cast v4, Lactk;

    iget-object v5, v4, Lactk;->a:Ljava/lang/Object;

    iget-object v4, v4, Lactk;->b:Ljava/lang/Object;

    .line 207
    invoke-static {v5, v4}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    move-result v4

    if-eqz v4, :cond_60

    goto :goto_26

    .line 208
    :cond_49
    iget-object v0, v0, Lqr;->a:Lzk;

    move-object/from16 v3, v21

    .line 209
    invoke-static {v0, v3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    sget v3, Landroid/os/Build$VERSION;->SDK_INT:I

    const/16 v4, 0x21

    if-lt v3, v4, :cond_5b

    .line 210
    new-instance v3, Ljava/util/ArrayList;

    .line 211
    invoke-interface {v1}, Ljava/util/Map;->keySet()Ljava/util/Set;

    move-result-object v4

    invoke-direct {v3, v4}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

    .line 212
    invoke-interface {v7}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object v4

    :goto_27
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    move-result v5

    if-eqz v5, :cond_4b

    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v5

    check-cast v5, Lapi;

    iget-object v5, v5, Lapi;->f:Laqz;

    if-eqz v5, :cond_4a

    goto :goto_27

    :cond_4a
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 213
    invoke-direct {v0, v11}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    throw v0

    .line 214
    :cond_4b
    invoke-interface {v3}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object v4

    :goto_28
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    move-result v5

    if-eqz v5, :cond_4d

    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v5

    check-cast v5, Latk;

    .line 215
    invoke-interface {v1, v5}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v5

    if-eqz v5, :cond_4c

    check-cast v5, Lasz;

    iget-object v5, v5, Lasz;->g:Laqz;

    if-eqz v5, :cond_4c

    goto :goto_28

    :cond_4c
    new-instance v0, Ljava/lang/IllegalStateException;

    invoke-direct {v0, v11}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    throw v0

    .line 216
    :cond_4d
    invoke-static {}, Lan$$ExternalSyntheticApiModelOutline0;->m$1()Landroid/hardware/camera2/CameraCharacteristics$Key;

    move-result-object v4

    const-string v5, "SCALER_AVAILABLE_STREAM_USE_CASES"

    invoke-static {v4, v5}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    invoke-interface {v0, v4}, Lzk;->ds(Landroid/hardware/camera2/CameraCharacteristics$Key;)Ljava/lang/Object;

    move-result-object v0

    .line 217
    check-cast v0, [J

    if-eqz v0, :cond_5b

    array-length v4, v0

    if-eqz v4, :cond_5b

    new-instance v5, Ljava/util/HashSet;

    .line 218
    invoke-direct {v5}, Ljava/util/HashSet;-><init>()V

    move/from16 v6, v17

    :goto_29
    if-ge v6, v4, :cond_4e

    .line 219
    aget-wide v8, v0, v6

    .line 220
    invoke-static {v8, v9}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    move-result-object v8

    invoke-interface {v5, v8}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    add-int/lit8 v6, v6, 0x1

    goto :goto_29

    :cond_4e
    new-instance v0, Ljava/util/LinkedHashSet;

    .line 221
    invoke-direct {v0}, Ljava/util/LinkedHashSet;-><init>()V

    .line 222
    invoke-interface {v7}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object v4

    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    move-result v6

    const-wide/16 v8, 0x0

    if-eqz v6, :cond_51

    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v4

    check-cast v4, Lapi;

    iget-object v4, v4, Lapi;->f:Laqz;

    .line 223
    invoke-static {v4}, Lacyo;->c(Ljava/lang/Object;)V

    .line 224
    sget-object v6, Lsy;->f:Laqw;

    .line 225
    invoke-interface {v4, v6}, Laqz;->v(Laqw;)Z

    move-result v10

    if-eqz v10, :cond_4f

    .line 226
    invoke-static {v4}, Lacyo;->c(Ljava/lang/Object;)V

    invoke-interface {v4, v6}, Laqz;->m(Laqw;)Ljava/lang/Object;

    move-result-object v4

    invoke-static {v4}, Lacyo;->c(Ljava/lang/Object;)V

    check-cast v4, Ljava/lang/Number;

    .line 227
    invoke-virtual {v4}, Ljava/lang/Number;->longValue()J

    move-result-wide v10

    cmp-long v4, v10, v8

    if-nez v4, :cond_50

    :cond_4f
    move/from16 v6, v17

    const/4 v4, 0x1

    goto :goto_2a

    :cond_50
    move/from16 v4, v17

    const/4 v6, 0x1

    goto :goto_2a

    :cond_51
    move/from16 v4, v17

    move v6, v4

    .line 228
    :goto_2a
    invoke-interface {v3}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object v10

    :goto_2b
    invoke-interface {v10}, Ljava/util/Iterator;->hasNext()Z

    move-result v11

    if-eqz v11, :cond_56

    invoke-interface {v10}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v11

    check-cast v11, Latk;

    .line 229
    sget-object v12, Lsy;->f:Laqw;

    invoke-interface {v11, v12}, Latk;->v(Laqw;)Z

    move-result v13

    if-nez v13, :cond_52

    if-eqz v6, :cond_53

    .line 230
    invoke-static {}, Lxy;->c()V

    goto :goto_2c

    .line 231
    :cond_52
    invoke-interface {v11, v12}, Latk;->m(Laqw;)Ljava/lang/Object;

    move-result-object v11

    invoke-static {v11}, Lacyo;->c(Ljava/lang/Object;)V

    check-cast v11, Ljava/lang/Number;

    .line 232
    invoke-virtual {v11}, Ljava/lang/Number;->longValue()J

    move-result-wide v11

    cmp-long v13, v11, v8

    if-nez v13, :cond_54

    if-eqz v6, :cond_53

    .line 233
    invoke-static {}, Lxy;->c()V

    :cond_53
    :goto_2c
    const/4 v4, 0x1

    goto :goto_2d

    :cond_54
    if-eqz v4, :cond_55

    .line 234
    invoke-static {}, Lxy;->c()V

    .line 235
    :cond_55
    invoke-static {v11, v12}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    move-result-object v6

    invoke-interface {v0, v6}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    const/4 v6, 0x1

    :goto_2d
    goto :goto_2b

    :cond_56
    if-nez v4, :cond_5b

    .line 236
    invoke-interface {v0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    move-result-object v0

    :goto_2e
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    move-result v4

    if-eqz v4, :cond_57

    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v4

    check-cast v4, Ljava/lang/Number;

    invoke-virtual {v4}, Ljava/lang/Number;->longValue()J

    move-result-wide v8

    .line 237
    invoke-static {v8, v9}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    move-result-object v4

    invoke-interface {v5, v4}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    move-result v4

    if-eqz v4, :cond_5b

    goto :goto_2e

    .line 238
    :cond_57
    invoke-interface {v7}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object v0

    :goto_2f
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    move-result v4

    if-eqz v4, :cond_59

    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v4

    check-cast v4, Lapi;

    iget-object v5, v4, Lapi;->f:Laqz;

    .line 239
    invoke-static {v5}, Lacyo;->c(Ljava/lang/Object;)V

    .line 240
    sget-object v6, Lsy;->f:Laqw;

    .line 241
    invoke-interface {v5, v6}, Laqz;->m(Laqw;)Ljava/lang/Object;

    move-result-object v6

    check-cast v6, Ljava/lang/Long;

    .line 242
    invoke-static {v5, v6}, Lxy;->a(Laqz;Ljava/lang/Long;)Laqz;

    move-result-object v5

    if-eqz v5, :cond_58

    .line 243
    invoke-virtual {v4, v5}, Lapi;->a(Laqz;)Lasz;

    move-result-object v5

    invoke-interface {v2, v4, v5}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    :cond_58
    goto :goto_2f

    .line 244
    :cond_59
    invoke-interface {v3}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object v0

    :goto_30
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    move-result v3

    if-eqz v3, :cond_60

    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v3

    check-cast v3, Latk;

    .line 245
    invoke-interface {v1, v3}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v4

    check-cast v4, Lasz;

    .line 246
    invoke-static {v4}, Lacyo;->c(Ljava/lang/Object;)V

    iget-object v5, v4, Lasz;->g:Laqz;

    .line 247
    invoke-static {v5}, Lacyo;->c(Ljava/lang/Object;)V

    .line 248
    sget-object v6, Lsy;->f:Laqw;

    .line 249
    invoke-static {v5, v6}, Lauh;->D(Lask;Laqw;)Ljava/lang/Object;

    move-result-object v6

    .line 250
    check-cast v6, Ljava/lang/Long;

    .line 251
    invoke-static {v5, v6}, Lxy;->a(Laqz;Ljava/lang/Long;)Laqz;

    move-result-object v5

    if-eqz v5, :cond_5a

    new-instance v6, Laaqb;

    .line 252
    invoke-direct {v6, v4}, Laaqb;-><init>(Lasz;)V

    iput-object v5, v6, Laaqb;->c:Ljava/lang/Object;

    .line 253
    invoke-virtual {v6}, Laaqb;->b()Lasz;

    move-result-object v4

    invoke-interface {v1, v3, v4}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    :cond_5a
    goto :goto_30

    .line 254
    :cond_5b
    invoke-interface/range {v31 .. v31}, Ljava/util/Collection;->size()I

    move-result v0

    move/from16 v5, v17

    :goto_31
    if-ge v5, v0, :cond_60

    move-object/from16 v3, v31

    .line 255
    invoke-interface {v3, v5}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v4

    check-cast v4, Latd;

    iget-object v4, v4, Latd;->f:Lata;

    iget-wide v6, v4, Lata;->h:J

    .line 256
    invoke-static {v5}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v4

    move-object/from16 v12, v30

    invoke-interface {v12, v4}, Ljava/util/Map;->containsKey(Ljava/lang/Object;)Z

    move-result v8

    if-eqz v8, :cond_5d

    .line 257
    invoke-interface {v12, v4}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v4

    check-cast v4, Lapi;

    .line 258
    invoke-static {v4}, Lacyo;->c(Ljava/lang/Object;)V

    iget-object v8, v4, Lapi;->f:Laqz;

    .line 259
    invoke-static {v8}, Lacyo;->c(Ljava/lang/Object;)V

    .line 260
    invoke-static {v6, v7}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    move-result-object v6

    .line 261
    invoke-static {v8, v6}, Lxy;->a(Laqz;Ljava/lang/Long;)Laqz;

    move-result-object v6

    if-eqz v6, :cond_5c

    .line 262
    invoke-virtual {v4, v6}, Lapi;->a(Laqz;)Lasz;

    move-result-object v6

    invoke-interface {v2, v4, v6}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    :cond_5c
    move-object/from16 v13, v29

    goto :goto_32

    :cond_5d
    move-object/from16 v13, v29

    .line 263
    invoke-interface {v13, v4}, Ljava/util/Map;->containsKey(Ljava/lang/Object;)Z

    move-result v8

    if-eqz v8, :cond_5f

    .line 264
    invoke-interface {v13, v4}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v4

    invoke-static {v4}, Lacyo;->c(Ljava/lang/Object;)V

    check-cast v4, Latk;

    .line 265
    invoke-interface {v1, v4}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v8

    check-cast v8, Lasz;

    .line 266
    invoke-static {v8}, Lacyo;->c(Ljava/lang/Object;)V

    iget-object v9, v8, Lasz;->g:Laqz;

    .line 267
    invoke-static {v9}, Lacyo;->c(Ljava/lang/Object;)V

    .line 268
    invoke-static {v6, v7}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    move-result-object v6

    .line 269
    invoke-static {v9, v6}, Lxy;->a(Laqz;Ljava/lang/Long;)Laqz;

    move-result-object v6

    if-eqz v6, :cond_5e

    new-instance v7, Laaqb;

    .line 270
    invoke-direct {v7, v8}, Laaqb;-><init>(Lasz;)V

    iput-object v6, v7, Laaqb;->c:Ljava/lang/Object;

    .line 271
    invoke-virtual {v7}, Laaqb;->b()Lasz;

    move-result-object v6

    .line 272
    invoke-interface {v1, v4, v6}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    :cond_5e
    :goto_32
    add-int/lit8 v5, v5, 0x1

    move-object/from16 v31, v3

    move-object/from16 v30, v12

    move-object/from16 v29, v13

    goto :goto_31

    .line 273
    :cond_5f
    new-instance v0, Ljava/lang/AssertionError;

    const-string v1, "SurfaceConfig does not map to any use case"

    .line 274
    invoke-direct {v0, v1}, Ljava/lang/AssertionError;-><init>(Ljava/lang/Object;)V

    throw v0

    .line 275
    :cond_60
    new-instance v0, Latf;

    invoke-direct {v0, v1, v2}, Latf;-><init>(Ljava/util/Map;Ljava/util/Map;)V

    return-object v0

    .line 276
    :cond_61
    iget-object v1, v0, Lqr;->k:Ljava/lang/String;

    iget v0, v0, Lqr;->l:I

    new-instance v2, Ljava/lang/StringBuilder;

    move-object/from16 v4, v24

    .line 277
    invoke-direct {v2, v4}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v2, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const-string v1, " and Hardware level: "

    invoke-virtual {v2, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v2, v0}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    const-string v0, ". May be the specified resolution is too large and not supported. Existing surfaces: "

    invoke-virtual {v2, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v2, v7}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    move-object/from16 v0, v22

    invoke-virtual {v2, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v2, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    const/16 v1, 0x2e

    invoke-virtual {v2, v1}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v0

    new-instance v1, Ljava/lang/IllegalArgumentException;

    .line 278
    invoke-direct {v1, v0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    throw v1

    .line 279
    :cond_62
    new-instance v0, Ljava/lang/IllegalArgumentException;

    const-string v1, "Failed to find supported resolutions."

    .line 280
    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    throw v0
.end method

.method public final j(Lqp;)V
    .locals 1

    .line 1
    iget-boolean v0, p1, Lqp;->f:Z

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    iget-boolean p1, p1, Lqp;->g:Z

    .line 6
    .line 7
    if-nez p1, :cond_0

    .line 8
    .line 9
    iget-object p0, p0, Lqr;->e:Lxx;

    .line 10
    .line 11
    invoke-virtual {p0}, Lxx;->c()Z

    .line 12
    .line 13
    .line 14
    move-result p0

    .line 15
    if-nez p0, :cond_1

    .line 16
    .line 17
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 18
    .line 19
    const-string p1, "High-speed session is not supported on this device."

    .line 20
    .line 21
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 22
    .line 23
    .line 24
    throw p0

    .line 25
    :cond_0
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 26
    .line 27
    const-string p1, "High-speed session is not supported with feature combination"

    .line 28
    .line 29
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 30
    .line 31
    .line 32
    throw p0

    .line 33
    :cond_1
    return-void
.end method

.method public final k(ILandroid/util/Size;Lata;Lqp;)Latd;
    .locals 1

    .line 1
    const-string v0, "size"

    .line 2
    .line 3
    invoke-static {p2, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v0, "streamUseCase"

    .line 7
    .line 8
    invoke-static {p3, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    if-eqz p4, :cond_0

    .line 12
    .line 13
    invoke-direct {p0, p4}, Lqr;->n(Lqp;)Lqq;

    .line 14
    .line 15
    .line 16
    move-result-object p4

    .line 17
    iget p4, p4, Lqq;->b:I

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    const/4 p4, 0x2

    .line 21
    :goto_0
    sget-object v0, Latd;->a:Lata;

    .line 22
    .line 23
    invoke-virtual {p0, p1}, Lqr;->b(I)Late;

    .line 24
    .line 25
    .line 26
    move-result-object p0

    .line 27
    invoke-static {p1, p2, p0, p4, p3}, Lauh;->B(ILandroid/util/Size;Late;ILata;)Latd;

    .line 28
    .line 29
    .line 30
    move-result-object p0

    .line 31
    return-object p0
.end method
