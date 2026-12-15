.class public final synthetic Lfdr;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lwsj;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Lfdr;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lfdr;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final get()Ljava/lang/Object;
    .locals 6

    .line 1
    iget v0, p0, Lfdr;->$cid:I

    .line 2
    .line 3
    const v1, 0x7f140975

    .line 4
    .line 5
    .line 6
    const/4 v2, 0x1

    .line 7
    const/4 v3, 0x0

    .line 8
    packed-switch v0, :pswitch_data_0

    .line 9
    .line 10
    .line 11
    iget-object p0, p0, Lfdr;->a:Ljava/lang/Object;

    .line 12
    .line 13
    new-instance v0, Lnyp;

    .line 14
    .line 15
    check-cast p0, Landroid/content/Context;

    .line 16
    .line 17
    invoke-static {p0}, Landroid/accounts/AccountManager;->get(Landroid/content/Context;)Landroid/accounts/AccountManager;

    .line 18
    .line 19
    .line 20
    move-result-object v1

    .line 21
    new-instance v2, Limq;

    .line 22
    .line 23
    invoke-static {}, Limz;->a()Limz;

    .line 24
    .line 25
    .line 26
    move-result-object v3

    .line 27
    invoke-direct {v2, p0, v3}, Limq;-><init>(Landroid/content/Context;Limz;)V

    .line 28
    .line 29
    .line 30
    invoke-direct {v0, v1, v2}, Lnyp;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 31
    .line 32
    .line 33
    return-object v0

    .line 34
    :pswitch_0
    iget-object p0, p0, Lfdr;->a:Ljava/lang/Object;

    .line 35
    .line 36
    sget-object v0, Liky;->b:Liky;

    .line 37
    .line 38
    if-nez v0, :cond_c

    .line 39
    .line 40
    const-class v1, Liky;

    .line 41
    .line 42
    monitor-enter v1

    .line 43
    :try_start_0
    sget-object v0, Liky;->b:Liky;

    .line 44
    .line 45
    if-nez v0, :cond_0

    .line 46
    .line 47
    check-cast p0, Landroid/content/Context;

    .line 48
    .line 49
    invoke-virtual {p0}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 50
    .line 51
    .line 52
    move-result-object p0

    .line 53
    new-instance v0, Liky;

    .line 54
    .line 55
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 56
    .line 57
    .line 58
    move-result-object v2

    .line 59
    iget-object v2, v2, Lnqa;->d:Lycf;

    .line 60
    .line 61
    invoke-static {p0}, Lnqu;->y(Landroid/content/Context;)Lnqu;

    .line 62
    .line 63
    .line 64
    move-result-object v3

    .line 65
    new-instance v4, Limq;

    .line 66
    .line 67
    invoke-static {}, Limz;->a()Limz;

    .line 68
    .line 69
    .line 70
    move-result-object v5

    .line 71
    invoke-direct {v4, p0, v5}, Limq;-><init>(Landroid/content/Context;Limz;)V

    .line 72
    .line 73
    .line 74
    invoke-direct {v0, v2, v3, v4}, Liky;-><init>(Ljava/util/concurrent/Executor;Lnqu;Limq;)V

    .line 75
    .line 76
    .line 77
    sput-object v0, Liky;->b:Liky;

    .line 78
    .line 79
    :cond_0
    monitor-exit v1

    .line 80
    return-object v0

    .line 81
    :goto_0
    monitor-exit v1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 82
    throw p0

    .line 83
    :catchall_0
    move-exception p0

    .line 84
    goto :goto_0

    .line 85
    :pswitch_1
    iget-object p0, p0, Lfdr;->a:Ljava/lang/Object;

    .line 86
    .line 87
    sget-object v0, Lile;->b:Lile;

    .line 88
    .line 89
    if-nez v0, :cond_c

    .line 90
    .line 91
    const-class v1, Lile;

    .line 92
    .line 93
    monitor-enter v1

    .line 94
    :try_start_1
    sget-object v0, Lile;->b:Lile;

    .line 95
    .line 96
    if-nez v0, :cond_1

    .line 97
    .line 98
    check-cast p0, Landroid/content/Context;

    .line 99
    .line 100
    invoke-virtual {p0}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 101
    .line 102
    .line 103
    move-result-object p0

    .line 104
    new-instance v0, Lile;

    .line 105
    .line 106
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 107
    .line 108
    .line 109
    move-result-object v2

    .line 110
    iget-object v2, v2, Lnqa;->d:Lycf;

    .line 111
    .line 112
    invoke-static {p0}, Lqtv;->D(Landroid/content/Context;)Lqtv;

    .line 113
    .line 114
    .line 115
    move-result-object v3

    .line 116
    new-instance v4, Limq;

    .line 117
    .line 118
    invoke-static {}, Limz;->a()Limz;

    .line 119
    .line 120
    .line 121
    move-result-object v5

    .line 122
    invoke-direct {v4, p0, v5}, Limq;-><init>(Landroid/content/Context;Limz;)V

    .line 123
    .line 124
    .line 125
    invoke-direct {v0, v2, v3, v4}, Lile;-><init>(Ljava/util/concurrent/Executor;Lqtv;Limq;)V

    .line 126
    .line 127
    .line 128
    sput-object v0, Lile;->b:Lile;

    .line 129
    .line 130
    :cond_1
    monitor-exit v1

    .line 131
    return-object v0

    .line 132
    :goto_1
    monitor-exit v1
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 133
    throw p0

    .line 134
    :catchall_1
    move-exception p0

    .line 135
    goto :goto_1

    .line 136
    :pswitch_2
    iget-object p0, p0, Lfdr;->a:Ljava/lang/Object;

    .line 137
    .line 138
    check-cast p0, Landroid/content/Context;

    .line 139
    .line 140
    invoke-static {p0}, Lhac;->c(Landroid/content/Context;)Lhac;

    .line 141
    .line 142
    .line 143
    move-result-object v0

    .line 144
    return-object v0

    .line 145
    :pswitch_3
    iget-object p0, p0, Lfdr;->a:Ljava/lang/Object;

    .line 146
    .line 147
    check-cast p0, Lglo;

    .line 148
    .line 149
    iget-object v0, p0, Lglo;->d:Landroid/content/Context;

    .line 150
    .line 151
    invoke-static {v0}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 152
    .line 153
    .line 154
    move-result-object v0

    .line 155
    invoke-virtual {v0, v1, v3}, Lcgm;->x(IZ)Z

    .line 156
    .line 157
    .line 158
    move-result v0

    .line 159
    if-nez v0, :cond_2

    .line 160
    .line 161
    sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 162
    .line 163
    return-object v0

    .line 164
    :cond_2
    iget-object p0, p0, Lglo;->c:Lrfj;

    .line 165
    .line 166
    invoke-virtual {p0}, Lrfj;->f()Z

    .line 167
    .line 168
    .line 169
    move-result p0

    .line 170
    if-nez p0, :cond_3

    .line 171
    .line 172
    sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 173
    .line 174
    return-object v0

    .line 175
    :cond_3
    sget-object p0, Lgjf;->i:Lomh;

    .line 176
    .line 177
    invoke-interface {p0}, Lomh;->g()Ljava/lang/Object;

    .line 178
    .line 179
    .line 180
    move-result-object p0

    .line 181
    move-object v0, p0

    .line 182
    check-cast v0, Ljava/lang/Boolean;

    .line 183
    .line 184
    return-object v0

    .line 185
    :pswitch_4
    iget-object p0, p0, Lfdr;->a:Ljava/lang/Object;

    .line 186
    .line 187
    check-cast p0, Lglo;

    .line 188
    .line 189
    iget-object v0, p0, Lglo;->d:Landroid/content/Context;

    .line 190
    .line 191
    invoke-static {v0}, Lnvz;->a(Landroid/content/Context;)Z

    .line 192
    .line 193
    .line 194
    move-result v0

    .line 195
    if-eqz v0, :cond_4

    .line 196
    .line 197
    iget-object p0, p0, Lglo;->b:Lrfj;

    .line 198
    .line 199
    invoke-virtual {p0}, Lrfj;->f()Z

    .line 200
    .line 201
    .line 202
    move-result p0

    .line 203
    if-nez p0, :cond_5

    .line 204
    .line 205
    :cond_4
    move v2, v3

    .line 206
    :cond_5
    invoke-static {v2}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 207
    .line 208
    .line 209
    move-result-object v0

    .line 210
    return-object v0

    .line 211
    :pswitch_5
    iget-object p0, p0, Lfdr;->a:Ljava/lang/Object;

    .line 212
    .line 213
    check-cast p0, Lglo;

    .line 214
    .line 215
    iget-object v0, p0, Lglo;->d:Landroid/content/Context;

    .line 216
    .line 217
    invoke-static {v0}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 218
    .line 219
    .line 220
    move-result-object v0

    .line 221
    invoke-virtual {v0, v1, v3}, Lcgm;->x(IZ)Z

    .line 222
    .line 223
    .line 224
    move-result v0

    .line 225
    if-eqz v0, :cond_6

    .line 226
    .line 227
    iget-object p0, p0, Lglo;->c:Lrfj;

    .line 228
    .line 229
    invoke-virtual {p0}, Lrfj;->f()Z

    .line 230
    .line 231
    .line 232
    move-result v3

    .line 233
    :cond_6
    invoke-static {v3}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 234
    .line 235
    .line 236
    move-result-object v0

    .line 237
    return-object v0

    .line 238
    :pswitch_6
    iget-object p0, p0, Lfdr;->a:Ljava/lang/Object;

    .line 239
    .line 240
    check-cast p0, Lglo;

    .line 241
    .line 242
    iget-object p0, p0, Lglo;->d:Landroid/content/Context;

    .line 243
    .line 244
    invoke-static {p0}, Lnvz;->a(Landroid/content/Context;)Z

    .line 245
    .line 246
    .line 247
    move-result p0

    .line 248
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 249
    .line 250
    .line 251
    move-result-object v0

    .line 252
    return-object v0

    .line 253
    :pswitch_7
    sget-object v0, Lgdh;->a:Ljava/util/regex/Pattern;

    .line 254
    .line 255
    iget-object p0, p0, Lfdr;->a:Ljava/lang/Object;

    .line 256
    .line 257
    check-cast p0, Landroid/content/Context;

    .line 258
    .line 259
    invoke-static {p0}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->getInstance(Landroid/content/Context;)Lcom/google/android/libraries/inputmethod/module/ModuleManager;

    .line 260
    .line 261
    .line 262
    move-result-object p0

    .line 263
    const-class v0, Lgjs;

    .line 264
    .line 265
    invoke-virtual {p0, v0}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->a(Ljava/lang/Class;)Lqkk;

    .line 266
    .line 267
    .line 268
    move-result-object p0

    .line 269
    move-object v0, p0

    .line 270
    check-cast v0, Lgjs;

    .line 271
    .line 272
    if-nez v0, :cond_c

    .line 273
    .line 274
    sget-object v0, Lgjr;->a:Lgjr;

    .line 275
    .line 276
    return-object v0

    .line 277
    :pswitch_8
    iget-object p0, p0, Lfdr;->a:Ljava/lang/Object;

    .line 278
    .line 279
    check-cast p0, Lfzz;

    .line 280
    .line 281
    iget-boolean v0, p0, Lfzz;->c:Z

    .line 282
    .line 283
    if-eqz v0, :cond_7

    .line 284
    .line 285
    invoke-virtual {p0}, Lfzz;->a()Lgai;

    .line 286
    .line 287
    .line 288
    move-result-object v0

    .line 289
    return-object v0

    .line 290
    :cond_7
    iget-object p0, p0, Lfzz;->a:Landroid/content/Context;

    .line 291
    .line 292
    invoke-static {p0}, Lfzq;->s(Landroid/content/Context;)Lfzq;

    .line 293
    .line 294
    .line 295
    move-result-object v0

    .line 296
    return-object v0

    .line 297
    :pswitch_9
    iget-object p0, p0, Lfdr;->a:Ljava/lang/Object;

    .line 298
    .line 299
    check-cast p0, Lfzz;

    .line 300
    .line 301
    iget-object p0, p0, Lfzz;->a:Landroid/content/Context;

    .line 302
    .line 303
    new-instance v0, Lgai;

    .line 304
    .line 305
    invoke-static {p0}, Lqbo;->a(Landroid/content/Context;)Lqbo;

    .line 306
    .line 307
    .line 308
    move-result-object v1

    .line 309
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 310
    .line 311
    .line 312
    move-result-object v2

    .line 313
    iget-object v2, v2, Lnqa;->d:Lycf;

    .line 314
    .line 315
    invoke-direct {v0, p0, v1, v2}, Lgai;-><init>(Landroid/content/Context;Lqbo;Lyce;)V

    .line 316
    .line 317
    .line 318
    return-object v0

    .line 319
    :pswitch_a
    sget v0, Lfyz;->a:I

    .line 320
    .line 321
    iget-object p0, p0, Lfdr;->a:Ljava/lang/Object;

    .line 322
    .line 323
    new-instance v0, Lgam;

    .line 324
    .line 325
    check-cast p0, Landroid/content/Context;

    .line 326
    .line 327
    invoke-direct {v0, p0}, Lgam;-><init>(Landroid/content/Context;)V

    .line 328
    .line 329
    .line 330
    return-object v0

    .line 331
    :pswitch_b
    iget-object p0, p0, Lfdr;->a:Ljava/lang/Object;

    .line 332
    .line 333
    check-cast p0, Landroid/content/Context;

    .line 334
    .line 335
    const-class v0, Lsgi;

    .line 336
    .line 337
    invoke-static {p0, v0}, Lzws;->n(Landroid/content/Context;Ljava/lang/Class;)Ljava/lang/Object;

    .line 338
    .line 339
    .line 340
    move-result-object p0

    .line 341
    check-cast p0, Lsgi;

    .line 342
    .line 343
    invoke-interface {p0}, Lsgi;->bh()Lsgf;

    .line 344
    .line 345
    .line 346
    move-result-object v0

    .line 347
    return-object v0

    .line 348
    :pswitch_c
    iget-object p0, p0, Lfdr;->a:Ljava/lang/Object;

    .line 349
    .line 350
    new-instance v0, Lfpl;

    .line 351
    .line 352
    check-cast p0, Landroid/content/Context;

    .line 353
    .line 354
    invoke-direct {v0, p0}, Lfpl;-><init>(Landroid/content/Context;)V

    .line 355
    .line 356
    .line 357
    return-object v0

    .line 358
    :pswitch_d
    iget-object p0, p0, Lfdr;->a:Ljava/lang/Object;

    .line 359
    .line 360
    sget v0, Lfdv;->a:I

    .line 361
    .line 362
    sget-object v0, Lfdq;->a:Lxhg;

    .line 363
    .line 364
    check-cast p0, Landroid/content/Context;

    .line 365
    .line 366
    invoke-static {p0}, Lpiq;->F(Landroid/content/Context;)Lpiq;

    .line 367
    .line 368
    .line 369
    invoke-static {}, Laakf;->l()Lpho;

    .line 370
    .line 371
    .line 372
    move-result-object p0

    .line 373
    if-nez p0, :cond_8

    .line 374
    .line 375
    sget-object p0, Lfdq;->a:Lxhg;

    .line 376
    .line 377
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 378
    .line 379
    .line 380
    move-result-object p0

    .line 381
    check-cast p0, Lxhd;

    .line 382
    .line 383
    const-string v0, "com/google/android/apps/inputmethod/latin/preference/defaultvalues/EnhancedVoiceTypingSettingUtil"

    .line 384
    .line 385
    const-string v1, "shouldEnableEnhancedVoiceTypingSettingByDefault"

    .line 386
    .line 387
    const/16 v3, 0x17

    .line 388
    .line 389
    const-string v4, "EnhancedVoiceTypingSettingUtil.java"

    .line 390
    .line 391
    invoke-interface {p0, v0, v1, v3, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 392
    .line 393
    .line 394
    move-result-object p0

    .line 395
    check-cast p0, Lxhd;

    .line 396
    .line 397
    const-string v0, "imeEntry is null, not updating setting default"

    .line 398
    .line 399
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 400
    .line 401
    .line 402
    goto :goto_2

    .line 403
    :cond_8
    invoke-interface {p0}, Lpho;->j()Lxaf;

    .line 404
    .line 405
    .line 406
    move-result-object p0

    .line 407
    invoke-virtual {p0}, Lxaf;->isEmpty()Z

    .line 408
    .line 409
    .line 410
    move-result p0

    .line 411
    if-nez p0, :cond_9

    .line 412
    .line 413
    sget-object p0, Lfdq;->b:Lomh;

    .line 414
    .line 415
    invoke-interface {p0}, Lomh;->g()Ljava/lang/Object;

    .line 416
    .line 417
    .line 418
    move-result-object p0

    .line 419
    check-cast p0, Ljava/lang/Boolean;

    .line 420
    .line 421
    invoke-virtual {p0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 422
    .line 423
    .line 424
    move-result p0

    .line 425
    if-nez p0, :cond_9

    .line 426
    .line 427
    move v2, v3

    .line 428
    :cond_9
    :goto_2
    invoke-static {v2}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 429
    .line 430
    .line 431
    move-result-object v0

    .line 432
    return-object v0

    .line 433
    :pswitch_e
    iget-object p0, p0, Lfdr;->a:Ljava/lang/Object;

    .line 434
    .line 435
    sget v0, Lfdv;->a:I

    .line 436
    .line 437
    sget-object v0, Loam;->b:Loam;

    .line 438
    .line 439
    check-cast p0, Landroid/content/Context;

    .line 440
    .line 441
    invoke-static {p0, v0}, Lpvr;->k(Landroid/content/Context;Loam;)Lpvm;

    .line 442
    .line 443
    .line 444
    move-result-object v0

    .line 445
    invoke-static {p0, v0}, Lpvr;->o(Landroid/content/Context;Lpvm;)Ljava/lang/String;

    .line 446
    .line 447
    .line 448
    move-result-object v0

    .line 449
    return-object v0

    .line 450
    :pswitch_f
    iget-object p0, p0, Lfdr;->a:Ljava/lang/Object;

    .line 451
    .line 452
    sget v0, Lfdv;->a:I

    .line 453
    .line 454
    sget-object v0, Loam;->a:Loam;

    .line 455
    .line 456
    check-cast p0, Landroid/content/Context;

    .line 457
    .line 458
    invoke-static {p0, v0}, Lpvr;->k(Landroid/content/Context;Loam;)Lpvm;

    .line 459
    .line 460
    .line 461
    move-result-object v0

    .line 462
    invoke-static {p0, v0}, Lpvr;->o(Landroid/content/Context;Lpvm;)Ljava/lang/String;

    .line 463
    .line 464
    .line 465
    move-result-object v0

    .line 466
    goto :goto_3

    .line 467
    :pswitch_10
    sget v0, Lfdv;->a:I

    .line 468
    .line 469
    sget-object v0, Loaq;->a:Lomh;

    .line 470
    .line 471
    invoke-static {}, Loap;->a()Loam;

    .line 472
    .line 473
    .line 474
    move-result-object v0

    .line 475
    sget-object v1, Loaq;->h:Lxaf;

    .line 476
    .line 477
    invoke-virtual {v1, v0}, Lxaf;->contains(Ljava/lang/Object;)Z

    .line 478
    .line 479
    .line 480
    move-result v0

    .line 481
    if-nez v0, :cond_a

    .line 482
    .line 483
    iget-object p0, p0, Lfdr;->a:Ljava/lang/Object;

    .line 484
    .line 485
    check-cast p0, Landroid/content/Context;

    .line 486
    .line 487
    invoke-virtual {p0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 488
    .line 489
    .line 490
    move-result-object p0

    .line 491
    const v0, 0x7f050048

    .line 492
    .line 493
    .line 494
    invoke-virtual {p0, v0}, Landroid/content/res/Resources;->getBoolean(I)Z

    .line 495
    .line 496
    .line 497
    move-result p0

    .line 498
    if-nez p0, :cond_a

    .line 499
    .line 500
    move v2, v3

    .line 501
    :cond_a
    invoke-static {v2}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 502
    .line 503
    .line 504
    move-result-object v0

    .line 505
    goto :goto_3

    .line 506
    :pswitch_11
    sget v0, Lfdv;->a:I

    .line 507
    .line 508
    invoke-static {}, Loaq;->b()Z

    .line 509
    .line 510
    .line 511
    move-result v0

    .line 512
    if-nez v0, :cond_b

    .line 513
    .line 514
    iget-object p0, p0, Lfdr;->a:Ljava/lang/Object;

    .line 515
    .line 516
    check-cast p0, Landroid/content/Context;

    .line 517
    .line 518
    invoke-virtual {p0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 519
    .line 520
    .line 521
    move-result-object p0

    .line 522
    const v0, 0x7f050061

    .line 523
    .line 524
    .line 525
    invoke-virtual {p0, v0}, Landroid/content/res/Resources;->getBoolean(I)Z

    .line 526
    .line 527
    .line 528
    move-result p0

    .line 529
    if-nez p0, :cond_b

    .line 530
    .line 531
    move v2, v3

    .line 532
    :cond_b
    invoke-static {v2}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 533
    .line 534
    .line 535
    move-result-object v0

    .line 536
    goto :goto_3

    .line 537
    :pswitch_12
    sget-object v0, Leuw;->a:Lxhg;

    .line 538
    .line 539
    new-instance v0, Lrfu;

    .line 540
    .line 541
    const/4 v1, -0x1

    .line 542
    invoke-direct {v0, v1}, Lrfu;-><init>(I)V

    .line 543
    .line 544
    .line 545
    const-string v1, "ENTER_PREF_HEADER"

    .line 546
    .line 547
    const v2, 0x7f140a6d

    .line 548
    .line 549
    .line 550
    invoke-virtual {v0, v1, v2}, Lrfu;->putExtra(Ljava/lang/String;I)Landroid/content/Intent;

    .line 551
    .line 552
    .line 553
    iget-object p0, p0, Lfdr;->a:Ljava/lang/Object;

    .line 554
    .line 555
    check-cast p0, Landroid/content/Context;

    .line 556
    .line 557
    const-class v1, Lcom/google/android/apps/inputmethod/latin/preference/SettingsActivity;

    .line 558
    .line 559
    invoke-virtual {v0, p0, v1}, Lrfu;->setClass(Landroid/content/Context;Ljava/lang/Class;)Landroid/content/Intent;

    .line 560
    .line 561
    .line 562
    move-result-object v0

    .line 563
    goto :goto_3

    .line 564
    :pswitch_13
    sget v0, Lfdv;->a:I

    .line 565
    .line 566
    iget-object p0, p0, Lfdr;->a:Ljava/lang/Object;

    .line 567
    .line 568
    check-cast p0, Lqzm;

    .line 569
    .line 570
    const-string v0, "PREF_FAST_ACCESS_BAR_SHOWN"

    .line 571
    .line 572
    invoke-virtual {p0, v0, v3, v3}, Lqzm;->am(Ljava/lang/String;ZZ)Z

    .line 573
    .line 574
    .line 575
    move-result p0

    .line 576
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 577
    .line 578
    .line 579
    move-result-object v0

    .line 580
    :cond_c
    :goto_3
    return-object v0

    .line 581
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
