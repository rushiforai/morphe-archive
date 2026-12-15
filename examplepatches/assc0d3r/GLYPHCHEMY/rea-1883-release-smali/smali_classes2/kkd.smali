.class public final synthetic Lkkd;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lyag;


# instance fields
.field public final synthetic a:Lkkj;

.field public final synthetic b:Z

.field public final synthetic c:Llue;


# direct methods
.method public synthetic constructor <init>(Lkkj;ZLlue;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lkkd;->a:Lkkj;

    .line 5
    .line 6
    iput-boolean p2, p0, Lkkd;->b:Z

    .line 7
    .line 8
    iput-object p3, p0, Lkkd;->c:Llue;

    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method public final a()Lycb;
    .locals 28

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget-boolean v1, v0, Lkkd;->b:Z

    .line 4
    .line 5
    const-string v2, "handleResult"

    .line 6
    .line 7
    const-string v3, "com/google/android/apps/inputmethod/libs/trainingcache/resulthandler/UserDictionaryTypoLcResultHandler"

    .line 8
    .line 9
    const-string v4, "UserDictionaryTypoLcResultHandler.java"

    .line 10
    .line 11
    if-nez v1, :cond_0

    .line 12
    .line 13
    sget-object v0, Lkkj;->a:Lxhg;

    .line 14
    .line 15
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    check-cast v0, Lxhd;

    .line 20
    .line 21
    const/16 v1, 0x13a

    .line 22
    .line 23
    invoke-interface {v0, v3, v2, v1, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 24
    .line 25
    .line 26
    move-result-object v0

    .line 27
    check-cast v0, Lxhd;

    .line 28
    .line 29
    const-string v1, "[UserDictionaryTypoLc] The task did not complete successfully."

    .line 30
    .line 31
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 32
    .line 33
    .line 34
    sget-object v0, Lcom/google/android/gms/common/api/Status;->c:Lcom/google/android/gms/common/api/Status;

    .line 35
    .line 36
    invoke-static {v0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 37
    .line 38
    .line 39
    move-result-object v0

    .line 40
    return-object v0

    .line 41
    :cond_0
    sget-object v1, Lkjy;->a:Lomh;

    .line 42
    .line 43
    invoke-interface {v1}, Lomh;->g()Ljava/lang/Object;

    .line 44
    .line 45
    .line 46
    move-result-object v1

    .line 47
    check-cast v1, Ljava/lang/Boolean;

    .line 48
    .line 49
    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 50
    .line 51
    .line 52
    move-result v1

    .line 53
    if-nez v1, :cond_1

    .line 54
    .line 55
    sget-object v0, Lkkj;->a:Lxhg;

    .line 56
    .line 57
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 58
    .line 59
    .line 60
    move-result-object v0

    .line 61
    check-cast v0, Lxhd;

    .line 62
    .line 63
    const/16 v1, 0x140

    .line 64
    .line 65
    invoke-interface {v0, v3, v2, v1, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 66
    .line 67
    .line 68
    move-result-object v0

    .line 69
    check-cast v0, Lxhd;

    .line 70
    .line 71
    const-string v1, "[UserDictionaryTypoLc] Flag enable_user_dictionary_typo_audit is disabled. Skipping the typo audit entirely."

    .line 72
    .line 73
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 74
    .line 75
    .line 76
    sget-object v0, Lcom/google/android/gms/common/api/Status;->a:Lcom/google/android/gms/common/api/Status;

    .line 77
    .line 78
    invoke-static {v0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 79
    .line 80
    .line 81
    move-result-object v0

    .line 82
    return-object v0

    .line 83
    :cond_1
    iget-object v1, v0, Lkkd;->c:Llue;

    .line 84
    .line 85
    iget-object v5, v0, Lkkd;->a:Lkkj;

    .line 86
    .line 87
    iget-object v0, v1, Llue;->j:Landroid/net/Uri;

    .line 88
    .line 89
    const-string v1, "parseCheckpoint"

    .line 90
    .line 91
    if-nez v0, :cond_2

    .line 92
    .line 93
    sget-object v0, Lkkj;->a:Lxhg;

    .line 94
    .line 95
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 96
    .line 97
    .line 98
    move-result-object v0

    .line 99
    check-cast v0, Lxhd;

    .line 100
    .line 101
    const/16 v7, 0x44b

    .line 102
    .line 103
    invoke-interface {v0, v3, v1, v7, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 104
    .line 105
    .line 106
    move-result-object v0

    .line 107
    check-cast v0, Lxhd;

    .line 108
    .line 109
    const-string v1, "[UserDictionaryTypoLc] Output directory uri is null."

    .line 110
    .line 111
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 112
    .line 113
    .line 114
    goto/16 :goto_0

    .line 115
    .line 116
    :cond_2
    iget-object v7, v5, Lkkj;->c:Landroid/content/Context;

    .line 117
    .line 118
    invoke-static {v7, v0}, Lnrp;->ah(Landroid/content/Context;Landroid/net/Uri;)Ljava/io/File;

    .line 119
    .line 120
    .line 121
    move-result-object v0

    .line 122
    new-instance v7, Ljava/io/File;

    .line 123
    .line 124
    const-string v8, "user_dictionary_typos.ckpt"

    .line 125
    .line 126
    invoke-direct {v7, v0, v8}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 127
    .line 128
    .line 129
    invoke-virtual {v7}, Ljava/io/File;->exists()Z

    .line 130
    .line 131
    .line 132
    move-result v0

    .line 133
    if-nez v0, :cond_3

    .line 134
    .line 135
    sget-object v0, Lkkj;->a:Lxhg;

    .line 136
    .line 137
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 138
    .line 139
    .line 140
    move-result-object v0

    .line 141
    check-cast v0, Lxhd;

    .line 142
    .line 143
    const/16 v7, 0x451

    .line 144
    .line 145
    invoke-interface {v0, v3, v1, v7, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 146
    .line 147
    .line 148
    move-result-object v0

    .line 149
    check-cast v0, Lxhd;

    .line 150
    .line 151
    const-string v1, "[UserDictionaryTypoLc] Checkpoint file not found: %s"

    .line 152
    .line 153
    invoke-interface {v0, v1, v8}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 154
    .line 155
    .line 156
    goto :goto_0

    .line 157
    :cond_3
    invoke-static {v7}, Lskp;->n(Ljava/io/File;)[B

    .line 158
    .line 159
    .line 160
    move-result-object v0

    .line 161
    if-nez v0, :cond_4

    .line 162
    .line 163
    sget-object v0, Lkkj;->a:Lxhg;

    .line 164
    .line 165
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 166
    .line 167
    .line 168
    move-result-object v0

    .line 169
    check-cast v0, Lxhd;

    .line 170
    .line 171
    const/16 v7, 0x457

    .line 172
    .line 173
    invoke-interface {v0, v3, v1, v7, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 174
    .line 175
    .line 176
    move-result-object v0

    .line 177
    check-cast v0, Lxhd;

    .line 178
    .line 179
    const-string v1, "[UserDictionaryTypoLc] Failed to read serialized bytes from %s"

    .line 180
    .line 181
    invoke-interface {v0, v1, v8}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 182
    .line 183
    .line 184
    goto :goto_0

    .line 185
    :cond_4
    :try_start_0
    invoke-static {}, Laawt;->a()Laawt;

    .line 186
    .line 187
    .line 188
    move-result-object v7

    .line 189
    sget-object v8, Lzpb;->a:Lzpb;

    .line 190
    .line 191
    invoke-static {v8, v0, v7}, Laaxe;->x(Laaxe;[BLaawt;)Laaxe;

    .line 192
    .line 193
    .line 194
    move-result-object v0

    .line 195
    check-cast v0, Lzpb;

    .line 196
    .line 197
    if-nez v0, :cond_5

    .line 198
    .line 199
    sget-object v0, Lkkj;->a:Lxhg;

    .line 200
    .line 201
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 202
    .line 203
    .line 204
    move-result-object v0

    .line 205
    check-cast v0, Lxhd;

    .line 206
    .line 207
    const/16 v7, 0x460

    .line 208
    .line 209
    invoke-interface {v0, v3, v1, v7, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 210
    .line 211
    .line 212
    move-result-object v0

    .line 213
    check-cast v0, Lxhd;

    .line 214
    .line 215
    const-string v7, "[UserDictionaryTypoLc] Failed to parse checkpoint PB."

    .line 216
    .line 217
    invoke-interface {v0, v7}, Lxhd;->t(Ljava/lang/String;)V
    :try_end_0
    .catch Laaya; {:try_start_0 .. :try_end_0} :catch_0

    .line 218
    .line 219
    .line 220
    goto :goto_0

    .line 221
    :catch_0
    move-exception v0

    .line 222
    sget-object v7, Lkkj;->a:Lxhg;

    .line 223
    .line 224
    invoke-virtual {v7}, Lxgw;->c()Lxhu;

    .line 225
    .line 226
    .line 227
    move-result-object v7

    .line 228
    check-cast v7, Lxhd;

    .line 229
    .line 230
    const/16 v8, 0x464

    .line 231
    .line 232
    invoke-interface {v7, v3, v1, v8, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 233
    .line 234
    .line 235
    move-result-object v1

    .line 236
    check-cast v1, Lxhd;

    .line 237
    .line 238
    const-string v7, "[UserDictionaryTypoLc] Failed to parse checkpoint: %s"

    .line 239
    .line 240
    invoke-virtual {v0}, Laaya;->getMessage()Ljava/lang/String;

    .line 241
    .line 242
    .line 243
    move-result-object v0

    .line 244
    invoke-interface {v1, v7, v0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 245
    .line 246
    .line 247
    :goto_0
    const/4 v0, 0x0

    .line 248
    :cond_5
    if-nez v0, :cond_6

    .line 249
    .line 250
    sget-object v0, Lkkj;->a:Lxhg;

    .line 251
    .line 252
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 253
    .line 254
    .line 255
    move-result-object v0

    .line 256
    check-cast v0, Lxhd;

    .line 257
    .line 258
    const/16 v1, 0x148

    .line 259
    .line 260
    invoke-interface {v0, v3, v2, v1, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 261
    .line 262
    .line 263
    move-result-object v0

    .line 264
    check-cast v0, Lxhd;

    .line 265
    .line 266
    const-string v1, "[UserDictionaryTypoLc] Checkpoint parsing failed."

    .line 267
    .line 268
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 269
    .line 270
    .line 271
    sget-object v0, Lcom/google/android/gms/common/api/Status;->c:Lcom/google/android/gms/common/api/Status;

    .line 272
    .line 273
    invoke-static {v0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 274
    .line 275
    .line 276
    move-result-object v0

    .line 277
    return-object v0

    .line 278
    :cond_6
    const-string v1, "typo_audit_results"

    .line 279
    .line 280
    invoke-static {v0, v1}, Lkvl;->E(Lzpb;Ljava/lang/String;)Ljava/util/List;

    .line 281
    .line 282
    .line 283
    move-result-object v1

    .line 284
    const-string v7, "evaluated_words"

    .line 285
    .line 286
    invoke-static {v0, v7}, Lkvl;->E(Lzpb;Ljava/lang/String;)Ljava/util/List;

    .line 287
    .line 288
    .line 289
    move-result-object v0

    .line 290
    invoke-static {v1, v0}, Lkkj;->c(Ljava/util/List;Ljava/util/List;)Lwyx;

    .line 291
    .line 292
    .line 293
    move-result-object v1

    .line 294
    new-instance v7, Ljava/util/HashSet;

    .line 295
    .line 296
    invoke-direct {v7}, Ljava/util/HashSet;-><init>()V

    .line 297
    .line 298
    .line 299
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 300
    .line 301
    .line 302
    move-result-object v0

    .line 303
    :goto_1
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 304
    .line 305
    .line 306
    move-result v8

    .line 307
    if-eqz v8, :cond_8

    .line 308
    .line 309
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 310
    .line 311
    .line 312
    move-result-object v8

    .line 313
    check-cast v8, Laawg;

    .line 314
    .line 315
    invoke-virtual {v8}, Laawg;->w()Ljava/lang/String;

    .line 316
    .line 317
    .line 318
    move-result-object v8

    .line 319
    invoke-virtual {v8}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 320
    .line 321
    .line 322
    move-result-object v8

    .line 323
    invoke-virtual {v8}, Ljava/lang/String;->isEmpty()Z

    .line 324
    .line 325
    .line 326
    move-result v9

    .line 327
    if-nez v9, :cond_7

    .line 328
    .line 329
    invoke-static {v8}, Lwcs;->z(Ljava/lang/String;)Ljava/lang/String;

    .line 330
    .line 331
    .line 332
    move-result-object v8

    .line 333
    invoke-interface {v7, v8}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 334
    .line 335
    .line 336
    :cond_7
    goto :goto_1

    .line 337
    :cond_8
    iget-object v8, v5, Lkkj;->c:Landroid/content/Context;

    .line 338
    .line 339
    new-instance v9, Ljava/util/LinkedHashSet;

    .line 340
    .line 341
    invoke-direct {v9}, Ljava/util/LinkedHashSet;-><init>()V

    .line 342
    .line 343
    .line 344
    const-string v15, "UserDictionaryTypoLcResultHandler.java"

    .line 345
    .line 346
    const/4 v10, 0x0

    .line 347
    :try_start_1
    const-string v21, "UserDictionaryTypoLcResultHandler.java"

    .line 348
    .line 349
    new-instance v11, Lxad;

    .line 350
    .line 351
    invoke-direct {v11}, Lxad;-><init>()V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_6

    .line 352
    .line 353
    .line 354
    :try_start_2
    sget v0, Lqtt;->c:I

    .line 355
    .line 356
    new-instance v12, Lqtw;

    .line 357
    .line 358
    invoke-direct {v12, v8}, Lqtw;-><init>(Landroid/content/Context;)V
    :try_end_2
    .catch Ljava/lang/RuntimeException; {:try_start_2 .. :try_end_2} :catch_1
    .catchall {:try_start_2 .. :try_end_2} :catchall_6

    .line 359
    .line 360
    .line 361
    :try_start_3
    invoke-virtual {v12}, Lqtt;->c()Lqtr;

    .line 362
    .line 363
    .line 364
    move-result-object v13
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_2

    .line 365
    :goto_2
    :try_start_4
    invoke-virtual {v13}, Lqtr;->moveToNext()Z

    .line 366
    .line 367
    .line 368
    move-result v0

    .line 369
    if-eqz v0, :cond_a

    .line 370
    .line 371
    invoke-virtual {v13}, Lqtr;->f()Ljava/lang/String;

    .line 372
    .line 373
    .line 374
    move-result-object v0

    .line 375
    invoke-virtual {v0}, Ljava/lang/String;->isEmpty()Z

    .line 376
    .line 377
    .line 378
    move-result v14

    .line 379
    if-nez v14, :cond_9

    .line 380
    .line 381
    invoke-virtual {v0}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 382
    .line 383
    .line 384
    move-result-object v0

    .line 385
    invoke-static {v0}, Lwcs;->z(Ljava/lang/String;)Ljava/lang/String;

    .line 386
    .line 387
    .line 388
    move-result-object v0

    .line 389
    invoke-virtual {v11, v0}, Lxad;->h(Ljava/lang/Object;)V
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_0

    .line 390
    .line 391
    .line 392
    :cond_9
    goto :goto_2

    .line 393
    :cond_a
    :try_start_5
    invoke-virtual {v13}, Lqtr;->close()V
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_2

    .line 394
    .line 395
    .line 396
    :try_start_6
    invoke-virtual {v12}, Lqtt;->close()V
    :try_end_6
    .catch Ljava/lang/RuntimeException; {:try_start_6 .. :try_end_6} :catch_1
    .catchall {:try_start_6 .. :try_end_6} :catchall_6

    .line 397
    .line 398
    .line 399
    goto :goto_5

    .line 400
    :catchall_0
    move-exception v0

    .line 401
    move-object v14, v0

    .line 402
    :try_start_7
    invoke-virtual {v13}, Lqtr;->close()V
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_1

    .line 403
    .line 404
    .line 405
    goto :goto_3

    .line 406
    :catchall_1
    move-exception v0

    .line 407
    :try_start_8
    invoke-virtual {v14, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 408
    .line 409
    .line 410
    :goto_3
    throw v14
    :try_end_8
    .catchall {:try_start_8 .. :try_end_8} :catchall_2

    .line 411
    :catchall_2
    move-exception v0

    .line 412
    move-object v13, v0

    .line 413
    :try_start_9
    invoke-virtual {v12}, Lqtt;->close()V
    :try_end_9
    .catchall {:try_start_9 .. :try_end_9} :catchall_3

    .line 414
    .line 415
    .line 416
    goto :goto_4

    .line 417
    :catchall_3
    move-exception v0

    .line 418
    :try_start_a
    invoke-virtual {v13, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 419
    .line 420
    .line 421
    :goto_4
    throw v13
    :try_end_a
    .catch Ljava/lang/RuntimeException; {:try_start_a .. :try_end_a} :catch_1
    .catchall {:try_start_a .. :try_end_a} :catchall_6

    .line 422
    :catch_1
    move-exception v0

    .line 423
    move-object/from16 v22, v0

    .line 424
    .line 425
    :try_start_b
    sget-object v0, Lkkj;->a:Lxhg;

    .line 426
    .line 427
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 428
    .line 429
    .line 430
    move-result-object v16

    .line 431
    const-string v18, "com/google/android/apps/inputmethod/libs/trainingcache/resulthandler/UserDictionaryTypoLcResultHandler"

    .line 432
    .line 433
    const-string v19, "getExplicitPersonalDictionaryWords"

    .line 434
    .line 435
    const-string v17, "[UserDictionaryTypoLc] Failed to query PersonalDictionaryDatabase for explicit words."

    .line 436
    .line 437
    const/16 v20, 0x208

    .line 438
    .line 439
    invoke-static/range {v16 .. v22}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V
    :try_end_b
    .catchall {:try_start_b .. :try_end_b} :catchall_6

    .line 440
    .line 441
    .line 442
    :goto_5
    :try_start_c
    invoke-virtual {v8}, Landroid/content/Context;->getContentResolver()Landroid/content/ContentResolver;

    .line 443
    .line 444
    .line 445
    move-result-object v22

    .line 446
    sget-object v23, Landroid/provider/UserDictionary$Words;->CONTENT_URI:Landroid/net/Uri;

    .line 447
    .line 448
    const-string v0, "word"

    .line 449
    .line 450
    filled-new-array {v0}, [Ljava/lang/String;

    .line 451
    .line 452
    .line 453
    move-result-object v24

    .line 454
    const/16 v26, 0x0

    .line 455
    .line 456
    const/16 v27, 0x0

    .line 457
    .line 458
    const/16 v25, 0x0

    .line 459
    .line 460
    invoke-virtual/range {v22 .. v27}, Landroid/content/ContentResolver;->query(Landroid/net/Uri;[Ljava/lang/String;Ljava/lang/String;[Ljava/lang/String;Ljava/lang/String;)Landroid/database/Cursor;

    .line 461
    .line 462
    .line 463
    move-result-object v12
    :try_end_c
    .catch Ljava/lang/RuntimeException; {:try_start_c .. :try_end_c} :catch_2
    .catchall {:try_start_c .. :try_end_c} :catchall_6

    .line 464
    :goto_6
    if-eqz v12, :cond_d

    .line 465
    .line 466
    :try_start_d
    invoke-interface {v12}, Landroid/database/Cursor;->moveToNext()Z

    .line 467
    .line 468
    .line 469
    move-result v0

    .line 470
    if-eqz v0, :cond_c

    .line 471
    .line 472
    invoke-interface {v12, v10}, Landroid/database/Cursor;->getString(I)Ljava/lang/String;

    .line 473
    .line 474
    .line 475
    move-result-object v0

    .line 476
    if-eqz v0, :cond_b

    .line 477
    .line 478
    invoke-virtual {v0}, Ljava/lang/String;->isEmpty()Z

    .line 479
    .line 480
    .line 481
    move-result v13

    .line 482
    if-nez v13, :cond_b

    .line 483
    .line 484
    invoke-virtual {v0}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 485
    .line 486
    .line 487
    move-result-object v0

    .line 488
    invoke-static {v0}, Lwcs;->z(Ljava/lang/String;)Ljava/lang/String;

    .line 489
    .line 490
    .line 491
    move-result-object v0

    .line 492
    invoke-virtual {v11, v0}, Lxad;->h(Ljava/lang/Object;)V
    :try_end_d
    .catchall {:try_start_d .. :try_end_d} :catchall_4

    .line 493
    .line 494
    .line 495
    :cond_b
    goto :goto_6

    .line 496
    :cond_c
    :try_start_e
    invoke-interface {v12}, Landroid/database/Cursor;->close()V
    :try_end_e
    .catch Ljava/lang/RuntimeException; {:try_start_e .. :try_end_e} :catch_2
    .catchall {:try_start_e .. :try_end_e} :catchall_6

    .line 497
    .line 498
    .line 499
    goto :goto_8

    .line 500
    :catchall_4
    move-exception v0

    .line 501
    move-object v13, v0

    .line 502
    :try_start_f
    invoke-interface {v12}, Landroid/database/Cursor;->close()V
    :try_end_f
    .catchall {:try_start_f .. :try_end_f} :catchall_5

    .line 503
    .line 504
    .line 505
    goto :goto_7

    .line 506
    :catchall_5
    move-exception v0

    .line 507
    :try_start_10
    invoke-virtual {v13, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 508
    .line 509
    .line 510
    :goto_7
    throw v13
    :try_end_10
    .catch Ljava/lang/RuntimeException; {:try_start_10 .. :try_end_10} :catch_2
    .catchall {:try_start_10 .. :try_end_10} :catchall_6

    .line 511
    :catch_2
    move-exception v0

    .line 512
    move-object/from16 v22, v0

    .line 513
    .line 514
    :try_start_11
    sget-object v0, Lkkj;->a:Lxhg;

    .line 515
    .line 516
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 517
    .line 518
    .line 519
    move-result-object v16

    .line 520
    const-string v18, "com/google/android/apps/inputmethod/libs/trainingcache/resulthandler/UserDictionaryTypoLcResultHandler"

    .line 521
    .line 522
    const-string v19, "getExplicitPersonalDictionaryWords"

    .line 523
    .line 524
    const-string v17, "[UserDictionaryTypoLc] Failed to query Android UserDictionary for explicit words."

    .line 525
    .line 526
    const/16 v20, 0x21b

    .line 527
    .line 528
    invoke-static/range {v16 .. v22}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 529
    .line 530
    .line 531
    :cond_d
    :goto_8
    invoke-virtual {v11}, Lxad;->g()Lxaf;

    .line 532
    .line 533
    .line 534
    move-result-object v0

    .line 535
    invoke-static {v8}, Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;->g(Landroid/content/Context;)Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;

    .line 536
    .line 537
    .line 538
    move-result-object v8

    .line 539
    invoke-virtual {v8}, Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;->o()Ljava/util/Set;

    .line 540
    .line 541
    .line 542
    move-result-object v11

    .line 543
    new-instance v12, Ljava/util/ArrayList;

    .line 544
    .line 545
    invoke-direct {v12}, Ljava/util/ArrayList;-><init>()V

    .line 546
    .line 547
    .line 548
    invoke-interface {v11}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 549
    .line 550
    .line 551
    move-result-object v11

    .line 552
    :goto_9
    invoke-interface {v11}, Ljava/util/Iterator;->hasNext()Z

    .line 553
    .line 554
    .line 555
    move-result v13

    .line 556
    if-eqz v13, :cond_10

    .line 557
    .line 558
    invoke-interface {v11}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 559
    .line 560
    .line 561
    move-result-object v13

    .line 562
    check-cast v13, Lzin;

    .line 563
    .line 564
    iget v14, v13, Lzin;->e:I

    .line 565
    .line 566
    invoke-static {v14}, Lzim;->b(I)Lzim;

    .line 567
    .line 568
    .line 569
    move-result-object v14

    .line 570
    if-nez v14, :cond_e

    .line 571
    .line 572
    sget-object v14, Lzim;->a:Lzim;

    .line 573
    .line 574
    :cond_e
    sget-object v10, Lzim;->d:Lzim;

    .line 575
    .line 576
    if-ne v14, v10, :cond_f

    .line 577
    .line 578
    invoke-interface {v12, v13}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 579
    .line 580
    .line 581
    :cond_f
    goto :goto_9

    .line 582
    :cond_10
    invoke-interface {v12}, Ljava/util/List;->isEmpty()Z

    .line 583
    .line 584
    .line 585
    move-result v10
    :try_end_11
    .catchall {:try_start_11 .. :try_end_11} :catchall_6

    .line 586
    const-string v11, "reconstructUserHistoryWords"

    .line 587
    .line 588
    if-eqz v10, :cond_11

    .line 589
    .line 590
    :try_start_12
    sget-object v0, Lkkj;->a:Lxhg;

    .line 591
    .line 592
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 593
    .line 594
    .line 595
    move-result-object v0

    .line 596
    check-cast v0, Lxhd;

    .line 597
    .line 598
    const/16 v8, 0x232

    .line 599
    .line 600
    invoke-interface {v0, v3, v11, v8, v15}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 601
    .line 602
    .line 603
    move-result-object v0

    .line 604
    check-cast v0, Lxhd;

    .line 605
    .line 606
    const-string v8, "[UserDictionaryTypoLc] No active UserHistory dynamic LM loaded for active decoder."

    .line 607
    .line 608
    invoke-interface {v0, v8}, Lxhd;->t(Ljava/lang/String;)V

    .line 609
    .line 610
    .line 611
    sget-object v0, Lxed;->a:Lwyx;

    .line 612
    .line 613
    const/4 v6, 0x0

    .line 614
    goto/16 :goto_f

    .line 615
    .line 616
    :cond_11
    sget-object v10, Lkjy;->e:Lomh;

    .line 617
    .line 618
    invoke-interface {v10}, Lomh;->g()Ljava/lang/Object;

    .line 619
    .line 620
    .line 621
    move-result-object v10

    .line 622
    check-cast v10, Ljava/lang/Long;

    .line 623
    .line 624
    invoke-virtual {v10}, Ljava/lang/Long;->longValue()J

    .line 625
    .line 626
    .line 627
    move-result-wide v13

    .line 628
    invoke-static {v13, v14}, Lkkj;->a(J)I

    .line 629
    .line 630
    .line 631
    move-result v10

    .line 632
    invoke-interface {v12}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 633
    .line 634
    .line 635
    move-result-object v12

    .line 636
    :goto_a
    invoke-interface {v12}, Ljava/util/Iterator;->hasNext()Z

    .line 637
    .line 638
    .line 639
    move-result v13

    .line 640
    if-eqz v13, :cond_16

    .line 641
    .line 642
    invoke-interface {v12}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 643
    .line 644
    .line 645
    move-result-object v13

    .line 646
    check-cast v13, Lzin;

    .line 647
    .line 648
    iget-object v14, v13, Lzin;->i:Ljava/lang/String;

    .line 649
    .line 650
    invoke-virtual {v14}, Ljava/lang/String;->isEmpty()Z

    .line 651
    .line 652
    .line 653
    move-result v14

    .line 654
    if-eqz v14, :cond_12

    .line 655
    .line 656
    iget-object v14, v13, Lzin;->k:Laaxu;

    .line 657
    .line 658
    goto :goto_b

    .line 659
    :cond_12
    iget-object v14, v13, Lzin;->i:Ljava/lang/String;

    .line 660
    .line 661
    invoke-static {v14}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 662
    .line 663
    .line 664
    move-result-object v14

    .line 665
    :goto_b
    invoke-interface {v14}, Ljava/util/List;->isEmpty()Z

    .line 666
    .line 667
    .line 668
    move-result v16

    .line 669
    if-eqz v16, :cond_13

    .line 670
    .line 671
    move-object/from16 v16, v12

    .line 672
    .line 673
    goto :goto_d

    .line 674
    :cond_13
    invoke-interface {v14}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 675
    .line 676
    .line 677
    move-result-object v14

    .line 678
    :goto_c
    invoke-interface {v14}, Ljava/util/Iterator;->hasNext()Z

    .line 679
    .line 680
    .line 681
    move-result v16

    .line 682
    if-eqz v16, :cond_14

    .line 683
    .line 684
    invoke-interface {v14}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 685
    .line 686
    .line 687
    move-result-object v16

    .line 688
    move-object/from16 v6, v16

    .line 689
    .line 690
    check-cast v6, Ljava/lang/String;

    .line 691
    .line 692
    move-object/from16 v16, v12

    .line 693
    .line 694
    const-string v12, "en"

    .line 695
    .line 696
    invoke-virtual {v6, v12}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z

    .line 697
    .line 698
    .line 699
    move-result v6

    .line 700
    if-eqz v6, :cond_15

    .line 701
    .line 702
    move-object/from16 v12, v16

    .line 703
    .line 704
    goto :goto_c

    .line 705
    :cond_14
    move-object/from16 v16, v12

    .line 706
    .line 707
    new-instance v6, Lkkf;

    .line 708
    .line 709
    invoke-direct {v6, v10, v0, v9}, Lkkf;-><init>(ILxaf;Ljava/util/Set;)V

    .line 710
    .line 711
    .line 712
    invoke-virtual {v6, v8, v13}, Lgbt;->b(Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;Lzin;)Z

    .line 713
    .line 714
    .line 715
    :cond_15
    :goto_d
    move-object/from16 v12, v16

    .line 716
    .line 717
    goto :goto_a

    .line 718
    :cond_16
    sget-object v0, Lkkj;->a:Lxhg;

    .line 719
    .line 720
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 721
    .line 722
    .line 723
    move-result-object v0

    .line 724
    check-cast v0, Lxhd;

    .line 725
    .line 726
    const/16 v6, 0x266

    .line 727
    .line 728
    invoke-interface {v0, v3, v11, v6, v15}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 729
    .line 730
    .line 731
    move-result-object v0

    .line 732
    check-cast v0, Lxhd;

    .line 733
    .line 734
    const-string v6, "[UserDictionaryTypoLc] Reconstructed %d unique candidate words from active UserHistory descriptors."

    .line 735
    .line 736
    invoke-interface {v9}, Ljava/util/Set;->size()I

    .line 737
    .line 738
    .line 739
    move-result v8

    .line 740
    invoke-interface {v0, v6, v8}, Lxhd;->u(Ljava/lang/String;I)V
    :try_end_12
    .catchall {:try_start_12 .. :try_end_12} :catchall_6

    .line 741
    .line 742
    .line 743
    const/4 v6, 0x0

    .line 744
    goto :goto_e

    .line 745
    :catchall_6
    move-exception v0

    .line 746
    move-object/from16 v16, v0

    .line 747
    .line 748
    sget-object v0, Lkkj;->a:Lxhg;

    .line 749
    .line 750
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 751
    .line 752
    .line 753
    move-result-object v10

    .line 754
    const-string v13, "reconstructUserHistoryWords"

    .line 755
    .line 756
    const/16 v14, 0x26b

    .line 757
    .line 758
    const-string v11, "[UserDictionaryTypoLc] Failed to reconstruct UserHistory dynamic LM words."

    .line 759
    .line 760
    const-string v12, "com/google/android/apps/inputmethod/libs/trainingcache/resulthandler/UserDictionaryTypoLcResultHandler"

    .line 761
    .line 762
    const/4 v6, 0x0

    .line 763
    invoke-static/range {v10 .. v16}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 764
    .line 765
    .line 766
    :goto_e
    invoke-static {v9}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 767
    .line 768
    .line 769
    move-result-object v0

    .line 770
    :goto_f
    move-object v8, v0

    .line 771
    sget-object v0, Lkjy;->f:Lomh;

    .line 772
    .line 773
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 774
    .line 775
    .line 776
    move-result-object v0

    .line 777
    check-cast v0, Ljava/lang/Boolean;

    .line 778
    .line 779
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 780
    .line 781
    .line 782
    move-result v9

    .line 783
    const/16 v10, 0xa

    .line 784
    .line 785
    if-eqz v9, :cond_17

    .line 786
    .line 787
    new-instance v11, Ljava/util/LinkedHashSet;

    .line 788
    .line 789
    invoke-direct {v11}, Ljava/util/LinkedHashSet;-><init>()V

    .line 790
    .line 791
    .line 792
    :try_start_13
    iget-object v0, v5, Lkkj;->c:Landroid/content/Context;

    .line 793
    .line 794
    const/4 v12, 0x0

    .line 795
    invoke-static {v0, v12}, Lqzm;->H(Landroid/content/Context;Ljava/lang/String;)Lqzm;

    .line 796
    .line 797
    .line 798
    move-result-object v0

    .line 799
    const-string v12, "pref_key_user_dictionary_typo_audited_words"

    .line 800
    .line 801
    const-string v13, ""

    .line 802
    .line 803
    invoke-virtual {v0, v12, v13}, Lcgm;->d(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 804
    .line 805
    .line 806
    move-result-object v0

    .line 807
    invoke-static {v10}, Lwsg;->b(C)Lwsg;

    .line 808
    .line 809
    .line 810
    move-result-object v12

    .line 811
    invoke-virtual {v12}, Lwsg;->a()Lwsg;

    .line 812
    .line 813
    .line 814
    move-result-object v12

    .line 815
    invoke-virtual {v12, v0}, Lwsg;->j(Ljava/lang/CharSequence;)Ljava/lang/Iterable;

    .line 816
    .line 817
    .line 818
    move-result-object v0

    .line 819
    invoke-interface {v0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 820
    .line 821
    .line 822
    move-result-object v0

    .line 823
    :goto_10
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 824
    .line 825
    .line 826
    move-result v12

    .line 827
    if-eqz v12, :cond_18

    .line 828
    .line 829
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 830
    .line 831
    .line 832
    move-result-object v12

    .line 833
    check-cast v12, Ljava/lang/String;

    .line 834
    .line 835
    invoke-virtual {v11, v12}, Ljava/util/LinkedHashSet;->add(Ljava/lang/Object;)Z
    :try_end_13
    .catch Ljava/lang/RuntimeException; {:try_start_13 .. :try_end_13} :catch_3

    .line 836
    .line 837
    .line 838
    goto :goto_10

    .line 839
    :catch_3
    move-exception v0

    .line 840
    move-object/from16 v18, v0

    .line 841
    .line 842
    sget-object v0, Lkkj;->a:Lxhg;

    .line 843
    .line 844
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 845
    .line 846
    .line 847
    move-result-object v12

    .line 848
    const/16 v16, 0x1d4

    .line 849
    .line 850
    const-string v17, "UserDictionaryTypoLcResultHandler.java"

    .line 851
    .line 852
    const-string v13, "[UserDictionaryTypoLc] Failed to load remembered audited words."

    .line 853
    .line 854
    const-string v14, "com/google/android/apps/inputmethod/libs/trainingcache/resulthandler/UserDictionaryTypoLcResultHandler"

    .line 855
    .line 856
    const-string v15, "loadRememberedWords"

    .line 857
    .line 858
    invoke-static/range {v12 .. v18}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 859
    .line 860
    .line 861
    goto :goto_11

    .line 862
    :cond_17
    new-instance v11, Ljava/util/LinkedHashSet;

    .line 863
    .line 864
    invoke-direct {v11}, Ljava/util/LinkedHashSet;-><init>()V

    .line 865
    .line 866
    .line 867
    :cond_18
    :goto_11
    new-instance v0, Ljava/util/ArrayList;

    .line 868
    .line 869
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 870
    .line 871
    .line 872
    invoke-interface {v8}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 873
    .line 874
    .line 875
    move-result-object v8

    .line 876
    :goto_12
    invoke-interface {v8}, Ljava/util/Iterator;->hasNext()Z

    .line 877
    .line 878
    .line 879
    move-result v12

    .line 880
    if-eqz v12, :cond_1a

    .line 881
    .line 882
    invoke-interface {v8}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 883
    .line 884
    .line 885
    move-result-object v12

    .line 886
    check-cast v12, Ljava/lang/String;

    .line 887
    .line 888
    invoke-static {v12}, Lwcs;->z(Ljava/lang/String;)Ljava/lang/String;

    .line 889
    .line 890
    .line 891
    move-result-object v13

    .line 892
    invoke-interface {v7, v13}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 893
    .line 894
    .line 895
    move-result v14

    .line 896
    if-nez v14, :cond_19

    .line 897
    .line 898
    invoke-virtual {v11, v13}, Ljava/util/LinkedHashSet;->contains(Ljava/lang/Object;)Z

    .line 899
    .line 900
    .line 901
    move-result v13

    .line 902
    if-nez v13, :cond_19

    .line 903
    .line 904
    invoke-interface {v0, v12}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 905
    .line 906
    .line 907
    :cond_19
    goto :goto_12

    .line 908
    :cond_1a
    invoke-interface {v0}, Ljava/util/List;->isEmpty()Z

    .line 909
    .line 910
    .line 911
    move-result v7

    .line 912
    const-string v8, "UserDictionaryTypoLcResultHandler.java"

    .line 913
    .line 914
    if-nez v7, :cond_1c

    .line 915
    .line 916
    sget-object v7, Lkjy;->c:Lomh;

    .line 917
    .line 918
    invoke-interface {v7}, Lomh;->g()Ljava/lang/Object;

    .line 919
    .line 920
    .line 921
    move-result-object v7

    .line 922
    check-cast v7, Ljava/lang/Boolean;

    .line 923
    .line 924
    invoke-virtual {v7}, Ljava/lang/Boolean;->booleanValue()Z

    .line 925
    .line 926
    .line 927
    move-result v7

    .line 928
    if-eqz v7, :cond_1c

    .line 929
    .line 930
    :try_start_14
    iget-object v7, v5, Lkkj;->c:Landroid/content/Context;

    .line 931
    .line 932
    invoke-static {v7}, Lkkj;->d(Landroid/content/Context;)Lxaf;

    .line 933
    .line 934
    .line 935
    move-result-object v12

    .line 936
    invoke-interface {v0}, Ljava/util/List;->isEmpty()Z

    .line 937
    .line 938
    .line 939
    move-result v13

    .line 940
    if-eqz v13, :cond_1b

    .line 941
    .line 942
    sget-object v7, Lxed;->a:Lwyx;

    .line 943
    .line 944
    goto :goto_13

    .line 945
    :cond_1b
    invoke-static {v7, v12, v0}, Lkjq;->a(Landroid/content/Context;Ljava/util/Collection;Ljava/util/List;)Lkjp;

    .line 946
    .line 947
    .line 948
    move-result-object v7

    .line 949
    iget-object v7, v7, Lkjp;->b:Lwyx;

    .line 950
    .line 951
    :goto_13
    sget-object v12, Lkkj;->a:Lxhg;

    .line 952
    .line 953
    invoke-virtual {v12}, Lxgw;->b()Lxhu;

    .line 954
    .line 955
    .line 956
    move-result-object v12

    .line 957
    check-cast v12, Lxhd;

    .line 958
    .line 959
    const-string v13, "prefilterCandidates"

    .line 960
    .line 961
    const/16 v14, 0x29a

    .line 962
    .line 963
    invoke-interface {v12, v3, v13, v14, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 964
    .line 965
    .line 966
    move-result-object v12

    .line 967
    check-cast v12, Lxhd;

    .line 968
    .line 969
    const-string v13, "[UserDictionaryTypoLc] Pre-filter kept %d of %d user history words as out-of-vocabulary."

    .line 970
    .line 971
    invoke-virtual {v7}, Lwyx;->size()I

    .line 972
    .line 973
    .line 974
    move-result v14

    .line 975
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 976
    .line 977
    .line 978
    move-result v0

    .line 979
    invoke-interface {v12, v13, v14, v0}, Lxhd;->z(Ljava/lang/String;II)V
    :try_end_14
    .catch Ljava/lang/RuntimeException; {:try_start_14 .. :try_end_14} :catch_4

    .line 980
    .line 981
    .line 982
    move-object v0, v7

    .line 983
    goto :goto_14

    .line 984
    :catch_4
    move-exception v0

    .line 985
    move-object/from16 v18, v0

    .line 986
    .line 987
    sget-object v0, Lkkj;->a:Lxhg;

    .line 988
    .line 989
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 990
    .line 991
    .line 992
    move-result-object v12

    .line 993
    const-string v15, "prefilterCandidates"

    .line 994
    .line 995
    const/16 v16, 0x2a1

    .line 996
    .line 997
    const-string v13, "[UserDictionaryTypoLc] Out-of-vocabulary pre-filter threw. Skipping user history audit."

    .line 998
    .line 999
    const-string v14, "com/google/android/apps/inputmethod/libs/trainingcache/resulthandler/UserDictionaryTypoLcResultHandler"

    .line 1000
    .line 1001
    move-object/from16 v17, v8

    .line 1002
    .line 1003
    invoke-static/range {v12 .. v18}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 1004
    .line 1005
    .line 1006
    sget-object v0, Lxed;->a:Lwyx;

    .line 1007
    .line 1008
    :cond_1c
    :goto_14
    invoke-interface {v0}, Ljava/util/List;->isEmpty()Z

    .line 1009
    .line 1010
    .line 1011
    move-result v7

    .line 1012
    if-nez v7, :cond_20

    .line 1013
    .line 1014
    sget-object v7, Lkjy;->d:Lomh;

    .line 1015
    .line 1016
    invoke-interface {v7}, Lomh;->g()Ljava/lang/Object;

    .line 1017
    .line 1018
    .line 1019
    move-result-object v7

    .line 1020
    check-cast v7, Ljava/lang/Long;

    .line 1021
    .line 1022
    invoke-virtual {v7}, Ljava/lang/Long;->longValue()J

    .line 1023
    .line 1024
    .line 1025
    move-result-wide v7

    .line 1026
    invoke-static {v7, v8}, Lkkj;->a(J)I

    .line 1027
    .line 1028
    .line 1029
    move-result v7

    .line 1030
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 1031
    .line 1032
    .line 1033
    move-result v8

    .line 1034
    if-le v8, v7, :cond_1d

    .line 1035
    .line 1036
    sget-object v8, Lkkj;->a:Lxhg;

    .line 1037
    .line 1038
    invoke-virtual {v8}, Lxgw;->b()Lxhu;

    .line 1039
    .line 1040
    .line 1041
    move-result-object v8

    .line 1042
    check-cast v8, Lxhd;

    .line 1043
    .line 1044
    const/16 v12, 0x170

    .line 1045
    .line 1046
    invoke-interface {v8, v3, v2, v12, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1047
    .line 1048
    .line 1049
    move-result-object v8

    .line 1050
    check-cast v8, Lxhd;

    .line 1051
    .line 1052
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 1053
    .line 1054
    .line 1055
    move-result v12

    .line 1056
    const-string v13, "[UserDictionaryTypoLc] Capping candidate audit from %d to %d words."

    .line 1057
    .line 1058
    invoke-interface {v8, v13, v12, v7}, Lxhd;->z(Ljava/lang/String;II)V

    .line 1059
    .line 1060
    .line 1061
    new-instance v8, Ljava/util/ArrayList;

    .line 1062
    .line 1063
    invoke-direct {v8, v0}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

    .line 1064
    .line 1065
    .line 1066
    invoke-static {v8}, Ljava/util/Collections;->shuffle(Ljava/util/List;)V

    .line 1067
    .line 1068
    .line 1069
    invoke-interface {v8, v6, v7}, Ljava/util/List;->subList(II)Ljava/util/List;

    .line 1070
    .line 1071
    .line 1072
    move-result-object v0

    .line 1073
    :cond_1d
    sget-object v6, Lkkj;->a:Lxhg;

    .line 1074
    .line 1075
    invoke-virtual {v6}, Lxgw;->b()Lxhu;

    .line 1076
    .line 1077
    .line 1078
    move-result-object v6

    .line 1079
    check-cast v6, Lxhd;

    .line 1080
    .line 1081
    const/16 v7, 0x179

    .line 1082
    .line 1083
    invoke-interface {v6, v3, v2, v7, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1084
    .line 1085
    .line 1086
    move-result-object v2

    .line 1087
    check-cast v2, Lxhd;

    .line 1088
    .line 1089
    const-string v3, "[UserDictionaryTypoLc] Auditing %d reconstructed user history words with LLM."

    .line 1090
    .line 1091
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 1092
    .line 1093
    .line 1094
    move-result v4

    .line 1095
    invoke-interface {v2, v3, v4}, Lxhd;->u(Ljava/lang/String;I)V

    .line 1096
    .line 1097
    .line 1098
    iget-object v2, v5, Lkkj;->c:Landroid/content/Context;

    .line 1099
    .line 1100
    invoke-interface {v0}, Ljava/util/List;->isEmpty()Z

    .line 1101
    .line 1102
    .line 1103
    move-result v3

    .line 1104
    if-eqz v3, :cond_1e

    .line 1105
    .line 1106
    invoke-static {}, Lkkg;->a()Lkkg;

    .line 1107
    .line 1108
    .line 1109
    move-result-object v0

    .line 1110
    invoke-static {v0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 1111
    .line 1112
    .line 1113
    move-result-object v0

    .line 1114
    goto/16 :goto_16

    .line 1115
    .line 1116
    :cond_1e
    invoke-static {}, Ljava/util/concurrent/Executors;->newSingleThreadScheduledExecutor()Ljava/util/concurrent/ScheduledExecutorService;

    .line 1117
    .line 1118
    .line 1119
    move-result-object v3

    .line 1120
    invoke-static {v3}, Lxku;->aa(Ljava/util/concurrent/ScheduledExecutorService;)Lycf;

    .line 1121
    .line 1122
    .line 1123
    move-result-object v3

    .line 1124
    :try_start_15
    new-instance v4, Livl;

    .line 1125
    .line 1126
    invoke-static {}, Lqht;->b()Lqhw;

    .line 1127
    .line 1128
    .line 1129
    move-result-object v6

    .line 1130
    sget-object v7, Liwk;->a:Liwk;

    .line 1131
    .line 1132
    invoke-virtual {v7}, Laaxe;->n()Laawz;

    .line 1133
    .line 1134
    .line 1135
    move-result-object v7

    .line 1136
    sget-object v8, Live;->c:Lomh;

    .line 1137
    .line 1138
    invoke-interface {v8}, Lomh;->g()Ljava/lang/Object;

    .line 1139
    .line 1140
    .line 1141
    move-result-object v8

    .line 1142
    check-cast v8, Ljava/lang/Long;

    .line 1143
    .line 1144
    invoke-virtual {v8}, Ljava/lang/Long;->intValue()I

    .line 1145
    .line 1146
    .line 1147
    move-result v8

    .line 1148
    invoke-virtual {v7}, Laawz;->O()V

    .line 1149
    .line 1150
    .line 1151
    iget-object v12, v7, Laawz;->b:Laaxe;

    .line 1152
    .line 1153
    check-cast v12, Liwk;

    .line 1154
    .line 1155
    const/4 v13, 0x1

    .line 1156
    iput v13, v12, Liwk;->c:I

    .line 1157
    .line 1158
    invoke-static {v8}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 1159
    .line 1160
    .line 1161
    move-result-object v8

    .line 1162
    iput-object v8, v12, Liwk;->d:Ljava/lang/Object;

    .line 1163
    .line 1164
    sget-object v8, Live;->b:Lomh;

    .line 1165
    .line 1166
    invoke-interface {v8}, Lomh;->g()Ljava/lang/Object;

    .line 1167
    .line 1168
    .line 1169
    move-result-object v8

    .line 1170
    check-cast v8, Ljava/lang/Long;

    .line 1171
    .line 1172
    invoke-virtual {v8}, Ljava/lang/Long;->intValue()I

    .line 1173
    .line 1174
    .line 1175
    move-result v8

    .line 1176
    invoke-virtual {v7}, Laawz;->O()V

    .line 1177
    .line 1178
    .line 1179
    iget-object v12, v7, Laawz;->b:Laaxe;

    .line 1180
    .line 1181
    check-cast v12, Liwk;

    .line 1182
    .line 1183
    iget v14, v12, Liwk;->b:I

    .line 1184
    .line 1185
    or-int/2addr v14, v13

    .line 1186
    iput v14, v12, Liwk;->b:I

    .line 1187
    .line 1188
    iput v8, v12, Liwk;->e:I

    .line 1189
    .line 1190
    invoke-virtual {v7}, Laawz;->J()Laaxe;

    .line 1191
    .line 1192
    .line 1193
    move-result-object v7

    .line 1194
    check-cast v7, Liwk;

    .line 1195
    .line 1196
    invoke-direct {v4, v2, v6, v3, v7}, Livl;-><init>(Landroid/content/Context;Lqhw;Lycf;Liwk;)V
    :try_end_15
    .catchall {:try_start_15 .. :try_end_15} :catchall_7

    .line 1197
    .line 1198
    .line 1199
    sget-object v2, Lzpg;->a:Lzpg;

    .line 1200
    .line 1201
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 1202
    .line 1203
    .line 1204
    move-result-object v2

    .line 1205
    invoke-virtual {v2}, Laawz;->O()V

    .line 1206
    .line 1207
    .line 1208
    iget-object v6, v2, Laawz;->b:Laaxe;

    .line 1209
    .line 1210
    check-cast v6, Lzpg;

    .line 1211
    .line 1212
    iget v7, v6, Lzpg;->b:I

    .line 1213
    .line 1214
    or-int/lit8 v7, v7, 0x8

    .line 1215
    .line 1216
    iput v7, v6, Lzpg;->b:I

    .line 1217
    .line 1218
    const/16 v7, 0x40

    .line 1219
    .line 1220
    iput v7, v6, Lzpg;->g:I

    .line 1221
    .line 1222
    invoke-virtual {v2}, Laawz;->O()V

    .line 1223
    .line 1224
    .line 1225
    iget-object v6, v2, Laawz;->b:Laaxe;

    .line 1226
    .line 1227
    check-cast v6, Lzpg;

    .line 1228
    .line 1229
    iget v7, v6, Lzpg;->b:I

    .line 1230
    .line 1231
    or-int/lit8 v7, v7, 0x4

    .line 1232
    .line 1233
    iput v7, v6, Lzpg;->b:I

    .line 1234
    .line 1235
    iput v13, v6, Lzpg;->f:I

    .line 1236
    .line 1237
    const-string v6, "\n\n"

    .line 1238
    .line 1239
    invoke-virtual {v2, v6}, Laawz;->cu(Ljava/lang/String;)V

    .line 1240
    .line 1241
    .line 1242
    const-string v6, "</words>"

    .line 1243
    .line 1244
    invoke-virtual {v2, v6}, Laawz;->cu(Ljava/lang/String;)V

    .line 1245
    .line 1246
    .line 1247
    const-string v6, "<words>"

    .line 1248
    .line 1249
    invoke-virtual {v2, v6}, Laawz;->cu(Ljava/lang/String;)V

    .line 1250
    .line 1251
    .line 1252
    const-string v6, "Input:"

    .line 1253
    .line 1254
    invoke-virtual {v2, v6}, Laawz;->cu(Ljava/lang/String;)V

    .line 1255
    .line 1256
    .line 1257
    const-string v6, "Example:"

    .line 1258
    .line 1259
    invoke-virtual {v2, v6}, Laawz;->cu(Ljava/lang/String;)V

    .line 1260
    .line 1261
    .line 1262
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    .line 1263
    .line 1264
    .line 1265
    move-result-object v2

    .line 1266
    check-cast v2, Lzpg;

    .line 1267
    .line 1268
    new-instance v12, Lnrb;

    .line 1269
    .line 1270
    invoke-direct {v12, v4, v2}, Lnrb;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 1271
    .line 1272
    .line 1273
    invoke-static {v0}, Lwcs;->bA(Ljava/lang/Object;)V

    .line 1274
    .line 1275
    .line 1276
    instance-of v2, v0, Ljava/util/RandomAccess;

    .line 1277
    .line 1278
    if-eqz v2, :cond_1f

    .line 1279
    .line 1280
    new-instance v2, Lxbj;

    .line 1281
    .line 1282
    invoke-direct {v2, v0}, Lxbi;-><init>(Ljava/util/List;)V

    .line 1283
    .line 1284
    .line 1285
    goto :goto_15

    .line 1286
    :cond_1f
    new-instance v2, Lxbi;

    .line 1287
    .line 1288
    invoke-direct {v2, v0}, Lxbi;-><init>(Ljava/util/List;)V

    .line 1289
    .line 1290
    .line 1291
    :goto_15
    move-object v14, v2

    .line 1292
    new-instance v13, Lkdb;

    .line 1293
    .line 1294
    const/16 v0, 0x12

    .line 1295
    .line 1296
    invoke-direct {v13, v0}, Lkdb;-><init>(I)V

    .line 1297
    .line 1298
    .line 1299
    new-instance v16, Ljava/util/LinkedHashSet;

    .line 1300
    .line 1301
    invoke-direct/range {v16 .. v16}, Ljava/util/LinkedHashSet;-><init>()V

    .line 1302
    .line 1303
    .line 1304
    new-instance v17, Ljava/util/LinkedHashSet;

    .line 1305
    .line 1306
    invoke-direct/range {v17 .. v17}, Ljava/util/LinkedHashSet;-><init>()V

    .line 1307
    .line 1308
    .line 1309
    const/4 v15, 0x0

    .line 1310
    move-object/from16 v18, v3

    .line 1311
    .line 1312
    invoke-static/range {v12 .. v18}, Lkkj;->e(Lnrb;Ljava/util/function/Function;Ljava/util/List;ILjava/util/Set;Ljava/util/Set;Ljava/util/concurrent/Executor;)Lycb;

    .line 1313
    .line 1314
    .line 1315
    move-result-object v0

    .line 1316
    move-object/from16 v2, v18

    .line 1317
    .line 1318
    new-instance v3, Ljxh;

    .line 1319
    .line 1320
    invoke-direct {v3, v4, v2, v10}, Ljxh;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 1321
    .line 1322
    .line 1323
    sget-object v2, Lyav;->a:Lyav;

    .line 1324
    .line 1325
    invoke-interface {v0, v3, v2}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 1326
    .line 1327
    .line 1328
    goto :goto_16

    .line 1329
    :catchall_7
    move-exception v0

    .line 1330
    move-object v2, v3

    .line 1331
    move-object/from16 v18, v0

    .line 1332
    .line 1333
    sget-object v0, Lkkj;->a:Lxhg;

    .line 1334
    .line 1335
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 1336
    .line 1337
    .line 1338
    move-result-object v12

    .line 1339
    const/16 v16, 0x315

    .line 1340
    .line 1341
    const-string v17, "UserDictionaryTypoLcResultHandler.java"

    .line 1342
    .line 1343
    const-string v13, "[UserDictionaryTypoLc] Error initializing LlmServiceAdapter"

    .line 1344
    .line 1345
    const-string v14, "com/google/android/apps/inputmethod/libs/trainingcache/resulthandler/UserDictionaryTypoLcResultHandler"

    .line 1346
    .line 1347
    const-string v15, "auditWordsWithAiCore"

    .line 1348
    .line 1349
    invoke-static/range {v12 .. v18}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 1350
    .line 1351
    .line 1352
    invoke-interface {v2}, Lycf;->shutdown()V

    .line 1353
    .line 1354
    .line 1355
    invoke-static {}, Lkkg;->a()Lkkg;

    .line 1356
    .line 1357
    .line 1358
    move-result-object v0

    .line 1359
    invoke-static {v0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 1360
    .line 1361
    .line 1362
    move-result-object v0

    .line 1363
    goto :goto_16

    .line 1364
    :cond_20
    invoke-static {}, Lkkg;->a()Lkkg;

    .line 1365
    .line 1366
    .line 1367
    move-result-object v0

    .line 1368
    invoke-static {v0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 1369
    .line 1370
    .line 1371
    move-result-object v0

    .line 1372
    :goto_16
    invoke-static {v0}, Lorm;->i(Lycb;)Lorm;

    .line 1373
    .line 1374
    .line 1375
    move-result-object v0

    .line 1376
    new-instance v2, Lkjz;

    .line 1377
    .line 1378
    invoke-direct {v2, v5, v9, v11, v1}, Lkjz;-><init>(Lkkj;ZLjava/util/LinkedHashSet;Lwyx;)V

    .line 1379
    .line 1380
    .line 1381
    iget-object v1, v5, Lkkj;->d:Ljava/util/concurrent/Executor;

    .line 1382
    .line 1383
    invoke-virtual {v0, v2, v1}, Lorm;->s(Lwqz;Ljava/util/concurrent/Executor;)Lorm;

    .line 1384
    .line 1385
    .line 1386
    move-result-object v0

    .line 1387
    return-object v0
.end method
