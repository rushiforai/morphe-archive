.class public final synthetic Lfdi;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lwqz;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Lfdi;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lfdi;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final apply(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 12

    .line 1
    iget v0, p0, Lfdi;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x3

    .line 4
    const/4 v2, 0x1

    .line 5
    const/4 v3, 0x0

    .line 6
    const/4 v4, 0x0

    .line 7
    packed-switch v0, :pswitch_data_0

    .line 8
    .line 9
    .line 10
    check-cast p1, Ljava/lang/Integer;

    .line 11
    .line 12
    invoke-virtual {p1}, Ljava/lang/Integer;->intValue()I

    .line 13
    .line 14
    .line 15
    move-result p1

    .line 16
    iget-object p0, p0, Lfdi;->a:Ljava/lang/Object;

    .line 17
    .line 18
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/expression/header/ConstraintHeaderViewImpl;

    .line 19
    .line 20
    iget v0, p0, Lcom/google/android/apps/inputmethod/libs/expression/header/ConstraintHeaderViewImpl;->i:I

    .line 21
    .line 22
    sub-int/2addr p1, v0

    .line 23
    const v0, 0x7f0b05d6

    .line 24
    .line 25
    .line 26
    invoke-virtual {p0, v0}, Lcom/google/android/apps/inputmethod/libs/expression/header/ConstraintHeaderViewImpl;->findViewById(I)Landroid/view/View;

    .line 27
    .line 28
    .line 29
    move-result-object v0

    .line 30
    if-eqz v0, :cond_17

    .line 31
    .line 32
    invoke-virtual {v0}, Landroid/view/View;->getWidth()I

    .line 33
    .line 34
    .line 35
    move-result v0

    .line 36
    goto/16 :goto_f

    .line 37
    .line 38
    :pswitch_0
    check-cast p1, Ljava/lang/Integer;

    .line 39
    .line 40
    iget-object p0, p0, Lfdi;->a:Ljava/lang/Object;

    .line 41
    .line 42
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/expression/header/ConstraintHeaderViewImpl;

    .line 43
    .line 44
    invoke-virtual {p0}, Lcom/google/android/apps/inputmethod/libs/expression/header/ConstraintHeaderViewImpl;->a()I

    .line 45
    .line 46
    .line 47
    move-result p0

    .line 48
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 49
    .line 50
    .line 51
    move-result-object v3

    .line 52
    return-object v3

    .line 53
    :pswitch_1
    check-cast p1, Ljava/lang/Integer;

    .line 54
    .line 55
    invoke-virtual {p1}, Ljava/lang/Integer;->intValue()I

    .line 56
    .line 57
    .line 58
    move-result p1

    .line 59
    iget-object p0, p0, Lfdi;->a:Ljava/lang/Object;

    .line 60
    .line 61
    check-cast p0, Landroid/support/v7/widget/RecyclerView;

    .line 62
    .line 63
    invoke-virtual {p0, p1}, Landroid/support/v7/widget/RecyclerView;->im(I)Lku;

    .line 64
    .line 65
    .line 66
    move-result-object v3

    .line 67
    return-object v3

    .line 68
    :pswitch_2
    check-cast p1, Landroid/view/View;

    .line 69
    .line 70
    iget-object p0, p0, Lfdi;->a:Ljava/lang/Object;

    .line 71
    .line 72
    new-instance v3, Lrfb;

    .line 73
    .line 74
    check-cast p0, Lgqk;

    .line 75
    .line 76
    iget-object p0, p0, Lgqk;->j:Landroid/widget/FrameLayout;

    .line 77
    .line 78
    invoke-direct {v3, p1, p0}, Lrfb;-><init>(Landroid/view/View;Landroid/view/View;)V

    .line 79
    .line 80
    .line 81
    return-object v3

    .line 82
    :pswitch_3
    check-cast p1, Lfyv;

    .line 83
    .line 84
    iget-object p0, p0, Lfdi;->a:Ljava/lang/Object;

    .line 85
    .line 86
    check-cast p0, Lgep;

    .line 87
    .line 88
    iput-object p1, p0, Lgep;->f:Lfyv;

    .line 89
    .line 90
    return-object v3

    .line 91
    :pswitch_4
    check-cast p1, Ljava/lang/Boolean;

    .line 92
    .line 93
    iget-object v1, p0, Lfdi;->a:Ljava/lang/Object;

    .line 94
    .line 95
    monitor-enter v1

    .line 96
    :try_start_0
    move-object p0, v1

    .line 97
    check-cast p0, Lgaf;

    .line 98
    .line 99
    iget-object p0, p0, Lgaf;->k:Ljava/util/Set;

    .line 100
    .line 101
    invoke-interface {p0}, Ljava/util/Set;->clear()V

    .line 102
    .line 103
    .line 104
    monitor-exit v1

    .line 105
    return-object v3

    .line 106
    :goto_0
    monitor-exit v1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 107
    throw p0

    .line 108
    :catchall_0
    move-exception v0

    .line 109
    move-object p0, v0

    .line 110
    goto :goto_0

    .line 111
    :pswitch_5
    check-cast p1, Ltwi;

    .line 112
    .line 113
    iget-object p0, p0, Lfdi;->a:Ljava/lang/Object;

    .line 114
    .line 115
    const-string v10, "MddSuperpacks.java"

    .line 116
    .line 117
    if-eqz p1, :cond_5

    .line 118
    .line 119
    iget-object v0, p1, Ltwi;->h:Laaxu;

    .line 120
    .line 121
    invoke-interface {v0}, Laaxu;->size()I

    .line 122
    .line 123
    .line 124
    move-result v0

    .line 125
    if-eqz v0, :cond_5

    .line 126
    .line 127
    move v0, v4

    .line 128
    :goto_1
    iget-object v1, p1, Ltwi;->h:Laaxu;

    .line 129
    .line 130
    invoke-interface {v1}, Laaxu;->size()I

    .line 131
    .line 132
    .line 133
    move-result v1

    .line 134
    if-ge v0, v1, :cond_1

    .line 135
    .line 136
    move-object v1, p0

    .line 137
    check-cast v1, Lgaf;

    .line 138
    .line 139
    iget-object v1, v1, Lgaf;->d:Lqbo;

    .line 140
    .line 141
    iget-object v2, p1, Ltwi;->h:Laaxu;

    .line 142
    .line 143
    invoke-interface {v2, v0}, Laaxu;->get(I)Ljava/lang/Object;

    .line 144
    .line 145
    .line 146
    move-result-object v2

    .line 147
    check-cast v2, Ltwh;

    .line 148
    .line 149
    invoke-virtual {v1, v2}, Lqbo;->k(Ltwh;)Ljava/io/File;

    .line 150
    .line 151
    .line 152
    move-result-object v1

    .line 153
    if-eqz v1, :cond_0

    .line 154
    .line 155
    invoke-virtual {v1}, Ljava/io/File;->exists()Z

    .line 156
    .line 157
    .line 158
    move-result v2

    .line 159
    if-eqz v2, :cond_0

    .line 160
    .line 161
    add-int/lit8 v0, v0, 0x1

    .line 162
    .line 163
    goto :goto_1

    .line 164
    :cond_0
    sget-object p0, Lgaf;->a:Lxhg;

    .line 165
    .line 166
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 167
    .line 168
    .line 169
    move-result-object p0

    .line 170
    check-cast p0, Lxhd;

    .line 171
    .line 172
    const-string p1, "com/google/android/apps/inputmethod/libs/dataservice/superpacks/mdd/MddSuperpacks"

    .line 173
    .line 174
    const-string v0, "constructPackSet"

    .line 175
    .line 176
    const/16 v2, 0x2f7

    .line 177
    .line 178
    invoke-interface {p0, p1, v0, v2, v10}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 179
    .line 180
    .line 181
    move-result-object p0

    .line 182
    check-cast p0, Lxhd;

    .line 183
    .line 184
    const-string p1, "file %s not found, redownload!"

    .line 185
    .line 186
    invoke-interface {p0, p1, v1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 187
    .line 188
    .line 189
    sget-object v3, Lfyv;->a:Lfyv;

    .line 190
    .line 191
    return-object v3

    .line 192
    :cond_1
    check-cast p0, Lgaf;

    .line 193
    .line 194
    iget-object v0, p0, Lgaf;->d:Lqbo;

    .line 195
    .line 196
    iget-object v1, p1, Ltwi;->h:Laaxu;

    .line 197
    .line 198
    invoke-interface {v1, v4}, Laaxu;->get(I)Ljava/lang/Object;

    .line 199
    .line 200
    .line 201
    move-result-object v1

    .line 202
    check-cast v1, Ltwh;

    .line 203
    .line 204
    invoke-virtual {v0, v1}, Lqbo;->k(Ltwh;)Ljava/io/File;

    .line 205
    .line 206
    .line 207
    move-result-object v0

    .line 208
    invoke-virtual {p0, v0}, Lgaf;->n(Ljava/io/File;)Ljava/lang/String;

    .line 209
    .line 210
    .line 211
    move-result-object p0

    .line 212
    iget-object v0, p1, Ltwi;->m:Laavs;

    .line 213
    .line 214
    if-nez v0, :cond_2

    .line 215
    .line 216
    sget-object v0, Laavs;->a:Laavs;

    .line 217
    .line 218
    :cond_2
    const-class v1, Lfzy;

    .line 219
    .line 220
    iget-object v2, v0, Laavs;->b:Ljava/lang/String;

    .line 221
    .line 222
    invoke-virtual {v1}, Ljava/lang/Class;->getCanonicalName()Ljava/lang/String;

    .line 223
    .line 224
    .line 225
    move-result-object v1

    .line 226
    invoke-virtual {v2, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 227
    .line 228
    .line 229
    move-result v1

    .line 230
    if-eqz v1, :cond_4

    .line 231
    .line 232
    sget-object p1, Lfyv;->a:Lfyv;

    .line 233
    .line 234
    new-instance p1, Lfyu;

    .line 235
    .line 236
    invoke-direct {p1}, Lfyu;-><init>()V

    .line 237
    .line 238
    .line 239
    :try_start_1
    iget-object v0, v0, Laavs;->c:Laawg;

    .line 240
    .line 241
    invoke-static {}, Laawt;->a()Laawt;

    .line 242
    .line 243
    .line 244
    move-result-object v1

    .line 245
    sget-object v2, Lfzy;->a:Lfzy;

    .line 246
    .line 247
    invoke-static {v2, v0, v1}, Laaxe;->v(Laaxe;Laawg;Laawt;)Laaxe;

    .line 248
    .line 249
    .line 250
    move-result-object v0

    .line 251
    check-cast v0, Lfzy;

    .line 252
    .line 253
    iget-object v0, v0, Lfzy;->b:Laaxu;

    .line 254
    .line 255
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 256
    .line 257
    .line 258
    move-result-object v1

    .line 259
    :goto_2
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 260
    .line 261
    .line 262
    move-result v0

    .line 263
    if-eqz v0, :cond_3

    .line 264
    .line 265
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 266
    .line 267
    .line 268
    move-result-object v0

    .line 269
    check-cast v0, Lfzx;

    .line 270
    .line 271
    invoke-static {v0}, Lgqi;->ad(Lfzx;)Lulo;

    .line 272
    .line 273
    .line 274
    move-result-object v0

    .line 275
    new-instance v2, Ljava/io/File;

    .line 276
    .line 277
    move-object v3, v0

    .line 278
    check-cast v3, Lulf;

    .line 279
    .line 280
    iget-object v3, v3, Lulf;->c:Ljava/lang/String;

    .line 281
    .line 282
    new-instance v4, Ljava/lang/StringBuilder;

    .line 283
    .line 284
    invoke-direct {v4}, Ljava/lang/StringBuilder;-><init>()V

    .line 285
    .line 286
    .line 287
    invoke-virtual {v4, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 288
    .line 289
    .line 290
    invoke-virtual {v4, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 291
    .line 292
    .line 293
    invoke-virtual {v4}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 294
    .line 295
    .line 296
    move-result-object v3

    .line 297
    invoke-direct {v2, v3}, Ljava/io/File;-><init>(Ljava/lang/String;)V
    :try_end_1
    .catch Laaya; {:try_start_1 .. :try_end_1} :catch_1

    .line 298
    .line 299
    .line 300
    :try_start_2
    new-instance v3, Lfzv;

    .line 301
    .line 302
    invoke-virtual {v2}, Ljava/io/File;->getCanonicalFile()Ljava/io/File;

    .line 303
    .line 304
    .line 305
    move-result-object v4

    .line 306
    invoke-direct {v3, v2, v4, v0}, Lfzv;-><init>(Ljava/io/File;Ljava/io/File;Lulo;)V

    .line 307
    .line 308
    .line 309
    new-instance v0, Lfyw;

    .line 310
    .line 311
    invoke-direct {v0, v3}, Lfyw;-><init>(Lfzv;)V

    .line 312
    .line 313
    .line 314
    invoke-virtual {p1, v0}, Lfyu;->b(Lfyw;)V
    :try_end_2
    .catch Ljava/lang/Exception; {:try_start_2 .. :try_end_2} :catch_0
    .catch Laaya; {:try_start_2 .. :try_end_2} :catch_1

    .line 315
    .line 316
    .line 317
    goto :goto_3

    .line 318
    :catch_0
    move-exception v0

    .line 319
    :try_start_3
    sget-object v3, Lgaf;->a:Lxhg;

    .line 320
    .line 321
    invoke-virtual {v3}, Lxgw;->c()Lxhu;

    .line 322
    .line 323
    .line 324
    move-result-object v3

    .line 325
    check-cast v3, Lxhd;

    .line 326
    .line 327
    invoke-interface {v3, v0}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 328
    .line 329
    .line 330
    move-result-object v0

    .line 331
    check-cast v0, Lxhd;

    .line 332
    .line 333
    const-string v3, "com/google/android/apps/inputmethod/libs/dataservice/superpacks/mdd/MddSuperpacks"

    .line 334
    .line 335
    const-string v4, "constructPackSet"

    .line 336
    .line 337
    const/16 v5, 0x30a

    .line 338
    .line 339
    invoke-interface {v0, v3, v4, v5, v10}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 340
    .line 341
    .line 342
    move-result-object v0

    .line 343
    check-cast v0, Lxhd;

    .line 344
    .line 345
    const-string v3, "error finding file %s"

    .line 346
    .line 347
    invoke-interface {v0, v3, v2}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 348
    .line 349
    .line 350
    :goto_3
    goto :goto_2

    .line 351
    :cond_3
    invoke-virtual {p1}, Lfyu;->a()Lfyv;

    .line 352
    .line 353
    .line 354
    move-result-object p0
    :try_end_3
    .catch Laaya; {:try_start_3 .. :try_end_3} :catch_1

    .line 355
    goto :goto_5

    .line 356
    :catch_1
    move-exception v0

    .line 357
    move-object p0, v0

    .line 358
    move-object v11, p0

    .line 359
    sget-object p0, Lgaf;->a:Lxhg;

    .line 360
    .line 361
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 362
    .line 363
    .line 364
    move-result-object v5

    .line 365
    const-string v6, "Error parsing metadata"

    .line 366
    .line 367
    const-string v7, "com/google/android/apps/inputmethod/libs/dataservice/superpacks/mdd/MddSuperpacks"

    .line 368
    .line 369
    const-string v8, "constructPackSet"

    .line 370
    .line 371
    const/16 v9, 0x30f

    .line 372
    .line 373
    invoke-static/range {v5 .. v11}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 374
    .line 375
    .line 376
    goto :goto_4

    .line 377
    :cond_4
    sget-object p0, Lgaf;->a:Lxhg;

    .line 378
    .line 379
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 380
    .line 381
    .line 382
    move-result-object p0

    .line 383
    check-cast p0, Lxhd;

    .line 384
    .line 385
    const-string v0, "com/google/android/apps/inputmethod/libs/dataservice/superpacks/mdd/MddSuperpacks"

    .line 386
    .line 387
    const-string v1, "constructPackSet"

    .line 388
    .line 389
    const/16 v2, 0x312

    .line 390
    .line 391
    invoke-interface {p0, v0, v1, v2, v10}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 392
    .line 393
    .line 394
    move-result-object p0

    .line 395
    check-cast p0, Lxhd;

    .line 396
    .line 397
    iget-object p1, p1, Ltwi;->c:Ljava/lang/String;

    .line 398
    .line 399
    const-string v0, "meta data not found for %s"

    .line 400
    .line 401
    invoke-interface {p0, v0, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 402
    .line 403
    .line 404
    :goto_4
    sget-object p0, Lfyv;->a:Lfyv;

    .line 405
    .line 406
    :goto_5
    move-object v3, p0

    .line 407
    return-object v3

    .line 408
    :cond_5
    sget-object p1, Lgaf;->a:Lxhg;

    .line 409
    .line 410
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 411
    .line 412
    .line 413
    move-result-object p1

    .line 414
    check-cast p1, Lxhd;

    .line 415
    .line 416
    const-string v0, "com/google/android/apps/inputmethod/libs/dataservice/superpacks/mdd/MddSuperpacks"

    .line 417
    .line 418
    const-string v1, "constructPackSet"

    .line 419
    .line 420
    const/16 v2, 0x2f1

    .line 421
    .line 422
    invoke-interface {p1, v0, v1, v2, v10}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 423
    .line 424
    .line 425
    move-result-object p1

    .line 426
    check-cast p1, Lxhd;

    .line 427
    .line 428
    check-cast p0, Lgaf;

    .line 429
    .line 430
    iget-object p0, p0, Lgaf;->h:Ljava/lang/String;

    .line 431
    .line 432
    const-string v0, "file group %s is empty"

    .line 433
    .line 434
    invoke-interface {p1, v0, p0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 435
    .line 436
    .line 437
    sget-object v3, Lfyv;->a:Lfyv;

    .line 438
    .line 439
    return-object v3

    .line 440
    :pswitch_6
    check-cast p1, Ltwi;

    .line 441
    .line 442
    iget-object p0, p0, Lfdi;->a:Ljava/lang/Object;

    .line 443
    .line 444
    check-cast p0, Lgaf;

    .line 445
    .line 446
    invoke-virtual {p0, p1}, Lgaf;->c(Ltwi;)Luhz;

    .line 447
    .line 448
    .line 449
    move-result-object v3

    .line 450
    return-object v3

    .line 451
    :pswitch_7
    check-cast p1, Ltwi;

    .line 452
    .line 453
    iget-object p0, p0, Lfdi;->a:Ljava/lang/Object;

    .line 454
    .line 455
    check-cast p0, Lgaf;

    .line 456
    .line 457
    iput v1, p0, Lgaf;->m:I

    .line 458
    .line 459
    invoke-virtual {p0, p1}, Lgaf;->c(Ltwi;)Luhz;

    .line 460
    .line 461
    .line 462
    move-result-object v3

    .line 463
    if-nez v3, :cond_19

    .line 464
    .line 465
    new-instance p1, Ljava/lang/IllegalStateException;

    .line 466
    .line 467
    sget-object v0, Ljava/util/Locale;->ENGLISH:Ljava/util/Locale;

    .line 468
    .line 469
    iget-object p0, p0, Lgaf;->c:Lfzt;

    .line 470
    .line 471
    iget-object p0, p0, Lfzt;->a:Ljava/lang/String;

    .line 472
    .line 473
    new-array v1, v2, [Ljava/lang/Object;

    .line 474
    .line 475
    aput-object p0, v1, v4

    .line 476
    .line 477
    const-string p0, "Not manifest downloaded for %s"

    .line 478
    .line 479
    invoke-static {v0, p0, v1}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 480
    .line 481
    .line 482
    move-result-object p0

    .line 483
    invoke-direct {p1, p0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 484
    .line 485
    .line 486
    throw p1

    .line 487
    :pswitch_8
    check-cast p1, Ljava/lang/Boolean;

    .line 488
    .line 489
    iget-object p0, p0, Lfdi;->a:Ljava/lang/Object;

    .line 490
    .line 491
    check-cast p0, Lugp;

    .line 492
    .line 493
    iget-boolean p0, p0, Lugp;->b:Z

    .line 494
    .line 495
    sget-object p1, Lgaf;->a:Lxhg;

    .line 496
    .line 497
    sget-object p1, Lxed;->a:Lwyx;

    .line 498
    .line 499
    invoke-static {p1, p1, v3, v3, p0}, Luiu;->h(Ljava/util/Collection;Ljava/util/Collection;[B[BZ)Luiu;

    .line 500
    .line 501
    .line 502
    move-result-object v3

    .line 503
    return-object v3

    .line 504
    :pswitch_9
    check-cast p1, Lfyv;

    .line 505
    .line 506
    sget-object v0, Lgaf;->a:Lxhg;

    .line 507
    .line 508
    invoke-virtual {p1}, Lfyv;->g()Ljava/util/Collection;

    .line 509
    .line 510
    .line 511
    move-result-object v0

    .line 512
    iget-object v3, p0, Lfdi;->a:Ljava/lang/Object;

    .line 513
    .line 514
    move-object p0, v3

    .line 515
    check-cast p0, Luiu;

    .line 516
    .line 517
    invoke-virtual {p0}, Luiu;->b()Lwyx;

    .line 518
    .line 519
    .line 520
    move-result-object p0

    .line 521
    invoke-interface {v0, p0}, Ljava/util/Collection;->containsAll(Ljava/util/Collection;)Z

    .line 522
    .line 523
    .line 524
    move-result p0

    .line 525
    const-string v0, "MddSuperpacks.java"

    .line 526
    .line 527
    if-nez p0, :cond_6

    .line 528
    .line 529
    sget-object p0, Lgaf;->a:Lxhg;

    .line 530
    .line 531
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 532
    .line 533
    .line 534
    move-result-object p0

    .line 535
    check-cast p0, Lxhd;

    .line 536
    .line 537
    const-string p1, "com/google/android/apps/inputmethod/libs/dataservice/superpacks/mdd/MddSuperpacks"

    .line 538
    .line 539
    const-string v1, "isSyncResultValid"

    .line 540
    .line 541
    const/16 v2, 0x215

    .line 542
    .line 543
    invoke-interface {p0, p1, v1, v2, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 544
    .line 545
    .line 546
    move-result-object p0

    .line 547
    check-cast p0, Lxhd;

    .line 548
    .line 549
    const-string p1, "sync result does not contain all packs"

    .line 550
    .line 551
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 552
    .line 553
    .line 554
    goto/16 :goto_7

    .line 555
    .line 556
    :cond_6
    invoke-virtual {p1}, Lfyv;->g()Ljava/util/Collection;

    .line 557
    .line 558
    .line 559
    move-result-object p0

    .line 560
    invoke-interface {p0}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 561
    .line 562
    .line 563
    move-result-object p0

    .line 564
    :goto_6
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 565
    .line 566
    .line 567
    move-result v1

    .line 568
    if-eqz v1, :cond_19

    .line 569
    .line 570
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 571
    .line 572
    .line 573
    move-result-object v1

    .line 574
    check-cast v1, Lulo;

    .line 575
    .line 576
    invoke-virtual {v1}, Lulo;->i()Ljava/lang/String;

    .line 577
    .line 578
    .line 579
    move-result-object v2

    .line 580
    invoke-virtual {p1, v2}, Lfyv;->f(Ljava/lang/String;)Ljava/io/File;

    .line 581
    .line 582
    .line 583
    move-result-object v2

    .line 584
    invoke-virtual {v2}, Ljava/io/File;->exists()Z

    .line 585
    .line 586
    .line 587
    move-result v4

    .line 588
    if-nez v4, :cond_7

    .line 589
    .line 590
    sget-object p0, Lgaf;->a:Lxhg;

    .line 591
    .line 592
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 593
    .line 594
    .line 595
    move-result-object p0

    .line 596
    check-cast p0, Lxhd;

    .line 597
    .line 598
    const-string p1, "com/google/android/apps/inputmethod/libs/dataservice/superpacks/mdd/MddSuperpacks"

    .line 599
    .line 600
    const-string v1, "isSyncResultValid"

    .line 601
    .line 602
    const/16 v3, 0x21b

    .line 603
    .line 604
    invoke-interface {p0, p1, v1, v3, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 605
    .line 606
    .line 607
    move-result-object p0

    .line 608
    check-cast p0, Lxhd;

    .line 609
    .line 610
    const-string p1, "%s does not exist"

    .line 611
    .line 612
    invoke-interface {p0, p1, v2}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 613
    .line 614
    .line 615
    goto :goto_7

    .line 616
    :cond_7
    invoke-virtual {v2}, Ljava/io/File;->isDirectory()Z

    .line 617
    .line 618
    .line 619
    move-result v4

    .line 620
    if-eqz v4, :cond_9

    .line 621
    .line 622
    invoke-virtual {v2}, Ljava/io/File;->listFiles()[Ljava/io/File;

    .line 623
    .line 624
    .line 625
    move-result-object v4

    .line 626
    if-eqz v4, :cond_8

    .line 627
    .line 628
    array-length v4, v4

    .line 629
    if-eqz v4, :cond_8

    .line 630
    .line 631
    invoke-virtual {v1}, Lulo;->d()J

    .line 632
    .line 633
    .line 634
    move-result-wide v4

    .line 635
    const-wide/16 v6, 0x0

    .line 636
    .line 637
    cmp-long v4, v4, v6

    .line 638
    .line 639
    if-lez v4, :cond_9

    .line 640
    .line 641
    invoke-static {v2}, Lgaf;->a(Ljava/io/File;)J

    .line 642
    .line 643
    .line 644
    move-result-wide v4

    .line 645
    invoke-virtual {v1}, Lulo;->d()J

    .line 646
    .line 647
    .line 648
    move-result-wide v6

    .line 649
    cmp-long v6, v4, v6

    .line 650
    .line 651
    if-gez v6, :cond_9

    .line 652
    .line 653
    sget-object p0, Lgaf;->a:Lxhg;

    .line 654
    .line 655
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 656
    .line 657
    .line 658
    move-result-object p0

    .line 659
    check-cast p0, Lxhd;

    .line 660
    .line 661
    const-string p1, "com/google/android/apps/inputmethod/libs/dataservice/superpacks/mdd/MddSuperpacks"

    .line 662
    .line 663
    const-string v3, "isSyncResultValid"

    .line 664
    .line 665
    const/16 v6, 0x227

    .line 666
    .line 667
    invoke-interface {p0, p1, v3, v6, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 668
    .line 669
    .line 670
    move-result-object p0

    .line 671
    check-cast p0, Lxhd;

    .line 672
    .line 673
    invoke-static {v4, v5}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 674
    .line 675
    .line 676
    move-result-object p1

    .line 677
    invoke-virtual {v1}, Lulo;->d()J

    .line 678
    .line 679
    .line 680
    move-result-wide v0

    .line 681
    invoke-static {v0, v1}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 682
    .line 683
    .line 684
    move-result-object v0

    .line 685
    const-string v1, "directory %s size mismatch: %d vs expected %d (file missing)"

    .line 686
    .line 687
    invoke-interface {p0, v1, v2, p1, v0}, Lxhd;->O(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 688
    .line 689
    .line 690
    goto :goto_7

    .line 691
    :cond_8
    sget-object p0, Lgaf;->a:Lxhg;

    .line 692
    .line 693
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 694
    .line 695
    .line 696
    move-result-object p0

    .line 697
    check-cast p0, Lxhd;

    .line 698
    .line 699
    const-string p1, "com/google/android/apps/inputmethod/libs/dataservice/superpacks/mdd/MddSuperpacks"

    .line 700
    .line 701
    const-string v1, "isSyncResultValid"

    .line 702
    .line 703
    const/16 v3, 0x221

    .line 704
    .line 705
    invoke-interface {p0, p1, v1, v3, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 706
    .line 707
    .line 708
    move-result-object p0

    .line 709
    check-cast p0, Lxhd;

    .line 710
    .line 711
    const-string p1, "directory %s is empty"

    .line 712
    .line 713
    invoke-interface {p0, p1, v2}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 714
    .line 715
    .line 716
    :goto_7
    sget-object v3, Lgaf;->b:Luiu;

    .line 717
    .line 718
    return-object v3

    .line 719
    :cond_9
    goto/16 :goto_6

    .line 720
    .line 721
    :pswitch_a
    check-cast p1, Lfyv;

    .line 722
    .line 723
    new-instance v0, Lwza;

    .line 724
    .line 725
    const/4 v4, 0x4

    .line 726
    invoke-direct {v0, v4}, Lwza;-><init>(I)V

    .line 727
    .line 728
    .line 729
    invoke-virtual {p1}, Lfyv;->g()Ljava/util/Collection;

    .line 730
    .line 731
    .line 732
    move-result-object v4

    .line 733
    invoke-interface {v4}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 734
    .line 735
    .line 736
    move-result-object v4

    .line 737
    iget-object v5, p0, Lfdi;->a:Ljava/lang/Object;

    .line 738
    .line 739
    :goto_8
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    .line 740
    .line 741
    .line 742
    move-result p0

    .line 743
    if-eqz p0, :cond_b

    .line 744
    .line 745
    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 746
    .line 747
    .line 748
    move-result-object p0

    .line 749
    check-cast p0, Lulo;

    .line 750
    .line 751
    invoke-virtual {p0}, Lulo;->n()Lukc;

    .line 752
    .line 753
    .line 754
    move-result-object v6

    .line 755
    const-string v7, "locale"

    .line 756
    .line 757
    const-string v8, ""

    .line 758
    .line 759
    invoke-virtual {v6, v7, v8}, Lukc;->b(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 760
    .line 761
    .line 762
    move-result-object v6

    .line 763
    invoke-static {v6}, Lwcs;->bG(Ljava/lang/String;)Z

    .line 764
    .line 765
    .line 766
    move-result v7

    .line 767
    if-nez v7, :cond_a

    .line 768
    .line 769
    invoke-static {v6}, Lskw;->f(Ljava/lang/String;)Lskw;

    .line 770
    .line 771
    .line 772
    move-result-object v6

    .line 773
    invoke-virtual {p0}, Lulo;->i()Ljava/lang/String;

    .line 774
    .line 775
    .line 776
    move-result-object p0

    .line 777
    invoke-virtual {v0, v6, p0}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 778
    .line 779
    .line 780
    :cond_a
    goto :goto_8

    .line 781
    :cond_b
    new-instance p0, Ljcc;

    .line 782
    .line 783
    invoke-virtual {v0, v2}, Lwza;->f(Z)Lwze;

    .line 784
    .line 785
    .line 786
    move-result-object v0

    .line 787
    invoke-direct {p0, p1, v0, v2}, Ljcc;-><init>(Lfyv;Lwze;I)V

    .line 788
    .line 789
    .line 790
    monitor-enter v5

    .line 791
    :try_start_4
    move-object p1, v5

    .line 792
    check-cast p1, Lfph;

    .line 793
    .line 794
    iget-object p1, p1, Lfph;->c:Ljcc;

    .line 795
    .line 796
    move-object v0, v5

    .line 797
    check-cast v0, Lfph;

    .line 798
    .line 799
    iput-object p0, v0, Lfph;->c:Ljcc;

    .line 800
    .line 801
    monitor-exit v5
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_1

    .line 802
    invoke-static {p1}, Lnia;->a(Ljava/lang/AutoCloseable;)V

    .line 803
    .line 804
    .line 805
    sget-object p1, Lfph;->a:Lxhg;

    .line 806
    .line 807
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 808
    .line 809
    .line 810
    move-result-object p1

    .line 811
    check-cast p1, Lxhd;

    .line 812
    .line 813
    const-string v0, "com/google/android/apps/inputmethod/libs/badwordchecker/datamanager/BadWordDataManager"

    .line 814
    .line 815
    const-string v2, "updatePackData"

    .line 816
    .line 817
    const/16 v4, 0xf2

    .line 818
    .line 819
    const-string v5, "BadWordDataManager.java"

    .line 820
    .line 821
    invoke-interface {p1, v0, v2, v4, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 822
    .line 823
    .line 824
    move-result-object p1

    .line 825
    check-cast p1, Lxhd;

    .line 826
    .line 827
    iget-object p0, p0, Ljcc;->a:Ljava/lang/Object;

    .line 828
    .line 829
    check-cast p0, Lwze;

    .line 830
    .line 831
    invoke-virtual {p0}, Lwze;->f()Lxaf;

    .line 832
    .line 833
    .line 834
    move-result-object p0

    .line 835
    invoke-static {p0}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 836
    .line 837
    .line 838
    move-result-object p0

    .line 839
    new-instance v0, Lfoh;

    .line 840
    .line 841
    invoke-direct {v0, v1}, Lfoh;-><init>(I)V

    .line 842
    .line 843
    .line 844
    invoke-interface {p0, v0}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 845
    .line 846
    .line 847
    move-result-object p0

    .line 848
    const-string v0, ","

    .line 849
    .line 850
    invoke-static {v0}, Lj$/util/stream/Collectors;->joining(Ljava/lang/CharSequence;)Lj$/util/stream/Collector;

    .line 851
    .line 852
    .line 853
    move-result-object v0

    .line 854
    invoke-interface {p0, v0}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 855
    .line 856
    .line 857
    move-result-object p0

    .line 858
    const-string v0, "Found models for: %s"

    .line 859
    .line 860
    invoke-interface {p1, v0, p0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 861
    .line 862
    .line 863
    return-object v3

    .line 864
    :goto_9
    :try_start_5
    monitor-exit v5
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_1

    .line 865
    throw p0

    .line 866
    :catchall_1
    move-exception v0

    .line 867
    move-object p0, v0

    .line 868
    goto :goto_9

    .line 869
    :pswitch_b
    check-cast p1, Ljava/lang/Throwable;

    .line 870
    .line 871
    instance-of v0, p1, Ljava/util/concurrent/CancellationException;

    .line 872
    .line 873
    if-nez v0, :cond_19

    .line 874
    .line 875
    iget-object p0, p0, Lfdi;->a:Ljava/lang/Object;

    .line 876
    .line 877
    check-cast p0, Lfol;

    .line 878
    .line 879
    invoke-virtual {p0, v4, p1}, Lfol;->g(ZLjava/lang/Throwable;)V

    .line 880
    .line 881
    .line 882
    return-object v3

    .line 883
    :pswitch_c
    move-object v3, p1

    .line 884
    check-cast v3, Lepi;

    .line 885
    .line 886
    iget-object p0, p0, Lfdi;->a:Ljava/lang/Object;

    .line 887
    .line 888
    check-cast p0, Lfnz;

    .line 889
    .line 890
    iput-object v3, p0, Lfnz;->f:Lepi;

    .line 891
    .line 892
    return-object v3

    .line 893
    :pswitch_d
    check-cast p1, Ljava/lang/Void;

    .line 894
    .line 895
    sget-object p1, Lfnz;->a:Locc;

    .line 896
    .line 897
    iget-object p0, p0, Lfdi;->a:Ljava/lang/Object;

    .line 898
    .line 899
    check-cast p0, Lfnr;

    .line 900
    .line 901
    iget-boolean p0, p0, Lfnr;->a:Z

    .line 902
    .line 903
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 904
    .line 905
    .line 906
    move-result-object v3

    .line 907
    return-object v3

    .line 908
    :pswitch_e
    check-cast p1, Ljava/lang/Throwable;

    .line 909
    .line 910
    sget-object p1, Lfnz;->a:Locc;

    .line 911
    .line 912
    iget-object p0, p0, Lfdi;->a:Ljava/lang/Object;

    .line 913
    .line 914
    check-cast p0, Lfnr;

    .line 915
    .line 916
    const/4 p1, 0x5

    .line 917
    invoke-virtual {p0, p1}, Lfnr;->f(I)V

    .line 918
    .line 919
    .line 920
    sget-object v3, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 921
    .line 922
    return-object v3

    .line 923
    :pswitch_f
    check-cast p1, Ljava/lang/Void;

    .line 924
    .line 925
    iget-object p0, p0, Lfdi;->a:Ljava/lang/Object;

    .line 926
    .line 927
    check-cast p0, Lepi;

    .line 928
    .line 929
    iget p1, p0, Lepi;->c:I

    .line 930
    .line 931
    iget p0, p0, Lepi;->d:I

    .line 932
    .line 933
    sget-object v0, Lfno;->a:Locc;

    .line 934
    .line 935
    const-string v1, "requestDownloadableFeature: finished for id: %d, version: %d"

    .line 936
    .line 937
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 938
    .line 939
    .line 940
    move-result-object p1

    .line 941
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 942
    .line 943
    .line 944
    move-result-object p0

    .line 945
    invoke-virtual {v0, v1, p1, p0}, Locc;->c(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 946
    .line 947
    .line 948
    return-object v3

    .line 949
    :pswitch_10
    iget-object p0, p0, Lfdi;->a:Ljava/lang/Object;

    .line 950
    .line 951
    check-cast p0, Lepi;

    .line 952
    .line 953
    iget v0, p0, Lepi;->c:I

    .line 954
    .line 955
    move-object v3, p1

    .line 956
    check-cast v3, Ljava/lang/Integer;

    .line 957
    .line 958
    sget-object p1, Lfno;->a:Locc;

    .line 959
    .line 960
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 961
    .line 962
    .line 963
    move-result-object v0

    .line 964
    iget p0, p0, Lepi;->d:I

    .line 965
    .line 966
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 967
    .line 968
    .line 969
    move-result-object p0

    .line 970
    new-array v1, v2, [Ljava/lang/Object;

    .line 971
    .line 972
    aput-object p0, v1, v4

    .line 973
    .line 974
    const-string p0, "getFeatureStatus: response status: %d, id: %d, version: %d"

    .line 975
    .line 976
    invoke-virtual {p1, p0, v3, v0, v1}, Locc;->d(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;[Ljava/lang/Object;)V

    .line 977
    .line 978
    .line 979
    return-object v3

    .line 980
    :pswitch_11
    check-cast p1, Lsft;

    .line 981
    .line 982
    sget-object v0, Lfgp;->a:Lxhg;

    .line 983
    .line 984
    if-nez p1, :cond_c

    .line 985
    .line 986
    sget-object v3, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 987
    .line 988
    return-object v3

    .line 989
    :cond_c
    invoke-virtual {p1}, Lsft;->f()Lj$/time/Instant;

    .line 990
    .line 991
    .line 992
    move-result-object v0

    .line 993
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 994
    .line 995
    .line 996
    move-result-object v1

    .line 997
    const-wide/16 v2, 0x1

    .line 998
    .line 999
    invoke-static {v2, v3}, Lj$/time/Duration;->ofDays(J)Lj$/time/Duration;

    .line 1000
    .line 1001
    .line 1002
    move-result-object v2

    .line 1003
    invoke-virtual {v1, v2}, Lj$/time/Instant;->minus(Lj$/time/temporal/TemporalAmount;)Lj$/time/Instant;

    .line 1004
    .line 1005
    .line 1006
    move-result-object v1

    .line 1007
    invoke-virtual {v0, v1}, Lj$/time/Instant;->isBefore(Lj$/time/Instant;)Z

    .line 1008
    .line 1009
    .line 1010
    move-result v0

    .line 1011
    if-eqz v0, :cond_d

    .line 1012
    .line 1013
    sget-object v3, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 1014
    .line 1015
    return-object v3

    .line 1016
    :cond_d
    iget-object p0, p0, Lfdi;->a:Ljava/lang/Object;

    .line 1017
    .line 1018
    invoke-virtual {p1}, Lsft;->d()J

    .line 1019
    .line 1020
    .line 1021
    move-result-wide v0

    .line 1022
    check-cast p0, Landroid/content/Context;

    .line 1023
    .line 1024
    invoke-static {p0}, Lskm;->c(Landroid/content/Context;)J

    .line 1025
    .line 1026
    .line 1027
    move-result-wide p0

    .line 1028
    cmp-long p0, v0, p0

    .line 1029
    .line 1030
    ushr-int/lit8 p0, p0, 0x1f

    .line 1031
    .line 1032
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 1033
    .line 1034
    .line 1035
    move-result-object v3

    .line 1036
    return-object v3

    .line 1037
    :pswitch_12
    check-cast p1, Lsic;

    .line 1038
    .line 1039
    sget-object v0, Lcom/google/android/apps/inputmethod/latin/preference/VoiceCorrectionListFragment;->ak:Lxhg;

    .line 1040
    .line 1041
    if-nez p1, :cond_e

    .line 1042
    .line 1043
    sget-object p1, Lsic;->a:Lsic;

    .line 1044
    .line 1045
    invoke-virtual {p1}, Laaxe;->n()Laawz;

    .line 1046
    .line 1047
    .line 1048
    move-result-object p1

    .line 1049
    goto :goto_a

    .line 1050
    :cond_e
    invoke-virtual {p1}, Laaxe;->q()Laawz;

    .line 1051
    .line 1052
    .line 1053
    move-result-object p1

    .line 1054
    :goto_a
    iget-object p0, p0, Lfdi;->a:Ljava/lang/Object;

    .line 1055
    .line 1056
    iget-object v0, p1, Laawz;->b:Laaxe;

    .line 1057
    .line 1058
    check-cast v0, Lsic;

    .line 1059
    .line 1060
    iget-wide v0, v0, Lsic;->c:J

    .line 1061
    .line 1062
    new-instance v2, Ljava/util/LinkedHashSet;

    .line 1063
    .line 1064
    invoke-direct {v2, p0}, Ljava/util/LinkedHashSet;-><init>(Ljava/util/Collection;)V

    .line 1065
    .line 1066
    .line 1067
    move v3, v4

    .line 1068
    :goto_b
    iget-object v5, p1, Laawz;->b:Laaxe;

    .line 1069
    .line 1070
    check-cast v5, Lsic;

    .line 1071
    .line 1072
    iget-object v5, v5, Lsic;->b:Laaxu;

    .line 1073
    .line 1074
    invoke-interface {v5}, Laaxu;->size()I

    .line 1075
    .line 1076
    .line 1077
    move-result v5

    .line 1078
    if-ge v3, v5, :cond_10

    .line 1079
    .line 1080
    iget-object v5, p1, Laawz;->b:Laaxe;

    .line 1081
    .line 1082
    check-cast v5, Lsic;

    .line 1083
    .line 1084
    iget-object v5, v5, Lsic;->b:Laaxu;

    .line 1085
    .line 1086
    invoke-interface {v5, v3}, Laaxu;->get(I)Ljava/lang/Object;

    .line 1087
    .line 1088
    .line 1089
    move-result-object v5

    .line 1090
    check-cast v5, Lsib;

    .line 1091
    .line 1092
    iget-object v6, v5, Lsib;->c:Ljava/lang/String;

    .line 1093
    .line 1094
    invoke-interface {p0, v6}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 1095
    .line 1096
    .line 1097
    move-result v6

    .line 1098
    if-eqz v6, :cond_f

    .line 1099
    .line 1100
    iget-object v6, v5, Lsib;->c:Ljava/lang/String;

    .line 1101
    .line 1102
    invoke-interface {v2, v6}, Ljava/util/Set;->remove(Ljava/lang/Object;)Z

    .line 1103
    .line 1104
    .line 1105
    invoke-virtual {v5}, Laaxe;->q()Laawz;

    .line 1106
    .line 1107
    .line 1108
    move-result-object v5

    .line 1109
    invoke-virtual {v5}, Laawz;->O()V

    .line 1110
    .line 1111
    .line 1112
    iget-object v6, v5, Laawz;->b:Laaxe;

    .line 1113
    .line 1114
    check-cast v6, Lsib;

    .line 1115
    .line 1116
    iget v7, v6, Lsib;->b:I

    .line 1117
    .line 1118
    or-int/lit16 v7, v7, 0x80

    .line 1119
    .line 1120
    iput v7, v6, Lsib;->b:I

    .line 1121
    .line 1122
    iput-boolean v4, v6, Lsib;->g:Z

    .line 1123
    .line 1124
    invoke-virtual {v5}, Laawz;->O()V

    .line 1125
    .line 1126
    .line 1127
    iget-object v6, v5, Laawz;->b:Laaxe;

    .line 1128
    .line 1129
    check-cast v6, Lsib;

    .line 1130
    .line 1131
    iget v7, v6, Lsib;->b:I

    .line 1132
    .line 1133
    or-int/lit8 v7, v7, 0x20

    .line 1134
    .line 1135
    iput v7, v6, Lsib;->b:I

    .line 1136
    .line 1137
    iput-wide v0, v6, Lsib;->e:J

    .line 1138
    .line 1139
    invoke-virtual {v5}, Laawz;->J()Laaxe;

    .line 1140
    .line 1141
    .line 1142
    move-result-object v5

    .line 1143
    check-cast v5, Lsib;

    .line 1144
    .line 1145
    invoke-virtual {p1}, Laawz;->O()V

    .line 1146
    .line 1147
    .line 1148
    iget-object v6, p1, Laawz;->b:Laaxe;

    .line 1149
    .line 1150
    check-cast v6, Lsic;

    .line 1151
    .line 1152
    invoke-static {v5}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1153
    .line 1154
    .line 1155
    invoke-virtual {v6}, Lsic;->b()V

    .line 1156
    .line 1157
    .line 1158
    iget-object v6, v6, Lsic;->b:Laaxu;

    .line 1159
    .line 1160
    invoke-interface {v6, v3, v5}, Laaxu;->set(ILjava/lang/Object;)Ljava/lang/Object;

    .line 1161
    .line 1162
    .line 1163
    :cond_f
    add-int/lit8 v3, v3, 0x1

    .line 1164
    .line 1165
    goto :goto_b

    .line 1166
    :cond_10
    invoke-interface {v2}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 1167
    .line 1168
    .line 1169
    move-result-object v2

    .line 1170
    :goto_c
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 1171
    .line 1172
    .line 1173
    move-result v3

    .line 1174
    if-eqz v3, :cond_11

    .line 1175
    .line 1176
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 1177
    .line 1178
    .line 1179
    move-result-object v3

    .line 1180
    check-cast v3, Ljava/lang/String;

    .line 1181
    .line 1182
    invoke-static {v3, v0, v1}, Lcom/google/android/apps/inputmethod/latin/preference/VoiceCorrectionListFragment;->aF(Ljava/lang/String;J)Lsib;

    .line 1183
    .line 1184
    .line 1185
    move-result-object v3

    .line 1186
    invoke-virtual {p1}, Laawz;->O()V

    .line 1187
    .line 1188
    .line 1189
    iget-object v4, p1, Laawz;->b:Laaxe;

    .line 1190
    .line 1191
    check-cast v4, Lsic;

    .line 1192
    .line 1193
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1194
    .line 1195
    .line 1196
    invoke-virtual {v4}, Lsic;->b()V

    .line 1197
    .line 1198
    .line 1199
    iget-object v4, v4, Lsic;->b:Laaxu;

    .line 1200
    .line 1201
    invoke-interface {v4, v3}, Laaxu;->add(Ljava/lang/Object;)Z

    .line 1202
    .line 1203
    .line 1204
    goto :goto_c

    .line 1205
    :cond_11
    new-instance v2, Ljava/util/HashSet;

    .line 1206
    .line 1207
    invoke-direct {v2}, Ljava/util/HashSet;-><init>()V

    .line 1208
    .line 1209
    .line 1210
    iget-object v3, p1, Laawz;->b:Laaxe;

    .line 1211
    .line 1212
    check-cast v3, Lsic;

    .line 1213
    .line 1214
    iget-object v3, v3, Lsic;->d:Laaxu;

    .line 1215
    .line 1216
    invoke-static {v3}, Lj$/util/DesugarCollections;->unmodifiableList(Ljava/util/List;)Ljava/util/List;

    .line 1217
    .line 1218
    .line 1219
    move-result-object v3

    .line 1220
    invoke-interface {v3}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 1221
    .line 1222
    .line 1223
    move-result-object v3

    .line 1224
    :goto_d
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 1225
    .line 1226
    .line 1227
    move-result v4

    .line 1228
    if-eqz v4, :cond_12

    .line 1229
    .line 1230
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 1231
    .line 1232
    .line 1233
    move-result-object v4

    .line 1234
    check-cast v4, Lsib;

    .line 1235
    .line 1236
    iget-object v4, v4, Lsib;->c:Ljava/lang/String;

    .line 1237
    .line 1238
    invoke-interface {v2, v4}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 1239
    .line 1240
    .line 1241
    goto :goto_d

    .line 1242
    :cond_12
    invoke-interface {p0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 1243
    .line 1244
    .line 1245
    move-result-object p0

    .line 1246
    :goto_e
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 1247
    .line 1248
    .line 1249
    move-result v3

    .line 1250
    if-eqz v3, :cond_14

    .line 1251
    .line 1252
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 1253
    .line 1254
    .line 1255
    move-result-object v3

    .line 1256
    check-cast v3, Ljava/lang/String;

    .line 1257
    .line 1258
    invoke-interface {v2, v3}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 1259
    .line 1260
    .line 1261
    move-result v4

    .line 1262
    if-eqz v4, :cond_13

    .line 1263
    .line 1264
    invoke-static {v3, v0, v1}, Lcom/google/android/apps/inputmethod/latin/preference/VoiceCorrectionListFragment;->aF(Ljava/lang/String;J)Lsib;

    .line 1265
    .line 1266
    .line 1267
    move-result-object v3

    .line 1268
    invoke-virtual {p1, v3}, Laawz;->aP(Lsib;)V

    .line 1269
    .line 1270
    .line 1271
    :cond_13
    goto :goto_e

    .line 1272
    :cond_14
    invoke-virtual {p1}, Laawz;->J()Laaxe;

    .line 1273
    .line 1274
    .line 1275
    move-result-object p0

    .line 1276
    move-object v3, p0

    .line 1277
    check-cast v3, Lsic;

    .line 1278
    .line 1279
    return-object v3

    .line 1280
    :pswitch_13
    check-cast p1, Lsic;

    .line 1281
    .line 1282
    sget-object v0, Lcom/google/android/apps/inputmethod/latin/preference/VoiceCorrectionListFragment;->ak:Lxhg;

    .line 1283
    .line 1284
    if-nez p1, :cond_15

    .line 1285
    .line 1286
    sget-object v3, Lsic;->a:Lsic;

    .line 1287
    .line 1288
    return-object v3

    .line 1289
    :cond_15
    iget-object p0, p0, Lfdi;->a:Ljava/lang/Object;

    .line 1290
    .line 1291
    invoke-virtual {p1}, Laaxe;->q()Laawz;

    .line 1292
    .line 1293
    .line 1294
    move-result-object v0

    .line 1295
    invoke-virtual {v0}, Laawz;->O()V

    .line 1296
    .line 1297
    .line 1298
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 1299
    .line 1300
    check-cast v1, Lsic;

    .line 1301
    .line 1302
    sget-object v2, Laayr;->a:Laayr;

    .line 1303
    .line 1304
    iput-object v2, v1, Lsic;->d:Laaxu;

    .line 1305
    .line 1306
    iget-object v1, p1, Lsic;->d:Laaxu;

    .line 1307
    .line 1308
    invoke-static {v1, p0}, Lfhf;->a(Ljava/util/List;Ljava/util/Set;)Lwyx;

    .line 1309
    .line 1310
    .line 1311
    move-result-object v1

    .line 1312
    invoke-virtual {v0, v1}, Laawz;->aN(Ljava/lang/Iterable;)V

    .line 1313
    .line 1314
    .line 1315
    invoke-virtual {v0}, Laawz;->O()V

    .line 1316
    .line 1317
    .line 1318
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 1319
    .line 1320
    check-cast v1, Lsic;

    .line 1321
    .line 1322
    iput-object v2, v1, Lsic;->b:Laaxu;

    .line 1323
    .line 1324
    iget-object v1, p1, Lsic;->b:Laaxu;

    .line 1325
    .line 1326
    invoke-static {v1, p0}, Lfhf;->a(Ljava/util/List;Ljava/util/Set;)Lwyx;

    .line 1327
    .line 1328
    .line 1329
    move-result-object v1

    .line 1330
    invoke-virtual {v0}, Laawz;->O()V

    .line 1331
    .line 1332
    .line 1333
    iget-object v3, v0, Laawz;->b:Laaxe;

    .line 1334
    .line 1335
    check-cast v3, Lsic;

    .line 1336
    .line 1337
    invoke-virtual {v3}, Lsic;->b()V

    .line 1338
    .line 1339
    .line 1340
    iget-object v3, v3, Lsic;->b:Laaxu;

    .line 1341
    .line 1342
    invoke-static {v1, v3}, Laavo;->C(Ljava/lang/Iterable;Ljava/util/List;)V

    .line 1343
    .line 1344
    .line 1345
    invoke-virtual {v0}, Laawz;->O()V

    .line 1346
    .line 1347
    .line 1348
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 1349
    .line 1350
    check-cast v1, Lsic;

    .line 1351
    .line 1352
    iput-object v2, v1, Lsic;->e:Laaxu;

    .line 1353
    .line 1354
    iget-object v1, p1, Lsic;->e:Laaxu;

    .line 1355
    .line 1356
    invoke-static {v1, p0}, Lfhf;->a(Ljava/util/List;Ljava/util/Set;)Lwyx;

    .line 1357
    .line 1358
    .line 1359
    move-result-object v1

    .line 1360
    invoke-virtual {v0}, Laawz;->O()V

    .line 1361
    .line 1362
    .line 1363
    iget-object v3, v0, Laawz;->b:Laaxe;

    .line 1364
    .line 1365
    check-cast v3, Lsic;

    .line 1366
    .line 1367
    iget-object v4, v3, Lsic;->e:Laaxu;

    .line 1368
    .line 1369
    invoke-interface {v4}, Laaxu;->c()Z

    .line 1370
    .line 1371
    .line 1372
    move-result v5

    .line 1373
    if-nez v5, :cond_16

    .line 1374
    .line 1375
    invoke-static {v4}, Laaxe;->E(Laaxu;)Laaxu;

    .line 1376
    .line 1377
    .line 1378
    move-result-object v4

    .line 1379
    iput-object v4, v3, Lsic;->e:Laaxu;

    .line 1380
    .line 1381
    :cond_16
    iget-object v3, v3, Lsic;->e:Laaxu;

    .line 1382
    .line 1383
    invoke-static {v1, v3}, Laavo;->C(Ljava/lang/Iterable;Ljava/util/List;)V

    .line 1384
    .line 1385
    .line 1386
    invoke-virtual {v0}, Laawz;->O()V

    .line 1387
    .line 1388
    .line 1389
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 1390
    .line 1391
    check-cast v1, Lsic;

    .line 1392
    .line 1393
    iput-object v2, v1, Lsic;->j:Laaxu;

    .line 1394
    .line 1395
    iget-object p1, p1, Lsic;->j:Laaxu;

    .line 1396
    .line 1397
    invoke-static {p1, p0}, Lfhf;->a(Ljava/util/List;Ljava/util/Set;)Lwyx;

    .line 1398
    .line 1399
    .line 1400
    move-result-object p0

    .line 1401
    invoke-virtual {v0}, Laawz;->O()V

    .line 1402
    .line 1403
    .line 1404
    iget-object p1, v0, Laawz;->b:Laaxe;

    .line 1405
    .line 1406
    check-cast p1, Lsic;

    .line 1407
    .line 1408
    invoke-virtual {p1}, Lsic;->d()V

    .line 1409
    .line 1410
    .line 1411
    iget-object p1, p1, Lsic;->j:Laaxu;

    .line 1412
    .line 1413
    invoke-static {p0, p1}, Laavo;->C(Ljava/lang/Iterable;Ljava/util/List;)V

    .line 1414
    .line 1415
    .line 1416
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 1417
    .line 1418
    .line 1419
    move-result-object p0

    .line 1420
    move-object v3, p0

    .line 1421
    check-cast v3, Lsic;

    .line 1422
    .line 1423
    goto :goto_10

    .line 1424
    :cond_17
    move v0, v4

    .line 1425
    :goto_f
    iget v1, p0, Lcom/google/android/apps/inputmethod/libs/expression/header/ConstraintHeaderViewImpl;->j:I

    .line 1426
    .line 1427
    sub-int/2addr p1, v1

    .line 1428
    const v1, 0x7f0b05d3

    .line 1429
    .line 1430
    .line 1431
    invoke-virtual {p0, v1}, Lcom/google/android/apps/inputmethod/libs/expression/header/ConstraintHeaderViewImpl;->findViewById(I)Landroid/view/View;

    .line 1432
    .line 1433
    .line 1434
    move-result-object p0

    .line 1435
    if-eqz p0, :cond_18

    .line 1436
    .line 1437
    invoke-virtual {p0}, Landroid/view/View;->getWidth()I

    .line 1438
    .line 1439
    .line 1440
    move-result v4

    .line 1441
    :cond_18
    sub-int/2addr p1, v0

    .line 1442
    sub-int/2addr p1, v4

    .line 1443
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 1444
    .line 1445
    .line 1446
    move-result-object v3

    .line 1447
    :cond_19
    :goto_10
    return-object v3

    .line 1448
    nop

    .line 1449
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
