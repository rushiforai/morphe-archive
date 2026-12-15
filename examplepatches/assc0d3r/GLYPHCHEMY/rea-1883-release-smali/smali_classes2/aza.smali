.class public final Laza;
.super Layu;
.source "PG"


# instance fields
.field public d:Landroid/view/SurfaceView;

.field public final e:Layz;

.field f:Z


# direct methods
.method public constructor <init>(Landroid/widget/FrameLayout;Layp;)V
    .locals 0

    .line 1
    invoke-direct {p0, p1, p2}, Layu;-><init>(Landroid/widget/FrameLayout;Layp;)V

    .line 2
    .line 3
    .line 4
    new-instance p1, Layz;

    .line 5
    .line 6
    invoke-direct {p1, p0}, Layz;-><init>(Laza;)V

    .line 7
    .line 8
    .line 9
    iput-object p1, p0, Laza;->e:Layz;

    .line 10
    .line 11
    return-void
.end method

.method public static i()Z
    .locals 2

    .line 1
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 2
    .line 3
    const/16 v1, 0x1d

    .line 4
    .line 5
    if-lt v0, v1, :cond_0

    .line 6
    .line 7
    const/4 v0, 0x1

    .line 8
    goto :goto_0

    .line 9
    :cond_0
    const/4 v0, 0x0

    .line 10
    :goto_0
    return v0
.end method


