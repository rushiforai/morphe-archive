.class public final synthetic Lan;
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
    iput p2, p0, Lan;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lan;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method

.method public constructor <init>(Ljava/lang/Object;I[B)V
    .locals 0

    .line 9
    iput p2, p0, Lan;->$cid:I

    iput-object p1, p0, Lan;->a:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method


# virtual methods
.method public final run()V
    .locals 17

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget v1, v0, Lan;->$cid:I

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    const/4 v3, 0x2

    .line 7
    const/4 v4, 0x0

    .line 8
    const/4 v5, 0x1

    .line 9
    const/4 v6, 0x0

    .line 10
    packed-switch v1, :pswitch_data_0

    .line 11
    .line 12
    .line 13
    iget-object v1, v0, Lan;->a:Ljava/lang/Object;

    .line 14
    .line 15
    check-cast v1, Lmg;

    .line 16
    .line 17
    iget-object v2, v1, Lmg;->b:Lku;

    .line 18
    .line 19
    if-eqz v2, :cond_21

    .line 20
    .line 21
    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    .line 22
    .line 23
    .line 24
    move-result-wide v2

    .line 25
    iget-wide v7, v1, Lmg;->s:J

    .line 26
    .line 27
    const-wide/high16 v9, -0x8000000000000000L

    .line 28
    .line 29
    cmp-long v5, v7, v9

    .line 30
    .line 31
    if-nez v5, :cond_13

    .line 32
    .line 33
    const-wide/16 v7, 0x0

    .line 34
    .line 35
    goto/16 :goto_6

    .line 36
    .line 37
    :pswitch_0
    iget-object v0, v0, Lan;->a:Ljava/lang/Object;

    .line 38
    .line 39
    check-cast v0, Landroid/support/v7/widget/Toolbar;

    .line 40
    .line 41
    invoke-virtual {v0}, Landroid/support/v7/widget/Toolbar;->x()Z

    .line 42
    .line 43
    .line 44
    return-void

    .line 45
    :pswitch_1
    iget-object v0, v0, Lan;->a:Ljava/lang/Object;

    .line 46
    .line 47
    check-cast v0, Landroid/support/v7/widget/Toolbar;

    .line 48
    .line 49
    iget-object v1, v0, Landroid/support/v7/widget/Toolbar;->v:Ljava/util/ArrayList;

    .line 50
    .line 51
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 52
    .line 53
    .line 54
    move-result v2

    .line 55
    :goto_0
    if-ge v6, v2, :cond_0

    .line 56
    .line 57
    invoke-interface {v1, v6}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 58
    .line 59
    .line 60
    move-result-object v3

    .line 61
    check-cast v3, Landroid/view/MenuItem;

    .line 62
    .line 63
    invoke-virtual {v0}, Landroid/support/v7/widget/Toolbar;->f()Landroid/view/Menu;

    .line 64
    .line 65
    .line 66
    move-result-object v4

    .line 67
    invoke-interface {v3}, Landroid/view/MenuItem;->getItemId()I

    .line 68
    .line 69
    .line 70
    move-result v3

    .line 71
    invoke-interface {v4, v3}, Landroid/view/Menu;->removeItem(I)V

    .line 72
    .line 73
    .line 74
    add-int/lit8 v6, v6, 0x1

    .line 75
    .line 76
    goto :goto_0

    .line 77
    :cond_0
    invoke-virtual {v0}, Landroid/support/v7/widget/Toolbar;->f()Landroid/view/Menu;

    .line 78
    .line 79
    .line 80
    move-result-object v1

    .line 81
    invoke-virtual {v0}, Landroid/support/v7/widget/Toolbar;->i()Ljava/util/ArrayList;

    .line 82
    .line 83
    .line 84
    move-result-object v2

    .line 85
    iget-object v3, v0, Landroid/support/v7/widget/Toolbar;->C:Lluk;

    .line 86
    .line 87
    invoke-virtual {v0}, Landroid/support/v7/widget/Toolbar;->g()Landroid/view/MenuInflater;

    .line 88
    .line 89
    .line 90
    move-result-object v4

    .line 91
    invoke-virtual {v3, v1, v4}, Lluk;->m(Landroid/view/Menu;Landroid/view/MenuInflater;)V

    .line 92
    .line 93
    .line 94
    invoke-virtual {v0}, Landroid/support/v7/widget/Toolbar;->i()Ljava/util/ArrayList;

    .line 95
    .line 96
    .line 97
    move-result-object v1

    .line 98
    invoke-virtual {v1, v2}, Ljava/util/ArrayList;->removeAll(Ljava/util/Collection;)Z

    .line 99
    .line 100
    .line 101
    iput-object v1, v0, Landroid/support/v7/widget/Toolbar;->v:Ljava/util/ArrayList;

    .line 102
    .line 103
    return-void

    .line 104
    :pswitch_2
    iget-object v0, v0, Lan;->a:Ljava/lang/Object;

    .line 105
    .line 106
    check-cast v0, Landroid/support/v7/widget/Toolbar;

    .line 107
    .line 108
    invoke-virtual {v0}, Landroid/support/v7/widget/Toolbar;->j()V

    .line 109
    .line 110
    .line 111
    return-void

    .line 112
    :pswitch_3
    iget-object v0, v0, Lan;->a:Ljava/lang/Object;

    .line 113
    .line 114
    check-cast v0, Landroid/support/v7/widget/StaggeredGridLayoutManager;

    .line 115
    .line 116
    invoke-virtual {v0}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->Q()Z

    .line 117
    .line 118
    .line 119
    return-void

    .line 120
    :pswitch_4
    iget-object v0, v0, Lan;->a:Ljava/lang/Object;

    .line 121
    .line 122
    check-cast v0, Landroid/support/v7/widget/RecyclerView;

    .line 123
    .line 124
    iget-object v1, v0, Landroid/support/v7/widget/RecyclerView;->B:Lka;

    .line 125
    .line 126
    if-eqz v1, :cond_1

    .line 127
    .line 128
    invoke-virtual {v1}, Lka;->e()V

    .line 129
    .line 130
    .line 131
    :cond_1
    iput-boolean v6, v0, Landroid/support/v7/widget/RecyclerView;->O:Z

    .line 132
    .line 133
    return-void

    .line 134
    :pswitch_5
    iget-object v0, v0, Lan;->a:Ljava/lang/Object;

    .line 135
    .line 136
    check-cast v0, Landroid/support/v7/widget/RecyclerView;

    .line 137
    .line 138
    iput-boolean v6, v0, Landroid/support/v7/widget/RecyclerView;->q:Z

    .line 139
    .line 140
    return-void

    .line 141
    :pswitch_6
    iget-object v0, v0, Lan;->a:Ljava/lang/Object;

    .line 142
    .line 143
    check-cast v0, Ljm;

    .line 144
    .line 145
    iget-object v1, v0, Ljm;->e:Lis;

    .line 146
    .line 147
    if-eqz v1, :cond_21

    .line 148
    .line 149
    invoke-virtual {v1}, Lis;->isAttachedToWindow()Z

    .line 150
    .line 151
    .line 152
    move-result v1

    .line 153
    if-eqz v1, :cond_21

    .line 154
    .line 155
    iget-object v1, v0, Ljm;->e:Lis;

    .line 156
    .line 157
    invoke-virtual {v1}, Lis;->getCount()I

    .line 158
    .line 159
    .line 160
    move-result v1

    .line 161
    iget-object v2, v0, Ljm;->e:Lis;

    .line 162
    .line 163
    invoke-virtual {v2}, Lis;->getChildCount()I

    .line 164
    .line 165
    .line 166
    move-result v2

    .line 167
    if-le v1, v2, :cond_21

    .line 168
    .line 169
    iget-object v1, v0, Ljm;->e:Lis;

    .line 170
    .line 171
    invoke-virtual {v1}, Lis;->getChildCount()I

    .line 172
    .line 173
    .line 174
    iget-object v1, v0, Ljm;->p:Landroid/widget/PopupWindow;

    .line 175
    .line 176
    invoke-virtual {v1, v3}, Landroid/widget/PopupWindow;->setInputMethodMode(I)V

    .line 177
    .line 178
    .line 179
    invoke-virtual {v0}, Ljm;->s()V

    .line 180
    .line 181
    .line 182
    return-void

    .line 183
    :pswitch_7
    iget-object v0, v0, Lan;->a:Ljava/lang/Object;

    .line 184
    .line 185
    check-cast v0, Ljm;

    .line 186
    .line 187
    invoke-virtual {v0}, Ljm;->q()V

    .line 188
    .line 189
    .line 190
    return-void

    .line 191
    :pswitch_8
    iget-object v0, v0, Lan;->a:Ljava/lang/Object;

    .line 192
    .line 193
    check-cast v0, Liw;

    .line 194
    .line 195
    invoke-virtual {v0}, Liw;->d()V

    .line 196
    .line 197
    .line 198
    iget-object v1, v0, Liw;->c:Landroid/view/View;

    .line 199
    .line 200
    invoke-virtual {v1}, Landroid/view/View;->isEnabled()Z

    .line 201
    .line 202
    .line 203
    move-result v2

    .line 204
    if-eqz v2, :cond_21

    .line 205
    .line 206
    invoke-virtual {v1}, Landroid/view/View;->isLongClickable()Z

    .line 207
    .line 208
    .line 209
    move-result v2

    .line 210
    if-nez v2, :cond_21

    .line 211
    .line 212
    invoke-virtual {v0}, Liw;->b()Z

    .line 213
    .line 214
    .line 215
    move-result v2

    .line 216
    if-eqz v2, :cond_21

    .line 217
    .line 218
    invoke-virtual {v1}, Landroid/view/View;->getParent()Landroid/view/ViewParent;

    .line 219
    .line 220
    .line 221
    move-result-object v2

    .line 222
    invoke-interface {v2, v5}, Landroid/view/ViewParent;->requestDisallowInterceptTouchEvent(Z)V

    .line 223
    .line 224
    .line 225
    invoke-static {}, Landroid/os/SystemClock;->uptimeMillis()J

    .line 226
    .line 227
    .line 228
    move-result-wide v6

    .line 229
    const/4 v12, 0x0

    .line 230
    const/4 v13, 0x0

    .line 231
    const/4 v10, 0x3

    .line 232
    const/4 v11, 0x0

    .line 233
    move-wide v8, v6

    .line 234
    invoke-static/range {v6 .. v13}, Landroid/view/MotionEvent;->obtain(JJIFFI)Landroid/view/MotionEvent;

    .line 235
    .line 236
    .line 237
    move-result-object v2

    .line 238
    invoke-virtual {v1, v2}, Landroid/view/View;->onTouchEvent(Landroid/view/MotionEvent;)Z

    .line 239
    .line 240
    .line 241
    invoke-virtual {v2}, Landroid/view/MotionEvent;->recycle()V

    .line 242
    .line 243
    .line 244
    iput-boolean v5, v0, Liw;->d:Z

    .line 245
    .line 246
    return-void

    .line 247
    :pswitch_9
    iget-object v0, v0, Lan;->a:Ljava/lang/Object;

    .line 248
    .line 249
    check-cast v0, Liw;

    .line 250
    .line 251
    iget-object v0, v0, Liw;->c:Landroid/view/View;

    .line 252
    .line 253
    invoke-virtual {v0}, Landroid/view/View;->getParent()Landroid/view/ViewParent;

    .line 254
    .line 255
    .line 256
    move-result-object v0

    .line 257
    if-eqz v0, :cond_21

    .line 258
    .line 259
    invoke-interface {v0, v5}, Landroid/view/ViewParent;->requestDisallowInterceptTouchEvent(Z)V

    .line 260
    .line 261
    .line 262
    return-void

    .line 263
    :pswitch_a
    iget-object v0, v0, Lan;->a:Ljava/lang/Object;

    .line 264
    .line 265
    check-cast v0, Liv;

    .line 266
    .line 267
    iget v1, v0, Liv;->q:I

    .line 268
    .line 269
    if-eq v1, v5, :cond_2

    .line 270
    .line 271
    if-eq v1, v3, :cond_3

    .line 272
    .line 273
    return-void

    .line 274
    :cond_2
    iget-object v1, v0, Liv;->p:Landroid/animation/ValueAnimator;

    .line 275
    .line 276
    invoke-virtual {v1}, Landroid/animation/ValueAnimator;->cancel()V

    .line 277
    .line 278
    .line 279
    :cond_3
    const/4 v1, 0x3

    .line 280
    iput v1, v0, Liv;->q:I

    .line 281
    .line 282
    iget-object v0, v0, Liv;->p:Landroid/animation/ValueAnimator;

    .line 283
    .line 284
    invoke-virtual {v0}, Landroid/animation/ValueAnimator;->getAnimatedValue()Ljava/lang/Object;

    .line 285
    .line 286
    .line 287
    move-result-object v1

    .line 288
    check-cast v1, Ljava/lang/Float;

    .line 289
    .line 290
    invoke-virtual {v1}, Ljava/lang/Float;->floatValue()F

    .line 291
    .line 292
    .line 293
    move-result v1

    .line 294
    new-array v2, v3, [F

    .line 295
    .line 296
    aput v1, v2, v6

    .line 297
    .line 298
    aput v4, v2, v5

    .line 299
    .line 300
    invoke-virtual {v0, v2}, Landroid/animation/ValueAnimator;->setFloatValues([F)V

    .line 301
    .line 302
    .line 303
    const-wide/16 v1, 0x1f4

    .line 304
    .line 305
    invoke-virtual {v0, v1, v2}, Landroid/animation/ValueAnimator;->setDuration(J)Landroid/animation/ValueAnimator;

    .line 306
    .line 307
    .line 308
    invoke-virtual {v0}, Landroid/animation/ValueAnimator;->start()V

    .line 309
    .line 310
    .line 311
    return-void

    .line 312
    :pswitch_b
    iget-object v0, v0, Lan;->a:Ljava/lang/Object;

    .line 313
    .line 314
    check-cast v0, Lis;

    .line 315
    .line 316
    invoke-static {v0}, Lis;->b(Lis;)V

    .line 317
    .line 318
    .line 319
    invoke-virtual {v0}, Lis;->drawableStateChanged()V

    .line 320
    .line 321
    .line 322
    return-void

    .line 323
    :pswitch_c
    iget-object v0, v0, Lan;->a:Ljava/lang/Object;

    .line 324
    .line 325
    check-cast v0, Landroid/support/v7/widget/ActionBarOverlayLayout;

    .line 326
    .line 327
    invoke-virtual {v0}, Landroid/support/v7/widget/ActionBarOverlayLayout;->b()V

    .line 328
    .line 329
    .line 330
    iget-object v1, v0, Landroid/support/v7/widget/ActionBarOverlayLayout;->c:Landroid/support/v7/widget/ActionBarContainer;

    .line 331
    .line 332
    invoke-virtual {v1}, Landroid/support/v7/widget/ActionBarContainer;->animate()Landroid/view/ViewPropertyAnimator;

    .line 333
    .line 334
    .line 335
    move-result-object v1

    .line 336
    iget-object v2, v0, Landroid/support/v7/widget/ActionBarOverlayLayout;->c:Landroid/support/v7/widget/ActionBarContainer;

    .line 337
    .line 338
    invoke-virtual {v2}, Landroid/support/v7/widget/ActionBarContainer;->getHeight()I

    .line 339
    .line 340
    .line 341
    move-result v2

    .line 342
    neg-int v2, v2

    .line 343
    int-to-float v2, v2

    .line 344
    invoke-virtual {v1, v2}, Landroid/view/ViewPropertyAnimator;->translationY(F)Landroid/view/ViewPropertyAnimator;

    .line 345
    .line 346
    .line 347
    move-result-object v1

    .line 348
    iget-object v2, v0, Landroid/support/v7/widget/ActionBarOverlayLayout;->j:Landroid/animation/AnimatorListenerAdapter;

    .line 349
    .line 350
    invoke-virtual {v1, v2}, Landroid/view/ViewPropertyAnimator;->setListener(Landroid/animation/Animator$AnimatorListener;)Landroid/view/ViewPropertyAnimator;

    .line 351
    .line 352
    .line 353
    move-result-object v1

    .line 354
    iput-object v1, v0, Landroid/support/v7/widget/ActionBarOverlayLayout;->i:Landroid/view/ViewPropertyAnimator;

    .line 355
    .line 356
    return-void

    .line 357
    :pswitch_d
    iget-object v0, v0, Lan;->a:Ljava/lang/Object;

    .line 358
    .line 359
    check-cast v0, Landroid/support/v7/widget/ActionBarOverlayLayout;

    .line 360
    .line 361
    invoke-virtual {v0}, Landroid/support/v7/widget/ActionBarOverlayLayout;->b()V

    .line 362
    .line 363
    .line 364
    iget-object v1, v0, Landroid/support/v7/widget/ActionBarOverlayLayout;->c:Landroid/support/v7/widget/ActionBarContainer;

    .line 365
    .line 366
    invoke-virtual {v1}, Landroid/support/v7/widget/ActionBarContainer;->animate()Landroid/view/ViewPropertyAnimator;

    .line 367
    .line 368
    .line 369
    move-result-object v1

    .line 370
    invoke-virtual {v1, v4}, Landroid/view/ViewPropertyAnimator;->translationY(F)Landroid/view/ViewPropertyAnimator;

    .line 371
    .line 372
    .line 373
    move-result-object v1

    .line 374
    iget-object v2, v0, Landroid/support/v7/widget/ActionBarOverlayLayout;->j:Landroid/animation/AnimatorListenerAdapter;

    .line 375
    .line 376
    invoke-virtual {v1, v2}, Landroid/view/ViewPropertyAnimator;->setListener(Landroid/animation/Animator$AnimatorListener;)Landroid/view/ViewPropertyAnimator;

    .line 377
    .line 378
    .line 379
    move-result-object v1

    .line 380
    iput-object v1, v0, Landroid/support/v7/widget/ActionBarOverlayLayout;->i:Landroid/view/ViewPropertyAnimator;

    .line 381
    .line 382
    return-void

    .line 383
    :pswitch_e
    iget-object v0, v0, Lan;->a:Ljava/lang/Object;

    .line 384
    .line 385
    move-object v1, v0

    .line 386
    check-cast v1, Ldh;

    .line 387
    .line 388
    invoke-virtual {v1}, Ldh;->v()Landroid/view/Menu;

    .line 389
    .line 390
    .line 391
    move-result-object v1

    .line 392
    instance-of v3, v1, Lfe;

    .line 393
    .line 394
    if-eq v5, v3, :cond_4

    .line 395
    .line 396
    move-object v3, v2

    .line 397
    goto :goto_1

    .line 398
    :cond_4
    move-object v3, v1

    .line 399
    :goto_1
    if-eqz v3, :cond_5

    .line 400
    .line 401
    move-object v4, v3

    .line 402
    check-cast v4, Lfe;

    .line 403
    .line 404
    invoke-virtual {v4}, Lfe;->s()V

    .line 405
    .line 406
    .line 407
    :cond_5
    :try_start_0
    invoke-interface {v1}, Landroid/view/Menu;->clear()V

    .line 408
    .line 409
    .line 410
    check-cast v0, Ldh;

    .line 411
    .line 412
    iget-object v0, v0, Ldh;->a:Landroid/view/Window$Callback;

    .line 413
    .line 414
    invoke-interface {v0, v6, v1}, Landroid/view/Window$Callback;->onCreatePanelMenu(ILandroid/view/Menu;)Z

    .line 415
    .line 416
    .line 417
    move-result v4

    .line 418
    if-eqz v4, :cond_6

    .line 419
    .line 420
    invoke-interface {v0, v6, v2, v1}, Landroid/view/Window$Callback;->onPreparePanel(ILandroid/view/View;Landroid/view/Menu;)Z

    .line 421
    .line 422
    .line 423
    move-result v0

    .line 424
    if-nez v0, :cond_7

    .line 425
    .line 426
    :cond_6
    invoke-interface {v1}, Landroid/view/Menu;->clear()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 427
    .line 428
    .line 429
    :cond_7
    if-eqz v3, :cond_21

    .line 430
    .line 431
    check-cast v3, Lfe;

    .line 432
    .line 433
    invoke-virtual {v3}, Lfe;->r()V

    .line 434
    .line 435
    .line 436
    return-void

    .line 437
    :catchall_0
    move-exception v0

    .line 438
    if-eqz v3, :cond_8

    .line 439
    .line 440
    check-cast v3, Lfe;

    .line 441
    .line 442
    invoke-virtual {v3}, Lfe;->r()V

    .line 443
    .line 444
    .line 445
    :cond_8
    throw v0

    .line 446
    :pswitch_f
    iget-object v1, v0, Lan;->a:Ljava/lang/Object;

    .line 447
    .line 448
    check-cast v1, Lda;

    .line 449
    .line 450
    iget-object v2, v1, Lda;->s:Landroid/widget/PopupWindow;

    .line 451
    .line 452
    iget-object v3, v1, Lda;->r:Landroid/support/v7/widget/ActionBarContextView;

    .line 453
    .line 454
    const/16 v5, 0x37

    .line 455
    .line 456
    invoke-virtual {v2, v3, v5, v6, v6}, Landroid/widget/PopupWindow;->showAtLocation(Landroid/view/View;III)V

    .line 457
    .line 458
    .line 459
    invoke-virtual {v1}, Lda;->C()V

    .line 460
    .line 461
    .line 462
    invoke-virtual {v1}, Lda;->L()Z

    .line 463
    .line 464
    .line 465
    move-result v2

    .line 466
    const/high16 v3, 0x3f800000    # 1.0f

    .line 467
    .line 468
    if-eqz v2, :cond_9

    .line 469
    .line 470
    iget-object v2, v1, Lda;->r:Landroid/support/v7/widget/ActionBarContextView;

    .line 471
    .line 472
    invoke-virtual {v2, v4}, Landroid/support/v7/widget/ActionBarContextView;->setAlpha(F)V

    .line 473
    .line 474
    .line 475
    iget-object v2, v1, Lda;->r:Landroid/support/v7/widget/ActionBarContextView;

    .line 476
    .line 477
    invoke-static {v2}, Lboz;->A(Landroid/view/View;)Lcdy;

    .line 478
    .line 479
    .line 480
    move-result-object v2

    .line 481
    invoke-virtual {v2, v3}, Lcdy;->l(F)V

    .line 482
    .line 483
    .line 484
    iput-object v2, v1, Lda;->L:Lcdy;

    .line 485
    .line 486
    iget-object v1, v1, Lda;->L:Lcdy;

    .line 487
    .line 488
    new-instance v2, Lco;

    .line 489
    .line 490
    invoke-direct {v2, v0}, Lco;-><init>(Lan;)V

    .line 491
    .line 492
    .line 493
    invoke-virtual {v1, v2}, Lcdy;->n(Lbpf;)V

    .line 494
    .line 495
    .line 496
    return-void

    .line 497
    :cond_9
    iget-object v0, v1, Lda;->r:Landroid/support/v7/widget/ActionBarContextView;

    .line 498
    .line 499
    invoke-virtual {v0, v3}, Landroid/support/v7/widget/ActionBarContextView;->setAlpha(F)V

    .line 500
    .line 501
    .line 502
    iget-object v0, v1, Lda;->r:Landroid/support/v7/widget/ActionBarContextView;

    .line 503
    .line 504
    invoke-virtual {v0, v6}, Landroid/support/v7/widget/ActionBarContextView;->setVisibility(I)V

    .line 505
    .line 506
    .line 507
    return-void

    .line 508
    :pswitch_10
    iget-object v0, v0, Lan;->a:Ljava/lang/Object;

    .line 509
    .line 510
    check-cast v0, Lda;

    .line 511
    .line 512
    iget v1, v0, Lda;->I:I

    .line 513
    .line 514
    and-int/2addr v1, v5

    .line 515
    if-eqz v1, :cond_a

    .line 516
    .line 517
    invoke-virtual {v0, v6}, Lda;->B(I)V

    .line 518
    .line 519
    .line 520
    :cond_a
    iget v1, v0, Lda;->I:I

    .line 521
    .line 522
    and-int/lit16 v1, v1, 0x1000

    .line 523
    .line 524
    if-eqz v1, :cond_b

    .line 525
    .line 526
    const/16 v1, 0x6c

    .line 527
    .line 528
    invoke-virtual {v0, v1}, Lda;->B(I)V

    .line 529
    .line 530
    .line 531
    :cond_b
    iput-boolean v6, v0, Lda;->H:Z

    .line 532
    .line 533
    iput v6, v0, Lda;->I:I

    .line 534
    .line 535
    return-void

    .line 536
    :pswitch_11
    sget v1, Lcm;->b:I

    .line 537
    .line 538
    sget v1, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 539
    .line 540
    const/16 v3, 0x21

    .line 541
    .line 542
    if-lt v1, v3, :cond_12

    .line 543
    .line 544
    iget-object v0, v0, Lan;->a:Ljava/lang/Object;

    .line 545
    .line 546
    new-instance v1, Landroid/content/ComponentName;

    .line 547
    .line 548
    check-cast v0, Landroid/content/Context;

    .line 549
    .line 550
    const-string v4, "android.support.v7.app.AppLocalesMetadataHolderService"

    .line 551
    .line 552
    invoke-direct {v1, v0, v4}, Landroid/content/ComponentName;-><init>(Landroid/content/Context;Ljava/lang/String;)V

    .line 553
    .line 554
    .line 555
    invoke-virtual {v0}, Landroid/content/Context;->getPackageManager()Landroid/content/pm/PackageManager;

    .line 556
    .line 557
    .line 558
    move-result-object v4

    .line 559
    invoke-virtual {v4, v1}, Landroid/content/pm/PackageManager;->getComponentEnabledSetting(Landroid/content/ComponentName;)I

    .line 560
    .line 561
    .line 562
    move-result v4

    .line 563
    if-eq v4, v5, :cond_12

    .line 564
    .line 565
    sget v4, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 566
    .line 567
    const-string v6, "locale"

    .line 568
    .line 569
    if-lt v4, v3, :cond_e

    .line 570
    .line 571
    sget-object v3, Lcm;->f:Lazq;

    .line 572
    .line 573
    new-instance v4, Lazp;

    .line 574
    .line 575
    invoke-direct {v4, v3}, Lazp;-><init>(Lazq;)V

    .line 576
    .line 577
    .line 578
    :goto_2
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    .line 579
    .line 580
    .line 581
    move-result v3

    .line 582
    if-eqz v3, :cond_d

    .line 583
    .line 584
    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 585
    .line 586
    .line 587
    move-result-object v3

    .line 588
    check-cast v3, Ljava/lang/ref/WeakReference;

    .line 589
    .line 590
    invoke-virtual {v3}, Ljava/lang/ref/WeakReference;->get()Ljava/lang/Object;

    .line 591
    .line 592
    .line 593
    move-result-object v3

    .line 594
    check-cast v3, Lcm;

    .line 595
    .line 596
    if-eqz v3, :cond_c

    .line 597
    .line 598
    invoke-virtual {v3}, Lcm;->a()Landroid/content/Context;

    .line 599
    .line 600
    .line 601
    move-result-object v3

    .line 602
    if-eqz v3, :cond_c

    .line 603
    .line 604
    invoke-virtual {v3, v6}, Landroid/content/Context;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    .line 605
    .line 606
    .line 607
    move-result-object v2

    .line 608
    goto :goto_3

    .line 609
    :cond_c
    goto :goto_2

    .line 610
    :cond_d
    :goto_3
    if-eqz v2, :cond_f

    .line 611
    .line 612
    invoke-static {v2}, Lan$$ExternalSyntheticApiModelOutline0;->m(Ljava/lang/Object;)Landroid/app/LocaleManager;

    .line 613
    .line 614
    .line 615
    move-result-object v2

    .line 616
    invoke-static {v2}, Lan$$ExternalSyntheticApiModelOutline0;->m(Landroid/app/LocaleManager;)Landroid/os/LocaleList;

    .line 617
    .line 618
    .line 619
    move-result-object v2

    .line 620
    invoke-static {v2}, Lblt;->e(Landroid/os/LocaleList;)Lblt;

    .line 621
    .line 622
    .line 623
    move-result-object v2

    .line 624
    goto :goto_4

    .line 625
    :cond_e
    sget-object v2, Lcm;->c:Lblt;

    .line 626
    .line 627
    if-nez v2, :cond_10

    .line 628
    .line 629
    :cond_f
    sget-object v2, Lblt;->a:Lblt;

    .line 630
    .line 631
    :cond_10
    :goto_4
    invoke-virtual {v2}, Lblt;->h()Z

    .line 632
    .line 633
    .line 634
    move-result v2

    .line 635
    if-eqz v2, :cond_11

    .line 636
    .line 637
    invoke-static {v0}, Lbju;->a(Landroid/content/Context;)Ljava/lang/String;

    .line 638
    .line 639
    .line 640
    move-result-object v2

    .line 641
    invoke-virtual {v0, v6}, Landroid/content/Context;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    .line 642
    .line 643
    .line 644
    move-result-object v3

    .line 645
    if-eqz v3, :cond_11

    .line 646
    .line 647
    invoke-static {v2}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/lang/String;)Landroid/os/LocaleList;

    .line 648
    .line 649
    .line 650
    move-result-object v2

    .line 651
    invoke-static {v3}, Lan$$ExternalSyntheticApiModelOutline0;->m(Ljava/lang/Object;)Landroid/app/LocaleManager;

    .line 652
    .line 653
    .line 654
    move-result-object v3

    .line 655
    invoke-static {v3, v2}, Lan$$ExternalSyntheticApiModelOutline0;->m(Landroid/app/LocaleManager;Landroid/os/LocaleList;)V

    .line 656
    .line 657
    .line 658
    :cond_11
    invoke-virtual {v0}, Landroid/content/Context;->getPackageManager()Landroid/content/pm/PackageManager;

    .line 659
    .line 660
    .line 661
    move-result-object v0

    .line 662
    invoke-virtual {v0, v1, v5, v5}, Landroid/content/pm/PackageManager;->setComponentEnabledSetting(Landroid/content/ComponentName;II)V

    .line 663
    .line 664
    .line 665
    :cond_12
    sput-boolean v5, Lcm;->e:Z

    .line 666
    .line 667
    return-void

    .line 668
    :pswitch_12
    iget-object v0, v0, Lan;->a:Ljava/lang/Object;

    .line 669
    .line 670
    check-cast v0, Lac;

    .line 671
    .line 672
    iget-object v0, v0, Lac;->ae:Lcdc;

    .line 673
    .line 674
    sget-object v1, Lcda;->ON_CREATE:Lcda;

    .line 675
    .line 676
    invoke-virtual {v0, v1}, Lcdc;->b(Lcda;)V

    .line 677
    .line 678
    .line 679
    return-void

    .line 680
    :pswitch_13
    iget-object v0, v0, Lan;->a:Ljava/lang/Object;

    .line 681
    .line 682
    check-cast v0, Laz;

    .line 683
    .line 684
    iget-object v0, v0, Laz;->k:Ljava/util/ArrayList;

    .line 685
    .line 686
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 687
    .line 688
    .line 689
    move-result v1

    .line 690
    :goto_5
    if-ge v6, v1, :cond_21

    .line 691
    .line 692
    invoke-interface {v0, v6}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 693
    .line 694
    .line 695
    move-result-object v2

    .line 696
    check-cast v2, Lav;

    .line 697
    .line 698
    invoke-interface {v2}, Lav;->fu()V

    .line 699
    .line 700
    .line 701
    add-int/lit8 v6, v6, 0x1

    .line 702
    .line 703
    goto :goto_5

    .line 704
    :cond_13
    sub-long v7, v2, v7

    .line 705
    .line 706
    :goto_6
    move-wide v15, v7

    .line 707
    iget-object v5, v1, Lmg;->m:Landroid/support/v7/widget/RecyclerView;

    .line 708
    .line 709
    iget-object v5, v5, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 710
    .line 711
    iget-object v7, v1, Lmg;->r:Landroid/graphics/Rect;

    .line 712
    .line 713
    if-nez v7, :cond_14

    .line 714
    .line 715
    new-instance v7, Landroid/graphics/Rect;

    .line 716
    .line 717
    invoke-direct {v7}, Landroid/graphics/Rect;-><init>()V

    .line 718
    .line 719
    .line 720
    iput-object v7, v1, Lmg;->r:Landroid/graphics/Rect;

    .line 721
    .line 722
    :cond_14
    iget-object v7, v1, Lmg;->b:Lku;

    .line 723
    .line 724
    iget-object v7, v7, Lku;->a:Landroid/view/View;

    .line 725
    .line 726
    iget-object v8, v1, Lmg;->r:Landroid/graphics/Rect;

    .line 727
    .line 728
    invoke-virtual {v5, v7, v8}, Lkd;->aS(Landroid/view/View;Landroid/graphics/Rect;)V

    .line 729
    .line 730
    .line 731
    invoke-virtual {v5}, Lkd;->an()Z

    .line 732
    .line 733
    .line 734
    move-result v7

    .line 735
    if-eqz v7, :cond_17

    .line 736
    .line 737
    iget v7, v1, Lmg;->g:F

    .line 738
    .line 739
    iget v8, v1, Lmg;->e:F

    .line 740
    .line 741
    add-float/2addr v7, v8

    .line 742
    iget-object v8, v1, Lmg;->r:Landroid/graphics/Rect;

    .line 743
    .line 744
    iget v8, v8, Landroid/graphics/Rect;->left:I

    .line 745
    .line 746
    float-to-int v7, v7

    .line 747
    sub-int v8, v7, v8

    .line 748
    .line 749
    iget-object v11, v1, Lmg;->m:Landroid/support/v7/widget/RecyclerView;

    .line 750
    .line 751
    invoke-virtual {v11}, Landroid/support/v7/widget/RecyclerView;->getPaddingLeft()I

    .line 752
    .line 753
    .line 754
    move-result v11

    .line 755
    sub-int/2addr v8, v11

    .line 756
    iget v11, v1, Lmg;->e:F

    .line 757
    .line 758
    cmpg-float v12, v11, v4

    .line 759
    .line 760
    if-gez v12, :cond_15

    .line 761
    .line 762
    if-ltz v8, :cond_16

    .line 763
    .line 764
    :cond_15
    cmpl-float v8, v11, v4

    .line 765
    .line 766
    if-lez v8, :cond_17

    .line 767
    .line 768
    iget-object v8, v1, Lmg;->b:Lku;

    .line 769
    .line 770
    iget-object v8, v8, Lku;->a:Landroid/view/View;

    .line 771
    .line 772
    invoke-virtual {v8}, Landroid/view/View;->getWidth()I

    .line 773
    .line 774
    .line 775
    move-result v8

    .line 776
    add-int/2addr v7, v8

    .line 777
    iget-object v8, v1, Lmg;->r:Landroid/graphics/Rect;

    .line 778
    .line 779
    iget v8, v8, Landroid/graphics/Rect;->right:I

    .line 780
    .line 781
    add-int/2addr v7, v8

    .line 782
    iget-object v8, v1, Lmg;->m:Landroid/support/v7/widget/RecyclerView;

    .line 783
    .line 784
    invoke-virtual {v8}, Landroid/support/v7/widget/RecyclerView;->getWidth()I

    .line 785
    .line 786
    .line 787
    move-result v8

    .line 788
    iget-object v11, v1, Lmg;->m:Landroid/support/v7/widget/RecyclerView;

    .line 789
    .line 790
    invoke-virtual {v11}, Landroid/support/v7/widget/RecyclerView;->getPaddingRight()I

    .line 791
    .line 792
    .line 793
    move-result v11

    .line 794
    sub-int/2addr v8, v11

    .line 795
    sub-int v8, v7, v8

    .line 796
    .line 797
    if-lez v8, :cond_17

    .line 798
    .line 799
    :cond_16
    move v14, v8

    .line 800
    goto :goto_7

    .line 801
    :cond_17
    move v14, v6

    .line 802
    :goto_7
    invoke-virtual {v5}, Lkd;->ao()Z

    .line 803
    .line 804
    .line 805
    move-result v5

    .line 806
    if-eqz v5, :cond_19

    .line 807
    .line 808
    iget v5, v1, Lmg;->h:F

    .line 809
    .line 810
    iget v7, v1, Lmg;->f:F

    .line 811
    .line 812
    add-float/2addr v5, v7

    .line 813
    iget-object v7, v1, Lmg;->r:Landroid/graphics/Rect;

    .line 814
    .line 815
    iget v7, v7, Landroid/graphics/Rect;->top:I

    .line 816
    .line 817
    float-to-int v5, v5

    .line 818
    sub-int v7, v5, v7

    .line 819
    .line 820
    iget-object v8, v1, Lmg;->m:Landroid/support/v7/widget/RecyclerView;

    .line 821
    .line 822
    invoke-virtual {v8}, Landroid/support/v7/widget/RecyclerView;->getPaddingTop()I

    .line 823
    .line 824
    .line 825
    move-result v8

    .line 826
    sub-int/2addr v7, v8

    .line 827
    iget v8, v1, Lmg;->f:F

    .line 828
    .line 829
    cmpg-float v11, v8, v4

    .line 830
    .line 831
    if-gez v11, :cond_18

    .line 832
    .line 833
    if-ltz v7, :cond_1a

    .line 834
    .line 835
    :cond_18
    cmpl-float v4, v8, v4

    .line 836
    .line 837
    if-lez v4, :cond_19

    .line 838
    .line 839
    iget-object v4, v1, Lmg;->b:Lku;

    .line 840
    .line 841
    iget-object v4, v4, Lku;->a:Landroid/view/View;

    .line 842
    .line 843
    invoke-virtual {v4}, Landroid/view/View;->getHeight()I

    .line 844
    .line 845
    .line 846
    move-result v4

    .line 847
    add-int/2addr v5, v4

    .line 848
    iget-object v4, v1, Lmg;->r:Landroid/graphics/Rect;

    .line 849
    .line 850
    iget v4, v4, Landroid/graphics/Rect;->bottom:I

    .line 851
    .line 852
    add-int/2addr v5, v4

    .line 853
    iget-object v4, v1, Lmg;->m:Landroid/support/v7/widget/RecyclerView;

    .line 854
    .line 855
    invoke-virtual {v4}, Landroid/support/v7/widget/RecyclerView;->getHeight()I

    .line 856
    .line 857
    .line 858
    move-result v4

    .line 859
    iget-object v7, v1, Lmg;->m:Landroid/support/v7/widget/RecyclerView;

    .line 860
    .line 861
    invoke-virtual {v7}, Landroid/support/v7/widget/RecyclerView;->getPaddingBottom()I

    .line 862
    .line 863
    .line 864
    move-result v7

    .line 865
    sub-int/2addr v4, v7

    .line 866
    sub-int v7, v5, v4

    .line 867
    .line 868
    if-gtz v7, :cond_1a

    .line 869
    .line 870
    :cond_19
    move v7, v6

    .line 871
    :cond_1a
    if-eqz v14, :cond_1b

    .line 872
    .line 873
    iget-object v11, v1, Lmg;->j:Lmb;

    .line 874
    .line 875
    iget-object v12, v1, Lmg;->m:Landroid/support/v7/widget/RecyclerView;

    .line 876
    .line 877
    iget-object v4, v1, Lmg;->b:Lku;

    .line 878
    .line 879
    iget-object v4, v4, Lku;->a:Landroid/view/View;

    .line 880
    .line 881
    invoke-virtual {v4}, Landroid/view/View;->getWidth()I

    .line 882
    .line 883
    .line 884
    move-result v13

    .line 885
    iget-object v4, v1, Lmg;->m:Landroid/support/v7/widget/RecyclerView;

    .line 886
    .line 887
    invoke-virtual {v4}, Landroid/support/v7/widget/RecyclerView;->getWidth()I

    .line 888
    .line 889
    .line 890
    invoke-virtual/range {v11 .. v16}, Lmb;->l(Landroid/support/v7/widget/RecyclerView;IIJ)I

    .line 891
    .line 892
    .line 893
    move-result v14

    .line 894
    :cond_1b
    move v4, v14

    .line 895
    if-eqz v7, :cond_1c

    .line 896
    .line 897
    iget-object v11, v1, Lmg;->j:Lmb;

    .line 898
    .line 899
    iget-object v12, v1, Lmg;->m:Landroid/support/v7/widget/RecyclerView;

    .line 900
    .line 901
    iget-object v5, v1, Lmg;->b:Lku;

    .line 902
    .line 903
    iget-object v5, v5, Lku;->a:Landroid/view/View;

    .line 904
    .line 905
    invoke-virtual {v5}, Landroid/view/View;->getHeight()I

    .line 906
    .line 907
    .line 908
    move-result v13

    .line 909
    iget-object v5, v1, Lmg;->m:Landroid/support/v7/widget/RecyclerView;

    .line 910
    .line 911
    invoke-virtual {v5}, Landroid/support/v7/widget/RecyclerView;->getHeight()I

    .line 912
    .line 913
    .line 914
    move v14, v7

    .line 915
    invoke-virtual/range {v11 .. v16}, Lmb;->l(Landroid/support/v7/widget/RecyclerView;IIJ)I

    .line 916
    .line 917
    .line 918
    move-result v7

    .line 919
    :cond_1c
    if-nez v4, :cond_1d

    .line 920
    .line 921
    if-nez v7, :cond_1e

    .line 922
    .line 923
    iput-wide v9, v1, Lmg;->s:J

    .line 924
    .line 925
    goto :goto_8

    .line 926
    :cond_1d
    move v6, v4

    .line 927
    :cond_1e
    iget-wide v4, v1, Lmg;->s:J

    .line 928
    .line 929
    cmp-long v4, v4, v9

    .line 930
    .line 931
    if-nez v4, :cond_1f

    .line 932
    .line 933
    iput-wide v2, v1, Lmg;->s:J

    .line 934
    .line 935
    :cond_1f
    iget-object v2, v1, Lmg;->m:Landroid/support/v7/widget/RecyclerView;

    .line 936
    .line 937
    invoke-virtual {v2, v6, v7}, Landroid/support/v7/widget/RecyclerView;->scrollBy(II)V

    .line 938
    .line 939
    .line 940
    iget-object v2, v1, Lmg;->b:Lku;

    .line 941
    .line 942
    if-eqz v2, :cond_20

    .line 943
    .line 944
    invoke-virtual {v1, v2}, Lmg;->i(Lku;)V

    .line 945
    .line 946
    .line 947
    :cond_20
    iget-object v2, v1, Lmg;->m:Landroid/support/v7/widget/RecyclerView;

    .line 948
    .line 949
    iget-object v3, v1, Lmg;->n:Ljava/lang/Runnable;

    .line 950
    .line 951
    invoke-virtual {v2, v3}, Landroid/support/v7/widget/RecyclerView;->removeCallbacks(Ljava/lang/Runnable;)Z

    .line 952
    .line 953
    .line 954
    iget-object v1, v1, Lmg;->m:Landroid/support/v7/widget/RecyclerView;

    .line 955
    .line 956
    sget-object v2, Lboz;->a:[I

    .line 957
    .line 958
    invoke-virtual {v1, v0}, Landroid/view/View;->postOnAnimation(Ljava/lang/Runnable;)V

    .line 959
    .line 960
    .line 961
    :cond_21
    :goto_8
    return-void

    .line 962
    nop

    .line 963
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
