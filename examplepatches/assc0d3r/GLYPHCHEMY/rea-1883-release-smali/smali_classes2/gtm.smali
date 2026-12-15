.class public final synthetic Lgtm;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lwqz;


# instance fields
.field public final synthetic a:Lgto;


# direct methods
.method public synthetic constructor <init>(Lgto;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lgtm;->a:Lgto;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final apply(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 20

    .line 1
    move-object/from16 v0, p1

    .line 2
    .line 3
    check-cast v0, Lgtk;

    .line 4
    .line 5
    const-string v1, "Expected in UI thread, but not."

    .line 6
    .line 7
    invoke-static {v1}, Lpjh;->aC(Ljava/lang/String;)V

    .line 8
    .line 9
    .line 10
    iget-object v1, v0, Lgtk;->a:Lozf;

    .line 11
    .line 12
    iget-object v2, v1, Lozf;->v:Lwze;

    .line 13
    .line 14
    invoke-virtual {v2}, Lwze;->isEmpty()Z

    .line 15
    .line 16
    .line 17
    move-result v3

    .line 18
    const-string v4, "performPrelimShareChecks"

    .line 19
    .line 20
    const-string v5, "com/google/android/apps/inputmethod/libs/expression/image/ImageShareWorker"

    .line 21
    .line 22
    const-string v6, "ImageShareWorker.java"

    .line 23
    .line 24
    if-eqz v3, :cond_0

    .line 25
    .line 26
    sget-object v3, Lgto;->a:Lxhg;

    .line 27
    .line 28
    invoke-virtual {v3}, Lxgw;->c()Lxhu;

    .line 29
    .line 30
    .line 31
    move-result-object v3

    .line 32
    check-cast v3, Lxhd;

    .line 33
    .line 34
    const/16 v7, 0xdf

    .line 35
    .line 36
    invoke-interface {v3, v5, v4, v7, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 37
    .line 38
    .line 39
    move-result-object v3

    .line 40
    check-cast v3, Lxhd;

    .line 41
    .line 42
    const-string v4, "All content is unshareable"

    .line 43
    .line 44
    invoke-interface {v3, v4}, Lxhd;->t(Ljava/lang/String;)V

    .line 45
    .line 46
    .line 47
    sget-object v3, Lxsj;->g:Lxsj;

    .line 48
    .line 49
    invoke-static {v3}, Lwrk;->i(Ljava/lang/Object;)Lwrk;

    .line 50
    .line 51
    .line 52
    move-result-object v3

    .line 53
    goto/16 :goto_0

    .line 54
    .line 55
    :cond_0
    invoke-static {}, Lpjv;->c()Z

    .line 56
    .line 57
    .line 58
    move-result v3

    .line 59
    if-nez v3, :cond_1

    .line 60
    .line 61
    sget-object v3, Lgto;->a:Lxhg;

    .line 62
    .line 63
    invoke-virtual {v3}, Lxgw;->c()Lxhu;

    .line 64
    .line 65
    .line 66
    move-result-object v3

    .line 67
    check-cast v3, Lxhd;

    .line 68
    .line 69
    const/16 v7, 0xe4

    .line 70
    .line 71
    invoke-interface {v3, v5, v4, v7, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 72
    .line 73
    .line 74
    move-result-object v3

    .line 75
    check-cast v3, Lxhd;

    .line 76
    .line 77
    const-string v4, "Service is null"

    .line 78
    .line 79
    invoke-interface {v3, v4}, Lxhd;->t(Ljava/lang/String;)V

    .line 80
    .line 81
    .line 82
    sget-object v3, Lxsj;->m:Lxsj;

    .line 83
    .line 84
    invoke-static {v3}, Lwrk;->i(Ljava/lang/Object;)Lwrk;

    .line 85
    .line 86
    .line 87
    move-result-object v3

    .line 88
    goto/16 :goto_0

    .line 89
    .line 90
    :cond_1
    invoke-static {}, Lpmj;->c()Landroid/view/inputmethod/EditorInfo;

    .line 91
    .line 92
    .line 93
    move-result-object v3

    .line 94
    invoke-static {v3}, Lodi;->i(Landroid/view/inputmethod/EditorInfo;)Ljava/lang/String;

    .line 95
    .line 96
    .line 97
    move-result-object v3

    .line 98
    iget-object v7, v0, Lgtk;->c:Landroid/view/inputmethod/EditorInfo;

    .line 99
    .line 100
    invoke-static {v7}, Lodi;->i(Landroid/view/inputmethod/EditorInfo;)Ljava/lang/String;

    .line 101
    .line 102
    .line 103
    move-result-object v7

    .line 104
    invoke-virtual {v3, v7}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 105
    .line 106
    .line 107
    move-result v3

    .line 108
    if-nez v3, :cond_2

    .line 109
    .line 110
    sget-object v3, Lgto;->a:Lxhg;

    .line 111
    .line 112
    invoke-virtual {v3}, Lxgw;->c()Lxhu;

    .line 113
    .line 114
    .line 115
    move-result-object v3

    .line 116
    check-cast v3, Lxhd;

    .line 117
    .line 118
    const/16 v7, 0xe9

    .line 119
    .line 120
    invoke-interface {v3, v5, v4, v7, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 121
    .line 122
    .line 123
    move-result-object v3

    .line 124
    check-cast v3, Lxhd;

    .line 125
    .line 126
    const-string v4, "Editor has changed since request"

    .line 127
    .line 128
    invoke-interface {v3, v4}, Lxhd;->t(Ljava/lang/String;)V

    .line 129
    .line 130
    .line 131
    sget-object v3, Lxsj;->n:Lxsj;

    .line 132
    .line 133
    invoke-static {v3}, Lwrk;->i(Ljava/lang/Object;)Lwrk;

    .line 134
    .line 135
    .line 136
    move-result-object v3

    .line 137
    goto :goto_0

    .line 138
    :cond_2
    iget-object v3, v0, Lgtk;->e:Lj$/util/Optional;

    .line 139
    .line 140
    invoke-virtual {v3}, Lj$/util/Optional;->isPresent()Z

    .line 141
    .line 142
    .line 143
    move-result v7

    .line 144
    if-eqz v7, :cond_3

    .line 145
    .line 146
    invoke-virtual {v3}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 147
    .line 148
    .line 149
    move-result-object v3

    .line 150
    invoke-interface {v3}, Lwsj;->get()Ljava/lang/Object;

    .line 151
    .line 152
    .line 153
    move-result-object v3

    .line 154
    check-cast v3, Ljava/lang/Boolean;

    .line 155
    .line 156
    invoke-virtual {v3}, Ljava/lang/Boolean;->booleanValue()Z

    .line 157
    .line 158
    .line 159
    move-result v3

    .line 160
    if-nez v3, :cond_3

    .line 161
    .line 162
    sget-object v3, Lgto;->a:Lxhg;

    .line 163
    .line 164
    invoke-virtual {v3}, Lxgw;->c()Lxhu;

    .line 165
    .line 166
    .line 167
    move-result-object v3

    .line 168
    check-cast v3, Lxhd;

    .line 169
    .line 170
    const/16 v7, 0xee

    .line 171
    .line 172
    invoke-interface {v3, v5, v4, v7, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 173
    .line 174
    .line 175
    move-result-object v3

    .line 176
    check-cast v3, Lxhd;

    .line 177
    .line 178
    const-string v4, "request#canStillShare() returned false"

    .line 179
    .line 180
    invoke-interface {v3, v4}, Lxhd;->t(Ljava/lang/String;)V

    .line 181
    .line 182
    .line 183
    sget-object v3, Lxsj;->h:Lxsj;

    .line 184
    .line 185
    invoke-static {v3}, Lwrk;->i(Ljava/lang/Object;)Lwrk;

    .line 186
    .line 187
    .line 188
    move-result-object v3

    .line 189
    goto :goto_0

    .line 190
    :cond_3
    iget-object v3, v1, Lozf;->q:Lxri;

    .line 191
    .line 192
    const-string v4, ","

    .line 193
    .line 194
    invoke-static {v4}, Lwsg;->d(Ljava/lang/String;)Lwsg;

    .line 195
    .line 196
    .line 197
    move-result-object v4

    .line 198
    sget-object v5, Lgto;->c:Lomh;

    .line 199
    .line 200
    invoke-interface {v5}, Lomh;->g()Ljava/lang/Object;

    .line 201
    .line 202
    .line 203
    move-result-object v5

    .line 204
    check-cast v5, Ljava/lang/CharSequence;

    .line 205
    .line 206
    invoke-virtual {v4, v5}, Lwsg;->l(Ljava/lang/CharSequence;)Ljava/util/List;

    .line 207
    .line 208
    .line 209
    move-result-object v4

    .line 210
    invoke-virtual {v3}, Lxri;->name()Ljava/lang/String;

    .line 211
    .line 212
    .line 213
    move-result-object v3

    .line 214
    invoke-interface {v4, v3}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 215
    .line 216
    .line 217
    move-result v3

    .line 218
    if-nez v3, :cond_4

    .line 219
    .line 220
    sget-object v3, Lwpr;->a:Lwpr;

    .line 221
    .line 222
    goto :goto_0

    .line 223
    :cond_4
    sget-object v3, Lxsj;->o:Lxsj;

    .line 224
    .line 225
    invoke-static {v3}, Lwrk;->i(Ljava/lang/Object;)Lwrk;

    .line 226
    .line 227
    .line 228
    move-result-object v3

    .line 229
    :goto_0
    invoke-virtual {v3}, Lwrk;->f()Z

    .line 230
    .line 231
    .line 232
    move-result v4

    .line 233
    if-eqz v4, :cond_5

    .line 234
    .line 235
    invoke-static {}, Lgtl;->e()Loyj;

    .line 236
    .line 237
    .line 238
    move-result-object v1

    .line 239
    invoke-virtual {v1, v0}, Loyj;->m(Lgtk;)V

    .line 240
    .line 241
    .line 242
    invoke-virtual {v3}, Lwrk;->b()Ljava/lang/Object;

    .line 243
    .line 244
    .line 245
    move-result-object v0

    .line 246
    iput-object v0, v1, Loyj;->g:Ljava/lang/Object;

    .line 247
    .line 248
    invoke-virtual {v1}, Loyj;->g()Lgtl;

    .line 249
    .line 250
    .line 251
    move-result-object v0

    .line 252
    return-object v0

    .line 253
    :cond_5
    move-object/from16 v3, p0

    .line 254
    .line 255
    iget-object v3, v3, Lgtm;->a:Lgto;

    .line 256
    .line 257
    iget-object v4, v0, Lgtk;->c:Landroid/view/inputmethod/EditorInfo;

    .line 258
    .line 259
    invoke-static {v4}, Lodi;->o(Landroid/view/inputmethod/EditorInfo;)Ljava/util/List;

    .line 260
    .line 261
    .line 262
    move-result-object v5

    .line 263
    const-string v6, "image/webp.wasticker"

    .line 264
    .line 265
    invoke-virtual {v2, v6}, Lwze;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 266
    .line 267
    .line 268
    move-result-object v7

    .line 269
    check-cast v7, Landroid/net/Uri;

    .line 270
    .line 271
    if-eqz v7, :cond_6

    .line 272
    .line 273
    invoke-static {v4}, Lgty;->b(Landroid/view/inputmethod/EditorInfo;)Z

    .line 274
    .line 275
    .line 276
    move-result v9

    .line 277
    if-eqz v9, :cond_6

    .line 278
    .line 279
    new-instance v5, Lgtc;

    .line 280
    .line 281
    invoke-direct {v5, v6, v7}, Lgtc;-><init>(Ljava/lang/String;Landroid/net/Uri;)V

    .line 282
    .line 283
    .line 284
    goto :goto_2

    .line 285
    :cond_6
    invoke-virtual {v2}, Lwze;->js()Lxaf;

    .line 286
    .line 287
    .line 288
    move-result-object v6

    .line 289
    invoke-virtual {v6}, Lxaf;->k()Lxfo;

    .line 290
    .line 291
    .line 292
    move-result-object v6

    .line 293
    :goto_1
    invoke-interface {v6}, Ljava/util/Iterator;->hasNext()Z

    .line 294
    .line 295
    .line 296
    move-result v7

    .line 297
    if-eqz v7, :cond_8

    .line 298
    .line 299
    invoke-interface {v6}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 300
    .line 301
    .line 302
    move-result-object v7

    .line 303
    check-cast v7, Ljava/util/Map$Entry;

    .line 304
    .line 305
    invoke-interface {v7}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 306
    .line 307
    .line 308
    move-result-object v9

    .line 309
    check-cast v9, Ljava/lang/String;

    .line 310
    .line 311
    invoke-static {v9, v5}, Lsld;->f(Ljava/lang/String;Ljava/lang/Iterable;)Z

    .line 312
    .line 313
    .line 314
    move-result v9

    .line 315
    if-eqz v9, :cond_7

    .line 316
    .line 317
    new-instance v5, Lgtc;

    .line 318
    .line 319
    invoke-interface {v7}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 320
    .line 321
    .line 322
    move-result-object v6

    .line 323
    check-cast v6, Ljava/lang/String;

    .line 324
    .line 325
    invoke-interface {v7}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 326
    .line 327
    .line 328
    move-result-object v7

    .line 329
    check-cast v7, Landroid/net/Uri;

    .line 330
    .line 331
    invoke-direct {v5, v6, v7}, Lgtc;-><init>(Ljava/lang/String;Landroid/net/Uri;)V

    .line 332
    .line 333
    .line 334
    goto :goto_2

    .line 335
    :cond_7
    goto :goto_1

    .line 336
    :cond_8
    const/4 v5, 0x0

    .line 337
    :goto_2
    const-string v6, "share"

    .line 338
    .line 339
    const-string v7, "com/google/android/apps/inputmethod/libs/expression/image/CommitContentHelper"

    .line 340
    .line 341
    const-string v9, "CommitContentHelper.java"

    .line 342
    .line 343
    if-nez v5, :cond_9

    .line 344
    .line 345
    sget-object v5, Lgtd;->a:Lxhg;

    .line 346
    .line 347
    invoke-virtual {v5}, Lxgw;->c()Lxhu;

    .line 348
    .line 349
    .line 350
    move-result-object v5

    .line 351
    check-cast v5, Lxhd;

    .line 352
    .line 353
    const/16 v10, 0x3d

    .line 354
    .line 355
    invoke-interface {v5, v7, v6, v10, v9}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 356
    .line 357
    .line 358
    move-result-object v5

    .line 359
    check-cast v5, Lxhd;

    .line 360
    .line 361
    sget-object v6, Lgtd;->b:Lwrg;

    .line 362
    .line 363
    invoke-virtual {v2}, Lwze;->f()Lxaf;

    .line 364
    .line 365
    .line 366
    move-result-object v7

    .line 367
    invoke-virtual {v6, v7}, Lwrg;->b(Ljava/lang/Iterable;)Ljava/lang/String;

    .line 368
    .line 369
    .line 370
    move-result-object v7

    .line 371
    invoke-static {v4}, Lodi;->o(Landroid/view/inputmethod/EditorInfo;)Ljava/util/List;

    .line 372
    .line 373
    .line 374
    move-result-object v9

    .line 375
    invoke-virtual {v6, v9}, Lwrg;->b(Ljava/lang/Iterable;)Ljava/lang/String;

    .line 376
    .line 377
    .line 378
    move-result-object v6

    .line 379
    const-string v9, "No shareable uris mime-types [%s] match editor mime-types [%s]"

    .line 380
    .line 381
    invoke-interface {v5, v9, v7, v6}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 382
    .line 383
    .line 384
    invoke-static {}, Lgtl;->e()Loyj;

    .line 385
    .line 386
    .line 387
    move-result-object v5

    .line 388
    invoke-virtual {v5, v0}, Loyj;->m(Lgtk;)V

    .line 389
    .line 390
    .line 391
    sget-object v6, Lxsj;->j:Lxsj;

    .line 392
    .line 393
    iput-object v6, v5, Loyj;->g:Ljava/lang/Object;

    .line 394
    .line 395
    invoke-virtual {v5}, Loyj;->g()Lgtl;

    .line 396
    .line 397
    .line 398
    move-result-object v5

    .line 399
    move-object/from16 p1, v2

    .line 400
    .line 401
    move-object v2, v5

    .line 402
    goto/16 :goto_4

    .line 403
    .line 404
    :cond_9
    iget-object v10, v1, Lozf;->o:Ljava/lang/String;

    .line 405
    .line 406
    iget-object v11, v1, Lozf;->j:Landroid/net/Uri;

    .line 407
    .line 408
    invoke-static {v11}, Lpjh;->cj(Landroid/net/Uri;)Z

    .line 409
    .line 410
    .line 411
    move-result v12

    .line 412
    const/4 v13, 0x1

    .line 413
    if-eq v13, v12, :cond_a

    .line 414
    .line 415
    const/4 v11, 0x0

    .line 416
    :cond_a
    new-instance v12, Landroid/content/ClipDescription;

    .line 417
    .line 418
    invoke-static {v10}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 419
    .line 420
    .line 421
    move-result v14

    .line 422
    if-eqz v14, :cond_b

    .line 423
    .line 424
    iget-object v10, v3, Lgto;->d:Lgtd;

    .line 425
    .line 426
    iget-object v10, v10, Lgtd;->c:Landroid/content/Context;

    .line 427
    .line 428
    const v14, 0x7f1404e6

    .line 429
    .line 430
    .line 431
    invoke-virtual {v10, v14}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 432
    .line 433
    .line 434
    move-result-object v10

    .line 435
    :cond_b
    iget-object v14, v5, Lgtc;->a:Ljava/lang/String;

    .line 436
    .line 437
    filled-new-array {v14}, [Ljava/lang/String;

    .line 438
    .line 439
    .line 440
    move-result-object v15

    .line 441
    invoke-direct {v12, v10, v15}, Landroid/content/ClipDescription;-><init>(Ljava/lang/CharSequence;[Ljava/lang/String;)V

    .line 442
    .line 443
    .line 444
    invoke-virtual {v1}, Lozf;->t()Z

    .line 445
    .line 446
    .line 447
    move-result v10

    .line 448
    if-eqz v10, :cond_c

    .line 449
    .line 450
    new-instance v10, Landroid/os/PersistableBundle;

    .line 451
    .line 452
    invoke-direct {v10}, Landroid/os/PersistableBundle;-><init>()V

    .line 453
    .line 454
    .line 455
    const-string v15, "com.google.android.inputmethod.content.IS_STICKER"

    .line 456
    .line 457
    invoke-virtual {v10, v15, v13}, Landroid/os/PersistableBundle;->putBoolean(Ljava/lang/String;Z)V

    .line 458
    .line 459
    .line 460
    invoke-static {v12, v10}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/content/ClipDescription;Landroid/os/PersistableBundle;)V

    .line 461
    .line 462
    .line 463
    :cond_c
    iget-object v5, v5, Lgtc;->b:Landroid/net/Uri;

    .line 464
    .line 465
    new-instance v10, Lcdy;

    .line 466
    .line 467
    invoke-direct {v10, v5, v12, v11}, Lcdy;-><init>(Landroid/net/Uri;Landroid/content/ClipDescription;Landroid/net/Uri;)V

    .line 468
    .line 469
    .line 470
    new-instance v11, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 471
    .line 472
    const/4 v12, 0x0

    .line 473
    invoke-direct {v11, v12}, Ljava/util/concurrent/atomic/AtomicBoolean;-><init>(Z)V

    .line 474
    .line 475
    .line 476
    iget-object v12, v0, Lgtk;->l:Ljava/util/function/Consumer;

    .line 477
    .line 478
    new-instance v13, Lqee;

    .line 479
    .line 480
    sget-object v15, Lpgb;->h:Lpgb;

    .line 481
    .line 482
    invoke-static {v15}, Lpgc;->a(Lpgb;)Lpgc;

    .line 483
    .line 484
    .line 485
    move-result-object v15

    .line 486
    invoke-static {v11}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 487
    .line 488
    .line 489
    new-instance v8, Lfts;

    .line 490
    .line 491
    move-object/from16 p1, v2

    .line 492
    .line 493
    const/16 v2, 0xb

    .line 494
    .line 495
    invoke-direct {v8, v11, v2}, Lfts;-><init>(Ljava/lang/Object;I)V

    .line 496
    .line 497
    .line 498
    invoke-direct {v13, v10, v15, v8}, Lqee;-><init>(Lcdy;Lpgc;Ljava/util/function/Consumer;)V

    .line 499
    .line 500
    .line 501
    const/16 v2, -0x275d

    .line 502
    .line 503
    invoke-static {v2, v13}, Lojj;->e(ILjava/lang/Object;)Lojj;

    .line 504
    .line 505
    .line 506
    move-result-object v2

    .line 507
    move-object/from16 v19, v11

    .line 508
    .line 509
    invoke-static {}, Landroid/os/SystemClock;->uptimeMillis()J

    .line 510
    .line 511
    .line 512
    move-result-wide v10

    .line 513
    iput-wide v10, v2, Lojj;->j:J

    .line 514
    .line 515
    invoke-static {v12, v2}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Consumer;Ljava/lang/Object;)V

    .line 516
    .line 517
    .line 518
    sget-object v2, Lgtd;->a:Lxhg;

    .line 519
    .line 520
    invoke-virtual {v2}, Lxgw;->b()Lxhu;

    .line 521
    .line 522
    .line 523
    move-result-object v2

    .line 524
    check-cast v2, Lxhd;

    .line 525
    .line 526
    const/16 v8, 0x56

    .line 527
    .line 528
    invoke-interface {v2, v7, v6, v8, v9}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 529
    .line 530
    .line 531
    move-result-object v2

    .line 532
    check-cast v2, Lxhd;

    .line 533
    .line 534
    iget-object v6, v1, Lozf;->p:Ljava/lang/String;

    .line 535
    .line 536
    const-string v15, "Committed image with mime-type=[%s], uri=[%s], tag=[%s], and success=%s"

    .line 537
    .line 538
    move-object/from16 v17, v5

    .line 539
    .line 540
    move-object/from16 v18, v6

    .line 541
    .line 542
    move-object/from16 v16, v14

    .line 543
    .line 544
    move-object v14, v2

    .line 545
    invoke-interface/range {v14 .. v19}, Lxhd;->P(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 546
    .line 547
    .line 548
    move-object/from16 v2, v16

    .line 549
    .line 550
    invoke-static {}, Lgtl;->e()Loyj;

    .line 551
    .line 552
    .line 553
    move-result-object v6

    .line 554
    invoke-virtual {v6, v0}, Loyj;->m(Lgtk;)V

    .line 555
    .line 556
    .line 557
    invoke-virtual/range {v19 .. v19}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 558
    .line 559
    .line 560
    move-result v7

    .line 561
    if-eqz v7, :cond_d

    .line 562
    .line 563
    sget-object v7, Lxsj;->c:Lxsj;

    .line 564
    .line 565
    goto :goto_3

    .line 566
    :cond_d
    sget-object v7, Lxsj;->k:Lxsj;

    .line 567
    .line 568
    :goto_3
    iput-object v7, v6, Loyj;->g:Ljava/lang/Object;

    .line 569
    .line 570
    invoke-virtual {v6, v5}, Loyj;->l(Landroid/net/Uri;)V

    .line 571
    .line 572
    .line 573
    invoke-virtual {v6, v2}, Loyj;->j(Ljava/lang/String;)V

    .line 574
    .line 575
    .line 576
    invoke-virtual {v6}, Loyj;->g()Lgtl;

    .line 577
    .line 578
    .line 579
    move-result-object v2

    .line 580
    :goto_4
    invoke-virtual {v2}, Lgtl;->c()Z

    .line 581
    .line 582
    .line 583
    move-result v5

    .line 584
    if-nez v5, :cond_11

    .line 585
    .line 586
    invoke-static {v4}, Lrhb;->a(Landroid/view/inputmethod/EditorInfo;)Z

    .line 587
    .line 588
    .line 589
    move-result v5

    .line 590
    if-eqz v5, :cond_11

    .line 591
    .line 592
    iget-object v2, v3, Lgto;->e:Lgtw;

    .line 593
    .line 594
    invoke-virtual/range {p1 .. p1}, Lwze;->js()Lxaf;

    .line 595
    .line 596
    .line 597
    move-result-object v3

    .line 598
    invoke-virtual {v3}, Lxaf;->k()Lxfo;

    .line 599
    .line 600
    .line 601
    move-result-object v3

    .line 602
    :goto_5
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 603
    .line 604
    .line 605
    move-result v5

    .line 606
    const-string v6, "shareShareableUri"

    .line 607
    .line 608
    const-string v7, "com/google/android/apps/inputmethod/libs/expression/image/ShareIntentHelper"

    .line 609
    .line 610
    const-string v8, "ShareIntentHelper.java"

    .line 611
    .line 612
    if-eqz v5, :cond_f

    .line 613
    .line 614
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 615
    .line 616
    .line 617
    move-result-object v5

    .line 618
    check-cast v5, Ljava/util/Map$Entry;

    .line 619
    .line 620
    iget-object v9, v2, Lgtw;->b:Landroid/content/Context;

    .line 621
    .line 622
    invoke-interface {v5}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 623
    .line 624
    .line 625
    move-result-object v10

    .line 626
    check-cast v10, Landroid/net/Uri;

    .line 627
    .line 628
    invoke-interface {v5}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 629
    .line 630
    .line 631
    move-result-object v11

    .line 632
    check-cast v11, Ljava/lang/String;

    .line 633
    .line 634
    iget-object v12, v4, Landroid/view/inputmethod/EditorInfo;->packageName:Ljava/lang/String;

    .line 635
    .line 636
    invoke-static {v9, v10, v11, v12}, Lrhb;->b(Landroid/content/Context;Landroid/net/Uri;Ljava/lang/String;Ljava/lang/String;)Z

    .line 637
    .line 638
    .line 639
    move-result v9

    .line 640
    if-eqz v9, :cond_e

    .line 641
    .line 642
    sget-object v2, Lgtw;->a:Lxhg;

    .line 643
    .line 644
    invoke-virtual {v2}, Lxgw;->b()Lxhu;

    .line 645
    .line 646
    .line 647
    move-result-object v2

    .line 648
    check-cast v2, Lxhd;

    .line 649
    .line 650
    const/16 v3, 0x2d

    .line 651
    .line 652
    invoke-interface {v2, v7, v6, v3, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 653
    .line 654
    .line 655
    move-result-object v2

    .line 656
    check-cast v2, Lxhd;

    .line 657
    .line 658
    invoke-interface {v5}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 659
    .line 660
    .line 661
    move-result-object v3

    .line 662
    iget-object v1, v1, Lozf;->p:Ljava/lang/String;

    .line 663
    .line 664
    const-string v4, "Sent share intent for image with mime-type=[%s] and tag=[%s]"

    .line 665
    .line 666
    invoke-interface {v2, v4, v3, v1}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 667
    .line 668
    .line 669
    invoke-static {}, Lgtl;->e()Loyj;

    .line 670
    .line 671
    .line 672
    move-result-object v1

    .line 673
    invoke-virtual {v1, v0}, Loyj;->m(Lgtk;)V

    .line 674
    .line 675
    .line 676
    sget-object v2, Lxsj;->e:Lxsj;

    .line 677
    .line 678
    iput-object v2, v1, Loyj;->g:Ljava/lang/Object;

    .line 679
    .line 680
    invoke-interface {v5}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 681
    .line 682
    .line 683
    move-result-object v2

    .line 684
    check-cast v2, Landroid/net/Uri;

    .line 685
    .line 686
    invoke-virtual {v1, v2}, Loyj;->l(Landroid/net/Uri;)V

    .line 687
    .line 688
    .line 689
    invoke-interface {v5}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 690
    .line 691
    .line 692
    move-result-object v2

    .line 693
    check-cast v2, Ljava/lang/String;

    .line 694
    .line 695
    invoke-virtual {v1, v2}, Loyj;->j(Ljava/lang/String;)V

    .line 696
    .line 697
    .line 698
    invoke-virtual {v1}, Loyj;->g()Lgtl;

    .line 699
    .line 700
    .line 701
    move-result-object v1

    .line 702
    goto :goto_6

    .line 703
    :cond_e
    goto :goto_5

    .line 704
    :cond_f
    sget-object v2, Lgtw;->a:Lxhg;

    .line 705
    .line 706
    invoke-virtual {v2}, Lxgw;->c()Lxhu;

    .line 707
    .line 708
    .line 709
    move-result-object v2

    .line 710
    check-cast v2, Lxhd;

    .line 711
    .line 712
    const/16 v3, 0x39

    .line 713
    .line 714
    invoke-interface {v2, v7, v6, v3, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 715
    .line 716
    .line 717
    move-result-object v2

    .line 718
    check-cast v2, Lxhd;

    .line 719
    .line 720
    iget-object v1, v1, Lozf;->p:Ljava/lang/String;

    .line 721
    .line 722
    const-string v3, "No shareable Uri found for image with tag=[%s]"

    .line 723
    .line 724
    invoke-interface {v2, v3, v1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 725
    .line 726
    .line 727
    const/4 v1, 0x0

    .line 728
    :goto_6
    if-nez v1, :cond_10

    .line 729
    .line 730
    invoke-static {}, Lgtl;->e()Loyj;

    .line 731
    .line 732
    .line 733
    move-result-object v1

    .line 734
    invoke-virtual {v1, v0}, Loyj;->m(Lgtk;)V

    .line 735
    .line 736
    .line 737
    sget-object v0, Lxsj;->l:Lxsj;

    .line 738
    .line 739
    iput-object v0, v1, Loyj;->g:Ljava/lang/Object;

    .line 740
    .line 741
    invoke-virtual {v1}, Loyj;->g()Lgtl;

    .line 742
    .line 743
    .line 744
    move-result-object v0

    .line 745
    goto :goto_7

    .line 746
    :cond_10
    move-object v0, v1

    .line 747
    goto :goto_7

    .line 748
    :cond_11
    move-object v0, v2

    .line 749
    :goto_7
    return-object v0
.end method
