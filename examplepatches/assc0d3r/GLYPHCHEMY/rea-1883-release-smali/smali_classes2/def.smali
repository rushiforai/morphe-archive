.class public final synthetic Ldef;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/concurrent/Callable;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Lcfg;I)V
    .locals 0

    .line 1
    iput p2, p0, Ldef;->$cid:I

    .line 2
    .line 3
    iput-object p1, p0, Ldef;->a:Ljava/lang/Object;

    .line 4
    .line 5
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 9
    iput p2, p0, Ldef;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Ldef;->a:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final call()Ljava/lang/Object;
    .locals 10

    .line 1
    iget v0, p0, Ldef;->$cid:I

    .line 2
    .line 3
    const/16 v1, 0xa

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    const/4 v3, 0x1

    .line 7
    const/4 v4, 0x0

    .line 8
    packed-switch v0, :pswitch_data_0

    .line 9
    .line 10
    .line 11
    sget-object v0, Litj;->a:Lxhg;

    .line 12
    .line 13
    iget-object p0, p0, Ldef;->a:Ljava/lang/Object;

    .line 14
    .line 15
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V

    .line 16
    .line 17
    .line 18
    sget-object v4, Labhn;->a:Labhn;

    .line 19
    .line 20
    return-object v4

    .line 21
    :pswitch_0
    iget-object p0, p0, Ldef;->a:Ljava/lang/Object;

    .line 22
    .line 23
    new-instance v4, Lzzx;

    .line 24
    .line 25
    check-cast p0, Lite;

    .line 26
    .line 27
    iget-object p0, p0, Lite;->b:Landroid/content/Context;

    .line 28
    .line 29
    invoke-direct {v4, p0}, Lzzx;-><init>(Landroid/content/Context;)V

    .line 30
    .line 31
    .line 32
    return-object v4

    .line 33
    :pswitch_1
    iget-object p0, p0, Ldef;->a:Ljava/lang/Object;

    .line 34
    .line 35
    new-instance v4, Lzzx;

    .line 36
    .line 37
    check-cast p0, Lmbk;

    .line 38
    .line 39
    iget-object p0, p0, Lmbk;->c:Ljava/lang/Object;

    .line 40
    .line 41
    check-cast p0, Landroid/content/Context;

    .line 42
    .line 43
    invoke-direct {v4, p0}, Lzzx;-><init>(Landroid/content/Context;)V

    .line 44
    .line 45
    .line 46
    return-object v4

    .line 47
    :pswitch_2
    iget-object p0, p0, Ldef;->a:Ljava/lang/Object;

    .line 48
    .line 49
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/latin5/LatinIme;

    .line 50
    .line 51
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/libs/latin5/LatinIme;->E:Landroid/content/Context;

    .line 52
    .line 53
    invoke-virtual {p0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 54
    .line 55
    .line 56
    move-result-object p0

    .line 57
    const v0, 0x7f13005f

    .line 58
    .line 59
    .line 60
    invoke-virtual {p0, v0}, Landroid/content/res/Resources;->openRawResource(I)Ljava/io/InputStream;

    .line 61
    .line 62
    .line 63
    move-result-object p0

    .line 64
    sget-object v0, Lzdi;->a:Lzdi;

    .line 65
    .line 66
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 67
    .line 68
    .line 69
    move-result-object v0

    .line 70
    invoke-static {}, Laawt;->a()Laawt;

    .line 71
    .line 72
    .line 73
    move-result-object v1

    .line 74
    invoke-virtual {v0, p0, v1}, Laavo;->F(Ljava/io/InputStream;Laawt;)V

    .line 75
    .line 76
    .line 77
    sget-object p0, Lzaz;->c:Lzaz;

    .line 78
    .line 79
    invoke-virtual {v0}, Laawz;->O()V

    .line 80
    .line 81
    .line 82
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 83
    .line 84
    check-cast v1, Lzdi;

    .line 85
    .line 86
    iget p0, p0, Lzaz;->d:I

    .line 87
    .line 88
    iput p0, v1, Lzdi;->q:I

    .line 89
    .line 90
    iget p0, v1, Lzdi;->b:I

    .line 91
    .line 92
    or-int/lit16 p0, p0, 0x1000

    .line 93
    .line 94
    iput p0, v1, Lzdi;->b:I

    .line 95
    .line 96
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 97
    .line 98
    .line 99
    move-result-object p0

    .line 100
    move-object v4, p0

    .line 101
    check-cast v4, Lzdi;

    .line 102
    .line 103
    return-object v4

    .line 104
    :pswitch_3
    iget-object p0, p0, Ldef;->a:Ljava/lang/Object;

    .line 105
    .line 106
    check-cast p0, Ligw;

    .line 107
    .line 108
    invoke-virtual {p0, v4}, Ligw;->a(Lskw;)Lwze;

    .line 109
    .line 110
    .line 111
    move-result-object v4

    .line 112
    return-object v4

    .line 113
    :pswitch_4
    iget-object p0, p0, Ldef;->a:Ljava/lang/Object;

    .line 114
    .line 115
    sget-object v0, Lich;->a:Lxhg;

    .line 116
    .line 117
    invoke-static {p0}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 118
    .line 119
    .line 120
    move-result-object p0

    .line 121
    new-instance v0, Liab;

    .line 122
    .line 123
    invoke-direct {v0, v1}, Liab;-><init>(I)V

    .line 124
    .line 125
    .line 126
    invoke-interface {p0, v0}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 127
    .line 128
    .line 129
    move-result-object p0

    .line 130
    sget-object v0, Lwwd;->a:Lj$/util/stream/Collector;

    .line 131
    .line 132
    invoke-interface {p0, v0}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 133
    .line 134
    .line 135
    move-result-object p0

    .line 136
    move-object v4, p0

    .line 137
    check-cast v4, Lwyx;

    .line 138
    .line 139
    return-object v4

    .line 140
    :pswitch_5
    iget-object v4, p0, Ldef;->a:Ljava/lang/Object;

    .line 141
    .line 142
    return-object v4

    .line 143
    :pswitch_6
    iget-object p0, p0, Ldef;->a:Ljava/lang/Object;

    .line 144
    .line 145
    check-cast p0, Lgtt;

    .line 146
    .line 147
    invoke-virtual {p0, v3}, Lgtt;->f(Z)Ljava/util/List;

    .line 148
    .line 149
    .line 150
    move-result-object v4

    .line 151
    return-object v4

    .line 152
    :pswitch_7
    iget-object p0, p0, Ldef;->a:Ljava/lang/Object;

    .line 153
    .line 154
    if-eqz p0, :cond_6

    .line 155
    .line 156
    move-object v0, p0

    .line 157
    check-cast v0, Ljava/io/File;

    .line 158
    .line 159
    invoke-virtual {v0}, Ljava/io/File;->exists()Z

    .line 160
    .line 161
    .line 162
    move-result v0

    .line 163
    if-eqz v0, :cond_6

    .line 164
    .line 165
    goto/16 :goto_2

    .line 166
    .line 167
    :pswitch_8
    iget-object p0, p0, Ldef;->a:Ljava/lang/Object;

    .line 168
    .line 169
    check-cast p0, Llxg;

    .line 170
    .line 171
    iget-object p0, p0, Llxg;->b:Ljava/lang/Object;

    .line 172
    .line 173
    check-cast p0, Lgtt;

    .line 174
    .line 175
    invoke-virtual {p0, v3}, Lgtt;->e(Z)Ljava/util/List;

    .line 176
    .line 177
    .line 178
    move-result-object p0

    .line 179
    invoke-static {p0}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 180
    .line 181
    .line 182
    move-result-object v4

    .line 183
    return-object v4

    .line 184
    :pswitch_9
    iget-object p0, p0, Ldef;->a:Ljava/lang/Object;

    .line 185
    .line 186
    check-cast p0, Lghd;

    .line 187
    .line 188
    iget-object v0, p0, Lghd;->k:Ljava/lang/Runnable;

    .line 189
    .line 190
    if-eqz v0, :cond_6

    .line 191
    .line 192
    iput-object v4, p0, Lghd;->k:Ljava/lang/Runnable;

    .line 193
    .line 194
    invoke-interface {v0}, Ljava/lang/Runnable;->run()V

    .line 195
    .line 196
    .line 197
    return-object v4

    .line 198
    :pswitch_a
    const-string v0, "android.permission.RECORD_AUDIO"

    .line 199
    .line 200
    filled-new-array {v0}, [Ljava/lang/String;

    .line 201
    .line 202
    .line 203
    move-result-object v0

    .line 204
    iget-object p0, p0, Ldef;->a:Ljava/lang/Object;

    .line 205
    .line 206
    check-cast p0, Lfuq;

    .line 207
    .line 208
    iget-object p0, p0, Lfuq;->c:Landroid/content/Context;

    .line 209
    .line 210
    invoke-static {p0, v0}, Lqtj;->c(Landroid/content/Context;[Ljava/lang/String;)Z

    .line 211
    .line 212
    .line 213
    move-result v0

    .line 214
    if-eqz v0, :cond_0

    .line 215
    .line 216
    const-string v0, "android.permission.READ_CONTACTS"

    .line 217
    .line 218
    filled-new-array {v0}, [Ljava/lang/String;

    .line 219
    .line 220
    .line 221
    move-result-object v0

    .line 222
    invoke-static {p0, v0}, Lqtj;->c(Landroid/content/Context;[Ljava/lang/String;)Z

    .line 223
    .line 224
    .line 225
    move-result p0

    .line 226
    if-eqz p0, :cond_1

    .line 227
    .line 228
    :cond_0
    move v2, v3

    .line 229
    :cond_1
    invoke-static {v2}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 230
    .line 231
    .line 232
    move-result-object v4

    .line 233
    return-object v4

    .line 234
    :pswitch_b
    iget-object p0, p0, Ldef;->a:Ljava/lang/Object;

    .line 235
    .line 236
    new-instance v4, Ljava/util/ArrayList;

    .line 237
    .line 238
    move-object v0, p0

    .line 239
    check-cast v0, Landroid/content/Context;

    .line 240
    .line 241
    invoke-static {v0, v2}, Lfsg;->k(Landroid/content/Context;Z)Lwyx;

    .line 242
    .line 243
    .line 244
    move-result-object v0

    .line 245
    invoke-direct {v4, v0}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

    .line 246
    .line 247
    .line 248
    new-instance v0, Lequ;

    .line 249
    .line 250
    const/16 v1, 0x8

    .line 251
    .line 252
    invoke-direct {v0, v1}, Lequ;-><init>(I)V

    .line 253
    .line 254
    .line 255
    invoke-static {v4, v0}, Lj$/util/Collection$-EL;->removeIf(Ljava/util/Collection;Ljava/util/function/Predicate;)Z

    .line 256
    .line 257
    .line 258
    new-instance v0, Lfum;

    .line 259
    .line 260
    invoke-direct {v0, p0, v2}, Lfum;-><init>(Ljava/lang/Object;I)V

    .line 261
    .line 262
    .line 263
    invoke-static {v4, v0}, Lj$/util/Collection$-EL;->removeIf(Ljava/util/Collection;Ljava/util/function/Predicate;)Z

    .line 264
    .line 265
    .line 266
    return-object v4

    .line 267
    :pswitch_c
    iget-object p0, p0, Ldef;->a:Ljava/lang/Object;

    .line 268
    .line 269
    check-cast p0, Lfsl;

    .line 270
    .line 271
    iget-object v0, p0, Lfsl;->c:Landroid/content/ClipboardManager;

    .line 272
    .line 273
    if-eqz v0, :cond_6

    .line 274
    .line 275
    invoke-virtual {v0}, Landroid/content/ClipboardManager;->getPrimaryClip()Landroid/content/ClipData;

    .line 276
    .line 277
    .line 278
    move-result-object v0

    .line 279
    iget-object v1, p0, Lfsl;->c:Landroid/content/ClipboardManager;

    .line 280
    .line 281
    invoke-virtual {v1}, Landroid/content/ClipboardManager;->getPrimaryClipDescription()Landroid/content/ClipDescription;

    .line 282
    .line 283
    .line 284
    move-result-object v1

    .line 285
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 286
    .line 287
    .line 288
    move-result-object v2

    .line 289
    new-instance v4, Lnjn;

    .line 290
    .line 291
    invoke-direct {v4, v0, v1}, Lnjn;-><init>(Landroid/content/ClipData;Landroid/content/ClipDescription;)V

    .line 292
    .line 293
    .line 294
    const-string v5, "ClipDataUpdateNotification$Companion.notify->NotificationCenter.notify"

    .line 295
    .line 296
    invoke-static {v5}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 297
    .line 298
    .line 299
    :try_start_0
    invoke-virtual {v2, v4}, Lqpm;->k(Lqph;)Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 300
    .line 301
    .line 302
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 303
    .line 304
    .line 305
    iget-object v2, p0, Lfsl;->b:Landroid/content/Context;

    .line 306
    .line 307
    invoke-virtual {p0, v2, v0, v1, v3}, Lfsl;->b(Landroid/content/Context;Landroid/content/ClipData;Landroid/content/ClipDescription;Z)Lfqz;

    .line 308
    .line 309
    .line 310
    move-result-object v4

    .line 311
    return-object v4

    .line 312
    :catchall_0
    move-exception v0

    .line 313
    move-object p0, v0

    .line 314
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 315
    .line 316
    .line 317
    throw p0

    .line 318
    :pswitch_d
    iget-object p0, p0, Ldef;->a:Ljava/lang/Object;

    .line 319
    .line 320
    move-object v0, p0

    .line 321
    check-cast v0, Lfni;

    .line 322
    .line 323
    iput-object v4, v0, Lfni;->l:Lycb;

    .line 324
    .line 325
    check-cast p0, Lfmo;

    .line 326
    .line 327
    invoke-virtual {p0}, Lfmo;->Q()V

    .line 328
    .line 329
    .line 330
    return-object v4

    .line 331
    :pswitch_e
    new-instance v1, Lwys;

    .line 332
    .line 333
    const/4 v0, 0x4

    .line 334
    invoke-direct {v1, v0}, Lwym;-><init>(I)V

    .line 335
    .line 336
    .line 337
    iget-object p0, p0, Ldef;->a:Ljava/lang/Object;

    .line 338
    .line 339
    :try_start_1
    check-cast p0, Landroid/content/Context;

    .line 340
    .line 341
    invoke-static {p0}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->getInstance(Landroid/content/Context;)Lcom/google/android/libraries/inputmethod/module/ModuleManager;

    .line 342
    .line 343
    .line 344
    move-result-object p0

    .line 345
    const-class v0, Lsjz;

    .line 346
    .line 347
    invoke-virtual {p0, v0}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->a(Ljava/lang/Class;)Lqkk;

    .line 348
    .line 349
    .line 350
    move-result-object p0

    .line 351
    check-cast p0, Lsjz;

    .line 352
    .line 353
    if-eqz p0, :cond_3

    .line 354
    .line 355
    sget-object v0, Lsji;->u:Lsji;

    .line 356
    .line 357
    const-class v3, Lsic;

    .line 358
    .line 359
    invoke-interface {p0, v0, v3}, Lsjz;->d(Lsji;Ljava/lang/Class;)Laayi;

    .line 360
    .line 361
    .line 362
    move-result-object p0

    .line 363
    check-cast p0, Lsic;

    .line 364
    .line 365
    if-eqz p0, :cond_3

    .line 366
    .line 367
    iget-object p0, p0, Lsic;->d:Laaxu;

    .line 368
    .line 369
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 370
    .line 371
    .line 372
    move-result-object p0

    .line 373
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 374
    .line 375
    .line 376
    move-result v0

    .line 377
    if-eqz v0, :cond_3

    .line 378
    .line 379
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 380
    .line 381
    .line 382
    move-result-object v0

    .line 383
    check-cast v0, Lsib;

    .line 384
    .line 385
    iget-object v3, v0, Lsib;->c:Ljava/lang/String;

    .line 386
    .line 387
    invoke-virtual {v3}, Ljava/lang/String;->isEmpty()Z

    .line 388
    .line 389
    .line 390
    move-result v3

    .line 391
    if-nez v3, :cond_2

    .line 392
    .line 393
    iget-object v0, v0, Lsib;->c:Ljava/lang/String;

    .line 394
    .line 395
    invoke-virtual {v1, v0}, Lwys;->h(Ljava/lang/Object;)V
    :try_end_1
    .catch Ljava/lang/RuntimeException; {:try_start_1 .. :try_end_1} :catch_0

    .line 396
    .line 397
    .line 398
    :cond_2
    goto :goto_0

    .line 399
    :catch_0
    move-exception v0

    .line 400
    move-object p0, v0

    .line 401
    move-object v9, p0

    .line 402
    sget-object p0, Lfkd;->a:Lxhg;

    .line 403
    .line 404
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 405
    .line 406
    .line 407
    move-result-object v3

    .line 408
    const/16 v7, 0x23b

    .line 409
    .line 410
    const-string v8, "JetsonLiteHandler.java"

    .line 411
    .line 412
    const-string v4, "Failed to read MuseStats from UFC [JetsonLiteHandler]"

    .line 413
    .line 414
    const-string v5, "com/google/android/apps/inputmethod/libs/agenticdictation/lite/JetsonLiteHandler"

    .line 415
    .line 416
    const-string v6, "getPersonalDictionaryAsBulletedList"

    .line 417
    .line 418
    invoke-static/range {v3 .. v9}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 419
    .line 420
    .line 421
    :cond_3
    invoke-virtual {v1}, Lwys;->g()Lwyx;

    .line 422
    .line 423
    .line 424
    move-result-object p0

    .line 425
    invoke-virtual {p0}, Lwyx;->isEmpty()Z

    .line 426
    .line 427
    .line 428
    move-result v0

    .line 429
    if-eqz v0, :cond_4

    .line 430
    .line 431
    const-string p0, ""

    .line 432
    .line 433
    goto :goto_2

    .line 434
    :cond_4
    new-instance v0, Ljava/lang/StringBuilder;

    .line 435
    .line 436
    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    .line 437
    .line 438
    .line 439
    invoke-virtual {p0, v2}, Lwyx;->E(I)Lxfp;

    .line 440
    .line 441
    .line 442
    move-result-object p0

    .line 443
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 444
    .line 445
    .line 446
    move-result v1

    .line 447
    if-eqz v1, :cond_5

    .line 448
    .line 449
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 450
    .line 451
    .line 452
    move-result-object v1

    .line 453
    check-cast v1, Ljava/lang/CharSequence;

    .line 454
    .line 455
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/CharSequence;)Ljava/lang/StringBuilder;

    .line 456
    .line 457
    .line 458
    :goto_1
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 459
    .line 460
    .line 461
    move-result v1

    .line 462
    if-eqz v1, :cond_5

    .line 463
    .line 464
    const-string v1, "\n- "

    .line 465
    .line 466
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/CharSequence;)Ljava/lang/StringBuilder;

    .line 467
    .line 468
    .line 469
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 470
    .line 471
    .line 472
    move-result-object v1

    .line 473
    check-cast v1, Ljava/lang/CharSequence;

    .line 474
    .line 475
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/CharSequence;)Ljava/lang/StringBuilder;

    .line 476
    .line 477
    .line 478
    goto :goto_1

    .line 479
    :cond_5
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 480
    .line 481
    .line 482
    move-result-object p0

    .line 483
    const-string v0, "- "

    .line 484
    .line 485
    invoke-virtual {v0, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 486
    .line 487
    .line 488
    move-result-object p0

    .line 489
    :goto_2
    move-object v4, p0

    .line 490
    goto :goto_4

    .line 491
    :pswitch_f
    iget-object p0, p0, Ldef;->a:Ljava/lang/Object;

    .line 492
    .line 493
    check-cast p0, Lffr;

    .line 494
    .line 495
    iget-object v0, p0, Lffr;->f:Lfgp;

    .line 496
    .line 497
    if-eqz v0, :cond_6

    .line 498
    .line 499
    invoke-virtual {v0}, Lfgp;->y()Z

    .line 500
    .line 501
    .line 502
    move-result v1

    .line 503
    if-eqz v1, :cond_6

    .line 504
    .line 505
    iput-object v4, p0, Lffr;->f:Lfgp;

    .line 506
    .line 507
    invoke-virtual {v0}, Lfgp;->g()V

    .line 508
    .line 509
    .line 510
    goto :goto_4

    .line 511
    :pswitch_10
    iget-object p0, p0, Ldef;->a:Ljava/lang/Object;

    .line 512
    .line 513
    new-instance v0, Landroid/content/res/AssetFileDescriptor;

    .line 514
    .line 515
    check-cast p0, Landroid/os/ParcelFileDescriptor;

    .line 516
    .line 517
    invoke-virtual {p0}, Landroid/os/ParcelFileDescriptor;->dup()Landroid/os/ParcelFileDescriptor;

    .line 518
    .line 519
    .line 520
    move-result-object v1

    .line 521
    const-wide/16 v2, 0x0

    .line 522
    .line 523
    const-wide/16 v4, -0x1

    .line 524
    .line 525
    invoke-direct/range {v0 .. v5}, Landroid/content/res/AssetFileDescriptor;-><init>(Landroid/os/ParcelFileDescriptor;JJ)V

    .line 526
    .line 527
    .line 528
    goto :goto_3

    .line 529
    :pswitch_11
    iget-object p0, p0, Ldef;->a:Ljava/lang/Object;

    .line 530
    .line 531
    new-instance v0, Landroid/content/res/AssetFileDescriptor;

    .line 532
    .line 533
    check-cast p0, Landroid/content/res/AssetFileDescriptor;

    .line 534
    .line 535
    invoke-virtual {p0}, Landroid/content/res/AssetFileDescriptor;->getParcelFileDescriptor()Landroid/os/ParcelFileDescriptor;

    .line 536
    .line 537
    .line 538
    move-result-object v1

    .line 539
    invoke-virtual {v1}, Landroid/os/ParcelFileDescriptor;->dup()Landroid/os/ParcelFileDescriptor;

    .line 540
    .line 541
    .line 542
    move-result-object v1

    .line 543
    invoke-virtual {p0}, Landroid/content/res/AssetFileDescriptor;->getStartOffset()J

    .line 544
    .line 545
    .line 546
    move-result-wide v2

    .line 547
    invoke-virtual {p0}, Landroid/content/res/AssetFileDescriptor;->getDeclaredLength()J

    .line 548
    .line 549
    .line 550
    move-result-wide v4

    .line 551
    invoke-direct/range {v0 .. v5}, Landroid/content/res/AssetFileDescriptor;-><init>(Landroid/os/ParcelFileDescriptor;JJ)V

    .line 552
    .line 553
    .line 554
    :goto_3
    move-object v4, v0

    .line 555
    goto :goto_4

    .line 556
    :pswitch_12
    iget-object v0, p0, Ldef;->a:Ljava/lang/Object;

    .line 557
    .line 558
    move-object v2, v0

    .line 559
    check-cast v2, Lcfg;

    .line 560
    .line 561
    iget-object v2, v2, Lcfg;->e:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 562
    .line 563
    invoke-virtual {v2, v3}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 564
    .line 565
    .line 566
    :try_start_2
    invoke-static {v1}, Landroid/os/Process;->setThreadPriority(I)V

    .line 567
    .line 568
    .line 569
    check-cast v0, Lcfg;

    .line 570
    .line 571
    invoke-virtual {v0}, Lcfg;->a()Ljava/lang/Object;

    .line 572
    .line 573
    .line 574
    move-result-object v4

    .line 575
    invoke-static {}, Landroid/os/Binder;->flushPendingCommands()V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 576
    .line 577
    .line 578
    iget-object p0, p0, Ldef;->a:Ljava/lang/Object;

    .line 579
    .line 580
    check-cast p0, Lcfg;

    .line 581
    .line 582
    invoke-virtual {p0, v4}, Lcfg;->d(Ljava/lang/Object;)V

    .line 583
    .line 584
    .line 585
    goto :goto_4

    .line 586
    :catchall_1
    move-exception v0

    .line 587
    :try_start_3
    iget-object v1, p0, Ldef;->a:Ljava/lang/Object;

    .line 588
    .line 589
    check-cast v1, Lcfg;

    .line 590
    .line 591
    iget-object v1, v1, Lcfg;->d:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 592
    .line 593
    invoke-virtual {v1, v3}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 594
    .line 595
    .line 596
    throw v0
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_2

    .line 597
    :catchall_2
    move-exception v0

    .line 598
    iget-object p0, p0, Ldef;->a:Ljava/lang/Object;

    .line 599
    .line 600
    check-cast p0, Lcfg;

    .line 601
    .line 602
    invoke-virtual {p0, v4}, Lcfg;->d(Ljava/lang/Object;)V

    .line 603
    .line 604
    .line 605
    throw v0

    .line 606
    :pswitch_13
    iget-object p0, p0, Ldef;->a:Ljava/lang/Object;

    .line 607
    .line 608
    check-cast p0, Ljava/io/InputStream;

    .line 609
    .line 610
    invoke-static {p0, v4}, Ldeg;->i(Ljava/io/InputStream;Ljava/lang/String;)Ldet;

    .line 611
    .line 612
    .line 613
    move-result-object v4

    .line 614
    :cond_6
    :goto_4
    return-object v4

    .line 615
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
