.class public final synthetic Lkrq;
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
    iput p2, p0, Lkrq;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lkrq;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final get()Ljava/lang/Object;
    .locals 5

    .line 1
    iget v0, p0, Lkrq;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const/16 v2, 0x22

    .line 5
    .line 6
    packed-switch v0, :pswitch_data_0

    .line 7
    .line 8
    .line 9
    sget-object v0, Lrjd;->a:Lxhg;

    .line 10
    .line 11
    iget-object p0, p0, Lkrq;->a:Ljava/lang/Object;

    .line 12
    .line 13
    check-cast p0, Landroid/content/Context;

    .line 14
    .line 15
    const-string v0, "connectivity"

    .line 16
    .line 17
    invoke-virtual {p0, v0}, Landroid/content/Context;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    move-object v1, p0

    .line 22
    check-cast v1, Landroid/net/ConnectivityManager;

    .line 23
    .line 24
    return-object v1

    .line 25
    :pswitch_0
    sget-object v0, Lrjd;->a:Lxhg;

    .line 26
    .line 27
    iget-object p0, p0, Lkrq;->a:Ljava/lang/Object;

    .line 28
    .line 29
    check-cast p0, Landroid/content/Context;

    .line 30
    .line 31
    const-string v0, "phone"

    .line 32
    .line 33
    invoke-virtual {p0, v0}, Landroid/content/Context;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    .line 34
    .line 35
    .line 36
    move-result-object p0

    .line 37
    move-object v1, p0

    .line 38
    check-cast v1, Landroid/telephony/TelephonyManager;

    .line 39
    .line 40
    return-object v1

    .line 41
    :pswitch_1
    sget v0, Lqob;->a:I

    .line 42
    .line 43
    new-instance v0, Lcyj;

    .line 44
    .line 45
    iget-object p0, p0, Lkrq;->a:Ljava/lang/Object;

    .line 46
    .line 47
    const/16 v1, 0x13

    .line 48
    .line 49
    invoke-direct {v0, p0, v1}, Lcyj;-><init>(Ljava/lang/Object;I)V

    .line 50
    .line 51
    .line 52
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 53
    .line 54
    .line 55
    move-result-object p0

    .line 56
    iget-object p0, p0, Lnqa;->d:Lycf;

    .line 57
    .line 58
    invoke-static {v0, p0}, Lorm;->n(Ljava/util/concurrent/Callable;Ljava/util/concurrent/Executor;)Lorm;

    .line 59
    .line 60
    .line 61
    move-result-object v1

    .line 62
    return-object v1

    .line 63
    :pswitch_2
    iget-object p0, p0, Lkrq;->a:Ljava/lang/Object;

    .line 64
    .line 65
    check-cast p0, Landroid/content/Context;

    .line 66
    .line 67
    invoke-virtual {p0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 68
    .line 69
    .line 70
    move-result-object p0

    .line 71
    const v0, 0x7f030006

    .line 72
    .line 73
    .line 74
    invoke-virtual {p0, v0}, Landroid/content/res/Resources;->getStringArray(I)[Ljava/lang/String;

    .line 75
    .line 76
    .line 77
    move-result-object p0

    .line 78
    invoke-static {p0}, Ljava/util/Arrays;->asList([Ljava/lang/Object;)Ljava/util/List;

    .line 79
    .line 80
    .line 81
    move-result-object p0

    .line 82
    invoke-static {p0}, Lxaf;->n(Ljava/util/Collection;)Lxaf;

    .line 83
    .line 84
    .line 85
    move-result-object v1

    .line 86
    return-object v1

    .line 87
    :pswitch_3
    iget-object p0, p0, Lkrq;->a:Ljava/lang/Object;

    .line 88
    .line 89
    if-nez p0, :cond_0

    .line 90
    .line 91
    const-string v0, "context"

    .line 92
    .line 93
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 94
    .line 95
    .line 96
    :cond_0
    sget v0, Lslw;->a:I

    .line 97
    .line 98
    move-object v0, p0

    .line 99
    check-cast v0, Landroid/content/Context;

    .line 100
    .line 101
    invoke-static {v0}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/content/Context;)Z

    .line 102
    .line 103
    .line 104
    move-result v1

    .line 105
    if-eqz v1, :cond_1

    .line 106
    .line 107
    move-object v0, p0

    .line 108
    goto :goto_0

    .line 109
    :cond_1
    invoke-static {v0}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/content/Context;)Landroid/content/Context;

    .line 110
    .line 111
    .line 112
    move-result-object v0

    .line 113
    :goto_0
    if-nez v0, :cond_2

    .line 114
    .line 115
    move-object v0, p0

    .line 116
    :cond_2
    check-cast v0, Landroid/content/Context;

    .line 117
    .line 118
    invoke-virtual {v0}, Landroid/content/Context;->getFilesDir()Ljava/io/File;

    .line 119
    .line 120
    .line 121
    move-result-object v0

    .line 122
    invoke-virtual {v0}, Ljava/io/File;->toString()Ljava/lang/String;

    .line 123
    .line 124
    .line 125
    move-result-object v0

    .line 126
    sget-object v1, Ljava/io/File;->separator:Ljava/lang/String;

    .line 127
    .line 128
    new-instance v2, Ljava/lang/StringBuilder;

    .line 129
    .line 130
    invoke-direct {v2}, Ljava/lang/StringBuilder;-><init>()V

    .line 131
    .line 132
    .line 133
    invoke-virtual {v2, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 134
    .line 135
    .line 136
    invoke-virtual {v2, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 137
    .line 138
    .line 139
    const-string v0, "ncrash"

    .line 140
    .line 141
    invoke-virtual {v2, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 142
    .line 143
    .line 144
    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 145
    .line 146
    .line 147
    move-result-object v1

    .line 148
    :try_start_0
    move-object v0, p0

    .line 149
    check-cast v0, Landroid/content/Context;

    .line 150
    .line 151
    invoke-static {v0}, Lslh;->b(Landroid/content/Context;)Z

    .line 152
    .line 153
    .line 154
    move-result v0

    .line 155
    if-nez v0, :cond_7

    .line 156
    .line 157
    sget-object v0, Lslh;->c:Lnik;

    .line 158
    .line 159
    new-instance v2, Lrsd;

    .line 160
    .line 161
    const/16 v3, 0x8

    .line 162
    .line 163
    invoke-direct {v2, p0, v3}, Lrsd;-><init>(Ljava/lang/Object;I)V

    .line 164
    .line 165
    .line 166
    invoke-virtual {v0, v2}, Lnik;->a(Lwsj;)Ljava/lang/Object;

    .line 167
    .line 168
    .line 169
    move-result-object p0

    .line 170
    check-cast p0, Ljava/lang/String;

    .line 171
    .line 172
    invoke-static {p0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 173
    .line 174
    .line 175
    move-result v0

    .line 176
    if-eqz v0, :cond_3

    .line 177
    .line 178
    const-string p0, "unknown"

    .line 179
    .line 180
    :cond_3
    new-instance v0, Ljava/lang/StringBuilder;

    .line 181
    .line 182
    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    .line 183
    .line 184
    .line 185
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 186
    .line 187
    .line 188
    const/16 v2, 0x5f

    .line 189
    .line 190
    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 191
    .line 192
    .line 193
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 194
    .line 195
    .line 196
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 197
    .line 198
    .line 199
    move-result-object v1
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_0

    .line 200
    return-object v1

    .line 201
    :catch_0
    move-exception p0

    .line 202
    sget-object v0, Lqan;->b:Lxhg;

    .line 203
    .line 204
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 205
    .line 206
    .line 207
    move-result-object v0

    .line 208
    check-cast v0, Lxhd;

    .line 209
    .line 210
    invoke-interface {v0, p0}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 211
    .line 212
    .line 213
    move-result-object p0

    .line 214
    const/16 v0, 0x36

    .line 215
    .line 216
    const-string v2, "CrashUtils.kt"

    .line 217
    .line 218
    const-string v3, "com/google/android/libraries/inputmethod/lethe/notification/CrashUtils"

    .line 219
    .line 220
    const-string v4, "getNativeCrashDirInternal"

    .line 221
    .line 222
    invoke-interface {p0, v3, v4, v0, v2}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 223
    .line 224
    .line 225
    move-result-object p0

    .line 226
    check-cast p0, Lxhd;

    .line 227
    .line 228
    const-string v0, "Failed to get native crash dir for sub process."

    .line 229
    .line 230
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 231
    .line 232
    .line 233
    return-object v1

    .line 234
    :pswitch_4
    iget-object p0, p0, Lkrq;->a:Ljava/lang/Object;

    .line 235
    .line 236
    check-cast p0, Landroid/content/Context;

    .line 237
    .line 238
    const-string v0, "vibrator"

    .line 239
    .line 240
    invoke-virtual {p0, v0}, Landroid/content/Context;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    .line 241
    .line 242
    .line 243
    move-result-object p0

    .line 244
    move-object v1, p0

    .line 245
    check-cast v1, Landroid/os/Vibrator;

    .line 246
    .line 247
    return-object v1

    .line 248
    :pswitch_5
    iget-object p0, p0, Lkrq;->a:Ljava/lang/Object;

    .line 249
    .line 250
    check-cast p0, Landroid/content/Context;

    .line 251
    .line 252
    const-string v0, "audio"

    .line 253
    .line 254
    invoke-virtual {p0, v0}, Landroid/content/Context;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    .line 255
    .line 256
    .line 257
    move-result-object p0

    .line 258
    move-object v1, p0

    .line 259
    check-cast v1, Landroid/media/AudioManager;

    .line 260
    .line 261
    return-object v1

    .line 262
    :pswitch_6
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 263
    .line 264
    if-lt v0, v2, :cond_7

    .line 265
    .line 266
    iget-object p0, p0, Lkrq;->a:Ljava/lang/Object;

    .line 267
    .line 268
    new-instance v0, Landroid/content/Intent;

    .line 269
    .line 270
    const-string v2, "android.settings.KEYBOARD_VIBRATION_SETTINGS"

    .line 271
    .line 272
    invoke-direct {v0, v2}, Landroid/content/Intent;-><init>(Ljava/lang/String;)V

    .line 273
    .line 274
    .line 275
    const-string v2, "com.android.settings"

    .line 276
    .line 277
    invoke-virtual {v0, v2}, Landroid/content/Intent;->setPackage(Ljava/lang/String;)Landroid/content/Intent;

    .line 278
    .line 279
    .line 280
    check-cast p0, Landroid/content/Context;

    .line 281
    .line 282
    invoke-virtual {p0}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 283
    .line 284
    .line 285
    move-result-object p0

    .line 286
    invoke-virtual {p0}, Landroid/content/Context;->getPackageManager()Landroid/content/pm/PackageManager;

    .line 287
    .line 288
    .line 289
    move-result-object p0

    .line 290
    const/high16 v2, 0x10000

    .line 291
    .line 292
    invoke-virtual {p0, v0, v2}, Landroid/content/pm/PackageManager;->resolveActivity(Landroid/content/Intent;I)Landroid/content/pm/ResolveInfo;

    .line 293
    .line 294
    .line 295
    move-result-object p0

    .line 296
    if-eqz p0, :cond_7

    .line 297
    .line 298
    const/high16 p0, 0x10000000

    .line 299
    .line 300
    invoke-virtual {v0, p0}, Landroid/content/Intent;->addFlags(I)Landroid/content/Intent;

    .line 301
    .line 302
    .line 303
    move-result-object v1

    .line 304
    return-object v1

    .line 305
    :pswitch_7
    iget-object v1, p0, Lkrq;->a:Ljava/lang/Object;

    .line 306
    .line 307
    return-object v1

    .line 308
    :pswitch_8
    iget-object p0, p0, Lkrq;->a:Ljava/lang/Object;

    .line 309
    .line 310
    check-cast p0, Lpqz;

    .line 311
    .line 312
    invoke-virtual {p0}, Lpqz;->iP()I

    .line 313
    .line 314
    .line 315
    move-result v0

    .line 316
    invoke-virtual {p0}, Lpqz;->iS()I

    .line 317
    .line 318
    .line 319
    move-result p0

    .line 320
    add-int/2addr v0, p0

    .line 321
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 322
    .line 323
    .line 324
    move-result-object v1

    .line 325
    return-object v1

    .line 326
    :pswitch_9
    iget-object p0, p0, Lkrq;->a:Ljava/lang/Object;

    .line 327
    .line 328
    check-cast p0, Lpux;

    .line 329
    .line 330
    invoke-virtual {p0}, Lpux;->ak()Lptl;

    .line 331
    .line 332
    .line 333
    move-result-object p0

    .line 334
    invoke-virtual {p0}, Lptl;->a()F

    .line 335
    .line 336
    .line 337
    move-result p0

    .line 338
    invoke-static {p0}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 339
    .line 340
    .line 341
    move-result-object v1

    .line 342
    return-object v1

    .line 343
    :pswitch_a
    iget-object p0, p0, Lkrq;->a:Ljava/lang/Object;

    .line 344
    .line 345
    check-cast p0, Lpux;

    .line 346
    .line 347
    invoke-virtual {p0}, Lpux;->ak()Lptl;

    .line 348
    .line 349
    .line 350
    move-result-object p0

    .line 351
    invoke-virtual {p0}, Lptl;->u()Landroid/graphics/Rect;

    .line 352
    .line 353
    .line 354
    move-result-object v1

    .line 355
    return-object v1

    .line 356
    :pswitch_b
    iget-object p0, p0, Lkrq;->a:Ljava/lang/Object;

    .line 357
    .line 358
    check-cast p0, Lpux;

    .line 359
    .line 360
    invoke-virtual {p0}, Lpux;->ak()Lptl;

    .line 361
    .line 362
    .line 363
    move-result-object p0

    .line 364
    invoke-virtual {p0}, Lptl;->w()Landroid/graphics/Rect;

    .line 365
    .line 366
    .line 367
    move-result-object v1

    .line 368
    return-object v1

    .line 369
    :pswitch_c
    iget-object p0, p0, Lkrq;->a:Ljava/lang/Object;

    .line 370
    .line 371
    check-cast p0, Lpux;

    .line 372
    .line 373
    invoke-virtual {p0}, Lpux;->ak()Lptl;

    .line 374
    .line 375
    .line 376
    move-result-object p0

    .line 377
    invoke-virtual {p0}, Lptl;->v()Landroid/graphics/Rect;

    .line 378
    .line 379
    .line 380
    move-result-object v1

    .line 381
    return-object v1

    .line 382
    :pswitch_d
    iget-object p0, p0, Lkrq;->a:Ljava/lang/Object;

    .line 383
    .line 384
    move-object v0, p0

    .line 385
    check-cast v0, Lpuj;

    .line 386
    .line 387
    iget-boolean v0, v0, Lpuj;->z:Z

    .line 388
    .line 389
    if-eqz v0, :cond_4

    .line 390
    .line 391
    check-cast p0, Lpux;

    .line 392
    .line 393
    invoke-virtual {p0}, Lpux;->ak()Lptl;

    .line 394
    .line 395
    .line 396
    move-result-object p0

    .line 397
    invoke-virtual {p0}, Lptl;->l()I

    .line 398
    .line 399
    .line 400
    move-result p0

    .line 401
    goto :goto_1

    .line 402
    :cond_4
    check-cast p0, Lpux;

    .line 403
    .line 404
    invoke-virtual {p0}, Lpux;->ak()Lptl;

    .line 405
    .line 406
    .line 407
    move-result-object p0

    .line 408
    invoke-virtual {p0}, Lptl;->h()I

    .line 409
    .line 410
    .line 411
    move-result p0

    .line 412
    :goto_1
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 413
    .line 414
    .line 415
    move-result-object v1

    .line 416
    goto :goto_4

    .line 417
    :pswitch_e
    iget-object p0, p0, Lkrq;->a:Ljava/lang/Object;

    .line 418
    .line 419
    move-object v0, p0

    .line 420
    check-cast v0, Lpuj;

    .line 421
    .line 422
    iget-boolean v0, v0, Lpuj;->z:Z

    .line 423
    .line 424
    if-eqz v0, :cond_5

    .line 425
    .line 426
    const/4 p0, 0x0

    .line 427
    goto :goto_2

    .line 428
    :cond_5
    move-object v0, p0

    .line 429
    check-cast v0, Lpux;

    .line 430
    .line 431
    invoke-virtual {v0}, Lpux;->ak()Lptl;

    .line 432
    .line 433
    .line 434
    move-result-object v1

    .line 435
    invoke-virtual {v1}, Lptl;->i()I

    .line 436
    .line 437
    .line 438
    move-result v1

    .line 439
    invoke-virtual {v0}, Lpux;->aj()I

    .line 440
    .line 441
    .line 442
    move-result v0

    .line 443
    add-int/2addr v1, v0

    .line 444
    check-cast p0, Lpqz;

    .line 445
    .line 446
    invoke-virtual {p0, v1}, Lpqz;->iO(I)I

    .line 447
    .line 448
    .line 449
    move-result p0

    .line 450
    :goto_2
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 451
    .line 452
    .line 453
    move-result-object v1

    .line 454
    goto :goto_4

    .line 455
    :pswitch_f
    iget-object p0, p0, Lkrq;->a:Ljava/lang/Object;

    .line 456
    .line 457
    new-instance v1, Landroid/graphics/Canvas;

    .line 458
    .line 459
    check-cast p0, Lohx;

    .line 460
    .line 461
    iget-object p0, p0, Lohx;->b:Lwsj;

    .line 462
    .line 463
    invoke-interface {p0}, Lwsj;->get()Ljava/lang/Object;

    .line 464
    .line 465
    .line 466
    move-result-object p0

    .line 467
    check-cast p0, Landroid/graphics/Bitmap;

    .line 468
    .line 469
    invoke-direct {v1, p0}, Landroid/graphics/Canvas;-><init>(Landroid/graphics/Bitmap;)V

    .line 470
    .line 471
    .line 472
    goto :goto_4

    .line 473
    :pswitch_10
    sget-object v0, Lodb;->a:Lxhg;

    .line 474
    .line 475
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 476
    .line 477
    if-lt v0, v2, :cond_7

    .line 478
    .line 479
    iget-object p0, p0, Lkrq;->a:Ljava/lang/Object;

    .line 480
    .line 481
    check-cast p0, Landroid/content/Context;

    .line 482
    .line 483
    const-string v0, "locale"

    .line 484
    .line 485
    invoke-virtual {p0, v0}, Landroid/content/Context;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    .line 486
    .line 487
    .line 488
    move-result-object p0

    .line 489
    invoke-static {p0}, Lan$$ExternalSyntheticApiModelOutline0;->m(Ljava/lang/Object;)Landroid/app/LocaleManager;

    .line 490
    .line 491
    .line 492
    move-result-object v1

    .line 493
    goto :goto_4

    .line 494
    :pswitch_11
    sget-object v0, Lniy;->a:Lnik;

    .line 495
    .line 496
    new-instance v1, Lniw;

    .line 497
    .line 498
    invoke-static {}, Lskm;->e()Ljava/lang/String;

    .line 499
    .line 500
    .line 501
    move-result-object v0

    .line 502
    sget-object v2, Lskm;->c:Lnik;

    .line 503
    .line 504
    new-instance v3, Lrsd;

    .line 505
    .line 506
    iget-object p0, p0, Lkrq;->a:Ljava/lang/Object;

    .line 507
    .line 508
    const/4 v4, 0x5

    .line 509
    invoke-direct {v3, p0, v4}, Lrsd;-><init>(Ljava/lang/Object;I)V

    .line 510
    .line 511
    .line 512
    invoke-virtual {v2, v3}, Lnik;->a(Lwsj;)Ljava/lang/Object;

    .line 513
    .line 514
    .line 515
    move-result-object p0

    .line 516
    check-cast p0, Landroid/content/pm/PackageInfo;

    .line 517
    .line 518
    if-eqz p0, :cond_6

    .line 519
    .line 520
    iget p0, p0, Landroid/content/pm/PackageInfo;->versionCode:I

    .line 521
    .line 522
    goto :goto_3

    .line 523
    :cond_6
    const/4 p0, 0x1

    .line 524
    :goto_3
    int-to-long v2, p0

    .line 525
    invoke-direct {v1, v0, v2, v3}, Lniw;-><init>(Ljava/lang/String;J)V

    .line 526
    .line 527
    .line 528
    goto :goto_4

    .line 529
    :pswitch_12
    iget-object p0, p0, Lkrq;->a:Ljava/lang/Object;

    .line 530
    .line 531
    check-cast p0, Liqo;

    .line 532
    .line 533
    iget-object v1, p0, Liqo;->l:Lipm;

    .line 534
    .line 535
    goto :goto_4

    .line 536
    :pswitch_13
    iget-object p0, p0, Lkrq;->a:Ljava/lang/Object;

    .line 537
    .line 538
    check-cast p0, Lkrr;

    .line 539
    .line 540
    iget-object v1, p0, Lkrr;->h:Lqhw;

    .line 541
    .line 542
    :cond_7
    :goto_4
    return-object v1

    .line 543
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
