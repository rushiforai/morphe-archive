.class public final synthetic Liqt;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field public final synthetic a:Liqx;

.field public final synthetic b:Lhfd;

.field public final synthetic c:Ljava/lang/Runnable;

.field public final synthetic d:Ljava/util/function/Function;


# direct methods
.method public synthetic constructor <init>(Liqx;Lhfd;Ljava/lang/Runnable;Ljava/util/function/Function;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Liqt;->a:Liqx;

    .line 5
    .line 6
    iput-object p2, p0, Liqt;->b:Lhfd;

    .line 7
    .line 8
    iput-object p3, p0, Liqt;->c:Ljava/lang/Runnable;

    .line 9
    .line 10
    iput-object p4, p0, Liqt;->d:Ljava/util/function/Function;

    .line 11
    .line 12
    return-void
.end method


# virtual methods
.method public final run()V
    .locals 28

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget-object v1, v0, Liqt;->b:Lhfd;

    .line 4
    .line 5
    iget-object v2, v1, Lhfd;->a:Lhgl;

    .line 6
    .line 7
    iget-object v3, v2, Lhgl;->a:Lpgo;

    .line 8
    .line 9
    invoke-virtual {v3}, Lpgo;->q()Z

    .line 10
    .line 11
    .line 12
    move-result v4

    .line 13
    iget-object v10, v0, Liqt;->c:Ljava/lang/Runnable;

    .line 14
    .line 15
    iget-object v6, v0, Liqt;->a:Liqx;

    .line 16
    .line 17
    if-nez v4, :cond_d

    .line 18
    .line 19
    iget-object v4, v2, Lhgl;->d:Ljava/lang/String;

    .line 20
    .line 21
    sget v7, Liqx;->c:I

    .line 22
    .line 23
    invoke-static {v7}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 24
    .line 25
    .line 26
    move-result-object v7

    .line 27
    invoke-static {v7}, Lwrk;->i(Ljava/lang/Object;)Lwrk;

    .line 28
    .line 29
    .line 30
    move-result-object v7

    .line 31
    invoke-virtual {v6, v4, v7}, Liqx;->t(Ljava/lang/String;Lwrk;)V

    .line 32
    .line 33
    .line 34
    sget-object v7, Lxtw;->l:Lxtw;

    .line 35
    .line 36
    invoke-static {v7, v3}, Lrco;->s(Lxtw;Lpgo;)Lrcm;

    .line 37
    .line 38
    .line 39
    move-result-object v3

    .line 40
    invoke-virtual {v3}, Lrcm;->a()Lrco;

    .line 41
    .line 42
    .line 43
    move-result-object v8

    .line 44
    iget-object v9, v2, Lhgl;->b:Ljava/lang/String;

    .line 45
    .line 46
    iget-object v3, v2, Lhgl;->c:Ljava/lang/String;

    .line 47
    .line 48
    if-eqz v3, :cond_c

    .line 49
    .line 50
    if-eqz v4, :cond_c

    .line 51
    .line 52
    invoke-virtual {v6}, Liqx;->D()Z

    .line 53
    .line 54
    .line 55
    move-result v7

    .line 56
    if-nez v7, :cond_0

    .line 57
    .line 58
    invoke-interface {v10}, Ljava/lang/Runnable;->run()V

    .line 59
    .line 60
    .line 61
    return-void

    .line 62
    :cond_0
    iput-object v8, v6, Liqx;->r:Lrco;

    .line 63
    .line 64
    new-instance v7, Liqs;

    .line 65
    .line 66
    const/16 v11, 0xa

    .line 67
    .line 68
    invoke-direct {v7, v11}, Liqs;-><init>(I)V

    .line 69
    .line 70
    .line 71
    invoke-static {v7}, Lipw;->c(Ljava/util/function/Function;)V

    .line 72
    .line 73
    .line 74
    iget-object v7, v6, Liqx;->p:Lycb;

    .line 75
    .line 76
    const/4 v11, 0x0

    .line 77
    if-eqz v7, :cond_1

    .line 78
    .line 79
    invoke-interface {v7, v11}, Lycb;->cancel(Z)Z

    .line 80
    .line 81
    .line 82
    :cond_1
    iput-object v2, v6, Liqx;->q:Lhgl;

    .line 83
    .line 84
    iget v7, v2, Lhgl;->e:I

    .line 85
    .line 86
    iget-object v1, v1, Lhfd;->b:Lhfl;

    .line 87
    .line 88
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 89
    .line 90
    .line 91
    move-result-object v12

    .line 92
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 93
    .line 94
    .line 95
    move-result-object v13

    .line 96
    sget-object v14, Liqx;->a:Lxhg;

    .line 97
    .line 98
    invoke-virtual {v14}, Lxgw;->b()Lxhu;

    .line 99
    .line 100
    .line 101
    move-result-object v14

    .line 102
    check-cast v14, Lxhd;

    .line 103
    .line 104
    const-string v15, "com/google/android/apps/inputmethod/libs/nga/impl/input/GenAiVoiceEditManagerImpl"

    .line 105
    .line 106
    const-string v5, "generateResponseForSmartEdit"

    .line 107
    .line 108
    move/from16 v16, v11

    .line 109
    .line 110
    const/16 v11, 0x507

    .line 111
    .line 112
    move-object/from16 v17, v4

    .line 113
    .line 114
    const-string v4, "GenAiVoiceEditManagerImpl.java"

    .line 115
    .line 116
    invoke-interface {v14, v15, v5, v11, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 117
    .line 118
    .line 119
    move-result-object v4

    .line 120
    check-cast v4, Lxhd;

    .line 121
    .line 122
    const-string v5, "SmartEdit originalCommand length: %d [SDG]"

    .line 123
    .line 124
    invoke-virtual/range {v17 .. v17}, Ljava/lang/String;->length()I

    .line 125
    .line 126
    .line 127
    move-result v11

    .line 128
    invoke-interface {v4, v5, v11}, Lxhd;->u(Ljava/lang/String;I)V

    .line 129
    .line 130
    .line 131
    iget-object v4, v1, Lhfl;->j:Lwrk;

    .line 132
    .line 133
    invoke-virtual {v4}, Lwrk;->f()Z

    .line 134
    .line 135
    .line 136
    move-result v5

    .line 137
    const/4 v11, 0x3

    .line 138
    const/4 v14, 0x2

    .line 139
    const/4 v15, 0x4

    .line 140
    const/16 v17, 0x1

    .line 141
    .line 142
    if-eqz v5, :cond_2

    .line 143
    .line 144
    iget-object v0, v6, Liqx;->i:Lqhw;

    .line 145
    .line 146
    sget-object v1, Lisg;->f:Lisg;

    .line 147
    .line 148
    invoke-static/range {v17 .. v17}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 149
    .line 150
    .line 151
    move-result-object v2

    .line 152
    new-array v3, v15, [Ljava/lang/Object;

    .line 153
    .line 154
    aput-object v2, v3, v14

    .line 155
    .line 156
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 157
    .line 158
    .line 159
    move-result-object v2

    .line 160
    invoke-static {v13, v2}, Lj$/time/Duration;->between(Lj$/time/temporal/Temporal;Lj$/time/temporal/Temporal;)Lj$/time/Duration;

    .line 161
    .line 162
    .line 163
    move-result-object v2

    .line 164
    sget-object v5, Lovw;->a:Lovw;

    .line 165
    .line 166
    aput-object v5, v3, v16

    .line 167
    .line 168
    sget-object v5, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 169
    .line 170
    aput-object v5, v3, v17

    .line 171
    .line 172
    aput-object v2, v3, v11

    .line 173
    .line 174
    invoke-interface {v0, v1, v3}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 175
    .line 176
    .line 177
    invoke-static {}, Lovv;->a()Lovt;

    .line 178
    .line 179
    .line 180
    move-result-object v0

    .line 181
    invoke-virtual {v4}, Lwrk;->b()Ljava/lang/Object;

    .line 182
    .line 183
    .line 184
    move-result-object v1

    .line 185
    check-cast v1, Ljava/lang/String;

    .line 186
    .line 187
    invoke-virtual {v0, v1}, Lovt;->i(Ljava/lang/String;)V

    .line 188
    .line 189
    .line 190
    move/from16 v1, v16

    .line 191
    .line 192
    invoke-virtual {v0, v1}, Lovt;->d(I)V

    .line 193
    .line 194
    .line 195
    const-string v1, "modeless_smartedit_session_id"

    .line 196
    .line 197
    invoke-virtual {v0, v1}, Lovt;->h(Ljava/lang/String;)V

    .line 198
    .line 199
    .line 200
    const-wide/high16 v1, 0x3ff0000000000000L    # 1.0

    .line 201
    .line 202
    invoke-virtual {v0, v1, v2}, Lovt;->g(D)V

    .line 203
    .line 204
    .line 205
    invoke-virtual {v0}, Lovt;->a()Lovv;

    .line 206
    .line 207
    .line 208
    move-result-object v0

    .line 209
    invoke-static {v0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 210
    .line 211
    .line 212
    move-result-object v0

    .line 213
    move-object/from16 v23, v8

    .line 214
    .line 215
    move-object/from16 v24, v10

    .line 216
    .line 217
    move-object/from16 v25, v12

    .line 218
    .line 219
    goto/16 :goto_6

    .line 220
    .line 221
    :cond_2
    iget-object v4, v6, Liqx;->i:Lqhw;

    .line 222
    .line 223
    iget-boolean v1, v1, Lhfl;->c:Z

    .line 224
    .line 225
    sget-object v5, Lisg;->e:Lisg;

    .line 226
    .line 227
    invoke-static {v1}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 228
    .line 229
    .line 230
    move-result-object v1

    .line 231
    move/from16 v18, v11

    .line 232
    .line 233
    const/4 v11, 0x7

    .line 234
    new-array v11, v11, [Ljava/lang/Object;

    .line 235
    .line 236
    const/16 v16, 0x0

    .line 237
    .line 238
    aput-object v1, v11, v16

    .line 239
    .line 240
    invoke-static {}, Lhes;->c()Ljava/lang/String;

    .line 241
    .line 242
    .line 243
    move-result-object v1

    .line 244
    aput-object v1, v11, v17

    .line 245
    .line 246
    invoke-virtual {v9}, Ljava/lang/String;->length()I

    .line 247
    .line 248
    .line 249
    move-result v1

    .line 250
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 251
    .line 252
    .line 253
    move-result-object v1

    .line 254
    aput-object v1, v11, v14

    .line 255
    .line 256
    invoke-virtual {v3}, Ljava/lang/String;->length()I

    .line 257
    .line 258
    .line 259
    move-result v1

    .line 260
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 261
    .line 262
    .line 263
    move-result-object v1

    .line 264
    aput-object v1, v11, v18

    .line 265
    .line 266
    invoke-static {v7}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 267
    .line 268
    .line 269
    move-result-object v1

    .line 270
    const/4 v7, 0x5

    .line 271
    aput-object v1, v11, v7

    .line 272
    .line 273
    iget v1, v2, Lhgl;->f:I

    .line 274
    .line 275
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 276
    .line 277
    .line 278
    move-result-object v1

    .line 279
    sget-object v2, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 280
    .line 281
    aput-object v2, v11, v15

    .line 282
    .line 283
    const/4 v2, 0x6

    .line 284
    aput-object v1, v11, v2

    .line 285
    .line 286
    invoke-interface {v4, v5, v11}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 287
    .line 288
    .line 289
    iget-object v1, v6, Liqx;->g:Lijb;

    .line 290
    .line 291
    iget-object v2, v6, Liqx;->k:Ljava/lang/String;

    .line 292
    .line 293
    sget-object v4, Labbf;->b:Labbf;

    .line 294
    .line 295
    check-cast v1, Lijd;

    .line 296
    .line 297
    iget-object v5, v1, Lijd;->a:Lijc;

    .line 298
    .line 299
    if-nez v5, :cond_3

    .line 300
    .line 301
    iget-object v5, v1, Lijd;->b:Landroid/content/Context;

    .line 302
    .line 303
    invoke-static {v5}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->getInstance(Landroid/content/Context;)Lcom/google/android/libraries/inputmethod/module/ModuleManager;

    .line 304
    .line 305
    .line 306
    move-result-object v5

    .line 307
    const-class v7, Lijc;

    .line 308
    .line 309
    invoke-virtual {v5, v7}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->a(Ljava/lang/Class;)Lqkk;

    .line 310
    .line 311
    .line 312
    move-result-object v5

    .line 313
    check-cast v5, Lijc;

    .line 314
    .line 315
    iput-object v5, v1, Lijd;->a:Lijc;

    .line 316
    .line 317
    iget-object v5, v1, Lijd;->a:Lijc;

    .line 318
    .line 319
    if-eqz v5, :cond_3

    .line 320
    .line 321
    iget-object v5, v1, Lijd;->c:Lqkx;

    .line 322
    .line 323
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 324
    .line 325
    .line 326
    move-result-object v7

    .line 327
    iget-object v7, v7, Lnqa;->b:Lycf;

    .line 328
    .line 329
    invoke-virtual {v5, v7}, Lqkx;->d(Ljava/util/concurrent/Executor;)V

    .line 330
    .line 331
    .line 332
    :cond_3
    iget-object v1, v1, Lijd;->a:Lijc;

    .line 333
    .line 334
    if-nez v1, :cond_4

    .line 335
    .line 336
    new-instance v1, Ljava/lang/IllegalStateException;

    .line 337
    .line 338
    const-string v2, "Module is not available."

    .line 339
    .line 340
    invoke-direct {v1, v2}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 341
    .line 342
    .line 343
    invoke-static {v1}, Lorm;->k(Ljava/lang/Throwable;)Lorm;

    .line 344
    .line 345
    .line 346
    move-result-object v1

    .line 347
    move-object/from16 v23, v8

    .line 348
    .line 349
    move-object/from16 v26, v9

    .line 350
    .line 351
    move-object/from16 v24, v10

    .line 352
    .line 353
    move-object/from16 v25, v12

    .line 354
    .line 355
    goto/16 :goto_5

    .line 356
    .line 357
    :cond_4
    invoke-interface {v1}, Lijc;->a()Lijb;

    .line 358
    .line 359
    .line 360
    move-result-object v1

    .line 361
    sget-object v5, Lyxk;->a:Lyxk;

    .line 362
    .line 363
    invoke-virtual {v5}, Laaxe;->n()Laawz;

    .line 364
    .line 365
    .line 366
    move-result-object v5

    .line 367
    invoke-virtual {v5}, Laawz;->O()V

    .line 368
    .line 369
    .line 370
    iget-object v7, v5, Laawz;->b:Laaxe;

    .line 371
    .line 372
    check-cast v7, Lyxk;

    .line 373
    .line 374
    invoke-static {v9}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 375
    .line 376
    .line 377
    iget v11, v7, Lyxk;->b:I

    .line 378
    .line 379
    or-int/lit8 v11, v11, 0x1

    .line 380
    .line 381
    iput v11, v7, Lyxk;->b:I

    .line 382
    .line 383
    iput-object v9, v7, Lyxk;->c:Ljava/lang/String;

    .line 384
    .line 385
    invoke-virtual {v5}, Laawz;->O()V

    .line 386
    .line 387
    .line 388
    iget-object v7, v5, Laawz;->b:Laaxe;

    .line 389
    .line 390
    check-cast v7, Lyxk;

    .line 391
    .line 392
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 393
    .line 394
    .line 395
    iget v11, v7, Lyxk;->b:I

    .line 396
    .line 397
    or-int/2addr v11, v15

    .line 398
    iput v11, v7, Lyxk;->b:I

    .line 399
    .line 400
    iput-object v3, v7, Lyxk;->e:Ljava/lang/String;

    .line 401
    .line 402
    invoke-virtual {v5}, Laawz;->O()V

    .line 403
    .line 404
    .line 405
    iget-object v3, v5, Laawz;->b:Laaxe;

    .line 406
    .line 407
    check-cast v3, Lyxk;

    .line 408
    .line 409
    iget v4, v4, Labbf;->l:I

    .line 410
    .line 411
    iput v4, v3, Lyxk;->f:I

    .line 412
    .line 413
    iget v4, v3, Lyxk;->b:I

    .line 414
    .line 415
    or-int/lit8 v4, v4, 0x20

    .line 416
    .line 417
    iput v4, v3, Lyxk;->b:I

    .line 418
    .line 419
    invoke-virtual {v5}, Laawz;->O()V

    .line 420
    .line 421
    .line 422
    iget-object v3, v5, Laawz;->b:Laaxe;

    .line 423
    .line 424
    check-cast v3, Lyxk;

    .line 425
    .line 426
    iput v15, v3, Lyxk;->d:I

    .line 427
    .line 428
    iget v4, v3, Lyxk;->b:I

    .line 429
    .line 430
    or-int/2addr v4, v14

    .line 431
    iput v4, v3, Lyxk;->b:I

    .line 432
    .line 433
    invoke-virtual {v5}, Laawz;->O()V

    .line 434
    .line 435
    .line 436
    iget-object v3, v5, Laawz;->b:Laaxe;

    .line 437
    .line 438
    check-cast v3, Lyxk;

    .line 439
    .line 440
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 441
    .line 442
    .line 443
    iget v4, v3, Lyxk;->b:I

    .line 444
    .line 445
    or-int/lit8 v4, v4, 0x40

    .line 446
    .line 447
    iput v4, v3, Lyxk;->b:I

    .line 448
    .line 449
    iput-object v2, v3, Lyxk;->g:Ljava/lang/String;

    .line 450
    .line 451
    invoke-virtual {v5}, Laawz;->J()Laaxe;

    .line 452
    .line 453
    .line 454
    move-result-object v2

    .line 455
    check-cast v2, Lyxk;

    .line 456
    .line 457
    sget-object v3, Lije;->a:Lxhg;

    .line 458
    .line 459
    invoke-virtual {v3}, Lxgw;->b()Lxhu;

    .line 460
    .line 461
    .line 462
    move-result-object v3

    .line 463
    check-cast v3, Lxhd;

    .line 464
    .line 465
    const-string v4, "com/google/android/apps/inputmethod/libs/llmgenerator/LlmGrpcClient"

    .line 466
    .line 467
    const-string v5, "sendTextRewriteRequest"

    .line 468
    .line 469
    const/16 v7, 0x48

    .line 470
    .line 471
    const-string v11, "LlmGrpcClient.java"

    .line 472
    .line 473
    invoke-interface {v3, v4, v5, v7, v11}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 474
    .line 475
    .line 476
    move-result-object v3

    .line 477
    check-cast v3, Lxhd;

    .line 478
    .line 479
    const-string v4, "llm request: %s"

    .line 480
    .line 481
    invoke-interface {v3, v4, v2}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 482
    .line 483
    .line 484
    check-cast v1, Lije;

    .line 485
    .line 486
    iget-object v3, v1, Lije;->c:Lqnb;

    .line 487
    .line 488
    iget-object v4, v3, Lqnb;->d:Lwsj;

    .line 489
    .line 490
    iget-object v5, v3, Lqnb;->e:Lwsj;

    .line 491
    .line 492
    invoke-interface {v4}, Lwsj;->get()Ljava/lang/Object;

    .line 493
    .line 494
    .line 495
    move-result-object v4

    .line 496
    invoke-interface {v5}, Lwsj;->get()Ljava/lang/Object;

    .line 497
    .line 498
    .line 499
    move-result-object v5

    .line 500
    sget-object v7, Lqvb;->a:Lomh;

    .line 501
    .line 502
    invoke-interface {v7}, Lomh;->g()Ljava/lang/Object;

    .line 503
    .line 504
    .line 505
    move-result-object v7

    .line 506
    check-cast v7, Ljava/lang/String;

    .line 507
    .line 508
    iget-object v11, v3, Lqnb;->g:Ljava/lang/Object;

    .line 509
    .line 510
    monitor-enter v11

    .line 511
    :try_start_0
    iget-object v14, v3, Lqnb;->h:Laalr;

    .line 512
    .line 513
    if-eqz v14, :cond_5

    .line 514
    .line 515
    iget-object v14, v14, Laalr;->b:Ljava/lang/Object;

    .line 516
    .line 517
    move-object v15, v4

    .line 518
    check-cast v15, Ljava/lang/String;

    .line 519
    .line 520
    invoke-virtual {v15, v14}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 521
    .line 522
    .line 523
    move-result v14

    .line 524
    if-eqz v14, :cond_5

    .line 525
    .line 526
    iget-object v14, v3, Lqnb;->h:Laalr;

    .line 527
    .line 528
    iget-object v14, v14, Laalr;->d:Ljava/lang/Object;

    .line 529
    .line 530
    move-object v15, v5

    .line 531
    check-cast v15, Ljava/lang/String;

    .line 532
    .line 533
    invoke-virtual {v15, v14}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 534
    .line 535
    .line 536
    move-result v14

    .line 537
    if-eqz v14, :cond_5

    .line 538
    .line 539
    iget-object v14, v3, Lqnb;->h:Laalr;

    .line 540
    .line 541
    iget-object v14, v14, Laalr;->e:Ljava/lang/Object;

    .line 542
    .line 543
    invoke-virtual {v7, v14}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 544
    .line 545
    .line 546
    move-result v14

    .line 547
    if-eqz v14, :cond_5

    .line 548
    .line 549
    move-object/from16 v23, v8

    .line 550
    .line 551
    move-object/from16 v26, v9

    .line 552
    .line 553
    move-object/from16 v24, v10

    .line 554
    .line 555
    move-object/from16 v25, v12

    .line 556
    .line 557
    goto/16 :goto_2

    .line 558
    .line 559
    :cond_5
    iget-object v14, v3, Lqnb;->h:Laalr;

    .line 560
    .line 561
    if-eqz v14, :cond_6

    .line 562
    .line 563
    iget-object v14, v14, Laalr;->c:Ljava/lang/Object;

    .line 564
    .line 565
    check-cast v14, Lacbh;

    .line 566
    .line 567
    invoke-virtual {v14}, Lacbh;->f()V

    .line 568
    .line 569
    .line 570
    :cond_6
    iget-object v14, v3, Lqnb;->b:Landroid/content/Context;

    .line 571
    .line 572
    iget-object v15, v3, Lqnb;->c:Lqno;

    .line 573
    .line 574
    move-object/from16 v17, v4

    .line 575
    .line 576
    new-instance v4, Lacca;

    .line 577
    .line 578
    invoke-direct {v4}, Ljava/lang/Object;-><init>()V

    .line 579
    .line 580
    .line 581
    move-object/from16 v22, v7

    .line 582
    .line 583
    sget-object v7, Lqnb;->a:Lacbv;

    .line 584
    .line 585
    invoke-virtual {v4, v7, v5}, Lacca;->f(Lacbv;Ljava/lang/Object;)V

    .line 586
    .line 587
    .line 588
    invoke-virtual/range {v22 .. v22}, Ljava/lang/String;->isEmpty()Z

    .line 589
    .line 590
    .line 591
    move-result v7

    .line 592
    if-nez v7, :cond_9

    .line 593
    .line 594
    invoke-static/range {v22 .. v22}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 595
    .line 596
    .line 597
    move-result-object v7

    .line 598
    move-object/from16 v18, v5

    .line 599
    .line 600
    new-instance v5, Lacca;

    .line 601
    .line 602
    invoke-direct {v5}, Ljava/lang/Object;-><init>()V

    .line 603
    .line 604
    .line 605
    move-object/from16 v23, v8

    .line 606
    .line 607
    const-string v8, "x-goog-ext-"

    .line 608
    .line 609
    move-object/from16 v24, v10

    .line 610
    .line 611
    const-string v10, "-bin"

    .line 612
    .line 613
    move-object/from16 v25, v12

    .line 614
    .line 615
    const v12, 0xc18fe8e

    .line 616
    .line 617
    .line 618
    invoke-static {v12, v8, v10}, La;->cb(ILjava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 619
    .line 620
    .line 621
    move-result-object v8

    .line 622
    sget-object v10, Lacca;->b:Lacbt;

    .line 623
    .line 624
    sget v12, Lacbv;->d:I

    .line 625
    .line 626
    new-instance v12, Lacbs;

    .line 627
    .line 628
    invoke-direct {v12, v8, v10}, Lacbs;-><init>(Ljava/lang/String;Lacbt;)V

    .line 629
    .line 630
    .line 631
    sget-object v8, Lxdu;->a:Lxdu;

    .line 632
    .line 633
    invoke-static {v8, v7}, Lwyx;->D(Ljava/util/Comparator;Ljava/lang/Iterable;)Lwyx;

    .line 634
    .line 635
    .line 636
    move-result-object v7

    .line 637
    sget-object v8, Lyqf;->a:Lyqf;

    .line 638
    .line 639
    invoke-virtual {v8}, Laaxe;->n()Laawz;

    .line 640
    .line 641
    .line 642
    move-result-object v8

    .line 643
    move-object v10, v7

    .line 644
    check-cast v10, Lxed;

    .line 645
    .line 646
    iget v10, v10, Lxed;->d:I

    .line 647
    .line 648
    move-object/from16 v26, v9

    .line 649
    .line 650
    const/4 v9, 0x0

    .line 651
    :goto_0
    if-ge v9, v10, :cond_8

    .line 652
    .line 653
    invoke-interface {v7, v9}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 654
    .line 655
    .line 656
    move-result-object v19

    .line 657
    move-object/from16 v20, v7

    .line 658
    .line 659
    move-object/from16 v7, v19

    .line 660
    .line 661
    check-cast v7, Ljava/lang/String;

    .line 662
    .line 663
    move/from16 v19, v9

    .line 664
    .line 665
    const/16 v9, 0x8

    .line 666
    .line 667
    invoke-static {v7, v9}, Landroid/util/Base64;->decode(Ljava/lang/String;I)[B

    .line 668
    .line 669
    .line 670
    move-result-object v7

    .line 671
    invoke-static {v7}, Laawg;->s([B)Laawg;

    .line 672
    .line 673
    .line 674
    move-result-object v7

    .line 675
    invoke-virtual {v8}, Laawz;->O()V

    .line 676
    .line 677
    .line 678
    iget-object v9, v8, Laawz;->b:Laaxe;

    .line 679
    .line 680
    check-cast v9, Lyqf;

    .line 681
    .line 682
    invoke-static {v7}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 683
    .line 684
    .line 685
    move-object/from16 v21, v8

    .line 686
    .line 687
    iget-object v8, v9, Lyqf;->b:Laaxu;

    .line 688
    .line 689
    invoke-interface {v8}, Laaxu;->c()Z

    .line 690
    .line 691
    .line 692
    move-result v27

    .line 693
    if-nez v27, :cond_7

    .line 694
    .line 695
    invoke-static {v8}, Laaxe;->E(Laaxu;)Laaxu;

    .line 696
    .line 697
    .line 698
    move-result-object v8

    .line 699
    iput-object v8, v9, Lyqf;->b:Laaxu;

    .line 700
    .line 701
    :cond_7
    iget-object v8, v9, Lyqf;->b:Laaxu;

    .line 702
    .line 703
    invoke-interface {v8, v7}, Laaxu;->add(Ljava/lang/Object;)Z

    .line 704
    .line 705
    .line 706
    add-int/lit8 v9, v19, 0x1

    .line 707
    .line 708
    move-object/from16 v7, v20

    .line 709
    .line 710
    move-object/from16 v8, v21

    .line 711
    .line 712
    goto :goto_0

    .line 713
    :cond_8
    move-object/from16 v21, v8

    .line 714
    .line 715
    invoke-virtual/range {v21 .. v21}, Laawz;->J()Laaxe;

    .line 716
    .line 717
    .line 718
    move-result-object v7

    .line 719
    check-cast v7, Lyqf;

    .line 720
    .line 721
    invoke-virtual {v7}, Laavp;->j()[B

    .line 722
    .line 723
    .line 724
    move-result-object v7

    .line 725
    invoke-virtual {v5, v12, v7}, Lacca;->f(Lacbv;Ljava/lang/Object;)V

    .line 726
    .line 727
    .line 728
    invoke-virtual {v4, v5}, Lacca;->e(Lacca;)V

    .line 729
    .line 730
    .line 731
    goto :goto_1

    .line 732
    :cond_9
    move-object/from16 v18, v5

    .line 733
    .line 734
    move-object/from16 v23, v8

    .line 735
    .line 736
    move-object/from16 v26, v9

    .line 737
    .line 738
    move-object/from16 v24, v10

    .line 739
    .line 740
    move-object/from16 v25, v12

    .line 741
    .line 742
    :goto_1
    new-instance v5, Lacsb;

    .line 743
    .line 744
    const/4 v7, 0x0

    .line 745
    invoke-direct {v5, v4, v7}, Lacsb;-><init>(Ljava/lang/Object;I)V

    .line 746
    .line 747
    .line 748
    invoke-static {v5}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 749
    .line 750
    .line 751
    move-result-object v4

    .line 752
    move-object/from16 v5, v17

    .line 753
    .line 754
    check-cast v5, Ljava/lang/String;

    .line 755
    .line 756
    invoke-interface {v15, v14, v5, v4}, Lqno;->d(Landroid/content/Context;Ljava/lang/String;Ljava/util/List;)Lacbh;

    .line 757
    .line 758
    .line 759
    move-result-object v4

    .line 760
    move-object/from16 v5, v17

    .line 761
    .line 762
    new-instance v17, Laalr;

    .line 763
    .line 764
    iget-object v7, v3, Lqnb;->f:Lwqz;

    .line 765
    .line 766
    invoke-interface {v7, v4}, Lwqz;->apply(Ljava/lang/Object;)Ljava/lang/Object;

    .line 767
    .line 768
    .line 769
    move-result-object v7

    .line 770
    check-cast v7, Lacrs;

    .line 771
    .line 772
    move-object/from16 v21, v18

    .line 773
    .line 774
    check-cast v21, Ljava/lang/String;

    .line 775
    .line 776
    move-object/from16 v20, v5

    .line 777
    .line 778
    check-cast v20, Ljava/lang/String;

    .line 779
    .line 780
    move-object/from16 v19, v4

    .line 781
    .line 782
    move-object/from16 v18, v7

    .line 783
    .line 784
    invoke-direct/range {v17 .. v22}, Laalr;-><init>(Lacrs;Lacbh;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V

    .line 785
    .line 786
    .line 787
    move-object/from16 v4, v17

    .line 788
    .line 789
    iput-object v4, v3, Lqnb;->h:Laalr;

    .line 790
    .line 791
    :goto_2
    iget-object v3, v3, Lqnb;->h:Laalr;

    .line 792
    .line 793
    iget-object v3, v3, Laalr;->a:Ljava/lang/Object;

    .line 794
    .line 795
    monitor-exit v11
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 796
    check-cast v3, Lacrs;

    .line 797
    .line 798
    iget-object v4, v3, Lacrs;->a:Labza;

    .line 799
    .line 800
    sget-object v5, Lyxc;->a:Lacce;

    .line 801
    .line 802
    if-nez v5, :cond_b

    .line 803
    .line 804
    const-class v7, Lyxc;

    .line 805
    .line 806
    monitor-enter v7

    .line 807
    :try_start_1
    sget-object v5, Lyxc;->a:Lacce;

    .line 808
    .line 809
    if-nez v5, :cond_a

    .line 810
    .line 811
    invoke-static {}, Lacce;->c()Laccb;

    .line 812
    .line 813
    .line 814
    move-result-object v5

    .line 815
    sget-object v8, Laccd;->a:Laccd;

    .line 816
    .line 817
    iput-object v8, v5, Laccb;->c:Laccd;

    .line 818
    .line 819
    const-string v8, "google.internal.gboard.imagen.v1.ImagenService"

    .line 820
    .line 821
    const-string v9, "TextRewrite"

    .line 822
    .line 823
    invoke-static {v8, v9}, Lacce;->b(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 824
    .line 825
    .line 826
    move-result-object v8

    .line 827
    iput-object v8, v5, Laccb;->d:Ljava/lang/String;

    .line 828
    .line 829
    invoke-virtual {v5}, Laccb;->b()V

    .line 830
    .line 831
    .line 832
    sget-object v8, Lyxk;->a:Lyxk;

    .line 833
    .line 834
    sget-object v9, Lacro;->a:Laawt;

    .line 835
    .line 836
    new-instance v9, Lacrm;

    .line 837
    .line 838
    invoke-direct {v9, v8}, Lacrm;-><init>(Laayi;)V

    .line 839
    .line 840
    .line 841
    iput-object v9, v5, Laccb;->a:Laccc;

    .line 842
    .line 843
    sget-object v8, Lyxl;->a:Lyxl;

    .line 844
    .line 845
    new-instance v9, Lacrm;

    .line 846
    .line 847
    invoke-direct {v9, v8}, Lacrm;-><init>(Laayi;)V

    .line 848
    .line 849
    .line 850
    iput-object v9, v5, Laccb;->b:Laccc;

    .line 851
    .line 852
    invoke-virtual {v5}, Laccb;->a()Lacce;

    .line 853
    .line 854
    .line 855
    move-result-object v5

    .line 856
    sput-object v5, Lyxc;->a:Lacce;

    .line 857
    .line 858
    :cond_a
    monitor-exit v7

    .line 859
    goto :goto_4

    .line 860
    :goto_3
    monitor-exit v7
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 861
    throw v0

    .line 862
    :catchall_0
    move-exception v0

    .line 863
    goto :goto_3

    .line 864
    :cond_b
    :goto_4
    iget-object v3, v3, Lacrs;->b:Labyz;

    .line 865
    .line 866
    invoke-virtual {v4, v5, v3}, Labza;->b(Lacce;Labyz;)Lzwz;

    .line 867
    .line 868
    .line 869
    move-result-object v3

    .line 870
    invoke-static {v3, v2}, Lacrz;->a(Lzwz;Ljava/lang/Object;)Lycb;

    .line 871
    .line 872
    .line 873
    move-result-object v2

    .line 874
    new-instance v3, Lhyt;

    .line 875
    .line 876
    const/16 v4, 0x11

    .line 877
    .line 878
    invoke-direct {v3, v4}, Lhyt;-><init>(I)V

    .line 879
    .line 880
    .line 881
    iget-object v1, v1, Lije;->b:Lyce;

    .line 882
    .line 883
    invoke-static {v2, v3, v1}, Lyab;->f(Lycb;Lwqz;Ljava/util/concurrent/Executor;)Lycb;

    .line 884
    .line 885
    .line 886
    move-result-object v1

    .line 887
    invoke-static {v1}, Lorm;->i(Lycb;)Lorm;

    .line 888
    .line 889
    .line 890
    move-result-object v1

    .line 891
    :goto_5
    iget-object v0, v0, Liqt;->d:Ljava/util/function/Function;

    .line 892
    .line 893
    iget-object v2, v6, Liqx;->m:Lycf;

    .line 894
    .line 895
    sget-object v3, Liqx;->b:Lj$/time/Duration;

    .line 896
    .line 897
    invoke-virtual {v1, v3, v2}, Lorm;->u(Lj$/time/Duration;Ljava/util/concurrent/ScheduledExecutorService;)Lorm;

    .line 898
    .line 899
    .line 900
    move-result-object v1

    .line 901
    new-instance v3, Liqv;

    .line 902
    .line 903
    move-object/from16 v9, v26

    .line 904
    .line 905
    invoke-direct {v3, v6, v13, v9, v0}, Liqv;-><init>(Liqx;Lj$/time/Instant;Ljava/lang/String;Ljava/util/function/Function;)V

    .line 906
    .line 907
    .line 908
    invoke-virtual {v1, v3, v2}, Lorm;->s(Lwqz;Ljava/util/concurrent/Executor;)Lorm;

    .line 909
    .line 910
    .line 911
    move-result-object v0

    .line 912
    :goto_6
    move-object v7, v0

    .line 913
    iput-object v7, v6, Liqx;->p:Lycb;

    .line 914
    .line 915
    new-instance v5, Lhrv;

    .line 916
    .line 917
    const/4 v12, 0x2

    .line 918
    move-object/from16 v8, v23

    .line 919
    .line 920
    move-object/from16 v10, v24

    .line 921
    .line 922
    move-object/from16 v11, v25

    .line 923
    .line 924
    invoke-direct/range {v5 .. v12}, Lhrv;-><init>(Liqx;Lycb;Lrco;Ljava/lang/String;Ljava/lang/Runnable;Lj$/time/Instant;I)V

    .line 925
    .line 926
    .line 927
    sget-object v0, Lnqi;->b:Lnqi;

    .line 928
    .line 929
    invoke-static {v7, v5, v0}, Lxku;->au(Lycb;Lybn;Ljava/util/concurrent/Executor;)V

    .line 930
    .line 931
    .line 932
    goto :goto_8

    .line 933
    :goto_7
    :try_start_2
    monitor-exit v11
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 934
    throw v0

    .line 935
    :catchall_1
    move-exception v0

    .line 936
    goto :goto_7

    .line 937
    :cond_c
    move-object/from16 v24, v10

    .line 938
    .line 939
    invoke-interface/range {v24 .. v24}, Ljava/lang/Runnable;->run()V

    .line 940
    .line 941
    .line 942
    goto :goto_8

    .line 943
    :cond_d
    move-object/from16 v24, v10

    .line 944
    .line 945
    iget-object v0, v6, Liqx;->h:Landroid/content/Context;

    .line 946
    .line 947
    const-string v1, "jarvis_error_toast"

    .line 948
    .line 949
    const/4 v2, -0x1

    .line 950
    const/4 v3, 0x0

    .line 951
    const v4, 0x7f140835

    .line 952
    .line 953
    .line 954
    invoke-static {v0, v1, v4, v2, v3}, Lhqd;->b(Landroid/content/Context;Ljava/lang/String;IILandroid/view/View$OnClickListener;)V

    .line 955
    .line 956
    .line 957
    new-instance v0, Liqs;

    .line 958
    .line 959
    const/16 v9, 0x8

    .line 960
    .line 961
    invoke-direct {v0, v9}, Liqs;-><init>(I)V

    .line 962
    .line 963
    .line 964
    invoke-static {v0}, Lipw;->c(Ljava/util/function/Function;)V

    .line 965
    .line 966
    .line 967
    invoke-interface/range {v24 .. v24}, Ljava/lang/Runnable;->run()V

    .line 968
    .line 969
    .line 970
    :goto_8
    return-void
.end method
