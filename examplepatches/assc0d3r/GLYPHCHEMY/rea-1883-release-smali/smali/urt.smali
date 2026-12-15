.class final Lurt;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;
.implements Ljava/util/concurrent/Delayed;


# instance fields
.field final synthetic a:Lurp;

.field final synthetic b:Lurx;


# direct methods
.method public constructor <init>(Lurx;Lurp;)V
    .locals 0

    .line 1
    iput-object p2, p0, Lurt;->a:Lurp;

    .line 2
    .line 3
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lurt;->b:Lurx;

    .line 7
    .line 8
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 9
    .line 10
    .line 11
    return-void
.end method


# virtual methods
.method public final bridge synthetic compareTo(Ljava/lang/Object;)I
    .locals 0

    .line 1
    check-cast p1, Ljava/util/concurrent/Delayed;

    .line 2
    .line 3
    const/4 p0, 0x0

    .line 4
    return p0
.end method

.method public final getDelay(Ljava/util/concurrent/TimeUnit;)J
    .locals 0

    .line 1
    const-wide/16 p0, 0x0

    .line 2
    .line 3
    return-wide p0
.end method

.method public final run()V
    .locals 32

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget-object v1, v0, Lurt;->b:Lurx;

    .line 4
    .line 5
    iget-object v2, v0, Lurt;->a:Lurp;

    .line 6
    .line 7
    monitor-enter v1

    .line 8
    :try_start_0
    iget-object v4, v2, Lurp;->d:Lurm;

    .line 9
    .line 10
    invoke-virtual {v2}, Lurp;->f()Z

    .line 11
    .line 12
    .line 13
    move-result v0

    .line 14
    iget-object v3, v2, Lurp;->a:Ljava/lang/String;

    .line 15
    .line 16
    iget-object v5, v2, Lurp;->b:Ljava/io/File;

    .line 17
    .line 18
    iget-object v6, v2, Lurp;->c:Ljava/lang/String;

    .line 19
    .line 20
    sget-object v7, Lurk;->a:Ljava/lang/String;

    .line 21
    .line 22
    const-string v7, "data:"

    .line 23
    .line 24
    invoke-virtual {v3, v7}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 25
    .line 26
    .line 27
    move-result v7

    .line 28
    const-string v8, "file:"

    .line 29
    .line 30
    invoke-virtual {v3, v8}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 31
    .line 32
    .line 33
    move-result v8

    .line 34
    iget-object v9, v2, Lurp;->e:Lusa;

    .line 35
    .line 36
    invoke-virtual {v2}, Lurp;->a()Luro;

    .line 37
    .line 38
    .line 39
    move-result-object v15

    .line 40
    iget-object v10, v2, Lurp;->j:Lurn;

    .line 41
    .line 42
    iget-object v10, v2, Lurp;->f:Lxbh;

    .line 43
    .line 44
    iget v11, v2, Lurp;->i:I

    .line 45
    .line 46
    const/4 v12, 0x1

    .line 47
    add-int/2addr v11, v12

    .line 48
    iput v11, v2, Lurp;->i:I

    .line 49
    .line 50
    monitor-exit v1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1f

    .line 51
    new-instance v13, Ljava/io/File;

    .line 52
    .line 53
    invoke-direct {v13, v5, v6}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 54
    .line 55
    .line 56
    move/from16 p0, v11

    .line 57
    .line 58
    const/4 v11, -0x1

    .line 59
    const-wide/16 v16, 0x0

    .line 60
    .line 61
    move-object/from16 v18, v13

    .line 62
    .line 63
    const/4 v13, 0x0

    .line 64
    const/16 v19, 0x0

    .line 65
    .line 66
    if-eqz v0, :cond_0

    .line 67
    .line 68
    :try_start_1
    new-instance v20, Lurl;

    .line 69
    .line 70
    const/16 v24, 0x0

    .line 71
    .line 72
    const/16 v25, 0x0

    .line 73
    .line 74
    const/16 v21, 0x2

    .line 75
    .line 76
    const/16 v22, -0x1

    .line 77
    .line 78
    const/16 v23, 0x0

    .line 79
    .line 80
    invoke-direct/range {v20 .. v25}, Lurl;-><init>(IILjava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 81
    .line 82
    .line 83
    move-object/from16 v21, v6

    .line 84
    .line 85
    move v8, v11

    .line 86
    move v11, v12

    .line 87
    move-object/from16 v6, v18

    .line 88
    .line 89
    goto/16 :goto_1a

    .line 90
    .line 91
    :cond_0
    invoke-virtual {v1, v15}, Lurx;->k(Luro;)Z

    .line 92
    .line 93
    .line 94
    move-result v0
    :try_end_1
    .catch Ljava/lang/RuntimeException; {:try_start_1 .. :try_end_1} :catch_4b
    .catch Ljava/io/IOException; {:try_start_1 .. :try_end_1} :catch_4a
    .catchall {:try_start_1 .. :try_end_1} :catchall_1d

    .line 95
    if-nez v0, :cond_2

    .line 96
    .line 97
    iget v0, v2, Lurp;->k:I

    .line 98
    .line 99
    if-eq v0, v11, :cond_1

    .line 100
    .line 101
    invoke-virtual {v1}, Lurx;->e()V

    .line 102
    .line 103
    .line 104
    :cond_1
    :try_start_2
    invoke-interface {v9}, Lusa;->a()J

    .line 105
    .line 106
    .line 107
    move-result-wide v3

    .line 108
    cmp-long v0, v3, v16

    .line 109
    .line 110
    if-lez v0, :cond_37

    .line 111
    .line 112
    iput v12, v2, Lurp;->i:I
    :try_end_2
    .catch Ljava/io/IOException; {:try_start_2 .. :try_end_2} :catch_0

    .line 113
    .line 114
    goto/16 :goto_4e

    .line 115
    .line 116
    :catch_0
    move-exception v0

    .line 117
    sget-object v3, Lurx;->a:Ljava/lang/String;

    .line 118
    .line 119
    const-string v4, "Maybe reset connectionAttempts failed, see exception: "

    .line 120
    .line 121
    invoke-static {v3, v4, v0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 122
    .line 123
    .line 124
    goto/16 :goto_4e

    .line 125
    .line 126
    :cond_2
    const/4 v12, 0x5

    .line 127
    if-eqz v7, :cond_d

    .line 128
    .line 129
    const/4 v7, 0x3

    .line 130
    const/4 v8, 0x2

    .line 131
    :try_start_3
    const-string v0, "data:"

    .line 132
    .line 133
    invoke-virtual {v3, v0}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 134
    .line 135
    .line 136
    move-result v0

    .line 137
    if-eqz v0, :cond_8

    .line 138
    .line 139
    const/16 v0, 0x2c

    .line 140
    .line 141
    invoke-virtual {v3, v0}, Ljava/lang/String;->indexOf(I)I

    .line 142
    .line 143
    .line 144
    move-result v0

    .line 145
    if-eq v0, v11, :cond_7

    .line 146
    .line 147
    add-int/lit8 v10, v0, 0x1

    .line 148
    .line 149
    invoke-virtual {v3, v10}, Ljava/lang/String;->substring(I)Ljava/lang/String;

    .line 150
    .line 151
    .line 152
    move-result-object v10

    .line 153
    invoke-virtual {v3, v12, v0}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 154
    .line 155
    .line 156
    move-result-object v0

    .line 157
    const-string v12, ";"

    .line 158
    .line 159
    invoke-virtual {v0, v12}, Ljava/lang/String;->split(Ljava/lang/String;)[Ljava/lang/String;

    .line 160
    .line 161
    .line 162
    move-result-object v0
    :try_end_3
    .catch Lurj; {:try_start_3 .. :try_end_3} :catch_f
    .catch Ljava/lang/RuntimeException; {:try_start_3 .. :try_end_3} :catch_e
    .catch Ljava/io/IOException; {:try_start_3 .. :try_end_3} :catch_d
    .catchall {:try_start_3 .. :try_end_3} :catchall_4

    .line 163
    move/from16 v21, v13

    .line 164
    .line 165
    const/4 v12, 0x1

    .line 166
    :goto_0
    :try_start_4
    array-length v11, v0
    :try_end_4
    .catch Lurj; {:try_start_4 .. :try_end_4} :catch_b
    .catch Ljava/lang/RuntimeException; {:try_start_4 .. :try_end_4} :catch_a
    .catch Ljava/io/IOException; {:try_start_4 .. :try_end_4} :catch_9
    .catchall {:try_start_4 .. :try_end_4} :catchall_3

    .line 167
    if-ge v12, v11, :cond_5

    .line 168
    .line 169
    :try_start_5
    aget-object v11, v0, v12

    .line 170
    .line 171
    const-string v14, "base64"

    .line 172
    .line 173
    invoke-virtual {v11, v14}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 174
    .line 175
    .line 176
    move-result v14

    .line 177
    if-eqz v14, :cond_3

    .line 178
    .line 179
    const/16 v21, 0x1

    .line 180
    .line 181
    goto :goto_1

    .line 182
    :cond_3
    const-string v14, "charset="

    .line 183
    .line 184
    invoke-virtual {v11, v14}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 185
    .line 186
    .line 187
    move-result v14

    .line 188
    if-eqz v14, :cond_4

    .line 189
    .line 190
    :goto_1
    add-int/lit8 v12, v12, 0x1

    .line 191
    .line 192
    goto :goto_0

    .line 193
    :cond_4
    sget-object v0, Lurk;->a:Ljava/lang/String;

    .line 194
    .line 195
    const-string v10, "Unknown data-URI option \'"

    .line 196
    .line 197
    const-string v12, "\' in "

    .line 198
    .line 199
    invoke-static {v3, v11, v10, v12}, La;->cu(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 200
    .line 201
    .line 202
    move-result-object v3

    .line 203
    invoke-static {v0, v3}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 204
    .line 205
    .line 206
    new-instance v0, Lurj;

    .line 207
    .line 208
    invoke-direct {v0, v8}, Lurj;-><init>(I)V

    .line 209
    .line 210
    .line 211
    throw v0
    :try_end_5
    .catch Lurj; {:try_start_5 .. :try_end_5} :catch_b
    .catch Ljava/lang/RuntimeException; {:try_start_5 .. :try_end_5} :catch_2
    .catch Ljava/io/IOException; {:try_start_5 .. :try_end_5} :catch_1
    .catchall {:try_start_5 .. :try_end_5} :catchall_0

    .line 212
    :catchall_0
    move-exception v0

    .line 213
    move-object v3, v6

    .line 214
    move-object/from16 v6, v18

    .line 215
    .line 216
    const/4 v8, -0x1

    .line 217
    const/4 v10, 0x1

    .line 218
    goto/16 :goto_43

    .line 219
    .line 220
    :catch_1
    move-exception v0

    .line 221
    goto :goto_2

    .line 222
    :catch_2
    move-exception v0

    .line 223
    :goto_2
    move-object v3, v6

    .line 224
    move-object/from16 v6, v18

    .line 225
    .line 226
    const/4 v8, -0x1

    .line 227
    const/4 v10, 0x1

    .line 228
    goto/16 :goto_46

    .line 229
    .line 230
    :cond_5
    if-eqz v21, :cond_6

    .line 231
    .line 232
    :try_start_6
    invoke-static {v10, v13}, Landroid/util/Base64;->decode(Ljava/lang/String;I)[B

    .line 233
    .line 234
    .line 235
    move-result-object v0
    :try_end_6
    .catch Ljava/lang/IllegalArgumentException; {:try_start_6 .. :try_end_6} :catch_8
    .catch Lurj; {:try_start_6 .. :try_end_6} :catch_7
    .catch Ljava/lang/RuntimeException; {:try_start_6 .. :try_end_6} :catch_6
    .catch Ljava/io/IOException; {:try_start_6 .. :try_end_6} :catch_5
    .catchall {:try_start_6 .. :try_end_6} :catchall_2

    .line 236
    :try_start_7
    invoke-static {v3}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 237
    .line 238
    .line 239
    move-result-object v3

    .line 240
    const-string v10, "Successfully decoded data uri: "

    .line 241
    .line 242
    invoke-virtual {v10, v3}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 243
    .line 244
    .line 245
    move-result-object v3

    .line 246
    sget-object v10, Lurk;->a:Ljava/lang/String;

    .line 247
    .line 248
    invoke-static {v10, v3}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I

    .line 249
    .line 250
    .line 251
    new-instance v10, Ljava/io/ByteArrayInputStream;

    .line 252
    .line 253
    invoke-direct {v10, v0}, Ljava/io/ByteArrayInputStream;-><init>([B)V
    :try_end_7
    .catch Lurj; {:try_start_7 .. :try_end_7} :catch_7
    .catch Ljava/lang/RuntimeException; {:try_start_7 .. :try_end_7} :catch_6
    .catch Ljava/io/IOException; {:try_start_7 .. :try_end_7} :catch_5
    .catchall {:try_start_7 .. :try_end_7} :catchall_2

    .line 254
    .line 255
    .line 256
    const-wide/16 v11, 0x0

    .line 257
    .line 258
    move v3, v13

    .line 259
    const-wide/16 v13, -0x1

    .line 260
    .line 261
    move-object/from16 v21, v6

    .line 262
    .line 263
    move-object/from16 v6, v18

    .line 264
    .line 265
    const/16 v20, 0x1

    .line 266
    .line 267
    const/16 v22, -0x1

    .line 268
    .line 269
    const/16 v23, 0xb

    .line 270
    .line 271
    move/from16 v18, v3

    .line 272
    .line 273
    :try_start_8
    invoke-interface/range {v9 .. v14}, Lusa;->b(Ljava/io/InputStream;JJ)V

    .line 274
    .line 275
    .line 276
    invoke-virtual {v10}, Ljava/io/InputStream;->close()V

    .line 277
    .line 278
    .line 279
    invoke-virtual {v6}, Ljava/lang/Object;->toString()Ljava/lang/String;
    :try_end_8
    .catch Ljava/lang/RuntimeException; {:try_start_8 .. :try_end_8} :catch_4
    .catch Ljava/io/IOException; {:try_start_8 .. :try_end_8} :catch_3
    .catchall {:try_start_8 .. :try_end_8} :catchall_1

    .line 280
    .line 281
    .line 282
    move/from16 v3, v20

    .line 283
    .line 284
    move/from16 v8, v22

    .line 285
    .line 286
    goto/16 :goto_11

    .line 287
    .line 288
    :catchall_1
    move-exception v0

    .line 289
    goto :goto_3

    .line 290
    :catch_3
    move-exception v0

    .line 291
    goto :goto_5

    .line 292
    :catch_4
    move-exception v0

    .line 293
    goto :goto_5

    .line 294
    :catchall_2
    move-exception v0

    .line 295
    move-object/from16 v21, v6

    .line 296
    .line 297
    move-object/from16 v6, v18

    .line 298
    .line 299
    const/16 v20, 0x1

    .line 300
    .line 301
    const/16 v22, -0x1

    .line 302
    .line 303
    move/from16 v18, v13

    .line 304
    .line 305
    :goto_3
    move/from16 v10, v20

    .line 306
    .line 307
    goto/16 :goto_e

    .line 308
    .line 309
    :catch_5
    move-exception v0

    .line 310
    goto :goto_4

    .line 311
    :catch_6
    move-exception v0

    .line 312
    :goto_4
    move-object/from16 v21, v6

    .line 313
    .line 314
    move-object/from16 v6, v18

    .line 315
    .line 316
    const/16 v20, 0x1

    .line 317
    .line 318
    const/16 v22, -0x1

    .line 319
    .line 320
    const/16 v23, 0xb

    .line 321
    .line 322
    move/from16 v18, v13

    .line 323
    .line 324
    :goto_5
    move/from16 v10, v20

    .line 325
    .line 326
    goto/16 :goto_10

    .line 327
    .line 328
    :catch_7
    move-exception v0

    .line 329
    move-object/from16 v21, v6

    .line 330
    .line 331
    move-object/from16 v6, v18

    .line 332
    .line 333
    const/16 v20, 0x1

    .line 334
    .line 335
    const/16 v22, -0x1

    .line 336
    .line 337
    const/16 v23, 0xb

    .line 338
    .line 339
    move/from16 v18, v13

    .line 340
    .line 341
    move/from16 v11, v20

    .line 342
    .line 343
    goto/16 :goto_b

    .line 344
    .line 345
    :catch_8
    move-object/from16 v21, v6

    .line 346
    .line 347
    move-object/from16 v6, v18

    .line 348
    .line 349
    const/4 v11, 0x1

    .line 350
    const/16 v22, -0x1

    .line 351
    .line 352
    const/16 v23, 0xb

    .line 353
    .line 354
    move/from16 v18, v13

    .line 355
    .line 356
    :try_start_9
    invoke-static {v3}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 357
    .line 358
    .line 359
    move-result-object v0

    .line 360
    const-string v3, "Invalid base64 payload in data URI: "

    .line 361
    .line 362
    invoke-virtual {v3, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 363
    .line 364
    .line 365
    move-result-object v0

    .line 366
    sget-object v3, Lurk;->a:Ljava/lang/String;

    .line 367
    .line 368
    invoke-static {v3, v0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 369
    .line 370
    .line 371
    new-instance v0, Lurj;

    .line 372
    .line 373
    const/4 v3, 0x4

    .line 374
    invoke-direct {v0, v3}, Lurj;-><init>(I)V

    .line 375
    .line 376
    .line 377
    throw v0

    .line 378
    :cond_6
    move-object/from16 v21, v6

    .line 379
    .line 380
    move-object/from16 v6, v18

    .line 381
    .line 382
    const/4 v11, 0x1

    .line 383
    const/16 v22, -0x1

    .line 384
    .line 385
    const/16 v23, 0xb

    .line 386
    .line 387
    move/from16 v18, v13

    .line 388
    .line 389
    invoke-static {v3}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 390
    .line 391
    .line 392
    move-result-object v0

    .line 393
    const-string v3, "We only understand base64-encoded data URIs: "

    .line 394
    .line 395
    invoke-virtual {v3, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 396
    .line 397
    .line 398
    move-result-object v0

    .line 399
    sget-object v3, Lurk;->a:Ljava/lang/String;

    .line 400
    .line 401
    invoke-static {v3, v0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 402
    .line 403
    .line 404
    new-instance v0, Lurj;

    .line 405
    .line 406
    invoke-direct {v0, v7}, Lurj;-><init>(I)V

    .line 407
    .line 408
    .line 409
    throw v0

    .line 410
    :catchall_3
    move-exception v0

    .line 411
    move-object/from16 v21, v6

    .line 412
    .line 413
    move-object/from16 v6, v18

    .line 414
    .line 415
    const/4 v11, 0x1

    .line 416
    const/16 v22, -0x1

    .line 417
    .line 418
    goto :goto_7

    .line 419
    :catch_9
    move-exception v0

    .line 420
    goto :goto_6

    .line 421
    :catch_a
    move-exception v0

    .line 422
    :goto_6
    move-object/from16 v21, v6

    .line 423
    .line 424
    move-object/from16 v6, v18

    .line 425
    .line 426
    const/4 v11, 0x1

    .line 427
    const/16 v22, -0x1

    .line 428
    .line 429
    goto :goto_9

    .line 430
    :catch_b
    move-exception v0

    .line 431
    move-object/from16 v21, v6

    .line 432
    .line 433
    move-object/from16 v6, v18

    .line 434
    .line 435
    const/4 v11, 0x1

    .line 436
    const/16 v22, -0x1

    .line 437
    .line 438
    goto :goto_a

    .line 439
    :cond_7
    move-object/from16 v21, v6

    .line 440
    .line 441
    move/from16 v22, v11

    .line 442
    .line 443
    move-object/from16 v6, v18

    .line 444
    .line 445
    const/4 v11, 0x1

    .line 446
    const/16 v23, 0xb

    .line 447
    .line 448
    move/from16 v18, v13

    .line 449
    .line 450
    invoke-static {v3}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 451
    .line 452
    .line 453
    move-result-object v0

    .line 454
    const-string v3, "Comma not found in data URI: "

    .line 455
    .line 456
    invoke-virtual {v3, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 457
    .line 458
    .line 459
    move-result-object v0

    .line 460
    sget-object v3, Lurk;->a:Ljava/lang/String;

    .line 461
    .line 462
    invoke-static {v3, v0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 463
    .line 464
    .line 465
    new-instance v0, Lurj;

    .line 466
    .line 467
    invoke-direct {v0, v11}, Lurj;-><init>(I)V

    .line 468
    .line 469
    .line 470
    throw v0

    .line 471
    :cond_8
    move-object/from16 v21, v6

    .line 472
    .line 473
    move/from16 v22, v11

    .line 474
    .line 475
    move-object/from16 v6, v18

    .line 476
    .line 477
    const/4 v11, 0x1

    .line 478
    const/16 v23, 0xb

    .line 479
    .line 480
    move/from16 v18, v13

    .line 481
    .line 482
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 483
    .line 484
    invoke-direct {v0}, Ljava/lang/IllegalArgumentException;-><init>()V

    .line 485
    .line 486
    .line 487
    throw v0
    :try_end_9
    .catch Lurj; {:try_start_9 .. :try_end_9} :catch_c
    .catch Ljava/lang/RuntimeException; {:try_start_9 .. :try_end_9} :catch_11
    .catch Ljava/io/IOException; {:try_start_9 .. :try_end_9} :catch_10
    .catchall {:try_start_9 .. :try_end_9} :catchall_5

    .line 488
    :catch_c
    move-exception v0

    .line 489
    goto :goto_b

    .line 490
    :catchall_4
    move-exception v0

    .line 491
    move-object/from16 v21, v6

    .line 492
    .line 493
    move/from16 v22, v11

    .line 494
    .line 495
    move-object/from16 v6, v18

    .line 496
    .line 497
    const/4 v11, 0x1

    .line 498
    :goto_7
    move/from16 v18, v13

    .line 499
    .line 500
    goto :goto_d

    .line 501
    :catch_d
    move-exception v0

    .line 502
    goto :goto_8

    .line 503
    :catch_e
    move-exception v0

    .line 504
    :goto_8
    move-object/from16 v21, v6

    .line 505
    .line 506
    move/from16 v22, v11

    .line 507
    .line 508
    move-object/from16 v6, v18

    .line 509
    .line 510
    const/4 v11, 0x1

    .line 511
    :goto_9
    const/16 v23, 0xb

    .line 512
    .line 513
    move/from16 v18, v13

    .line 514
    .line 515
    goto :goto_f

    .line 516
    :catch_f
    move-exception v0

    .line 517
    move-object/from16 v21, v6

    .line 518
    .line 519
    move/from16 v22, v11

    .line 520
    .line 521
    move-object/from16 v6, v18

    .line 522
    .line 523
    const/4 v11, 0x1

    .line 524
    :goto_a
    const/16 v23, 0xb

    .line 525
    .line 526
    move/from16 v18, v13

    .line 527
    .line 528
    :goto_b
    :try_start_a
    iget v0, v0, Lurj;->a:I

    .line 529
    .line 530
    if-eqz v0, :cond_c

    .line 531
    .line 532
    if-eq v0, v11, :cond_b

    .line 533
    .line 534
    if-eq v0, v8, :cond_a

    .line 535
    .line 536
    if-eq v0, v7, :cond_9

    .line 537
    .line 538
    const-string v0, "INVALID_PAYLOAD"

    .line 539
    .line 540
    goto :goto_c

    .line 541
    :cond_9
    const-string v0, "INVALID_ENCODING"

    .line 542
    .line 543
    goto :goto_c

    .line 544
    :cond_a
    const-string v0, "UNKNOWN_OPTION"

    .line 545
    .line 546
    goto :goto_c

    .line 547
    :cond_b
    const-string v0, "MALFORMED"

    .line 548
    .line 549
    :goto_c
    const-string v3, "DataUri error type: "

    .line 550
    .line 551
    invoke-virtual {v3, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 552
    .line 553
    .line 554
    move-result-object v27

    .line 555
    new-instance v24, Lurl;

    .line 556
    .line 557
    const/16 v28, 0x0

    .line 558
    .line 559
    const/16 v29, 0x0

    .line 560
    .line 561
    const/16 v25, 0x3

    .line 562
    .line 563
    const/16 v26, -0x1

    .line 564
    .line 565
    invoke-direct/range {v24 .. v29}, Lurl;-><init>(IILjava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 566
    .line 567
    .line 568
    move/from16 v8, v22

    .line 569
    .line 570
    move-object/from16 v20, v24

    .line 571
    .line 572
    goto/16 :goto_1a

    .line 573
    .line 574
    :cond_c
    throw v19
    :try_end_a
    .catch Ljava/lang/RuntimeException; {:try_start_a .. :try_end_a} :catch_11
    .catch Ljava/io/IOException; {:try_start_a .. :try_end_a} :catch_10
    .catchall {:try_start_a .. :try_end_a} :catchall_5

    .line 575
    :catchall_5
    move-exception v0

    .line 576
    :goto_d
    move v10, v11

    .line 577
    :goto_e
    move-object/from16 v3, v21

    .line 578
    .line 579
    move/from16 v8, v22

    .line 580
    .line 581
    goto/16 :goto_44

    .line 582
    .line 583
    :catch_10
    move-exception v0

    .line 584
    goto :goto_f

    .line 585
    :catch_11
    move-exception v0

    .line 586
    :goto_f
    move v10, v11

    .line 587
    :goto_10
    move-object/from16 v3, v21

    .line 588
    .line 589
    move/from16 v8, v22

    .line 590
    .line 591
    move/from16 v11, v23

    .line 592
    .line 593
    goto/16 :goto_47

    .line 594
    .line 595
    :cond_d
    move-object/from16 v21, v6

    .line 596
    .line 597
    move/from16 v22, v11

    .line 598
    .line 599
    move-object/from16 v6, v18

    .line 600
    .line 601
    const/4 v11, 0x1

    .line 602
    const/16 v23, 0xb

    .line 603
    .line 604
    move/from16 v18, v13

    .line 605
    .line 606
    if-eqz v8, :cond_13

    .line 607
    .line 608
    :try_start_b
    const-string v0, "UTF-8"
    :try_end_b
    .catch Ljava/lang/IllegalArgumentException; {:try_start_b .. :try_end_b} :catch_1e
    .catch Ljava/io/UnsupportedEncodingException; {:try_start_b .. :try_end_b} :catch_1e
    .catch Ljava/lang/RuntimeException; {:try_start_b .. :try_end_b} :catch_1d
    .catch Ljava/io/IOException; {:try_start_b .. :try_end_b} :catch_1c
    .catchall {:try_start_b .. :try_end_b} :catchall_b

    .line 609
    .line 610
    :try_start_c
    invoke-static {v3, v0}, Lj$/net/URLDecoder;->decode(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 611
    .line 612
    .line 613
    move-result-object v0
    :try_end_c
    .catch Ljava/lang/IllegalArgumentException; {:try_start_c .. :try_end_c} :catch_1e
    .catch Ljava/io/UnsupportedEncodingException; {:try_start_c .. :try_end_c} :catch_1e
    .catch Ljava/lang/RuntimeException; {:try_start_c .. :try_end_c} :catch_1b
    .catch Ljava/io/IOException; {:try_start_c .. :try_end_c} :catch_1a
    .catchall {:try_start_c .. :try_end_c} :catchall_a

    .line 614
    :try_start_d
    new-instance v3, Ljava/io/File;

    .line 615
    .line 616
    const-string v7, "file:/"

    .line 617
    .line 618
    const-string v8, ""

    .line 619
    .line 620
    invoke-virtual {v0, v7, v8}, Ljava/lang/String;->replace(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Ljava/lang/String;

    .line 621
    .line 622
    .line 623
    move-result-object v0

    .line 624
    invoke-direct {v3, v0}, Ljava/io/File;-><init>(Ljava/lang/String;)V

    .line 625
    .line 626
    .line 627
    new-instance v10, Ljava/io/FileInputStream;

    .line 628
    .line 629
    invoke-direct {v10, v3}, Ljava/io/FileInputStream;-><init>(Ljava/io/File;)V
    :try_end_d
    .catch Ljava/io/FileNotFoundException; {:try_start_d .. :try_end_d} :catch_16
    .catchall {:try_start_d .. :try_end_d} :catchall_7

    .line 630
    .line 631
    .line 632
    :try_start_e
    invoke-virtual {v3}, Ljava/io/File;->length()J

    .line 633
    .line 634
    .line 635
    move-result-wide v13
    :try_end_e
    .catch Ljava/io/FileNotFoundException; {:try_start_e .. :try_end_e} :catch_15
    .catchall {:try_start_e .. :try_end_e} :catchall_6

    .line 636
    move/from16 v20, v11

    .line 637
    .line 638
    const-wide/16 v11, 0x0

    .line 639
    .line 640
    move/from16 v3, v20

    .line 641
    .line 642
    move/from16 v8, v22

    .line 643
    .line 644
    move/from16 v7, v23

    .line 645
    .line 646
    :try_start_f
    invoke-interface/range {v9 .. v14}, Lusa;->b(Ljava/io/InputStream;JJ)V

    .line 647
    .line 648
    .line 649
    invoke-virtual {v6}, Ljava/lang/Object;->toString()Ljava/lang/String;
    :try_end_f
    .catch Ljava/io/FileNotFoundException; {:try_start_f .. :try_end_f} :catch_14
    .catchall {:try_start_f .. :try_end_f} :catchall_8

    .line 650
    .line 651
    .line 652
    :try_start_10
    invoke-virtual {v10}, Ljava/io/FileInputStream;->close()V
    :try_end_10
    .catch Ljava/io/IOException; {:try_start_10 .. :try_end_10} :catch_12
    .catch Ljava/lang/RuntimeException; {:try_start_10 .. :try_end_10} :catch_19
    .catchall {:try_start_10 .. :try_end_10} :catchall_9

    .line 653
    .line 654
    .line 655
    :catch_12
    :goto_11
    iget v0, v2, Lurp;->k:I

    .line 656
    .line 657
    if-eq v0, v8, :cond_e

    .line 658
    .line 659
    invoke-virtual {v1}, Lurx;->e()V

    .line 660
    .line 661
    .line 662
    :cond_e
    :try_start_11
    invoke-interface {v9}, Lusa;->a()J

    .line 663
    .line 664
    .line 665
    move-result-wide v7

    .line 666
    cmp-long v0, v7, v16

    .line 667
    .line 668
    if-lez v0, :cond_f

    .line 669
    .line 670
    iput v3, v2, Lurp;->i:I
    :try_end_11
    .catch Ljava/io/IOException; {:try_start_11 .. :try_end_11} :catch_13

    .line 671
    .line 672
    goto :goto_12

    .line 673
    :catch_13
    move-exception v0

    .line 674
    sget-object v2, Lurx;->a:Ljava/lang/String;

    .line 675
    .line 676
    const-string v3, "Maybe reset connectionAttempts failed, see exception: "

    .line 677
    .line 678
    invoke-static {v2, v3, v0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 679
    .line 680
    .line 681
    :cond_f
    :goto_12
    move-object v2, v5

    .line 682
    const/4 v5, 0x0

    .line 683
    goto/16 :goto_32

    .line 684
    .line 685
    :catch_14
    move-exception v0

    .line 686
    goto :goto_13

    .line 687
    :catchall_6
    move-exception v0

    .line 688
    move v3, v11

    .line 689
    move/from16 v8, v22

    .line 690
    .line 691
    move/from16 v7, v23

    .line 692
    .line 693
    goto :goto_14

    .line 694
    :catch_15
    move-exception v0

    .line 695
    move v3, v11

    .line 696
    move/from16 v8, v22

    .line 697
    .line 698
    move/from16 v7, v23

    .line 699
    .line 700
    goto :goto_13

    .line 701
    :catchall_7
    move-exception v0

    .line 702
    move v3, v11

    .line 703
    move/from16 v8, v22

    .line 704
    .line 705
    move/from16 v7, v23

    .line 706
    .line 707
    move-object/from16 v10, v19

    .line 708
    .line 709
    goto :goto_14

    .line 710
    :catch_16
    move-exception v0

    .line 711
    move v3, v11

    .line 712
    move/from16 v8, v22

    .line 713
    .line 714
    move/from16 v7, v23

    .line 715
    .line 716
    move-object/from16 v10, v19

    .line 717
    .line 718
    :goto_13
    :try_start_12
    new-instance v11, Lurw;

    .line 719
    .line 720
    const/16 v12, 0x9

    .line 721
    .line 722
    invoke-direct {v11, v0, v12}, Lurw;-><init>(Ljava/io/IOException;I)V

    .line 723
    .line 724
    .line 725
    throw v11
    :try_end_12
    .catchall {:try_start_12 .. :try_end_12} :catchall_8

    .line 726
    :catchall_8
    move-exception v0

    .line 727
    :goto_14
    if-eqz v10, :cond_10

    .line 728
    .line 729
    :try_start_13
    invoke-virtual {v10}, Ljava/io/FileInputStream;->close()V
    :try_end_13
    .catch Ljava/io/IOException; {:try_start_13 .. :try_end_13} :catch_17
    .catch Ljava/lang/RuntimeException; {:try_start_13 .. :try_end_13} :catch_19
    .catchall {:try_start_13 .. :try_end_13} :catchall_9

    .line 730
    .line 731
    .line 732
    :catch_17
    :cond_10
    :try_start_14
    throw v0
    :try_end_14
    .catch Ljava/lang/RuntimeException; {:try_start_14 .. :try_end_14} :catch_19
    .catch Ljava/io/IOException; {:try_start_14 .. :try_end_14} :catch_18
    .catchall {:try_start_14 .. :try_end_14} :catchall_9

    .line 733
    :catchall_9
    move-exception v0

    .line 734
    goto :goto_15

    .line 735
    :catch_18
    move-exception v0

    .line 736
    goto :goto_17

    .line 737
    :catch_19
    move-exception v0

    .line 738
    goto :goto_17

    .line 739
    :catchall_a
    move-exception v0

    .line 740
    move v3, v11

    .line 741
    move/from16 v8, v22

    .line 742
    .line 743
    :goto_15
    move v10, v3

    .line 744
    goto :goto_18

    .line 745
    :catch_1a
    move-exception v0

    .line 746
    goto :goto_16

    .line 747
    :catch_1b
    move-exception v0

    .line 748
    :goto_16
    move v3, v11

    .line 749
    move/from16 v8, v22

    .line 750
    .line 751
    move/from16 v7, v23

    .line 752
    .line 753
    :goto_17
    move v10, v3

    .line 754
    move v11, v7

    .line 755
    move-object/from16 v3, v21

    .line 756
    .line 757
    goto/16 :goto_47

    .line 758
    .line 759
    :catchall_b
    move-exception v0

    .line 760
    move/from16 v8, v22

    .line 761
    .line 762
    move v10, v11

    .line 763
    :goto_18
    move-object/from16 v3, v21

    .line 764
    .line 765
    goto/16 :goto_44

    .line 766
    .line 767
    :catch_1c
    move-exception v0

    .line 768
    goto :goto_19

    .line 769
    :catch_1d
    move-exception v0

    .line 770
    :goto_19
    move/from16 v8, v22

    .line 771
    .line 772
    move/from16 v7, v23

    .line 773
    .line 774
    move v10, v11

    .line 775
    move-object/from16 v3, v21

    .line 776
    .line 777
    goto/16 :goto_42

    .line 778
    .line 779
    :catch_1e
    move/from16 v8, v22

    .line 780
    .line 781
    move/from16 v7, v23

    .line 782
    .line 783
    :try_start_15
    const-string v0, "Badly encoded file url: "

    .line 784
    .line 785
    invoke-static {v3, v0}, La;->cn(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 786
    .line 787
    .line 788
    move-result-object v25

    .line 789
    new-instance v22, Lurl;

    .line 790
    .line 791
    const/16 v26, 0x0

    .line 792
    .line 793
    const/16 v27, 0x0

    .line 794
    .line 795
    const/16 v23, 0x3

    .line 796
    .line 797
    const/16 v24, -0x1

    .line 798
    .line 799
    invoke-direct/range {v22 .. v27}, Lurl;-><init>(IILjava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)V
    :try_end_15
    .catch Ljava/lang/RuntimeException; {:try_start_15 .. :try_end_15} :catch_21
    .catch Ljava/io/IOException; {:try_start_15 .. :try_end_15} :catch_20
    .catchall {:try_start_15 .. :try_end_15} :catchall_c

    .line 800
    .line 801
    .line 802
    move-object/from16 v20, v22

    .line 803
    .line 804
    :goto_1a
    iget v0, v2, Lurp;->k:I

    .line 805
    .line 806
    if-eq v0, v8, :cond_11

    .line 807
    .line 808
    invoke-virtual {v1}, Lurx;->e()V

    .line 809
    .line 810
    .line 811
    :cond_11
    :try_start_16
    invoke-interface {v9}, Lusa;->a()J

    .line 812
    .line 813
    .line 814
    move-result-wide v7

    .line 815
    cmp-long v0, v7, v16

    .line 816
    .line 817
    if-lez v0, :cond_12

    .line 818
    .line 819
    iput v11, v2, Lurp;->i:I
    :try_end_16
    .catch Ljava/io/IOException; {:try_start_16 .. :try_end_16} :catch_1f

    .line 820
    .line 821
    goto :goto_1b

    .line 822
    :catch_1f
    move-exception v0

    .line 823
    sget-object v2, Lurx;->a:Ljava/lang/String;

    .line 824
    .line 825
    const-string v3, "Maybe reset connectionAttempts failed, see exception: "

    .line 826
    .line 827
    invoke-static {v2, v3, v0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 828
    .line 829
    .line 830
    :cond_12
    :goto_1b
    move-object v2, v5

    .line 831
    move-object/from16 v5, v20

    .line 832
    .line 833
    goto/16 :goto_32

    .line 834
    .line 835
    :catchall_c
    move-exception v0

    .line 836
    move-object/from16 v20, v6

    .line 837
    .line 838
    move-object/from16 v6, v21

    .line 839
    .line 840
    goto/16 :goto_40

    .line 841
    .line 842
    :catch_20
    move-exception v0

    .line 843
    goto :goto_1c

    .line 844
    :catch_21
    move-exception v0

    .line 845
    :goto_1c
    move-object/from16 v20, v6

    .line 846
    .line 847
    move-object/from16 v6, v21

    .line 848
    .line 849
    goto/16 :goto_41

    .line 850
    .line 851
    :cond_13
    move-object/from16 v20, v6

    .line 852
    .line 853
    move-object/from16 v6, v21

    .line 854
    .line 855
    move/from16 v8, v22

    .line 856
    .line 857
    move/from16 v7, v23

    .line 858
    .line 859
    :try_start_17
    invoke-static {v5, v6}, Lurx;->a(Ljava/io/File;Ljava/lang/String;)Ljava/lang/String;

    .line 860
    .line 861
    .line 862
    move-result-object v0

    .line 863
    invoke-virtual {v1, v0, v3}, Lurx;->b(Ljava/lang/String;Ljava/lang/String;)Ljava/net/HttpURLConnection;

    .line 864
    .line 865
    .line 866
    move-result-object v13
    :try_end_17
    .catch Ljava/lang/RuntimeException; {:try_start_17 .. :try_end_17} :catch_49
    .catch Ljava/io/IOException; {:try_start_17 .. :try_end_17} :catch_48
    .catchall {:try_start_17 .. :try_end_17} :catchall_1c

    .line 867
    :try_start_18
    const-string v0, "Http request must not be null when actually starting a download"

    .line 868
    .line 869
    if-eqz v13, :cond_2e

    .line 870
    .line 871
    invoke-interface {v10}, Lxdk;->i()Ljava/util/Set;

    .line 872
    .line 873
    .line 874
    move-result-object v0

    .line 875
    invoke-interface {v0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 876
    .line 877
    .line 878
    move-result-object v0

    .line 879
    :goto_1d
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 880
    .line 881
    .line 882
    move-result v14
    :try_end_18
    .catch Ljava/lang/RuntimeException; {:try_start_18 .. :try_end_18} :catch_47
    .catch Ljava/io/IOException; {:try_start_18 .. :try_end_18} :catch_46
    .catchall {:try_start_18 .. :try_end_18} :catchall_1b

    .line 883
    if-eqz v14, :cond_15

    .line 884
    .line 885
    :try_start_19
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 886
    .line 887
    .line 888
    move-result-object v14

    .line 889
    check-cast v14, Ljava/lang/String;

    .line 890
    .line 891
    move-object v7, v10

    .line 892
    check-cast v7, Lwuw;

    .line 893
    .line 894
    invoke-virtual {v7, v14}, Lwuw;->d(Ljava/lang/Object;)Ljava/util/List;

    .line 895
    .line 896
    .line 897
    move-result-object v7

    .line 898
    invoke-interface {v7}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 899
    .line 900
    .line 901
    move-result-object v7

    .line 902
    :goto_1e
    invoke-interface {v7}, Ljava/util/Iterator;->hasNext()Z

    .line 903
    .line 904
    .line 905
    move-result v21

    .line 906
    if-eqz v21, :cond_14

    .line 907
    .line 908
    invoke-interface {v7}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 909
    .line 910
    .line 911
    move-result-object v21

    .line 912
    move-object/from16 v12, v21

    .line 913
    .line 914
    check-cast v12, Ljava/lang/String;

    .line 915
    .line 916
    invoke-virtual {v13, v14, v12}, Ljava/net/HttpURLConnection;->setRequestProperty(Ljava/lang/String;Ljava/lang/String;)V
    :try_end_19
    .catch Ljava/lang/RuntimeException; {:try_start_19 .. :try_end_19} :catch_23
    .catch Ljava/io/IOException; {:try_start_19 .. :try_end_19} :catch_22
    .catchall {:try_start_19 .. :try_end_19} :catchall_1b

    .line 917
    .line 918
    .line 919
    goto :goto_1e

    .line 920
    :cond_14
    const/16 v7, 0xb

    .line 921
    .line 922
    goto :goto_1d

    .line 923
    :catch_22
    move-exception v0

    .line 924
    goto :goto_1f

    .line 925
    :catch_23
    move-exception v0

    .line 926
    :goto_1f
    move-object v3, v6

    .line 927
    move v10, v11

    .line 928
    move-object v7, v13

    .line 929
    move-object/from16 v6, v20

    .line 930
    .line 931
    goto/16 :goto_3b

    .line 932
    .line 933
    :cond_15
    :try_start_1a
    invoke-interface {v9}, Lusa;->a()J

    .line 934
    .line 935
    .line 936
    move-result-wide v11
    :try_end_1a
    .catch Ljava/lang/RuntimeException; {:try_start_1a .. :try_end_1a} :catch_43
    .catch Ljava/io/IOException; {:try_start_1a .. :try_end_1a} :catch_42
    .catchall {:try_start_1a .. :try_end_1a} :catchall_19

    .line 937
    cmp-long v10, v11, v16

    .line 938
    .line 939
    if-lez v10, :cond_16

    .line 940
    .line 941
    :try_start_1b
    const-string v0, "Range"

    .line 942
    .line 943
    new-instance v14, Ljava/lang/StringBuilder;

    .line 944
    .line 945
    invoke-direct {v14}, Ljava/lang/StringBuilder;-><init>()V

    .line 946
    .line 947
    .line 948
    const-string v7, "bytes="

    .line 949
    .line 950
    invoke-virtual {v14, v7}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 951
    .line 952
    .line 953
    invoke-virtual {v14, v11, v12}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    .line 954
    .line 955
    .line 956
    const/16 v7, 0x2d

    .line 957
    .line 958
    invoke-virtual {v14, v7}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 959
    .line 960
    .line 961
    invoke-virtual {v14}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 962
    .line 963
    .line 964
    move-result-object v7

    .line 965
    invoke-virtual {v13, v0, v7}, Ljava/net/HttpURLConnection;->setRequestProperty(Ljava/lang/String;Ljava/lang/String;)V
    :try_end_1b
    .catch Ljava/lang/RuntimeException; {:try_start_1b .. :try_end_1b} :catch_41
    .catch Ljava/io/IOException; {:try_start_1b .. :try_end_1b} :catch_40
    .catchall {:try_start_1b .. :try_end_1b} :catchall_18

    .line 966
    .line 967
    .line 968
    :cond_16
    :try_start_1c
    iget v0, v2, Lurp;->k:I

    .line 969
    .line 970
    invoke-virtual {v1, v13, v0}, Lurx;->n(Ljava/net/HttpURLConnection;I)V

    .line 971
    .line 972
    .line 973
    invoke-virtual {v13}, Ljava/net/HttpURLConnection;->connect()V
    :try_end_1c
    .catch Ljava/io/IOException; {:try_start_1c .. :try_end_1c} :catch_24
    .catch Ljava/lang/RuntimeException; {:try_start_1c .. :try_end_1c} :catch_41
    .catchall {:try_start_1c .. :try_end_1c} :catchall_18

    .line 974
    .line 975
    .line 976
    move-object/from16 v0, v19

    .line 977
    .line 978
    goto :goto_20

    .line 979
    :catch_24
    move-exception v0

    .line 980
    :goto_20
    :try_start_1d
    monitor-enter v1
    :try_end_1d
    .catch Ljava/lang/RuntimeException; {:try_start_1d .. :try_end_1d} :catch_41
    .catch Ljava/io/IOException; {:try_start_1d .. :try_end_1d} :catch_40
    .catchall {:try_start_1d .. :try_end_1d} :catchall_18

    .line 981
    :try_start_1e
    invoke-virtual {v2}, Lurp;->f()Z

    .line 982
    .line 983
    .line 984
    move-result v7
    :try_end_1e
    .catchall {:try_start_1e .. :try_end_1e} :catchall_16

    .line 985
    if-eqz v7, :cond_17

    .line 986
    .line 987
    :try_start_1f
    invoke-virtual {v13}, Ljava/net/HttpURLConnection;->disconnect()V
    :try_end_1f
    .catch Ljava/lang/IllegalStateException; {:try_start_1f .. :try_end_1f} :catch_25
    .catch Ljava/lang/NullPointerException; {:try_start_1f .. :try_end_1f} :catch_25
    .catchall {:try_start_1f .. :try_end_1f} :catchall_16

    .line 988
    .line 989
    .line 990
    :catch_25
    :try_start_20
    new-instance v24, Lurl;

    .line 991
    .line 992
    const/16 v28, 0x0

    .line 993
    .line 994
    const/16 v29, 0x0

    .line 995
    .line 996
    const/16 v25, 0x2

    .line 997
    .line 998
    const/16 v26, -0x1

    .line 999
    .line 1000
    const/16 v27, 0x0

    .line 1001
    .line 1002
    invoke-direct/range {v24 .. v29}, Lurl;-><init>(IILjava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)V
    :try_end_20
    .catchall {:try_start_20 .. :try_end_20} :catchall_16

    .line 1003
    .line 1004
    .line 1005
    :try_start_21
    monitor-exit v1
    :try_end_21
    .catchall {:try_start_21 .. :try_end_21} :catchall_d

    .line 1006
    goto :goto_21

    .line 1007
    :catchall_d
    move-exception v0

    .line 1008
    move-object v3, v6

    .line 1009
    move-wide/from16 v16, v11

    .line 1010
    .line 1011
    move-object v7, v13

    .line 1012
    move-object/from16 v6, v20

    .line 1013
    .line 1014
    move-object/from16 v19, v24

    .line 1015
    .line 1016
    goto/16 :goto_35

    .line 1017
    .line 1018
    :cond_17
    :try_start_22
    monitor-exit v1
    :try_end_22
    .catchall {:try_start_22 .. :try_end_22} :catchall_16

    .line 1019
    if-eqz v0, :cond_1b

    .line 1020
    .line 1021
    :try_start_23
    instance-of v3, v0, Lurv;

    .line 1022
    .line 1023
    if-eqz v3, :cond_18

    .line 1024
    .line 1025
    invoke-virtual {v0}, Ljava/io/IOException;->getMessage()Ljava/lang/String;

    .line 1026
    .line 1027
    .line 1028
    move-result-object v27

    .line 1029
    new-instance v24, Lurl;

    .line 1030
    .line 1031
    const/16 v28, 0x0

    .line 1032
    .line 1033
    const/16 v29, 0x0

    .line 1034
    .line 1035
    const/16 v25, 0x3

    .line 1036
    .line 1037
    const/16 v26, -0x1

    .line 1038
    .line 1039
    invoke-direct/range {v24 .. v29}, Lurl;-><init>(IILjava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 1040
    .line 1041
    .line 1042
    :goto_21
    move-object/from16 v21, v6

    .line 1043
    .line 1044
    move-wide/from16 v16, v11

    .line 1045
    .line 1046
    move-object v7, v13

    .line 1047
    move-object/from16 v6, v20

    .line 1048
    .line 1049
    move-object/from16 v19, v24

    .line 1050
    .line 1051
    const/4 v10, 0x1

    .line 1052
    goto/16 :goto_30

    .line 1053
    .line 1054
    :cond_18
    iget-object v3, v1, Lurx;->c:Laeaf;

    .line 1055
    .line 1056
    iget v3, v3, Laeaf;->a:I
    :try_end_23
    .catch Ljava/lang/RuntimeException; {:try_start_23 .. :try_end_23} :catch_41
    .catch Ljava/io/IOException; {:try_start_23 .. :try_end_23} :catch_40
    .catchall {:try_start_23 .. :try_end_23} :catchall_18

    .line 1057
    .line 1058
    move/from16 v7, p0

    .line 1059
    .line 1060
    if-ge v7, v3, :cond_1a

    .line 1061
    .line 1062
    :try_start_24
    invoke-virtual {v13}, Ljava/net/HttpURLConnection;->disconnect()V
    :try_end_24
    .catch Ljava/lang/IllegalStateException; {:try_start_24 .. :try_end_24} :catch_26
    .catch Ljava/lang/NullPointerException; {:try_start_24 .. :try_end_24} :catch_26

    .line 1063
    .line 1064
    .line 1065
    :catch_26
    iget v0, v2, Lurp;->k:I

    .line 1066
    .line 1067
    if-eq v0, v8, :cond_19

    .line 1068
    .line 1069
    invoke-virtual {v1}, Lurx;->e()V

    .line 1070
    .line 1071
    .line 1072
    :cond_19
    :try_start_25
    invoke-interface {v9}, Lusa;->a()J

    .line 1073
    .line 1074
    .line 1075
    move-result-wide v3

    .line 1076
    cmp-long v0, v3, v11

    .line 1077
    .line 1078
    if-lez v0, :cond_35

    .line 1079
    .line 1080
    const/4 v7, 0x1

    .line 1081
    iput v7, v2, Lurp;->i:I
    :try_end_25
    .catch Ljava/io/IOException; {:try_start_25 .. :try_end_25} :catch_27

    .line 1082
    .line 1083
    goto/16 :goto_4d

    .line 1084
    .line 1085
    :catch_27
    move-exception v0

    .line 1086
    sget-object v3, Lurx;->a:Ljava/lang/String;

    .line 1087
    .line 1088
    const-string v4, "Maybe reset connectionAttempts failed, see exception: "

    .line 1089
    .line 1090
    invoke-static {v3, v4, v0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 1091
    .line 1092
    .line 1093
    goto/16 :goto_4d

    .line 1094
    .line 1095
    :cond_1a
    :try_start_26
    new-instance v3, Lurw;

    .line 1096
    .line 1097
    const/4 v10, 0x5

    .line 1098
    invoke-direct {v3, v0, v10}, Lurw;-><init>(Ljava/io/IOException;I)V

    .line 1099
    .line 1100
    .line 1101
    throw v3

    .line 1102
    :cond_1b
    invoke-virtual {v13}, Ljava/net/HttpURLConnection;->getResponseCode()I

    .line 1103
    .line 1104
    .line 1105
    move-result v0
    :try_end_26
    .catch Ljava/lang/RuntimeException; {:try_start_26 .. :try_end_26} :catch_41
    .catch Ljava/io/IOException; {:try_start_26 .. :try_end_26} :catch_40
    .catchall {:try_start_26 .. :try_end_26} :catchall_18

    .line 1106
    const/16 v14, 0xc8

    .line 1107
    .line 1108
    if-lt v0, v14, :cond_2a

    .line 1109
    .line 1110
    const/16 v14, 0x12c

    .line 1111
    .line 1112
    if-ge v0, v14, :cond_2a

    .line 1113
    .line 1114
    :try_start_27
    invoke-virtual {v13}, Ljava/net/HttpURLConnection;->getResponseCode()I

    .line 1115
    .line 1116
    .line 1117
    move-result v0
    :try_end_27
    .catch Ljava/lang/RuntimeException; {:try_start_27 .. :try_end_27} :catch_3b
    .catch Ljava/io/IOException; {:try_start_27 .. :try_end_27} :catch_3a
    .catchall {:try_start_27 .. :try_end_27} :catchall_14

    .line 1118
    const/16 v3, 0xce

    .line 1119
    .line 1120
    if-ne v0, v3, :cond_1c

    .line 1121
    .line 1122
    const/4 v0, 0x1

    .line 1123
    goto :goto_22

    .line 1124
    :cond_1c
    move/from16 v0, v18

    .line 1125
    .line 1126
    :goto_22
    if-eqz v0, :cond_1d

    .line 1127
    .line 1128
    if-nez v10, :cond_1d

    .line 1129
    .line 1130
    :try_start_28
    sget-object v3, Lurx;->a:Ljava/lang/String;

    .line 1131
    .line 1132
    const-string v14, "Got partial HTTP response, but no existing bytes"

    .line 1133
    .line 1134
    invoke-static {v3, v14}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 1135
    .line 1136
    .line 1137
    :cond_1d
    if-lez v10, :cond_1f

    .line 1138
    .line 1139
    if-eqz v0, :cond_1e

    .line 1140
    .line 1141
    invoke-virtual/range {v20 .. v20}, Ljava/io/File;->getName()Ljava/lang/String;

    .line 1142
    .line 1143
    .line 1144
    goto :goto_23

    .line 1145
    :cond_1e
    invoke-virtual/range {v20 .. v20}, Ljava/io/File;->getName()Ljava/lang/String;
    :try_end_28
    .catch Ljava/lang/RuntimeException; {:try_start_28 .. :try_end_28} :catch_41
    .catch Ljava/io/IOException; {:try_start_28 .. :try_end_28} :catch_40
    .catchall {:try_start_28 .. :try_end_28} :catchall_18

    .line 1146
    .line 1147
    .line 1148
    :cond_1f
    :goto_23
    :try_start_29
    const-string v3, "Transfer-Encoding"

    .line 1149
    .line 1150
    invoke-virtual {v13, v3}, Ljava/net/HttpURLConnection;->getHeaderField(Ljava/lang/String;)Ljava/lang/String;

    .line 1151
    .line 1152
    .line 1153
    move-result-object v3
    :try_end_29
    .catch Ljava/lang/RuntimeException; {:try_start_29 .. :try_end_29} :catch_3b
    .catch Ljava/io/IOException; {:try_start_29 .. :try_end_29} :catch_3a
    .catchall {:try_start_29 .. :try_end_29} :catchall_14

    .line 1154
    const-wide/16 v21, -0x1

    .line 1155
    .line 1156
    if-eqz v3, :cond_20

    .line 1157
    .line 1158
    :try_start_2a
    const-string v10, "identity"

    .line 1159
    .line 1160
    invoke-virtual {v3, v10}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 1161
    .line 1162
    .line 1163
    move-result v3
    :try_end_2a
    .catch Ljava/lang/RuntimeException; {:try_start_2a .. :try_end_2a} :catch_41
    .catch Ljava/io/IOException; {:try_start_2a .. :try_end_2a} :catch_40
    .catchall {:try_start_2a .. :try_end_2a} :catchall_18

    .line 1164
    if-eqz v3, :cond_21

    .line 1165
    .line 1166
    :cond_20
    :try_start_2b
    const-string v3, "Content-Length"

    .line 1167
    .line 1168
    invoke-virtual {v13, v3}, Ljava/net/HttpURLConnection;->getHeaderField(Ljava/lang/String;)Ljava/lang/String;

    .line 1169
    .line 1170
    .line 1171
    move-result-object v3
    :try_end_2b
    .catch Ljava/lang/RuntimeException; {:try_start_2b .. :try_end_2b} :catch_3b
    .catch Ljava/io/IOException; {:try_start_2b .. :try_end_2b} :catch_3a
    .catchall {:try_start_2b .. :try_end_2b} :catchall_14

    .line 1172
    if-eqz v3, :cond_21

    .line 1173
    .line 1174
    :try_start_2c
    invoke-static {v3}, Ljava/lang/Long;->parseLong(Ljava/lang/String;)J

    .line 1175
    .line 1176
    .line 1177
    move-result-wide v21
    :try_end_2c
    .catch Ljava/lang/NumberFormatException; {:try_start_2c .. :try_end_2c} :catch_28
    .catch Ljava/lang/RuntimeException; {:try_start_2c .. :try_end_2c} :catch_41
    .catch Ljava/io/IOException; {:try_start_2c .. :try_end_2c} :catch_40
    .catchall {:try_start_2c .. :try_end_2c} :catchall_18

    .line 1178
    goto :goto_24

    .line 1179
    :catch_28
    :try_start_2d
    sget-object v10, Lurx;->a:Ljava/lang/String;

    .line 1180
    .line 1181
    const-string v14, "Unparseable Content-Length: "

    .line 1182
    .line 1183
    invoke-static {v3, v14}, La;->cn(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 1184
    .line 1185
    .line 1186
    move-result-object v3

    .line 1187
    invoke-static {v10, v3}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I
    :try_end_2d
    .catch Ljava/lang/RuntimeException; {:try_start_2d .. :try_end_2d} :catch_41
    .catch Ljava/io/IOException; {:try_start_2d .. :try_end_2d} :catch_40
    .catchall {:try_start_2d .. :try_end_2d} :catchall_18

    .line 1188
    .line 1189
    .line 1190
    :cond_21
    :goto_24
    :try_start_2e
    invoke-virtual {v13}, Ljava/net/HttpURLConnection;->getInputStream()Ljava/io/InputStream;

    .line 1191
    .line 1192
    .line 1193
    move-result-object v10
    :try_end_2e
    .catch Ljava/lang/ClassCastException; {:try_start_2e .. :try_end_2e} :catch_36
    .catch Ljava/io/IOException; {:try_start_2e .. :try_end_2e} :catch_35
    .catch Ljava/lang/RuntimeException; {:try_start_2e .. :try_end_2e} :catch_3b
    .catchall {:try_start_2e .. :try_end_2e} :catchall_14

    .line 1194
    const/4 v7, 0x1

    .line 1195
    if-eq v7, v0, :cond_22

    .line 1196
    .line 1197
    move-wide/from16 v30, v16

    .line 1198
    .line 1199
    move-wide/from16 v16, v11

    .line 1200
    .line 1201
    move-wide/from16 v11, v30

    .line 1202
    .line 1203
    goto :goto_25

    .line 1204
    :cond_22
    move-wide/from16 v16, v11

    .line 1205
    .line 1206
    :goto_25
    move v3, v7

    .line 1207
    move-object v7, v13

    .line 1208
    move-wide/from16 v13, v21

    .line 1209
    .line 1210
    :try_start_2f
    invoke-interface/range {v9 .. v14}, Lusa;->b(Ljava/io/InputStream;JJ)V
    :try_end_2f
    .catch Ljava/io/IOException; {:try_start_2f .. :try_end_2f} :catch_2f
    .catchall {:try_start_2f .. :try_end_2f} :catchall_f

    .line 1211
    .line 1212
    .line 1213
    :try_start_30
    invoke-virtual {v10}, Ljava/io/InputStream;->close()V
    :try_end_30
    .catch Ljava/io/IOException; {:try_start_30 .. :try_end_30} :catch_2c
    .catch Ljava/lang/RuntimeException; {:try_start_30 .. :try_end_30} :catch_2b
    .catchall {:try_start_30 .. :try_end_30} :catchall_e

    .line 1214
    .line 1215
    .line 1216
    :try_start_31
    invoke-virtual {v7}, Ljava/net/HttpURLConnection;->disconnect()V
    :try_end_31
    .catch Ljava/lang/IllegalStateException; {:try_start_31 .. :try_end_31} :catch_29
    .catch Ljava/lang/NullPointerException; {:try_start_31 .. :try_end_31} :catch_29

    .line 1217
    .line 1218
    .line 1219
    :catch_29
    iget v0, v2, Lurp;->k:I

    .line 1220
    .line 1221
    if-eq v0, v8, :cond_23

    .line 1222
    .line 1223
    invoke-virtual {v1}, Lurx;->e()V

    .line 1224
    .line 1225
    .line 1226
    :cond_23
    :try_start_32
    invoke-interface {v9}, Lusa;->a()J

    .line 1227
    .line 1228
    .line 1229
    move-result-wide v7

    .line 1230
    cmp-long v0, v7, v16

    .line 1231
    .line 1232
    if-lez v0, :cond_24

    .line 1233
    .line 1234
    iput v3, v2, Lurp;->i:I
    :try_end_32
    .catch Ljava/io/IOException; {:try_start_32 .. :try_end_32} :catch_2a

    .line 1235
    .line 1236
    goto :goto_26

    .line 1237
    :catch_2a
    move-exception v0

    .line 1238
    sget-object v2, Lurx;->a:Ljava/lang/String;

    .line 1239
    .line 1240
    const-string v3, "Maybe reset connectionAttempts failed, see exception: "

    .line 1241
    .line 1242
    invoke-static {v2, v3, v0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 1243
    .line 1244
    .line 1245
    :cond_24
    :goto_26
    move-object v2, v5

    .line 1246
    const/4 v5, 0x0

    .line 1247
    move-object v3, v6

    .line 1248
    move-object/from16 v6, v20

    .line 1249
    .line 1250
    goto/16 :goto_4f

    .line 1251
    .line 1252
    :catchall_e
    move-exception v0

    .line 1253
    move-object/from16 v21, v6

    .line 1254
    .line 1255
    move-object/from16 v6, v20

    .line 1256
    .line 1257
    goto/16 :goto_2d

    .line 1258
    .line 1259
    :catch_2b
    move-exception v0

    .line 1260
    move-object/from16 v21, v6

    .line 1261
    .line 1262
    move-object/from16 v6, v20

    .line 1263
    .line 1264
    goto :goto_27

    .line 1265
    :catch_2c
    move-exception v0

    .line 1266
    move-object/from16 v21, v6

    .line 1267
    .line 1268
    move-object/from16 v6, v20

    .line 1269
    .line 1270
    :try_start_33
    instance-of v10, v0, Lurw;

    .line 1271
    .line 1272
    if-nez v10, :cond_25

    .line 1273
    .line 1274
    new-instance v10, Lurw;

    .line 1275
    .line 1276
    const/16 v11, 0xb

    .line 1277
    .line 1278
    invoke-direct {v10, v0, v11}, Lurw;-><init>(Ljava/io/IOException;I)V

    .line 1279
    .line 1280
    .line 1281
    throw v10

    .line 1282
    :cond_25
    throw v0
    :try_end_33
    .catch Ljava/lang/RuntimeException; {:try_start_33 .. :try_end_33} :catch_2e
    .catch Ljava/io/IOException; {:try_start_33 .. :try_end_33} :catch_2d
    .catchall {:try_start_33 .. :try_end_33} :catchall_13

    .line 1283
    :catch_2d
    move-exception v0

    .line 1284
    goto :goto_27

    .line 1285
    :catch_2e
    move-exception v0

    .line 1286
    :goto_27
    move v10, v3

    .line 1287
    move-object/from16 v3, v21

    .line 1288
    .line 1289
    goto/16 :goto_3b

    .line 1290
    .line 1291
    :catchall_f
    move-exception v0

    .line 1292
    move-object/from16 v21, v6

    .line 1293
    .line 1294
    move-object/from16 v6, v20

    .line 1295
    .line 1296
    goto :goto_28

    .line 1297
    :catch_2f
    move-exception v0

    .line 1298
    move-object/from16 v21, v6

    .line 1299
    .line 1300
    move-object/from16 v6, v20

    .line 1301
    .line 1302
    :try_start_34
    instance-of v11, v0, Lurw;

    .line 1303
    .line 1304
    if-nez v11, :cond_27

    .line 1305
    .line 1306
    instance-of v11, v0, Ljava/net/SocketTimeoutException;
    :try_end_34
    .catchall {:try_start_34 .. :try_end_34} :catchall_11

    .line 1307
    .line 1308
    if-eqz v11, :cond_26

    .line 1309
    .line 1310
    :try_start_35
    new-instance v11, Lurw;

    .line 1311
    .line 1312
    const/16 v12, 0x8

    .line 1313
    .line 1314
    invoke-direct {v11, v0, v12}, Lurw;-><init>(Ljava/io/IOException;I)V

    .line 1315
    .line 1316
    .line 1317
    throw v11
    :try_end_35
    .catchall {:try_start_35 .. :try_end_35} :catchall_10

    .line 1318
    :catchall_10
    move-exception v0

    .line 1319
    move v12, v3

    .line 1320
    goto :goto_29

    .line 1321
    :cond_26
    :try_start_36
    new-instance v11, Lurw;

    .line 1322
    .line 1323
    const/16 v12, 0xb

    .line 1324
    .line 1325
    invoke-direct {v11, v0, v12}, Lurw;-><init>(Ljava/io/IOException;I)V

    .line 1326
    .line 1327
    .line 1328
    throw v11

    .line 1329
    :cond_27
    throw v0
    :try_end_36
    .catchall {:try_start_36 .. :try_end_36} :catchall_11

    .line 1330
    :catchall_11
    move-exception v0

    .line 1331
    :goto_28
    move/from16 v12, v18

    .line 1332
    .line 1333
    :goto_29
    :try_start_37
    invoke-virtual {v10}, Ljava/io/InputStream;->close()V
    :try_end_37
    .catch Ljava/io/IOException; {:try_start_37 .. :try_end_37} :catch_30
    .catch Ljava/lang/RuntimeException; {:try_start_37 .. :try_end_37} :catch_34
    .catchall {:try_start_37 .. :try_end_37} :catchall_12

    .line 1334
    .line 1335
    .line 1336
    :try_start_38
    throw v0

    .line 1337
    :catch_30
    move-exception v0

    .line 1338
    instance-of v10, v0, Lurw;

    .line 1339
    .line 1340
    if-nez v10, :cond_28

    .line 1341
    .line 1342
    new-instance v10, Lurw;
    :try_end_38
    .catch Ljava/lang/RuntimeException; {:try_start_38 .. :try_end_38} :catch_34
    .catch Ljava/io/IOException; {:try_start_38 .. :try_end_38} :catch_33
    .catchall {:try_start_38 .. :try_end_38} :catchall_12

    .line 1343
    .line 1344
    const/16 v11, 0xb

    .line 1345
    .line 1346
    :try_start_39
    invoke-direct {v10, v0, v11}, Lurw;-><init>(Ljava/io/IOException;I)V

    .line 1347
    .line 1348
    .line 1349
    throw v10

    .line 1350
    :cond_28
    const/16 v11, 0xb

    .line 1351
    .line 1352
    throw v0
    :try_end_39
    .catch Ljava/lang/RuntimeException; {:try_start_39 .. :try_end_39} :catch_32
    .catch Ljava/io/IOException; {:try_start_39 .. :try_end_39} :catch_31
    .catchall {:try_start_39 .. :try_end_39} :catchall_12

    .line 1353
    :catch_31
    move-exception v0

    .line 1354
    goto :goto_2b

    .line 1355
    :catch_32
    move-exception v0

    .line 1356
    goto :goto_2b

    .line 1357
    :catchall_12
    move-exception v0

    .line 1358
    move v10, v3

    .line 1359
    move-object v11, v5

    .line 1360
    move v13, v12

    .line 1361
    move-object/from16 v5, v19

    .line 1362
    .line 1363
    move-object/from16 v3, v21

    .line 1364
    .line 1365
    goto/16 :goto_3d

    .line 1366
    .line 1367
    :catch_33
    move-exception v0

    .line 1368
    goto :goto_2a

    .line 1369
    :catch_34
    move-exception v0

    .line 1370
    :goto_2a
    const/16 v11, 0xb

    .line 1371
    .line 1372
    :goto_2b
    move-object/from16 v10, v19

    .line 1373
    .line 1374
    move-object/from16 v19, v7

    .line 1375
    .line 1376
    move-object v7, v10

    .line 1377
    move v10, v3

    .line 1378
    move v13, v12

    .line 1379
    move-object/from16 v3, v21

    .line 1380
    .line 1381
    goto/16 :goto_48

    .line 1382
    .line 1383
    :catch_35
    move-exception v0

    .line 1384
    move-object/from16 v21, v6

    .line 1385
    .line 1386
    move-wide/from16 v16, v11

    .line 1387
    .line 1388
    move-object v7, v13

    .line 1389
    move-object/from16 v6, v20

    .line 1390
    .line 1391
    const/4 v3, 0x1

    .line 1392
    const/16 v11, 0xb

    .line 1393
    .line 1394
    goto :goto_2c

    .line 1395
    :catch_36
    move-exception v0

    .line 1396
    move-object/from16 v21, v6

    .line 1397
    .line 1398
    move-wide/from16 v16, v11

    .line 1399
    .line 1400
    move-object v7, v13

    .line 1401
    move-object/from16 v6, v20

    .line 1402
    .line 1403
    const/4 v3, 0x1

    .line 1404
    const/16 v11, 0xb

    .line 1405
    .line 1406
    :try_start_3a
    sget v10, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 1407
    .line 1408
    const/16 v12, 0x1a

    .line 1409
    .line 1410
    if-ne v10, v12, :cond_29

    .line 1411
    .line 1412
    new-instance v10, Ljava/io/IOException;

    .line 1413
    .line 1414
    const-string v12, "Exception in connect."

    .line 1415
    .line 1416
    invoke-direct {v10, v12, v0}, Ljava/io/IOException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 1417
    .line 1418
    .line 1419
    throw v10

    .line 1420
    :cond_29
    throw v0
    :try_end_3a
    .catch Ljava/io/IOException; {:try_start_3a .. :try_end_3a} :catch_37
    .catch Ljava/lang/RuntimeException; {:try_start_3a .. :try_end_3a} :catch_39
    .catchall {:try_start_3a .. :try_end_3a} :catchall_13

    .line 1421
    :catch_37
    move-exception v0

    .line 1422
    :goto_2c
    :try_start_3b
    new-instance v10, Lurw;

    .line 1423
    .line 1424
    const/4 v12, 0x6

    .line 1425
    invoke-direct {v10, v0, v12}, Lurw;-><init>(Ljava/io/IOException;I)V

    .line 1426
    .line 1427
    .line 1428
    throw v10
    :try_end_3b
    .catch Ljava/lang/RuntimeException; {:try_start_3b .. :try_end_3b} :catch_39
    .catch Ljava/io/IOException; {:try_start_3b .. :try_end_3b} :catch_38
    .catchall {:try_start_3b .. :try_end_3b} :catchall_13

    .line 1429
    :catchall_13
    move-exception v0

    .line 1430
    goto :goto_2d

    .line 1431
    :catch_38
    move-exception v0

    .line 1432
    goto :goto_2f

    .line 1433
    :catch_39
    move-exception v0

    .line 1434
    goto :goto_2f

    .line 1435
    :catchall_14
    move-exception v0

    .line 1436
    move-object/from16 v21, v6

    .line 1437
    .line 1438
    move-wide/from16 v16, v11

    .line 1439
    .line 1440
    move-object v7, v13

    .line 1441
    move-object/from16 v6, v20

    .line 1442
    .line 1443
    const/4 v3, 0x1

    .line 1444
    :goto_2d
    move v10, v3

    .line 1445
    goto/16 :goto_33

    .line 1446
    .line 1447
    :catch_3a
    move-exception v0

    .line 1448
    goto :goto_2e

    .line 1449
    :catch_3b
    move-exception v0

    .line 1450
    :goto_2e
    move-object/from16 v21, v6

    .line 1451
    .line 1452
    move-wide/from16 v16, v11

    .line 1453
    .line 1454
    move-object v7, v13

    .line 1455
    move-object/from16 v6, v20

    .line 1456
    .line 1457
    const/4 v3, 0x1

    .line 1458
    const/16 v11, 0xb

    .line 1459
    .line 1460
    :goto_2f
    move v10, v3

    .line 1461
    goto/16 :goto_34

    .line 1462
    .line 1463
    :cond_2a
    move-object/from16 v21, v6

    .line 1464
    .line 1465
    move-wide/from16 v16, v11

    .line 1466
    .line 1467
    move-object v7, v13

    .line 1468
    move-object/from16 v6, v20

    .line 1469
    .line 1470
    const/4 v10, 0x1

    .line 1471
    const/16 v11, 0xb

    .line 1472
    .line 1473
    :try_start_3c
    sget-object v12, Lurx;->a:Ljava/lang/String;

    .line 1474
    .line 1475
    new-instance v13, Ljava/lang/StringBuilder;

    .line 1476
    .line 1477
    invoke-direct {v13}, Ljava/lang/StringBuilder;-><init>()V

    .line 1478
    .line 1479
    .line 1480
    const-string v14, "Non-success http response code "

    .line 1481
    .line 1482
    invoke-virtual {v13, v14}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 1483
    .line 1484
    .line 1485
    invoke-virtual {v13, v0}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 1486
    .line 1487
    .line 1488
    const-string v14, " for: "

    .line 1489
    .line 1490
    invoke-virtual {v13, v14}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 1491
    .line 1492
    .line 1493
    invoke-virtual {v13, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 1494
    .line 1495
    .line 1496
    invoke-virtual {v13}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 1497
    .line 1498
    .line 1499
    move-result-object v3

    .line 1500
    invoke-static {v12, v3}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 1501
    .line 1502
    .line 1503
    const/16 v3, 0x1a0

    .line 1504
    .line 1505
    if-eq v0, v3, :cond_2b

    .line 1506
    .line 1507
    new-instance v24, Lurl;

    .line 1508
    .line 1509
    const/16 v28, 0x0

    .line 1510
    .line 1511
    const/16 v29, 0x0

    .line 1512
    .line 1513
    const/16 v25, 0x4

    .line 1514
    .line 1515
    const/16 v27, 0x0

    .line 1516
    .line 1517
    move/from16 v26, v0

    .line 1518
    .line 1519
    invoke-direct/range {v24 .. v29}, Lurl;-><init>(IILjava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)V
    :try_end_3c
    .catch Ljava/lang/RuntimeException; {:try_start_3c .. :try_end_3c} :catch_3f
    .catch Ljava/io/IOException; {:try_start_3c .. :try_end_3c} :catch_3e
    .catchall {:try_start_3c .. :try_end_3c} :catchall_15

    .line 1520
    .line 1521
    .line 1522
    move-object/from16 v19, v24

    .line 1523
    .line 1524
    :cond_2b
    :goto_30
    :try_start_3d
    invoke-virtual {v7}, Ljava/net/HttpURLConnection;->disconnect()V
    :try_end_3d
    .catch Ljava/lang/IllegalStateException; {:try_start_3d .. :try_end_3d} :catch_3c
    .catch Ljava/lang/NullPointerException; {:try_start_3d .. :try_end_3d} :catch_3c

    .line 1525
    .line 1526
    .line 1527
    :catch_3c
    iget v0, v2, Lurp;->k:I

    .line 1528
    .line 1529
    if-eq v0, v8, :cond_2c

    .line 1530
    .line 1531
    invoke-virtual {v1}, Lurx;->e()V

    .line 1532
    .line 1533
    .line 1534
    :cond_2c
    :try_start_3e
    invoke-interface {v9}, Lusa;->a()J

    .line 1535
    .line 1536
    .line 1537
    move-result-wide v7

    .line 1538
    cmp-long v0, v7, v16

    .line 1539
    .line 1540
    if-lez v0, :cond_2d

    .line 1541
    .line 1542
    iput v10, v2, Lurp;->i:I
    :try_end_3e
    .catch Ljava/io/IOException; {:try_start_3e .. :try_end_3e} :catch_3d

    .line 1543
    .line 1544
    goto :goto_31

    .line 1545
    :catch_3d
    move-exception v0

    .line 1546
    sget-object v2, Lurx;->a:Ljava/lang/String;

    .line 1547
    .line 1548
    const-string v3, "Maybe reset connectionAttempts failed, see exception: "

    .line 1549
    .line 1550
    invoke-static {v2, v3, v0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 1551
    .line 1552
    .line 1553
    :cond_2d
    :goto_31
    move-object v2, v5

    .line 1554
    move-object/from16 v5, v19

    .line 1555
    .line 1556
    :goto_32
    move-object/from16 v3, v21

    .line 1557
    .line 1558
    goto/16 :goto_4f

    .line 1559
    .line 1560
    :catchall_15
    move-exception v0

    .line 1561
    :goto_33
    move-object/from16 v3, v21

    .line 1562
    .line 1563
    goto/16 :goto_3c

    .line 1564
    .line 1565
    :catch_3e
    move-exception v0

    .line 1566
    goto :goto_34

    .line 1567
    :catch_3f
    move-exception v0

    .line 1568
    :goto_34
    move-object/from16 v3, v21

    .line 1569
    .line 1570
    goto/16 :goto_3f

    .line 1571
    .line 1572
    :catchall_16
    move-exception v0

    .line 1573
    move-object v3, v6

    .line 1574
    move-wide/from16 v16, v11

    .line 1575
    .line 1576
    move-object v7, v13

    .line 1577
    move-object/from16 v6, v20

    .line 1578
    .line 1579
    :goto_35
    const/4 v10, 0x1

    .line 1580
    const/16 v11, 0xb

    .line 1581
    .line 1582
    :goto_36
    :try_start_3f
    monitor-exit v1
    :try_end_3f
    .catchall {:try_start_3f .. :try_end_3f} :catchall_17

    .line 1583
    :try_start_40
    throw v0

    .line 1584
    :catchall_17
    move-exception v0

    .line 1585
    goto :goto_36

    .line 1586
    :catchall_18
    move-exception v0

    .line 1587
    move-object v3, v6

    .line 1588
    move-wide/from16 v16, v11

    .line 1589
    .line 1590
    goto :goto_38

    .line 1591
    :catch_40
    move-exception v0

    .line 1592
    goto :goto_37

    .line 1593
    :catch_41
    move-exception v0

    .line 1594
    :goto_37
    move-object v3, v6

    .line 1595
    move-wide/from16 v16, v11

    .line 1596
    .line 1597
    goto :goto_3a

    .line 1598
    :catchall_19
    move-exception v0

    .line 1599
    move-object v3, v6

    .line 1600
    :goto_38
    move-object v7, v13

    .line 1601
    move-object/from16 v6, v20

    .line 1602
    .line 1603
    const/4 v10, 0x1

    .line 1604
    goto :goto_3c

    .line 1605
    :catch_42
    move-exception v0

    .line 1606
    goto :goto_39

    .line 1607
    :catch_43
    move-exception v0

    .line 1608
    :goto_39
    move-object v3, v6

    .line 1609
    :goto_3a
    move-object v7, v13

    .line 1610
    move-object/from16 v6, v20

    .line 1611
    .line 1612
    const/4 v10, 0x1

    .line 1613
    :goto_3b
    const/16 v11, 0xb

    .line 1614
    .line 1615
    goto :goto_3f

    .line 1616
    :cond_2e
    move-object v3, v6

    .line 1617
    move v10, v11

    .line 1618
    move-object/from16 v6, v20

    .line 1619
    .line 1620
    move v11, v7

    .line 1621
    move-object v7, v13

    .line 1622
    new-instance v12, Ljava/lang/NullPointerException;

    .line 1623
    .line 1624
    invoke-direct {v12, v0}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 1625
    .line 1626
    .line 1627
    throw v12
    :try_end_40
    .catch Ljava/lang/RuntimeException; {:try_start_40 .. :try_end_40} :catch_45
    .catch Ljava/io/IOException; {:try_start_40 .. :try_end_40} :catch_44
    .catchall {:try_start_40 .. :try_end_40} :catchall_1a

    .line 1628
    :catchall_1a
    move-exception v0

    .line 1629
    goto :goto_3c

    .line 1630
    :catch_44
    move-exception v0

    .line 1631
    goto :goto_3f

    .line 1632
    :catch_45
    move-exception v0

    .line 1633
    goto :goto_3f

    .line 1634
    :catchall_1b
    move-exception v0

    .line 1635
    move-object v3, v6

    .line 1636
    move v10, v11

    .line 1637
    move-object v7, v13

    .line 1638
    move-object/from16 v6, v20

    .line 1639
    .line 1640
    :goto_3c
    move-object v11, v5

    .line 1641
    move/from16 v13, v18

    .line 1642
    .line 1643
    move-object/from16 v5, v19

    .line 1644
    .line 1645
    :goto_3d
    move-object/from16 v19, v7

    .line 1646
    .line 1647
    goto/16 :goto_51

    .line 1648
    .line 1649
    :catch_46
    move-exception v0

    .line 1650
    goto :goto_3e

    .line 1651
    :catch_47
    move-exception v0

    .line 1652
    :goto_3e
    move-object v3, v6

    .line 1653
    move v10, v11

    .line 1654
    move-object/from16 v6, v20

    .line 1655
    .line 1656
    move v11, v7

    .line 1657
    move-object v7, v13

    .line 1658
    :goto_3f
    move-object/from16 v13, v19

    .line 1659
    .line 1660
    move-object/from16 v19, v7

    .line 1661
    .line 1662
    move-object v7, v13

    .line 1663
    move/from16 v13, v18

    .line 1664
    .line 1665
    goto :goto_48

    .line 1666
    :catchall_1c
    move-exception v0

    .line 1667
    :goto_40
    move-object v3, v6

    .line 1668
    move v10, v11

    .line 1669
    move-object/from16 v6, v20

    .line 1670
    .line 1671
    goto :goto_44

    .line 1672
    :catch_48
    move-exception v0

    .line 1673
    goto :goto_41

    .line 1674
    :catch_49
    move-exception v0

    .line 1675
    :goto_41
    move-object v3, v6

    .line 1676
    move v10, v11

    .line 1677
    move-object/from16 v6, v20

    .line 1678
    .line 1679
    :goto_42
    move v11, v7

    .line 1680
    goto :goto_47

    .line 1681
    :catchall_1d
    move-exception v0

    .line 1682
    move-object v3, v6

    .line 1683
    move v8, v11

    .line 1684
    move v10, v12

    .line 1685
    move-object/from16 v6, v18

    .line 1686
    .line 1687
    :goto_43
    move/from16 v18, v13

    .line 1688
    .line 1689
    :goto_44
    move-object v7, v0

    .line 1690
    move-object v11, v5

    .line 1691
    move/from16 v13, v18

    .line 1692
    .line 1693
    move-object/from16 v5, v19

    .line 1694
    .line 1695
    goto/16 :goto_52

    .line 1696
    .line 1697
    :catch_4a
    move-exception v0

    .line 1698
    goto :goto_45

    .line 1699
    :catch_4b
    move-exception v0

    .line 1700
    :goto_45
    move-object v3, v6

    .line 1701
    move v8, v11

    .line 1702
    move v10, v12

    .line 1703
    move-object/from16 v6, v18

    .line 1704
    .line 1705
    :goto_46
    const/16 v11, 0xb

    .line 1706
    .line 1707
    move/from16 v18, v13

    .line 1708
    .line 1709
    :goto_47
    move/from16 v13, v18

    .line 1710
    .line 1711
    move-object/from16 v7, v19

    .line 1712
    .line 1713
    :goto_48
    :try_start_41
    invoke-virtual {v2}, Lurp;->f()Z

    .line 1714
    .line 1715
    .line 1716
    move-result v12

    .line 1717
    if-eqz v12, :cond_2f

    .line 1718
    .line 1719
    new-instance v20, Lurl;

    .line 1720
    .line 1721
    const/16 v24, 0x0

    .line 1722
    .line 1723
    const/16 v25, 0x0

    .line 1724
    .line 1725
    const/16 v21, 0x2

    .line 1726
    .line 1727
    const/16 v22, -0x1

    .line 1728
    .line 1729
    const/16 v23, 0x0

    .line 1730
    .line 1731
    invoke-direct/range {v20 .. v25}, Lurl;-><init>(IILjava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 1732
    .line 1733
    .line 1734
    move/from16 v12, v18

    .line 1735
    .line 1736
    move-object/from16 v7, v20

    .line 1737
    .line 1738
    goto :goto_4b

    .line 1739
    :cond_2f
    invoke-virtual {v1, v15}, Lurx;->k(Luro;)Z

    .line 1740
    .line 1741
    .line 1742
    move-result v12

    .line 1743
    if-nez v12, :cond_30

    .line 1744
    .line 1745
    move v12, v10

    .line 1746
    goto :goto_4b

    .line 1747
    :cond_30
    sget-object v12, Lurx;->a:Ljava/lang/String;

    .line 1748
    .line 1749
    const-string v14, "Request failed for unknown reason, see exception: "

    .line 1750
    .line 1751
    invoke-static {v12, v14, v0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 1752
    .line 1753
    .line 1754
    instance-of v12, v0, Lurw;

    .line 1755
    .line 1756
    if-eqz v12, :cond_31

    .line 1757
    .line 1758
    check-cast v0, Lurw;

    .line 1759
    .line 1760
    iget v11, v0, Lurw;->a:I

    .line 1761
    .line 1762
    invoke-static {v11, v0}, Lurl;->a(ILjava/lang/Throwable;)Lurl;

    .line 1763
    .line 1764
    .line 1765
    move-result-object v7

    .line 1766
    goto :goto_4a

    .line 1767
    :cond_31
    instance-of v12, v0, Ljava/io/IOException;

    .line 1768
    .line 1769
    if-eq v10, v12, :cond_32

    .line 1770
    .line 1771
    move v12, v10

    .line 1772
    goto :goto_49

    .line 1773
    :cond_32
    move v12, v11

    .line 1774
    :goto_49
    invoke-static {v12, v0}, Lurl;->a(ILjava/lang/Throwable;)Lurl;

    .line 1775
    .line 1776
    .line 1777
    move-result-object v7
    :try_end_41
    .catchall {:try_start_41 .. :try_end_41} :catchall_1e

    .line 1778
    :goto_4a
    move/from16 v12, v18

    .line 1779
    .line 1780
    :goto_4b
    invoke-static/range {v19 .. v19}, Lurx;->j(Ljava/net/HttpURLConnection;)V

    .line 1781
    .line 1782
    .line 1783
    iget v0, v2, Lurp;->k:I

    .line 1784
    .line 1785
    if-eq v0, v8, :cond_33

    .line 1786
    .line 1787
    invoke-virtual {v1}, Lurx;->e()V

    .line 1788
    .line 1789
    .line 1790
    :cond_33
    :try_start_42
    invoke-interface {v9}, Lusa;->a()J

    .line 1791
    .line 1792
    .line 1793
    move-result-wide v8

    .line 1794
    cmp-long v0, v8, v16

    .line 1795
    .line 1796
    if-lez v0, :cond_34

    .line 1797
    .line 1798
    iput v10, v2, Lurp;->i:I
    :try_end_42
    .catch Ljava/io/IOException; {:try_start_42 .. :try_end_42} :catch_4c

    .line 1799
    .line 1800
    goto :goto_4c

    .line 1801
    :catch_4c
    move-exception v0

    .line 1802
    sget-object v8, Lurx;->a:Ljava/lang/String;

    .line 1803
    .line 1804
    const-string v9, "Maybe reset connectionAttempts failed, see exception: "

    .line 1805
    .line 1806
    invoke-static {v8, v9, v0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 1807
    .line 1808
    .line 1809
    :cond_34
    :goto_4c
    if-eqz v13, :cond_36

    .line 1810
    .line 1811
    :cond_35
    :goto_4d
    invoke-virtual {v1, v2}, Lurx;->i(Lurp;)V

    .line 1812
    .line 1813
    .line 1814
    goto :goto_50

    .line 1815
    :cond_36
    if-eqz v12, :cond_38

    .line 1816
    .line 1817
    :cond_37
    :goto_4e
    invoke-virtual {v1, v2}, Lurx;->f(Lurp;)V

    .line 1818
    .line 1819
    .line 1820
    goto :goto_50

    .line 1821
    :cond_38
    move-object v2, v5

    .line 1822
    move-object v5, v7

    .line 1823
    :goto_4f
    invoke-virtual/range {v1 .. v6}, Lurx;->m(Ljava/io/File;Ljava/lang/String;Lurm;Lurl;Ljava/io/File;)V

    .line 1824
    .line 1825
    .line 1826
    :goto_50
    return-void

    .line 1827
    :catchall_1e
    move-exception v0

    .line 1828
    move-object v11, v5

    .line 1829
    move-object v5, v7

    .line 1830
    :goto_51
    move-object v7, v0

    .line 1831
    :goto_52
    invoke-static/range {v19 .. v19}, Lurx;->j(Ljava/net/HttpURLConnection;)V

    .line 1832
    .line 1833
    .line 1834
    iget v0, v2, Lurp;->k:I

    .line 1835
    .line 1836
    if-eq v0, v8, :cond_39

    .line 1837
    .line 1838
    invoke-virtual {v1}, Lurx;->e()V

    .line 1839
    .line 1840
    .line 1841
    :cond_39
    :try_start_43
    invoke-interface {v9}, Lusa;->a()J

    .line 1842
    .line 1843
    .line 1844
    move-result-wide v8

    .line 1845
    cmp-long v0, v8, v16

    .line 1846
    .line 1847
    if-lez v0, :cond_3a

    .line 1848
    .line 1849
    iput v10, v2, Lurp;->i:I
    :try_end_43
    .catch Ljava/io/IOException; {:try_start_43 .. :try_end_43} :catch_4d

    .line 1850
    .line 1851
    goto :goto_53

    .line 1852
    :catch_4d
    move-exception v0

    .line 1853
    sget-object v8, Lurx;->a:Ljava/lang/String;

    .line 1854
    .line 1855
    const-string v9, "Maybe reset connectionAttempts failed, see exception: "

    .line 1856
    .line 1857
    invoke-static {v8, v9, v0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 1858
    .line 1859
    .line 1860
    :cond_3a
    :goto_53
    if-eqz v13, :cond_3b

    .line 1861
    .line 1862
    invoke-virtual {v1, v2}, Lurx;->i(Lurp;)V

    .line 1863
    .line 1864
    .line 1865
    goto :goto_54

    .line 1866
    :cond_3b
    move-object v2, v11

    .line 1867
    invoke-virtual/range {v1 .. v6}, Lurx;->m(Ljava/io/File;Ljava/lang/String;Lurm;Lurl;Ljava/io/File;)V

    .line 1868
    .line 1869
    .line 1870
    :goto_54
    throw v7

    .line 1871
    :goto_55
    :try_start_44
    monitor-exit v1
    :try_end_44
    .catchall {:try_start_44 .. :try_end_44} :catchall_1f

    .line 1872
    throw v0

    .line 1873
    :catchall_1f
    move-exception v0

    .line 1874
    goto :goto_55
.end method
