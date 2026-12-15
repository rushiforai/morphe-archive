.class final Lhhb;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lybn;


# instance fields
.field final synthetic a:J

.field final synthetic b:Lhhc;


# direct methods
.method public constructor <init>(Lhhc;J)V
    .locals 0

    .line 1
    iput-wide p2, p0, Lhhb;->a:J

    .line 2
    .line 3
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lhhb;->b:Lhhc;

    .line 7
    .line 8
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 9
    .line 10
    .line 11
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Throwable;)V
    .locals 7

    .line 1
    sget-object p0, Lhhc;->a:Lxhg;

    .line 2
    .line 3
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    const/16 v4, 0x7c

    .line 8
    .line 9
    const-string v5, "HandwritingModelLoader.java"

    .line 10
    .line 11
    const-string v1, "setupRecognizer#onFailure()"

    .line 12
    .line 13
    const-string v2, "com/google/android/apps/inputmethod/libs/handwriting/ime/HandwritingModelLoader$1"

    .line 14
    .line 15
    const-string v3, "onFailure"

    .line 16
    .line 17
    move-object v6, p1

    .line 18
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 19
    .line 20
    .line 21
    return-void
.end method

.method public final bridge synthetic b(Ljava/lang/Object;)V
    .locals 18

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    move-object/from16 v0, p1

    .line 4
    .line 5
    check-cast v0, Ljava/util/List;

    .line 6
    .line 7
    new-instance v0, Lhdr;

    .line 8
    .line 9
    iget-object v2, v1, Lhhb;->b:Lhhc;

    .line 10
    .line 11
    const/4 v3, 0x2

    .line 12
    invoke-direct {v0, v2, v3}, Lhdr;-><init>(Ljava/lang/Object;I)V

    .line 13
    .line 14
    .line 15
    new-instance v4, Lhja;

    .line 16
    .line 17
    const/4 v5, 0x1

    .line 18
    invoke-direct {v4, v2, v5}, Lhja;-><init>(Lhhc;I)V

    .line 19
    .line 20
    .line 21
    iget-object v6, v2, Lhhc;->f:Lhjb;

    .line 22
    .line 23
    iget-object v7, v2, Lhhc;->g:Lskw;

    .line 24
    .line 25
    invoke-virtual {v6, v0, v7, v5, v4}, Lhjb;->f(Lwrm;Lskw;ZLhiw;)Limy;

    .line 26
    .line 27
    .line 28
    move-result-object v0

    .line 29
    const-string v12, "HandwritingModelLoader.java"

    .line 30
    .line 31
    if-eqz v0, :cond_0

    .line 32
    .line 33
    iget-object v7, v0, Limy;->a:Ljava/lang/Object;

    .line 34
    .line 35
    if-eqz v7, :cond_b

    .line 36
    .line 37
    move-object v8, v7

    .line 38
    check-cast v8, Lfyv;

    .line 39
    .line 40
    invoke-virtual {v8}, Lfyv;->i()Z

    .line 41
    .line 42
    .line 43
    move-result v9

    .line 44
    if-nez v9, :cond_b

    .line 45
    .line 46
    iget-object v0, v0, Limy;->c:Ljava/lang/Object;

    .line 47
    .line 48
    new-instance v9, Lfyu;

    .line 49
    .line 50
    invoke-direct {v9}, Lfyu;-><init>()V

    .line 51
    .line 52
    .line 53
    new-instance v10, Lxnu;

    .line 54
    .line 55
    invoke-direct {v10}, Lxnu;-><init>()V

    .line 56
    .line 57
    .line 58
    invoke-virtual {v10, v9}, Lxnu;->c(Ljava/io/Closeable;)V

    .line 59
    .line 60
    .line 61
    invoke-virtual {v10, v7}, Lxnu;->c(Ljava/io/Closeable;)V

    .line 62
    .line 63
    .line 64
    invoke-virtual {v8}, Lfyv;->h()Ljava/util/Set;

    .line 65
    .line 66
    .line 67
    move-result-object v8

    .line 68
    new-instance v11, Ljava/util/HashSet;

    .line 69
    .line 70
    invoke-direct {v11}, Ljava/util/HashSet;-><init>()V

    .line 71
    .line 72
    .line 73
    new-instance v13, Ljava/util/HashSet;

    .line 74
    .line 75
    invoke-direct {v13}, Ljava/util/HashSet;-><init>()V

    .line 76
    .line 77
    .line 78
    iget-object v14, v2, Lhhc;->h:Lhin;

    .line 79
    .line 80
    move-object v15, v0

    .line 81
    check-cast v15, Lhjh;

    .line 82
    .line 83
    invoke-virtual {v14, v15, v11, v13}, Lhin;->a(Lhjh;Ljava/util/Set;Ljava/util/Set;)V

    .line 84
    .line 85
    .line 86
    invoke-interface {v11}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 87
    .line 88
    .line 89
    move-result-object v14

    .line 90
    :goto_0
    invoke-interface {v14}, Ljava/util/Iterator;->hasNext()Z

    .line 91
    .line 92
    .line 93
    move-result v15

    .line 94
    if-eqz v15, :cond_2

    .line 95
    .line 96
    invoke-interface {v14}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 97
    .line 98
    .line 99
    move-result-object v15

    .line 100
    check-cast v15, Ljava/lang/String;

    .line 101
    .line 102
    invoke-interface {v8, v15}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 103
    .line 104
    .line 105
    move-result v15

    .line 106
    if-nez v15, :cond_1

    .line 107
    .line 108
    :cond_0
    move/from16 p1, v3

    .line 109
    .line 110
    const/4 v4, 0x0

    .line 111
    const/16 v17, 0x0

    .line 112
    .line 113
    goto/16 :goto_6

    .line 114
    .line 115
    :cond_1
    goto :goto_0

    .line 116
    :cond_2
    :try_start_0
    new-instance v14, Ljava/util/HashMap;

    .line 117
    .line 118
    invoke-direct {v14}, Ljava/util/HashMap;-><init>()V

    .line 119
    .line 120
    .line 121
    invoke-interface {v11}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 122
    .line 123
    .line 124
    move-result-object v11

    .line 125
    :goto_1
    invoke-interface {v11}, Ljava/util/Iterator;->hasNext()Z

    .line 126
    .line 127
    .line 128
    move-result v15

    .line 129
    if-eqz v15, :cond_4

    .line 130
    .line 131
    invoke-interface {v11}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 132
    .line 133
    .line 134
    move-result-object v15

    .line 135
    check-cast v15, Ljava/lang/String;

    .line 136
    .line 137
    move/from16 p1, v3

    .line 138
    .line 139
    move-object v3, v7

    .line 140
    check-cast v3, Lfyv;

    .line 141
    .line 142
    invoke-virtual {v3, v15}, Lfyv;->c(Ljava/lang/String;)Lfyw;

    .line 143
    .line 144
    .line 145
    move-result-object v3

    .line 146
    invoke-virtual {v10, v3}, Lxnu;->c(Ljava/io/Closeable;)V

    .line 147
    .line 148
    .line 149
    invoke-static {v3}, Lhhc;->a(Lfyw;)Ljava/io/File;

    .line 150
    .line 151
    .line 152
    move-result-object v16

    .line 153
    if-nez v16, :cond_3

    .line 154
    .line 155
    const/4 v4, 0x0

    .line 156
    const/16 v17, 0x0

    .line 157
    .line 158
    goto/16 :goto_4

    .line 159
    .line 160
    :cond_3
    invoke-virtual/range {v16 .. v16}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    .line 161
    .line 162
    .line 163
    move-result-object v4

    .line 164
    invoke-interface {v14, v15, v4}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 165
    .line 166
    .line 167
    invoke-virtual {v9, v3}, Lfyu;->b(Lfyw;)V

    .line 168
    .line 169
    .line 170
    move/from16 v3, p1

    .line 171
    .line 172
    goto :goto_1

    .line 173
    :cond_4
    move/from16 p1, v3

    .line 174
    .line 175
    const/16 v17, 0x0

    .line 176
    .line 177
    invoke-interface {v13}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 178
    .line 179
    .line 180
    move-result-object v3

    .line 181
    :goto_2
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 182
    .line 183
    .line 184
    move-result v4

    .line 185
    if-eqz v4, :cond_6

    .line 186
    .line 187
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 188
    .line 189
    .line 190
    move-result-object v4

    .line 191
    check-cast v4, Ljava/lang/String;

    .line 192
    .line 193
    invoke-interface {v8, v4}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 194
    .line 195
    .line 196
    move-result v11

    .line 197
    if-eqz v11, :cond_5

    .line 198
    .line 199
    move-object v11, v7

    .line 200
    check-cast v11, Lfyv;

    .line 201
    .line 202
    invoke-virtual {v11, v4}, Lfyv;->c(Ljava/lang/String;)Lfyw;

    .line 203
    .line 204
    .line 205
    move-result-object v11

    .line 206
    invoke-virtual {v10, v11}, Lxnu;->c(Ljava/io/Closeable;)V

    .line 207
    .line 208
    .line 209
    invoke-static {v11}, Lhhc;->a(Lfyw;)Ljava/io/File;

    .line 210
    .line 211
    .line 212
    move-result-object v13

    .line 213
    if-eqz v13, :cond_5

    .line 214
    .line 215
    invoke-virtual {v13}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    .line 216
    .line 217
    .line 218
    move-result-object v13

    .line 219
    invoke-interface {v14, v4, v13}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 220
    .line 221
    .line 222
    invoke-virtual {v9, v11}, Lfyu;->b(Lfyw;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 223
    .line 224
    .line 225
    :cond_5
    goto :goto_2

    .line 226
    :cond_6
    :try_start_1
    iget-object v3, v2, Lhhc;->e:Lhhf;

    .line 227
    .line 228
    iget-object v4, v2, Lhhc;->d:Landroid/content/Context;

    .line 229
    .line 230
    move-object v7, v0

    .line 231
    check-cast v7, Lhjh;

    .line 232
    .line 233
    invoke-static {v7}, Lhin;->b(Lhjh;)Z

    .line 234
    .line 235
    .line 236
    move-result v7

    .line 237
    if-eqz v7, :cond_9

    .line 238
    .line 239
    move-object v7, v0

    .line 240
    check-cast v7, Lhjh;

    .line 241
    .line 242
    iget-object v7, v7, Lhjh;->c:Ljava/lang/String;

    .line 243
    .line 244
    invoke-interface {v14, v7}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 245
    .line 246
    .line 247
    move-result-object v7

    .line 248
    check-cast v7, Ljava/lang/CharSequence;

    .line 249
    .line 250
    invoke-static {v7}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 251
    .line 252
    .line 253
    move-result v7

    .line 254
    if-nez v7, :cond_8

    .line 255
    .line 256
    move-object v7, v0

    .line 257
    check-cast v7, Lhjh;

    .line 258
    .line 259
    iget-object v7, v7, Lhjh;->d:Ljava/lang/String;

    .line 260
    .line 261
    invoke-interface {v14, v7}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 262
    .line 263
    .line 264
    move-result-object v7

    .line 265
    check-cast v7, Ljava/lang/CharSequence;

    .line 266
    .line 267
    invoke-static {v7}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 268
    .line 269
    .line 270
    move-result v7

    .line 271
    if-nez v7, :cond_8

    .line 272
    .line 273
    new-instance v7, Lcom/google/android/libraries/handwriting/classifiers/LSTMRecognizerJNI;

    .line 274
    .line 275
    new-instance v8, Lmqf;

    .line 276
    .line 277
    move-object v11, v0

    .line 278
    check-cast v11, Lhjh;

    .line 279
    .line 280
    iget-object v11, v11, Lhjh;->c:Ljava/lang/String;

    .line 281
    .line 282
    invoke-interface {v14, v11}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 283
    .line 284
    .line 285
    move-result-object v11

    .line 286
    check-cast v11, Ljava/lang/String;

    .line 287
    .line 288
    move-object v13, v0

    .line 289
    check-cast v13, Lhjh;

    .line 290
    .line 291
    iget-object v13, v13, Lhjh;->d:Ljava/lang/String;

    .line 292
    .line 293
    invoke-interface {v14, v13}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 294
    .line 295
    .line 296
    move-result-object v13

    .line 297
    check-cast v13, Ljava/lang/String;

    .line 298
    .line 299
    move-object v15, v0

    .line 300
    check-cast v15, Lhjh;

    .line 301
    .line 302
    iget-object v15, v15, Lhjh;->e:Ljava/lang/String;

    .line 303
    .line 304
    invoke-interface {v14, v15}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 305
    .line 306
    .line 307
    move-result-object v14

    .line 308
    check-cast v14, Ljava/lang/String;

    .line 309
    .line 310
    new-instance v15, Lmqe;

    .line 311
    .line 312
    check-cast v0, Lhjh;

    .line 313
    .line 314
    iget-object v0, v0, Lhjh;->h:Lhjg;

    .line 315
    .line 316
    if-nez v0, :cond_7

    .line 317
    .line 318
    sget-object v0, Lhjg;->a:Lhjg;

    .line 319
    .line 320
    :cond_7
    iget-boolean v0, v0, Lhjg;->b:Z

    .line 321
    .line 322
    invoke-direct {v15, v0}, Lmqe;-><init>(Z)V

    .line 323
    .line 324
    .line 325
    invoke-direct {v8, v11, v13, v14, v15}, Lmqf;-><init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Lmqe;)V

    .line 326
    .line 327
    .line 328
    invoke-direct {v7, v8, v4}, Lcom/google/android/libraries/handwriting/classifiers/LSTMRecognizerJNI;-><init>(Lmqf;Landroid/content/Context;)V

    .line 329
    .line 330
    .line 331
    invoke-virtual {v3, v7}, Lhhf;->d(Lmqh;)Z

    .line 332
    .line 333
    .line 334
    move-result v0

    .line 335
    if-eqz v0, :cond_a

    .line 336
    .line 337
    invoke-virtual {v9}, Lfyu;->a()Lfyv;

    .line 338
    .line 339
    .line 340
    move-result-object v0

    .line 341
    invoke-virtual {v10, v0}, Lxnu;->c(Ljava/io/Closeable;)V

    .line 342
    .line 343
    .line 344
    iget-object v3, v6, Lhjb;->d:Ljava/lang/Object;

    .line 345
    .line 346
    monitor-enter v3
    :try_end_1
    .catch Ljava/io/IOException; {:try_start_1 .. :try_end_1} :catch_0
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 347
    :try_start_2
    new-instance v4, Lfyu;

    .line 348
    .line 349
    invoke-direct {v4}, Lfyu;-><init>()V

    .line 350
    .line 351
    .line 352
    iget-object v7, v6, Lhjb;->e:Lfyv;

    .line 353
    .line 354
    invoke-virtual {v4, v7}, Lfyu;->c(Lfyv;)V

    .line 355
    .line 356
    .line 357
    invoke-virtual {v4, v0}, Lfyu;->c(Lfyv;)V

    .line 358
    .line 359
    .line 360
    invoke-virtual {v4}, Lfyu;->a()Lfyv;

    .line 361
    .line 362
    .line 363
    move-result-object v0

    .line 364
    iget-object v4, v6, Lhjb;->e:Lfyv;

    .line 365
    .line 366
    invoke-virtual {v4}, Lfyv;->close()V

    .line 367
    .line 368
    .line 369
    iput-object v0, v6, Lhjb;->e:Lfyv;

    .line 370
    .line 371
    monitor-exit v3

    .line 372
    move v4, v5

    .line 373
    goto :goto_4

    .line 374
    :goto_3
    monitor-exit v3
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 375
    :try_start_3
    throw v0

    .line 376
    :catchall_0
    move-exception v0

    .line 377
    goto :goto_3

    .line 378
    :cond_8
    new-instance v0, Ljava/io/IOException;

    .line 379
    .line 380
    const-string v3, "Could not find file paths for Mapping entries."

    .line 381
    .line 382
    invoke-direct {v0, v3}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 383
    .line 384
    .line 385
    throw v0

    .line 386
    :cond_9
    new-instance v0, Ljava/io/IOException;

    .line 387
    .line 388
    const-string v3, "Missing fields in Mapping entry."

    .line 389
    .line 390
    invoke-direct {v0, v3}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 391
    .line 392
    .line 393
    throw v0
    :try_end_3
    .catch Ljava/io/IOException; {:try_start_3 .. :try_end_3} :catch_0
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 394
    :catch_0
    move-exception v0

    .line 395
    :try_start_4
    sget-object v3, Lhhc;->a:Lxhg;

    .line 396
    .line 397
    invoke-virtual {v3}, Lxgw;->c()Lxhu;

    .line 398
    .line 399
    .line 400
    move-result-object v3

    .line 401
    check-cast v3, Lxhd;

    .line 402
    .line 403
    invoke-interface {v3, v0}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 404
    .line 405
    .line 406
    move-result-object v0

    .line 407
    check-cast v0, Lxhd;

    .line 408
    .line 409
    const-string v3, "com/google/android/apps/inputmethod/libs/handwriting/ime/HandwritingModelLoader"

    .line 410
    .line 411
    const-string v4, "setupRecognizer"

    .line 412
    .line 413
    const/16 v6, 0xd4

    .line 414
    .line 415
    invoke-interface {v0, v3, v4, v6, v12}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 416
    .line 417
    .line 418
    move-result-object v0

    .line 419
    check-cast v0, Lxhd;

    .line 420
    .line 421
    const-string v3, "setupRecognizer()"

    .line 422
    .line 423
    invoke-interface {v0, v3}, Lxhd;->t(Ljava/lang/String;)V
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_1

    .line 424
    .line 425
    .line 426
    :cond_a
    move/from16 v4, v17

    .line 427
    .line 428
    :goto_4
    :try_start_5
    invoke-virtual {v10}, Lxnu;->close()V
    :try_end_5
    .catch Ljava/io/IOException; {:try_start_5 .. :try_end_5} :catch_1

    .line 429
    .line 430
    .line 431
    goto :goto_6

    .line 432
    :catch_1
    move-exception v0

    .line 433
    move-object v13, v0

    .line 434
    sget-object v0, Lhhc;->a:Lxhg;

    .line 435
    .line 436
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 437
    .line 438
    .line 439
    move-result-object v7

    .line 440
    const-string v8, "setupRecognizer()"

    .line 441
    .line 442
    const-string v9, "com/google/android/apps/inputmethod/libs/handwriting/ime/HandwritingModelLoader"

    .line 443
    .line 444
    const-string v10, "setupRecognizer"

    .line 445
    .line 446
    const/16 v11, 0xdb

    .line 447
    .line 448
    invoke-static/range {v7 .. v13}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 449
    .line 450
    .line 451
    goto :goto_6

    .line 452
    :catchall_1
    move-exception v0

    .line 453
    move-object v1, v0

    .line 454
    :try_start_6
    invoke-virtual {v10}, Lxnu;->close()V
    :try_end_6
    .catch Ljava/io/IOException; {:try_start_6 .. :try_end_6} :catch_2

    .line 455
    .line 456
    .line 457
    goto :goto_5

    .line 458
    :catch_2
    move-exception v0

    .line 459
    move-object v13, v0

    .line 460
    sget-object v0, Lhhc;->a:Lxhg;

    .line 461
    .line 462
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 463
    .line 464
    .line 465
    move-result-object v7

    .line 466
    const-string v8, "setupRecognizer()"

    .line 467
    .line 468
    const-string v9, "com/google/android/apps/inputmethod/libs/handwriting/ime/HandwritingModelLoader"

    .line 469
    .line 470
    const-string v10, "setupRecognizer"

    .line 471
    .line 472
    const/16 v11, 0xdb

    .line 473
    .line 474
    invoke-static/range {v7 .. v13}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 475
    .line 476
    .line 477
    :goto_5
    throw v1

    .line 478
    :cond_b
    move/from16 p1, v3

    .line 479
    .line 480
    const/16 v17, 0x0

    .line 481
    .line 482
    move/from16 v4, v17

    .line 483
    .line 484
    :goto_6
    if-eqz v4, :cond_c

    .line 485
    .line 486
    iget-object v0, v2, Lhhc;->b:Lqhw;

    .line 487
    .line 488
    iget-wide v6, v1, Lhhb;->a:J

    .line 489
    .line 490
    sget-object v1, Lhig;->b:Lhig;

    .line 491
    .line 492
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 493
    .line 494
    .line 495
    move-result-wide v8

    .line 496
    sub-long/2addr v8, v6

    .line 497
    invoke-interface {v0, v1, v8, v9}, Lqhw;->p(Lqif;J)V

    .line 498
    .line 499
    .line 500
    sget-object v0, Lxra;->m:Lxra;

    .line 501
    .line 502
    goto :goto_7

    .line 503
    :cond_c
    sget-object v0, Lxra;->n:Lxra;

    .line 504
    .line 505
    :goto_7
    iget-object v1, v2, Lhhc;->b:Lqhw;

    .line 506
    .line 507
    sget-object v3, Lhid;->a:Lhid;

    .line 508
    .line 509
    iget-object v6, v2, Lhhc;->g:Lskw;

    .line 510
    .line 511
    const/4 v7, -0x1

    .line 512
    invoke-static {v7}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 513
    .line 514
    .line 515
    move-result-object v7

    .line 516
    const/4 v8, 0x4

    .line 517
    new-array v8, v8, [Ljava/lang/Object;

    .line 518
    .line 519
    aput-object v7, v8, p1

    .line 520
    .line 521
    iget-object v2, v2, Lhhc;->e:Lhhf;

    .line 522
    .line 523
    iget-boolean v7, v2, Lhhf;->f:Z

    .line 524
    .line 525
    invoke-static {v7}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 526
    .line 527
    .line 528
    move-result-object v7

    .line 529
    aput-object v0, v8, v17

    .line 530
    .line 531
    aput-object v6, v8, v5

    .line 532
    .line 533
    const/4 v0, 0x3

    .line 534
    aput-object v7, v8, v0

    .line 535
    .line 536
    invoke-interface {v1, v3, v8}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 537
    .line 538
    .line 539
    sget-object v0, Lnqi;->a:Lnqi;

    .line 540
    .line 541
    new-instance v1, Lhhd;

    .line 542
    .line 543
    invoke-direct {v1, v2, v4}, Lhhd;-><init>(Lhhf;Z)V

    .line 544
    .line 545
    .line 546
    invoke-interface {v0, v1}, Lycf;->execute(Ljava/lang/Runnable;)V

    .line 547
    .line 548
    .line 549
    return-void
.end method
