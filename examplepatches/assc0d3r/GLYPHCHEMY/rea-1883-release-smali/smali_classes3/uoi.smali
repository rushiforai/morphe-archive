.class public final synthetic Luoi;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lyah;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;

.field public final synthetic b:Ljava/lang/Object;

.field public final synthetic c:Ljava/lang/Object;

.field public final synthetic d:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/String;Lvfd;Lvcz;Lvfv;I)V
    .locals 0

    .line 1
    iput p5, p0, Luoi;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Luoi;->a:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Luoi;->d:Ljava/lang/Object;

    .line 9
    .line 10
    iput-object p3, p0, Luoi;->c:Ljava/lang/Object;

    .line 11
    .line 12
    iput-object p4, p0, Luoi;->b:Ljava/lang/Object;

    .line 13
    .line 14
    return-void
.end method

.method public synthetic constructor <init>(Ltxg;Ljava/lang/String;Lysr;Landroid/net/Uri;I)V
    .locals 0

    .line 15
    iput p5, p0, Luoi;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Luoi;->d:Ljava/lang/Object;

    iput-object p2, p0, Luoi;->a:Ljava/lang/Object;

    iput-object p3, p0, Luoi;->b:Ljava/lang/Object;

    iput-object p4, p0, Luoi;->c:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Lucg;Ljava/lang/String;Ljava/util/concurrent/Executor;Landroid/content/Context;I)V
    .locals 0

    .line 16
    iput p5, p0, Luoi;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Luoi;->d:Ljava/lang/Object;

    iput-object p2, p0, Luoi;->b:Ljava/lang/Object;

    iput-object p3, p0, Luoi;->a:Ljava/lang/Object;

    iput-object p4, p0, Luoi;->c:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Luom;Lukd;Lukd;Lulo;I)V
    .locals 0

    .line 17
    iput p5, p0, Luoi;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Luoi;->a:Ljava/lang/Object;

    iput-object p2, p0, Luoi;->c:Ljava/lang/Object;

    iput-object p3, p0, Luoi;->d:Ljava/lang/Object;

    iput-object p4, p0, Luoi;->b:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Luom;Lulo;Lukd;Lukd;I)V
    .locals 0

    .line 18
    iput p5, p0, Luoi;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Luoi;->a:Ljava/lang/Object;

    iput-object p2, p0, Luoi;->b:Ljava/lang/Object;

    iput-object p3, p0, Luoi;->c:Ljava/lang/Object;

    iput-object p4, p0, Luoi;->d:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Lvcz;Lycb;Lvfd;Ljava/lang/String;I)V
    .locals 0

    .line 19
    iput p5, p0, Luoi;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Luoi;->c:Ljava/lang/Object;

    iput-object p2, p0, Luoi;->b:Ljava/lang/Object;

    iput-object p3, p0, Luoi;->d:Ljava/lang/Object;

    iput-object p4, p0, Luoi;->a:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)Lycb;
    .locals 12

    .line 1
    iget v0, p0, Luoi;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_b

    .line 4
    .line 5
    const/4 v1, 0x2

    .line 6
    const/4 v2, 0x1

    .line 7
    const/4 v3, 0x0

    .line 8
    if-eq v0, v2, :cond_9

    .line 9
    .line 10
    if-eq v0, v1, :cond_8

    .line 11
    .line 12
    const/4 v1, 0x3

    .line 13
    if-eq v0, v1, :cond_6

    .line 14
    .line 15
    const/4 v1, 0x4

    .line 16
    if-eq v0, v1, :cond_3

    .line 17
    .line 18
    check-cast p1, Ljava/lang/Boolean;

    .line 19
    .line 20
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 21
    .line 22
    .line 23
    move-result p1

    .line 24
    iget-object v0, p0, Luoi;->b:Ljava/lang/Object;

    .line 25
    .line 26
    const/16 v1, 0xd

    .line 27
    .line 28
    if-eqz p1, :cond_0

    .line 29
    .line 30
    iget-object p1, p0, Luoi;->a:Ljava/lang/Object;

    .line 31
    .line 32
    iget-object p0, p0, Luoi;->d:Ljava/lang/Object;

    .line 33
    .line 34
    check-cast p0, Lucg;

    .line 35
    .line 36
    move-object v2, v0

    .line 37
    check-cast v2, Ljava/lang/String;

    .line 38
    .line 39
    invoke-virtual {p0, v2}, Lucg;->n(Ljava/lang/String;)Lycb;

    .line 40
    .line 41
    .line 42
    move-result-object p0

    .line 43
    invoke-static {p0}, Lybv;->v(Lycb;)Lybv;

    .line 44
    .line 45
    .line 46
    move-result-object p0

    .line 47
    new-instance v2, Lubq;

    .line 48
    .line 49
    invoke-direct {v2, v0, v1}, Lubq;-><init>(Ljava/lang/Object;I)V

    .line 50
    .line 51
    .line 52
    invoke-virtual {p0, v2, p1}, Lybv;->w(Lwqz;Ljava/util/concurrent/Executor;)Lybv;

    .line 53
    .line 54
    .line 55
    move-result-object p0

    .line 56
    return-object p0

    .line 57
    :cond_0
    iget-object p0, p0, Luoi;->c:Ljava/lang/Object;

    .line 58
    .line 59
    check-cast p0, Landroid/content/Context;

    .line 60
    .line 61
    invoke-static {p0}, Lvcz;->a(Landroid/content/Context;)Lvcz;

    .line 62
    .line 63
    .line 64
    move-result-object p0

    .line 65
    if-nez p0, :cond_1

    .line 66
    .line 67
    invoke-static {}, Lvcz;->d()V

    .line 68
    .line 69
    .line 70
    invoke-static {v3}, Lwcs;->bt(Z)V

    .line 71
    .line 72
    .line 73
    sget-object p0, Lybx;->a:Lycb;

    .line 74
    .line 75
    goto :goto_0

    .line 76
    :cond_1
    iget-object p1, p0, Lvcz;->c:Landroid/content/Context;

    .line 77
    .line 78
    invoke-static {p1}, Lvfd;->a(Landroid/content/Context;)Ljava/util/Map;

    .line 79
    .line 80
    .line 81
    move-result-object p1

    .line 82
    invoke-interface {p1, v0}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 83
    .line 84
    .line 85
    move-result-object p1

    .line 86
    check-cast p1, Lvfd;

    .line 87
    .line 88
    if-nez p1, :cond_2

    .line 89
    .line 90
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 91
    .line 92
    check-cast v0, Ljava/lang/String;

    .line 93
    .line 94
    const-string p1, "Config package "

    .line 95
    .line 96
    const-string v1, " does not use declarative registration. See go/phenotype-android-integration#phenotype for more information."

    .line 97
    .line 98
    invoke-static {v0, p1, v1}, La;->cf(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 99
    .line 100
    .line 101
    move-result-object p1

    .line 102
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 103
    .line 104
    .line 105
    invoke-static {p0}, Lxku;->ah(Ljava/lang/Throwable;)Lycb;

    .line 106
    .line 107
    .line 108
    move-result-object p0

    .line 109
    goto :goto_0

    .line 110
    :cond_2
    iget-object v2, p0, Lvcz;->f:Lvfx;

    .line 111
    .line 112
    iget-boolean p1, p1, Lvfd;->c:Z

    .line 113
    .line 114
    new-instance v4, Lvfu;

    .line 115
    .line 116
    move-object v5, v0

    .line 117
    check-cast v5, Ljava/lang/String;

    .line 118
    .line 119
    const-string v6, ""

    .line 120
    .line 121
    invoke-direct {v4, p0, v5, v6, p1}, Lvfu;-><init>(Lvcz;Ljava/lang/String;Ljava/lang/String;Z)V

    .line 122
    .line 123
    .line 124
    invoke-virtual {v2, v3}, Lvfx;->d(Z)Lycb;

    .line 125
    .line 126
    .line 127
    move-result-object p1

    .line 128
    invoke-static {p1}, Lybv;->v(Lycb;)Lybv;

    .line 129
    .line 130
    .line 131
    move-result-object p1

    .line 132
    new-instance v2, Lunm;

    .line 133
    .line 134
    const/16 v3, 0x9

    .line 135
    .line 136
    invoke-direct {v2, v3}, Lunm;-><init>(I)V

    .line 137
    .line 138
    .line 139
    invoke-virtual {p0}, Lvcz;->b()Lycf;

    .line 140
    .line 141
    .line 142
    move-result-object v3

    .line 143
    const-class v5, Ljava/lang/Throwable;

    .line 144
    .line 145
    invoke-virtual {p1, v5, v2, v3}, Lybv;->t(Ljava/lang/Class;Lwqz;Ljava/util/concurrent/Executor;)Lybv;

    .line 146
    .line 147
    .line 148
    move-result-object p1

    .line 149
    new-instance v2, Lubq;

    .line 150
    .line 151
    const/16 v3, 0xc

    .line 152
    .line 153
    invoke-direct {v2, v4, v3}, Lubq;-><init>(Ljava/lang/Object;I)V

    .line 154
    .line 155
    .line 156
    invoke-virtual {p0}, Lvcz;->b()Lycf;

    .line 157
    .line 158
    .line 159
    move-result-object v3

    .line 160
    invoke-virtual {p1, v2, v3}, Lybv;->w(Lwqz;Ljava/util/concurrent/Executor;)Lybv;

    .line 161
    .line 162
    .line 163
    move-result-object p1

    .line 164
    new-instance v2, Luaw;

    .line 165
    .line 166
    invoke-direct {v2, p0, v0, v4, v1}, Luaw;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 167
    .line 168
    .line 169
    invoke-virtual {p0}, Lvcz;->b()Lycf;

    .line 170
    .line 171
    .line 172
    move-result-object p0

    .line 173
    invoke-virtual {p1, v2, p0}, Lybv;->x(Lyah;Ljava/util/concurrent/Executor;)Lybv;

    .line 174
    .line 175
    .line 176
    move-result-object p0

    .line 177
    :goto_0
    invoke-static {p0}, Lybv;->v(Lycb;)Lybv;

    .line 178
    .line 179
    .line 180
    move-result-object p0

    .line 181
    return-object p0

    .line 182
    :cond_3
    check-cast p1, Ljava/lang/String;

    .line 183
    .line 184
    iget-object v0, p0, Luoi;->a:Ljava/lang/Object;

    .line 185
    .line 186
    invoke-virtual {p1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 187
    .line 188
    .line 189
    move-result p1

    .line 190
    if-nez p1, :cond_4

    .line 191
    .line 192
    sget-object p0, Lybx;->a:Lycb;

    .line 193
    .line 194
    return-object p0

    .line 195
    :cond_4
    sget-object p1, Lvfo;->a:Ladxy;

    .line 196
    .line 197
    if-eqz p1, :cond_5

    .line 198
    .line 199
    iget-object v1, p0, Luoi;->d:Ljava/lang/Object;

    .line 200
    .line 201
    check-cast v1, Lvfd;

    .line 202
    .line 203
    iget-object v1, v1, Lvfd;->a:Ljava/lang/String;

    .line 204
    .line 205
    check-cast v0, Ljava/lang/String;

    .line 206
    .line 207
    invoke-virtual {p1, v1, v0}, Ladxy;->e(Ljava/lang/String;Ljava/lang/String;)Z

    .line 208
    .line 209
    .line 210
    move-result p1

    .line 211
    if-eqz p1, :cond_5

    .line 212
    .line 213
    sget-object p0, Lybx;->a:Lycb;

    .line 214
    .line 215
    return-object p0

    .line 216
    :cond_5
    iget-object p1, p0, Luoi;->b:Ljava/lang/Object;

    .line 217
    .line 218
    iget-object p0, p0, Luoi;->c:Ljava/lang/Object;

    .line 219
    .line 220
    check-cast p0, Lvcz;

    .line 221
    .line 222
    invoke-virtual {p0}, Lvcz;->e()Lucg;

    .line 223
    .line 224
    .line 225
    move-result-object p0

    .line 226
    check-cast p1, Lvfv;

    .line 227
    .line 228
    iget-object p1, p1, Lvfv;->c:Ljava/lang/String;

    .line 229
    .line 230
    invoke-virtual {p0, p1}, Lucg;->k(Ljava/lang/String;)Lycb;

    .line 231
    .line 232
    .line 233
    move-result-object p0

    .line 234
    return-object p0

    .line 235
    :cond_6
    check-cast p1, Ljava/lang/Void;

    .line 236
    .line 237
    iget-object p1, p0, Luoi;->b:Ljava/lang/Object;

    .line 238
    .line 239
    invoke-static {p1}, Lxku;->as(Ljava/util/concurrent/Future;)Ljava/lang/Object;

    .line 240
    .line 241
    .line 242
    move-result-object p1

    .line 243
    move-object v4, p1

    .line 244
    check-cast v4, Lvfv;

    .line 245
    .line 246
    iget-object p1, v4, Lvfv;->c:Ljava/lang/String;

    .line 247
    .line 248
    invoke-virtual {p1}, Ljava/lang/String;->isEmpty()Z

    .line 249
    .line 250
    .line 251
    move-result p1

    .line 252
    if-eqz p1, :cond_7

    .line 253
    .line 254
    sget-object p0, Lybx;->a:Lycb;

    .line 255
    .line 256
    return-object p0

    .line 257
    :cond_7
    iget-object p1, p0, Luoi;->a:Ljava/lang/Object;

    .line 258
    .line 259
    iget-object v0, p0, Luoi;->d:Ljava/lang/Object;

    .line 260
    .line 261
    iget-object p0, p0, Luoi;->c:Ljava/lang/Object;

    .line 262
    .line 263
    move-object v3, p0

    .line 264
    check-cast v3, Lvcz;

    .line 265
    .line 266
    invoke-static {v3}, Lvfg;->b(Lvcz;)Lvow;

    .line 267
    .line 268
    .line 269
    move-result-object p0

    .line 270
    invoke-virtual {p0}, Lvow;->d()Lycb;

    .line 271
    .line 272
    .line 273
    move-result-object p0

    .line 274
    invoke-static {p0}, Lybv;->v(Lycb;)Lybv;

    .line 275
    .line 276
    .line 277
    move-result-object p0

    .line 278
    new-instance v1, Lubq;

    .line 279
    .line 280
    move-object v2, v0

    .line 281
    check-cast v2, Lvfd;

    .line 282
    .line 283
    iget-object v0, v2, Lvfd;->a:Ljava/lang/String;

    .line 284
    .line 285
    const/16 v5, 0xb

    .line 286
    .line 287
    invoke-direct {v1, v0, v5}, Lubq;-><init>(Ljava/lang/Object;I)V

    .line 288
    .line 289
    .line 290
    invoke-virtual {v3}, Lvcz;->b()Lycf;

    .line 291
    .line 292
    .line 293
    move-result-object v0

    .line 294
    invoke-virtual {p0, v1, v0}, Lybv;->w(Lwqz;Ljava/util/concurrent/Executor;)Lybv;

    .line 295
    .line 296
    .line 297
    move-result-object p0

    .line 298
    invoke-static {p0}, Lybv;->v(Lycb;)Lybv;

    .line 299
    .line 300
    .line 301
    move-result-object p0

    .line 302
    new-instance v0, Luoi;

    .line 303
    .line 304
    move-object v1, p1

    .line 305
    check-cast v1, Ljava/lang/String;

    .line 306
    .line 307
    const/4 v5, 0x4

    .line 308
    invoke-direct/range {v0 .. v5}, Luoi;-><init>(Ljava/lang/String;Lvfd;Lvcz;Lvfv;I)V

    .line 309
    .line 310
    .line 311
    invoke-virtual {v3}, Lvcz;->b()Lycf;

    .line 312
    .line 313
    .line 314
    move-result-object p1

    .line 315
    invoke-virtual {p0, v0, p1}, Lybv;->x(Lyah;Ljava/util/concurrent/Executor;)Lybv;

    .line 316
    .line 317
    .line 318
    move-result-object p0

    .line 319
    return-object p0

    .line 320
    :cond_8
    iget-object v0, p0, Luoi;->d:Ljava/lang/Object;

    .line 321
    .line 322
    move-object v1, v0

    .line 323
    check-cast v1, Luix;

    .line 324
    .line 325
    iget-object v1, v1, Luix;->b:Ljava/lang/String;

    .line 326
    .line 327
    iget-object v2, p0, Luoi;->c:Ljava/lang/Object;

    .line 328
    .line 329
    move-object v4, v2

    .line 330
    check-cast v4, Luix;

    .line 331
    .line 332
    iget-object v4, v4, Luix;->a:Ljava/lang/String;

    .line 333
    .line 334
    move-object v10, p1

    .line 335
    check-cast v10, Ljava/lang/Throwable;

    .line 336
    .line 337
    invoke-static {v4}, Lujr;->a(Ljava/lang/String;)Lujm;

    .line 338
    .line 339
    .line 340
    move-result-object p1

    .line 341
    const-string v4, "unpack_failed"

    .line 342
    .line 343
    new-array v3, v3, [Ljava/lang/Object;

    .line 344
    .line 345
    invoke-interface {p1, v1, v4, v3}, Lujm;->a(Ljava/lang/String;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 346
    .line 347
    .line 348
    iget-object p1, p0, Luoi;->a:Ljava/lang/Object;

    .line 349
    .line 350
    iget-object p0, p0, Luoi;->b:Ljava/lang/Object;

    .line 351
    .line 352
    new-instance v5, Luol;

    .line 353
    .line 354
    move-object v8, p0

    .line 355
    check-cast v8, Lulo;

    .line 356
    .line 357
    move-object v6, p1

    .line 358
    check-cast v6, Luom;

    .line 359
    .line 360
    move-object v9, v2

    .line 361
    check-cast v9, Lukd;

    .line 362
    .line 363
    move-object v7, v0

    .line 364
    check-cast v7, Lukd;

    .line 365
    .line 366
    const/4 v11, 0x0

    .line 367
    invoke-direct/range {v5 .. v11}, Luol;-><init>(Luom;Lukd;Lulo;Lukd;Ljava/lang/Throwable;I)V

    .line 368
    .line 369
    .line 370
    iget-object p0, v6, Luom;->e:Lucg;

    .line 371
    .line 372
    invoke-virtual {p0, v5}, Lucg;->r(Luen;)V

    .line 373
    .line 374
    .line 375
    invoke-static {v10}, Lxku;->ah(Ljava/lang/Throwable;)Lycb;

    .line 376
    .line 377
    .line 378
    move-result-object p0

    .line 379
    goto :goto_2

    .line 380
    :cond_9
    check-cast p1, Ltyb;

    .line 381
    .line 382
    iget p1, p1, Ltyb;->h:I

    .line 383
    .line 384
    iget-object v0, p0, Luoi;->d:Ljava/lang/Object;

    .line 385
    .line 386
    invoke-interface {v0}, Ltxg;->k()V

    .line 387
    .line 388
    .line 389
    iget-object v0, p0, Luoi;->c:Ljava/lang/Object;

    .line 390
    .line 391
    iget-object v4, p0, Luoi;->b:Ljava/lang/Object;

    .line 392
    .line 393
    const/4 v5, 0x5

    .line 394
    if-lt p1, v5, :cond_a

    .line 395
    .line 396
    sget p0, Lucy;->a:I

    .line 397
    .line 398
    goto :goto_1

    .line 399
    :cond_a
    sget p1, Lucy;->a:I

    .line 400
    .line 401
    :try_start_0
    check-cast v4, Lysr;

    .line 402
    .line 403
    check-cast v0, Landroid/net/Uri;

    .line 404
    .line 405
    invoke-virtual {v4, v0}, Lysr;->l(Landroid/net/Uri;)V
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_0

    .line 406
    .line 407
    .line 408
    :goto_1
    sget-object p0, Lybx;->a:Lycb;

    .line 409
    .line 410
    goto :goto_2

    .line 411
    :catch_0
    move-exception v0

    .line 412
    move-object p1, v0

    .line 413
    iget-object p0, p0, Luoi;->a:Ljava/lang/Object;

    .line 414
    .line 415
    new-array v0, v1, [Ljava/lang/Object;

    .line 416
    .line 417
    const-string v1, "DownloaderCallbackImpl"

    .line 418
    .line 419
    aput-object v1, v0, v3

    .line 420
    .line 421
    aput-object p0, v0, v2

    .line 422
    .line 423
    const-string p0, "%s: Failed to remove corrupted file %s"

    .line 424
    .line 425
    invoke-static {p1, p0, v0}, Lucy;->f(Ljava/lang/Throwable;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 426
    .line 427
    .line 428
    invoke-static {p1}, Lxku;->ah(Ljava/lang/Throwable;)Lycb;

    .line 429
    .line 430
    .line 431
    move-result-object p0

    .line 432
    goto :goto_2

    .line 433
    :cond_b
    check-cast p1, Ljava/lang/Void;

    .line 434
    .line 435
    iget-object p1, p0, Luoi;->d:Ljava/lang/Object;

    .line 436
    .line 437
    iget-object v0, p0, Luoi;->c:Ljava/lang/Object;

    .line 438
    .line 439
    iget-object v1, p0, Luoi;->b:Ljava/lang/Object;

    .line 440
    .line 441
    iget-object p0, p0, Luoi;->a:Ljava/lang/Object;

    .line 442
    .line 443
    check-cast p0, Luom;

    .line 444
    .line 445
    check-cast v1, Lulo;

    .line 446
    .line 447
    check-cast v0, Lukd;

    .line 448
    .line 449
    check-cast p1, Lukd;

    .line 450
    .line 451
    invoke-virtual {p0, v1, v0, p1}, Luom;->b(Lulo;Lukd;Lukd;)V

    .line 452
    .line 453
    .line 454
    invoke-static {v1}, Luom;->d(Lulo;)Lycb;

    .line 455
    .line 456
    .line 457
    move-result-object p0

    .line 458
    :goto_2
    return-object p0
.end method
