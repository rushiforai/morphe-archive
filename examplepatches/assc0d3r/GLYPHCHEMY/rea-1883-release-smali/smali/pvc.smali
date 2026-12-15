.class public final Lpvc;
.super Lpux;
.source "PG"

# interfaces
.implements Lomj;
.implements Lpsw;


# virtual methods
.method public final bridge synthetic I(Z)Lpta;
    .locals 9

    .line 1
    iget-object p1, p0, Lpvc;->h:Landroid/view/View;

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    if-eqz p1, :cond_1

    .line 5
    .line 6
    iget-object p1, p0, Lpvc;->x:Lptl;

    .line 7
    .line 8
    if-eqz p1, :cond_1

    .line 9
    .line 10
    new-instance p1, Landroid/graphics/Rect;

    .line 11
    .line 12
    invoke-direct {p1}, Landroid/graphics/Rect;-><init>()V

    .line 13
    .line 14
    .line 15
    iget-object v0, p0, Lpvc;->h:Landroid/view/View;

    .line 16
    .line 17
    iget-object v1, p0, Lpvc;->x:Lptl;

    .line 18
    .line 19
    invoke-virtual {p0}, Lpvc;->k()Lpsu;

    .line 20
    .line 21
    .line 22
    move-result-object v2

    .line 23
    iget-object v3, p0, Lpvc;->e:Landroid/graphics/Rect;

    .line 24
    .line 25
    invoke-interface {v2, v3}, Lpsu;->a(Landroid/graphics/Rect;)Landroid/graphics/Rect;

    .line 26
    .line 27
    .line 28
    move-result-object v2

    .line 29
    invoke-virtual {p1, v2}, Landroid/graphics/Rect;->set(Landroid/graphics/Rect;)V

    .line 30
    .line 31
    .line 32
    iget v2, p1, Landroid/graphics/Rect;->left:I

    .line 33
    .line 34
    invoke-virtual {v1}, Lptl;->p()I

    .line 35
    .line 36
    .line 37
    move-result v3

    .line 38
    add-int/2addr v2, v3

    .line 39
    iput v2, p1, Landroid/graphics/Rect;->left:I

    .line 40
    .line 41
    iget v2, p1, Landroid/graphics/Rect;->right:I

    .line 42
    .line 43
    invoke-virtual {v1}, Lptl;->q()I

    .line 44
    .line 45
    .line 46
    move-result v3

    .line 47
    sub-int/2addr v2, v3

    .line 48
    iput v2, p1, Landroid/graphics/Rect;->right:I

    .line 49
    .line 50
    iget v2, p1, Landroid/graphics/Rect;->bottom:I

    .line 51
    .line 52
    invoke-virtual {v1}, Lptl;->j()I

    .line 53
    .line 54
    .line 55
    move-result v1

    .line 56
    sub-int/2addr v2, v1

    .line 57
    iput v2, p1, Landroid/graphics/Rect;->bottom:I

    .line 58
    .line 59
    iget v1, p1, Landroid/graphics/Rect;->bottom:I

    .line 60
    .line 61
    invoke-virtual {p0}, Lpux;->aj()I

    .line 62
    .line 63
    .line 64
    move-result v2

    .line 65
    sub-int/2addr v1, v2

    .line 66
    iput v1, p1, Landroid/graphics/Rect;->bottom:I

    .line 67
    .line 68
    iget-object v1, p0, Lpvc;->l:Lptv;

    .line 69
    .line 70
    invoke-virtual {v1}, Lptv;->K()Lpnt;

    .line 71
    .line 72
    .line 73
    move-result-object v2

    .line 74
    sget-object v3, Lqgi;->a:Lqgi;

    .line 75
    .line 76
    sget-object v4, Lqgi;->b:Lqgi;

    .line 77
    .line 78
    invoke-static {v3, v4}, Lwyx;->r(Ljava/lang/Object;Ljava/lang/Object;)Lwyx;

    .line 79
    .line 80
    .line 81
    move-result-object v3

    .line 82
    const/4 v4, 0x0

    .line 83
    invoke-interface {v2, v3, v4}, Lpnt;->c(Ljava/lang/Iterable;Z)I

    .line 84
    .line 85
    .line 86
    move-result v2

    .line 87
    int-to-float v2, v2

    .line 88
    const/high16 v3, 0x3f400000    # 0.75f

    .line 89
    .line 90
    mul-float/2addr v3, v2

    .line 91
    invoke-static {v3}, Ljava/lang/Math;->round(F)I

    .line 92
    .line 93
    .line 94
    move-result v3

    .line 95
    const/high16 v5, 0x3fc00000    # 1.5f

    .line 96
    .line 97
    mul-float/2addr v2, v5

    .line 98
    invoke-static {v2}, Ljava/lang/Math;->round(F)I

    .line 99
    .line 100
    .line 101
    move-result v2

    .line 102
    invoke-virtual {p1}, Landroid/graphics/Rect;->height()I

    .line 103
    .line 104
    .line 105
    move-result v5

    .line 106
    invoke-static {v2, v5}, Ljava/lang/Math;->min(II)I

    .line 107
    .line 108
    .line 109
    move-result v2

    .line 110
    iget v5, p1, Landroid/graphics/Rect;->top:I

    .line 111
    .line 112
    iget v6, p1, Landroid/graphics/Rect;->bottom:I

    .line 113
    .line 114
    sub-int/2addr v6, v2

    .line 115
    invoke-static {v5, v6}, Ljava/lang/Math;->max(II)I

    .line 116
    .line 117
    .line 118
    move-result v5

    .line 119
    iput v5, p1, Landroid/graphics/Rect;->top:I

    .line 120
    .line 121
    iget v5, p1, Landroid/graphics/Rect;->top:I

    .line 122
    .line 123
    iget v6, p1, Landroid/graphics/Rect;->bottom:I

    .line 124
    .line 125
    invoke-virtual {v0}, Landroid/view/View;->getHeight()I

    .line 126
    .line 127
    .line 128
    move-result v7

    .line 129
    sub-int/2addr v6, v7

    .line 130
    invoke-virtual {p0}, Lpux;->aj()I

    .line 131
    .line 132
    .line 133
    move-result v7

    .line 134
    add-int/2addr v6, v7

    .line 135
    invoke-static {v5, v6}, Ljava/lang/Math;->min(II)I

    .line 136
    .line 137
    .line 138
    move-result v5

    .line 139
    iput v5, p1, Landroid/graphics/Rect;->top:I

    .line 140
    .line 141
    new-instance v5, Lpsz;

    .line 142
    .line 143
    invoke-direct {v5}, Lpsz;-><init>()V

    .line 144
    .line 145
    .line 146
    const/4 v6, 0x1

    .line 147
    iput-boolean v6, v5, Lpsz;->a:Z

    .line 148
    .line 149
    invoke-virtual {v1}, Lptv;->I()Landroid/content/Context;

    .line 150
    .line 151
    .line 152
    move-result-object v7

    .line 153
    iput-object v7, v5, Lpsz;->p:Landroid/content/Context;

    .line 154
    .line 155
    iput-object p0, v5, Lpsz;->r:Lptd;

    .line 156
    .line 157
    iget-object v7, p0, Lpvc;->a:Lqhw;

    .line 158
    .line 159
    iput-object v7, v5, Lpsz;->q:Lqhw;

    .line 160
    .line 161
    iput-object v0, v5, Lpsz;->m:Landroid/view/View;

    .line 162
    .line 163
    iget-object v0, p0, Lpvc;->x:Lptl;

    .line 164
    .line 165
    if-nez v0, :cond_0

    .line 166
    .line 167
    invoke-static {}, Lpvr;->p()V

    .line 168
    .line 169
    .line 170
    invoke-static {}, Lpsx;->a()Laavh;

    .line 171
    .line 172
    .line 173
    move-result-object p0

    .line 174
    goto :goto_0

    .line 175
    :cond_0
    invoke-static {}, Lpsx;->a()Laavh;

    .line 176
    .line 177
    .line 178
    move-result-object v0

    .line 179
    new-instance v7, Lpui;

    .line 180
    .line 181
    const/16 v8, 0x10

    .line 182
    .line 183
    invoke-direct {v7, p0, v8}, Lpui;-><init>(Ljava/lang/Object;I)V

    .line 184
    .line 185
    .line 186
    iput-object v7, v0, Laavh;->c:Ljava/lang/Object;

    .line 187
    .line 188
    new-instance v7, Lpui;

    .line 189
    .line 190
    const/16 v8, 0x11

    .line 191
    .line 192
    invoke-direct {v7, p0, v8}, Lpui;-><init>(Ljava/lang/Object;I)V

    .line 193
    .line 194
    .line 195
    iput-object v7, v0, Laavh;->a:Ljava/lang/Object;

    .line 196
    .line 197
    new-instance v7, Lpui;

    .line 198
    .line 199
    const/16 v8, 0x12

    .line 200
    .line 201
    invoke-direct {v7, p0, v8}, Lpui;-><init>(Ljava/lang/Object;I)V

    .line 202
    .line 203
    .line 204
    iput-object v7, v0, Laavh;->b:Ljava/lang/Object;

    .line 205
    .line 206
    move-object p0, v0

    .line 207
    :goto_0
    invoke-virtual {p0}, Laavh;->v()Lpsx;

    .line 208
    .line 209
    .line 210
    move-result-object p0

    .line 211
    iput-object p0, v5, Lpsz;->n:Lpsx;

    .line 212
    .line 213
    invoke-virtual {v1}, Lptv;->K()Lpnt;

    .line 214
    .line 215
    .line 216
    move-result-object p0

    .line 217
    iput-object p0, v5, Lpsz;->l:Lpnt;

    .line 218
    .line 219
    iput-object p1, v5, Lpsz;->k:Landroid/graphics/Rect;

    .line 220
    .line 221
    invoke-virtual {v1}, Lptv;->N()Lqxf;

    .line 222
    .line 223
    .line 224
    move-result-object p0

    .line 225
    iput-object p0, v5, Lpsz;->o:Lqxf;

    .line 226
    .line 227
    iput v2, v5, Lpsz;->d:I

    .line 228
    .line 229
    iput v3, v5, Lpsz;->e:I

    .line 230
    .line 231
    invoke-virtual {p1}, Landroid/graphics/Rect;->width()I

    .line 232
    .line 233
    .line 234
    move-result p0

    .line 235
    iput p0, v5, Lpsz;->b:I

    .line 236
    .line 237
    invoke-virtual {v1}, Lptv;->I()Landroid/content/Context;

    .line 238
    .line 239
    .line 240
    move-result-object p0

    .line 241
    const p1, 0x7f04020a

    .line 242
    .line 243
    .line 244
    invoke-static {p0, p1, v4}, Lslw;->g(Landroid/content/Context;II)I

    .line 245
    .line 246
    .line 247
    move-result p0

    .line 248
    iput p0, v5, Lpsz;->c:I

    .line 249
    .line 250
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 251
    .line 252
    .line 253
    new-instance p0, Lpui;

    .line 254
    .line 255
    const/16 p1, 0xf

    .line 256
    .line 257
    invoke-direct {p0, v1, p1}, Lpui;-><init>(Ljava/lang/Object;I)V

    .line 258
    .line 259
    .line 260
    iput-object p0, v5, Lpsz;->s:Lwsj;

    .line 261
    .line 262
    iput-boolean v6, v5, Lpsz;->t:Z

    .line 263
    .line 264
    new-instance v0, Lpva;

    .line 265
    .line 266
    invoke-direct {v0, v5}, Lpva;-><init>(Lpsz;)V

    .line 267
    .line 268
    .line 269
    :cond_1
    return-object v0
