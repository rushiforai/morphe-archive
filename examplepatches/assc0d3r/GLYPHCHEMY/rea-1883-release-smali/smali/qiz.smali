.class public final synthetic Lqiz;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;

.field public final synthetic b:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Lacid;Labzi;I)V
    .locals 0

    .line 1
    iput p3, p0, Lqiz;->$cid:I

    .line 2
    .line 3
    iput-object p2, p0, Lqiz;->a:Ljava/lang/Object;

    .line 4
    .line 5
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    iput-object p1, p0, Lqiz;->b:Ljava/lang/Object;

    .line 9
    .line 10
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 11
    .line 12
    .line 13
    return-void
.end method

.method public constructor <init>(Lacid;Labzt;I)V
    .locals 0

    .line 16
    iput p3, p0, Lqiz;->$cid:I

    iput-object p2, p0, Lqiz;->a:Ljava/lang/Object;

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Lqiz;->b:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public constructor <init>(Lacid;Ljava/io/InputStream;I)V
    .locals 0

    .line 17
    iput p3, p0, Lqiz;->$cid:I

    iput-object p2, p0, Lqiz;->b:Ljava/lang/Object;

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Lqiz;->a:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;I)V
    .locals 0

    .line 15
    iput p3, p0, Lqiz;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lqiz;->a:Ljava/lang/Object;

    iput-object p2, p0, Lqiz;->b:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V
    .locals 0

    .line 14
    iput p3, p0, Lqiz;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lqiz;->b:Ljava/lang/Object;

    iput-object p2, p0, Lqiz;->a:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final run()V
    .locals 18

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    iget v0, v1, Lqiz;->$cid:I

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    const/4 v3, 0x0

    .line 7
    const/4 v4, 0x1

    .line 8
    packed-switch v0, :pswitch_data_0

    .line 9
    .line 10
    .line 11
    iget-object v0, v1, Lqiz;->b:Ljava/lang/Object;

    .line 12
    .line 13
    iget-object v1, v1, Lqiz;->a:Ljava/lang/Object;

    .line 14
    .line 15
    check-cast v1, Lacid;

    .line 16
    .line 17
    iget-object v1, v1, Lacid;->f:Lachb;

    .line 18
    .line 19
    check-cast v0, Ljava/io/InputStream;

    .line 20
    .line 21
    invoke-interface {v1, v0}, Lachb;->n(Ljava/io/InputStream;)V

    .line 22
    .line 23
    .line 24
    return-void

    .line 25
    :pswitch_0
    iget-object v0, v1, Lqiz;->a:Ljava/lang/Object;

    .line 26
    .line 27
    iget-object v1, v1, Lqiz;->b:Ljava/lang/Object;

    .line 28
    .line 29
    check-cast v1, Lacid;

    .line 30
    .line 31
    iget-object v1, v1, Lacid;->f:Lachb;

    .line 32
    .line 33
    check-cast v0, Labzt;

    .line 34
    .line 35
    invoke-interface {v1, v0}, Lachb;->j(Labzt;)V

    .line 36
    .line 37
    .line 38
    return-void

    .line 39
    :pswitch_1
    iget-object v0, v1, Lqiz;->a:Ljava/lang/Object;

    .line 40
    .line 41
    iget-object v1, v1, Lqiz;->b:Ljava/lang/Object;

    .line 42
    .line 43
    check-cast v1, Lacid;

    .line 44
    .line 45
    iget-object v1, v1, Lacid;->f:Lachb;

    .line 46
    .line 47
    invoke-interface {v1, v0}, Lachb;->h(Labzi;)V

    .line 48
    .line 49
    .line 50
    return-void

    .line 51
    :pswitch_2
    iget-object v0, v1, Lqiz;->a:Ljava/lang/Object;

    .line 52
    .line 53
    iget-object v1, v1, Lqiz;->b:Ljava/lang/Object;

    .line 54
    .line 55
    check-cast v1, Lacfi;

    .line 56
    .line 57
    check-cast v0, Lacdg;

    .line 58
    .line 59
    invoke-virtual {v1, v0}, Lacfi;->b(Lacdg;)V

    .line 60
    .line 61
    .line 62
    return-void

    .line 63
    :pswitch_3
    iget-object v0, v1, Lqiz;->a:Ljava/lang/Object;

    .line 64
    .line 65
    iget-object v1, v1, Lqiz;->b:Ljava/lang/Object;

    .line 66
    .line 67
    check-cast v1, Lacfi;

    .line 68
    .line 69
    check-cast v0, Lacdg;

    .line 70
    .line 71
    invoke-virtual {v1, v0}, Lacfi;->b(Lacdg;)V

    .line 72
    .line 73
    .line 74
    return-void

    .line 75
    :pswitch_4
    iget-object v0, v1, Lqiz;->a:Ljava/lang/Object;

    .line 76
    .line 77
    check-cast v0, Lvcz;

    .line 78
    .line 79
    iget-object v0, v0, Lvcz;->c:Landroid/content/Context;

    .line 80
    .line 81
    invoke-static {v0}, Lvfd;->a(Landroid/content/Context;)Ljava/util/Map;

    .line 82
    .line 83
    .line 84
    move-result-object v0

    .line 85
    iget-object v1, v1, Lqiz;->b:Ljava/lang/Object;

    .line 86
    .line 87
    invoke-interface {v0, v1}, Ljava/util/Map;->containsKey(Ljava/lang/Object;)Z

    .line 88
    .line 89
    .line 90
    move-result v0

    .line 91
    if-nez v0, :cond_16

    .line 92
    .line 93
    check-cast v1, Ljava/lang/String;

    .line 94
    .line 95
    const-string v0, "Config package "

    .line 96
    .line 97
    const-string v2, " cannot use FILE backing without declarative registration. See go/phenotype-android-integration#phenotype for more information. This will lead to stale flags."

    .line 98
    .line 99
    invoke-static {v1, v0, v2}, La;->cf(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 100
    .line 101
    .line 102
    move-result-object v0

    .line 103
    const-string v1, "FilePhenotypeFlags"

    .line 104
    .line 105
    invoke-static {v1, v0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 106
    .line 107
    .line 108
    return-void

    .line 109
    :pswitch_5
    iget-object v0, v1, Lqiz;->b:Ljava/lang/Object;

    .line 110
    .line 111
    :try_start_0
    invoke-static {v0}, Lxku;->as(Ljava/util/concurrent/Future;)Ljava/lang/Object;
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    .line 112
    .line 113
    .line 114
    return-void

    .line 115
    :catch_0
    move-exception v0

    .line 116
    iget-object v1, v1, Lqiz;->a:Ljava/lang/Object;

    .line 117
    .line 118
    new-instance v2, Ljava/lang/StringBuilder;

    .line 119
    .line 120
    const-string v3, "Failed to store account on flag read for: "

    .line 121
    .line 122
    invoke-direct {v2, v3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 123
    .line 124
    .line 125
    check-cast v1, Lvfa;

    .line 126
    .line 127
    iget-object v1, v1, Lvfa;->c:Ljava/lang/String;

    .line 128
    .line 129
    invoke-virtual {v2, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 130
    .line 131
    .line 132
    const-string v1, " which may lead to stale flags."

    .line 133
    .line 134
    invoke-virtual {v2, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 135
    .line 136
    .line 137
    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 138
    .line 139
    .line 140
    move-result-object v1

    .line 141
    const-string v2, "FlagStore"

    .line 142
    .line 143
    invoke-static {v2, v1, v0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 144
    .line 145
    .line 146
    return-void

    .line 147
    :pswitch_6
    iget-object v0, v1, Lqiz;->b:Ljava/lang/Object;

    .line 148
    .line 149
    check-cast v0, Lwrk;

    .line 150
    .line 151
    invoke-virtual {v0}, Lwrk;->f()Z

    .line 152
    .line 153
    .line 154
    move-result v2

    .line 155
    iget-object v5, v1, Lqiz;->a:Ljava/lang/Object;

    .line 156
    .line 157
    if-eqz v2, :cond_0

    .line 158
    .line 159
    invoke-virtual {v0}, Lwrk;->b()Ljava/lang/Object;

    .line 160
    .line 161
    .line 162
    move-result-object v0

    .line 163
    check-cast v0, Lactd;

    .line 164
    .line 165
    invoke-interface {v0}, Lactd;->get()Ljava/lang/Object;

    .line 166
    .line 167
    .line 168
    move-result-object v0

    .line 169
    check-cast v0, Ljava/lang/Boolean;

    .line 170
    .line 171
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 172
    .line 173
    .line 174
    move-result v0

    .line 175
    if-eqz v0, :cond_16

    .line 176
    .line 177
    :cond_0
    monitor-enter v5

    .line 178
    :try_start_1
    move-object v0, v5

    .line 179
    check-cast v0, Luyf;

    .line 180
    .line 181
    iput-boolean v4, v0, Luyf;->a:Z

    .line 182
    .line 183
    move-object v0, v5

    .line 184
    check-cast v0, Luyf;

    .line 185
    .line 186
    iget-object v0, v0, Luyf;->b:Landroid/app/Activity;

    .line 187
    .line 188
    if-eqz v0, :cond_1

    .line 189
    .line 190
    move-object v1, v5

    .line 191
    check-cast v1, Luyf;

    .line 192
    .line 193
    invoke-virtual {v1, v0}, Luyf;->c(Landroid/app/Activity;)V

    .line 194
    .line 195
    .line 196
    :cond_1
    move-object v0, v5

    .line 197
    check-cast v0, Luyf;

    .line 198
    .line 199
    iput-object v3, v0, Luyf;->b:Landroid/app/Activity;

    .line 200
    .line 201
    monitor-exit v5

    .line 202
    return-void

    .line 203
    :goto_0
    monitor-exit v5
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 204
    throw v0

    .line 205
    :catchall_0
    move-exception v0

    .line 206
    goto :goto_0

    .line 207
    :pswitch_7
    iget-object v0, v1, Lqiz;->a:Ljava/lang/Object;

    .line 208
    .line 209
    check-cast v0, Luso;

    .line 210
    .line 211
    iget v0, v0, Luso;->a:I

    .line 212
    .line 213
    if-eqz v0, :cond_2

    .line 214
    .line 215
    invoke-static {v0}, Landroid/os/Process;->setThreadPriority(I)V

    .line 216
    .line 217
    .line 218
    :cond_2
    iget-object v0, v1, Lqiz;->b:Ljava/lang/Object;

    .line 219
    .line 220
    invoke-interface {v0}, Ljava/lang/Runnable;->run()V

    .line 221
    .line 222
    .line 223
    return-void

    .line 224
    :pswitch_8
    iget-object v0, v1, Lqiz;->b:Ljava/lang/Object;

    .line 225
    .line 226
    iget-object v1, v1, Lqiz;->a:Ljava/lang/Object;

    .line 227
    .line 228
    invoke-interface {v1, v0}, Luen;->a(Ljava/lang/Object;)V

    .line 229
    .line 230
    .line 231
    return-void

    .line 232
    :pswitch_9
    iget-object v0, v1, Lqiz;->a:Ljava/lang/Object;

    .line 233
    .line 234
    iget-object v1, v1, Lqiz;->b:Ljava/lang/Object;

    .line 235
    .line 236
    check-cast v1, Lucv;

    .line 237
    .line 238
    check-cast v0, Landroid/net/Uri;

    .line 239
    .line 240
    invoke-virtual {v1, v0}, Lucv;->b(Landroid/net/Uri;)Lycb;

    .line 241
    .line 242
    .line 243
    return-void

    .line 244
    :pswitch_a
    sget-object v0, Ltai;->a:Lxhg;

    .line 245
    .line 246
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 247
    .line 248
    .line 249
    move-result-object v0

    .line 250
    check-cast v0, Lxhd;

    .line 251
    .line 252
    const-string v2, "com/google/android/libraries/inputmethod/voice/smartdictation/service/keyboardui/KeyboardUiManagerImpl"

    .line 253
    .line 254
    const-string v3, "onDictationLocaleChanged"

    .line 255
    .line 256
    const/16 v4, 0xd8

    .line 257
    .line 258
    const-string v5, "KeyboardUiManagerImpl.java"

    .line 259
    .line 260
    invoke-interface {v0, v2, v3, v4, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 261
    .line 262
    .line 263
    move-result-object v0

    .line 264
    check-cast v0, Lxhd;

    .line 265
    .line 266
    const-string v2, "#onDictationLocaleChanged: %s [SD]"

    .line 267
    .line 268
    iget-object v3, v1, Lqiz;->b:Ljava/lang/Object;

    .line 269
    .line 270
    invoke-interface {v0, v2, v3}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 271
    .line 272
    .line 273
    iget-object v0, v1, Lqiz;->a:Ljava/lang/Object;

    .line 274
    .line 275
    check-cast v0, Ltai;

    .line 276
    .line 277
    iget-object v1, v0, Ltai;->i:Ltas;

    .line 278
    .line 279
    check-cast v3, Ltjn;

    .line 280
    .line 281
    invoke-virtual {v1, v3}, Ltas;->g(Ltjn;)V

    .line 282
    .line 283
    .line 284
    invoke-virtual {v0}, Ltai;->H()V

    .line 285
    .line 286
    .line 287
    return-void

    .line 288
    :pswitch_b
    iget-object v0, v1, Lqiz;->a:Ljava/lang/Object;

    .line 289
    .line 290
    check-cast v0, Lvon;

    .line 291
    .line 292
    iget-object v2, v0, Lvon;->c:Ljava/lang/Object;

    .line 293
    .line 294
    check-cast v2, Ljava/util/concurrent/atomic/AtomicLong;

    .line 295
    .line 296
    invoke-virtual {v2}, Ljava/util/concurrent/atomic/AtomicLong;->decrementAndGet()J

    .line 297
    .line 298
    .line 299
    iget-object v0, v0, Lvon;->e:Ljava/lang/Object;

    .line 300
    .line 301
    iget-object v1, v1, Lqiz;->b:Ljava/lang/Object;

    .line 302
    .line 303
    check-cast v0, Ljava/util/concurrent/atomic/AtomicReference;

    .line 304
    .line 305
    invoke-static {v0, v1}, La;->y(Ljava/util/concurrent/atomic/AtomicReference;Ljava/lang/Object;)Z

    .line 306
    .line 307
    .line 308
    return-void

    .line 309
    :pswitch_c
    sget-boolean v0, Lskd;->b:Z

    .line 310
    .line 311
    iget-object v0, v1, Lqiz;->a:Ljava/lang/Object;

    .line 312
    .line 313
    sget v2, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 314
    .line 315
    const/16 v3, 0x1f

    .line 316
    .line 317
    if-lt v2, v3, :cond_3

    .line 318
    .line 319
    invoke-static {}, Lpz$$ExternalSyntheticApiModelOutline6;->m()Z

    .line 320
    .line 321
    .line 322
    move-result v2

    .line 323
    if-eqz v2, :cond_3

    .line 324
    .line 325
    move-object v2, v0

    .line 326
    check-cast v2, Landroid/content/Context;

    .line 327
    .line 328
    const-class v3, Landroid/os/UserManager;

    .line 329
    .line 330
    invoke-virtual {v2, v3}, Landroid/content/Context;->getSystemService(Ljava/lang/Class;)Ljava/lang/Object;

    .line 331
    .line 332
    .line 333
    move-result-object v2

    .line 334
    check-cast v2, Landroid/os/UserManager;

    .line 335
    .line 336
    if-eqz v2, :cond_3

    .line 337
    .line 338
    invoke-virtual {v2}, Landroid/os/UserManager;->isSystemUser()Z

    .line 339
    .line 340
    .line 341
    move-result v2

    .line 342
    if-eqz v2, :cond_3

    .line 343
    .line 344
    sget-object v0, Lskd;->a:Lxhg;

    .line 345
    .line 346
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 347
    .line 348
    .line 349
    move-result-object v0

    .line 350
    check-cast v0, Lxhd;

    .line 351
    .line 352
    const-string v1, "com/google/android/libraries/inputmethod/userunlock/UserUnlockMonitor"

    .line 353
    .line 354
    const-string v2, "isHeadlessSystemUser"

    .line 355
    .line 356
    const/16 v3, 0x94

    .line 357
    .line 358
    const-string v4, "UserUnlockMonitor.java"

    .line 359
    .line 360
    invoke-interface {v0, v1, v2, v3, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 361
    .line 362
    .line 363
    move-result-object v0

    .line 364
    check-cast v0, Lxhd;

    .line 365
    .line 366
    const-string v1, "Running under headless system user, treat as locked."

    .line 367
    .line 368
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 369
    .line 370
    .line 371
    return-void

    .line 372
    :cond_3
    check-cast v0, Landroid/content/Context;

    .line 373
    .line 374
    const-class v2, Landroid/os/UserManager;

    .line 375
    .line 376
    invoke-virtual {v0, v2}, Landroid/content/Context;->getSystemService(Ljava/lang/Class;)Ljava/lang/Object;

    .line 377
    .line 378
    .line 379
    move-result-object v3

    .line 380
    check-cast v3, Landroid/os/UserManager;

    .line 381
    .line 382
    invoke-static {v3}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/os/UserManager;)Z

    .line 383
    .line 384
    .line 385
    move-result v3

    .line 386
    if-eqz v3, :cond_4

    .line 387
    .line 388
    sget-object v0, Lskh;->a:Lqpc;

    .line 389
    .line 390
    invoke-static {v0}, Lqpg;->g(Lqpc;)Z

    .line 391
    .line 392
    .line 393
    return-void

    .line 394
    :cond_4
    iget-object v1, v1, Lqiz;->b:Ljava/lang/Object;

    .line 395
    .line 396
    check-cast v1, Lskd;

    .line 397
    .line 398
    invoke-virtual {v1, v0}, Lskd;->b(Landroid/content/Context;)V

    .line 399
    .line 400
    .line 401
    invoke-virtual {v0, v2}, Landroid/content/Context;->getSystemService(Ljava/lang/Class;)Ljava/lang/Object;

    .line 402
    .line 403
    .line 404
    move-result-object v2

    .line 405
    check-cast v2, Landroid/os/UserManager;

    .line 406
    .line 407
    invoke-static {v2}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/os/UserManager;)Z

    .line 408
    .line 409
    .line 410
    move-result v2

    .line 411
    if-eqz v2, :cond_16

    .line 412
    .line 413
    invoke-virtual {v1, v0}, Lskd;->a(Landroid/content/Context;)V

    .line 414
    .line 415
    .line 416
    sget-object v0, Lskh;->a:Lqpc;

    .line 417
    .line 418
    invoke-static {v0}, Lqpg;->g(Lqpc;)Z

    .line 419
    .line 420
    .line 421
    return-void

    .line 422
    :pswitch_d
    iget-object v2, v1, Lqiz;->a:Ljava/lang/Object;

    .line 423
    .line 424
    iget-object v0, v1, Lqiz;->b:Ljava/lang/Object;

    .line 425
    .line 426
    check-cast v0, Lrom;

    .line 427
    .line 428
    move-object v1, v2

    .line 429
    check-cast v1, Lrok;

    .line 430
    .line 431
    invoke-virtual {v0, v1}, Lrom;->l(Lrok;)V

    .line 432
    .line 433
    .line 434
    monitor-enter v2

    .line 435
    :try_start_2
    move-object v0, v2

    .line 436
    check-cast v0, Lrok;

    .line 437
    .line 438
    iput-object v3, v0, Lrok;->d:Ljava/util/concurrent/Future;
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 439
    .line 440
    monitor-exit v2

    .line 441
    return-void

    .line 442
    :catchall_1
    move-exception v0

    .line 443
    monitor-exit v2

    .line 444
    throw v0

    .line 445
    :pswitch_e
    iget-object v0, v1, Lqiz;->b:Ljava/lang/Object;

    .line 446
    .line 447
    iget-object v1, v1, Lqiz;->a:Ljava/lang/Object;

    .line 448
    .line 449
    check-cast v1, Lqzm;

    .line 450
    .line 451
    check-cast v0, Ljava/lang/String;

    .line 452
    .line 453
    invoke-virtual {v1, v0}, Lqzm;->al(Ljava/lang/String;)Z

    .line 454
    .line 455
    .line 456
    move-result v2

    .line 457
    if-nez v2, :cond_16

    .line 458
    .line 459
    invoke-virtual {v1, v0}, Lqzm;->R(Ljava/lang/String;)V

    .line 460
    .line 461
    .line 462
    return-void

    .line 463
    :pswitch_f
    iget-object v0, v1, Lqiz;->b:Ljava/lang/Object;

    .line 464
    .line 465
    iget-object v1, v1, Lqiz;->a:Ljava/lang/Object;

    .line 466
    .line 467
    check-cast v1, Lcom/google/android/libraries/inputmethod/module/ModuleManager;

    .line 468
    .line 469
    check-cast v0, Lxaf;

    .line 470
    .line 471
    invoke-virtual {v1, v0, v2}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->f(Lxaf;Z)V

    .line 472
    .line 473
    .line 474
    return-void

    .line 475
    :pswitch_10
    iget-object v0, v1, Lqiz;->b:Ljava/lang/Object;

    .line 476
    .line 477
    iget-object v1, v1, Lqiz;->a:Ljava/lang/Object;

    .line 478
    .line 479
    check-cast v1, Lcom/google/android/libraries/inputmethod/module/ModuleManager;

    .line 480
    .line 481
    check-cast v0, Lxaf;

    .line 482
    .line 483
    invoke-virtual {v1, v0, v4}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->f(Lxaf;Z)V

    .line 484
    .line 485
    .line 486
    return-void

    .line 487
    :pswitch_11
    iget-object v0, v1, Lqiz;->b:Ljava/lang/Object;

    .line 488
    .line 489
    invoke-interface {v0}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 490
    .line 491
    .line 492
    move-result-object v0

    .line 493
    :goto_1
    iget-object v4, v1, Lqiz;->a:Ljava/lang/Object;

    .line 494
    .line 495
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 496
    .line 497
    .line 498
    move-result v5

    .line 499
    if-eqz v5, :cond_c

    .line 500
    .line 501
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 502
    .line 503
    .line 504
    move-result-object v5

    .line 505
    check-cast v5, Ljava/lang/Class;

    .line 506
    .line 507
    check-cast v4, Lqjf;

    .line 508
    .line 509
    iget-object v6, v4, Lqjf;->g:Lj$/util/concurrent/ConcurrentHashMap;

    .line 510
    .line 511
    invoke-virtual {v6, v5}, Lj$/util/concurrent/ConcurrentHashMap;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 512
    .line 513
    .line 514
    move-result-object v6

    .line 515
    check-cast v6, Lqhv;

    .line 516
    .line 517
    if-eqz v6, :cond_b

    .line 518
    .line 519
    instance-of v7, v6, Lqhz;

    .line 520
    .line 521
    if-eqz v7, :cond_7

    .line 522
    .line 523
    move-object v7, v6

    .line 524
    check-cast v7, Lqhz;

    .line 525
    .line 526
    invoke-interface {v7}, Lqhz;->i()[Lqic;

    .line 527
    .line 528
    .line 529
    move-result-object v8

    .line 530
    if-eqz v8, :cond_7

    .line 531
    .line 532
    move v9, v2

    .line 533
    :goto_2
    array-length v10, v8

    .line 534
    if-ge v9, v10, :cond_7

    .line 535
    .line 536
    aget-object v10, v8, v9

    .line 537
    .line 538
    iget-object v11, v4, Lqjf;->h:Lj$/util/concurrent/ConcurrentHashMap;

    .line 539
    .line 540
    invoke-virtual {v11, v10}, Lj$/util/concurrent/ConcurrentHashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 541
    .line 542
    .line 543
    move-result-object v12

    .line 544
    check-cast v12, [Lqhz;

    .line 545
    .line 546
    if-eqz v12, :cond_5

    .line 547
    .line 548
    array-length v13, v12

    .line 549
    if-lez v13, :cond_5

    .line 550
    .line 551
    add-int/lit8 v13, v13, -0x1

    .line 552
    .line 553
    new-array v13, v13, [Lqhz;

    .line 554
    .line 555
    invoke-static {v12, v7, v13}, Lqjf;->x([Ljava/lang/Object;Ljava/lang/Object;[Ljava/lang/Object;)[Ljava/lang/Object;

    .line 556
    .line 557
    .line 558
    move-result-object v12

    .line 559
    check-cast v12, [Lqhz;

    .line 560
    .line 561
    goto :goto_3

    .line 562
    :cond_5
    move-object v12, v3

    .line 563
    :goto_3
    if-nez v12, :cond_6

    .line 564
    .line 565
    invoke-virtual {v11, v10}, Lj$/util/concurrent/ConcurrentHashMap;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 566
    .line 567
    .line 568
    goto :goto_4

    .line 569
    :cond_6
    invoke-virtual {v11, v10, v12}, Lj$/util/concurrent/ConcurrentHashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 570
    .line 571
    .line 572
    :goto_4
    add-int/lit8 v9, v9, 0x1

    .line 573
    .line 574
    goto :goto_2

    .line 575
    :cond_7
    instance-of v7, v6, Lqie;

    .line 576
    .line 577
    if-eqz v7, :cond_a

    .line 578
    .line 579
    move-object v7, v6

    .line 580
    check-cast v7, Lqie;

    .line 581
    .line 582
    invoke-interface {v7}, Lqie;->c()Lxaf;

    .line 583
    .line 584
    .line 585
    move-result-object v8

    .line 586
    invoke-virtual {v8}, Lxaf;->k()Lxfo;

    .line 587
    .line 588
    .line 589
    move-result-object v8

    .line 590
    :goto_5
    invoke-interface {v8}, Ljava/util/Iterator;->hasNext()Z

    .line 591
    .line 592
    .line 593
    move-result v9

    .line 594
    if-eqz v9, :cond_a

    .line 595
    .line 596
    invoke-interface {v8}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 597
    .line 598
    .line 599
    move-result-object v9

    .line 600
    check-cast v9, Lqif;

    .line 601
    .line 602
    iget-object v10, v4, Lqjf;->i:Lj$/util/concurrent/ConcurrentHashMap;

    .line 603
    .line 604
    invoke-virtual {v10, v9}, Lj$/util/concurrent/ConcurrentHashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 605
    .line 606
    .line 607
    move-result-object v11

    .line 608
    check-cast v11, [Lqie;

    .line 609
    .line 610
    if-eqz v11, :cond_8

    .line 611
    .line 612
    array-length v12, v11

    .line 613
    if-lez v12, :cond_8

    .line 614
    .line 615
    add-int/lit8 v12, v12, -0x1

    .line 616
    .line 617
    new-array v12, v12, [Lqie;

    .line 618
    .line 619
    invoke-static {v11, v7, v12}, Lqjf;->x([Ljava/lang/Object;Ljava/lang/Object;[Ljava/lang/Object;)[Ljava/lang/Object;

    .line 620
    .line 621
    .line 622
    move-result-object v11

    .line 623
    check-cast v11, [Lqie;

    .line 624
    .line 625
    goto :goto_6

    .line 626
    :cond_8
    move-object v11, v3

    .line 627
    :goto_6
    if-nez v11, :cond_9

    .line 628
    .line 629
    invoke-virtual {v10, v9}, Lj$/util/concurrent/ConcurrentHashMap;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 630
    .line 631
    .line 632
    goto :goto_7

    .line 633
    :cond_9
    invoke-virtual {v10, v9, v11}, Lj$/util/concurrent/ConcurrentHashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 634
    .line 635
    .line 636
    :goto_7
    goto :goto_5

    .line 637
    :cond_a
    invoke-interface {v6}, Lqhv;->b()V

    .line 638
    .line 639
    .line 640
    invoke-virtual {v5}, Ljava/lang/Class;->getName()Ljava/lang/String;

    .line 641
    .line 642
    .line 643
    :cond_b
    goto/16 :goto_1

    .line 644
    .line 645
    :cond_c
    check-cast v4, Lqjf;

    .line 646
    .line 647
    iget-object v0, v4, Lqjf;->j:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 648
    .line 649
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicInteger;->decrementAndGet()I

    .line 650
    .line 651
    .line 652
    return-void

    .line 653
    :pswitch_12
    iget-object v0, v1, Lqiz;->b:Ljava/lang/Object;

    .line 654
    .line 655
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 656
    .line 657
    .line 658
    move-result-object v0

    .line 659
    :goto_8
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 660
    .line 661
    .line 662
    move-result v2

    .line 663
    if-eqz v2, :cond_16

    .line 664
    .line 665
    iget-object v2, v1, Lqiz;->a:Ljava/lang/Object;

    .line 666
    .line 667
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 668
    .line 669
    .line 670
    move-result-object v3

    .line 671
    instance-of v4, v3, Lqjb;

    .line 672
    .line 673
    if-eqz v4, :cond_d

    .line 674
    .line 675
    check-cast v3, Lqjb;

    .line 676
    .line 677
    check-cast v2, Lqjf;

    .line 678
    .line 679
    invoke-virtual {v2, v3}, Lqjf;->l(Lqjb;)V

    .line 680
    .line 681
    .line 682
    goto :goto_9

    .line 683
    :cond_d
    instance-of v4, v3, Lqjd;

    .line 684
    .line 685
    if-eqz v4, :cond_e

    .line 686
    .line 687
    check-cast v3, Lqjd;

    .line 688
    .line 689
    :try_start_3
    iget-object v4, v3, Lqjd;->a:Lqif;

    .line 690
    .line 691
    iget-object v3, v3, Lqjd;->b:Lj$/time/Duration;
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_2

    .line 692
    .line 693
    check-cast v2, Lqjf;

    .line 694
    .line 695
    invoke-virtual {v2, v4, v3}, Lqjf;->t(Lqif;Lj$/time/Duration;)V

    .line 696
    .line 697
    .line 698
    goto :goto_9

    .line 699
    :catchall_2
    move-exception v0

    .line 700
    new-instance v1, Ljava/lang/RuntimeException;

    .line 701
    .line 702
    invoke-virtual {v0}, Ljava/lang/Throwable;->toString()Ljava/lang/String;

    .line 703
    .line 704
    .line 705
    move-result-object v2

    .line 706
    invoke-direct {v1, v2, v0}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 707
    .line 708
    .line 709
    throw v1

    .line 710
    :cond_e
    sget-object v2, Lqjf;->a:Lxhg;

    .line 711
    .line 712
    invoke-virtual {v2}, Lxgw;->d()Lxhu;

    .line 713
    .line 714
    .line 715
    move-result-object v2

    .line 716
    check-cast v2, Lxhd;

    .line 717
    .line 718
    const-string v4, "com/google/android/libraries/inputmethod/metrics/manager/MetricsManager"

    .line 719
    .line 720
    const-string v5, "maybeStopCaching"

    .line 721
    .line 722
    const/16 v6, 0x1f2

    .line 723
    .line 724
    const-string v7, "MetricsManager.java"

    .line 725
    .line 726
    invoke-interface {v2, v4, v5, v6, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 727
    .line 728
    .line 729
    move-result-object v2

    .line 730
    check-cast v2, Lxhd;

    .line 731
    .line 732
    const-string v4, "Unsupported cached message: %s"

    .line 733
    .line 734
    invoke-interface {v2, v4, v3}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 735
    .line 736
    .line 737
    :goto_9
    goto :goto_8

    .line 738
    :pswitch_13
    iget-object v0, v1, Lqiz;->b:Ljava/lang/Object;

    .line 739
    .line 740
    invoke-interface {v0}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 741
    .line 742
    .line 743
    move-result-object v3

    .line 744
    :goto_a
    iget-object v0, v1, Lqiz;->a:Ljava/lang/Object;

    .line 745
    .line 746
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 747
    .line 748
    .line 749
    move-result v5

    .line 750
    if-eqz v5, :cond_15

    .line 751
    .line 752
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 753
    .line 754
    .line 755
    move-result-object v5

    .line 756
    check-cast v5, Lqhv;

    .line 757
    .line 758
    invoke-virtual {v5}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 759
    .line 760
    .line 761
    move-result-object v6

    .line 762
    move-object v7, v0

    .line 763
    check-cast v7, Lqjf;

    .line 764
    .line 765
    iget-object v8, v7, Lqjf;->g:Lj$/util/concurrent/ConcurrentHashMap;

    .line 766
    .line 767
    invoke-virtual {v8, v6, v5}, Lj$/util/concurrent/ConcurrentHashMap;->putIfAbsent(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 768
    .line 769
    .line 770
    move-result-object v8

    .line 771
    const-string v15, "MetricsManager.java"

    .line 772
    .line 773
    if-eqz v8, :cond_f

    .line 774
    .line 775
    sget-object v0, Lqjf;->a:Lxhg;

    .line 776
    .line 777
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 778
    .line 779
    .line 780
    move-result-object v0

    .line 781
    check-cast v0, Lxhd;

    .line 782
    .line 783
    const-string v6, "com/google/android/libraries/inputmethod/metrics/manager/MetricsManager"

    .line 784
    .line 785
    const-string v7, "addProcessorImpl"

    .line 786
    .line 787
    const/16 v8, 0x269

    .line 788
    .line 789
    invoke-interface {v0, v6, v7, v8, v15}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 790
    .line 791
    .line 792
    move-result-object v0

    .line 793
    check-cast v0, Lxhd;

    .line 794
    .line 795
    const-string v6, "Processor %s already exists."

    .line 796
    .line 797
    invoke-interface {v0, v6, v5}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 798
    .line 799
    .line 800
    move/from16 v17, v2

    .line 801
    .line 802
    goto/16 :goto_10

    .line 803
    .line 804
    :cond_f
    instance-of v8, v5, Lqhz;

    .line 805
    .line 806
    if-eqz v8, :cond_12

    .line 807
    .line 808
    move-object v8, v5

    .line 809
    check-cast v8, Lqhz;

    .line 810
    .line 811
    invoke-interface {v8}, Lqhz;->i()[Lqic;

    .line 812
    .line 813
    .line 814
    move-result-object v9

    .line 815
    if-eqz v9, :cond_11

    .line 816
    .line 817
    move v10, v2

    .line 818
    :goto_b
    array-length v11, v9

    .line 819
    if-ge v10, v11, :cond_11

    .line 820
    .line 821
    aget-object v11, v9, v10

    .line 822
    .line 823
    iget-object v12, v7, Lqjf;->h:Lj$/util/concurrent/ConcurrentHashMap;

    .line 824
    .line 825
    invoke-virtual {v12, v11}, Lj$/util/concurrent/ConcurrentHashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 826
    .line 827
    .line 828
    move-result-object v13

    .line 829
    check-cast v13, [Lqhz;

    .line 830
    .line 831
    if-nez v13, :cond_10

    .line 832
    .line 833
    new-array v13, v4, [Lqhz;

    .line 834
    .line 835
    aput-object v8, v13, v2

    .line 836
    .line 837
    invoke-virtual {v12, v11, v13}, Lj$/util/concurrent/ConcurrentHashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 838
    .line 839
    .line 840
    move/from16 v17, v2

    .line 841
    .line 842
    goto :goto_c

    .line 843
    :cond_10
    array-length v14, v13

    .line 844
    move/from16 v17, v2

    .line 845
    .line 846
    add-int/lit8 v2, v14, 0x1

    .line 847
    .line 848
    invoke-static {v13, v2}, Ljava/util/Arrays;->copyOf([Ljava/lang/Object;I)[Ljava/lang/Object;

    .line 849
    .line 850
    .line 851
    move-result-object v2

    .line 852
    aput-object v8, v2, v14

    .line 853
    .line 854
    check-cast v2, [Lqhz;

    .line 855
    .line 856
    invoke-virtual {v12, v11, v2}, Lj$/util/concurrent/ConcurrentHashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 857
    .line 858
    .line 859
    :goto_c
    add-int/lit8 v10, v10, 0x1

    .line 860
    .line 861
    move/from16 v2, v17

    .line 862
    .line 863
    goto :goto_b

    .line 864
    :cond_11
    move/from16 v17, v2

    .line 865
    .line 866
    invoke-interface {v8, v0}, Lqhz;->g(Lqhy;)V

    .line 867
    .line 868
    .line 869
    goto :goto_d

    .line 870
    :cond_12
    move/from16 v17, v2

    .line 871
    .line 872
    :goto_d
    instance-of v0, v5, Lqie;

    .line 873
    .line 874
    if-eqz v0, :cond_14

    .line 875
    .line 876
    move-object v0, v5

    .line 877
    check-cast v0, Lqie;

    .line 878
    .line 879
    invoke-interface {v0}, Lqie;->c()Lxaf;

    .line 880
    .line 881
    .line 882
    move-result-object v2

    .line 883
    invoke-virtual {v2}, Lxaf;->k()Lxfo;

    .line 884
    .line 885
    .line 886
    move-result-object v2

    .line 887
    :goto_e
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 888
    .line 889
    .line 890
    move-result v8

    .line 891
    if-eqz v8, :cond_14

    .line 892
    .line 893
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 894
    .line 895
    .line 896
    move-result-object v8

    .line 897
    check-cast v8, Lqif;

    .line 898
    .line 899
    iget-object v9, v7, Lqjf;->i:Lj$/util/concurrent/ConcurrentHashMap;

    .line 900
    .line 901
    invoke-virtual {v9, v8}, Lj$/util/concurrent/ConcurrentHashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 902
    .line 903
    .line 904
    move-result-object v10

    .line 905
    check-cast v10, [Lqie;

    .line 906
    .line 907
    if-nez v10, :cond_13

    .line 908
    .line 909
    new-array v10, v4, [Lqie;

    .line 910
    .line 911
    aput-object v0, v10, v17

    .line 912
    .line 913
    invoke-virtual {v9, v8, v10}, Lj$/util/concurrent/ConcurrentHashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 914
    .line 915
    .line 916
    goto :goto_f

    .line 917
    :cond_13
    array-length v11, v10

    .line 918
    add-int/lit8 v12, v11, 0x1

    .line 919
    .line 920
    invoke-static {v10, v12}, Ljava/util/Arrays;->copyOf([Ljava/lang/Object;I)[Ljava/lang/Object;

    .line 921
    .line 922
    .line 923
    move-result-object v10

    .line 924
    aput-object v0, v10, v11

    .line 925
    .line 926
    check-cast v10, [Lqie;

    .line 927
    .line 928
    invoke-virtual {v9, v8, v10}, Lj$/util/concurrent/ConcurrentHashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 929
    .line 930
    .line 931
    :goto_f
    goto :goto_e

    .line 932
    :cond_14
    :try_start_4
    invoke-interface {v5}, Lqhv;->a()V

    .line 933
    .line 934
    .line 935
    invoke-virtual {v6}, Ljava/lang/Class;->getName()Ljava/lang/String;
    :try_end_4
    .catch Ljava/lang/RuntimeException; {:try_start_4 .. :try_end_4} :catch_1

    .line 936
    .line 937
    .line 938
    goto :goto_10

    .line 939
    :catch_1
    move-exception v0

    .line 940
    move-object/from16 v16, v0

    .line 941
    .line 942
    sget-object v0, Lqjf;->a:Lxhg;

    .line 943
    .line 944
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 945
    .line 946
    .line 947
    move-result-object v9

    .line 948
    invoke-virtual {v6}, Ljava/lang/Class;->getName()Ljava/lang/String;

    .line 949
    .line 950
    .line 951
    move-result-object v11

    .line 952
    const-string v12, "com/google/android/libraries/inputmethod/metrics/manager/MetricsManager"

    .line 953
    .line 954
    const-string v13, "addProcessorImpl"

    .line 955
    .line 956
    const-string v10, "Failed to add: %s into MetricsManager."

    .line 957
    .line 958
    const/16 v14, 0x277

    .line 959
    .line 960
    invoke-static/range {v9 .. v16}, La;->cl(Lxhu;Ljava/lang/String;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 961
    .line 962
    .line 963
    :goto_10
    move/from16 v2, v17

    .line 964
    .line 965
    goto/16 :goto_a

    .line 966
    .line 967
    :cond_15
    check-cast v0, Lqjf;

    .line 968
    .line 969
    iget-object v0, v0, Lqjf;->j:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 970
    .line 971
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicInteger;->decrementAndGet()I

    .line 972
    .line 973
    .line 974
    :cond_16
    return-void

    .line 975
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
