.class public final synthetic Luaw;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lyah;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;

.field public final synthetic b:Ljava/lang/Object;

.field public final synthetic c:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;Laaxe;Laaxe;I)V
    .locals 0

    .line 1
    iput p4, p0, Luaw;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Luaw;->c:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Luaw;->b:Ljava/lang/Object;

    .line 9
    .line 10
    iput-object p3, p0, Luaw;->a:Ljava/lang/Object;

    .line 11
    .line 12
    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Laaxe;Ljava/lang/Object;I)V
    .locals 0

    .line 13
    iput p4, p0, Luaw;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Luaw;->b:Ljava/lang/Object;

    iput-object p2, p0, Luaw;->a:Ljava/lang/Object;

    iput-object p3, p0, Luaw;->c:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I)V
    .locals 0

    .line 14
    iput p4, p0, Luaw;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Luaw;->a:Ljava/lang/Object;

    iput-object p2, p0, Luaw;->c:Ljava/lang/Object;

    iput-object p3, p0, Luaw;->b:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[B)V
    .locals 0

    .line 15
    iput p4, p0, Luaw;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Luaw;->b:Ljava/lang/Object;

    iput-object p2, p0, Luaw;->c:Ljava/lang/Object;

    iput-object p3, p0, Luaw;->a:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ludg;Ljava/util/Comparator;I)V
    .locals 0

    .line 16
    iput p4, p0, Luaw;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Luaw;->a:Ljava/lang/Object;

    iput-object p2, p0, Luaw;->b:Ljava/lang/Object;

    iput-object p3, p0, Luaw;->c:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Lubb;Ltya;Ltyb;I)V
    .locals 0

    .line 17
    iput p4, p0, Luaw;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Luaw;->c:Ljava/lang/Object;

    iput-object p2, p0, Luaw;->a:Ljava/lang/Object;

    iput-object p3, p0, Luaw;->b:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)Lycb;
    .locals 10

    .line 1
    iget v0, p0, Luaw;->$cid:I

    .line 2
    .line 3
    const/16 v1, 0x12

    .line 4
    .line 5
    const/4 v2, 0x4

    .line 6
    packed-switch v0, :pswitch_data_0

    .line 7
    .line 8
    .line 9
    check-cast p1, Leph;

    .line 10
    .line 11
    iget-object v0, p0, Luaw;->a:Ljava/lang/Object;

    .line 12
    .line 13
    iget-object v1, p0, Luaw;->c:Ljava/lang/Object;

    .line 14
    .line 15
    iget-object p0, p0, Luaw;->b:Ljava/lang/Object;

    .line 16
    .line 17
    check-cast p0, Laasx;

    .line 18
    .line 19
    invoke-virtual {p0, v1, v0}, Laasx;->c(Ljava/lang/Object;Lzxw;)Ljava/lang/Object;

    .line 20
    .line 21
    .line 22
    move-result-object p0

    .line 23
    invoke-interface {p1, p0}, Leph;->b(Ljava/lang/Object;)Lycb;

    .line 24
    .line 25
    .line 26
    move-result-object p0

    .line 27
    return-object p0

    .line 28
    :pswitch_0
    check-cast p1, Lvft;

    .line 29
    .line 30
    iget-boolean p1, p1, Lvft;->a:Z

    .line 31
    .line 32
    if-nez p1, :cond_0

    .line 33
    .line 34
    sget-object p0, Lybx;->a:Lycb;

    .line 35
    .line 36
    return-object p0

    .line 37
    :cond_0
    iget-object p1, p0, Luaw;->b:Ljava/lang/Object;

    .line 38
    .line 39
    iget-object v0, p0, Luaw;->c:Ljava/lang/Object;

    .line 40
    .line 41
    iget-object p0, p0, Luaw;->a:Ljava/lang/Object;

    .line 42
    .line 43
    check-cast p0, Lvcz;

    .line 44
    .line 45
    invoke-virtual {p0}, Lvcz;->e()Lucg;

    .line 46
    .line 47
    .line 48
    move-result-object v2

    .line 49
    check-cast v0, Ljava/lang/String;

    .line 50
    .line 51
    invoke-virtual {v2, v0}, Lucg;->n(Ljava/lang/String;)Lycb;

    .line 52
    .line 53
    .line 54
    move-result-object v0

    .line 55
    invoke-static {v0}, Lybv;->v(Lycb;)Lybv;

    .line 56
    .line 57
    .line 58
    move-result-object v0

    .line 59
    new-instance v2, Lubi;

    .line 60
    .line 61
    invoke-direct {v2, p1, v1}, Lubi;-><init>(Ljava/lang/Object;I)V

    .line 62
    .line 63
    .line 64
    invoke-virtual {p0}, Lvcz;->b()Lycf;

    .line 65
    .line 66
    .line 67
    move-result-object p0

    .line 68
    invoke-virtual {v0, v2, p0}, Lybv;->x(Lyah;Ljava/util/concurrent/Executor;)Lybv;

    .line 69
    .line 70
    .line 71
    move-result-object p0

    .line 72
    return-object p0

    .line 73
    :pswitch_1
    check-cast p1, Ljava/util/List;

    .line 74
    .line 75
    iget-object v0, p0, Luaw;->b:Ljava/lang/Object;

    .line 76
    .line 77
    move-object v6, v0

    .line 78
    check-cast v6, Lvfd;

    .line 79
    .line 80
    iget-boolean v0, v6, Lvfd;->e:Z

    .line 81
    .line 82
    const-string v1, ""

    .line 83
    .line 84
    if-nez v0, :cond_1

    .line 85
    .line 86
    invoke-static {v1}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 87
    .line 88
    .line 89
    move-result-object p1

    .line 90
    :cond_1
    new-instance v0, Lwys;

    .line 91
    .line 92
    invoke-direct {v0, v2}, Lwym;-><init>(I)V

    .line 93
    .line 94
    .line 95
    invoke-interface {p1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 96
    .line 97
    .line 98
    move-result-object p1

    .line 99
    :goto_0
    iget-object v2, p0, Luaw;->a:Ljava/lang/Object;

    .line 100
    .line 101
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 102
    .line 103
    .line 104
    move-result v3

    .line 105
    if-eqz v3, :cond_5

    .line 106
    .line 107
    iget-object v3, p0, Luaw;->c:Ljava/lang/Object;

    .line 108
    .line 109
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 110
    .line 111
    .line 112
    move-result-object v4

    .line 113
    move-object v7, v4

    .line 114
    check-cast v7, Ljava/lang/String;

    .line 115
    .line 116
    sget-object v4, Lvfo;->a:Ladxy;

    .line 117
    .line 118
    if-eqz v4, :cond_2

    .line 119
    .line 120
    move-object v5, v3

    .line 121
    check-cast v5, Ljava/lang/String;

    .line 122
    .line 123
    invoke-virtual {v4, v5, v7}, Ladxy;->e(Ljava/lang/String;Ljava/lang/String;)Z

    .line 124
    .line 125
    .line 126
    move-result v4

    .line 127
    if-nez v4, :cond_4

    .line 128
    .line 129
    :cond_2
    iget-boolean v4, v6, Lvfd;->c:Z

    .line 130
    .line 131
    new-instance v5, Lvfu;

    .line 132
    .line 133
    check-cast v3, Ljava/lang/String;

    .line 134
    .line 135
    check-cast v2, Lvcz;

    .line 136
    .line 137
    invoke-direct {v5, v2, v3, v7, v4}, Lvfu;-><init>(Lvcz;Ljava/lang/String;Ljava/lang/String;Z)V

    .line 138
    .line 139
    .line 140
    iget-boolean v3, v6, Lvfd;->d:Z

    .line 141
    .line 142
    if-eqz v3, :cond_3

    .line 143
    .line 144
    iget-object v3, v2, Lvcz;->c:Landroid/content/Context;

    .line 145
    .line 146
    iget-object v4, v6, Lvfd;->a:Ljava/lang/String;

    .line 147
    .line 148
    const-string v8, "PhenotypeStickyAccount"

    .line 149
    .line 150
    const/4 v9, 0x0

    .line 151
    invoke-virtual {v3, v8, v9}, Landroid/content/Context;->getSharedPreferences(Ljava/lang/String;I)Landroid/content/SharedPreferences;

    .line 152
    .line 153
    .line 154
    move-result-object v3

    .line 155
    invoke-interface {v3, v4, v1}, Landroid/content/SharedPreferences;->getString(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 156
    .line 157
    .line 158
    move-result-object v3

    .line 159
    goto :goto_1

    .line 160
    :cond_3
    move-object v3, v7

    .line 161
    :goto_1
    invoke-virtual {v5, v3}, Lvfu;->c(Ljava/lang/String;)Lycb;

    .line 162
    .line 163
    .line 164
    move-result-object v3

    .line 165
    invoke-static {v3}, Lybv;->v(Lycb;)Lybv;

    .line 166
    .line 167
    .line 168
    move-result-object v4

    .line 169
    invoke-static {v5}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 170
    .line 171
    .line 172
    new-instance v8, Lubi;

    .line 173
    .line 174
    const/16 v9, 0x11

    .line 175
    .line 176
    invoke-direct {v8, v5, v9}, Lubi;-><init>(Ljava/lang/Object;I)V

    .line 177
    .line 178
    .line 179
    invoke-virtual {v2}, Lvcz;->b()Lycf;

    .line 180
    .line 181
    .line 182
    move-result-object v5

    .line 183
    invoke-virtual {v4, v8, v5}, Lybv;->x(Lyah;Ljava/util/concurrent/Executor;)Lybv;

    .line 184
    .line 185
    .line 186
    move-result-object v9

    .line 187
    move-object v5, v3

    .line 188
    new-instance v3, Luoi;

    .line 189
    .line 190
    const/4 v8, 0x3

    .line 191
    move-object v4, v2

    .line 192
    invoke-direct/range {v3 .. v8}, Luoi;-><init>(Lvcz;Lycb;Lvfd;Ljava/lang/String;I)V

    .line 193
    .line 194
    .line 195
    invoke-virtual {v4}, Lvcz;->b()Lycf;

    .line 196
    .line 197
    .line 198
    move-result-object v2

    .line 199
    invoke-virtual {v9, v3, v2}, Lybv;->x(Lyah;Ljava/util/concurrent/Executor;)Lybv;

    .line 200
    .line 201
    .line 202
    move-result-object v2

    .line 203
    invoke-virtual {v0, v2}, Lwys;->h(Ljava/lang/Object;)V

    .line 204
    .line 205
    .line 206
    :cond_4
    goto :goto_0

    .line 207
    :cond_5
    invoke-virtual {v0}, Lwys;->g()Lwyx;

    .line 208
    .line 209
    .line 210
    move-result-object p0

    .line 211
    invoke-static {p0}, Lxku;->aJ(Ljava/lang/Iterable;)Laccp;

    .line 212
    .line 213
    .line 214
    move-result-object p0

    .line 215
    new-instance p1, Llai;

    .line 216
    .line 217
    const/16 v0, 0xe

    .line 218
    .line 219
    invoke-direct {p1, v0}, Llai;-><init>(I)V

    .line 220
    .line 221
    .line 222
    check-cast v2, Lvcz;

    .line 223
    .line 224
    invoke-virtual {v2}, Lvcz;->b()Lycf;

    .line 225
    .line 226
    .line 227
    move-result-object v0

    .line 228
    invoke-virtual {p0, p1, v0}, Laccp;->b(Ljava/util/concurrent/Callable;Ljava/util/concurrent/Executor;)Lycb;

    .line 229
    .line 230
    .line 231
    move-result-object p0

    .line 232
    return-object p0

    .line 233
    :pswitch_2
    check-cast p1, Luhz;

    .line 234
    .line 235
    iget-object p1, p0, Luaw;->c:Ljava/lang/Object;

    .line 236
    .line 237
    check-cast p1, Lujd;

    .line 238
    .line 239
    iget-object p1, p1, Lujd;->a:Ljava/lang/String;

    .line 240
    .line 241
    iget-object v0, p0, Luaw;->b:Ljava/lang/Object;

    .line 242
    .line 243
    iget-object p0, p0, Luaw;->a:Ljava/lang/Object;

    .line 244
    .line 245
    check-cast p0, Luin;

    .line 246
    .line 247
    check-cast v0, Lukc;

    .line 248
    .line 249
    invoke-virtual {p0, p1, v0}, Luin;->f(Ljava/lang/String;Lukc;)Lycb;

    .line 250
    .line 251
    .line 252
    move-result-object p0

    .line 253
    return-object p0

    .line 254
    :pswitch_3
    iget-object v0, p0, Luaw;->b:Ljava/lang/Object;

    .line 255
    .line 256
    check-cast p1, Ljava/lang/String;

    .line 257
    .line 258
    check-cast v0, Ltya;

    .line 259
    .line 260
    iget v0, v0, Ltya;->f:I

    .line 261
    .line 262
    invoke-static {v0}, La;->at(I)I

    .line 263
    .line 264
    .line 265
    move-result v0

    .line 266
    if-nez v0, :cond_6

    .line 267
    .line 268
    const/4 v0, 0x1

    .line 269
    :cond_6
    iget-object v1, p0, Luaw;->a:Ljava/lang/Object;

    .line 270
    .line 271
    iget-object p0, p0, Luaw;->c:Ljava/lang/Object;

    .line 272
    .line 273
    check-cast v1, Ltxn;

    .line 274
    .line 275
    iget-object v1, v1, Ltxn;->g:Ljava/lang/String;

    .line 276
    .line 277
    check-cast p0, Lubv;

    .line 278
    .line 279
    invoke-virtual {p0, v0, p1, v1}, Lubv;->j(ILjava/lang/String;Ljava/lang/String;)Lycb;

    .line 280
    .line 281
    .line 282
    move-result-object p0

    .line 283
    return-object p0

    .line 284
    :pswitch_4
    check-cast p1, Landroid/net/Uri;

    .line 285
    .line 286
    if-eqz p1, :cond_9

    .line 287
    .line 288
    iget-object v0, p0, Luaw;->b:Ljava/lang/Object;

    .line 289
    .line 290
    iget-object v1, p0, Luaw;->c:Ljava/lang/Object;

    .line 291
    .line 292
    check-cast v0, Ltyb;

    .line 293
    .line 294
    iget-boolean v0, v0, Ltyb;->e:Z

    .line 295
    .line 296
    if-eqz v0, :cond_7

    .line 297
    .line 298
    check-cast v1, Lubv;

    .line 299
    .line 300
    iget-object p0, v1, Lubv;->d:Ljava/lang/Object;

    .line 301
    .line 302
    check-cast p0, Lysr;

    .line 303
    .line 304
    invoke-virtual {p0, p1}, Lysr;->n(Landroid/net/Uri;)Z

    .line 305
    .line 306
    .line 307
    move-result p0

    .line 308
    if-nez p0, :cond_8

    .line 309
    .line 310
    invoke-static {}, Ltxe;->a()Ltxc;

    .line 311
    .line 312
    .line 313
    move-result-object p0

    .line 314
    sget-object p1, Ltxd;->A:Ltxd;

    .line 315
    .line 316
    iput-object p1, p0, Ltxc;->a:Ltxd;

    .line 317
    .line 318
    invoke-virtual {p0}, Ltxc;->a()Ltxe;

    .line 319
    .line 320
    .line 321
    move-result-object p0

    .line 322
    throw p0

    .line 323
    :cond_7
    iget-object p0, p0, Luaw;->a:Ljava/lang/Object;

    .line 324
    .line 325
    check-cast v1, Lubv;

    .line 326
    .line 327
    iget-object v0, v1, Lubv;->d:Ljava/lang/Object;

    .line 328
    .line 329
    check-cast p0, Ltxn;

    .line 330
    .line 331
    iget-object v1, p0, Ltxn;->g:Ljava/lang/String;

    .line 332
    .line 333
    check-cast v0, Lysr;

    .line 334
    .line 335
    invoke-static {v0, p0, p1, v1}, Lucs;->d(Lysr;Ltxn;Landroid/net/Uri;Ljava/lang/String;)V

    .line 336
    .line 337
    .line 338
    :cond_8
    sget-object p0, Lybx;->a:Lycb;

    .line 339
    .line 340
    return-object p0

    .line 341
    :cond_9
    invoke-static {}, Ltxe;->a()Ltxc;

    .line 342
    .line 343
    .line 344
    move-result-object p0

    .line 345
    sget-object p1, Ltxd;->A:Ltxd;

    .line 346
    .line 347
    iput-object p1, p0, Ltxc;->a:Ltxd;

    .line 348
    .line 349
    invoke-virtual {p0}, Ltxc;->a()Ltxe;

    .line 350
    .line 351
    .line 352
    move-result-object p0

    .line 353
    throw p0

    .line 354
    :pswitch_5
    check-cast p1, Ljava/lang/Void;

    .line 355
    .line 356
    iget-object v1, p0, Luaw;->b:Ljava/lang/Object;

    .line 357
    .line 358
    move-object p1, v1

    .line 359
    check-cast p1, Lubv;

    .line 360
    .line 361
    iget-object v0, p1, Lubv;->b:Ljava/lang/Object;

    .line 362
    .line 363
    iget-object v3, p0, Luaw;->a:Ljava/lang/Object;

    .line 364
    .line 365
    move-object v2, v3

    .line 366
    check-cast v2, Ltya;

    .line 367
    .line 368
    invoke-interface {v0, v2}, Lubx;->e(Ltya;)Lycb;

    .line 369
    .line 370
    .line 371
    move-result-object v6

    .line 372
    iget-object v2, p0, Luaw;->c:Ljava/lang/Object;

    .line 373
    .line 374
    new-instance v0, Lqbl;

    .line 375
    .line 376
    const/16 v4, 0x11

    .line 377
    .line 378
    const/4 v5, 0x0

    .line 379
    invoke-direct/range {v0 .. v5}, Lqbl;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[C)V

    .line 380
    .line 381
    .line 382
    iget-object p0, p1, Lubv;->i:Ljava/lang/Object;

    .line 383
    .line 384
    invoke-static {v6, v0, p0}, Lwcs;->I(Lycb;Lyah;Ljava/util/concurrent/Executor;)Lycb;

    .line 385
    .line 386
    .line 387
    move-result-object p0

    .line 388
    return-object p0

    .line 389
    :pswitch_6
    check-cast p1, Ltyb;

    .line 390
    .line 391
    iget v0, p1, Ltyb;->d:I

    .line 392
    .line 393
    invoke-static {v0}, Ltxw;->b(I)Ltxw;

    .line 394
    .line 395
    .line 396
    move-result-object v0

    .line 397
    if-nez v0, :cond_a

    .line 398
    .line 399
    sget-object v0, Ltxw;->a:Ltxw;

    .line 400
    .line 401
    :cond_a
    sget-object v2, Ltxw;->e:Ltxw;

    .line 402
    .line 403
    if-eq v0, v2, :cond_b

    .line 404
    .line 405
    sget-object p0, Lybx;->a:Lycb;

    .line 406
    .line 407
    return-object p0

    .line 408
    :cond_b
    iget-object v0, p0, Luaw;->a:Ljava/lang/Object;

    .line 409
    .line 410
    iget-object v2, p0, Luaw;->b:Ljava/lang/Object;

    .line 411
    .line 412
    iget-object p0, p0, Luaw;->c:Ljava/lang/Object;

    .line 413
    .line 414
    move-object v3, p0

    .line 415
    check-cast v3, Lubv;

    .line 416
    .line 417
    move-object v4, v2

    .line 418
    check-cast v4, Ltya;

    .line 419
    .line 420
    invoke-virtual {v3, v4}, Lubv;->d(Ltya;)Lycb;

    .line 421
    .line 422
    .line 423
    move-result-object v4

    .line 424
    invoke-static {v4}, Luds;->d(Lycb;)Luds;

    .line 425
    .line 426
    .line 427
    move-result-object v4

    .line 428
    new-instance v5, Luaw;

    .line 429
    .line 430
    check-cast v0, Laaxe;

    .line 431
    .line 432
    const/16 v6, 0x9

    .line 433
    .line 434
    invoke-direct {v5, p0, p1, v0, v6}, Luaw;-><init>(Ljava/lang/Object;Laaxe;Laaxe;I)V

    .line 435
    .line 436
    .line 437
    iget-object p0, v3, Lubv;->i:Ljava/lang/Object;

    .line 438
    .line 439
    invoke-virtual {v4, v5, p0}, Luds;->g(Lyah;Ljava/util/concurrent/Executor;)Luds;

    .line 440
    .line 441
    .line 442
    move-result-object v0

    .line 443
    new-instance v4, Lqbl;

    .line 444
    .line 445
    check-cast v2, Laaxe;

    .line 446
    .line 447
    invoke-direct {v4, v3, p1, v2, v1}, Lqbl;-><init>(Lubv;Laaxe;Laaxe;I)V

    .line 448
    .line 449
    .line 450
    const-class p1, Ltxe;

    .line 451
    .line 452
    invoke-virtual {v0, p1, v4, p0}, Luds;->c(Ljava/lang/Class;Lyah;Ljava/util/concurrent/Executor;)Luds;

    .line 453
    .line 454
    .line 455
    move-result-object p0

    .line 456
    return-object p0

    .line 457
    :pswitch_7
    check-cast p1, Ltxq;

    .line 458
    .line 459
    if-nez p1, :cond_c

    .line 460
    .line 461
    sget-object p0, Luat;->a:Luat;

    .line 462
    .line 463
    new-instance p1, Lybx;

    .line 464
    .line 465
    invoke-direct {p1, p0}, Lybx;-><init>(Ljava/lang/Object;)V

    .line 466
    .line 467
    .line 468
    move-object p0, p1

    .line 469
    return-object p0

    .line 470
    :cond_c
    iget-object v0, p0, Luaw;->c:Ljava/lang/Object;

    .line 471
    .line 472
    iget-object v1, p0, Luaw;->a:Ljava/lang/Object;

    .line 473
    .line 474
    iget-object p0, p0, Luaw;->b:Ljava/lang/Object;

    .line 475
    .line 476
    new-instance v2, Lvki;

    .line 477
    .line 478
    invoke-direct {v2}, Ljava/lang/Object;-><init>()V

    .line 479
    .line 480
    .line 481
    check-cast p0, Lubk;

    .line 482
    .line 483
    iget-object p0, p0, Lubk;->m:Lubv;

    .line 484
    .line 485
    check-cast v1, Ltxx;

    .line 486
    .line 487
    invoke-virtual {p0, v1, p1, v0, v2}, Lubv;->K(Ltxx;Ltxq;Lyah;Lvki;)Lycb;

    .line 488
    .line 489
    .line 490
    move-result-object p0

    .line 491
    return-object p0

    .line 492
    :pswitch_8
    iget-object v0, p0, Luaw;->c:Ljava/lang/Object;

    .line 493
    .line 494
    move-object v1, v0

    .line 495
    check-cast v1, Lubb;

    .line 496
    .line 497
    iget-object v2, v1, Lubb;->b:Lubo;

    .line 498
    .line 499
    check-cast p1, Ludg;

    .line 500
    .line 501
    iget-object v3, p0, Luaw;->b:Ljava/lang/Object;

    .line 502
    .line 503
    iget-object p0, p0, Luaw;->a:Ljava/lang/Object;

    .line 504
    .line 505
    check-cast p0, Ltya;

    .line 506
    .line 507
    check-cast v3, Ltyb;

    .line 508
    .line 509
    invoke-virtual {v2, p0, v3}, Lubo;->h(Ltya;Ltyb;)Lycb;

    .line 510
    .line 511
    .line 512
    move-result-object p0

    .line 513
    invoke-virtual {v1, p0}, Lubb;->b(Lycb;)Lycb;

    .line 514
    .line 515
    .line 516
    move-result-object p0

    .line 517
    new-instance v2, Luav;

    .line 518
    .line 519
    const/16 v3, 0x13

    .line 520
    .line 521
    invoke-direct {v2, v0, p1, v3}, Luav;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 522
    .line 523
    .line 524
    iget-object p1, v1, Lubb;->c:Ljava/util/concurrent/Executor;

    .line 525
    .line 526
    invoke-static {p0, v2, p1}, Lwcs;->I(Lycb;Lyah;Ljava/util/concurrent/Executor;)Lycb;

    .line 527
    .line 528
    .line 529
    move-result-object p0

    .line 530
    return-object p0

    .line 531
    :pswitch_9
    iget-object v0, p0, Luaw;->a:Ljava/lang/Object;

    .line 532
    .line 533
    check-cast v0, Lubb;

    .line 534
    .line 535
    iget-object v0, v0, Lubb;->d:Ltxg;

    .line 536
    .line 537
    check-cast p1, Ludg;

    .line 538
    .line 539
    invoke-interface {v0}, Ltxg;->r()V

    .line 540
    .line 541
    .line 542
    iget-object v0, p0, Luaw;->b:Ljava/lang/Object;

    .line 543
    .line 544
    invoke-static {}, Lucy;->i()Z

    .line 545
    .line 546
    .line 547
    move-result v1

    .line 548
    if-eqz v1, :cond_d

    .line 549
    .line 550
    iget-object p0, p0, Luaw;->c:Ljava/lang/Object;

    .line 551
    .line 552
    move-object v1, v0

    .line 553
    check-cast v1, Ludg;

    .line 554
    .line 555
    invoke-static {v1, p1, p0}, Ludg;->d(Ludg;Ludg;Ljava/util/Comparator;)V

    .line 556
    .line 557
    .line 558
    :cond_d
    check-cast v0, Ludg;

    .line 559
    .line 560
    iget-boolean p0, v0, Ludg;->a:Z

    .line 561
    .line 562
    if-eqz p0, :cond_e

    .line 563
    .line 564
    invoke-virtual {v0}, Ludg;->a()Ljava/lang/Object;

    .line 565
    .line 566
    .line 567
    move-result-object p0

    .line 568
    check-cast p0, Ljava/util/List;

    .line 569
    .line 570
    invoke-static {p0}, Lwcs;->bA(Ljava/lang/Object;)V

    .line 571
    .line 572
    .line 573
    invoke-static {p0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 574
    .line 575
    .line 576
    move-result-object p0

    .line 577
    return-object p0

    .line 578
    :cond_e
    invoke-virtual {v0}, Ludg;->b()Ljava/lang/Object;

    .line 579
    .line 580
    .line 581
    move-result-object p0

    .line 582
    invoke-static {p0}, Lwcs;->bA(Ljava/lang/Object;)V

    .line 583
    .line 584
    .line 585
    check-cast p0, Ljava/lang/Throwable;

    .line 586
    .line 587
    invoke-static {p0}, Lxku;->ah(Ljava/lang/Throwable;)Lycb;

    .line 588
    .line 589
    .line 590
    move-result-object p0

    .line 591
    goto :goto_2

    .line 592
    :pswitch_a
    iget-object v0, p0, Luaw;->c:Ljava/lang/Object;

    .line 593
    .line 594
    check-cast v0, Lubb;

    .line 595
    .line 596
    iget-object v1, v0, Lubb;->b:Lubo;

    .line 597
    .line 598
    check-cast p1, Ljava/lang/Boolean;

    .line 599
    .line 600
    iget-object v3, p0, Luaw;->b:Ljava/lang/Object;

    .line 601
    .line 602
    iget-object p0, p0, Luaw;->a:Ljava/lang/Object;

    .line 603
    .line 604
    check-cast p0, Ltya;

    .line 605
    .line 606
    check-cast v3, Ltyb;

    .line 607
    .line 608
    invoke-virtual {v1, p0, v3}, Lubo;->h(Ltya;Ltyb;)Lycb;

    .line 609
    .line 610
    .line 611
    move-result-object p0

    .line 612
    new-instance v1, Luam;

    .line 613
    .line 614
    invoke-direct {v1, p1, v2}, Luam;-><init>(Ljava/lang/Object;I)V

    .line 615
    .line 616
    .line 617
    iget-object p1, v0, Lubb;->c:Ljava/util/concurrent/Executor;

    .line 618
    .line 619
    invoke-static {p0, v1, p1}, Lwcs;->H(Lycb;Lwqz;Ljava/util/concurrent/Executor;)Lycb;

    .line 620
    .line 621
    .line 622
    move-result-object p0

    .line 623
    goto :goto_2

    .line 624
    :pswitch_b
    iget-object v0, p0, Luaw;->c:Ljava/lang/Object;

    .line 625
    .line 626
    move-object v1, v0

    .line 627
    check-cast v1, Luay;

    .line 628
    .line 629
    iget-object v2, v1, Luay;->a:Lubm;

    .line 630
    .line 631
    check-cast p1, Ludg;

    .line 632
    .line 633
    iget-object v3, p0, Luaw;->a:Ljava/lang/Object;

    .line 634
    .line 635
    iget-object p0, p0, Luaw;->b:Ljava/lang/Object;

    .line 636
    .line 637
    check-cast p0, Ltxx;

    .line 638
    .line 639
    check-cast v3, Ltxq;

    .line 640
    .line 641
    invoke-virtual {v2, p0, v3}, Lubm;->l(Ltxx;Ltxq;)Lycb;

    .line 642
    .line 643
    .line 644
    move-result-object p0

    .line 645
    invoke-virtual {v1, p0}, Luay;->n(Lycb;)Lycb;

    .line 646
    .line 647
    .line 648
    move-result-object p0

    .line 649
    new-instance v2, Luav;

    .line 650
    .line 651
    const/16 v3, 0x8

    .line 652
    .line 653
    invoke-direct {v2, v0, p1, v3}, Luav;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 654
    .line 655
    .line 656
    iget-object p1, v1, Luay;->b:Ljava/util/concurrent/Executor;

    .line 657
    .line 658
    invoke-static {p0, v2, p1}, Lwcs;->I(Lycb;Lyah;Ljava/util/concurrent/Executor;)Lycb;

    .line 659
    .line 660
    .line 661
    move-result-object p0

    .line 662
    goto :goto_2

    .line 663
    :pswitch_c
    check-cast p1, Ltxq;

    .line 664
    .line 665
    if-nez p1, :cond_f

    .line 666
    .line 667
    sget-object p0, Luat;->a:Luat;

    .line 668
    .line 669
    invoke-static {p0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 670
    .line 671
    .line 672
    move-result-object p0

    .line 673
    goto :goto_2

    .line 674
    :cond_f
    iget-object v0, p0, Luaw;->c:Ljava/lang/Object;

    .line 675
    .line 676
    iget-object v1, p0, Luaw;->a:Ljava/lang/Object;

    .line 677
    .line 678
    iget-object p0, p0, Luaw;->b:Ljava/lang/Object;

    .line 679
    .line 680
    new-instance v2, Lvki;

    .line 681
    .line 682
    invoke-direct {v2}, Ljava/lang/Object;-><init>()V

    .line 683
    .line 684
    .line 685
    check-cast p0, Lubv;

    .line 686
    .line 687
    check-cast v1, Ltxx;

    .line 688
    .line 689
    invoke-virtual {p0, v1, p1, v0, v2}, Lubv;->K(Ltxx;Ltxq;Lyah;Lvki;)Lycb;

    .line 690
    .line 691
    .line 692
    move-result-object p0

    .line 693
    goto :goto_2

    .line 694
    :pswitch_d
    check-cast p1, Ludg;

    .line 695
    .line 696
    iget-object v0, p0, Luaw;->c:Ljava/lang/Object;

    .line 697
    .line 698
    iget-object v1, p0, Luaw;->b:Ljava/lang/Object;

    .line 699
    .line 700
    iget-object p0, p0, Luaw;->a:Ljava/lang/Object;

    .line 701
    .line 702
    check-cast p0, Luay;

    .line 703
    .line 704
    check-cast v1, Ludg;

    .line 705
    .line 706
    invoke-virtual {p0, v1, p1, v0}, Luay;->p(Ludg;Ludg;Ljava/util/Comparator;)Lycb;

    .line 707
    .line 708
    .line 709
    move-result-object p0

    .line 710
    :goto_2
    return-object p0

    .line 711
    :pswitch_data_0
    .packed-switch 0x0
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
