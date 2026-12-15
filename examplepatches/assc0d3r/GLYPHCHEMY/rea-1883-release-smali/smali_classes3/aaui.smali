.class final Laaui;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Laaun;


# instance fields
.field private final a:Landroid/content/Context;

.field private final b:Laatw;

.field private c:Z

.field private d:Z

.field private final e:Laate;

.field private f:Laaty;


# direct methods
.method public constructor <init>(Landroid/content/Context;Laatw;Laate;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Laaui;->a:Landroid/content/Context;

    .line 5
    .line 6
    iput-object p2, p0, Laaui;->b:Laatw;

    .line 7
    .line 8
    iput-object p3, p0, Laaui;->e:Laate;

    .line 9
    .line 10
    return-void
.end method

.method private static d(Laatw;Ljava/lang/String;)Laaue;
    .locals 8

    .line 1
    instance-of v0, p0, Laauh;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    move-object v0, p0

    .line 7
    check-cast v0, Laauh;

    .line 8
    .line 9
    invoke-interface {v0}, Laauh;->a()Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    if-eqz v0, :cond_0

    .line 14
    .line 15
    const/4 v1, 0x1

    .line 16
    :cond_0
    move v7, v1

    .line 17
    new-instance v0, Laaue;

    .line 18
    .line 19
    invoke-interface {p0}, Laatw;->b()Ljava/lang/String;

    .line 20
    .line 21
    .line 22
    move-result-object v1

    .line 23
    invoke-interface {p0}, Laatw;->e()Ljava/lang/String;

    .line 24
    .line 25
    .line 26
    move-result-object v2

    .line 27
    invoke-interface {p0}, Laatw;->h()V

    .line 28
    .line 29
    .line 30
    const/4 v5, 0x1

    .line 31
    invoke-interface {p0}, Laatw;->c()Ljava/lang/String;

    .line 32
    .line 33
    .line 34
    move-result-object v6

    .line 35
    const/4 v4, 0x1

    .line 36
    move-object v3, p1

    .line 37
    invoke-direct/range {v0 .. v7}, Laaue;-><init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;ZILjava/lang/String;Z)V

    .line 38
    .line 39
    .line 40
    return-object v0
.end method


