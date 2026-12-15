.class public final Loos;
.super Lacws;
.source "PG"

# interfaces
.implements Lacxw;


# instance fields
.field private final synthetic $cid:I

.field a:Ljava/lang/Object;

.field b:I

.field final synthetic c:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Ldnk;Lacvx;I)V
    .locals 0

    .line 1
    iput p3, p0, Loos;->$cid:I

    .line 2
    .line 3
    iput-object p1, p0, Loos;->c:Ljava/lang/Object;

    .line 4
    .line 5
    const/4 p1, 0x2

    .line 6
    invoke-direct {p0, p1, p2}, Lacws;-><init>(ILacvx;)V

    .line 7
    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Loot;Lacvx;I)V
    .locals 0

    .line 10
    iput p3, p0, Loos;->$cid:I

    iput-object p1, p0, Loos;->c:Ljava/lang/Object;

    const/4 p1, 0x2

    invoke-direct {p0, p1, p2}, Lacws;-><init>(ILacvx;)V

    return-void
.end method

.method public constructor <init>(Ltdk;Lacvx;I)V
    .locals 0

    .line 11
    iput p3, p0, Loos;->$cid:I

    iput-object p1, p0, Loos;->c:Ljava/lang/Object;

    const/4 p1, 0x2

    invoke-direct {p0, p1, p2}, Lacws;-><init>(ILacvx;)V

    return-void
.end method


