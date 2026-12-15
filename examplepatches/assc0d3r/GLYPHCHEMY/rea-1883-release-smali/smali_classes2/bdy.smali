.class final Lbdy;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field private static final s:[D


# instance fields
.field a:[D

.field b:D

.field c:D

.field d:D

.field e:D

.field f:D

.field g:D

.field h:D

.field i:D

.field j:D

.field k:D

.field l:D

.field m:D

.field n:D

.field o:D

.field p:D

.field q:Z

.field r:Z


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const/16 v0, 0x5b

    .line 2
    .line 3
    new-array v0, v0, [D

    .line 4
    .line 5
    sput-object v0, Lbdy;->s:[D

    .line 6
    .line 7
    return-void
.end method

.method public constructor <init>(IDDDDDD)V
    .locals 21

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move/from16 v1, p1

    .line 4
    .line 5
    move-wide/from16 v2, p2

    .line 6
    .line 7
    move-wide/from16 v4, p4

    .line 8
    .line 9
    move-wide/from16 v8, p8

    .line 10
    .line 11
    move-wide/from16 v10, p10

    .line 12
    .line 13
    move-wide/from16 v12, p12

    .line 14
    .line 15
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 16
    .line 17
    .line 18
    const/4 v14, 0x0

    .line 19
    iput-boolean v14, v0, Lbdy;->r:Z

    .line 20
    .line 21
    sub-double v14, v12, v8

    .line 22
    .line 23
    const-wide/16 v17, 0x0

    .line 24
    .line 25
    move-wide/from16 v19, v14

    .line 26
    .line 27
    const/4 v14, 0x1

    .line 28
    if-eq v1, v14, :cond_3

    .line 29
    .line 30
    const/4 v15, 0x4

    .line 31
    if-eq v1, v15, :cond_1

    .line 32
    .line 33
    const/4 v15, 0x5

    .line 34
    if-eq v1, v15, :cond_0

    .line 35
    .line 36
    const/4 v15, 0x0

    .line 37
    iput-boolean v15, v0, Lbdy;->q:Z

    .line 38
    .line 39
    goto :goto_1

    .line 40
    :cond_0
    cmpg-double v16, v19, v17

    .line 41
    .line 42
    ushr-int/lit8 v15, v16, 0x1f

    .line 43
    .line 44
    goto :goto_0

    .line 45
    :cond_1
    cmpl-double v15, v19, v17

    .line 46
    .line 47
    if-lez v15, :cond_2

    .line 48
    .line 49
    move v15, v14

    .line 50
    goto :goto_0

    .line 51
    :cond_2
    const/4 v15, 0x0

    .line 52
    :goto_0
    iput-boolean v15, v0, Lbdy;->q:Z

    .line 53
    .line 54
    goto :goto_1

    .line 55
    :cond_3
    iput-boolean v14, v0, Lbdy;->q:Z

    .line 56
    .line 57
    :goto_1
    iput-wide v2, v0, Lbdy;->c:D

    .line 58
    .line 59
    iput-wide v4, v0, Lbdy;->d:D

    .line 60
    .line 61
    const-wide/high16 v15, 0x3ff0000000000000L    # 1.0

    .line 62
    .line 63
    sub-double v2, v4, v2

    .line 64
    .line 65
    div-double v2, v15, v2

    .line 66
    .line 67
    iput-wide v2, v0, Lbdy;->i:D

    .line 68
    .line 69
    const/4 v2, 0x3

    .line 70
    if-ne v1, v2, :cond_4

    .line 71
    .line 72
    iput-boolean v14, v0, Lbdy;->r:Z

    .line 73
    .line 74
    move v1, v14

    .line 75
    goto :goto_2

    .line 76
    :cond_4
    const/4 v1, 0x0

    .line 77
    :goto_2
    sub-double v2, v10, p6

    .line 78
    .line 79
    if-nez v1, :cond_f

    .line 80
    .line 81
    invoke-static {v2, v3}, Ljava/lang/Math;->abs(D)D

    .line 82
    .line 83
    .line 84
    move-result-wide v4

    .line 85
    const-wide v15, 0x3f50624dd2f1a9fcL    # 0.001

    .line 86
    .line 87
    .line 88
    .line 89
    .line 90
    cmpg-double v1, v4, v15

    .line 91
    .line 92
    if-ltz v1, :cond_f

    .line 93
    .line 94
    invoke-static/range {v19 .. v20}, Ljava/lang/Math;->abs(D)D

    .line 95
    .line 96
    .line 97
    move-result-wide v4

    .line 98
    cmpg-double v1, v4, v15

    .line 99
    .line 100
    if-ltz v1, :cond_f

    .line 101
    .line 102
    const/16 v1, 0x65

    .line 103
    .line 104
    new-array v4, v1, [D

    .line 105
    .line 106
    iput-object v4, v0, Lbdy;->a:[D

    .line 107
    .line 108
    iget-boolean v4, v0, Lbdy;->q:Z

    .line 109
    .line 110
    if-eq v14, v4, :cond_5

    .line 111
    .line 112
    move v15, v14

    .line 113
    goto :goto_3

    .line 114
    :cond_5
    const/4 v15, -0x1

    .line 115
    :goto_3
    int-to-double v5, v15

    .line 116
    mul-double/2addr v5, v2

    .line 117
    iput-wide v5, v0, Lbdy;->j:D

    .line 118
    .line 119
    if-eq v14, v4, :cond_6

    .line 120
    .line 121
    const/4 v5, -0x1

    .line 122
    goto :goto_4

    .line 123
    :cond_6
    move v5, v14

    .line 124
    :goto_4
    int-to-double v5, v5

    .line 125
    mul-double v5, v5, v19

    .line 126
    .line 127
    iput-wide v5, v0, Lbdy;->k:D

    .line 128
    .line 129
    if-eq v14, v4, :cond_7

    .line 130
    .line 131
    move-wide/from16 v10, p6

    .line 132
    .line 133
    :cond_7
    iput-wide v10, v0, Lbdy;->l:D

    .line 134
    .line 135
    if-eq v14, v4, :cond_8

    .line 136
    .line 137
    move-wide v4, v12

    .line 138
    goto :goto_5

    .line 139
    :cond_8
    move-wide v4, v8

    .line 140
    :goto_5
    iput-wide v4, v0, Lbdy;->m:D

    .line 141
    .line 142
    sub-double v4, v8, v12

    .line 143
    .line 144
    move-wide/from16 v7, v17

    .line 145
    .line 146
    move-wide v9, v7

    .line 147
    move-wide v11, v9

    .line 148
    const/4 v6, 0x0

    .line 149
    :goto_6
    const/16 v13, 0x5b

    .line 150
    .line 151
    const-wide p2, 0x4056800000000000L    # 90.0

    .line 152
    .line 153
    .line 154
    .line 155
    .line 156
    if-ge v6, v13, :cond_a

    .line 157
    .line 158
    int-to-double v14, v6

    .line 159
    mul-double v14, v14, p2

    .line 160
    .line 161
    div-double v14, v14, p2

    .line 162
    .line 163
    invoke-static {v14, v15}, Ljava/lang/Math;->toRadians(D)D

    .line 164
    .line 165
    .line 166
    move-result-wide v13

    .line 167
    invoke-static {v13, v14}, Ljava/lang/Math;->sin(D)D

    .line 168
    .line 169
    .line 170
    move-result-wide v15

    .line 171
    invoke-static {v13, v14}, Ljava/lang/Math;->cos(D)D

    .line 172
    .line 173
    .line 174
    move-result-wide v13

    .line 175
    mul-double/2addr v15, v2

    .line 176
    mul-double/2addr v13, v4

    .line 177
    if-lez v6, :cond_9

    .line 178
    .line 179
    sub-double v9, v15, v9

    .line 180
    .line 181
    sub-double v11, v13, v11

    .line 182
    .line 183
    invoke-static {v9, v10, v11, v12}, Ljava/lang/Math;->hypot(DD)D

    .line 184
    .line 185
    .line 186
    move-result-wide v9

    .line 187
    add-double/2addr v7, v9

    .line 188
    sget-object v9, Lbdy;->s:[D

    .line 189
    .line 190
    aput-wide v7, v9, v6

    .line 191
    .line 192
    :cond_9
    add-int/lit8 v6, v6, 0x1

    .line 193
    .line 194
    move-wide v11, v13

    .line 195
    move-wide v9, v15

    .line 196
    goto :goto_6

    .line 197
    :cond_a
    iput-wide v7, v0, Lbdy;->b:D

    .line 198
    .line 199
    const/4 v2, 0x0

    .line 200
    :goto_7
    sget-object v3, Lbdy;->s:[D

    .line 201
    .line 202
    if-ge v2, v13, :cond_b

    .line 203
    .line 204
    aget-wide v4, v3, v2

    .line 205
    .line 206
    div-double/2addr v4, v7

    .line 207
    aput-wide v4, v3, v2

    .line 208
    .line 209
    add-int/lit8 v2, v2, 0x1

    .line 210
    .line 211
    goto :goto_7

    .line 212
    :cond_b
    const/4 v14, 0x0

    .line 213
    :goto_8
    iget-object v2, v0, Lbdy;->a:[D

    .line 214
    .line 215
    array-length v2, v2

    .line 216
    if-ge v14, v1, :cond_e

    .line 217
    .line 218
    int-to-double v4, v14

    .line 219
    const-wide/high16 v6, 0x4059000000000000L    # 100.0

    .line 220
    .line 221
    div-double/2addr v4, v6

    .line 222
    invoke-static {v3, v4, v5}, Ljava/util/Arrays;->binarySearch([DD)I

    .line 223
    .line 224
    .line 225
    move-result v2

    .line 226
    if-ltz v2, :cond_c

    .line 227
    .line 228
    iget-object v4, v0, Lbdy;->a:[D

    .line 229
    .line 230
    int-to-double v5, v2

    .line 231
    div-double v5, v5, p2

    .line 232
    .line 233
    aput-wide v5, v4, v14

    .line 234
    .line 235
    goto :goto_9

    .line 236
    :cond_c
    const/4 v6, -0x1

    .line 237
    if-ne v2, v6, :cond_d

    .line 238
    .line 239
    iget-object v2, v0, Lbdy;->a:[D

    .line 240
    .line 241
    aput-wide v17, v2, v14

    .line 242
    .line 243
    goto :goto_9

    .line 244
    :cond_d
    neg-int v2, v2

    .line 245
    add-int/lit8 v7, v2, -0x1

    .line 246
    .line 247
    add-int/lit8 v2, v2, -0x2

    .line 248
    .line 249
    aget-wide v8, v3, v2

    .line 250
    .line 251
    sub-double/2addr v4, v8

    .line 252
    aget-wide v10, v3, v7

    .line 253
    .line 254
    sub-double/2addr v10, v8

    .line 255
    int-to-double v7, v2

    .line 256
    div-double/2addr v4, v10

    .line 257
    add-double/2addr v7, v4

    .line 258
    div-double v7, v7, p2

    .line 259
    .line 260
    iget-object v2, v0, Lbdy;->a:[D

    .line 261
    .line 262
    aput-wide v7, v2, v14

    .line 263
    .line 264
    :goto_9
    add-int/lit8 v14, v14, 0x1

    .line 265
    .line 266
    goto :goto_8

    .line 267
    :cond_e
    iget-wide v1, v0, Lbdy;->b:D

    .line 268
    .line 269
    iget-wide v3, v0, Lbdy;->i:D

    .line 270
    .line 271
    mul-double/2addr v1, v3

    .line 272
    iput-wide v1, v0, Lbdy;->n:D

    .line 273
    .line 274
    goto :goto_a

    .line 275
    :cond_f
    iput-boolean v14, v0, Lbdy;->r:Z

    .line 276
    .line 277
    move-wide/from16 v6, p6

    .line 278
    .line 279
    iput-wide v6, v0, Lbdy;->e:D

    .line 280
    .line 281
    iput-wide v10, v0, Lbdy;->f:D

    .line 282
    .line 283
    iput-wide v8, v0, Lbdy;->g:D

    .line 284
    .line 285
    iput-wide v12, v0, Lbdy;->h:D

    .line 286
    .line 287
    move-wide/from16 v4, v19

    .line 288
    .line 289
    invoke-static {v4, v5, v2, v3}, Ljava/lang/Math;->hypot(DD)D

    .line 290
    .line 291
    .line 292
    move-result-wide v6

    .line 293
    iput-wide v6, v0, Lbdy;->b:D

    .line 294
    .line 295
    iget-wide v8, v0, Lbdy;->i:D

    .line 296
    .line 297
    mul-double/2addr v6, v8

    .line 298
    iput-wide v6, v0, Lbdy;->n:D

    .line 299
    .line 300
    iget-wide v6, v0, Lbdy;->d:D

    .line 301
    .line 302
    iget-wide v8, v0, Lbdy;->c:D

    .line 303
    .line 304
    sub-double/2addr v6, v8

    .line 305
    div-double/2addr v2, v6

    .line 306
    iput-wide v2, v0, Lbdy;->l:D

    .line 307
    .line 308
    div-double v14, v4, v6

    .line 309
    .line 310
    iput-wide v14, v0, Lbdy;->m:D

    .line 311
    .line 312
    :goto_a
    return-void
.end method


# virtual methods
.method final a()D
    .locals 6

    .line 1
    iget-wide v0, p0, Lbdy;->j:D

    .line 2
    .line 3
    iget-wide v2, p0, Lbdy;->p:D

    .line 4
    .line 5
    mul-double/2addr v0, v2

    .line 6
    iget-wide v2, p0, Lbdy;->k:D

    .line 7
    .line 8
    neg-double v2, v2

    .line 9
    iget-wide v4, p0, Lbdy;->o:D

    .line 10
    .line 11
    mul-double/2addr v2, v4

    .line 12
    iget-wide v4, p0, Lbdy;->n:D

    .line 13
    .line 14
    invoke-static {v0, v1, v2, v3}, Ljava/lang/Math;->hypot(DD)D

    .line 15
    .line 16
    .line 17
    move-result-wide v2

    .line 18
    div-double/2addr v4, v2

    .line 19
    iget-boolean p0, p0, Lbdy;->q:Z

    .line 20
    .line 21
    if-eqz p0, :cond_0

    .line 22
    .line 23
    neg-double v0, v0

    .line 24
    :cond_0
    mul-double/2addr v0, v4

    .line 25
    return-wide v0
.end method

.method final b()D
    .locals 6

    .line 1
    iget-wide v0, p0, Lbdy;->j:D

    .line 2
    .line 3
    iget-wide v2, p0, Lbdy;->p:D

    .line 4
    .line 5
    mul-double/2addr v0, v2

    .line 6
    iget-wide v2, p0, Lbdy;->k:D

    .line 7
    .line 8
    neg-double v2, v2

    .line 9
    iget-wide v4, p0, Lbdy;->o:D

    .line 10
    .line 11
    mul-double/2addr v2, v4

    .line 12
    iget-wide v4, p0, Lbdy;->n:D

    .line 13
    .line 14
    invoke-static {v0, v1, v2, v3}, Ljava/lang/Math;->hypot(DD)D

    .line 15
    .line 16
    .line 17
    move-result-wide v0

    .line 18
    div-double/2addr v4, v0

    .line 19
    iget-boolean p0, p0, Lbdy;->q:Z

    .line 20
    .line 21
    if-eqz p0, :cond_0

    .line 22
    .line 23
    neg-double v0, v2

    .line 24
    mul-double/2addr v0, v4

    .line 25
    goto :goto_0

    .line 26
    :cond_0
    mul-double v0, v2, v4

    .line 27
    .line 28
    :goto_0
    return-wide v0
.end method

.method public final c(D)D
    .locals 4

    .line 1
    iget-wide v0, p0, Lbdy;->c:D

    .line 2
    .line 3
    sub-double/2addr p1, v0

    .line 4
    iget-wide v0, p0, Lbdy;->i:D

    .line 5
    .line 6
    mul-double/2addr p1, v0

    .line 7
    iget-wide v0, p0, Lbdy;->e:D

    .line 8
    .line 9
    iget-wide v2, p0, Lbdy;->f:D

    .line 10
    .line 11
    sub-double/2addr v2, v0

    .line 12
    mul-double/2addr p1, v2

    .line 13
    add-double/2addr v0, p1

    .line 14
    return-wide v0
.end method

.method public final d(D)D
    .locals 4

    .line 1
    iget-wide v0, p0, Lbdy;->c:D

    .line 2
    .line 3
    sub-double/2addr p1, v0

    .line 4
    iget-wide v0, p0, Lbdy;->i:D

    .line 5
    .line 6
    mul-double/2addr p1, v0

    .line 7
    iget-wide v0, p0, Lbdy;->g:D

    .line 8
    .line 9
    iget-wide v2, p0, Lbdy;->h:D

    .line 10
    .line 11
    sub-double/2addr v2, v0

    .line 12
    mul-double/2addr p1, v2

    .line 13
    add-double/2addr v0, p1

    .line 14
    return-wide v0
.end method

.method final e()D
    .locals 6

    .line 1
    iget-wide v0, p0, Lbdy;->l:D

    .line 2
    .line 3
    iget-wide v2, p0, Lbdy;->j:D

    .line 4
    .line 5
    iget-wide v4, p0, Lbdy;->o:D

    .line 6
    .line 7
    mul-double/2addr v2, v4

    .line 8
    add-double/2addr v0, v2

    .line 9
    return-wide v0
.end method

.method final f()D
    .locals 6

    .line 1
    iget-wide v0, p0, Lbdy;->m:D

    .line 2
    .line 3
    iget-wide v2, p0, Lbdy;->k:D

    .line 4
    .line 5
    iget-wide v4, p0, Lbdy;->p:D

    .line 6
    .line 7
    mul-double/2addr v2, v4

    .line 8
    add-double/2addr v0, v2

    .line 9
    return-wide v0
.end method

.method final g(D)V
    .locals 6

    .line 1
    iget-boolean v0, p0, Lbdy;->q:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-wide v0, p0, Lbdy;->d:D

    .line 6
    .line 7
    sub-double/2addr v0, p1

    .line 8
    goto :goto_0

    .line 9
    :cond_0
    iget-wide v0, p0, Lbdy;->c:D

    .line 10
    .line 11
    sub-double v0, p1, v0

    .line 12
    .line 13
    :goto_0
    iget-wide p1, p0, Lbdy;->i:D

    .line 14
    .line 15
    mul-double/2addr v0, p1

    .line 16
    const-wide/16 p1, 0x0

    .line 17
    .line 18
    cmpg-double v2, v0, p1

    .line 19
    .line 20
    if-lez v2, :cond_1

    .line 21
    .line 22
    const-wide/high16 p1, 0x3ff0000000000000L    # 1.0

    .line 23
    .line 24
    cmpl-double v2, v0, p1

    .line 25
    .line 26
    if-gez v2, :cond_1

    .line 27
    .line 28
    iget-object p1, p0, Lbdy;->a:[D

    .line 29
    .line 30
    array-length p2, p1

    .line 31
    const-wide/high16 v2, 0x4059000000000000L    # 100.0

    .line 32
    .line 33
    mul-double/2addr v0, v2

    .line 34
    double-to-int p2, v0

    .line 35
    aget-wide v2, p1, p2

    .line 36
    .line 37
    add-int/lit8 v4, p2, 0x1

    .line 38
    .line 39
    aget-wide v4, p1, v4

    .line 40
    .line 41
    sub-double/2addr v4, v2

    .line 42
    int-to-double p1, p2

    .line 43
    sub-double/2addr v0, p1

    .line 44
    mul-double/2addr v0, v4

    .line 45
    add-double p1, v2, v0

    .line 46
    .line 47
    :cond_1
    const-wide v0, 0x3ff921fb54442d18L    # 1.5707963267948966

    .line 48
    .line 49
    .line 50
    .line 51
    .line 52
    mul-double/2addr p1, v0

    .line 53
    invoke-static {p1, p2}, Ljava/lang/Math;->sin(D)D

    .line 54
    .line 55
    .line 56
    move-result-wide v0

    .line 57
    iput-wide v0, p0, Lbdy;->o:D

    .line 58
    .line 59
    invoke-static {p1, p2}, Ljava/lang/Math;->cos(D)D

    .line 60
    .line 61
    .line 62
    move-result-wide p1

    .line 63
    iput-wide p1, p0, Lbdy;->p:D

    .line 64
    .line 65
    return-void
.end method
