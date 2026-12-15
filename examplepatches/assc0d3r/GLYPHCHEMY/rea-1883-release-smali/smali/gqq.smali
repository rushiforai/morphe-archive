.class public final synthetic Lgqq;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lyag;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Lgqq;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lgqq;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a()Lycb;
    .locals 11

    .line 1
    const-string v0, "ProcessingQueue initialization timed out; "

    .line 2
    .line 3
    iget v1, p0, Lgqq;->$cid:I

    .line 4
    .line 5
    const/4 v2, 0x4

    .line 6
    const-wide/16 v3, 0x0

    .line 7
    .line 8
    const/16 v5, 0x13

    .line 9
    .line 10
    const/4 v6, 0x0

    .line 11
    const/4 v7, 0x1

    .line 12
    packed-switch v1, :pswitch_data_0

    .line 13
    .line 14
    .line 15
    iget-object p0, p0, Lgqq;->a:Ljava/lang/Object;

    .line 16
    .line 17
    check-cast p0, Luxh;

    .line 18
    .line 19
    invoke-virtual {p0}, Luxh;->n()Z

    .line 20
    .line 21
    .line 22
    move-result v0

    .line 23
    if-eqz v0, :cond_10

    .line 24
    .line 25
    iget-object p0, p0, Luxh;->f:Luww;

    .line 26
    .line 27
    iget-object v0, p0, Luww;->f:Ljava/lang/Object;

    .line 28
    .line 29
    check-cast v0, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 30
    .line 31
    invoke-virtual {v0, v6}, Ljava/util/concurrent/atomic/AtomicBoolean;->getAndSet(Z)Z

    .line 32
    .line 33
    .line 34
    move-result v0

    .line 35
    if-nez v0, :cond_f

    .line 36
    .line 37
    sget-object p0, Lybx;->a:Lycb;

    .line 38
    .line 39
    goto/16 :goto_4

    .line 40
    .line 41
    :pswitch_0
    iget-object p0, p0, Lgqq;->a:Ljava/lang/Object;

    .line 42
    .line 43
    check-cast p0, Luww;

    .line 44
    .line 45
    iget-object v0, p0, Luww;->b:Ljava/lang/Object;

    .line 46
    .line 47
    invoke-interface {v0}, Lwsj;->get()Ljava/lang/Object;

    .line 48
    .line 49
    .line 50
    move-result-object v0

    .line 51
    check-cast v0, Lwrk;

    .line 52
    .line 53
    invoke-virtual {v0}, Lwrk;->f()Z

    .line 54
    .line 55
    .line 56
    move-result v1

    .line 57
    iget-object v2, p0, Luww;->c:Ljava/lang/Object;

    .line 58
    .line 59
    invoke-interface {v2}, Lwsj;->get()Ljava/lang/Object;

    .line 60
    .line 61
    .line 62
    move-result-object v2

    .line 63
    if-eqz v1, :cond_1

    .line 64
    .line 65
    check-cast v2, Lwrk;

    .line 66
    .line 67
    invoke-virtual {v2}, Lwrk;->f()Z

    .line 68
    .line 69
    .line 70
    move-result v1

    .line 71
    if-eqz v1, :cond_1

    .line 72
    .line 73
    new-instance v1, Luwv;

    .line 74
    .line 75
    invoke-virtual {v0}, Lwrk;->b()Ljava/lang/Object;

    .line 76
    .line 77
    .line 78
    move-result-object v0

    .line 79
    invoke-virtual {v2}, Lwrk;->b()Ljava/lang/Object;

    .line 80
    .line 81
    .line 82
    move-result-object v2

    .line 83
    check-cast v2, Ljava/lang/String;

    .line 84
    .line 85
    check-cast v0, Ljava/io/File;

    .line 86
    .line 87
    invoke-direct {v1, v0, v2}, Luwv;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 88
    .line 89
    .line 90
    invoke-virtual {v1}, Luwv;->a()I

    .line 91
    .line 92
    .line 93
    move-result v0

    .line 94
    invoke-virtual {v1}, Luwv;->b()Ljava/io/File;

    .line 95
    .line 96
    .line 97
    move-result-object v2

    .line 98
    invoke-virtual {v2}, Ljava/io/File;->delete()Z

    .line 99
    .line 100
    .line 101
    iput v6, v1, Luwv;->b:I

    .line 102
    .line 103
    iput-boolean v7, v1, Luwv;->c:Z

    .line 104
    .line 105
    iget-object v1, p0, Luww;->g:Ljava/lang/Object;

    .line 106
    .line 107
    invoke-interface {v1}, Lactd;->get()Ljava/lang/Object;

    .line 108
    .line 109
    .line 110
    move-result-object v1

    .line 111
    check-cast v1, Luwx;

    .line 112
    .line 113
    iget v1, v1, Luwx;->c:I

    .line 114
    .line 115
    if-lt v0, v1, :cond_0

    .line 116
    .line 117
    iget-object p0, p0, Luww;->e:Ljava/lang/Object;

    .line 118
    .line 119
    invoke-static {}, Luwd;->a()Luwc;

    .line 120
    .line 121
    .line 122
    move-result-object v0

    .line 123
    sget-object v1, Ladrf;->a:Ladrf;

    .line 124
    .line 125
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 126
    .line 127
    .line 128
    move-result-object v1

    .line 129
    sget-object v2, Ladre;->a:Ladre;

    .line 130
    .line 131
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 132
    .line 133
    .line 134
    move-result-object v2

    .line 135
    invoke-virtual {v2}, Laawz;->O()V

    .line 136
    .line 137
    .line 138
    iget-object v3, v2, Laawz;->b:Laaxe;

    .line 139
    .line 140
    check-cast v3, Ladre;

    .line 141
    .line 142
    const/4 v4, 0x6

    .line 143
    iput v4, v3, Ladre;->c:I

    .line 144
    .line 145
    iget v4, v3, Ladre;->b:I

    .line 146
    .line 147
    or-int/2addr v4, v7

    .line 148
    iput v4, v3, Ladre;->b:I

    .line 149
    .line 150
    invoke-virtual {v1}, Laawz;->O()V

    .line 151
    .line 152
    .line 153
    iget-object v3, v1, Laawz;->b:Laaxe;

    .line 154
    .line 155
    check-cast v3, Ladrf;

    .line 156
    .line 157
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    .line 158
    .line 159
    .line 160
    move-result-object v2

    .line 161
    check-cast v2, Ladre;

    .line 162
    .line 163
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 164
    .line 165
    .line 166
    iput-object v2, v3, Ladrf;->u:Ladre;

    .line 167
    .line 168
    iget v2, v3, Ladrf;->b:I

    .line 169
    .line 170
    const/high16 v4, 0x1000000

    .line 171
    .line 172
    or-int/2addr v2, v4

    .line 173
    iput v2, v3, Ladrf;->b:I

    .line 174
    .line 175
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 176
    .line 177
    .line 178
    move-result-object v1

    .line 179
    check-cast v1, Ladrf;

    .line 180
    .line 181
    invoke-virtual {v0, v1}, Luwc;->g(Ladrf;)V

    .line 182
    .line 183
    .line 184
    invoke-virtual {v0}, Luwc;->a()Luwd;

    .line 185
    .line 186
    .line 187
    move-result-object v0

    .line 188
    check-cast p0, Luwg;

    .line 189
    .line 190
    invoke-virtual {p0, v0}, Luwg;->a(Luwd;)Lycb;

    .line 191
    .line 192
    .line 193
    move-result-object p0

    .line 194
    return-object p0

    .line 195
    :cond_0
    sget-object p0, Lybx;->a:Lycb;

    .line 196
    .line 197
    return-object p0

    .line 198
    :cond_1
    sget-object p0, Lybx;->a:Lycb;

    .line 199
    .line 200
    return-object p0

    .line 201
    :pswitch_1
    iget-object p0, p0, Lgqq;->a:Ljava/lang/Object;

    .line 202
    .line 203
    check-cast p0, Lubv;

    .line 204
    .line 205
    invoke-virtual {p0}, Lubv;->b()Lycb;

    .line 206
    .line 207
    .line 208
    move-result-object p0

    .line 209
    return-object p0

    .line 210
    :pswitch_2
    iget-object p0, p0, Lgqq;->a:Ljava/lang/Object;

    .line 211
    .line 212
    check-cast p0, Ltyt;

    .line 213
    .line 214
    iget-object p0, p0, Ltyt;->c:Lubk;

    .line 215
    .line 216
    iget-object v0, p0, Lubk;->j:Lucz;

    .line 217
    .line 218
    invoke-interface {v0}, Lucz;->c()Lycb;

    .line 219
    .line 220
    .line 221
    move-result-object v0

    .line 222
    invoke-static {v0}, Luds;->d(Lycb;)Luds;

    .line 223
    .line 224
    .line 225
    move-result-object v0

    .line 226
    new-instance v1, Ltyp;

    .line 227
    .line 228
    const/16 v2, 0xc

    .line 229
    .line 230
    invoke-direct {v1, v2}, Ltyp;-><init>(I)V

    .line 231
    .line 232
    .line 233
    iget-object p0, p0, Lubk;->g:Ljava/util/concurrent/Executor;

    .line 234
    .line 235
    invoke-virtual {v0, v1, p0}, Luds;->e(Lwqz;Ljava/util/concurrent/Executor;)Luds;

    .line 236
    .line 237
    .line 238
    move-result-object p0

    .line 239
    return-object p0

    .line 240
    :pswitch_3
    iget-object p0, p0, Lgqq;->a:Ljava/lang/Object;

    .line 241
    .line 242
    move-object v0, p0

    .line 243
    check-cast v0, Lubk;

    .line 244
    .line 245
    invoke-virtual {v0}, Lubk;->e()Lycb;

    .line 246
    .line 247
    .line 248
    move-result-object v1

    .line 249
    invoke-static {v1}, Luds;->d(Lycb;)Luds;

    .line 250
    .line 251
    .line 252
    move-result-object v1

    .line 253
    new-instance v2, Luaq;

    .line 254
    .line 255
    const/4 v3, 0x7

    .line 256
    invoke-direct {v2, p0, v3}, Luaq;-><init>(Ljava/lang/Object;I)V

    .line 257
    .line 258
    .line 259
    iget-object p0, v0, Lubk;->g:Ljava/util/concurrent/Executor;

    .line 260
    .line 261
    invoke-virtual {v1, v2, p0}, Luds;->g(Lyah;Ljava/util/concurrent/Executor;)Luds;

    .line 262
    .line 263
    .line 264
    move-result-object p0

    .line 265
    return-object p0

    .line 266
    :pswitch_4
    iget-object v1, p0, Lgqq;->a:Ljava/lang/Object;

    .line 267
    .line 268
    move-object p0, v1

    .line 269
    check-cast p0, Ltsx;

    .line 270
    .line 271
    iget-object v0, p0, Ltsx;->k:Llbv;

    .line 272
    .line 273
    invoke-virtual {v0}, Llbv;->f()Z

    .line 274
    .line 275
    .line 276
    move-result v0

    .line 277
    iput-boolean v0, p0, Ltsx;->f:Z

    .line 278
    .line 279
    invoke-virtual {p0}, Ltsx;->f()Z

    .line 280
    .line 281
    .line 282
    move-result p0

    .line 283
    const-string v0, "CrossProfileSharedPreferences.java"

    .line 284
    .line 285
    if-nez p0, :cond_2

    .line 286
    .line 287
    sget-object p0, Ltsx;->a:Lxhg;

    .line 288
    .line 289
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 290
    .line 291
    .line 292
    move-result-object p0

    .line 293
    check-cast p0, Lxhd;

    .line 294
    .line 295
    const-string v1, "com/google/android/libraries/inputmethod/workprofile/CrossProfileSharedPreferences"

    .line 296
    .line 297
    const-string v2, "syncAllAllowedPreferencesInternal"

    .line 298
    .line 299
    const/16 v3, 0x114

    .line 300
    .line 301
    invoke-interface {p0, v1, v2, v3, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 302
    .line 303
    .line 304
    move-result-object p0

    .line 305
    check-cast p0, Lxhd;

    .line 306
    .line 307
    const-string v0, "Cannot make cross profile calls to full sync preferences"

    .line 308
    .line 309
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 310
    .line 311
    .line 312
    new-instance p0, Ltsw;

    .line 313
    .line 314
    invoke-direct {p0}, Ltsw;-><init>()V

    .line 315
    .line 316
    .line 317
    invoke-static {p0}, Lorm;->k(Ljava/lang/Throwable;)Lorm;

    .line 318
    .line 319
    .line 320
    move-result-object p0

    .line 321
    return-object p0

    .line 322
    :cond_2
    monitor-enter v1

    .line 323
    :try_start_0
    move-object p0, v1

    .line 324
    check-cast p0, Ltsx;

    .line 325
    .line 326
    iget-object p0, p0, Ltsx;->j:Lycb;

    .line 327
    .line 328
    if-eqz p0, :cond_3

    .line 329
    .line 330
    invoke-interface {p0}, Lycb;->isDone()Z

    .line 331
    .line 332
    .line 333
    move-result v3

    .line 334
    if-nez v3, :cond_3

    .line 335
    .line 336
    sget-object v2, Ltsx;->a:Lxhg;

    .line 337
    .line 338
    invoke-virtual {v2}, Lxgw;->b()Lxhu;

    .line 339
    .line 340
    .line 341
    move-result-object v2

    .line 342
    check-cast v2, Lxhd;

    .line 343
    .line 344
    const-string v3, "com/google/android/libraries/inputmethod/workprofile/CrossProfileSharedPreferences"

    .line 345
    .line 346
    const-string v4, "syncAllAllowedPreferencesInternal"

    .line 347
    .line 348
    const/16 v5, 0x11b

    .line 349
    .line 350
    invoke-interface {v2, v3, v4, v5, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 351
    .line 352
    .line 353
    move-result-object v0

    .line 354
    check-cast v0, Lxhd;

    .line 355
    .line 356
    const-string v2, "Skip full sync because there is already a full sync in progress"

    .line 357
    .line 358
    invoke-interface {v0, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 359
    .line 360
    .line 361
    monitor-exit v1

    .line 362
    return-object p0

    .line 363
    :cond_3
    move-object p0, v1

    .line 364
    check-cast p0, Ltsx;

    .line 365
    .line 366
    iput-boolean v6, p0, Ltsx;->h:Z

    .line 367
    .line 368
    move-object p0, v1

    .line 369
    check-cast p0, Ltsx;

    .line 370
    .line 371
    iget-object p0, p0, Ltsx;->l:Lucg;

    .line 372
    .line 373
    invoke-virtual {p0}, Lucg;->C()Lya;

    .line 374
    .line 375
    .line 376
    move-result-object p0

    .line 377
    new-instance v0, Ltss;

    .line 378
    .line 379
    move-object v3, v1

    .line 380
    check-cast v3, Ltsx;

    .line 381
    .line 382
    iget-object v3, v3, Ltsx;->c:Ltst;

    .line 383
    .line 384
    move-object v4, v1

    .line 385
    check-cast v4, Ltsx;

    .line 386
    .line 387
    iget-object v4, v4, Ltsx;->b:Landroid/content/SharedPreferences;

    .line 388
    .line 389
    invoke-direct {v0, v3, v4}, Ltss;-><init>(Ltst;Landroid/content/SharedPreferences;)V

    .line 390
    .line 391
    .line 392
    sget-object v3, Lttp;->a:Lttp;

    .line 393
    .line 394
    const-class v3, Llcs;

    .line 395
    .line 396
    new-instance v8, Landroid/os/Bundle;

    .line 397
    .line 398
    invoke-virtual {v3}, Ljava/lang/Class;->getClassLoader()Ljava/lang/ClassLoader;

    .line 399
    .line 400
    .line 401
    move-result-object v3

    .line 402
    invoke-direct {v8, v3}, Landroid/os/Bundle;-><init>(Ljava/lang/ClassLoader;)V

    .line 403
    .line 404
    .line 405
    const-string v3, "com.google.android.libraries.inputmethod.workprofile.AllowedSharedPreferences"

    .line 406
    .line 407
    sget-object v4, Lttp;->b:Llcs;

    .line 408
    .line 409
    invoke-static {v3}, Llct;->a(Ljava/lang/String;)Llct;

    .line 410
    .line 411
    .line 412
    move-result-object v3

    .line 413
    const-string v5, "allowedSharedPreferences"

    .line 414
    .line 415
    invoke-interface {v4, v8, v5, v0, v3}, Llcs;->c(Landroid/os/Bundle;Ljava/lang/String;Ljava/lang/Object;Llct;)V

    .line 416
    .line 417
    .line 418
    const-string v0, "java.lang.Void"

    .line 419
    .line 420
    invoke-static {v0}, Llct;->a(Ljava/lang/String;)Llct;

    .line 421
    .line 422
    .line 423
    move-result-object v0

    .line 424
    new-instance v9, Llce;

    .line 425
    .line 426
    invoke-direct {v9, v4, v0}, Llce;-><init>(Llcs;Llct;)V

    .line 427
    .line 428
    .line 429
    iget-object p0, p0, Lya;->a:Ljava/lang/Object;

    .line 430
    .line 431
    check-cast p0, Llbv;

    .line 432
    .line 433
    invoke-virtual {p0}, Llbv;->a()Llcd;

    .line 434
    .line 435
    .line 436
    move-result-object v4

    .line 437
    iget-object v10, v9, Llce;->c:Lyco;

    .line 438
    .line 439
    const-wide v5, -0x3098796f114221f1L    # -3.325297910010015E74

    .line 440
    .line 441
    .line 442
    .line 443
    .line 444
    const/16 v7, 0x8

    .line 445
    .line 446
    invoke-virtual/range {v4 .. v10}, Llcd;->p(JILandroid/os/Bundle;Llce;Ljava/lang/Object;)V

    .line 447
    .line 448
    .line 449
    new-instance p0, Lszs;

    .line 450
    .line 451
    const/16 v0, 0x12

    .line 452
    .line 453
    invoke-direct {p0, v1, v0}, Lszs;-><init>(Ljava/lang/Object;I)V

    .line 454
    .line 455
    .line 456
    sget-object v0, Lyav;->a:Lyav;

    .line 457
    .line 458
    invoke-static {v10, p0, v0}, Lyab;->f(Lycb;Lwqz;Ljava/util/concurrent/Executor;)Lycb;

    .line 459
    .line 460
    .line 461
    move-result-object p0

    .line 462
    const-class v3, Ljava/lang/Throwable;

    .line 463
    .line 464
    new-instance v4, Ltgh;

    .line 465
    .line 466
    invoke-direct {v4, v1, v2}, Ltgh;-><init>(Ljava/lang/Object;I)V

    .line 467
    .line 468
    .line 469
    invoke-static {p0, v3, v4, v0}, Lxzi;->g(Lycb;Ljava/lang/Class;Lyah;Ljava/util/concurrent/Executor;)Lycb;

    .line 470
    .line 471
    .line 472
    move-result-object p0

    .line 473
    sget-object v0, Lttt;->m:Lttt;

    .line 474
    .line 475
    const-string v2, ""

    .line 476
    .line 477
    invoke-static {v10, v0, v2}, Ltts;->e(Lycb;Lttt;Ljava/lang/String;)V

    .line 478
    .line 479
    .line 480
    move-object v0, v1

    .line 481
    check-cast v0, Ltsx;

    .line 482
    .line 483
    iput-object p0, v0, Ltsx;->j:Lycb;

    .line 484
    .line 485
    monitor-exit v1

    .line 486
    return-object p0

    .line 487
    :goto_0
    monitor-exit v1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 488
    throw p0

    .line 489
    :catchall_0
    move-exception v0

    .line 490
    move-object p0, v0

    .line 491
    goto :goto_0

    .line 492
    :pswitch_5
    iget-object p0, p0, Lgqq;->a:Ljava/lang/Object;

    .line 493
    .line 494
    invoke-interface {p0}, Ljava/util/concurrent/Callable;->call()Ljava/lang/Object;

    .line 495
    .line 496
    .line 497
    move-result-object p0

    .line 498
    invoke-static {p0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 499
    .line 500
    .line 501
    move-result-object p0

    .line 502
    return-object p0

    .line 503
    :pswitch_6
    iget-object p0, p0, Lgqq;->a:Ljava/lang/Object;

    .line 504
    .line 505
    check-cast p0, Ltgj;

    .line 506
    .line 507
    iget-object v0, p0, Ltgj;->k:Ltfz;

    .line 508
    .line 509
    iget-boolean v1, v0, Ltfz;->r:Z

    .line 510
    .line 511
    if-nez v1, :cond_4

    .line 512
    .line 513
    iget-object v1, v0, Ltfz;->m:Ljava/util/concurrent/atomic/AtomicReference;

    .line 514
    .line 515
    sget-object v2, Ltfy;->f:Ltfy;

    .line 516
    .line 517
    invoke-virtual {v1, v2}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 518
    .line 519
    .line 520
    iput-boolean v7, v0, Ltfz;->r:Z

    .line 521
    .line 522
    iget-object v0, v0, Ltfz;->e:Ltad;

    .line 523
    .line 524
    sget-object v1, Lxed;->a:Lwyx;

    .line 525
    .line 526
    invoke-static {v1}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 527
    .line 528
    .line 529
    move-result-object v1

    .line 530
    invoke-interface {v0, v1}, Ltad;->i(Lycb;)V

    .line 531
    .line 532
    .line 533
    :cond_4
    sget-object v0, Lybx;->a:Lycb;

    .line 534
    .line 535
    invoke-virtual {p0, v0}, Ltgj;->a(Lycb;)Lycb;

    .line 536
    .line 537
    .line 538
    move-result-object p0

    .line 539
    return-object p0

    .line 540
    :pswitch_7
    iget-object p0, p0, Lgqq;->a:Ljava/lang/Object;

    .line 541
    .line 542
    sget-object v0, Lybx;->a:Lycb;

    .line 543
    .line 544
    check-cast p0, Ltgj;

    .line 545
    .line 546
    invoke-virtual {p0, v0}, Ltgj;->a(Lycb;)Lycb;

    .line 547
    .line 548
    .line 549
    move-result-object p0

    .line 550
    return-object p0

    .line 551
    :pswitch_8
    iget-object p0, p0, Lgqq;->a:Ljava/lang/Object;

    .line 552
    .line 553
    move-object v1, p0

    .line 554
    check-cast v1, Ltgj;

    .line 555
    .line 556
    iget-object v1, v1, Ltgj;->g:Ljava/lang/Object;

    .line 557
    .line 558
    monitor-enter v1

    .line 559
    :try_start_1
    move-object v2, p0

    .line 560
    check-cast v2, Ltgj;

    .line 561
    .line 562
    iget-object v2, v2, Ltgj;->i:Ltge;

    .line 563
    .line 564
    sget-object v3, Ltge;->b:Ltge;

    .line 565
    .line 566
    invoke-virtual {v2, v3}, Ltge;->equals(Ljava/lang/Object;)Z

    .line 567
    .line 568
    .line 569
    move-result v2

    .line 570
    if-nez v2, :cond_5

    .line 571
    .line 572
    monitor-exit v1
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 573
    sget-object p0, Lybx;->a:Lycb;

    .line 574
    .line 575
    return-object p0

    .line 576
    :cond_5
    :try_start_2
    new-instance v2, Ljava/util/concurrent/TimeoutException;

    .line 577
    .line 578
    check-cast p0, Ltgj;

    .line 579
    .line 580
    invoke-virtual {p0}, Ltgj;->b()Ljava/lang/String;

    .line 581
    .line 582
    .line 583
    move-result-object p0

    .line 584
    new-instance v3, Ljava/lang/StringBuilder;

    .line 585
    .line 586
    invoke-direct {v3, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 587
    .line 588
    .line 589
    invoke-virtual {v3, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 590
    .line 591
    .line 592
    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 593
    .line 594
    .line 595
    move-result-object p0

    .line 596
    invoke-direct {v2, p0}, Ljava/util/concurrent/TimeoutException;-><init>(Ljava/lang/String;)V

    .line 597
    .line 598
    .line 599
    throw v2

    .line 600
    :goto_1
    monitor-exit v1
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 601
    throw p0

    .line 602
    :catchall_1
    move-exception v0

    .line 603
    move-object p0, v0

    .line 604
    goto :goto_1

    .line 605
    :pswitch_9
    iget-object p0, p0, Lgqq;->a:Ljava/lang/Object;

    .line 606
    .line 607
    check-cast p0, Ltgj;

    .line 608
    .line 609
    iget-object v0, p0, Ltgj;->k:Ltfz;

    .line 610
    .line 611
    if-nez v0, :cond_6

    .line 612
    .line 613
    sget-object p0, Lybx;->a:Lycb;

    .line 614
    .line 615
    return-object p0

    .line 616
    :cond_6
    invoke-virtual {p0}, Ltgj;->f()Lya;

    .line 617
    .line 618
    .line 619
    move-result-object v0

    .line 620
    if-nez v0, :cond_7

    .line 621
    .line 622
    sget-object p0, Lybx;->a:Lycb;

    .line 623
    .line 624
    return-object p0

    .line 625
    :cond_7
    iget-object v1, p0, Ltgj;->f:Ljava/util/Deque;

    .line 626
    .line 627
    invoke-interface {v1}, Ljava/util/Deque;->isEmpty()Z

    .line 628
    .line 629
    .line 630
    move-result v1

    .line 631
    xor-int/2addr v1, v7

    .line 632
    invoke-virtual {p0, v0, v1}, Ltgj;->g(Lya;Z)Lycb;

    .line 633
    .line 634
    .line 635
    move-result-object p0

    .line 636
    return-object p0

    .line 637
    :pswitch_a
    iget-object p0, p0, Lgqq;->a:Ljava/lang/Object;

    .line 638
    .line 639
    move-object v0, p0

    .line 640
    check-cast v0, Ltfk;

    .line 641
    .line 642
    iget-object v1, v0, Ltfk;->n:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 643
    .line 644
    invoke-virtual {v1}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 645
    .line 646
    .line 647
    move-result v2

    .line 648
    if-eqz v2, :cond_8

    .line 649
    .line 650
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 651
    .line 652
    new-array v1, v7, [Ljava/lang/Object;

    .line 653
    .line 654
    aput-object p0, v1, v6

    .line 655
    .line 656
    const-string p0, "Cannot start %s, because it\'s already stopped"

    .line 657
    .line 658
    invoke-static {p0, v1}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 659
    .line 660
    .line 661
    move-result-object p0

    .line 662
    invoke-direct {v0, p0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 663
    .line 664
    .line 665
    invoke-static {v0}, Lxku;->ah(Ljava/lang/Throwable;)Lycb;

    .line 666
    .line 667
    .line 668
    move-result-object p0

    .line 669
    return-object p0

    .line 670
    :cond_8
    new-instance v2, Lakz;

    .line 671
    .line 672
    invoke-direct {v2, p0, v5}, Lakz;-><init>(Ljava/lang/Object;I)V

    .line 673
    .line 674
    .line 675
    invoke-static {v2}, Lbou;->C(Lbdk;)Lycb;

    .line 676
    .line 677
    .line 678
    move-result-object p0

    .line 679
    new-instance v2, Llax;

    .line 680
    .line 681
    invoke-direct {v2, v5}, Llax;-><init>(I)V

    .line 682
    .line 683
    .line 684
    iget-object v5, v0, Ltfk;->p:Ljava/util/concurrent/Executor;

    .line 685
    .line 686
    const-class v6, Ljava/lang/Throwable;

    .line 687
    .line 688
    invoke-static {p0, v6, v2, v5}, Lxzi;->g(Lycb;Ljava/lang/Class;Lyah;Ljava/util/concurrent/Executor;)Lycb;

    .line 689
    .line 690
    .line 691
    move-result-object p0

    .line 692
    invoke-virtual {v1}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 693
    .line 694
    .line 695
    move-result v1

    .line 696
    const-string v2, "AsrSession.java"

    .line 697
    .line 698
    if-eqz v1, :cond_9

    .line 699
    .line 700
    sget-object v1, Ltfk;->a:Lxhg;

    .line 701
    .line 702
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 703
    .line 704
    .line 705
    move-result-object v1

    .line 706
    check-cast v1, Lxhd;

    .line 707
    .line 708
    const-string v3, "com/google/android/libraries/inputmethod/voice/smartdictation/service/oration/AsrSession"

    .line 709
    .line 710
    const-string v4, "start"

    .line 711
    .line 712
    const/16 v5, 0xd5

    .line 713
    .line 714
    invoke-interface {v1, v3, v4, v5, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 715
    .line 716
    .line 717
    move-result-object v1

    .line 718
    check-cast v1, Lxhd;

    .line 719
    .line 720
    iget-object v0, v0, Ltfk;->q:Ljava/lang/String;

    .line 721
    .line 722
    const-string v2, "%s stopped before ASR client start [SD]"

    .line 723
    .line 724
    invoke-interface {v1, v2, v0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 725
    .line 726
    .line 727
    return-object p0

    .line 728
    :cond_9
    sget-object v1, Ltfk;->a:Lxhg;

    .line 729
    .line 730
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 731
    .line 732
    .line 733
    move-result-object v1

    .line 734
    check-cast v1, Lxhd;

    .line 735
    .line 736
    const-string v5, "com/google/android/libraries/inputmethod/voice/smartdictation/service/oration/AsrSession"

    .line 737
    .line 738
    const-string v6, "start"

    .line 739
    .line 740
    const/16 v7, 0xd8

    .line 741
    .line 742
    invoke-interface {v1, v5, v6, v7, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 743
    .line 744
    .line 745
    move-result-object v1

    .line 746
    check-cast v1, Lxhd;

    .line 747
    .line 748
    iget-object v2, v0, Ltfk;->q:Ljava/lang/String;

    .line 749
    .line 750
    iget-object v5, v0, Ltfk;->f:Ltff;

    .line 751
    .line 752
    const-string v6, "%s starting %s [SD]"

    .line 753
    .line 754
    invoke-interface {v5}, Ltff;->a()Ljava/lang/String;

    .line 755
    .line 756
    .line 757
    move-result-object v7

    .line 758
    invoke-interface {v1, v6, v2, v7}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 759
    .line 760
    .line 761
    iget-object v1, v0, Ltfk;->l:Lmph;

    .line 762
    .line 763
    invoke-interface {v1}, Lmph;->a()J

    .line 764
    .line 765
    .line 766
    move-result-wide v1

    .line 767
    iput-wide v1, v0, Ltfk;->C:J

    .line 768
    .line 769
    sget-object v1, Lsnk;->R:Lomh;

    .line 770
    .line 771
    invoke-interface {v1}, Lomh;->g()Ljava/lang/Object;

    .line 772
    .line 773
    .line 774
    move-result-object v1

    .line 775
    check-cast v1, Ljava/lang/Long;

    .line 776
    .line 777
    invoke-virtual {v1}, Ljava/lang/Long;->longValue()J

    .line 778
    .line 779
    .line 780
    move-result-wide v1

    .line 781
    cmp-long v3, v1, v3

    .line 782
    .line 783
    if-lez v3, :cond_a

    .line 784
    .line 785
    invoke-virtual {v0}, Ltfk;->a()V

    .line 786
    .line 787
    .line 788
    iget-object v3, v0, Ltfk;->m:Ljava/util/concurrent/ScheduledExecutorService;

    .line 789
    .line 790
    iget-object v4, v0, Ltfk;->F:Lacjv;

    .line 791
    .line 792
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 793
    .line 794
    .line 795
    new-instance v6, Lsbh;

    .line 796
    .line 797
    const/16 v7, 0xf

    .line 798
    .line 799
    invoke-direct {v6, v4, v7}, Lsbh;-><init>(Ljava/lang/Object;I)V

    .line 800
    .line 801
    .line 802
    sget-object v4, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 803
    .line 804
    check-cast v3, Lnpy;

    .line 805
    .line 806
    invoke-virtual {v3, v6, v1, v2, v4}, Lnpy;->a(Ljava/lang/Runnable;JLjava/util/concurrent/TimeUnit;)Lycd;

    .line 807
    .line 808
    .line 809
    move-result-object v1

    .line 810
    iput-object v1, v0, Ltfk;->x:Ljava/util/concurrent/ScheduledFuture;

    .line 811
    .line 812
    :cond_a
    invoke-interface {v5}, Ltff;->c()V

    .line 813
    .line 814
    .line 815
    iget-object v1, v0, Ltfk;->c:Ltfo;

    .line 816
    .line 817
    invoke-interface {v1, v0}, Ltfo;->e(Ltfk;)V

    .line 818
    .line 819
    .line 820
    return-object p0

    .line 821
    :pswitch_b
    iget-object p0, p0, Lgqq;->a:Ljava/lang/Object;

    .line 822
    .line 823
    sget v0, Ltbk;->h:I

    .line 824
    .line 825
    invoke-static {p0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 826
    .line 827
    .line 828
    move-result-object p0

    .line 829
    return-object p0

    .line 830
    :pswitch_c
    sget-object v0, Lszy;->a:Lxhg;

    .line 831
    .line 832
    iget-object p0, p0, Lgqq;->a:Ljava/lang/Object;

    .line 833
    .line 834
    return-object p0

    .line 835
    :pswitch_d
    iget-object p0, p0, Lgqq;->a:Ljava/lang/Object;

    .line 836
    .line 837
    check-cast p0, Lsxy;

    .line 838
    .line 839
    invoke-virtual {p0}, Lsxy;->c()Lycb;

    .line 840
    .line 841
    .line 842
    move-result-object p0

    .line 843
    return-object p0

    .line 844
    :pswitch_e
    iget-object p0, p0, Lgqq;->a:Ljava/lang/Object;

    .line 845
    .line 846
    sget-object v0, Lkyd;->a:Lkyd;

    .line 847
    .line 848
    move-object v1, p0

    .line 849
    check-cast v1, Lsxy;

    .line 850
    .line 851
    iput-object v0, v1, Lsxy;->p:Lkyd;

    .line 852
    .line 853
    iget-object v0, v1, Lsxy;->u:Llhc;

    .line 854
    .line 855
    invoke-virtual {v0}, Llhc;->S()V

    .line 856
    .line 857
    .line 858
    iget-object v0, v1, Lsxy;->t:Luci;

    .line 859
    .line 860
    invoke-virtual {v0}, Luci;->o()V

    .line 861
    .line 862
    .line 863
    sget-object v0, Labat;->H:Labat;

    .line 864
    .line 865
    invoke-virtual {v1, v0}, Lsxy;->a(Labat;)Lycb;

    .line 866
    .line 867
    .line 868
    move-result-object v0

    .line 869
    new-instance v3, Lsrt;

    .line 870
    .line 871
    invoke-direct {v3, p0, v2}, Lsrt;-><init>(Ljava/lang/Object;I)V

    .line 872
    .line 873
    .line 874
    iget-object p0, v1, Lsxy;->k:Lycf;

    .line 875
    .line 876
    invoke-static {v0, v3, p0}, Lyab;->g(Lycb;Lyah;Ljava/util/concurrent/Executor;)Lycb;

    .line 877
    .line 878
    .line 879
    move-result-object p0

    .line 880
    return-object p0

    .line 881
    :pswitch_f
    iget-object p0, p0, Lgqq;->a:Ljava/lang/Object;

    .line 882
    .line 883
    invoke-interface {p0}, Lsos;->d()Lycb;

    .line 884
    .line 885
    .line 886
    move-result-object p0

    .line 887
    return-object p0

    .line 888
    :pswitch_10
    iget-object p0, p0, Lgqq;->a:Ljava/lang/Object;

    .line 889
    .line 890
    sget v0, Lmpr;->a:I

    .line 891
    .line 892
    sget-object v0, Lyav;->a:Lyav;

    .line 893
    .line 894
    invoke-static {p0, v0}, Lxku;->am(Ljava/util/concurrent/Callable;Ljava/util/concurrent/Executor;)Lycb;

    .line 895
    .line 896
    .line 897
    move-result-object p0

    .line 898
    return-object p0

    .line 899
    :pswitch_11
    iget-object p0, p0, Lgqq;->a:Ljava/lang/Object;

    .line 900
    .line 901
    check-cast p0, Lkgo;

    .line 902
    .line 903
    invoke-virtual {p0}, Lkgo;->e()Lycb;

    .line 904
    .line 905
    .line 906
    move-result-object p0

    .line 907
    return-object p0

    .line 908
    :pswitch_12
    iget-object p0, p0, Lgqq;->a:Ljava/lang/Object;

    .line 909
    .line 910
    move-object v0, p0

    .line 911
    check-cast v0, Lcvx;

    .line 912
    .line 913
    iget-object v0, v0, Lcvx;->a:Landroid/content/Context;

    .line 914
    .line 915
    const-string v1, "superpacks_gc_prefs"

    .line 916
    .line 917
    invoke-virtual {v0, v1, v6}, Landroid/content/Context;->getSharedPreferences(Ljava/lang/String;I)Landroid/content/SharedPreferences;

    .line 918
    .line 919
    .line 920
    move-result-object v0

    .line 921
    const-string v1, "last_gc_timestamp"

    .line 922
    .line 923
    invoke-interface {v0, v1, v3, v4}, Landroid/content/SharedPreferences;->getLong(Ljava/lang/String;J)J

    .line 924
    .line 925
    .line 926
    move-result-wide v0

    .line 927
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 928
    .line 929
    .line 930
    move-result-object v2

    .line 931
    invoke-virtual {v2}, Lj$/time/Instant;->toEpochMilli()J

    .line 932
    .line 933
    .line 934
    move-result-wide v2

    .line 935
    sget-object v4, Lcom/google/android/apps/inputmethod/libs/dataservice/superpacks/SuperpacksGcWorker;->e:Lomh;

    .line 936
    .line 937
    invoke-interface {v4}, Lomh;->g()Ljava/lang/Object;

    .line 938
    .line 939
    .line 940
    move-result-object v4

    .line 941
    check-cast v4, Ljava/lang/Long;

    .line 942
    .line 943
    invoke-virtual {v4}, Ljava/lang/Long;->longValue()J

    .line 944
    .line 945
    .line 946
    move-result-wide v4

    .line 947
    sub-long/2addr v2, v0

    .line 948
    cmp-long v0, v2, v4

    .line 949
    .line 950
    if-gez v0, :cond_b

    .line 951
    .line 952
    sget-object p0, Lybx;->a:Lycb;

    .line 953
    .line 954
    return-object p0

    .line 955
    :cond_b
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/dataservice/superpacks/SuperpacksGcWorker;

    .line 956
    .line 957
    iget-object v0, p0, Lcom/google/android/apps/inputmethod/libs/dataservice/superpacks/SuperpacksGcWorker;->g:Lfza;

    .line 958
    .line 959
    invoke-interface {v0}, Lfza;->m()Lycb;

    .line 960
    .line 961
    .line 962
    move-result-object v0

    .line 963
    new-instance v1, Lfdy;

    .line 964
    .line 965
    const/16 v2, 0xd

    .line 966
    .line 967
    invoke-direct {v1, p0, v2}, Lfdy;-><init>(Lcom/google/android/apps/inputmethod/libs/dataservice/superpacks/SuperpacksGcWorker;I)V

    .line 968
    .line 969
    .line 970
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/libs/dataservice/superpacks/SuperpacksGcWorker;->f:Lyce;

    .line 971
    .line 972
    invoke-static {v0, v1, p0}, Lxku;->au(Lycb;Lybn;Ljava/util/concurrent/Executor;)V

    .line 973
    .line 974
    .line 975
    move-object p0, v0

    .line 976
    return-object p0

    .line 977
    :pswitch_13
    iget-object p0, p0, Lgqq;->a:Ljava/lang/Object;

    .line 978
    .line 979
    check-cast p0, Lgqr;

    .line 980
    .line 981
    iget-object v0, p0, Lgqr;->b:Lacbh;

    .line 982
    .line 983
    if-nez v0, :cond_c

    .line 984
    .line 985
    iget-object v0, p0, Lgqr;->c:Landroid/content/Context;

    .line 986
    .line 987
    iget-object v1, p0, Lgqr;->e:Ljava/util/concurrent/Executor;

    .line 988
    .line 989
    invoke-static {v0, v1}, Lrfl;->t(Landroid/content/Context;Ljava/util/concurrent/Executor;)Lacbh;

    .line 990
    .line 991
    .line 992
    move-result-object v0

    .line 993
    iput-object v0, p0, Lgqr;->b:Lacbh;

    .line 994
    .line 995
    :cond_c
    iget-object v0, p0, Lgqr;->b:Lacbh;

    .line 996
    .line 997
    invoke-static {v0}, Lkwf;->a(Labza;)Lkwe;

    .line 998
    .line 999
    .line 1000
    move-result-object v0

    .line 1001
    sget-object v1, Lgqr;->a:Lomh;

    .line 1002
    .line 1003
    invoke-interface {v1}, Lomh;->g()Ljava/lang/Object;

    .line 1004
    .line 1005
    .line 1006
    move-result-object v1

    .line 1007
    check-cast v1, Ljava/lang/Long;

    .line 1008
    .line 1009
    invoke-virtual {v1}, Ljava/lang/Long;->longValue()J

    .line 1010
    .line 1011
    .line 1012
    move-result-wide v1

    .line 1013
    invoke-static {v1, v2}, Lj$/time/Duration;->ofMillis(J)Lj$/time/Duration;

    .line 1014
    .line 1015
    .line 1016
    move-result-object v1

    .line 1017
    invoke-virtual {v0, v1}, Lacrs;->e(Lj$/time/Duration;)Lacrs;

    .line 1018
    .line 1019
    .line 1020
    move-result-object v0

    .line 1021
    check-cast v0, Lkwe;

    .line 1022
    .line 1023
    sget-object v1, Lkwg;->a:Lkwg;

    .line 1024
    .line 1025
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 1026
    .line 1027
    .line 1028
    move-result-object v2

    .line 1029
    iget-object p0, p0, Lgqr;->d:Ljava/util/Locale;

    .line 1030
    .line 1031
    invoke-virtual {p0}, Ljava/util/Locale;->toLanguageTag()Ljava/lang/String;

    .line 1032
    .line 1033
    .line 1034
    move-result-object p0

    .line 1035
    invoke-virtual {v2}, Laawz;->O()V

    .line 1036
    .line 1037
    .line 1038
    iget-object v3, v2, Laawz;->b:Laaxe;

    .line 1039
    .line 1040
    check-cast v3, Lkwg;

    .line 1041
    .line 1042
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1043
    .line 1044
    .line 1045
    iget v4, v3, Lkwg;->b:I

    .line 1046
    .line 1047
    or-int/2addr v4, v7

    .line 1048
    iput v4, v3, Lkwg;->b:I

    .line 1049
    .line 1050
    iput-object p0, v3, Lkwg;->c:Ljava/lang/String;

    .line 1051
    .line 1052
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    .line 1053
    .line 1054
    .line 1055
    move-result-object p0

    .line 1056
    check-cast p0, Lkwg;

    .line 1057
    .line 1058
    iget-object v2, v0, Lacrs;->a:Labza;

    .line 1059
    .line 1060
    sget-object v3, Lkwf;->a:Lacce;

    .line 1061
    .line 1062
    if-nez v3, :cond_e

    .line 1063
    .line 1064
    const-class v4, Lkwf;

    .line 1065
    .line 1066
    monitor-enter v4

    .line 1067
    :try_start_3
    sget-object v3, Lkwf;->a:Lacce;

    .line 1068
    .line 1069
    if-nez v3, :cond_d

    .line 1070
    .line 1071
    invoke-static {}, Lacce;->c()Laccb;

    .line 1072
    .line 1073
    .line 1074
    move-result-object v3

    .line 1075
    sget-object v5, Laccd;->a:Laccd;

    .line 1076
    .line 1077
    iput-object v5, v3, Laccb;->c:Laccd;

    .line 1078
    .line 1079
    const-string v5, "com.google.android.apps.pixel.customizationbundle.tiktok.dataseed.proto.DataSeedService"

    .line 1080
    .line 1081
    const-string v6, "FetchGifCategories"

    .line 1082
    .line 1083
    invoke-static {v5, v6}, Lacce;->b(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 1084
    .line 1085
    .line 1086
    move-result-object v5

    .line 1087
    iput-object v5, v3, Laccb;->d:Ljava/lang/String;

    .line 1088
    .line 1089
    invoke-virtual {v3}, Laccb;->b()V

    .line 1090
    .line 1091
    .line 1092
    sget-object v5, Lacro;->a:Laawt;

    .line 1093
    .line 1094
    new-instance v5, Lacrm;

    .line 1095
    .line 1096
    invoke-direct {v5, v1}, Lacrm;-><init>(Laayi;)V

    .line 1097
    .line 1098
    .line 1099
    iput-object v5, v3, Laccb;->a:Laccc;

    .line 1100
    .line 1101
    sget-object v1, Lkwh;->a:Lkwh;

    .line 1102
    .line 1103
    new-instance v5, Lacrm;

    .line 1104
    .line 1105
    invoke-direct {v5, v1}, Lacrm;-><init>(Laayi;)V

    .line 1106
    .line 1107
    .line 1108
    iput-object v5, v3, Laccb;->b:Laccc;

    .line 1109
    .line 1110
    invoke-virtual {v3}, Laccb;->a()Lacce;

    .line 1111
    .line 1112
    .line 1113
    move-result-object v1

    .line 1114
    sput-object v1, Lkwf;->a:Lacce;

    .line 1115
    .line 1116
    move-object v3, v1

    .line 1117
    :cond_d
    monitor-exit v4

    .line 1118
    goto :goto_3

    .line 1119
    :goto_2
    monitor-exit v4
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_2

    .line 1120
    throw p0

    .line 1121
    :catchall_2
    move-exception v0

    .line 1122
    move-object p0, v0

    .line 1123
    goto :goto_2

    .line 1124
    :cond_e
    :goto_3
    iget-object v0, v0, Lacrs;->b:Labyz;

    .line 1125
    .line 1126
    invoke-virtual {v2, v3, v0}, Labza;->b(Lacce;Labyz;)Lzwz;

    .line 1127
    .line 1128
    .line 1129
    move-result-object v0

    .line 1130
    invoke-static {v0, p0}, Lacrz;->a(Lzwz;Ljava/lang/Object;)Lycb;

    .line 1131
    .line 1132
    .line 1133
    move-result-object p0

    .line 1134
    goto :goto_5

    .line 1135
    :cond_f
    new-instance v0, Lgqq;

    .line 1136
    .line 1137
    invoke-direct {v0, p0, v5}, Lgqq;-><init>(Ljava/lang/Object;I)V

    .line 1138
    .line 1139
    .line 1140
    iget-object p0, p0, Luww;->d:Ljava/lang/Object;

    .line 1141
    .line 1142
    invoke-static {v0, p0}, Lxku;->an(Lyag;Ljava/util/concurrent/Executor;)Lycb;

    .line 1143
    .line 1144
    .line 1145
    :cond_10
    :goto_4
    sget-object p0, Lybx;->a:Lycb;

    .line 1146
    .line 1147
    :goto_5
    return-object p0

    .line 1148
    nop

    .line 1149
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
