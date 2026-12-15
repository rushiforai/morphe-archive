.class final Lczb;
.super Lacws;
.source "PG"

# interfaces
.implements Lacxw;


# instance fields
.field a:I

.field final synthetic b:Lcvj;

.field final synthetic c:Lczc;

.field private synthetic d:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Lcvj;Lczc;Lacvx;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lczb;->b:Lcvj;

    .line 2
    .line 3
    iput-object p2, p0, Lczb;->c:Lczc;

    .line 4
    .line 5
    const/4 p1, 0x2

    .line 6
    invoke-direct {p0, p1, p3}, Lacws;-><init>(ILacvx;)V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final bridge synthetic a(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    .locals 0

    .line 1
    check-cast p1, Ladgp;

    .line 2
    .line 3
    check-cast p2, Lacvx;

    .line 4
    .line 5
    invoke-virtual {p0, p1, p2}, Lacwm;->c(Ljava/lang/Object;Lacvx;)Lacvx;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    sget-object p1, Lactx;->a:Lactx;

    .line 10
    .line 11
    check-cast p0, Lczb;

    .line 12
    .line 13
    invoke-virtual {p0, p1}, Lczb;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    return-object p0
.end method

.method public final b(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 12

    .line 1
    iget-object v0, p0, Lczb;->d:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast v0, Ladgp;

    .line 4
    .line 5
    sget-object v1, Lacwf;->a:Lacwf;

    .line 6
    .line 7
    iget v2, p0, Lczb;->a:I

    .line 8
    .line 9
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 10
    .line 11
    .line 12
    if-nez v2, :cond_10

    .line 13
    .line 14
    iget-object p1, p0, Lczb;->b:Lcvj;

    .line 15
    .line 16
    invoke-virtual {p1}, Lcvj;->a()Landroid/net/NetworkRequest;

    .line 17
    .line 18
    .line 19
    move-result-object v2

    .line 20
    const/16 v3, 0x1e

    .line 21
    .line 22
    const/4 v4, 0x3

    .line 23
    const/4 v5, 0x0

    .line 24
    const/4 v6, 0x0

    .line 25
    const/4 v7, 0x1

    .line 26
    if-nez v2, :cond_7

    .line 27
    .line 28
    iget p1, p1, Lcvj;->j:I

    .line 29
    .line 30
    if-nez p1, :cond_0

    .line 31
    .line 32
    const-string p1, "<this>"

    .line 33
    .line 34
    invoke-static {p1}, Lacyo;->i(Ljava/lang/String;)V

    .line 35
    .line 36
    .line 37
    move p1, v5

    .line 38
    :cond_0
    if-ne p1, v7, :cond_1

    .line 39
    .line 40
    move-object v2, v6

    .line 41
    goto :goto_1

    .line 42
    :cond_1
    new-instance v2, Landroid/net/NetworkRequest$Builder;

    .line 43
    .line 44
    invoke-direct {v2}, Landroid/net/NetworkRequest$Builder;-><init>()V

    .line 45
    .line 46
    .line 47
    const/16 v8, 0xc

    .line 48
    .line 49
    invoke-virtual {v2, v8}, Landroid/net/NetworkRequest$Builder;->addCapability(I)Landroid/net/NetworkRequest$Builder;

    .line 50
    .line 51
    .line 52
    move-result-object v2

    .line 53
    const/16 v8, 0x10

    .line 54
    .line 55
    invoke-virtual {v2, v8}, Landroid/net/NetworkRequest$Builder;->addCapability(I)Landroid/net/NetworkRequest$Builder;

    .line 56
    .line 57
    .line 58
    move-result-object v2

    .line 59
    const/16 v8, 0xf

    .line 60
    .line 61
    invoke-virtual {v2, v8}, Landroid/net/NetworkRequest$Builder;->removeCapability(I)Landroid/net/NetworkRequest$Builder;

    .line 62
    .line 63
    .line 64
    move-result-object v2

    .line 65
    const/16 v8, 0xd

    .line 66
    .line 67
    invoke-virtual {v2, v8}, Landroid/net/NetworkRequest$Builder;->removeCapability(I)Landroid/net/NetworkRequest$Builder;

    .line 68
    .line 69
    .line 70
    move-result-object v2

    .line 71
    sget v8, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 72
    .line 73
    if-lt v8, v3, :cond_2

    .line 74
    .line 75
    const/4 v8, 0x6

    .line 76
    if-ne p1, v8, :cond_2

    .line 77
    .line 78
    const/16 p1, 0x19

    .line 79
    .line 80
    invoke-virtual {v2, p1}, Landroid/net/NetworkRequest$Builder;->addCapability(I)Landroid/net/NetworkRequest$Builder;

    .line 81
    .line 82
    .line 83
    move-result-object p1

    .line 84
    invoke-virtual {p1}, Landroid/net/NetworkRequest$Builder;->build()Landroid/net/NetworkRequest;

    .line 85
    .line 86
    .line 87
    move-result-object v2

    .line 88
    goto :goto_1

    .line 89
    :cond_2
    add-int/lit8 v8, p1, -0x1

    .line 90
    .line 91
    if-eqz p1, :cond_6

    .line 92
    .line 93
    const/4 p1, 0x2

    .line 94
    if-eq v8, p1, :cond_4

    .line 95
    .line 96
    if-eq v8, v4, :cond_3

    .line 97
    .line 98
    const/4 p1, 0x4

    .line 99
    if-ne v8, p1, :cond_5

    .line 100
    .line 101
    invoke-virtual {v2, v5}, Landroid/net/NetworkRequest$Builder;->addTransportType(I)Landroid/net/NetworkRequest$Builder;

    .line 102
    .line 103
    .line 104
    move-result-object v2

    .line 105
    goto :goto_0

    .line 106
    :cond_3
    const/16 p1, 0x12

    .line 107
    .line 108
    invoke-virtual {v2, p1}, Landroid/net/NetworkRequest$Builder;->addCapability(I)Landroid/net/NetworkRequest$Builder;

    .line 109
    .line 110
    .line 111
    move-result-object v2

    .line 112
    goto :goto_0

    .line 113
    :cond_4
    const/16 p1, 0xb

    .line 114
    .line 115
    invoke-virtual {v2, p1}, Landroid/net/NetworkRequest$Builder;->addCapability(I)Landroid/net/NetworkRequest$Builder;

    .line 116
    .line 117
    .line 118
    move-result-object v2

    .line 119
    :cond_5
    :goto_0
    invoke-virtual {v2}, Landroid/net/NetworkRequest$Builder;->build()Landroid/net/NetworkRequest;

    .line 120
    .line 121
    .line 122
    move-result-object v2

    .line 123
    goto :goto_1

    .line 124
    :cond_6
    throw v6

    .line 125
    :cond_7
    :goto_1
    if-nez v2, :cond_8

    .line 126
    .line 127
    invoke-interface {v0, v6}, Ladgs;->u(Ljava/lang/Throwable;)Z

    .line 128
    .line 129
    .line 130
    sget-object v1, Lactx;->a:Lactx;

    .line 131
    .line 132
    return-object v1

    .line 133
    :cond_8
    iget-object p1, p0, Lczb;->c:Lczc;

    .line 134
    .line 135
    new-instance v8, Lbvc;

    .line 136
    .line 137
    const/4 v9, 0x5

    .line 138
    invoke-direct {v8, p1, v0, v6, v9}, Lbvc;-><init>(Lczc;Ladgp;Lacvx;I)V

    .line 139
    .line 140
    .line 141
    invoke-static {v0, v6, v5, v8, v4}, Lacyz;->n(Ladci;Lacwc;ILacxw;I)Ladds;

    .line 142
    .line 143
    .line 144
    move-result-object v4

    .line 145
    new-instance v8, Ldan;

    .line 146
    .line 147
    invoke-direct {v8, v4, v0, v7}, Ldan;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 148
    .line 149
    .line 150
    sget v4, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 151
    .line 152
    const/4 v9, 0x7

    .line 153
    if-lt v4, v3, :cond_d

    .line 154
    .line 155
    sget-object v3, Lczf;->a:Lczf;

    .line 156
    .line 157
    iget-object p1, p1, Lczc;->a:Landroid/net/ConnectivityManager;

    .line 158
    .line 159
    if-nez p1, :cond_9

    .line 160
    .line 161
    const-string v3, "connManager"

    .line 162
    .line 163
    invoke-static {v3}, Lacyo;->i(Ljava/lang/String;)V

    .line 164
    .line 165
    .line 166
    :cond_9
    sget-object v3, Lczf;->b:Ljava/lang/Object;

    .line 167
    .line 168
    monitor-enter v3

    .line 169
    :try_start_0
    sget-object v4, Lczf;->c:Ljava/util/Map;

    .line 170
    .line 171
    invoke-interface {v4}, Ljava/util/Map;->isEmpty()Z

    .line 172
    .line 173
    .line 174
    move-result v4

    .line 175
    if-eqz v4, :cond_a

    .line 176
    .line 177
    invoke-static {}, Lcvy;->b()V

    .line 178
    .line 179
    .line 180
    sget-object v4, Lczj;->a:Ljava/lang/String;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 181
    .line 182
    :try_start_1
    sget-object v4, Lczf;->a:Lczf;

    .line 183
    .line 184
    invoke-static {p1, v4}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/net/ConnectivityManager;Landroid/net/ConnectivityManager$NetworkCallback;)V
    :try_end_1
    .catch Ljava/lang/SecurityException; {:try_start_1 .. :try_end_1} :catch_0
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 185
    .line 186
    .line 187
    goto :goto_3

    .line 188
    :catch_0
    move-exception p1

    .line 189
    :try_start_2
    invoke-static {}, Lcvy;->b()V

    .line 190
    .line 191
    .line 192
    sget-object v2, Lczj;->a:Ljava/lang/String;

    .line 193
    .line 194
    const-string v4, "NetworkRequestConstraintController couldn\'t register callback"

    .line 195
    .line 196
    invoke-static {v2, v4, p1}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 197
    .line 198
    .line 199
    new-instance p1, Lcyz;

    .line 200
    .line 201
    invoke-direct {p1, v9}, Lcyz;-><init>(I)V

    .line 202
    .line 203
    .line 204
    invoke-interface {v8, p1}, Lacxs;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 205
    .line 206
    .line 207
    new-instance p1, Lcti;

    .line 208
    .line 209
    const/16 v2, 0x8

    .line 210
    .line 211
    invoke-direct {p1, v2}, Lcti;-><init>(I)V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 212
    .line 213
    .line 214
    monitor-exit v3

    .line 215
    goto/16 :goto_6

    .line 216
    .line 217
    :cond_a
    :try_start_3
    sget-boolean v4, Lczf;->e:Z

    .line 218
    .line 219
    if-eqz v4, :cond_c

    .line 220
    .line 221
    sget-object v4, Lczf;->f:Ljava/lang/Boolean;

    .line 222
    .line 223
    if-eqz v4, :cond_c

    .line 224
    .line 225
    invoke-static {}, Lcvy;->b()V

    .line 226
    .line 227
    .line 228
    sget-object v4, Lczj;->a:Ljava/lang/String;

    .line 229
    .line 230
    sget-object v4, Lczf;->d:Landroid/net/NetworkCapabilities;

    .line 231
    .line 232
    sget-object v5, Lczf;->a:Lczf;

    .line 233
    .line 234
    invoke-virtual {v5, v2, v4}, Lczf;->a(Landroid/net/NetworkRequest;Landroid/net/NetworkCapabilities;)Z

    .line 235
    .line 236
    .line 237
    move-result v4

    .line 238
    if-eqz v4, :cond_b

    .line 239
    .line 240
    sget-object v4, Lcyy;->a:Lcyy;

    .line 241
    .line 242
    goto :goto_2

    .line 243
    :cond_b
    new-instance v4, Lcyz;

    .line 244
    .line 245
    invoke-direct {v4, v9}, Lcyz;-><init>(I)V

    .line 246
    .line 247
    .line 248
    :goto_2
    invoke-interface {v8, v4}, Lacxs;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 249
    .line 250
    .line 251
    :cond_c
    :goto_3
    sget-object v4, Lczf;->c:Ljava/util/Map;

    .line 252
    .line 253
    invoke-interface {v4, v8, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 254
    .line 255
    .line 256
    move-result-object v2

    .line 257
    check-cast v2, Landroid/net/NetworkRequest;
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 258
    .line 259
    monitor-exit v3

    .line 260
    new-instance v2, Lczk;

    .line 261
    .line 262
    invoke-direct {v2, v8, p1, v7}, Lczk;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 263
    .line 264
    .line 265
    goto :goto_5

    .line 266
    :catchall_0
    move-exception p0

    .line 267
    monitor-exit v3

    .line 268
    throw p0

    .line 269
    :cond_d
    iget-object p1, p0, Lczb;->c:Lczc;

    .line 270
    .line 271
    sget v3, Lcza;->a:I

    .line 272
    .line 273
    iget-object p1, p1, Lczc;->a:Landroid/net/ConnectivityManager;

    .line 274
    .line 275
    if-nez p1, :cond_e

    .line 276
    .line 277
    const-string v3, "connManager"

    .line 278
    .line 279
    invoke-static {v3}, Lacyo;->i(Ljava/lang/String;)V

    .line 280
    .line 281
    .line 282
    :cond_e
    new-instance v3, Lcza;

    .line 283
    .line 284
    invoke-direct {v3, v8}, Lcza;-><init>(Lacxs;)V

    .line 285
    .line 286
    .line 287
    new-instance v4, Lacyu;

    .line 288
    .line 289
    invoke-direct {v4}, Ljava/lang/Object;-><init>()V

    .line 290
    .line 291
    .line 292
    :try_start_4
    invoke-static {}, Lcvy;->b()V

    .line 293
    .line 294
    .line 295
    sget-object v10, Lczj;->a:Ljava/lang/String;

    .line 296
    .line 297
    invoke-virtual {p1, v2, v3}, Landroid/net/ConnectivityManager;->registerNetworkCallback(Landroid/net/NetworkRequest;Landroid/net/ConnectivityManager$NetworkCallback;)V

    .line 298
    .line 299
    .line 300
    iput-boolean v7, v4, Lacyu;->a:Z
    :try_end_4
    .catch Ljava/lang/SecurityException; {:try_start_4 .. :try_end_4} :catch_2
    .catch Ljava/lang/RuntimeException; {:try_start_4 .. :try_end_4} :catch_1

    .line 301
    .line 302
    goto :goto_4

    .line 303
    :catch_1
    move-exception v2

    .line 304
    invoke-virtual {v2}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 305
    .line 306
    .line 307
    move-result-object v10

    .line 308
    invoke-virtual {v10}, Ljava/lang/Class;->getName()Ljava/lang/String;

    .line 309
    .line 310
    .line 311
    move-result-object v10

    .line 312
    const-string v11, "getName(...)"

    .line 313
    .line 314
    invoke-static {v10, v11}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 315
    .line 316
    .line 317
    const-string v11, "TooManyRequestsException"

    .line 318
    .line 319
    invoke-static {v10, v11, v5}, Lacyo;->W(Ljava/lang/String;Ljava/lang/String;Z)Z

    .line 320
    .line 321
    .line 322
    move-result v5

    .line 323
    if-eqz v5, :cond_f

    .line 324
    .line 325
    invoke-static {}, Lcvy;->b()V

    .line 326
    .line 327
    .line 328
    sget-object v2, Lczj;->a:Ljava/lang/String;

    .line 329
    .line 330
    new-instance v2, Lcyz;

    .line 331
    .line 332
    invoke-direct {v2, v9}, Lcyz;-><init>(I)V

    .line 333
    .line 334
    .line 335
    invoke-interface {v8, v2}, Lacxs;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 336
    .line 337
    .line 338
    goto :goto_4

    .line 339
    :cond_f
    throw v2

    .line 340
    :catch_2
    move-exception v2

    .line 341
    invoke-static {}, Lcvy;->b()V

    .line 342
    .line 343
    .line 344
    sget-object v5, Lczj;->a:Ljava/lang/String;

    .line 345
    .line 346
    const-string v10, "NetworkRequestConstraintController couldn\'t register callback"

    .line 347
    .line 348
    invoke-static {v5, v10, v2}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 349
    .line 350
    .line 351
    new-instance v2, Lcyz;

    .line 352
    .line 353
    invoke-direct {v2, v9}, Lcyz;-><init>(I)V

    .line 354
    .line 355
    .line 356
    invoke-interface {v8, v2}, Lacxs;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 357
    .line 358
    .line 359
    :goto_4
    new-instance v2, Lrhv;

    .line 360
    .line 361
    invoke-direct {v2, v4, p1, v3, v7}, Lrhv;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 362
    .line 363
    .line 364
    :goto_5
    move-object p1, v2

    .line 365
    :goto_6
    new-instance v2, Liza;

    .line 366
    .line 367
    invoke-direct {v2, p1, v7}, Liza;-><init>(Ljava/lang/Object;I)V

    .line 368
    .line 369
    .line 370
    iput-object v6, p0, Lczb;->d:Ljava/lang/Object;

    .line 371
    .line 372
    iput v7, p0, Lczb;->a:I

    .line 373
    .line 374
    invoke-static {v0, v2, p0}, Ladzx;->A(Ladgp;Lacxh;Lacvx;)Ljava/lang/Object;

    .line 375
    .line 376
    .line 377
    move-result-object p0

    .line 378
    if-eq p0, v1, :cond_11

    .line 379
    .line 380
    :cond_10
    sget-object v1, Lactx;->a:Lactx;

    .line 381
    .line 382
    :cond_11
    return-object v1
.end method

.method public final c(Ljava/lang/Object;Lacvx;)Lacvx;
    .locals 2

    .line 1
    new-instance v0, Lczb;

    .line 2
    .line 3
    iget-object v1, p0, Lczb;->b:Lcvj;

    .line 4
    .line 5
    iget-object p0, p0, Lczb;->c:Lczc;

    .line 6
    .line 7
    invoke-direct {v0, v1, p0, p2}, Lczb;-><init>(Lcvj;Lczc;Lacvx;)V

    .line 8
    .line 9
    .line 10
    iput-object p1, v0, Lczb;->d:Ljava/lang/Object;

    .line 11
    .line 12
    return-object v0
.end method
