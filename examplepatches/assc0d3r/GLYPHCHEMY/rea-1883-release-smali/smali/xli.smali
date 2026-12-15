.class public final Lxli;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public a:I

.field public b:I

.field protected final c:[Ljava/lang/Object;

.field public final d:Ljava/lang/StringBuilder;

.field public e:I

.field private final f:Lxjw;


# direct methods
.method protected constructor <init>(Lxjw;[Ljava/lang/Object;Ljava/lang/StringBuilder;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    iput v0, p0, Lxli;->a:I

    .line 6
    .line 7
    const/4 v1, -0x1

    .line 8
    iput v1, p0, Lxli;->b:I

    .line 9
    .line 10
    const-string v1, "context"

    .line 11
    .line 12
    invoke-static {p1, v1}, Lxku;->g(Ljava/lang/Object;Ljava/lang/String;)V

    .line 13
    .line 14
    .line 15
    iput-object p1, p0, Lxli;->f:Lxjw;

    .line 16
    .line 17
    iput v0, p0, Lxli;->e:I

    .line 18
    .line 19
    iput-object p2, p0, Lxli;->c:[Ljava/lang/Object;

    .line 20
    .line 21
    iput-object p3, p0, Lxli;->d:Ljava/lang/StringBuilder;

    .line 22
    .line 23
    return-void
.end method

.method public static c(Ljava/lang/StringBuilder;Ljava/lang/Object;Ljava/lang/String;)V
    .locals 1

    .line 1
    const-string v0, "[INVALID: format="

    .line 2
    .line 3
    invoke-virtual {p0, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 4
    .line 5
    .line 6
    invoke-virtual {p0, p2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 7
    .line 8
    .line 9
    const-string p2, ", type="

    .line 10
    .line 11
    invoke-virtual {p0, p2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 12
    .line 13
    .line 14
    invoke-virtual {p1}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 15
    .line 16
    .line 17
    move-result-object p2

    .line 18
    invoke-virtual {p2}, Ljava/lang/Class;->getCanonicalName()Ljava/lang/String;

    .line 19
    .line 20
    .line 21
    move-result-object p2

    .line 22
    invoke-virtual {p0, p2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 23
    .line 24
    .line 25
    const-string p2, ", value="

    .line 26
    .line 27
    invoke-virtual {p0, p2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 28
    .line 29
    .line 30
    invoke-static {p1}, Lxix;->b(Ljava/lang/Object;)Ljava/lang/String;

    .line 31
    .line 32
    .line 33
    move-result-object p1

    .line 34
    invoke-virtual {p0, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 35
    .line 36
    .line 37
    const/16 p1, 0x5d

    .line 38
    .line 39
    invoke-virtual {p0, p1}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 40
    .line 41
    .line 42
    return-void
.end method

.method public static e(Lxiu;Ljava/lang/StringBuilder;)V
    .locals 20

    .line 1
    move-object/from16 v1, p1

    .line 2
    .line 3
    invoke-interface/range {p0 .. p0}, Lxiu;->m()Lxjw;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    if-eqz v0, :cond_2a

    .line 8
    .line 9
    new-instance v0, Lxli;

    .line 10
    .line 11
    invoke-interface/range {p0 .. p0}, Lxiu;->m()Lxjw;

    .line 12
    .line 13
    .line 14
    move-result-object v2

    .line 15
    invoke-interface/range {p0 .. p0}, Lxiu;->Z()[Ljava/lang/Object;

    .line 16
    .line 17
    .line 18
    move-result-object v3

    .line 19
    invoke-direct {v0, v2, v3, v1}, Lxli;-><init>(Lxjw;[Ljava/lang/Object;Ljava/lang/StringBuilder;)V

    .line 20
    .line 21
    .line 22
    invoke-virtual {v0}, Lxli;->b()Ljava/lang/String;

    .line 23
    .line 24
    .line 25
    move-result-object v1

    .line 26
    const/4 v2, 0x0

    .line 27
    invoke-static {v1, v2}, Lxll;->b(Ljava/lang/String;I)I

    .line 28
    .line 29
    .line 30
    move-result v3

    .line 31
    const/4 v4, -0x1

    .line 32
    move v5, v2

    .line 33
    move v6, v4

    .line 34
    :goto_0
    const/4 v7, 0x1

    .line 35
    if-ltz v3, :cond_27

    .line 36
    .line 37
    add-int/lit8 v8, v3, 0x1

    .line 38
    .line 39
    move v10, v2

    .line 40
    move v9, v8

    .line 41
    :goto_1
    invoke-virtual {v1}, Ljava/lang/String;->length()I

    .line 42
    .line 43
    .line 44
    move-result v11

    .line 45
    const-string v12, "unterminated parameter"

    .line 46
    .line 47
    if-ge v9, v11, :cond_26

    .line 48
    .line 49
    add-int/lit8 v11, v9, 0x1

    .line 50
    .line 51
    invoke-virtual {v1, v9}, Ljava/lang/String;->charAt(I)C

    .line 52
    .line 53
    .line 54
    move-result v13

    .line 55
    add-int/lit8 v14, v13, -0x30

    .line 56
    .line 57
    int-to-char v14, v14

    .line 58
    const/16 v15, 0xa

    .line 59
    .line 60
    if-ge v14, v15, :cond_1

    .line 61
    .line 62
    mul-int/lit8 v10, v10, 0xa

    .line 63
    .line 64
    add-int/2addr v10, v14

    .line 65
    const v9, 0xf4240

    .line 66
    .line 67
    .line 68
    if-ge v10, v9, :cond_0

    .line 69
    .line 70
    move v9, v11

    .line 71
    goto :goto_1

    .line 72
    :cond_0
    const-string v0, "index too large"

    .line 73
    .line 74
    invoke-static {v0, v1, v3, v11}, Lxlk;->b(Ljava/lang/String;Ljava/lang/String;II)Lxlk;

    .line 75
    .line 76
    .line 77
    move-result-object v0

    .line 78
    throw v0

    .line 79
    :cond_1
    const/16 v14, 0x24

    .line 80
    .line 81
    const/16 v2, 0x30

    .line 82
    .line 83
    if-ne v13, v14, :cond_5

    .line 84
    .line 85
    sub-int v6, v9, v8

    .line 86
    .line 87
    if-eqz v6, :cond_4

    .line 88
    .line 89
    invoke-virtual {v1, v8}, Ljava/lang/String;->charAt(I)C

    .line 90
    .line 91
    .line 92
    move-result v6

    .line 93
    if-eq v6, v2, :cond_3

    .line 94
    .line 95
    add-int/lit8 v10, v10, -0x1

    .line 96
    .line 97
    invoke-virtual {v1}, Ljava/lang/String;->length()I

    .line 98
    .line 99
    .line 100
    move-result v6

    .line 101
    if-eq v11, v6, :cond_2

    .line 102
    .line 103
    add-int/lit8 v9, v9, 0x2

    .line 104
    .line 105
    invoke-virtual {v1, v11}, Ljava/lang/String;->charAt(I)C

    .line 106
    .line 107
    .line 108
    move v6, v10

    .line 109
    goto :goto_2

    .line 110
    :cond_2
    invoke-static {v12, v1, v3}, Lxlk;->c(Ljava/lang/String;Ljava/lang/String;I)Lxlk;

    .line 111
    .line 112
    .line 113
    move-result-object v0

    .line 114
    throw v0

    .line 115
    :cond_3
    const-string v0, "index has leading zero"

    .line 116
    .line 117
    invoke-static {v0, v1, v3, v11}, Lxlk;->b(Ljava/lang/String;Ljava/lang/String;II)Lxlk;

    .line 118
    .line 119
    .line 120
    move-result-object v0

    .line 121
    throw v0

    .line 122
    :cond_4
    const-string v0, "missing index"

    .line 123
    .line 124
    invoke-static {v0, v1, v3, v11}, Lxlk;->b(Ljava/lang/String;Ljava/lang/String;II)Lxlk;

    .line 125
    .line 126
    .line 127
    move-result-object v0

    .line 128
    throw v0

    .line 129
    :cond_5
    const/16 v10, 0x3c

    .line 130
    .line 131
    if-ne v13, v10, :cond_8

    .line 132
    .line 133
    if-eq v6, v4, :cond_7

    .line 134
    .line 135
    invoke-virtual {v1}, Ljava/lang/String;->length()I

    .line 136
    .line 137
    .line 138
    move-result v8

    .line 139
    if-eq v11, v8, :cond_6

    .line 140
    .line 141
    add-int/lit8 v9, v9, 0x2

    .line 142
    .line 143
    invoke-virtual {v1, v11}, Ljava/lang/String;->charAt(I)C

    .line 144
    .line 145
    .line 146
    :goto_2
    move v8, v11

    .line 147
    move v11, v9

    .line 148
    goto :goto_3

    .line 149
    :cond_6
    invoke-static {v12, v1, v3}, Lxlk;->c(Ljava/lang/String;Ljava/lang/String;I)Lxlk;

    .line 150
    .line 151
    .line 152
    move-result-object v0

    .line 153
    throw v0

    .line 154
    :cond_7
    const-string v0, "invalid relative parameter"

    .line 155
    .line 156
    invoke-static {v0, v1, v3, v11}, Lxlk;->b(Ljava/lang/String;Ljava/lang/String;II)Lxlk;

    .line 157
    .line 158
    .line 159
    move-result-object v0

    .line 160
    throw v0

    .line 161
    :cond_8
    add-int/lit8 v6, v5, 0x1

    .line 162
    .line 163
    move/from16 v19, v6

    .line 164
    .line 165
    move v6, v5

    .line 166
    move/from16 v5, v19

    .line 167
    .line 168
    :goto_3
    add-int/2addr v11, v4

    .line 169
    :goto_4
    invoke-virtual {v1}, Ljava/lang/String;->length()I

    .line 170
    .line 171
    .line 172
    move-result v9

    .line 173
    if-ge v11, v9, :cond_25

    .line 174
    .line 175
    invoke-virtual {v1, v11}, Ljava/lang/String;->charAt(I)C

    .line 176
    .line 177
    .line 178
    move-result v9

    .line 179
    and-int/lit8 v9, v9, -0x21

    .line 180
    .line 181
    add-int/lit8 v9, v9, -0x41

    .line 182
    .line 183
    int-to-char v9, v9

    .line 184
    const/16 v10, 0x1a

    .line 185
    .line 186
    if-ge v9, v10, :cond_24

    .line 187
    .line 188
    invoke-virtual {v1, v11}, Ljava/lang/String;->charAt(I)C

    .line 189
    .line 190
    .line 191
    move-result v9

    .line 192
    and-int/lit8 v10, v9, 0x20

    .line 193
    .line 194
    if-nez v10, :cond_9

    .line 195
    .line 196
    move v12, v7

    .line 197
    goto :goto_5

    .line 198
    :cond_9
    const/4 v12, 0x0

    .line 199
    :goto_5
    sget-object v13, Lxir;->a:Lxir;

    .line 200
    .line 201
    const/16 v14, 0x20

    .line 202
    .line 203
    if-ne v8, v11, :cond_a

    .line 204
    .line 205
    if-nez v12, :cond_a

    .line 206
    .line 207
    sget-object v2, Lxir;->a:Lxir;

    .line 208
    .line 209
    goto :goto_7

    .line 210
    :cond_a
    if-eq v7, v12, :cond_b

    .line 211
    .line 212
    const/4 v12, 0x0

    .line 213
    goto :goto_6

    .line 214
    :cond_b
    const/16 v12, 0x80

    .line 215
    .line 216
    :goto_6
    if-ne v8, v11, :cond_c

    .line 217
    .line 218
    new-instance v2, Lxir;

    .line 219
    .line 220
    invoke-direct {v2, v12, v4, v4}, Lxir;-><init>(III)V

    .line 221
    .line 222
    .line 223
    :goto_7
    move/from16 v16, v7

    .line 224
    .line 225
    goto :goto_9

    .line 226
    :cond_c
    move/from16 v16, v7

    .line 227
    .line 228
    add-int/lit8 v7, v8, 0x1

    .line 229
    .line 230
    invoke-virtual {v1, v8}, Ljava/lang/String;->charAt(I)C

    .line 231
    .line 232
    .line 233
    move-result v15

    .line 234
    const/16 v13, 0x2e

    .line 235
    .line 236
    const-string v4, "invalid flag"

    .line 237
    .line 238
    if-lt v15, v14, :cond_10

    .line 239
    .line 240
    if-gt v15, v2, :cond_10

    .line 241
    .line 242
    invoke-static {v15}, Lxir;->a(C)I

    .line 243
    .line 244
    .line 245
    move-result v18

    .line 246
    if-gez v18, :cond_e

    .line 247
    .line 248
    if-ne v15, v13, :cond_d

    .line 249
    .line 250
    new-instance v2, Lxir;

    .line 251
    .line 252
    invoke-static {v1, v7, v11}, Lxir;->b(Ljava/lang/String;II)I

    .line 253
    .line 254
    .line 255
    move-result v4

    .line 256
    const/4 v7, -0x1

    .line 257
    invoke-direct {v2, v12, v7, v4}, Lxir;-><init>(III)V

    .line 258
    .line 259
    .line 260
    goto :goto_9

    .line 261
    :cond_d
    invoke-static {v4, v1, v8}, Lxlk;->a(Ljava/lang/String;Ljava/lang/String;I)Lxlk;

    .line 262
    .line 263
    .line 264
    move-result-object v0

    .line 265
    throw v0

    .line 266
    :cond_e
    shl-int v4, v16, v18

    .line 267
    .line 268
    and-int v13, v12, v4

    .line 269
    .line 270
    if-nez v13, :cond_f

    .line 271
    .line 272
    or-int/2addr v12, v4

    .line 273
    move v8, v7

    .line 274
    move/from16 v7, v16

    .line 275
    .line 276
    const/4 v4, -0x1

    .line 277
    goto :goto_6

    .line 278
    :cond_f
    const-string v0, "repeated flag"

    .line 279
    .line 280
    invoke-static {v0, v1, v8}, Lxlk;->a(Ljava/lang/String;Ljava/lang/String;I)Lxlk;

    .line 281
    .line 282
    .line 283
    move-result-object v0

    .line 284
    throw v0

    .line 285
    :cond_10
    const/16 v2, 0x39

    .line 286
    .line 287
    if-gt v15, v2, :cond_23

    .line 288
    .line 289
    add-int/lit8 v15, v15, -0x30

    .line 290
    .line 291
    :goto_8
    if-ne v7, v11, :cond_11

    .line 292
    .line 293
    new-instance v2, Lxir;

    .line 294
    .line 295
    const/4 v7, -0x1

    .line 296
    invoke-direct {v2, v12, v15, v7}, Lxir;-><init>(III)V

    .line 297
    .line 298
    .line 299
    goto :goto_9

    .line 300
    :cond_11
    add-int/lit8 v2, v7, 0x1

    .line 301
    .line 302
    invoke-virtual {v1, v7}, Ljava/lang/String;->charAt(I)C

    .line 303
    .line 304
    .line 305
    move-result v4

    .line 306
    if-ne v4, v13, :cond_20

    .line 307
    .line 308
    new-instance v4, Lxir;

    .line 309
    .line 310
    invoke-static {v1, v2, v11}, Lxir;->b(Ljava/lang/String;II)I

    .line 311
    .line 312
    .line 313
    move-result v2

    .line 314
    invoke-direct {v4, v12, v15, v2}, Lxir;-><init>(III)V

    .line 315
    .line 316
    .line 317
    move-object v2, v4

    .line 318
    :goto_9
    or-int/lit8 v4, v9, 0x20

    .line 319
    .line 320
    sget-object v7, Lxiq;->k:[Lxiq;

    .line 321
    .line 322
    add-int/lit8 v4, v4, -0x61

    .line 323
    .line 324
    aget-object v4, v7, v4

    .line 325
    .line 326
    if-nez v10, :cond_13

    .line 327
    .line 328
    const/4 v7, 0x0

    .line 329
    if-eqz v4, :cond_12

    .line 330
    .line 331
    iget v8, v4, Lxiq;->n:I

    .line 332
    .line 333
    const/16 v10, 0x80

    .line 334
    .line 335
    and-int/2addr v8, v10

    .line 336
    if-nez v8, :cond_13

    .line 337
    .line 338
    :cond_12
    move-object v4, v7

    .line 339
    :cond_13
    add-int/lit8 v7, v11, 0x1

    .line 340
    .line 341
    if-eqz v4, :cond_16

    .line 342
    .line 343
    iget v8, v4, Lxiq;->n:I

    .line 344
    .line 345
    iget-object v9, v4, Lxiq;->m:Lxis;

    .line 346
    .line 347
    iget-boolean v9, v9, Lxis;->f:Z

    .line 348
    .line 349
    invoke-virtual {v2, v8, v9}, Lxir;->e(IZ)Z

    .line 350
    .line 351
    .line 352
    move-result v8

    .line 353
    if-eqz v8, :cond_15

    .line 354
    .line 355
    sget-object v8, Lxlf;->c:Ljava/util/Map;

    .line 356
    .line 357
    const/16 v8, 0xa

    .line 358
    .line 359
    if-ge v6, v8, :cond_14

    .line 360
    .line 361
    invoke-virtual {v2}, Lxir;->c()Z

    .line 362
    .line 363
    .line 364
    move-result v8

    .line 365
    if-eqz v8, :cond_14

    .line 366
    .line 367
    sget-object v2, Lxlf;->c:Ljava/util/Map;

    .line 368
    .line 369
    invoke-interface {v2, v4}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 370
    .line 371
    .line 372
    move-result-object v2

    .line 373
    check-cast v2, [Lxlf;

    .line 374
    .line 375
    const-string v4, "default parameter"

    .line 376
    .line 377
    invoke-static {v2, v4}, Lxku;->g(Ljava/lang/Object;Ljava/lang/String;)V

    .line 378
    .line 379
    .line 380
    aget-object v2, v2, v6

    .line 381
    .line 382
    goto :goto_b

    .line 383
    :cond_14
    new-instance v8, Lxlf;

    .line 384
    .line 385
    invoke-direct {v8, v6, v4, v2}, Lxlf;-><init>(ILxiq;Lxir;)V

    .line 386
    .line 387
    .line 388
    goto :goto_a

    .line 389
    :cond_15
    const-string v0, "invalid format specifier"

    .line 390
    .line 391
    invoke-static {v0, v1, v3, v7}, Lxlk;->b(Ljava/lang/String;Ljava/lang/String;II)Lxlk;

    .line 392
    .line 393
    .line 394
    move-result-object v0

    .line 395
    throw v0

    .line 396
    :cond_16
    const/16 v4, 0x74

    .line 397
    .line 398
    const/16 v8, 0xa0

    .line 399
    .line 400
    const-string v10, "invalid format specification"

    .line 401
    .line 402
    if-eq v9, v4, :cond_19

    .line 403
    .line 404
    const/16 v4, 0x54

    .line 405
    .line 406
    if-eq v9, v4, :cond_19

    .line 407
    .line 408
    const/16 v4, 0x68

    .line 409
    .line 410
    if-eq v9, v4, :cond_17

    .line 411
    .line 412
    const/16 v4, 0x48

    .line 413
    .line 414
    if-eq v9, v4, :cond_17

    .line 415
    .line 416
    invoke-static {v10, v1, v3, v7}, Lxlk;->b(Ljava/lang/String;Ljava/lang/String;II)Lxlk;

    .line 417
    .line 418
    .line 419
    move-result-object v0

    .line 420
    throw v0

    .line 421
    :cond_17
    const/4 v4, 0x0

    .line 422
    invoke-virtual {v2, v8, v4}, Lxir;->e(IZ)Z

    .line 423
    .line 424
    .line 425
    move-result v8

    .line 426
    if-eqz v8, :cond_18

    .line 427
    .line 428
    new-instance v8, Lxlg;

    .line 429
    .line 430
    invoke-direct {v8, v2, v6}, Lxlg;-><init>(Lxir;I)V

    .line 431
    .line 432
    .line 433
    :goto_a
    move-object v2, v8

    .line 434
    goto :goto_b

    .line 435
    :cond_18
    invoke-static {v10, v1, v3, v7}, Lxlk;->b(Ljava/lang/String;Ljava/lang/String;II)Lxlk;

    .line 436
    .line 437
    .line 438
    move-result-object v0

    .line 439
    throw v0

    .line 440
    :cond_19
    const/4 v4, 0x0

    .line 441
    invoke-virtual {v2, v8, v4}, Lxir;->e(IZ)Z

    .line 442
    .line 443
    .line 444
    move-result v8

    .line 445
    if-eqz v8, :cond_1f

    .line 446
    .line 447
    add-int/lit8 v11, v11, 0x2

    .line 448
    .line 449
    invoke-virtual {v1}, Ljava/lang/String;->length()I

    .line 450
    .line 451
    .line 452
    move-result v4

    .line 453
    if-gt v11, v4, :cond_1e

    .line 454
    .line 455
    invoke-virtual {v1, v7}, Ljava/lang/String;->charAt(I)C

    .line 456
    .line 457
    .line 458
    move-result v4

    .line 459
    sget-object v8, Lxlc;->F:Ljava/util/Map;

    .line 460
    .line 461
    invoke-static {v4}, Ljava/lang/Character;->valueOf(C)Ljava/lang/Character;

    .line 462
    .line 463
    .line 464
    move-result-object v4

    .line 465
    invoke-interface {v8, v4}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 466
    .line 467
    .line 468
    move-result-object v4

    .line 469
    check-cast v4, Lxlc;

    .line 470
    .line 471
    if-eqz v4, :cond_1d

    .line 472
    .line 473
    new-instance v7, Lxld;

    .line 474
    .line 475
    invoke-direct {v7, v2, v6, v4}, Lxld;-><init>(Lxir;ILxlc;)V

    .line 476
    .line 477
    .line 478
    move-object v2, v7

    .line 479
    move v7, v11

    .line 480
    :goto_b
    iget v4, v2, Lxle;->a:I

    .line 481
    .line 482
    if-ge v4, v14, :cond_1a

    .line 483
    .line 484
    iget v8, v0, Lxli;->a:I

    .line 485
    .line 486
    shl-int v9, v16, v4

    .line 487
    .line 488
    or-int/2addr v8, v9

    .line 489
    iput v8, v0, Lxli;->a:I

    .line 490
    .line 491
    :cond_1a
    iget v8, v0, Lxli;->b:I

    .line 492
    .line 493
    invoke-static {v8, v4}, Ljava/lang/Math;->max(II)I

    .line 494
    .line 495
    .line 496
    move-result v8

    .line 497
    iput v8, v0, Lxli;->b:I

    .line 498
    .line 499
    invoke-virtual {v0}, Lxli;->a()Lxlj;

    .line 500
    .line 501
    .line 502
    move-result-object v8

    .line 503
    invoke-virtual {v0}, Lxli;->b()Ljava/lang/String;

    .line 504
    .line 505
    .line 506
    move-result-object v9

    .line 507
    iget v10, v0, Lxli;->e:I

    .line 508
    .line 509
    iget-object v11, v0, Lxli;->d:Ljava/lang/StringBuilder;

    .line 510
    .line 511
    invoke-virtual {v8, v11, v9, v10, v3}, Lxlj;->a(Ljava/lang/StringBuilder;Ljava/lang/String;II)V

    .line 512
    .line 513
    .line 514
    iget-object v3, v0, Lxli;->c:[Ljava/lang/Object;

    .line 515
    .line 516
    array-length v8, v3

    .line 517
    if-ge v4, v8, :cond_1c

    .line 518
    .line 519
    aget-object v3, v3, v4

    .line 520
    .line 521
    if-eqz v3, :cond_1b

    .line 522
    .line 523
    invoke-virtual {v2, v0, v3}, Lxle;->a(Lxli;Ljava/lang/Object;)V

    .line 524
    .line 525
    .line 526
    goto :goto_c

    .line 527
    :cond_1b
    const-string v2, "null"

    .line 528
    .line 529
    invoke-virtual {v11, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 530
    .line 531
    .line 532
    goto :goto_c

    .line 533
    :cond_1c
    const-string v2, "[ERROR: MISSING LOG ARGUMENT]"

    .line 534
    .line 535
    invoke-virtual {v11, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 536
    .line 537
    .line 538
    :goto_c
    iput v7, v0, Lxli;->e:I

    .line 539
    .line 540
    invoke-static {v1, v7}, Lxll;->b(Ljava/lang/String;I)I

    .line 541
    .line 542
    .line 543
    move-result v3

    .line 544
    const/4 v2, 0x0

    .line 545
    const/4 v4, -0x1

    .line 546
    goto/16 :goto_0

    .line 547
    .line 548
    :cond_1d
    const-string v0, "illegal date/time conversion"

    .line 549
    .line 550
    invoke-static {v0, v1, v7}, Lxlk;->a(Ljava/lang/String;Ljava/lang/String;I)Lxlk;

    .line 551
    .line 552
    .line 553
    move-result-object v0

    .line 554
    throw v0

    .line 555
    :cond_1e
    const-string v0, "truncated format specifier"

    .line 556
    .line 557
    invoke-static {v0, v1, v3}, Lxlk;->a(Ljava/lang/String;Ljava/lang/String;I)Lxlk;

    .line 558
    .line 559
    .line 560
    move-result-object v0

    .line 561
    throw v0

    .line 562
    :cond_1f
    invoke-static {v10, v1, v3, v7}, Lxlk;->b(Ljava/lang/String;Ljava/lang/String;II)Lxlk;

    .line 563
    .line 564
    .line 565
    move-result-object v0

    .line 566
    throw v0

    .line 567
    :cond_20
    add-int/lit8 v4, v4, -0x30

    .line 568
    .line 569
    int-to-char v4, v4

    .line 570
    const/16 v13, 0xa

    .line 571
    .line 572
    if-ge v4, v13, :cond_22

    .line 573
    .line 574
    mul-int/lit8 v15, v15, 0xa

    .line 575
    .line 576
    add-int/2addr v15, v4

    .line 577
    const v4, 0xf423f

    .line 578
    .line 579
    .line 580
    if-gt v15, v4, :cond_21

    .line 581
    .line 582
    move v7, v2

    .line 583
    const/16 v13, 0x2e

    .line 584
    .line 585
    goto/16 :goto_8

    .line 586
    .line 587
    :cond_21
    const-string v0, "width too large"

    .line 588
    .line 589
    invoke-static {v0, v1, v8, v11}, Lxlk;->b(Ljava/lang/String;Ljava/lang/String;II)Lxlk;

    .line 590
    .line 591
    .line 592
    move-result-object v0

    .line 593
    throw v0

    .line 594
    :cond_22
    const-string v0, "invalid width character"

    .line 595
    .line 596
    invoke-static {v0, v1, v7}, Lxlk;->a(Ljava/lang/String;Ljava/lang/String;I)Lxlk;

    .line 597
    .line 598
    .line 599
    move-result-object v0

    .line 600
    throw v0

    .line 601
    :cond_23
    invoke-static {v4, v1, v8}, Lxlk;->a(Ljava/lang/String;Ljava/lang/String;I)Lxlk;

    .line 602
    .line 603
    .line 604
    move-result-object v0

    .line 605
    throw v0

    .line 606
    :cond_24
    add-int/lit8 v11, v11, 0x1

    .line 607
    .line 608
    const/4 v4, -0x1

    .line 609
    goto/16 :goto_4

    .line 610
    .line 611
    :cond_25
    invoke-static {v12, v1, v3}, Lxlk;->c(Ljava/lang/String;Ljava/lang/String;I)Lxlk;

    .line 612
    .line 613
    .line 614
    move-result-object v0

    .line 615
    throw v0

    .line 616
    :cond_26
    invoke-static {v12, v1, v3}, Lxlk;->c(Ljava/lang/String;Ljava/lang/String;I)Lxlk;

    .line 617
    .line 618
    .line 619
    move-result-object v0

    .line 620
    throw v0

    .line 621
    :cond_27
    move/from16 v16, v7

    .line 622
    .line 623
    iget v1, v0, Lxli;->a:I

    .line 624
    .line 625
    add-int/lit8 v2, v1, 0x1

    .line 626
    .line 627
    and-int/2addr v2, v1

    .line 628
    if-nez v2, :cond_29

    .line 629
    .line 630
    iget v2, v0, Lxli;->b:I

    .line 631
    .line 632
    const/16 v3, 0x1f

    .line 633
    .line 634
    if-le v2, v3, :cond_28

    .line 635
    .line 636
    const/4 v7, -0x1

    .line 637
    if-ne v1, v7, :cond_29

    .line 638
    .line 639
    :cond_28
    invoke-virtual {v0}, Lxli;->a()Lxlj;

    .line 640
    .line 641
    .line 642
    move-result-object v1

    .line 643
    invoke-virtual {v0}, Lxli;->b()Ljava/lang/String;

    .line 644
    .line 645
    .line 646
    move-result-object v2

    .line 647
    iget v3, v0, Lxli;->e:I

    .line 648
    .line 649
    invoke-virtual {v0}, Lxli;->b()Ljava/lang/String;

    .line 650
    .line 651
    .line 652
    move-result-object v4

    .line 653
    invoke-virtual {v4}, Ljava/lang/String;->length()I

    .line 654
    .line 655
    .line 656
    move-result v4

    .line 657
    iget-object v5, v0, Lxli;->d:Ljava/lang/StringBuilder;

    .line 658
    .line 659
    invoke-virtual {v1, v5, v2, v3, v4}, Lxlj;->a(Ljava/lang/StringBuilder;Ljava/lang/String;II)V

    .line 660
    .line 661
    .line 662
    invoke-interface/range {p0 .. p0}, Lxiu;->Z()[Ljava/lang/Object;

    .line 663
    .line 664
    .line 665
    move-result-object v1

    .line 666
    array-length v1, v1

    .line 667
    iget v0, v0, Lxli;->b:I

    .line 668
    .line 669
    add-int/lit8 v0, v0, 0x1

    .line 670
    .line 671
    if-le v1, v0, :cond_2b

    .line 672
    .line 673
    const-string v0, " [ERROR: UNUSED LOG ARGUMENTS]"

    .line 674
    .line 675
    invoke-virtual {v5, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 676
    .line 677
    .line 678
    goto :goto_e

    .line 679
    :cond_29
    not-int v0, v1

    .line 680
    invoke-static {v0}, Ljava/lang/Integer;->numberOfTrailingZeros(I)I

    .line 681
    .line 682
    .line 683
    move-result v0

    .line 684
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 685
    .line 686
    .line 687
    move-result-object v0

    .line 688
    move/from16 v1, v16

    .line 689
    .line 690
    new-array v1, v1, [Ljava/lang/Object;

    .line 691
    .line 692
    const/4 v4, 0x0

    .line 693
    aput-object v0, v1, v4

    .line 694
    .line 695
    const-string v0, "unreferenced arguments [first missing index=%d]"

    .line 696
    .line 697
    invoke-static {v0, v1}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 698
    .line 699
    .line 700
    move-result-object v0

    .line 701
    new-instance v1, Lxlk;

    .line 702
    .line 703
    invoke-direct {v1, v0}, Lxlk;-><init>(Ljava/lang/String;)V

    .line 704
    .line 705
    .line 706
    throw v1

    .line 707
    :cond_2a
    invoke-interface/range {p0 .. p0}, Lxiu;->n()Ljava/lang/Object;

    .line 708
    .line 709
    .line 710
    move-result-object v2

    .line 711
    :try_start_0
    invoke-static {v2}, Lxix;->c(Ljava/lang/Object;)Ljava/lang/String;

    .line 712
    .line 713
    .line 714
    move-result-object v0
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_0

    .line 715
    goto :goto_d

    .line 716
    :catch_0
    move-exception v0

    .line 717
    invoke-static {v2, v0}, Lxix;->a(Ljava/lang/Object;Ljava/lang/RuntimeException;)Ljava/lang/String;

    .line 718
    .line 719
    .line 720
    move-result-object v0

    .line 721
    :goto_d
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 722
    .line 723
    .line 724
    :cond_2b
    :goto_e
    return-void
.end method


# virtual methods
.method public final a()Lxlj;
    .locals 0

    .line 1
    iget-object p0, p0, Lxli;->f:Lxjw;

    .line 2
    .line 3
    iget-object p0, p0, Lxjw;->a:Lxlj;

    .line 4
    .line 5
    return-object p0
.end method

.method public final b()Ljava/lang/String;
    .locals 0

    .line 1
    iget-object p0, p0, Lxli;->f:Lxjw;

    .line 2
    .line 3
    iget-object p0, p0, Lxjw;->b:Ljava/lang/String;

    .line 4
    .line 5
    return-object p0
.end method

.method public final d(Ljava/lang/Object;Lxiq;Lxir;)V
    .locals 6

    .line 1
    iget-object v0, p2, Lxiq;->m:Lxis;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/lang/Enum;->ordinal()I

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    const/4 v1, 0x4

    .line 8
    const/4 v2, 0x3

    .line 9
    const/4 v3, 0x2

    .line 10
    const/4 v4, 0x0

    .line 11
    const/4 v5, 0x1

    .line 12
    if-eqz v0, :cond_8

    .line 13
    .line 14
    if-eq v0, v5, :cond_7

    .line 15
    .line 16
    if-eq v0, v3, :cond_2

    .line 17
    .line 18
    if-eq v0, v2, :cond_1

    .line 19
    .line 20
    if-ne v0, v1, :cond_0

    .line 21
    .line 22
    instance-of v0, p1, Ljava/lang/Double;

    .line 23
    .line 24
    if-nez v0, :cond_3

    .line 25
    .line 26
    instance-of v0, p1, Ljava/lang/Float;

    .line 27
    .line 28
    if-nez v0, :cond_3

    .line 29
    .line 30
    instance-of v0, p1, Ljava/math/BigDecimal;

    .line 31
    .line 32
    if-eqz v0, :cond_5

    .line 33
    .line 34
    goto :goto_0

    .line 35
    :cond_0
    const/4 p0, 0x0

    .line 36
    throw p0

    .line 37
    :cond_1
    instance-of v0, p1, Ljava/lang/Integer;

    .line 38
    .line 39
    if-nez v0, :cond_3

    .line 40
    .line 41
    instance-of v0, p1, Ljava/lang/Long;

    .line 42
    .line 43
    if-nez v0, :cond_3

    .line 44
    .line 45
    instance-of v0, p1, Ljava/lang/Byte;

    .line 46
    .line 47
    if-nez v0, :cond_3

    .line 48
    .line 49
    instance-of v0, p1, Ljava/lang/Short;

    .line 50
    .line 51
    if-nez v0, :cond_3

    .line 52
    .line 53
    instance-of v0, p1, Ljava/math/BigInteger;

    .line 54
    .line 55
    if-eqz v0, :cond_5

    .line 56
    .line 57
    goto :goto_0

    .line 58
    :cond_2
    instance-of v0, p1, Ljava/lang/Character;

    .line 59
    .line 60
    if-eqz v0, :cond_4

    .line 61
    .line 62
    :cond_3
    :goto_0
    move v0, v5

    .line 63
    goto :goto_1

    .line 64
    :cond_4
    instance-of v0, p1, Ljava/lang/Integer;

    .line 65
    .line 66
    if-nez v0, :cond_6

    .line 67
    .line 68
    instance-of v0, p1, Ljava/lang/Byte;

    .line 69
    .line 70
    if-nez v0, :cond_6

    .line 71
    .line 72
    instance-of v0, p1, Ljava/lang/Short;

    .line 73
    .line 74
    if-nez v0, :cond_6

    .line 75
    .line 76
    :cond_5
    move v0, v4

    .line 77
    goto :goto_1

    .line 78
    :cond_6
    move-object v0, p1

    .line 79
    check-cast v0, Ljava/lang/Number;

    .line 80
    .line 81
    invoke-virtual {v0}, Ljava/lang/Number;->intValue()I

    .line 82
    .line 83
    .line 84
    move-result v0

    .line 85
    invoke-static {v0}, Ljava/lang/Character;->isValidCodePoint(I)Z

    .line 86
    .line 87
    .line 88
    move-result v0

    .line 89
    goto :goto_1

    .line 90
    :cond_7
    instance-of v0, p1, Ljava/lang/Boolean;

    .line 91
    .line 92
    :goto_1
    if-nez v0, :cond_8

    .line 93
    .line 94
    iget-object p0, p0, Lxli;->d:Ljava/lang/StringBuilder;

    .line 95
    .line 96
    iget-object p2, p2, Lxiq;->o:Ljava/lang/String;

    .line 97
    .line 98
    invoke-static {p0, p1, p2}, Lxli;->c(Ljava/lang/StringBuilder;Ljava/lang/Object;Ljava/lang/String;)V

    .line 99
    .line 100
    .line 101
    return-void

    .line 102
    :cond_8
    iget-object p0, p0, Lxli;->d:Ljava/lang/StringBuilder;

    .line 103
    .line 104
    invoke-virtual {p2}, Lxiq;->ordinal()I

    .line 105
    .line 106
    .line 107
    move-result v0

    .line 108
    if-eqz v0, :cond_16

    .line 109
    .line 110
    if-eq v0, v5, :cond_15

    .line 111
    .line 112
    if-eq v0, v3, :cond_12

    .line 113
    .line 114
    if-eq v0, v2, :cond_15

    .line 115
    .line 116
    const/4 v1, 0x5

    .line 117
    if-ne v0, v1, :cond_17

    .line 118
    .line 119
    invoke-virtual {p3}, Lxir;->c()Z

    .line 120
    .line 121
    .line 122
    move-result v0

    .line 123
    if-nez v0, :cond_a

    .line 124
    .line 125
    iget v0, p3, Lxir;->b:I

    .line 126
    .line 127
    and-int/lit16 v1, v0, 0x80

    .line 128
    .line 129
    if-nez v1, :cond_9

    .line 130
    .line 131
    sget-object v0, Lxir;->a:Lxir;

    .line 132
    .line 133
    goto :goto_2

    .line 134
    :cond_9
    const/4 v2, -0x1

    .line 135
    if-ne v1, v0, :cond_b

    .line 136
    .line 137
    iget v0, p3, Lxir;->c:I

    .line 138
    .line 139
    if-ne v0, v2, :cond_b

    .line 140
    .line 141
    iget v0, p3, Lxir;->d:I

    .line 142
    .line 143
    if-ne v0, v2, :cond_b

    .line 144
    .line 145
    :cond_a
    move-object v0, p3

    .line 146
    goto :goto_2

    .line 147
    :cond_b
    new-instance v0, Lxir;

    .line 148
    .line 149
    invoke-direct {v0, v1, v2, v2}, Lxir;-><init>(III)V

    .line 150
    .line 151
    .line 152
    :goto_2
    invoke-virtual {v0, p3}, Lxir;->equals(Ljava/lang/Object;)Z

    .line 153
    .line 154
    .line 155
    move-result v0

    .line 156
    if-eqz v0, :cond_17

    .line 157
    .line 158
    check-cast p1, Ljava/lang/Number;

    .line 159
    .line 160
    invoke-virtual {p3}, Lxir;->d()Z

    .line 161
    .line 162
    .line 163
    move-result p2

    .line 164
    invoke-virtual {p1}, Ljava/lang/Number;->longValue()J

    .line 165
    .line 166
    .line 167
    move-result-wide v0

    .line 168
    instance-of p3, p1, Ljava/lang/Long;

    .line 169
    .line 170
    if-eqz p3, :cond_c

    .line 171
    .line 172
    invoke-static {p0, v0, v1, p2}, Lxix;->d(Ljava/lang/StringBuilder;JZ)V

    .line 173
    .line 174
    .line 175
    return-void

    .line 176
    :cond_c
    instance-of p3, p1, Ljava/lang/Integer;

    .line 177
    .line 178
    if-eqz p3, :cond_d

    .line 179
    .line 180
    const-wide v2, 0xffffffffL

    .line 181
    .line 182
    .line 183
    .line 184
    .line 185
    and-long/2addr v0, v2

    .line 186
    invoke-static {p0, v0, v1, p2}, Lxix;->d(Ljava/lang/StringBuilder;JZ)V

    .line 187
    .line 188
    .line 189
    return-void

    .line 190
    :cond_d
    instance-of p3, p1, Ljava/lang/Byte;

    .line 191
    .line 192
    if-eqz p3, :cond_e

    .line 193
    .line 194
    const-wide/16 v2, 0xff

    .line 195
    .line 196
    and-long/2addr v0, v2

    .line 197
    invoke-static {p0, v0, v1, p2}, Lxix;->d(Ljava/lang/StringBuilder;JZ)V

    .line 198
    .line 199
    .line 200
    return-void

    .line 201
    :cond_e
    instance-of p3, p1, Ljava/lang/Short;

    .line 202
    .line 203
    if-eqz p3, :cond_f

    .line 204
    .line 205
    const-wide/32 v2, 0xffff

    .line 206
    .line 207
    .line 208
    and-long/2addr v0, v2

    .line 209
    invoke-static {p0, v0, v1, p2}, Lxix;->d(Ljava/lang/StringBuilder;JZ)V

    .line 210
    .line 211
    .line 212
    return-void

    .line 213
    :cond_f
    instance-of p3, p1, Ljava/math/BigInteger;

    .line 214
    .line 215
    if-eqz p3, :cond_11

    .line 216
    .line 217
    check-cast p1, Ljava/math/BigInteger;

    .line 218
    .line 219
    const/16 p3, 0x10

    .line 220
    .line 221
    invoke-virtual {p1, p3}, Ljava/math/BigInteger;->toString(I)Ljava/lang/String;

    .line 222
    .line 223
    .line 224
    move-result-object p1

    .line 225
    if-eqz p2, :cond_10

    .line 226
    .line 227
    sget-object p2, Lxix;->a:Ljava/util/Locale;

    .line 228
    .line 229
    invoke-virtual {p1, p2}, Ljava/lang/String;->toUpperCase(Ljava/util/Locale;)Ljava/lang/String;

    .line 230
    .line 231
    .line 232
    move-result-object p1

    .line 233
    :cond_10
    invoke-virtual {p0, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 234
    .line 235
    .line 236
    return-void

    .line 237
    :cond_11
    invoke-virtual {p1}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 238
    .line 239
    .line 240
    move-result-object p0

    .line 241
    new-instance p1, Ljava/lang/IllegalStateException;

    .line 242
    .line 243
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 244
    .line 245
    .line 246
    move-result-object p0

    .line 247
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 248
    .line 249
    .line 250
    move-result-object p0

    .line 251
    const-string p2, "unsupported number type: "

    .line 252
    .line 253
    invoke-virtual {p2, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 254
    .line 255
    .line 256
    move-result-object p0

    .line 257
    invoke-direct {p1, p0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 258
    .line 259
    .line 260
    throw p1

    .line 261
    :cond_12
    invoke-virtual {p3}, Lxir;->c()Z

    .line 262
    .line 263
    .line 264
    move-result v0

    .line 265
    if-eqz v0, :cond_17

    .line 266
    .line 267
    instance-of p2, p1, Ljava/lang/Character;

    .line 268
    .line 269
    if-eqz p2, :cond_13

    .line 270
    .line 271
    invoke-virtual {p0, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 272
    .line 273
    .line 274
    return-void

    .line 275
    :cond_13
    check-cast p1, Ljava/lang/Number;

    .line 276
    .line 277
    invoke-virtual {p1}, Ljava/lang/Number;->intValue()I

    .line 278
    .line 279
    .line 280
    move-result p1

    .line 281
    ushr-int/lit8 p2, p1, 0x10

    .line 282
    .line 283
    if-nez p2, :cond_14

    .line 284
    .line 285
    int-to-char p1, p1

    .line 286
    invoke-virtual {p0, p1}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 287
    .line 288
    .line 289
    return-void

    .line 290
    :cond_14
    invoke-static {p1}, Ljava/lang/Character;->toChars(I)[C

    .line 291
    .line 292
    .line 293
    move-result-object p1

    .line 294
    invoke-virtual {p0, p1}, Ljava/lang/StringBuilder;->append([C)Ljava/lang/StringBuilder;

    .line 295
    .line 296
    .line 297
    return-void

    .line 298
    :cond_15
    invoke-virtual {p3}, Lxir;->c()Z

    .line 299
    .line 300
    .line 301
    move-result v0

    .line 302
    if-eqz v0, :cond_17

    .line 303
    .line 304
    invoke-virtual {p0, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 305
    .line 306
    .line 307
    return-void

    .line 308
    :cond_16
    instance-of v0, p1, Ljava/util/Formattable;

    .line 309
    .line 310
    if-nez v0, :cond_1a

    .line 311
    .line 312
    invoke-virtual {p3}, Lxir;->c()Z

    .line 313
    .line 314
    .line 315
    move-result v0

    .line 316
    if-eqz v0, :cond_17

    .line 317
    .line 318
    :try_start_0
    invoke-static {p1}, Lxix;->c(Ljava/lang/Object;)Ljava/lang/String;

    .line 319
    .line 320
    .line 321
    move-result-object p1
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_0

    .line 322
    goto :goto_3

    .line 323
    :catch_0
    move-exception p2

    .line 324
    invoke-static {p1, p2}, Lxix;->a(Ljava/lang/Object;Ljava/lang/RuntimeException;)Ljava/lang/String;

    .line 325
    .line 326
    .line 327
    move-result-object p1

    .line 328
    :goto_3
    invoke-virtual {p0, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 329
    .line 330
    .line 331
    goto :goto_5

    .line 332
    :cond_17
    iget-object v0, p2, Lxiq;->o:Ljava/lang/String;

    .line 333
    .line 334
    invoke-virtual {p3}, Lxir;->c()Z

    .line 335
    .line 336
    .line 337
    move-result v1

    .line 338
    if-nez v1, :cond_19

    .line 339
    .line 340
    iget-char p2, p2, Lxiq;->l:C

    .line 341
    .line 342
    invoke-virtual {p3}, Lxir;->d()Z

    .line 343
    .line 344
    .line 345
    move-result v0

    .line 346
    if-eqz v0, :cond_18

    .line 347
    .line 348
    const v0, 0xffdf

    .line 349
    .line 350
    .line 351
    and-int/2addr p2, v0

    .line 352
    :cond_18
    new-instance v0, Ljava/lang/StringBuilder;

    .line 353
    .line 354
    const-string v1, "%"

    .line 355
    .line 356
    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 357
    .line 358
    .line 359
    invoke-virtual {p3, v0}, Lxir;->f(Ljava/lang/StringBuilder;)V

    .line 360
    .line 361
    .line 362
    int-to-char p2, p2

    .line 363
    invoke-virtual {v0, p2}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 364
    .line 365
    .line 366
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 367
    .line 368
    .line 369
    move-result-object v0

    .line 370
    :cond_19
    sget-object p2, Lxix;->a:Ljava/util/Locale;

    .line 371
    .line 372
    new-array p3, v5, [Ljava/lang/Object;

    .line 373
    .line 374
    aput-object p1, p3, v4

    .line 375
    .line 376
    invoke-static {p2, v0, p3}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 377
    .line 378
    .line 379
    move-result-object p1

    .line 380
    invoke-virtual {p0, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 381
    .line 382
    .line 383
    goto :goto_5

    .line 384
    :cond_1a
    check-cast p1, Ljava/util/Formattable;

    .line 385
    .line 386
    iget p2, p3, Lxir;->b:I

    .line 387
    .line 388
    and-int/lit16 v0, p2, 0xa2

    .line 389
    .line 390
    if-eqz v0, :cond_1e

    .line 391
    .line 392
    and-int/lit8 v0, p2, 0x20

    .line 393
    .line 394
    if-nez v0, :cond_1b

    .line 395
    .line 396
    move v5, v4

    .line 397
    :cond_1b
    and-int/lit16 v0, p2, 0x80

    .line 398
    .line 399
    if-eqz v0, :cond_1c

    .line 400
    .line 401
    move v0, v3

    .line 402
    goto :goto_4

    .line 403
    :cond_1c
    move v0, v4

    .line 404
    :goto_4
    and-int/2addr p2, v3

    .line 405
    if-nez p2, :cond_1d

    .line 406
    .line 407
    move v1, v4

    .line 408
    :cond_1d
    or-int/2addr v5, v0

    .line 409
    or-int v0, v5, v1

    .line 410
    .line 411
    :cond_1e
    invoke-virtual {p0}, Ljava/lang/StringBuilder;->length()I

    .line 412
    .line 413
    .line 414
    move-result p2

    .line 415
    new-instance v1, Ljava/util/Formatter;

    .line 416
    .line 417
    sget-object v2, Lxix;->a:Ljava/util/Locale;

    .line 418
    .line 419
    invoke-direct {v1, p0, v2}, Ljava/util/Formatter;-><init>(Ljava/lang/Appendable;Ljava/util/Locale;)V

    .line 420
    .line 421
    .line 422
    :try_start_1
    iget v2, p3, Lxir;->c:I

    .line 423
    .line 424
    iget p3, p3, Lxir;->d:I

    .line 425
    .line 426
    invoke-interface {p1, v1, v0, v2, p3}, Ljava/util/Formattable;->formatTo(Ljava/util/Formatter;III)V
    :try_end_1
    .catch Ljava/lang/RuntimeException; {:try_start_1 .. :try_end_1} :catch_1

    .line 427
    .line 428
    .line 429
    goto :goto_5

    .line 430
    :catch_1
    move-exception p3

    .line 431
    invoke-virtual {p0, p2}, Ljava/lang/StringBuilder;->setLength(I)V

    .line 432
    .line 433
    .line 434
    :try_start_2
    invoke-virtual {v1}, Ljava/util/Formatter;->out()Ljava/lang/Appendable;

    .line 435
    .line 436
    .line 437
    move-result-object p0

    .line 438
    invoke-static {p1, p3}, Lxix;->a(Ljava/lang/Object;Ljava/lang/RuntimeException;)Ljava/lang/String;

    .line 439
    .line 440
    .line 441
    move-result-object p1

    .line 442
    invoke-interface {p0, p1}, Ljava/lang/Appendable;->append(Ljava/lang/CharSequence;)Ljava/lang/Appendable;
    :try_end_2
    .catch Ljava/io/IOException; {:try_start_2 .. :try_end_2} :catch_2

    .line 443
    .line 444
    .line 445
    :catch_2
    :goto_5
    return-void
.end method
