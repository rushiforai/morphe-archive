.class public final Lpuj;
.super Lpux;
.source "PG"

# interfaces
.implements Lomj;
.implements Lpsw;


# virtual methods
.method public final bridge synthetic I(Z)Lpta;
    .locals 10

    .line 1
    iget-object p1, p0, Lpuj;->h:Landroid/view/View;

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    if-eqz p1, :cond_1

    .line 5
    .line 6
    iget-object v1, p0, Lpuj;->x:Lptl;

    .line 7
    .line 8
    if-eqz v1, :cond_1

    .line 9
    .line 10
    new-instance v0, Landroid/graphics/Rect;

    .line 11
    .line 12
    invoke-direct {v0}, Landroid/graphics/Rect;-><init>()V

    .line 13
    .line 14
    .line 15
    invoke-virtual {p0}, Lpuj;->k()Lpsu;

    .line 16
    .line 17
    .line 18
    move-result-object v2

    .line 19
    iget-object v3, p0, Lpuj;->e:Landroid/graphics/Rect;

    .line 20
    .line 21
    invoke-interface {v2, v3}, Lpsu;->a(Landroid/graphics/Rect;)Landroid/graphics/Rect;

    .line 22
    .line 23
    .line 24
    move-result-object v2

    .line 25
    invoke-virtual {v0, v2}, Landroid/graphics/Rect;->set(Landroid/graphics/Rect;)V

    .line 26
    .line 27
    .line 28
    iget v2, v0, Landroid/graphics/Rect;->left:I

    .line 29
    .line 30
    invoke-virtual {v1}, Lptl;->p()I

    .line 31
    .line 32
    .line 33
    move-result v3

    .line 34
    add-int/2addr v2, v3

    .line 35
    iput v2, v0, Landroid/graphics/Rect;->left:I

    .line 36
    .line 37
    iget v2, v0, Landroid/graphics/Rect;->right:I

    .line 38
    .line 39
    invoke-virtual {v1}, Lptl;->q()I

    .line 40
    .line 41
    .line 42
    move-result v3

    .line 43
    sub-int/2addr v2, v3

    .line 44
    iput v2, v0, Landroid/graphics/Rect;->right:I

    .line 45
    .line 46
    iget v2, v0, Landroid/graphics/Rect;->bottom:I

    .line 47
    .line 48
    invoke-virtual {v1}, Lptl;->j()I

    .line 49
    .line 50
    .line 51
    move-result v1

    .line 52
    sub-int/2addr v2, v1

    .line 53
    iput v2, v0, Landroid/graphics/Rect;->bottom:I

    .line 54
    .line 55
    iget v1, v0, Landroid/graphics/Rect;->bottom:I

    .line 56
    .line 57
    invoke-virtual {p0}, Lpux;->aj()I

    .line 58
    .line 59
    .line 60
    move-result v2

    .line 61
    sub-int/2addr v1, v2

    .line 62
    iput v1, v0, Landroid/graphics/Rect;->bottom:I

    .line 63
    .line 64
    iget-object v1, p0, Lpuj;->l:Lptv;

    .line 65
    .line 66
    invoke-virtual {v1}, Lptv;->K()Lpnt;

    .line 67
    .line 68
    .line 69
    move-result-object v2

    .line 70
    sget-object v3, Lqgi;->a:Lqgi;

    .line 71
    .line 72
    sget-object v4, Lqgi;->b:Lqgi;

    .line 73
    .line 74
    invoke-static {v3, v4}, Lwyx;->r(Ljava/lang/Object;Ljava/lang/Object;)Lwyx;

    .line 75
    .line 76
    .line 77
    move-result-object v3

    .line 78
    const/4 v4, 0x0

    .line 79
    invoke-interface {v2, v3, v4}, Lpnt;->c(Ljava/lang/Iterable;Z)I

    .line 80
    .line 81
    .line 82
    move-result v2

    .line 83
    int-to-float v2, v2

    .line 84
    const/high16 v3, 0x3f400000    # 0.75f

    .line 85
    .line 86
    mul-float/2addr v3, v2

    .line 87
    invoke-static {v3}, Ljava/lang/Math;->round(F)I

    .line 88
    .line 89
    .line 90
    move-result v3

    .line 91
    const/high16 v5, 0x3fc00000    # 1.5f

    .line 92
    .line 93
    mul-float/2addr v2, v5

    .line 94
    invoke-static {v2}, Ljava/lang/Math;->round(F)I

    .line 95
    .line 96
    .line 97
    move-result v2

    .line 98
    invoke-virtual {v0}, Landroid/graphics/Rect;->height()I

    .line 99
    .line 100
    .line 101
    move-result v5

    .line 102
    invoke-static {v2, v5}, Ljava/lang/Math;->min(II)I

    .line 103
    .line 104
    .line 105
    move-result v2

    .line 106
    invoke-virtual {v1}, Lptv;->I()Landroid/content/Context;

    .line 107
    .line 108
    .line 109
    move-result-object v5

    .line 110
    const v6, 0x7f040208

    .line 111
    .line 112
    .line 113
    invoke-static {v5, v6, v4}, Lslw;->g(Landroid/content/Context;II)I

    .line 114
    .line 115
    .line 116
    move-result v5

    .line 117
    invoke-virtual {v0}, Landroid/graphics/Rect;->width()I

    .line 118
    .line 119
    .line 120
    move-result v6

    .line 121
    invoke-static {v5, v6}, Ljava/lang/Math;->min(II)I

    .line 122
    .line 123
    .line 124
    move-result v5

    .line 125
    iget v6, v0, Landroid/graphics/Rect;->top:I

    .line 126
    .line 127
    iget v7, v0, Landroid/graphics/Rect;->bottom:I

    .line 128
    .line 129
    sub-int/2addr v7, v2

    .line 130
    invoke-static {v6, v7}, Ljava/lang/Math;->max(II)I

    .line 131
    .line 132
    .line 133
    move-result v6

    .line 134
    iput v6, v0, Landroid/graphics/Rect;->top:I

    .line 135
    .line 136
    iget v6, v0, Landroid/graphics/Rect;->top:I

    .line 137
    .line 138
    iget v7, v0, Landroid/graphics/Rect;->bottom:I

    .line 139
    .line 140
    invoke-virtual {p1}, Landroid/view/View;->getHeight()I

    .line 141
    .line 142
    .line 143
    move-result v8

    .line 144
    sub-int/2addr v7, v8

    .line 145
    invoke-virtual {p0}, Lpux;->aj()I

    .line 146
    .line 147
    .line 148
    move-result v8

    .line 149
    add-int/2addr v7, v8

    .line 150
    invoke-static {v6, v7}, Ljava/lang/Math;->min(II)I

    .line 151
    .line 152
    .line 153
    move-result v6

    .line 154
    iput v6, v0, Landroid/graphics/Rect;->top:I

    .line 155
    .line 156
    new-instance v6, Lpsz;

    .line 157
    .line 158
    invoke-direct {v6}, Lpsz;-><init>()V

    .line 159
    .line 160
    .line 161
    const/4 v7, 0x1

    .line 162
    iput-boolean v7, v6, Lpsz;->a:Z

    .line 163
    .line 164
    iget-object v8, p0, Lpuj;->a:Lqhw;

    .line 165
    .line 166
    iput-object v8, v6, Lpsz;->q:Lqhw;

    .line 167
    .line 168
    invoke-virtual {v1}, Lptv;->I()Landroid/content/Context;

    .line 169
    .line 170
    .line 171
    move-result-object v8

    .line 172
    iput-object v8, v6, Lpsz;->p:Landroid/content/Context;

    .line 173
    .line 174
    iput-object p0, v6, Lpsz;->r:Lptd;

    .line 175
    .line 176
    iput-object p1, v6, Lpsz;->m:Landroid/view/View;

    .line 177
    .line 178
    iget-object p1, p0, Lpuj;->x:Lptl;

    .line 179
    .line 180
    if-nez p1, :cond_0

    .line 181
    .line 182
    invoke-static {}, Lpvr;->p()V

    .line 183
    .line 184
    .line 185
    invoke-static {}, Lpsx;->a()Laavh;

    .line 186
    .line 187
    .line 188
    move-result-object p0

    .line 189
    goto :goto_0

    .line 190
    :cond_0
    invoke-static {}, Lpsx;->a()Laavh;

    .line 191
    .line 192
    .line 193
    move-result-object p1

    .line 194
    new-instance v8, Lpsa;

    .line 195
    .line 196
    const/16 v9, 0x14

    .line 197
    .line 198
    invoke-direct {v8, p0, v9}, Lpsa;-><init>(Ljava/lang/Object;I)V

    .line 199
    .line 200
    .line 201
    iput-object v8, p1, Laavh;->a:Ljava/lang/Object;

    .line 202
    .line 203
    new-instance v8, Lpui;

    .line 204
    .line 205
    invoke-direct {v8, p0, v7}, Lpui;-><init>(Ljava/lang/Object;I)V

    .line 206
    .line 207
    .line 208
    iput-object v8, p1, Laavh;->b:Ljava/lang/Object;

    .line 209
    .line 210
    move-object p0, p1

    .line 211
    :goto_0
    invoke-virtual {p0}, Laavh;->v()Lpsx;

    .line 212
    .line 213
    .line 214
    move-result-object p0

    .line 215
    iput-object p0, v6, Lpsz;->n:Lpsx;

    .line 216
    .line 217
    invoke-virtual {v1}, Lptv;->K()Lpnt;

    .line 218
    .line 219
    .line 220
    move-result-object p0

    .line 221
    iput-object p0, v6, Lpsz;->l:Lpnt;

    .line 222
    .line 223
    iput-object v0, v6, Lpsz;->k:Landroid/graphics/Rect;

    .line 224
    .line 225
    invoke-virtual {v1}, Lptv;->N()Lqxf;

    .line 226
    .line 227
    .line 228
    move-result-object p0

    .line 229
    iput-object p0, v6, Lpsz;->o:Lqxf;

    .line 230
    .line 231
    iput v2, v6, Lpsz;->d:I

    .line 232
    .line 233
    iput v3, v6, Lpsz;->e:I

    .line 234
    .line 235
    invoke-virtual {v0}, Landroid/graphics/Rect;->width()I

    .line 236
    .line 237
    .line 238
    move-result p0

    .line 239
    iput p0, v6, Lpsz;->b:I

    .line 240
    .line 241
    iput v5, v6, Lpsz;->c:I

    .line 242
    .line 243
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 244
    .line 245
    .line 246
    new-instance p0, Lpui;

    .line 247
    .line 248
    invoke-direct {p0, v1, v4}, Lpui;-><init>(Ljava/lang/Object;I)V

    .line 249
    .line 250
    .line 251
    iput-object p0, v6, Lpsz;->s:Lwsj;

    .line 252
    .line 253
    iput-boolean v7, v6, Lpsz;->t:Z

    .line 254
    .line 255
    new-instance v0, Lpuh;

    .line 256
    .line 257
    invoke-direct {v0, v6}, Lpta;-><init>(Lpsz;)V

    .line 258
    .line 259
    .line 260
    :cond_1
    return-object v0
