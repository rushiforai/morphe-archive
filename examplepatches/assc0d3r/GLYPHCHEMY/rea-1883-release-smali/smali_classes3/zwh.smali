.class public final Lzwh;
.super Lzwo;
.source "PG"

# interfaces
.implements Landroid/graphics/SurfaceTexture$OnFrameAvailableListener;


# instance fields
.field public volatile a:Landroid/graphics/SurfaceTexture;

.field public volatile b:Landroid/graphics/SurfaceTexture;

.field public final c:Ljava/util/List;

.field public volatile d:Z

.field public final e:Ljava/util/Queue;

.field public f:I

.field public g:Lzwn;

.field public final h:Z

.field public i:J

.field public j:J

.field public k:Z

.field protected l:I

.field protected m:I

.field public final n:Lacjv;

.field private w:[I

.field private final x:I

.field private y:Z


# direct methods
.method public constructor <init>(Ljavax/microedition/khronos/egl/EGLContext;)V
    .locals 3

    .line 1
    invoke-direct {p0, p1}, Lzwo;-><init>(Ljava/lang/Object;)V

    .line 2
    .line 3
    .line 4
    const/4 p1, 0x0

    .line 5
    iput-object p1, p0, Lzwh;->a:Landroid/graphics/SurfaceTexture;

    .line 6
    .line 7
    iput-object p1, p0, Lzwh;->b:Landroid/graphics/SurfaceTexture;

    .line 8
    .line 9
    iput-object p1, p0, Lzwh;->w:[I

    .line 10
    .line 11
    const/4 v0, 0x0

    .line 12
    iput-boolean v0, p0, Lzwh;->d:Z

    .line 13
    .line 14
    new-instance v1, Ljava/util/ArrayDeque;

    .line 15
    .line 16
    invoke-direct {v1}, Ljava/util/ArrayDeque;-><init>()V

    .line 17
    .line 18
    .line 19
    iput-object v1, p0, Lzwh;->e:Ljava/util/Queue;

    .line 20
    .line 21
    iput v0, p0, Lzwh;->f:I

    .line 22
    .line 23
    iput-boolean v0, p0, Lzwh;->y:Z

    .line 24
    .line 25
    iput-object p1, p0, Lzwh;->g:Lzwn;

    .line 26
    .line 27
    const/4 p1, 0x1

    .line 28
    iput-boolean p1, p0, Lzwh;->h:Z

    .line 29
    .line 30
    const-wide/16 v1, 0x0

    .line 31
    .line 32
    iput-wide v1, p0, Lzwh;->i:J

    .line 33
    .line 34
    iput-wide v1, p0, Lzwh;->j:J

    .line 35
    .line 36
    iput-boolean v0, p0, Lzwh;->k:Z

    .line 37
    .line 38
    iput v0, p0, Lzwh;->l:I

    .line 39
    .line 40
    iput v0, p0, Lzwh;->m:I

    .line 41
    .line 42
    const/4 p1, 0x3

    .line 43
    iput p1, p0, Lzwh;->x:I

    .line 44
    .line 45
    new-instance p1, Lzwn;

    .line 46
    .line 47
    invoke-direct {p1}, Lzwn;-><init>()V

    .line 48
    .line 49
    .line 50
    iput-object p1, p0, Lzwh;->g:Lzwn;

    .line 51
    .line 52
    new-instance p1, Ljava/util/ArrayList;

    .line 53
    .line 54
    invoke-direct {p1}, Ljava/util/ArrayList;-><init>()V

    .line 55
    .line 56
    .line 57
    iput-object p1, p0, Lzwh;->c:Ljava/util/List;

    .line 58
    .line 59
    new-instance p1, Lacjv;

    .line 60
    .line 61
    invoke-direct {p1, p0}, Lacjv;-><init>(Ljava/lang/Object;)V

    .line 62
    .line 63
    .line 64
    iput-object p1, p0, Lzwh;->n:Lacjv;

    .line 65
    .line 66
    return-void
.end method

.method public static final g(Lzwj;Z)V
    .locals 2

    .line 1
    const/4 v0, 0x0

    .line 2
    const/4 v1, 0x0

    .line 3
    if-eqz p1, :cond_2

    .line 4
    .line 5
    :try_start_0
    monitor-enter p0
    :try_end_0
    .catch Ljava/lang/InterruptedException; {:try_start_0 .. :try_end_0} :catch_0

    .line 6
    :goto_0
    :try_start_1
    iget-boolean p1, p0, Lzwj;->f:Z

    .line 7
    .line 8
    if-eqz p1, :cond_0

    .line 9
    .line 10
    iget-object p1, p0, Lzwj;->g:Lcom/google/mediapipe/framework/GlSyncToken;

    .line 11
    .line 12
    if-nez p1, :cond_0

    .line 13
    .line 14
    invoke-virtual {p0}, Ljava/lang/Object;->wait()V

    .line 15
    .line 16
    .line 17
    goto :goto_0

    .line 18
    :cond_0
    iget-object p1, p0, Lzwj;->g:Lcom/google/mediapipe/framework/GlSyncToken;

    .line 19
    .line 20
    if-eqz p1, :cond_1

    .line 21
    .line 22
    iput-boolean v0, p0, Lzwj;->f:Z

    .line 23
    .line 24
    iput-object v1, p0, Lzwj;->g:Lcom/google/mediapipe/framework/GlSyncToken;

    .line 25
    .line 26
    move-object v1, p1

    .line 27
    :cond_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 28
    if-eqz v1, :cond_5

    .line 29
    .line 30
    :try_start_2
    invoke-interface {v1}, Lcom/google/mediapipe/framework/GlSyncToken;->waitOnGpu()V

    .line 31
    .line 32
    .line 33
    invoke-interface {v1}, Lcom/google/mediapipe/framework/GlSyncToken;->release()V
    :try_end_2
    .catch Ljava/lang/InterruptedException; {:try_start_2 .. :try_end_2} :catch_0

    .line 34
    .line 35
    .line 36
    goto :goto_3

    .line 37
    :goto_1
    :try_start_3
    monitor-exit p0
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 38
    :try_start_4
    throw p1

    .line 39
    :catchall_0
    move-exception p1

    .line 40
    goto :goto_1

    .line 41
    :cond_2
    monitor-enter p0
    :try_end_4
    .catch Ljava/lang/InterruptedException; {:try_start_4 .. :try_end_4} :catch_0

    .line 42
    :goto_2
    :try_start_5
    iget-boolean p1, p0, Lzwj;->f:Z

    .line 43
    .line 44
    if-eqz p1, :cond_3

    .line 45
    .line 46
    iget-object p1, p0, Lzwj;->g:Lcom/google/mediapipe/framework/GlSyncToken;

    .line 47
    .line 48
    if-nez p1, :cond_3

    .line 49
    .line 50
    invoke-virtual {p0}, Ljava/lang/Object;->wait()V

    .line 51
    .line 52
    .line 53
    goto :goto_2

    .line 54
    :cond_3
    iget-object p1, p0, Lzwj;->g:Lcom/google/mediapipe/framework/GlSyncToken;

    .line 55
    .line 56
    if-eqz p1, :cond_4

    .line 57
    .line 58
    iput-boolean v0, p0, Lzwj;->f:Z

    .line 59
    .line 60
    iput-object v1, p0, Lzwj;->g:Lcom/google/mediapipe/framework/GlSyncToken;

    .line 61
    .line 62
    move-object v1, p1

    .line 63
    :cond_4
    monitor-exit p0
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_1

    .line 64
    if-eqz v1, :cond_5

    .line 65
    .line 66
    :try_start_6
    invoke-interface {v1}, Lcom/google/mediapipe/framework/GlSyncToken;->waitOnCpu()V

    .line 67
    .line 68
    .line 69
    invoke-interface {v1}, Lcom/google/mediapipe/framework/GlSyncToken;->release()V
    :try_end_6
    .catch Ljava/lang/InterruptedException; {:try_start_6 .. :try_end_6} :catch_0

    .line 70
    .line 71
    .line 72
    :cond_5
    :goto_3
    return-void

    .line 73
    :goto_4
    :try_start_7
    monitor-exit p0
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_1

    .line 74
    :try_start_8
    throw p1
    :try_end_8
    .catch Ljava/lang/InterruptedException; {:try_start_8 .. :try_end_8} :catch_0

    .line 75
    :catchall_1
    move-exception p1

    .line 76
    goto :goto_4

    .line 77
    :catch_0
    move-exception p0

    .line 78
    invoke-static {}, Ljava/lang/Thread;->currentThread()Ljava/lang/Thread;

    .line 79
    .line 80
    .line 81
    move-result-object p1

    .line 82
    invoke-virtual {p1}, Ljava/lang/Thread;->interrupt()V

    .line 83
    .line 84
    .line 85
    invoke-virtual {p0}, Ljava/lang/InterruptedException;->getMessage()Ljava/lang/String;

    .line 86
    .line 87
    .line 88
    move-result-object p1

    .line 89
    invoke-static {p1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 90
    .line 91
    .line 92
    move-result-object p1

    .line 93
    const-string v0, "thread was unexpectedly interrupted: "

    .line 94
    .line 95
    const-string v1, "ExternalTextureConv"

    .line 96
    .line 97
    invoke-virtual {v0, p1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 98
    .line 99
    .line 100
    move-result-object p1

    .line 101
    invoke-static {v1, p1}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 102
    .line 103
    .line 104
    new-instance p1, Ljava/lang/RuntimeException;

    .line 105
    .line 106
    invoke-direct {p1, p0}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/Throwable;)V

    .line 107
    .line 108
    .line 109
    throw p1
.end method

.method public static final h(Lzwj;)V
    .locals 2

    .line 1
    const/4 v0, 0x1

    .line 2
    invoke-static {p0, v0}, Lzwh;->g(Lzwj;Z)V

    .line 3
    .line 4
    .line 5
    iget p0, p0, Lzwj;->b:I

    .line 6
    .line 7
    filled-new-array {p0}, [I

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    const/4 v1, 0x0

    .line 12
    invoke-static {v0, p0, v1}, Landroid/opengl/GLES20;->glDeleteTextures(I[II)V

    .line 13
    .line 14
    .line 15
    return-void
.end method


# virtual methods
.method public final a()Lzwg;
    .locals 13

    .line 1
    iget v3, p0, Lzwh;->l:I

    .line 2
    .line 3
    iget v4, p0, Lzwh;->m:I

    .line 4
    .line 5
    const/4 v9, 0x0

    .line 6
    filled-new-array {v9}, [I

    .line 7
    .line 8
    .line 9
    move-result-object v10

    .line 10
    const/4 v11, 0x1

    .line 11
    invoke-static {v11, v10, v9}, Landroid/opengl/GLES20;->glGenTextures(I[II)V

    .line 12
    .line 13
    .line 14
    const v0, 0x84c0

    .line 15
    .line 16
    .line 17
    invoke-static {v0}, Landroid/opengl/GLES20;->glActiveTexture(I)V

    .line 18
    .line 19
    .line 20
    aget v0, v10, v9

    .line 21
    .line 22
    const/16 v12, 0xde1

    .line 23
    .line 24
    invoke-static {v12, v0}, Landroid/opengl/GLES20;->glBindTexture(II)V

    .line 25
    .line 26
    .line 27
    const/16 v7, 0x1401

    .line 28
    .line 29
    const/4 v8, 0x0

    .line 30
    const/16 v0, 0xde1

    .line 31
    .line 32
    const/4 v1, 0x0

    .line 33
    const/16 v2, 0x1908

    .line 34
    .line 35
    const/4 v5, 0x0

    .line 36
    const/16 v6, 0x1908

    .line 37
    .line 38
    invoke-static/range {v0 .. v8}, Landroid/opengl/GLES20;->glTexImage2D(IIIIIIIILjava/nio/Buffer;)V

    .line 39
    .line 40
    .line 41
    const-string v0, "glTexImage2D"

    .line 42
    .line 43
    invoke-static {v0}, Lzwq;->c(Ljava/lang/String;)V

    .line 44
    .line 45
    .line 46
    const/16 v0, 0x2801

    .line 47
    .line 48
    const/16 v1, 0x2601

    .line 49
    .line 50
    invoke-static {v12, v0, v1}, Landroid/opengl/GLES20;->glTexParameteri(III)V

    .line 51
    .line 52
    .line 53
    const/16 v0, 0x2800

    .line 54
    .line 55
    invoke-static {v12, v0, v1}, Landroid/opengl/GLES20;->glTexParameteri(III)V

    .line 56
    .line 57
    .line 58
    const/16 v0, 0x2802

    .line 59
    .line 60
    const v1, 0x812f

    .line 61
    .line 62
    .line 63
    invoke-static {v12, v0, v1}, Landroid/opengl/GLES20;->glTexParameteri(III)V

    .line 64
    .line 65
    .line 66
    const/16 v0, 0x2803

    .line 67
    .line 68
    invoke-static {v12, v0, v1}, Landroid/opengl/GLES20;->glTexParameteri(III)V

    .line 69
    .line 70
    .line 71
    const-string v0, "texture setup"

    .line 72
    .line 73
    invoke-static {v0}, Lzwq;->c(Ljava/lang/String;)V

    .line 74
    .line 75
    .line 76
    aget v0, v10, v9

    .line 77
    .line 78
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 79
    .line 80
    .line 81
    move-result-object v1

    .line 82
    const/4 v2, 0x3

    .line 83
    new-array v2, v2, [Ljava/lang/Object;

    .line 84
    .line 85
    aput-object v1, v2, v9

    .line 86
    .line 87
    iget v1, p0, Lzwh;->l:I

    .line 88
    .line 89
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 90
    .line 91
    .line 92
    move-result-object v1

    .line 93
    aput-object v1, v2, v11

    .line 94
    .line 95
    iget v1, p0, Lzwh;->m:I

    .line 96
    .line 97
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 98
    .line 99
    .line 100
    move-result-object v1

    .line 101
    const/4 v3, 0x2

    .line 102
    aput-object v1, v2, v3

    .line 103
    .line 104
    const-string v1, "Created output texture: %d width: %d height: %d"

    .line 105
    .line 106
    invoke-static {v1, v2}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 107
    .line 108
    .line 109
    iget v1, p0, Lzwh;->l:I

    .line 110
    .line 111
    iget v2, p0, Lzwh;->m:I

    .line 112
    .line 113
    invoke-virtual {p0, v0, v1, v2}, Lzwo;->i(III)V

    .line 114
    .line 115
    .line 116
    new-instance v1, Lzwg;

    .line 117
    .line 118
    iget v2, p0, Lzwh;->l:I

    .line 119
    .line 120
    iget v3, p0, Lzwh;->m:I

    .line 121
    .line 122
    invoke-direct {v1, p0, v0, v2, v3}, Lzwg;-><init>(Lzwh;III)V

    .line 123
    .line 124
    .line 125
    return-object v1
.end method

.method protected final declared-synchronized b(Lzwg;)V
    .locals 6

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-boolean v0, p0, Lzwh;->y:Z

    .line 3
    .line 4
    const/4 v1, 0x0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    invoke-static {p1, v1}, Lzwh;->g(Lzwj;Z)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 8
    .line 9
    .line 10
    monitor-exit p0

    .line 11
    goto :goto_1

    .line 12
    :cond_0
    :try_start_1
    iget-object v0, p0, Lzwh;->e:Ljava/util/Queue;

    .line 13
    .line 14
    invoke-interface {v0, p1}, Ljava/util/Queue;->offer(Ljava/lang/Object;)Z

    .line 15
    .line 16
    .line 17
    iget p1, p0, Lzwh;->f:I

    .line 18
    .line 19
    add-int/lit8 p1, p1, -0x1

    .line 20
    .line 21
    iput p1, p0, Lzwh;->f:I

    .line 22
    .line 23
    iget v2, p0, Lzwh;->x:I

    .line 24
    .line 25
    sub-int/2addr v2, p1

    .line 26
    invoke-static {v2, v1}, Ljava/lang/Math;->max(II)I

    .line 27
    .line 28
    .line 29
    move-result p1

    .line 30
    :goto_0
    invoke-interface {v0}, Ljava/util/Queue;->size()I

    .line 31
    .line 32
    .line 33
    move-result v2

    .line 34
    if-le v2, p1, :cond_2

    .line 35
    .line 36
    invoke-interface {v0}, Ljava/util/Queue;->remove()Ljava/lang/Object;

    .line 37
    .line 38
    .line 39
    move-result-object v2

    .line 40
    check-cast v2, Lzwg;

    .line 41
    .line 42
    iget-object v3, p0, Lzwh;->t:Landroid/os/Handler;

    .line 43
    .line 44
    new-instance v4, Lweo;

    .line 45
    .line 46
    const/16 v5, 0x14

    .line 47
    .line 48
    invoke-direct {v4, v2, v5}, Lweo;-><init>(Ljava/lang/Object;I)V

    .line 49
    .line 50
    .line 51
    invoke-virtual {v3, v4}, Landroid/os/Handler;->post(Ljava/lang/Runnable;)Z

    .line 52
    .line 53
    .line 54
    move-result v3

    .line 55
    if-nez v3, :cond_1

    .line 56
    .line 57
    invoke-static {v2, v1}, Lzwh;->g(Lzwj;Z)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 58
    .line 59
    .line 60
    :cond_1
    goto :goto_0

    .line 61
    :cond_2
    monitor-exit p0

    .line 62
    :goto_1
    return-void

    .line 63
    :goto_2
    :try_start_2
    monitor-exit p0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 64
    throw p1

    .line 65
    :catchall_0
    move-exception p1

    .line 66
    goto :goto_2
.end method

.method public final c()V
    .locals 11

    .line 1
    invoke-super {p0}, Lzwo;->c()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    const/high16 v1, 0x3f800000    # 1.0f

    .line 6
    .line 7
    invoke-static {v0, v0, v0, v1}, Landroid/opengl/GLES20;->glClearColor(FFFF)V

    .line 8
    .line 9
    .line 10
    iget-object v0, p0, Lzwh;->g:Lzwn;

    .line 11
    .line 12
    new-instance v1, Ljava/util/HashMap;

    .line 13
    .line 14
    invoke-direct {v1}, Ljava/util/HashMap;-><init>()V

    .line 15
    .line 16
    .line 17
    const/4 v2, 0x1

    .line 18
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 19
    .line 20
    .line 21
    move-result-object v3

    .line 22
    const-string v4, "position"

    .line 23
    .line 24
    invoke-interface {v1, v4, v3}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 25
    .line 26
    .line 27
    const/4 v3, 0x2

    .line 28
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 29
    .line 30
    .line 31
    move-result-object v3

    .line 32
    const-string v4, "texture_coordinate"

    .line 33
    .line 34
    invoke-interface {v1, v4, v3}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 35
    .line 36
    .line 37
    const v3, 0x8b31

    .line 38
    .line 39
    .line 40
    const-string v4, "uniform mat4 texture_transform;\nattribute vec4 position;\nattribute mediump vec4 texture_coordinate;\nvarying mediump vec2 sample_coordinate;\n\nvoid main() {\n  gl_Position = position;\n  sample_coordinate = (texture_transform * texture_coordinate).xy;\n}"

    .line 41
    .line 42
    invoke-static {v3, v4}, Lzwq;->a(ILjava/lang/String;)I

    .line 43
    .line 44
    .line 45
    move-result v3

    .line 46
    const/4 v4, 0x0

    .line 47
    if-eqz v3, :cond_3

    .line 48
    .line 49
    const v5, 0x8b30

    .line 50
    .line 51
    .line 52
    const-string v6, "#extension GL_OES_EGL_image_external : require\nvarying mediump vec2 sample_coordinate;\nuniform samplerExternalOES video_frame;\n\nvoid main() {\n  gl_FragColor = texture2D(video_frame, sample_coordinate);\n}"

    .line 53
    .line 54
    invoke-static {v5, v6}, Lzwq;->a(ILjava/lang/String;)I

    .line 55
    .line 56
    .line 57
    move-result v5

    .line 58
    if-nez v5, :cond_0

    .line 59
    .line 60
    goto/16 :goto_1

    .line 61
    .line 62
    :cond_0
    invoke-static {}, Landroid/opengl/GLES20;->glCreateProgram()I

    .line 63
    .line 64
    .line 65
    move-result v6

    .line 66
    const-string v7, "createProgram"

    .line 67
    .line 68
    const-string v8, "com/google/mediapipe/glutil/ShaderUtil"

    .line 69
    .line 70
    const-string v9, "ShaderUtil.java"

    .line 71
    .line 72
    if-nez v6, :cond_1

    .line 73
    .line 74
    sget-object v6, Lzwq;->a:Lxhg;

    .line 75
    .line 76
    invoke-virtual {v6}, Lxgw;->c()Lxhu;

    .line 77
    .line 78
    .line 79
    move-result-object v6

    .line 80
    check-cast v6, Lxhd;

    .line 81
    .line 82
    const/16 v10, 0x4d

    .line 83
    .line 84
    invoke-interface {v6, v8, v7, v10, v9}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 85
    .line 86
    .line 87
    move-result-object v6

    .line 88
    check-cast v6, Lxhd;

    .line 89
    .line 90
    const-string v10, "Could not create program"

    .line 91
    .line 92
    invoke-interface {v6, v10}, Lxhd;->t(Ljava/lang/String;)V

    .line 93
    .line 94
    .line 95
    move v6, v4

    .line 96
    :cond_1
    invoke-static {v6, v3}, Landroid/opengl/GLES20;->glAttachShader(II)V

    .line 97
    .line 98
    .line 99
    invoke-static {v6, v5}, Landroid/opengl/GLES20;->glAttachShader(II)V

    .line 100
    .line 101
    .line 102
    invoke-interface {v1}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 103
    .line 104
    .line 105
    move-result-object v1

    .line 106
    invoke-interface {v1}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 107
    .line 108
    .line 109
    move-result-object v1

    .line 110
    :goto_0
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 111
    .line 112
    .line 113
    move-result v3

    .line 114
    if-eqz v3, :cond_2

    .line 115
    .line 116
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 117
    .line 118
    .line 119
    move-result-object v3

    .line 120
    check-cast v3, Ljava/util/Map$Entry;

    .line 121
    .line 122
    invoke-interface {v3}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 123
    .line 124
    .line 125
    move-result-object v5

    .line 126
    check-cast v5, Ljava/lang/Integer;

    .line 127
    .line 128
    invoke-virtual {v5}, Ljava/lang/Integer;->intValue()I

    .line 129
    .line 130
    .line 131
    move-result v5

    .line 132
    invoke-interface {v3}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 133
    .line 134
    .line 135
    move-result-object v3

    .line 136
    check-cast v3, Ljava/lang/String;

    .line 137
    .line 138
    invoke-static {v6, v5, v3}, Landroid/opengl/GLES20;->glBindAttribLocation(IILjava/lang/String;)V

    .line 139
    .line 140
    .line 141
    goto :goto_0

    .line 142
    :cond_2
    invoke-static {v6}, Landroid/opengl/GLES20;->glLinkProgram(I)V

    .line 143
    .line 144
    .line 145
    new-array v1, v2, [I

    .line 146
    .line 147
    const v3, 0x8b82

    .line 148
    .line 149
    .line 150
    invoke-static {v6, v3, v1, v4}, Landroid/opengl/GLES20;->glGetProgramiv(II[II)V

    .line 151
    .line 152
    .line 153
    aget v1, v1, v4

    .line 154
    .line 155
    if-eq v1, v2, :cond_4

    .line 156
    .line 157
    sget-object v1, Lzwq;->a:Lxhg;

    .line 158
    .line 159
    invoke-virtual {v1}, Lxgw;->c()Lxhu;

    .line 160
    .line 161
    .line 162
    move-result-object v1

    .line 163
    check-cast v1, Lxhd;

    .line 164
    .line 165
    const/16 v3, 0x5c

    .line 166
    .line 167
    invoke-interface {v1, v8, v7, v3, v9}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 168
    .line 169
    .line 170
    move-result-object v1

    .line 171
    check-cast v1, Lxhd;

    .line 172
    .line 173
    invoke-static {v6}, Landroid/opengl/GLES20;->glGetProgramInfoLog(I)Ljava/lang/String;

    .line 174
    .line 175
    .line 176
    move-result-object v3

    .line 177
    const-string v5, "Could not link program: %s"

    .line 178
    .line 179
    invoke-interface {v1, v5, v3}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 180
    .line 181
    .line 182
    invoke-static {v6}, Landroid/opengl/GLES20;->glDeleteProgram(I)V

    .line 183
    .line 184
    .line 185
    :cond_3
    :goto_1
    move v6, v4

    .line 186
    :cond_4
    iput v6, v0, Lzwn;->g:I

    .line 187
    .line 188
    const-string v1, "video_frame"

    .line 189
    .line 190
    invoke-static {v6, v1}, Landroid/opengl/GLES20;->glGetUniformLocation(ILjava/lang/String;)I

    .line 191
    .line 192
    .line 193
    move-result v1

    .line 194
    iput v1, v0, Lzwn;->h:I

    .line 195
    .line 196
    iget v1, v0, Lzwn;->g:I

    .line 197
    .line 198
    const-string v3, "texture_transform"

    .line 199
    .line 200
    invoke-static {v1, v3}, Landroid/opengl/GLES20;->glGetUniformLocation(ILjava/lang/String;)I

    .line 201
    .line 202
    .line 203
    move-result v1

    .line 204
    iput v1, v0, Lzwn;->i:I

    .line 205
    .line 206
    const-string v0, "glGetUniformLocation"

    .line 207
    .line 208
    invoke-static {v0}, Lzwq;->c(Ljava/lang/String;)V

    .line 209
    .line 210
    .line 211
    new-array v0, v2, [I

    .line 212
    .line 213
    iput-object v0, p0, Lzwh;->w:[I

    .line 214
    .line 215
    invoke-static {v2, v0, v4}, Landroid/opengl/GLES20;->glGenTextures(I[II)V

    .line 216
    .line 217
    .line 218
    new-instance v0, Landroid/graphics/SurfaceTexture;

    .line 219
    .line 220
    iget-object v1, p0, Lzwh;->w:[I

    .line 221
    .line 222
    aget v1, v1, v4

    .line 223
    .line 224
    invoke-direct {v0, v1}, Landroid/graphics/SurfaceTexture;-><init>(I)V

    .line 225
    .line 226
    .line 227
    iput-object v0, p0, Lzwh;->b:Landroid/graphics/SurfaceTexture;

    .line 228
    .line 229
    iget-object v0, p0, Lzwh;->b:Landroid/graphics/SurfaceTexture;

    .line 230
    .line 231
    invoke-virtual {p0, v0}, Lzwh;->f(Landroid/graphics/SurfaceTexture;)V

    .line 232
    .line 233
    .line 234
    return-void
.end method

.method public final d()V
    .locals 3

    .line 1
    const/4 v0, 0x0

    .line 2
    invoke-virtual {p0, v0}, Lzwh;->f(Landroid/graphics/SurfaceTexture;)V

    .line 3
    .line 4
    .line 5
    monitor-enter p0

    .line 6
    const/4 v0, 0x1

    .line 7
    :try_start_0
    iput-boolean v0, p0, Lzwh;->y:Z

    .line 8
    .line 9
    :goto_0
    iget-object v1, p0, Lzwh;->e:Ljava/util/Queue;

    .line 10
    .line 11
    invoke-interface {v1}, Ljava/util/Queue;->isEmpty()Z

    .line 12
    .line 13
    .line 14
    move-result v2

    .line 15
    if-nez v2, :cond_0

    .line 16
    .line 17
    invoke-interface {v1}, Ljava/util/Queue;->remove()Ljava/lang/Object;

    .line 18
    .line 19
    .line 20
    move-result-object v1

    .line 21
    check-cast v1, Lzwj;

    .line 22
    .line 23
    invoke-static {v1}, Lzwh;->h(Lzwj;)V

    .line 24
    .line 25
    .line 26
    goto :goto_0

    .line 27
    :cond_0
    monitor-exit p0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 28
    iget-object v1, p0, Lzwh;->b:Landroid/graphics/SurfaceTexture;

    .line 29
    .line 30
    invoke-virtual {v1}, Landroid/graphics/SurfaceTexture;->release()V

    .line 31
    .line 32
    .line 33
    iget-object v1, p0, Lzwh;->w:[I

    .line 34
    .line 35
    if-eqz v1, :cond_1

    .line 36
    .line 37
    const/4 v2, 0x0

    .line 38
    invoke-static {v0, v1, v2}, Landroid/opengl/GLES20;->glDeleteTextures(I[II)V

    .line 39
    .line 40
    .line 41
    :cond_1
    iget-object v0, p0, Lzwh;->g:Lzwn;

    .line 42
    .line 43
    iget v0, v0, Lzwn;->g:I

    .line 44
    .line 45
    invoke-static {v0}, Landroid/opengl/GLES20;->glDeleteProgram(I)V

    .line 46
    .line 47
    .line 48
    invoke-super {p0}, Lzwo;->d()V

    .line 49
    .line 50
    .line 51
    return-void

    .line 52
    :goto_1
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 53
    throw v0

    .line 54
    :catchall_0
    move-exception v0

    .line 55
    goto :goto_1
.end method

.method public final e(II)V
    .locals 0

    .line 1
    iput p1, p0, Lzwh;->l:I

    .line 2
    .line 3
    iput p2, p0, Lzwh;->m:I

    .line 4
    .line 5
    return-void
.end method

.method public final f(Landroid/graphics/SurfaceTexture;)V
    .locals 3

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-boolean v0, p0, Lzwh;->d:Z

    .line 3
    .line 4
    iget-object v1, p0, Lzwh;->a:Landroid/graphics/SurfaceTexture;

    .line 5
    .line 6
    if-eqz v1, :cond_0

    .line 7
    .line 8
    iget-object v1, p0, Lzwh;->a:Landroid/graphics/SurfaceTexture;

    .line 9
    .line 10
    const/4 v2, 0x0

    .line 11
    invoke-virtual {v1, v2}, Landroid/graphics/SurfaceTexture;->setOnFrameAvailableListener(Landroid/graphics/SurfaceTexture$OnFrameAvailableListener;)V

    .line 12
    .line 13
    .line 14
    :cond_0
    iput-object p1, p0, Lzwh;->a:Landroid/graphics/SurfaceTexture;

    .line 15
    .line 16
    iget-object p1, p0, Lzwh;->a:Landroid/graphics/SurfaceTexture;

    .line 17
    .line 18
    if-eqz p1, :cond_1

    .line 19
    .line 20
    iget-object p1, p0, Lzwh;->a:Landroid/graphics/SurfaceTexture;

    .line 21
    .line 22
    invoke-virtual {p1, p0}, Landroid/graphics/SurfaceTexture;->setOnFrameAvailableListener(Landroid/graphics/SurfaceTexture$OnFrameAvailableListener;)V

    .line 23
    .line 24
    .line 25
    :cond_1
    invoke-virtual {p0, v0, v0}, Lzwh;->e(II)V

    .line 26
    .line 27
    .line 28
    return-void
.end method

.method public final onFrameAvailable(Landroid/graphics/SurfaceTexture;)V
    .locals 2

    .line 1
    iget-object v0, p0, Lzwh;->t:Landroid/os/Handler;

    .line 2
    .line 3
    new-instance v1, Lzwf;

    .line 4
    .line 5
    invoke-direct {v1, p0, p1}, Lzwf;-><init>(Lzwh;Landroid/graphics/SurfaceTexture;)V

    .line 6
    .line 7
    .line 8
    invoke-virtual {v0, v1}, Landroid/os/Handler;->post(Ljava/lang/Runnable;)Z

    .line 9
    .line 10
    .line 11
    return-void
.end method
