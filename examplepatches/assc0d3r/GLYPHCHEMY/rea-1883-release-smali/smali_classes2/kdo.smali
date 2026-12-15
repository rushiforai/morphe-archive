.class public final synthetic Lkdo;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Z

.field public final synthetic b:Ljava/lang/Object;

.field public final synthetic c:Ljava/lang/Object;

.field public final synthetic d:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Lhtt;Landroid/support/v7/widget/RecyclerView;Landroid/support/v7/widget/LinearLayoutManager;ZI)V
    .locals 0

    .line 1
    iput p5, p0, Lkdo;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lkdo;->d:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Lkdo;->b:Ljava/lang/Object;

    .line 9
    .line 10
    iput-object p3, p0, Lkdo;->c:Ljava/lang/Object;

    .line 11
    .line 12
    iput-boolean p4, p0, Lkdo;->a:Z

    .line 13
    .line 14
    return-void
.end method

.method public synthetic constructor <init>(Ljava/util/List;Lnoi;ZLjava/util/List;I)V
    .locals 0

    .line 15
    iput p5, p0, Lkdo;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lkdo;->b:Ljava/lang/Object;

    iput-object p2, p0, Lkdo;->c:Ljava/lang/Object;

    iput-boolean p3, p0, Lkdo;->a:Z

    iput-object p4, p0, Lkdo;->d:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Lpaq;Ljava/util/List;Lozm;ZI)V
    .locals 0

    .line 16
    iput p5, p0, Lkdo;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lkdo;->b:Ljava/lang/Object;

    iput-object p2, p0, Lkdo;->d:Ljava/lang/Object;

    iput-object p3, p0, Lkdo;->c:Ljava/lang/Object;

    iput-boolean p4, p0, Lkdo;->a:Z

    return-void
.end method

