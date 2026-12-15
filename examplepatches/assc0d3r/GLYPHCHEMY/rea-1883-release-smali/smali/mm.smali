.class public final synthetic Lmm;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lacxh;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Lmm;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lmm;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a()Ljava/lang/Object;
    .locals 13

    .line 1
    iget v0, p0, Lmm;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x2

    .line 4
    const/4 v2, 0x1

    .line 5
    const/4 v3, 0x0

    .line 6
    packed-switch v0, :pswitch_data_0

    .line 7
    .line 8
    .line 9
    iget-object p0, p0, Lmm;->a:Ljava/lang/Object;

    .line 10
    .line 11
    check-cast p0, Lcyd;

    .line 12
    .line 13
    iget-object v0, p0, Lcyd;->b:Landroid/content/Context;

    .line 14
    .line 15
    sget-object v1, Lcyx;->a:Ljava/lang/String;

    .line 16
    .line 17
    sget v1, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 18
    .line 19
    const/16 v2, 0x22

    .line 20
    .line 21
    if-lt v1, v2, :cond_8

    .line 22
    .line 23
    invoke-static {v0}, Lcyv;->a(Landroid/content/Context;)Landroid/app/job/JobScheduler;

    .line 24
    .line 25
    .line 26
    move-result-object v1

    .line 27
    invoke-virtual {v1}, Landroid/app/job/JobScheduler;->cancelAll()V

    .line 28
    .line 29
    .line 30
    goto/16 :goto_2

    .line 31
    .line 32
    :pswitch_0
    iget-object p0, p0, Lmm;->a:Ljava/lang/Object;

    .line 33
    .line 34
    new-instance v0, Ldat;

    .line 35
    .line 36
    check-cast p0, Lcig;

    .line 37
    .line 38
    invoke-direct {v0, p0}, Ldat;-><init>(Lcig;)V

    .line 39
    .line 40
    .line 41
    return-object v0

    .line 42
    :pswitch_1
    iget-object p0, p0, Lmm;->a:Ljava/lang/Object;

    .line 43
    .line 44
    new-instance v0, Ldbe;

    .line 45
    .line 46
    check-cast p0, Lcig;

    .line 47
    .line 48
    invoke-direct {v0, p0}, Ldbe;-><init>(Lcig;)V

    .line 49
    .line 50
    .line 51
    return-object v0

    .line 52
    :pswitch_2
    iget-object p0, p0, Lmm;->a:Ljava/lang/Object;

    .line 53
    .line 54
    new-instance v0, Ldbc;

    .line 55
    .line 56
    check-cast p0, Lcig;

    .line 57
    .line 58
    invoke-direct {v0, p0}, Ldbc;-><init>(Lcig;)V

    .line 59
    .line 60
    .line 61
    return-object v0

    .line 62
    :pswitch_3
    iget-object p0, p0, Lmm;->a:Ljava/lang/Object;

    .line 63
    .line 64
    new-instance v0, Lday;

    .line 65
    .line 66
    check-cast p0, Lcig;

    .line 67
    .line 68
    invoke-direct {v0, p0}, Lday;-><init>(Lcig;)V

    .line 69
    .line 70
    .line 71
    return-object v0

    .line 72
    :pswitch_4
    iget-object p0, p0, Lmm;->a:Ljava/lang/Object;

    .line 73
    .line 74
    new-instance v0, Ldbv;

    .line 75
    .line 76
    check-cast p0, Lcig;

    .line 77
    .line 78
    invoke-direct {v0, p0}, Ldbv;-><init>(Lcig;)V

    .line 79
    .line 80
    .line 81
    return-object v0

    .line 82
    :pswitch_5
    iget-object p0, p0, Lmm;->a:Ljava/lang/Object;

    .line 83
    .line 84
    new-instance v0, Ldap;

    .line 85
    .line 86
    check-cast p0, Lcig;

    .line 87
    .line 88
    invoke-direct {v0, p0}, Ldap;-><init>(Lcig;)V

    .line 89
    .line 90
    .line 91
    return-object v0

    .line 92
    :pswitch_6
    iget-object p0, p0, Lmm;->a:Ljava/lang/Object;

    .line 93
    .line 94
    new-instance v0, Ldbs;

    .line 95
    .line 96
    check-cast p0, Lcig;

    .line 97
    .line 98
    invoke-direct {v0, p0}, Ldbs;-><init>(Lcig;)V

    .line 99
    .line 100
    .line 101
    return-object v0

    .line 102
    :pswitch_7
    iget-object p0, p0, Lmm;->a:Ljava/lang/Object;

    .line 103
    .line 104
    check-cast p0, Lcxo;

    .line 105
    .line 106
    invoke-static {p0}, Ldby;->a(Lcxo;)V

    .line 107
    .line 108
    .line 109
    sget-object v0, Lactx;->a:Lactx;

    .line 110
    .line 111
    return-object v0

    .line 112
    :pswitch_8
    iget-object p0, p0, Lmm;->a:Ljava/lang/Object;

    .line 113
    .line 114
    check-cast p0, Lclm;

    .line 115
    .line 116
    iget-object v6, p0, Lclm;->b:Ljava/lang/String;

    .line 117
    .line 118
    if-eqz v6, :cond_0

    .line 119
    .line 120
    iget-boolean v0, p0, Lclm;->d:Z

    .line 121
    .line 122
    if-eqz v0, :cond_0

    .line 123
    .line 124
    iget-object v8, p0, Lclm;->a:Landroid/content/Context;

    .line 125
    .line 126
    new-instance v0, Ljava/io/File;

    .line 127
    .line 128
    invoke-virtual {v8}, Landroid/content/Context;->getNoBackupFilesDir()Ljava/io/File;

    .line 129
    .line 130
    .line 131
    move-result-object v1

    .line 132
    invoke-direct {v0, v1, v6}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 133
    .line 134
    .line 135
    new-instance v7, Lcll;

    .line 136
    .line 137
    invoke-virtual {v0}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    .line 138
    .line 139
    .line 140
    move-result-object v9

    .line 141
    new-instance v10, Lxyt;

    .line 142
    .line 143
    invoke-direct {v10, v3, v3, v3}, Lxyt;-><init>([B[B[B)V

    .line 144
    .line 145
    .line 146
    iget-object v11, p0, Lclm;->c:Lcla;

    .line 147
    .line 148
    iget-boolean v12, p0, Lclm;->e:Z

    .line 149
    .line 150
    invoke-direct/range {v7 .. v12}, Lcll;-><init>(Landroid/content/Context;Ljava/lang/String;Lxyt;Lcla;Z)V

    .line 151
    .line 152
    .line 153
    move-object v0, v7

    .line 154
    goto :goto_0

    .line 155
    :cond_0
    iget-object v5, p0, Lclm;->a:Landroid/content/Context;

    .line 156
    .line 157
    new-instance v4, Lcll;

    .line 158
    .line 159
    new-instance v7, Lxyt;

    .line 160
    .line 161
    invoke-direct {v7, v3, v3, v3}, Lxyt;-><init>([B[B[B)V

    .line 162
    .line 163
    .line 164
    iget-object v8, p0, Lclm;->c:Lcla;

    .line 165
    .line 166
    iget-boolean v9, p0, Lclm;->e:Z

    .line 167
    .line 168
    invoke-direct/range {v4 .. v9}, Lcll;-><init>(Landroid/content/Context;Ljava/lang/String;Lxyt;Lcla;Z)V

    .line 169
    .line 170
    .line 171
    move-object v0, v4

    .line 172
    :goto_0
    iget-boolean p0, p0, Lclm;->f:Z

    .line 173
    .line 174
    invoke-virtual {v0, p0}, Lcll;->setWriteAheadLoggingEnabled(Z)V

    .line 175
    .line 176
    .line 177
    return-object v0

    .line 178
    :pswitch_9
    iget-object p0, p0, Lmm;->a:Ljava/lang/Object;

    .line 179
    .line 180
    invoke-interface {p0}, Lckr;->M()Lcdc;

    .line 181
    .line 182
    .line 183
    move-result-object v0

    .line 184
    new-instance v1, Lckl;

    .line 185
    .line 186
    invoke-direct {v1, p0}, Lckl;-><init>(Lckr;)V

    .line 187
    .line 188
    .line 189
    invoke-virtual {v0, v1}, Lcdc;->a(Lcdg;)V

    .line 190
    .line 191
    .line 192
    sget-object v0, Lactx;->a:Lactx;

    .line 193
    .line 194
    return-object v0

    .line 195
    :pswitch_a
    iget-object p0, p0, Lmm;->a:Ljava/lang/Object;

    .line 196
    .line 197
    check-cast p0, Lcjp;

    .line 198
    .line 199
    iget-object v0, p0, Lcjp;->d:Llut;

    .line 200
    .line 201
    iget-object v0, v0, Llut;->a:Ljava/lang/Object;

    .line 202
    .line 203
    invoke-interface {v0}, Lcld;->c()Ljava/lang/String;

    .line 204
    .line 205
    .line 206
    move-result-object v1

    .line 207
    iget-object p0, p0, Lcjp;->a:Ljava/lang/String;

    .line 208
    .line 209
    if-nez v1, :cond_1

    .line 210
    .line 211
    const-string v1, ":memory:"

    .line 212
    .line 213
    invoke-static {p0, v1}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 214
    .line 215
    .line 216
    move-result v1

    .line 217
    if-nez v1, :cond_2

    .line 218
    .line 219
    const-string v0, "This driver is configured to open an in-memory database but a file-based named \'"

    .line 220
    .line 221
    const-string v1, "\' was requested."

    .line 222
    .line 223
    invoke-static {p0, v0, v1}, La;->cf(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 224
    .line 225
    .line 226
    move-result-object p0

    .line 227
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 228
    .line 229
    invoke-direct {v0, p0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 230
    .line 231
    .line 232
    throw v0

    .line 233
    :cond_1
    invoke-static {v1, p0}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 234
    .line 235
    .line 236
    move-result v2

    .line 237
    if-nez v2, :cond_2

    .line 238
    .line 239
    const/16 v2, 0x2f

    .line 240
    .line 241
    invoke-static {v1, v2, v1}, Lacyo;->ah(Ljava/lang/String;CLjava/lang/String;)Ljava/lang/String;

    .line 242
    .line 243
    .line 244
    move-result-object v1

    .line 245
    invoke-static {p0, v2, p0}, Lacyo;->ah(Ljava/lang/String;CLjava/lang/String;)Ljava/lang/String;

    .line 246
    .line 247
    .line 248
    move-result-object v2

    .line 249
    invoke-static {v1, v2}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 250
    .line 251
    .line 252
    move-result v1

    .line 253
    if-nez v1, :cond_2

    .line 254
    .line 255
    invoke-interface {v0}, Lcld;->c()Ljava/lang/String;

    .line 256
    .line 257
    .line 258
    move-result-object v0

    .line 259
    new-instance v1, Ljava/lang/StringBuilder;

    .line 260
    .line 261
    const-string v2, "This driver is configured to open a database named \'"

    .line 262
    .line 263
    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 264
    .line 265
    .line 266
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 267
    .line 268
    .line 269
    const-string v0, "\' but \'"

    .line 270
    .line 271
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 272
    .line 273
    .line 274
    invoke-virtual {v1, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 275
    .line 276
    .line 277
    const-string p0, "\' was requested."

    .line 278
    .line 279
    invoke-virtual {v1, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 280
    .line 281
    .line 282
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 283
    .line 284
    .line 285
    move-result-object p0

    .line 286
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 287
    .line 288
    invoke-direct {v0, p0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 289
    .line 290
    .line 291
    throw v0

    .line 292
    :cond_2
    new-instance p0, Lclq;

    .line 293
    .line 294
    invoke-interface {v0}, Lcld;->b()Lckz;

    .line 295
    .line 296
    .line 297
    move-result-object v0

    .line 298
    invoke-direct {p0, v0}, Lclq;-><init>(Lckz;)V

    .line 299
    .line 300
    .line 301
    goto :goto_1

    .line 302
    :pswitch_b
    iget-object p0, p0, Lmm;->a:Ljava/lang/Object;

    .line 303
    .line 304
    invoke-interface {p0}, Ljava/util/concurrent/Callable;->call()Ljava/lang/Object;

    .line 305
    .line 306
    .line 307
    move-result-object v0

    .line 308
    return-object v0

    .line 309
    :pswitch_c
    iget-object p0, p0, Lmm;->a:Ljava/lang/Object;

    .line 310
    .line 311
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V

    .line 312
    .line 313
    .line 314
    sget-object v0, Lactx;->a:Lactx;

    .line 315
    .line 316
    return-object v0

    .line 317
    :pswitch_d
    iget-object p0, p0, Lmm;->a:Ljava/lang/Object;

    .line 318
    .line 319
    check-cast p0, Lchs;

    .line 320
    .line 321
    iget-object p0, p0, Lchs;->a:Lcig;

    .line 322
    .line 323
    invoke-virtual {p0}, Lcig;->t()Z

    .line 324
    .line 325
    .line 326
    move-result v0

    .line 327
    if-eqz v0, :cond_3

    .line 328
    .line 329
    invoke-virtual {p0}, Lcig;->v()Z

    .line 330
    .line 331
    .line 332
    move-result p0

    .line 333
    if-nez p0, :cond_3

    .line 334
    .line 335
    const/4 v2, 0x0

    .line 336
    :cond_3
    invoke-static {v2}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 337
    .line 338
    .line 339
    move-result-object v0

    .line 340
    return-object v0

    .line 341
    :pswitch_e
    iget-object p0, p0, Lmm;->a:Ljava/lang/Object;

    .line 342
    .line 343
    check-cast p0, Lcdc;

    .line 344
    .line 345
    iget-object v0, p0, Lcdc;->c:Lcdb;

    .line 346
    .line 347
    invoke-static {v0}, Ladje;->a(Ljava/lang/Object;)Ladjd;

    .line 348
    .line 349
    .line 350
    move-result-object v0

    .line 351
    new-instance v2, Lml;

    .line 352
    .line 353
    invoke-direct {v2, v0, v1}, Lml;-><init>(Ljava/lang/Object;I)V

    .line 354
    .line 355
    .line 356
    invoke-virtual {p0, v2}, Lcdc;->a(Lcdg;)V

    .line 357
    .line 358
    .line 359
    new-instance p0, Ladin;

    .line 360
    .line 361
    invoke-direct {p0, v0, v3}, Ladin;-><init>(Ladjb;Ladds;)V

    .line 362
    .line 363
    .line 364
    :goto_1
    move-object v0, p0

    .line 365
    return-object v0

    .line 366
    :pswitch_f
    iget-object p0, p0, Lmm;->a:Ljava/lang/Object;

    .line 367
    .line 368
    sget-object v1, Lbuf;->b:Ljava/lang/Object;

    .line 369
    .line 370
    monitor-enter v1

    .line 371
    :try_start_0
    sget-object v0, Lbuf;->a:Ljava/util/Set;

    .line 372
    .line 373
    check-cast p0, Ljava/io/File;

    .line 374
    .line 375
    invoke-virtual {p0}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    .line 376
    .line 377
    .line 378
    move-result-object p0

    .line 379
    invoke-interface {v0, p0}, Ljava/util/Set;->remove(Ljava/lang/Object;)Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 380
    .line 381
    .line 382
    monitor-exit v1

    .line 383
    sget-object v0, Lactx;->a:Lactx;

    .line 384
    .line 385
    return-object v0

    .line 386
    :catchall_0
    move-exception v0

    .line 387
    move-object p0, v0

    .line 388
    monitor-exit v1

    .line 389
    throw p0

    .line 390
    :pswitch_10
    iget-object p0, p0, Lmm;->a:Ljava/lang/Object;

    .line 391
    .line 392
    check-cast p0, Lbua;

    .line 393
    .line 394
    invoke-virtual {p0}, Lbua;->i()Lbui;

    .line 395
    .line 396
    .line 397
    move-result-object p0

    .line 398
    iget-object v0, p0, Lbui;->c:Lluk;

    .line 399
    .line 400
    return-object v0

    .line 401
    :pswitch_11
    iget-object p0, p0, Lmm;->a:Ljava/lang/Object;

    .line 402
    .line 403
    check-cast p0, Lbua;

    .line 404
    .line 405
    iget-object p0, p0, Lbua;->a:Lbuu;

    .line 406
    .line 407
    check-cast p0, Lbuf;

    .line 408
    .line 409
    iget-object v0, p0, Lbuf;->d:Lacxh;

    .line 410
    .line 411
    invoke-interface {v0}, Lacxh;->a()Ljava/lang/Object;

    .line 412
    .line 413
    .line 414
    move-result-object v0

    .line 415
    check-cast v0, Ljava/io/File;

    .line 416
    .line 417
    invoke-virtual {v0}, Ljava/io/File;->getCanonicalFile()Ljava/io/File;

    .line 418
    .line 419
    .line 420
    move-result-object v0

    .line 421
    sget-object v1, Lbuf;->b:Ljava/lang/Object;

    .line 422
    .line 423
    monitor-enter v1

    .line 424
    :try_start_1
    invoke-virtual {v0}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    .line 425
    .line 426
    .line 427
    move-result-object v2

    .line 428
    sget-object v3, Lbuf;->a:Ljava/util/Set;

    .line 429
    .line 430
    invoke-interface {v3, v2}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 431
    .line 432
    .line 433
    move-result v4

    .line 434
    if-nez v4, :cond_6

    .line 435
    .line 436
    if-nez v2, :cond_4

    .line 437
    .line 438
    invoke-static {}, Lacyo;->g()V

    .line 439
    .line 440
    .line 441
    :cond_4
    invoke-interface {v3, v2}, Ljava/util/Set;->add(Ljava/lang/Object;)Z
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 442
    .line 443
    .line 444
    monitor-exit v1

    .line 445
    new-instance v1, Lbui;

    .line 446
    .line 447
    if-nez v0, :cond_5

    .line 448
    .line 449
    invoke-static {}, Lacyo;->g()V

    .line 450
    .line 451
    .line 452
    :cond_5
    iget-object v2, p0, Lbuf;->e:Ljcv;

    .line 453
    .line 454
    iget-object p0, p0, Lbuf;->c:Lacxs;

    .line 455
    .line 456
    invoke-interface {p0, v0}, Lacxs;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 457
    .line 458
    .line 459
    move-result-object p0

    .line 460
    new-instance v3, Lmm;

    .line 461
    .line 462
    const/4 v4, 0x4

    .line 463
    invoke-direct {v3, v0, v4}, Lmm;-><init>(Ljava/lang/Object;I)V

    .line 464
    .line 465
    .line 466
    check-cast p0, Lluk;

    .line 467
    .line 468
    invoke-direct {v1, v0, v2, p0, v3}, Lbui;-><init>(Ljava/io/File;Ljcv;Lluk;Lacxh;)V

    .line 469
    .line 470
    .line 471
    move-object v0, v1

    .line 472
    return-object v0

    .line 473
    :cond_6
    :try_start_2
    const-string p0, "There are multiple DataStores active for the same file: "

    .line 474
    .line 475
    const-string v0, ". You should either maintain your DataStore as a singleton or confirm that there is no two DataStore\'s active on the same file (by confirming that the scope is cancelled)."

    .line 476
    .line 477
    invoke-static {v2, p0, v0}, La;->cf(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 478
    .line 479
    .line 480
    move-result-object p0

    .line 481
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 482
    .line 483
    invoke-direct {v0, p0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 484
    .line 485
    .line 486
    throw v0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 487
    :catchall_1
    move-exception v0

    .line 488
    move-object p0, v0

    .line 489
    monitor-exit v1

    .line 490
    throw p0

    .line 491
    :pswitch_12
    iget-object p0, p0, Lmm;->a:Ljava/lang/Object;

    .line 492
    .line 493
    new-instance v0, Lced;

    .line 494
    .line 495
    move-object v1, p0

    .line 496
    check-cast v1, Lmr;

    .line 497
    .line 498
    invoke-virtual {v1}, Lmr;->getApplication()Landroid/app/Application;

    .line 499
    .line 500
    .line 501
    move-result-object v2

    .line 502
    invoke-virtual {v1}, Lmr;->l()Landroid/os/Bundle;

    .line 503
    .line 504
    .line 505
    move-result-object v1

    .line 506
    invoke-direct {v0, v2, p0, v1}, Lced;-><init>(Landroid/app/Application;Lckr;Landroid/os/Bundle;)V

    .line 507
    .line 508
    .line 509
    goto :goto_4

    .line 510
    :pswitch_13
    new-instance v0, Lapc;

    .line 511
    .line 512
    new-instance v3, Lmi;

    .line 513
    .line 514
    iget-object p0, p0, Lmm;->a:Ljava/lang/Object;

    .line 515
    .line 516
    invoke-direct {v3, p0, v1}, Lmi;-><init>(Ljava/lang/Object;I)V

    .line 517
    .line 518
    .line 519
    invoke-direct {v0, v3}, Lapc;-><init>(Ljava/lang/Runnable;)V

    .line 520
    .line 521
    .line 522
    sget v1, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 523
    .line 524
    const/16 v3, 0x21

    .line 525
    .line 526
    if-lt v1, v3, :cond_a

    .line 527
    .line 528
    invoke-static {}, Landroid/os/Looper;->myLooper()Landroid/os/Looper;

    .line 529
    .line 530
    .line 531
    move-result-object v1

    .line 532
    invoke-static {}, Landroid/os/Looper;->getMainLooper()Landroid/os/Looper;

    .line 533
    .line 534
    .line 535
    move-result-object v3

    .line 536
    invoke-static {v1, v3}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 537
    .line 538
    .line 539
    move-result v1

    .line 540
    if-nez v1, :cond_7

    .line 541
    .line 542
    new-instance v1, Landroid/os/Handler;

    .line 543
    .line 544
    invoke-static {}, Landroid/os/Looper;->getMainLooper()Landroid/os/Looper;

    .line 545
    .line 546
    .line 547
    move-result-object v3

    .line 548
    invoke-direct {v1, v3}, Landroid/os/Handler;-><init>(Landroid/os/Looper;)V

    .line 549
    .line 550
    .line 551
    new-instance v3, Lbwq;

    .line 552
    .line 553
    invoke-direct {v3, p0, v0, v2}, Lbwq;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 554
    .line 555
    .line 556
    invoke-virtual {v1, v3}, Landroid/os/Handler;->post(Ljava/lang/Runnable;)Z

    .line 557
    .line 558
    .line 559
    goto :goto_4

    .line 560
    :cond_7
    check-cast p0, Lmr;

    .line 561
    .line 562
    invoke-virtual {p0, v0}, Lmr;->s(Lapc;)V

    .line 563
    .line 564
    .line 565
    goto :goto_4

    .line 566
    :cond_8
    :goto_2
    const-string v1, "jobscheduler"

    .line 567
    .line 568
    invoke-virtual {v0, v1}, Landroid/content/Context;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    .line 569
    .line 570
    .line 571
    move-result-object v1

    .line 572
    check-cast v1, Landroid/app/job/JobScheduler;

    .line 573
    .line 574
    invoke-static {v0, v1}, Lcyx;->f(Landroid/content/Context;Landroid/app/job/JobScheduler;)Ljava/util/List;

    .line 575
    .line 576
    .line 577
    move-result-object v0

    .line 578
    if-eqz v0, :cond_9

    .line 579
    .line 580
    invoke-interface {v0}, Ljava/util/List;->isEmpty()Z

    .line 581
    .line 582
    .line 583
    move-result v2

    .line 584
    if-nez v2, :cond_9

    .line 585
    .line 586
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 587
    .line 588
    .line 589
    move-result-object v0

    .line 590
    :goto_3
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 591
    .line 592
    .line 593
    move-result v2

    .line 594
    if-eqz v2, :cond_9

    .line 595
    .line 596
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 597
    .line 598
    .line 599
    move-result-object v2

    .line 600
    check-cast v2, Landroid/app/job/JobInfo;

    .line 601
    .line 602
    invoke-virtual {v2}, Landroid/app/job/JobInfo;->getId()I

    .line 603
    .line 604
    .line 605
    move-result v2

    .line 606
    invoke-static {v1, v2}, Lcyx;->g(Landroid/app/job/JobScheduler;I)V

    .line 607
    .line 608
    .line 609
    goto :goto_3

    .line 610
    :cond_9
    iget-object v0, p0, Lcyd;->d:Landroidx/work/impl/WorkDatabase;

    .line 611
    .line 612
    invoke-virtual {v0}, Landroidx/work/impl/WorkDatabase;->E()Ldbh;

    .line 613
    .line 614
    .line 615
    move-result-object v0

    .line 616
    invoke-interface {v0}, Ldbh;->y()V

    .line 617
    .line 618
    .line 619
    iget-object v0, p0, Lcyd;->c:Lcvf;

    .line 620
    .line 621
    iget-object v1, p0, Lcyd;->d:Landroidx/work/impl/WorkDatabase;

    .line 622
    .line 623
    iget-object p0, p0, Lcyd;->e:Ljava/util/List;

    .line 624
    .line 625
    invoke-static {v0, v1, p0}, Lcxh;->a(Lcvf;Landroidx/work/impl/WorkDatabase;Ljava/util/List;)V

    .line 626
    .line 627
    .line 628
    sget-object v0, Lactx;->a:Lactx;

    .line 629
    .line 630
    :cond_a
    :goto_4
    return-object v0

    .line 631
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