# virtual methods
.method public final a()V
    .locals 10

    .line 1
    iget-object v0, p0, Laaui;->f:Laaty;

    .line 2
    .line 3
    if-nez v0, :cond_f

    .line 4
    .line 5
    const/4 v0, 0x2

    .line 6
    const/4 v1, 0x1

    .line 7
    :try_start_0
    iget-object v2, p0, Laaui;->b:Laatw;

    .line 8
    .line 9
    instance-of v3, v2, Laaug;

    .line 10
    .line 11
    const/4 v4, 0x0

    .line 12
    if-eqz v3, :cond_0

    .line 13
    .line 14
    move-object v5, v2

    .line 15
    check-cast v5, Laaug;

    .line 16
    .line 17
    invoke-interface {v5}, Laaug;->a()Ljava/lang/String;

    .line 18
    .line 19
    .line 20
    move-result-object v5

    .line 21
    goto :goto_0

    .line 22
    :cond_0
    move-object v5, v4

    .line 23
    :goto_0
    invoke-interface {v2}, Laatw;->g()Z

    .line 24
    .line 25
    .line 26
    move-result v6
    :try_end_0
    .catch Llrx; {:try_start_0 .. :try_end_0} :catch_1
    .catch Landroid/os/RemoteException; {:try_start_0 .. :try_end_0} :catch_0

    .line 27
    const-string v7, "com.google.mlkit.vision.text.aidls.ITextRecognizerCreator"

    .line 28
    .line 29
    const-string v8, "com.google.mlkit.vision.text.aidls.ITextRecognizer"

    .line 30
    .line 31
    if-eqz v6, :cond_5

    .line 32
    .line 33
    :try_start_1
    iget-object v3, p0, Laaui;->a:Landroid/content/Context;

    .line 34
    .line 35
    sget-object v6, Llsb;->c:Llsa;

    .line 36
    .line 37
    invoke-interface {v2}, Laatw;->f()Ljava/lang/String;

    .line 38
    .line 39
    .line 40
    move-result-object v9

    .line 41
    invoke-static {v3, v6, v9}, Llsb;->d(Landroid/content/Context;Llsa;Ljava/lang/String;)Llsb;

    .line 42
    .line 43
    .line 44
    move-result-object v6

    .line 45
    const-string v9, "com.google.mlkit.vision.text.bundled.common.BundledTextRecognizerCreator"

    .line 46
    .line 47
    invoke-virtual {v6, v9}, Llsb;->c(Ljava/lang/String;)Landroid/os/IBinder;

    .line 48
    .line 49
    .line 50
    move-result-object v6

    .line 51
    if-nez v6, :cond_1

    .line 52
    .line 53
    move-object v7, v4

    .line 54
    goto :goto_1

    .line 55
    :cond_1
    invoke-interface {v6, v7}, Landroid/os/IBinder;->queryLocalInterface(Ljava/lang/String;)Landroid/os/IInterface;

    .line 56
    .line 57
    .line 58
    move-result-object v7

    .line 59
    instance-of v9, v7, Laatz;

    .line 60
    .line 61
    if-eqz v9, :cond_2

    .line 62
    .line 63
    check-cast v7, Laatz;

    .line 64
    .line 65
    goto :goto_1

    .line 66
    :cond_2
    new-instance v7, Laatz;

    .line 67
    .line 68
    invoke-direct {v7, v6}, Laatz;-><init>(Landroid/os/IBinder;)V

    .line 69
    .line 70
    .line 71
    :goto_1
    new-instance v6, Llro;

    .line 72
    .line 73
    invoke-direct {v6, v3}, Llro;-><init>(Ljava/lang/Object;)V

    .line 74
    .line 75
    .line 76
    invoke-static {v2, v5}, Laaui;->d(Laatw;Ljava/lang/String;)Laaue;

    .line 77
    .line 78
    .line 79
    move-result-object v3

    .line 80
    invoke-virtual {v7}, Lemk;->a()Landroid/os/Parcel;

    .line 81
    .line 82
    .line 83
    move-result-object v5

    .line 84
    invoke-static {v5, v6}, Lemm;->d(Landroid/os/Parcel;Landroid/os/IInterface;)V

    .line 85
    .line 86
    .line 87
    invoke-static {v5, v3}, Lemm;->c(Landroid/os/Parcel;Landroid/os/Parcelable;)V

    .line 88
    .line 89
    .line 90
    invoke-virtual {v7, v0, v5}, Lemk;->A(ILandroid/os/Parcel;)Landroid/os/Parcel;

    .line 91
    .line 92
    .line 93
    move-result-object v3

    .line 94
    invoke-virtual {v3}, Landroid/os/Parcel;->readStrongBinder()Landroid/os/IBinder;

    .line 95
    .line 96
    .line 97
    move-result-object v5

    .line 98
    if-eqz v5, :cond_4

    .line 99
    .line 100
    invoke-interface {v5, v8}, Landroid/os/IBinder;->queryLocalInterface(Ljava/lang/String;)Landroid/os/IInterface;

    .line 101
    .line 102
    .line 103
    move-result-object v4

    .line 104
    instance-of v6, v4, Laaty;

    .line 105
    .line 106
    if-eqz v6, :cond_3

    .line 107
    .line 108
    check-cast v4, Laaty;

    .line 109
    .line 110
    goto :goto_2

    .line 111
    :cond_3
    new-instance v4, Laaty;

    .line 112
    .line 113
    invoke-direct {v4, v5}, Laaty;-><init>(Landroid/os/IBinder;)V

    .line 114
    .line 115
    .line 116
    :cond_4
    :goto_2
    invoke-virtual {v3}, Landroid/os/Parcel;->recycle()V

    .line 117
    .line 118
    .line 119
    goto/16 :goto_7

    .line 120
    .line 121
    :cond_5
    iget-object v6, p0, Laaui;->a:Landroid/content/Context;

    .line 122
    .line 123
    if-eqz v3, :cond_a

    .line 124
    .line 125
    sget-object v3, Llsb;->b:Llsa;

    .line 126
    .line 127
    invoke-interface {v2}, Laatw;->f()Ljava/lang/String;

    .line 128
    .line 129
    .line 130
    move-result-object v7

    .line 131
    invoke-static {v6, v3, v7}, Llsb;->d(Landroid/content/Context;Llsa;Ljava/lang/String;)Llsb;

    .line 132
    .line 133
    .line 134
    move-result-object v3

    .line 135
    const-string v7, "com.google.android.gms.vision.text.mlkit.CommonTextRecognizerCreator"

    .line 136
    .line 137
    invoke-virtual {v3, v7}, Llsb;->c(Ljava/lang/String;)Landroid/os/IBinder;

    .line 138
    .line 139
    .line 140
    move-result-object v3

    .line 141
    if-nez v3, :cond_6

    .line 142
    .line 143
    move-object v7, v4

    .line 144
    goto :goto_3

    .line 145
    :cond_6
    const-string v7, "com.google.mlkit.vision.text.aidls.ICommonTextRecognizerCreator"

    .line 146
    .line 147
    invoke-interface {v3, v7}, Landroid/os/IBinder;->queryLocalInterface(Ljava/lang/String;)Landroid/os/IInterface;

    .line 148
    .line 149
    .line 150
    move-result-object v7

    .line 151
    instance-of v9, v7, Laatx;

    .line 152
    .line 153
    if-eqz v9, :cond_7

    .line 154
    .line 155
    check-cast v7, Laatx;

    .line 156
    .line 157
    goto :goto_3

    .line 158
    :cond_7
    new-instance v7, Laatx;

    .line 159
    .line 160
    invoke-direct {v7, v3}, Laatx;-><init>(Landroid/os/IBinder;)V

    .line 161
    .line 162
    .line 163
    :goto_3
    new-instance v3, Llro;

    .line 164
    .line 165
    invoke-direct {v3, v6}, Llro;-><init>(Ljava/lang/Object;)V

    .line 166
    .line 167
    .line 168
    invoke-static {v2, v5}, Laaui;->d(Laatw;Ljava/lang/String;)Laaue;

    .line 169
    .line 170
    .line 171
    move-result-object v5

    .line 172
    invoke-virtual {v7}, Lemk;->a()Landroid/os/Parcel;

    .line 173
    .line 174
    .line 175
    move-result-object v6

    .line 176
    invoke-static {v6, v3}, Lemm;->d(Landroid/os/Parcel;Landroid/os/IInterface;)V

    .line 177
    .line 178
    .line 179
    invoke-static {v6, v4}, Lemm;->d(Landroid/os/Parcel;Landroid/os/IInterface;)V

    .line 180
    .line 181
    .line 182
    invoke-static {v6, v5}, Lemm;->c(Landroid/os/Parcel;Landroid/os/Parcelable;)V

    .line 183
    .line 184
    .line 185
    invoke-virtual {v7, v1, v6}, Lemk;->A(ILandroid/os/Parcel;)Landroid/os/Parcel;

    .line 186
    .line 187
    .line 188
    move-result-object v3

    .line 189
    invoke-virtual {v3}, Landroid/os/Parcel;->readStrongBinder()Landroid/os/IBinder;

    .line 190
    .line 191
    .line 192
    move-result-object v5

    .line 193
    if-eqz v5, :cond_9

    .line 194
    .line 195
    invoke-interface {v5, v8}, Landroid/os/IBinder;->queryLocalInterface(Ljava/lang/String;)Landroid/os/IInterface;

    .line 196
    .line 197
    .line 198
    move-result-object v4

    .line 199
    instance-of v6, v4, Laaty;

    .line 200
    .line 201
    if-eqz v6, :cond_8

    .line 202
    .line 203
    check-cast v4, Laaty;

    .line 204
    .line 205
    goto :goto_4

    .line 206
    :cond_8
    new-instance v4, Laaty;

    .line 207
    .line 208
    invoke-direct {v4, v5}, Laaty;-><init>(Landroid/os/IBinder;)V

    .line 209
    .line 210
    .line 211
    :cond_9
    :goto_4
    invoke-virtual {v3}, Landroid/os/Parcel;->recycle()V

    .line 212
    .line 213
    .line 214
    goto :goto_7

    .line 215
    :cond_a
    sget-object v3, Llsb;->b:Llsa;

    .line 216
    .line 217
    invoke-interface {v2}, Laatw;->f()Ljava/lang/String;

    .line 218
    .line 219
    .line 220
    move-result-object v5

    .line 221
    invoke-static {v6, v3, v5}, Llsb;->d(Landroid/content/Context;Llsa;Ljava/lang/String;)Llsb;

    .line 222
    .line 223
    .line 224
    move-result-object v3

    .line 225
    const-string v5, "com.google.android.gms.vision.text.mlkit.TextRecognizerCreator"

    .line 226
    .line 227
    invoke-virtual {v3, v5}, Llsb;->c(Ljava/lang/String;)Landroid/os/IBinder;

    .line 228
    .line 229
    .line 230
    move-result-object v3

    .line 231
    if-nez v3, :cond_b

    .line 232
    .line 233
    move-object v5, v4

    .line 234
    goto :goto_5

    .line 235
    :cond_b
    invoke-interface {v3, v7}, Landroid/os/IBinder;->queryLocalInterface(Ljava/lang/String;)Landroid/os/IInterface;

    .line 236
    .line 237
    .line 238
    move-result-object v5

    .line 239
    instance-of v7, v5, Laatz;

    .line 240
    .line 241
    if-eqz v7, :cond_c

    .line 242
    .line 243
    check-cast v5, Laatz;

    .line 244
    .line 245
    goto :goto_5

    .line 246
    :cond_c
    new-instance v5, Laatz;

    .line 247
    .line 248
    invoke-direct {v5, v3}, Laatz;-><init>(Landroid/os/IBinder;)V

    .line 249
    .line 250
    .line 251
    :goto_5
    invoke-interface {v2}, Laatw;->h()V

    .line 252
    .line 253
    .line 254
    new-instance v3, Llro;

    .line 255
    .line 256
    invoke-direct {v3, v6}, Llro;-><init>(Ljava/lang/Object;)V

    .line 257
    .line 258
    .line 259
    invoke-virtual {v5}, Lemk;->a()Landroid/os/Parcel;

    .line 260
    .line 261
    .line 262
    move-result-object v6

    .line 263
    invoke-static {v6, v3}, Lemm;->d(Landroid/os/Parcel;Landroid/os/IInterface;)V

    .line 264
    .line 265
    .line 266
    invoke-virtual {v5, v1, v6}, Lemk;->A(ILandroid/os/Parcel;)Landroid/os/Parcel;

    .line 267
    .line 268
    .line 269
    move-result-object v3

    .line 270
    invoke-virtual {v3}, Landroid/os/Parcel;->readStrongBinder()Landroid/os/IBinder;

    .line 271
    .line 272
    .line 273
    move-result-object v5

    .line 274
    if-eqz v5, :cond_e

    .line 275
    .line 276
    invoke-interface {v5, v8}, Landroid/os/IBinder;->queryLocalInterface(Ljava/lang/String;)Landroid/os/IInterface;

    .line 277
    .line 278
    .line 279
    move-result-object v4

    .line 280
    instance-of v6, v4, Laaty;

    .line 281
    .line 282
    if-eqz v6, :cond_d

    .line 283
    .line 284
    check-cast v4, Laaty;

    .line 285
    .line 286
    goto :goto_6

    .line 287
    :cond_d
    new-instance v4, Laaty;

    .line 288
    .line 289
    invoke-direct {v4, v5}, Laaty;-><init>(Landroid/os/IBinder;)V

    .line 290
    .line 291
    .line 292
    :cond_e
    :goto_6
    invoke-virtual {v3}, Landroid/os/Parcel;->recycle()V

    .line 293
    .line 294
    .line 295
    :goto_7
    iput-object v4, p0, Laaui;->f:Laaty;

    .line 296
    .line 297
    iget-object v3, p0, Laaui;->e:Laate;

    .line 298
    .line 299
    invoke-interface {v2}, Laatw;->g()Z

    .line 300
    .line 301
    .line 302
    move-result v2

    .line 303
    sget-object v4, Laamd;->a:Laamd;

    .line 304
    .line 305
    invoke-static {v3, v2, v4}, Lzyv;->a(Laate;ZLaamd;)V
    :try_end_1
    .catch Llrx; {:try_start_1 .. :try_end_1} :catch_1
    .catch Landroid/os/RemoteException; {:try_start_1 .. :try_end_1} :catch_0

    .line 306
    .line 307
    .line 308
    :cond_f
    return-void

    .line 309
    :catch_0
    move-exception v0

    .line 310
    iget-object v1, p0, Laaui;->e:Laate;

    .line 311
    .line 312
    iget-object p0, p0, Laaui;->b:Laatw;

    .line 313
    .line 314
    invoke-interface {p0}, Laatw;->g()Z

    .line 315
    .line 316
    .line 317
    move-result v2

    .line 318
    sget-object v3, Laamd;->C:Laamd;

    .line 319
    .line 320
    invoke-static {v1, v2, v3}, Lzyv;->a(Laate;ZLaamd;)V

    .line 321
    .line 322
    .line 323
    const-string v1, "Failed to create text recognizer "

    .line 324
    .line 325
    invoke-interface {p0}, Laatw;->d()Ljava/lang/String;

    .line 326
    .line 327
    .line 328
    move-result-object p0

    .line 329
    invoke-virtual {v1, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 330
    .line 331
    .line 332
    move-result-object p0

    .line 333
    new-instance v1, Lzwr;

    .line 334
    .line 335
    invoke-direct {v1, p0, v0}, Lzwr;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 336
    .line 337
    .line 338
    throw v1

    .line 339
    :catch_1
    move-exception v2

    .line 340
    iget-object v3, p0, Laaui;->e:Laate;

    .line 341
    .line 342
    iget-object v4, p0, Laaui;->b:Laatw;

    .line 343
    .line 344
    invoke-interface {v4}, Laatw;->g()Z

    .line 345
    .line 346
    .line 347
    move-result v5

    .line 348
    sget-object v6, Laamd;->B:Laamd;

    .line 349
    .line 350
    invoke-static {v3, v5, v6}, Lzyv;->a(Laate;ZLaamd;)V

    .line 351
    .line 352
    .line 353
    invoke-interface {v4}, Laatw;->g()Z

    .line 354
    .line 355
    .line 356
    move-result v3

    .line 357
    if-nez v3, :cond_11

    .line 358
    .line 359
    iget-boolean v0, p0, Laaui;->d:Z

    .line 360
    .line 361
    if-nez v0, :cond_10

    .line 362
    .line 363
    iget-object v0, p0, Laaui;->a:Landroid/content/Context;

    .line 364
    .line 365
    invoke-static {v4}, Lzwz;->n(Laatw;)[Llhz;

    .line 366
    .line 367
    .line 368
    move-result-object v2

    .line 369
    invoke-static {v0, v2}, Lzxo;->a(Landroid/content/Context;[Llhz;)V

    .line 370
    .line 371
    .line 372
    iput-boolean v1, p0, Laaui;->d:Z

    .line 373
    .line 374
    :cond_10
    new-instance p0, Lzwr;

    .line 375
    .line 376
    const-string v0, "Waiting for the text optional module to be downloaded. Please wait."

    .line 377
    .line 378
    const/16 v1, 0xe

    .line 379
    .line 380
    invoke-direct {p0, v0, v1}, Lzwr;-><init>(Ljava/lang/String;I)V

    .line 381
    .line 382
    .line 383
    throw p0

    .line 384
    :cond_11
    new-instance p0, Lzwr;

    .line 385
    .line 386
    invoke-interface {v4}, Laatw;->d()Ljava/lang/String;

    .line 387
    .line 388
    .line 389
    move-result-object v3

    .line 390
    new-array v0, v0, [Ljava/lang/Object;

    .line 391
    .line 392
    const/4 v4, 0x0

    .line 393
    aput-object v3, v0, v4

    .line 394
    .line 395
    invoke-virtual {v2}, Llrx;->getMessage()Ljava/lang/String;

    .line 396
    .line 397
    .line 398
    move-result-object v3

    .line 399
    aput-object v3, v0, v1

    .line 400
    .line 401
    const-string v1, "Failed to load text module %s. %s"

    .line 402
    .line 403
    invoke-static {v1, v0}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 404
    .line 405
    .line 406
    move-result-object v0

    .line 407
    invoke-direct {p0, v0, v2}, Lzwr;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 408
    .line 409
    .line 410
    throw p0
.end method

.method public final b()V
    .locals 3

    .line 1
    iget-object v0, p0, Laaui;->f:Laaty;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    :try_start_0
    invoke-virtual {v0}, Lemk;->a()Landroid/os/Parcel;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    const/4 v2, 0x2

    .line 10
    invoke-virtual {v0, v2, v1}, Lemk;->C(ILandroid/os/Parcel;)V
    :try_end_0
    .catch Landroid/os/RemoteException; {:try_start_0 .. :try_end_0} :catch_0

    .line 11
    .line 12
    .line 13
    goto :goto_0

    .line 14
    :catch_0
    move-exception v0

    .line 15
    iget-object v1, p0, Laaui;->b:Laatw;

    .line 16
    .line 17
    const-string v2, "Failed to release text recognizer "

    .line 18
    .line 19
    invoke-interface {v1}, Laatw;->d()Ljava/lang/String;

    .line 20
    .line 21
    .line 22
    move-result-object v1

    .line 23
    invoke-virtual {v2, v1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 24
    .line 25
    .line 26
    move-result-object v1

    .line 27
    const-string v2, "DecoupledTextDelegate"

    .line 28
    .line 29
    invoke-static {v2, v1, v0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 30
    .line 31
    .line 32
    :goto_0
    const/4 v0, 0x0

    .line 33
    iput-object v0, p0, Laaui;->f:Laaty;

    .line 34
    .line 35
    :cond_0
    const/4 v0, 0x0

    .line 36
    iput-boolean v0, p0, Laaui;->c:Z

    .line 37
    .line 38
    return-void
.end method

.method public final c(Laatp;)Laaqf;
    .locals 8

    .line 1
    iget-object v0, p0, Laaui;->f:Laaty;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0}, Laaui;->a()V

    .line 6
    .line 7
    .line 8
    :cond_0
    iget-object v0, p0, Laaui;->f:Laaty;

    .line 9
    .line 10
    invoke-static {v0}, Llqe;->av(Ljava/lang/Object;)V

    .line 11
    .line 12
    .line 13
    iget-boolean v1, p0, Laaui;->c:Z

    .line 14
    .line 15
    if-nez v1, :cond_1

    .line 16
    .line 17
    :try_start_0
    invoke-virtual {v0}, Lemk;->a()Landroid/os/Parcel;

    .line 18
    .line 19
    .line 20
    move-result-object v1

    .line 21
    const/4 v2, 0x1

    .line 22
    invoke-virtual {v0, v2, v1}, Lemk;->C(ILandroid/os/Parcel;)V

    .line 23
    .line 24
    .line 25
    iput-boolean v2, p0, Laaui;->c:Z
    :try_end_0
    .catch Landroid/os/RemoteException; {:try_start_0 .. :try_end_0} :catch_0

    .line 26
    .line 27
    goto :goto_0

    .line 28
    :catch_0
    move-exception v0

    .line 29
    move-object p1, v0

    .line 30
    iget-object p0, p0, Laaui;->b:Laatw;

    .line 31
    .line 32
    const-string v0, "Failed to init text recognizer "

    .line 33
    .line 34
    invoke-interface {p0}, Laatw;->d()Ljava/lang/String;

    .line 35
    .line 36
    .line 37
    move-result-object p0

    .line 38
    invoke-virtual {v0, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 39
    .line 40
    .line 41
    move-result-object p0

    .line 42
    new-instance v0, Lzwr;

    .line 43
    .line 44
    invoke-direct {v0, p0, p1}, Lzwr;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 45
    .line 46
    .line 47
    throw v0

    .line 48
    :cond_1
    :goto_0
    iget v3, p1, Laatp;->b:I

    .line 49
    .line 50
    iget v4, p1, Laatp;->c:I

    .line 51
    .line 52
    new-instance v1, Laatq;

    .line 53
    .line 54
    const/4 v5, 0x0

    .line 55
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 56
    .line 57
    .line 58
    move-result-wide v6

    .line 59
    const/4 v2, -0x1

    .line 60
    invoke-direct/range {v1 .. v7}, Laatq;-><init>(IIIIJ)V

    .line 61
    .line 62
    .line 63
    iget-object p1, p1, Laatp;->a:Landroid/graphics/Bitmap;

    .line 64
    .line 65
    invoke-static {p1}, Llqe;->av(Ljava/lang/Object;)V

    .line 66
    .line 67
    .line 68
    new-instance v2, Llro;

    .line 69
    .line 70
    invoke-direct {v2, p1}, Llro;-><init>(Ljava/lang/Object;)V

    .line 71
    .line 72
    .line 73
    :try_start_1
    invoke-virtual {v0}, Lemk;->a()Landroid/os/Parcel;

    .line 74
    .line 75
    .line 76
    move-result-object p1

    .line 77
    invoke-static {p1, v2}, Lemm;->d(Landroid/os/Parcel;Landroid/os/IInterface;)V

    .line 78
    .line 79
    .line 80
    invoke-static {p1, v1}, Lemm;->c(Landroid/os/Parcel;Landroid/os/Parcelable;)V

    .line 81
    .line 82
    .line 83
    const/4 v1, 0x3

    .line 84
    invoke-virtual {v0, v1, p1}, Lemk;->A(ILandroid/os/Parcel;)Landroid/os/Parcel;

    .line 85
    .line 86
    .line 87
    move-result-object p1

    .line 88
    sget-object v0, Laaud;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 89
    .line 90
    invoke-static {p1, v0}, Lemm;->a(Landroid/os/Parcel;Landroid/os/Parcelable$Creator;)Landroid/os/Parcelable;

    .line 91
    .line 92
    .line 93
    move-result-object v0

    .line 94
    check-cast v0, Laaud;

    .line 95
    .line 96
    invoke-virtual {p1}, Landroid/os/Parcel;->recycle()V

    .line 97
    .line 98
    .line 99
    new-instance p1, Laaqf;

    .line 100
    .line 101
    invoke-direct {p1, v0}, Laaqf;-><init>(Laaud;)V
    :try_end_1
    .catch Landroid/os/RemoteException; {:try_start_1 .. :try_end_1} :catch_1

    .line 102
    .line 103
    .line 104
    return-object p1

    .line 105
    :catch_1
    move-exception v0

    .line 106
    move-object p1, v0

    .line 107
    iget-object p0, p0, Laaui;->b:Laatw;

    .line 108
    .line 109
    const-string v0, "Failed to run text recognizer "

    .line 110
    .line 111
    invoke-interface {p0}, Laatw;->d()Ljava/lang/String;

    .line 112
    .line 113
    .line 114
    move-result-object p0

    .line 115
    invoke-virtual {v0, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 116
    .line 117
    .line 118
    move-result-object p0

    .line 119
    new-instance v0, Lzwr;

    .line 120
    .line 121
    invoke-direct {v0, p0, p1}, Lzwr;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 122
    .line 123
    .line 124
    throw v0
.end method
