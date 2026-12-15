.class public final synthetic Looy;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Landroid/view/View$OnClickListener;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;

.field public final synthetic b:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p3, p0, Looy;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Looy;->a:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Looy;->b:Ljava/lang/Object;

    .line 9
    .line 10
    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V
    .locals 0

    .line 11
    iput p3, p0, Looy;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Looy;->b:Ljava/lang/Object;

    iput-object p2, p0, Looy;->a:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final onClick(Landroid/view/View;)V
    .locals 14

    .line 1
    iget p1, p0, Looy;->$cid:I

    .line 2
    .line 3
    const-wide/16 v0, 0xfa

    .line 4
    .line 5
    const v2, 0x7f14095f

    .line 6
    .line 7
    .line 8
    const/4 v3, 0x5

    .line 9
    const/4 v4, 0x0

    .line 10
    const/4 v5, 0x1

    .line 11
    packed-switch p1, :pswitch_data_0

    .line 12
    .line 13
    .line 14
    new-instance p1, Ladnf;

    .line 15
    .line 16
    invoke-direct {p1}, Ladnf;-><init>()V

    .line 17
    .line 18
    .line 19
    iget-object v0, p0, Looy;->b:Ljava/lang/Object;

    .line 20
    .line 21
    check-cast v0, Lvte;

    .line 22
    .line 23
    const/4 v1, 0x6

    .line 24
    invoke-virtual {v0, v1}, Lvte;->o(I)V

    .line 25
    .line 26
    .line 27
    iget-object v1, v0, Lvte;->i:Landroid/widget/LinearLayout;

    .line 28
    .line 29
    invoke-static {v1}, Lvrk;->h(Landroid/view/View;)V

    .line 30
    .line 31
    .line 32
    iget-object v0, v0, Lvte;->u:Landroid/app/Activity;

    .line 33
    .line 34
    invoke-virtual {v0}, Landroid/app/Activity;->finish()V

    .line 35
    .line 36
    .line 37
    iget-object p0, p0, Looy;->a:Ljava/lang/Object;

    .line 38
    .line 39
    check-cast p0, Ljava/lang/String;

    .line 40
    .line 41
    invoke-static {p1, v0, p0}, Lswj;->m(Ladnf;Landroid/content/Context;Ljava/lang/String;)V

    .line 42
    .line 43
    .line 44
    return-void

    .line 45
    :pswitch_0
    iget-object p1, p0, Looy;->b:Ljava/lang/Object;

    .line 46
    .line 47
    check-cast p1, Landroid/view/ViewGroup;

    .line 48
    .line 49
    invoke-static {p1}, Lvsq;->c(Landroid/view/ViewGroup;)V

    .line 50
    .line 51
    .line 52
    new-instance p1, Landroid/os/Handler;

    .line 53
    .line 54
    invoke-direct {p1}, Landroid/os/Handler;-><init>()V

    .line 55
    .line 56
    .line 57
    new-instance v2, Lviy;

    .line 58
    .line 59
    iget-object p0, p0, Looy;->a:Ljava/lang/Object;

    .line 60
    .line 61
    const/16 v3, 0xc

    .line 62
    .line 63
    invoke-direct {v2, p0, v3}, Lviy;-><init>(Ljava/lang/Object;I)V

    .line 64
    .line 65
    .line 66
    invoke-virtual {p1, v2, v0, v1}, Landroid/os/Handler;->postDelayed(Ljava/lang/Runnable;J)Z

    .line 67
    .line 68
    .line 69
    return-void

    .line 70
    :pswitch_1
    iget-object p1, p0, Looy;->b:Ljava/lang/Object;

    .line 71
    .line 72
    check-cast p1, Landroid/view/ViewGroup;

    .line 73
    .line 74
    invoke-static {p1}, Lvsq;->c(Landroid/view/ViewGroup;)V

    .line 75
    .line 76
    .line 77
    new-instance p1, Landroid/os/Handler;

    .line 78
    .line 79
    invoke-direct {p1}, Landroid/os/Handler;-><init>()V

    .line 80
    .line 81
    .line 82
    new-instance v2, Lviy;

    .line 83
    .line 84
    iget-object p0, p0, Looy;->a:Ljava/lang/Object;

    .line 85
    .line 86
    const/16 v3, 0xb

    .line 87
    .line 88
    invoke-direct {v2, p0, v3}, Lviy;-><init>(Ljava/lang/Object;I)V

    .line 89
    .line 90
    .line 91
    invoke-virtual {p1, v2, v0, v1}, Landroid/os/Handler;->postDelayed(Ljava/lang/Runnable;J)Z

    .line 92
    .line 93
    .line 94
    return-void

    .line 95
    :pswitch_2
    iget-object p1, p0, Looy;->b:Ljava/lang/Object;

    .line 96
    .line 97
    check-cast p1, Lvsi;

    .line 98
    .line 99
    invoke-virtual {p1}, Lvsi;->a()Lvqs;

    .line 100
    .line 101
    .line 102
    move-result-object v0

    .line 103
    if-eqz v0, :cond_2

    .line 104
    .line 105
    new-instance v1, Ljava/util/ArrayList;

    .line 106
    .line 107
    invoke-direct {v1}, Ljava/util/ArrayList;-><init>()V

    .line 108
    .line 109
    .line 110
    move v2, v4

    .line 111
    :goto_0
    iget-object v6, p1, Lvsi;->o:Lylb;

    .line 112
    .line 113
    iget-object v6, v6, Lylb;->b:Ljava/lang/Object;

    .line 114
    .line 115
    check-cast v6, [Z

    .line 116
    .line 117
    array-length v7, v6

    .line 118
    if-ge v2, v7, :cond_1

    .line 119
    .line 120
    aget-boolean v6, v6, v2

    .line 121
    .line 122
    if-eqz v6, :cond_0

    .line 123
    .line 124
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 125
    .line 126
    .line 127
    move-result-object v6

    .line 128
    invoke-interface {v1, v6}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 129
    .line 130
    .line 131
    :cond_0
    add-int/lit8 v2, v2, 0x1

    .line 132
    .line 133
    goto :goto_0

    .line 134
    :cond_1
    sget-object v2, Lswj;->a:Lacjv;

    .line 135
    .line 136
    invoke-static {v1}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 137
    .line 138
    .line 139
    invoke-static {v2, v0}, Lacjv;->m(Lacjv;Lvqs;)V

    .line 140
    .line 141
    .line 142
    :cond_2
    iget-object p0, p0, Looy;->a:Ljava/lang/Object;

    .line 143
    .line 144
    iget-object v0, p1, Lvsi;->o:Lylb;

    .line 145
    .line 146
    sget-object v1, Labfg;->a:Labfg;

    .line 147
    .line 148
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 149
    .line 150
    .line 151
    move-result-object v1

    .line 152
    iget-object v2, p1, Lvsi;->g:Lvqu;

    .line 153
    .line 154
    invoke-virtual {v2}, Lvqu;->c()Z

    .line 155
    .line 156
    .line 157
    move-result v2

    .line 158
    if-eqz v2, :cond_b

    .line 159
    .line 160
    sget-object v2, Labfb;->a:Labfb;

    .line 161
    .line 162
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 163
    .line 164
    .line 165
    move-result-object v2

    .line 166
    move-object v6, p0

    .line 167
    check-cast v6, Labfv;

    .line 168
    .line 169
    iget v7, v6, Labfv;->c:I

    .line 170
    .line 171
    if-ne v7, v3, :cond_3

    .line 172
    .line 173
    iget-object v7, v6, Labfv;->d:Ljava/lang/Object;

    .line 174
    .line 175
    check-cast v7, Labfn;

    .line 176
    .line 177
    goto :goto_1

    .line 178
    :cond_3
    sget-object v7, Labfn;->a:Labfn;

    .line 179
    .line 180
    :goto_1
    iget-object v7, v7, Labfn;->c:Laben;

    .line 181
    .line 182
    if-nez v7, :cond_4

    .line 183
    .line 184
    sget-object v7, Laben;->a:Laben;

    .line 185
    .line 186
    :cond_4
    iget-object v7, v7, Laben;->b:Laaxu;

    .line 187
    .line 188
    :goto_2
    iget-object v8, v0, Lylb;->b:Ljava/lang/Object;

    .line 189
    .line 190
    check-cast v8, [Z

    .line 191
    .line 192
    array-length v9, v8

    .line 193
    if-ge v4, v9, :cond_b

    .line 194
    .line 195
    aget-boolean v8, v8, v4

    .line 196
    .line 197
    const/4 v9, 0x3

    .line 198
    if-eqz v8, :cond_a

    .line 199
    .line 200
    invoke-interface {v7, v4}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 201
    .line 202
    .line 203
    move-result-object v8

    .line 204
    check-cast v8, Labem;

    .line 205
    .line 206
    iget-object v8, v8, Labem;->e:Ljava/lang/String;

    .line 207
    .line 208
    invoke-interface {v7, v4}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 209
    .line 210
    .line 211
    move-result-object v10

    .line 212
    check-cast v10, Labem;

    .line 213
    .line 214
    iget v10, v10, Labem;->c:I

    .line 215
    .line 216
    invoke-static {v10}, La;->aw(I)I

    .line 217
    .line 218
    .line 219
    move-result v10

    .line 220
    const/4 v11, 0x4

    .line 221
    if-eqz v10, :cond_5

    .line 222
    .line 223
    if-ne v10, v11, :cond_5

    .line 224
    .line 225
    iget-object v10, v0, Lylb;->a:Ljava/lang/Object;

    .line 226
    .line 227
    invoke-static {v10}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 228
    .line 229
    .line 230
    move-result v12

    .line 231
    if-nez v12, :cond_5

    .line 232
    .line 233
    move-object v8, v10

    .line 234
    :cond_5
    sget-object v10, Labfe;->a:Labfe;

    .line 235
    .line 236
    invoke-virtual {v10}, Laaxe;->n()Laawz;

    .line 237
    .line 238
    .line 239
    move-result-object v10

    .line 240
    invoke-interface {v7, v4}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 241
    .line 242
    .line 243
    move-result-object v12

    .line 244
    check-cast v12, Labem;

    .line 245
    .line 246
    iget v12, v12, Labem;->d:I

    .line 247
    .line 248
    invoke-virtual {v10}, Laawz;->O()V

    .line 249
    .line 250
    .line 251
    iget-object v13, v10, Laawz;->b:Laaxe;

    .line 252
    .line 253
    check-cast v13, Labfe;

    .line 254
    .line 255
    iput v12, v13, Labfe;->c:I

    .line 256
    .line 257
    invoke-virtual {v10}, Laawz;->O()V

    .line 258
    .line 259
    .line 260
    iget-object v12, v10, Laawz;->b:Laaxe;

    .line 261
    .line 262
    check-cast v12, Labfe;

    .line 263
    .line 264
    invoke-static {v8}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 265
    .line 266
    .line 267
    check-cast v8, Ljava/lang/String;

    .line 268
    .line 269
    iput-object v8, v12, Labfe;->d:Ljava/lang/String;

    .line 270
    .line 271
    invoke-interface {v7, v4}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 272
    .line 273
    .line 274
    move-result-object v8

    .line 275
    check-cast v8, Labem;

    .line 276
    .line 277
    iget v8, v8, Labem;->c:I

    .line 278
    .line 279
    invoke-static {v8}, La;->aw(I)I

    .line 280
    .line 281
    .line 282
    move-result v8

    .line 283
    if-nez v8, :cond_6

    .line 284
    .line 285
    move v8, v5

    .line 286
    :cond_6
    add-int/lit8 v8, v8, -0x2

    .line 287
    .line 288
    if-eq v8, v5, :cond_8

    .line 289
    .line 290
    const/4 v12, 0x2

    .line 291
    if-eq v8, v12, :cond_9

    .line 292
    .line 293
    if-eq v8, v9, :cond_7

    .line 294
    .line 295
    move v11, v12

    .line 296
    goto :goto_3

    .line 297
    :cond_7
    move v11, v3

    .line 298
    goto :goto_3

    .line 299
    :cond_8
    move v11, v9

    .line 300
    :cond_9
    :goto_3
    invoke-virtual {v10}, Laawz;->O()V

    .line 301
    .line 302
    .line 303
    iget-object v8, v10, Laawz;->b:Laaxe;

    .line 304
    .line 305
    check-cast v8, Labfe;

    .line 306
    .line 307
    invoke-static {v11}, La;->am(I)I

    .line 308
    .line 309
    .line 310
    move-result v11

    .line 311
    iput v11, v8, Labfe;->b:I

    .line 312
    .line 313
    invoke-virtual {v10}, Laawz;->J()Laaxe;

    .line 314
    .line 315
    .line 316
    move-result-object v8

    .line 317
    check-cast v8, Labfe;

    .line 318
    .line 319
    invoke-virtual {v2, v8}, Laawz;->cH(Labfe;)V

    .line 320
    .line 321
    .line 322
    iget-object v8, p1, Lvsi;->g:Lvqu;

    .line 323
    .line 324
    invoke-virtual {v8}, Lvqu;->a()V

    .line 325
    .line 326
    .line 327
    :cond_a
    iget v8, v6, Labfv;->e:I

    .line 328
    .line 329
    invoke-virtual {v1}, Laawz;->O()V

    .line 330
    .line 331
    .line 332
    iget-object v10, v1, Laawz;->b:Laaxe;

    .line 333
    .line 334
    check-cast v10, Labfg;

    .line 335
    .line 336
    iput v8, v10, Labfg;->d:I

    .line 337
    .line 338
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    .line 339
    .line 340
    .line 341
    move-result-object v8

    .line 342
    check-cast v8, Labfb;

    .line 343
    .line 344
    invoke-virtual {v1}, Laawz;->O()V

    .line 345
    .line 346
    .line 347
    iget-object v10, v1, Laawz;->b:Laaxe;

    .line 348
    .line 349
    check-cast v10, Labfg;

    .line 350
    .line 351
    invoke-static {v8}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 352
    .line 353
    .line 354
    iput-object v8, v10, Labfg;->c:Ljava/lang/Object;

    .line 355
    .line 356
    iput v9, v10, Labfg;->b:I

    .line 357
    .line 358
    add-int/lit8 v4, v4, 0x1

    .line 359
    .line 360
    goto/16 :goto_2

    .line 361
    .line 362
    :cond_b
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 363
    .line 364
    .line 365
    move-result-object v0

    .line 366
    check-cast v0, Labfg;

    .line 367
    .line 368
    if-eqz v0, :cond_c

    .line 369
    .line 370
    iget-object v1, p1, Lvsi;->c:Lvqt;

    .line 371
    .line 372
    iput-object v0, v1, Lvqt;->a:Labfg;

    .line 373
    .line 374
    :cond_c
    check-cast p0, Labfv;

    .line 375
    .line 376
    invoke-virtual {p1, p0}, Lvsi;->b(Labfv;)V

    .line 377
    .line 378
    .line 379
    invoke-virtual {p1}, Lvsi;->c()V

    .line 380
    .line 381
    .line 382
    return-void

    .line 383
    :pswitch_3
    new-instance p1, Ladnf;

    .line 384
    .line 385
    invoke-direct {p1}, Ladnf;-><init>()V

    .line 386
    .line 387
    .line 388
    iget-object v0, p0, Looy;->b:Ljava/lang/Object;

    .line 389
    .line 390
    check-cast v0, Lvsi;

    .line 391
    .line 392
    iget-object v1, v0, Lvsi;->d:Landroid/content/Context;

    .line 393
    .line 394
    iget-object v2, v0, Lvsi;->k:Ljava/lang/String;

    .line 395
    .line 396
    iget-object v3, v0, Lvsi;->h:Labge;

    .line 397
    .line 398
    iget-object v4, v0, Lvsi;->f:Labfp;

    .line 399
    .line 400
    invoke-static {v4}, Lvrk;->l(Labfp;)Z

    .line 401
    .line 402
    .line 403
    move-result v4

    .line 404
    invoke-virtual {v0, v1, v2, v3, v4}, Lvsi;->j(Landroid/content/Context;Ljava/lang/String;Labge;Z)V

    .line 405
    .line 406
    .line 407
    iget-object v1, v0, Lvsi;->b:Lvsh;

    .line 408
    .line 409
    invoke-interface {v1}, Lvsh;->dismissAllowingStateLoss()V

    .line 410
    .line 411
    .line 412
    iget-object v0, v0, Lvsi;->d:Landroid/content/Context;

    .line 413
    .line 414
    iget-object p0, p0, Looy;->a:Ljava/lang/Object;

    .line 415
    .line 416
    check-cast p0, Ljava/lang/String;

    .line 417
    .line 418
    invoke-static {p1, v0, p0}, Lswj;->m(Ladnf;Landroid/content/Context;Ljava/lang/String;)V

    .line 419
    .line 420
    .line 421
    return-void

    .line 422
    :pswitch_4
    iget-object p1, p0, Looy;->b:Ljava/lang/Object;

    .line 423
    .line 424
    check-cast p1, Lvsi;

    .line 425
    .line 426
    iget-object v0, p1, Lvsi;->l:Ljava/lang/String;

    .line 427
    .line 428
    sget-object v1, Labfg;->a:Labfg;

    .line 429
    .line 430
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 431
    .line 432
    .line 433
    move-result-object v1

    .line 434
    iget-object v2, p1, Lvsi;->g:Lvqu;

    .line 435
    .line 436
    invoke-virtual {v2}, Lvqu;->c()Z

    .line 437
    .line 438
    .line 439
    move-result v2

    .line 440
    iget-object p0, p0, Looy;->a:Ljava/lang/Object;

    .line 441
    .line 442
    if-eqz v2, :cond_d

    .line 443
    .line 444
    invoke-static {v0}, Lwcs;->bF(Ljava/lang/String;)Ljava/lang/String;

    .line 445
    .line 446
    .line 447
    move-result-object v0

    .line 448
    sget-object v2, Labfc;->a:Labfc;

    .line 449
    .line 450
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 451
    .line 452
    .line 453
    move-result-object v2

    .line 454
    invoke-virtual {v2}, Laawz;->O()V

    .line 455
    .line 456
    .line 457
    iget-object v4, v2, Laawz;->b:Laaxe;

    .line 458
    .line 459
    check-cast v4, Labfc;

    .line 460
    .line 461
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 462
    .line 463
    .line 464
    iput-object v0, v4, Labfc;->b:Ljava/lang/String;

    .line 465
    .line 466
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    .line 467
    .line 468
    .line 469
    move-result-object v0

    .line 470
    check-cast v0, Labfc;

    .line 471
    .line 472
    move-object v2, p0

    .line 473
    check-cast v2, Labfv;

    .line 474
    .line 475
    iget v2, v2, Labfv;->e:I

    .line 476
    .line 477
    invoke-virtual {v1}, Laawz;->O()V

    .line 478
    .line 479
    .line 480
    iget-object v4, v1, Laawz;->b:Laaxe;

    .line 481
    .line 482
    check-cast v4, Labfg;

    .line 483
    .line 484
    iput v2, v4, Labfg;->d:I

    .line 485
    .line 486
    invoke-virtual {v1}, Laawz;->O()V

    .line 487
    .line 488
    .line 489
    iget-object v2, v1, Laawz;->b:Laaxe;

    .line 490
    .line 491
    check-cast v2, Labfg;

    .line 492
    .line 493
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 494
    .line 495
    .line 496
    iput-object v0, v2, Labfg;->c:Ljava/lang/Object;

    .line 497
    .line 498
    iput v3, v2, Labfg;->b:I

    .line 499
    .line 500
    :cond_d
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 501
    .line 502
    .line 503
    move-result-object v0

    .line 504
    check-cast v0, Labfg;

    .line 505
    .line 506
    if-eqz v0, :cond_e

    .line 507
    .line 508
    iget-object v1, p1, Lvsi;->c:Lvqt;

    .line 509
    .line 510
    iput-object v0, v1, Lvqt;->a:Labfg;

    .line 511
    .line 512
    :cond_e
    check-cast p0, Labfv;

    .line 513
    .line 514
    invoke-virtual {p1, p0}, Lvsi;->b(Labfv;)V

    .line 515
    .line 516
    .line 517
    invoke-virtual {p1}, Lvsi;->c()V

    .line 518
    .line 519
    .line 520
    return-void

    .line 521
    :pswitch_5
    iget-object p1, p0, Looy;->a:Ljava/lang/Object;

    .line 522
    .line 523
    iget-object p0, p0, Looy;->b:Ljava/lang/Object;

    .line 524
    .line 525
    check-cast p0, Lvsi;

    .line 526
    .line 527
    check-cast p1, Labfv;

    .line 528
    .line 529
    invoke-virtual {p0, p1}, Lvsi;->g(Labfv;)V

    .line 530
    .line 531
    .line 532
    return-void

    .line 533
    :pswitch_6
    new-instance p1, Ladnf;

    .line 534
    .line 535
    invoke-direct {p1}, Ladnf;-><init>()V

    .line 536
    .line 537
    .line 538
    iget-object v0, p0, Looy;->b:Ljava/lang/Object;

    .line 539
    .line 540
    check-cast v0, Lvsi;

    .line 541
    .line 542
    iget-object v1, v0, Lvsi;->d:Landroid/content/Context;

    .line 543
    .line 544
    iget-object v2, v0, Lvsi;->k:Ljava/lang/String;

    .line 545
    .line 546
    iget-object v3, v0, Lvsi;->h:Labge;

    .line 547
    .line 548
    iget-object v4, v0, Lvsi;->f:Labfp;

    .line 549
    .line 550
    invoke-static {v4}, Lvrk;->l(Labfp;)Z

    .line 551
    .line 552
    .line 553
    move-result v4

    .line 554
    invoke-virtual {v0, v1, v2, v3, v4}, Lvsi;->j(Landroid/content/Context;Ljava/lang/String;Labge;Z)V

    .line 555
    .line 556
    .line 557
    iget-object v1, v0, Lvsi;->b:Lvsh;

    .line 558
    .line 559
    invoke-interface {v1}, Lvsh;->dismissAllowingStateLoss()V

    .line 560
    .line 561
    .line 562
    iget-object v0, v0, Lvsi;->d:Landroid/content/Context;

    .line 563
    .line 564
    iget-object p0, p0, Looy;->a:Ljava/lang/Object;

    .line 565
    .line 566
    check-cast p0, Ljava/lang/String;

    .line 567
    .line 568
    invoke-static {p1, v0, p0}, Lswj;->m(Ladnf;Landroid/content/Context;Ljava/lang/String;)V

    .line 569
    .line 570
    .line 571
    return-void

    .line 572
    :pswitch_7
    iget-object p1, p0, Looy;->a:Ljava/lang/Object;

    .line 573
    .line 574
    check-cast p1, Lvjn;

    .line 575
    .line 576
    iget-object p1, p1, Lvjn;->d:Lcom/google/android/libraries/social/licenses/LicenseMenuActivity;

    .line 577
    .line 578
    if-eqz p1, :cond_19

    .line 579
    .line 580
    iget-object p0, p0, Looy;->b:Ljava/lang/Object;

    .line 581
    .line 582
    const-class v0, Lcom/google/android/libraries/social/licenses/LicenseActivity;

    .line 583
    .line 584
    new-instance v1, Landroid/content/Intent;

    .line 585
    .line 586
    invoke-direct {v1, p1, v0}, Landroid/content/Intent;-><init>(Landroid/content/Context;Ljava/lang/Class;)V

    .line 587
    .line 588
    .line 589
    const-string v0, "license"

    .line 590
    .line 591
    invoke-virtual {v1, v0, p0}, Landroid/content/Intent;->putExtra(Ljava/lang/String;Landroid/os/Parcelable;)Landroid/content/Intent;

    .line 592
    .line 593
    .line 594
    invoke-virtual {p1, v1}, Lcom/google/android/libraries/social/licenses/LicenseMenuActivity;->startActivity(Landroid/content/Intent;)V

    .line 595
    .line 596
    .line 597
    return-void

    .line 598
    :pswitch_8
    iget-object p1, p0, Looy;->a:Ljava/lang/Object;

    .line 599
    .line 600
    iget-object p0, p0, Looy;->b:Ljava/lang/Object;

    .line 601
    .line 602
    check-cast p0, Lrnr;

    .line 603
    .line 604
    iget-object p0, p0, Lrnr;->b:Lqxf;

    .line 605
    .line 606
    check-cast p1, Landroid/view/View;

    .line 607
    .line 608
    const/4 v0, 0x0

    .line 609
    invoke-interface {p0, p1, v0, v4}, Lqxf;->i(Landroid/view/View;Landroid/animation/Animator;Z)V

    .line 610
    .line 611
    .line 612
    return-void

    .line 613
    :pswitch_9
    iget-object p1, p0, Looy;->b:Ljava/lang/Object;

    .line 614
    .line 615
    move-object v0, p1

    .line 616
    check-cast v0, Lku;

    .line 617
    .line 618
    invoke-virtual {v0}, Lku;->b()I

    .line 619
    .line 620
    .line 621
    move-result v0

    .line 622
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 623
    .line 624
    .line 625
    move-result-object v0

    .line 626
    check-cast p1, Lrez;

    .line 627
    .line 628
    iget-object p1, p1, Lrez;->s:Ljava/util/function/BiConsumer;

    .line 629
    .line 630
    iget-object p0, p0, Looy;->a:Ljava/lang/Object;

    .line 631
    .line 632
    invoke-static {p1, p0, v0}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/BiConsumer;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 633
    .line 634
    .line 635
    return-void

    .line 636
    :pswitch_a
    iget-object p1, p0, Looy;->a:Ljava/lang/Object;

    .line 637
    .line 638
    move-object v0, p1

    .line 639
    check-cast v0, Landroidx/preference/Preference;

    .line 640
    .line 641
    iget-object v1, v0, Landroidx/preference/Preference;->u:Landroid/os/Bundle;

    .line 642
    .line 643
    iget-object p0, p0, Looy;->b:Ljava/lang/Object;

    .line 644
    .line 645
    if-eqz v1, :cond_f

    .line 646
    .line 647
    const-string v2, "POLICY_TRANSPARENCY"

    .line 648
    .line 649
    invoke-virtual {v1, v2}, Landroid/os/Bundle;->getBoolean(Ljava/lang/String;)Z

    .line 650
    .line 651
    .line 652
    move-result v1

    .line 653
    if-eqz v1, :cond_f

    .line 654
    .line 655
    check-cast p1, Lcom/android/settingslib/widget/TwoTargetSwitchPreference;

    .line 656
    .line 657
    invoke-virtual {p1}, Lcom/android/settingslib/widget/TwoTargetSwitchPreference;->ak()Z

    .line 658
    .line 659
    .line 660
    move-result p1

    .line 661
    check-cast p0, Landroid/widget/CompoundButton;

    .line 662
    .line 663
    invoke-virtual {p0, p1}, Landroid/widget/CompoundButton;->setChecked(Z)V

    .line 664
    .line 665
    .line 666
    iget-object p0, v0, Landroidx/preference/Preference;->o:Lcgj;

    .line 667
    .line 668
    if-eqz p0, :cond_19

    .line 669
    .line 670
    invoke-interface {p0, v0}, Lcgj;->b(Landroidx/preference/Preference;)Z

    .line 671
    .line 672
    .line 673
    return-void

    .line 674
    :cond_f
    check-cast p0, Landroid/widget/CompoundButton;

    .line 675
    .line 676
    invoke-virtual {p0}, Landroid/widget/CompoundButton;->isEnabled()Z

    .line 677
    .line 678
    .line 679
    move-result p0

    .line 680
    if-eqz p0, :cond_19

    .line 681
    .line 682
    check-cast p1, Lcom/android/settingslib/widget/TwoTargetSwitchPreference;

    .line 683
    .line 684
    invoke-virtual {p1}, Lcom/android/settingslib/widget/TwoTargetSwitchPreference;->ak()Z

    .line 685
    .line 686
    .line 687
    move-result p0

    .line 688
    xor-int/2addr p0, v5

    .line 689
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 690
    .line 691
    .line 692
    move-result-object v1

    .line 693
    invoke-virtual {v0, v1}, Landroidx/preference/Preference;->Z(Ljava/lang/Object;)Z

    .line 694
    .line 695
    .line 696
    move-result v1

    .line 697
    if-eqz v1, :cond_19

    .line 698
    .line 699
    invoke-virtual {p1, p0}, Lcom/android/settingslib/widget/TwoTargetSwitchPreference;->o(Z)V

    .line 700
    .line 701
    .line 702
    invoke-virtual {v0, p0}, Landroidx/preference/Preference;->ad(Z)Z

    .line 703
    .line 704
    .line 705
    return-void

    .line 706
    :pswitch_b
    invoke-static {v5}, Lqvf;->a(Z)V

    .line 707
    .line 708
    .line 709
    new-instance p1, Lrfu;

    .line 710
    .line 711
    const/16 v0, 0x1c

    .line 712
    .line 713
    invoke-direct {p1, v0}, Lrfu;-><init>(I)V

    .line 714
    .line 715
    .line 716
    const v0, 0x7f140a71

    .line 717
    .line 718
    .line 719
    filled-new-array {v0, v2}, [I

    .line 720
    .line 721
    .line 722
    move-result-object v0

    .line 723
    iget-object v1, p0, Looy;->b:Ljava/lang/Object;

    .line 724
    .line 725
    check-cast v1, Landroid/content/Context;

    .line 726
    .line 727
    invoke-virtual {p1, v1, v0}, Lrfu;->a(Landroid/content/Context;[I)V

    .line 728
    .line 729
    .line 730
    invoke-static {v1, p1}, Lppj;->f(Landroid/content/Context;Lrfu;)Z

    .line 731
    .line 732
    .line 733
    iget-object p0, p0, Looy;->a:Ljava/lang/Object;

    .line 734
    .line 735
    sget-object p1, Lqvs;->c:Lqvs;

    .line 736
    .line 737
    new-array v0, v4, [Ljava/lang/Object;

    .line 738
    .line 739
    invoke-interface {p0, p1, v0}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 740
    .line 741
    .line 742
    return-void

    .line 743
    :pswitch_c
    invoke-static {v5}, Lqvf;->a(Z)V

    .line 744
    .line 745
    .line 746
    iget-object p1, p0, Looy;->b:Ljava/lang/Object;

    .line 747
    .line 748
    check-cast p1, Landroid/content/Context;

    .line 749
    .line 750
    invoke-static {p1}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 751
    .line 752
    .line 753
    move-result-object p1

    .line 754
    invoke-virtual {p1, v2, v5}, Lcgm;->q(IZ)V

    .line 755
    .line 756
    .line 757
    iget-object p0, p0, Looy;->a:Ljava/lang/Object;

    .line 758
    .line 759
    sget-object p1, Lqvs;->b:Lqvs;

    .line 760
    .line 761
    new-array v0, v4, [Ljava/lang/Object;

    .line 762
    .line 763
    invoke-interface {p0, p1, v0}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 764
    .line 765
    .line 766
    return-void

    .line 767
    :pswitch_d
    new-instance p1, Lcom/google/android/libraries/inputmethod/personaldictionary/preference/AndroidDictionaryWordEditFragment;

    .line 768
    .line 769
    invoke-direct {p1}, Lcom/google/android/libraries/inputmethod/personaldictionary/preference/AndroidDictionaryWordEditFragment;-><init>()V

    .line 770
    .line 771
    .line 772
    iget-object v0, p0, Looy;->a:Ljava/lang/Object;

    .line 773
    .line 774
    check-cast v0, Lqug;

    .line 775
    .line 776
    iget-object v0, v0, Lqug;->e:Lcom/google/android/libraries/inputmethod/personaldictionary/preference/PersonalDictionaryWordsFragment;

    .line 777
    .line 778
    iget-object p0, p0, Looy;->b:Ljava/lang/Object;

    .line 779
    .line 780
    check-cast p0, Lqtn;

    .line 781
    .line 782
    invoke-virtual {v0, p1, p0}, Lcom/google/android/libraries/inputmethod/personaldictionary/preference/PersonalDictionaryWordsFragment;->m(Lac;Lqtn;)V

    .line 783
    .line 784
    .line 785
    return-void

    .line 786
    :pswitch_e
    new-instance p1, Lcom/google/android/libraries/inputmethod/personaldictionary/preference/GboardPersonalDictionaryWordEditFragment;

    .line 787
    .line 788
    invoke-direct {p1}, Lcom/google/android/libraries/inputmethod/personaldictionary/preference/GboardPersonalDictionaryWordEditFragment;-><init>()V

    .line 789
    .line 790
    .line 791
    iget-object v0, p0, Looy;->a:Ljava/lang/Object;

    .line 792
    .line 793
    check-cast v0, Lqug;

    .line 794
    .line 795
    iget-object v0, v0, Lqug;->e:Lcom/google/android/libraries/inputmethod/personaldictionary/preference/PersonalDictionaryWordsFragment;

    .line 796
    .line 797
    iget-object p0, p0, Looy;->b:Ljava/lang/Object;

    .line 798
    .line 799
    check-cast p0, Lqtn;

    .line 800
    .line 801
    invoke-virtual {v0, p1, p0}, Lcom/google/android/libraries/inputmethod/personaldictionary/preference/PersonalDictionaryWordsFragment;->m(Lac;Lqtn;)V

    .line 802
    .line 803
    .line 804
    return-void

    .line 805
    :pswitch_f
    iget-object p1, p0, Looy;->b:Ljava/lang/Object;

    .line 806
    .line 807
    check-cast p1, Landroid/content/Context;

    .line 808
    .line 809
    invoke-static {p1}, Lpiq;->F(Landroid/content/Context;)Lpiq;

    .line 810
    .line 811
    .line 812
    move-result-object p1

    .line 813
    invoke-virtual {p1, v4}, Lpiq;->p(Z)Z

    .line 814
    .line 815
    .line 816
    move-result p1

    .line 817
    iget-object p0, p0, Looy;->a:Ljava/lang/Object;

    .line 818
    .line 819
    if-eqz p1, :cond_10

    .line 820
    .line 821
    check-cast p0, Lprf;

    .line 822
    .line 823
    iget-object p0, p0, Lprf;->j:Lpsd;

    .line 824
    .line 825
    const/16 p1, -0x27d5

    .line 826
    .line 827
    const-string v0, "floating_globe"

    .line 828
    .line 829
    invoke-static {p1, v0}, Lojj;->e(ILjava/lang/Object;)Lojj;

    .line 830
    .line 831
    .line 832
    move-result-object p1

    .line 833
    invoke-virtual {p0, p1}, Lpsd;->M(Lojj;)V

    .line 834
    .line 835
    .line 836
    return-void

    .line 837
    :cond_10
    check-cast p0, Lprf;

    .line 838
    .line 839
    iget-object p0, p0, Lprf;->j:Lpsd;

    .line 840
    .line 841
    invoke-static {p0}, Lprf;->f(Lpsd;)V

    .line 842
    .line 843
    .line 844
    return-void

    .line 845
    :pswitch_10
    iget-object p1, p0, Looy;->a:Ljava/lang/Object;

    .line 846
    .line 847
    check-cast p1, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorKeyboard;

    .line 848
    .line 849
    iget-object v0, p1, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorKeyboard;->p:Lpfg;

    .line 850
    .line 851
    if-eqz v0, :cond_11

    .line 852
    .line 853
    const v1, 0x1020022

    .line 854
    .line 855
    .line 856
    invoke-interface {v0, v1}, Lpfg;->x(I)V

    .line 857
    .line 858
    .line 859
    :cond_11
    iget-object p0, p0, Looy;->b:Ljava/lang/Object;

    .line 860
    .line 861
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorKeyboard;->P()V

    .line 862
    .line 863
    .line 864
    check-cast p0, Looz;

    .line 865
    .line 866
    invoke-virtual {p0}, Looz;->a()V

    .line 867
    .line 868
    .line 869
    return-void

    .line 870
    :pswitch_11
    iget-object p1, p0, Looy;->a:Ljava/lang/Object;

    .line 871
    .line 872
    check-cast p1, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorKeyboard;

    .line 873
    .line 874
    iget-object v0, p1, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorKeyboard;->p:Lpfg;

    .line 875
    .line 876
    if-eqz v0, :cond_12

    .line 877
    .line 878
    const v1, 0x1020020

    .line 879
    .line 880
    .line 881
    invoke-interface {v0, v1}, Lpfg;->x(I)V

    .line 882
    .line 883
    .line 884
    :cond_12
    iget-object p0, p0, Looy;->b:Ljava/lang/Object;

    .line 885
    .line 886
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorKeyboard;->P()V

    .line 887
    .line 888
    .line 889
    check-cast p0, Looz;

    .line 890
    .line 891
    invoke-virtual {p0}, Looz;->a()V

    .line 892
    .line 893
    .line 894
    return-void

    .line 895
    :pswitch_12
    iget-object p1, p0, Looy;->b:Ljava/lang/Object;

    .line 896
    .line 897
    const-string v0, "flag"

    .line 898
    .line 899
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 900
    .line 901
    .line 902
    new-instance v0, Lonh;

    .line 903
    .line 904
    invoke-direct {v0}, Lonh;-><init>()V

    .line 905
    .line 906
    .line 907
    new-instance v1, Landroid/os/Bundle;

    .line 908
    .line 909
    invoke-direct {v1}, Landroid/os/Bundle;-><init>()V

    .line 910
    .line 911
    .line 912
    const-string v2, "flagName"

    .line 913
    .line 914
    invoke-interface {p1}, Lomh;->h()Ljava/lang/String;

    .line 915
    .line 916
    .line 917
    move-result-object v3

    .line 918
    invoke-virtual {v1, v2, v3}, Landroid/os/Bundle;->putString(Ljava/lang/String;Ljava/lang/String;)V

    .line 919
    .line 920
    .line 921
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 922
    .line 923
    .line 924
    move-result-object v2

    .line 925
    if-eqz v2, :cond_17

    .line 926
    .line 927
    instance-of v3, v2, Ljava/lang/Boolean;

    .line 928
    .line 929
    if-eqz v3, :cond_13

    .line 930
    .line 931
    const-string v2, "boolean"

    .line 932
    .line 933
    goto :goto_4

    .line 934
    :cond_13
    instance-of v3, v2, Ljava/lang/Long;

    .line 935
    .line 936
    if-eqz v3, :cond_14

    .line 937
    .line 938
    const-string v2, "long"

    .line 939
    .line 940
    goto :goto_4

    .line 941
    :cond_14
    instance-of v3, v2, Ljava/lang/Double;

    .line 942
    .line 943
    if-eqz v3, :cond_15

    .line 944
    .line 945
    const-string v2, "double"

    .line 946
    .line 947
    goto :goto_4

    .line 948
    :cond_15
    instance-of v3, v2, Ljava/lang/String;

    .line 949
    .line 950
    if-eqz v3, :cond_16

    .line 951
    .line 952
    const-string v2, "string"

    .line 953
    .line 954
    goto :goto_4

    .line 955
    :cond_16
    instance-of v2, v2, [B

    .line 956
    .line 957
    if-eqz v2, :cond_17

    .line 958
    .line 959
    const-string v2, "bytes"

    .line 960
    .line 961
    goto :goto_4

    .line 962
    :cond_17
    const-string v2, ""

    .line 963
    .line 964
    :goto_4
    iget-object p0, p0, Looy;->a:Ljava/lang/Object;

    .line 965
    .line 966
    const-string v3, "flagValueType"

    .line 967
    .line 968
    invoke-virtual {v1, v3, v2}, Landroid/os/Bundle;->putString(Ljava/lang/String;Ljava/lang/String;)V

    .line 969
    .line 970
    .line 971
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 972
    .line 973
    .line 974
    move-result-object p1

    .line 975
    const-string v2, "getValue(...)"

    .line 976
    .line 977
    invoke-static {p1, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 978
    .line 979
    .line 980
    invoke-static {p1}, Lkwf;->w(Ljava/lang/Object;)Ljava/lang/String;

    .line 981
    .line 982
    .line 983
    move-result-object p1

    .line 984
    const-string v2, "flagValue"

    .line 985
    .line 986
    invoke-virtual {v1, v2, p1}, Landroid/os/Bundle;->putString(Ljava/lang/String;Ljava/lang/String;)V

    .line 987
    .line 988
    .line 989
    invoke-virtual {v0, v1}, Lac;->ag(Landroid/os/Bundle;)V

    .line 990
    .line 991
    .line 992
    check-cast p0, Lonm;

    .line 993
    .line 994
    iget-object p0, p0, Lonm;->a:Lcom/google/android/libraries/inputmethod/flag/preference/FlagEditorFragment;

    .line 995
    .line 996
    invoke-virtual {p0}, Lac;->F()Laz;

    .line 997
    .line 998
    .line 999
    move-result-object p0

    .line 1000
    const-string p1, "editFlagDialog"

    .line 1001
    .line 1002
    invoke-virtual {v0, p0, p1}, Lq;->o(Laz;Ljava/lang/String;)V

    .line 1003
    .line 1004
    .line 1005
    goto :goto_5

    .line 1006
    :pswitch_13
    iget-object p1, p0, Looy;->a:Ljava/lang/Object;

    .line 1007
    .line 1008
    check-cast p1, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorKeyboard;

    .line 1009
    .line 1010
    iget-object v0, p1, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorKeyboard;->p:Lpfg;

    .line 1011
    .line 1012
    if-eqz v0, :cond_18

    .line 1013
    .line 1014
    const v1, 0x1020021

    .line 1015
    .line 1016
    .line 1017
    invoke-interface {v0, v1}, Lpfg;->x(I)V

    .line 1018
    .line 1019
    .line 1020
    :cond_18
    iget-object p0, p0, Looy;->b:Ljava/lang/Object;

    .line 1021
    .line 1022
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorKeyboard;->P()V

    .line 1023
    .line 1024
    .line 1025
    check-cast p0, Looz;

    .line 1026
    .line 1027
    invoke-virtual {p0}, Looz;->a()V

    .line 1028
    .line 1029
    .line 1030
    :cond_19
    :goto_5
    return-void

    .line 1031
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
