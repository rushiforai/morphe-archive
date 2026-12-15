.class public final Laby;
.super Landroid/hardware/camera2/CameraDevice$StateCallback;
.source "PG"


# instance fields
.field public final a:Ljava/lang/String;

.field public final b:Ljava/util/concurrent/CountDownLatch;

.field public final c:Ladjd;

.field private final d:Lzk;

.field private final e:I

.field private final f:J

.field private final g:Ladm;

.field private final h:Laef;

.field private final i:Laeh;

.field private final j:Landroid/hardware/camera2/CameraDevice$StateCallback;

.field private final k:I

.field private final l:Ljava/lang/Object;

.field private m:Z

.field private n:Labv;

.field private o:Z

.field private final p:J

.field private q:Lagx;

.field private final r:Lte;

.field private final s:Lzpm;

.field private final t:Laxn;

.field private final u:Lmbk;


# direct methods
.method public constructor <init>(Ljava/lang/String;Lzk;IJLagq;Laxn;Ladm;Laef;Laeh;Lzpm;Lmbk;Landroid/hardware/camera2/CameraDevice$StateCallback;Lte;)V
    .locals 1

    const-string v0, "cameraId"

    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v0, "metadata"

    invoke-static {p2, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v0, "timeSource"

    invoke-static {p6, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    const-string p6, "cameraErrorListener"

    invoke-static {p7, p6}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    const-string p6, "camera2DeviceCloser"

    invoke-static {p8, p6}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    const-string p6, "camera2Quirks"

    invoke-static {p9, p6}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    const-string p6, "camera2SystemState"

    invoke-static {p10, p6}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    const-string p6, "threads"

    invoke-static {p11, p6}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    const-string p6, "audioRestrictionController"

    invoke-static {p12, p6}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 1
    invoke-direct {p0}, Landroid/hardware/camera2/CameraDevice$StateCallback;-><init>()V

    iput-object p1, p0, Laby;->a:Ljava/lang/String;

    iput-object p2, p0, Laby;->d:Lzk;

    iput p3, p0, Laby;->e:I

    iput-wide p4, p0, Laby;->f:J

    iput-object p7, p0, Laby;->t:Laxn;

    iput-object p8, p0, Laby;->g:Ladm;

    iput-object p9, p0, Laby;->h:Laef;

    iput-object p10, p0, Laby;->i:Laeh;

    iput-object p11, p0, Laby;->s:Lzpm;

    iput-object p12, p0, Laby;->u:Lmbk;

    iput-object p13, p0, Laby;->j:Landroid/hardware/camera2/CameraDevice$StateCallback;

    iput-object p14, p0, Laby;->r:Lte;

    .line 2
    sget-object p2, Lafz;->b:Ladbe;

    invoke-virtual {p2}, Ladbe;->c()I

    move-result p2

    iput p2, p0, Laby;->k:I

    new-instance p2, Ljava/lang/Object;

    invoke-direct {p2}, Ljava/lang/Object;-><init>()V

    iput-object p2, p0, Laby;->l:Ljava/lang/Object;

    new-instance p2, Ljava/util/concurrent/CountDownLatch;

    const/4 p6, 0x1

    .line 3
    invoke-direct {p2, p6}, Ljava/util/concurrent/CountDownLatch;-><init>(I)V

    iput-object p2, p0, Laby;->b:Ljava/util/concurrent/CountDownLatch;

    sget-object p2, Laev;->a:Laev;

    .line 4
    invoke-static {p2}, Ladje;->a(Ljava/lang/Object;)Ladjd;

    move-result-object p2

    iput-object p2, p0, Laby;->c:Ladjd;

    invoke-static {p1}, Laju;->a(Ljava/lang/String;)Ljava/lang/String;

    move-result-object p1

    const-string p2, "CXCP"

    const-string p7, "Opening "

    invoke-virtual {p7, p1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    move-result-object p1

    .line 5
    invoke-static {p2, p1}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I

    if-eq p3, p6, :cond_0

    .line 6
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtimeNanos()J

    move-result-wide p4

    .line 7
    :cond_0
    iput-wide p4, p0, Laby;->p:J

    return-void
.end method

.method private final e(Labv;)Laem;
    .locals 14

    .line 1
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtimeNanos()J

    .line 2
    .line 3
    .line 4
    move-result-wide v0

    .line 5
    iget-object v2, p0, Laby;->q:Lagx;

    .line 6
    .line 7
    const/4 v3, 0x0

    .line 8
    if-eqz v2, :cond_0

    .line 9
    .line 10
    iget-wide v4, p0, Laby;->f:J

    .line 11
    .line 12
    sget v6, Ladba;->b:I

    .line 13
    .line 14
    iget-wide v6, v2, Lagx;->a:J

    .line 15
    .line 16
    sub-long/2addr v6, v4

    .line 17
    sget-object v4, Ladbc;->a:Ladbc;

    .line 18
    .line 19
    invoke-static {v6, v7, v4}, Lacyo;->N(JLadbc;)J

    .line 20
    .line 21
    .line 22
    move-result-wide v4

    .line 23
    new-instance v6, Ladba;

    .line 24
    .line 25
    invoke-direct {v6, v4, v5}, Ladba;-><init>(J)V

    .line 26
    .line 27
    .line 28
    iget-wide v4, p0, Laby;->p:J

    .line 29
    .line 30
    sget v7, Ladba;->b:I

    .line 31
    .line 32
    iget-wide v7, v2, Lagx;->a:J

    .line 33
    .line 34
    sub-long/2addr v7, v4

    .line 35
    sget-object v4, Ladbc;->a:Ladbc;

    .line 36
    .line 37
    invoke-static {v7, v8, v4}, Lacyo;->N(JLadbc;)J

    .line 38
    .line 39
    .line 40
    move-result-wide v4

    .line 41
    new-instance v7, Ladba;

    .line 42
    .line 43
    invoke-direct {v7, v4, v5}, Ladba;-><init>(J)V

    .line 44
    .line 45
    .line 46
    move-object v8, v6

    .line 47
    move-object v10, v7

    .line 48
    goto :goto_0

    .line 49
    :cond_0
    move-object v8, v3

    .line 50
    move-object v10, v8

    .line 51
    :goto_0
    iget-wide v4, p1, Labv;->a:J

    .line 52
    .line 53
    if-nez v2, :cond_1

    .line 54
    .line 55
    move-object v11, v3

    .line 56
    goto :goto_1

    .line 57
    :cond_1
    sget v3, Ladba;->b:I

    .line 58
    .line 59
    iget-wide v2, v2, Lagx;->a:J

    .line 60
    .line 61
    sub-long v2, v4, v2

    .line 62
    .line 63
    sget-object v6, Ladbc;->a:Ladbc;

    .line 64
    .line 65
    invoke-static {v2, v3, v6}, Lacyo;->N(JLadbc;)J

    .line 66
    .line 67
    .line 68
    move-result-wide v2

    .line 69
    new-instance v6, Ladba;

    .line 70
    .line 71
    invoke-direct {v6, v2, v3}, Ladba;-><init>(J)V

    .line 72
    .line 73
    .line 74
    move-object v11, v6

    .line 75
    :goto_1
    sget v2, Ladba;->b:I

    .line 76
    .line 77
    sub-long/2addr v0, v4

    .line 78
    sget-object v2, Ladbc;->a:Ladbc;

    .line 79
    .line 80
    invoke-static {v0, v1, v2}, Lacyo;->N(JLadbc;)J

    .line 81
    .line 82
    .line 83
    move-result-wide v0

    .line 84
    iget-object v5, p0, Laby;->a:Ljava/lang/String;

    .line 85
    .line 86
    iget v6, p1, Labv;->d:I

    .line 87
    .line 88
    iget p0, p0, Laby;->e:I

    .line 89
    .line 90
    iget-object v13, p1, Labv;->b:Lza;

    .line 91
    .line 92
    iget-object v9, p1, Labv;->c:Ljava/lang/Throwable;

    .line 93
    .line 94
    new-instance v4, Laem;

    .line 95
    .line 96
    add-int/lit8 p0, p0, -0x1

    .line 97
    .line 98
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 99
    .line 100
    .line 101
    move-result-object v7

    .line 102
    new-instance v12, Ladba;

    .line 103
    .line 104
    invoke-direct {v12, v0, v1}, Ladba;-><init>(J)V

    .line 105
    .line 106
    .line 107
    invoke-direct/range {v4 .. v13}, Laem;-><init>(Ljava/lang/String;ILjava/lang/Integer;Ladba;Ljava/lang/Throwable;Ladba;Ladba;Ladba;Lza;)V

    .line 108
    .line 109
    .line 110
    return-object v4
.end method

.method private static final f(Laef;Ljava/lang/String;Lza;)Z
    .locals 2

    .line 1
    const-string v0, "cameraId"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-object v0, p0, Laef;->d:Ljz;

    .line 7
    .line 8
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 9
    .line 10
    const/16 v1, 0x1d

    .line 11
    .line 12
    if-ge v0, v1, :cond_0

    .line 13
    .line 14
    sget-object v0, Lzk;->a:Lzj;

    .line 15
    .line 16
    iget-object p0, p0, Laef;->c:Lzpm;

    .line 17
    .line 18
    invoke-virtual {p0, p1}, Lzpm;->f(Ljava/lang/String;)Lzk;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    invoke-virtual {v0, p0}, Lzj;->d(Lzk;)Z

    .line 23
    .line 24
    .line 25
    move-result p0

    .line 26
    if-eqz p0, :cond_0

    .line 27
    .line 28
    if-nez p2, :cond_0

    .line 29
    .line 30
    const/4 p0, 0x1

    .line 31
    goto :goto_0

    .line 32
    :cond_0
    const/4 p0, 0x0

    .line 33
    :goto_0
    return p0
.end method


# virtual methods
.method public final a(Lacvx;)Ljava/lang/Object;
    .locals 5

    .line 1
    instance-of v0, p1, Labw;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    move-object v0, p1

    .line 6
    check-cast v0, Labw;

    .line 7
    .line 8
    iget v1, v0, Labw;->c:I

    .line 9
    .line 10
    const/high16 v2, -0x80000000

    .line 11
    .line 12
    and-int v3, v1, v2

    .line 13
    .line 14
    if-eqz v3, :cond_0

    .line 15
    .line 16
    sub-int/2addr v1, v2

    .line 17
    iput v1, v0, Labw;->c:I

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    new-instance v0, Labw;

    .line 21
    .line 22
    invoke-direct {v0, p0, p1}, Labw;-><init>(Laby;Lacvx;)V

    .line 23
    .line 24
    .line 25
    :goto_0
    iget-object p1, v0, Labw;->a:Ljava/lang/Object;

    .line 26
    .line 27
    sget-object v1, Lacwf;->a:Lacwf;

    .line 28
    .line 29
    iget v2, v0, Labw;->c:I

    .line 30
    .line 31
    const/4 v3, 0x1

    .line 32
    if-eqz v2, :cond_2

    .line 33
    .line 34
    if-ne v2, v3, :cond_1

    .line 35
    .line 36
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 37
    .line 38
    .line 39
    goto :goto_1

    .line 40
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 41
    .line 42
    const-string p1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 43
    .line 44
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 45
    .line 46
    .line 47
    throw p0

    .line 48
    :cond_2
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 49
    .line 50
    .line 51
    iget-object p0, p0, Laby;->c:Ladjd;

    .line 52
    .line 53
    new-instance p1, Labx;

    .line 54
    .line 55
    const/4 v2, 0x0

    .line 56
    const/4 v4, 0x0

    .line 57
    invoke-direct {p1, v2, v4}, Labx;-><init>(Lacvx;I)V

    .line 58
    .line 59
    .line 60
    iput v3, v0, Labw;->c:I

    .line 61
    .line 62
    invoke-static {p0, p1, v0}, Lacyo;->aG(Ladhd;Lacxw;Lacvx;)Ljava/lang/Object;

    .line 63
    .line 64
    .line 65
    move-result-object p0

    .line 66
    if-eq p0, v1, :cond_3

    .line 67
    .line 68
    :goto_1
    sget-object v1, Lactx;->a:Lactx;

    .line 69
    .line 70
    :cond_3
    return-object v1
.end method

.method public final b()V
    .locals 5

    .line 1
    iget-object v0, p0, Laby;->c:Ladjd;

    .line 2
    .line 3
    invoke-virtual {v0}, Ladjd;->c()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Lagq;

    .line 8
    .line 9
    instance-of v1, v0, Laeo;

    .line 10
    .line 11
    const/4 v2, 0x0

    .line 12
    if-eqz v1, :cond_0

    .line 13
    .line 14
    check-cast v0, Laeo;

    .line 15
    .line 16
    iget-object v0, v0, Laeo;->a:Laek;

    .line 17
    .line 18
    goto :goto_0

    .line 19
    :cond_0
    move-object v0, v2

    .line 20
    :goto_0
    if-eqz v0, :cond_1

    .line 21
    .line 22
    const-class v1, Landroid/hardware/camera2/CameraDevice;

    .line 23
    .line 24
    invoke-interface {v0, v1}, Lakd;->k(Ljava/lang/Class;)Ljava/lang/Object;

    .line 25
    .line 26
    .line 27
    move-result-object v0

    .line 28
    check-cast v0, Landroid/hardware/camera2/CameraDevice;

    .line 29
    .line 30
    goto :goto_1

    .line 31
    :cond_1
    move-object v0, v2

    .line 32
    :goto_1
    new-instance v1, Labv;

    .line 33
    .line 34
    const/4 v3, 0x1

    .line 35
    const/16 v4, 0xe

    .line 36
    .line 37
    invoke-direct {v1, v3, v2, v2, v4}, Labv;-><init>(ILza;Ljava/lang/Throwable;I)V

    .line 38
    .line 39
    .line 40
    invoke-virtual {p0, v0, v1}, Laby;->c(Landroid/hardware/camera2/CameraDevice;Labv;)V

    .line 41
    .line 42
    .line 43
    return-void
.end method

.method public final c(Landroid/hardware/camera2/CameraDevice;Labv;)V
    .locals 11

    .line 1
    iget-object v0, p0, Laby;->c:Ladjd;

    .line 2
    .line 3
    invoke-virtual {v0}, Ladjd;->c()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Lagq;

    .line 8
    .line 9
    instance-of v1, v0, Laeo;

    .line 10
    .line 11
    const/4 v2, 0x0

    .line 12
    if-eqz v1, :cond_0

    .line 13
    .line 14
    check-cast v0, Laeo;

    .line 15
    .line 16
    iget-object v0, v0, Laeo;->a:Laek;

    .line 17
    .line 18
    move-object v4, v0

    .line 19
    goto :goto_0

    .line 20
    :cond_0
    move-object v4, v2

    .line 21
    :goto_0
    iget-object v1, p0, Laby;->l:Ljava/lang/Object;

    .line 22
    .line 23
    monitor-enter v1

    .line 24
    :try_start_0
    iget-object v0, p0, Laby;->n:Labv;

    .line 25
    .line 26
    if-nez v0, :cond_1

    .line 27
    .line 28
    iput-object p2, p0, Laby;->n:Labv;

    .line 29
    .line 30
    iget-boolean v0, p0, Laby;->m:Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 31
    .line 32
    if-eqz v0, :cond_2

    .line 33
    .line 34
    :cond_1
    move-object p2, v2

    .line 35
    :cond_2
    monitor-exit v1

    .line 36
    if-eqz p2, :cond_7

    .line 37
    .line 38
    iget-object v0, p2, Labv;->b:Lza;

    .line 39
    .line 40
    const/4 v1, 0x0

    .line 41
    if-eqz v0, :cond_3

    .line 42
    .line 43
    iget v2, p2, Labv;->d:I

    .line 44
    .line 45
    const/4 v3, 0x6

    .line 46
    if-eq v2, v3, :cond_3

    .line 47
    .line 48
    iget-object v2, p0, Laby;->t:Laxn;

    .line 49
    .line 50
    iget-object v3, p0, Laby;->a:Ljava/lang/String;

    .line 51
    .line 52
    iget v5, v0, Lza;->a:I

    .line 53
    .line 54
    invoke-virtual {v2, v3, v5, v1}, Laxn;->n(Ljava/lang/String;IZ)V

    .line 55
    .line 56
    .line 57
    :cond_3
    iget-object v2, p0, Laby;->c:Ladjd;

    .line 58
    .line 59
    new-instance v3, Laen;

    .line 60
    .line 61
    invoke-direct {v3, v0}, Laen;-><init>(Lza;)V

    .line 62
    .line 63
    .line 64
    invoke-virtual {v2, v3}, Ladjd;->e(Ljava/lang/Object;)V

    .line 65
    .line 66
    .line 67
    iget v2, p2, Labv;->d:I

    .line 68
    .line 69
    const/4 v3, 0x3

    .line 70
    if-eq v2, v3, :cond_6

    .line 71
    .line 72
    iget-object v2, p0, Laby;->h:Laef;

    .line 73
    .line 74
    iget-object v3, p0, Laby;->a:Ljava/lang/String;

    .line 75
    .line 76
    invoke-static {v2, v3, v0}, Laby;->f(Laef;Ljava/lang/String;Lza;)Z

    .line 77
    .line 78
    .line 79
    move-result v0

    .line 80
    const/4 v5, 0x1

    .line 81
    if-eqz v0, :cond_4

    .line 82
    .line 83
    invoke-virtual {v2, v3}, Laef;->a(Ljava/lang/String;)Z

    .line 84
    .line 85
    .line 86
    move-result v0

    .line 87
    if-eqz v0, :cond_4

    .line 88
    .line 89
    move v8, v5

    .line 90
    goto :goto_1

    .line 91
    :cond_4
    move v8, v1

    .line 92
    :goto_1
    if-eqz v8, :cond_5

    .line 93
    .line 94
    iget-object v1, p0, Laby;->l:Ljava/lang/Object;

    .line 95
    .line 96
    monitor-enter v1

    .line 97
    :try_start_1
    iput-boolean v5, p0, Laby;->o:Z
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 98
    .line 99
    monitor-exit v1

    .line 100
    goto :goto_2

    .line 101
    :catchall_0
    move-exception v0

    .line 102
    move-object p0, v0

    .line 103
    monitor-exit v1

    .line 104
    throw p0

    .line 105
    :cond_5
    :goto_2
    iget-object v3, p0, Laby;->g:Ladm;

    .line 106
    .line 107
    iget-object v7, p0, Laby;->u:Lmbk;

    .line 108
    .line 109
    iget-object v0, p0, Laby;->h:Laef;

    .line 110
    .line 111
    iget-object v1, p0, Laby;->a:Ljava/lang/String;

    .line 112
    .line 113
    iget-object v2, p2, Labv;->b:Lza;

    .line 114
    .line 115
    invoke-static {v0, v1, v2}, Laby;->f(Laef;Ljava/lang/String;Lza;)Z

    .line 116
    .line 117
    .line 118
    move-result v9

    .line 119
    const-string v2, "cameraId"

    .line 120
    .line 121
    invoke-static {v1, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 122
    .line 123
    .line 124
    iget-object v2, v0, Laef;->d:Ljz;

    .line 125
    .line 126
    sget-object v2, Lzk;->a:Lzj;

    .line 127
    .line 128
    iget-object v0, v0, Laef;->c:Lzpm;

    .line 129
    .line 130
    invoke-virtual {v0, v1}, Lzpm;->f(Ljava/lang/String;)Lzk;

    .line 131
    .line 132
    .line 133
    move-result-object v0

    .line 134
    invoke-virtual {v2, v0}, Lzj;->d(Lzk;)Z

    .line 135
    .line 136
    .line 137
    move-result v10

    .line 138
    move-object v6, p0

    .line 139
    move-object v5, p1

    .line 140
    invoke-interface/range {v3 .. v10}, Ladm;->a(Laek;Landroid/hardware/camera2/CameraDevice;Laby;Lmbk;ZZZ)V

    .line 141
    .line 142
    .line 143
    goto :goto_3

    .line 144
    :cond_6
    move-object v6, p0

    .line 145
    :goto_3
    iget-object p0, v6, Laby;->c:Ladjd;

    .line 146
    .line 147
    invoke-direct {v6, p2}, Laby;->e(Labv;)Laem;

    .line 148
    .line 149
    .line 150
    move-result-object p1

    .line 151
    invoke-virtual {p0, p1}, Ladjd;->e(Ljava/lang/Object;)V

    .line 152
    .line 153
    .line 154
    :cond_7
    return-void

    .line 155
    :catchall_1
    move-exception v0

    .line 156
    move-object p0, v0

    .line 157
    monitor-exit v1

    .line 158
    throw p0
.end method

.method public final d(Landroid/hardware/camera2/CameraDevice;)V
    .locals 4

    .line 1
    const-string v0, "cameraDevice"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-object v0, p0, Laby;->a:Ljava/lang/String;

    .line 7
    .line 8
    invoke-static {v0}, Laju;->a(Ljava/lang/String;)Ljava/lang/String;

    .line 9
    .line 10
    .line 11
    move-result-object v0

    .line 12
    const-string v1, "#onFinalized"

    .line 13
    .line 14
    invoke-virtual {v0, v1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 15
    .line 16
    .line 17
    move-result-object v0

    .line 18
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 19
    .line 20
    .line 21
    invoke-virtual {p0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 22
    .line 23
    .line 24
    new-instance v0, Labv;

    .line 25
    .line 26
    const/4 v1, 0x0

    .line 27
    const/16 v2, 0xe

    .line 28
    .line 29
    const/4 v3, 0x3

    .line 30
    invoke-direct {v0, v3, v1, v1, v2}, Labv;-><init>(ILza;Ljava/lang/Throwable;I)V

    .line 31
    .line 32
    .line 33
    invoke-virtual {p0, p1, v0}, Laby;->c(Landroid/hardware/camera2/CameraDevice;Labv;)V

    .line 34
    .line 35
    .line 36
    iget-object v0, p0, Laby;->j:Landroid/hardware/camera2/CameraDevice$StateCallback;

    .line 37
    .line 38
    if-eqz v0, :cond_0

    .line 39
    .line 40
    invoke-virtual {v0, p1}, Landroid/hardware/camera2/CameraDevice$StateCallback;->onClosed(Landroid/hardware/camera2/CameraDevice;)V

    .line 41
    .line 42
    .line 43
    :cond_0
    iget-object p0, p0, Laby;->i:Laeh;

    .line 44
    .line 45
    invoke-virtual {p1}, Landroid/hardware/camera2/CameraDevice;->getId()Ljava/lang/String;

    .line 46
    .line 47
    .line 48
    move-result-object p1

    .line 49
    const-string v0, "getId(...)"

    .line 50
    .line 51
    invoke-static {p1, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 52
    .line 53
    .line 54
    invoke-static {p1}, Laju;->b(Ljava/lang/String;)V

    .line 55
    .line 56
    .line 57
    invoke-virtual {p0, p1}, Laeh;->b(Ljava/lang/String;)V

    .line 58
    .line 59
    .line 60
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 61
    .line 62
    .line 63
    return-void
.end method

.method public final onClosed(Landroid/hardware/camera2/CameraDevice;)V
    .locals 2

    .line 1
    const-string v0, "cameraDevice"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-virtual {p1}, Landroid/hardware/camera2/CameraDevice;->getId()Ljava/lang/String;

    .line 7
    .line 8
    .line 9
    move-result-object v0

    .line 10
    iget-object v1, p0, Laby;->a:Ljava/lang/String;

    .line 11
    .line 12
    invoke-static {v0, v1}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 13
    .line 14
    .line 15
    move-result v0

    .line 16
    if-eqz v0, :cond_1

    .line 17
    .line 18
    iget-object v0, p0, Laby;->b:Ljava/util/concurrent/CountDownLatch;

    .line 19
    .line 20
    invoke-virtual {v0}, Ljava/util/concurrent/CountDownLatch;->countDown()V

    .line 21
    .line 22
    .line 23
    iget-object v0, p0, Laby;->l:Ljava/lang/Object;

    .line 24
    .line 25
    monitor-enter v0

    .line 26
    :try_start_0
    iget-boolean v1, p0, Laby;->o:Z

    .line 27
    .line 28
    if-eqz v1, :cond_0

    .line 29
    .line 30
    const-string p1, "CXCP"

    .line 31
    .line 32
    new-instance v1, Ljava/lang/StringBuilder;

    .line 33
    .line 34
    invoke-direct {v1}, Ljava/lang/StringBuilder;-><init>()V

    .line 35
    .line 36
    .line 37
    invoke-virtual {v1, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 38
    .line 39
    .line 40
    const-string p0, "#onClosed: Delaying finalizing."

    .line 41
    .line 42
    invoke-virtual {v1, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 43
    .line 44
    .line 45
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 46
    .line 47
    .line 48
    move-result-object p0

    .line 49
    invoke-static {p1, p0}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 50
    .line 51
    .line 52
    monitor-exit v0

    .line 53
    goto :goto_0

    .line 54
    :cond_0
    monitor-exit v0

    .line 55
    invoke-virtual {p0, p1}, Laby;->d(Landroid/hardware/camera2/CameraDevice;)V

    .line 56
    .line 57
    .line 58
    :goto_0
    return-void

    .line 59
    :catchall_0
    move-exception p0

    .line 60
    monitor-exit v0

    .line 61
    throw p0

    .line 62
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 63
    .line 64
    const-string p1, "Check failed."

    .line 65
    .line 66
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 67
    .line 68
    .line 69
    throw p0
.end method

.method public final onDisconnected(Landroid/hardware/camera2/CameraDevice;)V
    .locals 5

    .line 1
    const-string v0, "cameraDevice"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-virtual {p1}, Landroid/hardware/camera2/CameraDevice;->getId()Ljava/lang/String;

    .line 7
    .line 8
    .line 9
    move-result-object v0

    .line 10
    iget-object v1, p0, Laby;->a:Ljava/lang/String;

    .line 11
    .line 12
    invoke-static {v0, v1}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 13
    .line 14
    .line 15
    move-result v0

    .line 16
    if-eqz v0, :cond_1

    .line 17
    .line 18
    invoke-static {v1}, Laju;->a(Ljava/lang/String;)Ljava/lang/String;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    const-string v1, "#onDisconnected"

    .line 23
    .line 24
    invoke-virtual {v0, v1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 25
    .line 26
    .line 27
    move-result-object v0

    .line 28
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 29
    .line 30
    .line 31
    iget-object v0, p0, Laby;->b:Ljava/util/concurrent/CountDownLatch;

    .line 32
    .line 33
    invoke-virtual {v0}, Ljava/util/concurrent/CountDownLatch;->countDown()V

    .line 34
    .line 35
    .line 36
    new-instance v0, Labv;

    .line 37
    .line 38
    new-instance v1, Lza;

    .line 39
    .line 40
    const/4 v2, 0x6

    .line 41
    invoke-direct {v1, v2}, Lza;-><init>(I)V

    .line 42
    .line 43
    .line 44
    const/4 v2, 0x0

    .line 45
    const/16 v3, 0xa

    .line 46
    .line 47
    const/4 v4, 0x4

    .line 48
    invoke-direct {v0, v4, v1, v2, v3}, Labv;-><init>(ILza;Ljava/lang/Throwable;I)V

    .line 49
    .line 50
    .line 51
    invoke-virtual {p0, p1, v0}, Laby;->c(Landroid/hardware/camera2/CameraDevice;Labv;)V

    .line 52
    .line 53
    .line 54
    iget-object p0, p0, Laby;->j:Landroid/hardware/camera2/CameraDevice$StateCallback;

    .line 55
    .line 56
    if-eqz p0, :cond_0

    .line 57
    .line 58
    invoke-virtual {p0, p1}, Landroid/hardware/camera2/CameraDevice$StateCallback;->onDisconnected(Landroid/hardware/camera2/CameraDevice;)V

    .line 59
    .line 60
    .line 61
    :cond_0
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 62
    .line 63
    .line 64
    return-void

    .line 65
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 66
    .line 67
    const-string p1, "Check failed."

    .line 68
    .line 69
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 70
    .line 71
    .line 72
    throw p0
.end method

.method public final onError(Landroid/hardware/camera2/CameraDevice;I)V
    .locals 5

    .line 1
    const-string v0, "cameraDevice"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-virtual {p1}, Landroid/hardware/camera2/CameraDevice;->getId()Ljava/lang/String;

    .line 7
    .line 8
    .line 9
    move-result-object v0

    .line 10
    iget-object v1, p0, Laby;->a:Ljava/lang/String;

    .line 11
    .line 12
    invoke-static {v0, v1}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 13
    .line 14
    .line 15
    move-result v0

    .line 16
    if-eqz v0, :cond_3

    .line 17
    .line 18
    invoke-static {v1}, Laju;->a(Ljava/lang/String;)Ljava/lang/String;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    new-instance v1, Ljava/lang/StringBuilder;

    .line 23
    .line 24
    invoke-direct {v1}, Ljava/lang/StringBuilder;-><init>()V

    .line 25
    .line 26
    .line 27
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 28
    .line 29
    .line 30
    const-string v0, "#onError-"

    .line 31
    .line 32
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 33
    .line 34
    .line 35
    invoke-virtual {v1, p2}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 36
    .line 37
    .line 38
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 39
    .line 40
    .line 41
    move-result-object v0

    .line 42
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 43
    .line 44
    .line 45
    const/4 v0, 0x1

    .line 46
    const/4 v1, 0x5

    .line 47
    if-eq p2, v0, :cond_1

    .line 48
    .line 49
    const/4 v0, 0x2

    .line 50
    if-eq p2, v0, :cond_1

    .line 51
    .line 52
    const/4 v0, 0x3

    .line 53
    if-eq p2, v0, :cond_1

    .line 54
    .line 55
    const/4 v0, 0x4

    .line 56
    if-eq p2, v0, :cond_1

    .line 57
    .line 58
    if-ne p2, v1, :cond_0

    .line 59
    .line 60
    move v0, v1

    .line 61
    goto :goto_0

    .line 62
    :cond_0
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 63
    .line 64
    const-string p1, "Unexpected StateCallback error code: "

    .line 65
    .line 66
    invoke-static {p2, p1}, La;->cd(ILjava/lang/String;)Ljava/lang/String;

    .line 67
    .line 68
    .line 69
    move-result-object p1

    .line 70
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 71
    .line 72
    .line 73
    throw p0

    .line 74
    :cond_1
    :goto_0
    invoke-static {v0}, Lza;->a(I)Ljava/lang/String;

    .line 75
    .line 76
    .line 77
    iget-object v2, p0, Laby;->b:Ljava/util/concurrent/CountDownLatch;

    .line 78
    .line 79
    invoke-virtual {v2}, Ljava/util/concurrent/CountDownLatch;->countDown()V

    .line 80
    .line 81
    .line 82
    new-instance v2, Labv;

    .line 83
    .line 84
    new-instance v3, Lza;

    .line 85
    .line 86
    invoke-direct {v3, v0}, Lza;-><init>(I)V

    .line 87
    .line 88
    .line 89
    const/4 v0, 0x0

    .line 90
    const/16 v4, 0xa

    .line 91
    .line 92
    invoke-direct {v2, v1, v3, v0, v4}, Labv;-><init>(ILza;Ljava/lang/Throwable;I)V

    .line 93
    .line 94
    .line 95
    invoke-virtual {p0, p1, v2}, Laby;->c(Landroid/hardware/camera2/CameraDevice;Labv;)V

    .line 96
    .line 97
    .line 98
    iget-object p0, p0, Laby;->j:Landroid/hardware/camera2/CameraDevice$StateCallback;

    .line 99
    .line 100
    if-eqz p0, :cond_2

    .line 101
    .line 102
    invoke-virtual {p0, p1, p2}, Landroid/hardware/camera2/CameraDevice$StateCallback;->onError(Landroid/hardware/camera2/CameraDevice;I)V

    .line 103
    .line 104
    .line 105
    :cond_2
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 106
    .line 107
    .line 108
    return-void

    .line 109
    :cond_3
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 110
    .line 111
    const-string p1, "Check failed."

    .line 112
    .line 113
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 114
    .line 115
    .line 116
    throw p0
.end method

.method public final onOpened(Landroid/hardware/camera2/CameraDevice;)V
    .locals 13

    .line 1
    const-string v0, "cameraDevice"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-virtual {p1}, Landroid/hardware/camera2/CameraDevice;->getId()Ljava/lang/String;

    .line 7
    .line 8
    .line 9
    move-result-object v0

    .line 10
    iget-object v1, p0, Laby;->a:Ljava/lang/String;

    .line 11
    .line 12
    invoke-static {v0, v1}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 13
    .line 14
    .line 15
    move-result v0

    .line 16
    if-eqz v0, :cond_7

    .line 17
    .line 18
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtimeNanos()J

    .line 19
    .line 20
    .line 21
    move-result-wide v4

    .line 22
    new-instance v0, Lagx;

    .line 23
    .line 24
    invoke-direct {v0, v4, v5}, Lagx;-><init>(J)V

    .line 25
    .line 26
    .line 27
    iput-object v0, p0, Laby;->q:Lagx;

    .line 28
    .line 29
    invoke-static {v1}, Laju;->a(Ljava/lang/String;)Ljava/lang/String;

    .line 30
    .line 31
    .line 32
    move-result-object v0

    .line 33
    const-string v6, "#onOpened"

    .line 34
    .line 35
    invoke-virtual {v0, v6}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 36
    .line 37
    .line 38
    move-result-object v0

    .line 39
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 40
    .line 41
    .line 42
    iget-wide v6, p0, Laby;->p:J

    .line 43
    .line 44
    sget v0, Ladba;->b:I

    .line 45
    .line 46
    sub-long v6, v4, v6

    .line 47
    .line 48
    sget-object v0, Ladbc;->a:Ladbc;

    .line 49
    .line 50
    invoke-static {v6, v7, v0}, Lacyo;->N(JLadbc;)J

    .line 51
    .line 52
    .line 53
    move-result-wide v6

    .line 54
    iget-wide v8, p0, Laby;->f:J

    .line 55
    .line 56
    sub-long/2addr v4, v8

    .line 57
    invoke-static {v4, v5, v0}, Lacyo;->N(JLadbc;)J

    .line 58
    .line 59
    .line 60
    move-result-wide v4

    .line 61
    iget v0, p0, Laby;->e:I

    .line 62
    .line 63
    const-string v8, "%.3f ms"

    .line 64
    .line 65
    const/4 v9, 0x0

    .line 66
    const/4 v10, 0x0

    .line 67
    const/4 v11, 0x1

    .line 68
    if-ne v0, v11, :cond_0

    .line 69
    .line 70
    invoke-static {v1}, Laju;->a(Ljava/lang/String;)Ljava/lang/String;

    .line 71
    .line 72
    .line 73
    move-result-object v0

    .line 74
    sget-object v1, Ladbc;->c:Ladbc;

    .line 75
    .line 76
    invoke-static {v6, v7, v1}, Ladba;->a(JLadbc;)D

    .line 77
    .line 78
    .line 79
    move-result-wide v4

    .line 80
    invoke-static {v4, v5}, Ljava/lang/Double;->valueOf(D)Ljava/lang/Double;

    .line 81
    .line 82
    .line 83
    move-result-object v1

    .line 84
    new-array v4, v11, [Ljava/lang/Object;

    .line 85
    .line 86
    aput-object v1, v4, v9

    .line 87
    .line 88
    invoke-static {v4, v11}, Ljava/util/Arrays;->copyOf([Ljava/lang/Object;I)[Ljava/lang/Object;

    .line 89
    .line 90
    .line 91
    move-result-object v1

    .line 92
    invoke-static {v10, v8, v1}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 93
    .line 94
    .line 95
    move-result-object v1

    .line 96
    const-string v4, "format(...)"

    .line 97
    .line 98
    invoke-static {v1, v4}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 99
    .line 100
    .line 101
    new-instance v4, Ljava/lang/StringBuilder;

    .line 102
    .line 103
    const-string v5, "Opened "

    .line 104
    .line 105
    invoke-direct {v4, v5}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 106
    .line 107
    .line 108
    invoke-virtual {v4, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 109
    .line 110
    .line 111
    const-string v0, " in "

    .line 112
    .line 113
    invoke-virtual {v4, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 114
    .line 115
    .line 116
    invoke-virtual {v4, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 117
    .line 118
    .line 119
    invoke-virtual {v4}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 120
    .line 121
    .line 122
    move-result-object v0

    .line 123
    goto :goto_0

    .line 124
    :cond_0
    invoke-static {v1}, Laju;->a(Ljava/lang/String;)Ljava/lang/String;

    .line 125
    .line 126
    .line 127
    move-result-object v1

    .line 128
    sget-object v12, Ladbc;->c:Ladbc;

    .line 129
    .line 130
    invoke-static {v6, v7, v12}, Ladba;->a(JLadbc;)D

    .line 131
    .line 132
    .line 133
    move-result-wide v6

    .line 134
    invoke-static {v6, v7}, Ljava/lang/Double;->valueOf(D)Ljava/lang/Double;

    .line 135
    .line 136
    .line 137
    move-result-object v6

    .line 138
    new-array v7, v11, [Ljava/lang/Object;

    .line 139
    .line 140
    aput-object v6, v7, v9

    .line 141
    .line 142
    invoke-static {v7, v11}, Ljava/util/Arrays;->copyOf([Ljava/lang/Object;I)[Ljava/lang/Object;

    .line 143
    .line 144
    .line 145
    move-result-object v6

    .line 146
    invoke-static {v10, v8, v6}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 147
    .line 148
    .line 149
    move-result-object v6

    .line 150
    const-string v7, "format(...)"

    .line 151
    .line 152
    invoke-static {v6, v7}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 153
    .line 154
    .line 155
    invoke-static {v4, v5, v12}, Ladba;->a(JLadbc;)D

    .line 156
    .line 157
    .line 158
    move-result-wide v4

    .line 159
    invoke-static {v4, v5}, Ljava/lang/Double;->valueOf(D)Ljava/lang/Double;

    .line 160
    .line 161
    .line 162
    move-result-object v4

    .line 163
    new-array v5, v11, [Ljava/lang/Object;

    .line 164
    .line 165
    aput-object v4, v5, v9

    .line 166
    .line 167
    invoke-static {v5, v11}, Ljava/util/Arrays;->copyOf([Ljava/lang/Object;I)[Ljava/lang/Object;

    .line 168
    .line 169
    .line 170
    move-result-object v4

    .line 171
    invoke-static {v10, v8, v4}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 172
    .line 173
    .line 174
    move-result-object v4

    .line 175
    const-string v5, "format(...)"

    .line 176
    .line 177
    invoke-static {v4, v5}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 178
    .line 179
    .line 180
    new-instance v5, Ljava/lang/StringBuilder;

    .line 181
    .line 182
    const-string v7, "Opened "

    .line 183
    .line 184
    invoke-direct {v5, v7}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 185
    .line 186
    .line 187
    invoke-virtual {v5, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 188
    .line 189
    .line 190
    const-string v1, " in "

    .line 191
    .line 192
    invoke-virtual {v5, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 193
    .line 194
    .line 195
    invoke-virtual {v5, v6}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 196
    .line 197
    .line 198
    const-string v1, " ("

    .line 199
    .line 200
    invoke-virtual {v5, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 201
    .line 202
    .line 203
    invoke-virtual {v5, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 204
    .line 205
    .line 206
    const-string v1, " total) after "

    .line 207
    .line 208
    invoke-virtual {v5, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 209
    .line 210
    .line 211
    invoke-virtual {v5, v0}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 212
    .line 213
    .line 214
    const-string v0, " attempts."

    .line 215
    .line 216
    invoke-virtual {v5, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 217
    .line 218
    .line 219
    invoke-virtual {v5}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 220
    .line 221
    .line 222
    move-result-object v0

    .line 223
    :goto_0
    const-string v1, "CXCP"

    .line 224
    .line 225
    invoke-static {v1, v0}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I

    .line 226
    .line 227
    .line 228
    iget-object v1, p0, Laby;->l:Ljava/lang/Object;

    .line 229
    .line 230
    monitor-enter v1

    .line 231
    :try_start_0
    iget-object v0, p0, Laby;->n:Labv;

    .line 232
    .line 233
    if-nez v0, :cond_1

    .line 234
    .line 235
    iput-boolean v11, p0, Laby;->m:Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_2

    .line 236
    .line 237
    :cond_1
    monitor-exit v1

    .line 238
    iget-object v1, p0, Laby;->j:Landroid/hardware/camera2/CameraDevice$StateCallback;

    .line 239
    .line 240
    if-eqz v1, :cond_2

    .line 241
    .line 242
    invoke-virtual {v1, p1}, Landroid/hardware/camera2/CameraDevice$StateCallback;->onOpened(Landroid/hardware/camera2/CameraDevice;)V

    .line 243
    .line 244
    .line 245
    :cond_2
    if-eqz v0, :cond_3

    .line 246
    .line 247
    iget-object v0, p0, Laby;->g:Ladm;

    .line 248
    .line 249
    iget-object v4, p0, Laby;->u:Lmbk;

    .line 250
    .line 251
    const/4 v6, 0x0

    .line 252
    const/4 v7, 0x0

    .line 253
    const/4 v1, 0x0

    .line 254
    const/4 v5, 0x0

    .line 255
    move-object v3, p0

    .line 256
    move-object v2, p1

    .line 257
    invoke-interface/range {v0 .. v7}, Ladm;->a(Laek;Landroid/hardware/camera2/CameraDevice;Laby;Lmbk;ZZZ)V

    .line 258
    .line 259
    .line 260
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 261
    .line 262
    .line 263
    goto :goto_1

    .line 264
    :cond_3
    iget-object v1, p0, Laby;->d:Lzk;

    .line 265
    .line 266
    iget-object v3, p0, Laby;->a:Ljava/lang/String;

    .line 267
    .line 268
    iget-object v4, p0, Laby;->t:Laxn;

    .line 269
    .line 270
    iget-object v5, p0, Laby;->r:Lte;

    .line 271
    .line 272
    iget-object v6, p0, Laby;->s:Lzpm;

    .line 273
    .line 274
    new-instance v0, Labq;

    .line 275
    .line 276
    move-object v2, p1

    .line 277
    invoke-direct/range {v0 .. v6}, Labq;-><init>(Lzk;Landroid/hardware/camera2/CameraDevice;Ljava/lang/String;Laxn;Lte;Lzpm;)V

    .line 278
    .line 279
    .line 280
    iget-object v1, p0, Laby;->u:Lmbk;

    .line 281
    .line 282
    sget v2, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 283
    .line 284
    const/16 v3, 0x1e

    .line 285
    .line 286
    if-lt v2, v3, :cond_5

    .line 287
    .line 288
    iget-object v2, v1, Lmbk;->e:Ljava/lang/Object;

    .line 289
    .line 290
    monitor-enter v2

    .line 291
    :try_start_1
    iget-object v3, v1, Lmbk;->a:Ljava/lang/Object;

    .line 292
    .line 293
    check-cast v3, Ljava/util/concurrent/CopyOnWriteArrayList;

    .line 294
    .line 295
    invoke-virtual {v3, v0}, Ljava/util/concurrent/CopyOnWriteArrayList;->add(Ljava/lang/Object;)Z

    .line 296
    .line 297
    .line 298
    invoke-virtual {v1}, Lmbk;->x()Lyi;

    .line 299
    .line 300
    .line 301
    move-result-object v3

    .line 302
    if-eqz v3, :cond_4

    .line 303
    .line 304
    iget-object v4, v1, Lmbk;->d:Ljava/lang/Object;

    .line 305
    .line 306
    iget-object v1, v1, Lmbk;->c:Ljava/lang/Object;

    .line 307
    .line 308
    new-instance v5, Lqk;

    .line 309
    .line 310
    const/4 v6, 0x4

    .line 311
    invoke-direct {v5, v0, v3, v10, v6}, Lqk;-><init>(Lacj;Lyi;Lacvx;I)V

    .line 312
    .line 313
    .line 314
    check-cast v4, Lsl;

    .line 315
    .line 316
    invoke-static {v4, v1, v5}, Lagq;->i(Lsl;Ladci;Lacxw;)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 317
    .line 318
    .line 319
    :cond_4
    monitor-exit v2

    .line 320
    :cond_5
    iget-object v1, p0, Laby;->c:Ladjd;

    .line 321
    .line 322
    new-instance v2, Laeo;

    .line 323
    .line 324
    invoke-direct {v2, v0}, Laeo;-><init>(Laek;)V

    .line 325
    .line 326
    .line 327
    invoke-virtual {v1, v2}, Ladjd;->e(Ljava/lang/Object;)V

    .line 328
    .line 329
    .line 330
    iget-object v1, p0, Laby;->l:Ljava/lang/Object;

    .line 331
    .line 332
    monitor-enter v1

    .line 333
    :try_start_2
    iput-boolean v9, p0, Laby;->m:Z

    .line 334
    .line 335
    iget-object v8, p0, Laby;->n:Labv;
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 336
    .line 337
    monitor-exit v1

    .line 338
    if-eqz v8, :cond_6

    .line 339
    .line 340
    iget-object v9, p0, Laby;->c:Ladjd;

    .line 341
    .line 342
    iget-object v1, v8, Labv;->b:Lza;

    .line 343
    .line 344
    new-instance v2, Laen;

    .line 345
    .line 346
    invoke-direct {v2, v1}, Laen;-><init>(Lza;)V

    .line 347
    .line 348
    .line 349
    invoke-virtual {v9, v2}, Ladjd;->e(Ljava/lang/Object;)V

    .line 350
    .line 351
    .line 352
    move-object v1, v0

    .line 353
    iget-object v0, p0, Laby;->g:Ladm;

    .line 354
    .line 355
    iget-object v4, p0, Laby;->u:Lmbk;

    .line 356
    .line 357
    const/4 v6, 0x0

    .line 358
    const/4 v7, 0x0

    .line 359
    const/4 v5, 0x0

    .line 360
    move-object v3, p0

    .line 361
    move-object v2, p1

    .line 362
    invoke-interface/range {v0 .. v7}, Ladm;->a(Laek;Landroid/hardware/camera2/CameraDevice;Laby;Lmbk;ZZZ)V

    .line 363
    .line 364
    .line 365
    invoke-direct {p0, v8}, Laby;->e(Labv;)Laem;

    .line 366
    .line 367
    .line 368
    move-result-object v0

    .line 369
    invoke-virtual {v9, v0}, Ladjd;->e(Ljava/lang/Object;)V

    .line 370
    .line 371
    .line 372
    :cond_6
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 373
    .line 374
    .line 375
    :goto_1
    return-void

    .line 376
    :catchall_0
    move-exception v0

    .line 377
    monitor-exit v1

    .line 378
    throw v0

    .line 379
    :catchall_1
    move-exception v0

    .line 380
    monitor-exit v2

    .line 381
    throw v0

    .line 382
    :catchall_2
    move-exception v0

    .line 383
    monitor-exit v1

    .line 384
    throw v0

    .line 385
    :cond_7
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 386
    .line 387
    const-string v1, "Check failed."

    .line 388
    .line 389
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 390
    .line 391
    .line 392
    throw v0
.end method

.method public final toString()Ljava/lang/String;
    .locals 2

    .line 1
    new-instance v0, Ljava/lang/StringBuilder;

    .line 2
    .line 3
    const-string v1, "CameraState-"

    .line 4
    .line 5
    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    iget p0, p0, Laby;->k:I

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
