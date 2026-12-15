.class public final Lcom/google/android/libraries/inputmethod/survey/SurveyActivity;
.super Laf;
.source "PG"


# instance fields
.field private o:Lvqv;


# direct methods
.method public constructor <init>()V
    .locals 0

    .line 1
    invoke-direct {p0}, Laf;-><init>()V

    .line 2
    .line 3
    .line 4
    return-void
.end method


# virtual methods
.method protected final onCreate(Landroid/os/Bundle;)V
    .locals 1

    .line 1
    invoke-super {p0, p1}, Laf;->onCreate(Landroid/os/Bundle;)V

    .line 2
    .line 3
    .line 4
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/survey/SurveyActivity;->getIntent()Landroid/content/Intent;

    .line 5
    .line 6
    .line 7
    move-result-object p1

    .line 8
    invoke-virtual {p1}, Landroid/content/Intent;->getExtras()Landroid/os/Bundle;

    .line 9
    .line 10
    .line 11
    move-result-object p1

    .line 12
    if-nez p1, :cond_0

    .line 13
    .line 14
    const/4 p1, 0x0

    .line 15
    goto :goto_0

    .line 16
    :cond_0
    const-string v0, "key_survey_data"

    .line 17
    .line 18
    invoke-virtual {p1, v0}, Landroid/os/Bundle;->getParcelable(Ljava/lang/String;)Landroid/os/Parcelable;

    .line 19
    .line 20
    .line 21
    move-result-object p1

    .line 22
    check-cast p1, Lvqv;

    .line 23
    .line 24
    :goto_0
    iput-object p1, p0, Lcom/google/android/libraries/inputmethod/survey/SurveyActivity;->o:Lvqv;

    .line 25
    .line 26
    const p1, 0x7f0e07c3

    .line 27
    .line 28
    .line 29
    invoke-virtual {p0, p1}, Lmr;->setContentView(I)V

    .line 30
    .line 31
    .line 32
    return-void
.end method

.method protected final onDestroy()V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-object v0, p0, Lcom/google/android/libraries/inputmethod/survey/SurveyActivity;->o:Lvqv;

    .line 3
    .line 4
    invoke-super {p0}, Laf;->onDestroy()V

    .line 5
    .line 6
    .line 7
    return-void
.end method

