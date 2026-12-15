.class public final Lflw;
.super Landroid/graphics/drawable/Drawable;
.source "PG"

# interfaces
.implements Ljava/lang/AutoCloseable;


# instance fields
.field public final a:Lowb;

.field public final b:Lowb;

.field public final c:Lowb;

.field public final d:Lowb;

.field public final e:Lflx;

.field public final f:Lfmb;

.field public g:Z

.field public h:F

.field public i:I

.field public j:Z

.field public final k:Lfma;

.field private final l:Landroid/graphics/Paint;

.field private final m:Landroid/view/Choreographer$FrameCallback;

.field private final n:Lfma;

.field private o:Z


# direct methods
.method public constructor <init>()V
    .locals 1

    .line 123
    invoke-static {}, Lfmd;->r()Lfmd;

    move-result-object v0

    invoke-direct {p0, v0}, Lflw;-><init>(Lfmd;)V

    return-void
.end method

.method public constructor <init>(Lfmd;)V
    .locals 9

    .line 1
    invoke-direct {p0}, Landroid/graphics/drawable/Drawable;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Lflx;

    .line 5
    .line 6
    invoke-direct {v0}, Lflx;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lflw;->e:Lflx;

    .line 10
    .line 11
    new-instance v0, Landroid/graphics/Paint;

    .line 12
    .line 13
    invoke-direct {v0}, Landroid/graphics/Paint;-><init>()V

    .line 14
    .line 15
    .line 16
    iput-object v0, p0, Lflw;->l:Landroid/graphics/Paint;

    .line 17
    .line 18
    const/4 v0, 0x0

    .line 19
    iput-boolean v0, p0, Lflw;->g:Z

    .line 20
    .line 21
    new-instance v1, Lfma;

    .line 22
    .line 23
    const/4 v2, 0x0

    .line 24
    invoke-direct {v1, v2}, Lfma;-><init>([B)V

    .line 25
    .line 26
    .line 27
    iput-object v1, p0, Lflw;->k:Lfma;

    .line 28
    .line 29
    iput v0, p0, Lflw;->i:I

    .line 30
    .line 31
    const/high16 v2, 0x3f800000    # 1.0f

    .line 32
    .line 33
    invoke-static {v2}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 34
    .line 35
    .line 36
    move-result-object v2

    .line 37
    const-string v3, "offscreenRenderScale must be in (0, 1], got: %s"

    .line 38
    .line 39
    const/4 v4, 0x1

    .line 40
    invoke-static {v4, v3, v2}, Lwcs;->bm(ZLjava/lang/String;Ljava/lang/Object;)V

    .line 41
    .line 42
    .line 43
    sget-object v2, Lndf;->al:Lomh;

    .line 44
    .line 45
    invoke-interface {v2}, Lomh;->g()Ljava/lang/Object;

    .line 46
    .line 47
    .line 48
    move-result-object v2

    .line 49
    check-cast v2, Ljava/lang/Boolean;

    .line 50
    .line 51
    invoke-virtual {v2}, Ljava/lang/Boolean;->booleanValue()Z

    .line 52
    .line 53
    .line 54
    move-result v2

    .line 55
    iput-boolean v2, p0, Lflw;->j:Z

    .line 56
    .line 57
    new-instance v2, Lowb;

    .line 58
    .line 59
    const/4 v7, 0x0

    .line 60
    const/4 v8, 0x0

    .line 61
    const/4 v3, 0x0

    .line 62
    const/4 v5, 0x0

    .line 63
    const/4 v6, 0x0

    .line 64
    invoke-direct/range {v2 .. v8}, Lowb;-><init>(ZZZZZZ)V

    .line 65
    .line 66
    .line 67
    iput-object v2, p0, Lflw;->a:Lowb;

    .line 68
    .line 69
    new-instance v2, Lowb;

    .line 70
    .line 71
    const/4 v4, 0x0

    .line 72
    const/4 v5, 0x1

    .line 73
    invoke-direct/range {v2 .. v8}, Lowb;-><init>(ZZZZZZ)V

    .line 74
    .line 75
    .line 76
    iput-object v2, p0, Lflw;->b:Lowb;

    .line 77
    .line 78
    new-instance v2, Lowb;

    .line 79
    .line 80
    invoke-direct/range {v2 .. v8}, Lowb;-><init>(ZZZZZZ)V

    .line 81
    .line 82
    .line 83
    iput-object v2, p0, Lflw;->c:Lowb;

    .line 84
    .line 85
    new-instance v2, Lowb;

    .line 86
    .line 87
    const/4 v8, 0x1

    .line 88
    const/4 v5, 0x0

    .line 89
    invoke-direct/range {v2 .. v8}, Lowb;-><init>(ZZZZZZ)V

    .line 90
    .line 91
    .line 92
    iput-object v2, p0, Lflw;->d:Lowb;

    .line 93
    .line 94
    new-instance v2, Lfma;

    .line 95
    .line 96
    invoke-direct {v2}, Lfma;-><init>()V

    .line 97
    .line 98
    .line 99
    iput-object v2, p0, Lflw;->n:Lfma;

    .line 100
    .line 101
    new-instance v2, Lfmb;

    .line 102
    .line 103
    invoke-direct {v2, p1}, Lfmb;-><init>(Lfmd;)V

    .line 104
    .line 105
    .line 106
    iput-object v2, p0, Lflw;->f:Lfmb;

    .line 107
    .line 108
    new-instance p1, Lflv;

    .line 109
    .line 110
    invoke-direct {p1, p0, v0}, Lflv;-><init>(Ljava/lang/Object;I)V

    .line 111
    .line 112
    .line 113
    iput-object p1, p0, Lflw;->m:Landroid/view/Choreographer$FrameCallback;

    .line 114
    .line 115
    iget p0, p0, Lflw;->i:I

    .line 116
    .line 117
    const-string p1, "color"

    .line 118
    .line 119
    invoke-static {v1, p1, p0}, Lan$$ExternalSyntheticApiModelOutline0;->m(Lfma;Ljava/lang/String;I)V

    .line 120
    .line 121
    .line 122
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Runnable;)V
    .locals 5

    .line 1
    new-instance v0, Lfll;

    .line 2
    .line 3
    const/4 v1, 0x3

    .line 4
    invoke-direct {v0, p0, v1}, Lfll;-><init>(Ljava/lang/Object;I)V

    .line 5
    .line 6
    .line 7
    iget-object p0, p0, Lflw;->e:Lflx;

    .line 8
    .line 9
    iget-wide v1, p0, Lflx;->f:J

    .line 10
    .line 11
    const-wide/16 v3, 0x0

    .line 12
    .line 13
    cmp-long v1, v1, v3

    .line 14
    .line 15
    if-gtz v1, :cond_0

    .line 16
    .line 17
    iget-object v1, p0, Lflx;->q:Landroid/view/Choreographer$FrameCallback;

    .line 18
    .line 19
    invoke-static {}, Landroid/view/Choreographer;->getInstance()Landroid/view/Choreographer;

    .line 20
    .line 21
    .line 22
    move-result-object v2

    .line 23
    invoke-virtual {v2, v1}, Landroid/view/Choreographer;->postFrameCallback(Landroid/view/Choreographer$FrameCallback;)V

    .line 24
    .line 25
    .line 26
    :cond_0
    iput-object v0, p0, Lflx;->g:Ljava/lang/Runnable;

    .line 27
    .line 28
    const/4 v0, 0x0

    .line 29
    iput-boolean v0, p0, Lflx;->h:Z

    .line 30
    .line 31
    iput-boolean v0, p0, Lflx;->i:Z

    .line 32
    .line 33
    const/4 v1, 0x1

    .line 34
    iput-boolean v1, p0, Lflx;->j:Z

    .line 35
    .line 36
    iput-boolean v0, p0, Lflx;->k:Z

    .line 37
    .line 38
    invoke-static {}, Landroid/view/animation/AnimationUtils;->currentAnimationTimeMillis()J

    .line 39
    .line 40
    .line 41
    move-result-wide v0

    .line 42
    iput-wide v0, p0, Lflx;->f:J

    .line 43
    .line 44
    iput-object p1, p0, Lflx;->p:Ljava/lang/Runnable;

    .line 45
    .line 46
    return-void
