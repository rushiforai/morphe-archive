.class public final Lawg;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Landroid/graphics/SurfaceTexture$OnFrameAvailableListener;
.implements Lawr;


# static fields
.field public static final a:Ljava/lang/ThreadLocal;


# instance fields
.field public final b:Lawi;

.field final c:Landroid/os/HandlerThread;

.field public final d:Ljava/util/concurrent/Executor;

.field public final e:Landroid/os/Handler;

.field public final f:Ljava/util/concurrent/atomic/AtomicBoolean;

.field public final g:Ljava/util/Map;

.field public h:Z

.field public i:Z

.field public j:I

.field public final k:Ljava/util/List;

.field private final l:[F

.field private final m:[F


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    new-instance v0, Lawd;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/ThreadLocal;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lawg;->a:Ljava/lang/ThreadLocal;

    .line 7
    .line 8
    return-void
.end method

.method public constructor <init>(Lalf;)V
    .locals 4

    .line 1
    sget-object v0, Ljava/util/Collections;->EMPTY_MAP:Ljava/util/Map;

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    new-instance v1, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 7
    .line 8
    const/4 v2, 0x0

    .line 9
    invoke-direct {v1, v2}, Ljava/util/concurrent/atomic/AtomicBoolean;-><init>(Z)V

    .line 10
    .line 11
    .line 12
    iput-object v1, p0, Lawg;->f:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 13
    .line 14
    const/16 v1, 0x10

    .line 15
    .line 16
    new-array v3, v1, [F

    .line 17
    .line 18
    iput-object v3, p0, Lawg;->l:[F

    .line 19
    .line 20
    new-array v1, v1, [F

    .line 21
    .line 22
    iput-object v1, p0, Lawg;->m:[F

    .line 23
    .line 24
    new-instance v1, Ljava/util/LinkedHashMap;

    .line 25
    .line 26
    invoke-direct {v1}, Ljava/util/LinkedHashMap;-><init>()V

    .line 27
    .line 28
    .line 29
    iput-object v1, p0, Lawg;->g:Ljava/util/Map;

    .line 30
    .line 31
    iput-boolean v2, p0, Lawg;->h:Z

    .line 32
    .line 33
    iput-boolean v2, p0, Lawg;->i:Z

    .line 34
    .line 35
    const/4 v1, -0x1

    .line 36
    iput v1, p0, Lawg;->j:I

    .line 37
    .line 38
    new-instance v1, Ljava/util/ArrayList;

    .line 39
    .line 40
    invoke-direct {v1}, Ljava/util/ArrayList;-><init>()V

    .line 41
    .line 42
    .line 43
    iput-object v1, p0, Lawg;->k:Ljava/util/List;

    .line 44
    .line 45
    new-instance v1, Landroid/os/HandlerThread;

    .line 46
    .line 47
    const-string v3, "CameraX-GL Thread"

    .line 48
    .line 49
    invoke-direct {v1, v3}, Landroid/os/HandlerThread;-><init>(Ljava/lang/String;)V

    .line 50
    .line 51
    .line 52
    iput-object v1, p0, Lawg;->c:Landroid/os/HandlerThread;

    .line 53
    .line 54
    invoke-virtual {v1}, Landroid/os/HandlerThread;->start()V

    .line 55
    .line 56
    .line 57
    new-instance v3, Landroid/os/Handler;

    .line 58
    .line 59
    invoke-virtual {v1}, Landroid/os/HandlerThread;->getLooper()Landroid/os/Looper;

    .line 60
    .line 61
    .line 62
    move-result-object v1

    .line 63
    invoke-direct {v3, v1}, Landroid/os/Handler;-><init>(Landroid/os/Looper;)V

    .line 64
    .line 65
    .line 66
    iput-object v3, p0, Lawg;->e:Landroid/os/Handler;

    .line 67
    .line 68
    new-instance v1, Lauo;

    .line 69
    .line 70
    invoke-direct {v1, v3}, Lauo;-><init>(Landroid/os/Handler;)V

    .line 71
    .line 72
    .line 73
    iput-object v1, p0, Lawg;->d:Ljava/util/concurrent/Executor;

    .line 74
    .line 75
    new-instance v1, Lawi;

    .line 76
    .line 77
    invoke-direct {v1}, Lawi;-><init>()V

    .line 78
    .line 79
    .line 80
    iput-object v1, p0, Lawg;->b:Lawi;

    .line 81
    .line 82
    :try_start_0
    new-instance v1, Lawc;

    .line 83
    .line 84
    invoke-direct {v1, p0, p1, v0, v2}, Lawc;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 85
    .line 86
    .line 87
    invoke-static {v1}, Lbou;->C(Lbdk;)Lycb;

    .line 88
    .line 89
    .line 90
    move-result-object p1
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_2

    .line 91
    :try_start_1
    invoke-interface {p1}, Lycb;->get()Ljava/lang/Object;
    :try_end_1
    .catch Ljava/util/concurrent/ExecutionException; {:try_start_1 .. :try_end_1} :catch_1
    .catch Ljava/lang/InterruptedException; {:try_start_1 .. :try_end_1} :catch_0
    .catch Ljava/lang/RuntimeException; {:try_start_1 .. :try_end_1} :catch_2

    .line 92
    .line 93
    .line 94
    return-void

    .line 95
    :catch_0
    move-exception p1

    .line 96
    goto :goto_0

    .line 97
    :catch_1
    move-exception p1

    .line 98
    :goto_0
    :try_start_2
    instance-of v0, p1, Ljava/util/concurrent/ExecutionException;

    .line 99
    .line 100
    if-eqz v0, :cond_0

    .line 101
    .line 102
    invoke-virtual {p1}, Ljava/lang/Exception;->getCause()Ljava/lang/Throwable;

    .line 103
    .line 104
    .line 105
    move-result-object p1

    .line 106
    :cond_0
    instance-of v0, p1, Ljava/lang/RuntimeException;

    .line 107
    .line 108
    if-eqz v0, :cond_1

    .line 109
    .line 110
    check-cast p1, Ljava/lang/RuntimeException;

    .line 111
    .line 112
    throw p1

    .line 113
    :cond_1
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 114
    .line 115
    const-string v1, "Failed to create DefaultSurfaceProcessor"

    .line 116
    .line 117
    invoke-direct {v0, v1, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 118
    .line 119
    .line 120
    throw v0
    :try_end_2
    .catch Ljava/lang/RuntimeException; {:try_start_2 .. :try_end_2} :catch_2

    .line 121
    :catch_2
    move-exception p1

    .line 122
    invoke-virtual {p0}, Lawg;->d()V

    .line 123
    .line 124
    .line 125
    throw p1
.end method

.method private final e(Ljava/lang/Throwable;)V
    .locals 2

    .line 1
    iget-object p0, p0, Lawg;->k:Ljava/util/List;

    .line 2
    .line 3
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 8
    .line 9
    .line 10
    move-result v1

    .line 11
    if-eqz v1, :cond_0

    .line 12
    .line 13
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object v1

    .line 17
    check-cast v1, Lawf;

    .line 18
    .line 19
    iget-object v1, v1, Lawf;->c:Lbdi;

    .line 20
    .line 21
    invoke-virtual {v1, p1}, Lbdi;->d(Ljava/lang/Throwable;)Z

    .line 22
    .line 23
    .line 24
    goto :goto_0

    .line 25
    :cond_0
    invoke-interface {p0}, Ljava/util/List;->clear()V

    .line 26
    .line 27
    .line 28
    return-void
.end method


# virtual methods
.method public final a()V
    .locals 5

    .line 1
    iget-boolean v0, p0, Lawg;->h:Z

    .line 2
    .line 3
    if-eqz v0, :cond_2

    .line 4
    .line 5
    sget-object v0, Lawg;->a:Ljava/lang/ThreadLocal;

    .line 6
    .line 7
    invoke-virtual {v0}, Ljava/lang/ThreadLocal;->get()Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    check-cast v0, Ljava/util/Map;

    .line 12
    .line 13
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    check-cast v0, Ljava/util/Map;

    .line 18
    .line 19
    invoke-interface {v0}, Ljava/util/Map;->isEmpty()Z

    .line 20
    .line 21
    .line 22
    move-result v0

    .line 23
    if-eqz v0, :cond_2

    .line 24
    .line 25
    iget-object v0, p0, Lawg;->g:Ljava/util/Map;

    .line 26
    .line 27
    invoke-interface {v0}, Ljava/util/Map;->keySet()Ljava/util/Set;

    .line 28
    .line 29
    .line 30
    move-result-object v1

    .line 31
    invoke-interface {v1}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 32
    .line 33
    .line 34
    move-result-object v1

    .line 35
    :goto_0
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 36
    .line 37
    .line 38
    move-result v2

    .line 39
    if-eqz v2, :cond_0

    .line 40
    .line 41
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 42
    .line 43
    .line 44
    move-result-object v2

    .line 45
    check-cast v2, Lawq;

    .line 46
    .line 47
    invoke-virtual {v2}, Lawq;->close()V

    .line 48
    .line 49
    .line 50
    goto :goto_0

    .line 51
    :cond_0
    iget-object v1, p0, Lawg;->k:Ljava/util/List;

    .line 52
    .line 53
    invoke-interface {v1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 54
    .line 55
    .line 56
    move-result-object v1

    .line 57
    :goto_1
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 58
    .line 59
    .line 60
    move-result v2

    .line 61
    if-eqz v2, :cond_1

    .line 62
    .line 63
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 64
    .line 65
    .line 66
    move-result-object v2

    .line 67
    check-cast v2, Lawf;

    .line 68
    .line 69
    iget-object v2, v2, Lawf;->c:Lbdi;

    .line 70
    .line 71
    new-instance v3, Ljava/lang/Exception;

    .line 72
    .line 73
    const-string v4, "Failed to snapshot: DefaultSurfaceProcessor is released."

    .line 74
    .line 75
    invoke-direct {v3, v4}, Ljava/lang/Exception;-><init>(Ljava/lang/String;)V

    .line 76
    .line 77
    .line 78
    invoke-virtual {v2, v3}, Lbdi;->d(Ljava/lang/Throwable;)Z

    .line 79
    .line 80
    .line 81
    goto :goto_1

    .line 82
    :cond_1
    invoke-interface {v0}, Ljava/util/Map;->clear()V

    .line 83
    .line 84
    .line 85
    iget-object v0, p0, Lawg;->b:Lawi;

    .line 86
    .line 87
    invoke-virtual {v0}, Lawi;->e()V

    .line 88
    .line 89
    .line 90
    iget-object p0, p0, Lawg;->c:Landroid/os/HandlerThread;

    .line 91
    .line 92
    invoke-virtual {p0}, Landroid/os/HandlerThread;->quit()Z

    .line 93
    .line 94
    .line 95
    :cond_2
    return-void
.end method

.method public final b(Ljava/lang/Runnable;)V
    .locals 2

    .line 1
    new-instance v0, Laww;

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    invoke-direct {v0, v1}, Laww;-><init>(I)V

    .line 5
    .line 6
    .line 7
    invoke-virtual {p0, p1, v0}, Lawg;->c(Ljava/lang/Runnable;Ljava/lang/Runnable;)V

    .line 8
    .line 9
    .line 10
    return-void
.end method

.method public final c(Ljava/lang/Runnable;Ljava/lang/Runnable;)V
    .locals 3

    .line 1
    :try_start_0
    iget-object v0, p0, Lawg;->d:Ljava/util/concurrent/Executor;

    .line 2
    .line 3
    new-instance v1, Lpf;

    .line 4
    .line 5
    const/16 v2, 0x8

    .line 6
    .line 7
    invoke-direct {v1, p0, p2, p1, v2}, Lpf;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 8
    .line 9
    .line 10
    invoke-interface {v0, v1}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V
    :try_end_0
    .catch Ljava/util/concurrent/RejectedExecutionException; {:try_start_0 .. :try_end_0} :catch_0

    .line 11
    .line 12
    .line 13
    goto :goto_0

    .line 14
    :catch_0
    move-exception p0

    .line 15
    const-string p1, "DefaultSurfaceProcessor"

    .line 16
    .line 17
    const-string v0, "Unable to executor runnable"

    .line 18
    .line 19
    invoke-static {p1, v0, p0}, Lamq;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 20
    .line 21
    .line 22
    invoke-interface {p2}, Ljava/lang/Runnable;->run()V

    .line 23
    .line 24
    .line 25
    :goto_0
    return-void
.end method

.method public final d()V
    .locals 2

    .line 1
    iget-object v0, p0, Lawg;->f:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    invoke-virtual {v0, v1}, Ljava/util/concurrent/atomic/AtomicBoolean;->getAndSet(Z)Z

    .line 5
    .line 6
    .line 7
    move-result v0

    .line 8
    if-nez v0, :cond_0

    .line 9
    .line 10
    new-instance v0, Laos;

    .line 11
    .line 12
    const/16 v1, 0xf

    .line 13
    .line 14
    invoke-direct {v0, p0, v1}, Laos;-><init>(Ljava/lang/Object;I)V

    .line 15
    .line 16
    .line 17
    invoke-virtual {p0, v0}, Lawg;->b(Ljava/lang/Runnable;)V

    .line 18
    .line 19
    .line 20
    :cond_0
    return-void
.end method

.method public final onFrameAvailable(Landroid/graphics/SurfaceTexture;)V
    .locals 35

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    const-string v2, "glBindTexture"

    .line 4
    .line 5
    const-string v3, "glActiveTexture"

    .line 6
    .line 7
    const-string v4, "DefaultSurfaceProcessor"

    .line 8
    .line 9
    iget-object v0, v1, Lawg;->f:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 10
    .line 11
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 12
    .line 13
    .line 14
    move-result v0

    .line 15
    if-nez v0, :cond_15

    .line 16
    .line 17
    :try_start_0
    invoke-virtual/range {p1 .. p1}, Landroid/graphics/SurfaceTexture;->updateTexImage()V
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_8

    .line 18
    .line 19
    .line 20
    iget-object v0, v1, Lawg;->l:[F

    .line 21
    .line 22
    move-object/from16 v5, p1

    .line 23
    .line 24
    invoke-virtual {v5, v0}, Landroid/graphics/SurfaceTexture;->getTransformMatrix([F)V

    .line 25
    .line 26
    .line 27
    iget-boolean v0, v1, Lawg;->i:Z

    .line 28
    .line 29
    const-string v6, "OpenGlRenderer"

    .line 30
    .line 31
    const/4 v7, 0x1

    .line 32
    if-eqz v0, :cond_2

    .line 33
    .line 34
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 35
    .line 36
    const/16 v9, 0x21

    .line 37
    .line 38
    if-lt v0, v9, :cond_2

    .line 39
    .line 40
    :try_start_1
    invoke-static {v5}, Lan$$ExternalSyntheticApiModelOutline0;->m(Landroid/graphics/SurfaceTexture;)I

    .line 41
    .line 42
    .line 43
    move-result v0

    .line 44
    iget v9, v1, Lawg;->j:I

    .line 45
    .line 46
    const/4 v10, 0x3

    .line 47
    if-eq v0, v9, :cond_0

    .line 48
    .line 49
    invoke-static {v4, v10}, Lamq;->f(Ljava/lang/String;I)Z

    .line 50
    .line 51
    .line 52
    iput v0, v1, Lawg;->j:I

    .line 53
    .line 54
    :cond_0
    iget-object v9, v1, Lawg;->b:Lawi;

    .line 55
    .line 56
    invoke-static {v0}, Lan$$ExternalSyntheticApiModelOutline0;->m(I)I

    .line 57
    .line 58
    .line 59
    move-result v0

    .line 60
    const/high16 v11, 0x8000000

    .line 61
    .line 62
    if-ne v0, v11, :cond_1

    .line 63
    .line 64
    move v0, v7

    .line 65
    goto :goto_0

    .line 66
    :cond_1
    const/4 v0, 0x0

    .line 67
    :goto_0
    iget-object v11, v9, Lawi;->a:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 68
    .line 69
    invoke-static {v11, v7}, Laxg;->h(Ljava/util/concurrent/atomic/AtomicBoolean;Z)V

    .line 70
    .line 71
    .line 72
    iget-object v11, v9, Lawi;->c:Ljava/lang/Thread;

    .line 73
    .line 74
    invoke-static {v11}, Laxg;->g(Ljava/lang/Thread;)V

    .line 75
    .line 76
    .line 77
    iget-boolean v11, v9, Lawi;->m:Z

    .line 78
    .line 79
    if-eq v11, v0, :cond_2

    .line 80
    .line 81
    invoke-static {v6, v10}, Lamq;->f(Ljava/lang/String;I)Z

    .line 82
    .line 83
    .line 84
    iput-boolean v0, v9, Lawi;->m:Z

    .line 85
    .line 86
    invoke-virtual {v9}, Lawi;->h()V
    :try_end_1
    .catch Ljava/lang/RuntimeException; {:try_start_1 .. :try_end_1} :catch_0

    .line 87
    .line 88
    .line 89
    goto :goto_1

    .line 90
    :catch_0
    move-exception v0

    .line 91
    const-string v9, "Failed to update the input color range."

    .line 92
    .line 93
    invoke-static {v4, v9, v0}, Lamq;->b(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 94
    .line 95
    .line 96
    :cond_2
    :goto_1
    iget-object v0, v1, Lawg;->g:Ljava/util/Map;

    .line 97
    .line 98
    invoke-interface {v0}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 99
    .line 100
    .line 101
    move-result-object v0

    .line 102
    invoke-interface {v0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 103
    .line 104
    .line 105
    move-result-object v9

    .line 106
    const/4 v11, 0x0

    .line 107
    :goto_2
    invoke-interface {v9}, Ljava/util/Iterator;->hasNext()Z

    .line 108
    .line 109
    .line 110
    move-result v0

    .line 111
    const-string v12, "glDrawArrays"

    .line 112
    .line 113
    if-eqz v0, :cond_b

    .line 114
    .line 115
    invoke-interface {v9}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 116
    .line 117
    .line 118
    move-result-object v0

    .line 119
    check-cast v0, Ljava/util/Map$Entry;

    .line 120
    .line 121
    invoke-interface {v0}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 122
    .line 123
    .line 124
    move-result-object v15

    .line 125
    check-cast v15, Landroid/view/Surface;

    .line 126
    .line 127
    invoke-interface {v0}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 128
    .line 129
    .line 130
    move-result-object v0

    .line 131
    check-cast v0, Lawq;

    .line 132
    .line 133
    iget-object v10, v1, Lawg;->m:[F

    .line 134
    .line 135
    iget-object v13, v1, Lawg;->l:[F

    .line 136
    .line 137
    invoke-virtual {v0, v10, v13, v7}, Lawq;->c([F[FZ)V

    .line 138
    .line 139
    .line 140
    iget v13, v0, Lawq;->a:I

    .line 141
    .line 142
    const/16 v14, 0x22

    .line 143
    .line 144
    if-ne v13, v14, :cond_7

    .line 145
    .line 146
    :try_start_2
    iget-object v0, v1, Lawg;->b:Lawi;

    .line 147
    .line 148
    invoke-virtual {v5}, Landroid/graphics/SurfaceTexture;->getTimestamp()J

    .line 149
    .line 150
    .line 151
    move-result-wide v13

    .line 152
    iget-object v8, v0, Lawi;->a:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 153
    .line 154
    invoke-static {v8, v7}, Laxg;->h(Ljava/util/concurrent/atomic/AtomicBoolean;Z)V

    .line 155
    .line 156
    .line 157
    iget-object v8, v0, Lawi;->c:Ljava/lang/Thread;

    .line 158
    .line 159
    invoke-static {v8}, Laxg;->g(Ljava/lang/Thread;)V

    .line 160
    .line 161
    .line 162
    invoke-virtual {v0, v15}, Lawi;->b(Landroid/view/Surface;)Laxj;

    .line 163
    .line 164
    .line 165
    move-result-object v8

    .line 166
    sget-object v7, Laxg;->g:Laxj;

    .line 167
    .line 168
    if-ne v8, v7, :cond_4

    .line 169
    .line 170
    invoke-virtual {v0, v15}, Lawi;->a(Landroid/view/Surface;)Laxj;

    .line 171
    .line 172
    .line 173
    move-result-object v8

    .line 174
    if-eqz v8, :cond_3

    .line 175
    .line 176
    iget-object v7, v0, Lawi;->b:Ljava/util/Map;

    .line 177
    .line 178
    invoke-interface {v7, v15, v8}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 179
    .line 180
    .line 181
    goto :goto_3

    .line 182
    :cond_3
    move-object/from16 v17, v2

    .line 183
    .line 184
    move-object/from16 v18, v3

    .line 185
    .line 186
    goto/16 :goto_9

    .line 187
    .line 188
    :cond_4
    :goto_3
    iget-object v7, v0, Lawi;->i:Landroid/view/Surface;

    .line 189
    .line 190
    if-eq v15, v7, :cond_5

    .line 191
    .line 192
    iget-object v7, v8, Laxj;->a:Landroid/opengl/EGLSurface;

    .line 193
    .line 194
    invoke-virtual {v0, v7}, Lawi;->c(Landroid/opengl/EGLSurface;)V

    .line 195
    .line 196
    .line 197
    iput-object v15, v0, Lawi;->i:Landroid/view/Surface;

    .line 198
    .line 199
    iget v7, v8, Laxj;->b:I
    :try_end_2
    .catch Ljava/lang/RuntimeException; {:try_start_2 .. :try_end_2} :catch_3

    .line 200
    .line 201
    move-object/from16 v17, v2

    .line 202
    .line 203
    :try_start_3
    iget v2, v8, Laxj;->c:I
    :try_end_3
    .catch Ljava/lang/RuntimeException; {:try_start_3 .. :try_end_3} :catch_1

    .line 204
    .line 205
    move-object/from16 v18, v3

    .line 206
    .line 207
    const/4 v3, 0x0

    .line 208
    :try_start_4
    invoke-static {v3, v3, v7, v2}, Landroid/opengl/GLES20;->glViewport(IIII)V

    .line 209
    .line 210
    .line 211
    invoke-static {v3, v3, v7, v2}, Landroid/opengl/GLES20;->glScissor(IIII)V

    .line 212
    .line 213
    .line 214
    goto :goto_4

    .line 215
    :catch_1
    move-exception v0

    .line 216
    goto :goto_5

    .line 217
    :cond_5
    move-object/from16 v17, v2

    .line 218
    .line 219
    move-object/from16 v18, v3

    .line 220
    .line 221
    :goto_4
    iget-object v2, v0, Lawi;->k:Laxe;

    .line 222
    .line 223
    invoke-static {v2}, Lbou;->m(Ljava/lang/Object;)V

    .line 224
    .line 225
    .line 226
    instance-of v3, v2, Laxf;

    .line 227
    .line 228
    if-eqz v3, :cond_6

    .line 229
    .line 230
    check-cast v2, Laxf;

    .line 231
    .line 232
    invoke-virtual {v2, v10}, Laxf;->g([F)V

    .line 233
    .line 234
    .line 235
    :cond_6
    const/4 v2, 0x4

    .line 236
    const/4 v3, 0x5

    .line 237
    const/4 v7, 0x0

    .line 238
    invoke-static {v3, v7, v2}, Landroid/opengl/GLES20;->glDrawArrays(III)V

    .line 239
    .line 240
    .line 241
    invoke-static {v12}, Laxg;->f(Ljava/lang/String;)V

    .line 242
    .line 243
    .line 244
    iget-object v2, v0, Lawi;->d:Landroid/opengl/EGLDisplay;

    .line 245
    .line 246
    iget-object v3, v8, Laxj;->a:Landroid/opengl/EGLSurface;

    .line 247
    .line 248
    invoke-static {v2, v3, v13, v14}, Landroid/opengl/EGLExt;->eglPresentationTimeANDROID(Landroid/opengl/EGLDisplay;Landroid/opengl/EGLSurface;J)Z

    .line 249
    .line 250
    .line 251
    iget-object v2, v0, Lawi;->d:Landroid/opengl/EGLDisplay;

    .line 252
    .line 253
    invoke-static {v2, v3}, Landroid/opengl/EGL14;->eglSwapBuffers(Landroid/opengl/EGLDisplay;Landroid/opengl/EGLSurface;)Z

    .line 254
    .line 255
    .line 256
    move-result v2

    .line 257
    if-nez v2, :cond_a

    .line 258
    .line 259
    const-string v2, "Failed to swap buffers with EGL error: 0x"

    .line 260
    .line 261
    invoke-static {}, Landroid/opengl/EGL14;->eglGetError()I

    .line 262
    .line 263
    .line 264
    move-result v3

    .line 265
    invoke-static {v3}, Ljava/lang/Integer;->toHexString(I)Ljava/lang/String;

    .line 266
    .line 267
    .line 268
    move-result-object v3

    .line 269
    invoke-static {v3}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 270
    .line 271
    .line 272
    move-result-object v3

    .line 273
    invoke-virtual {v2, v3}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 274
    .line 275
    .line 276
    move-result-object v2

    .line 277
    invoke-static {v6, v2}, Lamq;->d(Ljava/lang/String;Ljava/lang/String;)V

    .line 278
    .line 279
    .line 280
    const/4 v3, 0x0

    .line 281
    invoke-virtual {v0, v15, v3}, Lawi;->f(Landroid/view/Surface;Z)V
    :try_end_4
    .catch Ljava/lang/RuntimeException; {:try_start_4 .. :try_end_4} :catch_2

    .line 282
    .line 283
    .line 284
    goto :goto_9

    .line 285
    :catch_2
    move-exception v0

    .line 286
    goto :goto_6

    .line 287
    :catch_3
    move-exception v0

    .line 288
    move-object/from16 v17, v2

    .line 289
    .line 290
    :goto_5
    move-object/from16 v18, v3

    .line 291
    .line 292
    :goto_6
    const-string v2, "Failed to render with OpenGL."

    .line 293
    .line 294
    invoke-static {v4, v2, v0}, Lamq;->b(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 295
    .line 296
    .line 297
    goto :goto_9

    .line 298
    :cond_7
    move-object/from16 v17, v2

    .line 299
    .line 300
    move-object/from16 v18, v3

    .line 301
    .line 302
    const/16 v2, 0x100

    .line 303
    .line 304
    if-ne v13, v2, :cond_8

    .line 305
    .line 306
    const/4 v2, 0x1

    .line 307
    goto :goto_7

    .line 308
    :cond_8
    const/4 v2, 0x0

    .line 309
    :goto_7
    const-string v3, "Unsupported format: "

    .line 310
    .line 311
    invoke-static {v13, v3}, La;->cd(ILjava/lang/String;)Ljava/lang/String;

    .line 312
    .line 313
    .line 314
    move-result-object v3

    .line 315
    invoke-static {v2, v3}, Lbou;->i(ZLjava/lang/String;)V

    .line 316
    .line 317
    .line 318
    if-nez v11, :cond_9

    .line 319
    .line 320
    const/4 v2, 0x1

    .line 321
    goto :goto_8

    .line 322
    :cond_9
    const/4 v2, 0x0

    .line 323
    :goto_8
    const-string v3, "Only one JPEG output is supported."

    .line 324
    .line 325
    invoke-static {v2, v3}, Lbou;->i(ZLjava/lang/String;)V

    .line 326
    .line 327
    .line 328
    iget-object v0, v0, Lawq;->b:Landroid/util/Size;

    .line 329
    .line 330
    new-instance v11, Lactp;

    .line 331
    .line 332
    invoke-virtual {v10}, [F->clone()Ljava/lang/Object;

    .line 333
    .line 334
    .line 335
    move-result-object v2

    .line 336
    check-cast v2, [F

    .line 337
    .line 338
    invoke-direct {v11, v15, v0, v2}, Lactp;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 339
    .line 340
    .line 341
    :cond_a
    :goto_9
    move-object/from16 v2, v17

    .line 342
    .line 343
    move-object/from16 v3, v18

    .line 344
    .line 345
    const/4 v7, 0x1

    .line 346
    goto/16 :goto_2

    .line 347
    .line 348
    :cond_b
    move-object/from16 v17, v2

    .line 349
    .line 350
    move-object/from16 v18, v3

    .line 351
    .line 352
    :try_start_5
    iget-object v0, v1, Lawg;->k:Ljava/util/List;

    .line 353
    .line 354
    invoke-interface {v0}, Ljava/util/List;->isEmpty()Z

    .line 355
    .line 356
    .line 357
    move-result v2

    .line 358
    if-nez v2, :cond_15

    .line 359
    .line 360
    if-nez v11, :cond_c

    .line 361
    .line 362
    new-instance v0, Ljava/lang/Exception;

    .line 363
    .line 364
    const-string v2, "Failed to snapshot: no JPEG Surface."

    .line 365
    .line 366
    invoke-direct {v0, v2}, Ljava/lang/Exception;-><init>(Ljava/lang/String;)V

    .line 367
    .line 368
    .line 369
    invoke-direct {v1, v0}, Lawg;->e(Ljava/lang/Throwable;)V
    :try_end_5
    .catch Ljava/lang/RuntimeException; {:try_start_5 .. :try_end_5} :catch_7

    .line 370
    .line 371
    .line 372
    return-void

    .line 373
    :cond_c
    :try_start_6
    new-instance v2, Ljava/io/ByteArrayOutputStream;

    .line 374
    .line 375
    invoke-direct {v2}, Ljava/io/ByteArrayOutputStream;-><init>()V
    :try_end_6
    .catch Ljava/io/IOException; {:try_start_6 .. :try_end_6} :catch_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_4

    .line 376
    .line 377
    .line 378
    :try_start_7
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 379
    .line 380
    .line 381
    move-result-object v0
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_2

    .line 382
    const/4 v4, 0x0

    .line 383
    const/4 v5, -0x1

    .line 384
    const/4 v6, 0x0

    .line 385
    const/4 v7, -0x1

    .line 386
    :goto_a
    :try_start_8
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 387
    .line 388
    .line 389
    move-result v8

    .line 390
    if-eqz v8, :cond_13

    .line 391
    .line 392
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 393
    .line 394
    .line 395
    move-result-object v8

    .line 396
    check-cast v8, Lawf;

    .line 397
    .line 398
    iget v9, v8, Lawf;->b:I

    .line 399
    .line 400
    if-ne v5, v9, :cond_d

    .line 401
    .line 402
    if-eqz v4, :cond_d

    .line 403
    .line 404
    move-object/from16 v26, v0

    .line 405
    .line 406
    goto/16 :goto_c

    .line 407
    .line 408
    :cond_d
    if-eqz v4, :cond_e

    .line 409
    .line 410
    invoke-virtual {v4}, Landroid/graphics/Bitmap;->recycle()V

    .line 411
    .line 412
    .line 413
    const/4 v4, 0x0

    .line 414
    :cond_e
    iget-object v5, v11, Lactp;->b:Ljava/lang/Object;

    .line 415
    .line 416
    check-cast v5, Landroid/util/Size;

    .line 417
    .line 418
    iget-object v7, v11, Lactp;->c:Ljava/lang/Object;

    .line 419
    .line 420
    check-cast v7, [F

    .line 421
    .line 422
    invoke-virtual {v7}, [F->clone()Ljava/lang/Object;

    .line 423
    .line 424
    .line 425
    move-result-object v7

    .line 426
    check-cast v7, [F

    .line 427
    .line 428
    int-to-float v10, v9

    .line 429
    invoke-static {v7, v10}, Lauh;->c([FF)V

    .line 430
    .line 431
    .line 432
    invoke-static {v7}, Lauh;->d([F)V

    .line 433
    .line 434
    .line 435
    invoke-static {v5, v9}, Lauk;->h(Landroid/util/Size;I)Landroid/util/Size;

    .line 436
    .line 437
    .line 438
    move-result-object v5

    .line 439
    iget-object v10, v1, Lawg;->b:Lawi;

    .line 440
    .line 441
    invoke-virtual {v5}, Landroid/util/Size;->getWidth()I

    .line 442
    .line 443
    .line 444
    move-result v13

    .line 445
    invoke-virtual {v5}, Landroid/util/Size;->getHeight()I

    .line 446
    .line 447
    .line 448
    move-result v14

    .line 449
    mul-int/2addr v13, v14

    .line 450
    shl-int/lit8 v13, v13, 0x2

    .line 451
    .line 452
    invoke-static {v13}, Ljava/nio/ByteBuffer;->allocateDirect(I)Ljava/nio/ByteBuffer;

    .line 453
    .line 454
    .line 455
    move-result-object v25

    .line 456
    invoke-virtual/range {v25 .. v25}, Ljava/nio/ByteBuffer;->capacity()I

    .line 457
    .line 458
    .line 459
    move-result v13

    .line 460
    invoke-virtual {v5}, Landroid/util/Size;->getWidth()I

    .line 461
    .line 462
    .line 463
    move-result v14

    .line 464
    invoke-virtual {v5}, Landroid/util/Size;->getHeight()I

    .line 465
    .line 466
    .line 467
    move-result v15

    .line 468
    mul-int/2addr v14, v15

    .line 469
    shl-int/lit8 v14, v14, 0x2

    .line 470
    .line 471
    if-ne v13, v14, :cond_f

    .line 472
    .line 473
    const/4 v13, 0x1

    .line 474
    goto :goto_b

    .line 475
    :cond_f
    const/4 v13, 0x0

    .line 476
    :goto_b
    const-string v14, "ByteBuffer capacity is not equal to width * height * 4."

    .line 477
    .line 478
    invoke-static {v13, v14}, Lbou;->h(ZLjava/lang/Object;)V

    .line 479
    .line 480
    .line 481
    invoke-virtual/range {v25 .. v25}, Ljava/nio/ByteBuffer;->isDirect()Z

    .line 482
    .line 483
    .line 484
    move-result v13

    .line 485
    const-string v14, "ByteBuffer is not direct."

    .line 486
    .line 487
    invoke-static {v13, v14}, Lbou;->h(ZLjava/lang/Object;)V

    .line 488
    .line 489
    .line 490
    sget-object v13, Laxg;->a:[I

    .line 491
    .line 492
    const/4 v13, 0x1

    .line 493
    new-array v14, v13, [I

    .line 494
    .line 495
    const/4 v15, 0x0

    .line 496
    invoke-static {v13, v14, v15}, Landroid/opengl/GLES20;->glGenTextures(I[II)V

    .line 497
    .line 498
    .line 499
    const-string v13, "glGenTextures"

    .line 500
    .line 501
    invoke-static {v13}, Laxg;->f(Ljava/lang/String;)V

    .line 502
    .line 503
    .line 504
    aget v13, v14, v15

    .line 505
    .line 506
    const v14, 0x84c1

    .line 507
    .line 508
    .line 509
    invoke-static {v14}, Landroid/opengl/GLES20;->glActiveTexture(I)V

    .line 510
    .line 511
    .line 512
    invoke-static/range {v18 .. v18}, Laxg;->f(Ljava/lang/String;)V

    .line 513
    .line 514
    .line 515
    const/16 v14, 0xde1

    .line 516
    .line 517
    invoke-static {v14, v13}, Landroid/opengl/GLES20;->glBindTexture(II)V

    .line 518
    .line 519
    .line 520
    invoke-static/range {v17 .. v17}, Laxg;->f(Ljava/lang/String;)V

    .line 521
    .line 522
    .line 523
    invoke-virtual {v5}, Landroid/util/Size;->getWidth()I

    .line 524
    .line 525
    .line 526
    move-result v29

    .line 527
    invoke-virtual {v5}, Landroid/util/Size;->getHeight()I

    .line 528
    .line 529
    .line 530
    move-result v30

    .line 531
    const/16 v33, 0x1401

    .line 532
    .line 533
    const/16 v34, 0x0

    .line 534
    .line 535
    const/16 v26, 0xde1

    .line 536
    .line 537
    const/16 v27, 0x0

    .line 538
    .line 539
    const/16 v28, 0x1907

    .line 540
    .line 541
    const/16 v31, 0x0

    .line 542
    .line 543
    const/16 v32, 0x1907

    .line 544
    .line 545
    invoke-static/range {v26 .. v34}, Landroid/opengl/GLES20;->glTexImage2D(IIIIIIIILjava/nio/Buffer;)V

    .line 546
    .line 547
    .line 548
    const-string v15, "glTexImage2D"

    .line 549
    .line 550
    invoke-static {v15}, Laxg;->f(Ljava/lang/String;)V

    .line 551
    .line 552
    .line 553
    const/16 v15, 0x2800

    .line 554
    .line 555
    const/16 v3, 0x2601

    .line 556
    .line 557
    invoke-static {v14, v15, v3}, Landroid/opengl/GLES20;->glTexParameteri(III)V

    .line 558
    .line 559
    .line 560
    const/16 v15, 0x2801

    .line 561
    .line 562
    invoke-static {v14, v15, v3}, Landroid/opengl/GLES20;->glTexParameteri(III)V

    .line 563
    .line 564
    .line 565
    const/4 v3, 0x1

    .line 566
    new-array v15, v3, [I

    .line 567
    .line 568
    const/4 v14, 0x0

    .line 569
    invoke-static {v3, v15, v14}, Landroid/opengl/GLES20;->glGenFramebuffers(I[II)V

    .line 570
    .line 571
    .line 572
    const-string v3, "glGenFramebuffers"

    .line 573
    .line 574
    invoke-static {v3}, Laxg;->f(Ljava/lang/String;)V

    .line 575
    .line 576
    .line 577
    aget v3, v15, v14

    .line 578
    .line 579
    const v15, 0x8d40

    .line 580
    .line 581
    .line 582
    invoke-static {v15, v3}, Landroid/opengl/GLES20;->glBindFramebuffer(II)V

    .line 583
    .line 584
    .line 585
    const-string v16, "glBindFramebuffer"

    .line 586
    .line 587
    invoke-static/range {v16 .. v16}, Laxg;->f(Ljava/lang/String;)V

    .line 588
    .line 589
    .line 590
    move-object/from16 v26, v0

    .line 591
    .line 592
    const v0, 0x8ce0

    .line 593
    .line 594
    .line 595
    move/from16 v27, v3

    .line 596
    .line 597
    const/16 v3, 0xde1

    .line 598
    .line 599
    invoke-static {v15, v0, v3, v13, v14}, Landroid/opengl/GLES20;->glFramebufferTexture2D(IIIII)V

    .line 600
    .line 601
    .line 602
    const-string v0, "glFramebufferTexture2D"

    .line 603
    .line 604
    invoke-static {v0}, Laxg;->f(Ljava/lang/String;)V

    .line 605
    .line 606
    .line 607
    const v0, 0x84c0

    .line 608
    .line 609
    .line 610
    invoke-static {v0}, Landroid/opengl/GLES20;->glActiveTexture(I)V

    .line 611
    .line 612
    .line 613
    invoke-static/range {v18 .. v18}, Laxg;->f(Ljava/lang/String;)V

    .line 614
    .line 615
    .line 616
    iget v0, v10, Lawi;->n:I

    .line 617
    .line 618
    const v3, 0x8d65

    .line 619
    .line 620
    .line 621
    invoke-static {v3, v0}, Landroid/opengl/GLES20;->glBindTexture(II)V

    .line 622
    .line 623
    .line 624
    invoke-static/range {v17 .. v17}, Laxg;->f(Ljava/lang/String;)V

    .line 625
    .line 626
    .line 627
    const/4 v3, 0x0

    .line 628
    iput-object v3, v10, Lawi;->i:Landroid/view/Surface;

    .line 629
    .line 630
    invoke-virtual {v5}, Landroid/util/Size;->getWidth()I

    .line 631
    .line 632
    .line 633
    move-result v0

    .line 634
    invoke-virtual {v5}, Landroid/util/Size;->getHeight()I

    .line 635
    .line 636
    .line 637
    move-result v3

    .line 638
    const/4 v14, 0x0

    .line 639
    invoke-static {v14, v14, v0, v3}, Landroid/opengl/GLES20;->glViewport(IIII)V

    .line 640
    .line 641
    .line 642
    invoke-virtual {v5}, Landroid/util/Size;->getWidth()I

    .line 643
    .line 644
    .line 645
    move-result v0

    .line 646
    invoke-virtual {v5}, Landroid/util/Size;->getHeight()I

    .line 647
    .line 648
    .line 649
    move-result v3

    .line 650
    invoke-static {v14, v14, v0, v3}, Landroid/opengl/GLES20;->glScissor(IIII)V

    .line 651
    .line 652
    .line 653
    iget-object v0, v10, Lawi;->k:Laxe;

    .line 654
    .line 655
    invoke-static {v0}, Lbou;->m(Ljava/lang/Object;)V

    .line 656
    .line 657
    .line 658
    instance-of v3, v0, Laxf;

    .line 659
    .line 660
    if-eqz v3, :cond_10

    .line 661
    .line 662
    check-cast v0, Laxf;

    .line 663
    .line 664
    invoke-virtual {v0, v7}, Laxf;->g([F)V

    .line 665
    .line 666
    .line 667
    :cond_10
    const/4 v0, 0x4

    .line 668
    const/4 v3, 0x5

    .line 669
    const/4 v14, 0x0

    .line 670
    invoke-static {v3, v14, v0}, Landroid/opengl/GLES20;->glDrawArrays(III)V

    .line 671
    .line 672
    .line 673
    invoke-static {v12}, Laxg;->f(Ljava/lang/String;)V

    .line 674
    .line 675
    .line 676
    invoke-virtual {v5}, Landroid/util/Size;->getWidth()I

    .line 677
    .line 678
    .line 679
    move-result v21

    .line 680
    invoke-virtual {v5}, Landroid/util/Size;->getHeight()I

    .line 681
    .line 682
    .line 683
    move-result v22

    .line 684
    const/16 v23, 0x1908

    .line 685
    .line 686
    const/16 v24, 0x1401

    .line 687
    .line 688
    const/16 v19, 0x0

    .line 689
    .line 690
    const/16 v20, 0x0

    .line 691
    .line 692
    invoke-static/range {v19 .. v25}, Landroid/opengl/GLES20;->glReadPixels(IIIIIILjava/nio/Buffer;)V

    .line 693
    .line 694
    .line 695
    move-object/from16 v7, v25

    .line 696
    .line 697
    const-string v14, "glReadPixels"

    .line 698
    .line 699
    invoke-static {v14}, Laxg;->f(Ljava/lang/String;)V

    .line 700
    .line 701
    .line 702
    const/4 v14, 0x0

    .line 703
    invoke-static {v15, v14}, Landroid/opengl/GLES20;->glBindFramebuffer(II)V

    .line 704
    .line 705
    .line 706
    filled-new-array {v13}, [I

    .line 707
    .line 708
    .line 709
    move-result-object v13

    .line 710
    const/4 v15, 0x1

    .line 711
    invoke-static {v15, v13, v14}, Landroid/opengl/GLES20;->glDeleteTextures(I[II)V

    .line 712
    .line 713
    .line 714
    const-string v13, "glDeleteTextures"

    .line 715
    .line 716
    invoke-static {v13}, Laxg;->f(Ljava/lang/String;)V

    .line 717
    .line 718
    .line 719
    filled-new-array/range {v27 .. v27}, [I

    .line 720
    .line 721
    .line 722
    move-result-object v13

    .line 723
    invoke-static {v15, v13, v14}, Landroid/opengl/GLES20;->glDeleteFramebuffers(I[II)V

    .line 724
    .line 725
    .line 726
    const-string v13, "glDeleteFramebuffers"

    .line 727
    .line 728
    invoke-static {v13}, Laxg;->f(Ljava/lang/String;)V

    .line 729
    .line 730
    .line 731
    iget v10, v10, Lawi;->n:I

    .line 732
    .line 733
    invoke-static {v10}, Lawi;->j(I)V

    .line 734
    .line 735
    .line 736
    invoke-virtual {v5}, Landroid/util/Size;->getWidth()I

    .line 737
    .line 738
    .line 739
    move-result v10

    .line 740
    invoke-virtual {v5}, Landroid/util/Size;->getHeight()I

    .line 741
    .line 742
    .line 743
    move-result v13

    .line 744
    sget-object v0, Landroid/graphics/Bitmap$Config;->ARGB_8888:Landroid/graphics/Bitmap$Config;

    .line 745
    .line 746
    invoke-static {v10, v13, v0}, Landroid/graphics/Bitmap;->createBitmap(IILandroid/graphics/Bitmap$Config;)Landroid/graphics/Bitmap;

    .line 747
    .line 748
    .line 749
    move-result-object v0

    .line 750
    invoke-virtual {v7}, Ljava/nio/ByteBuffer;->rewind()Ljava/nio/Buffer;

    .line 751
    .line 752
    .line 753
    invoke-virtual {v5}, Landroid/util/Size;->getWidth()I

    .line 754
    .line 755
    .line 756
    move-result v5

    .line 757
    shl-int/lit8 v5, v5, 0x2

    .line 758
    .line 759
    invoke-static {v0, v7, v5}, Landroidx/camera/core/ImageProcessingUtil;->b(Landroid/graphics/Bitmap;Ljava/nio/ByteBuffer;I)V

    .line 760
    .line 761
    .line 762
    move-object v4, v0

    .line 763
    move v5, v9

    .line 764
    const/4 v7, -0x1

    .line 765
    :goto_c
    iget v0, v8, Lawf;->a:I

    .line 766
    .line 767
    if-eq v7, v0, :cond_11

    .line 768
    .line 769
    invoke-virtual {v2}, Ljava/io/ByteArrayOutputStream;->reset()V

    .line 770
    .line 771
    .line 772
    sget-object v6, Landroid/graphics/Bitmap$CompressFormat;->JPEG:Landroid/graphics/Bitmap$CompressFormat;

    .line 773
    .line 774
    invoke-virtual {v4, v6, v0, v2}, Landroid/graphics/Bitmap;->compress(Landroid/graphics/Bitmap$CompressFormat;ILjava/io/OutputStream;)Z

    .line 775
    .line 776
    .line 777
    invoke-virtual {v2}, Ljava/io/ByteArrayOutputStream;->toByteArray()[B

    .line 778
    .line 779
    .line 780
    move-result-object v6

    .line 781
    move v7, v0

    .line 782
    :cond_11
    iget-object v0, v11, Lactp;->a:Ljava/lang/Object;

    .line 783
    .line 784
    check-cast v0, Landroid/view/Surface;

    .line 785
    .line 786
    invoke-static {v6}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 787
    .line 788
    .line 789
    move-result-object v9

    .line 790
    check-cast v9, [B

    .line 791
    .line 792
    sget v10, Landroidx/camera/core/ImageProcessingUtil;->a:I

    .line 793
    .line 794
    invoke-static {v9}, Lbou;->m(Ljava/lang/Object;)V

    .line 795
    .line 796
    .line 797
    invoke-static {v0}, Lbou;->m(Ljava/lang/Object;)V

    .line 798
    .line 799
    .line 800
    invoke-static {v9, v0}, Landroidx/camera/core/ImageProcessingUtil;->nativeWriteJpegToSurface([BLandroid/view/Surface;)I

    .line 801
    .line 802
    .line 803
    move-result v0

    .line 804
    if-eqz v0, :cond_12

    .line 805
    .line 806
    const-string v0, "ImageProcessingUtil"

    .line 807
    .line 808
    const-string v9, "Failed to enqueue JPEG image."

    .line 809
    .line 810
    invoke-static {v0, v9}, Lamq;->a(Ljava/lang/String;Ljava/lang/String;)V

    .line 811
    .line 812
    .line 813
    :cond_12
    iget-object v0, v8, Lawf;->c:Lbdi;

    .line 814
    .line 815
    const/4 v8, 0x0

    .line 816
    invoke-virtual {v0, v8}, Lbdi;->b(Ljava/lang/Object;)Z

    .line 817
    .line 818
    .line 819
    invoke-interface/range {v26 .. v26}, Ljava/util/Iterator;->remove()V
    :try_end_8
    .catchall {:try_start_8 .. :try_end_8} :catchall_1

    .line 820
    .line 821
    .line 822
    move-object/from16 v0, v26

    .line 823
    .line 824
    goto/16 :goto_a

    .line 825
    .line 826
    :cond_13
    :try_start_9
    invoke-virtual {v2}, Ljava/io/ByteArrayOutputStream;->close()V
    :try_end_9
    .catch Ljava/io/IOException; {:try_start_9 .. :try_end_9} :catch_4
    .catchall {:try_start_9 .. :try_end_9} :catchall_0

    .line 827
    .line 828
    .line 829
    if-eqz v4, :cond_15

    .line 830
    .line 831
    :try_start_a
    invoke-virtual {v4}, Landroid/graphics/Bitmap;->recycle()V
    :try_end_a
    .catch Ljava/lang/RuntimeException; {:try_start_a .. :try_end_a} :catch_7

    .line 832
    .line 833
    .line 834
    goto :goto_11

    .line 835
    :catchall_0
    move-exception v0

    .line 836
    move-object v10, v4

    .line 837
    goto :goto_10

    .line 838
    :catch_4
    move-exception v0

    .line 839
    move-object v10, v4

    .line 840
    goto :goto_f

    .line 841
    :catchall_1
    move-exception v0

    .line 842
    move-object v3, v0

    .line 843
    move-object v10, v4

    .line 844
    goto :goto_d

    .line 845
    :catchall_2
    move-exception v0

    .line 846
    const/4 v8, 0x0

    .line 847
    move-object v3, v0

    .line 848
    move-object v10, v8

    .line 849
    :goto_d
    :try_start_b
    invoke-virtual {v2}, Ljava/io/ByteArrayOutputStream;->close()V
    :try_end_b
    .catchall {:try_start_b .. :try_end_b} :catchall_3

    .line 850
    .line 851
    .line 852
    goto :goto_e

    .line 853
    :catchall_3
    move-exception v0

    .line 854
    :try_start_c
    invoke-virtual {v3, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 855
    .line 856
    .line 857
    :goto_e
    throw v3
    :try_end_c
    .catch Ljava/io/IOException; {:try_start_c .. :try_end_c} :catch_5
    .catchall {:try_start_c .. :try_end_c} :catchall_5

    .line 858
    :catch_5
    move-exception v0

    .line 859
    goto :goto_f

    .line 860
    :catchall_4
    move-exception v0

    .line 861
    const/4 v8, 0x0

    .line 862
    move-object v10, v8

    .line 863
    goto :goto_10

    .line 864
    :catch_6
    move-exception v0

    .line 865
    const/4 v8, 0x0

    .line 866
    move-object v10, v8

    .line 867
    :goto_f
    :try_start_d
    invoke-direct {v1, v0}, Lawg;->e(Ljava/lang/Throwable;)V
    :try_end_d
    .catchall {:try_start_d .. :try_end_d} :catchall_5

    .line 868
    .line 869
    .line 870
    if-eqz v10, :cond_15

    .line 871
    .line 872
    :try_start_e
    invoke-virtual {v10}, Landroid/graphics/Bitmap;->recycle()V

    .line 873
    .line 874
    .line 875
    goto :goto_11

    .line 876
    :catchall_5
    move-exception v0

    .line 877
    :goto_10
    if-eqz v10, :cond_14

    .line 878
    .line 879
    invoke-virtual {v10}, Landroid/graphics/Bitmap;->recycle()V

    .line 880
    .line 881
    .line 882
    :cond_14
    throw v0
    :try_end_e
    .catch Ljava/lang/RuntimeException; {:try_start_e .. :try_end_e} :catch_7

    .line 883
    :catch_7
    move-exception v0

    .line 884
    invoke-direct {v1, v0}, Lawg;->e(Ljava/lang/Throwable;)V

    .line 885
    .line 886
    .line 887
    goto :goto_11

    .line 888
    :catch_8
    move-exception v0

    .line 889
    invoke-virtual {v0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 890
    .line 891
    .line 892
    invoke-virtual {v0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 893
    .line 894
    .line 895
    move-result-object v0

    .line 896
    const-string v1, "Failed to updateTexImage: "

    .line 897
    .line 898
    invoke-virtual {v1, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 899
    .line 900
    .line 901
    move-result-object v0

    .line 902
    invoke-static {v4, v0}, Lamq;->d(Ljava/lang/String;Ljava/lang/String;)V

    .line 903
    .line 904
    .line 905
    :cond_15
    :goto_11
    return-void
.end method
