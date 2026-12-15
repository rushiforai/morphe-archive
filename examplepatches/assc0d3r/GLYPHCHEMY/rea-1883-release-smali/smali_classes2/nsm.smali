.class public final Lnsm;
.super Lcqb;
.source "PG"


# instance fields
.field public b:I

.field private final c:Landroid/content/Context;

.field private final d:Landroid/util/SparseArray;

.field private final e:Lnrt;


# direct methods
.method public constructor <init>(Landroid/content/Context;Lnrt;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Lcqb;-><init>()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    iput v0, p0, Lnsm;->b:I

    .line 6
    .line 7
    new-instance v0, Landroid/util/SparseArray;

    .line 8
    .line 9
    const/4 v1, 0x2

    .line 10
    invoke-direct {v0, v1}, Landroid/util/SparseArray;-><init>(I)V

    .line 11
    .line 12
    .line 13
    iput-object v0, p0, Lnsm;->d:Landroid/util/SparseArray;

    .line 14
    .line 15
    iput-object p1, p0, Lnsm;->c:Landroid/content/Context;

    .line 16
    .line 17
    iput-object p2, p0, Lnsm;->e:Lnrt;

    .line 18
    .line 19
    return-void
.end method

.method private final m()Lbmw;
    .locals 3

    .line 1
    iget-object p0, p0, Lnsm;->d:Landroid/util/SparseArray;

    .line 2
    .line 3
    const v0, 0x7f0e00c5

    .line 4
    .line 5
    .line 6
    invoke-virtual {p0, v0}, Landroid/util/SparseArray;->get(I)Ljava/lang/Object;

    .line 7
    .line 8
    .line 9
    move-result-object v1

    .line 10
    check-cast v1, Lbmw;

    .line 11
    .line 12
    if-nez v1, :cond_0

    .line 13
    .line 14
    new-instance v1, Lbmw;

    .line 15
    .line 16
    const/4 v2, 0x5

    .line 17
    invoke-direct {v1, v2}, Lbmw;-><init>(I)V

    .line 18
    .line 19
    .line 20
    invoke-virtual {p0, v0, v1}, Landroid/util/SparseArray;->put(ILjava/lang/Object;)V

    .line 21
    .line 22
    .line 23
    :cond_0
    return-object v1
.end method


# virtual methods
.method public final a(I)I
    .locals 2

    .line 1
    iget v0, p0, Lnsm;->b:I

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    if-ne v0, v1, :cond_0

    .line 5
    .line 6
    invoke-virtual {p0}, Lnsm;->i()I

    .line 7
    .line 8
    .line 9
    move-result p0

    .line 10
    sub-int/2addr p0, p1

    .line 11
    add-int/lit8 p1, p0, -0x1

    .line 12
    .line 13
    :cond_0
    return p1
.end method

.method public final b(Landroid/view/ViewGroup;I)Ljava/lang/Object;
    .locals 17

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    move/from16 v2, p2

    .line 6
    .line 7
    invoke-virtual {v0, v2}, Lnsm;->a(I)I

    .line 8
    .line 9
    .line 10
    invoke-direct {v0}, Lnsm;->m()Lbmw;

    .line 11
    .line 12
    .line 13
    move-result-object v3

    .line 14
    invoke-virtual {v3}, Lbmw;->a()Ljava/lang/Object;

    .line 15
    .line 16
    .line 17
    move-result-object v3

    .line 18
    check-cast v3, Landroid/view/View;

    .line 19
    .line 20
    const/4 v4, 0x0

    .line 21
    if-nez v3, :cond_0

    .line 22
    .line 23
    iget-object v3, v0, Lnsm;->c:Landroid/content/Context;

    .line 24
    .line 25
    invoke-static {v3}, Landroid/view/LayoutInflater;->from(Landroid/content/Context;)Landroid/view/LayoutInflater;

    .line 26
    .line 27
    .line 28
    move-result-object v3

    .line 29
    const v5, 0x7f0e00c5

    .line 30
    .line 31
    .line 32
    invoke-virtual {v3, v5, v1, v4}, Landroid/view/LayoutInflater;->inflate(ILandroid/view/ViewGroup;Z)Landroid/view/View;

    .line 33
    .line 34
    .line 35
    move-result-object v3

    .line 36
    :cond_0
    invoke-virtual {v1, v3}, Landroid/view/ViewGroup;->addView(Landroid/view/View;)V

    .line 37
    .line 38
    .line 39
    iget-object v1, v0, Lnsm;->e:Lnrt;

    .line 40
    .line 41
    invoke-virtual {v0, v2}, Lnsm;->a(I)I

    .line 42
    .line 43
    .line 44
    move-result v5

    .line 45
    iget v6, v1, Lnrt;->o:I

    .line 46
    .line 47
    const/4 v7, 0x1

    .line 48
    if-ne v6, v7, :cond_1

    .line 49
    .line 50
    sget-object v1, Lnrt;->a:Lxhg;

    .line 51
    .line 52
    invoke-virtual {v1}, Lxgw;->d()Lxhu;

    .line 53
    .line 54
    .line 55
    move-result-object v1

    .line 56
    check-cast v1, Lxhd;

    .line 57
    .line 58
    const/16 v4, 0xb7

    .line 59
    .line 60
    const-string v5, "EmojiKitchenBrowseViewPagerController.java"

    .line 61
    .line 62
    const-string v6, "com/google/android/libraries/inputmethod/contentsuggestion/browse/EmojiKitchenBrowseViewPagerController"

    .line 63
    .line 64
    const-string v7, "fillPage"

    .line 65
    .line 66
    invoke-interface {v1, v6, v7, v4, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 67
    .line 68
    .line 69
    move-result-object v1

    .line 70
    check-cast v1, Lxhd;

    .line 71
    .line 72
    const-string v4, "Fill page when state is not ready"

    .line 73
    .line 74
    invoke-interface {v1, v4}, Lxhd;->t(Ljava/lang/String;)V

    .line 75
    .line 76
    .line 77
    goto/16 :goto_5

    .line 78
    .line 79
    :cond_1
    invoke-static {v3}, Lnrt;->a(Landroid/view/View;)Landroidx/swiperefreshlayout/widget/SwipeRefreshLayout;

    .line 80
    .line 81
    .line 82
    move-result-object v6

    .line 83
    invoke-virtual {v6, v4}, Landroidx/swiperefreshlayout/widget/SwipeRefreshLayout;->setEnabled(Z)V

    .line 84
    .line 85
    .line 86
    const/4 v8, 0x0

    .line 87
    iput-object v8, v6, Landroidx/swiperefreshlayout/widget/SwipeRefreshLayout;->j:Lvqp;

    .line 88
    .line 89
    invoke-static {v3}, Lnrt;->c(Landroid/view/View;)Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    .line 90
    .line 91
    .line 92
    move-result-object v9

    .line 93
    iget-object v10, v1, Lnrt;->b:Landroid/content/Context;

    .line 94
    .line 95
    new-instance v11, Lwza;

    .line 96
    .line 97
    const/4 v12, 0x4

    .line 98
    invoke-direct {v11, v12}, Lwza;-><init>(I)V

    .line 99
    .line 100
    .line 101
    new-instance v12, Lpqu;

    .line 102
    .line 103
    invoke-direct {v12}, Lpqu;-><init>()V

    .line 104
    .line 105
    .line 106
    new-instance v13, Lkka;

    .line 107
    .line 108
    const/16 v14, 0xe

    .line 109
    .line 110
    invoke-direct {v13, v14}, Lkka;-><init>(I)V

    .line 111
    .line 112
    .line 113
    iput-object v13, v12, Lpqu;->b:Ljava/lang/Object;

    .line 114
    .line 115
    new-instance v13, Lkka;

    .line 116
    .line 117
    const/16 v14, 0xf

    .line 118
    .line 119
    invoke-direct {v13, v14}, Lkka;-><init>(I)V

    .line 120
    .line 121
    .line 122
    invoke-virtual {v12, v13}, Lpqu;->g(Lwqz;)V

    .line 123
    .line 124
    .line 125
    sget-object v13, Lnxb;->a:Lnxb;

    .line 126
    .line 127
    new-instance v14, Ljsf;

    .line 128
    .line 129
    const/4 v15, 0x7

    .line 130
    invoke-direct {v14, v1, v5, v15}, Ljsf;-><init>(Ljava/lang/Object;II)V

    .line 131
    .line 132
    .line 133
    const v15, 0x7f0e00c7

    .line 134
    .line 135
    .line 136
    invoke-virtual {v12, v13, v15, v14}, Lpqu;->e(Ljava/lang/Enum;ILwqz;)V

    .line 137
    .line 138
    .line 139
    iget-boolean v13, v1, Lnrt;->f:Z

    .line 140
    .line 141
    sget-object v14, Lnxb;->c:Lnxb;

    .line 142
    .line 143
    if-eqz v13, :cond_2

    .line 144
    .line 145
    new-instance v4, Ljsf;

    .line 146
    .line 147
    const/16 v15, 0x8

    .line 148
    .line 149
    invoke-direct {v4, v1, v5, v15}, Ljsf;-><init>(Ljava/lang/Object;II)V

    .line 150
    .line 151
    .line 152
    goto :goto_0

    .line 153
    :cond_2
    new-instance v4, Ljsf;

    .line 154
    .line 155
    const/16 v15, 0x9

    .line 156
    .line 157
    invoke-direct {v4, v1, v5, v15}, Ljsf;-><init>(Ljava/lang/Object;II)V

    .line 158
    .line 159
    .line 160
    :goto_0
    if-eq v7, v13, :cond_3

    .line 161
    .line 162
    const v15, 0x7f0e00c7

    .line 163
    .line 164
    .line 165
    goto :goto_1

    .line 166
    :cond_3
    const v15, 0x7f0e00c9

    .line 167
    .line 168
    .line 169
    :goto_1
    invoke-virtual {v12, v14, v15, v4}, Lpqu;->e(Ljava/lang/Enum;ILwqz;)V

    .line 170
    .line 171
    .line 172
    sget-object v4, Lnxb;->d:Lnxb;

    .line 173
    .line 174
    new-instance v13, Lkka;

    .line 175
    .line 176
    const/16 v14, 0x10

    .line 177
    .line 178
    invoke-direct {v13, v14}, Lkka;-><init>(I)V

    .line 179
    .line 180
    .line 181
    const v15, 0x7f0e00bd

    .line 182
    .line 183
    .line 184
    invoke-virtual {v12, v4, v15, v13}, Lpqu;->e(Ljava/lang/Enum;ILwqz;)V

    .line 185
    .line 186
    .line 187
    invoke-virtual {v12}, Lpqu;->b()Lrfc;

    .line 188
    .line 189
    .line 190
    move-result-object v4

    .line 191
    const-class v12, Lnxc;

    .line 192
    .line 193
    invoke-virtual {v11, v12, v4}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 194
    .line 195
    .line 196
    new-instance v4, Lpqu;

    .line 197
    .line 198
    invoke-direct {v4}, Lpqu;-><init>()V

    .line 199
    .line 200
    .line 201
    new-instance v12, Lkka;

    .line 202
    .line 203
    const/16 v13, 0x11

    .line 204
    .line 205
    invoke-direct {v12, v13}, Lkka;-><init>(I)V

    .line 206
    .line 207
    .line 208
    const v15, 0x7f0e00c3

    .line 209
    .line 210
    .line 211
    invoke-virtual {v4, v15, v12}, Lpqu;->f(ILwqz;)V

    .line 212
    .line 213
    .line 214
    const/4 v12, -0x1

    .line 215
    invoke-virtual {v4, v12}, Lpqu;->d(I)V

    .line 216
    .line 217
    .line 218
    invoke-virtual {v4}, Lpqu;->b()Lrfc;

    .line 219
    .line 220
    .line 221
    move-result-object v4

    .line 222
    const-class v15, Lnsd;

    .line 223
    .line 224
    invoke-virtual {v11, v15, v4}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 225
    .line 226
    .line 227
    new-instance v4, Lpqu;

    .line 228
    .line 229
    invoke-direct {v4}, Lpqu;-><init>()V

    .line 230
    .line 231
    .line 232
    new-instance v15, Lkka;

    .line 233
    .line 234
    invoke-direct {v15, v14}, Lkka;-><init>(I)V

    .line 235
    .line 236
    .line 237
    const v13, 0x7f0e00c4

    .line 238
    .line 239
    .line 240
    invoke-virtual {v4, v13, v15}, Lpqu;->f(ILwqz;)V

    .line 241
    .line 242
    .line 243
    invoke-virtual {v4, v12}, Lpqu;->d(I)V

    .line 244
    .line 245
    .line 246
    invoke-virtual {v4}, Lpqu;->b()Lrfc;

    .line 247
    .line 248
    .line 249
    move-result-object v4

    .line 250
    const-class v13, Lnrp;

    .line 251
    .line 252
    invoke-virtual {v11, v13, v4}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 253
    .line 254
    .line 255
    new-instance v4, Lpqu;

    .line 256
    .line 257
    invoke-direct {v4}, Lpqu;-><init>()V

    .line 258
    .line 259
    .line 260
    new-instance v13, Lkka;

    .line 261
    .line 262
    invoke-direct {v13, v14}, Lkka;-><init>(I)V

    .line 263
    .line 264
    .line 265
    const v14, 0x7f0e00d1

    .line 266
    .line 267
    .line 268
    invoke-virtual {v4, v14, v13}, Lpqu;->f(ILwqz;)V

    .line 269
    .line 270
    .line 271
    invoke-virtual {v4}, Lpqu;->b()Lrfc;

    .line 272
    .line 273
    .line 274
    move-result-object v4

    .line 275
    const-class v13, Lnrq;

    .line 276
    .line 277
    invoke-virtual {v11, v13, v4}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 278
    .line 279
    .line 280
    invoke-static {v11, v10, v8}, Lrfl;->b(Lwza;Landroid/content/Context;Lmg;)Lreh;

    .line 281
    .line 282
    .line 283
    move-result-object v4

    .line 284
    invoke-virtual {v9, v4}, Landroid/support/v7/widget/RecyclerView;->af(Ljx;)V

    .line 285
    .line 286
    .line 287
    invoke-static {v10}, Lnrp;->a(Landroid/content/Context;)I

    .line 288
    .line 289
    .line 290
    move-result v11

    .line 291
    new-instance v13, Landroid/support/v7/widget/GridLayoutManager;

    .line 292
    .line 293
    invoke-direct {v13, v11, v8}, Landroid/support/v7/widget/GridLayoutManager;-><init>(I[B)V

    .line 294
    .line 295
    .line 296
    invoke-virtual {v13}, Landroid/support/v7/widget/GridLayoutManager;->H()V

    .line 297
    .line 298
    .line 299
    iget-object v11, v13, Landroid/support/v7/widget/GridLayoutManager;->g:Ljc;

    .line 300
    .line 301
    iput-boolean v7, v11, Ljc;->c:Z

    .line 302
    .line 303
    invoke-virtual {v9, v13}, Landroid/support/v7/widget/RecyclerView;->ai(Lkd;)V

    .line 304
    .line 305
    .line 306
    new-instance v11, Lnxd;

    .line 307
    .line 308
    invoke-direct {v11, v4}, Lnes;-><init>(Lreh;)V

    .line 309
    .line 310
    .line 311
    iget-object v13, v1, Lnrt;->p:Lnyp;

    .line 312
    .line 313
    invoke-virtual {v13, v3, v11}, Lnyp;->e(Ljava/lang/Object;Lnes;)V

    .line 314
    .line 315
    .line 316
    iget v11, v1, Lnrt;->o:I

    .line 317
    .line 318
    add-int/lit8 v13, v11, -0x1

    .line 319
    .line 320
    if-eqz v11, :cond_d

    .line 321
    .line 322
    if-eq v13, v7, :cond_4

    .line 323
    .line 324
    move-object v6, v8

    .line 325
    goto/16 :goto_4

    .line 326
    .line 327
    :cond_4
    iget-object v11, v1, Lnrt;->l:Ljava/util/List;

    .line 328
    .line 329
    invoke-interface {v11, v5}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 330
    .line 331
    .line 332
    move-result-object v5

    .line 333
    check-cast v5, Lnsb;

    .line 334
    .line 335
    iget-object v11, v5, Lnsb;->b:Lnsa;

    .line 336
    .line 337
    sget-object v13, Lnsa;->b:Lnsa;

    .line 338
    .line 339
    if-ne v11, v13, :cond_5

    .line 340
    .line 341
    iget-object v14, v5, Lnsb;->d:Ljava/lang/String;

    .line 342
    .line 343
    iput-object v14, v1, Lnrt;->m:Ljava/lang/String;

    .line 344
    .line 345
    invoke-virtual {v1, v13}, Lnrt;->k(Lnsa;)Z

    .line 346
    .line 347
    .line 348
    move-result v13

    .line 349
    invoke-virtual {v6, v13}, Landroidx/swiperefreshlayout/widget/SwipeRefreshLayout;->setEnabled(Z)V

    .line 350
    .line 351
    .line 352
    new-instance v13, Lvqp;

    .line 353
    .line 354
    invoke-direct {v13, v1, v9, v6}, Lvqp;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 355
    .line 356
    .line 357
    iput-object v13, v6, Landroidx/swiperefreshlayout/widget/SwipeRefreshLayout;->j:Lvqp;

    .line 358
    .line 359
    const/16 v16, 0x0

    .line 360
    .line 361
    goto :goto_2

    .line 362
    :cond_5
    move/from16 v16, v7

    .line 363
    .line 364
    :goto_2
    invoke-virtual {v11}, Lnsa;->ordinal()I

    .line 365
    .line 366
    .line 367
    move-result v6

    .line 368
    const/4 v13, 0x2

    .line 369
    if-eq v6, v13, :cond_7

    .line 370
    .line 371
    const/4 v13, 0x3

    .line 372
    if-eq v6, v13, :cond_6

    .line 373
    .line 374
    sget-object v6, Lxqd;->b:Lxqd;

    .line 375
    .line 376
    goto :goto_3

    .line 377
    :cond_6
    sget-object v6, Lxqd;->e:Lxqd;

    .line 378
    .line 379
    goto :goto_3

    .line 380
    :cond_7
    sget-object v6, Lxqd;->c:Lxqd;

    .line 381
    .line 382
    :goto_3
    iget-object v13, v1, Lnrt;->k:Ljava/util/Map;

    .line 383
    .line 384
    invoke-interface {v13, v6}, Ljava/util/Map;->containsKey(Ljava/lang/Object;)Z

    .line 385
    .line 386
    .line 387
    move-result v14

    .line 388
    if-nez v14, :cond_8

    .line 389
    .line 390
    new-instance v14, Lnrs;

    .line 391
    .line 392
    invoke-direct {v14, v12, v12}, Lnrs;-><init>(II)V

    .line 393
    .line 394
    .line 395
    invoke-interface {v13, v6, v14}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 396
    .line 397
    .line 398
    :cond_8
    iget-object v12, v1, Lnrt;->j:Ljava/util/Map;

    .line 399
    .line 400
    invoke-interface {v12, v9}, Ljava/util/Map;->containsKey(Ljava/lang/Object;)Z

    .line 401
    .line 402
    .line 403
    move-result v13

    .line 404
    if-nez v13, :cond_9

    .line 405
    .line 406
    new-instance v13, Lnro;

    .line 407
    .line 408
    invoke-direct {v13, v1, v6}, Lnro;-><init>(Lnrt;Lxqd;)V

    .line 409
    .line 410
    .line 411
    invoke-virtual {v9, v13}, Landroid/support/v7/widget/RecyclerView;->aC(Ljz;)V

    .line 412
    .line 413
    .line 414
    invoke-interface {v12, v9, v13}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 415
    .line 416
    .line 417
    :cond_9
    new-instance v6, Lres;

    .line 418
    .line 419
    invoke-direct {v6}, Lres;-><init>()V

    .line 420
    .line 421
    .line 422
    iget-object v5, v5, Lnsb;->c:Ljava/util/function/Supplier;

    .line 423
    .line 424
    invoke-static {v5}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Supplier;)Ljava/lang/Object;

    .line 425
    .line 426
    .line 427
    move-result-object v5

    .line 428
    check-cast v5, Lycb;

    .line 429
    .line 430
    invoke-static {v5}, Lpjh;->A(Lycb;)Lorn;

    .line 431
    .line 432
    .line 433
    move-result-object v5

    .line 434
    new-instance v12, Lnrr;

    .line 435
    .line 436
    invoke-virtual {v1, v11}, Lnrt;->b(Lnsa;)Lnsd;

    .line 437
    .line 438
    .line 439
    move-result-object v13

    .line 440
    iget v14, v1, Lnrt;->g:I

    .line 441
    .line 442
    invoke-static {v10, v14}, Lnsd;->a(Landroid/content/Context;I)Lnsd;

    .line 443
    .line 444
    .line 445
    move-result-object v10

    .line 446
    new-instance v14, Lnle;

    .line 447
    .line 448
    const/16 v15, 0x11

    .line 449
    .line 450
    invoke-direct {v14, v1, v11, v15, v8}, Lnle;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 451
    .line 452
    .line 453
    xor-int/lit8 v7, v16, 0x1

    .line 454
    .line 455
    invoke-direct {v12, v13, v10, v14, v7}, Lnrr;-><init>(Lnsd;Lnsd;Ljava/lang/Runnable;Z)V

    .line 456
    .line 457
    .line 458
    invoke-virtual {v6, v9, v5, v12}, Lres;->d(Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;Lorn;Lrer;)V

    .line 459
    .line 460
    .line 461
    new-instance v5, Lhnm;

    .line 462
    .line 463
    const/4 v7, 0x5

    .line 464
    invoke-direct {v5, v1, v11, v7, v8}, Lhnm;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 465
    .line 466
    .line 467
    new-instance v8, Lnry;

    .line 468
    .line 469
    invoke-direct {v8, v4, v5}, Lnry;-><init>(Lreh;Lwsj;)V

    .line 470
    .line 471
    .line 472
    :goto_4
    if-eqz v8, :cond_a

    .line 473
    .line 474
    invoke-virtual {v4, v8}, Ljx;->gZ(La;)V

    .line 475
    .line 476
    .line 477
    iget-object v4, v1, Lnrt;->h:Ljava/util/Map;

    .line 478
    .line 479
    invoke-interface {v4, v3, v8}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 480
    .line 481
    .line 482
    :cond_a
    if-eqz v6, :cond_c

    .line 483
    .line 484
    iget-object v1, v1, Lnrt;->i:Ljava/util/Map;

    .line 485
    .line 486
    invoke-interface {v1, v3}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 487
    .line 488
    .line 489
    move-result-object v4

    .line 490
    check-cast v4, Lres;

    .line 491
    .line 492
    if-eqz v4, :cond_b

    .line 493
    .line 494
    invoke-virtual {v4}, Lres;->e()V

    .line 495
    .line 496
    .line 497
    :cond_b
    invoke-interface {v1, v3, v6}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 498
    .line 499
    .line 500
    :cond_c
    :goto_5
    invoke-virtual {v0, v2}, Lnsm;->a(I)I

    .line 501
    .line 502
    .line 503
    move-result v0

    .line 504
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 505
    .line 506
    .line 507
    move-result-object v0

    .line 508
    const v1, 0x7f0b026b

    .line 509
    .line 510
    .line 511
    invoke-virtual {v3, v1, v0}, Landroid/view/View;->setTag(ILjava/lang/Object;)V

    .line 512
    .line 513
    .line 514
    return-object v3

    .line 515
    :cond_d
    throw v8
.end method

.method public final c(Landroid/view/ViewGroup;ILjava/lang/Object;)V
    .locals 4

    .line 1
    check-cast p3, Landroid/view/View;

    .line 2
    .line 3
    invoke-virtual {p1, p3}, Landroid/view/ViewGroup;->removeView(Landroid/view/View;)V

    .line 4
    .line 5
    .line 6
    invoke-static {p3}, Lnrt;->a(Landroid/view/View;)Landroidx/swiperefreshlayout/widget/SwipeRefreshLayout;

    .line 7
    .line 8
    .line 9
    move-result-object p1

    .line 10
    const/4 v0, 0x0

    .line 11
    invoke-virtual {p1, v0}, Landroidx/swiperefreshlayout/widget/SwipeRefreshLayout;->setEnabled(Z)V

    .line 12
    .line 13
    .line 14
    const/4 v0, 0x0

    .line 15
    iput-object v0, p1, Landroidx/swiperefreshlayout/widget/SwipeRefreshLayout;->j:Lvqp;

    .line 16
    .line 17
    invoke-static {p3}, Lnrt;->c(Landroid/view/View;)Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    .line 18
    .line 19
    .line 20
    move-result-object p1

    .line 21
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;->a()Lreh;

    .line 22
    .line 23
    .line 24
    move-result-object v1

    .line 25
    iget-object v2, p0, Lnsm;->e:Lnrt;

    .line 26
    .line 27
    iget-object v3, v2, Lnrt;->h:Ljava/util/Map;

    .line 28
    .line 29
    invoke-interface {v3, p3}, Ljava/util/Map;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 30
    .line 31
    .line 32
    move-result-object v3

    .line 33
    check-cast v3, La;

    .line 34
    .line 35
    if-eqz v1, :cond_1

    .line 36
    .line 37
    if-eqz v3, :cond_0

    .line 38
    .line 39
    invoke-virtual {v1, v3}, Ljx;->ha(La;)V

    .line 40
    .line 41
    .line 42
    :cond_0
    invoke-virtual {v1}, Lreh;->J()V

    .line 43
    .line 44
    .line 45
    :cond_1
    iget-object v1, v2, Lnrt;->j:Ljava/util/Map;

    .line 46
    .line 47
    invoke-interface {v1, p1}, Ljava/util/Map;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 48
    .line 49
    .line 50
    move-result-object v1

    .line 51
    check-cast v1, Ljz;

    .line 52
    .line 53
    if-eqz v1, :cond_2

    .line 54
    .line 55
    invoke-virtual {p1, v1}, Landroid/support/v7/widget/RecyclerView;->aD(Ljz;)V

    .line 56
    .line 57
    .line 58
    :cond_2
    iget-object v1, v2, Lnrt;->i:Ljava/util/Map;

    .line 59
    .line 60
    invoke-interface {v1, p3}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 61
    .line 62
    .line 63
    move-result-object v1

    .line 64
    check-cast v1, Lres;

    .line 65
    .line 66
    if-eqz v1, :cond_3

    .line 67
    .line 68
    invoke-virtual {v1}, Lres;->e()V

    .line 69
    .line 70
    .line 71
    :cond_3
    invoke-virtual {p1, v0}, Landroid/support/v7/widget/RecyclerView;->af(Ljx;)V

    .line 72
    .line 73
    .line 74
    invoke-virtual {p1, v0}, Landroid/support/v7/widget/RecyclerView;->ai(Lkd;)V

    .line 75
    .line 76
    .line 77
    iget-object p1, v2, Lnrt;->p:Lnyp;

    .line 78
    .line 79
    invoke-virtual {p1, p3}, Lnyp;->c(Ljava/lang/Object;)V

    .line 80
    .line 81
    .line 82
    invoke-virtual {p0, p2}, Lnsm;->a(I)I

    .line 83
    .line 84
    .line 85
    invoke-direct {p0}, Lnsm;->m()Lbmw;

    .line 86
    .line 87
    .line 88
    move-result-object p0

    .line 89
    invoke-virtual {p0, p3}, Lbmw;->b(Ljava/lang/Object;)Z

    .line 90
    .line 91
    .line 92
    const p0, 0x7f0b026b

    .line 93
    .line 94
    .line 95
    invoke-virtual {p3, p0, v0}, Landroid/view/View;->setTag(ILjava/lang/Object;)V

    .line 96
    .line 97
    .line 98
    return-void
.end method

.method public final f(Landroid/view/View;Ljava/lang/Object;)Z
    .locals 0

    .line 1
    invoke-static {p1, p2}, La;->ag(Landroid/view/View;Ljava/lang/Object;)Z

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    return p0
.end method

.method public final i()I
    .locals 4

    .line 1
    iget-object p0, p0, Lnsm;->e:Lnrt;

    .line 2
    .line 3
    iget v0, p0, Lnrt;->o:I

    .line 4
    .line 5
    const/4 v1, 0x2

    .line 6
    if-ne v0, v1, :cond_0

    .line 7
    .line 8
    iget-object p0, p0, Lnrt;->l:Ljava/util/List;

    .line 9
    .line 10
    invoke-interface {p0}, Ljava/util/List;->size()I

    .line 11
    .line 12
    .line 13
    move-result p0

    .line 14
    goto :goto_0

    .line 15
    :cond_0
    sget-object p0, Lnrt;->a:Lxhg;

    .line 16
    .line 17
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    check-cast p0, Lxhd;

    .line 22
    .line 23
    const/16 v0, 0xa3

    .line 24
    .line 25
    const-string v1, "EmojiKitchenBrowseViewPagerController.java"

    .line 26
    .line 27
    const-string v2, "com/google/android/libraries/inputmethod/contentsuggestion/browse/EmojiKitchenBrowseViewPagerController"

    .line 28
    .line 29
    const-string v3, "pageCount"

    .line 30
    .line 31
    invoke-interface {p0, v2, v3, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 32
    .line 33
    .line 34
    move-result-object p0

    .line 35
    check-cast p0, Lxhd;

    .line 36
    .line 37
    const-string v0, "Not correct view pager state"

    .line 38
    .line 39
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 40
    .line 41
    .line 42
    const/4 p0, 0x0

    .line 43
    :goto_0
    return p0
.end method

.method public final j(Ljava/lang/Object;)I
    .locals 0

    .line 1
    const/4 p0, -0x2

    .line 2
    return p0
.end method
