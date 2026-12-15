.class public final synthetic Lptg;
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
    iput p2, p0, Lptg;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lptg;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final run()V
    .locals 11

    .line 1
    iget v0, p0, Lptg;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const/4 v2, 0x1

    .line 5
    packed-switch v0, :pswitch_data_0

    .line 6
    .line 7
    .line 8
    iget-object p0, p0, Lptg;->a:Ljava/lang/Object;

    .line 9
    .line 10
    check-cast p0, Lqte;

    .line 11
    .line 12
    iget-object v0, p0, Lqte;->d:Lj$/util/concurrent/ConcurrentHashMap;

    .line 13
    .line 14
    invoke-virtual {v0}, Lj$/util/concurrent/ConcurrentHashMap;->entrySet()Ljava/util/Set;

    .line 15
    .line 16
    .line 17
    move-result-object v0

    .line 18
    invoke-interface {v0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    goto/16 :goto_9

    .line 23
    .line 24
    :pswitch_0
    iget-object p0, p0, Lptg;->a:Ljava/lang/Object;

    .line 25
    .line 26
    move-object v2, p0

    .line 27
    check-cast v2, Lqpr;

    .line 28
    .line 29
    iget-object v0, v2, Lqpr;->c:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 30
    .line 31
    if-nez v0, :cond_0

    .line 32
    .line 33
    invoke-virtual {v2}, Lqpr;->e()V

    .line 34
    .line 35
    .line 36
    return-void

    .line 37
    :cond_0
    const/4 v3, 0x2

    .line 38
    invoke-virtual {v0, v3}, Ljava/util/concurrent/atomic/AtomicInteger;->getAndSet(I)I

    .line 39
    .line 40
    .line 41
    move-result v4

    .line 42
    if-eq v4, v3, :cond_d

    .line 43
    .line 44
    :goto_0
    :try_start_0
    move-object v4, p0

    .line 45
    check-cast v4, Lqpr;

    .line 46
    .line 47
    invoke-virtual {v4}, Lqpr;->e()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 48
    .line 49
    .line 50
    invoke-virtual {v0, v1}, Ljava/util/concurrent/atomic/AtomicInteger;->set(I)V

    .line 51
    .line 52
    .line 53
    iget-object v4, v2, Lqpr;->d:Lj$/util/concurrent/ConcurrentLinkedQueue;

    .line 54
    .line 55
    invoke-virtual {v4}, Lj$/util/concurrent/ConcurrentLinkedQueue;->isEmpty()Z

    .line 56
    .line 57
    .line 58
    move-result v4

    .line 59
    if-nez v4, :cond_d

    .line 60
    .line 61
    invoke-virtual {v0, v1, v3}, Ljava/util/concurrent/atomic/AtomicInteger;->compareAndSet(II)Z

    .line 62
    .line 63
    .line 64
    move-result v4

    .line 65
    if-eqz v4, :cond_d

    .line 66
    .line 67
    goto :goto_0

    .line 68
    :catchall_0
    move-exception v0

    .line 69
    move-object p0, v0

    .line 70
    iget-object v0, v2, Lqpr;->c:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 71
    .line 72
    invoke-virtual {v0, v1}, Ljava/util/concurrent/atomic/AtomicInteger;->set(I)V

    .line 73
    .line 74
    .line 75
    throw p0

    .line 76
    :pswitch_1
    iget-object p0, p0, Lptg;->a:Ljava/lang/Object;

    .line 77
    .line 78
    check-cast p0, Lorg/chromium/net/UrlRequest;

    .line 79
    .line 80
    invoke-virtual {p0}, Lorg/chromium/net/UrlRequest;->cancel()V

    .line 81
    .line 82
    .line 83
    return-void

    .line 84
    :pswitch_2
    iget-object p0, p0, Lptg;->a:Ljava/lang/Object;

    .line 85
    .line 86
    check-cast p0, Ljava/util/concurrent/CountDownLatch;

    .line 87
    .line 88
    invoke-virtual {p0}, Ljava/util/concurrent/CountDownLatch;->countDown()V

    .line 89
    .line 90
    .line 91
    return-void

    .line 92
    :pswitch_3
    iget-object p0, p0, Lptg;->a:Ljava/lang/Object;

    .line 93
    .line 94
    const-string v1, "GboardClearcutAdapter.java"

    .line 95
    .line 96
    :try_start_1
    invoke-static {}, Lskm;->r()Z

    .line 97
    .line 98
    .line 99
    move-result v0

    .line 100
    if-nez v0, :cond_1

    .line 101
    .line 102
    sget-boolean v0, Lskm;->b:Z

    .line 103
    .line 104
    if-nez v0, :cond_1

    .line 105
    .line 106
    new-instance v0, Lqjp;

    .line 107
    .line 108
    move-object v2, p0

    .line 109
    check-cast v2, Lqjn;

    .line 110
    .line 111
    iget-object v2, v2, Lqjn;->b:Landroid/content/Context;

    .line 112
    .line 113
    invoke-direct {v0, v2}, Lqjp;-><init>(Landroid/content/Context;)V

    .line 114
    .line 115
    .line 116
    goto :goto_3

    .line 117
    :cond_1
    sget-object v0, Lqji;->a:Lqji;

    .line 118
    .line 119
    if-nez v0, :cond_3

    .line 120
    .line 121
    const-class v2, Lqji;

    .line 122
    .line 123
    monitor-enter v2
    :try_end_1
    .catch Ljava/lang/RuntimeException; {:try_start_1 .. :try_end_1} :catch_0

    .line 124
    :try_start_2
    sget-object v0, Lqji;->a:Lqji;

    .line 125
    .line 126
    if-nez v0, :cond_2

    .line 127
    .line 128
    new-instance v0, Lqji;

    .line 129
    .line 130
    invoke-direct {v0}, Lqji;-><init>()V

    .line 131
    .line 132
    .line 133
    sput-object v0, Lqji;->a:Lqji;

    .line 134
    .line 135
    :cond_2
    monitor-exit v2

    .line 136
    goto :goto_2

    .line 137
    :goto_1
    monitor-exit v2
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 138
    :try_start_3
    throw v0

    .line 139
    :catchall_1
    move-exception v0

    .line 140
    goto :goto_1

    .line 141
    :cond_3
    :goto_2
    sget-object v0, Lqji;->a:Lqji;

    .line 142
    .line 143
    :goto_3
    move-object v2, p0

    .line 144
    check-cast v2, Lqjn;

    .line 145
    .line 146
    iget-object v2, v2, Lqjn;->e:Ljava/lang/Object;

    .line 147
    .line 148
    monitor-enter v2
    :try_end_3
    .catch Ljava/lang/RuntimeException; {:try_start_3 .. :try_end_3} :catch_0

    .line 149
    :goto_4
    :try_start_4
    move-object v3, p0

    .line 150
    check-cast v3, Lqjn;

    .line 151
    .line 152
    iget-object v3, v3, Lqjn;->c:Ljava/util/Queue;

    .line 153
    .line 154
    invoke-interface {v3}, Ljava/util/Queue;->poll()Ljava/lang/Object;

    .line 155
    .line 156
    .line 157
    move-result-object v3

    .line 158
    invoke-static {v3}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/lang/Object;)Ljava/util/function/Consumer;

    .line 159
    .line 160
    .line 161
    move-result-object v3

    .line 162
    if-eqz v3, :cond_4

    .line 163
    .line 164
    invoke-static {v3, v0}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Consumer;Ljava/lang/Object;)V

    .line 165
    .line 166
    .line 167
    goto :goto_4

    .line 168
    :cond_4
    move-object v3, p0

    .line 169
    check-cast v3, Lqjn;

    .line 170
    .line 171
    iput-object v0, v3, Lqjn;->d:Lqhs;

    .line 172
    .line 173
    monitor-exit v2

    .line 174
    return-void

    .line 175
    :goto_5
    monitor-exit v2
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_2

    .line 176
    :try_start_5
    throw v0
    :try_end_5
    .catch Ljava/lang/RuntimeException; {:try_start_5 .. :try_end_5} :catch_0

    .line 177
    :catchall_2
    move-exception v0

    .line 178
    goto :goto_5

    .line 179
    :catch_0
    move-exception v0

    .line 180
    move-object v2, p0

    .line 181
    check-cast v2, Lqjn;

    .line 182
    .line 183
    iget-object v2, v2, Lqjn;->e:Ljava/lang/Object;

    .line 184
    .line 185
    monitor-enter v2

    .line 186
    :try_start_6
    sget-object v3, Lqjn;->a:Lxhg;

    .line 187
    .line 188
    invoke-virtual {v3}, Lxgw;->c()Lxhu;

    .line 189
    .line 190
    .line 191
    move-result-object v3

    .line 192
    check-cast v3, Lxhd;

    .line 193
    .line 194
    invoke-interface {v3, v0}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 195
    .line 196
    .line 197
    move-result-object v0

    .line 198
    check-cast v0, Lxhd;

    .line 199
    .line 200
    const-string v3, "com/google/android/libraries/inputmethod/metricsgk/GboardClearcutAdapter"

    .line 201
    .line 202
    const-string v4, "initialize"

    .line 203
    .line 204
    const/16 v5, 0x35

    .line 205
    .line 206
    invoke-interface {v0, v3, v4, v5, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 207
    .line 208
    .line 209
    move-result-object v0

    .line 210
    check-cast v0, Lxhd;

    .line 211
    .line 212
    const-string v1, "Failed to initialize GoogleKeyboardClearcutAdapter, clear pending operations."

    .line 213
    .line 214
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 215
    .line 216
    .line 217
    check-cast p0, Lqjn;

    .line 218
    .line 219
    iget-object p0, p0, Lqjn;->c:Ljava/util/Queue;

    .line 220
    .line 221
    invoke-interface {p0}, Ljava/util/Queue;->clear()V

    .line 222
    .line 223
    .line 224
    monitor-exit v2

    .line 225
    return-void

    .line 226
    :goto_6
    monitor-exit v2
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_3

    .line 227
    throw p0

    .line 228
    :catchall_3
    move-exception v0

    .line 229
    move-object p0, v0

    .line 230
    goto :goto_6

    .line 231
    :pswitch_4
    iget-object p0, p0, Lptg;->a:Ljava/lang/Object;

    .line 232
    .line 233
    check-cast p0, Lqjf;

    .line 234
    .line 235
    invoke-virtual {p0}, Lqjf;->s()V

    .line 236
    .line 237
    .line 238
    return-void

    .line 239
    :pswitch_5
    iget-object p0, p0, Lptg;->a:Ljava/lang/Object;

    .line 240
    .line 241
    check-cast p0, Lqip;

    .line 242
    .line 243
    iget-object p0, p0, Lqip;->e:Llgt;

    .line 244
    .line 245
    invoke-virtual {p0}, Llgt;->e()V

    .line 246
    .line 247
    .line 248
    return-void

    .line 249
    :pswitch_6
    iget-object p0, p0, Lptg;->a:Ljava/lang/Object;

    .line 250
    .line 251
    check-cast p0, Lqdh;

    .line 252
    .line 253
    invoke-virtual {p0}, Lqdh;->a()V

    .line 254
    .line 255
    .line 256
    return-void

    .line 257
    :pswitch_7
    iget-object p0, p0, Lptg;->a:Ljava/lang/Object;

    .line 258
    .line 259
    check-cast p0, Lqdh;

    .line 260
    .line 261
    iput-boolean v1, p0, Lqdh;->g:Z

    .line 262
    .line 263
    sget-object p0, Lqdl;->b:Lqpc;

    .line 264
    .line 265
    invoke-static {p0, v2}, Lqdh;->b(Lqpc;Z)V

    .line 266
    .line 267
    .line 268
    return-void

    .line 269
    :pswitch_8
    iget-object p0, p0, Lptg;->a:Ljava/lang/Object;

    .line 270
    .line 271
    check-cast p0, Lqdh;

    .line 272
    .line 273
    iput-boolean v1, p0, Lqdh;->f:Z

    .line 274
    .line 275
    sget-object v0, Lqdh;->b:Lomh;

    .line 276
    .line 277
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 278
    .line 279
    .line 280
    move-result-object v0

    .line 281
    check-cast v0, Ljava/lang/Boolean;

    .line 282
    .line 283
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 284
    .line 285
    .line 286
    move-result v0

    .line 287
    if-eqz v0, :cond_d

    .line 288
    .line 289
    iget v0, p0, Lqdh;->h:I

    .line 290
    .line 291
    add-int/2addr v0, v2

    .line 292
    iput v0, p0, Lqdh;->h:I

    .line 293
    .line 294
    sget-object p0, Lqdh;->a:Lxhg;

    .line 295
    .line 296
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 297
    .line 298
    .line 299
    move-result-object p0

    .line 300
    check-cast p0, Lxhd;

    .line 301
    .line 302
    const-string v0, "com/google/android/libraries/inputmethod/memory/hiddenstate/HiddenStateTrimModule"

    .line 303
    .line 304
    const-string v3, "trim"

    .line 305
    .line 306
    const/16 v4, 0x171

    .line 307
    .line 308
    const-string v5, "HiddenStateTrimModule.java"

    .line 309
    .line 310
    invoke-interface {p0, v0, v3, v4, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 311
    .line 312
    .line 313
    move-result-object p0

    .line 314
    check-cast p0, Lxhd;

    .line 315
    .line 316
    const-string v0, "trim(): no Gboard UI visible for a while, level=%d"

    .line 317
    .line 318
    const/16 v3, 0x28

    .line 319
    .line 320
    invoke-interface {p0, v0, v3}, Lxhd;->u(Ljava/lang/String;I)V

    .line 321
    .line 322
    .line 323
    invoke-static {}, Lqht;->b()Lqhw;

    .line 324
    .line 325
    .line 326
    move-result-object p0

    .line 327
    sget-object v0, Lqit;->x:Lqit;

    .line 328
    .line 329
    const/16 v4, 0x3e8

    .line 330
    .line 331
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 332
    .line 333
    .line 334
    move-result-object v4

    .line 335
    new-array v2, v2, [Ljava/lang/Object;

    .line 336
    .line 337
    aput-object v4, v2, v1

    .line 338
    .line 339
    invoke-interface {p0, v0, v2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 340
    .line 341
    .line 342
    invoke-static {v3}, Lqcp;->a(I)V

    .line 343
    .line 344
    .line 345
    return-void

    .line 346
    :pswitch_9
    new-instance v0, Landroid/content/IntentFilter;

    .line 347
    .line 348
    const-string v2, "android.intent.action.APPLICATION_RESTRICTIONS_CHANGED"

    .line 349
    .line 350
    invoke-direct {v0, v2}, Landroid/content/IntentFilter;-><init>(Ljava/lang/String;)V

    .line 351
    .line 352
    .line 353
    iget-object p0, p0, Lptg;->a:Ljava/lang/Object;

    .line 354
    .line 355
    move-object v2, p0

    .line 356
    check-cast v2, Lqas;

    .line 357
    .line 358
    iget-object v3, v2, Lqas;->b:Landroid/content/Context;

    .line 359
    .line 360
    check-cast p0, Landroid/content/BroadcastReceiver;

    .line 361
    .line 362
    invoke-static {v3, p0, v0, v1}, Lpjh;->aS(Landroid/content/Context;Landroid/content/BroadcastReceiver;Landroid/content/IntentFilter;Z)Landroid/content/Intent;

    .line 363
    .line 364
    .line 365
    invoke-virtual {v2}, Lqas;->a()Landroid/os/Bundle;

    .line 366
    .line 367
    .line 368
    move-result-object p0

    .line 369
    invoke-virtual {v2, p0}, Lqas;->c(Landroid/os/Bundle;)V

    .line 370
    .line 371
    .line 372
    return-void

    .line 373
    :pswitch_a
    sget v0, Lslw;->a:I

    .line 374
    .line 375
    new-instance v0, Lwys;

    .line 376
    .line 377
    const/4 v3, 0x4

    .line 378
    invoke-direct {v0, v3}, Lwym;-><init>(I)V

    .line 379
    .line 380
    .line 381
    iget-object p0, p0, Lptg;->a:Ljava/lang/Object;

    .line 382
    .line 383
    check-cast p0, Landroid/content/Context;

    .line 384
    .line 385
    invoke-virtual {p0}, Landroid/content/Context;->getPackageManager()Landroid/content/pm/PackageManager;

    .line 386
    .line 387
    .line 388
    move-result-object v3

    .line 389
    new-instance v4, Landroid/content/Intent;

    .line 390
    .line 391
    const-string v5, "android.intent.action.MAIN"

    .line 392
    .line 393
    invoke-direct {v4, v5}, Landroid/content/Intent;-><init>(Ljava/lang/String;)V

    .line 394
    .line 395
    .line 396
    const-string v5, "android.intent.category.LAUNCHER"

    .line 397
    .line 398
    invoke-virtual {v4, v5}, Landroid/content/Intent;->addCategory(Ljava/lang/String;)Landroid/content/Intent;

    .line 399
    .line 400
    .line 401
    invoke-virtual {p0}, Landroid/content/Context;->getPackageName()Ljava/lang/String;

    .line 402
    .line 403
    .line 404
    move-result-object v5

    .line 405
    invoke-virtual {v4, v5}, Landroid/content/Intent;->setPackage(Ljava/lang/String;)Landroid/content/Intent;

    .line 406
    .line 407
    .line 408
    const/16 v5, 0x200

    .line 409
    .line 410
    invoke-virtual {v3, v4, v5}, Landroid/content/pm/PackageManager;->queryIntentActivities(Landroid/content/Intent;I)Ljava/util/List;

    .line 411
    .line 412
    .line 413
    move-result-object v3

    .line 414
    invoke-interface {v3}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 415
    .line 416
    .line 417
    move-result-object v3

    .line 418
    :goto_7
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 419
    .line 420
    .line 421
    move-result v4

    .line 422
    if-eqz v4, :cond_5

    .line 423
    .line 424
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 425
    .line 426
    .line 427
    move-result-object v4

    .line 428
    check-cast v4, Landroid/content/pm/ResolveInfo;

    .line 429
    .line 430
    new-instance v5, Landroid/content/ComponentName;

    .line 431
    .line 432
    iget-object v6, v4, Landroid/content/pm/ResolveInfo;->activityInfo:Landroid/content/pm/ActivityInfo;

    .line 433
    .line 434
    iget-object v6, v6, Landroid/content/pm/ActivityInfo;->packageName:Ljava/lang/String;

    .line 435
    .line 436
    iget-object v4, v4, Landroid/content/pm/ResolveInfo;->activityInfo:Landroid/content/pm/ActivityInfo;

    .line 437
    .line 438
    iget-object v4, v4, Landroid/content/pm/ActivityInfo;->name:Ljava/lang/String;

    .line 439
    .line 440
    invoke-direct {v5, v6, v4}, Landroid/content/ComponentName;-><init>(Ljava/lang/String;Ljava/lang/String;)V

    .line 441
    .line 442
    .line 443
    invoke-virtual {v0, v5}, Lwys;->h(Ljava/lang/Object;)V

    .line 444
    .line 445
    .line 446
    goto :goto_7

    .line 447
    :cond_5
    invoke-virtual {v0}, Lwys;->g()Lwyx;

    .line 448
    .line 449
    .line 450
    move-result-object v0

    .line 451
    invoke-virtual {v0}, Lwyx;->isEmpty()Z

    .line 452
    .line 453
    .line 454
    move-result v3

    .line 455
    const-string v4, "LauncherIconVisibilityModule.java"

    .line 456
    .line 457
    if-nez v3, :cond_7

    .line 458
    .line 459
    invoke-static {p0}, Lskm;->u(Landroid/content/Context;)Z

    .line 460
    .line 461
    .line 462
    move-result v3

    .line 463
    if-nez v3, :cond_6

    .line 464
    .line 465
    invoke-static {p0}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 466
    .line 467
    .line 468
    move-result-object v3

    .line 469
    const v5, 0x7f140a83

    .line 470
    .line 471
    .line 472
    invoke-virtual {v3, v5, v1}, Lcgm;->x(IZ)Z

    .line 473
    .line 474
    .line 475
    move-result v3

    .line 476
    if-nez v3, :cond_6

    .line 477
    .line 478
    move v2, v1

    .line 479
    :cond_6
    move-object v3, v0

    .line 480
    check-cast v3, Lxed;

    .line 481
    .line 482
    iget v3, v3, Lxed;->d:I

    .line 483
    .line 484
    :goto_8
    if-ge v1, v3, :cond_d

    .line 485
    .line 486
    invoke-interface {v0, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 487
    .line 488
    .line 489
    move-result-object v5

    .line 490
    check-cast v5, Landroid/content/ComponentName;

    .line 491
    .line 492
    sget-object v6, Lpzf;->a:Lxhg;

    .line 493
    .line 494
    invoke-virtual {v6}, Lxgw;->b()Lxhu;

    .line 495
    .line 496
    .line 497
    move-result-object v6

    .line 498
    check-cast v6, Lxhd;

    .line 499
    .line 500
    const-string v7, "com/google/android/libraries/inputmethod/launcher/module/LauncherIconVisibilityModule"

    .line 501
    .line 502
    const-string v8, "updateLauncherIconVisibility"

    .line 503
    .line 504
    const/16 v9, 0x4c

    .line 505
    .line 506
    invoke-interface {v6, v7, v8, v9, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 507
    .line 508
    .line 509
    move-result-object v6

    .line 510
    check-cast v6, Lxhd;

    .line 511
    .line 512
    invoke-static {v2}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 513
    .line 514
    .line 515
    move-result-object v7

    .line 516
    const-string v8, "updateLauncherIconVisibility() : Visible = %b"

    .line 517
    .line 518
    invoke-interface {v6, v8, v7}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 519
    .line 520
    .line 521
    invoke-static {p0, v5, v2}, Lslw;->y(Landroid/content/Context;Landroid/content/ComponentName;Z)V

    .line 522
    .line 523
    .line 524
    add-int/lit8 v1, v1, 0x1

    .line 525
    .line 526
    goto :goto_8

    .line 527
    :cond_7
    sget-object p0, Lpzf;->a:Lxhg;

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
    const-string v0, "com/google/android/libraries/inputmethod/launcher/module/LauncherIconVisibilityModule"

    .line 536
    .line 537
    const-string v1, "updateLauncherIconVisibility"

    .line 538
    .line 539
    const/16 v2, 0x47

    .line 540
    .line 541
    invoke-interface {p0, v0, v1, v2, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 542
    .line 543
    .line 544
    move-result-object p0

    .line 545
    check-cast p0, Lxhd;

    .line 546
    .line 547
    const-string v0, "Didn\'t find any LauncherActivity in AndroidManifest!"

    .line 548
    .line 549
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 550
    .line 551
    .line 552
    return-void

    .line 553
    :pswitch_b
    iget-object p0, p0, Lptg;->a:Ljava/lang/Object;

    .line 554
    .line 555
    invoke-static {}, Lvki;->aB()Lwyx;

    .line 556
    .line 557
    .line 558
    move-result-object v0

    .line 559
    check-cast p0, Lptv;

    .line 560
    .line 561
    invoke-virtual {p0, v0}, Lptv;->T(Lwyx;)V

    .line 562
    .line 563
    .line 564
    return-void

    .line 565
    :pswitch_c
    iget-object p0, p0, Lptg;->a:Ljava/lang/Object;

    .line 566
    .line 567
    check-cast p0, Lptv;

    .line 568
    .line 569
    invoke-virtual {p0}, Lptv;->I()Landroid/content/Context;

    .line 570
    .line 571
    .line 572
    move-result-object p0

    .line 573
    const v0, 0x7f140d90

    .line 574
    .line 575
    .line 576
    invoke-virtual {p0, v0}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 577
    .line 578
    .line 579
    move-result-object v4

    .line 580
    const-string v3, "split_keyboard_not_enough_space"

    .line 581
    .line 582
    const/4 v7, 0x0

    .line 583
    const/4 v8, 0x0

    .line 584
    const/4 v6, 0x0

    .line 585
    move-object v5, v4

    .line 586
    invoke-static/range {v3 .. v8}, Lrxi;->b(Ljava/lang/String;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Landroid/view/View$OnClickListener;Landroid/view/View$OnClickListener;)Loyq;

    .line 587
    .line 588
    .line 589
    move-result-object p0

    .line 590
    const-wide/16 v0, 0x4

    .line 591
    .line 592
    invoke-static {v0, v1}, Lj$/time/Duration;->ofSeconds(J)Lj$/time/Duration;

    .line 593
    .line 594
    .line 595
    move-result-object v0

    .line 596
    invoke-virtual {p0, v0}, Loyq;->p(Lj$/time/Duration;)V

    .line 597
    .line 598
    .line 599
    invoke-virtual {p0, v2}, Loyq;->r(Z)V

    .line 600
    .line 601
    .line 602
    invoke-virtual {p0, v2}, Loyq;->m(Z)V

    .line 603
    .line 604
    .line 605
    invoke-virtual {p0, v2}, Loyq;->l(Z)V

    .line 606
    .line 607
    .line 608
    invoke-virtual {p0, v2}, Loyq;->q(Z)V

    .line 609
    .line 610
    .line 611
    invoke-virtual {p0}, Loyq;->a()Loyz;

    .line 612
    .line 613
    .line 614
    move-result-object p0

    .line 615
    invoke-static {p0}, Loyi;->a(Loyz;)V

    .line 616
    .line 617
    .line 618
    return-void

    .line 619
    :pswitch_d
    iget-object p0, p0, Lptg;->a:Ljava/lang/Object;

    .line 620
    .line 621
    sget-object v0, Lpvm;->b:Lpvm;

    .line 622
    .line 623
    check-cast p0, Lptv;

    .line 624
    .line 625
    invoke-virtual {p0, v0}, Lptv;->aj(Lpvm;)Z

    .line 626
    .line 627
    .line 628
    return-void

    .line 629
    :pswitch_e
    iget-object p0, p0, Lptg;->a:Ljava/lang/Object;

    .line 630
    .line 631
    check-cast p0, Lptv;

    .line 632
    .line 633
    iget-object p0, p0, Lptv;->f:Lpsr;

    .line 634
    .line 635
    if-eqz p0, :cond_d

    .line 636
    .line 637
    invoke-interface {p0}, Lpsr;->t()V

    .line 638
    .line 639
    .line 640
    return-void

    .line 641
    :pswitch_f
    iget-object p0, p0, Lptg;->a:Ljava/lang/Object;

    .line 642
    .line 643
    check-cast p0, Lptv;

    .line 644
    .line 645
    invoke-virtual {p0}, Lptv;->Q()V

    .line 646
    .line 647
    .line 648
    return-void

    .line 649
    :pswitch_10
    iget-object p0, p0, Lptg;->a:Ljava/lang/Object;

    .line 650
    .line 651
    sget-object v0, Lpvm;->c:Lpvm;

    .line 652
    .line 653
    check-cast p0, Lptv;

    .line 654
    .line 655
    invoke-virtual {p0, v0}, Lptv;->aj(Lpvm;)Z

    .line 656
    .line 657
    .line 658
    return-void

    .line 659
    :pswitch_11
    iget-object p0, p0, Lptg;->a:Ljava/lang/Object;

    .line 660
    .line 661
    check-cast p0, Lptj;

    .line 662
    .line 663
    iput-boolean v1, p0, Lptj;->e:Z

    .line 664
    .line 665
    return-void

    .line 666
    :pswitch_12
    iget-object p0, p0, Lptg;->a:Ljava/lang/Object;

    .line 667
    .line 668
    check-cast p0, Lptv;

    .line 669
    .line 670
    const/4 v0, 0x0

    .line 671
    iput-object v0, p0, Lptv;->m:Lpjl;

    .line 672
    .line 673
    const/4 v0, 0x3

    .line 674
    invoke-virtual {p0, v0, v2, v1}, Lptv;->ai(IZZ)Z

    .line 675
    .line 676
    .line 677
    return-void

    .line 678
    :pswitch_13
    iget-object p0, p0, Lptg;->a:Ljava/lang/Object;

    .line 679
    .line 680
    check-cast p0, Lptj;

    .line 681
    .line 682
    iput-boolean v2, p0, Lptj;->e:Z

    .line 683
    .line 684
    iget v0, p0, Lptj;->g:I

    .line 685
    .line 686
    if-eq v0, v2, :cond_8

    .line 687
    .line 688
    iget-object v1, p0, Lptj;->a:Lmvh;

    .line 689
    .line 690
    invoke-virtual {v1, v0}, Lmvh;->b(I)V

    .line 691
    .line 692
    .line 693
    :cond_8
    iget v0, p0, Lptj;->h:I

    .line 694
    .line 695
    if-eq v0, v2, :cond_9

    .line 696
    .line 697
    iget-object v0, p0, Lptj;->f:Lpvm;

    .line 698
    .line 699
    sget-object v1, Lpvm;->a:Lpvm;

    .line 700
    .line 701
    if-eq v0, v1, :cond_9

    .line 702
    .line 703
    invoke-virtual {p0, v0}, Lptj;->a(Lpvm;)V

    .line 704
    .line 705
    .line 706
    :cond_9
    iget v0, p0, Lptj;->j:I

    .line 707
    .line 708
    if-eq v0, v2, :cond_a

    .line 709
    .line 710
    iget-object v1, p0, Lptj;->c:Lmvh;

    .line 711
    .line 712
    invoke-virtual {v1, v0}, Lmvh;->b(I)V

    .line 713
    .line 714
    .line 715
    :cond_a
    iget v0, p0, Lptj;->i:I

    .line 716
    .line 717
    if-eq v0, v2, :cond_d

    .line 718
    .line 719
    iget-object p0, p0, Lptj;->b:Lmvh;

    .line 720
    .line 721
    invoke-virtual {p0, v0}, Lmvh;->b(I)V

    .line 722
    .line 723
    .line 724
    return-void

    .line 725
    :goto_9
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 726
    .line 727
    .line 728
    move-result v3

    .line 729
    if-eqz v3, :cond_d

    .line 730
    .line 731
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 732
    .line 733
    .line 734
    move-result-object v3

    .line 735
    check-cast v3, Ljava/util/Map$Entry;

    .line 736
    .line 737
    invoke-interface {v3}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 738
    .line 739
    .line 740
    move-result-object v4

    .line 741
    check-cast v4, Ljava/lang/String;

    .line 742
    .line 743
    iget-object v5, p0, Lqte;->c:Lqzm;

    .line 744
    .line 745
    invoke-virtual {v5, v4, v1, v1}, Lqzm;->am(Ljava/lang/String;ZZ)Z

    .line 746
    .line 747
    .line 748
    move-result v6

    .line 749
    const-string v7, "FeaturePermissionsManager.java"

    .line 750
    .line 751
    if-eqz v6, :cond_b

    .line 752
    .line 753
    iget-object v6, p0, Lqte;->b:Landroid/content/Context;

    .line 754
    .line 755
    invoke-interface {v3}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 756
    .line 757
    .line 758
    move-result-object v3

    .line 759
    check-cast v3, Lqsz;

    .line 760
    .line 761
    iget-object v3, v3, Lqsz;->b:[Ljava/lang/String;

    .line 762
    .line 763
    aget-object v3, v3, v1

    .line 764
    .line 765
    invoke-static {v6, v3}, Lqtj;->a(Landroid/content/Context;Ljava/lang/String;)I

    .line 766
    .line 767
    .line 768
    move-result v3

    .line 769
    if-eqz v3, :cond_c

    .line 770
    .line 771
    sget-object v3, Lqte;->a:Lxhg;

    .line 772
    .line 773
    invoke-virtual {v3}, Lxgw;->b()Lxhu;

    .line 774
    .line 775
    .line 776
    move-result-object v3

    .line 777
    check-cast v3, Lxhd;

    .line 778
    .line 779
    const-string v6, "com/google/android/libraries/inputmethod/permissions/FeaturePermissionsManager"

    .line 780
    .line 781
    const-string v8, "updateFeaturesWithGrantedPermissions"

    .line 782
    .line 783
    const/16 v9, 0x3c5

    .line 784
    .line 785
    invoke-interface {v3, v6, v8, v9, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 786
    .line 787
    .line 788
    move-result-object v3

    .line 789
    check-cast v3, Lxhd;

    .line 790
    .line 791
    const-string v6, "updateFeaturesWithGrantedPermissions() : Disable %s"

    .line 792
    .line 793
    invoke-interface {v3, v6, v4}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 794
    .line 795
    .line 796
    invoke-virtual {v5, v4, v1}, Lcgm;->f(Ljava/lang/String;Z)V

    .line 797
    .line 798
    .line 799
    goto :goto_a

    .line 800
    :cond_b
    invoke-static {v4}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 801
    .line 802
    .line 803
    move-result-object v6

    .line 804
    invoke-interface {v3}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 805
    .line 806
    .line 807
    move-result-object v8

    .line 808
    check-cast v8, Lqsz;

    .line 809
    .line 810
    iget v8, v8, Lqsz;->d:I

    .line 811
    .line 812
    iget-object v9, p0, Lqte;->b:Landroid/content/Context;

    .line 813
    .line 814
    invoke-virtual {v9}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 815
    .line 816
    .line 817
    move-result-object v10

    .line 818
    invoke-virtual {v10, v8}, Landroid/content/res/Resources;->getBoolean(I)Z

    .line 819
    .line 820
    .line 821
    move-result v8

    .line 822
    const-string v10, "should_auto_enable_"

    .line 823
    .line 824
    invoke-virtual {v10, v6}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 825
    .line 826
    .line 827
    move-result-object v6

    .line 828
    invoke-virtual {v5, v6, v8, v8}, Lqzm;->am(Ljava/lang/String;ZZ)Z

    .line 829
    .line 830
    .line 831
    move-result v6

    .line 832
    if-eqz v6, :cond_c

    .line 833
    .line 834
    invoke-interface {v3}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 835
    .line 836
    .line 837
    move-result-object v3

    .line 838
    check-cast v3, Lqsz;

    .line 839
    .line 840
    iget-object v3, v3, Lqsz;->b:[Ljava/lang/String;

    .line 841
    .line 842
    aget-object v3, v3, v1

    .line 843
    .line 844
    invoke-static {v9, v3}, Lqtj;->a(Landroid/content/Context;Ljava/lang/String;)I

    .line 845
    .line 846
    .line 847
    move-result v3

    .line 848
    if-nez v3, :cond_c

    .line 849
    .line 850
    sget-object v3, Lqte;->a:Lxhg;

    .line 851
    .line 852
    invoke-virtual {v3}, Lxgw;->b()Lxhu;

    .line 853
    .line 854
    .line 855
    move-result-object v3

    .line 856
    check-cast v3, Lxhd;

    .line 857
    .line 858
    const-string v6, "com/google/android/libraries/inputmethod/permissions/FeaturePermissionsManager"

    .line 859
    .line 860
    const-string v8, "updateFeaturesWithGrantedPermissions"

    .line 861
    .line 862
    const/16 v9, 0x3d0

    .line 863
    .line 864
    invoke-interface {v3, v6, v8, v9, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 865
    .line 866
    .line 867
    move-result-object v3

    .line 868
    check-cast v3, Lxhd;

    .line 869
    .line 870
    const-string v6, "updateFeaturesWithGrantedPermissions() : Enable %s"

    .line 871
    .line 872
    invoke-interface {v3, v6, v4}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 873
    .line 874
    .line 875
    invoke-virtual {v5, v4, v2}, Lcgm;->f(Ljava/lang/String;Z)V

    .line 876
    .line 877
    .line 878
    :cond_c
    :goto_a
    goto/16 :goto_9

    .line 879
    .line 880
    :cond_d
    return-void

    .line 881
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
