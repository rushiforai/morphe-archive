.class public final Lyzw;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lyzu;


# instance fields
.field private final synthetic $cid:I


# direct methods
.method public constructor <init>(I)V
    .locals 0

    .line 1
    iput p1, p0, Lyzw;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method private static final c(Ljava/io/InputStream;B)V
    .locals 1

    .line 1
    and-int/lit8 v0, p1, -0x80

    .line 2
    .line 3
    int-to-byte v0, v0

    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    and-int/lit8 p1, p1, 0x7

    .line 7
    .line 8
    const/4 v0, 0x1

    .line 9
    add-int/2addr p1, v0

    .line 10
    shl-int/2addr v0, p1

    .line 11
    mul-int/lit8 v0, v0, 0x3

    .line 12
    .line 13
    invoke-static {p0, v0}, Lyxc;->o(Ljava/io/InputStream;I)V

    .line 14
    .line 15
    .line 16
    :cond_0
    return-void
.end method


# virtual methods
.method public final a()Lyzo;
    .locals 1

    .line 1
    iget p0, p0, Lyzw;->$cid:I

    .line 2
    .line 3
    if-eqz p0, :cond_2

    .line 4
    .line 5
    const/4 v0, 0x1

    .line 6
    if-eq p0, v0, :cond_1

    .line 7
    .line 8
    const/4 v0, 0x2

    .line 9
    if-eq p0, v0, :cond_0

    .line 10
    .line 11
    sget-object p0, Lyzy;->a:Lyzy;

    .line 12
    .line 13
    goto :goto_0

    .line 14
    :cond_0
    sget-object p0, Lyzx;->a:Lyzx;

    .line 15
    .line 16
    goto :goto_0

    .line 17
    :cond_1
    sget-object p0, Lyzq;->a:Lyzq;

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_2
    sget-object p0, Lyzv;->a:Lyzv;

    .line 21
    .line 22
    :goto_0
    return-object p0
.end method

