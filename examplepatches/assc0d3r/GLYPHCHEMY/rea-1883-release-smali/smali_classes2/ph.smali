.class public final Lph;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Laqd;
.implements Lakd;


# instance fields
.field public final a:Lth;

.field public final b:Lva;

.field private final c:Lsl;

.field private final d:Lpn;

.field private final e:Lpc;

.field private final f:Lta;

.field private final g:Ljava/util/Set;

.field private final h:Lacth;

.field private final i:Lacth;

.field private final j:Ljava/util/List;

.field private final k:Lya;

.field private final l:Lagb;

.field private final m:Laxn;


# direct methods
.method public constructor <init>(Lth;Lsl;Lpn;Lpc;Lvx;Lta;Lvl;Laxn;Lare;Lagb;Lya;Lavp;Lapc;Lva;)V
    .locals 6

    move-object/from16 v2, p10

    move-object/from16 v3, p11

    const-string v4, "cameraProperties"

    invoke-static {p1, v4}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v5, "cameraStateAdapter"

    invoke-static {p3, v5}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v5, "cameraControlStateAdapter"

    invoke-static {p4, v5}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v5, "nightModeIndicatorMonitor"

    invoke-static {p5, v5}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    const-string p5, "cameraCallbackMap"

    invoke-static {p6, p5}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    const-string p5, "focusMeteringControl"

    invoke-static {p7, p5}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    const-string p5, "cameraQuirks"

    invoke-static {p8, p5}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    const-string p5, "encoderProfilesProvider"

    invoke-static {p9, p5}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    const-string p5, "streamConfigurationMapCompat"

    invoke-static {v2, p5}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    const-string p5, "intrinsicZoomCalculator"

    invoke-static {v3, p5}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    const-string p5, "streamSpecsCalculator"

    move-object/from16 v5, p12

    invoke-static {v5, p5}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    const-string p5, "cameraSessionLifecycleAdapter"

    move-object/from16 v5, p13

    invoke-static {v5, p5}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lph;->a:Lth;

    iput-object p2, p0, Lph;->c:Lsl;

    iput-object p3, p0, Lph;->d:Lpn;

    iput-object p4, p0, Lph;->e:Lpc;

    iput-object p6, p0, Lph;->f:Lta;

    iput-object p8, p0, Lph;->m:Laxn;

    iput-object v2, p0, Lph;->l:Lagb;

    iput-object v3, p0, Lph;->k:Lya;

    move-object/from16 p2, p14

    iput-object p2, p0, Lph;->b:Lva;

    new-instance p2, Lmk;

    const/4 p3, 0x7

    invoke-direct {p2, p0, p3}, Lmk;-><init>(Ljava/lang/Object;I)V

    const/4 p3, 0x2

    invoke-static {p3, p2}, Lacsp;->Q(ILacxh;)Lacth;

    new-instance p2, Ljava/util/LinkedHashMap;

    .line 2
    invoke-direct {p2}, Ljava/util/LinkedHashMap;-><init>()V

    .line 3
    invoke-static {p1, v4}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    invoke-interface {p1}, Lth;->a()Lzk;

    move-result-object p2

    .line 5
    sget-object p4, Landroid/hardware/camera2/CameraCharacteristics;->INFO_SUPPORTED_HARDWARE_LEVEL:Landroid/hardware/camera2/CameraCharacteristics$Key;

    const-string p5, "INFO_SUPPORTED_HARDWARE_LEVEL"

    invoke-static {p4, p5}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    const/4 p5, -0x1

    .line 6
    invoke-static {p5}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object p5

    .line 7
    invoke-interface {p2, p4, p5}, Lzk;->dt(Landroid/hardware/camera2/CameraCharacteristics$Key;Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object p2

    .line 8
    check-cast p2, Ljava/lang/Integer;

    const/4 p4, 0x3

    const/4 p5, 0x4

    if-eqz p2, :cond_4

    .line 9
    invoke-virtual {p2}, Ljava/lang/Integer;->intValue()I

    move-result v0

    if-ne v0, p3, :cond_0

    const-string p2, "INFO_SUPPORTED_HARDWARE_LEVEL_LEGACY"

    goto :goto_0

    .line 10
    :cond_0
    invoke-virtual {p2}, Ljava/lang/Integer;->intValue()I

    move-result p3

    if-ne p3, p5, :cond_1

    const-string p2, "INFO_SUPPORTED_HARDWARE_LEVEL_EXTERNAL"

    goto :goto_0

    .line 11
    :cond_1
    invoke-virtual {p2}, Ljava/lang/Integer;->intValue()I

    move-result p3

    if-nez p3, :cond_2

    const-string p2, "INFO_SUPPORTED_HARDWARE_LEVEL_LIMITED"

    goto :goto_0

    .line 12
    :cond_2
    invoke-virtual {p2}, Ljava/lang/Integer;->intValue()I

    move-result p3

    const/4 v0, 0x1

    if-ne p3, v0, :cond_3

    const-string p2, "INFO_SUPPORTED_HARDWARE_LEVEL_FULL"

    goto :goto_0

    .line 13
    :cond_3
    invoke-virtual {p2}, Ljava/lang/Integer;->intValue()I

    move-result p3

    if-ne p3, p4, :cond_4

    const-string p2, "INFO_SUPPORTED_HARDWARE_LEVEL_3"

    goto :goto_0

    .line 14
    :cond_4
    const-string p3, "Unknown value: "

    invoke-static {p2}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    move-result-object p2

    invoke-virtual {p3, p2}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    move-result-object p2

    .line 15
    :goto_0
    const-string p3, "CXCP"

    invoke-static {p3, p5}, Lamq;->f(Ljava/lang/String;I)Z

    move-result p5

    if-eqz p5, :cond_5

    const-string p5, "Device Level: "

    invoke-virtual {p5, p2}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    move-result-object p2

    .line 16
    invoke-static {p3, p2}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I

    .line 17
    :cond_5
    sget-object p2, Lro;->a:Lya;

    const-class p2, Landroidx/camera/camera2/compat/quirk/ExcludePhysicalCameraIdQuirk;

    invoke-static {p2}, Lro;->a(Ljava/lang/Class;)Lase;

    move-result-object p2

    check-cast p2, Landroidx/camera/camera2/compat/quirk/ExcludePhysicalCameraIdQuirk;

    if-eqz p2, :cond_6

    iget-object p2, p2, Landroidx/camera/camera2/compat/quirk/ExcludePhysicalCameraIdQuirk;->f:Ljava/util/Set;

    if-nez p2, :cond_7

    :cond_6
    sget-object p2, Lacuq;->a:Lacuq;

    .line 18
    :cond_7
    invoke-interface {p1}, Lth;->a()Lzk;

    move-result-object p1

    invoke-interface {p1}, Lzk;->c()Ljava/util/Set;

    move-result-object p1

    new-instance p5, Ljava/util/ArrayList;

    .line 19
    invoke-direct {p5}, Ljava/util/ArrayList;-><init>()V

    .line 20
    invoke-interface {p1}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    move-result-object p1

    :goto_1
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    move-result v0

    if-eqz v0, :cond_9

    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v0

    move-object v1, v0

    check-cast v1, Laju;

    iget-object v1, v1, Laju;->a:Ljava/lang/String;

    .line 21
    invoke-interface {p2, v1}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    move-result v1

    if-nez v1, :cond_8

    .line 22
    invoke-interface {p5, v0}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    :cond_8
    goto :goto_1

    :cond_9
    new-instance p1, Ljava/util/ArrayList;

    .line 23
    invoke-direct {p1}, Ljava/util/ArrayList;-><init>()V

    .line 24
    invoke-interface {p5}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    move-result-object p2

    :goto_2
    invoke-interface {p2}, Ljava/util/Iterator;->hasNext()Z

    move-result p5

    if-eqz p5, :cond_c

    invoke-interface {p2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object p5

    .line 25
    check-cast p5, Laju;

    iget-object p5, p5, Laju;->a:Ljava/lang/String;

    iget-object v0, p0, Lph;->a:Lth;

    .line 26
    invoke-interface {v0}, Lth;->a()Lzk;

    move-result-object v0

    .line 27
    invoke-interface {v0, p5}, Lzk;->a(Ljava/lang/String;)Lzk;

    move-result-object v0

    .line 28
    invoke-static {v0}, La;->bC(Lzk;)Z

    move-result v1

    if-nez v1, :cond_a

    .line 29
    invoke-static {p3, p4}, Lamq;->f(Ljava/lang/String;I)Z

    const/4 p5, 0x0

    goto :goto_3

    .line 30
    :cond_a
    new-instance v1, Ltg;

    new-instance v2, Lsl;

    .line 31
    invoke-direct {v2, p5}, Lsl;-><init>(Ljava/lang/String;)V

    .line 32
    invoke-direct {v1, v2, v0}, Ltg;-><init>(Lsl;Lzk;)V

    new-instance p5, Lqf;

    iget-object v0, p0, Lph;->k:Lya;

    .line 33
    invoke-direct {p5, v1, v0, p0}, Lqf;-><init>(Lth;Lya;Laks;)V

    :goto_3
    if-eqz p5, :cond_b

    .line 34
    invoke-interface {p1, p5}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    :cond_b
    goto :goto_2

    .line 35
    :cond_c
    invoke-static {p1}, Lzws;->bj(Ljava/lang/Iterable;)Ljava/util/Set;

    move-result-object p1

    iput-object p1, p0, Lph;->g:Ljava/util/Set;

    new-instance p1, Lmk;

    const/16 p2, 0x8

    invoke-direct {p1, p0, p2}, Lmk;-><init>(Ljava/lang/Object;I)V

    new-instance p2, Lacto;

    invoke-direct {p2, p1}, Lacto;-><init>(Lacxh;)V

    iput-object p2, p0, Lph;->h:Lacth;

    new-instance p1, Lmk;

    const/16 p2, 0x9

    invoke-direct {p1, p0, p2}, Lmk;-><init>(Ljava/lang/Object;I)V

    new-instance p2, Lacto;

    invoke-direct {p2, p1}, Lacto;-><init>(Lacxh;)V

    iput-object p2, p0, Lph;->i:Lacth;

    iget-object p1, p0, Lph;->a:Lth;

    .line 36
    invoke-interface {p1}, Lth;->a()Lzk;

    move-result-object p1

    .line 37
    invoke-static {p1}, Lqx;->a(Lzk;)Ljava/util/List;

    move-result-object p1

    iput-object p1, p0, Lph;->j:Ljava/util/List;

    return-void
.end method


# virtual methods
.method public final a()F
    .locals 3

    .line 1
    iget-object v0, p0, Lph;->k:Lya;

    .line 2
    .line 3
    iget-object p0, p0, Lph;->a:Lth;

    .line 4
    .line 5
    invoke-interface {p0}, Lth;->a()Lzk;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    invoke-virtual {v0, v1}, Lya;->a(Lzk;)Ljava/lang/Float;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    if-eqz v0, :cond_0

    .line 14
    .line 15
    invoke-virtual {v0}, Ljava/lang/Float;->floatValue()F

    .line 16
    .line 17
    .line 18
    move-result p0

    .line 19
    goto :goto_0

    .line 20
    :cond_0
    const/4 v0, 0x5

    .line 21
    const-string v1, "CXCP"

    .line 22
    .line 23
    invoke-static {v1, v0}, Lamq;->f(Ljava/lang/String;I)Z

    .line 24
    .line 25
    .line 26
    move-result v0

    .line 27
    const/high16 v2, 0x3f800000    # 1.0f

    .line 28
    .line 29
    if-eqz v0, :cond_1

    .line 30
    .line 31
    invoke-interface {p0}, Lth;->b()Ljava/lang/String;

    .line 32
    .line 33
    .line 34
    move-result-object p0

    .line 35
    invoke-static {p0}, Laju;->a(Ljava/lang/String;)Ljava/lang/String;

    .line 36
    .line 37
    .line 38
    move-result-object p0

    .line 39
    const-string v0, "Failed to calculate intrinsic zoom ratio for "

    .line 40
    .line 41
    invoke-virtual {v0, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 42
    .line 43
    .line 44
    move-result-object p0

    .line 45
    invoke-static {v1, p0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 46
    .line 47
    .line 48
    :cond_1
    move p0, v2

    .line 49
    :goto_0
    return p0
.end method

.method public final b()I
    .locals 4

    .line 1
    iget-object p0, p0, Lph;->a:Lth;

    .line 2
    .line 3
    invoke-interface {p0}, Lth;->a()Lzk;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    sget-object v0, Landroid/hardware/camera2/CameraCharacteristics;->LENS_FACING:Landroid/hardware/camera2/CameraCharacteristics$Key;

    .line 8
    .line 9
    const-string v1, "LENS_FACING"

    .line 10
    .line 11
    invoke-static {v0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 12
    .line 13
    .line 14
    invoke-interface {p0, v0}, Lzk;->ds(Landroid/hardware/camera2/CameraCharacteristics$Key;)Ljava/lang/Object;

    .line 15
    .line 16
    .line 17
    move-result-object p0

    .line 18
    invoke-static {p0}, Lacyo;->c(Ljava/lang/Object;)V

    .line 19
    .line 20
    .line 21
    check-cast p0, Ljava/lang/Number;

    .line 22
    .line 23
    invoke-virtual {p0}, Ljava/lang/Number;->intValue()I

    .line 24
    .line 25
    .line 26
    move-result p0

    .line 27
    if-eqz p0, :cond_1

    .line 28
    .line 29
    const/4 v0, 0x1

    .line 30
    if-eq p0, v0, :cond_2

    .line 31
    .line 32
    const/4 v0, 0x2

    .line 33
    if-eq p0, v0, :cond_2

    .line 34
    .line 35
    const/4 v0, 0x5

    .line 36
    const-string v1, "CXCP"

    .line 37
    .line 38
    invoke-static {v1, v0}, Lamq;->f(Ljava/lang/String;I)Z

    .line 39
    .line 40
    .line 41
    move-result v0

    .line 42
    const/4 v2, -0x1

    .line 43
    if-eqz v0, :cond_0

    .line 44
    .line 45
    const/16 v0, 0x21

    .line 46
    .line 47
    const-string v3, "Unrecognized lens facing: "

    .line 48
    .line 49
    invoke-static {v0, p0, v3}, La;->cm(BILjava/lang/String;)Ljava/lang/String;

    .line 50
    .line 51
    .line 52
    move-result-object p0

    .line 53
    invoke-static {v1, p0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 54
    .line 55
    .line 56
    :cond_0
    move v0, v2

    .line 57
    goto :goto_0

    .line 58
    :cond_1
    const/4 v0, 0x0

    .line 59
    :cond_2
    :goto_0
    return v0
.end method

.method public final c()I
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    invoke-virtual {p0, v0}, Lph;->d(I)I

    .line 3
    .line 4
    .line 5
    move-result p0

    .line 6
    return p0
.end method

.method public final d(I)I
    .locals 3

    .line 1
    iget-object v0, p0, Lph;->a:Lth;

    .line 2
    .line 3
    invoke-interface {v0}, Lth;->a()Lzk;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sget-object v1, Landroid/hardware/camera2/CameraCharacteristics;->SENSOR_ORIENTATION:Landroid/hardware/camera2/CameraCharacteristics$Key;

    .line 8
    .line 9
    const-string v2, "SENSOR_ORIENTATION"

    .line 10
    .line 11
    invoke-static {v1, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 12
    .line 13
    .line 14
    invoke-interface {v0, v1}, Lzk;->ds(Landroid/hardware/camera2/CameraCharacteristics$Key;)Ljava/lang/Object;

    .line 15
    .line 16
    .line 17
    move-result-object v0

    .line 18
    invoke-static {v0}, Lacyo;->c(Ljava/lang/Object;)V

    .line 19
    .line 20
    .line 21
    check-cast v0, Ljava/lang/Number;

    .line 22
    .line 23
    invoke-virtual {v0}, Ljava/lang/Number;->intValue()I

    .line 24
    .line 25
    .line 26
    move-result v0

    .line 27
    invoke-static {p1}, Lauh;->f(I)I

    .line 28
    .line 29
    .line 30
    move-result p1

    .line 31
    invoke-virtual {p0}, Lph;->b()I

    .line 32
    .line 33
    .line 34
    move-result p0

    .line 35
    const/4 v1, 0x1

    .line 36
    if-eq p0, v1, :cond_0

    .line 37
    .line 38
    const/4 v1, 0x0

    .line 39
    :cond_0
    invoke-static {p1, v0, v1}, Lauh;->e(IIZ)I

    .line 40
    .line 41
    .line 42
    move-result p0

    .line 43
    return p0
.end method

.method public final e()Landroid/graphics/Rect;
    .locals 3

    .line 1
    iget-object p0, p0, Lph;->a:Lth;

    .line 2
    .line 3
    invoke-interface {p0}, Lth;->a()Lzk;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    sget-object v0, Landroid/hardware/camera2/CameraCharacteristics;->SENSOR_INFO_ACTIVE_ARRAY_SIZE:Landroid/hardware/camera2/CameraCharacteristics$Key;

    .line 8
    .line 9
    const-string v1, "SENSOR_INFO_ACTIVE_ARRAY_SIZE"

    .line 10
    .line 11
    invoke-static {v0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 12
    .line 13
    .line 14
    invoke-interface {p0, v0}, Lzk;->ds(Landroid/hardware/camera2/CameraCharacteristics$Key;)Ljava/lang/Object;

    .line 15
    .line 16
    .line 17
    move-result-object p0

    .line 18
    check-cast p0, Landroid/graphics/Rect;

    .line 19
    .line 20
    const-string v0, "robolectric"

    .line 21
    .line 22
    sget-object v1, Landroid/os/Build;->FINGERPRINT:Ljava/lang/String;

    .line 23
    .line 24
    invoke-static {v0, v1}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 25
    .line 26
    .line 27
    move-result v0

    .line 28
    if-eqz v0, :cond_0

    .line 29
    .line 30
    if-nez p0, :cond_0

    .line 31
    .line 32
    new-instance p0, Landroid/graphics/Rect;

    .line 33
    .line 34
    const/16 v0, 0xfa0

    .line 35
    .line 36
    const/16 v1, 0xbb8

    .line 37
    .line 38
    const/4 v2, 0x0

    .line 39
    invoke-direct {p0, v2, v2, v0, v1}, Landroid/graphics/Rect;-><init>(IIII)V

    .line 40
    .line 41
    .line 42
    goto :goto_0

    .line 43
    :cond_0
    invoke-static {p0}, Lacyo;->c(Ljava/lang/Object;)V

    .line 44
    .line 45
    .line 46
    :goto_0
    return-object p0
.end method

.method public final synthetic f()Laku;
    .locals 2

    .line 1
    new-instance v0, Ljava/util/LinkedHashSet;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/util/LinkedHashSet;-><init>()V

    .line 4
    .line 5
    .line 6
    new-instance v1, Laqc;

    .line 7
    .line 8
    invoke-direct {v1, p0}, Laqc;-><init>(Laqd;)V

    .line 9
    .line 10
    .line 11
    invoke-virtual {v0, v1}, Ljava/util/LinkedHashSet;->add(Ljava/lang/Object;)Z

    .line 12
    .line 13
    .line 14
    new-instance v1, Larv;

    .line 15
    .line 16
    invoke-interface {p0}, Laqd;->b()I

    .line 17
    .line 18
    .line 19
    move-result p0

    .line 20
    invoke-direct {v1, p0}, Larv;-><init>(I)V

    .line 21
    .line 22
    .line 23
    invoke-virtual {v0, v1}, Ljava/util/LinkedHashSet;->add(Ljava/lang/Object;)Z

    .line 24
    .line 25
    .line 26
    const/4 p0, 0x0

    .line 27
    invoke-static {v0, p0, p0}, Laki;->c(Ljava/util/LinkedHashSet;Ljava/lang/String;Ljava/lang/Integer;)Laku;

    .line 28
    .line 29
    .line 30
    move-result-object p0

    .line 31
    return-object p0
.end method

.method public final synthetic g()Laqd;
    .locals 0

    .line 1
    return-object p0
.end method

.method public final h()Lcdo;
    .locals 0

    .line 1
    iget-object p0, p0, Lph;->d:Lpn;

    .line 2
    .line 3
    iget-object p0, p0, Lpn;->c:Lcdr;

    .line 4
    .line 5
    return-object p0
.end method

.method public final i()Lcdo;
    .locals 0

    .line 1
    iget-object p0, p0, Lph;->e:Lpc;

    .line 2
    .line 3
    iget-object p0, p0, Lpc;->a:Lxv;

    .line 4
    .line 5
    invoke-virtual {p0}, Lxv;->d()Lcdr;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    return-object p0
.end method

.method public final bridge synthetic j()Ljava/lang/Object;
    .locals 1

    .line 1
    iget-object p0, p0, Lph;->a:Lth;

    .line 2
    .line 3
    invoke-interface {p0}, Lth;->a()Lzk;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    const-class v0, Landroid/hardware/camera2/CameraCharacteristics;

    .line 8
    .line 9
    invoke-interface {p0, v0}, Lakd;->k(Ljava/lang/Class;)Ljava/lang/Object;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    invoke-static {p0}, Lacyo;->c(Ljava/lang/Object;)V

    .line 14
    .line 15
    .line 16
    check-cast p0, Landroid/hardware/camera2/CameraCharacteristics;

    .line 17
    .line 18
    return-object p0
.end method

.method public final k(Ljava/lang/Class;)Ljava/lang/Object;
    .locals 2

    .line 1
    const-class v0, Lya;

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    const-string v1, "null cannot be cast to non-null type T of androidx.camera.camera2.adapter.CameraInfoAdapter.unwrapAs"

    .line 8
    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    iget-object p0, p0, Lph;->i:Lacth;

    .line 12
    .line 13
    invoke-interface {p0}, Lacth;->a()Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    check-cast p0, Lya;

    .line 18
    .line 19
    invoke-static {p0, v1}, Lacyo;->d(Ljava/lang/Object;Ljava/lang/String;)V

    .line 20
    .line 21
    .line 22
    goto :goto_0

    .line 23
    :cond_0
    const-class v0, Lth;

    .line 24
    .line 25
    invoke-static {p1, v0}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 26
    .line 27
    .line 28
    move-result v0

    .line 29
    if-eqz v0, :cond_1

    .line 30
    .line 31
    iget-object p0, p0, Lph;->a:Lth;

    .line 32
    .line 33
    invoke-static {p0, v1}, Lacyo;->d(Ljava/lang/Object;Ljava/lang/String;)V

    .line 34
    .line 35
    .line 36
    goto :goto_0

    .line 37
    :cond_1
    const-class v0, Lzk;

    .line 38
    .line 39
    invoke-static {p1, v0}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 40
    .line 41
    .line 42
    move-result v0

    .line 43
    iget-object p0, p0, Lph;->a:Lth;

    .line 44
    .line 45
    if-eqz v0, :cond_2

    .line 46
    .line 47
    invoke-interface {p0}, Lth;->a()Lzk;

    .line 48
    .line 49
    .line 50
    move-result-object p0

    .line 51
    invoke-static {p0, v1}, Lacyo;->d(Ljava/lang/Object;Ljava/lang/String;)V

    .line 52
    .line 53
    .line 54
    goto :goto_0

    .line 55
    :cond_2
    invoke-interface {p0}, Lth;->a()Lzk;

    .line 56
    .line 57
    .line 58
    move-result-object p0

    .line 59
    invoke-interface {p0, p1}, Lzk;->k(Ljava/lang/Class;)Ljava/lang/Object;

    .line 60
    .line 61
    .line 62
    move-result-object p0

    .line 63
    :goto_0
    return-object p0
.end method

.method public final l()Ljava/lang/String;
    .locals 0

    .line 1
    iget-object p0, p0, Lph;->c:Lsl;

    .line 2
    .line 3
    iget-object p0, p0, Lsl;->a:Ljava/lang/Object;

    .line 4
    .line 5
    check-cast p0, Ljava/lang/String;

    .line 6
    .line 7
    return-object p0
.end method

.method public final m()Ljava/lang/String;
    .locals 1

    .line 1
    iget-object p0, p0, Lph;->h:Lacth;

    .line 2
    .line 3
    invoke-interface {p0}, Lacth;->a()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    check-cast p0, Ljava/lang/Boolean;

    .line 8
    .line 9
    invoke-virtual {p0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 10
    .line 11
    .line 12
    move-result p0

    .line 13
    const/4 v0, 0x1

    .line 14
    if-eq v0, p0, :cond_0

    .line 15
    .line 16
    const-string p0, "androidx.camera.camera2"

    .line 17
    .line 18
    goto :goto_0

    .line 19
    :cond_0
    const-string p0, "androidx.camera.camera2.legacy"

    .line 20
    .line 21
    :goto_0
    return-object p0
.end method

.method public final n(I)Ljava/util/List;
    .locals 0

    .line 1
    iget-object p0, p0, Lph;->l:Lagb;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Lagb;->f(I)[Landroid/util/Size;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    if-eqz p0, :cond_0

    .line 8
    .line 9
    invoke-static {p0}, Lacsp;->s([Ljava/lang/Object;)Ljava/util/List;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    if-nez p0, :cond_1

    .line 14
    .line 15
    :cond_0
    sget-object p0, Lacuo;->a:Lacuo;

    .line 16
    .line 17
    :cond_1
    return-object p0
.end method

.method public final o()Ljava/util/Set;
    .locals 4

    .line 1
    iget-object p0, p0, Lph;->a:Lth;

    .line 2
    .line 3
    invoke-interface {p0}, Lth;->a()Lzk;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    sget-object v0, Landroid/hardware/camera2/CameraCharacteristics;->REQUEST_AVAILABLE_CAPABILITIES:Landroid/hardware/camera2/CameraCharacteristics$Key;

    .line 8
    .line 9
    const-string v1, "REQUEST_AVAILABLE_CAPABILITIES"

    .line 10
    .line 11
    invoke-static {v0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 12
    .line 13
    .line 14
    invoke-interface {p0, v0}, Lzk;->ds(Landroid/hardware/camera2/CameraCharacteristics$Key;)Ljava/lang/Object;

    .line 15
    .line 16
    .line 17
    move-result-object p0

    .line 18
    check-cast p0, [I

    .line 19
    .line 20
    if-eqz p0, :cond_3

    .line 21
    .line 22
    array-length v0, p0

    .line 23
    if-eqz v0, :cond_1

    .line 24
    .line 25
    const/4 v1, 0x0

    .line 26
    const/4 v2, 0x1

    .line 27
    if-eq v0, v2, :cond_0

    .line 28
    .line 29
    invoke-static {v0}, Lzws;->Y(I)I

    .line 30
    .line 31
    .line 32
    move-result v2

    .line 33
    new-instance v3, Ljava/util/LinkedHashSet;

    .line 34
    .line 35
    invoke-direct {v3, v2}, Ljava/util/LinkedHashSet;-><init>(I)V

    .line 36
    .line 37
    .line 38
    :goto_0
    if-ge v1, v0, :cond_2

    .line 39
    .line 40
    aget v2, p0, v1

    .line 41
    .line 42
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 43
    .line 44
    .line 45
    move-result-object v2

    .line 46
    invoke-interface {v3, v2}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 47
    .line 48
    .line 49
    add-int/lit8 v1, v1, 0x1

    .line 50
    .line 51
    goto :goto_0

    .line 52
    :cond_0
    aget p0, p0, v1

    .line 53
    .line 54
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 55
    .line 56
    .line 57
    move-result-object p0

    .line 58
    invoke-static {p0}, Lzws;->S(Ljava/lang/Object;)Ljava/util/Set;

    .line 59
    .line 60
    .line 61
    move-result-object v3

    .line 62
    goto :goto_1

    .line 63
    :cond_1
    sget-object v3, Lacuq;->a:Lacuq;

    .line 64
    .line 65
    :cond_2
    :goto_1
    if-nez v3, :cond_4

    .line 66
    .line 67
    :cond_3
    sget-object v3, Lacuq;->a:Lacuq;

    .line 68
    .line 69
    :cond_4
    return-object v3
.end method

.method public final p()Ljava/util/Set;
    .locals 0

    .line 1
    iget-object p0, p0, Lph;->g:Ljava/util/Set;

    .line 2
    .line 3
    return-object p0
.end method

.method public final q()Ljava/util/Set;
    .locals 8

    .line 1
    iget-object p0, p0, Lph;->l:Lagb;

    .line 2
    .line 3
    iget-object v0, p0, Lagb;->e:Ljava/lang/Object;

    .line 4
    .line 5
    check-cast v0, Lrk;

    .line 6
    .line 7
    invoke-virtual {v0}, Lrk;->c()[Ljava/lang/Integer;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    if-nez v0, :cond_0

    .line 12
    .line 13
    const/4 v0, 0x0

    .line 14
    goto :goto_1

    .line 15
    :cond_0
    invoke-virtual {p0}, Lagb;->e()Ljava/util/Set;

    .line 16
    .line 17
    .line 18
    move-result-object v1

    .line 19
    invoke-interface {v1}, Ljava/util/Set;->isEmpty()Z

    .line 20
    .line 21
    .line 22
    move-result v1

    .line 23
    if-nez v1, :cond_3

    .line 24
    .line 25
    new-instance v1, Ljava/util/ArrayList;

    .line 26
    .line 27
    invoke-direct {v1}, Ljava/util/ArrayList;-><init>()V

    .line 28
    .line 29
    .line 30
    array-length v2, v0

    .line 31
    const/4 v3, 0x0

    .line 32
    move v4, v3

    .line 33
    :goto_0
    if-ge v4, v2, :cond_2

    .line 34
    .line 35
    aget-object v5, v0, v4

    .line 36
    .line 37
    invoke-virtual {v5}, Ljava/lang/Number;->intValue()I

    .line 38
    .line 39
    .line 40
    move-result v6

    .line 41
    invoke-virtual {p0}, Lagb;->e()Ljava/util/Set;

    .line 42
    .line 43
    .line 44
    move-result-object v7

    .line 45
    invoke-static {v6}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 46
    .line 47
    .line 48
    move-result-object v6

    .line 49
    invoke-interface {v7, v6}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 50
    .line 51
    .line 52
    move-result v6

    .line 53
    if-nez v6, :cond_1

    .line 54
    .line 55
    invoke-interface {v1, v5}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 56
    .line 57
    .line 58
    :cond_1
    add-int/lit8 v4, v4, 0x1

    .line 59
    .line 60
    goto :goto_0

    .line 61
    :cond_2
    new-array p0, v3, [Ljava/lang/Integer;

    .line 62
    .line 63
    invoke-interface {v1, p0}, Ljava/util/Collection;->toArray([Ljava/lang/Object;)[Ljava/lang/Object;

    .line 64
    .line 65
    .line 66
    move-result-object p0

    .line 67
    move-object v0, p0

    .line 68
    check-cast v0, [Ljava/lang/Integer;

    .line 69
    .line 70
    :cond_3
    :goto_1
    if-eqz v0, :cond_4

    .line 71
    .line 72
    invoke-static {v0}, Lacsp;->u([Ljava/lang/Object;)Ljava/util/Set;

    .line 73
    .line 74
    .line 75
    move-result-object p0

    .line 76
    if-nez p0, :cond_5

    .line 77
    .line 78
    :cond_4
    sget-object p0, Lacuq;->a:Lacuq;

    .line 79
    .line 80
    :cond_5
    return-object p0
.end method

.method public final r(Ljava/util/List;)Z
    .locals 3

    .line 1
    const-string v0, "sizes"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-object v0, p0, Lph;->a:Lth;

    .line 7
    .line 8
    sget-object v1, Lzk;->a:Lzj;

    .line 9
    .line 10
    invoke-interface {v0}, Lth;->a()Lzk;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    invoke-virtual {v1, v0}, Lzj;->c(Lzk;)Z

    .line 15
    .line 16
    .line 17
    move-result v0

    .line 18
    const/4 v1, 0x0

    .line 19
    if-eqz v0, :cond_2

    .line 20
    .line 21
    sget-object v0, Lro;->a:Lya;

    .line 22
    .line 23
    const-class v0, Landroidx/camera/camera2/compat/quirk/ZslDisablerQuirk;

    .line 24
    .line 25
    invoke-static {v0}, Lro;->a(Ljava/lang/Class;)Lase;

    .line 26
    .line 27
    .line 28
    move-result-object v0

    .line 29
    if-nez v0, :cond_2

    .line 30
    .line 31
    instance-of v0, p1, Ljava/util/Collection;

    .line 32
    .line 33
    if-eqz v0, :cond_0

    .line 34
    .line 35
    invoke-interface {p1}, Ljava/util/Collection;->isEmpty()Z

    .line 36
    .line 37
    .line 38
    move-result v0

    .line 39
    if-nez v0, :cond_2

    .line 40
    .line 41
    :cond_0
    invoke-interface {p1}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 42
    .line 43
    .line 44
    move-result-object p1

    .line 45
    :goto_0
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 46
    .line 47
    .line 48
    move-result v0

    .line 49
    if-eqz v0, :cond_2

    .line 50
    .line 51
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 52
    .line 53
    .line 54
    move-result-object v0

    .line 55
    check-cast v0, Landroid/util/Size;

    .line 56
    .line 57
    iget-object v2, p0, Lph;->j:Ljava/util/List;

    .line 58
    .line 59
    invoke-interface {v2, v0}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 60
    .line 61
    .line 62
    move-result v0

    .line 63
    if-eqz v0, :cond_1

    .line 64
    .line 65
    const/4 v1, 0x1

    .line 66
    goto :goto_1

    .line 67
    :cond_1
    goto :goto_0

    .line 68
    :cond_2
    :goto_1
    return v1
.end method

.method public final synthetic s(Laxn;)V
    .locals 0

    .line 1
    const-string p0, "<set-?>"

    .line 2
    .line 3
    invoke-static {p1, p0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final t(Ljava/util/concurrent/Executor;Laki;)V
    .locals 1

    .line 1
    const-string v0, "executor"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Lph;->f:Lta;

    .line 7
    .line 8
    invoke-virtual {p0, p2, p1}, Lta;->p(Laki;Ljava/util/concurrent/Executor;)V

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method public final toString()Ljava/lang/String;
    .locals 2

    .line 1
    new-instance v0, Ljava/lang/StringBuilder;

    .line 2
    .line 3
    const-string v1, "CameraInfoAdapter<"

    .line 4
    .line 5
    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    iget-object p0, p0, Lph;->c:Lsl;

    .line 9
    .line 10
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 11
    .line 12
    .line 13
    const-string p0, ".cameraId>"

    .line 14
    .line 15
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 16
    .line 17
    .line 18
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    return-object p0
.end method

.method public final u(Laki;)V
    .locals 1

    .line 1
    const-string v0, "callback"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v0, "callback"

    .line 7
    .line 8
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    iget-object p0, p0, Lph;->f:Lta;

    .line 12
    .line 13
    iget-object v0, p0, Lta;->a:Ljava/util/Map;

    .line 14
    .line 15
    monitor-enter v0

    .line 16
    :try_start_0
    invoke-interface {v0, p1}, Ljava/util/Map;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 17
    .line 18
    .line 19
    invoke-static {v0}, Lzws;->af(Ljava/util/Map;)Ljava/util/Map;

    .line 20
    .line 21
    .line 22
    move-result-object p1

    .line 23
    iput-object p1, p0, Lta;->b:Ljava/util/Map;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 24
    .line 25
    monitor-exit v0

    .line 26
    return-void

    .line 27
    :catchall_0
    move-exception p0

    .line 28
    monitor-exit v0

    .line 29
    throw p0
.end method

.method public final v()Lya;
    .locals 0

    .line 1
    iget-object p0, p0, Lph;->m:Laxn;

    .line 2
    .line 3
    invoke-virtual {p0}, Laxn;->t()Lya;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method
