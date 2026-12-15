.class public final Lvjf;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lcdh;


# static fields
.field public static final a:Lxhg;

.field public static final b:Lj$/time/Duration;


# instance fields
.field public c:Landroid/view/TextureView;

.field public d:Ljava/nio/ByteBuffer;

.field public final e:Lvix;

.field public final f:Lviq;

.field public final g:Lvis;

.field public final h:Lvim;

.field public final i:Ljava/util/concurrent/ExecutorService;

.field public final j:Ljava/util/concurrent/Executor;

.field public final k:Ljava/util/concurrent/Executor;

.field public l:Z

.field public m:Ljava/lang/Runnable;

.field public volatile n:I

.field public o:Lvin;

.field public p:Ljava/util/function/Supplier;

.field public q:Lycb;

.field public r:Ljava/lang/Runnable;

.field public volatile s:Z

.field public t:Landroid/content/Context;

.field public final u:Z

.field public final v:Lcdc;

.field public w:Laaqm;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    const-string v0, "com/google/android/libraries/signlanguage/SignLanguageClient"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lvjf;->a:Lxhg;

    .line 8
    .line 9
    const-wide/16 v0, 0x42

    .line 10
    .line 11
    invoke-static {v0, v1}, Lj$/time/Duration;->ofMillis(J)Lj$/time/Duration;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    sput-object v0, Lvjf;->b:Lj$/time/Duration;

    .line 16
    .line 17
    const-string v0, "mediapipe_jni"

    .line 18
    .line 19
    invoke-static {v0}, Ljava/lang/System;->loadLibrary(Ljava/lang/String;)V

    .line 20
    .line 21
    .line 22
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Ljava/util/function/Consumer;Lvqp;Ljava/util/concurrent/Executor;Ljava/util/concurrent/Executor;Ljava/util/concurrent/ExecutorService;Ljava/util/concurrent/Executor;Lvjg;)V
    .locals 18

    move-object/from16 v0, p0

    move-object/from16 v1, p1

    move-object/from16 v2, p6

    move-object/from16 v3, p8

    .line 1
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    new-instance v4, Lcdc;

    invoke-direct {v4, v0}, Lcdc;-><init>(Lcdh;)V

    iput-object v4, v0, Lvjf;->v:Lcdc;

    new-instance v4, Lonv;

    const/16 v5, 0xc

    invoke-direct {v4, v5}, Lonv;-><init>(I)V

    iput-object v4, v0, Lvjf;->p:Ljava/util/function/Supplier;

    iput-object v1, v0, Lvjf;->t:Landroid/content/Context;

    new-instance v4, Lvix;

    iget-object v7, v3, Lvjg;->d:Ljava/lang/String;

    move-object/from16 v6, p2

    move-object/from16 v5, p3

    move-object/from16 v8, p4

    move-object/from16 v9, p5

    .line 2
    invoke-direct/range {v4 .. v9}, Lvix;-><init>(Lvqp;Ljava/util/function/Consumer;Ljava/lang/String;Ljava/util/concurrent/Executor;Ljava/util/concurrent/Executor;)V

    iput-object v4, v0, Lvjf;->e:Lvix;

    .line 3
    new-instance v5, Lviq;

    .line 4
    invoke-static {v1}, Lbkj;->e(Landroid/content/Context;)Ljava/util/concurrent/Executor;

    move-result-object v6

    iget-object v7, v3, Lvjg;->a:Landroid/util/Size;

    .line 5
    invoke-virtual {v7}, Landroid/util/Size;->getWidth()I

    move-result v7

    int-to-float v7, v7

    iget-object v8, v3, Lvjg;->a:Landroid/util/Size;

    .line 6
    invoke-virtual {v8}, Landroid/util/Size;->getHeight()I

    move-result v8

    int-to-float v8, v8

    div-float/2addr v7, v8

    invoke-direct {v5, v6, v4, v7}, Lviq;-><init>(Ljava/util/concurrent/Executor;Lvix;F)V

    iput-object v5, v0, Lvjf;->f:Lviq;

    .line 7
    invoke-static {v5}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    new-instance v6, Lviy;

    const/4 v7, 0x3

    invoke-direct {v6, v5, v7}, Lviy;-><init>(Ljava/lang/Object;I)V

    iput-object v6, v4, Lvix;->n:Ljava/lang/Runnable;

    .line 8
    invoke-static {v5}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    new-instance v6, Lviy;

    const/4 v8, 0x1

    invoke-direct {v6, v5, v8}, Lviy;-><init>(Ljava/lang/Object;I)V

    iput-object v6, v4, Lvix;->o:Ljava/lang/Runnable;

    new-instance v4, Lvis;

    new-instance v6, Lviy;

    const/4 v9, 0x0

    .line 9
    invoke-direct {v6, v0, v9}, Lviy;-><init>(Ljava/lang/Object;I)V

    invoke-direct {v4, v5, v6}, Lvis;-><init>(Lviq;Ljava/lang/Runnable;)V

    iput-object v4, v0, Lvjf;->g:Lvis;

    iget-boolean v5, v3, Lvjg;->b:Z

    iget-object v6, v3, Lvjg;->c:Ljava/lang/String;

    iput-boolean v5, v4, Lvis;->f:Z

    .line 10
    invoke-static {v1}, Lcom/google/mediapipe/framework/AndroidAssetUtil;->b(Landroid/content/Context;)V

    .line 11
    sget-object v10, Lyqa;->a:Lyqa;

    .line 12
    invoke-virtual {v10}, Laaxe;->n()Laawz;

    move-result-object v10

    .line 13
    sget-object v11, Lypz;->a:Lypz;

    .line 14
    invoke-virtual {v11}, Laaxe;->n()Laawz;

    move-result-object v12

    .line 15
    invoke-virtual {v12}, Laawz;->O()V

    iget-object v13, v12, Laawz;->b:Laaxe;

    .line 16
    check-cast v13, Lypz;

    const-string v14, "use_tpu"

    .line 17
    invoke-static {v14}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iget v15, v13, Lypz;->b:I

    or-int/2addr v15, v8

    iput v15, v13, Lypz;->b:I

    iput-object v14, v13, Lypz;->c:Ljava/lang/String;

    .line 18
    sget-object v13, Lypy;->a:Lypy;

    .line 19
    invoke-virtual {v13}, Laaxe;->n()Laawz;

    move-result-object v14

    .line 20
    invoke-virtual {v14}, Laawz;->O()V

    iget-object v15, v14, Laawz;->b:Laaxe;

    .line 21
    check-cast v15, Lypy;

    const/4 v7, 0x2

    iput v7, v15, Lypy;->b:I

    if-eq v8, v5, :cond_0

    const-wide/16 v16, 0x0

    goto :goto_0

    :cond_0
    const-wide/high16 v16, 0x3ff0000000000000L    # 1.0

    :goto_0
    move/from16 p3, v7

    .line 22
    invoke-static/range {v16 .. v17}, Ljava/lang/Double;->valueOf(D)Ljava/lang/Double;

    move-result-object v7

    iput-object v7, v15, Lypy;->c:Ljava/lang/Object;

    .line 23
    invoke-virtual {v12}, Laawz;->O()V

    iget-object v7, v12, Laawz;->b:Laaxe;

    .line 24
    check-cast v7, Lypz;

    invoke-virtual {v14}, Laawz;->J()Laaxe;

    move-result-object v14

    check-cast v14, Lypy;

    .line 25
    invoke-static {v14}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v14, v7, Lypz;->d:Lypy;

    iget v14, v7, Lypz;->b:I

    or-int/lit8 v14, v14, 0x2

    iput v14, v7, Lypz;->b:I

    .line 26
    invoke-virtual {v10, v12}, Laawz;->cc(Laawz;)V

    if-eqz v5, :cond_1

    invoke-virtual {v6}, Ljava/lang/String;->isEmpty()Z

    move-result v7

    if-nez v7, :cond_1

    .line 27
    invoke-virtual {v11}, Laaxe;->n()Laawz;

    move-result-object v7

    .line 28
    invoke-virtual {v7}, Laawz;->O()V

    iget-object v11, v7, Laawz;->b:Laaxe;

    .line 29
    check-cast v11, Lypz;

    const-string v12, "tpu_chip"

    .line 30
    invoke-static {v12}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iget v14, v11, Lypz;->b:I

    or-int/2addr v14, v8

    iput v14, v11, Lypz;->b:I

    iput-object v12, v11, Lypz;->c:Ljava/lang/String;

    .line 31
    invoke-virtual {v13}, Laaxe;->n()Laawz;

    move-result-object v11

    .line 32
    invoke-virtual {v11}, Laawz;->O()V

    iget-object v12, v11, Laawz;->b:Laaxe;

    .line 33
    check-cast v12, Lypy;

    .line 34
    invoke-static {v6}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput v8, v12, Lypy;->b:I

    iput-object v6, v12, Lypy;->c:Ljava/lang/Object;

    .line 35
    invoke-virtual {v7}, Laawz;->O()V

    iget-object v12, v7, Laawz;->b:Laaxe;

    .line 36
    check-cast v12, Lypz;

    invoke-virtual {v11}, Laawz;->J()Laaxe;

    move-result-object v11

    check-cast v11, Lypy;

    .line 37
    invoke-static {v11}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v11, v12, Lypz;->d:Lypy;

    iget v11, v12, Lypz;->b:I

    or-int/lit8 v11, v11, 0x2

    iput v11, v12, Lypz;->b:I

    .line 38
    invoke-virtual {v10, v7}, Laawz;->cc(Laawz;)V

    .line 39
    :cond_1
    invoke-virtual {v10}, Laawz;->J()Laaxe;

    move-result-object v7

    check-cast v7, Lyqa;

    iput-object v7, v4, Lvis;->m:Lyqa;

    .line 40
    invoke-virtual {v1}, Landroid/content/Context;->getAssets()Landroid/content/res/AssetManager;

    move-result-object v7

    invoke-static {v7}, Lcom/google/mediapipe/framework/AndroidAssetUtil;->a(Landroid/content/res/AssetManager;)[B

    move-result-object v7

    const-string v10, "MediapipeRunner.java"

    if-eqz v5, :cond_2

    sget-object v5, Lvis;->a:Lxhg;

    invoke-virtual {v5}, Lxgw;->b()Lxhu;

    move-result-object v5

    .line 41
    check-cast v5, Lxhd;

    const-string v11, "com/google/android/libraries/signlanguage/MediapipeRunner"

    const-string v12, "onCreate"

    const/16 v13, 0x62

    invoke-interface {v5, v11, v12, v13, v10}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    move-result-object v5

    check-cast v5, Lxhd;

    const-string v10, "MediapipeRunner initialized with TPU model (tpuChip=%s)"

    invoke-interface {v5, v10, v6}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    new-instance v5, Lzwi;

    iget-object v6, v4, Lvis;->m:Lyqa;

    .line 42
    invoke-direct {v5, v7, v6}, Lzwi;-><init>([BLyqa;)V

    iput-object v5, v4, Lvis;->g:Lzwi;

    iget-object v5, v4, Lvis;->g:Lzwi;

    new-instance v6, Lvir;

    invoke-direct {v6, v4, v8}, Lvir;-><init>(Lvis;I)V

    const-string v7, "look_and_sign_output"

    .line 43
    invoke-virtual {v5, v7, v6}, Lzwi;->a(Ljava/lang/String;Lcom/google/mediapipe/framework/PacketCallback;)V

    iget-object v5, v4, Lvis;->g:Lzwi;

    new-instance v6, Lvir;

    invoke-direct {v6, v4, v9}, Lvir;-><init>(Lvis;I)V

    const-string v7, "track_lost"

    .line 44
    invoke-virtual {v5, v7, v6}, Lzwi;->a(Ljava/lang/String;Lcom/google/mediapipe/framework/PacketCallback;)V

    iget-object v4, v4, Lvis;->i:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 45
    invoke-virtual {v4, v9}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    goto/16 :goto_1

    .line 46
    :cond_2
    sget-object v5, Lvis;->a:Lxhg;

    invoke-virtual {v5}, Lxgw;->b()Lxhu;

    move-result-object v5

    .line 47
    check-cast v5, Lxhd;

    const-string v6, "com/google/android/libraries/signlanguage/MediapipeRunner"

    const-string v11, "onCreate"

    const/16 v12, 0x69

    invoke-interface {v5, v6, v11, v12, v10}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    move-result-object v5

    check-cast v5, Lxhd;

    const-string v6, "MediapipeRunner initialized with GPU model"

    invoke-interface {v5, v6}, Lxhd;->t(Ljava/lang/String;)V

    new-instance v5, Lzwl;

    const/4 v6, 0x0

    .line 48
    invoke-direct {v5, v6}, Lzwl;-><init>(Ljava/lang/Object;)V

    iput-object v5, v4, Lvis;->e:Lzwl;

    new-instance v5, Lzwi;

    iget-object v6, v4, Lvis;->m:Lyqa;

    .line 49
    invoke-direct {v5, v7, v6}, Lzwi;-><init>([BLyqa;)V

    iput-object v5, v4, Lvis;->g:Lzwi;

    iget-object v5, v4, Lvis;->g:Lzwi;

    iget-object v6, v4, Lvis;->e:Lzwl;

    .line 50
    invoke-virtual {v6}, Lzwl;->a()J

    move-result-wide v6

    const-string v10, "input_video"

    iput-object v10, v5, Lzwi;->d:Ljava/lang/String;

    const-string v10, "output_video"

    iput-object v10, v5, Lzwi;->e:Ljava/lang/String;

    iget-object v10, v5, Lzwi;->b:Lcom/google/mediapipe/framework/Graph;

    .line 51
    invoke-virtual {v10, v6, v7}, Lcom/google/mediapipe/framework/Graph;->i(J)V

    iget-object v6, v5, Lzwi;->e:Ljava/lang/String;

    if-eqz v6, :cond_3

    iget-object v7, v5, Lzwi;->b:Lcom/google/mediapipe/framework/Graph;

    new-instance v10, Lvir;

    const/4 v11, 0x3

    .line 52
    invoke-direct {v10, v5, v11}, Lvir;-><init>(Lzwi;I)V

    invoke-virtual {v7, v6, v10}, Lcom/google/mediapipe/framework/Graph;->d(Ljava/lang/String;Lcom/google/mediapipe/framework/PacketCallback;)V

    iget-object v6, v5, Lzwi;->b:Lcom/google/mediapipe/framework/Graph;

    iget-object v7, v5, Lzwi;->e:Ljava/lang/String;

    .line 53
    invoke-virtual {v6, v7}, Lcom/google/mediapipe/framework/Graph;->b(Ljava/lang/String;)Lcom/google/mediapipe/framework/SurfaceOutput;

    move-result-object v6

    iput-object v6, v5, Lzwi;->f:Lcom/google/mediapipe/framework/SurfaceOutput;

    :cond_3
    iget-object v5, v4, Lvis;->g:Lzwi;

    iget-object v5, v5, Lzwi;->f:Lcom/google/mediapipe/framework/SurfaceOutput;

    iget-object v6, v5, Lcom/google/mediapipe/framework/SurfaceOutput;->a:Lcom/google/mediapipe/framework/Packet;

    invoke-virtual {v6}, Lcom/google/mediapipe/framework/Packet;->getNativeHandle()J

    move-result-wide v6

    .line 54
    invoke-virtual {v5, v6, v7, v8}, Lcom/google/mediapipe/framework/SurfaceOutput;->nativeSetFlipY(JZ)V

    iget-object v5, v4, Lvis;->g:Lzwi;

    new-instance v6, Lvir;

    invoke-direct {v6, v4, v8}, Lvir;-><init>(Lvis;I)V

    const-string v7, "look_and_sign_output"

    .line 55
    invoke-virtual {v5, v7, v6}, Lzwi;->a(Ljava/lang/String;Lcom/google/mediapipe/framework/PacketCallback;)V

    iget-object v5, v4, Lvis;->g:Lzwi;

    new-instance v6, Lvir;

    invoke-direct {v6, v4, v9}, Lvir;-><init>(Lvis;I)V

    const-string v7, "track_lost"

    .line 56
    invoke-virtual {v5, v7, v6}, Lzwi;->a(Ljava/lang/String;Lcom/google/mediapipe/framework/PacketCallback;)V

    iget-object v5, v4, Lvis;->g:Lzwi;

    new-instance v6, Lvir;

    move/from16 v7, p3

    invoke-direct {v6, v4, v7}, Lvir;-><init>(Lvis;I)V

    const-string v7, "output_video"

    .line 57
    invoke-virtual {v5, v7, v6}, Lzwi;->a(Ljava/lang/String;Lcom/google/mediapipe/framework/PacketCallback;)V

    iget-object v4, v4, Lvis;->g:Lzwi;

    iget-object v5, v4, Lzwi;->g:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 58
    invoke-virtual {v5}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    move-result v5

    xor-int/2addr v5, v8

    const-string v6, "setMaxFramesInFlight must be called before the graph is started"

    .line 59
    invoke-static {v5, v6}, Lwcs;->bu(ZLjava/lang/Object;)V

    .line 60
    monitor-enter v4

    :try_start_0
    iput v9, v4, Lzwi;->i:I

    .line 61
    monitor-exit v4
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 62
    :goto_1
    iget-boolean v4, v3, Lvjg;->b:Z

    iput-boolean v4, v0, Lvjf;->u:Z

    iput-object v2, v0, Lvjf;->i:Ljava/util/concurrent/ExecutorService;

    move-object/from16 v4, p5

    iput-object v4, v0, Lvjf;->j:Ljava/util/concurrent/Executor;

    move-object/from16 v4, p7

    iput-object v4, v0, Lvjf;->k:Ljava/util/concurrent/Executor;

    new-instance v4, Lvim;

    iget-object v3, v3, Lvjg;->a:Landroid/util/Size;

    .line 63
    invoke-direct {v4, v1, v0, v2, v3}, Lvim;-><init>(Landroid/content/Context;Lcdh;Ljava/util/concurrent/ExecutorService;Landroid/util/Size;)V

    iput-object v4, v0, Lvjf;->h:Lvim;

    .line 64
    invoke-virtual {v0, v8}, Lvjf;->e(Z)V

    .line 65
    invoke-virtual {v0, v8}, Lvjf;->f(Z)V

    .line 66
    invoke-virtual {v0, v9}, Lvjf;->c(Z)V

    return-void

    .line 67
    :goto_2
    :try_start_1
    monitor-exit v4
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    throw v0

    :catchall_0
    move-exception v0

    goto :goto_2
.end method


# virtual methods
.method public final M()Lcdc;
    .locals 0

    .line 1
    iget-object p0, p0, Lvjf;->v:Lcdc;

    .line 2
    .line 3
    return-object p0
.end method

.method public final a()V
    .locals 4

    .line 1
    iget-boolean v0, p0, Lvjf;->s:Z

    .line 2
    .line 3
    if-nez v0, :cond_4

    .line 4
    .line 5
    iget-object v0, p0, Lvjf;->e:Lvix;

    .line 6
    .line 7
    sget-object v1, Labmd;->h:Labmd;

    .line 8
    .line 9
    invoke-virtual {v0, v1}, Lvix;->b(Labmd;)V

    .line 10
    .line 11
    .line 12
    iget-object v1, p0, Lvjf;->g:Lvis;

    .line 13
    .line 14
    const/4 v2, 0x0

    .line 15
    invoke-virtual {v1, v2}, Lvis;->f(Z)V

    .line 16
    .line 17
    .line 18
    iput-boolean v2, p0, Lvjf;->l:Z

    .line 19
    .line 20
    iget-object v1, p0, Lvjf;->f:Lviq;

    .line 21
    .line 22
    invoke-virtual {v1}, Lviq;->d()V

    .line 23
    .line 24
    .line 25
    iget-object v1, p0, Lvjf;->w:Laaqm;

    .line 26
    .line 27
    const/4 v3, 0x0

    .line 28
    if-eqz v1, :cond_0

    .line 29
    .line 30
    invoke-virtual {v1}, Laaqm;->a()V

    .line 31
    .line 32
    .line 33
    iput-object v3, p0, Lvjf;->w:Laaqm;

    .line 34
    .line 35
    :cond_0
    iput-object v3, v0, Lvix;->b:Lvin;

    .line 36
    .line 37
    iput-object v3, p0, Lvjf;->o:Lvin;

    .line 38
    .line 39
    iput-object v3, p0, Lvjf;->d:Ljava/nio/ByteBuffer;

    .line 40
    .line 41
    iget-object v0, p0, Lvjf;->q:Lycb;

    .line 42
    .line 43
    if-eqz v0, :cond_1

    .line 44
    .line 45
    invoke-interface {v0, v2}, Lycb;->cancel(Z)Z

    .line 46
    .line 47
    .line 48
    iput-object v3, p0, Lvjf;->q:Lycb;

    .line 49
    .line 50
    :cond_1
    iget-object v0, p0, Lvjf;->h:Lvim;

    .line 51
    .line 52
    if-eqz v0, :cond_2

    .line 53
    .line 54
    iget-object v1, v0, Lvim;->h:Layk;

    .line 55
    .line 56
    if-eqz v1, :cond_2

    .line 57
    .line 58
    invoke-virtual {v1}, Layk;->c()V

    .line 59
    .line 60
    .line 61
    iput-object v3, v0, Lvim;->i:Lalq;

    .line 62
    .line 63
    iput-object v3, v0, Lvim;->h:Layk;

    .line 64
    .line 65
    :cond_2
    iget-object p0, p0, Lvjf;->v:Lcdc;

    .line 66
    .line 67
    iget-object v0, p0, Lcdc;->c:Lcdb;

    .line 68
    .line 69
    sget-object v1, Lcdb;->c:Lcdb;

    .line 70
    .line 71
    invoke-virtual {v0, v1}, Lcdb;->a(Lcdb;)Z

    .line 72
    .line 73
    .line 74
    move-result v0

    .line 75
    if-eqz v0, :cond_3

    .line 76
    .line 77
    invoke-virtual {p0, v1}, Lcdc;->d(Lcdb;)V

    .line 78
    .line 79
    .line 80
    :cond_3
    sget-object p0, Lvjf;->a:Lxhg;

    .line 81
    .line 82
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 83
    .line 84
    .line 85
    move-result-object p0

    .line 86
    check-cast p0, Lxhd;

    .line 87
    .line 88
    const/16 v0, 0x226

    .line 89
    .line 90
    const-string v1, "SignLanguageClient.java"

    .line 91
    .line 92
    const-string v2, "com/google/android/libraries/signlanguage/SignLanguageClient"

    .line 93
    .line 94
    const-string v3, "deactivate"

    .line 95
    .line 96
    invoke-interface {p0, v2, v3, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 97
    .line 98
    .line 99
    move-result-object p0

    .line 100
    check-cast p0, Lxhd;

    .line 101
    .line 102
    const-string v0, "SignLanguageClient: deactivated"

    .line 103
    .line 104
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 105
    .line 106
    .line 107
    :cond_4
    return-void
.end method

.method public final b(Lanq;Landroid/graphics/SurfaceTexture;Landroid/util/Size;)V
    .locals 1

    .line 1
    invoke-virtual {p3}, Landroid/util/Size;->getWidth()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    invoke-virtual {p3}, Landroid/util/Size;->getHeight()I

    .line 6
    .line 7
    .line 8
    move-result p3

    .line 9
    invoke-virtual {p2, v0, p3}, Landroid/graphics/SurfaceTexture;->setDefaultBufferSize(II)V

    .line 10
    .line 11
    .line 12
    new-instance p3, Landroid/view/Surface;

    .line 13
    .line 14
    invoke-direct {p3, p2}, Landroid/view/Surface;-><init>(Landroid/graphics/SurfaceTexture;)V

    .line 15
    .line 16
    .line 17
    new-instance p2, Lgw;

    .line 18
    .line 19
    const/16 v0, 0xc

    .line 20
    .line 21
    invoke-direct {p2, p3, v0}, Lgw;-><init>(Ljava/lang/Object;I)V

    .line 22
    .line 23
    .line 24
    iget-object p0, p0, Lvjf;->k:Ljava/util/concurrent/Executor;

    .line 25
    .line 26
    invoke-virtual {p1, p3, p0, p2}, Lanq;->c(Landroid/view/Surface;Ljava/util/concurrent/Executor;Lbmr;)V

    .line 27
    .line 28
    .line 29
    return-void
.end method

.method public final c(Z)V
    .locals 0

    .line 1
    iget-object p0, p0, Lvjf;->e:Lvix;

    .line 2
    .line 3
    iput-boolean p1, p0, Lvix;->m:Z

    .line 4
    .line 5
    return-void
.end method

.method public final d(Ljava/lang/String;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lvjf;->f:Lviq;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Lviq;->h(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final e(Z)V
    .locals 0

    .line 1
    iget-object p0, p0, Lvjf;->f:Lviq;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Lviq;->i(Z)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final f(Z)V
    .locals 0

    .line 1
    iget-object p0, p0, Lvjf;->f:Lviq;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Lviq;->j(Z)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final g()V
    .locals 2

    .line 1
    iget-boolean v0, p0, Lvjf;->l:Z

    .line 2
    .line 3
    xor-int/lit8 v1, v0, 0x1

    .line 4
    .line 5
    iput-boolean v1, p0, Lvjf;->l:Z

    .line 6
    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    iget-object p0, p0, Lvjf;->f:Lviq;

    .line 10
    .line 11
    invoke-virtual {p0}, Lviq;->k()V

    .line 12
    .line 13
    .line 14
    :cond_0
    return-void
.end method