# virtual methods
.method public final a()Landroid/graphics/Bitmap;
    .locals 7

    .line 1
    const-string v0, "SurfaceViewImpl"

    .line 2
    .line 3
    iget-object v1, p0, Laza;->d:Landroid/view/SurfaceView;

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    if-eqz v1, :cond_3

    .line 7
    .line 8
    invoke-virtual {v1}, Landroid/view/SurfaceView;->getHolder()Landroid/view/SurfaceHolder;

    .line 9
    .line 10
    .line 11
    move-result-object v1

    .line 12
    invoke-interface {v1}, Landroid/view/SurfaceHolder;->getSurface()Landroid/view/Surface;

    .line 13
    .line 14
    .line 15
    move-result-object v1

    .line 16
    if-eqz v1, :cond_3

    .line 17
    .line 18
    iget-object v1, p0, Laza;->d:Landroid/view/SurfaceView;

    .line 19
    .line 20
    invoke-virtual {v1}, Landroid/view/SurfaceView;->getHolder()Landroid/view/SurfaceHolder;

    .line 21
    .line 22
    .line 23
    move-result-object v1

    .line 24
    invoke-interface {v1}, Landroid/view/SurfaceHolder;->getSurface()Landroid/view/Surface;

    .line 25
    .line 26
    .line 27
    move-result-object v1

    .line 28
    invoke-virtual {v1}, Landroid/view/Surface;->isValid()Z

    .line 29
    .line 30
    .line 31
    move-result v1

    .line 32
    if-eqz v1, :cond_3

    .line 33
    .line 34
    iget-object v1, p0, Laza;->e:Layz;

    .line 35
    .line 36
    iget-object v1, v1, Layz;->e:Layl;

    .line 37
    .line 38
    sget v3, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 39
    .line 40
    const/16 v4, 0x1d

    .line 41
    .line 42
    if-lt v3, v4, :cond_0

    .line 43
    .line 44
    if-eqz v1, :cond_0

    .line 45
    .line 46
    iget-object v2, v1, Layl;->c:Landroid/view/Surface;

    .line 47
    .line 48
    :cond_0
    new-instance v1, Ljava/util/concurrent/Semaphore;

    .line 49
    .line 50
    const/4 v3, 0x0

    .line 51
    invoke-direct {v1, v3}, Ljava/util/concurrent/Semaphore;-><init>(I)V

    .line 52
    .line 53
    .line 54
    iget-object v3, p0, Laza;->d:Landroid/view/SurfaceView;

    .line 55
    .line 56
    invoke-virtual {v3}, Landroid/view/SurfaceView;->getWidth()I

    .line 57
    .line 58
    .line 59
    move-result v3

    .line 60
    iget-object v4, p0, Laza;->d:Landroid/view/SurfaceView;

    .line 61
    .line 62
    invoke-virtual {v4}, Landroid/view/SurfaceView;->getHeight()I

    .line 63
    .line 64
    .line 65
    move-result v4

    .line 66
    sget-object v5, Landroid/graphics/Bitmap$Config;->ARGB_8888:Landroid/graphics/Bitmap$Config;

    .line 67
    .line 68
    invoke-static {v3, v4, v5}, Landroid/graphics/Bitmap;->createBitmap(IILandroid/graphics/Bitmap$Config;)Landroid/graphics/Bitmap;

    .line 69
    .line 70
    .line 71
    move-result-object v3

    .line 72
    new-instance v4, Landroid/os/HandlerThread;

    .line 73
    .line 74
    const-string v5, "pixelCopyRequest Thread"

    .line 75
    .line 76
    invoke-direct {v4, v5}, Landroid/os/HandlerThread;-><init>(Ljava/lang/String;)V

    .line 77
    .line 78
    .line 79
    invoke-virtual {v4}, Landroid/os/HandlerThread;->start()V

    .line 80
    .line 81
    .line 82
    new-instance v5, Landroid/os/Handler;

    .line 83
    .line 84
    invoke-virtual {v4}, Landroid/os/HandlerThread;->getLooper()Landroid/os/Looper;

    .line 85
    .line 86
    .line 87
    move-result-object v6

    .line 88
    invoke-direct {v5, v6}, Landroid/os/Handler;-><init>(Landroid/os/Looper;)V

    .line 89
    .line 90
    .line 91
    new-instance v6, Layy;

    .line 92
    .line 93
    invoke-direct {v6, v1}, Layy;-><init>(Ljava/util/concurrent/Semaphore;)V

    .line 94
    .line 95
    .line 96
    if-eqz v2, :cond_1

    .line 97
    .line 98
    invoke-static {v2, v3, v6, v5}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/view/Surface;Landroid/graphics/Bitmap;Landroid/view/PixelCopy$OnPixelCopyFinishedListener;Landroid/os/Handler;)V

    .line 99
    .line 100
    .line 101
    goto :goto_0

    .line 102
    :cond_1
    iget-object p0, p0, Laza;->d:Landroid/view/SurfaceView;

    .line 103
    .line 104
    invoke-static {p0, v3, v6, v5}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/view/SurfaceView;Landroid/graphics/Bitmap;Landroid/view/PixelCopy$OnPixelCopyFinishedListener;Landroid/os/Handler;)V

    .line 105
    .line 106
    .line 107
    :goto_0
    :try_start_0
    sget-object p0, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 108
    .line 109
    const/4 v2, 0x1

    .line 110
    const-wide/16 v5, 0x64

    .line 111
    .line 112
    invoke-virtual {v1, v2, v5, v6, p0}, Ljava/util/concurrent/Semaphore;->tryAcquire(IJLjava/util/concurrent/TimeUnit;)Z

    .line 113
    .line 114
    .line 115
    move-result p0

    .line 116
    if-nez p0, :cond_2

    .line 117
    .line 118
    const-string p0, "Timed out while trying to acquire screenshot."

    .line 119
    .line 120
    invoke-static {v0, p0}, Lamq;->a(Ljava/lang/String;Ljava/lang/String;)V
    :try_end_0
    .catch Ljava/lang/InterruptedException; {:try_start_0 .. :try_end_0} :catch_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 121
    .line 122
    .line 123
    goto :goto_1

    .line 124
    :catch_0
    move-exception p0

    .line 125
    :try_start_1
    const-string v1, "Interrupted while trying to acquire screenshot."

    .line 126
    .line 127
    invoke-static {v0, v1, p0}, Lamq;->b(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 128
    .line 129
    .line 130
    :cond_2
    :goto_1
    invoke-virtual {v4}, Landroid/os/HandlerThread;->quitSafely()Z

    .line 131
    .line 132
    .line 133
    move-object v2, v3

    .line 134
    goto :goto_2

    .line 135
    :catchall_0
    move-exception p0

    .line 136
    invoke-virtual {v4}, Landroid/os/HandlerThread;->quitSafely()Z

    .line 137
    .line 138
    .line 139
    throw p0

    .line 140
    :cond_3
    :goto_2
    return-object v2
.end method

.method public final b()Landroid/view/View;
    .locals 0

    .line 1
    iget-object p0, p0, Laza;->d:Landroid/view/SurfaceView;

    .line 2
    .line 3
    return-object p0
.end method

.method public final c()Lycb;
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    invoke-static {p0}, Laus;->o(Ljava/lang/Object;)Lycb;

    .line 3
    .line 4
    .line 5
    move-result-object p0

    .line 6
    return-object p0
.end method

.method public final d()V
    .locals 0

    .line 1
    return-void
.end method

.method public final e()V
    .locals 0

    .line 1
    return-void
.end method

.method public final g()V
    .locals 3

    .line 1
    invoke-super {p0}, Layu;->g()V

    .line 2
    .line 3
    .line 4
    iget-object v0, p0, Laza;->e:Layz;

    .line 5
    .line 6
    const/4 v1, 0x0

    .line 7
    iget-object v2, p0, Laza;->d:Landroid/view/SurfaceView;

    .line 8
    .line 9
    invoke-virtual {v0, v1, v2}, Layz;->b(ZLandroid/view/View;)V

    .line 10
    .line 11
    .line 12
    iget-boolean v0, p0, Laza;->f:Z

    .line 13
    .line 14
    if-nez v0, :cond_0

    .line 15
    .line 16
    iget-object p0, p0, Layu;->c:Layp;

    .line 17
    .line 18
    invoke-virtual {p0}, Layp;->a()I

    .line 19
    .line 20
    .line 21
    move-result p0

    .line 22
    if-eqz p0, :cond_0

    .line 23
    .line 24
    const-string p0, "SurfaceViewImpl"

    .line 25
    .line 26
    const-string v0, "Custom rotation not supported with SurfaceView/PERFORMANCE mode."

    .line 27
    .line 28
    invoke-static {p0, v0}, Lamq;->a(Ljava/lang/String;Ljava/lang/String;)V

    .line 29
    .line 30
    .line 31
    :cond_0
    return-void
.end method

.method public final h(Lanq;Lvqp;)V
    .locals 7

    .line 1
    invoke-static {}, Laza;->i()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, 0x0

    .line 6
    if-eqz v0, :cond_0

    .line 7
    .line 8
    invoke-static {p1}, Landroidx/camera/view/PreviewView;->c(Lanq;)Z

    .line 9
    .line 10
    .line 11
    move-result v0

    .line 12
    if-nez v0, :cond_0

    .line 13
    .line 14
    const/4 v1, 0x1

    .line 15
    :cond_0
    iget-object v0, p0, Laza;->d:Landroid/view/SurfaceView;

    .line 16
    .line 17
    iget-object v2, p0, Laza;->a:Landroid/util/Size;

    .line 18
    .line 19
    iget-boolean v3, p0, Laza;->f:Z

    .line 20
    .line 21
    iget-object v4, p1, Lanq;->b:Landroid/util/Size;

    .line 22
    .line 23
    invoke-static {v2, v4}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 24
    .line 25
    .line 26
    move-result v2

    .line 27
    if-eqz v0, :cond_1

    .line 28
    .line 29
    if-eqz v2, :cond_1

    .line 30
    .line 31
    if-eq v3, v1, :cond_2

    .line 32
    .line 33
    :cond_1
    iput-object v4, p0, Laza;->a:Landroid/util/Size;

    .line 34
    .line 35
    iput-boolean v1, p0, Laza;->f:Z

    .line 36
    .line 37
    iget-object v0, p0, Laza;->a:Landroid/util/Size;

    .line 38
    .line 39
    invoke-static {v0}, Lbou;->m(Ljava/lang/Object;)V

    .line 40
    .line 41
    .line 42
    iget-object v0, p0, Laza;->b:Landroid/widget/FrameLayout;

    .line 43
    .line 44
    new-instance v1, Landroid/view/SurfaceView;

    .line 45
    .line 46
    invoke-virtual {v0}, Landroid/widget/FrameLayout;->getContext()Landroid/content/Context;

    .line 47
    .line 48
    .line 49
    move-result-object v2

    .line 50
    invoke-direct {v1, v2}, Landroid/view/SurfaceView;-><init>(Landroid/content/Context;)V

    .line 51
    .line 52
    .line 53
    iput-object v1, p0, Laza;->d:Landroid/view/SurfaceView;

    .line 54
    .line 55
    new-instance v2, Landroid/widget/FrameLayout$LayoutParams;

    .line 56
    .line 57
    iget-object v3, p0, Laza;->a:Landroid/util/Size;

    .line 58
    .line 59
    invoke-virtual {v3}, Landroid/util/Size;->getWidth()I

    .line 60
    .line 61
    .line 62
    move-result v3

    .line 63
    iget-object v4, p0, Laza;->a:Landroid/util/Size;

    .line 64
    .line 65
    invoke-virtual {v4}, Landroid/util/Size;->getHeight()I

    .line 66
    .line 67
    .line 68
    move-result v4

    .line 69
    invoke-direct {v2, v3, v4}, Landroid/widget/FrameLayout$LayoutParams;-><init>(II)V

    .line 70
    .line 71
    .line 72
    invoke-virtual {v1, v2}, Landroid/view/SurfaceView;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 73
    .line 74
    .line 75
    invoke-virtual {v0}, Landroid/widget/FrameLayout;->removeAllViews()V

    .line 76
    .line 77
    .line 78
    iget-object v1, p0, Laza;->d:Landroid/view/SurfaceView;

    .line 79
    .line 80
    invoke-virtual {v0, v1}, Landroid/widget/FrameLayout;->addView(Landroid/view/View;)V

    .line 81
    .line 82
    .line 83
    iget-object v0, p0, Laza;->d:Landroid/view/SurfaceView;

    .line 84
    .line 85
    invoke-virtual {v0}, Landroid/view/SurfaceView;->getHolder()Landroid/view/SurfaceHolder;

    .line 86
    .line 87
    .line 88
    move-result-object v0

    .line 89
    iget-object v1, p0, Laza;->e:Layz;

    .line 90
    .line 91
    invoke-interface {v0, v1}, Landroid/view/SurfaceHolder;->addCallback(Landroid/view/SurfaceHolder$Callback;)V

    .line 92
    .line 93
    .line 94
    :cond_2
    iget-object v0, p0, Laza;->d:Landroid/view/SurfaceView;

    .line 95
    .line 96
    invoke-virtual {v0}, Landroid/view/SurfaceView;->getContext()Landroid/content/Context;

    .line 97
    .line 98
    .line 99
    move-result-object v0

    .line 100
    invoke-static {v0}, Lbkj;->e(Landroid/content/Context;)Ljava/util/concurrent/Executor;

    .line 101
    .line 102
    .line 103
    move-result-object v0

    .line 104
    invoke-static {p2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 105
    .line 106
    .line 107
    new-instance v1, Lawn;

    .line 108
    .line 109
    const/16 v2, 0xb

    .line 110
    .line 111
    invoke-direct {v1, p2, v2}, Lawn;-><init>(Ljava/lang/Object;I)V

    .line 112
    .line 113
    .line 114
    invoke-virtual {p1, v0, v1}, Lanq;->a(Ljava/util/concurrent/Executor;Ljava/lang/Runnable;)V

    .line 115
    .line 116
    .line 117
    iget-object v0, p0, Laza;->d:Landroid/view/SurfaceView;

    .line 118
    .line 119
    new-instance v1, Lpf;

    .line 120
    .line 121
    const/16 v5, 0xc

    .line 122
    .line 123
    const/4 v6, 0x0

    .line 124
    move-object v2, p0

    .line 125
    move-object v3, p1

    .line 126
    move-object v4, p2

    .line 127
    invoke-direct/range {v1 .. v6}, Lpf;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[S)V

    .line 128
    .line 129
    .line 130
    invoke-virtual {v0, v1}, Landroid/view/SurfaceView;->post(Ljava/lang/Runnable;)Z

    .line 131
    .line 132
    .line 133
    return-void
.end method
