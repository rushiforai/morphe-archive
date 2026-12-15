.class public final Lrnr;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lxhg;

.field public static final f:Lkwf;


# instance fields
.field public final b:Lqxf;

.field public final c:Lacxs;

.field public d:Ltqv;

.field public e:Ltqv;

.field private final g:I


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    new-instance v0, Lkwf;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lrnr;->f:Lkwf;

    .line 7
    .line 8
    const-string v0, "com/google/android/libraries/inputmethod/supericon/impl/SuperIconRendererManager"

    .line 9
    .line 10
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    sput-object v0, Lrnr;->a:Lxhg;

    .line 15
    .line 16
    return-void
.end method

.method public constructor <init>(Lqxf;Lacxs;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lrnr;->b:Lqxf;

    .line 5
    .line 6
    iput-object p2, p0, Lrnr;->c:Lacxs;

    .line 7
    .line 8
    invoke-static {}, Landroid/view/View;->generateViewId()I

    .line 9
    .line 10
    .line 11
    move-result p1

    .line 12
    add-int/lit16 p1, p1, 0x3e8

    .line 13
    .line 14
    iput p1, p0, Lrnr;->g:I

    .line 15
    .line 16
    return-void
.end method

.method public static synthetic c(Lrnr;ILandroid/content/Context;Lqhw;Landroid/graphics/drawable/Icon;Landroid/util/Size;Landroid/graphics/PointF;Landroid/view/View;Landroid/util/Size;Landroid/graphics/drawable/Icon;Ljava/lang/String;IILjava/lang/String;FFLjava/lang/String;Lacxw;Lacxs;Lacxs;Lacxs;Lacxs;Lacxx;Lacxh;Landroid/graphics/drawable/Icon;Landroid/util/Size;Landroid/graphics/PointF;IIILjava/lang/String;I)V
    .locals 51

    move-object/from16 v0, p6

    move/from16 v1, p31

    const/high16 v2, 0x80000

    and-int/2addr v2, v1

    if-eqz v2, :cond_0

    .line 1
    new-instance v2, Lsnq;

    const/4 v3, 0x1

    invoke-direct {v2, v3}, Lsnq;-><init>(I)V

    move-object v8, v2

    goto :goto_0

    :cond_0
    move-object/from16 v8, p19

    :goto_0
    const/high16 v2, 0x400000

    and-int/2addr v2, v1

    const/4 v13, 0x0

    if-eqz v2, :cond_1

    new-instance v2, Lrnn;

    invoke-direct {v2, v13}, Lrnn;-><init>(I)V

    move-object v10, v2

    goto :goto_1

    :cond_1
    move-object/from16 v10, p22

    :goto_1
    and-int/lit16 v2, v1, 0x1000

    if-eqz v2, :cond_2

    const-string v2, ""

    move-object v14, v2

    goto :goto_2

    :cond_2
    move-object/from16 v14, p13

    :goto_2
    const/high16 v2, 0x800000

    and-int/2addr v2, v1

    if-eqz v2, :cond_3

    const/4 v7, 0x0

    goto :goto_3

    :cond_3
    move-object/from16 v7, p23

    :goto_3
    const/high16 v2, 0x1000000

    and-int/2addr v2, v1

    if-eqz v2, :cond_4

    const/16 v36, 0x0

    goto :goto_4

    :cond_4
    move-object/from16 v36, p24

    :goto_4
    const/high16 v2, 0x2000000

    and-int/2addr v2, v1

    if-eqz v2, :cond_5

    const/16 v16, 0x0

    goto :goto_5

    :cond_5
    move-object/from16 v16, p25

    :goto_5
    const/high16 v2, 0x4000000

    and-int/2addr v2, v1

    if-eqz v2, :cond_6

    const/4 v2, 0x0

    goto :goto_6

    :cond_6
    move-object/from16 v2, p26

    :goto_6
    const/high16 v3, 0x8000000

    and-int/2addr v3, v1

    if-eqz v3, :cond_7

    move/from16 v45, v13

    goto :goto_7

    :cond_7
    move/from16 v45, p27

    :goto_7
    const/high16 v3, 0x10000000

    and-int/2addr v3, v1

    const/4 v4, -0x1

    if-eqz v3, :cond_8

    move/from16 v46, v4

    goto :goto_8

    :cond_8
    move/from16 v46, p28

    :goto_8
    const/high16 v3, 0x20000000

    and-int/2addr v3, v1

    if-eqz v3, :cond_9

    move/from16 v47, v4

    goto :goto_9

    :cond_9
    move/from16 v47, p29

    :goto_9
    const-string v3, "keyboardContext"

    move-object/from16 v4, p2

    invoke-static {v4, v3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v3, "metrics"

    move-object/from16 v6, p3

    invoke-static {v6, v3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v3, "icon"

    move-object/from16 v5, p4

    invoke-static {v5, v3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v3, "hostView"

    move-object/from16 v11, p7

    invoke-static {v11, v3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v3, "background"

    move-object/from16 v9, p9

    invoke-static {v9, v3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v3, "fontFamily"

    invoke-static {v14, v3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v3, "screenshotConsumer"

    invoke-static {v8, v3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 2
    invoke-virtual/range {p8 .. p8}, Landroid/util/Size;->getWidth()I

    move-result v3

    const-string v12, "requestRemoteView"

    const-string v13, "com/google/android/libraries/inputmethod/supericon/impl/SuperIconRendererManager"

    const-string v15, "SuperIconRendererManager.kt"

    if-lez v3, :cond_15

    .line 3
    invoke-virtual/range {p8 .. p8}, Landroid/util/Size;->getHeight()I

    move-result v3

    if-lez v3, :cond_15

    .line 4
    invoke-virtual/range {p8 .. p8}, Landroid/util/Size;->getWidth()I

    move-result v3

    move-object/from16 p22, v2

    const/16 v2, 0x7d0

    if-gt v3, v2, :cond_15

    .line 5
    invoke-virtual/range {p8 .. p8}, Landroid/util/Size;->getHeight()I

    move-result v3

    if-gt v3, v2, :cond_15

    .line 6
    invoke-static {v11}, Lht$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/View;)Landroid/view/AttachedSurfaceControl;

    move-result-object v2

    if-eqz v2, :cond_a

    invoke-static {v2}, Lmr$$ExternalSyntheticApiModelOutline1;->m(Landroid/view/AttachedSurfaceControl;)Landroid/window/InputTransferToken;

    move-result-object v2

    move-object/from16 v50, v2

    goto :goto_a

    :cond_a
    const/16 v50, 0x0

    :goto_a
    if-nez v50, :cond_b

    sget-object v0, Lrnr;->a:Lxhg;

    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    move-result-object v0

    const/16 v1, 0x99

    .line 7
    invoke-interface {v0, v13, v12, v1, v15}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    move-result-object v0

    check-cast v0, Lxhd;

    const-string v1, "rootSurfaceControl or inputTransferToken is null"

    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    return-void

    :cond_b
    and-int/lit16 v2, v1, 0x200

    if-eqz v2, :cond_c

    const/16 v28, 0x0

    goto :goto_b

    :cond_c
    move-object/from16 v28, p10

    :goto_b
    new-instance v2, Lrnp;

    move-object/from16 v4, p0

    move-object/from16 v12, p17

    move-object/from16 v3, p18

    move-object/from16 v5, p20

    move-object/from16 v9, p21

    move-object/from16 v15, p22

    invoke-direct/range {v2 .. v12}, Lrnp;-><init>(Lacxs;Lrnr;Lacxs;Lqhw;Lacxh;Lacxs;Lacxs;Lacxx;Landroid/view/View;Lacxw;)V

    new-instance v3, Lpjr;

    .line 8
    invoke-direct {v3}, Lpjq;-><init>()V

    .line 9
    :try_start_0
    invoke-virtual {v3}, Lpjq;->b()Landroid/os/IBinder;

    move-result-object v4

    invoke-virtual {v3}, Lpjq;->ae()Ljava/lang/CharSequence;

    move-result-object v5

    if-eqz v5, :cond_d

    invoke-static {v5}, Landroid/text/SpannableString;->valueOf(Ljava/lang/CharSequence;)Landroid/text/SpannableString;

    move-result-object v5

    goto :goto_c

    :cond_d
    const/4 v5, 0x0

    :goto_c
    new-instance v6, Lactk;

    invoke-direct {v6, v4, v5}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    const/4 v4, 0x0

    .line 10
    invoke-static {v3, v4}, Lzws;->w(Ljava/lang/AutoCloseable;Ljava/lang/Throwable;)V

    iget-object v3, v6, Lactk;->a:Ljava/lang/Object;

    iget-object v5, v6, Lactk;->b:Ljava/lang/Object;

    move-object/from16 v33, v3

    check-cast v33, Landroid/os/IBinder;

    move-object/from16 v35, v5

    check-cast v35, Landroid/text/SpannableString;

    .line 11
    invoke-virtual/range {p8 .. p8}, Landroid/util/Size;->getWidth()I

    move-result v3

    move-object/from16 v5, v16

    .line 12
    invoke-virtual/range {p8 .. p8}, Landroid/util/Size;->getHeight()I

    move-result v16

    .line 13
    invoke-virtual/range {p8 .. p8}, Landroid/util/Size;->getWidth()I

    move-result v17

    .line 14
    invoke-virtual/range {p8 .. p8}, Landroid/util/Size;->getHeight()I

    move-result v18

    .line 15
    invoke-virtual/range {p8 .. p8}, Landroid/util/Size;->getWidth()I

    move-result v19

    .line 16
    invoke-virtual/range {p8 .. p8}, Landroid/util/Size;->getHeight()I

    move-result v20

    .line 17
    invoke-virtual/range {p5 .. p5}, Landroid/util/Size;->getWidth()I

    move-result v23

    .line 18
    invoke-virtual/range {p5 .. p5}, Landroid/util/Size;->getHeight()I

    move-result v24

    .line 19
    iget v6, v0, Landroid/graphics/PointF;->x:F

    .line 20
    iget v0, v0, Landroid/graphics/PointF;->y:F

    if-eqz v5, :cond_e

    .line 21
    invoke-virtual {v5}, Landroid/util/Size;->getWidth()I

    move-result v13

    .line 22
    invoke-virtual {v5}, Landroid/util/Size;->getHeight()I

    move-result v5

    move/from16 v38, v5

    move/from16 v37, v13

    goto :goto_d

    :cond_e
    const/16 v37, 0x0

    const/16 v38, 0x0

    :goto_d
    const/high16 v5, 0x3f800000    # 1.0f

    if-eqz v15, :cond_f

    .line 23
    iget v7, v15, Landroid/graphics/PointF;->x:F

    .line 24
    iget v8, v15, Landroid/graphics/PointF;->y:F

    move/from16 v39, v7

    move/from16 v40, v8

    goto :goto_e

    :cond_f
    move/from16 v39, v5

    move/from16 v40, v39

    :goto_e
    const v7, 0x8000

    and-int/2addr v7, v1

    and-int/lit16 v8, v1, 0x4000

    and-int/lit16 v9, v1, 0x2000

    and-int/lit16 v10, v1, 0x800

    and-int/lit16 v1, v1, 0x400

    if-eqz v7, :cond_10

    move-object/from16 v34, v4

    goto :goto_f

    :cond_10
    move-object/from16 v34, p16

    :goto_f
    if-eqz v8, :cond_11

    move/from16 v32, v5

    goto :goto_10

    :cond_11
    move/from16 v32, p15

    :goto_10
    if-eqz v9, :cond_12

    const/4 v4, 0x0

    move/from16 v31, v4

    goto :goto_11

    :cond_12
    move/from16 v31, p14

    :goto_11
    const/high16 v4, -0x1000000

    if-eqz v10, :cond_13

    move/from16 v41, v4

    goto :goto_12

    :cond_13
    move/from16 v41, p12

    :goto_12
    if-eqz v1, :cond_14

    move/from16 v29, v4

    goto :goto_13

    :cond_14
    move/from16 v29, p11

    :goto_13
    move-object/from16 v4, p0

    iget v1, v4, Lrnr;->g:I

    move-object/from16 v30, v14

    new-instance v14, Lrmg;

    const/high16 v43, 0x3f800000    # 1.0f

    const/16 v44, -0x1

    const/16 v42, 0x0

    move/from16 v21, p1

    move-object/from16 v22, p4

    move-object/from16 v27, p9

    move-object/from16 v48, p30

    move/from16 v26, v0

    move/from16 v49, v1

    move v15, v3

    move/from16 v25, v6

    .line 25
    invoke-direct/range {v14 .. v49}, Lrmg;-><init>(IIIIIIILandroid/graphics/drawable/Icon;IIFFLandroid/graphics/drawable/Icon;Ljava/lang/String;ILjava/lang/String;FFLandroid/os/IBinder;Ljava/lang/String;Ljava/lang/CharSequence;Landroid/graphics/drawable/Icon;IIFFIFFIIIILjava/lang/String;I)V

    .line 26
    invoke-static/range {p2 .. p2}, La$$ExternalSyntheticApiModelOutline0;->m(Landroid/content/Context;)Landroid/view/Display;

    move-result-object v0

    invoke-virtual {v0}, Landroid/view/Display;->getDisplayId()I

    move-result v0

    .line 27
    invoke-virtual/range {p2 .. p2}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    move-result-object v1

    invoke-virtual {v1}, Landroid/content/res/Resources;->getConfiguration()Landroid/content/res/Configuration;

    move-result-object v1

    const-string v3, "getConfiguration(...)"

    invoke-static {v1, v3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v3, "configuration"

    .line 28
    invoke-static {v1, v3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 29
    invoke-static {}, Lqpm;->c()Lqpm;

    move-result-object v3

    new-instance v4, Lrlz;

    move/from16 p2, v0

    move-object/from16 p3, v1

    move-object/from16 p5, v2

    move-object/from16 p0, v4

    move-object/from16 p1, v14

    move-object/from16 p4, v50

    .line 30
    invoke-direct/range {p0 .. p5}, Lrlz;-><init>(Lrmg;ILandroid/content/res/Configuration;Landroid/window/InputTransferToken;Lrmf;)V

    move-object/from16 v0, p0

    const-string v1, "RenderRemoteSurfaceViewNotification$Companion.notifyRender->NotificationCenter.notify"

    .line 31
    invoke-static {v1}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 32
    :try_start_1
    invoke-virtual {v3, v0}, Lqpm;->k(Lqph;)Z
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 33
    invoke-static {}, Landroid/os/Trace;->endSection()V

    goto :goto_14

    :catchall_0
    move-exception v0

    invoke-static {}, Landroid/os/Trace;->endSection()V

    throw v0

    :catchall_1
    move-exception v0

    move-object v1, v0

    .line 34
    :try_start_2
    throw v1
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_2

    :catchall_2
    move-exception v0

    invoke-static {v3, v1}, Lzws;->w(Ljava/lang/AutoCloseable;Ljava/lang/Throwable;)V

    throw v0

    .line 35
    :cond_15
    sget-object v0, Lrnr;->a:Lxhg;

    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    move-result-object v0

    const/16 v1, 0x94

    .line 36
    invoke-interface {v0, v13, v12, v1, v15}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    move-result-object v0

    check-cast v0, Lxhd;

    const-string v1, "Invalid viewSize: %s"

    move-object/from16 v2, p8

    invoke-interface {v0, v1, v2}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    :goto_14
    return-void
.end method


# virtual methods
.method public final a()V
    .locals 2

    .line 1
    iget-object v0, p0, Lrnr;->d:Ltqv;

    .line 2
    .line 3
    invoke-virtual {p0, v0}, Lrnr;->b(Ltqv;)V

    .line 4
    .line 5
    .line 6
    const/4 v0, 0x0

    .line 7
    iput-object v0, p0, Lrnr;->d:Ltqv;

    .line 8
    .line 9
    iget-object v1, p0, Lrnr;->e:Ltqv;

    .line 10
    .line 11
    invoke-virtual {p0, v1}, Lrnr;->b(Ltqv;)V

    .line 12
    .line 13
    .line 14
    iput-object v0, p0, Lrnr;->e:Ltqv;

    .line 15
    .line 16
    return-void
.end method

.method public final b(Ltqv;)V
    .locals 2

    .line 1
    if-eqz p1, :cond_0

    .line 2
    .line 3
    iget-object p0, p0, Lrnr;->b:Lqxf;

    .line 4
    .line 5
    const/4 v0, 0x0

    .line 6
    const/4 v1, 0x0

    .line 7
    invoke-interface {p0, p1, v1, v0}, Lqxf;->i(Landroid/view/View;Landroid/animation/Animator;Z)V

    .line 8
    .line 9
    .line 10
    invoke-virtual {p1, v1}, Ltqv;->e(Lacxh;)V

    .line 11
    .line 12
    .line 13
    :cond_0
    return-void
.end method
