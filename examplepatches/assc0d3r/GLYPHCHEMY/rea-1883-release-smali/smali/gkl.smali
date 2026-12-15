.class public final Lgkl;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Labub;


# instance fields
.field private final synthetic $cid:I

.field private final a:Labug;


# direct methods
.method public constructor <init>(Labug;I)V
    .locals 0

    .line 1
    iput p2, p0, Lgkl;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lgkl;->a:Labug;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final synthetic get()Ljava/lang/Object;
    .locals 13

    .line 1
    iget v0, p0, Lgkl;->$cid:I

    .line 2
    .line 3
    const-string v1, "context"

    .line 4
    .line 5
    const/4 v2, 0x1

    .line 6
    const/4 v3, 0x0

    .line 7
    packed-switch v0, :pswitch_data_0

    .line 8
    .line 9
    .line 10
    iget-object p0, p0, Lgkl;->a:Labug;

    .line 11
    .line 12
    invoke-interface {p0}, Labug;->get()Ljava/lang/Object;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    check-cast p0, Lsow;

    .line 17
    .line 18
    invoke-static {}, Lppx;->a()Lqhw;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    new-instance v1, Lspf;

    .line 23
    .line 24
    invoke-direct {v1, p0, v0}, Lspf;-><init>(Lsow;Lqhw;)V

    .line 25
    .line 26
    .line 27
    return-object v1

    .line 28
    :pswitch_0
    iget-object p0, p0, Lgkl;->a:Labug;

    .line 29
    .line 30
    check-cast p0, Lsou;

    .line 31
    .line 32
    invoke-virtual {p0}, Lsou;->a()Lsot;

    .line 33
    .line 34
    .line 35
    move-result-object p0

    .line 36
    invoke-static {}, Lnqj;->a()Lycf;

    .line 37
    .line 38
    .line 39
    move-result-object v0

    .line 40
    new-instance v1, Lsoy;

    .line 41
    .line 42
    invoke-direct {v1, p0, v0}, Lsoy;-><init>(Lsos;Lyce;)V

    .line 43
    .line 44
    .line 45
    return-object v1

    .line 46
    :pswitch_1
    iget-object p0, p0, Lgkl;->a:Labug;

    .line 47
    .line 48
    check-cast p0, Labuc;

    .line 49
    .line 50
    iget-object p0, p0, Labuc;->a:Ljava/lang/Object;

    .line 51
    .line 52
    check-cast p0, Llhc;

    .line 53
    .line 54
    new-instance v1, Lsop;

    .line 55
    .line 56
    invoke-direct {v1, p0}, Lsop;-><init>(Llhc;)V

    .line 57
    .line 58
    .line 59
    return-object v1

    .line 60
    :pswitch_2
    iget-object p0, p0, Lgkl;->a:Labug;

    .line 61
    .line 62
    check-cast p0, Labuc;

    .line 63
    .line 64
    iget-object p0, p0, Labuc;->a:Ljava/lang/Object;

    .line 65
    .line 66
    check-cast p0, Llhc;

    .line 67
    .line 68
    const-string v0, "enhanced-voice-dictation"

    .line 69
    .line 70
    invoke-virtual {p0, v0}, Llhc;->X(Ljava/lang/String;)Lsoo;

    .line 71
    .line 72
    .line 73
    move-result-object v1

    .line 74
    return-object v1

    .line 75
    :pswitch_3
    iget-object p0, p0, Lgkl;->a:Labug;

    .line 76
    .line 77
    check-cast p0, Labui;

    .line 78
    .line 79
    invoke-virtual {p0}, Labui;->a()Ljava/util/Set;

    .line 80
    .line 81
    .line 82
    move-result-object p0

    .line 83
    new-instance v1, Lsnl;

    .line 84
    .line 85
    invoke-direct {v1, p0}, Lsnl;-><init>(Ljava/util/Set;)V

    .line 86
    .line 87
    .line 88
    return-object v1

    .line 89
    :pswitch_4
    iget-object p0, p0, Lgkl;->a:Labug;

    .line 90
    .line 91
    check-cast p0, Luch;

    .line 92
    .line 93
    invoke-virtual {p0}, Luch;->a()Landroid/content/Context;

    .line 94
    .line 95
    .line 96
    move-result-object p0

    .line 97
    :try_start_0
    invoke-static {p0}, Lqoc;->a(Landroid/content/Context;)Lorg/chromium/net/CronetEngine;

    .line 98
    .line 99
    .line 100
    move-result-object v1

    .line 101
    invoke-static {v1}, Lacyo;->c(Ljava/lang/Object;)V
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_0

    .line 102
    .line 103
    .line 104
    invoke-static {v1}, Lzws;->l(Ljava/lang/Object;)V

    .line 105
    .line 106
    .line 107
    return-object v1

    .line 108
    :catch_0
    move-exception v0

    .line 109
    move-object p0, v0

    .line 110
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 111
    .line 112
    invoke-direct {v0, p0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/Throwable;)V

    .line 113
    .line 114
    .line 115
    throw v0

    .line 116
    :pswitch_5
    iget-object p0, p0, Lgkl;->a:Labug;

    .line 117
    .line 118
    check-cast p0, Luch;

    .line 119
    .line 120
    invoke-virtual {p0}, Luch;->a()Landroid/content/Context;

    .line 121
    .line 122
    .line 123
    move-result-object p0

    .line 124
    new-instance v1, Lqjn;

    .line 125
    .line 126
    invoke-direct {v1, p0}, Lqjn;-><init>(Landroid/content/Context;)V

    .line 127
    .line 128
    .line 129
    return-object v1

    .line 130
    :pswitch_6
    iget-object p0, p0, Lgkl;->a:Labug;

    .line 131
    .line 132
    check-cast p0, Luch;

    .line 133
    .line 134
    invoke-virtual {p0}, Luch;->a()Landroid/content/Context;

    .line 135
    .line 136
    .line 137
    move-result-object p0

    .line 138
    invoke-static {p0}, Lqbu;->a(Landroid/content/Context;)Lqbu;

    .line 139
    .line 140
    .line 141
    move-result-object v1

    .line 142
    return-object v1

    .line 143
    :pswitch_7
    iget-object p0, p0, Lgkl;->a:Labug;

    .line 144
    .line 145
    check-cast p0, Lmms;

    .line 146
    .line 147
    invoke-virtual {p0}, Lmms;->a()Lmmr;

    .line 148
    .line 149
    .line 150
    move-result-object p0

    .line 151
    invoke-static {}, Lnqj;->a()Lycf;

    .line 152
    .line 153
    .line 154
    move-result-object v0

    .line 155
    sget-object v1, Loum;->Y:Lomh;

    .line 156
    .line 157
    invoke-interface {v1}, Lomh;->g()Ljava/lang/Object;

    .line 158
    .line 159
    .line 160
    move-result-object v1

    .line 161
    check-cast v1, Ljava/lang/String;

    .line 162
    .line 163
    sget-object v2, Loun;->a:Lxhg;

    .line 164
    .line 165
    invoke-virtual {v2}, Lxgw;->b()Lxhu;

    .line 166
    .line 167
    .line 168
    move-result-object v2

    .line 169
    check-cast v2, Lxhd;

    .line 170
    .line 171
    const/16 v4, 0x2c

    .line 172
    .line 173
    const-string v5, "JarvisPromptImplModule.java"

    .line 174
    .line 175
    const-string v6, "com/google/android/libraries/inputmethod/genai/conversational/JarvisPromptImplModule"

    .line 176
    .line 177
    const-string v7, "provideJarvisFileGroupPopulator"

    .line 178
    .line 179
    invoke-interface {v2, v6, v7, v4, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 180
    .line 181
    .line 182
    move-result-object v2

    .line 183
    check-cast v2, Lxhd;

    .line 184
    .line 185
    invoke-static {}, Loun;->a()Lwze;

    .line 186
    .line 187
    .line 188
    move-result-object v4

    .line 189
    const-string v5, "WTv2: prompt downloads: building file group populator with roleId: %s, labels: %s"

    .line 190
    .line 191
    invoke-interface {v2, v5, v1, v4}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 192
    .line 193
    .line 194
    iget-object v2, p0, Lmmr;->a:Ljava/lang/Object;

    .line 195
    .line 196
    check-cast v2, Landroid/content/Context;

    .line 197
    .line 198
    invoke-virtual {v2}, Landroid/content/Context;->getPackageName()Ljava/lang/String;

    .line 199
    .line 200
    .line 201
    move-result-object v2

    .line 202
    const-string v4, "getPackageName(...)"

    .line 203
    .line 204
    invoke-static {v2, v4}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 205
    .line 206
    .line 207
    iget-object v4, p0, Lmmr;->b:Ljava/lang/Object;

    .line 208
    .line 209
    iget-object v5, p0, Lmmr;->d:Ljava/lang/Object;

    .line 210
    .line 211
    iget-object p0, p0, Lmmr;->c:Ljava/lang/Object;

    .line 212
    .line 213
    const-string v6, "packageName"

    .line 214
    .line 215
    invoke-static {v2, v6}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 216
    .line 217
    .line 218
    const-string v2, "manifestLogger"

    .line 219
    .line 220
    invoke-static {p0, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 221
    .line 222
    .line 223
    new-instance v2, Laddl;

    .line 224
    .line 225
    invoke-direct {v2, v4}, Laddl;-><init>(Ljava/util/concurrent/Executor;)V

    .line 226
    .line 227
    .line 228
    new-instance v4, Ladfb;

    .line 229
    .line 230
    invoke-direct {v4, v3}, Laddu;-><init>(Ladds;)V

    .line 231
    .line 232
    .line 233
    invoke-virtual {v2, v4}, Lacvs;->plus(Lacwc;)Lacwc;

    .line 234
    .line 235
    .line 236
    move-result-object v2

    .line 237
    invoke-static {v2}, Ladcl;->g(Lacwc;)Ladci;

    .line 238
    .line 239
    .line 240
    const-string v2, "roleId"

    .line 241
    .line 242
    invoke-static {v1, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 243
    .line 244
    .line 245
    new-instance v2, Lonv;

    .line 246
    .line 247
    const/4 v4, 0x2

    .line 248
    invoke-direct {v2, v4}, Lonv;-><init>(I)V

    .line 249
    .line 250
    .line 251
    new-instance v10, Lmmp;

    .line 252
    .line 253
    invoke-direct {v10, v2, v3}, Lmmp;-><init>(Ljava/util/function/Supplier;Lacvx;)V

    .line 254
    .line 255
    .line 256
    new-instance v2, Laddl;

    .line 257
    .line 258
    invoke-direct {v2, v0}, Laddl;-><init>(Ljava/util/concurrent/Executor;)V

    .line 259
    .line 260
    .line 261
    new-instance v0, Ladfb;

    .line 262
    .line 263
    invoke-direct {v0, v3}, Laddu;-><init>(Ladds;)V

    .line 264
    .line 265
    .line 266
    invoke-virtual {v2, v0}, Lacvs;->plus(Lacwc;)Lacwc;

    .line 267
    .line 268
    .line 269
    move-result-object v0

    .line 270
    invoke-static {v0}, Ladcl;->g(Lacwc;)Ladci;

    .line 271
    .line 272
    .line 273
    move-result-object v8

    .line 274
    new-instance v0, Lonv;

    .line 275
    .line 276
    const/4 v2, 0x3

    .line 277
    invoke-direct {v0, v2}, Lonv;-><init>(I)V

    .line 278
    .line 279
    .line 280
    new-instance v11, Lmmq;

    .line 281
    .line 282
    invoke-direct {v11, v0, v3}, Lmmq;-><init>(Ljava/util/function/Supplier;Lacvx;)V

    .line 283
    .line 284
    .line 285
    invoke-interface {v1}, Ljava/lang/CharSequence;->length()I

    .line 286
    .line 287
    .line 288
    move-result v0

    .line 289
    if-lez v0, :cond_0

    .line 290
    .line 291
    new-instance v9, Lmme;

    .line 292
    .line 293
    invoke-direct {v9, v1}, Lmme;-><init>(Ljava/lang/String;)V

    .line 294
    .line 295
    .line 296
    new-instance v6, Lmmo;

    .line 297
    .line 298
    move-object v12, p0

    .line 299
    check-cast v12, Lwrk;

    .line 300
    .line 301
    move-object v7, v5

    .line 302
    check-cast v7, Lmmz;

    .line 303
    .line 304
    invoke-direct/range {v6 .. v12}, Lmmo;-><init>(Lmmz;Ladci;Lmme;Lacxs;Lacxs;Lwrk;)V

    .line 305
    .line 306
    .line 307
    move-object v1, v6

    .line 308
    return-object v1

    .line 309
    :cond_0
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 310
    .line 311
    const-string v0, "RoleId must be set"

    .line 312
    .line 313
    invoke-direct {p0, v0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 314
    .line 315
    .line 316
    throw p0

    .line 317
    :pswitch_8
    iget-object p0, p0, Lgkl;->a:Labug;

    .line 318
    .line 319
    check-cast p0, Luch;

    .line 320
    .line 321
    invoke-virtual {p0}, Luch;->a()Landroid/content/Context;

    .line 322
    .line 323
    .line 324
    move-result-object p0

    .line 325
    sget-object v0, Lodl;->a:Lodl;

    .line 326
    .line 327
    invoke-static {}, Lodl;->a()Z

    .line 328
    .line 329
    .line 330
    move-result v0

    .line 331
    if-eqz v0, :cond_1

    .line 332
    .line 333
    invoke-static {p0}, La$$ExternalSyntheticApiModelOutline4;->m(Landroid/content/Context;)Landroid/widget/photopicker/EmbeddedPhotoPickerProvider;

    .line 334
    .line 335
    .line 336
    move-result-object v1

    .line 337
    const-string p0, "create(...)"

    .line 338
    .line 339
    invoke-static {v1, p0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 340
    .line 341
    .line 342
    invoke-static {v1}, Lzws;->l(Ljava/lang/Object;)V

    .line 343
    .line 344
    .line 345
    return-object v1

    .line 346
    :cond_1
    new-instance p0, Ljava/lang/UnsupportedOperationException;

    .line 347
    .line 348
    const-string v0, "Requested EmbeddedPhotoPickerProvider on unsupported device"

    .line 349
    .line 350
    invoke-direct {p0, v0}, Ljava/lang/UnsupportedOperationException;-><init>(Ljava/lang/String;)V

    .line 351
    .line 352
    .line 353
    throw p0

    .line 354
    :pswitch_9
    iget-object p0, p0, Lgkl;->a:Labug;

    .line 355
    .line 356
    invoke-interface {p0}, Labug;->get()Ljava/lang/Object;

    .line 357
    .line 358
    .line 359
    move-result-object p0

    .line 360
    check-cast p0, Lacwc;

    .line 361
    .line 362
    if-nez p0, :cond_2

    .line 363
    .line 364
    invoke-static {v1}, Lacyo;->i(Ljava/lang/String;)V

    .line 365
    .line 366
    .line 367
    :cond_2
    new-instance v1, Ladlb;

    .line 368
    .line 369
    invoke-direct {v1, p0, v2, v3}, Ladlb;-><init>(Lacwc;I[B)V

    .line 370
    .line 371
    .line 372
    return-object v1

    .line 373
    :pswitch_a
    iget-object p0, p0, Lgkl;->a:Labug;

    .line 374
    .line 375
    invoke-interface {p0}, Labug;->get()Ljava/lang/Object;

    .line 376
    .line 377
    .line 378
    move-result-object p0

    .line 379
    check-cast p0, Lacwc;

    .line 380
    .line 381
    if-nez p0, :cond_3

    .line 382
    .line 383
    invoke-static {v1}, Lacyo;->i(Ljava/lang/String;)V

    .line 384
    .line 385
    .line 386
    :cond_3
    new-instance v1, Ladlb;

    .line 387
    .line 388
    invoke-direct {v1, p0, v2, v3}, Ladlb;-><init>(Lacwc;I[B)V

    .line 389
    .line 390
    .line 391
    return-object v1

    .line 392
    :pswitch_b
    iget-object p0, p0, Lgkl;->a:Labug;

    .line 393
    .line 394
    invoke-interface {p0}, Labug;->get()Ljava/lang/Object;

    .line 395
    .line 396
    .line 397
    move-result-object p0

    .line 398
    check-cast p0, Lacwc;

    .line 399
    .line 400
    if-nez p0, :cond_4

    .line 401
    .line 402
    invoke-static {v1}, Lacyo;->i(Ljava/lang/String;)V

    .line 403
    .line 404
    .line 405
    :cond_4
    new-instance v1, Ladlb;

    .line 406
    .line 407
    invoke-direct {v1, p0, v2, v3}, Ladlb;-><init>(Lacwc;I[B)V

    .line 408
    .line 409
    .line 410
    return-object v1

    .line 411
    :pswitch_c
    iget-object p0, p0, Lgkl;->a:Labug;

    .line 412
    .line 413
    check-cast p0, Luch;

    .line 414
    .line 415
    invoke-virtual {p0}, Luch;->a()Landroid/content/Context;

    .line 416
    .line 417
    .line 418
    move-result-object p0

    .line 419
    invoke-static {}, Lnqo;->a()Lycf;

    .line 420
    .line 421
    .line 422
    move-result-object v0

    .line 423
    new-instance v1, Lncu;

    .line 424
    .line 425
    invoke-direct {v1, p0, v0}, Lncu;-><init>(Landroid/content/Context;Ljava/util/concurrent/Executor;)V

    .line 426
    .line 427
    .line 428
    goto :goto_0

    .line 429
    :pswitch_d
    iget-object p0, p0, Lgkl;->a:Labug;

    .line 430
    .line 431
    check-cast p0, Luch;

    .line 432
    .line 433
    invoke-virtual {p0}, Luch;->a()Landroid/content/Context;

    .line 434
    .line 435
    .line 436
    move-result-object p0

    .line 437
    new-instance v1, Lmmf;

    .line 438
    .line 439
    invoke-direct {v1, p0}, Lmmf;-><init>(Landroid/content/Context;)V

    .line 440
    .line 441
    .line 442
    goto :goto_0

    .line 443
    :pswitch_e
    iget-object p0, p0, Lgkl;->a:Labug;

    .line 444
    .line 445
    check-cast p0, Luch;

    .line 446
    .line 447
    invoke-virtual {p0}, Luch;->a()Landroid/content/Context;

    .line 448
    .line 449
    .line 450
    move-result-object p0

    .line 451
    const-string v0, "g2p-resource-packs"

    .line 452
    .line 453
    invoke-static {p0, v0}, Lksp;->b(Landroid/content/Context;Ljava/lang/String;)Lksp;

    .line 454
    .line 455
    .line 456
    move-result-object v1

    .line 457
    goto :goto_0

    .line 458
    :pswitch_f
    iget-object p0, p0, Lgkl;->a:Labug;

    .line 459
    .line 460
    check-cast p0, Luch;

    .line 461
    .line 462
    invoke-virtual {p0}, Luch;->a()Landroid/content/Context;

    .line 463
    .line 464
    .line 465
    move-result-object p0

    .line 466
    invoke-static {}, Lppx;->a()Lqhw;

    .line 467
    .line 468
    .line 469
    move-result-object v0

    .line 470
    new-instance v1, Lmbk;

    .line 471
    .line 472
    invoke-direct {v1, p0, v0}, Lmbk;-><init>(Landroid/content/Context;Lqhw;)V

    .line 473
    .line 474
    .line 475
    goto :goto_0

    .line 476
    :pswitch_10
    iget-object p0, p0, Lgkl;->a:Labug;

    .line 477
    .line 478
    check-cast p0, Luch;

    .line 479
    .line 480
    invoke-virtual {p0}, Luch;->a()Landroid/content/Context;

    .line 481
    .line 482
    .line 483
    new-instance v1, Lcom/google/android/apps/inputmethod/libs/nga/impl/corrections/CorrectionsControllerNative;

    .line 484
    .line 485
    invoke-direct {v1}, Ljava/lang/Object;-><init>()V

    .line 486
    .line 487
    .line 488
    goto :goto_0

    .line 489
    :pswitch_11
    iget-object p0, p0, Lgkl;->a:Labug;

    .line 490
    .line 491
    check-cast p0, Lgwt;

    .line 492
    .line 493
    invoke-virtual {p0}, Lgwt;->a()Lmbk;

    .line 494
    .line 495
    .line 496
    move-result-object p0

    .line 497
    new-instance v0, Lext;

    .line 498
    .line 499
    const/4 v1, 0x7

    .line 500
    invoke-direct {v0, v1}, Lext;-><init>(I)V

    .line 501
    .line 502
    .line 503
    const-string v1, "image-file-database.db"

    .line 504
    .line 505
    invoke-virtual {p0, v1, v2, v0}, Lmbk;->t(Ljava/lang/String;ZLacxs;)Lcom/google/android/apps/inputmethod/libs/expression/image/storage/ImageFileDatabase;

    .line 506
    .line 507
    .line 508
    move-result-object v1

    .line 509
    invoke-static {v1}, Lzws;->l(Ljava/lang/Object;)V

    .line 510
    .line 511
    .line 512
    goto :goto_0

    .line 513
    :pswitch_12
    iget-object p0, p0, Lgkl;->a:Labug;

    .line 514
    .line 515
    check-cast p0, Lfim;

    .line 516
    .line 517
    invoke-virtual {p0}, Lfim;->a()Lgna;

    .line 518
    .line 519
    .line 520
    move-result-object p0

    .line 521
    invoke-static {}, Lnqj;->c()Lycf;

    .line 522
    .line 523
    .line 524
    new-instance v1, Lfin;

    .line 525
    .line 526
    invoke-direct {v1, p0}, Lfin;-><init>(Lgna;)V

    .line 527
    .line 528
    .line 529
    goto :goto_0

    .line 530
    :pswitch_13
    iget-object p0, p0, Lgkl;->a:Labug;

    .line 531
    .line 532
    check-cast p0, Luch;

    .line 533
    .line 534
    invoke-virtual {p0}, Luch;->a()Landroid/content/Context;

    .line 535
    .line 536
    .line 537
    move-result-object p0

    .line 538
    invoke-static {}, Lfad;->a()Lgkj;

    .line 539
    .line 540
    .line 541
    move-result-object v0

    .line 542
    new-instance v1, Lgkk;

    .line 543
    .line 544
    invoke-direct {v1, p0, v0}, Lgkk;-><init>(Landroid/content/Context;Lgkj;)V

    .line 545
    .line 546
    .line 547
    :goto_0
    return-object v1

    .line 548
    nop

    .line 549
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
