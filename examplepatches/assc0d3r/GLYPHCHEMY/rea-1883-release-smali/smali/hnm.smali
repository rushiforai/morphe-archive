.class public final synthetic Lhnm;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lwsj;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;

.field public final synthetic b:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Landroid/content/Context;I)V
    .locals 0

    .line 1
    iput p2, p0, Lhnm;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lhnm;->b:Ljava/lang/Object;

    .line 7
    .line 8
    const-string p1, "EXPRESSION"

    .line 9
    .line 10
    iput-object p1, p0, Lhnm;->a:Ljava/lang/Object;

    .line 11
    .line 12
    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;I)V
    .locals 0

    .line 13
    iput p3, p0, Lhnm;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lhnm;->a:Ljava/lang/Object;

    iput-object p2, p0, Lhnm;->b:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V
    .locals 0

    .line 14
    iput p3, p0, Lhnm;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lhnm;->b:Ljava/lang/Object;

    iput-object p2, p0, Lhnm;->a:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Llgb;I)V
    .locals 0

    .line 15
    iput p2, p0, Lhnm;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lhnm;->b:Ljava/lang/Object;

    const-string p1, "EXPRESSION_COUNTERS"

    iput-object p1, p0, Lhnm;->a:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final get()Ljava/lang/Object;
    .locals 5

    .line 1
    iget v0, p0, Lhnm;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const/4 v2, 0x0

    .line 5
    packed-switch v0, :pswitch_data_0

    .line 6
    .line 7
    .line 8
    iget-object v0, p0, Lhnm;->b:Ljava/lang/Object;

    .line 9
    .line 10
    invoke-interface {v0}, Lwsj;->get()Ljava/lang/Object;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    check-cast v0, Labza;

    .line 15
    .line 16
    iget-object p0, p0, Lhnm;->a:Ljava/lang/Object;

    .line 17
    .line 18
    invoke-static {v0, p0}, Lzwz;->u(Labza;Ljava/util/List;)Labza;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    new-instance v0, Lkwd;

    .line 23
    .line 24
    const/4 v1, 0x3

    .line 25
    invoke-direct {v0, v1}, Lkwd;-><init>(I)V

    .line 26
    .line 27
    .line 28
    invoke-static {v0, p0}, Lzvw;->c(Lacrr;Labza;)Lacrs;

    .line 29
    .line 30
    .line 31
    move-result-object p0

    .line 32
    move-object v1, p0

    .line 33
    check-cast v1, Lzvw;

    .line 34
    .line 35
    return-object v1

    .line 36
    :pswitch_0
    iget-object v0, p0, Lhnm;->a:Ljava/lang/Object;

    .line 37
    .line 38
    iget-object p0, p0, Lhnm;->b:Ljava/lang/Object;

    .line 39
    .line 40
    :try_start_0
    check-cast p0, Lywd;

    .line 41
    .line 42
    iget-object p0, p0, Lywd;->a:Ljava/lang/Object;

    .line 43
    .line 44
    check-cast p0, Landroid/content/pm/PackageManager;

    .line 45
    .line 46
    move-object v3, v0

    .line 47
    check-cast v3, Ljava/lang/String;

    .line 48
    .line 49
    invoke-virtual {p0, v3, v2}, Landroid/content/pm/PackageManager;->getPackageInfo(Ljava/lang/String;I)Landroid/content/pm/PackageInfo;

    .line 50
    .line 51
    .line 52
    move-result-object p0

    .line 53
    iget p0, p0, Landroid/content/pm/PackageInfo;->versionCode:I

    .line 54
    .line 55
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 56
    .line 57
    .line 58
    move-result-object v1
    :try_end_0
    .catch Landroid/content/pm/PackageManager$NameNotFoundException; {:try_start_0 .. :try_end_0} :catch_0

    .line 59
    return-object v1

    .line 60
    :catch_0
    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 61
    .line 62
    .line 63
    move-result-object p0

    .line 64
    const-string v0, "Failed to find version of package "

    .line 65
    .line 66
    const-string v2, "PhenotypeResourceReader"

    .line 67
    .line 68
    invoke-virtual {v0, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 69
    .line 70
    .line 71
    move-result-object p0

    .line 72
    invoke-static {v2, p0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 73
    .line 74
    .line 75
    return-object v1

    .line 76
    :pswitch_1
    iget-object v0, p0, Lhnm;->b:Ljava/lang/Object;

    .line 77
    .line 78
    iget-object v1, p0, Lhnm;->a:Ljava/lang/Object;

    .line 79
    .line 80
    monitor-enter v1

    .line 81
    :try_start_1
    invoke-static {}, Luvf;->c()Ljava/lang/String;

    .line 82
    .line 83
    .line 84
    move-result-object p0

    .line 85
    new-instance v2, Ljava/lang/StringBuilder;

    .line 86
    .line 87
    invoke-direct {v2}, Ljava/lang/StringBuilder;-><init>()V

    .line 88
    .line 89
    .line 90
    invoke-virtual {v2, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 91
    .line 92
    .line 93
    const-string v3, ".trace"

    .line 94
    .line 95
    invoke-virtual {v2, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 96
    .line 97
    .line 98
    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 99
    .line 100
    .line 101
    move-result-object v2

    .line 102
    new-instance v3, Ljava/io/File;

    .line 103
    .line 104
    check-cast v0, Landroid/content/Context;

    .line 105
    .line 106
    invoke-virtual {v0}, Landroid/content/Context;->getFilesDir()Ljava/io/File;

    .line 107
    .line 108
    .line 109
    move-result-object v0

    .line 110
    const-string v4, "primes_profiling_"

    .line 111
    .line 112
    invoke-static {p0, v4}, La;->cn(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 113
    .line 114
    .line 115
    move-result-object p0

    .line 116
    invoke-direct {v3, v0, p0}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 117
    .line 118
    .line 119
    invoke-virtual {v3}, Ljava/io/File;->exists()Z

    .line 120
    .line 121
    .line 122
    move-result p0

    .line 123
    if-nez p0, :cond_0

    .line 124
    .line 125
    invoke-virtual {v3}, Ljava/io/File;->mkdir()Z

    .line 126
    .line 127
    .line 128
    move-result p0

    .line 129
    if-nez p0, :cond_0

    .line 130
    .line 131
    sget-object p0, Lwpr;->a:Lwpr;

    .line 132
    .line 133
    monitor-exit v1

    .line 134
    goto :goto_0

    .line 135
    :cond_0
    new-instance p0, Ljava/io/File;

    .line 136
    .line 137
    invoke-direct {p0, v3, v2}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 138
    .line 139
    .line 140
    invoke-virtual {p0}, Ljava/io/File;->deleteOnExit()V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 141
    .line 142
    .line 143
    :try_start_2
    invoke-virtual {p0}, Ljava/io/File;->exists()Z

    .line 144
    .line 145
    .line 146
    move-result v0

    .line 147
    if-eqz v0, :cond_1

    .line 148
    .line 149
    invoke-virtual {p0}, Ljava/io/File;->delete()Z
    :try_end_2
    .catch Ljava/lang/RuntimeException; {:try_start_2 .. :try_end_2} :catch_1
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 150
    .line 151
    .line 152
    :catch_1
    :cond_1
    :try_start_3
    invoke-static {p0}, Lwrk;->i(Ljava/lang/Object;)Lwrk;

    .line 153
    .line 154
    .line 155
    move-result-object p0

    .line 156
    monitor-exit v1

    .line 157
    :goto_0
    move-object v1, p0

    .line 158
    return-object v1

    .line 159
    :goto_1
    monitor-exit v1
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 160
    throw p0

    .line 161
    :catchall_0
    move-exception p0

    .line 162
    goto :goto_1

    .line 163
    :pswitch_2
    iget-object v0, p0, Lhnm;->b:Ljava/lang/Object;

    .line 164
    .line 165
    check-cast v0, Landroid/content/Context;

    .line 166
    .line 167
    invoke-virtual {v0}, Landroid/content/Context;->getPackageManager()Landroid/content/pm/PackageManager;

    .line 168
    .line 169
    .line 170
    move-result-object v0

    .line 171
    const-string v1, "android.hardware.type.watch"

    .line 172
    .line 173
    sget-object v2, Ladqn;->b:Ladqn;

    .line 174
    .line 175
    invoke-virtual {v0, v1}, Landroid/content/pm/PackageManager;->hasSystemFeature(Ljava/lang/String;)Z

    .line 176
    .line 177
    .line 178
    move-result v1

    .line 179
    if-eqz v1, :cond_2

    .line 180
    .line 181
    sget-object p0, Ladqn;->c:Ladqn;

    .line 182
    .line 183
    goto :goto_2

    .line 184
    :cond_2
    const-string v1, "android.software.leanback"

    .line 185
    .line 186
    invoke-virtual {v0, v1}, Landroid/content/pm/PackageManager;->hasSystemFeature(Ljava/lang/String;)Z

    .line 187
    .line 188
    .line 189
    move-result v1

    .line 190
    if-eqz v1, :cond_3

    .line 191
    .line 192
    sget-object p0, Ladqn;->d:Ladqn;

    .line 193
    .line 194
    goto :goto_2

    .line 195
    :cond_3
    iget-object p0, p0, Lhnm;->a:Ljava/lang/Object;

    .line 196
    .line 197
    invoke-interface {p0}, Lactd;->get()Ljava/lang/Object;

    .line 198
    .line 199
    .line 200
    move-result-object p0

    .line 201
    check-cast p0, Ljava/lang/Boolean;

    .line 202
    .line 203
    invoke-virtual {p0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 204
    .line 205
    .line 206
    move-result p0

    .line 207
    if-eqz p0, :cond_4

    .line 208
    .line 209
    const-string p0, "android.software.xr.api.spatial"

    .line 210
    .line 211
    invoke-virtual {v0, p0}, Landroid/content/pm/PackageManager;->hasSystemFeature(Ljava/lang/String;)Z

    .line 212
    .line 213
    .line 214
    move-result p0

    .line 215
    if-eqz p0, :cond_4

    .line 216
    .line 217
    sget-object p0, Ladqn;->g:Ladqn;

    .line 218
    .line 219
    :goto_2
    move-object v1, p0

    .line 220
    goto :goto_3

    .line 221
    :cond_4
    move-object v1, v2

    .line 222
    :goto_3
    const-string p0, "android.hardware.type.automotive"

    .line 223
    .line 224
    invoke-virtual {v0, p0}, Landroid/content/pm/PackageManager;->hasSystemFeature(Ljava/lang/String;)Z

    .line 225
    .line 226
    .line 227
    move-result p0

    .line 228
    if-eqz p0, :cond_6

    .line 229
    .line 230
    sget-object v1, Ladqn;->e:Ladqn;

    .line 231
    .line 232
    return-object v1

    .line 233
    :pswitch_3
    iget-object v0, p0, Lhnm;->a:Ljava/lang/Object;

    .line 234
    .line 235
    check-cast v0, Laavp;

    .line 236
    .line 237
    invoke-virtual {v0}, Laavp;->j()[B

    .line 238
    .line 239
    .line 240
    move-result-object v0

    .line 241
    iget-object p0, p0, Lhnm;->b:Ljava/lang/Object;

    .line 242
    .line 243
    check-cast p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;

    .line 244
    .line 245
    invoke-virtual {p0, v0}, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->nativeCreateUserFeatureCacheV2([B)J

    .line 246
    .line 247
    .line 248
    move-result-wide v0

    .line 249
    const-wide/16 v2, 0x0

    .line 250
    .line 251
    cmp-long p0, v0, v2

    .line 252
    .line 253
    if-eqz p0, :cond_5

    .line 254
    .line 255
    invoke-static {v0, v1}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 256
    .line 257
    .line 258
    move-result-object v1

    .line 259
    return-object v1

    .line 260
    :cond_5
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 261
    .line 262
    invoke-direct {p0}, Ljava/lang/IllegalStateException;-><init>()V

    .line 263
    .line 264
    .line 265
    throw p0

    .line 266
    :pswitch_4
    iget-object v0, p0, Lhnm;->b:Ljava/lang/Object;

    .line 267
    .line 268
    iget-object p0, p0, Lhnm;->a:Ljava/lang/Object;

    .line 269
    .line 270
    check-cast p0, Lrpv;

    .line 271
    .line 272
    invoke-virtual {p0, v0}, Lrpv;->a(Lrpo;)Lorm;

    .line 273
    .line 274
    .line 275
    move-result-object v1

    .line 276
    return-object v1

    .line 277
    :pswitch_5
    new-instance v0, Liuo;

    .line 278
    .line 279
    iget-object v1, p0, Lhnm;->b:Ljava/lang/Object;

    .line 280
    .line 281
    const/16 v2, 0x11

    .line 282
    .line 283
    invoke-direct {v0, v1, v2}, Liuo;-><init>(Ljava/lang/Object;I)V

    .line 284
    .line 285
    .line 286
    iget-object p0, p0, Lhnm;->a:Ljava/lang/Object;

    .line 287
    .line 288
    invoke-static {v0, p0}, Lorm;->n(Ljava/util/concurrent/Callable;Ljava/util/concurrent/Executor;)Lorm;

    .line 289
    .line 290
    .line 291
    move-result-object v1

    .line 292
    return-object v1

    .line 293
    :pswitch_6
    iget-object v0, p0, Lhnm;->a:Ljava/lang/Object;

    .line 294
    .line 295
    iget-object p0, p0, Lhnm;->b:Ljava/lang/Object;

    .line 296
    .line 297
    new-instance v2, Llgb;

    .line 298
    .line 299
    check-cast p0, Landroid/content/Context;

    .line 300
    .line 301
    check-cast v0, Ljava/lang/String;

    .line 302
    .line 303
    invoke-direct {v2, p0, v0, v1}, Llgb;-><init>(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;)V

    .line 304
    .line 305
    .line 306
    move-object v1, v2

    .line 307
    return-object v1

    .line 308
    :pswitch_7
    iget-object v0, p0, Lhnm;->a:Ljava/lang/Object;

    .line 309
    .line 310
    iget-object p0, p0, Lhnm;->b:Ljava/lang/Object;

    .line 311
    .line 312
    new-instance v1, Llgt;

    .line 313
    .line 314
    check-cast p0, Llgb;

    .line 315
    .line 316
    check-cast v0, Ljava/lang/String;

    .line 317
    .line 318
    const/16 v2, 0x64

    .line 319
    .line 320
    invoke-direct {v1, p0, v0, v2}, Llgt;-><init>(Llgb;Ljava/lang/String;I)V

    .line 321
    .line 322
    .line 323
    goto :goto_4

    .line 324
    :pswitch_8
    iget-object v0, p0, Lhnm;->a:Ljava/lang/Object;

    .line 325
    .line 326
    check-cast v0, Lpsd;

    .line 327
    .line 328
    iget-object v0, v0, Lpsd;->e:Landroid/graphics/Rect;

    .line 329
    .line 330
    iget-object p0, p0, Lhnm;->b:Ljava/lang/Object;

    .line 331
    .line 332
    iget v0, v0, Landroid/graphics/Rect;->bottom:I

    .line 333
    .line 334
    check-cast p0, Landroid/graphics/Point;

    .line 335
    .line 336
    iget p0, p0, Landroid/graphics/Point;->y:I

    .line 337
    .line 338
    sub-int/2addr v0, p0

    .line 339
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 340
    .line 341
    .line 342
    move-result-object v1

    .line 343
    goto :goto_4

    .line 344
    :pswitch_9
    iget-object v0, p0, Lhnm;->a:Ljava/lang/Object;

    .line 345
    .line 346
    iget-object p0, p0, Lhnm;->b:Ljava/lang/Object;

    .line 347
    .line 348
    check-cast p0, Lnrt;

    .line 349
    .line 350
    check-cast v0, Lnsa;

    .line 351
    .line 352
    invoke-virtual {p0, v0}, Lnrt;->b(Lnsa;)Lnsd;

    .line 353
    .line 354
    .line 355
    move-result-object v1

    .line 356
    goto :goto_4

    .line 357
    :pswitch_a
    iget-object v0, p0, Lhnm;->a:Ljava/lang/Object;

    .line 358
    .line 359
    iget-object p0, p0, Lhnm;->b:Ljava/lang/Object;

    .line 360
    .line 361
    new-instance v1, Llgl;

    .line 362
    .line 363
    check-cast p0, Llgt;

    .line 364
    .line 365
    check-cast v0, Ljava/lang/String;

    .line 366
    .line 367
    invoke-direct {v1, p0, v0}, Llgl;-><init>(Llgt;Ljava/lang/String;)V

    .line 368
    .line 369
    .line 370
    goto :goto_4

    .line 371
    :pswitch_b
    iget-object v0, p0, Lhnm;->a:Ljava/lang/Object;

    .line 372
    .line 373
    iget-object p0, p0, Lhnm;->b:Ljava/lang/Object;

    .line 374
    .line 375
    new-instance v1, Llgn;

    .line 376
    .line 377
    check-cast p0, Llgt;

    .line 378
    .line 379
    check-cast v0, Ljava/lang/String;

    .line 380
    .line 381
    invoke-direct {v1, p0, v0}, Llgn;-><init>(Llgt;Ljava/lang/String;)V

    .line 382
    .line 383
    .line 384
    goto :goto_4

    .line 385
    :pswitch_c
    iget-object v0, p0, Lhnm;->a:Ljava/lang/Object;

    .line 386
    .line 387
    iget-object p0, p0, Lhnm;->b:Ljava/lang/Object;

    .line 388
    .line 389
    new-instance v1, Llov;

    .line 390
    .line 391
    check-cast p0, Landroid/content/Context;

    .line 392
    .line 393
    check-cast v0, Llof;

    .line 394
    .line 395
    invoke-direct {v1, p0, v0}, Llov;-><init>(Landroid/content/Context;Llof;)V

    .line 396
    .line 397
    .line 398
    goto :goto_4

    .line 399
    :pswitch_d
    sget-object v0, Lhat;->a:Lxhg;

    .line 400
    .line 401
    sget-object v0, Lhbg;->a:Lomh;

    .line 402
    .line 403
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 404
    .line 405
    .line 406
    move-result-object v0

    .line 407
    check-cast v0, Ljava/lang/String;

    .line 408
    .line 409
    iget-object v1, p0, Lhnm;->a:Ljava/lang/Object;

    .line 410
    .line 411
    sget-object v2, Lxed;->a:Lwyx;

    .line 412
    .line 413
    check-cast v1, Lqnd;

    .line 414
    .line 415
    iget-object v1, v1, Lqnd;->a:Lqno;

    .line 416
    .line 417
    iget-object p0, p0, Lhnm;->b:Ljava/lang/Object;

    .line 418
    .line 419
    check-cast p0, Landroid/content/Context;

    .line 420
    .line 421
    invoke-interface {v1, p0, v0, v2}, Lqno;->d(Landroid/content/Context;Ljava/lang/String;Ljava/util/List;)Lacbh;

    .line 422
    .line 423
    .line 424
    move-result-object v1

    .line 425
    goto :goto_4

    .line 426
    :pswitch_e
    iget-object p0, p0, Lhnm;->b:Ljava/lang/Object;

    .line 427
    .line 428
    new-instance v0, Landroid/widget/FrameLayout;

    .line 429
    .line 430
    check-cast p0, Landroid/content/Context;

    .line 431
    .line 432
    invoke-direct {v0, p0}, Landroid/widget/FrameLayout;-><init>(Landroid/content/Context;)V

    .line 433
    .line 434
    .line 435
    invoke-static {p0}, Landroid/view/LayoutInflater;->from(Landroid/content/Context;)Landroid/view/LayoutInflater;

    .line 436
    .line 437
    .line 438
    move-result-object p0

    .line 439
    const v1, 0x7f0e0734

    .line 440
    .line 441
    .line 442
    invoke-virtual {p0, v1, v0, v2}, Landroid/view/LayoutInflater;->inflate(ILandroid/view/ViewGroup;Z)Landroid/view/View;

    .line 443
    .line 444
    .line 445
    move-result-object v1

    .line 446
    :cond_6
    :goto_4
    return-object v1

    .line 447
    :pswitch_data_0
    .packed-switch 0x0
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
