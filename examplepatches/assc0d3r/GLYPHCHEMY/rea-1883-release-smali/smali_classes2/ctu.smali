.class public final Lctu;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field static final synthetic a:Lctu;

.field public static final synthetic b:I

.field private static final c:Lacth;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    new-instance v0, Lctu;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lctu;->a:Lctu;

    .line 7
    .line 8
    sget v0, Lacyy;->a:I

    .line 9
    .line 10
    new-instance v0, Lacyj;

    .line 11
    .line 12
    const-class v1, Lctv;

    .line 13
    .line 14
    invoke-direct {v0, v1}, Lacyj;-><init>(Ljava/lang/Class;)V

    .line 15
    .line 16
    .line 17
    invoke-interface {v0}, Laczr;->c()Ljava/lang/String;

    .line 18
    .line 19
    .line 20
    new-instance v0, Lcti;

    .line 21
    .line 22
    const/4 v1, 0x6

    .line 23
    invoke-direct {v0, v1}, Lcti;-><init>(I)V

    .line 24
    .line 25
    .line 26
    new-instance v1, Lacto;

    .line 27
    .line 28
    invoke-direct {v1, v0}, Lacto;-><init>(Lacxh;)V

    .line 29
    .line 30
    .line 31
    sput-object v1, Lctu;->c:Lacth;

    .line 32
    .line 33
    return-void
.end method


