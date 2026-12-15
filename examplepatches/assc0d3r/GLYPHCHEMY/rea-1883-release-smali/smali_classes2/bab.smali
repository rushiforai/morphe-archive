.class final Lbab;
.super Lacwr;
.source "PG"

# interfaces
.implements Lacxw;


# instance fields
.field private final synthetic $cid:I

.field a:Ljava/lang/Object;

.field b:Ljava/lang/Object;

.field c:I

.field d:I

.field e:J

.field f:J

.field g:I

.field final synthetic h:Ljava/lang/Object;

.field private synthetic i:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Lazr;Lacvx;I)V
    .locals 0

    .line 1
    iput p3, p0, Lbab;->$cid:I

    .line 2
    .line 3
    iput-object p1, p0, Lbab;->h:Ljava/lang/Object;

    .line 4
    .line 5
    invoke-direct {p0, p2}, Lacwr;-><init>(Lacvx;)V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public constructor <init>(Lbac;Lacvx;I)V
    .locals 0

    .line 9
    iput p3, p0, Lbab;->$cid:I

    iput-object p1, p0, Lbab;->h:Ljava/lang/Object;

    invoke-direct {p0, p2}, Lacwr;-><init>(Lacvx;)V

    return-void
.end method

.method public constructor <init>(Lbau;Lacvx;I)V
    .locals 0

    .line 10
    iput p3, p0, Lbab;->$cid:I

    iput-object p1, p0, Lbab;->h:Ljava/lang/Object;

    invoke-direct {p0, p2}, Lacwr;-><init>(Lacvx;)V

    return-void
.end method


