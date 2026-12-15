.class public final Lbxt;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:[C

.field public final b:Landroid/graphics/Typeface;

.field public c:[J

.field public d:[I

.field public e:[I

.field public f:[I

.field public g:[I

.field public final h:Labqk;

.field private final i:Ljava/lang/Object;

.field private j:[Lbxw;

.field private k:I


# direct methods
.method public constructor <init>(Landroid/graphics/Typeface;Labqk;)V
    .locals 16

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p2

    .line 4
    .line 5
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 6
    .line 7
    .line 8
    new-instance v2, Ljava/lang/Object;

    .line 9
    .line 10
    invoke-direct {v2}, Ljava/lang/Object;-><init>()V

    .line 11
    .line 12
    .line 13
    iput-object v2, v0, Lbxt;->i:Ljava/lang/Object;

    .line 14
    .line 15
    move-object/from16 v2, p1

    .line 16
    .line 17
    iput-object v2, v0, Lbxt;->b:Landroid/graphics/Typeface;

    .line 18
    .line 19
    iput-object v1, v0, Lbxt;->h:Labqk;

    .line 20
    .line 21
    invoke-virtual {v1}, Labqk;->m()I

    .line 22
    .line 23
    .line 24
    move-result v2

    .line 25
    const/4 v3, 0x1

    .line 26
    shl-int/2addr v2, v3

    .line 27
    new-array v2, v2, [C

    .line 28
    .line 29
    iput-object v2, v0, Lbxt;->a:[C

    .line 30
    .line 31
    const/4 v2, 0x0

    .line 32
    new-array v4, v2, [J

    .line 33
    .line 34
    iput-object v4, v0, Lbxt;->c:[J

    .line 35
    .line 36
    new-array v4, v2, [Lbxw;

    .line 37
    .line 38
    iput-object v4, v0, Lbxt;->j:[Lbxw;

    .line 39
    .line 40
    iput v2, v0, Lbxt;->k:I

    .line 41
    .line 42
    new-array v4, v2, [I

    .line 43
    .line 44
    iput-object v4, v0, Lbxt;->d:[I

    .line 45
    .line 46
    new-array v4, v2, [I

    .line 47
    .line 48
    iput-object v4, v0, Lbxt;->e:[I

    .line 49
    .line 50
    new-array v4, v2, [I

    .line 51
    .line 52
    iput-object v4, v0, Lbxt;->f:[I

    .line 53
    .line 54
    new-array v4, v2, [I

    .line 55
    .line 56
    iput-object v4, v0, Lbxt;->g:[I

    .line 57
    .line 58
    invoke-virtual {v1}, Labqk;->m()I

    .line 59
    .line 60
    .line 61
    move-result v4

    .line 62
    new-array v5, v4, [Lbxw;

    .line 63
    .line 64
    iput-object v5, v0, Lbxt;->j:[Lbxw;

    .line 65
    .line 66
    iput v4, v0, Lbxt;->k:I

    .line 67
    .line 68
    new-instance v5, Labqk;

    .line 69
    .line 70
    const/4 v6, 0x0

    .line 71
    invoke-direct {v5, v6}, Labqk;-><init>([B)V

    .line 72
    .line 73
    .line 74
    move v7, v2

    .line 75
    :goto_0
    if-ge v7, v4, :cond_0

    .line 76
    .line 77
    invoke-virtual {v1, v5, v7}, Labqk;->n(Labqk;I)V

    .line 78
    .line 79
    .line 80
    invoke-virtual {v5}, Labqk;->j()I

    .line 81
    .line 82
    .line 83
    move-result v8

    .line 84
    iget-object v9, v0, Lbxt;->a:[C

    .line 85
    .line 86
    shl-int/lit8 v10, v7, 0x1

    .line 87
    .line 88
    invoke-static {v8, v9, v10}, Ljava/lang/Character;->toChars(I[CI)I

    .line 89
    .line 90
    .line 91
    add-int/lit8 v7, v7, 0x1

    .line 92
    .line 93
    goto :goto_0

    .line 94
    :cond_0
    if-lez v4, :cond_11

    .line 95
    .line 96
    new-instance v7, Lbxn;

    .line 97
    .line 98
    iget-object v1, v0, Lbxt;->h:Labqk;

    .line 99
    .line 100
    iget-object v4, v0, Lbxt;->j:[Lbxw;

    .line 101
    .line 102
    iget v5, v0, Lbxt;->k:I

    .line 103
    .line 104
    invoke-direct {v7, v1, v4, v5}, Lbxn;-><init>(Labqk;[Lbxw;I)V

    .line 105
    .line 106
    .line 107
    iget v1, v7, Lbxn;->b:I

    .line 108
    .line 109
    new-array v8, v1, [I

    .line 110
    .line 111
    move v4, v2

    .line 112
    :goto_1
    if-ge v4, v1, :cond_1

    .line 113
    .line 114
    aput v4, v8, v4

    .line 115
    .line 116
    add-int/lit8 v4, v4, 0x1

    .line 117
    .line 118
    goto :goto_1

    .line 119
    :cond_1
    new-instance v4, Labqk;

    .line 120
    .line 121
    invoke-direct {v4, v6}, Labqk;-><init>([B)V

    .line 122
    .line 123
    .line 124
    iget-object v9, v7, Lbxn;->e:Labqk;

    .line 125
    .line 126
    iget-object v10, v7, Lbxn;->a:[Lbxw;

    .line 127
    .line 128
    add-int/lit8 v14, v1, -0x1

    .line 129
    .line 130
    new-instance v11, Labqk;

    .line 131
    .line 132
    invoke-direct {v11, v6}, Labqk;-><init>([B)V

    .line 133
    .line 134
    .line 135
    new-instance v12, Labqk;

    .line 136
    .line 137
    invoke-direct {v12, v6}, Labqk;-><init>([B)V

    .line 138
    .line 139
    .line 140
    const/4 v13, 0x0

    .line 141
    invoke-static/range {v8 .. v14}, Lbot;->m([ILabqk;[Lbxw;Labqk;Labqk;II)V

    .line 142
    .line 143
    .line 144
    move v5, v2

    .line 145
    move v9, v5

    .line 146
    move v15, v9

    .line 147
    :goto_2
    if-ge v9, v1, :cond_3

    .line 148
    .line 149
    aget v10, v8, v9

    .line 150
    .line 151
    invoke-virtual {v7, v10, v2, v4}, Lbxn;->b(IILabqk;)I

    .line 152
    .line 153
    .line 154
    move-result v10

    .line 155
    add-int/lit8 v15, v15, 0x1

    .line 156
    .line 157
    move v11, v9

    .line 158
    :goto_3
    if-ge v11, v1, :cond_2

    .line 159
    .line 160
    aget v12, v8, v11

    .line 161
    .line 162
    invoke-virtual {v7, v12, v2, v4}, Lbxn;->b(IILabqk;)I

    .line 163
    .line 164
    .line 165
    move-result v12

    .line 166
    if-ne v12, v10, :cond_2

    .line 167
    .line 168
    add-int/lit8 v11, v11, 0x1

    .line 169
    .line 170
    goto :goto_3

    .line 171
    :cond_2
    move v10, v11

    .line 172
    const/4 v11, 0x1

    .line 173
    move-object v12, v4

    .line 174
    invoke-virtual/range {v7 .. v12}, Lbxn;->a([IIIILabqk;)I

    .line 175
    .line 176
    .line 177
    move-result v4

    .line 178
    move-object v13, v12

    .line 179
    add-int/2addr v5, v4

    .line 180
    move v9, v10

    .line 181
    move-object v4, v13

    .line 182
    goto :goto_2

    .line 183
    :cond_3
    move-object v13, v4

    .line 184
    new-array v4, v5, [J

    .line 185
    .line 186
    iput-object v4, v7, Lbxn;->c:[J

    .line 187
    .line 188
    iput v2, v7, Lbxn;->d:I

    .line 189
    .line 190
    if-nez v1, :cond_4

    .line 191
    .line 192
    new-array v1, v2, [J

    .line 193
    .line 194
    new-array v3, v2, [I

    .line 195
    .line 196
    new-array v4, v2, [I

    .line 197
    .line 198
    new-array v5, v2, [I

    .line 199
    .line 200
    new-array v2, v2, [I

    .line 201
    .line 202
    goto/16 :goto_d

    .line 203
    .line 204
    :cond_4
    new-array v4, v15, [I

    .line 205
    .line 206
    new-array v5, v15, [I

    .line 207
    .line 208
    new-instance v14, Labql;

    .line 209
    .line 210
    invoke-direct {v14, v6, v6, v6, v6}, Labql;-><init>([B[C[B[B)V

    .line 211
    .line 212
    .line 213
    move v6, v2

    .line 214
    move v9, v6

    .line 215
    :goto_4
    if-ge v9, v1, :cond_6

    .line 216
    .line 217
    aget v10, v8, v9

    .line 218
    .line 219
    invoke-virtual {v7, v10, v2, v13}, Lbxn;->b(IILabqk;)I

    .line 220
    .line 221
    .line 222
    move-result v10

    .line 223
    aput v10, v4, v6

    .line 224
    .line 225
    move v11, v9

    .line 226
    :goto_5
    if-ge v11, v1, :cond_5

    .line 227
    .line 228
    aget v12, v8, v11

    .line 229
    .line 230
    invoke-virtual {v7, v12, v2, v13}, Lbxn;->b(IILabqk;)I

    .line 231
    .line 232
    .line 233
    move-result v12

    .line 234
    if-ne v12, v10, :cond_5

    .line 235
    .line 236
    add-int/lit8 v11, v11, 0x1

    .line 237
    .line 238
    goto :goto_5

    .line 239
    :cond_5
    move v10, v11

    .line 240
    const/4 v11, 0x1

    .line 241
    const/4 v12, 0x0

    .line 242
    invoke-virtual/range {v7 .. v14}, Lbxn;->c([IIIIILabqk;Labql;)I

    .line 243
    .line 244
    .line 245
    move-result v9

    .line 246
    aput v9, v5, v6

    .line 247
    .line 248
    add-int/lit8 v6, v6, 0x1

    .line 249
    .line 250
    move v9, v10

    .line 251
    goto :goto_4

    .line 252
    :cond_6
    move v1, v2

    .line 253
    move v6, v1

    .line 254
    :goto_6
    const v8, 0x1f300

    .line 255
    .line 256
    .line 257
    if-ge v1, v15, :cond_8

    .line 258
    .line 259
    aget v9, v4, v1

    .line 260
    .line 261
    if-lt v9, v8, :cond_7

    .line 262
    .line 263
    const v8, 0x1ffff

    .line 264
    .line 265
    .line 266
    if-gt v9, v8, :cond_7

    .line 267
    .line 268
    invoke-static {v6, v9}, Ljava/lang/Math;->max(II)I

    .line 269
    .line 270
    .line 271
    move-result v6

    .line 272
    :cond_7
    add-int/lit8 v1, v1, 0x1

    .line 273
    .line 274
    goto :goto_6

    .line 275
    :cond_8
    if-lt v6, v8, :cond_9

    .line 276
    .line 277
    const v1, -0x1f2ff

    .line 278
    .line 279
    .line 280
    add-int/2addr v6, v1

    .line 281
    goto :goto_7

    .line 282
    :cond_9
    move v6, v2

    .line 283
    :goto_7
    new-array v1, v6, [I

    .line 284
    .line 285
    const/4 v8, -0x1

    .line 286
    invoke-static {v1, v8}, Ljava/util/Arrays;->fill([II)V

    .line 287
    .line 288
    .line 289
    const/16 v9, 0x1c0

    .line 290
    .line 291
    new-array v10, v9, [I

    .line 292
    .line 293
    invoke-static {v10, v8}, Ljava/util/Arrays;->fill([II)V

    .line 294
    .line 295
    .line 296
    move v8, v2

    .line 297
    move v11, v8

    .line 298
    :goto_8
    const v12, -0x1f300

    .line 299
    .line 300
    .line 301
    if-ge v8, v15, :cond_d

    .line 302
    .line 303
    aget v13, v4, v8

    .line 304
    .line 305
    add-int/2addr v12, v13

    .line 306
    if-ltz v12, :cond_a

    .line 307
    .line 308
    if-ge v12, v6, :cond_a

    .line 309
    .line 310
    move v12, v3

    .line 311
    goto :goto_9

    .line 312
    :cond_a
    move v12, v2

    .line 313
    :goto_9
    add-int/lit16 v13, v13, -0x2600

    .line 314
    .line 315
    if-ltz v13, :cond_b

    .line 316
    .line 317
    if-ge v13, v9, :cond_b

    .line 318
    .line 319
    move v13, v3

    .line 320
    goto :goto_a

    .line 321
    :cond_b
    move v13, v2

    .line 322
    :goto_a
    if-nez v12, :cond_c

    .line 323
    .line 324
    if-nez v13, :cond_c

    .line 325
    .line 326
    add-int/lit8 v11, v11, 0x1

    .line 327
    .line 328
    :cond_c
    add-int/lit8 v8, v8, 0x1

    .line 329
    .line 330
    goto :goto_8

    .line 331
    :cond_d
    new-array v3, v11, [I

    .line 332
    .line 333
    new-array v8, v11, [I

    .line 334
    .line 335
    move v11, v2

    .line 336
    :goto_b
    if-ge v2, v15, :cond_10

    .line 337
    .line 338
    aget v13, v4, v2

    .line 339
    .line 340
    aget v14, v5, v2

    .line 341
    .line 342
    move/from16 p1, v12

    .line 343
    .line 344
    add-int v12, v13, p1

    .line 345
    .line 346
    if-ltz v12, :cond_e

    .line 347
    .line 348
    if-ge v12, v6, :cond_e

    .line 349
    .line 350
    aput v14, v1, v12

    .line 351
    .line 352
    goto :goto_c

    .line 353
    :cond_e
    add-int/lit16 v12, v13, -0x2600

    .line 354
    .line 355
    if-ltz v12, :cond_f

    .line 356
    .line 357
    if-ge v12, v9, :cond_f

    .line 358
    .line 359
    aput v14, v10, v12

    .line 360
    .line 361
    goto :goto_c

    .line 362
    :cond_f
    aput v13, v3, v11

    .line 363
    .line 364
    aput v14, v8, v11

    .line 365
    .line 366
    add-int/lit8 v11, v11, 0x1

    .line 367
    .line 368
    :goto_c
    add-int/lit8 v2, v2, 0x1

    .line 369
    .line 370
    move/from16 v12, p1

    .line 371
    .line 372
    goto :goto_b

    .line 373
    :cond_10
    iget-object v2, v7, Lbxn;->c:[J

    .line 374
    .line 375
    move-object v5, v3

    .line 376
    move-object v4, v10

    .line 377
    move-object v3, v1

    .line 378
    move-object v1, v2

    .line 379
    move-object v2, v8

    .line 380
    :goto_d
    iput-object v1, v0, Lbxt;->c:[J

    .line 381
    .line 382
    iput-object v3, v0, Lbxt;->d:[I

    .line 383
    .line 384
    iput-object v4, v0, Lbxt;->e:[I

    .line 385
    .line 386
    iput-object v5, v0, Lbxt;->f:[I

    .line 387
    .line 388
    iput-object v2, v0, Lbxt;->g:[I

    .line 389
    .line 390
    :cond_11
    return-void
.end method

.method public static a(J)I
    .locals 1

    .line 1
    const/16 v0, 0x10

    .line 2
    .line 3
    ushr-long/2addr p0, v0

    .line 4
    long-to-int p0, p0

    .line 5
    int-to-char p0, p0

    .line 6
    add-int/lit8 p0, p0, -0x1

    .line 7
    .line 8
    return p0
.end method

.method public static d(I)Z
    .locals 7

    .line 1
    const/16 v0, 0x80

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    const/4 v2, 0x0

    .line 5
    if-ge p0, v0, :cond_0

    .line 6
    .line 7
    const/16 v0, 0x40

    .line 8
    .line 9
    if-ge p0, v0, :cond_4

    .line 10
    .line 11
    const-wide/16 v3, 0x1

    .line 12
    .line 13
    shl-long/2addr v3, p0

    .line 14
    const-wide v5, 0x3ff040800000000L

    .line 15
    .line 16
    .line 17
    .line 18
    .line 19
    and-long/2addr v3, v5

    .line 20
    const-wide/16 v5, 0x0

    .line 21
    .line 22
    cmp-long p0, v3, v5

    .line 23
    .line 24
    if-eqz p0, :cond_4

    .line 25
    .line 26
    goto :goto_0

    .line 27
    :cond_0
    const/16 v0, 0xb0

    .line 28
    .line 29
    if-lt p0, v0, :cond_1

    .line 30
    .line 31
    const/16 v0, 0x1fff

    .line 32
    .line 33
    if-le p0, v0, :cond_4

    .line 34
    .line 35
    :cond_1
    const/16 v0, 0x3300

    .line 36
    .line 37
    if-lt p0, v0, :cond_2

    .line 38
    .line 39
    const v0, 0xffff

    .line 40
    .line 41
    .line 42
    if-le p0, v0, :cond_4

    .line 43
    .line 44
    :cond_2
    const/high16 v0, 0x10000

    .line 45
    .line 46
    if-lt p0, v0, :cond_3

    .line 47
    .line 48
    const v0, 0x1efff

    .line 49
    .line 50
    .line 51
    if-le p0, v0, :cond_4

    .line 52
    .line 53
    :cond_3
    const v0, 0x1ffff

    .line 54
    .line 55
    .line 56
    if-le p0, v0, :cond_5

    .line 57
    .line 58
    :cond_4
    move v1, v2

    .line 59
    :cond_5
    :goto_0
    return v1
.end method


# virtual methods
.method public final b(I)J
    .locals 2

    .line 1
    iget-object p0, p0, Lbxt;->c:[J

    .line 2
    .line 3
    aget-wide v0, p0, p1

    .line 4
    .line 5
    return-wide v0
.end method

.method final c(I)Lbxw;
    .locals 2

    .line 1
    iget-object v0, p0, Lbxt;->j:[Lbxw;

    .line 2
    .line 3
    aget-object v0, v0, p1

    .line 4
    .line 5
    if-nez v0, :cond_1

    .line 6
    .line 7
    iget-object v1, p0, Lbxt;->i:Ljava/lang/Object;

    .line 8
    .line 9
    monitor-enter v1

    .line 10
    :try_start_0
    iget-object v0, p0, Lbxt;->j:[Lbxw;

    .line 11
    .line 12
    aget-object v0, v0, p1

    .line 13
    .line 14
    if-nez v0, :cond_0

    .line 15
    .line 16
    new-instance v0, Lbxw;

    .line 17
    .line 18
    invoke-direct {v0, p0, p1}, Lbxw;-><init>(Lbxt;I)V

    .line 19
    .line 20
    .line 21
    iget-object p0, p0, Lbxt;->j:[Lbxw;

    .line 22
    .line 23
    aput-object v0, p0, p1

    .line 24
    .line 25
    :cond_0
    monitor-exit v1

    .line 26
    goto :goto_1

    .line 27
    :goto_0
    monitor-exit v1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 28
    throw p0

    .line 29
    :catchall_0
    move-exception p0

    .line 30
    goto :goto_0

    .line 31
    :cond_1
    :goto_1
    return-object v0
.end method