.method public final b(Ljava/io/InputStream;)Lyzs;
    .locals 16

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    iget v0, v0, Lyzw;->$cid:I

    .line 6
    .line 7
    const/4 v2, 0x0

    .line 8
    const/4 v3, -0x1

    .line 9
    const/4 v4, 0x1

    .line 10
    const/4 v5, 0x0

    .line 11
    if-eqz v0, :cond_1b

    .line 12
    .line 13
    const-string v6, "getBytes(...)"

    .line 14
    .line 15
    const/4 v7, 0x2

    .line 16
    const/4 v8, 0x4

    .line 17
    if-eq v0, v4, :cond_10

    .line 18
    .line 19
    const-string v9, "XMP chunk is too large to process"

    .line 20
    .line 21
    const v10, -0x7fff0003

    .line 22
    .line 23
    .line 24
    const/high16 v11, -0x80000000

    .line 25
    .line 26
    if-eq v0, v7, :cond_6

    .line 27
    .line 28
    sget-object v0, Lyzy;->a:Lyzy;

    .line 29
    .line 30
    invoke-static {v0, v1}, Lyxc;->l(Lyzo;Ljava/io/InputStream;)[B

    .line 31
    .line 32
    .line 33
    move-result-object v0

    .line 34
    if-eqz v0, :cond_5

    .line 35
    .line 36
    new-array v0, v8, [B

    .line 37
    .line 38
    invoke-static {v1, v0}, Lyxc;->p(Ljava/io/InputStream;[B)V

    .line 39
    .line 40
    .line 41
    sget-object v2, Lyzy;->c:[B

    .line 42
    .line 43
    invoke-static {v0, v2}, Ljava/util/Arrays;->equals([B[B)Z

    .line 44
    .line 45
    .line 46
    move-result v2

    .line 47
    if-nez v2, :cond_1f

    .line 48
    .line 49
    sget-object v2, Lyzy;->d:[B

    .line 50
    .line 51
    invoke-static {v0, v2}, Ljava/util/Arrays;->equals([B[B)Z

    .line 52
    .line 53
    .line 54
    move-result v2

    .line 55
    if-nez v2, :cond_1f

    .line 56
    .line 57
    sget-object v2, Lyzy;->e:[B

    .line 58
    .line 59
    invoke-static {v0, v2}, Ljava/util/Arrays;->equals([B[B)Z

    .line 60
    .line 61
    .line 62
    move-result v2

    .line 63
    if-eqz v2, :cond_4

    .line 64
    .line 65
    sget-object v2, Lyzy;->b:Lyzn;

    .line 66
    .line 67
    invoke-static {v1, v2}, Lyxc;->n(Ljava/io/InputStream;Lyzn;)I

    .line 68
    .line 69
    .line 70
    move-result v3

    .line 71
    const/16 v6, 0xa

    .line 72
    .line 73
    if-ne v3, v6, :cond_3

    .line 74
    .line 75
    invoke-static {v1}, Lyxc;->m(Ljava/io/InputStream;)I

    .line 76
    .line 77
    .line 78
    move-result v3

    .line 79
    int-to-byte v3, v3

    .line 80
    and-int/2addr v3, v8

    .line 81
    if-eqz v3, :cond_1f

    .line 82
    .line 83
    const/16 v3, 0x9

    .line 84
    .line 85
    invoke-static {v1, v3}, Lyxc;->o(Ljava/io/InputStream;I)V

    .line 86
    .line 87
    .line 88
    :goto_0
    invoke-virtual {v1, v0}, Ljava/io/InputStream;->read([B)I

    .line 89
    .line 90
    .line 91
    move-result v3

    .line 92
    if-ne v3, v8, :cond_1f

    .line 93
    .line 94
    invoke-static {v1, v2}, Lyxc;->n(Ljava/io/InputStream;Lyzn;)I

    .line 95
    .line 96
    .line 97
    move-result v3

    .line 98
    int-to-long v6, v3

    .line 99
    const-wide/16 v12, 0x1

    .line 100
    .line 101
    and-long/2addr v6, v12

    .line 102
    long-to-int v6, v6

    .line 103
    if-ne v6, v4, :cond_0

    .line 104
    .line 105
    add-int/lit8 v6, v3, 0x1

    .line 106
    .line 107
    goto :goto_1

    .line 108
    :cond_0
    move v6, v3

    .line 109
    :goto_1
    sget-object v7, Lyzy;->f:[B

    .line 110
    .line 111
    invoke-static {v7, v0}, Ljava/util/Arrays;->equals([B[B)Z

    .line 112
    .line 113
    .line 114
    move-result v7

    .line 115
    if-eqz v7, :cond_2

    .line 116
    .line 117
    xor-int/2addr v11, v3

    .line 118
    invoke-static {v11, v10}, Ljava/lang/Integer;->compare(II)I

    .line 119
    .line 120
    .line 121
    move-result v0

    .line 122
    if-gtz v0, :cond_1

    .line 123
    .line 124
    new-array v0, v3, [B

    .line 125
    .line 126
    invoke-static {v1, v0}, Lyxc;->p(Ljava/io/InputStream;[B)V

    .line 127
    .line 128
    .line 129
    invoke-static {v0}, Lzvx;->o([B)Lddi;

    .line 130
    .line 131
    .line 132
    move-result-object v0

    .line 133
    invoke-static {v0}, Lzvx;->p(Lddi;)Lyzs;

    .line 134
    .line 135
    .line 136
    move-result-object v5

    .line 137
    return-object v5

    .line 138
    :cond_1
    new-instance v0, Ljava/io/IOException;

    .line 139
    .line 140
    invoke-direct {v0, v9}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 141
    .line 142
    .line 143
    throw v0

    .line 144
    :cond_2
    invoke-static {v1, v6}, Lyxc;->o(Ljava/io/InputStream;I)V

    .line 145
    .line 146
    .line 147
    goto :goto_0

    .line 148
    :cond_3
    new-instance v0, Ljava/io/IOException;

    .line 149
    .line 150
    const-string v1, "VPX8 chunk is invalid"

    .line 151
    .line 152
    invoke-direct {v0, v1}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 153
    .line 154
    .line 155
    throw v0

    .line 156
    :cond_4
    new-instance v0, Ljava/io/IOException;

    .line 157
    .line 158
    const-string v1, "The first WEBP chunk should be VP8, VP8L, or VP8X"

    .line 159
    .line 160
    invoke-direct {v0, v1}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 161
    .line 162
    .line 163
    throw v0

    .line 164
    :cond_5
    new-instance v0, Ljava/io/IOException;

    .line 165
    .line 166
    const-string v1, "content is not a WEBP"

    .line 167
    .line 168
    invoke-direct {v0, v1}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 169
    .line 170
    .line 171
    throw v0

    .line 172
    :cond_6
    sget-object v0, Lyzx;->a:Lyzx;

    .line 173
    .line 174
    invoke-static {v0, v1}, Lyxc;->l(Lyzo;Ljava/io/InputStream;)[B

    .line 175
    .line 176
    .line 177
    move-result-object v0

    .line 178
    if-eqz v0, :cond_f

    .line 179
    .line 180
    :goto_2
    sget-object v0, Lyzx;->b:Lyzn;

    .line 181
    .line 182
    invoke-static {v1, v0}, Lyxc;->n(Ljava/io/InputStream;Lyzn;)I

    .line 183
    .line 184
    .line 185
    move-result v12

    .line 186
    xor-int v13, v12, v11

    .line 187
    .line 188
    invoke-static {v13, v3}, Ljava/lang/Integer;->compare(II)I

    .line 189
    .line 190
    .line 191
    move-result v14

    .line 192
    if-gtz v14, :cond_e

    .line 193
    .line 194
    invoke-static {v1, v0}, Lyxc;->n(Ljava/io/InputStream;Lyzn;)I

    .line 195
    .line 196
    .line 197
    move-result v14

    .line 198
    const v15, 0x49454e44    # 808164.25f

    .line 199
    .line 200
    .line 201
    if-eq v14, v15, :cond_1f

    .line 202
    .line 203
    const v15, 0x69545874

    .line 204
    .line 205
    .line 206
    if-eq v14, v15, :cond_7

    .line 207
    .line 208
    invoke-static {v1, v12}, Lyzx;->c(Ljava/io/InputStream;I)V

    .line 209
    .line 210
    .line 211
    move/from16 p0, v11

    .line 212
    .line 213
    goto :goto_3

    .line 214
    :cond_7
    const-string v14, "XML:com.adobe.xmp\u0000\u0000\u0000\u0000\u0000"

    .line 215
    .line 216
    sget-object v15, Ladan;->a:Ljava/nio/charset/Charset;

    .line 217
    .line 218
    invoke-virtual {v14, v15}, Ljava/lang/String;->getBytes(Ljava/nio/charset/Charset;)[B

    .line 219
    .line 220
    .line 221
    move-result-object v14

    .line 222
    invoke-static {v14, v6}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 223
    .line 224
    .line 225
    array-length v15, v14

    .line 226
    move/from16 p0, v11

    .line 227
    .line 228
    xor-int v11, v15, p0

    .line 229
    .line 230
    invoke-static {v13, v11}, Ljava/lang/Integer;->compare(II)I

    .line 231
    .line 232
    .line 233
    move-result v11

    .line 234
    if-gez v11, :cond_8

    .line 235
    .line 236
    invoke-static {v1, v12}, Lyzx;->c(Ljava/io/InputStream;I)V

    .line 237
    .line 238
    .line 239
    goto :goto_3

    .line 240
    :cond_8
    new-array v11, v15, [B

    .line 241
    .line 242
    invoke-static {v1, v11}, Lyxc;->p(Ljava/io/InputStream;[B)V

    .line 243
    .line 244
    .line 245
    sub-int/2addr v12, v15

    .line 246
    invoke-static {v14, v11}, Ljava/util/Arrays;->equals([B[B)Z

    .line 247
    .line 248
    .line 249
    move-result v14

    .line 250
    if-nez v14, :cond_9

    .line 251
    .line 252
    invoke-static {v1, v12}, Lyzx;->c(Ljava/io/InputStream;I)V

    .line 253
    .line 254
    .line 255
    :goto_3
    move/from16 v11, p0

    .line 256
    .line 257
    goto :goto_2

    .line 258
    :cond_9
    invoke-static {v13, v10}, Ljava/lang/Integer;->compare(II)I

    .line 259
    .line 260
    .line 261
    move-result v3

    .line 262
    if-gtz v3, :cond_d

    .line 263
    .line 264
    new-array v3, v12, [B

    .line 265
    .line 266
    invoke-static {v1, v3}, Lyxc;->p(Ljava/io/InputStream;[B)V

    .line 267
    .line 268
    .line 269
    invoke-static {v1, v0}, Lyxc;->n(Ljava/io/InputStream;Lyzn;)I

    .line 270
    .line 271
    .line 272
    move-result v1

    .line 273
    new-instance v5, Ljava/util/zip/CRC32;

    .line 274
    .line 275
    invoke-direct {v5}, Ljava/util/zip/CRC32;-><init>()V

    .line 276
    .line 277
    .line 278
    const-string v6, "byteOrder"

    .line 279
    .line 280
    invoke-static {v0, v6}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 281
    .line 282
    .line 283
    invoke-virtual {v0}, Lyzn;->ordinal()I

    .line 284
    .line 285
    .line 286
    move-result v0

    .line 287
    const/16 v6, 0x74

    .line 288
    .line 289
    const/4 v9, 0x3

    .line 290
    const/16 v10, 0x58

    .line 291
    .line 292
    const/16 v12, 0x54

    .line 293
    .line 294
    const/16 v13, 0x69

    .line 295
    .line 296
    if-eqz v0, :cond_b

    .line 297
    .line 298
    if-ne v0, v4, :cond_a

    .line 299
    .line 300
    new-array v0, v8, [B

    .line 301
    .line 302
    aput-byte v6, v0, v2

    .line 303
    .line 304
    aput-byte v10, v0, v4

    .line 305
    .line 306
    aput-byte v12, v0, v7

    .line 307
    .line 308
    aput-byte v13, v0, v9

    .line 309
    .line 310
    goto :goto_4

    .line 311
    :cond_a
    new-instance v0, Lacti;

    .line 312
    .line 313
    invoke-direct {v0}, Lacti;-><init>()V

    .line 314
    .line 315
    .line 316
    throw v0

    .line 317
    :cond_b
    new-array v0, v8, [B

    .line 318
    .line 319
    aput-byte v13, v0, v2

    .line 320
    .line 321
    aput-byte v12, v0, v4

    .line 322
    .line 323
    aput-byte v10, v0, v7

    .line 324
    .line 325
    aput-byte v6, v0, v9

    .line 326
    .line 327
    :goto_4
    invoke-virtual {v5, v0}, Ljava/util/zip/CRC32;->update([B)V

    .line 328
    .line 329
    .line 330
    invoke-virtual {v5, v11}, Ljava/util/zip/CRC32;->update([B)V

    .line 331
    .line 332
    .line 333
    invoke-virtual {v5, v3}, Ljava/util/zip/CRC32;->update([B)V

    .line 334
    .line 335
    .line 336
    invoke-virtual {v5}, Ljava/util/zip/CRC32;->getValue()J

    .line 337
    .line 338
    .line 339
    move-result-wide v4

    .line 340
    long-to-int v0, v4

    .line 341
    if-ne v1, v0, :cond_c

    .line 342
    .line 343
    invoke-static {v3}, Lzvx;->o([B)Lddi;

    .line 344
    .line 345
    .line 346
    move-result-object v0

    .line 347
    invoke-static {v0}, Lzvx;->p(Lddi;)Lyzs;

    .line 348
    .line 349
    .line 350
    move-result-object v5

    .line 351
    return-object v5

    .line 352
    :cond_c
    new-instance v0, Ljava/io/IOException;

    .line 353
    .line 354
    const-string v1, "PNG chunk is corrupt"

    .line 355
    .line 356
    invoke-direct {v0, v1}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 357
    .line 358
    .line 359
    throw v0

    .line 360
    :cond_d
    new-instance v0, Ljava/io/IOException;

    .line 361
    .line 362
    invoke-direct {v0, v9}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 363
    .line 364
    .line 365
    throw v0

    .line 366
    :cond_e
    new-instance v0, Ljava/io/IOException;

    .line 367
    .line 368
    const-string v1, "PNG chunk size is too large"

    .line 369
    .line 370
    invoke-direct {v0, v1}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 371
    .line 372
    .line 373
    throw v0

    .line 374
    :cond_f
    new-instance v0, Ljava/io/IOException;

    .line 375
    .line 376
    const-string v1, "content is not a PNG"

    .line 377
    .line 378
    invoke-direct {v0, v1}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 379
    .line 380
    .line 381
    throw v0

    .line 382
    :cond_10
    sget-object v0, Lyzq;->a:Lyzq;

    .line 383
    .line 384
    invoke-static {v0, v1}, Lyxc;->l(Lyzo;Ljava/io/InputStream;)[B

    .line 385
    .line 386
    .line 387
    move-result-object v0

    .line 388
    if-eqz v0, :cond_1a

    .line 389
    .line 390
    sget-object v2, Lyzq;->b:[B

    .line 391
    .line 392
    invoke-static {v0, v2}, Ljava/util/Arrays;->equals([B[B)Z

    .line 393
    .line 394
    .line 395
    move-result v0

    .line 396
    if-nez v0, :cond_1f

    .line 397
    .line 398
    invoke-static {v1, v8}, Lyxc;->o(Ljava/io/InputStream;I)V

    .line 399
    .line 400
    .line 401
    invoke-static {v1}, Lyxc;->m(Ljava/io/InputStream;)I

    .line 402
    .line 403
    .line 404
    move-result v0

    .line 405
    invoke-static {v1, v7}, Lyxc;->o(Ljava/io/InputStream;I)V

    .line 406
    .line 407
    .line 408
    int-to-byte v0, v0

    .line 409
    invoke-static {v1, v0}, Lyzw;->c(Ljava/io/InputStream;B)V

    .line 410
    .line 411
    .line 412
    :goto_5
    invoke-static {v1}, Lyxc;->m(Ljava/io/InputStream;)I

    .line 413
    .line 414
    .line 415
    move-result v0

    .line 416
    int-to-byte v0, v0

    .line 417
    const/16 v2, 0x21

    .line 418
    .line 419
    if-ne v0, v2, :cond_18

    .line 420
    .line 421
    invoke-static {v1}, Lyxc;->m(Ljava/io/InputStream;)I

    .line 422
    .line 423
    .line 424
    move-result v0

    .line 425
    int-to-byte v0, v0

    .line 426
    if-eq v0, v3, :cond_11

    .line 427
    .line 428
    invoke-static {v1}, Lyzq;->c(Ljava/io/InputStream;)V

    .line 429
    .line 430
    .line 431
    goto/16 :goto_7

    .line 432
    .line 433
    :cond_11
    invoke-static {v1}, Lyxc;->m(Ljava/io/InputStream;)I

    .line 434
    .line 435
    .line 436
    move-result v0

    .line 437
    int-to-byte v0, v0

    .line 438
    and-int/lit16 v0, v0, 0xff

    .line 439
    .line 440
    const/16 v2, 0xb

    .line 441
    .line 442
    if-eq v0, v2, :cond_12

    .line 443
    .line 444
    invoke-static {v1, v0}, Lyxc;->o(Ljava/io/InputStream;I)V

    .line 445
    .line 446
    .line 447
    invoke-static {v1}, Lyzq;->c(Ljava/io/InputStream;)V

    .line 448
    .line 449
    .line 450
    goto/16 :goto_7

    .line 451
    .line 452
    :cond_12
    new-array v0, v2, [B

    .line 453
    .line 454
    invoke-static {v1, v0}, Lyxc;->p(Ljava/io/InputStream;[B)V

    .line 455
    .line 456
    .line 457
    sget-object v2, Lyzq;->c:[B

    .line 458
    .line 459
    invoke-static {v2, v0}, Ljava/util/Arrays;->equals([B[B)Z

    .line 460
    .line 461
    .line 462
    move-result v0

    .line 463
    if-nez v0, :cond_13

    .line 464
    .line 465
    invoke-static {v1}, Lyzq;->c(Ljava/io/InputStream;)V

    .line 466
    .line 467
    .line 468
    goto/16 :goto_7

    .line 469
    .line 470
    :cond_13
    new-instance v2, Ljava/io/ByteArrayOutputStream;

    .line 471
    .line 472
    invoke-direct {v2}, Ljava/io/ByteArrayOutputStream;-><init>()V

    .line 473
    .line 474
    .line 475
    :goto_6
    :try_start_0
    invoke-static {v1}, Lyxc;->m(Ljava/io/InputStream;)I

    .line 476
    .line 477
    .line 478
    move-result v0

    .line 479
    int-to-byte v0, v0

    .line 480
    and-int/lit16 v7, v0, 0xff

    .line 481
    .line 482
    invoke-virtual {v2, v7}, Ljava/io/OutputStream;->write(I)V

    .line 483
    .line 484
    .line 485
    if-nez v0, :cond_17

    .line 486
    .line 487
    invoke-virtual {v2}, Ljava/io/ByteArrayOutputStream;->toByteArray()[B

    .line 488
    .line 489
    .line 490
    move-result-object v0

    .line 491
    const-string v1, "toByteArray(...)"

    .line 492
    .line 493
    invoke-static {v0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 494
    .line 495
    .line 496
    const-string v1, "<x:xmpmeta"

    .line 497
    .line 498
    sget-object v7, Ladan;->a:Ljava/nio/charset/Charset;

    .line 499
    .line 500
    invoke-virtual {v1, v7}, Ljava/lang/String;->getBytes(Ljava/nio/charset/Charset;)[B

    .line 501
    .line 502
    .line 503
    move-result-object v1

    .line 504
    invoke-static {v1, v6}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 505
    .line 506
    .line 507
    invoke-static {v1}, Lacsp;->e([B)Ljava/util/List;

    .line 508
    .line 509
    .line 510
    move-result-object v1

    .line 511
    invoke-static {v0}, Lacsp;->e([B)Ljava/util/List;

    .line 512
    .line 513
    .line 514
    move-result-object v8

    .line 515
    invoke-static {v8, v1}, Ljava/util/Collections;->indexOfSubList(Ljava/util/List;Ljava/util/List;)I

    .line 516
    .line 517
    .line 518
    move-result v1

    .line 519
    if-eq v1, v3, :cond_16

    .line 520
    .line 521
    const-string v8, "</x:xmpmeta>"

    .line 522
    .line 523
    invoke-virtual {v8, v7}, Ljava/lang/String;->getBytes(Ljava/nio/charset/Charset;)[B

    .line 524
    .line 525
    .line 526
    move-result-object v7

    .line 527
    invoke-static {v7, v6}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 528
    .line 529
    .line 530
    invoke-static {v7}, Lacsp;->e([B)Ljava/util/List;

    .line 531
    .line 532
    .line 533
    move-result-object v6

    .line 534
    invoke-static {v0}, Lacsp;->e([B)Ljava/util/List;

    .line 535
    .line 536
    .line 537
    move-result-object v7

    .line 538
    invoke-static {v7, v6}, Ljava/util/Collections;->lastIndexOfSubList(Ljava/util/List;Ljava/util/List;)I

    .line 539
    .line 540
    .line 541
    move-result v7

    .line 542
    if-eq v7, v3, :cond_15

    .line 543
    .line 544
    check-cast v6, Lactz;

    .line 545
    .line 546
    invoke-virtual {v6}, Lactz;->a()I

    .line 547
    .line 548
    .line 549
    move-result v3

    .line 550
    add-int/2addr v7, v3

    .line 551
    if-ge v1, v7, :cond_14

    .line 552
    .line 553
    add-int/2addr v7, v4

    .line 554
    invoke-static {v0, v1, v7}, Lacsp;->i([BII)[B

    .line 555
    .line 556
    .line 557
    move-result-object v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 558
    invoke-static {v2, v5}, Lzws;->x(Ljava/io/Closeable;Ljava/lang/Throwable;)V

    .line 559
    .line 560
    .line 561
    invoke-static {v0}, Lzvx;->o([B)Lddi;

    .line 562
    .line 563
    .line 564
    move-result-object v0

    .line 565
    invoke-static {v0}, Lzvx;->p(Lddi;)Lyzs;

    .line 566
    .line 567
    .line 568
    move-result-object v5

    .line 569
    return-object v5

    .line 570
    :cond_14
    :try_start_1
    new-instance v0, Ljava/io/IOException;

    .line 571
    .line 572
    const-string v1, "XMP payload is invalid"

    .line 573
    .line 574
    invoke-direct {v0, v1}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 575
    .line 576
    .line 577
    throw v0

    .line 578
    :cond_15
    new-instance v0, Ljava/io/IOException;

    .line 579
    .line 580
    const-string v1, "XMP payload does not have end tag"

    .line 581
    .line 582
    invoke-direct {v0, v1}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 583
    .line 584
    .line 585
    throw v0

    .line 586
    :cond_16
    new-instance v0, Ljava/io/IOException;

    .line 587
    .line 588
    const-string v1, "XMP payload does not have start tag"

    .line 589
    .line 590
    invoke-direct {v0, v1}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 591
    .line 592
    .line 593
    throw v0

    .line 594
    :cond_17
    int-to-long v7, v7

    .line 595
    sget v0, Lxns;->a:I

    .line 596
    .line 597
    new-instance v0, Lxnr;

    .line 598
    .line 599
    invoke-direct {v0, v1, v7, v8}, Lxnr;-><init>(Ljava/io/InputStream;J)V

    .line 600
    .line 601
    .line 602
    invoke-static {v0, v2}, Lxns;->b(Ljava/io/InputStream;Ljava/io/OutputStream;)J
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 603
    .line 604
    .line 605
    goto/16 :goto_6

    .line 606
    .line 607
    :catchall_0
    move-exception v0

    .line 608
    move-object v1, v0

    .line 609
    :try_start_2
    throw v1
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 610
    :catchall_1
    move-exception v0

    .line 611
    invoke-static {v2, v1}, Lzws;->x(Ljava/io/Closeable;Ljava/lang/Throwable;)V

    .line 612
    .line 613
    .line 614
    throw v0

    .line 615
    :cond_18
    const/16 v2, 0x2c

    .line 616
    .line 617
    if-ne v0, v2, :cond_19

    .line 618
    .line 619
    const/16 v0, 0x8

    .line 620
    .line 621
    invoke-static {v1, v0}, Lyxc;->o(Ljava/io/InputStream;I)V

    .line 622
    .line 623
    .line 624
    invoke-static {v1}, Lyxc;->m(Ljava/io/InputStream;)I

    .line 625
    .line 626
    .line 627
    move-result v0

    .line 628
    int-to-byte v0, v0

    .line 629
    invoke-static {v1, v0}, Lyzw;->c(Ljava/io/InputStream;B)V

    .line 630
    .line 631
    .line 632
    invoke-static {v1, v4}, Lyxc;->o(Ljava/io/InputStream;I)V

    .line 633
    .line 634
    .line 635
    invoke-static {v1}, Lyzq;->c(Ljava/io/InputStream;)V

    .line 636
    .line 637
    .line 638
    :goto_7
    goto/16 :goto_5

    .line 639
    .line 640
    :cond_19
    const/16 v1, 0x3b

    .line 641
    .line 642
    if-eq v0, v1, :cond_1f

    .line 643
    .line 644
    and-int/lit16 v0, v0, 0xff

    .line 645
    .line 646
    new-instance v1, Ljava/io/IOException;

    .line 647
    .line 648
    invoke-static {v0}, Ljava/lang/String;->valueOf(I)Ljava/lang/String;

    .line 649
    .line 650
    .line 651
    move-result-object v0

    .line 652
    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 653
    .line 654
    .line 655
    move-result-object v0

    .line 656
    const-string v2, "GIF introducer byte is not valid: "

    .line 657
    .line 658
    invoke-virtual {v2, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 659
    .line 660
    .line 661
    move-result-object v0

    .line 662
    invoke-direct {v1, v0}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 663
    .line 664
    .line 665
    throw v1

    .line 666
    :cond_1a
    new-instance v0, Ljava/io/IOException;

    .line 667
    .line 668
    const-string v1, "content is not a GIF"

    .line 669
    .line 670
    invoke-direct {v0, v1}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 671
    .line 672
    .line 673
    throw v0

    .line 674
    :cond_1b
    sget-object v0, Lyzv;->a:Lyzv;

    .line 675
    .line 676
    invoke-static {v0, v1}, Lyxc;->l(Lyzo;Ljava/io/InputStream;)[B

    .line 677
    .line 678
    .line 679
    move-result-object v0

    .line 680
    if-eqz v0, :cond_23

    .line 681
    .line 682
    :goto_8
    invoke-static {v1}, Lyxc;->m(Ljava/io/InputStream;)I

    .line 683
    .line 684
    .line 685
    move-result v0

    .line 686
    int-to-byte v0, v0

    .line 687
    if-ne v0, v3, :cond_22

    .line 688
    .line 689
    invoke-static {v1}, Lyxc;->m(Ljava/io/InputStream;)I

    .line 690
    .line 691
    .line 692
    move-result v0

    .line 693
    int-to-byte v0, v0

    .line 694
    const/16 v6, -0x1f

    .line 695
    .line 696
    if-ne v0, v6, :cond_1e

    .line 697
    .line 698
    invoke-static {v1}, Lyzv;->c(Ljava/io/InputStream;)S

    .line 699
    .line 700
    .line 701
    move-result v0

    .line 702
    int-to-char v0, v0

    .line 703
    add-int/lit8 v0, v0, -0x2

    .line 704
    .line 705
    new-array v6, v0, [B

    .line 706
    .line 707
    invoke-static {v1, v6}, Lyxc;->p(Ljava/io/InputStream;[B)V

    .line 708
    .line 709
    .line 710
    move v7, v2

    .line 711
    :goto_9
    if-ge v7, v0, :cond_1d

    .line 712
    .line 713
    aget-byte v8, v6, v7

    .line 714
    .line 715
    if-nez v8, :cond_1c

    .line 716
    .line 717
    :try_start_3
    new-instance v8, Ljava/lang/String;

    .line 718
    .line 719
    sget-object v9, Ladan;->b:Ljava/nio/charset/Charset;

    .line 720
    .line 721
    invoke-direct {v8, v6, v2, v7, v9}, Ljava/lang/String;-><init>([BIILjava/nio/charset/Charset;)V
    :try_end_3
    .catch Ljava/lang/RuntimeException; {:try_start_3 .. :try_end_3} :catch_0

    .line 722
    .line 723
    .line 724
    goto :goto_a

    .line 725
    :cond_1c
    add-int/lit8 v7, v7, 0x1

    .line 726
    .line 727
    goto :goto_9

    .line 728
    :catch_0
    :cond_1d
    move-object v8, v5

    .line 729
    :goto_a
    const-string v7, "http://ns.adobe.com/xap/1.0/"

    .line 730
    .line 731
    invoke-static {v8, v7}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 732
    .line 733
    .line 734
    move-result v7

    .line 735
    if-eqz v7, :cond_21

    .line 736
    .line 737
    invoke-virtual {v8}, Ljava/lang/String;->length()I

    .line 738
    .line 739
    .line 740
    move-result v1

    .line 741
    add-int/2addr v1, v4

    .line 742
    invoke-static {v6, v1, v0}, Lacsp;->i([BII)[B

    .line 743
    .line 744
    .line 745
    move-result-object v0

    .line 746
    invoke-static {v0}, Lzvx;->o([B)Lddi;

    .line 747
    .line 748
    .line 749
    move-result-object v0

    .line 750
    invoke-static {v0}, Lzvx;->p(Lddi;)Lyzs;

    .line 751
    .line 752
    .line 753
    move-result-object v5

    .line 754
    goto :goto_b

    .line 755
    :cond_1e
    const/16 v6, -0x26

    .line 756
    .line 757
    if-ne v0, v6, :cond_20

    .line 758
    .line 759
    :cond_1f
    :goto_b
    return-object v5

    .line 760
    :cond_20
    invoke-static {v1}, Lyzv;->c(Ljava/io/InputStream;)S

    .line 761
    .line 762
    .line 763
    move-result v0

    .line 764
    int-to-char v0, v0

    .line 765
    add-int/lit8 v0, v0, -0x2

    .line 766
    .line 767
    invoke-static {v1, v0}, Lyxc;->o(Ljava/io/InputStream;I)V

    .line 768
    .line 769
    .line 770
    :cond_21
    goto :goto_8

    .line 771
    :cond_22
    new-instance v0, Ljava/io/IOException;

    .line 772
    .line 773
    const-string v1, "JPEG section does not start with marker"

    .line 774
    .line 775
    invoke-direct {v0, v1}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 776
    .line 777
    .line 778
    throw v0

    .line 779
    :cond_23
    new-instance v0, Ljava/io/IOException;

    .line 780
    .line 781
    const-string v1, "content is not a JPEG"

    .line 782
    .line 783
    invoke-direct {v0, v1}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 784
    .line 785
    .line 786
    throw v0
.end method
