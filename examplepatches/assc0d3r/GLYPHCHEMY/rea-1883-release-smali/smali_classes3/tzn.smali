.class public final Ltzn;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ltzg;


# instance fields
.field public final a:Ljava/util/concurrent/Executor;

.field public final b:Lylb;

.field public final c:Lya;

.field private final d:Llbi;

.field private final e:Lysr;


# direct methods
.method public constructor <init>(Llbi;Lysr;Ljava/util/concurrent/Executor;Lylb;Lya;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Ltzn;->d:Llbi;

    .line 5
    .line 6
    iput-object p2, p0, Ltzn;->e:Lysr;

    .line 7
    .line 8
    iput-object p3, p0, Ltzn;->a:Ljava/util/concurrent/Executor;

    .line 9
    .line 10
    iput-object p4, p0, Ltzn;->b:Lylb;

    .line 11
    .line 12
    iput-object p5, p0, Ltzn;->c:Lya;

    .line 13
    .line 14
    return-void
.end method


# virtual methods
.method public final a(Ltzf;)Lycb;
    .locals 11

    .line 1
    iget-object v1, p1, Ltzf;->a:Landroid/net/Uri;

    .line 2
    .line 3
    invoke-virtual {v1}, Landroid/net/Uri;->getLastPathSegment()Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    const/4 v2, 0x0

    .line 7
    const/4 v3, 0x1

    .line 8
    :try_start_0
    iget-object v0, p0, Ltzn;->e:Lysr;

    .line 9
    .line 10
    iget-object v4, p0, Ltzn;->b:Lylb;

    .line 11
    .line 12
    sget-object v5, Lyav;->a:Lyav;

    .line 13
    .line 14
    new-instance v6, Lvnp;

    .line 15
    .line 16
    invoke-direct {v6, v4, v5}, Lvnp;-><init>(Lylb;Ljava/util/concurrent/Executor;)V

    .line 17
    .line 18
    .line 19
    invoke-virtual {v0, v1, v6}, Lysr;->i(Landroid/net/Uri;Lvmj;)Ljava/lang/Object;

    .line 20
    .line 21
    .line 22
    move-result-object v0

    .line 23
    check-cast v0, Lvnn;
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_0
    .catch Ltxe; {:try_start_0 .. :try_end_0} :catch_1

    .line 24
    .line 25
    iget-object v1, p1, Ltzf;->b:Ljava/lang/String;

    .line 26
    .line 27
    invoke-static {v1}, Ljava/net/URI;->create(Ljava/lang/String;)Ljava/net/URI;

    .line 28
    .line 29
    .line 30
    move-result-object v1

    .line 31
    new-instance v4, Lrox;

    .line 32
    .line 33
    invoke-direct {v4}, Ljava/lang/Object;-><init>()V

    .line 34
    .line 35
    .line 36
    invoke-virtual {v4, v2}, Lrox;->d(I)V

    .line 37
    .line 38
    .line 39
    if-eqz v0, :cond_c

    .line 40
    .line 41
    iput-object v0, v4, Lrox;->c:Ljava/lang/Object;

    .line 42
    .line 43
    if-eqz v1, :cond_b

    .line 44
    .line 45
    iput-object v1, v4, Lrox;->f:Ljava/lang/Object;

    .line 46
    .line 47
    sget-object v0, Llat;->b:Llat;

    .line 48
    .line 49
    invoke-virtual {v4, v0}, Lrox;->c(Llat;)V

    .line 50
    .line 51
    .line 52
    iget-object v1, p1, Ltzf;->c:Ltze;

    .line 53
    .line 54
    sget-object v5, Ltze;->c:Ltze;

    .line 55
    .line 56
    if-ne v5, v1, :cond_0

    .line 57
    .line 58
    invoke-virtual {v4, v0}, Lrox;->c(Llat;)V

    .line 59
    .line 60
    .line 61
    goto :goto_0

    .line 62
    :cond_0
    invoke-static {}, Llat;->a()Llar;

    .line 63
    .line 64
    .line 65
    move-result-object v0

    .line 66
    sget-object v1, Llas;->e:Llas;

    .line 67
    .line 68
    invoke-virtual {v0, v1}, Llar;->b(Llas;)V

    .line 69
    .line 70
    .line 71
    sget-object v1, Llas;->c:Llas;

    .line 72
    .line 73
    invoke-virtual {v0, v1}, Llar;->b(Llas;)V

    .line 74
    .line 75
    .line 76
    sget-object v1, Llas;->b:Llas;

    .line 77
    .line 78
    invoke-virtual {v0, v1}, Llar;->b(Llas;)V

    .line 79
    .line 80
    .line 81
    invoke-virtual {v0, v3}, Llar;->c(Z)V

    .line 82
    .line 83
    .line 84
    invoke-virtual {v0}, Llar;->a()Llat;

    .line 85
    .line 86
    .line 87
    move-result-object v0

    .line 88
    invoke-virtual {v4, v0}, Lrox;->c(Llat;)V

    .line 89
    .line 90
    .line 91
    :goto_0
    iget v0, p1, Ltzf;->d:I

    .line 92
    .line 93
    if-lez v0, :cond_1

    .line 94
    .line 95
    invoke-virtual {v4, v0}, Lrox;->d(I)V

    .line 96
    .line 97
    .line 98
    :cond_1
    iget-object v0, p1, Ltzf;->e:Lwyx;

    .line 99
    .line 100
    :goto_1
    move-object v1, v0

    .line 101
    check-cast v1, Lxed;

    .line 102
    .line 103
    iget v1, v1, Lxed;->d:I

    .line 104
    .line 105
    if-ge v2, v1, :cond_3

    .line 106
    .line 107
    invoke-interface {v0, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 108
    .line 109
    .line 110
    move-result-object v1

    .line 111
    check-cast v1, Landroid/util/Pair;

    .line 112
    .line 113
    iget-object v5, v1, Landroid/util/Pair;->first:Ljava/lang/Object;

    .line 114
    .line 115
    check-cast v5, Ljava/lang/String;

    .line 116
    .line 117
    iget-object v1, v1, Landroid/util/Pair;->second:Ljava/lang/Object;

    .line 118
    .line 119
    check-cast v1, Ljava/lang/String;

    .line 120
    .line 121
    iget-object v6, v4, Lrox;->e:Ljava/lang/Object;

    .line 122
    .line 123
    if-nez v6, :cond_2

    .line 124
    .line 125
    new-instance v6, Lwzp;

    .line 126
    .line 127
    invoke-direct {v6}, Ljava/lang/Object;-><init>()V

    .line 128
    .line 129
    .line 130
    iput-object v6, v4, Lrox;->e:Ljava/lang/Object;

    .line 131
    .line 132
    :cond_2
    iget-object v6, v4, Lrox;->e:Ljava/lang/Object;

    .line 133
    .line 134
    check-cast v6, Lwzp;

    .line 135
    .line 136
    invoke-virtual {v6, v5, v1}, Lwzp;->g(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 137
    .line 138
    .line 139
    add-int/lit8 v2, v2, 0x1

    .line 140
    .line 141
    goto :goto_1

    .line 142
    :cond_3
    iget-object v0, v4, Lrox;->e:Ljava/lang/Object;

    .line 143
    .line 144
    if-eqz v0, :cond_4

    .line 145
    .line 146
    check-cast v0, Lwzp;

    .line 147
    .line 148
    invoke-virtual {v0}, Lwzp;->e()Lwzu;

    .line 149
    .line 150
    .line 151
    move-result-object v0

    .line 152
    iput-object v0, v4, Lrox;->d:Ljava/lang/Object;

    .line 153
    .line 154
    goto :goto_2

    .line 155
    :cond_4
    iget-object v0, v4, Lrox;->d:Ljava/lang/Object;

    .line 156
    .line 157
    if-nez v0, :cond_5

    .line 158
    .line 159
    sget-object v0, Lwxf;->a:Lwxf;

    .line 160
    .line 161
    iput-object v0, v4, Lrox;->d:Ljava/lang/Object;

    .line 162
    .line 163
    :cond_5
    :goto_2
    iget-byte v0, v4, Lrox;->b:B

    .line 164
    .line 165
    if-ne v0, v3, :cond_6

    .line 166
    .line 167
    iget-object v0, v4, Lrox;->f:Ljava/lang/Object;

    .line 168
    .line 169
    if-eqz v0, :cond_6

    .line 170
    .line 171
    iget-object v1, v4, Lrox;->g:Ljava/lang/Object;

    .line 172
    .line 173
    if-eqz v1, :cond_6

    .line 174
    .line 175
    iget-object v2, v4, Lrox;->c:Ljava/lang/Object;

    .line 176
    .line 177
    if-eqz v2, :cond_6

    .line 178
    .line 179
    new-instance v5, Llaw;

    .line 180
    .line 181
    iget-object v6, v4, Lrox;->d:Ljava/lang/Object;

    .line 182
    .line 183
    iget v10, v4, Lrox;->a:I

    .line 184
    .line 185
    move-object v7, v6

    .line 186
    check-cast v7, Lwzu;

    .line 187
    .line 188
    move-object v9, v2

    .line 189
    check-cast v9, Lvnn;

    .line 190
    .line 191
    move-object v8, v1

    .line 192
    check-cast v8, Llat;

    .line 193
    .line 194
    move-object v6, v0

    .line 195
    check-cast v6, Ljava/net/URI;

    .line 196
    .line 197
    invoke-direct/range {v5 .. v10}, Llaw;-><init>(Ljava/net/URI;Lwzu;Llat;Lvnn;I)V

    .line 198
    .line 199
    .line 200
    iget-object v0, p0, Ltzn;->d:Llbi;

    .line 201
    .line 202
    iget-object v1, v0, Llbi;->f:Ljava/lang/Object;

    .line 203
    .line 204
    monitor-enter v1

    .line 205
    :try_start_1
    invoke-virtual {v0, v5, v3}, Llbi;->e(Llaw;I)Lybv;

    .line 206
    .line 207
    .line 208
    move-result-object v2

    .line 209
    new-instance v3, Lksa;

    .line 210
    .line 211
    const/16 v4, 0xc

    .line 212
    .line 213
    invoke-direct {v3, v0, v4}, Lksa;-><init>(Ljava/lang/Object;I)V

    .line 214
    .line 215
    .line 216
    iget-object v5, v0, Llbi;->a:Ljava/util/concurrent/Executor;

    .line 217
    .line 218
    invoke-virtual {v2, v3, v5}, Lxzq;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 219
    .line 220
    .line 221
    iget-object v3, v0, Llbi;->d:Ljava/util/List;

    .line 222
    .line 223
    invoke-interface {v3, v2}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 224
    .line 225
    .line 226
    new-instance v3, Llbc;

    .line 227
    .line 228
    invoke-direct {v3, v0, v2}, Llbc;-><init>(Llbi;Lybv;)V

    .line 229
    .line 230
    .line 231
    sget-object v5, Lyav;->a:Lyav;

    .line 232
    .line 233
    invoke-virtual {v2, v3, v5}, Lxzq;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 234
    .line 235
    .line 236
    monitor-exit v1
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 237
    invoke-virtual {v0}, Llbi;->b()V

    .line 238
    .line 239
    .line 240
    sget v0, Lucy;->a:I

    .line 241
    .line 242
    invoke-static {v2}, Luds;->d(Lycb;)Luds;

    .line 243
    .line 244
    .line 245
    move-result-object v0

    .line 246
    new-instance v1, Ltgh;

    .line 247
    .line 248
    const/4 v2, 0x5

    .line 249
    invoke-direct {v1, p0, v2}, Ltgh;-><init>(Ljava/lang/Object;I)V

    .line 250
    .line 251
    .line 252
    iget-object v2, p0, Ltzn;->a:Ljava/util/concurrent/Executor;

    .line 253
    .line 254
    const-class v3, Ljava/lang/Exception;

    .line 255
    .line 256
    invoke-virtual {v0, v3, v1, v2}, Luds;->c(Ljava/lang/Class;Lyah;Ljava/util/concurrent/Executor;)Luds;

    .line 257
    .line 258
    .line 259
    move-result-object v0

    .line 260
    new-instance v1, Ltcc;

    .line 261
    .line 262
    const/4 v3, 0x0

    .line 263
    invoke-direct {v1, p0, p1, v4, v3}, Ltcc;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 264
    .line 265
    .line 266
    invoke-virtual {v0, v1, v2}, Luds;->g(Lyah;Ljava/util/concurrent/Executor;)Luds;

    .line 267
    .line 268
    .line 269
    move-result-object p0

    .line 270
    return-object p0

    .line 271
    :goto_3
    :try_start_2
    monitor-exit v1
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 272
    throw p0

    .line 273
    :catchall_0
    move-exception v0

    .line 274
    move-object p0, v0

    .line 275
    goto :goto_3

    .line 276
    :cond_6
    new-instance p0, Ljava/lang/StringBuilder;

    .line 277
    .line 278
    invoke-direct {p0}, Ljava/lang/StringBuilder;-><init>()V

    .line 279
    .line 280
    .line 281
    iget-object p1, v4, Lrox;->f:Ljava/lang/Object;

    .line 282
    .line 283
    if-nez p1, :cond_7

    .line 284
    .line 285
    const-string p1, " uri"

    .line 286
    .line 287
    invoke-virtual {p0, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 288
    .line 289
    .line 290
    :cond_7
    iget-object p1, v4, Lrox;->g:Ljava/lang/Object;

    .line 291
    .line 292
    if-nez p1, :cond_8

    .line 293
    .line 294
    const-string p1, " downloadConstraints"

    .line 295
    .line 296
    invoke-virtual {p0, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 297
    .line 298
    .line 299
    :cond_8
    iget-object p1, v4, Lrox;->c:Ljava/lang/Object;

    .line 300
    .line 301
    if-nez p1, :cond_9

    .line 302
    .line 303
    const-string p1, " destination"

    .line 304
    .line 305
    invoke-virtual {p0, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 306
    .line 307
    .line 308
    :cond_9
    iget-byte p1, v4, Lrox;->b:B

    .line 309
    .line 310
    if-nez p1, :cond_a

    .line 311
    .line 312
    const-string p1, " trafficStatsTag"

    .line 313
    .line 314
    invoke-virtual {p0, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 315
    .line 316
    .line 317
    :cond_a
    new-instance p1, Ljava/lang/IllegalStateException;

    .line 318
    .line 319
    invoke-virtual {p0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 320
    .line 321
    .line 322
    move-result-object p0

    .line 323
    const-string v0, "Missing required properties:"

    .line 324
    .line 325
    invoke-virtual {v0, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 326
    .line 327
    .line 328
    move-result-object p0

    .line 329
    invoke-direct {p1, p0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 330
    .line 331
    .line 332
    throw p1

    .line 333
    :cond_b
    new-instance p0, Ljava/lang/NullPointerException;

    .line 334
    .line 335
    const-string p1, "Null uri"

    .line 336
    .line 337
    invoke-direct {p0, p1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 338
    .line 339
    .line 340
    throw p0

    .line 341
    :cond_c
    new-instance p0, Ljava/lang/NullPointerException;

    .line 342
    .line 343
    const-string p1, "Null destination"

    .line 344
    .line 345
    invoke-direct {p0, p1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 346
    .line 347
    .line 348
    throw p0

    .line 349
    :catch_0
    move-exception v0

    .line 350
    move-object p0, v0

    .line 351
    :try_start_3
    instance-of p1, p0, Lvmx;

    .line 352
    .line 353
    if-nez p1, :cond_d

    .line 354
    .line 355
    invoke-virtual {p0}, Ljava/io/IOException;->getCause()Ljava/lang/Throwable;

    .line 356
    .line 357
    .line 358
    move-result-object p1

    .line 359
    instance-of p1, p1, Ljava/lang/IllegalArgumentException;

    .line 360
    .line 361
    if-nez p1, :cond_d

    .line 362
    .line 363
    const-string p1, "%s: Unable to create DownloadDestination for file %s"

    .line 364
    .line 365
    const/4 v0, 0x2

    .line 366
    new-array v0, v0, [Ljava/lang/Object;

    .line 367
    .line 368
    const-string v4, "Offroad2FileDownloader"

    .line 369
    .line 370
    aput-object v4, v0, v2

    .line 371
    .line 372
    aput-object v1, v0, v3

    .line 373
    .line 374
    invoke-static {p0, p1, v0}, Lucy;->f(Ljava/lang/Throwable;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 375
    .line 376
    .line 377
    invoke-static {}, Ltxe;->a()Ltxc;

    .line 378
    .line 379
    .line 380
    move-result-object p1

    .line 381
    sget-object v0, Ltxd;->y:Ltxd;

    .line 382
    .line 383
    iput-object v0, p1, Ltxc;->a:Ltxd;

    .line 384
    .line 385
    iput-object p0, p1, Ltxc;->c:Ljava/lang/Throwable;

    .line 386
    .line 387
    invoke-virtual {p1}, Ltxc;->a()Ltxe;

    .line 388
    .line 389
    .line 390
    move-result-object p0

    .line 391
    throw p0

    .line 392
    :cond_d
    const-string p1, "%s: The file uri is invalid, uri = %s"

    .line 393
    .line 394
    const-string v0, "Offroad2FileDownloader"

    .line 395
    .line 396
    invoke-static {p1, v0, v1}, Lucy;->c(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 397
    .line 398
    .line 399
    invoke-static {}, Ltxe;->a()Ltxc;

    .line 400
    .line 401
    .line 402
    move-result-object p1

    .line 403
    sget-object v0, Ltxd;->x:Ltxd;

    .line 404
    .line 405
    iput-object v0, p1, Ltxc;->a:Ltxd;

    .line 406
    .line 407
    iput-object p0, p1, Ltxc;->c:Ljava/lang/Throwable;

    .line 408
    .line 409
    invoke-virtual {p1}, Ltxc;->a()Ltxe;

    .line 410
    .line 411
    .line 412
    move-result-object p0

    .line 413
    throw p0
    :try_end_3
    .catch Ltxe; {:try_start_3 .. :try_end_3} :catch_1

    .line 414
    :catch_1
    move-exception v0

    .line 415
    move-object p0, v0

    .line 416
    invoke-static {p0}, Lxku;->ah(Ljava/lang/Throwable;)Lycb;

    .line 417
    .line 418
    .line 419
    move-result-object p0

    .line 420
    return-object p0
.end method
