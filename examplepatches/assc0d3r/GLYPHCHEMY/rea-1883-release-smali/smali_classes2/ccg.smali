.class public final Lccg;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public a:Lccl;

.field public final b:Lccl;

.field public final c:Lccl;

.field public final d:Lccl;

.field public e:Lccl;

.field public f:Lccl;

.field private g:Lccl;

.field private final h:Lccl;

.field private final i:Lccl;

.field private final j:Lccl;

.field private final k:Lccl;

.field private final l:Lccl;

.field private final m:Lccl;

.field private final n:Lccl;

.field private final o:Lccl;


# direct methods
.method public constructor <init>()V
    .locals 3

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Lccl;

    .line 5
    .line 6
    const/4 v1, 0x4

    .line 7
    const/4 v2, 0x1

    .line 8
    invoke-direct {v0, v1, v2}, Lccl;-><init>(II)V

    .line 9
    .line 10
    .line 11
    iput-object v0, p0, Lccg;->a:Lccl;

    .line 12
    .line 13
    invoke-static {v1}, Lccl;->b(I)Lccl;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    iput-object v0, p0, Lccg;->b:Lccl;

    .line 18
    .line 19
    invoke-static {v1}, Lccl;->b(I)Lccl;

    .line 20
    .line 21
    .line 22
    move-result-object v0

    .line 23
    iput-object v0, p0, Lccg;->c:Lccl;

    .line 24
    .line 25
    invoke-static {v2}, Lccl;->b(I)Lccl;

    .line 26
    .line 27
    .line 28
    move-result-object v0

    .line 29
    iput-object v0, p0, Lccg;->d:Lccl;

    .line 30
    .line 31
    new-instance v0, Lccl;

    .line 32
    .line 33
    invoke-direct {v0, v1, v1}, Lccl;-><init>(II)V

    .line 34
    .line 35
    .line 36
    iput-object v0, p0, Lccg;->e:Lccl;

    .line 37
    .line 38
    new-instance v0, Lccl;

    .line 39
    .line 40
    invoke-direct {v0, v2, v1}, Lccl;-><init>(II)V

    .line 41
    .line 42
    .line 43
    iput-object v0, p0, Lccg;->f:Lccl;

    .line 44
    .line 45
    new-instance v0, Lccl;

    .line 46
    .line 47
    invoke-direct {v0, v1, v2}, Lccl;-><init>(II)V

    .line 48
    .line 49
    .line 50
    iput-object v0, p0, Lccg;->j:Lccl;

    .line 51
    .line 52
    new-instance v0, Lccl;

    .line 53
    .line 54
    invoke-direct {v0, v1, v2}, Lccl;-><init>(II)V

    .line 55
    .line 56
    .line 57
    iput-object v0, p0, Lccg;->k:Lccl;

    .line 58
    .line 59
    new-instance v0, Lccl;

    .line 60
    .line 61
    invoke-direct {v0, v1, v2}, Lccl;-><init>(II)V

    .line 62
    .line 63
    .line 64
    iput-object v0, p0, Lccg;->g:Lccl;

    .line 65
    .line 66
    new-instance v0, Lccl;

    .line 67
    .line 68
    invoke-direct {v0, v1, v1}, Lccl;-><init>(II)V

    .line 69
    .line 70
    .line 71
    iput-object v0, p0, Lccg;->h:Lccl;

    .line 72
    .line 73
    new-instance v0, Lccl;

    .line 74
    .line 75
    invoke-direct {v0, v1, v1}, Lccl;-><init>(II)V

    .line 76
    .line 77
    .line 78
    iput-object v0, p0, Lccg;->i:Lccl;

    .line 79
    .line 80
    new-instance v0, Lccl;

    .line 81
    .line 82
    invoke-direct {v0, v2, v2}, Lccl;-><init>(II)V

    .line 83
    .line 84
    .line 85
    iput-object v0, p0, Lccg;->l:Lccl;

    .line 86
    .line 87
    new-instance v0, Lccl;

    .line 88
    .line 89
    invoke-direct {v0, v2, v1}, Lccl;-><init>(II)V

    .line 90
    .line 91
    .line 92
    iput-object v0, p0, Lccg;->m:Lccl;

    .line 93
    .line 94
    new-instance v0, Lccl;

    .line 95
    .line 96
    invoke-direct {v0, v2, v2}, Lccl;-><init>(II)V

    .line 97
    .line 98
    .line 99
    iput-object v0, p0, Lccg;->n:Lccl;

    .line 100
    .line 101
    new-instance v0, Lccl;

    .line 102
    .line 103
    const/4 v1, 0x2

    .line 104
    invoke-direct {v0, v2, v1}, Lccl;-><init>(II)V

    .line 105
    .line 106
    .line 107
    iput-object v0, p0, Lccg;->o:Lccl;

    .line 108
    .line 109
    return-void
