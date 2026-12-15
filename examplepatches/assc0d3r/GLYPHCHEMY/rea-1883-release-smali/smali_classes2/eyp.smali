.class public final synthetic Leyp;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Landroid/view/View$OnTouchListener;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Lcom/google/android/apps/inputmethod/libs/expression/header/ConstraintHeaderViewImpl;I)V
    .locals 0

    .line 14
    iput p2, p0, Leyp;->$cid:I

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Leyp;->a:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public constructor <init>(Lezx;I[B)V
    .locals 0

    .line 1
    iput p2, p0, Leyp;->$cid:I

    .line 2
    .line 3
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Leyp;->a:Ljava/lang/Object;

    .line 7
    .line 8
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 13
    iput p2, p0, Leyp;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Leyp;->a:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Ljm;I)V
    .locals 0

    .line 12
    iput p2, p0, Leyp;->$cid:I

    iput-object p1, p0, Leyp;->a:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public constructor <init>(Lkgb;I)V
    .locals 0

    .line 15
    iput p2, p0, Leyp;->$cid:I

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Leyp;->a:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method


# virtual methods
.method public final onTouch(Landroid/view/View;Landroid/view/MotionEvent;)Z
    .locals 8

    .line 1
    iget v0, p0, Leyp;->$cid:I

    .line 2
    .line 3
    const-wide/16 v1, 0xfa

    .line 4
    .line 5
    const/4 v3, 0x4

    .line 6
    const/4 v4, 0x2

    .line 7
    const/4 v5, 0x0

    .line 8
    const/4 v6, 0x1

    .line 9
    packed-switch v0, :pswitch_data_0

    .line 10
    .line 11
    .line 12
    invoke-virtual {p2}, Landroid/view/MotionEvent;->getAction()I

    .line 13
    .line 14
    .line 15
    move-result p1

    .line 16
    if-ne p1, v6, :cond_10

    .line 17
    .line 18
    iget-object p0, p0, Leyp;->a:Ljava/lang/Object;

    .line 19
    .line 20
    check-cast p0, Lwfj;

    .line 21
    .line 22
    invoke-virtual {p0}, Lwfj;->p()Z

    .line 23
    .line 24
    .line 25
    move-result p1

    .line 26
    if-eqz p1, :cond_f

    .line 27
    .line 28
    iput-boolean v5, p0, Lwfj;->c:Z

    .line 29
    .line 30
    goto/16 :goto_4

    .line 31
    .line 32
    :pswitch_0
    invoke-virtual {p2}, Landroid/view/MotionEvent;->getAction()I

    .line 33
    .line 34
    .line 35
    move-result p1

    .line 36
    if-ne p1, v3, :cond_10

    .line 37
    .line 38
    iget-object p0, p0, Leyp;->a:Ljava/lang/Object;

    .line 39
    .line 40
    invoke-interface {p0}, Lqxh;->a()V

    .line 41
    .line 42
    .line 43
    return v5

    .line 44
    :pswitch_1
    invoke-virtual {p2}, Landroid/view/MotionEvent;->getActionMasked()I

    .line 45
    .line 46
    .line 47
    move-result p1

    .line 48
    if-ne p1, v6, :cond_c

    .line 49
    .line 50
    iget-object p0, p0, Leyp;->a:Ljava/lang/Object;

    .line 51
    .line 52
    check-cast p0, Lpta;

    .line 53
    .line 54
    invoke-virtual {p0}, Lpta;->k()V

    .line 55
    .line 56
    .line 57
    goto/16 :goto_0

    .line 58
    .line 59
    :pswitch_2
    iget-object p0, p0, Leyp;->a:Ljava/lang/Object;

    .line 60
    .line 61
    check-cast p0, Lpry;

    .line 62
    .line 63
    iget-boolean p1, p0, Lpry;->e:Z

    .line 64
    .line 65
    if-nez p1, :cond_10

    .line 66
    .line 67
    iget-object p1, p0, Lpry;->c:Landroid/graphics/Rect;

    .line 68
    .line 69
    invoke-virtual {p2}, Landroid/view/MotionEvent;->getRawX()F

    .line 70
    .line 71
    .line 72
    move-result v0

    .line 73
    float-to-int v0, v0

    .line 74
    invoke-virtual {p2}, Landroid/view/MotionEvent;->getRawY()F

    .line 75
    .line 76
    .line 77
    move-result v1

    .line 78
    float-to-int v1, v1

    .line 79
    invoke-virtual {p1, v0, v1}, Landroid/graphics/Rect;->contains(II)Z

    .line 80
    .line 81
    .line 82
    move-result p1

    .line 83
    if-nez p1, :cond_10

    .line 84
    .line 85
    invoke-virtual {p2}, Landroid/view/MotionEvent;->getAction()I

    .line 86
    .line 87
    .line 88
    move-result p1

    .line 89
    if-nez p1, :cond_10

    .line 90
    .line 91
    iget-object p1, p0, Lpry;->H:Landroid/view/View;

    .line 92
    .line 93
    if-eqz p1, :cond_10

    .line 94
    .line 95
    iget-object p0, p0, Lpry;->o:Ljava/lang/Runnable;

    .line 96
    .line 97
    invoke-virtual {p1, p0}, Landroid/view/View;->post(Ljava/lang/Runnable;)Z

    .line 98
    .line 99
    .line 100
    return v5

    .line 101
    :pswitch_3
    iget-object p0, p0, Leyp;->a:Ljava/lang/Object;

    .line 102
    .line 103
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/translate/TranslateKeyboard;

    .line 104
    .line 105
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/libs/translate/TranslateKeyboard;->d:Landroid/view/View$OnTouchListener;

    .line 106
    .line 107
    if-eqz p0, :cond_10

    .line 108
    .line 109
    invoke-interface {p0, p1, p2}, Landroid/view/View$OnTouchListener;->onTouch(Landroid/view/View;Landroid/view/MotionEvent;)Z

    .line 110
    .line 111
    .line 112
    return v5

    .line 113
    :pswitch_4
    invoke-virtual {p2}, Landroid/view/MotionEvent;->getAction()I

    .line 114
    .line 115
    .line 116
    move-result p1

    .line 117
    if-nez p1, :cond_c

    .line 118
    .line 119
    iget-object p0, p0, Leyp;->a:Ljava/lang/Object;

    .line 120
    .line 121
    check-cast p0, Lkhe;

    .line 122
    .line 123
    iget-object p0, p0, Lkhe;->b:Landroid/content/Context;

    .line 124
    .line 125
    const p1, 0x7f140958

    .line 126
    .line 127
    .line 128
    invoke-virtual {p0, p1}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 129
    .line 130
    .line 131
    move-result-object p1

    .line 132
    const p2, 0x7f1411be

    .line 133
    .line 134
    .line 135
    invoke-virtual {p0, p2}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 136
    .line 137
    .line 138
    move-result-object p2

    .line 139
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 140
    .line 141
    .line 142
    move-result-object v0

    .line 143
    new-instance v1, Lqay;

    .line 144
    .line 145
    invoke-direct {v1, v6, p0, p1, p2}, Lqay;-><init>(ILandroid/content/Context;Ljava/lang/String;Ljava/lang/CharSequence;)V

    .line 146
    .line 147
    .line 148
    const-string p0, "DisplayPolicyTransparencyDialogNotification.notifyDisplayForPreference->NotificationCenter.notify"

    .line 149
    .line 150
    invoke-static {p0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 151
    .line 152
    .line 153
    :try_start_0
    invoke-virtual {v0, v1}, Lqpm;->k(Lqph;)Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 154
    .line 155
    .line 156
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 157
    .line 158
    .line 159
    goto/16 :goto_0

    .line 160
    .line 161
    :catchall_0
    move-exception p0

    .line 162
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 163
    .line 164
    .line 165
    throw p0

    .line 166
    :pswitch_5
    iget-object p0, p0, Leyp;->a:Ljava/lang/Object;

    .line 167
    .line 168
    check-cast p0, Lkgb;

    .line 169
    .line 170
    iget-object p1, p0, Lkgb;->p:Landroid/view/ScaleGestureDetector;

    .line 171
    .line 172
    invoke-virtual {p1}, Landroid/view/ScaleGestureDetector;->isInProgress()Z

    .line 173
    .line 174
    .line 175
    move-result v0

    .line 176
    invoke-virtual {p1, p2}, Landroid/view/ScaleGestureDetector;->onTouchEvent(Landroid/view/MotionEvent;)Z

    .line 177
    .line 178
    .line 179
    move-result v5

    .line 180
    invoke-virtual {p1}, Landroid/view/ScaleGestureDetector;->isInProgress()Z

    .line 181
    .line 182
    .line 183
    move-result p1

    .line 184
    if-nez v0, :cond_10

    .line 185
    .line 186
    if-nez p1, :cond_10

    .line 187
    .line 188
    iget-object p0, p0, Lkgb;->q:Landroid/view/GestureDetector;

    .line 189
    .line 190
    invoke-virtual {p0, p2}, Landroid/view/GestureDetector;->onTouchEvent(Landroid/view/MotionEvent;)Z

    .line 191
    .line 192
    .line 193
    move-result v5

    .line 194
    return v5

    .line 195
    :pswitch_6
    invoke-virtual {p2}, Landroid/view/MotionEvent;->getAction()I

    .line 196
    .line 197
    .line 198
    move-result v0

    .line 199
    if-nez v0, :cond_0

    .line 200
    .line 201
    invoke-virtual {p1, p2}, Landroid/view/View;->requestUnbufferedDispatch(Landroid/view/MotionEvent;)V

    .line 202
    .line 203
    .line 204
    :cond_0
    iget-object p0, p0, Leyp;->a:Ljava/lang/Object;

    .line 205
    .line 206
    check-cast p0, Lkbe;

    .line 207
    .line 208
    invoke-virtual {p0, p2}, Lkbe;->D(Landroid/view/MotionEvent;)Z

    .line 209
    .line 210
    .line 211
    move-result v5

    .line 212
    return v5

    .line 213
    :pswitch_7
    iget-object p0, p0, Leyp;->a:Ljava/lang/Object;

    .line 214
    .line 215
    check-cast p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/AbstractKeyboard;

    .line 216
    .line 217
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/keyboard/impl/AbstractKeyboard;->eN()Lmrd;

    .line 218
    .line 219
    .line 220
    move-result-object v0

    .line 221
    invoke-interface {v0}, Lmrd;->v()Z

    .line 222
    .line 223
    .line 224
    move-result v0

    .line 225
    if-eqz v0, :cond_10

    .line 226
    .line 227
    invoke-virtual {p2}, Landroid/view/MotionEvent;->getAction()I

    .line 228
    .line 229
    .line 230
    move-result p2

    .line 231
    if-nez p2, :cond_10

    .line 232
    .line 233
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/keyboard/impl/AbstractKeyboard;->eN()Lmrd;

    .line 234
    .line 235
    .line 236
    move-result-object p0

    .line 237
    invoke-interface {p0, p1}, Lmrd;->l(Landroid/view/View;)V

    .line 238
    .line 239
    .line 240
    goto/16 :goto_3

    .line 241
    .line 242
    :pswitch_8
    iget-object p0, p0, Leyp;->a:Ljava/lang/Object;

    .line 243
    .line 244
    check-cast p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/AbstractKeyboard;

    .line 245
    .line 246
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/keyboard/impl/AbstractKeyboard;->eN()Lmrd;

    .line 247
    .line 248
    .line 249
    move-result-object v0

    .line 250
    invoke-interface {v0}, Lmrd;->v()Z

    .line 251
    .line 252
    .line 253
    move-result v0

    .line 254
    if-eqz v0, :cond_10

    .line 255
    .line 256
    invoke-virtual {p2}, Landroid/view/MotionEvent;->getAction()I

    .line 257
    .line 258
    .line 259
    move-result p2

    .line 260
    if-nez p2, :cond_10

    .line 261
    .line 262
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/keyboard/impl/AbstractKeyboard;->eN()Lmrd;

    .line 263
    .line 264
    .line 265
    move-result-object p0

    .line 266
    invoke-interface {p0, p1}, Lmrd;->l(Landroid/view/View;)V

    .line 267
    .line 268
    .line 269
    goto/16 :goto_3

    .line 270
    .line 271
    :pswitch_9
    iget-object p0, p0, Leyp;->a:Ljava/lang/Object;

    .line 272
    .line 273
    check-cast p0, Ljava/lang/String;

    .line 274
    .line 275
    invoke-static {p0, v6, v6}, Loyh;->a(Ljava/lang/String;ZZ)V

    .line 276
    .line 277
    .line 278
    return v5

    .line 279
    :pswitch_a
    invoke-virtual {p2}, Landroid/view/MotionEvent;->getAction()I

    .line 280
    .line 281
    .line 282
    move-result v0

    .line 283
    iget-object p0, p0, Leyp;->a:Ljava/lang/Object;

    .line 284
    .line 285
    if-nez v0, :cond_1

    .line 286
    .line 287
    invoke-static {}, Lpxk;->a()Lpxm;

    .line 288
    .line 289
    .line 290
    move-result-object p2

    .line 291
    invoke-interface {p2, p1, v5}, Lpxm;->g(Landroid/view/View;I)V

    .line 292
    .line 293
    .line 294
    invoke-virtual {p1, v6}, Landroid/view/View;->setPressed(Z)V

    .line 295
    .line 296
    .line 297
    check-cast p0, Lgzr;

    .line 298
    .line 299
    iget-object p1, p0, Lgzr;->g:Lpnq;

    .line 300
    .line 301
    sget-object p2, Lgzr;->c:Lojj;

    .line 302
    .line 303
    invoke-interface {p1, p2}, Lpnq;->O(Lojj;)V

    .line 304
    .line 305
    .line 306
    invoke-virtual {p0}, Lgzr;->a()V

    .line 307
    .line 308
    .line 309
    iget-object p1, p0, Lgzr;->h:Lycb;

    .line 310
    .line 311
    invoke-interface {p1}, Lycb;->isDone()Z

    .line 312
    .line 313
    .line 314
    move-result p1

    .line 315
    if-eqz p1, :cond_c

    .line 316
    .line 317
    iget-object p1, p0, Lgzr;->f:Lycf;

    .line 318
    .line 319
    iget-object p2, p0, Lgzr;->i:Ljava/lang/Runnable;

    .line 320
    .line 321
    sget-object v0, Lgzr;->a:Lj$/time/Duration;

    .line 322
    .line 323
    invoke-virtual {v0}, Lj$/time/Duration;->toMillis()J

    .line 324
    .line 325
    .line 326
    move-result-wide v0

    .line 327
    sget-object v2, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 328
    .line 329
    invoke-interface {p1, p2, v0, v1, v2}, Lycf;->a(Ljava/lang/Runnable;JLjava/util/concurrent/TimeUnit;)Lycd;

    .line 330
    .line 331
    .line 332
    move-result-object p1

    .line 333
    iput-object p1, p0, Lgzr;->h:Lycb;

    .line 334
    .line 335
    goto :goto_0

    .line 336
    :cond_1
    invoke-virtual {p2}, Landroid/view/MotionEvent;->getAction()I

    .line 337
    .line 338
    .line 339
    move-result v0

    .line 340
    if-ne v0, v6, :cond_2

    .line 341
    .line 342
    invoke-virtual {p1, v5}, Landroid/view/View;->setPressed(Z)V

    .line 343
    .line 344
    .line 345
    invoke-virtual {p1}, Landroid/view/View;->performClick()Z

    .line 346
    .line 347
    .line 348
    goto :goto_0

    .line 349
    :cond_2
    invoke-virtual {p2}, Landroid/view/MotionEvent;->getAction()I

    .line 350
    .line 351
    .line 352
    move-result p2

    .line 353
    const/4 v0, 0x3

    .line 354
    if-ne p2, v0, :cond_c

    .line 355
    .line 356
    check-cast p0, Lgzr;

    .line 357
    .line 358
    invoke-virtual {p0}, Lgzr;->a()V

    .line 359
    .line 360
    .line 361
    invoke-virtual {p1, v5}, Landroid/view/View;->setPressed(Z)V

    .line 362
    .line 363
    .line 364
    goto :goto_0

    .line 365
    :pswitch_b
    invoke-virtual {p2}, Landroid/view/MotionEvent;->getActionMasked()I

    .line 366
    .line 367
    .line 368
    move-result p1

    .line 369
    if-eq p1, v6, :cond_5

    .line 370
    .line 371
    if-ne p1, v4, :cond_10

    .line 372
    .line 373
    invoke-virtual {p2}, Landroid/view/MotionEvent;->getRawX()F

    .line 374
    .line 375
    .line 376
    move-result p1

    .line 377
    iget-object p0, p0, Leyp;->a:Ljava/lang/Object;

    .line 378
    .line 379
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/expression/header/ConstraintHeaderViewImpl;

    .line 380
    .line 381
    iget v0, p0, Lcom/google/android/apps/inputmethod/libs/expression/header/ConstraintHeaderViewImpl;->h:F

    .line 382
    .line 383
    sub-float/2addr p1, v0

    .line 384
    invoke-virtual {p2}, Landroid/view/MotionEvent;->getRawX()F

    .line 385
    .line 386
    .line 387
    move-result p2

    .line 388
    iput p2, p0, Lcom/google/android/apps/inputmethod/libs/expression/header/ConstraintHeaderViewImpl;->h:F

    .line 389
    .line 390
    iget-object p2, p0, Lcom/google/android/apps/inputmethod/libs/expression/header/ConstraintHeaderViewImpl;->b:Landroid/view/ViewGroup;

    .line 391
    .line 392
    invoke-virtual {p2}, Landroid/view/ViewGroup;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 393
    .line 394
    .line 395
    move-result-object p2

    .line 396
    invoke-static {p2}, Lskj;->d(Ljava/lang/Object;)Z

    .line 397
    .line 398
    .line 399
    move-result v0

    .line 400
    if-nez v0, :cond_3

    .line 401
    .line 402
    :goto_0
    goto/16 :goto_3

    .line 403
    .line 404
    :cond_3
    float-to-int p1, p1

    .line 405
    invoke-virtual {p0}, Lcom/google/android/apps/inputmethod/libs/expression/header/ConstraintHeaderViewImpl;->getLayoutDirection()I

    .line 406
    .line 407
    .line 408
    move-result v0

    .line 409
    if-ne v0, v6, :cond_4

    .line 410
    .line 411
    neg-int p1, p1

    .line 412
    :cond_4
    iget v0, p0, Lcom/google/android/apps/inputmethod/libs/expression/header/ConstraintHeaderViewImpl;->k:I

    .line 413
    .line 414
    iget p2, p2, Landroid/view/ViewGroup$LayoutParams;->width:I

    .line 415
    .line 416
    add-int/2addr p2, p1

    .line 417
    invoke-static {v0, p2}, Ljava/lang/Math;->max(II)I

    .line 418
    .line 419
    .line 420
    move-result p1

    .line 421
    invoke-virtual {p0}, Lcom/google/android/apps/inputmethod/libs/expression/header/ConstraintHeaderViewImpl;->a()I

    .line 422
    .line 423
    .line 424
    move-result p2

    .line 425
    invoke-static {p1, p2}, Ljava/lang/Math;->min(II)I

    .line 426
    .line 427
    .line 428
    move-result p1

    .line 429
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/libs/expression/header/ConstraintHeaderViewImpl;->b:Landroid/view/ViewGroup;

    .line 430
    .line 431
    invoke-static {p0, p1}, Lcom/google/android/apps/inputmethod/libs/expression/header/ConstraintHeaderViewImpl;->k(Landroid/view/View;I)V

    .line 432
    .line 433
    .line 434
    goto/16 :goto_3

    .line 435
    .line 436
    :cond_5
    iget-object p0, p0, Leyp;->a:Ljava/lang/Object;

    .line 437
    .line 438
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/expression/header/ConstraintHeaderViewImpl;

    .line 439
    .line 440
    iget-object p1, p0, Lcom/google/android/apps/inputmethod/libs/expression/header/ConstraintHeaderViewImpl;->b:Landroid/view/ViewGroup;

    .line 441
    .line 442
    invoke-virtual {p1}, Landroid/view/ViewGroup;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 443
    .line 444
    .line 445
    move-result-object p1

    .line 446
    iget p1, p1, Landroid/view/ViewGroup$LayoutParams;->width:I

    .line 447
    .line 448
    invoke-virtual {p0}, Lcom/google/android/apps/inputmethod/libs/expression/header/ConstraintHeaderViewImpl;->a()I

    .line 449
    .line 450
    .line 451
    move-result p2

    .line 452
    div-int/2addr p2, v4

    .line 453
    const/4 v0, 0x0

    .line 454
    const v1, 0x7f020011

    .line 455
    .line 456
    .line 457
    const-string v2, "ConstraintHeaderViewImpl.java"

    .line 458
    .line 459
    const-string v3, "com/google/android/apps/inputmethod/libs/expression/header/ConstraintHeaderViewImpl"

    .line 460
    .line 461
    if-gt p1, p2, :cond_8

    .line 462
    .line 463
    invoke-virtual {p0}, Lcom/google/android/apps/inputmethod/libs/expression/header/ConstraintHeaderViewImpl;->getContext()Landroid/content/Context;

    .line 464
    .line 465
    .line 466
    move-result-object p1

    .line 467
    invoke-static {p1, v1}, Landroid/animation/AnimatorInflater;->loadAnimator(Landroid/content/Context;I)Landroid/animation/Animator;

    .line 468
    .line 469
    .line 470
    move-result-object p1

    .line 471
    check-cast p1, Landroid/animation/ValueAnimator;

    .line 472
    .line 473
    iget-object p2, p0, Lcom/google/android/apps/inputmethod/libs/expression/header/ConstraintHeaderViewImpl;->b:Landroid/view/ViewGroup;

    .line 474
    .line 475
    invoke-virtual {p2}, Landroid/view/ViewGroup;->getWidth()I

    .line 476
    .line 477
    .line 478
    move-result p2

    .line 479
    iget v1, p0, Lcom/google/android/apps/inputmethod/libs/expression/header/ConstraintHeaderViewImpl;->k:I

    .line 480
    .line 481
    filled-new-array {p2, v1}, [I

    .line 482
    .line 483
    .line 484
    move-result-object p2

    .line 485
    invoke-virtual {p1, p2}, Landroid/animation/ValueAnimator;->setIntValues([I)V

    .line 486
    .line 487
    .line 488
    invoke-virtual {p0}, Lcom/google/android/apps/inputmethod/libs/expression/header/ConstraintHeaderViewImpl;->c()Lgrf;

    .line 489
    .line 490
    .line 491
    move-result-object p2

    .line 492
    if-nez p2, :cond_6

    .line 493
    .line 494
    sget-object p1, Lcom/google/android/apps/inputmethod/libs/expression/header/ConstraintHeaderViewImpl;->a:Lxin;

    .line 495
    .line 496
    invoke-virtual {p1}, Lxgw;->c()Lxhu;

    .line 497
    .line 498
    .line 499
    move-result-object p1

    .line 500
    check-cast p1, Lxij;

    .line 501
    .line 502
    const-string p2, "collapseSearchBox"

    .line 503
    .line 504
    const/16 v1, 0x24b

    .line 505
    .line 506
    invoke-interface {p1, v3, p2, v1, v2}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 507
    .line 508
    .line 509
    move-result-object p1

    .line 510
    check-cast p1, Lxij;

    .line 511
    .line 512
    const-string p2, "collapseSearchBox() : Cannot find original image resource info."

    .line 513
    .line 514
    invoke-interface {p1, p2}, Lxij;->t(Ljava/lang/String;)V

    .line 515
    .line 516
    .line 517
    goto :goto_1

    .line 518
    :cond_6
    iget p2, p2, Lgrf;->d:I

    .line 519
    .line 520
    invoke-static {p2}, Lgqi;->r(I)Lgrj;

    .line 521
    .line 522
    .line 523
    move-result-object p2

    .line 524
    invoke-virtual {p0, p1, p2}, Lcom/google/android/apps/inputmethod/libs/expression/header/ConstraintHeaderViewImpl;->e(Landroid/animation/ValueAnimator;Lgrj;)V

    .line 525
    .line 526
    .line 527
    sget-boolean p1, Lmqs;->a:Z

    .line 528
    .line 529
    if-nez p1, :cond_7

    .line 530
    .line 531
    iget-object p1, p0, Lcom/google/android/apps/inputmethod/libs/expression/header/ConstraintHeaderViewImpl;->e:Lgrx;

    .line 532
    .line 533
    invoke-interface {p1}, Lgrx;->d()Lmrd;

    .line 534
    .line 535
    .line 536
    move-result-object p1

    .line 537
    const p2, 0x7f140b16

    .line 538
    .line 539
    .line 540
    new-array v1, v5, [Ljava/lang/Object;

    .line 541
    .line 542
    invoke-interface {p1, p2, v1}, Lmrd;->e(I[Ljava/lang/Object;)V

    .line 543
    .line 544
    .line 545
    :cond_7
    :goto_1
    invoke-virtual {p0, v0}, Lcom/google/android/apps/inputmethod/libs/expression/header/ConstraintHeaderViewImpl;->setOnTouchListener(Landroid/view/View$OnTouchListener;)V

    .line 546
    .line 547
    .line 548
    goto/16 :goto_3

    .line 549
    .line 550
    :cond_8
    invoke-virtual {p0}, Lcom/google/android/apps/inputmethod/libs/expression/header/ConstraintHeaderViewImpl;->getContext()Landroid/content/Context;

    .line 551
    .line 552
    .line 553
    move-result-object p1

    .line 554
    invoke-static {p1, v1}, Landroid/animation/AnimatorInflater;->loadAnimator(Landroid/content/Context;I)Landroid/animation/Animator;

    .line 555
    .line 556
    .line 557
    move-result-object p1

    .line 558
    check-cast p1, Landroid/animation/ValueAnimator;

    .line 559
    .line 560
    iget-object p2, p0, Lcom/google/android/apps/inputmethod/libs/expression/header/ConstraintHeaderViewImpl;->b:Landroid/view/ViewGroup;

    .line 561
    .line 562
    invoke-virtual {p2}, Landroid/view/ViewGroup;->getWidth()I

    .line 563
    .line 564
    .line 565
    move-result p2

    .line 566
    invoke-virtual {p0}, Lcom/google/android/apps/inputmethod/libs/expression/header/ConstraintHeaderViewImpl;->a()I

    .line 567
    .line 568
    .line 569
    move-result v1

    .line 570
    filled-new-array {p2, v1}, [I

    .line 571
    .line 572
    .line 573
    move-result-object p2

    .line 574
    invoke-virtual {p1, p2}, Landroid/animation/ValueAnimator;->setIntValues([I)V

    .line 575
    .line 576
    .line 577
    invoke-virtual {p0}, Lcom/google/android/apps/inputmethod/libs/expression/header/ConstraintHeaderViewImpl;->c()Lgrf;

    .line 578
    .line 579
    .line 580
    move-result-object p2

    .line 581
    const-string v1, "expandSearchBox"

    .line 582
    .line 583
    if-nez p2, :cond_9

    .line 584
    .line 585
    sget-object p0, Lcom/google/android/apps/inputmethod/libs/expression/header/ConstraintHeaderViewImpl;->a:Lxin;

    .line 586
    .line 587
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 588
    .line 589
    .line 590
    move-result-object p0

    .line 591
    check-cast p0, Lxij;

    .line 592
    .line 593
    const/16 p1, 0x25e

    .line 594
    .line 595
    invoke-interface {p0, v3, v1, p1, v2}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 596
    .line 597
    .line 598
    move-result-object p0

    .line 599
    check-cast p0, Lxij;

    .line 600
    .line 601
    const-string p1, "expandSearchBox() : Cannot find original image resource info."

    .line 602
    .line 603
    invoke-interface {p0, p1}, Lxij;->t(Ljava/lang/String;)V

    .line 604
    .line 605
    .line 606
    goto :goto_3

    .line 607
    :cond_9
    iget-object v4, p0, Lcom/google/android/apps/inputmethod/libs/expression/header/ConstraintHeaderViewImpl;->e:Lgrx;

    .line 608
    .line 609
    invoke-interface {v4}, Lgrx;->b()Lgrn;

    .line 610
    .line 611
    .line 612
    move-result-object v4

    .line 613
    iget-object v4, v4, Lgrn;->a:Lgrj;

    .line 614
    .line 615
    if-nez v4, :cond_a

    .line 616
    .line 617
    sget-object v4, Lcom/google/android/apps/inputmethod/libs/expression/header/ConstraintHeaderViewImpl;->a:Lxin;

    .line 618
    .line 619
    sget-object v5, Lood;->a:Lood;

    .line 620
    .line 621
    invoke-virtual {v4, v5}, Lxin;->h(Ljava/util/logging/Level;)Lxij;

    .line 622
    .line 623
    .line 624
    move-result-object v4

    .line 625
    const-string v5, "getOriginalTextResourceInfo"

    .line 626
    .line 627
    const/16 v7, 0x279

    .line 628
    .line 629
    invoke-interface {v4, v3, v5, v7, v2}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 630
    .line 631
    .line 632
    move-result-object v4

    .line 633
    check-cast v4, Lxij;

    .line 634
    .line 635
    const-string v5, "getOriginalTextResourceInfo() : Cannot find original start element."

    .line 636
    .line 637
    invoke-interface {v4, v5}, Lxij;->t(Ljava/lang/String;)V

    .line 638
    .line 639
    .line 640
    goto :goto_2

    .line 641
    :cond_a
    iget-object v0, v4, Lgrj;->c:Lgri;

    .line 642
    .line 643
    :goto_2
    if-nez v0, :cond_b

    .line 644
    .line 645
    sget-object p0, Lcom/google/android/apps/inputmethod/libs/expression/header/ConstraintHeaderViewImpl;->a:Lxin;

    .line 646
    .line 647
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 648
    .line 649
    .line 650
    move-result-object p0

    .line 651
    check-cast p0, Lxij;

    .line 652
    .line 653
    const/16 p1, 0x263

    .line 654
    .line 655
    invoke-interface {p0, v3, v1, p1, v2}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 656
    .line 657
    .line 658
    move-result-object p0

    .line 659
    check-cast p0, Lxij;

    .line 660
    .line 661
    const-string p1, "expandSearchBox() : Cannot find original text resource info."

    .line 662
    .line 663
    invoke-interface {p0, p1}, Lxij;->t(Ljava/lang/String;)V

    .line 664
    .line 665
    .line 666
    goto :goto_3

    .line 667
    :cond_b
    iget p2, p2, Lgrf;->d:I

    .line 668
    .line 669
    iget v0, v0, Lgri;->a:I

    .line 670
    .line 671
    invoke-static {p2, v0}, Lgqi;->q(II)Lgrj;

    .line 672
    .line 673
    .line 674
    move-result-object p2

    .line 675
    invoke-virtual {p0, p1, p2}, Lcom/google/android/apps/inputmethod/libs/expression/header/ConstraintHeaderViewImpl;->e(Landroid/animation/ValueAnimator;Lgrj;)V

    .line 676
    .line 677
    .line 678
    goto :goto_3

    .line 679
    :pswitch_c
    invoke-virtual {p2}, Landroid/view/MotionEvent;->getAction()I

    .line 680
    .line 681
    .line 682
    move-result p1

    .line 683
    if-ne p1, v6, :cond_d

    .line 684
    .line 685
    iget-object p1, p0, Leyp;->a:Ljava/lang/Object;

    .line 686
    .line 687
    check-cast p1, Lezx;

    .line 688
    .line 689
    iget v0, p1, Lezx;->j:I

    .line 690
    .line 691
    iget v3, p1, Lezx;->k:I

    .line 692
    .line 693
    div-int/2addr v3, v4

    .line 694
    add-int/2addr v0, v3

    .line 695
    iget-object v3, p1, Lezx;->e:Landroid/widget/ImageView;

    .line 696
    .line 697
    invoke-virtual {v3}, Landroid/widget/ImageView;->getY()F

    .line 698
    .line 699
    .line 700
    move-result v3

    .line 701
    int-to-float v0, v0

    .line 702
    cmpl-float v0, v3, v0

    .line 703
    .line 704
    if-lez v0, :cond_d

    .line 705
    .line 706
    invoke-virtual {p1, v1, v2}, Lezx;->b(J)V

    .line 707
    .line 708
    .line 709
    :cond_c
    :goto_3
    move v5, v6

    .line 710
    goto :goto_5

    .line 711
    :cond_d
    iget-object p0, p0, Leyp;->a:Ljava/lang/Object;

    .line 712
    .line 713
    check-cast p0, Lezx;

    .line 714
    .line 715
    iget-object p0, p0, Lezx;->n:Landroid/view/GestureDetector;

    .line 716
    .line 717
    invoke-virtual {p0, p2}, Landroid/view/GestureDetector;->onTouchEvent(Landroid/view/MotionEvent;)Z

    .line 718
    .line 719
    .line 720
    move-result v5

    .line 721
    goto :goto_5

    .line 722
    :pswitch_d
    iget-object p0, p0, Leyp;->a:Ljava/lang/Object;

    .line 723
    .line 724
    check-cast p0, Lezx;

    .line 725
    .line 726
    const-wide/16 p1, 0x1f4

    .line 727
    .line 728
    invoke-virtual {p0, p1, p2}, Lezx;->b(J)V

    .line 729
    .line 730
    .line 731
    goto :goto_5

    .line 732
    :pswitch_e
    invoke-virtual {p2}, Landroid/view/MotionEvent;->getAction()I

    .line 733
    .line 734
    .line 735
    move-result p1

    .line 736
    invoke-virtual {p2}, Landroid/view/MotionEvent;->getX()F

    .line 737
    .line 738
    .line 739
    move-result v0

    .line 740
    float-to-int v0, v0

    .line 741
    invoke-virtual {p2}, Landroid/view/MotionEvent;->getY()F

    .line 742
    .line 743
    .line 744
    move-result p2

    .line 745
    float-to-int p2, p2

    .line 746
    if-nez p1, :cond_e

    .line 747
    .line 748
    iget-object p0, p0, Leyp;->a:Ljava/lang/Object;

    .line 749
    .line 750
    check-cast p0, Ljm;

    .line 751
    .line 752
    iget-object p1, p0, Ljm;->p:Landroid/widget/PopupWindow;

    .line 753
    .line 754
    if-eqz p1, :cond_10

    .line 755
    .line 756
    invoke-virtual {p1}, Landroid/widget/PopupWindow;->isShowing()Z

    .line 757
    .line 758
    .line 759
    move-result v3

    .line 760
    if-eqz v3, :cond_10

    .line 761
    .line 762
    if-ltz v0, :cond_10

    .line 763
    .line 764
    invoke-virtual {p1}, Landroid/widget/PopupWindow;->getWidth()I

    .line 765
    .line 766
    .line 767
    move-result v3

    .line 768
    if-ge v0, v3, :cond_10

    .line 769
    .line 770
    if-ltz p2, :cond_10

    .line 771
    .line 772
    invoke-virtual {p1}, Landroid/widget/PopupWindow;->getHeight()I

    .line 773
    .line 774
    .line 775
    move-result p1

    .line 776
    if-ge p2, p1, :cond_10

    .line 777
    .line 778
    iget-object p1, p0, Ljm;->n:Landroid/os/Handler;

    .line 779
    .line 780
    iget-object p0, p0, Ljm;->q:Lan;

    .line 781
    .line 782
    invoke-virtual {p1, p0, v1, v2}, Landroid/os/Handler;->postDelayed(Ljava/lang/Runnable;J)Z

    .line 783
    .line 784
    .line 785
    goto :goto_5

    .line 786
    :cond_e
    if-ne p1, v6, :cond_10

    .line 787
    .line 788
    iget-object p0, p0, Leyp;->a:Ljava/lang/Object;

    .line 789
    .line 790
    check-cast p0, Ljm;

    .line 791
    .line 792
    iget-object p1, p0, Ljm;->q:Lan;

    .line 793
    .line 794
    iget-object p0, p0, Ljm;->n:Landroid/os/Handler;

    .line 795
    .line 796
    invoke-virtual {p0, p1}, Landroid/os/Handler;->removeCallbacks(Ljava/lang/Runnable;)V

    .line 797
    .line 798
    .line 799
    goto :goto_5

    .line 800
    :pswitch_f
    invoke-virtual {p2}, Landroid/view/MotionEvent;->getAction()I

    .line 801
    .line 802
    .line 803
    move-result p1

    .line 804
    if-ne p1, v3, :cond_10

    .line 805
    .line 806
    iget-object p0, p0, Leyp;->a:Ljava/lang/Object;

    .line 807
    .line 808
    check-cast p0, Leyr;

    .line 809
    .line 810
    invoke-virtual {p0}, Leyr;->j()V

    .line 811
    .line 812
    .line 813
    goto :goto_5

    .line 814
    :cond_f
    :goto_4
    invoke-virtual {p0}, Lwfj;->m()V

    .line 815
    .line 816
    .line 817
    invoke-virtual {p0}, Lwfj;->n()V

    .line 818
    .line 819
    .line 820
    :cond_10
    :goto_5
    return v5

    .line 821
    :pswitch_data_0
    .packed-switch 0x0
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
