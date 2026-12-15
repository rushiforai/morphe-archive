.class public final synthetic Lfnf;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Landroid/view/View$OnClickListener;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Lfnf;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lfnf;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final onClick(Landroid/view/View;)V
    .locals 12

    .line 1
    iget v0, p0, Lfnf;->$cid:I

    .line 2
    .line 3
    const-wide/16 v1, 0x3e8

    .line 4
    .line 5
    const-wide/16 v3, 0x0

    .line 6
    .line 7
    const/4 v5, 0x4

    .line 8
    const-string v6, "apostrophe_behavior_promo_banner"

    .line 9
    .line 10
    const/4 v7, 0x5

    .line 11
    const/4 v8, 0x0

    .line 12
    const/4 v9, 0x0

    .line 13
    const/4 v10, 0x1

    .line 14
    packed-switch v0, :pswitch_data_0

    .line 15
    .line 16
    .line 17
    iget-object p0, p0, Lfnf;->a:Ljava/lang/Object;

    .line 18
    .line 19
    move-object p1, p0

    .line 20
    check-cast p1, Lghv;

    .line 21
    .line 22
    iget-object v0, p1, Lghv;->l:Lnrb;

    .line 23
    .line 24
    if-eqz v0, :cond_e

    .line 25
    .line 26
    invoke-virtual {v0}, Lnrb;->c()V

    .line 27
    .line 28
    .line 29
    iput-object v8, p1, Lghv;->l:Lnrb;

    .line 30
    .line 31
    goto/16 :goto_1

    .line 32
    .line 33
    :pswitch_0
    iget-object p0, p0, Lfnf;->a:Ljava/lang/Object;

    .line 34
    .line 35
    check-cast p0, Lgge;

    .line 36
    .line 37
    invoke-virtual {p0}, Lgge;->w()V

    .line 38
    .line 39
    .line 40
    return-void

    .line 41
    :pswitch_1
    sget-object p1, Lggk;->g:Lggk;

    .line 42
    .line 43
    invoke-static {}, Lgge;->u()Ljava/lang/String;

    .line 44
    .line 45
    .line 46
    move-result-object v0

    .line 47
    new-array v1, v10, [Ljava/lang/Object;

    .line 48
    .line 49
    aput-object v0, v1, v9

    .line 50
    .line 51
    iget-object p0, p0, Lfnf;->a:Ljava/lang/Object;

    .line 52
    .line 53
    check-cast p0, Lgge;

    .line 54
    .line 55
    iget-object p0, p0, Lgge;->b:Lqhw;

    .line 56
    .line 57
    invoke-interface {p0, p1, v1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 58
    .line 59
    .line 60
    return-void

    .line 61
    :pswitch_2
    iget-object p0, p0, Lfnf;->a:Ljava/lang/Object;

    .line 62
    .line 63
    check-cast p0, Lfyj;

    .line 64
    .line 65
    invoke-virtual {p0}, Lfyj;->e()V

    .line 66
    .line 67
    .line 68
    return-void

    .line 69
    :pswitch_3
    sget p1, Lfva;->u:I

    .line 70
    .line 71
    iget-object p0, p0, Lfnf;->a:Ljava/lang/Object;

    .line 72
    .line 73
    invoke-interface {p0}, Lfwc;->a()Lfwb;

    .line 74
    .line 75
    .line 76
    move-result-object p0

    .line 77
    invoke-interface {p0}, Lfwb;->a()V

    .line 78
    .line 79
    .line 80
    return-void

    .line 81
    :pswitch_4
    sget-object p1, Lsmt;->j:Lsmt;

    .line 82
    .line 83
    invoke-static {v10}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 84
    .line 85
    .line 86
    move-result-object v0

    .line 87
    new-array v1, v10, [Ljava/lang/Object;

    .line 88
    .line 89
    aput-object v0, v1, v9

    .line 90
    .line 91
    iget-object p0, p0, Lfnf;->a:Ljava/lang/Object;

    .line 92
    .line 93
    check-cast p0, Lfup;

    .line 94
    .line 95
    iget-object v0, p0, Lfup;->b:Lqhw;

    .line 96
    .line 97
    invoke-interface {v0, p1, v1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 98
    .line 99
    .line 100
    invoke-virtual {p0, v10}, Lfup;->a(Z)V

    .line 101
    .line 102
    .line 103
    return-void

    .line 104
    :pswitch_5
    sget-object p1, Lsmt;->j:Lsmt;

    .line 105
    .line 106
    invoke-static {v9}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 107
    .line 108
    .line 109
    move-result-object v0

    .line 110
    new-array v1, v10, [Ljava/lang/Object;

    .line 111
    .line 112
    aput-object v0, v1, v9

    .line 113
    .line 114
    iget-object p0, p0, Lfnf;->a:Ljava/lang/Object;

    .line 115
    .line 116
    move-object v0, p0

    .line 117
    check-cast v0, Lfup;

    .line 118
    .line 119
    iget-object v2, v0, Lfup;->b:Lqhw;

    .line 120
    .line 121
    invoke-interface {v2, p1, v1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 122
    .line 123
    .line 124
    invoke-virtual {v0, v10}, Lfup;->a(Z)V

    .line 125
    .line 126
    .line 127
    iget-object p1, v0, Lfup;->a:Landroid/content/Context;

    .line 128
    .line 129
    invoke-static {p1}, Lqte;->e(Landroid/content/Context;)Lqte;

    .line 130
    .line 131
    .line 132
    move-result-object p1

    .line 133
    new-instance v0, Lfvk;

    .line 134
    .line 135
    invoke-direct {v0, p0, v10}, Lfvk;-><init>(Ljava/lang/Object;I)V

    .line 136
    .line 137
    .line 138
    const-string p0, "android.permission.READ_CONTACTS"

    .line 139
    .line 140
    filled-new-array {p0}, [Ljava/lang/String;

    .line 141
    .line 142
    .line 143
    move-result-object p0

    .line 144
    invoke-virtual {p1, v0, p0}, Lqte;->m(Lqtc;[Ljava/lang/String;)Z

    .line 145
    .line 146
    .line 147
    return-void

    .line 148
    :pswitch_6
    iget-object p0, p0, Lfnf;->a:Ljava/lang/Object;

    .line 149
    .line 150
    check-cast p0, Lftt;

    .line 151
    .line 152
    iget-boolean v0, p0, Lftt;->d:Z

    .line 153
    .line 154
    if-nez v0, :cond_f

    .line 155
    .line 156
    iput-boolean v10, p0, Lftt;->d:Z

    .line 157
    .line 158
    invoke-virtual {p0}, Lftt;->b()V

    .line 159
    .line 160
    .line 161
    iget-object v0, p0, Lftt;->e:Lcom/google/android/apps/inputmethod/libs/clipboard/ClipboardKeyboard;

    .line 162
    .line 163
    iget-object p0, p0, Lftt;->b:Landroid/util/SparseArray;

    .line 164
    .line 165
    iget-object v1, v0, Lcom/google/android/apps/inputmethod/libs/clipboard/ClipboardKeyboard;->c:Lfsc;

    .line 166
    .line 167
    if-eqz v1, :cond_3

    .line 168
    .line 169
    invoke-virtual {p0}, Landroid/util/SparseArray;->size()I

    .line 170
    .line 171
    .line 172
    move-result v2

    .line 173
    const/4 v3, -0x1

    .line 174
    if-eqz v2, :cond_2

    .line 175
    .line 176
    invoke-static {p0}, Lfsc;->B(Landroid/util/SparseArray;)Ljava/util/List;

    .line 177
    .line 178
    .line 179
    move-result-object v2

    .line 180
    invoke-static {v2}, Ljava/util/Collections;->sort(Ljava/util/List;)V

    .line 181
    .line 182
    .line 183
    invoke-interface {v2}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 184
    .line 185
    .line 186
    move-result-object v4

    .line 187
    :goto_0
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    .line 188
    .line 189
    .line 190
    move-result v5

    .line 191
    if-eqz v5, :cond_1

    .line 192
    .line 193
    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 194
    .line 195
    .line 196
    move-result-object v5

    .line 197
    check-cast v5, Ljava/lang/Integer;

    .line 198
    .line 199
    invoke-virtual {v5}, Ljava/lang/Integer;->intValue()I

    .line 200
    .line 201
    .line 202
    move-result v6

    .line 203
    iget-object v7, v1, Lfsc;->n:Ljava/util/List;

    .line 204
    .line 205
    invoke-interface {v7}, Ljava/util/List;->size()I

    .line 206
    .line 207
    .line 208
    move-result v11

    .line 209
    invoke-static {v6, v9, v11}, Lbou;->r(III)I

    .line 210
    .line 211
    .line 212
    move-result v6

    .line 213
    invoke-virtual {v5}, Ljava/lang/Integer;->intValue()I

    .line 214
    .line 215
    .line 216
    move-result v5

    .line 217
    invoke-virtual {p0, v5}, Landroid/util/SparseArray;->get(I)Ljava/lang/Object;

    .line 218
    .line 219
    .line 220
    move-result-object v5

    .line 221
    check-cast v5, Lfqz;

    .line 222
    .line 223
    invoke-virtual {v1, v5}, Lfsc;->y(Lfqz;)I

    .line 224
    .line 225
    .line 226
    move-result v11

    .line 227
    if-ne v11, v3, :cond_0

    .line 228
    .line 229
    invoke-interface {v7, v6, v5}, Ljava/util/List;->add(ILjava/lang/Object;)V

    .line 230
    .line 231
    .line 232
    invoke-virtual {v1, v6}, Ljx;->gR(I)V

    .line 233
    .line 234
    .line 235
    :cond_0
    goto :goto_0

    .line 236
    :cond_1
    invoke-interface {v2, v9}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 237
    .line 238
    .line 239
    move-result-object v2

    .line 240
    check-cast v2, Ljava/lang/Integer;

    .line 241
    .line 242
    invoke-virtual {v2}, Ljava/lang/Integer;->intValue()I

    .line 243
    .line 244
    .line 245
    move-result v3

    .line 246
    :cond_2
    invoke-virtual {v1, v10}, Lfsc;->M(Z)V

    .line 247
    .line 248
    .line 249
    iget-object v1, v1, Lfsc;->j:Landroid/support/v7/widget/RecyclerView;

    .line 250
    .line 251
    if-eqz v1, :cond_3

    .line 252
    .line 253
    if-ltz v3, :cond_3

    .line 254
    .line 255
    invoke-virtual {v1, v3}, Landroid/support/v7/widget/RecyclerView;->ak(I)V

    .line 256
    .line 257
    .line 258
    :cond_3
    invoke-static {p0}, Lcom/google/android/apps/inputmethod/libs/clipboard/ClipboardKeyboard;->B(Landroid/util/SparseArray;)Ljava/util/List;

    .line 259
    .line 260
    .line 261
    move-result-object p0

    .line 262
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 263
    .line 264
    .line 265
    move-result-object v1

    .line 266
    iget-object v1, v1, Lnqa;->b:Lycf;

    .line 267
    .line 268
    new-instance v2, Lffi;

    .line 269
    .line 270
    const/4 v3, 0x7

    .line 271
    invoke-direct {v2, v0, p0, v3, v8}, Lffi;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 272
    .line 273
    .line 274
    invoke-interface {v1, v2}, Lycf;->hW(Ljava/util/concurrent/Callable;)Lycb;

    .line 275
    .line 276
    .line 277
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->eX()Lqhw;

    .line 278
    .line 279
    .line 280
    move-result-object p0

    .line 281
    sget-object v0, Lfty;->c:Lfty;

    .line 282
    .line 283
    const/16 v1, 0xa

    .line 284
    .line 285
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 286
    .line 287
    .line 288
    move-result-object v1

    .line 289
    new-array v2, v10, [Ljava/lang/Object;

    .line 290
    .line 291
    aput-object v1, v2, v9

    .line 292
    .line 293
    invoke-interface {p0, v0, v2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 294
    .line 295
    .line 296
    invoke-static {p1}, Lftd;->g(Landroid/view/View;)V

    .line 297
    .line 298
    .line 299
    return-void

    .line 300
    :pswitch_7
    iget-object p0, p0, Lfnf;->a:Ljava/lang/Object;

    .line 301
    .line 302
    check-cast p0, Lftr;

    .line 303
    .line 304
    iput-boolean v10, p0, Lftr;->g:Z

    .line 305
    .line 306
    iget-object p1, p0, Lftr;->b:Lwsj;

    .line 307
    .line 308
    invoke-interface {p1}, Lwsj;->get()Ljava/lang/Object;

    .line 309
    .line 310
    .line 311
    move-result-object p1

    .line 312
    check-cast p1, Lsgf;

    .line 313
    .line 314
    const-string v0, "quick_paste_plain_text_chip_banner_acknowledged"

    .line 315
    .line 316
    invoke-virtual {p1, v0}, Lsgf;->c(Ljava/lang/String;)Lycb;

    .line 317
    .line 318
    .line 319
    invoke-virtual {p0}, Lftr;->a()V

    .line 320
    .line 321
    .line 322
    return-void

    .line 323
    :pswitch_8
    iget-object p0, p0, Lfnf;->a:Ljava/lang/Object;

    .line 324
    .line 325
    move-object v0, p0

    .line 326
    check-cast v0, Lqxi;

    .line 327
    .line 328
    invoke-virtual {v0}, Lqxi;->l()V

    .line 329
    .line 330
    .line 331
    check-cast p0, Lftn;

    .line 332
    .line 333
    iget-object v0, p0, Lftn;->a:Lfqz;

    .line 334
    .line 335
    iget-object p0, p0, Lftn;->l:Lcom/google/android/apps/inputmethod/libs/clipboard/ClipboardKeyboard;

    .line 336
    .line 337
    invoke-virtual {p0, v0, v9}, Lcom/google/android/apps/inputmethod/libs/clipboard/ClipboardKeyboard;->D(Lfqz;Z)V

    .line 338
    .line 339
    .line 340
    invoke-static {p1}, Lftd;->g(Landroid/view/View;)V

    .line 341
    .line 342
    .line 343
    return-void

    .line 344
    :pswitch_9
    iget-object p0, p0, Lfnf;->a:Ljava/lang/Object;

    .line 345
    .line 346
    move-object v0, p0

    .line 347
    check-cast v0, Lftn;

    .line 348
    .line 349
    iget-wide v5, v0, Lftn;->j:J

    .line 350
    .line 351
    cmp-long v3, v5, v3

    .line 352
    .line 353
    if-lez v3, :cond_4

    .line 354
    .line 355
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 356
    .line 357
    .line 358
    move-result-wide v3

    .line 359
    iget-wide v5, v0, Lftn;->j:J

    .line 360
    .line 361
    sub-long/2addr v3, v5

    .line 362
    cmp-long v1, v3, v1

    .line 363
    .line 364
    if-ltz v1, :cond_f

    .line 365
    .line 366
    :cond_4
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 367
    .line 368
    .line 369
    move-result-wide v1

    .line 370
    iput-wide v1, v0, Lftn;->j:J

    .line 371
    .line 372
    iget-object v1, v0, Lftn;->i:Landroid/animation/AnimatorSet;

    .line 373
    .line 374
    if-eqz v1, :cond_5

    .line 375
    .line 376
    new-instance v2, Lfti;

    .line 377
    .line 378
    invoke-direct {v2, v0}, Lfti;-><init>(Lftn;)V

    .line 379
    .line 380
    .line 381
    invoke-virtual {v1, v2}, Landroid/animation/AnimatorSet;->addListener(Landroid/animation/Animator$AnimatorListener;)V

    .line 382
    .line 383
    .line 384
    :cond_5
    check-cast p0, Lqxi;

    .line 385
    .line 386
    invoke-virtual {p0}, Lqxi;->l()V

    .line 387
    .line 388
    .line 389
    if-nez v1, :cond_6

    .line 390
    .line 391
    iget-object p0, v0, Lftn;->l:Lcom/google/android/apps/inputmethod/libs/clipboard/ClipboardKeyboard;

    .line 392
    .line 393
    iget-object v1, v0, Lftn;->a:Lfqz;

    .line 394
    .line 395
    iget v0, v0, Lftn;->b:I

    .line 396
    .line 397
    invoke-virtual {p0, v1, v0}, Lcom/google/android/apps/inputmethod/libs/clipboard/ClipboardKeyboard;->T(Lfqz;I)V

    .line 398
    .line 399
    .line 400
    :cond_6
    invoke-static {p1}, Lftd;->g(Landroid/view/View;)V

    .line 401
    .line 402
    .line 403
    return-void

    .line 404
    :pswitch_a
    iget-object p0, p0, Lfnf;->a:Ljava/lang/Object;

    .line 405
    .line 406
    move-object v0, p0

    .line 407
    check-cast v0, Lftn;

    .line 408
    .line 409
    iget-wide v5, v0, Lftn;->k:J

    .line 410
    .line 411
    cmp-long v3, v5, v3

    .line 412
    .line 413
    if-lez v3, :cond_7

    .line 414
    .line 415
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 416
    .line 417
    .line 418
    move-result-wide v3

    .line 419
    iget-wide v5, v0, Lftn;->k:J

    .line 420
    .line 421
    sub-long/2addr v3, v5

    .line 422
    cmp-long v1, v3, v1

    .line 423
    .line 424
    if-ltz v1, :cond_f

    .line 425
    .line 426
    :cond_7
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 427
    .line 428
    .line 429
    move-result-wide v1

    .line 430
    iput-wide v1, v0, Lftn;->k:J

    .line 431
    .line 432
    iget-object v1, v0, Lftn;->i:Landroid/animation/AnimatorSet;

    .line 433
    .line 434
    if-eqz v1, :cond_8

    .line 435
    .line 436
    new-instance v2, Lftj;

    .line 437
    .line 438
    invoke-direct {v2, v0}, Lftj;-><init>(Lftn;)V

    .line 439
    .line 440
    .line 441
    invoke-virtual {v1, v2}, Landroid/animation/AnimatorSet;->addListener(Landroid/animation/Animator$AnimatorListener;)V

    .line 442
    .line 443
    .line 444
    :cond_8
    check-cast p0, Lqxi;

    .line 445
    .line 446
    invoke-virtual {p0}, Lqxi;->l()V

    .line 447
    .line 448
    .line 449
    if-nez v1, :cond_9

    .line 450
    .line 451
    iget-object p0, v0, Lftn;->l:Lcom/google/android/apps/inputmethod/libs/clipboard/ClipboardKeyboard;

    .line 452
    .line 453
    iget-object v1, v0, Lftn;->a:Lfqz;

    .line 454
    .line 455
    iget v0, v0, Lftn;->b:I

    .line 456
    .line 457
    invoke-virtual {p0, v1, v0, v9}, Lcom/google/android/apps/inputmethod/libs/clipboard/ClipboardKeyboard;->E(Lfqz;IZ)V

    .line 458
    .line 459
    .line 460
    :cond_9
    invoke-static {p1}, Lftd;->g(Landroid/view/View;)V

    .line 461
    .line 462
    .line 463
    return-void

    .line 464
    :pswitch_b
    iget-object p0, p0, Lfnf;->a:Ljava/lang/Object;

    .line 465
    .line 466
    check-cast p0, Lftn;

    .line 467
    .line 468
    iget-object v0, p0, Lftn;->a:Lfqz;

    .line 469
    .line 470
    iget-object p0, p0, Lftn;->l:Lcom/google/android/apps/inputmethod/libs/clipboard/ClipboardKeyboard;

    .line 471
    .line 472
    invoke-virtual {p0, v0}, Lcom/google/android/apps/inputmethod/libs/clipboard/ClipboardKeyboard;->R(Lfqz;)V

    .line 473
    .line 474
    .line 475
    invoke-virtual {p0, v5}, Lcom/google/android/apps/inputmethod/libs/clipboard/ClipboardKeyboard;->G(I)V

    .line 476
    .line 477
    .line 478
    invoke-static {p1}, Lftd;->g(Landroid/view/View;)V

    .line 479
    .line 480
    .line 481
    return-void

    .line 482
    :pswitch_c
    iget-object p0, p0, Lfnf;->a:Ljava/lang/Object;

    .line 483
    .line 484
    check-cast p0, Lqxi;

    .line 485
    .line 486
    invoke-virtual {p0}, Lqxi;->l()V

    .line 487
    .line 488
    .line 489
    return-void

    .line 490
    :pswitch_d
    sget p1, Lfsb;->v:I

    .line 491
    .line 492
    iget-object p0, p0, Lfnf;->a:Ljava/lang/Object;

    .line 493
    .line 494
    check-cast p0, Lfsc;

    .line 495
    .line 496
    iget-object p0, p0, Lfsc;->w:Lcom/google/android/apps/inputmethod/libs/clipboard/ClipboardKeyboard;

    .line 497
    .line 498
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/libs/clipboard/ClipboardKeyboard;->z:Lpnq;

    .line 499
    .line 500
    const/16 p1, -0x2782

    .line 501
    .line 502
    invoke-static {p1, v8}, Lojj;->e(ILjava/lang/Object;)Lojj;

    .line 503
    .line 504
    .line 505
    move-result-object p1

    .line 506
    invoke-interface {p0, p1}, Lpnq;->O(Lojj;)V

    .line 507
    .line 508
    .line 509
    return-void

    .line 510
    :pswitch_e
    iget-object p0, p0, Lfnf;->a:Ljava/lang/Object;

    .line 511
    .line 512
    check-cast p0, Lfsc;

    .line 513
    .line 514
    iget-object p0, p0, Lfsc;->w:Lcom/google/android/apps/inputmethod/libs/clipboard/ClipboardKeyboard;

    .line 515
    .line 516
    invoke-virtual {p0, v8}, Lcom/google/android/apps/inputmethod/libs/clipboard/ClipboardKeyboard;->R(Lfqz;)V

    .line 517
    .line 518
    .line 519
    return-void

    .line 520
    :pswitch_f
    invoke-static {p1}, Lftd;->g(Landroid/view/View;)V

    .line 521
    .line 522
    .line 523
    iget-object p0, p0, Lfnf;->a:Ljava/lang/Object;

    .line 524
    .line 525
    check-cast p0, Lfrj;

    .line 526
    .line 527
    invoke-virtual {p0}, Lfrj;->d()V

    .line 528
    .line 529
    .line 530
    return-void

    .line 531
    :pswitch_10
    iget-object p0, p0, Lfnf;->a:Ljava/lang/Object;

    .line 532
    .line 533
    check-cast p0, Lfop;

    .line 534
    .line 535
    const/4 p1, 0x2

    .line 536
    invoke-virtual {p0, p1}, Lfop;->c(I)V

    .line 537
    .line 538
    .line 539
    invoke-static {v6, v9, v10}, Loyh;->a(Ljava/lang/String;ZZ)V

    .line 540
    .line 541
    .line 542
    sget-object p1, Lfot;->d:Lfot;

    .line 543
    .line 544
    new-array v0, v9, [Ljava/lang/Object;

    .line 545
    .line 546
    iget-object p0, p0, Lfop;->b:Lqhw;

    .line 547
    .line 548
    invoke-interface {p0, p1, v0}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 549
    .line 550
    .line 551
    return-void

    .line 552
    :pswitch_11
    iget-object p0, p0, Lfnf;->a:Ljava/lang/Object;

    .line 553
    .line 554
    check-cast p0, Lfop;

    .line 555
    .line 556
    iget-object p1, p0, Lfop;->d:Lqzm;

    .line 557
    .line 558
    const v0, 0x7f140a5d

    .line 559
    .line 560
    .line 561
    invoke-virtual {p1, v0, v9}, Lcgm;->q(IZ)V

    .line 562
    .line 563
    .line 564
    invoke-virtual {p0, v7}, Lfop;->c(I)V

    .line 565
    .line 566
    .line 567
    invoke-static {v6, v9, v10}, Loyh;->a(Ljava/lang/String;ZZ)V

    .line 568
    .line 569
    .line 570
    sget-object p1, Lfot;->f:Lfot;

    .line 571
    .line 572
    new-array v0, v9, [Ljava/lang/Object;

    .line 573
    .line 574
    iget-object p0, p0, Lfop;->b:Lqhw;

    .line 575
    .line 576
    invoke-interface {p0, p1, v0}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 577
    .line 578
    .line 579
    return-void

    .line 580
    :pswitch_12
    iget-object p0, p0, Lfnf;->a:Ljava/lang/Object;

    .line 581
    .line 582
    invoke-virtual {p1}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 583
    .line 584
    .line 585
    move-result-object p1

    .line 586
    move-object v0, p0

    .line 587
    check-cast v0, Lfnd;

    .line 588
    .line 589
    invoke-virtual {v0}, Lfnd;->j()Z

    .line 590
    .line 591
    .line 592
    move-result v1

    .line 593
    if-nez v1, :cond_d

    .line 594
    .line 595
    iget-object v1, v0, Lfnd;->b:Lqxf;

    .line 596
    .line 597
    const v2, 0x7f0e067e

    .line 598
    .line 599
    .line 600
    invoke-interface {v1, p1, v2}, Lqxf;->d(Landroid/content/Context;I)Landroid/view/View;

    .line 601
    .line 602
    .line 603
    move-result-object v2

    .line 604
    if-eqz v2, :cond_f

    .line 605
    .line 606
    iput-object v2, v0, Lfnd;->e:Landroid/view/View;

    .line 607
    .line 608
    invoke-virtual {v2, v10}, Landroid/view/View;->setEnabled(Z)V

    .line 609
    .line 610
    .line 611
    invoke-virtual {v2, v10}, Landroid/view/View;->setClickable(Z)V

    .line 612
    .line 613
    .line 614
    invoke-static {p1}, Lpjh;->aD(Landroid/content/Context;)Lnin;

    .line 615
    .line 616
    .line 617
    move-result-object v3

    .line 618
    const-string v4, ".rambler-al-feedback-dropdown-icon"

    .line 619
    .line 620
    invoke-interface {v3, v4}, Lnin;->d(Ljava/lang/String;)Landroid/content/res/ColorStateList;

    .line 621
    .line 622
    .line 623
    move-result-object v3

    .line 624
    const v4, 0x7f0b031f

    .line 625
    .line 626
    .line 627
    invoke-virtual {v2, v4}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 628
    .line 629
    .line 630
    move-result-object v4

    .line 631
    if-eqz v4, :cond_a

    .line 632
    .line 633
    invoke-virtual {v4, v10}, Landroid/view/View;->setEnabled(Z)V

    .line 634
    .line 635
    .line 636
    invoke-virtual {v4, v10}, Landroid/view/View;->setClickable(Z)V

    .line 637
    .line 638
    .line 639
    new-instance v6, Lfbp;

    .line 640
    .line 641
    invoke-direct {v6, p0, p1, v5}, Lfbp;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 642
    .line 643
    .line 644
    invoke-virtual {v4, v6}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 645
    .line 646
    .line 647
    instance-of v5, v4, Lcom/google/android/material/button/MaterialButton;

    .line 648
    .line 649
    if-eqz v5, :cond_a

    .line 650
    .line 651
    check-cast v4, Lcom/google/android/material/button/MaterialButton;

    .line 652
    .line 653
    if-eqz v3, :cond_a

    .line 654
    .line 655
    invoke-virtual {v4, v3}, Lcom/google/android/material/button/MaterialButton;->r(Landroid/content/res/ColorStateList;)V

    .line 656
    .line 657
    .line 658
    :cond_a
    const v4, 0x7f0b031e

    .line 659
    .line 660
    .line 661
    invoke-virtual {v2, v4}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 662
    .line 663
    .line 664
    move-result-object v4

    .line 665
    if-eqz v4, :cond_b

    .line 666
    .line 667
    invoke-virtual {v4, v10}, Landroid/view/View;->setEnabled(Z)V

    .line 668
    .line 669
    .line 670
    invoke-virtual {v4, v10}, Landroid/view/View;->setClickable(Z)V

    .line 671
    .line 672
    .line 673
    new-instance v5, Lfbp;

    .line 674
    .line 675
    invoke-direct {v5, p0, p1, v7}, Lfbp;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 676
    .line 677
    .line 678
    invoke-virtual {v4, v5}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 679
    .line 680
    .line 681
    instance-of p0, v4, Lcom/google/android/material/button/MaterialButton;

    .line 682
    .line 683
    if-eqz p0, :cond_b

    .line 684
    .line 685
    check-cast v4, Lcom/google/android/material/button/MaterialButton;

    .line 686
    .line 687
    if-eqz v3, :cond_b

    .line 688
    .line 689
    invoke-virtual {v4, v3}, Lcom/google/android/material/button/MaterialButton;->r(Landroid/content/res/ColorStateList;)V

    .line 690
    .line 691
    .line 692
    :cond_b
    iget-object p0, v0, Lfnd;->c:Landroid/view/View;

    .line 693
    .line 694
    if-nez p0, :cond_c

    .line 695
    .line 696
    iget-object p0, v0, Lfnd;->d:Landroid/view/View;

    .line 697
    .line 698
    :cond_c
    if-eqz p0, :cond_f

    .line 699
    .line 700
    invoke-virtual {p1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 701
    .line 702
    .line 703
    move-result-object v3

    .line 704
    const v4, 0x7f07007f

    .line 705
    .line 706
    .line 707
    invoke-virtual {v3, v4}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 708
    .line 709
    .line 710
    move-result v3

    .line 711
    invoke-virtual {p1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 712
    .line 713
    .line 714
    move-result-object p1

    .line 715
    const v4, 0x7f07007e

    .line 716
    .line 717
    .line 718
    invoke-virtual {p1, v4}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 719
    .line 720
    .line 721
    move-result p1

    .line 722
    invoke-static {}, Lqyi;->v()Lqye;

    .line 723
    .line 724
    .line 725
    move-result-object v4

    .line 726
    invoke-virtual {v4, p0}, Lqye;->e(Landroid/view/View;)V

    .line 727
    .line 728
    .line 729
    invoke-virtual {v4, v2}, Lqye;->F(Landroid/view/View;)V

    .line 730
    .line 731
    .line 732
    invoke-virtual {v4}, Lqye;->U()V

    .line 733
    .line 734
    .line 735
    invoke-virtual {v4}, Lqye;->R()V

    .line 736
    .line 737
    .line 738
    invoke-virtual {v4, v10}, Lqye;->z(Z)V

    .line 739
    .line 740
    .line 741
    invoke-virtual {v4, p1}, Lqye;->K(I)V

    .line 742
    .line 743
    .line 744
    invoke-virtual {v4, v3}, Lqye;->L(I)V

    .line 745
    .line 746
    .line 747
    invoke-virtual {v4, v10}, Lqye;->B(Z)V

    .line 748
    .line 749
    .line 750
    invoke-virtual {v4, v10}, Lqye;->o(Z)V

    .line 751
    .line 752
    .line 753
    sget-object p0, Lqyd;->d:Lqyd;

    .line 754
    .line 755
    iput-object p0, v4, Lqye;->k:Lqyd;

    .line 756
    .line 757
    invoke-virtual {v4, v10}, Lqye;->h(Z)V

    .line 758
    .line 759
    .line 760
    neg-int p0, v3

    .line 761
    new-instance p1, Lqyh;

    .line 762
    .line 763
    const/high16 v2, 0x3f800000    # 1.0f

    .line 764
    .line 765
    const/4 v3, 0x0

    .line 766
    invoke-direct {p1, p0, v2, v3, v3}, Lqyh;-><init>(IFFF)V

    .line 767
    .line 768
    .line 769
    invoke-static {p1}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 770
    .line 771
    .line 772
    move-result-object p0

    .line 773
    invoke-virtual {v4, p0}, Lqye;->n(Lwyx;)V

    .line 774
    .line 775
    .line 776
    new-instance p0, Lnox;

    .line 777
    .line 778
    invoke-direct {p0, v0, v10}, Lnox;-><init>(Lfnd;I)V

    .line 779
    .line 780
    .line 781
    iput-object p0, v4, Lqye;->d:Lqxc;

    .line 782
    .line 783
    invoke-virtual {v4}, Lqye;->c()Lqyi;

    .line 784
    .line 785
    .line 786
    move-result-object p0

    .line 787
    invoke-interface {v1, p0}, Lqxf;->v(Lqyi;)V

    .line 788
    .line 789
    .line 790
    iget-object p0, v0, Lfnd;->d:Landroid/view/View;

    .line 791
    .line 792
    if-eqz p0, :cond_f

    .line 793
    .line 794
    invoke-virtual {p0, v10}, Landroid/view/View;->setSelected(Z)V

    .line 795
    .line 796
    .line 797
    goto :goto_2

    .line 798
    :cond_d
    invoke-virtual {v0}, Lfnd;->i()Z

    .line 799
    .line 800
    .line 801
    goto :goto_2

    .line 802
    :pswitch_13
    iget-object p0, p0, Lfnf;->a:Ljava/lang/Object;

    .line 803
    .line 804
    check-cast p0, Lfmo;

    .line 805
    .line 806
    invoke-virtual {p0}, Lfmo;->Q()V

    .line 807
    .line 808
    .line 809
    invoke-virtual {p0}, Lfmo;->ad()V

    .line 810
    .line 811
    .line 812
    goto :goto_2

    .line 813
    :cond_e
    :goto_1
    check-cast p0, Lojv;

    .line 814
    .line 815
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 816
    .line 817
    .line 818
    move-result-object p0

    .line 819
    const-wide v0, 0x1000000000L

    .line 820
    .line 821
    .line 822
    .line 823
    .line 824
    invoke-static {v0, v1}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 825
    .line 826
    .line 827
    move-result-object v0

    .line 828
    const/16 v1, -0x272a

    .line 829
    .line 830
    invoke-static {v1, v0}, Lojj;->e(ILjava/lang/Object;)Lojj;

    .line 831
    .line 832
    .line 833
    move-result-object v0

    .line 834
    invoke-virtual {p0, v0}, Loki;->O(Lojj;)V

    .line 835
    .line 836
    .line 837
    iget-object p0, p1, Lghv;->j:Lqhw;

    .line 838
    .line 839
    sget-object v0, Lghr;->b:Lghr;

    .line 840
    .line 841
    new-array v1, v9, [Ljava/lang/Object;

    .line 842
    .line 843
    invoke-interface {p0, v0, v1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 844
    .line 845
    .line 846
    const-string p0, "power_key_emoji_mistap_hint"

    .line 847
    .line 848
    invoke-static {p0, v9, v10}, Loyh;->a(Ljava/lang/String;ZZ)V

    .line 849
    .line 850
    .line 851
    iget-object p0, p1, Lghv;->c:Lqzm;

    .line 852
    .line 853
    const p1, 0x7f140a7f

    .line 854
    .line 855
    .line 856
    invoke-virtual {p0, p1, v9}, Lcgm;->q(IZ)V

    .line 857
    .line 858
    .line 859
    :cond_f
    :goto_2
    return-void

    .line 860
    nop

    .line 861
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
