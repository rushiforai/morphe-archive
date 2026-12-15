.class public final synthetic Lcyc;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;

.field public final synthetic b:Ljava/lang/Object;

.field public final synthetic c:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Lacjr;Lacie;Lacdg;I)V
    .locals 0

    .line 1
    iput p4, p0, Lcyc;->$cid:I

    .line 2
    .line 3
    iput-object p2, p0, Lcyc;->b:Ljava/lang/Object;

    .line 4
    .line 5
    iput-object p3, p0, Lcyc;->c:Ljava/lang/Object;

    .line 6
    .line 7
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    iput-object p1, p0, Lcyc;->a:Ljava/lang/Object;

    .line 11
    .line 12
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 13
    .line 14
    .line 15
    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I)V
    .locals 0

    .line 20
    iput p4, p0, Lcyc;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lcyc;->c:Ljava/lang/Object;

    iput-object p2, p0, Lcyc;->a:Ljava/lang/Object;

    iput-object p3, p0, Lcyc;->b:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[B)V
    .locals 0

    .line 16
    iput p4, p0, Lcyc;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lcyc;->c:Ljava/lang/Object;

    iput-object p2, p0, Lcyc;->b:Ljava/lang/Object;

    iput-object p3, p0, Lcyc;->a:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[C)V
    .locals 0

    .line 17
    iput p4, p0, Lcyc;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lcyc;->b:Ljava/lang/Object;

    iput-object p2, p0, Lcyc;->c:Ljava/lang/Object;

    iput-object p3, p0, Lcyc;->a:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[S)V
    .locals 0

    .line 18
    iput p4, p0, Lcyc;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lcyc;->a:Ljava/lang/Object;

    iput-object p2, p0, Lcyc;->c:Ljava/lang/Object;

    iput-object p3, p0, Lcyc;->b:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Ljcv;Llut;Lbou;I)V
    .locals 0

    .line 19
    iput p4, p0, Lcyc;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lcyc;->a:Ljava/lang/Object;

    iput-object p2, p0, Lcyc;->b:Ljava/lang/Object;

    iput-object p3, p0, Lcyc;->c:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final run()V
    .locals 18

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    iget v0, v1, Lcyc;->$cid:I

    .line 4
    .line 5
    const/4 v2, 0x2

    .line 6
    const/4 v3, 0x0

    .line 7
    const/4 v4, 0x1

    .line 8
    const/4 v5, 0x0

    .line 9
    packed-switch v0, :pswitch_data_0

    .line 10
    .line 11
    .line 12
    iget-object v0, v1, Lcyc;->a:Ljava/lang/Object;

    .line 13
    .line 14
    check-cast v0, Lacjr;

    .line 15
    .line 16
    iget-object v6, v0, Lacjr;->c:Lacjt;

    .line 17
    .line 18
    iget-object v7, v6, Lacjt;->p:Labzm;

    .line 19
    .line 20
    iget-object v7, v7, Labzm;->a:Labzl;

    .line 21
    .line 22
    sget-object v8, Labzl;->e:Labzl;

    .line 23
    .line 24
    if-ne v7, v8, :cond_24

    .line 25
    .line 26
    return-void

    .line 27
    :pswitch_0
    iget-object v0, v1, Lcyc;->a:Ljava/lang/Object;

    .line 28
    .line 29
    iget-object v2, v1, Lcyc;->c:Ljava/lang/Object;

    .line 30
    .line 31
    iget-object v1, v1, Lcyc;->b:Ljava/lang/Object;

    .line 32
    .line 33
    check-cast v1, Lupv;

    .line 34
    .line 35
    check-cast v2, Lukl;

    .line 36
    .line 37
    invoke-virtual {v1, v2, v0}, Lupv;->a(Lukl;Ljava/lang/Object;)V

    .line 38
    .line 39
    .line 40
    return-void

    .line 41
    :pswitch_1
    iget-object v0, v1, Lcyc;->a:Ljava/lang/Object;

    .line 42
    .line 43
    new-instance v2, Lugu;

    .line 44
    .line 45
    iget-object v3, v1, Lcyc;->c:Ljava/lang/Object;

    .line 46
    .line 47
    const/4 v4, 0x5

    .line 48
    invoke-direct {v2, v3, v0, v4}, Lugu;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 49
    .line 50
    .line 51
    iget-object v0, v1, Lcyc;->b:Ljava/lang/Object;

    .line 52
    .line 53
    check-cast v0, Luof;

    .line 54
    .line 55
    iget-object v0, v0, Luof;->e:Lucg;

    .line 56
    .line 57
    invoke-virtual {v0, v2}, Lucg;->r(Luen;)V

    .line 58
    .line 59
    .line 60
    return-void

    .line 61
    :pswitch_2
    iget-object v0, v1, Lcyc;->a:Ljava/lang/Object;

    .line 62
    .line 63
    iget-object v2, v1, Lcyc;->b:Ljava/lang/Object;

    .line 64
    .line 65
    iget-object v1, v1, Lcyc;->c:Ljava/lang/Object;

    .line 66
    .line 67
    check-cast v1, Ltzp;

    .line 68
    .line 69
    iget-object v1, v1, Ltzp;->a:Lurx;

    .line 70
    .line 71
    check-cast v2, Ljava/io/File;

    .line 72
    .line 73
    check-cast v0, Ljava/lang/String;

    .line 74
    .line 75
    invoke-virtual {v1, v2, v0}, Lurx;->d(Ljava/io/File;Ljava/lang/String;)V

    .line 76
    .line 77
    .line 78
    return-void

    .line 79
    :pswitch_3
    iget-object v0, v1, Lcyc;->a:Ljava/lang/Object;

    .line 80
    .line 81
    iget-object v2, v1, Lcyc;->b:Ljava/lang/Object;

    .line 82
    .line 83
    iget-object v1, v1, Lcyc;->c:Ljava/lang/Object;

    .line 84
    .line 85
    check-cast v2, Ljava/lang/String;

    .line 86
    .line 87
    check-cast v0, [Ljava/lang/Object;

    .line 88
    .line 89
    invoke-static {v1, v2, v0}, Ltjs;->j(Lycb;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 90
    .line 91
    .line 92
    return-void

    .line 93
    :pswitch_4
    iget-object v0, v1, Lcyc;->c:Ljava/lang/Object;

    .line 94
    .line 95
    check-cast v0, Lspq;

    .line 96
    .line 97
    iget-object v0, v0, Lspq;->f:Lj$/util/concurrent/ConcurrentHashMap;

    .line 98
    .line 99
    iget-object v2, v1, Lcyc;->b:Ljava/lang/Object;

    .line 100
    .line 101
    iget-object v1, v1, Lcyc;->a:Ljava/lang/Object;

    .line 102
    .line 103
    invoke-virtual {v0, v1, v2}, Lj$/util/concurrent/ConcurrentHashMap;->remove(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 104
    .line 105
    .line 106
    return-void

    .line 107
    :pswitch_5
    iget-object v2, v1, Lcyc;->c:Ljava/lang/Object;

    .line 108
    .line 109
    iget-object v3, v1, Lcyc;->a:Ljava/lang/Object;

    .line 110
    .line 111
    :try_start_0
    move-object v0, v3

    .line 112
    check-cast v0, Lrom;

    .line 113
    .line 114
    iget-object v0, v0, Lrom;->c:Landroid/content/ContentResolver;

    .line 115
    .line 116
    move-object v4, v3

    .line 117
    check-cast v4, Lrom;

    .line 118
    .line 119
    iget-object v4, v4, Lrom;->f:Lrol;

    .line 120
    .line 121
    move-object v6, v2

    .line 122
    check-cast v6, Landroid/net/Uri;

    .line 123
    .line 124
    invoke-virtual {v0, v6, v5, v4}, Landroid/content/ContentResolver;->registerContentObserver(Landroid/net/Uri;ZLandroid/database/ContentObserver;)V
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_0

    .line 125
    .line 126
    .line 127
    goto :goto_0

    .line 128
    :catch_0
    move-exception v0

    .line 129
    sget-object v4, Lrom;->a:Lxhg;

    .line 130
    .line 131
    invoke-virtual {v4}, Lxgw;->c()Lxhu;

    .line 132
    .line 133
    .line 134
    move-result-object v4

    .line 135
    check-cast v4, Lxhd;

    .line 136
    .line 137
    invoke-interface {v4, v0}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 138
    .line 139
    .line 140
    move-result-object v0

    .line 141
    const-string v4, "com/google/android/libraries/inputmethod/systemsettings/SystemSettings"

    .line 142
    .line 143
    const-string v5, "initializeSetting$<anonymous>"

    .line 144
    .line 145
    const/16 v6, 0x153

    .line 146
    .line 147
    const-string v7, "SystemSettings.kt"

    .line 148
    .line 149
    invoke-interface {v0, v4, v5, v6, v7}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 150
    .line 151
    .line 152
    move-result-object v0

    .line 153
    check-cast v0, Lxhd;

    .line 154
    .line 155
    const-string v4, "Failed to register content observer for %s"

    .line 156
    .line 157
    invoke-interface {v0, v4, v2}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 158
    .line 159
    .line 160
    :goto_0
    iget-object v0, v1, Lcyc;->b:Ljava/lang/Object;

    .line 161
    .line 162
    check-cast v0, Lrok;

    .line 163
    .line 164
    check-cast v3, Lrom;

    .line 165
    .line 166
    invoke-virtual {v3, v0}, Lrom;->k(Lrok;)V

    .line 167
    .line 168
    .line 169
    return-void

    .line 170
    :pswitch_6
    iget-object v0, v1, Lcyc;->b:Ljava/lang/Object;

    .line 171
    .line 172
    check-cast v0, Landroid/content/Intent;

    .line 173
    .line 174
    invoke-virtual {v0}, Landroid/content/Intent;->getAction()Ljava/lang/String;

    .line 175
    .line 176
    .line 177
    move-result-object v2

    .line 178
    sget-object v3, Lrjd;->a:Lxhg;

    .line 179
    .line 180
    invoke-virtual {v3}, Lxgw;->b()Lxhu;

    .line 181
    .line 182
    .line 183
    move-result-object v3

    .line 184
    check-cast v3, Lxhd;

    .line 185
    .line 186
    const-string v6, "com/google/android/libraries/inputmethod/statusmonitors/DeviceStatusMonitor"

    .line 187
    .line 188
    const-string v7, "handleBroadcast"

    .line 189
    .line 190
    const/16 v8, 0xbe

    .line 191
    .line 192
    const-string v9, "DeviceStatusMonitor.java"

    .line 193
    .line 194
    invoke-interface {v3, v6, v7, v8, v9}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 195
    .line 196
    .line 197
    move-result-object v3

    .line 198
    check-cast v3, Lxhd;

    .line 199
    .line 200
    const-string v6, "onReceive() : Action = %s"

    .line 201
    .line 202
    invoke-interface {v3, v6, v2}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 203
    .line 204
    .line 205
    const-string v3, "android.intent.action.SCREEN_ON"

    .line 206
    .line 207
    invoke-virtual {v3, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 208
    .line 209
    .line 210
    move-result v3

    .line 211
    iget-object v6, v1, Lcyc;->a:Ljava/lang/Object;

    .line 212
    .line 213
    check-cast v6, Lrjc;

    .line 214
    .line 215
    iget-object v6, v6, Lrjc;->a:Lrjd;

    .line 216
    .line 217
    if-eqz v3, :cond_0

    .line 218
    .line 219
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 220
    .line 221
    .line 222
    move-result-object v0

    .line 223
    new-instance v1, Lrjo;

    .line 224
    .line 225
    invoke-direct {v1, v4}, Lrjo;-><init>(Z)V

    .line 226
    .line 227
    .line 228
    const-string v2, "ScreenStatusNotification.notifyScreenOn->NotificationCenter.notify"

    .line 229
    .line 230
    invoke-static {v2}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 231
    .line 232
    .line 233
    :try_start_1
    invoke-virtual {v0, v1}, Lqpm;->k(Lqph;)Z
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 234
    .line 235
    .line 236
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 237
    .line 238
    .line 239
    invoke-virtual {v6, v5}, Lrjd;->e(Z)V

    .line 240
    .line 241
    .line 242
    return-void

    .line 243
    :catchall_0
    move-exception v0

    .line 244
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 245
    .line 246
    .line 247
    throw v0

    .line 248
    :cond_0
    const-string v3, "android.intent.action.SCREEN_OFF"

    .line 249
    .line 250
    invoke-virtual {v3, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 251
    .line 252
    .line 253
    move-result v3

    .line 254
    if-eqz v3, :cond_1

    .line 255
    .line 256
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 257
    .line 258
    .line 259
    move-result-object v0

    .line 260
    new-instance v1, Lrjo;

    .line 261
    .line 262
    invoke-direct {v1, v5}, Lrjo;-><init>(Z)V

    .line 263
    .line 264
    .line 265
    const-string v2, "ScreenStatusNotification.notifyScreenOff->NotificationCenter.notify"

    .line 266
    .line 267
    invoke-static {v2}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 268
    .line 269
    .line 270
    :try_start_2
    invoke-virtual {v0, v1}, Lqpm;->k(Lqph;)Z
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 271
    .line 272
    .line 273
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 274
    .line 275
    .line 276
    invoke-virtual {v6, v5}, Lrjd;->e(Z)V

    .line 277
    .line 278
    .line 279
    return-void

    .line 280
    :catchall_1
    move-exception v0

    .line 281
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 282
    .line 283
    .line 284
    throw v0

    .line 285
    :cond_1
    const-string v3, "android.net.conn.CONNECTIVITY_CHANGE"

    .line 286
    .line 287
    invoke-virtual {v3, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 288
    .line 289
    .line 290
    move-result v3

    .line 291
    if-nez v3, :cond_2

    .line 292
    .line 293
    const-string v3, "android.intent.action.AIRPLANE_MODE"

    .line 294
    .line 295
    invoke-virtual {v3, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 296
    .line 297
    .line 298
    move-result v2

    .line 299
    if-eqz v2, :cond_2e

    .line 300
    .line 301
    :cond_2
    iget-object v1, v1, Lcyc;->c:Ljava/lang/Object;

    .line 302
    .line 303
    invoke-virtual {v6, v0}, Lrjd;->a(Landroid/content/Intent;)Lrjh;

    .line 304
    .line 305
    .line 306
    move-result-object v0

    .line 307
    check-cast v1, Landroid/content/Context;

    .line 308
    .line 309
    invoke-static {v1}, Lrjd;->f(Landroid/content/Context;)Z

    .line 310
    .line 311
    .line 312
    move-result v1

    .line 313
    invoke-virtual {v6, v0, v1, v5}, Lrjd;->b(Lrjh;ZZ)V

    .line 314
    .line 315
    .line 316
    return-void

    .line 317
    :pswitch_7
    const-string v0, "FlagPersistModuleProvider$Module.saveFlagValuesSync"

    .line 318
    .line 319
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 320
    .line 321
    .line 322
    iget-object v0, v1, Lcyc;->a:Ljava/lang/Object;

    .line 323
    .line 324
    iget-object v2, v1, Lcyc;->b:Ljava/lang/Object;

    .line 325
    .line 326
    iget-object v1, v1, Lcyc;->c:Ljava/lang/Object;

    .line 327
    .line 328
    :try_start_3
    move-object v3, v1

    .line 329
    check-cast v3, Lone;

    .line 330
    .line 331
    move-object v6, v2

    .line 332
    check-cast v6, Lonp;

    .line 333
    .line 334
    invoke-virtual {v3, v6}, Lone;->a(Lonp;)Landroid/content/SharedPreferences;

    .line 335
    .line 336
    .line 337
    move-result-object v3

    .line 338
    if-eqz v3, :cond_f

    .line 339
    .line 340
    invoke-interface {v0}, Ljava/util/Set;->isEmpty()Z

    .line 341
    .line 342
    .line 343
    move-result v6

    .line 344
    if-nez v6, :cond_f

    .line 345
    .line 346
    check-cast v1, Lone;

    .line 347
    .line 348
    iget-object v1, v1, Lone;->c:Lqhw;

    .line 349
    .line 350
    invoke-interface {v0}, Ljava/util/Set;->size()I

    .line 351
    .line 352
    .line 353
    move-result v6

    .line 354
    if-le v6, v4, :cond_3

    .line 355
    .line 356
    sget-object v6, Lomt;->c:Lomt;

    .line 357
    .line 358
    goto :goto_1

    .line 359
    :cond_3
    sget-object v6, Lomt;->d:Lomt;

    .line 360
    .line 361
    :goto_1
    invoke-interface {v1, v6}, Lqhw;->e(Lqif;)Lqib;

    .line 362
    .line 363
    .line 364
    move-result-object v1

    .line 365
    invoke-interface {v3}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences$Editor;

    .line 366
    .line 367
    .line 368
    move-result-object v3

    .line 369
    invoke-interface {v0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 370
    .line 371
    .line 372
    move-result-object v0

    .line 373
    :goto_2
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 374
    .line 375
    .line 376
    move-result v6

    .line 377
    if-eqz v6, :cond_e

    .line 378
    .line 379
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 380
    .line 381
    .line 382
    move-result-object v6

    .line 383
    check-cast v6, Lomh;

    .line 384
    .line 385
    invoke-interface {v6}, Lomh;->h()Ljava/lang/String;

    .line 386
    .line 387
    .line 388
    move-result-object v7

    .line 389
    invoke-interface {v6}, Lomh;->c()Ljava/lang/Class;

    .line 390
    .line 391
    .line 392
    move-result-object v8

    .line 393
    const-class v9, [B

    .line 394
    .line 395
    if-ne v8, v9, :cond_4

    .line 396
    .line 397
    move v9, v4

    .line 398
    goto :goto_3

    .line 399
    :cond_4
    move v9, v5

    .line 400
    :goto_3
    const-class v10, Ljava/lang/Double;

    .line 401
    .line 402
    if-ne v8, v10, :cond_5

    .line 403
    .line 404
    move v10, v4

    .line 405
    goto :goto_4

    .line 406
    :cond_5
    move v10, v5

    .line 407
    :goto_4
    if-eqz v9, :cond_6

    .line 408
    .line 409
    const-string v11, "__bytes__"

    .line 410
    .line 411
    invoke-static {v7, v11}, La;->cn(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 412
    .line 413
    .line 414
    move-result-object v7

    .line 415
    goto :goto_5

    .line 416
    :cond_6
    if-eqz v10, :cond_7

    .line 417
    .line 418
    const-string v11, "__double__"

    .line 419
    .line 420
    invoke-static {v7, v11}, La;->cn(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 421
    .line 422
    .line 423
    move-result-object v7

    .line 424
    :cond_7
    :goto_5
    move-object v11, v2

    .line 425
    check-cast v11, Lonp;

    .line 426
    .line 427
    invoke-interface {v6, v11, v5}, Lomh;->f(Lonp;Z)Ljava/lang/Object;

    .line 428
    .line 429
    .line 430
    move-result-object v6

    .line 431
    if-nez v6, :cond_8

    .line 432
    .line 433
    invoke-interface {v3, v7}, Landroid/content/SharedPreferences$Editor;->remove(Ljava/lang/String;)Landroid/content/SharedPreferences$Editor;

    .line 434
    .line 435
    .line 436
    goto :goto_6

    .line 437
    :cond_8
    if-eqz v9, :cond_9

    .line 438
    .line 439
    sget-object v8, Lxnn;->d:Lxnn;

    .line 440
    .line 441
    check-cast v6, [B

    .line 442
    .line 443
    invoke-virtual {v8, v6}, Lxnn;->j([B)Ljava/lang/String;

    .line 444
    .line 445
    .line 446
    move-result-object v6

    .line 447
    invoke-interface {v3, v7, v6}, Landroid/content/SharedPreferences$Editor;->putString(Ljava/lang/String;Ljava/lang/String;)Landroid/content/SharedPreferences$Editor;

    .line 448
    .line 449
    .line 450
    goto :goto_6

    .line 451
    :cond_9
    if-eqz v10, :cond_a

    .line 452
    .line 453
    check-cast v6, Ljava/lang/Double;

    .line 454
    .line 455
    invoke-virtual {v6}, Ljava/lang/Double;->doubleValue()D

    .line 456
    .line 457
    .line 458
    move-result-wide v8

    .line 459
    invoke-static {v8, v9}, Ljava/lang/Double;->doubleToRawLongBits(D)J

    .line 460
    .line 461
    .line 462
    move-result-wide v8

    .line 463
    invoke-interface {v3, v7, v8, v9}, Landroid/content/SharedPreferences$Editor;->putLong(Ljava/lang/String;J)Landroid/content/SharedPreferences$Editor;

    .line 464
    .line 465
    .line 466
    goto :goto_6

    .line 467
    :cond_a
    const-class v9, Ljava/lang/Boolean;

    .line 468
    .line 469
    if-ne v8, v9, :cond_b

    .line 470
    .line 471
    check-cast v6, Ljava/lang/Boolean;

    .line 472
    .line 473
    invoke-virtual {v6}, Ljava/lang/Boolean;->booleanValue()Z

    .line 474
    .line 475
    .line 476
    move-result v6

    .line 477
    invoke-interface {v3, v7, v6}, Landroid/content/SharedPreferences$Editor;->putBoolean(Ljava/lang/String;Z)Landroid/content/SharedPreferences$Editor;

    .line 478
    .line 479
    .line 480
    goto :goto_6

    .line 481
    :cond_b
    const-class v9, Ljava/lang/Long;

    .line 482
    .line 483
    if-ne v8, v9, :cond_c

    .line 484
    .line 485
    check-cast v6, Ljava/lang/Long;

    .line 486
    .line 487
    invoke-virtual {v6}, Ljava/lang/Long;->longValue()J

    .line 488
    .line 489
    .line 490
    move-result-wide v8

    .line 491
    invoke-interface {v3, v7, v8, v9}, Landroid/content/SharedPreferences$Editor;->putLong(Ljava/lang/String;J)Landroid/content/SharedPreferences$Editor;

    .line 492
    .line 493
    .line 494
    goto :goto_6

    .line 495
    :cond_c
    const-class v9, Ljava/lang/Float;

    .line 496
    .line 497
    if-ne v8, v9, :cond_d

    .line 498
    .line 499
    check-cast v6, Ljava/lang/Float;

    .line 500
    .line 501
    invoke-virtual {v6}, Ljava/lang/Float;->floatValue()F

    .line 502
    .line 503
    .line 504
    move-result v6

    .line 505
    invoke-interface {v3, v7, v6}, Landroid/content/SharedPreferences$Editor;->putFloat(Ljava/lang/String;F)Landroid/content/SharedPreferences$Editor;

    .line 506
    .line 507
    .line 508
    goto :goto_6

    .line 509
    :cond_d
    check-cast v6, Ljava/lang/String;

    .line 510
    .line 511
    invoke-interface {v3, v7, v6}, Landroid/content/SharedPreferences$Editor;->putString(Ljava/lang/String;Ljava/lang/String;)Landroid/content/SharedPreferences$Editor;

    .line 512
    .line 513
    .line 514
    :goto_6
    goto/16 :goto_2

    .line 515
    .line 516
    :cond_e
    invoke-interface {v3}, Landroid/content/SharedPreferences$Editor;->apply()V

    .line 517
    .line 518
    .line 519
    invoke-interface {v1}, Lqib;->b()V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_2

    .line 520
    .line 521
    .line 522
    :cond_f
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 523
    .line 524
    .line 525
    return-void

    .line 526
    :catchall_2
    move-exception v0

    .line 527
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 528
    .line 529
    .line 530
    throw v0

    .line 531
    :pswitch_8
    iget-object v0, v1, Lcyc;->b:Ljava/lang/Object;

    .line 532
    .line 533
    invoke-interface {v0}, Lycb;->isCancelled()Z

    .line 534
    .line 535
    .line 536
    move-result v0

    .line 537
    if-eqz v0, :cond_2e

    .line 538
    .line 539
    iget-object v0, v1, Lcyc;->a:Ljava/lang/Object;

    .line 540
    .line 541
    iget-object v1, v1, Lcyc;->c:Ljava/lang/Object;

    .line 542
    .line 543
    check-cast v1, Lnqi;

    .line 544
    .line 545
    iget-object v1, v1, Lnqi;->c:Landroid/os/Handler;

    .line 546
    .line 547
    invoke-virtual {v1, v0}, Landroid/os/Handler;->removeCallbacks(Ljava/lang/Runnable;)V

    .line 548
    .line 549
    .line 550
    return-void

    .line 551
    :pswitch_9
    iget-object v0, v1, Lcyc;->b:Ljava/lang/Object;

    .line 552
    .line 553
    check-cast v0, Lnls;

    .line 554
    .line 555
    iget-boolean v2, v0, Lnls;->o:Z

    .line 556
    .line 557
    iget-object v3, v1, Lcyc;->c:Ljava/lang/Object;

    .line 558
    .line 559
    check-cast v3, Lmsa;

    .line 560
    .line 561
    invoke-virtual {v0, v3, v2}, Lnls;->i(Lmsa;Z)V

    .line 562
    .line 563
    .line 564
    iget-object v0, v1, Lcyc;->a:Ljava/lang/Object;

    .line 565
    .line 566
    if-eqz v0, :cond_2e

    .line 567
    .line 568
    invoke-interface {v0}, Ljava/lang/Runnable;->run()V

    .line 569
    .line 570
    .line 571
    return-void

    .line 572
    :pswitch_a
    iget-object v0, v1, Lcyc;->b:Ljava/lang/Object;

    .line 573
    .line 574
    iget-object v2, v1, Lcyc;->a:Ljava/lang/Object;

    .line 575
    .line 576
    iget-object v3, v1, Lcyc;->c:Ljava/lang/Object;

    .line 577
    .line 578
    monitor-enter v3

    .line 579
    :try_start_4
    move-object v1, v3

    .line 580
    check-cast v1, Lnjj;

    .line 581
    .line 582
    iget-object v1, v1, Lnjj;->e:Ljava/util/Map;

    .line 583
    .line 584
    invoke-static {v1, v2, v0}, Lj$/util/Map$-EL;->remove(Ljava/util/Map;Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 585
    .line 586
    .line 587
    monitor-exit v3

    .line 588
    return-void

    .line 589
    :goto_7
    monitor-exit v3
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_3

    .line 590
    throw v0

    .line 591
    :catchall_3
    move-exception v0

    .line 592
    goto :goto_7

    .line 593
    :pswitch_b
    iget-object v0, v1, Lcyc;->c:Ljava/lang/Object;

    .line 594
    .line 595
    check-cast v0, Lmuf;

    .line 596
    .line 597
    iget-boolean v2, v0, Lmuf;->g:Z

    .line 598
    .line 599
    if-eqz v2, :cond_2e

    .line 600
    .line 601
    iget-object v2, v1, Lcyc;->b:Ljava/lang/Object;

    .line 602
    .line 603
    iget-object v3, v0, Lmuf;->f:Lmvd;

    .line 604
    .line 605
    if-ne v3, v2, :cond_2e

    .line 606
    .line 607
    iget-object v1, v1, Lcyc;->a:Ljava/lang/Object;

    .line 608
    .line 609
    iget-object v0, v0, Lmuf;->c:Lmvg;

    .line 610
    .line 611
    check-cast v1, Landroid/view/View;

    .line 612
    .line 613
    check-cast v2, Lmvd;

    .line 614
    .line 615
    invoke-virtual {v2, v0, v1}, Lmvd;->m(Lmvg;Landroid/view/View;)V

    .line 616
    .line 617
    .line 618
    return-void

    .line 619
    :pswitch_c
    iget-object v0, v1, Lcyc;->c:Ljava/lang/Object;

    .line 620
    .line 621
    check-cast v0, Liqf;

    .line 622
    .line 623
    iget-object v2, v0, Liqf;->d:Liqo;

    .line 624
    .line 625
    invoke-virtual {v2, v4}, Liqo;->f(Z)Z

    .line 626
    .line 627
    .line 628
    move-result v2

    .line 629
    if-eqz v2, :cond_10

    .line 630
    .line 631
    invoke-virtual {v0}, Liqf;->e()V

    .line 632
    .line 633
    .line 634
    :cond_10
    iget-object v2, v1, Lcyc;->b:Ljava/lang/Object;

    .line 635
    .line 636
    iget-object v1, v1, Lcyc;->a:Ljava/lang/Object;

    .line 637
    .line 638
    check-cast v1, Lkxj;

    .line 639
    .line 640
    invoke-virtual {v0, v1}, Liqf;->g(Lkxj;)V

    .line 641
    .line 642
    .line 643
    check-cast v2, Lfzc;

    .line 644
    .line 645
    iget-object v0, v2, Lfzc;->a:Ljava/lang/Object;

    .line 646
    .line 647
    check-cast v0, Lisv;

    .line 648
    .line 649
    iput-boolean v4, v0, Lisv;->f:Z

    .line 650
    .line 651
    return-void

    .line 652
    :pswitch_d
    iget-object v0, v1, Lcyc;->c:Ljava/lang/Object;

    .line 653
    .line 654
    move-object v6, v0

    .line 655
    check-cast v6, Lgba;

    .line 656
    .line 657
    iget-object v6, v6, Lgba;->h:Lqhw;

    .line 658
    .line 659
    invoke-interface {v6}, Lqhw;->g()Lqii;

    .line 660
    .line 661
    .line 662
    move-result-object v6

    .line 663
    const-string v7, "Delight5DecoderWrapper.preemptiveDecode"

    .line 664
    .line 665
    invoke-static {v7}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 666
    .line 667
    .line 668
    iget-object v1, v1, Lcyc;->a:Ljava/lang/Object;

    .line 669
    .line 670
    :try_start_5
    move-object v7, v0

    .line 671
    check-cast v7, Lgba;

    .line 672
    .line 673
    iget-object v7, v7, Lgba;->k:Ljava/lang/Object;

    .line 674
    .line 675
    monitor-enter v7
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_5

    .line 676
    :try_start_6
    move-object v8, v0

    .line 677
    check-cast v8, Lgba;

    .line 678
    .line 679
    iput-object v3, v8, Lgba;->n:Lycb;

    .line 680
    .line 681
    monitor-exit v7
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_4

    .line 682
    :try_start_7
    sget-object v3, Lzfp;->a:Lzfp;

    .line 683
    .line 684
    invoke-virtual {v3}, Laaxe;->n()Laawz;

    .line 685
    .line 686
    .line 687
    move-result-object v3

    .line 688
    sget-object v7, Lzjy;->a:Lzjy;

    .line 689
    .line 690
    invoke-virtual {v7}, Laaxe;->n()Laawz;

    .line 691
    .line 692
    .line 693
    move-result-object v7

    .line 694
    check-cast v1, Lzjz;

    .line 695
    .line 696
    invoke-virtual {v7, v1}, Laawz;->cm(Lzjz;)V

    .line 697
    .line 698
    .line 699
    invoke-virtual {v3}, Laawz;->O()V

    .line 700
    .line 701
    .line 702
    iget-object v1, v3, Laawz;->b:Laaxe;

    .line 703
    .line 704
    check-cast v1, Lzfp;

    .line 705
    .line 706
    invoke-virtual {v7}, Laawz;->J()Laaxe;

    .line 707
    .line 708
    .line 709
    move-result-object v7

    .line 710
    check-cast v7, Lzjy;

    .line 711
    .line 712
    invoke-static {v7}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 713
    .line 714
    .line 715
    iput-object v7, v1, Lzfp;->d:Lzjy;

    .line 716
    .line 717
    iget v7, v1, Lzfp;->b:I

    .line 718
    .line 719
    or-int/2addr v7, v2

    .line 720
    iput v7, v1, Lzfp;->b:I

    .line 721
    .line 722
    check-cast v0, Lgba;

    .line 723
    .line 724
    iget-object v0, v0, Lgba;->g:Lgct;

    .line 725
    .line 726
    iget-object v1, v0, Lgct;->d:Llhc;

    .line 727
    .line 728
    invoke-virtual {v1}, Llhc;->m()J

    .line 729
    .line 730
    .line 731
    move-result-wide v1

    .line 732
    invoke-virtual {v3}, Laawz;->O()V

    .line 733
    .line 734
    .line 735
    iget-object v7, v3, Laawz;->b:Laaxe;

    .line 736
    .line 737
    check-cast v7, Lzfp;

    .line 738
    .line 739
    iget v8, v7, Lzfp;->b:I

    .line 740
    .line 741
    or-int/lit8 v8, v8, 0x20

    .line 742
    .line 743
    iput v8, v7, Lzfp;->b:I

    .line 744
    .line 745
    iput-wide v1, v7, Lzfp;->g:J

    .line 746
    .line 747
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 748
    .line 749
    .line 750
    move-result-wide v1

    .line 751
    iget-object v7, v0, Lgct;->a:Lcom/google/android/keyboard/client/delight5/Decoder;

    .line 752
    .line 753
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    .line 754
    .line 755
    .line 756
    move-result-object v8

    .line 757
    check-cast v8, Lzfp;

    .line 758
    .line 759
    invoke-virtual {v7, v8}, Lcom/google/android/keyboard/client/delight5/Decoder;->preemptiveDecode(Lzfp;)V

    .line 760
    .line 761
    .line 762
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 763
    .line 764
    .line 765
    move-result-wide v7

    .line 766
    sub-long/2addr v7, v1

    .line 767
    iget-object v0, v0, Lgct;->b:Lqhw;

    .line 768
    .line 769
    sget-object v1, Lgbl;->r:Lgbl;

    .line 770
    .line 771
    invoke-interface {v0, v1, v7, v8}, Lqhw;->p(Lqif;J)V

    .line 772
    .line 773
    .line 774
    sget-object v1, Lgbi;->ab:Lgbi;

    .line 775
    .line 776
    new-array v2, v5, [Ljava/lang/Object;

    .line 777
    .line 778
    invoke-interface {v0, v1, v2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 779
    .line 780
    .line 781
    sget-object v1, Lgbi;->I:Lgbi;

    .line 782
    .line 783
    iget-object v2, v3, Laawz;->b:Laaxe;

    .line 784
    .line 785
    check-cast v2, Lzfp;

    .line 786
    .line 787
    iget-wide v2, v2, Lzfp;->g:J

    .line 788
    .line 789
    invoke-static {v2, v3}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 790
    .line 791
    .line 792
    move-result-object v2

    .line 793
    new-array v3, v4, [Ljava/lang/Object;

    .line 794
    .line 795
    aput-object v2, v3, v5

    .line 796
    .line 797
    invoke-interface {v0, v1, v6, v3}, Lqhw;->o(Lqic;Lqii;[Ljava/lang/Object;)V
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_5

    .line 798
    .line 799
    .line 800
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 801
    .line 802
    .line 803
    return-void

    .line 804
    :goto_8
    :try_start_8
    monitor-exit v7
    :try_end_8
    .catchall {:try_start_8 .. :try_end_8} :catchall_4

    .line 805
    :try_start_9
    throw v0
    :try_end_9
    .catchall {:try_start_9 .. :try_end_9} :catchall_5

    .line 806
    :catchall_4
    move-exception v0

    .line 807
    goto :goto_8

    .line 808
    :catchall_5
    move-exception v0

    .line 809
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 810
    .line 811
    .line 812
    throw v0

    .line 813
    :pswitch_e
    iget-object v0, v1, Lcyc;->c:Ljava/lang/Object;

    .line 814
    .line 815
    check-cast v0, Lgba;

    .line 816
    .line 817
    iget-object v0, v0, Lgba;->g:Lgct;

    .line 818
    .line 819
    iget-object v0, v0, Lgct;->a:Lcom/google/android/keyboard/client/delight5/Decoder;

    .line 820
    .line 821
    iget-object v1, v1, Lcyc;->a:Ljava/lang/Object;

    .line 822
    .line 823
    check-cast v1, Lzay;

    .line 824
    .line 825
    invoke-virtual {v0, v1}, Lcom/google/android/keyboard/client/delight5/Decoder;->setRanker(Lzay;)V

    .line 826
    .line 827
    .line 828
    return-void

    .line 829
    :pswitch_f
    iget-object v0, v1, Lcyc;->c:Ljava/lang/Object;

    .line 830
    .line 831
    check-cast v0, Lgba;

    .line 832
    .line 833
    iget-object v0, v0, Lgba;->g:Lgct;

    .line 834
    .line 835
    iget-object v0, v0, Lgct;->a:Lcom/google/android/keyboard/client/delight5/Decoder;

    .line 836
    .line 837
    iget-object v1, v1, Lcyc;->a:Ljava/lang/Object;

    .line 838
    .line 839
    check-cast v1, Lzat;

    .line 840
    .line 841
    invoke-virtual {v0, v1}, Lcom/google/android/keyboard/client/delight5/Decoder;->removeEngine(Lzat;)V

    .line 842
    .line 843
    .line 844
    return-void

    .line 845
    :pswitch_10
    iget-object v0, v1, Lcyc;->c:Ljava/lang/Object;

    .line 846
    .line 847
    check-cast v0, Landroidx/work/impl/WorkDatabase;

    .line 848
    .line 849
    invoke-virtual {v0}, Landroidx/work/impl/WorkDatabase;->E()Ldbh;

    .line 850
    .line 851
    .line 852
    move-result-object v0

    .line 853
    iget-object v2, v1, Lcyc;->a:Ljava/lang/Object;

    .line 854
    .line 855
    check-cast v2, Ljava/lang/String;

    .line 856
    .line 857
    invoke-interface {v0, v2}, Ldbh;->i(Ljava/lang/String;)Ljava/util/List;

    .line 858
    .line 859
    .line 860
    move-result-object v0

    .line 861
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 862
    .line 863
    .line 864
    move-result-object v0

    .line 865
    :goto_9
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 866
    .line 867
    .line 868
    move-result v2

    .line 869
    if-eqz v2, :cond_2e

    .line 870
    .line 871
    iget-object v2, v1, Lcyc;->b:Ljava/lang/Object;

    .line 872
    .line 873
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 874
    .line 875
    .line 876
    move-result-object v3

    .line 877
    check-cast v3, Ljava/lang/String;

    .line 878
    .line 879
    check-cast v2, Lcyd;

    .line 880
    .line 881
    invoke-static {v2, v3}, Ldtk;->hr(Lcyd;Ljava/lang/String;)V

    .line 882
    .line 883
    .line 884
    goto :goto_9

    .line 885
    :pswitch_11
    iget-object v0, v1, Lcyc;->c:Ljava/lang/Object;

    .line 886
    .line 887
    iget-object v2, v1, Lcyc;->b:Ljava/lang/Object;

    .line 888
    .line 889
    iget-object v1, v1, Lcyc;->a:Ljava/lang/Object;

    .line 890
    .line 891
    instance-of v6, v0, Lcyl;

    .line 892
    .line 893
    const/16 v7, -0x100

    .line 894
    .line 895
    if-eqz v6, :cond_1a

    .line 896
    .line 897
    check-cast v0, Lcyl;

    .line 898
    .line 899
    iget-object v0, v0, Lcyl;->a:Lbou;

    .line 900
    .line 901
    check-cast v2, Lcyp;

    .line 902
    .line 903
    iget-object v6, v2, Lcyp;->f:Ldbh;

    .line 904
    .line 905
    iget-object v8, v2, Lcyp;->c:Ljava/lang/String;

    .line 906
    .line 907
    iget-object v9, v2, Lcyp;->e:Landroidx/work/impl/WorkDatabase;

    .line 908
    .line 909
    invoke-interface {v6, v8}, Ldbh;->b(Ljava/lang/String;)Lcwi;

    .line 910
    .line 911
    .line 912
    move-result-object v10

    .line 913
    invoke-virtual {v9}, Landroidx/work/impl/WorkDatabase;->D()Ldbd;

    .line 914
    .line 915
    .line 916
    move-result-object v9

    .line 917
    invoke-interface {v9, v8}, Ldbd;->a(Ljava/lang/String;)V

    .line 918
    .line 919
    .line 920
    if-eqz v10, :cond_19

    .line 921
    .line 922
    sget-object v9, Lcwi;->b:Lcwi;

    .line 923
    .line 924
    if-ne v10, v9, :cond_18

    .line 925
    .line 926
    instance-of v9, v0, Lcvw;

    .line 927
    .line 928
    if-eqz v9, :cond_14

    .line 929
    .line 930
    sget-object v4, Lcyr;->a:Ljava/lang/String;

    .line 931
    .line 932
    invoke-static {}, Lcvy;->b()V

    .line 933
    .line 934
    .line 935
    iget-object v7, v2, Lcyp;->h:Ljava/lang/String;

    .line 936
    .line 937
    const-string v9, "Worker result SUCCESS for "

    .line 938
    .line 939
    invoke-virtual {v9, v7}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 940
    .line 941
    .line 942
    move-result-object v7

    .line 943
    invoke-static {v4, v7}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I

    .line 944
    .line 945
    .line 946
    iget-object v7, v2, Lcyp;->a:Ldbg;

    .line 947
    .line 948
    invoke-virtual {v7}, Ldbg;->e()Z

    .line 949
    .line 950
    .line 951
    move-result v7

    .line 952
    if-eqz v7, :cond_11

    .line 953
    .line 954
    invoke-virtual {v2}, Lcyp;->e()V

    .line 955
    .line 956
    .line 957
    goto/16 :goto_c

    .line 958
    .line 959
    :cond_11
    sget-object v7, Lcwi;->c:Lcwi;

    .line 960
    .line 961
    invoke-interface {v6, v7, v8}, Ldbh;->B(Lcwi;Ljava/lang/String;)V

    .line 962
    .line 963
    .line 964
    if-nez v0, :cond_12

    .line 965
    .line 966
    const-string v0, "null cannot be cast to non-null type androidx.work.ListenableWorker.Result.Success"

    .line 967
    .line 968
    invoke-static {v0}, Lacyo;->h(Ljava/lang/String;)V

    .line 969
    .line 970
    .line 971
    goto :goto_a

    .line 972
    :cond_12
    move-object v3, v0

    .line 973
    :goto_a
    check-cast v3, Lcvw;

    .line 974
    .line 975
    iget-object v0, v3, Lcvw;->a:Lcvl;

    .line 976
    .line 977
    const-string v3, "getOutputData(...)"

    .line 978
    .line 979
    invoke-static {v0, v3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 980
    .line 981
    .line 982
    invoke-interface {v6, v8, v0}, Ldbh;->q(Ljava/lang/String;Lcvl;)V

    .line 983
    .line 984
    .line 985
    iget-object v0, v2, Lcyp;->g:Ldam;

    .line 986
    .line 987
    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    .line 988
    .line 989
    .line 990
    move-result-wide v9

    .line 991
    invoke-interface {v0, v8}, Ldam;->a(Ljava/lang/String;)Ljava/util/List;

    .line 992
    .line 993
    .line 994
    move-result-object v3

    .line 995
    invoke-interface {v3}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 996
    .line 997
    .line 998
    move-result-object v3

    .line 999
    :goto_b
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 1000
    .line 1001
    .line 1002
    move-result v7

    .line 1003
    if-eqz v7, :cond_19

    .line 1004
    .line 1005
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 1006
    .line 1007
    .line 1008
    move-result-object v7

    .line 1009
    check-cast v7, Ljava/lang/String;

    .line 1010
    .line 1011
    invoke-interface {v6, v7}, Ldbh;->b(Ljava/lang/String;)Lcwi;

    .line 1012
    .line 1013
    .line 1014
    move-result-object v8

    .line 1015
    sget-object v11, Lcwi;->e:Lcwi;

    .line 1016
    .line 1017
    if-ne v8, v11, :cond_13

    .line 1018
    .line 1019
    invoke-interface {v0, v7}, Ldam;->b(Ljava/lang/String;)Z

    .line 1020
    .line 1021
    .line 1022
    move-result v8

    .line 1023
    if-eqz v8, :cond_13

    .line 1024
    .line 1025
    invoke-static {v7}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 1026
    .line 1027
    .line 1028
    move-result-object v8

    .line 1029
    invoke-static {}, Lcvy;->b()V

    .line 1030
    .line 1031
    .line 1032
    const-string v11, "Setting status to enqueued for "

    .line 1033
    .line 1034
    invoke-virtual {v11, v8}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 1035
    .line 1036
    .line 1037
    move-result-object v8

    .line 1038
    invoke-static {v4, v8}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I

    .line 1039
    .line 1040
    .line 1041
    sget-object v8, Lcwi;->a:Lcwi;

    .line 1042
    .line 1043
    invoke-interface {v6, v8, v7}, Ldbh;->B(Lcwi;Ljava/lang/String;)V

    .line 1044
    .line 1045
    .line 1046
    invoke-interface {v6, v7, v9, v10}, Ldbh;->p(Ljava/lang/String;J)V

    .line 1047
    .line 1048
    .line 1049
    iget-object v8, v2, Lcyp;->i:Ljava/util/List;

    .line 1050
    .line 1051
    invoke-interface {v8, v7}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 1052
    .line 1053
    .line 1054
    :cond_13
    goto :goto_b

    .line 1055
    :cond_14
    instance-of v3, v0, Lcvv;

    .line 1056
    .line 1057
    if-eqz v3, :cond_15

    .line 1058
    .line 1059
    sget-object v0, Lcyr;->a:Ljava/lang/String;

    .line 1060
    .line 1061
    invoke-static {}, Lcvy;->b()V

    .line 1062
    .line 1063
    .line 1064
    iget-object v3, v2, Lcyp;->h:Ljava/lang/String;

    .line 1065
    .line 1066
    const-string v5, "Worker result RETRY for "

    .line 1067
    .line 1068
    invoke-virtual {v5, v3}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 1069
    .line 1070
    .line 1071
    move-result-object v3

    .line 1072
    invoke-static {v0, v3}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I

    .line 1073
    .line 1074
    .line 1075
    invoke-virtual {v2, v7}, Lcyp;->d(I)V

    .line 1076
    .line 1077
    .line 1078
    goto :goto_d

    .line 1079
    :cond_15
    sget-object v3, Lcyr;->a:Ljava/lang/String;

    .line 1080
    .line 1081
    invoke-static {}, Lcvy;->b()V

    .line 1082
    .line 1083
    .line 1084
    iget-object v4, v2, Lcyp;->h:Ljava/lang/String;

    .line 1085
    .line 1086
    const-string v6, "Worker result FAILURE for "

    .line 1087
    .line 1088
    invoke-virtual {v6, v4}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 1089
    .line 1090
    .line 1091
    move-result-object v4

    .line 1092
    invoke-static {v3, v4}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I

    .line 1093
    .line 1094
    .line 1095
    iget-object v3, v2, Lcyp;->a:Ldbg;

    .line 1096
    .line 1097
    invoke-virtual {v3}, Ldbg;->e()Z

    .line 1098
    .line 1099
    .line 1100
    move-result v3

    .line 1101
    if-eqz v3, :cond_16

    .line 1102
    .line 1103
    invoke-virtual {v2}, Lcyp;->e()V

    .line 1104
    .line 1105
    .line 1106
    goto :goto_c

    .line 1107
    :cond_16
    if-nez v0, :cond_17

    .line 1108
    .line 1109
    new-instance v0, Lcvu;

    .line 1110
    .line 1111
    invoke-direct {v0}, Lcvu;-><init>()V

    .line 1112
    .line 1113
    .line 1114
    :cond_17
    invoke-virtual {v2, v0}, Lcyp;->g(Lbou;)V

    .line 1115
    .line 1116
    .line 1117
    goto :goto_c

    .line 1118
    :cond_18
    invoke-virtual {v10}, Lcwi;->a()Z

    .line 1119
    .line 1120
    .line 1121
    move-result v0

    .line 1122
    if-nez v0, :cond_19

    .line 1123
    .line 1124
    const/16 v0, -0x200

    .line 1125
    .line 1126
    invoke-virtual {v2, v0}, Lcyp;->d(I)V

    .line 1127
    .line 1128
    .line 1129
    goto :goto_d

    .line 1130
    :cond_19
    :goto_c
    move v4, v5

    .line 1131
    :goto_d
    check-cast v1, Lacyu;

    .line 1132
    .line 1133
    iput-boolean v4, v1, Lacyu;->a:Z

    .line 1134
    .line 1135
    return-void

    .line 1136
    :cond_1a
    instance-of v3, v0, Lcyk;

    .line 1137
    .line 1138
    if-eqz v3, :cond_1b

    .line 1139
    .line 1140
    new-instance v0, Lcvu;

    .line 1141
    .line 1142
    invoke-direct {v0}, Lcvu;-><init>()V

    .line 1143
    .line 1144
    .line 1145
    check-cast v2, Lcyp;

    .line 1146
    .line 1147
    invoke-virtual {v2, v0}, Lcyp;->f(Lbou;)V

    .line 1148
    .line 1149
    .line 1150
    check-cast v1, Lacyu;

    .line 1151
    .line 1152
    iput-boolean v5, v1, Lacyu;->a:Z

    .line 1153
    .line 1154
    return-void

    .line 1155
    :cond_1b
    instance-of v3, v0, Lcym;

    .line 1156
    .line 1157
    if-eqz v3, :cond_1c

    .line 1158
    .line 1159
    check-cast v0, Lcym;

    .line 1160
    .line 1161
    iget v0, v0, Lcym;->a:I

    .line 1162
    .line 1163
    check-cast v2, Lcyp;

    .line 1164
    .line 1165
    invoke-virtual {v2, v0}, Lcyp;->c(I)Z

    .line 1166
    .line 1167
    .line 1168
    move-result v0

    .line 1169
    check-cast v1, Lacyu;

    .line 1170
    .line 1171
    iput-boolean v0, v1, Lacyu;->a:Z

    .line 1172
    .line 1173
    return-void

    .line 1174
    :cond_1c
    instance-of v3, v0, Lcyn;

    .line 1175
    .line 1176
    if-eqz v3, :cond_1e

    .line 1177
    .line 1178
    check-cast v0, Lcyn;

    .line 1179
    .line 1180
    iget-boolean v0, v0, Lcyn;->a:Z

    .line 1181
    .line 1182
    if-eqz v0, :cond_1d

    .line 1183
    .line 1184
    check-cast v2, Lcyp;

    .line 1185
    .line 1186
    invoke-virtual {v2, v7}, Lcyp;->c(I)Z

    .line 1187
    .line 1188
    .line 1189
    move-result v5

    .line 1190
    goto :goto_e

    .line 1191
    :cond_1d
    new-instance v0, Lcvu;

    .line 1192
    .line 1193
    invoke-direct {v0}, Lcvu;-><init>()V

    .line 1194
    .line 1195
    .line 1196
    check-cast v2, Lcyp;

    .line 1197
    .line 1198
    invoke-virtual {v2, v0}, Lcyp;->f(Lbou;)V

    .line 1199
    .line 1200
    .line 1201
    :goto_e
    check-cast v1, Lacyu;

    .line 1202
    .line 1203
    iput-boolean v5, v1, Lacyu;->a:Z

    .line 1204
    .line 1205
    return-void

    .line 1206
    :cond_1e
    new-instance v0, Lacti;

    .line 1207
    .line 1208
    invoke-direct {v0}, Lacti;-><init>()V

    .line 1209
    .line 1210
    .line 1211
    throw v0

    .line 1212
    :pswitch_12
    iget-object v0, v1, Lcyc;->b:Ljava/lang/Object;

    .line 1213
    .line 1214
    iget-object v2, v1, Lcyc;->a:Ljava/lang/Object;

    .line 1215
    .line 1216
    iget-object v1, v1, Lcyc;->c:Ljava/lang/Object;

    .line 1217
    .line 1218
    :try_start_a
    invoke-interface {v2}, Lycb;->get()Ljava/lang/Object;

    .line 1219
    .line 1220
    .line 1221
    move-result-object v2

    .line 1222
    check-cast v2, Ljava/lang/Boolean;

    .line 1223
    .line 1224
    invoke-virtual {v2}, Ljava/lang/Boolean;->booleanValue()Z

    .line 1225
    .line 1226
    .line 1227
    move-result v4
    :try_end_a
    .catch Ljava/lang/InterruptedException; {:try_start_a .. :try_end_a} :catch_1
    .catch Ljava/util/concurrent/ExecutionException; {:try_start_a .. :try_end_a} :catch_1

    .line 1228
    :catch_1
    move-object v2, v1

    .line 1229
    check-cast v2, Lcxc;

    .line 1230
    .line 1231
    iget-object v2, v2, Lcxc;->l:Ljava/lang/Object;

    .line 1232
    .line 1233
    monitor-enter v2

    .line 1234
    :try_start_b
    move-object v3, v0

    .line 1235
    check-cast v3, Lcyp;

    .line 1236
    .line 1237
    invoke-virtual {v3}, Lcyp;->a()Ldaz;

    .line 1238
    .line 1239
    .line 1240
    move-result-object v3

    .line 1241
    iget-object v6, v3, Ldaz;->a:Ljava/lang/String;

    .line 1242
    .line 1243
    move-object v7, v1

    .line 1244
    check-cast v7, Lcxc;

    .line 1245
    .line 1246
    invoke-virtual {v7, v6}, Lcxc;->b(Ljava/lang/String;)Lcyp;

    .line 1247
    .line 1248
    .line 1249
    move-result-object v7

    .line 1250
    if-ne v7, v0, :cond_1f

    .line 1251
    .line 1252
    move-object v0, v1

    .line 1253
    check-cast v0, Lcxc;

    .line 1254
    .line 1255
    invoke-virtual {v0, v6}, Lcxc;->a(Ljava/lang/String;)Lcyp;

    .line 1256
    .line 1257
    .line 1258
    :cond_1f
    invoke-static {}, Lcvy;->b()V

    .line 1259
    .line 1260
    .line 1261
    invoke-virtual {v1}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 1262
    .line 1263
    .line 1264
    move-result-object v0

    .line 1265
    invoke-virtual {v0}, Ljava/lang/Class;->getSimpleName()Ljava/lang/String;

    .line 1266
    .line 1267
    .line 1268
    new-instance v0, Ljava/util/ArrayList;

    .line 1269
    .line 1270
    check-cast v1, Lcxc;

    .line 1271
    .line 1272
    iget-object v1, v1, Lcxc;->j:Ljava/util/List;

    .line 1273
    .line 1274
    invoke-direct {v0, v1}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

    .line 1275
    .line 1276
    .line 1277
    monitor-exit v2
    :try_end_b
    .catchall {:try_start_b .. :try_end_b} :catchall_6

    .line 1278
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 1279
    .line 1280
    .line 1281
    move-result v1

    .line 1282
    :goto_f
    if-ge v5, v1, :cond_2e

    .line 1283
    .line 1284
    invoke-interface {v0, v5}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 1285
    .line 1286
    .line 1287
    move-result-object v2

    .line 1288
    check-cast v2, Lcwq;

    .line 1289
    .line 1290
    invoke-interface {v2, v3, v4}, Lcwq;->a(Ldaz;Z)V

    .line 1291
    .line 1292
    .line 1293
    add-int/lit8 v5, v5, 0x1

    .line 1294
    .line 1295
    goto :goto_f

    .line 1296
    :goto_10
    :try_start_c
    monitor-exit v2
    :try_end_c
    .catchall {:try_start_c .. :try_end_c} :catchall_6

    .line 1297
    throw v0

    .line 1298
    :catchall_6
    move-exception v0

    .line 1299
    goto :goto_10

    .line 1300
    :pswitch_13
    iget-object v0, v1, Lcyc;->b:Ljava/lang/Object;

    .line 1301
    .line 1302
    move-object v2, v0

    .line 1303
    check-cast v2, Llut;

    .line 1304
    .line 1305
    iget-object v2, v2, Llut;->a:Ljava/lang/Object;

    .line 1306
    .line 1307
    move-object v5, v2

    .line 1308
    check-cast v5, Ldaz;

    .line 1309
    .line 1310
    iget-object v9, v5, Ldaz;->a:Ljava/lang/String;

    .line 1311
    .line 1312
    new-instance v17, Ljava/util/ArrayList;

    .line 1313
    .line 1314
    invoke-direct/range {v17 .. v17}, Ljava/util/ArrayList;-><init>()V

    .line 1315
    .line 1316
    .line 1317
    iget-object v1, v1, Lcyc;->a:Ljava/lang/Object;

    .line 1318
    .line 1319
    check-cast v1, Ljcv;

    .line 1320
    .line 1321
    iget-object v7, v1, Ljcv;->a:Ljava/lang/Object;

    .line 1322
    .line 1323
    move-object v1, v7

    .line 1324
    check-cast v1, Lcxc;

    .line 1325
    .line 1326
    iget-object v15, v1, Lcxc;->e:Landroidx/work/impl/WorkDatabase;

    .line 1327
    .line 1328
    new-instance v6, Lgkv;

    .line 1329
    .line 1330
    const/4 v10, 0x1

    .line 1331
    const/4 v11, 0x0

    .line 1332
    move-object/from16 v8, v17

    .line 1333
    .line 1334
    invoke-direct/range {v6 .. v11}, Lgkv;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 1335
    .line 1336
    .line 1337
    invoke-virtual {v15, v6}, Lcig;->f(Ljava/util/concurrent/Callable;)Ljava/lang/Object;

    .line 1338
    .line 1339
    .line 1340
    move-result-object v6

    .line 1341
    check-cast v6, Ldbg;

    .line 1342
    .line 1343
    if-nez v6, :cond_20

    .line 1344
    .line 1345
    invoke-static {}, Lcvy;->b()V

    .line 1346
    .line 1347
    .line 1348
    sget-object v0, Lcxc;->a:Ljava/lang/String;

    .line 1349
    .line 1350
    const-string v3, "Didn\'t find WorkSpec for id "

    .line 1351
    .line 1352
    invoke-static {v2}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 1353
    .line 1354
    .line 1355
    invoke-static {v2}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 1356
    .line 1357
    .line 1358
    move-result-object v2

    .line 1359
    invoke-virtual {v3, v2}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 1360
    .line 1361
    .line 1362
    move-result-object v2

    .line 1363
    invoke-static {v0, v2}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 1364
    .line 1365
    .line 1366
    invoke-virtual {v1, v5}, Lcxc;->f(Ldaz;)V

    .line 1367
    .line 1368
    .line 1369
    return-void

    .line 1370
    :cond_20
    iget-object v8, v1, Lcxc;->l:Ljava/lang/Object;

    .line 1371
    .line 1372
    monitor-enter v8

    .line 1373
    :try_start_d
    move-object v1, v7

    .line 1374
    check-cast v1, Lcxc;

    .line 1375
    .line 1376
    invoke-virtual {v1, v9}, Lcxc;->e(Ljava/lang/String;)Z

    .line 1377
    .line 1378
    .line 1379
    move-result v1

    .line 1380
    if-eqz v1, :cond_22

    .line 1381
    .line 1382
    move-object v1, v7

    .line 1383
    check-cast v1, Lcxc;

    .line 1384
    .line 1385
    iget-object v1, v1, Lcxc;->h:Ljava/util/Map;

    .line 1386
    .line 1387
    invoke-interface {v1, v9}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1388
    .line 1389
    .line 1390
    move-result-object v1

    .line 1391
    check-cast v1, Ljava/util/Set;

    .line 1392
    .line 1393
    invoke-interface {v1}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 1394
    .line 1395
    .line 1396
    move-result-object v3

    .line 1397
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 1398
    .line 1399
    .line 1400
    move-result-object v3

    .line 1401
    check-cast v3, Llut;

    .line 1402
    .line 1403
    iget-object v3, v3, Llut;->a:Ljava/lang/Object;

    .line 1404
    .line 1405
    check-cast v3, Ldaz;

    .line 1406
    .line 1407
    iget v3, v3, Ldaz;->b:I

    .line 1408
    .line 1409
    move-object v4, v2

    .line 1410
    check-cast v4, Ldaz;

    .line 1411
    .line 1412
    iget v4, v4, Ldaz;->b:I

    .line 1413
    .line 1414
    if-ne v3, v4, :cond_21

    .line 1415
    .line 1416
    invoke-interface {v1, v0}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 1417
    .line 1418
    .line 1419
    invoke-static {}, Lcvy;->b()V

    .line 1420
    .line 1421
    .line 1422
    invoke-static {v2}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 1423
    .line 1424
    .line 1425
    goto :goto_11

    .line 1426
    :cond_21
    check-cast v7, Lcxc;

    .line 1427
    .line 1428
    check-cast v2, Ldaz;

    .line 1429
    .line 1430
    invoke-virtual {v7, v2}, Lcxc;->f(Ldaz;)V

    .line 1431
    .line 1432
    .line 1433
    :goto_11
    monitor-exit v8

    .line 1434
    return-void

    .line 1435
    :cond_22
    iget v1, v6, Ldbg;->s:I

    .line 1436
    .line 1437
    move-object v5, v2

    .line 1438
    check-cast v5, Ldaz;

    .line 1439
    .line 1440
    iget v5, v5, Ldaz;->b:I

    .line 1441
    .line 1442
    if-eq v1, v5, :cond_23

    .line 1443
    .line 1444
    check-cast v7, Lcxc;

    .line 1445
    .line 1446
    check-cast v2, Ldaz;

    .line 1447
    .line 1448
    invoke-virtual {v7, v2}, Lcxc;->f(Ldaz;)V

    .line 1449
    .line 1450
    .line 1451
    monitor-exit v8

    .line 1452
    return-void

    .line 1453
    :cond_23
    new-instance v10, Luww;

    .line 1454
    .line 1455
    move-object v1, v7

    .line 1456
    check-cast v1, Lcxc;

    .line 1457
    .line 1458
    iget-object v11, v1, Lcxc;->c:Landroid/content/Context;

    .line 1459
    .line 1460
    move-object v1, v7

    .line 1461
    check-cast v1, Lcxc;

    .line 1462
    .line 1463
    iget-object v12, v1, Lcxc;->d:Lcvf;

    .line 1464
    .line 1465
    move-object v1, v7

    .line 1466
    check-cast v1, Lcxc;

    .line 1467
    .line 1468
    iget-object v13, v1, Lcxc;->m:Lvet;

    .line 1469
    .line 1470
    move-object/from16 v16, v6

    .line 1471
    .line 1472
    move-object v14, v7

    .line 1473
    invoke-direct/range {v10 .. v17}, Luww;-><init>(Landroid/content/Context;Lcvf;Lvet;Ldai;Landroidx/work/impl/WorkDatabase;Ldbg;Ljava/util/List;)V

    .line 1474
    .line 1475
    .line 1476
    move-object v7, v14

    .line 1477
    new-instance v1, Lcyp;

    .line 1478
    .line 1479
    invoke-direct {v1, v10}, Lcyp;-><init>(Luww;)V

    .line 1480
    .line 1481
    .line 1482
    iget-object v5, v1, Lcyp;->l:Lvet;

    .line 1483
    .line 1484
    iget-object v5, v5, Lvet;->e:Ljava/lang/Object;

    .line 1485
    .line 1486
    new-instance v6, Laddu;

    .line 1487
    .line 1488
    invoke-direct {v6, v3}, Laddu;-><init>(Ladds;)V

    .line 1489
    .line 1490
    .line 1491
    check-cast v5, Lacvs;

    .line 1492
    .line 1493
    invoke-virtual {v5, v6}, Lacvs;->plus(Lacwc;)Lacwc;

    .line 1494
    .line 1495
    .line 1496
    move-result-object v5

    .line 1497
    new-instance v6, Lbtr;

    .line 1498
    .line 1499
    const/4 v10, 0x7

    .line 1500
    invoke-direct {v6, v1, v3, v10, v3}, Lbtr;-><init>(Lcyp;Lacvx;I[B)V

    .line 1501
    .line 1502
    .line 1503
    invoke-static {v5, v4, v6}, Lbou;->X(Lacwc;ILacxw;)Lycb;

    .line 1504
    .line 1505
    .line 1506
    move-result-object v3

    .line 1507
    new-instance v5, Lcyc;

    .line 1508
    .line 1509
    invoke-direct {v5, v7, v3, v1, v4}, Lcyc;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 1510
    .line 1511
    .line 1512
    iget-object v4, v13, Lvet;->c:Ljava/lang/Object;

    .line 1513
    .line 1514
    invoke-interface {v3, v5, v4}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 1515
    .line 1516
    .line 1517
    move-object v3, v7

    .line 1518
    check-cast v3, Lcxc;

    .line 1519
    .line 1520
    iget-object v3, v3, Lcxc;->g:Ljava/util/Map;

    .line 1521
    .line 1522
    invoke-interface {v3, v9, v1}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 1523
    .line 1524
    .line 1525
    new-instance v1, Ljava/util/HashSet;

    .line 1526
    .line 1527
    invoke-direct {v1}, Ljava/util/HashSet;-><init>()V

    .line 1528
    .line 1529
    .line 1530
    invoke-virtual {v1, v0}, Ljava/util/HashSet;->add(Ljava/lang/Object;)Z

    .line 1531
    .line 1532
    .line 1533
    move-object v0, v7

    .line 1534
    check-cast v0, Lcxc;

    .line 1535
    .line 1536
    iget-object v0, v0, Lcxc;->h:Ljava/util/Map;

    .line 1537
    .line 1538
    invoke-interface {v0, v9, v1}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 1539
    .line 1540
    .line 1541
    monitor-exit v8
    :try_end_d
    .catchall {:try_start_d .. :try_end_d} :catchall_7

    .line 1542
    invoke-static {}, Lcvy;->b()V

    .line 1543
    .line 1544
    .line 1545
    invoke-virtual {v7}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 1546
    .line 1547
    .line 1548
    move-result-object v0

    .line 1549
    invoke-virtual {v0}, Ljava/lang/Class;->getSimpleName()Ljava/lang/String;

    .line 1550
    .line 1551
    .line 1552
    invoke-static {v2}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 1553
    .line 1554
    .line 1555
    return-void

    .line 1556
    :goto_12
    :try_start_e
    monitor-exit v8
    :try_end_e
    .catchall {:try_start_e .. :try_end_e} :catchall_7

    .line 1557
    throw v0

    .line 1558
    :catchall_7
    move-exception v0

    .line 1559
    goto :goto_12

    .line 1560
    :cond_24
    iget-object v7, v6, Lacjt;->o:Laclg;

    .line 1561
    .line 1562
    iget-object v0, v0, Lacjr;->a:Lacho;

    .line 1563
    .line 1564
    if-ne v7, v0, :cond_26

    .line 1565
    .line 1566
    iput-object v3, v6, Lacjt;->o:Laclg;

    .line 1567
    .line 1568
    iget-object v0, v6, Lacjt;->h:Lacjq;

    .line 1569
    .line 1570
    invoke-virtual {v0}, Lacjq;->c()V

    .line 1571
    .line 1572
    .line 1573
    sget-object v2, Labzl;->d:Labzl;

    .line 1574
    .line 1575
    invoke-virtual {v6, v2}, Lacjt;->d(Labzl;)V

    .line 1576
    .line 1577
    .line 1578
    iget-object v2, v6, Lacjt;->s:Lacog;

    .line 1579
    .line 1580
    iget-object v3, v6, Lacjt;->t:Ljava/lang/String;

    .line 1581
    .line 1582
    invoke-virtual {v0}, Lacjq;->a()Labyv;

    .line 1583
    .line 1584
    .line 1585
    move-result-object v4

    .line 1586
    invoke-static {v4}, Lacjr;->f(Labyv;)Ljava/lang/String;

    .line 1587
    .line 1588
    .line 1589
    move-result-object v4

    .line 1590
    invoke-virtual {v0}, Lacjq;->a()Labyv;

    .line 1591
    .line 1592
    .line 1593
    move-result-object v5

    .line 1594
    sget-object v6, Labzv;->b:Labyu;

    .line 1595
    .line 1596
    invoke-virtual {v5, v6}, Labyv;->a(Labyu;)Ljava/lang/Object;

    .line 1597
    .line 1598
    .line 1599
    move-result-object v5

    .line 1600
    check-cast v5, Ljava/lang/String;

    .line 1601
    .line 1602
    if-nez v5, :cond_25

    .line 1603
    .line 1604
    const-string v5, ""

    .line 1605
    .line 1606
    :cond_25
    iget-object v1, v1, Lcyc;->b:Ljava/lang/Object;

    .line 1607
    .line 1608
    invoke-interface {v1}, Lacie;->a()Ljava/lang/String;

    .line 1609
    .line 1610
    .line 1611
    move-result-object v1

    .line 1612
    invoke-virtual {v0}, Lacjq;->a()Labyv;

    .line 1613
    .line 1614
    .line 1615
    move-result-object v0

    .line 1616
    sget-object v6, Laciv;->a:Labyu;

    .line 1617
    .line 1618
    invoke-virtual {v0, v6}, Labyv;->a(Labyu;)Ljava/lang/Object;

    .line 1619
    .line 1620
    .line 1621
    move-result-object v0

    .line 1622
    check-cast v0, Lacda;

    .line 1623
    .line 1624
    invoke-static {v0}, Lacjr;->e(Lacda;)Ljava/lang/String;

    .line 1625
    .line 1626
    .line 1627
    move-result-object v0

    .line 1628
    sget-object v6, Lacog;->b:Laccx;

    .line 1629
    .line 1630
    invoke-static {v3}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 1631
    .line 1632
    .line 1633
    move-result-object v7

    .line 1634
    invoke-static {v4, v5, v1}, Lwyx;->s(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lwyx;

    .line 1635
    .line 1636
    .line 1637
    move-result-object v1

    .line 1638
    iget-object v2, v2, Lacog;->a:Laccg;

    .line 1639
    .line 1640
    invoke-interface {v2, v6, v7, v1}, Laccg;->a(Laccx;Ljava/util/List;Ljava/util/List;)V

    .line 1641
    .line 1642
    .line 1643
    sget-object v1, Lacog;->e:Laccx;

    .line 1644
    .line 1645
    invoke-static {v3}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 1646
    .line 1647
    .line 1648
    move-result-object v3

    .line 1649
    invoke-static {v0, v4, v5}, Lwyx;->s(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lwyx;

    .line 1650
    .line 1651
    .line 1652
    move-result-object v0

    .line 1653
    invoke-interface {v2, v1, v3, v0}, Laccg;->b(Laccx;Ljava/util/List;Ljava/util/List;)V

    .line 1654
    .line 1655
    .line 1656
    return-void

    .line 1657
    :cond_26
    iget-object v7, v6, Lacjt;->n:Lacho;

    .line 1658
    .line 1659
    if-ne v7, v0, :cond_2e

    .line 1660
    .line 1661
    iget-object v0, v6, Lacjt;->s:Lacog;

    .line 1662
    .line 1663
    iget-object v7, v6, Lacjt;->t:Ljava/lang/String;

    .line 1664
    .line 1665
    iget-object v8, v6, Lacjt;->h:Lacjq;

    .line 1666
    .line 1667
    invoke-virtual {v8}, Lacjq;->a()Labyv;

    .line 1668
    .line 1669
    .line 1670
    move-result-object v9

    .line 1671
    invoke-static {v9}, Lacjr;->f(Labyv;)Ljava/lang/String;

    .line 1672
    .line 1673
    .line 1674
    move-result-object v9

    .line 1675
    invoke-virtual {v8}, Lacjq;->a()Labyv;

    .line 1676
    .line 1677
    .line 1678
    move-result-object v10

    .line 1679
    sget-object v11, Labzv;->b:Labyu;

    .line 1680
    .line 1681
    invoke-virtual {v10, v11}, Labyv;->a(Labyu;)Ljava/lang/Object;

    .line 1682
    .line 1683
    .line 1684
    move-result-object v10

    .line 1685
    check-cast v10, Ljava/lang/String;

    .line 1686
    .line 1687
    if-nez v10, :cond_27

    .line 1688
    .line 1689
    const-string v10, ""

    .line 1690
    .line 1691
    :cond_27
    iget-object v0, v0, Lacog;->a:Laccg;

    .line 1692
    .line 1693
    sget-object v11, Lacog;->d:Laccx;

    .line 1694
    .line 1695
    new-array v12, v4, [Ljava/lang/Object;

    .line 1696
    .line 1697
    aput-object v7, v12, v5

    .line 1698
    .line 1699
    invoke-static {v12, v4}, Lxku;->y([Ljava/lang/Object;I)V

    .line 1700
    .line 1701
    .line 1702
    new-instance v7, Lxed;

    .line 1703
    .line 1704
    invoke-direct {v7, v12, v4}, Lxed;-><init>([Ljava/lang/Object;I)V

    .line 1705
    .line 1706
    .line 1707
    invoke-static {v9, v10}, Lwyx;->r(Ljava/lang/Object;Ljava/lang/Object;)Lwyx;

    .line 1708
    .line 1709
    .line 1710
    move-result-object v9

    .line 1711
    invoke-interface {v0, v11, v7, v9}, Laccg;->a(Laccx;Ljava/util/List;Ljava/util/List;)V

    .line 1712
    .line 1713
    .line 1714
    iget-object v0, v6, Lacjt;->p:Labzm;

    .line 1715
    .line 1716
    iget-object v0, v0, Labzm;->a:Labzl;

    .line 1717
    .line 1718
    sget-object v7, Labzl;->a:Labzl;

    .line 1719
    .line 1720
    if-ne v0, v7, :cond_28

    .line 1721
    .line 1722
    move v0, v4

    .line 1723
    goto :goto_13

    .line 1724
    :cond_28
    move v0, v5

    .line 1725
    :goto_13
    iget-object v7, v6, Lacjt;->p:Labzm;

    .line 1726
    .line 1727
    iget-object v7, v7, Labzm;->a:Labzl;

    .line 1728
    .line 1729
    const-string v9, "Expected state is CONNECTING, actual state is %s"

    .line 1730
    .line 1731
    invoke-static {v0, v9, v7}, Lwcs;->bx(ZLjava/lang/String;Ljava/lang/Object;)V

    .line 1732
    .line 1733
    .line 1734
    iget-object v0, v8, Lacjq;->c:Ljava/lang/Object;

    .line 1735
    .line 1736
    iget v7, v8, Lacjq;->a:I

    .line 1737
    .line 1738
    invoke-interface {v0, v7}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 1739
    .line 1740
    .line 1741
    move-result-object v0

    .line 1742
    check-cast v0, Labzv;

    .line 1743
    .line 1744
    iget v7, v8, Lacjq;->b:I

    .line 1745
    .line 1746
    add-int/2addr v7, v4

    .line 1747
    iput v7, v8, Lacjq;->b:I

    .line 1748
    .line 1749
    iget-object v0, v0, Labzv;->e:Ljava/util/List;

    .line 1750
    .line 1751
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 1752
    .line 1753
    .line 1754
    move-result v0

    .line 1755
    if-lt v7, v0, :cond_29

    .line 1756
    .line 1757
    iget v0, v8, Lacjq;->a:I

    .line 1758
    .line 1759
    add-int/2addr v0, v4

    .line 1760
    iput v0, v8, Lacjq;->a:I

    .line 1761
    .line 1762
    iput v5, v8, Lacjq;->b:I

    .line 1763
    .line 1764
    :cond_29
    iget v0, v8, Lacjq;->a:I

    .line 1765
    .line 1766
    iget-object v7, v8, Lacjq;->c:Ljava/lang/Object;

    .line 1767
    .line 1768
    invoke-interface {v7}, Ljava/util/List;->size()I

    .line 1769
    .line 1770
    .line 1771
    move-result v7

    .line 1772
    if-lt v0, v7, :cond_2d

    .line 1773
    .line 1774
    iput-object v3, v6, Lacjt;->n:Lacho;

    .line 1775
    .line 1776
    invoke-virtual {v8}, Lacjq;->c()V

    .line 1777
    .line 1778
    .line 1779
    iget-object v0, v1, Lcyc;->c:Ljava/lang/Object;

    .line 1780
    .line 1781
    iget-object v7, v6, Lacjt;->g:Lacdm;

    .line 1782
    .line 1783
    invoke-virtual {v7}, Lacdm;->c()V

    .line 1784
    .line 1785
    .line 1786
    check-cast v0, Lacdg;

    .line 1787
    .line 1788
    invoke-virtual {v0}, Lacdg;->g()Z

    .line 1789
    .line 1790
    .line 1791
    move-result v1

    .line 1792
    if-nez v1, :cond_2c

    .line 1793
    .line 1794
    new-instance v1, Labzm;

    .line 1795
    .line 1796
    sget-object v3, Labzl;->c:Labzl;

    .line 1797
    .line 1798
    invoke-direct {v1, v3, v0}, Labzm;-><init>(Labzl;Lacdg;)V

    .line 1799
    .line 1800
    .line 1801
    invoke-virtual {v6, v1}, Lacjt;->e(Labzm;)V

    .line 1802
    .line 1803
    .line 1804
    iget-boolean v1, v6, Lacjt;->e:Z

    .line 1805
    .line 1806
    if-nez v1, :cond_2e

    .line 1807
    .line 1808
    iget-object v1, v6, Lacjt;->u:Lacik;

    .line 1809
    .line 1810
    if-nez v1, :cond_2a

    .line 1811
    .line 1812
    new-instance v1, Lacik;

    .line 1813
    .line 1814
    invoke-direct {v1}, Lacik;-><init>()V

    .line 1815
    .line 1816
    .line 1817
    iput-object v1, v6, Lacjt;->u:Lacik;

    .line 1818
    .line 1819
    :cond_2a
    iget-object v1, v6, Lacjt;->u:Lacik;

    .line 1820
    .line 1821
    invoke-virtual {v1}, Lacik;->a()J

    .line 1822
    .line 1823
    .line 1824
    move-result-wide v8

    .line 1825
    iget-object v1, v6, Lacjt;->j:Lwsi;

    .line 1826
    .line 1827
    sget-object v3, Ljava/util/concurrent/TimeUnit;->NANOSECONDS:Ljava/util/concurrent/TimeUnit;

    .line 1828
    .line 1829
    invoke-virtual {v1, v3}, Lwsi;->a(Ljava/util/concurrent/TimeUnit;)J

    .line 1830
    .line 1831
    .line 1832
    move-result-wide v10

    .line 1833
    sub-long/2addr v8, v10

    .line 1834
    iget-object v1, v6, Lacjt;->d:Labzb;

    .line 1835
    .line 1836
    invoke-static {v0}, Lacjt;->k(Lacdg;)Ljava/lang/String;

    .line 1837
    .line 1838
    .line 1839
    move-result-object v0

    .line 1840
    new-array v3, v2, [Ljava/lang/Object;

    .line 1841
    .line 1842
    aput-object v0, v3, v5

    .line 1843
    .line 1844
    invoke-static {v8, v9}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 1845
    .line 1846
    .line 1847
    move-result-object v0

    .line 1848
    aput-object v0, v3, v4

    .line 1849
    .line 1850
    const-string v0, "TRANSIENT_FAILURE ({0}). Will reconnect after {1} ns"

    .line 1851
    .line 1852
    invoke-virtual {v1, v2, v0, v3}, Labzb;->b(ILjava/lang/String;[Ljava/lang/Object;)V

    .line 1853
    .line 1854
    .line 1855
    iget-object v0, v6, Lacjt;->v:Lzwy;

    .line 1856
    .line 1857
    if-nez v0, :cond_2b

    .line 1858
    .line 1859
    move-wide v9, v8

    .line 1860
    new-instance v8, Lybo;

    .line 1861
    .line 1862
    const/16 v0, 0xb

    .line 1863
    .line 1864
    invoke-direct {v8, v6, v0}, Lybo;-><init>(Lacjt;I)V

    .line 1865
    .line 1866
    .line 1867
    iget-object v12, v6, Lacjt;->b:Ljava/util/concurrent/ScheduledExecutorService;

    .line 1868
    .line 1869
    sget-object v11, Ljava/util/concurrent/TimeUnit;->NANOSECONDS:Ljava/util/concurrent/TimeUnit;

    .line 1870
    .line 1871
    invoke-virtual/range {v7 .. v12}, Lacdm;->d(Ljava/lang/Runnable;JLjava/util/concurrent/TimeUnit;Ljava/util/concurrent/ScheduledExecutorService;)Lzwy;

    .line 1872
    .line 1873
    .line 1874
    move-result-object v0

    .line 1875
    iput-object v0, v6, Lacjt;->v:Lzwy;

    .line 1876
    .line 1877
    goto :goto_14

    .line 1878
    :cond_2b
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 1879
    .line 1880
    const-string v1, "previous reconnectTask is not done"

    .line 1881
    .line 1882
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 1883
    .line 1884
    .line 1885
    throw v0

    .line 1886
    :cond_2c
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 1887
    .line 1888
    const-string v1, "The error status must not be OK"

    .line 1889
    .line 1890
    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 1891
    .line 1892
    .line 1893
    throw v0

    .line 1894
    :cond_2d
    invoke-virtual {v6}, Lacjt;->i()V

    .line 1895
    .line 1896
    .line 1897
    :cond_2e
    :goto_14
    return-void

    .line 1898
    nop

    .line 1899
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