# virtual methods
.method public final synthetic a(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    .locals 2

    .line 1
    iget v0, p0, Loos;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    const/4 v1, 0x1

    .line 6
    if-eq v0, v1, :cond_0

    .line 7
    .line 8
    check-cast p1, Ladci;

    .line 9
    .line 10
    check-cast p2, Lacvx;

    .line 11
    .line 12
    invoke-virtual {p0, p1, p2}, Lacwm;->c(Ljava/lang/Object;Lacvx;)Lacvx;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    sget-object p1, Lactx;->a:Lactx;

    .line 17
    .line 18
    check-cast p0, Loos;

    .line 19
    .line 20
    invoke-virtual {p0, p1}, Loos;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    goto :goto_0

    .line 25
    :cond_0
    check-cast p1, Ladci;

    .line 26
    .line 27
    check-cast p2, Lacvx;

    .line 28
    .line 29
    invoke-virtual {p0, p1, p2}, Lacwm;->c(Ljava/lang/Object;Lacvx;)Lacvx;

    .line 30
    .line 31
    .line 32
    move-result-object p0

    .line 33
    sget-object p1, Lactx;->a:Lactx;

    .line 34
    .line 35
    check-cast p0, Loos;

    .line 36
    .line 37
    invoke-virtual {p0, p1}, Loos;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 38
    .line 39
    .line 40
    move-result-object p0

    .line 41
    goto :goto_0

    .line 42
    :cond_1
    check-cast p1, Ladci;

    .line 43
    .line 44
    check-cast p2, Lacvx;

    .line 45
    .line 46
    invoke-virtual {p0, p1, p2}, Lacwm;->c(Ljava/lang/Object;Lacvx;)Lacvx;

    .line 47
    .line 48
    .line 49
    move-result-object p0

    .line 50
    sget-object p1, Lactx;->a:Lactx;

    .line 51
    .line 52
    check-cast p0, Loos;

    .line 53
    .line 54
    invoke-virtual {p0, p1}, Loos;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 55
    .line 56
    .line 57
    move-result-object p0

    .line 58
    :goto_0
    return-object p0
.end method

.method public final b(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 14

    .line 1
    iget v0, p0, Loos;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x2

    .line 4
    const/4 v2, 0x0

    .line 5
    const/4 v3, 0x1

    .line 6
    if-eqz v0, :cond_13

    .line 7
    .line 8
    if-eq v0, v3, :cond_3

    .line 9
    .line 10
    sget-object v0, Lacwf;->a:Lacwf;

    .line 11
    .line 12
    iget v2, p0, Loos;->b:I

    .line 13
    .line 14
    if-eqz v2, :cond_0

    .line 15
    .line 16
    iget-object v4, p0, Loos;->a:Ljava/lang/Object;

    .line 17
    .line 18
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 19
    .line 20
    .line 21
    if-eq v2, v3, :cond_1

    .line 22
    .line 23
    goto :goto_0

    .line 24
    :cond_0
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 25
    .line 26
    .line 27
    iget-object p1, p0, Loos;->c:Ljava/lang/Object;

    .line 28
    .line 29
    check-cast p1, Ltdk;

    .line 30
    .line 31
    invoke-virtual {p1}, Ltdk;->b()Ladgf;

    .line 32
    .line 33
    .line 34
    move-result-object p1

    .line 35
    invoke-interface {p1}, Ladgf;->A()Ladfu;

    .line 36
    .line 37
    .line 38
    move-result-object p1

    .line 39
    move-object v4, p1

    .line 40
    :goto_0
    iput-object v4, p0, Loos;->a:Ljava/lang/Object;

    .line 41
    .line 42
    iput v3, p0, Loos;->b:I

    .line 43
    .line 44
    move-object p1, v4

    .line 45
    check-cast p1, Ladfu;

    .line 46
    .line 47
    invoke-virtual {p1, p0}, Ladfu;->a(Lacvx;)Ljava/lang/Object;

    .line 48
    .line 49
    .line 50
    move-result-object p1

    .line 51
    if-eq p1, v0, :cond_19

    .line 52
    .line 53
    :cond_1
    check-cast p1, Ljava/lang/Boolean;

    .line 54
    .line 55
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 56
    .line 57
    .line 58
    move-result p1

    .line 59
    if-eqz p1, :cond_2

    .line 60
    .line 61
    move-object p1, v4

    .line 62
    check-cast p1, Ladfu;

    .line 63
    .line 64
    invoke-virtual {p1}, Ladfu;->b()Ljava/lang/Object;

    .line 65
    .line 66
    .line 67
    move-result-object p1

    .line 68
    check-cast p1, Ladds;

    .line 69
    .line 70
    iput-object v4, p0, Loos;->a:Ljava/lang/Object;

    .line 71
    .line 72
    iput v1, p0, Loos;->b:I

    .line 73
    .line 74
    invoke-interface {p1, p0}, Ladds;->o(Lacvx;)Ljava/lang/Object;

    .line 75
    .line 76
    .line 77
    move-result-object p1

    .line 78
    if-eq p1, v0, :cond_19

    .line 79
    .line 80
    goto :goto_0

    .line 81
    :cond_2
    sget-object v0, Lactx;->a:Lactx;

    .line 82
    .line 83
    return-object v0

    .line 84
    :cond_3
    sget-object v0, Lacwf;->a:Lacwf;

    .line 85
    .line 86
    iget v4, p0, Loos;->b:I

    .line 87
    .line 88
    const/4 v5, 0x0

    .line 89
    if-eqz v4, :cond_5

    .line 90
    .line 91
    if-ne v4, v3, :cond_4

    .line 92
    .line 93
    iget-object v3, p0, Loos;->a:Ljava/lang/Object;

    .line 94
    .line 95
    :try_start_0
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 96
    .line 97
    .line 98
    goto :goto_1

    .line 99
    :cond_4
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 100
    .line 101
    .line 102
    goto :goto_2

    .line 103
    :cond_5
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 104
    .line 105
    .line 106
    iget-object p1, p0, Loos;->c:Ljava/lang/Object;

    .line 107
    .line 108
    move-object v4, p1

    .line 109
    check-cast v4, Ldnk;

    .line 110
    .line 111
    iget-object v4, v4, Ldnk;->e:Ladjd;

    .line 112
    .line 113
    invoke-virtual {v4}, Ladjd;->c()Ljava/lang/Object;

    .line 114
    .line 115
    .line 116
    move-result-object v4

    .line 117
    check-cast v4, Ldnl;

    .line 118
    .line 119
    iget-object v4, v4, Ldnl;->c:Ljava/util/UUID;

    .line 120
    .line 121
    :try_start_1
    check-cast p1, Ldnk;

    .line 122
    .line 123
    iget-object p1, p1, Ldnk;->b:Ladil;

    .line 124
    .line 125
    iput-object v4, p0, Loos;->a:Ljava/lang/Object;

    .line 126
    .line 127
    iput v3, p0, Loos;->b:I

    .line 128
    .line 129
    invoke-static {p1, p0}, Lacyo;->aF(Ladhd;Lacvx;)Ljava/lang/Object;

    .line 130
    .line 131
    .line 132
    move-result-object p1

    .line 133
    if-eq p1, v0, :cond_19

    .line 134
    .line 135
    move-object v3, v4

    .line 136
    :goto_1
    move-object v8, p1

    .line 137
    check-cast v8, Ldlr;

    .line 138
    .line 139
    iget-object p1, p0, Loos;->c:Ljava/lang/Object;

    .line 140
    .line 141
    sget-object v4, Ldnu;->a:Ldnu;

    .line 142
    .line 143
    move-object v6, p1

    .line 144
    check-cast v6, Ldnk;

    .line 145
    .line 146
    invoke-virtual {v6, v4}, Ldnk;->d(Ldoe;)V

    .line 147
    .line 148
    .line 149
    new-instance v4, Ladby;

    .line 150
    .line 151
    invoke-direct {v4}, Ladby;-><init>()V

    .line 152
    .line 153
    .line 154
    invoke-static {v8}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 155
    .line 156
    .line 157
    move-object v6, p1

    .line 158
    check-cast v6, Ldnk;

    .line 159
    .line 160
    iget-object v6, v6, Ldnk;->f:Lykw;

    .line 161
    .line 162
    move-object v7, p1

    .line 163
    check-cast v7, Ldnk;

    .line 164
    .line 165
    iget-object v7, v7, Ldnk;->a:Landroid/content/Context;

    .line 166
    .line 167
    new-instance v10, Ldnh;

    .line 168
    .line 169
    invoke-direct {v10, p1, v4, v2}, Ldnh;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 170
    .line 171
    .line 172
    new-instance v11, Ldmu;

    .line 173
    .line 174
    const/16 v9, 0x10

    .line 175
    .line 176
    invoke-direct {v11, p1, v9}, Ldmu;-><init>(Ljava/lang/Object;I)V

    .line 177
    .line 178
    .line 179
    new-instance v12, Ldnj;

    .line 180
    .line 181
    check-cast p1, Ldnk;

    .line 182
    .line 183
    invoke-direct {v12, v4, p1, v8, v5}, Ldnj;-><init>(Ladby;Ldnk;Ldlr;Lacvx;)V

    .line 184
    .line 185
    .line 186
    iput-object v5, p0, Loos;->a:Ljava/lang/Object;

    .line 187
    .line 188
    iput v1, p0, Loos;->b:I

    .line 189
    .line 190
    move-object v9, v3

    .line 191
    check-cast v9, Ljava/util/UUID;

    .line 192
    .line 193
    move-object v13, p0

    .line 194
    invoke-virtual/range {v6 .. v13}, Lykw;->a(Landroid/content/Context;Ldlr;Ljava/util/UUID;Lacxs;Lacxs;Lacxx;Lacvx;)Ljava/lang/Object;

    .line 195
    .line 196
    .line 197
    move-result-object p1

    .line 198
    if-eq p1, v0, :cond_19

    .line 199
    .line 200
    :goto_2
    new-instance p1, Lactg;

    .line 201
    .line 202
    invoke-direct {p1}, Lactg;-><init>()V

    .line 203
    .line 204
    .line 205
    throw p1
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 206
    :catchall_0
    move-exception v0

    .line 207
    move-object p1, v0

    .line 208
    :try_start_2
    nop

    .line 209
    instance-of v0, p1, Ljava/util/concurrent/CancellationException;

    .line 210
    .line 211
    if-eqz v0, :cond_6

    .line 212
    .line 213
    move-object v0, p1

    .line 214
    check-cast v0, Ljava/util/concurrent/CancellationException;

    .line 215
    .line 216
    goto :goto_3

    .line 217
    :cond_6
    move-object v0, v5

    .line 218
    :goto_3
    if-eqz v0, :cond_7

    .line 219
    .line 220
    invoke-virtual {v0}, Ljava/util/concurrent/CancellationException;->getCause()Ljava/lang/Throwable;

    .line 221
    .line 222
    .line 223
    move-result-object v0

    .line 224
    if-nez v0, :cond_8

    .line 225
    .line 226
    :cond_7
    move-object v0, p1

    .line 227
    :cond_8
    const-string v1, "AceEmbeddedSessionState"

    .line 228
    .line 229
    const-string v3, "Client-sdk connect() catch exception: "

    .line 230
    .line 231
    const-string v4, " [AceEmbeddedLifecycle]"

    .line 232
    .line 233
    invoke-static {v0, v3, v4}, La;->ce(Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 234
    .line 235
    .line 236
    move-result-object v3

    .line 237
    invoke-static {v1, v3, p1}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 238
    .line 239
    .line 240
    if-eqz v0, :cond_d

    .line 241
    .line 242
    instance-of v1, v0, Ldmn;

    .line 243
    .line 244
    if-eqz v1, :cond_9

    .line 245
    .line 246
    sget-object v0, Ldnr;->a:Ldnr;

    .line 247
    .line 248
    goto :goto_5

    .line 249
    :cond_9
    instance-of v1, v0, Ldmj;

    .line 250
    .line 251
    if-eqz v1, :cond_a

    .line 252
    .line 253
    sget-object v0, Ldnq;->a:Ldnq;

    .line 254
    .line 255
    goto :goto_5

    .line 256
    :cond_a
    instance-of v1, v0, Ldmi;

    .line 257
    .line 258
    if-eqz v1, :cond_b

    .line 259
    .line 260
    sget-object v0, Ldoc;->a:Ldoc;

    .line 261
    .line 262
    goto :goto_5

    .line 263
    :cond_b
    instance-of v1, v0, Ldmp;

    .line 264
    .line 265
    if-eqz v1, :cond_c

    .line 266
    .line 267
    sget-object v0, Ldnn;->a:Ldnn;

    .line 268
    .line 269
    goto :goto_5

    .line 270
    :cond_c
    instance-of v1, v0, Ldmo;

    .line 271
    .line 272
    if-eqz v1, :cond_d

    .line 273
    .line 274
    new-instance v1, Ldno;

    .line 275
    .line 276
    check-cast v0, Ldmo;

    .line 277
    .line 278
    iget-object v0, v0, Ldmo;->a:Ljava/lang/Exception;

    .line 279
    .line 280
    invoke-direct {v1, v0}, Ldno;-><init>(Ljava/lang/Throwable;)V

    .line 281
    .line 282
    .line 283
    goto :goto_4

    .line 284
    :cond_d
    new-instance v1, Ldnm;

    .line 285
    .line 286
    invoke-direct {v1, v0}, Ldnm;-><init>(Ljava/lang/Throwable;)V

    .line 287
    .line 288
    .line 289
    :goto_4
    move-object v0, v1

    .line 290
    :goto_5
    iget-object v1, p0, Loos;->c:Ljava/lang/Object;

    .line 291
    .line 292
    move-object v3, v1

    .line 293
    check-cast v3, Ldnk;

    .line 294
    .line 295
    invoke-virtual {v3, v0}, Ldnk;->d(Ldoe;)V

    .line 296
    .line 297
    .line 298
    instance-of v3, v0, Ldnp;

    .line 299
    .line 300
    if-nez v3, :cond_e

    .line 301
    .line 302
    instance-of v4, v0, Ldnt;

    .line 303
    .line 304
    if-eqz v4, :cond_f

    .line 305
    .line 306
    :cond_e
    new-instance v4, Ldmg;

    .line 307
    .line 308
    invoke-direct {v4, v2, v2}, Ldmg;-><init>(II)V

    .line 309
    .line 310
    .line 311
    move-object v2, v1

    .line 312
    check-cast v2, Ldnk;

    .line 313
    .line 314
    invoke-virtual {v2, v4}, Ldnk;->c(Ldmg;)V

    .line 315
    .line 316
    .line 317
    :cond_f
    instance-of v0, v0, Ldnt;

    .line 318
    .line 319
    if-nez v0, :cond_10

    .line 320
    .line 321
    if-eqz v3, :cond_11

    .line 322
    .line 323
    :cond_10
    check-cast v1, Ldnk;

    .line 324
    .line 325
    iget-object v0, v1, Ldnk;->e:Ladjd;

    .line 326
    .line 327
    :goto_6
    invoke-virtual {v0}, Ladjd;->c()Ljava/lang/Object;

    .line 328
    .line 329
    .line 330
    move-result-object v1

    .line 331
    move-object v2, v1

    .line 332
    check-cast v2, Ldnl;

    .line 333
    .line 334
    invoke-static {}, Ljava/util/UUID;->randomUUID()Ljava/util/UUID;

    .line 335
    .line 336
    .line 337
    move-result-object v3

    .line 338
    const-string v4, "randomUUID(...)"

    .line 339
    .line 340
    invoke-static {v3, v4}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 341
    .line 342
    .line 343
    const/4 v4, 0x3

    .line 344
    invoke-static {v2, v5, v5, v3, v4}, Ldnl;->a(Ldnl;Ldoe;Ldmg;Ljava/util/UUID;I)Ldnl;

    .line 345
    .line 346
    .line 347
    move-result-object v2

    .line 348
    invoke-virtual {v0, v1, v2}, Ladjd;->f(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 349
    .line 350
    .line 351
    move-result v1

    .line 352
    if-nez v1, :cond_11

    .line 353
    .line 354
    goto :goto_6

    .line 355
    :cond_11
    instance-of v0, p1, Ljava/util/concurrent/CancellationException;
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 356
    .line 357
    if-nez v0, :cond_12

    .line 358
    .line 359
    iget-object p0, p0, Loos;->c:Ljava/lang/Object;

    .line 360
    .line 361
    check-cast p0, Ldnk;

    .line 362
    .line 363
    invoke-static {p0}, Ldnk;->e(Ldnk;)V

    .line 364
    .line 365
    .line 366
    sget-object v0, Lactx;->a:Lactx;

    .line 367
    .line 368
    return-object v0

    .line 369
    :cond_12
    :try_start_3
    throw p1
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 370
    :catchall_1
    move-exception v0

    .line 371
    move-object p1, v0

    .line 372
    iget-object p0, p0, Loos;->c:Ljava/lang/Object;

    .line 373
    .line 374
    check-cast p0, Ldnk;

    .line 375
    .line 376
    invoke-static {p0}, Ldnk;->e(Ldnk;)V

    .line 377
    .line 378
    .line 379
    throw p1

    .line 380
    :cond_13
    sget-object v0, Lacwf;->a:Lacwf;

    .line 381
    .line 382
    iget v4, p0, Loos;->b:I

    .line 383
    .line 384
    if-eqz v4, :cond_15

    .line 385
    .line 386
    if-eq v4, v3, :cond_14

    .line 387
    .line 388
    iget-object v0, p0, Loos;->a:Ljava/lang/Object;

    .line 389
    .line 390
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 391
    .line 392
    .line 393
    goto :goto_8

    .line 394
    :cond_14
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 395
    .line 396
    .line 397
    goto :goto_7

    .line 398
    :cond_15
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 399
    .line 400
    .line 401
    iget-object p1, p0, Loos;->c:Ljava/lang/Object;

    .line 402
    .line 403
    iput v3, p0, Loos;->b:I

    .line 404
    .line 405
    check-cast p1, Loot;

    .line 406
    .line 407
    iget-object p1, p1, Loot;->i:Lsgf;

    .line 408
    .line 409
    const-string v4, "free_cursor_usage"

    .line 410
    .line 411
    invoke-virtual {p1, v4, p0}, Lsgf;->f(Ljava/lang/String;Lacvx;)Ljava/lang/Object;

    .line 412
    .line 413
    .line 414
    move-result-object p1

    .line 415
    if-eq p1, v0, :cond_19

    .line 416
    .line 417
    :goto_7
    iget-object v4, p0, Loos;->c:Ljava/lang/Object;

    .line 418
    .line 419
    check-cast p1, Lsft;

    .line 420
    .line 421
    iput-object p1, p0, Loos;->a:Ljava/lang/Object;

    .line 422
    .line 423
    iput v1, p0, Loos;->b:I

    .line 424
    .line 425
    check-cast v4, Loot;

    .line 426
    .line 427
    iget-object v1, v4, Loot;->i:Lsgf;

    .line 428
    .line 429
    const-string v4, "free_cursor_struggle_banner_shown"

    .line 430
    .line 431
    invoke-virtual {v1, v4, p0}, Lsgf;->f(Ljava/lang/String;Lacvx;)Ljava/lang/Object;

    .line 432
    .line 433
    .line 434
    move-result-object v1

    .line 435
    if-eq v1, v0, :cond_19

    .line 436
    .line 437
    move-object v0, p1

    .line 438
    move-object p1, v1

    .line 439
    :goto_8
    iget-object p0, p0, Loos;->c:Ljava/lang/Object;

    .line 440
    .line 441
    check-cast p0, Loot;

    .line 442
    .line 443
    iget-object v1, p0, Loot;->c:Lmph;

    .line 444
    .line 445
    check-cast p1, Lsft;

    .line 446
    .line 447
    invoke-interface {v1}, Lmph;->e()Lj$/time/Instant;

    .line 448
    .line 449
    .line 450
    move-result-object v1

    .line 451
    sget-object v4, Loou;->O:Lomh;

    .line 452
    .line 453
    invoke-interface {v4}, Lomh;->g()Ljava/lang/Object;

    .line 454
    .line 455
    .line 456
    move-result-object v4

    .line 457
    const-string v5, "getValue(...)"

    .line 458
    .line 459
    invoke-static {v4, v5}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 460
    .line 461
    .line 462
    check-cast v4, Ljava/lang/Number;

    .line 463
    .line 464
    invoke-virtual {v4}, Ljava/lang/Number;->longValue()J

    .line 465
    .line 466
    .line 467
    move-result-wide v4

    .line 468
    invoke-static {v4, v5}, Lj$/time/Duration;->ofDays(J)Lj$/time/Duration;

    .line 469
    .line 470
    .line 471
    move-result-object v4

    .line 472
    const-string v5, "ofDays(...)"

    .line 473
    .line 474
    invoke-static {v4, v5}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 475
    .line 476
    .line 477
    if-eqz v0, :cond_16

    .line 478
    .line 479
    check-cast v0, Lsft;

    .line 480
    .line 481
    invoke-virtual {v0}, Lsft;->f()Lj$/time/Instant;

    .line 482
    .line 483
    .line 484
    move-result-object v0

    .line 485
    if-eqz v0, :cond_16

    .line 486
    .line 487
    invoke-static {v0, v1}, Lj$/time/Duration;->between(Lj$/time/temporal/Temporal;Lj$/time/temporal/Temporal;)Lj$/time/Duration;

    .line 488
    .line 489
    .line 490
    move-result-object v0

    .line 491
    invoke-virtual {v0, v4}, Lj$/time/Duration;->compareTo(Lj$/time/Duration;)I

    .line 492
    .line 493
    .line 494
    move-result v0

    .line 495
    if-gez v0, :cond_16

    .line 496
    .line 497
    move v0, v3

    .line 498
    goto :goto_9

    .line 499
    :cond_16
    move v0, v2

    .line 500
    :goto_9
    if-eqz p1, :cond_17

    .line 501
    .line 502
    invoke-virtual {p1}, Lsft;->f()Lj$/time/Instant;

    .line 503
    .line 504
    .line 505
    move-result-object p1

    .line 506
    if-eqz p1, :cond_17

    .line 507
    .line 508
    invoke-static {p1, v1}, Lj$/time/Duration;->between(Lj$/time/temporal/Temporal;Lj$/time/temporal/Temporal;)Lj$/time/Duration;

    .line 509
    .line 510
    .line 511
    move-result-object p1

    .line 512
    invoke-virtual {p1, v4}, Lj$/time/Duration;->compareTo(Lj$/time/Duration;)I

    .line 513
    .line 514
    .line 515
    move-result p1

    .line 516
    if-gez p1, :cond_17

    .line 517
    .line 518
    move v2, v3

    .line 519
    :cond_17
    if-nez v0, :cond_18

    .line 520
    .line 521
    if-nez v2, :cond_18

    .line 522
    .line 523
    iget-object p1, p0, Loot;->g:Lpgl;

    .line 524
    .line 525
    iget-object p0, p0, Loot;->d:Ljava/util/concurrent/Executor;

    .line 526
    .line 527
    invoke-virtual {p1, p0}, Lpgl;->h(Ljava/util/concurrent/Executor;)V

    .line 528
    .line 529
    .line 530
    :cond_18
    sget-object v0, Lactx;->a:Lactx;

    .line 531
    .line 532
    :cond_19
    return-object v0
.end method

.method public final c(Ljava/lang/Object;Lacvx;)Lacvx;
    .locals 1

    .line 1
    iget p1, p0, Loos;->$cid:I

    .line 2
    .line 3
    if-eqz p1, :cond_1

    .line 4
    .line 5
    iget-object p0, p0, Loos;->c:Ljava/lang/Object;

    .line 6
    .line 7
    const/4 v0, 0x1

    .line 8
    if-eq p1, v0, :cond_0

    .line 9
    .line 10
    new-instance p1, Loos;

    .line 11
    .line 12
    check-cast p0, Ltdk;

    .line 13
    .line 14
    const/4 v0, 0x2

    .line 15
    invoke-direct {p1, p0, p2, v0}, Loos;-><init>(Ltdk;Lacvx;I)V

    .line 16
    .line 17
    .line 18
    goto :goto_0

    .line 19
    :cond_0
    new-instance p1, Loos;

    .line 20
    .line 21
    check-cast p0, Ldnk;

    .line 22
    .line 23
    invoke-direct {p1, p0, p2, v0}, Loos;-><init>(Ldnk;Lacvx;I)V

    .line 24
    .line 25
    .line 26
    goto :goto_0

    .line 27
    :cond_1
    iget-object p0, p0, Loos;->c:Ljava/lang/Object;

    .line 28
    .line 29
    new-instance p1, Loos;

    .line 30
    .line 31
    check-cast p0, Loot;

    .line 32
    .line 33
    const/4 v0, 0x0

    .line 34
    invoke-direct {p1, p0, p2, v0}, Loos;-><init>(Loot;Lacvx;I)V

    .line 35
    .line 36
    .line 37
    :goto_0
    return-object p1
.end method
