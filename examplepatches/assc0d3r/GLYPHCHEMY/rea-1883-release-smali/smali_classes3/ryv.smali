.class public final synthetic Lryv;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/concurrent/Callable;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Lryv;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lryv;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final call()Ljava/lang/Object;
    .locals 25

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget v1, v0, Lryv;->$cid:I

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    const/4 v3, 0x1

    .line 7
    const/4 v4, 0x0

    .line 8
    packed-switch v1, :pswitch_data_0

    .line 9
    .line 10
    .line 11
    sget v1, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 12
    .line 13
    const/16 v5, 0x1d

    .line 14
    .line 15
    if-lt v1, v5, :cond_13

    .line 16
    .line 17
    const/high16 v1, 0x10000000

    .line 18
    .line 19
    goto/16 :goto_9

    .line 20
    .line 21
    :pswitch_0
    iget-object v0, v0, Lryv;->a:Ljava/lang/Object;

    .line 22
    .line 23
    check-cast v0, Lzxp;

    .line 24
    .line 25
    invoke-virtual {v0}, Lzxp;->b()Ljava/lang/String;

    .line 26
    .line 27
    .line 28
    move-result-object v4

    .line 29
    return-object v4

    .line 30
    :pswitch_1
    iget-object v0, v0, Lryv;->a:Ljava/lang/Object;

    .line 31
    .line 32
    check-cast v0, Laate;

    .line 33
    .line 34
    iget-object v0, v0, Laate;->f:Ljava/lang/String;

    .line 35
    .line 36
    sget-object v1, Llns;->a:Llns;

    .line 37
    .line 38
    invoke-virtual {v1, v0}, Llns;->a(Ljava/lang/String;)Ljava/lang/String;

    .line 39
    .line 40
    .line 41
    move-result-object v4

    .line 42
    return-object v4

    .line 43
    :pswitch_2
    iget-object v1, v0, Lryv;->a:Ljava/lang/Object;

    .line 44
    .line 45
    monitor-enter v1

    .line 46
    :try_start_0
    move-object v0, v1

    .line 47
    check-cast v0, Lyug;

    .line 48
    .line 49
    iget-object v0, v0, Lyug;->a:Lyuk;

    .line 50
    .line 51
    invoke-interface {v0}, Lyuk;->a()Ljava/lang/Object;

    .line 52
    .line 53
    .line 54
    move-result-object v0

    .line 55
    check-cast v0, Lyum;

    .line 56
    .line 57
    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    .line 58
    .line 59
    .line 60
    move-result-wide v2

    .line 61
    move-object v5, v1

    .line 62
    check-cast v5, Lyug;

    .line 63
    .line 64
    iget-object v5, v5, Lyug;->b:Lyuk;

    .line 65
    .line 66
    invoke-interface {v5}, Lyuk;->a()Ljava/lang/Object;

    .line 67
    .line 68
    .line 69
    move-result-object v5

    .line 70
    check-cast v5, Lyuq;

    .line 71
    .line 72
    invoke-interface {v5}, Lyuq;->a()Ljava/lang/String;

    .line 73
    .line 74
    .line 75
    move-result-object v5

    .line 76
    invoke-virtual {v0, v2, v3, v5}, Lyum;->c(JLjava/lang/String;)V

    .line 77
    .line 78
    .line 79
    monitor-exit v1

    .line 80
    return-object v4

    .line 81
    :goto_0
    monitor-exit v1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 82
    throw v0

    .line 83
    :catchall_0
    move-exception v0

    .line 84
    goto :goto_0

    .line 85
    :pswitch_3
    iget-object v0, v0, Lryv;->a:Ljava/lang/Object;

    .line 86
    .line 87
    check-cast v0, Lvoq;

    .line 88
    .line 89
    iget-object v1, v0, Lvoq;->e:Landroid/content/SharedPreferences;

    .line 90
    .line 91
    invoke-interface {v1}, Landroid/content/SharedPreferences;->getAll()Ljava/util/Map;

    .line 92
    .line 93
    .line 94
    move-result-object v1

    .line 95
    invoke-interface {v1}, Ljava/util/Map;->keySet()Ljava/util/Set;

    .line 96
    .line 97
    .line 98
    move-result-object v1

    .line 99
    iget-object v2, v0, Lvoq;->e:Landroid/content/SharedPreferences;

    .line 100
    .line 101
    invoke-interface {v2}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences$Editor;

    .line 102
    .line 103
    .line 104
    move-result-object v2

    .line 105
    invoke-interface {v1}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 106
    .line 107
    .line 108
    move-result-object v1

    .line 109
    :goto_1
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 110
    .line 111
    .line 112
    move-result v3

    .line 113
    if-eqz v3, :cond_0

    .line 114
    .line 115
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 116
    .line 117
    .line 118
    move-result-object v3

    .line 119
    check-cast v3, Ljava/lang/String;

    .line 120
    .line 121
    invoke-interface {v2, v3}, Landroid/content/SharedPreferences$Editor;->remove(Ljava/lang/String;)Landroid/content/SharedPreferences$Editor;

    .line 122
    .line 123
    .line 124
    goto :goto_1

    .line 125
    :cond_0
    invoke-interface {v2}, Landroid/content/SharedPreferences$Editor;->commit()Z

    .line 126
    .line 127
    .line 128
    move-result v1

    .line 129
    if-nez v1, :cond_17

    .line 130
    .line 131
    iget-object v0, v0, Lvoq;->c:Ljava/lang/String;

    .line 132
    .line 133
    const-string v1, "Failed to remove migrated SharedPreferences keys: "

    .line 134
    .line 135
    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 136
    .line 137
    .line 138
    move-result-object v0

    .line 139
    new-instance v2, Ljava/io/IOException;

    .line 140
    .line 141
    invoke-virtual {v1, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 142
    .line 143
    .line 144
    move-result-object v0

    .line 145
    invoke-direct {v2, v0}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 146
    .line 147
    .line 148
    throw v2

    .line 149
    :pswitch_4
    iget-object v0, v0, Lryv;->a:Ljava/lang/Object;

    .line 150
    .line 151
    check-cast v0, Lvnn;

    .line 152
    .line 153
    iget-object v1, v0, Lvnn;->a:Landroid/net/Uri;

    .line 154
    .line 155
    iget-object v0, v0, Lvnn;->e:Lysr;

    .line 156
    .line 157
    invoke-virtual {v0, v1}, Lysr;->g(Landroid/net/Uri;)J

    .line 158
    .line 159
    .line 160
    move-result-wide v0

    .line 161
    invoke-static {v0, v1}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 162
    .line 163
    .line 164
    move-result-object v4

    .line 165
    return-object v4

    .line 166
    :pswitch_5
    iget-object v0, v0, Lryv;->a:Ljava/lang/Object;

    .line 167
    .line 168
    check-cast v0, Lvly;

    .line 169
    .line 170
    invoke-virtual {v0}, Lvly;->b()Ljava/io/File;

    .line 171
    .line 172
    .line 173
    move-result-object v1

    .line 174
    invoke-virtual {v1}, Ljava/io/File;->exists()Z

    .line 175
    .line 176
    .line 177
    move-result v2

    .line 178
    if-nez v2, :cond_3

    .line 179
    .line 180
    iget-object v2, v0, Lvly;->g:Lvlt;

    .line 181
    .line 182
    iget-object v3, v0, Lvly;->b:Ljava/lang/String;

    .line 183
    .line 184
    iget-object v4, v0, Lvly;->c:Ljava/util/Locale;

    .line 185
    .line 186
    iget-object v0, v0, Lvly;->e:Lzvt;

    .line 187
    .line 188
    invoke-virtual {v2, v3, v4, v0}, Lvlt;->e(Ljava/lang/String;Ljava/util/Locale;Lzvt;)Laawz;

    .line 189
    .line 190
    .line 191
    move-result-object v0

    .line 192
    invoke-virtual {v0}, Laawz;->O()V

    .line 193
    .line 194
    .line 195
    iget-object v3, v0, Laawz;->b:Laaxe;

    .line 196
    .line 197
    check-cast v3, Lzvy;

    .line 198
    .line 199
    sget-object v4, Lzvy;->a:Lzvy;

    .line 200
    .line 201
    sget-object v4, Laayr;->a:Laayr;

    .line 202
    .line 203
    iput-object v4, v3, Lzvy;->h:Laaxu;

    .line 204
    .line 205
    invoke-virtual {v0}, Laawz;->O()V

    .line 206
    .line 207
    .line 208
    iget-object v3, v0, Laawz;->b:Laaxe;

    .line 209
    .line 210
    check-cast v3, Lzvy;

    .line 211
    .line 212
    iput-object v4, v3, Lzvy;->e:Laaxu;

    .line 213
    .line 214
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 215
    .line 216
    .line 217
    move-result-object v0

    .line 218
    check-cast v0, Lzvy;

    .line 219
    .line 220
    invoke-virtual {v0}, Laavp;->j()[B

    .line 221
    .line 222
    .line 223
    move-result-object v0

    .line 224
    invoke-static {v0}, Ljava/util/Arrays;->hashCode([B)I

    .line 225
    .line 226
    .line 227
    move-result v0

    .line 228
    int-to-long v3, v0

    .line 229
    invoke-static {v3, v4}, Ljava/lang/Long;->toString(J)Ljava/lang/String;

    .line 230
    .line 231
    .line 232
    move-result-object v0

    .line 233
    invoke-static {v0}, Lswf;->p(Ljava/lang/String;)Ljava/lang/String;

    .line 234
    .line 235
    .line 236
    move-result-object v0

    .line 237
    new-instance v3, Ljava/io/File;

    .line 238
    .line 239
    invoke-virtual {v2}, Lvlt;->c()Ljava/io/File;

    .line 240
    .line 241
    .line 242
    move-result-object v2

    .line 243
    invoke-direct {v3, v2, v0}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 244
    .line 245
    .line 246
    invoke-virtual {v3}, Ljava/io/File;->exists()Z

    .line 247
    .line 248
    .line 249
    move-result v0

    .line 250
    if-eqz v0, :cond_2

    .line 251
    .line 252
    invoke-virtual {v1}, Ljava/io/File;->exists()Z

    .line 253
    .line 254
    .line 255
    move-result v0

    .line 256
    if-nez v0, :cond_2

    .line 257
    .line 258
    :try_start_1
    invoke-virtual {v3, v1}, Ljava/io/File;->renameTo(Ljava/io/File;)Z

    .line 259
    .line 260
    .line 261
    move-result v0

    .line 262
    if-eqz v0, :cond_1

    .line 263
    .line 264
    move-object v3, v1

    .line 265
    goto :goto_2

    .line 266
    :cond_1
    const-string v0, "MetadataFetcher"

    .line 267
    .line 268
    const-string v2, "Failed to renamed the old cache file."

    .line 269
    .line 270
    invoke-static {v0, v2}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I
    :try_end_1
    .catch Ljava/lang/Exception; {:try_start_1 .. :try_end_1} :catch_0

    .line 271
    .line 272
    .line 273
    goto :goto_2

    .line 274
    :catch_0
    move-exception v0

    .line 275
    const-string v2, "MetadataFetcher"

    .line 276
    .line 277
    const-string v4, "Failed to renamed the old cache file."

    .line 278
    .line 279
    invoke-static {v2, v4, v0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 280
    .line 281
    .line 282
    :cond_2
    :goto_2
    invoke-virtual {v3}, Ljava/io/File;->exists()Z

    .line 283
    .line 284
    .line 285
    move-result v0

    .line 286
    if-eqz v0, :cond_3

    .line 287
    .line 288
    move-object v1, v3

    .line 289
    :cond_3
    :try_start_2
    sget-object v0, Lzvq;->a:Lzvq;

    .line 290
    .line 291
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 292
    .line 293
    .line 294
    move-result-object v0

    .line 295
    new-instance v2, Ljava/util/zip/GZIPInputStream;

    .line 296
    .line 297
    new-instance v3, Ljava/io/FileInputStream;

    .line 298
    .line 299
    invoke-direct {v3, v1}, Ljava/io/FileInputStream;-><init>(Ljava/io/File;)V

    .line 300
    .line 301
    .line 302
    const v4, 0x8000

    .line 303
    .line 304
    .line 305
    invoke-direct {v2, v3, v4}, Ljava/util/zip/GZIPInputStream;-><init>(Ljava/io/InputStream;I)V
    :try_end_2
    .catch Ljava/io/FileNotFoundException; {:try_start_2 .. :try_end_2} :catch_2
    .catch Ljava/io/IOException; {:try_start_2 .. :try_end_2} :catch_1

    .line 306
    .line 307
    .line 308
    :try_start_3
    invoke-virtual {v0, v2}, Laavo;->E(Ljava/io/InputStream;)V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 309
    .line 310
    .line 311
    :try_start_4
    invoke-virtual {v2}, Ljava/io/InputStream;->close()V

    .line 312
    .line 313
    .line 314
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 315
    .line 316
    .line 317
    move-result-object v0

    .line 318
    move-object v4, v0

    .line 319
    check-cast v4, Lzvq;
    :try_end_4
    .catch Ljava/io/FileNotFoundException; {:try_start_4 .. :try_end_4} :catch_2
    .catch Ljava/io/IOException; {:try_start_4 .. :try_end_4} :catch_1

    .line 320
    .line 321
    return-object v4

    .line 322
    :catchall_1
    move-exception v0

    .line 323
    move-object v3, v0

    .line 324
    :try_start_5
    invoke-virtual {v2}, Ljava/io/InputStream;->close()V
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_2

    .line 325
    .line 326
    .line 327
    goto :goto_3

    .line 328
    :catchall_2
    move-exception v0

    .line 329
    :try_start_6
    invoke-virtual {v3, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 330
    .line 331
    .line 332
    :goto_3
    throw v3
    :try_end_6
    .catch Ljava/io/FileNotFoundException; {:try_start_6 .. :try_end_6} :catch_2
    .catch Ljava/io/IOException; {:try_start_6 .. :try_end_6} :catch_1

    .line 333
    :catch_1
    move-exception v0

    .line 334
    invoke-virtual {v1}, Ljava/io/File;->getName()Ljava/lang/String;

    .line 335
    .line 336
    .line 337
    move-result-object v1

    .line 338
    invoke-static {v1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 339
    .line 340
    .line 341
    move-result-object v1

    .line 342
    const-string v2, "Unexpected error reading cached file "

    .line 343
    .line 344
    const-string v3, "MetadataFetcher"

    .line 345
    .line 346
    invoke-virtual {v2, v1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 347
    .line 348
    .line 349
    move-result-object v1

    .line 350
    invoke-static {v3, v1, v0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 351
    .line 352
    .line 353
    throw v0

    .line 354
    :catch_2
    move-exception v0

    .line 355
    invoke-virtual {v1}, Ljava/io/File;->getName()Ljava/lang/String;

    .line 356
    .line 357
    .line 358
    throw v0

    .line 359
    :pswitch_6
    sget v1, Lvht;->a:I

    .line 360
    .line 361
    iget-object v0, v0, Lryv;->a:Ljava/lang/Object;

    .line 362
    .line 363
    check-cast v0, Landroid/content/Context;

    .line 364
    .line 365
    invoke-virtual {v0}, Landroid/content/Context;->getExternalCacheDirs()[Ljava/io/File;

    .line 366
    .line 367
    .line 368
    move-result-object v4

    .line 369
    return-object v4

    .line 370
    :pswitch_7
    sget v1, Lvht;->a:I

    .line 371
    .line 372
    iget-object v0, v0, Lryv;->a:Ljava/lang/Object;

    .line 373
    .line 374
    check-cast v0, Landroid/content/Context;

    .line 375
    .line 376
    invoke-virtual {v0, v4}, Landroid/content/Context;->getExternalFilesDirs(Ljava/lang/String;)[Ljava/io/File;

    .line 377
    .line 378
    .line 379
    move-result-object v4

    .line 380
    return-object v4

    .line 381
    :pswitch_8
    iget-object v0, v0, Lryv;->a:Ljava/lang/Object;

    .line 382
    .line 383
    check-cast v0, Landroid/content/BroadcastReceiver$PendingResult;

    .line 384
    .line 385
    invoke-virtual {v0}, Landroid/content/BroadcastReceiver$PendingResult;->finish()V

    .line 386
    .line 387
    .line 388
    return-object v4

    .line 389
    :pswitch_9
    iget-object v0, v0, Lryv;->a:Ljava/lang/Object;

    .line 390
    .line 391
    check-cast v0, Lusf;

    .line 392
    .line 393
    invoke-virtual {v0}, Lusf;->g()V

    .line 394
    .line 395
    .line 396
    return-object v4

    .line 397
    :pswitch_a
    iget-object v0, v0, Lryv;->a:Ljava/lang/Object;

    .line 398
    .line 399
    sget-object v1, Luqw;->a:Ljava/lang/Object;

    .line 400
    .line 401
    monitor-enter v1

    .line 402
    :try_start_7
    sget-object v2, Luqw;->e:Lvpu;

    .line 403
    .line 404
    iget-object v3, v2, Lvpu;->c:Ljava/lang/Object;

    .line 405
    .line 406
    invoke-interface {v3, v0}, Ljava/util/Map;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 407
    .line 408
    .line 409
    check-cast v0, Lukl;

    .line 410
    .line 411
    invoke-virtual {v2, v0}, Lvpu;->a(Lukl;)Ljava/util/List;

    .line 412
    .line 413
    .line 414
    move-result-object v0

    .line 415
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 416
    .line 417
    .line 418
    move-result-object v0

    .line 419
    :goto_4
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 420
    .line 421
    .line 422
    move-result v3

    .line 423
    if-eqz v3, :cond_4

    .line 424
    .line 425
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 426
    .line 427
    .line 428
    move-result-object v3

    .line 429
    check-cast v3, Lupr;

    .line 430
    .line 431
    sget-object v5, Lupm;->c:Lupm;

    .line 432
    .line 433
    iget-object v6, v2, Lvpu;->d:Ljava/lang/Object;

    .line 434
    .line 435
    check-cast v6, Lucg;

    .line 436
    .line 437
    invoke-virtual {v3, v5, v6}, Lupr;->b(Lupm;Lucg;)V

    .line 438
    .line 439
    .line 440
    goto :goto_4

    .line 441
    :cond_4
    monitor-exit v1

    .line 442
    return-object v4

    .line 443
    :goto_5
    monitor-exit v1
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_3

    .line 444
    throw v0

    .line 445
    :catchall_3
    move-exception v0

    .line 446
    goto :goto_5

    .line 447
    :pswitch_b
    sget-object v1, Lujt;->a:Lxin;

    .line 448
    .line 449
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 450
    .line 451
    .line 452
    move-result-object v1

    .line 453
    check-cast v1, Lxij;

    .line 454
    .line 455
    const-string v5, "com/google/android/libraries/micore/superpacks/Superpacks"

    .line 456
    .line 457
    const-string v6, "collectGarbage"

    .line 458
    .line 459
    const-string v7, "Superpacks.java"

    .line 460
    .line 461
    const/16 v8, 0x4ff

    .line 462
    .line 463
    invoke-interface {v1, v5, v6, v8, v7}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 464
    .line 465
    .line 466
    move-result-object v1

    .line 467
    check-cast v1, Lxij;

    .line 468
    .line 469
    const-string v5, "Starting garbage collection"

    .line 470
    .line 471
    invoke-interface {v1, v5}, Lxij;->t(Ljava/lang/String;)V

    .line 472
    .line 473
    .line 474
    const-string v1, "gc"

    .line 475
    .line 476
    invoke-static {v1}, Lujr;->a(Ljava/lang/String;)Lujm;

    .line 477
    .line 478
    .line 479
    move-result-object v1

    .line 480
    const-string v5, "gc"

    .line 481
    .line 482
    const-string v6, "gc"

    .line 483
    .line 484
    new-array v8, v2, [Ljava/lang/Object;

    .line 485
    .line 486
    invoke-interface {v1, v5, v6, v8}, Lujm;->a(Ljava/lang/String;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 487
    .line 488
    .line 489
    iget-object v0, v0, Lryv;->a:Ljava/lang/Object;

    .line 490
    .line 491
    check-cast v0, Luin;

    .line 492
    .line 493
    invoke-virtual {v0}, Luin;->i()V

    .line 494
    .line 495
    .line 496
    iget-object v0, v0, Luin;->f:Lunb;

    .line 497
    .line 498
    iget-object v1, v0, Lunb;->f:Lukq;

    .line 499
    .line 500
    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    .line 501
    .line 502
    .line 503
    move-result-wide v5

    .line 504
    iget-object v1, v0, Lunb;->b:Ljava/lang/Object;

    .line 505
    .line 506
    monitor-enter v1

    .line 507
    :try_start_8
    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    .line 508
    .line 509
    .line 510
    move-result-wide v8

    .line 511
    iput-wide v8, v0, Lunb;->k:J

    .line 512
    .line 513
    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    .line 514
    .line 515
    .line 516
    move-result-wide v8

    .line 517
    new-instance v10, Ljava/util/LinkedList;

    .line 518
    .line 519
    invoke-direct {v10}, Ljava/util/LinkedList;-><init>()V

    .line 520
    .line 521
    .line 522
    iget-object v11, v0, Lunb;->g:Lujl;

    .line 523
    .line 524
    invoke-virtual {v0}, Lunb;->i()Ljava/io/File;

    .line 525
    .line 526
    .line 527
    move-result-object v11

    .line 528
    invoke-static {v11, v4}, Lujl;->d(Ljava/io/File;Ljava/io/FilenameFilter;)Ljava/util/List;

    .line 529
    .line 530
    .line 531
    move-result-object v11

    .line 532
    invoke-interface {v11}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 533
    .line 534
    .line 535
    move-result-object v11

    .line 536
    :goto_6
    invoke-interface {v11}, Ljava/util/Iterator;->hasNext()Z

    .line 537
    .line 538
    .line 539
    move-result v12

    .line 540
    if-eqz v12, :cond_5

    .line 541
    .line 542
    invoke-interface {v11}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 543
    .line 544
    .line 545
    move-result-object v12

    .line 546
    check-cast v12, Ljava/io/File;

    .line 547
    .line 548
    invoke-virtual {v12}, Ljava/io/File;->getName()Ljava/lang/String;

    .line 549
    .line 550
    .line 551
    move-result-object v12

    .line 552
    iget-wide v13, v0, Lunb;->j:J

    .line 553
    .line 554
    invoke-virtual {v0, v12, v13, v14, v2}, Lunb;->l(Ljava/lang/String;JZ)Ljava/util/List;

    .line 555
    .line 556
    .line 557
    move-result-object v12

    .line 558
    invoke-interface {v10, v12}, Ljava/util/List;->addAll(Ljava/util/Collection;)Z

    .line 559
    .line 560
    .line 561
    goto :goto_6

    .line 562
    :cond_5
    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    .line 563
    .line 564
    .line 565
    move-result-wide v11

    .line 566
    sget-object v13, Lupn;->b:Lupn;

    .line 567
    .line 568
    invoke-virtual {v0, v10, v13}, Lunb;->t(Ljava/util/List;Lupn;)I

    .line 569
    .line 570
    .line 571
    move-result v10

    .line 572
    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    .line 573
    .line 574
    .line 575
    move-result-wide v14

    .line 576
    monitor-exit v1
    :try_end_8
    .catchall {:try_start_8 .. :try_end_8} :catchall_4

    .line 577
    iget-wide v0, v0, Lunb;->j:J

    .line 578
    .line 579
    sub-long v17, v14, v5

    .line 580
    .line 581
    sub-long v19, v8, v5

    .line 582
    .line 583
    sub-long v21, v11, v8

    .line 584
    .line 585
    sub-long v23, v14, v11

    .line 586
    .line 587
    move-object/from16 v16, v13

    .line 588
    .line 589
    const/4 v13, 0x0

    .line 590
    move-wide v14, v0

    .line 591
    invoke-static/range {v13 .. v24}, Lvki;->D(Ljava/lang/String;JLupn;JJJJ)V

    .line 592
    .line 593
    .line 594
    if-lez v10, :cond_6

    .line 595
    .line 596
    sget-object v0, Lujt;->a:Lxin;

    .line 597
    .line 598
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 599
    .line 600
    .line 601
    move-result-object v0

    .line 602
    check-cast v0, Lxij;

    .line 603
    .line 604
    const-string v1, "com/google/android/libraries/micore/superpacks/Superpacks"

    .line 605
    .line 606
    const-string v5, "collectGarbage"

    .line 607
    .line 608
    const/16 v6, 0x505

    .line 609
    .line 610
    invoke-interface {v0, v1, v5, v6, v7}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 611
    .line 612
    .line 613
    move-result-object v0

    .line 614
    check-cast v0, Lxij;

    .line 615
    .line 616
    const-string v1, "GC deleted %d files"

    .line 617
    .line 618
    invoke-interface {v0, v1, v10}, Lxij;->u(Ljava/lang/String;I)V

    .line 619
    .line 620
    .line 621
    :cond_6
    const-string v0, "gc"

    .line 622
    .line 623
    invoke-static {v0}, Lujr;->a(Ljava/lang/String;)Lujm;

    .line 624
    .line 625
    .line 626
    move-result-object v0

    .line 627
    invoke-static {v10}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 628
    .line 629
    .line 630
    move-result-object v1

    .line 631
    new-array v3, v3, [Ljava/lang/Object;

    .line 632
    .line 633
    aput-object v1, v3, v2

    .line 634
    .line 635
    const-string v1, "gc"

    .line 636
    .line 637
    const-string v2, "gce"

    .line 638
    .line 639
    invoke-interface {v0, v1, v2, v3}, Lujm;->b(Ljava/lang/String;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 640
    .line 641
    .line 642
    return-object v4

    .line 643
    :goto_7
    :try_start_9
    monitor-exit v1
    :try_end_9
    .catchall {:try_start_9 .. :try_end_9} :catchall_4

    .line 644
    throw v0

    .line 645
    :catchall_4
    move-exception v0

    .line 646
    goto :goto_7

    .line 647
    :pswitch_c
    iget-object v0, v0, Lryv;->a:Ljava/lang/Object;

    .line 648
    .line 649
    const-string v1, "Failed to add file groups"

    .line 650
    .line 651
    new-array v2, v2, [Ljava/lang/Object;

    .line 652
    .line 653
    invoke-static {v0, v1, v2}, Ltwo;->b(Ljava/util/Collection;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 654
    .line 655
    .line 656
    return-object v4

    .line 657
    :pswitch_d
    iget-object v0, v0, Lryv;->a:Ljava/lang/Object;

    .line 658
    .line 659
    check-cast v0, Lcom/google/android/libraries/inputmethod/widgets/CopyImageView;

    .line 660
    .line 661
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/widgets/CopyImageView;->isShown()Z

    .line 662
    .line 663
    .line 664
    move-result v1

    .line 665
    if-nez v1, :cond_7

    .line 666
    .line 667
    iput-object v4, v0, Lcom/google/android/libraries/inputmethod/widgets/CopyImageView;->b:Landroid/graphics/Bitmap;

    .line 668
    .line 669
    iput-object v4, v0, Lcom/google/android/libraries/inputmethod/widgets/CopyImageView;->d:Landroid/graphics/Bitmap;

    .line 670
    .line 671
    return-object v4

    .line 672
    :cond_7
    iget-object v1, v0, Lcom/google/android/libraries/inputmethod/widgets/CopyImageView;->b:Landroid/graphics/Bitmap;

    .line 673
    .line 674
    if-eqz v1, :cond_8

    .line 675
    .line 676
    invoke-virtual {v1}, Landroid/graphics/Bitmap;->getWidth()I

    .line 677
    .line 678
    .line 679
    move-result v1

    .line 680
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/widgets/CopyImageView;->getWidth()I

    .line 681
    .line 682
    .line 683
    move-result v3

    .line 684
    if-ne v1, v3, :cond_8

    .line 685
    .line 686
    iget-object v1, v0, Lcom/google/android/libraries/inputmethod/widgets/CopyImageView;->b:Landroid/graphics/Bitmap;

    .line 687
    .line 688
    invoke-virtual {v1}, Landroid/graphics/Bitmap;->getHeight()I

    .line 689
    .line 690
    .line 691
    move-result v1

    .line 692
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/widgets/CopyImageView;->getHeight()I

    .line 693
    .line 694
    .line 695
    move-result v3

    .line 696
    if-eq v1, v3, :cond_9

    .line 697
    .line 698
    :cond_8
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/widgets/CopyImageView;->getWidth()I

    .line 699
    .line 700
    .line 701
    move-result v1

    .line 702
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/widgets/CopyImageView;->getHeight()I

    .line 703
    .line 704
    .line 705
    move-result v3

    .line 706
    sget-object v5, Landroid/graphics/Bitmap$Config;->ARGB_8888:Landroid/graphics/Bitmap$Config;

    .line 707
    .line 708
    invoke-static {v1, v3, v5}, Landroid/graphics/Bitmap;->createBitmap(IILandroid/graphics/Bitmap$Config;)Landroid/graphics/Bitmap;

    .line 709
    .line 710
    .line 711
    move-result-object v1

    .line 712
    iput-object v1, v0, Lcom/google/android/libraries/inputmethod/widgets/CopyImageView;->b:Landroid/graphics/Bitmap;

    .line 713
    .line 714
    iget-object v1, v0, Lcom/google/android/libraries/inputmethod/widgets/CopyImageView;->c:Landroid/graphics/drawable/Drawable;

    .line 715
    .line 716
    if-eqz v1, :cond_9

    .line 717
    .line 718
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/widgets/CopyImageView;->getWidth()I

    .line 719
    .line 720
    .line 721
    move-result v1

    .line 722
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/widgets/CopyImageView;->getHeight()I

    .line 723
    .line 724
    .line 725
    move-result v3

    .line 726
    sget-object v5, Landroid/graphics/Bitmap$Config;->ALPHA_8:Landroid/graphics/Bitmap$Config;

    .line 727
    .line 728
    invoke-static {v1, v3, v5}, Landroid/graphics/Bitmap;->createBitmap(IILandroid/graphics/Bitmap$Config;)Landroid/graphics/Bitmap;

    .line 729
    .line 730
    .line 731
    move-result-object v1

    .line 732
    iput-object v1, v0, Lcom/google/android/libraries/inputmethod/widgets/CopyImageView;->d:Landroid/graphics/Bitmap;

    .line 733
    .line 734
    :cond_9
    new-instance v1, Landroid/graphics/Canvas;

    .line 735
    .line 736
    iget-object v3, v0, Lcom/google/android/libraries/inputmethod/widgets/CopyImageView;->b:Landroid/graphics/Bitmap;

    .line 737
    .line 738
    invoke-direct {v1, v3}, Landroid/graphics/Canvas;-><init>(Landroid/graphics/Bitmap;)V

    .line 739
    .line 740
    .line 741
    invoke-virtual {v0, v1}, Lcom/google/android/libraries/inputmethod/widgets/CopyImageView;->a(Landroid/graphics/Canvas;)V

    .line 742
    .line 743
    .line 744
    iget-object v1, v0, Lcom/google/android/libraries/inputmethod/widgets/CopyImageView;->c:Landroid/graphics/drawable/Drawable;

    .line 745
    .line 746
    if-eqz v1, :cond_a

    .line 747
    .line 748
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/widgets/CopyImageView;->getWidth()I

    .line 749
    .line 750
    .line 751
    move-result v3

    .line 752
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/widgets/CopyImageView;->getHeight()I

    .line 753
    .line 754
    .line 755
    move-result v5

    .line 756
    invoke-virtual {v1, v2, v2, v3, v5}, Landroid/graphics/drawable/Drawable;->setBounds(IIII)V

    .line 757
    .line 758
    .line 759
    new-instance v2, Landroid/graphics/Canvas;

    .line 760
    .line 761
    iget-object v3, v0, Lcom/google/android/libraries/inputmethod/widgets/CopyImageView;->d:Landroid/graphics/Bitmap;

    .line 762
    .line 763
    invoke-direct {v2, v3}, Landroid/graphics/Canvas;-><init>(Landroid/graphics/Bitmap;)V

    .line 764
    .line 765
    .line 766
    invoke-virtual {v1, v2}, Landroid/graphics/drawable/Drawable;->draw(Landroid/graphics/Canvas;)V

    .line 767
    .line 768
    .line 769
    iget-object v1, v0, Lcom/google/android/libraries/inputmethod/widgets/CopyImageView;->e:Landroid/graphics/Paint;

    .line 770
    .line 771
    new-instance v2, Landroid/graphics/BitmapShader;

    .line 772
    .line 773
    iget-object v3, v0, Lcom/google/android/libraries/inputmethod/widgets/CopyImageView;->b:Landroid/graphics/Bitmap;

    .line 774
    .line 775
    sget-object v5, Landroid/graphics/Shader$TileMode;->CLAMP:Landroid/graphics/Shader$TileMode;

    .line 776
    .line 777
    sget-object v6, Landroid/graphics/Shader$TileMode;->CLAMP:Landroid/graphics/Shader$TileMode;

    .line 778
    .line 779
    invoke-direct {v2, v3, v5, v6}, Landroid/graphics/BitmapShader;-><init>(Landroid/graphics/Bitmap;Landroid/graphics/Shader$TileMode;Landroid/graphics/Shader$TileMode;)V

    .line 780
    .line 781
    .line 782
    invoke-virtual {v1, v2}, Landroid/graphics/Paint;->setShader(Landroid/graphics/Shader;)Landroid/graphics/Shader;

    .line 783
    .line 784
    .line 785
    :cond_a
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/widgets/CopyImageView;->invalidate()V

    .line 786
    .line 787
    .line 788
    return-object v4

    .line 789
    :pswitch_e
    iget-object v0, v0, Lryv;->a:Ljava/lang/Object;

    .line 790
    .line 791
    check-cast v0, Ltgb;

    .line 792
    .line 793
    iget-object v0, v0, Ltgb;->d:Ltfx;

    .line 794
    .line 795
    if-eqz v0, :cond_b

    .line 796
    .line 797
    move v2, v3

    .line 798
    :cond_b
    invoke-static {v2}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 799
    .line 800
    .line 801
    move-result-object v4

    .line 802
    return-object v4

    .line 803
    :pswitch_f
    iget-object v0, v0, Lryv;->a:Ljava/lang/Object;

    .line 804
    .line 805
    check-cast v0, Ltgb;

    .line 806
    .line 807
    iget-boolean v1, v0, Ltgb;->f:Z

    .line 808
    .line 809
    if-eqz v1, :cond_c

    .line 810
    .line 811
    sget-object v1, Ltgb;->a:Lxhg;

    .line 812
    .line 813
    invoke-virtual {v1}, Lxgw;->d()Lxhu;

    .line 814
    .line 815
    .line 816
    move-result-object v1

    .line 817
    check-cast v1, Lxhd;

    .line 818
    .line 819
    const-string v2, "com/google/android/libraries/inputmethod/voice/smartdictation/service/oration/OrationManager"

    .line 820
    .line 821
    const-string v5, "shutdownSequenced"

    .line 822
    .line 823
    const/16 v6, 0x106

    .line 824
    .line 825
    const-string v7, "OrationManager.java"

    .line 826
    .line 827
    invoke-interface {v1, v2, v5, v6, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 828
    .line 829
    .line 830
    move-result-object v1

    .line 831
    check-cast v1, Lxhd;

    .line 832
    .line 833
    iget-object v2, v0, Ltgb;->c:Ljava/lang/String;

    .line 834
    .line 835
    const-string v5, "#shutdownSequenced - double shutdown of %s [SD]"

    .line 836
    .line 837
    invoke-interface {v1, v5, v2}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 838
    .line 839
    .line 840
    :cond_c
    iget-object v1, v0, Ltgb;->d:Ltfx;

    .line 841
    .line 842
    if-eqz v1, :cond_d

    .line 843
    .line 844
    sget-object v2, Ltfw;->k:Ltfw;

    .line 845
    .line 846
    invoke-virtual {v1, v2, v4}, Ltfx;->b(Ltfw;Ljava/lang/Throwable;)V

    .line 847
    .line 848
    .line 849
    :cond_d
    iput-boolean v3, v0, Ltgb;->f:Z

    .line 850
    .line 851
    iput-object v4, v0, Ltgb;->d:Ltfx;

    .line 852
    .line 853
    return-object v4

    .line 854
    :pswitch_10
    sget v1, Ltbk;->h:I

    .line 855
    .line 856
    iget-object v0, v0, Lryv;->a:Ljava/lang/Object;

    .line 857
    .line 858
    invoke-interface {v0}, Ljava/lang/Runnable;->run()V

    .line 859
    .line 860
    .line 861
    return-object v4

    .line 862
    :pswitch_11
    iget-object v0, v0, Lryv;->a:Ljava/lang/Object;

    .line 863
    .line 864
    check-cast v0, Lsqi;

    .line 865
    .line 866
    iget-object v0, v0, Lsqi;->c:Lsqf;

    .line 867
    .line 868
    invoke-static {v0}, Lj$/util/Optional;->ofNullable(Ljava/lang/Object;)Lj$/util/Optional;

    .line 869
    .line 870
    .line 871
    move-result-object v0

    .line 872
    invoke-virtual {v0}, Lj$/util/Optional;->isPresent()Z

    .line 873
    .line 874
    .line 875
    move-result v1

    .line 876
    if-ne v3, v1, :cond_e

    .line 877
    .line 878
    invoke-virtual {v0}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 879
    .line 880
    .line 881
    move-result-object v1

    .line 882
    check-cast v1, Lsqf;

    .line 883
    .line 884
    iget-object v1, v1, Lsqf;->r:Lacjv;

    .line 885
    .line 886
    invoke-virtual {v1}, Lacjv;->F()Z

    .line 887
    .line 888
    .line 889
    move-result v1

    .line 890
    if-eq v3, v1, :cond_e

    .line 891
    .line 892
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    .line 893
    .line 894
    .line 895
    move-result-object v0

    .line 896
    :cond_e
    move-object v4, v0

    .line 897
    invoke-virtual {v4}, Lj$/util/Optional;->isPresent()Z

    .line 898
    .line 899
    .line 900
    move-result v0

    .line 901
    if-ne v3, v0, :cond_17

    .line 902
    .line 903
    invoke-virtual {v4}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 904
    .line 905
    .line 906
    move-result-object v0

    .line 907
    check-cast v0, Lsqf;

    .line 908
    .line 909
    iget-object v0, v0, Lsqf;->r:Lacjv;

    .line 910
    .line 911
    invoke-static {v0}, Lj$/util/Optional;->ofNullable(Ljava/lang/Object;)Lj$/util/Optional;

    .line 912
    .line 913
    .line 914
    move-result-object v4

    .line 915
    return-object v4

    .line 916
    :pswitch_12
    iget-object v0, v0, Lryv;->a:Ljava/lang/Object;

    .line 917
    .line 918
    invoke-interface {v0}, Lryg;->a()Lwyx;

    .line 919
    .line 920
    .line 921
    move-result-object v4

    .line 922
    return-object v4

    .line 923
    :pswitch_13
    const-string v0, "sdk"

    .line 924
    .line 925
    sget-object v1, Landroid/os/Build;->PRODUCT:Ljava/lang/String;

    .line 926
    .line 927
    invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 928
    .line 929
    .line 930
    move-result v0

    .line 931
    if-nez v0, :cond_f

    .line 932
    .line 933
    const-string v0, "google_sdk"

    .line 934
    .line 935
    sget-object v1, Landroid/os/Build;->PRODUCT:Ljava/lang/String;

    .line 936
    .line 937
    invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 938
    .line 939
    .line 940
    move-result v0

    .line 941
    if-nez v0, :cond_f

    .line 942
    .line 943
    move v0, v2

    .line 944
    goto :goto_8

    .line 945
    :cond_f
    move v0, v3

    .line 946
    :goto_8
    sget-object v1, Landroid/os/Build;->TAGS:Ljava/lang/String;

    .line 947
    .line 948
    if-nez v0, :cond_10

    .line 949
    .line 950
    if-eqz v1, :cond_10

    .line 951
    .line 952
    const-string v4, "test-keys"

    .line 953
    .line 954
    invoke-virtual {v1, v4}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    .line 955
    .line 956
    .line 957
    move-result v1

    .line 958
    if-nez v1, :cond_11

    .line 959
    .line 960
    :cond_10
    new-instance v1, Ljava/io/File;

    .line 961
    .line 962
    const-string v4, "/system/app/Superuser.apk"

    .line 963
    .line 964
    invoke-direct {v1, v4}, Ljava/io/File;-><init>(Ljava/lang/String;)V

    .line 965
    .line 966
    .line 967
    invoke-virtual {v1}, Ljava/io/File;->exists()Z

    .line 968
    .line 969
    .line 970
    move-result v1

    .line 971
    if-nez v1, :cond_11

    .line 972
    .line 973
    new-instance v1, Ljava/io/File;

    .line 974
    .line 975
    const-string v4, "/system/xbin/su"

    .line 976
    .line 977
    invoke-direct {v1, v4}, Ljava/io/File;-><init>(Ljava/lang/String;)V

    .line 978
    .line 979
    .line 980
    if-nez v0, :cond_12

    .line 981
    .line 982
    invoke-virtual {v1}, Ljava/io/File;->exists()Z

    .line 983
    .line 984
    .line 985
    move-result v0

    .line 986
    if-eqz v0, :cond_12

    .line 987
    .line 988
    :cond_11
    move v2, v3

    .line 989
    :cond_12
    invoke-static {v2}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 990
    .line 991
    .line 992
    move-result-object v4

    .line 993
    return-object v4

    .line 994
    :cond_13
    move v1, v2

    .line 995
    :goto_9
    iget-object v0, v0, Lryv;->a:Ljava/lang/Object;

    .line 996
    .line 997
    check-cast v0, Laces;

    .line 998
    .line 999
    iget-object v5, v0, Laces;->e:Landroid/content/Context;

    .line 1000
    .line 1001
    invoke-virtual {v5}, Landroid/content/Context;->getPackageManager()Landroid/content/pm/PackageManager;

    .line 1002
    .line 1003
    .line 1004
    move-result-object v5

    .line 1005
    iget-object v6, v0, Laces;->c:Landroid/content/Intent;

    .line 1006
    .line 1007
    invoke-virtual {v5, v6, v1}, Landroid/content/pm/PackageManager;->queryIntentServices(Landroid/content/Intent;I)Ljava/util/List;

    .line 1008
    .line 1009
    .line 1010
    move-result-object v1

    .line 1011
    if-eqz v1, :cond_18

    .line 1012
    .line 1013
    invoke-interface {v1}, Ljava/util/List;->isEmpty()Z

    .line 1014
    .line 1015
    .line 1016
    move-result v5

    .line 1017
    if-nez v5, :cond_18

    .line 1018
    .line 1019
    new-instance v5, Landroid/content/Intent;

    .line 1020
    .line 1021
    invoke-direct {v5}, Landroid/content/Intent;-><init>()V

    .line 1022
    .line 1023
    .line 1024
    invoke-virtual {v6}, Landroid/content/Intent;->getAction()Ljava/lang/String;

    .line 1025
    .line 1026
    .line 1027
    move-result-object v7

    .line 1028
    invoke-virtual {v5, v7}, Landroid/content/Intent;->setAction(Ljava/lang/String;)Landroid/content/Intent;

    .line 1029
    .line 1030
    .line 1031
    invoke-virtual {v6}, Landroid/content/Intent;->getData()Landroid/net/Uri;

    .line 1032
    .line 1033
    .line 1034
    move-result-object v7

    .line 1035
    invoke-virtual {v5, v7}, Landroid/content/Intent;->setData(Landroid/net/Uri;)Landroid/content/Intent;

    .line 1036
    .line 1037
    .line 1038
    invoke-virtual {v6}, Landroid/content/Intent;->getCategories()Ljava/util/Set;

    .line 1039
    .line 1040
    .line 1041
    move-result-object v6

    .line 1042
    if-eqz v6, :cond_14

    .line 1043
    .line 1044
    invoke-interface {v6}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 1045
    .line 1046
    .line 1047
    move-result-object v6

    .line 1048
    :goto_a
    invoke-interface {v6}, Ljava/util/Iterator;->hasNext()Z

    .line 1049
    .line 1050
    .line 1051
    move-result v7

    .line 1052
    if-eqz v7, :cond_14

    .line 1053
    .line 1054
    invoke-interface {v6}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 1055
    .line 1056
    .line 1057
    move-result-object v7

    .line 1058
    check-cast v7, Ljava/lang/String;

    .line 1059
    .line 1060
    invoke-virtual {v5, v7}, Landroid/content/Intent;->addCategory(Ljava/lang/String;)Landroid/content/Intent;

    .line 1061
    .line 1062
    .line 1063
    goto :goto_a

    .line 1064
    :cond_14
    new-instance v6, Ljava/util/ArrayList;

    .line 1065
    .line 1066
    invoke-direct {v6}, Ljava/util/ArrayList;-><init>()V

    .line 1067
    .line 1068
    .line 1069
    invoke-interface {v1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 1070
    .line 1071
    .line 1072
    move-result-object v1

    .line 1073
    :goto_b
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 1074
    .line 1075
    .line 1076
    move-result v7

    .line 1077
    if-eqz v7, :cond_16

    .line 1078
    .line 1079
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 1080
    .line 1081
    .line 1082
    move-result-object v7

    .line 1083
    check-cast v7, Landroid/content/pm/ResolveInfo;

    .line 1084
    .line 1085
    new-instance v8, Landroid/content/ComponentName;

    .line 1086
    .line 1087
    iget-object v9, v7, Landroid/content/pm/ResolveInfo;->serviceInfo:Landroid/content/pm/ServiceInfo;

    .line 1088
    .line 1089
    iget-object v9, v9, Landroid/content/pm/ServiceInfo;->packageName:Ljava/lang/String;

    .line 1090
    .line 1091
    iget-object v7, v7, Landroid/content/pm/ResolveInfo;->serviceInfo:Landroid/content/pm/ServiceInfo;

    .line 1092
    .line 1093
    iget-object v7, v7, Landroid/content/pm/ServiceInfo;->name:Ljava/lang/String;

    .line 1094
    .line 1095
    invoke-direct {v8, v9, v7}, Landroid/content/ComponentName;-><init>(Ljava/lang/String;Ljava/lang/String;)V

    .line 1096
    .line 1097
    .line 1098
    invoke-virtual {v5, v8}, Landroid/content/Intent;->setComponent(Landroid/content/ComponentName;)Landroid/content/Intent;

    .line 1099
    .line 1100
    .line 1101
    new-instance v7, Labzv;

    .line 1102
    .line 1103
    invoke-virtual {v5}, Landroid/content/Intent;->cloneFilter()Landroid/content/Intent;

    .line 1104
    .line 1105
    .line 1106
    move-result-object v8

    .line 1107
    iget-object v9, v0, Laces;->d:Landroid/os/UserHandle;

    .line 1108
    .line 1109
    if-eqz v8, :cond_15

    .line 1110
    .line 1111
    move v10, v3

    .line 1112
    goto :goto_c

    .line 1113
    :cond_15
    move v10, v2

    .line 1114
    :goto_c
    const-string v11, "Required property \'bindIntent\' unset"

    .line 1115
    .line 1116
    invoke-static {v10, v11}, Lwcs;->bu(ZLjava/lang/Object;)V

    .line 1117
    .line 1118
    .line 1119
    new-instance v10, Lacdv;

    .line 1120
    .line 1121
    invoke-direct {v10, v8, v9}, Lacdv;-><init>(Landroid/content/Intent;Landroid/os/UserHandle;)V

    .line 1122
    .line 1123
    .line 1124
    sget-object v8, Laces;->b:Labyv;

    .line 1125
    .line 1126
    invoke-direct {v7, v10, v8}, Labzv;-><init>(Ljava/net/SocketAddress;Labyv;)V

    .line 1127
    .line 1128
    .line 1129
    invoke-interface {v6, v7}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 1130
    .line 1131
    .line 1132
    goto :goto_b

    .line 1133
    :cond_16
    sget-object v1, Ljava/util/Collections;->EMPTY_LIST:Ljava/util/List;

    .line 1134
    .line 1135
    sget-object v1, Labyv;->a:Labyv;

    .line 1136
    .line 1137
    new-instance v2, Lacdi;

    .line 1138
    .line 1139
    invoke-direct {v2, v4, v6}, Lacdi;-><init>(Lacdg;Ljava/lang/Object;)V

    .line 1140
    .line 1141
    .line 1142
    iget-object v0, v0, Laces;->h:Laccp;

    .line 1143
    .line 1144
    sget-object v3, Lxei;->b:Lwze;

    .line 1145
    .line 1146
    invoke-virtual {v0, v3}, Laccp;->a(Ljava/util/Map;)Laccm;

    .line 1147
    .line 1148
    .line 1149
    move-result-object v0

    .line 1150
    new-instance v4, Lacco;

    .line 1151
    .line 1152
    invoke-direct {v4, v2, v1, v0}, Lacco;-><init>(Lacdi;Labyv;Laccm;)V

    .line 1153
    .line 1154
    .line 1155
    :cond_17
    return-object v4

    .line 1156
    :cond_18
    sget-object v0, Lacdg;->j:Lacdg;

    .line 1157
    .line 1158
    invoke-static {v6}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 1159
    .line 1160
    .line 1161
    move-result-object v1

    .line 1162
    invoke-static {v1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 1163
    .line 1164
    .line 1165
    move-result-object v1

    .line 1166
    const-string v2, "Service not found for intent "

    .line 1167
    .line 1168
    invoke-virtual {v2, v1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 1169
    .line 1170
    .line 1171
    move-result-object v1

    .line 1172
    invoke-virtual {v0, v1}, Lacdg;->e(Ljava/lang/String;)Lacdg;

    .line 1173
    .line 1174
    .line 1175
    move-result-object v0

    .line 1176
    new-instance v1, Lacdh;

    .line 1177
    .line 1178
    invoke-direct {v1, v0, v4}, Lacdh;-><init>(Lacdg;Lacca;)V

    .line 1179
    .line 1180
    .line 1181
    throw v1

    .line 1182
    nop

    .line 1183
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
