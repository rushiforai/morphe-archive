.class public final synthetic Lhdg;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/concurrent/Callable;


# instance fields
.field public final synthetic a:Lhdi;

.field public final synthetic b:Llue;

.field public final synthetic c:Z


# direct methods
.method public synthetic constructor <init>(Lhdi;Llue;Z)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lhdg;->a:Lhdi;

    .line 5
    .line 6
    iput-object p2, p0, Lhdg;->b:Llue;

    .line 7
    .line 8
    iput-boolean p3, p0, Lhdg;->c:Z

    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method public final call()Ljava/lang/Object;
    .locals 14

    .line 1
    iget-boolean v0, p0, Lhdg;->c:Z

    .line 2
    .line 3
    const-string v1, "parseTfCheckpoint"

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    const-string v3, "com/google/android/apps/inputmethod/libs/expression/trainingcache/resulthandler/ExpressionPersonalizationEvaluationResultHandler"

    .line 7
    .line 8
    const-string v4, "ExpressionPersonalizationEvaluationResultHandler.java"

    .line 9
    .line 10
    if-nez v0, :cond_0

    .line 11
    .line 12
    sget-object p0, Lhdi;->a:Lxhg;

    .line 13
    .line 14
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 15
    .line 16
    .line 17
    move-result-object p0

    .line 18
    check-cast p0, Lxhd;

    .line 19
    .line 20
    const/16 v0, 0x7c

    .line 21
    .line 22
    invoke-interface {p0, v3, v1, v0, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    check-cast p0, Lxhd;

    .line 27
    .line 28
    const-string v0, "The task is not finished successfully."

    .line 29
    .line 30
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 31
    .line 32
    .line 33
    goto/16 :goto_0

    .line 34
    .line 35
    :cond_0
    iget-object v0, p0, Lhdg;->b:Llue;

    .line 36
    .line 37
    iget-object v0, v0, Llue;->j:Landroid/net/Uri;

    .line 38
    .line 39
    if-nez v0, :cond_1

    .line 40
    .line 41
    sget-object p0, Lhdi;->a:Lxhg;

    .line 42
    .line 43
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 44
    .line 45
    .line 46
    move-result-object p0

    .line 47
    check-cast p0, Lxhd;

    .line 48
    .line 49
    const/16 v0, 0x81

    .line 50
    .line 51
    invoke-interface {p0, v3, v1, v0, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 52
    .line 53
    .line 54
    move-result-object p0

    .line 55
    check-cast p0, Lxhd;

    .line 56
    .line 57
    const-string v0, "Output directory uri is null."

    .line 58
    .line 59
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 60
    .line 61
    .line 62
    goto/16 :goto_0

    .line 63
    .line 64
    :cond_1
    iget-object p0, p0, Lhdg;->a:Lhdi;

    .line 65
    .line 66
    iget-object p0, p0, Lhdi;->b:Landroid/content/Context;

    .line 67
    .line 68
    invoke-static {p0, v0}, Lnrp;->ah(Landroid/content/Context;Landroid/net/Uri;)Ljava/io/File;

    .line 69
    .line 70
    .line 71
    move-result-object p0

    .line 72
    new-instance v0, Ljava/io/File;

    .line 73
    .line 74
    const-string v5, "output.ckpt"

    .line 75
    .line 76
    invoke-direct {v0, p0, v5}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 77
    .line 78
    .line 79
    invoke-virtual {v0}, Ljava/io/File;->exists()Z

    .line 80
    .line 81
    .line 82
    move-result p0

    .line 83
    if-nez p0, :cond_2

    .line 84
    .line 85
    sget-object p0, Lhdi;->a:Lxhg;

    .line 86
    .line 87
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 88
    .line 89
    .line 90
    move-result-object p0

    .line 91
    check-cast p0, Lxhd;

    .line 92
    .line 93
    const/16 v0, 0x87

    .line 94
    .line 95
    invoke-interface {p0, v3, v1, v0, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 96
    .line 97
    .line 98
    move-result-object p0

    .line 99
    check-cast p0, Lxhd;

    .line 100
    .line 101
    const-string v0, "Checkpoint file not found."

    .line 102
    .line 103
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 104
    .line 105
    .line 106
    goto :goto_0

    .line 107
    :cond_2
    invoke-static {v0}, Lskp;->n(Ljava/io/File;)[B

    .line 108
    .line 109
    .line 110
    move-result-object p0

    .line 111
    if-nez p0, :cond_3

    .line 112
    .line 113
    sget-object p0, Lhdi;->a:Lxhg;

    .line 114
    .line 115
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 116
    .line 117
    .line 118
    move-result-object p0

    .line 119
    check-cast p0, Lxhd;

    .line 120
    .line 121
    const/16 v0, 0x8e

    .line 122
    .line 123
    invoke-interface {p0, v3, v1, v0, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 124
    .line 125
    .line 126
    move-result-object p0

    .line 127
    check-cast p0, Lxhd;

    .line 128
    .line 129
    const-string v0, "Failed to read serialized bytes."

    .line 130
    .line 131
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 132
    .line 133
    .line 134
    goto :goto_0

    .line 135
    :cond_3
    :try_start_0
    invoke-static {}, Laawt;->a()Laawt;

    .line 136
    .line 137
    .line 138
    move-result-object v0

    .line 139
    sget-object v5, Lzpb;->a:Lzpb;

    .line 140
    .line 141
    invoke-static {v5, p0, v0}, Laaxe;->x(Laaxe;[BLaawt;)Laaxe;

    .line 142
    .line 143
    .line 144
    move-result-object p0

    .line 145
    check-cast p0, Lzpb;

    .line 146
    .line 147
    if-nez p0, :cond_4

    .line 148
    .line 149
    sget-object p0, Lhdi;->a:Lxhg;

    .line 150
    .line 151
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 152
    .line 153
    .line 154
    move-result-object p0

    .line 155
    check-cast p0, Lxhd;

    .line 156
    .line 157
    const/16 v0, 0x96

    .line 158
    .line 159
    invoke-interface {p0, v3, v1, v0, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 160
    .line 161
    .line 162
    move-result-object p0

    .line 163
    check-cast p0, Lxhd;

    .line 164
    .line 165
    const-string v0, "Failed to parse serialized bytes."

    .line 166
    .line 167
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V
    :try_end_0
    .catch Laaya; {:try_start_0 .. :try_end_0} :catch_0

    .line 168
    .line 169
    .line 170
    goto :goto_0

    .line 171
    :catch_0
    move-exception v0

    .line 172
    move-object p0, v0

    .line 173
    sget-object v0, Lhdi;->a:Lxhg;

    .line 174
    .line 175
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 176
    .line 177
    .line 178
    move-result-object v0

    .line 179
    check-cast v0, Lxhd;

    .line 180
    .line 181
    const/16 v5, 0x9a

    .line 182
    .line 183
    invoke-interface {v0, v3, v1, v5, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 184
    .line 185
    .line 186
    move-result-object v0

    .line 187
    check-cast v0, Lxhd;

    .line 188
    .line 189
    const-string v1, "Failed to parse serialized bytes: %s"

    .line 190
    .line 191
    invoke-virtual {p0}, Laaya;->getMessage()Ljava/lang/String;

    .line 192
    .line 193
    .line 194
    move-result-object p0

    .line 195
    invoke-interface {v0, v1, p0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 196
    .line 197
    .line 198
    :goto_0
    move-object p0, v2

    .line 199
    :cond_4
    const-string v0, "handleResult"

    .line 200
    .line 201
    if-nez p0, :cond_5

    .line 202
    .line 203
    sget-object p0, Lhdi;->a:Lxhg;

    .line 204
    .line 205
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 206
    .line 207
    .line 208
    move-result-object p0

    .line 209
    check-cast p0, Lxhd;

    .line 210
    .line 211
    const/16 v1, 0x48

    .line 212
    .line 213
    invoke-interface {p0, v3, v0, v1, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 214
    .line 215
    .line 216
    move-result-object p0

    .line 217
    check-cast p0, Lxhd;

    .line 218
    .line 219
    const-string v0, "Failed to parse checkpoint."

    .line 220
    .line 221
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 222
    .line 223
    .line 224
    sget-object p0, Lcom/google/android/gms/common/api/Status;->c:Lcom/google/android/gms/common/api/Status;

    .line 225
    .line 226
    return-object p0

    .line 227
    :cond_5
    const-string v1, "actual_position"

    .line 228
    .line 229
    invoke-static {p0, v1}, Lhdi;->a(Lzpb;Ljava/lang/String;)Lwyx;

    .line 230
    .line 231
    .line 232
    move-result-object v1

    .line 233
    const-string v5, "predicted_position"

    .line 234
    .line 235
    invoke-static {p0, v5}, Lhdi;->a(Lzpb;Ljava/lang/String;)Lwyx;

    .line 236
    .line 237
    .line 238
    move-result-object v5

    .line 239
    const-string v6, "candidates_count"

    .line 240
    .line 241
    invoke-static {p0, v6}, Lhdi;->a(Lzpb;Ljava/lang/String;)Lwyx;

    .line 242
    .line 243
    .line 244
    move-result-object v6

    .line 245
    const-string v7, "tag"

    .line 246
    .line 247
    invoke-static {v7}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 248
    .line 249
    .line 250
    iget-object p0, p0, Lzpb;->b:Laayf;

    .line 251
    .line 252
    invoke-interface {p0, v7}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 253
    .line 254
    .line 255
    move-result-object p0

    .line 256
    check-cast p0, Laejg;

    .line 257
    .line 258
    if-eqz p0, :cond_6

    .line 259
    .line 260
    move-object v2, p0

    .line 261
    :cond_6
    const/4 p0, 0x4

    .line 262
    const-string v8, "extractStringList"

    .line 263
    .line 264
    if-nez v2, :cond_7

    .line 265
    .line 266
    sget-object v2, Lhdi;->a:Lxhg;

    .line 267
    .line 268
    invoke-virtual {v2}, Lxgw;->d()Lxhu;

    .line 269
    .line 270
    .line 271
    move-result-object v2

    .line 272
    check-cast v2, Lxhd;

    .line 273
    .line 274
    const/16 v9, 0xb9

    .line 275
    .line 276
    invoke-interface {v2, v3, v8, v9, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 277
    .line 278
    .line 279
    move-result-object v2

    .line 280
    check-cast v2, Lxhd;

    .line 281
    .line 282
    const-string v8, "Variable %s not found in checkpoint."

    .line 283
    .line 284
    invoke-interface {v2, v8, v7}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 285
    .line 286
    .line 287
    sget-object v2, Lxed;->a:Lwyx;

    .line 288
    .line 289
    goto :goto_2

    .line 290
    :cond_7
    iget-object v9, v2, Laejg;->e:Laaxu;

    .line 291
    .line 292
    invoke-interface {v9}, Ljava/util/List;->isEmpty()Z

    .line 293
    .line 294
    .line 295
    move-result v9

    .line 296
    if-nez v9, :cond_9

    .line 297
    .line 298
    new-instance v7, Lwys;

    .line 299
    .line 300
    invoke-direct {v7, p0}, Lwym;-><init>(I)V

    .line 301
    .line 302
    .line 303
    iget-object v2, v2, Laejg;->e:Laaxu;

    .line 304
    .line 305
    invoke-interface {v2}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 306
    .line 307
    .line 308
    move-result-object v2

    .line 309
    :goto_1
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 310
    .line 311
    .line 312
    move-result v8

    .line 313
    if-eqz v8, :cond_8

    .line 314
    .line 315
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 316
    .line 317
    .line 318
    move-result-object v8

    .line 319
    check-cast v8, Laawg;

    .line 320
    .line 321
    invoke-virtual {v8}, Laawg;->w()Ljava/lang/String;

    .line 322
    .line 323
    .line 324
    move-result-object v8

    .line 325
    invoke-virtual {v7, v8}, Lwys;->h(Ljava/lang/Object;)V

    .line 326
    .line 327
    .line 328
    goto :goto_1

    .line 329
    :cond_8
    invoke-virtual {v7}, Lwys;->g()Lwyx;

    .line 330
    .line 331
    .line 332
    move-result-object v2

    .line 333
    goto :goto_2

    .line 334
    :cond_9
    sget-object v2, Lhdi;->a:Lxhg;

    .line 335
    .line 336
    invoke-virtual {v2}, Lxgw;->d()Lxhu;

    .line 337
    .line 338
    .line 339
    move-result-object v2

    .line 340
    check-cast v2, Lxhd;

    .line 341
    .line 342
    const/16 v9, 0xc3

    .line 343
    .line 344
    invoke-interface {v2, v3, v8, v9, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 345
    .line 346
    .line 347
    move-result-object v2

    .line 348
    check-cast v2, Lxhd;

    .line 349
    .line 350
    const-string v8, "Variable %s does not contain string values."

    .line 351
    .line 352
    invoke-interface {v2, v8, v7}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 353
    .line 354
    .line 355
    sget-object v2, Lxed;->a:Lwyx;

    .line 356
    .line 357
    :goto_2
    invoke-virtual {v1}, Lwyx;->size()I

    .line 358
    .line 359
    .line 360
    move-result v7

    .line 361
    invoke-virtual {v5}, Lwyx;->size()I

    .line 362
    .line 363
    .line 364
    move-result v8

    .line 365
    if-ne v7, v8, :cond_c

    .line 366
    .line 367
    invoke-virtual {v1}, Lwyx;->size()I

    .line 368
    .line 369
    .line 370
    move-result v7

    .line 371
    invoke-virtual {v6}, Lwyx;->size()I

    .line 372
    .line 373
    .line 374
    move-result v8

    .line 375
    if-ne v7, v8, :cond_c

    .line 376
    .line 377
    invoke-virtual {v1}, Lwyx;->size()I

    .line 378
    .line 379
    .line 380
    move-result v7

    .line 381
    move-object v8, v2

    .line 382
    check-cast v8, Lxed;

    .line 383
    .line 384
    iget v8, v8, Lxed;->d:I

    .line 385
    .line 386
    if-ne v7, v8, :cond_c

    .line 387
    .line 388
    new-instance v7, Lwys;

    .line 389
    .line 390
    invoke-direct {v7, p0}, Lwym;-><init>(I)V

    .line 391
    .line 392
    .line 393
    const/4 p0, 0x0

    .line 394
    move v8, p0

    .line 395
    :goto_3
    invoke-virtual {v1}, Lwyx;->size()I

    .line 396
    .line 397
    .line 398
    move-result v9

    .line 399
    if-ge v8, v9, :cond_a

    .line 400
    .line 401
    new-instance v9, Lhdh;

    .line 402
    .line 403
    invoke-virtual {v1, v8}, Lwyx;->get(I)Ljava/lang/Object;

    .line 404
    .line 405
    .line 406
    move-result-object v10

    .line 407
    check-cast v10, Ljava/lang/Integer;

    .line 408
    .line 409
    invoke-virtual {v10}, Ljava/lang/Integer;->intValue()I

    .line 410
    .line 411
    .line 412
    move-result v10

    .line 413
    invoke-virtual {v5, v8}, Lwyx;->get(I)Ljava/lang/Object;

    .line 414
    .line 415
    .line 416
    move-result-object v11

    .line 417
    check-cast v11, Ljava/lang/Integer;

    .line 418
    .line 419
    invoke-virtual {v11}, Ljava/lang/Integer;->intValue()I

    .line 420
    .line 421
    .line 422
    move-result v11

    .line 423
    invoke-virtual {v6, v8}, Lwyx;->get(I)Ljava/lang/Object;

    .line 424
    .line 425
    .line 426
    move-result-object v12

    .line 427
    check-cast v12, Ljava/lang/Integer;

    .line 428
    .line 429
    invoke-virtual {v12}, Ljava/lang/Integer;->intValue()I

    .line 430
    .line 431
    .line 432
    move-result v12

    .line 433
    invoke-virtual {v2, v8}, Lwyx;->get(I)Ljava/lang/Object;

    .line 434
    .line 435
    .line 436
    move-result-object v13

    .line 437
    check-cast v13, Ljava/lang/String;

    .line 438
    .line 439
    invoke-direct {v9, v10, v11, v12, v13}, Lhdh;-><init>(IIILjava/lang/String;)V

    .line 440
    .line 441
    .line 442
    invoke-virtual {v7, v9}, Lwys;->h(Ljava/lang/Object;)V

    .line 443
    .line 444
    .line 445
    add-int/lit8 v8, v8, 0x1

    .line 446
    .line 447
    goto :goto_3

    .line 448
    :cond_a
    invoke-virtual {v7}, Lwys;->g()Lwyx;

    .line 449
    .line 450
    .line 451
    move-result-object v1

    .line 452
    sget-object v2, Lhdi;->a:Lxhg;

    .line 453
    .line 454
    invoke-virtual {v2}, Lxgw;->b()Lxhu;

    .line 455
    .line 456
    .line 457
    move-result-object v5

    .line 458
    check-cast v5, Lxhd;

    .line 459
    .line 460
    const/16 v6, 0x6c

    .line 461
    .line 462
    invoke-interface {v5, v3, v0, v6, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 463
    .line 464
    .line 465
    move-result-object v5

    .line 466
    check-cast v5, Lxhd;

    .line 467
    .line 468
    move-object v6, v1

    .line 469
    check-cast v6, Lxed;

    .line 470
    .line 471
    iget v6, v6, Lxed;->d:I

    .line 472
    .line 473
    const-string v7, "Extracted %d evaluation results"

    .line 474
    .line 475
    invoke-interface {v5, v7, v6}, Lxhd;->u(Ljava/lang/String;I)V

    .line 476
    .line 477
    .line 478
    :goto_4
    if-ge p0, v6, :cond_b

    .line 479
    .line 480
    invoke-interface {v1, p0}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 481
    .line 482
    .line 483
    move-result-object v5

    .line 484
    check-cast v5, Lhdh;

    .line 485
    .line 486
    invoke-virtual {v2}, Lxgw;->b()Lxhu;

    .line 487
    .line 488
    .line 489
    move-result-object v7

    .line 490
    check-cast v7, Lxhd;

    .line 491
    .line 492
    const/16 v8, 0x6e

    .line 493
    .line 494
    invoke-interface {v7, v3, v0, v8, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 495
    .line 496
    .line 497
    move-result-object v7

    .line 498
    check-cast v7, Lxhd;

    .line 499
    .line 500
    const-string v8, "Result: %s"

    .line 501
    .line 502
    invoke-interface {v7, v8, v5}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 503
    .line 504
    .line 505
    add-int/lit8 p0, p0, 0x1

    .line 506
    .line 507
    goto :goto_4

    .line 508
    :cond_b
    sget-object p0, Lcom/google/android/gms/common/api/Status;->a:Lcom/google/android/gms/common/api/Status;

    .line 509
    .line 510
    goto :goto_5

    .line 511
    :cond_c
    sget-object p0, Lhdi;->a:Lxhg;

    .line 512
    .line 513
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 514
    .line 515
    .line 516
    move-result-object p0

    .line 517
    check-cast p0, Lxhd;

    .line 518
    .line 519
    const/16 v7, 0x57

    .line 520
    .line 521
    invoke-interface {p0, v3, v0, v7, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 522
    .line 523
    .line 524
    move-result-object p0

    .line 525
    move-object v7, p0

    .line 526
    check-cast v7, Lxhd;

    .line 527
    .line 528
    invoke-virtual {v1}, Lwyx;->size()I

    .line 529
    .line 530
    .line 531
    move-result p0

    .line 532
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 533
    .line 534
    .line 535
    move-result-object v9

    .line 536
    invoke-virtual {v5}, Lwyx;->size()I

    .line 537
    .line 538
    .line 539
    move-result p0

    .line 540
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 541
    .line 542
    .line 543
    move-result-object v10

    .line 544
    invoke-virtual {v6}, Lwyx;->size()I

    .line 545
    .line 546
    .line 547
    move-result p0

    .line 548
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 549
    .line 550
    .line 551
    move-result-object v11

    .line 552
    check-cast v2, Lxed;

    .line 553
    .line 554
    iget p0, v2, Lxed;->d:I

    .line 555
    .line 556
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 557
    .line 558
    .line 559
    move-result-object v12

    .line 560
    const-string v8, "Extracted lists have mismatched sizes: actual=%d, predicted=%d, candidates=%d, tag=%d"

    .line 561
    .line 562
    invoke-interface/range {v7 .. v12}, Lxhd;->P(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 563
    .line 564
    .line 565
    sget-object p0, Lcom/google/android/gms/common/api/Status;->c:Lcom/google/android/gms/common/api/Status;

    .line 566
    .line 567
    :goto_5
    return-object p0
.end method
