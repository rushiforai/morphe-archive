.class public final synthetic Lgzg;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Landroid/view/View$OnClickListener;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Lhfm;I)V
    .locals 0

    .line 1
    iput p2, p0, Lgzg;->$cid:I

    .line 2
    .line 3
    iput-object p1, p0, Lgzg;->a:Ljava/lang/Object;

    .line 4
    .line 5
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 9
    iput p2, p0, Lgzg;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lgzg;->a:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final onClick(Landroid/view/View;)V
    .locals 23

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget v1, v0, Lgzg;->$cid:I

    .line 4
    .line 5
    const-string v2, "writing_helper_thumb_down"

    .line 6
    .line 7
    const-string v3, "com.google.android.inputmethod.latin.WRITING_HELPER"

    .line 8
    .line 9
    const/4 v4, 0x3

    .line 10
    const/4 v5, 0x2

    .line 11
    const/16 v6, 0x8

    .line 12
    .line 13
    const v7, 0x7f140542

    .line 14
    .line 15
    .line 16
    const/4 v8, 0x0

    .line 17
    const/4 v9, 0x1

    .line 18
    const/4 v10, 0x0

    .line 19
    packed-switch v1, :pswitch_data_0

    .line 20
    .line 21
    .line 22
    iget-object v0, v0, Lgzg;->a:Ljava/lang/Object;

    .line 23
    .line 24
    sget-object v1, Lhsm;->c:Lhsm;

    .line 25
    .line 26
    check-cast v0, Lhsk;

    .line 27
    .line 28
    iget-object v2, v0, Lhsk;->h:Lhsn;

    .line 29
    .line 30
    iput-object v1, v2, Lhsn;->l:Lhsm;

    .line 31
    .line 32
    invoke-virtual {v2}, Lhsn;->F()V

    .line 33
    .line 34
    .line 35
    invoke-virtual {v0, v10}, Lhsk;->f(I)V

    .line 36
    .line 37
    .line 38
    invoke-static/range {p1 .. p1}, Lfhf;->bD(Landroid/view/View;)V

    .line 39
    .line 40
    .line 41
    iget-object v1, v2, Lhsn;->e:Lhsk;

    .line 42
    .line 43
    invoke-virtual {v1, v7}, Lhsk;->d(I)V

    .line 44
    .line 45
    .line 46
    invoke-virtual {v0, v6}, Lhsk;->c(I)V

    .line 47
    .line 48
    .line 49
    return-void

    .line 50
    :pswitch_0
    iget-object v0, v0, Lgzg;->a:Ljava/lang/Object;

    .line 51
    .line 52
    check-cast v0, Lhsk;

    .line 53
    .line 54
    iget-object v0, v0, Lhsk;->h:Lhsn;

    .line 55
    .line 56
    invoke-virtual {v0}, Lhsn;->z()V

    .line 57
    .line 58
    .line 59
    return-void

    .line 60
    :pswitch_1
    move-object/from16 v1, p1

    .line 61
    .line 62
    check-cast v1, Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;

    .line 63
    .line 64
    iget-object v0, v0, Lgzg;->a:Ljava/lang/Object;

    .line 65
    .line 66
    check-cast v0, Lhsn;

    .line 67
    .line 68
    iget-object v5, v0, Lhsn;->E:Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;

    .line 69
    .line 70
    if-eqz v1, :cond_8

    .line 71
    .line 72
    if-eqz v5, :cond_8

    .line 73
    .line 74
    invoke-virtual {v1}, Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;->toggle()V

    .line 75
    .line 76
    .line 77
    iget-boolean v6, v5, Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;->a:Z

    .line 78
    .line 79
    if-eqz v6, :cond_0

    .line 80
    .line 81
    invoke-virtual {v5, v10}, Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;->setChecked(Z)V

    .line 82
    .line 83
    .line 84
    :cond_0
    iget-boolean v1, v1, Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;->a:Z

    .line 85
    .line 86
    if-eqz v1, :cond_8

    .line 87
    .line 88
    invoke-virtual {v0, v4}, Lhsn;->M(I)V

    .line 89
    .line 90
    .line 91
    iget-object v0, v0, Lhsn;->b:Landroid/content/Context;

    .line 92
    .line 93
    invoke-static {v0, v10, v3}, Lkwf;->x(Landroid/content/Context;ZLjava/lang/String;)Llsl;

    .line 94
    .line 95
    .line 96
    move-result-object v1

    .line 97
    iput-object v2, v1, Llsl;->d:Ljava/lang/String;

    .line 98
    .line 99
    invoke-static {v0, v1}, Lkwf;->z(Landroid/content/Context;Llsl;)V

    .line 100
    .line 101
    .line 102
    return-void

    .line 103
    :pswitch_2
    iget-object v0, v0, Lgzg;->a:Ljava/lang/Object;

    .line 104
    .line 105
    move-object v1, v0

    .line 106
    check-cast v1, Lhsn;

    .line 107
    .line 108
    iget-object v2, v1, Lhsn;->l:Lhsm;

    .line 109
    .line 110
    sget-object v3, Lhsm;->e:Lhsm;

    .line 111
    .line 112
    if-eq v2, v3, :cond_8

    .line 113
    .line 114
    iget-object v2, v1, Lhsn;->k:Lhwf;

    .line 115
    .line 116
    if-eqz v2, :cond_8

    .line 117
    .line 118
    move-object v3, v2

    .line 119
    check-cast v3, Lhpn;

    .line 120
    .line 121
    iget-boolean v12, v3, Lhpn;->g:Z

    .line 122
    .line 123
    iget v3, v3, Lhpn;->l:I

    .line 124
    .line 125
    iget v4, v1, Lhsn;->Z:I

    .line 126
    .line 127
    const/4 v5, 0x4

    .line 128
    if-ne v4, v5, :cond_1

    .line 129
    .line 130
    move v10, v9

    .line 131
    :cond_1
    if-nez v10, :cond_2

    .line 132
    .line 133
    invoke-virtual {v1}, Lhsn;->f()Lovu;

    .line 134
    .line 135
    .line 136
    move-result-object v8

    .line 137
    :cond_2
    move-object v14, v8

    .line 138
    invoke-interface {v2}, Lhwf;->t()Landroid/content/Context;

    .line 139
    .line 140
    .line 141
    move-result-object v11

    .line 142
    invoke-virtual {v1}, Lhsn;->g()Lrco;

    .line 143
    .line 144
    .line 145
    move-result-object v13

    .line 146
    if-eqz v10, :cond_3

    .line 147
    .line 148
    sget-object v2, Lxrt;->b:Lxrt;

    .line 149
    .line 150
    goto :goto_0

    .line 151
    :cond_3
    invoke-virtual {v1, v14}, Lhsn;->h(Lovu;)Lxrt;

    .line 152
    .line 153
    .line 154
    move-result-object v2

    .line 155
    :goto_0
    move-object v15, v2

    .line 156
    iget-boolean v2, v1, Lhsn;->P:Z

    .line 157
    .line 158
    iget-boolean v4, v1, Lhsn;->O:Z

    .line 159
    .line 160
    invoke-virtual {v1}, Lhsn;->a()Landroid/view/View;

    .line 161
    .line 162
    .line 163
    move-result-object v20

    .line 164
    new-instance v5, Lhiz;

    .line 165
    .line 166
    const/4 v6, 0x7

    .line 167
    invoke-direct {v5, v0, v6}, Lhiz;-><init>(Ljava/lang/Object;I)V

    .line 168
    .line 169
    .line 170
    const/16 v16, 0x1

    .line 171
    .line 172
    const/16 v19, 0x1

    .line 173
    .line 174
    move/from16 v17, v2

    .line 175
    .line 176
    move/from16 v21, v3

    .line 177
    .line 178
    move/from16 v18, v4

    .line 179
    .line 180
    move-object/from16 v22, v5

    .line 181
    .line 182
    invoke-static/range {v11 .. v22}, Lhqa;->e(Landroid/content/Context;ZLrco;Lovu;Lxrt;ZZZZLandroid/view/View;ILjava/util/function/Consumer;)Z

    .line 183
    .line 184
    .line 185
    move-result v0

    .line 186
    if-eqz v0, :cond_8

    .line 187
    .line 188
    if-eqz v12, :cond_8

    .line 189
    .line 190
    iget-object v0, v1, Lhsn;->J:Lhtf;

    .line 191
    .line 192
    iput-boolean v9, v0, Lhtf;->d:Z

    .line 193
    .line 194
    return-void

    .line 195
    :pswitch_3
    iget-object v0, v0, Lgzg;->a:Ljava/lang/Object;

    .line 196
    .line 197
    check-cast v0, Lhry;

    .line 198
    .line 199
    iget-object v0, v0, Lhry;->g:Lhsa;

    .line 200
    .line 201
    invoke-virtual {v0}, Lhsa;->k()V

    .line 202
    .line 203
    .line 204
    return-void

    .line 205
    :pswitch_4
    iget-object v0, v0, Lgzg;->a:Ljava/lang/Object;

    .line 206
    .line 207
    sget-object v1, Lhrz;->c:Lhrz;

    .line 208
    .line 209
    check-cast v0, Lhry;

    .line 210
    .line 211
    iget-object v2, v0, Lhry;->g:Lhsa;

    .line 212
    .line 213
    iput-object v1, v2, Lhsa;->n:Lhrz;

    .line 214
    .line 215
    invoke-virtual {v2}, Lhsa;->n()V

    .line 216
    .line 217
    .line 218
    invoke-virtual {v0, v10}, Lhry;->f(I)V

    .line 219
    .line 220
    .line 221
    invoke-static/range {p1 .. p1}, Lfhf;->bD(Landroid/view/View;)V

    .line 222
    .line 223
    .line 224
    iget-object v1, v2, Lhsa;->g:Lhry;

    .line 225
    .line 226
    invoke-virtual {v1, v7}, Lhry;->d(I)V

    .line 227
    .line 228
    .line 229
    invoke-virtual {v0, v6}, Lhry;->c(I)V

    .line 230
    .line 231
    .line 232
    return-void

    .line 233
    :pswitch_5
    iget-object v0, v0, Lgzg;->a:Ljava/lang/Object;

    .line 234
    .line 235
    check-cast v0, Lhre;

    .line 236
    .line 237
    iget-object v0, v0, Lhre;->u:Lhxx;

    .line 238
    .line 239
    check-cast v0, Landroid/widget/TextView;

    .line 240
    .line 241
    invoke-virtual {v0}, Landroid/widget/TextView;->callOnClick()Z

    .line 242
    .line 243
    .line 244
    return-void

    .line 245
    :pswitch_6
    iget-object v0, v0, Lgzg;->a:Ljava/lang/Object;

    .line 246
    .line 247
    check-cast v0, Lhre;

    .line 248
    .line 249
    invoke-virtual {v0}, Lhre;->H()V

    .line 250
    .line 251
    .line 252
    return-void

    .line 253
    :pswitch_7
    iget-object v0, v0, Lgzg;->a:Ljava/lang/Object;

    .line 254
    .line 255
    check-cast v0, Lhre;

    .line 256
    .line 257
    invoke-virtual {v0}, Lhre;->H()V

    .line 258
    .line 259
    .line 260
    return-void

    .line 261
    :pswitch_8
    move-object/from16 v1, p1

    .line 262
    .line 263
    check-cast v1, Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;

    .line 264
    .line 265
    invoke-virtual {v1}, Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;->toggle()V

    .line 266
    .line 267
    .line 268
    iget-object v0, v0, Lgzg;->a:Ljava/lang/Object;

    .line 269
    .line 270
    check-cast v0, Lhre;

    .line 271
    .line 272
    iget-object v5, v0, Lhre;->y:Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;

    .line 273
    .line 274
    iget-boolean v6, v5, Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;->a:Z

    .line 275
    .line 276
    if-eqz v6, :cond_4

    .line 277
    .line 278
    invoke-virtual {v5, v10}, Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;->setChecked(Z)V

    .line 279
    .line 280
    .line 281
    :cond_4
    iget-boolean v1, v1, Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;->a:Z

    .line 282
    .line 283
    if-eqz v1, :cond_8

    .line 284
    .line 285
    iget-object v0, v0, Lhre;->E:Lhrf;

    .line 286
    .line 287
    iget-object v1, v0, Lhrf;->u:Lhsa;

    .line 288
    .line 289
    invoke-virtual {v1, v4}, Lhsa;->v(I)V

    .line 290
    .line 291
    .line 292
    iget-object v0, v0, Lhrf;->d:Landroid/content/Context;

    .line 293
    .line 294
    invoke-static {v0, v10, v3}, Lkwf;->x(Landroid/content/Context;ZLjava/lang/String;)Llsl;

    .line 295
    .line 296
    .line 297
    move-result-object v1

    .line 298
    iput-object v2, v1, Llsl;->d:Ljava/lang/String;

    .line 299
    .line 300
    invoke-static {v0, v1}, Lkwf;->z(Landroid/content/Context;Llsl;)V

    .line 301
    .line 302
    .line 303
    return-void

    .line 304
    :pswitch_9
    move-object/from16 v1, p1

    .line 305
    .line 306
    check-cast v1, Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;

    .line 307
    .line 308
    invoke-virtual {v1}, Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;->toggle()V

    .line 309
    .line 310
    .line 311
    iget-object v0, v0, Lgzg;->a:Ljava/lang/Object;

    .line 312
    .line 313
    check-cast v0, Lhre;

    .line 314
    .line 315
    iget-object v2, v0, Lhre;->z:Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;

    .line 316
    .line 317
    iget-boolean v3, v2, Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;->a:Z

    .line 318
    .line 319
    if-eqz v3, :cond_5

    .line 320
    .line 321
    invoke-virtual {v2, v10}, Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;->setChecked(Z)V

    .line 322
    .line 323
    .line 324
    :cond_5
    iget-boolean v1, v1, Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;->a:Z

    .line 325
    .line 326
    if-eqz v1, :cond_8

    .line 327
    .line 328
    iget-object v0, v0, Lhre;->E:Lhrf;

    .line 329
    .line 330
    iget-object v1, v0, Lhrf;->u:Lhsa;

    .line 331
    .line 332
    invoke-virtual {v1, v5}, Lhsa;->v(I)V

    .line 333
    .line 334
    .line 335
    iget-object v0, v0, Lhrf;->d:Landroid/content/Context;

    .line 336
    .line 337
    const v1, 0x7f1411df

    .line 338
    .line 339
    .line 340
    const/4 v2, -0x1

    .line 341
    const-string v3, "thumb_up_toast"

    .line 342
    .line 343
    invoke-static {v0, v3, v1, v2, v8}, Lhqd;->b(Landroid/content/Context;Ljava/lang/String;IILandroid/view/View$OnClickListener;)V

    .line 344
    .line 345
    .line 346
    return-void

    .line 347
    :pswitch_a
    iget-object v0, v0, Lgzg;->a:Ljava/lang/Object;

    .line 348
    .line 349
    sget-object v1, Lhrz;->b:Lhrz;

    .line 350
    .line 351
    check-cast v0, Lhsl;

    .line 352
    .line 353
    iget-object v0, v0, Lhsl;->e:Ljava/lang/Object;

    .line 354
    .line 355
    check-cast v0, Lhrf;

    .line 356
    .line 357
    iget-object v0, v0, Lhrf;->u:Lhsa;

    .line 358
    .line 359
    iput-object v1, v0, Lhsa;->n:Lhrz;

    .line 360
    .line 361
    invoke-virtual {v0}, Lhsa;->n()V

    .line 362
    .line 363
    .line 364
    invoke-virtual {v0}, Lhsa;->q()Z

    .line 365
    .line 366
    .line 367
    return-void

    .line 368
    :pswitch_b
    iget-object v0, v0, Lgzg;->a:Ljava/lang/Object;

    .line 369
    .line 370
    check-cast v0, Lhpy;

    .line 371
    .line 372
    iget-object v0, v0, Lhpy;->h:Lhpz;

    .line 373
    .line 374
    invoke-virtual {v0}, Lhpz;->b()V

    .line 375
    .line 376
    .line 377
    return-void

    .line 378
    :pswitch_c
    iget-object v0, v0, Lgzg;->a:Ljava/lang/Object;

    .line 379
    .line 380
    check-cast v0, Lhpy;

    .line 381
    .line 382
    iget-object v0, v0, Lhpy;->h:Lhpz;

    .line 383
    .line 384
    iget v1, v0, Lhpz;->q:I

    .line 385
    .line 386
    if-ne v1, v9, :cond_8

    .line 387
    .line 388
    iget-object v1, v0, Lhpz;->o:Lrco;

    .line 389
    .line 390
    invoke-static {v1}, Lrco;->r(Lrco;)Lrcm;

    .line 391
    .line 392
    .line 393
    move-result-object v1

    .line 394
    sget-object v2, Lxtw;->o:Lxtw;

    .line 395
    .line 396
    iput-object v2, v1, Lrcm;->a:Lxtw;

    .line 397
    .line 398
    invoke-virtual {v1}, Lrcm;->a()Lrco;

    .line 399
    .line 400
    .line 401
    move-result-object v1

    .line 402
    iput-object v1, v0, Lhpz;->o:Lrco;

    .line 403
    .line 404
    invoke-virtual {v0}, Lhpz;->a()V

    .line 405
    .line 406
    .line 407
    return-void

    .line 408
    :pswitch_d
    iget-object v0, v0, Lgzg;->a:Ljava/lang/Object;

    .line 409
    .line 410
    check-cast v0, Lhpx;

    .line 411
    .line 412
    iget-object v0, v0, Lhpx;->d:Lhpz;

    .line 413
    .line 414
    invoke-virtual {v0}, Lhpz;->d()V

    .line 415
    .line 416
    .line 417
    invoke-static/range {p1 .. p1}, Lfhf;->bD(Landroid/view/View;)V

    .line 418
    .line 419
    .line 420
    return-void

    .line 421
    :pswitch_e
    iget-object v0, v0, Lgzg;->a:Ljava/lang/Object;

    .line 422
    .line 423
    check-cast v0, Lhoj;

    .line 424
    .line 425
    iget-boolean v1, v0, Lhoj;->i:Z

    .line 426
    .line 427
    if-eqz v1, :cond_6

    .line 428
    .line 429
    iget-object v1, v0, Lhoj;->j:Lnrb;

    .line 430
    .line 431
    iget-object v1, v1, Lnrb;->a:Ljava/lang/Object;

    .line 432
    .line 433
    check-cast v1, Lhnu;

    .line 434
    .line 435
    iget-object v1, v1, Lhnu;->c:Lpop;

    .line 436
    .line 437
    if-eqz v1, :cond_6

    .line 438
    .line 439
    invoke-virtual {v1, v5, v10}, Lpop;->i(IZ)V

    .line 440
    .line 441
    .line 442
    :cond_6
    invoke-virtual {v0}, Lhoj;->l()V

    .line 443
    .line 444
    .line 445
    goto :goto_1

    .line 446
    :pswitch_f
    iget-object v0, v0, Lgzg;->a:Ljava/lang/Object;

    .line 447
    .line 448
    check-cast v0, Ljava/lang/String;

    .line 449
    .line 450
    invoke-static {v0, v9, v9}, Loyh;->a(Ljava/lang/String;ZZ)V

    .line 451
    .line 452
    .line 453
    goto :goto_1

    .line 454
    :pswitch_10
    sget-object v1, Lhfb;->b:Lxhg;

    .line 455
    .line 456
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 457
    .line 458
    .line 459
    move-result-object v1

    .line 460
    check-cast v1, Lxhd;

    .line 461
    .line 462
    const/16 v2, 0x55

    .line 463
    .line 464
    const-string v3, "RewriteErrorHelper.java"

    .line 465
    .line 466
    const-string v4, "com/google/android/apps/inputmethod/libs/genaivoice/rewrite/RewriteErrorHelper$2"

    .line 467
    .line 468
    const-string v5, "onClick"

    .line 469
    .line 470
    invoke-interface {v1, v4, v5, v2, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 471
    .line 472
    .line 473
    move-result-object v1

    .line 474
    check-cast v1, Lxhd;

    .line 475
    .line 476
    const-string v2, "Writing Tools unsupported style tooltip clicked: opening learning center [SDG]"

    .line 477
    .line 478
    invoke-interface {v1, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 479
    .line 480
    .line 481
    iget-object v0, v0, Lgzg;->a:Ljava/lang/Object;

    .line 482
    .line 483
    sget-object v1, Lhfz;->a:Lhfz;

    .line 484
    .line 485
    invoke-interface {v0, v1}, Lhfm;->a(Lhfz;)V

    .line 486
    .line 487
    .line 488
    const-string v0, "unsupported_rewrite_type_tooltip"

    .line 489
    .line 490
    invoke-static {v0, v10, v9}, Loyh;->a(Ljava/lang/String;ZZ)V

    .line 491
    .line 492
    .line 493
    goto :goto_1

    .line 494
    :pswitch_11
    iget-object v0, v0, Lgzg;->a:Ljava/lang/Object;

    .line 495
    .line 496
    check-cast v0, Lgzr;

    .line 497
    .line 498
    iget-object v1, v0, Lgzr;->g:Lpnq;

    .line 499
    .line 500
    invoke-interface {v1}, Lpnq;->dB()Lmrd;

    .line 501
    .line 502
    .line 503
    move-result-object v2

    .line 504
    invoke-interface {v2}, Lmrd;->v()Z

    .line 505
    .line 506
    .line 507
    move-result v2

    .line 508
    if-eqz v2, :cond_7

    .line 509
    .line 510
    sget-object v2, Lgzr;->c:Lojj;

    .line 511
    .line 512
    invoke-interface {v1, v2}, Lpnq;->O(Lojj;)V

    .line 513
    .line 514
    .line 515
    :cond_7
    invoke-virtual {v0}, Lgzr;->a()V

    .line 516
    .line 517
    .line 518
    sget-object v0, Lgzr;->d:Lojj;

    .line 519
    .line 520
    invoke-interface {v1, v0}, Lpnq;->O(Lojj;)V

    .line 521
    .line 522
    .line 523
    goto :goto_1

    .line 524
    :pswitch_12
    iget-object v0, v0, Lgzg;->a:Ljava/lang/Object;

    .line 525
    .line 526
    check-cast v0, Lcom/google/android/apps/inputmethod/libs/expression/imagefeedback/ui/ImageFeedbackTypeSelectorView;

    .line 527
    .line 528
    iget-object v0, v0, Lcom/google/android/apps/inputmethod/libs/expression/imagefeedback/ui/ImageFeedbackTypeSelectorView;->c:Lgxh;

    .line 529
    .line 530
    if-eqz v0, :cond_8

    .line 531
    .line 532
    sget-object v1, Lgxe;->a:Lgxe;

    .line 533
    .line 534
    invoke-interface {v0, v1}, Lgxh;->a(Lgxe;)V

    .line 535
    .line 536
    .line 537
    goto :goto_1

    .line 538
    :pswitch_13
    new-instance v1, Lqey;

    .line 539
    .line 540
    sget-object v2, Lqge;->b:Lqge;

    .line 541
    .line 542
    const v3, 0x7fffffff

    .line 543
    .line 544
    .line 545
    const/16 v4, -0x2714

    .line 546
    .line 547
    invoke-direct {v1, v4, v8, v2, v3}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 548
    .line 549
    .line 550
    invoke-static {v1}, Lojj;->d(Lqey;)Lojj;

    .line 551
    .line 552
    .line 553
    move-result-object v1

    .line 554
    iget-object v0, v0, Lgzg;->a:Ljava/lang/Object;

    .line 555
    .line 556
    invoke-interface {v0, v1}, Lpnq;->O(Lojj;)V

    .line 557
    .line 558
    .line 559
    :cond_8
    :goto_1
    return-void

    .line 560
    nop

    .line 561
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
