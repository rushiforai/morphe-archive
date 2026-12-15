.class public final synthetic Lhyt;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lwqz;


# instance fields
.field private final synthetic $cid:I


# direct methods
.method public synthetic constructor <init>(I)V
    .locals 0

    .line 1
    iput p1, p0, Lhyt;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final apply(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 14

    .line 1
    iget p0, p0, Lhyt;->$cid:I

    .line 2
    .line 3
    const-string v0, "getZeroStateSuggestion"

    .line 4
    .line 5
    const-string v1, "InstructionSuggesterImpl.java"

    .line 6
    .line 7
    const/4 v2, 0x0

    .line 8
    const/4 v3, 0x0

    .line 9
    const/4 v4, 0x4

    .line 10
    const/4 v5, 0x1

    .line 11
    const-string v6, "com/google/android/apps/inputmethod/libs/jarvis/suggestions/impl/InstructionSuggesterImpl"

    .line 12
    .line 13
    packed-switch p0, :pswitch_data_0

    .line 14
    .line 15
    .line 16
    move-object p0, p1

    .line 17
    move-object p1, p0

    .line 18
    check-cast p1, Lmli;

    .line 19
    .line 20
    iget-object v2, p1, Lmli;->k:Lmlg;

    .line 21
    .line 22
    if-nez v2, :cond_5

    .line 23
    .line 24
    sget-object v2, Lmlg;->a:Lmlg;

    .line 25
    .line 26
    return-object v2

    .line 27
    :pswitch_0
    check-cast p1, Ljava/lang/String;

    .line 28
    .line 29
    sget-object p0, Likl;->d:Lwze;

    .line 30
    .line 31
    invoke-virtual {p0, p1, p1}, Lwze;->getOrDefault(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 32
    .line 33
    .line 34
    move-result-object p0

    .line 35
    move-object v2, p0

    .line 36
    check-cast v2, Ljava/lang/String;

    .line 37
    .line 38
    return-object v2

    .line 39
    :pswitch_1
    check-cast p1, Labza;

    .line 40
    .line 41
    invoke-static {p1}, Lyxc;->a(Labza;)Lyxb;

    .line 42
    .line 43
    .line 44
    move-result-object v2

    .line 45
    return-object v2

    .line 46
    :pswitch_2
    check-cast p1, Lyxl;

    .line 47
    .line 48
    iget-object p0, p1, Lyxl;->b:Laaxu;

    .line 49
    .line 50
    invoke-static {p0}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 51
    .line 52
    .line 53
    move-result-object p0

    .line 54
    new-instance p1, Liab;

    .line 55
    .line 56
    const/16 v0, 0xc

    .line 57
    .line 58
    invoke-direct {p1, v0}, Liab;-><init>(I)V

    .line 59
    .line 60
    .line 61
    invoke-static {p1}, Lj$/util/stream/Collectors;->groupingBy(Ljava/util/function/Function;)Lj$/util/stream/Collector;

    .line 62
    .line 63
    .line 64
    move-result-object p1

    .line 65
    invoke-interface {p0, p1}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 66
    .line 67
    .line 68
    move-result-object p0

    .line 69
    check-cast p0, Ljava/util/Map;

    .line 70
    .line 71
    new-instance p1, Lwza;

    .line 72
    .line 73
    invoke-direct {p1, v4}, Lwza;-><init>(I)V

    .line 74
    .line 75
    .line 76
    invoke-interface {p0}, Ljava/util/Map;->keySet()Ljava/util/Set;

    .line 77
    .line 78
    .line 79
    move-result-object v0

    .line 80
    invoke-interface {v0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 81
    .line 82
    .line 83
    move-result-object v0

    .line 84
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 85
    .line 86
    .line 87
    move-result v1

    .line 88
    if-eqz v1, :cond_0

    .line 89
    .line 90
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 91
    .line 92
    .line 93
    move-result-object v1

    .line 94
    check-cast v1, Ljava/lang/Integer;

    .line 95
    .line 96
    invoke-interface {p0, v1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 97
    .line 98
    .line 99
    move-result-object v2

    .line 100
    check-cast v2, Ljava/util/Collection;

    .line 101
    .line 102
    invoke-static {v2}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 103
    .line 104
    .line 105
    move-result-object v2

    .line 106
    invoke-virtual {p1, v1, v2}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 107
    .line 108
    .line 109
    goto :goto_0

    .line 110
    :cond_0
    new-instance v2, Lijg;

    .line 111
    .line 112
    invoke-virtual {p1, v5}, Lwza;->f(Z)Lwze;

    .line 113
    .line 114
    .line 115
    move-result-object p0

    .line 116
    invoke-direct {v2, p0}, Lijg;-><init>(Lwze;)V

    .line 117
    .line 118
    .line 119
    return-object v2

    .line 120
    :pswitch_3
    check-cast p1, Ligq;

    .line 121
    .line 122
    iget-object v2, p1, Ligq;->a:Lpho;

    .line 123
    .line 124
    return-object v2

    .line 125
    :pswitch_4
    check-cast p1, Ligq;

    .line 126
    .line 127
    iget-object v2, p1, Ligq;->a:Lpho;

    .line 128
    .line 129
    return-object v2

    .line 130
    :pswitch_5
    check-cast p1, Lpho;

    .line 131
    .line 132
    invoke-static {p1}, Lpix;->a(Lpho;)Lpix;

    .line 133
    .line 134
    .line 135
    move-result-object v2

    .line 136
    return-object v2

    .line 137
    :pswitch_6
    new-instance v2, Lico;

    .line 138
    .line 139
    check-cast p1, Lscn;

    .line 140
    .line 141
    invoke-direct {v2, p1}, Lico;-><init>(Lscn;)V

    .line 142
    .line 143
    .line 144
    return-object v2

    .line 145
    :pswitch_7
    new-instance v2, Licq;

    .line 146
    .line 147
    check-cast p1, Lscn;

    .line 148
    .line 149
    invoke-direct {v2, p1}, Licq;-><init>(Lscn;)V

    .line 150
    .line 151
    .line 152
    return-object v2

    .line 153
    :pswitch_8
    check-cast p1, Lovc;

    .line 154
    .line 155
    iget-object p0, p1, Lovc;->a:Lwyx;

    .line 156
    .line 157
    iget-object p1, p1, Lovc;->b:Lovw;

    .line 158
    .line 159
    new-instance v2, Lovc;

    .line 160
    .line 161
    invoke-direct {v2, p0, p1, v5}, Lovc;-><init>(Lwyx;Lovw;Z)V

    .line 162
    .line 163
    .line 164
    return-object v2

    .line 165
    :pswitch_9
    check-cast p1, Ljava/lang/Exception;

    .line 166
    .line 167
    sget-object p0, Lick;->a:Lxhg;

    .line 168
    .line 169
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 170
    .line 171
    .line 172
    move-result-object p0

    .line 173
    check-cast p0, Lxhd;

    .line 174
    .line 175
    invoke-interface {p0, p1}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 176
    .line 177
    .line 178
    move-result-object p0

    .line 179
    check-cast p0, Lxhd;

    .line 180
    .line 181
    const/16 p1, 0x18d

    .line 182
    .line 183
    const-string v0, "SmartReplySuggestionFetcher.java"

    .line 184
    .line 185
    const-string v1, "com/google/android/apps/inputmethod/libs/jarvis/suggestions/impl/SmartReplySuggestionFetcher"

    .line 186
    .line 187
    const-string v2, "getSmartReplyZeroStateSuggestion"

    .line 188
    .line 189
    invoke-interface {p0, v1, v2, p1, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 190
    .line 191
    .line 192
    move-result-object p0

    .line 193
    check-cast p0, Lxhd;

    .line 194
    .line 195
    const-string p1, "Failed to generate smart reply"

    .line 196
    .line 197
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 198
    .line 199
    .line 200
    sget-object p0, Lovw;->f:Lovw;

    .line 201
    .line 202
    invoke-static {p0}, Lovc;->a(Lovw;)Lovc;

    .line 203
    .line 204
    .line 205
    move-result-object v2

    .line 206
    return-object v2

    .line 207
    :pswitch_a
    sget-object p0, Lick;->a:Lxhg;

    .line 208
    .line 209
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 210
    .line 211
    .line 212
    move-result-object v0

    .line 213
    const/16 v5, 0x133

    .line 214
    .line 215
    const-string v6, "SmartReplySuggestionFetcher.java"

    .line 216
    .line 217
    const-string v2, "Failed to download prompt template"

    .line 218
    .line 219
    const-string v3, "com/google/android/apps/inputmethod/libs/jarvis/suggestions/impl/SmartReplySuggestionFetcher"

    .line 220
    .line 221
    const-string v4, "getSmartReplyZeroStateSuggestion"

    .line 222
    .line 223
    move-object v1, p1

    .line 224
    invoke-static/range {v0 .. v6}, Ldkc;->h(Lxhu;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;)V

    .line 225
    .line 226
    .line 227
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    .line 228
    .line 229
    .line 230
    move-result-object v2

    .line 231
    return-object v2

    .line 232
    :pswitch_b
    move-object p0, p1

    .line 233
    move-object p1, p0

    .line 234
    check-cast p1, Ljava/lang/Exception;

    .line 235
    .line 236
    sget-object p0, Lich;->a:Lxhg;

    .line 237
    .line 238
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 239
    .line 240
    .line 241
    move-result-object p0

    .line 242
    check-cast p0, Lxhd;

    .line 243
    .line 244
    invoke-interface {p0, p1}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 245
    .line 246
    .line 247
    move-result-object p0

    .line 248
    check-cast p0, Lxhd;

    .line 249
    .line 250
    const/16 p1, 0xf5

    .line 251
    .line 252
    invoke-interface {p0, v6, v0, p1, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 253
    .line 254
    .line 255
    move-result-object p0

    .line 256
    check-cast p0, Lxhd;

    .line 257
    .line 258
    const-string p1, "Failed to fetch zero state suggestion"

    .line 259
    .line 260
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 261
    .line 262
    .line 263
    sget-object p0, Lovw;->f:Lovw;

    .line 264
    .line 265
    invoke-static {p0}, Lovc;->a(Lovw;)Lovc;

    .line 266
    .line 267
    .line 268
    move-result-object p0

    .line 269
    invoke-static {p0}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 270
    .line 271
    .line 272
    move-result-object v2

    .line 273
    return-object v2

    .line 274
    :pswitch_c
    move-object p0, p1

    .line 275
    move-object p1, p0

    .line 276
    check-cast p1, Ljava/util/concurrent/TimeoutException;

    .line 277
    .line 278
    sget-object p0, Lich;->a:Lxhg;

    .line 279
    .line 280
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 281
    .line 282
    .line 283
    move-result-object p0

    .line 284
    check-cast p0, Lxhd;

    .line 285
    .line 286
    invoke-interface {p0, p1}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 287
    .line 288
    .line 289
    move-result-object p0

    .line 290
    check-cast p0, Lxhd;

    .line 291
    .line 292
    const/16 p1, 0xee

    .line 293
    .line 294
    invoke-interface {p0, v6, v0, p1, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 295
    .line 296
    .line 297
    move-result-object p0

    .line 298
    check-cast p0, Lxhd;

    .line 299
    .line 300
    const-string p1, "Zero state suggestion timed out"

    .line 301
    .line 302
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 303
    .line 304
    .line 305
    sget-object p0, Lovw;->e:Lovw;

    .line 306
    .line 307
    invoke-static {p0}, Lovc;->a(Lovw;)Lovc;

    .line 308
    .line 309
    .line 310
    move-result-object p0

    .line 311
    invoke-static {p0}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 312
    .line 313
    .line 314
    move-result-object v2

    .line 315
    return-object v2

    .line 316
    :pswitch_d
    move-object p0, p1

    .line 317
    move-object p1, p0

    .line 318
    check-cast p1, Lwyx;

    .line 319
    .line 320
    sget-object p0, Lich;->a:Lxhg;

    .line 321
    .line 322
    invoke-virtual {p1}, Lwyx;->isEmpty()Z

    .line 323
    .line 324
    .line 325
    move-result p0

    .line 326
    const-string v0, "getExternalDraftSuggestion"

    .line 327
    .line 328
    if-eqz p0, :cond_1

    .line 329
    .line 330
    sget-object p0, Lich;->a:Lxhg;

    .line 331
    .line 332
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 333
    .line 334
    .line 335
    move-result-object p0

    .line 336
    check-cast p0, Lxhd;

    .line 337
    .line 338
    const/16 p1, 0x11e

    .line 339
    .line 340
    invoke-interface {p0, v6, v0, p1, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 341
    .line 342
    .line 343
    move-result-object p0

    .line 344
    check-cast p0, Lxhd;

    .line 345
    .line 346
    const-string p1, "Suggested instructions for external draft are empty"

    .line 347
    .line 348
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 349
    .line 350
    .line 351
    sget-object v2, Lxed;->a:Lwyx;

    .line 352
    .line 353
    return-object v2

    .line 354
    :cond_1
    invoke-virtual {p1, v3}, Lwyx;->get(I)Ljava/lang/Object;

    .line 355
    .line 356
    .line 357
    move-result-object p0

    .line 358
    check-cast p0, Lovv;

    .line 359
    .line 360
    sget-object p1, Lich;->b:Ljava/util/regex/Pattern;

    .line 361
    .line 362
    iget-object p0, p0, Lovv;->b:Ljava/lang/String;

    .line 363
    .line 364
    invoke-virtual {p1, p0}, Ljava/util/regex/Pattern;->matcher(Ljava/lang/CharSequence;)Ljava/util/regex/Matcher;

    .line 365
    .line 366
    .line 367
    move-result-object p0

    .line 368
    new-instance p1, Lwys;

    .line 369
    .line 370
    invoke-direct {p1, v4}, Lwym;-><init>(I)V

    .line 371
    .line 372
    .line 373
    const/high16 v2, 0x3f800000    # 1.0f

    .line 374
    .line 375
    move v10, v2

    .line 376
    :goto_1
    invoke-virtual {p0}, Ljava/util/regex/Matcher;->find()Z

    .line 377
    .line 378
    .line 379
    move-result v2

    .line 380
    if-eqz v2, :cond_3

    .line 381
    .line 382
    invoke-virtual {p0, v5}, Ljava/util/regex/Matcher;->group(I)Ljava/lang/String;

    .line 383
    .line 384
    .line 385
    move-result-object v8

    .line 386
    if-eqz v8, :cond_2

    .line 387
    .line 388
    const-string v2, "SUGGESTED_INSTRUCTION"

    .line 389
    .line 390
    invoke-virtual {v8, v2}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    .line 391
    .line 392
    .line 393
    move-result v2

    .line 394
    if-nez v2, :cond_2

    .line 395
    .line 396
    sget-object v2, Lich;->a:Lxhg;

    .line 397
    .line 398
    invoke-virtual {v2}, Lxgw;->b()Lxhu;

    .line 399
    .line 400
    .line 401
    move-result-object v2

    .line 402
    check-cast v2, Lxhd;

    .line 403
    .line 404
    const/16 v4, 0x130

    .line 405
    .line 406
    invoke-interface {v2, v6, v0, v4, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 407
    .line 408
    .line 409
    move-result-object v2

    .line 410
    check-cast v2, Lxhd;

    .line 411
    .line 412
    const-string v4, "Suggested instruction for external draft: %s"

    .line 413
    .line 414
    invoke-interface {v2, v4, v8}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 415
    .line 416
    .line 417
    new-instance v7, Lovd;

    .line 418
    .line 419
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    .line 420
    .line 421
    .line 422
    move-result-object v9

    .line 423
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    .line 424
    .line 425
    .line 426
    move-result-object v12

    .line 427
    const/4 v13, 0x0

    .line 428
    const/4 v11, 0x6

    .line 429
    invoke-direct/range {v7 .. v13}, Lovd;-><init>(Ljava/lang/String;Lj$/util/Optional;FILj$/util/Optional;Z)V

    .line 430
    .line 431
    .line 432
    invoke-virtual {p1, v7}, Lwys;->h(Ljava/lang/Object;)V

    .line 433
    .line 434
    .line 435
    const/high16 v2, 0x40000000    # 2.0f

    .line 436
    .line 437
    div-float/2addr v10, v2

    .line 438
    :cond_2
    goto :goto_1

    .line 439
    :cond_3
    invoke-virtual {p1}, Lwys;->g()Lwyx;

    .line 440
    .line 441
    .line 442
    move-result-object p0

    .line 443
    new-instance p1, Lovc;

    .line 444
    .line 445
    sget-object v0, Lovw;->a:Lovw;

    .line 446
    .line 447
    invoke-direct {p1, p0, v0, v3}, Lovc;-><init>(Lwyx;Lovw;Z)V

    .line 448
    .line 449
    .line 450
    invoke-static {p1}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 451
    .line 452
    .line 453
    move-result-object v2

    .line 454
    goto :goto_3

    .line 455
    :pswitch_e
    move-object p0, p1

    .line 456
    move-object p1, p0

    .line 457
    check-cast p1, Louo;

    .line 458
    .line 459
    goto :goto_3

    .line 460
    :pswitch_f
    move-object p0, p1

    .line 461
    move-object p1, p0

    .line 462
    check-cast p1, Loul;

    .line 463
    .line 464
    goto :goto_3

    .line 465
    :pswitch_10
    move-object p0, p1

    .line 466
    move-object p1, p0

    .line 467
    check-cast p1, Loul;

    .line 468
    .line 469
    goto :goto_3

    .line 470
    :pswitch_11
    move-object p0, p1

    .line 471
    new-instance v2, Lhyk;

    .line 472
    .line 473
    move-object p1, p0

    .line 474
    check-cast p1, Landroid/view/View;

    .line 475
    .line 476
    invoke-direct {v2, p1}, Lhyk;-><init>(Landroid/view/View;)V

    .line 477
    .line 478
    .line 479
    goto :goto_3

    .line 480
    :pswitch_12
    move-object p0, p1

    .line 481
    move-object p1, p0

    .line 482
    check-cast p1, Lwyx;

    .line 483
    .line 484
    sget-object p0, Lhpn;->a:Lxhg;

    .line 485
    .line 486
    new-instance p0, Lwys;

    .line 487
    .line 488
    invoke-direct {p0, v4}, Lwym;-><init>(I)V

    .line 489
    .line 490
    .line 491
    :goto_2
    invoke-virtual {p1}, Lwyx;->size()I

    .line 492
    .line 493
    .line 494
    move-result v0

    .line 495
    if-ge v3, v0, :cond_4

    .line 496
    .line 497
    invoke-static {}, Lovv;->a()Lovt;

    .line 498
    .line 499
    .line 500
    move-result-object v0

    .line 501
    const-string v1, ""

    .line 502
    .line 503
    invoke-virtual {v0, v1}, Lovt;->i(Ljava/lang/String;)V

    .line 504
    .line 505
    .line 506
    invoke-virtual {p1, v3}, Lwyx;->get(I)Ljava/lang/Object;

    .line 507
    .line 508
    .line 509
    move-result-object v1

    .line 510
    check-cast v1, Lozf;

    .line 511
    .line 512
    invoke-static {v1}, Lj$/util/Optional;->of(Ljava/lang/Object;)Lj$/util/Optional;

    .line 513
    .line 514
    .line 515
    move-result-object v1

    .line 516
    iput-object v1, v0, Lovt;->a:Lj$/util/Optional;

    .line 517
    .line 518
    invoke-virtual {v0, v3}, Lovt;->d(I)V

    .line 519
    .line 520
    .line 521
    const-wide/high16 v1, -0x4010000000000000L    # -1.0

    .line 522
    .line 523
    invoke-virtual {v0, v1, v2}, Lovt;->g(D)V

    .line 524
    .line 525
    .line 526
    sget-object v1, Lovu;->l:Lovu;

    .line 527
    .line 528
    invoke-static {v1}, Lj$/util/Optional;->of(Ljava/lang/Object;)Lj$/util/Optional;

    .line 529
    .line 530
    .line 531
    move-result-object v1

    .line 532
    invoke-virtual {v0, v1}, Lovt;->k(Lj$/util/Optional;)V

    .line 533
    .line 534
    .line 535
    const-string v1, "image_generation_session"

    .line 536
    .line 537
    invoke-virtual {v0, v1}, Lovt;->h(Ljava/lang/String;)V

    .line 538
    .line 539
    .line 540
    sget-object v1, Lovr;->b:Lovr;

    .line 541
    .line 542
    invoke-virtual {v0, v1}, Lovt;->b(Lovr;)V

    .line 543
    .line 544
    .line 545
    invoke-virtual {v0}, Lovt;->a()Lovv;

    .line 546
    .line 547
    .line 548
    move-result-object v0

    .line 549
    invoke-virtual {p0, v0}, Lwys;->h(Ljava/lang/Object;)V

    .line 550
    .line 551
    .line 552
    add-int/lit8 v3, v3, 0x1

    .line 553
    .line 554
    goto :goto_2

    .line 555
    :cond_4
    invoke-virtual {p0}, Lwys;->g()Lwyx;

    .line 556
    .line 557
    .line 558
    move-result-object v2

    .line 559
    goto :goto_3

    .line 560
    :pswitch_13
    move-object p0, p1

    .line 561
    move-object p1, p0

    .line 562
    check-cast p1, Landroid/view/View;

    .line 563
    .line 564
    new-instance v2, Lhyq;

    .line 565
    .line 566
    invoke-direct {v2, p1}, Lku;-><init>(Landroid/view/View;)V

    .line 567
    .line 568
    .line 569
    :cond_5
    :goto_3
    return-object v2

    .line 570
    nop

    .line 571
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
