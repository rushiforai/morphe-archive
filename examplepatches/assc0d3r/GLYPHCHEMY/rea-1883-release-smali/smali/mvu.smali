.class public final synthetic Lmvu;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 12
    iput p2, p0, Lmvu;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lmvu;->a:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Lnqt;I)V
    .locals 0

    .line 1
    iput p2, p0, Lmvu;->$cid:I

    .line 2
    .line 3
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lmvu;->a:Ljava/lang/Object;

    .line 7
    .line 8
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method public constructor <init>(Lnqu;I)V
    .locals 0

    .line 13
    iput p2, p0, Lmvu;->$cid:I

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Lmvu;->a:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method


# virtual methods
.method public final run()V
    .locals 7

    .line 1
    iget v0, p0, Lmvu;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const/4 v2, 0x1

    .line 5
    const/4 v3, 0x0

    .line 6
    packed-switch v0, :pswitch_data_0

    .line 7
    .line 8
    .line 9
    iget-object p0, p0, Lmvu;->a:Ljava/lang/Object;

    .line 10
    .line 11
    check-cast p0, Lnti;

    .line 12
    .line 13
    iget-object p0, p0, Lnti;->a:Lntb;

    .line 14
    .line 15
    instance-of v0, p0, Lnva;

    .line 16
    .line 17
    if-eqz v0, :cond_8

    .line 18
    .line 19
    check-cast p0, Lnva;

    .line 20
    .line 21
    iget-object p0, p0, Lnva;->b:Lnun;

    .line 22
    .line 23
    invoke-virtual {p0}, Lnun;->c()V

    .line 24
    .line 25
    .line 26
    return-void

    .line 27
    :pswitch_0
    iget-object p0, p0, Lmvu;->a:Ljava/lang/Object;

    .line 28
    .line 29
    move-object v0, p0

    .line 30
    check-cast v0, Lnqu;

    .line 31
    .line 32
    iput-boolean v3, v0, Lnqu;->a:Z

    .line 33
    .line 34
    check-cast p0, Lnqt;

    .line 35
    .line 36
    invoke-virtual {p0}, Lnqt;->q()V

    .line 37
    .line 38
    .line 39
    return-void

    .line 40
    :pswitch_1
    iget-object v0, p0, Lmvu;->a:Ljava/lang/Object;

    .line 41
    .line 42
    move-object p0, v0

    .line 43
    check-cast p0, Lnqt;

    .line 44
    .line 45
    iget-object v4, p0, Lnqt;->o:Lnqr;

    .line 46
    .line 47
    if-eqz v4, :cond_1

    .line 48
    .line 49
    iput-boolean v2, v4, Lnpo;->d:Z

    .line 50
    .line 51
    iget-object v5, v4, Lnpo;->b:Lycb;

    .line 52
    .line 53
    if-eqz v5, :cond_0

    .line 54
    .line 55
    iget-object v4, v4, Lnpo;->b:Lycb;

    .line 56
    .line 57
    invoke-interface {v4, v3}, Lycb;->cancel(Z)Z

    .line 58
    .line 59
    .line 60
    :cond_0
    iput-object v1, p0, Lnqt;->o:Lnqr;

    .line 61
    .line 62
    :cond_1
    monitor-enter v0

    .line 63
    :try_start_0
    move-object v1, v0

    .line 64
    check-cast v1, Lnqt;

    .line 65
    .line 66
    iget-object v1, v1, Lnqt;->i:Ljava/util/List;

    .line 67
    .line 68
    invoke-interface {v1}, Ljava/util/List;->isEmpty()Z

    .line 69
    .line 70
    .line 71
    move-result v3

    .line 72
    if-eqz v3, :cond_2

    .line 73
    .line 74
    move-object p0, v0

    .line 75
    check-cast p0, Lnqt;

    .line 76
    .line 77
    invoke-virtual {p0}, Lnqt;->o()V

    .line 78
    .line 79
    .line 80
    monitor-exit v0

    .line 81
    return-void

    .line 82
    :cond_2
    move-object v3, v0

    .line 83
    check-cast v3, Lnqt;

    .line 84
    .line 85
    iget v3, v3, Lnqt;->l:I

    .line 86
    .line 87
    move-object v4, v0

    .line 88
    check-cast v4, Lnqt;

    .line 89
    .line 90
    iget-boolean v4, v4, Lnqt;->k:Z

    .line 91
    .line 92
    if-nez v4, :cond_3

    .line 93
    .line 94
    move-object v4, v0

    .line 95
    check-cast v4, Lnqt;

    .line 96
    .line 97
    iget-object v4, v4, Lnqt;->j:Ljava/util/Set;

    .line 98
    .line 99
    invoke-interface {v4}, Ljava/util/Set;->isEmpty()Z

    .line 100
    .line 101
    .line 102
    move-result v5

    .line 103
    if-nez v5, :cond_3

    .line 104
    .line 105
    new-instance v1, Ljava/util/ArrayList;

    .line 106
    .line 107
    invoke-direct {v1, v4}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

    .line 108
    .line 109
    .line 110
    goto :goto_0

    .line 111
    :cond_3
    new-instance v4, Ljava/util/ArrayList;

    .line 112
    .line 113
    invoke-direct {v4, v1}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

    .line 114
    .line 115
    .line 116
    move-object v1, v4

    .line 117
    :goto_0
    invoke-interface {v1}, Ljava/util/List;->isEmpty()Z

    .line 118
    .line 119
    .line 120
    move-result v4

    .line 121
    if-eqz v4, :cond_4

    .line 122
    .line 123
    move-object p0, v0

    .line 124
    check-cast p0, Lnqt;

    .line 125
    .line 126
    invoke-virtual {p0}, Lnqt;->o()V

    .line 127
    .line 128
    .line 129
    monitor-exit v0

    .line 130
    return-void

    .line 131
    :cond_4
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 132
    new-instance v0, Lnqr;

    .line 133
    .line 134
    invoke-direct {v0, p0, v1, v3}, Lnqr;-><init>(Lnqt;Ljava/util/List;I)V

    .line 135
    .line 136
    .line 137
    iput-object v0, p0, Lnqt;->o:Lnqr;

    .line 138
    .line 139
    iget-object p0, p0, Lnqt;->o:Lnqr;

    .line 140
    .line 141
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 142
    .line 143
    .line 144
    move-result-object v0

    .line 145
    const/16 v1, 0xa

    .line 146
    .line 147
    invoke-virtual {v0, v1}, Lnqa;->b(I)Lycf;

    .line 148
    .line 149
    .line 150
    move-result-object v0

    .line 151
    iget v3, p0, Lnpo;->c:I

    .line 152
    .line 153
    if-nez v3, :cond_5

    .line 154
    .line 155
    iput v2, p0, Lnpo;->c:I

    .line 156
    .line 157
    new-instance v2, Lcyj;

    .line 158
    .line 159
    invoke-direct {v2, p0, v1}, Lcyj;-><init>(Ljava/lang/Object;I)V

    .line 160
    .line 161
    .line 162
    invoke-interface {v0, v2}, Lyce;->hW(Ljava/util/concurrent/Callable;)Lycb;

    .line 163
    .line 164
    .line 165
    move-result-object v1

    .line 166
    iput-object v1, p0, Lnpo;->b:Lycb;

    .line 167
    .line 168
    iget-object v1, p0, Lnpo;->b:Lycb;

    .line 169
    .line 170
    new-instance v2, Lmvu;

    .line 171
    .line 172
    const/16 v3, 0x10

    .line 173
    .line 174
    invoke-direct {v2, p0, v3}, Lmvu;-><init>(Ljava/lang/Object;I)V

    .line 175
    .line 176
    .line 177
    invoke-interface {v1, v2, v0}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 178
    .line 179
    .line 180
    return-void

    .line 181
    :cond_5
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 182
    .line 183
    const-string v0, "Cannot execute task: the task is already submitted."

    .line 184
    .line 185
    invoke-direct {p0, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 186
    .line 187
    .line 188
    throw p0

    .line 189
    :goto_1
    :try_start_1
    monitor-exit v0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 190
    throw p0

    .line 191
    :catchall_0
    move-exception p0

    .line 192
    goto :goto_1

    .line 193
    :pswitch_2
    iget-object p0, p0, Lmvu;->a:Ljava/lang/Object;

    .line 194
    .line 195
    check-cast p0, Lnpu;

    .line 196
    .line 197
    iget-object p0, p0, Lnpu;->a:Lycd;

    .line 198
    .line 199
    invoke-interface {p0, v3}, Lycd;->cancel(Z)Z

    .line 200
    .line 201
    .line 202
    return-void

    .line 203
    :pswitch_3
    iget-object p0, p0, Lmvu;->a:Ljava/lang/Object;

    .line 204
    .line 205
    check-cast p0, Lnpo;

    .line 206
    .line 207
    invoke-virtual {p0}, Lnpo;->b()V

    .line 208
    .line 209
    .line 210
    return-void

    .line 211
    :pswitch_4
    iget-object p0, p0, Lmvu;->a:Ljava/lang/Object;

    .line 212
    .line 213
    check-cast p0, Lnoa;

    .line 214
    .line 215
    iget-object v0, p0, Lnoa;->f:Lj$/time/Instant;

    .line 216
    .line 217
    if-nez v0, :cond_8

    .line 218
    .line 219
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 220
    .line 221
    .line 222
    move-result-object v0

    .line 223
    iput-object v0, p0, Lnoa;->f:Lj$/time/Instant;

    .line 224
    .line 225
    iget-boolean v0, p0, Lnoa;->e:Z

    .line 226
    .line 227
    if-eqz v0, :cond_8

    .line 228
    .line 229
    invoke-virtual {p0}, Lnoa;->d()V

    .line 230
    .line 231
    .line 232
    return-void

    .line 233
    :pswitch_5
    new-instance v0, Lgko;

    .line 234
    .line 235
    const/16 v2, 0x14

    .line 236
    .line 237
    invoke-direct {v0, v2}, Lgko;-><init>(I)V

    .line 238
    .line 239
    .line 240
    iget-object p0, p0, Lmvu;->a:Ljava/lang/Object;

    .line 241
    .line 242
    check-cast p0, Lnoa;

    .line 243
    .line 244
    invoke-virtual {p0, v0}, Lnoa;->b(Lwrm;)V

    .line 245
    .line 246
    .line 247
    iput-object v1, p0, Lnoa;->f:Lj$/time/Instant;

    .line 248
    .line 249
    iget-object v0, p0, Lnoa;->c:Lazo;

    .line 250
    .line 251
    invoke-virtual {v0}, Lazo;->keySet()Ljava/util/Set;

    .line 252
    .line 253
    .line 254
    move-result-object v1

    .line 255
    iget-object v2, p0, Lnoa;->b:Ljava/util/ArrayList;

    .line 256
    .line 257
    invoke-virtual {v2, v1}, Ljava/util/ArrayList;->addAll(Ljava/util/Collection;)Z

    .line 258
    .line 259
    .line 260
    invoke-virtual {p0}, Lnoa;->a()V

    .line 261
    .line 262
    .line 263
    invoke-virtual {v0}, Lbar;->clear()V

    .line 264
    .line 265
    .line 266
    return-void

    .line 267
    :pswitch_6
    iget-object p0, p0, Lmvu;->a:Ljava/lang/Object;

    .line 268
    .line 269
    check-cast p0, Lnls;

    .line 270
    .line 271
    iget-object v0, p0, Lnls;->b:Landroid/content/Context;

    .line 272
    .line 273
    invoke-static {v0}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->getInstance(Landroid/content/Context;)Lcom/google/android/libraries/inputmethod/module/ModuleManager;

    .line 274
    .line 275
    .line 276
    move-result-object v0

    .line 277
    const-class v1, Lmuq;

    .line 278
    .line 279
    invoke-virtual {v0, v1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->a(Ljava/lang/Class;)Lqkk;

    .line 280
    .line 281
    .line 282
    move-result-object v0

    .line 283
    check-cast v0, Lmuq;

    .line 284
    .line 285
    if-eqz v0, :cond_6

    .line 286
    .line 287
    iget-object v1, p0, Lnls;->e:Landroid/util/SparseArray;

    .line 288
    .line 289
    invoke-virtual {v1}, Landroid/util/SparseArray;->size()I

    .line 290
    .line 291
    .line 292
    move-result v2

    .line 293
    move v4, v3

    .line 294
    :goto_2
    if-ge v4, v2, :cond_7

    .line 295
    .line 296
    invoke-virtual {v1, v4}, Landroid/util/SparseArray;->keyAt(I)I

    .line 297
    .line 298
    .line 299
    move-result v5

    .line 300
    invoke-virtual {v1, v4}, Landroid/util/SparseArray;->valueAt(I)Ljava/lang/Object;

    .line 301
    .line 302
    .line 303
    move-result-object v6

    .line 304
    check-cast v6, Lmul;

    .line 305
    .line 306
    invoke-interface {v0, v5, v6}, Lmuq;->d(ILmul;)V

    .line 307
    .line 308
    .line 309
    add-int/lit8 v4, v4, 0x1

    .line 310
    .line 311
    goto :goto_2

    .line 312
    :cond_6
    sget-object v0, Lnls;->a:Lxhg;

    .line 313
    .line 314
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 315
    .line 316
    .line 317
    move-result-object v0

    .line 318
    check-cast v0, Lxhd;

    .line 319
    .line 320
    const-string v1, "com/google/android/libraries/inputmethod/companionwidget/WidgetViewManager"

    .line 321
    .line 322
    const-string v2, "registerAccessPointHolderController"

    .line 323
    .line 324
    const/16 v4, 0x183

    .line 325
    .line 326
    const-string v5, "WidgetViewManager.java"

    .line 327
    .line 328
    invoke-interface {v0, v1, v2, v4, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 329
    .line 330
    .line 331
    move-result-object v0

    .line 332
    check-cast v0, Lxhd;

    .line 333
    .line 334
    const-string v1, "Fail to load IAccessPointsManager for registering holder controllers"

    .line 335
    .line 336
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 337
    .line 338
    .line 339
    :cond_7
    iget-object p0, p0, Lnls;->h:Lnku;

    .line 340
    .line 341
    iget-object v0, p0, Lnku;->a:Lnmh;

    .line 342
    .line 343
    invoke-virtual {v0}, Lnmh;->a()V

    .line 344
    .line 345
    .line 346
    new-instance v1, Lfhl;

    .line 347
    .line 348
    const/16 v2, 0xe

    .line 349
    .line 350
    invoke-direct {v1, v0, v2}, Lfhl;-><init>(Ljava/lang/Object;I)V

    .line 351
    .line 352
    .line 353
    iput-object v1, v0, Lnmh;->c:Lomf;

    .line 354
    .line 355
    sget-object v1, Lmsb;->k:Lomh;

    .line 356
    .line 357
    iget-object v0, v0, Lnmh;->c:Lomf;

    .line 358
    .line 359
    invoke-interface {v1, v0}, Lomh;->i(Lomf;)V

    .line 360
    .line 361
    .line 362
    iget-object v0, p0, Lnku;->b:Lnmg;

    .line 363
    .line 364
    invoke-virtual {v0}, Lnmg;->b()V

    .line 365
    .line 366
    .line 367
    iget-object v0, p0, Lnku;->c:Lnmd;

    .line 368
    .line 369
    invoke-virtual {v0}, Lnmd;->a()V

    .line 370
    .line 371
    .line 372
    sget-object v0, Lrjb;->a:Lqpc;

    .line 373
    .line 374
    invoke-static {v0}, Lqpg;->f(Lqpc;)Z

    .line 375
    .line 376
    .line 377
    move-result v1

    .line 378
    invoke-virtual {p0, v1}, Lnku;->b(Z)V

    .line 379
    .line 380
    .line 381
    iget-object v1, p0, Lnku;->g:Lqpd;

    .line 382
    .line 383
    if-nez v1, :cond_8

    .line 384
    .line 385
    new-instance v1, Lmvu;

    .line 386
    .line 387
    const/4 v2, 0x7

    .line 388
    invoke-direct {v1, p0, v2}, Lmvu;-><init>(Ljava/lang/Object;I)V

    .line 389
    .line 390
    .line 391
    new-instance v2, Lmvu;

    .line 392
    .line 393
    const/16 v4, 0x8

    .line 394
    .line 395
    invoke-direct {v2, p0, v4}, Lmvu;-><init>(Ljava/lang/Object;I)V

    .line 396
    .line 397
    .line 398
    invoke-virtual {v0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 399
    .line 400
    .line 401
    move-result-object v0

    .line 402
    new-instance v4, Lqpf;

    .line 403
    .line 404
    invoke-direct {v4, v3, v1, v2, v0}, Lqpf;-><init>(ZLjava/lang/Runnable;Ljava/lang/Runnable;Ljava/lang/Class;)V

    .line 405
    .line 406
    .line 407
    iput-object v4, p0, Lnku;->g:Lqpd;

    .line 408
    .line 409
    iget-object p0, p0, Lnku;->g:Lqpd;

    .line 410
    .line 411
    sget-object v0, Lnqi;->a:Lnqi;

    .line 412
    .line 413
    invoke-virtual {p0, v0}, Lqpd;->e(Ljava/util/concurrent/Executor;)V

    .line 414
    .line 415
    .line 416
    return-void

    .line 417
    :pswitch_7
    iget-object p0, p0, Lmvu;->a:Ljava/lang/Object;

    .line 418
    .line 419
    check-cast p0, Lnls;

    .line 420
    .line 421
    invoke-virtual {p0}, Lnls;->c()V

    .line 422
    .line 423
    .line 424
    return-void

    .line 425
    :pswitch_8
    iget-object p0, p0, Lmvu;->a:Ljava/lang/Object;

    .line 426
    .line 427
    check-cast p0, Lnlm;

    .line 428
    .line 429
    iget-object p0, p0, Lnlm;->a:Loki;

    .line 430
    .line 431
    if-eqz p0, :cond_8

    .line 432
    .line 433
    invoke-static {p0}, Lmvo;->b(Loki;)V

    .line 434
    .line 435
    .line 436
    return-void

    .line 437
    :pswitch_9
    iget-object p0, p0, Lmvu;->a:Ljava/lang/Object;

    .line 438
    .line 439
    check-cast p0, Lnlm;

    .line 440
    .line 441
    iget-object p0, p0, Lnlm;->a:Loki;

    .line 442
    .line 443
    if-eqz p0, :cond_8

    .line 444
    .line 445
    invoke-virtual {p0}, Loki;->j()Landroid/content/Context;

    .line 446
    .line 447
    .line 448
    move-result-object v0

    .line 449
    new-instance v1, Lnbe;

    .line 450
    .line 451
    const/16 v2, 0xf

    .line 452
    .line 453
    invoke-direct {v1, p0, v2}, Lnbe;-><init>(Ljava/lang/Object;I)V

    .line 454
    .line 455
    .line 456
    const v2, 0x7f14059f

    .line 457
    .line 458
    .line 459
    invoke-static {v0, v2, v1, p0}, Lmvo;->c(Landroid/content/Context;ILjava/lang/Runnable;Loki;)Z

    .line 460
    .line 461
    .line 462
    move-result v0

    .line 463
    if-nez v0, :cond_8

    .line 464
    .line 465
    invoke-static {p0}, Lmvo;->b(Loki;)V

    .line 466
    .line 467
    .line 468
    goto :goto_3

    .line 469
    :pswitch_a
    iget-object p0, p0, Lmvu;->a:Ljava/lang/Object;

    .line 470
    .line 471
    check-cast p0, Lnli;

    .line 472
    .line 473
    invoke-virtual {p0}, Lnli;->b()V

    .line 474
    .line 475
    .line 476
    goto :goto_3

    .line 477
    :pswitch_b
    iget-object p0, p0, Lmvu;->a:Ljava/lang/Object;

    .line 478
    .line 479
    check-cast p0, Lnku;

    .line 480
    .line 481
    invoke-virtual {p0, v3}, Lnku;->b(Z)V

    .line 482
    .line 483
    .line 484
    goto :goto_3

    .line 485
    :pswitch_c
    iget-object p0, p0, Lmvu;->a:Ljava/lang/Object;

    .line 486
    .line 487
    check-cast p0, Lnku;

    .line 488
    .line 489
    invoke-virtual {p0, v2}, Lnku;->b(Z)V

    .line 490
    .line 491
    .line 492
    goto :goto_3

    .line 493
    :pswitch_d
    sget-object v0, Lniy;->a:Lnik;

    .line 494
    .line 495
    :try_start_2
    const-string v0, "com.google.android.libraries.inputmethod.cache.module.AutoDirectoryCleanerModule$DirectoryAutoCleanerTaskWorker"

    .line 496
    .line 497
    invoke-static {v0}, Ljava/lang/Class;->forName(Ljava/lang/String;)Ljava/lang/Class;
    :try_end_2
    .catch Ljava/lang/ClassNotFoundException; {:try_start_2 .. :try_end_2} :catch_0

    .line 498
    .line 499
    .line 500
    goto :goto_3

    .line 501
    :catch_0
    iget-object p0, p0, Lmvu;->a:Ljava/lang/Object;

    .line 502
    .line 503
    check-cast p0, Landroid/content/Context;

    .line 504
    .line 505
    invoke-static {p0}, Lniy;->e(Landroid/content/Context;)V

    .line 506
    .line 507
    .line 508
    goto :goto_3

    .line 509
    :pswitch_e
    sget v0, Lnfm;->e:I

    .line 510
    .line 511
    iget-object p0, p0, Lmvu;->a:Ljava/lang/Object;

    .line 512
    .line 513
    check-cast p0, Landroid/content/Context;

    .line 514
    .line 515
    invoke-static {p0}, Lmrb;->b(Landroid/content/Context;)Lmrb;

    .line 516
    .line 517
    .line 518
    goto :goto_3

    .line 519
    :pswitch_f
    iget-object p0, p0, Lmvu;->a:Ljava/lang/Object;

    .line 520
    .line 521
    move-object v0, p0

    .line 522
    check-cast v0, Lmyl;

    .line 523
    .line 524
    iput-object v1, v0, Lmyl;->l:Ljava/lang/Runnable;

    .line 525
    .line 526
    sget-object v1, Lmvj;->a:Lqpc;

    .line 527
    .line 528
    invoke-static {v1}, Lqpg;->g(Lqpc;)Z

    .line 529
    .line 530
    .line 531
    check-cast p0, Lojv;

    .line 532
    .line 533
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 534
    .line 535
    .line 536
    move-result-object p0

    .line 537
    invoke-virtual {p0}, Loki;->A()Lpvz;

    .line 538
    .line 539
    .line 540
    move-result-object p0

    .line 541
    new-instance v1, Lmyk;

    .line 542
    .line 543
    invoke-direct {v1, v0}, Lmyk;-><init>(Lmyl;)V

    .line 544
    .line 545
    .line 546
    iput-object v1, v0, Lmyl;->i:Lpvx;

    .line 547
    .line 548
    iget-object v0, v0, Lmyl;->i:Lpvx;

    .line 549
    .line 550
    invoke-interface {p0, v0}, Lpvz;->l(Lpvx;)V

    .line 551
    .line 552
    .line 553
    goto :goto_3

    .line 554
    :pswitch_10
    iget-object p0, p0, Lmvu;->a:Ljava/lang/Object;

    .line 555
    .line 556
    check-cast p0, Lmyf;

    .line 557
    .line 558
    invoke-virtual {p0, v3}, Lmyf;->z(Z)V

    .line 559
    .line 560
    .line 561
    goto :goto_3

    .line 562
    :pswitch_11
    iget-object p0, p0, Lmvu;->a:Ljava/lang/Object;

    .line 563
    .line 564
    check-cast p0, Lmwr;

    .line 565
    .line 566
    invoke-virtual {p0}, Lmwr;->f()V

    .line 567
    .line 568
    .line 569
    goto :goto_3

    .line 570
    :pswitch_12
    iget-object p0, p0, Lmvu;->a:Ljava/lang/Object;

    .line 571
    .line 572
    check-cast p0, Lmvx;

    .line 573
    .line 574
    iput-boolean v2, p0, Lmvx;->d:Z

    .line 575
    .line 576
    invoke-virtual {p0}, Lmvx;->d()V

    .line 577
    .line 578
    .line 579
    goto :goto_3

    .line 580
    :pswitch_13
    iget-object p0, p0, Lmvu;->a:Ljava/lang/Object;

    .line 581
    .line 582
    check-cast p0, Lmvx;

    .line 583
    .line 584
    iput-boolean v3, p0, Lmvx;->d:Z

    .line 585
    .line 586
    invoke-virtual {p0}, Lmvx;->d()V

    .line 587
    .line 588
    .line 589
    :cond_8
    :goto_3
    return-void

    .line 590
    nop

    .line 591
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
