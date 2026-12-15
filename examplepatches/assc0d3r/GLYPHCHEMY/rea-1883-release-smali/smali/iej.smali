.class final Liej;
.super Lplm;
.source "PG"


# instance fields
.field final synthetic a:Liek;


# direct methods
.method public constructor <init>(Liek;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Liej;->a:Liek;

    .line 5
    .line 6
    invoke-direct {p0}, Lplm;-><init>()V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/String;Landroid/os/Bundle;)V
    .locals 8

    .line 1
    iget-object p0, p0, Liej;->a:Liek;

    .line 2
    .line 3
    invoke-virtual {p0}, Lojv;->af()Landroid/content/Context;

    .line 4
    .line 5
    .line 6
    move-result-object p2

    .line 7
    iget-object v0, p0, Lojv;->P:Landroid/view/inputmethod/EditorInfo;

    .line 8
    .line 9
    if-eqz v0, :cond_4

    .line 10
    .line 11
    invoke-static {p2, v0}, Lieo;->b(Landroid/content/Context;Landroid/view/inputmethod/EditorInfo;)Z

    .line 12
    .line 13
    .line 14
    move-result v1

    .line 15
    if-eqz v1, :cond_4

    .line 16
    .line 17
    invoke-static {}, Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;->f()Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;

    .line 18
    .line 19
    .line 20
    move-result-object v1

    .line 21
    if-eqz v1, :cond_4

    .line 22
    .line 23
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 24
    .line 25
    .line 26
    move-result-object p0

    .line 27
    iget-object v0, v0, Landroid/view/inputmethod/EditorInfo;->packageName:Ljava/lang/String;

    .line 28
    .line 29
    invoke-static {p0}, Lpjh;->H(Loki;)Lpfg;

    .line 30
    .line 31
    .line 32
    move-result-object p0

    .line 33
    invoke-virtual {p1}, Ljava/lang/String;->hashCode()I

    .line 34
    .line 35
    .line 36
    move-result v2

    .line 37
    const/4 v3, 0x3

    .line 38
    const/4 v4, 0x2

    .line 39
    const/4 v5, 0x1

    .line 40
    const/4 v6, 0x0

    .line 41
    sparse-switch v2, :sswitch_data_0

    .line 42
    .line 43
    .line 44
    goto/16 :goto_1

    .line 45
    .line 46
    :sswitch_0
    const-string p2, "GET_DICTATION_AUDIO"

    .line 47
    .line 48
    invoke-virtual {p1, p2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 49
    .line 50
    .line 51
    move-result v1

    .line 52
    if-eqz v1, :cond_3

    .line 53
    .line 54
    invoke-static {}, Lqht;->b()Lqhw;

    .line 55
    .line 56
    .line 57
    move-result-object p1

    .line 58
    sget-object v1, Liel;->b:Liel;

    .line 59
    .line 60
    new-array v2, v3, [Ljava/lang/Object;

    .line 61
    .line 62
    aput-object v0, v2, v6

    .line 63
    .line 64
    aput-object p2, v2, v5

    .line 65
    .line 66
    aput-object p0, v2, v4

    .line 67
    .line 68
    invoke-interface {p1, v1, v2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 69
    .line 70
    .line 71
    return-void

    .line 72
    :sswitch_1
    const-string p2, "GET_SCRIBE_DATA"

    .line 73
    .line 74
    invoke-virtual {p1, p2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 75
    .line 76
    .line 77
    move-result v0

    .line 78
    if-eqz v0, :cond_3

    .line 79
    .line 80
    new-instance p1, Landroid/os/Bundle;

    .line 81
    .line 82
    invoke-direct {p1}, Landroid/os/Bundle;-><init>()V

    .line 83
    .line 84
    .line 85
    sget-object v0, Liem;->a:Ljava/lang/Runnable;

    .line 86
    .line 87
    if-eqz v0, :cond_0

    .line 88
    .line 89
    invoke-interface {v0}, Ljava/lang/Runnable;->run()V

    .line 90
    .line 91
    .line 92
    :cond_0
    sget-object v0, Liem;->c:Laawz;

    .line 93
    .line 94
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 95
    .line 96
    .line 97
    move-result-object v1

    .line 98
    check-cast v1, Lzag;

    .line 99
    .line 100
    invoke-virtual {v0}, Laawz;->O()V

    .line 101
    .line 102
    .line 103
    iget-object v0, v0, Laawz;->b:Laaxe;

    .line 104
    .line 105
    check-cast v0, Lzag;

    .line 106
    .line 107
    sget-object v2, Lzag;->a:Lzag;

    .line 108
    .line 109
    sget-object v2, Laayr;->a:Laayr;

    .line 110
    .line 111
    iput-object v2, v0, Lzag;->b:Laaxu;

    .line 112
    .line 113
    iget-object v0, v1, Lzag;->b:Laaxu;

    .line 114
    .line 115
    invoke-interface {v0}, Laaxu;->size()I

    .line 116
    .line 117
    .line 118
    move-result v0

    .line 119
    if-eqz v0, :cond_4

    .line 120
    .line 121
    new-instance v0, Lrcp;

    .line 122
    .line 123
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 124
    .line 125
    .line 126
    invoke-virtual {v0, v1}, Lrcp;->b(Laayi;)[B

    .line 127
    .line 128
    .line 129
    move-result-object v0

    .line 130
    const-string v1, "scribe_data"

    .line 131
    .line 132
    invoke-virtual {p1, v1, v0}, Landroid/os/Bundle;->putByteArray(Ljava/lang/String;[B)V

    .line 133
    .line 134
    .line 135
    invoke-interface {p0, p2, p1}, Lpfg;->A(Ljava/lang/String;Landroid/os/Bundle;)V

    .line 136
    .line 137
    .line 138
    return-void

    .line 139
    :sswitch_2
    const-string p2, "GET_MOZC_COMMAND"

    .line 140
    .line 141
    invoke-virtual {p1, p2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 142
    .line 143
    .line 144
    move-result v0

    .line 145
    if-eqz v0, :cond_3

    .line 146
    .line 147
    new-instance p1, Landroid/os/Bundle;

    .line 148
    .line 149
    invoke-direct {p1}, Landroid/os/Bundle;-><init>()V

    .line 150
    .line 151
    .line 152
    sget-object v0, Lieh;->h:Laawz;

    .line 153
    .line 154
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 155
    .line 156
    .line 157
    move-result-object v0

    .line 158
    check-cast v0, Lmku;

    .line 159
    .line 160
    iget-object v1, v0, Lmku;->b:Laaxu;

    .line 161
    .line 162
    invoke-interface {v1}, Laaxu;->size()I

    .line 163
    .line 164
    .line 165
    move-result v1

    .line 166
    if-eqz v1, :cond_4

    .line 167
    .line 168
    new-instance v1, Lrcp;

    .line 169
    .line 170
    invoke-direct {v1}, Ljava/lang/Object;-><init>()V

    .line 171
    .line 172
    .line 173
    invoke-virtual {v1, v0}, Lrcp;->b(Laayi;)[B

    .line 174
    .line 175
    .line 176
    move-result-object v0

    .line 177
    const-string v1, "mozc_command"

    .line 178
    .line 179
    invoke-virtual {p1, v1, v0}, Landroid/os/Bundle;->putByteArray(Ljava/lang/String;[B)V

    .line 180
    .line 181
    .line 182
    invoke-interface {p0, p2, p1}, Lpfg;->A(Ljava/lang/String;Landroid/os/Bundle;)V

    .line 183
    .line 184
    .line 185
    return-void

    .line 186
    :sswitch_3
    const-string p2, "GET_INPUT_CONTEXT"

    .line 187
    .line 188
    invoke-virtual {p1, p2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 189
    .line 190
    .line 191
    move-result v0

    .line 192
    if-eqz v0, :cond_3

    .line 193
    .line 194
    iget-object p1, v1, Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;->k:Lgba;

    .line 195
    .line 196
    sget-object v0, Lzfc;->a:Lzfc;

    .line 197
    .line 198
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 199
    .line 200
    .line 201
    move-result-object v0

    .line 202
    invoke-virtual {v0}, Laawz;->O()V

    .line 203
    .line 204
    .line 205
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 206
    .line 207
    check-cast v1, Lzfc;

    .line 208
    .line 209
    iget v2, v1, Lzfc;->b:I

    .line 210
    .line 211
    or-int/2addr v2, v5

    .line 212
    iput v2, v1, Lzfc;->b:I

    .line 213
    .line 214
    iput-boolean v6, v1, Lzfc;->c:Z

    .line 215
    .line 216
    iget-object p1, p1, Lgba;->g:Lgct;

    .line 217
    .line 218
    iget-object v1, p1, Lgct;->d:Llhc;

    .line 219
    .line 220
    invoke-virtual {v1}, Llhc;->m()J

    .line 221
    .line 222
    .line 223
    move-result-wide v1

    .line 224
    invoke-virtual {v0}, Laawz;->O()V

    .line 225
    .line 226
    .line 227
    iget-object v3, v0, Laawz;->b:Laaxe;

    .line 228
    .line 229
    check-cast v3, Lzfc;

    .line 230
    .line 231
    iget v7, v3, Lzfc;->b:I

    .line 232
    .line 233
    or-int/2addr v7, v4

    .line 234
    iput v7, v3, Lzfc;->b:I

    .line 235
    .line 236
    iput-wide v1, v3, Lzfc;->d:J

    .line 237
    .line 238
    sget-object v1, Lzfx;->y:Lzfx;

    .line 239
    .line 240
    invoke-virtual {p1, v1}, Lgct;->e(Lzfx;)V

    .line 241
    .line 242
    .line 243
    iget-object v2, p1, Lgct;->a:Lcom/google/android/keyboard/client/delight5/Decoder;

    .line 244
    .line 245
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 246
    .line 247
    .line 248
    move-result-object v3

    .line 249
    check-cast v3, Lzfc;

    .line 250
    .line 251
    invoke-virtual {v2, v3}, Lcom/google/android/keyboard/client/delight5/Decoder;->getInputContext(Lzfc;)Lzfd;

    .line 252
    .line 253
    .line 254
    move-result-object v2

    .line 255
    invoke-virtual {p1, v1}, Lgct;->f(Lzfx;)V

    .line 256
    .line 257
    .line 258
    iget-object p1, p1, Lgct;->b:Lqhw;

    .line 259
    .line 260
    sget-object v1, Lgbi;->I:Lgbi;

    .line 261
    .line 262
    iget-object v0, v0, Laawz;->b:Laaxe;

    .line 263
    .line 264
    check-cast v0, Lzfc;

    .line 265
    .line 266
    iget-wide v3, v0, Lzfc;->d:J

    .line 267
    .line 268
    invoke-static {v3, v4}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 269
    .line 270
    .line 271
    move-result-object v0

    .line 272
    new-array v3, v5, [Ljava/lang/Object;

    .line 273
    .line 274
    aput-object v0, v3, v6

    .line 275
    .line 276
    invoke-interface {p1, v1, v3}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 277
    .line 278
    .line 279
    if-eqz v2, :cond_4

    .line 280
    .line 281
    iget p1, v2, Lzfd;->b:I

    .line 282
    .line 283
    and-int/2addr p1, v5

    .line 284
    if-eqz p1, :cond_4

    .line 285
    .line 286
    new-instance p1, Landroid/os/Bundle;

    .line 287
    .line 288
    invoke-direct {p1}, Landroid/os/Bundle;-><init>()V

    .line 289
    .line 290
    .line 291
    new-instance v0, Lrcp;

    .line 292
    .line 293
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 294
    .line 295
    .line 296
    iget-object v1, v2, Lzfd;->c:Lzfh;

    .line 297
    .line 298
    if-nez v1, :cond_1

    .line 299
    .line 300
    sget-object v1, Lzfh;->a:Lzfh;

    .line 301
    .line 302
    :cond_1
    invoke-virtual {v0, v1}, Lrcp;->b(Laayi;)[B

    .line 303
    .line 304
    .line 305
    move-result-object v0

    .line 306
    const-string v1, "input_context"

    .line 307
    .line 308
    invoke-virtual {p1, v1, v0}, Landroid/os/Bundle;->putByteArray(Ljava/lang/String;[B)V

    .line 309
    .line 310
    .line 311
    invoke-interface {p0, p2, p1}, Lpfg;->A(Ljava/lang/String;Landroid/os/Bundle;)V

    .line 312
    .line 313
    .line 314
    return-void

    .line 315
    :sswitch_4
    const-string v0, "GET_KEYBOARD_SETTINGS"

    .line 316
    .line 317
    invoke-virtual {p1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 318
    .line 319
    .line 320
    move-result v1

    .line 321
    if-eqz v1, :cond_3

    .line 322
    .line 323
    invoke-static {p2}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 324
    .line 325
    .line 326
    move-result-object p1

    .line 327
    sget-object p2, Lzak;->a:Lzak;

    .line 328
    .line 329
    invoke-virtual {p2}, Laaxe;->n()Laawz;

    .line 330
    .line 331
    .line 332
    move-result-object p2

    .line 333
    const-string v1, "pref_key_latin_auto_correction_levels"

    .line 334
    .line 335
    invoke-virtual {p1, v1, v6}, Lqzm;->C(Ljava/lang/String;I)I

    .line 336
    .line 337
    .line 338
    move-result v1

    .line 339
    invoke-virtual {p2}, Laawz;->O()V

    .line 340
    .line 341
    .line 342
    iget-object v2, p2, Laawz;->b:Laaxe;

    .line 343
    .line 344
    check-cast v2, Lzak;

    .line 345
    .line 346
    iget v3, v2, Lzak;->b:I

    .line 347
    .line 348
    or-int/2addr v3, v5

    .line 349
    iput v3, v2, Lzak;->b:I

    .line 350
    .line 351
    iput v1, v2, Lzak;->c:I

    .line 352
    .line 353
    invoke-static {}, Lkii;->g()Z

    .line 354
    .line 355
    .line 356
    move-result v1

    .line 357
    invoke-virtual {p2}, Laawz;->O()V

    .line 358
    .line 359
    .line 360
    iget-object v2, p2, Laawz;->b:Laaxe;

    .line 361
    .line 362
    check-cast v2, Lzak;

    .line 363
    .line 364
    iget v3, v2, Lzak;->b:I

    .line 365
    .line 366
    or-int/2addr v3, v4

    .line 367
    iput v3, v2, Lzak;->b:I

    .line 368
    .line 369
    iput-boolean v1, v2, Lzak;->d:Z

    .line 370
    .line 371
    sget-object v1, Liyp;->a:Lqpc;

    .line 372
    .line 373
    invoke-static {v1}, Lqpg;->f(Lqpc;)Z

    .line 374
    .line 375
    .line 376
    move-result v1

    .line 377
    invoke-virtual {p2}, Laawz;->O()V

    .line 378
    .line 379
    .line 380
    iget-object v2, p2, Laawz;->b:Laaxe;

    .line 381
    .line 382
    check-cast v2, Lzak;

    .line 383
    .line 384
    iget v3, v2, Lzak;->b:I

    .line 385
    .line 386
    or-int/lit8 v3, v3, 0x4

    .line 387
    .line 388
    iput v3, v2, Lzak;->b:I

    .line 389
    .line 390
    iput-boolean v1, v2, Lzak;->e:Z

    .line 391
    .line 392
    const v1, 0x7f140a1e

    .line 393
    .line 394
    .line 395
    invoke-virtual {p1, v1, v6}, Lcgm;->x(IZ)Z

    .line 396
    .line 397
    .line 398
    move-result v1

    .line 399
    invoke-virtual {p2}, Laawz;->O()V

    .line 400
    .line 401
    .line 402
    iget-object v2, p2, Laawz;->b:Laaxe;

    .line 403
    .line 404
    check-cast v2, Lzak;

    .line 405
    .line 406
    iget v3, v2, Lzak;->b:I

    .line 407
    .line 408
    or-int/lit8 v3, v3, 0x8

    .line 409
    .line 410
    iput v3, v2, Lzak;->b:I

    .line 411
    .line 412
    iput-boolean v1, v2, Lzak;->f:Z

    .line 413
    .line 414
    const v1, 0x7f1409a2

    .line 415
    .line 416
    .line 417
    invoke-virtual {p1, v1, v6}, Lcgm;->x(IZ)Z

    .line 418
    .line 419
    .line 420
    move-result p1

    .line 421
    invoke-virtual {p2}, Laawz;->O()V

    .line 422
    .line 423
    .line 424
    iget-object v1, p2, Laawz;->b:Laaxe;

    .line 425
    .line 426
    check-cast v1, Lzak;

    .line 427
    .line 428
    iget v2, v1, Lzak;->b:I

    .line 429
    .line 430
    or-int/lit8 v2, v2, 0x10

    .line 431
    .line 432
    iput v2, v1, Lzak;->b:I

    .line 433
    .line 434
    iput-boolean p1, v1, Lzak;->g:Z

    .line 435
    .line 436
    invoke-virtual {p2}, Laawz;->J()Laaxe;

    .line 437
    .line 438
    .line 439
    move-result-object p1

    .line 440
    check-cast p1, Lzak;

    .line 441
    .line 442
    new-instance p2, Landroid/os/Bundle;

    .line 443
    .line 444
    invoke-direct {p2}, Landroid/os/Bundle;-><init>()V

    .line 445
    .line 446
    .line 447
    invoke-virtual {p1}, Laavp;->j()[B

    .line 448
    .line 449
    .line 450
    move-result-object p1

    .line 451
    const-string v1, "keyboard_setting"

    .line 452
    .line 453
    invoke-virtual {p2, v1, p1}, Landroid/os/Bundle;->putByteArray(Ljava/lang/String;[B)V

    .line 454
    .line 455
    .line 456
    invoke-interface {p0, v0, p2}, Lpfg;->A(Ljava/lang/String;Landroid/os/Bundle;)V

    .line 457
    .line 458
    .line 459
    goto :goto_2

    .line 460
    :sswitch_5
    const-string p2, "GET_INPUT_ACTION"

    .line 461
    .line 462
    invoke-virtual {p1, p2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 463
    .line 464
    .line 465
    move-result v1

    .line 466
    if-eqz v1, :cond_3

    .line 467
    .line 468
    invoke-static {}, Lqht;->b()Lqhw;

    .line 469
    .line 470
    .line 471
    move-result-object p1

    .line 472
    sget-object v1, Liel;->a:Liel;

    .line 473
    .line 474
    new-array v2, v3, [Ljava/lang/Object;

    .line 475
    .line 476
    aput-object v0, v2, v6

    .line 477
    .line 478
    aput-object p2, v2, v5

    .line 479
    .line 480
    aput-object p0, v2, v4

    .line 481
    .line 482
    invoke-interface {p1, v1, v2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 483
    .line 484
    .line 485
    goto :goto_2

    .line 486
    :sswitch_6
    const-string p2, "GET_KEYBOARD_LAYOUT"

    .line 487
    .line 488
    invoke-virtual {p1, p2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 489
    .line 490
    .line 491
    move-result v0

    .line 492
    if-eqz v0, :cond_3

    .line 493
    .line 494
    new-instance p1, Landroid/os/Bundle;

    .line 495
    .line 496
    invoke-direct {p1}, Landroid/os/Bundle;-><init>()V

    .line 497
    .line 498
    .line 499
    sget-object v0, Ljava/util/Locale;->JAPAN:Ljava/util/Locale;

    .line 500
    .line 501
    invoke-static {v0}, Lskw;->e(Ljava/util/Locale;)Lskw;

    .line 502
    .line 503
    .line 504
    move-result-object v0

    .line 505
    invoke-static {}, Lphf;->d()Lskw;

    .line 506
    .line 507
    .line 508
    move-result-object v2

    .line 509
    invoke-virtual {v0, v2}, Lskw;->equals(Ljava/lang/Object;)Z

    .line 510
    .line 511
    .line 512
    move-result v0

    .line 513
    const-string v2, "keyboard_layout"

    .line 514
    .line 515
    if-eqz v0, :cond_2

    .line 516
    .line 517
    sget-object v0, Lieh;->b:Lzdi;

    .line 518
    .line 519
    invoke-virtual {v0}, Laavp;->j()[B

    .line 520
    .line 521
    .line 522
    move-result-object v0

    .line 523
    invoke-virtual {p1, v2, v0}, Landroid/os/Bundle;->putByteArray(Ljava/lang/String;[B)V

    .line 524
    .line 525
    .line 526
    goto :goto_0

    .line 527
    :cond_2
    iget-object v0, v1, Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;->k:Lgba;

    .line 528
    .line 529
    iget-object v0, v0, Lgba;->g:Lgct;

    .line 530
    .line 531
    iget-object v0, v0, Lgct;->a:Lcom/google/android/keyboard/client/delight5/Decoder;

    .line 532
    .line 533
    invoke-virtual {v0}, Lcom/google/android/keyboard/client/delight5/Decoder;->getKeyboardLayout()[B

    .line 534
    .line 535
    .line 536
    move-result-object v0

    .line 537
    invoke-virtual {p1, v2, v0}, Landroid/os/Bundle;->putByteArray(Ljava/lang/String;[B)V

    .line 538
    .line 539
    .line 540
    :goto_0
    invoke-interface {p0, p2, p1}, Lpfg;->A(Ljava/lang/String;Landroid/os/Bundle;)V

    .line 541
    .line 542
    .line 543
    goto :goto_2

    .line 544
    :cond_3
    :goto_1
    sget-object p0, Lieo;->a:Lxhg;

    .line 545
    .line 546
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 547
    .line 548
    .line 549
    move-result-object p0

    .line 550
    check-cast p0, Lxhd;

    .line 551
    .line 552
    const/16 p2, 0x69

    .line 553
    .line 554
    const-string v0, "TouchDataCollector.java"

    .line 555
    .line 556
    const-string v1, "com/google/android/apps/inputmethod/libs/keyhound/TouchDataCollector"

    .line 557
    .line 558
    const-string v2, "processCommand"

    .line 559
    .line 560
    invoke-interface {p0, v1, v2, p2, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 561
    .line 562
    .line 563
    move-result-object p0

    .line 564
    check-cast p0, Lxhd;

    .line 565
    .line 566
    const-string p2, "Unknown action %s"

    .line 567
    .line 568
    invoke-interface {p0, p2, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 569
    .line 570
    .line 571
    :cond_4
    :goto_2
    return-void

    .line 572
    nop

    .line 573
    :sswitch_data_0
    .sparse-switch
        -0x7c531c87 -> :sswitch_6
        -0x4dea452c -> :sswitch_5
        -0x1184374e -> :sswitch_4
        0xe988cb1 -> :sswitch_3
        0x49bb89a0 -> :sswitch_2
        0x5b808436 -> :sswitch_1
        0x7bb6014d -> :sswitch_0
    .end sparse-switch
.end method
