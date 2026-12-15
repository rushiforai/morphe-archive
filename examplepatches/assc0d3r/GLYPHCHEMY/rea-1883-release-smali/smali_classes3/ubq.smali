.class public final synthetic Lubq;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lwqz;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Lubq;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lubq;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final apply(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 9

    .line 1
    iget v0, p0, Lubq;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const/4 v2, 0x0

    .line 5
    const/4 v3, 0x1

    .line 6
    packed-switch v0, :pswitch_data_0

    .line 7
    .line 8
    .line 9
    iget-object p0, p0, Lubq;->a:Ljava/lang/Object;

    .line 10
    .line 11
    check-cast p0, Laasx;

    .line 12
    .line 13
    iget-object v0, p0, Laasx;->b:Lepa;

    .line 14
    .line 15
    check-cast p1, Lepi;

    .line 16
    .line 17
    invoke-virtual {p0, v0, p1}, Laasx;->a(Lepa;Lepi;)Leph;

    .line 18
    .line 19
    .line 20
    move-result-object p1

    .line 21
    iput-object p1, p0, Laasx;->e:Leph;

    .line 22
    .line 23
    iget-object v2, p0, Laasx;->e:Leph;

    .line 24
    .line 25
    return-object v2

    .line 26
    :pswitch_0
    move-object v2, p1

    .line 27
    check-cast v2, Ltzj;

    .line 28
    .line 29
    iget-object p0, p0, Lubq;->a:Ljava/lang/Object;

    .line 30
    .line 31
    check-cast p0, Landroid/net/Uri;

    .line 32
    .line 33
    invoke-static {v2, p0}, Lylb;->h(Ltzj;Landroid/net/Uri;)Lwrk;

    .line 34
    .line 35
    .line 36
    move-result-object p1

    .line 37
    invoke-virtual {p1}, Lwrk;->f()Z

    .line 38
    .line 39
    .line 40
    move-result p1

    .line 41
    if-eqz p1, :cond_11

    .line 42
    .line 43
    sget-object p1, Lwpr;->a:Lwpr;

    .line 44
    .line 45
    invoke-static {v2, p0, p1}, Lylb;->g(Ltzj;Landroid/net/Uri;Lwrk;)Ltzj;

    .line 46
    .line 47
    .line 48
    move-result-object v2

    .line 49
    return-object v2

    .line 50
    :pswitch_1
    check-cast p1, Ltzj;

    .line 51
    .line 52
    iget-object p0, p0, Lubq;->a:Ljava/lang/Object;

    .line 53
    .line 54
    check-cast p0, Landroid/net/Uri;

    .line 55
    .line 56
    invoke-static {p1, p0}, Lylb;->h(Ltzj;Landroid/net/Uri;)Lwrk;

    .line 57
    .line 58
    .line 59
    move-result-object v2

    .line 60
    return-object v2

    .line 61
    :pswitch_2
    check-cast p1, Ljava/lang/String;

    .line 62
    .line 63
    iget-object p0, p0, Lubq;->a:Ljava/lang/Object;

    .line 64
    .line 65
    check-cast p0, Lysr;

    .line 66
    .line 67
    iget-object p0, p0, Lysr;->b:Ljava/lang/Object;

    .line 68
    .line 69
    invoke-interface {p0, p1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 70
    .line 71
    .line 72
    move-result-object p0

    .line 73
    check-cast p0, Lvob;

    .line 74
    .line 75
    invoke-virtual {p0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 76
    .line 77
    .line 78
    move-result-object p0

    .line 79
    invoke-virtual {p0}, Ljava/lang/Class;->getSimpleName()Ljava/lang/String;

    .line 80
    .line 81
    .line 82
    move-result-object p0

    .line 83
    const/4 v0, 0x2

    .line 84
    new-array v0, v0, [Ljava/lang/Object;

    .line 85
    .line 86
    aput-object p1, v0, v1

    .line 87
    .line 88
    aput-object p0, v0, v3

    .line 89
    .line 90
    const-string p0, "protocol: %1$s, class: %2$s"

    .line 91
    .line 92
    invoke-static {p0, v0}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 93
    .line 94
    .line 95
    move-result-object v2

    .line 96
    return-object v2

    .line 97
    :pswitch_3
    move-object v2, p1

    .line 98
    check-cast v2, Lzvq;

    .line 99
    .line 100
    iget-object p0, p0, Lubq;->a:Ljava/lang/Object;

    .line 101
    .line 102
    move-object p1, p0

    .line 103
    check-cast p1, Lvly;

    .line 104
    .line 105
    invoke-virtual {p1}, Lvly;->b()Ljava/io/File;

    .line 106
    .line 107
    .line 108
    move-result-object v0

    .line 109
    :try_start_0
    new-instance v1, Ljava/util/zip/GZIPOutputStream;

    .line 110
    .line 111
    new-instance v3, Ljava/io/FileOutputStream;

    .line 112
    .line 113
    invoke-direct {v3, v0}, Ljava/io/FileOutputStream;-><init>(Ljava/io/File;)V

    .line 114
    .line 115
    .line 116
    const v4, 0x8000

    .line 117
    .line 118
    .line 119
    invoke-direct {v1, v3, v4}, Ljava/util/zip/GZIPOutputStream;-><init>(Ljava/io/OutputStream;I)V
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_0

    .line 120
    .line 121
    .line 122
    :try_start_1
    invoke-interface {v2, v1}, Laayi;->i(Ljava/io/OutputStream;)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 123
    .line 124
    .line 125
    :try_start_2
    invoke-virtual {v1}, Ljava/io/OutputStream;->close()V

    .line 126
    .line 127
    .line 128
    move-object v1, p0

    .line 129
    check-cast v1, Lvly;

    .line 130
    .line 131
    iget-object v1, v1, Lvly;->g:Lvlt;

    .line 132
    .line 133
    invoke-virtual {v1}, Lvlt;->a()Landroid/content/SharedPreferences;

    .line 134
    .line 135
    .line 136
    move-result-object v1

    .line 137
    invoke-interface {v1}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences$Editor;

    .line 138
    .line 139
    .line 140
    move-result-object v1

    .line 141
    const-string v3, "last_cached_metadata_version"

    .line 142
    .line 143
    check-cast p0, Lvly;

    .line 144
    .line 145
    iget-object p0, p0, Lvly;->b:Ljava/lang/String;

    .line 146
    .line 147
    invoke-interface {v1, v3, p0}, Landroid/content/SharedPreferences$Editor;->putString(Ljava/lang/String;Ljava/lang/String;)Landroid/content/SharedPreferences$Editor;

    .line 148
    .line 149
    .line 150
    move-result-object p0

    .line 151
    invoke-interface {p0}, Landroid/content/SharedPreferences$Editor;->apply()V
    :try_end_2
    .catch Ljava/io/IOException; {:try_start_2 .. :try_end_2} :catch_0

    .line 152
    .line 153
    .line 154
    return-object v2

    .line 155
    :catchall_0
    move-exception p0

    .line 156
    :try_start_3
    invoke-virtual {v1}, Ljava/io/OutputStream;->close()V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 157
    .line 158
    .line 159
    goto :goto_0

    .line 160
    :catchall_1
    move-exception v1

    .line 161
    :try_start_4
    invoke-virtual {p0, v1}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 162
    .line 163
    .line 164
    :goto_0
    throw p0
    :try_end_4
    .catch Ljava/io/IOException; {:try_start_4 .. :try_end_4} :catch_0

    .line 165
    :catch_0
    move-exception p0

    .line 166
    invoke-virtual {v0}, Ljava/io/File;->getName()Ljava/lang/String;

    .line 167
    .line 168
    .line 169
    move-result-object v0

    .line 170
    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 171
    .line 172
    .line 173
    move-result-object v0

    .line 174
    const-string v1, "Failed to cache "

    .line 175
    .line 176
    const-string v3, "MetadataFetcher"

    .line 177
    .line 178
    invoke-virtual {v1, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 179
    .line 180
    .line 181
    move-result-object v0

    .line 182
    invoke-static {v3, v0, p0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 183
    .line 184
    .line 185
    iget-object p0, p1, Lvly;->g:Lvlt;

    .line 186
    .line 187
    iget-object p0, p0, Lvlt;->e:Lvlw;

    .line 188
    .line 189
    const/16 p1, 0x2e

    .line 190
    .line 191
    invoke-virtual {p0, p1}, Lvlw;->a(I)V

    .line 192
    .line 193
    .line 194
    return-object v2

    .line 195
    :pswitch_4
    check-cast p1, Ljava/util/LinkedHashMap;

    .line 196
    .line 197
    new-instance v2, Ljava/util/ArrayList;

    .line 198
    .line 199
    invoke-direct {v2}, Ljava/util/ArrayList;-><init>()V

    .line 200
    .line 201
    .line 202
    iget-object p0, p0, Lubq;->a:Ljava/lang/Object;

    .line 203
    .line 204
    check-cast p0, Lvlt;

    .line 205
    .line 206
    iget-object p0, p0, Lvlt;->h:Limy;

    .line 207
    .line 208
    invoke-virtual {p0}, Limy;->f()Ljava/util/List;

    .line 209
    .line 210
    .line 211
    move-result-object p0

    .line 212
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 213
    .line 214
    .line 215
    move-result-object p0

    .line 216
    :goto_1
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 217
    .line 218
    .line 219
    move-result v0

    .line 220
    if-eqz v0, :cond_11

    .line 221
    .line 222
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 223
    .line 224
    .line 225
    move-result-object v0

    .line 226
    check-cast v0, Ljava/lang/String;

    .line 227
    .line 228
    invoke-virtual {p1, v0}, Ljava/util/LinkedHashMap;->containsKey(Ljava/lang/Object;)Z

    .line 229
    .line 230
    .line 231
    move-result v1

    .line 232
    if-eqz v1, :cond_0

    .line 233
    .line 234
    invoke-virtual {p1, v0}, Ljava/util/LinkedHashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 235
    .line 236
    .line 237
    move-result-object v0

    .line 238
    check-cast v0, Lzvu;

    .line 239
    .line 240
    invoke-interface {v2, v0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 241
    .line 242
    .line 243
    :cond_0
    goto :goto_1

    .line 244
    :pswitch_5
    check-cast p1, Lvea;

    .line 245
    .line 246
    iget-object p0, p0, Lubq;->a:Ljava/lang/Object;

    .line 247
    .line 248
    invoke-static {}, Landroid/os/StrictMode;->allowThreadDiskWrites()Landroid/os/StrictMode$ThreadPolicy;

    .line 249
    .line 250
    .line 251
    move-result-object v0

    .line 252
    :try_start_5
    sget-object v1, Lvfx;->a:Ljava/lang/Object;

    .line 253
    .line 254
    monitor-enter v1
    :try_end_5
    .catch Ljava/io/IOException; {:try_start_5 .. :try_end_5} :catch_1
    .catchall {:try_start_5 .. :try_end_5} :catchall_4

    .line 255
    :try_start_6
    move-object v3, p0

    .line 256
    check-cast v3, Lvfx;

    .line 257
    .line 258
    iget-object v3, v3, Lvfx;->g:Lwsj;

    .line 259
    .line 260
    invoke-interface {v3}, Lwsj;->get()Ljava/lang/Object;

    .line 261
    .line 262
    .line 263
    move-result-object v3

    .line 264
    check-cast v3, Ljava/lang/String;

    .line 265
    .line 266
    iget-object v4, p1, Lvea;->c:Lvdx;

    .line 267
    .line 268
    if-nez v4, :cond_1

    .line 269
    .line 270
    sget-object v4, Lvdx;->b:Lvdx;

    .line 271
    .line 272
    :cond_1
    const-string v5, "ce-tmp"

    .line 273
    .line 274
    invoke-static {v3, v4, v5}, Lvfx;->e(Ljava/lang/String;Laayi;Ljava/lang/String;)V

    .line 275
    .line 276
    .line 277
    iget-object v3, p1, Lvea;->c:Lvdx;

    .line 278
    .line 279
    if-nez v3, :cond_2

    .line 280
    .line 281
    sget-object v3, Lvdx;->b:Lvdx;

    .line 282
    .line 283
    :cond_2
    move-object v4, p0

    .line 284
    check-cast v4, Lvfx;

    .line 285
    .line 286
    iput-object v3, v4, Lvfx;->h:Lvdx;

    .line 287
    .line 288
    monitor-exit v1
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_3

    .line 289
    :try_start_7
    sget-object v1, Lvfx;->b:Ljava/lang/Object;

    .line 290
    .line 291
    monitor-enter v1
    :try_end_7
    .catch Ljava/io/IOException; {:try_start_7 .. :try_end_7} :catch_1
    .catchall {:try_start_7 .. :try_end_7} :catchall_4

    .line 292
    :try_start_8
    move-object v3, p0

    .line 293
    check-cast v3, Lvfx;

    .line 294
    .line 295
    iget-object v3, v3, Lvfx;->i:Lwsj;

    .line 296
    .line 297
    invoke-interface {v3}, Lwsj;->get()Ljava/lang/Object;

    .line 298
    .line 299
    .line 300
    move-result-object v3

    .line 301
    check-cast v3, Ljava/lang/String;

    .line 302
    .line 303
    iget-object v4, p1, Lvea;->d:Lvdy;

    .line 304
    .line 305
    if-nez v4, :cond_3

    .line 306
    .line 307
    sget-object v4, Lvdy;->b:Lvdy;

    .line 308
    .line 309
    :cond_3
    const-string v5, "de-tmp"

    .line 310
    .line 311
    invoke-static {v3, v4, v5}, Lvfx;->e(Ljava/lang/String;Laayi;Ljava/lang/String;)V

    .line 312
    .line 313
    .line 314
    iget-object p1, p1, Lvea;->d:Lvdy;

    .line 315
    .line 316
    if-nez p1, :cond_4

    .line 317
    .line 318
    sget-object p1, Lvdy;->b:Lvdy;

    .line 319
    .line 320
    :cond_4
    check-cast p0, Lvfx;

    .line 321
    .line 322
    iput-object p1, p0, Lvfx;->j:Lvdy;

    .line 323
    .line 324
    monitor-exit v1
    :try_end_8
    .catchall {:try_start_8 .. :try_end_8} :catchall_2

    .line 325
    invoke-static {v0}, Landroid/os/StrictMode;->setThreadPolicy(Landroid/os/StrictMode$ThreadPolicy;)V

    .line 326
    .line 327
    .line 328
    return-object v2

    .line 329
    :goto_2
    :try_start_9
    monitor-exit v1
    :try_end_9
    .catchall {:try_start_9 .. :try_end_9} :catchall_2

    .line 330
    :try_start_a
    throw p0
    :try_end_a
    .catch Ljava/io/IOException; {:try_start_a .. :try_end_a} :catch_1
    .catchall {:try_start_a .. :try_end_a} :catchall_4

    .line 331
    :catchall_2
    move-exception p0

    .line 332
    goto :goto_2

    .line 333
    :goto_3
    :try_start_b
    monitor-exit v1
    :try_end_b
    .catchall {:try_start_b .. :try_end_b} :catchall_3

    .line 334
    :try_start_c
    throw p0
    :try_end_c
    .catch Ljava/io/IOException; {:try_start_c .. :try_end_c} :catch_1
    .catchall {:try_start_c .. :try_end_c} :catchall_4

    .line 335
    :catchall_3
    move-exception p0

    .line 336
    goto :goto_3

    .line 337
    :catch_1
    move-exception p0

    .line 338
    :try_start_d
    new-instance p1, Ljava/lang/RuntimeException;

    .line 339
    .line 340
    invoke-direct {p1, p0}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/Throwable;)V

    .line 341
    .line 342
    .line 343
    throw p1
    :try_end_d
    .catchall {:try_start_d .. :try_end_d} :catchall_4

    .line 344
    :catchall_4
    move-exception p0

    .line 345
    invoke-static {v0}, Landroid/os/StrictMode;->setThreadPolicy(Landroid/os/StrictMode$ThreadPolicy;)V

    .line 346
    .line 347
    .line 348
    throw p0

    .line 349
    :pswitch_6
    check-cast p1, Lvdj;

    .line 350
    .line 351
    iget-object p0, p0, Lubq;->a:Ljava/lang/Object;

    .line 352
    .line 353
    sget-object p1, Lvfa;->g:Lybg;

    .line 354
    .line 355
    invoke-static {p0}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 356
    .line 357
    .line 358
    move-result-object p0

    .line 359
    invoke-virtual {p1, p0}, Lybg;->c(Ljava/util/Collection;)Z

    .line 360
    .line 361
    .line 362
    return-object v2

    .line 363
    :pswitch_7
    check-cast p1, Ljava/lang/Void;

    .line 364
    .line 365
    iget-object p0, p0, Lubq;->a:Ljava/lang/Object;

    .line 366
    .line 367
    check-cast p0, Lvfu;

    .line 368
    .line 369
    invoke-virtual {p0}, Lvfu;->a()Lvft;

    .line 370
    .line 371
    .line 372
    move-result-object v2

    .line 373
    return-object v2

    .line 374
    :pswitch_8
    check-cast p1, Lved;

    .line 375
    .line 376
    iget-object p0, p0, Lubq;->a:Ljava/lang/Object;

    .line 377
    .line 378
    sget v0, Lvfg;->a:I

    .line 379
    .line 380
    sget-object v0, Lvec;->a:Lvec;

    .line 381
    .line 382
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 383
    .line 384
    .line 385
    iget-object p1, p1, Lved;->b:Laayf;

    .line 386
    .line 387
    invoke-interface {p1, p0}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 388
    .line 389
    .line 390
    move-result-object p0

    .line 391
    check-cast p0, Lvec;

    .line 392
    .line 393
    if-eqz p0, :cond_5

    .line 394
    .line 395
    move-object v0, p0

    .line 396
    :cond_5
    iget-object v2, v0, Lvec;->d:Ljava/lang/String;

    .line 397
    .line 398
    return-object v2

    .line 399
    :pswitch_9
    check-cast p1, Lved;

    .line 400
    .line 401
    iget-object p0, p0, Lubq;->a:Ljava/lang/Object;

    .line 402
    .line 403
    sget v0, Lvfg;->a:I

    .line 404
    .line 405
    sget-object v0, Lvec;->a:Lvec;

    .line 406
    .line 407
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 408
    .line 409
    .line 410
    iget-object p1, p1, Lved;->b:Laayf;

    .line 411
    .line 412
    invoke-interface {p1, p0}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 413
    .line 414
    .line 415
    move-result-object p0

    .line 416
    check-cast p0, Lvec;

    .line 417
    .line 418
    if-eqz p0, :cond_6

    .line 419
    .line 420
    move-object v0, p0

    .line 421
    :cond_6
    iget-object v2, v0, Lvec;->c:Laaxu;

    .line 422
    .line 423
    return-object v2

    .line 424
    :pswitch_a
    check-cast p1, Lved;

    .line 425
    .line 426
    sget v0, Lvfg;->a:I

    .line 427
    .line 428
    sget-object v0, Lved;->a:Lved;

    .line 429
    .line 430
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 431
    .line 432
    .line 433
    move-result-object v0

    .line 434
    iget-object p1, p1, Lved;->b:Laayf;

    .line 435
    .line 436
    invoke-static {p1}, Lj$/util/DesugarCollections;->unmodifiableMap(Ljava/util/Map;)Ljava/util/Map;

    .line 437
    .line 438
    .line 439
    move-result-object p1

    .line 440
    invoke-interface {p1}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 441
    .line 442
    .line 443
    move-result-object p1

    .line 444
    invoke-interface {p1}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 445
    .line 446
    .line 447
    move-result-object p1

    .line 448
    :goto_4
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 449
    .line 450
    .line 451
    move-result v1

    .line 452
    if-eqz v1, :cond_a

    .line 453
    .line 454
    iget-object v1, p0, Lubq;->a:Ljava/lang/Object;

    .line 455
    .line 456
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 457
    .line 458
    .line 459
    move-result-object v2

    .line 460
    check-cast v2, Ljava/util/Map$Entry;

    .line 461
    .line 462
    invoke-interface {v2}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 463
    .line 464
    .line 465
    move-result-object v4

    .line 466
    check-cast v4, Lvec;

    .line 467
    .line 468
    sget-object v5, Lvec;->a:Lvec;

    .line 469
    .line 470
    invoke-virtual {v5}, Laaxe;->n()Laawz;

    .line 471
    .line 472
    .line 473
    move-result-object v5

    .line 474
    iget-object v6, v4, Lvec;->d:Ljava/lang/String;

    .line 475
    .line 476
    invoke-virtual {v6, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 477
    .line 478
    .line 479
    move-result v6

    .line 480
    if-nez v6, :cond_7

    .line 481
    .line 482
    iget-object v6, v4, Lvec;->d:Ljava/lang/String;

    .line 483
    .line 484
    invoke-virtual {v5}, Laawz;->O()V

    .line 485
    .line 486
    .line 487
    iget-object v7, v5, Laawz;->b:Laaxe;

    .line 488
    .line 489
    check-cast v7, Lvec;

    .line 490
    .line 491
    invoke-static {v6}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 492
    .line 493
    .line 494
    iget v8, v7, Lvec;->b:I

    .line 495
    .line 496
    or-int/2addr v8, v3

    .line 497
    iput v8, v7, Lvec;->b:I

    .line 498
    .line 499
    iput-object v6, v7, Lvec;->d:Ljava/lang/String;

    .line 500
    .line 501
    :cond_7
    iget-object v4, v4, Lvec;->c:Laaxu;

    .line 502
    .line 503
    invoke-interface {v4}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 504
    .line 505
    .line 506
    move-result-object v4

    .line 507
    :goto_5
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    .line 508
    .line 509
    .line 510
    move-result v6

    .line 511
    if-eqz v6, :cond_9

    .line 512
    .line 513
    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 514
    .line 515
    .line 516
    move-result-object v6

    .line 517
    check-cast v6, Ljava/lang/String;

    .line 518
    .line 519
    invoke-virtual {v6, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 520
    .line 521
    .line 522
    move-result v7

    .line 523
    if-nez v7, :cond_8

    .line 524
    .line 525
    invoke-virtual {v5, v6}, Laawz;->bh(Ljava/lang/String;)V

    .line 526
    .line 527
    .line 528
    :cond_8
    goto :goto_5

    .line 529
    :cond_9
    invoke-interface {v2}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 530
    .line 531
    .line 532
    move-result-object v1

    .line 533
    check-cast v1, Ljava/lang/String;

    .line 534
    .line 535
    invoke-virtual {v5}, Laawz;->J()Laaxe;

    .line 536
    .line 537
    .line 538
    move-result-object v2

    .line 539
    check-cast v2, Lvec;

    .line 540
    .line 541
    invoke-virtual {v0, v1, v2}, Laawz;->bi(Ljava/lang/String;Lvec;)V

    .line 542
    .line 543
    .line 544
    goto :goto_4

    .line 545
    :cond_a
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 546
    .line 547
    .line 548
    move-result-object p0

    .line 549
    move-object v2, p0

    .line 550
    check-cast v2, Lved;

    .line 551
    .line 552
    return-object v2

    .line 553
    :pswitch_b
    check-cast p1, Lxyt;

    .line 554
    .line 555
    iget-object p1, p1, Lxyt;->a:Ljava/lang/Object;

    .line 556
    .line 557
    check-cast p1, Lmjl;

    .line 558
    .line 559
    iget-object p1, p1, Lmjl;->a:Lmjh;

    .line 560
    .line 561
    invoke-static {p1}, Llqe;->av(Ljava/lang/Object;)V

    .line 562
    .line 563
    .line 564
    iget p1, p1, Lmjh;->a:I

    .line 565
    .line 566
    if-eq p1, v3, :cond_b

    .line 567
    .line 568
    const/4 v0, 0x3

    .line 569
    if-ne p1, v0, :cond_c

    .line 570
    .line 571
    :cond_b
    move v1, v3

    .line 572
    :cond_c
    iget-object p0, p0, Lubq;->a:Ljava/lang/Object;

    .line 573
    .line 574
    invoke-static {v1}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 575
    .line 576
    .line 577
    move-result-object v2

    .line 578
    check-cast p0, Lacbx;

    .line 579
    .line 580
    iget-object p0, p0, Lacbx;->b:Ljava/lang/Object;

    .line 581
    .line 582
    check-cast p0, Ljava/util/concurrent/atomic/AtomicReference;

    .line 583
    .line 584
    invoke-virtual {p0, v2}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 585
    .line 586
    .line 587
    return-object v2

    .line 588
    :pswitch_c
    check-cast p1, Ljava/lang/String;

    .line 589
    .line 590
    :try_start_e
    new-instance v0, Ljava/lang/ProcessBuilder;

    .line 591
    .line 592
    const-string v1, "/system/bin/trigger_perfetto"

    .line 593
    .line 594
    filled-new-array {v1, p1}, [Ljava/lang/String;

    .line 595
    .line 596
    .line 597
    move-result-object p1

    .line 598
    invoke-direct {v0, p1}, Ljava/lang/ProcessBuilder;-><init>([Ljava/lang/String;)V

    .line 599
    .line 600
    .line 601
    invoke-virtual {v0}, Ljava/lang/ProcessBuilder;->start()Ljava/lang/Process;

    .line 602
    .line 603
    .line 604
    move-result-object v2
    :try_end_e
    .catch Ljava/io/IOException; {:try_start_e .. :try_end_e} :catch_2

    .line 605
    return-object v2

    .line 606
    :catch_2
    iget-object p0, p0, Lubq;->a:Ljava/lang/Object;

    .line 607
    .line 608
    check-cast p0, Luwn;

    .line 609
    .line 610
    iput-boolean v3, p0, Luwn;->b:Z

    .line 611
    .line 612
    return-object v2

    .line 613
    :pswitch_d
    check-cast p1, Luld;

    .line 614
    .line 615
    iget-object p0, p0, Lubq;->a:Ljava/lang/Object;

    .line 616
    .line 617
    invoke-interface {p0, p1}, Luen;->a(Ljava/lang/Object;)V

    .line 618
    .line 619
    .line 620
    sget-object v2, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 621
    .line 622
    return-object v2

    .line 623
    :pswitch_e
    check-cast p1, Ltxz;

    .line 624
    .line 625
    sget v0, Ludb;->b:I

    .line 626
    .line 627
    iget-object v0, p1, Ltxz;->d:Laaxu;

    .line 628
    .line 629
    iget-object p0, p0, Lubq;->a:Ljava/lang/Object;

    .line 630
    .line 631
    check-cast p0, Ljava/util/concurrent/atomic/AtomicReference;

    .line 632
    .line 633
    invoke-virtual {p0, v0}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 634
    .line 635
    .line 636
    invoke-virtual {p1}, Laaxe;->q()Laawz;

    .line 637
    .line 638
    .line 639
    move-result-object p0

    .line 640
    invoke-virtual {p0}, Laawz;->O()V

    .line 641
    .line 642
    .line 643
    iget-object p1, p0, Laawz;->b:Laaxe;

    .line 644
    .line 645
    check-cast p1, Ltxz;

    .line 646
    .line 647
    sget-object v0, Laayr;->a:Laayr;

    .line 648
    .line 649
    iput-object v0, p1, Ltxz;->d:Laaxu;

    .line 650
    .line 651
    invoke-virtual {p0}, Laawz;->J()Laaxe;

    .line 652
    .line 653
    .line 654
    move-result-object p0

    .line 655
    move-object v2, p0

    .line 656
    check-cast v2, Ltxz;

    .line 657
    .line 658
    return-object v2

    .line 659
    :pswitch_f
    check-cast p1, Ljava/lang/Void;

    .line 660
    .line 661
    sget p1, Ludb;->b:I

    .line 662
    .line 663
    iget-object p0, p0, Lubq;->a:Ljava/lang/Object;

    .line 664
    .line 665
    check-cast p0, Ljava/util/concurrent/atomic/AtomicReference;

    .line 666
    .line 667
    invoke-virtual {p0}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 668
    .line 669
    .line 670
    move-result-object p0

    .line 671
    move-object v2, p0

    .line 672
    check-cast v2, Lwrk;

    .line 673
    .line 674
    return-object v2

    .line 675
    :pswitch_10
    check-cast p1, Ltxz;

    .line 676
    .line 677
    sget v0, Ludb;->b:I

    .line 678
    .line 679
    iget-object v0, p1, Ltxz;->d:Laaxu;

    .line 680
    .line 681
    new-instance v1, Loni;

    .line 682
    .line 683
    iget-object p0, p0, Lubq;->a:Ljava/lang/Object;

    .line 684
    .line 685
    const/16 v2, 0xa

    .line 686
    .line 687
    invoke-direct {v1, p0, v2}, Loni;-><init>(Ljava/lang/Object;I)V

    .line 688
    .line 689
    .line 690
    invoke-interface {v0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 691
    .line 692
    .line 693
    move-result-object v0

    .line 694
    invoke-static {v0, v1}, Lwcs;->ag(Ljava/util/Iterator;Lwrm;)I

    .line 695
    .line 696
    .line 697
    move-result v0

    .line 698
    const/4 v1, -0x1

    .line 699
    if-ne v0, v1, :cond_d

    .line 700
    .line 701
    invoke-virtual {p1}, Laaxe;->q()Laawz;

    .line 702
    .line 703
    .line 704
    move-result-object p1

    .line 705
    invoke-virtual {p1}, Laawz;->O()V

    .line 706
    .line 707
    .line 708
    iget-object v0, p1, Laawz;->b:Laaxe;

    .line 709
    .line 710
    check-cast v0, Ltxz;

    .line 711
    .line 712
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 713
    .line 714
    .line 715
    invoke-virtual {v0}, Ltxz;->b()V

    .line 716
    .line 717
    .line 718
    iget-object v0, v0, Ltxz;->d:Laaxu;

    .line 719
    .line 720
    invoke-interface {v0, p0}, Laaxu;->add(Ljava/lang/Object;)Z

    .line 721
    .line 722
    .line 723
    invoke-virtual {p1}, Laawz;->J()Laaxe;

    .line 724
    .line 725
    .line 726
    move-result-object p0

    .line 727
    move-object v2, p0

    .line 728
    check-cast v2, Ltxz;

    .line 729
    .line 730
    return-object v2

    .line 731
    :cond_d
    iget-object v1, p1, Ltxz;->d:Laaxu;

    .line 732
    .line 733
    invoke-interface {v1, v0}, Laaxu;->get(I)Ljava/lang/Object;

    .line 734
    .line 735
    .line 736
    move-result-object v1

    .line 737
    check-cast v1, Ltxu;

    .line 738
    .line 739
    invoke-virtual {v1}, Laaxe;->q()Laawz;

    .line 740
    .line 741
    .line 742
    move-result-object v2

    .line 743
    iget-wide v3, v1, Ltxu;->g:J

    .line 744
    .line 745
    check-cast p0, Ltxu;

    .line 746
    .line 747
    iget-wide v5, p0, Ltxu;->g:J

    .line 748
    .line 749
    add-long/2addr v3, v5

    .line 750
    invoke-virtual {v2}, Laawz;->O()V

    .line 751
    .line 752
    .line 753
    iget-object v5, v2, Laawz;->b:Laaxe;

    .line 754
    .line 755
    check-cast v5, Ltxu;

    .line 756
    .line 757
    iget v6, v5, Ltxu;->b:I

    .line 758
    .line 759
    or-int/lit8 v6, v6, 0x10

    .line 760
    .line 761
    iput v6, v5, Ltxu;->b:I

    .line 762
    .line 763
    iput-wide v3, v5, Ltxu;->g:J

    .line 764
    .line 765
    iget-wide v3, v1, Ltxu;->h:J

    .line 766
    .line 767
    iget-wide v5, p0, Ltxu;->h:J

    .line 768
    .line 769
    add-long/2addr v3, v5

    .line 770
    invoke-virtual {v2}, Laawz;->O()V

    .line 771
    .line 772
    .line 773
    iget-object p0, v2, Laawz;->b:Laaxe;

    .line 774
    .line 775
    check-cast p0, Ltxu;

    .line 776
    .line 777
    iget v1, p0, Ltxu;->b:I

    .line 778
    .line 779
    or-int/lit8 v1, v1, 0x20

    .line 780
    .line 781
    iput v1, p0, Ltxu;->b:I

    .line 782
    .line 783
    iput-wide v3, p0, Ltxu;->h:J

    .line 784
    .line 785
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    .line 786
    .line 787
    .line 788
    move-result-object p0

    .line 789
    check-cast p0, Ltxu;

    .line 790
    .line 791
    invoke-virtual {p1}, Laaxe;->q()Laawz;

    .line 792
    .line 793
    .line 794
    move-result-object p1

    .line 795
    invoke-virtual {p1}, Laawz;->O()V

    .line 796
    .line 797
    .line 798
    iget-object v1, p1, Laawz;->b:Laaxe;

    .line 799
    .line 800
    check-cast v1, Ltxz;

    .line 801
    .line 802
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 803
    .line 804
    .line 805
    invoke-virtual {v1}, Ltxz;->b()V

    .line 806
    .line 807
    .line 808
    iget-object v1, v1, Ltxz;->d:Laaxu;

    .line 809
    .line 810
    invoke-interface {v1, v0, p0}, Laaxu;->set(ILjava/lang/Object;)Ljava/lang/Object;

    .line 811
    .line 812
    .line 813
    invoke-virtual {p1}, Laawz;->J()Laaxe;

    .line 814
    .line 815
    .line 816
    move-result-object p0

    .line 817
    move-object v2, p0

    .line 818
    check-cast v2, Ltxz;

    .line 819
    .line 820
    goto :goto_8

    .line 821
    :pswitch_11
    check-cast p1, Ljava/lang/Void;

    .line 822
    .line 823
    sget p1, Ludb;->b:I

    .line 824
    .line 825
    iget-object p0, p0, Lubq;->a:Ljava/lang/Object;

    .line 826
    .line 827
    check-cast p0, Ljava/util/concurrent/atomic/AtomicReference;

    .line 828
    .line 829
    invoke-virtual {p0}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 830
    .line 831
    .line 832
    move-result-object p0

    .line 833
    move-object v2, p0

    .line 834
    check-cast v2, Ljava/util/List;

    .line 835
    .line 836
    goto :goto_8

    .line 837
    :pswitch_12
    check-cast p1, Ltyc;

    .line 838
    .line 839
    sget v0, Lucy;->a:I

    .line 840
    .line 841
    invoke-virtual {p1}, Laaxe;->q()Laawz;

    .line 842
    .line 843
    .line 844
    move-result-object v0

    .line 845
    iget-object v1, p1, Ltyc;->b:Laayf;

    .line 846
    .line 847
    invoke-static {v1}, Lj$/util/DesugarCollections;->unmodifiableMap(Ljava/util/Map;)Ljava/util/Map;

    .line 848
    .line 849
    .line 850
    move-result-object v1

    .line 851
    invoke-interface {v1}, Ljava/util/Map;->keySet()Ljava/util/Set;

    .line 852
    .line 853
    .line 854
    move-result-object v1

    .line 855
    invoke-interface {v1}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 856
    .line 857
    .line 858
    move-result-object v1

    .line 859
    iget-object p0, p0, Lubq;->a:Ljava/lang/Object;

    .line 860
    .line 861
    :goto_6
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 862
    .line 863
    .line 864
    move-result v3

    .line 865
    if-eqz v3, :cond_10

    .line 866
    .line 867
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 868
    .line 869
    .line 870
    move-result-object v3

    .line 871
    check-cast v3, Ljava/lang/String;

    .line 872
    .line 873
    :try_start_f
    move-object v4, p0

    .line 874
    check-cast v4, Lubo;

    .line 875
    .line 876
    iget-object v4, v4, Lubo;->a:Landroid/content/Context;

    .line 877
    .line 878
    invoke-static {v3, v4}, Lvki;->R(Ljava/lang/String;Landroid/content/Context;)Ltya;

    .line 879
    .line 880
    .line 881
    move-result-object v4
    :try_end_f
    .catch Ludj; {:try_start_f .. :try_end_f} :catch_3

    .line 882
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 883
    .line 884
    .line 885
    iget-object v5, p1, Ltyc;->b:Laayf;

    .line 886
    .line 887
    invoke-interface {v5, v3}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 888
    .line 889
    .line 890
    move-result-object v5

    .line 891
    check-cast v5, Ltyb;

    .line 892
    .line 893
    if-nez v5, :cond_e

    .line 894
    .line 895
    move-object v5, v2

    .line 896
    :cond_e
    invoke-virtual {v0, v3}, Laawz;->bd(Ljava/lang/String;)V

    .line 897
    .line 898
    .line 899
    if-nez v5, :cond_f

    .line 900
    .line 901
    const-string v3, "%s: Unable to read sharedFile from ProtoDataStore."

    .line 902
    .line 903
    const-string v4, "ProtoDataStoreSharedFilesMetadata"

    .line 904
    .line 905
    invoke-static {v3, v4}, Lucy;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 906
    .line 907
    .line 908
    goto :goto_7

    .line 909
    :cond_f
    invoke-static {v4}, Lvki;->Q(Ltya;)Ljava/lang/String;

    .line 910
    .line 911
    .line 912
    move-result-object v3

    .line 913
    invoke-virtual {v0, v3, v5}, Laawz;->bc(Ljava/lang/String;Ltyb;)V

    .line 914
    .line 915
    .line 916
    goto :goto_7

    .line 917
    :catch_3
    const-string v4, "%s Failed to deserialize file key %s, remove and continue."

    .line 918
    .line 919
    const-string v5, "ProtoDataStoreSharedFilesMetadata"

    .line 920
    .line 921
    invoke-static {v4, v5, v3}, Lucy;->c(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 922
    .line 923
    .line 924
    invoke-virtual {v0, v3}, Laawz;->bd(Ljava/lang/String;)V

    .line 925
    .line 926
    .line 927
    :goto_7
    goto :goto_6

    .line 928
    :cond_10
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 929
    .line 930
    .line 931
    move-result-object p0

    .line 932
    move-object v2, p0

    .line 933
    check-cast v2, Ltyc;

    .line 934
    .line 935
    goto :goto_8

    .line 936
    :pswitch_13
    check-cast p1, Lwze;

    .line 937
    .line 938
    iget-object p0, p0, Lubq;->a:Ljava/lang/Object;

    .line 939
    .line 940
    invoke-virtual {p1, p0}, Lwze;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 941
    .line 942
    .line 943
    move-result-object p0

    .line 944
    move-object v2, p0

    .line 945
    check-cast v2, Landroid/net/Uri;

    .line 946
    .line 947
    :cond_11
    :goto_8
    return-object v2

    .line 948
    nop

    .line 949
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
