.class public Lnhl;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lqkk;


# static fields
.field private static final a:Lxhg;


# instance fields
.field private final b:Lqhw;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/backup/FileRestoreModule"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lnhl;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Lqhw;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lnhl;->b:Lqhw;

    .line 5
    .line 6
    return-void
.end method

.method private static a(Landroid/content/Context;)V
    .locals 0

    .line 1
    invoke-static {p0}, Lnhe;->m(Landroid/content/Context;)V

    .line 2
    .line 3
    .line 4
    invoke-static {p0}, Lnhe;->p(Landroid/content/Context;)V

    .line 5
    .line 6
    .line 7
    invoke-static {p0}, Lnhe;->o(Landroid/content/Context;)V

    .line 8
    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method public final synthetic dump(Landroid/util/Printer;Z)V
    .locals 0

    .line 6
    return-void
.end method

.method public final synthetic dump(Loby;Landroid/util/Printer;Z)V
    .locals 0

    .line 1
    const/4 p1, 0x0

    .line 2
    invoke-interface {p0, p2, p1}, Lobz;->dump(Landroid/util/Printer;Z)V

    .line 3
    .line 4
    .line 5
    return-void
.end method

.method public final gb(Landroid/content/Context;Lqkv;)V
    .locals 18

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    const-string v2, "last_manual_restore_app_version"

    .line 6
    .line 7
    const-string v3, "restore_times"

    .line 8
    .line 9
    const-string v4, "FileRestoreModule.onCreate"

    .line 10
    .line 11
    invoke-static {v4}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 12
    .line 13
    .line 14
    :try_start_0
    const-string v4, "Expected not in UI thread, but is."

    .line 15
    .line 16
    invoke-static {v4}, Lpjh;->aB(Ljava/lang/String;)V

    .line 17
    .line 18
    .line 19
    const-string v4, "FileRestoreModule.java"

    .line 20
    .line 21
    invoke-static {v1}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 22
    .line 23
    .line 24
    move-result-object v5

    .line 25
    const-string v6, "restore_app_version"

    .line 26
    .line 27
    const/4 v7, -0x1

    .line 28
    invoke-virtual {v5, v6, v7}, Lcgm;->b(Ljava/lang/String;I)I

    .line 29
    .line 30
    .line 31
    move-result v6
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 32
    const-string v8, "maybePerformRestore"

    .line 33
    .line 34
    const-string v9, "com/google/android/libraries/inputmethod/backup/FileRestoreModule"

    .line 35
    .line 36
    if-ne v6, v7, :cond_0

    .line 37
    .line 38
    :try_start_1
    sget-object v0, Lnhl;->a:Lxhg;

    .line 39
    .line 40
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 41
    .line 42
    .line 43
    move-result-object v0

    .line 44
    check-cast v0, Lxhd;

    .line 45
    .line 46
    const/16 v2, 0x34

    .line 47
    .line 48
    invoke-interface {v0, v9, v8, v2, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 49
    .line 50
    .line 51
    move-result-object v0

    .line 52
    check-cast v0, Lxhd;

    .line 53
    .line 54
    const-string v2, "There is no restore app version, skip restore"

    .line 55
    .line 56
    invoke-interface {v0, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 57
    .line 58
    .line 59
    goto/16 :goto_3

    .line 60
    .line 61
    :cond_0
    const-wide/16 v6, -0x1

    .line 62
    .line 63
    invoke-virtual {v5, v2, v6, v7}, Lcgm;->c(Ljava/lang/String;J)J

    .line 64
    .line 65
    .line 66
    move-result-wide v10

    .line 67
    invoke-static {v1}, Lskm;->c(Landroid/content/Context;)J

    .line 68
    .line 69
    .line 70
    move-result-wide v12

    .line 71
    cmp-long v6, v10, v6

    .line 72
    .line 73
    if-eqz v6, :cond_b

    .line 74
    .line 75
    cmp-long v6, v12, v10

    .line 76
    .line 77
    if-lez v6, :cond_b

    .line 78
    .line 79
    const/4 v6, 0x0

    .line 80
    invoke-virtual {v5, v3, v6}, Lcgm;->b(Ljava/lang/String;I)I

    .line 81
    .line 82
    .line 83
    move-result v7

    .line 84
    const/4 v10, 0x1

    .line 85
    if-ne v7, v10, :cond_1

    .line 86
    .line 87
    const-string v7, "restore_timestamp"

    .line 88
    .line 89
    const-wide/16 v14, 0x0

    .line 90
    .line 91
    invoke-virtual {v5, v7, v14, v15}, Lcgm;->c(Ljava/lang/String;J)J

    .line 92
    .line 93
    .line 94
    move-result-wide v14

    .line 95
    sget-object v7, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 96
    .line 97
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 98
    .line 99
    .line 100
    move-result-object v7

    .line 101
    invoke-virtual {v7}, Lj$/time/Instant;->toEpochMilli()J

    .line 102
    .line 103
    .line 104
    move-result-wide v16

    .line 105
    sub-long v16, v16, v14

    .line 106
    .line 107
    const-wide/32 v14, 0x36ee80

    .line 108
    .line 109
    .line 110
    div-long v16, v16, v14

    .line 111
    .line 112
    iget-object v7, v0, Lnhl;->b:Lqhw;

    .line 113
    .line 114
    sget-object v11, Lnhf;->d:Lnhf;

    .line 115
    .line 116
    invoke-static/range {v16 .. v17}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 117
    .line 118
    .line 119
    move-result-object v14

    .line 120
    new-array v15, v10, [Ljava/lang/Object;

    .line 121
    .line 122
    aput-object v14, v15, v6

    .line 123
    .line 124
    invoke-interface {v7, v11, v15}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 125
    .line 126
    .line 127
    :cond_1
    invoke-static {v1}, Lnhe;->b(Landroid/content/Context;)Lnhu;

    .line 128
    .line 129
    .line 130
    move-result-object v7

    .line 131
    if-eqz v7, :cond_a

    .line 132
    .line 133
    iget-object v11, v7, Lnhu;->b:Laaxu;

    .line 134
    .line 135
    invoke-interface {v11}, Laaxu;->size()I

    .line 136
    .line 137
    .line 138
    move-result v11

    .line 139
    if-eqz v11, :cond_a

    .line 140
    .line 141
    new-instance v4, Lazo;

    .line 142
    .line 143
    invoke-direct {v4}, Lazo;-><init>()V

    .line 144
    .line 145
    .line 146
    iget-object v8, v7, Lnhu;->b:Laaxu;

    .line 147
    .line 148
    invoke-interface {v8}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 149
    .line 150
    .line 151
    move-result-object v8

    .line 152
    :goto_0
    invoke-interface {v8}, Ljava/util/Iterator;->hasNext()Z

    .line 153
    .line 154
    .line 155
    move-result v9

    .line 156
    if-eqz v9, :cond_6

    .line 157
    .line 158
    invoke-interface {v8}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 159
    .line 160
    .line 161
    move-result-object v9

    .line 162
    check-cast v9, Lnhw;

    .line 163
    .line 164
    iget-object v11, v9, Lnhw;->d:Laaxu;

    .line 165
    .line 166
    invoke-interface {v11}, Ljava/util/List;->isEmpty()Z

    .line 167
    .line 168
    .line 169
    move-result v14

    .line 170
    if-nez v14, :cond_4

    .line 171
    .line 172
    iget-object v9, v9, Lnhw;->c:Ljava/lang/String;

    .line 173
    .line 174
    new-instance v14, Lazo;

    .line 175
    .line 176
    invoke-direct {v14}, Lazo;-><init>()V

    .line 177
    .line 178
    .line 179
    invoke-interface {v11}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 180
    .line 181
    .line 182
    move-result-object v11

    .line 183
    :goto_1
    invoke-interface {v11}, Ljava/util/Iterator;->hasNext()Z

    .line 184
    .line 185
    .line 186
    move-result v15

    .line 187
    if-eqz v15, :cond_3

    .line 188
    .line 189
    invoke-interface {v11}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 190
    .line 191
    .line 192
    move-result-object v15

    .line 193
    check-cast v15, Lnhv;

    .line 194
    .line 195
    move/from16 p2, v10

    .line 196
    .line 197
    iget-object v10, v15, Lnhv;->c:Ljava/lang/String;

    .line 198
    .line 199
    invoke-static {v1, v9, v10}, Lnhe;->i(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;)Ljava/io/File;

    .line 200
    .line 201
    .line 202
    move-result-object v10

    .line 203
    invoke-virtual {v10}, Ljava/io/File;->exists()Z

    .line 204
    .line 205
    .line 206
    move-result v16

    .line 207
    if-eqz v16, :cond_2

    .line 208
    .line 209
    iget-object v15, v15, Lnhv;->c:Ljava/lang/String;

    .line 210
    .line 211
    invoke-interface {v14, v15, v10}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 212
    .line 213
    .line 214
    :cond_2
    move/from16 v10, p2

    .line 215
    .line 216
    goto :goto_1

    .line 217
    :cond_3
    move/from16 p2, v10

    .line 218
    .line 219
    invoke-interface {v14}, Ljava/util/Map;->isEmpty()Z

    .line 220
    .line 221
    .line 222
    move-result v10

    .line 223
    if-nez v10, :cond_5

    .line 224
    .line 225
    invoke-static {v14}, Lwze;->i(Ljava/util/Map;)Lwze;

    .line 226
    .line 227
    .line 228
    move-result-object v10

    .line 229
    invoke-interface {v4, v9, v10}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 230
    .line 231
    .line 232
    goto :goto_2

    .line 233
    :cond_4
    move/from16 p2, v10

    .line 234
    .line 235
    :cond_5
    :goto_2
    move/from16 v10, p2

    .line 236
    .line 237
    goto :goto_0

    .line 238
    :cond_6
    move/from16 p2, v10

    .line 239
    .line 240
    invoke-static {v1, v4}, Lnhk;->c(Landroid/content/Context;Ljava/util/Map;)Z

    .line 241
    .line 242
    .line 243
    move-result v4

    .line 244
    if-eqz v4, :cond_7

    .line 245
    .line 246
    iget-object v0, v0, Lnhl;->b:Lqhw;

    .line 247
    .line 248
    sget-object v2, Lnhf;->c:Lnhf;

    .line 249
    .line 250
    invoke-virtual {v5, v3, v6}, Lcgm;->b(Ljava/lang/String;I)I

    .line 251
    .line 252
    .line 253
    move-result v3

    .line 254
    add-int/lit8 v3, v3, 0x1

    .line 255
    .line 256
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 257
    .line 258
    .line 259
    move-result-object v3

    .line 260
    move/from16 v4, p2

    .line 261
    .line 262
    new-array v4, v4, [Ljava/lang/Object;

    .line 263
    .line 264
    aput-object v3, v4, v6

    .line 265
    .line 266
    invoke-interface {v0, v2, v4}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 267
    .line 268
    .line 269
    invoke-static {v1}, Lnhl;->a(Landroid/content/Context;)V

    .line 270
    .line 271
    .line 272
    goto/16 :goto_3

    .line 273
    .line 274
    :cond_7
    invoke-static {v1, v7}, Lnhk;->a(Landroid/content/Context;Lnhu;)Lnhu;

    .line 275
    .line 276
    .line 277
    move-result-object v0

    .line 278
    iget-object v4, v0, Lnhu;->b:Laaxu;

    .line 279
    .line 280
    invoke-interface {v4}, Laaxu;->size()I

    .line 281
    .line 282
    .line 283
    move-result v4

    .line 284
    if-nez v4, :cond_8

    .line 285
    .line 286
    invoke-static {v1}, Lnhl;->a(Landroid/content/Context;)V

    .line 287
    .line 288
    .line 289
    goto :goto_3

    .line 290
    :cond_8
    invoke-static {v1, v0}, Lnhe;->w(Landroid/content/Context;Lnhu;)Z

    .line 291
    .line 292
    .line 293
    move-result v0

    .line 294
    if-eqz v0, :cond_9

    .line 295
    .line 296
    invoke-static {v1}, Lnhe;->m(Landroid/content/Context;)V

    .line 297
    .line 298
    .line 299
    :cond_9
    invoke-virtual {v5, v2, v12, v13}, Lcgm;->h(Ljava/lang/String;J)V

    .line 300
    .line 301
    .line 302
    invoke-virtual {v5, v3, v6}, Lcgm;->b(Ljava/lang/String;I)I

    .line 303
    .line 304
    .line 305
    move-result v0

    .line 306
    const/4 v4, 0x1

    .line 307
    add-int/2addr v0, v4

    .line 308
    invoke-virtual {v5, v3, v0}, Lcgm;->g(Ljava/lang/String;I)V

    .line 309
    .line 310
    .line 311
    goto :goto_3

    .line 312
    :cond_a
    sget-object v2, Lnhl;->a:Lxhg;

    .line 313
    .line 314
    invoke-virtual {v2}, Lxgw;->b()Lxhu;

    .line 315
    .line 316
    .line 317
    move-result-object v2

    .line 318
    check-cast v2, Lxhd;

    .line 319
    .line 320
    const/16 v7, 0x42

    .line 321
    .line 322
    invoke-interface {v2, v9, v8, v7, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 323
    .line 324
    .line 325
    move-result-object v2

    .line 326
    check-cast v2, Lxhd;

    .line 327
    .line 328
    const-string v4, "There is no backup entry in backup data."

    .line 329
    .line 330
    invoke-interface {v2, v4}, Lxhd;->t(Ljava/lang/String;)V

    .line 331
    .line 332
    .line 333
    iget-object v0, v0, Lnhl;->b:Lqhw;

    .line 334
    .line 335
    sget-object v2, Lnhf;->c:Lnhf;

    .line 336
    .line 337
    invoke-virtual {v5, v3, v6}, Lcgm;->b(Ljava/lang/String;I)I

    .line 338
    .line 339
    .line 340
    move-result v3

    .line 341
    const/4 v4, 0x1

    .line 342
    add-int/2addr v3, v4

    .line 343
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 344
    .line 345
    .line 346
    move-result-object v3

    .line 347
    new-array v5, v4, [Ljava/lang/Object;

    .line 348
    .line 349
    aput-object v3, v5, v6

    .line 350
    .line 351
    invoke-interface {v0, v2, v5}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 352
    .line 353
    .line 354
    sget-object v2, Lnhf;->b:Lnhf;

    .line 355
    .line 356
    const/4 v3, 0x4

    .line 357
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 358
    .line 359
    .line 360
    move-result-object v3

    .line 361
    new-array v4, v4, [Ljava/lang/Object;

    .line 362
    .line 363
    aput-object v3, v4, v6

    .line 364
    .line 365
    invoke-interface {v0, v2, v4}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 366
    .line 367
    .line 368
    invoke-static {v1}, Lnhl;->a(Landroid/content/Context;)V

    .line 369
    .line 370
    .line 371
    goto :goto_3

    .line 372
    :cond_b
    sget-object v0, Lnhl;->a:Lxhg;

    .line 373
    .line 374
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 375
    .line 376
    .line 377
    move-result-object v0

    .line 378
    check-cast v0, Lxhd;

    .line 379
    .line 380
    const/16 v2, 0x3b

    .line 381
    .line 382
    invoke-interface {v0, v9, v8, v2, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 383
    .line 384
    .line 385
    move-result-object v0

    .line 386
    check-cast v0, Lxhd;

    .line 387
    .line 388
    const-string v2, "Skip restore and try next time because it is not apk upgrade."

    .line 389
    .line 390
    invoke-interface {v0, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 391
    .line 392
    .line 393
    :goto_3
    invoke-static {v1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->getInstance(Landroid/content/Context;)Lcom/google/android/libraries/inputmethod/module/ModuleManager;

    .line 394
    .line 395
    .line 396
    move-result-object v0

    .line 397
    const-class v1, Lnhl;

    .line 398
    .line 399
    invoke-virtual {v0, v1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->h(Ljava/lang/Class;)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 400
    .line 401
    .line 402
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 403
    .line 404
    .line 405
    return-void

    .line 406
    :catchall_0
    move-exception v0

    .line 407
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 408
    .line 409
    .line 410
    throw v0
.end method

.method public final gc()V
    .locals 0

    .line 1
    const-string p0, "FileRestoreModule.onDestroy"

    .line 2
    .line 3
    invoke-static {p0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 7
    .line 8
    .line 9
    return-void
.end method

.method public final getDumpableTag()Ljava/lang/String;
    .locals 0

    .line 1
    const-string p0, "FileRestoreModule"

    .line 2
    .line 3
    return-object p0
.end method

.method public final synthetic supportDumpOnWorkerThread()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method
