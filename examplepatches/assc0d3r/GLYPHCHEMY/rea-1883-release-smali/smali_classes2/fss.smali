.class public final synthetic Lfss;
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

    .line 1
    iput p2, p0, Lfss;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lfss;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final run()V
    .locals 13

    .line 1
    iget v0, p0, Lfss;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x5

    .line 4
    const-string v2, "suggestion_view_long_press_tooltip_shown"

    .line 5
    .line 6
    const/4 v3, 0x0

    .line 7
    const-string v4, "suggestion_view_mini_dialog_show_millis"

    .line 8
    .line 9
    const/4 v5, 0x1

    .line 10
    const/4 v6, 0x0

    .line 11
    packed-switch v0, :pswitch_data_0

    .line 12
    .line 13
    .line 14
    sget-object v0, Lgha;->a:Lomh;

    .line 15
    .line 16
    iget-object p0, p0, Lfss;->a:Ljava/lang/Object;

    .line 17
    .line 18
    check-cast p0, Landroid/view/View;

    .line 19
    .line 20
    invoke-virtual {p0}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    invoke-static {p0}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 25
    .line 26
    .line 27
    move-result-object p0

    .line 28
    invoke-virtual {p0, v2, v5}, Lcgm;->f(Ljava/lang/String;Z)V

    .line 29
    .line 30
    .line 31
    return-void

    .line 32
    :pswitch_0
    sget-object v0, Lgha;->a:Lomh;

    .line 33
    .line 34
    iget-object p0, p0, Lfss;->a:Ljava/lang/Object;

    .line 35
    .line 36
    check-cast p0, Landroid/view/View;

    .line 37
    .line 38
    invoke-virtual {p0}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 39
    .line 40
    .line 41
    move-result-object p0

    .line 42
    invoke-static {p0}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 43
    .line 44
    .line 45
    move-result-object p0

    .line 46
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 47
    .line 48
    .line 49
    move-result-object v0

    .line 50
    invoke-virtual {v0}, Lj$/time/Instant;->toEpochMilli()J

    .line 51
    .line 52
    .line 53
    move-result-wide v0

    .line 54
    invoke-virtual {p0, v4, v0, v1}, Lcgm;->h(Ljava/lang/String;J)V

    .line 55
    .line 56
    .line 57
    return-void

    .line 58
    :pswitch_1
    iget-object p0, p0, Lfss;->a:Ljava/lang/Object;

    .line 59
    .line 60
    check-cast p0, Lggs;

    .line 61
    .line 62
    iget-object p0, p0, Lggs;->c:Lwmh;

    .line 63
    .line 64
    if-eqz p0, :cond_8

    .line 65
    .line 66
    sget-object v0, Lwjm;->b:Lwjm;

    .line 67
    .line 68
    invoke-virtual {p0, v0, v6}, Lwmh;->h(Lwjm;Z)V

    .line 69
    .line 70
    .line 71
    return-void

    .line 72
    :pswitch_2
    iget-object p0, p0, Lfss;->a:Ljava/lang/Object;

    .line 73
    .line 74
    move-object v0, p0

    .line 75
    check-cast v0, Lojv;

    .line 76
    .line 77
    invoke-virtual {v0}, Lojv;->ai()Z

    .line 78
    .line 79
    .line 80
    move-result v0

    .line 81
    if-eqz v0, :cond_8

    .line 82
    .line 83
    check-cast p0, Lgge;

    .line 84
    .line 85
    iget-object p0, p0, Lgge;->d:Lrbk;

    .line 86
    .line 87
    sget-object v0, Lgha;->a:Lomh;

    .line 88
    .line 89
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 90
    .line 91
    .line 92
    move-result-object v0

    .line 93
    check-cast v0, Ljava/lang/Boolean;

    .line 94
    .line 95
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 96
    .line 97
    .line 98
    move-result v0

    .line 99
    if-eqz v0, :cond_8

    .line 100
    .line 101
    if-eqz p0, :cond_8

    .line 102
    .line 103
    iget-object v0, p0, Lrbk;->e:Ljava/util/List;

    .line 104
    .line 105
    if-eqz v0, :cond_8

    .line 106
    .line 107
    invoke-interface {v0}, Ljava/util/List;->isEmpty()Z

    .line 108
    .line 109
    .line 110
    move-result v1

    .line 111
    if-nez v1, :cond_8

    .line 112
    .line 113
    iget-object v1, p0, Lrbk;->d:Lrbl;

    .line 114
    .line 115
    invoke-static {v1}, Lrbk;->c(Lrbl;)Z

    .line 116
    .line 117
    .line 118
    move-result v3

    .line 119
    if-eqz v3, :cond_8

    .line 120
    .line 121
    invoke-interface {v0, v6}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 122
    .line 123
    .line 124
    move-result-object v0

    .line 125
    check-cast v0, Landroid/view/View;

    .line 126
    .line 127
    invoke-virtual {v0}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 128
    .line 129
    .line 130
    move-result-object v0

    .line 131
    sget-object v3, Lgha;->c:Lomh;

    .line 132
    .line 133
    invoke-interface {v3}, Lomh;->g()Ljava/lang/Object;

    .line 134
    .line 135
    .line 136
    move-result-object v3

    .line 137
    check-cast v3, Ljava/lang/Boolean;

    .line 138
    .line 139
    invoke-virtual {v3}, Ljava/lang/Boolean;->booleanValue()Z

    .line 140
    .line 141
    .line 142
    move-result v3

    .line 143
    if-eqz v3, :cond_0

    .line 144
    .line 145
    invoke-static {v0}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 146
    .line 147
    .line 148
    move-result-object v3

    .line 149
    invoke-virtual {v3, v4}, Lqzm;->al(Ljava/lang/String;)Z

    .line 150
    .line 151
    .line 152
    move-result v5

    .line 153
    if-eqz v5, :cond_0

    .line 154
    .line 155
    invoke-virtual {v3, v2}, Lqzm;->al(Ljava/lang/String;)Z

    .line 156
    .line 157
    .line 158
    move-result v5

    .line 159
    if-eqz v5, :cond_0

    .line 160
    .line 161
    invoke-virtual {v3, v4}, Lqzm;->w(Ljava/lang/String;)V

    .line 162
    .line 163
    .line 164
    invoke-virtual {v3, v2}, Lqzm;->w(Ljava/lang/String;)V

    .line 165
    .line 166
    .line 167
    :cond_0
    sget-object v3, Lrbl;->l:Lrbl;

    .line 168
    .line 169
    if-eq v1, v3, :cond_4

    .line 170
    .line 171
    invoke-static {v0}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 172
    .line 173
    .line 174
    move-result-object v1

    .line 175
    invoke-virtual {v1, v4}, Lqzm;->al(Ljava/lang/String;)Z

    .line 176
    .line 177
    .line 178
    move-result v1

    .line 179
    const-string v3, "suggestionHolderView not found"

    .line 180
    .line 181
    const-string v5, "SuggestionViewEduMiniDialogManager.java"

    .line 182
    .line 183
    const-string v7, "com/google/android/apps/inputmethod/libs/deviceintelligence/impl/SuggestionViewEduMiniDialogManager"

    .line 184
    .line 185
    if-nez v1, :cond_2

    .line 186
    .line 187
    invoke-static {p0}, Lgha;->a(Lrbk;)Landroid/view/View;

    .line 188
    .line 189
    .line 190
    move-result-object p0

    .line 191
    if-nez p0, :cond_1

    .line 192
    .line 193
    sget-object p0, Lgha;->d:Lxhg;

    .line 194
    .line 195
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 196
    .line 197
    .line 198
    move-result-object p0

    .line 199
    check-cast p0, Lxhd;

    .line 200
    .line 201
    const-string v0, "showEduMiniDialog"

    .line 202
    .line 203
    const/16 v1, 0x77

    .line 204
    .line 205
    invoke-interface {p0, v7, v0, v1, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 206
    .line 207
    .line 208
    move-result-object p0

    .line 209
    check-cast p0, Lxhd;

    .line 210
    .line 211
    invoke-interface {p0, v3}, Lxhd;->t(Ljava/lang/String;)V

    .line 212
    .line 213
    .line 214
    return-void

    .line 215
    :cond_1
    invoke-static {}, Loyz;->a()Loyq;

    .line 216
    .line 217
    .line 218
    move-result-object v0

    .line 219
    const-string v1, "SUGGESTION_VIEW_EDU_MINI_DIALOG"

    .line 220
    .line 221
    invoke-virtual {v0, v1}, Loyq;->s(Ljava/lang/String;)V

    .line 222
    .line 223
    .line 224
    sget-object v1, Loyw;->a:Loyw;

    .line 225
    .line 226
    iput-object v1, v0, Loyq;->a:Loyw;

    .line 227
    .line 228
    sget-object v1, Lj$/time/Duration;->ZERO:Lj$/time/Duration;

    .line 229
    .line 230
    invoke-virtual {v0, v1}, Loyq;->p(Lj$/time/Duration;)V

    .line 231
    .line 232
    .line 233
    const v1, 0x7f0e0071

    .line 234
    .line 235
    .line 236
    invoke-virtual {v0, v1}, Loyq;->A(I)V

    .line 237
    .line 238
    .line 239
    iput-object p0, v0, Loyq;->d:Landroid/view/View;

    .line 240
    .line 241
    invoke-virtual {v0, v6}, Loyq;->z(Z)V

    .line 242
    .line 243
    .line 244
    new-instance v1, Lffj;

    .line 245
    .line 246
    const/16 v2, 0xa

    .line 247
    .line 248
    invoke-direct {v1, p0, v2}, Lffj;-><init>(Ljava/lang/Object;I)V

    .line 249
    .line 250
    .line 251
    iput-object v1, v0, Loyq;->b:Loyy;

    .line 252
    .line 253
    const-wide/16 v1, 0xa

    .line 254
    .line 255
    invoke-static {v1, v2}, Lj$/time/Duration;->ofSeconds(J)Lj$/time/Duration;

    .line 256
    .line 257
    .line 258
    move-result-object v1

    .line 259
    invoke-virtual {v0, v1}, Loyq;->u(Lj$/time/Duration;)V

    .line 260
    .line 261
    .line 262
    new-instance v1, Lggy;

    .line 263
    .line 264
    invoke-direct {v1, v6}, Lggy;-><init>(I)V

    .line 265
    .line 266
    .line 267
    iput-object v1, v0, Loyq;->e:Loyv;

    .line 268
    .line 269
    new-instance v1, Lfss;

    .line 270
    .line 271
    const/16 v2, 0x13

    .line 272
    .line 273
    invoke-direct {v1, p0, v2}, Lfss;-><init>(Ljava/lang/Object;I)V

    .line 274
    .line 275
    .line 276
    iput-object v1, v0, Loyq;->k:Ljava/lang/Runnable;

    .line 277
    .line 278
    invoke-virtual {v0}, Loyq;->a()Loyz;

    .line 279
    .line 280
    .line 281
    move-result-object p0

    .line 282
    invoke-static {p0}, Loyi;->a(Loyz;)V

    .line 283
    .line 284
    .line 285
    return-void

    .line 286
    :cond_2
    invoke-static {v0}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 287
    .line 288
    .line 289
    move-result-object v0

    .line 290
    invoke-virtual {v0, v2, v6, v6}, Lqzm;->am(Ljava/lang/String;ZZ)Z

    .line 291
    .line 292
    .line 293
    move-result v1

    .line 294
    if-nez v1, :cond_8

    .line 295
    .line 296
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 297
    .line 298
    .line 299
    move-result-object v1

    .line 300
    invoke-virtual {v1}, Lj$/time/Instant;->toEpochMilli()J

    .line 301
    .line 302
    .line 303
    move-result-wide v1

    .line 304
    invoke-virtual {v0, v4, v1, v2}, Lcgm;->c(Ljava/lang/String;J)J

    .line 305
    .line 306
    .line 307
    move-result-wide v8

    .line 308
    sget-object v0, Lgha;->b:Lomh;

    .line 309
    .line 310
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 311
    .line 312
    .line 313
    move-result-object v0

    .line 314
    check-cast v0, Ljava/lang/Long;

    .line 315
    .line 316
    invoke-virtual {v0}, Ljava/lang/Long;->longValue()J

    .line 317
    .line 318
    .line 319
    move-result-wide v10

    .line 320
    invoke-static {v10, v11}, Lj$/time/Duration;->ofSeconds(J)Lj$/time/Duration;

    .line 321
    .line 322
    .line 323
    move-result-object v0

    .line 324
    sub-long/2addr v1, v8

    .line 325
    invoke-static {v1, v2}, Lj$/time/Duration;->ofMillis(J)Lj$/time/Duration;

    .line 326
    .line 327
    .line 328
    move-result-object v1

    .line 329
    invoke-virtual {v1, v0}, Lj$/time/Duration;->compareTo(Lj$/time/Duration;)I

    .line 330
    .line 331
    .line 332
    move-result v0

    .line 333
    if-lez v0, :cond_8

    .line 334
    .line 335
    invoke-static {p0}, Lgha;->a(Lrbk;)Landroid/view/View;

    .line 336
    .line 337
    .line 338
    move-result-object p0

    .line 339
    if-nez p0, :cond_3

    .line 340
    .line 341
    sget-object p0, Lgha;->d:Lxhg;

    .line 342
    .line 343
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 344
    .line 345
    .line 346
    move-result-object p0

    .line 347
    check-cast p0, Lxhd;

    .line 348
    .line 349
    const-string v0, "showLongPressTooltip"

    .line 350
    .line 351
    const/16 v1, 0xb7

    .line 352
    .line 353
    invoke-interface {p0, v7, v0, v1, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 354
    .line 355
    .line 356
    move-result-object p0

    .line 357
    check-cast p0, Lxhd;

    .line 358
    .line 359
    invoke-interface {p0, v3}, Lxhd;->t(Ljava/lang/String;)V

    .line 360
    .line 361
    .line 362
    return-void

    .line 363
    :cond_3
    const v0, 0x7f0804fb

    .line 364
    .line 365
    .line 366
    const v1, 0x7f1410b4

    .line 367
    .line 368
    .line 369
    const-string v2, "SUGGESTION_VIEW_LONG_PRESS_TOOLTIP"

    .line 370
    .line 371
    invoke-static {p0, v2, v0, v1}, Lgha;->b(Landroid/view/View;Ljava/lang/String;II)Loyq;

    .line 372
    .line 373
    .line 374
    move-result-object v0

    .line 375
    new-instance v1, Lfss;

    .line 376
    .line 377
    const/16 v2, 0x14

    .line 378
    .line 379
    invoke-direct {v1, p0, v2}, Lfss;-><init>(Ljava/lang/Object;I)V

    .line 380
    .line 381
    .line 382
    iput-object v1, v0, Loyq;->k:Ljava/lang/Runnable;

    .line 383
    .line 384
    invoke-virtual {v0}, Loyq;->a()Loyz;

    .line 385
    .line 386
    .line 387
    move-result-object p0

    .line 388
    invoke-static {p0}, Loyi;->a(Loyz;)V

    .line 389
    .line 390
    .line 391
    return-void

    .line 392
    :cond_4
    const-class v1, Lsgi;

    .line 393
    .line 394
    invoke-static {v0, v1}, Lzws;->n(Landroid/content/Context;Ljava/lang/Class;)Ljava/lang/Object;

    .line 395
    .line 396
    .line 397
    move-result-object v0

    .line 398
    check-cast v0, Lsgi;

    .line 399
    .line 400
    invoke-interface {v0}, Lsgi;->bh()Lsgf;

    .line 401
    .line 402
    .line 403
    move-result-object v0

    .line 404
    new-instance v1, Lacjv;

    .line 405
    .line 406
    invoke-direct {v1, p0}, Lacjv;-><init>(Ljava/lang/Object;)V

    .line 407
    .line 408
    .line 409
    sget-object p0, Lggt;->a:Lxhg;

    .line 410
    .line 411
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 412
    .line 413
    .line 414
    move-result-object p0

    .line 415
    iget-object p0, p0, Lnqa;->b:Lycf;

    .line 416
    .line 417
    const-string v2, "PII_SUGGESTION_TOOLTIP_SHOWN"

    .line 418
    .line 419
    invoke-virtual {v0, v2}, Lsgf;->b(Ljava/lang/String;)Lycb;

    .line 420
    .line 421
    .line 422
    move-result-object v2

    .line 423
    new-instance v3, Lepo;

    .line 424
    .line 425
    const/16 v4, 0xc

    .line 426
    .line 427
    invoke-direct {v3, v1, v0, v4}, Lepo;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 428
    .line 429
    .line 430
    invoke-static {v2, v3, p0}, Lyab;->g(Lycb;Lyah;Ljava/util/concurrent/Executor;)Lycb;

    .line 431
    .line 432
    .line 433
    return-void

    .line 434
    :pswitch_3
    iget-object p0, p0, Lfss;->a:Ljava/lang/Object;

    .line 435
    .line 436
    move-object v0, p0

    .line 437
    check-cast v0, Lojv;

    .line 438
    .line 439
    invoke-virtual {v0}, Lojv;->ai()Z

    .line 440
    .line 441
    .line 442
    move-result v2

    .line 443
    if-eqz v2, :cond_8

    .line 444
    .line 445
    invoke-virtual {v0}, Lojv;->af()Landroid/content/Context;

    .line 446
    .line 447
    .line 448
    move-result-object v0

    .line 449
    invoke-static {v0}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 450
    .line 451
    .line 452
    move-result-object v2

    .line 453
    const-string v3, "pref_device_intelligence_onboarding_displayed"

    .line 454
    .line 455
    invoke-virtual {v2, v3, v6, v6}, Lqzm;->am(Ljava/lang/String;ZZ)Z

    .line 456
    .line 457
    .line 458
    move-result v3

    .line 459
    if-nez v3, :cond_8

    .line 460
    .line 461
    invoke-static {}, Loyz;->a()Loyq;

    .line 462
    .line 463
    .line 464
    move-result-object v3

    .line 465
    const-string v4, "device_intelligence_onboarding_banner"

    .line 466
    .line 467
    invoke-virtual {v3, v4}, Loyq;->s(Ljava/lang/String;)V

    .line 468
    .line 469
    .line 470
    sget-object v4, Loyw;->a:Loyw;

    .line 471
    .line 472
    iput-object v4, v3, Loyq;->a:Loyw;

    .line 473
    .line 474
    const v4, 0x7f0e00a5

    .line 475
    .line 476
    .line 477
    invoke-virtual {v3, v4}, Loyq;->A(I)V

    .line 478
    .line 479
    .line 480
    const v4, 0x7f14029a

    .line 481
    .line 482
    .line 483
    invoke-virtual {v0, v4}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 484
    .line 485
    .line 486
    move-result-object v0

    .line 487
    invoke-virtual {v3, v0}, Loyq;->h(Ljava/lang/CharSequence;)V

    .line 488
    .line 489
    .line 490
    const v0, 0x7f0b072a

    .line 491
    .line 492
    .line 493
    invoke-virtual {v3, v0}, Loyq;->g(I)V

    .line 494
    .line 495
    .line 496
    new-instance v0, Ljsj;

    .line 497
    .line 498
    invoke-direct {v0, p0, v5}, Ljsj;-><init>(Ljava/lang/Object;I)V

    .line 499
    .line 500
    .line 501
    iput-object v0, v3, Loyq;->e:Loyv;

    .line 502
    .line 503
    new-instance v0, Lffj;

    .line 504
    .line 505
    const/16 v4, 0x9

    .line 506
    .line 507
    invoke-direct {v0, p0, v4}, Lffj;-><init>(Ljava/lang/Object;I)V

    .line 508
    .line 509
    .line 510
    iput-object v0, v3, Loyq;->b:Loyy;

    .line 511
    .line 512
    sget-object v0, Lj$/time/Duration;->ZERO:Lj$/time/Duration;

    .line 513
    .line 514
    invoke-virtual {v3, v0}, Loyq;->p(Lj$/time/Duration;)V

    .line 515
    .line 516
    .line 517
    new-instance v0, Lfmk;

    .line 518
    .line 519
    const/16 v4, 0x10

    .line 520
    .line 521
    invoke-direct {v0, p0, v2, v4}, Lfmk;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 522
    .line 523
    .line 524
    iput-object v0, v3, Loyq;->k:Ljava/lang/Runnable;

    .line 525
    .line 526
    new-instance v0, Lfts;

    .line 527
    .line 528
    invoke-direct {v0, p0, v1}, Lfts;-><init>(Ljava/lang/Object;I)V

    .line 529
    .line 530
    .line 531
    iput-object v0, v3, Loyq;->j:Ljava/util/function/Consumer;

    .line 532
    .line 533
    invoke-virtual {v3}, Loyq;->a()Loyz;

    .line 534
    .line 535
    .line 536
    move-result-object p0

    .line 537
    invoke-static {p0}, Loyi;->a(Loyz;)V

    .line 538
    .line 539
    .line 540
    return-void

    .line 541
    :pswitch_4
    iget-object p0, p0, Lfss;->a:Ljava/lang/Object;

    .line 542
    .line 543
    invoke-static {}, Lphn;->a()Lwyx;

    .line 544
    .line 545
    .line 546
    move-result-object v0

    .line 547
    check-cast p0, Lgfh;

    .line 548
    .line 549
    invoke-virtual {p0, v0}, Lgfh;->c(Ljava/util/List;)V

    .line 550
    .line 551
    .line 552
    return-void

    .line 553
    :pswitch_5
    iget-object p0, p0, Lfss;->a:Ljava/lang/Object;

    .line 554
    .line 555
    invoke-static {}, Lphn;->a()Lwyx;

    .line 556
    .line 557
    .line 558
    move-result-object v0

    .line 559
    check-cast p0, Lgfh;

    .line 560
    .line 561
    invoke-virtual {p0, v0}, Lgfh;->c(Ljava/util/List;)V

    .line 562
    .line 563
    .line 564
    return-void

    .line 565
    :pswitch_6
    iget-object p0, p0, Lfss;->a:Ljava/lang/Object;

    .line 566
    .line 567
    check-cast p0, Lgcm;

    .line 568
    .line 569
    iget-object p0, p0, Lgcm;->p:Lgck;

    .line 570
    .line 571
    invoke-virtual {p0}, Lgck;->b()V

    .line 572
    .line 573
    .line 574
    return-void

    .line 575
    :pswitch_7
    iget-object p0, p0, Lfss;->a:Ljava/lang/Object;

    .line 576
    .line 577
    check-cast p0, Lfyj;

    .line 578
    .line 579
    invoke-virtual {p0}, Lfyj;->e()V

    .line 580
    .line 581
    .line 582
    return-void

    .line 583
    :pswitch_8
    iget-object p0, p0, Lfss;->a:Ljava/lang/Object;

    .line 584
    .line 585
    check-cast p0, Lfuu;

    .line 586
    .line 587
    iget-object v0, p0, Lfuu;->d:Lqzm;

    .line 588
    .line 589
    const v1, 0x7f140916

    .line 590
    .line 591
    .line 592
    invoke-virtual {v0, v1, v5}, Lcgm;->q(IZ)V

    .line 593
    .line 594
    .line 595
    sget-object v0, Lqit;->w:Lqit;

    .line 596
    .line 597
    invoke-static {v6}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 598
    .line 599
    .line 600
    move-result-object v1

    .line 601
    new-array v2, v5, [Ljava/lang/Object;

    .line 602
    .line 603
    aput-object v1, v2, v6

    .line 604
    .line 605
    iget-object p0, p0, Lfuu;->e:Lqhw;

    .line 606
    .line 607
    invoke-interface {p0, v0, v2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 608
    .line 609
    .line 610
    return-void

    .line 611
    :pswitch_9
    sget-object v0, Lqit;->w:Lqit;

    .line 612
    .line 613
    invoke-static {v5}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 614
    .line 615
    .line 616
    move-result-object v1

    .line 617
    new-array v2, v5, [Ljava/lang/Object;

    .line 618
    .line 619
    aput-object v1, v2, v6

    .line 620
    .line 621
    iget-object p0, p0, Lfss;->a:Ljava/lang/Object;

    .line 622
    .line 623
    check-cast p0, Lfuu;

    .line 624
    .line 625
    iget-object v1, p0, Lfuu;->e:Lqhw;

    .line 626
    .line 627
    invoke-interface {v1, v0, v2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 628
    .line 629
    .line 630
    new-instance v0, Lfur;

    .line 631
    .line 632
    invoke-direct {v0, p0}, Lfur;-><init>(Lfuu;)V

    .line 633
    .line 634
    .line 635
    iget-object p0, p0, Lfuu;->f:Lqte;

    .line 636
    .line 637
    const-string v1, "android.permission.READ_CONTACTS"

    .line 638
    .line 639
    invoke-virtual {p0, v1, v0}, Lqte;->l(Ljava/lang/String;Lqtb;)Z

    .line 640
    .line 641
    .line 642
    return-void

    .line 643
    :pswitch_a
    iget-object p0, p0, Lfss;->a:Ljava/lang/Object;

    .line 644
    .line 645
    check-cast p0, Lfuu;

    .line 646
    .line 647
    iput-boolean v6, p0, Lfuu;->g:Z

    .line 648
    .line 649
    return-void

    .line 650
    :pswitch_b
    iget-object p0, p0, Lfss;->a:Ljava/lang/Object;

    .line 651
    .line 652
    check-cast p0, Lfuu;

    .line 653
    .line 654
    iput-boolean v5, p0, Lfuu;->g:Z

    .line 655
    .line 656
    return-void

    .line 657
    :pswitch_c
    iget-object p0, p0, Lfss;->a:Ljava/lang/Object;

    .line 658
    .line 659
    check-cast p0, Lfup;

    .line 660
    .line 661
    iput-boolean v5, p0, Lfup;->d:Z

    .line 662
    .line 663
    return-void

    .line 664
    :pswitch_d
    iget-object p0, p0, Lfss;->a:Ljava/lang/Object;

    .line 665
    .line 666
    check-cast p0, Lfub;

    .line 667
    .line 668
    iget-object v0, p0, Lfub;->g:Lpgl;

    .line 669
    .line 670
    invoke-virtual {v0}, Lpgl;->j()V

    .line 671
    .line 672
    .line 673
    iget-object v0, p0, Lfub;->h:Lvlw;

    .line 674
    .line 675
    const-string v1, ""

    .line 676
    .line 677
    if-eqz v0, :cond_5

    .line 678
    .line 679
    iget-object v2, v0, Lvlw;->a:Ljava/lang/Object;

    .line 680
    .line 681
    check-cast v2, Ljava/lang/String;

    .line 682
    .line 683
    invoke-static {v2}, Lwcs;->bF(Ljava/lang/String;)Ljava/lang/String;

    .line 684
    .line 685
    .line 686
    move-result-object v2

    .line 687
    iget-object v0, v0, Lvlw;->c:Ljava/lang/Object;

    .line 688
    .line 689
    goto :goto_0

    .line 690
    :cond_5
    sget-object v0, Lfuh;->a:Lfuh;

    .line 691
    .line 692
    move-object v2, v1

    .line 693
    :goto_0
    check-cast v0, Lfuh;

    .line 694
    .line 695
    invoke-virtual {p0, v6, v2, v1, v0}, Lfub;->e(ZLjava/lang/String;Ljava/lang/String;Lfuh;)V

    .line 696
    .line 697
    .line 698
    sget-object v0, Lfub;->b:Lxhg;

    .line 699
    .line 700
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 701
    .line 702
    .line 703
    move-result-object v0

    .line 704
    check-cast v0, Lxhd;

    .line 705
    .line 706
    const/16 v1, 0x172

    .line 707
    .line 708
    const-string v2, "PixClipItemConsumer.java"

    .line 709
    .line 710
    const-string v4, "com/google/android/apps/inputmethod/libs/clipboard/pix/PixClipItemConsumer"

    .line 711
    .line 712
    const-string v5, "pixPasteTimeout"

    .line 713
    .line 714
    invoke-interface {v0, v4, v5, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 715
    .line 716
    .line 717
    move-result-object v0

    .line 718
    check-cast v0, Lxhd;

    .line 719
    .line 720
    const-string v1, "Pix code not pasted because of future timeout."

    .line 721
    .line 722
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 723
    .line 724
    .line 725
    iput-object v3, p0, Lfub;->h:Lvlw;

    .line 726
    .line 727
    return-void

    .line 728
    :pswitch_e
    iget-object p0, p0, Lfss;->a:Ljava/lang/Object;

    .line 729
    .line 730
    check-cast p0, Lftt;

    .line 731
    .line 732
    iput-boolean v5, p0, Lftt;->c:Z

    .line 733
    .line 734
    return-void

    .line 735
    :pswitch_f
    iget-object p0, p0, Lfss;->a:Ljava/lang/Object;

    .line 736
    .line 737
    move-object v0, p0

    .line 738
    check-cast v0, Lftt;

    .line 739
    .line 740
    iget-boolean v2, v0, Lftt;->d:Z

    .line 741
    .line 742
    if-nez v2, :cond_8

    .line 743
    .line 744
    iput-boolean v5, v0, Lftt;->c:Z

    .line 745
    .line 746
    iget-object v2, v0, Lftt;->b:Landroid/util/SparseArray;

    .line 747
    .line 748
    invoke-virtual {v2}, Landroid/util/SparseArray;->size()I

    .line 749
    .line 750
    .line 751
    move-result v3

    .line 752
    if-ne v3, v5, :cond_6

    .line 753
    .line 754
    iget-object v2, v0, Lftt;->a:Landroid/content/Context;

    .line 755
    .line 756
    const v3, 0x7f14121a

    .line 757
    .line 758
    .line 759
    invoke-virtual {v2, v3}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 760
    .line 761
    .line 762
    move-result-object v2

    .line 763
    goto :goto_1

    .line 764
    :cond_6
    iget-object v3, v0, Lftt;->a:Landroid/content/Context;

    .line 765
    .line 766
    invoke-virtual {v2}, Landroid/util/SparseArray;->size()I

    .line 767
    .line 768
    .line 769
    move-result v2

    .line 770
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 771
    .line 772
    .line 773
    move-result-object v2

    .line 774
    new-array v4, v5, [Ljava/lang/Object;

    .line 775
    .line 776
    aput-object v2, v4, v6

    .line 777
    .line 778
    const v2, 0x7f141219

    .line 779
    .line 780
    .line 781
    invoke-virtual {v3, v2, v4}, Landroid/content/Context;->getString(I[Ljava/lang/Object;)Ljava/lang/String;

    .line 782
    .line 783
    .line 784
    move-result-object v2

    .line 785
    :goto_1
    move-object v8, v2

    .line 786
    iget-object v0, v0, Lftt;->a:Landroid/content/Context;

    .line 787
    .line 788
    const v2, 0x7f140d0a

    .line 789
    .line 790
    .line 791
    invoke-virtual {v0, v2}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 792
    .line 793
    .line 794
    move-result-object v9

    .line 795
    const v2, 0x7f14121c

    .line 796
    .line 797
    .line 798
    invoke-virtual {v0, v2}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 799
    .line 800
    .line 801
    move-result-object v10

    .line 802
    new-instance v11, Lfnf;

    .line 803
    .line 804
    const/16 v0, 0xd

    .line 805
    .line 806
    invoke-direct {v11, p0, v0}, Lfnf;-><init>(Ljava/lang/Object;I)V

    .line 807
    .line 808
    .line 809
    const-string v7, "undo_delete_toast"

    .line 810
    .line 811
    const/4 v12, 0x0

    .line 812
    invoke-static/range {v7 .. v12}, Lrxi;->b(Ljava/lang/String;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Landroid/view/View$OnClickListener;Landroid/view/View$OnClickListener;)Loyq;

    .line 813
    .line 814
    .line 815
    move-result-object v0

    .line 816
    new-instance v2, Lfss;

    .line 817
    .line 818
    invoke-direct {v2, p0, v1}, Lfss;-><init>(Ljava/lang/Object;I)V

    .line 819
    .line 820
    .line 821
    iput-object v2, v0, Loyq;->k:Ljava/lang/Runnable;

    .line 822
    .line 823
    new-instance v1, Lfts;

    .line 824
    .line 825
    invoke-direct {v1, p0, v6}, Lfts;-><init>(Ljava/lang/Object;I)V

    .line 826
    .line 827
    .line 828
    iput-object v1, v0, Loyq;->j:Ljava/util/function/Consumer;

    .line 829
    .line 830
    new-instance v1, Lftp;

    .line 831
    .line 832
    const/4 v2, 0x2

    .line 833
    invoke-direct {v1, p0, v2}, Lftp;-><init>(Ljava/lang/Object;I)V

    .line 834
    .line 835
    .line 836
    iput-object v1, v0, Loyq;->m:Loyt;

    .line 837
    .line 838
    invoke-virtual {v0}, Loyq;->a()Loyz;

    .line 839
    .line 840
    .line 841
    move-result-object p0

    .line 842
    invoke-static {p0}, Loyi;->a(Loyz;)V

    .line 843
    .line 844
    .line 845
    goto :goto_2

    .line 846
    :pswitch_10
    iget-object p0, p0, Lfss;->a:Ljava/lang/Object;

    .line 847
    .line 848
    check-cast p0, Lftr;

    .line 849
    .line 850
    iget-object p0, p0, Lftr;->b:Lwsj;

    .line 851
    .line 852
    invoke-interface {p0}, Lwsj;->get()Ljava/lang/Object;

    .line 853
    .line 854
    .line 855
    move-result-object p0

    .line 856
    check-cast p0, Lsgf;

    .line 857
    .line 858
    const-string v0, "quick_paste_plain_text_chip_banner_shown"

    .line 859
    .line 860
    invoke-virtual {p0, v0}, Lsgf;->c(Ljava/lang/String;)Lycb;

    .line 861
    .line 862
    .line 863
    goto :goto_2

    .line 864
    :pswitch_11
    new-instance v0, Lqey;

    .line 865
    .line 866
    const/16 v1, -0x2783

    .line 867
    .line 868
    const v2, 0x7fffffff

    .line 869
    .line 870
    .line 871
    invoke-direct {v0, v1, v3, v3, v2}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 872
    .line 873
    .line 874
    invoke-static {v0}, Lojj;->d(Lqey;)Lojj;

    .line 875
    .line 876
    .line 877
    move-result-object v0

    .line 878
    iget-object p0, p0, Lfss;->a:Ljava/lang/Object;

    .line 879
    .line 880
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/clipboard/ClipboardKeyboard;

    .line 881
    .line 882
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/libs/clipboard/ClipboardKeyboard;->z:Lpnq;

    .line 883
    .line 884
    invoke-interface {p0, v0}, Lpnq;->O(Lojj;)V

    .line 885
    .line 886
    .line 887
    goto :goto_2

    .line 888
    :pswitch_12
    iget-object p0, p0, Lfss;->a:Ljava/lang/Object;

    .line 889
    .line 890
    check-cast p0, Lfsl;

    .line 891
    .line 892
    invoke-virtual {p0}, Lfsl;->h()V

    .line 893
    .line 894
    .line 895
    goto :goto_2

    .line 896
    :pswitch_13
    iget-object p0, p0, Lfss;->a:Ljava/lang/Object;

    .line 897
    .line 898
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/clipboard/ClipboardKeyboard;

    .line 899
    .line 900
    iget-object v0, p0, Lcom/google/android/apps/inputmethod/libs/clipboard/ClipboardKeyboard;->d:Lftn;

    .line 901
    .line 902
    if-eqz v0, :cond_7

    .line 903
    .line 904
    invoke-virtual {v0}, Lqxi;->m()Z

    .line 905
    .line 906
    .line 907
    move-result v0

    .line 908
    if-eqz v0, :cond_7

    .line 909
    .line 910
    iget-object v0, p0, Lcom/google/android/apps/inputmethod/libs/clipboard/ClipboardKeyboard;->d:Lftn;

    .line 911
    .line 912
    iget-object v1, v0, Lqxi;->t:Landroid/view/View;

    .line 913
    .line 914
    if-eqz v1, :cond_7

    .line 915
    .line 916
    invoke-virtual {v0, v1}, Lqxi;->e(Landroid/view/View;)V

    .line 917
    .line 918
    .line 919
    :cond_7
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/libs/clipboard/ClipboardKeyboard;->z:Lpnq;

    .line 920
    .line 921
    const/16 v0, -0x2787

    .line 922
    .line 923
    invoke-static {v0, v3}, Lojj;->e(ILjava/lang/Object;)Lojj;

    .line 924
    .line 925
    .line 926
    move-result-object v0

    .line 927
    invoke-interface {p0, v0}, Lpnq;->O(Lojj;)V

    .line 928
    .line 929
    .line 930
    :cond_8
    :goto_2
    return-void

    .line 931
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
