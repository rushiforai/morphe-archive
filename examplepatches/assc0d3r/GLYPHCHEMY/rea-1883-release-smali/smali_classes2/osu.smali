.class public final synthetic Losu;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lwqz;


# instance fields
.field private final synthetic $cid:I


# direct methods
.method public synthetic constructor <init>(I)V
    .locals 0

    .line 1
    iput p1, p0, Losu;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final apply(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 8

    .line 1
    iget p0, p0, Losu;->$cid:I

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    const/4 v1, 0x1

    .line 5
    const/4 v2, 0x0

    .line 6
    packed-switch p0, :pswitch_data_0

    .line 7
    .line 8
    .line 9
    move-object p0, p1

    .line 10
    move-object p1, p0

    .line 11
    check-cast p1, Landroid/view/View;

    .line 12
    .line 13
    invoke-virtual {p1}, Landroid/view/View;->isShown()Z

    .line 14
    .line 15
    .line 16
    move-result p0

    .line 17
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    return-object v0

    .line 22
    :pswitch_0
    check-cast p1, Lsft;

    .line 23
    .line 24
    if-eqz p1, :cond_0

    .line 25
    .line 26
    invoke-virtual {p1}, Lsft;->b()I

    .line 27
    .line 28
    .line 29
    move-result p0

    .line 30
    const/4 p1, 0x3

    .line 31
    if-lt p0, p1, :cond_0

    .line 32
    .line 33
    move v1, v2

    .line 34
    :cond_0
    invoke-static {v1}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 35
    .line 36
    .line 37
    move-result-object v0

    .line 38
    return-object v0

    .line 39
    :pswitch_1
    check-cast p1, Ljava/util/List;

    .line 40
    .line 41
    sget-object p0, Lpiq;->a:Lxhg;

    .line 42
    .line 43
    new-instance p0, Lxad;

    .line 44
    .line 45
    invoke-direct {p0}, Lxad;-><init>()V

    .line 46
    .line 47
    .line 48
    invoke-interface {p1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 49
    .line 50
    .line 51
    move-result-object p1

    .line 52
    :goto_0
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 53
    .line 54
    .line 55
    move-result v0

    .line 56
    if-eqz v0, :cond_2

    .line 57
    .line 58
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 59
    .line 60
    .line 61
    move-result-object v0

    .line 62
    check-cast v0, Lskw;

    .line 63
    .line 64
    if-eqz v0, :cond_1

    .line 65
    .line 66
    invoke-virtual {p0, v0}, Lxad;->h(Ljava/lang/Object;)V

    .line 67
    .line 68
    .line 69
    :cond_1
    goto :goto_0

    .line 70
    :cond_2
    invoke-virtual {p0}, Lxad;->g()Lxaf;

    .line 71
    .line 72
    .line 73
    move-result-object v0

    .line 74
    return-object v0

    .line 75
    :pswitch_2
    check-cast p1, Ljava/util/List;

    .line 76
    .line 77
    invoke-static {p1}, Lpiq;->I(Ljava/util/List;)Lwyx;

    .line 78
    .line 79
    .line 80
    move-result-object v0

    .line 81
    return-object v0

    .line 82
    :pswitch_3
    check-cast p1, Lwyx;

    .line 83
    .line 84
    sget-object p0, Lpiq;->a:Lxhg;

    .line 85
    .line 86
    if-eqz p1, :cond_3

    .line 87
    .line 88
    invoke-virtual {p1}, Lwyx;->isEmpty()Z

    .line 89
    .line 90
    .line 91
    move-result p0

    .line 92
    if-eqz p0, :cond_4

    .line 93
    .line 94
    :cond_3
    move v1, v2

    .line 95
    :cond_4
    invoke-static {v1}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 96
    .line 97
    .line 98
    move-result-object v0

    .line 99
    return-object v0

    .line 100
    :pswitch_4
    check-cast p1, Lwze;

    .line 101
    .line 102
    sget-object p0, Lpiq;->a:Lxhg;

    .line 103
    .line 104
    if-eqz p1, :cond_5

    .line 105
    .line 106
    invoke-virtual {p1}, Lwze;->d()Lwyn;

    .line 107
    .line 108
    .line 109
    move-result-object p0

    .line 110
    invoke-virtual {p0}, Lwyn;->g()Lwyx;

    .line 111
    .line 112
    .line 113
    move-result-object v0

    .line 114
    return-object v0

    .line 115
    :cond_5
    sget-object v0, Lxed;->a:Lwyx;

    .line 116
    .line 117
    return-object v0

    .line 118
    :pswitch_5
    check-cast p1, Lpho;

    .line 119
    .line 120
    sget-object p0, Lpiq;->a:Lxhg;

    .line 121
    .line 122
    invoke-interface {p1}, Lpho;->i()Lskw;

    .line 123
    .line 124
    .line 125
    move-result-object v0

    .line 126
    return-object v0

    .line 127
    :pswitch_6
    check-cast p1, Lpix;

    .line 128
    .line 129
    sget-object p0, Lpiq;->a:Lxhg;

    .line 130
    .line 131
    iget-object v0, p1, Lpix;->a:Lskw;

    .line 132
    .line 133
    return-object v0

    .line 134
    :pswitch_7
    check-cast p1, Ljava/nio/ByteBuffer;

    .line 135
    .line 136
    sget-object p0, Legx;->a:Ljava/util/concurrent/atomic/AtomicReference;

    .line 137
    .line 138
    new-instance v0, Legw;

    .line 139
    .line 140
    invoke-direct {v0, p1}, Legw;-><init>(Ljava/nio/ByteBuffer;)V

    .line 141
    .line 142
    .line 143
    return-object v0

    .line 144
    :pswitch_8
    sget-object p0, Lovp;->b:Lxhg;

    .line 145
    .line 146
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 147
    .line 148
    .line 149
    move-result-object v0

    .line 150
    const/16 v5, 0x176

    .line 151
    .line 152
    const-string v6, "PromptDownloadManagerImpl.java"

    .line 153
    .line 154
    const-string v2, "WTv2: prompt downloads: refresh failed while waiting for prompt template."

    .line 155
    .line 156
    const-string v3, "com/google/android/libraries/inputmethod/genai/prompts/PromptDownloadManagerImpl"

    .line 157
    .line 158
    const-string v4, "waitAndReadPromptFileFromGroup"

    .line 159
    .line 160
    move-object v1, p1

    .line 161
    invoke-static/range {v0 .. v6}, Ldkc;->h(Lxhu;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;)V

    .line 162
    .line 163
    .line 164
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    .line 165
    .line 166
    .line 167
    move-result-object v0

    .line 168
    return-object v0

    .line 169
    :pswitch_9
    move-object p0, p1

    .line 170
    move-object v0, p0

    .line 171
    check-cast v0, Lj$/util/Optional;

    .line 172
    .line 173
    invoke-virtual {v0}, Lj$/util/Optional;->isPresent()Z

    .line 174
    .line 175
    .line 176
    move-result p0

    .line 177
    if-ne v1, p0, :cond_c

    .line 178
    .line 179
    invoke-virtual {v0}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 180
    .line 181
    .line 182
    move-result-object p0

    .line 183
    check-cast p0, [B

    .line 184
    .line 185
    new-instance p1, Ljava/lang/String;

    .line 186
    .line 187
    sget-object v0, Ljava/nio/charset/StandardCharsets;->UTF_8:Ljava/nio/charset/Charset;

    .line 188
    .line 189
    invoke-direct {p1, p0, v0}, Ljava/lang/String;-><init>([BLjava/nio/charset/Charset;)V

    .line 190
    .line 191
    .line 192
    invoke-static {p1}, Lj$/util/Optional;->ofNullable(Ljava/lang/Object;)Lj$/util/Optional;

    .line 193
    .line 194
    .line 195
    move-result-object v0

    .line 196
    return-object v0

    .line 197
    :pswitch_a
    move-object p0, p1

    .line 198
    move-object p1, p0

    .line 199
    check-cast p1, Ltwi;

    .line 200
    .line 201
    iget p0, p1, Ltwi;->f:I

    .line 202
    .line 203
    return-object v0

    .line 204
    :pswitch_b
    move-object p0, p1

    .line 205
    move-object p1, p0

    .line 206
    check-cast p1, Lour;

    .line 207
    .line 208
    return-object v0

    .line 209
    :pswitch_c
    move-object p0, p1

    .line 210
    move-object p1, p0

    .line 211
    check-cast p1, Lour;

    .line 212
    .line 213
    return-object v0

    .line 214
    :pswitch_d
    move-object p0, p1

    .line 215
    move-object p1, p0

    .line 216
    check-cast p1, Lour;

    .line 217
    .line 218
    iget-object p0, p1, Lour;->b:Laaxu;

    .line 219
    .line 220
    invoke-static {p0}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 221
    .line 222
    .line 223
    move-result-object v0

    .line 224
    return-object v0

    .line 225
    :pswitch_e
    move-object p0, p1

    .line 226
    move-object p1, p0

    .line 227
    check-cast p1, Ljava/lang/Void;

    .line 228
    .line 229
    sget-object p0, Lcom/google/android/libraries/inputmethod/genai/conversational/ConversationalRewritePrompterImpl;->a:Lxhg;

    .line 230
    .line 231
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 232
    .line 233
    .line 234
    move-result-object p0

    .line 235
    check-cast p0, Lxhd;

    .line 236
    .line 237
    const/16 p1, 0x1ad

    .line 238
    .line 239
    const-string v0, "ConversationalRewritePrompterImpl.java"

    .line 240
    .line 241
    const-string v1, "com/google/android/libraries/inputmethod/genai/conversational/ConversationalRewritePrompterImpl"

    .line 242
    .line 243
    const-string v2, "maybeHandleMemoryCommand"

    .line 244
    .line 245
    invoke-interface {p0, v1, v2, p1, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 246
    .line 247
    .line 248
    move-result-object p0

    .line 249
    check-cast p0, Lxhd;

    .line 250
    .line 251
    const-string p1, "WTv2: cleared saved writing info items"

    .line 252
    .line 253
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 254
    .line 255
    .line 256
    const-string p0, "Cleared all saved writing info."

    .line 257
    .line 258
    invoke-static {p0}, Lcom/google/android/libraries/inputmethod/genai/conversational/ConversationalRewritePrompterImpl;->a(Ljava/lang/String;)V

    .line 259
    .line 260
    .line 261
    sget-object v0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 262
    .line 263
    return-object v0

    .line 264
    :pswitch_f
    move-object p0, p1

    .line 265
    move-object p1, p0

    .line 266
    check-cast p1, Lwyx;

    .line 267
    .line 268
    sget-object p0, Lcom/google/android/libraries/inputmethod/genai/conversational/ConversationalRewritePrompterImpl;->a:Lxhg;

    .line 269
    .line 270
    const-string p0, "Saved writing info:\n"

    .line 271
    .line 272
    move v0, v2

    .line 273
    :goto_1
    invoke-virtual {p1}, Lwyx;->size()I

    .line 274
    .line 275
    .line 276
    move-result v3

    .line 277
    if-ge v0, v3, :cond_6

    .line 278
    .line 279
    add-int/lit8 v3, v0, 0x1

    .line 280
    .line 281
    sget-object v4, Ljava/util/Locale;->ENGLISH:Ljava/util/Locale;

    .line 282
    .line 283
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 284
    .line 285
    .line 286
    move-result-object v5

    .line 287
    const/4 v6, 0x2

    .line 288
    new-array v6, v6, [Ljava/lang/Object;

    .line 289
    .line 290
    aput-object v5, v6, v2

    .line 291
    .line 292
    invoke-virtual {p1, v0}, Lwyx;->get(I)Ljava/lang/Object;

    .line 293
    .line 294
    .line 295
    move-result-object v0

    .line 296
    check-cast v0, Lous;

    .line 297
    .line 298
    iget-object v0, v0, Lous;->c:Ljava/lang/String;

    .line 299
    .line 300
    aput-object v0, v6, v1

    .line 301
    .line 302
    const-string v0, "%d. %s\n"

    .line 303
    .line 304
    invoke-static {v4, v0, v6}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 305
    .line 306
    .line 307
    move-result-object v0

    .line 308
    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 309
    .line 310
    .line 311
    move-result-object v0

    .line 312
    invoke-virtual {p0, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 313
    .line 314
    .line 315
    move-result-object p0

    .line 316
    move v0, v3

    .line 317
    goto :goto_1

    .line 318
    :cond_6
    invoke-static {p0}, Lcom/google/android/libraries/inputmethod/genai/conversational/ConversationalRewritePrompterImpl;->a(Ljava/lang/String;)V

    .line 319
    .line 320
    .line 321
    sget-object v0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 322
    .line 323
    return-object v0

    .line 324
    :pswitch_10
    move-object p0, p1

    .line 325
    move-object p1, p0

    .line 326
    check-cast p1, Leqs;

    .line 327
    .line 328
    iget-object p0, p1, Leqs;->a:Lwyx;

    .line 329
    .line 330
    sget-object p1, Losv;->a:Lxhg;

    .line 331
    .line 332
    invoke-virtual {p0}, Lwyx;->isEmpty()Z

    .line 333
    .line 334
    .line 335
    move-result p1

    .line 336
    if-eqz p1, :cond_7

    .line 337
    .line 338
    sget-object p0, Losv;->b:Locc;

    .line 339
    .line 340
    const-string p1, "Response has no replies"

    .line 341
    .line 342
    invoke-virtual {p0, p1}, Locc;->a(Ljava/lang/String;)V

    .line 343
    .line 344
    .line 345
    sget-object v0, Lxed;->a:Lwyx;

    .line 346
    .line 347
    return-object v0

    .line 348
    :cond_7
    sget-object p1, Losv;->b:Locc;

    .line 349
    .line 350
    invoke-virtual {p0}, Lwyx;->size()I

    .line 351
    .line 352
    .line 353
    move-result v0

    .line 354
    new-instance v1, Ljava/lang/StringBuilder;

    .line 355
    .line 356
    const-string v3, "onNext() with "

    .line 357
    .line 358
    invoke-direct {v1, v3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 359
    .line 360
    .line 361
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 362
    .line 363
    .line 364
    const-string v0, " replies"

    .line 365
    .line 366
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 367
    .line 368
    .line 369
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 370
    .line 371
    .line 372
    move-result-object v0

    .line 373
    invoke-virtual {p1, v0}, Locc;->a(Ljava/lang/String;)V

    .line 374
    .line 375
    .line 376
    invoke-static {}, Lovv;->a()Lovt;

    .line 377
    .line 378
    .line 379
    move-result-object p1

    .line 380
    invoke-virtual {p0, v2}, Lwyx;->get(I)Ljava/lang/Object;

    .line 381
    .line 382
    .line 383
    move-result-object v0

    .line 384
    check-cast v0, Leqp;

    .line 385
    .line 386
    iget-object v0, v0, Leqp;->a:Ljava/lang/String;

    .line 387
    .line 388
    invoke-virtual {p1, v0}, Lovt;->i(Ljava/lang/String;)V

    .line 389
    .line 390
    .line 391
    invoke-virtual {p1, v2}, Lovt;->d(I)V

    .line 392
    .line 393
    .line 394
    const-wide/16 v0, 0x0

    .line 395
    .line 396
    invoke-virtual {p1, v0, v1}, Lovt;->g(D)V

    .line 397
    .line 398
    .line 399
    const-string v0, "unknown"

    .line 400
    .line 401
    invoke-virtual {p1, v0}, Lovt;->h(Ljava/lang/String;)V

    .line 402
    .line 403
    .line 404
    sget-object v0, Lovr;->e:Lovr;

    .line 405
    .line 406
    invoke-virtual {p1, v0}, Lovt;->b(Lovr;)V

    .line 407
    .line 408
    .line 409
    invoke-virtual {p0, v2}, Lwyx;->get(I)Ljava/lang/Object;

    .line 410
    .line 411
    .line 412
    move-result-object p0

    .line 413
    check-cast p0, Leqp;

    .line 414
    .line 415
    iget-object p0, p0, Leqp;->d:Leqm;

    .line 416
    .line 417
    if-eqz p0, :cond_9

    .line 418
    .line 419
    iget-object p0, p0, Leqm;->a:Lwyx;

    .line 420
    .line 421
    invoke-virtual {p0}, Lwyx;->isEmpty()Z

    .line 422
    .line 423
    .line 424
    move-result v0

    .line 425
    if-nez v0, :cond_9

    .line 426
    .line 427
    new-instance v0, Lwys;

    .line 428
    .line 429
    const/4 v1, 0x4

    .line 430
    invoke-direct {v0, v1}, Lwym;-><init>(I)V

    .line 431
    .line 432
    .line 433
    invoke-interface {p0}, Ljava/util/List;->size()I

    .line 434
    .line 435
    .line 436
    move-result v1

    .line 437
    :goto_2
    if-ge v2, v1, :cond_8

    .line 438
    .line 439
    invoke-interface {p0, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 440
    .line 441
    .line 442
    move-result-object v3

    .line 443
    check-cast v3, Leqn;

    .line 444
    .line 445
    iget-object v4, v3, Leqn;->c:Ljava/lang/String;

    .line 446
    .line 447
    iget v5, v3, Leqn;->a:I

    .line 448
    .line 449
    iget v6, v3, Leqn;->b:I

    .line 450
    .line 451
    iget-object v3, v3, Leqn;->d:Ljava/lang/String;

    .line 452
    .line 453
    invoke-static {v3}, Lwcs;->bF(Ljava/lang/String;)Ljava/lang/String;

    .line 454
    .line 455
    .line 456
    move-result-object v3

    .line 457
    new-instance v7, Lots;

    .line 458
    .line 459
    invoke-direct {v7, v5, v6, v4, v3}, Lots;-><init>(IILjava/lang/String;Ljava/lang/String;)V

    .line 460
    .line 461
    .line 462
    invoke-virtual {v0, v7}, Lwys;->h(Ljava/lang/Object;)V

    .line 463
    .line 464
    .line 465
    add-int/lit8 v2, v2, 0x1

    .line 466
    .line 467
    goto :goto_2

    .line 468
    :cond_8
    new-instance p0, Lott;

    .line 469
    .line 470
    invoke-virtual {v0}, Lwys;->g()Lwyx;

    .line 471
    .line 472
    .line 473
    move-result-object v0

    .line 474
    invoke-direct {p0, v0}, Lott;-><init>(Lwyx;)V

    .line 475
    .line 476
    .line 477
    invoke-virtual {p1, p0}, Lovt;->j(Lott;)V

    .line 478
    .line 479
    .line 480
    :cond_9
    invoke-virtual {p1}, Lovt;->a()Lovv;

    .line 481
    .line 482
    .line 483
    move-result-object p0

    .line 484
    invoke-static {p0}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 485
    .line 486
    .line 487
    move-result-object v0

    .line 488
    goto :goto_3

    .line 489
    :pswitch_11
    move-object p0, p1

    .line 490
    move-object v6, p0

    .line 491
    check-cast v6, Ljava/lang/Exception;

    .line 492
    .line 493
    sget-object p0, Losv;->a:Lxhg;

    .line 494
    .line 495
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 496
    .line 497
    .line 498
    move-result-object v0

    .line 499
    const/16 v4, 0x2f6

    .line 500
    .line 501
    const-string v5, "GenAiPrivateInferenceAiCoreHandler.java"

    .line 502
    .line 503
    const-string v1, "Failed to get AICore feature."

    .line 504
    .line 505
    const-string v2, "com/google/android/libraries/inputmethod/genai/GenAiPrivateInferenceAiCoreHandler"

    .line 506
    .line 507
    const-string v3, "checkDependencyStatus"

    .line 508
    .line 509
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 510
    .line 511
    .line 512
    sget-object p0, Losv;->b:Locc;

    .line 513
    .line 514
    invoke-static {v6}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 515
    .line 516
    .line 517
    move-result-object p1

    .line 518
    invoke-static {p1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 519
    .line 520
    .line 521
    move-result-object p1

    .line 522
    const-string v0, "checkDependencyStatus() failed: "

    .line 523
    .line 524
    invoke-virtual {v0, p1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 525
    .line 526
    .line 527
    move-result-object p1

    .line 528
    invoke-virtual {p0, p1}, Locc;->a(Ljava/lang/String;)V

    .line 529
    .line 530
    .line 531
    sget-object v0, Losd;->c:Losd;

    .line 532
    .line 533
    goto :goto_3

    .line 534
    :pswitch_12
    move-object p0, p1

    .line 535
    move-object p1, p0

    .line 536
    check-cast p1, Labza;

    .line 537
    .line 538
    invoke-static {p1}, Lyxc;->a(Labza;)Lyxb;

    .line 539
    .line 540
    .line 541
    move-result-object v0

    .line 542
    goto :goto_3

    .line 543
    :pswitch_13
    move-object p0, p1

    .line 544
    move-object p1, p0

    .line 545
    check-cast p1, Lepi;

    .line 546
    .line 547
    sget-object p0, Losv;->a:Lxhg;

    .line 548
    .line 549
    if-nez p1, :cond_a

    .line 550
    .line 551
    sget-object p0, Losv;->a:Lxhg;

    .line 552
    .line 553
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 554
    .line 555
    .line 556
    move-result-object p0

    .line 557
    check-cast p0, Lxhd;

    .line 558
    .line 559
    const/16 p1, 0x2e8

    .line 560
    .line 561
    const-string v0, "GenAiPrivateInferenceAiCoreHandler.java"

    .line 562
    .line 563
    const-string v1, "com/google/android/libraries/inputmethod/genai/GenAiPrivateInferenceAiCoreHandler"

    .line 564
    .line 565
    const-string v2, "checkDependencyStatus"

    .line 566
    .line 567
    invoke-interface {p0, v1, v2, p1, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 568
    .line 569
    .line 570
    move-result-object p0

    .line 571
    check-cast p0, Lxhd;

    .line 572
    .line 573
    const-string p1, "AICore feature %s not available."

    .line 574
    .line 575
    const/16 v0, 0x2bf

    .line 576
    .line 577
    invoke-interface {p0, p1, v0}, Lxhd;->u(Ljava/lang/String;I)V

    .line 578
    .line 579
    .line 580
    sget-object p0, Losv;->b:Locc;

    .line 581
    .line 582
    const-string p1, "AICore feature not available."

    .line 583
    .line 584
    invoke-virtual {p0, p1}, Locc;->a(Ljava/lang/String;)V

    .line 585
    .line 586
    .line 587
    sget-object v0, Losd;->d:Losd;

    .line 588
    .line 589
    goto :goto_3

    .line 590
    :cond_a
    invoke-static {}, Lrji;->c()Z

    .line 591
    .line 592
    .line 593
    move-result p0

    .line 594
    if-nez p0, :cond_b

    .line 595
    .line 596
    sget-object v0, Losd;->g:Losd;

    .line 597
    .line 598
    goto :goto_3

    .line 599
    :cond_b
    sget-object v0, Losd;->b:Losd;

    .line 600
    .line 601
    :cond_c
    :goto_3
    return-object v0

    .line 602
    nop

    .line 603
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
.end method
