.class public final synthetic Lkjj;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lwqz;


# instance fields
.field public final synthetic a:Lkjk;

.field public final synthetic b:Lskw;


# direct methods
.method public synthetic constructor <init>(Lkjk;Lskw;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lkjj;->a:Lkjk;

    .line 5
    .line 6
    iput-object p2, p0, Lkjj;->b:Lskw;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final apply(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 18

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget-object v1, v0, Lkjj;->b:Lskw;

    .line 4
    .line 5
    iget-object v0, v0, Lkjj;->a:Lkjk;

    .line 6
    .line 7
    move-object/from16 v2, p1

    .line 8
    .line 9
    check-cast v2, Lfyv;

    .line 10
    .line 11
    const/4 v3, 0x0

    .line 12
    if-eqz v2, :cond_f

    .line 13
    .line 14
    invoke-virtual {v2}, Lfyv;->i()Z

    .line 15
    .line 16
    .line 17
    move-result v4

    .line 18
    if-nez v4, :cond_e

    .line 19
    .line 20
    invoke-virtual {v2}, Lfyv;->g()Ljava/util/Collection;

    .line 21
    .line 22
    .line 23
    move-result-object v4

    .line 24
    invoke-static {v1, v4}, Lkjl;->b(Lskw;Ljava/util/Collection;)Lulo;

    .line 25
    .line 26
    .line 27
    move-result-object v1

    .line 28
    if-nez v1, :cond_0

    .line 29
    .line 30
    invoke-virtual {v2}, Lfyv;->close()V

    .line 31
    .line 32
    .line 33
    return-object v3

    .line 34
    :cond_0
    invoke-virtual {v1}, Lulo;->n()Lukc;

    .line 35
    .line 36
    .line 37
    move-result-object v4

    .line 38
    const-string v5, "locale"

    .line 39
    .line 40
    invoke-virtual {v4, v5, v3}, Lukc;->b(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 41
    .line 42
    .line 43
    move-result-object v4

    .line 44
    invoke-static {v4}, Lkjl;->a(Ljava/lang/String;)Lskw;

    .line 45
    .line 46
    .line 47
    move-result-object v4

    .line 48
    const-string v5, "SanityCheckEvalSuperpacksManager.java"

    .line 49
    .line 50
    const/16 v6, 0x88

    .line 51
    .line 52
    if-nez v4, :cond_1

    .line 53
    .line 54
    sget-object v0, Lkjk;->a:Lxhg;

    .line 55
    .line 56
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 57
    .line 58
    .line 59
    move-result-object v0

    .line 60
    check-cast v0, Lxhd;

    .line 61
    .line 62
    const-string v1, "com/google/android/apps/inputmethod/libs/trainingcache/replaycache/sanitycheckeval/superpacks/SanityCheckEvalSuperpacksManager"

    .line 63
    .line 64
    const-string v4, "getSanityCheckEvalConfigOrSync"

    .line 65
    .line 66
    invoke-interface {v0, v1, v4, v6, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 67
    .line 68
    .line 69
    move-result-object v0

    .line 70
    check-cast v0, Lxhd;

    .line 71
    .line 72
    const-string v1, "getSanityCheckEvalConfigOrSync() : locale = null"

    .line 73
    .line 74
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 75
    .line 76
    .line 77
    invoke-virtual {v2}, Lfyv;->close()V

    .line 78
    .line 79
    .line 80
    return-object v3

    .line 81
    :cond_1
    invoke-virtual {v1}, Lulo;->i()Ljava/lang/String;

    .line 82
    .line 83
    .line 84
    move-result-object v7

    .line 85
    invoke-virtual {v2, v7}, Lfyv;->f(Ljava/lang/String;)Ljava/io/File;

    .line 86
    .line 87
    .line 88
    move-result-object v7

    .line 89
    if-eqz v7, :cond_d

    .line 90
    .line 91
    invoke-virtual {v7}, Ljava/io/File;->exists()Z

    .line 92
    .line 93
    .line 94
    move-result v8

    .line 95
    if-eqz v8, :cond_d

    .line 96
    .line 97
    iget-object v8, v0, Lkjk;->b:Landroid/content/Context;

    .line 98
    .line 99
    new-instance v9, Ljava/io/File;

    .line 100
    .line 101
    invoke-virtual {v8}, Landroid/content/Context;->getFilesDir()Ljava/io/File;

    .line 102
    .line 103
    .line 104
    move-result-object v8

    .line 105
    const-string v10, "tiresias"

    .line 106
    .line 107
    invoke-direct {v9, v8, v10}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 108
    .line 109
    .line 110
    const-string v8, "resources.zip"

    .line 111
    .line 112
    new-instance v10, Ljava/io/File;

    .line 113
    .line 114
    invoke-direct {v10, v7, v8}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 115
    .line 116
    .line 117
    new-instance v8, Ljava/io/File;

    .line 118
    .line 119
    invoke-virtual {v1}, Lulo;->i()Ljava/lang/String;

    .line 120
    .line 121
    .line 122
    move-result-object v11

    .line 123
    invoke-direct {v8, v9, v11}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 124
    .line 125
    .line 126
    invoke-virtual {v10}, Ljava/io/File;->exists()Z

    .line 127
    .line 128
    .line 129
    move-result v9

    .line 130
    if-eqz v9, :cond_9

    .line 131
    .line 132
    iget-object v0, v0, Lkjk;->g:Lskp;

    .line 133
    .line 134
    invoke-virtual {v0, v8}, Lskp;->g(Ljava/io/File;)Z

    .line 135
    .line 136
    .line 137
    invoke-virtual {v10}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    .line 138
    .line 139
    .line 140
    invoke-virtual {v8}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    .line 141
    .line 142
    .line 143
    invoke-virtual {v10}, Ljava/io/File;->exists()Z

    .line 144
    .line 145
    .line 146
    move-result v0

    .line 147
    const-string v9, "FileOperationUtils.java"

    .line 148
    .line 149
    if-eqz v0, :cond_8

    .line 150
    .line 151
    :try_start_0
    new-instance v12, Ljava/io/FileInputStream;

    .line 152
    .line 153
    invoke-direct {v12, v10}, Ljava/io/FileInputStream;-><init>(Ljava/io/File;)V
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_8
    .catchall {:try_start_0 .. :try_end_0} :catchall_7

    .line 154
    .line 155
    .line 156
    :try_start_1
    const-string v13, "FileOperationUtils.java"
    :try_end_1
    .catch Ljava/io/IOException; {:try_start_1 .. :try_end_1} :catch_7
    .catchall {:try_start_1 .. :try_end_1} :catchall_8

    .line 157
    .line 158
    :try_start_2
    invoke-virtual {v8}, Ljava/io/File;->exists()Z

    .line 159
    .line 160
    .line 161
    move-result v0
    :try_end_2
    .catch Ljava/lang/Exception; {:try_start_2 .. :try_end_2} :catch_5
    .catchall {:try_start_2 .. :try_end_2} :catchall_5

    .line 162
    if-nez v0, :cond_2

    .line 163
    .line 164
    :try_start_3
    invoke-virtual {v8}, Ljava/io/File;->mkdirs()Z

    .line 165
    .line 166
    .line 167
    move-result v0

    .line 168
    if-nez v0, :cond_2

    .line 169
    .line 170
    sget-object v0, Lskp;->a:Lxhg;

    .line 171
    .line 172
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 173
    .line 174
    .line 175
    move-result-object v0

    .line 176
    check-cast v0, Lxhd;

    .line 177
    .line 178
    const-string v14, "com/google/android/libraries/inputmethod/utils/FileOperationUtils"

    .line 179
    .line 180
    const-string v15, "unzip"
    :try_end_3
    .catch Ljava/lang/Exception; {:try_start_3 .. :try_end_3} :catch_1
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 181
    .line 182
    move-object/from16 p0, v3

    .line 183
    .line 184
    const/16 v3, 0x9e

    .line 185
    .line 186
    :try_start_4
    invoke-interface {v0, v14, v15, v3, v13}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 187
    .line 188
    .line 189
    move-result-object v0

    .line 190
    check-cast v0, Lxhd;

    .line 191
    .line 192
    const-string v3, "Cannot create target dir %s"

    .line 193
    .line 194
    invoke-interface {v0, v3, v8}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V
    :try_end_4
    .catch Ljava/lang/Exception; {:try_start_4 .. :try_end_4} :catch_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_4

    .line 195
    .line 196
    .line 197
    :try_start_5
    invoke-static/range {p0 .. p0}, Lnia;->a(Ljava/lang/AutoCloseable;)V
    :try_end_5
    .catch Ljava/io/IOException; {:try_start_5 .. :try_end_5} :catch_0
    .catchall {:try_start_5 .. :try_end_5} :catchall_8

    .line 198
    .line 199
    .line 200
    move-object/from16 v17, v1

    .line 201
    .line 202
    goto/16 :goto_a

    .line 203
    .line 204
    :catch_0
    move-exception v0

    .line 205
    move-object/from16 v17, v1

    .line 206
    .line 207
    goto/16 :goto_9

    .line 208
    .line 209
    :catchall_0
    move-exception v0

    .line 210
    move-object/from16 p0, v3

    .line 211
    .line 212
    goto/16 :goto_2

    .line 213
    .line 214
    :catch_1
    move-exception v0

    .line 215
    move-object/from16 p0, v3

    .line 216
    .line 217
    goto/16 :goto_3

    .line 218
    .line 219
    :cond_2
    move-object/from16 p0, v3

    .line 220
    .line 221
    :try_start_6
    new-instance v3, Ljava/util/zip/ZipInputStream;

    .line 222
    .line 223
    invoke-direct {v3, v12}, Ljava/util/zip/ZipInputStream;-><init>(Ljava/io/InputStream;)V
    :try_end_6
    .catch Ljava/lang/Exception; {:try_start_6 .. :try_end_6} :catch_4
    .catchall {:try_start_6 .. :try_end_6} :catchall_4

    .line 224
    .line 225
    .line 226
    const/16 v0, 0x400

    .line 227
    .line 228
    :try_start_7
    new-array v0, v0, [B

    .line 229
    .line 230
    :goto_0
    invoke-virtual {v3}, Ljava/util/zip/ZipInputStream;->getNextEntry()Ljava/util/zip/ZipEntry;

    .line 231
    .line 232
    .line 233
    move-result-object v14

    .line 234
    if-eqz v14, :cond_7

    .line 235
    .line 236
    invoke-virtual {v14}, Ljava/util/zip/ZipEntry;->getName()Ljava/lang/String;

    .line 237
    .line 238
    .line 239
    move-result-object v15

    .line 240
    new-instance v6, Ljava/io/File;

    .line 241
    .line 242
    invoke-direct {v6, v8, v15}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 243
    .line 244
    .line 245
    invoke-virtual {v6}, Ljava/io/File;->getCanonicalPath()Ljava/lang/String;

    .line 246
    .line 247
    .line 248
    move-result-object v11
    :try_end_7
    .catch Ljava/lang/Exception; {:try_start_7 .. :try_end_7} :catch_3
    .catchall {:try_start_7 .. :try_end_7} :catchall_3

    .line 249
    move-object/from16 v17, v1

    .line 250
    .line 251
    :try_start_8
    invoke-virtual {v8}, Ljava/io/File;->getCanonicalPath()Ljava/lang/String;

    .line 252
    .line 253
    .line 254
    move-result-object v1

    .line 255
    invoke-virtual {v11, v1}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 256
    .line 257
    .line 258
    move-result v1

    .line 259
    if-eqz v1, :cond_6

    .line 260
    .line 261
    invoke-virtual {v14}, Ljava/util/zip/ZipEntry;->isDirectory()Z

    .line 262
    .line 263
    .line 264
    move-result v1

    .line 265
    if-eqz v1, :cond_3

    .line 266
    .line 267
    invoke-virtual {v6}, Ljava/io/File;->exists()Z

    .line 268
    .line 269
    .line 270
    move-result v1

    .line 271
    if-nez v1, :cond_5

    .line 272
    .line 273
    invoke-virtual {v6}, Ljava/io/File;->mkdirs()Z

    .line 274
    .line 275
    .line 276
    move-result v1

    .line 277
    if-nez v1, :cond_5

    .line 278
    .line 279
    sget-object v0, Lskp;->a:Lxhg;

    .line 280
    .line 281
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 282
    .line 283
    .line 284
    move-result-object v0

    .line 285
    check-cast v0, Lxhd;

    .line 286
    .line 287
    const-string v1, "com/google/android/libraries/inputmethod/utils/FileOperationUtils"

    .line 288
    .line 289
    const-string v8, "unzip"

    .line 290
    .line 291
    const/16 v11, 0xa8

    .line 292
    .line 293
    invoke-interface {v0, v1, v8, v11, v13}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 294
    .line 295
    .line 296
    move-result-object v0

    .line 297
    check-cast v0, Lxhd;

    .line 298
    .line 299
    const-string v1, "Cannot create Zip directory %s"

    .line 300
    .line 301
    invoke-interface {v0, v1, v6}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 302
    .line 303
    .line 304
    goto/16 :goto_7

    .line 305
    .line 306
    :cond_3
    new-instance v1, Lxnu;

    .line 307
    .line 308
    invoke-direct {v1}, Lxnu;-><init>()V
    :try_end_8
    .catch Ljava/lang/Exception; {:try_start_8 .. :try_end_8} :catch_2
    .catchall {:try_start_8 .. :try_end_8} :catchall_6

    .line 309
    .line 310
    .line 311
    :try_start_9
    new-instance v11, Ljava/io/FileOutputStream;

    .line 312
    .line 313
    invoke-direct {v11, v6}, Ljava/io/FileOutputStream;-><init>(Ljava/io/File;)V

    .line 314
    .line 315
    .line 316
    invoke-virtual {v1, v11}, Lxnu;->c(Ljava/io/Closeable;)V

    .line 317
    .line 318
    .line 319
    :goto_1
    invoke-virtual {v3, v0}, Ljava/util/zip/ZipInputStream;->read([B)I

    .line 320
    .line 321
    .line 322
    move-result v6

    .line 323
    const/4 v14, -0x1

    .line 324
    if-eq v6, v14, :cond_4

    .line 325
    .line 326
    const/4 v14, 0x0

    .line 327
    invoke-virtual {v11, v0, v14, v6}, Ljava/io/FileOutputStream;->write([BII)V

    .line 328
    .line 329
    .line 330
    goto :goto_1

    .line 331
    :cond_4
    invoke-virtual {v3}, Ljava/util/zip/ZipInputStream;->closeEntry()V
    :try_end_9
    .catchall {:try_start_9 .. :try_end_9} :catchall_1

    .line 332
    .line 333
    .line 334
    :try_start_a
    invoke-virtual {v1}, Lxnu;->close()V
    :try_end_a
    .catch Ljava/lang/Exception; {:try_start_a .. :try_end_a} :catch_2
    .catchall {:try_start_a .. :try_end_a} :catchall_6

    .line 335
    .line 336
    .line 337
    :cond_5
    move-object/from16 v1, v17

    .line 338
    .line 339
    goto :goto_0

    .line 340
    :catchall_1
    move-exception v0

    .line 341
    :try_start_b
    invoke-virtual {v1, v0}, Lxnu;->a(Ljava/lang/Throwable;)Ljava/lang/RuntimeException;

    .line 342
    .line 343
    .line 344
    move-result-object v0

    .line 345
    throw v0
    :try_end_b
    .catchall {:try_start_b .. :try_end_b} :catchall_2

    .line 346
    :catchall_2
    move-exception v0

    .line 347
    :try_start_c
    invoke-virtual {v1}, Lxnu;->close()V

    .line 348
    .line 349
    .line 350
    throw v0

    .line 351
    :cond_6
    new-instance v0, Ljava/util/zip/ZipException;

    .line 352
    .line 353
    const-string v1, "Illegal name: "

    .line 354
    .line 355
    invoke-static {v15}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 356
    .line 357
    .line 358
    move-result-object v6

    .line 359
    invoke-virtual {v1, v6}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 360
    .line 361
    .line 362
    move-result-object v1

    .line 363
    invoke-direct {v0, v1}, Ljava/util/zip/ZipException;-><init>(Ljava/lang/String;)V

    .line 364
    .line 365
    .line 366
    throw v0
    :try_end_c
    .catch Ljava/lang/Exception; {:try_start_c .. :try_end_c} :catch_2
    .catchall {:try_start_c .. :try_end_c} :catchall_6

    .line 367
    :catch_2
    move-exception v0

    .line 368
    goto :goto_6

    .line 369
    :cond_7
    move-object/from16 v17, v1

    .line 370
    .line 371
    :try_start_d
    invoke-static {v3}, Lnia;->a(Ljava/lang/AutoCloseable;)V
    :try_end_d
    .catch Ljava/io/IOException; {:try_start_d .. :try_end_d} :catch_6
    .catchall {:try_start_d .. :try_end_d} :catchall_8

    .line 372
    .line 373
    .line 374
    goto/16 :goto_a

    .line 375
    .line 376
    :catchall_3
    move-exception v0

    .line 377
    move-object/from16 v17, v1

    .line 378
    .line 379
    goto :goto_8

    .line 380
    :catch_3
    move-exception v0

    .line 381
    move-object/from16 v17, v1

    .line 382
    .line 383
    goto :goto_6

    .line 384
    :catchall_4
    move-exception v0

    .line 385
    :goto_2
    move-object/from16 v17, v1

    .line 386
    .line 387
    goto :goto_4

    .line 388
    :catch_4
    move-exception v0

    .line 389
    :goto_3
    move-object/from16 v17, v1

    .line 390
    .line 391
    goto :goto_5

    .line 392
    :catchall_5
    move-exception v0

    .line 393
    move-object/from16 v17, v1

    .line 394
    .line 395
    move-object/from16 p0, v3

    .line 396
    .line 397
    :goto_4
    move-object/from16 v3, p0

    .line 398
    .line 399
    goto :goto_8

    .line 400
    :catch_5
    move-exception v0

    .line 401
    move-object/from16 v17, v1

    .line 402
    .line 403
    move-object/from16 p0, v3

    .line 404
    .line 405
    :goto_5
    move-object/from16 v3, p0

    .line 406
    .line 407
    :goto_6
    :try_start_e
    sget-object v1, Lskp;->a:Lxhg;

    .line 408
    .line 409
    invoke-virtual {v1}, Lxgw;->c()Lxhu;

    .line 410
    .line 411
    .line 412
    move-result-object v1

    .line 413
    check-cast v1, Lxhd;

    .line 414
    .line 415
    invoke-interface {v1, v0}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 416
    .line 417
    .line 418
    move-result-object v0

    .line 419
    check-cast v0, Lxhd;

    .line 420
    .line 421
    const-string v1, "com/google/android/libraries/inputmethod/utils/FileOperationUtils"

    .line 422
    .line 423
    const-string v6, "unzip"

    .line 424
    .line 425
    const/16 v8, 0xbe

    .line 426
    .line 427
    invoke-interface {v0, v1, v6, v8, v13}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 428
    .line 429
    .line 430
    move-result-object v0

    .line 431
    check-cast v0, Lxhd;

    .line 432
    .line 433
    const-string v1, "Failed to unzip the file."

    .line 434
    .line 435
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V
    :try_end_e
    .catchall {:try_start_e .. :try_end_e} :catchall_6

    .line 436
    .line 437
    .line 438
    :goto_7
    :try_start_f
    invoke-static {v3}, Lnia;->a(Ljava/lang/AutoCloseable;)V

    .line 439
    .line 440
    .line 441
    goto :goto_a

    .line 442
    :catchall_6
    move-exception v0

    .line 443
    :goto_8
    invoke-static {v3}, Lnia;->a(Ljava/lang/AutoCloseable;)V

    .line 444
    .line 445
    .line 446
    throw v0
    :try_end_f
    .catch Ljava/io/IOException; {:try_start_f .. :try_end_f} :catch_6
    .catchall {:try_start_f .. :try_end_f} :catchall_8

    .line 447
    :catch_6
    move-exception v0

    .line 448
    goto :goto_9

    .line 449
    :catch_7
    move-exception v0

    .line 450
    move-object/from16 v17, v1

    .line 451
    .line 452
    move-object/from16 p0, v3

    .line 453
    .line 454
    goto :goto_9

    .line 455
    :catchall_7
    move-exception v0

    .line 456
    move-object/from16 p0, v3

    .line 457
    .line 458
    move-object/from16 v3, p0

    .line 459
    .line 460
    goto :goto_b

    .line 461
    :catch_8
    move-exception v0

    .line 462
    move-object/from16 v17, v1

    .line 463
    .line 464
    move-object/from16 p0, v3

    .line 465
    .line 466
    move-object/from16 v12, p0

    .line 467
    .line 468
    :goto_9
    :try_start_10
    sget-object v1, Lskp;->a:Lxhg;

    .line 469
    .line 470
    invoke-virtual {v1}, Lxgw;->c()Lxhu;

    .line 471
    .line 472
    .line 473
    move-result-object v1

    .line 474
    check-cast v1, Lxhd;

    .line 475
    .line 476
    invoke-interface {v1, v0}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 477
    .line 478
    .line 479
    move-result-object v0

    .line 480
    check-cast v0, Lxhd;

    .line 481
    .line 482
    const-string v1, "com/google/android/libraries/inputmethod/utils/FileOperationUtils"

    .line 483
    .line 484
    const-string v3, "unzip"

    .line 485
    .line 486
    const/16 v6, 0x88

    .line 487
    .line 488
    invoke-interface {v0, v1, v3, v6, v9}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 489
    .line 490
    .line 491
    move-result-object v0

    .line 492
    check-cast v0, Lxhd;

    .line 493
    .line 494
    const-string v1, "Cannot unzip file %s"

    .line 495
    .line 496
    invoke-virtual {v10}, Ljava/io/File;->getName()Ljava/lang/String;

    .line 497
    .line 498
    .line 499
    move-result-object v3

    .line 500
    invoke-interface {v0, v1, v3}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V
    :try_end_10
    .catchall {:try_start_10 .. :try_end_10} :catchall_8

    .line 501
    .line 502
    .line 503
    :goto_a
    invoke-static {v12}, Lnia;->a(Ljava/lang/AutoCloseable;)V

    .line 504
    .line 505
    .line 506
    goto :goto_c

    .line 507
    :catchall_8
    move-exception v0

    .line 508
    move-object v3, v12

    .line 509
    :goto_b
    invoke-static {v3}, Lnia;->a(Ljava/lang/AutoCloseable;)V

    .line 510
    .line 511
    .line 512
    throw v0

    .line 513
    :cond_8
    move-object/from16 v17, v1

    .line 514
    .line 515
    move-object/from16 p0, v3

    .line 516
    .line 517
    :goto_c
    invoke-virtual {v10}, Ljava/io/File;->delete()Z

    .line 518
    .line 519
    .line 520
    goto :goto_d

    .line 521
    :cond_9
    move-object/from16 v17, v1

    .line 522
    .line 523
    move-object/from16 p0, v3

    .line 524
    .line 525
    :goto_d
    invoke-virtual {v7}, Ljava/io/File;->listFiles()[Ljava/io/File;

    .line 526
    .line 527
    .line 528
    move-result-object v0

    .line 529
    if-eqz v0, :cond_c

    .line 530
    .line 531
    array-length v1, v0

    .line 532
    const/4 v3, 0x1

    .line 533
    if-ne v1, v3, :cond_a

    .line 534
    .line 535
    new-instance v3, Lkjh;

    .line 536
    .line 537
    invoke-virtual/range {v17 .. v17}, Lulo;->i()Ljava/lang/String;

    .line 538
    .line 539
    .line 540
    move-result-object v1

    .line 541
    const/16 v16, 0x0

    .line 542
    .line 543
    aget-object v0, v0, v16

    .line 544
    .line 545
    invoke-direct {v3, v1, v4, v0}, Lkjh;-><init>(Ljava/lang/String;Lskw;Ljava/io/File;)V

    .line 546
    .line 547
    .line 548
    goto :goto_e

    .line 549
    :cond_a
    if-nez v1, :cond_b

    .line 550
    .line 551
    sget-object v0, Lkjk;->a:Lxhg;

    .line 552
    .line 553
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 554
    .line 555
    .line 556
    move-result-object v0

    .line 557
    check-cast v0, Lxhd;

    .line 558
    .line 559
    const-string v1, "com/google/android/apps/inputmethod/libs/trainingcache/replaycache/sanitycheckeval/superpacks/SanityCheckEvalSuperpacksManager"

    .line 560
    .line 561
    const-string v2, "getSanityCheckEvalConfigOrSync"

    .line 562
    .line 563
    const/16 v3, 0x9c

    .line 564
    .line 565
    invoke-interface {v0, v1, v2, v3, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 566
    .line 567
    .line 568
    move-result-object v0

    .line 569
    check-cast v0, Lxhd;

    .line 570
    .line 571
    const-string v1, "getSanityCheckEvalConfigOrSync() : sanity check eval data zip file not downloaded."

    .line 572
    .line 573
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 574
    .line 575
    .line 576
    goto/16 :goto_10

    .line 577
    .line 578
    :cond_b
    sget-object v0, Lkjk;->a:Lxhg;

    .line 579
    .line 580
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 581
    .line 582
    .line 583
    move-result-object v0

    .line 584
    check-cast v0, Lxhd;

    .line 585
    .line 586
    const-string v1, "com/google/android/apps/inputmethod/libs/trainingcache/replaycache/sanitycheckeval/superpacks/SanityCheckEvalSuperpacksManager"

    .line 587
    .line 588
    const-string v2, "getSanityCheckEvalConfigOrSync"

    .line 589
    .line 590
    const/16 v3, 0xa0

    .line 591
    .line 592
    invoke-interface {v0, v1, v2, v3, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 593
    .line 594
    .line 595
    move-result-object v0

    .line 596
    check-cast v0, Lxhd;

    .line 597
    .line 598
    const-string v1, "getSanityCheckEvalConfigOrSync() : more than one sanitycheck eval data files downloaded."

    .line 599
    .line 600
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 601
    .line 602
    .line 603
    goto/16 :goto_10

    .line 604
    .line 605
    :cond_c
    move-object/from16 v3, p0

    .line 606
    .line 607
    :goto_e
    invoke-virtual {v2}, Lfyv;->close()V

    .line 608
    .line 609
    .line 610
    return-object v3

    .line 611
    :cond_d
    move-object/from16 p0, v3

    .line 612
    .line 613
    sget-object v0, Lkjk;->a:Lxhg;

    .line 614
    .line 615
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 616
    .line 617
    .line 618
    move-result-object v0

    .line 619
    check-cast v0, Lxhd;

    .line 620
    .line 621
    const-string v1, "com/google/android/apps/inputmethod/libs/trainingcache/replaycache/sanitycheckeval/superpacks/SanityCheckEvalSuperpacksManager"

    .line 622
    .line 623
    const-string v3, "getSanityCheckEvalConfigOrSync"

    .line 624
    .line 625
    const/16 v4, 0x8e

    .line 626
    .line 627
    invoke-interface {v0, v1, v3, v4, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 628
    .line 629
    .line 630
    move-result-object v0

    .line 631
    check-cast v0, Lxhd;

    .line 632
    .line 633
    const-string v1, "getSanityCheckEvalConfigOrSync() : pack manifest = null"

    .line 634
    .line 635
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 636
    .line 637
    .line 638
    invoke-virtual {v2}, Lfyv;->close()V

    .line 639
    .line 640
    .line 641
    goto/16 :goto_10

    .line 642
    .line 643
    :cond_e
    move-object/from16 p0, v3

    .line 644
    .line 645
    invoke-virtual {v2}, Lfyv;->close()V

    .line 646
    .line 647
    .line 648
    goto :goto_f

    .line 649
    :cond_f
    move-object/from16 p0, v3

    .line 650
    .line 651
    :goto_f
    iget-object v2, v0, Lkjk;->f:Ljava/util/concurrent/atomic/AtomicReference;

    .line 652
    .line 653
    monitor-enter v2

    .line 654
    :try_start_11
    invoke-virtual {v2}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 655
    .line 656
    .line 657
    move-result-object v3

    .line 658
    check-cast v3, Lycb;
    :try_end_11
    .catchall {:try_start_11 .. :try_end_11} :catchall_9

    .line 659
    .line 660
    const-string v4, "SanityCheckEvalSuperpacksManager.java"

    .line 661
    .line 662
    if-eqz v3, :cond_10

    .line 663
    .line 664
    :try_start_12
    invoke-interface {v3}, Lycb;->isDone()Z

    .line 665
    .line 666
    .line 667
    move-result v5

    .line 668
    if-nez v5, :cond_10

    .line 669
    .line 670
    invoke-interface {v3}, Lycb;->isCancelled()Z

    .line 671
    .line 672
    .line 673
    move-result v3

    .line 674
    if-nez v3, :cond_10

    .line 675
    .line 676
    sget-object v0, Lkjk;->a:Lxhg;

    .line 677
    .line 678
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 679
    .line 680
    .line 681
    move-result-object v0

    .line 682
    check-cast v0, Lxhd;

    .line 683
    .line 684
    const-string v1, "com/google/android/apps/inputmethod/libs/trainingcache/replaycache/sanitycheckeval/superpacks/SanityCheckEvalSuperpacksManager"

    .line 685
    .line 686
    const-string v3, "triggerSync"

    .line 687
    .line 688
    const/16 v5, 0xc7

    .line 689
    .line 690
    invoke-interface {v0, v1, v3, v5, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 691
    .line 692
    .line 693
    move-result-object v0

    .line 694
    check-cast v0, Lxhd;

    .line 695
    .line 696
    const-string v1, "triggerSync() : Still running... skip"

    .line 697
    .line 698
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 699
    .line 700
    .line 701
    monitor-exit v2

    .line 702
    goto/16 :goto_10

    .line 703
    .line 704
    :cond_10
    monitor-exit v2
    :try_end_12
    .catchall {:try_start_12 .. :try_end_12} :catchall_9

    .line 705
    iget-object v2, v0, Lkjk;->h:Ljava/lang/String;

    .line 706
    .line 707
    invoke-static {v2}, Lj$/util/Objects;->hashCode(Ljava/lang/Object;)I

    .line 708
    .line 709
    .line 710
    move-result v3

    .line 711
    const v5, 0x7fffffff

    .line 712
    .line 713
    .line 714
    and-int/2addr v3, v5

    .line 715
    iget-object v5, v0, Lkjk;->c:Lfza;

    .line 716
    .line 717
    const-string v6, "sanitycheckevaluation"

    .line 718
    .line 719
    invoke-static {v2}, Lukh;->k(Ljava/lang/String;)Lukh;

    .line 720
    .line 721
    .line 722
    move-result-object v2

    .line 723
    invoke-interface {v5, v6, v3, v2}, Lfza;->i(Ljava/lang/String;ILukh;)Lycb;

    .line 724
    .line 725
    .line 726
    move-result-object v2

    .line 727
    sget-object v3, Lukc;->a:Lukc;

    .line 728
    .line 729
    new-instance v3, Labyt;

    .line 730
    .line 731
    invoke-direct {v3}, Ljava/lang/Object;-><init>()V

    .line 732
    .line 733
    .line 734
    const-string v5, "sanity_check_eval_locale"

    .line 735
    .line 736
    invoke-virtual {v3, v5, v1}, Labyt;->h(Ljava/lang/String;Ljava/lang/Object;)V

    .line 737
    .line 738
    .line 739
    invoke-virtual {v3}, Labyt;->e()Lukc;

    .line 740
    .line 741
    .line 742
    move-result-object v1

    .line 743
    new-instance v3, Livy;

    .line 744
    .line 745
    const/16 v5, 0xf

    .line 746
    .line 747
    invoke-direct {v3, v0, v1, v5}, Livy;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 748
    .line 749
    .line 750
    iget-object v1, v0, Lkjk;->d:Ljava/util/concurrent/Executor;

    .line 751
    .line 752
    invoke-static {v2, v3, v1}, Lyab;->g(Lycb;Lyah;Ljava/util/concurrent/Executor;)Lycb;

    .line 753
    .line 754
    .line 755
    move-result-object v2

    .line 756
    iget-object v3, v0, Lkjk;->f:Ljava/util/concurrent/atomic/AtomicReference;

    .line 757
    .line 758
    invoke-virtual {v3, v2}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 759
    .line 760
    .line 761
    invoke-interface {v2}, Lycb;->isDone()Z

    .line 762
    .line 763
    .line 764
    move-result v3

    .line 765
    if-nez v3, :cond_11

    .line 766
    .line 767
    invoke-interface {v2}, Lycb;->isCancelled()Z

    .line 768
    .line 769
    .line 770
    move-result v3

    .line 771
    if-nez v3, :cond_11

    .line 772
    .line 773
    sget-object v3, Lkjk;->a:Lxhg;

    .line 774
    .line 775
    invoke-virtual {v3}, Lxgw;->b()Lxhu;

    .line 776
    .line 777
    .line 778
    move-result-object v3

    .line 779
    check-cast v3, Lxhd;

    .line 780
    .line 781
    const-string v5, "com/google/android/apps/inputmethod/libs/trainingcache/replaycache/sanitycheckeval/superpacks/SanityCheckEvalSuperpacksManager"

    .line 782
    .line 783
    const-string v6, "triggerSync"

    .line 784
    .line 785
    const/16 v7, 0xd9

    .line 786
    .line 787
    invoke-interface {v3, v5, v6, v7, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 788
    .line 789
    .line 790
    move-result-object v3

    .line 791
    check-cast v3, Lxhd;

    .line 792
    .line 793
    const-string v4, "triggerSync() : Run with callback"

    .line 794
    .line 795
    invoke-interface {v3, v4}, Lxhd;->t(Ljava/lang/String;)V

    .line 796
    .line 797
    .line 798
    new-instance v3, Ljap;

    .line 799
    .line 800
    const/16 v4, 0x9

    .line 801
    .line 802
    invoke-direct {v3, v0, v4}, Ljap;-><init>(Lkjk;I)V

    .line 803
    .line 804
    .line 805
    invoke-static {v2, v3, v1}, Lxku;->au(Lycb;Lybn;Ljava/util/concurrent/Executor;)V

    .line 806
    .line 807
    .line 808
    goto :goto_10

    .line 809
    :cond_11
    sget-object v0, Lkjk;->a:Lxhg;

    .line 810
    .line 811
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 812
    .line 813
    .line 814
    move-result-object v0

    .line 815
    check-cast v0, Lxhd;

    .line 816
    .line 817
    const-string v1, "com/google/android/apps/inputmethod/libs/trainingcache/replaycache/sanitycheckeval/superpacks/SanityCheckEvalSuperpacksManager"

    .line 818
    .line 819
    const-string v2, "triggerSync"

    .line 820
    .line 821
    const/16 v3, 0xd5

    .line 822
    .line 823
    invoke-interface {v0, v1, v2, v3, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 824
    .line 825
    .line 826
    move-result-object v0

    .line 827
    check-cast v0, Lxhd;

    .line 828
    .line 829
    const-string v1, "triggerSync() : Already finished"

    .line 830
    .line 831
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 832
    .line 833
    .line 834
    :goto_10
    move-object/from16 v3, p0

    .line 835
    .line 836
    return-object v3

    .line 837
    :goto_11
    :try_start_13
    monitor-exit v2
    :try_end_13
    .catchall {:try_start_13 .. :try_end_13} :catchall_9

    .line 838
    throw v0

    .line 839
    :catchall_9
    move-exception v0

    .line 840
    goto :goto_11
.end method
