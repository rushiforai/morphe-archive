.class public final Layz;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Landroid/view/SurfaceHolder$Callback;


# instance fields
.field public a:Landroid/util/Size;

.field public b:Lanq;

.field public c:Z

.field public d:Z

.field public e:Layl;

.field public final synthetic f:Laza;

.field public g:Lvqp;

.field private h:Lanq;

.field private i:Landroid/util/Size;

.field private j:I


# direct methods
.method public constructor <init>(Laza;)V
    .locals 0

    .line 1
    iput-object p1, p0, Layz;->f:Laza;

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    const/4 p1, 0x0

    .line 7
    iput-boolean p1, p0, Layz;->c:Z

    .line 8
    .line 9
    iput-boolean p1, p0, Layz;->d:Z

    .line 10
    .line 11
    iput p1, p0, Layz;->j:I

    .line 12
    .line 13
    return-void
.end method

.method private final d()V
    .locals 3

    .line 1
    iget-object v0, p0, Layz;->e:Layl;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    iput-object v1, p0, Layz;->e:Layl;

    .line 5
    .line 6
    sget p0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 7
    .line 8
    const/16 v2, 0x1d

    .line 9
    .line 10
    if-lt p0, v2, :cond_0

    .line 11
    .line 12
    if-eqz v0, :cond_0

    .line 13
    .line 14
    new-instance p0, Landroid/view/SurfaceControl$Transaction;

    .line 15
    .line 16
    invoke-direct {p0}, Landroid/view/SurfaceControl$Transaction;-><init>()V

    .line 17
    .line 18
    .line 19
    :try_start_0
    iget-object v2, v0, Layl;->a:Landroid/view/SurfaceControl;

    .line 20
    .line 21
    invoke-static {p0, v2, v1}, Lck$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/SurfaceControl$Transaction;Landroid/view/SurfaceControl;Landroid/view/SurfaceControl;)Landroid/view/SurfaceControl$Transaction;

    .line 22
    .line 23
    .line 24
    move-result-object v2

    .line 25
    invoke-static {v2}, Lck$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/SurfaceControl$Transaction;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 26
    .line 27
    .line 28
    invoke-static {p0, v1}, Lzws;->x(Ljava/io/Closeable;Ljava/lang/Throwable;)V

    .line 29
    .line 30
    .line 31
    invoke-virtual {v0}, Layl;->a()V

    .line 32
    .line 33
    .line 34
    goto :goto_0

    .line 35
    :catchall_0
    move-exception v0

    .line 36
    :try_start_1
    throw v0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 37
    :catchall_1
    move-exception v1

    .line 38
    invoke-static {p0, v0}, Lzws;->x(Ljava/io/Closeable;Ljava/lang/Throwable;)V

    .line 39
    .line 40
    .line 41
    throw v1

    .line 42
    :cond_0
    :goto_0
    return-void
.end method


# virtual methods
.method public final a()V
    .locals 2

    .line 1
    iget-object v0, p0, Layz;->b:Lanq;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object v0, p0, Layz;->b:Lanq;

    .line 6
    .line 7
    invoke-static {v0}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 8
    .line 9
    .line 10
    const-string v0, "SurfaceViewImpl"

    .line 11
    .line 12
    const/4 v1, 0x3

    .line 13
    invoke-static {v0, v1}, Lamq;->f(Ljava/lang/String;I)Z

    .line 14
    .line 15
    .line 16
    iget-object v0, p0, Layz;->b:Lanq;

    .line 17
    .line 18
    invoke-virtual {v0}, Lanq;->e()Z

    .line 19
    .line 20
    .line 21
    move-result v0

    .line 22
    if-eqz v0, :cond_0

    .line 23
    .line 24
    iget-object p0, p0, Layz;->g:Lvqp;

    .line 25
    .line 26
    if-eqz p0, :cond_0

    .line 27
    .line 28
    invoke-virtual {p0}, Lvqp;->d()V

    .line 29
    .line 30
    .line 31
    :cond_0
    return-void
.end method

