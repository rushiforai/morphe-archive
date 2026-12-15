.class public final synthetic Lsaw;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field public final synthetic a:Lsay;

.field public final synthetic b:Ltwi;


# direct methods
.method public synthetic constructor <init>(Lsay;Ltwi;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lsaw;->a:Lsay;

    .line 5
    .line 6
    iput-object p2, p0, Lsaw;->b:Ltwi;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final run()V
    .locals 20

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    invoke-static {}, Lsay;->d()Lzma;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-static {v0}, Lsay;->b(Lzma;)Lwze;

    .line 8
    .line 9
    .line 10
    move-result-object v2

    .line 11
    iget-object v0, v1, Lsaw;->b:Ltwi;

    .line 12
    .line 13
    iget-object v0, v0, Ltwi;->h:Laaxu;

    .line 14
    .line 15
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 16
    .line 17
    .line 18
    move-result-object v3

    .line 19
    :goto_0
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 20
    .line 21
    .line 22
    move-result v0

    .line 23
    if-eqz v0, :cond_12

    .line 24
    .line 25
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 26
    .line 27
    .line 28
    move-result-object v0

    .line 29
    check-cast v0, Ltwh;

    .line 30
    .line 31
    iget-object v4, v0, Ltwh;->d:Ljava/lang/String;

    .line 32
    .line 33
    const-string v5, "file:///data/data/"

    .line 34
    .line 35
    invoke-virtual {v4, v5}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 36
    .line 37
    .line 38
    move-result v4

    .line 39
    if-eqz v4, :cond_0

    .line 40
    .line 41
    invoke-virtual {v0}, Laaxe;->q()Laawz;

    .line 42
    .line 43
    .line 44
    move-result-object v4

    .line 45
    check-cast v4, Laaxb;

    .line 46
    .line 47
    iget-object v0, v0, Ltwh;->d:Ljava/lang/String;

    .line 48
    .line 49
    const-string v6, "android://"

    .line 50
    .line 51
    invoke-virtual {v0, v5, v6}, Ljava/lang/String;->replace(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Ljava/lang/String;

    .line 52
    .line 53
    .line 54
    move-result-object v0

    .line 55
    invoke-virtual {v4}, Laawz;->O()V

    .line 56
    .line 57
    .line 58
    iget-object v5, v4, Laaxb;->b:Laaxe;

    .line 59
    .line 60
    check-cast v5, Ltwh;

    .line 61
    .line 62
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 63
    .line 64
    .line 65
    iget v6, v5, Ltwh;->b:I

    .line 66
    .line 67
    or-int/lit8 v6, v6, 0x2

    .line 68
    .line 69
    iput v6, v5, Ltwh;->b:I

    .line 70
    .line 71
    iput-object v0, v5, Ltwh;->d:Ljava/lang/String;

    .line 72
    .line 73
    invoke-virtual {v4}, Laawz;->J()Laaxe;

    .line 74
    .line 75
    .line 76
    move-result-object v0

    .line 77
    check-cast v0, Ltwh;

    .line 78
    .line 79
    :cond_0
    iget-object v4, v0, Ltwh;->g:Laavs;

    .line 80
    .line 81
    if-nez v4, :cond_1

    .line 82
    .line 83
    sget-object v4, Laavs;->a:Laavs;

    .line 84
    .line 85
    :cond_1
    iget-object v4, v4, Laavs;->b:Ljava/lang/String;

    .line 86
    .line 87
    const-string v5, "type.googleapis.com/keyboard.nebulae.LocalComputationArtifacts"

    .line 88
    .line 89
    invoke-virtual {v4, v5}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 90
    .line 91
    .line 92
    move-result v4

    .line 93
    const-string v5, "handleDownloadedClientFile"

    .line 94
    .line 95
    const-string v6, "com/google/android/libraries/inputmethod/trainingcache/localcomputation/LocalComputationTaskManager"

    .line 96
    .line 97
    const-string v12, "LocalComputationTaskManager.java"

    .line 98
    .line 99
    if-nez v4, :cond_3

    .line 100
    .line 101
    sget-object v4, Lsay;->a:Lxhg;

    .line 102
    .line 103
    invoke-virtual {v4}, Lxgw;->c()Lxhu;

    .line 104
    .line 105
    .line 106
    move-result-object v4

    .line 107
    check-cast v4, Lxhd;

    .line 108
    .line 109
    const/16 v7, 0x11c

    .line 110
    .line 111
    invoke-interface {v4, v6, v5, v7, v12}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 112
    .line 113
    .line 114
    move-result-object v4

    .line 115
    check-cast v4, Lxhd;

    .line 116
    .line 117
    iget-object v0, v0, Ltwh;->g:Laavs;

    .line 118
    .line 119
    if-nez v0, :cond_2

    .line 120
    .line 121
    sget-object v0, Laavs;->a:Laavs;

    .line 122
    .line 123
    :cond_2
    const-string v5, "Unexpected custom metadata type url: %s"

    .line 124
    .line 125
    iget-object v0, v0, Laavs;->b:Ljava/lang/String;

    .line 126
    .line 127
    invoke-interface {v4, v5, v0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 128
    .line 129
    .line 130
    goto/16 :goto_a

    .line 131
    .line 132
    :cond_3
    :try_start_0
    iget-object v4, v0, Ltwh;->g:Laavs;

    .line 133
    .line 134
    if-nez v4, :cond_4

    .line 135
    .line 136
    sget-object v4, Laavs;->a:Laavs;

    .line 137
    .line 138
    :cond_4
    iget-object v4, v4, Laavs;->c:Laawg;

    .line 139
    .line 140
    invoke-static {}, Laawt;->a()Laawt;

    .line 141
    .line 142
    .line 143
    move-result-object v7

    .line 144
    sget-object v8, Lzly;->a:Lzly;

    .line 145
    .line 146
    invoke-static {v8, v4, v7}, Laaxe;->v(Laaxe;Laawg;Laawt;)Laaxe;

    .line 147
    .line 148
    .line 149
    move-result-object v4

    .line 150
    check-cast v4, Lzly;
    :try_end_0
    .catch Laaya; {:try_start_0 .. :try_end_0} :catch_1

    .line 151
    .line 152
    iget-object v7, v0, Ltwh;->c:Ljava/lang/String;

    .line 153
    .line 154
    invoke-virtual {v2, v7}, Lwze;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 155
    .line 156
    .line 157
    move-result-object v7

    .line 158
    check-cast v7, Lzlz;

    .line 159
    .line 160
    if-nez v7, :cond_5

    .line 161
    .line 162
    sget-object v4, Lsay;->a:Lxhg;

    .line 163
    .line 164
    invoke-virtual {v4}, Lxgw;->d()Lxhu;

    .line 165
    .line 166
    .line 167
    move-result-object v4

    .line 168
    check-cast v4, Lxhd;

    .line 169
    .line 170
    const/16 v7, 0x12c

    .line 171
    .line 172
    invoke-interface {v4, v6, v5, v7, v12}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 173
    .line 174
    .line 175
    move-result-object v4

    .line 176
    check-cast v4, Lxhd;

    .line 177
    .line 178
    iget-object v0, v0, Ltwh;->c:Ljava/lang/String;

    .line 179
    .line 180
    const-string v5, "Attached config %s removed in latest config list."

    .line 181
    .line 182
    invoke-interface {v4, v5, v0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 183
    .line 184
    .line 185
    goto/16 :goto_a

    .line 186
    .line 187
    :cond_5
    iget-object v4, v4, Lzly;->c:Ljava/lang/String;

    .line 188
    .line 189
    iget-object v8, v7, Lzlz;->f:Lzly;

    .line 190
    .line 191
    if-nez v8, :cond_6

    .line 192
    .line 193
    sget-object v8, Lzly;->a:Lzly;

    .line 194
    .line 195
    :cond_6
    iget-object v8, v8, Lzly;->c:Ljava/lang/String;

    .line 196
    .line 197
    invoke-virtual {v4, v8}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 198
    .line 199
    .line 200
    move-result v4

    .line 201
    if-nez v4, :cond_7

    .line 202
    .line 203
    sget-object v0, Lsay;->a:Lxhg;

    .line 204
    .line 205
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 206
    .line 207
    .line 208
    move-result-object v0

    .line 209
    check-cast v0, Lxhd;

    .line 210
    .line 211
    const/16 v4, 0x131

    .line 212
    .line 213
    invoke-interface {v0, v6, v5, v4, v12}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 214
    .line 215
    .line 216
    move-result-object v0

    .line 217
    check-cast v0, Lxhd;

    .line 218
    .line 219
    iget-object v4, v7, Lzlz;->c:Ljava/lang/String;

    .line 220
    .line 221
    const-string v5, "The checksum of client file mismatched with latest config %s."

    .line 222
    .line 223
    invoke-interface {v0, v5, v4}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 224
    .line 225
    .line 226
    goto/16 :goto_a

    .line 227
    .line 228
    :cond_7
    iget-object v4, v1, Lsaw;->a:Lsay;

    .line 229
    .line 230
    invoke-virtual {v4, v7}, Lsay;->k(Lzlz;)Z

    .line 231
    .line 232
    .line 233
    move-result v8

    .line 234
    if-nez v8, :cond_11

    .line 235
    .line 236
    iget-object v8, v4, Lsay;->f:Lqbo;

    .line 237
    .line 238
    invoke-virtual {v8, v0}, Lqbo;->k(Ltwh;)Ljava/io/File;

    .line 239
    .line 240
    .line 241
    move-result-object v8

    .line 242
    if-eqz v8, :cond_e

    .line 243
    .line 244
    iget-object v0, v4, Lsay;->e:Landroid/content/Context;

    .line 245
    .line 246
    iget-object v9, v7, Lzlz;->c:Ljava/lang/String;

    .line 247
    .line 248
    iget-object v10, v7, Lzlz;->f:Lzly;

    .line 249
    .line 250
    if-nez v10, :cond_8

    .line 251
    .line 252
    sget-object v10, Lzly;->a:Lzly;

    .line 253
    .line 254
    :cond_8
    const-string v11, "appfiles:/nebulae/lc"

    .line 255
    .line 256
    iget-object v10, v10, Lzly;->c:Ljava/lang/String;

    .line 257
    .line 258
    filled-new-array {v11, v9, v10}, [Ljava/lang/String;

    .line 259
    .line 260
    .line 261
    move-result-object v9

    .line 262
    invoke-static {v9}, Lxzf;->a([Ljava/lang/String;)Ljava/lang/String;

    .line 263
    .line 264
    .line 265
    move-result-object v9

    .line 266
    invoke-static {v9}, Landroid/net/Uri;->parse(Ljava/lang/String;)Landroid/net/Uri;

    .line 267
    .line 268
    .line 269
    move-result-object v9

    .line 270
    invoke-static {v0, v9}, Lnrp;->ah(Landroid/content/Context;Landroid/net/Uri;)Ljava/io/File;

    .line 271
    .line 272
    .line 273
    move-result-object v0

    .line 274
    const-string v9, "FileOperationUtils.java"

    .line 275
    .line 276
    const/4 v10, 0x0

    .line 277
    :try_start_1
    new-instance v11, Laebi;

    .line 278
    .line 279
    new-instance v13, Laekg;

    .line 280
    .line 281
    new-instance v14, Ljava/io/FileInputStream;

    .line 282
    .line 283
    invoke-direct {v14, v8}, Ljava/io/FileInputStream;-><init>(Ljava/io/File;)V

    .line 284
    .line 285
    .line 286
    invoke-direct {v13, v14}, Laekg;-><init>(Ljava/io/InputStream;)V

    .line 287
    .line 288
    .line 289
    invoke-direct {v11, v13}, Laebi;-><init>(Ljava/io/InputStream;)V
    :try_end_1
    .catch Ljava/io/IOException; {:try_start_1 .. :try_end_1} :catch_0

    .line 290
    .line 291
    .line 292
    :goto_1
    :try_start_2
    invoke-virtual {v11}, Laebi;->d()Laebh;

    .line 293
    .line 294
    .line 295
    move-result-object v8

    .line 296
    if-eqz v8, :cond_c

    .line 297
    .line 298
    invoke-virtual {v8}, Laebh;->d()Z

    .line 299
    .line 300
    .line 301
    move-result v13

    .line 302
    if-nez v13, :cond_b

    .line 303
    .line 304
    new-instance v13, Ljava/io/File;

    .line 305
    .line 306
    iget-object v8, v8, Laebh;->a:Ljava/lang/String;

    .line 307
    .line 308
    invoke-direct {v13, v0, v8}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 309
    .line 310
    .line 311
    invoke-virtual {v13}, Ljava/io/File;->getParentFile()Ljava/io/File;

    .line 312
    .line 313
    .line 314
    move-result-object v8

    .line 315
    if-eqz v8, :cond_9

    .line 316
    .line 317
    invoke-virtual {v8}, Ljava/io/File;->exists()Z

    .line 318
    .line 319
    .line 320
    move-result v14

    .line 321
    if-nez v14, :cond_9

    .line 322
    .line 323
    invoke-virtual {v8}, Ljava/io/File;->mkdirs()Z

    .line 324
    .line 325
    .line 326
    move-result v14

    .line 327
    if-nez v14, :cond_9

    .line 328
    .line 329
    sget-object v0, Lskp;->a:Lxhg;

    .line 330
    .line 331
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 332
    .line 333
    .line 334
    move-result-object v0

    .line 335
    check-cast v0, Lxhd;

    .line 336
    .line 337
    const-string v13, "com/google/android/libraries/inputmethod/utils/FileOperationUtils"

    .line 338
    .line 339
    const-string v14, "unTarXz"

    .line 340
    .line 341
    const/16 v15, 0x67

    .line 342
    .line 343
    invoke-interface {v0, v13, v14, v15, v9}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 344
    .line 345
    .line 346
    move-result-object v0

    .line 347
    check-cast v0, Lxhd;

    .line 348
    .line 349
    const-string v13, "Failed to create directory %s"

    .line 350
    .line 351
    invoke-virtual {v8}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    .line 352
    .line 353
    .line 354
    move-result-object v8

    .line 355
    invoke-interface {v0, v13, v8}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 356
    .line 357
    .line 358
    goto :goto_5

    .line 359
    :cond_9
    new-instance v8, Ljava/io/FileOutputStream;

    .line 360
    .line 361
    invoke-direct {v8, v13}, Ljava/io/FileOutputStream;-><init>(Ljava/io/File;)V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_2

    .line 362
    .line 363
    .line 364
    :try_start_3
    sget-object v13, Laebt;->a:[B

    .line 365
    .line 366
    const/16 v13, 0x2000

    .line 367
    .line 368
    new-array v13, v13, [B

    .line 369
    .line 370
    const-string v14, "inputStream"

    .line 371
    .line 372
    invoke-static {v11, v14}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/Object;

    .line 373
    .line 374
    .line 375
    const-string v14, "outputStream"

    .line 376
    .line 377
    invoke-static {v8, v14}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/Object;

    .line 378
    .line 379
    .line 380
    :goto_2
    invoke-virtual {v11, v13}, Ljava/io/InputStream;->read([B)I

    .line 381
    .line 382
    .line 383
    move-result v14

    .line 384
    const/4 v15, -0x1

    .line 385
    if-eq v14, v15, :cond_a

    .line 386
    .line 387
    invoke-virtual {v8, v13, v10, v14}, Ljava/io/OutputStream;->write([BII)V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 388
    .line 389
    .line 390
    goto :goto_2

    .line 391
    :cond_a
    :try_start_4
    invoke-virtual {v8}, Ljava/io/OutputStream;->close()V
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_2

    .line 392
    .line 393
    .line 394
    goto :goto_4

    .line 395
    :catchall_0
    move-exception v0

    .line 396
    move-object v13, v0

    .line 397
    :try_start_5
    invoke-virtual {v8}, Ljava/io/OutputStream;->close()V
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_1

    .line 398
    .line 399
    .line 400
    goto :goto_3

    .line 401
    :catchall_1
    move-exception v0

    .line 402
    :try_start_6
    invoke-virtual {v13, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 403
    .line 404
    .line 405
    :goto_3
    throw v13
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_2

    .line 406
    :cond_b
    :goto_4
    goto :goto_1

    .line 407
    :cond_c
    :goto_5
    :try_start_7
    invoke-virtual {v11}, Laebi;->close()V
    :try_end_7
    .catch Ljava/io/IOException; {:try_start_7 .. :try_end_7} :catch_0

    .line 408
    .line 409
    .line 410
    goto :goto_7

    .line 411
    :catchall_2
    move-exception v0

    .line 412
    move-object v8, v0

    .line 413
    :try_start_8
    invoke-virtual {v11}, Laebi;->close()V
    :try_end_8
    .catchall {:try_start_8 .. :try_end_8} :catchall_3

    .line 414
    .line 415
    .line 416
    goto :goto_6

    .line 417
    :catchall_3
    move-exception v0

    .line 418
    :try_start_9
    invoke-virtual {v8, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 419
    .line 420
    .line 421
    :goto_6
    throw v8
    :try_end_9
    .catch Ljava/io/IOException; {:try_start_9 .. :try_end_9} :catch_0

    .line 422
    :catch_0
    move-exception v0

    .line 423
    move-object/from16 v19, v0

    .line 424
    .line 425
    sget-object v0, Lskp;->a:Lxhg;

    .line 426
    .line 427
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 428
    .line 429
    .line 430
    move-result-object v13

    .line 431
    const-string v16, "unTarXz"

    .line 432
    .line 433
    const/16 v17, 0x71

    .line 434
    .line 435
    const-string v14, "Failed to decompress tar xz file."

    .line 436
    .line 437
    const-string v15, "com/google/android/libraries/inputmethod/utils/FileOperationUtils"

    .line 438
    .line 439
    move-object/from16 v18, v9

    .line 440
    .line 441
    invoke-static/range {v13 .. v19}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 442
    .line 443
    .line 444
    :goto_7
    iget-object v0, v4, Lsay;->e:Landroid/content/Context;

    .line 445
    .line 446
    iget-object v8, v7, Lzlz;->c:Ljava/lang/String;

    .line 447
    .line 448
    iget-object v9, v7, Lzlz;->f:Lzly;

    .line 449
    .line 450
    if-nez v9, :cond_d

    .line 451
    .line 452
    sget-object v9, Lzly;->a:Lzly;

    .line 453
    .line 454
    :cond_d
    iget-object v9, v9, Lzly;->c:Ljava/lang/String;

    .line 455
    .line 456
    invoke-static {v8, v9}, Lnrp;->ac(Ljava/lang/String;Ljava/lang/String;)Landroid/net/Uri;

    .line 457
    .line 458
    .line 459
    move-result-object v8

    .line 460
    invoke-static {v0, v8}, Lnrp;->ah(Landroid/content/Context;Landroid/net/Uri;)Ljava/io/File;

    .line 461
    .line 462
    .line 463
    move-result-object v0

    .line 464
    invoke-virtual {v0}, Ljava/io/File;->mkdirs()Z

    .line 465
    .line 466
    .line 467
    iget-object v0, v4, Lsay;->i:Lqhw;

    .line 468
    .line 469
    sget-object v8, Lsbl;->A:Lsbl;

    .line 470
    .line 471
    iget-object v9, v7, Lzlz;->c:Ljava/lang/String;

    .line 472
    .line 473
    const/4 v11, 0x1

    .line 474
    new-array v11, v11, [Ljava/lang/Object;

    .line 475
    .line 476
    aput-object v9, v11, v10

    .line 477
    .line 478
    invoke-interface {v0, v8, v11}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 479
    .line 480
    .line 481
    goto :goto_8

    .line 482
    :cond_e
    sget-object v8, Lsay;->a:Lxhg;

    .line 483
    .line 484
    invoke-virtual {v8}, Lxgw;->c()Lxhu;

    .line 485
    .line 486
    .line 487
    move-result-object v8

    .line 488
    check-cast v8, Lxhd;

    .line 489
    .line 490
    const/16 v9, 0x142

    .line 491
    .line 492
    invoke-interface {v8, v6, v5, v9, v12}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 493
    .line 494
    .line 495
    move-result-object v8

    .line 496
    check-cast v8, Lxhd;

    .line 497
    .line 498
    iget-object v0, v0, Ltwh;->c:Ljava/lang/String;

    .line 499
    .line 500
    const-string v9, "Client file with id %s not found."

    .line 501
    .line 502
    invoke-interface {v8, v9, v0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 503
    .line 504
    .line 505
    :goto_8
    invoke-virtual {v4, v7}, Lsay;->k(Lzlz;)Z

    .line 506
    .line 507
    .line 508
    move-result v0

    .line 509
    if-eqz v0, :cond_f

    .line 510
    .line 511
    invoke-virtual {v4, v7}, Lsay;->h(Lzlz;)V

    .line 512
    .line 513
    .line 514
    invoke-virtual {v4, v7}, Lsay;->j(Lzlz;)V

    .line 515
    .line 516
    .line 517
    invoke-virtual {v4, v7}, Lsay;->g(Lzlz;)V

    .line 518
    .line 519
    .line 520
    goto :goto_9

    .line 521
    :cond_f
    sget-object v0, Lsay;->a:Lxhg;

    .line 522
    .line 523
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 524
    .line 525
    .line 526
    move-result-object v0

    .line 527
    check-cast v0, Lxhd;

    .line 528
    .line 529
    const/16 v4, 0x14a

    .line 530
    .line 531
    invoke-interface {v0, v6, v5, v4, v12}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 532
    .line 533
    .line 534
    move-result-object v0

    .line 535
    check-cast v0, Lxhd;

    .line 536
    .line 537
    iget-object v4, v7, Lzlz;->c:Ljava/lang/String;

    .line 538
    .line 539
    const-string v5, "Local computation artifacts for %s still missing after initialization."

    .line 540
    .line 541
    invoke-interface {v0, v5, v4}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 542
    .line 543
    .line 544
    :goto_9
    iget-object v0, v7, Lzlz;->f:Lzly;

    .line 545
    .line 546
    if-nez v0, :cond_10

    .line 547
    .line 548
    sget-object v0, Lzly;->a:Lzly;

    .line 549
    .line 550
    :cond_10
    iget-object v0, v0, Lzly;->c:Ljava/lang/String;

    .line 551
    .line 552
    goto :goto_a

    .line 553
    :catch_1
    move-exception v0

    .line 554
    move-object v13, v0

    .line 555
    sget-object v0, Lsay;->a:Lxhg;

    .line 556
    .line 557
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 558
    .line 559
    .line 560
    move-result-object v7

    .line 561
    const-string v10, "handleDownloadedClientFile"

    .line 562
    .line 563
    const/16 v11, 0x127

    .line 564
    .line 565
    const-string v8, "Failed to parse custom metadata to config."

    .line 566
    .line 567
    const-string v9, "com/google/android/libraries/inputmethod/trainingcache/localcomputation/LocalComputationTaskManager"

    .line 568
    .line 569
    invoke-static/range {v7 .. v13}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 570
    .line 571
    .line 572
    :cond_11
    :goto_a
    goto/16 :goto_0

    .line 573
    .line 574
    :cond_12
    return-void
.end method