.method public synthetic constructor <init>(Lsqt;ZLsqe;Lvgb;I)V
    .locals 0

    .line 17
    iput p5, p0, Lkdo;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lkdo;->d:Ljava/lang/Object;

    iput-boolean p2, p0, Lkdo;->a:Z

    iput-object p3, p0, Lkdo;->b:Ljava/lang/Object;

    iput-object p4, p0, Lkdo;->c:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final run()V
    .locals 20

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget v1, v0, Lkdo;->$cid:I

    .line 4
    .line 5
    if-eqz v1, :cond_17

    .line 6
    .line 7
    const/16 v2, 0x9

    .line 8
    .line 9
    const/4 v3, 0x2

    .line 10
    const/4 v4, 0x1

    .line 11
    if-eq v1, v4, :cond_5

    .line 12
    .line 13
    if-eq v1, v3, :cond_4

    .line 14
    .line 15
    iget-object v1, v0, Lkdo;->d:Ljava/lang/Object;

    .line 16
    .line 17
    move-object v3, v1

    .line 18
    check-cast v3, Lsqt;

    .line 19
    .line 20
    iget-object v5, v3, Lsqt;->i:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 21
    .line 22
    const-string v6, "startListening$<anonymous>"

    .line 23
    .line 24
    const-string v7, "com/google/android/libraries/inputmethod/voice/smartdictation/service/dictation/MicrophoneInputStreamWrapperImpl"

    .line 25
    .line 26
    const-string v8, "MicrophoneInputStreamWrapperImpl.kt"

    .line 27
    .line 28
    if-eqz v5, :cond_0

    .line 29
    .line 30
    invoke-virtual {v5}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 31
    .line 32
    .line 33
    move-result v5

    .line 34
    if-eq v5, v4, :cond_3

    .line 35
    .line 36
    :cond_0
    iget-object v4, v3, Lsqt;->g:Ljava/io/InputStream;

    .line 37
    .line 38
    if-eqz v4, :cond_3

    .line 39
    .line 40
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 41
    .line 42
    .line 43
    move-result-wide v4

    .line 44
    iput-wide v4, v3, Lsqt;->l:J

    .line 45
    .line 46
    iget-wide v4, v3, Lsqt;->k:J

    .line 47
    .line 48
    const-wide/16 v9, 0x0

    .line 49
    .line 50
    cmp-long v4, v4, v9

    .line 51
    .line 52
    if-lez v4, :cond_1

    .line 53
    .line 54
    iget-object v4, v3, Lsqt;->d:Lqhw;

    .line 55
    .line 56
    sget-object v5, Ltez;->s:Ltez;

    .line 57
    .line 58
    iget-wide v9, v3, Lsqt;->l:J

    .line 59
    .line 60
    iget-wide v11, v3, Lsqt;->k:J

    .line 61
    .line 62
    sub-long/2addr v9, v11

    .line 63
    invoke-interface {v4, v5, v9, v10}, Lqhw;->p(Lqif;J)V

    .line 64
    .line 65
    .line 66
    :cond_1
    iget-boolean v4, v0, Lkdo;->a:Z

    .line 67
    .line 68
    sget-object v5, Lsqt;->a:Lxhg;

    .line 69
    .line 70
    invoke-virtual {v5}, Lxgw;->b()Lxhu;

    .line 71
    .line 72
    .line 73
    move-result-object v9

    .line 74
    const/16 v10, 0x7c

    .line 75
    .line 76
    invoke-interface {v9, v7, v6, v10, v8}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 77
    .line 78
    .line 79
    move-result-object v9

    .line 80
    check-cast v9, Lxhd;

    .line 81
    .line 82
    iget-object v10, v3, Lsqt;->h:Ljava/lang/String;

    .line 83
    .line 84
    const-string v11, "Audio focus granted callback triggered for session %s [SD]"

    .line 85
    .line 86
    invoke-interface {v9, v11, v10}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 87
    .line 88
    .line 89
    if-eqz v4, :cond_2

    .line 90
    .line 91
    invoke-virtual {v5}, Lxgw;->b()Lxhu;

    .line 92
    .line 93
    .line 94
    move-result-object v1

    .line 95
    const/16 v2, 0x81

    .line 96
    .line 97
    invoke-interface {v1, v7, v6, v2, v8}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 98
    .line 99
    .line 100
    move-result-object v1

    .line 101
    check-cast v1, Lxhd;

    .line 102
    .line 103
    const-string v2, "Suppressing beep sound for fallback [SD]"

    .line 104
    .line 105
    invoke-interface {v1, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 106
    .line 107
    .line 108
    goto :goto_0

    .line 109
    :cond_2
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 110
    .line 111
    .line 112
    move-result-object v4

    .line 113
    iget-object v4, v4, Lnqa;->c:Lycf;

    .line 114
    .line 115
    new-instance v5, Lsbh;

    .line 116
    .line 117
    invoke-direct {v5, v1, v2}, Lsbh;-><init>(Ljava/lang/Object;I)V

    .line 118
    .line 119
    .line 120
    invoke-interface {v4, v5}, Lycf;->execute(Ljava/lang/Runnable;)V

    .line 121
    .line 122
    .line 123
    :goto_0
    iget-object v1, v0, Lkdo;->c:Ljava/lang/Object;

    .line 124
    .line 125
    iget-object v0, v0, Lkdo;->b:Ljava/lang/Object;

    .line 126
    .line 127
    iget-object v2, v3, Lsqt;->c:Ljava/util/concurrent/Executor;

    .line 128
    .line 129
    new-instance v4, Lsqq;

    .line 130
    .line 131
    check-cast v0, Lsqe;

    .line 132
    .line 133
    check-cast v1, Lvgb;

    .line 134
    .line 135
    invoke-direct {v4, v3, v0, v1}, Lsqq;-><init>(Lsqt;Lsqe;Lvgb;)V

    .line 136
    .line 137
    .line 138
    invoke-interface {v2, v4}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 139
    .line 140
    .line 141
    return-void

    .line 142
    :cond_3
    sget-object v0, Lsqt;->a:Lxhg;

    .line 143
    .line 144
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 145
    .line 146
    .line 147
    move-result-object v0

    .line 148
    const/16 v1, 0x70

    .line 149
    .line 150
    invoke-interface {v0, v7, v6, v1, v8}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 151
    .line 152
    .line 153
    move-result-object v0

    .line 154
    check-cast v0, Lxhd;

    .line 155
    .line 156
    const-string v1, "Audio focus granted but session already stopped [SD]"

    .line 157
    .line 158
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 159
    .line 160
    .line 161
    return-void

    .line 162
    :cond_4
    iget-boolean v1, v0, Lkdo;->a:Z

    .line 163
    .line 164
    iget-object v2, v0, Lkdo;->c:Ljava/lang/Object;

    .line 165
    .line 166
    iget-object v3, v0, Lkdo;->d:Ljava/lang/Object;

    .line 167
    .line 168
    iget-object v0, v0, Lkdo;->b:Ljava/lang/Object;

    .line 169
    .line 170
    check-cast v0, Lpaq;

    .line 171
    .line 172
    iget-object v0, v0, Lpaq;->a:Lpac;

    .line 173
    .line 174
    check-cast v2, Lozm;

    .line 175
    .line 176
    invoke-interface {v0, v3, v2, v1}, Lpac;->a(Ljava/util/List;Lozm;Z)V

    .line 177
    .line 178
    .line 179
    return-void

    .line 180
    :cond_5
    iget-object v1, v0, Lkdo;->b:Ljava/lang/Object;

    .line 181
    .line 182
    move-object v5, v1

    .line 183
    check-cast v5, Landroid/support/v7/widget/RecyclerView;

    .line 184
    .line 185
    iget-object v6, v5, Landroid/support/v7/widget/RecyclerView;->k:Ljx;

    .line 186
    .line 187
    iget-object v7, v0, Lkdo;->d:Ljava/lang/Object;

    .line 188
    .line 189
    if-ne v6, v7, :cond_19

    .line 190
    .line 191
    sget-object v6, Lhwk;->an:Lomh;

    .line 192
    .line 193
    invoke-interface {v6}, Lomh;->g()Ljava/lang/Object;

    .line 194
    .line 195
    .line 196
    move-result-object v8

    .line 197
    check-cast v8, Ljava/lang/Boolean;

    .line 198
    .line 199
    invoke-virtual {v8}, Ljava/lang/Boolean;->booleanValue()Z

    .line 200
    .line 201
    .line 202
    move-result v8

    .line 203
    if-eqz v8, :cond_7

    .line 204
    .line 205
    move-object v8, v7

    .line 206
    check-cast v8, Lhtt;

    .line 207
    .line 208
    iget-boolean v8, v8, Lhtt;->j:Z

    .line 209
    .line 210
    if-eq v4, v8, :cond_6

    .line 211
    .line 212
    const/high16 v8, 0x3f000000    # 0.5f

    .line 213
    .line 214
    goto :goto_1

    .line 215
    :cond_6
    const/high16 v8, 0x3f800000    # 1.0f

    .line 216
    .line 217
    :goto_1
    invoke-virtual {v5, v8}, Landroid/support/v7/widget/RecyclerView;->setAlpha(F)V

    .line 218
    .line 219
    .line 220
    :cond_7
    iget-object v8, v0, Lkdo;->c:Ljava/lang/Object;

    .line 221
    .line 222
    move-object v9, v7

    .line 223
    check-cast v9, Lhtt;

    .line 224
    .line 225
    iget-boolean v10, v9, Lhtt;->t:Z

    .line 226
    .line 227
    if-eqz v10, :cond_16

    .line 228
    .line 229
    iget-boolean v10, v9, Lhtt;->s:Z

    .line 230
    .line 231
    if-nez v10, :cond_16

    .line 232
    .line 233
    check-cast v8, Landroid/support/v7/widget/LinearLayoutManager;

    .line 234
    .line 235
    invoke-virtual {v8}, Landroid/support/v7/widget/LinearLayoutManager;->P()I

    .line 236
    .line 237
    .line 238
    move-result v10

    .line 239
    invoke-virtual {v8}, Landroid/support/v7/widget/LinearLayoutManager;->R()I

    .line 240
    .line 241
    .line 242
    move-result v8

    .line 243
    invoke-virtual {v9}, Lhtt;->W()Z

    .line 244
    .line 245
    .line 246
    move-result v11

    .line 247
    if-eqz v11, :cond_8

    .line 248
    .line 249
    invoke-interface {v6}, Lomh;->g()Ljava/lang/Object;

    .line 250
    .line 251
    .line 252
    move-result-object v11

    .line 253
    check-cast v11, Ljava/lang/Boolean;

    .line 254
    .line 255
    invoke-virtual {v11}, Ljava/lang/Boolean;->booleanValue()Z

    .line 256
    .line 257
    .line 258
    move-result v11

    .line 259
    if-eqz v11, :cond_8

    .line 260
    .line 261
    move v11, v4

    .line 262
    goto :goto_2

    .line 263
    :cond_8
    const/4 v11, 0x0

    .line 264
    :goto_2
    invoke-virtual {v5}, Landroid/support/v7/widget/RecyclerView;->getContext()Landroid/content/Context;

    .line 265
    .line 266
    .line 267
    move-result-object v13

    .line 268
    invoke-virtual {v13}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 269
    .line 270
    .line 271
    move-result-object v13

    .line 272
    invoke-virtual {v13}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    .line 273
    .line 274
    .line 275
    move-result-object v13

    .line 276
    iget v13, v13, Landroid/util/DisplayMetrics;->density:F

    .line 277
    .line 278
    invoke-interface {v6}, Lomh;->g()Ljava/lang/Object;

    .line 279
    .line 280
    .line 281
    move-result-object v14

    .line 282
    check-cast v14, Ljava/lang/Boolean;

    .line 283
    .line 284
    invoke-virtual {v14}, Ljava/lang/Boolean;->booleanValue()Z

    .line 285
    .line 286
    .line 287
    move-result v14

    .line 288
    move/from16 v16, v13

    .line 289
    .line 290
    const/4 v15, 0x0

    .line 291
    const-wide/16 v12, 0x5dc

    .line 292
    .line 293
    move/from16 v17, v15

    .line 294
    .line 295
    const-string v15, "translationY"

    .line 296
    .line 297
    const/16 v18, 0x0

    .line 298
    .line 299
    if-eqz v14, :cond_c

    .line 300
    .line 301
    move-object v14, v1

    .line 302
    check-cast v14, Landroid/view/View;

    .line 303
    .line 304
    const v2, 0x7f0b045c

    .line 305
    .line 306
    .line 307
    invoke-static {v14, v2}, Ltrw;->f(Landroid/view/View;I)Landroid/view/View;

    .line 308
    .line 309
    .line 310
    move-result-object v2

    .line 311
    if-eqz v2, :cond_b

    .line 312
    .line 313
    sget-object v14, Lhwk;->am:Lomh;

    .line 314
    .line 315
    invoke-interface {v14}, Lomh;->g()Ljava/lang/Object;

    .line 316
    .line 317
    .line 318
    move-result-object v14

    .line 319
    check-cast v14, Ljava/lang/Boolean;

    .line 320
    .line 321
    invoke-virtual {v14}, Ljava/lang/Boolean;->booleanValue()Z

    .line 322
    .line 323
    .line 324
    move-result v14

    .line 325
    if-eqz v14, :cond_a

    .line 326
    .line 327
    sget-object v14, Lhqs;->a:Landroid/animation/TimeInterpolator;

    .line 328
    .line 329
    const v14, 0x7f0b2a22

    .line 330
    .line 331
    .line 332
    invoke-virtual {v2, v14}, Landroid/view/View;->getTag(I)Ljava/lang/Object;

    .line 333
    .line 334
    .line 335
    move-result-object v14

    .line 336
    move/from16 v19, v4

    .line 337
    .line 338
    instance-of v4, v14, Ljava/lang/Integer;

    .line 339
    .line 340
    if-eqz v4, :cond_9

    .line 341
    .line 342
    check-cast v14, Ljava/lang/Integer;

    .line 343
    .line 344
    invoke-virtual {v14}, Ljava/lang/Integer;->intValue()I

    .line 345
    .line 346
    .line 347
    move-result v2

    .line 348
    goto :goto_3

    .line 349
    :cond_9
    invoke-virtual {v2}, Landroid/view/View;->getHeight()I

    .line 350
    .line 351
    .line 352
    move-result v2

    .line 353
    :goto_3
    const/high16 v4, 0x420c0000    # 35.0f

    .line 354
    .line 355
    mul-float v4, v4, v16

    .line 356
    .line 357
    neg-int v2, v2

    .line 358
    int-to-float v2, v2

    .line 359
    add-float/2addr v2, v4

    .line 360
    float-to-int v2, v2

    .line 361
    goto :goto_4

    .line 362
    :cond_a
    move/from16 v19, v4

    .line 363
    .line 364
    move/from16 v2, v17

    .line 365
    .line 366
    :goto_4
    int-to-float v2, v2

    .line 367
    new-array v3, v3, [F

    .line 368
    .line 369
    aput v2, v3, v17

    .line 370
    .line 371
    aput v18, v3, v19

    .line 372
    .line 373
    invoke-static {v1, v15, v3}, Landroid/animation/ObjectAnimator;->ofFloat(Ljava/lang/Object;Ljava/lang/String;[F)Landroid/animation/ObjectAnimator;

    .line 374
    .line 375
    .line 376
    move-result-object v1

    .line 377
    invoke-virtual {v1, v12, v13}, Landroid/animation/ObjectAnimator;->setDuration(J)Landroid/animation/ObjectAnimator;

    .line 378
    .line 379
    .line 380
    sget-object v2, Lhqs;->a:Landroid/animation/TimeInterpolator;

    .line 381
    .line 382
    invoke-virtual {v1, v2}, Landroid/animation/ObjectAnimator;->setInterpolator(Landroid/animation/TimeInterpolator;)V

    .line 383
    .line 384
    .line 385
    invoke-virtual {v1}, Landroid/animation/ObjectAnimator;->start()V

    .line 386
    .line 387
    .line 388
    new-instance v2, Lhto;

    .line 389
    .line 390
    invoke-direct {v2, v9}, Lhto;-><init>(Lhtt;)V

    .line 391
    .line 392
    .line 393
    invoke-virtual {v1, v2}, Landroid/animation/ObjectAnimator;->addListener(Landroid/animation/Animator$AnimatorListener;)V

    .line 394
    .line 395
    .line 396
    goto :goto_5

    .line 397
    :cond_b
    move/from16 v19, v4

    .line 398
    .line 399
    goto :goto_5

    .line 400
    :cond_c
    move/from16 v19, v4

    .line 401
    .line 402
    const/high16 v2, -0x3e000000    # -32.0f

    .line 403
    .line 404
    mul-float v2, v2, v16

    .line 405
    .line 406
    float-to-int v2, v2

    .line 407
    int-to-float v2, v2

    .line 408
    new-array v3, v3, [F

    .line 409
    .line 410
    aput v2, v3, v17

    .line 411
    .line 412
    aput v18, v3, v19

    .line 413
    .line 414
    invoke-static {v1, v15, v3}, Landroid/animation/ObjectAnimator;->ofFloat(Ljava/lang/Object;Ljava/lang/String;[F)Landroid/animation/ObjectAnimator;

    .line 415
    .line 416
    .line 417
    move-result-object v1

    .line 418
    const-wide/16 v2, 0x46

    .line 419
    .line 420
    invoke-virtual {v1, v2, v3}, Landroid/animation/ObjectAnimator;->setStartDelay(J)V

    .line 421
    .line 422
    .line 423
    const-wide/16 v2, 0x1f4

    .line 424
    .line 425
    invoke-virtual {v1, v2, v3}, Landroid/animation/ObjectAnimator;->setDuration(J)Landroid/animation/ObjectAnimator;

    .line 426
    .line 427
    .line 428
    invoke-virtual {v1}, Landroid/animation/ObjectAnimator;->start()V

    .line 429
    .line 430
    .line 431
    :goto_5
    if-gt v10, v8, :cond_10

    .line 432
    .line 433
    invoke-virtual {v5, v10}, Landroid/support/v7/widget/RecyclerView;->im(I)Lku;

    .line 434
    .line 435
    .line 436
    move-result-object v1

    .line 437
    check-cast v1, Lhts;

    .line 438
    .line 439
    if-eqz v1, :cond_f

    .line 440
    .line 441
    iget-object v2, v9, Lhtt;->h:Ljava/util/Set;

    .line 442
    .line 443
    invoke-static {v10}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 444
    .line 445
    .line 446
    move-result-object v3

    .line 447
    invoke-interface {v2, v3}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 448
    .line 449
    .line 450
    move-result v2

    .line 451
    if-eqz v2, :cond_f

    .line 452
    .line 453
    if-nez v11, :cond_e

    .line 454
    .line 455
    iget-object v2, v1, Lhts;->a:Landroid/view/View;

    .line 456
    .line 457
    invoke-virtual {v9}, Lhtt;->z()I

    .line 458
    .line 459
    .line 460
    move-result v3

    .line 461
    if-ne v10, v3, :cond_d

    .line 462
    .line 463
    move/from16 v3, v19

    .line 464
    .line 465
    goto :goto_6

    .line 466
    :cond_d
    move/from16 v3, v17

    .line 467
    .line 468
    :goto_6
    invoke-virtual {v9, v2, v10, v3}, Lhtt;->I(Landroid/view/View;IZ)V

    .line 469
    .line 470
    .line 471
    :cond_e
    invoke-interface {v6}, Lomh;->g()Ljava/lang/Object;

    .line 472
    .line 473
    .line 474
    move-result-object v2

    .line 475
    check-cast v2, Ljava/lang/Boolean;

    .line 476
    .line 477
    invoke-virtual {v2}, Ljava/lang/Boolean;->booleanValue()Z

    .line 478
    .line 479
    .line 480
    move-result v2

    .line 481
    if-eqz v2, :cond_f

    .line 482
    .line 483
    iget-object v1, v1, Lhts;->t:Lhqx;

    .line 484
    .line 485
    move/from16 v2, v19

    .line 486
    .line 487
    invoke-virtual {v1, v2}, Lhqx;->a(Z)V

    .line 488
    .line 489
    .line 490
    goto :goto_7

    .line 491
    :cond_f
    move/from16 v2, v19

    .line 492
    .line 493
    :goto_7
    add-int/lit8 v10, v10, 0x1

    .line 494
    .line 495
    move/from16 v19, v2

    .line 496
    .line 497
    goto :goto_5

    .line 498
    :cond_10
    move/from16 v2, v19

    .line 499
    .line 500
    iput-boolean v2, v9, Lhtt;->s:Z

    .line 501
    .line 502
    if-eqz v11, :cond_11

    .line 503
    .line 504
    iget-object v1, v9, Lhtt;->h:Ljava/util/Set;

    .line 505
    .line 506
    invoke-interface {v1}, Ljava/util/Set;->isEmpty()Z

    .line 507
    .line 508
    .line 509
    move-result v1

    .line 510
    if-nez v1, :cond_12

    .line 511
    .line 512
    iput-boolean v2, v9, Lhtt;->p:Z

    .line 513
    .line 514
    new-instance v1, Lhrc;

    .line 515
    .line 516
    const/16 v3, 0x9

    .line 517
    .line 518
    invoke-direct {v1, v7, v3}, Lhrc;-><init>(Ljava/lang/Object;I)V

    .line 519
    .line 520
    .line 521
    invoke-virtual {v5, v1, v12, v13}, Landroid/support/v7/widget/RecyclerView;->postDelayed(Ljava/lang/Runnable;J)Z

    .line 522
    .line 523
    .line 524
    goto :goto_8

    .line 525
    :cond_11
    iget-object v1, v9, Lhtt;->h:Ljava/util/Set;

    .line 526
    .line 527
    invoke-interface {v1}, Ljava/util/Set;->isEmpty()Z

    .line 528
    .line 529
    .line 530
    move-result v1

    .line 531
    if-eqz v1, :cond_12

    .line 532
    .line 533
    invoke-virtual {v9, v5}, Lhtt;->K(Landroid/support/v7/widget/RecyclerView;)V

    .line 534
    .line 535
    .line 536
    :cond_12
    :goto_8
    iget-object v1, v9, Lhtt;->d:Landroid/view/View;

    .line 537
    .line 538
    const/4 v3, -0x1

    .line 539
    move/from16 v15, v17

    .line 540
    .line 541
    if-eqz v1, :cond_13

    .line 542
    .line 543
    invoke-virtual {v9, v1, v3, v15}, Lhtt;->I(Landroid/view/View;IZ)V

    .line 544
    .line 545
    .line 546
    :cond_13
    iget-object v1, v9, Lhtt;->e:Landroid/view/View;

    .line 547
    .line 548
    if-eqz v1, :cond_14

    .line 549
    .line 550
    invoke-virtual {v9, v1, v3, v15}, Lhtt;->I(Landroid/view/View;IZ)V

    .line 551
    .line 552
    .line 553
    :cond_14
    if-nez v11, :cond_19

    .line 554
    .line 555
    iget-boolean v1, v9, Lhtt;->t:Z

    .line 556
    .line 557
    if-eqz v1, :cond_15

    .line 558
    .line 559
    iget-boolean v1, v9, Lhtt;->s:Z

    .line 560
    .line 561
    if-nez v1, :cond_15

    .line 562
    .line 563
    move v4, v2

    .line 564
    goto :goto_9

    .line 565
    :cond_15
    move v4, v15

    .line 566
    :goto_9
    iget-boolean v0, v0, Lkdo;->a:Z

    .line 567
    .line 568
    if-eq v4, v0, :cond_19

    .line 569
    .line 570
    invoke-virtual {v9, v8}, Lhtt;->R(I)V

    .line 571
    .line 572
    .line 573
    goto :goto_a

    .line 574
    :cond_16
    check-cast v8, Landroid/support/v7/widget/LinearLayoutManager;

    .line 575
    .line 576
    invoke-virtual {v9, v8, v5}, Lhtt;->T(Landroid/support/v7/widget/LinearLayoutManager;Landroid/support/v7/widget/RecyclerView;)V

    .line 577
    .line 578
    .line 579
    goto :goto_a

    .line 580
    :cond_17
    iget-object v1, v0, Lkdo;->b:Ljava/lang/Object;

    .line 581
    .line 582
    invoke-static {v1}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 583
    .line 584
    .line 585
    move-result-object v1

    .line 586
    new-instance v2, Lkam;

    .line 587
    .line 588
    const/4 v3, 0x3

    .line 589
    invoke-direct {v2, v3}, Lkam;-><init>(I)V

    .line 590
    .line 591
    .line 592
    invoke-interface {v1, v2}, Lj$/util/stream/Stream;->anyMatch(Ljava/util/function/Predicate;)Z

    .line 593
    .line 594
    .line 595
    invoke-static {}, Ltli;->e()Z

    .line 596
    .line 597
    .line 598
    new-instance v1, Liec;

    .line 599
    .line 600
    const/16 v2, 0xe

    .line 601
    .line 602
    invoke-direct {v1, v2}, Liec;-><init>(I)V

    .line 603
    .line 604
    .line 605
    iget-object v2, v0, Lkdo;->c:Ljava/lang/Object;

    .line 606
    .line 607
    iget-boolean v3, v0, Lkdo;->a:Z

    .line 608
    .line 609
    iget-object v0, v0, Lkdo;->d:Ljava/lang/Object;

    .line 610
    .line 611
    new-instance v4, Lkdr;

    .line 612
    .line 613
    check-cast v2, Lnoi;

    .line 614
    .line 615
    invoke-direct {v4, v2, v0, v1, v3}, Lkdr;-><init>(Lnoi;Ljava/util/List;Ljava/util/function/Consumer;Z)V

    .line 616
    .line 617
    .line 618
    iput-object v4, v2, Lnoi;->b:Ljava/lang/Object;

    .line 619
    .line 620
    iget-object v0, v2, Lnoi;->b:Ljava/lang/Object;

    .line 621
    .line 622
    check-cast v0, Lndy;

    .line 623
    .line 624
    invoke-virtual {v0}, Lndy;->g()V

    .line 625
    .line 626
    .line 627
    sget-object v0, Lcom/google/android/apps/inputmethod/libs/swissarmyknife/QualityBugReportActivity;->q:Ljava/lang/ref/WeakReference;

    .line 628
    .line 629
    if-eqz v0, :cond_18

    .line 630
    .line 631
    invoke-virtual {v0}, Ljava/lang/ref/WeakReference;->get()Ljava/lang/Object;

    .line 632
    .line 633
    .line 634
    move-result-object v0

    .line 635
    check-cast v0, Landroid/app/Activity;

    .line 636
    .line 637
    instance-of v1, v0, Lcom/google/android/apps/inputmethod/libs/swissarmyknife/QualityBugReportActivity;

    .line 638
    .line 639
    if-eqz v1, :cond_18

    .line 640
    .line 641
    check-cast v0, Lcom/google/android/apps/inputmethod/libs/swissarmyknife/QualityBugReportActivity;

    .line 642
    .line 643
    invoke-virtual {v0}, Lcom/google/android/apps/inputmethod/libs/swissarmyknife/QualityBugReportActivity;->isFinishing()Z

    .line 644
    .line 645
    .line 646
    move-result v1

    .line 647
    if-nez v1, :cond_19

    .line 648
    .line 649
    invoke-virtual {v0}, Lcom/google/android/apps/inputmethod/libs/swissarmyknife/QualityBugReportActivity;->isDestroyed()Z

    .line 650
    .line 651
    .line 652
    move-result v1

    .line 653
    if-nez v1, :cond_19

    .line 654
    .line 655
    invoke-virtual {v0}, Lcom/google/android/apps/inputmethod/libs/swissarmyknife/QualityBugReportActivity;->t()V

    .line 656
    .line 657
    .line 658
    invoke-static {v0}, Lnoi;->e(Landroid/content/Context;)V

    .line 659
    .line 660
    .line 661
    goto :goto_a

    .line 662
    :cond_18
    invoke-static {}, Laakf;->l()Lpho;

    .line 663
    .line 664
    .line 665
    move-result-object v0

    .line 666
    if-eqz v0, :cond_19

    .line 667
    .line 668
    invoke-interface {v0}, Lpho;->a()Landroid/content/Context;

    .line 669
    .line 670
    .line 671
    move-result-object v0

    .line 672
    invoke-static {v0}, Lnoi;->e(Landroid/content/Context;)V

    .line 673
    .line 674
    .line 675
    :cond_19
    :goto_a
    return-void
.end method