.end method

.method public final b()V
    .locals 1

    .line 1
    invoke-static {}, Landroid/view/Choreographer;->getInstance()Landroid/view/Choreographer;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    iget-object p0, p0, Lflw;->m:Landroid/view/Choreographer$FrameCallback;

    .line 6
    .line 7
    invoke-virtual {v0, p0}, Landroid/view/Choreographer;->postFrameCallback(Landroid/view/Choreographer$FrameCallback;)V

    .line 8
    .line 9
    .line 10
    return-void
.end method

.method public final c(Z)V
    .locals 1

    .line 1
    iget-object v0, p0, Lflw;->d:Lowb;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-boolean v0, p0, Lflw;->o:Z

    .line 6
    .line 7
    if-eq v0, p1, :cond_0

    .line 8
    .line 9
    iput-boolean p1, p0, Lflw;->o:Z

    .line 10
    .line 11
    invoke-virtual {p0}, Lflw;->invalidateSelf()V

    .line 12
    .line 13
    .line 14
    :cond_0
    return-void
.end method

.method public final close()V
    .locals 0

    .line 1
    invoke-virtual {p0}, Lflw;->e()V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public final d()V
    .locals 3

    .line 1
    const/4 v0, 0x1

    .line 2
    iput-boolean v0, p0, Lflw;->g:Z

    .line 3
    .line 4
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    invoke-virtual {v0}, Lj$/time/Instant;->toEpochMilli()J

    .line 9
    .line 10
    .line 11
    move-result-wide v0

    .line 12
    iget-object v2, p0, Lflw;->a:Lowb;

    .line 13
    .line 14
    if-eqz v2, :cond_0

    .line 15
    .line 16
    iput-wide v0, v2, Lowb;->g:J

    .line 17
    .line 18
    :cond_0
    iget-object v2, p0, Lflw;->b:Lowb;

    .line 19
    .line 20
    iput-wide v0, v2, Lowb;->g:J

    .line 21
    .line 22
    iget-object v2, p0, Lflw;->c:Lowb;

    .line 23
    .line 24
    if-eqz v2, :cond_1

    .line 25
    .line 26
    iput-wide v0, v2, Lowb;->g:J

    .line 27
    .line 28
    :cond_1
    iget-object v2, p0, Lflw;->d:Lowb;

    .line 29
    .line 30
    if-eqz v2, :cond_2

    .line 31
    .line 32
    iput-wide v0, v2, Lowb;->g:J

    .line 33
    .line 34
    :cond_2
    invoke-virtual {p0}, Lflw;->b()V

    .line 35
    .line 36
    .line 37
    return-void
