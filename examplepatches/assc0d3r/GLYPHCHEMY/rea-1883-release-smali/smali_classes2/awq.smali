.class public final Lawq;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/io/Closeable;


# instance fields
.field public final a:I

.field public final b:Landroid/util/Size;

.field public final c:Lycb;

.field public d:Lbdi;

.field private final e:Ljava/lang/Object;

.field private final f:Landroid/view/Surface;

.field private final g:Lani;

.field private final h:Lani;

.field private final i:[F

.field private final j:[F

.field private final k:[F

.field private final l:[F

.field private m:Lbmr;

.field private n:Ljava/util/concurrent/Executor;

.field private o:Z

.field private p:Z


# direct methods
.method public constructor <init>(Landroid/view/Surface;ILandroid/util/Size;Lani;Lani;)V
    .locals 5

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Ljava/lang/Object;

    .line 5
    .line 6
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lawq;->e:Ljava/lang/Object;

    .line 10
    .line 11
    const/16 v0, 0x10

    .line 12
    .line 13
    new-array v1, v0, [F

    .line 14
    .line 15
    iput-object v1, p0, Lawq;->i:[F

    .line 16
    .line 17
    new-array v2, v0, [F

    .line 18
    .line 19
    iput-object v2, p0, Lawq;->j:[F

    .line 20
    .line 21
    new-array v3, v0, [F

    .line 22
    .line 23
    iput-object v3, p0, Lawq;->k:[F

    .line 24
    .line 25
    new-array v0, v0, [F

    .line 26
    .line 27
    iput-object v0, p0, Lawq;->l:[F

    .line 28
    .line 29
    const/4 v4, 0x0

    .line 30
    iput-boolean v4, p0, Lawq;->o:Z

    .line 31
    .line 32
    iput-boolean v4, p0, Lawq;->p:Z

    .line 33
    .line 34
    iput-object p1, p0, Lawq;->f:Landroid/view/Surface;

    .line 35
    .line 36
    iput p2, p0, Lawq;->a:I

    .line 37
    .line 38
    iput-object p3, p0, Lawq;->b:Landroid/util/Size;

    .line 39
    .line 40
    iput-object p4, p0, Lawq;->g:Lani;

    .line 41
    .line 42
    iput-object p5, p0, Lawq;->h:Lani;

    .line 43
    .line 44
    invoke-static {v1, v3, p4}, Lawq;->d([F[FLani;)V

    .line 45
    .line 46
    .line 47
    invoke-static {v2, v0, p5}, Lawq;->d([F[FLani;)V

    .line 48
    .line 49
    .line 50
    new-instance p1, Lakz;

    .line 51
    .line 52
    const/16 p2, 0xb

    .line 53
    .line 54
    invoke-direct {p1, p0, p2}, Lakz;-><init>(Ljava/lang/Object;I)V

    .line 55
    .line 56
    .line 57
    invoke-static {p1}, Lbou;->C(Lbdk;)Lycb;

    .line 58
    .line 59
    .line 60
    move-result-object p1

    .line 61
    iput-object p1, p0, Lawq;->c:Lycb;

    .line 62
    .line 63
    return-void
.end method

.method private static d([F[FLani;)V
    .locals 11

    .line 1
    const/4 v0, 0x0

    .line 2
    invoke-static {p0, v0}, Landroid/opengl/Matrix;->setIdentityM([FI)V

    .line 3
    .line 4
    .line 5
    if-eqz p2, :cond_2

    .line 6
    .line 7
    invoke-static {p0}, Lauh;->d([F)V

    .line 8
    .line 9
    .line 10
    iget v1, p2, Lani;->d:I

    .line 11
    .line 12
    int-to-float v2, v1

    .line 13
    invoke-static {p0, v2}, Lauh;->c([FF)V

    .line 14
    .line 15
    .line 16
    iget-boolean v2, p2, Lani;->e:Z

    .line 17
    .line 18
    const/high16 v3, -0x40800000    # -1.0f

    .line 19
    .line 20
    const/4 v4, 0x0

    .line 21
    const/high16 v5, 0x3f800000    # 1.0f

    .line 22
    .line 23
    if-eqz v2, :cond_0

    .line 24
    .line 25
    invoke-static {p0, v0, v5, v4, v4}, Landroid/opengl/Matrix;->translateM([FIFFF)V

    .line 26
    .line 27
    .line 28
    invoke-static {p0, v0, v3, v5, v5}, Landroid/opengl/Matrix;->scaleM([FIFFF)V

    .line 29
    .line 30
    .line 31
    :cond_0
    iget-object v6, p2, Lani;->a:Landroid/util/Size;

    .line 32
    .line 33
    invoke-static {v6, v1}, Lauk;->h(Landroid/util/Size;I)Landroid/util/Size;

    .line 34
    .line 35
    .line 36
    move-result-object v7

    .line 37
    invoke-static {v6}, Lauk;->n(Landroid/util/Size;)Landroid/graphics/RectF;

    .line 38
    .line 39
    .line 40
    move-result-object v6

    .line 41
    invoke-static {v7}, Lauk;->n(Landroid/util/Size;)Landroid/graphics/RectF;

    .line 42
    .line 43
    .line 44
    move-result-object v8

    .line 45
    invoke-static {v6, v8, v1, v2}, Lauk;->c(Landroid/graphics/RectF;Landroid/graphics/RectF;IZ)Landroid/graphics/Matrix;

    .line 46
    .line 47
    .line 48
    move-result-object v1

    .line 49
    iget-object v2, p2, Lani;->b:Landroid/graphics/Rect;

    .line 50
    .line 51
    new-instance v6, Landroid/graphics/RectF;

    .line 52
    .line 53
    invoke-direct {v6, v2}, Landroid/graphics/RectF;-><init>(Landroid/graphics/Rect;)V

    .line 54
    .line 55
    .line 56
    invoke-virtual {v1, v6}, Landroid/graphics/Matrix;->mapRect(Landroid/graphics/RectF;)Z

    .line 57
    .line 58
    .line 59
    iget v1, v6, Landroid/graphics/RectF;->left:F

    .line 60
    .line 61
    invoke-virtual {v7}, Landroid/util/Size;->getWidth()I

    .line 62
    .line 63
    .line 64
    move-result v2

    .line 65
    int-to-float v2, v2

    .line 66
    div-float/2addr v1, v2

    .line 67
    invoke-virtual {v7}, Landroid/util/Size;->getHeight()I

    .line 68
    .line 69
    .line 70
    move-result v2

    .line 71
    int-to-float v2, v2

    .line 72
    invoke-virtual {v6}, Landroid/graphics/RectF;->height()F

    .line 73
    .line 74
    .line 75
    move-result v8

    .line 76
    sub-float/2addr v2, v8

    .line 77
    iget v8, v6, Landroid/graphics/RectF;->top:F

    .line 78
    .line 79
    sub-float/2addr v2, v8

    .line 80
    invoke-virtual {v7}, Landroid/util/Size;->getHeight()I

    .line 81
    .line 82
    .line 83
    move-result v8

    .line 84
    int-to-float v8, v8

    .line 85
    invoke-virtual {v6}, Landroid/graphics/RectF;->width()F

    .line 86
    .line 87
    .line 88
    move-result v9

    .line 89
    invoke-virtual {v7}, Landroid/util/Size;->getWidth()I

    .line 90
    .line 91
    .line 92
    move-result v10

    .line 93
    int-to-float v10, v10

    .line 94
    div-float/2addr v9, v10

    .line 95
    invoke-virtual {v6}, Landroid/graphics/RectF;->height()F

    .line 96
    .line 97
    .line 98
    move-result v6

    .line 99
    invoke-virtual {v7}, Landroid/util/Size;->getHeight()I

    .line 100
    .line 101
    .line 102
    move-result v7

    .line 103
    int-to-float v7, v7

    .line 104
    div-float/2addr v6, v7

    .line 105
    div-float/2addr v2, v8

    .line 106
    invoke-static {p0, v0, v1, v2, v4}, Landroid/opengl/Matrix;->translateM([FIFFF)V

    .line 107
    .line 108
    .line 109
    invoke-static {p0, v0, v9, v6, v5}, Landroid/opengl/Matrix;->scaleM([FIFFF)V

    .line 110
    .line 111
    .line 112
    iget-object p2, p2, Lani;->c:Laqf;

    .line 113
    .line 114
    invoke-static {p1, v0}, Landroid/opengl/Matrix;->setIdentityM([FI)V

    .line 115
    .line 116
    .line 117
    invoke-static {p1}, Lauh;->d([F)V

    .line 118
    .line 119
    .line 120
    if-eqz p2, :cond_1

    .line 121
    .line 122
    invoke-interface {p2}, Laqf;->r()Z

    .line 123
    .line 124
    .line 125
    move-result v1

    .line 126
    const-string v2, "Camera has no transform."

    .line 127
    .line 128
    invoke-static {v1, v2}, Lbou;->i(ZLjava/lang/String;)V

    .line 129
    .line 130
    .line 131
    invoke-interface {p2}, Laqf;->a()Laks;

    .line 132
    .line 133
    .line 134
    move-result-object v1

    .line 135
    invoke-interface {v1}, Laks;->c()I

    .line 136
    .line 137
    .line 138
    move-result v1

    .line 139
    int-to-float v1, v1

    .line 140
    invoke-static {p1, v1}, Lauh;->c([FF)V

    .line 141
    .line 142
    .line 143
    invoke-interface {p2}, Laqf;->s()Z

    .line 144
    .line 145
    .line 146
    move-result p2

    .line 147
    if-eqz p2, :cond_1

    .line 148
    .line 149
    invoke-static {p1, v0, v5, v4, v4}, Landroid/opengl/Matrix;->translateM([FIFFF)V

    .line 150
    .line 151
    .line 152
    invoke-static {p1, v0, v3, v5, v5}, Landroid/opengl/Matrix;->scaleM([FIFFF)V

    .line 153
    .line 154
    .line 155
    :cond_1
    invoke-static {p1, v0, p1, v0}, Landroid/opengl/Matrix;->invertM([FI[FI)Z

    .line 156
    .line 157
    .line 158
    const/4 v3, 0x0

    .line 159
    const/4 v5, 0x0

    .line 160
    const/4 v1, 0x0

    .line 161
    move-object v4, p0

    .line 162
    move-object v0, p0

    .line 163
    move-object v2, p1

    .line 164
    invoke-static/range {v0 .. v5}, Landroid/opengl/Matrix;->multiplyMM([FI[FI[FI)V

    .line 165
    .line 166
    .line 167
    :cond_2
    return-void
.end method


# virtual methods
.method public final a(Ljava/util/concurrent/Executor;Lbmr;)Landroid/view/Surface;
    .locals 1

    .line 1
    iget-object v0, p0, Lawq;->e:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    iput-object p1, p0, Lawq;->n:Ljava/util/concurrent/Executor;

    .line 5
    .line 6
    iput-object p2, p0, Lawq;->m:Lbmr;

    .line 7
    .line 8
    iget-boolean p1, p0, Lawq;->o:Z

    .line 9
    .line 10
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 11
    if-eqz p1, :cond_0

    .line 12
    .line 13
    invoke-virtual {p0}, Lawq;->b()V

    .line 14
    .line 15
    .line 16
    :cond_0
    iget-object p0, p0, Lawq;->f:Landroid/view/Surface;

    .line 17
    .line 18
    return-object p0

    .line 19
    :goto_0
    :try_start_1
    monitor-exit v0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 20
    throw p0

    .line 21
    :catchall_0
    move-exception p0

    .line 22
    goto :goto_0
.end method

.method public final b()V
    .locals 5

    .line 1
    new-instance v0, Ljava/util/concurrent/atomic/AtomicReference;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/util/concurrent/atomic/AtomicReference;-><init>()V

    .line 4
    .line 5
    .line 6
    iget-object v1, p0, Lawq;->e:Ljava/lang/Object;

    .line 7
    .line 8
    monitor-enter v1

    .line 9
    :try_start_0
    iget-object v2, p0, Lawq;->n:Ljava/util/concurrent/Executor;

    .line 10
    .line 11
    const/4 v3, 0x0

    .line 12
    if-eqz v2, :cond_0

    .line 13
    .line 14
    iget-object v2, p0, Lawq;->m:Lbmr;

    .line 15
    .line 16
    if-eqz v2, :cond_0

    .line 17
    .line 18
    iget-boolean v4, p0, Lawq;->p:Z

    .line 19
    .line 20
    if-nez v4, :cond_1

    .line 21
    .line 22
    invoke-virtual {v0, v2}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 23
    .line 24
    .line 25
    iget-object v3, p0, Lawq;->n:Ljava/util/concurrent/Executor;

    .line 26
    .line 27
    const/4 v2, 0x0

    .line 28
    iput-boolean v2, p0, Lawq;->o:Z

    .line 29
    .line 30
    goto :goto_0

    .line 31
    :cond_0
    const/4 v2, 0x1

    .line 32
    iput-boolean v2, p0, Lawq;->o:Z

    .line 33
    .line 34
    :cond_1
    :goto_0
    monitor-exit v1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 35
    if-eqz v3, :cond_2

    .line 36
    .line 37
    :try_start_1
    new-instance v1, Laqg;

    .line 38
    .line 39
    const/16 v2, 0xc

    .line 40
    .line 41
    invoke-direct {v1, p0, v0, v2}, Laqg;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 42
    .line 43
    .line 44
    invoke-interface {v3, v1}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V
    :try_end_1
    .catch Ljava/util/concurrent/RejectedExecutionException; {:try_start_1 .. :try_end_1} :catch_0

    .line 45
    .line 46
    .line 47
    goto :goto_1

    .line 48
    :catch_0
    const-string v0, "SurfaceOutputImpl"

    .line 49
    .line 50
    const/4 v1, 0x3

    .line 51
    invoke-static {v0, v1}, Lamq;->f(Ljava/lang/String;I)Z

    .line 52
    .line 53
    .line 54
    invoke-virtual {p0}, Lawq;->close()V

    .line 55
    .line 56
    .line 57
    :cond_2
    :goto_1
    return-void

    .line 58
    :goto_2
    :try_start_2
    monitor-exit v1
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 59
    throw p0

    .line 60
    :catchall_0
    move-exception p0

    .line 61
    goto :goto_2
.end method

.method public final c([F[FZ)V
    .locals 6

    .line 1
    if-eqz p3, :cond_0

    .line 2
    .line 3
    iget-object p0, p0, Lawq;->i:[F

    .line 4
    .line 5
    goto :goto_0

    .line 6
    :cond_0
    iget-object p0, p0, Lawq;->j:[F

    .line 7
    .line 8
    :goto_0
    move-object v4, p0

    .line 9
    const/4 v3, 0x0

    .line 10
    const/4 v5, 0x0

    .line 11
    const/4 v1, 0x0

    .line 12
    move-object v0, p1

    .line 13
    move-object v2, p2

    .line 14
    invoke-static/range {v0 .. v5}, Landroid/opengl/Matrix;->multiplyMM([FI[FI[FI)V

    .line 15
    .line 16
    .line 17
    return-void
.end method

.method public final close()V
    .locals 2

    .line 1
    iget-object v0, p0, Lawq;->e:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    iget-boolean v1, p0, Lawq;->p:Z

    .line 5
    .line 6
    if-nez v1, :cond_0

    .line 7
    .line 8
    const/4 v1, 0x1

    .line 9
    iput-boolean v1, p0, Lawq;->p:Z

    .line 10
    .line 11
    :cond_0
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 12
    iget-object p0, p0, Lawq;->d:Lbdi;

    .line 13
    .line 14
    const/4 v0, 0x0

    .line 15
    invoke-virtual {p0, v0}, Lbdi;->b(Ljava/lang/Object;)Z

    .line 16
    .line 17
    .line 18
    return-void

    .line 19
    :goto_0
    :try_start_1
    monitor-exit v0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 20
    throw p0

    .line 21
    :catchall_0
    move-exception p0

    .line 22
    goto :goto_0
.end method
