.class public final synthetic Laky;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field public final synthetic a:Lala;

.field public final synthetic b:Landroid/content/Context;

.field public final synthetic c:Ljava/util/concurrent/Executor;

.field public final synthetic d:I

.field public final synthetic e:Lbdi;

.field public final synthetic f:J


# direct methods
.method public synthetic constructor <init>(Lala;Landroid/content/Context;Ljava/util/concurrent/Executor;ILbdi;J)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Laky;->a:Lala;

    .line 5
    .line 6
    iput-object p2, p0, Laky;->b:Landroid/content/Context;

    .line 7
    .line 8
    iput-object p3, p0, Laky;->c:Ljava/util/concurrent/Executor;

    .line 9
    .line 10
    iput p4, p0, Laky;->d:I

    .line 11
    .line 12
    iput-object p5, p0, Laky;->e:Lbdi;

    .line 13
    .line 14
    iput-wide p6, p0, Laky;->f:J

    .line 15
    .line 16
    return-void
.end method


# virtual methods
.method public final run()V
    .locals 23

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    const-string v1, "CX:initAndRetryRecursively"

    .line 4
    .line 5
    invoke-static {v1}, Lcii;->v(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    iget-object v1, v0, Laky;->a:Lala;

    .line 9
    .line 10
    iget-wide v3, v0, Laky;->f:J

    .line 11
    .line 12
    iget v5, v0, Laky;->d:I

    .line 13
    .line 14
    iget-object v6, v0, Laky;->b:Landroid/content/Context;

    .line 15
    .line 16
    iget-object v2, v0, Laky;->c:Ljava/util/concurrent/Executor;

    .line 17
    .line 18
    iget-object v14, v0, Laky;->e:Lbdi;

    .line 19
    .line 20
    const/4 v7, 0x0

    .line 21
    :try_start_0
    iget-object v12, v1, Lala;->e:Lalb;

    .line 22
    .line 23
    iget-object v0, v12, Lalb;->n:Lasc;

    .line 24
    .line 25
    sget-object v8, Lalb;->a:Laqw;

    .line 26
    .line 27
    invoke-virtual {v0, v8, v7}, Lasc;->n(Laqw;Ljava/lang/Object;)Ljava/lang/Object;

    .line 28
    .line 29
    .line 30
    move-result-object v8

    .line 31
    check-cast v8, Laqb;

    .line 32
    .line 33
    if-eqz v8, :cond_14

    .line 34
    .line 35
    iget-object v9, v1, Lala;->f:Ljava/util/concurrent/Executor;

    .line 36
    .line 37
    iget-object v10, v1, Lala;->g:Landroid/os/Handler;

    .line 38
    .line 39
    move-object v11, v8

    .line 40
    new-instance v8, Laqp;

    .line 41
    .line 42
    invoke-direct {v8, v9, v10}, Laqp;-><init>(Ljava/util/concurrent/Executor;Landroid/os/Handler;)V

    .line 43
    .line 44
    .line 45
    sget-object v9, Lalb;->g:Laqw;

    .line 46
    .line 47
    invoke-virtual {v0, v9, v7}, Lasc;->n(Laqw;Ljava/lang/Object;)Ljava/lang/Object;

    .line 48
    .line 49
    .line 50
    move-result-object v9

    .line 51
    check-cast v9, Laku;

    .line 52
    .line 53
    const-string v10, "context"

    .line 54
    .line 55
    invoke-static {v6, v10}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 56
    .line 57
    .line 58
    new-instance v10, Lkew;

    .line 59
    .line 60
    invoke-direct {v10, v6, v9}, Lkew;-><init>(Landroid/content/Context;Laku;)V

    .line 61
    .line 62
    .line 63
    sget-object v13, Lalb;->h:Laqw;

    .line 64
    .line 65
    const-wide/16 v16, -0x1

    .line 66
    .line 67
    invoke-static/range {v16 .. v17}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 68
    .line 69
    .line 70
    move-result-object v15

    .line 71
    invoke-virtual {v0, v13, v15}, Lasc;->n(Laqw;Ljava/lang/Object;)Ljava/lang/Object;

    .line 72
    .line 73
    .line 74
    move-result-object v13

    .line 75
    check-cast v13, Ljava/lang/Long;

    .line 76
    .line 77
    invoke-virtual {v13}, Ljava/lang/Long;->longValue()J

    .line 78
    .line 79
    .line 80
    move-result-wide v15

    .line 81
    sget-object v13, Lalb;->c:Laqw;

    .line 82
    .line 83
    invoke-virtual {v0, v13, v7}, Lasc;->n(Laqw;Ljava/lang/Object;)Ljava/lang/Object;

    .line 84
    .line 85
    .line 86
    move-result-object v13

    .line 87
    check-cast v13, Latn;

    .line 88
    .line 89
    if-eqz v13, :cond_13

    .line 90
    .line 91
    sget-object v7, Lalb;->l:Laqw;

    .line 92
    .line 93
    move-object/from16 v18, v8

    .line 94
    .line 95
    sget-object v8, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 96
    .line 97
    invoke-virtual {v0, v7, v8}, Lasc;->n(Laqw;Ljava/lang/Object;)Ljava/lang/Object;

    .line 98
    .line 99
    .line 100
    move-result-object v7

    .line 101
    check-cast v7, Ljava/lang/Boolean;

    .line 102
    .line 103
    invoke-virtual {v7}, Ljava/lang/Boolean;->booleanValue()Z

    .line 104
    .line 105
    .line 106
    move-result v7

    .line 107
    invoke-interface {v13, v6, v7}, Latn;->a(Landroid/content/Context;Z)Lato;

    .line 108
    .line 109
    .line 110
    move-result-object v7

    .line 111
    iput-object v7, v1, Lala;->i:Lato;

    .line 112
    .line 113
    new-instance v7, Lavq;

    .line 114
    .line 115
    iget-object v8, v1, Lala;->i:Lato;

    .line 116
    .line 117
    invoke-direct {v7, v8}, Lavq;-><init>(Lato;)V

    .line 118
    .line 119
    .line 120
    iput-object v7, v1, Lala;->j:Lavp;

    .line 121
    .line 122
    iget-object v13, v1, Lala;->j:Lavp;
    :try_end_0
    .catch Laqr; {:try_start_0 .. :try_end_0} :catch_b
    .catch Lamp; {:try_start_0 .. :try_end_0} :catch_a
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_9
    .catchall {:try_start_0 .. :try_end_0} :catchall_8

    .line 123
    .line 124
    move-object v7, v6

    .line 125
    move-object/from16 v19, v10

    .line 126
    .line 127
    move-object v6, v11

    .line 128
    move-wide v10, v15

    .line 129
    move-object/from16 v8, v18

    .line 130
    .line 131
    const/4 v15, 0x0

    .line 132
    :try_start_1
    invoke-interface/range {v6 .. v13}, Laqb;->a(Landroid/content/Context;Laqp;Laku;JLalb;Lavp;)Lpe;

    .line 133
    .line 134
    .line 135
    move-result-object v6

    .line 136
    iput-object v6, v1, Lala;->r:Lpe;

    .line 137
    .line 138
    sget-object v6, Lalb;->b:Laqw;

    .line 139
    .line 140
    invoke-virtual {v0, v6, v15}, Lasc;->n(Laqw;Ljava/lang/Object;)Ljava/lang/Object;

    .line 141
    .line 142
    .line 143
    move-result-object v0

    .line 144
    check-cast v0, Laqa;

    .line 145
    .line 146
    if-eqz v0, :cond_12

    .line 147
    .line 148
    iget-object v6, v1, Lala;->r:Lpe;

    .line 149
    .line 150
    invoke-virtual {v6}, Lpe;->f()Laxn;

    .line 151
    .line 152
    .line 153
    move-result-object v6

    .line 154
    iget-object v8, v1, Lala;->r:Lpe;

    .line 155
    .line 156
    invoke-virtual {v8}, Lpe;->c()Ljava/util/Set;

    .line 157
    .line 158
    .line 159
    move-result-object v8

    .line 160
    invoke-virtual {v12}, Lalb;->a()Ljava/lang/String;

    .line 161
    .line 162
    .line 163
    move-result-object v9

    .line 164
    invoke-interface {v0, v7, v6, v8, v9}, Laqa;->a(Landroid/content/Context;Ljava/lang/Object;Ljava/util/Set;Ljava/lang/String;)Lpo;

    .line 165
    .line 166
    .line 167
    move-result-object v0

    .line 168
    iput-object v0, v1, Lala;->s:Lpo;

    .line 169
    .line 170
    iget-object v0, v1, Lala;->j:Lavp;

    .line 171
    .line 172
    iget-object v6, v1, Lala;->s:Lpo;

    .line 173
    .line 174
    const-string v8, "cameraDeviceSurfaceManager"

    .line 175
    .line 176
    invoke-static {v6, v8}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 177
    .line 178
    .line 179
    check-cast v0, Lavq;

    .line 180
    .line 181
    iput-object v6, v0, Lavq;->a:Lpo;

    .line 182
    .line 183
    instance-of v0, v2, Lako;

    .line 184
    .line 185
    const/4 v6, 0x1

    .line 186
    if-eqz v0, :cond_1

    .line 187
    .line 188
    move-object v0, v2

    .line 189
    check-cast v0, Lako;

    .line 190
    .line 191
    iget-object v8, v1, Lala;->r:Lpe;

    .line 192
    .line 193
    invoke-static {v8}, Lbou;->m(Ljava/lang/Object;)V

    .line 194
    .line 195
    .line 196
    iget-object v9, v0, Lako;->a:Ljava/lang/Object;

    .line 197
    .line 198
    monitor-enter v9
    :try_end_1
    .catch Laqr; {:try_start_1 .. :try_end_1} :catch_5
    .catch Lamp; {:try_start_1 .. :try_end_1} :catch_4
    .catch Ljava/lang/RuntimeException; {:try_start_1 .. :try_end_1} :catch_3
    .catchall {:try_start_1 .. :try_end_1} :catchall_8

    .line 199
    :try_start_2
    iget-object v10, v0, Lako;->b:Ljava/util/concurrent/ScheduledThreadPoolExecutor;

    .line 200
    .line 201
    invoke-virtual {v10}, Ljava/util/concurrent/ScheduledThreadPoolExecutor;->isShutdown()Z

    .line 202
    .line 203
    .line 204
    move-result v10

    .line 205
    if-eqz v10, :cond_0

    .line 206
    .line 207
    invoke-static {}, Lako;->a()Ljava/util/concurrent/ScheduledThreadPoolExecutor;

    .line 208
    .line 209
    .line 210
    move-result-object v10

    .line 211
    iput-object v10, v0, Lako;->b:Ljava/util/concurrent/ScheduledThreadPoolExecutor;

    .line 212
    .line 213
    :cond_0
    iget-object v0, v0, Lako;->b:Ljava/util/concurrent/ScheduledThreadPoolExecutor;

    .line 214
    .line 215
    monitor-exit v9
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 216
    :try_start_3
    invoke-virtual {v8}, Lpe;->c()Ljava/util/Set;

    .line 217
    .line 218
    .line 219
    move-result-object v8

    .line 220
    invoke-interface {v8}, Ljava/util/Set;->size()I

    .line 221
    .line 222
    .line 223
    move-result v8

    .line 224
    invoke-static {v6, v8}, Ljava/lang/Math;->max(II)I

    .line 225
    .line 226
    .line 227
    move-result v8

    .line 228
    invoke-virtual {v0, v8}, Ljava/util/concurrent/ThreadPoolExecutor;->setCorePoolSize(I)V
    :try_end_3
    .catch Laqr; {:try_start_3 .. :try_end_3} :catch_5
    .catch Lamp; {:try_start_3 .. :try_end_3} :catch_4
    .catch Ljava/lang/RuntimeException; {:try_start_3 .. :try_end_3} :catch_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_8

    .line 229
    .line 230
    .line 231
    goto :goto_1

    .line 232
    :goto_0
    :try_start_4
    monitor-exit v9
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_0

    .line 233
    :try_start_5
    throw v0

    .line 234
    :catchall_0
    move-exception v0

    .line 235
    goto :goto_0

    .line 236
    :cond_1
    :goto_1
    iget-object v8, v1, Lala;->c:Laqo;

    .line 237
    .line 238
    iget-object v0, v1, Lala;->r:Lpe;

    .line 239
    .line 240
    iput-object v0, v8, Laqo;->f:Lpe;

    .line 241
    .line 242
    iget-object v9, v8, Laqo;->a:Ljava/lang/Object;

    .line 243
    .line 244
    monitor-enter v9
    :try_end_5
    .catch Laqr; {:try_start_5 .. :try_end_5} :catch_5
    .catch Lamp; {:try_start_5 .. :try_end_5} :catch_4
    .catch Ljava/lang/RuntimeException; {:try_start_5 .. :try_end_5} :catch_3
    .catchall {:try_start_5 .. :try_end_5} :catchall_8

    .line 245
    :try_start_6
    invoke-virtual {v0}, Lpe;->c()Ljava/util/Set;

    .line 246
    .line 247
    .line 248
    move-result-object v10

    .line 249
    invoke-interface {v10}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 250
    .line 251
    .line 252
    move-result-object v10

    .line 253
    :goto_2
    invoke-interface {v10}, Ljava/util/Iterator;->hasNext()Z

    .line 254
    .line 255
    .line 256
    move-result v11

    .line 257
    if-eqz v11, :cond_3

    .line 258
    .line 259
    invoke-interface {v10}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 260
    .line 261
    .line 262
    move-result-object v11

    .line 263
    check-cast v11, Ljava/lang/String;

    .line 264
    .line 265
    const-string v12, "CameraRepository"

    .line 266
    .line 267
    const/4 v13, 0x3

    .line 268
    invoke-static {v12, v13}, Lamq;->f(Ljava/lang/String;I)Z

    .line 269
    .line 270
    .line 271
    iget-object v12, v8, Laqo;->b:Ljava/util/Map;

    .line 272
    .line 273
    invoke-virtual {v0, v11}, Lpe;->a(Ljava/lang/String;)Laqf;

    .line 274
    .line 275
    .line 276
    move-result-object v13

    .line 277
    invoke-interface {v12, v11, v13}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 278
    .line 279
    .line 280
    move-result-object v11

    .line 281
    check-cast v11, Laqf;

    .line 282
    .line 283
    if-eqz v11, :cond_2

    .line 284
    .line 285
    invoke-interface {v11}, Laqf;->f()Lycb;
    :try_end_6
    .catch Lakx; {:try_start_6 .. :try_end_6} :catch_2
    .catchall {:try_start_6 .. :try_end_6} :catchall_5

    .line 286
    .line 287
    .line 288
    :cond_2
    goto :goto_2

    .line 289
    :cond_3
    :try_start_7
    monitor-exit v9
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_5

    .line 290
    :try_start_8
    iget-object v0, v1, Lala;->r:Lpe;

    .line 291
    .line 292
    iget-object v0, v0, Lpe;->f:Lpd;

    .line 293
    .line 294
    iget-object v9, v0, Lpd;->a:Ljava/lang/Object;

    .line 295
    .line 296
    monitor-enter v9
    :try_end_8
    .catch Laqr; {:try_start_8 .. :try_end_8} :catch_5
    .catch Lamp; {:try_start_8 .. :try_end_8} :catch_4
    .catch Ljava/lang/RuntimeException; {:try_start_8 .. :try_end_8} :catch_3
    .catchall {:try_start_8 .. :try_end_8} :catchall_8

    .line 297
    :try_start_9
    iput-object v8, v0, Lpd;->b:Laqo;
    :try_end_9
    .catchall {:try_start_9 .. :try_end_9} :catchall_4

    .line 298
    .line 299
    :try_start_a
    monitor-exit v9

    .line 300
    iget-object v9, v0, Lpd;->d:Lya;

    .line 301
    .line 302
    invoke-virtual {v9}, Lya;->d()Ljava/util/List;

    .line 303
    .line 304
    .line 305
    move-result-object v9

    .line 306
    const/16 v10, 0xa

    .line 307
    .line 308
    if-eqz v9, :cond_4

    .line 309
    .line 310
    new-instance v11, Ljava/util/ArrayList;

    .line 311
    .line 312
    invoke-static {v9, v10}, Lzws;->aw(Ljava/lang/Iterable;I)I

    .line 313
    .line 314
    .line 315
    move-result v12

    .line 316
    invoke-direct {v11, v12}, Ljava/util/ArrayList;-><init>(I)V

    .line 317
    .line 318
    .line 319
    invoke-interface {v9}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 320
    .line 321
    .line 322
    move-result-object v9

    .line 323
    :goto_3
    invoke-interface {v9}, Ljava/util/Iterator;->hasNext()Z

    .line 324
    .line 325
    .line 326
    move-result v12

    .line 327
    if-eqz v12, :cond_5

    .line 328
    .line 329
    invoke-interface {v9}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 330
    .line 331
    .line 332
    move-result-object v12

    .line 333
    check-cast v12, Laju;

    .line 334
    .line 335
    iget-object v12, v12, Laju;->a:Ljava/lang/String;

    .line 336
    .line 337
    invoke-interface {v11, v12}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 338
    .line 339
    .line 340
    goto :goto_3

    .line 341
    :cond_4
    sget-object v11, Lacuo;->a:Lacuo;

    .line 342
    .line 343
    :cond_5
    invoke-virtual {v0, v11}, Lpd;->a(Ljava/util/List;)V

    .line 344
    .line 345
    .line 346
    new-instance v9, Laxn;

    .line 347
    .line 348
    iget-object v11, v1, Lala;->i:Lato;

    .line 349
    .line 350
    iget-object v12, v1, Lala;->j:Lavp;

    .line 351
    .line 352
    invoke-direct {v9, v0, v11, v12}, Laxn;-><init>(Lpd;Lato;Lavp;)V

    .line 353
    .line 354
    .line 355
    iput-object v9, v1, Lala;->t:Laxn;

    .line 356
    .line 357
    invoke-virtual {v8}, Laqo;->c()Ljava/util/LinkedHashSet;

    .line 358
    .line 359
    .line 360
    move-result-object v0

    .line 361
    invoke-virtual {v0}, Ljava/util/LinkedHashSet;->iterator()Ljava/util/Iterator;

    .line 362
    .line 363
    .line 364
    move-result-object v0

    .line 365
    :goto_4
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 366
    .line 367
    .line 368
    move-result v9

    .line 369
    if-eqz v9, :cond_6

    .line 370
    .line 371
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 372
    .line 373
    .line 374
    move-result-object v9

    .line 375
    check-cast v9, Laqf;

    .line 376
    .line 377
    invoke-interface {v9}, Laqf;->d()Laqd;

    .line 378
    .line 379
    .line 380
    move-result-object v9

    .line 381
    iget-object v11, v1, Lala;->t:Laxn;

    .line 382
    .line 383
    invoke-interface {v9, v11}, Laqd;->s(Laxn;)V

    .line 384
    .line 385
    .line 386
    goto :goto_4

    .line 387
    :cond_6
    iget-object v0, v1, Lala;->m:Laqk;

    .line 388
    .line 389
    iget-object v9, v1, Lala;->r:Lpe;

    .line 390
    .line 391
    const-string v11, "cameraFactory"

    .line 392
    .line 393
    invoke-static {v9, v11}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 394
    .line 395
    .line 396
    iget-object v11, v0, Laqk;->h:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 397
    .line 398
    const/4 v12, 0x0

    .line 399
    invoke-virtual {v11, v12, v6}, Ljava/util/concurrent/atomic/AtomicBoolean;->compareAndSet(ZZ)Z

    .line 400
    .line 401
    .line 402
    move-result v11

    .line 403
    if-nez v11, :cond_7

    .line 404
    .line 405
    move-object/from16 v20, v7

    .line 406
    .line 407
    move-object/from16 v21, v8

    .line 408
    .line 409
    move-object/from16 v11, v19

    .line 410
    .line 411
    move-object/from16 v19, v2

    .line 412
    .line 413
    goto/16 :goto_a

    .line 414
    .line 415
    :cond_7
    const-string v11, "CameraPresencePrvdr"

    .line 416
    .line 417
    const-string v13, "Starting CameraPresenceProvider monitoring."

    .line 418
    .line 419
    invoke-static {v11, v13}, Lamq;->c(Ljava/lang/String;Ljava/lang/String;)V

    .line 420
    .line 421
    .line 422
    move-object/from16 v11, v19

    .line 423
    .line 424
    iput-object v11, v0, Laqk;->l:Lkew;

    .line 425
    .line 426
    invoke-virtual {v9}, Lpe;->c()Ljava/util/Set;

    .line 427
    .line 428
    .line 429
    move-result-object v13

    .line 430
    new-instance v15, Ljava/util/ArrayList;

    .line 431
    .line 432
    invoke-static {v13, v10}, Lzws;->aw(Ljava/lang/Iterable;I)I

    .line 433
    .line 434
    .line 435
    move-result v10

    .line 436
    invoke-direct {v15, v10}, Ljava/util/ArrayList;-><init>(I)V

    .line 437
    .line 438
    .line 439
    invoke-interface {v13}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 440
    .line 441
    .line 442
    move-result-object v10

    .line 443
    :goto_5
    invoke-interface {v10}, Ljava/util/Iterator;->hasNext()Z

    .line 444
    .line 445
    .line 446
    move-result v13

    .line 447
    if-eqz v13, :cond_8

    .line 448
    .line 449
    invoke-interface {v10}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 450
    .line 451
    .line 452
    move-result-object v13

    .line 453
    check-cast v13, Ljava/lang/String;

    .line 454
    .line 455
    invoke-static {v13}, Lacyo;->c(Ljava/lang/Object;)V

    .line 456
    .line 457
    .line 458
    invoke-static {v13}, Laki;->g(Ljava/lang/String;)Lakr;

    .line 459
    .line 460
    .line 461
    move-result-object v13

    .line 462
    invoke-interface {v15, v13}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 463
    .line 464
    .line 465
    goto :goto_5

    .line 466
    :cond_8
    iput-object v15, v0, Laqk;->g:Ljava/util/List;

    .line 467
    .line 468
    iput-object v9, v0, Laqk;->k:Lpe;

    .line 469
    .line 470
    iput-object v8, v0, Laqk;->d:Laqo;

    .line 471
    .line 472
    iget-object v9, v9, Lpe;->h:Lapd;

    .line 473
    .line 474
    iput-object v9, v0, Laqk;->e:Lasb;

    .line 475
    .line 476
    iget-object v9, v0, Laqk;->a:Ljava/util/concurrent/Executor;

    .line 477
    .line 478
    new-instance v10, Laos;

    .line 479
    .line 480
    const/4 v13, 0x6

    .line 481
    invoke-direct {v10, v0, v13}, Laos;-><init>(Ljava/lang/Object;I)V

    .line 482
    .line 483
    .line 484
    invoke-interface {v9, v10}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 485
    .line 486
    .line 487
    iget-object v10, v0, Laqk;->e:Lasb;

    .line 488
    .line 489
    if-eqz v10, :cond_c

    .line 490
    .line 491
    new-instance v13, Laut;

    .line 492
    .line 493
    invoke-direct {v13, v9}, Laut;-><init>(Ljava/util/concurrent/Executor;)V

    .line 494
    .line 495
    .line 496
    iget-object v9, v0, Laqk;->f:Laqj;

    .line 497
    .line 498
    invoke-static {v9}, Lbou;->m(Ljava/lang/Object;)V

    .line 499
    .line 500
    .line 501
    new-instance v15, Lapc;

    .line 502
    .line 503
    invoke-direct {v15, v13, v9}, Lapc;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 504
    .line 505
    .line 506
    move-object v12, v10

    .line 507
    check-cast v12, Lapd;

    .line 508
    .line 509
    iget-object v12, v12, Lapd;->b:Ljava/util/List;

    .line 510
    .line 511
    invoke-interface {v12, v15}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 512
    .line 513
    .line 514
    move-object v15, v10

    .line 515
    check-cast v15, Lapd;

    .line 516
    .line 517
    iget-object v15, v15, Lapd;->a:Ljava/lang/Object;

    .line 518
    .line 519
    monitor-enter v15
    :try_end_a
    .catch Laqr; {:try_start_a .. :try_end_a} :catch_5
    .catch Lamp; {:try_start_a .. :try_end_a} :catch_4
    .catch Ljava/lang/RuntimeException; {:try_start_a .. :try_end_a} :catch_3
    .catchall {:try_start_a .. :try_end_a} :catchall_8

    .line 520
    :try_start_b
    move-object v6, v10

    .line 521
    check-cast v6, Lapd;

    .line 522
    .line 523
    iget-boolean v6, v6, Lapd;->e:Z

    .line 524
    .line 525
    if-nez v6, :cond_b

    .line 526
    .line 527
    invoke-interface {v12}, Ljava/util/List;->isEmpty()Z

    .line 528
    .line 529
    .line 530
    move-result v6

    .line 531
    if-nez v6, :cond_b

    .line 532
    .line 533
    const-string v6, "CameraPresenceSrc"

    .line 534
    .line 535
    const-string v12, "First observer added. Starting monitoring."

    .line 536
    .line 537
    invoke-static {v6, v12}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I

    .line 538
    .line 539
    .line 540
    move-object v6, v10

    .line 541
    check-cast v6, Lapd;

    .line 542
    .line 543
    const/4 v12, 0x1

    .line 544
    iput-boolean v12, v6, Lapd;->e:Z

    .line 545
    .line 546
    move-object v6, v10

    .line 547
    check-cast v6, Lapd;

    .line 548
    .line 549
    iget-object v6, v6, Lapd;->h:Ljava/util/concurrent/atomic/AtomicBoolean;
    :try_end_b
    .catchall {:try_start_b .. :try_end_b} :catchall_2

    .line 550
    .line 551
    move-object/from16 v19, v2

    .line 552
    .line 553
    const/4 v2, 0x0

    .line 554
    :try_start_c
    invoke-virtual {v6, v2, v12}, Ljava/util/concurrent/atomic/AtomicBoolean;->compareAndSet(ZZ)Z

    .line 555
    .line 556
    .line 557
    move-result v6

    .line 558
    if-nez v6, :cond_9

    .line 559
    .line 560
    const-string v2, "PipePresenceSrc"

    .line 561
    .line 562
    const-string v6, "Monitoring is already active. Ignoring redundant start call."

    .line 563
    .line 564
    invoke-static {v2, v6}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I

    .line 565
    .line 566
    .line 567
    goto :goto_6

    .line 568
    :cond_9
    const-string v2, "PipePresenceSrc"

    .line 569
    .line 570
    const-string v6, "Starting to collect camera ID flow."

    .line 571
    .line 572
    invoke-static {v2, v6}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I

    .line 573
    .line 574
    .line 575
    move-object v2, v10

    .line 576
    check-cast v2, Lapd;

    .line 577
    .line 578
    iget-object v2, v2, Lapd;->i:Ladds;

    .line 579
    .line 580
    if-eqz v2, :cond_a

    .line 581
    .line 582
    const/4 v6, 0x0

    .line 583
    invoke-interface {v2, v6}, Ladds;->t(Ljava/util/concurrent/CancellationException;)V

    .line 584
    .line 585
    .line 586
    :cond_a
    new-instance v2, Lacyu;

    .line 587
    .line 588
    invoke-direct {v2}, Ljava/lang/Object;-><init>()V

    .line 589
    .line 590
    .line 591
    const/4 v12, 0x1

    .line 592
    iput-boolean v12, v2, Lacyu;->a:Z

    .line 593
    .line 594
    move-object v6, v10

    .line 595
    check-cast v6, Lapd;

    .line 596
    .line 597
    iget-object v6, v6, Lapd;->f:Ladhd;
    :try_end_c
    .catchall {:try_start_c .. :try_end_c} :catchall_1

    .line 598
    .line 599
    move-object/from16 v20, v7

    .line 600
    .line 601
    :try_start_d
    new-instance v7, Lbsx;

    .line 602
    .line 603
    invoke-direct {v7, v6, v12}, Lbsx;-><init>(Ljava/lang/Object;I)V

    .line 604
    .line 605
    .line 606
    new-instance v6, Lncb;

    .line 607
    .line 608
    move-object/from16 v21, v8

    .line 609
    .line 610
    move-object v8, v10

    .line 611
    check-cast v8, Lapd;

    .line 612
    .line 613
    move-object/from16 v22, v10

    .line 614
    .line 615
    const/4 v10, 0x0

    .line 616
    invoke-direct {v6, v8, v2, v10, v12}, Lncb;-><init>(Lapd;Lacyu;Lacvx;I)V

    .line 617
    .line 618
    .line 619
    new-instance v2, Ladhm;

    .line 620
    .line 621
    const/4 v8, 0x2

    .line 622
    invoke-direct {v2, v7, v6, v8}, Ladhm;-><init>(Ladhd;Ljava/lang/Object;I)V

    .line 623
    .line 624
    .line 625
    new-instance v6, Lqi;

    .line 626
    .line 627
    move-object/from16 v7, v22

    .line 628
    .line 629
    check-cast v7, Lapd;

    .line 630
    .line 631
    invoke-direct {v6, v7, v10}, Lqi;-><init>(Lapd;Lacvx;)V

    .line 632
    .line 633
    .line 634
    new-instance v7, Ljds;

    .line 635
    .line 636
    const/4 v8, 0x3

    .line 637
    invoke-direct {v7, v2, v6, v8}, Ljds;-><init>(Ladhd;Ljava/lang/Object;I)V

    .line 638
    .line 639
    .line 640
    move-object/from16 v10, v22

    .line 641
    .line 642
    check-cast v10, Lapd;

    .line 643
    .line 644
    iget-object v2, v10, Lapd;->g:Ladci;

    .line 645
    .line 646
    new-instance v6, Lbtr;

    .line 647
    .line 648
    const/16 v10, 0xc

    .line 649
    .line 650
    const/4 v12, 0x0

    .line 651
    invoke-direct {v6, v7, v12, v10}, Lbtr;-><init>(Ladhd;Lacvx;I)V

    .line 652
    .line 653
    .line 654
    const/4 v7, 0x0

    .line 655
    invoke-static {v2, v12, v7, v6, v8}, Lacyz;->n(Ladci;Lacwc;ILacxw;I)Ladds;

    .line 656
    .line 657
    .line 658
    move-result-object v2

    .line 659
    move-object/from16 v10, v22

    .line 660
    .line 661
    check-cast v10, Lapd;

    .line 662
    .line 663
    iput-object v2, v10, Lapd;->i:Ladds;

    .line 664
    .line 665
    goto :goto_7

    .line 666
    :catchall_1
    move-exception v0

    .line 667
    goto :goto_8

    .line 668
    :cond_b
    move-object/from16 v19, v2

    .line 669
    .line 670
    :goto_6
    move-object/from16 v20, v7

    .line 671
    .line 672
    move-object/from16 v21, v8

    .line 673
    .line 674
    move-object/from16 v22, v10

    .line 675
    .line 676
    :goto_7
    move-object/from16 v10, v22

    .line 677
    .line 678
    check-cast v10, Lapd;

    .line 679
    .line 680
    iget-object v2, v10, Lapd;->c:Ljava/util/List;

    .line 681
    .line 682
    invoke-static {v2}, Lj$/util/DesugarCollections;->unmodifiableList(Ljava/util/List;)Ljava/util/List;

    .line 683
    .line 684
    .line 685
    move-result-object v2

    .line 686
    move-object/from16 v10, v22

    .line 687
    .line 688
    check-cast v10, Lapd;

    .line 689
    .line 690
    iget-object v6, v10, Lapd;->d:Ljava/lang/Throwable;

    .line 691
    .line 692
    monitor-exit v15
    :try_end_d
    .catchall {:try_start_d .. :try_end_d} :catchall_3

    .line 693
    :try_start_e
    new-instance v7, Lapc;

    .line 694
    .line 695
    invoke-direct {v7, v13, v9}, Lapc;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 696
    .line 697
    .line 698
    invoke-static {v7, v2, v6}, Lapd;->b(Lapc;Ljava/util/List;Ljava/lang/Throwable;)V
    :try_end_e
    .catch Laqr; {:try_start_e .. :try_end_e} :catch_8
    .catch Lamp; {:try_start_e .. :try_end_e} :catch_7
    .catch Ljava/lang/RuntimeException; {:try_start_e .. :try_end_e} :catch_6
    .catchall {:try_start_e .. :try_end_e} :catchall_8

    .line 699
    .line 700
    .line 701
    goto :goto_a

    .line 702
    :catchall_2
    move-exception v0

    .line 703
    move-object/from16 v19, v2

    .line 704
    .line 705
    :goto_8
    move-object/from16 v20, v7

    .line 706
    .line 707
    :goto_9
    :try_start_f
    monitor-exit v15
    :try_end_f
    .catchall {:try_start_f .. :try_end_f} :catchall_3

    .line 708
    :try_start_10
    throw v0

    .line 709
    :catchall_3
    move-exception v0

    .line 710
    goto :goto_9

    .line 711
    :cond_c
    move-object/from16 v19, v2

    .line 712
    .line 713
    move-object/from16 v20, v7

    .line 714
    .line 715
    move-object/from16 v21, v8

    .line 716
    .line 717
    :goto_a
    iget-object v2, v1, Lala;->s:Lpo;

    .line 718
    .line 719
    invoke-virtual {v0, v2}, Laqk;->a(Laru;)V

    .line 720
    .line 721
    .line 722
    iget-object v2, v1, Lala;->r:Lpe;

    .line 723
    .line 724
    iget-object v2, v2, Lpe;->f:Lpd;

    .line 725
    .line 726
    invoke-virtual {v0, v2}, Laqk;->a(Laru;)V

    .line 727
    .line 728
    .line 729
    iget-boolean v0, v11, Lkew;->a:Z

    .line 730
    .line 731
    if-eqz v0, :cond_d

    .line 732
    .line 733
    invoke-virtual/range {v21 .. v21}, Laqo;->c()Ljava/util/LinkedHashSet;

    .line 734
    .line 735
    .line 736
    move-result-object v0

    .line 737
    invoke-virtual {v0}, Ljava/util/LinkedHashSet;->size()I

    .line 738
    .line 739
    .line 740
    const-string v0, "CameraValidator"

    .line 741
    .line 742
    const/4 v8, 0x3

    .line 743
    invoke-static {v0, v8}, Lamq;->f(Ljava/lang/String;I)Z

    .line 744
    .line 745
    .line 746
    goto :goto_e

    .line 747
    :cond_d
    const-string v0, "CameraValidator"

    .line 748
    .line 749
    const/4 v8, 0x3

    .line 750
    invoke-static {v0, v8}, Lamq;->f(Ljava/lang/String;I)Z

    .line 751
    .line 752
    .line 753
    iget-object v0, v11, Lkew;->c:Ljava/lang/Object;

    .line 754
    .line 755
    check-cast v0, Laqs;

    .line 756
    .line 757
    iget-boolean v0, v0, Laqs;->a:Z
    :try_end_10
    .catch Laqr; {:try_start_10 .. :try_end_10} :catch_8
    .catch Lamp; {:try_start_10 .. :try_end_10} :catch_7
    .catch Ljava/lang/RuntimeException; {:try_start_10 .. :try_end_10} :catch_6
    .catchall {:try_start_10 .. :try_end_10} :catchall_8

    .line 758
    .line 759
    if-eqz v0, :cond_e

    .line 760
    .line 761
    :try_start_11
    sget-object v0, Laku;->b:Laku;

    .line 762
    .line 763
    invoke-virtual/range {v21 .. v21}, Laqo;->c()Ljava/util/LinkedHashSet;

    .line 764
    .line 765
    .line 766
    move-result-object v2

    .line 767
    invoke-virtual {v0, v2}, Laku;->a(Ljava/util/LinkedHashSet;)Laqf;

    .line 768
    .line 769
    .line 770
    move-result-object v0

    .line 771
    invoke-static {v0}, Lacyo;->c(Ljava/lang/Object;)V
    :try_end_11
    .catch Ljava/lang/RuntimeException; {:try_start_11 .. :try_end_11} :catch_0
    .catch Laqr; {:try_start_11 .. :try_end_11} :catch_8
    .catch Lamp; {:try_start_11 .. :try_end_11} :catch_7
    .catchall {:try_start_11 .. :try_end_11} :catchall_8

    .line 772
    .line 773
    .line 774
    goto :goto_b

    .line 775
    :catch_0
    move-exception v0

    .line 776
    move-object v7, v0

    .line 777
    :try_start_12
    const-string v0, "Camera LENS_FACING_BACK verification failed"

    .line 778
    .line 779
    const-string v2, "CameraValidator"

    .line 780
    .line 781
    invoke-static {v2, v0, v7}, Lamq;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 782
    .line 783
    .line 784
    goto :goto_c

    .line 785
    :cond_e
    :goto_b
    const/4 v7, 0x0

    .line 786
    :goto_c
    iget-object v0, v11, Lkew;->c:Ljava/lang/Object;

    .line 787
    .line 788
    check-cast v0, Laqs;

    .line 789
    .line 790
    iget-boolean v0, v0, Laqs;->b:Z
    :try_end_12
    .catch Laqr; {:try_start_12 .. :try_end_12} :catch_8
    .catch Lamp; {:try_start_12 .. :try_end_12} :catch_7
    .catch Ljava/lang/RuntimeException; {:try_start_12 .. :try_end_12} :catch_6
    .catchall {:try_start_12 .. :try_end_12} :catchall_8

    .line 791
    .line 792
    if-eqz v0, :cond_f

    .line 793
    .line 794
    :try_start_13
    sget-object v0, Laku;->a:Laku;

    .line 795
    .line 796
    invoke-virtual/range {v21 .. v21}, Laqo;->c()Ljava/util/LinkedHashSet;

    .line 797
    .line 798
    .line 799
    move-result-object v2

    .line 800
    invoke-virtual {v0, v2}, Laku;->a(Ljava/util/LinkedHashSet;)Laqf;

    .line 801
    .line 802
    .line 803
    move-result-object v0

    .line 804
    invoke-static {v0}, Lacyo;->c(Ljava/lang/Object;)V
    :try_end_13
    .catch Ljava/lang/RuntimeException; {:try_start_13 .. :try_end_13} :catch_1
    .catch Laqr; {:try_start_13 .. :try_end_13} :catch_8
    .catch Lamp; {:try_start_13 .. :try_end_13} :catch_7
    .catchall {:try_start_13 .. :try_end_13} :catchall_8

    .line 805
    .line 806
    .line 807
    goto :goto_d

    .line 808
    :catch_1
    move-exception v0

    .line 809
    :try_start_14
    const-string v2, "Camera LENS_FACING_FRONT verification failed"

    .line 810
    .line 811
    const-string v6, "CameraValidator"

    .line 812
    .line 813
    invoke-static {v6, v2, v0}, Lamq;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 814
    .line 815
    .line 816
    if-nez v7, :cond_f

    .line 817
    .line 818
    move-object v7, v0

    .line 819
    :cond_f
    :goto_d
    if-nez v7, :cond_11

    .line 820
    .line 821
    :goto_e
    const/4 v12, 0x1

    .line 822
    if-le v5, v12, :cond_10

    .line 823
    .line 824
    const/16 v17, 0x0

    .line 825
    .line 826
    invoke-static/range {v17 .. v17}, Lala;->e(Laql;)V

    .line 827
    .line 828
    .line 829
    :cond_10
    invoke-virtual {v1}, Lala;->b()V

    .line 830
    .line 831
    .line 832
    const/4 v15, 0x0

    .line 833
    invoke-virtual {v14, v15}, Lbdi;->b(Ljava/lang/Object;)Z

    .line 834
    .line 835
    .line 836
    goto/16 :goto_14

    .line 837
    .line 838
    :cond_11
    new-instance v0, Laqr;

    .line 839
    .line 840
    invoke-virtual/range {v21 .. v21}, Laqo;->c()Ljava/util/LinkedHashSet;

    .line 841
    .line 842
    .line 843
    move-result-object v2

    .line 844
    invoke-virtual {v2}, Ljava/util/LinkedHashSet;->size()I

    .line 845
    .line 846
    .line 847
    move-result v2

    .line 848
    invoke-direct {v0, v2, v7}, Laqr;-><init>(ILjava/lang/Throwable;)V

    .line 849
    .line 850
    .line 851
    throw v0

    .line 852
    :catchall_4
    move-exception v0

    .line 853
    move-object/from16 v19, v2

    .line 854
    .line 855
    move-object/from16 v20, v7

    .line 856
    .line 857
    monitor-exit v9

    .line 858
    throw v0
    :try_end_14
    .catch Laqr; {:try_start_14 .. :try_end_14} :catch_8
    .catch Lamp; {:try_start_14 .. :try_end_14} :catch_7
    .catch Ljava/lang/RuntimeException; {:try_start_14 .. :try_end_14} :catch_6
    .catchall {:try_start_14 .. :try_end_14} :catchall_8

    .line 859
    :catchall_5
    move-exception v0

    .line 860
    move-object/from16 v19, v2

    .line 861
    .line 862
    move-object/from16 v20, v7

    .line 863
    .line 864
    goto :goto_f

    .line 865
    :catch_2
    move-exception v0

    .line 866
    move-object/from16 v19, v2

    .line 867
    .line 868
    move-object/from16 v20, v7

    .line 869
    .line 870
    :try_start_15
    new-instance v2, Lamp;

    .line 871
    .line 872
    invoke-direct {v2, v0}, Lamp;-><init>(Ljava/lang/Throwable;)V

    .line 873
    .line 874
    .line 875
    throw v2

    .line 876
    :goto_f
    monitor-exit v9
    :try_end_15
    .catchall {:try_start_15 .. :try_end_15} :catchall_6

    .line 877
    :try_start_16
    throw v0

    .line 878
    :catchall_6
    move-exception v0

    .line 879
    goto :goto_f

    .line 880
    :cond_12
    move-object/from16 v19, v2

    .line 881
    .line 882
    move-object/from16 v20, v7

    .line 883
    .line 884
    new-instance v0, Lamp;

    .line 885
    .line 886
    new-instance v2, Ljava/lang/IllegalArgumentException;

    .line 887
    .line 888
    const-string v6, "Invalid app configuration provided. Missing CameraDeviceSurfaceManager."

    .line 889
    .line 890
    invoke-direct {v2, v6}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 891
    .line 892
    .line 893
    invoke-direct {v0, v2}, Lamp;-><init>(Ljava/lang/Throwable;)V

    .line 894
    .line 895
    .line 896
    throw v0

    .line 897
    :catch_3
    move-exception v0

    .line 898
    goto :goto_10

    .line 899
    :catch_4
    move-exception v0

    .line 900
    goto :goto_10

    .line 901
    :catch_5
    move-exception v0

    .line 902
    :goto_10
    move-object/from16 v19, v2

    .line 903
    .line 904
    move-object/from16 v20, v7

    .line 905
    .line 906
    goto :goto_12

    .line 907
    :cond_13
    move-object/from16 v19, v2

    .line 908
    .line 909
    move-object/from16 v20, v6

    .line 910
    .line 911
    new-instance v0, Lamp;

    .line 912
    .line 913
    new-instance v2, Ljava/lang/IllegalArgumentException;

    .line 914
    .line 915
    const-string v6, "Invalid app configuration provided. Missing UseCaseConfigFactory."

    .line 916
    .line 917
    invoke-direct {v2, v6}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 918
    .line 919
    .line 920
    invoke-direct {v0, v2}, Lamp;-><init>(Ljava/lang/Throwable;)V

    .line 921
    .line 922
    .line 923
    throw v0

    .line 924
    :cond_14
    move-object/from16 v19, v2

    .line 925
    .line 926
    move-object/from16 v20, v6

    .line 927
    .line 928
    new-instance v0, Lamp;

    .line 929
    .line 930
    new-instance v2, Ljava/lang/IllegalArgumentException;

    .line 931
    .line 932
    const-string v6, "Invalid app configuration provided. Missing CameraFactory."

    .line 933
    .line 934
    invoke-direct {v2, v6}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 935
    .line 936
    .line 937
    invoke-direct {v0, v2}, Lamp;-><init>(Ljava/lang/Throwable;)V

    .line 938
    .line 939
    .line 940
    throw v0
    :try_end_16
    .catch Laqr; {:try_start_16 .. :try_end_16} :catch_8
    .catch Lamp; {:try_start_16 .. :try_end_16} :catch_7
    .catch Ljava/lang/RuntimeException; {:try_start_16 .. :try_end_16} :catch_6
    .catchall {:try_start_16 .. :try_end_16} :catchall_8

    .line 941
    :catch_6
    move-exception v0

    .line 942
    goto :goto_12

    .line 943
    :catch_7
    move-exception v0

    .line 944
    goto :goto_12

    .line 945
    :catch_8
    move-exception v0

    .line 946
    goto :goto_12

    .line 947
    :catch_9
    move-exception v0

    .line 948
    goto :goto_11

    .line 949
    :catch_a
    move-exception v0

    .line 950
    goto :goto_11

    .line 951
    :catch_b
    move-exception v0

    .line 952
    :goto_11
    move-object/from16 v19, v2

    .line 953
    .line 954
    move-object/from16 v20, v6

    .line 955
    .line 956
    :goto_12
    :try_start_17
    new-instance v2, Laql;

    .line 957
    .line 958
    invoke-direct {v2, v3, v4, v0}, Laql;-><init>(JLjava/lang/Throwable;)V

    .line 959
    .line 960
    .line 961
    iget-object v6, v1, Lala;->k:Lanb;

    .line 962
    .line 963
    invoke-interface {v6, v2}, Lanb;->a(Laql;)Lana;

    .line 964
    .line 965
    .line 966
    move-result-object v9

    .line 967
    invoke-static {v2}, Lala;->e(Laql;)V

    .line 968
    .line 969
    .line 970
    iget-boolean v2, v9, Lana;->e:Z

    .line 971
    .line 972
    if-eqz v2, :cond_16

    .line 973
    .line 974
    const v2, 0x7fffffff

    .line 975
    .line 976
    .line 977
    if-ge v5, v2, :cond_16

    .line 978
    .line 979
    const-string v2, "CameraX"

    .line 980
    .line 981
    new-instance v6, Ljava/lang/StringBuilder;

    .line 982
    .line 983
    invoke-direct {v6}, Ljava/lang/StringBuilder;-><init>()V

    .line 984
    .line 985
    .line 986
    const-string v7, "Retry init. Start time "

    .line 987
    .line 988
    invoke-virtual {v6, v7}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 989
    .line 990
    .line 991
    invoke-virtual {v6, v3, v4}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    .line 992
    .line 993
    .line 994
    const-string v7, " current time "

    .line 995
    .line 996
    invoke-virtual {v6, v7}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 997
    .line 998
    .line 999
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 1000
    .line 1001
    .line 1002
    move-result-wide v7

    .line 1003
    invoke-virtual {v6, v7, v8}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    .line 1004
    .line 1005
    .line 1006
    invoke-virtual {v6}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 1007
    .line 1008
    .line 1009
    move-result-object v6

    .line 1010
    invoke-static {v2, v6, v0}, Lamq;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 1011
    .line 1012
    .line 1013
    iget-object v10, v1, Lala;->g:Landroid/os/Handler;

    .line 1014
    .line 1015
    new-instance v0, Llbz;

    .line 1016
    .line 1017
    const/4 v8, 0x1

    .line 1018
    move-object v7, v14

    .line 1019
    move-object/from16 v2, v19

    .line 1020
    .line 1021
    move-object/from16 v6, v20

    .line 1022
    .line 1023
    invoke-direct/range {v0 .. v8}, Llbz;-><init>(Lala;Ljava/util/concurrent/Executor;JILandroid/content/Context;Lbdi;I)V

    .line 1024
    .line 1025
    .line 1026
    iget-wide v2, v9, Lana;->d:J

    .line 1027
    .line 1028
    const-string v4, "retry_token"

    .line 1029
    .line 1030
    sget v5, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 1031
    .line 1032
    const/16 v6, 0x1c

    .line 1033
    .line 1034
    if-lt v5, v6, :cond_15

    .line 1035
    .line 1036
    const-string v4, "retry_token"

    .line 1037
    .line 1038
    invoke-static {v10, v0, v4, v2, v3}, Lfe$$ExternalSyntheticApiModelOutline0;->m(Landroid/os/Handler;Ljava/lang/Runnable;Ljava/lang/Object;J)Z

    .line 1039
    .line 1040
    .line 1041
    goto :goto_13

    .line 1042
    :cond_15
    invoke-static {v10, v0}, Landroid/os/Message;->obtain(Landroid/os/Handler;Ljava/lang/Runnable;)Landroid/os/Message;

    .line 1043
    .line 1044
    .line 1045
    move-result-object v0

    .line 1046
    iput-object v4, v0, Landroid/os/Message;->obj:Ljava/lang/Object;

    .line 1047
    .line 1048
    invoke-virtual {v10, v0, v2, v3}, Landroid/os/Handler;->sendMessageDelayed(Landroid/os/Message;J)Z

    .line 1049
    .line 1050
    .line 1051
    goto :goto_13

    .line 1052
    :cond_16
    move-object v7, v14

    .line 1053
    iget-object v2, v1, Lala;->d:Ljava/lang/Object;

    .line 1054
    .line 1055
    monitor-enter v2
    :try_end_17
    .catchall {:try_start_17 .. :try_end_17} :catchall_8

    .line 1056
    const/4 v8, 0x3

    .line 1057
    :try_start_18
    iput v8, v1, Lala;->q:I

    .line 1058
    .line 1059
    monitor-exit v2
    :try_end_18
    .catchall {:try_start_18 .. :try_end_18} :catchall_7

    .line 1060
    :try_start_19
    iget-boolean v2, v9, Lana;->f:Z

    .line 1061
    .line 1062
    if-eqz v2, :cond_17

    .line 1063
    .line 1064
    invoke-virtual {v1}, Lala;->b()V

    .line 1065
    .line 1066
    .line 1067
    const/4 v15, 0x0

    .line 1068
    invoke-virtual {v7, v15}, Lbdi;->b(Ljava/lang/Object;)Z

    .line 1069
    .line 1070
    .line 1071
    goto :goto_14

    .line 1072
    :cond_17
    instance-of v2, v0, Laqr;

    .line 1073
    .line 1074
    if-eqz v2, :cond_18

    .line 1075
    .line 1076
    new-instance v2, Ljava/lang/StringBuilder;

    .line 1077
    .line 1078
    invoke-direct {v2}, Ljava/lang/StringBuilder;-><init>()V

    .line 1079
    .line 1080
    .line 1081
    const-string v3, "Device reporting less cameras than anticipated. On real devices: Retrying initialization might resolve temporary camera errors. On emulators: Ensure virtual camera configuration matches supported camera features as reported by PackageManager#hasSystemFeature. Available cameras: "

    .line 1082
    .line 1083
    invoke-virtual {v2, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 1084
    .line 1085
    .line 1086
    move-object v3, v0

    .line 1087
    check-cast v3, Laqr;

    .line 1088
    .line 1089
    iget v3, v3, Laqr;->a:I

    .line 1090
    .line 1091
    invoke-virtual {v2, v3}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 1092
    .line 1093
    .line 1094
    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 1095
    .line 1096
    .line 1097
    move-result-object v2

    .line 1098
    const-string v3, "CameraX"

    .line 1099
    .line 1100
    invoke-static {v3, v2, v0}, Lamq;->b(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 1101
    .line 1102
    .line 1103
    new-instance v0, Lamp;

    .line 1104
    .line 1105
    new-instance v3, Lakx;

    .line 1106
    .line 1107
    invoke-direct {v3, v2}, Lakx;-><init>(Ljava/lang/String;)V

    .line 1108
    .line 1109
    .line 1110
    invoke-direct {v0, v3}, Lamp;-><init>(Ljava/lang/Throwable;)V

    .line 1111
    .line 1112
    .line 1113
    invoke-virtual {v7, v0}, Lbdi;->d(Ljava/lang/Throwable;)Z

    .line 1114
    .line 1115
    .line 1116
    goto :goto_13

    .line 1117
    :cond_18
    instance-of v2, v0, Lamp;

    .line 1118
    .line 1119
    if-eqz v2, :cond_19

    .line 1120
    .line 1121
    invoke-virtual {v7, v0}, Lbdi;->d(Ljava/lang/Throwable;)Z

    .line 1122
    .line 1123
    .line 1124
    goto :goto_13

    .line 1125
    :cond_19
    new-instance v2, Lamp;

    .line 1126
    .line 1127
    invoke-direct {v2, v0}, Lamp;-><init>(Ljava/lang/Throwable;)V

    .line 1128
    .line 1129
    .line 1130
    invoke-virtual {v7, v2}, Lbdi;->d(Ljava/lang/Throwable;)Z

    .line 1131
    .line 1132
    .line 1133
    :goto_13
    iget-object v0, v1, Lala;->m:Laqk;

    .line 1134
    .line 1135
    invoke-virtual {v0}, Laqk;->e()V
    :try_end_19
    .catchall {:try_start_19 .. :try_end_19} :catchall_8

    .line 1136
    .line 1137
    .line 1138
    :goto_14
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 1139
    .line 1140
    .line 1141
    return-void

    .line 1142
    :goto_15
    :try_start_1a
    monitor-exit v2
    :try_end_1a
    .catchall {:try_start_1a .. :try_end_1a} :catchall_7

    .line 1143
    :try_start_1b
    throw v0
    :try_end_1b
    .catchall {:try_start_1b .. :try_end_1b} :catchall_8

    .line 1144
    :catchall_7
    move-exception v0

    .line 1145
    goto :goto_15

    .line 1146
    :catchall_8
    move-exception v0

    .line 1147
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 1148
    .line 1149
    .line 1150
    throw v0
.end method