.end method

.method public final draw(Landroid/graphics/Canvas;)V
    .locals 12

    .line 1
    invoke-virtual {p1}, Landroid/graphics/Canvas;->isHardwareAccelerated()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_7

    .line 6
    .line 7
    invoke-virtual {p0}, Lflw;->getBounds()Landroid/graphics/Rect;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    invoke-virtual {v0}, Landroid/graphics/Rect;->width()I

    .line 12
    .line 13
    .line 14
    move-result v1

    .line 15
    invoke-virtual {v0}, Landroid/graphics/Rect;->height()I

    .line 16
    .line 17
    .line 18
    move-result v2

    .line 19
    if-lez v1, :cond_7

    .line 20
    .line 21
    if-lez v2, :cond_7

    .line 22
    .line 23
    invoke-virtual {p1}, Landroid/graphics/Canvas;->save()I

    .line 24
    .line 25
    .line 26
    iget v3, v0, Landroid/graphics/Rect;->left:I

    .line 27
    .line 28
    int-to-float v3, v3

    .line 29
    iget v0, v0, Landroid/graphics/Rect;->top:I

    .line 30
    .line 31
    int-to-float v0, v0

    .line 32
    invoke-virtual {p1, v3, v0}, Landroid/graphics/Canvas;->translate(FF)V

    .line 33
    .line 34
    .line 35
    iget-object v10, p0, Lflw;->l:Landroid/graphics/Paint;

    .line 36
    .line 37
    invoke-static {}, Ley$$ExternalSyntheticApiModelOutline0;->m()Landroid/graphics/BlendMode;

    .line 38
    .line 39
    .line 40
    move-result-object v0

    .line 41
    invoke-static {v10, v0}, Lck$$ExternalSyntheticApiModelOutline0;->m(Landroid/graphics/Paint;Landroid/graphics/BlendMode;)V

    .line 42
    .line 43
    .line 44
    iget-boolean v0, p0, Lflw;->j:Z

    .line 45
    .line 46
    const-string v11, "input_shader"

    .line 47
    .line 48
    if-eqz v0, :cond_0

    .line 49
    .line 50
    iget-object v0, p0, Lflw;->f:Lfmb;

    .line 51
    .line 52
    goto :goto_0

    .line 53
    :cond_0
    iget-object v0, p0, Lflw;->a:Lowb;

    .line 54
    .line 55
    if-eqz v0, :cond_1

    .line 56
    .line 57
    iget v3, p0, Lflw;->i:I

    .line 58
    .line 59
    iget-object v0, v0, Lowb;->f:Lwln;

    .line 60
    .line 61
    if-eqz v3, :cond_2

    .line 62
    .line 63
    iget-object v3, p0, Lflw;->k:Lfma;

    .line 64
    .line 65
    invoke-static {v3, v11, v0}, Lan$$ExternalSyntheticApiModelOutline0;->m(Lfma;Ljava/lang/String;Landroid/graphics/Shader;)V

    .line 66
    .line 67
    .line 68
    move-object v0, v3

    .line 69
    goto :goto_0

    .line 70
    :cond_1
    const/4 v0, 0x0

    .line 71
    :cond_2
    :goto_0
    int-to-float v6, v1

    .line 72
    int-to-float v7, v2

    .line 73
    if-eqz v0, :cond_3

    .line 74
    .line 75
    iget-object v1, p0, Lflw;->e:Lflx;

    .line 76
    .line 77
    invoke-static {v1, v11, v0}, Lan$$ExternalSyntheticApiModelOutline0;->m(Lflx;Ljava/lang/String;Landroid/graphics/Shader;)V

    .line 78
    .line 79
    .line 80
    invoke-virtual {v10, v1}, Landroid/graphics/Paint;->setShader(Landroid/graphics/Shader;)Landroid/graphics/Shader;

    .line 81
    .line 82
    .line 83
    iget v8, p0, Lflw;->h:F

    .line 84
    .line 85
    const/4 v4, 0x0

    .line 86
    neg-float v5, v8

    .line 87
    move v9, v8

    .line 88
    move-object v3, p1

    .line 89
    invoke-virtual/range {v3 .. v10}, Landroid/graphics/Canvas;->drawRoundRect(FFFFFFLandroid/graphics/Paint;)V

    .line 90
    .line 91
    .line 92
    goto :goto_1

    .line 93
    :cond_3
    move-object v3, p1

    .line 94
    :goto_1
    iget-object p1, p0, Lflw;->e:Lflx;

    .line 95
    .line 96
    iget-object v1, p0, Lflw;->b:Lowb;

    .line 97
    .line 98
    iget-object v1, v1, Lowb;->f:Lwln;

    .line 99
    .line 100
    invoke-static {p1, v11, v1}, Lan$$ExternalSyntheticApiModelOutline0;->m(Lflx;Ljava/lang/String;Landroid/graphics/Shader;)V

    .line 101
    .line 102
    .line 103
    invoke-virtual {v10, p1}, Landroid/graphics/Paint;->setShader(Landroid/graphics/Shader;)Landroid/graphics/Shader;

    .line 104
    .line 105
    .line 106
    invoke-static {}, Lck$$ExternalSyntheticApiModelOutline0;->m()Landroid/graphics/BlendMode;

    .line 107
    .line 108
    .line 109
    move-result-object v1

    .line 110
    invoke-static {v10, v1}, Lck$$ExternalSyntheticApiModelOutline0;->m(Landroid/graphics/Paint;Landroid/graphics/BlendMode;)V

    .line 111
    .line 112
    .line 113
    iget v8, p0, Lflw;->h:F

    .line 114
    .line 115
    const/4 v4, 0x0

    .line 116
    neg-float v5, v8

    .line 117
    move v9, v8

    .line 118
    invoke-virtual/range {v3 .. v10}, Landroid/graphics/Canvas;->drawRoundRect(FFFFFFLandroid/graphics/Paint;)V

    .line 119
    .line 120
    .line 121
    iget-object v1, p0, Lflw;->c:Lowb;

    .line 122
    .line 123
    if-eqz v1, :cond_4

    .line 124
    .line 125
    sget-object v2, Lndf;->ak:Lomh;

    .line 126
    .line 127
    invoke-interface {v2}, Lomh;->g()Ljava/lang/Object;

    .line 128
    .line 129
    .line 130
    move-result-object v2

    .line 131
    check-cast v2, Ljava/lang/Boolean;

    .line 132
    .line 133
    invoke-virtual {v2}, Ljava/lang/Boolean;->booleanValue()Z

    .line 134
    .line 135
    .line 136
    move-result v2

    .line 137
    if-eqz v2, :cond_4

    .line 138
    .line 139
    iget-object v1, v1, Lowb;->f:Lwln;

    .line 140
    .line 141
    invoke-static {p1, v11, v1}, Lan$$ExternalSyntheticApiModelOutline0;->m(Lflx;Ljava/lang/String;Landroid/graphics/Shader;)V

    .line 142
    .line 143
    .line 144
    invoke-virtual {v10, p1}, Landroid/graphics/Paint;->setShader(Landroid/graphics/Shader;)Landroid/graphics/Shader;

    .line 145
    .line 146
    .line 147
    iget v8, p0, Lflw;->h:F

    .line 148
    .line 149
    const/4 v4, 0x0

    .line 150
    neg-float v5, v8

    .line 151
    move v9, v8

    .line 152
    invoke-virtual/range {v3 .. v10}, Landroid/graphics/Canvas;->drawRoundRect(FFFFFFLandroid/graphics/Paint;)V

    .line 153
    .line 154
    .line 155
    :cond_4
    iget-object v1, p0, Lflw;->d:Lowb;

    .line 156
    .line 157
    if-eqz v1, :cond_6

    .line 158
    .line 159
    invoke-static {}, Ley$$ExternalSyntheticApiModelOutline0;->m()Landroid/graphics/BlendMode;

    .line 160
    .line 161
    .line 162
    move-result-object v2

    .line 163
    invoke-static {v10, v2}, Lck$$ExternalSyntheticApiModelOutline0;->m(Landroid/graphics/Paint;Landroid/graphics/BlendMode;)V

    .line 164
    .line 165
    .line 166
    iget-boolean v2, p0, Lflw;->o:Z

    .line 167
    .line 168
    if-eqz v2, :cond_5

    .line 169
    .line 170
    iget-object v2, p0, Lflw;->n:Lfma;

    .line 171
    .line 172
    if-eqz v2, :cond_5

    .line 173
    .line 174
    if-eqz v0, :cond_5

    .line 175
    .line 176
    invoke-static {p1, v11, v0}, Lan$$ExternalSyntheticApiModelOutline0;->m(Lflx;Ljava/lang/String;Landroid/graphics/Shader;)V

    .line 177
    .line 178
    .line 179
    const-string v0, "mask"

    .line 180
    .line 181
    invoke-static {v2, v0, p1}, Lan$$ExternalSyntheticApiModelOutline0;->m(Lfma;Ljava/lang/String;Landroid/graphics/Shader;)V

    .line 182
    .line 183
    .line 184
    iget-object p1, v1, Lowb;->f:Lwln;

    .line 185
    .line 186
    const-string v0, "source"

    .line 187
    .line 188
    invoke-static {v2, v0, p1}, Lan$$ExternalSyntheticApiModelOutline0;->m(Lfma;Ljava/lang/String;Landroid/graphics/Shader;)V

    .line 189
    .line 190
    .line 191
    invoke-virtual {v10, v2}, Landroid/graphics/Paint;->setShader(Landroid/graphics/Shader;)Landroid/graphics/Shader;

    .line 192
    .line 193
    .line 194
    goto :goto_2

    .line 195
    :cond_5
    iget-object v0, v1, Lowb;->f:Lwln;

    .line 196
    .line 197
    invoke-static {p1, v11, v0}, Lan$$ExternalSyntheticApiModelOutline0;->m(Lflx;Ljava/lang/String;Landroid/graphics/Shader;)V

    .line 198
    .line 199
    .line 200
    invoke-virtual {v10, p1}, Landroid/graphics/Paint;->setShader(Landroid/graphics/Shader;)Landroid/graphics/Shader;

    .line 201
    .line 202
    .line 203
    :goto_2
    iget v8, p0, Lflw;->h:F

    .line 204
    .line 205
    const/4 v4, 0x0

    .line 206
    neg-float v5, v8

    .line 207
    move v9, v8

    .line 208
    invoke-virtual/range {v3 .. v10}, Landroid/graphics/Canvas;->drawRoundRect(FFFFFFLandroid/graphics/Paint;)V

    .line 209
    .line 210
    .line 211
    :cond_6
    invoke-virtual {v3}, Landroid/graphics/Canvas;->restore()V

    .line 212
    .line 213
    .line 214
    :cond_7
    return-void