.end method


# virtual methods
.method public final a()V
    .locals 3

    .line 1
    iget-object v0, p0, Lccg;->a:Lccl;

    .line 2
    .line 3
    iget-object v1, p0, Lccg;->e:Lccl;

    .line 4
    .line 5
    iget-object v2, p0, Lccg;->g:Lccl;

    .line 6
    .line 7
    invoke-virtual {v1, v0, v2}, Lccl;->f(Lccl;Lccl;)V

    .line 8
    .line 9
    .line 10
    iput-object v2, p0, Lccg;->a:Lccl;

    .line 11
    .line 12
    iput-object v0, p0, Lccg;->g:Lccl;

    .line 13
    .line 14
    iget-object v0, p0, Lccg;->e:Lccl;

    .line 15
    .line 16
    iget-object v1, p0, Lccg;->b:Lccl;

    .line 17
    .line 18
    iget-object v2, p0, Lccg;->h:Lccl;

    .line 19
    .line 20
    invoke-virtual {v0, v1, v2}, Lccl;->f(Lccl;Lccl;)V

    .line 21
    .line 22
    .line 23
    iget-object v0, p0, Lccg;->e:Lccl;

    .line 24
    .line 25
    invoke-virtual {v2, v0, v1}, Lccl;->g(Lccl;Lccl;)V

    .line 26
    .line 27
    .line 28
    iget-object p0, p0, Lccg;->c:Lccl;

    .line 29
    .line 30
    invoke-virtual {v1, p0}, Lccl;->i(Lccl;)V

    .line 31
    .line 32
    .line 33
    return-void
.end method

