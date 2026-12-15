.class public final synthetic Lfyx;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lyah;


# instance fields
.field private final synthetic $cid:I


# direct methods
.method public synthetic constructor <init>(I)V
    .locals 0

    .line 1
    iput p1, p0, Lfyx;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)Lycb;
    .locals 7

    .line 1
    iget p0, p0, Lfyx;->$cid:I

    .line 2
    .line 3
    const-string v0, "Got empty text embedding response"

    .line 4
    .line 5
    const-string v1, "getTextEmbedding"

    .line 6
    .line 7
    const/4 v2, 0x0

    .line 8
    const/4 v3, 0x0

    .line 9
    packed-switch p0, :pswitch_data_0

    .line 10
    .line 11
    .line 12
    check-cast p1, Ljava/lang/Throwable;

    .line 13
    .line 14
    instance-of p0, p1, Ljey;

    .line 15
    .line 16
    if-eqz p0, :cond_8

    .line 17
    .line 18
    move-object p0, p1

    .line 19
    check-cast p0, Ljey;

    .line 20
    .line 21
    iget-object p0, p0, Ljey;->a:Ljez;

    .line 22
    .line 23
    sget-object v0, Ljez;->a:Ljez;

    .line 24
    .line 25
    if-ne p0, v0, :cond_8

    .line 26
    .line 27
    sget-object p0, Lxed;->a:Lwyx;

    .line 28
    .line 29
    invoke-static {p0}, Lorm;->l(Ljava/lang/Object;)Lorm;

    .line 30
    .line 31
    .line 32
    move-result-object p0

    .line 33
    return-object p0

    .line 34
    :pswitch_0
    check-cast p1, Ljava/lang/Throwable;

    .line 35
    .line 36
    instance-of p0, p1, Ljava/util/concurrent/TimeoutException;

    .line 37
    .line 38
    if-eqz p0, :cond_0

    .line 39
    .line 40
    sget-object p0, Ljez;->l:Ljez;

    .line 41
    .line 42
    goto :goto_0

    .line 43
    :cond_0
    instance-of p0, p1, Ljava/util/concurrent/CancellationException;

    .line 44
    .line 45
    if-eqz p0, :cond_1

    .line 46
    .line 47
    sget-object p0, Ljez;->b:Ljez;

    .line 48
    .line 49
    goto :goto_0

    .line 50
    :cond_1
    sget-object p0, Ljez;->j:Ljez;

    .line 51
    .line 52
    :goto_0
    invoke-static {p1, p0}, Ljev;->b(Ljava/lang/Throwable;Ljez;)Ljava/lang/Throwable;

    .line 53
    .line 54
    .line 55
    move-result-object p0

    .line 56
    invoke-static {p0}, Lorm;->k(Ljava/lang/Throwable;)Lorm;

    .line 57
    .line 58
    .line 59
    move-result-object p0

    .line 60
    return-object p0

    .line 61
    :pswitch_1
    check-cast p1, Lfod;

    .line 62
    .line 63
    iget-object p0, p1, Lfod;->a:Lwyx;

    .line 64
    .line 65
    invoke-virtual {p0}, Lwyx;->isEmpty()Z

    .line 66
    .line 67
    .line 68
    move-result p1

    .line 69
    if-eqz p1, :cond_2

    .line 70
    .line 71
    sget-object p0, Ljev;->a:Lxhg;

    .line 72
    .line 73
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 74
    .line 75
    .line 76
    move-result-object p0

    .line 77
    check-cast p0, Lxhd;

    .line 78
    .line 79
    const/16 p1, 0x117

    .line 80
    .line 81
    const-string v2, "EmojiEmbeddingSearcher.java"

    .line 82
    .line 83
    const-string v4, "com/google/android/apps/inputmethod/libs/search/emoji/search/EmojiEmbeddingSearcher"

    .line 84
    .line 85
    invoke-interface {p0, v4, v1, p1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 86
    .line 87
    .line 88
    move-result-object p0

    .line 89
    check-cast p0, Lxhd;

    .line 90
    .line 91
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 92
    .line 93
    .line 94
    new-instance p0, Ljey;

    .line 95
    .line 96
    sget-object p1, Ljez;->i:Ljez;

    .line 97
    .line 98
    invoke-direct {p0, p1, v3}, Ljey;-><init>(Ljez;Ljava/lang/Throwable;)V

    .line 99
    .line 100
    .line 101
    invoke-static {p0}, Lorm;->k(Ljava/lang/Throwable;)Lorm;

    .line 102
    .line 103
    .line 104
    move-result-object p0

    .line 105
    return-object p0

    .line 106
    :cond_2
    invoke-virtual {p0, v2}, Lwyx;->get(I)Ljava/lang/Object;

    .line 107
    .line 108
    .line 109
    move-result-object p0

    .line 110
    check-cast p0, Lfob;

    .line 111
    .line 112
    invoke-static {p0}, Lorm;->l(Ljava/lang/Object;)Lorm;

    .line 113
    .line 114
    .line 115
    move-result-object p0

    .line 116
    return-object p0

    .line 117
    :pswitch_2
    check-cast p1, Ljava/lang/Throwable;

    .line 118
    .line 119
    sget-object p0, Ljez;->m:Ljez;

    .line 120
    .line 121
    invoke-static {p1, p0}, Ljev;->b(Ljava/lang/Throwable;Ljez;)Ljava/lang/Throwable;

    .line 122
    .line 123
    .line 124
    move-result-object p0

    .line 125
    invoke-static {p0}, Lorm;->k(Ljava/lang/Throwable;)Lorm;

    .line 126
    .line 127
    .line 128
    move-result-object p0

    .line 129
    return-object p0

    .line 130
    :pswitch_3
    check-cast p1, Ljava/lang/Throwable;

    .line 131
    .line 132
    sget-object p0, Ljez;->k:Ljez;

    .line 133
    .line 134
    invoke-static {p1, p0}, Ljev;->b(Ljava/lang/Throwable;Ljez;)Ljava/lang/Throwable;

    .line 135
    .line 136
    .line 137
    move-result-object p0

    .line 138
    invoke-static {p0}, Lorm;->k(Ljava/lang/Throwable;)Lorm;

    .line 139
    .line 140
    .line 141
    move-result-object p0

    .line 142
    return-object p0

    .line 143
    :pswitch_4
    check-cast p1, Ljava/lang/Throwable;

    .line 144
    .line 145
    instance-of p0, p1, Lnvq;

    .line 146
    .line 147
    if-eqz p0, :cond_3

    .line 148
    .line 149
    move-object p0, p1

    .line 150
    check-cast p0, Lnvq;

    .line 151
    .line 152
    iget-object p0, p0, Lnvq;->a:Lnvr;

    .line 153
    .line 154
    sget-object v0, Lnvr;->a:Lnvr;

    .line 155
    .line 156
    if-ne p0, v0, :cond_3

    .line 157
    .line 158
    sget-object p0, Lxed;->a:Lwyx;

    .line 159
    .line 160
    invoke-static {p0}, Lorm;->l(Ljava/lang/Object;)Lorm;

    .line 161
    .line 162
    .line 163
    move-result-object p0

    .line 164
    return-object p0

    .line 165
    :cond_3
    invoke-static {p1}, Lorm;->k(Ljava/lang/Throwable;)Lorm;

    .line 166
    .line 167
    .line 168
    move-result-object p0

    .line 169
    return-object p0

    .line 170
    :pswitch_5
    check-cast p1, Ljava/lang/Throwable;

    .line 171
    .line 172
    sget-object p0, Lnvr;->l:Lnvr;

    .line 173
    .line 174
    invoke-static {p1, p0}, Ljad;->c(Ljava/lang/Throwable;Lnvr;)Ljava/lang/Throwable;

    .line 175
    .line 176
    .line 177
    move-result-object p0

    .line 178
    invoke-static {p0}, Lorm;->k(Ljava/lang/Throwable;)Lorm;

    .line 179
    .line 180
    .line 181
    move-result-object p0

    .line 182
    return-object p0

    .line 183
    :pswitch_6
    check-cast p1, Ljava/lang/Throwable;

    .line 184
    .line 185
    instance-of p0, p1, Ljava/util/concurrent/TimeoutException;

    .line 186
    .line 187
    if-eqz p0, :cond_4

    .line 188
    .line 189
    sget-object p0, Lnvr;->k:Lnvr;

    .line 190
    .line 191
    goto :goto_1

    .line 192
    :cond_4
    instance-of p0, p1, Ljava/util/concurrent/CancellationException;

    .line 193
    .line 194
    if-eqz p0, :cond_5

    .line 195
    .line 196
    sget-object p0, Lnvr;->b:Lnvr;

    .line 197
    .line 198
    goto :goto_1

    .line 199
    :cond_5
    sget-object p0, Lnvr;->i:Lnvr;

    .line 200
    .line 201
    :goto_1
    invoke-static {p1, p0}, Ljad;->c(Ljava/lang/Throwable;Lnvr;)Ljava/lang/Throwable;

    .line 202
    .line 203
    .line 204
    move-result-object p0

    .line 205
    invoke-static {p0}, Lorm;->k(Ljava/lang/Throwable;)Lorm;

    .line 206
    .line 207
    .line 208
    move-result-object p0

    .line 209
    return-object p0

    .line 210
    :pswitch_7
    check-cast p1, Lfod;

    .line 211
    .line 212
    iget-object p0, p1, Lfod;->a:Lwyx;

    .line 213
    .line 214
    invoke-virtual {p0}, Lwyx;->isEmpty()Z

    .line 215
    .line 216
    .line 217
    move-result p1

    .line 218
    if-eqz p1, :cond_6

    .line 219
    .line 220
    sget-object p0, Ljad;->a:Lxhg;

    .line 221
    .line 222
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 223
    .line 224
    .line 225
    move-result-object p0

    .line 226
    check-cast p0, Lxhd;

    .line 227
    .line 228
    const/16 p1, 0x128

    .line 229
    .line 230
    const-string v2, "EmojiKitchenGemmaSearchEngineImpl.java"

    .line 231
    .line 232
    const-string v4, "com/google/android/apps/inputmethod/libs/search/contentsuggestion/EmojiKitchenGemmaSearchEngineImpl"

    .line 233
    .line 234
    invoke-interface {p0, v4, v1, p1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 235
    .line 236
    .line 237
    move-result-object p0

    .line 238
    check-cast p0, Lxhd;

    .line 239
    .line 240
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 241
    .line 242
    .line 243
    new-instance p0, Lnvq;

    .line 244
    .line 245
    sget-object p1, Lnvr;->h:Lnvr;

    .line 246
    .line 247
    invoke-direct {p0, p1, v3}, Lnvq;-><init>(Lnvr;Ljava/lang/Throwable;)V

    .line 248
    .line 249
    .line 250
    invoke-static {p0}, Lorm;->k(Ljava/lang/Throwable;)Lorm;

    .line 251
    .line 252
    .line 253
    move-result-object p0

    .line 254
    return-object p0

    .line 255
    :cond_6
    invoke-virtual {p0, v2}, Lwyx;->get(I)Ljava/lang/Object;

    .line 256
    .line 257
    .line 258
    move-result-object p0

    .line 259
    check-cast p0, Lfob;

    .line 260
    .line 261
    iget-object p0, p0, Lfob;->a:[F

    .line 262
    .line 263
    invoke-static {p0}, Lorm;->l(Ljava/lang/Object;)Lorm;

    .line 264
    .line 265
    .line 266
    move-result-object p0

    .line 267
    return-object p0

    .line 268
    :pswitch_8
    check-cast p1, Ljava/lang/Throwable;

    .line 269
    .line 270
    sget-object p0, Lnvr;->j:Lnvr;

    .line 271
    .line 272
    invoke-static {p1, p0}, Ljad;->c(Ljava/lang/Throwable;Lnvr;)Ljava/lang/Throwable;

    .line 273
    .line 274
    .line 275
    move-result-object p0

    .line 276
    invoke-static {p0}, Lorm;->k(Ljava/lang/Throwable;)Lorm;

    .line 277
    .line 278
    .line 279
    move-result-object p0

    .line 280
    return-object p0

    .line 281
    :pswitch_9
    check-cast p1, Ljava/util/concurrent/TimeoutException;

    .line 282
    .line 283
    sget-object p0, Liwf;->a:Locc;

    .line 284
    .line 285
    const-string p1, "Rewriter check status timeout."

    .line 286
    .line 287
    invoke-virtual {p0, p1}, Locc;->a(Ljava/lang/String;)V

    .line 288
    .line 289
    .line 290
    new-instance v0, Lepg;

    .line 291
    .line 292
    const/4 v4, 0x0

    .line 293
    const/4 v5, 0x0

    .line 294
    const/4 v1, 0x4

    .line 295
    const/16 v2, 0x25a

    .line 296
    .line 297
    const-string v3, "Failed to query rewriter status, probably due to service disconnected."

    .line 298
    .line 299
    invoke-direct/range {v0 .. v5}, Lepg;-><init>(IILjava/lang/String;Ljava/lang/Throwable;Lenu;)V

    .line 300
    .line 301
    .line 302
    invoke-static {v0}, Lxku;->ah(Ljava/lang/Throwable;)Lycb;

    .line 303
    .line 304
    .line 305
    move-result-object p0

    .line 306
    return-object p0

    .line 307
    :pswitch_a
    check-cast p1, Ljava/lang/Throwable;

    .line 308
    .line 309
    sget-object p0, Liwf;->a:Locc;

    .line 310
    .line 311
    sget-object p0, Lybx;->a:Lycb;

    .line 312
    .line 313
    return-object p0

    .line 314
    :pswitch_b
    check-cast p1, Ljava/util/concurrent/TimeoutException;

    .line 315
    .line 316
    sget-object p0, Liwa;->a:Locc;

    .line 317
    .line 318
    const-string p1, "Proofreader check status timeout."

    .line 319
    .line 320
    invoke-virtual {p0, p1}, Locc;->a(Ljava/lang/String;)V

    .line 321
    .line 322
    .line 323
    new-instance v0, Lepg;

    .line 324
    .line 325
    const/4 v4, 0x0

    .line 326
    const/4 v5, 0x0

    .line 327
    const/4 v1, 0x4

    .line 328
    const/16 v2, 0x25a

    .line 329
    .line 330
    const-string v3, "Failed to query proofreader status, probably due to service disconnected."

    .line 331
    .line 332
    invoke-direct/range {v0 .. v5}, Lepg;-><init>(IILjava/lang/String;Ljava/lang/Throwable;Lenu;)V

    .line 333
    .line 334
    .line 335
    invoke-static {v0}, Lxku;->ah(Ljava/lang/Throwable;)Lycb;

    .line 336
    .line 337
    .line 338
    move-result-object p0

    .line 339
    return-object p0

    .line 340
    :pswitch_c
    check-cast p1, Ljava/lang/Throwable;

    .line 341
    .line 342
    sget-object p0, Liwa;->a:Locc;

    .line 343
    .line 344
    sget-object p0, Lybx;->a:Lycb;

    .line 345
    .line 346
    return-object p0

    .line 347
    :pswitch_d
    check-cast p1, Ljava/lang/Throwable;

    .line 348
    .line 349
    sget-object p0, Lhnh;->a:Locc;

    .line 350
    .line 351
    new-instance p0, Lhng;

    .line 352
    .line 353
    invoke-direct {p0, p1}, Lhng;-><init>(Ljava/lang/Throwable;)V

    .line 354
    .line 355
    .line 356
    invoke-static {p0}, Lxku;->ah(Ljava/lang/Throwable;)Lycb;

    .line 357
    .line 358
    .line 359
    move-result-object p0

    .line 360
    return-object p0

    .line 361
    :pswitch_e
    check-cast p1, Ljava/lang/Void;

    .line 362
    .line 363
    sget-object p0, Lcom/google/android/apps/inputmethod/libs/expression/history/ExpressionDataPrunePeriodicWorker;->d:Lxhg;

    .line 364
    .line 365
    new-instance p0, Lcvw;

    .line 366
    .line 367
    invoke-direct {p0}, Lcvw;-><init>()V

    .line 368
    .line 369
    .line 370
    invoke-static {p0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 371
    .line 372
    .line 373
    move-result-object p0

    .line 374
    return-object p0

    .line 375
    :pswitch_f
    check-cast p1, Lgel;

    .line 376
    .line 377
    sget-object p0, Lgey;->j:Lxin;

    .line 378
    .line 379
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 380
    .line 381
    .line 382
    move-result-object p0

    .line 383
    check-cast p0, Lxij;

    .line 384
    .line 385
    const/16 v0, 0x246

    .line 386
    .line 387
    const-string v1, "SuperDelightManager.java"

    .line 388
    .line 389
    const-string v2, "com/google/android/apps/inputmethod/libs/delight5/superpacks/SuperDelightManager"

    .line 390
    .line 391
    const-string v4, "syncOverridesLanguageModels"

    .line 392
    .line 393
    invoke-interface {p0, v2, v4, v0, v1}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 394
    .line 395
    .line 396
    move-result-object p0

    .line 397
    check-cast p0, Lxij;

    .line 398
    .line 399
    invoke-virtual {p1}, Lgel;->getMessage()Ljava/lang/String;

    .line 400
    .line 401
    .line 402
    move-result-object p1

    .line 403
    const-string v0, "SuperDelightManager#syncOverridesLanguageModels(): %s"

    .line 404
    .line 405
    invoke-interface {p0, v0, p1}, Lxij;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 406
    .line 407
    .line 408
    sget-object p0, Lxej;->a:Lxej;

    .line 409
    .line 410
    const/4 p1, 0x1

    .line 411
    invoke-static {p0, p0, v3, v3, p1}, Luiu;->h(Ljava/util/Collection;Ljava/util/Collection;[B[BZ)Luiu;

    .line 412
    .line 413
    .line 414
    move-result-object p0

    .line 415
    new-instance p1, Lybx;

    .line 416
    .line 417
    invoke-direct {p1, p0}, Lybx;-><init>(Ljava/lang/Object;)V

    .line 418
    .line 419
    .line 420
    move-object p0, p1

    .line 421
    goto :goto_2

    .line 422
    :pswitch_10
    check-cast p1, Ljava/lang/Void;

    .line 423
    .line 424
    sget-object p0, Lgep;->a:Lxin;

    .line 425
    .line 426
    const/4 p0, -0x1

    .line 427
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 428
    .line 429
    .line 430
    move-result-object p0

    .line 431
    invoke-static {p0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 432
    .line 433
    .line 434
    move-result-object p0

    .line 435
    goto :goto_2

    .line 436
    :pswitch_11
    check-cast p1, Lfza;

    .line 437
    .line 438
    invoke-interface {p1}, Lfza;->m()Lycb;

    .line 439
    .line 440
    .line 441
    move-result-object p0

    .line 442
    goto :goto_2

    .line 443
    :pswitch_12
    move-object v6, p1

    .line 444
    check-cast v6, Ljava/lang/Throwable;

    .line 445
    .line 446
    instance-of p0, v6, Ljava/util/concurrent/CancellationException;

    .line 447
    .line 448
    if-eqz p0, :cond_7

    .line 449
    .line 450
    invoke-static {}, Lorm;->j()Lorm;

    .line 451
    .line 452
    .line 453
    move-result-object p0

    .line 454
    goto :goto_2

    .line 455
    :cond_7
    sget-object p0, Lfol;->a:Lxhg;

    .line 456
    .line 457
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 458
    .line 459
    .line 460
    move-result-object v0

    .line 461
    const/16 v4, 0x19e

    .line 462
    .line 463
    const-string v5, "TextEmbeddingServiceModuleImpl.java"

    .line 464
    .line 465
    const-string v1, "TextEmbeddingServiceModuleImpl: checkAiCoreStatus failed"

    .line 466
    .line 467
    const-string v2, "com/google/android/apps/inputmethod/libs/aicoreservice/textembedding/impl/TextEmbeddingServiceModuleImpl"

    .line 468
    .line 469
    const-string v3, "checkAiCoreStatus"

    .line 470
    .line 471
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 472
    .line 473
    .line 474
    sget-object p0, Losd;->c:Losd;

    .line 475
    .line 476
    invoke-static {p0}, Lorm;->l(Ljava/lang/Object;)Lorm;

    .line 477
    .line 478
    .line 479
    move-result-object p0

    .line 480
    goto :goto_2

    .line 481
    :pswitch_13
    check-cast p1, Ljava/lang/Void;

    .line 482
    .line 483
    sget-object p0, Lcom/google/android/apps/inputmethod/libs/dataservice/superpacks/SuperpacksGcWorker;->d:Lxhg;

    .line 484
    .line 485
    new-instance p0, Lcvw;

    .line 486
    .line 487
    invoke-direct {p0}, Lcvw;-><init>()V

    .line 488
    .line 489
    .line 490
    invoke-static {p0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 491
    .line 492
    .line 493
    move-result-object p0

    .line 494
    goto :goto_2

    .line 495
    :cond_8
    instance-of p0, p1, Ljava/util/concurrent/TimeoutException;

    .line 496
    .line 497
    if-eqz p0, :cond_9

    .line 498
    .line 499
    new-instance p0, Ljey;

    .line 500
    .line 501
    sget-object v0, Ljez;->c:Ljez;

    .line 502
    .line 503
    invoke-direct {p0, v0, p1}, Ljey;-><init>(Ljez;Ljava/lang/Throwable;)V

    .line 504
    .line 505
    .line 506
    move-object p1, p0

    .line 507
    :cond_9
    invoke-static {p1}, Lorm;->k(Ljava/lang/Throwable;)Lorm;

    .line 508
    .line 509
    .line 510
    move-result-object p0

    .line 511
    :goto_2
    return-object p0

    .line 512
    nop

    .line 513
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