.end method

.method public final e()V
    .locals 3

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-boolean v0, p0, Lflw;->g:Z

    .line 3
    .line 4
    invoke-static {}, Landroid/view/Choreographer;->getInstance()Landroid/view/Choreographer;

    .line 5
    .line 6
    .line 7
    move-result-object v1

    .line 8
    iget-object v2, p0, Lflw;->m:Landroid/view/Choreographer$FrameCallback;

    .line 9
    .line 10
    invoke-virtual {v1, v2}, Landroid/view/Choreographer;->removeFrameCallback(Landroid/view/Choreographer$FrameCallback;)V

    .line 11
    .line 12
    .line 13
    iget-object p0, p0, Lflw;->e:Lflx;

    .line 14
    .line 15
    const-wide/16 v1, 0x0

    .line 16
    .line 17
    iput-wide v1, p0, Lflx;->f:J

    .line 18
    .line 19
    invoke-static {}, Landroid/view/Choreographer;->getInstance()Landroid/view/Choreographer;

    .line 20
    .line 21
    .line 22
    move-result-object v1

    .line 23
    iget-object v2, p0, Lflx;->q:Landroid/view/Choreographer$FrameCallback;

    .line 24
    .line 25
    invoke-virtual {v1, v2}, Landroid/view/Choreographer;->removeFrameCallback(Landroid/view/Choreographer$FrameCallback;)V

    .line 26
    .line 27
    .line 28
    const/4 v1, 0x0

    .line 29
    iput-object v1, p0, Lflx;->g:Ljava/lang/Runnable;

    .line 30
    .line 31
    iput-object v1, p0, Lflx;->p:Ljava/lang/Runnable;

    .line 32
    .line 33
    iput-boolean v0, p0, Lflx;->k:Z

    .line 34
    .line 35
    iput-boolean v0, p0, Lflx;->i:Z

    .line 36
    .line 37
    iput-boolean v0, p0, Lflx;->j:Z

    .line 38
    .line 39
    iput-boolean v0, p0, Lflx;->l:Z

    .line 40
    .line 41
    return-void
