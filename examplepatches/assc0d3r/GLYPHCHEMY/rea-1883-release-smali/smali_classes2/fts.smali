.class public final synthetic Lfts;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/function/Consumer;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Lfts;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lfts;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final accept(Ljava/lang/Object;)V
    .locals 10

    .line 1
    iget v0, p0, Lfts;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    const/4 v2, 0x0

    .line 5
    packed-switch v0, :pswitch_data_0

    .line 6
    .line 7
    .line 8
    move-object v4, p1

    .line 9
    move-object p1, v4

    .line 10
    check-cast p1, Lojj;

    .line 11
    .line 12
    iget-object p0, p0, Lfts;->a:Ljava/lang/Object;

    .line 13
    .line 14
    invoke-interface {p0, p1}, Lozz;->h(Lojj;)V

    .line 15
    .line 16
    .line 17
    return-void

    .line 18
    :pswitch_0
    check-cast p1, Lozm;

    .line 19
    .line 20
    iget-object p0, p0, Lfts;->a:Ljava/lang/Object;

    .line 21
    .line 22
    check-cast p0, Lcom/google/android/libraries/inputmethod/ime/AbstractIme;

    .line 23
    .line 24
    invoke-virtual {p0, p1, v1}, Lcom/google/android/libraries/inputmethod/ime/AbstractIme;->t(Lozm;Z)V

    .line 25
    .line 26
    .line 27
    return-void

    .line 28
    :pswitch_1
    check-cast p1, Ljava/lang/Integer;

    .line 29
    .line 30
    invoke-virtual {p1}, Ljava/lang/Integer;->intValue()I

    .line 31
    .line 32
    .line 33
    iget-object p0, p0, Lfts;->a:Ljava/lang/Object;

    .line 34
    .line 35
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/handwriting/ime/HandwritingIme;

    .line 36
    .line 37
    iget-boolean p1, p0, Lcom/google/android/apps/inputmethod/libs/handwriting/ime/HandwritingIme;->q:Z

    .line 38
    .line 39
    if-nez p1, :cond_3

    .line 40
    .line 41
    iget-object p1, p0, Lcom/google/android/apps/inputmethod/libs/handwriting/ime/HandwritingIme;->n:Lhil;

    .line 42
    .line 43
    if-eqz p1, :cond_3

    .line 44
    .line 45
    invoke-static {p1}, Lnia;->a(Ljava/lang/AutoCloseable;)V

    .line 46
    .line 47
    .line 48
    const/4 p1, 0x0

    .line 49
    iput-object p1, p0, Lcom/google/android/apps/inputmethod/libs/handwriting/ime/HandwritingIme;->n:Lhil;

    .line 50
    .line 51
    iput v1, p0, Lcom/google/android/apps/inputmethod/libs/handwriting/ime/HandwritingIme;->s:I

    .line 52
    .line 53
    return-void

    .line 54
    :pswitch_2
    check-cast p1, Lxrk;

    .line 55
    .line 56
    iget-object p0, p0, Lfts;->a:Ljava/lang/Object;

    .line 57
    .line 58
    check-cast p0, Laawz;

    .line 59
    .line 60
    invoke-virtual {p0}, Laawz;->O()V

    .line 61
    .line 62
    .line 63
    iget-object p0, p0, Laawz;->b:Laaxe;

    .line 64
    .line 65
    check-cast p0, Lzkz;

    .line 66
    .line 67
    sget-object v0, Lzkz;->a:Lzkz;

    .line 68
    .line 69
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 70
    .line 71
    .line 72
    iget-object v0, p0, Lzkz;->n:Laaxu;

    .line 73
    .line 74
    invoke-interface {v0}, Laaxu;->c()Z

    .line 75
    .line 76
    .line 77
    move-result v1

    .line 78
    if-nez v1, :cond_0

    .line 79
    .line 80
    invoke-static {v0}, Laaxe;->E(Laaxu;)Laaxu;

    .line 81
    .line 82
    .line 83
    move-result-object v0

    .line 84
    iput-object v0, p0, Lzkz;->n:Laaxu;

    .line 85
    .line 86
    :cond_0
    iget-object p0, p0, Lzkz;->n:Laaxu;

    .line 87
    .line 88
    invoke-interface {p0, p1}, Laaxu;->add(Ljava/lang/Object;)Z

    .line 89
    .line 90
    .line 91
    return-void

    .line 92
    :pswitch_3
    check-cast p1, Ljava/lang/Integer;

    .line 93
    .line 94
    sget-object p1, Lhat;->a:Lxhg;

    .line 95
    .line 96
    iget-object p0, p0, Lfts;->a:Ljava/lang/Object;

    .line 97
    .line 98
    check-cast p0, Lvlt;

    .line 99
    .line 100
    invoke-virtual {p0}, Lvlt;->d()V

    .line 101
    .line 102
    .line 103
    return-void

    .line 104
    :pswitch_4
    check-cast p1, Ljava/lang/Iterable;

    .line 105
    .line 106
    iget-object p0, p0, Lfts;->a:Ljava/lang/Object;

    .line 107
    .line 108
    check-cast p0, Lgzy;

    .line 109
    .line 110
    iget-object v0, p0, Lgzy;->c:Landroid/support/v7/widget/RecyclerView;

    .line 111
    .line 112
    if-eqz v0, :cond_3

    .line 113
    .line 114
    iget-boolean v1, v0, Landroid/support/v7/widget/RecyclerView;->o:Z

    .line 115
    .line 116
    if-eqz v1, :cond_3

    .line 117
    .line 118
    iget-object v0, v0, Landroid/support/v7/widget/RecyclerView;->k:Ljx;

    .line 119
    .line 120
    if-eqz v0, :cond_3

    .line 121
    .line 122
    instance-of v1, v0, Lreh;

    .line 123
    .line 124
    if-eqz v1, :cond_1

    .line 125
    .line 126
    check-cast v0, Lreh;

    .line 127
    .line 128
    iget-object p0, p0, Lgzy;->a:Ljava/lang/Class;

    .line 129
    .line 130
    invoke-virtual {v0, p0, p1}, Lreh;->G(Ljava/lang/Class;Ljava/lang/Iterable;)V

    .line 131
    .line 132
    .line 133
    return-void

    .line 134
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 135
    .line 136
    const-string p1, "InfiniteScrollListener can only be used with a BindingAdapter"

    .line 137
    .line 138
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 139
    .line 140
    .line 141
    throw p0

    .line 142
    :pswitch_5
    check-cast p1, Ljava/lang/Throwable;

    .line 143
    .line 144
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 145
    .line 146
    .line 147
    new-instance v0, Lgxt;

    .line 148
    .line 149
    invoke-direct {v0, p1}, Lgxt;-><init>(Ljava/lang/Throwable;)V

    .line 150
    .line 151
    .line 152
    iget-object p0, p0, Lfts;->a:Ljava/lang/Object;

    .line 153
    .line 154
    check-cast p0, Lgxz;

    .line 155
    .line 156
    invoke-virtual {p0, v0}, Lgxz;->m(Lgxy;)V

    .line 157
    .line 158
    .line 159
    return-void

    .line 160
    :pswitch_6
    check-cast p1, Ljava/lang/Throwable;

    .line 161
    .line 162
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 163
    .line 164
    .line 165
    new-instance v0, Lgxu;

    .line 166
    .line 167
    invoke-direct {v0, p1}, Lgxu;-><init>(Ljava/lang/Throwable;)V

    .line 168
    .line 169
    .line 170
    iget-object p0, p0, Lfts;->a:Ljava/lang/Object;

    .line 171
    .line 172
    check-cast p0, Lgxz;

    .line 173
    .line 174
    invoke-virtual {p0, v0}, Lgxz;->m(Lgxy;)V

    .line 175
    .line 176
    .line 177
    return-void

    .line 178
    :pswitch_7
    invoke-static {p1}, Lgqi;->K(Ljava/lang/Object;)Lgxy;

    .line 179
    .line 180
    .line 181
    move-result-object p1

    .line 182
    iget-object p0, p0, Lfts;->a:Ljava/lang/Object;

    .line 183
    .line 184
    check-cast p0, Lgxz;

    .line 185
    .line 186
    invoke-virtual {p0, p1}, Lgxz;->m(Lgxy;)V

    .line 187
    .line 188
    .line 189
    return-void

    .line 190
    :pswitch_8
    check-cast p1, Ljava/lang/Boolean;

    .line 191
    .line 192
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 193
    .line 194
    .line 195
    move-result p1

    .line 196
    iget-object p0, p0, Lfts;->a:Ljava/lang/Object;

    .line 197
    .line 198
    check-cast p0, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 199
    .line 200
    invoke-virtual {p0, p1}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 201
    .line 202
    .line 203
    return-void

    .line 204
    :pswitch_9
    check-cast p1, Ljava/lang/Throwable;

    .line 205
    .line 206
    sget-object p1, Lgyq;->b:Lgyq;

    .line 207
    .line 208
    new-array v0, v1, [Ljava/lang/Object;

    .line 209
    .line 210
    sget-object v1, Lgyl;->g:Lgyl;

    .line 211
    .line 212
    aput-object v1, v0, v2

    .line 213
    .line 214
    iget-object p0, p0, Lfts;->a:Ljava/lang/Object;

    .line 215
    .line 216
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/expression/history/ExpressionDataPrunePeriodicWorker;

    .line 217
    .line 218
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/libs/expression/history/ExpressionDataPrunePeriodicWorker;->u:Lqhw;

    .line 219
    .line 220
    invoke-interface {p0, p1, v0}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 221
    .line 222
    .line 223
    return-void

    .line 224
    :pswitch_a
    sget-object v0, Lcom/google/android/apps/inputmethod/libs/expression/history/ExpressionDataPrunePeriodicWorker;->d:Lxhg;

    .line 225
    .line 226
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 227
    .line 228
    .line 229
    move-result-object v3

    .line 230
    const/16 v8, 0x6f

    .line 231
    .line 232
    const-string v9, "ExpressionDataPrunePeriodicWorker.java"

    .line 233
    .line 234
    const-string v5, "Failed to prune expression shares history."

    .line 235
    .line 236
    const-string v6, "com/google/android/apps/inputmethod/libs/expression/history/ExpressionDataPrunePeriodicWorker"

    .line 237
    .line 238
    const-string v7, "startWorkInner"

    .line 239
    .line 240
    move-object v4, p1

    .line 241
    invoke-static/range {v3 .. v9}, Ldkc;->h(Lxhu;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;)V

    .line 242
    .line 243
    .line 244
    sget-object p1, Lgyq;->b:Lgyq;

    .line 245
    .line 246
    new-array v0, v1, [Ljava/lang/Object;

    .line 247
    .line 248
    sget-object v1, Lgyl;->b:Lgyl;

    .line 249
    .line 250
    aput-object v1, v0, v2

    .line 251
    .line 252
    iget-object p0, p0, Lfts;->a:Ljava/lang/Object;

    .line 253
    .line 254
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/expression/history/ExpressionDataPrunePeriodicWorker;

    .line 255
    .line 256
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/libs/expression/history/ExpressionDataPrunePeriodicWorker;->u:Lqhw;

    .line 257
    .line 258
    invoke-interface {p0, p1, v0}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 259
    .line 260
    .line 261
    return-void

    .line 262
    :pswitch_b
    move-object v4, p1

    .line 263
    move-object p1, v4

    .line 264
    check-cast p1, Ljava/lang/Void;

    .line 265
    .line 266
    iget-object p0, p0, Lfts;->a:Ljava/lang/Object;

    .line 267
    .line 268
    check-cast p0, Lgsj;

    .line 269
    .line 270
    iget-object p0, p0, Lgsj;->d:Landroid/app/backup/BackupManager;

    .line 271
    .line 272
    invoke-virtual {p0}, Landroid/app/backup/BackupManager;->dataChanged()V

    .line 273
    .line 274
    .line 275
    return-void

    .line 276
    :pswitch_c
    move-object v4, p1

    .line 277
    move-object p1, v4

    .line 278
    check-cast p1, Lojj;

    .line 279
    .line 280
    iget-object p0, p0, Lfts;->a:Ljava/lang/Object;

    .line 281
    .line 282
    check-cast p0, Loki;

    .line 283
    .line 284
    invoke-virtual {p0, p1}, Loki;->O(Lojj;)V

    .line 285
    .line 286
    .line 287
    return-void

    .line 288
    :pswitch_d
    move-object v4, p1

    .line 289
    move-object p1, v4

    .line 290
    check-cast p1, Lojj;

    .line 291
    .line 292
    iget-object p0, p0, Lfts;->a:Ljava/lang/Object;

    .line 293
    .line 294
    check-cast p0, Lgnv;

    .line 295
    .line 296
    iget-object p0, p0, Lgnv;->o:Loki;

    .line 297
    .line 298
    if-eqz p0, :cond_3

    .line 299
    .line 300
    invoke-virtual {p0, p1}, Loki;->O(Lojj;)V

    .line 301
    .line 302
    .line 303
    return-void

    .line 304
    :pswitch_e
    move-object v4, p1

    .line 305
    move-object p1, v4

    .line 306
    check-cast p1, Loyr;

    .line 307
    .line 308
    iget-object p0, p0, Lfts;->a:Ljava/lang/Object;

    .line 309
    .line 310
    check-cast p0, Lgge;

    .line 311
    .line 312
    iput-boolean v2, p0, Lgge;->c:Z

    .line 313
    .line 314
    sget-object p0, Lgge;->a:Lxhg;

    .line 315
    .line 316
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 317
    .line 318
    .line 319
    move-result-object p0

    .line 320
    check-cast p0, Lxhd;

    .line 321
    .line 322
    const/16 p1, 0x377

    .line 323
    .line 324
    const-string v0, "DeviceIntelligenceExtension.java"

    .line 325
    .line 326
    const-string v1, "com/google/android/apps/inputmethod/libs/deviceintelligence/impl/DeviceIntelligenceExtension"

    .line 327
    .line 328
    const-string v2, "maybeShowAutofillOnboarding"

    .line 329
    .line 330
    invoke-interface {p0, v1, v2, p1, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 331
    .line 332
    .line 333
    move-result-object p0

    .line 334
    check-cast p0, Lxhd;

    .line 335
    .line 336
    const-string p1, "device intelligence onboarding dismissed"

    .line 337
    .line 338
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 339
    .line 340
    .line 341
    return-void

    .line 342
    :pswitch_f
    move-object v4, p1

    .line 343
    move-object p1, v4

    .line 344
    check-cast p1, Landroid/view/View;

    .line 345
    .line 346
    const-class v0, Landroid/view/SurfaceView;

    .line 347
    .line 348
    invoke-static {p1, v0}, Ltrw;->q(Landroid/view/View;Ljava/lang/Class;)Ljava/lang/Object;

    .line 349
    .line 350
    .line 351
    move-result-object p1

    .line 352
    check-cast p1, Landroid/view/SurfaceView;

    .line 353
    .line 354
    if-eqz p1, :cond_3

    .line 355
    .line 356
    iget-object p0, p0, Lfts;->a:Ljava/lang/Object;

    .line 357
    .line 358
    new-instance v1, Landroid/graphics/drawable/GradientDrawable;

    .line 359
    .line 360
    invoke-direct {v1}, Landroid/graphics/drawable/GradientDrawable;-><init>()V

    .line 361
    .line 362
    .line 363
    check-cast p0, Lgfu;

    .line 364
    .line 365
    iget-object v0, p0, Lgfu;->d:Landroid/content/res/ColorStateList;

    .line 366
    .line 367
    invoke-virtual {v1, v0}, Landroid/graphics/drawable/GradientDrawable;->setColor(Landroid/content/res/ColorStateList;)V

    .line 368
    .line 369
    .line 370
    const/high16 v0, 0x43fa0000    # 500.0f

    .line 371
    .line 372
    invoke-virtual {v1, v0}, Landroid/graphics/drawable/GradientDrawable;->setCornerRadius(F)V

    .line 373
    .line 374
    .line 375
    new-instance v0, Landroid/graphics/drawable/InsetDrawable;

    .line 376
    .line 377
    iget-object p0, p0, Lgfu;->e:Landroid/graphics/Rect;

    .line 378
    .line 379
    iget v2, p0, Landroid/graphics/Rect;->left:I

    .line 380
    .line 381
    iget v3, p0, Landroid/graphics/Rect;->top:I

    .line 382
    .line 383
    iget v4, p0, Landroid/graphics/Rect;->right:I

    .line 384
    .line 385
    iget v5, p0, Landroid/graphics/Rect;->bottom:I

    .line 386
    .line 387
    invoke-direct/range {v0 .. v5}, Landroid/graphics/drawable/InsetDrawable;-><init>(Landroid/graphics/drawable/Drawable;IIII)V

    .line 388
    .line 389
    .line 390
    invoke-virtual {p1}, Landroid/view/SurfaceView;->getHolder()Landroid/view/SurfaceHolder;

    .line 391
    .line 392
    .line 393
    move-result-object p0

    .line 394
    invoke-interface {p0}, Landroid/view/SurfaceHolder;->getSurface()Landroid/view/Surface;

    .line 395
    .line 396
    .line 397
    move-result-object p0

    .line 398
    if-eqz p0, :cond_2

    .line 399
    .line 400
    invoke-virtual {p0}, Landroid/view/Surface;->isValid()Z

    .line 401
    .line 402
    .line 403
    move-result v1

    .line 404
    if-eqz v1, :cond_2

    .line 405
    .line 406
    invoke-static {}, Landroid/view/Choreographer;->getInstance()Landroid/view/Choreographer;

    .line 407
    .line 408
    .line 409
    move-result-object v1

    .line 410
    new-instance v2, Lrnv;

    .line 411
    .line 412
    invoke-direct {v2, p1, p0, v0}, Lrnv;-><init>(Landroid/view/SurfaceView;Landroid/view/Surface;Landroid/graphics/drawable/Drawable;)V

    .line 413
    .line 414
    .line 415
    invoke-virtual {v1, v2}, Landroid/view/Choreographer;->postFrameCallback(Landroid/view/Choreographer$FrameCallback;)V

    .line 416
    .line 417
    .line 418
    :cond_2
    invoke-virtual {p1}, Landroid/view/SurfaceView;->getHolder()Landroid/view/SurfaceHolder;

    .line 419
    .line 420
    .line 421
    move-result-object p0

    .line 422
    new-instance v1, Lrnw;

    .line 423
    .line 424
    invoke-direct {v1, p1, v0}, Lrnw;-><init>(Landroid/view/SurfaceView;Landroid/graphics/drawable/Drawable;)V

    .line 425
    .line 426
    .line 427
    invoke-interface {p0, v1}, Landroid/view/SurfaceHolder;->addCallback(Landroid/view/SurfaceHolder$Callback;)V

    .line 428
    .line 429
    .line 430
    goto :goto_0

    .line 431
    :pswitch_10
    move-object v4, p1

    .line 432
    move-object p1, v4

    .line 433
    check-cast p1, Ljava/util/Map;

    .line 434
    .line 435
    iget-object p0, p0, Lfts;->a:Ljava/lang/Object;

    .line 436
    .line 437
    check-cast p0, Lj$/util/concurrent/ConcurrentHashMap;

    .line 438
    .line 439
    invoke-virtual {p0, p1}, Lj$/util/concurrent/ConcurrentHashMap;->putAll(Ljava/util/Map;)V

    .line 440
    .line 441
    .line 442
    goto :goto_0

    .line 443
    :pswitch_11
    move-object v4, p1

    .line 444
    move-object p1, v4

    .line 445
    check-cast p1, Loyr;

    .line 446
    .line 447
    iget-object p0, p0, Lfts;->a:Ljava/lang/Object;

    .line 448
    .line 449
    check-cast p0, Lfup;

    .line 450
    .line 451
    iput-boolean v2, p0, Lfup;->d:Z

    .line 452
    .line 453
    goto :goto_0

    .line 454
    :pswitch_12
    move-object v4, p1

    .line 455
    move-object p1, v4

    .line 456
    check-cast p1, Loyr;

    .line 457
    .line 458
    iget-object p0, p0, Lfts;->a:Ljava/lang/Object;

    .line 459
    .line 460
    check-cast p0, Lftr;

    .line 461
    .line 462
    iput-boolean v2, p0, Lftr;->f:Z

    .line 463
    .line 464
    goto :goto_0

    .line 465
    :pswitch_13
    move-object v4, p1

    .line 466
    move-object p1, v4

    .line 467
    check-cast p1, Loyr;

    .line 468
    .line 469
    iget-object p0, p0, Lfts;->a:Ljava/lang/Object;

    .line 470
    .line 471
    check-cast p0, Lftt;

    .line 472
    .line 473
    invoke-virtual {p0}, Lftt;->a()V

    .line 474
    .line 475
    .line 476
    :cond_3
    :goto_0
    return-void

    .line 477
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

.method public final synthetic andThen(Ljava/util/function/Consumer;)Ljava/util/function/Consumer;
    .locals 1

    .line 1
    iget v0, p0, Lfts;->$cid:I

    .line 2
    .line 3
    packed-switch v0, :pswitch_data_0

    .line 4
    .line 5
    .line 6
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 7
    .line 8
    .line 9
    move-result-object p0

    .line 10
    goto :goto_0

    .line 11
    :pswitch_0
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    goto :goto_0

    .line 16
    :pswitch_1
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    goto :goto_0

    .line 21
    :pswitch_2
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    goto :goto_0

    .line 26
    :pswitch_3
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    goto :goto_0

    .line 31
    :pswitch_4
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 32
    .line 33
    .line 34
    move-result-object p0

    .line 35
    goto :goto_0

    .line 36
    :pswitch_5
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 37
    .line 38
    .line 39
    move-result-object p0

    .line 40
    goto :goto_0

    .line 41
    :pswitch_6
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 42
    .line 43
    .line 44
    move-result-object p0

    .line 45
    goto :goto_0

    .line 46
    :pswitch_7
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 47
    .line 48
    .line 49
    move-result-object p0

    .line 50
    goto :goto_0

    .line 51
    :pswitch_8
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 52
    .line 53
    .line 54
    move-result-object p0

    .line 55
    goto :goto_0

    .line 56
    :pswitch_9
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 57
    .line 58
    .line 59
    move-result-object p0

    .line 60
    goto :goto_0

    .line 61
    :pswitch_a
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 62
    .line 63
    .line 64
    move-result-object p0

    .line 65
    goto :goto_0

    .line 66
    :pswitch_b
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 67
    .line 68
    .line 69
    move-result-object p0

    .line 70
    goto :goto_0

    .line 71
    :pswitch_c
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 72
    .line 73
    .line 74
    move-result-object p0

    .line 75
    goto :goto_0

    .line 76
    :pswitch_d
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 77
    .line 78
    .line 79
    move-result-object p0

    .line 80
    goto :goto_0

    .line 81
    :pswitch_e
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 82
    .line 83
    .line 84
    move-result-object p0

    .line 85
    goto :goto_0

    .line 86
    :pswitch_f
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 87
    .line 88
    .line 89
    move-result-object p0

    .line 90
    goto :goto_0

    .line 91
    :pswitch_10
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 92
    .line 93
    .line 94
    move-result-object p0

    .line 95
    goto :goto_0

    .line 96
    :pswitch_11
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 97
    .line 98
    .line 99
    move-result-object p0

    .line 100
    goto :goto_0

    .line 101
    :pswitch_12
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 102
    .line 103
    .line 104
    move-result-object p0

    .line 105
    goto :goto_0

    .line 106
    :pswitch_13
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 107
    .line 108
    .line 109
    move-result-object p0

    .line 110
    :goto_0
    return-object p0

    .line 111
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
