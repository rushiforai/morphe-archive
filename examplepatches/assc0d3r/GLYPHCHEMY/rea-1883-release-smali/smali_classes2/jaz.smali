.class public final synthetic Ljaz;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/concurrent/Callable;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;

.field public final synthetic b:Ljava/lang/Object;

.field public final synthetic c:Ljava/lang/Object;

.field public final synthetic d:Ljava/lang/Object;

.field public final synthetic e:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Laalr;Lycb;Lycb;Ltan;Ltaq;I)V
    .locals 0

    .line 1
    iput p6, p0, Ljaz;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Ljaz;->e:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Ljaz;->a:Ljava/lang/Object;

    .line 9
    .line 10
    iput-object p3, p0, Ljaz;->b:Ljava/lang/Object;

    .line 11
    .line 12
    iput-object p4, p0, Ljaz;->c:Ljava/lang/Object;

    .line 13
    .line 14
    iput-object p5, p0, Ljaz;->d:Ljava/lang/Object;

    .line 15
    .line 16
    return-void
.end method

.method public synthetic constructor <init>(Lgqt;Lorm;Lorm;Lorm;Lorm;I)V
    .locals 0

    .line 17
    iput p6, p0, Ljaz;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Ljaz;->c:Ljava/lang/Object;

    iput-object p2, p0, Ljaz;->d:Ljava/lang/Object;

    iput-object p3, p0, Ljaz;->e:Ljava/lang/Object;

    iput-object p4, p0, Ljaz;->a:Ljava/lang/Object;

    iput-object p5, p0, Ljaz;->b:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Lqib;Lwyx;Lorm;Lorm;Lorm;I)V
    .locals 0

    .line 18
    iput p6, p0, Ljaz;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Ljaz;->a:Ljava/lang/Object;

    iput-object p2, p0, Ljaz;->b:Ljava/lang/Object;

    iput-object p3, p0, Ljaz;->c:Ljava/lang/Object;

    iput-object p4, p0, Ljaz;->d:Ljava/lang/Object;

    iput-object p5, p0, Ljaz;->e:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final call()Ljava/lang/Object;
    .locals 11

    .line 1
    iget v0, p0, Ljaz;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_4

    .line 4
    .line 5
    const/4 v1, 0x0

    .line 6
    const/4 v2, 0x1

    .line 7
    const/16 v3, 0x9

    .line 8
    .line 9
    const/4 v4, 0x5

    .line 10
    if-eq v0, v2, :cond_2

    .line 11
    .line 12
    iget-object v0, p0, Ljaz;->a:Ljava/lang/Object;

    .line 13
    .line 14
    invoke-static {v0}, Lxku;->as(Ljava/util/concurrent/Future;)Ljava/lang/Object;

    .line 15
    .line 16
    .line 17
    move-result-object v0

    .line 18
    check-cast v0, Lkxu;

    .line 19
    .line 20
    iget-object v2, p0, Ljaz;->b:Ljava/lang/Object;

    .line 21
    .line 22
    invoke-static {v2}, Lxku;->as(Ljava/util/concurrent/Future;)Ljava/lang/Object;

    .line 23
    .line 24
    .line 25
    move-result-object v2

    .line 26
    check-cast v2, Lkzj;

    .line 27
    .line 28
    iget-object v5, p0, Ljaz;->c:Ljava/lang/Object;

    .line 29
    .line 30
    check-cast v5, Ltan;

    .line 31
    .line 32
    iget-object v5, v5, Ltan;->d:Ltar;

    .line 33
    .line 34
    iget-boolean v6, v5, Ltar;->e:Z

    .line 35
    .line 36
    sget-object v7, Lxed;->a:Lwyx;

    .line 37
    .line 38
    if-eqz v6, :cond_0

    .line 39
    .line 40
    iget-boolean v6, v5, Ltar;->d:Z

    .line 41
    .line 42
    if-nez v6, :cond_0

    .line 43
    .line 44
    iget-object v6, p0, Ljaz;->d:Ljava/lang/Object;

    .line 45
    .line 46
    check-cast v6, Ltaq;

    .line 47
    .line 48
    iget-object v6, v6, Ltaq;->j:Lwyx;

    .line 49
    .line 50
    invoke-static {v6}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 51
    .line 52
    .line 53
    move-result-object v6

    .line 54
    new-instance v7, Lssl;

    .line 55
    .line 56
    const/16 v8, 0x14

    .line 57
    .line 58
    invoke-direct {v7, v8}, Lssl;-><init>(I)V

    .line 59
    .line 60
    .line 61
    invoke-interface {v6, v7}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    .line 62
    .line 63
    .line 64
    move-result-object v6

    .line 65
    sget-object v7, Lwwd;->a:Lj$/util/stream/Collector;

    .line 66
    .line 67
    invoke-interface {v6, v7}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 68
    .line 69
    .line 70
    move-result-object v6

    .line 71
    move-object v7, v6

    .line 72
    check-cast v7, Lwyx;

    .line 73
    .line 74
    invoke-virtual {v7}, Lwyx;->size()I

    .line 75
    .line 76
    .line 77
    move-result v6

    .line 78
    sub-int/2addr v4, v6

    .line 79
    :cond_0
    iget-object p0, p0, Ljaz;->e:Ljava/lang/Object;

    .line 80
    .line 81
    invoke-static {v7}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 82
    .line 83
    .line 84
    move-result-object v6

    .line 85
    new-instance v8, Ltcj;

    .line 86
    .line 87
    invoke-direct {v8, v1}, Ltcj;-><init>(I)V

    .line 88
    .line 89
    .line 90
    invoke-interface {v6, v8}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 91
    .line 92
    .line 93
    move-result-object v1

    .line 94
    new-instance v6, Lonv;

    .line 95
    .line 96
    invoke-direct {v6, v3}, Lonv;-><init>(I)V

    .line 97
    .line 98
    .line 99
    invoke-static {v6}, Lj$/util/stream/Collectors;->toCollection(Ljava/util/function/Supplier;)Lj$/util/stream/Collector;

    .line 100
    .line 101
    .line 102
    move-result-object v6

    .line 103
    invoke-interface {v1, v6}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 104
    .line 105
    .line 106
    move-result-object v1

    .line 107
    check-cast v1, Ljava/util/Set;

    .line 108
    .line 109
    iget-object v6, v0, Lkxu;->b:Laaxu;

    .line 110
    .line 111
    invoke-static {v6}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 112
    .line 113
    .line 114
    move-result-object v6

    .line 115
    new-instance v8, Ljam;

    .line 116
    .line 117
    const/4 v9, 0x7

    .line 118
    const/4 v10, 0x0

    .line 119
    invoke-direct {v8, p0, v5, v9, v10}, Ljam;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 120
    .line 121
    .line 122
    invoke-interface {v6, v8}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 123
    .line 124
    .line 125
    move-result-object v5

    .line 126
    iget-object v2, v2, Lkzj;->b:Laaxu;

    .line 127
    .line 128
    invoke-static {v2}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 129
    .line 130
    .line 131
    move-result-object v2

    .line 132
    new-instance v6, Lsog;

    .line 133
    .line 134
    invoke-direct {v6, p0, v3}, Lsog;-><init>(Ljava/lang/Object;I)V

    .line 135
    .line 136
    .line 137
    invoke-interface {v2, v6}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 138
    .line 139
    .line 140
    move-result-object p0

    .line 141
    invoke-static {v5, p0}, Lj$/util/stream/Stream$-CC;->concat(Lj$/util/stream/Stream;Lj$/util/stream/Stream;)Lj$/util/stream/Stream;

    .line 142
    .line 143
    .line 144
    move-result-object p0

    .line 145
    new-instance v2, Lref;

    .line 146
    .line 147
    const/16 v3, 0xf

    .line 148
    .line 149
    invoke-direct {v2, v1, v3}, Lref;-><init>(Ljava/lang/Object;I)V

    .line 150
    .line 151
    .line 152
    invoke-interface {p0, v2}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    .line 153
    .line 154
    .line 155
    move-result-object p0

    .line 156
    int-to-long v1, v4

    .line 157
    invoke-interface {p0, v1, v2}, Lj$/util/stream/Stream;->limit(J)Lj$/util/stream/Stream;

    .line 158
    .line 159
    .line 160
    move-result-object p0

    .line 161
    iget-object v0, v0, Lkxu;->b:Laaxu;

    .line 162
    .line 163
    invoke-interface {v0}, Ljava/util/List;->isEmpty()Z

    .line 164
    .line 165
    .line 166
    move-result v0

    .line 167
    if-eqz v0, :cond_1

    .line 168
    .line 169
    invoke-static {v7}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 170
    .line 171
    .line 172
    move-result-object v0

    .line 173
    invoke-static {p0, v0}, Lj$/util/stream/Stream$-CC;->concat(Lj$/util/stream/Stream;Lj$/util/stream/Stream;)Lj$/util/stream/Stream;

    .line 174
    .line 175
    .line 176
    move-result-object p0

    .line 177
    :cond_1
    sget-object v0, Lwwd;->a:Lj$/util/stream/Collector;

    .line 178
    .line 179
    invoke-interface {p0, v0}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 180
    .line 181
    .line 182
    move-result-object p0

    .line 183
    check-cast p0, Lwyx;

    .line 184
    .line 185
    return-object p0

    .line 186
    :cond_2
    invoke-static {}, Lj$/util/stream/Stream$-CC;->builder()Lj$/util/stream/Stream$Builder;

    .line 187
    .line 188
    .line 189
    move-result-object v0

    .line 190
    invoke-static {}, Lgqs;->r()Laavh;

    .line 191
    .line 192
    .line 193
    move-result-object v5

    .line 194
    sget-object v6, Lxqk;->b:Lxqk;

    .line 195
    .line 196
    iput-object v6, v5, Laavh;->c:Ljava/lang/Object;

    .line 197
    .line 198
    iget-object v6, p0, Ljaz;->c:Ljava/lang/Object;

    .line 199
    .line 200
    check-cast v6, Lgqt;

    .line 201
    .line 202
    iget-object v7, v6, Lgqt;->g:Landroid/content/res/Resources;

    .line 203
    .line 204
    const v8, 0x7f140448

    .line 205
    .line 206
    .line 207
    invoke-virtual {v7, v8}, Landroid/content/res/Resources;->getString(I)Ljava/lang/String;

    .line 208
    .line 209
    .line 210
    move-result-object v8

    .line 211
    invoke-virtual {v5, v8}, Laavh;->C(Ljava/lang/String;)V

    .line 212
    .line 213
    .line 214
    invoke-virtual {v5}, Laavh;->B()Lgqs;

    .line 215
    .line 216
    .line 217
    move-result-object v5

    .line 218
    invoke-interface {v0, v5}, Lj$/util/stream/Stream$Builder;->add(Ljava/lang/Object;)Lj$/util/stream/Stream$Builder;

    .line 219
    .line 220
    .line 221
    sget-object v5, Lgqt;->e:Lomh;

    .line 222
    .line 223
    invoke-interface {v5}, Lomh;->g()Ljava/lang/Object;

    .line 224
    .line 225
    .line 226
    move-result-object v5

    .line 227
    check-cast v5, Ljava/lang/Boolean;

    .line 228
    .line 229
    invoke-virtual {v5}, Ljava/lang/Boolean;->booleanValue()Z

    .line 230
    .line 231
    .line 232
    move-result v5

    .line 233
    if-eqz v5, :cond_3

    .line 234
    .line 235
    iget-object v5, v6, Lgqt;->h:Lrfj;

    .line 236
    .line 237
    invoke-virtual {v5}, Lrfj;->m()Z

    .line 238
    .line 239
    .line 240
    move-result v5

    .line 241
    if-eqz v5, :cond_3

    .line 242
    .line 243
    invoke-static {}, Lgqs;->r()Laavh;

    .line 244
    .line 245
    .line 246
    move-result-object v5

    .line 247
    sget-object v6, Lxqk;->p:Lxqk;

    .line 248
    .line 249
    iput-object v6, v5, Laavh;->c:Ljava/lang/Object;

    .line 250
    .line 251
    const v6, 0x7f140449

    .line 252
    .line 253
    .line 254
    invoke-virtual {v7, v6}, Landroid/content/res/Resources;->getString(I)Ljava/lang/String;

    .line 255
    .line 256
    .line 257
    move-result-object v6

    .line 258
    invoke-virtual {v5, v6}, Laavh;->C(Ljava/lang/String;)V

    .line 259
    .line 260
    .line 261
    invoke-virtual {v5}, Laavh;->B()Lgqs;

    .line 262
    .line 263
    .line 264
    move-result-object v5

    .line 265
    invoke-interface {v0, v5}, Lj$/util/stream/Stream$Builder;->add(Ljava/lang/Object;)Lj$/util/stream/Stream$Builder;

    .line 266
    .line 267
    .line 268
    :cond_3
    iget-object v5, p0, Ljaz;->b:Ljava/lang/Object;

    .line 269
    .line 270
    iget-object v6, p0, Ljaz;->a:Ljava/lang/Object;

    .line 271
    .line 272
    iget-object v7, p0, Ljaz;->e:Ljava/lang/Object;

    .line 273
    .line 274
    iget-object p0, p0, Ljaz;->d:Ljava/lang/Object;

    .line 275
    .line 276
    new-array v4, v4, [Lj$/util/stream/Stream;

    .line 277
    .line 278
    invoke-interface {v0}, Lj$/util/stream/Stream$Builder;->build()Lj$/util/stream/Stream;

    .line 279
    .line 280
    .line 281
    move-result-object v0

    .line 282
    aput-object v0, v4, v1

    .line 283
    .line 284
    sget-object v0, Lxed;->a:Lwyx;

    .line 285
    .line 286
    check-cast p0, Lorm;

    .line 287
    .line 288
    invoke-virtual {p0, v0}, Lorm;->z(Ljava/lang/Object;)Ljava/lang/Object;

    .line 289
    .line 290
    .line 291
    move-result-object p0

    .line 292
    check-cast p0, Lwyx;

    .line 293
    .line 294
    invoke-static {p0}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 295
    .line 296
    .line 297
    move-result-object p0

    .line 298
    aput-object p0, v4, v2

    .line 299
    .line 300
    check-cast v7, Lorm;

    .line 301
    .line 302
    invoke-virtual {v7, v0}, Lorm;->z(Ljava/lang/Object;)Ljava/lang/Object;

    .line 303
    .line 304
    .line 305
    move-result-object p0

    .line 306
    check-cast p0, Lwyx;

    .line 307
    .line 308
    invoke-static {p0}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 309
    .line 310
    .line 311
    move-result-object p0

    .line 312
    const/4 v1, 0x2

    .line 313
    aput-object p0, v4, v1

    .line 314
    .line 315
    check-cast v6, Lorm;

    .line 316
    .line 317
    invoke-virtual {v6, v0}, Lorm;->z(Ljava/lang/Object;)Ljava/lang/Object;

    .line 318
    .line 319
    .line 320
    move-result-object p0

    .line 321
    check-cast p0, Lwyx;

    .line 322
    .line 323
    invoke-static {p0}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 324
    .line 325
    .line 326
    move-result-object p0

    .line 327
    const/4 v1, 0x3

    .line 328
    aput-object p0, v4, v1

    .line 329
    .line 330
    check-cast v5, Lorm;

    .line 331
    .line 332
    invoke-virtual {v5, v0}, Lorm;->z(Ljava/lang/Object;)Ljava/lang/Object;

    .line 333
    .line 334
    .line 335
    move-result-object p0

    .line 336
    check-cast p0, Lwyx;

    .line 337
    .line 338
    invoke-static {p0}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 339
    .line 340
    .line 341
    move-result-object p0

    .line 342
    const/4 v0, 0x4

    .line 343
    aput-object p0, v4, v0

    .line 344
    .line 345
    invoke-static {v4}, Lj$/util/stream/Stream$-CC;->of([Ljava/lang/Object;)Lj$/util/stream/Stream;

    .line 346
    .line 347
    .line 348
    move-result-object p0

    .line 349
    invoke-static {}, Lj$/util/function/Function$-CC;->identity()Ljava/util/function/Function;

    .line 350
    .line 351
    .line 352
    move-result-object v0

    .line 353
    invoke-interface {p0, v0}, Lj$/util/stream/Stream;->flatMap(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 354
    .line 355
    .line 356
    move-result-object p0

    .line 357
    new-instance v0, Lgja;

    .line 358
    .line 359
    invoke-direct {v0, v3}, Lgja;-><init>(I)V

    .line 360
    .line 361
    .line 362
    invoke-static {v0}, Lswa;->n(Ljava/util/function/Function;)Ljava/util/function/Predicate;

    .line 363
    .line 364
    .line 365
    move-result-object v0

    .line 366
    invoke-interface {p0, v0}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    .line 367
    .line 368
    .line 369
    move-result-object p0

    .line 370
    sget-object v0, Lwwd;->a:Lj$/util/stream/Collector;

    .line 371
    .line 372
    invoke-interface {p0, v0}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 373
    .line 374
    .line 375
    move-result-object p0

    .line 376
    check-cast p0, Lwyx;

    .line 377
    .line 378
    goto :goto_0

    .line 379
    :cond_4
    sget-object v0, Ljba;->a:Lomh;

    .line 380
    .line 381
    iget-object v0, p0, Ljaz;->a:Ljava/lang/Object;

    .line 382
    .line 383
    invoke-interface {v0}, Lqib;->b()V

    .line 384
    .line 385
    .line 386
    iget-object v0, p0, Ljaz;->c:Ljava/lang/Object;

    .line 387
    .line 388
    sget-object v1, Lxed;->a:Lwyx;

    .line 389
    .line 390
    check-cast v0, Lorm;

    .line 391
    .line 392
    invoke-virtual {v0, v1}, Lorm;->z(Ljava/lang/Object;)Ljava/lang/Object;

    .line 393
    .line 394
    .line 395
    move-result-object v0

    .line 396
    check-cast v0, Lwyx;

    .line 397
    .line 398
    iget-object v2, p0, Ljaz;->d:Ljava/lang/Object;

    .line 399
    .line 400
    check-cast v2, Lorm;

    .line 401
    .line 402
    invoke-virtual {v2, v1}, Lorm;->z(Ljava/lang/Object;)Ljava/lang/Object;

    .line 403
    .line 404
    .line 405
    move-result-object v1

    .line 406
    check-cast v1, Lwyx;

    .line 407
    .line 408
    iget-object v2, p0, Ljaz;->e:Ljava/lang/Object;

    .line 409
    .line 410
    sget-object v3, Lwpr;->a:Lwpr;

    .line 411
    .line 412
    check-cast v2, Lorm;

    .line 413
    .line 414
    invoke-virtual {v2, v3}, Lorm;->z(Ljava/lang/Object;)Ljava/lang/Object;

    .line 415
    .line 416
    .line 417
    move-result-object v2

    .line 418
    check-cast v2, Lwrk;

    .line 419
    .line 420
    sget-object v3, Lnvx;->a:Lnvx;

    .line 421
    .line 422
    iget-object p0, p0, Ljaz;->b:Ljava/lang/Object;

    .line 423
    .line 424
    new-instance v3, Lnvx;

    .line 425
    .line 426
    check-cast p0, Lwyx;

    .line 427
    .line 428
    invoke-direct {v3, p0, v0, v1, v2}, Lnvx;-><init>(Lwyx;Lwyx;Lwyx;Lwrk;)V

    .line 429
    .line 430
    .line 431
    move-object p0, v3

    .line 432
    :goto_0
    return-object p0
.end method
