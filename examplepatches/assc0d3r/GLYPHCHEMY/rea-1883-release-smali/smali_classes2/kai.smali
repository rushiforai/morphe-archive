.class public final synthetic Lkai;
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
    iput p2, p0, Lkai;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lkai;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final run()V
    .locals 10

    .line 1
    iget v0, p0, Lkai;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const/4 v2, 0x0

    .line 5
    const/4 v3, 0x1

    .line 6
    packed-switch v0, :pswitch_data_0

    .line 7
    .line 8
    .line 9
    iget-object p0, p0, Lkai;->a:Ljava/lang/Object;

    .line 10
    .line 11
    check-cast p0, Landroid/content/Context;

    .line 12
    .line 13
    invoke-static {p0}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->getInstance(Landroid/content/Context;)Lcom/google/android/libraries/inputmethod/module/ModuleManager;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    const-class v0, Lkdv;

    .line 18
    .line 19
    invoke-virtual {p0, v0}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->b(Ljava/lang/Class;)Lqkk;

    .line 20
    .line 21
    .line 22
    move-result-object p0

    .line 23
    check-cast p0, Lkdv;

    .line 24
    .line 25
    if-eqz p0, :cond_7

    .line 26
    .line 27
    invoke-interface {p0}, Lkdv;->e()V

    .line 28
    .line 29
    .line 30
    return-void

    .line 31
    :pswitch_0
    sput-boolean v1, Lkdm;->a:Z

    .line 32
    .line 33
    iget-object p0, p0, Lkai;->a:Ljava/lang/Object;

    .line 34
    .line 35
    check-cast p0, Lkdm;

    .line 36
    .line 37
    iget-object p0, p0, Lkdm;->b:Landroid/content/Context;

    .line 38
    .line 39
    invoke-static {p0}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 40
    .line 41
    .line 42
    move-result-object p0

    .line 43
    const v0, 0x7f14099f

    .line 44
    .line 45
    .line 46
    invoke-virtual {p0, v0, v3}, Lcgm;->q(IZ)V

    .line 47
    .line 48
    .line 49
    return-void

    .line 50
    :pswitch_1
    iget-object p0, p0, Lkai;->a:Ljava/lang/Object;

    .line 51
    .line 52
    check-cast p0, Lmvt;

    .line 53
    .line 54
    invoke-virtual {p0}, Lmvt;->v()V

    .line 55
    .line 56
    .line 57
    return-void

    .line 58
    :pswitch_2
    iget-object p0, p0, Lkai;->a:Ljava/lang/Object;

    .line 59
    .line 60
    check-cast p0, Lkcx;

    .line 61
    .line 62
    iget-boolean v0, p0, Lkcx;->h:Z

    .line 63
    .line 64
    if-nez v0, :cond_7

    .line 65
    .line 66
    iget-object v0, p0, Lkcx;->c:Lkbl;

    .line 67
    .line 68
    sget-object v1, Lxed;->a:Lwyx;

    .line 69
    .line 70
    invoke-virtual {p0, v0, v1}, Lkcx;->a(Lkbl;Lwyx;)V

    .line 71
    .line 72
    .line 73
    return-void

    .line 74
    :pswitch_3
    sget-object v0, Lnqi;->a:Lnqi;

    .line 75
    .line 76
    new-instance v1, Lkai;

    .line 77
    .line 78
    iget-object p0, p0, Lkai;->a:Ljava/lang/Object;

    .line 79
    .line 80
    const/16 v2, 0xf

    .line 81
    .line 82
    invoke-direct {v1, p0, v2}, Lkai;-><init>(Ljava/lang/Object;I)V

    .line 83
    .line 84
    .line 85
    invoke-interface {v0, v1}, Lycf;->execute(Ljava/lang/Runnable;)V

    .line 86
    .line 87
    .line 88
    return-void

    .line 89
    :pswitch_4
    iget-object p0, p0, Lkai;->a:Ljava/lang/Object;

    .line 90
    .line 91
    check-cast p0, Lkcx;

    .line 92
    .line 93
    iget-boolean v0, p0, Lkcx;->h:Z

    .line 94
    .line 95
    if-nez v0, :cond_7

    .line 96
    .line 97
    iget-object v0, p0, Lkcx;->d:Ljava/util/Set;

    .line 98
    .line 99
    invoke-interface {v0}, Ljava/util/Set;->isEmpty()Z

    .line 100
    .line 101
    .line 102
    move-result v0

    .line 103
    if-nez v0, :cond_7

    .line 104
    .line 105
    iput-boolean v3, p0, Lkcx;->g:Z

    .line 106
    .line 107
    invoke-virtual {p0}, Lkcx;->b()V

    .line 108
    .line 109
    .line 110
    return-void

    .line 111
    :pswitch_5
    iget-object p0, p0, Lkai;->a:Ljava/lang/Object;

    .line 112
    .line 113
    check-cast p0, Lkcw;

    .line 114
    .line 115
    iget-boolean v0, p0, Lkcw;->f:Z

    .line 116
    .line 117
    if-nez v0, :cond_7

    .line 118
    .line 119
    iget-object v0, p0, Lkcw;->b:Ljava/util/Set;

    .line 120
    .line 121
    invoke-interface {v0}, Ljava/util/Set;->isEmpty()Z

    .line 122
    .line 123
    .line 124
    move-result v0

    .line 125
    if-nez v0, :cond_7

    .line 126
    .line 127
    iput-boolean v3, p0, Lkcw;->e:Z

    .line 128
    .line 129
    invoke-virtual {p0}, Lkcw;->b()V

    .line 130
    .line 131
    .line 132
    return-void

    .line 133
    :pswitch_6
    sget-object v0, Lnqi;->a:Lnqi;

    .line 134
    .line 135
    new-instance v1, Lkai;

    .line 136
    .line 137
    iget-object p0, p0, Lkai;->a:Ljava/lang/Object;

    .line 138
    .line 139
    const/16 v2, 0xe

    .line 140
    .line 141
    invoke-direct {v1, p0, v2}, Lkai;-><init>(Ljava/lang/Object;I)V

    .line 142
    .line 143
    .line 144
    invoke-interface {v0, v1}, Lycf;->execute(Ljava/lang/Runnable;)V

    .line 145
    .line 146
    .line 147
    return-void

    .line 148
    :pswitch_7
    sget-object v0, Lnqi;->a:Lnqi;

    .line 149
    .line 150
    new-instance v1, Lkai;

    .line 151
    .line 152
    iget-object p0, p0, Lkai;->a:Ljava/lang/Object;

    .line 153
    .line 154
    const/16 v2, 0xb

    .line 155
    .line 156
    invoke-direct {v1, p0, v2}, Lkai;-><init>(Ljava/lang/Object;I)V

    .line 157
    .line 158
    .line 159
    invoke-interface {v0, v1}, Lycf;->execute(Ljava/lang/Runnable;)V

    .line 160
    .line 161
    .line 162
    return-void

    .line 163
    :pswitch_8
    iget-object p0, p0, Lkai;->a:Ljava/lang/Object;

    .line 164
    .line 165
    check-cast p0, Lkcv;

    .line 166
    .line 167
    iget-boolean v0, p0, Lkcv;->g:Z

    .line 168
    .line 169
    if-nez v0, :cond_7

    .line 170
    .line 171
    iget-object v0, p0, Lkcv;->c:Ljava/util/Set;

    .line 172
    .line 173
    invoke-interface {v0}, Ljava/util/Set;->isEmpty()Z

    .line 174
    .line 175
    .line 176
    move-result v0

    .line 177
    if-nez v0, :cond_7

    .line 178
    .line 179
    iput-boolean v3, p0, Lkcv;->f:Z

    .line 180
    .line 181
    invoke-virtual {p0}, Lkcv;->b()V

    .line 182
    .line 183
    .line 184
    return-void

    .line 185
    :pswitch_9
    iget-object p0, p0, Lkai;->a:Ljava/lang/Object;

    .line 186
    .line 187
    check-cast p0, Lkco;

    .line 188
    .line 189
    iget-object p0, p0, Lkco;->d:Lcom/google/android/apps/inputmethod/libs/superinsert/impl/SuperInsertKeyboardPanel;

    .line 190
    .line 191
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/libs/superinsert/impl/SuperInsertKeyboardPanel;->i:Landroid/view/View;

    .line 192
    .line 193
    if-eqz p0, :cond_7

    .line 194
    .line 195
    const/16 v0, 0x40

    .line 196
    .line 197
    invoke-virtual {p0, v0, v2}, Landroid/view/View;->performAccessibilityAction(ILandroid/os/Bundle;)Z

    .line 198
    .line 199
    .line 200
    return-void

    .line 201
    :pswitch_a
    iget-object p0, p0, Lkai;->a:Ljava/lang/Object;

    .line 202
    .line 203
    check-cast p0, Lkcn;

    .line 204
    .line 205
    invoke-virtual {p0}, Lkcn;->a()V

    .line 206
    .line 207
    .line 208
    return-void

    .line 209
    :pswitch_b
    iget-object p0, p0, Lkai;->a:Ljava/lang/Object;

    .line 210
    .line 211
    check-cast p0, Lkch;

    .line 212
    .line 213
    iput-boolean v1, p0, Lkch;->u:Z

    .line 214
    .line 215
    return-void

    .line 216
    :pswitch_c
    iget-object p0, p0, Lkai;->a:Ljava/lang/Object;

    .line 217
    .line 218
    check-cast p0, Lmvt;

    .line 219
    .line 220
    invoke-virtual {p0}, Lmvt;->v()V

    .line 221
    .line 222
    .line 223
    return-void

    .line 224
    :pswitch_d
    iget-object p0, p0, Lkai;->a:Ljava/lang/Object;

    .line 225
    .line 226
    check-cast p0, Lkbe;

    .line 227
    .line 228
    iget-object v0, p0, Lkbe;->n:Lkar;

    .line 229
    .line 230
    invoke-virtual {v0}, Lkar;->d()Z

    .line 231
    .line 232
    .line 233
    move-result v0

    .line 234
    if-nez v0, :cond_7

    .line 235
    .line 236
    iget-object v0, p0, Lkbe;->l:Lrjs;

    .line 237
    .line 238
    if-eqz v0, :cond_7

    .line 239
    .line 240
    iget-boolean v2, p0, Lkbe;->k:Z

    .line 241
    .line 242
    if-eqz v2, :cond_0

    .line 243
    .line 244
    iget-object v2, p0, Lkbe;->e:Lkao;

    .line 245
    .line 246
    iput-boolean v1, v2, Lkao;->u:Z

    .line 247
    .line 248
    iget-object v2, v2, Lkao;->v:Ljava/lang/String;

    .line 249
    .line 250
    invoke-interface {v0, v2}, Lrjs;->finishConnectionlessStylusHandwriting(Ljava/lang/CharSequence;)V

    .line 251
    .line 252
    .line 253
    sget-object v0, Lkbe;->a:Lxhg;

    .line 254
    .line 255
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 256
    .line 257
    .line 258
    move-result-object v0

    .line 259
    check-cast v0, Lxhd;

    .line 260
    .line 261
    const-string v3, "com/google/android/apps/inputmethod/libs/stylus/StylusModule"

    .line 262
    .line 263
    const-string v4, "<init>"

    .line 264
    .line 265
    const/16 v5, 0xfa

    .line 266
    .line 267
    const-string v6, "StylusModule.java"

    .line 268
    .line 269
    invoke-interface {v0, v3, v4, v5, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 270
    .line 271
    .line 272
    move-result-object v0

    .line 273
    check-cast v0, Lxhd;

    .line 274
    .line 275
    invoke-static {v2}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 276
    .line 277
    .line 278
    move-result v2

    .line 279
    invoke-static {v2}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 280
    .line 281
    .line 282
    move-result-object v2

    .line 283
    const-string v3, "finishConnectionlessStylusHandwriting with text %b"

    .line 284
    .line 285
    invoke-interface {v0, v3, v2}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 286
    .line 287
    .line 288
    iput-boolean v1, p0, Lkbe;->k:Z

    .line 289
    .line 290
    invoke-virtual {p0}, Lkbe;->A()V

    .line 291
    .line 292
    .line 293
    return-void

    .line 294
    :cond_0
    invoke-interface {v0}, Lrjs;->finishStylusHandwriting()V

    .line 295
    .line 296
    .line 297
    return-void

    .line 298
    :pswitch_e
    iget-object p0, p0, Lkai;->a:Ljava/lang/Object;

    .line 299
    .line 300
    check-cast p0, Lkbe;

    .line 301
    .line 302
    invoke-virtual {p0}, Lkbe;->C()V

    .line 303
    .line 304
    .line 305
    return-void

    .line 306
    :pswitch_f
    iget-object v1, p0, Lkai;->a:Ljava/lang/Object;

    .line 307
    .line 308
    move-object v5, v1

    .line 309
    check-cast v5, Lkay;

    .line 310
    .line 311
    iget-object p0, v5, Lkay;->a:Lcom/google/android/libraries/handwriting/classifiers/ScribeRecognizerJNI;

    .line 312
    .line 313
    if-nez p0, :cond_1

    .line 314
    .line 315
    invoke-virtual {v5}, Lkay;->i()V

    .line 316
    .line 317
    .line 318
    iget-object p0, v5, Lkay;->a:Lcom/google/android/libraries/handwriting/classifiers/ScribeRecognizerJNI;

    .line 319
    .line 320
    if-eqz p0, :cond_7

    .line 321
    .line 322
    :cond_1
    new-instance v8, Lmqo;

    .line 323
    .line 324
    invoke-direct {v8}, Lmqo;-><init>()V

    .line 325
    .line 326
    .line 327
    new-instance p0, Lcom/google/android/libraries/handwriting/classifiers/ScribeRecognizerJNI$ScribeContext;

    .line 328
    .line 329
    invoke-direct {p0}, Lcom/google/android/libraries/handwriting/classifiers/ScribeRecognizerJNI$ScribeContext;-><init>()V

    .line 330
    .line 331
    .line 332
    monitor-enter v1

    .line 333
    :try_start_0
    move-object v0, v1

    .line 334
    check-cast v0, Lkay;

    .line 335
    .line 336
    iget-boolean v9, v0, Lkay;->g:Z

    .line 337
    .line 338
    move-object v0, v1

    .line 339
    check-cast v0, Lkay;

    .line 340
    .line 341
    iget-object v0, v0, Lkay;->a:Lcom/google/android/libraries/handwriting/classifiers/ScribeRecognizerJNI;

    .line 342
    .line 343
    move-object v2, v1

    .line 344
    check-cast v2, Lkay;

    .line 345
    .line 346
    iget-boolean v2, v2, Lkay;->j:Z

    .line 347
    .line 348
    if-nez v2, :cond_4

    .line 349
    .line 350
    if-eqz v0, :cond_4

    .line 351
    .line 352
    move-object v2, v1

    .line 353
    check-cast v2, Lkay;

    .line 354
    .line 355
    iget v2, v2, Lkay;->e:I

    .line 356
    .line 357
    move-object v4, v1

    .line 358
    check-cast v4, Lkay;

    .line 359
    .line 360
    iget-object v4, v4, Lkay;->f:Lmqo;

    .line 361
    .line 362
    invoke-virtual {v4}, Lmqo;->size()I

    .line 363
    .line 364
    .line 365
    move-result v6

    .line 366
    if-lt v2, v6, :cond_2

    .line 367
    .line 368
    monitor-exit v1

    .line 369
    return-void

    .line 370
    :cond_2
    move-object v2, v1

    .line 371
    check-cast v2, Lkay;

    .line 372
    .line 373
    iget v2, v2, Lkay;->e:I

    .line 374
    .line 375
    invoke-virtual {v4}, Lmqo;->size()I

    .line 376
    .line 377
    .line 378
    move-result v6

    .line 379
    invoke-virtual {v4, v2, v6}, Lmqo;->subList(II)Ljava/util/List;

    .line 380
    .line 381
    .line 382
    move-result-object v2

    .line 383
    invoke-virtual {v8, v2}, Lmqo;->addAll(Ljava/util/Collection;)Z

    .line 384
    .line 385
    .line 386
    iget-object v2, v4, Lmqo;->e:Ljava/lang/String;

    .line 387
    .line 388
    iput-object v2, v8, Lmqo;->e:Ljava/lang/String;

    .line 389
    .line 390
    move-object v2, v1

    .line 391
    check-cast v2, Lkay;

    .line 392
    .line 393
    iget-object v2, v2, Lkay;->h:Lcom/google/android/libraries/handwriting/classifiers/ScribeRecognizerJNI$ScribeContext;

    .line 394
    .line 395
    iget-object v4, v2, Lcom/google/android/libraries/handwriting/classifiers/ScribeRecognizerJNI$ScribeContext;->preContext:Ljava/lang/String;

    .line 396
    .line 397
    iput-object v4, p0, Lcom/google/android/libraries/handwriting/classifiers/ScribeRecognizerJNI$ScribeContext;->preContext:Ljava/lang/String;

    .line 398
    .line 399
    iget v4, v2, Lcom/google/android/libraries/handwriting/classifiers/ScribeRecognizerJNI$ScribeContext;->scaledHandwritingSlop:I

    .line 400
    .line 401
    iput v4, p0, Lcom/google/android/libraries/handwriting/classifiers/ScribeRecognizerJNI$ScribeContext;->scaledHandwritingSlop:I

    .line 402
    .line 403
    iget-object v4, v2, Lcom/google/android/libraries/handwriting/classifiers/ScribeRecognizerJNI$ScribeContext;->editTextBounds:Landroid/graphics/RectF;

    .line 404
    .line 405
    invoke-virtual {v4}, Landroid/graphics/RectF;->isEmpty()Z

    .line 406
    .line 407
    .line 408
    move-result v4

    .line 409
    if-nez v4, :cond_3

    .line 410
    .line 411
    iget-object v4, p0, Lcom/google/android/libraries/handwriting/classifiers/ScribeRecognizerJNI$ScribeContext;->editTextBounds:Landroid/graphics/RectF;

    .line 412
    .line 413
    iget-object v6, v2, Lcom/google/android/libraries/handwriting/classifiers/ScribeRecognizerJNI$ScribeContext;->editTextBounds:Landroid/graphics/RectF;

    .line 414
    .line 415
    invoke-virtual {v4, v6}, Landroid/graphics/RectF;->set(Landroid/graphics/RectF;)V

    .line 416
    .line 417
    .line 418
    :cond_3
    iget-object v4, p0, Lcom/google/android/libraries/handwriting/classifiers/ScribeRecognizerJNI$ScribeContext;->lineBounds:Ljava/util/ArrayList;

    .line 419
    .line 420
    iget-object v2, v2, Lcom/google/android/libraries/handwriting/classifiers/ScribeRecognizerJNI$ScribeContext;->lineBounds:Ljava/util/ArrayList;

    .line 421
    .line 422
    invoke-virtual {v4, v2}, Ljava/util/ArrayList;->addAll(Ljava/util/Collection;)Z

    .line 423
    .line 424
    .line 425
    move-object v2, v1

    .line 426
    check-cast v2, Lkay;

    .line 427
    .line 428
    iput-boolean v3, v2, Lkay;->j:Z

    .line 429
    .line 430
    move-object v2, v1

    .line 431
    check-cast v2, Lkay;

    .line 432
    .line 433
    iget v6, v2, Lkay;->e:I

    .line 434
    .line 435
    monitor-exit v1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 436
    invoke-static {v8}, Lotv;->v(Lmqo;)[[[F

    .line 437
    .line 438
    .line 439
    move-result-object v1

    .line 440
    iget-object v2, v0, Lcom/google/android/libraries/handwriting/classifiers/ScribeRecognizerJNI;->a:Ljava/util/concurrent/atomic/AtomicLong;

    .line 441
    .line 442
    invoke-virtual {v2}, Ljava/util/concurrent/atomic/AtomicLong;->get()J

    .line 443
    .line 444
    .line 445
    move-result-wide v2

    .line 446
    invoke-virtual {v0, v2, v3, v1, p0}, Lcom/google/android/libraries/handwriting/classifiers/ScribeRecognizerJNI;->callNativeRecognizer(J[[[FLcom/google/android/libraries/handwriting/classifiers/ScribeRecognizerJNI$ScribeContext;)Lcom/google/android/libraries/handwriting/classifiers/ScribeRecognizerJNI$ScribeRecognitionResult;

    .line 447
    .line 448
    .line 449
    move-result-object v7

    .line 450
    iget-object p0, v5, Lkay;->c:Ljava/util/concurrent/ExecutorService;

    .line 451
    .line 452
    new-instance v4, Lkaw;

    .line 453
    .line 454
    invoke-direct/range {v4 .. v9}, Lkaw;-><init>(Lkay;ILcom/google/android/libraries/handwriting/classifiers/ScribeRecognizerJNI$ScribeRecognitionResult;Lmqo;Z)V

    .line 455
    .line 456
    .line 457
    invoke-interface {p0, v4}, Ljava/util/concurrent/ExecutorService;->execute(Ljava/lang/Runnable;)V

    .line 458
    .line 459
    .line 460
    goto :goto_2

    .line 461
    :cond_4
    :try_start_1
    monitor-exit v1

    .line 462
    goto :goto_2

    .line 463
    :goto_0
    monitor-exit v1
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 464
    throw p0

    .line 465
    :catchall_0
    move-exception v0

    .line 466
    move-object p0, v0

    .line 467
    goto :goto_0

    .line 468
    :pswitch_10
    iget-object p0, p0, Lkai;->a:Ljava/lang/Object;

    .line 469
    .line 470
    check-cast p0, Lkay;

    .line 471
    .line 472
    invoke-virtual {p0}, Lkay;->i()V

    .line 473
    .line 474
    .line 475
    goto :goto_2

    .line 476
    :pswitch_11
    iget-object p0, p0, Lkai;->a:Ljava/lang/Object;

    .line 477
    .line 478
    check-cast p0, Lacjv;

    .line 479
    .line 480
    invoke-virtual {p0}, Lacjv;->V()V

    .line 481
    .line 482
    .line 483
    goto :goto_2

    .line 484
    :pswitch_12
    iget-object p0, p0, Lkai;->a:Ljava/lang/Object;

    .line 485
    .line 486
    check-cast p0, Lnpf;

    .line 487
    .line 488
    iget-object p0, p0, Lnpf;->a:Ljava/lang/Object;

    .line 489
    .line 490
    check-cast p0, Ljzx;

    .line 491
    .line 492
    iget-object p0, p0, Ljzx;->c:Lkaa;

    .line 493
    .line 494
    if-eqz p0, :cond_7

    .line 495
    .line 496
    invoke-virtual {p0, v2}, Lkaa;->b(Ljzw;)V

    .line 497
    .line 498
    .line 499
    goto :goto_2

    .line 500
    :pswitch_13
    iget-object p0, p0, Lkai;->a:Ljava/lang/Object;

    .line 501
    .line 502
    check-cast p0, Lkao;

    .line 503
    .line 504
    iget-object v0, p0, Lkao;->k:Landroid/os/CancellationSignal;

    .line 505
    .line 506
    if-eqz v0, :cond_7

    .line 507
    .line 508
    iget-object v4, p0, Lkao;->n:Lkau;

    .line 509
    .line 510
    iget-boolean v5, v4, Lkau;->c:Z

    .line 511
    .line 512
    if-eqz v5, :cond_5

    .line 513
    .line 514
    iget-object v5, v4, Lkau;->a:Landroid/os/CancellationSignal;

    .line 515
    .line 516
    if-ne v0, v5, :cond_6

    .line 517
    .line 518
    iget-object v0, v4, Lkau;->b:Lpfg;

    .line 519
    .line 520
    const-string v5, ""

    .line 521
    .line 522
    invoke-interface {v0, v5, v3, v2}, Lpfg;->E(Ljava/lang/CharSequence;ILjava/lang/Object;)V

    .line 523
    .line 524
    .line 525
    iget-object v0, v4, Lkau;->e:Ljava/util/function/Consumer;

    .line 526
    .line 527
    new-instance v5, Lqey;

    .line 528
    .line 529
    const v6, -0xaae62

    .line 530
    .line 531
    .line 532
    const v7, 0x7fffffff

    .line 533
    .line 534
    .line 535
    invoke-direct {v5, v6, v2, v2, v7}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 536
    .line 537
    .line 538
    invoke-static {v5}, Lojj;->d(Lqey;)Lojj;

    .line 539
    .line 540
    .line 541
    move-result-object v5

    .line 542
    invoke-static {v0, v5}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Consumer;Ljava/lang/Object;)V

    .line 543
    .line 544
    .line 545
    iput-object v2, v4, Lkau;->a:Landroid/os/CancellationSignal;

    .line 546
    .line 547
    iput v3, v4, Lkau;->g:I

    .line 548
    .line 549
    goto :goto_1

    .line 550
    :cond_5
    invoke-virtual {v0}, Landroid/os/CancellationSignal;->cancel()V

    .line 551
    .line 552
    .line 553
    :cond_6
    :goto_1
    iget-object v0, v4, Lkau;->f:Lqhw;

    .line 554
    .line 555
    sget-object v3, Lrlj;->j:Lrlj;

    .line 556
    .line 557
    new-array v1, v1, [Ljava/lang/Object;

    .line 558
    .line 559
    invoke-interface {v0, v3, v1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 560
    .line 561
    .line 562
    iput-object v2, p0, Lkao;->k:Landroid/os/CancellationSignal;

    .line 563
    .line 564
    :cond_7
    :goto_2
    return-void

    .line 565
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