.end method

.method public final getOpacity()I
    .locals 0

    .line 1
    const/4 p0, -0x3

    .line 2
    return p0
.end method

.method public final onBoundsChange(Landroid/graphics/Rect;)V
    .locals 8

    .line 1
    invoke-super {p0, p1}, Landroid/graphics/drawable/Drawable;->onBoundsChange(Landroid/graphics/Rect;)V

    .line 2
    .line 3
    .line 4
    iget-object v0, p0, Lflw;->e:Lflx;

    .line 5
    .line 6
    invoke-virtual {p1}, Landroid/graphics/Rect;->width()I

    .line 7
    .line 8
    .line 9
    move-result v1

    .line 10
    invoke-virtual {p1}, Landroid/graphics/Rect;->height()I

    .line 11
    .line 12
    .line 13
    move-result v2

    .line 14
    iput v1, v0, Lflx;->e:I

    .line 15
    .line 16
    int-to-float v1, v1

    .line 17
    int-to-float v2, v2

    .line 18
    const-string v3, "in_size"

    .line 19
    .line 20
    invoke-static {v0, v3, v1, v2}, Lan$$ExternalSyntheticApiModelOutline0;->m(Lflx;Ljava/lang/String;FF)V

    .line 21
    .line 22
    .line 23
    const-string v4, "x1"

    .line 24
    .line 25
    const/4 v5, 0x0

    .line 26
    invoke-static {v0, v4, v5}, Lan$$ExternalSyntheticApiModelOutline0;->m(Lflx;Ljava/lang/String;F)V

    .line 27
    .line 28
    .line 29
    const-string v4, "x2"

    .line 30
    .line 31
    invoke-static {v0, v4, v1}, Lan$$ExternalSyntheticApiModelOutline0;->m(Lflx;Ljava/lang/String;F)V

    .line 32
    .line 33
    .line 34
    add-float v4, v2, v2

    .line 35
    .line 36
    const/high16 v6, 0x40400000    # 3.0f

    .line 37
    .line 38
    div-float/2addr v4, v6

    .line 39
    const-string v7, "y"

    .line 40
    .line 41
    invoke-static {v0, v7, v4}, Lan$$ExternalSyntheticApiModelOutline0;->m(Lflx;Ljava/lang/String;F)V

    .line 42
    .line 43
    .line 44
    const-string v4, "in_FeatherRadius"

    .line 45
    .line 46
    div-float/2addr v2, v6

    .line 47
    invoke-static {v0, v4, v2}, Lan$$ExternalSyntheticApiModelOutline0;->m(Lflx;Ljava/lang/String;F)V

    .line 48
    .line 49
    .line 50
    iput v5, v0, Lflx;->m:F

    .line 51
    .line 52
    iput v1, v0, Lflx;->n:F

    .line 53
    .line 54
    iget-object v0, p0, Lflw;->a:Lowb;

    .line 55
    .line 56
    if-eqz v0, :cond_0

    .line 57
    .line 58
    invoke-virtual {p1}, Landroid/graphics/Rect;->width()I

    .line 59
    .line 60
    .line 61
    move-result v1

    .line 62
    int-to-float v1, v1

    .line 63
    invoke-virtual {p1}, Landroid/graphics/Rect;->height()I

    .line 64
    .line 65
    .line 66
    move-result v2

    .line 67
    int-to-float v2, v2

    .line 68
    invoke-virtual {v0, v1, v2}, Lowb;->e(FF)V

    .line 69
    .line 70
    .line 71
    :cond_0
    iget-object v0, p0, Lflw;->b:Lowb;

    .line 72
    .line 73
    invoke-virtual {p1}, Landroid/graphics/Rect;->width()I

    .line 74
    .line 75
    .line 76
    move-result v1

    .line 77
    int-to-float v1, v1

    .line 78
    invoke-virtual {p1}, Landroid/graphics/Rect;->height()I

    .line 79
    .line 80
    .line 81
    move-result v2

    .line 82
    int-to-float v2, v2

    .line 83
    invoke-virtual {v0, v1, v2}, Lowb;->e(FF)V

    .line 84
    .line 85
    .line 86
    iget-object v0, p0, Lflw;->c:Lowb;

    .line 87
    .line 88
    if-eqz v0, :cond_1

    .line 89
    .line 90
    invoke-virtual {p1}, Landroid/graphics/Rect;->width()I

    .line 91
    .line 92
    .line 93
    move-result v1

    .line 94
    int-to-float v1, v1

    .line 95
    invoke-virtual {p1}, Landroid/graphics/Rect;->height()I

    .line 96
    .line 97
    .line 98
    move-result v2

    .line 99
    int-to-float v2, v2

    .line 100
    invoke-virtual {v0, v1, v2}, Lowb;->e(FF)V

    .line 101
    .line 102
    .line 103
    :cond_1
    iget-object v0, p0, Lflw;->d:Lowb;

    .line 104
    .line 105
    if-eqz v0, :cond_2

    .line 106
    .line 107
    invoke-virtual {p1}, Landroid/graphics/Rect;->width()I

    .line 108
    .line 109
    .line 110
    move-result v1

    .line 111
    int-to-float v1, v1

    .line 112
    invoke-virtual {p1}, Landroid/graphics/Rect;->height()I

    .line 113
    .line 114
    .line 115
    move-result v2

    .line 116
    int-to-float v2, v2

    .line 117
    invoke-virtual {v0, v1, v2}, Lowb;->e(FF)V

    .line 118
    .line 119
    .line 120
    :cond_2
    iget-object p0, p0, Lflw;->f:Lfmb;

    .line 121
    .line 122
    invoke-virtual {p1}, Landroid/graphics/Rect;->width()I

    .line 123
    .line 124
    .line 125
    move-result v0

    .line 126
    int-to-float v0, v0

    .line 127
    invoke-virtual {p1}, Landroid/graphics/Rect;->height()I

    .line 128
    .line 129
    .line 130
    move-result p1

    .line 131
    int-to-float p1, p1

    .line 132
    invoke-static {p0, v3, v0, p1}, Lan$$ExternalSyntheticApiModelOutline0;->m(Lfmb;Ljava/lang/String;FF)V

    .line 133
    .line 134
    .line 135
    return-void
.end method

.method public final setAlpha(I)V
    .locals 0

    .line 1
    return-void
.end method

.method public final setColorFilter(Landroid/graphics/ColorFilter;)V
    .locals 0

    .line 1
    return-void
.end method
