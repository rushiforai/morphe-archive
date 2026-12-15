.class public final synthetic Lhzz;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Landroid/view/View$OnClickListener;


# instance fields
.field public final synthetic a:Liaq;

.field public final synthetic b:Z


# direct methods
.method public synthetic constructor <init>(Liaq;Z)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lhzz;->a:Liaq;

    .line 5
    .line 6
    iput-boolean p2, p0, Lhzz;->b:Z

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final onClick(Landroid/view/View;)V
    .locals 19

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    invoke-static/range {p1 .. p1}, Lfhf;->bD(Landroid/view/View;)V

    .line 4
    .line 5
    .line 6
    iget-object v1, v0, Lhzz;->a:Liaq;

    .line 7
    .line 8
    iget-boolean v0, v0, Lhzz;->b:Z

    .line 9
    .line 10
    const/4 v2, 0x6

    .line 11
    const/16 v3, 0xa

    .line 12
    .line 13
    const/4 v4, 0x1

    .line 14
    const/4 v5, 0x0

    .line 15
    if-eqz v0, :cond_7

    .line 16
    .line 17
    iget-object v0, v1, Liaq;->ac:Lhzh;

    .line 18
    .line 19
    iget-object v1, v0, Lhzh;->f:Ljava/util/concurrent/atomic/AtomicReference;

    .line 20
    .line 21
    invoke-virtual {v1}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 22
    .line 23
    .line 24
    move-result-object v1

    .line 25
    check-cast v1, Ljava/lang/String;

    .line 26
    .line 27
    if-nez v1, :cond_0

    .line 28
    .line 29
    sget-object v0, Lhzh;->a:Lxhg;

    .line 30
    .line 31
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 32
    .line 33
    .line 34
    move-result-object v0

    .line 35
    check-cast v0, Lxhd;

    .line 36
    .line 37
    const/16 v1, 0x2b8

    .line 38
    .line 39
    const-string v2, "JarvisPromptHandlerImpl.java"

    .line 40
    .line 41
    const-string v3, "com/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptHandlerImpl"

    .line 42
    .line 43
    const-string v4, "sendSessionReport"

    .line 44
    .line 45
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 46
    .line 47
    .line 48
    move-result-object v0

    .line 49
    check-cast v0, Lxhd;

    .line 50
    .line 51
    const-string v1, "Cannot send session report: Session ID is null"

    .line 52
    .line 53
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 54
    .line 55
    .line 56
    return-void

    .line 57
    :cond_0
    iget-object v6, v0, Lhzh;->c:Loug;

    .line 58
    .line 59
    check-cast v6, Lcom/google/android/libraries/inputmethod/genai/conversational/ConversationalRewritePrompterImpl;

    .line 60
    .line 61
    iget-object v6, v6, Lcom/google/android/libraries/inputmethod/genai/conversational/ConversationalRewritePrompterImpl;->k:Ljava/util/Map;

    .line 62
    .line 63
    invoke-interface {v6, v1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 64
    .line 65
    .line 66
    move-result-object v6

    .line 67
    check-cast v6, Lzzx;

    .line 68
    .line 69
    if-eqz v6, :cond_6

    .line 70
    .line 71
    new-instance v7, Ljava/lang/StringBuilder;

    .line 72
    .line 73
    const-string v8, "Session ID: "

    .line 74
    .line 75
    invoke-direct {v7, v8}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 76
    .line 77
    .line 78
    invoke-virtual {v7, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 79
    .line 80
    .line 81
    invoke-virtual {v7, v3}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 82
    .line 83
    .line 84
    new-instance v1, Ljava/util/ArrayList;

    .line 85
    .line 86
    invoke-direct {v1}, Ljava/util/ArrayList;-><init>()V

    .line 87
    .line 88
    .line 89
    iget-object v8, v6, Lzzx;->a:Ljava/lang/Object;

    .line 90
    .line 91
    invoke-interface {v8}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 92
    .line 93
    .line 94
    move-result-object v8

    .line 95
    :goto_0
    invoke-interface {v8}, Ljava/util/Iterator;->hasNext()Z

    .line 96
    .line 97
    .line 98
    move-result v9

    .line 99
    if-eqz v9, :cond_3

    .line 100
    .line 101
    invoke-interface {v8}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 102
    .line 103
    .line 104
    move-result-object v9

    .line 105
    check-cast v9, Louw;

    .line 106
    .line 107
    new-instance v10, Ljava/lang/StringBuilder;

    .line 108
    .line 109
    const-string v11, "User: "

    .line 110
    .line 111
    invoke-direct {v10, v11}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 112
    .line 113
    .line 114
    iget-object v11, v9, Louw;->b:Ljava/lang/String;

    .line 115
    .line 116
    invoke-virtual {v10, v11}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 117
    .line 118
    .line 119
    iget-object v11, v9, Louw;->c:Lj$/util/Optional;

    .line 120
    .line 121
    invoke-virtual {v11}, Lj$/util/Optional;->isPresent()Z

    .line 122
    .line 123
    .line 124
    move-result v12

    .line 125
    if-eqz v12, :cond_1

    .line 126
    .line 127
    invoke-virtual {v11}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 128
    .line 129
    .line 130
    move-result-object v12

    .line 131
    check-cast v12, Ljava/lang/String;

    .line 132
    .line 133
    invoke-virtual {v12}, Ljava/lang/String;->isEmpty()Z

    .line 134
    .line 135
    .line 136
    move-result v12

    .line 137
    if-nez v12, :cond_1

    .line 138
    .line 139
    const-string v12, "\nCurrent draft: "

    .line 140
    .line 141
    invoke-virtual {v10, v12}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 142
    .line 143
    .line 144
    invoke-virtual {v11}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 145
    .line 146
    .line 147
    move-result-object v11

    .line 148
    check-cast v11, Ljava/lang/String;

    .line 149
    .line 150
    invoke-virtual {v10, v11}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 151
    .line 152
    .line 153
    :cond_1
    iget-object v11, v9, Louw;->d:Lj$/util/Optional;

    .line 154
    .line 155
    invoke-virtual {v11}, Lj$/util/Optional;->isPresent()Z

    .line 156
    .line 157
    .line 158
    move-result v12

    .line 159
    if-eqz v12, :cond_2

    .line 160
    .line 161
    const-string v12, "\nSelected "

    .line 162
    .line 163
    invoke-virtual {v10, v12}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 164
    .line 165
    .line 166
    invoke-virtual {v11}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 167
    .line 168
    .line 169
    move-result-object v11

    .line 170
    invoke-virtual {v10, v11}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 171
    .line 172
    .line 173
    :cond_2
    iget-object v9, v9, Louw;->a:Lj$/time/Instant;

    .line 174
    .line 175
    invoke-virtual {v10}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 176
    .line 177
    .line 178
    move-result-object v10

    .line 179
    new-instance v11, Lwrl;

    .line 180
    .line 181
    invoke-direct {v11, v9, v10}, Lwrl;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 182
    .line 183
    .line 184
    invoke-interface {v1, v11}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 185
    .line 186
    .line 187
    goto :goto_0

    .line 188
    :cond_3
    iget-object v6, v6, Lzzx;->b:Ljava/lang/Object;

    .line 189
    .line 190
    invoke-interface {v6}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 191
    .line 192
    .line 193
    move-result-object v6

    .line 194
    :goto_1
    invoke-interface {v6}, Ljava/util/Iterator;->hasNext()Z

    .line 195
    .line 196
    .line 197
    move-result v8

    .line 198
    if-eqz v8, :cond_4

    .line 199
    .line 200
    invoke-interface {v6}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 201
    .line 202
    .line 203
    move-result-object v8

    .line 204
    check-cast v8, Louv;

    .line 205
    .line 206
    iget-object v9, v8, Louv;->a:Lj$/time/Instant;

    .line 207
    .line 208
    iget-object v8, v8, Louv;->b:Ljava/lang/String;

    .line 209
    .line 210
    invoke-static {v8}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 211
    .line 212
    .line 213
    move-result-object v8

    .line 214
    new-instance v10, Lwrl;

    .line 215
    .line 216
    const-string v11, "AI: "

    .line 217
    .line 218
    invoke-virtual {v11, v8}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 219
    .line 220
    .line 221
    move-result-object v8

    .line 222
    invoke-direct {v10, v9, v8}, Lwrl;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 223
    .line 224
    .line 225
    invoke-interface {v1, v10}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 226
    .line 227
    .line 228
    goto :goto_1

    .line 229
    :cond_4
    new-instance v6, Lnve;

    .line 230
    .line 231
    const/16 v8, 0x14

    .line 232
    .line 233
    invoke-direct {v6, v8}, Lnve;-><init>(I)V

    .line 234
    .line 235
    .line 236
    invoke-static {v6}, Lj$/util/Comparator$-CC;->comparing(Ljava/util/function/Function;)Ljava/util/Comparator;

    .line 237
    .line 238
    .line 239
    move-result-object v6

    .line 240
    invoke-static {v1, v6}, Lj$/util/List$-EL;->sort(Ljava/util/List;Ljava/util/Comparator;)V

    .line 241
    .line 242
    .line 243
    sget-object v6, Ljava/util/Locale;->ENGLISH:Ljava/util/Locale;

    .line 244
    .line 245
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 246
    .line 247
    .line 248
    move-result v8

    .line 249
    invoke-static {v8}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 250
    .line 251
    .line 252
    move-result-object v8

    .line 253
    new-array v4, v4, [Ljava/lang/Object;

    .line 254
    .line 255
    aput-object v8, v4, v5

    .line 256
    .line 257
    const-string v8, "Turns (sorted by timestamp): total=%d\n"

    .line 258
    .line 259
    invoke-static {v6, v8, v4}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 260
    .line 261
    .line 262
    move-result-object v4

    .line 263
    invoke-virtual {v7, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 264
    .line 265
    .line 266
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 267
    .line 268
    .line 269
    move-result v4

    .line 270
    move v6, v5

    .line 271
    :goto_2
    if-ge v6, v4, :cond_5

    .line 272
    .line 273
    invoke-interface {v1, v6}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 274
    .line 275
    .line 276
    move-result-object v8

    .line 277
    check-cast v8, Lwrl;

    .line 278
    .line 279
    const/16 v9, 0x5b

    .line 280
    .line 281
    invoke-virtual {v7, v9}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 282
    .line 283
    .line 284
    iget-object v9, v8, Lwrl;->a:Ljava/lang/Object;

    .line 285
    .line 286
    check-cast v9, Lj$/time/Instant;

    .line 287
    .line 288
    invoke-virtual {v9}, Lj$/time/Instant;->toEpochMilli()J

    .line 289
    .line 290
    .line 291
    move-result-wide v9

    .line 292
    invoke-virtual {v7, v9, v10}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    .line 293
    .line 294
    .line 295
    const-string v9, "] "

    .line 296
    .line 297
    invoke-virtual {v7, v9}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 298
    .line 299
    .line 300
    iget-object v8, v8, Lwrl;->b:Ljava/lang/Object;

    .line 301
    .line 302
    check-cast v8, Ljava/lang/String;

    .line 303
    .line 304
    invoke-virtual {v7, v8}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 305
    .line 306
    .line 307
    invoke-virtual {v7, v3}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 308
    .line 309
    .line 310
    add-int/lit8 v6, v6, 0x1

    .line 311
    .line 312
    goto :goto_2

    .line 313
    :cond_5
    invoke-virtual {v7}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 314
    .line 315
    .line 316
    move-result-object v1

    .line 317
    iget-object v0, v0, Lhzh;->s:Lnyp;

    .line 318
    .line 319
    if-eqz v0, :cond_9

    .line 320
    .line 321
    iget-object v3, v0, Lnyp;->a:Ljava/lang/Object;

    .line 322
    .line 323
    check-cast v3, Landroid/content/Context;

    .line 324
    .line 325
    invoke-virtual {v3}, Landroid/content/Context;->getPackageName()Ljava/lang/String;

    .line 326
    .line 327
    .line 328
    move-result-object v4

    .line 329
    invoke-static {v4}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 330
    .line 331
    .line 332
    move-result-object v4

    .line 333
    const-string v6, ".CONVERSATIONAL_WRITING_TOOLS"

    .line 334
    .line 335
    invoke-virtual {v4, v6}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 336
    .line 337
    .line 338
    move-result-object v4

    .line 339
    invoke-static {v3, v5, v4}, Lkwf;->x(Landroid/content/Context;ZLjava/lang/String;)Llsl;

    .line 340
    .line 341
    .line 342
    move-result-object v4

    .line 343
    const-string v5, "jarvis_prompt_feedback_trigger_id"

    .line 344
    .line 345
    iput-object v5, v4, Llsl;->d:Ljava/lang/String;

    .line 346
    .line 347
    new-instance v5, Liar;

    .line 348
    .line 349
    invoke-direct {v5, v0, v1}, Liar;-><init>(Lnyp;Ljava/lang/String;)V

    .line 350
    .line 351
    .line 352
    invoke-virtual {v4, v5}, Llsl;->b(Lppj;)V

    .line 353
    .line 354
    .line 355
    new-instance v1, Lhyj;

    .line 356
    .line 357
    const/4 v5, 0x0

    .line 358
    invoke-direct {v1, v0, v4, v2, v5}, Lhyj;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 359
    .line 360
    .line 361
    iget-object v0, v0, Lnyp;->b:Ljava/lang/Object;

    .line 362
    .line 363
    check-cast v0, Lpqu;

    .line 364
    .line 365
    invoke-virtual {v0, v3, v1}, Lpqu;->x(Landroid/content/Context;Ljava/lang/Runnable;)V

    .line 366
    .line 367
    .line 368
    return-void

    .line 369
    :cond_6
    const-string v0, "Session not found: "

    .line 370
    .line 371
    invoke-virtual {v0, v1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 372
    .line 373
    .line 374
    move-result-object v0

    .line 375
    new-instance v1, Ljava/lang/IllegalArgumentException;

    .line 376
    .line 377
    invoke-direct {v1, v0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 378
    .line 379
    .line 380
    throw v1

    .line 381
    :cond_7
    iget-object v8, v1, Liaq;->r:Lpgo;

    .line 382
    .line 383
    invoke-virtual {v1}, Liaq;->a()Liay;

    .line 384
    .line 385
    .line 386
    move-result-object v0

    .line 387
    if-eqz v0, :cond_9

    .line 388
    .line 389
    iget-object v9, v0, Liay;->a:Ljava/lang/String;

    .line 390
    .line 391
    if-eqz v9, :cond_9

    .line 392
    .line 393
    invoke-virtual {v1}, Liaq;->f()Ljava/lang/String;

    .line 394
    .line 395
    .line 396
    move-result-object v7

    .line 397
    invoke-virtual {v1, v4}, Liaq;->r(Z)V

    .line 398
    .line 399
    .line 400
    iget-object v6, v1, Liaq;->f:Lqhw;

    .line 401
    .line 402
    sget-object v10, Louz;->g:Louz;

    .line 403
    .line 404
    invoke-virtual {v1}, Liaq;->d()Lj$/time/Duration;

    .line 405
    .line 406
    .line 407
    move-result-object v11

    .line 408
    iget-object v13, v1, Liaq;->ac:Lhzh;

    .line 409
    .line 410
    iget v12, v13, Lhzh;->n:I

    .line 411
    .line 412
    invoke-static {v12}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 413
    .line 414
    .line 415
    move-result-object v12

    .line 416
    iget-object v14, v0, Liay;->j:Louk;

    .line 417
    .line 418
    iget-object v15, v1, Liaq;->F:Louk;

    .line 419
    .line 420
    if-nez v15, :cond_8

    .line 421
    .line 422
    sget-object v15, Louk;->a:Louk;

    .line 423
    .line 424
    :cond_8
    move/from16 p0, v2

    .line 425
    .line 426
    iget-object v2, v1, Liaq;->J:Lyxd;

    .line 427
    .line 428
    invoke-virtual {v13}, Lhzh;->a()Louu;

    .line 429
    .line 430
    .line 431
    move-result-object v16

    .line 432
    move/from16 p1, v3

    .line 433
    .line 434
    const/16 v3, 0xf

    .line 435
    .line 436
    new-array v3, v3, [Ljava/lang/Object;

    .line 437
    .line 438
    aput-object v16, v3, p0

    .line 439
    .line 440
    invoke-virtual {v1}, Liaq;->b()Lrmc;

    .line 441
    .line 442
    .line 443
    move-result-object v16

    .line 444
    const/16 v17, 0x7

    .line 445
    .line 446
    aput-object v16, v3, v17

    .line 447
    .line 448
    invoke-virtual {v1}, Liaq;->L()Z

    .line 449
    .line 450
    .line 451
    move-result v16

    .line 452
    invoke-static/range {v16 .. v16}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 453
    .line 454
    .line 455
    move-result-object v16

    .line 456
    const/16 v17, 0x8

    .line 457
    .line 458
    aput-object v16, v3, v17

    .line 459
    .line 460
    invoke-virtual {v1}, Liaq;->K()Z

    .line 461
    .line 462
    .line 463
    move-result v16

    .line 464
    invoke-static/range {v16 .. v16}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 465
    .line 466
    .line 467
    move-result-object v16

    .line 468
    const/16 v17, 0x9

    .line 469
    .line 470
    aput-object v16, v3, v17

    .line 471
    .line 472
    invoke-virtual {v1}, Liaq;->e()Ljava/lang/String;

    .line 473
    .line 474
    .line 475
    move-result-object v16

    .line 476
    aput-object v16, v3, p1

    .line 477
    .line 478
    move/from16 p0, v4

    .line 479
    .line 480
    iget-object v4, v0, Liay;->i:Lxru;

    .line 481
    .line 482
    move-object/from16 v16, v2

    .line 483
    .line 484
    iget-object v2, v13, Lhzh;->o:Lxrt;

    .line 485
    .line 486
    move-object/from16 v17, v2

    .line 487
    .line 488
    iget-boolean v2, v0, Liay;->h:Z

    .line 489
    .line 490
    invoke-virtual {v1, v2, v5}, Liaq;->h(ZZ)Ljava/lang/String;

    .line 491
    .line 492
    .line 493
    move-result-object v2

    .line 494
    const/16 v18, 0xd

    .line 495
    .line 496
    aput-object v2, v3, v18

    .line 497
    .line 498
    iget-object v0, v0, Liay;->k:Ljava/lang/Integer;

    .line 499
    .line 500
    aput-object v11, v3, v5

    .line 501
    .line 502
    aput-object v12, v3, p0

    .line 503
    .line 504
    const/4 v2, 0x2

    .line 505
    aput-object v7, v3, v2

    .line 506
    .line 507
    const/4 v2, 0x3

    .line 508
    aput-object v14, v3, v2

    .line 509
    .line 510
    const/4 v2, 0x4

    .line 511
    aput-object v15, v3, v2

    .line 512
    .line 513
    const/4 v2, 0x5

    .line 514
    aput-object v16, v3, v2

    .line 515
    .line 516
    const/16 v2, 0xb

    .line 517
    .line 518
    aput-object v4, v3, v2

    .line 519
    .line 520
    const/16 v2, 0xc

    .line 521
    .line 522
    aput-object v17, v3, v2

    .line 523
    .line 524
    const/16 v2, 0xe

    .line 525
    .line 526
    aput-object v0, v3, v2

    .line 527
    .line 528
    invoke-interface {v6, v10, v3}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 529
    .line 530
    .line 531
    invoke-virtual {v1, v5}, Liaq;->k(Z)V

    .line 532
    .line 533
    .line 534
    iget-object v6, v13, Lhzh;->d:Lhem;

    .line 535
    .line 536
    if-eqz v6, :cond_9

    .line 537
    .line 538
    iget-object v12, v13, Lhzh;->e:Lskw;

    .line 539
    .line 540
    const/4 v10, 0x0

    .line 541
    sget-object v11, Lovu;->a:Lovu;

    .line 542
    .line 543
    invoke-interface/range {v6 .. v12}, Lhem;->A(Ljava/lang/CharSequence;Lpgo;Ljava/lang/String;ILovu;Lskw;)Z

    .line 544
    .line 545
    .line 546
    invoke-static/range {p0 .. p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 547
    .line 548
    .line 549
    move-result-object v0

    .line 550
    iget-object v1, v13, Lhzh;->j:Liax;

    .line 551
    .line 552
    invoke-virtual {v1}, Liax;->b()Lrco;

    .line 553
    .line 554
    .line 555
    move-result-object v1

    .line 556
    invoke-static {v0, v1}, Landroid/util/Pair;->create(Ljava/lang/Object;Ljava/lang/Object;)Landroid/util/Pair;

    .line 557
    .line 558
    .line 559
    move-result-object v0

    .line 560
    iget-object v1, v13, Lhzh;->r:Loki;

    .line 561
    .line 562
    const/16 v2, -0x27c7

    .line 563
    .line 564
    invoke-static {v2, v0}, Lojj;->e(ILjava/lang/Object;)Lojj;

    .line 565
    .line 566
    .line 567
    move-result-object v0

    .line 568
    invoke-virtual {v1, v0}, Loki;->O(Lojj;)V

    .line 569
    .line 570
    .line 571
    :cond_9
    return-void
.end method
