.class public final synthetic Luba;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lyah;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;

.field public final synthetic b:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p3, p0, Luba;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Luba;->a:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Luba;->b:Ljava/lang/Object;

    .line 9
    .line 10
    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V
    .locals 0

    .line 11
    iput p3, p0, Luba;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Luba;->b:Ljava/lang/Object;

    iput-object p2, p0, Luba;->a:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)Lycb;
    .locals 14

    .line 1
    iget v0, p0, Luba;->$cid:I

    .line 2
    .line 3
    const/16 v1, 0x9

    .line 4
    .line 5
    const-string v2, "SharedFileManager"

    .line 6
    .line 7
    const/4 v3, 0x4

    .line 8
    const/4 v4, 0x0

    .line 9
    const/4 v5, 0x1

    .line 10
    packed-switch v0, :pswitch_data_0

    .line 11
    .line 12
    .line 13
    check-cast p1, Ljava/lang/Void;

    .line 14
    .line 15
    iget-object p1, p0, Luba;->a:Ljava/lang/Object;

    .line 16
    .line 17
    check-cast p1, Lvfj;

    .line 18
    .line 19
    iget-object v0, p1, Lvfj;->d:Lwsj;

    .line 20
    .line 21
    invoke-interface {v0}, Lwsj;->get()Ljava/lang/Object;

    .line 22
    .line 23
    .line 24
    move-result-object v0

    .line 25
    check-cast v0, Lucg;

    .line 26
    .line 27
    iget-object p0, p0, Luba;->b:Ljava/lang/Object;

    .line 28
    .line 29
    new-instance v1, Lvfi;

    .line 30
    .line 31
    check-cast p0, Lvfk;

    .line 32
    .line 33
    invoke-direct {v1, p1, p0}, Lvfi;-><init>(Lvfj;Lvfk;)V

    .line 34
    .line 35
    .line 36
    invoke-virtual {v0, v1}, Lucg;->m(Lvfi;)Lycb;

    .line 37
    .line 38
    .line 39
    move-result-object p0

    .line 40
    return-object p0

    .line 41
    :pswitch_0
    check-cast p1, Ljava/lang/Void;

    .line 42
    .line 43
    sget p1, Lvfg;->a:I

    .line 44
    .line 45
    new-instance p1, Lwys;

    .line 46
    .line 47
    invoke-direct {p1, v3}, Lwym;-><init>(I)V

    .line 48
    .line 49
    .line 50
    iget-object v0, p0, Luba;->a:Ljava/lang/Object;

    .line 51
    .line 52
    check-cast v0, Lvcz;

    .line 53
    .line 54
    iget-object v0, v0, Lvcz;->c:Landroid/content/Context;

    .line 55
    .line 56
    invoke-virtual {p1, v0}, Lwys;->h(Ljava/lang/Object;)V

    .line 57
    .line 58
    .line 59
    sget v1, Lmpr;->a:I

    .line 60
    .line 61
    invoke-static {v0}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/content/Context;)Z

    .line 62
    .line 63
    .line 64
    move-result v1

    .line 65
    if-nez v1, :cond_0

    .line 66
    .line 67
    invoke-static {v0}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/content/Context;)Landroid/content/Context;

    .line 68
    .line 69
    .line 70
    move-result-object v0

    .line 71
    :cond_0
    invoke-virtual {p1, v0}, Lwys;->h(Ljava/lang/Object;)V

    .line 72
    .line 73
    .line 74
    invoke-virtual {p1}, Lwys;->g()Lwyx;

    .line 75
    .line 76
    .line 77
    move-result-object p1

    .line 78
    move-object v0, p1

    .line 79
    check-cast v0, Lxed;

    .line 80
    .line 81
    iget v0, v0, Lxed;->d:I

    .line 82
    .line 83
    :goto_0
    if-ge v4, v0, :cond_2

    .line 84
    .line 85
    iget-object v1, p0, Luba;->b:Ljava/lang/Object;

    .line 86
    .line 87
    invoke-interface {p1, v4}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 88
    .line 89
    .line 90
    move-result-object v2

    .line 91
    check-cast v2, Landroid/content/Context;

    .line 92
    .line 93
    new-instance v3, Ljava/io/File;

    .line 94
    .line 95
    invoke-virtual {v2}, Landroid/content/Context;->getFilesDir()Ljava/io/File;

    .line 96
    .line 97
    .line 98
    move-result-object v2

    .line 99
    invoke-static {v2}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 100
    .line 101
    .line 102
    move-result-object v2

    .line 103
    new-instance v6, Ljava/lang/StringBuilder;

    .line 104
    .line 105
    invoke-direct {v6}, Ljava/lang/StringBuilder;-><init>()V

    .line 106
    .line 107
    .line 108
    invoke-virtual {v6, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 109
    .line 110
    .line 111
    const-string v2, "/phenotype/shared/"

    .line 112
    .line 113
    invoke-virtual {v6, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 114
    .line 115
    .line 116
    check-cast v1, Ljava/lang/String;

    .line 117
    .line 118
    invoke-virtual {v6, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 119
    .line 120
    .line 121
    invoke-virtual {v6}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 122
    .line 123
    .line 124
    move-result-object v1

    .line 125
    invoke-direct {v3, v1}, Ljava/io/File;-><init>(Ljava/lang/String;)V

    .line 126
    .line 127
    .line 128
    const-string v1, "PhenotypeAccountStore"

    .line 129
    .line 130
    const-string v2, "Removing snapshots for removed user"

    .line 131
    .line 132
    invoke-static {v1, v2}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I

    .line 133
    .line 134
    .line 135
    invoke-virtual {v3}, Ljava/io/File;->exists()Z

    .line 136
    .line 137
    .line 138
    move-result v1

    .line 139
    if-eqz v1, :cond_1

    .line 140
    .line 141
    invoke-static {v3}, Lvfg;->a(Ljava/io/File;)Z

    .line 142
    .line 143
    .line 144
    move-result v1

    .line 145
    move v5, v1

    .line 146
    :cond_1
    add-int/lit8 v4, v4, 0x1

    .line 147
    .line 148
    goto :goto_0

    .line 149
    :cond_2
    if-eqz v5, :cond_3

    .line 150
    .line 151
    sget-object p0, Lybx;->a:Lycb;

    .line 152
    .line 153
    return-object p0

    .line 154
    :cond_3
    new-instance p0, Ljava/io/IOException;

    .line 155
    .line 156
    const-string p1, "Unable to remove snapshots for removed user"

    .line 157
    .line 158
    invoke-direct {p0, p1}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 159
    .line 160
    .line 161
    invoke-static {p0}, Lxku;->ah(Ljava/lang/Throwable;)Lycb;

    .line 162
    .line 163
    .line 164
    move-result-object p0

    .line 165
    return-object p0

    .line 166
    :pswitch_1
    check-cast p1, Lvbz;

    .line 167
    .line 168
    invoke-virtual {p1}, Laaxe;->q()Laawz;

    .line 169
    .line 170
    .line 171
    move-result-object p1

    .line 172
    check-cast p1, Laaxb;

    .line 173
    .line 174
    invoke-virtual {p1}, Laawz;->O()V

    .line 175
    .line 176
    .line 177
    iget-object v0, p1, Laaxb;->b:Laaxe;

    .line 178
    .line 179
    check-cast v0, Lvbz;

    .line 180
    .line 181
    iget-object v1, p0, Luba;->b:Ljava/lang/Object;

    .line 182
    .line 183
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 184
    .line 185
    .line 186
    check-cast v1, Ladrf;

    .line 187
    .line 188
    iput-object v1, v0, Lvbz;->c:Ladrf;

    .line 189
    .line 190
    iget v1, v0, Lvbz;->b:I

    .line 191
    .line 192
    or-int/2addr v1, v5

    .line 193
    iput v1, v0, Lvbz;->b:I

    .line 194
    .line 195
    invoke-virtual {p1}, Laawz;->J()Laaxe;

    .line 196
    .line 197
    .line 198
    move-result-object p1

    .line 199
    check-cast p1, Lvbz;

    .line 200
    .line 201
    iget-object p0, p0, Luba;->a:Ljava/lang/Object;

    .line 202
    .line 203
    check-cast p0, Lvql;

    .line 204
    .line 205
    iget-object v0, p0, Lvql;->b:Ljava/lang/Object;

    .line 206
    .line 207
    iget-object p0, p0, Lvql;->d:Ljava/lang/Object;

    .line 208
    .line 209
    check-cast p0, Lcom/google/android/libraries/performance/primes/transmitter/clearcut/ClearcutMetricSnapshotTransmitter;

    .line 210
    .line 211
    check-cast v0, Landroid/content/Context;

    .line 212
    .line 213
    invoke-virtual {p0, v0, p1}, Lcom/google/android/libraries/performance/primes/transmitter/clearcut/ClearcutMetricSnapshotTransmitter;->a(Landroid/content/Context;Lvbz;)Lycb;

    .line 214
    .line 215
    .line 216
    move-result-object p0

    .line 217
    return-object p0

    .line 218
    :pswitch_2
    check-cast p1, Lwrk;

    .line 219
    .line 220
    invoke-virtual {p1}, Lwrk;->f()Z

    .line 221
    .line 222
    .line 223
    move-result v0

    .line 224
    if-eqz v0, :cond_4

    .line 225
    .line 226
    iget-object v0, p0, Luba;->a:Ljava/lang/Object;

    .line 227
    .line 228
    iget-object p0, p0, Luba;->b:Ljava/lang/Object;

    .line 229
    .line 230
    sget v1, Lucy;->a:I

    .line 231
    .line 232
    invoke-virtual {p1}, Lwrk;->b()Ljava/lang/Object;

    .line 233
    .line 234
    .line 235
    move-result-object p1

    .line 236
    check-cast p1, Lycb;

    .line 237
    .line 238
    invoke-interface {p1, v5}, Lycb;->cancel(Z)Z

    .line 239
    .line 240
    .line 241
    check-cast p0, Lucv;

    .line 242
    .line 243
    check-cast v0, Landroid/net/Uri;

    .line 244
    .line 245
    invoke-virtual {p0, v0}, Lucv;->b(Landroid/net/Uri;)Lycb;

    .line 246
    .line 247
    .line 248
    move-result-object p0

    .line 249
    return-object p0

    .line 250
    :cond_4
    const-string p0, "%s: stopDownloading on non-existent download"

    .line 251
    .line 252
    const-string p1, "MddFileDownloader"

    .line 253
    .line 254
    invoke-static {p0, p1}, Lucy;->g(Ljava/lang/String;Ljava/lang/Object;)V

    .line 255
    .line 256
    .line 257
    sget-object p0, Lybx;->a:Lycb;

    .line 258
    .line 259
    return-object p0

    .line 260
    :pswitch_3
    check-cast p1, Ljava/lang/Void;

    .line 261
    .line 262
    iget-object p1, p0, Luba;->b:Ljava/lang/Object;

    .line 263
    .line 264
    check-cast p1, Lucq;

    .line 265
    .line 266
    iget-object v0, p1, Lucq;->c:Ltxn;

    .line 267
    .line 268
    iget-object v1, v0, Ltxn;->g:Ljava/lang/String;

    .line 269
    .line 270
    iget-object v2, p1, Lucq;->m:Lysr;

    .line 271
    .line 272
    iget-object p0, p0, Luba;->a:Ljava/lang/Object;

    .line 273
    .line 274
    move-object v3, p0

    .line 275
    check-cast v3, Landroid/net/Uri;

    .line 276
    .line 277
    invoke-static {v2, v3, v1}, Lucs;->e(Lysr;Landroid/net/Uri;Ljava/lang/String;)Z

    .line 278
    .line 279
    .line 280
    move-result v1

    .line 281
    if-nez v1, :cond_5

    .line 282
    .line 283
    const-string p1, "%s: Final file checksum verification failed. %s."

    .line 284
    .line 285
    const-string v0, "DeltaFileDownloaderCallbackImpl"

    .line 286
    .line 287
    invoke-static {p1, v0, p0}, Lucy;->c(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 288
    .line 289
    .line 290
    invoke-static {}, Ltxe;->a()Ltxc;

    .line 291
    .line 292
    .line 293
    move-result-object p0

    .line 294
    sget-object p1, Ltxd;->F:Ltxd;

    .line 295
    .line 296
    iput-object p1, p0, Ltxc;->a:Ltxd;

    .line 297
    .line 298
    invoke-virtual {p0}, Ltxc;->a()Ltxe;

    .line 299
    .line 300
    .line 301
    move-result-object p0

    .line 302
    invoke-static {p0}, Lxku;->ah(Ljava/lang/Throwable;)Lycb;

    .line 303
    .line 304
    .line 305
    move-result-object p0

    .line 306
    return-object p0

    .line 307
    :cond_5
    iget p0, p1, Lucq;->l:I

    .line 308
    .line 309
    iget-object v1, p1, Lucq;->b:Lubx;

    .line 310
    .line 311
    iget-object p1, p1, Lucq;->k:Ljava/util/concurrent/Executor;

    .line 312
    .line 313
    sget-object v2, Ltxw;->e:Ltxw;

    .line 314
    .line 315
    invoke-static {v2, v0, p0, v1, p1}, Lucr;->c(Ltxw;Ltxn;ILubx;Ljava/util/concurrent/Executor;)Lycb;

    .line 316
    .line 317
    .line 318
    move-result-object p0

    .line 319
    return-object p0

    .line 320
    :pswitch_4
    check-cast p1, Ljava/util/List;

    .line 321
    .line 322
    sget-object v0, Lybx;->a:Lycb;

    .line 323
    .line 324
    invoke-interface {p1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 325
    .line 326
    .line 327
    move-result-object p1

    .line 328
    :goto_1
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 329
    .line 330
    .line 331
    move-result v1

    .line 332
    if-eqz v1, :cond_11

    .line 333
    .line 334
    iget-object v1, p0, Luba;->b:Ljava/lang/Object;

    .line 335
    .line 336
    iget-object v2, p0, Luba;->a:Ljava/lang/Object;

    .line 337
    .line 338
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 339
    .line 340
    .line 341
    move-result-object v3

    .line 342
    check-cast v3, Ltya;

    .line 343
    .line 344
    new-instance v4, Luaw;

    .line 345
    .line 346
    const/16 v5, 0x8

    .line 347
    .line 348
    invoke-direct {v4, v2, v3, v1, v5}, Luaw;-><init>(Ljava/lang/Object;Laaxe;Ljava/lang/Object;I)V

    .line 349
    .line 350
    .line 351
    check-cast v2, Lubv;

    .line 352
    .line 353
    iget-object v1, v2, Lubv;->i:Ljava/lang/Object;

    .line 354
    .line 355
    invoke-static {v0, v4, v1}, Lwcs;->I(Lycb;Lyah;Ljava/util/concurrent/Executor;)Lycb;

    .line 356
    .line 357
    .line 358
    move-result-object v0

    .line 359
    goto :goto_1

    .line 360
    :pswitch_5
    check-cast p1, Lwze;

    .line 361
    .line 362
    new-instance v0, Lwza;

    .line 363
    .line 364
    invoke-direct {v0, v3}, Lwza;-><init>(I)V

    .line 365
    .line 366
    .line 367
    iget-object v1, p0, Luba;->b:Ljava/lang/Object;

    .line 368
    .line 369
    check-cast v1, Lxaf;

    .line 370
    .line 371
    invoke-virtual {v1}, Lxaf;->k()Lxfo;

    .line 372
    .line 373
    .line 374
    move-result-object v1

    .line 375
    :goto_2
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 376
    .line 377
    .line 378
    move-result v3

    .line 379
    if-eqz v3, :cond_9

    .line 380
    .line 381
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 382
    .line 383
    .line 384
    move-result-object v3

    .line 385
    check-cast v3, Ltya;

    .line 386
    .line 387
    invoke-virtual {p1, v3}, Lwze;->containsKey(Ljava/lang/Object;)Z

    .line 388
    .line 389
    .line 390
    move-result v6

    .line 391
    if-nez v6, :cond_6

    .line 392
    .line 393
    const-string p0, "%s: getOnDeviceUris called on file that doesn\'t exist. Key = %s!"

    .line 394
    .line 395
    invoke-static {p0, v2, v3}, Lucy;->c(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 396
    .line 397
    .line 398
    new-instance p0, Lubw;

    .line 399
    .line 400
    invoke-direct {p0}, Lubw;-><init>()V

    .line 401
    .line 402
    .line 403
    new-instance p1, Lyco;

    .line 404
    .line 405
    invoke-direct {p1, p0}, Lyco;-><init>(Ljava/lang/Throwable;)V

    .line 406
    .line 407
    .line 408
    goto/16 :goto_4

    .line 409
    .line 410
    :cond_6
    iget-object v6, p0, Luba;->a:Ljava/lang/Object;

    .line 411
    .line 412
    invoke-virtual {p1, v3}, Lwze;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 413
    .line 414
    .line 415
    move-result-object v7

    .line 416
    check-cast v7, Ltyb;

    .line 417
    .line 418
    iget v8, v3, Ltya;->f:I

    .line 419
    .line 420
    invoke-static {v8}, La;->at(I)I

    .line 421
    .line 422
    .line 423
    move-result v8

    .line 424
    if-nez v8, :cond_7

    .line 425
    .line 426
    move v9, v5

    .line 427
    goto :goto_3

    .line 428
    :cond_7
    move v9, v8

    .line 429
    :goto_3
    check-cast v6, Lubv;

    .line 430
    .line 431
    iget-object v8, v6, Lubv;->a:Ljava/lang/Object;

    .line 432
    .line 433
    iget-object v10, v7, Ltyb;->c:Ljava/lang/String;

    .line 434
    .line 435
    iget-object v11, v7, Ltyb;->g:Ljava/lang/String;

    .line 436
    .line 437
    iget-object v6, v6, Lubv;->h:Ljava/lang/Object;

    .line 438
    .line 439
    iget-boolean v13, v7, Ltyb;->e:Z

    .line 440
    .line 441
    move-object v12, v6

    .line 442
    check-cast v12, Lwrk;

    .line 443
    .line 444
    check-cast v8, Landroid/content/Context;

    .line 445
    .line 446
    invoke-static/range {v8 .. v13}, Lvki;->ai(Landroid/content/Context;ILjava/lang/String;Ljava/lang/String;Lwrk;Z)Landroid/net/Uri;

    .line 447
    .line 448
    .line 449
    move-result-object v6

    .line 450
    if-eqz v6, :cond_8

    .line 451
    .line 452
    invoke-virtual {v0, v3, v6}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 453
    .line 454
    .line 455
    :cond_8
    goto :goto_2

    .line 456
    :cond_9
    invoke-virtual {v0, v4}, Lwza;->f(Z)Lwze;

    .line 457
    .line 458
    .line 459
    move-result-object p0

    .line 460
    new-instance p1, Lybx;

    .line 461
    .line 462
    invoke-direct {p1, p0}, Lybx;-><init>(Ljava/lang/Object;)V

    .line 463
    .line 464
    .line 465
    goto/16 :goto_4

    .line 466
    .line 467
    :pswitch_6
    check-cast p1, Ltyb;

    .line 468
    .line 469
    if-eqz p1, :cond_a

    .line 470
    .line 471
    sget-object p0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 472
    .line 473
    new-instance p1, Lybx;

    .line 474
    .line 475
    invoke-direct {p1, p0}, Lybx;-><init>(Ljava/lang/Object;)V

    .line 476
    .line 477
    .line 478
    goto/16 :goto_4

    .line 479
    .line 480
    :cond_a
    iget-object p1, p0, Luba;->a:Ljava/lang/Object;

    .line 481
    .line 482
    iget-object p0, p0, Luba;->b:Ljava/lang/Object;

    .line 483
    .line 484
    check-cast p0, Lubv;

    .line 485
    .line 486
    iget-object v0, p0, Lubv;->h:Ljava/lang/Object;

    .line 487
    .line 488
    const-string v1, "gms_icing_mdd_shared_file_manager_metadata"

    .line 489
    .line 490
    check-cast v0, Lwrk;

    .line 491
    .line 492
    invoke-static {v1, v0}, Lvki;->M(Ljava/lang/String;Lwrk;)Ljava/lang/String;

    .line 493
    .line 494
    .line 495
    move-result-object v0

    .line 496
    iget-object v1, p0, Lubv;->a:Ljava/lang/Object;

    .line 497
    .line 498
    check-cast v1, Landroid/content/Context;

    .line 499
    .line 500
    invoke-virtual {v1, v0, v4}, Landroid/content/Context;->getSharedPreferences(Ljava/lang/String;I)Landroid/content/SharedPreferences;

    .line 501
    .line 502
    .line 503
    move-result-object v0

    .line 504
    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    .line 505
    .line 506
    .line 507
    move-result-wide v3

    .line 508
    const-string v1, "next_file_name_v2"

    .line 509
    .line 510
    invoke-interface {v0, v1, v3, v4}, Landroid/content/SharedPreferences;->getLong(Ljava/lang/String;J)J

    .line 511
    .line 512
    .line 513
    move-result-wide v3

    .line 514
    invoke-interface {v0}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences$Editor;

    .line 515
    .line 516
    .line 517
    move-result-object v0

    .line 518
    const-wide/16 v6, 0x1

    .line 519
    .line 520
    add-long/2addr v6, v3

    .line 521
    invoke-interface {v0, v1, v6, v7}, Landroid/content/SharedPreferences$Editor;->putLong(Ljava/lang/String;J)Landroid/content/SharedPreferences$Editor;

    .line 522
    .line 523
    .line 524
    move-result-object v0

    .line 525
    invoke-interface {v0}, Landroid/content/SharedPreferences$Editor;->commit()Z

    .line 526
    .line 527
    .line 528
    move-result v0

    .line 529
    if-nez v0, :cond_b

    .line 530
    .line 531
    const-string p0, "%s: Unable to update file name %s"

    .line 532
    .line 533
    invoke-static {p0, v2, p1}, Lucy;->c(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 534
    .line 535
    .line 536
    sget-object p0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 537
    .line 538
    new-instance p1, Lybx;

    .line 539
    .line 540
    invoke-direct {p1, p0}, Lybx;-><init>(Ljava/lang/Object;)V

    .line 541
    .line 542
    .line 543
    goto :goto_4

    .line 544
    :cond_b
    const-string v0, "datadownloadfile_"

    .line 545
    .line 546
    invoke-static {v3, v4, v0}, La;->co(JLjava/lang/String;)Ljava/lang/String;

    .line 547
    .line 548
    .line 549
    move-result-object v0

    .line 550
    sget-object v1, Ltyb;->a:Ltyb;

    .line 551
    .line 552
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 553
    .line 554
    .line 555
    move-result-object v1

    .line 556
    sget-object v2, Ltxw;->b:Ltxw;

    .line 557
    .line 558
    invoke-virtual {v1}, Laawz;->O()V

    .line 559
    .line 560
    .line 561
    iget-object v3, v1, Laawz;->b:Laaxe;

    .line 562
    .line 563
    check-cast v3, Ltyb;

    .line 564
    .line 565
    iget v2, v2, Ltxw;->h:I

    .line 566
    .line 567
    iput v2, v3, Ltyb;->d:I

    .line 568
    .line 569
    iget v2, v3, Ltyb;->b:I

    .line 570
    .line 571
    or-int/lit8 v2, v2, 0x2

    .line 572
    .line 573
    iput v2, v3, Ltyb;->b:I

    .line 574
    .line 575
    invoke-virtual {v1}, Laawz;->O()V

    .line 576
    .line 577
    .line 578
    iget-object v2, v1, Laawz;->b:Laaxe;

    .line 579
    .line 580
    check-cast v2, Ltyb;

    .line 581
    .line 582
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 583
    .line 584
    .line 585
    iget v3, v2, Ltyb;->b:I

    .line 586
    .line 587
    or-int/2addr v3, v5

    .line 588
    iput v3, v2, Ltyb;->b:I

    .line 589
    .line 590
    iput-object v0, v2, Ltyb;->c:Ljava/lang/String;

    .line 591
    .line 592
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 593
    .line 594
    .line 595
    move-result-object v0

    .line 596
    check-cast v0, Ltyb;

    .line 597
    .line 598
    iget-object v1, p0, Lubv;->b:Ljava/lang/Object;

    .line 599
    .line 600
    move-object v2, p1

    .line 601
    check-cast v2, Ltya;

    .line 602
    .line 603
    invoke-interface {v1, v2, v0}, Lubx;->h(Ltya;Ltyb;)Lycb;

    .line 604
    .line 605
    .line 606
    move-result-object v0

    .line 607
    new-instance v1, Lubi;

    .line 608
    .line 609
    const/4 v2, 0x6

    .line 610
    invoke-direct {v1, p1, v2}, Lubi;-><init>(Ljava/lang/Object;I)V

    .line 611
    .line 612
    .line 613
    iget-object p0, p0, Lubv;->i:Ljava/lang/Object;

    .line 614
    .line 615
    sget p1, Lwnx;->a:I

    .line 616
    .line 617
    invoke-static {}, Lwmz;->b()Lwnp;

    .line 618
    .line 619
    .line 620
    move-result-object p1

    .line 621
    new-instance v2, Lyaj;

    .line 622
    .line 623
    invoke-direct {v2, p1, v1, v5}, Lyaj;-><init>(Lwnp;Lyah;I)V

    .line 624
    .line 625
    .line 626
    sget p1, Lyab;->c:I

    .line 627
    .line 628
    new-instance p1, Lxzz;

    .line 629
    .line 630
    invoke-direct {p1, v0, v2}, Lxzz;-><init>(Lycb;Lyah;)V

    .line 631
    .line 632
    .line 633
    invoke-static {p0, p1}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 634
    .line 635
    .line 636
    move-result-object p0

    .line 637
    invoke-interface {v0, p1, p0}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 638
    .line 639
    .line 640
    goto :goto_4

    .line 641
    :pswitch_7
    check-cast p1, Ltyb;

    .line 642
    .line 643
    if-nez p1, :cond_c

    .line 644
    .line 645
    const-string p0, "%s: Unable to read sharedFile from shared preferences."

    .line 646
    .line 647
    invoke-static {p0, v2}, Lucy;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 648
    .line 649
    .line 650
    new-instance p0, Lubw;

    .line 651
    .line 652
    invoke-direct {p0}, Lubw;-><init>()V

    .line 653
    .line 654
    .line 655
    new-instance p1, Lyco;

    .line 656
    .line 657
    invoke-direct {p1, p0}, Lyco;-><init>(Ljava/lang/Throwable;)V

    .line 658
    .line 659
    .line 660
    :goto_4
    move-object p0, p1

    .line 661
    return-object p0

    .line 662
    :cond_c
    iget v0, p1, Ltyb;->d:I

    .line 663
    .line 664
    invoke-static {v0}, Ltxw;->b(I)Ltxw;

    .line 665
    .line 666
    .line 667
    move-result-object v0

    .line 668
    if-nez v0, :cond_d

    .line 669
    .line 670
    sget-object v0, Ltxw;->a:Ltxw;

    .line 671
    .line 672
    :cond_d
    sget-object v2, Ltxw;->e:Ltxw;

    .line 673
    .line 674
    if-eq v0, v2, :cond_12

    .line 675
    .line 676
    iget-object v0, p0, Luba;->a:Ljava/lang/Object;

    .line 677
    .line 678
    iget-object p0, p0, Luba;->b:Ljava/lang/Object;

    .line 679
    .line 680
    check-cast v0, Ltya;

    .line 681
    .line 682
    iget v2, v0, Ltya;->f:I

    .line 683
    .line 684
    invoke-static {v2}, La;->at(I)I

    .line 685
    .line 686
    .line 687
    move-result v2

    .line 688
    if-nez v2, :cond_e

    .line 689
    .line 690
    move v7, v5

    .line 691
    goto :goto_5

    .line 692
    :cond_e
    move v7, v2

    .line 693
    :goto_5
    check-cast p0, Lubv;

    .line 694
    .line 695
    iget-object v2, p0, Lubv;->a:Ljava/lang/Object;

    .line 696
    .line 697
    iget-object v8, p1, Ltyb;->c:Ljava/lang/String;

    .line 698
    .line 699
    iget-object v9, v0, Ltya;->e:Ljava/lang/String;

    .line 700
    .line 701
    iget-object v3, p0, Lubv;->h:Ljava/lang/Object;

    .line 702
    .line 703
    move-object v10, v3

    .line 704
    check-cast v10, Lwrk;

    .line 705
    .line 706
    move-object v6, v2

    .line 707
    check-cast v6, Landroid/content/Context;

    .line 708
    .line 709
    const/4 v11, 0x0

    .line 710
    invoke-static/range {v6 .. v11}, Lvki;->ai(Landroid/content/Context;ILjava/lang/String;Ljava/lang/String;Lwrk;Z)Landroid/net/Uri;

    .line 711
    .line 712
    .line 713
    move-result-object v2

    .line 714
    if-eqz v2, :cond_f

    .line 715
    .line 716
    iget-object v3, p0, Lubv;->c:Ljava/lang/Object;

    .line 717
    .line 718
    iget-object v4, v0, Ltya;->e:Ljava/lang/String;

    .line 719
    .line 720
    check-cast v3, Lucv;

    .line 721
    .line 722
    invoke-virtual {v3, v2}, Lucv;->d(Landroid/net/Uri;)V

    .line 723
    .line 724
    .line 725
    :cond_f
    iget v2, p1, Ltyb;->d:I

    .line 726
    .line 727
    invoke-static {v2}, Ltxw;->b(I)Ltxw;

    .line 728
    .line 729
    .line 730
    move-result-object v2

    .line 731
    if-nez v2, :cond_10

    .line 732
    .line 733
    sget-object v2, Ltxw;->a:Ltxw;

    .line 734
    .line 735
    :cond_10
    sget-object v3, Ltxw;->c:Ltxw;

    .line 736
    .line 737
    if-ne v2, v3, :cond_12

    .line 738
    .line 739
    iget-object v2, p0, Lubv;->b:Ljava/lang/Object;

    .line 740
    .line 741
    invoke-virtual {p1}, Laaxe;->q()Laawz;

    .line 742
    .line 743
    .line 744
    move-result-object p1

    .line 745
    sget-object v3, Ltxw;->b:Ltxw;

    .line 746
    .line 747
    invoke-virtual {p1}, Laawz;->O()V

    .line 748
    .line 749
    .line 750
    iget-object v4, p1, Laawz;->b:Laaxe;

    .line 751
    .line 752
    check-cast v4, Ltyb;

    .line 753
    .line 754
    iget v3, v3, Ltxw;->h:I

    .line 755
    .line 756
    iput v3, v4, Ltyb;->d:I

    .line 757
    .line 758
    iget v3, v4, Ltyb;->b:I

    .line 759
    .line 760
    or-int/lit8 v3, v3, 0x2

    .line 761
    .line 762
    iput v3, v4, Ltyb;->b:I

    .line 763
    .line 764
    invoke-virtual {p1}, Laawz;->J()Laaxe;

    .line 765
    .line 766
    .line 767
    move-result-object p1

    .line 768
    check-cast p1, Ltyb;

    .line 769
    .line 770
    invoke-interface {v2, v0, p1}, Lubx;->h(Ltya;Ltyb;)Lycb;

    .line 771
    .line 772
    .line 773
    move-result-object p1

    .line 774
    new-instance v0, Lsdc;

    .line 775
    .line 776
    invoke-direct {v0, v1}, Lsdc;-><init>(I)V

    .line 777
    .line 778
    .line 779
    iget-object p0, p0, Lubv;->i:Ljava/lang/Object;

    .line 780
    .line 781
    sget v1, Lwnx;->a:I

    .line 782
    .line 783
    invoke-static {}, Lwmz;->b()Lwnp;

    .line 784
    .line 785
    .line 786
    move-result-object v1

    .line 787
    new-instance v2, Lyaj;

    .line 788
    .line 789
    invoke-direct {v2, v1, v0, v5}, Lyaj;-><init>(Lwnp;Lyah;I)V

    .line 790
    .line 791
    .line 792
    sget v0, Lyab;->c:I

    .line 793
    .line 794
    new-instance v0, Lxzz;

    .line 795
    .line 796
    invoke-direct {v0, p1, v2}, Lxzz;-><init>(Lycb;Lyah;)V

    .line 797
    .line 798
    .line 799
    invoke-static {p0, v0}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 800
    .line 801
    .line 802
    move-result-object p0

    .line 803
    invoke-interface {p1, v0, p0}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 804
    .line 805
    .line 806
    :cond_11
    move-object p0, v0

    .line 807
    return-object p0

    .line 808
    :cond_12
    sget-object p0, Lybx;->a:Lycb;

    .line 809
    .line 810
    return-object p0

    .line 811
    :pswitch_8
    check-cast p1, Ljava/lang/Boolean;

    .line 812
    .line 813
    iget-object v0, p0, Luba;->a:Ljava/lang/Object;

    .line 814
    .line 815
    iget-object p0, p0, Luba;->b:Ljava/lang/Object;

    .line 816
    .line 817
    check-cast p0, Lubo;

    .line 818
    .line 819
    check-cast v0, Lubd;

    .line 820
    .line 821
    invoke-virtual {p0, v0}, Lubo;->i(Lubd;)V

    .line 822
    .line 823
    .line 824
    invoke-static {p1}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 825
    .line 826
    .line 827
    move-result-object p0

    .line 828
    return-object p0

    .line 829
    :pswitch_9
    check-cast p1, Ljava/lang/Exception;

    .line 830
    .line 831
    iget-object v0, p0, Luba;->a:Ljava/lang/Object;

    .line 832
    .line 833
    iget-object p0, p0, Luba;->b:Ljava/lang/Object;

    .line 834
    .line 835
    check-cast p0, Lubo;

    .line 836
    .line 837
    check-cast v0, Lubd;

    .line 838
    .line 839
    invoke-virtual {p0, v0}, Lubo;->i(Lubd;)V

    .line 840
    .line 841
    .line 842
    invoke-static {p1}, Lxku;->ah(Ljava/lang/Throwable;)Lycb;

    .line 843
    .line 844
    .line 845
    move-result-object p0

    .line 846
    return-object p0

    .line 847
    :pswitch_a
    check-cast p1, Ljava/lang/Void;

    .line 848
    .line 849
    iget-object p1, p0, Luba;->b:Ljava/lang/Object;

    .line 850
    .line 851
    move-object v0, p1

    .line 852
    check-cast v0, Ljava/io/PrintWriter;

    .line 853
    .line 854
    const-string v2, "==== MDD_FILE_GROUP_MANAGER ===="

    .line 855
    .line 856
    invoke-virtual {v0, v2}, Ljava/io/PrintWriter;->println(Ljava/lang/String;)V

    .line 857
    .line 858
    .line 859
    const-string v2, "MDD_FRESH_FILE_GROUPS:"

    .line 860
    .line 861
    invoke-virtual {v0, v2}, Ljava/io/PrintWriter;->println(Ljava/lang/String;)V

    .line 862
    .line 863
    .line 864
    iget-object p0, p0, Luba;->a:Ljava/lang/Object;

    .line 865
    .line 866
    move-object v0, p0

    .line 867
    check-cast v0, Lubk;

    .line 868
    .line 869
    iget-object v2, v0, Lubk;->m:Lubv;

    .line 870
    .line 871
    iget-object v3, v2, Lubv;->j:Ljava/lang/Object;

    .line 872
    .line 873
    invoke-interface {v3}, Luau;->c()Lycb;

    .line 874
    .line 875
    .line 876
    move-result-object v3

    .line 877
    new-instance v5, Lsnv;

    .line 878
    .line 879
    invoke-direct {v5, p1, v1}, Lsnv;-><init>(Ljava/lang/Object;I)V

    .line 880
    .line 881
    .line 882
    invoke-virtual {v2, v3, v5}, Lubv;->z(Lycb;Lyah;)Lycb;

    .line 883
    .line 884
    .line 885
    move-result-object v1

    .line 886
    new-instance v3, Lfyd;

    .line 887
    .line 888
    const/16 v5, 0x12

    .line 889
    .line 890
    invoke-direct {v3, v2, p1, v5}, Lfyd;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 891
    .line 892
    .line 893
    invoke-virtual {v2, v1, v3}, Lubv;->z(Lycb;Lyah;)Lycb;

    .line 894
    .line 895
    .line 896
    move-result-object v1

    .line 897
    new-instance v2, Lubf;

    .line 898
    .line 899
    invoke-direct {v2, p0, p1, v4}, Lubf;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 900
    .line 901
    .line 902
    iget-object p0, v0, Lubk;->g:Ljava/util/concurrent/Executor;

    .line 903
    .line 904
    invoke-static {v1, v2, p0}, Lwcs;->I(Lycb;Lyah;Ljava/util/concurrent/Executor;)Lycb;

    .line 905
    .line 906
    .line 907
    move-result-object p0

    .line 908
    return-object p0

    .line 909
    :pswitch_b
    check-cast p1, Ljava/lang/Void;

    .line 910
    .line 911
    iget-object p1, p0, Luba;->a:Ljava/lang/Object;

    .line 912
    .line 913
    check-cast p1, Lubk;

    .line 914
    .line 915
    iget-object v0, p1, Lubk;->i:Ltxg;

    .line 916
    .line 917
    invoke-interface {v0}, Ltxg;->F()V

    .line 918
    .line 919
    .line 920
    iget-object p1, p1, Lubk;->m:Lubv;

    .line 921
    .line 922
    iget-object p0, p0, Luba;->b:Ljava/lang/Object;

    .line 923
    .line 924
    iget-object v0, p1, Lubv;->j:Ljava/lang/Object;

    .line 925
    .line 926
    invoke-interface {v0}, Luau;->d()Lycb;

    .line 927
    .line 928
    .line 929
    move-result-object v0

    .line 930
    new-instance v1, Lfyd;

    .line 931
    .line 932
    const/16 v2, 0x13

    .line 933
    .line 934
    invoke-direct {v1, p1, p0, v2}, Lfyd;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 935
    .line 936
    .line 937
    invoke-static {v1}, Lwnx;->b(Lyah;)Lyah;

    .line 938
    .line 939
    .line 940
    move-result-object p0

    .line 941
    invoke-virtual {p1, v0, p0}, Lubv;->z(Lycb;Lyah;)Lycb;

    .line 942
    .line 943
    .line 944
    move-result-object p0

    .line 945
    return-object p0

    .line 946
    :pswitch_c
    check-cast p1, Ludg;

    .line 947
    .line 948
    iget-object v0, p0, Luba;->b:Ljava/lang/Object;

    .line 949
    .line 950
    iget-object p0, p0, Luba;->a:Ljava/lang/Object;

    .line 951
    .line 952
    check-cast p0, Lubb;

    .line 953
    .line 954
    check-cast v0, Ludg;

    .line 955
    .line 956
    invoke-virtual {p0, v0, p1}, Lubb;->i(Ludg;Ludg;)Lycb;

    .line 957
    .line 958
    .line 959
    move-result-object p0

    .line 960
    return-object p0

    .line 961
    :pswitch_d
    iget-object v0, p0, Luba;->a:Ljava/lang/Object;

    .line 962
    .line 963
    move-object v1, v0

    .line 964
    check-cast v1, Lubb;

    .line 965
    .line 966
    iget-object v2, v1, Lubb;->b:Lubo;

    .line 967
    .line 968
    check-cast p1, Ludg;

    .line 969
    .line 970
    invoke-virtual {v2}, Lubo;->c()Lycb;

    .line 971
    .line 972
    .line 973
    move-result-object v2

    .line 974
    invoke-virtual {v1, v2}, Lubb;->b(Lycb;)Lycb;

    .line 975
    .line 976
    .line 977
    move-result-object v2

    .line 978
    iget-object p0, p0, Luba;->b:Ljava/lang/Object;

    .line 979
    .line 980
    new-instance v4, Luaw;

    .line 981
    .line 982
    invoke-direct {v4, v0, p1, p0, v3}, Luaw;-><init>(Ljava/lang/Object;Ludg;Ljava/util/Comparator;I)V

    .line 983
    .line 984
    .line 985
    iget-object p0, v1, Lubb;->c:Ljava/util/concurrent/Executor;

    .line 986
    .line 987
    invoke-static {v2, v4, p0}, Lwcs;->I(Lycb;Lyah;Ljava/util/concurrent/Executor;)Lycb;

    .line 988
    .line 989
    .line 990
    move-result-object p0

    .line 991
    return-object p0

    .line 992
    :pswitch_e
    check-cast p1, Ludg;

    .line 993
    .line 994
    iget-object v0, p0, Luba;->b:Ljava/lang/Object;

    .line 995
    .line 996
    iget-object p0, p0, Luba;->a:Ljava/lang/Object;

    .line 997
    .line 998
    check-cast p0, Lubb;

    .line 999
    .line 1000
    check-cast v0, Ludg;

    .line 1001
    .line 1002
    invoke-virtual {p0, v0, p1}, Lubb;->i(Ludg;Ludg;)Lycb;

    .line 1003
    .line 1004
    .line 1005
    move-result-object p0

    .line 1006
    return-object p0

    .line 1007
    :pswitch_f
    iget-object v0, p0, Luba;->b:Ljava/lang/Object;

    .line 1008
    .line 1009
    move-object v1, v0

    .line 1010
    check-cast v1, Lubb;

    .line 1011
    .line 1012
    iget-object v2, v1, Lubb;->b:Lubo;

    .line 1013
    .line 1014
    check-cast p1, Ludg;

    .line 1015
    .line 1016
    iget-object p0, p0, Luba;->a:Ljava/lang/Object;

    .line 1017
    .line 1018
    check-cast p0, Ltya;

    .line 1019
    .line 1020
    invoke-virtual {v2, p0}, Lubo;->g(Ltya;)Lycb;

    .line 1021
    .line 1022
    .line 1023
    move-result-object p0

    .line 1024
    invoke-virtual {v1, p0}, Lubb;->b(Lycb;)Lycb;

    .line 1025
    .line 1026
    .line 1027
    move-result-object p0

    .line 1028
    new-instance v2, Luav;

    .line 1029
    .line 1030
    const/16 v3, 0x14

    .line 1031
    .line 1032
    invoke-direct {v2, v0, p1, v3}, Luav;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 1033
    .line 1034
    .line 1035
    iget-object p1, v1, Lubb;->c:Ljava/util/concurrent/Executor;

    .line 1036
    .line 1037
    invoke-static {p0, v2, p1}, Lwcs;->I(Lycb;Lyah;Ljava/util/concurrent/Executor;)Lycb;

    .line 1038
    .line 1039
    .line 1040
    move-result-object p0

    .line 1041
    return-object p0

    .line 1042
    :pswitch_10
    check-cast p1, Ludg;

    .line 1043
    .line 1044
    iget-object v0, p0, Luba;->b:Ljava/lang/Object;

    .line 1045
    .line 1046
    iget-object p0, p0, Luba;->a:Ljava/lang/Object;

    .line 1047
    .line 1048
    check-cast p0, Lubb;

    .line 1049
    .line 1050
    check-cast v0, Ludg;

    .line 1051
    .line 1052
    invoke-virtual {p0, v0, p1}, Lubb;->i(Ludg;Ludg;)Lycb;

    .line 1053
    .line 1054
    .line 1055
    move-result-object p0

    .line 1056
    return-object p0

    .line 1057
    :pswitch_11
    iget-object v0, p0, Luba;->a:Ljava/lang/Object;

    .line 1058
    .line 1059
    move-object v1, v0

    .line 1060
    check-cast v1, Lubb;

    .line 1061
    .line 1062
    iget-object v2, v1, Lubb;->b:Lubo;

    .line 1063
    .line 1064
    check-cast p1, Ludg;

    .line 1065
    .line 1066
    iget-object p0, p0, Luba;->b:Ljava/lang/Object;

    .line 1067
    .line 1068
    check-cast p0, Lxaf;

    .line 1069
    .line 1070
    invoke-virtual {v2, p0}, Lubo;->f(Lxaf;)Lycb;

    .line 1071
    .line 1072
    .line 1073
    move-result-object p0

    .line 1074
    invoke-virtual {v1, p0}, Lubb;->b(Lycb;)Lycb;

    .line 1075
    .line 1076
    .line 1077
    move-result-object p0

    .line 1078
    new-instance v2, Luba;

    .line 1079
    .line 1080
    const/4 v3, 0x7

    .line 1081
    invoke-direct {v2, v0, p1, v3}, Luba;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 1082
    .line 1083
    .line 1084
    iget-object p1, v1, Lubb;->c:Ljava/util/concurrent/Executor;

    .line 1085
    .line 1086
    invoke-static {p0, v2, p1}, Lwcs;->I(Lycb;Lyah;Ljava/util/concurrent/Executor;)Lycb;

    .line 1087
    .line 1088
    .line 1089
    move-result-object p0

    .line 1090
    goto :goto_7

    .line 1091
    :pswitch_12
    iget-object v0, p0, Luba;->b:Ljava/lang/Object;

    .line 1092
    .line 1093
    move-object v1, v0

    .line 1094
    check-cast v1, Lubb;

    .line 1095
    .line 1096
    iget-object v2, v1, Lubb;->b:Lubo;

    .line 1097
    .line 1098
    check-cast p1, Ludg;

    .line 1099
    .line 1100
    iget-object p0, p0, Luba;->a:Ljava/lang/Object;

    .line 1101
    .line 1102
    check-cast p0, Ltya;

    .line 1103
    .line 1104
    invoke-virtual {v2, p0}, Lubo;->e(Ltya;)Lycb;

    .line 1105
    .line 1106
    .line 1107
    move-result-object p0

    .line 1108
    invoke-virtual {v1, p0}, Lubb;->b(Lycb;)Lycb;

    .line 1109
    .line 1110
    .line 1111
    move-result-object p0

    .line 1112
    new-instance v2, Luba;

    .line 1113
    .line 1114
    const/4 v3, 0x5

    .line 1115
    invoke-direct {v2, v0, p1, v3}, Luba;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 1116
    .line 1117
    .line 1118
    iget-object p1, v1, Lubb;->c:Ljava/util/concurrent/Executor;

    .line 1119
    .line 1120
    invoke-static {p0, v2, p1}, Lwcs;->I(Lycb;Lyah;Ljava/util/concurrent/Executor;)Lycb;

    .line 1121
    .line 1122
    .line 1123
    move-result-object p0

    .line 1124
    goto :goto_7

    .line 1125
    :pswitch_13
    move-object v2, p1

    .line 1126
    check-cast v2, Ljava/util/List;

    .line 1127
    .line 1128
    new-instance v3, Ljava/util/ArrayList;

    .line 1129
    .line 1130
    invoke-direct {v3}, Ljava/util/ArrayList;-><init>()V

    .line 1131
    .line 1132
    .line 1133
    invoke-interface {v2}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 1134
    .line 1135
    .line 1136
    move-result-object p1

    .line 1137
    :goto_6
    iget-object v0, p0, Luba;->a:Ljava/lang/Object;

    .line 1138
    .line 1139
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 1140
    .line 1141
    .line 1142
    move-result v1

    .line 1143
    if-eqz v1, :cond_13

    .line 1144
    .line 1145
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 1146
    .line 1147
    .line 1148
    move-result-object v1

    .line 1149
    check-cast v1, Ltya;

    .line 1150
    .line 1151
    check-cast v0, Lubb;

    .line 1152
    .line 1153
    iget-object v0, v0, Lubb;->a:Lucb;

    .line 1154
    .line 1155
    invoke-virtual {v0, v1}, Lucb;->e(Ltya;)Lycb;

    .line 1156
    .line 1157
    .line 1158
    move-result-object v0

    .line 1159
    invoke-interface {v3, v0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 1160
    .line 1161
    .line 1162
    goto :goto_6

    .line 1163
    :cond_13
    iget-object p0, p0, Luba;->b:Ljava/lang/Object;

    .line 1164
    .line 1165
    invoke-static {v3}, Lvki;->J(Ljava/lang/Iterable;)Lucg;

    .line 1166
    .line 1167
    .line 1168
    move-result-object p1

    .line 1169
    move-object v1, v0

    .line 1170
    new-instance v0, Lrpr;

    .line 1171
    .line 1172
    move-object v4, p0

    .line 1173
    check-cast v4, Ljava/lang/Boolean;

    .line 1174
    .line 1175
    check-cast v1, Lubb;

    .line 1176
    .line 1177
    const/4 v5, 0x4

    .line 1178
    invoke-direct/range {v0 .. v5}, Lrpr;-><init>(Lubb;Ljava/util/List;Ljava/util/List;Ljava/lang/Boolean;I)V

    .line 1179
    .line 1180
    .line 1181
    iget-object p0, v1, Lubb;->c:Ljava/util/concurrent/Executor;

    .line 1182
    .line 1183
    invoke-virtual {p1, v0, p0}, Lucg;->y(Lyag;Ljava/util/concurrent/Executor;)Lycb;

    .line 1184
    .line 1185
    .line 1186
    move-result-object p0

    .line 1187
    :goto_7
    return-object p0

    .line 1188
    nop

    .line 1189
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
