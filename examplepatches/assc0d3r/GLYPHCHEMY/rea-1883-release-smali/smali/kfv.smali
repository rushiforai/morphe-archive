.class public final synthetic Lkfv;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/concurrent/Callable;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;

.field public final synthetic b:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p3, p0, Lkfv;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lkfv;->a:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Lkfv;->b:Ljava/lang/Object;

    .line 9
    .line 10
    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V
    .locals 0

    .line 11
    iput p3, p0, Lkfv;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lkfv;->b:Ljava/lang/Object;

    iput-object p2, p0, Lkfv;->a:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final call()Ljava/lang/Object;
    .locals 25

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget v1, v0, Lkfv;->$cid:I

    .line 4
    .line 5
    const/4 v2, 0x4

    .line 6
    const/4 v3, 0x3

    .line 7
    const/4 v4, 0x1

    .line 8
    const/4 v6, 0x0

    .line 9
    packed-switch v1, :pswitch_data_0

    .line 10
    .line 11
    .line 12
    move/from16 v17, v4

    .line 13
    .line 14
    const/4 v7, 0x0

    .line 15
    iget-object v1, v0, Lkfv;->a:Ljava/lang/Object;

    .line 16
    .line 17
    iget-object v2, v0, Lkfv;->b:Ljava/lang/Object;

    .line 18
    .line 19
    goto/16 :goto_2a

    .line 20
    .line 21
    :pswitch_0
    sget-object v1, Lujt;->a:Lxin;

    .line 22
    .line 23
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 24
    .line 25
    .line 26
    move-result-object v1

    .line 27
    check-cast v1, Lxij;

    .line 28
    .line 29
    const-string v2, "com/google/android/libraries/micore/superpacks/Superpacks"

    .line 30
    .line 31
    const-string v3, "deletePacks"

    .line 32
    .line 33
    const/16 v4, 0x3ed

    .line 34
    .line 35
    const-string v7, "Superpacks.java"

    .line 36
    .line 37
    invoke-interface {v1, v2, v3, v4, v7}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 38
    .line 39
    .line 40
    move-result-object v1

    .line 41
    check-cast v1, Lxij;

    .line 42
    .line 43
    new-instance v2, Lubl;

    .line 44
    .line 45
    const/16 v3, 0x12

    .line 46
    .line 47
    invoke-direct {v2, v3}, Lubl;-><init>(I)V

    .line 48
    .line 49
    .line 50
    iget-object v3, v0, Lkfv;->a:Ljava/lang/Object;

    .line 51
    .line 52
    invoke-static {v3, v2}, Lulc;->f(Ljava/util/Collection;Lwqz;)Ljava/lang/String;

    .line 53
    .line 54
    .line 55
    move-result-object v2

    .line 56
    const-string v4, "Deleting packs: %s"

    .line 57
    .line 58
    invoke-interface {v1, v4, v2}, Lxij;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 59
    .line 60
    .line 61
    iget-object v0, v0, Lkfv;->b:Ljava/lang/Object;

    .line 62
    .line 63
    check-cast v0, Luin;

    .line 64
    .line 65
    invoke-virtual {v0}, Luin;->i()V

    .line 66
    .line 67
    .line 68
    check-cast v3, Lwyx;

    .line 69
    .line 70
    invoke-virtual {v3, v6}, Lwyx;->E(I)Lxfp;

    .line 71
    .line 72
    .line 73
    move-result-object v1

    .line 74
    :goto_0
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 75
    .line 76
    .line 77
    move-result v2

    .line 78
    if-eqz v2, :cond_1f

    .line 79
    .line 80
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 81
    .line 82
    .line 83
    move-result-object v2

    .line 84
    check-cast v2, Lukd;

    .line 85
    .line 86
    iget-object v3, v0, Luin;->f:Lunb;

    .line 87
    .line 88
    sget-object v4, Lujt;->a:Lxin;

    .line 89
    .line 90
    invoke-virtual {v2}, Lukd;->b()Ljava/lang/String;

    .line 91
    .line 92
    .line 93
    move-result-object v4

    .line 94
    invoke-virtual {v3, v4}, Lunb;->h(Ljava/lang/String;)Ljava/io/File;

    .line 95
    .line 96
    .line 97
    move-result-object v4

    .line 98
    invoke-virtual {v4}, Ljava/io/File;->exists()Z

    .line 99
    .line 100
    .line 101
    move-result v7

    .line 102
    if-eqz v7, :cond_0

    .line 103
    .line 104
    invoke-virtual {v2}, Lukd;->a()Ljava/lang/String;

    .line 105
    .line 106
    .line 107
    move-result-object v7

    .line 108
    new-instance v8, Lumz;

    .line 109
    .line 110
    invoke-direct {v8, v7, v6}, Lumz;-><init>(Ljava/lang/String;I)V

    .line 111
    .line 112
    .line 113
    invoke-virtual {v4, v8}, Ljava/io/File;->listFiles(Ljava/io/FileFilter;)[Ljava/io/File;

    .line 114
    .line 115
    .line 116
    move-result-object v4

    .line 117
    if-eqz v4, :cond_0

    .line 118
    .line 119
    move v7, v6

    .line 120
    :goto_1
    array-length v8, v4

    .line 121
    if-ge v7, v8, :cond_0

    .line 122
    .line 123
    aget-object v8, v4, v7

    .line 124
    .line 125
    invoke-virtual {v2}, Lukd;->b()Ljava/lang/String;

    .line 126
    .line 127
    .line 128
    move-result-object v9

    .line 129
    invoke-virtual {v8}, Ljava/io/File;->getName()Ljava/lang/String;

    .line 130
    .line 131
    .line 132
    move-result-object v8

    .line 133
    new-instance v10, Luix;

    .line 134
    .line 135
    invoke-direct {v10, v9, v8}, Luix;-><init>(Ljava/lang/String;Ljava/lang/String;)V

    .line 136
    .line 137
    .line 138
    sget-object v8, Lupn;->d:Lupn;

    .line 139
    .line 140
    invoke-virtual {v3, v10, v8, v6}, Lunb;->r(Lukd;Lupn;Z)Z

    .line 141
    .line 142
    .line 143
    add-int/lit8 v7, v7, 0x1

    .line 144
    .line 145
    goto :goto_1

    .line 146
    :cond_0
    goto :goto_0

    .line 147
    :pswitch_1
    sget v1, Ltfp;->a:I

    .line 148
    .line 149
    iget-object v1, v0, Lkfv;->b:Ljava/lang/Object;

    .line 150
    .line 151
    check-cast v1, Ltfz;

    .line 152
    .line 153
    iget-object v1, v1, Ltfz;->p:Lwze;

    .line 154
    .line 155
    invoke-virtual {v1}, Lwze;->isEmpty()Z

    .line 156
    .line 157
    .line 158
    move-result v5

    .line 159
    if-eqz v5, :cond_1

    .line 160
    .line 161
    sget-object v5, Lxei;->b:Lwze;

    .line 162
    .line 163
    return-object v5

    .line 164
    :cond_1
    new-instance v5, Ljava/util/EnumMap;

    .line 165
    .line 166
    const-class v6, Labhy;

    .line 167
    .line 168
    invoke-direct {v5, v6}, Ljava/util/EnumMap;-><init>(Ljava/lang/Class;)V

    .line 169
    .line 170
    .line 171
    invoke-virtual {v1}, Lwze;->js()Lxaf;

    .line 172
    .line 173
    .line 174
    move-result-object v1

    .line 175
    invoke-virtual {v1}, Lxaf;->k()Lxfo;

    .line 176
    .line 177
    .line 178
    move-result-object v1

    .line 179
    :goto_2
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 180
    .line 181
    .line 182
    move-result v6

    .line 183
    if-eqz v6, :cond_4

    .line 184
    .line 185
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 186
    .line 187
    .line 188
    move-result-object v6

    .line 189
    check-cast v6, Ljava/util/Map$Entry;

    .line 190
    .line 191
    invoke-interface {v6}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 192
    .line 193
    .line 194
    move-result-object v7

    .line 195
    check-cast v7, Ljava/lang/String;

    .line 196
    .line 197
    invoke-virtual {v7}, Ljava/lang/String;->hashCode()I

    .line 198
    .line 199
    .line 200
    move-result v8

    .line 201
    sparse-switch v8, :sswitch_data_0

    .line 202
    .line 203
    .line 204
    goto :goto_6

    .line 205
    :sswitch_0
    const-string v8, "enhanced-voice-dictation-contacts"

    .line 206
    .line 207
    invoke-virtual {v7, v8}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 208
    .line 209
    .line 210
    move-result v7

    .line 211
    if-eqz v7, :cond_2

    .line 212
    .line 213
    goto :goto_3

    .line 214
    :sswitch_1
    const-string v8, "enhanced-voice-dictation-commands"

    .line 215
    .line 216
    invoke-virtual {v7, v8}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 217
    .line 218
    .line 219
    move-result v7

    .line 220
    if-eqz v7, :cond_2

    .line 221
    .line 222
    goto :goto_5

    .line 223
    :sswitch_2
    const-string v8, "enhanced-voice-dictation"

    .line 224
    .line 225
    invoke-virtual {v7, v8}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 226
    .line 227
    .line 228
    move-result v7

    .line 229
    if-eqz v7, :cond_2

    .line 230
    .line 231
    goto :goto_4

    .line 232
    :sswitch_3
    const-string v8, "enhanced-voice-dictation-contact-fields"

    .line 233
    .line 234
    invoke-virtual {v7, v8}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 235
    .line 236
    .line 237
    move-result v7

    .line 238
    if-eqz v7, :cond_2

    .line 239
    .line 240
    :goto_3
    sget-object v7, Labhy;->f:Labhy;

    .line 241
    .line 242
    goto :goto_7

    .line 243
    :sswitch_4
    const-string v8, "enhanced-voice-dictation-corrections"

    .line 244
    .line 245
    invoke-virtual {v7, v8}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 246
    .line 247
    .line 248
    move-result v7

    .line 249
    if-eqz v7, :cond_2

    .line 250
    .line 251
    :goto_4
    sget-object v7, Labhy;->h:Labhy;

    .line 252
    .line 253
    goto :goto_7

    .line 254
    :sswitch_5
    const-string v8, "enhanced-voice-command-emergency-fix"

    .line 255
    .line 256
    invoke-virtual {v7, v8}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 257
    .line 258
    .line 259
    move-result v7

    .line 260
    if-eqz v7, :cond_2

    .line 261
    .line 262
    :goto_5
    sget-object v7, Labhy;->g:Labhy;

    .line 263
    .line 264
    goto :goto_7

    .line 265
    :cond_2
    :goto_6
    sget-object v7, Labhy;->a:Labhy;

    .line 266
    .line 267
    :goto_7
    invoke-interface {v6}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 268
    .line 269
    .line 270
    move-result-object v6

    .line 271
    check-cast v6, Lxaf;

    .line 272
    .line 273
    if-eqz v6, :cond_3

    .line 274
    .line 275
    invoke-virtual {v6}, Lxaf;->isEmpty()Z

    .line 276
    .line 277
    .line 278
    move-result v8

    .line 279
    if-nez v8, :cond_3

    .line 280
    .line 281
    invoke-virtual {v6}, Lxaf;->k()Lxfo;

    .line 282
    .line 283
    .line 284
    move-result-object v6

    .line 285
    :goto_8
    invoke-interface {v6}, Ljava/util/Iterator;->hasNext()Z

    .line 286
    .line 287
    .line 288
    move-result v8

    .line 289
    if-eqz v8, :cond_3

    .line 290
    .line 291
    iget-object v8, v0, Lkfv;->a:Ljava/lang/Object;

    .line 292
    .line 293
    invoke-interface {v6}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 294
    .line 295
    .line 296
    move-result-object v9

    .line 297
    check-cast v9, Ljava/lang/String;

    .line 298
    .line 299
    check-cast v8, Ljava/util/Locale;

    .line 300
    .line 301
    invoke-virtual {v8}, Ljava/util/Locale;->toLanguageTag()Ljava/lang/String;

    .line 302
    .line 303
    .line 304
    move-result-object v10

    .line 305
    invoke-static {v8}, Ltfp;->b(Ljava/util/Locale;)Lj$/util/Optional;

    .line 306
    .line 307
    .line 308
    move-result-object v8

    .line 309
    invoke-static {v10, v9, v8}, Lswf;->d(Ljava/lang/String;Ljava/lang/String;Lj$/util/Optional;)Ljava/util/List;

    .line 310
    .line 311
    .line 312
    move-result-object v8

    .line 313
    new-instance v9, Ltcj;

    .line 314
    .line 315
    invoke-direct {v9, v3}, Ltcj;-><init>(I)V

    .line 316
    .line 317
    .line 318
    invoke-static {v5, v7, v9}, Lj$/util/Map$-EL;->computeIfAbsent(Ljava/util/Map;Ljava/lang/Object;Ljava/util/function/Function;)Ljava/lang/Object;

    .line 319
    .line 320
    .line 321
    move-result-object v9

    .line 322
    check-cast v9, Lwys;

    .line 323
    .line 324
    invoke-virtual {v9, v8}, Lwys;->h(Ljava/lang/Object;)V

    .line 325
    .line 326
    .line 327
    goto :goto_8

    .line 328
    :cond_3
    goto/16 :goto_2

    .line 329
    .line 330
    :cond_4
    new-instance v0, Lwza;

    .line 331
    .line 332
    invoke-direct {v0, v2}, Lwza;-><init>(I)V

    .line 333
    .line 334
    .line 335
    invoke-interface {v5}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 336
    .line 337
    .line 338
    move-result-object v1

    .line 339
    invoke-interface {v1}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 340
    .line 341
    .line 342
    move-result-object v1

    .line 343
    :goto_9
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 344
    .line 345
    .line 346
    move-result v2

    .line 347
    if-eqz v2, :cond_5

    .line 348
    .line 349
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 350
    .line 351
    .line 352
    move-result-object v2

    .line 353
    check-cast v2, Ljava/util/Map$Entry;

    .line 354
    .line 355
    invoke-interface {v2}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 356
    .line 357
    .line 358
    move-result-object v3

    .line 359
    check-cast v3, Labhy;

    .line 360
    .line 361
    invoke-interface {v2}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 362
    .line 363
    .line 364
    move-result-object v2

    .line 365
    check-cast v2, Lwys;

    .line 366
    .line 367
    invoke-virtual {v2}, Lwys;->g()Lwyx;

    .line 368
    .line 369
    .line 370
    move-result-object v2

    .line 371
    invoke-virtual {v0, v3, v2}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 372
    .line 373
    .line 374
    goto :goto_9

    .line 375
    :cond_5
    invoke-virtual {v0, v4}, Lwza;->f(Z)Lwze;

    .line 376
    .line 377
    .line 378
    move-result-object v5

    .line 379
    return-object v5

    .line 380
    :pswitch_2
    iget-object v0, v0, Lkfv;->a:Ljava/lang/Object;

    .line 381
    .line 382
    invoke-interface {v0}, Ljava/lang/Runnable;->run()V

    .line 383
    .line 384
    .line 385
    goto/16 :goto_1d

    .line 386
    .line 387
    :pswitch_3
    iget-object v1, v0, Lkfv;->a:Ljava/lang/Object;

    .line 388
    .line 389
    sget-object v3, Lstz;->a:Lxhg;

    .line 390
    .line 391
    invoke-static {v1}, Lxku;->as(Ljava/util/concurrent/Future;)Ljava/lang/Object;

    .line 392
    .line 393
    .line 394
    move-result-object v1

    .line 395
    check-cast v1, Laawg;

    .line 396
    .line 397
    sget-object v3, Lett;->a:Lett;

    .line 398
    .line 399
    invoke-virtual {v3}, Laaxe;->n()Laawz;

    .line 400
    .line 401
    .line 402
    move-result-object v3

    .line 403
    iget-object v0, v0, Lkfv;->b:Ljava/lang/Object;

    .line 404
    .line 405
    check-cast v0, Lsty;

    .line 406
    .line 407
    iget-object v4, v0, Lsty;->a:Ljava/util/Locale;

    .line 408
    .line 409
    invoke-virtual {v4}, Ljava/util/Locale;->toLanguageTag()Ljava/lang/String;

    .line 410
    .line 411
    .line 412
    move-result-object v5

    .line 413
    invoke-virtual {v3}, Laawz;->O()V

    .line 414
    .line 415
    .line 416
    iget-object v7, v3, Laawz;->b:Laaxe;

    .line 417
    .line 418
    check-cast v7, Lett;

    .line 419
    .line 420
    invoke-static {v5}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 421
    .line 422
    .line 423
    iput-object v5, v7, Lett;->b:Ljava/lang/String;

    .line 424
    .line 425
    invoke-virtual {v3}, Laawz;->O()V

    .line 426
    .line 427
    .line 428
    iget-object v5, v3, Laawz;->b:Laaxe;

    .line 429
    .line 430
    check-cast v5, Lett;

    .line 431
    .line 432
    iput v2, v5, Lett;->c:I

    .line 433
    .line 434
    iget-object v2, v0, Lsty;->c:Lwyx;

    .line 435
    .line 436
    invoke-static {v2}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 437
    .line 438
    .line 439
    move-result-object v5

    .line 440
    new-instance v7, Lssl;

    .line 441
    .line 442
    const/4 v8, 0x7

    .line 443
    invoke-direct {v7, v8}, Lssl;-><init>(I)V

    .line 444
    .line 445
    .line 446
    invoke-interface {v5, v7}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    .line 447
    .line 448
    .line 449
    move-result-object v5

    .line 450
    invoke-virtual {v2}, Lwyx;->isEmpty()Z

    .line 451
    .line 452
    .line 453
    move-result v2

    .line 454
    if-eqz v2, :cond_6

    .line 455
    .line 456
    new-array v2, v6, [Lkzf;

    .line 457
    .line 458
    invoke-static {v2}, Lj$/util/stream/Stream$-CC;->of([Ljava/lang/Object;)Lj$/util/stream/Stream;

    .line 459
    .line 460
    .line 461
    move-result-object v2

    .line 462
    goto :goto_a

    .line 463
    :cond_6
    sget-object v2, Lstz;->b:Lwze;

    .line 464
    .line 465
    sget-object v7, Lxed;->a:Lwyx;

    .line 466
    .line 467
    invoke-virtual {v2, v4, v7}, Lwze;->getOrDefault(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 468
    .line 469
    .line 470
    move-result-object v2

    .line 471
    check-cast v2, Lwyx;

    .line 472
    .line 473
    invoke-static {v2}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 474
    .line 475
    .line 476
    move-result-object v2

    .line 477
    :goto_a
    invoke-static {v5, v2}, Lj$/util/stream/Stream$-CC;->concat(Lj$/util/stream/Stream;Lj$/util/stream/Stream;)Lj$/util/stream/Stream;

    .line 478
    .line 479
    .line 480
    move-result-object v2

    .line 481
    new-instance v4, Lsqm;

    .line 482
    .line 483
    invoke-direct {v4, v8}, Lsqm;-><init>(I)V

    .line 484
    .line 485
    .line 486
    new-instance v5, Lsqm;

    .line 487
    .line 488
    const/16 v7, 0x8

    .line 489
    .line 490
    invoke-direct {v5, v7}, Lsqm;-><init>(I)V

    .line 491
    .line 492
    .line 493
    new-instance v8, Lstx;

    .line 494
    .line 495
    invoke-direct {v8, v6}, Lstx;-><init>(I)V

    .line 496
    .line 497
    .line 498
    new-instance v6, Lonv;

    .line 499
    .line 500
    invoke-direct {v6, v7}, Lonv;-><init>(I)V

    .line 501
    .line 502
    .line 503
    invoke-static {v4, v5, v8, v6}, Lj$/util/stream/Collectors;->toMap(Ljava/util/function/Function;Ljava/util/function/Function;Ljava/util/function/BinaryOperator;Ljava/util/function/Supplier;)Lj$/util/stream/Collector;

    .line 504
    .line 505
    .line 506
    move-result-object v4

    .line 507
    invoke-interface {v2, v4}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 508
    .line 509
    .line 510
    move-result-object v2

    .line 511
    check-cast v2, Ljava/util/Map;

    .line 512
    .line 513
    invoke-virtual {v3}, Laawz;->O()V

    .line 514
    .line 515
    .line 516
    iget-object v4, v3, Laawz;->b:Laaxe;

    .line 517
    .line 518
    check-cast v4, Lett;

    .line 519
    .line 520
    iget-object v5, v4, Lett;->e:Laayf;

    .line 521
    .line 522
    iget-boolean v6, v5, Laayf;->b:Z

    .line 523
    .line 524
    if-nez v6, :cond_7

    .line 525
    .line 526
    invoke-virtual {v5}, Laayf;->a()Laayf;

    .line 527
    .line 528
    .line 529
    move-result-object v5

    .line 530
    iput-object v5, v4, Lett;->e:Laayf;

    .line 531
    .line 532
    :cond_7
    iget-object v4, v4, Lett;->e:Laayf;

    .line 533
    .line 534
    invoke-interface {v4, v2}, Ljava/util/Map;->putAll(Ljava/util/Map;)V

    .line 535
    .line 536
    .line 537
    iget-object v0, v0, Lsty;->b:Lwyx;

    .line 538
    .line 539
    invoke-virtual {v3}, Laawz;->O()V

    .line 540
    .line 541
    .line 542
    iget-object v2, v3, Laawz;->b:Laaxe;

    .line 543
    .line 544
    check-cast v2, Lett;

    .line 545
    .line 546
    iget-object v4, v2, Lett;->f:Laaxu;

    .line 547
    .line 548
    invoke-interface {v4}, Laaxu;->c()Z

    .line 549
    .line 550
    .line 551
    move-result v5

    .line 552
    if-nez v5, :cond_8

    .line 553
    .line 554
    invoke-static {v4}, Laaxe;->E(Laaxu;)Laaxu;

    .line 555
    .line 556
    .line 557
    move-result-object v4

    .line 558
    iput-object v4, v2, Lett;->f:Laaxu;

    .line 559
    .line 560
    :cond_8
    iget-object v2, v2, Lett;->f:Laaxu;

    .line 561
    .line 562
    invoke-static {v0, v2}, Laavo;->C(Ljava/lang/Iterable;Ljava/util/List;)V

    .line 563
    .line 564
    .line 565
    invoke-virtual {v3}, Laawz;->O()V

    .line 566
    .line 567
    .line 568
    iget-object v0, v3, Laawz;->b:Laaxe;

    .line 569
    .line 570
    check-cast v0, Lett;

    .line 571
    .line 572
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 573
    .line 574
    .line 575
    iput-object v1, v0, Lett;->d:Laawg;

    .line 576
    .line 577
    invoke-virtual {v3}, Laawz;->O()V

    .line 578
    .line 579
    .line 580
    iget-object v0, v3, Laawz;->b:Laaxe;

    .line 581
    .line 582
    check-cast v0, Lett;

    .line 583
    .line 584
    const/high16 v1, 0x400000

    .line 585
    .line 586
    iput v1, v0, Lett;->g:I

    .line 587
    .line 588
    sget-object v0, Lsnk;->am:Lomh;

    .line 589
    .line 590
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 591
    .line 592
    .line 593
    move-result-object v0

    .line 594
    check-cast v0, Ljava/lang/Boolean;

    .line 595
    .line 596
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 597
    .line 598
    .line 599
    move-result v0

    .line 600
    invoke-virtual {v3}, Laawz;->O()V

    .line 601
    .line 602
    .line 603
    iget-object v1, v3, Laawz;->b:Laaxe;

    .line 604
    .line 605
    check-cast v1, Lett;

    .line 606
    .line 607
    iput-boolean v0, v1, Lett;->h:Z

    .line 608
    .line 609
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    .line 610
    .line 611
    .line 612
    move-result-object v0

    .line 613
    check-cast v0, Lett;

    .line 614
    .line 615
    sget v1, Lcom/google/android/libraries/inputmethod/voice/smartdictation/service/fulfillment/emoji/nlu/NativeEmojiNluHandler;->a:I

    .line 616
    .line 617
    invoke-virtual {v0}, Laavp;->j()[B

    .line 618
    .line 619
    .line 620
    move-result-object v0

    .line 621
    invoke-static {v0}, Lcom/google/android/libraries/inputmethod/voice/smartdictation/service/fulfillment/emoji/nlu/NativeEmojiNluHandler;->initJni([B)J

    .line 622
    .line 623
    .line 624
    move-result-wide v0

    .line 625
    new-instance v5, Lcom/google/android/libraries/inputmethod/voice/smartdictation/service/fulfillment/emoji/nlu/NativeEmojiNluHandler;

    .line 626
    .line 627
    invoke-direct {v5, v0, v1}, Lcom/google/android/libraries/inputmethod/voice/smartdictation/service/fulfillment/emoji/nlu/NativeEmojiNluHandler;-><init>(J)V

    .line 628
    .line 629
    .line 630
    return-object v5

    .line 631
    :pswitch_4
    iget-object v1, v0, Lkfv;->a:Ljava/lang/Object;

    .line 632
    .line 633
    move-object v2, v1

    .line 634
    check-cast v2, Lwyx;

    .line 635
    .line 636
    invoke-virtual {v2}, Lwyx;->isEmpty()Z

    .line 637
    .line 638
    .line 639
    move-result v3

    .line 640
    if-nez v3, :cond_1f

    .line 641
    .line 642
    iget-object v0, v0, Lkfv;->b:Ljava/lang/Object;

    .line 643
    .line 644
    invoke-virtual {v2}, Lwyx;->size()I

    .line 645
    .line 646
    .line 647
    move-result v2

    .line 648
    new-array v2, v2, [Landroid/view/inputmethod/InputMethodSubtype;

    .line 649
    .line 650
    check-cast v1, Lwyn;

    .line 651
    .line 652
    invoke-virtual {v1, v2}, Lwyn;->toArray([Ljava/lang/Object;)[Ljava/lang/Object;

    .line 653
    .line 654
    .line 655
    check-cast v0, Lrlv;

    .line 656
    .line 657
    iget-object v0, v0, Lrlv;->b:Lskr;

    .line 658
    .line 659
    invoke-virtual {v0, v2}, Lskr;->i([Landroid/view/inputmethod/InputMethodSubtype;)V

    .line 660
    .line 661
    .line 662
    goto/16 :goto_1d

    .line 663
    .line 664
    :pswitch_5
    new-instance v1, Lqfe;

    .line 665
    .line 666
    invoke-direct {v1}, Lqfe;-><init>()V

    .line 667
    .line 668
    .line 669
    iget-object v2, v0, Lkfv;->b:Ljava/lang/Object;

    .line 670
    .line 671
    check-cast v2, Lpps;

    .line 672
    .line 673
    iget-object v2, v2, Lpps;->b:Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;

    .line 674
    .line 675
    iget-object v2, v2, Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;->h:Lcom/google/android/libraries/inputmethod/metadata/KeyMappingDef;

    .line 676
    .line 677
    iget-object v2, v2, Lcom/google/android/libraries/inputmethod/metadata/KeyMappingDef;->b:Landroid/util/SparseArray;

    .line 678
    .line 679
    invoke-virtual {v2}, Landroid/util/SparseArray;->size()I

    .line 680
    .line 681
    .line 682
    move-result v3

    .line 683
    move v7, v6

    .line 684
    :goto_b
    if-ge v7, v3, :cond_17

    .line 685
    .line 686
    invoke-virtual {v2, v7}, Landroid/util/SparseArray;->keyAt(I)I

    .line 687
    .line 688
    .line 689
    move-result v8

    .line 690
    invoke-virtual {v2, v7}, Landroid/util/SparseArray;->valueAt(I)Ljava/lang/Object;

    .line 691
    .line 692
    .line 693
    move-result-object v9

    .line 694
    check-cast v9, Lqhc;

    .line 695
    .line 696
    invoke-static {}, Ljava/lang/Thread;->interrupted()Z

    .line 697
    .line 698
    .line 699
    move-result v10

    .line 700
    if-nez v10, :cond_1f

    .line 701
    .line 702
    move v10, v6

    .line 703
    :goto_c
    iget-object v11, v9, Lqhc;->a:[J

    .line 704
    .line 705
    array-length v12, v11

    .line 706
    if-ge v10, v12, :cond_16

    .line 707
    .line 708
    iget-object v12, v9, Lqhc;->b:[Lqfm;

    .line 709
    .line 710
    aget-object v13, v12, v10

    .line 711
    .line 712
    if-eqz v13, :cond_9

    .line 713
    .line 714
    invoke-virtual {v13}, Lqfm;->a()Ljava/lang/Object;

    .line 715
    .line 716
    .line 717
    move-result-object v13

    .line 718
    goto :goto_d

    .line 719
    :cond_9
    const/4 v13, 0x0

    .line 720
    :goto_d
    instance-of v14, v13, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

    .line 721
    .line 722
    if-eqz v14, :cond_a

    .line 723
    .line 724
    check-cast v13, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

    .line 725
    .line 726
    goto :goto_e

    .line 727
    :cond_a
    const/4 v13, 0x0

    .line 728
    :goto_e
    iget-object v14, v0, Lkfv;->a:Ljava/lang/Object;

    .line 729
    .line 730
    if-eqz v13, :cond_b

    .line 731
    .line 732
    iget v15, v13, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->d:I

    .line 733
    .line 734
    if-eqz v15, :cond_b

    .line 735
    .line 736
    invoke-interface {v14}, Ljava/util/List;->isEmpty()Z

    .line 737
    .line 738
    .line 739
    move-result v15

    .line 740
    if-nez v15, :cond_b

    .line 741
    .line 742
    move v15, v4

    .line 743
    goto :goto_f

    .line 744
    :cond_b
    move v15, v6

    .line 745
    :goto_f
    aget-object v12, v12, v10

    .line 746
    .line 747
    instance-of v5, v12, Lqfl;

    .line 748
    .line 749
    if-eqz v5, :cond_c

    .line 750
    .line 751
    check-cast v12, Lqfl;

    .line 752
    .line 753
    invoke-virtual {v1, v8}, Lqfe;->b(I)Lqha;

    .line 754
    .line 755
    .line 756
    move-result-object v5

    .line 757
    aget-wide v13, v11, v10

    .line 758
    .line 759
    iget-object v11, v12, Lqfl;->a:Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

    .line 760
    .line 761
    iget-object v12, v12, Lqfl;->b:[J

    .line 762
    .line 763
    invoke-virtual {v5, v13, v14, v11, v12}, Lqha;->b(JLcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;[J)V

    .line 764
    .line 765
    .line 766
    goto/16 :goto_14

    .line 767
    .line 768
    :cond_c
    aget-wide v16, v11, v10

    .line 769
    .line 770
    new-array v5, v4, [J

    .line 771
    .line 772
    aput-wide v16, v5, v6

    .line 773
    .line 774
    invoke-virtual {v1, v8, v13, v5}, Lqfe;->e(ILcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;[J)V

    .line 775
    .line 776
    .line 777
    if-eqz v15, :cond_14

    .line 778
    .line 779
    if-eqz v13, :cond_14

    .line 780
    .line 781
    move v12, v4

    .line 782
    aget-wide v4, v11, v10

    .line 783
    .line 784
    invoke-interface {v14}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 785
    .line 786
    .line 787
    move-result-object v14

    .line 788
    const/4 v15, 0x0

    .line 789
    :goto_10
    invoke-interface {v14}, Ljava/util/Iterator;->hasNext()Z

    .line 790
    .line 791
    .line 792
    move-result v16

    .line 793
    if-eqz v16, :cond_12

    .line 794
    .line 795
    invoke-interface {v14}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 796
    .line 797
    .line 798
    move-result-object v16

    .line 799
    move/from16 v17, v12

    .line 800
    .line 801
    move-object/from16 v12, v16

    .line 802
    .line 803
    check-cast v12, Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;

    .line 804
    .line 805
    iget-object v12, v12, Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;->h:Lcom/google/android/libraries/inputmethod/metadata/KeyMappingDef;

    .line 806
    .line 807
    iget-object v12, v12, Lcom/google/android/libraries/inputmethod/metadata/KeyMappingDef;->b:Landroid/util/SparseArray;

    .line 808
    .line 809
    invoke-virtual {v12}, Landroid/util/SparseArray;->size()I

    .line 810
    .line 811
    .line 812
    move-result v6

    .line 813
    move-object/from16 v18, v2

    .line 814
    .line 815
    const/4 v2, 0x0

    .line 816
    :goto_11
    if-ge v2, v6, :cond_f

    .line 817
    .line 818
    invoke-virtual {v12, v2}, Landroid/util/SparseArray;->valueAt(I)Ljava/lang/Object;

    .line 819
    .line 820
    .line 821
    move-result-object v19

    .line 822
    move/from16 v20, v2

    .line 823
    .line 824
    move-object/from16 v2, v19

    .line 825
    .line 826
    check-cast v2, Lqhc;

    .line 827
    .line 828
    invoke-virtual {v2, v4, v5}, Lqhc;->a(J)Lqhb;

    .line 829
    .line 830
    .line 831
    move-result-object v2

    .line 832
    move/from16 v19, v3

    .line 833
    .line 834
    if-eqz v2, :cond_d

    .line 835
    .line 836
    iget v3, v13, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->d:I

    .line 837
    .line 838
    iget-object v2, v2, Lqhb;->a:Ljava/lang/Object;

    .line 839
    .line 840
    check-cast v2, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

    .line 841
    .line 842
    move-wide/from16 v21, v4

    .line 843
    .line 844
    iget v4, v2, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->d:I

    .line 845
    .line 846
    if-ne v4, v3, :cond_e

    .line 847
    .line 848
    goto :goto_12

    .line 849
    :cond_d
    move-wide/from16 v21, v4

    .line 850
    .line 851
    :cond_e
    add-int/lit8 v2, v20, 0x1

    .line 852
    .line 853
    move/from16 v3, v19

    .line 854
    .line 855
    move-wide/from16 v4, v21

    .line 856
    .line 857
    goto :goto_11

    .line 858
    :cond_f
    move/from16 v19, v3

    .line 859
    .line 860
    move-wide/from16 v21, v4

    .line 861
    .line 862
    const/4 v2, 0x0

    .line 863
    :goto_12
    if-eqz v2, :cond_11

    .line 864
    .line 865
    iget-object v3, v13, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->f:Lwyx;

    .line 866
    .line 867
    iget-object v2, v2, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->f:Lwyx;

    .line 868
    .line 869
    invoke-static {v3, v2}, Lwcs;->ae(Ljava/util/List;Ljava/lang/Object;)Z

    .line 870
    .line 871
    .line 872
    move-result v3

    .line 873
    if-nez v3, :cond_11

    .line 874
    .line 875
    if-nez v15, :cond_10

    .line 876
    .line 877
    new-instance v15, Lqgs;

    .line 878
    .line 879
    invoke-direct {v15}, Lqgs;-><init>()V

    .line 880
    .line 881
    .line 882
    invoke-virtual {v15}, Lqgs;->s()V

    .line 883
    .line 884
    .line 885
    :cond_10
    invoke-virtual {v15, v2}, Lqgs;->o(Ljava/util/List;)V

    .line 886
    .line 887
    .line 888
    :cond_11
    move/from16 v12, v17

    .line 889
    .line 890
    move-object/from16 v2, v18

    .line 891
    .line 892
    move/from16 v3, v19

    .line 893
    .line 894
    move-wide/from16 v4, v21

    .line 895
    .line 896
    goto :goto_10

    .line 897
    :cond_12
    move-object/from16 v18, v2

    .line 898
    .line 899
    move/from16 v19, v3

    .line 900
    .line 901
    move/from16 v17, v12

    .line 902
    .line 903
    if-eqz v15, :cond_13

    .line 904
    .line 905
    invoke-virtual {v15}, Lqgs;->b()Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

    .line 906
    .line 907
    .line 908
    move-result-object v2

    .line 909
    goto :goto_13

    .line 910
    :cond_13
    const/4 v2, 0x0

    .line 911
    :goto_13
    if-eqz v2, :cond_15

    .line 912
    .line 913
    invoke-virtual {v1, v8}, Lqfe;->b(I)Lqha;

    .line 914
    .line 915
    .line 916
    move-result-object v3

    .line 917
    aget-wide v4, v11, v10

    .line 918
    .line 919
    new-instance v6, Lqfj;

    .line 920
    .line 921
    invoke-direct {v6, v2}, Lqfj;-><init>(Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;)V

    .line 922
    .line 923
    .line 924
    iget-object v2, v3, Lqha;->a:Ljava/util/List;

    .line 925
    .line 926
    invoke-static {v4, v5}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 927
    .line 928
    .line 929
    move-result-object v4

    .line 930
    invoke-interface {v2, v4}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 931
    .line 932
    .line 933
    iget-object v2, v3, Lqha;->b:Ljava/util/List;

    .line 934
    .line 935
    invoke-interface {v2, v6}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 936
    .line 937
    .line 938
    goto :goto_15

    .line 939
    :cond_14
    :goto_14
    move-object/from16 v18, v2

    .line 940
    .line 941
    move/from16 v19, v3

    .line 942
    .line 943
    move/from16 v17, v4

    .line 944
    .line 945
    :cond_15
    :goto_15
    add-int/lit8 v10, v10, 0x1

    .line 946
    .line 947
    move/from16 v4, v17

    .line 948
    .line 949
    move-object/from16 v2, v18

    .line 950
    .line 951
    move/from16 v3, v19

    .line 952
    .line 953
    const/4 v6, 0x0

    .line 954
    goto/16 :goto_c

    .line 955
    .line 956
    :cond_16
    add-int/lit8 v7, v7, 0x1

    .line 957
    .line 958
    const/4 v6, 0x0

    .line 959
    goto/16 :goto_b

    .line 960
    .line 961
    :cond_17
    invoke-virtual {v1}, Lqfe;->a()Lcom/google/android/libraries/inputmethod/metadata/KeyMappingDef;

    .line 962
    .line 963
    .line 964
    move-result-object v5

    .line 965
    return-object v5

    .line 966
    :pswitch_6
    sget-object v1, Lpfp;->a:Lxhg;

    .line 967
    .line 968
    iget-object v1, v0, Lkfv;->b:Ljava/lang/Object;

    .line 969
    .line 970
    iget-object v0, v0, Lkfv;->a:Ljava/lang/Object;

    .line 971
    .line 972
    check-cast v1, Landroid/view/inputmethod/ExtractedTextRequest;

    .line 973
    .line 974
    const/4 v2, 0x0

    .line 975
    invoke-static {v0, v1, v2}, Lpfu;->a(Landroid/view/inputmethod/InputConnection;Landroid/view/inputmethod/ExtractedTextRequest;I)Landroid/view/inputmethod/ExtractedText;

    .line 976
    .line 977
    .line 978
    move-result-object v5

    .line 979
    return-object v5

    .line 980
    :pswitch_7
    iget-object v1, v0, Lkfv;->a:Ljava/lang/Object;

    .line 981
    .line 982
    iget-object v0, v0, Lkfv;->b:Ljava/lang/Object;

    .line 983
    .line 984
    check-cast v0, Lpaq;

    .line 985
    .line 986
    iget-object v0, v0, Lpaq;->a:Lpac;

    .line 987
    .line 988
    check-cast v1, Lpgc;

    .line 989
    .line 990
    invoke-interface {v0, v1}, Lpac;->P(Lpgc;)Lpfg;

    .line 991
    .line 992
    .line 993
    move-result-object v5

    .line 994
    return-object v5

    .line 995
    :pswitch_8
    sget-object v1, Lojf;->a:Ljava/util/regex/Pattern;

    .line 996
    .line 997
    new-instance v1, Lwys;

    .line 998
    .line 999
    invoke-direct {v1, v2}, Lwym;-><init>(I)V

    .line 1000
    .line 1001
    .line 1002
    iget-object v4, v0, Lkfv;->a:Ljava/lang/Object;

    .line 1003
    .line 1004
    check-cast v4, [Ljava/lang/String;

    .line 1005
    .line 1006
    array-length v5, v4

    .line 1007
    const/4 v6, 0x0

    .line 1008
    :goto_16
    if-ge v6, v5, :cond_1e

    .line 1009
    .line 1010
    aget-object v7, v4, v6

    .line 1011
    .line 1012
    invoke-virtual {v7}, Ljava/lang/String;->hashCode()I

    .line 1013
    .line 1014
    .line 1015
    move-result v8

    .line 1016
    sparse-switch v8, :sswitch_data_1

    .line 1017
    .line 1018
    .line 1019
    goto :goto_17

    .line 1020
    :sswitch_6
    const-string v8, "phone"

    .line 1021
    .line 1022
    invoke-virtual {v7, v8}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 1023
    .line 1024
    .line 1025
    move-result v8

    .line 1026
    if-eqz v8, :cond_18

    .line 1027
    .line 1028
    sget-object v8, Lojf;->a:Ljava/util/regex/Pattern;

    .line 1029
    .line 1030
    goto :goto_18

    .line 1031
    :sswitch_7
    const-string v8, "email"

    .line 1032
    .line 1033
    invoke-virtual {v7, v8}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 1034
    .line 1035
    .line 1036
    move-result v8

    .line 1037
    if-eqz v8, :cond_18

    .line 1038
    .line 1039
    sget-object v8, Lbmu;->f:Ljava/util/regex/Pattern;

    .line 1040
    .line 1041
    goto :goto_18

    .line 1042
    :sswitch_8
    const-string v8, "url"

    .line 1043
    .line 1044
    invoke-virtual {v7, v8}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 1045
    .line 1046
    .line 1047
    move-result v8

    .line 1048
    if-eqz v8, :cond_18

    .line 1049
    .line 1050
    sget-object v8, Lbmu;->c:Ljava/util/regex/Pattern;

    .line 1051
    .line 1052
    goto :goto_18

    .line 1053
    :sswitch_9
    const-string v8, "number"

    .line 1054
    .line 1055
    invoke-virtual {v7, v8}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 1056
    .line 1057
    .line 1058
    move-result v8

    .line 1059
    if-eqz v8, :cond_18

    .line 1060
    .line 1061
    sget-object v8, Lojf;->b:Ljava/util/regex/Pattern;

    .line 1062
    .line 1063
    goto :goto_18

    .line 1064
    :cond_18
    :goto_17
    const/4 v8, 0x0

    .line 1065
    :goto_18
    if-nez v8, :cond_19

    .line 1066
    .line 1067
    sget-object v7, Lxed;->a:Lwyx;

    .line 1068
    .line 1069
    goto :goto_1b

    .line 1070
    :cond_19
    iget-object v9, v0, Lkfv;->b:Ljava/lang/Object;

    .line 1071
    .line 1072
    new-instance v10, Lwys;

    .line 1073
    .line 1074
    invoke-direct {v10, v2}, Lwym;-><init>(I)V

    .line 1075
    .line 1076
    .line 1077
    invoke-static {v7}, Lkwf;->F(Ljava/lang/String;)I

    .line 1078
    .line 1079
    .line 1080
    move-result v7

    .line 1081
    if-ne v7, v3, :cond_1b

    .line 1082
    .line 1083
    invoke-virtual {v8, v9}, Ljava/util/regex/Pattern;->matcher(Ljava/lang/CharSequence;)Ljava/util/regex/Matcher;

    .line 1084
    .line 1085
    .line 1086
    move-result-object v7

    .line 1087
    :goto_19
    invoke-virtual {v7}, Ljava/util/regex/Matcher;->find()Z

    .line 1088
    .line 1089
    .line 1090
    move-result v8

    .line 1091
    if-eqz v8, :cond_1d

    .line 1092
    .line 1093
    const/4 v8, 0x0

    .line 1094
    invoke-virtual {v7, v8}, Ljava/util/regex/Matcher;->group(I)Ljava/lang/String;

    .line 1095
    .line 1096
    .line 1097
    move-result-object v9

    .line 1098
    invoke-static {v9}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 1099
    .line 1100
    .line 1101
    move-result v8

    .line 1102
    if-nez v8, :cond_1a

    .line 1103
    .line 1104
    invoke-virtual {v7}, Ljava/util/regex/Matcher;->start()I

    .line 1105
    .line 1106
    .line 1107
    move-result v8

    .line 1108
    invoke-static {v9, v3, v8}, Lojf;->a(Ljava/lang/String;II)Loje;

    .line 1109
    .line 1110
    .line 1111
    move-result-object v8

    .line 1112
    invoke-virtual {v10, v8}, Lwys;->h(Ljava/lang/Object;)V

    .line 1113
    .line 1114
    .line 1115
    :cond_1a
    goto :goto_19

    .line 1116
    :cond_1b
    sget-object v11, Lojf;->c:Ljava/util/regex/Pattern;

    .line 1117
    .line 1118
    check-cast v9, Ljava/lang/String;

    .line 1119
    .line 1120
    const-string v12, "\n"

    .line 1121
    .line 1122
    invoke-virtual {v9, v12}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 1123
    .line 1124
    .line 1125
    move-result-object v12

    .line 1126
    invoke-virtual {v11, v12}, Ljava/util/regex/Pattern;->matcher(Ljava/lang/CharSequence;)Ljava/util/regex/Matcher;

    .line 1127
    .line 1128
    .line 1129
    move-result-object v11

    .line 1130
    const/4 v12, 0x0

    .line 1131
    :goto_1a
    invoke-virtual {v11}, Ljava/util/regex/Matcher;->find()Z

    .line 1132
    .line 1133
    .line 1134
    move-result v13

    .line 1135
    if-eqz v13, :cond_1d

    .line 1136
    .line 1137
    invoke-virtual {v11}, Ljava/util/regex/Matcher;->start()I

    .line 1138
    .line 1139
    .line 1140
    move-result v13

    .line 1141
    invoke-virtual {v9, v12, v13}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 1142
    .line 1143
    .line 1144
    move-result-object v13

    .line 1145
    invoke-static {v13}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 1146
    .line 1147
    .line 1148
    move-result v14

    .line 1149
    if-nez v14, :cond_1c

    .line 1150
    .line 1151
    invoke-virtual {v8, v13}, Ljava/util/regex/Pattern;->matcher(Ljava/lang/CharSequence;)Ljava/util/regex/Matcher;

    .line 1152
    .line 1153
    .line 1154
    move-result-object v14

    .line 1155
    invoke-virtual {v14}, Ljava/util/regex/Matcher;->matches()Z

    .line 1156
    .line 1157
    .line 1158
    move-result v14

    .line 1159
    if-eqz v14, :cond_1c

    .line 1160
    .line 1161
    invoke-static {v13, v7, v12}, Lojf;->a(Ljava/lang/String;II)Loje;

    .line 1162
    .line 1163
    .line 1164
    move-result-object v12

    .line 1165
    invoke-virtual {v10, v12}, Lwys;->h(Ljava/lang/Object;)V

    .line 1166
    .line 1167
    .line 1168
    :cond_1c
    invoke-virtual {v11}, Ljava/util/regex/Matcher;->end()I

    .line 1169
    .line 1170
    .line 1171
    move-result v12

    .line 1172
    goto :goto_1a

    .line 1173
    :cond_1d
    invoke-virtual {v10}, Lwys;->g()Lwyx;

    .line 1174
    .line 1175
    .line 1176
    move-result-object v7

    .line 1177
    :goto_1b
    invoke-virtual {v1, v7}, Lwys;->j(Ljava/lang/Iterable;)V

    .line 1178
    .line 1179
    .line 1180
    add-int/lit8 v6, v6, 0x1

    .line 1181
    .line 1182
    goto/16 :goto_16

    .line 1183
    .line 1184
    :cond_1e
    invoke-virtual {v1}, Lwys;->g()Lwyx;

    .line 1185
    .line 1186
    .line 1187
    move-result-object v5

    .line 1188
    return-object v5

    .line 1189
    :pswitch_9
    iget-object v1, v0, Lkfv;->b:Ljava/lang/Object;

    .line 1190
    .line 1191
    move-object v2, v1

    .line 1192
    check-cast v2, Lodw;

    .line 1193
    .line 1194
    iget-object v2, v2, Lodw;->e:Ljava/lang/Object;

    .line 1195
    .line 1196
    iget-object v0, v0, Lkfv;->a:Ljava/lang/Object;

    .line 1197
    .line 1198
    monitor-enter v2

    .line 1199
    :try_start_0
    sget-object v3, Lodw;->b:Lskp;

    .line 1200
    .line 1201
    check-cast v1, Lodw;

    .line 1202
    .line 1203
    invoke-virtual {v1}, Lodw;->a()Ljava/io/File;

    .line 1204
    .line 1205
    .line 1206
    move-result-object v1

    .line 1207
    invoke-virtual {v3, v1, v0}, Lskp;->k(Ljava/io/File;Laayi;)Z

    .line 1208
    .line 1209
    .line 1210
    move-result v0

    .line 1211
    monitor-exit v2
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 1212
    if-nez v0, :cond_1f

    .line 1213
    .line 1214
    new-instance v0, Ljava/io/IOException;

    .line 1215
    .line 1216
    const-string v1, "Failed to write sticky preferences to disk"

    .line 1217
    .line 1218
    invoke-direct {v0, v1}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 1219
    .line 1220
    .line 1221
    throw v0

    .line 1222
    :goto_1c
    :try_start_1
    monitor-exit v2
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 1223
    throw v0

    .line 1224
    :catchall_0
    move-exception v0

    .line 1225
    goto :goto_1c

    .line 1226
    :pswitch_a
    iget-object v1, v0, Lkfv;->a:Ljava/lang/Object;

    .line 1227
    .line 1228
    sget-object v2, Lobw;->a:Lj$/time/Duration;

    .line 1229
    .line 1230
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 1231
    .line 1232
    .line 1233
    new-instance v2, Ljava/lang/StringBuilder;

    .line 1234
    .line 1235
    invoke-direct {v2}, Ljava/lang/StringBuilder;-><init>()V

    .line 1236
    .line 1237
    .line 1238
    new-instance v3, Landroid/util/StringBuilderPrinter;

    .line 1239
    .line 1240
    invoke-direct {v3, v2}, Landroid/util/StringBuilderPrinter;-><init>(Ljava/lang/StringBuilder;)V

    .line 1241
    .line 1242
    .line 1243
    new-instance v4, Lobv;

    .line 1244
    .line 1245
    invoke-direct {v4, v2}, Lobv;-><init>(Ljava/lang/StringBuilder;)V

    .line 1246
    .line 1247
    .line 1248
    new-instance v5, Loca;

    .line 1249
    .line 1250
    invoke-direct {v5, v4}, Loca;-><init>(Landroid/util/Printer;)V

    .line 1251
    .line 1252
    .line 1253
    iget-object v0, v0, Lkfv;->b:Ljava/lang/Object;

    .line 1254
    .line 1255
    check-cast v0, Loby;

    .line 1256
    .line 1257
    invoke-static {v0, v3, v5, v1}, Lobx;->d(Loby;Landroid/util/Printer;Landroid/util/Printer;Lobz;)Z

    .line 1258
    .line 1259
    .line 1260
    move-result v0

    .line 1261
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1262
    .line 1263
    .line 1264
    new-instance v5, Lobt;

    .line 1265
    .line 1266
    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 1267
    .line 1268
    .line 1269
    move-result-object v1

    .line 1270
    invoke-direct {v5, v1, v0}, Lobt;-><init>(Ljava/lang/String;Z)V

    .line 1271
    .line 1272
    .line 1273
    return-object v5

    .line 1274
    :pswitch_b
    new-instance v1, Lvny;

    .line 1275
    .line 1276
    invoke-direct {v1}, Lvny;-><init>()V

    .line 1277
    .line 1278
    .line 1279
    iget-object v2, v0, Lkfv;->a:Ljava/lang/Object;

    .line 1280
    .line 1281
    check-cast v2, Lnul;

    .line 1282
    .line 1283
    iget-object v2, v2, Lnul;->i:Lqbu;

    .line 1284
    .line 1285
    iget-object v0, v0, Lkfv;->b:Ljava/lang/Object;

    .line 1286
    .line 1287
    check-cast v0, Landroid/net/Uri;

    .line 1288
    .line 1289
    invoke-virtual {v2, v0, v1}, Lqbu;->c(Landroid/net/Uri;Lvmj;)Ljava/lang/Object;

    .line 1290
    .line 1291
    .line 1292
    move-result-object v0

    .line 1293
    move-object v5, v0

    .line 1294
    check-cast v5, Ljava/io/InputStream;

    .line 1295
    .line 1296
    return-object v5

    .line 1297
    :pswitch_c
    iget-object v1, v0, Lkfv;->a:Ljava/lang/Object;

    .line 1298
    .line 1299
    iget-object v0, v0, Lkfv;->b:Ljava/lang/Object;

    .line 1300
    .line 1301
    check-cast v0, Lnoa;

    .line 1302
    .line 1303
    check-cast v1, Lnod;

    .line 1304
    .line 1305
    invoke-virtual {v0, v1}, Lnoa;->f(Lnod;)V

    .line 1306
    .line 1307
    .line 1308
    goto :goto_1d

    .line 1309
    :pswitch_d
    iget-object v1, v0, Lkfv;->a:Ljava/lang/Object;

    .line 1310
    .line 1311
    check-cast v1, Lmyu;

    .line 1312
    .line 1313
    const/4 v2, 0x0

    .line 1314
    iput-object v2, v1, Lmyu;->r:Lycb;

    .line 1315
    .line 1316
    iget-object v1, v1, Lmyu;->s:Lnrb;

    .line 1317
    .line 1318
    iget-object v1, v1, Lnrb;->a:Ljava/lang/Object;

    .line 1319
    .line 1320
    move-object v2, v1

    .line 1321
    check-cast v2, Lnki;

    .line 1322
    .line 1323
    iget-object v3, v2, Lnki;->b:Ljava/lang/Object;

    .line 1324
    .line 1325
    check-cast v3, Lmyf;

    .line 1326
    .line 1327
    iget-object v4, v3, Lmyf;->j:Lmuo;

    .line 1328
    .line 1329
    if-eqz v4, :cond_1f

    .line 1330
    .line 1331
    iget-object v0, v0, Lkfv;->b:Ljava/lang/Object;

    .line 1332
    .line 1333
    new-instance v5, Llxj;

    .line 1334
    .line 1335
    check-cast v0, Lmyt;

    .line 1336
    .line 1337
    iget-object v0, v0, Lmyt;->a:Ljava/lang/String;

    .line 1338
    .line 1339
    const/16 v6, 0xd

    .line 1340
    .line 1341
    invoke-direct {v5, v1, v0, v6}, Llxj;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 1342
    .line 1343
    .line 1344
    invoke-interface {v4, v0, v5}, Lmuo;->g(Ljava/lang/String;Ljava/lang/Runnable;)Z

    .line 1345
    .line 1346
    .line 1347
    move-result v1

    .line 1348
    if-eqz v1, :cond_1f

    .line 1349
    .line 1350
    iget-object v1, v2, Lnki;->a:Landroid/content/Context;

    .line 1351
    .line 1352
    const v2, 0x7f1404a7

    .line 1353
    .line 1354
    .line 1355
    invoke-virtual {v1, v2}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 1356
    .line 1357
    .line 1358
    move-result-object v1

    .line 1359
    invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 1360
    .line 1361
    .line 1362
    move-result v0

    .line 1363
    if-eqz v0, :cond_1f

    .line 1364
    .line 1365
    invoke-virtual {v3}, Lmyf;->u()Lmye;

    .line 1366
    .line 1367
    .line 1368
    move-result-object v0

    .line 1369
    const v1, -0x9c4c

    .line 1370
    .line 1371
    .line 1372
    const/4 v2, 0x0

    .line 1373
    invoke-static {v1, v2}, Lojj;->e(ILjava/lang/Object;)Lojj;

    .line 1374
    .line 1375
    .line 1376
    move-result-object v1

    .line 1377
    invoke-interface {v0, v1}, Lmye;->l(Lojj;)V

    .line 1378
    .line 1379
    .line 1380
    goto :goto_1d

    .line 1381
    :pswitch_e
    iget-object v1, v0, Lkfv;->b:Ljava/lang/Object;

    .line 1382
    .line 1383
    iget-object v0, v0, Lkfv;->a:Ljava/lang/Object;

    .line 1384
    .line 1385
    check-cast v1, Landroid/content/BroadcastReceiver$PendingResult;

    .line 1386
    .line 1387
    invoke-static {v0, v1}, Lcom/google/android/libraries/appdoctor/AppDoctorReceiver;->a(Lycb;Landroid/content/BroadcastReceiver$PendingResult;)V

    .line 1388
    .line 1389
    .line 1390
    :cond_1f
    :goto_1d
    const/4 v5, 0x0

    .line 1391
    return-object v5

    .line 1392
    :pswitch_f
    iget-object v1, v0, Lkfv;->b:Ljava/lang/Object;

    .line 1393
    .line 1394
    check-cast v1, Llbn;

    .line 1395
    .line 1396
    invoke-virtual {v1}, Llbn;->e()Ljava/net/URLConnection;

    .line 1397
    .line 1398
    .line 1399
    move-result-object v1

    .line 1400
    iget-object v0, v0, Lkfv;->a:Ljava/lang/Object;

    .line 1401
    .line 1402
    if-eqz v1, :cond_23

    .line 1403
    .line 1404
    :try_start_2
    invoke-virtual {v1}, Ljava/net/URLConnection;->getInputStream()Ljava/io/InputStream;

    .line 1405
    .line 1406
    .line 1407
    move-result-object v2

    .line 1408
    invoke-static {v2}, Ljava/nio/channels/Channels;->newChannel(Ljava/io/InputStream;)Ljava/nio/channels/ReadableByteChannel;

    .line 1409
    .line 1410
    .line 1411
    move-result-object v2
    :try_end_2
    .catch Ljava/io/IOException; {:try_start_2 .. :try_end_2} :catch_0
    .catchall {:try_start_2 .. :try_end_2} :catchall_3

    .line 1412
    const/high16 v3, 0x80000

    .line 1413
    .line 1414
    :try_start_3
    invoke-static {v3}, Ljava/nio/ByteBuffer;->allocateDirect(I)Ljava/nio/ByteBuffer;

    .line 1415
    .line 1416
    .line 1417
    move-result-object v3

    .line 1418
    const-wide/16 v4, 0x0

    .line 1419
    .line 1420
    :goto_1e
    invoke-interface {v2, v3}, Ljava/nio/channels/ReadableByteChannel;->read(Ljava/nio/ByteBuffer;)I

    .line 1421
    .line 1422
    .line 1423
    move-result v6

    .line 1424
    const/4 v7, -0x1

    .line 1425
    if-eq v6, v7, :cond_20

    .line 1426
    .line 1427
    invoke-static {}, Llbo;->d()V

    .line 1428
    .line 1429
    .line 1430
    invoke-virtual {v3}, Ljava/nio/ByteBuffer;->flip()Ljava/nio/Buffer;

    .line 1431
    .line 1432
    .line 1433
    invoke-static {v3, v0}, Lkvl;->e(Ljava/nio/ByteBuffer;Ljava/nio/channels/WritableByteChannel;)J

    .line 1434
    .line 1435
    .line 1436
    move-result-wide v6

    .line 1437
    add-long/2addr v4, v6

    .line 1438
    invoke-virtual {v3}, Ljava/nio/ByteBuffer;->clear()Ljava/nio/Buffer;

    .line 1439
    .line 1440
    .line 1441
    invoke-static {}, Llbo;->d()V

    .line 1442
    .line 1443
    .line 1444
    goto :goto_1e

    .line 1445
    :cond_20
    invoke-static {v4, v5}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 1446
    .line 1447
    .line 1448
    move-result-object v5
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 1449
    if-eqz v2, :cond_21

    .line 1450
    .line 1451
    :try_start_4
    invoke-interface {v2}, Ljava/nio/channels/ReadableByteChannel;->close()V
    :try_end_4
    .catch Ljava/io/IOException; {:try_start_4 .. :try_end_4} :catch_0
    .catchall {:try_start_4 .. :try_end_4} :catchall_3

    .line 1452
    .line 1453
    .line 1454
    :cond_21
    invoke-static {v1}, Llbo;->c(Ljava/net/URLConnection;)V

    .line 1455
    .line 1456
    .line 1457
    return-object v5

    .line 1458
    :catchall_1
    move-exception v0

    .line 1459
    move-object v3, v0

    .line 1460
    if-eqz v2, :cond_22

    .line 1461
    .line 1462
    :try_start_5
    invoke-interface {v2}, Ljava/nio/channels/ReadableByteChannel;->close()V
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_2

    .line 1463
    .line 1464
    .line 1465
    goto :goto_1f

    .line 1466
    :catchall_2
    move-exception v0

    .line 1467
    :try_start_6
    invoke-virtual {v3, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 1468
    .line 1469
    .line 1470
    :cond_22
    :goto_1f
    throw v3
    :try_end_6
    .catch Ljava/io/IOException; {:try_start_6 .. :try_end_6} :catch_0
    .catchall {:try_start_6 .. :try_end_6} :catchall_3

    .line 1471
    :catch_0
    move-exception v0

    .line 1472
    :try_start_7
    new-instance v2, Llbp;

    .line 1473
    .line 1474
    invoke-direct {v2, v0}, Llbp;-><init>(Ljava/lang/Throwable;)V

    .line 1475
    .line 1476
    .line 1477
    throw v2
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_3

    .line 1478
    :catchall_3
    move-exception v0

    .line 1479
    invoke-static {v1}, Llbo;->c(Ljava/net/URLConnection;)V

    .line 1480
    .line 1481
    .line 1482
    throw v0

    .line 1483
    :cond_23
    new-instance v0, Llbp;

    .line 1484
    .line 1485
    const-string v1, "URLConnection already closed"

    .line 1486
    .line 1487
    invoke-direct {v0, v1}, Llbp;-><init>(Ljava/lang/String;)V

    .line 1488
    .line 1489
    .line 1490
    throw v0

    .line 1491
    :pswitch_10
    iget-object v1, v0, Lkfv;->a:Ljava/lang/Object;

    .line 1492
    .line 1493
    iget-object v0, v0, Lkfv;->b:Ljava/lang/Object;

    .line 1494
    .line 1495
    check-cast v0, Lkrr;

    .line 1496
    .line 1497
    check-cast v1, Lojj;

    .line 1498
    .line 1499
    invoke-virtual {v0, v1}, Lkrr;->p(Lojj;)Z

    .line 1500
    .line 1501
    .line 1502
    move-result v0

    .line 1503
    invoke-static {v0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 1504
    .line 1505
    .line 1506
    move-result-object v5

    .line 1507
    return-object v5

    .line 1508
    :pswitch_11
    move/from16 v17, v4

    .line 1509
    .line 1510
    iget-object v1, v0, Lkfv;->b:Ljava/lang/Object;

    .line 1511
    .line 1512
    check-cast v1, Lnyp;

    .line 1513
    .line 1514
    iget-object v2, v1, Lnyp;->a:Ljava/lang/Object;

    .line 1515
    .line 1516
    check-cast v2, Landroid/content/Context;

    .line 1517
    .line 1518
    invoke-static {v2}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 1519
    .line 1520
    .line 1521
    move-result-object v4

    .line 1522
    const v5, 0x7f1408f4

    .line 1523
    .line 1524
    .line 1525
    const-string v6, ""

    .line 1526
    .line 1527
    invoke-virtual {v4, v5, v6}, Lcgm;->o(ILjava/lang/String;)Ljava/lang/String;

    .line 1528
    .line 1529
    .line 1530
    move-result-object v4

    .line 1531
    invoke-static {v2, v4}, Lgfg;->b(Landroid/content/Context;Ljava/lang/String;)Ljava/util/List;

    .line 1532
    .line 1533
    .line 1534
    move-result-object v2

    .line 1535
    invoke-interface {v2}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 1536
    .line 1537
    .line 1538
    move-result-object v2

    .line 1539
    move/from16 v12, v17

    .line 1540
    .line 1541
    :goto_20
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 1542
    .line 1543
    .line 1544
    move-result v4

    .line 1545
    if-eqz v4, :cond_25

    .line 1546
    .line 1547
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 1548
    .line 1549
    .line 1550
    move-result-object v4

    .line 1551
    check-cast v4, Lzin;

    .line 1552
    .line 1553
    if-eqz v12, :cond_24

    .line 1554
    .line 1555
    new-instance v5, Lgbs;

    .line 1556
    .line 1557
    invoke-direct {v5}, Ljava/lang/Object;-><init>()V

    .line 1558
    .line 1559
    .line 1560
    iget-object v6, v1, Lnyp;->b:Ljava/lang/Object;

    .line 1561
    .line 1562
    check-cast v6, Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;

    .line 1563
    .line 1564
    invoke-virtual {v5, v6, v4}, Lgbt;->b(Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;Lzin;)Z

    .line 1565
    .line 1566
    .line 1567
    move-result v4

    .line 1568
    if-eqz v4, :cond_24

    .line 1569
    .line 1570
    move/from16 v12, v17

    .line 1571
    .line 1572
    goto :goto_21

    .line 1573
    :cond_24
    const/4 v12, 0x0

    .line 1574
    :goto_21
    goto :goto_20

    .line 1575
    :cond_25
    if-eqz v12, :cond_2f

    .line 1576
    .line 1577
    iget-object v0, v0, Lkfv;->a:Ljava/lang/Object;

    .line 1578
    .line 1579
    new-instance v1, Ljava/util/HashMap;

    .line 1580
    .line 1581
    invoke-direct {v1}, Ljava/util/HashMap;-><init>()V

    .line 1582
    .line 1583
    .line 1584
    check-cast v0, Lkps;

    .line 1585
    .line 1586
    iget-object v0, v0, Lkps;->a:Landroid/content/Context;

    .line 1587
    .line 1588
    invoke-static {v0}, Lpiq;->F(Landroid/content/Context;)Lpiq;

    .line 1589
    .line 1590
    .line 1591
    invoke-static {}, Lphn;->a()Lwyx;

    .line 1592
    .line 1593
    .line 1594
    move-result-object v2

    .line 1595
    invoke-interface {v2}, Ljava/util/List;->size()I

    .line 1596
    .line 1597
    .line 1598
    move-result v4

    .line 1599
    const/4 v5, 0x0

    .line 1600
    :goto_22
    if-ge v5, v4, :cond_2a

    .line 1601
    .line 1602
    invoke-interface {v2, v5}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 1603
    .line 1604
    .line 1605
    move-result-object v6

    .line 1606
    check-cast v6, Lpho;

    .line 1607
    .line 1608
    invoke-interface {v6}, Lpho;->i()Lskw;

    .line 1609
    .line 1610
    .line 1611
    move-result-object v6

    .line 1612
    invoke-virtual {v6}, Lskw;->t()Ljava/util/Locale;

    .line 1613
    .line 1614
    .line 1615
    move-result-object v6

    .line 1616
    invoke-virtual {v6}, Ljava/util/Locale;->toString()Ljava/lang/String;

    .line 1617
    .line 1618
    .line 1619
    move-result-object v6

    .line 1620
    const-string v7, "zh_CN"

    .line 1621
    .line 1622
    invoke-static {v6, v7}, Landroid/text/TextUtils;->equals(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 1623
    .line 1624
    .line 1625
    move-result v7

    .line 1626
    if-eqz v7, :cond_26

    .line 1627
    .line 1628
    invoke-static {v0}, Liyi;->n(Landroid/content/Context;)Liyi;

    .line 1629
    .line 1630
    .line 1631
    move-result-object v6

    .line 1632
    invoke-static {v6, v1}, Lkvl;->y(Lhkn;Ljava/util/Map;)V

    .line 1633
    .line 1634
    .line 1635
    goto :goto_23

    .line 1636
    :cond_26
    const-string v7, "zh_HK"

    .line 1637
    .line 1638
    invoke-static {v6, v7}, Landroid/text/TextUtils;->equals(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 1639
    .line 1640
    .line 1641
    move-result v7

    .line 1642
    if-eqz v7, :cond_27

    .line 1643
    .line 1644
    const/4 v7, 0x0

    .line 1645
    invoke-static {v0, v7}, Lfps;->a(Landroid/content/Context;Ljava/lang/String;)Lfps;

    .line 1646
    .line 1647
    .line 1648
    move-result-object v6

    .line 1649
    invoke-static {v6, v1}, Lkvl;->y(Lhkn;Ljava/util/Map;)V

    .line 1650
    .line 1651
    .line 1652
    goto :goto_23

    .line 1653
    :cond_27
    const-string v8, "zh_TW"

    .line 1654
    .line 1655
    invoke-static {v6, v8}, Landroid/text/TextUtils;->equals(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 1656
    .line 1657
    .line 1658
    move-result v8

    .line 1659
    if-eqz v8, :cond_28

    .line 1660
    .line 1661
    invoke-static {v0}, Lkvd;->n(Landroid/content/Context;)Lkvd;

    .line 1662
    .line 1663
    .line 1664
    move-result-object v6

    .line 1665
    invoke-static {v6, v1}, Lkvl;->y(Lhkn;Ljava/util/Map;)V

    .line 1666
    .line 1667
    .line 1668
    goto :goto_23

    .line 1669
    :cond_28
    const-string v8, "ko_KR"

    .line 1670
    .line 1671
    invoke-static {v6, v8}, Landroid/text/TextUtils;->equals(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 1672
    .line 1673
    .line 1674
    move-result v6

    .line 1675
    if-eqz v6, :cond_29

    .line 1676
    .line 1677
    invoke-static {v0}, Lifg;->n(Landroid/content/Context;)Lifg;

    .line 1678
    .line 1679
    .line 1680
    move-result-object v6

    .line 1681
    invoke-static {v6, v1}, Lkvl;->y(Lhkn;Ljava/util/Map;)V

    .line 1682
    .line 1683
    .line 1684
    :cond_29
    :goto_23
    add-int/lit8 v5, v5, 0x1

    .line 1685
    .line 1686
    goto :goto_22

    .line 1687
    :cond_2a
    invoke-interface {v1}, Ljava/util/Map;->size()I

    .line 1688
    .line 1689
    .line 1690
    move-result v2

    .line 1691
    new-array v4, v2, [Lhkn;

    .line 1692
    .line 1693
    invoke-interface {v1}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 1694
    .line 1695
    .line 1696
    move-result-object v1

    .line 1697
    invoke-interface {v1}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 1698
    .line 1699
    .line 1700
    move-result-object v1

    .line 1701
    const/4 v5, 0x0

    .line 1702
    :goto_24
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 1703
    .line 1704
    .line 1705
    move-result v6

    .line 1706
    if-eqz v6, :cond_2b

    .line 1707
    .line 1708
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 1709
    .line 1710
    .line 1711
    move-result-object v6

    .line 1712
    check-cast v6, Ljava/util/Map$Entry;

    .line 1713
    .line 1714
    invoke-interface {v6}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 1715
    .line 1716
    .line 1717
    move-result-object v6

    .line 1718
    check-cast v6, Lhkn;

    .line 1719
    .line 1720
    aput-object v6, v4, v5

    .line 1721
    .line 1722
    add-int/lit8 v5, v5, 0x1

    .line 1723
    .line 1724
    goto :goto_24

    .line 1725
    :cond_2b
    if-eqz v2, :cond_2e

    .line 1726
    .line 1727
    const/4 v6, 0x0

    .line 1728
    :goto_25
    if-ge v6, v2, :cond_2e

    .line 1729
    .line 1730
    aget-object v1, v4, v6

    .line 1731
    .line 1732
    invoke-virtual {v1, v3}, Lhkn;->I(I)Ljava/lang/String;

    .line 1733
    .line 1734
    .line 1735
    move-result-object v5

    .line 1736
    invoke-static {v5}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 1737
    .line 1738
    .line 1739
    move-result v7

    .line 1740
    if-nez v7, :cond_2d

    .line 1741
    .line 1742
    new-instance v7, Lhks;

    .line 1743
    .line 1744
    invoke-virtual {v1, v3, v5}, Lhkn;->P(ILjava/lang/String;)Lcom/google/android/apps/inputmethod/libs/hmm/MutableDictionaryAccessorImpl;

    .line 1745
    .line 1746
    .line 1747
    move-result-object v8

    .line 1748
    invoke-direct {v7, v1, v3, v8}, Lhks;-><init>(Lhkn;ILcom/google/android/apps/inputmethod/libs/hmm/MutableDictionaryAccessorImpl;)V

    .line 1749
    .line 1750
    .line 1751
    :try_start_8
    invoke-virtual {v7}, Lhks;->a()Z

    .line 1752
    .line 1753
    .line 1754
    move-result v8

    .line 1755
    if-eqz v8, :cond_2c

    .line 1756
    .line 1757
    invoke-virtual {v7}, Lhks;->b()Z

    .line 1758
    .line 1759
    .line 1760
    move-result v8

    .line 1761
    if-eqz v8, :cond_2c

    .line 1762
    .line 1763
    invoke-virtual {v1, v3}, Lhkn;->J(I)V
    :try_end_8
    .catchall {:try_start_8 .. :try_end_8} :catchall_4

    .line 1764
    .line 1765
    .line 1766
    invoke-virtual {v7}, Lhks;->close()V

    .line 1767
    .line 1768
    .line 1769
    goto :goto_26

    .line 1770
    :cond_2c
    invoke-virtual {v7}, Lhks;->close()V

    .line 1771
    .line 1772
    .line 1773
    new-instance v1, Ljava/io/File;

    .line 1774
    .line 1775
    invoke-virtual {v0}, Landroid/content/Context;->getFilesDir()Ljava/io/File;

    .line 1776
    .line 1777
    .line 1778
    move-result-object v7

    .line 1779
    invoke-direct {v1, v7, v5}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 1780
    .line 1781
    .line 1782
    invoke-virtual {v1}, Ljava/io/File;->delete()Z

    .line 1783
    .line 1784
    .line 1785
    :cond_2d
    :goto_26
    add-int/lit8 v6, v6, 0x1

    .line 1786
    .line 1787
    goto :goto_25

    .line 1788
    :catchall_4
    move-exception v0

    .line 1789
    move-object v1, v0

    .line 1790
    :try_start_9
    invoke-virtual {v7}, Lhks;->close()V
    :try_end_9
    .catchall {:try_start_9 .. :try_end_9} :catchall_5

    .line 1791
    .line 1792
    .line 1793
    goto :goto_27

    .line 1794
    :catchall_5
    move-exception v0

    .line 1795
    invoke-virtual {v1, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 1796
    .line 1797
    .line 1798
    :goto_27
    throw v1

    .line 1799
    :cond_2e
    move/from16 v4, v17

    .line 1800
    .line 1801
    goto :goto_28

    .line 1802
    :cond_2f
    const/4 v4, 0x0

    .line 1803
    :goto_28
    invoke-static {v4}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 1804
    .line 1805
    .line 1806
    move-result-object v5

    .line 1807
    return-object v5

    .line 1808
    :pswitch_12
    iget-object v1, v0, Lkfv;->b:Ljava/lang/Object;

    .line 1809
    .line 1810
    sget-object v2, Lket;->b:Lxhg;

    .line 1811
    .line 1812
    new-instance v5, Ljava/util/ArrayList;

    .line 1813
    .line 1814
    invoke-direct {v5}, Ljava/util/ArrayList;-><init>()V

    .line 1815
    .line 1816
    .line 1817
    invoke-static {v1}, Lxku;->as(Ljava/util/concurrent/Future;)Ljava/lang/Object;

    .line 1818
    .line 1819
    .line 1820
    move-result-object v1

    .line 1821
    check-cast v1, Lkew;

    .line 1822
    .line 1823
    if-eqz v1, :cond_30

    .line 1824
    .line 1825
    invoke-interface {v5, v1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 1826
    .line 1827
    .line 1828
    :cond_30
    iget-object v0, v0, Lkfv;->a:Ljava/lang/Object;

    .line 1829
    .line 1830
    invoke-static {v0}, Lxku;->as(Ljava/util/concurrent/Future;)Ljava/lang/Object;

    .line 1831
    .line 1832
    .line 1833
    move-result-object v0

    .line 1834
    check-cast v0, Ljava/util/List;

    .line 1835
    .line 1836
    if-eqz v0, :cond_34

    .line 1837
    .line 1838
    invoke-interface {v5, v0}, Ljava/util/List;->addAll(Ljava/util/Collection;)Z

    .line 1839
    .line 1840
    .line 1841
    return-object v5

    .line 1842
    :pswitch_13
    iget-object v1, v0, Lkfv;->a:Ljava/lang/Object;

    .line 1843
    .line 1844
    check-cast v1, Lkfw;

    .line 1845
    .line 1846
    iget-object v1, v1, Lkfw;->a:Lcom/google/android/apps/inputmethod/libs/theme/builder/ThemeBuilderActivity;

    .line 1847
    .line 1848
    invoke-virtual {v1}, Lcom/google/android/apps/inputmethod/libs/theme/builder/ThemeBuilderActivity;->C()Ljava/io/File;

    .line 1849
    .line 1850
    .line 1851
    move-result-object v5

    .line 1852
    invoke-virtual {v5}, Ljava/io/File;->getParentFile()Ljava/io/File;

    .line 1853
    .line 1854
    .line 1855
    move-result-object v1

    .line 1856
    iget-object v0, v0, Lkfv;->b:Ljava/lang/Object;

    .line 1857
    .line 1858
    if-eqz v1, :cond_31

    .line 1859
    .line 1860
    sget-object v2, Lskp;->b:Lskp;

    .line 1861
    .line 1862
    invoke-virtual {v2, v1}, Lskp;->g(Ljava/io/File;)Z

    .line 1863
    .line 1864
    .line 1865
    move-result v2

    .line 1866
    if-eqz v2, :cond_31

    .line 1867
    .line 1868
    sget-object v1, Lrvn;->a:Lxhg;

    .line 1869
    .line 1870
    new-instance v1, Ljava/io/BufferedOutputStream;

    .line 1871
    .line 1872
    new-instance v2, Ljava/io/FileOutputStream;

    .line 1873
    .line 1874
    invoke-direct {v2, v5}, Ljava/io/FileOutputStream;-><init>(Ljava/io/File;)V

    .line 1875
    .line 1876
    .line 1877
    invoke-direct {v1, v2}, Ljava/io/BufferedOutputStream;-><init>(Ljava/io/OutputStream;)V

    .line 1878
    .line 1879
    .line 1880
    :try_start_a
    check-cast v0, Landroid/graphics/Bitmap;

    .line 1881
    .line 1882
    invoke-static {v0, v1}, Lrvn;->e(Landroid/graphics/Bitmap;Ljava/io/OutputStream;)V
    :try_end_a
    .catchall {:try_start_a .. :try_end_a} :catchall_6

    .line 1883
    .line 1884
    .line 1885
    invoke-virtual {v1}, Ljava/io/OutputStream;->close()V

    .line 1886
    .line 1887
    .line 1888
    return-object v5

    .line 1889
    :catchall_6
    move-exception v0

    .line 1890
    move-object v2, v0

    .line 1891
    :try_start_b
    invoke-virtual {v1}, Ljava/io/OutputStream;->close()V
    :try_end_b
    .catchall {:try_start_b .. :try_end_b} :catchall_7

    .line 1892
    .line 1893
    .line 1894
    goto :goto_29

    .line 1895
    :catchall_7
    move-exception v0

    .line 1896
    invoke-virtual {v2, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 1897
    .line 1898
    .line 1899
    :goto_29
    throw v2

    .line 1900
    :cond_31
    new-instance v0, Ljava/io/IOException;

    .line 1901
    .line 1902
    invoke-static {v1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 1903
    .line 1904
    .line 1905
    move-result-object v1

    .line 1906
    invoke-static {v1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 1907
    .line 1908
    .line 1909
    move-result-object v1

    .line 1910
    const-string v2, "Failed to create a directory: "

    .line 1911
    .line 1912
    invoke-virtual {v2, v1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 1913
    .line 1914
    .line 1915
    move-result-object v1

    .line 1916
    invoke-direct {v0, v1}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 1917
    .line 1918
    .line 1919
    throw v0

    .line 1920
    :goto_2a
    :try_start_c
    new-instance v0, Ljava/io/File;

    .line 1921
    .line 1922
    move-object v3, v2

    .line 1923
    check-cast v3, Lvfu;

    .line 1924
    .line 1925
    iget-object v3, v3, Lvfu;->b:Lwsj;

    .line 1926
    .line 1927
    invoke-interface {v3}, Lwsj;->get()Ljava/lang/Object;

    .line 1928
    .line 1929
    .line 1930
    move-result-object v3

    .line 1931
    check-cast v3, Ljava/lang/String;

    .line 1932
    .line 1933
    invoke-direct {v0, v3}, Ljava/io/File;-><init>(Ljava/lang/String;)V

    .line 1934
    .line 1935
    .line 1936
    invoke-static {v0}, Lxku;->J(Ljava/io/File;)V

    .line 1937
    .line 1938
    .line 1939
    const-string v3, "snapshot"

    .line 1940
    .line 1941
    const-string v4, ".pb"

    .line 1942
    .line 1943
    invoke-virtual {v0}, Ljava/io/File;->getParentFile()Ljava/io/File;

    .line 1944
    .line 1945
    .line 1946
    move-result-object v5

    .line 1947
    invoke-static {v3, v4, v5}, Ljava/io/File;->createTempFile(Ljava/lang/String;Ljava/lang/String;Ljava/io/File;)Ljava/io/File;

    .line 1948
    .line 1949
    .line 1950
    move-result-object v3
    :try_end_c
    .catch Ljava/io/IOException; {:try_start_c .. :try_end_c} :catch_4
    .catch Ljava/lang/RuntimeException; {:try_start_c .. :try_end_c} :catch_3

    .line 1951
    :try_start_d
    new-instance v4, Ljava/io/FileOutputStream;

    .line 1952
    .line 1953
    invoke-direct {v4, v3}, Ljava/io/FileOutputStream;-><init>(Ljava/io/File;)V
    :try_end_d
    .catch Ljava/io/IOException; {:try_start_d .. :try_end_d} :catch_2
    .catch Ljava/lang/RuntimeException; {:try_start_d .. :try_end_d} :catch_1

    .line 1954
    .line 1955
    .line 1956
    :try_start_e
    check-cast v1, Laavp;

    .line 1957
    .line 1958
    invoke-virtual {v1, v4}, Laavp;->i(Ljava/io/OutputStream;)V

    .line 1959
    .line 1960
    .line 1961
    invoke-virtual {v4}, Ljava/io/FileOutputStream;->flush()V

    .line 1962
    .line 1963
    .line 1964
    invoke-virtual {v4}, Ljava/io/FileOutputStream;->getFD()Ljava/io/FileDescriptor;

    .line 1965
    .line 1966
    .line 1967
    move-result-object v1

    .line 1968
    invoke-virtual {v1}, Ljava/io/FileDescriptor;->sync()V
    :try_end_e
    .catchall {:try_start_e .. :try_end_e} :catchall_8

    .line 1969
    .line 1970
    .line 1971
    :try_start_f
    invoke-virtual {v4}, Ljava/io/FileOutputStream;->close()V

    .line 1972
    .line 1973
    .line 1974
    invoke-virtual {v3, v0}, Ljava/io/File;->renameTo(Ljava/io/File;)Z

    .line 1975
    .line 1976
    .line 1977
    move-result v1

    .line 1978
    if-nez v1, :cond_33

    .line 1979
    .line 1980
    new-instance v1, Ljava/io/IOException;

    .line 1981
    .line 1982
    invoke-static {v3}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 1983
    .line 1984
    .line 1985
    move-result-object v4

    .line 1986
    invoke-virtual {v0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 1987
    .line 1988
    .line 1989
    move-result-object v0

    .line 1990
    new-instance v5, Ljava/lang/StringBuilder;

    .line 1991
    .line 1992
    invoke-direct {v5}, Ljava/lang/StringBuilder;-><init>()V

    .line 1993
    .line 1994
    .line 1995
    invoke-virtual {v5, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 1996
    .line 1997
    .line 1998
    const-string v4, " could not be renamed to "

    .line 1999
    .line 2000
    invoke-virtual {v5, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 2001
    .line 2002
    .line 2003
    invoke-virtual {v5, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 2004
    .line 2005
    .line 2006
    invoke-virtual {v5}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 2007
    .line 2008
    .line 2009
    move-result-object v0

    .line 2010
    invoke-direct {v1, v0}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 2011
    .line 2012
    .line 2013
    throw v1
    :try_end_f
    .catch Ljava/io/IOException; {:try_start_f .. :try_end_f} :catch_2
    .catch Ljava/lang/RuntimeException; {:try_start_f .. :try_end_f} :catch_1

    .line 2014
    :catchall_8
    move-exception v0

    .line 2015
    move-object v1, v0

    .line 2016
    :try_start_10
    invoke-virtual {v4}, Ljava/io/FileOutputStream;->close()V
    :try_end_10
    .catchall {:try_start_10 .. :try_end_10} :catchall_9

    .line 2017
    .line 2018
    .line 2019
    goto :goto_2b

    .line 2020
    :catchall_9
    move-exception v0

    .line 2021
    :try_start_11
    invoke-virtual {v1, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 2022
    .line 2023
    .line 2024
    :goto_2b
    throw v1
    :try_end_11
    .catch Ljava/io/IOException; {:try_start_11 .. :try_end_11} :catch_2
    .catch Ljava/lang/RuntimeException; {:try_start_11 .. :try_end_11} :catch_1

    .line 2025
    :catch_1
    move-exception v0

    .line 2026
    goto :goto_2d

    .line 2027
    :catch_2
    move-exception v0

    .line 2028
    goto :goto_2d

    .line 2029
    :catch_3
    move-exception v0

    .line 2030
    goto :goto_2c

    .line 2031
    :catch_4
    move-exception v0

    .line 2032
    :goto_2c
    move-object v3, v7

    .line 2033
    :goto_2d
    move-object v1, v0

    .line 2034
    if-eqz v3, :cond_32

    .line 2035
    .line 2036
    :try_start_12
    invoke-virtual {v3}, Ljava/io/File;->delete()Z
    :try_end_12
    .catch Ljava/lang/SecurityException; {:try_start_12 .. :try_end_12} :catch_5

    .line 2037
    .line 2038
    .line 2039
    goto :goto_2e

    .line 2040
    :catch_5
    move-exception v0

    .line 2041
    invoke-virtual {v1, v0}, Ljava/lang/Exception;->addSuppressed(Ljava/lang/Throwable;)V

    .line 2042
    .line 2043
    .line 2044
    :cond_32
    :goto_2e
    check-cast v2, Lvfu;

    .line 2045
    .line 2046
    iget-object v0, v2, Lvfu;->a:Lvcz;

    .line 2047
    .line 2048
    sget-object v19, Ljava/util/logging/Level;->WARNING:Ljava/util/logging/Level;

    .line 2049
    .line 2050
    invoke-virtual {v0}, Lvcz;->b()Lycf;

    .line 2051
    .line 2052
    .line 2053
    move-result-object v0

    .line 2054
    iget-object v2, v2, Lvfu;->c:Ljava/lang/String;

    .line 2055
    .line 2056
    move/from16 v12, v17

    .line 2057
    .line 2058
    new-array v3, v12, [Ljava/lang/Object;

    .line 2059
    .line 2060
    const/16 v16, 0x0

    .line 2061
    .line 2062
    aput-object v2, v3, v16

    .line 2063
    .line 2064
    const-string v21, "Failed to update snapshot for %s flags may be stale."

    .line 2065
    .line 2066
    new-instance v18, Lhpa;

    .line 2067
    .line 2068
    const/16 v23, 0x11

    .line 2069
    .line 2070
    const/16 v24, 0x0

    .line 2071
    .line 2072
    move-object/from16 v20, v1

    .line 2073
    .line 2074
    move-object/from16 v22, v3

    .line 2075
    .line 2076
    invoke-direct/range {v18 .. v24}, Lhpa;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 2077
    .line 2078
    .line 2079
    move-object/from16 v1, v18

    .line 2080
    .line 2081
    sget v2, Lwnx;->a:I

    .line 2082
    .line 2083
    invoke-static {}, Lwmz;->b()Lwnp;

    .line 2084
    .line 2085
    .line 2086
    move-result-object v2

    .line 2087
    new-instance v3, Lacyx;

    .line 2088
    .line 2089
    invoke-direct {v3}, Ljava/lang/Object;-><init>()V

    .line 2090
    .line 2091
    .line 2092
    new-instance v4, Lacdk;

    .line 2093
    .line 2094
    const/4 v12, 0x1

    .line 2095
    invoke-direct {v4, v3, v2, v1, v12}, Lacdk;-><init>(Lacyx;Lwnp;Ljava/lang/Runnable;I)V

    .line 2096
    .line 2097
    .line 2098
    invoke-interface {v0, v4}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 2099
    .line 2100
    .line 2101
    :cond_33
    move-object v5, v7

    .line 2102
    :cond_34
    return-object v5

    .line 2103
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

    .line 2104
    .line 2105
    .line 2106
    .line 2107
    .line 2108
    .line 2109
    .line 2110
    .line 2111
    .line 2112
    .line 2113
    .line 2114
    .line 2115
    .line 2116
    .line 2117
    .line 2118
    .line 2119
    .line 2120
    .line 2121
    .line 2122
    .line 2123
    .line 2124
    .line 2125
    .line 2126
    .line 2127
    .line 2128
    .line 2129
    .line 2130
    .line 2131
    .line 2132
    .line 2133
    .line 2134
    .line 2135
    .line 2136
    .line 2137
    .line 2138
    .line 2139
    .line 2140
    .line 2141
    .line 2142
    .line 2143
    .line 2144
    .line 2145
    .line 2146
    .line 2147
    :sswitch_data_0
    .sparse-switch
        -0x7564a95b -> :sswitch_5
        -0xb6072b -> :sswitch_4
        0x5743506 -> :sswitch_3
        0x1eb165cd -> :sswitch_2
        0x5cfd5e88 -> :sswitch_1
        0x5f14b453 -> :sswitch_0
    .end sparse-switch

    .line 2148
    .line 2149
    .line 2150
    .line 2151
    .line 2152
    .line 2153
    .line 2154
    .line 2155
    .line 2156
    .line 2157
    .line 2158
    .line 2159
    .line 2160
    .line 2161
    .line 2162
    .line 2163
    .line 2164
    .line 2165
    .line 2166
    .line 2167
    .line 2168
    .line 2169
    .line 2170
    .line 2171
    .line 2172
    .line 2173
    :sswitch_data_1
    .sparse-switch
        -0x3da724b7 -> :sswitch_9
        0x1c56f -> :sswitch_8
        0x5c24b9c -> :sswitch_7
        0x65b3d6e -> :sswitch_6
    .end sparse-switch
.end method
