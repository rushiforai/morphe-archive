.class public final Lawz;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Landroid/graphics/SurfaceTexture$OnFrameAvailableListener;
.implements Lawr;


# static fields
.field public static final a:Ljava/lang/ThreadLocal;


# instance fields
.field public final b:Lawu;

.field final c:Landroid/os/HandlerThread;

.field public final d:Ljava/util/concurrent/Executor;

.field public final e:Landroid/os/Handler;

.field public f:Z

.field public final g:Ljava/util/concurrent/atomic/AtomicBoolean;

.field public final h:Ljava/util/Map;

.field public i:Landroid/graphics/SurfaceTexture;

.field public j:Landroid/graphics/SurfaceTexture;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    new-instance v0, Lawx;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/ThreadLocal;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lawz;->a:Ljava/lang/ThreadLocal;

    .line 7
    .line 8
    return-void
.end method

.method public constructor <init>(Lalf;Lale;Lale;)V
    .locals 3

    .line 1
    sget-object v0, Ljava/util/Collections;->EMPTY_MAP:Ljava/util/Map;

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    const/4 v1, 0x0

    .line 7
    iput-boolean v1, p0, Lawz;->f:Z

    .line 8
    .line 9
    new-instance v2, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 10
    .line 11
    invoke-direct {v2, v1}, Ljava/util/concurrent/atomic/AtomicBoolean;-><init>(Z)V

    .line 12
    .line 13
    .line 14
    iput-object v2, p0, Lawz;->g:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 15
    .line 16
    new-instance v1, Ljava/util/LinkedHashMap;

    .line 17
    .line 18
    invoke-direct {v1}, Ljava/util/LinkedHashMap;-><init>()V

    .line 19
    .line 20
    .line 21
    iput-object v1, p0, Lawz;->h:Ljava/util/Map;

    .line 22
    .line 23
    new-instance v1, Landroid/os/HandlerThread;

    .line 24
    .line 25
    const-string v2, "CameraX-GL Thread"

    .line 26
    .line 27
    invoke-direct {v1, v2}, Landroid/os/HandlerThread;-><init>(Ljava/lang/String;)V

    .line 28
    .line 29
    .line 30
    iput-object v1, p0, Lawz;->c:Landroid/os/HandlerThread;

    .line 31
    .line 32
    invoke-virtual {v1}, Landroid/os/HandlerThread;->start()V

    .line 33
    .line 34
    .line 35
    new-instance v2, Landroid/os/Handler;

    .line 36
    .line 37
    invoke-virtual {v1}, Landroid/os/HandlerThread;->getLooper()Landroid/os/Looper;

    .line 38
    .line 39
    .line 40
    move-result-object v1

    .line 41
    invoke-direct {v2, v1}, Landroid/os/Handler;-><init>(Landroid/os/Looper;)V

    .line 42
    .line 43
    .line 44
    iput-object v2, p0, Lawz;->e:Landroid/os/Handler;

    .line 45
    .line 46
    new-instance v1, Lauo;

    .line 47
    .line 48
    invoke-direct {v1, v2}, Lauo;-><init>(Landroid/os/Handler;)V

    .line 49
    .line 50
    .line 51
    iput-object v1, p0, Lawz;->d:Ljava/util/concurrent/Executor;

    .line 52
    .line 53
    new-instance v1, Lawu;

    .line 54
    .line 55
    invoke-direct {v1, p2, p3}, Lawu;-><init>(Lale;Lale;)V

    .line 56
    .line 57
    .line 58
    iput-object v1, p0, Lawz;->b:Lawu;

    .line 59
    .line 60
    :try_start_0
    new-instance p2, Lawc;

    .line 61
    .line 62
    const/4 p3, 0x2

    .line 63
    invoke-direct {p2, p0, p1, v0, p3}, Lawc;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 64
    .line 65
    .line 66
    invoke-static {p2}, Lbou;->C(Lbdk;)Lycb;

    .line 67
    .line 68
    .line 69
    move-result-object p1
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_2

    .line 70
    :try_start_1
    invoke-interface {p1}, Lycb;->get()Ljava/lang/Object;
    :try_end_1
    .catch Ljava/util/concurrent/ExecutionException; {:try_start_1 .. :try_end_1} :catch_1
    .catch Ljava/lang/InterruptedException; {:try_start_1 .. :try_end_1} :catch_0
    .catch Ljava/lang/RuntimeException; {:try_start_1 .. :try_end_1} :catch_2

    .line 71
    .line 72
    .line 73
    return-void

    .line 74
    :catch_0
    move-exception p1

    .line 75
    goto :goto_0

    .line 76
    :catch_1
    move-exception p1

    .line 77
    :goto_0
    :try_start_2
    instance-of p2, p1, Ljava/util/concurrent/ExecutionException;

    .line 78
    .line 79
    if-eqz p2, :cond_0

    .line 80
    .line 81
    invoke-virtual {p1}, Ljava/lang/Exception;->getCause()Ljava/lang/Throwable;

    .line 82
    .line 83
    .line 84
    move-result-object p1

    .line 85
    :cond_0
    instance-of p2, p1, Ljava/lang/RuntimeException;

    .line 86
    .line 87
    if-eqz p2, :cond_1

    .line 88
    .line 89
    check-cast p1, Ljava/lang/RuntimeException;

    .line 90
    .line 91
    throw p1

    .line 92
    :cond_1
    new-instance p2, Ljava/lang/IllegalStateException;

    .line 93
    .line 94
    const-string p3, "Failed to create DefaultSurfaceProcessor"

    .line 95
    .line 96
    invoke-direct {p2, p3, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 97
    .line 98
    .line 99
    throw p2
    :try_end_2
    .catch Ljava/lang/RuntimeException; {:try_start_2 .. :try_end_2} :catch_2

    .line 100
    :catch_2
    move-exception p1

    .line 101
    invoke-virtual {p0}, Lawz;->d()V

    .line 102
    .line 103
    .line 104
    throw p1
.end method


# virtual methods
.method public final a()V
    .locals 3

    .line 1
    iget-boolean v0, p0, Lawz;->f:Z

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    sget-object v0, Lawz;->a:Ljava/lang/ThreadLocal;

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
    if-eqz v0, :cond_1

    .line 24
    .line 25
    iget-object v0, p0, Lawz;->h:Ljava/util/Map;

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
    invoke-interface {v0}, Ljava/util/Map;->clear()V

    .line 52
    .line 53
    .line 54
    iget-object v0, p0, Lawz;->b:Lawu;

    .line 55
    .line 56
    invoke-virtual {v0}, Lawi;->e()V

    .line 57
    .line 58
    .line 59
    iget-object p0, p0, Lawz;->c:Landroid/os/HandlerThread;

    .line 60
    .line 61
    invoke-virtual {p0}, Landroid/os/HandlerThread;->quit()Z

    .line 62
    .line 63
    .line 64
    :cond_1
    return-void
.end method

.method public final b(Ljava/lang/Runnable;)V
    .locals 2

    .line 1
    new-instance v0, Laww;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-direct {v0, v1}, Laww;-><init>(I)V

    .line 5
    .line 6
    .line 7
    invoke-virtual {p0, p1, v0}, Lawz;->c(Ljava/lang/Runnable;Ljava/lang/Runnable;)V

    .line 8
    .line 9
    .line 10
    return-void
.end method

.method public final c(Ljava/lang/Runnable;Ljava/lang/Runnable;)V
    .locals 3

    .line 1
    :try_start_0
    iget-object v0, p0, Lawz;->d:Ljava/util/concurrent/Executor;

    .line 2
    .line 3
    new-instance v1, Lpf;

    .line 4
    .line 5
    const/16 v2, 0xa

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
    const-string p1, "DualSurfaceProcessor"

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
    iget-object v0, p0, Lawz;->g:Ljava/util/concurrent/atomic/AtomicBoolean;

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
    new-instance v0, Lawn;

    .line 11
    .line 12
    const/4 v1, 0x5

    .line 13
    invoke-direct {v0, p0, v1}, Lawn;-><init>(Ljava/lang/Object;I)V

    .line 14
    .line 15
    .line 16
    invoke-virtual {p0, v0}, Lawz;->b(Ljava/lang/Runnable;)V

    .line 17
    .line 18
    .line 19
    :cond_0
    return-void
.end method

.method public final onFrameAvailable(Landroid/graphics/SurfaceTexture;)V
    .locals 16

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    const-string v2, "DualSurfaceProcessor"

    .line 4
    .line 5
    iget-object v0, v1, Lawz;->g:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 6
    .line 7
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    if-nez v0, :cond_3

    .line 12
    .line 13
    iget-object v0, v1, Lawz;->i:Landroid/graphics/SurfaceTexture;

    .line 14
    .line 15
    if-eqz v0, :cond_3

    .line 16
    .line 17
    iget-object v3, v1, Lawz;->j:Landroid/graphics/SurfaceTexture;

    .line 18
    .line 19
    if-eqz v3, :cond_3

    .line 20
    .line 21
    const/4 v3, 0x0

    .line 22
    const/4 v4, 0x1

    .line 23
    :try_start_0
    invoke-virtual {v0}, Landroid/graphics/SurfaceTexture;->updateTexImage()V
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_0

    .line 24
    .line 25
    .line 26
    move v0, v3

    .line 27
    goto :goto_0

    .line 28
    :catch_0
    move-exception v0

    .line 29
    invoke-virtual {v0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 30
    .line 31
    .line 32
    invoke-virtual {v0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 33
    .line 34
    .line 35
    move-result-object v0

    .line 36
    const-string v5, "Failed to updateTexImage for primary SurfaceTexture: "

    .line 37
    .line 38
    invoke-virtual {v5, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 39
    .line 40
    .line 41
    move-result-object v0

    .line 42
    invoke-static {v2, v0}, Lamq;->d(Ljava/lang/String;Ljava/lang/String;)V

    .line 43
    .line 44
    .line 45
    move v0, v4

    .line 46
    :goto_0
    :try_start_1
    iget-object v5, v1, Lawz;->j:Landroid/graphics/SurfaceTexture;

    .line 47
    .line 48
    invoke-virtual {v5}, Landroid/graphics/SurfaceTexture;->updateTexImage()V
    :try_end_1
    .catch Ljava/lang/RuntimeException; {:try_start_1 .. :try_end_1} :catch_2

    .line 49
    .line 50
    .line 51
    if-nez v0, :cond_3

    .line 52
    .line 53
    iget-object v0, v1, Lawz;->h:Ljava/util/Map;

    .line 54
    .line 55
    invoke-interface {v0}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 56
    .line 57
    .line 58
    move-result-object v0

    .line 59
    invoke-interface {v0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 60
    .line 61
    .line 62
    move-result-object v5

    .line 63
    :goto_1
    invoke-interface {v5}, Ljava/util/Iterator;->hasNext()Z

    .line 64
    .line 65
    .line 66
    move-result v0

    .line 67
    if-eqz v0, :cond_3

    .line 68
    .line 69
    invoke-interface {v5}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 70
    .line 71
    .line 72
    move-result-object v0

    .line 73
    check-cast v0, Ljava/util/Map$Entry;

    .line 74
    .line 75
    invoke-interface {v0}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 76
    .line 77
    .line 78
    move-result-object v6

    .line 79
    check-cast v6, Landroid/view/Surface;

    .line 80
    .line 81
    invoke-interface {v0}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 82
    .line 83
    .line 84
    move-result-object v0

    .line 85
    move-object v9, v0

    .line 86
    check-cast v9, Lawq;

    .line 87
    .line 88
    iget v0, v9, Lawq;->a:I

    .line 89
    .line 90
    const/16 v7, 0x22

    .line 91
    .line 92
    if-ne v0, v7, :cond_2

    .line 93
    .line 94
    :try_start_2
    iget-object v7, v1, Lawz;->b:Lawu;

    .line 95
    .line 96
    invoke-virtual/range {p1 .. p1}, Landroid/graphics/SurfaceTexture;->getTimestamp()J

    .line 97
    .line 98
    .line 99
    move-result-wide v14

    .line 100
    iget-object v10, v1, Lawz;->i:Landroid/graphics/SurfaceTexture;

    .line 101
    .line 102
    iget-object v0, v1, Lawz;->j:Landroid/graphics/SurfaceTexture;

    .line 103
    .line 104
    iget-object v8, v7, Lawu;->a:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 105
    .line 106
    invoke-static {v8, v4}, Laxg;->h(Ljava/util/concurrent/atomic/AtomicBoolean;Z)V

    .line 107
    .line 108
    .line 109
    iget-object v8, v7, Lawu;->c:Ljava/lang/Thread;

    .line 110
    .line 111
    invoke-static {v8}, Laxg;->g(Ljava/lang/Thread;)V

    .line 112
    .line 113
    .line 114
    invoke-virtual {v7, v6}, Lawi;->b(Landroid/view/Surface;)Laxj;

    .line 115
    .line 116
    .line 117
    move-result-object v8

    .line 118
    sget-object v11, Laxg;->g:Laxj;

    .line 119
    .line 120
    if-ne v8, v11, :cond_0

    .line 121
    .line 122
    invoke-virtual {v7, v6}, Lawi;->a(Landroid/view/Surface;)Laxj;

    .line 123
    .line 124
    .line 125
    move-result-object v8

    .line 126
    if-eqz v8, :cond_2

    .line 127
    .line 128
    iget-object v11, v7, Lawu;->b:Ljava/util/Map;

    .line 129
    .line 130
    invoke-interface {v11, v6, v8}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 131
    .line 132
    .line 133
    :cond_0
    iget-object v11, v7, Lawu;->i:Landroid/view/Surface;

    .line 134
    .line 135
    if-eq v6, v11, :cond_1

    .line 136
    .line 137
    iget-object v11, v8, Laxj;->a:Landroid/opengl/EGLSurface;

    .line 138
    .line 139
    invoke-virtual {v7, v11}, Lawi;->c(Landroid/opengl/EGLSurface;)V

    .line 140
    .line 141
    .line 142
    iput-object v6, v7, Lawu;->i:Landroid/view/Surface;

    .line 143
    .line 144
    :cond_1
    const/high16 v11, 0x3f800000    # 1.0f

    .line 145
    .line 146
    const/4 v12, 0x0

    .line 147
    invoke-static {v12, v12, v12, v11}, Landroid/opengl/GLES30;->glClearColor(FFFF)V

    .line 148
    .line 149
    .line 150
    const/16 v11, 0x4000

    .line 151
    .line 152
    invoke-static {v11}, Landroid/opengl/GLES30;->glClear(I)V

    .line 153
    .line 154
    .line 155
    iget-object v11, v7, Lawu;->q:Lale;

    .line 156
    .line 157
    iget v12, v7, Lawu;->o:I

    .line 158
    .line 159
    const/4 v13, 0x1

    .line 160
    invoke-virtual/range {v7 .. v13}, Lawu;->l(Laxj;Lawq;Landroid/graphics/SurfaceTexture;Lale;IZ)V

    .line 161
    .line 162
    .line 163
    iget-object v11, v7, Lawu;->r:Lale;

    .line 164
    .line 165
    iget v12, v7, Lawu;->p:I

    .line 166
    .line 167
    const/4 v13, 0x0

    .line 168
    move-object v10, v0

    .line 169
    invoke-virtual/range {v7 .. v13}, Lawu;->l(Laxj;Lawq;Landroid/graphics/SurfaceTexture;Lale;IZ)V

    .line 170
    .line 171
    .line 172
    iget-object v0, v7, Lawu;->d:Landroid/opengl/EGLDisplay;

    .line 173
    .line 174
    iget-object v8, v8, Laxj;->a:Landroid/opengl/EGLSurface;

    .line 175
    .line 176
    invoke-static {v0, v8, v14, v15}, Landroid/opengl/EGLExt;->eglPresentationTimeANDROID(Landroid/opengl/EGLDisplay;Landroid/opengl/EGLSurface;J)Z

    .line 177
    .line 178
    .line 179
    iget-object v0, v7, Lawu;->d:Landroid/opengl/EGLDisplay;

    .line 180
    .line 181
    invoke-static {v0, v8}, Landroid/opengl/EGL14;->eglSwapBuffers(Landroid/opengl/EGLDisplay;Landroid/opengl/EGLSurface;)Z

    .line 182
    .line 183
    .line 184
    move-result v0

    .line 185
    if-nez v0, :cond_2

    .line 186
    .line 187
    const-string v0, "DualOpenGlRenderer"

    .line 188
    .line 189
    const-string v8, "Failed to swap buffers with EGL error: 0x"

    .line 190
    .line 191
    invoke-static {}, Landroid/opengl/EGL14;->eglGetError()I

    .line 192
    .line 193
    .line 194
    move-result v9

    .line 195
    invoke-static {v9}, Ljava/lang/Integer;->toHexString(I)Ljava/lang/String;

    .line 196
    .line 197
    .line 198
    move-result-object v9

    .line 199
    invoke-static {v9}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 200
    .line 201
    .line 202
    move-result-object v9

    .line 203
    invoke-virtual {v8, v9}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 204
    .line 205
    .line 206
    move-result-object v8

    .line 207
    invoke-static {v0, v8}, Lamq;->d(Ljava/lang/String;Ljava/lang/String;)V

    .line 208
    .line 209
    .line 210
    invoke-virtual {v7, v6, v3}, Lawi;->f(Landroid/view/Surface;Z)V
    :try_end_2
    .catch Ljava/lang/RuntimeException; {:try_start_2 .. :try_end_2} :catch_1

    .line 211
    .line 212
    .line 213
    goto :goto_2

    .line 214
    :catch_1
    move-exception v0

    .line 215
    const-string v6, "Failed to render with OpenGL."

    .line 216
    .line 217
    invoke-static {v2, v6, v0}, Lamq;->b(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 218
    .line 219
    .line 220
    :cond_2
    :goto_2
    goto/16 :goto_1

    .line 221
    .line 222
    :catch_2
    move-exception v0

    .line 223
    invoke-virtual {v0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 224
    .line 225
    .line 226
    invoke-virtual {v0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 227
    .line 228
    .line 229
    move-result-object v0

    .line 230
    const-string v1, "Failed to updateTexImage for secondary SurfaceTexture: "

    .line 231
    .line 232
    invoke-virtual {v1, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 233
    .line 234
    .line 235
    move-result-object v0

    .line 236
    invoke-static {v2, v0}, Lamq;->d(Ljava/lang/String;Ljava/lang/String;)V

    .line 237
    .line 238
    .line 239
    :cond_3
    return-void
.end method
