.class public final synthetic Lfxv;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lyah;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Lfxv;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lfxv;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)Lycb;
    .locals 12

    .line 1
    iget v0, p0, Lfxv;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    packed-switch v0, :pswitch_data_0

    .line 5
    .line 6
    .line 7
    check-cast p1, Ltwi;

    .line 8
    .line 9
    if-nez p1, :cond_9

    .line 10
    .line 11
    sget-object p0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 12
    .line 13
    new-instance p1, Lybx;

    .line 14
    .line 15
    invoke-direct {p1, p0}, Lybx;-><init>(Ljava/lang/Object;)V

    .line 16
    .line 17
    .line 18
    goto/16 :goto_5

    .line 19
    .line 20
    :pswitch_0
    sget-object v0, Lorm;->a:Lxhg;

    .line 21
    .line 22
    iget-object p0, p0, Lfxv;->a:Ljava/lang/Object;

    .line 23
    .line 24
    invoke-interface {p0, p1}, Lorf;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 25
    .line 26
    .line 27
    move-result-object p0

    .line 28
    if-nez p0, :cond_0

    .line 29
    .line 30
    sget-object p0, Lybx;->a:Lycb;

    .line 31
    .line 32
    return-object p0

    .line 33
    :cond_0
    new-instance p1, Lybx;

    .line 34
    .line 35
    invoke-direct {p1, p0}, Lybx;-><init>(Ljava/lang/Object;)V

    .line 36
    .line 37
    .line 38
    goto/16 :goto_5

    .line 39
    .line 40
    :pswitch_1
    check-cast p1, Lntb;

    .line 41
    .line 42
    iget-object p0, p0, Lfxv;->a:Ljava/lang/Object;

    .line 43
    .line 44
    check-cast p0, Ljava/lang/String;

    .line 45
    .line 46
    invoke-interface {p1, p0}, Lntb;->b(Ljava/lang/String;)Lorm;

    .line 47
    .line 48
    .line 49
    move-result-object p0

    .line 50
    return-object p0

    .line 51
    :pswitch_2
    check-cast p1, Ljava/io/IOException;

    .line 52
    .line 53
    const-string v0, "Failed to read from or write to disk"

    .line 54
    .line 55
    sget-object v1, Lmaw;->a:Luey;

    .line 56
    .line 57
    invoke-virtual {v1, p1, v0}, Luey;->j(Ljava/lang/Throwable;Ljava/lang/String;)V

    .line 58
    .line 59
    .line 60
    iget-object p0, p0, Lfxv;->a:Ljava/lang/Object;

    .line 61
    .line 62
    sget-object v0, Lufj;->dg:Lufj;

    .line 63
    .line 64
    check-cast p0, Lmaw;

    .line 65
    .line 66
    iget-object p0, p0, Lmaw;->d:Llug;

    .line 67
    .line 68
    invoke-interface {p0, v0}, Llug;->e(Lufj;)V

    .line 69
    .line 70
    .line 71
    throw p1

    .line 72
    :pswitch_3
    iget-object p0, p0, Lfxv;->a:Ljava/lang/Object;

    .line 73
    .line 74
    check-cast p0, Lksp;

    .line 75
    .line 76
    iget-object p1, p0, Lksp;->e:Ljava/lang/String;

    .line 77
    .line 78
    iget-object p0, p0, Lksp;->c:Lfza;

    .line 79
    .line 80
    invoke-interface {p0, p1}, Lfza;->f(Ljava/lang/String;)Lycb;

    .line 81
    .line 82
    .line 83
    move-result-object p0

    .line 84
    return-object p0

    .line 85
    :pswitch_4
    check-cast p1, Luiu;

    .line 86
    .line 87
    invoke-virtual {p1}, Luiu;->e()Z

    .line 88
    .line 89
    .line 90
    move-result p1

    .line 91
    iget-object p0, p0, Lfxv;->a:Ljava/lang/Object;

    .line 92
    .line 93
    if-nez p1, :cond_2

    .line 94
    .line 95
    move-object p1, p0

    .line 96
    check-cast p1, Ljjv;

    .line 97
    .line 98
    iget-object p1, p1, Ljjv;->g:Ljava/util/concurrent/atomic/AtomicReference;

    .line 99
    .line 100
    invoke-virtual {p1}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 101
    .line 102
    .line 103
    move-result-object p1

    .line 104
    check-cast p1, Lfyv;

    .line 105
    .line 106
    invoke-virtual {p1}, Lfyv;->i()Z

    .line 107
    .line 108
    .line 109
    move-result p1

    .line 110
    if-nez p1, :cond_2

    .line 111
    .line 112
    sget-object p0, Lfza;->a:Lfyv;

    .line 113
    .line 114
    if-nez p0, :cond_1

    .line 115
    .line 116
    sget-object p0, Lybx;->a:Lycb;

    .line 117
    .line 118
    return-object p0

    .line 119
    :cond_1
    new-instance p1, Lybx;

    .line 120
    .line 121
    invoke-direct {p1, p0}, Lybx;-><init>(Ljava/lang/Object;)V

    .line 122
    .line 123
    .line 124
    goto/16 :goto_5

    .line 125
    .line 126
    :cond_2
    check-cast p0, Ljjv;

    .line 127
    .line 128
    iget-object p0, p0, Ljjv;->d:Lfza;

    .line 129
    .line 130
    const-string p1, "emoticon_content_description"

    .line 131
    .line 132
    invoke-interface {p0, p1}, Lfza;->f(Ljava/lang/String;)Lycb;

    .line 133
    .line 134
    .line 135
    move-result-object p0

    .line 136
    return-object p0

    .line 137
    :pswitch_5
    check-cast p1, Luhz;

    .line 138
    .line 139
    new-instance p1, Ljjs;

    .line 140
    .line 141
    invoke-direct {p1}, Ljava/lang/Object;-><init>()V

    .line 142
    .line 143
    .line 144
    iget-object p0, p0, Lfxv;->a:Ljava/lang/Object;

    .line 145
    .line 146
    sget-object v0, Lukc;->a:Lukc;

    .line 147
    .line 148
    check-cast p0, Ljjv;

    .line 149
    .line 150
    iget-object p0, p0, Ljjv;->d:Lfza;

    .line 151
    .line 152
    const-string v1, "emoticon_content_description"

    .line 153
    .line 154
    invoke-interface {p0, v1, p1, v0}, Lfza;->l(Ljava/lang/String;Luhx;Lukc;)Lycb;

    .line 155
    .line 156
    .line 157
    move-result-object p0

    .line 158
    invoke-static {p0}, Lorm;->i(Lycb;)Lorm;

    .line 159
    .line 160
    .line 161
    move-result-object p0

    .line 162
    sget-object p1, Ljava/util/logging/Level;->FINE:Ljava/util/logging/Level;

    .line 163
    .line 164
    const-string v0, "Emoticon content descriptions synced: %s"

    .line 165
    .line 166
    invoke-virtual {p0, p1, v0}, Lorm;->I(Ljava/util/logging/Level;Ljava/lang/String;)V

    .line 167
    .line 168
    .line 169
    return-object p0

    .line 170
    :pswitch_6
    check-cast p1, Luiu;

    .line 171
    .line 172
    iget-object p0, p0, Lfxv;->a:Ljava/lang/Object;

    .line 173
    .line 174
    check-cast p0, Lhcc;

    .line 175
    .line 176
    iget-object p0, p0, Lhcc;->d:Lfza;

    .line 177
    .line 178
    const-string p1, "dynamic_art"

    .line 179
    .line 180
    invoke-interface {p0, p1}, Lfza;->f(Ljava/lang/String;)Lycb;

    .line 181
    .line 182
    .line 183
    move-result-object p0

    .line 184
    return-object p0

    .line 185
    :pswitch_7
    check-cast p1, Luhz;

    .line 186
    .line 187
    iget-object p0, p0, Lfxv;->a:Ljava/lang/Object;

    .line 188
    .line 189
    const-string p1, "dynamic_art"

    .line 190
    .line 191
    sget-object v0, Lukc;->a:Lukc;

    .line 192
    .line 193
    check-cast p0, Lhcc;

    .line 194
    .line 195
    iget-object p0, p0, Lhcc;->d:Lfza;

    .line 196
    .line 197
    invoke-interface {p0, p1, v0}, Lfza;->k(Ljava/lang/String;Lukc;)Lycb;

    .line 198
    .line 199
    .line 200
    move-result-object p0

    .line 201
    return-object p0

    .line 202
    :pswitch_8
    iget-object p0, p0, Lfxv;->a:Ljava/lang/Object;

    .line 203
    .line 204
    move-object v0, p0

    .line 205
    check-cast v0, Lglr;

    .line 206
    .line 207
    iget-object v1, v0, Lglr;->e:Ljava/lang/Object;

    .line 208
    .line 209
    check-cast p1, Luiu;

    .line 210
    .line 211
    monitor-enter v1

    .line 212
    :try_start_0
    check-cast p0, Lglr;

    .line 213
    .line 214
    iget-object p0, p0, Lglr;->f:Lfyv;

    .line 215
    .line 216
    monitor-exit v1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 217
    invoke-virtual {p1}, Luiu;->e()Z

    .line 218
    .line 219
    .line 220
    move-result v1

    .line 221
    if-nez v1, :cond_3

    .line 222
    .line 223
    if-nez p0, :cond_4

    .line 224
    .line 225
    :cond_3
    invoke-virtual {p1}, Luiu;->g()[B

    .line 226
    .line 227
    .line 228
    move-result-object p0

    .line 229
    if-eqz p0, :cond_4

    .line 230
    .line 231
    iget-object p0, v0, Lglr;->d:Lfza;

    .line 232
    .line 233
    const-string p1, "content_cache"

    .line 234
    .line 235
    invoke-interface {p0, p1}, Lfza;->f(Ljava/lang/String;)Lycb;

    .line 236
    .line 237
    .line 238
    move-result-object p0

    .line 239
    return-object p0

    .line 240
    :cond_4
    sget-object p0, Lybx;->a:Lycb;

    .line 241
    .line 242
    return-object p0

    .line 243
    :goto_0
    :try_start_1
    monitor-exit v1
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 244
    throw p0

    .line 245
    :catchall_0
    move-exception v0

    .line 246
    move-object p0, v0

    .line 247
    goto :goto_0

    .line 248
    :pswitch_9
    check-cast p1, Luhz;

    .line 249
    .line 250
    iget-object p0, p0, Lfxv;->a:Ljava/lang/Object;

    .line 251
    .line 252
    new-instance p1, Lglo;

    .line 253
    .line 254
    check-cast p0, Lglr;

    .line 255
    .line 256
    iget-object v0, p0, Lglr;->c:Landroid/content/Context;

    .line 257
    .line 258
    invoke-direct {p1, v0}, Lglo;-><init>(Landroid/content/Context;)V

    .line 259
    .line 260
    .line 261
    sget-object v0, Lukc;->a:Lukc;

    .line 262
    .line 263
    iget-object p0, p0, Lglr;->d:Lfza;

    .line 264
    .line 265
    const-string v1, "content_cache"

    .line 266
    .line 267
    invoke-interface {p0, v1, p1, v0}, Lfza;->l(Ljava/lang/String;Luhx;Lukc;)Lycb;

    .line 268
    .line 269
    .line 270
    move-result-object p0

    .line 271
    invoke-static {p0}, Lorm;->i(Lycb;)Lorm;

    .line 272
    .line 273
    .line 274
    move-result-object p0

    .line 275
    sget-object p1, Ljava/util/logging/Level;->FINE:Ljava/util/logging/Level;

    .line 276
    .line 277
    const-string v0, "Content cache synced: %s"

    .line 278
    .line 279
    invoke-virtual {p0, p1, v0}, Lorm;->I(Ljava/util/logging/Level;Ljava/lang/String;)V

    .line 280
    .line 281
    .line 282
    return-object p0

    .line 283
    :pswitch_a
    move-object v4, p1

    .line 284
    check-cast v4, Ljava/util/Locale;

    .line 285
    .line 286
    if-nez v4, :cond_5

    .line 287
    .line 288
    const-wide/16 p0, 0x0

    .line 289
    .line 290
    invoke-static {p0, p1}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 291
    .line 292
    .line 293
    move-result-object p0

    .line 294
    new-instance p1, Lybx;

    .line 295
    .line 296
    invoke-direct {p1, p0}, Lybx;-><init>(Ljava/lang/Object;)V

    .line 297
    .line 298
    .line 299
    goto/16 :goto_5

    .line 300
    .line 301
    :cond_5
    iget-object p0, p0, Lfxv;->a:Ljava/lang/Object;

    .line 302
    .line 303
    sget-object p1, Lgey;->b:Lomh;

    .line 304
    .line 305
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 306
    .line 307
    .line 308
    move-result-object p1

    .line 309
    check-cast p1, Ljava/lang/Long;

    .line 310
    .line 311
    invoke-virtual {p1}, Ljava/lang/Long;->longValue()J

    .line 312
    .line 313
    .line 314
    move-result-wide v2

    .line 315
    move-object v1, p0

    .line 316
    check-cast v1, Lgfn;

    .line 317
    .line 318
    iget-object p0, v1, Lgfn;->b:Lqbo;

    .line 319
    .line 320
    invoke-static {v4}, Lgfn;->d(Ljava/util/Locale;)Ljava/lang/String;

    .line 321
    .line 322
    .line 323
    move-result-object p1

    .line 324
    invoke-virtual {p0, p1}, Lqbo;->g(Ljava/lang/String;)Lycb;

    .line 325
    .line 326
    .line 327
    move-result-object p0

    .line 328
    invoke-static {p0}, Lybv;->v(Lycb;)Lybv;

    .line 329
    .line 330
    .line 331
    move-result-object p0

    .line 332
    new-instance v0, Lnjc;

    .line 333
    .line 334
    const/4 v5, 0x1

    .line 335
    invoke-direct/range {v0 .. v5}, Lnjc;-><init>(Lgfn;JLjava/util/Locale;I)V

    .line 336
    .line 337
    .line 338
    iget-object p1, v1, Lgfn;->c:Lyce;

    .line 339
    .line 340
    invoke-virtual {p0, v0, p1}, Lybv;->w(Lwqz;Ljava/util/concurrent/Executor;)Lybv;

    .line 341
    .line 342
    .line 343
    move-result-object p0

    .line 344
    return-object p0

    .line 345
    :pswitch_b
    check-cast p1, Ljava/lang/Integer;

    .line 346
    .line 347
    invoke-virtual {p1}, Ljava/lang/Integer;->intValue()I

    .line 348
    .line 349
    .line 350
    move-result p1

    .line 351
    if-gez p1, :cond_6

    .line 352
    .line 353
    const/4 p0, -0x1

    .line 354
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 355
    .line 356
    .line 357
    move-result-object p0

    .line 358
    new-instance p1, Lybx;

    .line 359
    .line 360
    invoke-direct {p1, p0}, Lybx;-><init>(Ljava/lang/Object;)V

    .line 361
    .line 362
    .line 363
    goto/16 :goto_5

    .line 364
    .line 365
    :cond_6
    iget-object p0, p0, Lfxv;->a:Ljava/lang/Object;

    .line 366
    .line 367
    check-cast p0, Lgey;

    .line 368
    .line 369
    invoke-virtual {p0}, Lgey;->a()Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;

    .line 370
    .line 371
    .line 372
    move-result-object p1

    .line 373
    invoke-virtual {p1}, Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;->v()V

    .line 374
    .line 375
    .line 376
    iget-object p1, p0, Lgey;->l:Lfza;

    .line 377
    .line 378
    const-string v0, "delight_overrides"

    .line 379
    .line 380
    invoke-interface {p1, v0}, Lfza;->j(Ljava/lang/String;)Lycb;

    .line 381
    .line 382
    .line 383
    move-result-object p1

    .line 384
    new-instance v0, Lsdc;

    .line 385
    .line 386
    invoke-direct {v0, v1}, Lsdc;-><init>(I)V

    .line 387
    .line 388
    .line 389
    iget-object p0, p0, Lgey;->p:Lyce;

    .line 390
    .line 391
    sget v1, Lyab;->c:I

    .line 392
    .line 393
    new-instance v1, Lxzz;

    .line 394
    .line 395
    invoke-direct {v1, p1, v0}, Lxzz;-><init>(Lycb;Lyah;)V

    .line 396
    .line 397
    .line 398
    invoke-static {p0, v1}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 399
    .line 400
    .line 401
    move-result-object p0

    .line 402
    invoke-interface {p1, v1, p0}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 403
    .line 404
    .line 405
    move-object p0, v1

    .line 406
    return-object p0

    .line 407
    :pswitch_c
    check-cast p1, Ljava/lang/Integer;

    .line 408
    .line 409
    invoke-virtual {p1}, Ljava/lang/Integer;->intValue()I

    .line 410
    .line 411
    .line 412
    move-result p1

    .line 413
    if-gez p1, :cond_8

    .line 414
    .line 415
    sget-object p0, Lfza;->a:Lfyv;

    .line 416
    .line 417
    if-nez p0, :cond_7

    .line 418
    .line 419
    sget-object p0, Lybx;->a:Lycb;

    .line 420
    .line 421
    return-object p0

    .line 422
    :cond_7
    new-instance p1, Lybx;

    .line 423
    .line 424
    invoke-direct {p1, p0}, Lybx;-><init>(Ljava/lang/Object;)V

    .line 425
    .line 426
    .line 427
    goto/16 :goto_5

    .line 428
    .line 429
    :cond_8
    iget-object p0, p0, Lfxv;->a:Ljava/lang/Object;

    .line 430
    .line 431
    check-cast p0, Lgey;

    .line 432
    .line 433
    iget-object p0, p0, Lgey;->l:Lfza;

    .line 434
    .line 435
    const-string p1, "delight_overrides"

    .line 436
    .line 437
    invoke-interface {p0, p1}, Lfza;->f(Ljava/lang/String;)Lycb;

    .line 438
    .line 439
    .line 440
    move-result-object p0

    .line 441
    return-object p0

    .line 442
    :pswitch_d
    check-cast p1, Luhz;

    .line 443
    .line 444
    iget-object p0, p0, Lfxv;->a:Ljava/lang/Object;

    .line 445
    .line 446
    check-cast p0, Lgey;

    .line 447
    .line 448
    iget-object p0, p0, Lgey;->l:Lfza;

    .line 449
    .line 450
    const-string p1, "bundled_delight"

    .line 451
    .line 452
    invoke-interface {p0, p1}, Lfza;->g(Ljava/lang/String;)Lycb;

    .line 453
    .line 454
    .line 455
    move-result-object p0

    .line 456
    return-object p0

    .line 457
    :pswitch_e
    check-cast p1, Ljava/lang/Void;

    .line 458
    .line 459
    iget-object p0, p0, Lfxv;->a:Ljava/lang/Object;

    .line 460
    .line 461
    invoke-interface {p0}, Lyag;->a()Lycb;

    .line 462
    .line 463
    .line 464
    move-result-object p0

    .line 465
    return-object p0

    .line 466
    :pswitch_f
    check-cast p1, Lfza;

    .line 467
    .line 468
    iget-object p0, p0, Lfxv;->a:Ljava/lang/Object;

    .line 469
    .line 470
    check-cast p0, Ljava/lang/String;

    .line 471
    .line 472
    invoke-interface {p1, p0}, Lfza;->j(Ljava/lang/String;)Lycb;

    .line 473
    .line 474
    .line 475
    move-result-object p0

    .line 476
    return-object p0

    .line 477
    :pswitch_10
    check-cast p1, Lfza;

    .line 478
    .line 479
    iget-object p0, p0, Lfxv;->a:Ljava/lang/Object;

    .line 480
    .line 481
    check-cast p0, Ljava/lang/String;

    .line 482
    .line 483
    invoke-interface {p1, p0}, Lfza;->d(Ljava/lang/String;)Lycb;

    .line 484
    .line 485
    .line 486
    move-result-object p0

    .line 487
    return-object p0

    .line 488
    :pswitch_11
    check-cast p1, Lfza;

    .line 489
    .line 490
    iget-object p0, p0, Lfxv;->a:Ljava/lang/Object;

    .line 491
    .line 492
    check-cast p0, Ljava/lang/String;

    .line 493
    .line 494
    invoke-interface {p1, p0}, Lfza;->f(Ljava/lang/String;)Lycb;

    .line 495
    .line 496
    .line 497
    move-result-object p0

    .line 498
    return-object p0

    .line 499
    :pswitch_12
    check-cast p1, Luhz;

    .line 500
    .line 501
    iget-object p0, p0, Lfxv;->a:Ljava/lang/Object;

    .line 502
    .line 503
    check-cast p0, Lfxw;

    .line 504
    .line 505
    invoke-virtual {p0}, Lfxw;->g()Luhx;

    .line 506
    .line 507
    .line 508
    move-result-object p1

    .line 509
    sget-object v0, Lukc;->a:Lukc;

    .line 510
    .line 511
    invoke-virtual {p0}, Lfxw;->i()Ljava/lang/String;

    .line 512
    .line 513
    .line 514
    move-result-object v1

    .line 515
    iget-object p0, p0, Lfxw;->d:Lfza;

    .line 516
    .line 517
    invoke-interface {p0, v1, p1, v0}, Lfza;->l(Ljava/lang/String;Luhx;Lukc;)Lycb;

    .line 518
    .line 519
    .line 520
    move-result-object p0

    .line 521
    return-object p0

    .line 522
    :pswitch_13
    check-cast p1, Luiu;

    .line 523
    .line 524
    iget-object p0, p0, Lfxv;->a:Ljava/lang/Object;

    .line 525
    .line 526
    check-cast p0, Lfxw;

    .line 527
    .line 528
    invoke-virtual {p0}, Lfxw;->i()Ljava/lang/String;

    .line 529
    .line 530
    .line 531
    move-result-object p1

    .line 532
    iget-object p0, p0, Lfxw;->d:Lfza;

    .line 533
    .line 534
    invoke-interface {p0, p1}, Lfza;->f(Ljava/lang/String;)Lycb;

    .line 535
    .line 536
    .line 537
    move-result-object p0

    .line 538
    return-object p0

    .line 539
    :cond_9
    const/4 v0, 0x0

    .line 540
    move v2, v0

    .line 541
    move v3, v2

    .line 542
    :goto_1
    iget-object v0, p0, Lfxv;->a:Ljava/lang/Object;

    .line 543
    .line 544
    iget-object v4, p1, Ltwi;->h:Laaxu;

    .line 545
    .line 546
    invoke-interface {v4}, Laaxu;->size()I

    .line 547
    .line 548
    .line 549
    move-result v4

    .line 550
    if-ge v2, v4, :cond_f

    .line 551
    .line 552
    iget-object v4, p1, Ltwi;->h:Laaxu;

    .line 553
    .line 554
    invoke-interface {v4, v2}, Laaxu;->get(I)Ljava/lang/Object;

    .line 555
    .line 556
    .line 557
    move-result-object v4

    .line 558
    check-cast v4, Ltwh;

    .line 559
    .line 560
    check-cast v0, Lqbo;

    .line 561
    .line 562
    invoke-virtual {v0, v4}, Lqbo;->k(Ltwh;)Ljava/io/File;

    .line 563
    .line 564
    .line 565
    move-result-object v6

    .line 566
    const-string v0, "DownloadManager.java"

    .line 567
    .line 568
    if-eqz v6, :cond_d

    .line 569
    .line 570
    invoke-virtual {v6}, Ljava/io/File;->exists()Z

    .line 571
    .line 572
    .line 573
    move-result v4

    .line 574
    if-eqz v4, :cond_d

    .line 575
    .line 576
    invoke-virtual {v6}, Ljava/io/File;->isDirectory()Z

    .line 577
    .line 578
    .line 579
    move-result v4

    .line 580
    if-eqz v4, :cond_e

    .line 581
    .line 582
    :try_start_2
    invoke-static {v6}, Lj$/io/FileRetargetClass;->toPath(Ljava/io/File;)Lj$/nio/file/Path;

    .line 583
    .line 584
    .line 585
    move-result-object v4

    .line 586
    invoke-static {v4}, Lj$/nio/file/Files;->newDirectoryStream(Lj$/nio/file/Path;)Ljava/nio/file/DirectoryStream;

    .line 587
    .line 588
    .line 589
    move-result-object v4
    :try_end_2
    .catch Ljava/io/IOException; {:try_start_2 .. :try_end_2} :catch_1

    .line 590
    :try_start_3
    invoke-static {v4}, Lck$$ExternalSyntheticApiModelOutline1;->m(Ljava/nio/file/DirectoryStream;)Ljava/util/Iterator;

    .line 591
    .line 592
    .line 593
    move-result-object v5

    .line 594
    invoke-interface {v5}, Ljava/util/Iterator;->hasNext()Z

    .line 595
    .line 596
    .line 597
    move-result v5
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 598
    if-eqz v4, :cond_a

    .line 599
    .line 600
    :try_start_4
    invoke-static {v4}, Lk$$ExternalSyntheticApiModelOutline1;->m(Ljava/nio/file/DirectoryStream;)V
    :try_end_4
    .catch Ljava/io/IOException; {:try_start_4 .. :try_end_4} :catch_1

    .line 601
    .line 602
    .line 603
    :cond_a
    if-nez v5, :cond_e

    .line 604
    .line 605
    sget-object v3, Lqbo;->a:Lxhg;

    .line 606
    .line 607
    invoke-virtual {v3}, Lxgw;->c()Lxhu;

    .line 608
    .line 609
    .line 610
    move-result-object v3

    .line 611
    check-cast v3, Lxhd;

    .line 612
    .line 613
    const-string v4, "com/google/android/libraries/inputmethod/mdd/DownloadManager"

    .line 614
    .line 615
    const-string v5, "validateFileGroup"

    .line 616
    .line 617
    const/16 v7, 0x1c8

    .line 618
    .line 619
    invoke-interface {v3, v4, v5, v7, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 620
    .line 621
    .line 622
    move-result-object v0

    .line 623
    check-cast v0, Lxhd;

    .line 624
    .line 625
    const-string v3, "file %s is an empty directory, delete and re-download"

    .line 626
    .line 627
    invoke-interface {v0, v3, v6}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 628
    .line 629
    .line 630
    :try_start_5
    invoke-virtual {v6}, Ljava/io/File;->getCanonicalFile()Ljava/io/File;

    .line 631
    .line 632
    .line 633
    move-result-object v0

    .line 634
    invoke-virtual {v0, v6}, Ljava/io/File;->equals(Ljava/lang/Object;)Z

    .line 635
    .line 636
    .line 637
    move-result v3

    .line 638
    if-nez v3, :cond_b

    .line 639
    .line 640
    invoke-static {v0}, Lj$/io/FileRetargetClass;->toPath(Ljava/io/File;)Lj$/nio/file/Path;

    .line 641
    .line 642
    .line 643
    move-result-object v0

    .line 644
    invoke-static {v0}, Lj$/nio/file/Files;->deleteIfExists(Lj$/nio/file/Path;)Z

    .line 645
    .line 646
    .line 647
    :cond_b
    invoke-static {v6}, Lj$/io/FileRetargetClass;->toPath(Ljava/io/File;)Lj$/nio/file/Path;

    .line 648
    .line 649
    .line 650
    move-result-object v0

    .line 651
    invoke-static {v0}, Lj$/nio/file/Files;->deleteIfExists(Lj$/nio/file/Path;)Z
    :try_end_5
    .catch Ljava/io/IOException; {:try_start_5 .. :try_end_5} :catch_0

    .line 652
    .line 653
    .line 654
    goto :goto_3

    .line 655
    :catch_0
    move-exception v0

    .line 656
    move-object v11, v0

    .line 657
    sget-object v0, Lqbo;->a:Lxhg;

    .line 658
    .line 659
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 660
    .line 661
    .line 662
    move-result-object v4

    .line 663
    const-string v7, "com/google/android/libraries/inputmethod/mdd/DownloadManager"

    .line 664
    .line 665
    const-string v8, "deleteEmptyDirectory"

    .line 666
    .line 667
    const-string v5, "failed to delete empty directory %s"

    .line 668
    .line 669
    const/16 v9, 0x1f2

    .line 670
    .line 671
    const-string v10, "DownloadManager.java"

    .line 672
    .line 673
    invoke-static/range {v4 .. v11}, La;->cl(Lxhu;Ljava/lang/String;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 674
    .line 675
    .line 676
    goto :goto_3

    .line 677
    :catchall_1
    move-exception v0

    .line 678
    move-object v5, v0

    .line 679
    if-eqz v4, :cond_c

    .line 680
    .line 681
    :try_start_6
    invoke-static {v4}, Lk$$ExternalSyntheticApiModelOutline1;->m(Ljava/nio/file/DirectoryStream;)V
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_2

    .line 682
    .line 683
    .line 684
    goto :goto_2

    .line 685
    :catchall_2
    move-exception v0

    .line 686
    :try_start_7
    invoke-virtual {v5, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 687
    .line 688
    .line 689
    :cond_c
    :goto_2
    throw v5
    :try_end_7
    .catch Ljava/io/IOException; {:try_start_7 .. :try_end_7} :catch_1

    .line 690
    :catch_1
    move-exception v0

    .line 691
    move-object v11, v0

    .line 692
    sget-object v0, Lqbo;->a:Lxhg;

    .line 693
    .line 694
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 695
    .line 696
    .line 697
    move-result-object v4

    .line 698
    const-string v7, "com/google/android/libraries/inputmethod/mdd/DownloadManager"

    .line 699
    .line 700
    const-string v8, "isEmptyDirectory"

    .line 701
    .line 702
    const-string v5, "failed to check if directory %s is empty"

    .line 703
    .line 704
    const/16 v9, 0x1e1

    .line 705
    .line 706
    const-string v10, "DownloadManager.java"

    .line 707
    .line 708
    invoke-static/range {v4 .. v11}, La;->cl(Lxhu;Ljava/lang/String;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 709
    .line 710
    .line 711
    goto :goto_4

    .line 712
    :cond_d
    sget-object v3, Lqbo;->a:Lxhg;

    .line 713
    .line 714
    invoke-virtual {v3}, Lxgw;->c()Lxhu;

    .line 715
    .line 716
    .line 717
    move-result-object v3

    .line 718
    check-cast v3, Lxhd;

    .line 719
    .line 720
    const-string v4, "com/google/android/libraries/inputmethod/mdd/DownloadManager"

    .line 721
    .line 722
    const-string v5, "validateFileGroup"

    .line 723
    .line 724
    const/16 v7, 0x1c1

    .line 725
    .line 726
    invoke-interface {v3, v4, v5, v7, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 727
    .line 728
    .line 729
    move-result-object v0

    .line 730
    check-cast v0, Lxhd;

    .line 731
    .line 732
    const-string v3, "file %s is missing, call maintenance"

    .line 733
    .line 734
    invoke-interface {v0, v3, v6}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 735
    .line 736
    .line 737
    :goto_3
    move v3, v1

    .line 738
    :cond_e
    :goto_4
    add-int/lit8 v2, v2, 0x1

    .line 739
    .line 740
    goto/16 :goto_1

    .line 741
    .line 742
    :cond_f
    if-eqz v3, :cond_10

    .line 743
    .line 744
    check-cast v0, Lqbo;

    .line 745
    .line 746
    iget-object p0, v0, Lqbo;->i:Ltyt;

    .line 747
    .line 748
    const-string p1, "MDD.MAINTENANCE.PERIODIC.GCM.TASK"

    .line 749
    .line 750
    invoke-virtual {p0, p1}, Ltyt;->g(Ljava/lang/String;)Lycb;

    .line 751
    .line 752
    .line 753
    move-result-object p0

    .line 754
    invoke-static {p0}, Lybv;->v(Lycb;)Lybv;

    .line 755
    .line 756
    .line 757
    move-result-object p0

    .line 758
    new-instance p1, Lqbv;

    .line 759
    .line 760
    invoke-direct {p1, v1}, Lqbv;-><init>(I)V

    .line 761
    .line 762
    .line 763
    sget-object v0, Lyav;->a:Lyav;

    .line 764
    .line 765
    invoke-virtual {p0, p1, v0}, Lybv;->w(Lwqz;Ljava/util/concurrent/Executor;)Lybv;

    .line 766
    .line 767
    .line 768
    move-result-object p0

    .line 769
    goto :goto_6

    .line 770
    :cond_10
    sget-object p0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 771
    .line 772
    new-instance p1, Lybx;

    .line 773
    .line 774
    invoke-direct {p1, p0}, Lybx;-><init>(Ljava/lang/Object;)V

    .line 775
    .line 776
    .line 777
    :goto_5
    move-object p0, p1

    .line 778
    :goto_6
    return-object p0

    .line 779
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
