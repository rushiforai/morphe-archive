.class public final synthetic Lixb;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lwqz;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:I

.field public final synthetic b:Ljava/lang/Object;

.field public final synthetic c:Ljava/lang/Object;

.field public final synthetic d:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(ILkbf;Ljava/lang/String;Ljava/lang/String;I)V
    .locals 0

    .line 1
    iput p5, p0, Lixb;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput p1, p0, Lixb;->a:I

    .line 7
    .line 8
    iput-object p2, p0, Lixb;->b:Ljava/lang/Object;

    .line 9
    .line 10
    iput-object p3, p0, Lixb;->c:Ljava/lang/Object;

    .line 11
    .line 12
    iput-object p4, p0, Lixb;->d:Ljava/lang/Object;

    .line 13
    .line 14
    return-void
.end method

.method public synthetic constructor <init>(Lmaw;ILlty;Landroid/content/Context;I)V
    .locals 0

    .line 15
    iput p5, p0, Lixb;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lixb;->d:Ljava/lang/Object;

    iput p2, p0, Lixb;->a:I

    iput-object p3, p0, Lixb;->c:Ljava/lang/Object;

    iput-object p4, p0, Lixb;->b:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Lovu;ILjava/lang/String;Ljava/lang/String;I)V
    .locals 0

    .line 16
    iput p5, p0, Lixb;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lixb;->b:Ljava/lang/Object;

    iput p2, p0, Lixb;->a:I

    iput-object p3, p0, Lixb;->c:Ljava/lang/Object;

    iput-object p4, p0, Lixb;->d:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Lvim;Lall;ILbmr;I)V
    .locals 0

    .line 17
    iput p5, p0, Lixb;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lixb;->d:Ljava/lang/Object;

    iput-object p2, p0, Lixb;->b:Ljava/lang/Object;

    iput p3, p0, Lixb;->a:I

    iput-object p4, p0, Lixb;->c:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final apply(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 13

    .line 1
    iget v0, p0, Lixb;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x4

    .line 4
    const/4 v2, 0x0

    .line 5
    if-eqz v0, :cond_12

    .line 6
    .line 7
    const/4 v3, 0x1

    .line 8
    if-eq v0, v3, :cond_f

    .line 9
    .line 10
    const/4 v4, 0x2

    .line 11
    if-eq v0, v4, :cond_e

    .line 12
    .line 13
    const/4 v5, 0x3

    .line 14
    if-eq v0, v5, :cond_6

    .line 15
    .line 16
    iget-object v0, p0, Lixb;->d:Ljava/lang/Object;

    .line 17
    .line 18
    check-cast p1, Layk;

    .line 19
    .line 20
    check-cast v0, Lvim;

    .line 21
    .line 22
    iput-object p1, v0, Lvim;->h:Layk;

    .line 23
    .line 24
    if-eqz p1, :cond_5

    .line 25
    .line 26
    iget-object v3, p0, Lixb;->b:Ljava/lang/Object;

    .line 27
    .line 28
    new-instance v5, Lamu;

    .line 29
    .line 30
    invoke-direct {v5}, Lamu;-><init>()V

    .line 31
    .line 32
    .line 33
    iget-object v6, v0, Lvim;->f:Landroid/util/Size;

    .line 34
    .line 35
    iget-object v7, v5, Lamu;->a:Larz;

    .line 36
    .line 37
    sget-object v8, Larq;->M:Laqw;

    .line 38
    .line 39
    invoke-virtual {v7, v8, v6}, Larz;->c(Laqw;Ljava/lang/Object;)V

    .line 40
    .line 41
    .line 42
    sget-object v7, Landroid/hardware/camera2/CaptureRequest;->CONTROL_AE_TARGET_FPS_RANGE:Landroid/hardware/camera2/CaptureRequest$Key;

    .line 43
    .line 44
    new-instance v8, Landroid/util/Range;

    .line 45
    .line 46
    iget v9, v0, Lvim;->g:I

    .line 47
    .line 48
    invoke-static {v9}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 49
    .line 50
    .line 51
    move-result-object v9

    .line 52
    iget v10, v0, Lvim;->g:I

    .line 53
    .line 54
    invoke-static {v10}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 55
    .line 56
    .line 57
    move-result-object v10

    .line 58
    invoke-direct {v8, v9, v10}, Landroid/util/Range;-><init>(Ljava/lang/Comparable;Ljava/lang/Comparable;)V

    .line 59
    .line 60
    .line 61
    invoke-static {v7, v8, v5}, Ljz;->X(Landroid/hardware/camera2/CaptureRequest$Key;Ljava/lang/Object;Lalg;)V

    .line 62
    .line 63
    .line 64
    sget-object v7, Landroid/hardware/camera2/CaptureRequest;->LENS_OPTICAL_STABILIZATION_MODE:Landroid/hardware/camera2/CaptureRequest$Key;

    .line 65
    .line 66
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 67
    .line 68
    .line 69
    move-result-object v8

    .line 70
    invoke-static {v7, v8, v5}, Ljz;->X(Landroid/hardware/camera2/CaptureRequest$Key;Ljava/lang/Object;Lalg;)V

    .line 71
    .line 72
    .line 73
    sget-object v7, Landroid/hardware/camera2/CaptureRequest;->CONTROL_VIDEO_STABILIZATION_MODE:Landroid/hardware/camera2/CaptureRequest$Key;

    .line 74
    .line 75
    invoke-static {v7, v8, v5}, Ljz;->X(Landroid/hardware/camera2/CaptureRequest$Key;Ljava/lang/Object;Lalg;)V

    .line 76
    .line 77
    .line 78
    invoke-virtual {v5}, Lamu;->c()Lamx;

    .line 79
    .line 80
    .line 81
    move-result-object v5

    .line 82
    const/4 v7, 0x0

    .line 83
    if-eqz v3, :cond_3

    .line 84
    .line 85
    iget v9, p0, Lixb;->a:I

    .line 86
    .line 87
    new-instance v10, Laln;

    .line 88
    .line 89
    invoke-direct {v10}, Laln;-><init>()V

    .line 90
    .line 91
    .line 92
    sget-object v11, Laxm;->a:Laxm;

    .line 93
    .line 94
    new-instance v12, Laxo;

    .line 95
    .line 96
    invoke-direct {v12, v6}, Laxo;-><init>(Landroid/util/Size;)V

    .line 97
    .line 98
    .line 99
    new-instance v6, Laxn;

    .line 100
    .line 101
    invoke-direct {v6, v11, v12}, Laxn;-><init>(Laxm;Laxo;)V

    .line 102
    .line 103
    .line 104
    invoke-virtual {v10, v6}, Laln;->e(Laxn;)V

    .line 105
    .line 106
    .line 107
    iget-object v6, v10, Laln;->a:Larz;

    .line 108
    .line 109
    sget-object v11, Larq;->J:Laqw;

    .line 110
    .line 111
    invoke-static {v9}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 112
    .line 113
    .line 114
    move-result-object v9

    .line 115
    invoke-virtual {v6, v11, v9}, Larz;->c(Laqw;Ljava/lang/Object;)V

    .line 116
    .line 117
    .line 118
    sget-object v9, Larm;->d:Laqw;

    .line 119
    .line 120
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 121
    .line 122
    .line 123
    move-result-object v4

    .line 124
    invoke-virtual {v6, v9, v4}, Larz;->c(Laqw;Ljava/lang/Object;)V

    .line 125
    .line 126
    .line 127
    sget-object v4, Larm;->a:Laqw;

    .line 128
    .line 129
    invoke-virtual {v6, v4, v8}, Larz;->c(Laqw;Ljava/lang/Object;)V

    .line 130
    .line 131
    .line 132
    sget-object v4, Landroid/hardware/camera2/CaptureRequest;->CONTROL_AE_TARGET_FPS_RANGE:Landroid/hardware/camera2/CaptureRequest$Key;

    .line 133
    .line 134
    new-instance v6, Landroid/util/Range;

    .line 135
    .line 136
    iget v9, v0, Lvim;->g:I

    .line 137
    .line 138
    invoke-static {v9}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 139
    .line 140
    .line 141
    move-result-object v9

    .line 142
    iget v11, v0, Lvim;->g:I

    .line 143
    .line 144
    invoke-static {v11}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 145
    .line 146
    .line 147
    move-result-object v11

    .line 148
    invoke-direct {v6, v9, v11}, Landroid/util/Range;-><init>(Ljava/lang/Comparable;Ljava/lang/Comparable;)V

    .line 149
    .line 150
    .line 151
    invoke-static {v4, v6, v10}, Ljz;->X(Landroid/hardware/camera2/CaptureRequest$Key;Ljava/lang/Object;Lalg;)V

    .line 152
    .line 153
    .line 154
    sget-object v4, Landroid/hardware/camera2/CaptureRequest;->LENS_OPTICAL_STABILIZATION_MODE:Landroid/hardware/camera2/CaptureRequest$Key;

    .line 155
    .line 156
    invoke-static {v4, v8, v10}, Ljz;->X(Landroid/hardware/camera2/CaptureRequest$Key;Ljava/lang/Object;Lalg;)V

    .line 157
    .line 158
    .line 159
    sget-object v4, Landroid/hardware/camera2/CaptureRequest;->CONTROL_VIDEO_STABILIZATION_MODE:Landroid/hardware/camera2/CaptureRequest$Key;

    .line 160
    .line 161
    invoke-static {v4, v8, v10}, Ljz;->X(Landroid/hardware/camera2/CaptureRequest$Key;Ljava/lang/Object;Lalg;)V

    .line 162
    .line 163
    .line 164
    invoke-virtual {v10}, Laln;->c()Larm;

    .line 165
    .line 166
    .line 167
    move-result-object v4

    .line 168
    invoke-static {v4}, Larp;->c(Larq;)V

    .line 169
    .line 170
    .line 171
    invoke-virtual {v4}, Larm;->Q()I

    .line 172
    .line 173
    .line 174
    move-result v6

    .line 175
    if-ne v6, v1, :cond_0

    .line 176
    .line 177
    sget-object v1, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 178
    .line 179
    invoke-virtual {v4, v1}, Larm;->I(Ljava/lang/Boolean;)Ljava/lang/Boolean;

    .line 180
    .line 181
    .line 182
    move-result-object v1

    .line 183
    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 184
    .line 185
    .line 186
    move-result v1

    .line 187
    if-eqz v1, :cond_0

    .line 188
    .line 189
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 190
    .line 191
    const-string p1, "setOutputImageRotationEnabled(true) is not supported when PRIVATE format is used."

    .line 192
    .line 193
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 194
    .line 195
    .line 196
    throw p0

    .line 197
    :cond_0
    new-instance v1, Lalq;

    .line 198
    .line 199
    invoke-direct {v1, v4}, Lalq;-><init>(Larm;)V

    .line 200
    .line 201
    .line 202
    iput-object v1, v0, Lvim;->i:Lalq;

    .line 203
    .line 204
    iget-object v1, v0, Lvim;->i:Lalq;

    .line 205
    .line 206
    iget-object v4, v0, Lvim;->b:Ljava/util/concurrent/ExecutorService;

    .line 207
    .line 208
    iget-object v6, v1, Lalq;->a:Ljava/lang/Object;

    .line 209
    .line 210
    monitor-enter v6

    .line 211
    :try_start_0
    iget-object v8, v1, Lalq;->b:Lals;

    .line 212
    .line 213
    if-eqz v8, :cond_1

    .line 214
    .line 215
    new-instance v9, Lalk;

    .line 216
    .line 217
    invoke-direct {v9, v3}, Lalk;-><init>(Lall;)V

    .line 218
    .line 219
    .line 220
    invoke-virtual {v8, v4, v9}, Lals;->j(Ljava/util/concurrent/Executor;Lall;)V

    .line 221
    .line 222
    .line 223
    :cond_1
    iget-object v8, v1, Lalq;->d:Lall;

    .line 224
    .line 225
    if-nez v8, :cond_2

    .line 226
    .line 227
    invoke-virtual {v1}, Lans;->J()V

    .line 228
    .line 229
    .line 230
    :cond_2
    iput-object v4, v1, Lalq;->c:Ljava/util/concurrent/Executor;

    .line 231
    .line 232
    iput-object v3, v1, Lalq;->d:Lall;

    .line 233
    .line 234
    monitor-exit v6

    .line 235
    goto :goto_1

    .line 236
    :goto_0
    monitor-exit v6
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 237
    throw p0

    .line 238
    :catchall_0
    move-exception v0

    .line 239
    move-object p0, v0

    .line 240
    goto :goto_0

    .line 241
    :cond_3
    iput-object v7, v0, Lvim;->i:Lalq;

    .line 242
    .line 243
    :goto_1
    invoke-virtual {p1}, Layk;->c()V

    .line 244
    .line 245
    .line 246
    new-instance v1, Ljava/util/LinkedHashSet;

    .line 247
    .line 248
    invoke-direct {v1}, Ljava/util/LinkedHashSet;-><init>()V

    .line 249
    .line 250
    .line 251
    invoke-static {v2, v1}, Laki;->d(ILjava/util/LinkedHashSet;)V

    .line 252
    .line 253
    .line 254
    invoke-static {v1, v7, v7}, Laki;->c(Ljava/util/LinkedHashSet;Ljava/lang/String;Ljava/lang/Integer;)Laku;

    .line 255
    .line 256
    .line 257
    move-result-object v1

    .line 258
    new-instance v3, Ljava/util/ArrayList;

    .line 259
    .line 260
    invoke-direct {v3}, Ljava/util/ArrayList;-><init>()V

    .line 261
    .line 262
    .line 263
    invoke-interface {v3, v5}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 264
    .line 265
    .line 266
    iget-object v4, v0, Lvim;->i:Lalq;

    .line 267
    .line 268
    if-eqz v4, :cond_4

    .line 269
    .line 270
    invoke-interface {v3, v4}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 271
    .line 272
    .line 273
    :cond_4
    iget-object v4, v0, Lvim;->e:Lcdh;

    .line 274
    .line 275
    new-array v2, v2, [Lans;

    .line 276
    .line 277
    invoke-interface {v3, v2}, Ljava/util/List;->toArray([Ljava/lang/Object;)[Ljava/lang/Object;

    .line 278
    .line 279
    .line 280
    move-result-object v2

    .line 281
    check-cast v2, [Lans;

    .line 282
    .line 283
    invoke-virtual {p1, v4, v1, v2}, Layk;->a(Lcdh;Laku;[Lans;)Lakj;

    .line 284
    .line 285
    .line 286
    move-result-object p1

    .line 287
    move-object v1, p1

    .line 288
    check-cast v1, Landroidx/camera/lifecycle/LifecycleCamera;

    .line 289
    .line 290
    iget-object v1, v1, Landroidx/camera/lifecycle/LifecycleCamera;->c:Lavj;

    .line 291
    .line 292
    invoke-interface {p1}, Lakj;->a()Laks;

    .line 293
    .line 294
    .line 295
    move-result-object p1

    .line 296
    invoke-interface {p1}, Laks;->i()Lcdo;

    .line 297
    .line 298
    .line 299
    move-result-object v2

    .line 300
    new-instance v3, Lvil;

    .line 301
    .line 302
    iget-object v1, v1, Lavj;->a:Laph;

    .line 303
    .line 304
    iget-object v1, v1, Laph;->b:Lape;

    .line 305
    .line 306
    invoke-direct {v3, v0, v1, p1}, Lvil;-><init>(Lvim;Lakl;Laks;)V

    .line 307
    .line 308
    .line 309
    invoke-virtual {v2, v4, v3}, Lcdo;->f(Lcdh;Lcds;)V

    .line 310
    .line 311
    .line 312
    iget-object p0, p0, Lixb;->c:Ljava/lang/Object;

    .line 313
    .line 314
    invoke-interface {p0, v5}, Lbmr;->accept(Ljava/lang/Object;)V

    .line 315
    .line 316
    .line 317
    return-object v7

    .line 318
    :cond_5
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 319
    .line 320
    const-string p1, "CameraProvider is null."

    .line 321
    .line 322
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 323
    .line 324
    .line 325
    throw p0

    .line 326
    :cond_6
    check-cast p1, Leqs;

    .line 327
    .line 328
    iget-object p1, p1, Leqs;->a:Lwyx;

    .line 329
    .line 330
    sget-object v0, Losv;->a:Lxhg;

    .line 331
    .line 332
    invoke-virtual {p1}, Lwyx;->isEmpty()Z

    .line 333
    .line 334
    .line 335
    move-result v0

    .line 336
    if-eqz v0, :cond_7

    .line 337
    .line 338
    sget-object p0, Losv;->b:Locc;

    .line 339
    .line 340
    const-string p1, "Response has no replies"

    .line 341
    .line 342
    invoke-virtual {p0, p1}, Locc;->a(Ljava/lang/String;)V

    .line 343
    .line 344
    .line 345
    sget-object p0, Lovw;->b:Lovw;

    .line 346
    .line 347
    invoke-static {p0}, Losv;->h(Lovw;)Lwyx;

    .line 348
    .line 349
    .line 350
    move-result-object v7

    .line 351
    return-object v7

    .line 352
    :cond_7
    iget v0, p0, Lixb;->a:I

    .line 353
    .line 354
    invoke-virtual {p1}, Lwyx;->size()I

    .line 355
    .line 356
    .line 357
    sget-object v4, Losv;->b:Locc;

    .line 358
    .line 359
    invoke-virtual {p1}, Lwyx;->size()I

    .line 360
    .line 361
    .line 362
    move-result v5

    .line 363
    new-instance v6, Ljava/lang/StringBuilder;

    .line 364
    .line 365
    const-string v7, "onNext() with "

    .line 366
    .line 367
    invoke-direct {v6, v7}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 368
    .line 369
    .line 370
    invoke-virtual {v6, v5}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 371
    .line 372
    .line 373
    const-string v5, " replies (budget="

    .line 374
    .line 375
    invoke-virtual {v6, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 376
    .line 377
    .line 378
    invoke-virtual {v6, v0}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 379
    .line 380
    .line 381
    const/16 v0, 0x29

    .line 382
    .line 383
    invoke-virtual {v6, v0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 384
    .line 385
    .line 386
    invoke-virtual {v6}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 387
    .line 388
    .line 389
    move-result-object v0

    .line 390
    invoke-virtual {v4, v0}, Locc;->a(Ljava/lang/String;)V

    .line 391
    .line 392
    .line 393
    new-instance v0, Lwys;

    .line 394
    .line 395
    invoke-direct {v0, v1}, Lwym;-><init>(I)V

    .line 396
    .line 397
    .line 398
    invoke-interface {p1}, Ljava/util/List;->size()I

    .line 399
    .line 400
    .line 401
    move-result v1

    .line 402
    move v5, v2

    .line 403
    :goto_2
    if-ge v5, v1, :cond_a

    .line 404
    .line 405
    invoke-interface {p1, v5}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 406
    .line 407
    .line 408
    move-result-object v6

    .line 409
    check-cast v6, Leqp;

    .line 410
    .line 411
    iget-object v6, v6, Leqp;->a:Ljava/lang/String;

    .line 412
    .line 413
    invoke-static {v6}, Loth;->c(Ljava/lang/String;)Lj$/util/Optional;

    .line 414
    .line 415
    .line 416
    move-result-object v7

    .line 417
    invoke-virtual {v7}, Lj$/util/Optional;->isPresent()Z

    .line 418
    .line 419
    .line 420
    move-result v8

    .line 421
    if-eqz v8, :cond_8

    .line 422
    .line 423
    invoke-virtual {v7}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 424
    .line 425
    .line 426
    move-result-object v7

    .line 427
    check-cast v7, Ljava/lang/Boolean;

    .line 428
    .line 429
    invoke-virtual {v7}, Ljava/lang/Boolean;->booleanValue()Z

    .line 430
    .line 431
    .line 432
    move-result v7

    .line 433
    if-eqz v7, :cond_9

    .line 434
    .line 435
    :cond_8
    const-string v3, "<answer>"

    .line 436
    .line 437
    const-string v7, "</answer>"

    .line 438
    .line 439
    invoke-static {v6, v3, v7}, Loth;->b(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Lwyx;

    .line 440
    .line 441
    .line 442
    move-result-object v3

    .line 443
    invoke-static {v3}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 444
    .line 445
    .line 446
    move-result-object v3

    .line 447
    new-instance v6, Lnuz;

    .line 448
    .line 449
    const/16 v7, 0xc

    .line 450
    .line 451
    invoke-direct {v6, v7}, Lnuz;-><init>(I)V

    .line 452
    .line 453
    .line 454
    invoke-interface {v3, v6}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    .line 455
    .line 456
    .line 457
    move-result-object v3

    .line 458
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 459
    .line 460
    .line 461
    new-instance v6, Lmap;

    .line 462
    .line 463
    const/16 v7, 0x14

    .line 464
    .line 465
    invoke-direct {v6, v0, v7}, Lmap;-><init>(Ljava/lang/Object;I)V

    .line 466
    .line 467
    .line 468
    invoke-interface {v3, v6}, Lj$/util/stream/Stream;->forEach(Ljava/util/function/Consumer;)V

    .line 469
    .line 470
    .line 471
    move v3, v2

    .line 472
    :cond_9
    add-int/lit8 v5, v5, 0x1

    .line 473
    .line 474
    goto :goto_2

    .line 475
    :cond_a
    invoke-virtual {v0}, Lwys;->g()Lwyx;

    .line 476
    .line 477
    .line 478
    move-result-object p1

    .line 479
    invoke-static {p1}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 480
    .line 481
    .line 482
    move-result-object p1

    .line 483
    invoke-interface {p1}, Lj$/util/stream/Stream;->distinct()Lj$/util/stream/Stream;

    .line 484
    .line 485
    .line 486
    move-result-object p1

    .line 487
    sget-object v0, Lwwd;->a:Lj$/util/stream/Collector;

    .line 488
    .line 489
    invoke-interface {p1, v0}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 490
    .line 491
    .line 492
    move-result-object p1

    .line 493
    check-cast p1, Lwyx;

    .line 494
    .line 495
    invoke-virtual {p1}, Lwyx;->isEmpty()Z

    .line 496
    .line 497
    .line 498
    move-result v1

    .line 499
    if-eqz v1, :cond_c

    .line 500
    .line 501
    if-eqz v3, :cond_b

    .line 502
    .line 503
    const-string p0, "Results blocked"

    .line 504
    .line 505
    invoke-virtual {v4, p0}, Locc;->a(Ljava/lang/String;)V

    .line 506
    .line 507
    .line 508
    sget-object p0, Lovw;->s:Lovw;

    .line 509
    .line 510
    invoke-static {p0}, Losv;->h(Lovw;)Lwyx;

    .line 511
    .line 512
    .line 513
    move-result-object v7

    .line 514
    return-object v7

    .line 515
    :cond_b
    const-string p0, "No results after extraction"

    .line 516
    .line 517
    invoke-virtual {v4, p0}, Locc;->a(Ljava/lang/String;)V

    .line 518
    .line 519
    .line 520
    sget-object p0, Lovw;->b:Lovw;

    .line 521
    .line 522
    invoke-static {p0}, Losv;->h(Lovw;)Lwyx;

    .line 523
    .line 524
    .line 525
    move-result-object v7

    .line 526
    return-object v7

    .line 527
    :cond_c
    iget-object v1, p0, Lixb;->c:Ljava/lang/Object;

    .line 528
    .line 529
    invoke-static {p1}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 530
    .line 531
    .line 532
    move-result-object p1

    .line 533
    new-instance v3, Lndx;

    .line 534
    .line 535
    const/16 v5, 0xa

    .line 536
    .line 537
    invoke-direct {v3, v1, v5}, Lndx;-><init>(Ljava/lang/Object;I)V

    .line 538
    .line 539
    .line 540
    invoke-interface {p1, v3}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    .line 541
    .line 542
    .line 543
    move-result-object p1

    .line 544
    invoke-interface {p1, v0}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 545
    .line 546
    .line 547
    move-result-object p1

    .line 548
    check-cast p1, Lwyx;

    .line 549
    .line 550
    invoke-virtual {p1}, Lwyx;->isEmpty()Z

    .line 551
    .line 552
    .line 553
    move-result v1

    .line 554
    if-eqz v1, :cond_d

    .line 555
    .line 556
    const-string p0, "No results after filtering same with request"

    .line 557
    .line 558
    invoke-virtual {v4, p0}, Locc;->a(Ljava/lang/String;)V

    .line 559
    .line 560
    .line 561
    sget-object p0, Lovw;->c:Lovw;

    .line 562
    .line 563
    invoke-static {p0}, Losv;->h(Lovw;)Lwyx;

    .line 564
    .line 565
    .line 566
    move-result-object v7

    .line 567
    return-object v7

    .line 568
    :cond_d
    iget-object v6, p0, Lixb;->d:Ljava/lang/Object;

    .line 569
    .line 570
    iget-object v4, p0, Lixb;->b:Ljava/lang/Object;

    .line 571
    .line 572
    new-instance v5, Ljava/util/concurrent/atomic/AtomicInteger;

    .line 573
    .line 574
    invoke-direct {v5, v2}, Ljava/util/concurrent/atomic/AtomicInteger;-><init>(I)V

    .line 575
    .line 576
    .line 577
    invoke-static {p1}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 578
    .line 579
    .line 580
    move-result-object p0

    .line 581
    new-instance v3, Lfun;

    .line 582
    .line 583
    const/4 v7, 0x4

    .line 584
    const/4 v8, 0x0

    .line 585
    invoke-direct/range {v3 .. v8}, Lfun;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 586
    .line 587
    .line 588
    invoke-interface {p0, v3}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 589
    .line 590
    .line 591
    move-result-object p0

    .line 592
    invoke-interface {p0, v0}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 593
    .line 594
    .line 595
    move-result-object p0

    .line 596
    move-object v7, p0

    .line 597
    check-cast v7, Lwyx;

    .line 598
    .line 599
    return-object v7

    .line 600
    :cond_e
    check-cast p1, Ljava/lang/RuntimeException;

    .line 601
    .line 602
    sget-object v0, Lxxt;->e:Lxxt;

    .line 603
    .line 604
    invoke-static {v0}, Lwrk;->i(Ljava/lang/Object;)Lwrk;

    .line 605
    .line 606
    .line 607
    move-result-object v0

    .line 608
    iget v1, p0, Lixb;->a:I

    .line 609
    .line 610
    iget-object v2, p0, Lixb;->d:Ljava/lang/Object;

    .line 611
    .line 612
    sget-object v3, Lwpr;->a:Lwpr;

    .line 613
    .line 614
    check-cast v2, Lmaw;

    .line 615
    .line 616
    invoke-virtual {v2, v1, v0, v3}, Lmaw;->n(ILwrk;Lwrk;)V

    .line 617
    .line 618
    .line 619
    iget-object v0, p0, Lixb;->c:Ljava/lang/Object;

    .line 620
    .line 621
    invoke-interface {v0}, Llty;->bh()V

    .line 622
    .line 623
    .line 624
    iget-object p0, p0, Lixb;->b:Ljava/lang/Object;

    .line 625
    .line 626
    check-cast p0, Landroid/content/Context;

    .line 627
    .line 628
    invoke-static {p0, p1}, Lotv;->w(Landroid/content/Context;Ljava/lang/Throwable;)V

    .line 629
    .line 630
    .line 631
    throw p1

    .line 632
    :cond_f
    check-cast p1, Ljava/lang/Boolean;

    .line 633
    .line 634
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 635
    .line 636
    .line 637
    move-result p1

    .line 638
    if-nez p1, :cond_10

    .line 639
    .line 640
    sget-object v7, Lxed;->a:Lwyx;

    .line 641
    .line 642
    goto :goto_5

    .line 643
    :cond_10
    new-instance p1, Lwys;

    .line 644
    .line 645
    invoke-direct {p1, v1}, Lwym;-><init>(I)V

    .line 646
    .line 647
    .line 648
    move v5, v2

    .line 649
    :goto_3
    iget v4, p0, Lixb;->a:I

    .line 650
    .line 651
    if-ge v5, v4, :cond_11

    .line 652
    .line 653
    iget-object v0, p0, Lixb;->d:Ljava/lang/Object;

    .line 654
    .line 655
    iget-object v1, p0, Lixb;->c:Ljava/lang/Object;

    .line 656
    .line 657
    move-object v2, v1

    .line 658
    iget-object v1, p0, Lixb;->b:Ljava/lang/Object;

    .line 659
    .line 660
    new-instance v6, Lkbi;

    .line 661
    .line 662
    move-object v3, v0

    .line 663
    new-instance v0, Liwz;

    .line 664
    .line 665
    check-cast v2, Ljava/lang/String;

    .line 666
    .line 667
    check-cast v3, Ljava/lang/String;

    .line 668
    .line 669
    invoke-direct/range {v0 .. v5}, Liwz;-><init>(Lkbf;Ljava/lang/String;Ljava/lang/String;II)V

    .line 670
    .line 671
    .line 672
    const-string v1, "browsing_history"

    .line 673
    .line 674
    invoke-direct {v6, v0, v1}, Lkbi;-><init>(Lkbk;Ljava/lang/String;)V

    .line 675
    .line 676
    .line 677
    invoke-virtual {p1, v6}, Lwys;->h(Ljava/lang/Object;)V

    .line 678
    .line 679
    .line 680
    add-int/lit8 v5, v5, 0x1

    .line 681
    .line 682
    goto :goto_3

    .line 683
    :cond_11
    invoke-virtual {p1}, Lwys;->g()Lwyx;

    .line 684
    .line 685
    .line 686
    move-result-object v7

    .line 687
    goto :goto_5

    .line 688
    :cond_12
    check-cast p1, Ljava/lang/Boolean;

    .line 689
    .line 690
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 691
    .line 692
    .line 693
    move-result p1

    .line 694
    if-nez p1, :cond_13

    .line 695
    .line 696
    sget-object v7, Lxed;->a:Lwyx;

    .line 697
    .line 698
    goto :goto_5

    .line 699
    :cond_13
    new-instance p1, Lwys;

    .line 700
    .line 701
    invoke-direct {p1, v1}, Lwym;-><init>(I)V

    .line 702
    .line 703
    .line 704
    move v5, v2

    .line 705
    :goto_4
    iget v4, p0, Lixb;->a:I

    .line 706
    .line 707
    if-ge v5, v4, :cond_14

    .line 708
    .line 709
    iget-object v0, p0, Lixb;->d:Ljava/lang/Object;

    .line 710
    .line 711
    iget-object v1, p0, Lixb;->c:Ljava/lang/Object;

    .line 712
    .line 713
    move-object v2, v1

    .line 714
    iget-object v1, p0, Lixb;->b:Ljava/lang/Object;

    .line 715
    .line 716
    new-instance v6, Lkbi;

    .line 717
    .line 718
    move-object v3, v0

    .line 719
    new-instance v0, Lixd;

    .line 720
    .line 721
    check-cast v2, Ljava/lang/String;

    .line 722
    .line 723
    check-cast v3, Ljava/lang/String;

    .line 724
    .line 725
    invoke-direct/range {v0 .. v5}, Lixd;-><init>(Lkbf;Ljava/lang/String;Ljava/lang/String;II)V

    .line 726
    .line 727
    .line 728
    const-string v1, "nesta"

    .line 729
    .line 730
    invoke-direct {v6, v0, v1}, Lkbi;-><init>(Lkbk;Ljava/lang/String;)V

    .line 731
    .line 732
    .line 733
    invoke-virtual {p1, v6}, Lwys;->h(Ljava/lang/Object;)V

    .line 734
    .line 735
    .line 736
    add-int/lit8 v5, v5, 0x1

    .line 737
    .line 738
    goto :goto_4

    .line 739
    :cond_14
    invoke-virtual {p1}, Lwys;->g()Lwyx;

    .line 740
    .line 741
    .line 742
    move-result-object v7

    .line 743
    :goto_5
    return-object v7
.end method
