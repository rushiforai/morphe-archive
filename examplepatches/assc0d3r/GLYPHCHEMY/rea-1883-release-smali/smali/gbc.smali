.class public final synthetic Lgbc;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/concurrent/Callable;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;

.field public final synthetic b:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p3, p0, Lgbc;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lgbc;->a:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Lgbc;->b:Ljava/lang/Object;

    .line 9
    .line 10
    return-void
.end method

.method public synthetic constructor <init>(Ljava/util/List;Lukd;I)V
    .locals 0

    .line 11
    iput p3, p0, Lgbc;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lgbc;->b:Ljava/lang/Object;

    iput-object p2, p0, Lgbc;->a:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final call()Ljava/lang/Object;
    .locals 13

    .line 1
    iget v0, p0, Lgbc;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    const/4 v2, 0x2

    .line 5
    const-string v3, "Future was expected to be done: %s"

    .line 6
    .line 7
    const/4 v4, 0x0

    .line 8
    packed-switch v0, :pswitch_data_0

    .line 9
    .line 10
    .line 11
    sget-object v0, Lujt;->a:Lxin;

    .line 12
    .line 13
    iget-object v0, p0, Lgbc;->a:Ljava/lang/Object;

    .line 14
    .line 15
    invoke-interface {v0}, Ljava/util/Collection;->size()I

    .line 16
    .line 17
    .line 18
    iget-object v4, p0, Lgbc;->b:Ljava/lang/Object;

    .line 19
    .line 20
    return-object v4

    .line 21
    :pswitch_0
    iget-object v0, p0, Lgbc;->a:Ljava/lang/Object;

    .line 22
    .line 23
    new-array v1, v1, [Ljava/lang/Object;

    .line 24
    .line 25
    const/4 v2, 0x0

    .line 26
    aput-object v0, v1, v2

    .line 27
    .line 28
    iget-object p0, p0, Lgbc;->b:Ljava/lang/Object;

    .line 29
    .line 30
    const-string v0, "Cancellation request for pack \'%s\' failed"

    .line 31
    .line 32
    invoke-static {p0, v0, v1}, Luje;->b(Ljava/util/Collection;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 33
    .line 34
    .line 35
    return-object v4

    .line 36
    :pswitch_1
    sget-object v0, Lujt;->a:Lxin;

    .line 37
    .line 38
    iget-object v0, p0, Lgbc;->a:Ljava/lang/Object;

    .line 39
    .line 40
    check-cast v0, Luin;

    .line 41
    .line 42
    invoke-virtual {v0}, Luin;->i()V

    .line 43
    .line 44
    .line 45
    iget-object p0, p0, Lgbc;->b:Ljava/lang/Object;

    .line 46
    .line 47
    check-cast p0, Ljava/lang/String;

    .line 48
    .line 49
    invoke-virtual {v0, p0}, Luin;->h(Ljava/lang/String;)V

    .line 50
    .line 51
    .line 52
    return-object v4

    .line 53
    :pswitch_2
    iget-object v0, p0, Lgbc;->b:Ljava/lang/Object;

    .line 54
    .line 55
    iget-object p0, p0, Lgbc;->a:Ljava/lang/Object;

    .line 56
    .line 57
    check-cast p0, Lysr;

    .line 58
    .line 59
    iget-object p0, p0, Lysr;->c:Ljava/lang/Object;

    .line 60
    .line 61
    invoke-interface {p0, v0}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 62
    .line 63
    .line 64
    move-result-object p0

    .line 65
    check-cast p0, Lycb;

    .line 66
    .line 67
    invoke-static {p0}, Lwrk;->h(Ljava/lang/Object;)Lwrk;

    .line 68
    .line 69
    .line 70
    move-result-object v4

    .line 71
    return-object v4

    .line 72
    :pswitch_3
    iget-object v0, p0, Lgbc;->a:Ljava/lang/Object;

    .line 73
    .line 74
    invoke-interface {v0}, Ljava/util/concurrent/Future;->isDone()Z

    .line 75
    .line 76
    .line 77
    move-result v1

    .line 78
    invoke-static {v1, v3, v0}, Lwcs;->bx(ZLjava/lang/String;Ljava/lang/Object;)V

    .line 79
    .line 80
    .line 81
    invoke-static {v0}, La;->F(Ljava/util/concurrent/Future;)Ljava/lang/Object;

    .line 82
    .line 83
    .line 84
    move-result-object v0

    .line 85
    check-cast v0, Lkxj;

    .line 86
    .line 87
    invoke-virtual {v0}, Laaxe;->q()Laawz;

    .line 88
    .line 89
    .line 90
    move-result-object v0

    .line 91
    iget-object p0, p0, Lgbc;->b:Ljava/lang/Object;

    .line 92
    .line 93
    invoke-interface {p0}, Ljava/util/concurrent/Future;->isDone()Z

    .line 94
    .line 95
    .line 96
    move-result v1

    .line 97
    invoke-static {v1, v3, p0}, Lwcs;->bx(ZLjava/lang/String;Ljava/lang/Object;)V

    .line 98
    .line 99
    .line 100
    invoke-static {p0}, La;->F(Ljava/util/concurrent/Future;)Ljava/lang/Object;

    .line 101
    .line 102
    .line 103
    move-result-object p0

    .line 104
    check-cast p0, Lkyv;

    .line 105
    .line 106
    invoke-virtual {v0}, Laawz;->O()V

    .line 107
    .line 108
    .line 109
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 110
    .line 111
    check-cast v1, Lkxj;

    .line 112
    .line 113
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 114
    .line 115
    .line 116
    iput-object p0, v1, Lkxj;->i:Lkyv;

    .line 117
    .line 118
    iget p0, v1, Lkxj;->b:I

    .line 119
    .line 120
    or-int/2addr p0, v2

    .line 121
    iput p0, v1, Lkxj;->b:I

    .line 122
    .line 123
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 124
    .line 125
    .line 126
    move-result-object p0

    .line 127
    move-object v4, p0

    .line 128
    check-cast v4, Lkxj;

    .line 129
    .line 130
    return-object v4

    .line 131
    :pswitch_4
    iget-object v0, p0, Lgbc;->a:Ljava/lang/Object;

    .line 132
    .line 133
    invoke-interface {v0}, Ljava/util/concurrent/Future;->isDone()Z

    .line 134
    .line 135
    .line 136
    move-result v1

    .line 137
    invoke-static {v1, v3, v0}, Lwcs;->bx(ZLjava/lang/String;Ljava/lang/Object;)V

    .line 138
    .line 139
    .line 140
    invoke-static {v0}, La;->F(Ljava/util/concurrent/Future;)Ljava/lang/Object;

    .line 141
    .line 142
    .line 143
    move-result-object v0

    .line 144
    check-cast v0, Lkxj;

    .line 145
    .line 146
    iget-object p0, p0, Lgbc;->b:Ljava/lang/Object;

    .line 147
    .line 148
    invoke-interface {p0}, Ljava/util/concurrent/Future;->isDone()Z

    .line 149
    .line 150
    .line 151
    move-result v1

    .line 152
    invoke-static {v1, v3, p0}, Lwcs;->bx(ZLjava/lang/String;Ljava/lang/Object;)V

    .line 153
    .line 154
    .line 155
    invoke-static {p0}, La;->F(Ljava/util/concurrent/Future;)Ljava/lang/Object;

    .line 156
    .line 157
    .line 158
    move-result-object p0

    .line 159
    check-cast p0, Lkyv;

    .line 160
    .line 161
    sget-object v1, Lkzl;->a:Lkzl;

    .line 162
    .line 163
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 164
    .line 165
    .line 166
    move-result-object v1

    .line 167
    invoke-virtual {v0}, Laaxe;->q()Laawz;

    .line 168
    .line 169
    .line 170
    move-result-object v0

    .line 171
    invoke-virtual {v0}, Laawz;->O()V

    .line 172
    .line 173
    .line 174
    iget-object v3, v0, Laawz;->b:Laaxe;

    .line 175
    .line 176
    check-cast v3, Lkxj;

    .line 177
    .line 178
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 179
    .line 180
    .line 181
    iput-object p0, v3, Lkxj;->i:Lkyv;

    .line 182
    .line 183
    iget p0, v3, Lkxj;->b:I

    .line 184
    .line 185
    or-int/2addr p0, v2

    .line 186
    iput p0, v3, Lkxj;->b:I

    .line 187
    .line 188
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 189
    .line 190
    .line 191
    move-result-object p0

    .line 192
    check-cast p0, Lkxj;

    .line 193
    .line 194
    invoke-virtual {v1}, Laawz;->O()V

    .line 195
    .line 196
    .line 197
    iget-object v0, v1, Laawz;->b:Laaxe;

    .line 198
    .line 199
    check-cast v0, Lkzl;

    .line 200
    .line 201
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 202
    .line 203
    .line 204
    iput-object p0, v0, Lkzl;->c:Ljava/lang/Object;

    .line 205
    .line 206
    iput v2, v0, Lkzl;->b:I

    .line 207
    .line 208
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 209
    .line 210
    .line 211
    move-result-object p0

    .line 212
    move-object v4, p0

    .line 213
    check-cast v4, Lkzl;

    .line 214
    .line 215
    return-object v4

    .line 216
    :pswitch_5
    iget-object v3, p0, Lgbc;->a:Ljava/lang/Object;

    .line 217
    .line 218
    move-object v0, v3

    .line 219
    check-cast v0, Lscp;

    .line 220
    .line 221
    invoke-virtual {v0}, Lscp;->e()Lrig;

    .line 222
    .line 223
    .line 224
    move-result-object v0

    .line 225
    move-object v1, v0

    .line 226
    new-instance v0, Lscn;

    .line 227
    .line 228
    iget-object v1, v1, Lrig;->b:Ljava/lang/Object;

    .line 229
    .line 230
    iget-object p0, p0, Lgbc;->b:Ljava/lang/Object;

    .line 231
    .line 232
    new-instance v2, Llhc;

    .line 233
    .line 234
    check-cast p0, Lscq;

    .line 235
    .line 236
    iget-object v4, p0, Lscq;->b:Lwyx;

    .line 237
    .line 238
    invoke-direct {v2, v4}, Llhc;-><init>(Lwyx;)V

    .line 239
    .line 240
    .line 241
    sget v4, Lqht;->a:I

    .line 242
    .line 243
    sget-object v4, Lqhw;->e:Ljava/util/concurrent/atomic/AtomicReference;

    .line 244
    .line 245
    invoke-virtual {v4}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 246
    .line 247
    .line 248
    move-result-object v4

    .line 249
    check-cast v4, Lqhw;

    .line 250
    .line 251
    iget-object v5, p0, Lscq;->c:Lscv;

    .line 252
    .line 253
    invoke-direct/range {v0 .. v5}, Lscn;-><init>(Lsci;Llhc;Lscm;Lqhw;Lscv;)V

    .line 254
    .line 255
    .line 256
    move-object v4, v0

    .line 257
    return-object v4

    .line 258
    :pswitch_6
    sget-object v0, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->a:Lxhg;

    .line 259
    .line 260
    iget-object v0, p0, Lgbc;->a:Ljava/lang/Object;

    .line 261
    .line 262
    check-cast v0, Lphj;

    .line 263
    .line 264
    iget-object v1, v0, Lphj;->c:Lqev;

    .line 265
    .line 266
    check-cast v1, Lcom/google/android/libraries/inputmethod/metadata/ImeSource$Xml;

    .line 267
    .line 268
    iget v1, v1, Lcom/google/android/libraries/inputmethod/metadata/ImeSource$Xml;->a:I

    .line 269
    .line 270
    iget-object v0, v0, Lphj;->b:Landroid/content/Context;

    .line 271
    .line 272
    iget-object p0, p0, Lgbc;->b:Ljava/lang/Object;

    .line 273
    .line 274
    check-cast p0, Lysr;

    .line 275
    .line 276
    invoke-static {v0, v1, p0}, Lqev;->m(Landroid/content/Context;ILysr;)Lwyx;

    .line 277
    .line 278
    .line 279
    move-result-object v4

    .line 280
    return-object v4

    .line 281
    :pswitch_7
    const-string v0, "FileCache.getInternal"

    .line 282
    .line 283
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 284
    .line 285
    .line 286
    iget-object v0, p0, Lgbc;->b:Ljava/lang/Object;

    .line 287
    .line 288
    iget-object p0, p0, Lgbc;->a:Ljava/lang/Object;

    .line 289
    .line 290
    const-string v11, "FileCache.java"

    .line 291
    .line 292
    :try_start_0
    new-instance v7, Ljava/io/File;

    .line 293
    .line 294
    move-object v1, p0

    .line 295
    check-cast v1, Lnja;

    .line 296
    .line 297
    invoke-virtual {v1}, Lnja;->a()Lniy;

    .line 298
    .line 299
    .line 300
    move-result-object v1

    .line 301
    iget-object v1, v1, Lniy;->b:Ljava/io/File;

    .line 302
    .line 303
    check-cast v0, Ljava/lang/String;

    .line 304
    .line 305
    invoke-direct {v7, v1, v0}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 306
    .line 307
    .line 308
    invoke-virtual {v7}, Ljava/io/File;->isFile()Z

    .line 309
    .line 310
    .line 311
    move-result v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_5

    .line 312
    if-eqz v0, :cond_1

    .line 313
    .line 314
    :try_start_1
    new-instance v1, Ljava/io/RandomAccessFile;

    .line 315
    .line 316
    const-string v0, "r"

    .line 317
    .line 318
    invoke-direct {v1, v7, v0}, Ljava/io/RandomAccessFile;-><init>(Ljava/io/File;Ljava/lang/String;)V
    :try_end_1
    .catch Ljava/io/IOException; {:try_start_1 .. :try_end_1} :catch_0
    .catchall {:try_start_1 .. :try_end_1} :catchall_4

    .line 319
    .line 320
    .line 321
    :try_start_2
    invoke-virtual {v1}, Ljava/io/RandomAccessFile;->length()J

    .line 322
    .line 323
    .line 324
    move-result-wide v2

    .line 325
    const-wide/16 v5, -0x4

    .line 326
    .line 327
    add-long/2addr v2, v5

    .line 328
    invoke-virtual {v1, v2, v3}, Ljava/io/RandomAccessFile;->seek(J)V

    .line 329
    .line 330
    .line 331
    invoke-virtual {v1}, Ljava/io/RandomAccessFile;->readInt()I

    .line 332
    .line 333
    .line 334
    move-result v0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_2

    .line 335
    int-to-long v8, v0

    .line 336
    :try_start_3
    invoke-virtual {v1}, Ljava/io/RandomAccessFile;->close()V
    :try_end_3
    .catch Ljava/io/IOException; {:try_start_3 .. :try_end_3} :catch_0
    .catchall {:try_start_3 .. :try_end_3} :catchall_4

    .line 337
    .line 338
    .line 339
    cmp-long v0, v8, v2

    .line 340
    .line 341
    if-nez v0, :cond_0

    .line 342
    .line 343
    :try_start_4
    new-instance v0, Ljava/io/FileInputStream;

    .line 344
    .line 345
    invoke-direct {v0, v7}, Ljava/io/FileInputStream;-><init>(Ljava/io/File;)V

    .line 346
    .line 347
    .line 348
    invoke-virtual {v7}, Ljava/io/File;->length()J

    .line 349
    .line 350
    .line 351
    move-result-wide v1

    .line 352
    add-long/2addr v1, v5

    .line 353
    sget v3, Lxns;->a:I

    .line 354
    .line 355
    new-instance v3, Lxnr;

    .line 356
    .line 357
    invoke-direct {v3, v0, v1, v2}, Lxnr;-><init>(Ljava/io/InputStream;J)V
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_4

    .line 358
    .line 359
    .line 360
    :try_start_5
    check-cast p0, Lnja;

    .line 361
    .line 362
    iget-object p0, p0, Lnja;->c:Lnjb;

    .line 363
    .line 364
    invoke-interface {p0, v3}, Lnjb;->a(Ljava/io/InputStream;)Ljava/lang/Object;

    .line 365
    .line 366
    .line 367
    move-result-object p0
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_0

    .line 368
    :try_start_6
    invoke-virtual {v3}, Ljava/io/InputStream;->close()V
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_4

    .line 369
    .line 370
    .line 371
    move-object v4, p0

    .line 372
    goto :goto_2

    .line 373
    :catchall_0
    move-exception v0

    .line 374
    move-object p0, v0

    .line 375
    :try_start_7
    invoke-virtual {v3}, Ljava/io/InputStream;->close()V
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_1

    .line 376
    .line 377
    .line 378
    goto :goto_0

    .line 379
    :catchall_1
    move-exception v0

    .line 380
    :try_start_8
    invoke-virtual {p0, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 381
    .line 382
    .line 383
    :goto_0
    throw p0
    :try_end_8
    .catchall {:try_start_8 .. :try_end_8} :catchall_4

    .line 384
    :catchall_2
    move-exception v0

    .line 385
    move-object p0, v0

    .line 386
    :try_start_9
    invoke-virtual {v1}, Ljava/io/RandomAccessFile;->close()V
    :try_end_9
    .catchall {:try_start_9 .. :try_end_9} :catchall_3

    .line 387
    .line 388
    .line 389
    goto :goto_1

    .line 390
    :catchall_3
    move-exception v0

    .line 391
    :try_start_a
    invoke-virtual {p0, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 392
    .line 393
    .line 394
    :goto_1
    throw p0
    :try_end_a
    .catch Ljava/io/IOException; {:try_start_a .. :try_end_a} :catch_0
    .catchall {:try_start_a .. :try_end_a} :catchall_4

    .line 395
    :catch_0
    :cond_0
    :try_start_b
    sget-object p0, Lskp;->b:Lskp;

    .line 396
    .line 397
    invoke-virtual {p0, v7, v4}, Lskp;->e(Ljava/io/File;Ljava/io/FileFilter;)Z

    .line 398
    .line 399
    .line 400
    sget-object p0, Lnja;->a:Lxhg;

    .line 401
    .line 402
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 403
    .line 404
    .line 405
    move-result-object p0

    .line 406
    check-cast p0, Lxhd;

    .line 407
    .line 408
    const-string v0, "com/google/android/libraries/inputmethod/cache/FileCache"

    .line 409
    .line 410
    const-string v1, "getInternal"

    .line 411
    .line 412
    const/16 v2, 0x77

    .line 413
    .line 414
    invoke-interface {p0, v0, v1, v2, v11}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 415
    .line 416
    .line 417
    move-result-object p0

    .line 418
    check-cast p0, Lxhd;

    .line 419
    .line 420
    const-string v0, "Delete malformed file: %s"

    .line 421
    .line 422
    invoke-interface {p0, v0, v7}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V
    :try_end_b
    .catchall {:try_start_b .. :try_end_b} :catchall_4

    .line 423
    .line 424
    .line 425
    goto :goto_2

    .line 426
    :catchall_4
    move-exception v0

    .line 427
    move-object p0, v0

    .line 428
    move-object v12, p0

    .line 429
    :try_start_c
    sget-object p0, Lnja;->a:Lxhg;

    .line 430
    .line 431
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 432
    .line 433
    .line 434
    move-result-object v5

    .line 435
    const-string v8, "com/google/android/libraries/inputmethod/cache/FileCache"

    .line 436
    .line 437
    const-string v9, "getInternal"

    .line 438
    .line 439
    const-string v6, "Failed to deserialize file: %s"

    .line 440
    .line 441
    const/16 v10, 0x80

    .line 442
    .line 443
    invoke-static/range {v5 .. v12}, La;->cl(Lxhu;Ljava/lang/String;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V
    :try_end_c
    .catchall {:try_start_c .. :try_end_c} :catchall_5

    .line 444
    .line 445
    .line 446
    :cond_1
    :goto_2
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 447
    .line 448
    .line 449
    return-object v4

    .line 450
    :catchall_5
    move-exception v0

    .line 451
    move-object p0, v0

    .line 452
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 453
    .line 454
    .line 455
    throw p0

    .line 456
    :pswitch_8
    iget-object v0, p0, Lgbc;->b:Ljava/lang/Object;

    .line 457
    .line 458
    check-cast v0, Ltwi;

    .line 459
    .line 460
    iget-object v0, v0, Ltwi;->h:Laaxu;

    .line 461
    .line 462
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 463
    .line 464
    .line 465
    move-result-object v0

    .line 466
    move-object v2, v4

    .line 467
    move-object v3, v2

    .line 468
    :goto_3
    iget-object v5, p0, Lgbc;->a:Ljava/lang/Object;

    .line 469
    .line 470
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 471
    .line 472
    .line 473
    move-result v6

    .line 474
    if-eqz v6, :cond_6

    .line 475
    .line 476
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 477
    .line 478
    .line 479
    move-result-object v6

    .line 480
    check-cast v6, Ltwh;

    .line 481
    .line 482
    iget-object v7, v6, Ltwh;->c:Ljava/lang/String;

    .line 483
    .line 484
    const-string v8, "ek_ranker.tflite"

    .line 485
    .line 486
    invoke-static {v8, v7}, Landroid/text/TextUtils;->equals(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 487
    .line 488
    .line 489
    move-result v7

    .line 490
    if-eqz v7, :cond_3

    .line 491
    .line 492
    check-cast v5, Ljid;

    .line 493
    .line 494
    iget-object v2, v5, Ljid;->c:Lqbo;

    .line 495
    .line 496
    invoke-virtual {v2, v6}, Lqbo;->k(Ltwh;)Ljava/io/File;

    .line 497
    .line 498
    .line 499
    move-result-object v2

    .line 500
    if-eqz v2, :cond_2

    .line 501
    .line 502
    invoke-virtual {v2}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    .line 503
    .line 504
    .line 505
    move-result-object v2

    .line 506
    goto :goto_4

    .line 507
    :cond_2
    move-object v2, v4

    .line 508
    goto :goto_4

    .line 509
    :cond_3
    iget-object v7, v6, Ltwh;->c:Ljava/lang/String;

    .line 510
    .line 511
    const-string v8, "ek_scaler.json"

    .line 512
    .line 513
    invoke-static {v8, v7}, Landroid/text/TextUtils;->equals(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 514
    .line 515
    .line 516
    move-result v7

    .line 517
    if-eqz v7, :cond_5

    .line 518
    .line 519
    check-cast v5, Ljid;

    .line 520
    .line 521
    iget-object v3, v5, Ljid;->c:Lqbo;

    .line 522
    .line 523
    invoke-virtual {v3, v6}, Lqbo;->k(Ltwh;)Ljava/io/File;

    .line 524
    .line 525
    .line 526
    move-result-object v3

    .line 527
    if-eqz v3, :cond_4

    .line 528
    .line 529
    invoke-virtual {v3}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    .line 530
    .line 531
    .line 532
    move-result-object v3

    .line 533
    goto :goto_4

    .line 534
    :cond_4
    move-object v3, v4

    .line 535
    :cond_5
    :goto_4
    goto :goto_3

    .line 536
    :cond_6
    sget-object p0, Ljid;->a:Lxhg;

    .line 537
    .line 538
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 539
    .line 540
    .line 541
    move-result-object p0

    .line 542
    check-cast p0, Lxhd;

    .line 543
    .line 544
    const/16 v0, 0x68

    .line 545
    .line 546
    const-string v4, "EmojiKitchenRankerModule.java"

    .line 547
    .line 548
    const-string v6, "com/google/android/apps/inputmethod/libs/search/emojikitchenranker/EmojiKitchenRankerModule"

    .line 549
    .line 550
    const-string v7, "onClientFileGroupReady"

    .line 551
    .line 552
    invoke-interface {p0, v6, v7, v0, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 553
    .line 554
    .line 555
    move-result-object p0

    .line 556
    check-cast p0, Lxhd;

    .line 557
    .line 558
    invoke-static {v2}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 559
    .line 560
    .line 561
    move-result v0

    .line 562
    const-string v4, "Valid"

    .line 563
    .line 564
    const-string v6, "Invalid"

    .line 565
    .line 566
    if-eq v1, v0, :cond_7

    .line 567
    .line 568
    move-object v0, v4

    .line 569
    goto :goto_5

    .line 570
    :cond_7
    move-object v0, v6

    .line 571
    :goto_5
    invoke-static {v3}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 572
    .line 573
    .line 574
    move-result v7

    .line 575
    if-ne v1, v7, :cond_8

    .line 576
    .line 577
    move-object v4, v6

    .line 578
    :cond_8
    const-string v1, "Get %s model file path and :%s scaler file path"

    .line 579
    .line 580
    invoke-interface {p0, v1, v0, v4}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 581
    .line 582
    .line 583
    invoke-static {v2}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 584
    .line 585
    .line 586
    move-result p0

    .line 587
    if-nez p0, :cond_a

    .line 588
    .line 589
    invoke-static {v3}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 590
    .line 591
    .line 592
    move-result p0

    .line 593
    if-nez p0, :cond_a

    .line 594
    .line 595
    check-cast v5, Ljid;

    .line 596
    .line 597
    iget-object p0, v5, Ljid;->d:Ljava/util/concurrent/atomic/AtomicReference;

    .line 598
    .line 599
    invoke-virtual {p0}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 600
    .line 601
    .line 602
    move-result-object v0

    .line 603
    check-cast v0, Lcom/google/android/apps/inputmethod/libs/search/emojikitchenranker/EmojiKitchenRankerJni;

    .line 604
    .line 605
    if-eqz v0, :cond_9

    .line 606
    .line 607
    invoke-virtual {v0}, Lcom/google/android/apps/inputmethod/libs/search/emojikitchenranker/EmojiKitchenRankerJni;->close()V

    .line 608
    .line 609
    .line 610
    :cond_9
    new-instance v0, Lcom/google/android/apps/inputmethod/libs/search/emojikitchenranker/EmojiKitchenRankerJni;

    .line 611
    .line 612
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 613
    .line 614
    .line 615
    iget-object v1, v5, Ljid;->b:Lycf;

    .line 616
    .line 617
    invoke-direct {v0, v2, v3, v1}, Lcom/google/android/apps/inputmethod/libs/search/emojikitchenranker/EmojiKitchenRankerJni;-><init>(Ljava/lang/String;Ljava/lang/String;Lycf;)V

    .line 618
    .line 619
    .line 620
    invoke-virtual {p0, v0}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 621
    .line 622
    .line 623
    sget-object v4, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 624
    .line 625
    goto :goto_6

    .line 626
    :cond_a
    sget-object v4, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 627
    .line 628
    goto :goto_6

    .line 629
    :pswitch_9
    iget-object v0, p0, Lgbc;->b:Ljava/lang/Object;

    .line 630
    .line 631
    iget-object p0, p0, Lgbc;->a:Ljava/lang/Object;

    .line 632
    .line 633
    check-cast p0, Lgfn;

    .line 634
    .line 635
    check-cast v0, Ljava/util/Locale;

    .line 636
    .line 637
    invoke-virtual {p0, v0}, Lgfn;->a(Ljava/util/Locale;)Ljava/util/Locale;

    .line 638
    .line 639
    .line 640
    move-result-object v4

    .line 641
    goto :goto_6

    .line 642
    :pswitch_a
    iget-object v0, p0, Lgbc;->a:Ljava/lang/Object;

    .line 643
    .line 644
    check-cast v0, Lfsl;

    .line 645
    .line 646
    iget-object v0, v0, Lfsl;->b:Landroid/content/Context;

    .line 647
    .line 648
    iget-object p0, p0, Lgbc;->b:Ljava/lang/Object;

    .line 649
    .line 650
    invoke-static {v0, p0}, Lfsg;->i(Landroid/content/Context;Ljava/util/Collection;)V

    .line 651
    .line 652
    .line 653
    goto :goto_6

    .line 654
    :pswitch_b
    iget-object v0, p0, Lgbc;->b:Ljava/lang/Object;

    .line 655
    .line 656
    iget-object p0, p0, Lgbc;->a:Ljava/lang/Object;

    .line 657
    .line 658
    invoke-static {v0}, Ljava/util/Collections;->singletonList(Ljava/lang/Object;)Ljava/util/List;

    .line 659
    .line 660
    .line 661
    move-result-object v0

    .line 662
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;

    .line 663
    .line 664
    invoke-virtual {p0, v0, v4}, Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;->F(Ljava/util/List;Lzbg;)Z

    .line 665
    .line 666
    .line 667
    move-result p0

    .line 668
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 669
    .line 670
    .line 671
    move-result-object v4

    .line 672
    :goto_6
    return-object v4

    .line 673
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_b
        :pswitch_a
        :pswitch_9
        :pswitch_8
        :pswitch_7
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method