# virtual methods
.method public final synthetic a(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    .locals 2

    .line 1
    iget v0, p0, Lbab;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    const/4 v1, 0x1

    .line 6
    if-eq v0, v1, :cond_0

    .line 7
    .line 8
    check-cast p1, Ladaj;

    .line 9
    .line 10
    check-cast p2, Lacvx;

    .line 11
    .line 12
    invoke-virtual {p0, p1, p2}, Lacwm;->c(Ljava/lang/Object;Lacvx;)Lacvx;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    sget-object p1, Lactx;->a:Lactx;

    .line 17
    .line 18
    check-cast p0, Lbab;

    .line 19
    .line 20
    invoke-virtual {p0, p1}, Lbab;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    goto :goto_0

    .line 25
    :cond_0
    check-cast p1, Ladaj;

    .line 26
    .line 27
    check-cast p2, Lacvx;

    .line 28
    .line 29
    invoke-virtual {p0, p1, p2}, Lacwm;->c(Ljava/lang/Object;Lacvx;)Lacvx;

    .line 30
    .line 31
    .line 32
    move-result-object p0

    .line 33
    sget-object p1, Lactx;->a:Lactx;

    .line 34
    .line 35
    check-cast p0, Lbab;

    .line 36
    .line 37
    invoke-virtual {p0, p1}, Lbab;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 38
    .line 39
    .line 40
    move-result-object p0

    .line 41
    goto :goto_0

    .line 42
    :cond_1
    check-cast p1, Ladaj;

    .line 43
    .line 44
    check-cast p2, Lacvx;

    .line 45
    .line 46
    invoke-virtual {p0, p1, p2}, Lacwm;->c(Ljava/lang/Object;Lacvx;)Lacvx;

    .line 47
    .line 48
    .line 49
    move-result-object p0

    .line 50
    sget-object p1, Lactx;->a:Lactx;

    .line 51
    .line 52
    check-cast p0, Lbab;

    .line 53
    .line 54
    invoke-virtual {p0, p1}, Lbab;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 55
    .line 56
    .line 57
    move-result-object p0

    .line 58
    :goto_0
    return-object p0
.end method

.method public final b(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 25

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget v1, v0, Lbab;->$cid:I

    .line 4
    .line 5
    const-wide/16 v6, -0x1

    .line 6
    .line 7
    const/4 v8, 0x0

    .line 8
    const/4 v9, 0x1

    .line 9
    if-eqz v1, :cond_7

    .line 10
    .line 11
    iget-object v10, v0, Lbab;->i:Ljava/lang/Object;

    .line 12
    .line 13
    if-eq v1, v9, :cond_3

    .line 14
    .line 15
    check-cast v10, Ladaj;

    .line 16
    .line 17
    sget-object v1, Lacwf;->a:Lacwf;

    .line 18
    .line 19
    iget v11, v0, Lbab;->g:I

    .line 20
    .line 21
    if-eqz v11, :cond_0

    .line 22
    .line 23
    iget-wide v11, v0, Lbab;->f:J

    .line 24
    .line 25
    iget-wide v13, v0, Lbab;->e:J

    .line 26
    .line 27
    iget v8, v0, Lbab;->d:I

    .line 28
    .line 29
    iget v15, v0, Lbab;->c:I

    .line 30
    .line 31
    const-wide/16 v16, 0x0

    .line 32
    .line 33
    iget-object v2, v0, Lbab;->b:Ljava/lang/Object;

    .line 34
    .line 35
    iget-object v3, v0, Lbab;->a:Ljava/lang/Object;

    .line 36
    .line 37
    invoke-static/range {p1 .. p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 38
    .line 39
    .line 40
    move v4, v15

    .line 41
    goto :goto_2

    .line 42
    :cond_0
    const-wide/16 v16, 0x0

    .line 43
    .line 44
    invoke-static/range {p1 .. p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 45
    .line 46
    .line 47
    iget-object v2, v0, Lbab;->h:Ljava/lang/Object;

    .line 48
    .line 49
    check-cast v2, Lbau;

    .line 50
    .line 51
    iget-object v2, v2, Lbau;->a:Lbao;

    .line 52
    .line 53
    iget-object v3, v2, Lbao;->c:[Ljava/lang/Object;

    .line 54
    .line 55
    iget-object v2, v2, Lbao;->a:[J

    .line 56
    .line 57
    array-length v11, v2

    .line 58
    add-int/lit8 v11, v11, -0x2

    .line 59
    .line 60
    :goto_0
    if-gt v8, v11, :cond_2

    .line 61
    .line 62
    move-object v12, v2

    .line 63
    check-cast v12, [J

    .line 64
    .line 65
    aget-wide v13, v12, v8

    .line 66
    .line 67
    const-wide v18, -0x7f7f7f7f7f7f7f80L    # -2.937446524422997E-306

    .line 68
    .line 69
    .line 70
    .line 71
    .line 72
    not-long v4, v13

    .line 73
    and-long v4, v4, v18

    .line 74
    .line 75
    move-wide/from16 v22, v4

    .line 76
    .line 77
    move v4, v11

    .line 78
    move-wide/from16 v11, v22

    .line 79
    .line 80
    :goto_1
    cmp-long v5, v11, v16

    .line 81
    .line 82
    if-eqz v5, :cond_1

    .line 83
    .line 84
    shl-int/lit8 v5, v8, 0x3

    .line 85
    .line 86
    invoke-static {v11, v12}, Ljava/lang/Long;->numberOfTrailingZeros(J)I

    .line 87
    .line 88
    .line 89
    move-result v15

    .line 90
    ushr-int/lit8 v15, v15, 0x3

    .line 91
    .line 92
    move-object/from16 v20, v3

    .line 93
    .line 94
    check-cast v20, [Ljava/lang/Object;

    .line 95
    .line 96
    add-int/2addr v5, v15

    .line 97
    aget-object v5, v20, v5

    .line 98
    .line 99
    iput-object v10, v0, Lbab;->i:Ljava/lang/Object;

    .line 100
    .line 101
    iput-object v3, v0, Lbab;->a:Ljava/lang/Object;

    .line 102
    .line 103
    iput-object v2, v0, Lbab;->b:Ljava/lang/Object;

    .line 104
    .line 105
    iput v4, v0, Lbab;->c:I

    .line 106
    .line 107
    iput v8, v0, Lbab;->d:I

    .line 108
    .line 109
    iput-wide v13, v0, Lbab;->e:J

    .line 110
    .line 111
    iput-wide v11, v0, Lbab;->f:J

    .line 112
    .line 113
    iput v9, v0, Lbab;->g:I

    .line 114
    .line 115
    invoke-virtual {v10, v5, v0}, Ladaj;->b(Ljava/lang/Object;Lacvx;)Ljava/lang/Object;

    .line 116
    .line 117
    .line 118
    move-result-object v5

    .line 119
    if-eq v5, v1, :cond_c

    .line 120
    .line 121
    :goto_2
    add-long v20, v11, v6

    .line 122
    .line 123
    and-long v11, v11, v20

    .line 124
    .line 125
    goto :goto_1

    .line 126
    :cond_1
    add-int/lit8 v8, v8, 0x1

    .line 127
    .line 128
    move v11, v4

    .line 129
    goto :goto_0

    .line 130
    :cond_2
    sget-object v1, Lactx;->a:Lactx;

    .line 131
    .line 132
    return-object v1

    .line 133
    :cond_3
    const-wide/16 v16, 0x0

    .line 134
    .line 135
    const-wide v18, -0x7f7f7f7f7f7f7f80L    # -2.937446524422997E-306

    .line 136
    .line 137
    .line 138
    .line 139
    .line 140
    check-cast v10, Ladaj;

    .line 141
    .line 142
    sget-object v1, Lacwf;->a:Lacwf;

    .line 143
    .line 144
    iget v2, v0, Lbab;->g:I

    .line 145
    .line 146
    if-eqz v2, :cond_4

    .line 147
    .line 148
    iget-wide v2, v0, Lbab;->f:J

    .line 149
    .line 150
    iget-wide v4, v0, Lbab;->e:J

    .line 151
    .line 152
    iget v8, v0, Lbab;->d:I

    .line 153
    .line 154
    iget v11, v0, Lbab;->c:I

    .line 155
    .line 156
    iget-object v12, v0, Lbab;->b:Ljava/lang/Object;

    .line 157
    .line 158
    iget-object v13, v0, Lbab;->a:Ljava/lang/Object;

    .line 159
    .line 160
    invoke-static/range {p1 .. p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 161
    .line 162
    .line 163
    move-wide/from16 v20, v6

    .line 164
    .line 165
    move-object/from16 v22, v13

    .line 166
    .line 167
    move v13, v8

    .line 168
    move v8, v11

    .line 169
    move-wide/from16 v23, v4

    .line 170
    .line 171
    move-object v5, v12

    .line 172
    move-wide/from16 v11, v23

    .line 173
    .line 174
    move-object/from16 v4, v22

    .line 175
    .line 176
    goto :goto_5

    .line 177
    :cond_4
    invoke-static/range {p1 .. p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 178
    .line 179
    .line 180
    iget-object v2, v0, Lbab;->h:Ljava/lang/Object;

    .line 181
    .line 182
    move-object v3, v2

    .line 183
    check-cast v3, Lazr;

    .line 184
    .line 185
    iget-object v3, v3, Lazr;->a:Lbao;

    .line 186
    .line 187
    iget-object v3, v3, Lbao;->a:[J

    .line 188
    .line 189
    array-length v4, v3

    .line 190
    add-int/lit8 v4, v4, -0x2

    .line 191
    .line 192
    :goto_3
    if-gt v8, v4, :cond_6

    .line 193
    .line 194
    move-object v5, v3

    .line 195
    check-cast v5, [J

    .line 196
    .line 197
    aget-wide v11, v5, v8

    .line 198
    .line 199
    not-long v13, v11

    .line 200
    and-long v13, v13, v18

    .line 201
    .line 202
    move-object v5, v3

    .line 203
    move/from16 v22, v4

    .line 204
    .line 205
    move-object v4, v2

    .line 206
    move-wide v2, v13

    .line 207
    move v13, v8

    .line 208
    move/from16 v8, v22

    .line 209
    .line 210
    :goto_4
    cmp-long v14, v2, v16

    .line 211
    .line 212
    if-eqz v14, :cond_5

    .line 213
    .line 214
    shl-int/lit8 v14, v13, 0x3

    .line 215
    .line 216
    invoke-static {v2, v3}, Ljava/lang/Long;->numberOfTrailingZeros(J)I

    .line 217
    .line 218
    .line 219
    move-result v15

    .line 220
    ushr-int/lit8 v15, v15, 0x3

    .line 221
    .line 222
    move-wide/from16 v20, v6

    .line 223
    .line 224
    new-instance v6, Lbak;

    .line 225
    .line 226
    move-object v7, v4

    .line 227
    check-cast v7, Lazr;

    .line 228
    .line 229
    iget-object v7, v7, Lazr;->a:Lbao;

    .line 230
    .line 231
    iget-object v9, v7, Lbao;->b:[Ljava/lang/Object;

    .line 232
    .line 233
    add-int/2addr v14, v15

    .line 234
    aget-object v9, v9, v14

    .line 235
    .line 236
    iget-object v7, v7, Lbao;->c:[Ljava/lang/Object;

    .line 237
    .line 238
    aget-object v7, v7, v14

    .line 239
    .line 240
    invoke-direct {v6, v9, v7}, Lbak;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 241
    .line 242
    .line 243
    iput-object v10, v0, Lbab;->i:Ljava/lang/Object;

    .line 244
    .line 245
    iput-object v4, v0, Lbab;->a:Ljava/lang/Object;

    .line 246
    .line 247
    iput-object v5, v0, Lbab;->b:Ljava/lang/Object;

    .line 248
    .line 249
    iput v8, v0, Lbab;->c:I

    .line 250
    .line 251
    iput v13, v0, Lbab;->d:I

    .line 252
    .line 253
    iput-wide v11, v0, Lbab;->e:J

    .line 254
    .line 255
    iput-wide v2, v0, Lbab;->f:J

    .line 256
    .line 257
    const/4 v7, 0x1

    .line 258
    iput v7, v0, Lbab;->g:I

    .line 259
    .line 260
    invoke-virtual {v10, v6, v0}, Ladaj;->b(Ljava/lang/Object;Lacvx;)Ljava/lang/Object;

    .line 261
    .line 262
    .line 263
    move-result-object v6

    .line 264
    if-eq v6, v1, :cond_c

    .line 265
    .line 266
    :goto_5
    add-long v6, v2, v20

    .line 267
    .line 268
    and-long/2addr v2, v6

    .line 269
    move-wide/from16 v6, v20

    .line 270
    .line 271
    goto :goto_4

    .line 272
    :cond_5
    add-int/lit8 v2, v13, 0x1

    .line 273
    .line 274
    move v3, v8

    .line 275
    move v8, v2

    .line 276
    move-object v2, v4

    .line 277
    move v4, v3

    .line 278
    move-object v3, v5

    .line 279
    goto :goto_3

    .line 280
    :cond_6
    sget-object v1, Lactx;->a:Lactx;

    .line 281
    .line 282
    return-object v1

    .line 283
    :cond_7
    move-wide/from16 v20, v6

    .line 284
    .line 285
    const-wide/16 v16, 0x0

    .line 286
    .line 287
    const-wide v18, -0x7f7f7f7f7f7f7f80L    # -2.937446524422997E-306

    .line 288
    .line 289
    .line 290
    .line 291
    .line 292
    iget-object v1, v0, Lbab;->i:Ljava/lang/Object;

    .line 293
    .line 294
    check-cast v1, Ladaj;

    .line 295
    .line 296
    sget-object v2, Lacwf;->a:Lacwf;

    .line 297
    .line 298
    iget v3, v0, Lbab;->g:I

    .line 299
    .line 300
    if-eqz v3, :cond_8

    .line 301
    .line 302
    iget-wide v3, v0, Lbab;->f:J

    .line 303
    .line 304
    iget-wide v5, v0, Lbab;->e:J

    .line 305
    .line 306
    iget v7, v0, Lbab;->d:I

    .line 307
    .line 308
    iget v8, v0, Lbab;->c:I

    .line 309
    .line 310
    iget-object v9, v0, Lbab;->b:Ljava/lang/Object;

    .line 311
    .line 312
    iget-object v10, v0, Lbab;->a:Ljava/lang/Object;

    .line 313
    .line 314
    invoke-static/range {p1 .. p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 315
    .line 316
    .line 317
    move v12, v8

    .line 318
    move v8, v7

    .line 319
    move v7, v12

    .line 320
    move-wide/from16 v22, v5

    .line 321
    .line 322
    move-object v5, v9

    .line 323
    move-object v6, v10

    .line 324
    move-wide/from16 v9, v22

    .line 325
    .line 326
    goto :goto_8

    .line 327
    :cond_8
    invoke-static/range {p1 .. p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 328
    .line 329
    .line 330
    iget-object v3, v0, Lbab;->h:Ljava/lang/Object;

    .line 331
    .line 332
    check-cast v3, Lbac;

    .line 333
    .line 334
    iget-object v3, v3, Lbac;->a:Lbao;

    .line 335
    .line 336
    iget-object v4, v3, Lbao;->b:[Ljava/lang/Object;

    .line 337
    .line 338
    iget-object v3, v3, Lbao;->a:[J

    .line 339
    .line 340
    array-length v5, v3

    .line 341
    add-int/lit8 v5, v5, -0x2

    .line 342
    .line 343
    :goto_6
    if-gt v8, v5, :cond_b

    .line 344
    .line 345
    move-object v6, v3

    .line 346
    check-cast v6, [J

    .line 347
    .line 348
    aget-wide v9, v6, v8

    .line 349
    .line 350
    not-long v6, v9

    .line 351
    and-long v6, v6, v18

    .line 352
    .line 353
    move/from16 v22, v5

    .line 354
    .line 355
    move-object v5, v3

    .line 356
    move-wide/from16 v23, v6

    .line 357
    .line 358
    move-object v6, v4

    .line 359
    move/from16 v7, v22

    .line 360
    .line 361
    move-wide/from16 v3, v23

    .line 362
    .line 363
    :goto_7
    cmp-long v11, v3, v16

    .line 364
    .line 365
    if-eqz v11, :cond_a

    .line 366
    .line 367
    shl-int/lit8 v11, v8, 0x3

    .line 368
    .line 369
    invoke-static {v3, v4}, Ljava/lang/Long;->numberOfTrailingZeros(J)I

    .line 370
    .line 371
    .line 372
    move-result v12

    .line 373
    ushr-int/lit8 v12, v12, 0x3

    .line 374
    .line 375
    move-object v13, v6

    .line 376
    check-cast v13, [Ljava/lang/Object;

    .line 377
    .line 378
    add-int/2addr v11, v12

    .line 379
    aget-object v11, v13, v11

    .line 380
    .line 381
    iput-object v1, v0, Lbab;->i:Ljava/lang/Object;

    .line 382
    .line 383
    iput-object v6, v0, Lbab;->a:Ljava/lang/Object;

    .line 384
    .line 385
    iput-object v5, v0, Lbab;->b:Ljava/lang/Object;

    .line 386
    .line 387
    iput v7, v0, Lbab;->c:I

    .line 388
    .line 389
    iput v8, v0, Lbab;->d:I

    .line 390
    .line 391
    iput-wide v9, v0, Lbab;->e:J

    .line 392
    .line 393
    iput-wide v3, v0, Lbab;->f:J

    .line 394
    .line 395
    const/4 v12, 0x1

    .line 396
    iput v12, v0, Lbab;->g:I

    .line 397
    .line 398
    invoke-virtual {v1, v11, v0}, Ladaj;->b(Ljava/lang/Object;Lacvx;)Ljava/lang/Object;

    .line 399
    .line 400
    .line 401
    move-result-object v11

    .line 402
    if-ne v11, v2, :cond_9

    .line 403
    .line 404
    move-object v1, v2

    .line 405
    goto :goto_9

    .line 406
    :cond_9
    :goto_8
    add-long v13, v3, v20

    .line 407
    .line 408
    and-long/2addr v3, v13

    .line 409
    goto :goto_7

    .line 410
    :cond_a
    add-int/lit8 v8, v8, 0x1

    .line 411
    .line 412
    move-object v3, v5

    .line 413
    move-object v4, v6

    .line 414
    move v5, v7

    .line 415
    goto :goto_6

    .line 416
    :cond_b
    sget-object v1, Lactx;->a:Lactx;

    .line 417
    .line 418
    :cond_c
    :goto_9
    return-object v1
.end method

.method public final c(Ljava/lang/Object;Lacvx;)Lacvx;
    .locals 2

    .line 1
    iget v0, p0, Lbab;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    iget-object p0, p0, Lbab;->h:Ljava/lang/Object;

    .line 6
    .line 7
    const/4 v1, 0x1

    .line 8
    if-eq v0, v1, :cond_0

    .line 9
    .line 10
    new-instance v0, Lbab;

    .line 11
    .line 12
    check-cast p0, Lbau;

    .line 13
    .line 14
    const/4 v1, 0x2

    .line 15
    invoke-direct {v0, p0, p2, v1}, Lbab;-><init>(Lbau;Lacvx;I)V

    .line 16
    .line 17
    .line 18
    iput-object p1, v0, Lbab;->i:Ljava/lang/Object;

    .line 19
    .line 20
    goto :goto_0

    .line 21
    :cond_0
    new-instance v0, Lbab;

    .line 22
    .line 23
    check-cast p0, Lazr;

    .line 24
    .line 25
    invoke-direct {v0, p0, p2, v1}, Lbab;-><init>(Lazr;Lacvx;I)V

    .line 26
    .line 27
    .line 28
    iput-object p1, v0, Lbab;->i:Ljava/lang/Object;

    .line 29
    .line 30
    goto :goto_0

    .line 31
    :cond_1
    iget-object p0, p0, Lbab;->h:Ljava/lang/Object;

    .line 32
    .line 33
    new-instance v0, Lbab;

    .line 34
    .line 35
    check-cast p0, Lbac;

    .line 36
    .line 37
    const/4 v1, 0x0

    .line 38
    invoke-direct {v0, p0, p2, v1}, Lbab;-><init>(Lbac;Lacvx;I)V

    .line 39
    .line 40
    .line 41
    iput-object p1, v0, Lbab;->i:Ljava/lang/Object;

    .line 42
    .line 43
    :goto_0
    return-object v0
.end method
