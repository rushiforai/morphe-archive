.class public final synthetic Luzq;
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
    iput p2, p0, Luzq;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Luzq;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final get()Ljava/lang/Object;
    .locals 8

    .line 1
    iget v0, p0, Luzq;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    packed-switch v0, :pswitch_data_0

    .line 5
    .line 6
    .line 7
    iget-object p0, p0, Luzq;->a:Ljava/lang/Object;

    .line 8
    .line 9
    check-cast p0, Landroid/content/Context;

    .line 10
    .line 11
    invoke-static {p0}, Lliv;->a(Landroid/content/Context;)Lliv;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    return-object p0

    .line 16
    :pswitch_0
    iget-object p0, p0, Luzq;->a:Ljava/lang/Object;

    .line 17
    .line 18
    invoke-interface {p0}, Lwsj;->get()Ljava/lang/Object;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    check-cast p0, Lycf;

    .line 23
    .line 24
    invoke-static {p0}, Lwcs;->bA(Ljava/lang/Object;)V

    .line 25
    .line 26
    .line 27
    new-instance v0, Llai;

    .line 28
    .line 29
    const/16 v1, 0xf

    .line 30
    .line 31
    invoke-direct {v0, v1}, Llai;-><init>(I)V

    .line 32
    .line 33
    .line 34
    const-wide/16 v1, 0x2710

    .line 35
    .line 36
    sget-object v3, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 37
    .line 38
    invoke-interface {p0, v0, v1, v2, v3}, Lycf;->b(Ljava/util/concurrent/Callable;JLjava/util/concurrent/TimeUnit;)Lycd;

    .line 39
    .line 40
    .line 41
    move-result-object p0

    .line 42
    return-object p0

    .line 43
    :pswitch_1
    iget-object p0, p0, Luzq;->a:Ljava/lang/Object;

    .line 44
    .line 45
    move-object v0, p0

    .line 46
    check-cast v0, Lvfx;

    .line 47
    .line 48
    iget-object v1, v0, Lvfx;->e:Lwsj;

    .line 49
    .line 50
    invoke-interface {v1}, Lwsj;->get()Ljava/lang/Object;

    .line 51
    .line 52
    .line 53
    move-result-object v1

    .line 54
    check-cast v1, Lycf;

    .line 55
    .line 56
    invoke-virtual {v1}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 57
    .line 58
    .line 59
    iget-object v0, v0, Lvfx;->d:Lwsj;

    .line 60
    .line 61
    invoke-interface {v0}, Lwsj;->get()Ljava/lang/Object;

    .line 62
    .line 63
    .line 64
    move-result-object v0

    .line 65
    check-cast v0, Lucg;

    .line 66
    .line 67
    invoke-virtual {v0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 68
    .line 69
    .line 70
    iget-object v0, v0, Lucg;->a:Ljava/lang/Object;

    .line 71
    .line 72
    check-cast v0, Lmfb;

    .line 73
    .line 74
    invoke-virtual {v0}, Lmfb;->d()Lmgt;

    .line 75
    .line 76
    .line 77
    move-result-object v0

    .line 78
    invoke-static {v0}, Lucg;->l(Lmgt;)Lycb;

    .line 79
    .line 80
    .line 81
    move-result-object v0

    .line 82
    invoke-static {v0}, Lybv;->v(Lycb;)Lybv;

    .line 83
    .line 84
    .line 85
    move-result-object v0

    .line 86
    new-instance v2, Lunm;

    .line 87
    .line 88
    const/16 v3, 0xb

    .line 89
    .line 90
    invoke-direct {v2, v3}, Lunm;-><init>(I)V

    .line 91
    .line 92
    .line 93
    const-class v4, Lvdl;

    .line 94
    .line 95
    invoke-virtual {v0, v4, v2, v1}, Lybv;->t(Ljava/lang/Class;Lwqz;Ljava/util/concurrent/Executor;)Lybv;

    .line 96
    .line 97
    .line 98
    move-result-object v0

    .line 99
    new-instance v2, Lubq;

    .line 100
    .line 101
    const/16 v4, 0xe

    .line 102
    .line 103
    invoke-direct {v2, p0, v4}, Lubq;-><init>(Ljava/lang/Object;I)V

    .line 104
    .line 105
    .line 106
    invoke-virtual {v0, v2, v1}, Lybv;->w(Lwqz;Ljava/util/concurrent/Executor;)Lybv;

    .line 107
    .line 108
    .line 109
    move-result-object p0

    .line 110
    new-instance v0, Lutr;

    .line 111
    .line 112
    invoke-direct {v0, p0, v3}, Lutr;-><init>(Ljava/lang/Object;I)V

    .line 113
    .line 114
    .line 115
    invoke-interface {p0, v0, v1}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 116
    .line 117
    .line 118
    return-object p0

    .line 119
    :pswitch_2
    iget-object p0, p0, Luzq;->a:Ljava/lang/Object;

    .line 120
    .line 121
    sget-object v0, Lvdu;->a:Lxnn;

    .line 122
    .line 123
    check-cast p0, Laawg;

    .line 124
    .line 125
    invoke-virtual {p0}, Laawg;->A()[B

    .line 126
    .line 127
    .line 128
    move-result-object p0

    .line 129
    invoke-virtual {v0, p0}, Lxnn;->j([B)Ljava/lang/String;

    .line 130
    .line 131
    .line 132
    move-result-object p0

    .line 133
    return-object p0

    .line 134
    :pswitch_3
    sget v0, Lvde;->c:I

    .line 135
    .line 136
    iget-object p0, p0, Luzq;->a:Ljava/lang/Object;

    .line 137
    .line 138
    check-cast p0, Landroid/content/Context;

    .line 139
    .line 140
    invoke-static {p0}, Lvcu;->a(Landroid/content/Context;)Lwrk;

    .line 141
    .line 142
    .line 143
    move-result-object p0

    .line 144
    return-object p0

    .line 145
    :pswitch_4
    iget-object p0, p0, Luzq;->a:Ljava/lang/Object;

    .line 146
    .line 147
    check-cast p0, Lvmi;

    .line 148
    .line 149
    iget-object p0, p0, Lvmi;->e:Ljava/lang/Object;

    .line 150
    .line 151
    sget-object v0, Lvcz;->a:Ljava/util/concurrent/atomic/AtomicReference;

    .line 152
    .line 153
    :try_start_0
    check-cast p0, Landroid/content/Context;

    .line 154
    .line 155
    invoke-virtual {p0}, Landroid/content/Context;->getPackageManager()Landroid/content/pm/PackageManager;

    .line 156
    .line 157
    .line 158
    move-result-object p0

    .line 159
    const-string v0, "com.google.android.gms"

    .line 160
    .line 161
    invoke-virtual {p0, v0, v1}, Landroid/content/pm/PackageManager;->getApplicationInfo(Ljava/lang/String;I)Landroid/content/pm/ApplicationInfo;

    .line 162
    .line 163
    .line 164
    move-result-object p0

    .line 165
    invoke-static {p0}, Lwrk;->i(Ljava/lang/Object;)Lwrk;

    .line 166
    .line 167
    .line 168
    move-result-object p0
    :try_end_0
    .catch Landroid/content/pm/PackageManager$NameNotFoundException; {:try_start_0 .. :try_end_0} :catch_0

    .line 169
    return-object p0

    .line 170
    :catch_0
    sget-object p0, Lwpr;->a:Lwpr;

    .line 171
    .line 172
    return-object p0

    .line 173
    :pswitch_5
    iget-object p0, p0, Luzq;->a:Ljava/lang/Object;

    .line 174
    .line 175
    new-instance v0, Lvfk;

    .line 176
    .line 177
    check-cast p0, Lvmi;

    .line 178
    .line 179
    iget-object p0, p0, Lvmi;->a:Ljava/lang/Object;

    .line 180
    .line 181
    invoke-direct {v0, p0}, Lvfk;-><init>(Lwsj;)V

    .line 182
    .line 183
    .line 184
    new-instance p0, Lwrt;

    .line 185
    .line 186
    invoke-direct {p0, v0}, Lwrt;-><init>(Ljava/lang/Object;)V

    .line 187
    .line 188
    .line 189
    return-object p0

    .line 190
    :pswitch_6
    sget-object v0, Lvcz;->a:Ljava/util/concurrent/atomic/AtomicReference;

    .line 191
    .line 192
    new-instance v0, Lysr;

    .line 193
    .line 194
    iget-object p0, p0, Luzq;->a:Ljava/lang/Object;

    .line 195
    .line 196
    invoke-direct {v0, p0}, Lysr;-><init>(Ljava/util/List;)V

    .line 197
    .line 198
    .line 199
    goto :goto_0

    .line 200
    :pswitch_7
    sget-object v0, Lvcz;->a:Ljava/util/concurrent/atomic/AtomicReference;

    .line 201
    .line 202
    new-instance v0, Lucg;

    .line 203
    .line 204
    sget-object v1, Lmet;->a:Lrig;

    .line 205
    .line 206
    iget-object p0, p0, Luzq;->a:Ljava/lang/Object;

    .line 207
    .line 208
    new-instance v1, Lmfb;

    .line 209
    .line 210
    check-cast p0, Landroid/content/Context;

    .line 211
    .line 212
    invoke-direct {v1, p0}, Lmfb;-><init>(Landroid/content/Context;)V

    .line 213
    .line 214
    .line 215
    invoke-direct {v0, v1}, Lucg;-><init>(Ljava/lang/Object;)V

    .line 216
    .line 217
    .line 218
    :goto_0
    move-object p0, v0

    .line 219
    return-object p0

    .line 220
    :pswitch_8
    sget-object v0, Lvcz;->a:Ljava/util/concurrent/atomic/AtomicReference;

    .line 221
    .line 222
    new-instance v0, Lvmi;

    .line 223
    .line 224
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 225
    .line 226
    .line 227
    iget-object p0, p0, Luzq;->a:Ljava/lang/Object;

    .line 228
    .line 229
    iput-object p0, v0, Lvmi;->e:Ljava/lang/Object;

    .line 230
    .line 231
    iget-object p0, v0, Lvmi;->e:Ljava/lang/Object;

    .line 232
    .line 233
    invoke-virtual {p0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 234
    .line 235
    .line 236
    iget-object v2, v0, Lvmi;->a:Ljava/lang/Object;

    .line 237
    .line 238
    if-nez v2, :cond_0

    .line 239
    .line 240
    sget-object v2, Lvcz;->b:Lwsj;

    .line 241
    .line 242
    iput-object v2, v0, Lvmi;->a:Ljava/lang/Object;

    .line 243
    .line 244
    :cond_0
    iget-object v2, v0, Lvmi;->f:Ljava/lang/Object;

    .line 245
    .line 246
    if-nez v2, :cond_1

    .line 247
    .line 248
    new-instance v2, Luzq;

    .line 249
    .line 250
    const/4 v3, 0x4

    .line 251
    invoke-direct {v2, p0, v3}, Luzq;-><init>(Ljava/lang/Object;I)V

    .line 252
    .line 253
    .line 254
    invoke-static {v2}, Lwcs;->bc(Lwsj;)Lwsj;

    .line 255
    .line 256
    .line 257
    move-result-object p0

    .line 258
    iput-object p0, v0, Lvmi;->f:Ljava/lang/Object;

    .line 259
    .line 260
    :cond_1
    iget-object p0, v0, Lvmi;->d:Ljava/lang/Object;

    .line 261
    .line 262
    if-nez p0, :cond_2

    .line 263
    .line 264
    new-instance p0, Luzq;

    .line 265
    .line 266
    const/4 v2, 0x6

    .line 267
    invoke-direct {p0, v0, v2}, Luzq;-><init>(Ljava/lang/Object;I)V

    .line 268
    .line 269
    .line 270
    iput-object p0, v0, Lvmi;->d:Ljava/lang/Object;

    .line 271
    .line 272
    :cond_2
    iget-object p0, v0, Lvmi;->c:Ljava/lang/Object;

    .line 273
    .line 274
    if-nez p0, :cond_3

    .line 275
    .line 276
    iget-object p0, v0, Lvmi;->e:Ljava/lang/Object;

    .line 277
    .line 278
    new-instance v2, Ljava/util/ArrayList;

    .line 279
    .line 280
    invoke-direct {v2}, Ljava/util/ArrayList;-><init>()V

    .line 281
    .line 282
    .line 283
    const/4 v3, 0x2

    .line 284
    new-array v3, v3, [Lvob;

    .line 285
    .line 286
    new-instance v4, Lzww;

    .line 287
    .line 288
    check-cast p0, Landroid/content/Context;

    .line 289
    .line 290
    const/4 v5, 0x0

    .line 291
    invoke-direct {v4, p0, v5}, Lzww;-><init>(Landroid/content/Context;[B)V

    .line 292
    .line 293
    .line 294
    new-instance p0, Lvml;

    .line 295
    .line 296
    invoke-direct {p0, v4}, Lvml;-><init>(Lzww;)V

    .line 297
    .line 298
    .line 299
    aput-object p0, v3, v1

    .line 300
    .line 301
    new-instance p0, Lvms;

    .line 302
    .line 303
    invoke-direct {p0}, Lvms;-><init>()V

    .line 304
    .line 305
    .line 306
    const/4 v1, 0x1

    .line 307
    aput-object p0, v3, v1

    .line 308
    .line 309
    invoke-static {v2, v3}, Ljava/util/Collections;->addAll(Ljava/util/Collection;[Ljava/lang/Object;)Z

    .line 310
    .line 311
    .line 312
    new-instance p0, Luzq;

    .line 313
    .line 314
    const/4 v1, 0x5

    .line 315
    invoke-direct {p0, v2, v1}, Luzq;-><init>(Ljava/lang/Object;I)V

    .line 316
    .line 317
    .line 318
    invoke-static {p0}, Lwcs;->bc(Lwsj;)Lwsj;

    .line 319
    .line 320
    .line 321
    move-result-object p0

    .line 322
    iput-object p0, v0, Lvmi;->c:Ljava/lang/Object;

    .line 323
    .line 324
    :cond_3
    iget-object p0, v0, Lvmi;->b:Ljava/lang/Object;

    .line 325
    .line 326
    if-nez p0, :cond_4

    .line 327
    .line 328
    new-instance p0, Luzq;

    .line 329
    .line 330
    const/4 v1, 0x7

    .line 331
    invoke-direct {p0, v0, v1}, Luzq;-><init>(Ljava/lang/Object;I)V

    .line 332
    .line 333
    .line 334
    iput-object p0, v0, Lvmi;->b:Ljava/lang/Object;

    .line 335
    .line 336
    :cond_4
    new-instance v1, Lvcz;

    .line 337
    .line 338
    iget-object p0, v0, Lvmi;->e:Ljava/lang/Object;

    .line 339
    .line 340
    iget-object v3, v0, Lvmi;->a:Ljava/lang/Object;

    .line 341
    .line 342
    iget-object v4, v0, Lvmi;->f:Ljava/lang/Object;

    .line 343
    .line 344
    iget-object v5, v0, Lvmi;->d:Ljava/lang/Object;

    .line 345
    .line 346
    iget-object v6, v0, Lvmi;->c:Ljava/lang/Object;

    .line 347
    .line 348
    iget-object v7, v0, Lvmi;->b:Ljava/lang/Object;

    .line 349
    .line 350
    move-object v2, p0

    .line 351
    check-cast v2, Landroid/content/Context;

    .line 352
    .line 353
    invoke-direct/range {v1 .. v7}, Lvcz;-><init>(Landroid/content/Context;Lwsj;Lwsj;Lwsj;Lwsj;Lwsj;)V

    .line 354
    .line 355
    .line 356
    move-object p0, v1

    .line 357
    goto :goto_3

    .line 358
    :pswitch_9
    iget-object p0, p0, Luzq;->a:Ljava/lang/Object;

    .line 359
    .line 360
    check-cast p0, Luss;

    .line 361
    .line 362
    invoke-virtual {p0}, Luss;->a()Luzf;

    .line 363
    .line 364
    .line 365
    move-result-object p0

    .line 366
    goto :goto_3

    .line 367
    :pswitch_a
    iget-object p0, p0, Luzq;->a:Ljava/lang/Object;

    .line 368
    .line 369
    sget v0, Luyh;->a:I

    .line 370
    .line 371
    sget-wide v0, Luyg;->a:J

    .line 372
    .line 373
    const-wide/16 v2, 0x0

    .line 374
    .line 375
    cmp-long v4, v0, v2

    .line 376
    .line 377
    if-nez v4, :cond_7

    .line 378
    .line 379
    const-class v4, Luyg;

    .line 380
    .line 381
    monitor-enter v4

    .line 382
    :try_start_1
    sget-wide v0, Luyg;->a:J

    .line 383
    .line 384
    cmp-long v2, v0, v2

    .line 385
    .line 386
    if-nez v2, :cond_6

    .line 387
    .line 388
    check-cast p0, Landroid/content/Context;

    .line 389
    .line 390
    invoke-static {p0}, Luyg;->a(Landroid/content/Context;)Lwrk;

    .line 391
    .line 392
    .line 393
    move-result-object p0

    .line 394
    const/high16 v0, 0x42700000    # 60.0f

    .line 395
    .line 396
    invoke-static {v0}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 397
    .line 398
    .line 399
    move-result-object v1

    .line 400
    invoke-virtual {p0, v1}, Lwrk;->d(Ljava/lang/Object;)Ljava/lang/Object;

    .line 401
    .line 402
    .line 403
    move-result-object p0

    .line 404
    check-cast p0, Ljava/lang/Float;

    .line 405
    .line 406
    invoke-virtual {p0}, Ljava/lang/Float;->floatValue()F

    .line 407
    .line 408
    .line 409
    move-result p0

    .line 410
    const/high16 v1, 0x3f800000    # 1.0f

    .line 411
    .line 412
    cmpg-float v1, p0, v1

    .line 413
    .line 414
    if-ltz v1, :cond_5

    .line 415
    .line 416
    move v0, p0

    .line 417
    :cond_5
    const-wide v1, 0x41cdcd6500000000L    # 1.0E9

    .line 418
    .line 419
    .line 420
    .line 421
    .line 422
    float-to-double v5, v0

    .line 423
    div-double/2addr v1, v5

    .line 424
    invoke-static {v1, v2}, Ljava/lang/Math;->ceil(D)D

    .line 425
    .line 426
    .line 427
    move-result-wide v0

    .line 428
    double-to-long v0, v0

    .line 429
    sput-wide v0, Luyg;->a:J

    .line 430
    .line 431
    :cond_6
    monitor-exit v4

    .line 432
    goto :goto_2

    .line 433
    :goto_1
    monitor-exit v4
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 434
    throw p0

    .line 435
    :catchall_0
    move-exception v0

    .line 436
    move-object p0, v0

    .line 437
    goto :goto_1

    .line 438
    :cond_7
    :goto_2
    invoke-static {v0, v1}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 439
    .line 440
    .line 441
    move-result-object p0

    .line 442
    goto :goto_3

    .line 443
    :pswitch_b
    iget-object p0, p0, Luzq;->a:Ljava/lang/Object;

    .line 444
    .line 445
    check-cast p0, Luzu;

    .line 446
    .line 447
    iget-object p0, p0, Luzu;->b:Landroid/content/Context;

    .line 448
    .line 449
    const-string v0, "getMemoryUsageMetric"

    .line 450
    .line 451
    invoke-static {p0, v0}, Luvf;->b(Landroid/content/Context;Ljava/lang/String;)Luvg;

    .line 452
    .line 453
    .line 454
    move-result-object p0

    .line 455
    :goto_3
    return-object p0

    .line 456
    nop

    .line 457
    :pswitch_data_0
    .packed-switch 0x0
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
