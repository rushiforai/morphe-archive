.class public final synthetic Liuo;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/concurrent/Callable;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Liuo;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Liuo;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final call()Ljava/lang/Object;
    .locals 15

    .line 1
    iget v0, p0, Liuo;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x2

    .line 4
    const/4 v2, 0x6

    .line 5
    const/4 v3, 0x4

    .line 6
    const/4 v4, 0x0

    .line 7
    const/4 v5, 0x0

    .line 8
    const/4 v6, 0x1

    .line 9
    packed-switch v0, :pswitch_data_0

    .line 10
    .line 11
    .line 12
    iget-object p0, p0, Liuo;->a:Ljava/lang/Object;

    .line 13
    .line 14
    check-cast p0, Lqyl;

    .line 15
    .line 16
    invoke-virtual {p0}, Lqyl;->commit()Z

    .line 17
    .line 18
    .line 19
    move-result p0

    .line 20
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 21
    .line 22
    .line 23
    move-result-object v5

    .line 24
    return-object v5

    .line 25
    :pswitch_0
    iget-object p0, p0, Liuo;->a:Ljava/lang/Object;

    .line 26
    .line 27
    check-cast p0, Lqsd;

    .line 28
    .line 29
    iget-object v0, p0, Lqsd;->b:Lqsa;

    .line 30
    .line 31
    iget-object v1, p0, Lqsd;->a:Lmph;

    .line 32
    .line 33
    invoke-interface {v1}, Lmph;->e()Lj$/time/Instant;

    .line 34
    .line 35
    .line 36
    move-result-object v1

    .line 37
    new-instance v2, Ljava/io/File;

    .line 38
    .line 39
    iget-object v3, v0, Lqsa;->c:Ljava/lang/String;

    .line 40
    .line 41
    invoke-direct {v2, v3}, Ljava/io/File;-><init>(Ljava/lang/String;)V

    .line 42
    .line 43
    .line 44
    new-instance v3, Ljava/io/File;

    .line 45
    .line 46
    iget-object v4, v0, Lqsa;->a:Ljava/lang/String;

    .line 47
    .line 48
    invoke-direct {v3, v4}, Ljava/io/File;-><init>(Ljava/lang/String;)V

    .line 49
    .line 50
    .line 51
    new-instance v4, Ljava/io/BufferedInputStream;

    .line 52
    .line 53
    new-instance v5, Ljava/io/FileInputStream;

    .line 54
    .line 55
    iget-object v0, v0, Lqsa;->b:Ljava/lang/String;

    .line 56
    .line 57
    invoke-direct {v5, v0}, Ljava/io/FileInputStream;-><init>(Ljava/lang/String;)V

    .line 58
    .line 59
    .line 60
    invoke-direct {v4, v5}, Ljava/io/BufferedInputStream;-><init>(Ljava/io/InputStream;)V

    .line 61
    .line 62
    .line 63
    :try_start_0
    invoke-static {}, Laawt;->a()Laawt;

    .line 64
    .line 65
    .line 66
    move-result-object v0

    .line 67
    sget-object v5, Labbl;->a:Labbl;

    .line 68
    .line 69
    invoke-static {v5, v4, v0}, Laaxe;->w(Laaxe;Ljava/io/InputStream;Laawt;)Laaxe;

    .line 70
    .line 71
    .line 72
    move-result-object v0

    .line 73
    check-cast v0, Labbl;

    .line 74
    .line 75
    iget-object v0, v0, Labbl;->b:Laaxo;

    .line 76
    .line 77
    invoke-static {v0}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 78
    .line 79
    .line 80
    move-result-object v0

    .line 81
    new-instance v5, Lovl;

    .line 82
    .line 83
    const/16 v6, 0xa

    .line 84
    .line 85
    invoke-direct {v5, v6}, Lovl;-><init>(I)V

    .line 86
    .line 87
    .line 88
    invoke-interface {v0, v5}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 89
    .line 90
    .line 91
    move-result-object v0

    .line 92
    sget-object v5, Lwwd;->a:Lj$/util/stream/Collector;

    .line 93
    .line 94
    invoke-interface {v0, v5}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 95
    .line 96
    .line 97
    move-result-object v0

    .line 98
    check-cast v0, Lwyx;

    .line 99
    .line 100
    invoke-virtual {v0}, Lwyx;->size()I
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 101
    .line 102
    .line 103
    invoke-virtual {v4}, Ljava/io/InputStream;->close()V

    .line 104
    .line 105
    .line 106
    invoke-virtual {v0}, Lwyx;->isEmpty()Z

    .line 107
    .line 108
    .line 109
    move-result v4

    .line 110
    if-nez v4, :cond_0

    .line 111
    .line 112
    iget-object p0, p0, Lqsd;->a:Lmph;

    .line 113
    .line 114
    invoke-interface {p0}, Lmph;->e()Lj$/time/Instant;

    .line 115
    .line 116
    .line 117
    move-result-object p0

    .line 118
    invoke-static {v1, p0}, Lj$/time/Duration;->between(Lj$/time/temporal/Temporal;Lj$/time/temporal/Temporal;)Lj$/time/Duration;

    .line 119
    .line 120
    .line 121
    move-result-object p0

    .line 122
    invoke-virtual {p0}, Lj$/time/Duration;->toMillis()J

    .line 123
    .line 124
    .line 125
    new-instance v5, Lqsc;

    .line 126
    .line 127
    invoke-direct {v5, v3, v0, v2}, Lqsc;-><init>(Ljava/io/File;Lwyx;Ljava/io/File;)V

    .line 128
    .line 129
    .line 130
    return-object v5

    .line 131
    :cond_0
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 132
    .line 133
    const-string v0, "partitionIndices is empty"

    .line 134
    .line 135
    invoke-direct {p0, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 136
    .line 137
    .line 138
    throw p0

    .line 139
    :catchall_0
    move-exception v0

    .line 140
    move-object p0, v0

    .line 141
    :try_start_1
    invoke-virtual {v4}, Ljava/io/InputStream;->close()V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 142
    .line 143
    .line 144
    goto :goto_0

    .line 145
    :catchall_1
    move-exception v0

    .line 146
    invoke-virtual {p0, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 147
    .line 148
    .line 149
    :goto_0
    throw p0

    .line 150
    :pswitch_1
    iget-object p0, p0, Liuo;->a:Ljava/lang/Object;

    .line 151
    .line 152
    new-instance v1, Ljava/io/FileInputStream;

    .line 153
    .line 154
    check-cast p0, Ljava/io/File;

    .line 155
    .line 156
    invoke-direct {v1, p0}, Ljava/io/FileInputStream;-><init>(Ljava/io/File;)V

    .line 157
    .line 158
    .line 159
    :try_start_2
    new-instance p0, Ljava/io/BufferedInputStream;

    .line 160
    .line 161
    invoke-direct {p0, v1}, Ljava/io/BufferedInputStream;-><init>(Ljava/io/InputStream;)V

    .line 162
    .line 163
    .line 164
    invoke-static {}, Laawt;->a()Laawt;

    .line 165
    .line 166
    .line 167
    move-result-object v0

    .line 168
    sget-object v2, Labbk;->a:Labbk;

    .line 169
    .line 170
    invoke-static {v2, p0, v0}, Laaxe;->w(Laaxe;Ljava/io/InputStream;Laawt;)Laaxe;

    .line 171
    .line 172
    .line 173
    move-result-object p0

    .line 174
    move-object v5, p0

    .line 175
    check-cast v5, Labbk;
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_2

    .line 176
    .line 177
    invoke-virtual {v1}, Ljava/io/InputStream;->close()V

    .line 178
    .line 179
    .line 180
    return-object v5

    .line 181
    :catchall_2
    move-exception v0

    .line 182
    move-object p0, v0

    .line 183
    :try_start_3
    invoke-virtual {v1}, Ljava/io/InputStream;->close()V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_3

    .line 184
    .line 185
    .line 186
    goto :goto_1

    .line 187
    :catchall_3
    move-exception v0

    .line 188
    invoke-virtual {p0, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 189
    .line 190
    .line 191
    :goto_1
    throw p0

    .line 192
    :pswitch_2
    iget-object p0, p0, Liuo;->a:Ljava/lang/Object;

    .line 193
    .line 194
    sget-boolean v0, Lskm;->b:Z

    .line 195
    .line 196
    if-eqz v0, :cond_1

    .line 197
    .line 198
    const-string v0, "signature_for_test"

    .line 199
    .line 200
    goto :goto_2

    .line 201
    :cond_1
    move-object v0, p0

    .line 202
    check-cast v0, Landroid/content/Context;

    .line 203
    .line 204
    invoke-virtual {v0}, Landroid/content/Context;->getPackageName()Ljava/lang/String;

    .line 205
    .line 206
    .line 207
    move-result-object v1

    .line 208
    const/16 v2, 0x40

    .line 209
    .line 210
    invoke-static {v0, v1, v2}, Lsle;->d(Landroid/content/Context;Ljava/lang/String;I)Landroid/content/pm/PackageInfo;

    .line 211
    .line 212
    .line 213
    move-result-object v0

    .line 214
    if-nez v0, :cond_2

    .line 215
    .line 216
    const-string v0, ""

    .line 217
    .line 218
    goto :goto_2

    .line 219
    :cond_2
    invoke-static {v0}, Lqnv;->b(Landroid/content/pm/PackageInfo;)Ljava/lang/String;

    .line 220
    .line 221
    .line 222
    move-result-object v0

    .line 223
    :goto_2
    check-cast p0, Landroid/content/Context;

    .line 224
    .line 225
    invoke-virtual {p0}, Landroid/content/Context;->getPackageName()Ljava/lang/String;

    .line 226
    .line 227
    .line 228
    move-result-object p0

    .line 229
    const-string v1, "X-Android-Package"

    .line 230
    .line 231
    const-string v2, "X-Android-Cert"

    .line 232
    .line 233
    invoke-static {v2, v0, v1, p0}, Lwze;->l(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lwze;

    .line 234
    .line 235
    .line 236
    move-result-object v5

    .line 237
    return-object v5

    .line 238
    :pswitch_3
    iget-object p0, p0, Liuo;->a:Ljava/lang/Object;

    .line 239
    .line 240
    check-cast p0, Lpii;

    .line 241
    .line 242
    iget-object p0, p0, Lpii;->a:Lpiq;

    .line 243
    .line 244
    iput-object v5, p0, Lpiq;->Q:Lycb;

    .line 245
    .line 246
    invoke-static {}, Lskw;->J()[Lskw;

    .line 247
    .line 248
    .line 249
    move-result-object v0

    .line 250
    iput-object v0, p0, Lpiq;->P:[Lskw;

    .line 251
    .line 252
    iget-boolean v0, p0, Lpiq;->y:Z

    .line 253
    .line 254
    if-eqz v0, :cond_13

    .line 255
    .line 256
    invoke-virtual {p0}, Lpiq;->O()V

    .line 257
    .line 258
    .line 259
    invoke-virtual {p0}, Lpiq;->K()Lxaf;

    .line 260
    .line 261
    .line 262
    move-result-object v0

    .line 263
    invoke-virtual {p0, v0}, Lpiq;->E(Lxaf;)Lpio;

    .line 264
    .line 265
    .line 266
    move-result-object v0

    .line 267
    invoke-virtual {p0, v0, v6}, Lpiq;->ai(Lpio;Z)V

    .line 268
    .line 269
    .line 270
    return-object v5

    .line 271
    :pswitch_4
    iget-object p0, p0, Liuo;->a:Ljava/lang/Object;

    .line 272
    .line 273
    invoke-interface {p0}, Lpac;->Q()Lxaf;

    .line 274
    .line 275
    .line 276
    move-result-object v5

    .line 277
    return-object v5

    .line 278
    :pswitch_5
    sget-object v0, Lorm;->a:Lxhg;

    .line 279
    .line 280
    new-instance v0, Lwza;

    .line 281
    .line 282
    invoke-direct {v0, v3}, Lwza;-><init>(I)V

    .line 283
    .line 284
    .line 285
    iget-object p0, p0, Liuo;->a:Ljava/lang/Object;

    .line 286
    .line 287
    check-cast p0, Lwze;

    .line 288
    .line 289
    invoke-virtual {p0}, Lwze;->js()Lxaf;

    .line 290
    .line 291
    .line 292
    move-result-object p0

    .line 293
    invoke-virtual {p0}, Lxaf;->k()Lxfo;

    .line 294
    .line 295
    .line 296
    move-result-object p0

    .line 297
    :goto_3
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 298
    .line 299
    .line 300
    move-result v1

    .line 301
    if-eqz v1, :cond_4

    .line 302
    .line 303
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 304
    .line 305
    .line 306
    move-result-object v1

    .line 307
    check-cast v1, Ljava/util/Map$Entry;

    .line 308
    .line 309
    invoke-interface {v1}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 310
    .line 311
    .line 312
    move-result-object v2

    .line 313
    check-cast v2, Ljava/util/concurrent/Future;

    .line 314
    .line 315
    invoke-static {v2, v5}, Lory;->b(Ljava/util/concurrent/Future;Ljava/lang/Object;)Ljava/lang/Object;

    .line 316
    .line 317
    .line 318
    move-result-object v2

    .line 319
    if-eqz v2, :cond_3

    .line 320
    .line 321
    invoke-interface {v1}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 322
    .line 323
    .line 324
    move-result-object v1

    .line 325
    invoke-virtual {v0, v1, v2}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 326
    .line 327
    .line 328
    :cond_3
    goto :goto_3

    .line 329
    :cond_4
    invoke-virtual {v0, v6}, Lwza;->f(Z)Lwze;

    .line 330
    .line 331
    .line 332
    move-result-object v5

    .line 333
    return-object v5

    .line 334
    :pswitch_6
    sget-object v0, Loma;->a:Lj$/time/Duration;

    .line 335
    .line 336
    new-instance v0, Ljava/lang/StringBuilder;

    .line 337
    .line 338
    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    .line 339
    .line 340
    .line 341
    new-instance v1, Landroid/util/StringBuilderPrinter;

    .line 342
    .line 343
    invoke-direct {v1, v0}, Landroid/util/StringBuilderPrinter;-><init>(Ljava/lang/StringBuilder;)V

    .line 344
    .line 345
    .line 346
    new-instance v2, Lpjr;

    .line 347
    .line 348
    invoke-direct {v2}, Lpjq;-><init>()V

    .line 349
    .line 350
    .line 351
    :try_start_4
    invoke-virtual {v2}, Lpjq;->f()Z

    .line 352
    .line 353
    .line 354
    move-result v3

    .line 355
    if-eqz v3, :cond_5

    .line 356
    .line 357
    invoke-virtual {v2, v1}, Lpjq;->af(Landroid/util/Printer;)V
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_4

    .line 358
    .line 359
    .line 360
    :cond_5
    iget-object p0, p0, Liuo;->a:Ljava/lang/Object;

    .line 361
    .line 362
    invoke-virtual {v2}, Lpjq;->close()V

    .line 363
    .line 364
    .line 365
    sget-object v2, Lobw;->b:Lobw;

    .line 366
    .line 367
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 368
    .line 369
    .line 370
    move-result-object v3

    .line 371
    iget-object v3, v3, Lnqa;->b:Lycf;

    .line 372
    .line 373
    sget-object v4, Loma;->a:Lj$/time/Duration;

    .line 374
    .line 375
    check-cast p0, Loby;

    .line 376
    .line 377
    invoke-virtual {v2, p0, v1, v3, v4}, Lobw;->d(Loby;Landroid/util/Printer;Lyce;Lj$/time/Duration;)V

    .line 378
    .line 379
    .line 380
    new-instance v5, Llso;

    .line 381
    .line 382
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 383
    .line 384
    .line 385
    move-result-object p0

    .line 386
    sget-object v0, Ljava/nio/charset/StandardCharsets;->UTF_8:Ljava/nio/charset/Charset;

    .line 387
    .line 388
    invoke-virtual {p0, v0}, Ljava/lang/String;->getBytes(Ljava/nio/charset/Charset;)[B

    .line 389
    .line 390
    .line 391
    move-result-object p0

    .line 392
    const-string v0, "gims_dump"

    .line 393
    .line 394
    invoke-direct {v5, p0, v0}, Llso;-><init>([BLjava/lang/String;)V

    .line 395
    .line 396
    .line 397
    return-object v5

    .line 398
    :catchall_4
    move-exception v0

    .line 399
    move-object p0, v0

    .line 400
    :try_start_5
    invoke-virtual {v2}, Lpjq;->close()V
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_5

    .line 401
    .line 402
    .line 403
    goto :goto_4

    .line 404
    :catchall_5
    move-exception v0

    .line 405
    invoke-virtual {p0, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 406
    .line 407
    .line 408
    :goto_4
    throw p0

    .line 409
    :pswitch_7
    iget-object p0, p0, Liuo;->a:Ljava/lang/Object;

    .line 410
    .line 411
    check-cast p0, Loek;

    .line 412
    .line 413
    iget-object v0, p0, Loek;->e:Lycb;

    .line 414
    .line 415
    sget-object v1, Loei;->a:Loei;

    .line 416
    .line 417
    :try_start_6
    invoke-interface {v0}, Ljava/util/concurrent/Future;->isDone()Z

    .line 418
    .line 419
    .line 420
    move-result v2

    .line 421
    const-string v3, "Future was expected to be done: %s"

    .line 422
    .line 423
    invoke-static {v2, v3, v0}, Lwcs;->bx(ZLjava/lang/String;Ljava/lang/Object;)V

    .line 424
    .line 425
    .line 426
    invoke-static {v0}, La;->F(Ljava/util/concurrent/Future;)Ljava/lang/Object;

    .line 427
    .line 428
    .line 429
    move-result-object v1
    :try_end_6
    .catch Ljava/util/concurrent/ExecutionException; {:try_start_6 .. :try_end_6} :catch_0
    .catch Ljava/lang/IllegalStateException; {:try_start_6 .. :try_end_6} :catch_0

    .line 430
    :catch_0
    iget-object v0, p0, Loek;->c:Ljava/util/Map;

    .line 431
    .line 432
    check-cast v1, Loei;

    .line 433
    .line 434
    iget-object v2, v1, Loei;->d:Laayf;

    .line 435
    .line 436
    invoke-static {v2}, Lj$/util/DesugarCollections;->unmodifiableMap(Ljava/util/Map;)Ljava/util/Map;

    .line 437
    .line 438
    .line 439
    move-result-object v2

    .line 440
    invoke-interface {v0, v2}, Ljava/util/Map;->putAll(Ljava/util/Map;)V

    .line 441
    .line 442
    .line 443
    iget-object p0, p0, Loek;->b:Ljava/util/concurrent/atomic/AtomicReference;

    .line 444
    .line 445
    iget-object v0, v1, Loei;->c:Loer;

    .line 446
    .line 447
    if-nez v0, :cond_6

    .line 448
    .line 449
    sget-object v0, Loer;->a:Loer;

    .line 450
    .line 451
    :cond_6
    invoke-virtual {p0, v0}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 452
    .line 453
    .line 454
    return-object v5

    .line 455
    :pswitch_8
    iget-object p0, p0, Liuo;->a:Ljava/lang/Object;

    .line 456
    .line 457
    check-cast p0, Landroid/content/Context;

    .line 458
    .line 459
    invoke-virtual {p0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 460
    .line 461
    .line 462
    move-result-object v0

    .line 463
    new-instance v2, Lwza;

    .line 464
    .line 465
    invoke-direct {v2, v3}, Lwza;-><init>(I)V

    .line 466
    .line 467
    .line 468
    invoke-static {}, Lodx;->b()I

    .line 469
    .line 470
    .line 471
    move-result v5

    .line 472
    invoke-static {p0, v5}, Lodx;->c(Landroid/content/Context;I)Ljava/util/List;

    .line 473
    .line 474
    .line 475
    move-result-object p0

    .line 476
    const/16 v5, 0x2c

    .line 477
    .line 478
    invoke-static {v5}, Lwsg;->b(C)Lwsg;

    .line 479
    .line 480
    .line 481
    move-result-object v5

    .line 482
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 483
    .line 484
    .line 485
    move-result-object p0

    .line 486
    :goto_5
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 487
    .line 488
    .line 489
    move-result v7

    .line 490
    if-eqz v7, :cond_a

    .line 491
    .line 492
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 493
    .line 494
    .line 495
    move-result-object v7

    .line 496
    check-cast v7, Ljava/lang/Integer;

    .line 497
    .line 498
    invoke-virtual {v7}, Ljava/lang/Integer;->intValue()I

    .line 499
    .line 500
    .line 501
    move-result v8

    .line 502
    new-instance v9, Lwys;

    .line 503
    .line 504
    invoke-direct {v9, v3}, Lwym;-><init>(I)V

    .line 505
    .line 506
    .line 507
    :try_start_7
    new-instance v10, Ljava/io/InputStreamReader;

    .line 508
    .line 509
    invoke-virtual {v0, v8}, Landroid/content/res/Resources;->openRawResource(I)Ljava/io/InputStream;

    .line 510
    .line 511
    .line 512
    move-result-object v8

    .line 513
    sget-object v11, Ljava/nio/charset/StandardCharsets;->UTF_8:Ljava/nio/charset/Charset;

    .line 514
    .line 515
    invoke-direct {v10, v8, v11}, Ljava/io/InputStreamReader;-><init>(Ljava/io/InputStream;Ljava/nio/charset/Charset;)V
    :try_end_7
    .catch Ljava/io/IOException; {:try_start_7 .. :try_end_7} :catch_1

    .line 516
    .line 517
    .line 518
    :try_start_8
    new-instance v8, Ljava/io/BufferedReader;

    .line 519
    .line 520
    invoke-direct {v8, v10}, Ljava/io/BufferedReader;-><init>(Ljava/io/Reader;)V
    :try_end_8
    .catchall {:try_start_8 .. :try_end_8} :catchall_8

    .line 521
    .line 522
    .line 523
    :goto_6
    :try_start_9
    invoke-virtual {v8}, Ljava/io/BufferedReader;->readLine()Ljava/lang/String;

    .line 524
    .line 525
    .line 526
    move-result-object v11

    .line 527
    if-eqz v11, :cond_9

    .line 528
    .line 529
    invoke-virtual {v5, v11}, Lwsg;->l(Ljava/lang/CharSequence;)Ljava/util/List;

    .line 530
    .line 531
    .line 532
    move-result-object v11

    .line 533
    invoke-interface {v11}, Ljava/util/List;->size()I

    .line 534
    .line 535
    .line 536
    move-result v12

    .line 537
    if-ne v12, v6, :cond_7

    .line 538
    .line 539
    new-instance v12, Loea;

    .line 540
    .line 541
    invoke-interface {v11, v4}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 542
    .line 543
    .line 544
    move-result-object v11

    .line 545
    check-cast v11, Ljava/lang/String;

    .line 546
    .line 547
    sget-object v13, Lxed;->a:Lwyx;

    .line 548
    .line 549
    invoke-direct {v12, v11, v13}, Loea;-><init>(Ljava/lang/String;Lwyx;)V

    .line 550
    .line 551
    .line 552
    invoke-virtual {v9, v12}, Lwys;->h(Ljava/lang/Object;)V

    .line 553
    .line 554
    .line 555
    goto :goto_7

    .line 556
    :cond_7
    invoke-interface {v11}, Ljava/util/List;->size()I

    .line 557
    .line 558
    .line 559
    move-result v12

    .line 560
    if-lt v12, v1, :cond_8

    .line 561
    .line 562
    new-instance v12, Loea;

    .line 563
    .line 564
    invoke-interface {v11, v4}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 565
    .line 566
    .line 567
    move-result-object v13

    .line 568
    check-cast v13, Ljava/lang/String;

    .line 569
    .line 570
    invoke-interface {v11}, Ljava/util/List;->size()I

    .line 571
    .line 572
    .line 573
    move-result v14

    .line 574
    invoke-interface {v11, v6, v14}, Ljava/util/List;->subList(II)Ljava/util/List;

    .line 575
    .line 576
    .line 577
    move-result-object v11

    .line 578
    invoke-static {v11}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 579
    .line 580
    .line 581
    move-result-object v11

    .line 582
    invoke-direct {v12, v13, v11}, Loea;-><init>(Ljava/lang/String;Lwyx;)V

    .line 583
    .line 584
    .line 585
    invoke-virtual {v9, v12}, Lwys;->h(Ljava/lang/Object;)V
    :try_end_9
    .catchall {:try_start_9 .. :try_end_9} :catchall_6

    .line 586
    .line 587
    .line 588
    :cond_8
    :goto_7
    goto :goto_6

    .line 589
    :cond_9
    :try_start_a
    invoke-virtual {v8}, Ljava/io/BufferedReader;->close()V
    :try_end_a
    .catchall {:try_start_a .. :try_end_a} :catchall_8

    .line 590
    .line 591
    .line 592
    :try_start_b
    invoke-virtual {v10}, Ljava/io/InputStreamReader;->close()V
    :try_end_b
    .catch Ljava/io/IOException; {:try_start_b .. :try_end_b} :catch_1

    .line 593
    .line 594
    .line 595
    invoke-virtual {v9}, Lwys;->g()Lwyx;

    .line 596
    .line 597
    .line 598
    move-result-object v8

    .line 599
    invoke-virtual {v2, v7, v8}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 600
    .line 601
    .line 602
    goto :goto_5

    .line 603
    :catchall_6
    move-exception v0

    .line 604
    move-object p0, v0

    .line 605
    :try_start_c
    invoke-virtual {v8}, Ljava/io/BufferedReader;->close()V
    :try_end_c
    .catchall {:try_start_c .. :try_end_c} :catchall_7

    .line 606
    .line 607
    .line 608
    goto :goto_8

    .line 609
    :catchall_7
    move-exception v0

    .line 610
    :try_start_d
    invoke-virtual {p0, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 611
    .line 612
    .line 613
    :goto_8
    throw p0
    :try_end_d
    .catchall {:try_start_d .. :try_end_d} :catchall_8

    .line 614
    :catchall_8
    move-exception v0

    .line 615
    move-object p0, v0

    .line 616
    :try_start_e
    invoke-virtual {v10}, Ljava/io/InputStreamReader;->close()V
    :try_end_e
    .catchall {:try_start_e .. :try_end_e} :catchall_9

    .line 617
    .line 618
    .line 619
    goto :goto_9

    .line 620
    :catchall_9
    move-exception v0

    .line 621
    :try_start_f
    invoke-virtual {p0, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 622
    .line 623
    .line 624
    :goto_9
    throw p0
    :try_end_f
    .catch Ljava/io/IOException; {:try_start_f .. :try_end_f} :catch_1

    .line 625
    :catch_1
    move-exception v0

    .line 626
    move-object p0, v0

    .line 627
    move-object v6, p0

    .line 628
    sget-object p0, Lodz;->a:Lxhg;

    .line 629
    .line 630
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 631
    .line 632
    .line 633
    move-result-object v0

    .line 634
    const-string v1, "Reading emoji list failed."

    .line 635
    .line 636
    const-string v2, "com/google/android/libraries/inputmethod/emoji/data/EmojiSetSupplier"

    .line 637
    .line 638
    const-string v3, "getDefaultEmojiVariantList"

    .line 639
    .line 640
    const/16 v4, 0x99

    .line 641
    .line 642
    const-string v5, "EmojiSetSupplier.java"

    .line 643
    .line 644
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 645
    .line 646
    .line 647
    sget-object v5, Lxei;->b:Lwze;

    .line 648
    .line 649
    return-object v5

    .line 650
    :cond_a
    invoke-virtual {v2, v6}, Lwza;->f(Z)Lwze;

    .line 651
    .line 652
    .line 653
    move-result-object v5

    .line 654
    return-object v5

    .line 655
    :pswitch_9
    iget-object p0, p0, Liuo;->a:Ljava/lang/Object;

    .line 656
    .line 657
    check-cast p0, Llcd;

    .line 658
    .line 659
    iget-object v0, p0, Llcd;->j:Ljava/util/Set;

    .line 660
    .line 661
    invoke-interface {v0}, Ljava/util/Set;->isEmpty()Z

    .line 662
    .line 663
    .line 664
    move-result v0

    .line 665
    if-eqz v0, :cond_13

    .line 666
    .line 667
    invoke-virtual {p0}, Llcd;->o()Z

    .line 668
    .line 669
    .line 670
    move-result v0

    .line 671
    if-eqz v0, :cond_13

    .line 672
    .line 673
    invoke-virtual {p0}, Llcd;->l()V

    .line 674
    .line 675
    .line 676
    return-object v5

    .line 677
    :pswitch_a
    iget-object p0, p0, Liuo;->a:Ljava/lang/Object;

    .line 678
    .line 679
    check-cast p0, Llbl;

    .line 680
    .line 681
    invoke-virtual {p0}, Llbl;->b()Llbt;

    .line 682
    .line 683
    .line 684
    move-result-object v5

    .line 685
    return-object v5

    .line 686
    :pswitch_b
    iget-object p0, p0, Liuo;->a:Ljava/lang/Object;

    .line 687
    .line 688
    check-cast p0, Lkik;

    .line 689
    .line 690
    iget-object v0, p0, Lkik;->d:Lskp;

    .line 691
    .line 692
    iget-object p0, p0, Lkik;->c:Landroid/content/Context;

    .line 693
    .line 694
    invoke-static {p0}, Lkiv;->b(Landroid/content/Context;)Ljava/io/File;

    .line 695
    .line 696
    .line 697
    move-result-object p0

    .line 698
    invoke-virtual {v0, p0, v5}, Lskp;->e(Ljava/io/File;Ljava/io/FileFilter;)Z

    .line 699
    .line 700
    .line 701
    move-result p0

    .line 702
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 703
    .line 704
    .line 705
    move-result-object v5

    .line 706
    return-object v5

    .line 707
    :pswitch_c
    iget-object p0, p0, Liuo;->a:Ljava/lang/Object;

    .line 708
    .line 709
    check-cast p0, Lket;

    .line 710
    .line 711
    iget-object p0, p0, Lket;->f:Landroid/content/Context;

    .line 712
    .line 713
    invoke-static {p0}, Lket;->a(Landroid/content/Context;)Lzbl;

    .line 714
    .line 715
    .line 716
    move-result-object v5

    .line 717
    return-object v5

    .line 718
    :pswitch_d
    iget-object p0, p0, Liuo;->a:Ljava/lang/Object;

    .line 719
    .line 720
    new-instance v5, Lzzx;

    .line 721
    .line 722
    check-cast p0, Ljvn;

    .line 723
    .line 724
    iget-object p0, p0, Ljvn;->b:Landroid/content/Context;

    .line 725
    .line 726
    invoke-direct {v5, p0}, Lzzx;-><init>(Landroid/content/Context;)V

    .line 727
    .line 728
    .line 729
    return-object v5

    .line 730
    :pswitch_e
    new-instance v5, Lnjw;

    .line 731
    .line 732
    new-instance v0, Lgod;

    .line 733
    .line 734
    invoke-direct {v0, v2}, Lgod;-><init>(I)V

    .line 735
    .line 736
    .line 737
    const-wide/16 v1, 0x0

    .line 738
    .line 739
    invoke-direct {v5, v0, v1, v2, v6}, Lnjw;-><init>(Lnjx;JZ)V

    .line 740
    .line 741
    .line 742
    iget-object p0, p0, Liuo;->a:Ljava/lang/Object;

    .line 743
    .line 744
    :try_start_10
    move-object v0, p0

    .line 745
    check-cast v0, Lcom/google/android/apps/inputmethod/libs/search/emojikitchenranker/EmojiKitchenRankerJni;

    .line 746
    .line 747
    iget-object v1, v0, Lcom/google/android/apps/inputmethod/libs/search/emojikitchenranker/EmojiKitchenRankerJni;->e:Ljava/lang/Object;

    .line 748
    .line 749
    monitor-enter v1
    :try_end_10
    .catchall {:try_start_10 .. :try_end_10} :catchall_b

    .line 750
    :try_start_11
    move-object v0, p0

    .line 751
    check-cast v0, Lcom/google/android/apps/inputmethod/libs/search/emojikitchenranker/EmojiKitchenRankerJni;

    .line 752
    .line 753
    iget-boolean v0, v0, Lcom/google/android/apps/inputmethod/libs/search/emojikitchenranker/EmojiKitchenRankerJni;->g:Z

    .line 754
    .line 755
    if-eqz v0, :cond_b

    .line 756
    .line 757
    monitor-exit v1

    .line 758
    return-object v5

    .line 759
    :cond_b
    monitor-exit v1
    :try_end_11
    .catchall {:try_start_11 .. :try_end_11} :catchall_a

    .line 760
    :try_start_12
    const-string v0, "emojikitchen-ranker-jni"

    .line 761
    .line 762
    invoke-static {v0, v4}, Lcom/google/android/libraries/inputmethod/nativelib/NativeLibHelper;->c(Ljava/lang/String;Z)Z

    .line 763
    .line 764
    .line 765
    move-result v0

    .line 766
    if-eqz v0, :cond_13

    .line 767
    .line 768
    sget-object v0, Lzat;->a:Lzat;

    .line 769
    .line 770
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 771
    .line 772
    .line 773
    move-result-object v0

    .line 774
    sget-object v1, Lziq;->a:Lziq;

    .line 775
    .line 776
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 777
    .line 778
    .line 779
    move-result-object v2

    .line 780
    move-object v3, p0

    .line 781
    check-cast v3, Lcom/google/android/apps/inputmethod/libs/search/emojikitchenranker/EmojiKitchenRankerJni;

    .line 782
    .line 783
    iget-object v3, v3, Lcom/google/android/apps/inputmethod/libs/search/emojikitchenranker/EmojiKitchenRankerJni;->b:Ljava/lang/String;

    .line 784
    .line 785
    invoke-virtual {v2}, Laawz;->O()V

    .line 786
    .line 787
    .line 788
    iget-object v4, v2, Laawz;->b:Laaxe;

    .line 789
    .line 790
    check-cast v4, Lziq;

    .line 791
    .line 792
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 793
    .line 794
    .line 795
    iget v7, v4, Lziq;->b:I

    .line 796
    .line 797
    or-int/2addr v7, v6

    .line 798
    iput v7, v4, Lziq;->b:I

    .line 799
    .line 800
    iput-object v3, v4, Lziq;->c:Ljava/lang/String;

    .line 801
    .line 802
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    .line 803
    .line 804
    .line 805
    move-result-object v2

    .line 806
    check-cast v2, Lziq;

    .line 807
    .line 808
    invoke-virtual {v0, v2}, Laawz;->bK(Lziq;)V

    .line 809
    .line 810
    .line 811
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 812
    .line 813
    .line 814
    move-result-object v1

    .line 815
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/search/emojikitchenranker/EmojiKitchenRankerJni;

    .line 816
    .line 817
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/libs/search/emojikitchenranker/EmojiKitchenRankerJni;->c:Ljava/lang/String;

    .line 818
    .line 819
    invoke-virtual {v1}, Laawz;->O()V

    .line 820
    .line 821
    .line 822
    iget-object v2, v1, Laawz;->b:Laaxe;

    .line 823
    .line 824
    check-cast v2, Lziq;

    .line 825
    .line 826
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 827
    .line 828
    .line 829
    iget v3, v2, Lziq;->b:I

    .line 830
    .line 831
    or-int/2addr v3, v6

    .line 832
    iput v3, v2, Lziq;->b:I

    .line 833
    .line 834
    iput-object p0, v2, Lziq;->c:Ljava/lang/String;

    .line 835
    .line 836
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 837
    .line 838
    .line 839
    move-result-object p0

    .line 840
    check-cast p0, Lziq;

    .line 841
    .line 842
    invoke-virtual {v0, p0}, Laawz;->bK(Lziq;)V

    .line 843
    .line 844
    .line 845
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 846
    .line 847
    .line 848
    move-result-object p0

    .line 849
    check-cast p0, Lzat;

    .line 850
    .line 851
    invoke-virtual {p0}, Laavp;->j()[B

    .line 852
    .line 853
    .line 854
    move-result-object p0

    .line 855
    invoke-static {p0}, Lcom/google/android/apps/inputmethod/libs/search/emojikitchenranker/EmojiKitchenRankerJni;->nativeLoadEngine([B)J

    .line 856
    .line 857
    .line 858
    move-result-wide v0

    .line 859
    invoke-virtual {v5, v0, v1}, Lnjw;->b(J)V
    :try_end_12
    .catchall {:try_start_12 .. :try_end_12} :catchall_b

    .line 860
    .line 861
    .line 862
    return-object v5

    .line 863
    :goto_a
    :try_start_13
    monitor-exit v1
    :try_end_13
    .catchall {:try_start_13 .. :try_end_13} :catchall_a

    .line 864
    :try_start_14
    throw p0
    :try_end_14
    .catchall {:try_start_14 .. :try_end_14} :catchall_b

    .line 865
    :catchall_a
    move-exception v0

    .line 866
    move-object p0, v0

    .line 867
    goto :goto_a

    .line 868
    :catchall_b
    move-exception v0

    .line 869
    move-object p0, v0

    .line 870
    invoke-virtual {v5}, Lnjw;->close()V

    .line 871
    .line 872
    .line 873
    throw p0

    .line 874
    :pswitch_f
    sget-object v0, Ljhl;->a:Lxhg;

    .line 875
    .line 876
    new-instance v0, Lwys;

    .line 877
    .line 878
    invoke-direct {v0, v3}, Lwym;-><init>(I)V

    .line 879
    .line 880
    .line 881
    :goto_b
    iget-object v1, p0, Liuo;->a:Ljava/lang/Object;

    .line 882
    .line 883
    check-cast v1, Lwyx;

    .line 884
    .line 885
    invoke-virtual {v1}, Lwyx;->size()I

    .line 886
    .line 887
    .line 888
    move-result v2

    .line 889
    if-ge v4, v2, :cond_c

    .line 890
    .line 891
    invoke-virtual {v1, v4}, Lwyx;->get(I)Ljava/lang/Object;

    .line 892
    .line 893
    .line 894
    move-result-object v1

    .line 895
    check-cast v1, Lorm;

    .line 896
    .line 897
    sget-object v2, Lxed;->a:Lwyx;

    .line 898
    .line 899
    invoke-virtual {v1, v2}, Lorm;->z(Ljava/lang/Object;)Ljava/lang/Object;

    .line 900
    .line 901
    .line 902
    move-result-object v1

    .line 903
    check-cast v1, Lwyx;

    .line 904
    .line 905
    invoke-static {v1}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 906
    .line 907
    .line 908
    move-result-object v1

    .line 909
    new-instance v2, Ljhb;

    .line 910
    .line 911
    const/16 v3, 0x9

    .line 912
    .line 913
    invoke-direct {v2, v3}, Ljhb;-><init>(I)V

    .line 914
    .line 915
    .line 916
    invoke-interface {v1, v2}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 917
    .line 918
    .line 919
    move-result-object v1

    .line 920
    new-instance v2, Ljhb;

    .line 921
    .line 922
    const/16 v3, 0xd

    .line 923
    .line 924
    invoke-direct {v2, v3}, Ljhb;-><init>(I)V

    .line 925
    .line 926
    .line 927
    invoke-interface {v1, v2}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 928
    .line 929
    .line 930
    move-result-object v1

    .line 931
    sget-object v2, Lwwd;->a:Lj$/util/stream/Collector;

    .line 932
    .line 933
    invoke-interface {v1, v2}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 934
    .line 935
    .line 936
    move-result-object v1

    .line 937
    check-cast v1, Ljava/lang/Iterable;

    .line 938
    .line 939
    invoke-virtual {v0, v1}, Lwys;->j(Ljava/lang/Iterable;)V

    .line 940
    .line 941
    .line 942
    add-int/lit8 v4, v4, 0x1

    .line 943
    .line 944
    goto :goto_b

    .line 945
    :cond_c
    invoke-virtual {v0}, Lwys;->g()Lwyx;

    .line 946
    .line 947
    .line 948
    move-result-object v5

    .line 949
    return-object v5

    .line 950
    :pswitch_10
    iget-object p0, p0, Liuo;->a:Ljava/lang/Object;

    .line 951
    .line 952
    sget-object v0, Ljhl;->a:Lxhg;

    .line 953
    .line 954
    invoke-static {p0}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 955
    .line 956
    .line 957
    move-result-object p0

    .line 958
    new-instance v0, Ljhb;

    .line 959
    .line 960
    const/4 v1, 0x3

    .line 961
    invoke-direct {v0, v1}, Ljhb;-><init>(I)V

    .line 962
    .line 963
    .line 964
    invoke-interface {p0, v0}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 965
    .line 966
    .line 967
    move-result-object p0

    .line 968
    new-instance v0, Ljhb;

    .line 969
    .line 970
    invoke-direct {v0, v2}, Ljhb;-><init>(I)V

    .line 971
    .line 972
    .line 973
    invoke-interface {p0, v0}, Lj$/util/stream/Stream;->flatMap(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 974
    .line 975
    .line 976
    move-result-object p0

    .line 977
    invoke-static {p0}, Ljhl;->j(Lj$/util/stream/Stream;)Lj$/util/stream/Stream;

    .line 978
    .line 979
    .line 980
    move-result-object p0

    .line 981
    sget-object v0, Lwwd;->a:Lj$/util/stream/Collector;

    .line 982
    .line 983
    invoke-interface {p0, v0}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 984
    .line 985
    .line 986
    move-result-object p0

    .line 987
    move-object v5, p0

    .line 988
    check-cast v5, Lwyx;

    .line 989
    .line 990
    return-object v5

    .line 991
    :pswitch_11
    new-instance v1, Lwys;

    .line 992
    .line 993
    invoke-direct {v1, v3}, Lwym;-><init>(I)V

    .line 994
    .line 995
    .line 996
    iget-object p0, p0, Liuo;->a:Ljava/lang/Object;

    .line 997
    .line 998
    invoke-interface {p0}, Ljava/util/List;->size()I

    .line 999
    .line 1000
    .line 1001
    move-result v2

    .line 1002
    move v3, v4

    .line 1003
    move-object v6, v5

    .line 1004
    :goto_c
    if-ge v4, v2, :cond_10

    .line 1005
    .line 1006
    invoke-interface {p0, v4}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 1007
    .line 1008
    .line 1009
    move-result-object v0

    .line 1010
    check-cast v0, Lorm;

    .line 1011
    .line 1012
    sget-object v7, Lxed;->a:Lwyx;

    .line 1013
    .line 1014
    :try_start_15
    invoke-static {v0}, Lxku;->as(Ljava/util/concurrent/Future;)Ljava/lang/Object;

    .line 1015
    .line 1016
    .line 1017
    move-result-object v0

    .line 1018
    check-cast v0, Lwyx;
    :try_end_15
    .catch Ljava/util/concurrent/ExecutionException; {:try_start_15 .. :try_end_15} :catch_2

    .line 1019
    .line 1020
    if-eqz v0, :cond_f

    .line 1021
    .line 1022
    move-object v7, v0

    .line 1023
    goto :goto_d

    .line 1024
    :catch_2
    move-exception v0

    .line 1025
    add-int/lit8 v3, v3, 0x1

    .line 1026
    .line 1027
    if-nez v6, :cond_e

    .line 1028
    .line 1029
    invoke-virtual {v0}, Ljava/util/concurrent/ExecutionException;->getCause()Ljava/lang/Throwable;

    .line 1030
    .line 1031
    .line 1032
    move-result-object v0

    .line 1033
    instance-of v6, v0, Ljey;

    .line 1034
    .line 1035
    if-eqz v6, :cond_d

    .line 1036
    .line 1037
    check-cast v0, Ljey;

    .line 1038
    .line 1039
    move-object v6, v0

    .line 1040
    goto :goto_d

    .line 1041
    :cond_d
    move-object v6, v5

    .line 1042
    goto :goto_d

    .line 1043
    :cond_e
    invoke-virtual {v0}, Ljava/util/concurrent/ExecutionException;->getCause()Ljava/lang/Throwable;

    .line 1044
    .line 1045
    .line 1046
    move-result-object v8

    .line 1047
    if-eqz v8, :cond_f

    .line 1048
    .line 1049
    invoke-virtual {v0}, Ljava/util/concurrent/ExecutionException;->getCause()Ljava/lang/Throwable;

    .line 1050
    .line 1051
    .line 1052
    move-result-object v0

    .line 1053
    invoke-virtual {v6, v0}, Ljava/lang/Exception;->addSuppressed(Ljava/lang/Throwable;)V

    .line 1054
    .line 1055
    .line 1056
    :cond_f
    :goto_d
    invoke-virtual {v1, v7}, Lwys;->j(Ljava/lang/Iterable;)V

    .line 1057
    .line 1058
    .line 1059
    add-int/lit8 v4, v4, 0x1

    .line 1060
    .line 1061
    goto :goto_c

    .line 1062
    :cond_10
    check-cast p0, Lwyx;

    .line 1063
    .line 1064
    invoke-virtual {p0}, Lwyx;->size()I

    .line 1065
    .line 1066
    .line 1067
    move-result p0

    .line 1068
    if-ne v3, p0, :cond_11

    .line 1069
    .line 1070
    if-eqz v6, :cond_11

    .line 1071
    .line 1072
    throw v6

    .line 1073
    :cond_11
    invoke-virtual {v1}, Lwys;->g()Lwyx;

    .line 1074
    .line 1075
    .line 1076
    move-result-object p0

    .line 1077
    invoke-static {p0}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 1078
    .line 1079
    .line 1080
    move-result-object p0

    .line 1081
    invoke-interface {p0}, Lj$/util/stream/Stream;->distinct()Lj$/util/stream/Stream;

    .line 1082
    .line 1083
    .line 1084
    move-result-object p0

    .line 1085
    sget-object v0, Lwwd;->a:Lj$/util/stream/Collector;

    .line 1086
    .line 1087
    invoke-interface {p0, v0}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 1088
    .line 1089
    .line 1090
    move-result-object p0

    .line 1091
    move-object v5, p0

    .line 1092
    check-cast v5, Lwyx;

    .line 1093
    .line 1094
    return-object v5

    .line 1095
    :pswitch_12
    iget-object p0, p0, Liuo;->a:Ljava/lang/Object;

    .line 1096
    .line 1097
    move-object v0, p0

    .line 1098
    check-cast v0, Litj;

    .line 1099
    .line 1100
    iget-object v2, v0, Litj;->b:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 1101
    .line 1102
    invoke-virtual {v2}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 1103
    .line 1104
    .line 1105
    move-result v2

    .line 1106
    if-eqz v2, :cond_13

    .line 1107
    .line 1108
    iget-object v2, v0, Litj;->f:Ljava/util/concurrent/atomic/AtomicReference;

    .line 1109
    .line 1110
    invoke-virtual {v2}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 1111
    .line 1112
    .line 1113
    move-result-object v2

    .line 1114
    check-cast v2, Lpfx;

    .line 1115
    .line 1116
    if-eqz v2, :cond_13

    .line 1117
    .line 1118
    iget-object v3, v0, Litj;->j:Labso;

    .line 1119
    .line 1120
    invoke-interface {v3}, Labso;->get()Ljava/lang/Object;

    .line 1121
    .line 1122
    .line 1123
    move-result-object v4

    .line 1124
    check-cast v4, Lcom/google/android/apps/inputmethod/libs/nga/impl/corrections/CorrectionsControllerNative;

    .line 1125
    .line 1126
    iget-object v7, v0, Litj;->d:Ljava/util/concurrent/atomic/AtomicReference;

    .line 1127
    .line 1128
    sget-object v8, Labna;->f:Labna;

    .line 1129
    .line 1130
    invoke-virtual {v7}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 1131
    .line 1132
    .line 1133
    move-result-object v9

    .line 1134
    check-cast v9, Ljava/lang/String;

    .line 1135
    .line 1136
    invoke-static {v2, v8, v9}, Litj;->h(Lpfx;Labna;Ljava/lang/String;)Labnb;

    .line 1137
    .line 1138
    .line 1139
    move-result-object v8

    .line 1140
    invoke-virtual {v7}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 1141
    .line 1142
    .line 1143
    move-result-object v7

    .line 1144
    check-cast v7, Ljava/lang/String;

    .line 1145
    .line 1146
    invoke-virtual {v0, v7}, Litj;->e(Ljava/lang/String;)Ljava/lang/String;

    .line 1147
    .line 1148
    .line 1149
    move-result-object v7

    .line 1150
    invoke-virtual {v4, v8, v7}, Lcom/google/android/apps/inputmethod/libs/nga/impl/corrections/CorrectionsControllerNative;->a(Labnb;Ljava/lang/String;)V

    .line 1151
    .line 1152
    .line 1153
    invoke-interface {v3}, Labso;->get()Ljava/lang/Object;

    .line 1154
    .line 1155
    .line 1156
    move-result-object v3

    .line 1157
    check-cast v3, Lcom/google/android/apps/inputmethod/libs/nga/impl/corrections/CorrectionsControllerNative;

    .line 1158
    .line 1159
    invoke-virtual {v2}, Lpfx;->e()I

    .line 1160
    .line 1161
    .line 1162
    move-result v3

    .line 1163
    invoke-virtual {v2}, Lpfx;->d()I

    .line 1164
    .line 1165
    .line 1166
    move-result v2

    .line 1167
    sget-object v4, Lcom/google/android/apps/inputmethod/libs/nga/impl/corrections/CorrectionsControllerNative;->b:Lwsj;

    .line 1168
    .line 1169
    invoke-interface {v4}, Lwsj;->get()Ljava/lang/Object;

    .line 1170
    .line 1171
    .line 1172
    move-result-object v4

    .line 1173
    check-cast v4, Ljava/lang/Boolean;

    .line 1174
    .line 1175
    invoke-virtual {v4}, Ljava/lang/Boolean;->booleanValue()Z

    .line 1176
    .line 1177
    .line 1178
    move-result v4

    .line 1179
    if-nez v4, :cond_12

    .line 1180
    .line 1181
    const-string v2, ""

    .line 1182
    .line 1183
    goto :goto_e

    .line 1184
    :cond_12
    invoke-static {v3, v2}, Lcom/google/android/apps/inputmethod/libs/nga/impl/corrections/CorrectionsControllerNative;->nativeGetSelectedText(II)Ljava/lang/String;

    .line 1185
    .line 1186
    .line 1187
    move-result-object v2

    .line 1188
    :goto_e
    sget-object v3, Labho;->a:Labho;

    .line 1189
    .line 1190
    invoke-virtual {v3}, Laaxe;->n()Laawz;

    .line 1191
    .line 1192
    .line 1193
    move-result-object v3

    .line 1194
    invoke-virtual {v3}, Laawz;->O()V

    .line 1195
    .line 1196
    .line 1197
    iget-object v4, v3, Laawz;->b:Laaxe;

    .line 1198
    .line 1199
    check-cast v4, Labho;

    .line 1200
    .line 1201
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1202
    .line 1203
    .line 1204
    iget v7, v4, Labho;->b:I

    .line 1205
    .line 1206
    or-int/2addr v7, v1

    .line 1207
    iput v7, v4, Labho;->b:I

    .line 1208
    .line 1209
    iput-object v2, v4, Labho;->d:Ljava/lang/String;

    .line 1210
    .line 1211
    iget-object v1, v0, Litj;->h:Landroid/content/Context;

    .line 1212
    .line 1213
    iget-object v2, v0, Litj;->c:Ljava/util/concurrent/atomic/AtomicReference;

    .line 1214
    .line 1215
    invoke-virtual {v2}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 1216
    .line 1217
    .line 1218
    move-result-object v2

    .line 1219
    check-cast v2, Ljava/lang/String;

    .line 1220
    .line 1221
    invoke-static {v1, v2}, Litj;->d(Landroid/content/Context;Ljava/lang/String;)Labmu;

    .line 1222
    .line 1223
    .line 1224
    move-result-object v1

    .line 1225
    invoke-virtual {v3}, Laawz;->O()V

    .line 1226
    .line 1227
    .line 1228
    iget-object v2, v3, Laawz;->b:Laaxe;

    .line 1229
    .line 1230
    check-cast v2, Labho;

    .line 1231
    .line 1232
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1233
    .line 1234
    .line 1235
    iput-object v1, v2, Labho;->c:Labmu;

    .line 1236
    .line 1237
    iget v1, v2, Labho;->b:I

    .line 1238
    .line 1239
    or-int/2addr v1, v6

    .line 1240
    iput v1, v2, Labho;->b:I

    .line 1241
    .line 1242
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    .line 1243
    .line 1244
    .line 1245
    move-result-object v1

    .line 1246
    check-cast v1, Labho;

    .line 1247
    .line 1248
    new-instance v2, Liov;

    .line 1249
    .line 1250
    const/16 v3, 0xc

    .line 1251
    .line 1252
    invoke-direct {v2, p0, v1, v3}, Liov;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 1253
    .line 1254
    .line 1255
    const-string p0, "shareTextSelection"

    .line 1256
    .line 1257
    invoke-virtual {v0, p0, v2}, Litj;->f(Ljava/lang/String;Ljava/lang/Runnable;)V

    .line 1258
    .line 1259
    .line 1260
    goto :goto_f

    .line 1261
    :pswitch_13
    iget-object p0, p0, Liuo;->a:Ljava/lang/Object;

    .line 1262
    .line 1263
    check-cast p0, Liur;

    .line 1264
    .line 1265
    invoke-virtual {p0}, Liur;->p()V

    .line 1266
    .line 1267
    .line 1268
    :cond_13
    :goto_f
    return-object v5

    .line 1269
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_13
        :pswitch_12
        :pswitch_11
        :pswitch_10
        :pswitch_f
        :pswitch_e
        :pswitch_d
        :pswitch_c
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
