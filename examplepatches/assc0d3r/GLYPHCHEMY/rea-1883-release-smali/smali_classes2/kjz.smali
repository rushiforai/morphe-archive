.class public final synthetic Lkjz;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lwqz;


# instance fields
.field public final synthetic a:Lkkj;

.field public final synthetic b:Z

.field public final synthetic c:Ljava/util/LinkedHashSet;

.field public final synthetic d:Lwyx;


# direct methods
.method public synthetic constructor <init>(Lkkj;ZLjava/util/LinkedHashSet;Lwyx;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lkjz;->a:Lkkj;

    .line 5
    .line 6
    iput-boolean p2, p0, Lkjz;->b:Z

    .line 7
    .line 8
    iput-object p3, p0, Lkjz;->c:Ljava/util/LinkedHashSet;

    .line 9
    .line 10
    iput-object p4, p0, Lkjz;->d:Lwyx;

    .line 11
    .line 12
    return-void
.end method


# virtual methods
.method public final apply(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 20

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    move-object/from16 v0, p1

    .line 4
    .line 5
    check-cast v0, Lkkg;

    .line 6
    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    iget-object v2, v0, Lkkg;->a:Lwyx;

    .line 10
    .line 11
    goto :goto_0

    .line 12
    :cond_0
    sget-object v2, Lxed;->a:Lwyx;

    .line 13
    .line 14
    :goto_0
    iget-boolean v3, v1, Lkjz;->b:Z

    .line 15
    .line 16
    iget-object v4, v1, Lkjz;->a:Lkkj;

    .line 17
    .line 18
    const-string v5, "com/google/android/apps/inputmethod/libs/trainingcache/resulthandler/UserDictionaryTypoLcResultHandler"

    .line 19
    .line 20
    const/4 v6, 0x0

    .line 21
    if-eqz v3, :cond_4

    .line 22
    .line 23
    if-eqz v0, :cond_4

    .line 24
    .line 25
    iget-object v0, v0, Lkkg;->b:Lwyx;

    .line 26
    .line 27
    const-string v12, "UserDictionaryTypoLcResultHandler.java"

    .line 28
    .line 29
    invoke-virtual {v0}, Lwyx;->isEmpty()Z

    .line 30
    .line 31
    .line 32
    move-result v3

    .line 33
    if-nez v3, :cond_4

    .line 34
    .line 35
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 36
    .line 37
    .line 38
    move-result v3

    .line 39
    move v7, v6

    .line 40
    :goto_1
    iget-object v8, v1, Lkjz;->c:Ljava/util/LinkedHashSet;

    .line 41
    .line 42
    if-ge v7, v3, :cond_2

    .line 43
    .line 44
    invoke-interface {v0, v7}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 45
    .line 46
    .line 47
    move-result-object v9

    .line 48
    check-cast v9, Ljava/lang/String;

    .line 49
    .line 50
    invoke-virtual {v9}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 51
    .line 52
    .line 53
    move-result-object v9

    .line 54
    invoke-static {v9}, Lwcs;->z(Ljava/lang/String;)Ljava/lang/String;

    .line 55
    .line 56
    .line 57
    move-result-object v9

    .line 58
    invoke-virtual {v9}, Ljava/lang/String;->isEmpty()Z

    .line 59
    .line 60
    .line 61
    move-result v10

    .line 62
    if-nez v10, :cond_1

    .line 63
    .line 64
    invoke-virtual {v8, v9}, Ljava/util/LinkedHashSet;->remove(Ljava/lang/Object;)Z

    .line 65
    .line 66
    .line 67
    invoke-virtual {v8, v9}, Ljava/util/LinkedHashSet;->add(Ljava/lang/Object;)Z

    .line 68
    .line 69
    .line 70
    :cond_1
    add-int/lit8 v7, v7, 0x1

    .line 71
    .line 72
    goto :goto_1

    .line 73
    :cond_2
    invoke-virtual {v8}, Ljava/util/LinkedHashSet;->iterator()Ljava/util/Iterator;

    .line 74
    .line 75
    .line 76
    move-result-object v3

    .line 77
    :goto_2
    invoke-virtual {v8}, Ljava/util/LinkedHashSet;->size()I

    .line 78
    .line 79
    .line 80
    move-result v7

    .line 81
    const/16 v9, 0x1388

    .line 82
    .line 83
    if-le v7, v9, :cond_3

    .line 84
    .line 85
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 86
    .line 87
    .line 88
    move-result v7

    .line 89
    if-eqz v7, :cond_3

    .line 90
    .line 91
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 92
    .line 93
    .line 94
    invoke-interface {v3}, Ljava/util/Iterator;->remove()V

    .line 95
    .line 96
    .line 97
    goto :goto_2

    .line 98
    :cond_3
    :try_start_0
    iget-object v3, v4, Lkkj;->c:Landroid/content/Context;

    .line 99
    .line 100
    const/4 v7, 0x0

    .line 101
    invoke-static {v3, v7}, Lqzm;->H(Landroid/content/Context;Ljava/lang/String;)Lqzm;

    .line 102
    .line 103
    .line 104
    move-result-object v3

    .line 105
    const-string v7, "pref_key_user_dictionary_typo_audited_words"

    .line 106
    .line 107
    const/16 v9, 0xa

    .line 108
    .line 109
    invoke-static {v9}, Lwrg;->d(C)Lwrg;

    .line 110
    .line 111
    .line 112
    move-result-object v9

    .line 113
    invoke-virtual {v9, v8}, Lwrg;->b(Ljava/lang/Iterable;)Ljava/lang/String;

    .line 114
    .line 115
    .line 116
    move-result-object v9

    .line 117
    invoke-virtual {v3, v7, v9}, Lcgm;->i(Ljava/lang/String;Ljava/lang/String;)V

    .line 118
    .line 119
    .line 120
    sget-object v3, Lkkj;->a:Lxhg;

    .line 121
    .line 122
    invoke-virtual {v3}, Lxgw;->b()Lxhu;

    .line 123
    .line 124
    .line 125
    move-result-object v3

    .line 126
    check-cast v3, Lxhd;

    .line 127
    .line 128
    const-string v7, "rememberAuditedWords"

    .line 129
    .line 130
    const/16 v9, 0x1f3

    .line 131
    .line 132
    invoke-interface {v3, v5, v7, v9, v12}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 133
    .line 134
    .line 135
    move-result-object v3

    .line 136
    check-cast v3, Lxhd;

    .line 137
    .line 138
    const-string v7, "[UserDictionaryTypoLc] Remembered %d newly audited words (%d total)."

    .line 139
    .line 140
    invoke-virtual {v0}, Lwyx;->size()I

    .line 141
    .line 142
    .line 143
    move-result v0

    .line 144
    invoke-virtual {v8}, Ljava/util/LinkedHashSet;->size()I

    .line 145
    .line 146
    .line 147
    move-result v8

    .line 148
    invoke-interface {v3, v7, v0, v8}, Lxhd;->z(Ljava/lang/String;II)V
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_0

    .line 149
    .line 150
    .line 151
    goto :goto_3

    .line 152
    :catch_0
    move-exception v0

    .line 153
    move-object v13, v0

    .line 154
    sget-object v0, Lkkj;->a:Lxhg;

    .line 155
    .line 156
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 157
    .line 158
    .line 159
    move-result-object v7

    .line 160
    const-string v10, "rememberAuditedWords"

    .line 161
    .line 162
    const/16 v11, 0x1f7

    .line 163
    .line 164
    const-string v8, "[UserDictionaryTypoLc] Failed to persist remembered audited words."

    .line 165
    .line 166
    const-string v9, "com/google/android/apps/inputmethod/libs/trainingcache/resulthandler/UserDictionaryTypoLcResultHandler"

    .line 167
    .line 168
    invoke-static/range {v7 .. v13}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 169
    .line 170
    .line 171
    :cond_4
    :goto_3
    iget-object v0, v1, Lkjz;->d:Lwyx;

    .line 172
    .line 173
    new-instance v1, Ljava/util/HashSet;

    .line 174
    .line 175
    invoke-direct {v1}, Ljava/util/HashSet;-><init>()V

    .line 176
    .line 177
    .line 178
    new-instance v3, Lwys;

    .line 179
    .line 180
    const/4 v7, 0x4

    .line 181
    invoke-direct {v3, v7}, Lwym;-><init>(I)V

    .line 182
    .line 183
    .line 184
    move v7, v6

    .line 185
    :goto_4
    move-object v8, v0

    .line 186
    check-cast v8, Lxed;

    .line 187
    .line 188
    iget v8, v8, Lxed;->d:I

    .line 189
    .line 190
    if-ge v7, v8, :cond_6

    .line 191
    .line 192
    invoke-interface {v0, v7}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 193
    .line 194
    .line 195
    move-result-object v8

    .line 196
    check-cast v8, Ljava/lang/String;

    .line 197
    .line 198
    invoke-static {v8}, Lwcs;->z(Ljava/lang/String;)Ljava/lang/String;

    .line 199
    .line 200
    .line 201
    move-result-object v9

    .line 202
    invoke-interface {v1, v9}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 203
    .line 204
    .line 205
    move-result v9

    .line 206
    if-eqz v9, :cond_5

    .line 207
    .line 208
    invoke-virtual {v3, v8}, Lwys;->h(Ljava/lang/Object;)V

    .line 209
    .line 210
    .line 211
    :cond_5
    add-int/lit8 v7, v7, 0x1

    .line 212
    .line 213
    goto :goto_4

    .line 214
    :cond_6
    invoke-interface {v2}, Ljava/util/List;->size()I

    .line 215
    .line 216
    .line 217
    move-result v0

    .line 218
    move v7, v6

    .line 219
    :goto_5
    if-ge v7, v0, :cond_8

    .line 220
    .line 221
    invoke-interface {v2, v7}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 222
    .line 223
    .line 224
    move-result-object v9

    .line 225
    check-cast v9, Ljava/lang/String;

    .line 226
    .line 227
    invoke-static {v9}, Lwcs;->z(Ljava/lang/String;)Ljava/lang/String;

    .line 228
    .line 229
    .line 230
    move-result-object v10

    .line 231
    invoke-interface {v1, v10}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 232
    .line 233
    .line 234
    move-result v10

    .line 235
    if-eqz v10, :cond_7

    .line 236
    .line 237
    invoke-virtual {v3, v9}, Lwys;->h(Ljava/lang/Object;)V

    .line 238
    .line 239
    .line 240
    :cond_7
    add-int/lit8 v7, v7, 0x1

    .line 241
    .line 242
    goto :goto_5

    .line 243
    :cond_8
    invoke-virtual {v3}, Lwys;->g()Lwyx;

    .line 244
    .line 245
    .line 246
    move-result-object v0

    .line 247
    invoke-virtual {v0}, Lwyx;->isEmpty()Z

    .line 248
    .line 249
    .line 250
    move-result v1

    .line 251
    const-string v3, "handleResult"

    .line 252
    .line 253
    const-string v7, "UserDictionaryTypoLcResultHandler.java"

    .line 254
    .line 255
    if-eqz v1, :cond_9

    .line 256
    .line 257
    sget-object v0, Lkkj;->a:Lxhg;

    .line 258
    .line 259
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 260
    .line 261
    .line 262
    move-result-object v0

    .line 263
    check-cast v0, Lxhd;

    .line 264
    .line 265
    const/16 v1, 0x199

    .line 266
    .line 267
    invoke-interface {v0, v5, v3, v1, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 268
    .line 269
    .line 270
    move-result-object v0

    .line 271
    check-cast v0, Lxhd;

    .line 272
    .line 273
    const-string v1, "[UserDictionaryTypoLc] No typos identified from checkpoint or UserHistory LM."

    .line 274
    .line 275
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 276
    .line 277
    .line 278
    sget-object v0, Lcom/google/android/gms/common/api/Status;->a:Lcom/google/android/gms/common/api/Status;

    .line 279
    .line 280
    return-object v0

    .line 281
    :cond_9
    sget-object v1, Lkkj;->a:Lxhg;

    .line 282
    .line 283
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 284
    .line 285
    .line 286
    move-result-object v9

    .line 287
    check-cast v9, Lxhd;

    .line 288
    .line 289
    const/16 v10, 0x19f

    .line 290
    .line 291
    invoke-interface {v9, v5, v3, v10, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 292
    .line 293
    .line 294
    move-result-object v9

    .line 295
    check-cast v9, Lxhd;

    .line 296
    .line 297
    move-object v10, v0

    .line 298
    check-cast v10, Lxed;

    .line 299
    .line 300
    iget v11, v10, Lxed;->d:I

    .line 301
    .line 302
    invoke-static {v11}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 303
    .line 304
    .line 305
    move-result-object v12

    .line 306
    invoke-static {v8}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 307
    .line 308
    .line 309
    move-result-object v8

    .line 310
    invoke-virtual {v2}, Lwyx;->size()I

    .line 311
    .line 312
    .line 313
    move-result v2

    .line 314
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 315
    .line 316
    .line 317
    move-result-object v2

    .line 318
    const-string v13, "[UserDictionaryTypoLc] Identified %d total typos (%d from checkpoint, %d from UserHistory LM). Verifying them against the language models."

    .line 319
    .line 320
    invoke-interface {v9, v13, v12, v8, v2}, Lxhd;->O(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 321
    .line 322
    .line 323
    sget-object v2, Lkjy;->c:Lomh;

    .line 324
    .line 325
    invoke-interface {v2}, Lomh;->g()Ljava/lang/Object;

    .line 326
    .line 327
    .line 328
    move-result-object v2

    .line 329
    check-cast v2, Ljava/lang/Boolean;

    .line 330
    .line 331
    invoke-virtual {v2}, Ljava/lang/Boolean;->booleanValue()Z

    .line 332
    .line 333
    .line 334
    move-result v2

    .line 335
    const/4 v8, 0x1

    .line 336
    const-string v9, "UserDictionaryTypoLcResultHandler.java"

    .line 337
    .line 338
    if-nez v2, :cond_a

    .line 339
    .line 340
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 341
    .line 342
    .line 343
    move-result-object v1

    .line 344
    check-cast v1, Lxhd;

    .line 345
    .line 346
    const-string v2, "verifyCandidates"

    .line 347
    .line 348
    const/16 v13, 0x2b5

    .line 349
    .line 350
    invoke-interface {v1, v5, v2, v13, v9}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 351
    .line 352
    .line 353
    move-result-object v1

    .line 354
    check-cast v1, Lxhd;

    .line 355
    .line 356
    const-string v2, "[UserDictionaryTypoLc] Flag enable_user_dictionary_typo_oov_verification is disabled. Deleting all %d nano-model candidates without verification."

    .line 357
    .line 358
    invoke-interface {v1, v2, v11}, Lxhd;->u(Ljava/lang/String;I)V

    .line 359
    .line 360
    .line 361
    invoke-static {}, Lqht;->b()Lqhw;

    .line 362
    .line 363
    .line 364
    move-result-object v1

    .line 365
    sget-object v2, Lsbl;->I:Lsbl;

    .line 366
    .line 367
    const/16 v9, 0x8

    .line 368
    .line 369
    invoke-static {v9}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 370
    .line 371
    .line 372
    move-result-object v9

    .line 373
    new-array v11, v8, [Ljava/lang/Object;

    .line 374
    .line 375
    aput-object v9, v11, v6

    .line 376
    .line 377
    invoke-interface {v1, v2, v11}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 378
    .line 379
    .line 380
    invoke-static {}, Lqht;->b()Lqhw;

    .line 381
    .line 382
    .line 383
    move-result-object v1

    .line 384
    sget-object v2, Lsbl;->K:Lsbl;

    .line 385
    .line 386
    new-array v9, v8, [Ljava/lang/Object;

    .line 387
    .line 388
    aput-object v12, v9, v6

    .line 389
    .line 390
    invoke-interface {v1, v2, v9}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 391
    .line 392
    .line 393
    invoke-static {}, Lqht;->b()Lqhw;

    .line 394
    .line 395
    .line 396
    move-result-object v1

    .line 397
    sget-object v2, Lsbl;->L:Lsbl;

    .line 398
    .line 399
    new-array v8, v8, [Ljava/lang/Object;

    .line 400
    .line 401
    aput-object v12, v8, v6

    .line 402
    .line 403
    invoke-interface {v1, v2, v8}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 404
    .line 405
    .line 406
    goto :goto_6

    .line 407
    :cond_a
    :try_start_1
    iget-object v1, v4, Lkkj;->c:Landroid/content/Context;

    .line 408
    .line 409
    invoke-static {}, Lqht;->b()Lqhw;

    .line 410
    .line 411
    .line 412
    move-result-object v2

    .line 413
    invoke-static {v1}, Lkkj;->d(Landroid/content/Context;)Lxaf;

    .line 414
    .line 415
    .line 416
    move-result-object v11

    .line 417
    invoke-interface {v0}, Ljava/util/List;->isEmpty()Z

    .line 418
    .line 419
    .line 420
    move-result v13

    .line 421
    if-eqz v13, :cond_b

    .line 422
    .line 423
    sget-object v0, Lxed;->a:Lwyx;

    .line 424
    .line 425
    goto :goto_6

    .line 426
    :cond_b
    sget-object v13, Lsbl;->K:Lsbl;

    .line 427
    .line 428
    new-array v14, v8, [Ljava/lang/Object;

    .line 429
    .line 430
    aput-object v12, v14, v6

    .line 431
    .line 432
    invoke-interface {v2, v13, v14}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 433
    .line 434
    .line 435
    invoke-static {v1, v11, v0}, Lkjq;->a(Landroid/content/Context;Ljava/util/Collection;Ljava/util/List;)Lkjp;

    .line 436
    .line 437
    .line 438
    move-result-object v0

    .line 439
    sget-object v1, Lsbl;->I:Lsbl;

    .line 440
    .line 441
    iget v11, v0, Lkjp;->a:I

    .line 442
    .line 443
    invoke-static {v11}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 444
    .line 445
    .line 446
    move-result-object v12

    .line 447
    new-array v13, v8, [Ljava/lang/Object;

    .line 448
    .line 449
    aput-object v12, v13, v6

    .line 450
    .line 451
    invoke-interface {v2, v1, v13}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 452
    .line 453
    .line 454
    if-nez v11, :cond_c

    .line 455
    .line 456
    sget-object v1, Lsbl;->L:Lsbl;

    .line 457
    .line 458
    iget-object v11, v0, Lkjp;->b:Lwyx;

    .line 459
    .line 460
    invoke-virtual {v11}, Lwyx;->size()I

    .line 461
    .line 462
    .line 463
    move-result v11

    .line 464
    invoke-static {v11}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 465
    .line 466
    .line 467
    move-result-object v11

    .line 468
    new-array v12, v8, [Ljava/lang/Object;

    .line 469
    .line 470
    aput-object v11, v12, v6

    .line 471
    .line 472
    invoke-interface {v2, v1, v12}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 473
    .line 474
    .line 475
    :cond_c
    iget-object v0, v0, Lkjp;->b:Lwyx;
    :try_end_1
    .catch Ljava/lang/RuntimeException; {:try_start_1 .. :try_end_1} :catch_1

    .line 476
    .line 477
    goto :goto_6

    .line 478
    :catch_1
    move-exception v0

    .line 479
    move-object/from16 v19, v0

    .line 480
    .line 481
    sget-object v0, Lkkj;->a:Lxhg;

    .line 482
    .line 483
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 484
    .line 485
    .line 486
    move-result-object v13

    .line 487
    const-string v16, "verifyCandidates"

    .line 488
    .line 489
    const/16 v17, 0x2c7

    .line 490
    .line 491
    const-string v14, "[UserDictionaryTypoLc] Out-of-vocabulary verification threw. Skipping deletion."

    .line 492
    .line 493
    const-string v15, "com/google/android/apps/inputmethod/libs/trainingcache/resulthandler/UserDictionaryTypoLcResultHandler"

    .line 494
    .line 495
    move-object/from16 v18, v9

    .line 496
    .line 497
    invoke-static/range {v13 .. v19}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 498
    .line 499
    .line 500
    invoke-static {}, Lqht;->b()Lqhw;

    .line 501
    .line 502
    .line 503
    move-result-object v0

    .line 504
    sget-object v1, Lsbl;->I:Lsbl;

    .line 505
    .line 506
    const/16 v2, 0x9

    .line 507
    .line 508
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 509
    .line 510
    .line 511
    move-result-object v2

    .line 512
    new-array v8, v8, [Ljava/lang/Object;

    .line 513
    .line 514
    aput-object v2, v8, v6

    .line 515
    .line 516
    invoke-interface {v0, v1, v8}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 517
    .line 518
    .line 519
    sget-object v0, Lxed;->a:Lwyx;

    .line 520
    .line 521
    :goto_6
    sget-object v1, Lkjy;->b:Lomh;

    .line 522
    .line 523
    invoke-interface {v1}, Lomh;->g()Ljava/lang/Object;

    .line 524
    .line 525
    .line 526
    move-result-object v1

    .line 527
    check-cast v1, Ljava/lang/Boolean;

    .line 528
    .line 529
    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 530
    .line 531
    .line 532
    move-result v1

    .line 533
    if-nez v1, :cond_d

    .line 534
    .line 535
    sget-object v1, Lkkj;->a:Lxhg;

    .line 536
    .line 537
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 538
    .line 539
    .line 540
    move-result-object v1

    .line 541
    check-cast v1, Lxhd;

    .line 542
    .line 543
    const/16 v2, 0x1ac

    .line 544
    .line 545
    invoke-interface {v1, v5, v3, v2, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 546
    .line 547
    .line 548
    move-result-object v1

    .line 549
    check-cast v1, Lxhd;

    .line 550
    .line 551
    invoke-virtual {v0}, Lwyx;->size()I

    .line 552
    .line 553
    .line 554
    move-result v0

    .line 555
    const-string v2, "[UserDictionaryTypoLc] Flag enable_delete_user_dictionary_typos is disabled. Dry-run: skipping deletion of %d confirmed typos."

    .line 556
    .line 557
    invoke-interface {v1, v2, v0}, Lxhd;->u(Ljava/lang/String;I)V

    .line 558
    .line 559
    .line 560
    sget-object v0, Lcom/google/android/gms/common/api/Status;->a:Lcom/google/android/gms/common/api/Status;

    .line 561
    .line 562
    return-object v0

    .line 563
    :cond_d
    invoke-virtual {v0}, Lwyx;->isEmpty()Z

    .line 564
    .line 565
    .line 566
    move-result v1

    .line 567
    if-eqz v1, :cond_e

    .line 568
    .line 569
    sget-object v0, Lkkj;->a:Lxhg;

    .line 570
    .line 571
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 572
    .line 573
    .line 574
    move-result-object v0

    .line 575
    check-cast v0, Lxhd;

    .line 576
    .line 577
    const/16 v1, 0x1b4

    .line 578
    .line 579
    invoke-interface {v0, v5, v3, v1, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 580
    .line 581
    .line 582
    move-result-object v0

    .line 583
    check-cast v0, Lxhd;

    .line 584
    .line 585
    const-string v1, "[UserDictionaryTypoLc] No typo candidate was confirmed out-of-vocabulary. Nothing to delete."

    .line 586
    .line 587
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 588
    .line 589
    .line 590
    sget-object v0, Lcom/google/android/gms/common/api/Status;->a:Lcom/google/android/gms/common/api/Status;

    .line 591
    .line 592
    return-object v0

    .line 593
    :cond_e
    sget-object v1, Lkkj;->a:Lxhg;

    .line 594
    .line 595
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 596
    .line 597
    .line 598
    move-result-object v2

    .line 599
    check-cast v2, Lxhd;

    .line 600
    .line 601
    const/16 v8, 0x1ba

    .line 602
    .line 603
    invoke-interface {v2, v5, v3, v8, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 604
    .line 605
    .line 606
    move-result-object v2

    .line 607
    check-cast v2, Lxhd;

    .line 608
    .line 609
    invoke-virtual {v0}, Lwyx;->size()I

    .line 610
    .line 611
    .line 612
    move-result v3

    .line 613
    iget v7, v10, Lxed;->d:I

    .line 614
    .line 615
    const-string v8, "[UserDictionaryTypoLc] Unlearning %d of %d confirmed out-of-vocabulary typos from UserHistory."

    .line 616
    .line 617
    invoke-interface {v2, v8, v3, v7}, Lxhd;->z(Ljava/lang/String;II)V

    .line 618
    .line 619
    .line 620
    iget-object v2, v4, Lkkj;->c:Landroid/content/Context;

    .line 621
    .line 622
    invoke-interface {v0}, Ljava/util/List;->isEmpty()Z

    .line 623
    .line 624
    .line 625
    move-result v3

    .line 626
    const-string v12, "UserDictionaryTypoLcResultHandler.java"

    .line 627
    .line 628
    if-nez v3, :cond_11

    .line 629
    .line 630
    new-instance v3, Ljava/util/LinkedHashSet;

    .line 631
    .line 632
    invoke-direct {v3}, Ljava/util/LinkedHashSet;-><init>()V

    .line 633
    .line 634
    .line 635
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 636
    .line 637
    .line 638
    move-result-object v0

    .line 639
    :goto_7
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 640
    .line 641
    .line 642
    move-result v4

    .line 643
    if-eqz v4, :cond_f

    .line 644
    .line 645
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 646
    .line 647
    .line 648
    move-result-object v4

    .line 649
    check-cast v4, Ljava/lang/String;

    .line 650
    .line 651
    invoke-interface {v3, v4}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 652
    .line 653
    .line 654
    invoke-static {v4}, Lwcs;->z(Ljava/lang/String;)Ljava/lang/String;

    .line 655
    .line 656
    .line 657
    move-result-object v4

    .line 658
    invoke-interface {v3, v4}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 659
    .line 660
    .line 661
    goto :goto_7

    .line 662
    :cond_f
    invoke-static {v3}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 663
    .line 664
    .line 665
    move-result-object v0

    .line 666
    :try_start_2
    invoke-static {v2}, Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;->g(Landroid/content/Context;)Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;

    .line 667
    .line 668
    .line 669
    move-result-object v2

    .line 670
    if-eqz v0, :cond_10

    .line 671
    .line 672
    invoke-interface {v0}, Ljava/util/List;->isEmpty()Z

    .line 673
    .line 674
    .line 675
    move-result v3

    .line 676
    if-nez v3, :cond_10

    .line 677
    .line 678
    iget-object v2, v2, Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;->k:Lgba;

    .line 679
    .line 680
    new-array v3, v6, [Ljava/lang/String;

    .line 681
    .line 682
    invoke-interface {v0, v3}, Ljava/util/List;->toArray([Ljava/lang/Object;)[Ljava/lang/Object;

    .line 683
    .line 684
    .line 685
    move-result-object v3

    .line 686
    check-cast v3, [Ljava/lang/String;

    .line 687
    .line 688
    iget-object v2, v2, Lgba;->g:Lgct;

    .line 689
    .line 690
    if-eqz v3, :cond_10

    .line 691
    .line 692
    array-length v4, v3

    .line 693
    if-eqz v4, :cond_10

    .line 694
    .line 695
    iget-object v4, v2, Lgct;->d:Llhc;

    .line 696
    .line 697
    invoke-virtual {v4}, Llhc;->m()J

    .line 698
    .line 699
    .line 700
    move-result-wide v6

    .line 701
    iget-object v2, v2, Lgct;->a:Lcom/google/android/keyboard/client/delight5/Decoder;

    .line 702
    .line 703
    invoke-virtual {v2, v3, v6, v7}, Lcom/google/android/keyboard/client/delight5/Decoder;->forgetTermsFromUserHistory([Ljava/lang/String;J)Z

    .line 704
    .line 705
    .line 706
    move-result v6

    .line 707
    :cond_10
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 708
    .line 709
    .line 710
    move-result-object v1

    .line 711
    check-cast v1, Lxhd;

    .line 712
    .line 713
    const-string v2, "deleteFromDictionaries"

    .line 714
    .line 715
    const/16 v3, 0x439

    .line 716
    .line 717
    invoke-interface {v1, v5, v2, v3, v12}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 718
    .line 719
    .line 720
    move-result-object v1

    .line 721
    check-cast v1, Lxhd;

    .line 722
    .line 723
    const-string v2, "[UserDictionaryTypoLc] Unlearned %d terms from active user_history_learner_ (success=%s)."

    .line 724
    .line 725
    invoke-virtual {v0}, Lwyx;->size()I

    .line 726
    .line 727
    .line 728
    move-result v0

    .line 729
    invoke-interface {v1, v2, v0, v6}, Lxhd;->C(Ljava/lang/String;IZ)V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 730
    .line 731
    .line 732
    goto :goto_8

    .line 733
    :catchall_0
    move-exception v0

    .line 734
    move-object v13, v0

    .line 735
    sget-object v0, Lkkj;->a:Lxhg;

    .line 736
    .line 737
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 738
    .line 739
    .line 740
    move-result-object v7

    .line 741
    const-string v10, "deleteFromDictionaries"

    .line 742
    .line 743
    const/16 v11, 0x43e

    .line 744
    .line 745
    const-string v8, "[UserDictionaryTypoLc] Failed to unlearn typos from active user history."

    .line 746
    .line 747
    const-string v9, "com/google/android/apps/inputmethod/libs/trainingcache/resulthandler/UserDictionaryTypoLcResultHandler"

    .line 748
    .line 749
    invoke-static/range {v7 .. v13}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 750
    .line 751
    .line 752
    :cond_11
    :goto_8
    sget-object v0, Lcom/google/android/gms/common/api/Status;->a:Lcom/google/android/gms/common/api/Status;

    .line 753
    .line 754
    return-object v0
.end method
