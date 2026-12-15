.class public final synthetic Ltfh;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Ltfh;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Ltfh;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final run()V
    .locals 14

    .line 1
    iget v0, p0, Ltfh;->$cid:I

    .line 2
    .line 3
    const/16 v1, 0x10

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    const/4 v3, 0x0

    .line 7
    const/4 v4, 0x1

    .line 8
    packed-switch v0, :pswitch_data_0

    .line 9
    .line 10
    .line 11
    iget-object p0, p0, Ltfh;->a:Ljava/lang/Object;

    .line 12
    .line 13
    move-object v0, p0

    .line 14
    check-cast v0, Lufs;

    .line 15
    .line 16
    iget-object v0, v0, Lufs;->b:Ljava/lang/Object;

    .line 17
    .line 18
    monitor-enter v0

    .line 19
    goto/16 :goto_1

    .line 20
    .line 21
    :pswitch_0
    iget-object p0, p0, Ltfh;->a:Ljava/lang/Object;

    .line 22
    .line 23
    check-cast p0, Ludz;

    .line 24
    .line 25
    iget-object v0, p0, Ludz;->c:Ljava/io/OutputStream;

    .line 26
    .line 27
    invoke-static {v0}, Ludz;->d(Ljava/io/OutputStream;)V

    .line 28
    .line 29
    .line 30
    iget-object p0, p0, Ludz;->b:Lacsc;

    .line 31
    .line 32
    invoke-interface {p0}, Lacsc;->a()V

    .line 33
    .line 34
    .line 35
    sget-object p0, Ludz;->a:Lxhg;

    .line 36
    .line 37
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 38
    .line 39
    .line 40
    move-result-object p0

    .line 41
    check-cast p0, Lxhd;

    .line 42
    .line 43
    const-string v0, "com/google/android/libraries/mdi/privatearatea/PrivateInferenceRequestObserverImpl"

    .line 44
    .line 45
    const-string v1, "onCompleted"

    .line 46
    .line 47
    const/16 v2, 0x5a

    .line 48
    .line 49
    const-string v3, "PrivateInferenceRequestObserverImpl.java"

    .line 50
    .line 51
    invoke-interface {p0, v0, v1, v2, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 52
    .line 53
    .line 54
    move-result-object p0

    .line 55
    check-cast p0, Lxhd;

    .line 56
    .line 57
    const-string v0, "client onCompleted."

    .line 58
    .line 59
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 60
    .line 61
    .line 62
    return-void

    .line 63
    :pswitch_1
    iget-object p0, p0, Ltfh;->a:Ljava/lang/Object;

    .line 64
    .line 65
    check-cast p0, Ltvy;

    .line 66
    .line 67
    invoke-virtual {p0}, Ltvy;->d()V

    .line 68
    .line 69
    .line 70
    const/4 v0, 0x0

    .line 71
    iput v0, p0, Ltvy;->d:F

    .line 72
    .line 73
    iget v0, p0, Ltvy;->c:F

    .line 74
    .line 75
    const/high16 v1, 0x43580000    # 216.0f

    .line 76
    .line 77
    add-float/2addr v0, v1

    .line 78
    const/high16 v1, 0x43b40000    # 360.0f

    .line 79
    .line 80
    rem-float/2addr v0, v1

    .line 81
    iput v0, p0, Ltvy;->c:F

    .line 82
    .line 83
    invoke-virtual {p0}, Ltvy;->b()I

    .line 84
    .line 85
    .line 86
    move-result v0

    .line 87
    iput v0, p0, Ltvy;->e:I

    .line 88
    .line 89
    iget-object v1, p0, Ltvy;->g:[I

    .line 90
    .line 91
    aget v0, v1, v0

    .line 92
    .line 93
    iput v0, p0, Ltvy;->f:I

    .line 94
    .line 95
    invoke-virtual {p0}, Ltvy;->b()I

    .line 96
    .line 97
    .line 98
    move-result v2

    .line 99
    aget v1, v1, v2

    .line 100
    .line 101
    filled-new-array {v0, v1}, [I

    .line 102
    .line 103
    .line 104
    move-result-object v0

    .line 105
    iget-object p0, p0, Ltvy;->b:Landroid/animation/ValueAnimator;

    .line 106
    .line 107
    invoke-virtual {p0, v0}, Landroid/animation/ValueAnimator;->setIntValues([I)V

    .line 108
    .line 109
    .line 110
    return-void

    .line 111
    :pswitch_2
    iget-object p0, p0, Ltfh;->a:Ljava/lang/Object;

    .line 112
    .line 113
    check-cast p0, Ltqv;

    .line 114
    .line 115
    iput-boolean v3, p0, Ltqv;->c:Z

    .line 116
    .line 117
    return-void

    .line 118
    :pswitch_3
    iget-object p0, p0, Ltfh;->a:Ljava/lang/Object;

    .line 119
    .line 120
    check-cast p0, Landroid/view/View;

    .line 121
    .line 122
    invoke-virtual {p0}, Landroid/view/View;->requestLayout()V

    .line 123
    .line 124
    .line 125
    return-void

    .line 126
    :pswitch_4
    iget-object p0, p0, Ltfh;->a:Ljava/lang/Object;

    .line 127
    .line 128
    new-instance v0, Ljava/io/File;

    .line 129
    .line 130
    move-object v5, p0

    .line 131
    check-cast v5, Landroid/content/Context;

    .line 132
    .line 133
    invoke-virtual {v5}, Landroid/content/Context;->getCacheDir()Ljava/io/File;

    .line 134
    .line 135
    .line 136
    move-result-object v6

    .line 137
    const-string v7, "dictation-debug"

    .line 138
    .line 139
    invoke-direct {v0, v6, v7}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 140
    .line 141
    .line 142
    new-instance v6, Lnhd;

    .line 143
    .line 144
    const/4 v7, 0x5

    .line 145
    invoke-direct {v6, v7}, Lnhd;-><init>(I)V

    .line 146
    .line 147
    .line 148
    invoke-virtual {v0, v6}, Ljava/io/File;->listFiles(Ljava/io/FileFilter;)[Ljava/io/File;

    .line 149
    .line 150
    .line 151
    move-result-object v0

    .line 152
    if-eqz v0, :cond_1

    .line 153
    .line 154
    array-length v6, v0

    .line 155
    if-eqz v6, :cond_1

    .line 156
    .line 157
    aget-object v2, v0, v3

    .line 158
    .line 159
    invoke-static {v0}, Lacsp;->l([Ljava/lang/Object;)I

    .line 160
    .line 161
    .line 162
    move-result v6

    .line 163
    if-eqz v6, :cond_1

    .line 164
    .line 165
    invoke-virtual {v2}, Ljava/io/File;->lastModified()J

    .line 166
    .line 167
    .line 168
    move-result-wide v7

    .line 169
    if-lez v6, :cond_1

    .line 170
    .line 171
    move v9, v4

    .line 172
    :goto_0
    aget-object v10, v0, v9

    .line 173
    .line 174
    invoke-virtual {v10}, Ljava/io/File;->lastModified()J

    .line 175
    .line 176
    .line 177
    move-result-wide v11

    .line 178
    cmp-long v13, v7, v11

    .line 179
    .line 180
    if-gez v13, :cond_0

    .line 181
    .line 182
    move-object v2, v10

    .line 183
    move-wide v7, v11

    .line 184
    :cond_0
    if-eq v9, v6, :cond_1

    .line 185
    .line 186
    add-int/lit8 v9, v9, 0x1

    .line 187
    .line 188
    goto :goto_0

    .line 189
    :cond_1
    if-eqz v2, :cond_3

    .line 190
    .line 191
    invoke-virtual {v2}, Ljava/io/File;->exists()Z

    .line 192
    .line 193
    .line 194
    move-result v0

    .line 195
    if-eqz v0, :cond_3

    .line 196
    .line 197
    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    .line 198
    .line 199
    .line 200
    move-result-wide v6

    .line 201
    invoke-virtual {v2}, Ljava/io/File;->lastModified()J

    .line 202
    .line 203
    .line 204
    move-result-wide v8

    .line 205
    sub-long/2addr v6, v8

    .line 206
    const-wide/32 v8, 0x5265c00

    .line 207
    .line 208
    .line 209
    cmp-long v0, v6, v8

    .line 210
    .line 211
    if-lez v0, :cond_2

    .line 212
    .line 213
    move v3, v4

    .line 214
    :cond_2
    :try_start_0
    move-object v0, p0

    .line 215
    check-cast v0, Landroid/content/Context;

    .line 216
    .line 217
    invoke-virtual {v0}, Landroid/content/Context;->getPackageName()Ljava/lang/String;

    .line 218
    .line 219
    .line 220
    move-result-object v0

    .line 221
    new-instance v6, Ljava/lang/StringBuilder;

    .line 222
    .line 223
    invoke-direct {v6}, Ljava/lang/StringBuilder;-><init>()V

    .line 224
    .line 225
    .line 226
    invoke-virtual {v6, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 227
    .line 228
    .line 229
    const-string v0, ".fileprovider"

    .line 230
    .line 231
    invoke-virtual {v6, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 232
    .line 233
    .line 234
    invoke-virtual {v6}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 235
    .line 236
    .line 237
    move-result-object v0

    .line 238
    move-object v6, p0

    .line 239
    check-cast v6, Landroid/content/Context;

    .line 240
    .line 241
    invoke-static {v6, v0, v2}, Lcom/google/android/libraries/inputmethod/fileprovider/CrashResistantFileProvider;->a(Landroid/content/Context;Ljava/lang/String;Ljava/io/File;)Landroid/net/Uri;

    .line 242
    .line 243
    .line 244
    move-result-object p0
    :try_end_0
    .catch Ljava/lang/IllegalArgumentException; {:try_start_0 .. :try_end_0} :catch_0

    .line 245
    new-instance v0, Landroid/content/Intent;

    .line 246
    .line 247
    const-string v6, "android.intent.action.SEND"

    .line 248
    .line 249
    invoke-direct {v0, v6}, Landroid/content/Intent;-><init>(Ljava/lang/String;)V

    .line 250
    .line 251
    .line 252
    invoke-static {v2}, Lsld;->e(Ljava/io/File;)Ljava/lang/String;

    .line 253
    .line 254
    .line 255
    move-result-object v2

    .line 256
    invoke-virtual {v0, v2}, Landroid/content/Intent;->setType(Ljava/lang/String;)Landroid/content/Intent;

    .line 257
    .line 258
    .line 259
    const-string v2, "android.intent.extra.STREAM"

    .line 260
    .line 261
    invoke-virtual {v0, v2, p0}, Landroid/content/Intent;->putExtra(Ljava/lang/String;Landroid/os/Parcelable;)Landroid/content/Intent;

    .line 262
    .line 263
    .line 264
    invoke-virtual {v0, v4}, Landroid/content/Intent;->addFlags(I)Landroid/content/Intent;

    .line 265
    .line 266
    .line 267
    const-string p0, "Share Dictation Debug Audio"

    .line 268
    .line 269
    invoke-static {v0, p0}, Landroid/content/Intent;->createChooser(Landroid/content/Intent;Ljava/lang/CharSequence;)Landroid/content/Intent;

    .line 270
    .line 271
    .line 272
    move-result-object p0

    .line 273
    const/high16 v0, 0x10000000

    .line 274
    .line 275
    invoke-virtual {p0, v0}, Landroid/content/Intent;->addFlags(I)Landroid/content/Intent;

    .line 276
    .line 277
    .line 278
    sget-object v0, Lnqi;->b:Lnqi;

    .line 279
    .line 280
    new-instance v2, Lfjf;

    .line 281
    .line 282
    invoke-direct {v2, v3, v5, p0, v1}, Lfjf;-><init>(ZLandroid/content/Context;Landroid/content/Intent;I)V

    .line 283
    .line 284
    .line 285
    invoke-interface {v0, v2}, Lycf;->execute(Ljava/lang/Runnable;)V

    .line 286
    .line 287
    .line 288
    return-void

    .line 289
    :catch_0
    move-exception v0

    .line 290
    sget-object v1, Ltli;->a:Lxhg;

    .line 291
    .line 292
    invoke-virtual {v1}, Lxgw;->d()Lxhu;

    .line 293
    .line 294
    .line 295
    move-result-object v1

    .line 296
    check-cast v1, Lxhd;

    .line 297
    .line 298
    invoke-interface {v1, v0}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 299
    .line 300
    .line 301
    move-result-object v0

    .line 302
    const-string v1, "com/google/android/libraries/inputmethod/voice/utils/DictationDebugAudioDumper$Companion"

    .line 303
    .line 304
    const-string v2, "shareDebugAudio$<anonymous>"

    .line 305
    .line 306
    const/16 v3, 0x237

    .line 307
    .line 308
    const-string v4, "DictationDebugAudioDumper.kt"

    .line 309
    .line 310
    invoke-interface {v0, v1, v2, v3, v4}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 311
    .line 312
    .line 313
    move-result-object v0

    .line 314
    check-cast v0, Lxhd;

    .line 315
    .line 316
    const-string v1, "Failed to share audio file: FileProvider not configured properly"

    .line 317
    .line 318
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 319
    .line 320
    .line 321
    sget-object v0, Lnqi;->b:Lnqi;

    .line 322
    .line 323
    new-instance v1, Ltfh;

    .line 324
    .line 325
    const/16 v2, 0xe

    .line 326
    .line 327
    invoke-direct {v1, p0, v2}, Ltfh;-><init>(Ljava/lang/Object;I)V

    .line 328
    .line 329
    .line 330
    invoke-interface {v0, v1}, Lycf;->execute(Ljava/lang/Runnable;)V

    .line 331
    .line 332
    .line 333
    return-void

    .line 334
    :cond_3
    sget-object v0, Lnqi;->b:Lnqi;

    .line 335
    .line 336
    new-instance v1, Ltfh;

    .line 337
    .line 338
    const/16 v2, 0xd

    .line 339
    .line 340
    invoke-direct {v1, p0, v2}, Ltfh;-><init>(Ljava/lang/Object;I)V

    .line 341
    .line 342
    .line 343
    invoke-interface {v0, v1}, Lycf;->execute(Ljava/lang/Runnable;)V

    .line 344
    .line 345
    .line 346
    return-void

    .line 347
    :pswitch_5
    iget-object p0, p0, Ltfh;->a:Ljava/lang/Object;

    .line 348
    .line 349
    check-cast p0, Landroid/content/Context;

    .line 350
    .line 351
    const-string v0, "Failed to share debug audio."

    .line 352
    .line 353
    invoke-static {p0, v3, v0, v4}, Lnrp;->ak(Landroid/content/Context;ILjava/lang/CharSequence;Z)V

    .line 354
    .line 355
    .line 356
    return-void

    .line 357
    :pswitch_6
    iget-object p0, p0, Ltfh;->a:Ljava/lang/Object;

    .line 358
    .line 359
    check-cast p0, Landroid/content/Context;

    .line 360
    .line 361
    const-string v0, "No debug audio file found."

    .line 362
    .line 363
    invoke-static {p0, v3, v0, v4}, Lnrp;->ak(Landroid/content/Context;ILjava/lang/CharSequence;Z)V

    .line 364
    .line 365
    .line 366
    return-void

    .line 367
    :pswitch_7
    sget-object v0, Ltli;->a:Lxhg;

    .line 368
    .line 369
    iget-object p0, p0, Ltfh;->a:Ljava/lang/Object;

    .line 370
    .line 371
    check-cast p0, Landroid/content/Context;

    .line 372
    .line 373
    invoke-static {p0}, Lswn;->f(Landroid/content/Context;)V

    .line 374
    .line 375
    .line 376
    return-void

    .line 377
    :pswitch_8
    iget-object p0, p0, Ltfh;->a:Ljava/lang/Object;

    .line 378
    .line 379
    check-cast p0, Ltli;

    .line 380
    .line 381
    iget-object p0, p0, Ltli;->i:Landroid/content/Context;

    .line 382
    .line 383
    const-string v0, "Insufficient disk space."

    .line 384
    .line 385
    invoke-static {p0, v3, v0, v4}, Lnrp;->ak(Landroid/content/Context;ILjava/lang/CharSequence;Z)V

    .line 386
    .line 387
    .line 388
    return-void

    .line 389
    :pswitch_9
    iget-object p0, p0, Ltfh;->a:Ljava/lang/Object;

    .line 390
    .line 391
    sget-object v0, Ltil;->a:Lxhg;

    .line 392
    .line 393
    check-cast p0, Ltii;

    .line 394
    .line 395
    iget-boolean v0, p0, Ltii;->g:Z

    .line 396
    .line 397
    const-string v1, "SbgAsrRunner.java"

    .line 398
    .line 399
    if-eqz v0, :cond_5

    .line 400
    .line 401
    iget-boolean v0, p0, Ltii;->d:Z

    .line 402
    .line 403
    if-nez v0, :cond_5

    .line 404
    .line 405
    iget-boolean v0, p0, Ltii;->e:Z

    .line 406
    .line 407
    if-nez v0, :cond_5

    .line 408
    .line 409
    iget-boolean v0, p0, Ltii;->h:Z

    .line 410
    .line 411
    if-eqz v0, :cond_4

    .line 412
    .line 413
    sget-object p0, Ltil;->a:Lxhg;

    .line 414
    .line 415
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 416
    .line 417
    .line 418
    move-result-object p0

    .line 419
    check-cast p0, Lxhd;

    .line 420
    .line 421
    const-string v0, "com/google/android/libraries/inputmethod/voice/smartdictation/service/sbg/SbgAsrRunner"

    .line 422
    .line 423
    const-string v2, "handleRecognizerReady"

    .line 424
    .line 425
    const/16 v3, 0x49a

    .line 426
    .line 427
    invoke-interface {p0, v0, v2, v3, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 428
    .line 429
    .line 430
    move-result-object p0

    .line 431
    check-cast p0, Lxhd;

    .line 432
    .line 433
    const-string v0, "Ignoring duplicate STATUS_RECOGNIZER_READY [SD]"

    .line 434
    .line 435
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 436
    .line 437
    .line 438
    return-void

    .line 439
    :cond_4
    iput-boolean v4, p0, Ltii;->h:Z

    .line 440
    .line 441
    iget-boolean v0, p0, Ltii;->b:Z

    .line 442
    .line 443
    if-eqz v0, :cond_12

    .line 444
    .line 445
    const-string v0, "STATUS_RECOGNIZER_READY"

    .line 446
    .line 447
    invoke-static {p0, v0}, Ltil;->c(Ltii;Ljava/lang/String;)V

    .line 448
    .line 449
    .line 450
    return-void

    .line 451
    :cond_5
    sget-object v0, Ltil;->a:Lxhg;

    .line 452
    .line 453
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 454
    .line 455
    .line 456
    move-result-object v0

    .line 457
    check-cast v0, Lxhd;

    .line 458
    .line 459
    const-string v2, "com/google/android/libraries/inputmethod/voice/smartdictation/service/sbg/SbgAsrRunner"

    .line 460
    .line 461
    const-string v5, "handleRecognizerReady"

    .line 462
    .line 463
    const/16 v6, 0x494

    .line 464
    .line 465
    invoke-interface {v0, v2, v5, v6, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 466
    .line 467
    .line 468
    move-result-object v0

    .line 469
    check-cast v0, Lxhd;

    .line 470
    .line 471
    iget-boolean v1, p0, Ltii;->g:Z

    .line 472
    .line 473
    iget-boolean v2, p0, Ltii;->d:Z

    .line 474
    .line 475
    if-nez v2, :cond_6

    .line 476
    .line 477
    iget-boolean p0, p0, Ltii;->e:Z

    .line 478
    .line 479
    if-eqz p0, :cond_7

    .line 480
    .line 481
    :cond_6
    move v3, v4

    .line 482
    :cond_7
    const-string p0, "Ignoring STATUS_RECOGNIZER_READY, audio ready: %b, stopped or ended: %b [SD]"

    .line 483
    .line 484
    invoke-interface {v0, p0, v1, v3}, Lxhd;->N(Ljava/lang/String;ZZ)V

    .line 485
    .line 486
    .line 487
    return-void

    .line 488
    :pswitch_a
    sget-object v0, Ltil;->a:Lxhg;

    .line 489
    .line 490
    iget-object p0, p0, Ltfh;->a:Ljava/lang/Object;

    .line 491
    .line 492
    check-cast p0, Ltii;

    .line 493
    .line 494
    iget-boolean v0, p0, Ltii;->d:Z

    .line 495
    .line 496
    if-nez v0, :cond_8

    .line 497
    .line 498
    iget-boolean v0, p0, Ltii;->e:Z

    .line 499
    .line 500
    if-nez v0, :cond_8

    .line 501
    .line 502
    iput-boolean v4, p0, Ltii;->g:Z

    .line 503
    .line 504
    iget-object v0, p0, Ltii;->m:Lacjv;

    .line 505
    .line 506
    iget-boolean p0, p0, Ltii;->b:Z

    .line 507
    .line 508
    if-eqz p0, :cond_12

    .line 509
    .line 510
    if-eqz v0, :cond_12

    .line 511
    .line 512
    new-instance p0, Lsbh;

    .line 513
    .line 514
    invoke-direct {p0, v0, v1}, Lsbh;-><init>(Ljava/lang/Object;I)V

    .line 515
    .line 516
    .line 517
    iget-object v0, v0, Lacjv;->a:Ljava/lang/Object;

    .line 518
    .line 519
    check-cast v0, Ltfk;

    .line 520
    .line 521
    iget-object v0, v0, Ltfk;->p:Ljava/util/concurrent/Executor;

    .line 522
    .line 523
    invoke-interface {v0, p0}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 524
    .line 525
    .line 526
    return-void

    .line 527
    :cond_8
    sget-object p0, Ltil;->a:Lxhg;

    .line 528
    .line 529
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 530
    .line 531
    .line 532
    move-result-object p0

    .line 533
    check-cast p0, Lxhd;

    .line 534
    .line 535
    const-string v0, "com/google/android/libraries/inputmethod/voice/smartdictation/service/sbg/SbgAsrRunner"

    .line 536
    .line 537
    const-string v1, "handleAudioReady"

    .line 538
    .line 539
    const/16 v2, 0x47f

    .line 540
    .line 541
    const-string v3, "SbgAsrRunner.java"

    .line 542
    .line 543
    invoke-interface {p0, v0, v1, v2, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 544
    .line 545
    .line 546
    move-result-object p0

    .line 547
    check-cast p0, Lxhd;

    .line 548
    .line 549
    const-string v0, "Ignoring STATUS_READY of a stopped or ended session [SD]"

    .line 550
    .line 551
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 552
    .line 553
    .line 554
    return-void

    .line 555
    :pswitch_b
    iget-object p0, p0, Ltfh;->a:Ljava/lang/Object;

    .line 556
    .line 557
    sget-object v0, Ltil;->a:Lxhg;

    .line 558
    .line 559
    check-cast p0, Ltii;

    .line 560
    .line 561
    iget-boolean v0, p0, Ltii;->g:Z

    .line 562
    .line 563
    if-eqz v0, :cond_12

    .line 564
    .line 565
    iget-boolean v0, p0, Ltii;->h:Z

    .line 566
    .line 567
    if-nez v0, :cond_12

    .line 568
    .line 569
    iget-boolean v0, p0, Ltii;->d:Z

    .line 570
    .line 571
    if-nez v0, :cond_12

    .line 572
    .line 573
    iget-boolean v0, p0, Ltii;->e:Z

    .line 574
    .line 575
    if-nez v0, :cond_12

    .line 576
    .line 577
    iget-object v0, p0, Ltii;->f:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 578
    .line 579
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 580
    .line 581
    .line 582
    move-result v0

    .line 583
    if-nez v0, :cond_12

    .line 584
    .line 585
    sget-object v0, Ltil;->a:Lxhg;

    .line 586
    .line 587
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 588
    .line 589
    .line 590
    move-result-object v0

    .line 591
    check-cast v0, Lxhd;

    .line 592
    .line 593
    const-string v1, "com/google/android/libraries/inputmethod/voice/smartdictation/service/sbg/SbgAsrRunner"

    .line 594
    .line 595
    const-string v2, "maybeHandleRecognitionBeforeRecognizerReady"

    .line 596
    .line 597
    const/16 v3, 0x4b8

    .line 598
    .line 599
    const-string v4, "SbgAsrRunner.java"

    .line 600
    .line 601
    invoke-interface {v0, v1, v2, v3, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 602
    .line 603
    .line 604
    move-result-object v0

    .line 605
    check-cast v0, Lxhd;

    .line 606
    .line 607
    iget-wide v1, p0, Ltii;->a:J

    .line 608
    .line 609
    const-string v3, "Received recognition before STATUS_RECOGNIZER_READY, SRSG version code: %d [SD]"

    .line 610
    .line 611
    invoke-interface {v0, v3, v1, v2}, Lxhd;->v(Ljava/lang/String;J)V

    .line 612
    .line 613
    .line 614
    const-string v0, "recognition before STATUS_RECOGNIZER_READY"

    .line 615
    .line 616
    invoke-static {p0, v0}, Ltil;->c(Ltii;Ljava/lang/String;)V

    .line 617
    .line 618
    .line 619
    return-void

    .line 620
    :pswitch_c
    iget-object p0, p0, Ltfh;->a:Ljava/lang/Object;

    .line 621
    .line 622
    move-object v0, p0

    .line 623
    check-cast v0, Lacjv;

    .line 624
    .line 625
    iget-object v0, v0, Lacjv;->a:Ljava/lang/Object;

    .line 626
    .line 627
    check-cast v0, Ltfk;

    .line 628
    .line 629
    iget-object v0, v0, Ltfk;->p:Ljava/util/concurrent/Executor;

    .line 630
    .line 631
    new-instance v1, Ltfh;

    .line 632
    .line 633
    invoke-direct {v1, p0, v4}, Ltfh;-><init>(Ljava/lang/Object;I)V

    .line 634
    .line 635
    .line 636
    invoke-interface {v0, v1}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 637
    .line 638
    .line 639
    return-void

    .line 640
    :pswitch_d
    sget-object v0, Lthz;->a:Lxhg;

    .line 641
    .line 642
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 643
    .line 644
    .line 645
    move-result-object v0

    .line 646
    check-cast v0, Lxhd;

    .line 647
    .line 648
    const-string v1, "com/google/android/libraries/inputmethod/voice/smartdictation/service/sbg/SbgAsrClient"

    .line 649
    .line 650
    const-string v2, "start"

    .line 651
    .line 652
    const/16 v4, 0x63

    .line 653
    .line 654
    const-string v5, "SbgAsrClient.java"

    .line 655
    .line 656
    invoke-interface {v0, v1, v2, v4, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 657
    .line 658
    .line 659
    move-result-object v0

    .line 660
    check-cast v0, Lxhd;

    .line 661
    .line 662
    iget-object p0, p0, Ltfh;->a:Ljava/lang/Object;

    .line 663
    .line 664
    check-cast p0, Lthz;

    .line 665
    .line 666
    const-string v1, "#start with SbgAsr, id = %s [SD]"

    .line 667
    .line 668
    iget-object v2, p0, Lthz;->d:Ljava/lang/String;

    .line 669
    .line 670
    invoke-interface {v0, v1, v2}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 671
    .line 672
    .line 673
    iget-object v0, p0, Lthz;->b:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 674
    .line 675
    invoke-virtual {v0, v3}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 676
    .line 677
    .line 678
    iget-boolean v0, p0, Lthz;->i:Z

    .line 679
    .line 680
    if-eqz v0, :cond_9

    .line 681
    .line 682
    iget-object v0, p0, Lthz;->g:Ltip;

    .line 683
    .line 684
    iget-object v1, p0, Lthz;->c:Ltic;

    .line 685
    .line 686
    invoke-virtual {v0, v1}, Ltip;->d(Ltic;)Lycb;

    .line 687
    .line 688
    .line 689
    move-result-object v0

    .line 690
    new-instance v1, Lrxx;

    .line 691
    .line 692
    const/16 v2, 0x8

    .line 693
    .line 694
    invoke-direct {v1, p0, v2}, Lrxx;-><init>(Lthz;I)V

    .line 695
    .line 696
    .line 697
    iget-object p0, p0, Lthz;->e:Ljava/util/concurrent/Executor;

    .line 698
    .line 699
    invoke-static {v0, v1, p0}, Lxku;->au(Lycb;Lybn;Ljava/util/concurrent/Executor;)V

    .line 700
    .line 701
    .line 702
    return-void

    .line 703
    :cond_9
    invoke-virtual {p0}, Lthz;->e()V

    .line 704
    .line 705
    .line 706
    return-void

    .line 707
    :pswitch_e
    iget-object p0, p0, Ltfh;->a:Ljava/lang/Object;

    .line 708
    .line 709
    check-cast p0, Ltgb;

    .line 710
    .line 711
    iget-object p0, p0, Ltgb;->d:Ltfx;

    .line 712
    .line 713
    const-string v0, "OrationManager.java"

    .line 714
    .line 715
    if-eqz p0, :cond_a

    .line 716
    .line 717
    sget-object v1, Ltgb;->a:Lxhg;

    .line 718
    .line 719
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 720
    .line 721
    .line 722
    move-result-object v1

    .line 723
    check-cast v1, Lxhd;

    .line 724
    .line 725
    const-string v3, "com/google/android/libraries/inputmethod/voice/smartdictation/service/oration/OrationManager"

    .line 726
    .line 727
    const-string v4, "pauseSequenced"

    .line 728
    .line 729
    const/16 v5, 0x11c

    .line 730
    .line 731
    invoke-interface {v1, v3, v4, v5, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 732
    .line 733
    .line 734
    move-result-object v0

    .line 735
    check-cast v0, Lxhd;

    .line 736
    .line 737
    const-string v1, "Pausing %s [SD]"

    .line 738
    .line 739
    invoke-interface {v0, v1, p0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 740
    .line 741
    .line 742
    sget-object v0, Ltfw;->o:Ltfw;

    .line 743
    .line 744
    invoke-virtual {p0, v0, v2}, Ltfx;->b(Ltfw;Ljava/lang/Throwable;)V

    .line 745
    .line 746
    .line 747
    return-void

    .line 748
    :cond_a
    sget-object p0, Ltgb;->a:Lxhg;

    .line 749
    .line 750
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 751
    .line 752
    .line 753
    move-result-object p0

    .line 754
    check-cast p0, Lxhd;

    .line 755
    .line 756
    const-string v1, "com/google/android/libraries/inputmethod/voice/smartdictation/service/oration/OrationManager"

    .line 757
    .line 758
    const-string v2, "pauseSequenced"

    .line 759
    .line 760
    const/16 v3, 0x11f

    .line 761
    .line 762
    invoke-interface {p0, v1, v2, v3, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 763
    .line 764
    .line 765
    move-result-object p0

    .line 766
    check-cast p0, Lxhd;

    .line 767
    .line 768
    const-string v0, "No oration to pause [SD]"

    .line 769
    .line 770
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 771
    .line 772
    .line 773
    return-void

    .line 774
    :pswitch_f
    iget-object p0, p0, Ltfh;->a:Ljava/lang/Object;

    .line 775
    .line 776
    check-cast p0, Ltfv;

    .line 777
    .line 778
    iget-object p0, p0, Ltfv;->a:Ltfx;

    .line 779
    .line 780
    iget-boolean v0, p0, Ltfx;->p:Z

    .line 781
    .line 782
    if-eqz v0, :cond_b

    .line 783
    .line 784
    sget-object v0, Ltfx;->a:Lxhg;

    .line 785
    .line 786
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 787
    .line 788
    .line 789
    move-result-object v0

    .line 790
    check-cast v0, Lxhd;

    .line 791
    .line 792
    const-string v1, "com/google/android/libraries/inputmethod/voice/smartdictation/service/oration/Oration$OrationAsrEventProcessor"

    .line 793
    .line 794
    const-string v2, "handleRecognizerReady"

    .line 795
    .line 796
    const/16 v3, 0x2b7

    .line 797
    .line 798
    const-string v4, "Oration.java"

    .line 799
    .line 800
    invoke-interface {v0, v1, v2, v3, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 801
    .line 802
    .line 803
    move-result-object v0

    .line 804
    check-cast v0, Lxhd;

    .line 805
    .line 806
    iget-object p0, p0, Ltfx;->q:Ljava/lang/String;

    .line 807
    .line 808
    const-string v1, "%s stopped, ignoring handleRecognizerReady [SD]"

    .line 809
    .line 810
    invoke-interface {v0, v1, p0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 811
    .line 812
    .line 813
    return-void

    .line 814
    :cond_b
    iget-object p0, p0, Ltfx;->c:Ltad;

    .line 815
    .line 816
    invoke-interface {p0}, Ltad;->t()V

    .line 817
    .line 818
    .line 819
    return-void

    .line 820
    :pswitch_10
    iget-object p0, p0, Ltfh;->a:Ljava/lang/Object;

    .line 821
    .line 822
    check-cast p0, Ltfu;

    .line 823
    .line 824
    iget-object p0, p0, Ltfu;->a:Ltfx;

    .line 825
    .line 826
    iget-object v0, p0, Ltfx;->j:Lbdi;

    .line 827
    .line 828
    invoke-virtual {v0, v2}, Lbdi;->b(Ljava/lang/Object;)Z

    .line 829
    .line 830
    .line 831
    iget-object v0, p0, Ltfx;->h:Ltjy;

    .line 832
    .line 833
    iget-boolean v0, v0, Ltjy;->e:Z

    .line 834
    .line 835
    if-eqz v0, :cond_c

    .line 836
    .line 837
    sget-object v0, Ltfw;->n:Ltfw;

    .line 838
    .line 839
    invoke-virtual {p0, v0, v2}, Ltfx;->b(Ltfw;Ljava/lang/Throwable;)V

    .line 840
    .line 841
    .line 842
    goto :goto_3

    .line 843
    :cond_c
    sget-object v0, Ltfw;->a:Ltfw;

    .line 844
    .line 845
    invoke-virtual {p0, v0, v2}, Ltfx;->b(Ltfw;Ljava/lang/Throwable;)V

    .line 846
    .line 847
    .line 848
    goto :goto_3

    .line 849
    :pswitch_11
    iget-object p0, p0, Ltfh;->a:Ljava/lang/Object;

    .line 850
    .line 851
    check-cast p0, Ltfx;

    .line 852
    .line 853
    iget-boolean v0, p0, Ltfx;->p:Z

    .line 854
    .line 855
    if-nez v0, :cond_12

    .line 856
    .line 857
    iget-object v0, p0, Ltfx;->e:Ltgj;

    .line 858
    .line 859
    iget-object p0, p0, Ltfx;->m:Ltfm;

    .line 860
    .line 861
    iget-object v1, p0, Ltfm;->d:Ltfk;

    .line 862
    .line 863
    if-eqz v1, :cond_d

    .line 864
    .line 865
    iget-object v1, v1, Ltfk;->k:Ljava/lang/String;

    .line 866
    .line 867
    if-nez v1, :cond_e

    .line 868
    .line 869
    :cond_d
    const-string v1, ""

    .line 870
    .line 871
    :cond_e
    new-instance v2, Ltft;

    .line 872
    .line 873
    const/16 v3, 0xa

    .line 874
    .line 875
    invoke-direct {v2, v0, v1, v3}, Ltft;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 876
    .line 877
    .line 878
    invoke-virtual {v0, v2}, Ltgj;->e(Ljava/lang/Runnable;)V

    .line 879
    .line 880
    .line 881
    iget-object p0, p0, Ltfm;->d:Ltfk;

    .line 882
    .line 883
    if-eqz p0, :cond_f

    .line 884
    .line 885
    iget-object p0, p0, Ltfk;->z:Lwze;

    .line 886
    .line 887
    if-nez p0, :cond_10

    .line 888
    .line 889
    :cond_f
    sget-object p0, Lxei;->b:Lwze;

    .line 890
    .line 891
    :cond_10
    new-instance v1, Ltft;

    .line 892
    .line 893
    const/16 v2, 0xb

    .line 894
    .line 895
    invoke-direct {v1, v0, p0, v2}, Ltft;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 896
    .line 897
    .line 898
    invoke-virtual {v0, v1}, Ltgj;->e(Ljava/lang/Runnable;)V

    .line 899
    .line 900
    .line 901
    goto :goto_3

    .line 902
    :pswitch_12
    iget-object p0, p0, Ltfh;->a:Ljava/lang/Object;

    .line 903
    .line 904
    sget-object v0, Lspt;->g:Lspt;

    .line 905
    .line 906
    check-cast p0, Lacjv;

    .line 907
    .line 908
    iget-object p0, p0, Lacjv;->a:Ljava/lang/Object;

    .line 909
    .line 910
    check-cast p0, Ltfk;

    .line 911
    .line 912
    iget-object p0, p0, Ltfk;->b:Lspw;

    .line 913
    .line 914
    invoke-interface {p0, v0}, Lspw;->h(Lspt;)V

    .line 915
    .line 916
    .line 917
    goto :goto_3

    .line 918
    :pswitch_13
    iget-object p0, p0, Ltfh;->a:Ljava/lang/Object;

    .line 919
    .line 920
    check-cast p0, Lacjv;

    .line 921
    .line 922
    iget-object p0, p0, Lacjv;->a:Ljava/lang/Object;

    .line 923
    .line 924
    check-cast p0, Ltfk;

    .line 925
    .line 926
    iput-boolean v4, p0, Ltfk;->y:Z

    .line 927
    .line 928
    goto :goto_3

    .line 929
    :goto_1
    :try_start_1
    check-cast p0, Lufs;

    .line 930
    .line 931
    iget-object p0, p0, Lufs;->c:Ljava/util/List;

    .line 932
    .line 933
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 934
    .line 935
    .line 936
    move-result-object p0

    .line 937
    :goto_2
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 938
    .line 939
    .line 940
    move-result v1

    .line 941
    if-eqz v1, :cond_11

    .line 942
    .line 943
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 944
    .line 945
    .line 946
    move-result-object v1

    .line 947
    check-cast v1, Lmbf;

    .line 948
    .line 949
    invoke-virtual {v1}, Lmbf;->close()V

    .line 950
    .line 951
    .line 952
    goto :goto_2

    .line 953
    :cond_11
    monitor-exit v0

    .line 954
    :cond_12
    :goto_3
    return-void

    .line 955
    :goto_4
    monitor-exit v0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 956
    throw p0

    .line 957
    :catchall_0
    move-exception p0

    .line 958
    goto :goto_4

    .line 959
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
