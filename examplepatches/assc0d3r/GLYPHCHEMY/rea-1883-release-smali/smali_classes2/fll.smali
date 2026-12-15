.class public final synthetic Lfll;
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
    iput p2, p0, Lfll;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lfll;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final run()V
    .locals 19

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget v1, v0, Lfll;->$cid:I

    .line 4
    .line 5
    const-wide/16 v2, 0x1f4

    .line 6
    .line 7
    const/high16 v4, 0x3f800000    # 1.0f

    .line 8
    .line 9
    const/16 v5, 0x8

    .line 10
    .line 11
    const/4 v6, 0x0

    .line 12
    const/4 v7, 0x2

    .line 13
    const/4 v8, 0x0

    .line 14
    const/4 v9, 0x0

    .line 15
    const/4 v10, 0x1

    .line 16
    packed-switch v1, :pswitch_data_0

    .line 17
    .line 18
    .line 19
    iget-object v0, v0, Lfll;->a:Ljava/lang/Object;

    .line 20
    .line 21
    check-cast v0, Lcom/google/android/apps/inputmethod/libs/clipboard/ClipboardAddEntryKeyboard;

    .line 22
    .line 23
    invoke-virtual {v0}, Lcom/google/android/apps/inputmethod/libs/clipboard/ClipboardAddEntryKeyboard;->k()V

    .line 24
    .line 25
    .line 26
    return-void

    .line 27
    :pswitch_0
    iget-object v0, v0, Lfll;->a:Ljava/lang/Object;

    .line 28
    .line 29
    check-cast v0, Lfsc;

    .line 30
    .line 31
    iget-object v1, v0, Lfsc;->j:Landroid/support/v7/widget/RecyclerView;

    .line 32
    .line 33
    if-eqz v1, :cond_c

    .line 34
    .line 35
    invoke-virtual {v0, v1}, Lfsc;->L(Landroid/support/v7/widget/RecyclerView;)V

    .line 36
    .line 37
    .line 38
    return-void

    .line 39
    :pswitch_1
    iget-object v0, v0, Lfll;->a:Ljava/lang/Object;

    .line 40
    .line 41
    check-cast v0, Landroid/view/View;

    .line 42
    .line 43
    invoke-virtual {v0}, Landroid/view/View;->requestLayout()V

    .line 44
    .line 45
    .line 46
    return-void

    .line 47
    :pswitch_2
    iget-object v0, v0, Lfll;->a:Ljava/lang/Object;

    .line 48
    .line 49
    check-cast v0, Lfqx;

    .line 50
    .line 51
    iget-object v1, v0, Lfqx;->i:Lrbk;

    .line 52
    .line 53
    if-eqz v1, :cond_c

    .line 54
    .line 55
    iget-object v1, v1, Lrbk;->d:Lrbl;

    .line 56
    .line 57
    sget-object v2, Lqgi;->c:Lqgi;

    .line 58
    .line 59
    invoke-static {v1, v10, v2}, Lpjh;->cg(Lrbl;ZLqgi;)V

    .line 60
    .line 61
    .line 62
    iget-object v1, v0, Lfqx;->h:Ljava/util/Map;

    .line 63
    .line 64
    invoke-interface {v1, v2}, Ljava/util/Map;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 65
    .line 66
    .line 67
    iput-boolean v10, v0, Lfqx;->s:Z

    .line 68
    .line 69
    return-void

    .line 70
    :pswitch_3
    iget-object v0, v0, Lfll;->a:Ljava/lang/Object;

    .line 71
    .line 72
    check-cast v0, Lcom/google/android/libraries/inputmethod/ime/AbstractIme;

    .line 73
    .line 74
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/ime/AbstractIme;->a()V

    .line 75
    .line 76
    .line 77
    return-void

    .line 78
    :pswitch_4
    iget-object v0, v0, Lfll;->a:Ljava/lang/Object;

    .line 79
    .line 80
    sget-object v1, Lfov;->a:Lfov;

    .line 81
    .line 82
    new-array v2, v9, [Ljava/lang/Object;

    .line 83
    .line 84
    check-cast v0, Lfox;

    .line 85
    .line 86
    iget-object v0, v0, Lfox;->h:Lqhw;

    .line 87
    .line 88
    invoke-interface {v0, v1, v2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 89
    .line 90
    .line 91
    return-void

    .line 92
    :pswitch_5
    iget-object v0, v0, Lfll;->a:Ljava/lang/Object;

    .line 93
    .line 94
    check-cast v0, Lfop;

    .line 95
    .line 96
    iget-object v1, v0, Lfop;->c:Lmph;

    .line 97
    .line 98
    invoke-interface {v1}, Lmph;->e()Lj$/time/Instant;

    .line 99
    .line 100
    .line 101
    move-result-object v1

    .line 102
    iput-object v1, v0, Lfop;->e:Lj$/time/Instant;

    .line 103
    .line 104
    return-void

    .line 105
    :pswitch_6
    sget-object v1, Lfnm;->j:Lxhg;

    .line 106
    .line 107
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 108
    .line 109
    .line 110
    move-result-object v1

    .line 111
    check-cast v1, Lxhd;

    .line 112
    .line 113
    const-string v7, "com/google/android/apps/inputmethod/libs/agenticdictation/ui/impl/RamblerUiVkController"

    .line 114
    .line 115
    const-string v9, "showEditsInSituEdu"

    .line 116
    .line 117
    const/16 v11, 0x1e6

    .line 118
    .line 119
    const-string v12, "RamblerUiVkController.java"

    .line 120
    .line 121
    invoke-interface {v1, v7, v9, v11, v12}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 122
    .line 123
    .line 124
    move-result-object v1

    .line 125
    check-cast v1, Lxhd;

    .line 126
    .line 127
    const-string v7, "showEditsInSituEdu"

    .line 128
    .line 129
    invoke-interface {v1, v7}, Lxhd;->t(Ljava/lang/String;)V

    .line 130
    .line 131
    .line 132
    iget-object v0, v0, Lfll;->a:Ljava/lang/Object;

    .line 133
    .line 134
    move-object v1, v0

    .line 135
    check-cast v1, Lfnm;

    .line 136
    .line 137
    iget-object v7, v1, Lfnm;->q:Landroid/view/View;

    .line 138
    .line 139
    invoke-virtual {v1, v7}, Lfnm;->al(Landroid/view/View;)V

    .line 140
    .line 141
    .line 142
    move-object v7, v0

    .line 143
    check-cast v7, Lfmo;

    .line 144
    .line 145
    iget-object v9, v7, Lfmo;->c:Landroid/view/ViewGroup;

    .line 146
    .line 147
    instance-of v11, v9, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 148
    .line 149
    if-eqz v11, :cond_0

    .line 150
    .line 151
    check-cast v9, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 152
    .line 153
    iget-object v11, v1, Lfnm;->o:Lkab;

    .line 154
    .line 155
    invoke-virtual {v11, v9}, Lkab;->g(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;)V

    .line 156
    .line 157
    .line 158
    :cond_0
    iget-object v9, v7, Lfmo;->a:Lpvz;

    .line 159
    .line 160
    sget-object v11, Lqgi;->a:Lqgi;

    .line 161
    .line 162
    invoke-interface {v9, v11}, Lpvz;->a(Lqgi;)Landroid/view/View;

    .line 163
    .line 164
    .line 165
    move-result-object v9

    .line 166
    if-eqz v9, :cond_1

    .line 167
    .line 168
    iget-object v9, v1, Lfnm;->o:Lkab;

    .line 169
    .line 170
    sget-object v11, Lpvy;->d:Lpvy;

    .line 171
    .line 172
    invoke-virtual {v9, v11}, Lkab;->f(Lpvy;)V

    .line 173
    .line 174
    .line 175
    :cond_1
    iget-object v9, v1, Lfnm;->o:Lkab;

    .line 176
    .line 177
    iget-object v11, v9, Lkab;->a:Landroid/view/View;

    .line 178
    .line 179
    if-eqz v11, :cond_4

    .line 180
    .line 181
    const v12, 0x7f0b2a55

    .line 182
    .line 183
    .line 184
    invoke-virtual {v11, v12}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 185
    .line 186
    .line 187
    move-result-object v11

    .line 188
    if-eqz v11, :cond_2

    .line 189
    .line 190
    invoke-virtual {v11, v5}, Landroid/view/View;->setVisibility(I)V

    .line 191
    .line 192
    .line 193
    :cond_2
    invoke-static {v9}, Lfnm;->D(Lkab;)Landroid/view/View;

    .line 194
    .line 195
    .line 196
    move-result-object v11

    .line 197
    if-eqz v11, :cond_4

    .line 198
    .line 199
    invoke-virtual {v11}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 200
    .line 201
    .line 202
    move-result-object v5

    .line 203
    const v9, 0x7f14004d

    .line 204
    .line 205
    .line 206
    invoke-virtual {v5, v9}, Landroid/content/Context;->getText(I)Ljava/lang/CharSequence;

    .line 207
    .line 208
    .line 209
    move-result-object v12

    .line 210
    sget-object v15, Lfnm;->l:Lfmn;

    .line 211
    .line 212
    invoke-virtual {v7}, Lfmo;->ah()Z

    .line 213
    .line 214
    .line 215
    move-result v16

    .line 216
    new-instance v5, Lfbp;

    .line 217
    .line 218
    const/4 v7, 0x6

    .line 219
    invoke-direct {v5, v0, v11, v7}, Lfbp;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 220
    .line 221
    .line 222
    const-string v7, "edits"

    .line 223
    .line 224
    const-string v9, "open_edits"

    .line 225
    .line 226
    filled-new-array {v7, v9}, [Ljava/lang/String;

    .line 227
    .line 228
    .line 229
    move-result-object v18

    .line 230
    const v13, 0x7f08047a

    .line 231
    .line 232
    .line 233
    const/4 v14, 0x4

    .line 234
    move-object/from16 v17, v5

    .line 235
    .line 236
    invoke-static/range {v11 .. v18}, Lfnm;->X(Landroid/view/View;Ljava/lang/CharSequence;IILfmn;ZLandroid/view/View$OnClickListener;[Ljava/lang/String;)V

    .line 237
    .line 238
    .line 239
    instance-of v5, v11, Landroid/widget/HorizontalScrollView;

    .line 240
    .line 241
    if-eqz v5, :cond_3

    .line 242
    .line 243
    move-object v5, v11

    .line 244
    check-cast v5, Landroid/widget/HorizontalScrollView;

    .line 245
    .line 246
    new-instance v7, Lggx;

    .line 247
    .line 248
    invoke-direct {v7, v0, v10}, Lggx;-><init>(Ljava/lang/Object;I)V

    .line 249
    .line 250
    .line 251
    invoke-virtual {v5, v7}, Landroid/widget/HorizontalScrollView;->setOnScrollChangeListener(Landroid/view/View$OnScrollChangeListener;)V

    .line 252
    .line 253
    .line 254
    :cond_3
    invoke-virtual {v11, v6}, Landroid/view/View;->setAlpha(F)V

    .line 255
    .line 256
    .line 257
    invoke-virtual {v11}, Landroid/view/View;->animate()Landroid/view/ViewPropertyAnimator;

    .line 258
    .line 259
    .line 260
    move-result-object v0

    .line 261
    invoke-virtual {v0, v4}, Landroid/view/ViewPropertyAnimator;->alpha(F)Landroid/view/ViewPropertyAnimator;

    .line 262
    .line 263
    .line 264
    move-result-object v0

    .line 265
    invoke-virtual {v0, v2, v3}, Landroid/view/ViewPropertyAnimator;->setDuration(J)Landroid/view/ViewPropertyAnimator;

    .line 266
    .line 267
    .line 268
    move-result-object v0

    .line 269
    invoke-virtual {v0}, Landroid/view/ViewPropertyAnimator;->start()V

    .line 270
    .line 271
    .line 272
    :cond_4
    iget-object v0, v1, Lfnm;->s:Ljava/lang/Runnable;

    .line 273
    .line 274
    if-eqz v0, :cond_c

    .line 275
    .line 276
    invoke-interface {v0}, Ljava/lang/Runnable;->run()V

    .line 277
    .line 278
    .line 279
    iput-object v8, v1, Lfnm;->s:Ljava/lang/Runnable;

    .line 280
    .line 281
    return-void

    .line 282
    :pswitch_7
    iget-object v0, v0, Lfll;->a:Ljava/lang/Object;

    .line 283
    .line 284
    move-object v1, v0

    .line 285
    check-cast v1, Lfmo;

    .line 286
    .line 287
    invoke-virtual {v1}, Lfmo;->B()Landroid/content/Context;

    .line 288
    .line 289
    .line 290
    move-result-object v1

    .line 291
    const v5, 0x7f140ae1

    .line 292
    .line 293
    .line 294
    invoke-virtual {v1, v5}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 295
    .line 296
    .line 297
    move-result-object v1

    .line 298
    invoke-interface {v0, v1, v9}, Lflz;->q(Ljava/lang/CharSequence;Z)V

    .line 299
    .line 300
    .line 301
    move-object v1, v0

    .line 302
    check-cast v1, Lfnm;

    .line 303
    .line 304
    iget-object v5, v1, Lfnm;->o:Lkab;

    .line 305
    .line 306
    iget-object v5, v5, Lkab;->a:Landroid/view/View;

    .line 307
    .line 308
    if-eqz v5, :cond_5

    .line 309
    .line 310
    invoke-virtual {v5, v6}, Landroid/view/View;->setAlpha(F)V

    .line 311
    .line 312
    .line 313
    invoke-virtual {v5}, Landroid/view/View;->animate()Landroid/view/ViewPropertyAnimator;

    .line 314
    .line 315
    .line 316
    move-result-object v5

    .line 317
    invoke-virtual {v5, v4}, Landroid/view/ViewPropertyAnimator;->alpha(F)Landroid/view/ViewPropertyAnimator;

    .line 318
    .line 319
    .line 320
    move-result-object v4

    .line 321
    invoke-virtual {v4, v2, v3}, Landroid/view/ViewPropertyAnimator;->setDuration(J)Landroid/view/ViewPropertyAnimator;

    .line 322
    .line 323
    .line 324
    move-result-object v2

    .line 325
    invoke-virtual {v2}, Landroid/view/ViewPropertyAnimator;->start()V

    .line 326
    .line 327
    .line 328
    :cond_5
    iget-object v2, v1, Lfnm;->s:Ljava/lang/Runnable;

    .line 329
    .line 330
    if-eqz v2, :cond_6

    .line 331
    .line 332
    invoke-interface {v2}, Ljava/lang/Runnable;->run()V

    .line 333
    .line 334
    .line 335
    iput-object v8, v1, Lfnm;->s:Ljava/lang/Runnable;

    .line 336
    .line 337
    :cond_6
    iget-object v2, v1, Lfnm;->r:Ljava/util/concurrent/ScheduledFuture;

    .line 338
    .line 339
    if-eqz v2, :cond_7

    .line 340
    .line 341
    invoke-interface {v2, v9}, Ljava/util/concurrent/ScheduledFuture;->cancel(Z)Z

    .line 342
    .line 343
    .line 344
    :cond_7
    sget-object v2, Lnqi;->a:Lnqi;

    .line 345
    .line 346
    new-instance v3, Lfll;

    .line 347
    .line 348
    const/16 v4, 0xb

    .line 349
    .line 350
    invoke-direct {v3, v0, v4}, Lfll;-><init>(Ljava/lang/Object;I)V

    .line 351
    .line 352
    .line 353
    const-wide/16 v4, 0xfa0

    .line 354
    .line 355
    sget-object v0, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 356
    .line 357
    invoke-interface {v2, v3, v4, v5, v0}, Lycf;->a(Ljava/lang/Runnable;JLjava/util/concurrent/TimeUnit;)Lycd;

    .line 358
    .line 359
    .line 360
    move-result-object v0

    .line 361
    iput-object v0, v1, Lfnm;->r:Ljava/util/concurrent/ScheduledFuture;

    .line 362
    .line 363
    return-void

    .line 364
    :pswitch_8
    iget-object v0, v0, Lfll;->a:Ljava/lang/Object;

    .line 365
    .line 366
    move-object v1, v0

    .line 367
    check-cast v1, Lfnm;

    .line 368
    .line 369
    iget-object v2, v1, Lfnm;->o:Lkab;

    .line 370
    .line 371
    iget-object v2, v2, Lkab;->a:Landroid/view/View;

    .line 372
    .line 373
    if-eqz v2, :cond_8

    .line 374
    .line 375
    invoke-virtual {v2}, Landroid/view/View;->animate()Landroid/view/ViewPropertyAnimator;

    .line 376
    .line 377
    .line 378
    move-result-object v1

    .line 379
    invoke-virtual {v1, v6}, Landroid/view/ViewPropertyAnimator;->alpha(F)Landroid/view/ViewPropertyAnimator;

    .line 380
    .line 381
    .line 382
    move-result-object v1

    .line 383
    const-wide/16 v3, 0x12c

    .line 384
    .line 385
    invoke-virtual {v1, v3, v4}, Landroid/view/ViewPropertyAnimator;->setDuration(J)Landroid/view/ViewPropertyAnimator;

    .line 386
    .line 387
    .line 388
    move-result-object v1

    .line 389
    new-instance v3, Lfmk;

    .line 390
    .line 391
    invoke-direct {v3, v0, v2, v5, v8}, Lfmk;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 392
    .line 393
    .line 394
    invoke-virtual {v1, v3}, Landroid/view/ViewPropertyAnimator;->withEndAction(Ljava/lang/Runnable;)Landroid/view/ViewPropertyAnimator;

    .line 395
    .line 396
    .line 397
    move-result-object v0

    .line 398
    invoke-virtual {v0}, Landroid/view/ViewPropertyAnimator;->start()V

    .line 399
    .line 400
    .line 401
    return-void

    .line 402
    :cond_8
    check-cast v0, Lfmo;

    .line 403
    .line 404
    invoke-virtual {v0}, Lfmo;->Q()V

    .line 405
    .line 406
    .line 407
    iget-object v0, v1, Lfnm;->p:Landroid/view/ViewGroup;

    .line 408
    .line 409
    invoke-virtual {v1, v0, v10}, Lfnm;->aj(Landroid/view/ViewGroup;Z)V

    .line 410
    .line 411
    .line 412
    return-void

    .line 413
    :pswitch_9
    iget-object v0, v0, Lfll;->a:Ljava/lang/Object;

    .line 414
    .line 415
    check-cast v0, Lfni;

    .line 416
    .line 417
    iput-object v8, v0, Lfni;->o:Lfnc;

    .line 418
    .line 419
    return-void

    .line 420
    :pswitch_a
    iget-object v0, v0, Lfll;->a:Ljava/lang/Object;

    .line 421
    .line 422
    check-cast v0, Lfni;

    .line 423
    .line 424
    iget-object v1, v0, Lfni;->p:Ljava/lang/Runnable;

    .line 425
    .line 426
    if-eqz v1, :cond_c

    .line 427
    .line 428
    invoke-interface {v1}, Ljava/lang/Runnable;->run()V

    .line 429
    .line 430
    .line 431
    iput-object v8, v0, Lfni;->p:Ljava/lang/Runnable;

    .line 432
    .line 433
    return-void

    .line 434
    :pswitch_b
    iget-object v0, v0, Lfll;->a:Ljava/lang/Object;

    .line 435
    .line 436
    check-cast v0, Lfmv;

    .line 437
    .line 438
    invoke-virtual {v0}, Lfmv;->b()V

    .line 439
    .line 440
    .line 441
    sget-object v1, Lfmv;->a:Lxhg;

    .line 442
    .line 443
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 444
    .line 445
    .line 446
    move-result-object v1

    .line 447
    check-cast v1, Lxhd;

    .line 448
    .line 449
    const-string v2, "com/google/android/apps/inputmethod/libs/agenticdictation/ui/impl/DefaultAgenticDictationPromoManager"

    .line 450
    .line 451
    const-string v3, "maybeShowPromoBanner"

    .line 452
    .line 453
    const/16 v4, 0x156

    .line 454
    .line 455
    const-string v5, "DefaultAgenticDictationPromoManager.java"

    .line 456
    .line 457
    invoke-interface {v1, v2, v3, v4, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 458
    .line 459
    .line 460
    move-result-object v1

    .line 461
    check-cast v1, Lxhd;

    .line 462
    .line 463
    const-string v2, "maybeShowPromoBanner: isTracking=%s, isShowing=%s"

    .line 464
    .line 465
    iget-boolean v3, v0, Lfmv;->e:Z

    .line 466
    .line 467
    iget-boolean v4, v0, Lfmv;->d:Z

    .line 468
    .line 469
    invoke-interface {v1, v2, v3, v4}, Lxhd;->N(Ljava/lang/String;ZZ)V

    .line 470
    .line 471
    .line 472
    iget-boolean v1, v0, Lfmv;->e:Z

    .line 473
    .line 474
    if-eqz v1, :cond_c

    .line 475
    .line 476
    iget-boolean v1, v0, Lfmv;->d:Z

    .line 477
    .line 478
    if-nez v1, :cond_c

    .line 479
    .line 480
    iget-object v1, v0, Lfmv;->k:Lnrb;

    .line 481
    .line 482
    invoke-virtual {v1}, Lnrb;->k()Z

    .line 483
    .line 484
    .line 485
    move-result v2

    .line 486
    if-eqz v2, :cond_c

    .line 487
    .line 488
    invoke-virtual {v1}, Lnrb;->j()Z

    .line 489
    .line 490
    .line 491
    move-result v1

    .line 492
    if-eqz v1, :cond_c

    .line 493
    .line 494
    invoke-virtual {v0}, Lfmv;->g()V

    .line 495
    .line 496
    .line 497
    invoke-virtual {v0}, Lfmv;->i()V

    .line 498
    .line 499
    .line 500
    return-void

    .line 501
    :pswitch_c
    sget-object v1, Lfmv;->a:Lxhg;

    .line 502
    .line 503
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 504
    .line 505
    .line 506
    move-result-object v1

    .line 507
    check-cast v1, Lxhd;

    .line 508
    .line 509
    const-string v2, "com/google/android/apps/inputmethod/libs/agenticdictation/ui/impl/DefaultAgenticDictationPromoManager"

    .line 510
    .line 511
    const-string v3, "onTooltipDisplayed"

    .line 512
    .line 513
    const/16 v4, 0x18f

    .line 514
    .line 515
    const-string v5, "DefaultAgenticDictationPromoManager.java"

    .line 516
    .line 517
    invoke-interface {v1, v2, v3, v4, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 518
    .line 519
    .line 520
    move-result-object v1

    .line 521
    check-cast v1, Lxhd;

    .line 522
    .line 523
    const-string v2, "Promo banner tooltip displayed."

    .line 524
    .line 525
    invoke-interface {v1, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 526
    .line 527
    .line 528
    iget-object v0, v0, Lfll;->a:Ljava/lang/Object;

    .line 529
    .line 530
    sget-object v1, Lfkv;->w:Lfkv;

    .line 531
    .line 532
    new-array v2, v9, [Ljava/lang/Object;

    .line 533
    .line 534
    check-cast v0, Lfmv;

    .line 535
    .line 536
    iget-object v3, v0, Lfmv;->c:Lqhw;

    .line 537
    .line 538
    invoke-interface {v3, v1, v2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 539
    .line 540
    .line 541
    sget-object v1, Lndf;->k:Lomh;

    .line 542
    .line 543
    invoke-interface {v1}, Lomh;->g()Ljava/lang/Object;

    .line 544
    .line 545
    .line 546
    move-result-object v1

    .line 547
    check-cast v1, Ljava/lang/Long;

    .line 548
    .line 549
    invoke-virtual {v1}, Ljava/lang/Long;->intValue()I

    .line 550
    .line 551
    .line 552
    move-result v1

    .line 553
    new-instance v2, Lfhu;

    .line 554
    .line 555
    invoke-direct {v2, v1, v7}, Lfhu;-><init>(II)V

    .line 556
    .line 557
    .line 558
    iget-object v0, v0, Lfmv;->j:Lfhx;

    .line 559
    .line 560
    iget-object v1, v0, Lfhx;->c:Lluk;

    .line 561
    .line 562
    invoke-virtual {v1, v2}, Lluk;->i(Lbms;)Lycb;

    .line 563
    .line 564
    .line 565
    move-result-object v1

    .line 566
    new-instance v2, Lfch;

    .line 567
    .line 568
    const/4 v3, 0x7

    .line 569
    invoke-direct {v2, v3}, Lfch;-><init>(I)V

    .line 570
    .line 571
    .line 572
    iget-object v0, v0, Lfhx;->b:Ljava/util/concurrent/Executor;

    .line 573
    .line 574
    invoke-static {v1, v2, v0}, Lyab;->f(Lycb;Lwqz;Ljava/util/concurrent/Executor;)Lycb;

    .line 575
    .line 576
    .line 577
    return-void

    .line 578
    :pswitch_d
    iget-object v0, v0, Lfll;->a:Ljava/lang/Object;

    .line 579
    .line 580
    check-cast v0, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 581
    .line 582
    invoke-static {v0}, Lfmo;->T(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;)V

    .line 583
    .line 584
    .line 585
    return-void

    .line 586
    :pswitch_e
    iget-object v0, v0, Lfll;->a:Ljava/lang/Object;

    .line 587
    .line 588
    check-cast v0, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 589
    .line 590
    invoke-static {v0}, Lfmo;->T(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;)V

    .line 591
    .line 592
    .line 593
    return-void

    .line 594
    :pswitch_f
    iget-object v0, v0, Lfll;->a:Ljava/lang/Object;

    .line 595
    .line 596
    check-cast v0, Landroid/widget/HorizontalScrollView;

    .line 597
    .line 598
    invoke-virtual {v0}, Landroid/widget/HorizontalScrollView;->getLayoutDirection()I

    .line 599
    .line 600
    .line 601
    move-result v1

    .line 602
    if-ne v1, v10, :cond_9

    .line 603
    .line 604
    const/16 v1, 0x42

    .line 605
    .line 606
    invoke-virtual {v0, v1}, Landroid/widget/HorizontalScrollView;->fullScroll(I)Z

    .line 607
    .line 608
    .line 609
    return-void

    .line 610
    :cond_9
    const/16 v1, 0x11

    .line 611
    .line 612
    invoke-virtual {v0, v1}, Landroid/widget/HorizontalScrollView;->fullScroll(I)Z

    .line 613
    .line 614
    .line 615
    return-void

    .line 616
    :pswitch_10
    iget-object v0, v0, Lfll;->a:Ljava/lang/Object;

    .line 617
    .line 618
    check-cast v0, Landroid/graphics/drawable/Drawable;

    .line 619
    .line 620
    invoke-virtual {v0}, Landroid/graphics/drawable/Drawable;->invalidateSelf()V

    .line 621
    .line 622
    .line 623
    return-void

    .line 624
    :pswitch_11
    iget-object v0, v0, Lfll;->a:Ljava/lang/Object;

    .line 625
    .line 626
    check-cast v0, Lflt;

    .line 627
    .line 628
    iget-object v1, v0, Lflt;->e:Ljava/util/concurrent/atomic/AtomicReference;

    .line 629
    .line 630
    invoke-virtual {v1}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 631
    .line 632
    .line 633
    move-result-object v1

    .line 634
    sget-object v2, Lfmg;->f:Lfmg;

    .line 635
    .line 636
    if-ne v1, v2, :cond_c

    .line 637
    .line 638
    sget-object v1, Lfmg;->a:Lfmg;

    .line 639
    .line 640
    invoke-virtual {v0, v1}, Lflt;->A(Lfmg;)V

    .line 641
    .line 642
    .line 643
    return-void

    .line 644
    :pswitch_12
    iget-object v0, v0, Lfll;->a:Ljava/lang/Object;

    .line 645
    .line 646
    move-object v1, v0

    .line 647
    check-cast v1, Lflj;

    .line 648
    .line 649
    iget-object v1, v1, Lflj;->b:Landroid/content/Context;

    .line 650
    .line 651
    new-instance v2, Lmhu;

    .line 652
    .line 653
    invoke-direct {v2, v1}, Lmhu;-><init>(Landroid/content/Context;)V

    .line 654
    .line 655
    .line 656
    iget-object v3, v2, Lmhu;->l:Ljava/lang/Object;

    .line 657
    .line 658
    invoke-virtual {v1}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 659
    .line 660
    .line 661
    move-result-object v1

    .line 662
    monitor-enter v3

    .line 663
    :try_start_0
    iget-object v4, v2, Lmhu;->m:Lmgt;

    .line 664
    .line 665
    if-nez v4, :cond_b

    .line 666
    .line 667
    iget-object v4, v2, Lmhu;->a:Lmih;

    .line 668
    .line 669
    iget-object v5, v2, Lljl;->b:Landroid/content/Context;

    .line 670
    .line 671
    iget-object v6, v4, Lmih;->b:Ljava/lang/Object;

    .line 672
    .line 673
    monitor-enter v6
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 674
    :try_start_1
    iget-object v8, v4, Lmih;->c:Lmgt;

    .line 675
    .line 676
    if-eqz v8, :cond_a

    .line 677
    .line 678
    iget v5, v4, Lmih;->d:I

    .line 679
    .line 680
    add-int/2addr v5, v10

    .line 681
    iput v5, v4, Lmih;->d:I

    .line 682
    .line 683
    sget-object v4, Lyav;->a:Lyav;

    .line 684
    .line 685
    new-instance v5, Lmie;

    .line 686
    .line 687
    invoke-direct {v5, v9}, Lmie;-><init>(I)V

    .line 688
    .line 689
    .line 690
    invoke-virtual {v8, v4, v5}, Lmgt;->b(Ljava/util/concurrent/Executor;Lmgf;)Lmgt;

    .line 691
    .line 692
    .line 693
    move-result-object v4

    .line 694
    monitor-exit v6

    .line 695
    goto :goto_0

    .line 696
    :cond_a
    invoke-virtual {v5}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 697
    .line 698
    .line 699
    move-result-object v5

    .line 700
    iget-object v8, v4, Lmih;->f:Lkvl;

    .line 701
    .line 702
    new-instance v8, Lmhs;

    .line 703
    .line 704
    invoke-direct {v8, v5}, Lmhs;-><init>(Landroid/content/Context;)V

    .line 705
    .line 706
    .line 707
    iput v10, v4, Lmih;->d:I

    .line 708
    .line 709
    invoke-interface {v8}, Lmhv;->b()Lmgt;

    .line 710
    .line 711
    .line 712
    move-result-object v5

    .line 713
    sget-object v9, Lyav;->a:Lyav;

    .line 714
    .line 715
    new-instance v11, Lmey;

    .line 716
    .line 717
    const/4 v12, 0x3

    .line 718
    invoke-direct {v11, v4, v8, v12}, Lmey;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 719
    .line 720
    .line 721
    invoke-virtual {v5, v9, v11}, Lmgt;->b(Ljava/util/concurrent/Executor;Lmgf;)Lmgt;

    .line 722
    .line 723
    .line 724
    move-result-object v5

    .line 725
    iput-object v5, v4, Lmih;->c:Lmgt;

    .line 726
    .line 727
    new-instance v4, Lmie;

    .line 728
    .line 729
    invoke-direct {v4, v7}, Lmie;-><init>(I)V

    .line 730
    .line 731
    .line 732
    invoke-virtual {v5, v9, v4}, Lmgt;->b(Ljava/util/concurrent/Executor;Lmgf;)Lmgt;

    .line 733
    .line 734
    .line 735
    move-result-object v4

    .line 736
    monitor-exit v6
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 737
    :goto_0
    :try_start_2
    sget-object v5, Lyav;->a:Lyav;

    .line 738
    .line 739
    new-instance v6, Lmie;

    .line 740
    .line 741
    invoke-direct {v6, v10}, Lmie;-><init>(I)V

    .line 742
    .line 743
    .line 744
    invoke-virtual {v4, v5, v6}, Lmgt;->b(Ljava/util/concurrent/Executor;Lmgf;)Lmgt;

    .line 745
    .line 746
    .line 747
    move-result-object v4

    .line 748
    iput-object v4, v2, Lmhu;->m:Lmgt;
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 749
    .line 750
    goto :goto_2

    .line 751
    :goto_1
    :try_start_3
    monitor-exit v6
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 752
    :try_start_4
    throw v0

    .line 753
    :catchall_0
    move-exception v0

    .line 754
    goto :goto_1

    .line 755
    :cond_b
    :goto_2
    iget-object v2, v2, Lmhu;->m:Lmgt;

    .line 756
    .line 757
    monitor-exit v3
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_1

    .line 758
    sget-object v3, Lyav;->a:Lyav;

    .line 759
    .line 760
    new-instance v4, Lmhp;

    .line 761
    .line 762
    invoke-direct {v4, v1, v10}, Lmhp;-><init>(Ljava/lang/Object;I)V

    .line 763
    .line 764
    .line 765
    invoke-virtual {v2, v3, v4}, Lmgt;->b(Ljava/util/concurrent/Executor;Lmgf;)Lmgt;

    .line 766
    .line 767
    .line 768
    move-result-object v1

    .line 769
    sget-object v2, Lnqi;->a:Lnqi;

    .line 770
    .line 771
    new-instance v3, Ljod;

    .line 772
    .line 773
    invoke-direct {v3, v0, v10}, Ljod;-><init>(Ljava/lang/Object;I)V

    .line 774
    .line 775
    .line 776
    invoke-virtual {v1, v2, v3}, Lmgt;->i(Ljava/util/concurrent/Executor;Lmgm;)V

    .line 777
    .line 778
    .line 779
    goto :goto_4

    .line 780
    :goto_3
    :try_start_5
    monitor-exit v3
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_1

    .line 781
    throw v0

    .line 782
    :catchall_1
    move-exception v0

    .line 783
    goto :goto_3

    .line 784
    :pswitch_13
    iget-object v0, v0, Lfll;->a:Ljava/lang/Object;

    .line 785
    .line 786
    move-object v1, v0

    .line 787
    check-cast v1, Lflt;

    .line 788
    .line 789
    iget-object v2, v1, Lflt;->e:Ljava/util/concurrent/atomic/AtomicReference;

    .line 790
    .line 791
    invoke-virtual {v2}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 792
    .line 793
    .line 794
    move-result-object v2

    .line 795
    sget-object v3, Lfmg;->f:Lfmg;

    .line 796
    .line 797
    if-ne v2, v3, :cond_c

    .line 798
    .line 799
    iget-object v2, v1, Lflt;->d:Lfmf;

    .line 800
    .line 801
    invoke-virtual {v2}, Lfmf;->a()Lflz;

    .line 802
    .line 803
    .line 804
    move-result-object v2

    .line 805
    invoke-interface {v2}, Lflz;->b()V

    .line 806
    .line 807
    .line 808
    sget-object v2, Lnqi;->a:Lnqi;

    .line 809
    .line 810
    new-instance v3, Lfll;

    .line 811
    .line 812
    invoke-direct {v3, v0, v7}, Lfll;-><init>(Ljava/lang/Object;I)V

    .line 813
    .line 814
    .line 815
    sget-object v0, Lflt;->c:Lj$/time/Duration;

    .line 816
    .line 817
    invoke-virtual {v0}, Lj$/time/Duration;->toMillis()J

    .line 818
    .line 819
    .line 820
    move-result-wide v4

    .line 821
    sget-object v0, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 822
    .line 823
    invoke-interface {v2, v3, v4, v5, v0}, Lycf;->a(Ljava/lang/Runnable;JLjava/util/concurrent/TimeUnit;)Lycd;

    .line 824
    .line 825
    .line 826
    move-result-object v0

    .line 827
    iput-object v0, v1, Lflt;->k:Ljava/util/concurrent/Future;

    .line 828
    .line 829
    :cond_c
    :goto_4
    return-void

    .line 830
    nop

    .line 831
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
