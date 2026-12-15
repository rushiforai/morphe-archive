.class public final Lbzl;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Ljava/util/concurrent/atomic/AtomicInteger;

.field public volatile b:Lcbw;

.field public final c:Ljava/lang/Runnable;

.field public final d:Lbze;

.field public final e:Lbzk;

.field public final f:Ljava/util/concurrent/atomic/AtomicBoolean;

.field public final g:Ljava/util/concurrent/atomic/AtomicInteger;

.field public h:Landroid/view/SurfaceView;

.field public final i:Lj$/util/concurrent/ConcurrentLinkedQueue;

.field public j:Lbzm;

.field public final k:Lbzd;

.field public final l:Lbzy;

.field public final m:Z

.field public n:Lbzv;

.field public o:Lbzv;

.field public p:Z

.field public final q:Lacnx;

.field public r:Lcdy;

.field private final s:Lbzf;

.field private final t:Lbzh;

.field private u:I

.field private v:I

.field private w:I

.field private x:Lcdy;


# direct methods
.method public constructor <init>(Landroid/view/SurfaceView;Lacjv;)V
    .locals 4

    .line 1
    const-string v0, "callback"

    .line 2
    .line 3
    invoke-static {p2, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-static {p2, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 7
    .line 8
    .line 9
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 10
    .line 11
    .line 12
    new-instance v0, Lbzf;

    .line 13
    .line 14
    invoke-direct {v0, p0, p2}, Lbzf;-><init>(Lbzl;Lacjv;)V

    .line 15
    .line 16
    .line 17
    iput-object v0, p0, Lbzl;->s:Lbzf;

    .line 18
    .line 19
    new-instance p2, Ljava/util/concurrent/atomic/AtomicInteger;

    .line 20
    .line 21
    const/4 v0, 0x0

    .line 22
    invoke-direct {p2, v0}, Ljava/util/concurrent/atomic/AtomicInteger;-><init>(I)V

    .line 23
    .line 24
    .line 25
    iput-object p2, p0, Lbzl;->a:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 26
    .line 27
    new-instance p2, Lbzi;

    .line 28
    .line 29
    const/4 v1, 0x1

    .line 30
    invoke-direct {p2, p0, v1}, Lbzi;-><init>(Ljava/lang/Object;I)V

    .line 31
    .line 32
    .line 33
    iput-object p2, p0, Lbzl;->c:Ljava/lang/Runnable;

    .line 34
    .line 35
    new-instance p2, Lbze;

    .line 36
    .line 37
    invoke-direct {p2}, Ljava/lang/Object;-><init>()V

    .line 38
    .line 39
    .line 40
    iput-object p2, p0, Lbzl;->d:Lbze;

    .line 41
    .line 42
    new-instance v2, Lbzh;

    .line 43
    .line 44
    invoke-direct {v2, p0}, Lbzh;-><init>(Lbzl;)V

    .line 45
    .line 46
    .line 47
    iput-object v2, p0, Lbzl;->t:Lbzh;

    .line 48
    .line 49
    new-instance v2, Lbzk;

    .line 50
    .line 51
    invoke-direct {v2, p0}, Lbzk;-><init>(Lbzl;)V

    .line 52
    .line 53
    .line 54
    iput-object v2, p0, Lbzl;->e:Lbzk;

    .line 55
    .line 56
    new-instance v3, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 57
    .line 58
    invoke-direct {v3, v0}, Ljava/util/concurrent/atomic/AtomicBoolean;-><init>(Z)V

    .line 59
    .line 60
    .line 61
    iput-object v3, p0, Lbzl;->f:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 62
    .line 63
    new-instance v3, Ljava/util/concurrent/atomic/AtomicInteger;

    .line 64
    .line 65
    invoke-direct {v3, v0}, Ljava/util/concurrent/atomic/AtomicInteger;-><init>(I)V

    .line 66
    .line 67
    .line 68
    iput-object v3, p0, Lbzl;->g:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 69
    .line 70
    iput-object p1, p0, Lbzl;->h:Landroid/view/SurfaceView;

    .line 71
    .line 72
    new-instance v0, Lacnx;

    .line 73
    .line 74
    invoke-direct {v0}, Lacnx;-><init>()V

    .line 75
    .line 76
    .line 77
    iput-object v0, p0, Lbzl;->q:Lacnx;

    .line 78
    .line 79
    new-instance v0, Lj$/util/concurrent/ConcurrentLinkedQueue;

    .line 80
    .line 81
    invoke-direct {v0}, Lj$/util/concurrent/ConcurrentLinkedQueue;-><init>()V

    .line 82
    .line 83
    .line 84
    iput-object v0, p0, Lbzl;->i:Lj$/util/concurrent/ConcurrentLinkedQueue;

    .line 85
    .line 86
    const/4 v0, -0x1

    .line 87
    iput v0, p0, Lbzl;->u:I

    .line 88
    .line 89
    iput v0, p0, Lbzl;->v:I

    .line 90
    .line 91
    iput v0, p0, Lbzl;->w:I

    .line 92
    .line 93
    iput-boolean v1, p0, Lbzl;->m:Z

    .line 94
    .line 95
    new-instance v0, Lbzy;

    .line 96
    .line 97
    invoke-direct {v0}, Lbzy;-><init>()V

    .line 98
    .line 99
    .line 100
    invoke-virtual {v0}, Lbzy;->e()V

    .line 101
    .line 102
    .line 103
    invoke-virtual {v0, p2}, Lbzy;->b(Lbzw;)V

    .line 104
    .line 105
    .line 106
    iput-object v0, p0, Lbzl;->l:Lbzy;

    .line 107
    .line 108
    new-instance p2, Lbzd;

    .line 109
    .line 110
    invoke-static {}, Lbqh;->g()J

    .line 111
    .line 112
    .line 113
    move-result-wide v0

    .line 114
    invoke-direct {p2, v0, v1}, Lbzd;-><init>(J)V

    .line 115
    .line 116
    .line 117
    iput-object p2, p0, Lbzl;->k:Lbzd;

    .line 118
    .line 119
    iput-object p1, p0, Lbzl;->h:Landroid/view/SurfaceView;

    .line 120
    .line 121
    invoke-virtual {p1}, Landroid/view/SurfaceView;->getHolder()Landroid/view/SurfaceHolder;

    .line 122
    .line 123
    .line 124
    move-result-object p2

    .line 125
    if-eqz p2, :cond_0

    .line 126
    .line 127
    invoke-interface {p2, v2}, Landroid/view/SurfaceHolder;->addCallback(Landroid/view/SurfaceHolder$Callback;)V

    .line 128
    .line 129
    .line 130
    invoke-interface {p2}, Landroid/view/SurfaceHolder;->getSurface()Landroid/view/Surface;

    .line 131
    .line 132
    .line 133
    move-result-object v0

    .line 134
    if-eqz v0, :cond_0

    .line 135
    .line 136
    invoke-interface {p2}, Landroid/view/SurfaceHolder;->getSurface()Landroid/view/Surface;

    .line 137
    .line 138
    .line 139
    move-result-object p2

    .line 140
    invoke-virtual {p2}, Landroid/view/Surface;->isValid()Z

    .line 141
    .line 142
    .line 143
    move-result p2

    .line 144
    if-eqz p2, :cond_0

    .line 145
    .line 146
    invoke-virtual {p1}, Landroid/view/SurfaceView;->getWidth()I

    .line 147
    .line 148
    .line 149
    move-result p2

    .line 150
    invoke-virtual {p1}, Landroid/view/SurfaceView;->getHeight()I

    .line 151
    .line 152
    .line 153
    move-result v0

    .line 154
    invoke-virtual {p0, p1, p2, v0}, Lbzl;->c(Landroid/view/SurfaceView;II)V

    .line 155
    .line 156
    .line 157
    :cond_0
    return-void
.end method

.method public static final f(II)V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    invoke-static {v0, v0, p0, p1}, Landroid/opengl/GLES20;->glViewport(IIII)V

    .line 3
    .line 4
    .line 5
    const/4 p0, 0x0

    .line 6
    invoke-static {p0, p0, p0, p0}, Landroid/opengl/GLES20;->glClearColor(FFFF)V

    .line 7
    .line 8
    .line 9
    const/16 p0, 0x4000

    .line 10
    .line 11
    invoke-static {p0}, Landroid/opengl/GLES20;->glClear(I)V

    .line 12
    .line 13
    .line 14
    invoke-static {}, Landroid/opengl/GLES20;->glFlush()V

    .line 15
    .line 16
    .line 17
    return-void
.end method


# virtual methods
.method public final a()V
    .locals 3

    .line 1
    iget-object v0, p0, Lbzl;->q:Lacnx;

    .line 2
    .line 3
    iget-object v1, v0, Lacnx;->a:Ljava/lang/Object;

    .line 4
    .line 5
    invoke-interface {v1}, Ljava/util/concurrent/locks/Lock;->lock()V

    .line 6
    .line 7
    .line 8
    const/4 v2, 0x0

    .line 9
    :try_start_0
    iput v2, v0, Lacnx;->b:I

    .line 10
    .line 11
    iget-object v0, v0, Lacnx;->c:Ljava/lang/Object;

    .line 12
    .line 13
    check-cast v0, Ljava/util/ArrayList;

    .line 14
    .line 15
    invoke-virtual {v0}, Ljava/util/ArrayList;->clear()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 16
    .line 17
    .line 18
    invoke-interface {v1}, Ljava/util/concurrent/locks/Lock;->unlock()V

    .line 19
    .line 20
    .line 21
    iget-object v0, p0, Lbzl;->a:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 22
    .line 23
    invoke-virtual {v0, v2}, Ljava/util/concurrent/atomic/AtomicInteger;->set(I)V

    .line 24
    .line 25
    .line 26
    iget-object v0, p0, Lbzl;->i:Lj$/util/concurrent/ConcurrentLinkedQueue;

    .line 27
    .line 28
    invoke-virtual {v0}, Lj$/util/concurrent/ConcurrentLinkedQueue;->clear()V

    .line 29
    .line 30
    .line 31
    iget-object p0, p0, Lbzl;->g:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 32
    .line 33
    invoke-virtual {p0, v2}, Ljava/util/concurrent/atomic/AtomicInteger;->set(I)V

    .line 34
    .line 35
    .line 36
    return-void

    .line 37
    :catchall_0
    move-exception p0

    .line 38
    invoke-interface {v1}, Ljava/util/concurrent/locks/Lock;->unlock()V

    .line 39
    .line 40
    .line 41
    throw p0
.end method

.method public final b(Ljava/lang/Object;)V
    .locals 2

    .line 1
    invoke-virtual {p0}, Lbzl;->e()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_1

    .line 6
    .line 7
    iget-object v0, p0, Lbzl;->q:Lacnx;

    .line 8
    .line 9
    iget-object v1, v0, Lacnx;->a:Ljava/lang/Object;

    .line 10
    .line 11
    invoke-interface {v1}, Ljava/util/concurrent/locks/Lock;->lock()V

    .line 12
    .line 13
    .line 14
    :try_start_0
    iget-object v0, v0, Lacnx;->c:Ljava/lang/Object;

    .line 15
    .line 16
    check-cast v0, Ljava/util/ArrayList;

    .line 17
    .line 18
    invoke-virtual {v0, p1}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 19
    .line 20
    .line 21
    invoke-interface {v1}, Ljava/util/concurrent/locks/Lock;->unlock()V

    .line 22
    .line 23
    .line 24
    iget-object p1, p0, Lbzl;->a:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 25
    .line 26
    invoke-virtual {p1}, Ljava/util/concurrent/atomic/AtomicInteger;->get()I

    .line 27
    .line 28
    .line 29
    move-result p1

    .line 30
    if-nez p1, :cond_0

    .line 31
    .line 32
    iget-object p0, p0, Lbzl;->n:Lbzv;

    .line 33
    .line 34
    if-eqz p0, :cond_2

    .line 35
    .line 36
    invoke-virtual {p0}, Lbzv;->a()V

    .line 37
    .line 38
    .line 39
    goto :goto_0

    .line 40
    :cond_0
    iget-object p0, p0, Lbzl;->g:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 41
    .line 42
    invoke-virtual {p0}, Ljava/util/concurrent/atomic/AtomicInteger;->incrementAndGet()I

    .line 43
    .line 44
    .line 45
    goto :goto_0

    .line 46
    :catchall_0
    move-exception p0

    .line 47
    invoke-interface {v1}, Ljava/util/concurrent/locks/Lock;->unlock()V

    .line 48
    .line 49
    .line 50
    throw p0

    .line 51
    :cond_1
    const-string p0, "GLFrontBufferedRenderer"

    .line 52
    .line 53
    const-string p1, "Attempt to render to front buffered layer when GLFrontBufferedRenderer has been released"

    .line 54
    .line 55
    invoke-static {p0, p1}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 56
    .line 57
    .line 58
    :cond_2
    :goto_0
    return-void
.end method

.method public final c(Landroid/view/SurfaceView;II)V
    .locals 10

    .line 1
    const-string v1, "TRANSFORM_HINT_RESOLVER"

    .line 2
    .line 3
    if-lez p2, :cond_b

    .line 4
    .line 5
    if-lez p3, :cond_b

    .line 6
    .line 7
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 8
    .line 9
    const/16 v2, 0x20

    .line 10
    .line 11
    const/4 v3, 0x0

    .line 12
    if-lt v0, v2, :cond_1

    .line 13
    .line 14
    invoke-static {p1}, Lht$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/View;)Landroid/view/AttachedSurfaceControl;

    .line 15
    .line 16
    .line 17
    move-result-object v0

    .line 18
    if-eqz v0, :cond_0

    .line 19
    .line 20
    invoke-static {v0}, Lbqq$$ExternalSyntheticApiModelOutline7;->m(Landroid/view/AttachedSurfaceControl;)I

    .line 21
    .line 22
    .line 23
    move-result v0

    .line 24
    goto/16 :goto_2

    .line 25
    .line 26
    :cond_0
    const/4 v0, 0x0

    .line 27
    goto/16 :goto_2

    .line 28
    .line 29
    :cond_1
    const/4 v2, -0x1

    .line 30
    :try_start_0
    invoke-virtual {p1}, Landroid/view/View;->getDisplay()Landroid/view/Display;

    .line 31
    .line 32
    .line 33
    move-result-object v0

    .line 34
    if-eqz v0, :cond_2

    .line 35
    .line 36
    invoke-virtual {v0}, Landroid/view/Display;->getRotation()I

    .line 37
    .line 38
    .line 39
    move-result v0

    .line 40
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 41
    .line 42
    .line 43
    move-result-object v0

    .line 44
    goto :goto_0

    .line 45
    :cond_2
    move-object v0, v3

    .line 46
    :goto_0
    if-eqz v0, :cond_4

    .line 47
    .line 48
    sget-object v4, Landroidx/graphics/surface/JniBindings;->Companion:Landroidx/graphics/surface/JniBindings$Companion;

    .line 49
    .line 50
    invoke-virtual {v4}, Landroidx/graphics/surface/JniBindings$Companion;->nGetSurfaceFlingerOrientation()Ljava/lang/String;

    .line 51
    .line 52
    .line 53
    move-result-object v4

    .line 54
    invoke-static {v4}, Lacyo;->am(Ljava/lang/CharSequence;)Z

    .line 55
    .line 56
    .line 57
    move-result v5

    .line 58
    if-nez v5, :cond_3

    .line 59
    .line 60
    invoke-virtual {v0}, Ljava/lang/Integer;->intValue()I

    .line 61
    .line 62
    .line 63
    move-result v0

    .line 64
    invoke-static {v4, v0}, Lbow;->c(Ljava/lang/String;I)I

    .line 65
    .line 66
    .line 67
    move-result v0

    .line 68
    goto :goto_2

    .line 69
    :cond_3
    sget-object v4, Landroidx/graphics/surface/JniBindings;->Companion:Landroidx/graphics/surface/JniBindings$Companion;

    .line 70
    .line 71
    invoke-virtual {v4}, Landroidx/graphics/surface/JniBindings$Companion;->nGetMinUiRotation()Ljava/lang/String;

    .line 72
    .line 73
    .line 74
    move-result-object v4

    .line 75
    invoke-virtual {v0}, Ljava/lang/Integer;->intValue()I

    .line 76
    .line 77
    .line 78
    move-result v0

    .line 79
    const-string v5, "minUiDefaultRotation"

    .line 80
    .line 81
    invoke-static {v4, v5}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 82
    .line 83
    .line 84
    invoke-virtual {v4}, Ljava/lang/String;->hashCode()I

    .line 85
    .line 86
    .line 87
    move-result v5

    .line 88
    sparse-switch v5, :sswitch_data_0

    .line 89
    .line 90
    .line 91
    goto :goto_3

    .line 92
    :sswitch_0
    const-string v5, "ROTATION_NONE"

    .line 93
    .line 94
    invoke-virtual {v4, v5}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 95
    .line 96
    .line 97
    move-result v4

    .line 98
    if-eqz v4, :cond_5

    .line 99
    .line 100
    const-string v4, "ORIENTATION_0"

    .line 101
    .line 102
    goto :goto_1

    .line 103
    :sswitch_1
    const-string v5, "ROTATION_LEFT"

    .line 104
    .line 105
    invoke-virtual {v4, v5}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 106
    .line 107
    .line 108
    move-result v4

    .line 109
    if-eqz v4, :cond_5

    .line 110
    .line 111
    const-string v4, "ORIENTATION_270"

    .line 112
    .line 113
    goto :goto_1

    .line 114
    :sswitch_2
    const-string v5, "ROTATION_DOWN"

    .line 115
    .line 116
    invoke-virtual {v4, v5}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 117
    .line 118
    .line 119
    move-result v4

    .line 120
    if-eqz v4, :cond_5

    .line 121
    .line 122
    const-string v4, "ORIENTATION_180"

    .line 123
    .line 124
    goto :goto_1

    .line 125
    :sswitch_3
    const-string v5, "ROTATION_RIGHT"

    .line 126
    .line 127
    invoke-virtual {v4, v5}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 128
    .line 129
    .line 130
    move-result v4

    .line 131
    if-eqz v4, :cond_5

    .line 132
    .line 133
    const-string v4, "ORIENTATION_90"

    .line 134
    .line 135
    :goto_1
    invoke-static {v4, v0}, Lbow;->c(Ljava/lang/String;I)I

    .line 136
    .line 137
    .line 138
    move-result v0

    .line 139
    :goto_2
    move v8, v0

    .line 140
    goto :goto_4

    .line 141
    :cond_4
    const-string v0, "Unable to obtain current display rotation"

    .line 142
    .line 143
    invoke-static {v1, v0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    .line 144
    .line 145
    .line 146
    goto :goto_3

    .line 147
    :catch_0
    move-exception v0

    .line 148
    const-string v4, "Unable to obtain current display orientation"

    .line 149
    .line 150
    invoke-static {v1, v4, v0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 151
    .line 152
    .line 153
    :cond_5
    :goto_3
    move v8, v2

    .line 154
    :goto_4
    iget v0, p0, Lbzl;->w:I

    .line 155
    .line 156
    if-ne v0, v8, :cond_6

    .line 157
    .line 158
    iget v0, p0, Lbzl;->u:I

    .line 159
    .line 160
    if-ne v0, p2, :cond_6

    .line 161
    .line 162
    iget v0, p0, Lbzl;->v:I

    .line 163
    .line 164
    if-eq v0, p3, :cond_c

    .line 165
    .line 166
    :cond_6
    invoke-virtual {p0}, Lbzl;->e()Z

    .line 167
    .line 168
    .line 169
    move-result v0

    .line 170
    if-eqz v0, :cond_c

    .line 171
    .line 172
    invoke-virtual {p0}, Lbzl;->g()V

    .line 173
    .line 174
    .line 175
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 176
    .line 177
    const/16 v1, 0x21

    .line 178
    .line 179
    if-lt v0, v1, :cond_7

    .line 180
    .line 181
    new-instance v0, Lcbp;

    .line 182
    .line 183
    invoke-direct {v0}, Lcbp;-><init>()V

    .line 184
    .line 185
    .line 186
    goto :goto_5

    .line 187
    :cond_7
    new-instance v0, Lcbk;

    .line 188
    .line 189
    invoke-direct {v0}, Lcbk;-><init>()V

    .line 190
    .line 191
    .line 192
    :goto_5
    invoke-interface {v0, p1}, Lcbh;->c(Landroid/view/SurfaceView;)V

    .line 193
    .line 194
    .line 195
    const-string p1, "MultiBufferedSurfaceControl"

    .line 196
    .line 197
    invoke-interface {v0, p1}, Lcbh;->b(Ljava/lang/String;)V

    .line 198
    .line 199
    .line 200
    invoke-static {v0}, Lbor;->j(Lcbh;)Lcdy;

    .line 201
    .line 202
    .line 203
    move-result-object v5

    .line 204
    sget p1, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 205
    .line 206
    if-lt p1, v1, :cond_8

    .line 207
    .line 208
    new-instance p1, Lcbp;

    .line 209
    .line 210
    invoke-direct {p1}, Lcbp;-><init>()V

    .line 211
    .line 212
    .line 213
    goto :goto_6

    .line 214
    :cond_8
    new-instance p1, Lcbk;

    .line 215
    .line 216
    invoke-direct {p1}, Lcbk;-><init>()V

    .line 217
    .line 218
    .line 219
    :goto_6
    invoke-interface {p1, v5}, Lcbh;->d(Lcdy;)V

    .line 220
    .line 221
    .line 222
    const-string v0, "FrontBufferedSurfaceControl"

    .line 223
    .line 224
    invoke-interface {p1, v0}, Lcbh;->b(Ljava/lang/String;)V

    .line 225
    .line 226
    .line 227
    invoke-static {p1}, Lbor;->j(Lcbh;)Lcdy;

    .line 228
    .line 229
    .line 230
    move-result-object p1

    .line 231
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 232
    .line 233
    const/16 v1, 0x1e

    .line 234
    .line 235
    if-lt v0, v1, :cond_9

    .line 236
    .line 237
    new-instance v3, Lcbg;

    .line 238
    .line 239
    invoke-direct {v3}, Lcbg;-><init>()V

    .line 240
    .line 241
    .line 242
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 243
    .line 244
    if-lt v0, v1, :cond_9

    .line 245
    .line 246
    iget-object v0, v3, Lcbg;->b:Lcbi;

    .line 247
    .line 248
    iget-object v1, p1, Lcdy;->a:Ljava/lang/Object;

    .line 249
    .line 250
    invoke-interface {v0, v1}, Lcbi;->d(Lcbj;)V

    .line 251
    .line 252
    .line 253
    :cond_9
    if-eqz v3, :cond_a

    .line 254
    .line 255
    invoke-virtual {v3}, Lcbg;->a()V

    .line 256
    .line 257
    .line 258
    :cond_a
    iget-object v9, p0, Lbzl;->t:Lbzh;

    .line 259
    .line 260
    new-instance v4, Lbzp;

    .line 261
    .line 262
    move v6, p2

    .line 263
    move v7, p3

    .line 264
    invoke-direct/range {v4 .. v9}, Lbzp;-><init>(Lcdy;IIILbzq;)V

    .line 265
    .line 266
    .line 267
    move-object p2, v5

    .line 268
    iget-object p3, p0, Lbzl;->l:Lbzy;

    .line 269
    .line 270
    iput-object p3, v4, Lbzp;->b:Lbzy;

    .line 271
    .line 272
    const-wide/16 v0, 0xb00

    .line 273
    .line 274
    invoke-virtual {v4, v0, v1}, Lbzp;->c(J)V

    .line 275
    .line 276
    .line 277
    invoke-virtual {v4}, Lbzp;->b()V

    .line 278
    .line 279
    .line 280
    invoke-virtual {v4}, Lbzp;->a()Lbzv;

    .line 281
    .line 282
    .line 283
    move-result-object v0

    .line 284
    iget-object v9, p0, Lbzl;->s:Lbzf;

    .line 285
    .line 286
    new-instance v4, Lbzp;

    .line 287
    .line 288
    move-object v5, p1

    .line 289
    invoke-direct/range {v4 .. v9}, Lbzp;-><init>(Lcdy;IIILbzq;)V

    .line 290
    .line 291
    .line 292
    iput-object p3, v4, Lbzp;->b:Lbzy;

    .line 293
    .line 294
    const/4 p1, 0x1

    .line 295
    iput p1, v4, Lbzp;->a:I

    .line 296
    .line 297
    invoke-static {}, Lbqh;->g()J

    .line 298
    .line 299
    .line 300
    move-result-wide v1

    .line 301
    invoke-virtual {v4, v1, v2}, Lbzp;->c(J)V

    .line 302
    .line 303
    .line 304
    invoke-virtual {v4}, Lbzp;->b()V

    .line 305
    .line 306
    .line 307
    iget-object p1, p0, Lbzl;->k:Lbzd;

    .line 308
    .line 309
    const-string p3, "syncStrategy"

    .line 310
    .line 311
    invoke-static {p1, p3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 312
    .line 313
    .line 314
    iput-object p1, v4, Lbzp;->c:Lcae;

    .line 315
    .line 316
    invoke-virtual {v4}, Lbzp;->a()Lbzv;

    .line 317
    .line 318
    .line 319
    move-result-object p1

    .line 320
    iput-object p1, p0, Lbzl;->n:Lbzv;

    .line 321
    .line 322
    iput-object v5, p0, Lbzl;->r:Lcdy;

    .line 323
    .line 324
    iput-object p2, p0, Lbzl;->x:Lcdy;

    .line 325
    .line 326
    iput-object v0, p0, Lbzl;->o:Lbzv;

    .line 327
    .line 328
    iput v6, p0, Lbzl;->u:I

    .line 329
    .line 330
    iput v7, p0, Lbzl;->v:I

    .line 331
    .line 332
    iput v8, p0, Lbzl;->w:I

    .line 333
    .line 334
    goto :goto_7

    .line 335
    :cond_b
    move v6, p2

    .line 336
    move v7, p3

    .line 337
    const-string p0, "Invalid dimensions provided, width and height must be > 0. width: "

    .line 338
    .line 339
    const-string p1, " height: "

    .line 340
    .line 341
    invoke-static {v7, v6, p0, p1}, La;->cc(IILjava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 342
    .line 343
    .line 344
    move-result-object p0

    .line 345
    const-string p1, "GLFrontBufferedRenderer"

    .line 346
    .line 347
    invoke-static {p1, p0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 348
    .line 349
    .line 350
    :cond_c
    :goto_7
    return-void

    .line 351
    :sswitch_data_0
    .sparse-switch
        -0x7528ea05 -> :sswitch_3
        -0x355a2b3d -> :sswitch_2
        -0x3556afd8 -> :sswitch_1
        -0x3555a0a7 -> :sswitch_0
    .end sparse-switch
.end method

.method public final d()V
    .locals 1

    .line 1
    iget-object v0, p0, Lbzl;->b:Lcbw;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {v0}, Lcbw;->a()V

    .line 6
    .line 7
    .line 8
    const/4 v0, 0x0

    .line 9
    iput-object v0, p0, Lbzl;->b:Lcbw;

    .line 10
    .line 11
    :cond_0
    return-void
.end method

.method public final e()Z
    .locals 0

    .line 1
    iget-boolean p0, p0, Lbzl;->p:Z

    .line 2
    .line 3
    if-nez p0, :cond_0

    .line 4
    .line 5
    const/4 p0, 0x1

    .line 6
    goto :goto_0

    .line 7
    :cond_0
    const/4 p0, 0x0

    .line 8
    :goto_0
    return p0
.end method

.method public final g()V
    .locals 5

    .line 1
    iget-object v0, p0, Lbzl;->o:Lbzv;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {v0}, Lbzv;->b()V

    .line 6
    .line 7
    .line 8
    :cond_0
    iget-object v0, p0, Lbzl;->n:Lbzv;

    .line 9
    .line 10
    if-eqz v0, :cond_1

    .line 11
    .line 12
    invoke-virtual {v0}, Lbzv;->b()V

    .line 13
    .line 14
    .line 15
    :cond_1
    iget-object v0, p0, Lbzl;->r:Lcdy;

    .line 16
    .line 17
    iget-object v1, p0, Lbzl;->x:Lcdy;

    .line 18
    .line 19
    iget-object v2, p0, Lbzl;->l:Lbzy;

    .line 20
    .line 21
    new-instance v3, Lpf;

    .line 22
    .line 23
    const/16 v4, 0xd

    .line 24
    .line 25
    invoke-direct {v3, p0, v0, v1, v4}, Lpf;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 26
    .line 27
    .line 28
    invoke-virtual {v2, v3}, Lbzy;->a(Ljava/lang/Runnable;)V

    .line 29
    .line 30
    .line 31
    const/4 v0, 0x0

    .line 32
    iput-object v0, p0, Lbzl;->o:Lbzv;

    .line 33
    .line 34
    iput-object v0, p0, Lbzl;->n:Lbzv;

    .line 35
    .line 36
    iput-object v0, p0, Lbzl;->r:Lcdy;

    .line 37
    .line 38
    iput-object v0, p0, Lbzl;->x:Lcdy;

    .line 39
    .line 40
    const/4 v0, -0x1

    .line 41
    iput v0, p0, Lbzl;->u:I

    .line 42
    .line 43
    iput v0, p0, Lbzl;->v:I

    .line 44
    .line 45
    return-void
.end method
