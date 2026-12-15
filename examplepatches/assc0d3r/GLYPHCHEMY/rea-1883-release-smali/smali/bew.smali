.class public final Lbew;
.super Lbfd;
.source "PG"


# instance fields
.field public final a:Lbfh;

.field public aN:I

.field public aO:I

.field public aP:I

.field public aQ:I

.field public aR:[Lbes;

.field public aS:[Lbes;

.field public aT:I

.field public aU:Z

.field public aV:Z

.field public aW:Ljava/lang/ref/WeakReference;

.field public aX:Ljava/lang/ref/WeakReference;

.field public aY:Ljava/lang/ref/WeakReference;

.field public aZ:Ljava/lang/ref/WeakReference;

.field public b:I

.field final ba:Ljava/util/HashSet;

.field public final bb:Lbfe;

.field public bc:Lbiu;

.field public final bd:Lluk;

.field public c:Z

.field public final d:Lbdu;


# direct methods
.method public constructor <init>()V
    .locals 4

    .line 1
    invoke-direct {p0}, Lbfd;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Lluk;

    .line 5
    .line 6
    invoke-direct {v0, p0}, Lluk;-><init>(Lbew;)V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lbew;->bd:Lluk;

    .line 10
    .line 11
    new-instance v0, Lbfh;

    .line 12
    .line 13
    invoke-direct {v0, p0}, Lbfh;-><init>(Lbew;)V

    .line 14
    .line 15
    .line 16
    iput-object v0, p0, Lbew;->a:Lbfh;

    .line 17
    .line 18
    const/4 v0, 0x0

    .line 19
    iput-object v0, p0, Lbew;->bc:Lbiu;

    .line 20
    .line 21
    const/4 v1, 0x0

    .line 22
    iput-boolean v1, p0, Lbew;->c:Z

    .line 23
    .line 24
    new-instance v2, Lbdu;

    .line 25
    .line 26
    invoke-direct {v2}, Lbdu;-><init>()V

    .line 27
    .line 28
    .line 29
    iput-object v2, p0, Lbew;->d:Lbdu;

    .line 30
    .line 31
    iput v1, p0, Lbew;->aP:I

    .line 32
    .line 33
    iput v1, p0, Lbew;->aQ:I

    .line 34
    .line 35
    const/4 v2, 0x4

    .line 36
    new-array v3, v2, [Lbes;

    .line 37
    .line 38
    iput-object v3, p0, Lbew;->aR:[Lbes;

    .line 39
    .line 40
    new-array v2, v2, [Lbes;

    .line 41
    .line 42
    iput-object v2, p0, Lbew;->aS:[Lbes;

    .line 43
    .line 44
    const/16 v2, 0x101

    .line 45
    .line 46
    iput v2, p0, Lbew;->aT:I

    .line 47
    .line 48
    iput-boolean v1, p0, Lbew;->aU:Z

    .line 49
    .line 50
    iput-boolean v1, p0, Lbew;->aV:Z

    .line 51
    .line 52
    iput-object v0, p0, Lbew;->aW:Ljava/lang/ref/WeakReference;

    .line 53
    .line 54
    iput-object v0, p0, Lbew;->aX:Ljava/lang/ref/WeakReference;

    .line 55
    .line 56
    iput-object v0, p0, Lbew;->aY:Ljava/lang/ref/WeakReference;

    .line 57
    .line 58
    iput-object v0, p0, Lbew;->aZ:Ljava/lang/ref/WeakReference;

    .line 59
    .line 60
    new-instance v0, Ljava/util/HashSet;

    .line 61
    .line 62
    invoke-direct {v0}, Ljava/util/HashSet;-><init>()V

    .line 63
    .line 64
    .line 65
    iput-object v0, p0, Lbew;->ba:Ljava/util/HashSet;

    .line 66
    .line 67
    new-instance v0, Lbfe;

    .line 68
    .line 69
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 70
    .line 71
    .line 72
    iput-object v0, p0, Lbew;->bb:Lbfe;

    .line 73
    .line 74
    return-void
.end method

.method public static ab(Lbev;Lbiu;Lbfe;)V
    .locals 7

    .line 1
    if-eqz p1, :cond_12

    .line 2
    .line 3
    iget v0, p0, Lbev;->ap:I

    .line 4
    .line 5
    const/16 v1, 0x8

    .line 6
    .line 7
    const/4 v2, 0x0

    .line 8
    if-eq v0, v1, :cond_11

    .line 9
    .line 10
    instance-of v0, p0, Lbey;

    .line 11
    .line 12
    if-nez v0, :cond_11

    .line 13
    .line 14
    instance-of v0, p0, Lber;

    .line 15
    .line 16
    if-nez v0, :cond_11

    .line 17
    .line 18
    invoke-virtual {p0}, Lbev;->o()Lbeu;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    iput-object v0, p2, Lbfe;->a:Lbeu;

    .line 23
    .line 24
    invoke-virtual {p0}, Lbev;->p()Lbeu;

    .line 25
    .line 26
    .line 27
    move-result-object v0

    .line 28
    iput-object v0, p2, Lbfe;->b:Lbeu;

    .line 29
    .line 30
    invoke-virtual {p0}, Lbev;->k()I

    .line 31
    .line 32
    .line 33
    move-result v0

    .line 34
    iput v0, p2, Lbfe;->c:I

    .line 35
    .line 36
    invoke-virtual {p0}, Lbev;->i()I

    .line 37
    .line 38
    .line 39
    move-result v0

    .line 40
    iput v0, p2, Lbfe;->d:I

    .line 41
    .line 42
    iput-boolean v2, p2, Lbfe;->i:Z

    .line 43
    .line 44
    iput v2, p2, Lbfe;->j:I

    .line 45
    .line 46
    iget-object v0, p2, Lbfe;->a:Lbeu;

    .line 47
    .line 48
    sget-object v1, Lbeu;->c:Lbeu;

    .line 49
    .line 50
    const/4 v3, 0x1

    .line 51
    if-ne v0, v1, :cond_0

    .line 52
    .line 53
    move v0, v3

    .line 54
    goto :goto_0

    .line 55
    :cond_0
    move v0, v2

    .line 56
    :goto_0
    iget-object v4, p2, Lbfe;->b:Lbeu;

    .line 57
    .line 58
    if-ne v4, v1, :cond_1

    .line 59
    .line 60
    move v1, v3

    .line 61
    goto :goto_1

    .line 62
    :cond_1
    move v1, v2

    .line 63
    :goto_1
    const/4 v4, 0x0

    .line 64
    if-eqz v0, :cond_2

    .line 65
    .line 66
    iget v5, p0, Lbev;->ab:F

    .line 67
    .line 68
    cmpl-float v5, v5, v4

    .line 69
    .line 70
    if-lez v5, :cond_2

    .line 71
    .line 72
    move v5, v3

    .line 73
    goto :goto_2

    .line 74
    :cond_2
    move v5, v2

    .line 75
    :goto_2
    if-eqz v1, :cond_3

    .line 76
    .line 77
    iget v6, p0, Lbev;->ab:F

    .line 78
    .line 79
    cmpl-float v4, v6, v4

    .line 80
    .line 81
    if-lez v4, :cond_3

    .line 82
    .line 83
    move v4, v3

    .line 84
    goto :goto_3

    .line 85
    :cond_3
    move v4, v2

    .line 86
    :goto_3
    if-eqz v0, :cond_5

    .line 87
    .line 88
    invoke-virtual {p0, v2}, Lbev;->L(I)Z

    .line 89
    .line 90
    .line 91
    move-result v6

    .line 92
    if-eqz v6, :cond_5

    .line 93
    .line 94
    iget v6, p0, Lbev;->s:I

    .line 95
    .line 96
    if-nez v6, :cond_5

    .line 97
    .line 98
    if-nez v5, :cond_5

    .line 99
    .line 100
    sget-object v0, Lbeu;->b:Lbeu;

    .line 101
    .line 102
    iput-object v0, p2, Lbfe;->a:Lbeu;

    .line 103
    .line 104
    if-eqz v1, :cond_4

    .line 105
    .line 106
    iget v0, p0, Lbev;->t:I

    .line 107
    .line 108
    if-nez v0, :cond_4

    .line 109
    .line 110
    sget-object v0, Lbeu;->a:Lbeu;

    .line 111
    .line 112
    iput-object v0, p2, Lbfe;->a:Lbeu;

    .line 113
    .line 114
    :cond_4
    move v0, v2

    .line 115
    :cond_5
    if-eqz v1, :cond_7

    .line 116
    .line 117
    invoke-virtual {p0, v3}, Lbev;->L(I)Z

    .line 118
    .line 119
    .line 120
    move-result v6

    .line 121
    if-eqz v6, :cond_7

    .line 122
    .line 123
    iget v6, p0, Lbev;->t:I

    .line 124
    .line 125
    if-nez v6, :cond_7

    .line 126
    .line 127
    if-nez v4, :cond_7

    .line 128
    .line 129
    sget-object v1, Lbeu;->b:Lbeu;

    .line 130
    .line 131
    iput-object v1, p2, Lbfe;->b:Lbeu;

    .line 132
    .line 133
    if-eqz v0, :cond_6

    .line 134
    .line 135
    iget v1, p0, Lbev;->s:I

    .line 136
    .line 137
    if-nez v1, :cond_6

    .line 138
    .line 139
    sget-object v1, Lbeu;->a:Lbeu;

    .line 140
    .line 141
    iput-object v1, p2, Lbfe;->b:Lbeu;

    .line 142
    .line 143
    :cond_6
    move v1, v2

    .line 144
    :cond_7
    invoke-virtual {p0}, Lbev;->f()Z

    .line 145
    .line 146
    .line 147
    move-result v6

    .line 148
    if-eqz v6, :cond_8

    .line 149
    .line 150
    sget-object v0, Lbeu;->a:Lbeu;

    .line 151
    .line 152
    iput-object v0, p2, Lbfe;->a:Lbeu;

    .line 153
    .line 154
    move v0, v2

    .line 155
    :cond_8
    invoke-virtual {p0}, Lbev;->g()Z

    .line 156
    .line 157
    .line 158
    move-result v6

    .line 159
    if-eqz v6, :cond_9

    .line 160
    .line 161
    sget-object v1, Lbeu;->a:Lbeu;

    .line 162
    .line 163
    iput-object v1, p2, Lbfe;->b:Lbeu;

    .line 164
    .line 165
    move v1, v2

    .line 166
    :cond_9
    const/4 v6, 0x4

    .line 167
    if-eqz v5, :cond_c

    .line 168
    .line 169
    iget-object v5, p0, Lbev;->u:[I

    .line 170
    .line 171
    aget v5, v5, v2

    .line 172
    .line 173
    if-ne v5, v6, :cond_a

    .line 174
    .line 175
    sget-object v1, Lbeu;->a:Lbeu;

    .line 176
    .line 177
    iput-object v1, p2, Lbfe;->a:Lbeu;

    .line 178
    .line 179
    goto :goto_5

    .line 180
    :cond_a
    if-nez v1, :cond_c

    .line 181
    .line 182
    iget-object v1, p2, Lbfe;->b:Lbeu;

    .line 183
    .line 184
    sget-object v5, Lbeu;->a:Lbeu;

    .line 185
    .line 186
    if-ne v1, v5, :cond_b

    .line 187
    .line 188
    iget v1, p2, Lbfe;->d:I

    .line 189
    .line 190
    goto :goto_4

    .line 191
    :cond_b
    sget-object v1, Lbeu;->b:Lbeu;

    .line 192
    .line 193
    iput-object v1, p2, Lbfe;->a:Lbeu;

    .line 194
    .line 195
    invoke-virtual {p1, p0, p2}, Lbiu;->a(Lbev;Lbfe;)V

    .line 196
    .line 197
    .line 198
    iget v1, p2, Lbfe;->f:I

    .line 199
    .line 200
    :goto_4
    iput-object v5, p2, Lbfe;->a:Lbeu;

    .line 201
    .line 202
    iget v5, p0, Lbev;->ab:F

    .line 203
    .line 204
    int-to-float v1, v1

    .line 205
    mul-float/2addr v5, v1

    .line 206
    float-to-int v1, v5

    .line 207
    iput v1, p2, Lbfe;->c:I

    .line 208
    .line 209
    :cond_c
    :goto_5
    if-eqz v4, :cond_10

    .line 210
    .line 211
    iget-object v1, p0, Lbev;->u:[I

    .line 212
    .line 213
    aget v1, v1, v3

    .line 214
    .line 215
    if-ne v1, v6, :cond_d

    .line 216
    .line 217
    sget-object v0, Lbeu;->a:Lbeu;

    .line 218
    .line 219
    iput-object v0, p2, Lbfe;->b:Lbeu;

    .line 220
    .line 221
    goto :goto_7

    .line 222
    :cond_d
    if-nez v0, :cond_10

    .line 223
    .line 224
    iget-object v0, p2, Lbfe;->a:Lbeu;

    .line 225
    .line 226
    sget-object v1, Lbeu;->a:Lbeu;

    .line 227
    .line 228
    if-ne v0, v1, :cond_e

    .line 229
    .line 230
    iget v0, p2, Lbfe;->c:I

    .line 231
    .line 232
    goto :goto_6

    .line 233
    :cond_e
    sget-object v0, Lbeu;->b:Lbeu;

    .line 234
    .line 235
    iput-object v0, p2, Lbfe;->b:Lbeu;

    .line 236
    .line 237
    invoke-virtual {p1, p0, p2}, Lbiu;->a(Lbev;Lbfe;)V

    .line 238
    .line 239
    .line 240
    iget v0, p2, Lbfe;->e:I

    .line 241
    .line 242
    :goto_6
    iput-object v1, p2, Lbfe;->b:Lbeu;

    .line 243
    .line 244
    iget v1, p0, Lbev;->ac:I

    .line 245
    .line 246
    int-to-float v0, v0

    .line 247
    const/4 v3, -0x1

    .line 248
    if-ne v1, v3, :cond_f

    .line 249
    .line 250
    iget v1, p0, Lbev;->ab:F

    .line 251
    .line 252
    div-float/2addr v0, v1

    .line 253
    float-to-int v0, v0

    .line 254
    iput v0, p2, Lbfe;->d:I

    .line 255
    .line 256
    goto :goto_7

    .line 257
    :cond_f
    iget v1, p0, Lbev;->ab:F

    .line 258
    .line 259
    mul-float/2addr v1, v0

    .line 260
    float-to-int v0, v1

    .line 261
    iput v0, p2, Lbfe;->d:I

    .line 262
    .line 263
    :cond_10
    :goto_7
    invoke-virtual {p1, p0, p2}, Lbiu;->a(Lbev;Lbfe;)V

    .line 264
    .line 265
    .line 266
    iget p1, p2, Lbfe;->e:I

    .line 267
    .line 268
    invoke-virtual {p0, p1}, Lbev;->I(I)V

    .line 269
    .line 270
    .line 271
    iget p1, p2, Lbfe;->f:I

    .line 272
    .line 273
    invoke-virtual {p0, p1}, Lbev;->B(I)V

    .line 274
    .line 275
    .line 276
    iget-boolean p1, p2, Lbfe;->h:Z

    .line 277
    .line 278
    iput-boolean p1, p0, Lbev;->H:Z

    .line 279
    .line 280
    iget p1, p2, Lbfe;->g:I

    .line 281
    .line 282
    invoke-virtual {p0, p1}, Lbev;->y(I)V

    .line 283
    .line 284
    .line 285
    iput v2, p2, Lbfe;->j:I

    .line 286
    .line 287
    iget-boolean p0, p2, Lbfe;->i:Z

    .line 288
    .line 289
    goto :goto_8

    .line 290
    :cond_11
    iput v2, p2, Lbfe;->e:I

    .line 291
    .line 292
    iput v2, p2, Lbfe;->f:I

    .line 293
    .line 294
    :cond_12
    :goto_8
    return-void
.end method

.method private final af(Lbet;Lbdx;)V
    .locals 2

    .line 1
    iget-object p0, p0, Lbew;->d:Lbdu;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Lbdu;->b(Ljava/lang/Object;)Lbdx;

    .line 4
    .line 5
    .line 6
    move-result-object p1

    .line 7
    const/4 v0, 0x0

    .line 8
    const/4 v1, 0x5

    .line 9
    invoke-virtual {p0, p2, p1, v0, v1}, Lbdu;->g(Lbdx;Lbdx;II)V

    .line 10
    .line 11
    .line 12
    return-void
.end method

.method private final ag(Lbet;Lbdx;)V
    .locals 2

    .line 1
    iget-object p0, p0, Lbew;->d:Lbdu;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Lbdu;->b(Ljava/lang/Object;)Lbdx;

    .line 4
    .line 5
    .line 6
    move-result-object p1

    .line 7
    const/4 v0, 0x0

    .line 8
    const/4 v1, 0x5

    .line 9
    invoke-virtual {p0, p1, p2, v0, v1}, Lbdu;->g(Lbdx;Lbdx;II)V

    .line 10
    .line 11
    .line 12
    return-void
.end method

.method private final ah()V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    iput v0, p0, Lbew;->aP:I

    .line 3
    .line 4
    iput v0, p0, Lbew;->aQ:I

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final J(ZZ)V
    .locals 3

    .line 1
    invoke-super {p0, p1, p2}, Lbfd;->J(ZZ)V

    .line 2
    .line 3
    .line 4
    iget-object v0, p0, Lbew;->be:Ljava/util/ArrayList;

    .line 5
    .line 6
    invoke-virtual {v0}, Ljava/util/ArrayList;->size()I

    .line 7
    .line 8
    .line 9
    move-result v0

    .line 10
    const/4 v1, 0x0

    .line 11
    :goto_0
    if-ge v1, v0, :cond_0

    .line 12
    .line 13
    iget-object v2, p0, Lbew;->be:Ljava/util/ArrayList;

    .line 14
    .line 15
    invoke-virtual {v2, v1}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 16
    .line 17
    .line 18
    move-result-object v2

    .line 19
    check-cast v2, Lbev;

    .line 20
    .line 21
    invoke-virtual {v2, p1, p2}, Lbev;->J(ZZ)V

    .line 22
    .line 23
    .line 24
    add-int/lit8 v1, v1, 0x1

    .line 25
    .line 26
    goto :goto_0

    .line 27
    :cond_0
    return-void
.end method

.method public final V()V
    .locals 28

    move-object/from16 v1, p0

    const/4 v7, 0x0

    .line 1
    iput v7, v1, Lbew;->ad:I

    iput v7, v1, Lbew;->ae:I

    iput-boolean v7, v1, Lbew;->aU:Z

    iput-boolean v7, v1, Lbew;->aV:Z

    iget-object v0, v1, Lbew;->be:Ljava/util/ArrayList;

    invoke-virtual {v0}, Ljava/util/ArrayList;->size()I

    move-result v8

    invoke-virtual {v1}, Lbev;->k()I

    move-result v0

    .line 2
    invoke-static {v7, v0}, Ljava/lang/Math;->max(II)I

    move-result v0

    invoke-virtual {v1}, Lbev;->i()I

    move-result v2

    .line 3
    invoke-static {v7, v2}, Ljava/lang/Math;->max(II)I

    move-result v2

    iget-object v3, v1, Lbew;->X:[Lbeu;

    const/4 v9, 0x1

    .line 4
    aget-object v10, v3, v9

    .line 5
    aget-object v11, v3, v7

    iget v3, v1, Lbew;->b:I

    if-nez v3, :cond_1d

    iget v3, v1, Lbew;->aT:I

    and-int/2addr v3, v9

    if-ne v3, v9, :cond_1d

    iget-object v3, v1, Lbew;->bc:Lbiu;

    .line 6
    invoke-virtual {v1}, Lbev;->o()Lbeu;

    move-result-object v4

    .line 7
    invoke-virtual {v1}, Lbev;->p()Lbeu;

    move-result-object v5

    sput v7, Lbfk;->b:I

    sput v7, Lbfk;->c:I

    .line 8
    invoke-virtual {v1}, Lbev;->x()V

    iget-object v6, v1, Lbfd;->be:Ljava/util/ArrayList;

    .line 9
    invoke-virtual {v6}, Ljava/util/ArrayList;->size()I

    move-result v13

    move v14, v7

    :goto_0
    if-ge v14, v13, :cond_0

    .line 10
    invoke-virtual {v6, v14}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    move-result-object v15

    check-cast v15, Lbev;

    .line 11
    invoke-virtual {v15}, Lbev;->x()V

    add-int/lit8 v14, v14, 0x1

    goto :goto_0

    :cond_0
    iget-boolean v14, v1, Lbew;->c:Z

    sget-object v15, Lbeu;->a:Lbeu;

    if-ne v4, v15, :cond_1

    invoke-virtual {v1}, Lbev;->k()I

    move-result v4

    .line 12
    invoke-virtual {v1, v7, v4}, Lbev;->z(II)V

    goto :goto_1

    .line 13
    :cond_1
    iget-object v4, v1, Lbev;->M:Lbet;

    .line 14
    invoke-virtual {v4, v7}, Lbet;->f(I)V

    iput v7, v1, Lbev;->ad:I

    :goto_1
    move v4, v7

    move/from16 v16, v4

    move/from16 v17, v16

    :goto_2
    const/high16 v18, 0x3f000000    # 0.5f

    if-ge v4, v13, :cond_7

    .line 15
    invoke-virtual {v6, v4}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    move-result-object v19

    move-object/from16 v7, v19

    check-cast v7, Lbev;

    instance-of v12, v7, Lbey;

    if-eqz v12, :cond_5

    .line 16
    check-cast v7, Lbey;

    iget v12, v7, Lbey;->aO:I

    if-ne v12, v9, :cond_6

    iget v12, v7, Lbey;->b:I

    const/4 v9, -0x1

    if-eq v12, v9, :cond_2

    .line 17
    invoke-virtual {v7, v12}, Lbey;->a(I)V

    goto :goto_3

    :cond_2
    iget v12, v7, Lbey;->c:I

    if-eq v12, v9, :cond_3

    .line 18
    invoke-virtual {v1}, Lbev;->f()Z

    move-result v9

    if-eqz v9, :cond_3

    invoke-virtual {v1}, Lbev;->k()I

    move-result v9

    iget v12, v7, Lbey;->c:I

    sub-int/2addr v9, v12

    .line 19
    invoke-virtual {v7, v9}, Lbey;->a(I)V

    goto :goto_3

    .line 20
    :cond_3
    invoke-virtual {v1}, Lbev;->f()Z

    move-result v9

    if-eqz v9, :cond_4

    iget v9, v7, Lbey;->a:F

    invoke-virtual {v1}, Lbev;->k()I

    move-result v12

    int-to-float v12, v12

    mul-float/2addr v9, v12

    add-float v9, v9, v18

    float-to-int v9, v9

    .line 21
    invoke-virtual {v7, v9}, Lbey;->a(I)V

    :cond_4
    :goto_3
    const/16 v16, 0x1

    goto :goto_4

    :cond_5
    instance-of v9, v7, Lber;

    if-eqz v9, :cond_6

    .line 22
    check-cast v7, Lber;

    .line 23
    invoke-virtual {v7}, Lber;->a()I

    move-result v7

    if-nez v7, :cond_6

    const/16 v17, 0x1

    :cond_6
    :goto_4
    add-int/lit8 v4, v4, 0x1

    const/4 v9, 0x1

    goto :goto_2

    :cond_7
    if-eqz v16, :cond_9

    const/4 v4, 0x0

    :goto_5
    if-ge v4, v13, :cond_9

    .line 24
    invoke-virtual {v6, v4}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    move-result-object v7

    check-cast v7, Lbev;

    instance-of v9, v7, Lbey;

    if-eqz v9, :cond_8

    .line 25
    check-cast v7, Lbey;

    iget v9, v7, Lbey;->aO:I

    const/4 v12, 0x1

    if-ne v9, v12, :cond_8

    const/4 v9, 0x0

    .line 26
    invoke-static {v9, v7, v3, v14}, Lbfk;->a(ILbev;Lbiu;Z)V

    :cond_8
    add-int/lit8 v4, v4, 0x1

    goto :goto_5

    :cond_9
    const/4 v9, 0x0

    .line 27
    invoke-static {v9, v1, v3, v14}, Lbfk;->a(ILbev;Lbiu;Z)V

    if-eqz v17, :cond_b

    move v4, v9

    :goto_6
    if-ge v4, v13, :cond_b

    .line 28
    invoke-virtual {v6, v4}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    move-result-object v7

    check-cast v7, Lbev;

    instance-of v12, v7, Lber;

    if-eqz v12, :cond_a

    .line 29
    check-cast v7, Lber;

    .line 30
    invoke-virtual {v7}, Lber;->a()I

    move-result v12

    if-nez v12, :cond_a

    .line 31
    invoke-static {v7, v3, v9, v14}, Lbfk;->d(Lber;Lbiu;IZ)V

    :cond_a
    add-int/lit8 v4, v4, 0x1

    goto :goto_6

    :cond_b
    if-ne v5, v15, :cond_c

    invoke-virtual {v1}, Lbev;->i()I

    move-result v4

    .line 32
    invoke-virtual {v1, v9, v4}, Lbev;->A(II)V

    move v4, v9

    move v5, v4

    goto :goto_7

    .line 33
    :cond_c
    iget-object v4, v1, Lbev;->N:Lbet;

    .line 34
    invoke-virtual {v4, v9}, Lbet;->f(I)V

    iput v9, v1, Lbev;->ae:I

    const/4 v4, 0x0

    const/4 v5, 0x0

    const/4 v9, 0x0

    :goto_7
    if-ge v9, v13, :cond_12

    .line 35
    invoke-virtual {v6, v9}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    move-result-object v7

    check-cast v7, Lbev;

    instance-of v12, v7, Lbey;

    if-eqz v12, :cond_10

    .line 36
    check-cast v7, Lbey;

    iget v12, v7, Lbey;->aO:I

    if-nez v12, :cond_11

    iget v4, v7, Lbey;->b:I

    const/4 v12, -0x1

    if-eq v4, v12, :cond_d

    .line 37
    invoke-virtual {v7, v4}, Lbey;->a(I)V

    goto :goto_8

    :cond_d
    iget v4, v7, Lbey;->c:I

    if-eq v4, v12, :cond_e

    .line 38
    invoke-virtual {v1}, Lbev;->g()Z

    move-result v4

    if-eqz v4, :cond_e

    invoke-virtual {v1}, Lbev;->i()I

    move-result v4

    iget v12, v7, Lbey;->c:I

    sub-int/2addr v4, v12

    .line 39
    invoke-virtual {v7, v4}, Lbey;->a(I)V

    goto :goto_8

    .line 40
    :cond_e
    invoke-virtual {v1}, Lbev;->g()Z

    move-result v4

    if-eqz v4, :cond_f

    iget v4, v7, Lbey;->a:F

    invoke-virtual {v1}, Lbev;->i()I

    move-result v12

    int-to-float v12, v12

    mul-float/2addr v4, v12

    add-float v4, v4, v18

    float-to-int v4, v4

    .line 41
    invoke-virtual {v7, v4}, Lbey;->a(I)V

    :cond_f
    :goto_8
    const/4 v4, 0x1

    goto :goto_9

    :cond_10
    instance-of v12, v7, Lber;

    if-eqz v12, :cond_11

    .line 42
    check-cast v7, Lber;

    .line 43
    invoke-virtual {v7}, Lber;->a()I

    move-result v7

    const/4 v12, 0x1

    if-ne v7, v12, :cond_11

    const/4 v5, 0x1

    :cond_11
    :goto_9
    add-int/lit8 v9, v9, 0x1

    goto :goto_7

    :cond_12
    if-eqz v4, :cond_14

    const/4 v4, 0x0

    :goto_a
    if-ge v4, v13, :cond_14

    .line 44
    invoke-virtual {v6, v4}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    move-result-object v7

    check-cast v7, Lbev;

    instance-of v9, v7, Lbey;

    if-eqz v9, :cond_13

    .line 45
    check-cast v7, Lbey;

    iget v9, v7, Lbey;->aO:I

    if-nez v9, :cond_13

    const/4 v12, 0x1

    .line 46
    invoke-static {v12, v7, v3}, Lbfk;->b(ILbev;Lbiu;)V

    :cond_13
    add-int/lit8 v4, v4, 0x1

    goto :goto_a

    :cond_14
    const/4 v9, 0x0

    .line 47
    invoke-static {v9, v1, v3}, Lbfk;->b(ILbev;Lbiu;)V

    if-eqz v5, :cond_16

    const/4 v4, 0x0

    :goto_b
    if-ge v4, v13, :cond_16

    .line 48
    invoke-virtual {v6, v4}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    move-result-object v5

    check-cast v5, Lbev;

    instance-of v7, v5, Lber;

    if-eqz v7, :cond_15

    .line 49
    check-cast v5, Lber;

    .line 50
    invoke-virtual {v5}, Lber;->a()I

    move-result v7

    const/4 v12, 0x1

    if-ne v7, v12, :cond_15

    .line 51
    invoke-static {v5, v3, v12, v14}, Lbfk;->d(Lber;Lbiu;IZ)V

    :cond_15
    add-int/lit8 v4, v4, 0x1

    goto :goto_b

    :cond_16
    const/4 v4, 0x0

    :goto_c
    if-ge v4, v13, :cond_1a

    .line 52
    invoke-virtual {v6, v4}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    move-result-object v5

    check-cast v5, Lbev;

    .line 53
    invoke-virtual {v5}, Lbev;->P()Z

    move-result v7

    if-eqz v7, :cond_19

    invoke-static {v5}, Lbfk;->c(Lbev;)Z

    move-result v7

    if-eqz v7, :cond_19

    sget-object v7, Lbfk;->a:Lbfe;

    .line 54
    invoke-static {v5, v3, v7}, Lbew;->ab(Lbev;Lbiu;Lbfe;)V

    instance-of v7, v5, Lbey;

    if-eqz v7, :cond_18

    .line 55
    move-object v7, v5

    check-cast v7, Lbey;

    iget v7, v7, Lbey;->aO:I

    const/4 v9, 0x0

    if-nez v7, :cond_17

    .line 56
    invoke-static {v9, v5, v3}, Lbfk;->b(ILbev;Lbiu;)V

    goto :goto_d

    .line 57
    :cond_17
    invoke-static {v9, v5, v3, v14}, Lbfk;->a(ILbev;Lbiu;Z)V

    goto :goto_d

    :cond_18
    const/4 v9, 0x0

    .line 58
    invoke-static {v9, v5, v3, v14}, Lbfk;->a(ILbev;Lbiu;Z)V

    .line 59
    invoke-static {v9, v5, v3}, Lbfk;->b(ILbev;Lbiu;)V

    :cond_19
    :goto_d
    add-int/lit8 v4, v4, 0x1

    goto :goto_c

    :cond_1a
    const/4 v3, 0x0

    :goto_e
    if-ge v3, v8, :cond_1d

    iget-object v4, v1, Lbew;->be:Ljava/util/ArrayList;

    .line 60
    invoke-virtual {v4, v3}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    move-result-object v4

    check-cast v4, Lbev;

    .line 61
    invoke-virtual {v4}, Lbev;->P()Z

    move-result v5

    if-eqz v5, :cond_1c

    instance-of v5, v4, Lbey;

    if-nez v5, :cond_1c

    instance-of v5, v4, Lber;

    if-nez v5, :cond_1c

    instance-of v5, v4, Lbfc;

    if-nez v5, :cond_1c

    iget-boolean v5, v4, Lbev;->J:Z

    if-nez v5, :cond_1c

    const/4 v9, 0x0

    .line 62
    invoke-virtual {v4, v9}, Lbev;->n(I)Lbeu;

    move-result-object v5

    const/4 v12, 0x1

    .line 63
    invoke-virtual {v4, v12}, Lbev;->n(I)Lbeu;

    move-result-object v6

    sget-object v7, Lbeu;->c:Lbeu;

    if-ne v5, v7, :cond_1b

    .line 64
    iget v5, v4, Lbev;->s:I

    if-eq v5, v12, :cond_1b

    if-ne v6, v7, :cond_1b

    iget v5, v4, Lbev;->t:I

    if-ne v5, v12, :cond_1c

    :cond_1b
    new-instance v5, Lbfe;

    invoke-direct {v5}, Ljava/lang/Object;-><init>()V

    iget-object v6, v1, Lbew;->bc:Lbiu;

    .line 65
    invoke-static {v4, v6, v5}, Lbew;->ab(Lbev;Lbiu;Lbfe;)V

    :cond_1c
    add-int/lit8 v3, v3, 0x1

    goto :goto_e

    :cond_1d
    const/4 v9, 0x2

    if-le v8, v9, :cond_50

    .line 66
    sget-object v3, Lbeu;->b:Lbeu;

    if-eq v11, v3, :cond_1e

    if-ne v10, v3, :cond_1f

    :cond_1e
    iget v4, v1, Lbew;->aT:I

    const/16 v5, 0x400

    and-int/2addr v4, v5

    if-ne v4, v5, :cond_50

    iget-object v4, v1, Lbew;->bc:Lbiu;

    iget-object v5, v1, Lbfd;->be:Ljava/util/ArrayList;

    .line 67
    invoke-virtual {v5}, Ljava/util/ArrayList;->size()I

    move-result v6

    const/4 v13, 0x0

    :goto_f
    if-ge v13, v6, :cond_21

    .line 68
    invoke-virtual {v5, v13}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    move-result-object v14

    check-cast v14, Lbev;

    .line 69
    invoke-virtual {v1}, Lbev;->o()Lbeu;

    move-result-object v15

    .line 70
    invoke-virtual {v1}, Lbev;->p()Lbeu;

    move-result-object v7

    .line 71
    invoke-virtual {v14}, Lbev;->o()Lbeu;

    move-result-object v9

    .line 72
    invoke-virtual {v14}, Lbev;->p()Lbeu;

    move-result-object v12

    invoke-static {v15, v7, v9, v12}, Lbjl;->x(Lbeu;Lbeu;Lbeu;Lbeu;)Z

    move-result v7

    if-eqz v7, :cond_1f

    .line 73
    instance-of v7, v14, Lbex;

    if-eqz v7, :cond_20

    :cond_1f
    move v9, v0

    move/from16 v22, v8

    move-object v8, v10

    move-object v7, v11

    const/4 v0, 0x0

    move v10, v2

    goto/16 :goto_29

    :cond_20
    add-int/lit8 v13, v13, 0x1

    goto :goto_f

    :cond_21
    move/from16 v22, v8

    const/4 v7, 0x0

    const/4 v8, 0x0

    const/4 v9, 0x0

    const/4 v12, 0x0

    const/4 v13, 0x0

    const/4 v14, 0x0

    const/4 v15, 0x0

    :goto_10
    if-ge v8, v6, :cond_32

    .line 74
    invoke-virtual {v5, v8}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    move-result-object v23

    move/from16 v24, v8

    move-object/from16 v8, v23

    check-cast v8, Lbev;

    move/from16 v23, v2

    .line 75
    invoke-virtual {v1}, Lbev;->o()Lbeu;

    move-result-object v2

    move-object/from16 v25, v10

    .line 76
    invoke-virtual {v1}, Lbev;->p()Lbeu;

    move-result-object v10

    move/from16 v26, v0

    .line 77
    invoke-virtual {v8}, Lbev;->o()Lbeu;

    move-result-object v0

    move-object/from16 v27, v11

    .line 78
    invoke-virtual {v8}, Lbev;->p()Lbeu;

    move-result-object v11

    invoke-static {v2, v10, v0, v11}, Lbjl;->x(Lbeu;Lbeu;Lbeu;Lbeu;)Z

    move-result v0

    if-nez v0, :cond_22

    iget-object v0, v1, Lbew;->bb:Lbfe;

    .line 79
    invoke-static {v8, v4, v0}, Lbew;->ab(Lbev;Lbiu;Lbfe;)V

    :cond_22
    instance-of v0, v8, Lbey;

    if-eqz v0, :cond_26

    .line 80
    move-object v2, v8

    check-cast v2, Lbey;

    iget v10, v2, Lbey;->aO:I

    if-nez v10, :cond_24

    if-nez v12, :cond_23

    new-instance v12, Ljava/util/ArrayList;

    .line 81
    invoke-direct {v12}, Ljava/util/ArrayList;-><init>()V

    .line 82
    :cond_23
    invoke-virtual {v12, v2}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    :cond_24
    iget v10, v2, Lbey;->aO:I

    const/4 v11, 0x1

    if-ne v10, v11, :cond_26

    if-nez v7, :cond_25

    new-instance v7, Ljava/util/ArrayList;

    .line 83
    invoke-direct {v7}, Ljava/util/ArrayList;-><init>()V

    .line 84
    :cond_25
    invoke-virtual {v7, v2}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    :cond_26
    instance-of v2, v8, Lbez;

    if-eqz v2, :cond_2d

    instance-of v2, v8, Lber;

    if-eqz v2, :cond_2a

    .line 85
    move-object v2, v8

    check-cast v2, Lber;

    .line 86
    invoke-virtual {v2}, Lber;->a()I

    move-result v10

    if-nez v10, :cond_28

    if-nez v9, :cond_27

    new-instance v9, Ljava/util/ArrayList;

    .line 87
    invoke-direct {v9}, Ljava/util/ArrayList;-><init>()V

    .line 88
    :cond_27
    invoke-virtual {v9, v2}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 89
    :cond_28
    invoke-virtual {v2}, Lber;->a()I

    move-result v10

    const/4 v11, 0x1

    if-ne v10, v11, :cond_2d

    if-nez v13, :cond_29

    new-instance v13, Ljava/util/ArrayList;

    .line 90
    invoke-direct {v13}, Ljava/util/ArrayList;-><init>()V

    .line 91
    :cond_29
    invoke-virtual {v13, v2}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    goto :goto_11

    .line 92
    :cond_2a
    move-object v2, v8

    check-cast v2, Lbez;

    if-nez v9, :cond_2b

    new-instance v9, Ljava/util/ArrayList;

    .line 93
    invoke-direct {v9}, Ljava/util/ArrayList;-><init>()V

    .line 94
    :cond_2b
    invoke-virtual {v9, v2}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    if-nez v13, :cond_2c

    new-instance v13, Ljava/util/ArrayList;

    .line 95
    invoke-direct {v13}, Ljava/util/ArrayList;-><init>()V

    .line 96
    :cond_2c
    invoke-virtual {v13, v2}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 97
    :cond_2d
    :goto_11
    iget-object v2, v8, Lbev;->M:Lbet;

    iget-object v2, v2, Lbet;->e:Lbet;

    if-nez v2, :cond_2f

    iget-object v2, v8, Lbev;->O:Lbet;

    iget-object v2, v2, Lbet;->e:Lbet;

    if-nez v2, :cond_2f

    if-nez v0, :cond_2f

    instance-of v2, v8, Lber;

    if-nez v2, :cond_2f

    if-nez v14, :cond_2e

    new-instance v14, Ljava/util/ArrayList;

    .line 98
    invoke-direct {v14}, Ljava/util/ArrayList;-><init>()V

    .line 99
    :cond_2e
    invoke-virtual {v14, v8}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 100
    :cond_2f
    iget-object v2, v8, Lbev;->N:Lbet;

    iget-object v2, v2, Lbet;->e:Lbet;

    if-nez v2, :cond_31

    iget-object v2, v8, Lbev;->P:Lbet;

    iget-object v2, v2, Lbet;->e:Lbet;

    if-nez v2, :cond_31

    iget-object v2, v8, Lbev;->Q:Lbet;

    iget-object v2, v2, Lbet;->e:Lbet;

    if-nez v2, :cond_31

    if-nez v0, :cond_31

    instance-of v0, v8, Lber;

    if-nez v0, :cond_31

    if-nez v15, :cond_30

    new-instance v15, Ljava/util/ArrayList;

    .line 101
    invoke-direct {v15}, Ljava/util/ArrayList;-><init>()V

    .line 102
    :cond_30
    invoke-virtual {v15, v8}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    :cond_31
    add-int/lit8 v8, v24, 0x1

    move/from16 v2, v23

    move-object/from16 v10, v25

    move/from16 v0, v26

    move-object/from16 v11, v27

    goto/16 :goto_10

    :cond_32
    move/from16 v26, v0

    move/from16 v23, v2

    move-object/from16 v25, v10

    move-object/from16 v27, v11

    .line 103
    new-instance v0, Ljava/util/ArrayList;

    .line 104
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    if-eqz v7, :cond_33

    .line 105
    invoke-interface {v7}, Ljava/util/List;->size()I

    move-result v2

    const/4 v4, 0x0

    :goto_12
    if-ge v4, v2, :cond_33

    invoke-interface {v7, v4}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v8

    .line 106
    check-cast v8, Lbey;

    const/4 v10, 0x0

    const/4 v11, 0x0

    .line 107
    invoke-static {v8, v11, v0, v10}, Lbjl;->v(Lbev;ILjava/util/ArrayList;Lbfq;)Lbfq;

    add-int/lit8 v4, v4, 0x1

    goto :goto_12

    :cond_33
    if-eqz v9, :cond_34

    .line 108
    invoke-interface {v9}, Ljava/util/List;->size()I

    move-result v2

    const/4 v4, 0x0

    :goto_13
    if-ge v4, v2, :cond_34

    invoke-interface {v9, v4}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v7

    .line 109
    check-cast v7, Lbez;

    const/4 v10, 0x0

    const/4 v11, 0x0

    .line 110
    invoke-static {v7, v11, v0, v10}, Lbjl;->v(Lbev;ILjava/util/ArrayList;Lbfq;)Lbfq;

    move-result-object v8

    .line 111
    invoke-virtual {v7, v0, v11, v8}, Lbez;->W(Ljava/util/ArrayList;ILbfq;)V

    .line 112
    invoke-virtual {v8, v0}, Lbfq;->b(Ljava/util/ArrayList;)V

    add-int/lit8 v4, v4, 0x1

    goto :goto_13

    :cond_34
    const/4 v2, 0x2

    invoke-virtual {v1, v2}, Lbev;->Q(I)Lbet;

    move-result-object v4

    iget-object v2, v4, Lbet;->a:Ljava/util/HashSet;

    if-eqz v2, :cond_35

    .line 113
    invoke-virtual {v2}, Ljava/util/HashSet;->iterator()Ljava/util/Iterator;

    move-result-object v2

    :goto_14
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    move-result v4

    if-eqz v4, :cond_35

    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v4

    check-cast v4, Lbet;

    .line 114
    iget-object v4, v4, Lbet;->d:Lbev;

    const/4 v9, 0x0

    const/4 v10, 0x0

    invoke-static {v4, v9, v0, v10}, Lbjl;->v(Lbev;ILjava/util/ArrayList;Lbfq;)Lbfq;

    goto :goto_14

    :cond_35
    const/4 v2, 0x4

    invoke-virtual {v1, v2}, Lbev;->Q(I)Lbet;

    move-result-object v2

    iget-object v2, v2, Lbet;->a:Ljava/util/HashSet;

    if-eqz v2, :cond_36

    .line 115
    invoke-virtual {v2}, Ljava/util/HashSet;->iterator()Ljava/util/Iterator;

    move-result-object v2

    :goto_15
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    move-result v4

    if-eqz v4, :cond_36

    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v4

    check-cast v4, Lbet;

    .line 116
    iget-object v4, v4, Lbet;->d:Lbev;

    const/4 v9, 0x0

    const/4 v10, 0x0

    invoke-static {v4, v9, v0, v10}, Lbjl;->v(Lbev;ILjava/util/ArrayList;Lbfq;)Lbfq;

    goto :goto_15

    :cond_36
    const/4 v2, 0x7

    invoke-virtual {v1, v2}, Lbev;->Q(I)Lbet;

    move-result-object v4

    iget-object v4, v4, Lbet;->a:Ljava/util/HashSet;

    if-eqz v4, :cond_37

    .line 117
    invoke-virtual {v4}, Ljava/util/HashSet;->iterator()Ljava/util/Iterator;

    move-result-object v4

    :goto_16
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    move-result v7

    if-eqz v7, :cond_37

    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v7

    check-cast v7, Lbet;

    .line 118
    iget-object v7, v7, Lbet;->d:Lbev;

    const/4 v9, 0x0

    const/4 v10, 0x0

    invoke-static {v7, v9, v0, v10}, Lbjl;->v(Lbev;ILjava/util/ArrayList;Lbfq;)Lbfq;

    goto :goto_16

    :cond_37
    const/4 v9, 0x0

    const/4 v10, 0x0

    if-eqz v14, :cond_38

    .line 119
    invoke-interface {v14}, Ljava/util/List;->size()I

    move-result v4

    move v7, v9

    :goto_17
    if-ge v7, v4, :cond_38

    invoke-interface {v14, v7}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v8

    .line 120
    check-cast v8, Lbev;

    .line 121
    invoke-static {v8, v9, v0, v10}, Lbjl;->v(Lbev;ILjava/util/ArrayList;Lbfq;)Lbfq;

    add-int/lit8 v7, v7, 0x1

    const/4 v9, 0x0

    const/4 v10, 0x0

    goto :goto_17

    :cond_38
    if-eqz v12, :cond_39

    .line 122
    invoke-interface {v12}, Ljava/util/List;->size()I

    move-result v4

    const/4 v7, 0x0

    :goto_18
    if-ge v7, v4, :cond_39

    invoke-interface {v12, v7}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v8

    .line 123
    check-cast v8, Lbey;

    const/4 v10, 0x0

    const/4 v11, 0x1

    .line 124
    invoke-static {v8, v11, v0, v10}, Lbjl;->v(Lbev;ILjava/util/ArrayList;Lbfq;)Lbfq;

    add-int/lit8 v7, v7, 0x1

    goto :goto_18

    :cond_39
    if-eqz v13, :cond_3a

    .line 125
    invoke-interface {v13}, Ljava/util/List;->size()I

    move-result v4

    const/4 v7, 0x0

    :goto_19
    if-ge v7, v4, :cond_3a

    invoke-interface {v13, v7}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v8

    .line 126
    check-cast v8, Lbez;

    const/4 v10, 0x0

    const/4 v12, 0x1

    .line 127
    invoke-static {v8, v12, v0, v10}, Lbjl;->v(Lbev;ILjava/util/ArrayList;Lbfq;)Lbfq;

    move-result-object v9

    .line 128
    invoke-virtual {v8, v0, v12, v9}, Lbez;->W(Ljava/util/ArrayList;ILbfq;)V

    .line 129
    invoke-virtual {v9, v0}, Lbfq;->b(Ljava/util/ArrayList;)V

    add-int/lit8 v7, v7, 0x1

    goto :goto_19

    :cond_3a
    const/4 v4, 0x3

    invoke-virtual {v1, v4}, Lbev;->Q(I)Lbet;

    move-result-object v7

    iget-object v4, v7, Lbet;->a:Ljava/util/HashSet;

    if-eqz v4, :cond_3b

    .line 130
    invoke-virtual {v4}, Ljava/util/HashSet;->iterator()Ljava/util/Iterator;

    move-result-object v4

    :goto_1a
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    move-result v7

    if-eqz v7, :cond_3b

    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v7

    check-cast v7, Lbet;

    .line 131
    iget-object v7, v7, Lbet;->d:Lbev;

    const/4 v10, 0x0

    const/4 v12, 0x1

    invoke-static {v7, v12, v0, v10}, Lbjl;->v(Lbev;ILjava/util/ArrayList;Lbfq;)Lbfq;

    goto :goto_1a

    :cond_3b
    const/4 v4, 0x6

    invoke-virtual {v1, v4}, Lbev;->Q(I)Lbet;

    move-result-object v4

    iget-object v4, v4, Lbet;->a:Ljava/util/HashSet;

    if-eqz v4, :cond_3c

    .line 132
    invoke-virtual {v4}, Ljava/util/HashSet;->iterator()Ljava/util/Iterator;

    move-result-object v4

    :goto_1b
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    move-result v7

    if-eqz v7, :cond_3c

    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v7

    check-cast v7, Lbet;

    .line 133
    iget-object v7, v7, Lbet;->d:Lbev;

    const/4 v10, 0x0

    const/4 v12, 0x1

    invoke-static {v7, v12, v0, v10}, Lbjl;->v(Lbev;ILjava/util/ArrayList;Lbfq;)Lbfq;

    goto :goto_1b

    :cond_3c
    const/4 v4, 0x5

    invoke-virtual {v1, v4}, Lbev;->Q(I)Lbet;

    move-result-object v4

    iget-object v4, v4, Lbet;->a:Ljava/util/HashSet;

    if-eqz v4, :cond_3d

    .line 134
    invoke-virtual {v4}, Ljava/util/HashSet;->iterator()Ljava/util/Iterator;

    move-result-object v4

    :goto_1c
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    move-result v7

    if-eqz v7, :cond_3d

    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v7

    check-cast v7, Lbet;

    .line 135
    iget-object v7, v7, Lbet;->d:Lbev;

    const/4 v10, 0x0

    const/4 v12, 0x1

    invoke-static {v7, v12, v0, v10}, Lbjl;->v(Lbev;ILjava/util/ArrayList;Lbfq;)Lbfq;

    goto :goto_1c

    :cond_3d
    invoke-virtual {v1, v2}, Lbev;->Q(I)Lbet;

    move-result-object v2

    iget-object v2, v2, Lbet;->a:Ljava/util/HashSet;

    if-eqz v2, :cond_3e

    .line 136
    invoke-virtual {v2}, Ljava/util/HashSet;->iterator()Ljava/util/Iterator;

    move-result-object v2

    :goto_1d
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    move-result v4

    if-eqz v4, :cond_3e

    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v4

    check-cast v4, Lbet;

    .line 137
    iget-object v4, v4, Lbet;->d:Lbev;

    const/4 v10, 0x0

    const/4 v12, 0x1

    invoke-static {v4, v12, v0, v10}, Lbjl;->v(Lbev;ILjava/util/ArrayList;Lbfq;)Lbfq;

    goto :goto_1d

    :cond_3e
    const/4 v10, 0x0

    const/4 v12, 0x1

    if-eqz v15, :cond_3f

    .line 138
    invoke-interface {v15}, Ljava/util/List;->size()I

    move-result v2

    const/4 v4, 0x0

    :goto_1e
    if-ge v4, v2, :cond_3f

    invoke-interface {v15, v4}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v7

    .line 139
    check-cast v7, Lbev;

    .line 140
    invoke-static {v7, v12, v0, v10}, Lbjl;->v(Lbev;ILjava/util/ArrayList;Lbfq;)Lbfq;

    add-int/lit8 v4, v4, 0x1

    const/4 v10, 0x0

    const/4 v12, 0x1

    goto :goto_1e

    :cond_3f
    const/4 v2, 0x0

    :goto_1f
    if-ge v2, v6, :cond_41

    .line 141
    invoke-virtual {v5, v2}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    move-result-object v4

    check-cast v4, Lbev;

    iget-object v7, v4, Lbev;->X:[Lbeu;

    const/4 v9, 0x0

    .line 142
    aget-object v8, v7, v9

    sget-object v10, Lbeu;->c:Lbeu;

    if-ne v8, v10, :cond_40

    const/16 v21, 0x1

    aget-object v7, v7, v21

    if-ne v7, v10, :cond_40

    .line 143
    iget v7, v4, Lbev;->aL:I

    invoke-static {v0, v7}, Lbjl;->w(Ljava/util/ArrayList;I)Lbfq;

    move-result-object v7

    .line 144
    iget v4, v4, Lbev;->aM:I

    invoke-static {v0, v4}, Lbjl;->w(Ljava/util/ArrayList;I)Lbfq;

    move-result-object v4

    if-eqz v7, :cond_40

    if-eqz v4, :cond_40

    .line 145
    invoke-virtual {v7, v9, v4}, Lbfq;->c(ILbfq;)V

    const/4 v8, 0x2

    iput v8, v4, Lbfq;->d:I

    .line 146
    invoke-virtual {v0, v7}, Ljava/util/ArrayList;->remove(Ljava/lang/Object;)Z

    :cond_40
    add-int/lit8 v2, v2, 0x1

    goto :goto_1f

    .line 147
    :cond_41
    invoke-virtual {v0}, Ljava/util/ArrayList;->size()I

    move-result v2

    const/4 v12, 0x1

    if-le v2, v12, :cond_4a

    .line 148
    invoke-virtual {v1}, Lbev;->o()Lbeu;

    move-result-object v2

    if-ne v2, v3, :cond_45

    .line 149
    invoke-interface {v0}, Ljava/util/List;->size()I

    move-result v2

    const/4 v4, 0x0

    const/4 v5, 0x0

    const/4 v6, 0x0

    :goto_20
    if-ge v5, v2, :cond_44

    invoke-interface {v0, v5}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v7

    .line 150
    check-cast v7, Lbfq;

    iget v8, v7, Lbfq;->d:I

    if-eq v8, v12, :cond_43

    iget-object v8, v1, Lbew;->d:Lbdu;

    const/4 v9, 0x0

    .line 151
    invoke-virtual {v7, v8, v9}, Lbfq;->a(Lbdu;I)I

    move-result v8

    if-le v8, v6, :cond_42

    move-object v4, v7

    :cond_42
    if-le v8, v6, :cond_43

    move v6, v8

    :cond_43
    add-int/lit8 v5, v5, 0x1

    const/4 v12, 0x1

    goto :goto_20

    :cond_44
    if-eqz v4, :cond_45

    sget-object v2, Lbeu;->a:Lbeu;

    .line 152
    invoke-virtual {v1, v2}, Lbev;->C(Lbeu;)V

    .line 153
    invoke-virtual {v1, v6}, Lbev;->I(I)V

    goto :goto_21

    :cond_45
    const/4 v4, 0x0

    .line 154
    :goto_21
    invoke-virtual {v1}, Lbev;->p()Lbeu;

    move-result-object v2

    if-ne v2, v3, :cond_49

    .line 155
    invoke-interface {v0}, Ljava/util/List;->size()I

    move-result v2

    const/4 v5, 0x0

    const/4 v6, 0x0

    const/4 v7, 0x0

    :goto_22
    if-ge v6, v2, :cond_48

    invoke-interface {v0, v6}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v8

    .line 156
    check-cast v8, Lbfq;

    iget v9, v8, Lbfq;->d:I

    if-eqz v9, :cond_47

    iget-object v9, v1, Lbew;->d:Lbdu;

    const/4 v12, 0x1

    .line 157
    invoke-virtual {v8, v9, v12}, Lbfq;->a(Lbdu;I)I

    move-result v9

    if-le v9, v7, :cond_46

    move-object v5, v8

    :cond_46
    if-le v9, v7, :cond_47

    move v7, v9

    :cond_47
    add-int/lit8 v6, v6, 0x1

    goto :goto_22

    :cond_48
    if-eqz v5, :cond_49

    sget-object v0, Lbeu;->a:Lbeu;

    .line 158
    invoke-virtual {v1, v0}, Lbev;->H(Lbeu;)V

    .line 159
    invoke-virtual {v1, v7}, Lbev;->B(I)V

    goto :goto_23

    :cond_49
    const/4 v5, 0x0

    :goto_23
    if-nez v4, :cond_4b

    if-nez v5, :cond_4b

    :cond_4a
    move/from16 v10, v23

    move-object/from16 v8, v25

    move/from16 v9, v26

    move-object/from16 v7, v27

    goto :goto_28

    :cond_4b
    move-object/from16 v7, v27

    if-ne v7, v3, :cond_4d

    invoke-virtual {v1}, Lbev;->k()I

    move-result v0

    move/from16 v2, v26

    if-ge v2, v0, :cond_4c

    if-lez v2, :cond_4c

    .line 160
    invoke-virtual {v1, v2}, Lbev;->I(I)V

    const/4 v12, 0x1

    iput-boolean v12, v1, Lbew;->aU:Z

    goto :goto_24

    .line 161
    :cond_4c
    invoke-virtual {v1}, Lbev;->k()I

    move-result v0

    goto :goto_25

    :cond_4d
    move/from16 v2, v26

    :goto_24
    move v0, v2

    :goto_25
    move-object/from16 v8, v25

    if-ne v8, v3, :cond_4f

    .line 162
    invoke-virtual {v1}, Lbev;->i()I

    move-result v2

    move/from16 v3, v23

    if-ge v3, v2, :cond_4e

    if-lez v3, :cond_4e

    .line 163
    invoke-virtual {v1, v3}, Lbev;->B(I)V

    const/4 v12, 0x1

    iput-boolean v12, v1, Lbew;->aV:Z

    goto :goto_26

    :cond_4e
    invoke-virtual {v1}, Lbev;->i()I

    move-result v2

    goto :goto_27

    :cond_4f
    move/from16 v3, v23

    :goto_26
    move v2, v3

    :goto_27
    move v9, v0

    move v10, v2

    const/4 v0, 0x1

    goto :goto_29

    :cond_50
    move v3, v2

    move/from16 v22, v8

    move-object v8, v10

    move-object v7, v11

    move v2, v0

    move v9, v2

    move v10, v3

    :goto_28
    const/4 v0, 0x0

    :goto_29
    const/16 v11, 0x40

    .line 164
    invoke-virtual {v1, v11}, Lbew;->Z(I)Z

    move-result v2

    if-nez v2, :cond_51

    const/16 v2, 0x80

    invoke-virtual {v1, v2}, Lbew;->Z(I)Z

    move-result v2

    if-nez v2, :cond_51

    const/4 v2, 0x0

    goto :goto_2a

    :cond_51
    const/4 v2, 0x1

    :goto_2a
    iget-object v3, v1, Lbew;->d:Lbdu;

    const/4 v4, 0x0

    .line 165
    iput-boolean v4, v3, Lbdu;->f:Z

    .line 166
    iput-boolean v4, v3, Lbdu;->g:Z

    iget v4, v1, Lbew;->aT:I

    if-eqz v4, :cond_52

    if-eqz v2, :cond_52

    const/4 v12, 0x1

    .line 167
    iput-boolean v12, v3, Lbdu;->g:Z

    :cond_52
    iget-object v12, v1, Lbew;->be:Ljava/util/ArrayList;

    .line 168
    invoke-virtual {v1}, Lbev;->o()Lbeu;

    move-result-object v2

    sget-object v13, Lbeu;->b:Lbeu;

    if-eq v2, v13, :cond_53

    .line 169
    invoke-virtual {v1}, Lbev;->p()Lbeu;

    move-result-object v2

    if-eq v2, v13, :cond_53

    const/4 v14, 0x0

    goto :goto_2b

    :cond_53
    const/4 v14, 0x1

    .line 170
    :goto_2b
    invoke-direct {v1}, Lbew;->ah()V

    move/from16 v15, v22

    const/4 v2, 0x0

    :goto_2c
    if-ge v2, v15, :cond_55

    iget-object v4, v1, Lbew;->be:Ljava/util/ArrayList;

    .line 171
    invoke-virtual {v4, v2}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    move-result-object v4

    check-cast v4, Lbev;

    instance-of v5, v4, Lbfd;

    if-eqz v5, :cond_54

    .line 172
    check-cast v4, Lbfd;

    invoke-virtual {v4}, Lbfd;->V()V

    :cond_54
    add-int/lit8 v2, v2, 0x1

    goto :goto_2c

    :cond_55
    move/from16 v22, v0

    const/4 v0, 0x0

    const/4 v2, 0x1

    :goto_2d
    if-eqz v2, :cond_82

    const/16 v21, 0x1

    add-int/lit8 v2, v0, 0x1

    .line 173
    :try_start_0
    invoke-virtual {v3}, Lbdu;->k()V

    .line 174
    invoke-direct {v1}, Lbew;->ah()V

    .line 175
    invoke-virtual {v1, v3}, Lbev;->u(Lbdu;)V

    const/4 v0, 0x0

    :goto_2e
    if-ge v0, v15, :cond_56

    iget-object v4, v1, Lbew;->be:Ljava/util/ArrayList;

    .line 176
    invoke-virtual {v4, v0}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    move-result-object v4

    check-cast v4, Lbev;

    .line 177
    invoke-virtual {v4, v3}, Lbev;->u(Lbdu;)V

    add-int/lit8 v0, v0, 0x1

    goto :goto_2e

    :cond_56
    invoke-virtual {v1, v11}, Lbew;->Z(I)Z

    move-result v0

    .line 178
    invoke-virtual {v1, v3, v0}, Lbev;->b(Lbdu;Z)V

    iget-object v4, v1, Lbew;->be:Ljava/util/ArrayList;

    .line 179
    invoke-virtual {v4}, Ljava/util/ArrayList;->size()I

    move-result v4
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_4

    const/4 v5, 0x0

    const/4 v6, 0x0

    :goto_2f
    if-ge v5, v4, :cond_57

    :try_start_1
    iget-object v11, v1, Lbew;->be:Ljava/util/ArrayList;

    .line 180
    invoke-virtual {v11, v5}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    move-result-object v11

    check-cast v11, Lbev;
    :try_end_1
    .catch Ljava/lang/Exception; {:try_start_1 .. :try_end_1} :catch_0

    move/from16 v24, v2

    const/4 v2, 0x0

    .line 181
    :try_start_2
    invoke-virtual {v11, v2, v2}, Lbev;->D(IZ)V

    move/from16 v25, v5

    const/4 v5, 0x1

    .line 182
    invoke-virtual {v11, v5, v2}, Lbev;->D(IZ)V

    instance-of v2, v11, Lber;

    or-int/2addr v6, v2

    add-int/lit8 v5, v25, 0x1

    move/from16 v2, v24

    goto :goto_2f

    :catch_0
    move-exception v0

    move/from16 v24, v2

    goto/16 :goto_42

    :cond_57
    move/from16 v24, v2

    if-eqz v6, :cond_5e

    const/4 v2, 0x0

    :goto_30
    if-ge v2, v4, :cond_5e

    iget-object v5, v1, Lbew;->be:Ljava/util/ArrayList;

    .line 183
    invoke-virtual {v5, v2}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    move-result-object v5

    check-cast v5, Lbev;

    instance-of v6, v5, Lber;

    if-eqz v6, :cond_5d

    .line 184
    check-cast v5, Lber;

    const/4 v6, 0x0

    :goto_31
    iget v11, v5, Lber;->aO:I

    if-ge v6, v11, :cond_5d

    iget-object v11, v5, Lber;->aN:[Lbev;

    .line 185
    aget-object v11, v11, v6

    move/from16 v25, v2

    iget-boolean v2, v5, Lber;->b:Z

    if-nez v2, :cond_58

    .line 186
    invoke-virtual {v11}, Lbev;->e()Z

    move-result v2

    if-nez v2, :cond_58

    move-object/from16 v26, v5

    goto :goto_33

    :cond_58
    iget v2, v5, Lber;->a:I

    move-object/from16 v26, v5

    if-eqz v2, :cond_5b

    const/4 v5, 0x1

    if-ne v2, v5, :cond_59

    move v2, v5

    goto :goto_32

    :cond_59
    const/4 v5, 0x2

    if-eq v2, v5, :cond_5a

    const/4 v5, 0x3

    if-ne v2, v5, :cond_5c

    :cond_5a
    const/4 v2, 0x1

    .line 187
    invoke-virtual {v11, v2, v2}, Lbev;->D(IZ)V

    goto :goto_33

    :cond_5b
    const/4 v2, 0x1

    :goto_32
    const/4 v5, 0x0

    .line 188
    invoke-virtual {v11, v5, v2}, Lbev;->D(IZ)V

    :cond_5c
    :goto_33
    add-int/lit8 v6, v6, 0x1

    move/from16 v2, v25

    move-object/from16 v5, v26

    goto :goto_31

    :cond_5d
    move/from16 v25, v2

    add-int/lit8 v2, v25, 0x1

    goto :goto_30

    .line 189
    :cond_5e
    iget-object v2, v1, Lbew;->ba:Ljava/util/HashSet;

    .line 190
    invoke-virtual {v2}, Ljava/util/HashSet;->clear()V

    const/4 v5, 0x0

    :goto_34
    if-lt v5, v4, :cond_75

    .line 191
    :goto_35
    invoke-virtual {v2}, Ljava/util/HashSet;->size()I

    move-result v5

    if-lez v5, :cond_64

    .line 192
    invoke-virtual {v2}, Ljava/util/HashSet;->size()I

    move-result v5

    .line 193
    invoke-virtual {v2}, Ljava/util/HashSet;->iterator()Ljava/util/Iterator;

    move-result-object v6

    :goto_36
    invoke-interface {v6}, Ljava/util/Iterator;->hasNext()Z

    move-result v11

    if-eqz v11, :cond_61

    invoke-interface {v6}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v11

    check-cast v11, Lbev;

    .line 194
    check-cast v11, Lbfc;
    :try_end_2
    .catch Ljava/lang/Exception; {:try_start_2 .. :try_end_2} :catch_3

    move-object/from16 v25, v6

    move/from16 v26, v14

    const/4 v6, 0x0

    :goto_37
    :try_start_3
    iget v14, v11, Lbfc;->aO:I

    if-ge v6, v14, :cond_60

    iget-object v14, v11, Lbfc;->aN:[Lbev;

    .line 195
    aget-object v14, v14, v6

    .line 196
    invoke-virtual {v2, v14}, Ljava/util/HashSet;->contains(Ljava/lang/Object;)Z

    move-result v14

    if-eqz v14, :cond_5f

    .line 197
    invoke-virtual {v11, v3, v0}, Lbev;->b(Lbdu;Z)V

    .line 198
    invoke-virtual {v2, v11}, Ljava/util/HashSet;->remove(Ljava/lang/Object;)Z

    goto :goto_38

    :cond_5f
    add-int/lit8 v6, v6, 0x1

    goto :goto_37

    :cond_60
    move-object/from16 v6, v25

    move/from16 v14, v26

    goto :goto_36

    :cond_61
    move/from16 v26, v14

    .line 199
    :goto_38
    invoke-virtual {v2}, Ljava/util/HashSet;->size()I

    move-result v6

    if-ne v5, v6, :cond_63

    .line 200
    invoke-virtual {v2}, Ljava/util/HashSet;->iterator()Ljava/util/Iterator;

    move-result-object v5

    :goto_39
    invoke-interface {v5}, Ljava/util/Iterator;->hasNext()Z

    move-result v6

    if-eqz v6, :cond_62

    invoke-interface {v5}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v6

    check-cast v6, Lbev;

    .line 201
    invoke-virtual {v6, v3, v0}, Lbev;->b(Lbdu;Z)V

    goto :goto_39

    .line 202
    :cond_62
    invoke-virtual {v2}, Ljava/util/HashSet;->clear()V

    :cond_63
    move/from16 v14, v26

    goto :goto_35

    :cond_64
    move/from16 v26, v14

    sget-boolean v2, Lbdu;->a:Z

    if-eqz v2, :cond_68

    new-instance v2, Ljava/util/HashSet;

    .line 203
    invoke-direct {v2}, Ljava/util/HashSet;-><init>()V

    const/4 v5, 0x0

    :goto_3a
    if-ge v5, v4, :cond_66

    iget-object v6, v1, Lbew;->be:Ljava/util/ArrayList;

    .line 204
    invoke-virtual {v6, v5}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    move-result-object v6

    check-cast v6, Lbev;

    .line 205
    invoke-virtual {v6}, Lbev;->K()Z

    move-result v11

    if-nez v11, :cond_65

    .line 206
    invoke-virtual {v2, v6}, Ljava/util/HashSet;->add(Ljava/lang/Object;)Z

    :cond_65
    add-int/lit8 v5, v5, 0x1

    goto :goto_3a

    .line 207
    :cond_66
    invoke-virtual {v1}, Lbev;->o()Lbeu;

    move-result-object v4
    :try_end_3
    .catch Ljava/lang/Exception; {:try_start_3 .. :try_end_3} :catch_1

    if-ne v4, v13, :cond_67

    const/4 v5, 0x0

    goto :goto_3b

    :cond_67
    const/4 v5, 0x1

    :goto_3b
    const/4 v6, 0x0

    move-object v4, v2

    move-object/from16 v2, p0

    move/from16 v11, v24

    .line 208
    :try_start_4
    invoke-virtual/range {v1 .. v6}, Lbev;->t(Lbew;Lbdu;Ljava/util/HashSet;IZ)V

    .line 209
    invoke-virtual {v4}, Ljava/util/HashSet;->iterator()Ljava/util/Iterator;

    move-result-object v2

    :goto_3c
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    move-result v4

    if-eqz v4, :cond_6e

    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v4

    check-cast v4, Lbev;

    .line 210
    invoke-static {v1, v3, v4}, Lbfa;->a(Lbew;Lbdu;Lbev;)V

    .line 211
    invoke-virtual {v4, v3, v0}, Lbev;->b(Lbdu;Z)V

    goto :goto_3c

    :cond_68
    move/from16 v11, v24

    const/4 v2, 0x0

    :goto_3d
    if-ge v2, v4, :cond_6e

    .line 212
    iget-object v5, v1, Lbew;->be:Ljava/util/ArrayList;

    .line 213
    invoke-virtual {v5, v2}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    move-result-object v5

    check-cast v5, Lbev;

    instance-of v6, v5, Lbew;

    if-eqz v6, :cond_6c

    .line 214
    iget-object v6, v5, Lbev;->X:[Lbeu;

    const/16 v20, 0x0

    aget-object v14, v6, v20

    const/16 v21, 0x1

    .line 215
    aget-object v6, v6, v21

    if-ne v14, v13, :cond_69

    move/from16 v24, v2

    sget-object v2, Lbeu;->a:Lbeu;

    .line 216
    invoke-virtual {v5, v2}, Lbev;->C(Lbeu;)V

    goto :goto_3e

    :cond_69
    move/from16 v24, v2

    :goto_3e
    if-ne v6, v13, :cond_6a

    sget-object v2, Lbeu;->a:Lbeu;

    .line 217
    invoke-virtual {v5, v2}, Lbev;->H(Lbeu;)V

    .line 218
    :cond_6a
    invoke-virtual {v5, v3, v0}, Lbev;->b(Lbdu;Z)V

    if-ne v14, v13, :cond_6b

    .line 219
    invoke-virtual {v5, v14}, Lbev;->C(Lbeu;)V

    :cond_6b
    if-ne v6, v13, :cond_6d

    .line 220
    invoke-virtual {v5, v6}, Lbev;->H(Lbeu;)V

    goto :goto_3f

    :cond_6c
    move/from16 v24, v2

    .line 221
    invoke-static {v1, v3, v5}, Lbfa;->a(Lbew;Lbdu;Lbev;)V

    .line 222
    invoke-virtual {v5}, Lbev;->K()Z

    move-result v2

    if-nez v2, :cond_6d

    .line 223
    invoke-virtual {v5, v3, v0}, Lbev;->b(Lbdu;Z)V

    :cond_6d
    :goto_3f
    add-int/lit8 v2, v24, 0x1

    goto :goto_3d

    .line 224
    :cond_6e
    iget v0, v1, Lbew;->aP:I

    if-lez v0, :cond_6f

    const/4 v2, 0x0

    const/4 v4, 0x0

    .line 225
    invoke-static {v1, v3, v2, v4}, Lbjl;->y(Lbew;Lbdu;Ljava/util/ArrayList;I)V

    goto :goto_40

    :cond_6f
    const/4 v2, 0x0

    :goto_40
    iget v0, v1, Lbew;->aQ:I

    if-lez v0, :cond_70

    const/4 v5, 0x1

    .line 226
    invoke-static {v1, v3, v2, v5}, Lbjl;->y(Lbew;Lbdu;Ljava/util/ArrayList;I)V

    :cond_70
    iget-object v0, v1, Lbew;->aW:Ljava/lang/ref/WeakReference;

    if-eqz v0, :cond_71

    .line 227
    invoke-virtual {v0}, Ljava/lang/ref/WeakReference;->get()Ljava/lang/Object;

    move-result-object v0

    if-eqz v0, :cond_71

    iget-object v0, v1, Lbew;->aW:Ljava/lang/ref/WeakReference;

    .line 228
    invoke-virtual {v0}, Ljava/lang/ref/WeakReference;->get()Ljava/lang/Object;

    move-result-object v0

    check-cast v0, Lbet;

    iget-object v2, v1, Lbew;->N:Lbet;

    invoke-virtual {v3, v2}, Lbdu;->b(Ljava/lang/Object;)Lbdx;

    move-result-object v2

    invoke-direct {v1, v0, v2}, Lbew;->ag(Lbet;Lbdx;)V

    const/4 v2, 0x0

    iput-object v2, v1, Lbew;->aW:Ljava/lang/ref/WeakReference;

    :cond_71
    iget-object v0, v1, Lbew;->aY:Ljava/lang/ref/WeakReference;

    if-eqz v0, :cond_72

    .line 229
    invoke-virtual {v0}, Ljava/lang/ref/WeakReference;->get()Ljava/lang/Object;

    move-result-object v0

    if-eqz v0, :cond_72

    iget-object v0, v1, Lbew;->aY:Ljava/lang/ref/WeakReference;

    .line 230
    invoke-virtual {v0}, Ljava/lang/ref/WeakReference;->get()Ljava/lang/Object;

    move-result-object v0

    check-cast v0, Lbet;

    iget-object v2, v1, Lbew;->P:Lbet;

    invoke-virtual {v3, v2}, Lbdu;->b(Ljava/lang/Object;)Lbdx;

    move-result-object v2

    invoke-direct {v1, v0, v2}, Lbew;->af(Lbet;Lbdx;)V

    const/4 v2, 0x0

    iput-object v2, v1, Lbew;->aY:Ljava/lang/ref/WeakReference;

    :cond_72
    iget-object v0, v1, Lbew;->aX:Ljava/lang/ref/WeakReference;

    if-eqz v0, :cond_73

    .line 231
    invoke-virtual {v0}, Ljava/lang/ref/WeakReference;->get()Ljava/lang/Object;

    move-result-object v0

    if-eqz v0, :cond_73

    iget-object v0, v1, Lbew;->aX:Ljava/lang/ref/WeakReference;

    .line 232
    invoke-virtual {v0}, Ljava/lang/ref/WeakReference;->get()Ljava/lang/Object;

    move-result-object v0

    check-cast v0, Lbet;

    iget-object v2, v1, Lbew;->M:Lbet;

    invoke-virtual {v3, v2}, Lbdu;->b(Ljava/lang/Object;)Lbdx;

    move-result-object v2

    invoke-direct {v1, v0, v2}, Lbew;->ag(Lbet;Lbdx;)V

    const/4 v2, 0x0

    iput-object v2, v1, Lbew;->aX:Ljava/lang/ref/WeakReference;

    :cond_73
    iget-object v0, v1, Lbew;->aZ:Ljava/lang/ref/WeakReference;

    if-eqz v0, :cond_74

    .line 233
    invoke-virtual {v0}, Ljava/lang/ref/WeakReference;->get()Ljava/lang/Object;

    move-result-object v0

    if-eqz v0, :cond_74

    iget-object v0, v1, Lbew;->aZ:Ljava/lang/ref/WeakReference;

    .line 234
    invoke-virtual {v0}, Ljava/lang/ref/WeakReference;->get()Ljava/lang/Object;

    move-result-object v0

    check-cast v0, Lbet;

    iget-object v2, v1, Lbew;->O:Lbet;

    invoke-virtual {v3, v2}, Lbdu;->b(Ljava/lang/Object;)Lbdx;

    move-result-object v2

    invoke-direct {v1, v0, v2}, Lbew;->af(Lbet;Lbdx;)V

    const/4 v6, 0x0

    iput-object v6, v1, Lbew;->aZ:Ljava/lang/ref/WeakReference;

    .line 235
    :cond_74
    invoke-virtual {v3}, Lbdu;->j()V

    goto :goto_45

    :catch_1
    move-exception v0

    goto :goto_43

    :cond_75
    move/from16 v26, v14

    move/from16 v11, v24

    .line 236
    iget-object v14, v1, Lbew;->be:Ljava/util/ArrayList;

    .line 237
    invoke-virtual {v14, v5}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    move-result-object v14

    check-cast v14, Lbev;

    .line 238
    invoke-virtual {v14}, Lbev;->K()Z

    move-result v18

    if-eqz v18, :cond_77

    instance-of v6, v14, Lbfc;

    if-eqz v6, :cond_76

    .line 239
    invoke-virtual {v2, v14}, Ljava/util/HashSet;->add(Ljava/lang/Object;)Z

    goto :goto_41

    .line 240
    :cond_76
    invoke-virtual {v14, v3, v0}, Lbev;->b(Lbdu;Z)V
    :try_end_4
    .catch Ljava/lang/Exception; {:try_start_4 .. :try_end_4} :catch_2

    :cond_77
    :goto_41
    add-int/lit8 v5, v5, 0x1

    move/from16 v24, v11

    move/from16 v14, v26

    goto/16 :goto_34

    :catch_2
    move-exception v0

    goto :goto_44

    :catch_3
    move-exception v0

    :goto_42
    move/from16 v26, v14

    :goto_43
    move/from16 v11, v24

    goto :goto_44

    :catch_4
    move-exception v0

    move v11, v2

    move/from16 v26, v14

    .line 241
    :goto_44
    invoke-virtual {v0}, Ljava/lang/Exception;->printStackTrace()V

    sget-object v2, Ljava/lang/System;->out:Ljava/io/PrintStream;

    .line 242
    invoke-virtual {v0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    move-result-object v0

    const-string v4, "EXCEPTION : "

    invoke-virtual {v4, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v0

    invoke-virtual {v2, v0}, Ljava/io/PrintStream;->println(Ljava/lang/String;)V

    .line 243
    :goto_45
    sget-object v0, Lbfa;->a:[Z

    const/16 v17, 0x2

    const/16 v20, 0x0

    aput-boolean v20, v0, v17

    const/16 v2, 0x40

    invoke-virtual {v1, v2}, Lbew;->Z(I)Z

    move-result v4

    .line 244
    invoke-virtual {v1, v4}, Lbev;->T(Z)V

    iget-object v5, v1, Lbew;->be:Ljava/util/ArrayList;

    .line 245
    invoke-virtual {v5}, Ljava/util/ArrayList;->size()I

    move-result v5

    const/4 v6, 0x0

    const/4 v14, 0x0

    :goto_46
    if-ge v6, v5, :cond_79

    iget-object v2, v1, Lbew;->be:Ljava/util/ArrayList;

    .line 246
    invoke-virtual {v2, v6}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    move-result-object v2

    check-cast v2, Lbev;

    .line 247
    invoke-virtual {v2, v4}, Lbev;->T(Z)V

    move-object/from16 v24, v0

    iget v0, v2, Lbev;->k:I

    move-object/from16 v25, v3

    const/4 v3, -0x1

    if-ne v0, v3, :cond_78

    iget v0, v2, Lbev;->l:I

    if-ne v0, v3, :cond_78

    const/4 v0, 0x0

    goto :goto_47

    :cond_78
    const/4 v0, 0x1

    :goto_47
    or-int/2addr v14, v0

    add-int/lit8 v6, v6, 0x1

    move-object/from16 v0, v24

    move-object/from16 v3, v25

    goto :goto_46

    :cond_79
    move-object/from16 v24, v0

    move-object/from16 v25, v3

    const/16 v0, 0x8

    if-eqz v26, :cond_7c

    if-ge v11, v0, :cond_7c

    const/16 v17, 0x2

    aget-boolean v2, v24, v17

    if-eqz v2, :cond_7c

    const/4 v2, 0x0

    const/4 v4, 0x0

    const/4 v5, 0x0

    :goto_48
    if-ge v2, v15, :cond_7a

    iget-object v6, v1, Lbew;->be:Ljava/util/ArrayList;

    .line 248
    invoke-virtual {v6, v2}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    move-result-object v6

    check-cast v6, Lbev;

    .line 249
    iget v3, v6, Lbev;->ad:I

    invoke-virtual {v6}, Lbev;->k()I

    move-result v24

    add-int v3, v3, v24

    invoke-static {v4, v3}, Ljava/lang/Math;->max(II)I

    move-result v4

    .line 250
    iget v3, v6, Lbev;->ae:I

    invoke-virtual {v6}, Lbev;->i()I

    move-result v6

    add-int/2addr v3, v6

    invoke-static {v5, v3}, Ljava/lang/Math;->max(II)I

    move-result v5

    add-int/lit8 v2, v2, 0x1

    goto :goto_48

    :cond_7a
    iget v2, v1, Lbew;->ak:I

    .line 251
    invoke-static {v2, v4}, Ljava/lang/Math;->max(II)I

    move-result v2

    iget v3, v1, Lbew;->al:I

    .line 252
    invoke-static {v3, v5}, Ljava/lang/Math;->max(II)I

    move-result v3

    sget-object v4, Lbeu;->b:Lbeu;

    if-ne v7, v4, :cond_7b

    invoke-virtual {v1}, Lbev;->k()I

    move-result v5

    if-ge v5, v2, :cond_7b

    .line 253
    invoke-virtual {v1, v2}, Lbev;->I(I)V

    iget-object v2, v1, Lbew;->X:[Lbeu;

    const/16 v20, 0x0

    .line 254
    aput-object v4, v2, v20

    const/4 v14, 0x1

    const/16 v22, 0x1

    :cond_7b
    if-ne v8, v4, :cond_7c

    invoke-virtual {v1}, Lbev;->i()I

    move-result v2

    if-ge v2, v3, :cond_7c

    .line 255
    invoke-virtual {v1, v3}, Lbev;->B(I)V

    iget-object v2, v1, Lbew;->X:[Lbeu;

    const/16 v21, 0x1

    .line 256
    aput-object v4, v2, v21

    const/4 v14, 0x1

    const/16 v22, 0x1

    :cond_7c
    iget v2, v1, Lbew;->ak:I

    invoke-virtual {v1}, Lbev;->k()I

    move-result v3

    .line 257
    invoke-static {v2, v3}, Ljava/lang/Math;->max(II)I

    move-result v2

    invoke-virtual {v1}, Lbev;->k()I

    move-result v3

    if-le v2, v3, :cond_7d

    .line 258
    invoke-virtual {v1, v2}, Lbev;->I(I)V

    iget-object v2, v1, Lbew;->X:[Lbeu;

    sget-object v3, Lbeu;->a:Lbeu;

    const/16 v20, 0x0

    .line 259
    aput-object v3, v2, v20

    const/4 v14, 0x1

    const/16 v22, 0x1

    :cond_7d
    iget v2, v1, Lbew;->al:I

    invoke-virtual {v1}, Lbev;->i()I

    move-result v3

    .line 260
    invoke-static {v2, v3}, Ljava/lang/Math;->max(II)I

    move-result v2

    invoke-virtual {v1}, Lbev;->i()I

    move-result v3

    if-le v2, v3, :cond_7e

    .line 261
    invoke-virtual {v1, v2}, Lbev;->B(I)V

    iget-object v2, v1, Lbew;->X:[Lbeu;

    sget-object v3, Lbeu;->a:Lbeu;

    const/4 v5, 0x1

    .line 262
    aput-object v3, v2, v5

    move v14, v5

    move/from16 v22, v14

    goto :goto_49

    :cond_7e
    const/4 v5, 0x1

    :goto_49
    if-nez v22, :cond_80

    iget-object v2, v1, Lbew;->X:[Lbeu;

    const/16 v20, 0x0

    .line 263
    aget-object v3, v2, v20

    sget-object v4, Lbeu;->b:Lbeu;

    if-ne v3, v4, :cond_7f

    if-lez v9, :cond_7f

    invoke-virtual {v1}, Lbev;->k()I

    move-result v3

    if-le v3, v9, :cond_7f

    iput-boolean v5, v1, Lbew;->aU:Z

    sget-object v3, Lbeu;->a:Lbeu;

    .line 264
    aput-object v3, v2, v20

    .line 265
    invoke-virtual {v1, v9}, Lbev;->I(I)V

    move v14, v5

    move/from16 v22, v14

    :cond_7f
    iget-object v2, v1, Lbew;->X:[Lbeu;

    .line 266
    aget-object v3, v2, v5

    if-ne v3, v4, :cond_80

    if-lez v10, :cond_80

    invoke-virtual {v1}, Lbev;->i()I

    move-result v3

    if-le v3, v10, :cond_80

    iput-boolean v5, v1, Lbew;->aV:Z

    sget-object v3, Lbeu;->a:Lbeu;

    .line 267
    aput-object v3, v2, v5

    .line 268
    invoke-virtual {v1, v10}, Lbev;->B(I)V

    const/4 v14, 0x1

    const/16 v22, 0x1

    :cond_80
    if-le v11, v0, :cond_81

    const/4 v0, 0x0

    goto :goto_4a

    :cond_81
    const/4 v0, 0x1

    :goto_4a
    and-int v2, v0, v14

    move v0, v11

    move-object/from16 v3, v25

    move/from16 v14, v26

    const/16 v11, 0x40

    goto/16 :goto_2d

    .line 269
    :cond_82
    iput-object v12, v1, Lbew;->be:Ljava/util/ArrayList;

    if-eqz v22, :cond_83

    iget-object v0, v1, Lbew;->X:[Lbeu;

    const/16 v20, 0x0

    .line 270
    aput-object v7, v0, v20

    const/16 v21, 0x1

    .line 271
    aput-object v8, v0, v21

    :cond_83
    iget-object v0, v1, Lbew;->d:Lbdu;

    iget-object v0, v0, Lbdu;->j:Lyay;

    .line 272
    invoke-virtual {v1, v0}, Lbev;->U(Lyay;)V

    return-void
.end method

.method public final W(I)V
    .locals 0

    .line 1
    iput p1, p0, Lbew;->aT:I

    .line 2
    .line 3
    const/16 p1, 0x200

    .line 4
    .line 5
    invoke-virtual {p0, p1}, Lbew;->Z(I)Z

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    sput-boolean p0, Lbdu;->a:Z

    .line 10
    .line 11
    return-void
.end method

.method public final X()V
    .locals 1

    .line 1
    iget-object v0, p0, Lbew;->bd:Lluk;

    .line 2
    .line 3
    invoke-virtual {v0, p0}, Lluk;->p(Lbew;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final Y(ZI)Z
    .locals 12

    .line 1
    iget-object p0, p0, Lbew;->a:Lbfh;

    .line 2
    .line 3
    iget-object v0, p0, Lbfh;->a:Lbew;

    .line 4
    .line 5
    const/4 v1, 0x0

    .line 6
    invoke-virtual {v0, v1}, Lbev;->n(I)Lbeu;

    .line 7
    .line 8
    .line 9
    move-result-object v2

    .line 10
    const/4 v3, 0x1

    .line 11
    invoke-virtual {v0, v3}, Lbev;->n(I)Lbeu;

    .line 12
    .line 13
    .line 14
    move-result-object v4

    .line 15
    invoke-virtual {v0}, Lbev;->l()I

    .line 16
    .line 17
    .line 18
    move-result v5

    .line 19
    invoke-virtual {v0}, Lbev;->m()I

    .line 20
    .line 21
    .line 22
    move-result v6

    .line 23
    if-eqz p1, :cond_4

    .line 24
    .line 25
    sget-object p1, Lbeu;->b:Lbeu;

    .line 26
    .line 27
    if-eq v2, p1, :cond_0

    .line 28
    .line 29
    if-ne v4, p1, :cond_4

    .line 30
    .line 31
    :cond_0
    iget-object v7, p0, Lbfh;->e:Ljava/util/ArrayList;

    .line 32
    .line 33
    invoke-interface {v7}, Ljava/util/List;->size()I

    .line 34
    .line 35
    .line 36
    move-result v8

    .line 37
    move v9, v1

    .line 38
    :goto_0
    if-ge v9, v8, :cond_2

    .line 39
    .line 40
    invoke-interface {v7, v9}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 41
    .line 42
    .line 43
    move-result-object v10

    .line 44
    check-cast v10, Lbfr;

    .line 45
    .line 46
    iget v11, v10, Lbfr;->h:I

    .line 47
    .line 48
    if-ne v11, p2, :cond_1

    .line 49
    .line 50
    invoke-virtual {v10}, Lbfr;->e()Z

    .line 51
    .line 52
    .line 53
    move-result v10

    .line 54
    if-nez v10, :cond_1

    .line 55
    .line 56
    move v7, v1

    .line 57
    goto :goto_1

    .line 58
    :cond_1
    add-int/lit8 v9, v9, 0x1

    .line 59
    .line 60
    goto :goto_0

    .line 61
    :cond_2
    move v7, v3

    .line 62
    :goto_1
    if-nez p2, :cond_3

    .line 63
    .line 64
    if-eqz v7, :cond_4

    .line 65
    .line 66
    if-ne v2, p1, :cond_4

    .line 67
    .line 68
    sget-object p1, Lbeu;->a:Lbeu;

    .line 69
    .line 70
    invoke-virtual {v0, p1}, Lbev;->C(Lbeu;)V

    .line 71
    .line 72
    .line 73
    invoke-virtual {p0, v0, v1}, Lbfh;->a(Lbew;I)I

    .line 74
    .line 75
    .line 76
    move-result p1

    .line 77
    invoke-virtual {v0, p1}, Lbev;->I(I)V

    .line 78
    .line 79
    .line 80
    iget-object p1, v0, Lbew;->h:Lbfn;

    .line 81
    .line 82
    iget-object p1, p1, Lbfn;->g:Lbfj;

    .line 83
    .line 84
    invoke-virtual {v0}, Lbev;->k()I

    .line 85
    .line 86
    .line 87
    move-result v7

    .line 88
    invoke-virtual {p1, v7}, Lbfi;->c(I)V

    .line 89
    .line 90
    .line 91
    goto :goto_2

    .line 92
    :cond_3
    if-eqz v7, :cond_4

    .line 93
    .line 94
    if-ne v4, p1, :cond_4

    .line 95
    .line 96
    sget-object p1, Lbeu;->a:Lbeu;

    .line 97
    .line 98
    invoke-virtual {v0, p1}, Lbev;->H(Lbeu;)V

    .line 99
    .line 100
    .line 101
    invoke-virtual {p0, v0, v3}, Lbfh;->a(Lbew;I)I

    .line 102
    .line 103
    .line 104
    move-result p1

    .line 105
    invoke-virtual {v0, p1}, Lbev;->B(I)V

    .line 106
    .line 107
    .line 108
    iget-object p1, v0, Lbew;->i:Lbfp;

    .line 109
    .line 110
    iget-object p1, p1, Lbfp;->g:Lbfj;

    .line 111
    .line 112
    invoke-virtual {v0}, Lbev;->i()I

    .line 113
    .line 114
    .line 115
    move-result v7

    .line 116
    invoke-virtual {p1, v7}, Lbfi;->c(I)V

    .line 117
    .line 118
    .line 119
    :cond_4
    :goto_2
    if-nez p2, :cond_6

    .line 120
    .line 121
    iget-object p1, v0, Lbew;->X:[Lbeu;

    .line 122
    .line 123
    aget-object p1, p1, v1

    .line 124
    .line 125
    sget-object v6, Lbeu;->a:Lbeu;

    .line 126
    .line 127
    if-eq p1, v6, :cond_5

    .line 128
    .line 129
    sget-object v6, Lbeu;->d:Lbeu;

    .line 130
    .line 131
    if-ne p1, v6, :cond_7

    .line 132
    .line 133
    :cond_5
    invoke-virtual {v0}, Lbev;->k()I

    .line 134
    .line 135
    .line 136
    move-result p1

    .line 137
    add-int/2addr p1, v5

    .line 138
    iget-object v6, v0, Lbew;->h:Lbfn;

    .line 139
    .line 140
    iget-object v6, v6, Lbfn;->k:Lbfi;

    .line 141
    .line 142
    invoke-virtual {v6, p1}, Lbfi;->c(I)V

    .line 143
    .line 144
    .line 145
    iget-object v6, v0, Lbew;->h:Lbfn;

    .line 146
    .line 147
    iget-object v6, v6, Lbfn;->g:Lbfj;

    .line 148
    .line 149
    sub-int/2addr p1, v5

    .line 150
    invoke-virtual {v6, p1}, Lbfi;->c(I)V

    .line 151
    .line 152
    .line 153
    goto :goto_3

    .line 154
    :cond_6
    iget-object p1, v0, Lbew;->X:[Lbeu;

    .line 155
    .line 156
    aget-object p1, p1, v3

    .line 157
    .line 158
    sget-object v5, Lbeu;->a:Lbeu;

    .line 159
    .line 160
    if-eq p1, v5, :cond_8

    .line 161
    .line 162
    sget-object v5, Lbeu;->d:Lbeu;

    .line 163
    .line 164
    if-eq p1, v5, :cond_8

    .line 165
    .line 166
    :cond_7
    move p1, v1

    .line 167
    goto :goto_4

    .line 168
    :cond_8
    invoke-virtual {v0}, Lbev;->i()I

    .line 169
    .line 170
    .line 171
    move-result p1

    .line 172
    add-int/2addr p1, v6

    .line 173
    iget-object v5, v0, Lbew;->i:Lbfp;

    .line 174
    .line 175
    iget-object v5, v5, Lbfp;->k:Lbfi;

    .line 176
    .line 177
    invoke-virtual {v5, p1}, Lbfi;->c(I)V

    .line 178
    .line 179
    .line 180
    iget-object v5, v0, Lbew;->i:Lbfp;

    .line 181
    .line 182
    iget-object v5, v5, Lbfp;->g:Lbfj;

    .line 183
    .line 184
    sub-int/2addr p1, v6

    .line 185
    invoke-virtual {v5, p1}, Lbfi;->c(I)V

    .line 186
    .line 187
    .line 188
    :goto_3
    move p1, v3

    .line 189
    :goto_4
    invoke-virtual {p0}, Lbfh;->c()V

    .line 190
    .line 191
    .line 192
    iget-object p0, p0, Lbfh;->e:Ljava/util/ArrayList;

    .line 193
    .line 194
    invoke-interface {p0}, Ljava/util/List;->size()I

    .line 195
    .line 196
    .line 197
    move-result v5

    .line 198
    move v6, v1

    .line 199
    :goto_5
    if-ge v6, v5, :cond_b

    .line 200
    .line 201
    invoke-interface {p0, v6}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 202
    .line 203
    .line 204
    move-result-object v7

    .line 205
    check-cast v7, Lbfr;

    .line 206
    .line 207
    iget v8, v7, Lbfr;->h:I

    .line 208
    .line 209
    if-ne v8, p2, :cond_a

    .line 210
    .line 211
    iget-object v8, v7, Lbfr;->d:Lbev;

    .line 212
    .line 213
    if-ne v8, v0, :cond_9

    .line 214
    .line 215
    iget-boolean v8, v7, Lbfr;->i:Z

    .line 216
    .line 217
    if-eqz v8, :cond_a

    .line 218
    .line 219
    :cond_9
    invoke-virtual {v7}, Lbfr;->c()V

    .line 220
    .line 221
    .line 222
    :cond_a
    add-int/lit8 v6, v6, 0x1

    .line 223
    .line 224
    goto :goto_5

    .line 225
    :cond_b
    invoke-interface {p0}, Ljava/util/List;->size()I

    .line 226
    .line 227
    .line 228
    move-result v5

    .line 229
    move v6, v1

    .line 230
    :goto_6
    if-ge v6, v5, :cond_e

    .line 231
    .line 232
    invoke-interface {p0, v6}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 233
    .line 234
    .line 235
    move-result-object v7

    .line 236
    check-cast v7, Lbfr;

    .line 237
    .line 238
    iget v8, v7, Lbfr;->h:I

    .line 239
    .line 240
    if-ne v8, p2, :cond_d

    .line 241
    .line 242
    if-nez p1, :cond_c

    .line 243
    .line 244
    iget-object v8, v7, Lbfr;->d:Lbev;

    .line 245
    .line 246
    if-eq v8, v0, :cond_d

    .line 247
    .line 248
    :cond_c
    iget-object v8, v7, Lbfr;->j:Lbfi;

    .line 249
    .line 250
    iget-boolean v8, v8, Lbfi;->i:Z

    .line 251
    .line 252
    if-eqz v8, :cond_f

    .line 253
    .line 254
    iget-object v8, v7, Lbfr;->k:Lbfi;

    .line 255
    .line 256
    iget-boolean v8, v8, Lbfi;->i:Z

    .line 257
    .line 258
    if-eqz v8, :cond_f

    .line 259
    .line 260
    instance-of v8, v7, Lbff;

    .line 261
    .line 262
    if-nez v8, :cond_d

    .line 263
    .line 264
    iget-object v7, v7, Lbfr;->g:Lbfj;

    .line 265
    .line 266
    iget-boolean v7, v7, Lbfj;->i:Z

    .line 267
    .line 268
    if-eqz v7, :cond_f

    .line 269
    .line 270
    :cond_d
    add-int/lit8 v6, v6, 0x1

    .line 271
    .line 272
    goto :goto_6

    .line 273
    :cond_e
    move v1, v3

    .line 274
    :cond_f
    invoke-virtual {v0, v2}, Lbev;->C(Lbeu;)V

    .line 275
    .line 276
    .line 277
    invoke-virtual {v0, v4}, Lbev;->H(Lbeu;)V

    .line 278
    .line 279
    .line 280
    return v1
.end method

.method public final Z(I)Z
    .locals 0

    .line 1
    iget p0, p0, Lbew;->aT:I

    .line 2
    .line 3
    and-int/2addr p0, p1

    .line 4
    if-ne p0, p1, :cond_0

    .line 5
    .line 6
    const/4 p0, 0x1

    .line 7
    goto :goto_0

    .line 8
    :cond_0
    const/4 p0, 0x0

    .line 9
    :goto_0
    return p0
.end method

.method final a(Lbev;I)V
    .locals 5

    .line 1
    const/4 v0, 0x1

    .line 2
    if-nez p2, :cond_1

    .line 3
    .line 4
    iget p2, p0, Lbew;->aP:I

    .line 5
    .line 6
    add-int/2addr p2, v0

    .line 7
    iget-object v1, p0, Lbew;->aS:[Lbes;

    .line 8
    .line 9
    array-length v2, v1

    .line 10
    if-lt p2, v2, :cond_0

    .line 11
    .line 12
    shl-int/2addr v2, v0

    .line 13
    invoke-static {v1, v2}, Ljava/util/Arrays;->copyOf([Ljava/lang/Object;I)[Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object p2

    .line 17
    move-object v1, p2

    .line 18
    check-cast v1, [Lbes;

    .line 19
    .line 20
    iput-object v1, p0, Lbew;->aS:[Lbes;

    .line 21
    .line 22
    :cond_0
    iget p2, p0, Lbew;->aP:I

    .line 23
    .line 24
    new-instance v2, Lbes;

    .line 25
    .line 26
    const/4 v3, 0x0

    .line 27
    iget-boolean v4, p0, Lbew;->c:Z

    .line 28
    .line 29
    invoke-direct {v2, p1, v3, v4}, Lbes;-><init>(Lbev;IZ)V

    .line 30
    .line 31
    .line 32
    aput-object v2, v1, p2

    .line 33
    .line 34
    add-int/2addr p2, v0

    .line 35
    iput p2, p0, Lbew;->aP:I

    .line 36
    .line 37
    goto :goto_0

    .line 38
    :cond_1
    iget p2, p0, Lbew;->aQ:I

    .line 39
    .line 40
    add-int/2addr p2, v0

    .line 41
    iget-object v1, p0, Lbew;->aR:[Lbes;

    .line 42
    .line 43
    array-length v2, v1

    .line 44
    if-lt p2, v2, :cond_2

    .line 45
    .line 46
    shl-int/2addr v2, v0

    .line 47
    invoke-static {v1, v2}, Ljava/util/Arrays;->copyOf([Ljava/lang/Object;I)[Ljava/lang/Object;

    .line 48
    .line 49
    .line 50
    move-result-object p2

    .line 51
    move-object v1, p2

    .line 52
    check-cast v1, [Lbes;

    .line 53
    .line 54
    iput-object v1, p0, Lbew;->aR:[Lbes;

    .line 55
    .line 56
    :cond_2
    iget p2, p0, Lbew;->aQ:I

    .line 57
    .line 58
    new-instance v2, Lbes;

    .line 59
    .line 60
    iget-boolean v3, p0, Lbew;->c:Z

    .line 61
    .line 62
    invoke-direct {v2, p1, v0, v3}, Lbes;-><init>(Lbev;IZ)V

    .line 63
    .line 64
    .line 65
    aput-object v2, v1, p2

    .line 66
    .line 67
    add-int/2addr p2, v0

    .line 68
    iput p2, p0, Lbew;->aQ:I

    .line 69
    .line 70
    :goto_0
    return-void
.end method

.method public final aa(Lbiu;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lbew;->bc:Lbiu;

    .line 2
    .line 3
    iget-object p0, p0, Lbew;->a:Lbfh;

    .line 4
    .line 5
    iput-object p1, p0, Lbfh;->g:Lbiu;

    .line 6
    .line 7
    return-void
.end method

.method public final d()V
    .locals 1

    .line 1
    iget-object p0, p0, Lbew;->a:Lbfh;

    .line 2
    .line 3
    const/4 v0, 0x1

    .line 4
    iput-boolean v0, p0, Lbfh;->b:Z

    .line 5
    .line 6
    return-void
.end method

.method public final w()V
    .locals 1

    .line 1
    iget-object v0, p0, Lbew;->d:Lbdu;

    .line 2
    .line 3
    invoke-virtual {v0}, Lbdu;->k()V

    .line 4
    .line 5
    .line 6
    const/4 v0, 0x0

    .line 7
    iput v0, p0, Lbew;->aN:I

    .line 8
    .line 9
    iput v0, p0, Lbew;->aO:I

    .line 10
    .line 11
    invoke-super {p0}, Lbfd;->w()V

    .line 12
    .line 13
    .line 14
    return-void
.end method