.end method

.method public final J(Landroid/content/Context;Landroid/graphics/Rect;)Lptk;
    .locals 5

    .line 1
    iget-object v0, p0, Lpvc;->b:Landroid/content/Context;

    .line 2
    .line 3
    invoke-static {p2, v0}, Lpvr;->j(Landroid/graphics/Rect;Landroid/content/Context;)Landroid/graphics/Rect;

    .line 4
    .line 5
    .line 6
    move-result-object p2

    .line 7
    invoke-virtual {p2}, Landroid/graphics/Rect;->width()I

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    const v1, 0x7f0402c5

    .line 12
    .line 13
    .line 14
    const/4 v2, 0x0

    .line 15
    invoke-static {p1, v1, v2}, Lslw;->g(Landroid/content/Context;II)I

    .line 16
    .line 17
    .line 18
    move-result v1

    .line 19
    invoke-static {p1}, Lpnw;->d(Landroid/content/Context;)I

    .line 20
    .line 21
    .line 22
    move-result v3

    .line 23
    invoke-static {p1}, Lpnw;->f(Landroid/content/Context;)I

    .line 24
    .line 25
    .line 26
    move-result p1

    .line 27
    invoke-static {}, Lptk;->a()Lpqw;

    .line 28
    .line 29
    .line 30
    move-result-object v4

    .line 31
    iput-object p2, v4, Lpqw;->a:Landroid/graphics/Rect;

    .line 32
    .line 33
    sub-int/2addr v0, v3

    .line 34
    sub-int/2addr v0, p1

    .line 35
    shl-int/lit8 p2, v1, 0x1

    .line 36
    .line 37
    sub-int p2, v0, p2

    .line 38
    .line 39
    invoke-virtual {v4, p2}, Lpqw;->l(I)V

    .line 40
    .line 41
    .line 42
    invoke-virtual {v4, v0}, Lpqw;->e(I)V

    .line 43
    .line 44
    .line 45
    add-int p2, v1, v3

    .line 46
    .line 47
    invoke-virtual {v4, p2}, Lpqw;->d(I)V

    .line 48
    .line 49
    .line 50
    add-int/2addr v1, p1

    .line 51
    invoke-virtual {v4, v1}, Lpqw;->k(I)V

    .line 52
    .line 53
    .line 54
    iget-object p0, p0, Lpvc;->l:Lptv;

    .line 55
    .line 56
    invoke-virtual {p0}, Lptv;->I()Landroid/content/Context;

    .line 57
    .line 58
    .line 59
    move-result-object p2

    .line 60
    const v0, 0x7f04020a

    .line 61
    .line 62
    .line 63
    invoke-static {p2, v0, v2}, Lslw;->g(Landroid/content/Context;II)I

    .line 64
    .line 65
    .line 66
    move-result p2

    .line 67
    shl-int/lit8 p2, p2, 0x1

    .line 68
    .line 69
    invoke-virtual {v4, p2}, Lpqw;->f(I)V

    .line 70
    .line 71
    .line 72
    invoke-virtual {p0}, Lptv;->I()Landroid/content/Context;

    .line 73
    .line 74
    .line 75
    move-result-object p2

    .line 76
    invoke-static {p2, v0, v2}, Lslw;->g(Landroid/content/Context;II)I

    .line 77
    .line 78
    .line 79
    move-result p2

    .line 80
    shl-int/lit8 p2, p2, 0x1

    .line 81
    .line 82
    invoke-virtual {p0}, Lptv;->I()Landroid/content/Context;

    .line 83
    .line 84
    .line 85
    move-result-object v0

    .line 86
    const v1, 0x7f040209

    .line 87
    .line 88
    .line 89
    invoke-static {v0, v1, v2}, Lslw;->g(Landroid/content/Context;II)I

    .line 90
    .line 91
    .line 92
    move-result v0

    .line 93
    add-int/2addr p2, v0

    .line 94
    invoke-virtual {v4, p2}, Lpqw;->i(I)V

    .line 95
    .line 96
    .line 97
    invoke-virtual {v4, v3}, Lpqw;->g(I)V

    .line 98
    .line 99
    .line 100
    invoke-virtual {v4, p1}, Lpqw;->h(I)V

    .line 101
    .line 102
    .line 103
    invoke-virtual {p0}, Lptv;->I()Landroid/content/Context;

    .line 104
    .line 105
    .line 106
    move-result-object p0

    .line 107
    invoke-static {p0}, Lpvr;->g(Landroid/content/Context;)I

    .line 108
    .line 109
    .line 110
    move-result p0

    .line 111
    invoke-virtual {v4, p0}, Lpqw;->c(I)V

    .line 112
    .line 113
    .line 114
    invoke-virtual {v4}, Lpqw;->a()Lptk;

    .line 115
    .line 116
    .line 117
    move-result-object p0

    .line 118
    return-object p0