.method public final b()V
    .locals 3

    .line 1
    iget-object v0, p0, Lccg;->a:Lccl;

    .line 2
    .line 3
    iget-object v0, v0, Lccl;->c:[D

    .line 4
    .line 5
    const-wide/16 v1, 0x0

    .line 6
    .line 7
    invoke-static {v0, v1, v2}, Ljava/util/Arrays;->fill([DD)V

    .line 8
    .line 9
    .line 10
    iget-object p0, p0, Lccg;->b:Lccl;

    .line 11
    .line 12
    invoke-static {p0}, Lccl;->e(Lccl;)V

    .line 13
    .line 14
    .line 15
    return-void
.end method

.method public final c(Lccl;)V
    .locals 21

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    iget-object v2, v0, Lccg;->f:Lccl;

    .line 6
    .line 7
    iget-object v3, v0, Lccg;->a:Lccl;

    .line 8
    .line 9
    iget-object v4, v0, Lccg;->l:Lccl;

    .line 10
    .line 11
    invoke-virtual {v2, v3, v4}, Lccl;->f(Lccl;Lccl;)V

    .line 12
    .line 13
    .line 14
    invoke-virtual {v1, v4}, Lccl;->h(Lccl;)V

    .line 15
    .line 16
    .line 17
    iget-object v2, v0, Lccg;->f:Lccl;

    .line 18
    .line 19
    iget-object v3, v0, Lccg;->b:Lccl;

    .line 20
    .line 21
    iget-object v4, v0, Lccg;->m:Lccl;

    .line 22
    .line 23
    invoke-virtual {v2, v3, v4}, Lccl;->f(Lccl;Lccl;)V

    .line 24
    .line 25
    .line 26
    iget-object v2, v0, Lccg;->f:Lccl;

    .line 27
    .line 28
    iget-object v5, v0, Lccg;->n:Lccl;

    .line 29
    .line 30
    invoke-virtual {v4, v2, v5}, Lccl;->g(Lccl;Lccl;)V

    .line 31
    .line 32
    .line 33
    iget-object v2, v0, Lccg;->d:Lccl;

    .line 34
    .line 35
    invoke-virtual {v5, v2}, Lccl;->i(Lccl;)V

    .line 36
    .line 37
    .line 38
    iget v2, v5, Lccl;->a:I

    .line 39
    .line 40
    iget v4, v5, Lccl;->b:I

    .line 41
    .line 42
    const/4 v7, 0x1

    .line 43
    if-ne v2, v4, :cond_11

    .line 44
    .line 45
    iget-object v8, v0, Lccg;->o:Lccl;

    .line 46
    .line 47
    iget v9, v8, Lccl;->a:I

    .line 48
    .line 49
    if-ne v9, v2, :cond_10

    .line 50
    .line 51
    iget v9, v8, Lccl;->b:I

    .line 52
    .line 53
    shl-int/lit8 v10, v4, 0x1

    .line 54
    .line 55
    if-ne v9, v10, :cond_10

    .line 56
    .line 57
    const/4 v7, 0x0

    .line 58
    :goto_0
    if-ge v7, v2, :cond_2

    .line 59
    .line 60
    const/4 v12, 0x0

    .line 61
    :goto_1
    if-ge v12, v4, :cond_1

    .line 62
    .line 63
    invoke-virtual {v5, v7, v12}, Lccl;->a(II)D

    .line 64
    .line 65
    .line 66
    move-result-wide v13

    .line 67
    invoke-virtual {v8, v7, v12, v13, v14}, Lccl;->d(IID)V

    .line 68
    .line 69
    .line 70
    if-ne v7, v12, :cond_0

    .line 71
    .line 72
    const-wide/high16 v13, 0x3ff0000000000000L    # 1.0

    .line 73
    .line 74
    goto :goto_2

    .line 75
    :cond_0
    const-wide/16 v13, 0x0

    .line 76
    .line 77
    :goto_2
    add-int v15, v4, v12

    .line 78
    .line 79
    invoke-virtual {v8, v7, v15, v13, v14}, Lccl;->d(IID)V

    .line 80
    .line 81
    .line 82
    add-int/lit8 v12, v12, 0x1

    .line 83
    .line 84
    goto :goto_1

    .line 85
    :cond_1
    add-int/lit8 v7, v7, 0x1

    .line 86
    .line 87
    goto :goto_0

    .line 88
    :cond_2
    const/4 v7, 0x0

    .line 89
    :goto_3
    if-ge v7, v2, :cond_a

    .line 90
    .line 91
    invoke-virtual {v8, v7, v7}, Lccl;->a(II)D

    .line 92
    .line 93
    .line 94
    move-result-wide v12

    .line 95
    invoke-static {v12, v13}, Ljava/lang/Math;->abs(D)D

    .line 96
    .line 97
    .line 98
    move-result-wide v12

    .line 99
    add-int/lit8 v14, v7, 0x1

    .line 100
    .line 101
    move v6, v7

    .line 102
    move v15, v14

    .line 103
    const/16 v16, 0x0

    .line 104
    .line 105
    :goto_4
    if-ge v15, v2, :cond_4

    .line 106
    .line 107
    invoke-virtual {v8, v15, v7}, Lccl;->a(II)D

    .line 108
    .line 109
    .line 110
    move-result-wide v17

    .line 111
    invoke-static/range {v17 .. v18}, Ljava/lang/Math;->abs(D)D

    .line 112
    .line 113
    .line 114
    move-result-wide v17

    .line 115
    cmpl-double v19, v17, v12

    .line 116
    .line 117
    if-lez v19, :cond_3

    .line 118
    .line 119
    move v6, v15

    .line 120
    move-wide/from16 v12, v17

    .line 121
    .line 122
    :cond_3
    add-int/lit8 v15, v15, 0x1

    .line 123
    .line 124
    goto :goto_4

    .line 125
    :cond_4
    if-eq v6, v7, :cond_5

    .line 126
    .line 127
    move/from16 v12, v16

    .line 128
    .line 129
    :goto_5
    if-ge v12, v9, :cond_5

    .line 130
    .line 131
    invoke-virtual {v8, v7, v12}, Lccl;->a(II)D

    .line 132
    .line 133
    .line 134
    move-result-wide v10

    .line 135
    move v15, v14

    .line 136
    invoke-virtual {v8, v6, v12}, Lccl;->a(II)D

    .line 137
    .line 138
    .line 139
    move-result-wide v13

    .line 140
    invoke-virtual {v8, v7, v12, v13, v14}, Lccl;->d(IID)V

    .line 141
    .line 142
    .line 143
    invoke-virtual {v8, v6, v12, v10, v11}, Lccl;->d(IID)V

    .line 144
    .line 145
    .line 146
    add-int/lit8 v12, v12, 0x1

    .line 147
    .line 148
    move v14, v15

    .line 149
    goto :goto_5

    .line 150
    :cond_5
    move v15, v14

    .line 151
    const-wide/16 v17, 0x0

    .line 152
    .line 153
    invoke-virtual {v8, v7, v7}, Lccl;->a(II)D

    .line 154
    .line 155
    .line 156
    move-result-wide v10

    .line 157
    cmpl-double v6, v10, v17

    .line 158
    .line 159
    if-eqz v6, :cond_9

    .line 160
    .line 161
    move/from16 v6, v16

    .line 162
    .line 163
    :goto_6
    if-ge v6, v9, :cond_6

    .line 164
    .line 165
    invoke-virtual {v8, v7, v6}, Lccl;->a(II)D

    .line 166
    .line 167
    .line 168
    move-result-wide v12

    .line 169
    div-double/2addr v12, v10

    .line 170
    invoke-virtual {v8, v7, v6, v12, v13}, Lccl;->d(IID)V

    .line 171
    .line 172
    .line 173
    add-int/lit8 v6, v6, 0x1

    .line 174
    .line 175
    goto :goto_6

    .line 176
    :cond_6
    move v6, v15

    .line 177
    :goto_7
    if-ge v6, v2, :cond_8

    .line 178
    .line 179
    invoke-virtual {v8, v6, v7}, Lccl;->a(II)D

    .line 180
    .line 181
    .line 182
    move-result-wide v10

    .line 183
    move/from16 v12, v16

    .line 184
    .line 185
    :goto_8
    if-ge v12, v9, :cond_7

    .line 186
    .line 187
    invoke-virtual {v8, v6, v12}, Lccl;->a(II)D

    .line 188
    .line 189
    .line 190
    move-result-wide v13

    .line 191
    invoke-virtual {v8, v7, v12}, Lccl;->a(II)D

    .line 192
    .line 193
    .line 194
    move-result-wide v19

    .line 195
    mul-double v19, v19, v10

    .line 196
    .line 197
    sub-double v13, v13, v19

    .line 198
    .line 199
    invoke-virtual {v8, v6, v12, v13, v14}, Lccl;->d(IID)V

    .line 200
    .line 201
    .line 202
    add-int/lit8 v12, v12, 0x1

    .line 203
    .line 204
    goto :goto_8

    .line 205
    :cond_7
    add-int/lit8 v6, v6, 0x1

    .line 206
    .line 207
    goto :goto_7

    .line 208
    :cond_8
    move v7, v15

    .line 209
    goto :goto_3

    .line 210
    :cond_9
    new-instance v0, Ljava/lang/ArithmeticException;

    .line 211
    .line 212
    const-string v1, "Singular matrix"

    .line 213
    .line 214
    invoke-direct {v0, v1}, Ljava/lang/ArithmeticException;-><init>(Ljava/lang/String;)V

    .line 215
    .line 216
    .line 217
    throw v0

    .line 218
    :cond_a
    const/16 v16, 0x0

    .line 219
    .line 220
    add-int/lit8 v6, v2, -0x1

    .line 221
    .line 222
    :goto_9
    if-ltz v6, :cond_d

    .line 223
    .line 224
    move/from16 v7, v16

    .line 225
    .line 226
    :goto_a
    if-ge v7, v6, :cond_c

    .line 227
    .line 228
    invoke-virtual {v8, v7, v6}, Lccl;->a(II)D

    .line 229
    .line 230
    .line 231
    move-result-wide v10

    .line 232
    move/from16 v12, v16

    .line 233
    .line 234
    :goto_b
    if-ge v12, v9, :cond_b

    .line 235
    .line 236
    invoke-virtual {v8, v7, v12}, Lccl;->a(II)D

    .line 237
    .line 238
    .line 239
    move-result-wide v13

    .line 240
    invoke-virtual {v8, v6, v12}, Lccl;->a(II)D

    .line 241
    .line 242
    .line 243
    move-result-wide v17

    .line 244
    mul-double v17, v17, v10

    .line 245
    .line 246
    sub-double v13, v13, v17

    .line 247
    .line 248
    invoke-virtual {v8, v7, v12, v13, v14}, Lccl;->d(IID)V

    .line 249
    .line 250
    .line 251
    add-int/lit8 v12, v12, 0x1

    .line 252
    .line 253
    goto :goto_b

    .line 254
    :cond_b
    add-int/lit8 v7, v7, 0x1

    .line 255
    .line 256
    goto :goto_a

    .line 257
    :cond_c
    add-int/lit8 v6, v6, -0x1

    .line 258
    .line 259
    goto :goto_9

    .line 260
    :cond_d
    move/from16 v6, v16

    .line 261
    .line 262
    :goto_c
    if-ge v6, v2, :cond_f

    .line 263
    .line 264
    move/from16 v7, v16

    .line 265
    .line 266
    :goto_d
    if-ge v7, v4, :cond_e

    .line 267
    .line 268
    add-int v9, v4, v7

    .line 269
    .line 270
    invoke-virtual {v8, v6, v9}, Lccl;->a(II)D

    .line 271
    .line 272
    .line 273
    move-result-wide v9

    .line 274
    invoke-virtual {v5, v6, v7, v9, v10}, Lccl;->d(IID)V

    .line 275
    .line 276
    .line 277
    add-int/lit8 v7, v7, 0x1

    .line 278
    .line 279
    goto :goto_d

    .line 280
    :cond_e
    add-int/lit8 v6, v6, 0x1

    .line 281
    .line 282
    goto :goto_c

    .line 283
    :cond_f
    iget-object v2, v0, Lccg;->f:Lccl;

    .line 284
    .line 285
    iget-object v4, v0, Lccg;->k:Lccl;

    .line 286
    .line 287
    invoke-virtual {v3, v2, v4}, Lccl;->g(Lccl;Lccl;)V

    .line 288
    .line 289
    .line 290
    iget-object v2, v0, Lccg;->j:Lccl;

    .line 291
    .line 292
    invoke-virtual {v4, v5, v2}, Lccl;->f(Lccl;Lccl;)V

    .line 293
    .line 294
    .line 295
    iget-object v4, v0, Lccg;->a:Lccl;

    .line 296
    .line 297
    iget-object v5, v0, Lccg;->g:Lccl;

    .line 298
    .line 299
    invoke-virtual {v2, v1, v5}, Lccl;->f(Lccl;Lccl;)V

    .line 300
    .line 301
    .line 302
    invoke-virtual {v4, v5}, Lccl;->i(Lccl;)V

    .line 303
    .line 304
    .line 305
    iget-object v1, v0, Lccg;->f:Lccl;

    .line 306
    .line 307
    iget-object v4, v0, Lccg;->h:Lccl;

    .line 308
    .line 309
    invoke-virtual {v2, v1, v4}, Lccl;->f(Lccl;Lccl;)V

    .line 310
    .line 311
    .line 312
    iget-object v0, v0, Lccg;->i:Lccl;

    .line 313
    .line 314
    invoke-virtual {v4, v3, v0}, Lccl;->f(Lccl;Lccl;)V

    .line 315
    .line 316
    .line 317
    invoke-virtual {v3, v0}, Lccl;->h(Lccl;)V

    .line 318
    .line 319
    .line 320
    return-void

    .line 321
    :cond_10
    const/16 v16, 0x0

    .line 322
    .line 323
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 324
    .line 325
    sget-object v1, Ljava/util/Locale;->ROOT:Ljava/util/Locale;

    .line 326
    .line 327
    invoke-virtual {v8}, Lccl;->c()Ljava/lang/String;

    .line 328
    .line 329
    .line 330
    move-result-object v2

    .line 331
    new-array v3, v7, [Ljava/lang/Object;

    .line 332
    .line 333
    aput-object v2, v3, v16

    .line 334
    .line 335
    const-string v2, "The scratch matrix size is not correct. this:%s"

    .line 336
    .line 337
    invoke-static {v1, v2, v3}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 338
    .line 339
    .line 340
    move-result-object v1

    .line 341
    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 342
    .line 343
    .line 344
    throw v0

    .line 345
    :cond_11
    const/16 v16, 0x0

    .line 346
    .line 347
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 348
    .line 349
    sget-object v1, Ljava/util/Locale;->ROOT:Ljava/util/Locale;

    .line 350
    .line 351
    invoke-virtual {v5}, Lccl;->c()Ljava/lang/String;

    .line 352
    .line 353
    .line 354
    move-result-object v2

    .line 355
    new-array v3, v7, [Ljava/lang/Object;

    .line 356
    .line 357
    aput-object v2, v3, v16

    .line 358
    .line 359
    const-string v2, "The matrix is not square. this:%s"

    .line 360
    .line 361
    invoke-static {v1, v2, v3}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 362
    .line 363
    .line 364
    move-result-object v1

    .line 365
    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 366
    .line 367
    .line 368
    throw v0
.end method
