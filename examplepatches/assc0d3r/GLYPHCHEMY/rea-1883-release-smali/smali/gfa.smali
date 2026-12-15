.class final Lgfa;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lukz;


# instance fields
.field private final a:Landroid/content/Context;

.field private final b:Ljava/io/File;

.field private final c:Lulo;

.field private final d:Lskp;

.field private final e:Lqhw;


# direct methods
.method public constructor <init>(Landroid/content/Context;Lskp;Lulo;Ljava/io/File;Lqhw;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lgfa;->a:Landroid/content/Context;

    .line 5
    .line 6
    iput-object p2, p0, Lgfa;->d:Lskp;

    .line 7
    .line 8
    iput-object p5, p0, Lgfa;->e:Lqhw;

    .line 9
    .line 10
    iput-object p3, p0, Lgfa;->c:Lulo;

    .line 11
    .line 12
    iput-object p4, p0, Lgfa;->b:Ljava/io/File;

    .line 13
    .line 14
    return-void
.end method


# virtual methods
.method public final bridge synthetic a(Lujh;)Ljava/lang/Object;
    .locals 13

    .line 1
    invoke-virtual {p1}, Lujh;->a()V

    .line 2
    .line 3
    .line 4
    sget-object p1, Lgfb;->a:Lxin;

    .line 5
    .line 6
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 7
    .line 8
    .line 9
    move-result-object p1

    .line 10
    check-cast p1, Lxij;

    .line 11
    .line 12
    const/16 v0, 0x65

    .line 13
    .line 14
    const-string v1, "SuperDelightResourceLmFetcher.java"

    .line 15
    .line 16
    const-string v2, "com/google/android/apps/inputmethod/libs/delight5/superpacks/SuperDelightResourceLmFetcher$ResourceFetchCancellableTask"

    .line 17
    .line 18
    const-string v3, "execute"

    .line 19
    .line 20
    invoke-interface {p1, v2, v3, v0, v1}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 21
    .line 22
    .line 23
    move-result-object p1

    .line 24
    check-cast p1, Lxij;

    .line 25
    .line 26
    iget-object v0, p0, Lgfa;->c:Lulo;

    .line 27
    .line 28
    const-string v1, "ResourceFetchCancellableTask#fetch(): packManifest %s"

    .line 29
    .line 30
    invoke-interface {p1, v1, v0}, Lxij;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 31
    .line 32
    .line 33
    invoke-static {v0}, Lgei;->b(Lulo;)Ljava/util/Locale;

    .line 34
    .line 35
    .line 36
    move-result-object p1

    .line 37
    const/4 v1, 0x0

    .line 38
    const/4 v2, 0x1

    .line 39
    if-eqz p1, :cond_8

    .line 40
    .line 41
    invoke-virtual {v0}, Lulo;->n()Lukc;

    .line 42
    .line 43
    .line 44
    move-result-object v3

    .line 45
    const-string v4, "status"

    .line 46
    .line 47
    invoke-virtual {v3, v4}, Lukc;->f(Ljava/lang/String;)I

    .line 48
    .line 49
    .line 50
    move-result v3

    .line 51
    const/4 v4, 0x3

    .line 52
    const/4 v5, 0x2

    .line 53
    const/4 v6, 0x0

    .line 54
    if-ne v3, v5, :cond_0

    .line 55
    .line 56
    iget-object v3, p0, Lgfa;->a:Landroid/content/Context;

    .line 57
    .line 58
    invoke-static {v3, p1}, Lgcq;->b(Landroid/content/Context;Ljava/util/Locale;)Lzin;

    .line 59
    .line 60
    .line 61
    move-result-object p1

    .line 62
    goto/16 :goto_0

    .line 63
    .line 64
    :cond_0
    if-ne v3, v4, :cond_2

    .line 65
    .line 66
    sget-object v3, Lgcq;->a:Lxhg;

    .line 67
    .line 68
    sget-object v3, Lgcg;->b:Lgcg;

    .line 69
    .line 70
    invoke-virtual {v3, p1}, Lgcg;->g(Ljava/util/Locale;)Ljava/io/File;

    .line 71
    .line 72
    .line 73
    move-result-object v3

    .line 74
    if-eqz v3, :cond_2

    .line 75
    .line 76
    invoke-virtual {v3}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    .line 77
    .line 78
    .line 79
    move-result-object v7

    .line 80
    invoke-virtual {v3}, Ljava/io/File;->exists()Z

    .line 81
    .line 82
    .line 83
    move-result v8

    .line 84
    const-string v9, "getLmFromOemSystemDirectory"

    .line 85
    .line 86
    const-string v10, "com/google/android/apps/inputmethod/libs/delight5/LanguageModelUtils"

    .line 87
    .line 88
    const-string v11, "LanguageModelUtils.java"

    .line 89
    .line 90
    if-eqz v8, :cond_1

    .line 91
    .line 92
    invoke-virtual {v3}, Ljava/io/File;->canRead()Z

    .line 93
    .line 94
    .line 95
    move-result v8

    .line 96
    if-eqz v8, :cond_1

    .line 97
    .line 98
    sget-object v8, Lgcq;->a:Lxhg;

    .line 99
    .line 100
    invoke-virtual {v8}, Lxgw;->b()Lxhu;

    .line 101
    .line 102
    .line 103
    move-result-object v8

    .line 104
    check-cast v8, Lxhd;

    .line 105
    .line 106
    const/16 v12, 0xea

    .line 107
    .line 108
    invoke-interface {v8, v10, v9, v12, v11}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 109
    .line 110
    .line 111
    move-result-object v8

    .line 112
    check-cast v8, Lxhd;

    .line 113
    .line 114
    const-string v9, "getLmFromOemSystemDirectory(): %s"

    .line 115
    .line 116
    invoke-interface {v8, v9, v7}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 117
    .line 118
    .line 119
    sget-object v8, Lzim;->b:Lzim;

    .line 120
    .line 121
    invoke-virtual {v3}, Ljava/io/File;->length()J

    .line 122
    .line 123
    .line 124
    move-result-wide v9

    .line 125
    long-to-int v3, v9

    .line 126
    invoke-static {v8, v7, v1, v3, p1}, Lgcq;->e(Lzim;Ljava/lang/String;IILjava/util/Locale;)Lzin;

    .line 127
    .line 128
    .line 129
    move-result-object p1

    .line 130
    invoke-virtual {p1}, Laaxe;->q()Laawz;

    .line 131
    .line 132
    .line 133
    move-result-object p1

    .line 134
    const/16 v3, 0x5f

    .line 135
    .line 136
    invoke-virtual {v7, v3}, Ljava/lang/String;->lastIndexOf(I)I

    .line 137
    .line 138
    .line 139
    move-result v3

    .line 140
    add-int/2addr v3, v2

    .line 141
    invoke-virtual {v7}, Ljava/lang/String;->length()I

    .line 142
    .line 143
    .line 144
    move-result v8

    .line 145
    add-int/lit8 v8, v8, -0x5

    .line 146
    .line 147
    invoke-virtual {v7, v3, v8}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 148
    .line 149
    .line 150
    move-result-object v3

    .line 151
    invoke-static {v3}, Ljava/lang/Long;->parseLong(Ljava/lang/String;)J

    .line 152
    .line 153
    .line 154
    move-result-wide v7

    .line 155
    invoke-virtual {p1}, Laawz;->O()V

    .line 156
    .line 157
    .line 158
    iget-object v3, p1, Laawz;->b:Laaxe;

    .line 159
    .line 160
    check-cast v3, Lzin;

    .line 161
    .line 162
    iget v9, v3, Lzin;->b:I

    .line 163
    .line 164
    or-int/lit16 v9, v9, 0x80

    .line 165
    .line 166
    iput v9, v3, Lzin;->b:I

    .line 167
    .line 168
    iput-wide v7, v3, Lzin;->l:J

    .line 169
    .line 170
    invoke-virtual {p1}, Laawz;->J()Laaxe;

    .line 171
    .line 172
    .line 173
    move-result-object p1

    .line 174
    check-cast p1, Lzin;

    .line 175
    .line 176
    goto :goto_0

    .line 177
    :cond_1
    sget-object p1, Lgcq;->a:Lxhg;

    .line 178
    .line 179
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 180
    .line 181
    .line 182
    move-result-object p1

    .line 183
    check-cast p1, Lxhd;

    .line 184
    .line 185
    const/16 v3, 0xe7

    .line 186
    .line 187
    invoke-interface {p1, v10, v9, v3, v11}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 188
    .line 189
    .line 190
    move-result-object p1

    .line 191
    check-cast p1, Lxhd;

    .line 192
    .line 193
    const-string v3, "Could not access OEM system LM or not available: %s"

    .line 194
    .line 195
    invoke-interface {p1, v3, v7}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 196
    .line 197
    .line 198
    :cond_2
    move-object p1, v6

    .line 199
    :goto_0
    if-eqz p1, :cond_7

    .line 200
    .line 201
    new-instance v3, Ljava/io/File;

    .line 202
    .line 203
    iget-object v7, p1, Lzin;->f:Ljava/lang/String;

    .line 204
    .line 205
    invoke-direct {v3, v7}, Ljava/io/File;-><init>(Ljava/lang/String;)V

    .line 206
    .line 207
    .line 208
    invoke-virtual {v3}, Ljava/io/File;->exists()Z

    .line 209
    .line 210
    .line 211
    move-result v3

    .line 212
    if-eqz v3, :cond_6

    .line 213
    .line 214
    invoke-static {v0}, Lgei;->a(Lulo;)Ljava/lang/Long;

    .line 215
    .line 216
    .line 217
    move-result-object v0

    .line 218
    invoke-virtual {v0}, Ljava/lang/Long;->longValue()J

    .line 219
    .line 220
    .line 221
    move-result-wide v7

    .line 222
    const-wide/16 v9, 0x0

    .line 223
    .line 224
    cmp-long v3, v7, v9

    .line 225
    .line 226
    if-lez v3, :cond_5

    .line 227
    .line 228
    iget-wide v7, p1, Lzin;->l:J

    .line 229
    .line 230
    cmp-long v3, v7, v9

    .line 231
    .line 232
    if-lez v3, :cond_5

    .line 233
    .line 234
    invoke-virtual {v0}, Ljava/lang/Long;->longValue()J

    .line 235
    .line 236
    .line 237
    move-result-wide v9

    .line 238
    cmp-long v3, v7, v9

    .line 239
    .line 240
    if-nez v3, :cond_5

    .line 241
    .line 242
    iget-object v0, p0, Lgfa;->d:Lskp;

    .line 243
    .line 244
    iget-object v3, p1, Lzin;->f:Ljava/lang/String;

    .line 245
    .line 246
    iget v4, p1, Lzin;->g:I

    .line 247
    .line 248
    iget v5, p1, Lzin;->h:I

    .line 249
    .line 250
    iget-object p0, p0, Lgfa;->b:Ljava/io/File;

    .line 251
    .line 252
    invoke-virtual {v0, p0, v6}, Lskp;->e(Ljava/io/File;Ljava/io/FileFilter;)Z

    .line 253
    .line 254
    .line 255
    const-string v0, "FileOperationUtils.java"

    .line 256
    .line 257
    :try_start_0
    new-instance v7, Ljava/io/FileInputStream;

    .line 258
    .line 259
    invoke-direct {v7, v3}, Ljava/io/FileInputStream;-><init>(Ljava/lang/String;)V
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_1
    .catchall {:try_start_0 .. :try_end_0} :catchall_3

    .line 260
    .line 261
    .line 262
    int-to-long v8, v4

    .line 263
    :try_start_1
    invoke-virtual {v7, v8, v9}, Ljava/io/FileInputStream;->skip(J)J

    .line 264
    .line 265
    .line 266
    move-result-wide v10

    .line 267
    cmp-long v4, v10, v8

    .line 268
    .line 269
    if-nez v4, :cond_3

    .line 270
    .line 271
    new-instance v4, Lxnu;

    .line 272
    .line 273
    invoke-direct {v4}, Lxnu;-><init>()V
    :try_end_1
    .catch Ljava/io/IOException; {:try_start_1 .. :try_end_1} :catch_0
    .catchall {:try_start_1 .. :try_end_1} :catchall_2

    .line 274
    .line 275
    .line 276
    :try_start_2
    new-instance v6, Ljava/io/FileOutputStream;

    .line 277
    .line 278
    invoke-direct {v6, p0}, Ljava/io/FileOutputStream;-><init>(Ljava/io/File;)V

    .line 279
    .line 280
    .line 281
    invoke-virtual {v4, v6}, Lxnu;->c(Ljava/io/Closeable;)V

    .line 282
    .line 283
    .line 284
    invoke-static {v7, v5, v6}, Lskp;->d(Ljava/io/InputStream;ILjava/io/OutputStream;)Z

    .line 285
    .line 286
    .line 287
    move-result p0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 288
    :try_start_3
    invoke-virtual {v4}, Lxnu;->close()V
    :try_end_3
    .catch Ljava/io/IOException; {:try_start_3 .. :try_end_3} :catch_0
    .catchall {:try_start_3 .. :try_end_3} :catchall_2

    .line 289
    .line 290
    .line 291
    invoke-static {v7}, Lnia;->a(Ljava/lang/AutoCloseable;)V

    .line 292
    .line 293
    .line 294
    if-eqz p0, :cond_4

    .line 295
    .line 296
    iget-object p0, p1, Lzin;->f:Ljava/lang/String;

    .line 297
    .line 298
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 299
    .line 300
    .line 301
    move-result-object p0

    .line 302
    new-instance p1, Lulj;

    .line 303
    .line 304
    const-string v0, "assets://"

    .line 305
    .line 306
    invoke-virtual {v0, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 307
    .line 308
    .line 309
    move-result-object p0

    .line 310
    invoke-direct {p1, p0}, Lulj;-><init>(Ljava/lang/String;)V

    .line 311
    .line 312
    .line 313
    return-object p1

    .line 314
    :catchall_0
    move-exception p0

    .line 315
    :try_start_4
    invoke-virtual {v4, p0}, Lxnu;->a(Ljava/lang/Throwable;)Ljava/lang/RuntimeException;

    .line 316
    .line 317
    .line 318
    move-result-object p0

    .line 319
    throw p0
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_1

    .line 320
    :catchall_1
    move-exception p0

    .line 321
    :try_start_5
    invoke-virtual {v4}, Lxnu;->close()V

    .line 322
    .line 323
    .line 324
    throw p0
    :try_end_5
    .catch Ljava/io/IOException; {:try_start_5 .. :try_end_5} :catch_0
    .catchall {:try_start_5 .. :try_end_5} :catchall_2

    .line 325
    :cond_3
    invoke-static {v7}, Lnia;->a(Ljava/lang/AutoCloseable;)V

    .line 326
    .line 327
    .line 328
    goto :goto_2

    .line 329
    :catchall_2
    move-exception p0

    .line 330
    move-object v6, v7

    .line 331
    goto :goto_3

    .line 332
    :catch_0
    move-exception p0

    .line 333
    move-object v6, v7

    .line 334
    goto :goto_1

    .line 335
    :catch_1
    move-exception p0

    .line 336
    :goto_1
    :try_start_6
    sget-object v4, Lskp;->a:Lxhg;

    .line 337
    .line 338
    invoke-virtual {v4}, Lxgw;->c()Lxhu;

    .line 339
    .line 340
    .line 341
    move-result-object v4

    .line 342
    check-cast v4, Lxhd;

    .line 343
    .line 344
    invoke-interface {v4, p0}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 345
    .line 346
    .line 347
    move-result-object p0

    .line 348
    check-cast p0, Lxhd;

    .line 349
    .line 350
    const-string v4, "com/google/android/libraries/inputmethod/utils/FileOperationUtils"

    .line 351
    .line 352
    const-string v5, "copy"

    .line 353
    .line 354
    const/16 v7, 0x17d

    .line 355
    .line 356
    invoke-interface {p0, v4, v5, v7, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 357
    .line 358
    .line 359
    move-result-object p0

    .line 360
    check-cast p0, Lxhd;

    .line 361
    .line 362
    const-string v0, "Failed to copy file the given number of bytes from src file %s"

    .line 363
    .line 364
    invoke-interface {p0, v0, v3}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_3

    .line 365
    .line 366
    .line 367
    invoke-static {v6}, Lnia;->a(Ljava/lang/AutoCloseable;)V

    .line 368
    .line 369
    .line 370
    :cond_4
    :goto_2
    new-instance p0, Ljava/io/IOException;

    .line 371
    .line 372
    iget-object p1, p1, Lzin;->f:Ljava/lang/String;

    .line 373
    .line 374
    new-array v0, v2, [Ljava/lang/Object;

    .line 375
    .line 376
    aput-object p1, v0, v1

    .line 377
    .line 378
    const-string p1, "Unable to copy file at %s"

    .line 379
    .line 380
    invoke-static {p1, v0}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 381
    .line 382
    .line 383
    move-result-object p1

    .line 384
    invoke-direct {p0, p1}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 385
    .line 386
    .line 387
    throw p0

    .line 388
    :catchall_3
    move-exception p0

    .line 389
    :goto_3
    invoke-static {v6}, Lnia;->a(Ljava/lang/AutoCloseable;)V

    .line 390
    .line 391
    .line 392
    throw p0

    .line 393
    :cond_5
    new-instance v3, Ljava/lang/IllegalStateException;

    .line 394
    .line 395
    iget-object p0, p0, Lgfa;->c:Lulo;

    .line 396
    .line 397
    iget-wide v6, p1, Lzin;->l:J

    .line 398
    .line 399
    invoke-static {v6, v7}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 400
    .line 401
    .line 402
    move-result-object p1

    .line 403
    new-array v4, v4, [Ljava/lang/Object;

    .line 404
    .line 405
    aput-object p0, v4, v1

    .line 406
    .line 407
    aput-object p1, v4, v2

    .line 408
    .line 409
    aput-object v0, v4, v5

    .line 410
    .line 411
    const-string p0, "Incorrect file version for %s, with version %d, expected version %d"

    .line 412
    .line 413
    invoke-static {p0, v4}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 414
    .line 415
    .line 416
    move-result-object p0

    .line 417
    invoke-direct {v3, p0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 418
    .line 419
    .line 420
    throw v3

    .line 421
    :cond_6
    new-instance p0, Ljava/io/FileNotFoundException;

    .line 422
    .line 423
    iget-object p1, p1, Lzin;->f:Ljava/lang/String;

    .line 424
    .line 425
    new-array v0, v2, [Ljava/lang/Object;

    .line 426
    .line 427
    aput-object p1, v0, v1

    .line 428
    .line 429
    const-string p1, "Bundled file at %s not found"

    .line 430
    .line 431
    invoke-static {p1, v0}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 432
    .line 433
    .line 434
    move-result-object p1

    .line 435
    invoke-direct {p0, p1}, Ljava/io/FileNotFoundException;-><init>(Ljava/lang/String;)V

    .line 436
    .line 437
    .line 438
    throw p0

    .line 439
    :cond_7
    new-instance p0, Ljava/io/FileNotFoundException;

    .line 440
    .line 441
    new-array p1, v2, [Ljava/lang/Object;

    .line 442
    .line 443
    aput-object v0, p1, v1

    .line 444
    .line 445
    const-string v0, "Bundled file for %s not found"

    .line 446
    .line 447
    invoke-static {v0, p1}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 448
    .line 449
    .line 450
    move-result-object p1

    .line 451
    invoke-direct {p0, p1}, Ljava/io/FileNotFoundException;-><init>(Ljava/lang/String;)V

    .line 452
    .line 453
    .line 454
    throw p0

    .line 455
    :cond_8
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 456
    .line 457
    new-array p1, v2, [Ljava/lang/Object;

    .line 458
    .line 459
    aput-object v0, p1, v1

    .line 460
    .line 461
    const-string v0, "PackManifest %s does not contain locale information"

    .line 462
    .line 463
    invoke-static {v0, p1}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 464
    .line 465
    .line 466
    move-result-object p1

    .line 467
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 468
    .line 469
    .line 470
    throw p0
.end method
