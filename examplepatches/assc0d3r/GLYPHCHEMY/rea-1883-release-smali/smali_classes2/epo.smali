.class public final synthetic Lepo;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lyah;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;

.field public final synthetic b:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;I)V
    .locals 0

    .line 14
    iput p3, p0, Lepo;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lepo;->b:Ljava/lang/Object;

    iput-object p2, p0, Lepo;->a:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V
    .locals 0

    .line 13
    iput p3, p0, Lepo;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lepo;->a:Ljava/lang/Object;

    iput-object p2, p0, Lepo;->b:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Lukc;I)V
    .locals 0

    .line 1
    iput p2, p0, Lepo;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    const-string p2, "dynamic_art"

    .line 7
    .line 8
    iput-object p2, p0, Lepo;->a:Ljava/lang/Object;

    .line 9
    .line 10
    iput-object p1, p0, Lepo;->b:Ljava/lang/Object;

    .line 11
    .line 12
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)Lycb;
    .locals 12

    .line 1
    iget v0, p0, Lepo;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const/4 v2, 0x3

    .line 5
    const/4 v3, 0x0

    .line 6
    const/4 v4, 0x2

    .line 7
    const/4 v5, 0x1

    .line 8
    packed-switch v0, :pswitch_data_0

    .line 9
    .line 10
    .line 11
    check-cast p1, Ljava/lang/Integer;

    .line 12
    .line 13
    invoke-virtual {p1}, Ljava/lang/Integer;->intValue()I

    .line 14
    .line 15
    .line 16
    move-result v0

    .line 17
    iget-object v1, p0, Lepo;->b:Ljava/lang/Object;

    .line 18
    .line 19
    check-cast v1, Liwa;

    .line 20
    .line 21
    iput v0, v1, Liwa;->j:I

    .line 22
    .line 23
    sget-object v0, Ljava/util/Locale;->ENGLISH:Ljava/util/Locale;

    .line 24
    .line 25
    new-array v2, v5, [Ljava/lang/Object;

    .line 26
    .line 27
    aput-object p1, v2, v3

    .line 28
    .line 29
    const-string p1, "proofreader.%s"

    .line 30
    .line 31
    invoke-static {v0, p1, v2}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 32
    .line 33
    .line 34
    move-result-object p1

    .line 35
    iput-object p1, v1, Liwa;->h:Ljava/lang/String;

    .line 36
    .line 37
    sget-object p1, Liwa;->a:Locc;

    .line 38
    .line 39
    const-string v0, "Proofreader version: %s"

    .line 40
    .line 41
    iget-object v2, v1, Liwa;->h:Ljava/lang/String;

    .line 42
    .line 43
    invoke-virtual {p1, v0, v2}, Locc;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 44
    .line 45
    .line 46
    iget-object p0, p0, Lepo;->a:Ljava/lang/Object;

    .line 47
    .line 48
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 49
    .line 50
    .line 51
    new-instance p1, Livw;

    .line 52
    .line 53
    check-cast p0, Laasx;

    .line 54
    .line 55
    invoke-direct {p1, p0, v4}, Livw;-><init>(Laasx;I)V

    .line 56
    .line 57
    .line 58
    sget-object p0, Liuz;->a:Lj$/time/Duration;

    .line 59
    .line 60
    iget-object v0, v1, Liwa;->l:Lycf;

    .line 61
    .line 62
    iget-object v1, v1, Liwa;->n:Landroid/content/Context;

    .line 63
    .line 64
    invoke-static {p1, v1, p0, v0}, Livd;->d(Liva;Landroid/content/Context;Lj$/time/Duration;Ljava/util/concurrent/ScheduledExecutorService;)Lycb;

    .line 65
    .line 66
    .line 67
    move-result-object p0

    .line 68
    return-object p0

    .line 69
    :pswitch_0
    move-object v10, p1

    .line 70
    check-cast v10, Ljava/lang/Throwable;

    .line 71
    .line 72
    sget-object p1, Liur;->a:Lxhg;

    .line 73
    .line 74
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 75
    .line 76
    .line 77
    move-result-object v4

    .line 78
    const-string v5, "Failed to process AiCore response."

    .line 79
    .line 80
    const-string v6, "com/google/android/apps/inputmethod/libs/ondevicegenai/AiCoreHandler"

    .line 81
    .line 82
    const-string v7, "processAiCoreResponse"

    .line 83
    .line 84
    const/16 v8, 0x222

    .line 85
    .line 86
    const-string v9, "AiCoreHandler.java"

    .line 87
    .line 88
    invoke-static/range {v4 .. v10}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 89
    .line 90
    .line 91
    iget-object p1, p0, Lepo;->a:Ljava/lang/Object;

    .line 92
    .line 93
    if-eqz p1, :cond_0

    .line 94
    .line 95
    invoke-interface {p1}, Lqib;->b()V

    .line 96
    .line 97
    .line 98
    :cond_0
    instance-of p1, v10, Lepg;

    .line 99
    .line 100
    sget-object v0, Liuz;->a:Lj$/time/Duration;

    .line 101
    .line 102
    if-eqz p1, :cond_1

    .line 103
    .line 104
    move-object v0, v10

    .line 105
    check-cast v0, Lepg;

    .line 106
    .line 107
    iget v0, v0, Lepg;->b:I

    .line 108
    .line 109
    sget-object v1, Liuz;->b:Lxaf;

    .line 110
    .line 111
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 112
    .line 113
    .line 114
    move-result-object v0

    .line 115
    invoke-virtual {v1, v0}, Lxaf;->contains(Ljava/lang/Object;)Z

    .line 116
    .line 117
    .line 118
    move-result v0

    .line 119
    if-nez v0, :cond_4

    .line 120
    .line 121
    goto :goto_0

    .line 122
    :cond_1
    instance-of v0, v10, Lzxv;

    .line 123
    .line 124
    if-eqz v0, :cond_2

    .line 125
    .line 126
    move-object v0, v10

    .line 127
    check-cast v0, Lzxv;

    .line 128
    .line 129
    sget-object v1, Liuz;->b:Lxaf;

    .line 130
    .line 131
    invoke-virtual {v0}, Lzxv;->a()I

    .line 132
    .line 133
    .line 134
    move-result v0

    .line 135
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 136
    .line 137
    .line 138
    move-result-object v0

    .line 139
    invoke-virtual {v1, v0}, Lxaf;->contains(Ljava/lang/Object;)Z

    .line 140
    .line 141
    .line 142
    move-result v0

    .line 143
    if-nez v0, :cond_4

    .line 144
    .line 145
    goto :goto_0

    .line 146
    :cond_2
    instance-of v0, v10, Ljava/util/concurrent/TimeoutException;

    .line 147
    .line 148
    if-nez v0, :cond_4

    .line 149
    .line 150
    :goto_0
    iget-object p0, p0, Lepo;->b:Ljava/lang/Object;

    .line 151
    .line 152
    move-object v0, p0

    .line 153
    check-cast v0, Liur;

    .line 154
    .line 155
    iget-object v0, v0, Liur;->c:Liuw;

    .line 156
    .line 157
    iget-object v0, v0, Liuw;->a:Livu;

    .line 158
    .line 159
    if-eqz v0, :cond_3

    .line 160
    .line 161
    invoke-virtual {v0}, Livu;->b()V

    .line 162
    .line 163
    .line 164
    :cond_3
    sget-object v0, Lnqi;->b:Lnqi;

    .line 165
    .line 166
    new-instance v1, Liup;

    .line 167
    .line 168
    invoke-direct {v1, p0, v3}, Liup;-><init>(Ljava/lang/Object;I)V

    .line 169
    .line 170
    .line 171
    invoke-interface {v0, v1}, Lycf;->execute(Ljava/lang/Runnable;)V

    .line 172
    .line 173
    .line 174
    :cond_4
    if-nez p1, :cond_8

    .line 175
    .line 176
    instance-of p0, v10, Lzxv;

    .line 177
    .line 178
    if-eqz p0, :cond_5

    .line 179
    .line 180
    check-cast v10, Lzxv;

    .line 181
    .line 182
    invoke-virtual {v10}, Lzxv;->a()I

    .line 183
    .line 184
    .line 185
    move-result p0

    .line 186
    goto :goto_1

    .line 187
    :cond_5
    instance-of p0, v10, Ljava/lang/IllegalStateException;

    .line 188
    .line 189
    if-eqz p0, :cond_6

    .line 190
    .line 191
    invoke-static {}, Lovv;->r()Lovt;

    .line 192
    .line 193
    .line 194
    move-result-object p0

    .line 195
    sget-object p1, Lovw;->n:Lovw;

    .line 196
    .line 197
    invoke-virtual {p0, p1}, Lovt;->c(Lovw;)V

    .line 198
    .line 199
    .line 200
    sget-object p1, Lovr;->c:Lovr;

    .line 201
    .line 202
    invoke-virtual {p0, p1}, Lovt;->b(Lovr;)V

    .line 203
    .line 204
    .line 205
    invoke-virtual {p0}, Lovt;->a()Lovv;

    .line 206
    .line 207
    .line 208
    move-result-object p0

    .line 209
    invoke-static {p0}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 210
    .line 211
    .line 212
    move-result-object p0

    .line 213
    invoke-static {p0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 214
    .line 215
    .line 216
    move-result-object p0

    .line 217
    return-object p0

    .line 218
    :cond_6
    instance-of p0, v10, Lfoa;

    .line 219
    .line 220
    if-eqz p0, :cond_7

    .line 221
    .line 222
    invoke-static {}, Lovv;->r()Lovt;

    .line 223
    .line 224
    .line 225
    move-result-object p0

    .line 226
    sget-object p1, Lovw;->t:Lovw;

    .line 227
    .line 228
    invoke-virtual {p0, p1}, Lovt;->c(Lovw;)V

    .line 229
    .line 230
    .line 231
    sget-object p1, Lovr;->c:Lovr;

    .line 232
    .line 233
    invoke-virtual {p0, p1}, Lovt;->b(Lovr;)V

    .line 234
    .line 235
    .line 236
    invoke-virtual {p0}, Lovt;->a()Lovv;

    .line 237
    .line 238
    .line 239
    move-result-object p0

    .line 240
    invoke-static {p0}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 241
    .line 242
    .line 243
    move-result-object p0

    .line 244
    invoke-static {p0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 245
    .line 246
    .line 247
    move-result-object p0

    .line 248
    return-object p0

    .line 249
    :cond_7
    invoke-static {v10}, Lxku;->ah(Ljava/lang/Throwable;)Lycb;

    .line 250
    .line 251
    .line 252
    move-result-object p0

    .line 253
    return-object p0

    .line 254
    :cond_8
    check-cast v10, Lepg;

    .line 255
    .line 256
    iget p0, v10, Lepg;->b:I

    .line 257
    .line 258
    :goto_1
    invoke-static {}, Lovv;->r()Lovt;

    .line 259
    .line 260
    .line 261
    move-result-object p1

    .line 262
    invoke-static {p0}, Liuz;->b(I)Lovw;

    .line 263
    .line 264
    .line 265
    move-result-object p0

    .line 266
    invoke-virtual {p1, p0}, Lovt;->c(Lovw;)V

    .line 267
    .line 268
    .line 269
    sget-object p0, Lovr;->c:Lovr;

    .line 270
    .line 271
    invoke-virtual {p1, p0}, Lovt;->b(Lovr;)V

    .line 272
    .line 273
    .line 274
    invoke-virtual {p1}, Lovt;->a()Lovv;

    .line 275
    .line 276
    .line 277
    move-result-object p0

    .line 278
    invoke-static {p0}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 279
    .line 280
    .line 281
    move-result-object p0

    .line 282
    invoke-static {p0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 283
    .line 284
    .line 285
    move-result-object p0

    .line 286
    return-object p0

    .line 287
    :pswitch_1
    iget-object v0, p0, Lepo;->b:Ljava/lang/Object;

    .line 288
    .line 289
    check-cast v0, Lipb;

    .line 290
    .line 291
    iget-object v0, v0, Lipb;->h:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 292
    .line 293
    check-cast p1, Ljava/lang/String;

    .line 294
    .line 295
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 296
    .line 297
    .line 298
    move-result v0

    .line 299
    if-nez v0, :cond_9

    .line 300
    .line 301
    if-eqz p1, :cond_9

    .line 302
    .line 303
    iget-object p0, p0, Lepo;->a:Ljava/lang/Object;

    .line 304
    .line 305
    invoke-interface {p0, p1}, Lipc;->f(Ljava/lang/String;)Z

    .line 306
    .line 307
    .line 308
    move-result v0

    .line 309
    if-eqz v0, :cond_9

    .line 310
    .line 311
    invoke-interface {p0, p1}, Lipc;->a(Ljava/lang/String;)Lycb;

    .line 312
    .line 313
    .line 314
    move-result-object p0

    .line 315
    invoke-static {p0}, Lorm;->i(Lycb;)Lorm;

    .line 316
    .line 317
    .line 318
    move-result-object p0

    .line 319
    const-class v0, Ljava/lang/Throwable;

    .line 320
    .line 321
    invoke-virtual {p0, v0, p1}, Lorm;->a(Ljava/lang/Class;Ljava/lang/Object;)Lorm;

    .line 322
    .line 323
    .line 324
    move-result-object p0

    .line 325
    return-object p0

    .line 326
    :cond_9
    invoke-static {p1}, Lorm;->l(Ljava/lang/Object;)Lorm;

    .line 327
    .line 328
    .line 329
    move-result-object p0

    .line 330
    return-object p0

    .line 331
    :pswitch_2
    check-cast p1, Lpho;

    .line 332
    .line 333
    if-nez p1, :cond_a

    .line 334
    .line 335
    invoke-static {v1}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 336
    .line 337
    .line 338
    move-result-object p0

    .line 339
    return-object p0

    .line 340
    :cond_a
    iget-object v0, p0, Lepo;->a:Ljava/lang/Object;

    .line 341
    .line 342
    iget-object p0, p0, Lepo;->b:Ljava/lang/Object;

    .line 343
    .line 344
    invoke-interface {p1}, Lpho;->g()Lcom/google/android/libraries/inputmethod/metadata/ImeDef;

    .line 345
    .line 346
    .line 347
    move-result-object v1

    .line 348
    check-cast p0, Landroid/content/Context;

    .line 349
    .line 350
    invoke-static {p0, v1}, Lfhf;->bm(Landroid/content/Context;Lcom/google/android/libraries/inputmethod/metadata/ImeDef;)I

    .line 351
    .line 352
    .line 353
    move-result p0

    .line 354
    invoke-interface {p1}, Lpho;->i()Lskw;

    .line 355
    .line 356
    .line 357
    move-result-object v1

    .line 358
    invoke-interface {p1}, Lpho;->q()Ljava/lang/String;

    .line 359
    .line 360
    .line 361
    move-result-object p1

    .line 362
    new-array v2, v5, [Ltuh;

    .line 363
    .line 364
    invoke-static {p0}, Ltuq;->g(I)Ltuh;

    .line 365
    .line 366
    .line 367
    move-result-object p0

    .line 368
    aput-object p0, v2, v3

    .line 369
    .line 370
    invoke-interface {v0, v1, p1, v2}, Lphq;->i(Lskw;Ljava/lang/String;[Ltuh;)Lycb;

    .line 371
    .line 372
    .line 373
    move-result-object p0

    .line 374
    return-object p0

    .line 375
    :pswitch_3
    iget-object v0, p0, Lepo;->b:Ljava/lang/Object;

    .line 376
    .line 377
    check-cast v0, Liaq;

    .line 378
    .line 379
    iget-object v0, v0, Liaq;->ac:Lhzh;

    .line 380
    .line 381
    check-cast p1, Lrco;

    .line 382
    .line 383
    iget-object p0, p0, Lepo;->a:Ljava/lang/Object;

    .line 384
    .line 385
    check-cast p0, Lxaf;

    .line 386
    .line 387
    invoke-virtual {v0, p1, p0}, Lhzh;->f(Lrco;Lxaf;)Lycb;

    .line 388
    .line 389
    .line 390
    move-result-object p0

    .line 391
    return-object p0

    .line 392
    :pswitch_4
    check-cast p1, Ljava/lang/Boolean;

    .line 393
    .line 394
    sget-object v0, Lhit;->a:Lxhg;

    .line 395
    .line 396
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 397
    .line 398
    .line 399
    move-result-object v0

    .line 400
    check-cast v0, Lxhd;

    .line 401
    .line 402
    const-string v1, "com/google/android/apps/inputmethod/libs/handwriting/superpacks/HandwritingOnlineSuperpacks"

    .line 403
    .line 404
    const-string v2, "syncInternal"

    .line 405
    .line 406
    const/16 v3, 0xc9

    .line 407
    .line 408
    const-string v4, "HandwritingOnlineSuperpacks.java"

    .line 409
    .line 410
    invoke-interface {v0, v1, v2, v3, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 411
    .line 412
    .line 413
    move-result-object v0

    .line 414
    check-cast v0, Lxhd;

    .line 415
    .line 416
    iget-object v1, p0, Lepo;->a:Ljava/lang/Object;

    .line 417
    .line 418
    const-string v2, "syncInternal(): used %s to update cache, success=%s"

    .line 419
    .line 420
    invoke-interface {v0, v2, v1, p1}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 421
    .line 422
    .line 423
    iget-object p0, p0, Lepo;->b:Ljava/lang/Object;

    .line 424
    .line 425
    move-object p1, p0

    .line 426
    check-cast p1, Lhit;

    .line 427
    .line 428
    iget-object v0, p1, Lhit;->f:Lhin;

    .line 429
    .line 430
    iget-object v1, p1, Lhit;->i:Lfza;

    .line 431
    .line 432
    new-instance v2, Lhiu;

    .line 433
    .line 434
    invoke-interface {v1}, Lfza;->a()Lfyq;

    .line 435
    .line 436
    .line 437
    move-result-object v3

    .line 438
    iget-object v4, p1, Lhit;->d:Ljava/util/function/Supplier;

    .line 439
    .line 440
    invoke-direct {v2, p1, v0, v3, v4}, Lhiu;-><init>(Lhit;Lhin;Lfyq;Ljava/util/function/Supplier;)V

    .line 441
    .line 442
    .line 443
    sget-object p1, Lukc;->a:Lukc;

    .line 444
    .line 445
    new-instance p1, Labyt;

    .line 446
    .line 447
    invoke-direct {p1}, Ljava/lang/Object;-><init>()V

    .line 448
    .line 449
    .line 450
    const-string v0, "useForeground"

    .line 451
    .line 452
    sget-object v3, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 453
    .line 454
    invoke-virtual {p1, v0, v3}, Labyt;->h(Ljava/lang/String;Ljava/lang/Object;)V

    .line 455
    .line 456
    .line 457
    invoke-virtual {p1}, Labyt;->e()Lukc;

    .line 458
    .line 459
    .line 460
    move-result-object p1

    .line 461
    check-cast p0, Lhix;

    .line 462
    .line 463
    iget-object p0, p0, Lhix;->j:Ljava/lang/String;

    .line 464
    .line 465
    invoke-interface {v1, p0, v2, p1}, Lfza;->l(Ljava/lang/String;Luhx;Lukc;)Lycb;

    .line 466
    .line 467
    .line 468
    move-result-object p0

    .line 469
    return-object p0

    .line 470
    :pswitch_5
    check-cast p1, Ljava/io/File;

    .line 471
    .line 472
    if-eqz p1, :cond_b

    .line 473
    .line 474
    invoke-static {p1}, Lorm;->l(Ljava/lang/Object;)Lorm;

    .line 475
    .line 476
    .line 477
    move-result-object p0

    .line 478
    return-object p0

    .line 479
    :cond_b
    iget-object p1, p0, Lepo;->a:Ljava/lang/Object;

    .line 480
    .line 481
    iget-object p0, p0, Lepo;->b:Ljava/lang/Object;

    .line 482
    .line 483
    check-cast p0, Lmmr;

    .line 484
    .line 485
    iget-object v1, p0, Lmmr;->a:Ljava/lang/Object;

    .line 486
    .line 487
    move-object v0, v1

    .line 488
    check-cast v0, Landroid/content/Context;

    .line 489
    .line 490
    invoke-static {v0}, Lowi;->b(Landroid/content/Context;)Lduw;

    .line 491
    .line 492
    .line 493
    move-result-object v0

    .line 494
    move-object v3, p1

    .line 495
    check-cast v3, Lozf;

    .line 496
    .line 497
    iget-object v4, v3, Lozf;->t:Ljava/lang/Object;

    .line 498
    .line 499
    invoke-virtual {v0, v4}, Lduw;->d(Ljava/lang/Object;)Ldut;

    .line 500
    .line 501
    .line 502
    move-result-object v0

    .line 503
    iget-boolean v3, v3, Lozf;->w:Z

    .line 504
    .line 505
    invoke-virtual {v0, v3}, Lefu;->E(Z)Lefu;

    .line 506
    .line 507
    .line 508
    move-result-object v0

    .line 509
    check-cast v0, Ldut;

    .line 510
    .line 511
    new-instance v3, Ldvl;

    .line 512
    .line 513
    invoke-direct {v3}, Lxzq;-><init>()V

    .line 514
    .line 515
    .line 516
    iget-object p0, p0, Lmmr;->d:Ljava/lang/Object;

    .line 517
    .line 518
    :try_start_0
    invoke-virtual {v0, v3}, Ldut;->a(Legb;)Ldut;

    .line 519
    .line 520
    .line 521
    move-result-object v0

    .line 522
    invoke-virtual {v0}, Ldut;->s()Lega;

    .line 523
    .line 524
    .line 525
    move-result-object v0

    .line 526
    monitor-enter v3
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_0

    .line 527
    :try_start_1
    iput-object v0, v3, Ldvl;->a:Lega;

    .line 528
    .line 529
    monitor-exit v3
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 530
    :try_start_2
    invoke-virtual {v3}, Lxzq;->isCancelled()Z

    .line 531
    .line 532
    .line 533
    move-result v4

    .line 534
    if-eqz v4, :cond_c

    .line 535
    .line 536
    invoke-virtual {v3}, Lxzq;->p()Z

    .line 537
    .line 538
    .line 539
    move-result v4

    .line 540
    invoke-virtual {v0, v4}, Lega;->cancel(Z)Z
    :try_end_2
    .catch Ljava/lang/RuntimeException; {:try_start_2 .. :try_end_2} :catch_0

    .line 541
    .line 542
    .line 543
    goto :goto_3

    .line 544
    :goto_2
    :try_start_3
    monitor-exit v3
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 545
    :try_start_4
    throw v0
    :try_end_4
    .catch Ljava/lang/RuntimeException; {:try_start_4 .. :try_end_4} :catch_0

    .line 546
    :catchall_0
    move-exception v0

    .line 547
    goto :goto_2

    .line 548
    :catch_0
    move-exception v0

    .line 549
    invoke-virtual {v3, v0}, Lxzq;->o(Ljava/lang/Throwable;)Z

    .line 550
    .line 551
    .line 552
    :cond_c
    :goto_3
    new-instance v0, Lxfu;

    .line 553
    .line 554
    invoke-direct {v0, v5}, Lxfu;-><init>(I)V

    .line 555
    .line 556
    .line 557
    sget-object v4, Lehc;->b:Ljava/util/concurrent/Executor;

    .line 558
    .line 559
    invoke-static {v3, v0, v4}, Lyab;->f(Lycb;Lwqz;Ljava/util/concurrent/Executor;)Lycb;

    .line 560
    .line 561
    .line 562
    move-result-object v0

    .line 563
    invoke-static {v0}, Lorm;->i(Lycb;)Lorm;

    .line 564
    .line 565
    .line 566
    move-result-object v0

    .line 567
    new-instance v3, Lfnv;

    .line 568
    .line 569
    invoke-direct {v3, p1, v1, v2}, Lfnv;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 570
    .line 571
    .line 572
    invoke-virtual {v0, v3, p0}, Lorm;->s(Lwqz;Ljava/util/concurrent/Executor;)Lorm;

    .line 573
    .line 574
    .line 575
    move-result-object p0

    .line 576
    return-object p0

    .line 577
    :pswitch_6
    check-cast p1, Ljava/io/File;

    .line 578
    .line 579
    iget-object v0, p0, Lepo;->a:Ljava/lang/Object;

    .line 580
    .line 581
    new-instance v1, Lftq;

    .line 582
    .line 583
    iget-object p0, p0, Lepo;->b:Ljava/lang/Object;

    .line 584
    .line 585
    invoke-direct {v1, p0, v0, p1, v4}, Lftq;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 586
    .line 587
    .line 588
    check-cast p0, Lmmr;

    .line 589
    .line 590
    iget-object p0, p0, Lmmr;->d:Ljava/lang/Object;

    .line 591
    .line 592
    invoke-static {v1, p0}, Lorm;->n(Ljava/util/concurrent/Callable;Ljava/util/concurrent/Executor;)Lorm;

    .line 593
    .line 594
    .line 595
    move-result-object p0

    .line 596
    return-object p0

    .line 597
    :pswitch_7
    check-cast p1, Lsft;

    .line 598
    .line 599
    sget-object v0, Lggt;->a:Lxhg;

    .line 600
    .line 601
    const-string v0, "PiiSuggestionTooltipCounter.java"

    .line 602
    .line 603
    if-eqz p1, :cond_e

    .line 604
    .line 605
    invoke-virtual {p1}, Lsft;->b()I

    .line 606
    .line 607
    .line 608
    move-result v1

    .line 609
    int-to-long v1, v1

    .line 610
    sget-object v3, Lggt;->b:Lomh;

    .line 611
    .line 612
    invoke-interface {v3}, Lomh;->g()Ljava/lang/Object;

    .line 613
    .line 614
    .line 615
    move-result-object v4

    .line 616
    check-cast v4, Ljava/lang/Long;

    .line 617
    .line 618
    invoke-virtual {v4}, Ljava/lang/Long;->longValue()J

    .line 619
    .line 620
    .line 621
    move-result-wide v4

    .line 622
    cmp-long v1, v1, v4

    .line 623
    .line 624
    if-gez v1, :cond_d

    .line 625
    .line 626
    invoke-virtual {p1}, Lsft;->f()Lj$/time/Instant;

    .line 627
    .line 628
    .line 629
    move-result-object v1

    .line 630
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 631
    .line 632
    .line 633
    move-result-object v2

    .line 634
    sget-object v4, Lggt;->c:Lomh;

    .line 635
    .line 636
    invoke-interface {v4}, Lomh;->g()Ljava/lang/Object;

    .line 637
    .line 638
    .line 639
    move-result-object v4

    .line 640
    check-cast v4, Ljava/lang/Long;

    .line 641
    .line 642
    invoke-virtual {v4}, Ljava/lang/Long;->longValue()J

    .line 643
    .line 644
    .line 645
    move-result-wide v4

    .line 646
    invoke-virtual {v2, v4, v5}, Lj$/time/Instant;->minusSeconds(J)Lj$/time/Instant;

    .line 647
    .line 648
    .line 649
    move-result-object v2

    .line 650
    invoke-virtual {v1, v2}, Lj$/time/Instant;->isBefore(Lj$/time/Instant;)Z

    .line 651
    .line 652
    .line 653
    move-result v1

    .line 654
    if-nez v1, :cond_e

    .line 655
    .line 656
    :cond_d
    sget-object p0, Lggt;->a:Lxhg;

    .line 657
    .line 658
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 659
    .line 660
    .line 661
    move-result-object p0

    .line 662
    check-cast p0, Lxhd;

    .line 663
    .line 664
    const-string v1, "com/google/android/apps/inputmethod/libs/deviceintelligence/impl/PiiSuggestionTooltipCounter"

    .line 665
    .line 666
    const-string v2, "onPiiChipsShown"

    .line 667
    .line 668
    const/16 v4, 0x3d

    .line 669
    .line 670
    invoke-interface {p0, v1, v2, v4, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 671
    .line 672
    .line 673
    move-result-object p0

    .line 674
    check-cast p0, Lxhd;

    .line 675
    .line 676
    invoke-interface {v3}, Lomh;->g()Ljava/lang/Object;

    .line 677
    .line 678
    .line 679
    move-result-object v0

    .line 680
    const-string v1, "Should not show tooltip. history = %s, showCountLimit = %d"

    .line 681
    .line 682
    invoke-interface {p0, v1, p1, v0}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 683
    .line 684
    .line 685
    sget-object p0, Lybx;->a:Lycb;

    .line 686
    .line 687
    return-object p0

    .line 688
    :cond_e
    iget-object v1, p0, Lepo;->b:Ljava/lang/Object;

    .line 689
    .line 690
    sget-object v2, Lggt;->a:Lxhg;

    .line 691
    .line 692
    invoke-virtual {v2}, Lxgw;->b()Lxhu;

    .line 693
    .line 694
    .line 695
    move-result-object v2

    .line 696
    check-cast v2, Lxhd;

    .line 697
    .line 698
    const-string v3, "com/google/android/apps/inputmethod/libs/deviceintelligence/impl/PiiSuggestionTooltipCounter"

    .line 699
    .line 700
    const-string v4, "onPiiChipsShown"

    .line 701
    .line 702
    const/16 v5, 0x37

    .line 703
    .line 704
    invoke-interface {v2, v3, v4, v5, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 705
    .line 706
    .line 707
    move-result-object v0

    .line 708
    check-cast v0, Lxhd;

    .line 709
    .line 710
    sget-object v2, Lggt;->b:Lomh;

    .line 711
    .line 712
    invoke-interface {v2}, Lomh;->g()Ljava/lang/Object;

    .line 713
    .line 714
    .line 715
    move-result-object v2

    .line 716
    const-string v3, "Should show tooltip. history = %s, showCountLimit = %d"

    .line 717
    .line 718
    invoke-interface {v0, v3, p1, v2}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 719
    .line 720
    .line 721
    check-cast v1, Lacjv;

    .line 722
    .line 723
    iget-object p1, v1, Lacjv;->a:Ljava/lang/Object;

    .line 724
    .line 725
    check-cast p1, Lrbk;

    .line 726
    .line 727
    invoke-static {p1}, Lgha;->a(Lrbk;)Landroid/view/View;

    .line 728
    .line 729
    .line 730
    move-result-object p1

    .line 731
    if-nez p1, :cond_f

    .line 732
    .line 733
    sget-object p1, Lgha;->d:Lxhg;

    .line 734
    .line 735
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 736
    .line 737
    .line 738
    move-result-object p1

    .line 739
    check-cast p1, Lxhd;

    .line 740
    .line 741
    const-string v0, "com/google/android/apps/inputmethod/libs/deviceintelligence/impl/SuggestionViewEduMiniDialogManager"

    .line 742
    .line 743
    const-string v1, "showPiiSuggestionTooltip"

    .line 744
    .line 745
    const/16 v2, 0xcf

    .line 746
    .line 747
    const-string v3, "SuggestionViewEduMiniDialogManager.java"

    .line 748
    .line 749
    invoke-interface {p1, v0, v1, v2, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 750
    .line 751
    .line 752
    move-result-object p1

    .line 753
    check-cast p1, Lxhd;

    .line 754
    .line 755
    const-string v0, "suggestionHolderView not found"

    .line 756
    .line 757
    invoke-interface {p1, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 758
    .line 759
    .line 760
    goto :goto_4

    .line 761
    :cond_f
    const-string v0, "SUGGESTION_VIEW_PII_SUGGESTION_TOOLTIP"

    .line 762
    .line 763
    const v1, 0x7f080402

    .line 764
    .line 765
    .line 766
    const v2, 0x7f1410b5

    .line 767
    .line 768
    .line 769
    invoke-static {p1, v0, v1, v2}, Lgha;->b(Landroid/view/View;Ljava/lang/String;II)Loyq;

    .line 770
    .line 771
    .line 772
    move-result-object p1

    .line 773
    invoke-virtual {p1}, Loyq;->a()Loyz;

    .line 774
    .line 775
    .line 776
    move-result-object p1

    .line 777
    invoke-static {p1}, Loyi;->a(Loyz;)V

    .line 778
    .line 779
    .line 780
    :goto_4
    iget-object p0, p0, Lepo;->a:Ljava/lang/Object;

    .line 781
    .line 782
    check-cast p0, Lsgf;

    .line 783
    .line 784
    const-string p1, "PII_SUGGESTION_TOOLTIP_SHOWN"

    .line 785
    .line 786
    invoke-virtual {p0, p1}, Lsgf;->c(Ljava/lang/String;)Lycb;

    .line 787
    .line 788
    .line 789
    move-result-object p0

    .line 790
    return-object p0

    .line 791
    :pswitch_8
    check-cast p1, Ljava/lang/Integer;

    .line 792
    .line 793
    invoke-virtual {p1}, Ljava/lang/Integer;->intValue()I

    .line 794
    .line 795
    .line 796
    move-result v0

    .line 797
    if-gez v0, :cond_10

    .line 798
    .line 799
    new-instance p0, Lgel;

    .line 800
    .line 801
    const-string p1, "delight_apps"

    .line 802
    .line 803
    invoke-direct {p0, p1}, Lgel;-><init>(Ljava/lang/String;)V

    .line 804
    .line 805
    .line 806
    invoke-static {p0}, Lxku;->ah(Ljava/lang/Throwable;)Lycb;

    .line 807
    .line 808
    .line 809
    move-result-object p0

    .line 810
    return-object p0

    .line 811
    :cond_10
    iget-object v0, p0, Lepo;->a:Ljava/lang/Object;

    .line 812
    .line 813
    iget-object p0, p0, Lepo;->b:Ljava/lang/Object;

    .line 814
    .line 815
    sget-object v1, Lgep;->a:Lxin;

    .line 816
    .line 817
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 818
    .line 819
    .line 820
    move-result-object v1

    .line 821
    check-cast v1, Lxij;

    .line 822
    .line 823
    const-string v2, "com/google/android/apps/inputmethod/libs/delight5/superpacks/SuperDelightAppsSuperpacksManager"

    .line 824
    .line 825
    const-string v3, "syncAppSpecificLanguageModels"

    .line 826
    .line 827
    const/16 v4, 0x8a

    .line 828
    .line 829
    const-string v5, "SuperDelightAppsSuperpacksManager.java"

    .line 830
    .line 831
    invoke-interface {v1, v2, v3, v4, v5}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 832
    .line 833
    .line 834
    move-result-object v1

    .line 835
    check-cast v1, Lxij;

    .line 836
    .line 837
    const-string v2, "SuperDelightManager#syncOverridesLanguageModels(%s): Syncing for version %d"

    .line 838
    .line 839
    const-string v3, "delight_apps"

    .line 840
    .line 841
    invoke-interface {v1, v2, v3, p1}, Lxij;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 842
    .line 843
    .line 844
    new-instance p1, Lgeo;

    .line 845
    .line 846
    invoke-direct {p1}, Ljava/lang/Object;-><init>()V

    .line 847
    .line 848
    .line 849
    check-cast p0, Lgep;

    .line 850
    .line 851
    iget-object p0, p0, Lgep;->b:Lfza;

    .line 852
    .line 853
    check-cast v0, Lukc;

    .line 854
    .line 855
    const-string v1, "delight_apps"

    .line 856
    .line 857
    invoke-interface {p0, v1, p1, v0}, Lfza;->l(Ljava/lang/String;Luhx;Lukc;)Lycb;

    .line 858
    .line 859
    .line 860
    move-result-object p0

    .line 861
    return-object p0

    .line 862
    :pswitch_9
    check-cast p1, Lfza;

    .line 863
    .line 864
    iget-object v0, p0, Lepo;->a:Ljava/lang/Object;

    .line 865
    .line 866
    iget-object p0, p0, Lepo;->b:Ljava/lang/Object;

    .line 867
    .line 868
    check-cast p0, Ljava/lang/String;

    .line 869
    .line 870
    invoke-interface {p1, p0, v0}, Lfza;->e(Ljava/lang/String;Ljava/util/Collection;)Lycb;

    .line 871
    .line 872
    .line 873
    move-result-object p0

    .line 874
    return-object p0

    .line 875
    :pswitch_a
    check-cast p1, Lfza;

    .line 876
    .line 877
    iget-object v0, p0, Lepo;->b:Ljava/lang/Object;

    .line 878
    .line 879
    iget-object p0, p0, Lepo;->a:Ljava/lang/Object;

    .line 880
    .line 881
    check-cast p0, Ljava/lang/String;

    .line 882
    .line 883
    check-cast v0, Lukc;

    .line 884
    .line 885
    invoke-interface {p1, p0, v0}, Lfza;->k(Ljava/lang/String;Lukc;)Lycb;

    .line 886
    .line 887
    .line 888
    move-result-object p0

    .line 889
    return-object p0

    .line 890
    :pswitch_b
    check-cast p1, Ljava/io/File;

    .line 891
    .line 892
    iget-object v0, p0, Lepo;->a:Ljava/lang/Object;

    .line 893
    .line 894
    iget-object p0, p0, Lepo;->b:Ljava/lang/Object;

    .line 895
    .line 896
    check-cast v0, Lulo;

    .line 897
    .line 898
    invoke-interface {p0, v0, v1, p1}, Lulk;->c(Lulo;Luli;Ljava/io/File;)Lycb;

    .line 899
    .line 900
    .line 901
    move-result-object p0

    .line 902
    return-object p0

    .line 903
    :pswitch_c
    check-cast p1, Ltwi;

    .line 904
    .line 905
    sget-object p1, Lgaf;->a:Lxhg;

    .line 906
    .line 907
    iget-object p1, p0, Lepo;->a:Ljava/lang/Object;

    .line 908
    .line 909
    check-cast p1, Lfzt;

    .line 910
    .line 911
    iget-object p1, p1, Lfzt;->a:Ljava/lang/String;

    .line 912
    .line 913
    iget-object p0, p0, Lepo;->b:Ljava/lang/Object;

    .line 914
    .line 915
    check-cast p0, Lfzq;

    .line 916
    .line 917
    invoke-virtual {p0, p1}, Lfzq;->f(Ljava/lang/String;)Lycb;

    .line 918
    .line 919
    .line 920
    move-result-object p0

    .line 921
    return-object p0

    .line 922
    :pswitch_d
    check-cast p1, Ljava/lang/Throwable;

    .line 923
    .line 924
    sget-object p1, Lfxk;->a:Lxhg;

    .line 925
    .line 926
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 927
    .line 928
    .line 929
    move-result-object p1

    .line 930
    check-cast p1, Lxhd;

    .line 931
    .line 932
    const-string v0, "com/google/android/apps/inputmethod/libs/crank/conceptpredictor/ConceptPredictorEngineLoader"

    .line 933
    .line 934
    const-string v1, "loadCrankEngine"

    .line 935
    .line 936
    const/16 v2, 0xb5

    .line 937
    .line 938
    const-string v3, "ConceptPredictorEngineLoader.java"

    .line 939
    .line 940
    invoke-interface {p1, v0, v1, v2, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 941
    .line 942
    .line 943
    move-result-object p1

    .line 944
    check-cast p1, Lxhd;

    .line 945
    .line 946
    const-string v0, "cannot get the emoji data"

    .line 947
    .line 948
    invoke-interface {p1, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 949
    .line 950
    .line 951
    iget-object p1, p0, Lepo;->a:Ljava/lang/Object;

    .line 952
    .line 953
    iget-object p0, p0, Lepo;->b:Ljava/lang/Object;

    .line 954
    .line 955
    sget-object v0, Lxej;->a:Lxej;

    .line 956
    .line 957
    check-cast p0, Lfxk;

    .line 958
    .line 959
    check-cast p1, Lfxm;

    .line 960
    .line 961
    invoke-virtual {p0, p1, v0}, Lfxk;->b(Lfxm;Ljava/util/Set;)Lycb;

    .line 962
    .line 963
    .line 964
    move-result-object p0

    .line 965
    return-object p0

    .line 966
    :pswitch_e
    check-cast p1, Ljava/util/Set;

    .line 967
    .line 968
    iget-object v0, p0, Lepo;->a:Ljava/lang/Object;

    .line 969
    .line 970
    iget-object p0, p0, Lepo;->b:Ljava/lang/Object;

    .line 971
    .line 972
    check-cast p0, Lfxk;

    .line 973
    .line 974
    check-cast v0, Lfxm;

    .line 975
    .line 976
    invoke-virtual {p0, v0, p1}, Lfxk;->b(Lfxm;Ljava/util/Set;)Lycb;

    .line 977
    .line 978
    .line 979
    move-result-object p0

    .line 980
    return-object p0

    .line 981
    :pswitch_f
    check-cast p1, Luhz;

    .line 982
    .line 983
    iget-object p1, p0, Lepo;->b:Ljava/lang/Object;

    .line 984
    .line 985
    check-cast p1, Lfph;

    .line 986
    .line 987
    iget-object p1, p1, Lfph;->b:Lfza;

    .line 988
    .line 989
    new-instance v0, Ljzo;

    .line 990
    .line 991
    invoke-direct {v0, v5}, Ljzo;-><init>(I)V

    .line 992
    .line 993
    .line 994
    iget-object p0, p0, Lepo;->a:Ljava/lang/Object;

    .line 995
    .line 996
    check-cast p0, Lukc;

    .line 997
    .line 998
    const-string v1, "bad_word"

    .line 999
    .line 1000
    invoke-interface {p1, v1, v0, p0}, Lfza;->l(Ljava/lang/String;Luhx;Lukc;)Lycb;

    .line 1001
    .line 1002
    .line 1003
    move-result-object p0

    .line 1004
    return-object p0

    .line 1005
    :pswitch_10
    check-cast p1, Ljava/lang/IllegalStateException;

    .line 1006
    .line 1007
    sget-object v0, Lfkd;->a:Lxhg;

    .line 1008
    .line 1009
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 1010
    .line 1011
    .line 1012
    move-result-object v0

    .line 1013
    check-cast v0, Lxhd;

    .line 1014
    .line 1015
    invoke-interface {v0, p1}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 1016
    .line 1017
    .line 1018
    move-result-object p1

    .line 1019
    check-cast p1, Lxhd;

    .line 1020
    .line 1021
    const-string v0, "com/google/android/apps/inputmethod/libs/agenticdictation/lite/JetsonLiteHandler"

    .line 1022
    .line 1023
    const-string v1, "ensureJetsonLiteV1Handler"

    .line 1024
    .line 1025
    const/16 v2, 0xd3

    .line 1026
    .line 1027
    const-string v3, "JetsonLiteHandler.java"

    .line 1028
    .line 1029
    invoke-interface {p1, v0, v1, v2, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1030
    .line 1031
    .line 1032
    move-result-object p1

    .line 1033
    check-cast p1, Lxhd;

    .line 1034
    .line 1035
    const-string v0, "[Lite] Failed to get stable fast feature. Falling back to regenerative."

    .line 1036
    .line 1037
    invoke-interface {p1, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 1038
    .line 1039
    .line 1040
    iget-object p0, p0, Lepo;->b:Ljava/lang/Object;

    .line 1041
    .line 1042
    const/16 p1, 0x27c

    .line 1043
    .line 1044
    invoke-static {p0, p1}, Lfkd;->g(Lepa;I)Lycb;

    .line 1045
    .line 1046
    .line 1047
    move-result-object p0

    .line 1048
    return-object p0

    .line 1049
    :pswitch_11
    check-cast p1, Ljava/lang/Boolean;

    .line 1050
    .line 1051
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 1052
    .line 1053
    .line 1054
    move-result p1

    .line 1055
    if-eqz p1, :cond_11

    .line 1056
    .line 1057
    sget-object p0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 1058
    .line 1059
    invoke-static {p0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 1060
    .line 1061
    .line 1062
    move-result-object p0

    .line 1063
    return-object p0

    .line 1064
    :cond_11
    iget-object p1, p0, Lepo;->b:Ljava/lang/Object;

    .line 1065
    .line 1066
    move-object v0, p1

    .line 1067
    check-cast v0, Lffr;

    .line 1068
    .line 1069
    iget-object v1, v0, Lffr;->H:Lffh;

    .line 1070
    .line 1071
    invoke-virtual {v1}, Lffh;->c()Z

    .line 1072
    .line 1073
    .line 1074
    move-result v1

    .line 1075
    if-eqz v1, :cond_12

    .line 1076
    .line 1077
    sget-object p0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 1078
    .line 1079
    invoke-static {p0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 1080
    .line 1081
    .line 1082
    move-result-object p0

    .line 1083
    return-object p0

    .line 1084
    :cond_12
    iget-object p0, p0, Lepo;->a:Ljava/lang/Object;

    .line 1085
    .line 1086
    iget-object v0, v0, Lffr;->M:Lsgf;

    .line 1087
    .line 1088
    const-string v1, "signboard_prompted"

    .line 1089
    .line 1090
    invoke-virtual {v0, v1}, Lsgf;->b(Ljava/lang/String;)Lycb;

    .line 1091
    .line 1092
    .line 1093
    move-result-object v0

    .line 1094
    invoke-static {v0}, Lybv;->v(Lycb;)Lybv;

    .line 1095
    .line 1096
    .line 1097
    move-result-object v0

    .line 1098
    new-instance v1, Lepm;

    .line 1099
    .line 1100
    const/4 v2, 0x6

    .line 1101
    invoke-direct {v1, p1, v2}, Lepm;-><init>(Ljava/lang/Object;I)V

    .line 1102
    .line 1103
    .line 1104
    invoke-virtual {v0, v1, p0}, Lybv;->x(Lyah;Ljava/util/concurrent/Executor;)Lybv;

    .line 1105
    .line 1106
    .line 1107
    move-result-object p0

    .line 1108
    return-object p0

    .line 1109
    :pswitch_12
    check-cast p1, Ljava/lang/Integer;

    .line 1110
    .line 1111
    invoke-virtual {p1}, Ljava/lang/Integer;->intValue()I

    .line 1112
    .line 1113
    .line 1114
    move-result v0

    .line 1115
    iget-object v7, p0, Lepo;->a:Ljava/lang/Object;

    .line 1116
    .line 1117
    iget-object v8, p0, Lepo;->b:Ljava/lang/Object;

    .line 1118
    .line 1119
    if-eqz v0, :cond_15

    .line 1120
    .line 1121
    if-eq v0, v5, :cond_14

    .line 1122
    .line 1123
    if-eq v0, v4, :cond_14

    .line 1124
    .line 1125
    if-eq v0, v2, :cond_13

    .line 1126
    .line 1127
    const-string p0, "Unexpected feature status: "

    .line 1128
    .line 1129
    invoke-static {p1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 1130
    .line 1131
    .line 1132
    move-result-object p1

    .line 1133
    new-instance v0, Lepg;

    .line 1134
    .line 1135
    invoke-virtual {p0, p1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 1136
    .line 1137
    .line 1138
    move-result-object v3

    .line 1139
    const/4 v4, 0x0

    .line 1140
    const/4 v5, 0x0

    .line 1141
    const/4 v1, 0x1

    .line 1142
    const/4 v2, 0x0

    .line 1143
    invoke-direct/range {v0 .. v5}, Lepg;-><init>(IILjava/lang/String;Ljava/lang/Throwable;Lenu;)V

    .line 1144
    .line 1145
    .line 1146
    invoke-static {v0}, Lxku;->ah(Ljava/lang/Throwable;)Lycb;

    .line 1147
    .line 1148
    .line 1149
    move-result-object p0

    .line 1150
    goto :goto_5

    .line 1151
    :cond_13
    move-object p0, v7

    .line 1152
    check-cast p0, Leps;

    .line 1153
    .line 1154
    iget-object p1, p0, Leps;->c:Lepi;

    .line 1155
    .line 1156
    sget-object v0, Leps;->a:Ljava/lang/String;

    .line 1157
    .line 1158
    new-instance v1, Ljava/lang/StringBuilder;

    .line 1159
    .line 1160
    const-string v2, "Feature "

    .line 1161
    .line 1162
    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 1163
    .line 1164
    .line 1165
    iget-object p1, p1, Lepi;->a:Ljava/lang/String;

    .line 1166
    .line 1167
    invoke-virtual {v1, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 1168
    .line 1169
    .line 1170
    const-string p1, " is downloaded and ready."

    .line 1171
    .line 1172
    invoke-virtual {v1, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 1173
    .line 1174
    .line 1175
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 1176
    .line 1177
    .line 1178
    move-result-object p1

    .line 1179
    invoke-static {v0, p1}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I

    .line 1180
    .line 1181
    .line 1182
    iget-object p0, p0, Leps;->e:Ljava/util/concurrent/Executor;

    .line 1183
    .line 1184
    new-instance p1, Lblx;

    .line 1185
    .line 1186
    const/16 v0, 0x14

    .line 1187
    .line 1188
    invoke-direct {p1, v7, v8, v0}, Lblx;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 1189
    .line 1190
    .line 1191
    invoke-interface {p0, p1}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 1192
    .line 1193
    .line 1194
    sget-object p0, Lybx;->a:Lycb;

    .line 1195
    .line 1196
    goto :goto_5

    .line 1197
    :cond_14
    check-cast v7, Leps;

    .line 1198
    .line 1199
    iget-object p0, v7, Leps;->b:Lepa;

    .line 1200
    .line 1201
    iget-object p1, v7, Leps;->c:Lepi;

    .line 1202
    .line 1203
    invoke-interface {p0, p1, v8}, Lepa;->e(Lepi;Lepj;)Lycb;

    .line 1204
    .line 1205
    .line 1206
    move-result-object p0

    .line 1207
    goto :goto_5

    .line 1208
    :cond_15
    new-instance v0, Lepg;

    .line 1209
    .line 1210
    const-string v3, "Feature is unavailable."

    .line 1211
    .line 1212
    const/4 v4, 0x0

    .line 1213
    const/4 v5, 0x0

    .line 1214
    const/4 v1, 0x1

    .line 1215
    const/4 v2, 0x0

    .line 1216
    invoke-direct/range {v0 .. v5}, Lepg;-><init>(IILjava/lang/String;Ljava/lang/Throwable;Lenu;)V

    .line 1217
    .line 1218
    .line 1219
    move-object p0, v7

    .line 1220
    check-cast p0, Leps;

    .line 1221
    .line 1222
    iget-object p0, p0, Leps;->e:Ljava/util/concurrent/Executor;

    .line 1223
    .line 1224
    new-instance v6, Lpf;

    .line 1225
    .line 1226
    const/16 v10, 0x14

    .line 1227
    .line 1228
    const/4 v11, 0x0

    .line 1229
    move-object v9, v0

    .line 1230
    invoke-direct/range {v6 .. v11}, Lpf;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 1231
    .line 1232
    .line 1233
    invoke-interface {p0, v6}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 1234
    .line 1235
    .line 1236
    invoke-static {v0}, Lxku;->ah(Ljava/lang/Throwable;)Lycb;

    .line 1237
    .line 1238
    .line 1239
    move-result-object p0

    .line 1240
    goto :goto_5

    .line 1241
    :pswitch_13
    iget-object v0, p0, Lepo;->b:Ljava/lang/Object;

    .line 1242
    .line 1243
    iget-object p0, p0, Lepo;->a:Ljava/lang/Object;

    .line 1244
    .line 1245
    check-cast p1, Lepr;

    .line 1246
    .line 1247
    new-instance v1, Lawc;

    .line 1248
    .line 1249
    const/4 v2, 0x4

    .line 1250
    invoke-direct {v1, v0, p1, p0, v2}, Lawc;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 1251
    .line 1252
    .line 1253
    invoke-static {v1}, Lbou;->C(Lbdk;)Lycb;

    .line 1254
    .line 1255
    .line 1256
    move-result-object p0

    .line 1257
    iget-object p1, p1, Lepr;->b:Lefl;

    .line 1258
    .line 1259
    new-instance v0, Lepn;

    .line 1260
    .line 1261
    invoke-direct {v0, v5}, Lepn;-><init>(I)V

    .line 1262
    .line 1263
    .line 1264
    invoke-virtual {p1, p0, v0}, Lefl;->d(Lycb;Lwsj;)Lycb;

    .line 1265
    .line 1266
    .line 1267
    move-result-object p0

    .line 1268
    :goto_5
    return-object p0

    .line 1269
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
