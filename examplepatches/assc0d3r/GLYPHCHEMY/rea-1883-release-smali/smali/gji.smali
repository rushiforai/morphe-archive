.class public final Lgji;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Labub;


# instance fields
.field private final synthetic $cid:I

.field private final a:Labug;

.field private final b:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Labug;Labug;I[F)V
    .locals 0

    .line 1
    iput p3, p0, Lgji;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lgji;->a:Labug;

    .line 7
    .line 8
    iput-object p2, p0, Lgji;->b:Ljava/lang/Object;

    .line 9
    .line 10
    return-void
.end method

.method public constructor <init>(Ljava/lang/Object;Labug;I)V
    .locals 0

    .line 11
    iput p3, p0, Lgji;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lgji;->b:Ljava/lang/Object;

    iput-object p2, p0, Lgji;->a:Labug;

    return-void
.end method


# virtual methods
.method public final synthetic get()Ljava/lang/Object;
    .locals 14

    .line 1
    iget v0, p0, Lgji;->$cid:I

    .line 2
    .line 3
    const-string v1, "Cannot return null from a non-@Nullable @Provides method"

    .line 4
    .line 5
    const-string v2, "getGeneratedRegistry(...)"

    .line 6
    .line 7
    const-string v3, "getDefaultInstance(...)"

    .line 8
    .line 9
    const-string v4, "backgroundContext"

    .line 10
    .line 11
    const/16 v5, 0x8

    .line 12
    .line 13
    const/4 v6, 0x6

    .line 14
    const/4 v7, 0x0

    .line 15
    packed-switch v0, :pswitch_data_0

    .line 16
    .line 17
    .line 18
    iget-object v0, p0, Lgji;->a:Labug;

    .line 19
    .line 20
    iget-object p0, p0, Lgji;->b:Ljava/lang/Object;

    .line 21
    .line 22
    check-cast p0, Luch;

    .line 23
    .line 24
    invoke-virtual {p0}, Luch;->a()Landroid/content/Context;

    .line 25
    .line 26
    .line 27
    move-result-object p0

    .line 28
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 29
    .line 30
    .line 31
    move-result-object v0

    .line 32
    check-cast v0, Lwrk;

    .line 33
    .line 34
    sget-object v2, Lvmn;->a:Ljava/util/regex/Pattern;

    .line 35
    .line 36
    new-instance v2, Lvmm;

    .line 37
    .line 38
    invoke-direct {v2, p0}, Lvmm;-><init>(Landroid/content/Context;)V

    .line 39
    .line 40
    .line 41
    const-string p0, "mdd_pds_config"

    .line 42
    .line 43
    invoke-virtual {v2, p0}, Lvmm;->d(Ljava/lang/String;)V

    .line 44
    .line 45
    .line 46
    const-string p0, "DestFileGroups"

    .line 47
    .line 48
    invoke-static {p0, v0}, Lvki;->ag(Ljava/lang/String;Lwrk;)Ljava/lang/String;

    .line 49
    .line 50
    .line 51
    move-result-object p0

    .line 52
    invoke-virtual {v2, p0}, Lvmm;->e(Ljava/lang/String;)V

    .line 53
    .line 54
    .line 55
    invoke-virtual {v2}, Lvmm;->a()Landroid/net/Uri;

    .line 56
    .line 57
    .line 58
    move-result-object p0

    .line 59
    if-eqz p0, :cond_2

    .line 60
    .line 61
    return-object p0

    .line 62
    :pswitch_0
    iget-object v0, p0, Lgji;->a:Labug;

    .line 63
    .line 64
    check-cast v0, Luch;

    .line 65
    .line 66
    invoke-virtual {v0}, Luch;->a()Landroid/content/Context;

    .line 67
    .line 68
    .line 69
    iget-object p0, p0, Lgji;->b:Ljava/lang/Object;

    .line 70
    .line 71
    check-cast p0, Luck;

    .line 72
    .line 73
    iget-object p0, p0, Luck;->g:Ljava/lang/Object;

    .line 74
    .line 75
    if-nez p0, :cond_1

    .line 76
    .line 77
    new-instance p0, Ljava/lang/NullPointerException;

    .line 78
    .line 79
    invoke-direct {p0, v1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 80
    .line 81
    .line 82
    throw p0

    .line 83
    :pswitch_1
    iget-object v0, p0, Lgji;->b:Ljava/lang/Object;

    .line 84
    .line 85
    iget-object p0, p0, Lgji;->a:Labug;

    .line 86
    .line 87
    check-cast p0, Luch;

    .line 88
    .line 89
    invoke-virtual {p0}, Luch;->a()Landroid/content/Context;

    .line 90
    .line 91
    .line 92
    move-result-object p0

    .line 93
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 94
    .line 95
    .line 96
    move-result-object v0

    .line 97
    check-cast v0, Lacwc;

    .line 98
    .line 99
    new-instance v1, Lvet;

    .line 100
    .line 101
    invoke-direct {v1, p0, v0}, Lvet;-><init>(Landroid/content/Context;Lacwc;)V

    .line 102
    .line 103
    .line 104
    goto/16 :goto_1

    .line 105
    .line 106
    :pswitch_2
    iget-object v0, p0, Lgji;->b:Ljava/lang/Object;

    .line 107
    .line 108
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 109
    .line 110
    .line 111
    move-result-object v0

    .line 112
    check-cast v0, Lbua;

    .line 113
    .line 114
    iget-object p0, p0, Lgji;->a:Labug;

    .line 115
    .line 116
    invoke-interface {p0}, Labug;->get()Ljava/lang/Object;

    .line 117
    .line 118
    .line 119
    move-result-object p0

    .line 120
    check-cast p0, Ladci;

    .line 121
    .line 122
    new-instance v1, Ltkw;

    .line 123
    .line 124
    invoke-direct {v1, v0, p0}, Ltkw;-><init>(Lbua;Ladci;)V

    .line 125
    .line 126
    .line 127
    goto/16 :goto_1

    .line 128
    .line 129
    :pswitch_3
    iget-object v0, p0, Lgji;->a:Labug;

    .line 130
    .line 131
    iget-object p0, p0, Lgji;->b:Ljava/lang/Object;

    .line 132
    .line 133
    check-cast p0, Luch;

    .line 134
    .line 135
    invoke-virtual {p0}, Luch;->a()Landroid/content/Context;

    .line 136
    .line 137
    .line 138
    move-result-object p0

    .line 139
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 140
    .line 141
    .line 142
    move-result-object v0

    .line 143
    check-cast v0, Lacwc;

    .line 144
    .line 145
    if-nez v0, :cond_0

    .line 146
    .line 147
    invoke-static {v4}, Lacyo;->i(Ljava/lang/String;)V

    .line 148
    .line 149
    .line 150
    :cond_0
    new-instance v1, Ljcv;

    .line 151
    .line 152
    sget-object v4, Ltkt;->a:Ltkt;

    .line 153
    .line 154
    invoke-static {v4, v3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 155
    .line 156
    .line 157
    invoke-static {}, Laawt;->a()Laawt;

    .line 158
    .line 159
    .line 160
    move-result-object v3

    .line 161
    invoke-static {v3, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 162
    .line 163
    .line 164
    invoke-direct {v1, v4, v3}, Ljcv;-><init>(Laayi;Laawt;)V

    .line 165
    .line 166
    .line 167
    new-instance v2, Ladfb;

    .line 168
    .line 169
    invoke-direct {v2, v7}, Laddu;-><init>(Ladds;)V

    .line 170
    .line 171
    .line 172
    invoke-interface {v0, v2}, Lacwc;->plus(Lacwc;)Lacwc;

    .line 173
    .line 174
    .line 175
    move-result-object v0

    .line 176
    invoke-static {v0}, Ladcl;->g(Lacwc;)Ladci;

    .line 177
    .line 178
    .line 179
    move-result-object v0

    .line 180
    new-instance v2, Lsfu;

    .line 181
    .line 182
    invoke-direct {v2, p0, v5}, Lsfu;-><init>(Ljava/lang/Object;I)V

    .line 183
    .line 184
    .line 185
    invoke-static {v1, v7, v0, v2, v6}, Lbou;->F(Ljcv;Lbva;Ladci;Lacxh;I)Lbua;

    .line 186
    .line 187
    .line 188
    move-result-object p0

    .line 189
    return-object p0

    .line 190
    :pswitch_4
    iget-object v0, p0, Lgji;->a:Labug;

    .line 191
    .line 192
    iget-object p0, p0, Lgji;->b:Ljava/lang/Object;

    .line 193
    .line 194
    check-cast p0, Luch;

    .line 195
    .line 196
    invoke-virtual {p0}, Luch;->a()Landroid/content/Context;

    .line 197
    .line 198
    .line 199
    move-result-object p0

    .line 200
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 201
    .line 202
    .line 203
    move-result-object v0

    .line 204
    check-cast v0, Lacec;

    .line 205
    .line 206
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 207
    .line 208
    .line 209
    move-result-object v1

    .line 210
    iget-object v1, v1, Lnqa;->b:Lycf;

    .line 211
    .line 212
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 213
    .line 214
    .line 215
    move-result-object v2

    .line 216
    iget-object v2, v2, Lnqa;->c:Lycf;

    .line 217
    .line 218
    new-instance v3, Landroid/content/ComponentName;

    .line 219
    .line 220
    const-string v4, "com.google.android.tts"

    .line 221
    .line 222
    const-string v5, "com.google.android.libraries.speech.transcription.recognition.grpc.GoogleAsrService"

    .line 223
    .line 224
    invoke-direct {v3, v4, v5}, Landroid/content/ComponentName;-><init>(Ljava/lang/String;Ljava/lang/String;)V

    .line 225
    .line 226
    .line 227
    invoke-static {v3}, Lacdv;->a(Landroid/content/ComponentName;)Lacdv;

    .line 228
    .line 229
    .line 230
    move-result-object v3

    .line 231
    new-instance v4, Labzy;

    .line 232
    .line 233
    new-instance v5, Lzws;

    .line 234
    .line 235
    invoke-direct {v5, v7}, Lzws;-><init>([B)V

    .line 236
    .line 237
    .line 238
    invoke-direct {v4, v3, p0, v5}, Labzy;-><init>(Lacdv;Landroid/content/Context;Lzws;)V

    .line 239
    .line 240
    .line 241
    invoke-virtual {v4, v0}, Labzy;->k(Lacec;)V

    .line 242
    .line 243
    .line 244
    invoke-virtual {v4, v1}, Labzy;->j(Ljava/util/concurrent/ScheduledExecutorService;)V

    .line 245
    .line 246
    .line 247
    invoke-virtual {v4, v1}, Labzy;->l(Ljava/util/concurrent/Executor;)V

    .line 248
    .line 249
    .line 250
    iget-object p0, v4, Labzy;->a:Lackz;

    .line 251
    .line 252
    invoke-virtual {p0, v2}, Lacbj;->f(Ljava/util/concurrent/Executor;)V

    .line 253
    .line 254
    .line 255
    invoke-virtual {v4}, Labzx;->a()Lacbh;

    .line 256
    .line 257
    .line 258
    move-result-object p0

    .line 259
    return-object p0

    .line 260
    :pswitch_5
    iget-object v0, p0, Lgji;->b:Ljava/lang/Object;

    .line 261
    .line 262
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 263
    .line 264
    .line 265
    move-result-object v0

    .line 266
    check-cast v0, Lted;

    .line 267
    .line 268
    iget-object p0, p0, Lgji;->a:Labug;

    .line 269
    .line 270
    invoke-interface {p0}, Labug;->get()Ljava/lang/Object;

    .line 271
    .line 272
    .line 273
    move-result-object p0

    .line 274
    check-cast p0, Ltef;

    .line 275
    .line 276
    new-instance v1, Ltem;

    .line 277
    .line 278
    invoke-direct {v1, v0, p0}, Ltem;-><init>(Lted;Ltef;)V

    .line 279
    .line 280
    .line 281
    goto/16 :goto_1

    .line 282
    .line 283
    :pswitch_6
    iget-object v0, p0, Lgji;->b:Ljava/lang/Object;

    .line 284
    .line 285
    check-cast v0, Luch;

    .line 286
    .line 287
    invoke-virtual {v0}, Luch;->a()Landroid/content/Context;

    .line 288
    .line 289
    .line 290
    move-result-object v0

    .line 291
    iget-object p0, p0, Lgji;->a:Labug;

    .line 292
    .line 293
    invoke-interface {p0}, Labug;->get()Ljava/lang/Object;

    .line 294
    .line 295
    .line 296
    move-result-object p0

    .line 297
    check-cast p0, Lacwc;

    .line 298
    .line 299
    invoke-static {p0, v4}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 300
    .line 301
    .line 302
    new-instance v1, Ljcv;

    .line 303
    .line 304
    sget-object v4, Ltcy;->a:Ltcy;

    .line 305
    .line 306
    invoke-static {v4, v3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 307
    .line 308
    .line 309
    invoke-static {}, Laawt;->a()Laawt;

    .line 310
    .line 311
    .line 312
    move-result-object v3

    .line 313
    invoke-static {v3, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 314
    .line 315
    .line 316
    invoke-direct {v1, v4, v3}, Ljcv;-><init>(Laayi;Laawt;)V

    .line 317
    .line 318
    .line 319
    new-instance v2, Ladfb;

    .line 320
    .line 321
    invoke-direct {v2, v7}, Laddu;-><init>(Ladds;)V

    .line 322
    .line 323
    .line 324
    invoke-interface {p0, v2}, Lacwc;->plus(Lacwc;)Lacwc;

    .line 325
    .line 326
    .line 327
    move-result-object p0

    .line 328
    invoke-static {p0}, Ladcl;->g(Lacwc;)Ladci;

    .line 329
    .line 330
    .line 331
    move-result-object p0

    .line 332
    new-instance v2, Lkmv;

    .line 333
    .line 334
    const/16 v3, 0x13

    .line 335
    .line 336
    invoke-direct {v2, v0, v3}, Lkmv;-><init>(Ljava/lang/Object;I)V

    .line 337
    .line 338
    .line 339
    invoke-static {v1, v7, p0, v2, v6}, Lbou;->F(Ljcv;Lbva;Ladci;Lacxh;I)Lbua;

    .line 340
    .line 341
    .line 342
    move-result-object p0

    .line 343
    return-object p0

    .line 344
    :pswitch_7
    iget-object v0, p0, Lgji;->a:Labug;

    .line 345
    .line 346
    iget-object p0, p0, Lgji;->b:Ljava/lang/Object;

    .line 347
    .line 348
    check-cast p0, Lszo;

    .line 349
    .line 350
    invoke-virtual {p0}, Lszo;->a()Lszn;

    .line 351
    .line 352
    .line 353
    move-result-object p0

    .line 354
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 355
    .line 356
    .line 357
    move-result-object v0

    .line 358
    check-cast v0, Ltba;

    .line 359
    .line 360
    new-instance v1, Lylb;

    .line 361
    .line 362
    invoke-direct {v1, p0, v0}, Lylb;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 363
    .line 364
    .line 365
    goto/16 :goto_1

    .line 366
    .line 367
    :pswitch_8
    iget-object v0, p0, Lgji;->b:Ljava/lang/Object;

    .line 368
    .line 369
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 370
    .line 371
    .line 372
    move-result-object v0

    .line 373
    check-cast v0, Luci;

    .line 374
    .line 375
    iget-object p0, p0, Lgji;->a:Labug;

    .line 376
    .line 377
    invoke-interface {p0}, Labug;->get()Ljava/lang/Object;

    .line 378
    .line 379
    .line 380
    move-result-object p0

    .line 381
    check-cast p0, Ladci;

    .line 382
    .line 383
    new-instance v1, Lszd;

    .line 384
    .line 385
    invoke-direct {v1, v0, p0}, Lszd;-><init>(Luci;Ladci;)V

    .line 386
    .line 387
    .line 388
    goto/16 :goto_1

    .line 389
    .line 390
    :pswitch_9
    iget-object v0, p0, Lgji;->a:Labug;

    .line 391
    .line 392
    iget-object p0, p0, Lgji;->b:Ljava/lang/Object;

    .line 393
    .line 394
    check-cast p0, Leua;

    .line 395
    .line 396
    invoke-virtual {p0}, Leua;->a()Llhc;

    .line 397
    .line 398
    .line 399
    move-result-object p0

    .line 400
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 401
    .line 402
    .line 403
    move-result-object v0

    .line 404
    check-cast v0, Ladci;

    .line 405
    .line 406
    new-instance v1, Lsxq;

    .line 407
    .line 408
    invoke-direct {v1, p0, v0}, Lsxq;-><init>(Llhc;Ladci;)V

    .line 409
    .line 410
    .line 411
    goto/16 :goto_1

    .line 412
    .line 413
    :pswitch_a
    iget-object v0, p0, Lgji;->a:Labug;

    .line 414
    .line 415
    invoke-static {}, Ltbz;->a()Lylb;

    .line 416
    .line 417
    .line 418
    move-result-object v1

    .line 419
    check-cast v0, Lsua;

    .line 420
    .line 421
    invoke-virtual {v0}, Lsua;->a()Lstz;

    .line 422
    .line 423
    .line 424
    move-result-object v0

    .line 425
    iget-object p0, p0, Lgji;->b:Ljava/lang/Object;

    .line 426
    .line 427
    invoke-interface {p0}, Labug;->get()Ljava/lang/Object;

    .line 428
    .line 429
    .line 430
    move-result-object p0

    .line 431
    check-cast p0, Ltea;

    .line 432
    .line 433
    invoke-static {}, Lnqj;->c()Lycf;

    .line 434
    .line 435
    .line 436
    move-result-object v2

    .line 437
    new-instance v3, Lstw;

    .line 438
    .line 439
    invoke-direct {v3, v1, v0, p0, v2}, Lstw;-><init>(Lylb;Lstz;Ltea;Lycf;)V

    .line 440
    .line 441
    .line 442
    goto :goto_0

    .line 443
    :pswitch_b
    iget-object v0, p0, Lgji;->b:Ljava/lang/Object;

    .line 444
    .line 445
    invoke-static {}, Lppx;->a()Lqhw;

    .line 446
    .line 447
    .line 448
    move-result-object v1

    .line 449
    check-cast v0, Luch;

    .line 450
    .line 451
    invoke-virtual {v0}, Luch;->a()Landroid/content/Context;

    .line 452
    .line 453
    .line 454
    move-result-object v0

    .line 455
    iget-object p0, p0, Lgji;->a:Labug;

    .line 456
    .line 457
    check-cast p0, Leue;

    .line 458
    .line 459
    invoke-virtual {p0}, Leue;->a()Lj$/util/Optional;

    .line 460
    .line 461
    .line 462
    move-result-object p0

    .line 463
    invoke-static {}, Lnqj;->a()Lycf;

    .line 464
    .line 465
    .line 466
    move-result-object v2

    .line 467
    new-instance v3, Lovp;

    .line 468
    .line 469
    invoke-direct {v3, v1, v0, p0, v2}, Lovp;-><init>(Lqhw;Landroid/content/Context;Lj$/util/Optional;Ljava/util/concurrent/ExecutorService;)V

    .line 470
    .line 471
    .line 472
    :goto_0
    move-object p0, v3

    .line 473
    return-object p0

    .line 474
    :pswitch_c
    iget-object v0, p0, Lgji;->b:Ljava/lang/Object;

    .line 475
    .line 476
    iget-object p0, p0, Lgji;->a:Labug;

    .line 477
    .line 478
    check-cast p0, Lsgk;

    .line 479
    .line 480
    invoke-virtual {p0}, Lsgk;->a()Lsgf;

    .line 481
    .line 482
    .line 483
    move-result-object p0

    .line 484
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 485
    .line 486
    .line 487
    move-result-object v0

    .line 488
    check-cast v0, Ladci;

    .line 489
    .line 490
    new-instance v1, Loqp;

    .line 491
    .line 492
    invoke-direct {v1, p0, v0}, Loqp;-><init>(Lsgf;Ladci;)V

    .line 493
    .line 494
    .line 495
    goto/16 :goto_1

    .line 496
    .line 497
    :pswitch_d
    iget-object v0, p0, Lgji;->b:Ljava/lang/Object;

    .line 498
    .line 499
    iget-object p0, p0, Lgji;->a:Labug;

    .line 500
    .line 501
    check-cast p0, Ljcq;

    .line 502
    .line 503
    invoke-virtual {p0}, Ljcq;->a()Ljcp;

    .line 504
    .line 505
    .line 506
    move-result-object p0

    .line 507
    check-cast v0, Ljcf;

    .line 508
    .line 509
    invoke-virtual {v0}, Ljcf;->a()Ljce;

    .line 510
    .line 511
    .line 512
    move-result-object v0

    .line 513
    new-instance v1, Ljcc;

    .line 514
    .line 515
    const/4 v2, 0x0

    .line 516
    invoke-direct {v1, p0, v0, v2}, Ljcc;-><init>(Ljcp;Ljce;I)V

    .line 517
    .line 518
    .line 519
    goto/16 :goto_1

    .line 520
    .line 521
    :pswitch_e
    iget-object v0, p0, Lgji;->a:Labug;

    .line 522
    .line 523
    iget-object p0, p0, Lgji;->b:Ljava/lang/Object;

    .line 524
    .line 525
    check-cast p0, Luch;

    .line 526
    .line 527
    invoke-virtual {p0}, Luch;->a()Landroid/content/Context;

    .line 528
    .line 529
    .line 530
    move-result-object v2

    .line 531
    invoke-static {}, Lfad;->a()Lgkj;

    .line 532
    .line 533
    .line 534
    move-result-object v3

    .line 535
    check-cast v0, Lgjh;

    .line 536
    .line 537
    invoke-virtual {v0}, Lgjh;->a()Lgks;

    .line 538
    .line 539
    .line 540
    move-result-object v4

    .line 541
    invoke-static {}, Lppx;->a()Lqhw;

    .line 542
    .line 543
    .line 544
    move-result-object v5

    .line 545
    new-instance v1, Lgjb;

    .line 546
    .line 547
    new-instance p0, Lgne;

    .line 548
    .line 549
    invoke-direct {p0, v7, v7}, Lgne;-><init>([B[B)V

    .line 550
    .line 551
    .line 552
    new-instance v0, Lgaz;

    .line 553
    .line 554
    const/16 v6, 0xb

    .line 555
    .line 556
    invoke-direct {v0, v6}, Lgaz;-><init>(I)V

    .line 557
    .line 558
    .line 559
    iput-object v0, p0, Lgne;->d:Ljava/lang/Object;

    .line 560
    .line 561
    sget-object v0, Lzdq;->r:Lzdq;

    .line 562
    .line 563
    iput-object v0, p0, Lgne;->a:Ljava/lang/Object;

    .line 564
    .line 565
    sget-object v0, Lgkh;->b:Lgkh;

    .line 566
    .line 567
    iput-object v0, p0, Lgne;->c:Ljava/lang/Object;

    .line 568
    .line 569
    invoke-virtual {p0}, Lgne;->d()Lgjc;

    .line 570
    .line 571
    .line 572
    move-result-object v6

    .line 573
    invoke-direct/range {v1 .. v6}, Lgjb;-><init>(Landroid/content/Context;Lgkj;Lgks;Lqhw;Lgjc;)V

    .line 574
    .line 575
    .line 576
    goto/16 :goto_1

    .line 577
    .line 578
    :pswitch_f
    iget-object v0, p0, Lgji;->a:Labug;

    .line 579
    .line 580
    iget-object p0, p0, Lgji;->b:Ljava/lang/Object;

    .line 581
    .line 582
    check-cast p0, Luch;

    .line 583
    .line 584
    invoke-virtual {p0}, Luch;->a()Landroid/content/Context;

    .line 585
    .line 586
    .line 587
    move-result-object v2

    .line 588
    invoke-static {}, Lfad;->a()Lgkj;

    .line 589
    .line 590
    .line 591
    move-result-object v3

    .line 592
    check-cast v0, Lgjh;

    .line 593
    .line 594
    invoke-virtual {v0}, Lgjh;->a()Lgks;

    .line 595
    .line 596
    .line 597
    move-result-object v4

    .line 598
    invoke-static {}, Lppx;->a()Lqhw;

    .line 599
    .line 600
    .line 601
    move-result-object v5

    .line 602
    new-instance v1, Lgjb;

    .line 603
    .line 604
    new-instance p0, Lgne;

    .line 605
    .line 606
    invoke-direct {p0, v7, v7}, Lgne;-><init>([B[B)V

    .line 607
    .line 608
    .line 609
    new-instance v0, Lgaz;

    .line 610
    .line 611
    const/16 v6, 0x9

    .line 612
    .line 613
    invoke-direct {v0, v6}, Lgaz;-><init>(I)V

    .line 614
    .line 615
    .line 616
    iput-object v0, p0, Lgne;->d:Ljava/lang/Object;

    .line 617
    .line 618
    sget-object v0, Lzdq;->d:Lzdq;

    .line 619
    .line 620
    iput-object v0, p0, Lgne;->a:Ljava/lang/Object;

    .line 621
    .line 622
    sget-object v0, Lxri;->h:Lxri;

    .line 623
    .line 624
    invoke-virtual {p0, v0}, Lgne;->e(Lxri;)V

    .line 625
    .line 626
    .line 627
    sget-object v0, Lgkh;->c:Lgkh;

    .line 628
    .line 629
    iput-object v0, p0, Lgne;->c:Ljava/lang/Object;

    .line 630
    .line 631
    invoke-virtual {p0}, Lgne;->d()Lgjc;

    .line 632
    .line 633
    .line 634
    move-result-object v6

    .line 635
    invoke-direct/range {v1 .. v6}, Lgjb;-><init>(Landroid/content/Context;Lgkj;Lgks;Lqhw;Lgjc;)V

    .line 636
    .line 637
    .line 638
    goto/16 :goto_1

    .line 639
    .line 640
    :pswitch_10
    iget-object v0, p0, Lgji;->a:Labug;

    .line 641
    .line 642
    iget-object p0, p0, Lgji;->b:Ljava/lang/Object;

    .line 643
    .line 644
    check-cast p0, Luch;

    .line 645
    .line 646
    invoke-virtual {p0}, Luch;->a()Landroid/content/Context;

    .line 647
    .line 648
    .line 649
    move-result-object v2

    .line 650
    invoke-static {}, Lfad;->a()Lgkj;

    .line 651
    .line 652
    .line 653
    move-result-object v3

    .line 654
    check-cast v0, Lgjh;

    .line 655
    .line 656
    invoke-virtual {v0}, Lgjh;->a()Lgks;

    .line 657
    .line 658
    .line 659
    move-result-object v4

    .line 660
    invoke-static {}, Lppx;->a()Lqhw;

    .line 661
    .line 662
    .line 663
    move-result-object v5

    .line 664
    new-instance v1, Lgjb;

    .line 665
    .line 666
    new-instance p0, Lgne;

    .line 667
    .line 668
    invoke-direct {p0, v7, v7}, Lgne;-><init>([B[B)V

    .line 669
    .line 670
    .line 671
    new-instance v0, Lgaz;

    .line 672
    .line 673
    const/4 v6, 0x7

    .line 674
    invoke-direct {v0, v6}, Lgaz;-><init>(I)V

    .line 675
    .line 676
    .line 677
    iput-object v0, p0, Lgne;->d:Ljava/lang/Object;

    .line 678
    .line 679
    sget-object v0, Lzdq;->x:Lzdq;

    .line 680
    .line 681
    iput-object v0, p0, Lgne;->a:Ljava/lang/Object;

    .line 682
    .line 683
    sget-object v0, Lxri;->h:Lxri;

    .line 684
    .line 685
    invoke-virtual {p0, v0}, Lgne;->e(Lxri;)V

    .line 686
    .line 687
    .line 688
    sget-object v0, Lgkh;->d:Lgkh;

    .line 689
    .line 690
    iput-object v0, p0, Lgne;->c:Ljava/lang/Object;

    .line 691
    .line 692
    invoke-virtual {p0}, Lgne;->d()Lgjc;

    .line 693
    .line 694
    .line 695
    move-result-object v6

    .line 696
    invoke-direct/range {v1 .. v6}, Lgjb;-><init>(Landroid/content/Context;Lgkj;Lgks;Lqhw;Lgjc;)V

    .line 697
    .line 698
    .line 699
    goto :goto_1

    .line 700
    :pswitch_11
    iget-object v0, p0, Lgji;->a:Labug;

    .line 701
    .line 702
    iget-object p0, p0, Lgji;->b:Ljava/lang/Object;

    .line 703
    .line 704
    check-cast p0, Luch;

    .line 705
    .line 706
    invoke-virtual {p0}, Luch;->a()Landroid/content/Context;

    .line 707
    .line 708
    .line 709
    move-result-object v9

    .line 710
    invoke-static {}, Lfad;->a()Lgkj;

    .line 711
    .line 712
    .line 713
    move-result-object v10

    .line 714
    check-cast v0, Lgjh;

    .line 715
    .line 716
    invoke-virtual {v0}, Lgjh;->a()Lgks;

    .line 717
    .line 718
    .line 719
    move-result-object v11

    .line 720
    invoke-static {}, Lppx;->a()Lqhw;

    .line 721
    .line 722
    .line 723
    move-result-object v12

    .line 724
    new-instance v8, Lgjb;

    .line 725
    .line 726
    new-instance p0, Lgne;

    .line 727
    .line 728
    invoke-direct {p0, v7, v7}, Lgne;-><init>([B[B)V

    .line 729
    .line 730
    .line 731
    new-instance v0, Lgaz;

    .line 732
    .line 733
    invoke-direct {v0, v6}, Lgaz;-><init>(I)V

    .line 734
    .line 735
    .line 736
    iput-object v0, p0, Lgne;->d:Ljava/lang/Object;

    .line 737
    .line 738
    sget-object v0, Lzdq;->z:Lzdq;

    .line 739
    .line 740
    iput-object v0, p0, Lgne;->a:Ljava/lang/Object;

    .line 741
    .line 742
    sget-object v0, Lxri;->h:Lxri;

    .line 743
    .line 744
    invoke-virtual {p0, v0}, Lgne;->e(Lxri;)V

    .line 745
    .line 746
    .line 747
    sget-object v0, Lgkh;->e:Lgkh;

    .line 748
    .line 749
    iput-object v0, p0, Lgne;->c:Ljava/lang/Object;

    .line 750
    .line 751
    invoke-virtual {p0}, Lgne;->d()Lgjc;

    .line 752
    .line 753
    .line 754
    move-result-object v13

    .line 755
    invoke-direct/range {v8 .. v13}, Lgjb;-><init>(Landroid/content/Context;Lgkj;Lgks;Lqhw;Lgjc;)V

    .line 756
    .line 757
    .line 758
    goto :goto_2

    .line 759
    :pswitch_12
    iget-object v0, p0, Lgji;->a:Labug;

    .line 760
    .line 761
    iget-object p0, p0, Lgji;->b:Ljava/lang/Object;

    .line 762
    .line 763
    check-cast p0, Luch;

    .line 764
    .line 765
    invoke-virtual {p0}, Luch;->a()Landroid/content/Context;

    .line 766
    .line 767
    .line 768
    move-result-object v2

    .line 769
    invoke-static {}, Lfad;->a()Lgkj;

    .line 770
    .line 771
    .line 772
    move-result-object v3

    .line 773
    check-cast v0, Lgjh;

    .line 774
    .line 775
    invoke-virtual {v0}, Lgjh;->a()Lgks;

    .line 776
    .line 777
    .line 778
    move-result-object v4

    .line 779
    invoke-static {}, Lppx;->a()Lqhw;

    .line 780
    .line 781
    .line 782
    move-result-object v5

    .line 783
    new-instance v1, Lgjb;

    .line 784
    .line 785
    new-instance p0, Lgne;

    .line 786
    .line 787
    invoke-direct {p0, v7, v7}, Lgne;-><init>([B[B)V

    .line 788
    .line 789
    .line 790
    new-instance v0, Lgaz;

    .line 791
    .line 792
    const/16 v6, 0xa

    .line 793
    .line 794
    invoke-direct {v0, v6}, Lgaz;-><init>(I)V

    .line 795
    .line 796
    .line 797
    iput-object v0, p0, Lgne;->d:Ljava/lang/Object;

    .line 798
    .line 799
    sget-object v0, Lzdq;->G:Lzdq;

    .line 800
    .line 801
    iput-object v0, p0, Lgne;->a:Ljava/lang/Object;

    .line 802
    .line 803
    sget-object v0, Lxri;->l:Lxri;

    .line 804
    .line 805
    invoke-virtual {p0, v0}, Lgne;->e(Lxri;)V

    .line 806
    .line 807
    .line 808
    sget-object v0, Lgkh;->i:Lgkh;

    .line 809
    .line 810
    iput-object v0, p0, Lgne;->c:Ljava/lang/Object;

    .line 811
    .line 812
    invoke-virtual {p0}, Lgne;->d()Lgjc;

    .line 813
    .line 814
    .line 815
    move-result-object v6

    .line 816
    invoke-direct/range {v1 .. v6}, Lgjb;-><init>(Landroid/content/Context;Lgkj;Lgks;Lqhw;Lgjc;)V

    .line 817
    .line 818
    .line 819
    :goto_1
    move-object p0, v1

    .line 820
    goto :goto_3

    .line 821
    :pswitch_13
    iget-object v0, p0, Lgji;->a:Labug;

    .line 822
    .line 823
    iget-object p0, p0, Lgji;->b:Ljava/lang/Object;

    .line 824
    .line 825
    check-cast p0, Luch;

    .line 826
    .line 827
    invoke-virtual {p0}, Luch;->a()Landroid/content/Context;

    .line 828
    .line 829
    .line 830
    move-result-object v9

    .line 831
    invoke-static {}, Lfad;->a()Lgkj;

    .line 832
    .line 833
    .line 834
    move-result-object v10

    .line 835
    check-cast v0, Lgjh;

    .line 836
    .line 837
    invoke-virtual {v0}, Lgjh;->a()Lgks;

    .line 838
    .line 839
    .line 840
    move-result-object v11

    .line 841
    invoke-static {}, Lppx;->a()Lqhw;

    .line 842
    .line 843
    .line 844
    move-result-object v12

    .line 845
    new-instance v8, Lgjb;

    .line 846
    .line 847
    new-instance p0, Lgne;

    .line 848
    .line 849
    invoke-direct {p0, v7, v7}, Lgne;-><init>([B[B)V

    .line 850
    .line 851
    .line 852
    new-instance v0, Lgaz;

    .line 853
    .line 854
    invoke-direct {v0, v5}, Lgaz;-><init>(I)V

    .line 855
    .line 856
    .line 857
    iput-object v0, p0, Lgne;->d:Ljava/lang/Object;

    .line 858
    .line 859
    sget-object v0, Lzdq;->p:Lzdq;

    .line 860
    .line 861
    iput-object v0, p0, Lgne;->a:Ljava/lang/Object;

    .line 862
    .line 863
    sget-object v0, Lxri;->h:Lxri;

    .line 864
    .line 865
    invoke-virtual {p0, v0}, Lgne;->e(Lxri;)V

    .line 866
    .line 867
    .line 868
    sget-object v0, Lgkh;->f:Lgkh;

    .line 869
    .line 870
    iput-object v0, p0, Lgne;->c:Ljava/lang/Object;

    .line 871
    .line 872
    invoke-virtual {p0}, Lgne;->d()Lgjc;

    .line 873
    .line 874
    .line 875
    move-result-object v13

    .line 876
    invoke-direct/range {v8 .. v13}, Lgjb;-><init>(Landroid/content/Context;Lgkj;Lgks;Lqhw;Lgjc;)V

    .line 877
    .line 878
    .line 879
    :goto_2
    move-object p0, v8

    .line 880
    :cond_1
    :goto_3
    return-object p0

    .line 881
    :cond_2
    new-instance p0, Ljava/lang/NullPointerException;

    .line 882
    .line 883
    invoke-direct {p0, v1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 884
    .line 885
    .line 886
    throw p0

    .line 887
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
