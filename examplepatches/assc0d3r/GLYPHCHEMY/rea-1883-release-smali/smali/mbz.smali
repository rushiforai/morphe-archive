.class public final Lmbz;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Ljava/lang/Object;

.field public static b:Llsb; = null

.field public static c:Ljava/lang/String; = null

.field private static final d:Ljava/lang/String; = "mbz"

.field private static final e:Llid;

.field private static f:Z


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    sget-object v0, Llid;->d:Llid;

    .line 2
    .line 3
    sput-object v0, Lmbz;->e:Llid;

    .line 4
    .line 5
    new-instance v0, Ljava/lang/Object;

    .line 6
    .line 7
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 8
    .line 9
    .line 10
    sput-object v0, Lmbz;->a:Ljava/lang/Object;

    .line 11
    .line 12
    const/4 v0, 0x0

    .line 13
    sput-object v0, Lmbz;->b:Llsb;

    .line 14
    .line 15
    const-string v0, "0"

    .line 16
    .line 17
    sput-object v0, Lmbz;->c:Ljava/lang/String;

    .line 18
    .line 19
    return-void
.end method

.method private constructor <init>()V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public static a(Landroid/content/Context;)V
    .locals 10
    .annotation runtime Ljava/lang/Deprecated;
    .end annotation

    .line 1
    const-string v0, "Google Play Services update is required. The API Level of the client is 3. The API Level of the implementation is "

    .line 2
    .line 3
    sget-object v1, Lmbz;->a:Ljava/lang/Object;

    .line 4
    .line 5
    monitor-enter v1

    .line 6
    :try_start_0
    invoke-static {}, Lmbz;->b()Z

    .line 7
    .line 8
    .line 9
    move-result v2

    .line 10
    if-eqz v2, :cond_0

    .line 11
    .line 12
    monitor-exit v1

    .line 13
    return-void

    .line 14
    :cond_0
    new-instance v2, Lmcb;

    .line 15
    .line 16
    const v3, 0x9219

    .line 17
    .line 18
    .line 19
    const/high16 v4, 0x3f800000    # 1.0f

    .line 20
    .line 21
    invoke-direct {v2, p0, v3, v4}, Lmcb;-><init>(Landroid/content/Context;IF)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_a

    .line 22
    .line 23
    .line 24
    :try_start_1
    new-instance v3, Laecf;

    .line 25
    .line 26
    const-string v4, "PlayServices CronetProviderInstaller#installIfNeeded"

    .line 27
    .line 28
    const/4 v5, 0x1

    .line 29
    const/4 v6, 0x0

    .line 30
    invoke-direct {v3, v4, v5, v6}, Laecf;-><init>(Ljava/lang/String;I[B)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_8

    .line 31
    .line 32
    .line 33
    :try_start_2
    const-string v3, "Context must not be null"

    .line 34
    .line 35
    if-eqz p0, :cond_8

    .line 36
    .line 37
    invoke-static {p0}, Lcom/google/android/gms/net/HttpEngineProviderSingleton;->getInstance(Landroid/content/Context;)Lcom/google/android/gms/net/HttpEngineProviderSingleton;

    .line 38
    .line 39
    .line 40
    move-result-object v3

    .line 41
    invoke-virtual {v3}, Lcom/google/android/gms/net/HttpEngineProviderSingleton;->shouldUseHttpEngine()Z

    .line 42
    .line 43
    .line 44
    move-result v3

    .line 45
    if-eqz v3, :cond_1

    .line 46
    .line 47
    sput-boolean v5, Lmbz;->f:Z

    .line 48
    .line 49
    invoke-virtual {v2}, Lmcb;->a()V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_6

    .line 50
    .line 51
    .line 52
    :try_start_3
    invoke-static {}, Landroid/os/Trace;->endSection()V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_8

    .line 53
    .line 54
    .line 55
    :try_start_4
    invoke-virtual {v2}, Lmcb;->close()V

    .line 56
    .line 57
    .line 58
    monitor-exit v1
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_a

    .line 59
    return-void

    .line 60
    :cond_1
    :try_start_5
    const-class v3, Lmbz;

    .line 61
    .line 62
    invoke-virtual {v3}, Ljava/lang/Class;->getClassLoader()Ljava/lang/ClassLoader;

    .line 63
    .line 64
    .line 65
    move-result-object v4
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_6

    .line 66
    if-eqz v4, :cond_7

    .line 67
    .line 68
    :try_start_6
    const-string v7, "org.chromium.net.CronetEngine"

    .line 69
    .line 70
    invoke-virtual {v4, v7}, Ljava/lang/ClassLoader;->loadClass(Ljava/lang/String;)Ljava/lang/Class;
    :try_end_6
    .catch Ljava/lang/ClassNotFoundException; {:try_start_6 .. :try_end_6} :catch_2
    .catchall {:try_start_6 .. :try_end_6} :catchall_6

    .line 71
    .line 72
    .line 73
    :try_start_7
    new-instance v4, Laecf;

    .line 74
    .line 75
    const-string v7, "PlayServices CronetProviderInstaller#installIfNeeded verifyGooglePlayServicesIsAvailable"

    .line 76
    .line 77
    invoke-direct {v4, v7, v5, v6}, Laecf;-><init>(Ljava/lang/String;I[B)V
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_6

    .line 78
    .line 79
    .line 80
    :try_start_8
    sget-object v4, Lmbz;->e:Llid;

    .line 81
    .line 82
    invoke-virtual {v4, p0}, Llid;->o(Landroid/content/Context;)V
    :try_end_8
    .catchall {:try_start_8 .. :try_end_8} :catchall_4

    .line 83
    .line 84
    .line 85
    :try_start_9
    invoke-static {}, Landroid/os/Trace;->endSection()V
    :try_end_9
    .catchall {:try_start_9 .. :try_end_9} :catchall_6

    .line 86
    .line 87
    .line 88
    :try_start_a
    new-instance v7, Laecf;

    .line 89
    .line 90
    const-string v8, "CronetProviderInstaller#installIfNeeded DynamiteModule#load"

    .line 91
    .line 92
    invoke-direct {v7, v8, v5, v6}, Laecf;-><init>(Ljava/lang/String;I[B)V
    :try_end_a
    .catch Llrx; {:try_start_a .. :try_end_a} :catch_1
    .catchall {:try_start_a .. :try_end_a} :catchall_6

    .line 93
    .line 94
    .line 95
    :try_start_b
    sget-object v7, Llsb;->b:Llsa;

    .line 96
    .line 97
    const-string v8, "com.google.android.gms.cronet_dynamite"

    .line 98
    .line 99
    invoke-static {p0, v7, v8}, Llsb;->d(Landroid/content/Context;Llsa;Ljava/lang/String;)Llsb;

    .line 100
    .line 101
    .line 102
    move-result-object v7
    :try_end_b
    .catchall {:try_start_b .. :try_end_b} :catchall_2

    .line 103
    :try_start_c
    invoke-static {}, Landroid/os/Trace;->endSection()V
    :try_end_c
    .catch Llrx; {:try_start_c .. :try_end_c} :catch_1
    .catchall {:try_start_c .. :try_end_c} :catchall_6

    .line 104
    .line 105
    .line 106
    :try_start_d
    new-instance v8, Laecf;

    .line 107
    .line 108
    const-string v9, "PlayServices CronetProviderInstaller#installIfNeeded loading class"

    .line 109
    .line 110
    invoke-direct {v8, v9, v5, v6}, Laecf;-><init>(Ljava/lang/String;I[B)V
    :try_end_d
    .catch Ljava/lang/Exception; {:try_start_d .. :try_end_d} :catch_0
    .catchall {:try_start_d .. :try_end_d} :catchall_6

    .line 111
    .line 112
    .line 113
    :try_start_e
    iget-object v5, v7, Llsb;->e:Landroid/content/Context;

    .line 114
    .line 115
    invoke-virtual {v5}, Landroid/content/Context;->getClassLoader()Ljava/lang/ClassLoader;

    .line 116
    .line 117
    .line 118
    move-result-object v5

    .line 119
    const-string v8, "org.chromium.net.impl.ImplVersion"

    .line 120
    .line 121
    invoke-virtual {v5, v8}, Ljava/lang/ClassLoader;->loadClass(Ljava/lang/String;)Ljava/lang/Class;

    .line 122
    .line 123
    .line 124
    move-result-object v5

    .line 125
    invoke-virtual {v5}, Ljava/lang/Class;->getClassLoader()Ljava/lang/ClassLoader;

    .line 126
    .line 127
    .line 128
    move-result-object v8

    .line 129
    invoke-virtual {v3}, Ljava/lang/Class;->getClassLoader()Ljava/lang/ClassLoader;

    .line 130
    .line 131
    .line 132
    move-result-object v3

    .line 133
    if-eq v8, v3, :cond_6

    .line 134
    .line 135
    const-string v3, "getApiLevel"

    .line 136
    .line 137
    invoke-virtual {v5, v3, v6}, Ljava/lang/Class;->getMethod(Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;

    .line 138
    .line 139
    .line 140
    move-result-object v3

    .line 141
    const-string v8, "getCronetVersion"

    .line 142
    .line 143
    invoke-virtual {v5, v8, v6}, Ljava/lang/Class;->getMethod(Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;

    .line 144
    .line 145
    .line 146
    move-result-object v5

    .line 147
    invoke-virtual {v3, v6, v6}, Ljava/lang/reflect/Method;->invoke(Ljava/lang/Object;[Ljava/lang/Object;)Ljava/lang/Object;

    .line 148
    .line 149
    .line 150
    move-result-object v3

    .line 151
    check-cast v3, Ljava/lang/Integer;

    .line 152
    .line 153
    if-eqz v3, :cond_5

    .line 154
    .line 155
    invoke-virtual {v3}, Ljava/lang/Integer;->intValue()I

    .line 156
    .line 157
    .line 158
    move-result v3

    .line 159
    invoke-virtual {v5, v6, v6}, Ljava/lang/reflect/Method;->invoke(Ljava/lang/Object;[Ljava/lang/Object;)Ljava/lang/Object;

    .line 160
    .line 161
    .line 162
    move-result-object v5

    .line 163
    check-cast v5, Ljava/lang/String;

    .line 164
    .line 165
    if-eqz v5, :cond_4

    .line 166
    .line 167
    sput-object v5, Lmbz;->c:Ljava/lang/String;
    :try_end_e
    .catchall {:try_start_e .. :try_end_e} :catchall_0

    .line 168
    .line 169
    :try_start_f
    invoke-static {}, Landroid/os/Trace;->endSection()V
    :try_end_f
    .catch Ljava/lang/Exception; {:try_start_f .. :try_end_f} :catch_0
    .catchall {:try_start_f .. :try_end_f} :catchall_6

    .line 170
    .line 171
    .line 172
    const/4 v5, 0x3

    .line 173
    if-ge v3, v5, :cond_3

    .line 174
    .line 175
    :try_start_10
    const-string v5, "cr"

    .line 176
    .line 177
    const/4 v6, 0x2

    .line 178
    invoke-virtual {v4, p0, v6, v5}, Llid;->l(Landroid/content/Context;ILjava/lang/String;)Landroid/content/Intent;

    .line 179
    .line 180
    .line 181
    move-result-object p0

    .line 182
    if-nez p0, :cond_2

    .line 183
    .line 184
    sget-object p0, Lmbz;->d:Ljava/lang/String;

    .line 185
    .line 186
    const-string v0, "Unable to fetch error resolution intent"

    .line 187
    .line 188
    invoke-static {p0, v0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 189
    .line 190
    .line 191
    new-instance p0, Llis;

    .line 192
    .line 193
    invoke-direct {p0}, Llis;-><init>()V

    .line 194
    .line 195
    .line 196
    throw p0

    .line 197
    :cond_2
    new-instance v4, Llit;

    .line 198
    .line 199
    sget-object v5, Lmbz;->c:Ljava/lang/String;

    .line 200
    .line 201
    new-instance v6, Ljava/lang/StringBuilder;

    .line 202
    .line 203
    invoke-direct {v6, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 204
    .line 205
    .line 206
    invoke-virtual {v6, v3}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 207
    .line 208
    .line 209
    const-string v0, ". The Cronet implementation version is "

    .line 210
    .line 211
    invoke-virtual {v6, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 212
    .line 213
    .line 214
    invoke-virtual {v6, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 215
    .line 216
    .line 217
    invoke-virtual {v6}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 218
    .line 219
    .line 220
    move-result-object v0

    .line 221
    invoke-direct {v4, v0, p0}, Llit;-><init>(Ljava/lang/String;Landroid/content/Intent;)V

    .line 222
    .line 223
    .line 224
    throw v4

    .line 225
    :cond_3
    sput-object v7, Lmbz;->b:Llsb;

    .line 226
    .line 227
    invoke-virtual {v2}, Lmcb;->a()V
    :try_end_10
    .catchall {:try_start_10 .. :try_end_10} :catchall_6

    .line 228
    .line 229
    .line 230
    :try_start_11
    invoke-static {}, Landroid/os/Trace;->endSection()V
    :try_end_11
    .catchall {:try_start_11 .. :try_end_11} :catchall_8

    .line 231
    .line 232
    .line 233
    :try_start_12
    invoke-virtual {v2}, Lmcb;->close()V

    .line 234
    .line 235
    .line 236
    monitor-exit v1
    :try_end_12
    .catchall {:try_start_12 .. :try_end_12} :catchall_a

    .line 237
    return-void

    .line 238
    :cond_4
    :try_start_13
    new-instance p0, Ljava/lang/NullPointerException;

    .line 239
    .line 240
    const-string v0, "null reference"

    .line 241
    .line 242
    invoke-direct {p0, v0}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 243
    .line 244
    .line 245
    throw p0

    .line 246
    :cond_5
    new-instance p0, Ljava/lang/NullPointerException;

    .line 247
    .line 248
    const-string v0, "null reference"

    .line 249
    .line 250
    invoke-direct {p0, v0}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 251
    .line 252
    .line 253
    throw p0

    .line 254
    :cond_6
    sget-object p0, Lmbz;->d:Ljava/lang/String;

    .line 255
    .line 256
    const-string v0, "ImplVersion class is missing from Cronet module."

    .line 257
    .line 258
    invoke-static {p0, v0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 259
    .line 260
    .line 261
    new-instance p0, Llis;

    .line 262
    .line 263
    invoke-direct {p0}, Llis;-><init>()V

    .line 264
    .line 265
    .line 266
    throw p0
    :try_end_13
    .catchall {:try_start_13 .. :try_end_13} :catchall_0

    .line 267
    :catchall_0
    move-exception p0

    .line 268
    :try_start_14
    invoke-static {}, Landroid/os/Trace;->endSection()V
    :try_end_14
    .catchall {:try_start_14 .. :try_end_14} :catchall_1

    .line 269
    .line 270
    .line 271
    goto :goto_0

    .line 272
    :catchall_1
    move-exception v0

    .line 273
    :try_start_15
    invoke-virtual {p0, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 274
    .line 275
    .line 276
    :goto_0
    throw p0
    :try_end_15
    .catch Ljava/lang/Exception; {:try_start_15 .. :try_end_15} :catch_0
    .catchall {:try_start_15 .. :try_end_15} :catchall_6

    .line 277
    :catch_0
    move-exception p0

    .line 278
    :try_start_16
    sget-object v0, Lmbz;->d:Ljava/lang/String;

    .line 279
    .line 280
    const-string v3, "Unable to read Cronet version from the Cronet module "

    .line 281
    .line 282
    invoke-static {v0, v3, p0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 283
    .line 284
    .line 285
    new-instance v0, Llis;

    .line 286
    .line 287
    invoke-direct {v0}, Llis;-><init>()V

    .line 288
    .line 289
    .line 290
    invoke-virtual {v0, p0}, Llis;->initCause(Ljava/lang/Throwable;)Ljava/lang/Throwable;

    .line 291
    .line 292
    .line 293
    move-result-object p0

    .line 294
    check-cast p0, Llis;

    .line 295
    .line 296
    throw p0
    :try_end_16
    .catchall {:try_start_16 .. :try_end_16} :catchall_6

    .line 297
    :catchall_2
    move-exception p0

    .line 298
    :try_start_17
    invoke-static {}, Landroid/os/Trace;->endSection()V
    :try_end_17
    .catchall {:try_start_17 .. :try_end_17} :catchall_3

    .line 299
    .line 300
    .line 301
    goto :goto_1

    .line 302
    :catchall_3
    move-exception v0

    .line 303
    :try_start_18
    invoke-virtual {p0, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 304
    .line 305
    .line 306
    :goto_1
    throw p0
    :try_end_18
    .catch Llrx; {:try_start_18 .. :try_end_18} :catch_1
    .catchall {:try_start_18 .. :try_end_18} :catchall_6

    .line 307
    :catch_1
    move-exception p0

    .line 308
    :try_start_19
    sget-object v0, Lmbz;->d:Ljava/lang/String;

    .line 309
    .line 310
    const-string v3, "Unable to load Cronet module"

    .line 311
    .line 312
    invoke-static {v0, v3, p0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 313
    .line 314
    .line 315
    new-instance v0, Llis;

    .line 316
    .line 317
    invoke-direct {v0}, Llis;-><init>()V

    .line 318
    .line 319
    .line 320
    invoke-virtual {v0, p0}, Llis;->initCause(Ljava/lang/Throwable;)Ljava/lang/Throwable;

    .line 321
    .line 322
    .line 323
    move-result-object p0

    .line 324
    check-cast p0, Llis;

    .line 325
    .line 326
    throw p0
    :try_end_19
    .catchall {:try_start_19 .. :try_end_19} :catchall_6

    .line 327
    :catchall_4
    move-exception p0

    .line 328
    :try_start_1a
    invoke-static {}, Landroid/os/Trace;->endSection()V
    :try_end_1a
    .catchall {:try_start_1a .. :try_end_1a} :catchall_5

    .line 329
    .line 330
    .line 331
    goto :goto_2

    .line 332
    :catchall_5
    move-exception v0

    .line 333
    :try_start_1b
    invoke-virtual {p0, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 334
    .line 335
    .line 336
    :goto_2
    throw p0

    .line 337
    :catch_2
    move-exception p0

    .line 338
    sget-object v0, Lmbz;->d:Ljava/lang/String;

    .line 339
    .line 340
    const-string v3, "Cronet API is not available. Have you included all required dependencies?"

    .line 341
    .line 342
    invoke-static {v0, v3}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 343
    .line 344
    .line 345
    new-instance v0, Llis;

    .line 346
    .line 347
    invoke-direct {v0}, Llis;-><init>()V

    .line 348
    .line 349
    .line 350
    invoke-virtual {v0, p0}, Llis;->initCause(Ljava/lang/Throwable;)Ljava/lang/Throwable;

    .line 351
    .line 352
    .line 353
    move-result-object p0

    .line 354
    check-cast p0, Llis;

    .line 355
    .line 356
    throw p0

    .line 357
    :cond_7
    new-instance p0, Ljava/lang/NullPointerException;

    .line 358
    .line 359
    const-string v0, "null reference"

    .line 360
    .line 361
    invoke-direct {p0, v0}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 362
    .line 363
    .line 364
    throw p0

    .line 365
    :cond_8
    new-instance p0, Ljava/lang/NullPointerException;

    .line 366
    .line 367
    invoke-direct {p0, v3}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 368
    .line 369
    .line 370
    throw p0
    :try_end_1b
    .catchall {:try_start_1b .. :try_end_1b} :catchall_6

    .line 371
    :catchall_6
    move-exception p0

    .line 372
    :try_start_1c
    invoke-static {}, Landroid/os/Trace;->endSection()V
    :try_end_1c
    .catchall {:try_start_1c .. :try_end_1c} :catchall_7

    .line 373
    .line 374
    .line 375
    goto :goto_3

    .line 376
    :catchall_7
    move-exception v0

    .line 377
    :try_start_1d
    invoke-virtual {p0, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 378
    .line 379
    .line 380
    :goto_3
    throw p0
    :try_end_1d
    .catchall {:try_start_1d .. :try_end_1d} :catchall_8

    .line 381
    :catchall_8
    move-exception p0

    .line 382
    :try_start_1e
    invoke-virtual {v2}, Lmcb;->close()V
    :try_end_1e
    .catchall {:try_start_1e .. :try_end_1e} :catchall_9

    .line 383
    .line 384
    .line 385
    goto :goto_4

    .line 386
    :catchall_9
    move-exception v0

    .line 387
    :try_start_1f
    invoke-virtual {p0, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 388
    .line 389
    .line 390
    :goto_4
    throw p0

    .line 391
    :goto_5
    monitor-exit v1
    :try_end_1f
    .catchall {:try_start_1f .. :try_end_1f} :catchall_a

    .line 392
    throw p0

    .line 393
    :catchall_a
    move-exception p0

    .line 394
    goto :goto_5
.end method

.method public static b()Z
    .locals 3

    .line 1
    sget-object v0, Lmbz;->a:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    sget-boolean v1, Lmbz;->f:Z

    .line 5
    .line 6
    const/4 v2, 0x1

    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    monitor-exit v0

    .line 10
    goto :goto_0

    .line 11
    :cond_0
    monitor-enter v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 12
    :try_start_1
    sget-object v1, Lmbz;->b:Llsb;

    .line 13
    .line 14
    monitor-exit v0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 15
    if-nez v1, :cond_1

    .line 16
    .line 17
    const/4 v2, 0x0

    .line 18
    :cond_1
    :try_start_2
    monitor-exit v0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 19
    :goto_0
    return v2

    .line 20
    :goto_1
    :try_start_3
    monitor-exit v0
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 21
    :try_start_4
    throw v1

    .line 22
    :catchall_0
    move-exception v1

    .line 23
    goto :goto_1

    .line 24
    :goto_2
    monitor-exit v0
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_1

    .line 25
    throw v1

    .line 26
    :catchall_1
    move-exception v1

    .line 27
    goto :goto_2
.end method