.end method

.method public final J(Landroid/content/Context;Landroid/graphics/Rect;)Lptk;
    .locals 6

    .line 1
    iget-object p0, p0, Lpuj;->b:Landroid/content/Context;

    .line 2
    .line 3
    invoke-static {p2, p0}, Lpvr;->j(Landroid/graphics/Rect;Landroid/content/Context;)Landroid/graphics/Rect;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    invoke-virtual {p0}, Landroid/graphics/Rect;->width()I

    .line 8
    .line 9
    .line 10
    move-result p2

    .line 11
    sget v0, Lslw;->a:I

    .line 12
    .line 13
    invoke-virtual {p1}, Landroid/content/Context;->getTheme()Landroid/content/res/Resources$Theme;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    invoke-virtual {p1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 18
    .line 19
    .line 20
    move-result-object v1

    .line 21
    invoke-virtual {v1}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    .line 22
    .line 23
    .line 24
    move-result-object v1

    .line 25
    const v2, 0x7f040257

    .line 26
    .line 27
    .line 28
    const/4 v3, 0x0

    .line 29
    invoke-static {v0, v1, v2, v3}, Lslw;->h(Landroid/content/res/Resources$Theme;Landroid/util/DisplayMetrics;II)I

    .line 30
    .line 31
    .line 32
    move-result v0

    .line 33
    invoke-static {}, Lpnw;->i()Lomh;

    .line 34
    .line 35
    .line 36
    move-result-object v1

    .line 37
    invoke-static {v1, p1, v3}, Lpnw;->b(Lomh;Landroid/content/Context;I)I

    .line 38
    .line 39
    .line 40
    move-result v1

    .line 41
    invoke-static {p1}, Lpnw;->c(Landroid/content/Context;)I

    .line 42
    .line 43
    .line 44
    move-result v2

    .line 45
    invoke-static {v1, v2}, Ljava/lang/Math;->max(II)I

    .line 46
    .line 47
    .line 48
    move-result v1

    .line 49
    invoke-static {}, Lpnw;->j()Lomh;

    .line 50
    .line 51
    .line 52
    move-result-object v2

    .line 53
    invoke-static {v2, p1, v3}, Lpnw;->b(Lomh;Landroid/content/Context;I)I

    .line 54
    .line 55
    .line 56
    move-result v2

    .line 57
    invoke-static {p1}, Lpnw;->e(Landroid/content/Context;)I

    .line 58
    .line 59
    .line 60
    move-result v4

    .line 61
    invoke-static {v2, v4}, Ljava/lang/Math;->max(II)I

    .line 62
    .line 63
    .line 64
    move-result v2

    .line 65
    sub-int/2addr p2, v1

    .line 66
    sub-int/2addr p2, v2

    .line 67
    invoke-static {}, Lptk;->a()Lpqw;

    .line 68
    .line 69
    .line 70
    move-result-object v4

    .line 71
    iput-object p0, v4, Lpqw;->a:Landroid/graphics/Rect;

    .line 72
    .line 73
    invoke-virtual {v4, p2}, Lpqw;->e(I)V

    .line 74
    .line 75
    .line 76
    shl-int/lit8 p0, v0, 0x1

    .line 77
    .line 78
    sub-int p0, p2, p0

    .line 79
    .line 80
    invoke-virtual {v4, p0}, Lpqw;->l(I)V

    .line 81
    .line 82
    .line 83
    invoke-virtual {p1}, Landroid/content/Context;->getTheme()Landroid/content/res/Resources$Theme;

    .line 84
    .line 85
    .line 86
    move-result-object p0

    .line 87
    invoke-virtual {p1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 88
    .line 89
    .line 90
    move-result-object p1

    .line 91
    invoke-virtual {p1}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    .line 92
    .line 93
    .line 94
    move-result-object p1

    .line 95
    const v5, 0x7f040208

    .line 96
    .line 97
    .line 98
    invoke-static {p0, p1, v5, v3}, Lslw;->h(Landroid/content/res/Resources$Theme;Landroid/util/DisplayMetrics;II)I

    .line 99
    .line 100
    .line 101
    move-result p0

    .line 102
    invoke-static {p2, p0}, Ljava/lang/Math;->min(II)I

    .line 103
    .line 104
    .line 105
    move-result p0

    .line 106
    invoke-virtual {v4, p0}, Lpqw;->i(I)V

    .line 107
    .line 108
    .line 109
    add-int p0, v0, v1

    .line 110
    .line 111
    invoke-virtual {v4, p0}, Lpqw;->d(I)V

    .line 112
    .line 113
    .line 114
    add-int/2addr v0, v2

    .line 115
    invoke-virtual {v4, v0}, Lpqw;->k(I)V

    .line 116
    .line 117
    .line 118
    invoke-virtual {v4, v1}, Lpqw;->g(I)V

    .line 119
    .line 120
    .line 121
    invoke-virtual {v4, v2}, Lpqw;->h(I)V

    .line 122
    .line 123
    .line 124
    invoke-virtual {v4}, Lpqw;->a()Lptk;

    .line 125
    .line 126
    .line 127
    move-result-object p0

    .line 128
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
    sget-object v0, Lomk;->a:Lomh;

    .line 18
    .line 19
    sget-object v0, Lomq;->a:Lomq;

    .line 20
    .line 21
    invoke-virtual {v0, p0, p1}, Lomq;->o(Lomj;[Lomh;)V

    .line 22
    .line 23
    .line 24
    iget-object p0, p0, Lpuj;->f:Lpuc;

    .line 25
    .line 26
    if-eqz p0, :cond_0

    .line 27
    .line 28
    invoke-virtual {p0}, Lpuc;->d()V

    .line 29
    .line 30
    .line 31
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
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public final d()I
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public final gI(Ljava/util/Set;)V
    .locals 0

    .line 1
    iget-object p1, p0, Lpuj;->f:Lpuc;

    .line 2
    .line 3
    if-eqz p1, :cond_0

    .line 4
    .line 5
    invoke-virtual {p1}, Lpuc;->l()V

    .line 6
    .line 7
    .line 8
    iget-object p0, p0, Lpuj;->f:Lpuc;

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
    const/4 p0, 0x1

    .line 2
    return p0
.end method

.method public final iL(Lpmq;)V
    .locals 0

    .line 1
    invoke-super {p0, p1}, Lpux;->iL(Lpmq;)V

    .line 2
    .line 3
    .line 4
    iget-object p1, p0, Lpuj;->x:Lptl;

    .line 5
    .line 6
    if-eqz p1, :cond_0

    .line 7
    .line 8
    iget-object p0, p0, Lpuj;->f:Lpuc;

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
    iget-object v0, p0, Lpuj;->x:Lptl;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object v0, p0, Lpuj;->l:Lptv;

    .line 6
    .line 7
    invoke-virtual {v0}, Lptv;->I()Landroid/content/Context;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    iget-object p0, p0, Lpuj;->x:Lptl;

    .line 12
    .line 13
    invoke-virtual {p0}, Lptl;->h()I

    .line 14
    .line 15
    .line 16
    move-result p0

    .line 17
    const/4 v1, 0x1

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
    const p0, 0x7f140838

    .line 2
    .line 3
    .line 4
    return p0
.end method

.method public final k()Lpsu;
    .locals 1

    .line 1
    iget-object p0, p0, Lpuj;->l:Lptv;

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
    iget-object v0, p0, Lpuj;->x:Lptl;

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
    new-instance v1, Lkrq;

    .line 18
    .line 19
    const/4 v2, 0x5

    .line 20
    invoke-direct {v1, p0, v2}, Lkrq;-><init>(Ljava/lang/Object;I)V

    .line 21
    .line 22
    .line 23
    iput-object v1, v0, Lpte;->p:Lwsj;

    .line 24
    .line 25
    new-instance v1, Lkrq;

    .line 26
    .line 27
    const/4 v2, 0x6

    .line 28
    invoke-direct {v1, p0, v2}, Lkrq;-><init>(Ljava/lang/Object;I)V

    .line 29
    .line 30
    .line 31
    iput-object v1, v0, Lpte;->i:Lwsj;

    .line 32
    .line 33
    new-instance v1, Lkrq;

    .line 34
    .line 35
    const/4 v2, 0x7

    .line 36
    invoke-direct {v1, p0, v2}, Lkrq;-><init>(Ljava/lang/Object;I)V

    .line 37
    .line 38
    .line 39
    iput-object v1, v0, Lpte;->m:Lwsj;

    .line 40
    .line 41
    new-instance v1, Lkrq;

    .line 42
    .line 43
    const/16 v2, 0x8

    .line 44
    .line 45
    invoke-direct {v1, p0, v2}, Lkrq;-><init>(Ljava/lang/Object;I)V

    .line 46
    .line 47
    .line 48
    iput-object v1, v0, Lpte;->n:Lwsj;

    .line 49
    .line 50
    new-instance v1, Lkrq;

    .line 51
    .line 52
    const/16 v2, 0x9

    .line 53
    .line 54
    invoke-direct {v1, p0, v2}, Lkrq;-><init>(Ljava/lang/Object;I)V

    .line 55
    .line 56
    .line 57
    iput-object v1, v0, Lpte;->o:Lwsj;

    .line 58
    .line 59
    move-object p0, v0

    .line 60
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
