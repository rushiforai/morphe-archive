.class public final synthetic Luzo;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lyah;


# instance fields
.field public final synthetic a:Luzp;

.field public final synthetic b:Ljava/lang/String;

.field public final synthetic c:Lvbs;

.field public final synthetic d:Ljava/lang/String;

.field public final synthetic e:I


# direct methods
.method public synthetic constructor <init>(Luzp;Ljava/lang/String;Lvbs;ILjava/lang/String;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Luzo;->a:Luzp;

    .line 5
    .line 6
    iput-object p2, p0, Luzo;->b:Ljava/lang/String;

    .line 7
    .line 8
    iput-object p3, p0, Luzo;->c:Lvbs;

    .line 9
    .line 10
    iput p4, p0, Luzo;->e:I

    .line 11
    .line 12
    iput-object p5, p0, Luzo;->d:Ljava/lang/String;

    .line 13
    .line 14
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)Lycb;
    .locals 24

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    move-object/from16 v2, p1

    .line 4
    .line 5
    check-cast v2, Ladpo;

    .line 6
    .line 7
    sget-object v0, Ladrf;->a:Ladrf;

    .line 8
    .line 9
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 10
    .line 11
    .line 12
    move-result-object v3

    .line 13
    iget-object v4, v1, Luzo;->a:Luzp;

    .line 14
    .line 15
    invoke-static {}, Landroid/os/Process;->myPid()I

    .line 16
    .line 17
    .line 18
    move-result v5

    .line 19
    new-instance v0, Luzq;

    .line 20
    .line 21
    iget-object v6, v4, Luzp;->d:Luzu;

    .line 22
    .line 23
    const/4 v7, 0x0

    .line 24
    invoke-direct {v0, v6, v7}, Luzq;-><init>(Ljava/lang/Object;I)V

    .line 25
    .line 26
    .line 27
    invoke-static {v0}, Lwcs;->bc(Lwsj;)Lwsj;

    .line 28
    .line 29
    .line 30
    move-result-object v8

    .line 31
    iget-object v0, v6, Luzu;->a:Lactd;

    .line 32
    .line 33
    invoke-interface {v0}, Lactd;->get()Ljava/lang/Object;

    .line 34
    .line 35
    .line 36
    move-result-object v0

    .line 37
    invoke-static {}, Lvmf;->b()V

    .line 38
    .line 39
    .line 40
    check-cast v0, Luzf;

    .line 41
    .line 42
    iget-boolean v9, v0, Luzf;->b:Z

    .line 43
    .line 44
    const/4 v10, 0x0

    .line 45
    if-eqz v9, :cond_0

    .line 46
    .line 47
    iget-object v9, v6, Luzu;->b:Landroid/content/Context;

    .line 48
    .line 49
    invoke-static {v9}, Luvf;->a(Landroid/content/Context;)Landroid/app/ActivityManager;

    .line 50
    .line 51
    .line 52
    move-result-object v9

    .line 53
    filled-new-array {v5}, [I

    .line 54
    .line 55
    .line 56
    move-result-object v11

    .line 57
    invoke-virtual {v9, v11}, Landroid/app/ActivityManager;->getProcessMemoryInfo([I)[Landroid/os/Debug$MemoryInfo;

    .line 58
    .line 59
    .line 60
    move-result-object v9

    .line 61
    aget-object v9, v9, v7

    .line 62
    .line 63
    goto :goto_0

    .line 64
    :cond_0
    move-object v9, v10

    .line 65
    :goto_0
    iget-boolean v0, v0, Luzf;->c:Z

    .line 66
    .line 67
    if-eqz v0, :cond_1

    .line 68
    .line 69
    new-instance v0, Landroid/app/ActivityManager$MemoryInfo;

    .line 70
    .line 71
    invoke-direct {v0}, Landroid/app/ActivityManager$MemoryInfo;-><init>()V

    .line 72
    .line 73
    .line 74
    iget-object v11, v6, Luzu;->b:Landroid/content/Context;

    .line 75
    .line 76
    invoke-static {v11}, Luvf;->a(Landroid/content/Context;)Landroid/app/ActivityManager;

    .line 77
    .line 78
    .line 79
    move-result-object v11

    .line 80
    invoke-virtual {v11, v0}, Landroid/app/ActivityManager;->getMemoryInfo(Landroid/app/ActivityManager$MemoryInfo;)V

    .line 81
    .line 82
    .line 83
    move-object v11, v0

    .line 84
    goto :goto_1

    .line 85
    :cond_1
    move-object v11, v10

    .line 86
    :goto_1
    iget-object v0, v6, Luzu;->c:Lactd;

    .line 87
    .line 88
    invoke-interface {v0}, Lactd;->get()Ljava/lang/Object;

    .line 89
    .line 90
    .line 91
    move-result-object v0

    .line 92
    check-cast v0, Ljava/lang/Boolean;

    .line 93
    .line 94
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 95
    .line 96
    .line 97
    move-result v0

    .line 98
    if-eqz v0, :cond_2

    .line 99
    .line 100
    invoke-static {v5}, Ljava/lang/String;->valueOf(I)Ljava/lang/String;

    .line 101
    .line 102
    .line 103
    move-result-object v0

    .line 104
    goto :goto_2

    .line 105
    :cond_2
    const-string v0, "self"

    .line 106
    .line 107
    :goto_2
    const-string v12, "status"

    .line 108
    .line 109
    invoke-virtual {v6, v0, v12, v7}, Luzu;->f(Ljava/lang/String;Ljava/lang/String;Z)Ljava/lang/String;

    .line 110
    .line 111
    .line 112
    move-result-object v0

    .line 113
    if-eqz v0, :cond_4

    .line 114
    .line 115
    invoke-virtual {v0}, Ljava/lang/String;->isEmpty()Z

    .line 116
    .line 117
    .line 118
    move-result v7

    .line 119
    if-eqz v7, :cond_3

    .line 120
    .line 121
    sget-object v0, Lusp;->a:Lxhg;

    .line 122
    .line 123
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 124
    .line 125
    .line 126
    move-result-object v0

    .line 127
    check-cast v0, Lxhd;

    .line 128
    .line 129
    const/16 v7, 0x131

    .line 130
    .line 131
    const-string v12, "MemoryUsageCapture.java"

    .line 132
    .line 133
    const-string v13, "com/google/android/libraries/performance/primes/metrics/memory/MemoryUsageCapture"

    .line 134
    .line 135
    const-string v14, "procStatusFromString"

    .line 136
    .line 137
    invoke-interface {v0, v13, v14, v7, v12}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 138
    .line 139
    .line 140
    move-result-object v0

    .line 141
    check-cast v0, Lxhd;

    .line 142
    .line 143
    const-string v7, "Null or empty proc status"

    .line 144
    .line 145
    invoke-interface {v0, v7}, Lxhd;->t(Ljava/lang/String;)V

    .line 146
    .line 147
    .line 148
    goto :goto_3

    .line 149
    :cond_3
    new-instance v10, Luzt;

    .line 150
    .line 151
    invoke-direct {v10}, Ljava/lang/Object;-><init>()V

    .line 152
    .line 153
    .line 154
    sget-object v7, Luzt;->a:Ljava/util/regex/Pattern;

    .line 155
    .line 156
    invoke-static {v7, v0}, Luzu;->e(Ljava/util/regex/Pattern;Ljava/lang/String;)Ljava/lang/Long;

    .line 157
    .line 158
    .line 159
    move-result-object v7

    .line 160
    iput-object v7, v10, Luzt;->f:Ljava/lang/Long;

    .line 161
    .line 162
    sget-object v7, Luzt;->b:Ljava/util/regex/Pattern;

    .line 163
    .line 164
    invoke-static {v7, v0}, Luzu;->e(Ljava/util/regex/Pattern;Ljava/lang/String;)Ljava/lang/Long;

    .line 165
    .line 166
    .line 167
    move-result-object v7

    .line 168
    iput-object v7, v10, Luzt;->g:Ljava/lang/Long;

    .line 169
    .line 170
    sget-object v7, Luzt;->c:Ljava/util/regex/Pattern;

    .line 171
    .line 172
    invoke-static {v7, v0}, Luzu;->e(Ljava/util/regex/Pattern;Ljava/lang/String;)Ljava/lang/Long;

    .line 173
    .line 174
    .line 175
    move-result-object v7

    .line 176
    iput-object v7, v10, Luzt;->h:Ljava/lang/Long;

    .line 177
    .line 178
    sget-object v7, Luzt;->d:Ljava/util/regex/Pattern;

    .line 179
    .line 180
    invoke-static {v7, v0}, Luzu;->e(Ljava/util/regex/Pattern;Ljava/lang/String;)Ljava/lang/Long;

    .line 181
    .line 182
    .line 183
    move-result-object v7

    .line 184
    iput-object v7, v10, Luzt;->i:Ljava/lang/Long;

    .line 185
    .line 186
    sget-object v7, Luzt;->e:Ljava/util/regex/Pattern;

    .line 187
    .line 188
    invoke-static {v7, v0}, Luzu;->e(Ljava/util/regex/Pattern;Ljava/lang/String;)Ljava/lang/Long;

    .line 189
    .line 190
    .line 191
    move-result-object v0

    .line 192
    iput-object v0, v10, Luzt;->j:Ljava/lang/Long;

    .line 193
    .line 194
    :cond_4
    :goto_3
    invoke-static {v5}, Ljava/lang/String;->valueOf(I)Ljava/lang/String;

    .line 195
    .line 196
    .line 197
    move-result-object v0

    .line 198
    const-string v7, "dmabuf_rss"

    .line 199
    .line 200
    const/4 v12, 0x1

    .line 201
    invoke-virtual {v6, v0, v7, v12}, Luzu;->f(Ljava/lang/String;Ljava/lang/String;Z)Ljava/lang/String;

    .line 202
    .line 203
    .line 204
    move-result-object v0

    .line 205
    invoke-static {v0}, Luzu;->d(Ljava/lang/String;)Ljava/lang/Long;

    .line 206
    .line 207
    .line 208
    move-result-object v0

    .line 209
    invoke-static {v5}, Ljava/lang/String;->valueOf(I)Ljava/lang/String;

    .line 210
    .line 211
    .line 212
    move-result-object v7

    .line 213
    const-string v13, "dmabuf_rss_hwm"

    .line 214
    .line 215
    invoke-virtual {v6, v7, v13, v12}, Luzu;->f(Ljava/lang/String;Ljava/lang/String;Z)Ljava/lang/String;

    .line 216
    .line 217
    .line 218
    move-result-object v7

    .line 219
    invoke-static {v7}, Luzu;->d(Ljava/lang/String;)Ljava/lang/Long;

    .line 220
    .line 221
    .line 222
    move-result-object v7

    .line 223
    invoke-static {v5}, Ljava/lang/String;->valueOf(I)Ljava/lang/String;

    .line 224
    .line 225
    .line 226
    move-result-object v13

    .line 227
    const-string v14, "dmabuf_pss"

    .line 228
    .line 229
    invoke-virtual {v6, v13, v14, v12}, Luzu;->f(Ljava/lang/String;Ljava/lang/String;Z)Ljava/lang/String;

    .line 230
    .line 231
    .line 232
    move-result-object v13

    .line 233
    invoke-static {v13}, Luzu;->d(Ljava/lang/String;)Ljava/lang/Long;

    .line 234
    .line 235
    .line 236
    move-result-object v13

    .line 237
    new-instance v14, Luzs;

    .line 238
    .line 239
    invoke-direct {v14, v0, v7, v13}, Luzs;-><init>(Ljava/lang/Long;Ljava/lang/Long;Ljava/lang/Long;)V

    .line 240
    .line 241
    .line 242
    sget-object v0, Ladpt;->a:Ladpt;

    .line 243
    .line 244
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 245
    .line 246
    .line 247
    move-result-object v7

    .line 248
    sget-object v0, Ladps;->a:Ladps;

    .line 249
    .line 250
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 251
    .line 252
    .line 253
    move-result-object v13

    .line 254
    sget-object v0, Ladpq;->a:Ladpq;

    .line 255
    .line 256
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 257
    .line 258
    .line 259
    move-result-object v15

    .line 260
    if-nez v9, :cond_5

    .line 261
    .line 262
    move-object/from16 v16, v4

    .line 263
    .line 264
    move/from16 p1, v12

    .line 265
    .line 266
    goto/16 :goto_4

    .line 267
    .line 268
    :cond_5
    iget v0, v9, Landroid/os/Debug$MemoryInfo;->dalvikPss:I

    .line 269
    .line 270
    invoke-virtual {v15}, Laawz;->O()V

    .line 271
    .line 272
    .line 273
    move/from16 p1, v12

    .line 274
    .line 275
    iget-object v12, v15, Laawz;->b:Laaxe;

    .line 276
    .line 277
    check-cast v12, Ladpq;

    .line 278
    .line 279
    move-object/from16 v16, v4

    .line 280
    .line 281
    iget v4, v12, Ladpq;->b:I

    .line 282
    .line 283
    or-int/lit8 v4, v4, 0x1

    .line 284
    .line 285
    iput v4, v12, Ladpq;->b:I

    .line 286
    .line 287
    iput v0, v12, Ladpq;->c:I

    .line 288
    .line 289
    iget v0, v9, Landroid/os/Debug$MemoryInfo;->nativePss:I

    .line 290
    .line 291
    invoke-virtual {v15}, Laawz;->O()V

    .line 292
    .line 293
    .line 294
    iget-object v4, v15, Laawz;->b:Laaxe;

    .line 295
    .line 296
    check-cast v4, Ladpq;

    .line 297
    .line 298
    iget v12, v4, Ladpq;->b:I

    .line 299
    .line 300
    or-int/lit8 v12, v12, 0x2

    .line 301
    .line 302
    iput v12, v4, Ladpq;->b:I

    .line 303
    .line 304
    iput v0, v4, Ladpq;->d:I

    .line 305
    .line 306
    iget v0, v9, Landroid/os/Debug$MemoryInfo;->otherPss:I

    .line 307
    .line 308
    invoke-virtual {v15}, Laawz;->O()V

    .line 309
    .line 310
    .line 311
    iget-object v4, v15, Laawz;->b:Laaxe;

    .line 312
    .line 313
    check-cast v4, Ladpq;

    .line 314
    .line 315
    iget v12, v4, Ladpq;->b:I

    .line 316
    .line 317
    or-int/lit8 v12, v12, 0x4

    .line 318
    .line 319
    iput v12, v4, Ladpq;->b:I

    .line 320
    .line 321
    iput v0, v4, Ladpq;->e:I

    .line 322
    .line 323
    iget v0, v9, Landroid/os/Debug$MemoryInfo;->dalvikPrivateDirty:I

    .line 324
    .line 325
    invoke-virtual {v15}, Laawz;->O()V

    .line 326
    .line 327
    .line 328
    iget-object v4, v15, Laawz;->b:Laaxe;

    .line 329
    .line 330
    check-cast v4, Ladpq;

    .line 331
    .line 332
    iget v12, v4, Ladpq;->b:I

    .line 333
    .line 334
    or-int/lit8 v12, v12, 0x8

    .line 335
    .line 336
    iput v12, v4, Ladpq;->b:I

    .line 337
    .line 338
    iput v0, v4, Ladpq;->f:I

    .line 339
    .line 340
    iget v0, v9, Landroid/os/Debug$MemoryInfo;->nativePrivateDirty:I

    .line 341
    .line 342
    invoke-virtual {v15}, Laawz;->O()V

    .line 343
    .line 344
    .line 345
    iget-object v4, v15, Laawz;->b:Laaxe;

    .line 346
    .line 347
    check-cast v4, Ladpq;

    .line 348
    .line 349
    iget v12, v4, Ladpq;->b:I

    .line 350
    .line 351
    or-int/lit8 v12, v12, 0x10

    .line 352
    .line 353
    iput v12, v4, Ladpq;->b:I

    .line 354
    .line 355
    iput v0, v4, Ladpq;->g:I

    .line 356
    .line 357
    iget v0, v9, Landroid/os/Debug$MemoryInfo;->otherPrivateDirty:I

    .line 358
    .line 359
    invoke-virtual {v15}, Laawz;->O()V

    .line 360
    .line 361
    .line 362
    iget-object v4, v15, Laawz;->b:Laaxe;

    .line 363
    .line 364
    check-cast v4, Ladpq;

    .line 365
    .line 366
    iget v12, v4, Ladpq;->b:I

    .line 367
    .line 368
    or-int/lit8 v12, v12, 0x20

    .line 369
    .line 370
    iput v12, v4, Ladpq;->b:I

    .line 371
    .line 372
    iput v0, v4, Ladpq;->h:I

    .line 373
    .line 374
    invoke-virtual {v9}, Landroid/os/Debug$MemoryInfo;->getTotalPss()I

    .line 375
    .line 376
    .line 377
    move-result v0

    .line 378
    invoke-virtual {v15}, Laawz;->O()V

    .line 379
    .line 380
    .line 381
    iget-object v4, v15, Laawz;->b:Laaxe;

    .line 382
    .line 383
    check-cast v4, Ladpq;

    .line 384
    .line 385
    iget v12, v4, Ladpq;->b:I

    .line 386
    .line 387
    or-int/lit8 v12, v12, 0x40

    .line 388
    .line 389
    iput v12, v4, Ladpq;->b:I

    .line 390
    .line 391
    iput v0, v4, Ladpq;->i:I

    .line 392
    .line 393
    invoke-virtual {v9}, Landroid/os/Debug$MemoryInfo;->getTotalPrivateClean()I

    .line 394
    .line 395
    .line 396
    move-result v0

    .line 397
    invoke-virtual {v15}, Laawz;->O()V

    .line 398
    .line 399
    .line 400
    iget-object v4, v15, Laawz;->b:Laaxe;

    .line 401
    .line 402
    check-cast v4, Ladpq;

    .line 403
    .line 404
    iget v12, v4, Ladpq;->b:I

    .line 405
    .line 406
    or-int/lit16 v12, v12, 0x80

    .line 407
    .line 408
    iput v12, v4, Ladpq;->b:I

    .line 409
    .line 410
    iput v0, v4, Ladpq;->j:I

    .line 411
    .line 412
    invoke-virtual {v9}, Landroid/os/Debug$MemoryInfo;->getTotalSwappablePss()I

    .line 413
    .line 414
    .line 415
    move-result v0

    .line 416
    invoke-virtual {v15}, Laawz;->O()V

    .line 417
    .line 418
    .line 419
    iget-object v4, v15, Laawz;->b:Laaxe;

    .line 420
    .line 421
    check-cast v4, Ladpq;

    .line 422
    .line 423
    iget v12, v4, Ladpq;->b:I

    .line 424
    .line 425
    or-int/lit16 v12, v12, 0x200

    .line 426
    .line 427
    iput v12, v4, Ladpq;->b:I

    .line 428
    .line 429
    iput v0, v4, Ladpq;->l:I

    .line 430
    .line 431
    invoke-virtual {v9}, Landroid/os/Debug$MemoryInfo;->getTotalSharedDirty()I

    .line 432
    .line 433
    .line 434
    move-result v0

    .line 435
    invoke-virtual {v15}, Laawz;->O()V

    .line 436
    .line 437
    .line 438
    iget-object v4, v15, Laawz;->b:Laaxe;

    .line 439
    .line 440
    check-cast v4, Ladpq;

    .line 441
    .line 442
    iget v12, v4, Ladpq;->b:I

    .line 443
    .line 444
    or-int/lit16 v12, v12, 0x100

    .line 445
    .line 446
    iput v12, v4, Ladpq;->b:I

    .line 447
    .line 448
    iput v0, v4, Ladpq;->k:I

    .line 449
    .line 450
    invoke-static {v9}, Luzu;->a(Landroid/os/Debug$MemoryInfo;)I

    .line 451
    .line 452
    .line 453
    move-result v0

    .line 454
    const/4 v4, -0x1

    .line 455
    if-eq v0, v4, :cond_6

    .line 456
    .line 457
    invoke-virtual {v15}, Laawz;->O()V

    .line 458
    .line 459
    .line 460
    iget-object v4, v15, Laawz;->b:Laaxe;

    .line 461
    .line 462
    check-cast v4, Ladpq;

    .line 463
    .line 464
    iget v12, v4, Ladpq;->b:I

    .line 465
    .line 466
    or-int/lit16 v12, v12, 0x400

    .line 467
    .line 468
    iput v12, v4, Ladpq;->b:I

    .line 469
    .line 470
    iput v0, v4, Ladpq;->m:I

    .line 471
    .line 472
    :cond_6
    :try_start_0
    invoke-virtual {v9}, Landroid/os/Debug$MemoryInfo;->getMemoryStats()Ljava/util/Map;

    .line 473
    .line 474
    .line 475
    move-result-object v0

    .line 476
    const-string v4, "summary.code"

    .line 477
    .line 478
    invoke-interface {v0, v4}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 479
    .line 480
    .line 481
    move-result-object v4

    .line 482
    check-cast v4, Ljava/lang/String;

    .line 483
    .line 484
    invoke-static {v4}, Luzu;->c(Ljava/lang/String;)Ljava/lang/Integer;

    .line 485
    .line 486
    .line 487
    move-result-object v4

    .line 488
    if-eqz v4, :cond_7

    .line 489
    .line 490
    invoke-virtual {v4}, Ljava/lang/Integer;->intValue()I

    .line 491
    .line 492
    .line 493
    move-result v4

    .line 494
    invoke-virtual {v15}, Laawz;->O()V

    .line 495
    .line 496
    .line 497
    iget-object v9, v15, Laawz;->b:Laaxe;

    .line 498
    .line 499
    check-cast v9, Ladpq;

    .line 500
    .line 501
    iget v12, v9, Ladpq;->b:I

    .line 502
    .line 503
    or-int/lit16 v12, v12, 0x1000

    .line 504
    .line 505
    iput v12, v9, Ladpq;->b:I

    .line 506
    .line 507
    iput v4, v9, Ladpq;->o:I

    .line 508
    .line 509
    :cond_7
    const-string v4, "summary.stack"

    .line 510
    .line 511
    invoke-interface {v0, v4}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 512
    .line 513
    .line 514
    move-result-object v4

    .line 515
    check-cast v4, Ljava/lang/String;

    .line 516
    .line 517
    invoke-static {v4}, Luzu;->c(Ljava/lang/String;)Ljava/lang/Integer;

    .line 518
    .line 519
    .line 520
    move-result-object v4

    .line 521
    if-eqz v4, :cond_8

    .line 522
    .line 523
    invoke-virtual {v4}, Ljava/lang/Integer;->intValue()I

    .line 524
    .line 525
    .line 526
    move-result v4

    .line 527
    invoke-virtual {v15}, Laawz;->O()V

    .line 528
    .line 529
    .line 530
    iget-object v9, v15, Laawz;->b:Laaxe;

    .line 531
    .line 532
    check-cast v9, Ladpq;

    .line 533
    .line 534
    iget v12, v9, Ladpq;->b:I

    .line 535
    .line 536
    or-int/lit16 v12, v12, 0x2000

    .line 537
    .line 538
    iput v12, v9, Ladpq;->b:I

    .line 539
    .line 540
    iput v4, v9, Ladpq;->p:I

    .line 541
    .line 542
    :cond_8
    const-string v4, "summary.graphics"

    .line 543
    .line 544
    invoke-interface {v0, v4}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 545
    .line 546
    .line 547
    move-result-object v4

    .line 548
    check-cast v4, Ljava/lang/String;

    .line 549
    .line 550
    invoke-static {v4}, Luzu;->c(Ljava/lang/String;)Ljava/lang/Integer;

    .line 551
    .line 552
    .line 553
    move-result-object v4

    .line 554
    if-eqz v4, :cond_9

    .line 555
    .line 556
    invoke-virtual {v4}, Ljava/lang/Integer;->intValue()I

    .line 557
    .line 558
    .line 559
    move-result v4

    .line 560
    invoke-virtual {v15}, Laawz;->O()V

    .line 561
    .line 562
    .line 563
    iget-object v9, v15, Laawz;->b:Laaxe;

    .line 564
    .line 565
    check-cast v9, Ladpq;

    .line 566
    .line 567
    iget v12, v9, Ladpq;->b:I

    .line 568
    .line 569
    or-int/lit16 v12, v12, 0x4000

    .line 570
    .line 571
    iput v12, v9, Ladpq;->b:I

    .line 572
    .line 573
    iput v4, v9, Ladpq;->q:I

    .line 574
    .line 575
    :cond_9
    const-string v4, "summary.system"

    .line 576
    .line 577
    invoke-interface {v0, v4}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 578
    .line 579
    .line 580
    move-result-object v4

    .line 581
    check-cast v4, Ljava/lang/String;

    .line 582
    .line 583
    invoke-static {v4}, Luzu;->c(Ljava/lang/String;)Ljava/lang/Integer;

    .line 584
    .line 585
    .line 586
    move-result-object v4

    .line 587
    if-eqz v4, :cond_a

    .line 588
    .line 589
    invoke-virtual {v4}, Ljava/lang/Integer;->intValue()I

    .line 590
    .line 591
    .line 592
    move-result v4

    .line 593
    invoke-virtual {v15}, Laawz;->O()V

    .line 594
    .line 595
    .line 596
    iget-object v9, v15, Laawz;->b:Laaxe;

    .line 597
    .line 598
    check-cast v9, Ladpq;

    .line 599
    .line 600
    iget v12, v9, Ladpq;->b:I

    .line 601
    .line 602
    const/high16 v17, 0x10000

    .line 603
    .line 604
    or-int v12, v12, v17

    .line 605
    .line 606
    iput v12, v9, Ladpq;->b:I

    .line 607
    .line 608
    iput v4, v9, Ladpq;->s:I

    .line 609
    .line 610
    :cond_a
    const-string v4, "summary.java-heap"

    .line 611
    .line 612
    invoke-interface {v0, v4}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 613
    .line 614
    .line 615
    move-result-object v4

    .line 616
    check-cast v4, Ljava/lang/String;

    .line 617
    .line 618
    invoke-static {v4}, Luzu;->c(Ljava/lang/String;)Ljava/lang/Integer;

    .line 619
    .line 620
    .line 621
    move-result-object v4

    .line 622
    if-eqz v4, :cond_b

    .line 623
    .line 624
    invoke-virtual {v4}, Ljava/lang/Integer;->intValue()I

    .line 625
    .line 626
    .line 627
    move-result v4

    .line 628
    invoke-virtual {v15}, Laawz;->O()V

    .line 629
    .line 630
    .line 631
    iget-object v9, v15, Laawz;->b:Laaxe;

    .line 632
    .line 633
    check-cast v9, Ladpq;

    .line 634
    .line 635
    iget v12, v9, Ladpq;->b:I

    .line 636
    .line 637
    or-int/lit16 v12, v12, 0x800

    .line 638
    .line 639
    iput v12, v9, Ladpq;->b:I

    .line 640
    .line 641
    iput v4, v9, Ladpq;->n:I

    .line 642
    .line 643
    :cond_b
    const-string v4, "summary.private-other"

    .line 644
    .line 645
    invoke-interface {v0, v4}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 646
    .line 647
    .line 648
    move-result-object v0

    .line 649
    check-cast v0, Ljava/lang/String;

    .line 650
    .line 651
    invoke-static {v0}, Luzu;->c(Ljava/lang/String;)Ljava/lang/Integer;

    .line 652
    .line 653
    .line 654
    move-result-object v0

    .line 655
    if-eqz v0, :cond_c

    .line 656
    .line 657
    invoke-virtual {v0}, Ljava/lang/Integer;->intValue()I

    .line 658
    .line 659
    .line 660
    move-result v0

    .line 661
    invoke-virtual {v15}, Laawz;->O()V

    .line 662
    .line 663
    .line 664
    iget-object v4, v15, Laawz;->b:Laaxe;

    .line 665
    .line 666
    check-cast v4, Ladpq;

    .line 667
    .line 668
    iget v9, v4, Ladpq;->b:I

    .line 669
    .line 670
    const v12, 0x8000

    .line 671
    .line 672
    .line 673
    or-int/2addr v9, v12

    .line 674
    iput v9, v4, Ladpq;->b:I

    .line 675
    .line 676
    iput v0, v4, Ladpq;->r:I
    :try_end_0
    .catch Ljava/lang/NumberFormatException; {:try_start_0 .. :try_end_0} :catch_0

    .line 677
    .line 678
    goto :goto_4

    .line 679
    :catch_0
    move-exception v0

    .line 680
    move-object/from16 v23, v0

    .line 681
    .line 682
    sget-object v0, Lusp;->a:Lxhg;

    .line 683
    .line 684
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 685
    .line 686
    .line 687
    move-result-object v17

    .line 688
    const/16 v21, 0x1d0

    .line 689
    .line 690
    const-string v22, "MemoryUsageCapture.java"

    .line 691
    .line 692
    const-string v18, "failed to collect memory summary stats"

    .line 693
    .line 694
    const-string v19, "com/google/android/libraries/performance/primes/metrics/memory/MemoryUsageCapture"

    .line 695
    .line 696
    const-string v20, "addDebugInfoToMemoryStats"

    .line 697
    .line 698
    invoke-static/range {v17 .. v23}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 699
    .line 700
    .line 701
    :cond_c
    :goto_4
    move-object v4, v2

    .line 702
    move-object v9, v3

    .line 703
    if-eqz v11, :cond_d

    .line 704
    .line 705
    iget-wide v2, v11, Landroid/app/ActivityManager$MemoryInfo;->availMem:J

    .line 706
    .line 707
    const/16 v0, 0xa

    .line 708
    .line 709
    shr-long/2addr v2, v0

    .line 710
    invoke-virtual {v15}, Laawz;->O()V

    .line 711
    .line 712
    .line 713
    iget-object v0, v15, Laawz;->b:Laaxe;

    .line 714
    .line 715
    check-cast v0, Ladpq;

    .line 716
    .line 717
    iget v12, v0, Ladpq;->b:I

    .line 718
    .line 719
    const/high16 v17, 0x20000

    .line 720
    .line 721
    or-int v12, v12, v17

    .line 722
    .line 723
    iput v12, v0, Ladpq;->b:I

    .line 724
    .line 725
    long-to-int v2, v2

    .line 726
    iput v2, v0, Ladpq;->t:I

    .line 727
    .line 728
    iget-wide v2, v11, Landroid/app/ActivityManager$MemoryInfo;->totalMem:J

    .line 729
    .line 730
    const/16 v0, 0x14

    .line 731
    .line 732
    shr-long/2addr v2, v0

    .line 733
    invoke-virtual {v15}, Laawz;->O()V

    .line 734
    .line 735
    .line 736
    iget-object v0, v15, Laawz;->b:Laaxe;

    .line 737
    .line 738
    check-cast v0, Ladpq;

    .line 739
    .line 740
    iget v11, v0, Ladpq;->b:I

    .line 741
    .line 742
    const/high16 v12, 0x40000

    .line 743
    .line 744
    or-int/2addr v11, v12

    .line 745
    iput v11, v0, Ladpq;->b:I

    .line 746
    .line 747
    long-to-int v2, v2

    .line 748
    iput v2, v0, Ladpq;->u:I

    .line 749
    .line 750
    :cond_d
    if-eqz v10, :cond_12

    .line 751
    .line 752
    iget-object v0, v10, Luzt;->f:Ljava/lang/Long;

    .line 753
    .line 754
    if-eqz v0, :cond_e

    .line 755
    .line 756
    invoke-virtual {v0}, Ljava/lang/Long;->longValue()J

    .line 757
    .line 758
    .line 759
    move-result-wide v2

    .line 760
    invoke-virtual {v15}, Laawz;->O()V

    .line 761
    .line 762
    .line 763
    iget-object v0, v15, Laawz;->b:Laaxe;

    .line 764
    .line 765
    check-cast v0, Ladpq;

    .line 766
    .line 767
    iget v11, v0, Ladpq;->b:I

    .line 768
    .line 769
    const/high16 v12, 0x80000

    .line 770
    .line 771
    or-int/2addr v11, v12

    .line 772
    iput v11, v0, Ladpq;->b:I

    .line 773
    .line 774
    iput-wide v2, v0, Ladpq;->v:J

    .line 775
    .line 776
    :cond_e
    iget-object v0, v10, Luzt;->g:Ljava/lang/Long;

    .line 777
    .line 778
    if-eqz v0, :cond_f

    .line 779
    .line 780
    invoke-virtual {v0}, Ljava/lang/Long;->longValue()J

    .line 781
    .line 782
    .line 783
    move-result-wide v2

    .line 784
    invoke-virtual {v15}, Laawz;->O()V

    .line 785
    .line 786
    .line 787
    iget-object v0, v15, Laawz;->b:Laaxe;

    .line 788
    .line 789
    check-cast v0, Ladpq;

    .line 790
    .line 791
    iget v11, v0, Ladpq;->b:I

    .line 792
    .line 793
    const/high16 v12, 0x100000

    .line 794
    .line 795
    or-int/2addr v11, v12

    .line 796
    iput v11, v0, Ladpq;->b:I

    .line 797
    .line 798
    iput-wide v2, v0, Ladpq;->w:J

    .line 799
    .line 800
    :cond_f
    iget-object v0, v10, Luzt;->h:Ljava/lang/Long;

    .line 801
    .line 802
    if-eqz v0, :cond_10

    .line 803
    .line 804
    invoke-virtual {v0}, Ljava/lang/Long;->longValue()J

    .line 805
    .line 806
    .line 807
    move-result-wide v2

    .line 808
    invoke-virtual {v15}, Laawz;->O()V

    .line 809
    .line 810
    .line 811
    iget-object v0, v15, Laawz;->b:Laaxe;

    .line 812
    .line 813
    check-cast v0, Ladpq;

    .line 814
    .line 815
    iget v11, v0, Ladpq;->b:I

    .line 816
    .line 817
    const/high16 v12, 0x200000

    .line 818
    .line 819
    or-int/2addr v11, v12

    .line 820
    iput v11, v0, Ladpq;->b:I

    .line 821
    .line 822
    iput-wide v2, v0, Ladpq;->x:J

    .line 823
    .line 824
    :cond_10
    iget-object v0, v10, Luzt;->i:Ljava/lang/Long;

    .line 825
    .line 826
    if-eqz v0, :cond_11

    .line 827
    .line 828
    invoke-virtual {v0}, Ljava/lang/Long;->longValue()J

    .line 829
    .line 830
    .line 831
    move-result-wide v2

    .line 832
    invoke-virtual {v15}, Laawz;->O()V

    .line 833
    .line 834
    .line 835
    iget-object v0, v15, Laawz;->b:Laaxe;

    .line 836
    .line 837
    check-cast v0, Ladpq;

    .line 838
    .line 839
    iget v11, v0, Ladpq;->b:I

    .line 840
    .line 841
    const/high16 v12, 0x400000

    .line 842
    .line 843
    or-int/2addr v11, v12

    .line 844
    iput v11, v0, Ladpq;->b:I

    .line 845
    .line 846
    iput-wide v2, v0, Ladpq;->y:J

    .line 847
    .line 848
    :cond_11
    iget-object v0, v10, Luzt;->j:Ljava/lang/Long;

    .line 849
    .line 850
    if-eqz v0, :cond_12

    .line 851
    .line 852
    invoke-virtual {v0}, Ljava/lang/Long;->longValue()J

    .line 853
    .line 854
    .line 855
    move-result-wide v2

    .line 856
    invoke-virtual {v15}, Laawz;->O()V

    .line 857
    .line 858
    .line 859
    iget-object v0, v15, Laawz;->b:Laaxe;

    .line 860
    .line 861
    check-cast v0, Ladpq;

    .line 862
    .line 863
    iget v10, v0, Ladpq;->b:I

    .line 864
    .line 865
    const/high16 v11, 0x800000

    .line 866
    .line 867
    or-int/2addr v10, v11

    .line 868
    iput v10, v0, Ladpq;->b:I

    .line 869
    .line 870
    iput-wide v2, v0, Ladpq;->z:J

    .line 871
    .line 872
    :cond_12
    iget-object v0, v14, Luzs;->a:Ljava/lang/Long;

    .line 873
    .line 874
    if-eqz v0, :cond_13

    .line 875
    .line 876
    invoke-virtual {v0}, Ljava/lang/Long;->longValue()J

    .line 877
    .line 878
    .line 879
    move-result-wide v2

    .line 880
    invoke-virtual {v15}, Laawz;->O()V

    .line 881
    .line 882
    .line 883
    iget-object v0, v15, Laawz;->b:Laaxe;

    .line 884
    .line 885
    check-cast v0, Ladpq;

    .line 886
    .line 887
    iget v10, v0, Ladpq;->b:I

    .line 888
    .line 889
    const/high16 v11, 0x1000000

    .line 890
    .line 891
    or-int/2addr v10, v11

    .line 892
    iput v10, v0, Ladpq;->b:I

    .line 893
    .line 894
    iput-wide v2, v0, Ladpq;->A:J

    .line 895
    .line 896
    :cond_13
    iget-object v0, v14, Luzs;->b:Ljava/lang/Long;

    .line 897
    .line 898
    if-eqz v0, :cond_14

    .line 899
    .line 900
    invoke-virtual {v0}, Ljava/lang/Long;->longValue()J

    .line 901
    .line 902
    .line 903
    move-result-wide v2

    .line 904
    invoke-virtual {v15}, Laawz;->O()V

    .line 905
    .line 906
    .line 907
    iget-object v0, v15, Laawz;->b:Laaxe;

    .line 908
    .line 909
    check-cast v0, Ladpq;

    .line 910
    .line 911
    iget v10, v0, Ladpq;->b:I

    .line 912
    .line 913
    const/high16 v11, 0x2000000

    .line 914
    .line 915
    or-int/2addr v10, v11

    .line 916
    iput v10, v0, Ladpq;->b:I

    .line 917
    .line 918
    iput-wide v2, v0, Ladpq;->B:J

    .line 919
    .line 920
    :cond_14
    iget-object v0, v14, Luzs;->c:Ljava/lang/Long;

    .line 921
    .line 922
    if-eqz v0, :cond_15

    .line 923
    .line 924
    invoke-virtual {v0}, Ljava/lang/Long;->longValue()J

    .line 925
    .line 926
    .line 927
    move-result-wide v2

    .line 928
    invoke-virtual {v15}, Laawz;->O()V

    .line 929
    .line 930
    .line 931
    iget-object v0, v15, Laawz;->b:Laaxe;

    .line 932
    .line 933
    check-cast v0, Ladpq;

    .line 934
    .line 935
    iget v10, v0, Ladpq;->b:I

    .line 936
    .line 937
    const/high16 v11, 0x4000000

    .line 938
    .line 939
    or-int/2addr v10, v11

    .line 940
    iput v10, v0, Ladpq;->b:I

    .line 941
    .line 942
    iput-wide v2, v0, Ladpq;->C:J

    .line 943
    .line 944
    :cond_15
    invoke-virtual {v15}, Laawz;->J()Laaxe;

    .line 945
    .line 946
    .line 947
    move-result-object v0

    .line 948
    check-cast v0, Ladpq;

    .line 949
    .line 950
    invoke-virtual {v13}, Laawz;->O()V

    .line 951
    .line 952
    .line 953
    iget-object v2, v13, Laawz;->b:Laaxe;

    .line 954
    .line 955
    check-cast v2, Ladps;

    .line 956
    .line 957
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 958
    .line 959
    .line 960
    iput-object v0, v2, Ladps;->c:Ladpq;

    .line 961
    .line 962
    iget v0, v2, Ladps;->b:I

    .line 963
    .line 964
    or-int/lit8 v0, v0, 0x1

    .line 965
    .line 966
    iput v0, v2, Ladps;->b:I

    .line 967
    .line 968
    invoke-virtual {v7}, Laawz;->O()V

    .line 969
    .line 970
    .line 971
    iget-object v0, v7, Laawz;->b:Laaxe;

    .line 972
    .line 973
    check-cast v0, Ladpt;

    .line 974
    .line 975
    invoke-virtual {v13}, Laawz;->J()Laaxe;

    .line 976
    .line 977
    .line 978
    move-result-object v2

    .line 979
    check-cast v2, Ladps;

    .line 980
    .line 981
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 982
    .line 983
    .line 984
    iput-object v2, v0, Ladpt;->c:Ladps;

    .line 985
    .line 986
    iget v2, v0, Ladpt;->b:I

    .line 987
    .line 988
    or-int/lit8 v2, v2, 0x1

    .line 989
    .line 990
    iput v2, v0, Ladpt;->b:I

    .line 991
    .line 992
    sget-object v0, Ladqi;->a:Ladqi;

    .line 993
    .line 994
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 995
    .line 996
    .line 997
    move-result-object v0

    .line 998
    iget-object v2, v6, Luzu;->d:Lactd;

    .line 999
    .line 1000
    invoke-interface {v2}, Lactd;->get()Ljava/lang/Object;

    .line 1001
    .line 1002
    .line 1003
    move-result-object v2

    .line 1004
    check-cast v2, Ljava/lang/Boolean;

    .line 1005
    .line 1006
    invoke-virtual {v2}, Ljava/lang/Boolean;->booleanValue()Z

    .line 1007
    .line 1008
    .line 1009
    move-result v2

    .line 1010
    if-eqz v2, :cond_16

    .line 1011
    .line 1012
    iget-object v2, v6, Luzu;->e:Lucn;

    .line 1013
    .line 1014
    invoke-virtual {v2, v5, v8}, Lucn;->c(ILwsj;)Ladqh;

    .line 1015
    .line 1016
    .line 1017
    move-result-object v2

    .line 1018
    goto :goto_5

    .line 1019
    :cond_16
    iget-object v2, v6, Luzu;->e:Lucn;

    .line 1020
    .line 1021
    invoke-static {}, Landroid/os/Process;->myPid()I

    .line 1022
    .line 1023
    .line 1024
    move-result v3

    .line 1025
    invoke-virtual {v2, v3, v8}, Lucn;->c(ILwsj;)Ladqh;

    .line 1026
    .line 1027
    .line 1028
    move-result-object v2

    .line 1029
    :goto_5
    invoke-virtual {v0}, Laawz;->O()V

    .line 1030
    .line 1031
    .line 1032
    iget-object v3, v0, Laawz;->b:Laaxe;

    .line 1033
    .line 1034
    check-cast v3, Ladqi;

    .line 1035
    .line 1036
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1037
    .line 1038
    .line 1039
    iput-object v2, v3, Ladqi;->c:Ladqh;

    .line 1040
    .line 1041
    iget v2, v3, Ladqi;->b:I

    .line 1042
    .line 1043
    or-int/lit8 v2, v2, 0x1

    .line 1044
    .line 1045
    iput v2, v3, Ladqi;->b:I

    .line 1046
    .line 1047
    invoke-virtual {v7}, Laawz;->O()V

    .line 1048
    .line 1049
    .line 1050
    iget-object v2, v7, Laawz;->b:Laaxe;

    .line 1051
    .line 1052
    check-cast v2, Ladpt;

    .line 1053
    .line 1054
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 1055
    .line 1056
    .line 1057
    move-result-object v0

    .line 1058
    check-cast v0, Ladqi;

    .line 1059
    .line 1060
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1061
    .line 1062
    .line 1063
    iput-object v0, v2, Ladpt;->d:Ladqi;

    .line 1064
    .line 1065
    iget v0, v2, Ladpt;->b:I

    .line 1066
    .line 1067
    or-int/lit8 v0, v0, 0x2

    .line 1068
    .line 1069
    iput v0, v2, Ladpt;->b:I

    .line 1070
    .line 1071
    sget-object v0, Ladpr;->a:Ladpr;

    .line 1072
    .line 1073
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 1074
    .line 1075
    .line 1076
    move-result-object v0

    .line 1077
    iget-object v2, v6, Luzu;->b:Landroid/content/Context;

    .line 1078
    .line 1079
    sget v3, Luvf;->b:I

    .line 1080
    .line 1081
    const-string v3, "power"

    .line 1082
    .line 1083
    invoke-virtual {v2, v3}, Landroid/content/Context;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    .line 1084
    .line 1085
    .line 1086
    move-result-object v2

    .line 1087
    invoke-virtual {v2}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 1088
    .line 1089
    .line 1090
    iget-object v3, v1, Luzo;->d:Ljava/lang/String;

    .line 1091
    .line 1092
    iget v5, v1, Luzo;->e:I

    .line 1093
    .line 1094
    check-cast v2, Landroid/os/PowerManager;

    .line 1095
    .line 1096
    invoke-virtual {v2}, Landroid/os/PowerManager;->isInteractive()Z

    .line 1097
    .line 1098
    .line 1099
    move-result v2

    .line 1100
    invoke-virtual {v0}, Laawz;->O()V

    .line 1101
    .line 1102
    .line 1103
    iget-object v6, v0, Laawz;->b:Laaxe;

    .line 1104
    .line 1105
    check-cast v6, Ladpr;

    .line 1106
    .line 1107
    iget v8, v6, Ladpr;->b:I

    .line 1108
    .line 1109
    or-int/lit8 v8, v8, 0x1

    .line 1110
    .line 1111
    iput v8, v6, Ladpr;->b:I

    .line 1112
    .line 1113
    iput-boolean v2, v6, Ladpr;->c:Z

    .line 1114
    .line 1115
    invoke-virtual {v7}, Laawz;->O()V

    .line 1116
    .line 1117
    .line 1118
    iget-object v2, v7, Laawz;->b:Laaxe;

    .line 1119
    .line 1120
    check-cast v2, Ladpt;

    .line 1121
    .line 1122
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 1123
    .line 1124
    .line 1125
    move-result-object v0

    .line 1126
    check-cast v0, Ladpr;

    .line 1127
    .line 1128
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1129
    .line 1130
    .line 1131
    iput-object v0, v2, Ladpt;->f:Ladpr;

    .line 1132
    .line 1133
    iget v0, v2, Ladpt;->b:I

    .line 1134
    .line 1135
    or-int/lit8 v0, v0, 0x8

    .line 1136
    .line 1137
    iput v0, v2, Ladpt;->b:I

    .line 1138
    .line 1139
    invoke-virtual {v7}, Laawz;->O()V

    .line 1140
    .line 1141
    .line 1142
    iget-object v0, v7, Laawz;->b:Laaxe;

    .line 1143
    .line 1144
    check-cast v0, Ladpt;

    .line 1145
    .line 1146
    add-int/lit8 v2, v5, -0x1

    .line 1147
    .line 1148
    iput v2, v0, Ladpt;->e:I

    .line 1149
    .line 1150
    iget v2, v0, Ladpt;->b:I

    .line 1151
    .line 1152
    or-int/lit8 v2, v2, 0x4

    .line 1153
    .line 1154
    iput v2, v0, Ladpt;->b:I

    .line 1155
    .line 1156
    if-eqz v3, :cond_17

    .line 1157
    .line 1158
    invoke-virtual {v7}, Laawz;->O()V

    .line 1159
    .line 1160
    .line 1161
    iget-object v0, v7, Laawz;->b:Laaxe;

    .line 1162
    .line 1163
    check-cast v0, Ladpt;

    .line 1164
    .line 1165
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1166
    .line 1167
    .line 1168
    iget v2, v0, Ladpt;->b:I

    .line 1169
    .line 1170
    or-int/lit8 v2, v2, 0x10

    .line 1171
    .line 1172
    iput v2, v0, Ladpt;->b:I

    .line 1173
    .line 1174
    iput-object v3, v0, Ladpt;->g:Ljava/lang/String;

    .line 1175
    .line 1176
    :cond_17
    iget-object v0, v1, Luzo;->c:Lvbs;

    .line 1177
    .line 1178
    iget-object v1, v1, Luzo;->b:Ljava/lang/String;

    .line 1179
    .line 1180
    invoke-virtual {v7}, Laawz;->J()Laaxe;

    .line 1181
    .line 1182
    .line 1183
    move-result-object v2

    .line 1184
    check-cast v2, Ladpt;

    .line 1185
    .line 1186
    invoke-virtual {v9}, Laawz;->O()V

    .line 1187
    .line 1188
    .line 1189
    iget-object v3, v9, Laawz;->b:Laaxe;

    .line 1190
    .line 1191
    check-cast v3, Ladrf;

    .line 1192
    .line 1193
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1194
    .line 1195
    .line 1196
    iput-object v2, v3, Ladrf;->f:Ladpt;

    .line 1197
    .line 1198
    iget v2, v3, Ladrf;->b:I

    .line 1199
    .line 1200
    or-int/lit8 v2, v2, 0x8

    .line 1201
    .line 1202
    iput v2, v3, Ladrf;->b:I

    .line 1203
    .line 1204
    invoke-virtual {v9}, Laawz;->J()Laaxe;

    .line 1205
    .line 1206
    .line 1207
    move-result-object v2

    .line 1208
    check-cast v2, Ladrf;

    .line 1209
    .line 1210
    invoke-static {}, Luwd;->a()Luwc;

    .line 1211
    .line 1212
    .line 1213
    move-result-object v3

    .line 1214
    iput-object v1, v3, Luwc;->a:Ljava/lang/String;

    .line 1215
    .line 1216
    move/from16 v1, p1

    .line 1217
    .line 1218
    invoke-virtual {v3, v1}, Luwc;->d(Z)V

    .line 1219
    .line 1220
    .line 1221
    iput-object v0, v3, Luwc;->d:Lvbs;

    .line 1222
    .line 1223
    invoke-virtual {v3, v2}, Luwc;->g(Ladrf;)V

    .line 1224
    .line 1225
    .line 1226
    iput-object v4, v3, Luwc;->b:Ladpo;

    .line 1227
    .line 1228
    if-eq v5, v1, :cond_18

    .line 1229
    .line 1230
    invoke-virtual {v3, v1}, Luwc;->e(Z)V

    .line 1231
    .line 1232
    .line 1233
    :cond_18
    move-object/from16 v1, v16

    .line 1234
    .line 1235
    iget-object v0, v1, Luzp;->c:Luwg;

    .line 1236
    .line 1237
    invoke-virtual {v3}, Luwc;->a()Luwd;

    .line 1238
    .line 1239
    .line 1240
    move-result-object v1

    .line 1241
    invoke-virtual {v0, v1}, Luwg;->a(Luwd;)Lycb;

    .line 1242
    .line 1243
    .line 1244
    move-result-object v0

    .line 1245
    return-object v0
.end method
