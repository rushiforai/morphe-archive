.class public final synthetic Ljpy;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/function/Consumer;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Ljpy;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Ljpy;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final accept(Ljava/lang/Object;)V
    .locals 9

    .line 1
    iget v0, p0, Ljpy;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x3

    .line 4
    const/4 v2, 0x0

    .line 5
    const/4 v3, -0x1

    .line 6
    const/4 v4, 0x1

    .line 7
    packed-switch v0, :pswitch_data_0

    .line 8
    .line 9
    .line 10
    check-cast p1, Loyr;

    .line 11
    .line 12
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 13
    .line 14
    .line 15
    move-result-object p1

    .line 16
    invoke-virtual {p1}, Lj$/time/Instant;->toEpochMilli()J

    .line 17
    .line 18
    .line 19
    move-result-wide v0

    .line 20
    iget-object p0, p0, Ljpy;->a:Ljava/lang/Object;

    .line 21
    .line 22
    check-cast p0, Ljzu;

    .line 23
    .line 24
    iget-wide v5, p0, Ljzu;->d:J

    .line 25
    .line 26
    sub-long v5, v0, v5

    .line 27
    .line 28
    const-wide/16 v7, 0x3e8

    .line 29
    .line 30
    cmp-long p1, v5, v7

    .line 31
    .line 32
    if-ltz p1, :cond_4

    .line 33
    .line 34
    iget-object p0, p0, Ljzu;->c:Lqzm;

    .line 35
    .line 36
    const p1, 0x7f140a24

    .line 37
    .line 38
    .line 39
    invoke-virtual {p0, p1, v0, v1}, Lcgm;->s(IJ)V

    .line 40
    .line 41
    .line 42
    const p1, 0x7f140a23

    .line 43
    .line 44
    .line 45
    invoke-virtual {p0, p1, v2}, Lcgm;->l(II)I

    .line 46
    .line 47
    .line 48
    move-result v0

    .line 49
    add-int/2addr v0, v4

    .line 50
    invoke-virtual {p0, p1, v0}, Lcgm;->r(II)V

    .line 51
    .line 52
    .line 53
    return-void

    .line 54
    :pswitch_0
    check-cast p1, Ljava/lang/Integer;

    .line 55
    .line 56
    iget-object p0, p0, Ljpy;->a:Ljava/lang/Object;

    .line 57
    .line 58
    check-cast p0, Ljyw;

    .line 59
    .line 60
    invoke-virtual {p0}, Ljyw;->c()V

    .line 61
    .line 62
    .line 63
    return-void

    .line 64
    :pswitch_1
    check-cast p1, Lojj;

    .line 65
    .line 66
    iget-object p0, p0, Ljpy;->a:Ljava/lang/Object;

    .line 67
    .line 68
    invoke-interface {p0, p1}, Lkbf;->e(Lojj;)V

    .line 69
    .line 70
    .line 71
    return-void

    .line 72
    :pswitch_2
    check-cast p1, Lojj;

    .line 73
    .line 74
    iget-object p0, p0, Ljpy;->a:Ljava/lang/Object;

    .line 75
    .line 76
    invoke-interface {p0, p1}, Lpnq;->O(Lojj;)V

    .line 77
    .line 78
    .line 79
    return-void

    .line 80
    :pswitch_3
    check-cast p1, Lojj;

    .line 81
    .line 82
    iget-object p0, p0, Ljpy;->a:Ljava/lang/Object;

    .line 83
    .line 84
    check-cast p0, Ljty;

    .line 85
    .line 86
    iput-boolean v4, p0, Ljty;->g:Z

    .line 87
    .line 88
    iget-object p0, p0, Ljty;->b:Lpnq;

    .line 89
    .line 90
    invoke-interface {p0, p1}, Lpnq;->O(Lojj;)V

    .line 91
    .line 92
    .line 93
    return-void

    .line 94
    :pswitch_4
    check-cast p1, Lojj;

    .line 95
    .line 96
    iget-object p0, p0, Ljpy;->a:Ljava/lang/Object;

    .line 97
    .line 98
    check-cast p0, Ljtx;

    .line 99
    .line 100
    iput-boolean v4, p0, Ljtx;->g:Z

    .line 101
    .line 102
    iget-object p0, p0, Ljtx;->b:Lpnq;

    .line 103
    .line 104
    invoke-interface {p0, p1}, Lpnq;->O(Lojj;)V

    .line 105
    .line 106
    .line 107
    return-void

    .line 108
    :pswitch_5
    check-cast p1, Ljava/lang/Throwable;

    .line 109
    .line 110
    new-instance p1, Ljnk;

    .line 111
    .line 112
    iget-object p0, p0, Ljpy;->a:Ljava/lang/Object;

    .line 113
    .line 114
    const/16 v0, 0xb

    .line 115
    .line 116
    invoke-direct {p1, p0, v0}, Ljnk;-><init>(Ljava/lang/Object;I)V

    .line 117
    .line 118
    .line 119
    invoke-static {p1}, Lkvl;->ae(Ljava/lang/Runnable;)Lgol;

    .line 120
    .line 121
    .line 122
    move-result-object p1

    .line 123
    sget-object v0, Lxed;->a:Lwyx;

    .line 124
    .line 125
    check-cast p0, Ljtx;

    .line 126
    .line 127
    iget-object p0, p0, Ljtx;->c:Ljto;

    .line 128
    .line 129
    invoke-virtual {p0}, Ljto;->b()Lgpn;

    .line 130
    .line 131
    .line 132
    move-result-object v1

    .line 133
    invoke-static {v1}, Lj$/util/Optional;->of(Ljava/lang/Object;)Lj$/util/Optional;

    .line 134
    .line 135
    .line 136
    move-result-object v1

    .line 137
    iget-object v2, p0, Ljto;->e:Lgor;

    .line 138
    .line 139
    invoke-virtual {p0}, Ljto;->a()Lgpk;

    .line 140
    .line 141
    .line 142
    move-result-object v4

    .line 143
    invoke-virtual {v2, v0, v3, v1, v4}, Lgor;->f(Lwyx;ILj$/util/Optional;Lgpk;)V

    .line 144
    .line 145
    .line 146
    invoke-virtual {p0, p1}, Ljto;->j(Lgol;)V

    .line 147
    .line 148
    .line 149
    return-void

    .line 150
    :pswitch_6
    check-cast p1, Lozf;

    .line 151
    .line 152
    new-instance v0, Ljtr;

    .line 153
    .line 154
    invoke-direct {v0, p1}, Ljtr;-><init>(Lozf;)V

    .line 155
    .line 156
    .line 157
    iget-object p0, p0, Ljpy;->a:Ljava/lang/Object;

    .line 158
    .line 159
    check-cast p0, Lwys;

    .line 160
    .line 161
    invoke-virtual {p0, v0}, Lwys;->h(Ljava/lang/Object;)V

    .line 162
    .line 163
    .line 164
    return-void

    .line 165
    :pswitch_7
    check-cast p1, Lojj;

    .line 166
    .line 167
    iget-object p0, p0, Ljpy;->a:Ljava/lang/Object;

    .line 168
    .line 169
    invoke-interface {p0, p1}, Lpnq;->O(Lojj;)V

    .line 170
    .line 171
    .line 172
    return-void

    .line 173
    :pswitch_8
    check-cast p1, Lhbe;

    .line 174
    .line 175
    new-instance v0, Ljts;

    .line 176
    .line 177
    invoke-direct {v0, p1}, Ljts;-><init>(Lhbe;)V

    .line 178
    .line 179
    .line 180
    iget-object p0, p0, Ljpy;->a:Ljava/lang/Object;

    .line 181
    .line 182
    check-cast p0, Lwys;

    .line 183
    .line 184
    invoke-virtual {p0, v0}, Lwys;->h(Ljava/lang/Object;)V

    .line 185
    .line 186
    .line 187
    return-void

    .line 188
    :pswitch_9
    check-cast p1, Lojj;

    .line 189
    .line 190
    iget-object p0, p0, Ljpy;->a:Ljava/lang/Object;

    .line 191
    .line 192
    check-cast p0, Ljte;

    .line 193
    .line 194
    iput-boolean v4, p0, Ljte;->h:Z

    .line 195
    .line 196
    iget-object p0, p0, Ljte;->c:Lpnq;

    .line 197
    .line 198
    invoke-interface {p0, p1}, Lpnq;->O(Lojj;)V

    .line 199
    .line 200
    .line 201
    return-void

    .line 202
    :pswitch_a
    check-cast p1, Ljava/lang/Throwable;

    .line 203
    .line 204
    new-instance p1, Ljnk;

    .line 205
    .line 206
    iget-object p0, p0, Ljpy;->a:Ljava/lang/Object;

    .line 207
    .line 208
    const/4 v0, 0x7

    .line 209
    invoke-direct {p1, p0, v0}, Ljnk;-><init>(Ljava/lang/Object;I)V

    .line 210
    .line 211
    .line 212
    invoke-static {p1}, Ljte;->c(Ljava/lang/Runnable;)Lgol;

    .line 213
    .line 214
    .line 215
    move-result-object p1

    .line 216
    check-cast p0, Ljte;

    .line 217
    .line 218
    iget-object p0, p0, Ljte;->d:Ljso;

    .line 219
    .line 220
    invoke-virtual {p0, p1}, Ljso;->j(Lgol;)V

    .line 221
    .line 222
    .line 223
    return-void

    .line 224
    :pswitch_b
    check-cast p1, Lhbm;

    .line 225
    .line 226
    iget-object p0, p0, Ljpy;->a:Ljava/lang/Object;

    .line 227
    .line 228
    check-cast p0, Ljte;

    .line 229
    .line 230
    iget-object v0, p0, Ljte;->g:Lhdw;

    .line 231
    .line 232
    if-eqz v0, :cond_1

    .line 233
    .line 234
    iget-object v4, p1, Lhbm;->d:Lwyx;

    .line 235
    .line 236
    new-instance v5, Lhdr;

    .line 237
    .line 238
    const/16 v6, 0x8

    .line 239
    .line 240
    invoke-direct {v5, v0, v6}, Lhdr;-><init>(Ljava/lang/Object;I)V

    .line 241
    .line 242
    .line 243
    invoke-static {v4, v5}, Lwcs;->ar(Ljava/lang/Iterable;Lwrm;)I

    .line 244
    .line 245
    .line 246
    move-result v4

    .line 247
    if-eq v4, v3, :cond_0

    .line 248
    .line 249
    iget-object v0, p1, Lhbm;->f:Lwrk;

    .line 250
    .line 251
    invoke-virtual {v0}, Lwrk;->f()Z

    .line 252
    .line 253
    .line 254
    move-result v0

    .line 255
    add-int/2addr v4, v1

    .line 256
    add-int v3, v4, v0

    .line 257
    .line 258
    goto :goto_0

    .line 259
    :cond_0
    sget-object v1, Ljte;->a:Lxhg;

    .line 260
    .line 261
    invoke-virtual {v1}, Lxgw;->d()Lxhu;

    .line 262
    .line 263
    .line 264
    move-result-object v1

    .line 265
    check-cast v1, Lxhd;

    .line 266
    .line 267
    const/16 v4, 0x126

    .line 268
    .line 269
    const-string v5, "StickerRevampKeyboardPeer.java"

    .line 270
    .line 271
    const-string v6, "com/google/android/apps/inputmethod/libs/search/sticker/StickerRevampKeyboardPeer"

    .line 272
    .line 273
    const-string v7, "fetchPacksData"

    .line 274
    .line 275
    invoke-interface {v1, v6, v7, v4, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 276
    .line 277
    .line 278
    move-result-object v1

    .line 279
    check-cast v1, Lxhd;

    .line 280
    .line 281
    iget-object v0, v0, Lhdw;->b:Ljava/lang/String;

    .line 282
    .line 283
    const-string v4, "Can\'t open to opened sticker pack id %s."

    .line 284
    .line 285
    invoke-interface {v1, v4, v0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 286
    .line 287
    .line 288
    :cond_1
    :goto_0
    iget-object v0, p0, Ljte;->d:Ljso;

    .line 289
    .line 290
    invoke-virtual {v0, p1, v3, v2}, Ljso;->l(Lhbm;IZ)V

    .line 291
    .line 292
    .line 293
    iget-object p1, p1, Lhbm;->f:Lwrk;

    .line 294
    .line 295
    invoke-virtual {p1}, Lwrk;->f()Z

    .line 296
    .line 297
    .line 298
    move-result v0

    .line 299
    if-eqz v0, :cond_4

    .line 300
    .line 301
    iget-object v0, p0, Ljte;->e:Ljrt;

    .line 302
    .line 303
    invoke-virtual {p1}, Lwrk;->b()Ljava/lang/Object;

    .line 304
    .line 305
    .line 306
    move-result-object p1

    .line 307
    check-cast p1, Lhbk;

    .line 308
    .line 309
    iget-object p0, p0, Ljte;->c:Lpnq;

    .line 310
    .line 311
    invoke-interface {p0}, Lpnq;->D()Lqhw;

    .line 312
    .line 313
    .line 314
    move-result-object p0

    .line 315
    invoke-virtual {v0, p1, p0}, Ljrt;->e(Lhbk;Lqhw;)V

    .line 316
    .line 317
    .line 318
    return-void

    .line 319
    :pswitch_c
    check-cast p1, Lhbm;

    .line 320
    .line 321
    iget-object v0, p1, Lhbm;->d:Lwyx;

    .line 322
    .line 323
    iget-object p1, p1, Lhbm;->c:Lwyx;

    .line 324
    .line 325
    new-instance v2, Lwys;

    .line 326
    .line 327
    const/4 v3, 0x4

    .line 328
    invoke-direct {v2, v3}, Lwym;-><init>(I)V

    .line 329
    .line 330
    .line 331
    invoke-virtual {v0}, Lwyx;->isEmpty()Z

    .line 332
    .line 333
    .line 334
    move-result v3

    .line 335
    iget-object p0, p0, Ljpy;->a:Ljava/lang/Object;

    .line 336
    .line 337
    if-nez v3, :cond_2

    .line 338
    .line 339
    new-instance v3, Ljsz;

    .line 340
    .line 341
    move-object v4, p0

    .line 342
    check-cast v4, Lcom/google/android/apps/inputmethod/libs/search/sticker/StickerPacksManagementActivity;

    .line 343
    .line 344
    const v5, 0x7f140da3

    .line 345
    .line 346
    .line 347
    invoke-virtual {v4, v5}, Lcom/google/android/apps/inputmethod/libs/search/sticker/StickerPacksManagementActivity;->getString(I)Ljava/lang/String;

    .line 348
    .line 349
    .line 350
    move-result-object v4

    .line 351
    sget-object v5, Ljsy;->a:Ljsy;

    .line 352
    .line 353
    invoke-direct {v3, v4, v5}, Ljsz;-><init>(Ljava/lang/String;Ljsy;)V

    .line 354
    .line 355
    .line 356
    invoke-virtual {v2, v3}, Lwys;->h(Ljava/lang/Object;)V

    .line 357
    .line 358
    .line 359
    :cond_2
    invoke-virtual {v2, v0}, Lwys;->j(Ljava/lang/Iterable;)V

    .line 360
    .line 361
    .line 362
    invoke-virtual {p1}, Lwyx;->isEmpty()Z

    .line 363
    .line 364
    .line 365
    move-result v0

    .line 366
    if-nez v0, :cond_3

    .line 367
    .line 368
    new-instance v0, Ljsz;

    .line 369
    .line 370
    move-object v3, p0

    .line 371
    check-cast v3, Lcom/google/android/apps/inputmethod/libs/search/sticker/StickerPacksManagementActivity;

    .line 372
    .line 373
    const v4, 0x7f140da4

    .line 374
    .line 375
    .line 376
    invoke-virtual {v3, v4}, Lcom/google/android/apps/inputmethod/libs/search/sticker/StickerPacksManagementActivity;->getString(I)Ljava/lang/String;

    .line 377
    .line 378
    .line 379
    move-result-object v3

    .line 380
    sget-object v4, Ljsy;->b:Ljsy;

    .line 381
    .line 382
    invoke-direct {v0, v3, v4}, Ljsz;-><init>(Ljava/lang/String;Ljsy;)V

    .line 383
    .line 384
    .line 385
    invoke-virtual {v2, v0}, Lwys;->h(Ljava/lang/Object;)V

    .line 386
    .line 387
    .line 388
    :cond_3
    invoke-static {p1}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 389
    .line 390
    .line 391
    move-result-object p1

    .line 392
    new-instance v0, Ljqh;

    .line 393
    .line 394
    invoke-direct {v0, v1}, Ljqh;-><init>(I)V

    .line 395
    .line 396
    .line 397
    invoke-interface {p1, v0}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 398
    .line 399
    .line 400
    move-result-object p1

    .line 401
    sget-object v0, Lwwd;->a:Lj$/util/stream/Collector;

    .line 402
    .line 403
    invoke-interface {p1, v0}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 404
    .line 405
    .line 406
    move-result-object p1

    .line 407
    check-cast p1, Ljava/lang/Iterable;

    .line 408
    .line 409
    invoke-virtual {v2, p1}, Lwys;->j(Ljava/lang/Iterable;)V

    .line 410
    .line 411
    .line 412
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/search/sticker/StickerPacksManagementActivity;

    .line 413
    .line 414
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/libs/search/sticker/StickerPacksManagementActivity;->p:Lreh;

    .line 415
    .line 416
    invoke-virtual {v2}, Lwys;->g()Lwyx;

    .line 417
    .line 418
    .line 419
    move-result-object p1

    .line 420
    invoke-virtual {p0, p1}, Lreh;->S(Ljava/lang/Iterable;)V

    .line 421
    .line 422
    .line 423
    goto :goto_1

    .line 424
    :pswitch_d
    const-class v0, Lhbk;

    .line 425
    .line 426
    check-cast p1, Lwyx;

    .line 427
    .line 428
    iget-object p0, p0, Ljpy;->a:Ljava/lang/Object;

    .line 429
    .line 430
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/search/sticker/StickerFavoritePacksReorderActivity;

    .line 431
    .line 432
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/libs/search/sticker/StickerFavoritePacksReorderActivity;->p:Lreh;

    .line 433
    .line 434
    invoke-virtual {p0, v0, p1}, Lreh;->T(Ljava/lang/Class;Ljava/util/Collection;)V

    .line 435
    .line 436
    .line 437
    goto :goto_1

    .line 438
    :pswitch_e
    check-cast p1, Lojj;

    .line 439
    .line 440
    iget-object p0, p0, Ljpy;->a:Ljava/lang/Object;

    .line 441
    .line 442
    check-cast p0, Lhec;

    .line 443
    .line 444
    invoke-virtual {p0}, Lhec;->ab()Loki;

    .line 445
    .line 446
    .line 447
    move-result-object p0

    .line 448
    invoke-virtual {p0, p1}, Loki;->O(Lojj;)V

    .line 449
    .line 450
    .line 451
    goto :goto_1

    .line 452
    :pswitch_f
    check-cast p1, Lnev;

    .line 453
    .line 454
    iget-object p0, p0, Ljpy;->a:Ljava/lang/Object;

    .line 455
    .line 456
    check-cast p0, Ljso;

    .line 457
    .line 458
    iput-object p1, p0, Ljso;->n:Lnev;

    .line 459
    .line 460
    iget-object v0, p0, Ljso;->o:Ljsn;

    .line 461
    .line 462
    sget-object v1, Ljsn;->g:Ljsn;

    .line 463
    .line 464
    if-ne v0, v1, :cond_4

    .line 465
    .line 466
    iget-object p0, p0, Ljso;->c:Lcom/google/android/apps/inputmethod/libs/search/widget/CategoryViewPager;

    .line 467
    .line 468
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 469
    .line 470
    .line 471
    move-result-object v0

    .line 472
    invoke-virtual {p0, v0}, Lcom/google/android/apps/inputmethod/libs/search/widget/CategoryViewPager;->u(Ljava/lang/Integer;)Landroid/view/View;

    .line 473
    .line 474
    .line 475
    move-result-object p0

    .line 476
    if-eqz p0, :cond_4

    .line 477
    .line 478
    invoke-static {p0}, Ljso;->e(Landroid/view/View;)Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    .line 479
    .line 480
    .line 481
    move-result-object p0

    .line 482
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;->a()Lreh;

    .line 483
    .line 484
    .line 485
    move-result-object p0

    .line 486
    if-eqz p0, :cond_4

    .line 487
    .line 488
    invoke-virtual {p0, p1}, Lreh;->K(Ljava/lang/Object;)V

    .line 489
    .line 490
    .line 491
    goto :goto_1

    .line 492
    :pswitch_10
    check-cast p1, Lojj;

    .line 493
    .line 494
    iget-object p0, p0, Ljpy;->a:Ljava/lang/Object;

    .line 495
    .line 496
    invoke-interface {p0, p1}, Lpnq;->O(Lojj;)V

    .line 497
    .line 498
    .line 499
    goto :goto_1

    .line 500
    :pswitch_11
    check-cast p1, Ljqd;

    .line 501
    .line 502
    iget-object p0, p0, Ljpy;->a:Ljava/lang/Object;

    .line 503
    .line 504
    check-cast p0, Lwys;

    .line 505
    .line 506
    invoke-virtual {p0, p1}, Lwys;->h(Ljava/lang/Object;)V

    .line 507
    .line 508
    .line 509
    goto :goto_1

    .line 510
    :pswitch_12
    check-cast p1, Ljava/lang/String;

    .line 511
    .line 512
    iget-object p0, p0, Ljpy;->a:Ljava/lang/Object;

    .line 513
    .line 514
    check-cast p0, Ljok;

    .line 515
    .line 516
    invoke-virtual {p0, p1}, Ljok;->j(Ljava/lang/String;)V

    .line 517
    .line 518
    .line 519
    goto :goto_1

    .line 520
    :pswitch_13
    check-cast p1, Lojj;

    .line 521
    .line 522
    iget-object p0, p0, Ljpy;->a:Ljava/lang/Object;

    .line 523
    .line 524
    invoke-interface {p0, p1}, Lpnq;->O(Lojj;)V

    .line 525
    .line 526
    .line 527
    :cond_4
    :goto_1
    return-void

    .line 528
    nop

    .line 529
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

.method public final synthetic andThen(Ljava/util/function/Consumer;)Ljava/util/function/Consumer;
    .locals 1

    .line 1
    iget v0, p0, Ljpy;->$cid:I

    .line 2
    .line 3
    packed-switch v0, :pswitch_data_0

    .line 4
    .line 5
    .line 6
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 7
    .line 8
    .line 9
    move-result-object p0

    .line 10
    goto :goto_0

    .line 11
    :pswitch_0
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    goto :goto_0

    .line 16
    :pswitch_1
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    goto :goto_0

    .line 21
    :pswitch_2
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    goto :goto_0

    .line 26
    :pswitch_3
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    goto :goto_0

    .line 31
    :pswitch_4
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 32
    .line 33
    .line 34
    move-result-object p0

    .line 35
    goto :goto_0

    .line 36
    :pswitch_5
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 37
    .line 38
    .line 39
    move-result-object p0

    .line 40
    goto :goto_0

    .line 41
    :pswitch_6
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 42
    .line 43
    .line 44
    move-result-object p0

    .line 45
    goto :goto_0

    .line 46
    :pswitch_7
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 47
    .line 48
    .line 49
    move-result-object p0

    .line 50
    goto :goto_0

    .line 51
    :pswitch_8
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 52
    .line 53
    .line 54
    move-result-object p0

    .line 55
    goto :goto_0

    .line 56
    :pswitch_9
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 57
    .line 58
    .line 59
    move-result-object p0

    .line 60
    goto :goto_0

    .line 61
    :pswitch_a
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 62
    .line 63
    .line 64
    move-result-object p0

    .line 65
    goto :goto_0

    .line 66
    :pswitch_b
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 67
    .line 68
    .line 69
    move-result-object p0

    .line 70
    goto :goto_0

    .line 71
    :pswitch_c
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 72
    .line 73
    .line 74
    move-result-object p0

    .line 75
    goto :goto_0

    .line 76
    :pswitch_d
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 77
    .line 78
    .line 79
    move-result-object p0

    .line 80
    goto :goto_0

    .line 81
    :pswitch_e
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 82
    .line 83
    .line 84
    move-result-object p0

    .line 85
    goto :goto_0

    .line 86
    :pswitch_f
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 87
    .line 88
    .line 89
    move-result-object p0

    .line 90
    goto :goto_0

    .line 91
    :pswitch_10
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 92
    .line 93
    .line 94
    move-result-object p0

    .line 95
    goto :goto_0

    .line 96
    :pswitch_11
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 97
    .line 98
    .line 99
    move-result-object p0

    .line 100
    goto :goto_0

    .line 101
    :pswitch_12
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 102
    .line 103
    .line 104
    move-result-object p0

    .line 105
    goto :goto_0

    .line 106
    :pswitch_13
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 107
    .line 108
    .line 109
    move-result-object p0

    .line 110
    :goto_0
    return-object p0

    .line 111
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