.method final b(ZLandroid/view/View;)V
    .locals 9

    .line 1
    iget-object v0, p0, Layz;->e:Layl;

    .line 2
    .line 3
    iget-object v1, p0, Layz;->i:Landroid/util/Size;

    .line 4
    .line 5
    sget v2, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 6
    .line 7
    const/16 v3, 0x1d

    .line 8
    .line 9
    if-lt v2, v3, :cond_8

    .line 10
    .line 11
    if-eqz v0, :cond_8

    .line 12
    .line 13
    if-eqz v1, :cond_8

    .line 14
    .line 15
    invoke-virtual {v1}, Landroid/util/Size;->getWidth()I

    .line 16
    .line 17
    .line 18
    move-result v2

    .line 19
    if-lez v2, :cond_8

    .line 20
    .line 21
    invoke-virtual {v1}, Landroid/util/Size;->getHeight()I

    .line 22
    .line 23
    .line 24
    move-result v2

    .line 25
    if-lez v2, :cond_8

    .line 26
    .line 27
    iget-object v2, p0, Layz;->f:Laza;

    .line 28
    .line 29
    iget-object v2, v2, Layu;->c:Layp;

    .line 30
    .line 31
    invoke-virtual {v2}, Layp;->a()I

    .line 32
    .line 33
    .line 34
    move-result v2

    .line 35
    if-nez p1, :cond_0

    .line 36
    .line 37
    iget p1, p0, Layz;->j:I

    .line 38
    .line 39
    if-eq v2, p1, :cond_8

    .line 40
    .line 41
    :cond_0
    invoke-virtual {v1}, Landroid/util/Size;->getWidth()I

    .line 42
    .line 43
    .line 44
    move-result p1

    .line 45
    invoke-virtual {v1}, Landroid/util/Size;->getHeight()I

    .line 46
    .line 47
    .line 48
    move-result v1

    .line 49
    if-lez p1, :cond_7

    .line 50
    .line 51
    if-lez v1, :cond_7

    .line 52
    .line 53
    new-instance v3, Landroid/graphics/Rect;

    .line 54
    .line 55
    const/4 v4, 0x0

    .line 56
    invoke-direct {v3, v4, v4, p1, v1}, Landroid/graphics/Rect;-><init>(IIII)V

    .line 57
    .line 58
    .line 59
    rem-int/lit16 v5, v2, 0x168

    .line 60
    .line 61
    neg-int v6, v5

    .line 62
    xor-int/lit16 v7, v5, 0x168

    .line 63
    .line 64
    or-int/2addr v6, v5

    .line 65
    and-int/2addr v7, v6

    .line 66
    const/16 v6, 0x1f

    .line 67
    .line 68
    shr-int/2addr v7, v6

    .line 69
    and-int/lit16 v7, v7, 0x168

    .line 70
    .line 71
    add-int/2addr v5, v7

    .line 72
    const/4 v7, 0x1

    .line 73
    if-eqz v5, :cond_4

    .line 74
    .line 75
    const/16 v8, 0x5a

    .line 76
    .line 77
    if-eq v5, v8, :cond_3

    .line 78
    .line 79
    const/16 v8, 0xb4

    .line 80
    .line 81
    if-eq v5, v8, :cond_2

    .line 82
    .line 83
    const/16 v3, 0x10e

    .line 84
    .line 85
    if-ne v5, v3, :cond_1

    .line 86
    .line 87
    invoke-static {p1, v1, v4}, Laus;->F(IIZ)Lueq;

    .line 88
    .line 89
    .line 90
    move-result-object p1

    .line 91
    goto :goto_0

    .line 92
    :cond_1
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 93
    .line 94
    const-string p1, "Rotation degrees must be a multiple of 90: "

    .line 95
    .line 96
    invoke-static {v2, p1}, La;->cd(ILjava/lang/String;)Ljava/lang/String;

    .line 97
    .line 98
    .line 99
    move-result-object p1

    .line 100
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 101
    .line 102
    .line 103
    throw p0

    .line 104
    :cond_2
    new-instance p1, Lueq;

    .line 105
    .line 106
    new-instance v1, Landroid/graphics/Rect;

    .line 107
    .line 108
    invoke-direct {v1, v3}, Landroid/graphics/Rect;-><init>(Landroid/graphics/Rect;)V

    .line 109
    .line 110
    .line 111
    const/4 v4, 0x3

    .line 112
    invoke-direct {p1, v3, v1, v4}, Lueq;-><init>(Landroid/graphics/Rect;Landroid/graphics/Rect;I)V

    .line 113
    .line 114
    .line 115
    goto :goto_0

    .line 116
    :cond_3
    invoke-static {p1, v1, v7}, Laus;->F(IIZ)Lueq;

    .line 117
    .line 118
    .line 119
    move-result-object p1

    .line 120
    goto :goto_0

    .line 121
    :cond_4
    new-instance p1, Lueq;

    .line 122
    .line 123
    new-instance v1, Landroid/graphics/Rect;

    .line 124
    .line 125
    invoke-direct {v1, v3}, Landroid/graphics/Rect;-><init>(Landroid/graphics/Rect;)V

    .line 126
    .line 127
    .line 128
    invoke-direct {p1, v3, v1, v4}, Lueq;-><init>(Landroid/graphics/Rect;Landroid/graphics/Rect;I)V

    .line 129
    .line 130
    .line 131
    :goto_0
    new-instance v1, Landroid/view/SurfaceControl$Transaction;

    .line 132
    .line 133
    invoke-direct {v1}, Landroid/view/SurfaceControl$Transaction;-><init>()V

    .line 134
    .line 135
    .line 136
    iget-object v0, v0, Layl;->a:Landroid/view/SurfaceControl;

    .line 137
    .line 138
    iget-object v3, p1, Lueq;->b:Ljava/lang/Object;

    .line 139
    .line 140
    check-cast v3, Landroid/graphics/Rect;

    .line 141
    .line 142
    iget-object v4, p1, Lueq;->c:Ljava/lang/Object;

    .line 143
    .line 144
    check-cast v4, Landroid/graphics/Rect;

    .line 145
    .line 146
    iget p1, p1, Lueq;->a:I

    .line 147
    .line 148
    invoke-static {v1, v0, v4, v3, p1}, Lck$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/SurfaceControl$Transaction;Landroid/view/SurfaceControl;Landroid/graphics/Rect;Landroid/graphics/Rect;I)Landroid/view/SurfaceControl$Transaction;

    .line 149
    .line 150
    .line 151
    sget p1, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 152
    .line 153
    if-lt p1, v6, :cond_6

    .line 154
    .line 155
    if-eqz p2, :cond_6

    .line 156
    .line 157
    invoke-static {p2}, Lht$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/View;)Landroid/view/AttachedSurfaceControl;

    .line 158
    .line 159
    .line 160
    move-result-object p1

    .line 161
    if-eqz p1, :cond_6

    .line 162
    .line 163
    invoke-static {p1, v1}, Lht$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/AttachedSurfaceControl;Landroid/view/SurfaceControl$Transaction;)Z

    .line 164
    .line 165
    .line 166
    move-result p1

    .line 167
    if-ne p1, v7, :cond_6

    .line 168
    .line 169
    sget p1, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 170
    .line 171
    const/16 v0, 0x22

    .line 172
    .line 173
    if-lt p1, v0, :cond_5

    .line 174
    .line 175
    invoke-static {v1}, Lck$$ExternalSyntheticApiModelOutline0;->m$1(Landroid/view/SurfaceControl$Transaction;)V

    .line 176
    .line 177
    .line 178
    :cond_5
    invoke-virtual {p2}, Landroid/view/View;->invalidate()V

    .line 179
    .line 180
    .line 181
    goto :goto_1

    .line 182
    :cond_6
    invoke-static {v1}, Lck$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/SurfaceControl$Transaction;)V

    .line 183
    .line 184
    .line 185
    invoke-static {v1}, Lck$$ExternalSyntheticApiModelOutline0;->m$1(Landroid/view/SurfaceControl$Transaction;)V

    .line 186
    .line 187
    .line 188
    :goto_1
    iput v2, p0, Layz;->j:I

    .line 189
    .line 190
    goto :goto_2

    .line 191
    :cond_7
    new-instance p0, Ljava/lang/StringBuilder;

    .line 192
    .line 193
    const-string p2, "Invalid content size: "

    .line 194
    .line 195
    invoke-direct {p0, p2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 196
    .line 197
    .line 198
    invoke-virtual {p0, p1}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 199
    .line 200
    .line 201
    const/16 p1, 0x78

    .line 202
    .line 203
    invoke-virtual {p0, p1}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 204
    .line 205
    .line 206
    invoke-virtual {p0, v1}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 207
    .line 208
    .line 209
    invoke-virtual {p0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 210
    .line 211
    .line 212
    move-result-object p0

    .line 213
    new-instance p1, Ljava/lang/IllegalArgumentException;

    .line 214
    .line 215
    invoke-direct {p1, p0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 216
    .line 217
    .line 218
    throw p1

    .line 219
    :cond_8
    :goto_2
    return-void
.end method

.method public final c()Z
    .locals 9

    .line 1
    iget-boolean v0, p0, Layz;->c:Z

    .line 2
    .line 3
    if-nez v0, :cond_3

    .line 4
    .line 5
    iget-object v0, p0, Layz;->b:Lanq;

    .line 6
    .line 7
    if-eqz v0, :cond_3

    .line 8
    .line 9
    iget-object v0, p0, Layz;->a:Landroid/util/Size;

    .line 10
    .line 11
    iget-object v1, p0, Layz;->i:Landroid/util/Size;

    .line 12
    .line 13
    invoke-static {v0, v1}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 14
    .line 15
    .line 16
    move-result v0

    .line 17
    if-eqz v0, :cond_3

    .line 18
    .line 19
    iget-object v0, p0, Layz;->f:Laza;

    .line 20
    .line 21
    iget-boolean v1, v0, Laza;->f:Z

    .line 22
    .line 23
    if-eqz v1, :cond_0

    .line 24
    .line 25
    iget-object v1, p0, Layz;->e:Layl;

    .line 26
    .line 27
    if-eqz v1, :cond_3

    .line 28
    .line 29
    :cond_0
    const-string v1, "SurfaceViewImpl"

    .line 30
    .line 31
    const/4 v2, 0x3

    .line 32
    invoke-static {v1, v2}, Lamq;->f(Ljava/lang/String;I)Z

    .line 33
    .line 34
    .line 35
    iget-object v1, p0, Layz;->g:Lvqp;

    .line 36
    .line 37
    iget-object v3, p0, Layz;->e:Layl;

    .line 38
    .line 39
    sget v4, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 40
    .line 41
    const/16 v5, 0x1d

    .line 42
    .line 43
    const/4 v6, 0x1

    .line 44
    if-lt v4, v5, :cond_2

    .line 45
    .line 46
    if-eqz v3, :cond_2

    .line 47
    .line 48
    iget v4, v3, Layl;->d:I

    .line 49
    .line 50
    if-lez v4, :cond_1

    .line 51
    .line 52
    add-int/2addr v4, v6

    .line 53
    iput v4, v3, Layl;->d:I

    .line 54
    .line 55
    iget-object v4, v3, Layl;->c:Landroid/view/Surface;

    .line 56
    .line 57
    goto :goto_0

    .line 58
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 59
    .line 60
    const-string v0, "Already released"

    .line 61
    .line 62
    invoke-direct {p0, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 63
    .line 64
    .line 65
    throw p0

    .line 66
    :cond_2
    iget-object v4, v0, Laza;->d:Landroid/view/SurfaceView;

    .line 67
    .line 68
    invoke-virtual {v4}, Landroid/view/SurfaceView;->getHolder()Landroid/view/SurfaceHolder;

    .line 69
    .line 70
    .line 71
    move-result-object v4

    .line 72
    invoke-interface {v4}, Landroid/view/SurfaceHolder;->getSurface()Landroid/view/Surface;

    .line 73
    .line 74
    .line 75
    move-result-object v4

    .line 76
    :goto_0
    iget-object v5, p0, Layz;->b:Lanq;

    .line 77
    .line 78
    invoke-static {v5}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 79
    .line 80
    .line 81
    move-result-object v5

    .line 82
    check-cast v5, Lanq;

    .line 83
    .line 84
    iget-object v7, v0, Laza;->d:Landroid/view/SurfaceView;

    .line 85
    .line 86
    invoke-virtual {v7}, Landroid/view/SurfaceView;->getContext()Landroid/content/Context;

    .line 87
    .line 88
    .line 89
    move-result-object v7

    .line 90
    invoke-static {v7}, Lbkj;->e(Landroid/content/Context;)Ljava/util/concurrent/Executor;

    .line 91
    .line 92
    .line 93
    move-result-object v7

    .line 94
    new-instance v8, Lavy;

    .line 95
    .line 96
    invoke-direct {v8, v3, v1, v2}, Lavy;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 97
    .line 98
    .line 99
    invoke-virtual {v5, v4, v7, v8}, Lanq;->c(Landroid/view/Surface;Ljava/util/concurrent/Executor;Lbmr;)V

    .line 100
    .line 101
    .line 102
    iput-boolean v6, p0, Layz;->c:Z

    .line 103
    .line 104
    invoke-virtual {v0}, Layu;->f()V

    .line 105
    .line 106
    .line 107
    goto :goto_1

    .line 108
    :cond_3
    const/4 v6, 0x0

    .line 109
    :goto_1
    return v6
.end method

.method public final surfaceChanged(Landroid/view/SurfaceHolder;III)V
    .locals 3

    .line 1
    const-string p1, "SurfaceViewImpl"

    .line 2
    .line 3
    const/4 p2, 0x3

    .line 4
    invoke-static {p1, p2}, Lamq;->f(Ljava/lang/String;I)Z

    .line 5
    .line 6
    .line 7
    iget-object p1, p0, Layz;->i:Landroid/util/Size;

    .line 8
    .line 9
    new-instance p2, Landroid/util/Size;

    .line 10
    .line 11
    invoke-direct {p2, p3, p4}, Landroid/util/Size;-><init>(II)V

    .line 12
    .line 13
    .line 14
    iput-object p2, p0, Layz;->i:Landroid/util/Size;

    .line 15
    .line 16
    iget-object p2, p0, Layz;->f:Laza;

    .line 17
    .line 18
    iget-boolean v0, p2, Laza;->f:Z

    .line 19
    .line 20
    if-eqz v0, :cond_2

    .line 21
    .line 22
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 23
    .line 24
    const/16 v1, 0x1d

    .line 25
    .line 26
    if-lt v0, v1, :cond_2

    .line 27
    .line 28
    iget-object v0, p0, Layz;->i:Landroid/util/Size;

    .line 29
    .line 30
    invoke-virtual {v0, p1}, Landroid/util/Size;->equals(Ljava/lang/Object;)Z

    .line 31
    .line 32
    .line 33
    move-result p1

    .line 34
    iget-object v0, p0, Layz;->e:Layl;

    .line 35
    .line 36
    if-eqz v0, :cond_0

    .line 37
    .line 38
    if-nez p1, :cond_0

    .line 39
    .line 40
    iget-boolean v0, p0, Layz;->c:Z

    .line 41
    .line 42
    if-nez v0, :cond_0

    .line 43
    .line 44
    invoke-direct {p0}, Layz;->d()V

    .line 45
    .line 46
    .line 47
    :cond_0
    iget-object v0, p0, Layz;->e:Layl;

    .line 48
    .line 49
    const/4 v1, 0x0

    .line 50
    const/4 v2, 0x1

    .line 51
    if-nez v0, :cond_1

    .line 52
    .line 53
    new-instance p1, Layl;

    .line 54
    .line 55
    iget-object p2, p2, Laza;->d:Landroid/view/SurfaceView;

    .line 56
    .line 57
    invoke-direct {p1, p2, p3, p4}, Layl;-><init>(Landroid/view/SurfaceView;II)V

    .line 58
    .line 59
    .line 60
    iput-object p1, p0, Layz;->e:Layl;

    .line 61
    .line 62
    invoke-virtual {p0, v2, v1}, Layz;->b(ZLandroid/view/View;)V

    .line 63
    .line 64
    .line 65
    goto :goto_0

    .line 66
    :cond_1
    if-nez p1, :cond_2

    .line 67
    .line 68
    new-instance p1, Landroid/view/SurfaceControl$Transaction;

    .line 69
    .line 70
    invoke-direct {p1}, Landroid/view/SurfaceControl$Transaction;-><init>()V

    .line 71
    .line 72
    .line 73
    :try_start_0
    iget-object p2, v0, Layl;->a:Landroid/view/SurfaceControl;

    .line 74
    .line 75
    invoke-static {p1, p2, p3, p4}, Lck$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/SurfaceControl$Transaction;Landroid/view/SurfaceControl;II)Landroid/view/SurfaceControl$Transaction;

    .line 76
    .line 77
    .line 78
    move-result-object p2

    .line 79
    iget-object v0, v0, Layl;->b:Landroid/view/SurfaceControl;

    .line 80
    .line 81
    invoke-static {p2, v0, p3, p4}, Lck$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/SurfaceControl$Transaction;Landroid/view/SurfaceControl;II)Landroid/view/SurfaceControl$Transaction;

    .line 82
    .line 83
    .line 84
    move-result-object p2

    .line 85
    invoke-static {p2}, Lck$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/SurfaceControl$Transaction;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 86
    .line 87
    .line 88
    invoke-static {p1, v1}, Lzws;->x(Ljava/io/Closeable;Ljava/lang/Throwable;)V

    .line 89
    .line 90
    .line 91
    iget-object p1, p0, Layz;->f:Laza;

    .line 92
    .line 93
    iget-object p1, p1, Laza;->d:Landroid/view/SurfaceView;

    .line 94
    .line 95
    invoke-virtual {p0, v2, p1}, Layz;->b(ZLandroid/view/View;)V

    .line 96
    .line 97
    .line 98
    goto :goto_0

    .line 99
    :catchall_0
    move-exception p0

    .line 100
    :try_start_1
    throw p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 101
    :catchall_1
    move-exception p2

    .line 102
    invoke-static {p1, p0}, Lzws;->x(Ljava/io/Closeable;Ljava/lang/Throwable;)V

    .line 103
    .line 104
    .line 105
    throw p2

    .line 106
    :cond_2
    :goto_0
    invoke-virtual {p0}, Layz;->c()Z

    .line 107
    .line 108
    .line 109
    return-void
.end method

.method public final surfaceCreated(Landroid/view/SurfaceHolder;)V
    .locals 1

    .line 1
    const-string p1, "SurfaceViewImpl"

    .line 2
    .line 3
    const/4 v0, 0x3

    .line 4
    invoke-static {p1, v0}, Lamq;->f(Ljava/lang/String;I)Z

    .line 5
    .line 6
    .line 7
    iget-boolean p1, p0, Layz;->d:Z

    .line 8
    .line 9
    if-eqz p1, :cond_0

    .line 10
    .line 11
    iget-object p1, p0, Layz;->h:Lanq;

    .line 12
    .line 13
    if-eqz p1, :cond_0

    .line 14
    .line 15
    invoke-virtual {p1}, Lanq;->f()V

    .line 16
    .line 17
    .line 18
    const/4 p1, 0x0

    .line 19
    iput-object p1, p0, Layz;->h:Lanq;

    .line 20
    .line 21
    const/4 p1, 0x0

    .line 22
    iput-boolean p1, p0, Layz;->d:Z

    .line 23
    .line 24
    :cond_0
    return-void
.end method

.method public final surfaceDestroyed(Landroid/view/SurfaceHolder;)V
    .locals 2

    .line 1
    const-string p1, "SurfaceViewImpl"

    .line 2
    .line 3
    const/4 v0, 0x3

    .line 4
    invoke-static {p1, v0}, Lamq;->f(Ljava/lang/String;I)Z

    .line 5
    .line 6
    .line 7
    iget-boolean v1, p0, Layz;->c:Z

    .line 8
    .line 9
    if-eqz v1, :cond_0

    .line 10
    .line 11
    iget-object v1, p0, Layz;->b:Lanq;

    .line 12
    .line 13
    if-eqz v1, :cond_1

    .line 14
    .line 15
    iget-object v1, p0, Layz;->b:Lanq;

    .line 16
    .line 17
    invoke-static {v1}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 18
    .line 19
    .line 20
    invoke-static {p1, v0}, Lamq;->f(Ljava/lang/String;I)Z

    .line 21
    .line 22
    .line 23
    iget-object p1, p0, Layz;->b:Lanq;

    .line 24
    .line 25
    iget-object p1, p1, Lanq;->g:Lard;

    .line 26
    .line 27
    invoke-virtual {p1}, Lard;->d()V

    .line 28
    .line 29
    .line 30
    goto :goto_0

    .line 31
    :cond_0
    invoke-virtual {p0}, Layz;->a()V

    .line 32
    .line 33
    .line 34
    :cond_1
    :goto_0
    const/4 p1, 0x1

    .line 35
    iput-boolean p1, p0, Layz;->d:Z

    .line 36
    .line 37
    iget-object p1, p0, Layz;->b:Lanq;

    .line 38
    .line 39
    if-eqz p1, :cond_2

    .line 40
    .line 41
    iput-object p1, p0, Layz;->h:Lanq;

    .line 42
    .line 43
    :cond_2
    invoke-direct {p0}, Layz;->d()V

    .line 44
    .line 45
    .line 46
    const/4 p1, 0x0

    .line 47
    iput-boolean p1, p0, Layz;->c:Z

    .line 48
    .line 49
    const/4 p1, 0x0

    .line 50
    iput-object p1, p0, Layz;->b:Lanq;

    .line 51
    .line 52
    iput-object p1, p0, Layz;->g:Lvqp;

    .line 53
    .line 54
    iput-object p1, p0, Layz;->i:Landroid/util/Size;

    .line 55
    .line 56
    iput-object p1, p0, Layz;->a:Landroid/util/Size;

    .line 57
    .line 58
    return-void
.end method
