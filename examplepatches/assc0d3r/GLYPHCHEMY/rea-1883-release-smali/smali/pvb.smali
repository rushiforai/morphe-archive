.class public final synthetic Lpvb;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lwsj;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Lpvb;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lpvb;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final get()Ljava/lang/Object;
    .locals 9

    .line 1
    iget v0, p0, Lpvb;->$cid:I

    .line 2
    .line 3
    const-class v1, Ljava/lang/String;

    .line 4
    .line 5
    const-string v2, "asr_start_type"

    .line 6
    .line 7
    const-class v3, Ljava/lang/Boolean;

    .line 8
    .line 9
    const-string v4, "is_speech_enhancement_enabled"

    .line 10
    .line 11
    const/4 v5, 0x1

    .line 12
    const/4 v6, 0x2

    .line 13
    const/4 v7, 0x0

    .line 14
    packed-switch v0, :pswitch_data_0

    .line 15
    .line 16
    .line 17
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 18
    .line 19
    const/16 v1, 0x1e

    .line 20
    .line 21
    if-ge v0, v1, :cond_2

    .line 22
    .line 23
    sget-object p0, Lwpr;->a:Lwpr;

    .line 24
    .line 25
    return-object p0

    .line 26
    :pswitch_0
    iget-object p0, p0, Lpvb;->a:Ljava/lang/Object;

    .line 27
    .line 28
    return-object p0

    .line 29
    :pswitch_1
    iget-object p0, p0, Lpvb;->a:Ljava/lang/Object;

    .line 30
    .line 31
    check-cast p0, Luug;

    .line 32
    .line 33
    iget-object p0, p0, Luug;->a:Lwsj;

    .line 34
    .line 35
    invoke-interface {p0}, Lwsj;->get()Ljava/lang/Object;

    .line 36
    .line 37
    .line 38
    move-result-object p0

    .line 39
    check-cast p0, Ljava/lang/String;

    .line 40
    .line 41
    invoke-static {p0}, Ljava/lang/Double;->valueOf(Ljava/lang/String;)Ljava/lang/Double;

    .line 42
    .line 43
    .line 44
    move-result-object p0

    .line 45
    invoke-virtual {p0}, Ljava/lang/Double;->longValue()J

    .line 46
    .line 47
    .line 48
    move-result-wide v0

    .line 49
    invoke-static {v0, v1}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 50
    .line 51
    .line 52
    move-result-object p0

    .line 53
    return-object p0

    .line 54
    :pswitch_2
    iget-object p0, p0, Lpvb;->a:Ljava/lang/Object;

    .line 55
    .line 56
    check-cast p0, Luud;

    .line 57
    .line 58
    iget-object p0, p0, Luud;->a:Lwsj;

    .line 59
    .line 60
    invoke-interface {p0}, Lwsj;->get()Ljava/lang/Object;

    .line 61
    .line 62
    .line 63
    move-result-object p0

    .line 64
    check-cast p0, Ljava/lang/String;

    .line 65
    .line 66
    invoke-static {p0}, Ljava/lang/Double;->valueOf(Ljava/lang/String;)Ljava/lang/Double;

    .line 67
    .line 68
    .line 69
    move-result-object p0

    .line 70
    return-object p0

    .line 71
    :pswitch_3
    iget-object p0, p0, Lpvb;->a:Ljava/lang/Object;

    .line 72
    .line 73
    check-cast p0, Landroid/content/Context;

    .line 74
    .line 75
    const-string v0, "primes"

    .line 76
    .line 77
    invoke-virtual {p0, v0, v7}, Landroid/content/Context;->getSharedPreferences(Ljava/lang/String;I)Landroid/content/SharedPreferences;

    .line 78
    .line 79
    .line 80
    move-result-object p0

    .line 81
    return-object p0

    .line 82
    :pswitch_4
    iget-object p0, p0, Lpvb;->a:Ljava/lang/Object;

    .line 83
    .line 84
    new-instance v0, Ljava/io/File;

    .line 85
    .line 86
    check-cast p0, Landroid/content/Context;

    .line 87
    .line 88
    invoke-virtual {p0}, Landroid/content/Context;->getFilesDir()Ljava/io/File;

    .line 89
    .line 90
    .line 91
    move-result-object p0

    .line 92
    const-string v1, "superpacks"

    .line 93
    .line 94
    invoke-direct {v0, p0, v1}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 95
    .line 96
    .line 97
    move-object p0, v0

    .line 98
    return-object p0

    .line 99
    :pswitch_5
    sget-object v0, Ltil;->a:Lxhg;

    .line 100
    .line 101
    iget-object p0, p0, Lpvb;->a:Ljava/lang/Object;

    .line 102
    .line 103
    invoke-interface {p0}, Ljava/util/Map;->values()Ljava/util/Collection;

    .line 104
    .line 105
    .line 106
    move-result-object p0

    .line 107
    invoke-static {p0}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 108
    .line 109
    .line 110
    move-result-object p0

    .line 111
    new-instance v0, Ltcj;

    .line 112
    .line 113
    const/16 v1, 0xb

    .line 114
    .line 115
    invoke-direct {v0, v1}, Ltcj;-><init>(I)V

    .line 116
    .line 117
    .line 118
    invoke-interface {p0, v0}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 119
    .line 120
    .line 121
    move-result-object p0

    .line 122
    sget-object v0, Lwwd;->b:Lj$/util/stream/Collector;

    .line 123
    .line 124
    invoke-interface {p0, v0}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 125
    .line 126
    .line 127
    move-result-object p0

    .line 128
    check-cast p0, Lxaf;

    .line 129
    .line 130
    return-object p0

    .line 131
    :pswitch_6
    const/4 v0, 0x3

    .line 132
    new-array v0, v0, [Lvqa;

    .line 133
    .line 134
    new-instance v8, Lvqa;

    .line 135
    .line 136
    invoke-direct {v8, v4, v3}, Lvqa;-><init>(Ljava/lang/String;Ljava/lang/Class;)V

    .line 137
    .line 138
    .line 139
    aput-object v8, v0, v7

    .line 140
    .line 141
    new-instance v3, Lvqa;

    .line 142
    .line 143
    invoke-direct {v3, v2, v1}, Lvqa;-><init>(Ljava/lang/String;Ljava/lang/Class;)V

    .line 144
    .line 145
    .line 146
    aput-object v3, v0, v5

    .line 147
    .line 148
    new-instance v2, Lvqa;

    .line 149
    .line 150
    const-string v3, "asr_error_type"

    .line 151
    .line 152
    invoke-direct {v2, v3, v1}, Lvqa;-><init>(Ljava/lang/String;Ljava/lang/Class;)V

    .line 153
    .line 154
    .line 155
    aput-object v2, v0, v6

    .line 156
    .line 157
    iget-object p0, p0, Lpvb;->a:Ljava/lang/Object;

    .line 158
    .line 159
    check-cast p0, Ltdz;

    .line 160
    .line 161
    iget-object p0, p0, Ltdz;->a:Ljava/lang/Object;

    .line 162
    .line 163
    check-cast p0, Lvqe;

    .line 164
    .line 165
    const-string v1, "/client_streamz/gboard_android/smart_dictation/asr_soda_event_asr_state"

    .line 166
    .line 167
    invoke-virtual {p0, v1, v0}, Lvqe;->c(Ljava/lang/String;[Lvqa;)Lvqc;

    .line 168
    .line 169
    .line 170
    move-result-object p0

    .line 171
    invoke-virtual {p0}, Lvqc;->a()V

    .line 172
    .line 173
    .line 174
    return-object p0

    .line 175
    :pswitch_7
    new-array v0, v6, [Lvqa;

    .line 176
    .line 177
    new-instance v6, Lvqa;

    .line 178
    .line 179
    invoke-direct {v6, v4, v3}, Lvqa;-><init>(Ljava/lang/String;Ljava/lang/Class;)V

    .line 180
    .line 181
    .line 182
    aput-object v6, v0, v7

    .line 183
    .line 184
    new-instance v3, Lvqa;

    .line 185
    .line 186
    invoke-direct {v3, v2, v1}, Lvqa;-><init>(Ljava/lang/String;Ljava/lang/Class;)V

    .line 187
    .line 188
    .line 189
    aput-object v3, v0, v5

    .line 190
    .line 191
    iget-object p0, p0, Lpvb;->a:Ljava/lang/Object;

    .line 192
    .line 193
    check-cast p0, Ltdz;

    .line 194
    .line 195
    iget-object p0, p0, Ltdz;->a:Ljava/lang/Object;

    .line 196
    .line 197
    check-cast p0, Lvqe;

    .line 198
    .line 199
    const-string v1, "/client_streamz/gboard_android/smart_dictation/asr_soda_event_final_result"

    .line 200
    .line 201
    invoke-virtual {p0, v1, v0}, Lvqe;->c(Ljava/lang/String;[Lvqa;)Lvqc;

    .line 202
    .line 203
    .line 204
    move-result-object p0

    .line 205
    invoke-virtual {p0}, Lvqc;->a()V

    .line 206
    .line 207
    .line 208
    return-object p0

    .line 209
    :pswitch_8
    iget-object p0, p0, Lpvb;->a:Ljava/lang/Object;

    .line 210
    .line 211
    new-array v0, v7, [Lvqa;

    .line 212
    .line 213
    check-cast p0, Ltdz;

    .line 214
    .line 215
    iget-object p0, p0, Ltdz;->a:Ljava/lang/Object;

    .line 216
    .line 217
    check-cast p0, Lvqe;

    .line 218
    .line 219
    const-string v1, "/client_streamz/gboard_android/smart_dictation/corrections_expired"

    .line 220
    .line 221
    invoke-virtual {p0, v1, v0}, Lvqe;->c(Ljava/lang/String;[Lvqa;)Lvqc;

    .line 222
    .line 223
    .line 224
    move-result-object p0

    .line 225
    invoke-virtual {p0}, Lvqc;->a()V

    .line 226
    .line 227
    .line 228
    return-object p0

    .line 229
    :pswitch_9
    iget-object p0, p0, Lpvb;->a:Ljava/lang/Object;

    .line 230
    .line 231
    new-array v0, v7, [Lvqa;

    .line 232
    .line 233
    check-cast p0, Ltdz;

    .line 234
    .line 235
    iget-object p0, p0, Ltdz;->a:Ljava/lang/Object;

    .line 236
    .line 237
    check-cast p0, Lvqe;

    .line 238
    .line 239
    const-string v1, "/client_streamz/gboard_android/smart_dictation/corrections_cached"

    .line 240
    .line 241
    invoke-virtual {p0, v1, v0}, Lvqe;->c(Ljava/lang/String;[Lvqa;)Lvqc;

    .line 242
    .line 243
    .line 244
    move-result-object p0

    .line 245
    invoke-virtual {p0}, Lvqc;->a()V

    .line 246
    .line 247
    .line 248
    return-object p0

    .line 249
    :pswitch_a
    iget-object p0, p0, Lpvb;->a:Ljava/lang/Object;

    .line 250
    .line 251
    check-cast p0, Lj$/util/concurrent/ConcurrentLinkedQueue;

    .line 252
    .line 253
    invoke-virtual {p0}, Lj$/util/concurrent/ConcurrentLinkedQueue;->poll()Ljava/lang/Object;

    .line 254
    .line 255
    .line 256
    move-result-object p0

    .line 257
    check-cast p0, Lspx;

    .line 258
    .line 259
    return-object p0

    .line 260
    :pswitch_b
    sget-object v0, Lsle;->a:Lxhg;

    .line 261
    .line 262
    new-instance v0, Lrxm;

    .line 263
    .line 264
    const-string v1, "WebViewCompat.getCurrentWebViewPackage"

    .line 265
    .line 266
    invoke-direct {v0, v1}, Lrxm;-><init>(Ljava/lang/String;)V

    .line 267
    .line 268
    .line 269
    iget-object p0, p0, Lpvb;->a:Ljava/lang/Object;

    .line 270
    .line 271
    const-string v1, "PackageUtil.java"

    .line 272
    .line 273
    :try_start_0
    sget v2, Lcrg;->a:I

    .line 274
    .line 275
    invoke-static {}, Lk$$ExternalSyntheticApiModelOutline1;->m()Landroid/content/pm/PackageInfo;

    .line 276
    .line 277
    .line 278
    move-result-object v2
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 279
    if-nez v2, :cond_0

    .line 280
    .line 281
    const/4 v2, 0x0

    .line 282
    :try_start_1
    const-string v3, "android.webkit.WebViewUpdateService"

    .line 283
    .line 284
    invoke-static {v3}, Ljava/lang/Class;->forName(Ljava/lang/String;)Ljava/lang/Class;

    .line 285
    .line 286
    .line 287
    move-result-object v3

    .line 288
    const-string v4, "getCurrentWebViewPackageName"

    .line 289
    .line 290
    invoke-virtual {v3, v4, v2}, Ljava/lang/Class;->getMethod(Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;

    .line 291
    .line 292
    .line 293
    move-result-object v3

    .line 294
    invoke-virtual {v3, v2, v2}, Ljava/lang/reflect/Method;->invoke(Ljava/lang/Object;[Ljava/lang/Object;)Ljava/lang/Object;

    .line 295
    .line 296
    .line 297
    move-result-object v3

    .line 298
    check-cast v3, Ljava/lang/String;
    :try_end_1
    .catch Ljava/lang/ClassNotFoundException; {:try_start_1 .. :try_end_1} :catch_0
    .catch Ljava/lang/IllegalAccessException; {:try_start_1 .. :try_end_1} :catch_0
    .catch Ljava/lang/reflect/InvocationTargetException; {:try_start_1 .. :try_end_1} :catch_0
    .catch Ljava/lang/NoSuchMethodException; {:try_start_1 .. :try_end_1} :catch_0
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 299
    .line 300
    if-eqz v3, :cond_0

    .line 301
    .line 302
    :try_start_2
    check-cast p0, Landroid/content/Context;

    .line 303
    .line 304
    invoke-virtual {p0}, Landroid/content/Context;->getPackageManager()Landroid/content/pm/PackageManager;

    .line 305
    .line 306
    .line 307
    move-result-object p0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 308
    :try_start_3
    invoke-virtual {p0, v3, v7}, Landroid/content/pm/PackageManager;->getPackageInfo(Ljava/lang/String;I)Landroid/content/pm/PackageInfo;

    .line 309
    .line 310
    .line 311
    move-result-object p0
    :try_end_3
    .catch Landroid/content/pm/PackageManager$NameNotFoundException; {:try_start_3 .. :try_end_3} :catch_0
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 312
    goto :goto_0

    .line 313
    :catch_0
    :cond_0
    move-object p0, v2

    .line 314
    :goto_0
    :try_start_4
    sget-object v2, Lsle;->a:Lxhg;

    .line 315
    .line 316
    invoke-virtual {v2}, Lxgw;->b()Lxhu;

    .line 317
    .line 318
    .line 319
    move-result-object v2

    .line 320
    check-cast v2, Lxhd;

    .line 321
    .line 322
    const-string v3, "com/google/android/libraries/inputmethod/utils/PackageUtil"

    .line 323
    .line 324
    const-string v4, "getWebviewOrChromeVersion"

    .line 325
    .line 326
    const/16 v5, 0x7d

    .line 327
    .line 328
    invoke-interface {v2, v3, v4, v5, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 329
    .line 330
    .line 331
    move-result-object v1

    .line 332
    check-cast v1, Lxhd;

    .line 333
    .line 334
    const-string v2, "getWebviewOrChromeVersion: %s"

    .line 335
    .line 336
    invoke-interface {v1, v2, p0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_0

    .line 337
    .line 338
    .line 339
    invoke-virtual {v0}, Lrxm;->close()V

    .line 340
    .line 341
    .line 342
    return-object p0

    .line 343
    :catchall_0
    move-exception p0

    .line 344
    :try_start_5
    invoke-virtual {v0}, Lrxm;->close()V
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_1

    .line 345
    .line 346
    .line 347
    goto :goto_1

    .line 348
    :catchall_1
    move-exception v0

    .line 349
    invoke-virtual {p0, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 350
    .line 351
    .line 352
    :goto_1
    throw p0

    .line 353
    :pswitch_c
    sget-object v0, Lskm;->a:Lxhg;

    .line 354
    .line 355
    iget-object p0, p0, Lpvb;->a:Ljava/lang/Object;

    .line 356
    .line 357
    check-cast p0, Landroid/content/Context;

    .line 358
    .line 359
    invoke-virtual {p0}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 360
    .line 361
    .line 362
    move-result-object p0

    .line 363
    const-class v0, Landroid/os/UserManager;

    .line 364
    .line 365
    invoke-virtual {p0, v0}, Landroid/content/Context;->getSystemService(Ljava/lang/Class;)Ljava/lang/Object;

    .line 366
    .line 367
    .line 368
    move-result-object p0

    .line 369
    check-cast p0, Landroid/os/UserManager;

    .line 370
    .line 371
    invoke-static {p0}, Lgx$$ExternalSyntheticApiModelOutline1;->m(Landroid/os/UserManager;)Z

    .line 372
    .line 373
    .line 374
    move-result p0

    .line 375
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 376
    .line 377
    .line 378
    move-result-object p0

    .line 379
    return-object p0

    .line 380
    :pswitch_d
    iget-object p0, p0, Lpvb;->a:Ljava/lang/Object;

    .line 381
    .line 382
    check-cast p0, Landroid/content/Context;

    .line 383
    .line 384
    const-string v0, "audio"

    .line 385
    .line 386
    invoke-virtual {p0, v0}, Landroid/content/Context;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    .line 387
    .line 388
    .line 389
    move-result-object p0

    .line 390
    check-cast p0, Landroid/media/AudioManager;

    .line 391
    .line 392
    return-object p0

    .line 393
    :pswitch_e
    sget-object v0, Lqnu;->a:Lxhg;

    .line 394
    .line 395
    iget-object p0, p0, Lpvb;->a:Ljava/lang/Object;

    .line 396
    .line 397
    check-cast p0, Landroid/content/Context;

    .line 398
    .line 399
    invoke-static {p0}, Lskm;->f(Landroid/content/Context;)Ljava/lang/String;

    .line 400
    .line 401
    .line 402
    move-result-object p0

    .line 403
    new-array v0, v6, [Ljava/lang/Object;

    .line 404
    .line 405
    sget-object v1, Landroid/os/Build$VERSION;->RELEASE:Ljava/lang/String;

    .line 406
    .line 407
    aput-object v1, v0, v7

    .line 408
    .line 409
    aput-object p0, v0, v5

    .line 410
    .line 411
    sget-object p0, Ljava/util/Locale;->US:Ljava/util/Locale;

    .line 412
    .line 413
    const-string v1, "Mozilla/5.0 (Linux; U; Android %s) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/51.0.2704.81 Version/4.0 Safari/537.36 GBoard_Android GKB/%s"

    .line 414
    .line 415
    invoke-static {p0, v1, v0}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 416
    .line 417
    .line 418
    move-result-object p0

    .line 419
    goto :goto_3

    .line 420
    :pswitch_f
    iget-object p0, p0, Lpvb;->a:Ljava/lang/Object;

    .line 421
    .line 422
    check-cast p0, Landroid/content/Context;

    .line 423
    .line 424
    invoke-static {p0}, Lpxn;->b(Landroid/content/Context;)Z

    .line 425
    .line 426
    .line 427
    move-result p0

    .line 428
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 429
    .line 430
    .line 431
    move-result-object p0

    .line 432
    goto :goto_3

    .line 433
    :pswitch_10
    iget-object p0, p0, Lpvb;->a:Ljava/lang/Object;

    .line 434
    .line 435
    check-cast p0, Lpux;

    .line 436
    .line 437
    invoke-virtual {p0}, Lpux;->ak()Lptl;

    .line 438
    .line 439
    .line 440
    move-result-object p0

    .line 441
    invoke-virtual {p0}, Lptl;->u()Landroid/graphics/Rect;

    .line 442
    .line 443
    .line 444
    move-result-object p0

    .line 445
    goto :goto_3

    .line 446
    :pswitch_11
    iget-object p0, p0, Lpvb;->a:Ljava/lang/Object;

    .line 447
    .line 448
    check-cast p0, Lpux;

    .line 449
    .line 450
    invoke-virtual {p0}, Lpux;->ak()Lptl;

    .line 451
    .line 452
    .line 453
    move-result-object p0

    .line 454
    invoke-virtual {p0}, Lptl;->w()Landroid/graphics/Rect;

    .line 455
    .line 456
    .line 457
    move-result-object p0

    .line 458
    goto :goto_3

    .line 459
    :pswitch_12
    iget-object p0, p0, Lpvb;->a:Ljava/lang/Object;

    .line 460
    .line 461
    move-object v0, p0

    .line 462
    check-cast v0, Lpvc;

    .line 463
    .line 464
    iget-boolean v1, v0, Lpvc;->z:Z

    .line 465
    .line 466
    if-eqz v1, :cond_1

    .line 467
    .line 468
    iget-object p0, v0, Lpvc;->l:Lptv;

    .line 469
    .line 470
    invoke-virtual {p0}, Lptv;->I()Landroid/content/Context;

    .line 471
    .line 472
    .line 473
    move-result-object p0

    .line 474
    invoke-static {p0}, Lpvr;->g(Landroid/content/Context;)I

    .line 475
    .line 476
    .line 477
    move-result p0

    .line 478
    goto :goto_2

    .line 479
    :cond_1
    check-cast p0, Lpux;

    .line 480
    .line 481
    invoke-virtual {p0}, Lpux;->ak()Lptl;

    .line 482
    .line 483
    .line 484
    move-result-object p0

    .line 485
    invoke-virtual {p0}, Lptl;->g()I

    .line 486
    .line 487
    .line 488
    move-result p0

    .line 489
    :goto_2
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 490
    .line 491
    .line 492
    move-result-object p0

    .line 493
    goto :goto_3

    .line 494
    :pswitch_13
    iget-object p0, p0, Lpvb;->a:Ljava/lang/Object;

    .line 495
    .line 496
    check-cast p0, Lpux;

    .line 497
    .line 498
    invoke-virtual {p0}, Lpux;->ak()Lptl;

    .line 499
    .line 500
    .line 501
    move-result-object p0

    .line 502
    invoke-virtual {p0}, Lptl;->v()Landroid/graphics/Rect;

    .line 503
    .line 504
    .line 505
    move-result-object p0

    .line 506
    goto :goto_3

    .line 507
    :cond_2
    iget-object p0, p0, Lpvb;->a:Ljava/lang/Object;

    .line 508
    .line 509
    check-cast p0, Landroid/content/Context;

    .line 510
    .line 511
    invoke-virtual {p0}, Landroid/content/Context;->getPackageManager()Landroid/content/pm/PackageManager;

    .line 512
    .line 513
    .line 514
    move-result-object v0

    .line 515
    invoke-virtual {p0}, Landroid/content/Context;->getPackageName()Ljava/lang/String;

    .line 516
    .line 517
    .line 518
    move-result-object p0

    .line 519
    :try_start_6
    invoke-static {v0, p0}, La$$ExternalSyntheticApiModelOutline0;->m(Landroid/content/pm/PackageManager;Ljava/lang/String;)Landroid/content/pm/InstallSourceInfo;

    .line 520
    .line 521
    .line 522
    move-result-object p0

    .line 523
    invoke-static {p0}, La$$ExternalSyntheticApiModelOutline0;->m(Landroid/content/pm/InstallSourceInfo;)Ljava/lang/String;

    .line 524
    .line 525
    .line 526
    move-result-object p0

    .line 527
    invoke-static {p0}, Lwrk;->h(Ljava/lang/Object;)Lwrk;

    .line 528
    .line 529
    .line 530
    move-result-object p0
    :try_end_6
    .catch Landroid/content/pm/PackageManager$NameNotFoundException; {:try_start_6 .. :try_end_6} :catch_1

    .line 531
    goto :goto_3

    .line 532
    :catch_1
    sget-object p0, Lwpr;->a:Lwpr;

    .line 533
    .line 534
    :goto_3
    return-object p0

    .line 535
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
