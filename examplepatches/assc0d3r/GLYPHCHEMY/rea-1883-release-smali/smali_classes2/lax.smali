.class public final synthetic Llax;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lyah;


# instance fields
.field private final synthetic $cid:I


# direct methods
.method public synthetic constructor <init>(I)V
    .locals 0

    .line 1
    iput p1, p0, Llax;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)Lycb;
    .locals 7

    .line 1
    iget p0, p0, Llax;->$cid:I

    .line 2
    .line 3
    const/4 v0, 0x5

    .line 4
    const/4 v1, 0x3

    .line 5
    const/4 v2, 0x0

    .line 6
    packed-switch p0, :pswitch_data_0

    .line 7
    .line 8
    .line 9
    move-object p0, p1

    .line 10
    sget-object p1, Ltfx;->a:Lxhg;

    .line 11
    .line 12
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 13
    .line 14
    .line 15
    move-result-object v0

    .line 16
    const/16 v5, 0x91

    .line 17
    .line 18
    const-string v6, "Oration.java"

    .line 19
    .line 20
    const-string v2, "Failed to complete oration stop future. Possibly GC exception. [SD]"

    .line 21
    .line 22
    const-string v3, "com/google/android/libraries/inputmethod/voice/smartdictation/service/oration/Oration"

    .line 23
    .line 24
    const-string v4, "<init>"

    .line 25
    .line 26
    move-object v1, p0

    .line 27
    invoke-static/range {v0 .. v6}, Ldkc;->h(Lxhu;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;)V

    .line 28
    .line 29
    .line 30
    sget-object p0, Lybx;->a:Lycb;

    .line 31
    .line 32
    return-object p0

    .line 33
    :pswitch_0
    move-object v6, p1

    .line 34
    check-cast v6, Ljava/lang/Throwable;

    .line 35
    .line 36
    instance-of p0, v6, Ltfj;

    .line 37
    .line 38
    if-nez p0, :cond_0

    .line 39
    .line 40
    instance-of p0, v6, Ltfi;

    .line 41
    .line 42
    if-nez p0, :cond_0

    .line 43
    .line 44
    sget-object p0, Ltfk;->a:Lxhg;

    .line 45
    .line 46
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 47
    .line 48
    .line 49
    move-result-object v0

    .line 50
    const/16 v4, 0xcf

    .line 51
    .line 52
    const-string v5, "AsrSession.java"

    .line 53
    .line 54
    const-string v1, "Failed to complete ASR started future. Possibly GC exception. [SD]"

    .line 55
    .line 56
    const-string v2, "com/google/android/libraries/inputmethod/voice/smartdictation/service/oration/AsrSession"

    .line 57
    .line 58
    const-string v3, "start"

    .line 59
    .line 60
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 61
    .line 62
    .line 63
    sget-object p0, Lybx;->a:Lycb;

    .line 64
    .line 65
    return-object p0

    .line 66
    :cond_0
    invoke-static {v6}, Lxku;->ah(Ljava/lang/Throwable;)Lycb;

    .line 67
    .line 68
    .line 69
    move-result-object p0

    .line 70
    return-object p0

    .line 71
    :pswitch_1
    check-cast p1, Lacjv;

    .line 72
    .line 73
    sget-object p0, Lsxy;->a:Lxhg;

    .line 74
    .line 75
    iget-object p0, p1, Lacjv;->a:Ljava/lang/Object;

    .line 76
    .line 77
    check-cast p0, Lsqf;

    .line 78
    .line 79
    iget-object p1, p0, Lsqf;->e:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 80
    .line 81
    invoke-virtual {p1}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 82
    .line 83
    .line 84
    move-result p1

    .line 85
    if-eqz p1, :cond_1

    .line 86
    .line 87
    sget-object p0, Lybx;->a:Lycb;

    .line 88
    .line 89
    return-object p0

    .line 90
    :cond_1
    sget-object p1, Lsqf;->a:Lxhg;

    .line 91
    .line 92
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 93
    .line 94
    .line 95
    move-result-object p1

    .line 96
    check-cast p1, Lxhd;

    .line 97
    .line 98
    const/16 v1, 0x209

    .line 99
    .line 100
    const-string v3, "Dictation.java"

    .line 101
    .line 102
    const-string v4, "com/google/android/libraries/inputmethod/voice/smartdictation/service/dictation/Dictation$Controller"

    .line 103
    .line 104
    const-string v5, "pause"

    .line 105
    .line 106
    invoke-interface {p1, v4, v5, v1, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 107
    .line 108
    .line 109
    move-result-object p1

    .line 110
    check-cast p1, Lxhd;

    .line 111
    .line 112
    iget-object v1, p0, Lsqf;->o:Ljava/lang/String;

    .line 113
    .line 114
    const-string v3, "Pausing dictation %s [SD]"

    .line 115
    .line 116
    invoke-interface {p1, v3, v1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 117
    .line 118
    .line 119
    sget-object p1, Lsnk;->ac:Lomh;

    .line 120
    .line 121
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 122
    .line 123
    .line 124
    move-result-object p1

    .line 125
    check-cast p1, Ljava/lang/Boolean;

    .line 126
    .line 127
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 128
    .line 129
    .line 130
    move-result p1

    .line 131
    if-eqz p1, :cond_3

    .line 132
    .line 133
    iget-object p1, p0, Lsqf;->j:Ltfm;

    .line 134
    .line 135
    sget-object v1, Ltfm;->a:Lxhg;

    .line 136
    .line 137
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 138
    .line 139
    .line 140
    move-result-object v1

    .line 141
    const/16 v3, 0x84

    .line 142
    .line 143
    const-string v4, "AsrSessionManager.kt"

    .line 144
    .line 145
    const-string v6, "com/google/android/libraries/inputmethod/voice/smartdictation/service/oration/AsrSessionManager"

    .line 146
    .line 147
    invoke-interface {v1, v6, v5, v3, v4}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 148
    .line 149
    .line 150
    move-result-object v1

    .line 151
    check-cast v1, Lxhd;

    .line 152
    .line 153
    iget-object v3, p1, Ltfm;->d:Ltfk;

    .line 154
    .line 155
    if-eqz v3, :cond_2

    .line 156
    .line 157
    iget-object v2, v3, Ltfk;->q:Ljava/lang/String;

    .line 158
    .line 159
    :cond_2
    const-string v3, "#pause pausing asrSession:%s [SD]"

    .line 160
    .line 161
    invoke-interface {v1, v3, v2}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 162
    .line 163
    .line 164
    iget-object p1, p1, Ltfm;->d:Ltfk;

    .line 165
    .line 166
    if-eqz p1, :cond_3

    .line 167
    .line 168
    new-instance v1, Lsbh;

    .line 169
    .line 170
    const/16 v2, 0xe

    .line 171
    .line 172
    invoke-direct {v1, p1, v2}, Lsbh;-><init>(Ljava/lang/Object;I)V

    .line 173
    .line 174
    .line 175
    iget-object p1, p1, Ltfk;->p:Ljava/util/concurrent/Executor;

    .line 176
    .line 177
    invoke-interface {p1, v1}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 178
    .line 179
    .line 180
    :cond_3
    iget-object p0, p0, Lsqf;->c:Ltgb;

    .line 181
    .line 182
    new-instance p1, Ltfh;

    .line 183
    .line 184
    invoke-direct {p1, p0, v0}, Ltfh;-><init>(Ljava/lang/Object;I)V

    .line 185
    .line 186
    .line 187
    iget-object p0, p0, Ltgb;->b:Ljava/util/concurrent/Executor;

    .line 188
    .line 189
    invoke-static {p1, p0}, Lxku;->al(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)Lycb;

    .line 190
    .line 191
    .line 192
    move-result-object p0

    .line 193
    return-object p0

    .line 194
    :pswitch_2
    check-cast p1, Ljava/util/List;

    .line 195
    .line 196
    invoke-interface {p1}, Ljava/util/List;->isEmpty()Z

    .line 197
    .line 198
    .line 199
    move-result p0

    .line 200
    if-nez p0, :cond_4

    .line 201
    .line 202
    new-instance p0, Lstd;

    .line 203
    .line 204
    sget-object v0, Lstq;->a:Lstq;

    .line 205
    .line 206
    invoke-direct {p0, v1, p1, v0}, Lstd;-><init>(ILjava/util/List;Lssx;)V

    .line 207
    .line 208
    .line 209
    invoke-static {p0}, Lj$/util/Optional;->of(Ljava/lang/Object;)Lj$/util/Optional;

    .line 210
    .line 211
    .line 212
    move-result-object p0

    .line 213
    invoke-static {p0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 214
    .line 215
    .line 216
    move-result-object p0

    .line 217
    return-object p0

    .line 218
    :cond_4
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    .line 219
    .line 220
    .line 221
    move-result-object p0

    .line 222
    invoke-static {p0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 223
    .line 224
    .line 225
    move-result-object p0

    .line 226
    return-object p0

    .line 227
    :pswitch_3
    sget-object p0, Lsqf;->a:Lxhg;

    .line 228
    .line 229
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 230
    .line 231
    .line 232
    move-result-object v0

    .line 233
    const/16 v5, 0x9c

    .line 234
    .line 235
    const-string v6, "Dictation.java"

    .line 236
    .line 237
    const-string v2, "Failed to complete dictation stop future. Possibly GC exception. [SD]"

    .line 238
    .line 239
    const-string v3, "com/google/android/libraries/inputmethod/voice/smartdictation/service/dictation/Dictation"

    .line 240
    .line 241
    const-string v4, "<init>"

    .line 242
    .line 243
    move-object v1, p1

    .line 244
    invoke-static/range {v0 .. v6}, Ldkc;->h(Lxhu;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;)V

    .line 245
    .line 246
    .line 247
    sget-object p0, Labat;->I:Labat;

    .line 248
    .line 249
    invoke-static {p0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 250
    .line 251
    .line 252
    move-result-object p0

    .line 253
    return-object p0

    .line 254
    :pswitch_4
    move-object p0, p1

    .line 255
    move-object p1, p0

    .line 256
    check-cast p1, Llut;

    .line 257
    .line 258
    sget-object p0, Lsdd;->a:Lxhg;

    .line 259
    .line 260
    invoke-virtual {p1}, Llut;->b()Lmgt;

    .line 261
    .line 262
    .line 263
    move-result-object p0

    .line 264
    invoke-static {p0}, Lpjh;->bo(Lmgt;)Lycb;

    .line 265
    .line 266
    .line 267
    move-result-object p0

    .line 268
    return-object p0

    .line 269
    :pswitch_5
    move-object p0, p1

    .line 270
    move-object p1, p0

    .line 271
    check-cast p1, Llut;

    .line 272
    .line 273
    invoke-virtual {p1}, Llut;->d()Lmgt;

    .line 274
    .line 275
    .line 276
    move-result-object p0

    .line 277
    invoke-static {p0}, Lpjh;->bo(Lmgt;)Lycb;

    .line 278
    .line 279
    .line 280
    move-result-object p0

    .line 281
    return-object p0

    .line 282
    :pswitch_6
    move-object p0, p1

    .line 283
    move-object p1, p0

    .line 284
    check-cast p1, Llut;

    .line 285
    .line 286
    invoke-virtual {p1}, Llut;->b()Lmgt;

    .line 287
    .line 288
    .line 289
    move-result-object p0

    .line 290
    invoke-static {p0}, Lpjh;->bo(Lmgt;)Lycb;

    .line 291
    .line 292
    .line 293
    move-result-object p0

    .line 294
    return-object p0

    .line 295
    :pswitch_7
    move-object p0, p1

    .line 296
    move-object p1, p0

    .line 297
    check-cast p1, Ljava/lang/Throwable;

    .line 298
    .line 299
    const-string p0, "generateResponse"

    .line 300
    .line 301
    invoke-static {p1, p0}, Losz;->k(Ljava/lang/Throwable;Ljava/lang/String;)Lycb;

    .line 302
    .line 303
    .line 304
    move-result-object p0

    .line 305
    return-object p0

    .line 306
    :pswitch_8
    move-object p0, p1

    .line 307
    move-object p1, p0

    .line 308
    check-cast p1, Ljava/lang/Throwable;

    .line 309
    .line 310
    const-string p0, "generateResponseForTextStylization"

    .line 311
    .line 312
    invoke-static {p1, p0}, Losz;->k(Ljava/lang/Throwable;Ljava/lang/String;)Lycb;

    .line 313
    .line 314
    .line 315
    move-result-object p0

    .line 316
    return-object p0

    .line 317
    :pswitch_9
    move-object p0, p1

    .line 318
    move-object p1, p0

    .line 319
    check-cast p1, Lntb;

    .line 320
    .line 321
    invoke-interface {p1}, Lntb;->j()Lorm;

    .line 322
    .line 323
    .line 324
    move-result-object p0

    .line 325
    return-object p0

    .line 326
    :pswitch_a
    move-object p0, p1

    .line 327
    move-object p1, p0

    .line 328
    check-cast p1, Lntb;

    .line 329
    .line 330
    invoke-interface {p1}, Lntb;->h()Lorm;

    .line 331
    .line 332
    .line 333
    move-result-object p0

    .line 334
    return-object p0

    .line 335
    :pswitch_b
    move-object p0, p1

    .line 336
    move-object p1, p0

    .line 337
    check-cast p1, Lntb;

    .line 338
    .line 339
    invoke-interface {p1}, Lntb;->f()Lorm;

    .line 340
    .line 341
    .line 342
    move-result-object p0

    .line 343
    return-object p0

    .line 344
    :pswitch_c
    move-object p0, p1

    .line 345
    move-object p1, p0

    .line 346
    check-cast p1, Lntb;

    .line 347
    .line 348
    invoke-interface {p1}, Lntb;->i()Lorm;

    .line 349
    .line 350
    .line 351
    move-result-object p0

    .line 352
    return-object p0

    .line 353
    :pswitch_d
    move-object p0, p1

    .line 354
    move-object p1, p0

    .line 355
    check-cast p1, Llba;

    .line 356
    .line 357
    iget-object p0, p1, Llba;->h:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 358
    .line 359
    const/4 v2, 0x0

    .line 360
    invoke-virtual {p0, v2}, Ljava/util/concurrent/atomic/AtomicInteger;->set(I)V

    .line 361
    .line 362
    .line 363
    iget-object p0, p1, Llba;->i:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 364
    .line 365
    invoke-virtual {p0, v2}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 366
    .line 367
    .line 368
    iget-object p0, p1, Llba;->d:Llaw;

    .line 369
    .line 370
    iget-object p0, p0, Llaw;->a:Ljava/net/URI;

    .line 371
    .line 372
    invoke-virtual {p1, p0}, Llba;->d(Ljava/net/URI;)Lybv;

    .line 373
    .line 374
    .line 375
    move-result-object p0

    .line 376
    new-instance v2, Lkpu;

    .line 377
    .line 378
    invoke-direct {v2, p1, v1}, Lkpu;-><init>(Ljava/lang/Object;I)V

    .line 379
    .line 380
    .line 381
    iget-object v1, p1, Llba;->e:Ljava/util/concurrent/Executor;

    .line 382
    .line 383
    invoke-virtual {p0, v2, v1}, Lybv;->x(Lyah;Ljava/util/concurrent/Executor;)Lybv;

    .line 384
    .line 385
    .line 386
    move-result-object p0

    .line 387
    new-instance v2, Llax;

    .line 388
    .line 389
    const/4 v3, 0x4

    .line 390
    invoke-direct {v2, v3}, Llax;-><init>(I)V

    .line 391
    .line 392
    .line 393
    const-class v4, Llbp;

    .line 394
    .line 395
    invoke-virtual {p0, v4, v2, v1}, Lybv;->u(Ljava/lang/Class;Lyah;Ljava/util/concurrent/Executor;)Lybv;

    .line 396
    .line 397
    .line 398
    move-result-object p0

    .line 399
    new-instance v2, Lkpu;

    .line 400
    .line 401
    invoke-direct {v2, p1, v3}, Lkpu;-><init>(Ljava/lang/Object;I)V

    .line 402
    .line 403
    .line 404
    const-class v3, Ljava/lang/Throwable;

    .line 405
    .line 406
    invoke-virtual {p0, v3, v2, v1}, Lybv;->u(Ljava/lang/Class;Lyah;Ljava/util/concurrent/Executor;)Lybv;

    .line 407
    .line 408
    .line 409
    move-result-object p0

    .line 410
    new-instance v2, Lkpu;

    .line 411
    .line 412
    invoke-direct {v2, p1, v0}, Lkpu;-><init>(Ljava/lang/Object;I)V

    .line 413
    .line 414
    .line 415
    invoke-virtual {p0, v2, v1}, Lybv;->x(Lyah;Ljava/util/concurrent/Executor;)Lybv;

    .line 416
    .line 417
    .line 418
    move-result-object p0

    .line 419
    iget-object p1, p1, Llba;->f:Lycc;

    .line 420
    .line 421
    invoke-virtual {p0, p1, v1}, Lxzq;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 422
    .line 423
    .line 424
    goto :goto_0

    .line 425
    :pswitch_e
    move-object p0, p1

    .line 426
    move-object p1, p0

    .line 427
    check-cast p1, Llbt;

    .line 428
    .line 429
    sget-object p0, Lybx;->a:Lycb;

    .line 430
    .line 431
    goto :goto_0

    .line 432
    :pswitch_f
    move-object p0, p1

    .line 433
    move-object p1, p0

    .line 434
    check-cast p1, Llbp;

    .line 435
    .line 436
    sget-object p0, Llba;->a:Ljava/util/regex/Pattern;

    .line 437
    .line 438
    invoke-static {p1}, Lwcs;->bA(Ljava/lang/Object;)V

    .line 439
    .line 440
    .line 441
    iget-object p0, p1, Llbp;->a:Llbj;

    .line 442
    .line 443
    iget p0, p0, Llbj;->b:I

    .line 444
    .line 445
    const/16 v0, 0x1a0

    .line 446
    .line 447
    if-ne p0, v0, :cond_5

    .line 448
    .line 449
    const-wide/16 p0, 0x0

    .line 450
    .line 451
    invoke-static {p0, p1}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 452
    .line 453
    .line 454
    move-result-object p0

    .line 455
    invoke-static {p0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 456
    .line 457
    .line 458
    move-result-object p0

    .line 459
    goto :goto_0

    .line 460
    :cond_5
    new-instance p0, Llau;

    .line 461
    .line 462
    invoke-direct {p0, p1}, Llau;-><init>(Ljava/lang/Throwable;)V

    .line 463
    .line 464
    .line 465
    throw p0

    .line 466
    :pswitch_10
    move-object p0, p1

    .line 467
    move-object p1, p0

    .line 468
    check-cast p1, Ljava/io/IOException;

    .line 469
    .line 470
    sget-object p0, Llba;->a:Ljava/util/regex/Pattern;

    .line 471
    .line 472
    new-instance p0, Llau;

    .line 473
    .line 474
    invoke-direct {p0, p1}, Llau;-><init>(Ljava/lang/Throwable;)V

    .line 475
    .line 476
    .line 477
    invoke-static {p0}, Lxku;->ah(Ljava/lang/Throwable;)Lycb;

    .line 478
    .line 479
    .line 480
    move-result-object p0

    .line 481
    goto :goto_0

    .line 482
    :pswitch_11
    move-object p0, p1

    .line 483
    move-object p1, p0

    .line 484
    check-cast p1, Ljava/io/IOException;

    .line 485
    .line 486
    sget-object p0, Llba;->a:Ljava/util/regex/Pattern;

    .line 487
    .line 488
    new-instance p0, Llau;

    .line 489
    .line 490
    invoke-direct {p0, p1}, Llau;-><init>(Ljava/lang/Throwable;)V

    .line 491
    .line 492
    .line 493
    invoke-static {p0}, Lxku;->ah(Ljava/lang/Throwable;)Lycb;

    .line 494
    .line 495
    .line 496
    move-result-object p0

    .line 497
    goto :goto_0

    .line 498
    :pswitch_12
    move-object p0, p1

    .line 499
    move-object p1, p0

    .line 500
    check-cast p1, Ljava/lang/Void;

    .line 501
    .line 502
    sget-object p0, Lybx;->a:Lycb;

    .line 503
    .line 504
    goto :goto_0

    .line 505
    :pswitch_13
    move-object p0, p1

    .line 506
    move-object p1, p0

    .line 507
    check-cast p1, Ljava/lang/Void;

    .line 508
    .line 509
    invoke-static {v2}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 510
    .line 511
    .line 512
    move-result-object p0

    .line 513
    :goto_0
    return-object p0

    .line 514
    nop

    .line 515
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
