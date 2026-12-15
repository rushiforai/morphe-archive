.class public final Lafu;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final c:Lagq;


# instance fields
.field public final a:Laeu;

.field public final b:Lzpm;

.field private final d:Lzm;

.field private final e:Lsl;

.field private final f:Laxn;

.field private final g:Lcsv;

.field private final h:Lmbk;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    new-instance v0, Lagq;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lafu;->c:Lagq;

    .line 7
    .line 8
    return-void
.end method

.method public constructor <init>(Laeu;Laxn;Lcsv;Lagq;Lsl;Lmbk;Lzm;Lzpm;)V
    .locals 1

    .line 1
    const-string v0, "cameraErrorListener"

    .line 2
    .line 3
    invoke-static {p2, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v0, "timeSource"

    .line 7
    .line 8
    invoke-static {p4, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    const-string p4, "devicePolicyManager"

    .line 12
    .line 13
    invoke-static {p5, p4}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 14
    .line 15
    .line 16
    const-string p4, "audioRestrictionController"

    .line 17
    .line 18
    invoke-static {p6, p4}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 19
    .line 20
    .line 21
    const-string p4, "threads"

    .line 22
    .line 23
    invoke-static {p8, p4}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 24
    .line 25
    .line 26
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 27
    .line 28
    .line 29
    iput-object p1, p0, Lafu;->a:Laeu;

    .line 30
    .line 31
    iput-object p2, p0, Lafu;->f:Laxn;

    .line 32
    .line 33
    iput-object p3, p0, Lafu;->g:Lcsv;

    .line 34
    .line 35
    iput-object p5, p0, Lafu;->e:Lsl;

    .line 36
    .line 37
    iput-object p6, p0, Lafu;->h:Lmbk;

    .line 38
    .line 39
    iput-object p7, p0, Lafu;->d:Lzm;

    .line 40
    .line 41
    iput-object p8, p0, Lafu;->b:Lzpm;

    .line 42
    .line 43
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/String;Ladm;Lacxs;Ladco;Lacvx;)Ljava/lang/Object;
    .locals 29

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    move-object/from16 v2, p5

    .line 6
    .line 7
    instance-of v3, v2, Laft;

    .line 8
    .line 9
    if-eqz v3, :cond_0

    .line 10
    .line 11
    move-object v3, v2

    .line 12
    check-cast v3, Laft;

    .line 13
    .line 14
    iget v4, v3, Laft;->m:I

    .line 15
    .line 16
    const/high16 v5, -0x80000000

    .line 17
    .line 18
    and-int v6, v4, v5

    .line 19
    .line 20
    if-eqz v6, :cond_0

    .line 21
    .line 22
    sub-int/2addr v4, v5

    .line 23
    iput v4, v3, Laft;->m:I

    .line 24
    .line 25
    goto :goto_0

    .line 26
    :cond_0
    new-instance v3, Laft;

    .line 27
    .line 28
    invoke-direct {v3, v0, v2}, Laft;-><init>(Lafu;Lacvx;)V

    .line 29
    .line 30
    .line 31
    :goto_0
    iget-object v2, v3, Laft;->k:Ljava/lang/Object;

    .line 32
    .line 33
    sget-object v4, Lacwf;->a:Lacwf;

    .line 34
    .line 35
    iget v5, v3, Laft;->m:I

    .line 36
    .line 37
    const/16 v6, 0xd

    .line 38
    .line 39
    const/4 v7, 0x2

    .line 40
    const/4 v8, 0x3

    .line 41
    const/4 v9, 0x0

    .line 42
    const/4 v10, 0x1

    .line 43
    if-eqz v5, :cond_4

    .line 44
    .line 45
    if-eq v5, v10, :cond_3

    .line 46
    .line 47
    if-eq v5, v7, :cond_2

    .line 48
    .line 49
    if-ne v5, v8, :cond_1

    .line 50
    .line 51
    iget-boolean v1, v3, Laft;->j:Z

    .line 52
    .line 53
    iget-wide v11, v3, Laft;->h:J

    .line 54
    .line 55
    iget-boolean v1, v3, Laft;->i:Z

    .line 56
    .line 57
    iget-wide v11, v3, Laft;->g:J

    .line 58
    .line 59
    iget-object v1, v3, Laft;->f:Ljava/lang/Object;

    .line 60
    .line 61
    iget-object v1, v3, Laft;->e:Ljava/lang/Object;

    .line 62
    .line 63
    iget-object v1, v3, Laft;->p:Lacr;

    .line 64
    .line 65
    iget-object v5, v3, Laft;->d:Ljava/lang/Object;

    .line 66
    .line 67
    iget-object v13, v3, Laft;->o:Lacyv;

    .line 68
    .line 69
    iget-object v14, v3, Laft;->c:Ljava/lang/Object;

    .line 70
    .line 71
    iget-object v15, v3, Laft;->b:Ljava/lang/Object;

    .line 72
    .line 73
    iget-object v8, v3, Laft;->a:Ljava/lang/Object;

    .line 74
    .line 75
    iget-object v7, v3, Laft;->n:Ljava/lang/String;

    .line 76
    .line 77
    :try_start_0
    invoke-static {v2}, Lacsp;->P(Ljava/lang/Object;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 78
    .line 79
    .line 80
    move-object v9, v14

    .line 81
    move-object v14, v4

    .line 82
    move-object v4, v9

    .line 83
    move v9, v10

    .line 84
    move-object/from16 v26, v15

    .line 85
    .line 86
    move-object v15, v1

    .line 87
    move-object v1, v13

    .line 88
    move-object v13, v7

    .line 89
    move-wide/from16 v27, v11

    .line 90
    .line 91
    move-object v11, v2

    .line 92
    move v2, v6

    .line 93
    move-object v6, v8

    .line 94
    move-wide/from16 v7, v27

    .line 95
    .line 96
    move-object/from16 v12, v26

    .line 97
    .line 98
    goto/16 :goto_c

    .line 99
    .line 100
    :cond_1
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 101
    .line 102
    const-string v1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 103
    .line 104
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 105
    .line 106
    .line 107
    throw v0

    .line 108
    :cond_2
    iget-wide v7, v3, Laft;->g:J

    .line 109
    .line 110
    iget-object v1, v3, Laft;->p:Lacr;

    .line 111
    .line 112
    iget-object v5, v3, Laft;->d:Ljava/lang/Object;

    .line 113
    .line 114
    iget-object v11, v3, Laft;->o:Lacyv;

    .line 115
    .line 116
    iget-object v12, v3, Laft;->c:Ljava/lang/Object;

    .line 117
    .line 118
    iget-object v13, v3, Laft;->b:Ljava/lang/Object;

    .line 119
    .line 120
    iget-object v14, v3, Laft;->a:Ljava/lang/Object;

    .line 121
    .line 122
    iget-object v15, v3, Laft;->n:Ljava/lang/String;

    .line 123
    .line 124
    :try_start_1
    invoke-static {v2}, Lacsp;->P(Ljava/lang/Object;)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 125
    .line 126
    .line 127
    move-object/from16 v26, v13

    .line 128
    .line 129
    move-object v13, v11

    .line 130
    move-object/from16 v27, v14

    .line 131
    .line 132
    move-object v14, v12

    .line 133
    move-wide v11, v7

    .line 134
    move-object/from16 v8, v27

    .line 135
    .line 136
    move-object v7, v15

    .line 137
    move-object/from16 v15, v26

    .line 138
    .line 139
    goto/16 :goto_3

    .line 140
    .line 141
    :cond_3
    iget-wide v7, v3, Laft;->g:J

    .line 142
    .line 143
    iget-object v1, v3, Laft;->o:Lacyv;

    .line 144
    .line 145
    iget-object v5, v3, Laft;->c:Ljava/lang/Object;

    .line 146
    .line 147
    iget-object v11, v3, Laft;->b:Ljava/lang/Object;

    .line 148
    .line 149
    iget-object v12, v3, Laft;->a:Ljava/lang/Object;

    .line 150
    .line 151
    iget-object v13, v3, Laft;->n:Ljava/lang/String;

    .line 152
    .line 153
    invoke-static {v2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 154
    .line 155
    .line 156
    move-object/from16 v26, v12

    .line 157
    .line 158
    move-object v12, v11

    .line 159
    move-object/from16 v11, v26

    .line 160
    .line 161
    goto :goto_1

    .line 162
    :cond_4
    invoke-static {v2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 163
    .line 164
    .line 165
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtimeNanos()J

    .line 166
    .line 167
    .line 168
    move-result-wide v7

    .line 169
    new-instance v2, Lacyv;

    .line 170
    .line 171
    invoke-direct {v2}, Ljava/lang/Object;-><init>()V

    .line 172
    .line 173
    .line 174
    iget-object v5, v0, Lafu;->g:Lcsv;

    .line 175
    .line 176
    iput-object v1, v3, Laft;->n:Ljava/lang/String;

    .line 177
    .line 178
    move-object/from16 v11, p2

    .line 179
    .line 180
    iput-object v11, v3, Laft;->a:Ljava/lang/Object;

    .line 181
    .line 182
    move-object/from16 v12, p3

    .line 183
    .line 184
    iput-object v12, v3, Laft;->b:Ljava/lang/Object;

    .line 185
    .line 186
    move-object/from16 v13, p4

    .line 187
    .line 188
    iput-object v13, v3, Laft;->c:Ljava/lang/Object;

    .line 189
    .line 190
    iput-object v2, v3, Laft;->o:Lacyv;

    .line 191
    .line 192
    iput-wide v7, v3, Laft;->g:J

    .line 193
    .line 194
    iput v10, v3, Laft;->m:I

    .line 195
    .line 196
    new-instance v14, Lacr;

    .line 197
    .line 198
    invoke-direct {v14, v5, v1}, Lacr;-><init>(Lcsv;Ljava/lang/String;)V

    .line 199
    .line 200
    .line 201
    if-eq v14, v4, :cond_18

    .line 202
    .line 203
    move-object v5, v13

    .line 204
    move-object v13, v1

    .line 205
    move-object v1, v2

    .line 206
    move-object v2, v14

    .line 207
    :goto_1
    check-cast v2, Ljava/lang/AutoCloseable;

    .line 208
    .line 209
    :try_start_2
    move-object v14, v2

    .line 210
    check-cast v14, Lacr;

    .line 211
    .line 212
    :goto_2
    invoke-interface {v5}, Ladco;->w()Z

    .line 213
    .line 214
    .line 215
    move-result v15

    .line 216
    if-eqz v15, :cond_5

    .line 217
    .line 218
    new-instance v0, Lafm;

    .line 219
    .line 220
    new-instance v1, Lza;

    .line 221
    .line 222
    invoke-direct {v1, v6}, Lza;-><init>(I)V

    .line 223
    .line 224
    .line 225
    invoke-direct {v0, v9, v1}, Lafm;-><init>(Laby;Lza;)V

    .line 226
    .line 227
    .line 228
    move-object v4, v0

    .line 229
    move-object v5, v9

    .line 230
    goto/16 :goto_9

    .line 231
    .line 232
    :cond_5
    iget v15, v1, Lacyv;->a:I

    .line 233
    .line 234
    add-int/2addr v15, v10

    .line 235
    iput v15, v1, Lacyv;->a:I

    .line 236
    .line 237
    iget-object v6, v0, Lafu;->a:Laeu;

    .line 238
    .line 239
    iget-object v10, v0, Lafu;->h:Lmbk;

    .line 240
    .line 241
    iput-object v13, v3, Laft;->n:Ljava/lang/String;

    .line 242
    .line 243
    iput-object v11, v3, Laft;->a:Ljava/lang/Object;

    .line 244
    .line 245
    iput-object v12, v3, Laft;->b:Ljava/lang/Object;

    .line 246
    .line 247
    iput-object v5, v3, Laft;->c:Ljava/lang/Object;

    .line 248
    .line 249
    iput-object v1, v3, Laft;->o:Lacyv;

    .line 250
    .line 251
    iput-object v2, v3, Laft;->d:Ljava/lang/Object;

    .line 252
    .line 253
    iput-object v14, v3, Laft;->p:Lacr;

    .line 254
    .line 255
    iput-object v9, v3, Laft;->e:Ljava/lang/Object;

    .line 256
    .line 257
    iput-object v9, v3, Laft;->f:Ljava/lang/Object;

    .line 258
    .line 259
    iput-wide v7, v3, Laft;->g:J

    .line 260
    .line 261
    const/4 v9, 0x2

    .line 262
    iput v9, v3, Laft;->m:I

    .line 263
    .line 264
    move-object/from16 v24, v3

    .line 265
    .line 266
    move-object/from16 v17, v6

    .line 267
    .line 268
    move-wide/from16 v20, v7

    .line 269
    .line 270
    move-object/from16 v23, v10

    .line 271
    .line 272
    move-object/from16 v22, v11

    .line 273
    .line 274
    move-object/from16 v18, v13

    .line 275
    .line 276
    move/from16 v19, v15

    .line 277
    .line 278
    invoke-virtual/range {v17 .. v24}, Laeu;->a(Ljava/lang/String;IJLadm;Lmbk;Lacvx;)Ljava/lang/Object;

    .line 279
    .line 280
    .line 281
    move-result-object v3
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_6

    .line 282
    if-eq v3, v4, :cond_18

    .line 283
    .line 284
    move-object v13, v1

    .line 285
    move-object v15, v12

    .line 286
    move-object v1, v14

    .line 287
    move-object/from16 v7, v18

    .line 288
    .line 289
    move-wide/from16 v11, v20

    .line 290
    .line 291
    move-object/from16 v8, v22

    .line 292
    .line 293
    move-object v14, v5

    .line 294
    move-object v5, v2

    .line 295
    move-object v2, v3

    .line 296
    move-object/from16 v3, v24

    .line 297
    .line 298
    :goto_3
    :try_start_3
    check-cast v2, Lafm;

    .line 299
    .line 300
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtimeNanos()J

    .line 301
    .line 302
    .line 303
    move-result-wide v9

    .line 304
    sget v6, Ladba;->b:I

    .line 305
    .line 306
    sub-long/2addr v9, v11

    .line 307
    sget-object v6, Ladbc;->a:Ladbc;

    .line 308
    .line 309
    invoke-static {v9, v10, v6}, Lacyo;->N(JLadbc;)J

    .line 310
    .line 311
    .line 312
    move-result-wide v9

    .line 313
    move-object/from16 v17, v4

    .line 314
    .line 315
    iget-object v4, v2, Lafm;->a:Laby;

    .line 316
    .line 317
    if-eqz v4, :cond_6

    .line 318
    .line 319
    move-object/from16 p1, v2

    .line 320
    .line 321
    goto :goto_4

    .line 322
    :cond_6
    iget-object v4, v2, Lafm;->b:Lza;
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_5

    .line 323
    .line 324
    move-object/from16 p1, v2

    .line 325
    .line 326
    const-string v2, "CXCP"

    .line 327
    .line 328
    if-nez v4, :cond_7

    .line 329
    .line 330
    :try_start_4
    const-string v0, "Camera open failed without an error. The CameraGraph may have been stopped or closed. Abandoning the camera open attempt."

    .line 331
    .line 332
    invoke-static {v2, v0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 333
    .line 334
    .line 335
    :goto_4
    move-object/from16 v19, v5

    .line 336
    .line 337
    goto/16 :goto_8

    .line 338
    .line 339
    :cond_7
    move-wide/from16 p2, v11

    .line 340
    .line 341
    sget-object v11, Lactx;->a:Lactx;

    .line 342
    .line 343
    invoke-interface {v15, v11}, Lacxs;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 344
    .line 345
    .line 346
    move-result-object v11

    .line 347
    check-cast v11, Ljava/lang/Boolean;

    .line 348
    .line 349
    invoke-virtual {v11}, Ljava/lang/Boolean;->booleanValue()Z

    .line 350
    .line 351
    .line 352
    move-result v11

    .line 353
    sget-object v12, Lafu;->c:Lagq;

    .line 354
    .line 355
    iget v4, v4, Lza;->a:I

    .line 356
    .line 357
    move-object/from16 p4, v12

    .line 358
    .line 359
    iget v12, v13, Lacyv;->a:I

    .line 360
    .line 361
    move-object/from16 v18, v1

    .line 362
    .line 363
    iget-object v1, v0, Lafu;->e:Lsl;

    .line 364
    .line 365
    const-string v19, "DevicePolicyManager#getCameraDisabled"
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_5

    .line 366
    .line 367
    :try_start_5
    invoke-static/range {v19 .. v19}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 368
    .line 369
    .line 370
    iget-object v1, v1, Lsl;->a:Ljava/lang/Object;

    .line 371
    .line 372
    check-cast v1, Landroid/app/admin/DevicePolicyManager;
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_3

    .line 373
    .line 374
    move-object/from16 v19, v5

    .line 375
    .line 376
    const/4 v5, 0x0

    .line 377
    :try_start_6
    invoke-virtual {v1, v5}, Landroid/app/admin/DevicePolicyManager;->getCameraDisabled(Landroid/content/ComponentName;)Z

    .line 378
    .line 379
    .line 380
    move-result v1
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_2

    .line 381
    :try_start_7
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 382
    .line 383
    .line 384
    iget-object v5, v0, Lafu;->d:Lzm;

    .line 385
    .line 386
    iget-object v5, v5, Lzm;->b:Ladba;

    .line 387
    .line 388
    invoke-static {v11, v4}, Lagq;->k(ZI)Z

    .line 389
    .line 390
    .line 391
    move-result v20

    .line 392
    if-nez v20, :cond_8

    .line 393
    .line 394
    move-object/from16 v20, v14

    .line 395
    .line 396
    move-object/from16 v21, v15

    .line 397
    .line 398
    sget-wide v14, Lafv;->a:J

    .line 399
    .line 400
    invoke-static {v14, v15, v5}, Lagq;->j(JLadba;)J

    .line 401
    .line 402
    .line 403
    move-result-wide v14

    .line 404
    goto :goto_5

    .line 405
    :cond_8
    move-object/from16 v20, v14

    .line 406
    .line 407
    move-object/from16 v21, v15

    .line 408
    .line 409
    sget-wide v14, Lafv;->b:J

    .line 410
    .line 411
    invoke-static {v14, v15, v5}, Lagq;->j(JLadba;)J

    .line 412
    .line 413
    .line 414
    move-result-wide v14

    .line 415
    :goto_5
    invoke-static {v9, v10, v14, v15}, Ladba;->b(JJ)I

    .line 416
    .line 417
    .line 418
    move-result v5

    .line 419
    const/4 v15, 0x4

    .line 420
    const/4 v14, 0x0

    .line 421
    if-gtz v5, :cond_9

    .line 422
    .line 423
    invoke-static {v4, v14}, Lrfl;->T(II)Z

    .line 424
    .line 425
    .line 426
    move-result v5

    .line 427
    if-eqz v5, :cond_a

    .line 428
    .line 429
    const/4 v5, 0x1

    .line 430
    if-gt v12, v5, :cond_9

    .line 431
    .line 432
    move/from16 v23, v14

    .line 433
    .line 434
    move v14, v5

    .line 435
    goto/16 :goto_7

    .line 436
    .line 437
    :cond_9
    move/from16 v23, v14

    .line 438
    .line 439
    goto/16 :goto_7

    .line 440
    .line 441
    :cond_a
    const/4 v5, 0x1

    .line 442
    invoke-static {v4, v5}, Lrfl;->T(II)Z

    .line 443
    .line 444
    .line 445
    move-result v23

    .line 446
    if-eqz v23, :cond_b

    .line 447
    .line 448
    sget v1, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 449
    .line 450
    move/from16 v23, v14

    .line 451
    .line 452
    const/16 v14, 0x1d

    .line 453
    .line 454
    if-ge v1, v14, :cond_e

    .line 455
    .line 456
    if-gt v12, v5, :cond_10

    .line 457
    .line 458
    goto :goto_6

    .line 459
    :cond_b
    move/from16 v23, v14

    .line 460
    .line 461
    const/4 v5, 0x2

    .line 462
    invoke-static {v4, v5}, Lrfl;->T(II)Z

    .line 463
    .line 464
    .line 465
    move-result v14

    .line 466
    if-nez v14, :cond_e

    .line 467
    .line 468
    const/4 v14, 0x3

    .line 469
    invoke-static {v4, v14}, Lrfl;->T(II)Z

    .line 470
    .line 471
    .line 472
    move-result v16

    .line 473
    if-eqz v16, :cond_c

    .line 474
    .line 475
    if-eqz v1, :cond_e

    .line 476
    .line 477
    const/4 v1, 0x1

    .line 478
    if-gt v12, v1, :cond_10

    .line 479
    .line 480
    goto :goto_6

    .line 481
    :cond_c
    invoke-static {v4, v15}, Lrfl;->T(II)Z

    .line 482
    .line 483
    .line 484
    move-result v1

    .line 485
    if-nez v1, :cond_e

    .line 486
    .line 487
    const/4 v1, 0x5

    .line 488
    invoke-static {v4, v1}, Lrfl;->T(II)Z

    .line 489
    .line 490
    .line 491
    move-result v1

    .line 492
    if-nez v1, :cond_e

    .line 493
    .line 494
    const/4 v1, 0x6

    .line 495
    invoke-static {v4, v1}, Lrfl;->T(II)Z

    .line 496
    .line 497
    .line 498
    move-result v1

    .line 499
    if-nez v1, :cond_e

    .line 500
    .line 501
    const/4 v1, 0x7

    .line 502
    invoke-static {v4, v1}, Lrfl;->T(II)Z

    .line 503
    .line 504
    .line 505
    move-result v1

    .line 506
    if-nez v1, :cond_e

    .line 507
    .line 508
    const/16 v1, 0x8

    .line 509
    .line 510
    invoke-static {v4, v1}, Lrfl;->T(II)Z

    .line 511
    .line 512
    .line 513
    move-result v14

    .line 514
    if-eqz v14, :cond_d

    .line 515
    .line 516
    const/4 v1, 0x1

    .line 517
    if-gt v12, v1, :cond_10

    .line 518
    .line 519
    goto :goto_6

    .line 520
    :cond_d
    const/16 v1, 0xa

    .line 521
    .line 522
    invoke-static {v4, v1}, Lrfl;->T(II)Z

    .line 523
    .line 524
    .line 525
    move-result v1

    .line 526
    if-nez v1, :cond_10

    .line 527
    .line 528
    const/16 v1, 0xb

    .line 529
    .line 530
    invoke-static {v4, v1}, Lrfl;->T(II)Z

    .line 531
    .line 532
    .line 533
    move-result v1

    .line 534
    if-eqz v1, :cond_f

    .line 535
    .line 536
    const/4 v1, 0x1

    .line 537
    if-gt v12, v1, :cond_10

    .line 538
    .line 539
    :cond_e
    :goto_6
    const/4 v14, 0x1

    .line 540
    goto :goto_7

    .line 541
    :cond_f
    const/16 v1, 0xc

    .line 542
    .line 543
    invoke-static {v4, v1}, Lrfl;->T(II)Z

    .line 544
    .line 545
    .line 546
    move-result v1

    .line 547
    if-nez v1, :cond_10

    .line 548
    .line 549
    const/16 v1, 0xd

    .line 550
    .line 551
    invoke-static {v4, v1}, Lrfl;->T(II)Z

    .line 552
    .line 553
    .line 554
    move-result v12

    .line 555
    if-nez v12, :cond_10

    .line 556
    .line 557
    const-string v1, "Unexpected CameraError: "

    .line 558
    .line 559
    invoke-static/range {p4 .. p4}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 560
    .line 561
    .line 562
    invoke-virtual/range {p4 .. p4}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 563
    .line 564
    .line 565
    move-result-object v12

    .line 566
    invoke-virtual {v1, v12}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 567
    .line 568
    .line 569
    move-result-object v1

    .line 570
    invoke-static {v2, v1}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 571
    .line 572
    .line 573
    :cond_10
    move/from16 v14, v23

    .line 574
    .line 575
    :goto_7
    if-eqz v14, :cond_11

    .line 576
    .line 577
    iget v1, v13, Lacyv;->a:I

    .line 578
    .line 579
    const/4 v12, 0x1

    .line 580
    if-le v1, v12, :cond_12

    .line 581
    .line 582
    :cond_11
    iget-object v1, v0, Lafu;->f:Laxn;

    .line 583
    .line 584
    invoke-virtual {v1, v7, v4, v14}, Laxn;->n(Ljava/lang/String;IZ)V

    .line 585
    .line 586
    .line 587
    if-nez v14, :cond_12

    .line 588
    .line 589
    invoke-static {v7}, Laju;->a(Ljava/lang/String;)Ljava/lang/String;

    .line 590
    .line 591
    .line 592
    move-result-object v0

    .line 593
    iget v1, v13, Lacyv;->a:I

    .line 594
    .line 595
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtimeNanos()J

    .line 596
    .line 597
    .line 598
    move-result-wide v7

    .line 599
    sub-long v7, v7, p2

    .line 600
    .line 601
    invoke-static {v7, v8, v6}, Lacyo;->N(JLadbc;)J

    .line 602
    .line 603
    .line 604
    move-result-wide v5

    .line 605
    const-string v3, "%."

    .line 606
    .line 607
    const-string v7, "f ms"

    .line 608
    .line 609
    const/4 v14, 0x3

    .line 610
    invoke-static {v14, v3, v7}, La;->cb(ILjava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 611
    .line 612
    .line 613
    move-result-object v3

    .line 614
    sget-object v7, Ladbc;->c:Ladbc;

    .line 615
    .line 616
    invoke-static {v5, v6, v7}, Ladba;->a(JLadbc;)D

    .line 617
    .line 618
    .line 619
    move-result-wide v5

    .line 620
    new-instance v7, Ljava/lang/Double;

    .line 621
    .line 622
    invoke-direct {v7, v5, v6}, Ljava/lang/Double;-><init>(D)V

    .line 623
    .line 624
    .line 625
    const/4 v12, 0x1

    .line 626
    new-array v5, v12, [Ljava/lang/Object;

    .line 627
    .line 628
    aput-object v7, v5, v23

    .line 629
    .line 630
    invoke-static {v5, v12}, Ljava/util/Arrays;->copyOf([Ljava/lang/Object;I)[Ljava/lang/Object;

    .line 631
    .line 632
    .line 633
    move-result-object v5

    .line 634
    const/4 v6, 0x0

    .line 635
    invoke-static {v6, v3, v5}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 636
    .line 637
    .line 638
    move-result-object v3

    .line 639
    const-string v5, "format(...)"

    .line 640
    .line 641
    invoke-static {v3, v5}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 642
    .line 643
    .line 644
    invoke-static {v4}, Lza;->a(I)Ljava/lang/String;

    .line 645
    .line 646
    .line 647
    move-result-object v4

    .line 648
    new-instance v5, Ljava/lang/StringBuilder;

    .line 649
    .line 650
    invoke-direct {v5}, Ljava/lang/StringBuilder;-><init>()V

    .line 651
    .line 652
    .line 653
    const-string v6, "Failed to open camera "

    .line 654
    .line 655
    invoke-virtual {v5, v6}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 656
    .line 657
    .line 658
    invoke-virtual {v5, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 659
    .line 660
    .line 661
    const-string v0, " after "

    .line 662
    .line 663
    invoke-virtual {v5, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 664
    .line 665
    .line 666
    invoke-virtual {v5, v1}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 667
    .line 668
    .line 669
    const-string v0, " attempts and "

    .line 670
    .line 671
    invoke-virtual {v5, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 672
    .line 673
    .line 674
    invoke-virtual {v5, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 675
    .line 676
    .line 677
    const-string v0, ". Last error was "

    .line 678
    .line 679
    invoke-virtual {v5, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 680
    .line 681
    .line 682
    invoke-virtual {v5, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 683
    .line 684
    .line 685
    const/16 v0, 0x2e

    .line 686
    .line 687
    invoke-virtual {v5, v0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 688
    .line 689
    .line 690
    invoke-virtual {v5}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 691
    .line 692
    .line 693
    move-result-object v0

    .line 694
    invoke-static {v2, v0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 695
    .line 696
    .line 697
    :goto_8
    move-object/from16 v4, p1

    .line 698
    .line 699
    move-object/from16 v2, v19

    .line 700
    .line 701
    const/4 v5, 0x0

    .line 702
    goto :goto_9

    .line 703
    :cond_12
    invoke-interface/range {v20 .. v20}, Ladco;->w()Z

    .line 704
    .line 705
    .line 706
    move-result v1

    .line 707
    if-eqz v1, :cond_13

    .line 708
    .line 709
    new-instance v0, Lafm;

    .line 710
    .line 711
    new-instance v1, Lza;

    .line 712
    .line 713
    const/16 v2, 0xd

    .line 714
    .line 715
    invoke-direct {v1, v2}, Lza;-><init>(I)V

    .line 716
    .line 717
    .line 718
    const/4 v5, 0x0

    .line 719
    invoke-direct {v0, v5, v1}, Lafm;-><init>(Laby;Lza;)V
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_1

    .line 720
    .line 721
    .line 722
    move-object v4, v0

    .line 723
    move-object/from16 v2, v19

    .line 724
    .line 725
    :goto_9
    invoke-static {v2, v5}, Lzws;->w(Ljava/lang/AutoCloseable;Ljava/lang/Throwable;)V

    .line 726
    .line 727
    .line 728
    return-object v4

    .line 729
    :cond_13
    const/16 v2, 0xd

    .line 730
    .line 731
    :try_start_8
    invoke-static {v11, v4}, Lagq;->k(ZI)Z

    .line 732
    .line 733
    .line 734
    move-result v1

    .line 735
    if-nez v1, :cond_14

    .line 736
    .line 737
    sget-wide v14, Lafv;->c:J

    .line 738
    .line 739
    goto :goto_b

    .line 740
    :cond_14
    sget-object v1, Lafv;->e:[Ladba;

    .line 741
    .line 742
    aget-object v4, v1, v23

    .line 743
    .line 744
    iget-wide v5, v4, Ladba;->a:J

    .line 745
    .line 746
    invoke-static {v9, v10, v5, v6}, Ladba;->b(JJ)I

    .line 747
    .line 748
    .line 749
    move-result v4

    .line 750
    if-gez v4, :cond_15

    .line 751
    .line 752
    sget-wide v4, Lafv;->d:J

    .line 753
    .line 754
    goto :goto_a

    .line 755
    :cond_15
    const/16 v25, 0x1

    .line 756
    .line 757
    aget-object v1, v1, v25

    .line 758
    .line 759
    iget-wide v4, v1, Ladba;->a:J

    .line 760
    .line 761
    invoke-static {v9, v10, v4, v5}, Ladba;->b(JJ)I

    .line 762
    .line 763
    .line 764
    move-result v1

    .line 765
    if-gez v1, :cond_16

    .line 766
    .line 767
    sget-wide v4, Lafv;->d:J

    .line 768
    .line 769
    invoke-static {v4, v5, v15}, Ladba;->h(JI)J

    .line 770
    .line 771
    .line 772
    move-result-wide v4

    .line 773
    goto :goto_a

    .line 774
    :cond_16
    sget-wide v4, Lafv;->d:J

    .line 775
    .line 776
    const/16 v1, 0x8

    .line 777
    .line 778
    invoke-static {v4, v5, v1}, Ladba;->h(JI)J

    .line 779
    .line 780
    .line 781
    move-result-wide v4

    .line 782
    :goto_a
    move-wide v14, v4

    .line 783
    :goto_b
    iput-object v7, v3, Laft;->n:Ljava/lang/String;

    .line 784
    .line 785
    iput-object v8, v3, Laft;->a:Ljava/lang/Object;

    .line 786
    .line 787
    move-object/from16 v12, v21

    .line 788
    .line 789
    iput-object v12, v3, Laft;->b:Ljava/lang/Object;

    .line 790
    .line 791
    move-object/from16 v5, v20

    .line 792
    .line 793
    iput-object v5, v3, Laft;->c:Ljava/lang/Object;

    .line 794
    .line 795
    iput-object v13, v3, Laft;->o:Lacyv;
    :try_end_8
    .catchall {:try_start_8 .. :try_end_8} :catchall_1

    .line 796
    .line 797
    move-object/from16 v1, v19

    .line 798
    .line 799
    :try_start_9
    iput-object v1, v3, Laft;->d:Ljava/lang/Object;

    .line 800
    .line 801
    move-object/from16 v4, v18

    .line 802
    .line 803
    iput-object v4, v3, Laft;->p:Lacr;

    .line 804
    .line 805
    const/4 v6, 0x0

    .line 806
    iput-object v6, v3, Laft;->e:Ljava/lang/Object;

    .line 807
    .line 808
    iput-object v6, v3, Laft;->f:Ljava/lang/Object;

    .line 809
    .line 810
    move-object/from16 v18, v7

    .line 811
    .line 812
    move-wide/from16 v6, p2

    .line 813
    .line 814
    iput-wide v6, v3, Laft;->g:J

    .line 815
    .line 816
    iput-boolean v11, v3, Laft;->i:Z

    .line 817
    .line 818
    iput-wide v9, v3, Laft;->h:J

    .line 819
    .line 820
    const/4 v9, 0x1

    .line 821
    iput-boolean v9, v3, Laft;->j:Z

    .line 822
    .line 823
    const/4 v10, 0x3

    .line 824
    iput v10, v3, Laft;->m:I

    .line 825
    .line 826
    invoke-virtual {v4, v14, v15, v5, v3}, Lacr;->a(JLadco;Lacvx;)Ljava/lang/Object;

    .line 827
    .line 828
    .line 829
    move-result-object v11
    :try_end_9
    .catchall {:try_start_9 .. :try_end_9} :catchall_4

    .line 830
    move-object/from16 v14, v17

    .line 831
    .line 832
    if-eq v11, v14, :cond_17

    .line 833
    .line 834
    move-wide/from16 v26, v6

    .line 835
    .line 836
    move-object v6, v8

    .line 837
    move-wide/from16 v7, v26

    .line 838
    .line 839
    move-object v15, v4

    .line 840
    move-object v4, v5

    .line 841
    move-object v5, v1

    .line 842
    move-object v1, v13

    .line 843
    move-object/from16 v13, v18

    .line 844
    .line 845
    :goto_c
    :try_start_a
    check-cast v11, Ljava/lang/Boolean;

    .line 846
    .line 847
    invoke-virtual {v11}, Ljava/lang/Boolean;->booleanValue()Z
    :try_end_a
    .catchall {:try_start_a .. :try_end_a} :catchall_0

    .line 848
    .line 849
    .line 850
    move-object v11, v6

    .line 851
    move v10, v9

    .line 852
    const/4 v9, 0x0

    .line 853
    move v6, v2

    .line 854
    move-object v2, v5

    .line 855
    move-object v5, v4

    .line 856
    move-object v4, v14

    .line 857
    move-object v14, v15

    .line 858
    goto/16 :goto_2

    .line 859
    .line 860
    :catchall_0
    move-exception v0

    .line 861
    goto :goto_f

    .line 862
    :cond_17
    move-object v4, v14

    .line 863
    goto :goto_11

    .line 864
    :catchall_1
    move-exception v0

    .line 865
    move-object/from16 v1, v19

    .line 866
    .line 867
    goto :goto_e

    .line 868
    :catchall_2
    move-exception v0

    .line 869
    move-object/from16 v1, v19

    .line 870
    .line 871
    goto :goto_d

    .line 872
    :catchall_3
    move-exception v0

    .line 873
    move-object v1, v5

    .line 874
    :goto_d
    :try_start_b
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 875
    .line 876
    .line 877
    throw v0
    :try_end_b
    .catchall {:try_start_b .. :try_end_b} :catchall_4

    .line 878
    :catchall_4
    move-exception v0

    .line 879
    goto :goto_e

    .line 880
    :catchall_5
    move-exception v0

    .line 881
    move-object v1, v5

    .line 882
    :goto_e
    move-object v5, v1

    .line 883
    :goto_f
    move-object v1, v0

    .line 884
    goto :goto_10

    .line 885
    :catchall_6
    move-exception v0

    .line 886
    move-object v1, v0

    .line 887
    move-object v5, v2

    .line 888
    :goto_10
    :try_start_c
    throw v1
    :try_end_c
    .catchall {:try_start_c .. :try_end_c} :catchall_7

    .line 889
    :catchall_7
    move-exception v0

    .line 890
    invoke-static {v5, v1}, Lzws;->w(Ljava/lang/AutoCloseable;Ljava/lang/Throwable;)V

    .line 891
    .line 892
    .line 893
    throw v0

    .line 894
    :cond_18
    :goto_11
    return-object v4
.end method
