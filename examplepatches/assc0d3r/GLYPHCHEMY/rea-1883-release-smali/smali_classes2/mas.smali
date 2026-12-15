.class public final synthetic Lmas;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lyah;


# instance fields
.field public final synthetic a:Lmav;

.field public final synthetic b:Ljava/util/concurrent/atomic/AtomicReference;

.field public final synthetic c:Ljava/util/concurrent/atomic/AtomicReference;


# direct methods
.method public synthetic constructor <init>(Lmav;Ljava/util/concurrent/atomic/AtomicReference;Ljava/util/concurrent/atomic/AtomicReference;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lmas;->a:Lmav;

    .line 5
    .line 6
    iput-object p2, p0, Lmas;->b:Ljava/util/concurrent/atomic/AtomicReference;

    .line 7
    .line 8
    iput-object p3, p0, Lmas;->c:Ljava/util/concurrent/atomic/AtomicReference;

    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)Lycb;
    .locals 14

    .line 1
    check-cast p1, Lufn;

    .line 2
    .line 3
    invoke-virtual {p1}, Laaxe;->q()Laawz;

    .line 4
    .line 5
    .line 6
    move-result-object p1

    .line 7
    new-instance v0, Lfzb;

    .line 8
    .line 9
    const/4 v1, 0x5

    .line 10
    invoke-direct {v0, v1}, Lfzb;-><init>(I)V

    .line 11
    .line 12
    .line 13
    invoke-static {p1, v0}, Lmaw;->r(Laawz;Lwrm;)Ljava/util/List;

    .line 14
    .line 15
    .line 16
    invoke-virtual {p1}, Laawz;->J()Laaxe;

    .line 17
    .line 18
    .line 19
    move-result-object p1

    .line 20
    check-cast p1, Lufn;

    .line 21
    .line 22
    iget-object v0, p0, Lmas;->a:Lmav;

    .line 23
    .line 24
    invoke-interface {v0, p1}, Lmav;->a(Lufn;)Lwrl;

    .line 25
    .line 26
    .line 27
    move-result-object p1

    .line 28
    iget-object v0, p1, Lwrl;->b:Ljava/lang/Object;

    .line 29
    .line 30
    iget-object v1, p0, Lmas;->b:Ljava/util/concurrent/atomic/AtomicReference;

    .line 31
    .line 32
    invoke-virtual {v1, v0}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 33
    .line 34
    .line 35
    iget-object p1, p1, Lwrl;->a:Ljava/lang/Object;

    .line 36
    .line 37
    check-cast p1, Lufn;

    .line 38
    .line 39
    invoke-virtual {p1}, Laaxe;->q()Laawz;

    .line 40
    .line 41
    .line 42
    move-result-object p1

    .line 43
    :try_start_0
    new-instance v0, Ljava/util/HashSet;

    .line 44
    .line 45
    invoke-direct {v0}, Ljava/util/HashSet;-><init>()V

    .line 46
    .line 47
    .line 48
    new-instance v1, Ljava/util/HashSet;

    .line 49
    .line 50
    invoke-direct {v1}, Ljava/util/HashSet;-><init>()V

    .line 51
    .line 52
    .line 53
    new-instance v2, Ljava/util/HashSet;

    .line 54
    .line 55
    invoke-direct {v2}, Ljava/util/HashSet;-><init>()V

    .line 56
    .line 57
    .line 58
    new-instance v3, Ljava/util/HashSet;

    .line 59
    .line 60
    invoke-direct {v3}, Ljava/util/HashSet;-><init>()V

    .line 61
    .line 62
    .line 63
    new-instance v4, Ljava/util/HashSet;

    .line 64
    .line 65
    invoke-direct {v4}, Ljava/util/HashSet;-><init>()V

    .line 66
    .line 67
    .line 68
    new-instance v5, Ljava/util/concurrent/atomic/AtomicReference;

    .line 69
    .line 70
    invoke-direct {v5}, Ljava/util/concurrent/atomic/AtomicReference;-><init>()V

    .line 71
    .line 72
    .line 73
    new-instance v6, Lmap;

    .line 74
    .line 75
    const/4 v7, 0x0

    .line 76
    invoke-direct {v6, v5, v7}, Lmap;-><init>(Ljava/lang/Object;I)V

    .line 77
    .line 78
    .line 79
    new-instance v7, Ljava/util/ArrayList;

    .line 80
    .line 81
    invoke-direct {v7}, Ljava/util/ArrayList;-><init>()V

    .line 82
    .line 83
    .line 84
    iget-object v8, p1, Laawz;->b:Laaxe;

    .line 85
    .line 86
    check-cast v8, Lufn;

    .line 87
    .line 88
    iget-object v8, v8, Lufn;->b:Laaxu;

    .line 89
    .line 90
    invoke-static {v8}, Lj$/util/DesugarCollections;->unmodifiableList(Ljava/util/List;)Ljava/util/List;

    .line 91
    .line 92
    .line 93
    move-result-object v8

    .line 94
    invoke-interface {v8}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 95
    .line 96
    .line 97
    move-result-object v8

    .line 98
    :goto_0
    invoke-interface {v8}, Ljava/util/Iterator;->hasNext()Z

    .line 99
    .line 100
    .line 101
    move-result v9

    .line 102
    if-eqz v9, :cond_25

    .line 103
    .line 104
    invoke-interface {v8}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 105
    .line 106
    .line 107
    move-result-object v9

    .line 108
    check-cast v9, Lufm;

    .line 109
    .line 110
    iget-object v10, v9, Lufm;->e:Ljava/lang/String;

    .line 111
    .line 112
    invoke-virtual {v10}, Ljava/lang/String;->isEmpty()Z

    .line 113
    .line 114
    .line 115
    move-result v10

    .line 116
    if-eqz v10, :cond_0

    .line 117
    .line 118
    const-string v9, "Empty app package name"

    .line 119
    .line 120
    invoke-static {v6, v9}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Consumer;Ljava/lang/Object;)V

    .line 121
    .line 122
    .line 123
    goto/16 :goto_d

    .line 124
    .line 125
    :cond_0
    iget-object v10, v9, Lufm;->f:Ljava/lang/String;

    .line 126
    .line 127
    invoke-interface {v0, v10}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 128
    .line 129
    .line 130
    move-result v10

    .line 131
    if-nez v10, :cond_1

    .line 132
    .line 133
    const-string v9, "Duplicate session names"

    .line 134
    .line 135
    invoke-static {v6, v9}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Consumer;Ljava/lang/Object;)V

    .line 136
    .line 137
    .line 138
    goto/16 :goto_d

    .line 139
    .line 140
    :cond_1
    iget-object v10, v9, Lufm;->f:Ljava/lang/String;

    .line 141
    .line 142
    invoke-virtual {v10}, Ljava/lang/String;->isEmpty()Z

    .line 143
    .line 144
    .line 145
    move-result v10

    .line 146
    if-eqz v10, :cond_2

    .line 147
    .line 148
    const-string v9, "Empty session name"

    .line 149
    .line 150
    invoke-static {v6, v9}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Consumer;Ljava/lang/Object;)V

    .line 151
    .line 152
    .line 153
    goto/16 :goto_d

    .line 154
    .line 155
    :cond_2
    iget v10, v9, Lufm;->g:I

    .line 156
    .line 157
    invoke-static {v10}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 158
    .line 159
    .line 160
    move-result-object v10

    .line 161
    invoke-interface {v4, v10}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 162
    .line 163
    .line 164
    move-result v10

    .line 165
    if-nez v10, :cond_3

    .line 166
    .line 167
    const-string v9, "Duplicate job IDs"

    .line 168
    .line 169
    invoke-static {v6, v9}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Consumer;Ljava/lang/Object;)V

    .line 170
    .line 171
    .line 172
    goto/16 :goto_d

    .line 173
    .line 174
    :cond_3
    iget v10, v9, Lufm;->g:I

    .line 175
    .line 176
    if-nez v10, :cond_4

    .line 177
    .line 178
    const-string v9, "Job ID == 0"

    .line 179
    .line 180
    invoke-static {v6, v9}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Consumer;Ljava/lang/Object;)V

    .line 181
    .line 182
    .line 183
    goto/16 :goto_d

    .line 184
    .line 185
    :cond_4
    iget v10, v9, Lufm;->c:I

    .line 186
    .line 187
    const/4 v11, 0x4

    .line 188
    if-ne v10, v11, :cond_6

    .line 189
    .line 190
    if-ne v10, v11, :cond_5

    .line 191
    .line 192
    iget-object v10, v9, Lufm;->d:Ljava/lang/Object;

    .line 193
    .line 194
    check-cast v10, Lufg;

    .line 195
    .line 196
    goto :goto_1

    .line 197
    :cond_5
    sget-object v10, Lufg;->a:Lufg;

    .line 198
    .line 199
    :goto_1
    iget-object v10, v10, Lufg;->c:Ljava/lang/String;

    .line 200
    .line 201
    invoke-virtual {v10}, Ljava/lang/String;->isEmpty()Z

    .line 202
    .line 203
    .line 204
    move-result v10

    .line 205
    if-eqz v10, :cond_6

    .line 206
    .line 207
    const-string v9, "Empty population name"

    .line 208
    .line 209
    invoke-static {v6, v9}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Consumer;Ljava/lang/Object;)V

    .line 210
    .line 211
    .line 212
    goto/16 :goto_d

    .line 213
    .line 214
    :cond_6
    iget v10, v9, Lufm;->c:I

    .line 215
    .line 216
    if-ne v10, v11, :cond_8

    .line 217
    .line 218
    if-ne v10, v11, :cond_7

    .line 219
    .line 220
    iget-object v10, v9, Lufm;->d:Ljava/lang/Object;

    .line 221
    .line 222
    check-cast v10, Lufg;

    .line 223
    .line 224
    goto :goto_2

    .line 225
    :cond_7
    sget-object v10, Lufg;->a:Lufg;

    .line 226
    .line 227
    :goto_2
    iget-object v10, v10, Lufg;->c:Ljava/lang/String;

    .line 228
    .line 229
    invoke-interface {v1, v10}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 230
    .line 231
    .line 232
    move-result v10

    .line 233
    if-nez v10, :cond_8

    .line 234
    .line 235
    const-string v9, "Duplicate population names"

    .line 236
    .line 237
    invoke-static {v6, v9}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Consumer;Ljava/lang/Object;)V

    .line 238
    .line 239
    .line 240
    goto/16 :goto_d

    .line 241
    .line 242
    :cond_8
    iget v10, v9, Lufm;->c:I

    .line 243
    .line 244
    const/16 v11, 0xd

    .line 245
    .line 246
    if-ne v10, v11, :cond_a

    .line 247
    .line 248
    if-ne v10, v11, :cond_9

    .line 249
    .line 250
    iget-object v10, v9, Lufm;->d:Ljava/lang/Object;

    .line 251
    .line 252
    check-cast v10, Lufi;

    .line 253
    .line 254
    goto :goto_3

    .line 255
    :cond_9
    sget-object v10, Lufi;->a:Lufi;

    .line 256
    .line 257
    :goto_3
    iget-object v10, v10, Lufi;->c:Ljava/lang/String;

    .line 258
    .line 259
    invoke-virtual {v10}, Ljava/lang/String;->isEmpty()Z

    .line 260
    .line 261
    .line 262
    move-result v10

    .line 263
    if-eqz v10, :cond_a

    .line 264
    .line 265
    const-string v9, "Missing personlization plan URI"

    .line 266
    .line 267
    invoke-static {v6, v9}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Consumer;Ljava/lang/Object;)V

    .line 268
    .line 269
    .line 270
    goto/16 :goto_d

    .line 271
    .line 272
    :cond_a
    iget v10, v9, Lufm;->c:I

    .line 273
    .line 274
    if-ne v10, v11, :cond_c

    .line 275
    .line 276
    if-ne v10, v11, :cond_b

    .line 277
    .line 278
    iget-object v10, v9, Lufm;->d:Ljava/lang/Object;

    .line 279
    .line 280
    check-cast v10, Lufi;

    .line 281
    .line 282
    goto :goto_4

    .line 283
    :cond_b
    sget-object v10, Lufi;->a:Lufi;

    .line 284
    .line 285
    :goto_4
    iget-object v10, v10, Lufi;->d:Ljava/lang/String;

    .line 286
    .line 287
    invoke-virtual {v10}, Ljava/lang/String;->isEmpty()Z

    .line 288
    .line 289
    .line 290
    move-result v10

    .line 291
    if-nez v10, :cond_c

    .line 292
    .line 293
    const-string v9, "Initial params is set for PersonalizedOptions, but it\'s no longer supported."

    .line 294
    .line 295
    invoke-static {v6, v9}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Consumer;Ljava/lang/Object;)V

    .line 296
    .line 297
    .line 298
    goto/16 :goto_d

    .line 299
    .line 300
    :cond_c
    iget v10, v9, Lufm;->c:I

    .line 301
    .line 302
    if-ne v10, v11, :cond_f

    .line 303
    .line 304
    if-ne v10, v11, :cond_d

    .line 305
    .line 306
    iget-object v10, v9, Lufm;->d:Ljava/lang/Object;

    .line 307
    .line 308
    check-cast v10, Lufi;

    .line 309
    .line 310
    goto :goto_5

    .line 311
    :cond_d
    sget-object v10, Lufi;->a:Lufi;

    .line 312
    .line 313
    :goto_5
    iget-object v10, v10, Lufi;->g:Ljava/lang/String;

    .line 314
    .line 315
    invoke-virtual {v10}, Ljava/lang/String;->isEmpty()Z

    .line 316
    .line 317
    .line 318
    move-result v10

    .line 319
    if-eqz v10, :cond_f

    .line 320
    .line 321
    iget v10, v9, Lufm;->c:I

    .line 322
    .line 323
    if-ne v10, v11, :cond_e

    .line 324
    .line 325
    iget-object v10, v9, Lufm;->d:Ljava/lang/Object;

    .line 326
    .line 327
    check-cast v10, Lufi;

    .line 328
    .line 329
    goto :goto_6

    .line 330
    :cond_e
    sget-object v10, Lufi;->a:Lufi;

    .line 331
    .line 332
    :goto_6
    iget-object v10, v10, Lufi;->h:Laaxu;

    .line 333
    .line 334
    invoke-interface {v10}, Ljava/util/List;->isEmpty()Z

    .line 335
    .line 336
    .line 337
    move-result v10

    .line 338
    if-eqz v10, :cond_f

    .line 339
    .line 340
    const-string v9, "Missing input directory and input resources."

    .line 341
    .line 342
    invoke-static {v6, v9}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Consumer;Ljava/lang/Object;)V

    .line 343
    .line 344
    .line 345
    goto/16 :goto_d

    .line 346
    .line 347
    :cond_f
    iget v10, v9, Lufm;->c:I

    .line 348
    .line 349
    if-ne v10, v11, :cond_12

    .line 350
    .line 351
    if-ne v10, v11, :cond_10

    .line 352
    .line 353
    iget-object v10, v9, Lufm;->d:Ljava/lang/Object;

    .line 354
    .line 355
    check-cast v10, Lufi;

    .line 356
    .line 357
    goto :goto_7

    .line 358
    :cond_10
    sget-object v10, Lufi;->a:Lufi;

    .line 359
    .line 360
    :goto_7
    iget-object v10, v10, Lufi;->c:Ljava/lang/String;

    .line 361
    .line 362
    iget v12, v9, Lufm;->c:I

    .line 363
    .line 364
    if-ne v12, v11, :cond_11

    .line 365
    .line 366
    iget-object v12, v9, Lufm;->d:Ljava/lang/Object;

    .line 367
    .line 368
    check-cast v12, Lufi;

    .line 369
    .line 370
    goto :goto_8

    .line 371
    :cond_11
    sget-object v12, Lufi;->a:Lufi;

    .line 372
    .line 373
    :goto_8
    iget-object v12, v12, Lufi;->g:Ljava/lang/String;

    .line 374
    .line 375
    new-instance v13, Lwrl;

    .line 376
    .line 377
    invoke-direct {v13, v10, v12}, Lwrl;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 378
    .line 379
    .line 380
    invoke-interface {v2, v13}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 381
    .line 382
    .line 383
    move-result v10

    .line 384
    if-nez v10, :cond_12

    .line 385
    .line 386
    const-string v9, "Duplicate (personalization plan, input directory)"

    .line 387
    .line 388
    invoke-static {v6, v9}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Consumer;Ljava/lang/Object;)V

    .line 389
    .line 390
    .line 391
    goto/16 :goto_d

    .line 392
    .line 393
    :cond_12
    iget v10, v9, Lufm;->c:I

    .line 394
    .line 395
    if-ne v10, v11, :cond_14

    .line 396
    .line 397
    if-ne v10, v11, :cond_13

    .line 398
    .line 399
    iget-object v10, v9, Lufm;->d:Ljava/lang/Object;

    .line 400
    .line 401
    check-cast v10, Lufi;

    .line 402
    .line 403
    goto :goto_9

    .line 404
    :cond_13
    sget-object v10, Lufi;->a:Lufi;

    .line 405
    .line 406
    :goto_9
    iget-object v10, v10, Lufi;->e:Ljava/lang/String;

    .line 407
    .line 408
    invoke-virtual {v10}, Ljava/lang/String;->isEmpty()Z

    .line 409
    .line 410
    .line 411
    move-result v10

    .line 412
    if-eqz v10, :cond_14

    .line 413
    .line 414
    const-string v9, "Missing output directory"

    .line 415
    .line 416
    invoke-static {v6, v9}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Consumer;Ljava/lang/Object;)V

    .line 417
    .line 418
    .line 419
    goto/16 :goto_d

    .line 420
    .line 421
    :cond_14
    iget v10, v9, Lufm;->c:I

    .line 422
    .line 423
    if-ne v10, v11, :cond_16

    .line 424
    .line 425
    if-ne v10, v11, :cond_15

    .line 426
    .line 427
    iget-object v10, v9, Lufm;->d:Ljava/lang/Object;

    .line 428
    .line 429
    check-cast v10, Lufi;

    .line 430
    .line 431
    goto :goto_a

    .line 432
    :cond_15
    sget-object v10, Lufi;->a:Lufi;

    .line 433
    .line 434
    :goto_a
    iget-object v10, v10, Lufi;->e:Ljava/lang/String;

    .line 435
    .line 436
    invoke-interface {v3, v10}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 437
    .line 438
    .line 439
    move-result v10

    .line 440
    if-nez v10, :cond_16

    .line 441
    .line 442
    const-string v9, "Duplicate output directory"

    .line 443
    .line 444
    invoke-static {v6, v9}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Consumer;Ljava/lang/Object;)V

    .line 445
    .line 446
    .line 447
    goto/16 :goto_d

    .line 448
    .line 449
    :cond_16
    iget v10, v9, Lufm;->c:I

    .line 450
    .line 451
    if-ne v10, v11, :cond_17

    .line 452
    .line 453
    iget-object v10, v9, Lufm;->d:Ljava/lang/Object;

    .line 454
    .line 455
    check-cast v10, Lufi;

    .line 456
    .line 457
    goto :goto_b

    .line 458
    :cond_17
    sget-object v10, Lufi;->a:Lufi;

    .line 459
    .line 460
    :goto_b
    iget-object v10, v10, Lufi;->f:Lufl;

    .line 461
    .line 462
    if-nez v10, :cond_18

    .line 463
    .line 464
    sget-object v10, Lufl;->a:Lufl;

    .line 465
    .line 466
    :cond_18
    iget v10, v10, Lufl;->c:I

    .line 467
    .line 468
    invoke-static {v10}, La;->au(I)I

    .line 469
    .line 470
    .line 471
    move-result v10

    .line 472
    if-eqz v10, :cond_1a

    .line 473
    .line 474
    const/4 v12, 0x3

    .line 475
    if-ne v10, v12, :cond_1a

    .line 476
    .line 477
    iget v10, v9, Lufm;->c:I

    .line 478
    .line 479
    if-ne v10, v11, :cond_19

    .line 480
    .line 481
    iget-object v10, v9, Lufm;->d:Ljava/lang/Object;

    .line 482
    .line 483
    check-cast v10, Lufi;

    .line 484
    .line 485
    goto :goto_c

    .line 486
    :cond_19
    sget-object v10, Lufi;->a:Lufi;

    .line 487
    .line 488
    :goto_c
    invoke-static {v10}, Lmaw;->b(Lufi;)J

    .line 489
    .line 490
    .line 491
    move-result-wide v10

    .line 492
    const-wide/16 v12, 0x0

    .line 493
    .line 494
    cmp-long v10, v10, v12

    .line 495
    .line 496
    if-gtz v10, :cond_1a

    .line 497
    .line 498
    const-string v9, "Invalid value for user defined minimum training interval"

    .line 499
    .line 500
    invoke-static {v6, v9}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Consumer;Ljava/lang/Object;)V

    .line 501
    .line 502
    .line 503
    goto/16 :goto_d

    .line 504
    .line 505
    :cond_1a
    iget v10, v9, Lufm;->b:I

    .line 506
    .line 507
    and-int/lit8 v10, v10, 0x1

    .line 508
    .line 509
    if-eqz v10, :cond_24

    .line 510
    .line 511
    iget-object v10, v9, Lufm;->h:Laazg;

    .line 512
    .line 513
    if-nez v10, :cond_1b

    .line 514
    .line 515
    sget-object v10, Laazg;->a:Laazg;

    .line 516
    .line 517
    :cond_1b
    sget-object v11, Labak;->a:Laazg;

    .line 518
    .line 519
    iget-wide v11, v10, Laazg;->b:J

    .line 520
    .line 521
    iget v10, v10, Laazg;->c:I

    .line 522
    .line 523
    invoke-static {v11, v12, v10}, Labak;->e(JI)Z

    .line 524
    .line 525
    .line 526
    move-result v10

    .line 527
    if-eqz v10, :cond_24

    .line 528
    .line 529
    iget v10, v9, Lufm;->b:I

    .line 530
    .line 531
    and-int/lit8 v11, v10, 0x2

    .line 532
    .line 533
    if-eqz v11, :cond_23

    .line 534
    .line 535
    iget-object v11, v9, Lufm;->i:Laazg;

    .line 536
    .line 537
    if-nez v11, :cond_1c

    .line 538
    .line 539
    sget-object v11, Laazg;->a:Laazg;

    .line 540
    .line 541
    :cond_1c
    iget-wide v12, v11, Laazg;->b:J

    .line 542
    .line 543
    iget v11, v11, Laazg;->c:I

    .line 544
    .line 545
    invoke-static {v12, v13, v11}, Labak;->e(JI)Z

    .line 546
    .line 547
    .line 548
    move-result v11

    .line 549
    if-eqz v11, :cond_23

    .line 550
    .line 551
    and-int/lit8 v11, v10, 0x4

    .line 552
    .line 553
    if-eqz v11, :cond_1e

    .line 554
    .line 555
    iget-object v11, v9, Lufm;->j:Laazg;

    .line 556
    .line 557
    if-nez v11, :cond_1d

    .line 558
    .line 559
    sget-object v11, Laazg;->a:Laazg;

    .line 560
    .line 561
    :cond_1d
    iget-wide v12, v11, Laazg;->b:J

    .line 562
    .line 563
    iget v11, v11, Laazg;->c:I

    .line 564
    .line 565
    invoke-static {v12, v13, v11}, Labak;->e(JI)Z

    .line 566
    .line 567
    .line 568
    move-result v11

    .line 569
    if-nez v11, :cond_1e

    .line 570
    .line 571
    const-string v9, "Invalid last run start time"

    .line 572
    .line 573
    invoke-static {v6, v9}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Consumer;Ljava/lang/Object;)V

    .line 574
    .line 575
    .line 576
    goto :goto_d

    .line 577
    :cond_1e
    and-int/lit8 v11, v10, 0x8

    .line 578
    .line 579
    if-eqz v11, :cond_20

    .line 580
    .line 581
    iget-object v11, v9, Lufm;->k:Laazg;

    .line 582
    .line 583
    if-nez v11, :cond_1f

    .line 584
    .line 585
    sget-object v11, Laazg;->a:Laazg;

    .line 586
    .line 587
    :cond_1f
    iget-wide v12, v11, Laazg;->b:J

    .line 588
    .line 589
    iget v11, v11, Laazg;->c:I

    .line 590
    .line 591
    invoke-static {v12, v13, v11}, Labak;->e(JI)Z

    .line 592
    .line 593
    .line 594
    move-result v11

    .line 595
    if-nez v11, :cond_20

    .line 596
    .line 597
    const-string v9, "Invalid last run end time"

    .line 598
    .line 599
    invoke-static {v6, v9}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Consumer;Ljava/lang/Object;)V

    .line 600
    .line 601
    .line 602
    goto :goto_d

    .line 603
    :cond_20
    and-int/lit8 v10, v10, 0x10

    .line 604
    .line 605
    if-eqz v10, :cond_22

    .line 606
    .line 607
    iget-object v10, v9, Lufm;->l:Laazg;

    .line 608
    .line 609
    if-nez v10, :cond_21

    .line 610
    .line 611
    sget-object v10, Laazg;->a:Laazg;

    .line 612
    .line 613
    :cond_21
    iget-wide v11, v10, Laazg;->b:J

    .line 614
    .line 615
    iget v10, v10, Laazg;->c:I

    .line 616
    .line 617
    invoke-static {v11, v12, v10}, Labak;->e(JI)Z

    .line 618
    .line 619
    .line 620
    move-result v10

    .line 621
    if-eqz v10, :cond_22

    .line 622
    .line 623
    invoke-interface {v7, v9}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 624
    .line 625
    .line 626
    goto :goto_d

    .line 627
    :cond_22
    const-string v9, "Missing/invalid earliest next run time"

    .line 628
    .line 629
    invoke-static {v6, v9}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Consumer;Ljava/lang/Object;)V

    .line 630
    .line 631
    .line 632
    goto :goto_d

    .line 633
    :cond_23
    const-string v9, "Missing/invalid last scheduled time"

    .line 634
    .line 635
    invoke-static {v6, v9}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Consumer;Ljava/lang/Object;)V

    .line 636
    .line 637
    .line 638
    goto :goto_d

    .line 639
    :cond_24
    const-string v9, "Missing/invalid creation time"

    .line 640
    .line 641
    invoke-static {v6, v9}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Consumer;Ljava/lang/Object;)V

    .line 642
    .line 643
    .line 644
    :goto_d
    goto/16 :goto_0

    .line 645
    .line 646
    :cond_25
    invoke-virtual {p1}, Laawz;->O()V

    .line 647
    .line 648
    .line 649
    iget-object v0, p1, Laawz;->b:Laaxe;

    .line 650
    .line 651
    check-cast v0, Lufn;

    .line 652
    .line 653
    sget-object v1, Laayr;->a:Laayr;

    .line 654
    .line 655
    iput-object v1, v0, Lufn;->b:Laaxu;

    .line 656
    .line 657
    invoke-virtual {p1, v7}, Laawz;->be(Ljava/lang/Iterable;)V

    .line 658
    .line 659
    .line 660
    invoke-virtual {v5}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 661
    .line 662
    .line 663
    move-result-object v0

    .line 664
    check-cast v0, Ljava/lang/IllegalStateException;

    .line 665
    .line 666
    if-eqz v0, :cond_26

    .line 667
    .line 668
    throw v0
    :try_end_0
    .catch Ljava/lang/IllegalStateException; {:try_start_0 .. :try_end_0} :catch_0

    .line 669
    :catch_0
    move-exception v0

    .line 670
    iget-object p0, p0, Lmas;->c:Ljava/util/concurrent/atomic/AtomicReference;

    .line 671
    .line 672
    invoke-virtual {p0, v0}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 673
    .line 674
    .line 675
    :cond_26
    invoke-virtual {p1}, Laawz;->J()Laaxe;

    .line 676
    .line 677
    .line 678
    move-result-object p0

    .line 679
    check-cast p0, Lufn;

    .line 680
    .line 681
    if-nez p0, :cond_27

    .line 682
    .line 683
    sget-object p0, Lybx;->a:Lycb;

    .line 684
    .line 685
    goto :goto_e

    .line 686
    :cond_27
    new-instance p1, Lybx;

    .line 687
    .line 688
    invoke-direct {p1, p0}, Lybx;-><init>(Ljava/lang/Object;)V

    .line 689
    .line 690
    .line 691
    move-object p0, p1

    .line 692
    :goto_e
    return-object p0
.end method
