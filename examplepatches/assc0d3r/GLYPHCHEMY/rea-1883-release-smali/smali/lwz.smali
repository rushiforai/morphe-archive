.class public final synthetic Llwz;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lwqz;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;

.field public final synthetic b:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p3, p0, Llwz;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Llwz;->a:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Llwz;->b:Ljava/lang/Object;

    .line 9
    .line 10
    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V
    .locals 0

    .line 11
    iput p3, p0, Llwz;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Llwz;->b:Ljava/lang/Object;

    iput-object p2, p0, Llwz;->a:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final apply(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 14

    .line 1
    iget v0, p0, Llwz;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x3

    .line 4
    const/4 v2, 0x0

    .line 5
    const/4 v3, 0x1

    .line 6
    const/4 v4, 0x0

    .line 7
    packed-switch v0, :pswitch_data_0

    .line 8
    .line 9
    .line 10
    check-cast p1, Ljava/lang/String;

    .line 11
    .line 12
    iget-object v0, p0, Llwz;->a:Ljava/lang/Object;

    .line 13
    .line 14
    check-cast v0, Llfx;

    .line 15
    .line 16
    iget-object v0, v0, Llfx;->g:Ljava/lang/String;

    .line 17
    .line 18
    new-instance v1, Lwrl;

    .line 19
    .line 20
    invoke-direct {v1, p1, v0}, Lwrl;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 21
    .line 22
    .line 23
    iget-object p0, p0, Llwz;->b:Ljava/lang/Object;

    .line 24
    .line 25
    check-cast p0, Lzww;

    .line 26
    .line 27
    iget-object p0, p0, Lzww;->a:Ljava/lang/Object;

    .line 28
    .line 29
    check-cast p0, Lvet;

    .line 30
    .line 31
    iget-object p0, p0, Lvet;->b:Ljava/lang/Object;

    .line 32
    .line 33
    invoke-interface {p0, v1}, Ljava/util/concurrent/ConcurrentMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 34
    .line 35
    .line 36
    move-result-object p0

    .line 37
    check-cast p0, [B

    .line 38
    .line 39
    invoke-static {v0, p1, p0}, Lvet;->a(Ljava/lang/String;Ljava/lang/String;[B)Lver;

    .line 40
    .line 41
    .line 42
    move-result-object v2

    .line 43
    return-object v2

    .line 44
    :pswitch_0
    check-cast p1, Ljava/util/List;

    .line 45
    .line 46
    iget-object p1, p0, Llwz;->b:Ljava/lang/Object;

    .line 47
    .line 48
    invoke-interface {p1}, Ljava/util/Map;->keySet()Ljava/util/Set;

    .line 49
    .line 50
    .line 51
    iget-object p0, p0, Llwz;->a:Ljava/lang/Object;

    .line 52
    .line 53
    const-string v0, "pref_scheduled_trainer_session_names"

    .line 54
    .line 55
    invoke-interface {p1}, Ljava/util/Map;->keySet()Ljava/util/Set;

    .line 56
    .line 57
    .line 58
    move-result-object p1

    .line 59
    check-cast p0, Lsdd;

    .line 60
    .line 61
    iget-object p0, p0, Lsdd;->c:Lqzm;

    .line 62
    .line 63
    invoke-virtual {p0, v0, p1}, Lcgm;->j(Ljava/lang/String;Ljava/util/Set;)V

    .line 64
    .line 65
    .line 66
    return-object v2

    .line 67
    :pswitch_1
    check-cast p1, Lrph;

    .line 68
    .line 69
    iget-object v0, p0, Llwz;->a:Ljava/lang/Object;

    .line 70
    .line 71
    if-nez p1, :cond_0

    .line 72
    .line 73
    move-object p1, v0

    .line 74
    goto :goto_0

    .line 75
    :cond_0
    invoke-interface {v0}, Lrpm;->b()Lrpl;

    .line 76
    .line 77
    .line 78
    move-result-object v2

    .line 79
    iget-object p1, p1, Lrph;->b:Ljava/lang/String;

    .line 80
    .line 81
    invoke-interface {v2, p1}, Lrpl;->d(Ljava/lang/String;)V

    .line 82
    .line 83
    .line 84
    invoke-interface {v2}, Lrpl;->b()Lrpm;

    .line 85
    .line 86
    .line 87
    move-result-object p1

    .line 88
    :goto_0
    iget-object p0, p0, Llwz;->b:Ljava/lang/Object;

    .line 89
    .line 90
    check-cast p0, Lrpv;

    .line 91
    .line 92
    invoke-virtual {p0, p1}, Lrpv;->a(Lrpo;)Lorm;

    .line 93
    .line 94
    .line 95
    move-result-object p1

    .line 96
    new-instance v2, Lqfv;

    .line 97
    .line 98
    invoke-direct {v2, v0, v1}, Lqfv;-><init>(Ljava/lang/Object;I)V

    .line 99
    .line 100
    .line 101
    iget-object p0, p0, Lrpv;->b:Lycf;

    .line 102
    .line 103
    invoke-virtual {p1, v2, p0}, Lorm;->s(Lwqz;Ljava/util/concurrent/Executor;)Lorm;

    .line 104
    .line 105
    .line 106
    move-result-object v2

    .line 107
    return-object v2

    .line 108
    :pswitch_2
    check-cast p1, Ltwi;

    .line 109
    .line 110
    iget-object v0, p1, Ltwi;->h:Laaxu;

    .line 111
    .line 112
    invoke-interface {v0}, Laaxu;->size()I

    .line 113
    .line 114
    .line 115
    move-result v0

    .line 116
    if-ne v0, v3, :cond_2

    .line 117
    .line 118
    iget-object v0, p0, Llwz;->b:Ljava/lang/Object;

    .line 119
    .line 120
    iget-object v1, p1, Ltwi;->h:Laaxu;

    .line 121
    .line 122
    invoke-interface {v1, v4}, Laaxu;->get(I)Ljava/lang/Object;

    .line 123
    .line 124
    .line 125
    move-result-object v1

    .line 126
    check-cast v1, Ltwh;

    .line 127
    .line 128
    check-cast v0, Lqbz;

    .line 129
    .line 130
    iget-object v0, v0, Lqbz;->d:Lqbo;

    .line 131
    .line 132
    invoke-virtual {v0, v1}, Lqbo;->k(Ltwh;)Ljava/io/File;

    .line 133
    .line 134
    .line 135
    move-result-object v0

    .line 136
    if-eqz v0, :cond_1

    .line 137
    .line 138
    iget-object p0, p0, Llwz;->a:Ljava/lang/Object;

    .line 139
    .line 140
    invoke-interface {p0, v0}, Lqby;->a(Ljava/io/File;)Ltwu;

    .line 141
    .line 142
    .line 143
    move-result-object v2

    .line 144
    return-object v2

    .line 145
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 146
    .line 147
    iget-object p1, p1, Ltwi;->h:Laaxu;

    .line 148
    .line 149
    invoke-interface {p1, v4}, Laaxu;->get(I)Ljava/lang/Object;

    .line 150
    .line 151
    .line 152
    move-result-object p1

    .line 153
    check-cast p1, Ltwh;

    .line 154
    .line 155
    iget-object p1, p1, Ltwh;->d:Ljava/lang/String;

    .line 156
    .line 157
    new-array v0, v3, [Ljava/lang/Object;

    .line 158
    .line 159
    aput-object p1, v0, v4

    .line 160
    .line 161
    const-string p1, "Unable to open file: %s"

    .line 162
    .line 163
    invoke-static {p1, v0}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 164
    .line 165
    .line 166
    move-result-object p1

    .line 167
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 168
    .line 169
    .line 170
    throw p0

    .line 171
    :cond_2
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 172
    .line 173
    iget-object p1, p1, Ltwi;->c:Ljava/lang/String;

    .line 174
    .line 175
    new-array v0, v3, [Ljava/lang/Object;

    .line 176
    .line 177
    aput-object p1, v0, v4

    .line 178
    .line 179
    const-string p1, "Incorrect file counts for manifest: %s"

    .line 180
    .line 181
    invoke-static {p1, v0}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 182
    .line 183
    .line 184
    move-result-object p1

    .line 185
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 186
    .line 187
    .line 188
    throw p0

    .line 189
    :pswitch_3
    check-cast p1, Lwyx;

    .line 190
    .line 191
    iget-object v1, p0, Llwz;->a:Ljava/lang/Object;

    .line 192
    .line 193
    move-object v0, v1

    .line 194
    check-cast v0, Lphc;

    .line 195
    .line 196
    iget-object v2, v0, Lphc;->f:Lwyx;

    .line 197
    .line 198
    iget-object p0, p0, Llwz;->b:Ljava/lang/Object;

    .line 199
    .line 200
    if-eqz v2, :cond_3

    .line 201
    .line 202
    new-instance v2, Lwys;

    .line 203
    .line 204
    const/4 v3, 0x4

    .line 205
    invoke-direct {v2, v3}, Lwym;-><init>(I)V

    .line 206
    .line 207
    .line 208
    invoke-virtual {v2, p1}, Lwys;->j(Ljava/lang/Iterable;)V

    .line 209
    .line 210
    .line 211
    iget-object p1, v0, Lphc;->f:Lwyx;

    .line 212
    .line 213
    invoke-virtual {v2, p1}, Lwys;->j(Ljava/lang/Iterable;)V

    .line 214
    .line 215
    .line 216
    invoke-virtual {v2}, Lwys;->g()Lwyx;

    .line 217
    .line 218
    .line 219
    move-result-object p1

    .line 220
    :cond_3
    move-object v2, p1

    .line 221
    monitor-enter v1

    .line 222
    :try_start_0
    move-object p1, v1

    .line 223
    check-cast p1, Lphc;

    .line 224
    .line 225
    iget-object p1, p1, Lphc;->g:Ljava/util/WeakHashMap;

    .line 226
    .line 227
    invoke-virtual {p1, p0, v2}, Ljava/util/WeakHashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 228
    .line 229
    .line 230
    monitor-exit v1

    .line 231
    return-object v2

    .line 232
    :goto_1
    monitor-exit v1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 233
    throw p0

    .line 234
    :catchall_0
    move-exception v0

    .line 235
    move-object p0, v0

    .line 236
    goto :goto_1

    .line 237
    :pswitch_4
    check-cast p1, Ljava/lang/Void;

    .line 238
    .line 239
    sget-object p1, Lnzq;->a:Lnzq;

    .line 240
    .line 241
    invoke-virtual {p1}, Laaxe;->n()Laawz;

    .line 242
    .line 243
    .line 244
    move-result-object p1

    .line 245
    iget-object v1, p0, Llwz;->b:Ljava/lang/Object;

    .line 246
    .line 247
    const-string v10, "DataFileManager.java"

    .line 248
    .line 249
    monitor-enter v1

    .line 250
    :try_start_1
    move-object v0, v1

    .line 251
    check-cast v0, Lnzo;

    .line 252
    .line 253
    iput-boolean v4, v0, Lnzo;->c:Z

    .line 254
    .line 255
    move-object v0, v1

    .line 256
    check-cast v0, Lnzo;

    .line 257
    .line 258
    iget-object v0, v0, Lnzo;->b:Ljava/util/Map;

    .line 259
    .line 260
    invoke-interface {v0}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 261
    .line 262
    .line 263
    move-result-object v0

    .line 264
    invoke-interface {v0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 265
    .line 266
    .line 267
    move-result-object v0

    .line 268
    :goto_2
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 269
    .line 270
    .line 271
    move-result v5

    .line 272
    if-eqz v5, :cond_7

    .line 273
    .line 274
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 275
    .line 276
    .line 277
    move-result-object v5

    .line 278
    check-cast v5, Ljava/util/Map$Entry;

    .line 279
    .line 280
    invoke-interface {v5}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 281
    .line 282
    .line 283
    move-result-object v5

    .line 284
    check-cast v5, Ljava/util/Map;

    .line 285
    .line 286
    invoke-interface {v5}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 287
    .line 288
    .line 289
    move-result-object v5

    .line 290
    invoke-interface {v5}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 291
    .line 292
    .line 293
    move-result-object v5

    .line 294
    :goto_3
    invoke-interface {v5}, Ljava/util/Iterator;->hasNext()Z

    .line 295
    .line 296
    .line 297
    move-result v6

    .line 298
    if-eqz v6, :cond_6

    .line 299
    .line 300
    invoke-interface {v5}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 301
    .line 302
    .line 303
    move-result-object v6

    .line 304
    check-cast v6, Ljava/util/Map$Entry;

    .line 305
    .line 306
    invoke-interface {v6}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 307
    .line 308
    .line 309
    move-result-object v6

    .line 310
    check-cast v6, Ljava/util/List;

    .line 311
    .line 312
    invoke-interface {v6}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 313
    .line 314
    .line 315
    move-result-object v6

    .line 316
    :goto_4
    invoke-interface {v6}, Ljava/util/Iterator;->hasNext()Z

    .line 317
    .line 318
    .line 319
    move-result v7

    .line 320
    if-eqz v7, :cond_5

    .line 321
    .line 322
    invoke-interface {v6}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 323
    .line 324
    .line 325
    move-result-object v7

    .line 326
    check-cast v7, Lnzr;

    .line 327
    .line 328
    invoke-virtual {p1}, Laawz;->O()V

    .line 329
    .line 330
    .line 331
    iget-object v8, p1, Laawz;->b:Laaxe;

    .line 332
    .line 333
    check-cast v8, Lnzq;

    .line 334
    .line 335
    invoke-static {v7}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 336
    .line 337
    .line 338
    iget-object v9, v8, Lnzq;->b:Laaxu;

    .line 339
    .line 340
    invoke-interface {v9}, Laaxu;->c()Z

    .line 341
    .line 342
    .line 343
    move-result v11

    .line 344
    if-nez v11, :cond_4

    .line 345
    .line 346
    invoke-interface {v9}, Laaxu;->size()I

    .line 347
    .line 348
    .line 349
    move-result v11

    .line 350
    shl-int/2addr v11, v3

    .line 351
    invoke-interface {v9, v11}, Laaxu;->e(I)Laaxu;

    .line 352
    .line 353
    .line 354
    move-result-object v9

    .line 355
    iput-object v9, v8, Lnzq;->b:Laaxu;

    .line 356
    .line 357
    :cond_4
    iget-object v8, v8, Lnzq;->b:Laaxu;

    .line 358
    .line 359
    invoke-interface {v8, v7}, Laaxu;->add(Ljava/lang/Object;)Z

    .line 360
    .line 361
    .line 362
    goto :goto_4

    .line 363
    :cond_5
    goto :goto_3

    .line 364
    :cond_6
    goto :goto_2

    .line 365
    :cond_7
    monitor-exit v1
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_3

    .line 366
    iget-object p0, p0, Llwz;->a:Ljava/lang/Object;

    .line 367
    .line 368
    move-object v0, p0

    .line 369
    check-cast v0, Landroid/content/Context;

    .line 370
    .line 371
    const-string v5, "data_file_manager.pb.tmp"

    .line 372
    .line 373
    invoke-virtual {v0, v5}, Landroid/content/Context;->getFileStreamPath(Ljava/lang/String;)Ljava/io/File;

    .line 374
    .line 375
    .line 376
    move-result-object v12

    .line 377
    const-string v5, "data_file_manager.pb"

    .line 378
    .line 379
    invoke-virtual {v0, v5}, Landroid/content/Context;->getFileStreamPath(Ljava/lang/String;)Ljava/io/File;

    .line 380
    .line 381
    .line 382
    move-result-object v13

    .line 383
    :try_start_2
    const-string v0, "data_file_manager.pb.tmp"

    .line 384
    .line 385
    check-cast p0, Landroid/content/Context;

    .line 386
    .line 387
    invoke-virtual {p0, v0, v4}, Landroid/content/Context;->openFileOutput(Ljava/lang/String;I)Ljava/io/FileOutputStream;

    .line 388
    .line 389
    .line 390
    move-result-object p0
    :try_end_2
    .catch Ljava/io/IOException; {:try_start_2 .. :try_end_2} :catch_0

    .line 391
    :try_start_3
    invoke-virtual {p1}, Laawz;->J()Laaxe;

    .line 392
    .line 393
    .line 394
    move-result-object p1

    .line 395
    check-cast p1, Lnzq;

    .line 396
    .line 397
    invoke-virtual {p1, p0}, Laavp;->i(Ljava/io/OutputStream;)V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 398
    .line 399
    .line 400
    if-eqz p0, :cond_8

    .line 401
    .line 402
    :try_start_4
    invoke-virtual {p0}, Ljava/io/FileOutputStream;->close()V
    :try_end_4
    .catch Ljava/io/IOException; {:try_start_4 .. :try_end_4} :catch_0

    .line 403
    .line 404
    .line 405
    :cond_8
    move p0, v3

    .line 406
    goto :goto_6

    .line 407
    :catchall_1
    move-exception v0

    .line 408
    move-object p1, v0

    .line 409
    if-eqz p0, :cond_9

    .line 410
    .line 411
    :try_start_5
    invoke-virtual {p0}, Ljava/io/FileOutputStream;->close()V
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_2

    .line 412
    .line 413
    .line 414
    goto :goto_5

    .line 415
    :catchall_2
    move-exception v0

    .line 416
    move-object p0, v0

    .line 417
    :try_start_6
    invoke-virtual {p1, p0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 418
    .line 419
    .line 420
    :cond_9
    :goto_5
    throw p1
    :try_end_6
    .catch Ljava/io/IOException; {:try_start_6 .. :try_end_6} :catch_0

    .line 421
    :catch_0
    move-exception v0

    .line 422
    move-object p0, v0

    .line 423
    move-object v11, p0

    .line 424
    sget-object p0, Lnzo;->a:Lxhg;

    .line 425
    .line 426
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 427
    .line 428
    .line 429
    move-result-object v5

    .line 430
    const-string v6, "error saving data manager entries to file"

    .line 431
    .line 432
    const-string v7, "com/google/android/libraries/inputmethod/datafilemanager/DataFileManager"

    .line 433
    .line 434
    const-string v8, "writeToDisk"

    .line 435
    .line 436
    const/16 v9, 0x1ac

    .line 437
    .line 438
    invoke-static/range {v5 .. v11}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 439
    .line 440
    .line 441
    move p0, v4

    .line 442
    :goto_6
    sget-object p1, Lskp;->b:Lskp;

    .line 443
    .line 444
    invoke-virtual {p1, v13, v2}, Lskp;->e(Ljava/io/File;Ljava/io/FileFilter;)Z

    .line 445
    .line 446
    .line 447
    move-result v0

    .line 448
    if-nez v0, :cond_a

    .line 449
    .line 450
    sget-object p0, Lnzo;->a:Lxhg;

    .line 451
    .line 452
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 453
    .line 454
    .line 455
    move-result-object p0

    .line 456
    check-cast p0, Lxhd;

    .line 457
    .line 458
    const-string v0, "com/google/android/libraries/inputmethod/datafilemanager/DataFileManager"

    .line 459
    .line 460
    const-string v5, "writeToDisk"

    .line 461
    .line 462
    const/16 v6, 0x1b0

    .line 463
    .line 464
    invoke-interface {p0, v0, v5, v6, v10}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 465
    .line 466
    .line 467
    move-result-object p0

    .line 468
    check-cast p0, Lxhd;

    .line 469
    .line 470
    const-string v0, "error deleting file %s"

    .line 471
    .line 472
    invoke-interface {p0, v0, v13}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 473
    .line 474
    .line 475
    move p0, v4

    .line 476
    :cond_a
    invoke-virtual {p1, v12, v13}, Lskp;->h(Ljava/io/File;Ljava/io/File;)Z

    .line 477
    .line 478
    .line 479
    move-result p1

    .line 480
    if-nez p1, :cond_b

    .line 481
    .line 482
    sget-object p0, Lnzo;->a:Lxhg;

    .line 483
    .line 484
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 485
    .line 486
    .line 487
    move-result-object p0

    .line 488
    check-cast p0, Lxhd;

    .line 489
    .line 490
    const-string p1, "com/google/android/libraries/inputmethod/datafilemanager/DataFileManager"

    .line 491
    .line 492
    const-string v0, "writeToDisk"

    .line 493
    .line 494
    const/16 v5, 0x1b4

    .line 495
    .line 496
    invoke-interface {p0, p1, v0, v5, v10}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 497
    .line 498
    .line 499
    move-result-object p0

    .line 500
    check-cast p0, Lxhd;

    .line 501
    .line 502
    const-string p1, "error moving file %s to %s"

    .line 503
    .line 504
    invoke-interface {p0, p1, v12, v13}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 505
    .line 506
    .line 507
    move p0, v4

    .line 508
    :cond_b
    check-cast v1, Lnzo;

    .line 509
    .line 510
    iget-object p1, v1, Lnzo;->e:Lqhw;

    .line 511
    .line 512
    sget-object v0, Lnzp;->b:Lnzp;

    .line 513
    .line 514
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 515
    .line 516
    .line 517
    move-result-object p0

    .line 518
    new-array v1, v3, [Ljava/lang/Object;

    .line 519
    .line 520
    aput-object p0, v1, v4

    .line 521
    .line 522
    invoke-interface {p1, v0, v1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 523
    .line 524
    .line 525
    return-object v2

    .line 526
    :goto_7
    :try_start_7
    monitor-exit v1
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_3

    .line 527
    throw p0

    .line 528
    :catchall_3
    move-exception v0

    .line 529
    move-object p0, v0

    .line 530
    goto :goto_7

    .line 531
    :pswitch_5
    check-cast p1, Ljava/lang/Throwable;

    .line 532
    .line 533
    iget-object v0, p0, Llwz;->a:Ljava/lang/Object;

    .line 534
    .line 535
    check-cast v0, Lnjj;

    .line 536
    .line 537
    iget-object v0, v0, Lnjj;->g:Lxin;

    .line 538
    .line 539
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 540
    .line 541
    .line 542
    move-result-object v0

    .line 543
    check-cast v0, Lxij;

    .line 544
    .line 545
    invoke-interface {v0, p1}, Lxij;->i(Ljava/lang/Throwable;)Lxhu;

    .line 546
    .line 547
    .line 548
    move-result-object p1

    .line 549
    check-cast p1, Lxij;

    .line 550
    .line 551
    const-string v0, "com/google/android/libraries/inputmethod/cache/MemoryFileCache"

    .line 552
    .line 553
    const-string v1, "getFromFile"

    .line 554
    .line 555
    const/16 v3, 0x167

    .line 556
    .line 557
    const-string v4, "MemoryFileCache.java"

    .line 558
    .line 559
    invoke-interface {p1, v0, v1, v3, v4}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 560
    .line 561
    .line 562
    move-result-object p1

    .line 563
    check-cast p1, Lxij;

    .line 564
    .line 565
    const-string v0, "Failed to get data: %s from file."

    .line 566
    .line 567
    iget-object p0, p0, Llwz;->b:Ljava/lang/Object;

    .line 568
    .line 569
    invoke-interface {p1, v0, p0}, Lxij;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 570
    .line 571
    .line 572
    return-object v2

    .line 573
    :pswitch_6
    iget-object v0, p0, Llwz;->a:Ljava/lang/Object;

    .line 574
    .line 575
    iget-object p0, p0, Llwz;->b:Ljava/lang/Object;

    .line 576
    .line 577
    check-cast p0, Lnav;

    .line 578
    .line 579
    iget p0, p0, Lnav;->c:I

    .line 580
    .line 581
    check-cast p1, Lmvd;

    .line 582
    .line 583
    check-cast v0, Lmzq;

    .line 584
    .line 585
    invoke-virtual {v0, p1, p0}, Lmzq;->a(Lmvd;I)I

    .line 586
    .line 587
    .line 588
    move-result p0

    .line 589
    iget-boolean v1, v0, Lmzq;->e:Z

    .line 590
    .line 591
    iget-boolean v0, v0, Lmzq;->f:Z

    .line 592
    .line 593
    invoke-static {p1, p0, v1, v0}, Lmzq;->b(Lmvd;IZZ)I

    .line 594
    .line 595
    .line 596
    move-result p0

    .line 597
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 598
    .line 599
    .line 600
    move-result-object v2

    .line 601
    return-object v2

    .line 602
    :pswitch_7
    check-cast p1, Ljava/io/IOException;

    .line 603
    .line 604
    iget-object v0, p0, Llwz;->b:Ljava/lang/Object;

    .line 605
    .line 606
    iget-object p0, p0, Llwz;->a:Ljava/lang/Object;

    .line 607
    .line 608
    check-cast p0, Lcom/google/android/gms/learning/dynamite/training/InAppTrainerImpl;

    .line 609
    .line 610
    check-cast v0, Lmaw;

    .line 611
    .line 612
    invoke-static {p0, v0, p1}, Lcom/google/android/gms/learning/dynamite/training/InAppTrainerImpl;->$r8$lambda$LuBzWy4wstyNXKJnW07wxeh91n8(Lcom/google/android/gms/learning/dynamite/training/InAppTrainerImpl;Lmaw;Ljava/io/IOException;)Lcom/google/android/gms/common/api/Status;

    .line 613
    .line 614
    .line 615
    move-result-object v2

    .line 616
    return-object v2

    .line 617
    :pswitch_8
    check-cast p1, Lmau;

    .line 618
    .line 619
    iget-object v0, p0, Llwz;->b:Ljava/lang/Object;

    .line 620
    .line 621
    iget-object p0, p0, Llwz;->a:Ljava/lang/Object;

    .line 622
    .line 623
    check-cast p0, Lcom/google/android/gms/learning/dynamite/training/InAppTrainerImpl;

    .line 624
    .line 625
    check-cast v0, Lmaw;

    .line 626
    .line 627
    invoke-static {p0, v0, p1}, Lcom/google/android/gms/learning/dynamite/training/InAppTrainerImpl;->$r8$lambda$YlO8MyQP7SrPfvT1vOUSdP_YKBc(Lcom/google/android/gms/learning/dynamite/training/InAppTrainerImpl;Lmaw;Lmau;)Lcom/google/android/gms/common/api/Status;

    .line 628
    .line 629
    .line 630
    move-result-object v2

    .line 631
    return-object v2

    .line 632
    :pswitch_9
    check-cast p1, Ljava/lang/Void;

    .line 633
    .line 634
    iget-object v0, p0, Llwz;->b:Ljava/lang/Object;

    .line 635
    .line 636
    iget-object p0, p0, Llwz;->a:Ljava/lang/Object;

    .line 637
    .line 638
    check-cast p0, Lcom/google/android/gms/learning/dynamite/training/InAppTrainerImpl;

    .line 639
    .line 640
    check-cast v0, Lmaw;

    .line 641
    .line 642
    invoke-static {p0, v0, p1}, Lcom/google/android/gms/learning/dynamite/training/InAppTrainerImpl;->$r8$lambda$nXLQM9aoMYeviY1aLxC-hFHUC6E(Lcom/google/android/gms/learning/dynamite/training/InAppTrainerImpl;Lmaw;Ljava/lang/Void;)Lcom/google/android/gms/common/api/Status;

    .line 643
    .line 644
    .line 645
    move-result-object v2

    .line 646
    return-object v2

    .line 647
    :pswitch_a
    check-cast p1, Ljava/util/List;

    .line 648
    .line 649
    sget-object v0, Lgey;->a:Lomh;

    .line 650
    .line 651
    invoke-interface {p1}, Ljava/util/List;->size()I

    .line 652
    .line 653
    .line 654
    move-result v0

    .line 655
    if-ne v0, v1, :cond_13

    .line 656
    .line 657
    invoke-interface {p1, v4}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 658
    .line 659
    .line 660
    move-result-object v0

    .line 661
    if-eqz v0, :cond_13

    .line 662
    .line 663
    invoke-interface {p1, v3}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 664
    .line 665
    .line 666
    move-result-object v0

    .line 667
    const-wide/16 v5, 0x0

    .line 668
    .line 669
    if-nez v0, :cond_c

    .line 670
    .line 671
    sget-object v0, Lgey;->b:Lomh;

    .line 672
    .line 673
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 674
    .line 675
    .line 676
    move-result-object v0

    .line 677
    check-cast v0, Ljava/lang/Long;

    .line 678
    .line 679
    invoke-virtual {v0}, Ljava/lang/Long;->longValue()J

    .line 680
    .line 681
    .line 682
    move-result-wide v0

    .line 683
    cmp-long v0, v0, v5

    .line 684
    .line 685
    if-gtz v0, :cond_13

    .line 686
    .line 687
    :cond_c
    const/4 v0, 0x2

    .line 688
    invoke-interface {p1, v0}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 689
    .line 690
    .line 691
    move-result-object v1

    .line 692
    if-nez v1, :cond_d

    .line 693
    .line 694
    sget-object v1, Lgey;->d:Lomh;

    .line 695
    .line 696
    invoke-interface {v1}, Lomh;->g()Ljava/lang/Object;

    .line 697
    .line 698
    .line 699
    move-result-object v1

    .line 700
    check-cast v1, Ljava/lang/Long;

    .line 701
    .line 702
    invoke-virtual {v1}, Ljava/lang/Long;->longValue()J

    .line 703
    .line 704
    .line 705
    move-result-wide v7

    .line 706
    cmp-long v1, v7, v5

    .line 707
    .line 708
    if-gtz v1, :cond_13

    .line 709
    .line 710
    :cond_d
    iget-object v1, p0, Llwz;->b:Ljava/lang/Object;

    .line 711
    .line 712
    invoke-interface {p1, v4}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 713
    .line 714
    .line 715
    move-result-object v4

    .line 716
    check-cast v4, Luhz;

    .line 717
    .line 718
    invoke-interface {p1, v3}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 719
    .line 720
    .line 721
    move-result-object v5

    .line 722
    check-cast v5, Luhz;

    .line 723
    .line 724
    invoke-interface {p1, v0}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 725
    .line 726
    .line 727
    move-result-object p1

    .line 728
    check-cast p1, Luhz;

    .line 729
    .line 730
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 731
    .line 732
    .line 733
    move-result v0

    .line 734
    const-string v6, "expectedSize"

    .line 735
    .line 736
    invoke-static {v0, v6}, Lwcs;->aY(ILjava/lang/String;)V

    .line 737
    .line 738
    .line 739
    new-instance v6, Lwza;

    .line 740
    .line 741
    invoke-direct {v6, v0}, Lwza;-><init>(I)V

    .line 742
    .line 743
    .line 744
    invoke-interface {v1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 745
    .line 746
    .line 747
    move-result-object v0

    .line 748
    :goto_8
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 749
    .line 750
    .line 751
    move-result v1

    .line 752
    if-eqz v1, :cond_12

    .line 753
    .line 754
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 755
    .line 756
    .line 757
    move-result-object v1

    .line 758
    check-cast v1, Ljava/util/Locale;

    .line 759
    .line 760
    if-eqz p1, :cond_e

    .line 761
    .line 762
    invoke-virtual {p1}, Luhz;->i()Ljava/util/Collection;

    .line 763
    .line 764
    .line 765
    move-result-object v7

    .line 766
    invoke-static {v1, v7, v3}, Lgej;->b(Ljava/util/Locale;Ljava/util/Collection;Z)Lulo;

    .line 767
    .line 768
    .line 769
    move-result-object v7

    .line 770
    goto :goto_9

    .line 771
    :cond_e
    move-object v7, v2

    .line 772
    :goto_9
    iget-object v8, p0, Llwz;->a:Ljava/lang/Object;

    .line 773
    .line 774
    if-nez v7, :cond_f

    .line 775
    .line 776
    if-eqz v5, :cond_f

    .line 777
    .line 778
    invoke-virtual {v5}, Luhz;->i()Ljava/util/Collection;

    .line 779
    .line 780
    .line 781
    move-result-object v7

    .line 782
    move-object v9, v8

    .line 783
    check-cast v9, Landroid/content/Context;

    .line 784
    .line 785
    invoke-static {v9, v1, v7}, Lgej;->a(Landroid/content/Context;Ljava/util/Locale;Ljava/util/Collection;)Lulo;

    .line 786
    .line 787
    .line 788
    move-result-object v7

    .line 789
    :cond_f
    if-nez v7, :cond_10

    .line 790
    .line 791
    if-eqz v4, :cond_10

    .line 792
    .line 793
    invoke-virtual {v4}, Luhz;->i()Ljava/util/Collection;

    .line 794
    .line 795
    .line 796
    move-result-object v7

    .line 797
    check-cast v8, Landroid/content/Context;

    .line 798
    .line 799
    invoke-static {v8, v1, v7}, Lgej;->a(Landroid/content/Context;Ljava/util/Locale;Ljava/util/Collection;)Lulo;

    .line 800
    .line 801
    .line 802
    move-result-object v7

    .line 803
    :cond_10
    if-eqz v7, :cond_11

    .line 804
    .line 805
    invoke-static {v7}, Lgei;->a(Lulo;)Ljava/lang/Long;

    .line 806
    .line 807
    .line 808
    move-result-object v7

    .line 809
    invoke-virtual {v6, v1, v7}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 810
    .line 811
    .line 812
    :cond_11
    goto :goto_8

    .line 813
    :cond_12
    invoke-virtual {v6, v3}, Lwza;->f(Z)Lwze;

    .line 814
    .line 815
    .line 816
    move-result-object v2

    .line 817
    goto :goto_a

    .line 818
    :cond_13
    sget-object v2, Lxei;->b:Lwze;

    .line 819
    .line 820
    goto :goto_a

    .line 821
    :pswitch_b
    check-cast p1, Ljava/io/IOException;

    .line 822
    .line 823
    iget-object v0, p0, Llwz;->b:Ljava/lang/Object;

    .line 824
    .line 825
    iget-object p0, p0, Llwz;->a:Ljava/lang/Object;

    .line 826
    .line 827
    check-cast p0, Lcom/google/android/gms/learning/dynamite/training/InAppTrainerImpl;

    .line 828
    .line 829
    check-cast v0, Lmaw;

    .line 830
    .line 831
    invoke-static {p0, v0, p1}, Lcom/google/android/gms/learning/dynamite/training/InAppTrainerImpl;->$r8$lambda$R_YmcIhsVd8wIQoa0VUWJYUdglc(Lcom/google/android/gms/learning/dynamite/training/InAppTrainerImpl;Lmaw;Ljava/io/IOException;)Lcom/google/android/gms/common/api/Status;

    .line 832
    .line 833
    .line 834
    move-result-object v2

    .line 835
    :goto_a
    return-object v2

    .line 836
    nop

    .line 837
    :pswitch_data_0
    .packed-switch 0x0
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
