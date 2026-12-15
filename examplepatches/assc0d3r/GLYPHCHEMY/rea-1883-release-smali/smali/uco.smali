.class public final Luco;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Labub;


# instance fields
.field private final synthetic $cid:I

.field private final a:Labug;

.field private final b:Labug;

.field private final c:Labug;

.field private final d:Labug;

.field private final e:Labug;

.field private final f:Labug;

.field private final g:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Labug;Labug;Labug;Labug;Labug;Labug;Labug;I)V
    .locals 0

    .line 1
    iput p8, p0, Luco;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Luco;->c:Labug;

    .line 7
    .line 8
    iput-object p2, p0, Luco;->e:Labug;

    .line 9
    .line 10
    iput-object p3, p0, Luco;->d:Labug;

    .line 11
    .line 12
    iput-object p4, p0, Luco;->f:Labug;

    .line 13
    .line 14
    iput-object p5, p0, Luco;->g:Ljava/lang/Object;

    .line 15
    .line 16
    iput-object p6, p0, Luco;->a:Labug;

    .line 17
    .line 18
    iput-object p7, p0, Luco;->b:Labug;

    .line 19
    .line 20
    return-void
.end method

.method public constructor <init>(Labug;Labug;Labug;Labug;Labug;Labug;Labug;I[B)V
    .locals 0

    .line 21
    iput p8, p0, Luco;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Luco;->f:Labug;

    iput-object p2, p0, Luco;->g:Ljava/lang/Object;

    iput-object p3, p0, Luco;->c:Labug;

    iput-object p4, p0, Luco;->b:Labug;

    iput-object p5, p0, Luco;->d:Labug;

    iput-object p6, p0, Luco;->a:Labug;

    iput-object p7, p0, Luco;->e:Labug;

    return-void
.end method

.method public constructor <init>(Labug;Labug;Labug;Labug;Labug;Labug;Labug;I[C)V
    .locals 0

    .line 22
    iput p8, p0, Luco;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Luco;->f:Labug;

    iput-object p2, p0, Luco;->a:Labug;

    iput-object p3, p0, Luco;->c:Labug;

    iput-object p4, p0, Luco;->b:Labug;

    iput-object p5, p0, Luco;->g:Ljava/lang/Object;

    iput-object p6, p0, Luco;->d:Labug;

    iput-object p7, p0, Luco;->e:Labug;

    return-void
.end method

.method public constructor <init>(Lucn;Labug;Labug;Labug;Labug;Labug;Labug;I)V
    .locals 0

    .line 23
    iput p8, p0, Luco;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Luco;->g:Ljava/lang/Object;

    iput-object p2, p0, Luco;->a:Labug;

    iput-object p3, p0, Luco;->b:Labug;

    iput-object p4, p0, Luco;->c:Labug;

    iput-object p5, p0, Luco;->d:Labug;

    iput-object p6, p0, Luco;->e:Labug;

    iput-object p7, p0, Luco;->f:Labug;

    return-void
.end method


# virtual methods
.method public final synthetic get()Ljava/lang/Object;
    .locals 10

    .line 1
    iget v0, p0, Luco;->$cid:I

    .line 2
    .line 3
    const-string v1, "Cannot return null from a non-@Nullable @Provides method"

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    if-eqz v0, :cond_5

    .line 7
    .line 8
    const/4 v3, 0x1

    .line 9
    if-eq v0, v3, :cond_4

    .line 10
    .line 11
    const/4 v3, 0x2

    .line 12
    if-eq v0, v3, :cond_3

    .line 13
    .line 14
    const/4 v3, 0x3

    .line 15
    if-eq v0, v3, :cond_2

    .line 16
    .line 17
    const/4 v3, 0x4

    .line 18
    if-eq v0, v3, :cond_1

    .line 19
    .line 20
    iget-object v1, p0, Luco;->c:Labug;

    .line 21
    .line 22
    const/4 v2, 0x5

    .line 23
    if-eq v0, v2, :cond_0

    .line 24
    .line 25
    iget-object v0, p0, Luco;->a:Labug;

    .line 26
    .line 27
    iget-object v2, p0, Luco;->f:Labug;

    .line 28
    .line 29
    check-cast v2, Luwh;

    .line 30
    .line 31
    invoke-virtual {v2}, Luwh;->a()Lvet;

    .line 32
    .line 33
    .line 34
    move-result-object v3

    .line 35
    check-cast v0, Luch;

    .line 36
    .line 37
    invoke-virtual {v0}, Luch;->a()Landroid/content/Context;

    .line 38
    .line 39
    .line 40
    move-result-object v4

    .line 41
    invoke-interface {v1}, Labug;->get()Ljava/lang/Object;

    .line 42
    .line 43
    .line 44
    move-result-object v0

    .line 45
    move-object v5, v0

    .line 46
    check-cast v5, Luur;

    .line 47
    .line 48
    iget-object v0, p0, Luco;->b:Labug;

    .line 49
    .line 50
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 51
    .line 52
    .line 53
    move-result-object v0

    .line 54
    move-object v6, v0

    .line 55
    check-cast v6, Ljava/util/concurrent/Executor;

    .line 56
    .line 57
    iget-object v0, p0, Luco;->d:Labug;

    .line 58
    .line 59
    iget-object v1, p0, Luco;->g:Ljava/lang/Object;

    .line 60
    .line 61
    invoke-static {v1}, Labua;->a(Labug;)Labso;

    .line 62
    .line 63
    .line 64
    move-result-object v7

    .line 65
    check-cast v0, Lvbg;

    .line 66
    .line 67
    invoke-virtual {v0}, Lvbg;->a()Lvbf;

    .line 68
    .line 69
    .line 70
    move-result-object v8

    .line 71
    iget-object v9, p0, Luco;->e:Labug;

    .line 72
    .line 73
    new-instance v2, Lvao;

    .line 74
    .line 75
    invoke-direct/range {v2 .. v9}, Lvao;-><init>(Lvet;Landroid/content/Context;Luur;Ljava/util/concurrent/Executor;Labso;Lvbf;Lactd;)V

    .line 76
    .line 77
    .line 78
    return-object v2

    .line 79
    :cond_0
    iget-object v0, p0, Luco;->g:Ljava/lang/Object;

    .line 80
    .line 81
    iget-object v2, p0, Luco;->f:Labug;

    .line 82
    .line 83
    check-cast v2, Luwh;

    .line 84
    .line 85
    invoke-virtual {v2}, Luwh;->a()Lvet;

    .line 86
    .line 87
    .line 88
    move-result-object v3

    .line 89
    check-cast v0, Luch;

    .line 90
    .line 91
    invoke-virtual {v0}, Luch;->a()Landroid/content/Context;

    .line 92
    .line 93
    .line 94
    move-result-object v4

    .line 95
    invoke-interface {v1}, Labug;->get()Ljava/lang/Object;

    .line 96
    .line 97
    .line 98
    move-result-object v0

    .line 99
    move-object v5, v0

    .line 100
    check-cast v5, Lycf;

    .line 101
    .line 102
    iget-object v0, p0, Luco;->a:Labug;

    .line 103
    .line 104
    iget-object v1, p0, Luco;->b:Labug;

    .line 105
    .line 106
    invoke-static {v1}, Labua;->a(Labug;)Labso;

    .line 107
    .line 108
    .line 109
    move-result-object v6

    .line 110
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 111
    .line 112
    .line 113
    move-result-object v0

    .line 114
    check-cast v0, Lmph;

    .line 115
    .line 116
    iget-object v8, p0, Luco;->e:Labug;

    .line 117
    .line 118
    iget-object v7, p0, Luco;->d:Labug;

    .line 119
    .line 120
    new-instance v2, Luwq;

    .line 121
    .line 122
    invoke-direct/range {v2 .. v8}, Luwq;-><init>(Lvet;Landroid/content/Context;Lycf;Labso;Lactd;Lactd;)V

    .line 123
    .line 124
    .line 125
    return-object v2

    .line 126
    :cond_1
    iget-object v0, p0, Luco;->b:Labug;

    .line 127
    .line 128
    iget-object v3, p0, Luco;->a:Labug;

    .line 129
    .line 130
    check-cast v3, Luch;

    .line 131
    .line 132
    invoke-virtual {v3}, Luch;->a()Landroid/content/Context;

    .line 133
    .line 134
    .line 135
    move-result-object v3

    .line 136
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 137
    .line 138
    .line 139
    move-result-object v0

    .line 140
    check-cast v0, Landroid/net/Uri;

    .line 141
    .line 142
    iget-object v4, p0, Luco;->c:Labug;

    .line 143
    .line 144
    invoke-interface {v4}, Labug;->get()Ljava/lang/Object;

    .line 145
    .line 146
    .line 147
    move-result-object v4

    .line 148
    check-cast v4, Lysr;

    .line 149
    .line 150
    iget-object v4, p0, Luco;->d:Labug;

    .line 151
    .line 152
    invoke-interface {v4}, Labug;->get()Ljava/lang/Object;

    .line 153
    .line 154
    .line 155
    move-result-object v4

    .line 156
    check-cast v4, Lvki;

    .line 157
    .line 158
    iget-object v5, p0, Luco;->f:Labug;

    .line 159
    .line 160
    iget-object v6, p0, Luco;->e:Labug;

    .line 161
    .line 162
    check-cast v6, Lubn;

    .line 163
    .line 164
    invoke-virtual {v6}, Lubn;->a()Lucg;

    .line 165
    .line 166
    .line 167
    move-result-object v6

    .line 168
    invoke-interface {v5}, Labug;->get()Ljava/lang/Object;

    .line 169
    .line 170
    .line 171
    move-result-object v5

    .line 172
    check-cast v5, Lwrk;

    .line 173
    .line 174
    invoke-static {}, Lvom;->a()Lvol;

    .line 175
    .line 176
    .line 177
    move-result-object v7

    .line 178
    invoke-virtual {v7, v0}, Lvol;->e(Landroid/net/Uri;)V

    .line 179
    .line 180
    .line 181
    sget-object v0, Ltyc;->a:Ltyc;

    .line 182
    .line 183
    invoke-virtual {v7, v0}, Lvol;->d(Laayi;)V

    .line 184
    .line 185
    .line 186
    invoke-virtual {v7, v2}, Lvol;->f(Z)V

    .line 187
    .line 188
    .line 189
    iget-object p0, p0, Luco;->g:Ljava/lang/Object;

    .line 190
    .line 191
    check-cast p0, Lucn;

    .line 192
    .line 193
    iget-object v0, p0, Lucn;->a:Ljava/lang/Object;

    .line 194
    .line 195
    invoke-static {v3, v0, v4, v6, v5}, Lvki;->bq(Landroid/content/Context;Lyce;Lvki;Lucg;Lwrk;)Lvoq;

    .line 196
    .line 197
    .line 198
    move-result-object v0

    .line 199
    invoke-virtual {v7, v0}, Lvol;->b(Lvoq;)V

    .line 200
    .line 201
    .line 202
    invoke-virtual {v7}, Lvol;->a()Lvom;

    .line 203
    .line 204
    .line 205
    move-result-object v0

    .line 206
    iget-object p0, p0, Lucn;->b:Ljava/lang/Object;

    .line 207
    .line 208
    check-cast p0, Lvon;

    .line 209
    .line 210
    invoke-virtual {p0, v0}, Lvon;->a(Lvom;)Lvow;

    .line 211
    .line 212
    .line 213
    move-result-object v2

    .line 214
    if-nez v2, :cond_6

    .line 215
    .line 216
    new-instance p0, Ljava/lang/NullPointerException;

    .line 217
    .line 218
    invoke-direct {p0, v1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 219
    .line 220
    .line 221
    throw p0

    .line 222
    :cond_2
    iget-object v0, p0, Luco;->b:Labug;

    .line 223
    .line 224
    iget-object v3, p0, Luco;->a:Labug;

    .line 225
    .line 226
    check-cast v3, Luch;

    .line 227
    .line 228
    invoke-virtual {v3}, Luch;->a()Landroid/content/Context;

    .line 229
    .line 230
    .line 231
    move-result-object v3

    .line 232
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 233
    .line 234
    .line 235
    move-result-object v0

    .line 236
    check-cast v0, Landroid/net/Uri;

    .line 237
    .line 238
    iget-object v4, p0, Luco;->c:Labug;

    .line 239
    .line 240
    invoke-interface {v4}, Labug;->get()Ljava/lang/Object;

    .line 241
    .line 242
    .line 243
    move-result-object v4

    .line 244
    check-cast v4, Lysr;

    .line 245
    .line 246
    iget-object v4, p0, Luco;->d:Labug;

    .line 247
    .line 248
    invoke-interface {v4}, Labug;->get()Ljava/lang/Object;

    .line 249
    .line 250
    .line 251
    move-result-object v4

    .line 252
    check-cast v4, Lvki;

    .line 253
    .line 254
    iget-object v5, p0, Luco;->f:Labug;

    .line 255
    .line 256
    iget-object v6, p0, Luco;->e:Labug;

    .line 257
    .line 258
    check-cast v6, Lubn;

    .line 259
    .line 260
    invoke-virtual {v6}, Lubn;->a()Lucg;

    .line 261
    .line 262
    .line 263
    move-result-object v6

    .line 264
    invoke-interface {v5}, Labug;->get()Ljava/lang/Object;

    .line 265
    .line 266
    .line 267
    move-result-object v5

    .line 268
    check-cast v5, Lwrk;

    .line 269
    .line 270
    invoke-static {}, Lvom;->a()Lvol;

    .line 271
    .line 272
    .line 273
    move-result-object v7

    .line 274
    invoke-virtual {v7, v0}, Lvol;->e(Landroid/net/Uri;)V

    .line 275
    .line 276
    .line 277
    sget-object v0, Ltxv;->a:Ltxv;

    .line 278
    .line 279
    invoke-virtual {v7, v0}, Lvol;->d(Laayi;)V

    .line 280
    .line 281
    .line 282
    invoke-virtual {v7, v2}, Lvol;->f(Z)V

    .line 283
    .line 284
    .line 285
    iget-object p0, p0, Luco;->g:Ljava/lang/Object;

    .line 286
    .line 287
    check-cast p0, Lucn;

    .line 288
    .line 289
    iget-object v0, p0, Lucn;->a:Ljava/lang/Object;

    .line 290
    .line 291
    invoke-static {v3, v0, v4, v6, v5}, Lvki;->bp(Landroid/content/Context;Lyce;Lvki;Lucg;Lwrk;)Lvoq;

    .line 292
    .line 293
    .line 294
    move-result-object v0

    .line 295
    invoke-virtual {v7, v0}, Lvol;->b(Lvoq;)V

    .line 296
    .line 297
    .line 298
    invoke-virtual {v7}, Lvol;->a()Lvom;

    .line 299
    .line 300
    .line 301
    move-result-object v0

    .line 302
    iget-object p0, p0, Lucn;->b:Ljava/lang/Object;

    .line 303
    .line 304
    check-cast p0, Lvon;

    .line 305
    .line 306
    invoke-virtual {p0, v0}, Lvon;->a(Lvom;)Lvow;

    .line 307
    .line 308
    .line 309
    move-result-object v2

    .line 310
    if-nez v2, :cond_6

    .line 311
    .line 312
    new-instance p0, Ljava/lang/NullPointerException;

    .line 313
    .line 314
    invoke-direct {p0, v1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 315
    .line 316
    .line 317
    throw p0

    .line 318
    :cond_3
    iget-object v0, p0, Luco;->b:Labug;

    .line 319
    .line 320
    iget-object v3, p0, Luco;->a:Labug;

    .line 321
    .line 322
    check-cast v3, Luch;

    .line 323
    .line 324
    invoke-virtual {v3}, Luch;->a()Landroid/content/Context;

    .line 325
    .line 326
    .line 327
    move-result-object v3

    .line 328
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 329
    .line 330
    .line 331
    move-result-object v0

    .line 332
    check-cast v0, Landroid/net/Uri;

    .line 333
    .line 334
    iget-object v4, p0, Luco;->c:Labug;

    .line 335
    .line 336
    invoke-interface {v4}, Labug;->get()Ljava/lang/Object;

    .line 337
    .line 338
    .line 339
    move-result-object v4

    .line 340
    check-cast v4, Lysr;

    .line 341
    .line 342
    iget-object v4, p0, Luco;->d:Labug;

    .line 343
    .line 344
    invoke-interface {v4}, Labug;->get()Ljava/lang/Object;

    .line 345
    .line 346
    .line 347
    move-result-object v4

    .line 348
    check-cast v4, Lvki;

    .line 349
    .line 350
    iget-object v5, p0, Luco;->f:Labug;

    .line 351
    .line 352
    iget-object v6, p0, Luco;->e:Labug;

    .line 353
    .line 354
    check-cast v6, Lubn;

    .line 355
    .line 356
    invoke-virtual {v6}, Lubn;->a()Lucg;

    .line 357
    .line 358
    .line 359
    move-result-object v6

    .line 360
    invoke-interface {v5}, Labug;->get()Ljava/lang/Object;

    .line 361
    .line 362
    .line 363
    move-result-object v5

    .line 364
    check-cast v5, Lwrk;

    .line 365
    .line 366
    invoke-static {}, Lvom;->a()Lvol;

    .line 367
    .line 368
    .line 369
    move-result-object v7

    .line 370
    invoke-virtual {v7, v0}, Lvol;->e(Landroid/net/Uri;)V

    .line 371
    .line 372
    .line 373
    sget-object v0, Ltyc;->a:Ltyc;

    .line 374
    .line 375
    invoke-virtual {v7, v0}, Lvol;->d(Laayi;)V

    .line 376
    .line 377
    .line 378
    invoke-virtual {v7, v2}, Lvol;->f(Z)V

    .line 379
    .line 380
    .line 381
    iget-object p0, p0, Luco;->g:Ljava/lang/Object;

    .line 382
    .line 383
    check-cast p0, Lucn;

    .line 384
    .line 385
    iget-object v0, p0, Lucn;->a:Ljava/lang/Object;

    .line 386
    .line 387
    invoke-static {v3, v0, v4, v6, v5}, Lvki;->bq(Landroid/content/Context;Lyce;Lvki;Lucg;Lwrk;)Lvoq;

    .line 388
    .line 389
    .line 390
    move-result-object v0

    .line 391
    invoke-virtual {v7, v0}, Lvol;->b(Lvoq;)V

    .line 392
    .line 393
    .line 394
    invoke-virtual {v7}, Lvol;->a()Lvom;

    .line 395
    .line 396
    .line 397
    move-result-object v0

    .line 398
    iget-object p0, p0, Lucn;->b:Ljava/lang/Object;

    .line 399
    .line 400
    check-cast p0, Lvon;

    .line 401
    .line 402
    invoke-virtual {p0, v0}, Lvon;->a(Lvom;)Lvow;

    .line 403
    .line 404
    .line 405
    move-result-object v2

    .line 406
    if-nez v2, :cond_6

    .line 407
    .line 408
    new-instance p0, Ljava/lang/NullPointerException;

    .line 409
    .line 410
    invoke-direct {p0, v1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 411
    .line 412
    .line 413
    throw p0

    .line 414
    :cond_4
    iget-object v0, p0, Luco;->c:Labug;

    .line 415
    .line 416
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 417
    .line 418
    .line 419
    move-result-object v0

    .line 420
    move-object v1, v0

    .line 421
    check-cast v1, Luci;

    .line 422
    .line 423
    iget-object v0, p0, Luco;->e:Labug;

    .line 424
    .line 425
    iget-object v2, p0, Luco;->d:Labug;

    .line 426
    .line 427
    iget-object v3, p0, Luco;->f:Labug;

    .line 428
    .line 429
    iget-object v4, p0, Luco;->g:Ljava/lang/Object;

    .line 430
    .line 431
    invoke-static {v0}, Labua;->a(Labug;)Labso;

    .line 432
    .line 433
    .line 434
    move-result-object v0

    .line 435
    invoke-static {v2}, Labua;->a(Labug;)Labso;

    .line 436
    .line 437
    .line 438
    move-result-object v2

    .line 439
    invoke-static {v3}, Labua;->a(Labug;)Labso;

    .line 440
    .line 441
    .line 442
    move-result-object v3

    .line 443
    check-cast v4, Labuc;

    .line 444
    .line 445
    iget-object v4, v4, Labuc;->a:Ljava/lang/Object;

    .line 446
    .line 447
    move-object v5, v4

    .line 448
    check-cast v5, Llhc;

    .line 449
    .line 450
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 451
    .line 452
    .line 453
    move-result-object v4

    .line 454
    iget-object v6, v4, Lnqa;->b:Lycf;

    .line 455
    .line 456
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 457
    .line 458
    .line 459
    move-result-object v4

    .line 460
    iget-object v7, v4, Lnqa;->b:Lycf;

    .line 461
    .line 462
    iget-object v4, p0, Luco;->a:Labug;

    .line 463
    .line 464
    invoke-interface {v4}, Labug;->get()Ljava/lang/Object;

    .line 465
    .line 466
    .line 467
    move-result-object v4

    .line 468
    move-object v8, v4

    .line 469
    check-cast v8, Lluk;

    .line 470
    .line 471
    iget-object p0, p0, Luco;->b:Labug;

    .line 472
    .line 473
    invoke-static {p0}, Labua;->a(Labug;)Labso;

    .line 474
    .line 475
    .line 476
    move-result-object v9

    .line 477
    move-object v4, v3

    .line 478
    move-object v3, v2

    .line 479
    move-object v2, v0

    .line 480
    new-instance v0, Lszy;

    .line 481
    .line 482
    invoke-direct/range {v0 .. v9}, Lszy;-><init>(Luci;Labso;Labso;Labso;Llhc;Ljava/util/concurrent/Executor;Lycf;Lluk;Labso;)V

    .line 483
    .line 484
    .line 485
    move-object v2, v0

    .line 486
    goto :goto_0

    .line 487
    :cond_5
    iget-object v0, p0, Luco;->b:Labug;

    .line 488
    .line 489
    iget-object v3, p0, Luco;->a:Labug;

    .line 490
    .line 491
    check-cast v3, Luch;

    .line 492
    .line 493
    invoke-virtual {v3}, Luch;->a()Landroid/content/Context;

    .line 494
    .line 495
    .line 496
    move-result-object v3

    .line 497
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 498
    .line 499
    .line 500
    move-result-object v0

    .line 501
    check-cast v0, Landroid/net/Uri;

    .line 502
    .line 503
    iget-object v4, p0, Luco;->c:Labug;

    .line 504
    .line 505
    invoke-interface {v4}, Labug;->get()Ljava/lang/Object;

    .line 506
    .line 507
    .line 508
    move-result-object v4

    .line 509
    check-cast v4, Lysr;

    .line 510
    .line 511
    iget-object v4, p0, Luco;->d:Labug;

    .line 512
    .line 513
    invoke-interface {v4}, Labug;->get()Ljava/lang/Object;

    .line 514
    .line 515
    .line 516
    move-result-object v4

    .line 517
    check-cast v4, Lvki;

    .line 518
    .line 519
    iget-object v5, p0, Luco;->f:Labug;

    .line 520
    .line 521
    iget-object v6, p0, Luco;->e:Labug;

    .line 522
    .line 523
    check-cast v6, Lubn;

    .line 524
    .line 525
    invoke-virtual {v6}, Lubn;->a()Lucg;

    .line 526
    .line 527
    .line 528
    move-result-object v6

    .line 529
    invoke-interface {v5}, Labug;->get()Ljava/lang/Object;

    .line 530
    .line 531
    .line 532
    move-result-object v5

    .line 533
    check-cast v5, Lwrk;

    .line 534
    .line 535
    invoke-static {}, Lvom;->a()Lvol;

    .line 536
    .line 537
    .line 538
    move-result-object v7

    .line 539
    invoke-virtual {v7, v0}, Lvol;->e(Landroid/net/Uri;)V

    .line 540
    .line 541
    .line 542
    sget-object v0, Ltxv;->a:Ltxv;

    .line 543
    .line 544
    invoke-virtual {v7, v0}, Lvol;->d(Laayi;)V

    .line 545
    .line 546
    .line 547
    invoke-virtual {v7, v2}, Lvol;->f(Z)V

    .line 548
    .line 549
    .line 550
    iget-object p0, p0, Luco;->g:Ljava/lang/Object;

    .line 551
    .line 552
    check-cast p0, Lucn;

    .line 553
    .line 554
    iget-object v0, p0, Lucn;->a:Ljava/lang/Object;

    .line 555
    .line 556
    invoke-static {v3, v0, v4, v6, v5}, Lvki;->bp(Landroid/content/Context;Lyce;Lvki;Lucg;Lwrk;)Lvoq;

    .line 557
    .line 558
    .line 559
    move-result-object v0

    .line 560
    invoke-virtual {v7, v0}, Lvol;->b(Lvoq;)V

    .line 561
    .line 562
    .line 563
    invoke-virtual {v7}, Lvol;->a()Lvom;

    .line 564
    .line 565
    .line 566
    move-result-object v0

    .line 567
    iget-object p0, p0, Lucn;->b:Ljava/lang/Object;

    .line 568
    .line 569
    check-cast p0, Lvon;

    .line 570
    .line 571
    invoke-virtual {p0, v0}, Lvon;->a(Lvom;)Lvow;

    .line 572
    .line 573
    .line 574
    move-result-object v2

    .line 575
    if-eqz v2, :cond_7

    .line 576
    .line 577
    :cond_6
    :goto_0
    return-object v2

    .line 578
    :cond_7
    new-instance p0, Ljava/lang/NullPointerException;

    .line 579
    .line 580
    invoke-direct {p0, v1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 581
    .line 582
    .line 583
    throw p0
.end method
