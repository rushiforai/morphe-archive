.class public final synthetic Lrsd;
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
    iput p2, p0, Lrsd;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lrsd;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final get()Ljava/lang/Object;
    .locals 15

    .line 1
    iget v0, p0, Lrsd;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x2

    .line 4
    const-wide/16 v2, 0x0

    .line 5
    .line 6
    const/4 v4, 0x1

    .line 7
    const/4 v5, 0x0

    .line 8
    const/4 v6, 0x0

    .line 9
    packed-switch v0, :pswitch_data_0

    .line 10
    .line 11
    .line 12
    new-instance v0, Lutv;

    .line 13
    .line 14
    invoke-direct {v0, v1}, Lutv;-><init>(I)V

    .line 15
    .line 16
    .line 17
    invoke-static {}, Lj$/util/Comparator$-CC;->reverseOrder()Ljava/util/Comparator;

    .line 18
    .line 19
    .line 20
    move-result-object v1

    .line 21
    invoke-static {v0, v1}, Lj$/util/Comparator$-CC;->comparing(Ljava/util/function/Function;Ljava/util/Comparator;)Ljava/util/Comparator;

    .line 22
    .line 23
    .line 24
    move-result-object v0

    .line 25
    iget-object p0, p0, Lrsd;->a:Ljava/lang/Object;

    .line 26
    .line 27
    invoke-interface {p0}, Labso;->get()Ljava/lang/Object;

    .line 28
    .line 29
    .line 30
    move-result-object p0

    .line 31
    check-cast p0, Ljava/lang/Iterable;

    .line 32
    .line 33
    invoke-static {v0, p0}, Lwyx;->D(Ljava/util/Comparator;Ljava/lang/Iterable;)Lwyx;

    .line 34
    .line 35
    .line 36
    move-result-object v6

    .line 37
    return-object v6

    .line 38
    :pswitch_0
    iget-object p0, p0, Lrsd;->a:Ljava/lang/Object;

    .line 39
    .line 40
    invoke-interface {p0}, Lactd;->get()Ljava/lang/Object;

    .line 41
    .line 42
    .line 43
    move-result-object p0

    .line 44
    move-object v6, p0

    .line 45
    check-cast v6, Ljava/lang/Boolean;

    .line 46
    .line 47
    return-object v6

    .line 48
    :pswitch_1
    iget-object p0, p0, Lrsd;->a:Ljava/lang/Object;

    .line 49
    .line 50
    invoke-interface {p0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 51
    .line 52
    .line 53
    move-result-object p0

    .line 54
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 55
    .line 56
    .line 57
    move-result v0

    .line 58
    if-eqz v0, :cond_0

    .line 59
    .line 60
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 61
    .line 62
    .line 63
    move-result-object v0

    .line 64
    check-cast v0, Lung;

    .line 65
    .line 66
    invoke-virtual {v0}, Lung;->c()J

    .line 67
    .line 68
    .line 69
    move-result-wide v0

    .line 70
    add-long/2addr v2, v0

    .line 71
    goto :goto_0

    .line 72
    :cond_0
    invoke-static {v2, v3}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 73
    .line 74
    .line 75
    move-result-object v6

    .line 76
    return-object v6

    .line 77
    :pswitch_2
    iget-object v1, p0, Lrsd;->a:Ljava/lang/Object;

    .line 78
    .line 79
    move-object p0, v1

    .line 80
    check-cast p0, Luoe;

    .line 81
    .line 82
    iget-object v0, p0, Luoe;->a:Lulo;

    .line 83
    .line 84
    invoke-virtual {v0}, Lulo;->o()Lukd;

    .line 85
    .line 86
    .line 87
    move-result-object v2

    .line 88
    check-cast v2, Luix;

    .line 89
    .line 90
    iget-object v2, v2, Luix;->a:Ljava/lang/String;

    .line 91
    .line 92
    invoke-virtual {v0}, Lulo;->g()Lwyx;

    .line 93
    .line 94
    .line 95
    move-result-object v0

    .line 96
    monitor-enter v1

    .line 97
    :try_start_0
    move-object v3, v1

    .line 98
    check-cast v3, Luoe;

    .line 99
    .line 100
    iget v3, v3, Luoe;->e:I

    .line 101
    .line 102
    add-int/lit8 v6, v3, 0x1

    .line 103
    .line 104
    move-object v7, v1

    .line 105
    check-cast v7, Luoe;

    .line 106
    .line 107
    iput v6, v7, Luoe;->e:I

    .line 108
    .line 109
    monitor-exit v1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 110
    invoke-virtual {v0, v3}, Lwyx;->get(I)Ljava/lang/Object;

    .line 111
    .line 112
    .line 113
    move-result-object v0

    .line 114
    move-object v8, v0

    .line 115
    check-cast v8, Ljava/lang/String;

    .line 116
    .line 117
    invoke-virtual {v8}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 118
    .line 119
    .line 120
    iget-object v7, p0, Luoe;->i:Lvft;

    .line 121
    .line 122
    iget-object v11, p0, Luoe;->c:Ljava/io/File;

    .line 123
    .line 124
    iget-object v0, p0, Luoe;->b:Luli;

    .line 125
    .line 126
    iget-object v10, p0, Luoe;->j:Lvpd;

    .line 127
    .line 128
    move-object v9, v8

    .line 129
    new-instance v8, Lyco;

    .line 130
    .line 131
    invoke-direct {v8}, Lyco;-><init>()V

    .line 132
    .line 133
    .line 134
    iget-boolean p0, v7, Lvft;->a:Z

    .line 135
    .line 136
    invoke-virtual {v0, p0}, Luli;->g(Z)Z

    .line 137
    .line 138
    .line 139
    move-result v1

    .line 140
    if-eqz v1, :cond_1

    .line 141
    .line 142
    sget-object v1, Luro;->a:Luro;

    .line 143
    .line 144
    goto :goto_1

    .line 145
    :cond_1
    sget-object v1, Luro;->b:Luro;

    .line 146
    .line 147
    :goto_1
    invoke-virtual {v0, p0}, Luli;->g(Z)Z

    .line 148
    .line 149
    .line 150
    move-result p0

    .line 151
    new-instance v0, Luki;

    .line 152
    .line 153
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 154
    .line 155
    .line 156
    invoke-virtual {v0, v5}, Luki;->d(Z)V

    .line 157
    .line 158
    .line 159
    invoke-virtual {v0, v5}, Luki;->b(Z)V

    .line 160
    .line 161
    .line 162
    invoke-virtual {v0, p0}, Luki;->e(Z)V

    .line 163
    .line 164
    .line 165
    invoke-virtual {v0, v5}, Luki;->c(Z)V

    .line 166
    .line 167
    .line 168
    invoke-virtual {v0, v5}, Luki;->d(Z)V

    .line 169
    .line 170
    .line 171
    invoke-virtual {v0, v5}, Luki;->b(Z)V

    .line 172
    .line 173
    .line 174
    invoke-virtual {v0}, Luki;->a()Lukj;

    .line 175
    .line 176
    .line 177
    move-result-object p0

    .line 178
    sget-object v0, Lujt;->a:Lxin;

    .line 179
    .line 180
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 181
    .line 182
    .line 183
    move-result-object v0

    .line 184
    check-cast v0, Lxij;

    .line 185
    .line 186
    const-string v3, "com/google/android/libraries/micore/superpacks/packs/HttpDownloadProtocol"

    .line 187
    .line 188
    const-string v6, "download"

    .line 189
    .line 190
    const/16 v12, 0x71

    .line 191
    .line 192
    const-string v13, "HttpDownloadProtocol.java"

    .line 193
    .line 194
    invoke-interface {v0, v3, v6, v12, v13}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 195
    .line 196
    .line 197
    move-result-object v0

    .line 198
    check-cast v0, Lxij;

    .line 199
    .line 200
    sget-object v3, Lulc;->b:Ljava/lang/Object;

    .line 201
    .line 202
    monitor-enter v3

    .line 203
    :try_start_1
    sget-object v6, Lulc;->a:Ljava/util/Set;

    .line 204
    .line 205
    invoke-interface {v6, v2}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 206
    .line 207
    .line 208
    move-result v2

    .line 209
    monitor-exit v3
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 210
    if-eq v4, v2, :cond_2

    .line 211
    .line 212
    move-object v2, v9

    .line 213
    goto :goto_2

    .line 214
    :cond_2
    const-string v2, "redacted"

    .line 215
    .line 216
    :goto_2
    invoke-virtual {v11}, Ljava/io/File;->getName()Ljava/lang/String;

    .line 217
    .line 218
    .line 219
    move-result-object v3

    .line 220
    const-string v6, "Requesting download of URL %s to %s (constraints: %s)"

    .line 221
    .line 222
    invoke-interface {v0, v6, v2, v3, p0}, Lxij;->O(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 223
    .line 224
    .line 225
    invoke-virtual {v11}, Ljava/io/File;->getParentFile()Ljava/io/File;

    .line 226
    .line 227
    .line 228
    move-result-object v0

    .line 229
    invoke-virtual {v0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 230
    .line 231
    .line 232
    invoke-virtual {v11}, Ljava/io/File;->getName()Ljava/lang/String;

    .line 233
    .line 234
    .line 235
    move-result-object v2

    .line 236
    iget-object v3, v7, Lvft;->c:Ljava/lang/Object;

    .line 237
    .line 238
    new-instance v6, Luop;

    .line 239
    .line 240
    invoke-direct/range {v6 .. v11}, Luop;-><init>(Lvft;Lyco;Ljava/lang/String;Lvpd;Ljava/io/File;)V

    .line 241
    .line 242
    .line 243
    move-object v14, v8

    .line 244
    move-object v8, v9

    .line 245
    move-object v13, v10

    .line 246
    new-instance v12, Lunz;

    .line 247
    .line 248
    new-instance v9, Lacjp;

    .line 249
    .line 250
    invoke-direct {v9, v7, v13, v8}, Lacjp;-><init>(Lvft;Lvpd;Ljava/lang/String;)V

    .line 251
    .line 252
    .line 253
    invoke-direct {v12, v0, v2, v9}, Lunz;-><init>(Ljava/io/File;Ljava/lang/String;Lacjp;)V

    .line 254
    .line 255
    .line 256
    move-object v11, v6

    .line 257
    new-instance v6, Lurp;

    .line 258
    .line 259
    move-object v7, v3

    .line 260
    check-cast v7, Lurx;

    .line 261
    .line 262
    move-object v9, v0

    .line 263
    move-object v10, v2

    .line 264
    invoke-direct/range {v6 .. v12}, Lurp;-><init>(Lurx;Ljava/lang/String;Ljava/io/File;Ljava/lang/String;Lurm;Lusa;)V

    .line 265
    .line 266
    .line 267
    invoke-virtual {v6, v1}, Lurp;->g(Luro;)V

    .line 268
    .line 269
    .line 270
    invoke-virtual {v6}, Lurp;->e()Z

    .line 271
    .line 272
    .line 273
    iget-object v0, v13, Lvpd;->a:Ljava/lang/Object;

    .line 274
    .line 275
    check-cast v0, Lulo;

    .line 276
    .line 277
    invoke-virtual {v0}, Lulo;->o()Lukd;

    .line 278
    .line 279
    .line 280
    move-result-object v7

    .line 281
    invoke-virtual {v0}, Lulo;->e()Luld;

    .line 282
    .line 283
    .line 284
    move-result-object v9

    .line 285
    move-object v0, v7

    .line 286
    check-cast v0, Luix;

    .line 287
    .line 288
    iget-object v1, v0, Luix;->a:Ljava/lang/String;

    .line 289
    .line 290
    iget-object v2, v13, Lvpd;->b:Ljava/lang/Object;

    .line 291
    .line 292
    check-cast v2, Ljava/io/File;

    .line 293
    .line 294
    invoke-virtual {v2}, Ljava/io/File;->length()J

    .line 295
    .line 296
    .line 297
    move-result-wide v10

    .line 298
    sget-object v2, Lujr;->a:Lujr;

    .line 299
    .line 300
    invoke-virtual {v2, v1}, Lujr;->b(Ljava/lang/String;)Lujm;

    .line 301
    .line 302
    .line 303
    move-result-object v1

    .line 304
    iget-object v0, v0, Luix;->b:Ljava/lang/String;

    .line 305
    .line 306
    invoke-static {v10, v11}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 307
    .line 308
    .line 309
    move-result-object v2

    .line 310
    new-array v3, v4, [Ljava/lang/Object;

    .line 311
    .line 312
    aput-object v2, v3, v5

    .line 313
    .line 314
    const-string v2, "download"

    .line 315
    .line 316
    invoke-interface {v1, v0, v2, v3}, Lujm;->a(Ljava/lang/String;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 317
    .line 318
    .line 319
    iget-object v0, v13, Lvpd;->c:Ljava/lang/Object;

    .line 320
    .line 321
    check-cast v0, Luoe;

    .line 322
    .line 323
    iget-object v0, v0, Luoe;->h:Luof;

    .line 324
    .line 325
    new-instance v6, Luqf;

    .line 326
    .line 327
    const/4 v13, 0x1

    .line 328
    move-object v12, p0

    .line 329
    invoke-direct/range {v6 .. v13}, Luqf;-><init>(Lukd;Ljava/lang/String;Luld;JLukj;I)V

    .line 330
    .line 331
    .line 332
    iget-object p0, v0, Luof;->e:Lucg;

    .line 333
    .line 334
    invoke-virtual {p0, v6}, Lucg;->r(Luen;)V

    .line 335
    .line 336
    .line 337
    move-object v6, v14

    .line 338
    return-object v6

    .line 339
    :goto_3
    :try_start_2
    monitor-exit v3
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 340
    throw p0

    .line 341
    :catchall_0
    move-exception v0

    .line 342
    move-object p0, v0

    .line 343
    goto :goto_3

    .line 344
    :goto_4
    :try_start_3
    monitor-exit v1
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 345
    throw p0

    .line 346
    :catchall_1
    move-exception v0

    .line 347
    move-object p0, v0

    .line 348
    goto :goto_4

    .line 349
    :pswitch_3
    iget-object p0, p0, Lrsd;->a:Ljava/lang/Object;

    .line 350
    .line 351
    check-cast p0, Lucg;

    .line 352
    .line 353
    invoke-virtual {p0}, Lucg;->c()Ltxl;

    .line 354
    .line 355
    .line 356
    move-result-object p0

    .line 357
    sget-object v0, Ltxl;->d:Ltxl;

    .line 358
    .line 359
    if-ne p0, v0, :cond_3

    .line 360
    .line 361
    move v4, v5

    .line 362
    :cond_3
    invoke-static {v4}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 363
    .line 364
    .line 365
    move-result-object v6

    .line 366
    return-object v6

    .line 367
    :pswitch_4
    iget-object p0, p0, Lrsd;->a:Ljava/lang/Object;

    .line 368
    .line 369
    invoke-interface {p0}, Ltxg;->e()Ltxl;

    .line 370
    .line 371
    .line 372
    move-result-object v6

    .line 373
    sget-object p0, Ltxl;->a:Ltxl;

    .line 374
    .line 375
    if-ne v6, p0, :cond_10

    .line 376
    .line 377
    sget-object v6, Ltxl;->b:Ltxl;

    .line 378
    .line 379
    return-object v6

    .line 380
    :pswitch_5
    iget-object p0, p0, Lrsd;->a:Ljava/lang/Object;

    .line 381
    .line 382
    check-cast p0, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 383
    .line 384
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->C()Lmrd;

    .line 385
    .line 386
    .line 387
    move-result-object v6

    .line 388
    return-object v6

    .line 389
    :pswitch_6
    iget-object p0, p0, Lrsd;->a:Ljava/lang/Object;

    .line 390
    .line 391
    check-cast p0, Landroid/content/Context;

    .line 392
    .line 393
    const-string v0, "com.google.android.aicore"

    .line 394
    .line 395
    invoke-static {p0, v0}, Lvon;->d(Landroid/content/Context;Ljava/lang/String;)J

    .line 396
    .line 397
    .line 398
    move-result-wide v0

    .line 399
    invoke-static {v0, v1}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 400
    .line 401
    .line 402
    move-result-object v6

    .line 403
    return-object v6

    .line 404
    :pswitch_7
    iget-object p0, p0, Lrsd;->a:Ljava/lang/Object;

    .line 405
    .line 406
    check-cast p0, Landroid/content/Context;

    .line 407
    .line 408
    const-string v0, "com.google.android.tts"

    .line 409
    .line 410
    invoke-static {p0, v0}, Lvon;->d(Landroid/content/Context;Ljava/lang/String;)J

    .line 411
    .line 412
    .line 413
    move-result-wide v0

    .line 414
    invoke-static {v0, v1}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 415
    .line 416
    .line 417
    move-result-object v6

    .line 418
    return-object v6

    .line 419
    :pswitch_8
    iget-object p0, p0, Lrsd;->a:Ljava/lang/Object;

    .line 420
    .line 421
    check-cast p0, Landroid/content/Context;

    .line 422
    .line 423
    const-string v0, "com.google.android.feature.PIXEL_2025_EXPERIENCE"

    .line 424
    .line 425
    invoke-static {p0, v0}, Lvki;->aU(Landroid/content/Context;Ljava/lang/String;)Z

    .line 426
    .line 427
    .line 428
    move-result p0

    .line 429
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 430
    .line 431
    .line 432
    move-result-object v6

    .line 433
    return-object v6

    .line 434
    :pswitch_9
    iget-object p0, p0, Lrsd;->a:Ljava/lang/Object;

    .line 435
    .line 436
    check-cast p0, Landroid/content/Context;

    .line 437
    .line 438
    const-string v0, "com.google.android.feature.PIXEL_2024_EXPERIENCE"

    .line 439
    .line 440
    invoke-static {p0, v0}, Lvki;->aU(Landroid/content/Context;Ljava/lang/String;)Z

    .line 441
    .line 442
    .line 443
    move-result p0

    .line 444
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 445
    .line 446
    .line 447
    move-result-object v6

    .line 448
    return-object v6

    .line 449
    :pswitch_a
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 450
    .line 451
    const/16 v1, 0x1c

    .line 452
    .line 453
    if-lt v0, v1, :cond_4

    .line 454
    .line 455
    invoke-static {}, Lfe$$ExternalSyntheticApiModelOutline0;->m()Ljava/lang/String;

    .line 456
    .line 457
    .line 458
    move-result-object v6

    .line 459
    return-object v6

    .line 460
    :cond_4
    sget-boolean v0, Lskm;->b:Z

    .line 461
    .line 462
    if-eqz v0, :cond_8

    .line 463
    .line 464
    :try_start_4
    const-string v0, "android.app.ActivityThread"

    .line 465
    .line 466
    const-class v1, Lslh;

    .line 467
    .line 468
    invoke-virtual {v1}, Ljava/lang/Class;->getClassLoader()Ljava/lang/ClassLoader;

    .line 469
    .line 470
    .line 471
    move-result-object v1

    .line 472
    invoke-static {v0, v5, v1}, Ljava/lang/Class;->forName(Ljava/lang/String;ZLjava/lang/ClassLoader;)Ljava/lang/Class;

    .line 473
    .line 474
    .line 475
    move-result-object v0

    .line 476
    const-string v1, "currentProcessName"

    .line 477
    .line 478
    invoke-virtual {v0, v1, v6}, Ljava/lang/Class;->getDeclaredMethod(Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;

    .line 479
    .line 480
    .line 481
    move-result-object v0

    .line 482
    invoke-virtual {v0, v4}, Ljava/lang/reflect/Method;->setAccessible(Z)V

    .line 483
    .line 484
    .line 485
    invoke-virtual {v0, v6, v6}, Ljava/lang/reflect/Method;->invoke(Ljava/lang/Object;[Ljava/lang/Object;)Ljava/lang/Object;

    .line 486
    .line 487
    .line 488
    move-result-object v0

    .line 489
    instance-of v1, v0, Ljava/lang/String;

    .line 490
    .line 491
    if-eqz v1, :cond_5

    .line 492
    .line 493
    check-cast v0, Ljava/lang/String;
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_2

    .line 494
    .line 495
    goto :goto_5

    .line 496
    :catchall_2
    :cond_5
    move-object v0, v6

    .line 497
    :goto_5
    if-nez v0, :cond_7

    .line 498
    .line 499
    invoke-static {}, Landroid/os/StrictMode;->allowThreadDiskReads()Landroid/os/StrictMode$ThreadPolicy;

    .line 500
    .line 501
    .line 502
    move-result-object v1

    .line 503
    const-string v2, "ProcessUtil.java"

    .line 504
    .line 505
    :try_start_5
    new-instance v3, Ljava/io/BufferedReader;

    .line 506
    .line 507
    new-instance v0, Ljava/io/FileReader;

    .line 508
    .line 509
    const-string v4, "/proc/self/cmdline"

    .line 510
    .line 511
    invoke-direct {v0, v4}, Ljava/io/FileReader;-><init>(Ljava/lang/String;)V

    .line 512
    .line 513
    .line 514
    const/16 v4, 0x32

    .line 515
    .line 516
    invoke-direct {v3, v0, v4}, Ljava/io/BufferedReader;-><init>(Ljava/io/Reader;I)V
    :try_end_5
    .catch Ljava/lang/Exception; {:try_start_5 .. :try_end_5} :catch_0
    .catchall {:try_start_5 .. :try_end_5} :catchall_5

    .line 517
    .line 518
    .line 519
    :try_start_6
    invoke-virtual {v3}, Ljava/io/BufferedReader;->readLine()Ljava/lang/String;

    .line 520
    .line 521
    .line 522
    move-result-object v0

    .line 523
    if-eqz v0, :cond_6

    .line 524
    .line 525
    invoke-virtual {v0}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 526
    .line 527
    .line 528
    move-result-object v0
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_3

    .line 529
    goto :goto_6

    .line 530
    :cond_6
    move-object v0, v6

    .line 531
    :goto_6
    :try_start_7
    invoke-virtual {v3}, Ljava/io/BufferedReader;->close()V
    :try_end_7
    .catch Ljava/lang/Exception; {:try_start_7 .. :try_end_7} :catch_0
    .catchall {:try_start_7 .. :try_end_7} :catchall_5

    .line 532
    .line 533
    .line 534
    invoke-static {v1}, Landroid/os/StrictMode;->setThreadPolicy(Landroid/os/StrictMode$ThreadPolicy;)V

    .line 535
    .line 536
    .line 537
    goto :goto_8

    .line 538
    :catchall_3
    move-exception v0

    .line 539
    move-object v4, v0

    .line 540
    :try_start_8
    invoke-virtual {v3}, Ljava/io/BufferedReader;->close()V
    :try_end_8
    .catchall {:try_start_8 .. :try_end_8} :catchall_4

    .line 541
    .line 542
    .line 543
    goto :goto_7

    .line 544
    :catchall_4
    move-exception v0

    .line 545
    :try_start_9
    invoke-virtual {v4, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 546
    .line 547
    .line 548
    :goto_7
    throw v4
    :try_end_9
    .catch Ljava/lang/Exception; {:try_start_9 .. :try_end_9} :catch_0
    .catchall {:try_start_9 .. :try_end_9} :catchall_5

    .line 549
    :catch_0
    move-exception v0

    .line 550
    :try_start_a
    sget-object v3, Lslh;->a:Lxhg;

    .line 551
    .line 552
    invoke-virtual {v3}, Lxgw;->c()Lxhu;

    .line 553
    .line 554
    .line 555
    move-result-object v3

    .line 556
    check-cast v3, Lxhd;

    .line 557
    .line 558
    invoke-interface {v3, v0}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 559
    .line 560
    .line 561
    move-result-object v0

    .line 562
    check-cast v0, Lxhd;

    .line 563
    .line 564
    const-string v3, "com/google/android/libraries/inputmethod/utils/ProcessUtil"

    .line 565
    .line 566
    const-string v4, "processNameFromProc"

    .line 567
    .line 568
    const/16 v5, 0xb0

    .line 569
    .line 570
    invoke-interface {v0, v3, v4, v5, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 571
    .line 572
    .line 573
    move-result-object v0

    .line 574
    check-cast v0, Lxhd;

    .line 575
    .line 576
    const-string v2, "Unable to read /proc/self/cmdline"

    .line 577
    .line 578
    invoke-interface {v0, v2}, Lxhd;->t(Ljava/lang/String;)V
    :try_end_a
    .catchall {:try_start_a .. :try_end_a} :catchall_5

    .line 579
    .line 580
    .line 581
    invoke-static {v1}, Landroid/os/StrictMode;->setThreadPolicy(Landroid/os/StrictMode$ThreadPolicy;)V

    .line 582
    .line 583
    .line 584
    move-object v0, v6

    .line 585
    :goto_8
    if-eqz v0, :cond_8

    .line 586
    .line 587
    :cond_7
    move-object v6, v0

    .line 588
    return-object v6

    .line 589
    :catchall_5
    move-exception v0

    .line 590
    move-object p0, v0

    .line 591
    invoke-static {v1}, Landroid/os/StrictMode;->setThreadPolicy(Landroid/os/StrictMode$ThreadPolicy;)V

    .line 592
    .line 593
    .line 594
    throw p0

    .line 595
    :cond_8
    iget-object p0, p0, Lrsd;->a:Ljava/lang/Object;

    .line 596
    .line 597
    check-cast p0, Landroid/content/Context;

    .line 598
    .line 599
    const-string v0, "activity"

    .line 600
    .line 601
    invoke-virtual {p0, v0}, Landroid/content/Context;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    .line 602
    .line 603
    .line 604
    move-result-object p0

    .line 605
    check-cast p0, Landroid/app/ActivityManager;

    .line 606
    .line 607
    if-eqz p0, :cond_10

    .line 608
    .line 609
    invoke-virtual {p0}, Landroid/app/ActivityManager;->getRunningAppProcesses()Ljava/util/List;

    .line 610
    .line 611
    .line 612
    move-result-object p0

    .line 613
    if-eqz p0, :cond_10

    .line 614
    .line 615
    invoke-static {}, Landroid/os/Process;->myPid()I

    .line 616
    .line 617
    .line 618
    move-result v0

    .line 619
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 620
    .line 621
    .line 622
    move-result-object p0

    .line 623
    :goto_9
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 624
    .line 625
    .line 626
    move-result v1

    .line 627
    if-eqz v1, :cond_10

    .line 628
    .line 629
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 630
    .line 631
    .line 632
    move-result-object v1

    .line 633
    check-cast v1, Landroid/app/ActivityManager$RunningAppProcessInfo;

    .line 634
    .line 635
    iget v2, v1, Landroid/app/ActivityManager$RunningAppProcessInfo;->pid:I

    .line 636
    .line 637
    if-ne v2, v0, :cond_9

    .line 638
    .line 639
    iget-object v6, v1, Landroid/app/ActivityManager$RunningAppProcessInfo;->processName:Ljava/lang/String;

    .line 640
    .line 641
    return-object v6

    .line 642
    :cond_9
    goto :goto_9

    .line 643
    :pswitch_b
    sget-object v0, Lslh;->b:Lnik;

    .line 644
    .line 645
    new-instance v1, Lrsd;

    .line 646
    .line 647
    iget-object p0, p0, Lrsd;->a:Ljava/lang/Object;

    .line 648
    .line 649
    const/16 v2, 0x9

    .line 650
    .line 651
    invoke-direct {v1, p0, v2}, Lrsd;-><init>(Ljava/lang/Object;I)V

    .line 652
    .line 653
    .line 654
    invoke-virtual {v0, v1}, Lnik;->a(Lwsj;)Ljava/lang/Object;

    .line 655
    .line 656
    .line 657
    move-result-object p0

    .line 658
    check-cast p0, Ljava/lang/String;

    .line 659
    .line 660
    if-eqz p0, :cond_10

    .line 661
    .line 662
    const/16 v0, 0x3a

    .line 663
    .line 664
    invoke-virtual {p0, v0}, Ljava/lang/String;->indexOf(I)I

    .line 665
    .line 666
    .line 667
    move-result v0

    .line 668
    const/4 v1, -0x1

    .line 669
    if-ne v0, v1, :cond_a

    .line 670
    .line 671
    const-string v0, ""

    .line 672
    .line 673
    goto :goto_a

    .line 674
    :cond_a
    add-int/2addr v0, v4

    .line 675
    invoke-virtual {p0, v0}, Ljava/lang/String;->substring(I)Ljava/lang/String;

    .line 676
    .line 677
    .line 678
    move-result-object v0

    .line 679
    :goto_a
    move-object v6, v0

    .line 680
    sget-object v0, Lslh;->a:Lxhg;

    .line 681
    .line 682
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 683
    .line 684
    .line 685
    move-result-object v0

    .line 686
    check-cast v0, Lxhd;

    .line 687
    .line 688
    const-string v1, "com/google/android/libraries/inputmethod/utils/ProcessUtil"

    .line 689
    .line 690
    const-string v2, "getSimpleProcessNameInternal"

    .line 691
    .line 692
    const/16 v3, 0xf3

    .line 693
    .line 694
    const-string v4, "ProcessUtil.java"

    .line 695
    .line 696
    invoke-interface {v0, v1, v2, v3, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 697
    .line 698
    .line 699
    move-result-object v0

    .line 700
    check-cast v0, Lxhd;

    .line 701
    .line 702
    const-string v1, "getSimpleProcessNameInternal: processName=%s, simpleProcessName=%s"

    .line 703
    .line 704
    invoke-interface {v0, v1, p0, v6}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 705
    .line 706
    .line 707
    return-object v6

    .line 708
    :pswitch_c
    iget-object p0, p0, Lrsd;->a:Ljava/lang/Object;

    .line 709
    .line 710
    check-cast p0, Lskr;

    .line 711
    .line 712
    iget-object v0, p0, Lskr;->b:Landroid/content/Context;

    .line 713
    .line 714
    invoke-virtual {v0}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 715
    .line 716
    .line 717
    move-result-object v0

    .line 718
    invoke-virtual {v0}, Landroid/content/Context;->getPackageName()Ljava/lang/String;

    .line 719
    .line 720
    .line 721
    move-result-object v0

    .line 722
    invoke-virtual {p0, v0}, Lskr;->c(Ljava/lang/String;)Landroid/view/inputmethod/InputMethodInfo;

    .line 723
    .line 724
    .line 725
    move-result-object v6

    .line 726
    return-object v6

    .line 727
    :pswitch_d
    iget-object p0, p0, Lrsd;->a:Ljava/lang/Object;

    .line 728
    .line 729
    check-cast p0, Lskr;

    .line 730
    .line 731
    iget-object p0, p0, Lskr;->b:Landroid/content/Context;

    .line 732
    .line 733
    const-string v0, "input_method"

    .line 734
    .line 735
    invoke-virtual {p0, v0}, Landroid/content/Context;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    .line 736
    .line 737
    .line 738
    move-result-object p0

    .line 739
    move-object v6, p0

    .line 740
    check-cast v6, Landroid/view/inputmethod/InputMethodManager;

    .line 741
    .line 742
    return-object v6

    .line 743
    :pswitch_e
    sget-object v0, Lskm;->a:Lxhg;

    .line 744
    .line 745
    iget-object p0, p0, Lrsd;->a:Ljava/lang/Object;

    .line 746
    .line 747
    :try_start_b
    move-object v0, p0

    .line 748
    check-cast v0, Landroid/content/Context;

    .line 749
    .line 750
    invoke-virtual {v0}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 751
    .line 752
    .line 753
    move-result-object v0

    .line 754
    invoke-virtual {v0}, Landroid/content/Context;->getPackageManager()Landroid/content/pm/PackageManager;

    .line 755
    .line 756
    .line 757
    move-result-object v0

    .line 758
    move-object v1, p0

    .line 759
    check-cast v1, Landroid/content/Context;

    .line 760
    .line 761
    invoke-virtual {v1}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 762
    .line 763
    .line 764
    move-result-object v1

    .line 765
    invoke-virtual {v1}, Landroid/content/Context;->getPackageName()Ljava/lang/String;

    .line 766
    .line 767
    .line 768
    move-result-object v1

    .line 769
    const/16 v2, 0x80

    .line 770
    .line 771
    invoke-virtual {v0, v1, v2}, Landroid/content/pm/PackageManager;->getPackageInfo(Ljava/lang/String;I)Landroid/content/pm/PackageInfo;

    .line 772
    .line 773
    .line 774
    move-result-object v6
    :try_end_b
    .catch Landroid/content/pm/PackageManager$NameNotFoundException; {:try_start_b .. :try_end_b} :catch_1

    .line 775
    return-object v6

    .line 776
    :catch_1
    move-exception v0

    .line 777
    move-object v14, v0

    .line 778
    sget-object v0, Lskm;->a:Lxhg;

    .line 779
    .line 780
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 781
    .line 782
    .line 783
    move-result-object v7

    .line 784
    check-cast p0, Landroid/content/Context;

    .line 785
    .line 786
    invoke-virtual {p0}, Landroid/content/Context;->getPackageName()Ljava/lang/String;

    .line 787
    .line 788
    .line 789
    move-result-object v9

    .line 790
    const-string v10, "com/google/android/libraries/inputmethod/utils/Environment"

    .line 791
    .line 792
    const-string v11, "getPackageInfo"

    .line 793
    .line 794
    const-string v8, "Could not get package info for %s"

    .line 795
    .line 796
    const/16 v12, 0xfb

    .line 797
    .line 798
    const-string v13, "Environment.java"

    .line 799
    .line 800
    invoke-static/range {v7 .. v14}, La;->cl(Lxhu;Ljava/lang/String;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 801
    .line 802
    .line 803
    return-object v6

    .line 804
    :pswitch_f
    sget-object v0, Lskm;->a:Lxhg;

    .line 805
    .line 806
    iget-object p0, p0, Lrsd;->a:Ljava/lang/Object;

    .line 807
    .line 808
    check-cast p0, Landroid/content/Context;

    .line 809
    .line 810
    invoke-virtual {p0}, Landroid/content/Context;->getPackageManager()Landroid/content/pm/PackageManager;

    .line 811
    .line 812
    .line 813
    move-result-object p0

    .line 814
    const-string v0, "android.software.xr.api.spatial"

    .line 815
    .line 816
    invoke-virtual {p0, v0}, Landroid/content/pm/PackageManager;->hasSystemFeature(Ljava/lang/String;)Z

    .line 817
    .line 818
    .line 819
    move-result p0

    .line 820
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 821
    .line 822
    .line 823
    move-result-object v6

    .line 824
    return-object v6

    .line 825
    :pswitch_10
    sget-object v0, Lskm;->a:Lxhg;

    .line 826
    .line 827
    iget-object p0, p0, Lrsd;->a:Ljava/lang/Object;

    .line 828
    .line 829
    check-cast p0, Landroid/content/Context;

    .line 830
    .line 831
    invoke-virtual {p0}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 832
    .line 833
    .line 834
    move-result-object p0

    .line 835
    const-string v0, "activity"

    .line 836
    .line 837
    invoke-virtual {p0, v0}, Landroid/content/Context;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    .line 838
    .line 839
    .line 840
    move-result-object p0

    .line 841
    check-cast p0, Landroid/app/ActivityManager;

    .line 842
    .line 843
    const-string v9, "Environment.java"

    .line 844
    .line 845
    const-wide v11, 0x7fffffffffffffffL

    .line 846
    .line 847
    .line 848
    .line 849
    .line 850
    if-nez p0, :cond_b

    .line 851
    .line 852
    sget-object p0, Lskm;->a:Lxhg;

    .line 853
    .line 854
    sget-object v0, Lood;->a:Lood;

    .line 855
    .line 856
    invoke-virtual {p0, v0}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 857
    .line 858
    .line 859
    move-result-object p0

    .line 860
    const-string v0, "com/google/android/libraries/inputmethod/utils/Environment"

    .line 861
    .line 862
    const-string v1, "calculateDeviceRamSizeMb"

    .line 863
    .line 864
    const/16 v2, 0x1c7

    .line 865
    .line 866
    invoke-interface {p0, v0, v1, v2, v9}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 867
    .line 868
    .line 869
    move-result-object p0

    .line 870
    check-cast p0, Lxhd;

    .line 871
    .line 872
    const-string v0, "ActivityManager is not found"

    .line 873
    .line 874
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 875
    .line 876
    .line 877
    goto :goto_b

    .line 878
    :cond_b
    new-instance v0, Landroid/app/ActivityManager$MemoryInfo;

    .line 879
    .line 880
    invoke-direct {v0}, Landroid/app/ActivityManager$MemoryInfo;-><init>()V

    .line 881
    .line 882
    .line 883
    :try_start_c
    invoke-virtual {p0, v0}, Landroid/app/ActivityManager;->getMemoryInfo(Landroid/app/ActivityManager$MemoryInfo;)V
    :try_end_c
    .catch Ljava/lang/RuntimeException; {:try_start_c .. :try_end_c} :catch_2

    .line 884
    .line 885
    .line 886
    iget-wide v0, v0, Landroid/app/ActivityManager$MemoryInfo;->totalMem:J

    .line 887
    .line 888
    const/16 p0, 0x14

    .line 889
    .line 890
    shr-long/2addr v0, p0

    .line 891
    cmp-long p0, v0, v2

    .line 892
    .line 893
    if-lez p0, :cond_c

    .line 894
    .line 895
    move-wide v11, v0

    .line 896
    goto :goto_b

    .line 897
    :catch_2
    move-exception v0

    .line 898
    move-object v10, v0

    .line 899
    sget-object p0, Lskm;->a:Lxhg;

    .line 900
    .line 901
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 902
    .line 903
    .line 904
    move-result-object v4

    .line 905
    const-string v5, "fail to get memory info"

    .line 906
    .line 907
    const-string v6, "com/google/android/libraries/inputmethod/utils/Environment"

    .line 908
    .line 909
    const-string v7, "calculateDeviceRamSizeMb"

    .line 910
    .line 911
    const/16 v8, 0x1ce

    .line 912
    .line 913
    invoke-static/range {v4 .. v10}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 914
    .line 915
    .line 916
    :cond_c
    :goto_b
    invoke-static {v11, v12}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 917
    .line 918
    .line 919
    move-result-object v6

    .line 920
    return-object v6

    .line 921
    :pswitch_11
    sget-object v0, Lskm;->a:Lxhg;

    .line 922
    .line 923
    iget-object p0, p0, Lrsd;->a:Ljava/lang/Object;

    .line 924
    .line 925
    check-cast p0, Landroid/content/Context;

    .line 926
    .line 927
    invoke-virtual {p0}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 928
    .line 929
    .line 930
    move-result-object p0

    .line 931
    const-string v0, "activity"

    .line 932
    .line 933
    invoke-virtual {p0, v0}, Landroid/content/Context;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    .line 934
    .line 935
    .line 936
    move-result-object p0

    .line 937
    check-cast p0, Landroid/app/ActivityManager;

    .line 938
    .line 939
    if-nez p0, :cond_d

    .line 940
    .line 941
    sget-object p0, Lskm;->a:Lxhg;

    .line 942
    .line 943
    sget-object v0, Lood;->a:Lood;

    .line 944
    .line 945
    invoke-virtual {p0, v0}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 946
    .line 947
    .line 948
    move-result-object p0

    .line 949
    const-string v0, "com/google/android/libraries/inputmethod/utils/Environment"

    .line 950
    .line 951
    const-string v1, "isLowRamDevice"

    .line 952
    .line 953
    const/16 v2, 0x1a8

    .line 954
    .line 955
    const-string v3, "Environment.java"

    .line 956
    .line 957
    invoke-interface {p0, v0, v1, v2, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 958
    .line 959
    .line 960
    move-result-object p0

    .line 961
    check-cast p0, Lxhd;

    .line 962
    .line 963
    const-string v0, "ActivityManager is not found"

    .line 964
    .line 965
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 966
    .line 967
    .line 968
    sget-object v6, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 969
    .line 970
    goto :goto_d

    .line 971
    :cond_d
    invoke-virtual {p0}, Landroid/app/ActivityManager;->isLowRamDevice()Z

    .line 972
    .line 973
    .line 974
    move-result p0

    .line 975
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 976
    .line 977
    .line 978
    move-result-object v6

    .line 979
    goto :goto_d

    .line 980
    :pswitch_12
    sget-object v0, Lrjd;->a:Lxhg;

    .line 981
    .line 982
    iget-object p0, p0, Lrsd;->a:Ljava/lang/Object;

    .line 983
    .line 984
    check-cast p0, Landroid/content/Context;

    .line 985
    .line 986
    const-string v0, "display"

    .line 987
    .line 988
    invoke-virtual {p0, v0}, Landroid/content/Context;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    .line 989
    .line 990
    .line 991
    move-result-object p0

    .line 992
    move-object v6, p0

    .line 993
    check-cast v6, Landroid/hardware/display/DisplayManager;

    .line 994
    .line 995
    goto :goto_d

    .line 996
    :pswitch_13
    sget-object v0, Lrsf;->a:Lnik;

    .line 997
    .line 998
    iget-object p0, p0, Lrsd;->a:Ljava/lang/Object;

    .line 999
    .line 1000
    new-instance v6, Lnja;

    .line 1001
    .line 1002
    move-object v0, p0

    .line 1003
    check-cast v0, Landroid/content/Context;

    .line 1004
    .line 1005
    invoke-static {v0}, Lniy;->g(Landroid/content/Context;)V

    .line 1006
    .line 1007
    .line 1008
    sget v2, Lslw;->a:I

    .line 1009
    .line 1010
    invoke-static {v0}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/content/Context;)Z

    .line 1011
    .line 1012
    .line 1013
    move-result v2

    .line 1014
    if-eqz v2, :cond_e

    .line 1015
    .line 1016
    move-object v0, p0

    .line 1017
    goto :goto_c

    .line 1018
    :cond_e
    invoke-static {v0}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/content/Context;)Landroid/content/Context;

    .line 1019
    .line 1020
    .line 1021
    move-result-object v0

    .line 1022
    :goto_c
    if-nez v0, :cond_f

    .line 1023
    .line 1024
    move-object v0, p0

    .line 1025
    :cond_f
    sget-object v2, Lniy;->a:Lnik;

    .line 1026
    .line 1027
    new-instance v3, Lkrq;

    .line 1028
    .line 1029
    invoke-direct {v3, p0, v1}, Lkrq;-><init>(Ljava/lang/Object;I)V

    .line 1030
    .line 1031
    .line 1032
    invoke-virtual {v2, v3}, Lnik;->a(Lwsj;)Ljava/lang/Object;

    .line 1033
    .line 1034
    .line 1035
    move-result-object p0

    .line 1036
    check-cast p0, Lniw;

    .line 1037
    .line 1038
    new-instance v1, Lniv;

    .line 1039
    .line 1040
    check-cast v0, Landroid/content/Context;

    .line 1041
    .line 1042
    const-string v2, "stylesheet"

    .line 1043
    .line 1044
    invoke-direct {v1, v0, v2, p0}, Lniv;-><init>(Landroid/content/Context;Ljava/lang/String;Lniw;)V

    .line 1045
    .line 1046
    .line 1047
    invoke-virtual {v1}, Lniv;->c()V

    .line 1048
    .line 1049
    .line 1050
    invoke-virtual {v1}, Lniv;->b()V

    .line 1051
    .line 1052
    .line 1053
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1054
    .line 1055
    .line 1056
    new-instance p0, Lipx;

    .line 1057
    .line 1058
    const/16 v0, 0xf

    .line 1059
    .line 1060
    invoke-direct {p0, v1, v0}, Lipx;-><init>(Ljava/lang/Object;I)V

    .line 1061
    .line 1062
    .line 1063
    new-instance v0, Lnjl;

    .line 1064
    .line 1065
    sget-object v1, Lrwu;->a:Lrwu;

    .line 1066
    .line 1067
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 1068
    .line 1069
    .line 1070
    move-result-object v1

    .line 1071
    invoke-direct {v0, v1}, Lnjl;-><init>(Laawz;)V

    .line 1072
    .line 1073
    .line 1074
    invoke-direct {v6, p0, v0}, Lnja;-><init>(Ljava/util/function/Supplier;Lnjb;)V

    .line 1075
    .line 1076
    .line 1077
    :cond_10
    :goto_d
    return-object v6

    .line 1078
    nop

    .line 1079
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
