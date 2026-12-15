.class public final synthetic Lqm;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lacxh;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;

.field public final synthetic b:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p3, p0, Lqm;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lqm;->a:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Lqm;->b:Ljava/lang/Object;

    .line 9
    .line 10
    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V
    .locals 0

    .line 11
    iput p3, p0, Lqm;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lqm;->b:Ljava/lang/Object;

    iput-object p2, p0, Lqm;->a:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final a()Ljava/lang/Object;
    .locals 8

    .line 1
    const-string v0, "CXCP"

    .line 2
    .line 3
    const-string v1, "Failed to shut down "

    .line 4
    .line 5
    iget v2, p0, Lqm;->$cid:I

    .line 6
    .line 7
    const/4 v3, 0x1

    .line 8
    const/4 v4, 0x0

    .line 9
    packed-switch v2, :pswitch_data_0

    .line 10
    .line 11
    .line 12
    iget-object v0, p0, Lqm;->b:Ljava/lang/Object;

    .line 13
    .line 14
    check-cast v0, Lvgw;

    .line 15
    .line 16
    invoke-virtual {v0}, Lvgw;->a()Lvgu;

    .line 17
    .line 18
    .line 19
    move-result-object v1

    .line 20
    iget-object p0, p0, Lqm;->a:Ljava/lang/Object;

    .line 21
    .line 22
    if-ne v1, p0, :cond_c

    .line 23
    .line 24
    check-cast p0, Lvgu;

    .line 25
    .line 26
    invoke-virtual {v0, p0, p0}, Lvgw;->d(Lvgu;Lvgu;)V

    .line 27
    .line 28
    .line 29
    goto/16 :goto_4

    .line 30
    .line 31
    :pswitch_0
    sget-object v0, Lrnh;->a:Lxhg;

    .line 32
    .line 33
    iget-object v0, p0, Lqm;->a:Ljava/lang/Object;

    .line 34
    .line 35
    check-cast v0, Ljava/lang/ref/WeakReference;

    .line 36
    .line 37
    invoke-virtual {v0}, Ljava/lang/ref/WeakReference;->get()Ljava/lang/Object;

    .line 38
    .line 39
    .line 40
    move-result-object v0

    .line 41
    check-cast v0, Lrmf;

    .line 42
    .line 43
    if-eqz v0, :cond_0

    .line 44
    .line 45
    iget-object p0, p0, Lqm;->b:Ljava/lang/Object;

    .line 46
    .line 47
    check-cast p0, Ljava/lang/ref/WeakReference;

    .line 48
    .line 49
    invoke-virtual {p0}, Ljava/lang/ref/WeakReference;->get()Ljava/lang/Object;

    .line 50
    .line 51
    .line 52
    move-result-object p0

    .line 53
    check-cast p0, Lrnh;

    .line 54
    .line 55
    if-eqz p0, :cond_0

    .line 56
    .line 57
    iget-object p0, p0, Lrnh;->d:Lj$/util/concurrent/ConcurrentHashMap;

    .line 58
    .line 59
    invoke-virtual {p0, v0}, Lj$/util/concurrent/ConcurrentHashMap;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 60
    .line 61
    .line 62
    move-result-object p0

    .line 63
    check-cast p0, Lrmf;

    .line 64
    .line 65
    :cond_0
    sget-object p0, Lactx;->a:Lactx;

    .line 66
    .line 67
    return-object p0

    .line 68
    :pswitch_1
    sget-object v0, Lrmo;->a:Lxhg;

    .line 69
    .line 70
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 71
    .line 72
    .line 73
    move-result-object v0

    .line 74
    const/16 v1, 0x24b

    .line 75
    .line 76
    const-string v2, "RemoteAccessPointHelper.kt"

    .line 77
    .line 78
    const-string v3, "com/google/android/libraries/inputmethod/supericon/impl/RemoteAccessPointHelper"

    .line 79
    .line 80
    const-string v5, "requestSuperIconInternal$<anonymous>"

    .line 81
    .line 82
    invoke-interface {v0, v3, v5, v1, v2}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 83
    .line 84
    .line 85
    move-result-object v0

    .line 86
    check-cast v0, Lxhd;

    .line 87
    .line 88
    const-string v1, "failed to get surface package or connection error, fallback to local UI"

    .line 89
    .line 90
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 91
    .line 92
    .line 93
    iget-object v0, p0, Lqm;->a:Ljava/lang/Object;

    .line 94
    .line 95
    invoke-static {v0}, Lacyo;->c(Ljava/lang/Object;)V

    .line 96
    .line 97
    .line 98
    iget-object p0, p0, Lqm;->b:Ljava/lang/Object;

    .line 99
    .line 100
    check-cast p0, Lrmo;

    .line 101
    .line 102
    iget-boolean v0, p0, Lrmo;->f:Z

    .line 103
    .line 104
    if-eqz v0, :cond_1

    .line 105
    .line 106
    invoke-virtual {p0}, Lrmo;->g()V

    .line 107
    .line 108
    .line 109
    iget-object v0, p0, Lrmo;->b:Lrmn;

    .line 110
    .line 111
    invoke-interface {v0}, Lrmn;->n()V

    .line 112
    .line 113
    .line 114
    invoke-interface {v0}, Lrmn;->j()V

    .line 115
    .line 116
    .line 117
    iput-boolean v4, p0, Lrmo;->f:Z

    .line 118
    .line 119
    :cond_1
    sget-object p0, Lactx;->a:Lactx;

    .line 120
    .line 121
    return-object p0

    .line 122
    :pswitch_2
    iget-object v0, p0, Lqm;->a:Ljava/lang/Object;

    .line 123
    .line 124
    if-eqz v0, :cond_2

    .line 125
    .line 126
    invoke-interface {v0}, Ljava/lang/Runnable;->run()V

    .line 127
    .line 128
    .line 129
    :cond_2
    iget-object p0, p0, Lqm;->b:Ljava/lang/Object;

    .line 130
    .line 131
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V

    .line 132
    .line 133
    .line 134
    sget-object p0, Lactx;->a:Lactx;

    .line 135
    .line 136
    return-object p0

    .line 137
    :pswitch_3
    iget-object v0, p0, Lqm;->b:Ljava/lang/Object;

    .line 138
    .line 139
    check-cast v0, Lrhx;

    .line 140
    .line 141
    iget-object v1, v0, Lrhx;->h:Landroid/view/View;

    .line 142
    .line 143
    if-eqz v1, :cond_3

    .line 144
    .line 145
    iget-object p0, p0, Lqm;->a:Ljava/lang/Object;

    .line 146
    .line 147
    if-ne v1, p0, :cond_3

    .line 148
    .line 149
    invoke-virtual {v0}, Lrhx;->w()V

    .line 150
    .line 151
    .line 152
    :cond_3
    sget-object p0, Lactx;->a:Lactx;

    .line 153
    .line 154
    return-object p0

    .line 155
    :pswitch_4
    iget-object v0, p0, Lqm;->a:Ljava/lang/Object;

    .line 156
    .line 157
    iget-object p0, p0, Lqm;->b:Ljava/lang/Object;

    .line 158
    .line 159
    check-cast p0, Lrhx;

    .line 160
    .line 161
    iget-object v1, p0, Lrhx;->j:Landroid/view/View$OnLayoutChangeListener;

    .line 162
    .line 163
    if-eqz v0, :cond_4

    .line 164
    .line 165
    if-eqz v1, :cond_4

    .line 166
    .line 167
    check-cast v0, Landroid/view/View;

    .line 168
    .line 169
    iput-object v0, p0, Lrhx;->h:Landroid/view/View;

    .line 170
    .line 171
    invoke-virtual {v0}, Landroid/view/View;->getWidth()I

    .line 172
    .line 173
    .line 174
    invoke-virtual {v0}, Landroid/view/View;->getHeight()I

    .line 175
    .line 176
    .line 177
    invoke-virtual {v0, v1}, Landroid/view/View;->addOnLayoutChangeListener(Landroid/view/View$OnLayoutChangeListener;)V

    .line 178
    .line 179
    .line 180
    invoke-virtual {p0, v0}, Lrhx;->t(Landroid/view/View;)V

    .line 181
    .line 182
    .line 183
    :cond_4
    sget-object p0, Lactx;->a:Lactx;

    .line 184
    .line 185
    return-object p0

    .line 186
    :pswitch_5
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 187
    .line 188
    .line 189
    move-result-object v0

    .line 190
    invoke-virtual {v0}, Lj$/time/Instant;->toEpochMilli()J

    .line 191
    .line 192
    .line 193
    move-result-wide v0

    .line 194
    iget-object v2, p0, Lqm;->a:Ljava/lang/Object;

    .line 195
    .line 196
    check-cast v2, Lifo;

    .line 197
    .line 198
    iput-wide v0, v2, Lifo;->g:J

    .line 199
    .line 200
    iget-object v0, v2, Lifo;->d:Lpgl;

    .line 201
    .line 202
    if-nez v0, :cond_5

    .line 203
    .line 204
    new-instance v0, Lifn;

    .line 205
    .line 206
    invoke-direct {v0, v2}, Lifn;-><init>(Lifo;)V

    .line 207
    .line 208
    .line 209
    iput-object v0, v2, Lifo;->d:Lpgl;

    .line 210
    .line 211
    iget-object v0, v2, Lifo;->d:Lpgl;

    .line 212
    .line 213
    sget-object v1, Lyav;->a:Lyav;

    .line 214
    .line 215
    invoke-virtual {v0, v1}, Lpgl;->h(Ljava/util/concurrent/Executor;)V

    .line 216
    .line 217
    .line 218
    :cond_5
    iget-object p0, p0, Lqm;->b:Ljava/lang/Object;

    .line 219
    .line 220
    new-instance v0, Lwys;

    .line 221
    .line 222
    const/4 v1, 0x4

    .line 223
    invoke-direct {v0, v1}, Lwym;-><init>(I)V

    .line 224
    .line 225
    .line 226
    :goto_0
    move-object v1, p0

    .line 227
    check-cast v1, Lxed;

    .line 228
    .line 229
    iget v1, v1, Lxed;->d:I

    .line 230
    .line 231
    if-ge v4, v1, :cond_6

    .line 232
    .line 233
    invoke-interface {p0, v4}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 234
    .line 235
    .line 236
    move-result-object v1

    .line 237
    check-cast v1, Lifv;

    .line 238
    .line 239
    iget-object v1, v1, Lifv;->b:Ljava/lang/String;

    .line 240
    .line 241
    invoke-virtual {v0, v1}, Lwys;->h(Ljava/lang/Object;)V

    .line 242
    .line 243
    .line 244
    add-int/lit8 v4, v4, 0x1

    .line 245
    .line 246
    goto :goto_0

    .line 247
    :cond_6
    invoke-virtual {v0}, Lwys;->g()Lwyx;

    .line 248
    .line 249
    .line 250
    move-result-object p0

    .line 251
    iput-object p0, v2, Lifo;->e:Lwyx;

    .line 252
    .line 253
    sget-object p0, Lactx;->a:Lactx;

    .line 254
    .line 255
    return-object p0

    .line 256
    :pswitch_6
    iget-object v0, p0, Lqm;->b:Ljava/lang/Object;

    .line 257
    .line 258
    iget-object p0, p0, Lqm;->a:Ljava/lang/Object;

    .line 259
    .line 260
    check-cast p0, Lhpg;

    .line 261
    .line 262
    check-cast v0, Lwyx;

    .line 263
    .line 264
    invoke-virtual {p0, v0}, Lhpg;->c(Lwyx;)Z

    .line 265
    .line 266
    .line 267
    move-result p0

    .line 268
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 269
    .line 270
    .line 271
    move-result-object p0

    .line 272
    return-object p0

    .line 273
    :pswitch_7
    iget-object v0, p0, Lqm;->b:Ljava/lang/Object;

    .line 274
    .line 275
    iget-object p0, p0, Lqm;->a:Ljava/lang/Object;

    .line 276
    .line 277
    check-cast p0, Lhpg;

    .line 278
    .line 279
    check-cast v0, Lwyx;

    .line 280
    .line 281
    invoke-virtual {p0, v0}, Lhpg;->c(Lwyx;)Z

    .line 282
    .line 283
    .line 284
    move-result p0

    .line 285
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 286
    .line 287
    .line 288
    move-result-object p0

    .line 289
    return-object p0

    .line 290
    :pswitch_8
    iget-object v0, p0, Lqm;->b:Ljava/lang/Object;

    .line 291
    .line 292
    iget-object p0, p0, Lqm;->a:Ljava/lang/Object;

    .line 293
    .line 294
    sget-object v1, Lhvq;->a:Lhvq;

    .line 295
    .line 296
    check-cast p0, Lhpg;

    .line 297
    .line 298
    check-cast v0, Lrco;

    .line 299
    .line 300
    invoke-virtual {p0, v1, v0}, Lhpg;->b(Lhvq;Lrco;)V

    .line 301
    .line 302
    .line 303
    sget-object p0, Lactx;->a:Lactx;

    .line 304
    .line 305
    return-object p0

    .line 306
    :pswitch_9
    iget-object v0, p0, Lqm;->b:Ljava/lang/Object;

    .line 307
    .line 308
    iget-object p0, p0, Lqm;->a:Ljava/lang/Object;

    .line 309
    .line 310
    check-cast p0, Lfqx;

    .line 311
    .line 312
    check-cast v0, Lwyx;

    .line 313
    .line 314
    invoke-virtual {p0, v0}, Lfqx;->r(Lwyx;)Z

    .line 315
    .line 316
    .line 317
    move-result p0

    .line 318
    xor-int/2addr p0, v3

    .line 319
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 320
    .line 321
    .line 322
    move-result-object p0

    .line 323
    return-object p0

    .line 324
    :pswitch_a
    iget-object v0, p0, Lqm;->a:Ljava/lang/Object;

    .line 325
    .line 326
    move-object v1, v0

    .line 327
    check-cast v1, Lcyd;

    .line 328
    .line 329
    iget-object v2, v1, Lcyd;->d:Landroidx/work/impl/WorkDatabase;

    .line 330
    .line 331
    const-string v3, "getWorkDatabase(...)"

    .line 332
    .line 333
    invoke-static {v2, v3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 334
    .line 335
    .line 336
    iget-object p0, p0, Lqm;->b:Ljava/lang/Object;

    .line 337
    .line 338
    new-instance v3, Lblx;

    .line 339
    .line 340
    const/16 v4, 0x11

    .line 341
    .line 342
    const/4 v5, 0x0

    .line 343
    invoke-direct {v3, v0, p0, v4, v5}, Lblx;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 344
    .line 345
    .line 346
    invoke-virtual {v2, v3}, Lcig;->r(Ljava/lang/Runnable;)V

    .line 347
    .line 348
    .line 349
    invoke-static {v1}, Ldtk;->ht(Lcyd;)V

    .line 350
    .line 351
    .line 352
    sget-object p0, Lactx;->a:Lactx;

    .line 353
    .line 354
    return-object p0

    .line 355
    :pswitch_b
    iget-object v0, p0, Lqm;->a:Ljava/lang/Object;

    .line 356
    .line 357
    iget-object p0, p0, Lqm;->b:Ljava/lang/Object;

    .line 358
    .line 359
    check-cast p0, Ljava/lang/String;

    .line 360
    .line 361
    check-cast v0, Lcyd;

    .line 362
    .line 363
    invoke-static {p0, v0}, Ldtk;->hs(Ljava/lang/String;Lcyd;)V

    .line 364
    .line 365
    .line 366
    invoke-static {v0}, Ldtk;->ht(Lcyd;)V

    .line 367
    .line 368
    .line 369
    sget-object p0, Lactx;->a:Lactx;

    .line 370
    .line 371
    return-object p0

    .line 372
    :pswitch_c
    iget-object v0, p0, Lqm;->b:Ljava/lang/Object;

    .line 373
    .line 374
    check-cast v0, Lctw;

    .line 375
    .line 376
    iget-object v0, v0, Lctw;->a:Lcui;

    .line 377
    .line 378
    iget-object p0, p0, Lqm;->a:Ljava/lang/Object;

    .line 379
    .line 380
    invoke-interface {v0, p0}, Lcui;->a(Lbmr;)V

    .line 381
    .line 382
    .line 383
    sget-object p0, Lactx;->a:Lactx;

    .line 384
    .line 385
    return-object p0

    .line 386
    :pswitch_d
    iget-object v0, p0, Lqm;->a:Ljava/lang/Object;

    .line 387
    .line 388
    check-cast v0, Laekn;

    .line 389
    .line 390
    iget-object v0, v0, Laekn;->b:Ljava/lang/Object;

    .line 391
    .line 392
    check-cast v0, Lzp;

    .line 393
    .line 394
    iget-object v0, v0, Lzp;->a:Ljava/util/concurrent/Executor;

    .line 395
    .line 396
    if-nez v0, :cond_7

    .line 397
    .line 398
    iget-object p0, p0, Lqm;->b:Ljava/lang/Object;

    .line 399
    .line 400
    sget-object v0, Lagl;->a:[I

    .line 401
    .line 402
    sget-object v0, Lagl;->b:Ljava/util/concurrent/ThreadFactory;

    .line 403
    .line 404
    const-string v1, "CXCP-Camera-E"

    .line 405
    .line 406
    invoke-static {v0, v1}, Lagl;->b(Ljava/util/concurrent/ThreadFactory;Ljava/lang/String;)Ljava/util/concurrent/ThreadFactory;

    .line 407
    .line 408
    .line 409
    move-result-object v0

    .line 410
    new-instance v1, Lagj;

    .line 411
    .line 412
    const/4 v2, -0x3

    .line 413
    invoke-direct {v1, v2, v0}, Lagj;-><init>(ILjava/util/concurrent/ThreadFactory;)V

    .line 414
    .line 415
    .line 416
    invoke-static {v3, v1}, Ljava/util/concurrent/Executors;->newFixedThreadPool(ILjava/util/concurrent/ThreadFactory;)Ljava/util/concurrent/ExecutorService;

    .line 417
    .line 418
    .line 419
    move-result-object v0

    .line 420
    const-string v1, "newFixedThreadPool(...)"

    .line 421
    .line 422
    invoke-static {v0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 423
    .line 424
    .line 425
    new-instance v1, Lms;

    .line 426
    .line 427
    const/16 v2, 0xb

    .line 428
    .line 429
    invoke-direct {v1, v0, v2}, Lms;-><init>(Ljava/lang/Object;I)V

    .line 430
    .line 431
    .line 432
    check-cast p0, Laik;

    .line 433
    .line 434
    const/4 v2, 0x3

    .line 435
    invoke-virtual {p0, v2, v1}, Laik;->a(ILjava/lang/Runnable;)V

    .line 436
    .line 437
    .line 438
    :cond_7
    move-object p0, v0

    .line 439
    return-object p0

    .line 440
    :pswitch_e
    iget-object v0, p0, Lqm;->b:Ljava/lang/Object;

    .line 441
    .line 442
    iget-object p0, p0, Lqm;->a:Ljava/lang/Object;

    .line 443
    .line 444
    check-cast p0, Landroid/hardware/camera2/CameraManager;

    .line 445
    .line 446
    check-cast v0, Landroid/hardware/camera2/CameraManager$AvailabilityCallback;

    .line 447
    .line 448
    invoke-virtual {p0, v0}, Landroid/hardware/camera2/CameraManager;->unregisterAvailabilityCallback(Landroid/hardware/camera2/CameraManager$AvailabilityCallback;)V

    .line 449
    .line 450
    .line 451
    sget-object p0, Lactx;->a:Lactx;

    .line 452
    .line 453
    return-object p0

    .line 454
    :pswitch_f
    iget-object v0, p0, Lqm;->b:Ljava/lang/Object;

    .line 455
    .line 456
    check-cast v0, Ladb;

    .line 457
    .line 458
    iget-object v0, v0, Ladb;->b:Landroid/hardware/camera2/CameraManager;

    .line 459
    .line 460
    iget-object p0, p0, Lqm;->a:Ljava/lang/Object;

    .line 461
    .line 462
    check-cast p0, Landroid/hardware/camera2/CameraManager$AvailabilityCallback;

    .line 463
    .line 464
    invoke-virtual {v0, p0}, Landroid/hardware/camera2/CameraManager;->unregisterAvailabilityCallback(Landroid/hardware/camera2/CameraManager$AvailabilityCallback;)V

    .line 465
    .line 466
    .line 467
    sget-object p0, Lactx;->a:Lactx;

    .line 468
    .line 469
    return-object p0

    .line 470
    :pswitch_10
    iget-object v0, p0, Lqm;->b:Ljava/lang/Object;

    .line 471
    .line 472
    iget-object p0, p0, Lqm;->a:Ljava/lang/Object;

    .line 473
    .line 474
    check-cast p0, Landroid/hardware/camera2/CameraManager;

    .line 475
    .line 476
    check-cast v0, Landroid/hardware/camera2/CameraManager$AvailabilityCallback;

    .line 477
    .line 478
    invoke-virtual {p0, v0}, Landroid/hardware/camera2/CameraManager;->unregisterAvailabilityCallback(Landroid/hardware/camera2/CameraManager$AvailabilityCallback;)V

    .line 479
    .line 480
    .line 481
    sget-object p0, Lactx;->a:Lactx;

    .line 482
    .line 483
    return-object p0

    .line 484
    :pswitch_11
    iget-object v0, p0, Lqm;->a:Ljava/lang/Object;

    .line 485
    .line 486
    iget-object p0, p0, Lqm;->b:Ljava/lang/Object;

    .line 487
    .line 488
    invoke-interface {p0, v0}, Lacxs;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 489
    .line 490
    .line 491
    sget-object p0, Lactx;->a:Lactx;

    .line 492
    .line 493
    return-object p0

    .line 494
    :pswitch_12
    iget-object v2, p0, Lqm;->a:Ljava/lang/Object;

    .line 495
    .line 496
    iget-object p0, p0, Lqm;->b:Ljava/lang/Object;

    .line 497
    .line 498
    :try_start_0
    move-object v3, p0

    .line 499
    check-cast v3, Lzq;

    .line 500
    .line 501
    invoke-virtual {v3}, Lzq;->c()V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 502
    .line 503
    .line 504
    goto :goto_1

    .line 505
    :catch_0
    move-exception v3

    .line 506
    const/4 v4, 0x6

    .line 507
    :try_start_1
    invoke-static {v0, v4}, Lamq;->f(Ljava/lang/String;I)Z

    .line 508
    .line 509
    .line 510
    move-result v4

    .line 511
    if-eqz v4, :cond_8

    .line 512
    .line 513
    new-instance v4, Ljava/lang/StringBuilder;

    .line 514
    .line 515
    invoke-direct {v4, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 516
    .line 517
    .line 518
    invoke-virtual {v4, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 519
    .line 520
    .line 521
    invoke-virtual {v4}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 522
    .line 523
    .line 524
    move-result-object p0

    .line 525
    invoke-static {v0, p0, v3}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 526
    .line 527
    .line 528
    :cond_8
    :goto_1
    check-cast v2, Lpe;

    .line 529
    .line 530
    invoke-virtual {v2}, Lpe;->d()V

    .line 531
    .line 532
    .line 533
    sget-object p0, Lactx;->a:Lactx;

    .line 534
    .line 535
    goto :goto_5

    .line 536
    :catchall_0
    move-exception p0

    .line 537
    check-cast v2, Lpe;

    .line 538
    .line 539
    invoke-virtual {v2}, Lpe;->d()V

    .line 540
    .line 541
    .line 542
    throw p0

    .line 543
    :pswitch_13
    sget-object v0, Lxy;->a:Laqw;

    .line 544
    .line 545
    iget-object v0, p0, Lqm;->a:Ljava/lang/Object;

    .line 546
    .line 547
    check-cast v0, Lqr;

    .line 548
    .line 549
    iget-object v0, v0, Lqr;->a:Lzk;

    .line 550
    .line 551
    const-string v1, "cameraMetadata"

    .line 552
    .line 553
    invoke-static {v0, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 554
    .line 555
    .line 556
    sget v1, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 557
    .line 558
    const/16 v2, 0x21

    .line 559
    .line 560
    if-lt v1, v2, :cond_a

    .line 561
    .line 562
    invoke-static {}, Lan$$ExternalSyntheticApiModelOutline0;->m$1()Landroid/hardware/camera2/CameraCharacteristics$Key;

    .line 563
    .line 564
    .line 565
    move-result-object v1

    .line 566
    const-string v2, "SCALER_AVAILABLE_STREAM_USE_CASES"

    .line 567
    .line 568
    invoke-static {v1, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 569
    .line 570
    .line 571
    invoke-interface {v0, v1}, Lzk;->ds(Landroid/hardware/camera2/CameraCharacteristics$Key;)Ljava/lang/Object;

    .line 572
    .line 573
    .line 574
    move-result-object v0

    .line 575
    check-cast v0, [J

    .line 576
    .line 577
    if-eqz v0, :cond_a

    .line 578
    .line 579
    array-length v1, v0

    .line 580
    if-eqz v1, :cond_a

    .line 581
    .line 582
    new-instance v2, Ljava/util/HashSet;

    .line 583
    .line 584
    invoke-direct {v2}, Ljava/util/HashSet;-><init>()V

    .line 585
    .line 586
    .line 587
    move v5, v4

    .line 588
    :goto_2
    if-ge v5, v1, :cond_9

    .line 589
    .line 590
    aget-wide v6, v0, v5

    .line 591
    .line 592
    invoke-static {v6, v7}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 593
    .line 594
    .line 595
    move-result-object v6

    .line 596
    invoke-interface {v2, v6}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 597
    .line 598
    .line 599
    add-int/lit8 v5, v5, 0x1

    .line 600
    .line 601
    goto :goto_2

    .line 602
    :cond_9
    iget-object p0, p0, Lqm;->b:Ljava/lang/Object;

    .line 603
    .line 604
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 605
    .line 606
    .line 607
    move-result-object p0

    .line 608
    :goto_3
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 609
    .line 610
    .line 611
    move-result v0

    .line 612
    if-eqz v0, :cond_b

    .line 613
    .line 614
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 615
    .line 616
    .line 617
    move-result-object v0

    .line 618
    check-cast v0, Latd;

    .line 619
    .line 620
    iget-object v0, v0, Latd;->f:Lata;

    .line 621
    .line 622
    iget-wide v0, v0, Lata;->h:J

    .line 623
    .line 624
    invoke-static {v0, v1}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 625
    .line 626
    .line 627
    move-result-object v0

    .line 628
    invoke-interface {v2, v0}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 629
    .line 630
    .line 631
    move-result v0

    .line 632
    if-eqz v0, :cond_a

    .line 633
    .line 634
    goto :goto_3

    .line 635
    :cond_a
    move v3, v4

    .line 636
    :cond_b
    invoke-static {v3}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 637
    .line 638
    .line 639
    move-result-object p0

    .line 640
    goto :goto_5

    .line 641
    :cond_c
    :goto_4
    sget-object p0, Lactx;->a:Lactx;

    .line 642
    .line 643
    :goto_5
    return-object p0

    .line 644
    nop

    .line 645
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
