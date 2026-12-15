.class public final synthetic Ltci;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lwqz;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;

.field public final synthetic b:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;I)V
    .locals 0

    .line 14
    iput p3, p0, Ltci;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Ltci;->b:Ljava/lang/Object;

    iput-object p2, p0, Ltci;->a:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V
    .locals 0

    .line 13
    iput p3, p0, Ltci;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Ltci;->a:Ljava/lang/Object;

    iput-object p2, p0, Ltci;->b:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/String;I)V
    .locals 0

    .line 1
    iput p2, p0, Ltci;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Ltci;->b:Ljava/lang/Object;

    .line 7
    .line 8
    const-string p1, ""

    .line 9
    .line 10
    iput-object p1, p0, Ltci;->a:Ljava/lang/Object;

    .line 11
    .line 12
    return-void
.end method


# virtual methods
.method public final apply(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 17

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    iget v0, v1, Ltci;->$cid:I

    .line 4
    .line 5
    const/4 v2, 0x2

    .line 6
    const/4 v3, 0x4

    .line 7
    const/4 v4, 0x3

    .line 8
    const/4 v5, 0x0

    .line 9
    const/4 v6, 0x0

    .line 10
    const/4 v7, 0x1

    .line 11
    packed-switch v0, :pswitch_data_0

    .line 12
    .line 13
    .line 14
    move-object/from16 v0, p1

    .line 15
    .line 16
    check-cast v0, Labza;

    .line 17
    .line 18
    iget-object v2, v1, Ltci;->b:Ljava/lang/Object;

    .line 19
    .line 20
    iget-object v1, v1, Ltci;->a:Ljava/lang/Object;

    .line 21
    .line 22
    check-cast v1, Lacce;

    .line 23
    .line 24
    check-cast v2, Labyz;

    .line 25
    .line 26
    invoke-static {v0, v1, v2}, Lyxc;->k(Labza;Lacce;Labyz;)Lzwz;

    .line 27
    .line 28
    .line 29
    move-result-object v5

    .line 30
    return-object v5

    .line 31
    :pswitch_0
    move-object/from16 v0, p1

    .line 32
    .line 33
    check-cast v0, Ltzj;

    .line 34
    .line 35
    iget-object v2, v1, Ltci;->a:Ljava/lang/Object;

    .line 36
    .line 37
    iget-object v1, v1, Ltci;->b:Ljava/lang/Object;

    .line 38
    .line 39
    invoke-static {v2}, Lwrk;->i(Ljava/lang/Object;)Lwrk;

    .line 40
    .line 41
    .line 42
    move-result-object v2

    .line 43
    check-cast v1, Landroid/net/Uri;

    .line 44
    .line 45
    invoke-static {v0, v1, v2}, Lylb;->g(Ltzj;Landroid/net/Uri;Lwrk;)Ltzj;

    .line 46
    .line 47
    .line 48
    move-result-object v5

    .line 49
    return-object v5

    .line 50
    :pswitch_1
    move-object/from16 v0, p1

    .line 51
    .line 52
    check-cast v0, Lved;

    .line 53
    .line 54
    iget-object v2, v1, Ltci;->b:Ljava/lang/Object;

    .line 55
    .line 56
    sget v3, Lvfg;->a:I

    .line 57
    .line 58
    sget-object v3, Lvec;->a:Lvec;

    .line 59
    .line 60
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 61
    .line 62
    .line 63
    iget-object v4, v0, Lved;->b:Laayf;

    .line 64
    .line 65
    invoke-interface {v4, v2}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 66
    .line 67
    .line 68
    move-result-object v4

    .line 69
    check-cast v4, Lvec;

    .line 70
    .line 71
    if-eqz v4, :cond_0

    .line 72
    .line 73
    move-object v3, v4

    .line 74
    :cond_0
    iget-object v1, v1, Ltci;->a:Ljava/lang/Object;

    .line 75
    .line 76
    invoke-virtual {v3}, Laaxe;->q()Laawz;

    .line 77
    .line 78
    .line 79
    move-result-object v3

    .line 80
    iget-object v4, v3, Laawz;->b:Laaxe;

    .line 81
    .line 82
    check-cast v4, Lvec;

    .line 83
    .line 84
    iget-object v4, v4, Lvec;->c:Laaxu;

    .line 85
    .line 86
    invoke-static {v4}, Lj$/util/DesugarCollections;->unmodifiableList(Ljava/util/List;)Ljava/util/List;

    .line 87
    .line 88
    .line 89
    move-result-object v4

    .line 90
    invoke-interface {v4, v1}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 91
    .line 92
    .line 93
    move-result v4

    .line 94
    if-nez v4, :cond_1

    .line 95
    .line 96
    move-object v4, v1

    .line 97
    check-cast v4, Ljava/lang/String;

    .line 98
    .line 99
    invoke-virtual {v3, v4}, Laawz;->bh(Ljava/lang/String;)V

    .line 100
    .line 101
    .line 102
    :cond_1
    invoke-virtual {v0}, Laaxe;->q()Laawz;

    .line 103
    .line 104
    .line 105
    move-result-object v0

    .line 106
    invoke-virtual {v3}, Laawz;->O()V

    .line 107
    .line 108
    .line 109
    iget-object v4, v3, Laawz;->b:Laaxe;

    .line 110
    .line 111
    check-cast v4, Lvec;

    .line 112
    .line 113
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 114
    .line 115
    .line 116
    iget v5, v4, Lvec;->b:I

    .line 117
    .line 118
    or-int/2addr v5, v7

    .line 119
    iput v5, v4, Lvec;->b:I

    .line 120
    .line 121
    check-cast v1, Ljava/lang/String;

    .line 122
    .line 123
    iput-object v1, v4, Lvec;->d:Ljava/lang/String;

    .line 124
    .line 125
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    .line 126
    .line 127
    .line 128
    move-result-object v1

    .line 129
    check-cast v1, Lvec;

    .line 130
    .line 131
    check-cast v2, Ljava/lang/String;

    .line 132
    .line 133
    invoke-virtual {v0, v2, v1}, Laawz;->bi(Ljava/lang/String;Lvec;)V

    .line 134
    .line 135
    .line 136
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 137
    .line 138
    .line 139
    move-result-object v0

    .line 140
    move-object v5, v0

    .line 141
    check-cast v5, Lved;

    .line 142
    .line 143
    return-object v5

    .line 144
    :pswitch_2
    move-object/from16 v0, p1

    .line 145
    .line 146
    check-cast v0, Lvbz;

    .line 147
    .line 148
    invoke-virtual {v0}, Laaxe;->q()Laawz;

    .line 149
    .line 150
    .line 151
    move-result-object v0

    .line 152
    check-cast v0, Laaxb;

    .line 153
    .line 154
    invoke-virtual {v0}, Laawz;->O()V

    .line 155
    .line 156
    .line 157
    iget-object v2, v0, Laaxb;->b:Laaxe;

    .line 158
    .line 159
    check-cast v2, Lvbz;

    .line 160
    .line 161
    iget-object v3, v1, Ltci;->a:Ljava/lang/Object;

    .line 162
    .line 163
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 164
    .line 165
    .line 166
    check-cast v3, Ladrf;

    .line 167
    .line 168
    iput-object v3, v2, Lvbz;->c:Ladrf;

    .line 169
    .line 170
    iget v3, v2, Lvbz;->b:I

    .line 171
    .line 172
    or-int/2addr v3, v7

    .line 173
    iput v3, v2, Lvbz;->b:I

    .line 174
    .line 175
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 176
    .line 177
    .line 178
    move-result-object v0

    .line 179
    check-cast v0, Lvbz;

    .line 180
    .line 181
    iget-object v1, v1, Ltci;->b:Ljava/lang/Object;

    .line 182
    .line 183
    check-cast v1, Lvql;

    .line 184
    .line 185
    iget-object v2, v1, Lvql;->d:Ljava/lang/Object;

    .line 186
    .line 187
    invoke-virtual {v2}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 188
    .line 189
    .line 190
    move-result-object v2

    .line 191
    invoke-virtual {v2}, Ljava/lang/Class;->getName()Ljava/lang/String;

    .line 192
    .line 193
    .line 194
    move-result-object v2

    .line 195
    filled-new-array {v2}, [Ljava/lang/String;

    .line 196
    .line 197
    .line 198
    move-result-object v2

    .line 199
    sget-object v3, Labwq;->a:Labwq;

    .line 200
    .line 201
    iget-object v3, v3, Labwq;->b:Labwr;

    .line 202
    .line 203
    sget-object v3, Labwr;->a:Lveg;

    .line 204
    .line 205
    iget-object v1, v1, Lvql;->b:Ljava/lang/Object;

    .line 206
    .line 207
    check-cast v1, Landroid/content/Context;

    .line 208
    .line 209
    invoke-virtual {v3, v1}, Lveg;->k(Landroid/content/Context;)Z

    .line 210
    .line 211
    .line 212
    move-result v3

    .line 213
    new-instance v4, Landroid/content/Intent;

    .line 214
    .line 215
    invoke-direct {v4}, Landroid/content/Intent;-><init>()V

    .line 216
    .line 217
    .line 218
    new-instance v6, Landroid/content/ComponentName;

    .line 219
    .line 220
    const-class v7, Lcom/google/android/libraries/performance/primes/transmitter/LifeboatReceiver;

    .line 221
    .line 222
    invoke-direct {v6, v1, v7}, Landroid/content/ComponentName;-><init>(Landroid/content/Context;Ljava/lang/Class;)V

    .line 223
    .line 224
    .line 225
    invoke-virtual {v4, v6}, Landroid/content/Intent;->setComponent(Landroid/content/ComponentName;)Landroid/content/Intent;

    .line 226
    .line 227
    .line 228
    invoke-virtual {v1}, Landroid/content/Context;->getPackageName()Ljava/lang/String;

    .line 229
    .line 230
    .line 231
    move-result-object v6

    .line 232
    invoke-virtual {v4, v6}, Landroid/content/Intent;->setPackage(Ljava/lang/String;)Landroid/content/Intent;

    .line 233
    .line 234
    .line 235
    const-string v6, "Transmitters"

    .line 236
    .line 237
    invoke-virtual {v4, v6, v2}, Landroid/content/Intent;->putExtra(Ljava/lang/String;[Ljava/lang/String;)Landroid/content/Intent;

    .line 238
    .line 239
    .line 240
    invoke-virtual {v0}, Laavp;->j()[B

    .line 241
    .line 242
    .line 243
    move-result-object v0

    .line 244
    const-string v2, "MetricSnapshot"

    .line 245
    .line 246
    invoke-virtual {v4, v2, v0}, Landroid/content/Intent;->putExtra(Ljava/lang/String;[B)Landroid/content/Intent;

    .line 247
    .line 248
    .line 249
    const-string v0, "EnableTimeout"

    .line 250
    .line 251
    invoke-virtual {v4, v0, v3}, Landroid/content/Intent;->putExtra(Ljava/lang/String;Z)Landroid/content/Intent;

    .line 252
    .line 253
    .line 254
    invoke-virtual {v1, v4}, Landroid/content/Context;->sendBroadcast(Landroid/content/Intent;)V

    .line 255
    .line 256
    .line 257
    return-object v5

    .line 258
    :pswitch_3
    move-object/from16 v0, p1

    .line 259
    .line 260
    check-cast v0, Ljava/lang/Void;

    .line 261
    .line 262
    iget-object v0, v1, Ltci;->a:Ljava/lang/Object;

    .line 263
    .line 264
    check-cast v0, Lwyx;

    .line 265
    .line 266
    invoke-virtual {v0, v6}, Lwyx;->get(I)Ljava/lang/Object;

    .line 267
    .line 268
    .line 269
    move-result-object v0

    .line 270
    check-cast v0, Ladoz;

    .line 271
    .line 272
    :goto_0
    iget-object v2, v1, Ltci;->b:Ljava/lang/Object;

    .line 273
    .line 274
    iget-object v3, v0, Ladoz;->c:Ljava/lang/String;

    .line 275
    .line 276
    iget-wide v8, v0, Ladoz;->g:J

    .line 277
    .line 278
    check-cast v2, Luxt;

    .line 279
    .line 280
    iget-object v2, v2, Luxt;->d:Lactd;

    .line 281
    .line 282
    invoke-interface {v2}, Lactd;->get()Ljava/lang/Object;

    .line 283
    .line 284
    .line 285
    move-result-object v2

    .line 286
    check-cast v2, Landroid/content/SharedPreferences;

    .line 287
    .line 288
    invoke-interface {v2}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences$Editor;

    .line 289
    .line 290
    .line 291
    move-result-object v2

    .line 292
    const-string v10, "lastExitProcessName"

    .line 293
    .line 294
    invoke-interface {v2, v10, v3}, Landroid/content/SharedPreferences$Editor;->putString(Ljava/lang/String;Ljava/lang/String;)Landroid/content/SharedPreferences$Editor;

    .line 295
    .line 296
    .line 297
    move-result-object v2

    .line 298
    const-string v3, "lastExitTimestamp"

    .line 299
    .line 300
    invoke-interface {v2, v3, v8, v9}, Landroid/content/SharedPreferences$Editor;->putLong(Ljava/lang/String;J)Landroid/content/SharedPreferences$Editor;

    .line 301
    .line 302
    .line 303
    move-result-object v2

    .line 304
    invoke-interface {v2}, Landroid/content/SharedPreferences$Editor;->commit()Z

    .line 305
    .line 306
    .line 307
    move-result v2

    .line 308
    if-nez v2, :cond_20

    .line 309
    .line 310
    add-int/2addr v6, v7

    .line 311
    if-lt v6, v4, :cond_2

    .line 312
    .line 313
    sget-object v0, Lusp;->a:Lxhg;

    .line 314
    .line 315
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 316
    .line 317
    .line 318
    move-result-object v0

    .line 319
    check-cast v0, Lxhd;

    .line 320
    .line 321
    const/16 v1, 0xdc

    .line 322
    .line 323
    const-string v2, "ApplicationExitMetricServiceImpl.java"

    .line 324
    .line 325
    const-string v3, "com/google/android/libraries/performance/primes/metrics/crash/applicationexit/ApplicationExitMetricServiceImpl"

    .line 326
    .line 327
    const-string v4, "updateLastRecordedAppExit"

    .line 328
    .line 329
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 330
    .line 331
    .line 332
    move-result-object v0

    .line 333
    check-cast v0, Lxhd;

    .line 334
    .line 335
    const-string v1, "Failed to persist most recent App Exit"

    .line 336
    .line 337
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 338
    .line 339
    .line 340
    return-object v5

    .line 341
    :cond_2
    goto :goto_0

    .line 342
    :pswitch_4
    move-object/from16 v0, p1

    .line 343
    .line 344
    check-cast v0, Lwrk;

    .line 345
    .line 346
    invoke-virtual {v0}, Lwrk;->f()Z

    .line 347
    .line 348
    .line 349
    move-result v2

    .line 350
    iget-object v3, v1, Ltci;->a:Ljava/lang/Object;

    .line 351
    .line 352
    if-eqz v2, :cond_3

    .line 353
    .line 354
    iget-object v1, v1, Ltci;->b:Ljava/lang/Object;

    .line 355
    .line 356
    invoke-virtual {v0}, Lwrk;->b()Ljava/lang/Object;

    .line 357
    .line 358
    .line 359
    move-result-object v0

    .line 360
    check-cast v0, Lutd;

    .line 361
    .line 362
    check-cast v1, Luxq;

    .line 363
    .line 364
    iget-object v1, v1, Luxq;->b:Ljava/util/Set;

    .line 365
    .line 366
    invoke-interface {v1}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 367
    .line 368
    .line 369
    move-result-object v1

    .line 370
    :goto_1
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 371
    .line 372
    .line 373
    move-result v2

    .line 374
    if-eqz v2, :cond_3

    .line 375
    .line 376
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 377
    .line 378
    .line 379
    move-result-object v2

    .line 380
    check-cast v2, Lutm;

    .line 381
    .line 382
    move-object v4, v3

    .line 383
    check-cast v4, Laawz;

    .line 384
    .line 385
    invoke-interface {v2, v0, v4}, Lutm;->a(Lutd;Laawz;)V

    .line 386
    .line 387
    .line 388
    goto :goto_1

    .line 389
    :cond_3
    check-cast v3, Laawz;

    .line 390
    .line 391
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    .line 392
    .line 393
    .line 394
    move-result-object v0

    .line 395
    move-object v5, v0

    .line 396
    check-cast v5, Ladoz;

    .line 397
    .line 398
    return-object v5

    .line 399
    :pswitch_5
    iget-object v0, v1, Ltci;->b:Ljava/lang/Object;

    .line 400
    .line 401
    check-cast v0, Ludb;

    .line 402
    .line 403
    iget-object v0, v0, Ludb;->a:Lucg;

    .line 404
    .line 405
    move-object/from16 v2, p1

    .line 406
    .line 407
    check-cast v2, Ltxz;

    .line 408
    .line 409
    invoke-virtual {v0}, Lucg;->d()J

    .line 410
    .line 411
    .line 412
    move-result-wide v3

    .line 413
    invoke-static {v3, v4}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 414
    .line 415
    .line 416
    move-result-object v0

    .line 417
    iget-object v5, v2, Ltxz;->c:Laazg;

    .line 418
    .line 419
    if-nez v5, :cond_4

    .line 420
    .line 421
    sget-object v5, Laazg;->a:Laazg;

    .line 422
    .line 423
    :cond_4
    invoke-static {v5}, Labak;->a(Laazg;)J

    .line 424
    .line 425
    .line 426
    move-result-wide v5

    .line 427
    invoke-static {v5, v6}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 428
    .line 429
    .line 430
    move-result-object v8

    .line 431
    invoke-virtual {v2}, Laaxe;->q()Laawz;

    .line 432
    .line 433
    .line 434
    move-result-object v9

    .line 435
    invoke-virtual {v0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 436
    .line 437
    .line 438
    invoke-static {v3, v4}, Labak;->b(J)Laazg;

    .line 439
    .line 440
    .line 441
    move-result-object v10

    .line 442
    invoke-virtual {v9}, Laawz;->O()V

    .line 443
    .line 444
    .line 445
    iget-object v11, v9, Laawz;->b:Laaxe;

    .line 446
    .line 447
    check-cast v11, Ltxz;

    .line 448
    .line 449
    invoke-static {v10}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 450
    .line 451
    .line 452
    iput-object v10, v11, Ltxz;->c:Laazg;

    .line 453
    .line 454
    iget v10, v11, Ltxz;->b:I

    .line 455
    .line 456
    or-int/2addr v10, v7

    .line 457
    iput v10, v11, Ltxz;->b:I

    .line 458
    .line 459
    invoke-virtual {v9}, Laawz;->J()Laaxe;

    .line 460
    .line 461
    .line 462
    move-result-object v9

    .line 463
    check-cast v9, Ltxz;

    .line 464
    .line 465
    iget v2, v2, Ltxz;->b:I

    .line 466
    .line 467
    and-int/2addr v2, v7

    .line 468
    if-eqz v2, :cond_5

    .line 469
    .line 470
    iget-object v1, v1, Ltci;->a:Ljava/lang/Object;

    .line 471
    .line 472
    invoke-virtual {v0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 473
    .line 474
    .line 475
    invoke-static {v3, v4}, Ludb;->f(J)J

    .line 476
    .line 477
    .line 478
    move-result-wide v2

    .line 479
    invoke-virtual {v8}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 480
    .line 481
    .line 482
    invoke-static {v5, v6}, Ludb;->f(J)J

    .line 483
    .line 484
    .line 485
    move-result-wide v4

    .line 486
    sub-long/2addr v2, v4

    .line 487
    sget-object v0, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 488
    .line 489
    const-wide/32 v4, 0x5265c00

    .line 490
    .line 491
    .line 492
    div-long/2addr v2, v4

    .line 493
    invoke-static {v2, v3}, Lxku;->aE(J)I

    .line 494
    .line 495
    .line 496
    move-result v0

    .line 497
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 498
    .line 499
    .line 500
    move-result-object v0

    .line 501
    invoke-static {v0}, Lwrk;->i(Ljava/lang/Object;)Lwrk;

    .line 502
    .line 503
    .line 504
    move-result-object v0

    .line 505
    check-cast v1, Ljava/util/concurrent/atomic/AtomicReference;

    .line 506
    .line 507
    invoke-virtual {v1, v0}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 508
    .line 509
    .line 510
    :cond_5
    move-object v5, v9

    .line 511
    return-object v5

    .line 512
    :pswitch_6
    move-object/from16 v0, p1

    .line 513
    .line 514
    check-cast v0, Ltyc;

    .line 515
    .line 516
    new-instance v2, Ljava/util/ArrayList;

    .line 517
    .line 518
    invoke-direct {v2}, Ljava/util/ArrayList;-><init>()V

    .line 519
    .line 520
    .line 521
    invoke-virtual {v0}, Laaxe;->q()Laawz;

    .line 522
    .line 523
    .line 524
    move-result-object v3

    .line 525
    iget-object v0, v0, Ltyc;->b:Laayf;

    .line 526
    .line 527
    invoke-static {v0}, Lj$/util/DesugarCollections;->unmodifiableMap(Ljava/util/Map;)Ljava/util/Map;

    .line 528
    .line 529
    .line 530
    move-result-object v0

    .line 531
    invoke-interface {v0}, Ljava/util/Map;->keySet()Ljava/util/Set;

    .line 532
    .line 533
    .line 534
    move-result-object v0

    .line 535
    invoke-interface {v0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 536
    .line 537
    .line 538
    move-result-object v4

    .line 539
    iget-object v5, v1, Ltci;->b:Ljava/lang/Object;

    .line 540
    .line 541
    :goto_2
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    .line 542
    .line 543
    .line 544
    move-result v0

    .line 545
    if-eqz v0, :cond_6

    .line 546
    .line 547
    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 548
    .line 549
    .line 550
    move-result-object v0

    .line 551
    move-object v6, v0

    .line 552
    check-cast v6, Ljava/lang/String;

    .line 553
    .line 554
    :try_start_0
    move-object v0, v5

    .line 555
    check-cast v0, Lubo;

    .line 556
    .line 557
    iget-object v0, v0, Lubo;->a:Landroid/content/Context;

    .line 558
    .line 559
    invoke-static {v6, v0}, Lvki;->R(Ljava/lang/String;Landroid/content/Context;)Ltya;

    .line 560
    .line 561
    .line 562
    move-result-object v0

    .line 563
    invoke-interface {v2, v0}, Ljava/util/List;->add(Ljava/lang/Object;)Z
    :try_end_0
    .catch Ludj; {:try_start_0 .. :try_end_0} :catch_0

    .line 564
    .line 565
    .line 566
    goto :goto_3

    .line 567
    :catch_0
    move-exception v0

    .line 568
    invoke-virtual {v3, v6}, Laawz;->bd(Ljava/lang/String;)V

    .line 569
    .line 570
    .line 571
    invoke-static {v6}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 572
    .line 573
    .line 574
    move-result-object v7

    .line 575
    const-string v8, "Failed to deserialize newFileKey:"

    .line 576
    .line 577
    invoke-virtual {v8, v7}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 578
    .line 579
    .line 580
    move-result-object v7

    .line 581
    invoke-static {v0, v7}, Lucy;->e(Ljava/lang/Throwable;Ljava/lang/String;)V

    .line 582
    .line 583
    .line 584
    const-string v0, "|"

    .line 585
    .line 586
    invoke-static {v0}, Lwsg;->d(Ljava/lang/String;)Lwsg;

    .line 587
    .line 588
    .line 589
    move-result-object v0

    .line 590
    invoke-virtual {v0, v6}, Lwsg;->l(Ljava/lang/CharSequence;)Ljava/util/List;

    .line 591
    .line 592
    .line 593
    move-result-object v0

    .line 594
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 595
    .line 596
    .line 597
    :goto_3
    goto :goto_2

    .line 598
    :cond_6
    iget-object v0, v1, Ltci;->a:Ljava/lang/Object;

    .line 599
    .line 600
    check-cast v0, Ljava/util/concurrent/atomic/AtomicReference;

    .line 601
    .line 602
    invoke-virtual {v0, v2}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 603
    .line 604
    .line 605
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    .line 606
    .line 607
    .line 608
    move-result-object v0

    .line 609
    move-object v5, v0

    .line 610
    check-cast v5, Ltyc;

    .line 611
    .line 612
    return-object v5

    .line 613
    :pswitch_7
    move-object/from16 v0, p1

    .line 614
    .line 615
    check-cast v0, Ltyc;

    .line 616
    .line 617
    invoke-virtual {v0}, Laaxe;->q()Laawz;

    .line 618
    .line 619
    .line 620
    move-result-object v0

    .line 621
    iget-object v2, v1, Ltci;->b:Ljava/lang/Object;

    .line 622
    .line 623
    iget-object v1, v1, Ltci;->a:Ljava/lang/Object;

    .line 624
    .line 625
    check-cast v1, Ljava/lang/String;

    .line 626
    .line 627
    check-cast v2, Ltyb;

    .line 628
    .line 629
    invoke-virtual {v0, v1, v2}, Laawz;->bc(Ljava/lang/String;Ltyb;)V

    .line 630
    .line 631
    .line 632
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 633
    .line 634
    .line 635
    move-result-object v0

    .line 636
    move-object v5, v0

    .line 637
    check-cast v5, Ltyc;

    .line 638
    .line 639
    return-object v5

    .line 640
    :pswitch_8
    move-object/from16 v0, p1

    .line 641
    .line 642
    check-cast v0, Ltyc;

    .line 643
    .line 644
    new-instance v2, Lwza;

    .line 645
    .line 646
    invoke-direct {v2, v3}, Lwza;-><init>(I)V

    .line 647
    .line 648
    .line 649
    iget-object v3, v1, Ltci;->a:Ljava/lang/Object;

    .line 650
    .line 651
    check-cast v3, Lxaf;

    .line 652
    .line 653
    invoke-virtual {v3}, Lxaf;->k()Lxfo;

    .line 654
    .line 655
    .line 656
    move-result-object v3

    .line 657
    :goto_4
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 658
    .line 659
    .line 660
    move-result v4

    .line 661
    if-eqz v4, :cond_8

    .line 662
    .line 663
    iget-object v4, v1, Ltci;->b:Ljava/lang/Object;

    .line 664
    .line 665
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 666
    .line 667
    .line 668
    move-result-object v5

    .line 669
    check-cast v5, Ltya;

    .line 670
    .line 671
    iget-object v7, v0, Ltyc;->b:Laayf;

    .line 672
    .line 673
    invoke-static {v7}, Lj$/util/DesugarCollections;->unmodifiableMap(Ljava/util/Map;)Ljava/util/Map;

    .line 674
    .line 675
    .line 676
    move-result-object v7

    .line 677
    check-cast v4, Lubo;

    .line 678
    .line 679
    iget-object v4, v4, Lubo;->a:Landroid/content/Context;

    .line 680
    .line 681
    invoke-static {v5, v4}, Lvki;->S(Ltya;Landroid/content/Context;)Ljava/lang/String;

    .line 682
    .line 683
    .line 684
    move-result-object v4

    .line 685
    invoke-interface {v7, v4}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 686
    .line 687
    .line 688
    move-result-object v4

    .line 689
    check-cast v4, Ltyb;

    .line 690
    .line 691
    if-eqz v4, :cond_7

    .line 692
    .line 693
    invoke-virtual {v2, v5, v4}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 694
    .line 695
    .line 696
    :cond_7
    goto :goto_4

    .line 697
    :cond_8
    invoke-virtual {v2, v6}, Lwza;->f(Z)Lwze;

    .line 698
    .line 699
    .line 700
    move-result-object v5

    .line 701
    return-object v5

    .line 702
    :pswitch_9
    move-object/from16 v0, p1

    .line 703
    .line 704
    check-cast v0, Ltxv;

    .line 705
    .line 706
    invoke-virtual {v0}, Laaxe;->q()Laawz;

    .line 707
    .line 708
    .line 709
    move-result-object v0

    .line 710
    iget-object v2, v1, Ltci;->b:Ljava/lang/Object;

    .line 711
    .line 712
    iget-object v1, v1, Ltci;->a:Ljava/lang/Object;

    .line 713
    .line 714
    check-cast v1, Ljava/lang/String;

    .line 715
    .line 716
    check-cast v2, Ltxq;

    .line 717
    .line 718
    invoke-virtual {v0, v1, v2}, Laawz;->ba(Ljava/lang/String;Ltxq;)V

    .line 719
    .line 720
    .line 721
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 722
    .line 723
    .line 724
    move-result-object v0

    .line 725
    move-object v5, v0

    .line 726
    check-cast v5, Ltxv;

    .line 727
    .line 728
    return-object v5

    .line 729
    :pswitch_a
    move-object/from16 v0, p1

    .line 730
    .line 731
    check-cast v0, Lwze;

    .line 732
    .line 733
    iget-object v2, v1, Ltci;->a:Ljava/lang/Object;

    .line 734
    .line 735
    check-cast v2, Lwze;

    .line 736
    .line 737
    invoke-virtual {v2}, Lwze;->js()Lxaf;

    .line 738
    .line 739
    .line 740
    move-result-object v2

    .line 741
    invoke-virtual {v2}, Lxaf;->k()Lxfo;

    .line 742
    .line 743
    .line 744
    move-result-object v2

    .line 745
    :goto_5
    iget-object v3, v1, Ltci;->b:Ljava/lang/Object;

    .line 746
    .line 747
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 748
    .line 749
    .line 750
    move-result v4

    .line 751
    if-eqz v4, :cond_a

    .line 752
    .line 753
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 754
    .line 755
    .line 756
    move-result-object v4

    .line 757
    check-cast v4, Ljava/util/Map$Entry;

    .line 758
    .line 759
    invoke-interface {v4}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 760
    .line 761
    .line 762
    move-result-object v5

    .line 763
    check-cast v5, Ltya;

    .line 764
    .line 765
    if-eqz v5, :cond_9

    .line 766
    .line 767
    invoke-virtual {v0, v5}, Lwze;->containsKey(Ljava/lang/Object;)Z

    .line 768
    .line 769
    .line 770
    move-result v7

    .line 771
    if-eqz v7, :cond_9

    .line 772
    .line 773
    invoke-interface {v4}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 774
    .line 775
    .line 776
    move-result-object v4

    .line 777
    check-cast v4, Ltxn;

    .line 778
    .line 779
    invoke-virtual {v0, v5}, Lwze;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 780
    .line 781
    .line 782
    move-result-object v5

    .line 783
    check-cast v5, Landroid/net/Uri;

    .line 784
    .line 785
    check-cast v3, Lwza;

    .line 786
    .line 787
    invoke-virtual {v3, v4, v5}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 788
    .line 789
    .line 790
    :cond_9
    goto :goto_5

    .line 791
    :cond_a
    check-cast v3, Lwza;

    .line 792
    .line 793
    invoke-virtual {v3, v6}, Lwza;->f(Z)Lwze;

    .line 794
    .line 795
    .line 796
    move-result-object v5

    .line 797
    return-object v5

    .line 798
    :pswitch_b
    move-object/from16 v0, p1

    .line 799
    .line 800
    check-cast v0, Lwze;

    .line 801
    .line 802
    iget-object v3, v1, Ltci;->b:Ljava/lang/Object;

    .line 803
    .line 804
    iget-object v1, v1, Ltci;->a:Ljava/lang/Object;

    .line 805
    .line 806
    :try_start_1
    move-object v5, v1

    .line 807
    check-cast v5, Lubv;

    .line 808
    .line 809
    move-object v8, v3

    .line 810
    check-cast v8, Ltxq;

    .line 811
    .line 812
    invoke-virtual {v5, v8}, Lubv;->l(Ltxq;)Lwze;

    .line 813
    .line 814
    .line 815
    move-result-object v5
    :try_end_1
    .catch Ljava/lang/IllegalArgumentException; {:try_start_1 .. :try_end_1} :catch_1

    .line 816
    check-cast v1, Lubv;

    .line 817
    .line 818
    invoke-virtual {v1, v5, v0}, Lubv;->m(Lwze;Lwze;)Lwze;

    .line 819
    .line 820
    .line 821
    move-result-object v0

    .line 822
    check-cast v3, Ltxq;

    .line 823
    .line 824
    iget-object v1, v3, Ltxq;->o:Laaxu;

    .line 825
    .line 826
    invoke-interface {v1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 827
    .line 828
    .line 829
    move-result-object v1

    .line 830
    :goto_6
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 831
    .line 832
    .line 833
    move-result v5

    .line 834
    if-eqz v5, :cond_c

    .line 835
    .line 836
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 837
    .line 838
    .line 839
    move-result-object v5

    .line 840
    check-cast v5, Ltxn;

    .line 841
    .line 842
    invoke-virtual {v0, v5}, Lwze;->containsKey(Ljava/lang/Object;)Z

    .line 843
    .line 844
    .line 845
    move-result v8

    .line 846
    if-nez v8, :cond_b

    .line 847
    .line 848
    iget-object v0, v3, Ltxq;->d:Ljava/lang/String;

    .line 849
    .line 850
    iget-object v1, v5, Ltxn;->c:Ljava/lang/String;

    .line 851
    .line 852
    new-array v3, v4, [Ljava/lang/Object;

    .line 853
    .line 854
    const-string v4, "FileGroupManager"

    .line 855
    .line 856
    aput-object v4, v3, v6

    .line 857
    .line 858
    aput-object v0, v3, v7

    .line 859
    .line 860
    aput-object v1, v3, v2

    .line 861
    .line 862
    sget v0, Lucy;->a:I

    .line 863
    .line 864
    sget-object v0, Lucx;->a:Lxhg;

    .line 865
    .line 866
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 867
    .line 868
    .line 869
    move-result-object v1

    .line 870
    check-cast v1, Lxhd;

    .line 871
    .line 872
    const/16 v2, 0xb2

    .line 873
    .line 874
    const-string v4, "LogUtil.java"

    .line 875
    .line 876
    const-string v5, "com/google/android/libraries/mdi/download/internal/logging/LogUtil"

    .line 877
    .line 878
    const-string v6, "w"

    .line 879
    .line 880
    invoke-interface {v1, v5, v6, v2, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 881
    .line 882
    .line 883
    move-result-object v1

    .line 884
    check-cast v1, Lxhd;

    .line 885
    .line 886
    const-string v2, "%s: Detected corruption of isolated structure for group %s %s"

    .line 887
    .line 888
    invoke-interface {v1, v2, v3}, Lxhd;->W(Ljava/lang/String;[Ljava/lang/Object;)V

    .line 889
    .line 890
    .line 891
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 892
    .line 893
    .line 894
    move-result-object v0

    .line 895
    check-cast v0, Lxhd;

    .line 896
    .line 897
    invoke-interface {v0}, Lxhd;->X()Z

    .line 898
    .line 899
    .line 900
    sget-object v5, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 901
    .line 902
    return-object v5

    .line 903
    :cond_b
    goto :goto_6

    .line 904
    :cond_c
    sget-object v5, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 905
    .line 906
    return-object v5

    .line 907
    :catch_1
    move-exception v0

    .line 908
    check-cast v1, Lubv;

    .line 909
    .line 910
    iget-object v1, v1, Lubv;->l:Ljava/lang/Object;

    .line 911
    .line 912
    invoke-interface {v1}, Ltxg;->x()V

    .line 913
    .line 914
    .line 915
    throw v0

    .line 916
    :pswitch_c
    move-object/from16 v0, p1

    .line 917
    .line 918
    check-cast v0, Ljava/lang/Boolean;

    .line 919
    .line 920
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 921
    .line 922
    .line 923
    move-result v0

    .line 924
    if-eqz v0, :cond_d

    .line 925
    .line 926
    iget-object v0, v1, Ltci;->a:Ljava/lang/Object;

    .line 927
    .line 928
    check-cast v0, Ljava/util/concurrent/atomic/AtomicInteger;

    .line 929
    .line 930
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicInteger;->getAndIncrement()I

    .line 931
    .line 932
    .line 933
    return-object v5

    .line 934
    :cond_d
    iget-object v0, v1, Ltci;->b:Ljava/lang/Object;

    .line 935
    .line 936
    const-string v1, "%s: Unsubscribe from file %s failed!"

    .line 937
    .line 938
    const-string v2, "ExpirationHandler"

    .line 939
    .line 940
    invoke-static {v1, v2, v0}, Lucy;->c(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 941
    .line 942
    .line 943
    return-object v5

    .line 944
    :pswitch_d
    move-object/from16 v0, p1

    .line 945
    .line 946
    check-cast v0, Ljava/util/List;

    .line 947
    .line 948
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 949
    .line 950
    .line 951
    move-result-object v0

    .line 952
    iget-object v2, v1, Ltci;->b:Ljava/lang/Object;

    .line 953
    .line 954
    :goto_7
    iget-object v5, v1, Ltci;->a:Ljava/lang/Object;

    .line 955
    .line 956
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 957
    .line 958
    .line 959
    move-result v3

    .line 960
    if-eqz v3, :cond_20

    .line 961
    .line 962
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 963
    .line 964
    .line 965
    move-result-object v3

    .line 966
    check-cast v3, Luce;

    .line 967
    .line 968
    iget-object v3, v3, Luce;->b:Ltxq;

    .line 969
    .line 970
    invoke-static {v3}, Lvki;->ab(Ltxq;)Z

    .line 971
    .line 972
    .line 973
    move-result v4

    .line 974
    if-eqz v4, :cond_e

    .line 975
    .line 976
    iget-object v4, v3, Ltxq;->o:Laaxu;

    .line 977
    .line 978
    invoke-interface {v4}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 979
    .line 980
    .line 981
    move-result-object v4

    .line 982
    :goto_8
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    .line 983
    .line 984
    .line 985
    move-result v6

    .line 986
    if-eqz v6, :cond_e

    .line 987
    .line 988
    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 989
    .line 990
    .line 991
    move-result-object v6

    .line 992
    check-cast v6, Ltxn;

    .line 993
    .line 994
    :try_start_2
    move-object v7, v2

    .line 995
    check-cast v7, Lucv;

    .line 996
    .line 997
    iget-object v7, v7, Lucv;->g:Ljava/lang/Object;

    .line 998
    .line 999
    move-object v8, v2

    .line 1000
    check-cast v8, Lucv;

    .line 1001
    .line 1002
    iget-object v8, v8, Lucv;->f:Ljava/lang/Object;

    .line 1003
    .line 1004
    move-object v9, v2

    .line 1005
    check-cast v9, Lucv;

    .line 1006
    .line 1007
    iget-object v9, v9, Lucv;->i:Ljava/lang/Object;

    .line 1008
    .line 1009
    invoke-interface {v9}, Ltxg;->x()V

    .line 1010
    .line 1011
    .line 1012
    check-cast v8, Lwrk;

    .line 1013
    .line 1014
    check-cast v7, Landroid/content/Context;

    .line 1015
    .line 1016
    invoke-static {v7, v8, v3}, Lvki;->ad(Landroid/content/Context;Lwrk;Ltxq;)Landroid/net/Uri;

    .line 1017
    .line 1018
    .line 1019
    move-result-object v7

    .line 1020
    invoke-static {v7, v6}, Lvki;->ac(Landroid/net/Uri;Ltxn;)Landroid/net/Uri;

    .line 1021
    .line 1022
    .line 1023
    move-result-object v6

    .line 1024
    invoke-interface {v5, v6}, Ljava/util/List;->add(Ljava/lang/Object;)Z
    :try_end_2
    .catch Ljava/lang/IllegalArgumentException; {:try_start_2 .. :try_end_2} :catch_2

    .line 1025
    .line 1026
    .line 1027
    goto :goto_8

    .line 1028
    :catch_2
    move-exception v0

    .line 1029
    check-cast v2, Lucv;

    .line 1030
    .line 1031
    iget-object v1, v2, Lucv;->i:Ljava/lang/Object;

    .line 1032
    .line 1033
    invoke-interface {v1}, Ltxg;->x()V

    .line 1034
    .line 1035
    .line 1036
    throw v0

    .line 1037
    :cond_e
    goto :goto_7

    .line 1038
    :pswitch_e
    move-object/from16 v0, p1

    .line 1039
    .line 1040
    check-cast v0, Lcwj;

    .line 1041
    .line 1042
    iget-object v2, v1, Ltci;->a:Ljava/lang/Object;

    .line 1043
    .line 1044
    check-cast v2, Ljava/lang/String;

    .line 1045
    .line 1046
    invoke-virtual {v0, v2}, Lcwj;->a(Ljava/lang/String;)Lcwd;

    .line 1047
    .line 1048
    .line 1049
    move-result-object v5

    .line 1050
    const-string v0, "Cancel work: name="

    .line 1051
    .line 1052
    invoke-virtual {v0, v2}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 1053
    .line 1054
    .line 1055
    move-result-object v0

    .line 1056
    iget-object v1, v1, Ltci;->b:Ljava/lang/Object;

    .line 1057
    .line 1058
    check-cast v1, Ltsp;

    .line 1059
    .line 1060
    invoke-virtual {v1, v5, v0}, Ltsp;->i(Lcwd;Ljava/lang/String;)V

    .line 1061
    .line 1062
    .line 1063
    return-object v5

    .line 1064
    :pswitch_f
    move-object/from16 v0, p1

    .line 1065
    .line 1066
    check-cast v0, Lvkq;

    .line 1067
    .line 1068
    iget-object v2, v0, Lvkq;->b:Laaxu;

    .line 1069
    .line 1070
    invoke-interface {v2}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 1071
    .line 1072
    .line 1073
    move-result-object v2

    .line 1074
    :goto_9
    iget-object v3, v1, Ltci;->a:Ljava/lang/Object;

    .line 1075
    .line 1076
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 1077
    .line 1078
    .line 1079
    move-result v4

    .line 1080
    if-eqz v4, :cond_10

    .line 1081
    .line 1082
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 1083
    .line 1084
    .line 1085
    move-result-object v4

    .line 1086
    check-cast v4, Lvkp;

    .line 1087
    .line 1088
    iget-object v5, v4, Lvkp;->e:Ljava/lang/String;

    .line 1089
    .line 1090
    invoke-virtual {v5, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 1091
    .line 1092
    .line 1093
    move-result v5

    .line 1094
    if-eqz v5, :cond_f

    .line 1095
    .line 1096
    iget-object v0, v1, Ltci;->b:Ljava/lang/Object;

    .line 1097
    .line 1098
    iget v1, v4, Lvkp;->f:I

    .line 1099
    .line 1100
    check-cast v3, Ljava/lang/String;

    .line 1101
    .line 1102
    invoke-static {v3, v1}, Ltip;->j(Ljava/lang/String;I)V

    .line 1103
    .line 1104
    .line 1105
    new-instance v1, Laaxn;

    .line 1106
    .line 1107
    iget-object v2, v4, Lvkp;->g:Laaxl;

    .line 1108
    .line 1109
    sget-object v3, Lvkp;->a:Laaxm;

    .line 1110
    .line 1111
    invoke-direct {v1, v2, v3}, Laaxn;-><init>(Laaxl;Laaxm;)V

    .line 1112
    .line 1113
    .line 1114
    sget-object v2, Labbm;->c:Labbm;

    .line 1115
    .line 1116
    invoke-interface {v1, v2}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 1117
    .line 1118
    .line 1119
    move-result v1

    .line 1120
    check-cast v0, Ltip;

    .line 1121
    .line 1122
    invoke-virtual {v0, v1}, Ltip;->k(Z)V

    .line 1123
    .line 1124
    .line 1125
    sget-object v5, Lkzh;->b:Lkzh;

    .line 1126
    .line 1127
    return-object v5

    .line 1128
    :cond_f
    goto :goto_9

    .line 1129
    :cond_10
    iget-object v1, v0, Lvkq;->c:Laaxu;

    .line 1130
    .line 1131
    invoke-interface {v1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 1132
    .line 1133
    .line 1134
    move-result-object v1

    .line 1135
    :goto_a
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 1136
    .line 1137
    .line 1138
    move-result v2

    .line 1139
    if-eqz v2, :cond_12

    .line 1140
    .line 1141
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 1142
    .line 1143
    .line 1144
    move-result-object v2

    .line 1145
    check-cast v2, Lvkp;

    .line 1146
    .line 1147
    iget-object v2, v2, Lvkp;->e:Ljava/lang/String;

    .line 1148
    .line 1149
    invoke-virtual {v2, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 1150
    .line 1151
    .line 1152
    move-result v2

    .line 1153
    if-eqz v2, :cond_11

    .line 1154
    .line 1155
    sget-object v5, Lkzh;->c:Lkzh;

    .line 1156
    .line 1157
    return-object v5

    .line 1158
    :cond_11
    goto :goto_a

    .line 1159
    :cond_12
    iget-object v0, v0, Lvkq;->d:Laaxu;

    .line 1160
    .line 1161
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 1162
    .line 1163
    .line 1164
    move-result-object v0

    .line 1165
    :goto_b
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 1166
    .line 1167
    .line 1168
    move-result v1

    .line 1169
    if-eqz v1, :cond_14

    .line 1170
    .line 1171
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 1172
    .line 1173
    .line 1174
    move-result-object v1

    .line 1175
    check-cast v1, Lvkp;

    .line 1176
    .line 1177
    iget-object v1, v1, Lvkp;->e:Ljava/lang/String;

    .line 1178
    .line 1179
    invoke-virtual {v1, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 1180
    .line 1181
    .line 1182
    move-result v1

    .line 1183
    if-eqz v1, :cond_13

    .line 1184
    .line 1185
    sget-object v5, Lkzh;->h:Lkzh;

    .line 1186
    .line 1187
    return-object v5

    .line 1188
    :cond_13
    goto :goto_b

    .line 1189
    :cond_14
    sget-object v5, Lkzh;->d:Lkzh;

    .line 1190
    .line 1191
    return-object v5

    .line 1192
    :pswitch_10
    iget-object v0, v1, Ltci;->b:Ljava/lang/Object;

    .line 1193
    .line 1194
    check-cast v0, Lspx;

    .line 1195
    .line 1196
    iget-object v0, v0, Lspx;->a:Lkxw;

    .line 1197
    .line 1198
    move-object/from16 v2, p1

    .line 1199
    .line 1200
    check-cast v2, Lssf;

    .line 1201
    .line 1202
    iget v0, v0, Lkxw;->f:I

    .line 1203
    .line 1204
    invoke-static {v0}, Labkn;->b(I)Labkn;

    .line 1205
    .line 1206
    .line 1207
    move-result-object v0

    .line 1208
    if-nez v0, :cond_15

    .line 1209
    .line 1210
    sget-object v0, Labkn;->a:Labkn;

    .line 1211
    .line 1212
    :cond_15
    move-object v9, v0

    .line 1213
    iget-object v0, v1, Ltci;->a:Ljava/lang/Object;

    .line 1214
    .line 1215
    iget-object v11, v2, Lssf;->b:Lkxw;

    .line 1216
    .line 1217
    sget-object v10, Lkxw;->a:Lkxw;

    .line 1218
    .line 1219
    check-cast v0, Ltfz;

    .line 1220
    .line 1221
    iget-object v12, v0, Ltfz;->s:Ltki;

    .line 1222
    .line 1223
    iget-object v7, v0, Ltfz;->w:Lya;

    .line 1224
    .line 1225
    iget-object v8, v0, Ltfz;->b:Ljava/lang/String;

    .line 1226
    .line 1227
    invoke-virtual/range {v7 .. v12}, Lya;->t(Ljava/lang/String;Labkn;Lkxw;Lkxw;Ltki;)V

    .line 1228
    .line 1229
    .line 1230
    iget-object v1, v0, Ltfz;->s:Ltki;

    .line 1231
    .line 1232
    iget-object v12, v1, Ltki;->b:Lkxw;

    .line 1233
    .line 1234
    iget-object v13, v2, Lssf;->c:Lssh;

    .line 1235
    .line 1236
    iget-object v1, v2, Lssf;->a:Ljava/lang/String;

    .line 1237
    .line 1238
    new-instance v10, Ltki;

    .line 1239
    .line 1240
    invoke-static {v1}, Lj$/util/Optional;->of(Ljava/lang/Object;)Lj$/util/Optional;

    .line 1241
    .line 1242
    .line 1243
    move-result-object v14

    .line 1244
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    .line 1245
    .line 1246
    .line 1247
    move-result-object v15

    .line 1248
    const/16 v16, 0x0

    .line 1249
    .line 1250
    invoke-direct/range {v10 .. v16}, Ltki;-><init>(Lkxw;Lkxw;Lssh;Lj$/util/Optional;Lj$/util/Optional;Z)V

    .line 1251
    .line 1252
    .line 1253
    invoke-virtual {v0, v10}, Ltfz;->l(Ltki;)V

    .line 1254
    .line 1255
    .line 1256
    iget-object v0, v0, Ltfz;->e:Ltad;

    .line 1257
    .line 1258
    invoke-interface {v0, v11, v6}, Ltad;->z(Lkxw;Z)V

    .line 1259
    .line 1260
    .line 1261
    return-object v5

    .line 1262
    :pswitch_11
    move-object/from16 v0, p1

    .line 1263
    .line 1264
    check-cast v0, Ltbq;

    .line 1265
    .line 1266
    iget-object v2, v1, Ltci;->a:Ljava/lang/Object;

    .line 1267
    .line 1268
    check-cast v2, Lj$/util/Optional;

    .line 1269
    .line 1270
    invoke-virtual {v2}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 1271
    .line 1272
    .line 1273
    move-result-object v2

    .line 1274
    iget-object v1, v1, Ltci;->b:Ljava/lang/Object;

    .line 1275
    .line 1276
    move-object v3, v1

    .line 1277
    check-cast v3, Ltbk;

    .line 1278
    .line 1279
    iget-object v4, v3, Ltbk;->f:Lxyt;

    .line 1280
    .line 1281
    check-cast v2, Ltbj;

    .line 1282
    .line 1283
    invoke-virtual {v4, v2}, Lxyt;->c(Ltbj;)Z

    .line 1284
    .line 1285
    .line 1286
    move-result v2

    .line 1287
    if-eqz v2, :cond_20

    .line 1288
    .line 1289
    new-instance v2, Lsqg;

    .line 1290
    .line 1291
    const/16 v4, 0xd

    .line 1292
    .line 1293
    invoke-direct {v2, v1, v0, v4, v5}, Lsqg;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 1294
    .line 1295
    .line 1296
    const-string v0, "sending incremental UI"

    .line 1297
    .line 1298
    invoke-virtual {v3, v0, v2}, Ltbk;->p(Ljava/lang/String;Ljava/lang/Runnable;)V

    .line 1299
    .line 1300
    .line 1301
    return-object v5

    .line 1302
    :pswitch_12
    move-object/from16 v0, p1

    .line 1303
    .line 1304
    check-cast v0, Lkze;

    .line 1305
    .line 1306
    iget-object v5, v0, Lkze;->b:Laaxu;

    .line 1307
    .line 1308
    invoke-interface {v5}, Ljava/util/List;->isEmpty()Z

    .line 1309
    .line 1310
    .line 1311
    move-result v5

    .line 1312
    if-eqz v5, :cond_16

    .line 1313
    .line 1314
    sget-object v5, Lxed;->a:Lwyx;

    .line 1315
    .line 1316
    return-object v5

    .line 1317
    :cond_16
    iget-object v5, v0, Lkze;->b:Laaxu;

    .line 1318
    .line 1319
    invoke-static {v5}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 1320
    .line 1321
    .line 1322
    move-result-object v5

    .line 1323
    new-instance v8, Lssl;

    .line 1324
    .line 1325
    const/16 v9, 0x12

    .line 1326
    .line 1327
    invoke-direct {v8, v9}, Lssl;-><init>(I)V

    .line 1328
    .line 1329
    .line 1330
    invoke-interface {v5, v8}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    .line 1331
    .line 1332
    .line 1333
    move-result-object v5

    .line 1334
    invoke-interface {v5}, Lj$/util/stream/Stream;->findFirst()Lj$/util/Optional;

    .line 1335
    .line 1336
    .line 1337
    move-result-object v5

    .line 1338
    new-instance v8, Lici;

    .line 1339
    .line 1340
    const/16 v9, 0xa

    .line 1341
    .line 1342
    invoke-direct {v8, v0, v9}, Lici;-><init>(Ljava/lang/Object;I)V

    .line 1343
    .line 1344
    .line 1345
    invoke-virtual {v5}, Lj$/util/Optional;->isPresent()Z

    .line 1346
    .line 1347
    .line 1348
    move-result v9

    .line 1349
    if-eq v7, v9, :cond_17

    .line 1350
    .line 1351
    move-object v8, v5

    .line 1352
    goto :goto_c

    .line 1353
    :cond_17
    invoke-virtual {v5}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 1354
    .line 1355
    .line 1356
    move-result-object v9

    .line 1357
    iget-object v8, v8, Lici;->a:Ljava/lang/Object;

    .line 1358
    .line 1359
    check-cast v9, Lkzg;

    .line 1360
    .line 1361
    check-cast v8, Lkze;

    .line 1362
    .line 1363
    iget-object v8, v8, Lkze;->b:Laaxu;

    .line 1364
    .line 1365
    invoke-static {v8}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 1366
    .line 1367
    .line 1368
    move-result-object v8

    .line 1369
    new-instance v10, Lref;

    .line 1370
    .line 1371
    const/16 v11, 0x10

    .line 1372
    .line 1373
    invoke-direct {v10, v9, v11}, Lref;-><init>(Ljava/lang/Object;I)V

    .line 1374
    .line 1375
    .line 1376
    invoke-interface {v8, v10}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    .line 1377
    .line 1378
    .line 1379
    move-result-object v8

    .line 1380
    sget-object v9, Lwwd;->a:Lj$/util/stream/Collector;

    .line 1381
    .line 1382
    invoke-interface {v8, v9}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 1383
    .line 1384
    .line 1385
    move-result-object v8

    .line 1386
    check-cast v8, Lwyx;

    .line 1387
    .line 1388
    invoke-static {v8}, Lj$/util/Optional;->ofNullable(Ljava/lang/Object;)Lj$/util/Optional;

    .line 1389
    .line 1390
    .line 1391
    move-result-object v8

    .line 1392
    :goto_c
    new-instance v9, Ljfb;

    .line 1393
    .line 1394
    invoke-direct {v9, v0, v4}, Ljfb;-><init>(Ljava/lang/Object;I)V

    .line 1395
    .line 1396
    .line 1397
    invoke-virtual {v8}, Lj$/util/Optional;->isPresent()Z

    .line 1398
    .line 1399
    .line 1400
    move-result v0

    .line 1401
    if-eq v7, v0, :cond_18

    .line 1402
    .line 1403
    iget-object v0, v9, Ljfb;->a:Ljava/lang/Object;

    .line 1404
    .line 1405
    check-cast v0, Lkze;

    .line 1406
    .line 1407
    iget-object v0, v0, Lkze;->b:Laaxu;

    .line 1408
    .line 1409
    invoke-static {v0}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 1410
    .line 1411
    .line 1412
    move-result-object v0

    .line 1413
    goto :goto_d

    .line 1414
    :cond_18
    invoke-virtual {v8}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 1415
    .line 1416
    .line 1417
    move-result-object v0

    .line 1418
    :goto_d
    iget-object v8, v1, Ltci;->b:Ljava/lang/Object;

    .line 1419
    .line 1420
    iget-object v1, v1, Ltci;->a:Ljava/lang/Object;

    .line 1421
    .line 1422
    check-cast v0, Lwyx;

    .line 1423
    .line 1424
    new-instance v9, Lwys;

    .line 1425
    .line 1426
    invoke-direct {v9, v3}, Lwym;-><init>(I)V

    .line 1427
    .line 1428
    .line 1429
    new-instance v3, Ltck;

    .line 1430
    .line 1431
    check-cast v1, Laalr;

    .line 1432
    .line 1433
    check-cast v8, Ltbx;

    .line 1434
    .line 1435
    invoke-direct {v3, v1, v8}, Ltck;-><init>(Laalr;Ltbx;)V

    .line 1436
    .line 1437
    .line 1438
    invoke-virtual {v5}, Lj$/util/Optional;->isPresent()Z

    .line 1439
    .line 1440
    .line 1441
    move-result v10

    .line 1442
    if-ne v7, v10, :cond_19

    .line 1443
    .line 1444
    invoke-virtual {v5}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 1445
    .line 1446
    .line 1447
    move-result-object v5

    .line 1448
    iget-object v10, v3, Ltck;->b:Laalr;

    .line 1449
    .line 1450
    iget-object v3, v3, Ltck;->a:Ltbx;

    .line 1451
    .line 1452
    check-cast v5, Lkzg;

    .line 1453
    .line 1454
    iget-object v10, v10, Laalr;->d:Ljava/lang/Object;

    .line 1455
    .line 1456
    check-cast v10, Limy;

    .line 1457
    .line 1458
    iget-object v3, v3, Ltbx;->d:Ljava/util/Locale;

    .line 1459
    .line 1460
    invoke-virtual {v10, v3, v5}, Limy;->o(Ljava/util/Locale;Lkzg;)Ltbu;

    .line 1461
    .line 1462
    .line 1463
    move-result-object v3

    .line 1464
    invoke-static {v3}, Lj$/util/Optional;->of(Ljava/lang/Object;)Lj$/util/Optional;

    .line 1465
    .line 1466
    .line 1467
    move-result-object v3

    .line 1468
    invoke-static {v3}, Lj$/util/Optional;->ofNullable(Ljava/lang/Object;)Lj$/util/Optional;

    .line 1469
    .line 1470
    .line 1471
    move-result-object v5

    .line 1472
    :cond_19
    new-instance v3, Ltcl;

    .line 1473
    .line 1474
    invoke-direct {v3, v1, v8}, Ltcl;-><init>(Laalr;Ltbx;)V

    .line 1475
    .line 1476
    .line 1477
    invoke-virtual {v5}, Lj$/util/Optional;->isPresent()Z

    .line 1478
    .line 1479
    .line 1480
    move-result v8

    .line 1481
    if-eq v7, v8, :cond_1b

    .line 1482
    .line 1483
    iget-object v5, v3, Ltcl;->b:Laalr;

    .line 1484
    .line 1485
    iget-object v3, v3, Ltcl;->a:Ltbx;

    .line 1486
    .line 1487
    iget-object v8, v5, Laalr;->c:Ljava/lang/Object;

    .line 1488
    .line 1489
    sget-object v10, Lkxr;->d:Lkxr;

    .line 1490
    .line 1491
    check-cast v8, Ltct;

    .line 1492
    .line 1493
    invoke-virtual {v8, v3, v10}, Ltct;->b(Ltbx;Lkxr;)I

    .line 1494
    .line 1495
    .line 1496
    move-result v8

    .line 1497
    if-ne v8, v2, :cond_1a

    .line 1498
    .line 1499
    iget-object v2, v5, Laalr;->d:Ljava/lang/Object;

    .line 1500
    .line 1501
    iget-object v3, v3, Ltbx;->d:Ljava/util/Locale;

    .line 1502
    .line 1503
    check-cast v2, Limy;

    .line 1504
    .line 1505
    invoke-virtual {v2, v3, v10}, Limy;->k(Ljava/util/Locale;Lkxr;)Ltbu;

    .line 1506
    .line 1507
    .line 1508
    move-result-object v2

    .line 1509
    invoke-static {v2}, Lj$/util/Optional;->of(Ljava/lang/Object;)Lj$/util/Optional;

    .line 1510
    .line 1511
    .line 1512
    move-result-object v2

    .line 1513
    goto :goto_e

    .line 1514
    :cond_1a
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    .line 1515
    .line 1516
    .line 1517
    move-result-object v2

    .line 1518
    goto :goto_e

    .line 1519
    :cond_1b
    invoke-virtual {v5}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 1520
    .line 1521
    .line 1522
    move-result-object v2

    .line 1523
    :goto_e
    check-cast v2, Lj$/util/Optional;

    .line 1524
    .line 1525
    invoke-virtual {v2}, Lj$/util/Optional;->isPresent()Z

    .line 1526
    .line 1527
    .line 1528
    move-result v3

    .line 1529
    if-eqz v3, :cond_1d

    .line 1530
    .line 1531
    invoke-virtual {v2}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 1532
    .line 1533
    .line 1534
    move-result-object v3

    .line 1535
    check-cast v3, Ltbu;

    .line 1536
    .line 1537
    invoke-virtual {v9, v3}, Lwys;->h(Ljava/lang/Object;)V

    .line 1538
    .line 1539
    .line 1540
    invoke-virtual {v2}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 1541
    .line 1542
    .line 1543
    move-result-object v3

    .line 1544
    check-cast v3, Ltbu;

    .line 1545
    .line 1546
    iget-object v3, v3, Ltbu;->a:Ljava/lang/String;

    .line 1547
    .line 1548
    invoke-virtual {v3}, Ljava/lang/String;->length()I

    .line 1549
    .line 1550
    .line 1551
    move-result v3

    .line 1552
    invoke-virtual {v2}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 1553
    .line 1554
    .line 1555
    move-result-object v5

    .line 1556
    check-cast v5, Ltbu;

    .line 1557
    .line 1558
    iget-object v5, v5, Ltbu;->c:Ltbt;

    .line 1559
    .line 1560
    sget-object v8, Ltbt;->d:Ltbt;

    .line 1561
    .line 1562
    if-ne v5, v8, :cond_1c

    .line 1563
    .line 1564
    invoke-virtual {v2}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 1565
    .line 1566
    .line 1567
    move-result-object v2

    .line 1568
    check-cast v2, Ltbu;

    .line 1569
    .line 1570
    iget-object v2, v2, Ltbu;->b:Ljava/lang/String;

    .line 1571
    .line 1572
    invoke-virtual {v2}, Ljava/lang/String;->length()I

    .line 1573
    .line 1574
    .line 1575
    move-result v2

    .line 1576
    add-int/2addr v2, v7

    .line 1577
    add-int/2addr v3, v2

    .line 1578
    :cond_1c
    move v2, v7

    .line 1579
    goto :goto_f

    .line 1580
    :cond_1d
    move v2, v6

    .line 1581
    move v3, v2

    .line 1582
    :goto_f
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 1583
    .line 1584
    .line 1585
    move-result v5

    .line 1586
    :goto_10
    if-ge v6, v5, :cond_1f

    .line 1587
    .line 1588
    invoke-interface {v0, v6}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 1589
    .line 1590
    .line 1591
    move-result-object v8

    .line 1592
    check-cast v8, Lkzg;

    .line 1593
    .line 1594
    iget-object v10, v8, Lkzg;->c:Ljava/lang/String;

    .line 1595
    .line 1596
    invoke-virtual {v10}, Ljava/lang/String;->length()I

    .line 1597
    .line 1598
    .line 1599
    move-result v10

    .line 1600
    add-int/2addr v10, v3

    .line 1601
    const/16 v11, 0x1e

    .line 1602
    .line 1603
    if-le v10, v11, :cond_1e

    .line 1604
    .line 1605
    invoke-virtual {v9}, Lwys;->g()Lwyx;

    .line 1606
    .line 1607
    .line 1608
    move-result-object v5

    .line 1609
    goto :goto_11

    .line 1610
    :cond_1e
    iget-object v10, v1, Laalr;->d:Ljava/lang/Object;

    .line 1611
    .line 1612
    check-cast v10, Limy;

    .line 1613
    .line 1614
    invoke-virtual {v10, v8}, Limy;->n(Lkzg;)Ltbu;

    .line 1615
    .line 1616
    .line 1617
    move-result-object v10

    .line 1618
    invoke-virtual {v9, v10}, Lwys;->h(Ljava/lang/Object;)V

    .line 1619
    .line 1620
    .line 1621
    iget-object v8, v8, Lkzg;->c:Ljava/lang/String;

    .line 1622
    .line 1623
    invoke-virtual {v8}, Ljava/lang/String;->length()I

    .line 1624
    .line 1625
    .line 1626
    move-result v8

    .line 1627
    add-int/2addr v3, v8

    .line 1628
    add-int/2addr v2, v7

    .line 1629
    add-int/lit8 v6, v6, 0x1

    .line 1630
    .line 1631
    if-eq v2, v4, :cond_1f

    .line 1632
    .line 1633
    goto :goto_10

    .line 1634
    :cond_1f
    invoke-virtual {v9}, Lwys;->g()Lwyx;

    .line 1635
    .line 1636
    .line 1637
    move-result-object v5

    .line 1638
    :cond_20
    :goto_11
    return-object v5

    .line 1639
    :pswitch_data_0
    .packed-switch 0x0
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