# virtual methods
.method public final a(Landroid/content/Context;)Lctv;
    .locals 13

    .line 1
    const-string p0, "Illegal return type for \'onWindowLayoutChangeListenerRemoved\': "

    .line 2
    .line 3
    const-string v0, "Illegal return type for \'onWindowLayoutChangeListenerAdded\': "

    .line 4
    .line 5
    const-string v1, "Illegal return type for \'getWindowLayoutInfo\': "

    .line 6
    .line 7
    const-string v2, "Illegal return type for \'setSidecarCallback\': "

    .line 8
    .line 9
    sget-object v3, Lctu;->c:Lacth;

    .line 10
    .line 11
    invoke-interface {v3}, Lacth;->a()Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    move-result-object v3

    .line 15
    check-cast v3, Lcui;

    .line 16
    .line 17
    if-nez v3, :cond_11

    .line 18
    .line 19
    sget-object v3, Lcuu;->a:Lcuu;

    .line 20
    .line 21
    if-nez v3, :cond_10

    .line 22
    .line 23
    sget-object v3, Lcuu;->b:Ljava/util/concurrent/locks/ReentrantLock;

    .line 24
    .line 25
    invoke-interface {v3}, Ljava/util/concurrent/locks/Lock;->lock()V

    .line 26
    .line 27
    .line 28
    :try_start_0
    sget-object v4, Lcuu;->a:Lcuu;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 29
    .line 30
    if-nez v4, :cond_f

    .line 31
    .line 32
    const/4 v4, 0x0

    .line 33
    :try_start_1
    invoke-static {}, Lbbc;->s()Lcrs;

    .line 34
    .line 35
    .line 36
    move-result-object v5

    .line 37
    if-eqz v5, :cond_e

    .line 38
    .line 39
    sget-object v6, Lcrs;->a:Lcrs;

    .line 40
    .line 41
    invoke-virtual {v5, v6}, Lcrs;->a(Lcrs;)I

    .line 42
    .line 43
    .line 44
    move-result v5

    .line 45
    if-ltz v5, :cond_e

    .line 46
    .line 47
    new-instance v5, Lcus;

    .line 48
    .line 49
    invoke-direct {v5, p1}, Lcus;-><init>(Landroid/content/Context;)V

    .line 50
    .line 51
    .line 52
    iget-object v6, v5, Lcus;->a:Landroidx/window/sidecar/SidecarInterface;

    .line 53
    .line 54
    const/4 v7, 0x0

    .line 55
    const/4 v8, 0x1

    .line 56
    if-eqz v6, :cond_0

    .line 57
    .line 58
    invoke-virtual {v6}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 59
    .line 60
    .line 61
    move-result-object v9

    .line 62
    if-eqz v9, :cond_0

    .line 63
    .line 64
    const-string v10, "setSidecarCallback"

    .line 65
    .line 66
    new-array v11, v8, [Ljava/lang/Class;

    .line 67
    .line 68
    const-class v12, Landroidx/window/sidecar/SidecarInterface$SidecarCallback;

    .line 69
    .line 70
    aput-object v12, v11, v7

    .line 71
    .line 72
    invoke-virtual {v9, v10, v11}, Ljava/lang/Class;->getMethod(Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;

    .line 73
    .line 74
    .line 75
    move-result-object v9

    .line 76
    goto :goto_0

    .line 77
    :cond_0
    move-object v9, v4

    .line 78
    :goto_0
    if-eqz v9, :cond_1

    .line 79
    .line 80
    invoke-virtual {v9}, Ljava/lang/reflect/Method;->getReturnType()Ljava/lang/Class;

    .line 81
    .line 82
    .line 83
    move-result-object v9

    .line 84
    goto :goto_1

    .line 85
    :cond_1
    move-object v9, v4

    .line 86
    :goto_1
    sget-object v10, Ljava/lang/Void;->TYPE:Ljava/lang/Class;

    .line 87
    .line 88
    invoke-static {v9, v10}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 89
    .line 90
    .line 91
    move-result v10
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 92
    if-eqz v10, :cond_d

    .line 93
    .line 94
    const-class v2, Landroid/os/IBinder;

    .line 95
    .line 96
    if-eqz v6, :cond_2

    .line 97
    .line 98
    :try_start_2
    invoke-interface {v6}, Landroidx/window/sidecar/SidecarInterface;->getDeviceState()Landroidx/window/sidecar/SidecarDeviceState;

    .line 99
    .line 100
    .line 101
    invoke-interface {v6, v8}, Landroidx/window/sidecar/SidecarInterface;->onDeviceStateListenersChanged(Z)V

    .line 102
    .line 103
    .line 104
    invoke-virtual {v6}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 105
    .line 106
    .line 107
    move-result-object v9

    .line 108
    if-eqz v9, :cond_2

    .line 109
    .line 110
    const-string v10, "getWindowLayoutInfo"

    .line 111
    .line 112
    new-array v11, v8, [Ljava/lang/Class;

    .line 113
    .line 114
    aput-object v2, v11, v7

    .line 115
    .line 116
    invoke-virtual {v9, v10, v11}, Ljava/lang/Class;->getMethod(Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;

    .line 117
    .line 118
    .line 119
    move-result-object v9

    .line 120
    goto :goto_2

    .line 121
    :cond_2
    move-object v9, v4

    .line 122
    :goto_2
    if-eqz v9, :cond_3

    .line 123
    .line 124
    invoke-virtual {v9}, Ljava/lang/reflect/Method;->getReturnType()Ljava/lang/Class;

    .line 125
    .line 126
    .line 127
    move-result-object v9

    .line 128
    goto :goto_3

    .line 129
    :cond_3
    move-object v9, v4

    .line 130
    :goto_3
    const-class v10, Landroidx/window/sidecar/SidecarWindowLayoutInfo;

    .line 131
    .line 132
    invoke-static {v9, v10}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 133
    .line 134
    .line 135
    move-result v10

    .line 136
    if-eqz v10, :cond_c

    .line 137
    .line 138
    if-eqz v6, :cond_4

    .line 139
    .line 140
    invoke-virtual {v6}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 141
    .line 142
    .line 143
    move-result-object v1

    .line 144
    if-eqz v1, :cond_4

    .line 145
    .line 146
    const-string v9, "onWindowLayoutChangeListenerAdded"

    .line 147
    .line 148
    new-array v10, v8, [Ljava/lang/Class;

    .line 149
    .line 150
    aput-object v2, v10, v7

    .line 151
    .line 152
    invoke-virtual {v1, v9, v10}, Ljava/lang/Class;->getMethod(Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;

    .line 153
    .line 154
    .line 155
    move-result-object v1

    .line 156
    goto :goto_4

    .line 157
    :cond_4
    move-object v1, v4

    .line 158
    :goto_4
    if-eqz v1, :cond_5

    .line 159
    .line 160
    invoke-virtual {v1}, Ljava/lang/reflect/Method;->getReturnType()Ljava/lang/Class;

    .line 161
    .line 162
    .line 163
    move-result-object v1

    .line 164
    goto :goto_5

    .line 165
    :cond_5
    move-object v1, v4

    .line 166
    :goto_5
    sget-object v9, Ljava/lang/Void;->TYPE:Ljava/lang/Class;

    .line 167
    .line 168
    invoke-static {v1, v9}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 169
    .line 170
    .line 171
    move-result v9

    .line 172
    if-eqz v9, :cond_b

    .line 173
    .line 174
    if-eqz v6, :cond_6

    .line 175
    .line 176
    invoke-virtual {v6}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 177
    .line 178
    .line 179
    move-result-object v0

    .line 180
    if-eqz v0, :cond_6

    .line 181
    .line 182
    const-string v1, "onWindowLayoutChangeListenerRemoved"

    .line 183
    .line 184
    new-array v6, v8, [Ljava/lang/Class;

    .line 185
    .line 186
    aput-object v2, v6, v7

    .line 187
    .line 188
    invoke-virtual {v0, v1, v6}, Ljava/lang/Class;->getMethod(Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;

    .line 189
    .line 190
    .line 191
    move-result-object v0

    .line 192
    goto :goto_6

    .line 193
    :cond_6
    move-object v0, v4

    .line 194
    :goto_6
    if-eqz v0, :cond_7

    .line 195
    .line 196
    invoke-virtual {v0}, Ljava/lang/reflect/Method;->getReturnType()Ljava/lang/Class;

    .line 197
    .line 198
    .line 199
    move-result-object v0

    .line 200
    goto :goto_7

    .line 201
    :cond_7
    move-object v0, v4

    .line 202
    :goto_7
    sget-object v1, Ljava/lang/Void;->TYPE:Ljava/lang/Class;

    .line 203
    .line 204
    invoke-static {v0, v1}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 205
    .line 206
    .line 207
    move-result v1

    .line 208
    if-eqz v1, :cond_a

    .line 209
    .line 210
    new-instance p0, Landroidx/window/sidecar/SidecarDeviceState;

    .line 211
    .line 212
    invoke-direct {p0}, Landroidx/window/sidecar/SidecarDeviceState;-><init>()V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 213
    .line 214
    .line 215
    const/4 v0, 0x3

    .line 216
    :try_start_3
    iput v0, p0, Landroidx/window/sidecar/SidecarDeviceState;->posture:I
    :try_end_3
    .catch Ljava/lang/NoSuchFieldError; {:try_start_3 .. :try_end_3} :catch_0
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 217
    .line 218
    goto :goto_8

    .line 219
    :catch_0
    :try_start_4
    const-class v1, Landroidx/window/sidecar/SidecarDeviceState;

    .line 220
    .line 221
    const-string v2, "setPosture"

    .line 222
    .line 223
    new-array v6, v8, [Ljava/lang/Class;

    .line 224
    .line 225
    sget-object v9, Ljava/lang/Integer;->TYPE:Ljava/lang/Class;

    .line 226
    .line 227
    aput-object v9, v6, v7

    .line 228
    .line 229
    invoke-virtual {v1, v2, v6}, Ljava/lang/Class;->getMethod(Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;

    .line 230
    .line 231
    .line 232
    move-result-object v1

    .line 233
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 234
    .line 235
    .line 236
    move-result-object v2

    .line 237
    new-array v6, v8, [Ljava/lang/Object;

    .line 238
    .line 239
    aput-object v2, v6, v7

    .line 240
    .line 241
    invoke-virtual {v1, p0, v6}, Ljava/lang/reflect/Method;->invoke(Ljava/lang/Object;[Ljava/lang/Object;)Ljava/lang/Object;

    .line 242
    .line 243
    .line 244
    const-class v1, Landroidx/window/sidecar/SidecarDeviceState;

    .line 245
    .line 246
    const-string v2, "getPosture"

    .line 247
    .line 248
    invoke-virtual {v1, v2, v4}, Ljava/lang/Class;->getMethod(Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;

    .line 249
    .line 250
    .line 251
    move-result-object v1

    .line 252
    invoke-virtual {v1, p0, v4}, Ljava/lang/reflect/Method;->invoke(Ljava/lang/Object;[Ljava/lang/Object;)Ljava/lang/Object;

    .line 253
    .line 254
    .line 255
    move-result-object p0

    .line 256
    const-string v1, "null cannot be cast to non-null type kotlin.Int"

    .line 257
    .line 258
    invoke-static {p0, v1}, Lacyo;->d(Ljava/lang/Object;Ljava/lang/String;)V

    .line 259
    .line 260
    .line 261
    check-cast p0, Ljava/lang/Integer;

    .line 262
    .line 263
    invoke-virtual {p0}, Ljava/lang/Integer;->intValue()I

    .line 264
    .line 265
    .line 266
    move-result p0

    .line 267
    if-ne p0, v0, :cond_9

    .line 268
    .line 269
    :goto_8
    new-instance p0, Landroidx/window/sidecar/SidecarDisplayFeature;

    .line 270
    .line 271
    invoke-direct {p0}, Landroidx/window/sidecar/SidecarDisplayFeature;-><init>()V

    .line 272
    .line 273
    .line 274
    invoke-virtual {p0}, Landroidx/window/sidecar/SidecarDisplayFeature;->getRect()Landroid/graphics/Rect;

    .line 275
    .line 276
    .line 277
    move-result-object v0

    .line 278
    const-string v1, "getRect(...)"

    .line 279
    .line 280
    invoke-static {v0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 281
    .line 282
    .line 283
    invoke-virtual {p0, v0}, Landroidx/window/sidecar/SidecarDisplayFeature;->setRect(Landroid/graphics/Rect;)V

    .line 284
    .line 285
    .line 286
    invoke-virtual {p0}, Landroidx/window/sidecar/SidecarDisplayFeature;->getType()I

    .line 287
    .line 288
    .line 289
    invoke-virtual {p0, v8}, Landroidx/window/sidecar/SidecarDisplayFeature;->setType(I)V

    .line 290
    .line 291
    .line 292
    new-instance v0, Landroidx/window/sidecar/SidecarWindowLayoutInfo;

    .line 293
    .line 294
    invoke-direct {v0}, Landroidx/window/sidecar/SidecarWindowLayoutInfo;-><init>()V
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_0

    .line 295
    .line 296
    .line 297
    :try_start_5
    iget-object p0, v0, Landroidx/window/sidecar/SidecarWindowLayoutInfo;->displayFeatures:Ljava/util/List;
    :try_end_5
    .catch Ljava/lang/NoSuchFieldError; {:try_start_5 .. :try_end_5} :catch_1
    .catchall {:try_start_5 .. :try_end_5} :catchall_0

    .line 298
    .line 299
    goto :goto_9

    .line 300
    :catch_1
    :try_start_6
    new-instance v1, Ljava/util/ArrayList;

    .line 301
    .line 302
    invoke-direct {v1}, Ljava/util/ArrayList;-><init>()V

    .line 303
    .line 304
    .line 305
    invoke-interface {v1, p0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 306
    .line 307
    .line 308
    const-class p0, Landroidx/window/sidecar/SidecarWindowLayoutInfo;

    .line 309
    .line 310
    const-string v2, "setDisplayFeatures"

    .line 311
    .line 312
    new-array v6, v8, [Ljava/lang/Class;

    .line 313
    .line 314
    const-class v9, Ljava/util/List;

    .line 315
    .line 316
    aput-object v9, v6, v7

    .line 317
    .line 318
    invoke-virtual {p0, v2, v6}, Ljava/lang/Class;->getMethod(Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;

    .line 319
    .line 320
    .line 321
    move-result-object p0

    .line 322
    new-array v2, v8, [Ljava/lang/Object;

    .line 323
    .line 324
    aput-object v1, v2, v7

    .line 325
    .line 326
    invoke-virtual {p0, v0, v2}, Ljava/lang/reflect/Method;->invoke(Ljava/lang/Object;[Ljava/lang/Object;)Ljava/lang/Object;

    .line 327
    .line 328
    .line 329
    const-class p0, Landroidx/window/sidecar/SidecarWindowLayoutInfo;

    .line 330
    .line 331
    const-string v2, "getDisplayFeatures"

    .line 332
    .line 333
    invoke-virtual {p0, v2, v4}, Ljava/lang/Class;->getMethod(Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;

    .line 334
    .line 335
    .line 336
    move-result-object p0

    .line 337
    invoke-virtual {p0, v0, v4}, Ljava/lang/reflect/Method;->invoke(Ljava/lang/Object;[Ljava/lang/Object;)Ljava/lang/Object;

    .line 338
    .line 339
    .line 340
    move-result-object p0

    .line 341
    const-string v0, "null cannot be cast to non-null type kotlin.collections.List<androidx.window.sidecar.SidecarDisplayFeature>"

    .line 342
    .line 343
    invoke-static {p0, v0}, Lacyo;->d(Ljava/lang/Object;Ljava/lang/String;)V

    .line 344
    .line 345
    .line 346
    check-cast p0, Ljava/util/List;

    .line 347
    .line 348
    invoke-static {v1, p0}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 349
    .line 350
    .line 351
    move-result p0

    .line 352
    if-eqz p0, :cond_8

    .line 353
    .line 354
    :goto_9
    move-object v4, v5

    .line 355
    goto :goto_a

    .line 356
    :cond_8
    new-instance p0, Ljava/lang/Exception;

    .line 357
    .line 358
    const-string v0, "Invalid display feature getter/setter"

    .line 359
    .line 360
    invoke-direct {p0, v0}, Ljava/lang/Exception;-><init>(Ljava/lang/String;)V

    .line 361
    .line 362
    .line 363
    throw p0

    .line 364
    :cond_9
    new-instance p0, Ljava/lang/Exception;

    .line 365
    .line 366
    const-string v0, "Invalid device posture getter/setter"

    .line 367
    .line 368
    invoke-direct {p0, v0}, Ljava/lang/Exception;-><init>(Ljava/lang/String;)V

    .line 369
    .line 370
    .line 371
    throw p0

    .line 372
    :cond_a
    new-instance v1, Ljava/lang/NoSuchMethodException;

    .line 373
    .line 374
    new-instance v2, Ljava/lang/StringBuilder;

    .line 375
    .line 376
    invoke-direct {v2, p0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 377
    .line 378
    .line 379
    invoke-virtual {v2, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 380
    .line 381
    .line 382
    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 383
    .line 384
    .line 385
    move-result-object p0

    .line 386
    invoke-direct {v1, p0}, Ljava/lang/NoSuchMethodException;-><init>(Ljava/lang/String;)V

    .line 387
    .line 388
    .line 389
    throw v1

    .line 390
    :cond_b
    new-instance p0, Ljava/lang/NoSuchMethodException;

    .line 391
    .line 392
    new-instance v2, Ljava/lang/StringBuilder;

    .line 393
    .line 394
    invoke-direct {v2, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 395
    .line 396
    .line 397
    invoke-virtual {v2, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 398
    .line 399
    .line 400
    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 401
    .line 402
    .line 403
    move-result-object v0

    .line 404
    invoke-direct {p0, v0}, Ljava/lang/NoSuchMethodException;-><init>(Ljava/lang/String;)V

    .line 405
    .line 406
    .line 407
    throw p0

    .line 408
    :cond_c
    new-instance p0, Ljava/lang/NoSuchMethodException;

    .line 409
    .line 410
    new-instance v0, Ljava/lang/StringBuilder;

    .line 411
    .line 412
    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 413
    .line 414
    .line 415
    invoke-virtual {v0, v9}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 416
    .line 417
    .line 418
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 419
    .line 420
    .line 421
    move-result-object v0

    .line 422
    invoke-direct {p0, v0}, Ljava/lang/NoSuchMethodException;-><init>(Ljava/lang/String;)V

    .line 423
    .line 424
    .line 425
    throw p0

    .line 426
    :cond_d
    new-instance p0, Ljava/lang/NoSuchMethodException;

    .line 427
    .line 428
    new-instance v0, Ljava/lang/StringBuilder;

    .line 429
    .line 430
    invoke-direct {v0, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 431
    .line 432
    .line 433
    invoke-virtual {v0, v9}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 434
    .line 435
    .line 436
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 437
    .line 438
    .line 439
    move-result-object v0

    .line 440
    invoke-direct {p0, v0}, Ljava/lang/NoSuchMethodException;-><init>(Ljava/lang/String;)V

    .line 441
    .line 442
    .line 443
    throw p0
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_0

    .line 444
    :catchall_0
    :cond_e
    :goto_a
    :try_start_7
    new-instance p0, Lcuu;

    .line 445
    .line 446
    invoke-direct {p0, v4}, Lcuu;-><init>(Lcus;)V

    .line 447
    .line 448
    .line 449
    sput-object p0, Lcuu;->a:Lcuu;
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_1

    .line 450
    .line 451
    :cond_f
    invoke-interface {v3}, Ljava/util/concurrent/locks/Lock;->unlock()V

    .line 452
    .line 453
    .line 454
    goto :goto_b

    .line 455
    :catchall_1
    move-exception p0

    .line 456
    invoke-interface {v3}, Ljava/util/concurrent/locks/Lock;->unlock()V

    .line 457
    .line 458
    .line 459
    throw p0

    .line 460
    :cond_10
    :goto_b
    sget-object v3, Lcuu;->a:Lcuu;

    .line 461
    .line 462
    invoke-static {v3}, Lacyo;->c(Ljava/lang/Object;)V

    .line 463
    .line 464
    .line 465
    :cond_11
    sget p0, Lcue;->a:I

    .line 466
    .line 467
    sget-object p0, Lcud;->a:Lcue;

    .line 468
    .line 469
    if-nez p0, :cond_13

    .line 470
    .line 471
    sget-object p0, Lcud;->b:Ljava/util/concurrent/locks/ReentrantLock;

    .line 472
    .line 473
    invoke-interface {p0}, Ljava/util/concurrent/locks/Lock;->lock()V

    .line 474
    .line 475
    .line 476
    :try_start_8
    sget-object v0, Lcud;->a:Lcue;

    .line 477
    .line 478
    if-nez v0, :cond_12

    .line 479
    .line 480
    invoke-virtual {p1}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 481
    .line 482
    .line 483
    move-result-object p1

    .line 484
    const-string v0, "input"

    .line 485
    .line 486
    invoke-virtual {p1, v0}, Landroid/content/Context;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    .line 487
    .line 488
    .line 489
    move-result-object p1

    .line 490
    const-string v0, "null cannot be cast to non-null type android.hardware.input.InputManager"

    .line 491
    .line 492
    invoke-static {p1, v0}, Lacyo;->d(Ljava/lang/Object;Ljava/lang/String;)V

    .line 493
    .line 494
    .line 495
    check-cast p1, Landroid/hardware/input/InputManager;

    .line 496
    .line 497
    new-instance v0, Ldir;

    .line 498
    .line 499
    invoke-direct {v0, p1}, Ldir;-><init>(Landroid/hardware/input/InputManager;)V

    .line 500
    .line 501
    .line 502
    sget-object p1, Lcub;->a:Lcua;

    .line 503
    .line 504
    invoke-virtual {p1}, Lcua;->b()Lcub;

    .line 505
    .line 506
    .line 507
    move-result-object p1

    .line 508
    const-string v1, "windowMetricsCalculator"

    .line 509
    .line 510
    invoke-static {p1, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 511
    .line 512
    .line 513
    new-instance p1, Lcuh;

    .line 514
    .line 515
    invoke-direct {p1, v0}, Lcuh;-><init>(Ldir;)V

    .line 516
    .line 517
    .line 518
    new-instance p1, Lcuf;

    .line 519
    .line 520
    invoke-direct {p1}, Lcuf;-><init>()V

    .line 521
    .line 522
    .line 523
    sput-object p1, Lcud;->a:Lcue;
    :try_end_8
    .catchall {:try_start_8 .. :try_end_8} :catchall_2

    .line 524
    .line 525
    :cond_12
    invoke-interface {p0}, Ljava/util/concurrent/locks/Lock;->unlock()V

    .line 526
    .line 527
    .line 528
    goto :goto_c

    .line 529
    :catchall_2
    move-exception p1

    .line 530
    invoke-interface {p0}, Ljava/util/concurrent/locks/Lock;->unlock()V

    .line 531
    .line 532
    .line 533
    throw p1

    .line 534
    :cond_13
    :goto_c
    sget-object p0, Lcud;->a:Lcue;

    .line 535
    .line 536
    invoke-static {p0}, Lacyo;->c(Ljava/lang/Object;)V

    .line 537
    .line 538
    .line 539
    new-instance p1, Lctw;

    .line 540
    .line 541
    new-instance v0, Lcuc;

    .line 542
    .line 543
    invoke-direct {v0}, Lcuc;-><init>()V

    .line 544
    .line 545
    .line 546
    new-instance v0, Lhej;

    .line 547
    .line 548
    invoke-direct {v0}, Lhej;-><init>()V

    .line 549
    .line 550
    .line 551
    invoke-direct {p1, v3, p0}, Lctw;-><init>(Lcui;Lcue;)V

    .line 552
    .line 553
    .line 554
    return-object p1
.end method
