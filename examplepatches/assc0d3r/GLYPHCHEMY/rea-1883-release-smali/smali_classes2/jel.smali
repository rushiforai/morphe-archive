.class public final synthetic Ljel;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/concurrent/Callable;


# instance fields
.field public final synthetic a:Ljen;

.field public final synthetic b:Ljava/util/List;

.field public final synthetic c:Ljava/util/List;

.field public final synthetic d:Ljava/util/Locale;


# direct methods
.method public synthetic constructor <init>(Ljen;Ljava/util/List;Ljava/util/List;Ljava/util/Locale;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Ljel;->a:Ljen;

    .line 5
    .line 6
    iput-object p2, p0, Ljel;->b:Ljava/util/List;

    .line 7
    .line 8
    iput-object p3, p0, Ljel;->c:Ljava/util/List;

    .line 9
    .line 10
    iput-object p4, p0, Ljel;->d:Ljava/util/Locale;

    .line 11
    .line 12
    return-void
.end method


# virtual methods
.method public final call()Ljava/lang/Object;
    .locals 30

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget-object v1, v0, Ljel;->d:Ljava/util/Locale;

    .line 4
    .line 5
    invoke-virtual {v1}, Ljava/util/Locale;->toLanguageTag()Ljava/lang/String;

    .line 6
    .line 7
    .line 8
    move-result-object v2

    .line 9
    iget-object v3, v0, Ljel;->a:Ljen;

    .line 10
    .line 11
    iget-object v4, v3, Ljen;->d:Ljava/util/concurrent/atomic/AtomicReference;

    .line 12
    .line 13
    invoke-virtual {v4}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object v5

    .line 17
    check-cast v5, Lnzr;

    .line 18
    .line 19
    iget-object v6, v0, Ljel;->c:Ljava/util/List;

    .line 20
    .line 21
    invoke-interface {v6}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 22
    .line 23
    .line 24
    move-result-object v6

    .line 25
    const-string v12, "BlocklistsDataWrapper.java"

    .line 26
    .line 27
    :goto_0
    invoke-interface {v6}, Ljava/util/Iterator;->hasNext()Z

    .line 28
    .line 29
    .line 30
    move-result v7

    .line 31
    if-eqz v7, :cond_1

    .line 32
    .line 33
    invoke-interface {v6}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 34
    .line 35
    .line 36
    move-result-object v7

    .line 37
    check-cast v7, Lnzr;

    .line 38
    .line 39
    invoke-static {v7, v5}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 40
    .line 41
    .line 42
    move-result v7

    .line 43
    if-eqz v7, :cond_0

    .line 44
    .line 45
    invoke-virtual {v3}, Ljen;->b()V

    .line 46
    .line 47
    .line 48
    :cond_0
    goto :goto_0

    .line 49
    :cond_1
    iget-object v0, v0, Ljel;->b:Ljava/util/List;

    .line 50
    .line 51
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 52
    .line 53
    .line 54
    move-result-object v6

    .line 55
    :goto_1
    invoke-interface {v6}, Ljava/util/Iterator;->hasNext()Z

    .line 56
    .line 57
    .line 58
    move-result v0

    .line 59
    if-eqz v0, :cond_12

    .line 60
    .line 61
    invoke-interface {v6}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 62
    .line 63
    .line 64
    move-result-object v0

    .line 65
    check-cast v0, Lnzr;

    .line 66
    .line 67
    iget-object v8, v0, Lnzr;->d:Ljava/lang/String;

    .line 68
    .line 69
    invoke-static {v2, v8}, Landroid/text/TextUtils;->equals(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 70
    .line 71
    .line 72
    move-result v8

    .line 73
    if-eqz v8, :cond_11

    .line 74
    .line 75
    invoke-virtual {v0, v5}, Laaxe;->equals(Ljava/lang/Object;)Z

    .line 76
    .line 77
    .line 78
    move-result v8

    .line 79
    if-eqz v8, :cond_2

    .line 80
    .line 81
    iget-object v8, v3, Ljen;->c:Ljava/util/concurrent/atomic/AtomicReference;

    .line 82
    .line 83
    invoke-virtual {v8}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 84
    .line 85
    .line 86
    move-result-object v8

    .line 87
    check-cast v8, Lwze;

    .line 88
    .line 89
    invoke-virtual {v8}, Lwze;->isEmpty()Z

    .line 90
    .line 91
    .line 92
    move-result v8

    .line 93
    if-nez v8, :cond_2

    .line 94
    .line 95
    iget-object v8, v3, Ljen;->e:Ljava/util/concurrent/atomic/AtomicReference;

    .line 96
    .line 97
    invoke-virtual {v8}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 98
    .line 99
    .line 100
    move-result-object v8

    .line 101
    invoke-static {v8, v1}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 102
    .line 103
    .line 104
    move-result v8

    .line 105
    if-eqz v8, :cond_2

    .line 106
    .line 107
    const/4 v7, 0x1

    .line 108
    goto/16 :goto_18

    .line 109
    .line 110
    :cond_2
    iget-object v8, v0, Lnzr;->e:Ljava/lang/String;

    .line 111
    .line 112
    new-instance v10, Ljava/io/File;

    .line 113
    .line 114
    invoke-direct {v10, v8}, Ljava/io/File;-><init>(Ljava/lang/String;)V

    .line 115
    .line 116
    .line 117
    invoke-virtual {v10}, Ljava/io/File;->exists()Z

    .line 118
    .line 119
    .line 120
    move-result v8

    .line 121
    if-eqz v8, :cond_11

    .line 122
    .line 123
    :try_start_0
    new-instance v8, Ljava/io/FileInputStream;

    .line 124
    .line 125
    invoke-direct {v8, v10}, Ljava/io/FileInputStream;-><init>(Ljava/io/File;)V
    :try_end_0
    .catch Ljava/io/FileNotFoundException; {:try_start_0 .. :try_end_0} :catch_3
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_2

    .line 126
    .line 127
    .line 128
    :try_start_1
    invoke-static {}, Laawt;->a()Laawt;

    .line 129
    .line 130
    .line 131
    move-result-object v10

    .line 132
    sget-object v11, Ljqy;->a:Ljqy;

    .line 133
    .line 134
    sget v13, Laawj;->l:I

    .line 135
    .line 136
    new-instance v13, Laawi;

    .line 137
    .line 138
    const/16 v14, 0x1000

    .line 139
    .line 140
    invoke-direct {v13, v8, v14}, Laawi;-><init>(Ljava/io/InputStream;I)V

    .line 141
    .line 142
    .line 143
    invoke-static {v11, v13, v10}, Laaxe;->z(Laaxe;Laawj;Laawt;)Laaxe;

    .line 144
    .line 145
    .line 146
    move-result-object v10

    .line 147
    invoke-static {v10}, Laaxe;->S(Laaxe;)V

    .line 148
    .line 149
    .line 150
    check-cast v10, Ljqy;

    .line 151
    .line 152
    new-instance v11, Lwza;

    .line 153
    .line 154
    const/4 v13, 0x4

    .line 155
    invoke-direct {v11, v13}, Lwza;-><init>(I)V

    .line 156
    .line 157
    .line 158
    iget-object v14, v3, Ljen;->f:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 159
    .line 160
    iget-boolean v15, v10, Ljqy;->c:Z

    .line 161
    .line 162
    invoke-virtual {v14, v15}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 163
    .line 164
    .line 165
    iget-object v14, v3, Ljen;->g:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 166
    .line 167
    iget-boolean v15, v10, Ljqy;->d:Z

    .line 168
    .line 169
    invoke-virtual {v14, v15}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 170
    .line 171
    .line 172
    iget-object v10, v10, Ljqy;->b:Laaxu;

    .line 173
    .line 174
    invoke-interface {v10}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 175
    .line 176
    .line 177
    move-result-object v10

    .line 178
    :goto_2
    invoke-interface {v10}, Ljava/util/Iterator;->hasNext()Z

    .line 179
    .line 180
    .line 181
    move-result v14

    .line 182
    if-eqz v14, :cond_f

    .line 183
    .line 184
    invoke-interface {v10}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 185
    .line 186
    .line 187
    move-result-object v14

    .line 188
    check-cast v14, Ljqx;

    .line 189
    .line 190
    iget-object v15, v14, Ljqx;->c:Laaxu;

    .line 191
    .line 192
    invoke-static {v15}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 193
    .line 194
    .line 195
    move-result-object v15

    .line 196
    new-instance v7, Lfdt;

    .line 197
    .line 198
    const/16 v9, 0x14

    .line 199
    .line 200
    invoke-direct {v7, v9}, Lfdt;-><init>(I)V

    .line 201
    .line 202
    .line 203
    invoke-interface {v15, v7}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 204
    .line 205
    .line 206
    move-result-object v7

    .line 207
    new-instance v9, Lipi;

    .line 208
    .line 209
    const/16 v15, 0x8

    .line 210
    .line 211
    invoke-direct {v9, v15}, Lipi;-><init>(I)V

    .line 212
    .line 213
    .line 214
    invoke-interface {v7, v9}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    .line 215
    .line 216
    .line 217
    move-result-object v7

    .line 218
    sget-object v9, Lwwd;->a:Lj$/util/stream/Collector;

    .line 219
    .line 220
    invoke-interface {v7, v9}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 221
    .line 222
    .line 223
    move-result-object v7

    .line 224
    check-cast v7, Lwyx;

    .line 225
    .line 226
    new-instance v9, Lwza;

    .line 227
    .line 228
    invoke-direct {v9, v13}, Lwza;-><init>(I)V

    .line 229
    .line 230
    .line 231
    iget-object v15, v14, Ljqx;->d:Laaxu;

    .line 232
    .line 233
    invoke-interface {v15}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 234
    .line 235
    .line 236
    move-result-object v15

    .line 237
    :goto_3
    invoke-interface {v15}, Ljava/util/Iterator;->hasNext()Z

    .line 238
    .line 239
    .line 240
    move-result v16
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_9

    .line 241
    if-eqz v16, :cond_3

    .line 242
    .line 243
    :try_start_2
    invoke-interface {v15}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 244
    .line 245
    .line 246
    move-result-object v16

    .line 247
    move-object/from16 v13, v16

    .line 248
    .line 249
    check-cast v13, Ljqr;
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 250
    .line 251
    move-object/from16 v16, v5

    .line 252
    .line 253
    :try_start_3
    iget-object v5, v13, Ljqr;->b:Ljava/lang/String;

    .line 254
    .line 255
    iget-object v13, v13, Ljqr;->c:Laaxu;

    .line 256
    .line 257
    invoke-static {v13}, Lxaf;->n(Ljava/util/Collection;)Lxaf;

    .line 258
    .line 259
    .line 260
    move-result-object v13

    .line 261
    invoke-virtual {v9, v5, v13}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 262
    .line 263
    .line 264
    move-object/from16 v5, v16

    .line 265
    .line 266
    goto :goto_3

    .line 267
    :catchall_0
    move-exception v0

    .line 268
    move-object/from16 v16, v5

    .line 269
    .line 270
    goto/16 :goto_e

    .line 271
    .line 272
    :cond_3
    move-object/from16 v16, v5

    .line 273
    .line 274
    new-instance v5, Lwza;

    .line 275
    .line 276
    const/4 v13, 0x4

    .line 277
    invoke-direct {v5, v13}, Lwza;-><init>(I)V

    .line 278
    .line 279
    .line 280
    iget-object v13, v14, Ljqx;->e:Laaxu;

    .line 281
    .line 282
    invoke-interface {v13}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 283
    .line 284
    .line 285
    move-result-object v13

    .line 286
    :goto_4
    invoke-interface {v13}, Ljava/util/Iterator;->hasNext()Z

    .line 287
    .line 288
    .line 289
    move-result v15
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_7

    .line 290
    if-eqz v15, :cond_4

    .line 291
    .line 292
    :try_start_4
    invoke-interface {v13}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 293
    .line 294
    .line 295
    move-result-object v15

    .line 296
    check-cast v15, Ljqp;
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_1

    .line 297
    .line 298
    move-object/from16 v17, v6

    .line 299
    .line 300
    :try_start_5
    iget-object v6, v15, Ljqp;->b:Ljava/lang/String;

    .line 301
    .line 302
    iget-object v15, v15, Ljqp;->c:Laaxu;

    .line 303
    .line 304
    invoke-static {v15}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 305
    .line 306
    .line 307
    move-result-object v15

    .line 308
    invoke-virtual {v5, v6, v15}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 309
    .line 310
    .line 311
    move-object/from16 v6, v17

    .line 312
    .line 313
    goto :goto_4

    .line 314
    :catchall_1
    move-exception v0

    .line 315
    move-object/from16 v17, v6

    .line 316
    .line 317
    goto/16 :goto_d

    .line 318
    .line 319
    :cond_4
    move-object/from16 v17, v6

    .line 320
    .line 321
    new-instance v6, Ljava/util/HashMap;

    .line 322
    .line 323
    invoke-direct {v6}, Ljava/util/HashMap;-><init>()V

    .line 324
    .line 325
    .line 326
    new-instance v13, Ljava/util/EnumMap;

    .line 327
    .line 328
    const-class v15, Lywt;

    .line 329
    .line 330
    invoke-direct {v13, v15}, Ljava/util/EnumMap;-><init>(Ljava/lang/Class;)V

    .line 331
    .line 332
    .line 333
    iget-object v15, v14, Ljqx;->f:Laaxu;

    .line 334
    .line 335
    invoke-interface {v15}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 336
    .line 337
    .line 338
    move-result-object v15

    .line 339
    :goto_5
    invoke-interface {v15}, Ljava/util/Iterator;->hasNext()Z

    .line 340
    .line 341
    .line 342
    move-result v18
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_6

    .line 343
    if-eqz v18, :cond_6

    .line 344
    .line 345
    :try_start_6
    invoke-interface {v15}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 346
    .line 347
    .line 348
    move-result-object v18
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_4

    .line 349
    move-object/from16 v19, v8

    .line 350
    .line 351
    :try_start_7
    move-object/from16 v8, v18

    .line 352
    .line 353
    check-cast v8, Ljqt;

    .line 354
    .line 355
    move-object/from16 v18, v10

    .line 356
    .line 357
    iget v10, v8, Ljqt;->b:I

    .line 358
    .line 359
    invoke-static {v10}, Lywt;->b(I)Lywt;

    .line 360
    .line 361
    .line 362
    move-result-object v10
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_3

    .line 363
    if-nez v10, :cond_5

    .line 364
    .line 365
    :try_start_8
    sget-object v10, Lywt;->s:Lywt;
    :try_end_8
    .catchall {:try_start_8 .. :try_end_8} :catchall_2

    .line 366
    .line 367
    goto :goto_6

    .line 368
    :catchall_2
    move-exception v0

    .line 369
    move-object v15, v1

    .line 370
    move-object/from16 v20, v2

    .line 371
    .line 372
    goto/16 :goto_11

    .line 373
    .line 374
    :cond_5
    :goto_6
    :try_start_9
    invoke-virtual {v10}, Lywt;->a()I

    .line 375
    .line 376
    .line 377
    move-result v20
    :try_end_9
    .catchall {:try_start_9 .. :try_end_9} :catchall_3

    .line 378
    move-object/from16 v21, v12

    .line 379
    .line 380
    :try_start_a
    invoke-static/range {v20 .. v20}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 381
    .line 382
    .line 383
    move-result-object v12

    .line 384
    move-object/from16 v20, v15

    .line 385
    .line 386
    new-instance v15, Ljae;

    .line 387
    .line 388
    move-object/from16 v22, v0

    .line 389
    .line 390
    const/16 v0, 0xb

    .line 391
    .line 392
    invoke-direct {v15, v0}, Ljae;-><init>(I)V

    .line 393
    .line 394
    .line 395
    invoke-static {v6, v12, v15}, Lj$/util/Map$-EL;->computeIfAbsent(Ljava/util/Map;Ljava/lang/Object;Ljava/util/function/Function;)Ljava/lang/Object;

    .line 396
    .line 397
    .line 398
    move-result-object v0

    .line 399
    check-cast v0, Ljava/util/List;

    .line 400
    .line 401
    iget-object v12, v8, Ljqt;->c:Laaxu;

    .line 402
    .line 403
    invoke-interface {v0, v12}, Ljava/util/List;->addAll(Ljava/util/Collection;)Z

    .line 404
    .line 405
    .line 406
    new-instance v0, Ljae;

    .line 407
    .line 408
    const/16 v12, 0xc

    .line 409
    .line 410
    invoke-direct {v0, v12}, Ljae;-><init>(I)V

    .line 411
    .line 412
    .line 413
    invoke-static {v13, v10, v0}, Lj$/util/Map$-EL;->computeIfAbsent(Ljava/util/Map;Ljava/lang/Object;Ljava/util/function/Function;)Ljava/lang/Object;

    .line 414
    .line 415
    .line 416
    move-result-object v0

    .line 417
    check-cast v0, Lxad;

    .line 418
    .line 419
    iget-object v8, v8, Ljqt;->d:Laaxu;

    .line 420
    .line 421
    invoke-virtual {v0, v8}, Lxad;->j(Ljava/lang/Iterable;)V

    .line 422
    .line 423
    .line 424
    move-object/from16 v10, v18

    .line 425
    .line 426
    move-object/from16 v8, v19

    .line 427
    .line 428
    move-object/from16 v15, v20

    .line 429
    .line 430
    move-object/from16 v12, v21

    .line 431
    .line 432
    move-object/from16 v0, v22

    .line 433
    .line 434
    goto :goto_5

    .line 435
    :catchall_3
    move-exception v0

    .line 436
    goto :goto_7

    .line 437
    :catchall_4
    move-exception v0

    .line 438
    move-object/from16 v19, v8

    .line 439
    .line 440
    :goto_7
    move-object/from16 v21, v12

    .line 441
    .line 442
    goto/16 :goto_c

    .line 443
    .line 444
    :cond_6
    move-object/from16 v22, v0

    .line 445
    .line 446
    move-object/from16 v19, v8

    .line 447
    .line 448
    move-object/from16 v18, v10

    .line 449
    .line 450
    move-object/from16 v21, v12

    .line 451
    .line 452
    invoke-interface {v6}, Ljava/util/Map;->isEmpty()Z

    .line 453
    .line 454
    .line 455
    move-result v0

    .line 456
    const/4 v8, 0x0

    .line 457
    if-eqz v0, :cond_7

    .line 458
    .line 459
    invoke-virtual {v7}, Lwyx;->isEmpty()Z

    .line 460
    .line 461
    .line 462
    move-result v0

    .line 463
    if-eqz v0, :cond_7

    .line 464
    .line 465
    move-object v15, v1

    .line 466
    move-object/from16 v20, v2

    .line 467
    .line 468
    move-object/from16 v26, v8

    .line 469
    .line 470
    goto/16 :goto_b

    .line 471
    .line 472
    :cond_7
    iget-object v0, v3, Ljen;->b:Landroid/content/Context;

    .line 473
    .line 474
    iget v10, v14, Ljqx;->b:I

    .line 475
    .line 476
    invoke-static {v10}, Ljqu;->b(I)Ljqu;

    .line 477
    .line 478
    .line 479
    move-result-object v10

    .line 480
    if-nez v10, :cond_8

    .line 481
    .line 482
    sget-object v10, Ljqu;->e:Ljqu;

    .line 483
    .line 484
    :cond_8
    invoke-virtual {v0}, Landroid/content/Context;->getFilesDir()Ljava/io/File;

    .line 485
    .line 486
    .line 487
    move-result-object v0

    .line 488
    if-eqz v0, :cond_a

    .line 489
    .line 490
    new-instance v12, Ljava/io/File;

    .line 491
    .line 492
    const-string v15, "proactive_ek_blocklist"

    .line 493
    .line 494
    invoke-direct {v12, v0, v15}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 495
    .line 496
    .line 497
    new-instance v0, Ljava/io/File;

    .line 498
    .line 499
    invoke-direct {v0, v12, v2}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 500
    .line 501
    .line 502
    new-instance v12, Ljava/io/File;

    .line 503
    .line 504
    invoke-virtual {v10}, Ljqu;->name()Ljava/lang/String;

    .line 505
    .line 506
    .line 507
    move-result-object v10

    .line 508
    invoke-direct {v12, v0, v10}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 509
    .line 510
    .line 511
    invoke-virtual {v12}, Ljava/io/File;->exists()Z

    .line 512
    .line 513
    .line 514
    move-result v0

    .line 515
    if-nez v0, :cond_9

    .line 516
    .line 517
    invoke-virtual {v12}, Ljava/io/File;->mkdirs()Z

    .line 518
    .line 519
    .line 520
    move-result v0

    .line 521
    if-eqz v0, :cond_a

    .line 522
    .line 523
    :cond_9
    move-object v8, v12

    .line 524
    :cond_a
    if-eqz v8, :cond_b

    .line 525
    .line 526
    invoke-virtual {v8}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    .line 527
    .line 528
    .line 529
    move-result-object v0

    .line 530
    goto :goto_8

    .line 531
    :cond_b
    const-string v0, ""

    .line 532
    .line 533
    :goto_8
    const-string v8, "safety_violation_checker_jni"

    .line 534
    .line 535
    const/4 v10, 0x1

    .line 536
    invoke-static {v8, v10}, Lcom/google/android/libraries/inputmethod/nativelib/NativeLibHelper;->c(Ljava/lang/String;Z)Z

    .line 537
    .line 538
    .line 539
    new-instance v8, Lnjw;

    .line 540
    .line 541
    new-instance v12, Ljep;

    .line 542
    .line 543
    invoke-direct {v12}, Ljava/lang/Object;-><init>()V
    :try_end_a
    .catchall {:try_start_a .. :try_end_a} :catchall_5

    .line 544
    .line 545
    .line 546
    move-object v15, v1

    .line 547
    move-object/from16 v20, v2

    .line 548
    .line 549
    const-wide/16 v1, 0x0

    .line 550
    .line 551
    :try_start_b
    invoke-direct {v8, v12, v1, v2, v10}, Lnjw;-><init>(Lnjx;JZ)V

    .line 552
    .line 553
    .line 554
    invoke-interface {v6}, Ljava/util/Map;->size()I

    .line 555
    .line 556
    .line 557
    move-result v1

    .line 558
    new-array v2, v1, [I

    .line 559
    .line 560
    new-array v1, v1, [I

    .line 561
    .line 562
    new-instance v10, Ljava/util/ArrayList;

    .line 563
    .line 564
    invoke-direct {v10}, Ljava/util/ArrayList;-><init>()V

    .line 565
    .line 566
    .line 567
    invoke-interface {v6}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 568
    .line 569
    .line 570
    move-result-object v6

    .line 571
    invoke-interface {v6}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 572
    .line 573
    .line 574
    move-result-object v6

    .line 575
    const/4 v12, 0x0

    .line 576
    :goto_9
    invoke-interface {v6}, Ljava/util/Iterator;->hasNext()Z

    .line 577
    .line 578
    .line 579
    move-result v23

    .line 580
    if-eqz v23, :cond_c

    .line 581
    .line 582
    invoke-interface {v6}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 583
    .line 584
    .line 585
    move-result-object v23

    .line 586
    check-cast v23, Ljava/util/Map$Entry;

    .line 587
    .line 588
    invoke-interface/range {v23 .. v23}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 589
    .line 590
    .line 591
    move-result-object v24

    .line 592
    check-cast v24, Ljava/lang/Integer;

    .line 593
    .line 594
    invoke-virtual/range {v24 .. v24}, Ljava/lang/Integer;->intValue()I

    .line 595
    .line 596
    .line 597
    move-result v24

    .line 598
    aput v24, v2, v12

    .line 599
    .line 600
    invoke-interface/range {v23 .. v23}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 601
    .line 602
    .line 603
    move-result-object v23

    .line 604
    move-object/from16 v24, v6

    .line 605
    .line 606
    move-object/from16 v6, v23

    .line 607
    .line 608
    check-cast v6, Ljava/util/List;

    .line 609
    .line 610
    invoke-interface {v6}, Ljava/util/List;->size()I

    .line 611
    .line 612
    .line 613
    move-result v23

    .line 614
    aput v23, v1, v12

    .line 615
    .line 616
    invoke-interface {v10, v6}, Ljava/util/List;->addAll(Ljava/util/Collection;)Z

    .line 617
    .line 618
    .line 619
    add-int/lit8 v12, v12, 0x1

    .line 620
    .line 621
    move-object/from16 v6, v24

    .line 622
    .line 623
    goto :goto_9

    .line 624
    :cond_c
    const/4 v6, 0x0

    .line 625
    new-array v12, v6, [Ljava/lang/String;

    .line 626
    .line 627
    invoke-interface {v10, v12}, Ljava/util/List;->toArray([Ljava/lang/Object;)[Ljava/lang/Object;

    .line 628
    .line 629
    .line 630
    move-result-object v10

    .line 631
    check-cast v10, [Ljava/lang/String;

    .line 632
    .line 633
    if-eqz v7, :cond_d

    .line 634
    .line 635
    new-array v12, v6, [Ljava/lang/String;

    .line 636
    .line 637
    invoke-interface {v7, v12}, Ljava/util/List;->toArray([Ljava/lang/Object;)[Ljava/lang/Object;

    .line 638
    .line 639
    .line 640
    move-result-object v6

    .line 641
    check-cast v6, [Ljava/lang/String;

    .line 642
    .line 643
    goto :goto_a

    .line 644
    :cond_d
    new-array v7, v6, [Ljava/lang/String;

    .line 645
    .line 646
    move-object v6, v7

    .line 647
    :goto_a
    invoke-static {v2, v1, v10, v6, v0}, Lcom/google/android/apps/inputmethod/libs/search/emoji/blocklist/SafetyViolationCheckerJni;->nativeCreate([I[I[Ljava/lang/String;[Ljava/lang/String;Ljava/lang/String;)J

    .line 648
    .line 649
    .line 650
    move-result-wide v0

    .line 651
    invoke-virtual {v8, v0, v1}, Lnjw;->b(J)V

    .line 652
    .line 653
    .line 654
    new-instance v0, Lcom/google/android/apps/inputmethod/libs/search/emoji/blocklist/SafetyViolationCheckerJni;

    .line 655
    .line 656
    invoke-direct {v0, v8}, Lcom/google/android/apps/inputmethod/libs/search/emoji/blocklist/SafetyViolationCheckerJni;-><init>(Lnjw;)V

    .line 657
    .line 658
    .line 659
    move-object/from16 v26, v0

    .line 660
    .line 661
    :goto_b
    new-instance v0, Lwza;

    .line 662
    .line 663
    const/4 v1, 0x4

    .line 664
    invoke-direct {v0, v1}, Lwza;-><init>(I)V

    .line 665
    .line 666
    .line 667
    new-instance v2, Lgoq;

    .line 668
    .line 669
    const/4 v6, 0x6

    .line 670
    invoke-direct {v2, v0, v6}, Lgoq;-><init>(Ljava/lang/Object;I)V

    .line 671
    .line 672
    .line 673
    invoke-static {v13, v2}, Lj$/util/Map$-EL;->forEach(Ljava/util/Map;Ljava/util/function/BiConsumer;)V

    .line 674
    .line 675
    .line 676
    const/4 v6, 0x0

    .line 677
    invoke-virtual {v0, v6}, Lwza;->f(Z)Lwze;

    .line 678
    .line 679
    .line 680
    move-result-object v27

    .line 681
    iget-object v0, v14, Ljqx;->g:Laaxu;

    .line 682
    .line 683
    invoke-static {v0}, Lxaf;->n(Ljava/util/Collection;)Lxaf;

    .line 684
    .line 685
    .line 686
    move-result-object v28

    .line 687
    iget-object v0, v14, Ljqx;->h:Laaxu;

    .line 688
    .line 689
    invoke-static {v0}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 690
    .line 691
    .line 692
    move-result-object v0

    .line 693
    new-instance v2, Ljae;

    .line 694
    .line 695
    const/16 v6, 0xd

    .line 696
    .line 697
    invoke-direct {v2, v6}, Ljae;-><init>(I)V

    .line 698
    .line 699
    .line 700
    new-instance v6, Lfdt;

    .line 701
    .line 702
    const/16 v7, 0x12

    .line 703
    .line 704
    invoke-direct {v6, v7}, Lfdt;-><init>(I)V

    .line 705
    .line 706
    .line 707
    new-instance v7, Lwwa;

    .line 708
    .line 709
    const/4 v10, 0x1

    .line 710
    invoke-direct {v7, v10}, Lwwa;-><init>(I)V

    .line 711
    .line 712
    .line 713
    invoke-static {v2, v6, v7}, Lwwd;->b(Ljava/util/function/Function;Ljava/util/function/Function;Ljava/util/function/BinaryOperator;)Lj$/util/stream/Collector;

    .line 714
    .line 715
    .line 716
    move-result-object v2

    .line 717
    invoke-interface {v0, v2}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 718
    .line 719
    .line 720
    move-result-object v0

    .line 721
    move-object/from16 v29, v0

    .line 722
    .line 723
    check-cast v29, Lwze;

    .line 724
    .line 725
    iget v0, v14, Ljqx;->b:I

    .line 726
    .line 727
    invoke-static {v0}, Ljqu;->b(I)Ljqu;

    .line 728
    .line 729
    .line 730
    move-result-object v0

    .line 731
    if-nez v0, :cond_e

    .line 732
    .line 733
    sget-object v0, Ljqu;->e:Ljqu;

    .line 734
    .line 735
    :cond_e
    new-instance v23, Ljem;

    .line 736
    .line 737
    const/4 v6, 0x0

    .line 738
    invoke-virtual {v9, v6}, Lwza;->f(Z)Lwze;

    .line 739
    .line 740
    .line 741
    move-result-object v24

    .line 742
    invoke-virtual {v5, v6}, Lwza;->f(Z)Lwze;

    .line 743
    .line 744
    .line 745
    move-result-object v25

    .line 746
    invoke-direct/range {v23 .. v29}, Ljem;-><init>(Lwze;Lwze;Lcom/google/android/apps/inputmethod/libs/search/emoji/blocklist/SafetyViolationCheckerJni;Lwze;Lxaf;Lwze;)V

    .line 747
    .line 748
    .line 749
    move-object/from16 v2, v23

    .line 750
    .line 751
    invoke-virtual {v11, v0, v2}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 752
    .line 753
    .line 754
    move v13, v1

    .line 755
    move-object v1, v15

    .line 756
    move-object/from16 v5, v16

    .line 757
    .line 758
    move-object/from16 v6, v17

    .line 759
    .line 760
    move-object/from16 v10, v18

    .line 761
    .line 762
    move-object/from16 v8, v19

    .line 763
    .line 764
    move-object/from16 v2, v20

    .line 765
    .line 766
    move-object/from16 v12, v21

    .line 767
    .line 768
    move-object/from16 v0, v22

    .line 769
    .line 770
    goto/16 :goto_2

    .line 771
    .line 772
    :catchall_5
    move-exception v0

    .line 773
    :goto_c
    move-object v15, v1

    .line 774
    move-object/from16 v20, v2

    .line 775
    .line 776
    goto :goto_12

    .line 777
    :catchall_6
    move-exception v0

    .line 778
    :goto_d
    move-object v15, v1

    .line 779
    move-object/from16 v20, v2

    .line 780
    .line 781
    goto :goto_10

    .line 782
    :catchall_7
    move-exception v0

    .line 783
    :goto_e
    move-object v15, v1

    .line 784
    move-object/from16 v20, v2

    .line 785
    .line 786
    goto :goto_f

    .line 787
    :cond_f
    move-object/from16 v22, v0

    .line 788
    .line 789
    move-object v15, v1

    .line 790
    move-object/from16 v20, v2

    .line 791
    .line 792
    move-object/from16 v16, v5

    .line 793
    .line 794
    move-object/from16 v17, v6

    .line 795
    .line 796
    move-object/from16 v19, v8

    .line 797
    .line 798
    move-object/from16 v21, v12

    .line 799
    .line 800
    const/4 v6, 0x0

    .line 801
    const/4 v10, 0x1

    .line 802
    invoke-virtual {v11, v10}, Lwza;->f(Z)Lwze;

    .line 803
    .line 804
    .line 805
    move-result-object v0

    .line 806
    invoke-virtual {v3, v0}, Ljen;->c(Lwze;)V

    .line 807
    .line 808
    .line 809
    iget-object v0, v3, Ljen;->h:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 810
    .line 811
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 812
    .line 813
    .line 814
    move-result v0
    :try_end_b
    .catchall {:try_start_b .. :try_end_b} :catchall_8

    .line 815
    if-eqz v0, :cond_10

    .line 816
    .line 817
    :try_start_c
    invoke-virtual/range {v19 .. v19}, Ljava/io/FileInputStream;->close()V
    :try_end_c
    .catch Ljava/io/FileNotFoundException; {:try_start_c .. :try_end_c} :catch_1
    .catch Ljava/io/IOException; {:try_start_c .. :try_end_c} :catch_0

    .line 818
    .line 819
    .line 820
    goto/16 :goto_17

    .line 821
    .line 822
    :cond_10
    :try_start_d
    iget-object v0, v3, Ljen;->e:Ljava/util/concurrent/atomic/AtomicReference;

    .line 823
    .line 824
    invoke-virtual {v0, v15}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 825
    .line 826
    .line 827
    move-object/from16 v0, v22

    .line 828
    .line 829
    invoke-virtual {v4, v0}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V
    :try_end_d
    .catchall {:try_start_d .. :try_end_d} :catchall_8

    .line 830
    .line 831
    .line 832
    :try_start_e
    invoke-virtual/range {v19 .. v19}, Ljava/io/FileInputStream;->close()V
    :try_end_e
    .catch Ljava/io/FileNotFoundException; {:try_start_e .. :try_end_e} :catch_1
    .catch Ljava/io/IOException; {:try_start_e .. :try_end_e} :catch_0

    .line 833
    .line 834
    .line 835
    move v7, v10

    .line 836
    goto/16 :goto_18

    .line 837
    .line 838
    :catchall_8
    move-exception v0

    .line 839
    goto :goto_12

    .line 840
    :catchall_9
    move-exception v0

    .line 841
    move-object v15, v1

    .line 842
    move-object/from16 v20, v2

    .line 843
    .line 844
    move-object/from16 v16, v5

    .line 845
    .line 846
    :goto_f
    move-object/from16 v17, v6

    .line 847
    .line 848
    :goto_10
    move-object/from16 v19, v8

    .line 849
    .line 850
    :goto_11
    move-object/from16 v21, v12

    .line 851
    .line 852
    :goto_12
    move-object v1, v0

    .line 853
    :try_start_f
    invoke-virtual/range {v19 .. v19}, Ljava/io/FileInputStream;->close()V
    :try_end_f
    .catchall {:try_start_f .. :try_end_f} :catchall_a

    .line 854
    .line 855
    .line 856
    goto :goto_13

    .line 857
    :catchall_a
    move-exception v0

    .line 858
    :try_start_10
    invoke-virtual {v1, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 859
    .line 860
    .line 861
    :goto_13
    throw v1
    :try_end_10
    .catch Ljava/io/FileNotFoundException; {:try_start_10 .. :try_end_10} :catch_1
    .catch Ljava/io/IOException; {:try_start_10 .. :try_end_10} :catch_0

    .line 862
    :catch_0
    move-exception v0

    .line 863
    goto :goto_14

    .line 864
    :catch_1
    move-exception v0

    .line 865
    move-object v13, v0

    .line 866
    move-object/from16 v12, v21

    .line 867
    .line 868
    goto :goto_15

    .line 869
    :catch_2
    move-exception v0

    .line 870
    move-object v15, v1

    .line 871
    move-object/from16 v20, v2

    .line 872
    .line 873
    move-object/from16 v16, v5

    .line 874
    .line 875
    move-object/from16 v17, v6

    .line 876
    .line 877
    move-object/from16 v21, v12

    .line 878
    .line 879
    :goto_14
    move-object v13, v0

    .line 880
    sget-object v0, Ljen;->a:Lxhg;

    .line 881
    .line 882
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 883
    .line 884
    .line 885
    move-result-object v7

    .line 886
    const-string v10, "updateBlocklistsMapInternal"

    .line 887
    .line 888
    const/16 v11, 0xac

    .line 889
    .line 890
    const-string v8, "Could not parse metadata file"

    .line 891
    .line 892
    const-string v9, "com/google/android/apps/inputmethod/libs/search/emoji/blocklist/BlocklistsDataWrapper"

    .line 893
    .line 894
    move-object/from16 v12, v21

    .line 895
    .line 896
    invoke-static/range {v7 .. v13}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 897
    .line 898
    .line 899
    goto :goto_16

    .line 900
    :catch_3
    move-exception v0

    .line 901
    move-object v15, v1

    .line 902
    move-object/from16 v20, v2

    .line 903
    .line 904
    move-object/from16 v16, v5

    .line 905
    .line 906
    move-object/from16 v17, v6

    .line 907
    .line 908
    move-object v13, v0

    .line 909
    :goto_15
    sget-object v0, Ljen;->a:Lxhg;

    .line 910
    .line 911
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 912
    .line 913
    .line 914
    move-result-object v7

    .line 915
    const-string v10, "updateBlocklistsMapInternal"

    .line 916
    .line 917
    const/16 v11, 0xaa

    .line 918
    .line 919
    const-string v8, "Could not find metadata file"

    .line 920
    .line 921
    const-string v9, "com/google/android/apps/inputmethod/libs/search/emoji/blocklist/BlocklistsDataWrapper"

    .line 922
    .line 923
    invoke-static/range {v7 .. v13}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 924
    .line 925
    .line 926
    goto :goto_16

    .line 927
    :cond_11
    move-object v15, v1

    .line 928
    move-object/from16 v20, v2

    .line 929
    .line 930
    move-object/from16 v16, v5

    .line 931
    .line 932
    move-object/from16 v17, v6

    .line 933
    .line 934
    :goto_16
    move-object v1, v15

    .line 935
    move-object/from16 v5, v16

    .line 936
    .line 937
    move-object/from16 v6, v17

    .line 938
    .line 939
    move-object/from16 v2, v20

    .line 940
    .line 941
    goto/16 :goto_1

    .line 942
    .line 943
    :cond_12
    const/4 v6, 0x0

    .line 944
    invoke-virtual {v3}, Ljen;->b()V

    .line 945
    .line 946
    .line 947
    :goto_17
    move v7, v6

    .line 948
    :goto_18
    invoke-static {v7}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 949
    .line 950
    .line 951
    move-result-object v0

    .line 952
    return-object v0
.end method
