.class public final synthetic Lrvg;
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
    iput p2, p0, Lrvg;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lrvg;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final accept(Ljava/lang/Object;)V
    .locals 6

    .line 1
    iget v0, p0, Lrvg;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x2

    .line 4
    packed-switch v0, :pswitch_data_0

    .line 5
    .line 6
    .line 7
    check-cast p1, Landroid/graphics/Canvas;

    .line 8
    .line 9
    iget-object p0, p0, Lrvg;->a:Ljava/lang/Object;

    .line 10
    .line 11
    check-cast p0, Lcom/google/android/libraries/inputmethod/widgets/ShadowedSoftKeyboardView;

    .line 12
    .line 13
    invoke-virtual {p0, p1}, Lcom/google/android/libraries/inputmethod/widgets/ShadowedSoftKeyboardView;->w(Landroid/graphics/Canvas;)V

    .line 14
    .line 15
    .line 16
    return-void

    .line 17
    :pswitch_0
    check-cast p1, Landroid/graphics/Canvas;

    .line 18
    .line 19
    iget-object p0, p0, Lrvg;->a:Ljava/lang/Object;

    .line 20
    .line 21
    check-cast p0, Lcom/google/android/libraries/inputmethod/widgets/ShadowedSoftKeyView;

    .line 22
    .line 23
    invoke-virtual {p0, p1}, Lcom/google/android/libraries/inputmethod/widgets/ShadowedSoftKeyView;->a(Landroid/graphics/Canvas;)V

    .line 24
    .line 25
    .line 26
    return-void

    .line 27
    :pswitch_1
    check-cast p1, Landroid/graphics/Canvas;

    .line 28
    .line 29
    iget-object p0, p0, Lrvg;->a:Ljava/lang/Object;

    .line 30
    .line 31
    check-cast p0, Lcom/google/android/libraries/inputmethod/widgets/ShadowedLinearLayout;

    .line 32
    .line 33
    invoke-virtual {p0, p1}, Lcom/google/android/libraries/inputmethod/widgets/ShadowedLinearLayout;->a(Landroid/graphics/Canvas;)V

    .line 34
    .line 35
    .line 36
    return-void

    .line 37
    :pswitch_2
    check-cast p1, Landroid/graphics/Canvas;

    .line 38
    .line 39
    iget-object p0, p0, Lrvg;->a:Ljava/lang/Object;

    .line 40
    .line 41
    check-cast p0, Lcom/google/android/libraries/inputmethod/widgets/ShadowedFrameLayout;

    .line 42
    .line 43
    invoke-virtual {p0, p1}, Lcom/google/android/libraries/inputmethod/widgets/ShadowedFrameLayout;->a(Landroid/graphics/Canvas;)V

    .line 44
    .line 45
    .line 46
    return-void

    .line 47
    :pswitch_3
    check-cast p1, Labib;

    .line 48
    .line 49
    iget-object p0, p0, Lrvg;->a:Ljava/lang/Object;

    .line 50
    .line 51
    check-cast p0, Laawz;

    .line 52
    .line 53
    invoke-virtual {p0, p1}, Laawz;->aj(Labib;)V

    .line 54
    .line 55
    .line 56
    return-void

    .line 57
    :pswitch_4
    check-cast p1, Lacjv;

    .line 58
    .line 59
    iget-object p0, p0, Lrvg;->a:Ljava/lang/Object;

    .line 60
    .line 61
    check-cast p0, Ljava/lang/Throwable;

    .line 62
    .line 63
    invoke-virtual {p1, p0}, Lacjv;->s(Ljava/lang/Throwable;)V

    .line 64
    .line 65
    .line 66
    return-void

    .line 67
    :pswitch_5
    check-cast p1, Ljava/lang/Throwable;

    .line 68
    .line 69
    instance-of v0, p1, Ljava/util/concurrent/CancellationException;

    .line 70
    .line 71
    if-nez v0, :cond_3

    .line 72
    .line 73
    iget-object p0, p0, Lrvg;->a:Ljava/lang/Object;

    .line 74
    .line 75
    sget-object v0, Ltgj;->a:Lxhg;

    .line 76
    .line 77
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 78
    .line 79
    .line 80
    move-result-object v0

    .line 81
    check-cast v0, Lxhd;

    .line 82
    .line 83
    invoke-interface {v0, p1}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 84
    .line 85
    .line 86
    move-result-object p1

    .line 87
    check-cast p1, Lxhd;

    .line 88
    .line 89
    const/16 v0, 0x20a

    .line 90
    .line 91
    const-string v1, "ProcessingQueue.java"

    .line 92
    .line 93
    const-string v2, "com/google/android/libraries/inputmethod/voice/smartdictation/service/oration/ProcessingQueue"

    .line 94
    .line 95
    const-string v3, "endDictationOnError"

    .line 96
    .line 97
    invoke-interface {p1, v2, v3, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 98
    .line 99
    .line 100
    move-result-object p1

    .line 101
    check-cast p1, Lxhd;

    .line 102
    .line 103
    check-cast p0, Ltgj;

    .line 104
    .line 105
    const-string v0, "Failure in %s, ending Dictation [SD]"

    .line 106
    .line 107
    iget-object p0, p0, Ltgj;->h:Ljava/lang/String;

    .line 108
    .line 109
    invoke-interface {p1, v0, p0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 110
    .line 111
    .line 112
    return-void

    .line 113
    :pswitch_6
    check-cast p1, Ljava/lang/Throwable;

    .line 114
    .line 115
    sget-object v0, Ltfx;->a:Lxhg;

    .line 116
    .line 117
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 118
    .line 119
    .line 120
    move-result-object v0

    .line 121
    check-cast v0, Lxhd;

    .line 122
    .line 123
    invoke-interface {v0, p1}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 124
    .line 125
    .line 126
    move-result-object p1

    .line 127
    check-cast p1, Lxhd;

    .line 128
    .line 129
    const/16 v0, 0xcc

    .line 130
    .line 131
    const-string v1, "Oration.java"

    .line 132
    .line 133
    const-string v2, "com/google/android/libraries/inputmethod/voice/smartdictation/service/oration/Oration"

    .line 134
    .line 135
    const-string v3, "logStartResults"

    .line 136
    .line 137
    invoke-interface {p1, v2, v3, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 138
    .line 139
    .line 140
    move-result-object p1

    .line 141
    check-cast p1, Lxhd;

    .line 142
    .line 143
    iget-object p0, p0, Lrvg;->a:Ljava/lang/Object;

    .line 144
    .line 145
    check-cast p0, Ltfx;

    .line 146
    .line 147
    const-string v0, "Starting %s has failed [SD]"

    .line 148
    .line 149
    iget-object p0, p0, Ltfx;->q:Ljava/lang/String;

    .line 150
    .line 151
    invoke-interface {p1, v0, p0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 152
    .line 153
    .line 154
    return-void

    .line 155
    :pswitch_7
    check-cast p1, Ljava/lang/Void;

    .line 156
    .line 157
    return-void

    .line 158
    :pswitch_8
    check-cast p1, Ljava/lang/Void;

    .line 159
    .line 160
    new-instance p1, Ltfh;

    .line 161
    .line 162
    iget-object p0, p0, Lrvg;->a:Ljava/lang/Object;

    .line 163
    .line 164
    invoke-direct {p1, p0, v1}, Ltfh;-><init>(Ljava/lang/Object;I)V

    .line 165
    .line 166
    .line 167
    check-cast p0, Ltfx;

    .line 168
    .line 169
    const-string v0, "Setting ASR session info"

    .line 170
    .line 171
    invoke-virtual {p0, v0, p1}, Ltfx;->a(Ljava/lang/String;Ljava/lang/Runnable;)V

    .line 172
    .line 173
    .line 174
    return-void

    .line 175
    :pswitch_9
    iget-object p0, p0, Lrvg;->a:Ljava/lang/Object;

    .line 176
    .line 177
    check-cast p1, Lj$/util/Optional;

    .line 178
    .line 179
    new-instance v0, Lirc;

    .line 180
    .line 181
    invoke-direct {v0, p0, v1}, Lirc;-><init>(Ljava/lang/Object;I)V

    .line 182
    .line 183
    .line 184
    const/4 p0, 0x1

    .line 185
    invoke-virtual {p1}, Lj$/util/Optional;->isPresent()Z

    .line 186
    .line 187
    .line 188
    move-result v1

    .line 189
    if-ne p0, v1, :cond_3

    .line 190
    .line 191
    invoke-virtual {p1}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 192
    .line 193
    .line 194
    move-result-object p0

    .line 195
    iget-object p1, v0, Lirc;->a:Ljava/lang/Object;

    .line 196
    .line 197
    check-cast p0, Ltbq;

    .line 198
    .line 199
    check-cast p1, Ltbk;

    .line 200
    .line 201
    invoke-virtual {p1, p0}, Ltbk;->q(Ltbq;)V

    .line 202
    .line 203
    .line 204
    return-void

    .line 205
    :pswitch_a
    check-cast p1, Lj$/time/Duration;

    .line 206
    .line 207
    sget-object v0, Lsxy;->c:Lj$/time/Duration;

    .line 208
    .line 209
    invoke-virtual {v0, p1}, Lj$/time/Duration;->compareTo(Lj$/time/Duration;)I

    .line 210
    .line 211
    .line 212
    move-result p1

    .line 213
    if-lez p1, :cond_3

    .line 214
    .line 215
    iget-object p0, p0, Lrvg;->a:Ljava/lang/Object;

    .line 216
    .line 217
    check-cast p0, Lsxy;

    .line 218
    .line 219
    iget-object p0, p0, Lsxy;->f:Ltad;

    .line 220
    .line 221
    invoke-interface {p0}, Ltad;->y()V

    .line 222
    .line 223
    .line 224
    return-void

    .line 225
    :pswitch_b
    check-cast p1, Lsso;

    .line 226
    .line 227
    sget-object p1, Lssr;->a:Lxhg;

    .line 228
    .line 229
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 230
    .line 231
    .line 232
    move-result-object p1

    .line 233
    check-cast p1, Lxhd;

    .line 234
    .line 235
    const/16 v0, 0x69

    .line 236
    .line 237
    const-string v1, "NativeFormatterLoader.java"

    .line 238
    .line 239
    const-string v2, "com/google/android/libraries/inputmethod/voice/smartdictation/service/formatter/NativeFormatterLoader"

    .line 240
    .line 241
    const-string v3, "loadNativeFormatter"

    .line 242
    .line 243
    invoke-interface {p1, v2, v3, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 244
    .line 245
    .line 246
    move-result-object p1

    .line 247
    check-cast p1, Lxhd;

    .line 248
    .line 249
    const-string v0, "Loaded NativeFormatter for %s [SD]"

    .line 250
    .line 251
    iget-object p0, p0, Lrvg;->a:Ljava/lang/Object;

    .line 252
    .line 253
    invoke-interface {p1, v0, p0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 254
    .line 255
    .line 256
    return-void

    .line 257
    :pswitch_c
    check-cast p1, Letn;

    .line 258
    .line 259
    iget-object p0, p0, Lrvg;->a:Ljava/lang/Object;

    .line 260
    .line 261
    check-cast p0, Lssm;

    .line 262
    .line 263
    iget-object p0, p0, Lssm;->e:Ltev;

    .line 264
    .line 265
    invoke-interface {p0, v1, v1}, Ltev;->o(II)V

    .line 266
    .line 267
    .line 268
    return-void

    .line 269
    :pswitch_d
    check-cast p1, Ljava/lang/Throwable;

    .line 270
    .line 271
    sget-object v0, Lsqf;->a:Lxhg;

    .line 272
    .line 273
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 274
    .line 275
    .line 276
    move-result-object v0

    .line 277
    check-cast v0, Lxhd;

    .line 278
    .line 279
    invoke-interface {v0, p1}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 280
    .line 281
    .line 282
    move-result-object p1

    .line 283
    check-cast p1, Lxhd;

    .line 284
    .line 285
    const/16 v0, 0xf0

    .line 286
    .line 287
    const-string v1, "Dictation.java"

    .line 288
    .line 289
    const-string v2, "com/google/android/libraries/inputmethod/voice/smartdictation/service/dictation/Dictation"

    .line 290
    .line 291
    const-string v3, "onStartAudioSessionFailure"

    .line 292
    .line 293
    invoke-interface {p1, v2, v3, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 294
    .line 295
    .line 296
    move-result-object p1

    .line 297
    check-cast p1, Lxhd;

    .line 298
    .line 299
    iget-object p0, p0, Lrvg;->a:Ljava/lang/Object;

    .line 300
    .line 301
    check-cast p0, Lsqf;

    .line 302
    .line 303
    iget-object v0, p0, Lsqf;->b:Lspy;

    .line 304
    .line 305
    const-string v1, "%s failed to start [SD]"

    .line 306
    .line 307
    iget-object v0, v0, Lspy;->o:Ljava/lang/String;

    .line 308
    .line 309
    invoke-interface {p1, v1, v0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 310
    .line 311
    .line 312
    sget-object p1, Labat;->s:Labat;

    .line 313
    .line 314
    invoke-virtual {p0, p1}, Lsqf;->g(Labat;)V

    .line 315
    .line 316
    .line 317
    return-void

    .line 318
    :pswitch_e
    check-cast p1, Lvgp;

    .line 319
    .line 320
    iget-object p0, p0, Lrvg;->a:Ljava/lang/Object;

    .line 321
    .line 322
    check-cast p0, Lsqf;

    .line 323
    .line 324
    invoke-virtual {p0, p1}, Lsqf;->e(Lvgp;)V

    .line 325
    .line 326
    .line 327
    return-void

    .line 328
    :pswitch_f
    check-cast p1, Ljava/lang/String;

    .line 329
    .line 330
    iget-object p0, p0, Lrvg;->a:Ljava/lang/Object;

    .line 331
    .line 332
    invoke-interface {p0, p1}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 333
    .line 334
    .line 335
    goto :goto_1

    .line 336
    :pswitch_10
    check-cast p1, Ltwi;

    .line 337
    .line 338
    if-nez p1, :cond_0

    .line 339
    .line 340
    sget-object p0, Lsay;->a:Lxhg;

    .line 341
    .line 342
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 343
    .line 344
    .line 345
    move-result-object p0

    .line 346
    check-cast p0, Lxhd;

    .line 347
    .line 348
    const/16 p1, 0x109

    .line 349
    .line 350
    const-string v0, "LocalComputationTaskManager.java"

    .line 351
    .line 352
    const-string v1, "com/google/android/libraries/inputmethod/trainingcache/localcomputation/LocalComputationTaskManager"

    .line 353
    .line 354
    const-string v2, "handleClientFileGroup"

    .line 355
    .line 356
    invoke-interface {p0, v1, v2, p1, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 357
    .line 358
    .line 359
    move-result-object p0

    .line 360
    check-cast p0, Lxhd;

    .line 361
    .line 362
    const-string p1, "Client file group is null."

    .line 363
    .line 364
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 365
    .line 366
    .line 367
    goto :goto_1

    .line 368
    :cond_0
    iget-object p0, p0, Lrvg;->a:Ljava/lang/Object;

    .line 369
    .line 370
    new-instance v0, Lsaw;

    .line 371
    .line 372
    check-cast p0, Lsay;

    .line 373
    .line 374
    invoke-direct {v0, p0, p1}, Lsaw;-><init>(Lsay;Ltwi;)V

    .line 375
    .line 376
    .line 377
    iget-object p0, p0, Lsay;->h:Ljava/util/concurrent/Executor;

    .line 378
    .line 379
    invoke-interface {p0, v0}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 380
    .line 381
    .line 382
    goto :goto_1

    .line 383
    :pswitch_11
    check-cast p1, Loyr;

    .line 384
    .line 385
    iget-object p0, p0, Lrvg;->a:Ljava/lang/Object;

    .line 386
    .line 387
    check-cast p0, Lrwg;

    .line 388
    .line 389
    iget-object p1, p0, Lrwg;->f:Lj$/time/Instant;

    .line 390
    .line 391
    if-nez p1, :cond_1

    .line 392
    .line 393
    sget-object p1, Lj$/time/Duration;->ZERO:Lj$/time/Duration;

    .line 394
    .line 395
    goto :goto_0

    .line 396
    :cond_1
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 397
    .line 398
    .line 399
    move-result-object v0

    .line 400
    invoke-static {p1, v0}, Lj$/time/Duration;->between(Lj$/time/temporal/Temporal;Lj$/time/temporal/Temporal;)Lj$/time/Duration;

    .line 401
    .line 402
    .line 403
    move-result-object p1

    .line 404
    :goto_0
    sget-object v0, Lrwg;->a:Lj$/time/Duration;

    .line 405
    .line 406
    invoke-virtual {p1, v0}, Lj$/time/Duration;->compareTo(Lj$/time/Duration;)I

    .line 407
    .line 408
    .line 409
    move-result p1

    .line 410
    if-lez p1, :cond_2

    .line 411
    .line 412
    invoke-virtual {p0}, Lrwg;->b()V

    .line 413
    .line 414
    .line 415
    :cond_2
    const/4 p1, 0x0

    .line 416
    iput-object p1, p0, Lrwg;->f:Lj$/time/Instant;

    .line 417
    .line 418
    goto :goto_1

    .line 419
    :pswitch_12
    check-cast p1, Ljava/lang/Integer;

    .line 420
    .line 421
    sget-object v0, Lrtk;->a:Landroid/content/res/ColorStateList;

    .line 422
    .line 423
    invoke-virtual {p1}, Ljava/lang/Integer;->intValue()I

    .line 424
    .line 425
    .line 426
    move-result v2

    .line 427
    invoke-virtual {p1}, Ljava/lang/Integer;->intValue()I

    .line 428
    .line 429
    .line 430
    move-result v3

    .line 431
    invoke-virtual {p1}, Ljava/lang/Integer;->intValue()I

    .line 432
    .line 433
    .line 434
    move-result v4

    .line 435
    invoke-virtual {p1}, Ljava/lang/Integer;->intValue()I

    .line 436
    .line 437
    .line 438
    move-result v5

    .line 439
    iget-object p0, p0, Lrvg;->a:Ljava/lang/Object;

    .line 440
    .line 441
    move-object v0, p0

    .line 442
    check-cast v0, Landroid/graphics/drawable/LayerDrawable;

    .line 443
    .line 444
    const/4 v1, 0x2

    .line 445
    invoke-virtual/range {v0 .. v5}, Landroid/graphics/drawable/LayerDrawable;->setLayerInset(IIIII)V

    .line 446
    .line 447
    .line 448
    goto :goto_1

    .line 449
    :pswitch_13
    check-cast p1, Landroid/graphics/Outline;

    .line 450
    .line 451
    sget v0, Lrvi;->i:I

    .line 452
    .line 453
    iget-object p0, p0, Lrvg;->a:Ljava/lang/Object;

    .line 454
    .line 455
    check-cast p0, Landroid/graphics/Path;

    .line 456
    .line 457
    invoke-virtual {p1, p0}, Landroid/graphics/Outline;->setConvexPath(Landroid/graphics/Path;)V

    .line 458
    .line 459
    .line 460
    :cond_3
    :goto_1
    return-void

    .line 461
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
    iget v0, p0, Lrvg;->$cid:I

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
