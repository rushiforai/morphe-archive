.class public final synthetic Lsqg;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;

.field public final synthetic b:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p3, p0, Lsqg;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lsqg;->a:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Lsqg;->b:Ljava/lang/Object;

    .line 9
    .line 10
    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V
    .locals 0

    .line 11
    iput p3, p0, Lsqg;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lsqg;->b:Ljava/lang/Object;

    iput-object p2, p0, Lsqg;->a:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final run()V
    .locals 21

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget v1, v0, Lsqg;->$cid:I

    .line 4
    .line 5
    const/4 v2, 0x5

    .line 6
    const-string v4, "DictationManager.java"

    .line 7
    .line 8
    const-string v5, "com/google/android/libraries/inputmethod/voice/smartdictation/service/dictation/DictationManager"

    .line 9
    .line 10
    const-string v6, "Stopping %s on request [SD]"

    .line 11
    .line 12
    const-string v8, "params"

    .line 13
    .line 14
    const-string v9, "Oration.java"

    .line 15
    .line 16
    const-string v10, "com/google/android/libraries/inputmethod/voice/smartdictation/service/oration/AsrSession$AsrClientCallbacks"

    .line 17
    .line 18
    const-string v12, "KeyboardUiManagerImpl.java"

    .line 19
    .line 20
    const-string v13, "com/google/android/libraries/inputmethod/voice/smartdictation/service/keyboardui/KeyboardUiManagerImpl"

    .line 21
    .line 22
    move-object/from16 v16, v8

    .line 23
    .line 24
    const-string v15, "AsrSession.java"

    .line 25
    .line 26
    const-string v3, "stop"

    .line 27
    .line 28
    const-string v14, "com/google/android/libraries/inputmethod/voice/smartdictation/service/oration/AsrSession"

    .line 29
    .line 30
    const-string v11, "com/google/android/libraries/inputmethod/voice/smartdictation/service/oration/Oration"

    .line 31
    .line 32
    const-wide/16 v18, 0x0

    .line 33
    .line 34
    const/4 v7, 0x0

    .line 35
    const/4 v8, 0x1

    .line 36
    packed-switch v1, :pswitch_data_0

    .line 37
    .line 38
    .line 39
    const/4 v6, 0x0

    .line 40
    iget-object v1, v0, Lsqg;->a:Ljava/lang/Object;

    .line 41
    .line 42
    check-cast v1, Ltfx;

    .line 43
    .line 44
    iget-boolean v2, v1, Ltfx;->p:Z

    .line 45
    .line 46
    if-nez v2, :cond_26

    .line 47
    .line 48
    iget-object v0, v0, Lsqg;->b:Ljava/lang/Object;

    .line 49
    .line 50
    check-cast v0, Lkyy;

    .line 51
    .line 52
    iget-object v2, v0, Lkyy;->c:Letd;

    .line 53
    .line 54
    if-nez v2, :cond_1a

    .line 55
    .line 56
    sget-object v2, Letd;->a:Letd;

    .line 57
    .line 58
    goto/16 :goto_6

    .line 59
    .line 60
    :pswitch_0
    iget-object v1, v0, Lsqg;->a:Ljava/lang/Object;

    .line 61
    .line 62
    check-cast v1, Ltfx;

    .line 63
    .line 64
    iget-boolean v2, v1, Ltfx;->p:Z

    .line 65
    .line 66
    if-eqz v2, :cond_0

    .line 67
    .line 68
    sget-object v0, Ltfx;->a:Lxhg;

    .line 69
    .line 70
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 71
    .line 72
    .line 73
    move-result-object v0

    .line 74
    check-cast v0, Lxhd;

    .line 75
    .line 76
    const-string v2, "handleContextUpdate"

    .line 77
    .line 78
    const/16 v3, 0x1f6

    .line 79
    .line 80
    invoke-interface {v0, v11, v2, v3, v9}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 81
    .line 82
    .line 83
    move-result-object v0

    .line 84
    check-cast v0, Lxhd;

    .line 85
    .line 86
    iget-object v1, v1, Ltfx;->q:Ljava/lang/String;

    .line 87
    .line 88
    const-string v2, "%s stopped, ignoring handleContextUpdate [SD]"

    .line 89
    .line 90
    invoke-interface {v0, v2, v1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 91
    .line 92
    .line 93
    return-void

    .line 94
    :cond_0
    iget-object v0, v0, Lsqg;->b:Ljava/lang/Object;

    .line 95
    .line 96
    iget-object v1, v1, Ltfx;->c:Ltad;

    .line 97
    .line 98
    check-cast v0, Lkxv;

    .line 99
    .line 100
    iget-object v0, v0, Lkxv;->c:Letc;

    .line 101
    .line 102
    if-nez v0, :cond_1

    .line 103
    .line 104
    sget-object v0, Letc;->a:Letc;

    .line 105
    .line 106
    :cond_1
    invoke-interface {v1, v0}, Ltad;->c(Letc;)V

    .line 107
    .line 108
    .line 109
    return-void

    .line 110
    :pswitch_1
    iget-object v1, v0, Lsqg;->a:Ljava/lang/Object;

    .line 111
    .line 112
    check-cast v1, Ltfx;

    .line 113
    .line 114
    iget-boolean v3, v1, Ltfx;->p:Z

    .line 115
    .line 116
    if-eqz v3, :cond_2

    .line 117
    .line 118
    sget-object v0, Ltfx;->a:Lxhg;

    .line 119
    .line 120
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 121
    .line 122
    .line 123
    move-result-object v0

    .line 124
    check-cast v0, Lxhd;

    .line 125
    .line 126
    const-string v2, "handleFinalParams"

    .line 127
    .line 128
    const/16 v3, 0x1dc

    .line 129
    .line 130
    invoke-interface {v0, v11, v2, v3, v9}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 131
    .line 132
    .line 133
    move-result-object v0

    .line 134
    check-cast v0, Lxhd;

    .line 135
    .line 136
    iget-object v1, v1, Ltfx;->q:Ljava/lang/String;

    .line 137
    .line 138
    const-string v2, "%s stopped, ignoring handleFinalParams [SD]"

    .line 139
    .line 140
    invoke-interface {v0, v2, v1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 141
    .line 142
    .line 143
    return-void

    .line 144
    :cond_2
    iget-object v0, v0, Lsqg;->b:Ljava/lang/Object;

    .line 145
    .line 146
    check-cast v0, Lkyx;

    .line 147
    .line 148
    iget v3, v0, Lkyx;->b:I

    .line 149
    .line 150
    invoke-static {v3}, Lkyp;->b(I)Lkyp;

    .line 151
    .line 152
    .line 153
    move-result-object v3

    .line 154
    if-nez v3, :cond_3

    .line 155
    .line 156
    sget-object v3, Lkyp;->t:Lkyp;

    .line 157
    .line 158
    :cond_3
    invoke-virtual {v3}, Lkyp;->ordinal()I

    .line 159
    .line 160
    .line 161
    move-result v3

    .line 162
    if-eq v3, v2, :cond_6

    .line 163
    .line 164
    const/16 v2, 0xd

    .line 165
    .line 166
    if-eq v3, v2, :cond_5

    .line 167
    .line 168
    const/16 v2, 0xf

    .line 169
    .line 170
    if-eq v3, v2, :cond_4

    .line 171
    .line 172
    const/16 v2, 0x12

    .line 173
    .line 174
    if-eq v3, v2, :cond_4

    .line 175
    .line 176
    sget-object v2, Ltfw;->a:Ltfw;

    .line 177
    .line 178
    goto :goto_0

    .line 179
    :cond_4
    sget-object v2, Ltfw;->p:Ltfw;

    .line 180
    .line 181
    goto :goto_0

    .line 182
    :cond_5
    sget-object v2, Ltfw;->n:Ltfw;

    .line 183
    .line 184
    goto :goto_0

    .line 185
    :cond_6
    sget-object v2, Ltfw;->j:Ltfw;

    .line 186
    .line 187
    :goto_0
    sget-object v3, Ltfx;->a:Lxhg;

    .line 188
    .line 189
    invoke-virtual {v3}, Lxgw;->b()Lxhu;

    .line 190
    .line 191
    .line 192
    move-result-object v3

    .line 193
    check-cast v3, Lxhd;

    .line 194
    .line 195
    const-string v4, "handleFinalParams"

    .line 196
    .line 197
    const/16 v5, 0x1e7

    .line 198
    .line 199
    invoke-interface {v3, v11, v4, v5, v9}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 200
    .line 201
    .line 202
    move-result-object v3

    .line 203
    check-cast v3, Lxhd;

    .line 204
    .line 205
    iget-object v4, v1, Ltfx;->q:Ljava/lang/String;

    .line 206
    .line 207
    iget v5, v0, Lkyx;->b:I

    .line 208
    .line 209
    invoke-static {v5}, Lkyp;->b(I)Lkyp;

    .line 210
    .line 211
    .line 212
    move-result-object v5

    .line 213
    if-nez v5, :cond_7

    .line 214
    .line 215
    sget-object v5, Lkyp;->t:Lkyp;

    .line 216
    .line 217
    :cond_7
    new-instance v6, Luuk;

    .line 218
    .line 219
    invoke-direct {v6, v5}, Luuk;-><init>(Ljava/lang/Enum;)V

    .line 220
    .line 221
    .line 222
    const-string v5, "Stopping %s due to OrationFinalParams: %s [SD]"

    .line 223
    .line 224
    invoke-interface {v3, v5, v4, v6}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 225
    .line 226
    .line 227
    invoke-virtual {v1, v2, v7}, Ltfx;->b(Ltfw;Ljava/lang/Throwable;)V

    .line 228
    .line 229
    .line 230
    iget-object v1, v1, Ltfx;->c:Ltad;

    .line 231
    .line 232
    iget v0, v0, Lkyx;->b:I

    .line 233
    .line 234
    invoke-static {v0}, Lkyp;->b(I)Lkyp;

    .line 235
    .line 236
    .line 237
    move-result-object v0

    .line 238
    if-nez v0, :cond_8

    .line 239
    .line 240
    sget-object v0, Lkyp;->t:Lkyp;

    .line 241
    .line 242
    :cond_8
    invoke-interface {v1, v0}, Ltad;->k(Lkyp;)V

    .line 243
    .line 244
    .line 245
    return-void

    .line 246
    :pswitch_2
    sget-object v1, Ltfk;->a:Lxhg;

    .line 247
    .line 248
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 249
    .line 250
    .line 251
    move-result-object v1

    .line 252
    check-cast v1, Lxhd;

    .line 253
    .line 254
    const-string v2, "onCurrentLanguageConfirmed"

    .line 255
    .line 256
    const/16 v3, 0x22b

    .line 257
    .line 258
    invoke-interface {v1, v10, v2, v3, v15}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 259
    .line 260
    .line 261
    move-result-object v1

    .line 262
    check-cast v1, Lxhd;

    .line 263
    .line 264
    iget-object v2, v0, Lsqg;->a:Ljava/lang/Object;

    .line 265
    .line 266
    const-string v3, "onCurrentLanguageConfirmed %s [SD]"

    .line 267
    .line 268
    invoke-interface {v1, v3, v2}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 269
    .line 270
    .line 271
    iget-object v0, v0, Lsqg;->b:Ljava/lang/Object;

    .line 272
    .line 273
    check-cast v0, Lacjv;

    .line 274
    .line 275
    iget-object v0, v0, Lacjv;->a:Ljava/lang/Object;

    .line 276
    .line 277
    check-cast v0, Ltfk;

    .line 278
    .line 279
    iget-object v0, v0, Ltfk;->b:Lspw;

    .line 280
    .line 281
    check-cast v2, Ljava/util/Locale;

    .line 282
    .line 283
    invoke-interface {v0, v2}, Lspw;->b(Ljava/util/Locale;)V

    .line 284
    .line 285
    .line 286
    return-void

    .line 287
    :pswitch_3
    iget-object v1, v0, Lsqg;->b:Ljava/lang/Object;

    .line 288
    .line 289
    check-cast v1, Lacjv;

    .line 290
    .line 291
    iget-object v1, v1, Lacjv;->a:Ljava/lang/Object;

    .line 292
    .line 293
    check-cast v1, Ltfk;

    .line 294
    .line 295
    iget-object v2, v1, Ltfk;->n:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 296
    .line 297
    invoke-virtual {v2}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 298
    .line 299
    .line 300
    move-result v2

    .line 301
    if-nez v2, :cond_d

    .line 302
    .line 303
    iget-boolean v2, v1, Ltfk;->w:Z

    .line 304
    .line 305
    if-nez v2, :cond_d

    .line 306
    .line 307
    iput-boolean v8, v1, Ltfk;->u:Z

    .line 308
    .line 309
    invoke-virtual {v1}, Ltfk;->a()V

    .line 310
    .line 311
    .line 312
    iget-wide v2, v1, Ltfk;->C:J

    .line 313
    .line 314
    cmp-long v2, v2, v18

    .line 315
    .line 316
    if-eqz v2, :cond_b

    .line 317
    .line 318
    iget-object v2, v1, Ltfk;->l:Lmph;

    .line 319
    .line 320
    invoke-interface {v2}, Lmph;->a()J

    .line 321
    .line 322
    .line 323
    move-result-wide v2

    .line 324
    iget-wide v4, v1, Ltfk;->C:J

    .line 325
    .line 326
    sub-long/2addr v2, v4

    .line 327
    iget-object v4, v1, Ltfk;->A:Lqhw;

    .line 328
    .line 329
    invoke-static {v2, v3}, Lj$/time/Duration;->ofMillis(J)Lj$/time/Duration;

    .line 330
    .line 331
    .line 332
    move-result-object v2

    .line 333
    sget-object v3, Ltez;->y:Ltez;

    .line 334
    .line 335
    invoke-virtual {v2}, Lj$/time/Duration;->toMillis()J

    .line 336
    .line 337
    .line 338
    move-result-wide v5

    .line 339
    invoke-interface {v4, v3, v5, v6}, Lqhw;->p(Lqif;J)V

    .line 340
    .line 341
    .line 342
    iget-object v3, v1, Ltfk;->B:Lxwq;

    .line 343
    .line 344
    invoke-virtual {v3}, Lxwq;->ordinal()I

    .line 345
    .line 346
    .line 347
    move-result v3

    .line 348
    const/4 v5, 0x6

    .line 349
    if-eq v3, v5, :cond_9

    .line 350
    .line 351
    packed-switch v3, :pswitch_data_1

    .line 352
    .line 353
    .line 354
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    .line 355
    .line 356
    .line 357
    move-result-object v3

    .line 358
    goto :goto_1

    .line 359
    :pswitch_4
    sget-object v3, Ltez;->C:Ltez;

    .line 360
    .line 361
    invoke-static {v3}, Lj$/util/Optional;->of(Ljava/lang/Object;)Lj$/util/Optional;

    .line 362
    .line 363
    .line 364
    move-result-object v3

    .line 365
    goto :goto_1

    .line 366
    :pswitch_5
    sget-object v3, Ltez;->B:Ltez;

    .line 367
    .line 368
    invoke-static {v3}, Lj$/util/Optional;->of(Ljava/lang/Object;)Lj$/util/Optional;

    .line 369
    .line 370
    .line 371
    move-result-object v3

    .line 372
    goto :goto_1

    .line 373
    :pswitch_6
    sget-object v3, Ltez;->A:Ltez;

    .line 374
    .line 375
    invoke-static {v3}, Lj$/util/Optional;->of(Ljava/lang/Object;)Lj$/util/Optional;

    .line 376
    .line 377
    .line 378
    move-result-object v3

    .line 379
    goto :goto_1

    .line 380
    :cond_9
    sget-object v3, Ltez;->z:Ltez;

    .line 381
    .line 382
    invoke-static {v3}, Lj$/util/Optional;->of(Ljava/lang/Object;)Lj$/util/Optional;

    .line 383
    .line 384
    .line 385
    move-result-object v3

    .line 386
    :goto_1
    invoke-virtual {v3}, Lj$/util/Optional;->isPresent()Z

    .line 387
    .line 388
    .line 389
    move-result v5

    .line 390
    if-eqz v5, :cond_a

    .line 391
    .line 392
    invoke-virtual {v3}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 393
    .line 394
    .line 395
    move-result-object v3

    .line 396
    invoke-virtual {v2}, Lj$/time/Duration;->toMillis()J

    .line 397
    .line 398
    .line 399
    move-result-wide v5

    .line 400
    invoke-interface {v4, v3, v5, v6}, Lqhw;->p(Lqif;J)V

    .line 401
    .line 402
    .line 403
    :cond_a
    move-wide/from16 v2, v18

    .line 404
    .line 405
    iput-wide v2, v1, Ltfk;->C:J

    .line 406
    .line 407
    :cond_b
    iget-object v0, v0, Lsqg;->a:Ljava/lang/Object;

    .line 408
    .line 409
    check-cast v0, Lwze;

    .line 410
    .line 411
    iput-object v0, v1, Ltfk;->z:Lwze;

    .line 412
    .line 413
    iget-object v0, v1, Ltfk;->o:Ljava/util/concurrent/atomic/AtomicReference;

    .line 414
    .line 415
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 416
    .line 417
    .line 418
    move-result-object v0

    .line 419
    check-cast v0, Lbdi;

    .line 420
    .line 421
    if-eqz v0, :cond_c

    .line 422
    .line 423
    invoke-virtual {v0, v7}, Lbdi;->b(Ljava/lang/Object;)Z

    .line 424
    .line 425
    .line 426
    goto :goto_2

    .line 427
    :cond_c
    sget-object v0, Ltfk;->a:Lxhg;

    .line 428
    .line 429
    sget-object v2, Lood;->a:Lood;

    .line 430
    .line 431
    invoke-virtual {v0, v2}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 432
    .line 433
    .line 434
    move-result-object v0

    .line 435
    const-string v2, "onRecognizerStarted"

    .line 436
    .line 437
    const/16 v3, 0x1d1

    .line 438
    .line 439
    invoke-interface {v0, v10, v2, v3, v15}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 440
    .line 441
    .line 442
    move-result-object v0

    .line 443
    check-cast v0, Lxhd;

    .line 444
    .line 445
    const-string v2, "onRecognizerStarted called after asrStartedCompleter was set to null [SD]"

    .line 446
    .line 447
    invoke-interface {v0, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 448
    .line 449
    .line 450
    :goto_2
    iget-object v0, v1, Ltfk;->b:Lspw;

    .line 451
    .line 452
    invoke-interface {v0}, Lspw;->e()V

    .line 453
    .line 454
    .line 455
    return-void

    .line 456
    :cond_d
    sget-object v0, Ltfk;->a:Lxhg;

    .line 457
    .line 458
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 459
    .line 460
    .line 461
    move-result-object v0

    .line 462
    check-cast v0, Lxhd;

    .line 463
    .line 464
    const-string v2, "onRecognizerStarted"

    .line 465
    .line 466
    const/16 v3, 0x1b7

    .line 467
    .line 468
    invoke-interface {v0, v10, v2, v3, v15}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 469
    .line 470
    .line 471
    move-result-object v0

    .line 472
    check-cast v0, Lxhd;

    .line 473
    .line 474
    iget-object v1, v1, Ltfk;->q:Ljava/lang/String;

    .line 475
    .line 476
    const-string v2, "%s stopped or timed out, ignoring onRecognizerStarted [SD]"

    .line 477
    .line 478
    invoke-interface {v0, v2, v1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 479
    .line 480
    .line 481
    return-void

    .line 482
    :pswitch_7
    iget-object v1, v0, Lsqg;->a:Ljava/lang/Object;

    .line 483
    .line 484
    check-cast v1, Ltfk;

    .line 485
    .line 486
    invoke-virtual {v1}, Ltfk;->a()V

    .line 487
    .line 488
    .line 489
    sget-object v2, Ltfk;->a:Lxhg;

    .line 490
    .line 491
    invoke-virtual {v2}, Lxgw;->b()Lxhu;

    .line 492
    .line 493
    .line 494
    move-result-object v4

    .line 495
    check-cast v4, Lxhd;

    .line 496
    .line 497
    const/16 v5, 0x15d

    .line 498
    .line 499
    invoke-interface {v4, v14, v3, v5, v15}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 500
    .line 501
    .line 502
    move-result-object v4

    .line 503
    check-cast v4, Lxhd;

    .line 504
    .line 505
    iget-object v5, v1, Ltfk;->q:Ljava/lang/String;

    .line 506
    .line 507
    invoke-interface {v4, v6, v5}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 508
    .line 509
    .line 510
    const-wide/16 v6, 0x0

    .line 511
    .line 512
    iput-wide v6, v1, Ltfk;->C:J

    .line 513
    .line 514
    iget-object v4, v1, Ltfk;->n:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 515
    .line 516
    const/4 v6, 0x0

    .line 517
    invoke-virtual {v4, v6, v8}, Ljava/util/concurrent/atomic/AtomicBoolean;->compareAndSet(ZZ)Z

    .line 518
    .line 519
    .line 520
    move-result v4

    .line 521
    if-eqz v4, :cond_27

    .line 522
    .line 523
    iget-object v4, v1, Ltfk;->o:Ljava/util/concurrent/atomic/AtomicReference;

    .line 524
    .line 525
    invoke-virtual {v4}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 526
    .line 527
    .line 528
    move-result-object v4

    .line 529
    check-cast v4, Lbdi;

    .line 530
    .line 531
    if-eqz v4, :cond_e

    .line 532
    .line 533
    invoke-virtual {v4}, Lbdi;->c()Z

    .line 534
    .line 535
    .line 536
    move-result v4

    .line 537
    if-eqz v4, :cond_e

    .line 538
    .line 539
    invoke-virtual {v2}, Lxgw;->b()Lxhu;

    .line 540
    .line 541
    .line 542
    move-result-object v2

    .line 543
    check-cast v2, Lxhd;

    .line 544
    .line 545
    const/16 v4, 0x163

    .line 546
    .line 547
    invoke-interface {v2, v14, v3, v4, v15}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 548
    .line 549
    .line 550
    move-result-object v2

    .line 551
    check-cast v2, Lxhd;

    .line 552
    .line 553
    const-string v3, "%s stopped before ASR started [SD]"

    .line 554
    .line 555
    invoke-interface {v2, v3, v5}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 556
    .line 557
    .line 558
    :cond_e
    iget-object v0, v0, Lsqg;->b:Ljava/lang/Object;

    .line 559
    .line 560
    iget-object v2, v1, Ltfk;->c:Ltfo;

    .line 561
    .line 562
    invoke-interface {v2, v1}, Ltfo;->d(Ltfk;)V

    .line 563
    .line 564
    .line 565
    iget-object v1, v1, Ltfk;->f:Ltff;

    .line 566
    .line 567
    check-cast v0, Lspt;

    .line 568
    .line 569
    invoke-interface {v1, v0}, Ltff;->d(Lspt;)V

    .line 570
    .line 571
    .line 572
    return-void

    .line 573
    :pswitch_8
    iget-object v1, v0, Lsqg;->a:Ljava/lang/Object;

    .line 574
    .line 575
    check-cast v1, Ltfk;

    .line 576
    .line 577
    invoke-virtual {v1}, Ltfk;->a()V

    .line 578
    .line 579
    .line 580
    sget-object v2, Ltfk;->a:Lxhg;

    .line 581
    .line 582
    invoke-virtual {v2}, Lxgw;->b()Lxhu;

    .line 583
    .line 584
    .line 585
    move-result-object v4

    .line 586
    check-cast v4, Lxhd;

    .line 587
    .line 588
    const/16 v5, 0x14b

    .line 589
    .line 590
    invoke-interface {v4, v14, v3, v5, v15}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 591
    .line 592
    .line 593
    move-result-object v4

    .line 594
    check-cast v4, Lxhd;

    .line 595
    .line 596
    iget-object v5, v1, Ltfk;->q:Ljava/lang/String;

    .line 597
    .line 598
    invoke-interface {v4, v6, v5}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 599
    .line 600
    .line 601
    const-wide/16 v6, 0x0

    .line 602
    .line 603
    iput-wide v6, v1, Ltfk;->C:J

    .line 604
    .line 605
    iget-object v4, v1, Ltfk;->o:Ljava/util/concurrent/atomic/AtomicReference;

    .line 606
    .line 607
    invoke-virtual {v4}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 608
    .line 609
    .line 610
    move-result-object v4

    .line 611
    check-cast v4, Lbdi;

    .line 612
    .line 613
    if-eqz v4, :cond_f

    .line 614
    .line 615
    invoke-virtual {v4}, Lbdi;->c()Z

    .line 616
    .line 617
    .line 618
    move-result v4

    .line 619
    if-eqz v4, :cond_f

    .line 620
    .line 621
    invoke-virtual {v2}, Lxgw;->b()Lxhu;

    .line 622
    .line 623
    .line 624
    move-result-object v2

    .line 625
    check-cast v2, Lxhd;

    .line 626
    .line 627
    const/16 v4, 0x150

    .line 628
    .line 629
    invoke-interface {v2, v14, v3, v4, v15}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 630
    .line 631
    .line 632
    move-result-object v2

    .line 633
    check-cast v2, Lxhd;

    .line 634
    .line 635
    const-string v3, "%s stopped before ASR started [SD]"

    .line 636
    .line 637
    invoke-interface {v2, v3, v5}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 638
    .line 639
    .line 640
    :cond_f
    iget-object v0, v0, Lsqg;->b:Ljava/lang/Object;

    .line 641
    .line 642
    iget-object v2, v1, Ltfk;->c:Ltfo;

    .line 643
    .line 644
    invoke-interface {v2, v1}, Ltfo;->d(Ltfk;)V

    .line 645
    .line 646
    .line 647
    iget-object v1, v1, Ltfk;->f:Ltff;

    .line 648
    .line 649
    check-cast v0, Lspt;

    .line 650
    .line 651
    invoke-interface {v1, v0}, Ltff;->d(Lspt;)V

    .line 652
    .line 653
    .line 654
    return-void

    .line 655
    :pswitch_9
    iget-object v1, v0, Lsqg;->a:Ljava/lang/Object;

    .line 656
    .line 657
    iget-object v0, v0, Lsqg;->b:Ljava/lang/Object;

    .line 658
    .line 659
    check-cast v0, Ltbk;

    .line 660
    .line 661
    check-cast v1, Ltbq;

    .line 662
    .line 663
    invoke-virtual {v0, v1}, Ltbk;->q(Ltbq;)V

    .line 664
    .line 665
    .line 666
    return-void

    .line 667
    :pswitch_a
    iget-object v1, v0, Lsqg;->a:Ljava/lang/Object;

    .line 668
    .line 669
    iget-object v0, v0, Lsqg;->b:Ljava/lang/Object;

    .line 670
    .line 671
    check-cast v0, Ltbk;

    .line 672
    .line 673
    check-cast v1, Ltbq;

    .line 674
    .line 675
    invoke-virtual {v0, v1}, Ltbk;->q(Ltbq;)V

    .line 676
    .line 677
    .line 678
    return-void

    .line 679
    :pswitch_b
    iget-object v1, v0, Lsqg;->a:Ljava/lang/Object;

    .line 680
    .line 681
    check-cast v1, Ltbk;

    .line 682
    .line 683
    iget-object v1, v1, Ltbk;->g:Llhc;

    .line 684
    .line 685
    iget-object v0, v0, Lsqg;->b:Ljava/lang/Object;

    .line 686
    .line 687
    check-cast v0, Leta;

    .line 688
    .line 689
    invoke-virtual {v1, v0}, Llhc;->V(Leta;)V

    .line 690
    .line 691
    .line 692
    return-void

    .line 693
    :pswitch_c
    sget-object v1, Ltai;->a:Lxhg;

    .line 694
    .line 695
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 696
    .line 697
    .line 698
    move-result-object v1

    .line 699
    check-cast v1, Lxhd;

    .line 700
    .line 701
    const-string v3, "onDictationEnded"

    .line 702
    .line 703
    const/16 v4, 0x101

    .line 704
    .line 705
    invoke-interface {v1, v13, v3, v4, v12}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 706
    .line 707
    .line 708
    move-result-object v1

    .line 709
    check-cast v1, Lxhd;

    .line 710
    .line 711
    iget-object v3, v0, Lsqg;->a:Ljava/lang/Object;

    .line 712
    .line 713
    new-instance v4, Luuk;

    .line 714
    .line 715
    move-object v5, v3

    .line 716
    check-cast v5, Ljava/lang/Enum;

    .line 717
    .line 718
    invoke-direct {v4, v5}, Luuk;-><init>(Ljava/lang/Enum;)V

    .line 719
    .line 720
    .line 721
    const-string v5, "onDictationEnded: %s [SD]"

    .line 722
    .line 723
    invoke-interface {v1, v5, v4}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 724
    .line 725
    .line 726
    iget-object v0, v0, Lsqg;->b:Ljava/lang/Object;

    .line 727
    .line 728
    sget-object v1, Lj$/time/Instant;->EPOCH:Lj$/time/Instant;

    .line 729
    .line 730
    check-cast v0, Ltai;

    .line 731
    .line 732
    iput-object v1, v0, Ltai;->r:Lj$/time/Instant;

    .line 733
    .line 734
    iget-object v1, v0, Ltai;->i:Ltas;

    .line 735
    .line 736
    invoke-virtual {v1}, Ltas;->l()Z

    .line 737
    .line 738
    .line 739
    move-result v4

    .line 740
    if-eqz v4, :cond_10

    .line 741
    .line 742
    iget-object v4, v0, Ltai;->k:Labso;

    .line 743
    .line 744
    invoke-interface {v4}, Labso;->get()Ljava/lang/Object;

    .line 745
    .line 746
    .line 747
    move-result-object v4

    .line 748
    check-cast v4, Lylb;

    .line 749
    .line 750
    iget-object v5, v4, Lylb;->a:Ljava/lang/Object;

    .line 751
    .line 752
    sget-object v6, Less;->a:Less;

    .line 753
    .line 754
    invoke-virtual {v6}, Laaxe;->n()Laawz;

    .line 755
    .line 756
    .line 757
    move-result-object v6

    .line 758
    const/4 v7, 0x0

    .line 759
    new-array v9, v7, [Ljava/lang/Object;

    .line 760
    .line 761
    check-cast v5, Lszp;

    .line 762
    .line 763
    const v7, 0x7f140088

    .line 764
    .line 765
    .line 766
    invoke-virtual {v5, v7, v9}, Lszp;->q(I[Ljava/lang/Object;)Ljava/lang/String;

    .line 767
    .line 768
    .line 769
    move-result-object v5

    .line 770
    invoke-virtual {v6}, Laawz;->O()V

    .line 771
    .line 772
    .line 773
    iget-object v7, v6, Laawz;->b:Laaxe;

    .line 774
    .line 775
    check-cast v7, Less;

    .line 776
    .line 777
    invoke-static {v5}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 778
    .line 779
    .line 780
    iput-object v5, v7, Less;->b:Ljava/lang/String;

    .line 781
    .line 782
    invoke-virtual {v6}, Laawz;->J()Laaxe;

    .line 783
    .line 784
    .line 785
    move-result-object v5

    .line 786
    const-string v6, "build(...)"

    .line 787
    .line 788
    invoke-static {v5, v6}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 789
    .line 790
    .line 791
    check-cast v5, Less;

    .line 792
    .line 793
    iget-object v6, v5, Less;->b:Ljava/lang/String;

    .line 794
    .line 795
    invoke-virtual {v6}, Ljava/lang/String;->isEmpty()Z

    .line 796
    .line 797
    .line 798
    move-result v6

    .line 799
    if-nez v6, :cond_10

    .line 800
    .line 801
    iget-object v4, v4, Lylb;->b:Ljava/lang/Object;

    .line 802
    .line 803
    sget-object v6, Leta;->a:Leta;

    .line 804
    .line 805
    invoke-virtual {v6}, Laaxe;->n()Laawz;

    .line 806
    .line 807
    .line 808
    move-result-object v6

    .line 809
    invoke-virtual {v6}, Laawz;->O()V

    .line 810
    .line 811
    .line 812
    iget-object v7, v6, Laawz;->b:Laaxe;

    .line 813
    .line 814
    check-cast v7, Leta;

    .line 815
    .line 816
    invoke-static {v5}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 817
    .line 818
    .line 819
    iput-object v5, v7, Leta;->c:Ljava/lang/Object;

    .line 820
    .line 821
    const/16 v5, 0xc

    .line 822
    .line 823
    iput v5, v7, Leta;->b:I

    .line 824
    .line 825
    invoke-virtual {v6}, Laawz;->J()Laaxe;

    .line 826
    .line 827
    .line 828
    move-result-object v5

    .line 829
    check-cast v5, Leta;

    .line 830
    .line 831
    invoke-interface {v4, v5}, Ltba;->m(Leta;)V

    .line 832
    .line 833
    .line 834
    :cond_10
    invoke-virtual {v0}, Ltai;->J()Z

    .line 835
    .line 836
    .line 837
    move-result v4

    .line 838
    new-instance v5, Ltak;

    .line 839
    .line 840
    invoke-direct {v5, v1, v2}, Ltak;-><init>(Ljava/lang/Object;I)V

    .line 841
    .line 842
    .line 843
    invoke-virtual {v1, v5}, Ltas;->j(Lacxs;)V

    .line 844
    .line 845
    .line 846
    iget-object v1, v0, Ltai;->m:Ltba;

    .line 847
    .line 848
    check-cast v3, Labat;

    .line 849
    .line 850
    const/4 v6, 0x0

    .line 851
    invoke-interface {v1, v6, v3}, Ltba;->g(ZLabat;)V

    .line 852
    .line 853
    .line 854
    new-instance v2, Ltbg;

    .line 855
    .line 856
    invoke-direct {v2, v8}, Ltbg;-><init>(I)V

    .line 857
    .line 858
    .line 859
    invoke-interface {v1, v2}, Ltba;->n(Ltac;)V

    .line 860
    .line 861
    .line 862
    if-eqz v4, :cond_27

    .line 863
    .line 864
    iget-object v0, v0, Ltai;->j:Labso;

    .line 865
    .line 866
    invoke-interface {v0}, Labso;->get()Ljava/lang/Object;

    .line 867
    .line 868
    .line 869
    move-result-object v0

    .line 870
    check-cast v0, Lszv;

    .line 871
    .line 872
    invoke-interface {v0, v3}, Lszv;->c(Labat;)Lycb;

    .line 873
    .line 874
    .line 875
    move-result-object v0

    .line 876
    invoke-interface {v1, v0}, Ltba;->b(Lycb;)V

    .line 877
    .line 878
    .line 879
    return-void

    .line 880
    :pswitch_d
    iget-object v1, v0, Lsqg;->a:Ljava/lang/Object;

    .line 881
    .line 882
    check-cast v1, Ltai;

    .line 883
    .line 884
    iget-object v2, v1, Ltai;->i:Ltas;

    .line 885
    .line 886
    invoke-virtual {v2}, Ltas;->c()Ltan;

    .line 887
    .line 888
    .line 889
    move-result-object v3

    .line 890
    iget-object v3, v3, Ltan;->d:Ltar;

    .line 891
    .line 892
    invoke-virtual {v2}, Ltas;->c()Ltan;

    .line 893
    .line 894
    .line 895
    move-result-object v4

    .line 896
    iget-boolean v4, v4, Ltan;->b:Z

    .line 897
    .line 898
    iget-object v0, v0, Lsqg;->b:Ljava/lang/Object;

    .line 899
    .line 900
    if-eqz v4, :cond_11

    .line 901
    .line 902
    iget v4, v3, Ltar;->f:I

    .line 903
    .line 904
    const/4 v5, 0x3

    .line 905
    if-ne v4, v5, :cond_11

    .line 906
    .line 907
    iget-object v3, v3, Ltar;->b:Ljava/lang/String;

    .line 908
    .line 909
    invoke-virtual {v3}, Ljava/lang/String;->isEmpty()Z

    .line 910
    .line 911
    .line 912
    move-result v4

    .line 913
    if-nez v4, :cond_11

    .line 914
    .line 915
    move-object v4, v0

    .line 916
    check-cast v4, Lkzr;

    .line 917
    .line 918
    iget-object v5, v4, Lkzr;->c:Ljava/lang/String;

    .line 919
    .line 920
    invoke-virtual {v5, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 921
    .line 922
    .line 923
    move-result v5

    .line 924
    if-eqz v5, :cond_11

    .line 925
    .line 926
    iget-object v5, v1, Ltai;->o:Labso;

    .line 927
    .line 928
    invoke-interface {v5}, Labso;->get()Ljava/lang/Object;

    .line 929
    .line 930
    .line 931
    move-result-object v5

    .line 932
    check-cast v5, Ltea;

    .line 933
    .line 934
    invoke-interface {v5}, Ltea;->l()V

    .line 935
    .line 936
    .line 937
    iget-object v1, v1, Ltai;->n:Labso;

    .line 938
    .line 939
    invoke-interface {v1}, Labso;->get()Ljava/lang/Object;

    .line 940
    .line 941
    .line 942
    move-result-object v1

    .line 943
    check-cast v1, Ltby;

    .line 944
    .line 945
    iget-object v5, v4, Lkzr;->b:Ljava/lang/String;

    .line 946
    .line 947
    invoke-interface {v1, v3, v5}, Ltby;->d(Ljava/lang/String;Ljava/lang/String;)Lycb;

    .line 948
    .line 949
    .line 950
    move-result-object v1

    .line 951
    iget-object v4, v4, Lkzr;->b:Ljava/lang/String;

    .line 952
    .line 953
    const/4 v5, 0x2

    .line 954
    new-array v5, v5, [Ljava/lang/Object;

    .line 955
    .line 956
    const/16 v20, 0x0

    .line 957
    .line 958
    aput-object v4, v5, v20

    .line 959
    .line 960
    aput-object v3, v5, v8

    .line 961
    .line 962
    const-string v3, "Failed to set emoji preference %s for concept %s. [SD]"

    .line 963
    .line 964
    invoke-static {v1, v3, v5}, Ltjs;->k(Lycb;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 965
    .line 966
    .line 967
    :cond_11
    new-instance v9, Ltar;

    .line 968
    .line 969
    check-cast v0, Lkzr;

    .line 970
    .line 971
    iget-object v10, v0, Lkzr;->b:Ljava/lang/String;

    .line 972
    .line 973
    iget-object v11, v0, Lkzr;->c:Ljava/lang/String;

    .line 974
    .line 975
    iget-object v12, v0, Lkzr;->d:Laaxu;

    .line 976
    .line 977
    iget v1, v0, Lkzr;->e:I

    .line 978
    .line 979
    invoke-static {v1}, La;->aD(I)I

    .line 980
    .line 981
    .line 982
    move-result v1

    .line 983
    if-nez v1, :cond_12

    .line 984
    .line 985
    move v13, v8

    .line 986
    goto :goto_3

    .line 987
    :cond_12
    move v13, v1

    .line 988
    :goto_3
    iget-boolean v14, v0, Lkzr;->f:Z

    .line 989
    .line 990
    iget-boolean v15, v0, Lkzr;->g:Z

    .line 991
    .line 992
    invoke-direct/range {v9 .. v15}, Ltar;-><init>(Ljava/lang/String;Ljava/lang/String;Ljava/util/List;IZZ)V

    .line 993
    .line 994
    .line 995
    new-instance v0, Lrml;

    .line 996
    .line 997
    const/4 v5, 0x3

    .line 998
    invoke-direct {v0, v9, v2, v5, v7}, Lrml;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 999
    .line 1000
    .line 1001
    invoke-virtual {v2, v0}, Ltas;->j(Lacxs;)V

    .line 1002
    .line 1003
    .line 1004
    return-void

    .line 1005
    :pswitch_e
    sget-object v1, Ltai;->a:Lxhg;

    .line 1006
    .line 1007
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 1008
    .line 1009
    .line 1010
    move-result-object v1

    .line 1011
    check-cast v1, Lxhd;

    .line 1012
    .line 1013
    const-string v2, "onStickyChanged"

    .line 1014
    .line 1015
    const/16 v3, 0xcb

    .line 1016
    .line 1017
    invoke-interface {v1, v13, v2, v3, v12}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1018
    .line 1019
    .line 1020
    move-result-object v1

    .line 1021
    check-cast v1, Lxhd;

    .line 1022
    .line 1023
    iget-object v2, v0, Lsqg;->a:Ljava/lang/Object;

    .line 1024
    .line 1025
    const-string v3, "#onStickyChanged: %s [SD]"

    .line 1026
    .line 1027
    invoke-interface {v1, v3, v2}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 1028
    .line 1029
    .line 1030
    move-object/from16 v1, v16

    .line 1031
    .line 1032
    invoke-static {v2, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 1033
    .line 1034
    .line 1035
    new-instance v1, Ltak;

    .line 1036
    .line 1037
    invoke-direct {v1, v2, v8}, Ltak;-><init>(Ljava/lang/Object;I)V

    .line 1038
    .line 1039
    .line 1040
    iget-object v0, v0, Lsqg;->b:Ljava/lang/Object;

    .line 1041
    .line 1042
    check-cast v0, Ltai;

    .line 1043
    .line 1044
    iget-object v2, v0, Ltai;->i:Ltas;

    .line 1045
    .line 1046
    invoke-virtual {v2, v1}, Ltas;->j(Lacxs;)V

    .line 1047
    .line 1048
    .line 1049
    invoke-virtual {v0}, Ltai;->I()V

    .line 1050
    .line 1051
    .line 1052
    return-void

    .line 1053
    :pswitch_f
    iget-object v1, v0, Lsqg;->a:Ljava/lang/Object;

    .line 1054
    .line 1055
    check-cast v1, Ltai;

    .line 1056
    .line 1057
    invoke-virtual {v1}, Ltai;->F()V

    .line 1058
    .line 1059
    .line 1060
    new-instance v2, Lqda;

    .line 1061
    .line 1062
    iget-object v0, v0, Lsqg;->b:Ljava/lang/Object;

    .line 1063
    .line 1064
    const/16 v3, 0x14

    .line 1065
    .line 1066
    invoke-direct {v2, v0, v3}, Lqda;-><init>(Ljava/lang/Object;I)V

    .line 1067
    .line 1068
    .line 1069
    iget-object v3, v1, Ltai;->i:Ltas;

    .line 1070
    .line 1071
    invoke-virtual {v3, v2}, Ltas;->j(Lacxs;)V

    .line 1072
    .line 1073
    .line 1074
    check-cast v0, Lkyp;

    .line 1075
    .line 1076
    invoke-virtual {v0}, Lkyp;->ordinal()I

    .line 1077
    .line 1078
    .line 1079
    move-result v2

    .line 1080
    const/4 v15, 0x4

    .line 1081
    if-eq v2, v15, :cond_14

    .line 1082
    .line 1083
    const/16 v3, 0x8

    .line 1084
    .line 1085
    if-eq v2, v3, :cond_14

    .line 1086
    .line 1087
    const/16 v5, 0xc

    .line 1088
    .line 1089
    if-eq v2, v5, :cond_13

    .line 1090
    .line 1091
    iget-object v2, v1, Ltai;->m:Ltba;

    .line 1092
    .line 1093
    invoke-interface {v2}, Ltba;->a()V

    .line 1094
    .line 1095
    .line 1096
    goto :goto_4

    .line 1097
    :cond_13
    invoke-virtual {v1}, Ltai;->D()V

    .line 1098
    .line 1099
    .line 1100
    goto :goto_4

    .line 1101
    :cond_14
    invoke-virtual {v1, v8}, Ltai;->E(Z)V

    .line 1102
    .line 1103
    .line 1104
    :goto_4
    invoke-virtual {v1}, Ltai;->J()Z

    .line 1105
    .line 1106
    .line 1107
    move-result v2

    .line 1108
    if-eqz v2, :cond_27

    .line 1109
    .line 1110
    iget-object v2, v1, Ltai;->m:Ltba;

    .line 1111
    .line 1112
    iget-object v1, v1, Ltai;->j:Labso;

    .line 1113
    .line 1114
    invoke-interface {v1}, Labso;->get()Ljava/lang/Object;

    .line 1115
    .line 1116
    .line 1117
    move-result-object v1

    .line 1118
    check-cast v1, Lszv;

    .line 1119
    .line 1120
    invoke-interface {v1, v0}, Lszv;->e(Lkyp;)Lycb;

    .line 1121
    .line 1122
    .line 1123
    move-result-object v0

    .line 1124
    invoke-interface {v2, v0}, Ltba;->b(Lycb;)V

    .line 1125
    .line 1126
    .line 1127
    return-void

    .line 1128
    :pswitch_10
    iget-object v1, v0, Lsqg;->a:Ljava/lang/Object;

    .line 1129
    .line 1130
    check-cast v1, Ltai;

    .line 1131
    .line 1132
    invoke-virtual {v1}, Ltai;->J()Z

    .line 1133
    .line 1134
    .line 1135
    move-result v2

    .line 1136
    if-eqz v2, :cond_27

    .line 1137
    .line 1138
    iget-object v0, v0, Lsqg;->b:Ljava/lang/Object;

    .line 1139
    .line 1140
    iget-object v1, v1, Ltai;->j:Labso;

    .line 1141
    .line 1142
    invoke-interface {v1}, Labso;->get()Ljava/lang/Object;

    .line 1143
    .line 1144
    .line 1145
    move-result-object v1

    .line 1146
    check-cast v1, Lszv;

    .line 1147
    .line 1148
    check-cast v0, Lkyk;

    .line 1149
    .line 1150
    invoke-interface {v1, v0}, Lszv;->i(Lkyk;)Lycb;

    .line 1151
    .line 1152
    .line 1153
    move-result-object v0

    .line 1154
    const-string v1, "Tip event handling failed [SD]"

    .line 1155
    .line 1156
    const/4 v6, 0x0

    .line 1157
    new-array v2, v6, [Ljava/lang/Object;

    .line 1158
    .line 1159
    invoke-static {v0, v1, v2}, Ltjs;->k(Lycb;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 1160
    .line 1161
    .line 1162
    return-void

    .line 1163
    :pswitch_11
    move-object/from16 v1, v16

    .line 1164
    .line 1165
    sget-object v2, Ltai;->a:Lxhg;

    .line 1166
    .line 1167
    invoke-virtual {v2}, Lxgw;->b()Lxhu;

    .line 1168
    .line 1169
    .line 1170
    move-result-object v2

    .line 1171
    check-cast v2, Lxhd;

    .line 1172
    .line 1173
    const-string v3, "onDictationStarted"

    .line 1174
    .line 1175
    const/16 v4, 0xad

    .line 1176
    .line 1177
    invoke-interface {v2, v13, v3, v4, v12}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1178
    .line 1179
    .line 1180
    move-result-object v2

    .line 1181
    check-cast v2, Lxhd;

    .line 1182
    .line 1183
    iget-object v3, v0, Lsqg;->a:Ljava/lang/Object;

    .line 1184
    .line 1185
    const-string v4, "#onDictationStarted: %s [SD]"

    .line 1186
    .line 1187
    invoke-interface {v2, v4, v3}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 1188
    .line 1189
    .line 1190
    iget-object v0, v0, Lsqg;->b:Ljava/lang/Object;

    .line 1191
    .line 1192
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 1193
    .line 1194
    .line 1195
    move-result-object v2

    .line 1196
    check-cast v0, Ltai;

    .line 1197
    .line 1198
    iput-object v2, v0, Ltai;->r:Lj$/time/Instant;

    .line 1199
    .line 1200
    invoke-static {v3, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 1201
    .line 1202
    .line 1203
    new-instance v1, Ltak;

    .line 1204
    .line 1205
    const/4 v15, 0x4

    .line 1206
    invoke-direct {v1, v3, v15}, Ltak;-><init>(Ljava/lang/Object;I)V

    .line 1207
    .line 1208
    .line 1209
    iget-object v2, v0, Ltai;->i:Ltas;

    .line 1210
    .line 1211
    invoke-virtual {v2, v1}, Ltas;->j(Lacxs;)V

    .line 1212
    .line 1213
    .line 1214
    check-cast v3, Ltjn;

    .line 1215
    .line 1216
    iget-object v1, v3, Ltjn;->h:Lkyd;

    .line 1217
    .line 1218
    invoke-static {v1}, Lvki;->bf(Lkyd;)Z

    .line 1219
    .line 1220
    .line 1221
    move-result v1

    .line 1222
    if-nez v1, :cond_15

    .line 1223
    .line 1224
    iget-object v1, v0, Ltai;->m:Ltba;

    .line 1225
    .line 1226
    iget-object v3, v0, Ltai;->h:Labso;

    .line 1227
    .line 1228
    invoke-interface {v3}, Labso;->get()Ljava/lang/Object;

    .line 1229
    .line 1230
    .line 1231
    move-result-object v3

    .line 1232
    check-cast v3, Laalr;

    .line 1233
    .line 1234
    invoke-virtual {v2}, Ltas;->d()Ltaq;

    .line 1235
    .line 1236
    .line 1237
    move-result-object v2

    .line 1238
    new-instance v4, Ltbq;

    .line 1239
    .line 1240
    iget-object v3, v3, Laalr;->c:Ljava/lang/Object;

    .line 1241
    .line 1242
    invoke-virtual {v2}, Ltaq;->a()Lkxd;

    .line 1243
    .line 1244
    .line 1245
    move-result-object v12

    .line 1246
    invoke-virtual {v2}, Ltaq;->c()Ljava/util/Locale;

    .line 1247
    .line 1248
    .line 1249
    move-result-object v13

    .line 1250
    move-object v9, v3

    .line 1251
    check-cast v9, Lszp;

    .line 1252
    .line 1253
    iget-object v2, v9, Lszp;->b:Ltbm;

    .line 1254
    .line 1255
    sget-object v3, Ltau;->a:Ltau;

    .line 1256
    .line 1257
    invoke-interface {v2, v3}, Ltbm;->a(Ltau;)I

    .line 1258
    .line 1259
    .line 1260
    move-result v2

    .line 1261
    const/4 v6, 0x0

    .line 1262
    new-array v3, v6, [Ljava/lang/Object;

    .line 1263
    .line 1264
    invoke-virtual {v9, v2, v3}, Lszp;->q(I[Ljava/lang/Object;)Ljava/lang/String;

    .line 1265
    .line 1266
    .line 1267
    move-result-object v10

    .line 1268
    sget-object v11, Lxed;->a:Lwyx;

    .line 1269
    .line 1270
    const-string v2, "of(...)"

    .line 1271
    .line 1272
    invoke-static {v11, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 1273
    .line 1274
    .line 1275
    const/4 v14, 0x0

    .line 1276
    invoke-virtual/range {v9 .. v14}, Lszp;->p(Ljava/lang/String;Lwyx;Lkxd;Ljava/util/Locale;Z)Letb;

    .line 1277
    .line 1278
    .line 1279
    move-result-object v2

    .line 1280
    invoke-direct {v4, v2, v11}, Ltbq;-><init>(Letb;Ljava/util/List;)V

    .line 1281
    .line 1282
    .line 1283
    invoke-static {v4}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 1284
    .line 1285
    .line 1286
    move-result-object v2

    .line 1287
    invoke-interface {v1, v2}, Ltba;->l(Lycb;)V

    .line 1288
    .line 1289
    .line 1290
    goto :goto_5

    .line 1291
    :cond_15
    iget-object v1, v0, Ltai;->m:Ltba;

    .line 1292
    .line 1293
    new-instance v2, Ltbq;

    .line 1294
    .line 1295
    sget-object v3, Letb;->a:Letb;

    .line 1296
    .line 1297
    invoke-virtual {v3}, Laaxe;->n()Laawz;

    .line 1298
    .line 1299
    .line 1300
    move-result-object v3

    .line 1301
    sget-object v4, Lesv;->a:Lesv;

    .line 1302
    .line 1303
    invoke-virtual {v3}, Laawz;->O()V

    .line 1304
    .line 1305
    .line 1306
    iget-object v5, v3, Laawz;->b:Laaxe;

    .line 1307
    .line 1308
    check-cast v5, Letb;

    .line 1309
    .line 1310
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1311
    .line 1312
    .line 1313
    iput-object v4, v5, Letb;->c:Lesv;

    .line 1314
    .line 1315
    iget v4, v5, Letb;->b:I

    .line 1316
    .line 1317
    const/16 v17, 0x2

    .line 1318
    .line 1319
    or-int/lit8 v4, v4, 0x2

    .line 1320
    .line 1321
    iput v4, v5, Letb;->b:I

    .line 1322
    .line 1323
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    .line 1324
    .line 1325
    .line 1326
    move-result-object v3

    .line 1327
    check-cast v3, Letb;

    .line 1328
    .line 1329
    invoke-direct {v2, v3}, Ltbq;-><init>(Letb;)V

    .line 1330
    .line 1331
    .line 1332
    invoke-interface {v1, v2}, Ltba;->k(Ltbq;)V

    .line 1333
    .line 1334
    .line 1335
    :goto_5
    iget-object v0, v0, Ltai;->m:Ltba;

    .line 1336
    .line 1337
    invoke-interface {v0, v8}, Ltba;->f(Z)V

    .line 1338
    .line 1339
    .line 1340
    return-void

    .line 1341
    :pswitch_12
    iget-object v1, v0, Lsqg;->a:Ljava/lang/Object;

    .line 1342
    .line 1343
    check-cast v1, Ltai;

    .line 1344
    .line 1345
    iget-object v2, v1, Ltai;->i:Ltas;

    .line 1346
    .line 1347
    invoke-virtual {v2}, Ltas;->d()Ltaq;

    .line 1348
    .line 1349
    .line 1350
    move-result-object v3

    .line 1351
    invoke-virtual {v3}, Ltaq;->d()Z

    .line 1352
    .line 1353
    .line 1354
    move-result v3

    .line 1355
    iget-object v0, v0, Lsqg;->b:Ljava/lang/Object;

    .line 1356
    .line 1357
    const-string v4, "mutableContext"

    .line 1358
    .line 1359
    invoke-static {v0, v4}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 1360
    .line 1361
    .line 1362
    new-instance v4, Ltak;

    .line 1363
    .line 1364
    const/4 v5, 0x3

    .line 1365
    invoke-direct {v4, v0, v5}, Ltak;-><init>(Ljava/lang/Object;I)V

    .line 1366
    .line 1367
    .line 1368
    invoke-virtual {v2, v4}, Ltas;->j(Lacxs;)V

    .line 1369
    .line 1370
    .line 1371
    invoke-virtual {v2}, Ltas;->k()Z

    .line 1372
    .line 1373
    .line 1374
    move-result v0

    .line 1375
    if-eq v3, v0, :cond_27

    .line 1376
    .line 1377
    invoke-virtual {v1}, Ltai;->H()V

    .line 1378
    .line 1379
    .line 1380
    return-void

    .line 1381
    :pswitch_13
    sget-object v1, Lsxy;->a:Lxhg;

    .line 1382
    .line 1383
    invoke-virtual {v1}, Lxgw;->d()Lxhu;

    .line 1384
    .line 1385
    .line 1386
    move-result-object v1

    .line 1387
    check-cast v1, Lxhd;

    .line 1388
    .line 1389
    const/16 v2, 0x28d

    .line 1390
    .line 1391
    const-string v3, "KeyboardEventHandler.java"

    .line 1392
    .line 1393
    const-string v4, "com/google/android/libraries/inputmethod/voice/smartdictation/service/interaction/KeyboardEventHandler"

    .line 1394
    .line 1395
    const-string v5, "endCurrentDictationWithFailsafe"

    .line 1396
    .line 1397
    invoke-interface {v1, v4, v5, v2, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1398
    .line 1399
    .line 1400
    move-result-object v1

    .line 1401
    check-cast v1, Lxhd;

    .line 1402
    .line 1403
    const-string v2, "No active dictation. Running failsafe stop action. [SD]"

    .line 1404
    .line 1405
    invoke-interface {v1, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 1406
    .line 1407
    .line 1408
    iget-object v1, v0, Lsqg;->b:Ljava/lang/Object;

    .line 1409
    .line 1410
    check-cast v1, Lsxy;

    .line 1411
    .line 1412
    iget-object v1, v1, Lsxy;->f:Ltad;

    .line 1413
    .line 1414
    iget-object v0, v0, Lsqg;->a:Ljava/lang/Object;

    .line 1415
    .line 1416
    check-cast v0, Labat;

    .line 1417
    .line 1418
    invoke-interface {v1, v0}, Ltad;->e(Labat;)V

    .line 1419
    .line 1420
    .line 1421
    return-void

    .line 1422
    :pswitch_14
    iget-object v1, v0, Lsqg;->a:Ljava/lang/Object;

    .line 1423
    .line 1424
    check-cast v1, Lsqt;

    .line 1425
    .line 1426
    iget-object v2, v1, Lsqt;->i:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 1427
    .line 1428
    if-eqz v2, :cond_27

    .line 1429
    .line 1430
    const/4 v6, 0x0

    .line 1431
    invoke-virtual {v2, v6, v8}, Ljava/util/concurrent/atomic/AtomicBoolean;->compareAndSet(ZZ)Z

    .line 1432
    .line 1433
    .line 1434
    move-result v2

    .line 1435
    if-eqz v2, :cond_27

    .line 1436
    .line 1437
    iget-object v0, v0, Lsqg;->b:Ljava/lang/Object;

    .line 1438
    .line 1439
    sget-object v2, Lsqt;->a:Lxhg;

    .line 1440
    .line 1441
    invoke-virtual {v2}, Lxgw;->d()Lxhu;

    .line 1442
    .line 1443
    .line 1444
    move-result-object v2

    .line 1445
    const/16 v3, 0x10a

    .line 1446
    .line 1447
    const-string v4, "MicrophoneInputStreamWrapperImpl.kt"

    .line 1448
    .line 1449
    const-string v5, "com/google/android/libraries/inputmethod/voice/smartdictation/service/dictation/MicrophoneInputStreamWrapperImpl"

    .line 1450
    .line 1451
    const-string v6, "startSilenceMonitoring$<anonymous>$<anonymous>"

    .line 1452
    .line 1453
    invoke-interface {v2, v5, v6, v3, v4}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1454
    .line 1455
    .line 1456
    move-result-object v2

    .line 1457
    check-cast v2, Lxhd;

    .line 1458
    .line 1459
    const-string v3, "System silenced Gboard capture client. Stopping session. [SD]"

    .line 1460
    .line 1461
    invoke-interface {v2, v3}, Lxhd;->t(Ljava/lang/String;)V

    .line 1462
    .line 1463
    .line 1464
    invoke-virtual {v1}, Lsqt;->close()V

    .line 1465
    .line 1466
    .line 1467
    sget-object v1, Lsqw;->d:Lsqw;

    .line 1468
    .line 1469
    check-cast v0, Lsqe;

    .line 1470
    .line 1471
    invoke-virtual {v0, v1}, Lsqe;->a(Lsqw;)V

    .line 1472
    .line 1473
    .line 1474
    return-void

    .line 1475
    :pswitch_15
    iget-object v1, v0, Lsqg;->a:Ljava/lang/Object;

    .line 1476
    .line 1477
    check-cast v1, Lsqi;

    .line 1478
    .line 1479
    iget-object v2, v1, Lsqi;->c:Lsqf;

    .line 1480
    .line 1481
    iget-object v0, v0, Lsqg;->b:Ljava/lang/Object;

    .line 1482
    .line 1483
    if-ne v2, v0, :cond_27

    .line 1484
    .line 1485
    sget-object v2, Lsqi;->a:Lxhg;

    .line 1486
    .line 1487
    invoke-virtual {v2}, Lxgw;->b()Lxhu;

    .line 1488
    .line 1489
    .line 1490
    move-result-object v2

    .line 1491
    check-cast v2, Lxhd;

    .line 1492
    .line 1493
    const-string v3, "forget"

    .line 1494
    .line 1495
    const/16 v6, 0x8e

    .line 1496
    .line 1497
    invoke-interface {v2, v5, v3, v6, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1498
    .line 1499
    .line 1500
    move-result-object v2

    .line 1501
    check-cast v2, Lxhd;

    .line 1502
    .line 1503
    check-cast v0, Lsqf;

    .line 1504
    .line 1505
    iget-object v0, v0, Lsqf;->o:Ljava/lang/String;

    .line 1506
    .line 1507
    const-string v3, "Forgetting %s [SD]"

    .line 1508
    .line 1509
    invoke-interface {v2, v3, v0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 1510
    .line 1511
    .line 1512
    iput-object v7, v1, Lsqi;->c:Lsqf;

    .line 1513
    .line 1514
    return-void

    .line 1515
    :pswitch_16
    iget-object v1, v0, Lsqg;->a:Ljava/lang/Object;

    .line 1516
    .line 1517
    check-cast v1, Lsqi;

    .line 1518
    .line 1519
    iget-object v1, v1, Lsqi;->c:Lsqf;

    .line 1520
    .line 1521
    iget-object v0, v0, Lsqg;->b:Ljava/lang/Object;

    .line 1522
    .line 1523
    const-string v2, "dispatchButtonPress"

    .line 1524
    .line 1525
    if-nez v1, :cond_17

    .line 1526
    .line 1527
    sget-object v1, Lsqi;->a:Lxhg;

    .line 1528
    .line 1529
    invoke-virtual {v1}, Lxgw;->d()Lxhu;

    .line 1530
    .line 1531
    .line 1532
    move-result-object v1

    .line 1533
    check-cast v1, Lxhd;

    .line 1534
    .line 1535
    const/16 v3, 0x75

    .line 1536
    .line 1537
    invoke-interface {v1, v5, v2, v3, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1538
    .line 1539
    .line 1540
    move-result-object v1

    .line 1541
    check-cast v1, Lxhd;

    .line 1542
    .line 1543
    check-cast v0, Lkyb;

    .line 1544
    .line 1545
    iget-object v0, v0, Lkyb;->c:Laavs;

    .line 1546
    .line 1547
    if-nez v0, :cond_16

    .line 1548
    .line 1549
    sget-object v0, Laavs;->a:Laavs;

    .line 1550
    .line 1551
    :cond_16
    invoke-static {v0}, Ltjk;->a(Laavs;)Lkxr;

    .line 1552
    .line 1553
    .line 1554
    move-result-object v0

    .line 1555
    new-instance v2, Luuk;

    .line 1556
    .line 1557
    invoke-direct {v2, v0}, Luuk;-><init>(Ljava/lang/Enum;)V

    .line 1558
    .line 1559
    .line 1560
    const-string v0, "Ignoring button press outside dictation: %s [SD]"

    .line 1561
    .line 1562
    invoke-interface {v1, v0, v2}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 1563
    .line 1564
    .line 1565
    return-void

    .line 1566
    :cond_17
    move-object v3, v0

    .line 1567
    check-cast v3, Lkyb;

    .line 1568
    .line 1569
    iget-object v3, v3, Lkyb;->c:Laavs;

    .line 1570
    .line 1571
    if-nez v3, :cond_18

    .line 1572
    .line 1573
    sget-object v3, Laavs;->a:Laavs;

    .line 1574
    .line 1575
    :cond_18
    invoke-static {v3}, Ltjk;->a(Laavs;)Lkxr;

    .line 1576
    .line 1577
    .line 1578
    move-result-object v3

    .line 1579
    sget-object v4, Lsqf;->a:Lxhg;

    .line 1580
    .line 1581
    invoke-virtual {v4}, Lxgw;->b()Lxhu;

    .line 1582
    .line 1583
    .line 1584
    move-result-object v4

    .line 1585
    check-cast v4, Lxhd;

    .line 1586
    .line 1587
    const/16 v5, 0x18f

    .line 1588
    .line 1589
    const-string v6, "Dictation.java"

    .line 1590
    .line 1591
    const-string v8, "com/google/android/libraries/inputmethod/voice/smartdictation/service/dictation/Dictation"

    .line 1592
    .line 1593
    invoke-interface {v4, v8, v2, v5, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1594
    .line 1595
    .line 1596
    move-result-object v2

    .line 1597
    check-cast v2, Lxhd;

    .line 1598
    .line 1599
    new-instance v4, Luuk;

    .line 1600
    .line 1601
    invoke-direct {v4, v3}, Luuk;-><init>(Ljava/lang/Enum;)V

    .line 1602
    .line 1603
    .line 1604
    const-string v5, "Handling ButtonPressedEvent: %s [SD]"

    .line 1605
    .line 1606
    invoke-interface {v2, v5, v4}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 1607
    .line 1608
    .line 1609
    sget-object v2, Lkxr;->b:Lkxr;

    .line 1610
    .line 1611
    invoke-virtual {v3, v2}, Lkxr;->equals(Ljava/lang/Object;)Z

    .line 1612
    .line 1613
    .line 1614
    move-result v2

    .line 1615
    if-eqz v2, :cond_19

    .line 1616
    .line 1617
    sget-object v0, Labat;->c:Labat;

    .line 1618
    .line 1619
    invoke-virtual {v1, v0}, Lsqf;->g(Labat;)V

    .line 1620
    .line 1621
    .line 1622
    return-void

    .line 1623
    :cond_19
    iget-object v1, v1, Lsqf;->c:Ltgb;

    .line 1624
    .line 1625
    new-instance v2, Ltft;

    .line 1626
    .line 1627
    const/4 v3, 0x7

    .line 1628
    invoke-direct {v2, v1, v0, v3, v7}, Ltft;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 1629
    .line 1630
    .line 1631
    iget-object v0, v1, Ltgb;->b:Ljava/util/concurrent/Executor;

    .line 1632
    .line 1633
    invoke-interface {v0, v2}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 1634
    .line 1635
    .line 1636
    return-void

    .line 1637
    :cond_1a
    :goto_6
    iget-object v2, v2, Letd;->c:Lesx;

    .line 1638
    .line 1639
    if-nez v2, :cond_1b

    .line 1640
    .line 1641
    sget-object v2, Lesx;->a:Lesx;

    .line 1642
    .line 1643
    :cond_1b
    iput-object v2, v1, Ltfx;->o:Lesx;

    .line 1644
    .line 1645
    iget-object v2, v1, Ltfx;->w:Luci;

    .line 1646
    .line 1647
    iget-object v3, v1, Ltfx;->o:Lesx;

    .line 1648
    .line 1649
    const-string v4, "configurationData"

    .line 1650
    .line 1651
    invoke-static {v3, v4}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 1652
    .line 1653
    .line 1654
    new-instance v4, Liat;

    .line 1655
    .line 1656
    const/16 v5, 0x9

    .line 1657
    .line 1658
    invoke-direct {v4, v3, v5}, Liat;-><init>(Ljava/lang/Object;I)V

    .line 1659
    .line 1660
    .line 1661
    iget-object v3, v2, Luci;->b:Ljava/lang/Object;

    .line 1662
    .line 1663
    check-cast v3, Ljava/util/concurrent/atomic/AtomicReference;

    .line 1664
    .line 1665
    invoke-static {v3, v4}, Lj$/util/concurrent/atomic/DesugarAtomicReference;->updateAndGet(Ljava/util/concurrent/atomic/AtomicReference;Ljava/util/function/UnaryOperator;)Ljava/lang/Object;

    .line 1666
    .line 1667
    .line 1668
    iget-object v3, v1, Ltfx;->d:Ltev;

    .line 1669
    .line 1670
    invoke-virtual {v2}, Luci;->q()Ltjz;

    .line 1671
    .line 1672
    .line 1673
    move-result-object v2

    .line 1674
    iget-object v4, v0, Lkyy;->c:Letd;

    .line 1675
    .line 1676
    if-nez v4, :cond_1c

    .line 1677
    .line 1678
    sget-object v4, Letd;->a:Letd;

    .line 1679
    .line 1680
    :cond_1c
    invoke-interface {v3, v4}, Ltev;->g(Letd;)V

    .line 1681
    .line 1682
    .line 1683
    sget-object v4, Lsnk;->Q:Lomh;

    .line 1684
    .line 1685
    invoke-interface {v4}, Lomh;->g()Ljava/lang/Object;

    .line 1686
    .line 1687
    .line 1688
    move-result-object v4

    .line 1689
    check-cast v4, Ljava/lang/Boolean;

    .line 1690
    .line 1691
    invoke-virtual {v4}, Ljava/lang/Boolean;->booleanValue()Z

    .line 1692
    .line 1693
    .line 1694
    move-result v4

    .line 1695
    if-eqz v4, :cond_1d

    .line 1696
    .line 1697
    iget-object v4, v1, Ltfx;->h:Ltjy;

    .line 1698
    .line 1699
    iget-object v4, v4, Ltjy;->g:Lkyd;

    .line 1700
    .line 1701
    sget-object v5, Lkyd;->c:Lkyd;

    .line 1702
    .line 1703
    if-eq v4, v5, :cond_1e

    .line 1704
    .line 1705
    :cond_1d
    move v8, v6

    .line 1706
    :cond_1e
    iget-object v4, v2, Ltjz;->a:Ljava/lang/Object;

    .line 1707
    .line 1708
    iget-object v2, v2, Ltjz;->c:Ljava/lang/Object;

    .line 1709
    .line 1710
    check-cast v4, Lszc;

    .line 1711
    .line 1712
    iget-object v4, v4, Lszc;->c:Lesx;

    .line 1713
    .line 1714
    check-cast v2, Lvet;

    .line 1715
    .line 1716
    invoke-virtual {v2}, Lvet;->f()Z

    .line 1717
    .line 1718
    .line 1719
    move-result v2

    .line 1720
    invoke-static {v4, v2, v8}, Lsyz;->b(Lesx;ZZ)Lkxh;

    .line 1721
    .line 1722
    .line 1723
    move-result-object v2

    .line 1724
    iget-object v4, v0, Lkyy;->c:Letd;

    .line 1725
    .line 1726
    if-nez v4, :cond_1f

    .line 1727
    .line 1728
    sget-object v4, Letd;->a:Letd;

    .line 1729
    .line 1730
    :cond_1f
    invoke-interface {v3, v4, v2}, Ltev;->e(Letd;Lkxh;)V

    .line 1731
    .line 1732
    .line 1733
    sget-object v3, Lkxh;->b:Lkxh;

    .line 1734
    .line 1735
    invoke-virtual {v2, v3}, Lkxh;->equals(Ljava/lang/Object;)Z

    .line 1736
    .line 1737
    .line 1738
    move-result v3

    .line 1739
    if-eqz v3, :cond_25

    .line 1740
    .line 1741
    iget-object v2, v0, Lkyy;->c:Letd;

    .line 1742
    .line 1743
    if-nez v2, :cond_20

    .line 1744
    .line 1745
    sget-object v3, Letd;->a:Letd;

    .line 1746
    .line 1747
    goto :goto_7

    .line 1748
    :cond_20
    move-object v3, v2

    .line 1749
    :goto_7
    iget-boolean v3, v3, Letd;->m:Z

    .line 1750
    .line 1751
    if-nez v3, :cond_23

    .line 1752
    .line 1753
    iget-object v3, v1, Ltfx;->c:Ltad;

    .line 1754
    .line 1755
    if-nez v2, :cond_21

    .line 1756
    .line 1757
    sget-object v2, Letd;->a:Letd;

    .line 1758
    .line 1759
    :cond_21
    iget-object v4, v0, Lkyy;->d:Letc;

    .line 1760
    .line 1761
    if-nez v4, :cond_22

    .line 1762
    .line 1763
    sget-object v4, Letc;->a:Letc;

    .line 1764
    .line 1765
    :cond_22
    iget-object v5, v1, Ltfx;->r:Ltac;

    .line 1766
    .line 1767
    invoke-interface {v3, v2, v4, v5}, Ltad;->r(Letd;Letc;Ltac;)V

    .line 1768
    .line 1769
    .line 1770
    :cond_23
    iget-object v1, v1, Ltfx;->e:Ltgj;

    .line 1771
    .line 1772
    iget-object v0, v0, Lkyy;->c:Letd;

    .line 1773
    .line 1774
    if-nez v0, :cond_24

    .line 1775
    .line 1776
    sget-object v0, Letd;->a:Letd;

    .line 1777
    .line 1778
    :cond_24
    new-instance v2, Ltft;

    .line 1779
    .line 1780
    const/16 v5, 0xc

    .line 1781
    .line 1782
    invoke-direct {v2, v1, v0, v5, v7}, Ltft;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 1783
    .line 1784
    .line 1785
    invoke-virtual {v1, v2}, Ltgj;->e(Ljava/lang/Runnable;)V

    .line 1786
    .line 1787
    .line 1788
    goto :goto_8

    .line 1789
    :cond_25
    sget-object v0, Ltfx;->a:Lxhg;

    .line 1790
    .line 1791
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 1792
    .line 1793
    .line 1794
    move-result-object v0

    .line 1795
    check-cast v0, Lxhd;

    .line 1796
    .line 1797
    const-string v3, "handleInitParams"

    .line 1798
    .line 1799
    const/16 v4, 0x1c4

    .line 1800
    .line 1801
    invoke-interface {v0, v11, v3, v4, v9}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1802
    .line 1803
    .line 1804
    move-result-object v0

    .line 1805
    check-cast v0, Lxhd;

    .line 1806
    .line 1807
    new-instance v3, Luuk;

    .line 1808
    .line 1809
    invoke-direct {v3, v2}, Luuk;-><init>(Ljava/lang/Enum;)V

    .line 1810
    .line 1811
    .line 1812
    const-string v2, "Stopping dictation due to FIELD_NOT_ELIGIBLE, eligibility=%s [SD]"

    .line 1813
    .line 1814
    invoke-interface {v0, v2, v3}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 1815
    .line 1816
    .line 1817
    sget-object v0, Ltfw;->l:Ltfw;

    .line 1818
    .line 1819
    invoke-virtual {v1, v0, v7}, Ltfx;->b(Ltfw;Ljava/lang/Throwable;)V

    .line 1820
    .line 1821
    .line 1822
    goto :goto_8

    .line 1823
    :cond_26
    sget-object v0, Ltfx;->a:Lxhg;

    .line 1824
    .line 1825
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 1826
    .line 1827
    .line 1828
    move-result-object v0

    .line 1829
    check-cast v0, Lxhd;

    .line 1830
    .line 1831
    const-string v2, "handleInitParams"

    .line 1832
    .line 1833
    const/16 v3, 0x1b7

    .line 1834
    .line 1835
    invoke-interface {v0, v11, v2, v3, v9}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1836
    .line 1837
    .line 1838
    move-result-object v0

    .line 1839
    check-cast v0, Lxhd;

    .line 1840
    .line 1841
    iget-object v1, v1, Ltfx;->q:Ljava/lang/String;

    .line 1842
    .line 1843
    const-string v2, "%s stopped, ignoring handleInitParams [SD]"

    .line 1844
    .line 1845
    invoke-interface {v0, v2, v1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 1846
    .line 1847
    .line 1848
    :cond_27
    :goto_8
    return-void

    .line 1849
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_16
        :pswitch_15
        :pswitch_14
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
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch

    .line 1850
    .line 1851
    .line 1852
    .line 1853
    .line 1854
    .line 1855
    .line 1856
    .line 1857
    .line 1858
    .line 1859
    .line 1860
    .line 1861
    .line 1862
    .line 1863
    .line 1864
    .line 1865
    .line 1866
    .line 1867
    .line 1868
    .line 1869
    .line 1870
    .line 1871
    .line 1872
    .line 1873
    .line 1874
    .line 1875
    .line 1876
    .line 1877
    .line 1878
    .line 1879
    .line 1880
    .line 1881
    .line 1882
    .line 1883
    .line 1884
    .line 1885
    .line 1886
    .line 1887
    .line 1888
    .line 1889
    .line 1890
    .line 1891
    .line 1892
    .line 1893
    :pswitch_data_1
    .packed-switch 0x9
        :pswitch_6
        :pswitch_5
        :pswitch_4
    .end packed-switch
.end method
