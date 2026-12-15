.class public final Lusx;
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
    iput p2, p0, Lusx;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lusx;->a:Labug;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final synthetic get()Ljava/lang/Object;
    .locals 9

    .line 1
    iget v0, p0, Lusx;->$cid:I

    .line 2
    .line 3
    const-string v1, "Cannot return null from a non-@Nullable @Provides method"

    .line 4
    .line 5
    packed-switch v0, :pswitch_data_0

    .line 6
    .line 7
    .line 8
    new-instance v0, Luzx;

    .line 9
    .line 10
    iget-object p0, p0, Lusx;->a:Labug;

    .line 11
    .line 12
    invoke-direct {v0, p0}, Luzx;-><init>(Lactd;)V

    .line 13
    .line 14
    .line 15
    return-object v0

    .line 16
    :pswitch_0
    iget-object p0, p0, Lusx;->a:Labug;

    .line 17
    .line 18
    check-cast p0, Labuc;

    .line 19
    .line 20
    iget-object p0, p0, Labuc;->a:Ljava/lang/Object;

    .line 21
    .line 22
    check-cast p0, Lwrk;

    .line 23
    .line 24
    invoke-virtual {p0}, Lwrk;->f()Z

    .line 25
    .line 26
    .line 27
    move-result v0

    .line 28
    if-eqz v0, :cond_0

    .line 29
    .line 30
    invoke-virtual {p0}, Lwrk;->b()Ljava/lang/Object;

    .line 31
    .line 32
    .line 33
    move-result-object p0

    .line 34
    check-cast p0, Landroid/os/Looper;

    .line 35
    .line 36
    goto :goto_0

    .line 37
    :cond_0
    new-instance p0, Landroid/os/HandlerThread;

    .line 38
    .line 39
    const-string v0, "Primes-Jank"

    .line 40
    .line 41
    const/16 v1, 0xa

    .line 42
    .line 43
    invoke-direct {p0, v0, v1}, Landroid/os/HandlerThread;-><init>(Ljava/lang/String;I)V

    .line 44
    .line 45
    .line 46
    invoke-virtual {p0}, Landroid/os/HandlerThread;->start()V

    .line 47
    .line 48
    .line 49
    invoke-virtual {p0}, Landroid/os/HandlerThread;->getLooper()Landroid/os/Looper;

    .line 50
    .line 51
    .line 52
    move-result-object p0

    .line 53
    :goto_0
    new-instance v0, Landroid/os/Handler;

    .line 54
    .line 55
    invoke-direct {v0, p0}, Landroid/os/Handler;-><init>(Landroid/os/Looper;)V

    .line 56
    .line 57
    .line 58
    return-object v0

    .line 59
    :pswitch_1
    iget-object p0, p0, Lusx;->a:Labug;

    .line 60
    .line 61
    check-cast p0, Labuc;

    .line 62
    .line 63
    iget-object p0, p0, Labuc;->a:Ljava/lang/Object;

    .line 64
    .line 65
    check-cast p0, Lwrk;

    .line 66
    .line 67
    invoke-virtual {p0}, Lwrk;->f()Z

    .line 68
    .line 69
    .line 70
    move-result p0

    .line 71
    if-eqz p0, :cond_1

    .line 72
    .line 73
    invoke-static {}, Lwnj;->b()Lwnh;

    .line 74
    .line 75
    .line 76
    move-result-object p0

    .line 77
    sget-object v0, Luxz;->c:Lwcs;

    .line 78
    .line 79
    new-instance v1, Luxz;

    .line 80
    .line 81
    invoke-direct {v1}, Luxz;-><init>()V

    .line 82
    .line 83
    .line 84
    invoke-interface {p0, v0, v1}, Lwnh;->a(Lwcs;Ljava/lang/Object;)V

    .line 85
    .line 86
    .line 87
    check-cast p0, Lwnj;

    .line 88
    .line 89
    invoke-virtual {p0}, Lwnj;->d()Lwnj;

    .line 90
    .line 91
    .line 92
    move-result-object p0

    .line 93
    new-instance v0, Lxev;

    .line 94
    .line 95
    invoke-direct {v0, p0}, Lxev;-><init>(Ljava/lang/Object;)V

    .line 96
    .line 97
    .line 98
    goto :goto_1

    .line 99
    :cond_1
    sget-object p0, Lxej;->a:Lxej;

    .line 100
    .line 101
    move-object v0, p0

    .line 102
    :goto_1
    invoke-static {v0}, Lzws;->l(Ljava/lang/Object;)V

    .line 103
    .line 104
    .line 105
    return-object v0

    .line 106
    :pswitch_2
    iget-object p0, p0, Lusx;->a:Labug;

    .line 107
    .line 108
    check-cast p0, Labuc;

    .line 109
    .line 110
    iget-object p0, p0, Labuc;->a:Ljava/lang/Object;

    .line 111
    .line 112
    check-cast p0, Lwrk;

    .line 113
    .line 114
    invoke-virtual {p0}, Lwrk;->f()Z

    .line 115
    .line 116
    .line 117
    move-result p0

    .line 118
    new-instance v0, Ltri;

    .line 119
    .line 120
    if-nez p0, :cond_2

    .line 121
    .line 122
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 123
    .line 124
    .line 125
    return-object v0

    .line 126
    :cond_2
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 127
    .line 128
    .line 129
    return-object v0

    .line 130
    :pswitch_3
    iget-object p0, p0, Lusx;->a:Labug;

    .line 131
    .line 132
    check-cast p0, Labuc;

    .line 133
    .line 134
    iget-object p0, p0, Labuc;->a:Ljava/lang/Object;

    .line 135
    .line 136
    check-cast p0, Lwrk;

    .line 137
    .line 138
    invoke-virtual {p0}, Lwrk;->f()Z

    .line 139
    .line 140
    .line 141
    move-result p0

    .line 142
    new-instance v0, Ltri;

    .line 143
    .line 144
    if-nez p0, :cond_3

    .line 145
    .line 146
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 147
    .line 148
    .line 149
    return-object v0

    .line 150
    :cond_3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 151
    .line 152
    .line 153
    return-object v0

    .line 154
    :pswitch_4
    iget-object p0, p0, Lusx;->a:Labug;

    .line 155
    .line 156
    invoke-interface {p0}, Labug;->get()Ljava/lang/Object;

    .line 157
    .line 158
    .line 159
    move-result-object p0

    .line 160
    check-cast p0, Lucg;

    .line 161
    .line 162
    new-instance v0, Luyd;

    .line 163
    .line 164
    invoke-direct {v0, p0}, Luyd;-><init>(Lucg;)V

    .line 165
    .line 166
    .line 167
    return-object v0

    .line 168
    :pswitch_5
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 169
    .line 170
    const/16 v2, 0x1e

    .line 171
    .line 172
    if-lt v0, v2, :cond_4

    .line 173
    .line 174
    iget-object p0, p0, Lusx;->a:Labug;

    .line 175
    .line 176
    invoke-interface {p0}, Lactd;->get()Ljava/lang/Object;

    .line 177
    .line 178
    .line 179
    move-result-object p0

    .line 180
    check-cast p0, Luwi;

    .line 181
    .line 182
    new-instance v0, Lxev;

    .line 183
    .line 184
    invoke-direct {v0, p0}, Lxev;-><init>(Ljava/lang/Object;)V

    .line 185
    .line 186
    .line 187
    goto :goto_2

    .line 188
    :cond_4
    sget-object p0, Lxej;->a:Lxej;

    .line 189
    .line 190
    move-object v0, p0

    .line 191
    :goto_2
    if-nez v0, :cond_5

    .line 192
    .line 193
    new-instance p0, Ljava/lang/NullPointerException;

    .line 194
    .line 195
    invoke-direct {p0, v1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 196
    .line 197
    .line 198
    throw p0

    .line 199
    :pswitch_6
    iget-object p0, p0, Lusx;->a:Labug;

    .line 200
    .line 201
    invoke-interface {p0}, Labug;->get()Ljava/lang/Object;

    .line 202
    .line 203
    .line 204
    move-result-object p0

    .line 205
    check-cast p0, Lwsp;

    .line 206
    .line 207
    new-instance v0, Luwn;

    .line 208
    .line 209
    invoke-direct {v0, p0}, Luwn;-><init>(Lwsp;)V

    .line 210
    .line 211
    .line 212
    return-object v0

    .line 213
    :pswitch_7
    iget-object p0, p0, Lusx;->a:Labug;

    .line 214
    .line 215
    check-cast p0, Luch;

    .line 216
    .line 217
    invoke-virtual {p0}, Luch;->a()Landroid/content/Context;

    .line 218
    .line 219
    .line 220
    move-result-object p0

    .line 221
    invoke-virtual {p0}, Landroid/content/Context;->getPackageManager()Landroid/content/pm/PackageManager;

    .line 222
    .line 223
    .line 224
    move-result-object v0

    .line 225
    invoke-virtual {p0}, Landroid/content/Context;->getPackageName()Ljava/lang/String;

    .line 226
    .line 227
    .line 228
    move-result-object v3

    .line 229
    const/4 p0, 0x0

    .line 230
    :try_start_0
    invoke-virtual {v0, v3, p0}, Landroid/content/pm/PackageManager;->getPackageInfo(Ljava/lang/String;I)Landroid/content/pm/PackageInfo;

    .line 231
    .line 232
    .line 233
    move-result-object v0

    .line 234
    new-instance v1, Laekn;

    .line 235
    .line 236
    iget-object v2, v0, Landroid/content/pm/PackageInfo;->versionName:Ljava/lang/String;

    .line 237
    .line 238
    iget v0, v0, Landroid/content/pm/PackageInfo;->versionCode:I

    .line 239
    .line 240
    invoke-direct {v1, v2, v0}, Laekn;-><init>(Ljava/lang/String;I)V
    :try_end_0
    .catch Landroid/content/pm/PackageManager$NameNotFoundException; {:try_start_0 .. :try_end_0} :catch_0

    .line 241
    .line 242
    .line 243
    move-object v0, v1

    .line 244
    return-object v0

    .line 245
    :catch_0
    move-exception v0

    .line 246
    move-object v8, v0

    .line 247
    sget-object v0, Lusp;->a:Lxhg;

    .line 248
    .line 249
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 250
    .line 251
    .line 252
    move-result-object v1

    .line 253
    const/16 v6, 0x5c

    .line 254
    .line 255
    const-string v7, "PrimesCoreMetricDaggerModule.java"

    .line 256
    .line 257
    const-string v2, "Failed to get PackageInfo for: %s"

    .line 258
    .line 259
    const-string v4, "com/google/android/libraries/performance/primes/metrics/core/PrimesCoreMetricDaggerModule"

    .line 260
    .line 261
    const-string v5, "provideVersionNameAndCode"

    .line 262
    .line 263
    invoke-static/range {v1 .. v8}, La;->cl(Lxhu;Ljava/lang/String;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 264
    .line 265
    .line 266
    new-instance v0, Laekn;

    .line 267
    .line 268
    const/4 v1, 0x0

    .line 269
    invoke-direct {v0, v1, p0}, Laekn;-><init>(Ljava/lang/String;I)V

    .line 270
    .line 271
    .line 272
    return-object v0

    .line 273
    :pswitch_8
    iget-object p0, p0, Lusx;->a:Labug;

    .line 274
    .line 275
    check-cast p0, Luch;

    .line 276
    .line 277
    invoke-virtual {p0}, Luch;->a()Landroid/content/Context;

    .line 278
    .line 279
    .line 280
    move-result-object p0

    .line 281
    sget v0, Llid;->c:I

    .line 282
    .line 283
    invoke-static {p0}, Lliu;->a(Landroid/content/Context;)I

    .line 284
    .line 285
    .line 286
    move-result p0

    .line 287
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 288
    .line 289
    .line 290
    move-result-object v0

    .line 291
    return-object v0

    .line 292
    :pswitch_9
    iget-object p0, p0, Lusx;->a:Labug;

    .line 293
    .line 294
    invoke-static {p0}, Labua;->a(Labug;)Labso;

    .line 295
    .line 296
    .line 297
    move-result-object p0

    .line 298
    new-instance v0, Luwe;

    .line 299
    .line 300
    invoke-direct {v0, p0}, Luwe;-><init>(Labso;)V

    .line 301
    .line 302
    .line 303
    return-object v0

    .line 304
    :pswitch_a
    iget-object p0, p0, Lusx;->a:Labug;

    .line 305
    .line 306
    check-cast p0, Luch;

    .line 307
    .line 308
    invoke-virtual {p0}, Luch;->a()Landroid/content/Context;

    .line 309
    .line 310
    .line 311
    move-result-object p0

    .line 312
    new-instance v0, Luvd;

    .line 313
    .line 314
    invoke-direct {v0, p0}, Luvd;-><init>(Landroid/content/Context;)V

    .line 315
    .line 316
    .line 317
    return-object v0

    .line 318
    :pswitch_b
    iget-object p0, p0, Lusx;->a:Labug;

    .line 319
    .line 320
    invoke-interface {p0}, Labug;->get()Ljava/lang/Object;

    .line 321
    .line 322
    .line 323
    move-result-object p0

    .line 324
    new-instance v0, Luva;

    .line 325
    .line 326
    check-cast p0, Luuz;

    .line 327
    .line 328
    invoke-direct {v0, p0}, Luva;-><init>(Luuz;)V

    .line 329
    .line 330
    .line 331
    return-object v0

    .line 332
    :pswitch_c
    iget-object p0, p0, Lusx;->a:Labug;

    .line 333
    .line 334
    invoke-interface {p0}, Labug;->get()Ljava/lang/Object;

    .line 335
    .line 336
    .line 337
    move-result-object p0

    .line 338
    check-cast p0, Luwe;

    .line 339
    .line 340
    new-instance v0, Luuz;

    .line 341
    .line 342
    invoke-direct {v0, p0}, Luuz;-><init>(Luwe;)V

    .line 343
    .line 344
    .line 345
    return-object v0

    .line 346
    :pswitch_d
    iget-object p0, p0, Lusx;->a:Labug;

    .line 347
    .line 348
    check-cast p0, Labuc;

    .line 349
    .line 350
    iget-object p0, p0, Labuc;->a:Ljava/lang/Object;

    .line 351
    .line 352
    check-cast p0, Lwrk;

    .line 353
    .line 354
    sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 355
    .line 356
    invoke-virtual {p0, v0}, Lwrk;->d(Ljava/lang/Object;)Ljava/lang/Object;

    .line 357
    .line 358
    .line 359
    move-result-object p0

    .line 360
    move-object v0, p0

    .line 361
    check-cast v0, Ljava/lang/Boolean;

    .line 362
    .line 363
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 364
    .line 365
    .line 366
    goto :goto_3

    .line 367
    :pswitch_e
    iget-object p0, p0, Lusx;->a:Labug;

    .line 368
    .line 369
    invoke-static {p0}, Labua;->a(Labug;)Labso;

    .line 370
    .line 371
    .line 372
    move-result-object p0

    .line 373
    new-instance v0, Luto;

    .line 374
    .line 375
    invoke-direct {v0, p0}, Luto;-><init>(Labso;)V

    .line 376
    .line 377
    .line 378
    goto :goto_3

    .line 379
    :pswitch_f
    iget-object p0, p0, Lusx;->a:Labug;

    .line 380
    .line 381
    check-cast p0, Labui;

    .line 382
    .line 383
    invoke-virtual {p0}, Labui;->a()Ljava/util/Set;

    .line 384
    .line 385
    .line 386
    move-result-object p0

    .line 387
    invoke-static {p0}, Lxaf;->n(Ljava/util/Collection;)Lxaf;

    .line 388
    .line 389
    .line 390
    move-result-object v0

    .line 391
    if-nez v0, :cond_5

    .line 392
    .line 393
    new-instance p0, Ljava/lang/NullPointerException;

    .line 394
    .line 395
    invoke-direct {p0, v1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 396
    .line 397
    .line 398
    throw p0

    .line 399
    :pswitch_10
    iget-object p0, p0, Lusx;->a:Labug;

    .line 400
    .line 401
    invoke-interface {p0}, Labug;->get()Ljava/lang/Object;

    .line 402
    .line 403
    .line 404
    move-result-object p0

    .line 405
    check-cast p0, Lmph;

    .line 406
    .line 407
    new-instance v0, Lutl;

    .line 408
    .line 409
    invoke-direct {v0, p0}, Lutl;-><init>(Lmph;)V

    .line 410
    .line 411
    .line 412
    goto :goto_3

    .line 413
    :pswitch_11
    iget-object p0, p0, Lusx;->a:Labug;

    .line 414
    .line 415
    check-cast p0, Luch;

    .line 416
    .line 417
    invoke-virtual {p0}, Luch;->a()Landroid/content/Context;

    .line 418
    .line 419
    .line 420
    move-result-object p0

    .line 421
    sget-object v0, Labxc;->a:Labxc;

    .line 422
    .line 423
    iget-object v0, v0, Labxc;->b:Labxd;

    .line 424
    .line 425
    sget-object v0, Labxd;->d:Lveu;

    .line 426
    .line 427
    invoke-interface {v0, p0}, Lveu;->je(Landroid/content/Context;)Ljava/lang/Object;

    .line 428
    .line 429
    .line 430
    move-result-object p0

    .line 431
    move-object v0, p0

    .line 432
    check-cast v0, Ladql;

    .line 433
    .line 434
    goto :goto_3

    .line 435
    :pswitch_12
    iget-object p0, p0, Lusx;->a:Labug;

    .line 436
    .line 437
    check-cast p0, Luch;

    .line 438
    .line 439
    invoke-virtual {p0}, Luch;->a()Landroid/content/Context;

    .line 440
    .line 441
    .line 442
    move-result-object p0

    .line 443
    sget-object v0, Labwy;->a:Labwy;

    .line 444
    .line 445
    iget-object v0, v0, Labwy;->b:Labwz;

    .line 446
    .line 447
    sget-object v0, Labwz;->a:Lveu;

    .line 448
    .line 449
    invoke-interface {v0, p0}, Lveu;->je(Landroid/content/Context;)Ljava/lang/Object;

    .line 450
    .line 451
    .line 452
    move-result-object p0

    .line 453
    move-object v0, p0

    .line 454
    check-cast v0, Ladql;

    .line 455
    .line 456
    goto :goto_3

    .line 457
    :pswitch_13
    iget-object p0, p0, Lusx;->a:Labug;

    .line 458
    .line 459
    check-cast p0, Luch;

    .line 460
    .line 461
    invoke-virtual {p0}, Luch;->a()Landroid/content/Context;

    .line 462
    .line 463
    .line 464
    move-result-object p0

    .line 465
    sget-object v0, Labxa;->a:Labxa;

    .line 466
    .line 467
    iget-object v0, v0, Labxa;->b:Labxb;

    .line 468
    .line 469
    sget-object v0, Labxb;->b:Lveu;

    .line 470
    .line 471
    invoke-interface {v0, p0}, Lveu;->je(Landroid/content/Context;)Ljava/lang/Object;

    .line 472
    .line 473
    .line 474
    move-result-object p0

    .line 475
    move-object v0, p0

    .line 476
    check-cast v0, Ladql;

    .line 477
    .line 478
    :cond_5
    :goto_3
    return-object v0

    .line 479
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
