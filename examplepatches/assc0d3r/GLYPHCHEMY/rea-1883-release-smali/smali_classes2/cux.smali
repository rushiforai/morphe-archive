.class public final Lcux;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lcuw;


# static fields
.field public static final b:Lcux;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    new-instance v0, Lcux;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lcux;->b:Lcux;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a(Landroid/app/Activity;)Landroid/graphics/Rect;
    .locals 10

    .line 1
    const-string p0, "activity"

    .line 2
    .line 3
    invoke-static {p1, p0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    new-instance p0, Landroid/graphics/Rect;

    .line 7
    .line 8
    invoke-direct {p0}, Landroid/graphics/Rect;-><init>()V

    .line 9
    .line 10
    .line 11
    invoke-virtual {p1}, Landroid/app/Activity;->getResources()Landroid/content/res/Resources;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    invoke-virtual {v0}, Landroid/content/res/Resources;->getConfiguration()Landroid/content/res/Configuration;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    invoke-static {}, Landroid/os/StrictMode;->getVmPolicy()Landroid/os/StrictMode$VmPolicy;

    .line 20
    .line 21
    .line 22
    move-result-object v1

    .line 23
    const/4 v2, 0x1

    .line 24
    const/4 v3, 0x0

    .line 25
    :try_start_0
    sget-object v4, Landroid/os/StrictMode$VmPolicy;->LAX:Landroid/os/StrictMode$VmPolicy;

    .line 26
    .line 27
    invoke-static {v4}, Landroid/os/StrictMode;->setVmPolicy(Landroid/os/StrictMode$VmPolicy;)V

    .line 28
    .line 29
    .line 30
    const-class v4, Landroid/content/res/Configuration;

    .line 31
    .line 32
    const-string v5, "windowConfiguration"

    .line 33
    .line 34
    invoke-virtual {v4, v5}, Ljava/lang/Class;->getDeclaredField(Ljava/lang/String;)Ljava/lang/reflect/Field;

    .line 35
    .line 36
    .line 37
    move-result-object v4

    .line 38
    invoke-virtual {v4, v2}, Ljava/lang/reflect/Field;->setAccessible(Z)V

    .line 39
    .line 40
    .line 41
    invoke-virtual {v4, v0}, Ljava/lang/reflect/Field;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 42
    .line 43
    .line 44
    move-result-object v0

    .line 45
    invoke-static {p1}, Lbbc;->q(Landroid/app/Activity;)Z

    .line 46
    .line 47
    .line 48
    move-result v4
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 49
    const-string v5, "null cannot be cast to non-null type android.graphics.Rect"

    .line 50
    .line 51
    if-eqz v4, :cond_0

    .line 52
    .line 53
    :try_start_1
    invoke-virtual {v0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 54
    .line 55
    .line 56
    move-result-object v4

    .line 57
    const-string v6, "getBounds"

    .line 58
    .line 59
    invoke-virtual {v4, v6, v3}, Ljava/lang/Class;->getDeclaredMethod(Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;

    .line 60
    .line 61
    .line 62
    move-result-object v4

    .line 63
    invoke-virtual {v4, v0, v3}, Ljava/lang/reflect/Method;->invoke(Ljava/lang/Object;[Ljava/lang/Object;)Ljava/lang/Object;

    .line 64
    .line 65
    .line 66
    move-result-object v0

    .line 67
    invoke-static {v0, v5}, Lacyo;->d(Ljava/lang/Object;Ljava/lang/String;)V

    .line 68
    .line 69
    .line 70
    check-cast v0, Landroid/graphics/Rect;

    .line 71
    .line 72
    invoke-virtual {p0, v0}, Landroid/graphics/Rect;->set(Landroid/graphics/Rect;)V

    .line 73
    .line 74
    .line 75
    goto :goto_0

    .line 76
    :cond_0
    invoke-virtual {v0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 77
    .line 78
    .line 79
    move-result-object v4

    .line 80
    const-string v6, "getAppBounds"

    .line 81
    .line 82
    invoke-virtual {v4, v6, v3}, Ljava/lang/Class;->getDeclaredMethod(Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;

    .line 83
    .line 84
    .line 85
    move-result-object v4

    .line 86
    invoke-virtual {v4, v0, v3}, Ljava/lang/reflect/Method;->invoke(Ljava/lang/Object;[Ljava/lang/Object;)Ljava/lang/Object;

    .line 87
    .line 88
    .line 89
    move-result-object v0

    .line 90
    invoke-static {v0, v5}, Lacyo;->d(Ljava/lang/Object;Ljava/lang/String;)V

    .line 91
    .line 92
    .line 93
    check-cast v0, Landroid/graphics/Rect;

    .line 94
    .line 95
    invoke-virtual {p0, v0}, Landroid/graphics/Rect;->set(Landroid/graphics/Rect;)V
    :try_end_1
    .catch Ljava/lang/Exception; {:try_start_1 .. :try_end_1} :catch_0
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 96
    .line 97
    .line 98
    goto :goto_0

    .line 99
    :catch_0
    move-exception v0

    .line 100
    :try_start_2
    instance-of v4, v0, Ljava/lang/NoSuchFieldException;

    .line 101
    .line 102
    if-nez v4, :cond_1

    .line 103
    .line 104
    instance-of v4, v0, Ljava/lang/NoSuchMethodException;

    .line 105
    .line 106
    if-nez v4, :cond_1

    .line 107
    .line 108
    instance-of v4, v0, Ljava/lang/IllegalAccessException;

    .line 109
    .line 110
    if-nez v4, :cond_1

    .line 111
    .line 112
    instance-of v4, v0, Ljava/lang/reflect/InvocationTargetException;

    .line 113
    .line 114
    if-nez v4, :cond_1

    .line 115
    .line 116
    throw v0

    .line 117
    :cond_1
    sget-object v4, Lcuv;->b:Ljava/lang/String;

    .line 118
    .line 119
    invoke-static {v4, v0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 120
    .line 121
    .line 122
    invoke-virtual {p1}, Landroid/app/Activity;->getWindowManager()Landroid/view/WindowManager;

    .line 123
    .line 124
    .line 125
    move-result-object v0

    .line 126
    invoke-interface {v0}, Landroid/view/WindowManager;->getDefaultDisplay()Landroid/view/Display;

    .line 127
    .line 128
    .line 129
    move-result-object v0

    .line 130
    invoke-virtual {v0, p0}, Landroid/view/Display;->getRectSize(Landroid/graphics/Rect;)V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 131
    .line 132
    .line 133
    :goto_0
    invoke-static {v1}, Landroid/os/StrictMode;->setVmPolicy(Landroid/os/StrictMode$VmPolicy;)V

    .line 134
    .line 135
    .line 136
    invoke-virtual {p1}, Landroid/app/Activity;->getWindowManager()Landroid/view/WindowManager;

    .line 137
    .line 138
    .line 139
    move-result-object v0

    .line 140
    invoke-interface {v0}, Landroid/view/WindowManager;->getDefaultDisplay()Landroid/view/Display;

    .line 141
    .line 142
    .line 143
    move-result-object v0

    .line 144
    new-instance v1, Landroid/graphics/Point;

    .line 145
    .line 146
    invoke-direct {v1}, Landroid/graphics/Point;-><init>()V

    .line 147
    .line 148
    .line 149
    invoke-virtual {v0, v1}, Landroid/view/Display;->getRealSize(Landroid/graphics/Point;)V

    .line 150
    .line 151
    .line 152
    invoke-static {p1}, Lbbc;->q(Landroid/app/Activity;)Z

    .line 153
    .line 154
    .line 155
    move-result v4

    .line 156
    const/4 v5, 0x0

    .line 157
    if-nez v4, :cond_4

    .line 158
    .line 159
    invoke-static {p1}, Lbbc;->o(Landroid/content/Context;)I

    .line 160
    .line 161
    .line 162
    move-result v4

    .line 163
    iget v6, p0, Landroid/graphics/Rect;->bottom:I

    .line 164
    .line 165
    add-int/2addr v6, v4

    .line 166
    iget v7, v1, Landroid/graphics/Point;->y:I

    .line 167
    .line 168
    if-ne v6, v7, :cond_2

    .line 169
    .line 170
    iget v6, p0, Landroid/graphics/Rect;->bottom:I

    .line 171
    .line 172
    add-int/2addr v6, v4

    .line 173
    iput v6, p0, Landroid/graphics/Rect;->bottom:I

    .line 174
    .line 175
    goto :goto_1

    .line 176
    :cond_2
    iget v6, p0, Landroid/graphics/Rect;->right:I

    .line 177
    .line 178
    add-int/2addr v6, v4

    .line 179
    iget v7, v1, Landroid/graphics/Point;->x:I

    .line 180
    .line 181
    if-ne v6, v7, :cond_3

    .line 182
    .line 183
    iget v6, p0, Landroid/graphics/Rect;->right:I

    .line 184
    .line 185
    add-int/2addr v6, v4

    .line 186
    iput v6, p0, Landroid/graphics/Rect;->right:I

    .line 187
    .line 188
    goto :goto_1

    .line 189
    :cond_3
    iget v6, p0, Landroid/graphics/Rect;->left:I

    .line 190
    .line 191
    if-ne v6, v4, :cond_4

    .line 192
    .line 193
    iput v5, p0, Landroid/graphics/Rect;->left:I

    .line 194
    .line 195
    :cond_4
    :goto_1
    invoke-virtual {p0}, Landroid/graphics/Rect;->width()I

    .line 196
    .line 197
    .line 198
    move-result v4

    .line 199
    iget v6, v1, Landroid/graphics/Point;->x:I

    .line 200
    .line 201
    if-lt v4, v6, :cond_5

    .line 202
    .line 203
    invoke-virtual {p0}, Landroid/graphics/Rect;->height()I

    .line 204
    .line 205
    .line 206
    move-result v4

    .line 207
    iget v6, v1, Landroid/graphics/Point;->y:I

    .line 208
    .line 209
    if-ge v4, v6, :cond_b

    .line 210
    .line 211
    :cond_5
    invoke-static {p1}, Lbbc;->q(Landroid/app/Activity;)Z

    .line 212
    .line 213
    .line 214
    move-result p1

    .line 215
    if-nez p1, :cond_b

    .line 216
    .line 217
    invoke-static {v0}, Lacyo;->c(Ljava/lang/Object;)V

    .line 218
    .line 219
    .line 220
    invoke-static {}, Landroid/os/StrictMode;->getVmPolicy()Landroid/os/StrictMode$VmPolicy;

    .line 221
    .line 222
    .line 223
    move-result-object p1

    .line 224
    :try_start_3
    sget-object v4, Landroid/os/StrictMode$VmPolicy;->LAX:Landroid/os/StrictMode$VmPolicy;

    .line 225
    .line 226
    invoke-static {v4}, Landroid/os/StrictMode;->setVmPolicy(Landroid/os/StrictMode$VmPolicy;)V

    .line 227
    .line 228
    .line 229
    const-string v4, "android.view.DisplayInfo"

    .line 230
    .line 231
    invoke-static {v4}, Ljava/lang/Class;->forName(Ljava/lang/String;)Ljava/lang/Class;

    .line 232
    .line 233
    .line 234
    move-result-object v4

    .line 235
    invoke-virtual {v4, v3}, Ljava/lang/Class;->getConstructor([Ljava/lang/Class;)Ljava/lang/reflect/Constructor;

    .line 236
    .line 237
    .line 238
    move-result-object v4

    .line 239
    invoke-virtual {v4, v2}, Ljava/lang/reflect/Constructor;->setAccessible(Z)V

    .line 240
    .line 241
    .line 242
    invoke-virtual {v4, v3}, Ljava/lang/reflect/Constructor;->newInstance([Ljava/lang/Object;)Ljava/lang/Object;

    .line 243
    .line 244
    .line 245
    move-result-object v4

    .line 246
    invoke-virtual {v0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 247
    .line 248
    .line 249
    move-result-object v6

    .line 250
    const-string v7, "getDisplayInfo"

    .line 251
    .line 252
    invoke-virtual {v4}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 253
    .line 254
    .line 255
    move-result-object v8

    .line 256
    new-array v9, v2, [Ljava/lang/Class;

    .line 257
    .line 258
    aput-object v8, v9, v5

    .line 259
    .line 260
    invoke-virtual {v6, v7, v9}, Ljava/lang/Class;->getDeclaredMethod(Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;

    .line 261
    .line 262
    .line 263
    move-result-object v6

    .line 264
    invoke-virtual {v6, v2}, Ljava/lang/reflect/Method;->setAccessible(Z)V

    .line 265
    .line 266
    .line 267
    new-array v7, v2, [Ljava/lang/Object;

    .line 268
    .line 269
    aput-object v4, v7, v5

    .line 270
    .line 271
    invoke-virtual {v6, v0, v7}, Ljava/lang/reflect/Method;->invoke(Ljava/lang/Object;[Ljava/lang/Object;)Ljava/lang/Object;

    .line 272
    .line 273
    .line 274
    invoke-virtual {v4}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 275
    .line 276
    .line 277
    move-result-object v0

    .line 278
    const-string v6, "displayCutout"

    .line 279
    .line 280
    invoke-virtual {v0, v6}, Ljava/lang/Class;->getDeclaredField(Ljava/lang/String;)Ljava/lang/reflect/Field;

    .line 281
    .line 282
    .line 283
    move-result-object v0

    .line 284
    invoke-virtual {v0, v2}, Ljava/lang/reflect/Field;->setAccessible(Z)V

    .line 285
    .line 286
    .line 287
    invoke-virtual {v0, v4}, Ljava/lang/reflect/Field;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 288
    .line 289
    .line 290
    move-result-object v0

    .line 291
    invoke-static {v0}, Lfe$$ExternalSyntheticApiModelOutline0;->m$1(Ljava/lang/Object;)Z

    .line 292
    .line 293
    .line 294
    move-result v2

    .line 295
    if-eqz v2, :cond_7

    .line 296
    .line 297
    invoke-static {v0}, Lfe$$ExternalSyntheticApiModelOutline0;->m(Ljava/lang/Object;)Landroid/view/DisplayCutout;

    .line 298
    .line 299
    .line 300
    move-result-object v0
    :try_end_3
    .catch Ljava/lang/Exception; {:try_start_3 .. :try_end_3} :catch_1
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 301
    move-object v3, v0

    .line 302
    goto :goto_2

    .line 303
    :catch_1
    move-exception v0

    .line 304
    :try_start_4
    instance-of v2, v0, Ljava/lang/ClassNotFoundException;

    .line 305
    .line 306
    if-nez v2, :cond_6

    .line 307
    .line 308
    instance-of v2, v0, Ljava/lang/NoSuchMethodException;

    .line 309
    .line 310
    if-nez v2, :cond_6

    .line 311
    .line 312
    instance-of v2, v0, Ljava/lang/NoSuchFieldException;

    .line 313
    .line 314
    if-nez v2, :cond_6

    .line 315
    .line 316
    instance-of v2, v0, Ljava/lang/IllegalAccessException;

    .line 317
    .line 318
    if-nez v2, :cond_6

    .line 319
    .line 320
    instance-of v2, v0, Ljava/lang/reflect/InvocationTargetException;

    .line 321
    .line 322
    if-nez v2, :cond_6

    .line 323
    .line 324
    instance-of v2, v0, Ljava/lang/InstantiationException;

    .line 325
    .line 326
    if-nez v2, :cond_6

    .line 327
    .line 328
    throw v0

    .line 329
    :cond_6
    sget-object v2, Lcuv;->b:Ljava/lang/String;

    .line 330
    .line 331
    invoke-static {v2, v0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/Throwable;)I
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_0

    .line 332
    .line 333
    .line 334
    :cond_7
    :goto_2
    invoke-static {p1}, Landroid/os/StrictMode;->setVmPolicy(Landroid/os/StrictMode$VmPolicy;)V

    .line 335
    .line 336
    .line 337
    if-eqz v3, :cond_b

    .line 338
    .line 339
    iget p1, p0, Landroid/graphics/Rect;->left:I

    .line 340
    .line 341
    invoke-static {v3}, Lfe$$ExternalSyntheticApiModelOutline0;->m$1(Landroid/view/DisplayCutout;)I

    .line 342
    .line 343
    .line 344
    move-result v0

    .line 345
    if-ne p1, v0, :cond_8

    .line 346
    .line 347
    iput v5, p0, Landroid/graphics/Rect;->left:I

    .line 348
    .line 349
    :cond_8
    iget p1, v1, Landroid/graphics/Point;->x:I

    .line 350
    .line 351
    iget v0, p0, Landroid/graphics/Rect;->right:I

    .line 352
    .line 353
    sub-int/2addr p1, v0

    .line 354
    invoke-static {v3}, Lfe$$ExternalSyntheticApiModelOutline0;->m$3(Landroid/view/DisplayCutout;)I

    .line 355
    .line 356
    .line 357
    move-result v0

    .line 358
    if-ne p1, v0, :cond_9

    .line 359
    .line 360
    iget p1, p0, Landroid/graphics/Rect;->right:I

    .line 361
    .line 362
    invoke-static {v3}, Lfe$$ExternalSyntheticApiModelOutline0;->m$3(Landroid/view/DisplayCutout;)I

    .line 363
    .line 364
    .line 365
    move-result v0

    .line 366
    add-int/2addr p1, v0

    .line 367
    iput p1, p0, Landroid/graphics/Rect;->right:I

    .line 368
    .line 369
    :cond_9
    iget p1, p0, Landroid/graphics/Rect;->top:I

    .line 370
    .line 371
    invoke-static {v3}, Lfe$$ExternalSyntheticApiModelOutline0;->m$2(Landroid/view/DisplayCutout;)I

    .line 372
    .line 373
    .line 374
    move-result v0

    .line 375
    if-ne p1, v0, :cond_a

    .line 376
    .line 377
    iput v5, p0, Landroid/graphics/Rect;->top:I

    .line 378
    .line 379
    :cond_a
    iget p1, v1, Landroid/graphics/Point;->y:I

    .line 380
    .line 381
    iget v0, p0, Landroid/graphics/Rect;->bottom:I

    .line 382
    .line 383
    sub-int/2addr p1, v0

    .line 384
    invoke-static {v3}, Lfe$$ExternalSyntheticApiModelOutline0;->m$4(Landroid/view/DisplayCutout;)I

    .line 385
    .line 386
    .line 387
    move-result v0

    .line 388
    if-ne p1, v0, :cond_b

    .line 389
    .line 390
    iget p1, p0, Landroid/graphics/Rect;->bottom:I

    .line 391
    .line 392
    invoke-static {v3}, Lfe$$ExternalSyntheticApiModelOutline0;->m$4(Landroid/view/DisplayCutout;)I

    .line 393
    .line 394
    .line 395
    move-result v0

    .line 396
    add-int/2addr p1, v0

    .line 397
    iput p1, p0, Landroid/graphics/Rect;->bottom:I

    .line 398
    .line 399
    goto :goto_3

    .line 400
    :catchall_0
    move-exception p0

    .line 401
    invoke-static {p1}, Landroid/os/StrictMode;->setVmPolicy(Landroid/os/StrictMode$VmPolicy;)V

    .line 402
    .line 403
    .line 404
    throw p0

    .line 405
    :cond_b
    :goto_3
    return-object p0

    .line 406
    :catchall_1
    move-exception p0

    .line 407
    invoke-static {v1}, Landroid/os/StrictMode;->setVmPolicy(Landroid/os/StrictMode$VmPolicy;)V

    .line 408
    .line 409
    .line 410
    throw p0
.end method