.end method

.method public final activate(Lpsq;)V
    .locals 2

    .line 1
    invoke-super {p0, p1}, Lpux;->activate(Lpsq;)V

    .line 2
    .line 3
    .line 4
    const/4 p1, 0x2

    .line 5
    new-array p1, p1, [Lomh;

    .line 6
    .line 7
    const/4 v0, 0x0

    .line 8
    sget-object v1, Lpvn;->f:Lomh;

    .line 9
    .line 10
    aput-object v1, p1, v0

    .line 11
    .line 12
    const/4 v0, 0x1

    .line 13
    sget-object v1, Lpvn;->g:Lomh;

    .line 14
    .line 15
    aput-object v1, p1, v0

    .line 16
    .line 17
    invoke-static {p0, p1}, Lomk;->k(Lomj;[Lomh;)V

    .line 18
    .line 19
    .line 20
    iget-object p0, p0, Lpvc;->f:Lpuc;

    .line 21
    .line 22
    if-eqz p0, :cond_0

    .line 23
    .line 24
    invoke-virtual {p0}, Lpuc;->d()V

    .line 25
    .line 26
    .line 27
    :cond_0
    return-void
.end method

.method public final ai()Lpjh;
    .locals 0

    .line 1
    new-instance p0, Lpjh;

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    return-object p0
.end method

.method public final b()I
    .locals 0

    .line 1
    const p0, 0x7f140d11

    .line 2
    .line 3
    .line 4
    return p0
.end method

.method public final d()I
    .locals 0

    .line 1
    const p0, 0x7f140394

    .line 2
    .line 3
    .line 4
    return p0
.end method

.method public final gI(Ljava/util/Set;)V
    .locals 0

    .line 1
    iget-object p1, p0, Lpvc;->f:Lpuc;

    .line 2
    .line 3
    if-eqz p1, :cond_0

    .line 4
    .line 5
    invoke-virtual {p1}, Lpuc;->l()V

    .line 6
    .line 7
    .line 8
    iget-object p0, p0, Lpvc;->f:Lpuc;

    .line 9
    .line 10
    invoke-virtual {p0}, Lpuc;->d()V

    .line 11
    .line 12
    .line 13
    :cond_0
    return-void
.end method

.method public final i()I
    .locals 0

    .line 1
    const/4 p0, 0x4

    .line 2
    return p0
.end method

.method public final iC(I)V
    .locals 3

    .line 1
    iget-object p0, p0, Lpvc;->x:Lptl;

    .line 2
    .line 3
    if-eqz p0, :cond_1

    .line 4
    .line 5
    invoke-virtual {p0}, Lptl;->o()I

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-ge p1, v0, :cond_0

    .line 10
    .line 11
    const-string v0, "en-US"

    .line 12
    .line 13
    invoke-static {v0}, Ljava/util/Locale;->forLanguageTag(Ljava/lang/String;)Ljava/util/Locale;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 18
    .line 19
    .line 20
    move-result-object p1

    .line 21
    const/4 v1, 0x2

    .line 22
    new-array v1, v1, [Ljava/lang/Object;

    .line 23
    .line 24
    const/4 v2, 0x0

    .line 25
    aput-object p1, v1, v2

    .line 26
    .line 27
    invoke-virtual {p0}, Lptl;->o()I

    .line 28
    .line 29
    .line 30
    move-result p0

    .line 31
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 32
    .line 33
    .line 34
    move-result-object p0

    .line 35
    const/4 p1, 0x1

    .line 36
    aput-object p0, v1, p1

    .line 37
    .line 38
    const-string p0, "Attempting to save input area width %d with min %d!"

    .line 39
    .line 40
    invoke-static {v0, p0, v1}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 41
    .line 42
    .line 43
    move-result-object p0

    .line 44
    invoke-static {p0}, Lptl;->y(Ljava/lang/String;)V

    .line 45
    .line 46
    .line 47
    goto :goto_0

    .line 48
    :cond_0
    iget-object v0, p0, Lptl;->h:Laawz;

    .line 49
    .line 50
    invoke-virtual {p0}, Lptl;->f()I

    .line 51
    .line 52
    .line 53
    move-result p0

    .line 54
    int-to-float p0, p0

    .line 55
    invoke-virtual {v0}, Laawz;->O()V

    .line 56
    .line 57
    .line 58
    iget-object v0, v0, Laawz;->b:Laaxe;

    .line 59
    .line 60
    check-cast v0, Lpvh;

    .line 61
    .line 62
    sget-object v1, Lpvh;->a:Lpvh;

    .line 63
    .line 64
    iget v1, v0, Lpvh;->b:I

    .line 65
    .line 66
    or-int/lit8 v1, v1, 0x20

    .line 67
    .line 68
    iput v1, v0, Lpvh;->b:I

    .line 69
    .line 70
    int-to-float p1, p1

    .line 71
    div-float/2addr p1, p0

    .line 72
    iput p1, v0, Lpvh;->h:F

    .line 73
    .line 74
    :cond_1
    :goto_0
    return-void
.end method

.method public final iL(Lpmq;)V
    .locals 0

    .line 1
    invoke-super {p0, p1}, Lpux;->iL(Lpmq;)V

    .line 2
    .line 3
    .line 4
    iget-object p1, p0, Lpvc;->x:Lptl;

    .line 5
    .line 6
    if-eqz p1, :cond_0

    .line 7
    .line 8
    iget-object p0, p0, Lpvc;->f:Lpuc;

    .line 9
    .line 10
    if-eqz p0, :cond_0

    .line 11
    .line 12
    invoke-virtual {p0}, Lpuc;->l()V

    .line 13
    .line 14
    .line 15
    :cond_0
    return-void
.end method

.method public final iv()Lpvs;
    .locals 2

    .line 1
    iget-object v0, p0, Lpvc;->x:Lptl;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object v0, p0, Lpvc;->l:Lptv;

    .line 6
    .line 7
    invoke-virtual {v0}, Lptv;->I()Landroid/content/Context;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    iget-object p0, p0, Lpvc;->x:Lptl;

    .line 12
    .line 13
    invoke-virtual {p0}, Lptl;->g()I

    .line 14
    .line 15
    .line 16
    move-result p0

    .line 17
    const/4 v1, 0x4

    .line 18
    invoke-static {v0, v1, p0}, Lpvr;->m(Landroid/content/Context;II)Lpvs;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    goto :goto_0

    .line 23
    :cond_0
    sget-object p0, Lpvs;->a:Lpvs;

    .line 24
    .line 25
    :goto_0
    return-object p0
.end method

.method public final j()I
    .locals 0

    .line 1
    const p0, 0x7f140d8d

    .line 2
    .line 3
    .line 4
    return p0
.end method

.method public final k()Lpsu;
    .locals 1

    .line 1
    iget-object p0, p0, Lpvc;->l:Lptv;

    .line 2
    .line 3
    new-instance v0, Lpra;

    .line 4
    .line 5
    invoke-virtual {p0}, Lptv;->K()Lpnt;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    invoke-direct {v0, p0}, Lpra;-><init>(Lpnt;)V

    .line 10
    .line 11
    .line 12
    return-object v0
.end method

.method public final l()Lpte;
    .locals 3

    .line 1
    iget-object v0, p0, Lpvc;->x:Lptl;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    invoke-static {}, Lpvr;->p()V

    .line 6
    .line 7
    .line 8
    invoke-static {}, Lptf;->a()Lpte;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    goto :goto_0

    .line 13
    :cond_0
    invoke-super {p0}, Lpux;->l()Lpte;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    new-instance v1, Lpui;

    .line 18
    .line 19
    const/16 v2, 0x13

    .line 20
    .line 21
    invoke-direct {v1, p0, v2}, Lpui;-><init>(Ljava/lang/Object;I)V

    .line 22
    .line 23
    .line 24
    iput-object v1, v0, Lpte;->p:Lwsj;

    .line 25
    .line 26
    new-instance v1, Lpui;

    .line 27
    .line 28
    const/16 v2, 0x14

    .line 29
    .line 30
    invoke-direct {v1, p0, v2}, Lpui;-><init>(Ljava/lang/Object;I)V

    .line 31
    .line 32
    .line 33
    iput-object v1, v0, Lpte;->i:Lwsj;

    .line 34
    .line 35
    new-instance v1, Lpvb;

    .line 36
    .line 37
    const/4 v2, 0x1

    .line 38
    invoke-direct {v1, p0, v2}, Lpvb;-><init>(Ljava/lang/Object;I)V

    .line 39
    .line 40
    .line 41
    iput-object v1, v0, Lpte;->g:Lwsj;

    .line 42
    .line 43
    new-instance v1, Lpvb;

    .line 44
    .line 45
    const/4 v2, 0x0

    .line 46
    invoke-direct {v1, p0, v2}, Lpvb;-><init>(Ljava/lang/Object;I)V

    .line 47
    .line 48
    .line 49
    iput-object v1, v0, Lpte;->m:Lwsj;

    .line 50
    .line 51
    new-instance v1, Lpvb;

    .line 52
    .line 53
    const/4 v2, 0x2

    .line 54
    invoke-direct {v1, p0, v2}, Lpvb;-><init>(Ljava/lang/Object;I)V

    .line 55
    .line 56
    .line 57
    iput-object v1, v0, Lpte;->n:Lwsj;

    .line 58
    .line 59
    new-instance v1, Lpvb;

    .line 60
    .line 61
    const/4 v2, 0x3

    .line 62
    invoke-direct {v1, p0, v2}, Lpvb;-><init>(Ljava/lang/Object;I)V

    .line 63
    .line 64
    .line 65
    iput-object v1, v0, Lpte;->o:Lwsj;

    .line 66
    .line 67
    move-object p0, v0

    .line 68
    :goto_0
    return-object p0
.end method

.method public final u()V
    .locals 0

    .line 1
    invoke-super {p0}, Lpux;->u()V

    .line 2
    .line 3
    .line 4
    invoke-static {p0}, Lomk;->l(Lomj;)V

    .line 5
    .line 6
    .line 7
    return-void
.end method