.method protected final onStart()V
    .locals 24

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    invoke-super {v1}, Laf;->onStart()V

    .line 4
    .line 5
    .line 6
    iget-object v2, v1, Lcom/google/android/libraries/inputmethod/survey/SurveyActivity;->o:Lvqv;

    .line 7
    .line 8
    if-eqz v2, :cond_3f

    .line 9
    .line 10
    new-instance v0, Lqsb;

    .line 11
    .line 12
    const/16 v3, 0x12

    .line 13
    .line 14
    invoke-direct {v0, v1, v3}, Lqsb;-><init>(Ljava/lang/Object;I)V

    .line 15
    .line 16
    .line 17
    new-instance v3, Lacjv;

    .line 18
    .line 19
    const/4 v4, 0x0

    .line 20
    invoke-direct {v3, v0, v4}, Lacjv;-><init>(Ljava/lang/Object;[B)V

    .line 21
    .line 22
    .line 23
    sget-object v5, Lvqh;->a:Lvqh;

    .line 24
    .line 25
    invoke-static {}, Ltsh;->w()I

    .line 26
    .line 27
    .line 28
    move-result v0

    .line 29
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 30
    .line 31
    .line 32
    move-result-object v6

    .line 33
    invoke-virtual {v6}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 34
    .line 35
    .line 36
    if-lez v0, :cond_3e

    .line 37
    .line 38
    sget-object v7, Lvqi;->a:Lvqi;

    .line 39
    .line 40
    new-instance v8, Lwys;

    .line 41
    .line 42
    const/4 v9, 0x4

    .line 43
    invoke-direct {v8, v9}, Lwym;-><init>(I)V

    .line 44
    .line 45
    .line 46
    new-instance v10, Lbmt;

    .line 47
    .line 48
    invoke-static {}, Loap;->a()Loam;

    .line 49
    .line 50
    .line 51
    move-result-object v11

    .line 52
    iget-object v11, v11, Loam;->j:Ljava/lang/String;

    .line 53
    .line 54
    const-string v12, "DeviceMode"

    .line 55
    .line 56
    invoke-direct {v10, v12, v11}, Lbmt;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 57
    .line 58
    .line 59
    invoke-virtual {v8, v10}, Lwys;->h(Ljava/lang/Object;)V

    .line 60
    .line 61
    .line 62
    invoke-static {}, Lriy;->a()Lriy;

    .line 63
    .line 64
    .line 65
    move-result-object v10

    .line 66
    if-eqz v10, :cond_1

    .line 67
    .line 68
    iget-object v11, v10, Lriy;->b:Ljava/lang/String;

    .line 69
    .line 70
    if-eqz v11, :cond_0

    .line 71
    .line 72
    new-instance v12, Lbmt;

    .line 73
    .line 74
    const-string v13, "NetworkCountryIso"

    .line 75
    .line 76
    invoke-direct {v12, v13, v11}, Lbmt;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 77
    .line 78
    .line 79
    invoke-virtual {v8, v12}, Lwys;->h(Ljava/lang/Object;)V

    .line 80
    .line 81
    .line 82
    :cond_0
    iget-object v10, v10, Lriy;->a:Ljava/lang/String;

    .line 83
    .line 84
    if-eqz v10, :cond_1

    .line 85
    .line 86
    new-instance v11, Lbmt;

    .line 87
    .line 88
    const-string v12, "SimCountryIso"

    .line 89
    .line 90
    invoke-direct {v11, v12, v10}, Lbmt;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 91
    .line 92
    .line 93
    invoke-virtual {v8, v11}, Lwys;->h(Ljava/lang/Object;)V

    .line 94
    .line 95
    .line 96
    :cond_1
    invoke-static {}, Laakf;->l()Lpho;

    .line 97
    .line 98
    .line 99
    move-result-object v10

    .line 100
    if-eqz v10, :cond_2

    .line 101
    .line 102
    new-instance v11, Lbmt;

    .line 103
    .line 104
    invoke-interface {v10}, Lpho;->i()Lskw;

    .line 105
    .line 106
    .line 107
    move-result-object v10

    .line 108
    iget-object v10, v10, Lskw;->n:Ljava/lang/String;

    .line 109
    .line 110
    const-string v12, "CurrentInputMethodEntry"

    .line 111
    .line 112
    invoke-direct {v11, v12, v10}, Lbmt;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 113
    .line 114
    .line 115
    invoke-virtual {v8, v11}, Lwys;->h(Ljava/lang/Object;)V

    .line 116
    .line 117
    .line 118
    :cond_2
    invoke-virtual {v8}, Lwys;->g()Lwyx;

    .line 119
    .line 120
    .line 121
    move-result-object v8

    .line 122
    invoke-virtual {v1}, Landroid/app/Activity;->getApplicationContext()Landroid/content/Context;

    .line 123
    .line 124
    .line 125
    move-result-object v10

    .line 126
    invoke-static {v10}, Lrnx;->d(Landroid/content/Context;)V

    .line 127
    .line 128
    .line 129
    sget-object v10, Lvqq;->a:Lvqq;

    .line 130
    .line 131
    new-instance v11, Ladnf;

    .line 132
    .line 133
    invoke-direct {v11}, Ladnf;-><init>()V

    .line 134
    .line 135
    .line 136
    sget-object v12, Lvqq;->b:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 137
    .line 138
    monitor-enter v12

    .line 139
    :try_start_0
    sget-object v13, Labcu;->a:Labcu;

    .line 140
    .line 141
    invoke-virtual {v13}, Laaxe;->n()Laawz;

    .line 142
    .line 143
    .line 144
    move-result-object v13

    .line 145
    invoke-virtual {v6}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 146
    .line 147
    .line 148
    invoke-virtual {v13}, Laawz;->O()V

    .line 149
    .line 150
    .line 151
    iget-object v6, v13, Laawz;->b:Laaxe;

    .line 152
    .line 153
    check-cast v6, Labcu;

    .line 154
    .line 155
    iget v14, v6, Labcu;->b:I

    .line 156
    .line 157
    const/4 v15, 0x1

    .line 158
    or-int/2addr v14, v15

    .line 159
    iput v14, v6, Labcu;->b:I

    .line 160
    .line 161
    iput v0, v6, Labcu;->c:I

    .line 162
    .line 163
    sget-object v0, Lvri;->c:Lswj;

    .line 164
    .line 165
    sget-object v0, Lvri;->b:Landroid/content/Context;

    .line 166
    .line 167
    invoke-static {v0}, Labyf;->a(Landroid/content/Context;)Z

    .line 168
    .line 169
    .line 170
    move-result v0

    .line 171
    invoke-static {v0}, Lvri;->c(Z)Z

    .line 172
    .line 173
    .line 174
    move-result v0

    .line 175
    const/4 v14, 0x2

    .line 176
    if-eqz v0, :cond_8

    .line 177
    .line 178
    invoke-virtual {v5}, Lvqh;->ordinal()I

    .line 179
    .line 180
    .line 181
    move-result v0

    .line 182
    if-eqz v0, :cond_5

    .line 183
    .line 184
    if-eq v0, v15, :cond_4

    .line 185
    .line 186
    if-ne v0, v14, :cond_3

    .line 187
    .line 188
    move v0, v14

    .line 189
    goto :goto_0

    .line 190
    :cond_3
    new-instance v0, Ljava/lang/RuntimeException;

    .line 191
    .line 192
    invoke-direct {v0, v4, v4}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 193
    .line 194
    .line 195
    throw v0

    .line 196
    :cond_4
    move v0, v9

    .line 197
    goto :goto_0

    .line 198
    :cond_5
    const/4 v0, 0x3

    .line 199
    :goto_0
    invoke-virtual {v13}, Laawz;->O()V

    .line 200
    .line 201
    .line 202
    move/from16 v16, v9

    .line 203
    .line 204
    iget-object v9, v13, Laawz;->b:Laaxe;

    .line 205
    .line 206
    check-cast v9, Labcu;

    .line 207
    .line 208
    invoke-static {v0}, La;->ap(I)I

    .line 209
    .line 210
    .line 211
    move-result v0

    .line 212
    iput v0, v9, Labcu;->e:I

    .line 213
    .line 214
    iget v0, v9, Labcu;->b:I

    .line 215
    .line 216
    or-int/2addr v0, v14

    .line 217
    iput v0, v9, Labcu;->b:I

    .line 218
    .line 219
    invoke-virtual {v7}, Lvqi;->ordinal()I

    .line 220
    .line 221
    .line 222
    move-result v0

    .line 223
    if-eqz v0, :cond_7

    .line 224
    .line 225
    if-ne v0, v15, :cond_6

    .line 226
    .line 227
    const/4 v0, 0x3

    .line 228
    goto :goto_1

    .line 229
    :cond_6
    new-instance v0, Ljava/lang/RuntimeException;

    .line 230
    .line 231
    invoke-direct {v0, v4, v4}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 232
    .line 233
    .line 234
    throw v0

    .line 235
    :cond_7
    move/from16 v0, v16

    .line 236
    .line 237
    :goto_1
    invoke-virtual {v13}, Laawz;->O()V

    .line 238
    .line 239
    .line 240
    iget-object v9, v13, Laawz;->b:Laaxe;

    .line 241
    .line 242
    check-cast v9, Labcu;

    .line 243
    .line 244
    invoke-static {v0}, La;->ap(I)I

    .line 245
    .line 246
    .line 247
    move-result v0

    .line 248
    iput v0, v9, Labcu;->f:I

    .line 249
    .line 250
    iget v0, v9, Labcu;->b:I

    .line 251
    .line 252
    or-int/lit8 v0, v0, 0x4

    .line 253
    .line 254
    iput v0, v9, Labcu;->b:I

    .line 255
    .line 256
    goto :goto_2

    .line 257
    :cond_8
    move/from16 v16, v9

    .line 258
    .line 259
    :goto_2
    invoke-virtual {v12}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 260
    .line 261
    .line 262
    move-result v0

    .line 263
    if-eqz v0, :cond_9

    .line 264
    .line 265
    sget-wide v4, Lvrk;->a:J

    .line 266
    .line 267
    invoke-virtual {v2}, Lvqv;->b()V

    .line 268
    .line 269
    .line 270
    invoke-virtual {v3}, Lacjv;->J()V

    .line 271
    .line 272
    .line 273
    sget-object v0, Labct;->j:Labct;

    .line 274
    .line 275
    invoke-virtual {v13, v0}, Laawz;->cF(Labct;)V

    .line 276
    .line 277
    .line 278
    invoke-virtual {v13}, Laawz;->J()Laaxe;

    .line 279
    .line 280
    .line 281
    move-result-object v0

    .line 282
    check-cast v0, Labcu;

    .line 283
    .line 284
    invoke-virtual {v10, v0, v11, v1}, Lvqq;->e(Labcu;Ladnf;Landroid/content/Context;)V

    .line 285
    .line 286
    .line 287
    monitor-exit v12

    .line 288
    goto/16 :goto_13

    .line 289
    .line 290
    :cond_9
    iput-object v2, v10, Lvqq;->d:Lvqv;

    .line 291
    .line 292
    sget-object v0, Lvqw;->b:Lvqw;

    .line 293
    .line 294
    iget-object v9, v10, Lvqq;->c:Lvqr;

    .line 295
    .line 296
    invoke-virtual {v2}, Lvqv;->a()Ljava/lang/String;

    .line 297
    .line 298
    .line 299
    move-result-object v17

    .line 300
    if-nez v17, :cond_a

    .line 301
    .line 302
    sget-wide v17, Lvrk;->a:J

    .line 303
    .line 304
    goto :goto_3

    .line 305
    :cond_a
    iget-object v6, v9, Lvqr;->d:Ljava/util/Map;

    .line 306
    .line 307
    invoke-virtual {v2}, Lvqv;->a()Ljava/lang/String;

    .line 308
    .line 309
    .line 310
    move-result-object v4

    .line 311
    invoke-interface {v6, v4, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 312
    .line 313
    .line 314
    iget-object v4, v9, Lvqr;->e:Ljava/util/Map;

    .line 315
    .line 316
    invoke-virtual {v2}, Lvqv;->a()Ljava/lang/String;

    .line 317
    .line 318
    .line 319
    move-result-object v6

    .line 320
    invoke-interface {v4, v6, v0}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 321
    .line 322
    .line 323
    :goto_3
    invoke-virtual {v2}, Lvqv;->a()Ljava/lang/String;

    .line 324
    .line 325
    .line 326
    move-result-object v0

    .line 327
    iget-object v4, v9, Lvqr;->f:Ljava/util/Map;

    .line 328
    .line 329
    invoke-interface {v4, v0, v3}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 330
    .line 331
    .line 332
    iput-object v3, v10, Lvqq;->l:Lacjv;

    .line 333
    .line 334
    iget-object v0, v10, Lvqq;->h:Lmph;

    .line 335
    .line 336
    iget-wide v3, v2, Lvqv;->e:J

    .line 337
    .line 338
    sget-wide v19, Lvrk;->a:J

    .line 339
    .line 340
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 341
    .line 342
    .line 343
    move-result-object v0

    .line 344
    invoke-virtual {v0}, Lj$/time/Instant;->toEpochMilli()J

    .line 345
    .line 346
    .line 347
    move-result-wide v19

    .line 348
    sub-long v19, v19, v3

    .line 349
    .line 350
    sget-wide v21, Lvrk;->a:J

    .line 351
    .line 352
    cmp-long v0, v19, v21

    .line 353
    .line 354
    if-lez v0, :cond_b

    .line 355
    .line 356
    const-string v0, "SurveyController"

    .line 357
    .line 358
    const-string v3, "Cancelling show request since SurveyData was expired."

    .line 359
    .line 360
    invoke-static {v0, v3}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 361
    .line 362
    .line 363
    invoke-virtual {v10, v2}, Lvqq;->d(Lvqv;)V

    .line 364
    .line 365
    .line 366
    sget-object v0, Labct;->k:Labct;

    .line 367
    .line 368
    invoke-virtual {v13, v0}, Laawz;->cF(Labct;)V

    .line 369
    .line 370
    .line 371
    invoke-virtual {v13}, Laawz;->J()Laaxe;

    .line 372
    .line 373
    .line 374
    move-result-object v0

    .line 375
    check-cast v0, Labcu;

    .line 376
    .line 377
    invoke-virtual {v10, v0, v11, v1}, Lvqq;->e(Labcu;Ladnf;Landroid/content/Context;)V

    .line 378
    .line 379
    .line 380
    monitor-exit v12

    .line 381
    goto/16 :goto_13

    .line 382
    .line 383
    :cond_b
    invoke-virtual {v1}, Landroid/app/Activity;->getPackageName()Ljava/lang/String;

    .line 384
    .line 385
    .line 386
    iget-wide v14, v10, Lvqq;->j:J

    .line 387
    .line 388
    cmp-long v0, v14, v3

    .line 389
    .line 390
    if-gtz v0, :cond_3d

    .line 391
    .line 392
    invoke-virtual {v1}, Landroid/app/Activity;->isFinishing()Z

    .line 393
    .line 394
    .line 395
    move-result v0

    .line 396
    if-eqz v0, :cond_c

    .line 397
    .line 398
    const-string v0, "SurveyController"

    .line 399
    .line 400
    const-string v3, "Cancelling show request since activity was finishing."

    .line 401
    .line 402
    invoke-static {v0, v3}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 403
    .line 404
    .line 405
    invoke-virtual {v10, v2}, Lvqq;->d(Lvqv;)V

    .line 406
    .line 407
    .line 408
    sget-object v0, Labct;->c:Labct;

    .line 409
    .line 410
    invoke-virtual {v13, v0}, Laawz;->cF(Labct;)V

    .line 411
    .line 412
    .line 413
    invoke-virtual {v13}, Laawz;->J()Laaxe;

    .line 414
    .line 415
    .line 416
    move-result-object v0

    .line 417
    check-cast v0, Labcu;

    .line 418
    .line 419
    invoke-virtual {v10, v0, v11, v1}, Lvqq;->e(Labcu;Ladnf;Landroid/content/Context;)V

    .line 420
    .line 421
    .line 422
    monitor-exit v12

    .line 423
    goto/16 :goto_13

    .line 424
    .line 425
    :cond_c
    invoke-virtual {v1}, Landroid/app/Activity;->isDestroyed()Z

    .line 426
    .line 427
    .line 428
    move-result v0

    .line 429
    if-eqz v0, :cond_d

    .line 430
    .line 431
    const-string v0, "SurveyController"

    .line 432
    .line 433
    const-string v3, "Cancelling show request since activity was destroyed."

    .line 434
    .line 435
    invoke-static {v0, v3}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 436
    .line 437
    .line 438
    invoke-virtual {v10, v2}, Lvqq;->d(Lvqv;)V

    .line 439
    .line 440
    .line 441
    sget-object v0, Labct;->b:Labct;

    .line 442
    .line 443
    invoke-virtual {v13, v0}, Laawz;->cF(Labct;)V

    .line 444
    .line 445
    .line 446
    invoke-virtual {v13}, Laawz;->J()Laaxe;

    .line 447
    .line 448
    .line 449
    move-result-object v0

    .line 450
    check-cast v0, Labcu;

    .line 451
    .line 452
    invoke-virtual {v10, v0, v11, v1}, Lvqq;->e(Labcu;Ladnf;Landroid/content/Context;)V

    .line 453
    .line 454
    .line 455
    monitor-exit v12

    .line 456
    goto/16 :goto_13

    .line 457
    .line 458
    :cond_d
    iget-object v3, v2, Lvqv;->b:Labfp;

    .line 459
    .line 460
    if-nez v3, :cond_e

    .line 461
    .line 462
    const-string v0, "SurveyController"

    .line 463
    .line 464
    const-string v3, "Survey payload was null."

    .line 465
    .line 466
    invoke-static {v0, v3}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 467
    .line 468
    .line 469
    goto :goto_4

    .line 470
    :cond_e
    iget-object v0, v3, Labfp;->g:Laaxu;

    .line 471
    .line 472
    invoke-interface {v0}, Laaxu;->size()I

    .line 473
    .line 474
    .line 475
    move-result v0

    .line 476
    if-nez v0, :cond_11

    .line 477
    .line 478
    const-string v0, "SurveyController"

    .line 479
    .line 480
    iget-object v3, v2, Lvqv;->a:Ljava/lang/String;

    .line 481
    .line 482
    const-string v4, "Survey contains no questions. Survey trigger id: "

    .line 483
    .line 484
    invoke-static {v3}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 485
    .line 486
    .line 487
    move-result-object v3

    .line 488
    invoke-virtual {v4, v3}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 489
    .line 490
    .line 491
    move-result-object v3

    .line 492
    invoke-static {v0, v3}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 493
    .line 494
    .line 495
    iget-object v0, v2, Lvqv;->d:Ljava/lang/String;

    .line 496
    .line 497
    invoke-static {v0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 498
    .line 499
    .line 500
    move-result v3

    .line 501
    if-nez v3, :cond_f

    .line 502
    .line 503
    const-string v3, "SurveyController"

    .line 504
    .line 505
    const-string v4, "No survey available reason: "

    .line 506
    .line 507
    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 508
    .line 509
    .line 510
    move-result-object v0

    .line 511
    invoke-virtual {v4, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 512
    .line 513
    .line 514
    move-result-object v0

    .line 515
    invoke-static {v3, v0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 516
    .line 517
    .line 518
    :cond_f
    iget-object v0, v2, Lvqv;->f:Lwyx;

    .line 519
    .line 520
    if-eqz v0, :cond_10

    .line 521
    .line 522
    invoke-virtual {v0}, Lwyx;->isEmpty()Z

    .line 523
    .line 524
    .line 525
    move-result v3

    .line 526
    if-nez v3, :cond_10

    .line 527
    .line 528
    const-string v3, "SurveyController"

    .line 529
    .line 530
    invoke-virtual {v0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 531
    .line 532
    .line 533
    move-result-object v0

    .line 534
    const-string v4, "Backend errors are: "

    .line 535
    .line 536
    invoke-virtual {v4, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 537
    .line 538
    .line 539
    move-result-object v0

    .line 540
    invoke-static {v3, v0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 541
    .line 542
    .line 543
    :cond_10
    :goto_4
    invoke-virtual {v10, v2}, Lvqq;->d(Lvqv;)V

    .line 544
    .line 545
    .line 546
    sget-object v0, Labct;->i:Labct;

    .line 547
    .line 548
    invoke-virtual {v13, v0}, Laawz;->cF(Labct;)V

    .line 549
    .line 550
    .line 551
    invoke-virtual {v13}, Laawz;->J()Laaxe;

    .line 552
    .line 553
    .line 554
    move-result-object v0

    .line 555
    check-cast v0, Labcu;

    .line 556
    .line 557
    invoke-virtual {v10, v0, v11, v1}, Lvqq;->e(Labcu;Ladnf;Landroid/content/Context;)V

    .line 558
    .line 559
    .line 560
    monitor-exit v12

    .line 561
    goto/16 :goto_13

    .line 562
    .line 563
    :cond_11
    sget-object v0, Lvri;->c:Lswj;

    .line 564
    .line 565
    sget-object v0, Lvri;->b:Landroid/content/Context;

    .line 566
    .line 567
    invoke-static {v0}, Labyf;->a(Landroid/content/Context;)Z

    .line 568
    .line 569
    .line 570
    move-result v0

    .line 571
    invoke-static {v0}, Lvri;->c(Z)Z

    .line 572
    .line 573
    .line 574
    move-result v0

    .line 575
    if-eqz v0, :cond_19

    .line 576
    .line 577
    invoke-static {v1}, Lvrk;->m(Landroid/content/Context;)Z

    .line 578
    .line 579
    .line 580
    move-result v0

    .line 581
    if-nez v0, :cond_19

    .line 582
    .line 583
    iget-object v0, v3, Labfp;->d:Labew;

    .line 584
    .line 585
    if-nez v0, :cond_12

    .line 586
    .line 587
    sget-object v0, Labew;->b:Labew;

    .line 588
    .line 589
    :cond_12
    new-instance v4, Laaxn;

    .line 590
    .line 591
    iget-object v0, v0, Labew;->f:Laaxl;

    .line 592
    .line 593
    sget-object v14, Labew;->a:Laaxm;

    .line 594
    .line 595
    invoke-direct {v4, v0, v14}, Laaxn;-><init>(Laaxl;Laaxm;)V

    .line 596
    .line 597
    .line 598
    invoke-virtual {v5}, Lvqh;->ordinal()I

    .line 599
    .line 600
    .line 601
    move-result v0

    .line 602
    if-eqz v0, :cond_14

    .line 603
    .line 604
    const/4 v6, 0x1

    .line 605
    if-eq v0, v6, :cond_13

    .line 606
    .line 607
    const/4 v14, 0x2

    .line 608
    if-eq v0, v14, :cond_15

    .line 609
    .line 610
    new-instance v0, Ljava/lang/RuntimeException;

    .line 611
    .line 612
    const/4 v1, 0x0

    .line 613
    invoke-direct {v0, v1, v1}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 614
    .line 615
    .line 616
    throw v0

    .line 617
    :cond_13
    sget-object v0, Labev;->c:Labev;

    .line 618
    .line 619
    invoke-interface {v4, v0}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 620
    .line 621
    .line 622
    move-result v0

    .line 623
    goto :goto_5

    .line 624
    :cond_14
    sget-object v0, Labev;->b:Labev;

    .line 625
    .line 626
    invoke-interface {v4, v0}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 627
    .line 628
    .line 629
    move-result v0

    .line 630
    :goto_5
    if-nez v0, :cond_15

    .line 631
    .line 632
    invoke-virtual {v10, v2}, Lvqq;->d(Lvqv;)V

    .line 633
    .line 634
    .line 635
    sget-object v0, Labct;->f:Labct;

    .line 636
    .line 637
    invoke-virtual {v13, v0}, Laawz;->cF(Labct;)V

    .line 638
    .line 639
    .line 640
    invoke-virtual {v13}, Laawz;->J()Laaxe;

    .line 641
    .line 642
    .line 643
    move-result-object v0

    .line 644
    check-cast v0, Labcu;

    .line 645
    .line 646
    invoke-virtual {v10, v0, v11, v1}, Lvqq;->e(Labcu;Ladnf;Landroid/content/Context;)V

    .line 647
    .line 648
    .line 649
    monitor-exit v12

    .line 650
    goto/16 :goto_13

    .line 651
    .line 652
    :cond_15
    iget-object v0, v3, Labfp;->e:Labez;

    .line 653
    .line 654
    if-nez v0, :cond_16

    .line 655
    .line 656
    sget-object v0, Labez;->b:Labez;

    .line 657
    .line 658
    :cond_16
    new-instance v4, Laaxn;

    .line 659
    .line 660
    iget-object v0, v0, Labez;->f:Laaxl;

    .line 661
    .line 662
    sget-object v14, Labez;->a:Laaxm;

    .line 663
    .line 664
    invoke-direct {v4, v0, v14}, Laaxn;-><init>(Laaxl;Laaxm;)V

    .line 665
    .line 666
    .line 667
    invoke-virtual {v7}, Lvqi;->ordinal()I

    .line 668
    .line 669
    .line 670
    move-result v0

    .line 671
    if-eqz v0, :cond_18

    .line 672
    .line 673
    const/4 v6, 0x1

    .line 674
    if-ne v0, v6, :cond_17

    .line 675
    .line 676
    sget-object v0, Labey;->b:Labey;

    .line 677
    .line 678
    invoke-interface {v4, v0}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 679
    .line 680
    .line 681
    move-result v0

    .line 682
    goto :goto_6

    .line 683
    :cond_17
    new-instance v0, Ljava/lang/RuntimeException;

    .line 684
    .line 685
    const/4 v1, 0x0

    .line 686
    invoke-direct {v0, v1, v1}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 687
    .line 688
    .line 689
    throw v0

    .line 690
    :cond_18
    sget-object v0, Labey;->c:Labey;

    .line 691
    .line 692
    invoke-interface {v4, v0}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 693
    .line 694
    .line 695
    move-result v0

    .line 696
    :goto_6
    if-nez v0, :cond_19

    .line 697
    .line 698
    invoke-virtual {v10, v2}, Lvqq;->d(Lvqv;)V

    .line 699
    .line 700
    .line 701
    sget-object v0, Labct;->g:Labct;

    .line 702
    .line 703
    invoke-virtual {v13, v0}, Laawz;->cF(Labct;)V

    .line 704
    .line 705
    .line 706
    invoke-virtual {v13}, Laawz;->J()Laaxe;

    .line 707
    .line 708
    .line 709
    move-result-object v0

    .line 710
    check-cast v0, Labcu;

    .line 711
    .line 712
    invoke-virtual {v10, v0, v11, v1}, Lvqq;->e(Labcu;Ladnf;Landroid/content/Context;)V

    .line 713
    .line 714
    .line 715
    monitor-exit v12

    .line 716
    goto/16 :goto_13

    .line 717
    .line 718
    :cond_19
    const-string v0, ""

    .line 719
    .line 720
    iput-object v0, v10, Lvqq;->e:Ljava/lang/String;

    .line 721
    .line 722
    if-nez v8, :cond_1a

    .line 723
    .line 724
    sget-object v0, Lxed;->a:Lwyx;

    .line 725
    .line 726
    goto :goto_7

    .line 727
    :cond_1a
    invoke-static {v8}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 728
    .line 729
    .line 730
    move-result-object v0

    .line 731
    :goto_7
    iput-object v0, v10, Lvqq;->f:Lwyx;

    .line 732
    .line 733
    invoke-virtual {v2}, Lvqv;->a()Ljava/lang/String;

    .line 734
    .line 735
    .line 736
    move-result-object v0

    .line 737
    iget-object v4, v10, Lvqq;->f:Lwyx;

    .line 738
    .line 739
    iget-object v8, v9, Lvqr;->b:Ljava/util/Map;

    .line 740
    .line 741
    invoke-interface {v8, v0, v4}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 742
    .line 743
    .line 744
    iget-object v4, v2, Lvqv;->a:Ljava/lang/String;

    .line 745
    .line 746
    invoke-virtual {v2}, Lvqv;->a()Ljava/lang/String;

    .line 747
    .line 748
    .line 749
    move-result-object v0

    .line 750
    new-instance v9, Lvqt;

    .line 751
    .line 752
    invoke-direct {v9}, Lvqt;-><init>()V

    .line 753
    .line 754
    .line 755
    iget-object v14, v10, Lvqq;->e:Ljava/lang/String;

    .line 756
    .line 757
    iput-object v14, v9, Lvqt;->b:Ljava/lang/String;

    .line 758
    .line 759
    invoke-static {}, Lvri;->d()Z

    .line 760
    .line 761
    .line 762
    move-result v14

    .line 763
    if-eqz v14, :cond_1b

    .line 764
    .line 765
    invoke-interface {v8, v0}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 766
    .line 767
    .line 768
    move-result-object v0

    .line 769
    check-cast v0, Lwyx;

    .line 770
    .line 771
    goto :goto_8

    .line 772
    :cond_1b
    iget-object v0, v10, Lvqq;->f:Lwyx;

    .line 773
    .line 774
    :goto_8
    if-eqz v0, :cond_20

    .line 775
    .line 776
    invoke-virtual {v0}, Lwyx;->isEmpty()Z

    .line 777
    .line 778
    .line 779
    move-result v14

    .line 780
    if-nez v14, :cond_20

    .line 781
    .line 782
    sget-object v14, Labfs;->a:Labfs;

    .line 783
    .line 784
    invoke-virtual {v14}, Laaxe;->n()Laawz;

    .line 785
    .line 786
    .line 787
    move-result-object v14

    .line 788
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 789
    .line 790
    .line 791
    move-result v15

    .line 792
    const/4 v6, 0x0

    .line 793
    :goto_9
    if-ge v6, v15, :cond_1d

    .line 794
    .line 795
    invoke-interface {v0, v6}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 796
    .line 797
    .line 798
    move-result-object v20

    .line 799
    move-object/from16 v8, v20

    .line 800
    .line 801
    check-cast v8, Lbmt;

    .line 802
    .line 803
    sget-object v20, Labfr;->a:Labfr;

    .line 804
    .line 805
    move-object/from16 v22, v0

    .line 806
    .line 807
    invoke-virtual/range {v20 .. v20}, Laaxe;->n()Laawz;

    .line 808
    .line 809
    .line 810
    move-result-object v0

    .line 811
    move/from16 v20, v6

    .line 812
    .line 813
    iget-object v6, v8, Lbmt;->a:Ljava/lang/Object;

    .line 814
    .line 815
    check-cast v6, Ljava/lang/String;

    .line 816
    .line 817
    invoke-virtual {v0}, Laawz;->O()V

    .line 818
    .line 819
    .line 820
    move/from16 v23, v15

    .line 821
    .line 822
    iget-object v15, v0, Laawz;->b:Laaxe;

    .line 823
    .line 824
    check-cast v15, Labfr;

    .line 825
    .line 826
    invoke-static {v6}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 827
    .line 828
    .line 829
    iput-object v6, v15, Labfr;->b:Ljava/lang/String;

    .line 830
    .line 831
    iget-object v6, v8, Lbmt;->b:Ljava/lang/Object;

    .line 832
    .line 833
    check-cast v6, Ljava/lang/String;

    .line 834
    .line 835
    invoke-virtual {v0}, Laawz;->O()V

    .line 836
    .line 837
    .line 838
    iget-object v8, v0, Laawz;->b:Laaxe;

    .line 839
    .line 840
    check-cast v8, Labfr;

    .line 841
    .line 842
    invoke-static {v6}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 843
    .line 844
    .line 845
    iput-object v6, v8, Labfr;->c:Ljava/lang/String;

    .line 846
    .line 847
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 848
    .line 849
    .line 850
    move-result-object v0

    .line 851
    check-cast v0, Labfr;

    .line 852
    .line 853
    invoke-virtual {v14}, Laawz;->O()V

    .line 854
    .line 855
    .line 856
    iget-object v6, v14, Laawz;->b:Laaxe;

    .line 857
    .line 858
    check-cast v6, Labfs;

    .line 859
    .line 860
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 861
    .line 862
    .line 863
    iget-object v8, v6, Labfs;->b:Laaxu;

    .line 864
    .line 865
    invoke-interface {v8}, Laaxu;->c()Z

    .line 866
    .line 867
    .line 868
    move-result v15

    .line 869
    if-nez v15, :cond_1c

    .line 870
    .line 871
    invoke-static {v8}, Laaxe;->E(Laaxu;)Laaxu;

    .line 872
    .line 873
    .line 874
    move-result-object v8

    .line 875
    iput-object v8, v6, Labfs;->b:Laaxu;

    .line 876
    .line 877
    :cond_1c
    iget-object v6, v6, Labfs;->b:Laaxu;

    .line 878
    .line 879
    invoke-interface {v6, v0}, Laaxu;->add(Ljava/lang/Object;)Z

    .line 880
    .line 881
    .line 882
    add-int/lit8 v6, v20, 0x1

    .line 883
    .line 884
    move-object/from16 v0, v22

    .line 885
    .line 886
    move/from16 v15, v23

    .line 887
    .line 888
    goto :goto_9

    .line 889
    :cond_1d
    invoke-virtual {v1}, Landroid/content/Context;->getPackageManager()Landroid/content/pm/PackageManager;

    .line 890
    .line 891
    .line 892
    move-result-object v0

    .line 893
    const-string v6, "Unknown"
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 894
    .line 895
    if-eqz v0, :cond_1f

    .line 896
    .line 897
    :try_start_1
    invoke-virtual {v1}, Landroid/content/Context;->getPackageName()Ljava/lang/String;

    .line 898
    .line 899
    .line 900
    move-result-object v8

    .line 901
    const/4 v15, 0x0

    .line 902
    invoke-virtual {v0, v8, v15}, Landroid/content/pm/PackageManager;->getPackageInfo(Ljava/lang/String;I)Landroid/content/pm/PackageInfo;

    .line 903
    .line 904
    .line 905
    move-result-object v0

    .line 906
    if-eqz v0, :cond_1f

    .line 907
    .line 908
    iget-object v8, v0, Landroid/content/pm/PackageInfo;->versionName:Ljava/lang/String;

    .line 909
    .line 910
    invoke-static {v8}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 911
    .line 912
    .line 913
    move-result v8

    .line 914
    if-nez v8, :cond_1e

    .line 915
    .line 916
    iget-object v6, v0, Landroid/content/pm/PackageInfo;->versionName:Ljava/lang/String;

    .line 917
    .line 918
    goto :goto_a

    .line 919
    :cond_1e
    iget v0, v0, Landroid/content/pm/PackageInfo;->versionCode:I

    .line 920
    .line 921
    invoke-static {v0}, Ljava/lang/Integer;->toString(I)Ljava/lang/String;

    .line 922
    .line 923
    .line 924
    move-result-object v6
    :try_end_1
    .catch Landroid/content/pm/PackageManager$NameNotFoundException; {:try_start_1 .. :try_end_1} :catch_0
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 925
    goto :goto_a

    .line 926
    :catch_0
    move-exception v0

    .line 927
    :try_start_2
    const-string v8, "SurveyUtils"

    .line 928
    .line 929
    const-string v15, "Exception while retrieving application information."

    .line 930
    .line 931
    invoke-static {v8, v15, v0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 932
    .line 933
    .line 934
    :cond_1f
    :goto_a
    move-object v0, v6

    .line 935
    sget-object v6, Labft;->a:Labft;

    .line 936
    .line 937
    invoke-virtual {v6}, Laaxe;->n()Laawz;

    .line 938
    .line 939
    .line 940
    move-result-object v8

    .line 941
    invoke-virtual {v14}, Laawz;->J()Laaxe;

    .line 942
    .line 943
    .line 944
    move-result-object v6

    .line 945
    check-cast v6, Labfs;

    .line 946
    .line 947
    invoke-virtual {v8}, Laawz;->O()V

    .line 948
    .line 949
    .line 950
    iget-object v14, v8, Laawz;->b:Laaxe;

    .line 951
    .line 952
    check-cast v14, Labft;

    .line 953
    .line 954
    invoke-static {v6}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 955
    .line 956
    .line 957
    iput-object v6, v14, Labft;->c:Labfs;

    .line 958
    .line 959
    iget v6, v14, Labft;->b:I

    .line 960
    .line 961
    const/16 v18, 0x1

    .line 962
    .line 963
    or-int/lit8 v15, v6, 0x1

    .line 964
    .line 965
    iput v15, v14, Labft;->b:I

    .line 966
    .line 967
    invoke-virtual {v8}, Laawz;->O()V

    .line 968
    .line 969
    .line 970
    iget-object v14, v8, Laawz;->b:Laaxe;

    .line 971
    .line 972
    check-cast v14, Labft;

    .line 973
    .line 974
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 975
    .line 976
    .line 977
    iput-object v0, v14, Labft;->d:Ljava/lang/String;

    .line 978
    .line 979
    invoke-virtual {v8}, Laawz;->J()Laaxe;

    .line 980
    .line 981
    .line 982
    move-result-object v0

    .line 983
    check-cast v0, Labft;

    .line 984
    .line 985
    iput-object v0, v9, Lvqt;->c:Labft;

    .line 986
    .line 987
    :cond_20
    invoke-static {}, Lvri;->d()Z

    .line 988
    .line 989
    .line 990
    move-result v0

    .line 991
    if-eqz v0, :cond_22

    .line 992
    .line 993
    iget-object v0, v10, Lvqq;->c:Lvqr;

    .line 994
    .line 995
    iget-object v0, v0, Lvqr;->c:Ljava/util/Map;

    .line 996
    .line 997
    invoke-interface {v0, v4}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 998
    .line 999
    .line 1000
    move-result-object v0

    .line 1001
    check-cast v0, Ljava/lang/Long;

    .line 1002
    .line 1003
    if-nez v0, :cond_21

    .line 1004
    .line 1005
    const-wide/16 v14, 0x0

    .line 1006
    .line 1007
    goto :goto_b

    .line 1008
    :cond_21
    invoke-virtual {v0}, Ljava/lang/Long;->longValue()J

    .line 1009
    .line 1010
    .line 1011
    move-result-wide v14

    .line 1012
    goto :goto_b

    .line 1013
    :cond_22
    iget-wide v14, v10, Lvqq;->g:J

    .line 1014
    .line 1015
    :goto_b
    iput-wide v14, v9, Lvqt;->d:J

    .line 1016
    .line 1017
    iget-object v0, v10, Lvqq;->i:Ljava/lang/String;

    .line 1018
    .line 1019
    iput-object v0, v9, Lvqt;->f:Ljava/lang/String;

    .line 1020
    .line 1021
    invoke-static {v1}, Lvrk;->m(Landroid/content/Context;)Z

    .line 1022
    .line 1023
    .line 1024
    move-result v0

    .line 1025
    if-eqz v0, :cond_3a

    .line 1026
    .line 1027
    iget-object v0, v3, Labfp;->c:Labfl;

    .line 1028
    .line 1029
    if-nez v0, :cond_23

    .line 1030
    .line 1031
    sget-object v0, Labfl;->a:Labfl;

    .line 1032
    .line 1033
    :cond_23
    iget-boolean v0, v0, Labfl;->b:Z

    .line 1034
    .line 1035
    if-eqz v0, :cond_24

    .line 1036
    .line 1037
    const-string v0, "WearPayloadValidator"

    .line 1038
    .line 1039
    const-string v2, "Invitation card is not supported for wear surveys."

    .line 1040
    .line 1041
    invoke-static {v0, v2}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 1042
    .line 1043
    .line 1044
    goto/16 :goto_11

    .line 1045
    .line 1046
    :cond_24
    iget-object v0, v3, Labfp;->g:Laaxu;

    .line 1047
    .line 1048
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 1049
    .line 1050
    .line 1051
    move-result-object v0

    .line 1052
    :goto_c
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 1053
    .line 1054
    .line 1055
    move-result v4

    .line 1056
    if-eqz v4, :cond_39

    .line 1057
    .line 1058
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 1059
    .line 1060
    .line 1061
    move-result-object v4

    .line 1062
    check-cast v4, Labfv;

    .line 1063
    .line 1064
    iget v5, v4, Labfv;->i:I

    .line 1065
    .line 1066
    invoke-static {v5}, La;->aD(I)I

    .line 1067
    .line 1068
    .line 1069
    move-result v7

    .line 1070
    const/4 v8, 0x5

    .line 1071
    const/4 v14, 0x6

    .line 1072
    if-eqz v7, :cond_25

    .line 1073
    .line 1074
    const/4 v15, 0x3

    .line 1075
    if-eq v7, v15, :cond_2d

    .line 1076
    .line 1077
    :cond_25
    invoke-static {v5}, La;->aD(I)I

    .line 1078
    .line 1079
    .line 1080
    move-result v7

    .line 1081
    if-eqz v7, :cond_26

    .line 1082
    .line 1083
    if-eq v7, v8, :cond_2d

    .line 1084
    .line 1085
    :cond_26
    const-string v0, "WearPayloadValidator"

    .line 1086
    .line 1087
    const-string v2, "Question type %s is not supported for wear surveys."

    .line 1088
    .line 1089
    invoke-static {v5}, La;->aD(I)I

    .line 1090
    .line 1091
    .line 1092
    move-result v3

    .line 1093
    if-eqz v3, :cond_27

    .line 1094
    .line 1095
    const/4 v4, 0x2

    .line 1096
    if-eq v3, v4, :cond_2c

    .line 1097
    .line 1098
    const/4 v15, 0x3

    .line 1099
    if-eq v3, v15, :cond_2b

    .line 1100
    .line 1101
    move/from16 v4, v16

    .line 1102
    .line 1103
    if-eq v3, v4, :cond_2a

    .line 1104
    .line 1105
    if-eq v3, v8, :cond_29

    .line 1106
    .line 1107
    if-eq v3, v14, :cond_28

    .line 1108
    .line 1109
    :cond_27
    const-string v3, "UNRECOGNIZED"

    .line 1110
    .line 1111
    goto :goto_d

    .line 1112
    :cond_28
    const-string v3, "QUESTION_TYPE_OPEN_TEXT"

    .line 1113
    .line 1114
    goto :goto_d

    .line 1115
    :cond_29
    const-string v3, "QUESTION_TYPE_RATING"

    .line 1116
    .line 1117
    goto :goto_d

    .line 1118
    :cond_2a
    const-string v3, "QUESTION_TYPE_MULTI_SELECT"

    .line 1119
    .line 1120
    goto :goto_d

    .line 1121
    :cond_2b
    const-string v3, "QUESTION_TYPE_SINGLE_SELECT"

    .line 1122
    .line 1123
    goto :goto_d

    .line 1124
    :cond_2c
    const-string v3, "QUESTION_TYPE_UNKNOWN"

    .line 1125
    .line 1126
    :goto_d
    const/4 v6, 0x1

    .line 1127
    new-array v4, v6, [Ljava/lang/Object;

    .line 1128
    .line 1129
    const/16 v21, 0x0

    .line 1130
    .line 1131
    aput-object v3, v4, v21

    .line 1132
    .line 1133
    invoke-static {v2, v4}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 1134
    .line 1135
    .line 1136
    move-result-object v2

    .line 1137
    invoke-static {v0, v2}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 1138
    .line 1139
    .line 1140
    goto :goto_11

    .line 1141
    :cond_2d
    invoke-static {v5}, La;->aD(I)I

    .line 1142
    .line 1143
    .line 1144
    move-result v5

    .line 1145
    if-nez v5, :cond_2e

    .line 1146
    .line 1147
    const/4 v5, 0x1

    .line 1148
    :cond_2e
    if-ne v5, v8, :cond_38

    .line 1149
    .line 1150
    iget v5, v4, Labfv;->c:I

    .line 1151
    .line 1152
    if-ne v5, v14, :cond_2f

    .line 1153
    .line 1154
    iget-object v5, v4, Labfv;->d:Ljava/lang/Object;

    .line 1155
    .line 1156
    check-cast v5, Labfx;

    .line 1157
    .line 1158
    goto :goto_e

    .line 1159
    :cond_2f
    sget-object v5, Labfx;->a:Labfx;

    .line 1160
    .line 1161
    :goto_e
    iget v5, v5, Labfx;->b:I

    .line 1162
    .line 1163
    invoke-static {v5}, La;->aD(I)I

    .line 1164
    .line 1165
    .line 1166
    move-result v5

    .line 1167
    if-nez v5, :cond_30

    .line 1168
    .line 1169
    const/4 v5, 0x1

    .line 1170
    :cond_30
    if-eq v5, v14, :cond_38

    .line 1171
    .line 1172
    const-string v0, "WearPayloadValidator"

    .line 1173
    .line 1174
    const-string v2, "Rating type %s is not supported for wear surveys."

    .line 1175
    .line 1176
    iget v3, v4, Labfv;->c:I

    .line 1177
    .line 1178
    if-ne v3, v14, :cond_31

    .line 1179
    .line 1180
    iget-object v3, v4, Labfv;->d:Ljava/lang/Object;

    .line 1181
    .line 1182
    check-cast v3, Labfx;

    .line 1183
    .line 1184
    goto :goto_f

    .line 1185
    :cond_31
    sget-object v3, Labfx;->a:Labfx;

    .line 1186
    .line 1187
    :goto_f
    iget v3, v3, Labfx;->b:I

    .line 1188
    .line 1189
    invoke-static {v3}, La;->aD(I)I

    .line 1190
    .line 1191
    .line 1192
    move-result v3

    .line 1193
    if-eqz v3, :cond_32

    .line 1194
    .line 1195
    const/4 v4, 0x2

    .line 1196
    if-eq v3, v4, :cond_37

    .line 1197
    .line 1198
    const/4 v15, 0x3

    .line 1199
    if-eq v3, v15, :cond_36

    .line 1200
    .line 1201
    const/4 v5, 0x4

    .line 1202
    if-eq v3, v5, :cond_35

    .line 1203
    .line 1204
    if-eq v3, v8, :cond_34

    .line 1205
    .line 1206
    if-eq v3, v14, :cond_33

    .line 1207
    .line 1208
    :cond_32
    const-string v3, "UNRECOGNIZED"

    .line 1209
    .line 1210
    goto :goto_10

    .line 1211
    :cond_33
    const-string v3, "RATING_TYPE_THUMBS_UP_THUMBS_DOWN"

    .line 1212
    .line 1213
    goto :goto_10

    .line 1214
    :cond_34
    const-string v3, "RATING_TYPE_NUMBERS"

    .line 1215
    .line 1216
    goto :goto_10

    .line 1217
    :cond_35
    const-string v3, "RATING_TYPE_STARS"

    .line 1218
    .line 1219
    goto :goto_10

    .line 1220
    :cond_36
    const-string v3, "RATING_TYPE_SMILEYS"

    .line 1221
    .line 1222
    goto :goto_10

    .line 1223
    :cond_37
    const-string v3, "RATING_TYPE_UNKNOWN"

    .line 1224
    .line 1225
    :goto_10
    const/4 v6, 0x1

    .line 1226
    new-array v4, v6, [Ljava/lang/Object;

    .line 1227
    .line 1228
    const/16 v21, 0x0

    .line 1229
    .line 1230
    aput-object v3, v4, v21

    .line 1231
    .line 1232
    invoke-static {v2, v4}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 1233
    .line 1234
    .line 1235
    move-result-object v2

    .line 1236
    invoke-static {v0, v2}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 1237
    .line 1238
    .line 1239
    :goto_11
    sget-object v0, Labct;->i:Labct;

    .line 1240
    .line 1241
    invoke-virtual {v13, v0}, Laawz;->cF(Labct;)V

    .line 1242
    .line 1243
    .line 1244
    invoke-virtual {v13}, Laawz;->J()Laaxe;

    .line 1245
    .line 1246
    .line 1247
    move-result-object v0

    .line 1248
    check-cast v0, Labcu;

    .line 1249
    .line 1250
    invoke-virtual {v10, v0, v11, v1}, Lvqq;->e(Labcu;Ladnf;Landroid/content/Context;)V

    .line 1251
    .line 1252
    .line 1253
    monitor-exit v12

    .line 1254
    goto/16 :goto_13

    .line 1255
    .line 1256
    :cond_38
    const/4 v5, 0x4

    .line 1257
    move/from16 v16, v5

    .line 1258
    .line 1259
    goto/16 :goto_c

    .line 1260
    .line 1261
    :cond_39
    invoke-static {}, Lvqq;->c()V

    .line 1262
    .line 1263
    .line 1264
    iget-object v0, v2, Lvqv;->a:Ljava/lang/String;

    .line 1265
    .line 1266
    iget-object v2, v2, Lvqv;->c:Labge;

    .line 1267
    .line 1268
    new-instance v4, Landroid/content/Intent;

    .line 1269
    .line 1270
    invoke-direct {v4}, Landroid/content/Intent;-><init>()V

    .line 1271
    .line 1272
    .line 1273
    const-string v5, "com.google.android.libraries.surveys.internal.wear.view.SurveyWearActivity"

    .line 1274
    .line 1275
    invoke-virtual {v4, v1, v5}, Landroid/content/Intent;->setClassName(Landroid/content/Context;Ljava/lang/String;)Landroid/content/Intent;

    .line 1276
    .line 1277
    .line 1278
    const-string v5, "TriggerId"

    .line 1279
    .line 1280
    invoke-virtual {v4, v5, v0}, Landroid/content/Intent;->putExtra(Ljava/lang/String;Ljava/lang/String;)Landroid/content/Intent;

    .line 1281
    .line 1282
    .line 1283
    const-string v0, "SurveyPayload"

    .line 1284
    .line 1285
    invoke-virtual {v3}, Laavp;->j()[B

    .line 1286
    .line 1287
    .line 1288
    move-result-object v3

    .line 1289
    invoke-virtual {v4, v0, v3}, Landroid/content/Intent;->putExtra(Ljava/lang/String;[B)Landroid/content/Intent;

    .line 1290
    .line 1291
    .line 1292
    const-string v0, "SurveySession"

    .line 1293
    .line 1294
    invoke-virtual {v2}, Laavp;->j()[B

    .line 1295
    .line 1296
    .line 1297
    move-result-object v2

    .line 1298
    invoke-virtual {v4, v0, v2}, Landroid/content/Intent;->putExtra(Ljava/lang/String;[B)Landroid/content/Intent;

    .line 1299
    .line 1300
    .line 1301
    const-string v0, "Answer"

    .line 1302
    .line 1303
    invoke-virtual {v4, v0, v9}, Landroid/content/Intent;->putExtra(Ljava/lang/String;Landroid/os/Parcelable;)Landroid/content/Intent;

    .line 1304
    .line 1305
    .line 1306
    invoke-virtual {v1, v4}, Landroid/app/Activity;->startActivity(Landroid/content/Intent;)V

    .line 1307
    .line 1308
    .line 1309
    invoke-virtual {v13}, Laawz;->J()Laaxe;

    .line 1310
    .line 1311
    .line 1312
    move-result-object v0

    .line 1313
    check-cast v0, Labcu;

    .line 1314
    .line 1315
    invoke-virtual {v10, v0, v11, v1}, Lvqq;->e(Labcu;Ladnf;Landroid/content/Context;)V

    .line 1316
    .line 1317
    .line 1318
    monitor-exit v12

    .line 1319
    goto/16 :goto_13

    .line 1320
    .line 1321
    :cond_3a
    const v0, 0x7f0b073b

    .line 1322
    .line 1323
    .line 1324
    invoke-virtual {v1, v0}, Landroid/app/Activity;->findViewById(I)Landroid/view/View;

    .line 1325
    .line 1326
    .line 1327
    move-result-object v4

    .line 1328
    if-nez v4, :cond_3b

    .line 1329
    .line 1330
    const-string v0, "SurveyController"

    .line 1331
    .line 1332
    const-string v3, "Cancelling show request since parent view was not found."

    .line 1333
    .line 1334
    invoke-static {v0, v3}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 1335
    .line 1336
    .line 1337
    invoke-virtual {v10, v2}, Lvqq;->d(Lvqv;)V

    .line 1338
    .line 1339
    .line 1340
    sget-object v0, Labct;->l:Labct;

    .line 1341
    .line 1342
    invoke-virtual {v13, v0}, Laawz;->cF(Labct;)V

    .line 1343
    .line 1344
    .line 1345
    invoke-virtual {v13}, Laawz;->J()Laaxe;

    .line 1346
    .line 1347
    .line 1348
    move-result-object v0

    .line 1349
    check-cast v0, Labcu;

    .line 1350
    .line 1351
    invoke-virtual {v10, v0, v11, v1}, Lvqq;->e(Labcu;Ladnf;Landroid/content/Context;)V

    .line 1352
    .line 1353
    .line 1354
    monitor-exit v12

    .line 1355
    goto/16 :goto_13

    .line 1356
    .line 1357
    :cond_3b
    invoke-static {}, Lvqq;->c()V

    .line 1358
    .line 1359
    .line 1360
    iget-object v4, v10, Lvqq;->k:Ljava/lang/String;

    .line 1361
    .line 1362
    invoke-virtual {v1}, Laf;->fw()Laz;

    .line 1363
    .line 1364
    .line 1365
    move-result-object v4

    .line 1366
    const-string v8, "com.google.android.libraries.surveys.internal.PromptDialogFragment"

    .line 1367
    .line 1368
    invoke-virtual {v4, v8}, Laz;->e(Ljava/lang/String;)Lac;

    .line 1369
    .line 1370
    .line 1371
    move-result-object v8

    .line 1372
    if-nez v8, :cond_3c

    .line 1373
    .line 1374
    const-string v8, "com.google.android.libraries.surveys.internal.view.PromptDialogFragment"

    .line 1375
    .line 1376
    iget-object v14, v2, Lvqv;->a:Ljava/lang/String;

    .line 1377
    .line 1378
    iget-object v2, v2, Lvqv;->c:Labge;

    .line 1379
    .line 1380
    const-string v15, "com.google.android.libraries.surveys.internal.view.SurveyActivity"

    .line 1381
    .line 1382
    new-instance v6, Landroid/os/Bundle;

    .line 1383
    .line 1384
    invoke-direct {v6}, Landroid/os/Bundle;-><init>()V

    .line 1385
    .line 1386
    .line 1387
    const-string v0, "TriggerId"

    .line 1388
    .line 1389
    invoke-virtual {v6, v0, v14}, Landroid/os/Bundle;->putString(Ljava/lang/String;Ljava/lang/String;)V

    .line 1390
    .line 1391
    .line 1392
    invoke-virtual {v3}, Laavp;->j()[B

    .line 1393
    .line 1394
    .line 1395
    move-result-object v0

    .line 1396
    const-string v3, "SurveyPayload"

    .line 1397
    .line 1398
    invoke-virtual {v6, v3, v0}, Landroid/os/Bundle;->putByteArray(Ljava/lang/String;[B)V

    .line 1399
    .line 1400
    .line 1401
    invoke-virtual {v2}, Laavp;->j()[B

    .line 1402
    .line 1403
    .line 1404
    move-result-object v0

    .line 1405
    const-string v2, "SurveySession"

    .line 1406
    .line 1407
    invoke-virtual {v6, v2, v0}, Landroid/os/Bundle;->putByteArray(Ljava/lang/String;[B)V

    .line 1408
    .line 1409
    .line 1410
    const-string v0, "Answer"

    .line 1411
    .line 1412
    invoke-virtual {v6, v0, v9}, Landroid/os/Bundle;->putParcelable(Ljava/lang/String;Landroid/os/Parcelable;)V

    .line 1413
    .line 1414
    .line 1415
    const-string v0, "LogoResId"

    .line 1416
    .line 1417
    const v2, 0x7f0806a6

    .line 1418
    .line 1419
    .line 1420
    invoke-virtual {v6, v0, v2}, Landroid/os/Bundle;->putInt(Ljava/lang/String;I)V

    .line 1421
    .line 1422
    .line 1423
    const-string v0, "SurveyCompletionCode"

    .line 1424
    .line 1425
    invoke-virtual {v6, v0, v5}, Landroid/os/Bundle;->putSerializable(Ljava/lang/String;Ljava/io/Serializable;)V

    .line 1426
    .line 1427
    .line 1428
    const-string v0, "SurveyPromptCode"

    .line 1429
    .line 1430
    invoke-virtual {v6, v0, v7}, Landroid/os/Bundle;->putSerializable(Ljava/lang/String;Ljava/io/Serializable;)V

    .line 1431
    .line 1432
    .line 1433
    const-string v0, "SurveyActivityClassName"

    .line 1434
    .line 1435
    invoke-virtual {v6, v0, v15}, Landroid/os/Bundle;->putString(Ljava/lang/String;Ljava/lang/String;)V

    .line 1436
    .line 1437
    .line 1438
    const-string v0, "keepNextButtonForLastQuestion"

    .line 1439
    .line 1440
    const/4 v15, 0x0

    .line 1441
    invoke-virtual {v6, v0, v15}, Landroid/os/Bundle;->putBoolean(Ljava/lang/String;Z)V

    .line 1442
    .line 1443
    .line 1444
    const-string v0, "isCarDisplayFullyReachable"

    .line 1445
    .line 1446
    const/4 v2, 0x1

    .line 1447
    invoke-virtual {v6, v0, v2}, Landroid/os/Bundle;->putBoolean(Ljava/lang/String;Z)V

    .line 1448
    .line 1449
    .line 1450
    const-string v0, "isCarDisplayRightOfUser"

    .line 1451
    .line 1452
    invoke-virtual {v6, v0, v2}, Landroid/os/Bundle;->putBoolean(Ljava/lang/String;Z)V

    .line 1453
    .line 1454
    .line 1455
    invoke-static {v1, v8, v6}, Lac;->C(Landroid/content/Context;Ljava/lang/String;Landroid/os/Bundle;)Lac;

    .line 1456
    .line 1457
    .line 1458
    move-result-object v0

    .line 1459
    new-instance v2, Lc;

    .line 1460
    .line 1461
    invoke-direct {v2, v4}, Lc;-><init>(Laz;)V

    .line 1462
    .line 1463
    .line 1464
    const-string v3, "com.google.android.libraries.surveys.internal.PromptDialogFragment"

    .line 1465
    .line 1466
    const v4, 0x7f0b073b

    .line 1467
    .line 1468
    .line 1469
    invoke-virtual {v2, v4, v0, v3}, Lbj;->m(ILac;Ljava/lang/String;)V

    .line 1470
    .line 1471
    .line 1472
    const/4 v6, 0x1

    .line 1473
    invoke-virtual {v2, v6, v6}, Lc;->h(ZZ)V

    .line 1474
    .line 1475
    .line 1476
    goto :goto_12

    .line 1477
    :cond_3c
    const-string v0, "SurveyNavigator"

    .line 1478
    .line 1479
    const-string v2, "PromptDialog was already open, bailing out."

    .line 1480
    .line 1481
    invoke-static {v0, v2}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 1482
    .line 1483
    .line 1484
    :goto_12
    invoke-virtual {v13}, Laawz;->J()Laaxe;

    .line 1485
    .line 1486
    .line 1487
    move-result-object v0

    .line 1488
    check-cast v0, Labcu;

    .line 1489
    .line 1490
    invoke-virtual {v10, v0, v11, v1}, Lvqq;->e(Labcu;Ladnf;Landroid/content/Context;)V

    .line 1491
    .line 1492
    .line 1493
    monitor-exit v12

    .line 1494
    goto :goto_13

    .line 1495
    :cond_3d
    sget-object v0, Lvri;->c:Lswj;

    .line 1496
    .line 1497
    sget-object v0, Lvri;->b:Landroid/content/Context;

    .line 1498
    .line 1499
    sget-object v3, Labyh;->a:Labyh;

    .line 1500
    .line 1501
    iget-object v3, v3, Labyh;->b:Labyi;

    .line 1502
    .line 1503
    sget-object v3, Labyi;->a:Lveg;

    .line 1504
    .line 1505
    invoke-virtual {v3, v0}, Lveg;->k(Landroid/content/Context;)Z

    .line 1506
    .line 1507
    .line 1508
    move-result v0

    .line 1509
    invoke-static {v0}, Lvri;->c(Z)Z

    .line 1510
    .line 1511
    .line 1512
    const-string v0, "SurveyController"

    .line 1513
    .line 1514
    const-string v3, "Cancelling show request since SurveyData was older than oldest valid trigger request."

    .line 1515
    .line 1516
    invoke-static {v0, v3}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 1517
    .line 1518
    .line 1519
    invoke-virtual {v10, v2}, Lvqq;->d(Lvqv;)V

    .line 1520
    .line 1521
    .line 1522
    sget-object v0, Labct;->k:Labct;

    .line 1523
    .line 1524
    invoke-virtual {v13, v0}, Laawz;->cF(Labct;)V

    .line 1525
    .line 1526
    .line 1527
    invoke-virtual {v13}, Laawz;->J()Laaxe;

    .line 1528
    .line 1529
    .line 1530
    move-result-object v0

    .line 1531
    check-cast v0, Labcu;

    .line 1532
    .line 1533
    invoke-virtual {v10, v0, v11, v1}, Lvqq;->e(Labcu;Ladnf;Landroid/content/Context;)V

    .line 1534
    .line 1535
    .line 1536
    monitor-exit v12
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 1537
    :goto_13
    sget-object v0, Lrnx;->a:Lxhg;

    .line 1538
    .line 1539
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 1540
    .line 1541
    .line 1542
    move-result-object v0

    .line 1543
    check-cast v0, Lxhd;

    .line 1544
    .line 1545
    const-string v1, "com/google/android/libraries/inputmethod/survey/SurveyManager"

    .line 1546
    .line 1547
    const-string v2, "presentSurvey"

    .line 1548
    .line 1549
    const/16 v3, 0x83

    .line 1550
    .line 1551
    const-string v4, "SurveyManager.java"

    .line 1552
    .line 1553
    invoke-interface {v0, v1, v2, v3, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1554
    .line 1555
    .line 1556
    move-result-object v0

    .line 1557
    check-cast v0, Lxhd;

    .line 1558
    .line 1559
    const-string v1, "present survey"

    .line 1560
    .line 1561
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 1562
    .line 1563
    .line 1564
    goto :goto_15

    .line 1565
    :goto_14
    :try_start_3
    monitor-exit v12
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 1566
    throw v0

    .line 1567
    :catchall_0
    move-exception v0

    .line 1568
    goto :goto_14

    .line 1569
    :cond_3e
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 1570
    .line 1571
    const-string v1, "The max prompt width must be a positive value."

    .line 1572
    .line 1573
    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 1574
    .line 1575
    .line 1576
    throw v0

    .line 1577
    :cond_3f
    :goto_15
    return-void
.end method
