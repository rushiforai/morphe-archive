.class public final synthetic Lgab;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lyah;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Lgab;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lgab;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)Lycb;
    .locals 10

    .line 1
    iget v0, p0, Lgab;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x3

    .line 4
    const-string v2, "HandwritingOnlineSuperpacks.java"

    .line 5
    .line 6
    const-string v3, "langid"

    .line 7
    .line 8
    const/4 v4, 0x0

    .line 9
    const/16 v5, 0xa

    .line 10
    .line 11
    const-string v6, "syncInternal"

    .line 12
    .line 13
    const-string v7, "com/google/android/apps/inputmethod/libs/handwriting/superpacks/HandwritingOnlineSuperpacks"

    .line 14
    .line 15
    const-string v8, "delight_apps"

    .line 16
    .line 17
    const/4 v9, 0x0

    .line 18
    packed-switch v0, :pswitch_data_0

    .line 19
    .line 20
    .line 21
    check-cast p1, Louo;

    .line 22
    .line 23
    sget-object v0, Louo;->a:Louo;

    .line 24
    .line 25
    invoke-virtual {p1, v0}, Laaxe;->equals(Ljava/lang/Object;)Z

    .line 26
    .line 27
    .line 28
    move-result v0

    .line 29
    if-eqz v0, :cond_4

    .line 30
    .line 31
    invoke-static {p1}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 32
    .line 33
    .line 34
    move-result-object p0

    .line 35
    return-object p0

    .line 36
    :pswitch_0
    sget-object v0, Liax;->a:Lxhg;

    .line 37
    .line 38
    iget-object p0, p0, Lgab;->a:Ljava/lang/Object;

    .line 39
    .line 40
    invoke-interface {p0, p1}, Lacxs;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 41
    .line 42
    .line 43
    move-result-object p0

    .line 44
    return-object p0

    .line 45
    :pswitch_1
    check-cast p1, Ljava/lang/Integer;

    .line 46
    .line 47
    iget-object p0, p0, Lgab;->a:Ljava/lang/Object;

    .line 48
    .line 49
    check-cast p0, Lhmj;

    .line 50
    .line 51
    iget-object p1, p0, Lhmj;->e:Lfza;

    .line 52
    .line 53
    invoke-interface {p1}, Lfza;->a()Lfyq;

    .line 54
    .line 55
    .line 56
    move-result-object v0

    .line 57
    invoke-virtual {p0, v0}, Lhmj;->c(Lfyq;)Luhx;

    .line 58
    .line 59
    .line 60
    move-result-object v0

    .line 61
    sget-object v1, Lukc;->a:Lukc;

    .line 62
    .line 63
    iget-object p0, p0, Lhmj;->f:Ljava/lang/String;

    .line 64
    .line 65
    invoke-interface {p1, p0, v0, v1}, Lfza;->l(Ljava/lang/String;Luhx;Lukc;)Lycb;

    .line 66
    .line 67
    .line 68
    move-result-object p0

    .line 69
    return-object p0

    .line 70
    :pswitch_2
    check-cast p1, Luhz;

    .line 71
    .line 72
    iget-object p0, p0, Lgab;->a:Ljava/lang/Object;

    .line 73
    .line 74
    check-cast p0, Lhmj;

    .line 75
    .line 76
    iget-object p1, p0, Lhmj;->f:Ljava/lang/String;

    .line 77
    .line 78
    iget-object p0, p0, Lhmj;->e:Lfza;

    .line 79
    .line 80
    invoke-interface {p0, p1}, Lfza;->g(Ljava/lang/String;)Lycb;

    .line 81
    .line 82
    .line 83
    move-result-object p0

    .line 84
    return-object p0

    .line 85
    :pswitch_3
    check-cast p1, Luiu;

    .line 86
    .line 87
    sget-object v0, Lhit;->a:Lxhg;

    .line 88
    .line 89
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 90
    .line 91
    .line 92
    move-result-object v1

    .line 93
    check-cast v1, Lxhd;

    .line 94
    .line 95
    const/16 v3, 0xbb

    .line 96
    .line 97
    invoke-interface {v1, v7, v6, v3, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 98
    .line 99
    .line 100
    move-result-object v1

    .line 101
    check-cast v1, Lxhd;

    .line 102
    .line 103
    const-string v3, "syncInternal(): syncing packs"

    .line 104
    .line 105
    invoke-interface {v1, v3}, Lxhd;->t(Ljava/lang/String;)V

    .line 106
    .line 107
    .line 108
    if-nez p1, :cond_0

    .line 109
    .line 110
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 111
    .line 112
    .line 113
    move-result-object p0

    .line 114
    check-cast p0, Lxhd;

    .line 115
    .line 116
    const/16 p1, 0xbd

    .line 117
    .line 118
    invoke-interface {p0, v7, v6, p1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 119
    .line 120
    .line 121
    move-result-object p0

    .line 122
    check-cast p0, Lxhd;

    .line 123
    .line 124
    const-string p1, "syncInternal(): null mapping result."

    .line 125
    .line 126
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 127
    .line 128
    .line 129
    invoke-static {v4}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 130
    .line 131
    .line 132
    move-result-object p0

    .line 133
    return-object p0

    .line 134
    :cond_0
    iget-object p0, p0, Lgab;->a:Ljava/lang/Object;

    .line 135
    .line 136
    move-object v0, p0

    .line 137
    check-cast v0, Lhix;

    .line 138
    .line 139
    invoke-virtual {v0}, Lhix;->o()Z

    .line 140
    .line 141
    .line 142
    move-result v1

    .line 143
    if-eqz v1, :cond_2

    .line 144
    .line 145
    move-object v1, p0

    .line 146
    check-cast v1, Lhit;

    .line 147
    .line 148
    invoke-virtual {v1}, Lhit;->g()Z

    .line 149
    .line 150
    .line 151
    move-result v1

    .line 152
    if-eqz v1, :cond_2

    .line 153
    .line 154
    invoke-virtual {p1}, Luiu;->a()Lwyx;

    .line 155
    .line 156
    .line 157
    move-result-object v1

    .line 158
    move-object v2, v1

    .line 159
    check-cast v2, Lxed;

    .line 160
    .line 161
    iget v2, v2, Lxed;->d:I

    .line 162
    .line 163
    move v3, v9

    .line 164
    :goto_0
    if-ge v9, v2, :cond_1

    .line 165
    .line 166
    invoke-interface {v1, v9}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 167
    .line 168
    .line 169
    move-result-object v4

    .line 170
    check-cast v4, Lulo;

    .line 171
    .line 172
    invoke-virtual {v4}, Lulo;->i()Ljava/lang/String;

    .line 173
    .line 174
    .line 175
    move-result-object v4

    .line 176
    const-string v5, "pack_mapping_v1_lstm"

    .line 177
    .line 178
    invoke-virtual {v4, v5}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 179
    .line 180
    .line 181
    move-result v4

    .line 182
    or-int/2addr v3, v4

    .line 183
    add-int/lit8 v9, v9, 0x1

    .line 184
    .line 185
    goto :goto_0

    .line 186
    :cond_1
    if-nez v3, :cond_2

    .line 187
    .line 188
    invoke-static {p1}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 189
    .line 190
    .line 191
    move-result-object p0

    .line 192
    return-object p0

    .line 193
    :cond_2
    invoke-virtual {v0}, Lhix;->k()Lycb;

    .line 194
    .line 195
    .line 196
    move-result-object v0

    .line 197
    new-instance v1, Lepo;

    .line 198
    .line 199
    const/16 v2, 0xf

    .line 200
    .line 201
    invoke-direct {v1, p0, p1, v2}, Lepo;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 202
    .line 203
    .line 204
    check-cast p0, Lhit;

    .line 205
    .line 206
    iget-object p0, p0, Lhit;->h:Ljava/util/concurrent/ExecutorService;

    .line 207
    .line 208
    invoke-static {v0, v1, p0}, Lyab;->g(Lycb;Lyah;Ljava/util/concurrent/Executor;)Lycb;

    .line 209
    .line 210
    .line 211
    move-result-object p0

    .line 212
    return-object p0

    .line 213
    :pswitch_4
    check-cast p1, Luhz;

    .line 214
    .line 215
    sget-object p1, Lhit;->a:Lxhg;

    .line 216
    .line 217
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 218
    .line 219
    .line 220
    move-result-object p1

    .line 221
    check-cast p1, Lxhd;

    .line 222
    .line 223
    const/16 v0, 0xa8

    .line 224
    .line 225
    invoke-interface {p1, v7, v6, v0, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 226
    .line 227
    .line 228
    move-result-object p1

    .line 229
    check-cast p1, Lxhd;

    .line 230
    .line 231
    const-string v0, "syncPackMapping()"

    .line 232
    .line 233
    invoke-interface {p1, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 234
    .line 235
    .line 236
    iget-object p0, p0, Lgab;->a:Ljava/lang/Object;

    .line 237
    .line 238
    move-object p1, p0

    .line 239
    check-cast p1, Lhit;

    .line 240
    .line 241
    iget-object v0, p1, Lhit;->f:Lhin;

    .line 242
    .line 243
    iget-object v1, p1, Lhit;->i:Lfza;

    .line 244
    .line 245
    new-instance v2, Lhiu;

    .line 246
    .line 247
    invoke-interface {v1}, Lfza;->a()Lfyq;

    .line 248
    .line 249
    .line 250
    move-result-object v3

    .line 251
    iget-object v4, p1, Lhit;->d:Ljava/util/function/Supplier;

    .line 252
    .line 253
    invoke-direct {v2, p1, v0, v3, v4}, Lhiu;-><init>(Lhit;Lhin;Lfyq;Ljava/util/function/Supplier;)V

    .line 254
    .line 255
    .line 256
    sget-object p1, Lukc;->a:Lukc;

    .line 257
    .line 258
    new-instance p1, Labyt;

    .line 259
    .line 260
    invoke-direct {p1}, Ljava/lang/Object;-><init>()V

    .line 261
    .line 262
    .line 263
    const-string v0, "useForeground"

    .line 264
    .line 265
    sget-object v3, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 266
    .line 267
    invoke-virtual {p1, v0, v3}, Labyt;->h(Ljava/lang/String;Ljava/lang/Object;)V

    .line 268
    .line 269
    .line 270
    invoke-virtual {p1}, Labyt;->e()Lukc;

    .line 271
    .line 272
    .line 273
    move-result-object p1

    .line 274
    check-cast p0, Lhix;

    .line 275
    .line 276
    iget-object p0, p0, Lhix;->j:Ljava/lang/String;

    .line 277
    .line 278
    invoke-interface {v1, p0, v2, p1}, Lfza;->l(Ljava/lang/String;Luhx;Lukc;)Lycb;

    .line 279
    .line 280
    .line 281
    move-result-object p0

    .line 282
    return-object p0

    .line 283
    :pswitch_5
    check-cast p1, Luhz;

    .line 284
    .line 285
    iget-object p0, p0, Lgab;->a:Ljava/lang/Object;

    .line 286
    .line 287
    check-cast p0, Lgey;

    .line 288
    .line 289
    iget-object p0, p0, Lgey;->l:Lfza;

    .line 290
    .line 291
    const-string p1, "delight_overrides"

    .line 292
    .line 293
    invoke-interface {p0, p1}, Lfza;->g(Ljava/lang/String;)Lycb;

    .line 294
    .line 295
    .line 296
    move-result-object p0

    .line 297
    return-object p0

    .line 298
    :pswitch_6
    check-cast p1, Luiu;

    .line 299
    .line 300
    iget-object p0, p0, Lgab;->a:Ljava/lang/Object;

    .line 301
    .line 302
    sget-object p1, Lfyv;->a:Lfyv;

    .line 303
    .line 304
    check-cast p0, Lgep;

    .line 305
    .line 306
    iput-object p1, p0, Lgep;->f:Lfyv;

    .line 307
    .line 308
    iget-object p0, p0, Lgep;->b:Lfza;

    .line 309
    .line 310
    invoke-interface {p0, v8}, Lfza;->f(Ljava/lang/String;)Lycb;

    .line 311
    .line 312
    .line 313
    move-result-object p0

    .line 314
    return-object p0

    .line 315
    :pswitch_7
    check-cast p1, Luhz;

    .line 316
    .line 317
    iget-object p0, p0, Lgab;->a:Ljava/lang/Object;

    .line 318
    .line 319
    check-cast p0, Lgep;

    .line 320
    .line 321
    iget-object p0, p0, Lgep;->b:Lfza;

    .line 322
    .line 323
    invoke-interface {p0, v8}, Lfza;->g(Ljava/lang/String;)Lycb;

    .line 324
    .line 325
    .line 326
    move-result-object p0

    .line 327
    return-object p0

    .line 328
    :pswitch_8
    check-cast p1, Ljava/lang/Integer;

    .line 329
    .line 330
    invoke-virtual {p1}, Ljava/lang/Integer;->intValue()I

    .line 331
    .line 332
    .line 333
    move-result p1

    .line 334
    if-gez p1, :cond_3

    .line 335
    .line 336
    const/4 p0, -0x1

    .line 337
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 338
    .line 339
    .line 340
    move-result-object p0

    .line 341
    invoke-static {p0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 342
    .line 343
    .line 344
    move-result-object p0

    .line 345
    return-object p0

    .line 346
    :cond_3
    iget-object p0, p0, Lgab;->a:Ljava/lang/Object;

    .line 347
    .line 348
    check-cast p0, Lgep;

    .line 349
    .line 350
    iget-object p1, p0, Lgep;->e:Landroid/content/Context;

    .line 351
    .line 352
    invoke-static {p1}, Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;->g(Landroid/content/Context;)Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;

    .line 353
    .line 354
    .line 355
    move-result-object p1

    .line 356
    invoke-virtual {p1}, Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;->v()V

    .line 357
    .line 358
    .line 359
    iget-object p1, p0, Lgep;->b:Lfza;

    .line 360
    .line 361
    invoke-interface {p1, v8}, Lfza;->j(Ljava/lang/String;)Lycb;

    .line 362
    .line 363
    .line 364
    move-result-object p1

    .line 365
    new-instance v0, Lfyx;

    .line 366
    .line 367
    invoke-direct {v0, v1}, Lfyx;-><init>(I)V

    .line 368
    .line 369
    .line 370
    iget-object p0, p0, Lgep;->d:Ljava/util/concurrent/Executor;

    .line 371
    .line 372
    invoke-static {p1, v0, p0}, Lyab;->g(Lycb;Lyah;Ljava/util/concurrent/Executor;)Lycb;

    .line 373
    .line 374
    .line 375
    move-result-object p0

    .line 376
    return-object p0

    .line 377
    :pswitch_9
    check-cast p1, Luhz;

    .line 378
    .line 379
    iget-object p0, p0, Lgab;->a:Ljava/lang/Object;

    .line 380
    .line 381
    check-cast p0, Lgdz;

    .line 382
    .line 383
    iget-object p0, p0, Lgdz;->a:Lfza;

    .line 384
    .line 385
    invoke-interface {p0, v3}, Lfza;->g(Ljava/lang/String;)Lycb;

    .line 386
    .line 387
    .line 388
    move-result-object p0

    .line 389
    return-object p0

    .line 390
    :pswitch_a
    check-cast p1, Ljava/lang/Integer;

    .line 391
    .line 392
    iget-object p0, p0, Lgab;->a:Ljava/lang/Object;

    .line 393
    .line 394
    sget-object p1, Luhx;->e:Luhx;

    .line 395
    .line 396
    sget-object v0, Lukc;->a:Lukc;

    .line 397
    .line 398
    check-cast p0, Lgdz;

    .line 399
    .line 400
    iget-object p0, p0, Lgdz;->a:Lfza;

    .line 401
    .line 402
    invoke-interface {p0, v3, p1, v0}, Lfza;->l(Ljava/lang/String;Luhx;Lukc;)Lycb;

    .line 403
    .line 404
    .line 405
    move-result-object p0

    .line 406
    return-object p0

    .line 407
    :pswitch_b
    check-cast p1, Ljava/lang/Void;

    .line 408
    .line 409
    iget-object p0, p0, Lgab;->a:Ljava/lang/Object;

    .line 410
    .line 411
    check-cast p0, Lgcu;

    .line 412
    .line 413
    invoke-virtual {p0}, Lgcu;->a()Lycb;

    .line 414
    .line 415
    .line 416
    move-result-object p0

    .line 417
    return-object p0

    .line 418
    :pswitch_c
    check-cast p1, Ljava/lang/Void;

    .line 419
    .line 420
    sget-object p1, Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;->a:Lxhg;

    .line 421
    .line 422
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 423
    .line 424
    .line 425
    move-result-object p1

    .line 426
    check-cast p1, Lxhd;

    .line 427
    .line 428
    const/16 v0, 0x468

    .line 429
    .line 430
    const-string v1, "Delight5Facilitator.java"

    .line 431
    .line 432
    const-string v2, "com/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator"

    .line 433
    .line 434
    const-string v3, "initializeDecoderWhenDone"

    .line 435
    .line 436
    invoke-interface {p1, v2, v3, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 437
    .line 438
    .line 439
    move-result-object p1

    .line 440
    check-cast p1, Lxhd;

    .line 441
    .line 442
    const-string v0, "LM loads are done, submitting tryInitializeDecoder call"

    .line 443
    .line 444
    invoke-interface {p1, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 445
    .line 446
    .line 447
    iget-object p0, p0, Lgab;->a:Ljava/lang/Object;

    .line 448
    .line 449
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;

    .line 450
    .line 451
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;->k:Lgba;

    .line 452
    .line 453
    iget-object p1, p0, Lgba;->g:Lgct;

    .line 454
    .line 455
    new-instance v0, Lffi;

    .line 456
    .line 457
    invoke-direct {v0, p0, p1, v5, v4}, Lffi;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 458
    .line 459
    .line 460
    iget-object p0, p0, Lgba;->j:Lyce;

    .line 461
    .line 462
    invoke-interface {p0, v0}, Lyce;->hW(Ljava/util/concurrent/Callable;)Lycb;

    .line 463
    .line 464
    .line 465
    move-result-object p0

    .line 466
    return-object p0

    .line 467
    :pswitch_d
    check-cast p1, Lfza;

    .line 468
    .line 469
    iget-object p0, p0, Lgab;->a:Ljava/lang/Object;

    .line 470
    .line 471
    check-cast p0, Ljava/lang/String;

    .line 472
    .line 473
    invoke-interface {p1, p0}, Lfza;->g(Ljava/lang/String;)Lycb;

    .line 474
    .line 475
    .line 476
    move-result-object p0

    .line 477
    return-object p0

    .line 478
    :pswitch_e
    check-cast p1, Lfza;

    .line 479
    .line 480
    iget-object p0, p0, Lgab;->a:Ljava/lang/Object;

    .line 481
    .line 482
    check-cast p0, Ljava/lang/String;

    .line 483
    .line 484
    invoke-interface {p1, p0}, Lfza;->c(Ljava/lang/String;)Lycb;

    .line 485
    .line 486
    .line 487
    move-result-object p0

    .line 488
    return-object p0

    .line 489
    :pswitch_f
    check-cast p1, Ljava/lang/Void;

    .line 490
    .line 491
    iget-object p0, p0, Lgab;->a:Ljava/lang/Object;

    .line 492
    .line 493
    check-cast p0, Lgaf;

    .line 494
    .line 495
    iget-object p1, p0, Lgaf;->g:Ljava/lang/String;

    .line 496
    .line 497
    iget-object p0, p0, Lgaf;->d:Lqbo;

    .line 498
    .line 499
    invoke-virtual {p0, p1}, Lqbo;->g(Ljava/lang/String;)Lycb;

    .line 500
    .line 501
    .line 502
    move-result-object p0

    .line 503
    return-object p0

    .line 504
    :pswitch_10
    check-cast p1, Ljava/lang/Void;

    .line 505
    .line 506
    iget-object p0, p0, Lgab;->a:Ljava/lang/Object;

    .line 507
    .line 508
    check-cast p0, Lgaf;

    .line 509
    .line 510
    iget-object p1, p0, Lgaf;->h:Ljava/lang/String;

    .line 511
    .line 512
    iget-object p0, p0, Lgaf;->d:Lqbo;

    .line 513
    .line 514
    invoke-virtual {p0, p1}, Lqbo;->g(Ljava/lang/String;)Lycb;

    .line 515
    .line 516
    .line 517
    move-result-object p0

    .line 518
    return-object p0

    .line 519
    :pswitch_11
    check-cast p1, Ljava/lang/Void;

    .line 520
    .line 521
    iget-object p0, p0, Lgab;->a:Ljava/lang/Object;

    .line 522
    .line 523
    check-cast p0, Lgaf;

    .line 524
    .line 525
    iget-object p1, p0, Lgaf;->h:Ljava/lang/String;

    .line 526
    .line 527
    iget-object p0, p0, Lgaf;->d:Lqbo;

    .line 528
    .line 529
    invoke-virtual {p0, p1, v9}, Lqbo;->i(Ljava/lang/String;Z)Lycb;

    .line 530
    .line 531
    .line 532
    move-result-object p0

    .line 533
    goto :goto_1

    .line 534
    :pswitch_12
    check-cast p1, Ljava/lang/Void;

    .line 535
    .line 536
    iget-object p0, p0, Lgab;->a:Ljava/lang/Object;

    .line 537
    .line 538
    check-cast p0, Lgaf;

    .line 539
    .line 540
    iget-object p1, p0, Lgaf;->g:Ljava/lang/String;

    .line 541
    .line 542
    iget-object p0, p0, Lgaf;->d:Lqbo;

    .line 543
    .line 544
    invoke-virtual {p0, p1}, Lqbo;->g(Ljava/lang/String;)Lycb;

    .line 545
    .line 546
    .line 547
    move-result-object p0

    .line 548
    goto :goto_1

    .line 549
    :pswitch_13
    check-cast p1, Luiu;

    .line 550
    .line 551
    iget-object p0, p0, Lgab;->a:Ljava/lang/Object;

    .line 552
    .line 553
    check-cast p0, Lgaf;

    .line 554
    .line 555
    invoke-virtual {p0}, Lgaf;->h()Lycb;

    .line 556
    .line 557
    .line 558
    move-result-object v0

    .line 559
    invoke-static {v0}, Lybv;->v(Lycb;)Lybv;

    .line 560
    .line 561
    .line 562
    move-result-object v0

    .line 563
    new-instance v1, Lfdi;

    .line 564
    .line 565
    invoke-direct {v1, p1, v5}, Lfdi;-><init>(Ljava/lang/Object;I)V

    .line 566
    .line 567
    .line 568
    iget-object p0, p0, Lgaf;->e:Lyce;

    .line 569
    .line 570
    invoke-virtual {v0, v1, p0}, Lybv;->w(Lwqz;Ljava/util/concurrent/Executor;)Lybv;

    .line 571
    .line 572
    .line 573
    move-result-object p0

    .line 574
    goto :goto_1

    .line 575
    :cond_4
    iget-object v0, p1, Louo;->f:Laazg;

    .line 576
    .line 577
    if-nez v0, :cond_5

    .line 578
    .line 579
    sget-object v0, Laazg;->a:Laazg;

    .line 580
    .line 581
    :cond_5
    invoke-static {v0}, Laatr;->i(Laazg;)Lj$/time/Instant;

    .line 582
    .line 583
    .line 584
    move-result-object v0

    .line 585
    sget-object v2, Loum;->W:Lomh;

    .line 586
    .line 587
    invoke-interface {v2}, Lomh;->g()Ljava/lang/Object;

    .line 588
    .line 589
    .line 590
    move-result-object v2

    .line 591
    check-cast v2, Ljava/lang/Long;

    .line 592
    .line 593
    invoke-virtual {v2}, Ljava/lang/Long;->longValue()J

    .line 594
    .line 595
    .line 596
    move-result-wide v2

    .line 597
    invoke-virtual {v0, v2, v3}, Lj$/time/Instant;->plusSeconds(J)Lj$/time/Instant;

    .line 598
    .line 599
    .line 600
    move-result-object v0

    .line 601
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 602
    .line 603
    .line 604
    move-result-object v2

    .line 605
    invoke-virtual {v2, v0}, Lj$/time/Instant;->isAfter(Lj$/time/Instant;)Z

    .line 606
    .line 607
    .line 608
    move-result v0

    .line 609
    if-eqz v0, :cond_6

    .line 610
    .line 611
    iget-object p0, p0, Lgab;->a:Ljava/lang/Object;

    .line 612
    .line 613
    sget-object p1, Libk;->a:Lxhg;

    .line 614
    .line 615
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 616
    .line 617
    .line 618
    move-result-object p1

    .line 619
    check-cast p1, Lxhd;

    .line 620
    .line 621
    const/16 v0, 0x54

    .line 622
    .line 623
    const-string v2, "JarvisPromptStateProtoStore.java"

    .line 624
    .line 625
    const-string v3, "com/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptStateProtoStore"

    .line 626
    .line 627
    const-string v4, "loadSessionState"

    .line 628
    .line 629
    invoke-interface {p1, v3, v4, v0, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 630
    .line 631
    .line 632
    move-result-object p1

    .line 633
    check-cast p1, Lxhd;

    .line 634
    .line 635
    const-string v0, "Saved Jarvis prompt session state is expired, removing it."

    .line 636
    .line 637
    invoke-interface {p1, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 638
    .line 639
    .line 640
    new-instance p1, Lfht;

    .line 641
    .line 642
    invoke-direct {p1, v1}, Lfht;-><init>(I)V

    .line 643
    .line 644
    .line 645
    check-cast p0, Libk;

    .line 646
    .line 647
    iget-object p0, p0, Libk;->c:Lluk;

    .line 648
    .line 649
    invoke-virtual {p0, p1}, Lluk;->i(Lbms;)Lycb;

    .line 650
    .line 651
    .line 652
    move-result-object p0

    .line 653
    goto :goto_1

    .line 654
    :cond_6
    invoke-static {p1}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 655
    .line 656
    .line 657
    move-result-object p0

    .line 658
    :goto_1
    return-object p0

    .line 659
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
