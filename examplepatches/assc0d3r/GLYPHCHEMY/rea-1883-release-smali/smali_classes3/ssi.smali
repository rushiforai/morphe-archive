.class public final synthetic Lssi;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/concurrent/Callable;


# instance fields
.field public final synthetic a:Lssm;

.field public final synthetic b:Lycb;

.field public final synthetic c:Lssh;

.field public final synthetic d:Lssd;


# direct methods
.method public synthetic constructor <init>(Lssm;Lycb;Lssh;Lssd;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lssi;->a:Lssm;

    .line 5
    .line 6
    iput-object p2, p0, Lssi;->b:Lycb;

    .line 7
    .line 8
    iput-object p3, p0, Lssi;->c:Lssh;

    .line 9
    .line 10
    iput-object p4, p0, Lssi;->d:Lssd;

    .line 11
    .line 12
    return-void
.end method


# virtual methods
.method public final call()Ljava/lang/Object;
    .locals 14

    .line 1
    iget-object v0, p0, Lssi;->b:Lycb;

    .line 2
    .line 3
    invoke-static {v0}, Lxku;->as(Ljava/util/concurrent/Future;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Letv;

    .line 8
    .line 9
    iget-object v1, v0, Letv;->g:Laaxu;

    .line 10
    .line 11
    sget-object v2, Ladog;->a:Ladog;

    .line 12
    .line 13
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 14
    .line 15
    .line 16
    move-result-object v2

    .line 17
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    .line 18
    .line 19
    .line 20
    move-result-object v3

    .line 21
    iget v4, v0, Letv;->b:I

    .line 22
    .line 23
    const/4 v5, 0x4

    .line 24
    and-int/2addr v4, v5

    .line 25
    iget-object v6, p0, Lssi;->c:Lssh;

    .line 26
    .line 27
    iget-object v7, p0, Lssi;->a:Lssm;

    .line 28
    .line 29
    const/4 v8, 0x1

    .line 30
    if-eqz v4, :cond_7

    .line 31
    .line 32
    iget-object v4, v0, Letv;->h:Leto;

    .line 33
    .line 34
    if-nez v4, :cond_0

    .line 35
    .line 36
    sget-object v4, Leto;->b:Leto;

    .line 37
    .line 38
    :cond_0
    iget-object v9, v4, Leto;->d:Laaxu;

    .line 39
    .line 40
    invoke-static {v9}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 41
    .line 42
    .line 43
    move-result-object v10

    .line 44
    new-instance v11, Lssl;

    .line 45
    .line 46
    const/4 v12, 0x0

    .line 47
    invoke-direct {v11, v12}, Lssl;-><init>(I)V

    .line 48
    .line 49
    .line 50
    invoke-interface {v10, v11}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    .line 51
    .line 52
    .line 53
    move-result-object v10

    .line 54
    new-instance v11, Lsqm;

    .line 55
    .line 56
    invoke-direct {v11, v5}, Lsqm;-><init>(I)V

    .line 57
    .line 58
    .line 59
    invoke-interface {v10, v11}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 60
    .line 61
    .line 62
    move-result-object v10

    .line 63
    sget-object v11, Lwwd;->a:Lj$/util/stream/Collector;

    .line 64
    .line 65
    invoke-interface {v10, v11}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 66
    .line 67
    .line 68
    move-result-object v10

    .line 69
    check-cast v10, Ljava/lang/Iterable;

    .line 70
    .line 71
    invoke-virtual {v2}, Laawz;->O()V

    .line 72
    .line 73
    .line 74
    iget-object v11, v2, Laawz;->b:Laaxe;

    .line 75
    .line 76
    check-cast v11, Ladog;

    .line 77
    .line 78
    iget-object v12, v11, Ladog;->c:Laaxu;

    .line 79
    .line 80
    invoke-interface {v12}, Laaxu;->c()Z

    .line 81
    .line 82
    .line 83
    move-result v13

    .line 84
    if-nez v13, :cond_1

    .line 85
    .line 86
    invoke-static {v12}, Laaxe;->E(Laaxu;)Laaxu;

    .line 87
    .line 88
    .line 89
    move-result-object v12

    .line 90
    iput-object v12, v11, Ladog;->c:Laaxu;

    .line 91
    .line 92
    :cond_1
    iget-object v11, v11, Ladog;->c:Laaxu;

    .line 93
    .line 94
    invoke-static {v10, v11}, Laavo;->C(Ljava/lang/Iterable;Ljava/util/List;)V

    .line 95
    .line 96
    .line 97
    new-instance v10, Laaxn;

    .line 98
    .line 99
    iget-object v11, v4, Leto;->i:Laaxl;

    .line 100
    .line 101
    sget-object v12, Leto;->a:Laaxm;

    .line 102
    .line 103
    invoke-direct {v10, v11, v12}, Laaxn;-><init>(Laaxl;Laaxm;)V

    .line 104
    .line 105
    .line 106
    invoke-virtual {v2}, Laawz;->O()V

    .line 107
    .line 108
    .line 109
    iget-object v11, v2, Laawz;->b:Laaxe;

    .line 110
    .line 111
    check-cast v11, Ladog;

    .line 112
    .line 113
    iget-object v12, v11, Ladog;->h:Laaxl;

    .line 114
    .line 115
    invoke-interface {v12}, Laaxl;->c()Z

    .line 116
    .line 117
    .line 118
    move-result v13

    .line 119
    if-nez v13, :cond_2

    .line 120
    .line 121
    invoke-static {v12}, Laaxe;->C(Laaxl;)Laaxl;

    .line 122
    .line 123
    .line 124
    move-result-object v12

    .line 125
    iput-object v12, v11, Ladog;->h:Laaxl;

    .line 126
    .line 127
    :cond_2
    invoke-interface {v10}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 128
    .line 129
    .line 130
    move-result-object v10

    .line 131
    :goto_0
    invoke-interface {v10}, Ljava/util/Iterator;->hasNext()Z

    .line 132
    .line 133
    .line 134
    move-result v12

    .line 135
    if-eqz v12, :cond_3

    .line 136
    .line 137
    invoke-interface {v10}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 138
    .line 139
    .line 140
    move-result-object v12

    .line 141
    check-cast v12, Letq;

    .line 142
    .line 143
    iget-object v13, v11, Ladog;->h:Laaxl;

    .line 144
    .line 145
    iget v12, v12, Letq;->p:I

    .line 146
    .line 147
    invoke-interface {v13, v12}, Laaxl;->g(I)V

    .line 148
    .line 149
    .line 150
    goto :goto_0

    .line 151
    :cond_3
    iget-object v10, v6, Lssh;->d:Lj$/util/Optional;

    .line 152
    .line 153
    invoke-virtual {v10}, Lj$/util/Optional;->isPresent()Z

    .line 154
    .line 155
    .line 156
    move-result v11

    .line 157
    if-eqz v11, :cond_4

    .line 158
    .line 159
    iget v11, v4, Leto;->e:I

    .line 160
    .line 161
    invoke-virtual {v2}, Laawz;->O()V

    .line 162
    .line 163
    .line 164
    iget-object v12, v2, Laawz;->b:Laaxe;

    .line 165
    .line 166
    check-cast v12, Ladog;

    .line 167
    .line 168
    iget v13, v12, Ladog;->b:I

    .line 169
    .line 170
    or-int/2addr v13, v5

    .line 171
    iput v13, v12, Ladog;->b:I

    .line 172
    .line 173
    iput v11, v12, Ladog;->d:I

    .line 174
    .line 175
    invoke-virtual {v10}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 176
    .line 177
    .line 178
    move-result-object v5

    .line 179
    check-cast v5, Lssg;

    .line 180
    .line 181
    iget v5, v5, Lssg;->d:I

    .line 182
    .line 183
    invoke-virtual {v2}, Laawz;->O()V

    .line 184
    .line 185
    .line 186
    iget-object v11, v2, Laawz;->b:Laaxe;

    .line 187
    .line 188
    check-cast v11, Ladog;

    .line 189
    .line 190
    iget v12, v11, Ladog;->b:I

    .line 191
    .line 192
    or-int/lit8 v12, v12, 0x8

    .line 193
    .line 194
    iput v12, v11, Ladog;->b:I

    .line 195
    .line 196
    iput v5, v11, Ladog;->e:I

    .line 197
    .line 198
    invoke-virtual {v10}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 199
    .line 200
    .line 201
    move-result-object v5

    .line 202
    check-cast v5, Lssg;

    .line 203
    .line 204
    iget v5, v5, Lssg;->e:I

    .line 205
    .line 206
    invoke-virtual {v2}, Laawz;->O()V

    .line 207
    .line 208
    .line 209
    iget-object v11, v2, Laawz;->b:Laaxe;

    .line 210
    .line 211
    check-cast v11, Ladog;

    .line 212
    .line 213
    iget v12, v11, Ladog;->b:I

    .line 214
    .line 215
    or-int/lit8 v12, v12, 0x10

    .line 216
    .line 217
    iput v12, v11, Ladog;->b:I

    .line 218
    .line 219
    iput v5, v11, Ladog;->f:I

    .line 220
    .line 221
    invoke-virtual {v10}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 222
    .line 223
    .line 224
    move-result-object v5

    .line 225
    check-cast v5, Lssg;

    .line 226
    .line 227
    iget v5, v5, Lssg;->f:I

    .line 228
    .line 229
    add-int/2addr v5, v8

    .line 230
    invoke-virtual {v2}, Laawz;->O()V

    .line 231
    .line 232
    .line 233
    iget-object v10, v2, Laawz;->b:Laaxe;

    .line 234
    .line 235
    check-cast v10, Ladog;

    .line 236
    .line 237
    iget v11, v10, Ladog;->b:I

    .line 238
    .line 239
    or-int/lit8 v11, v11, 0x20

    .line 240
    .line 241
    iput v11, v10, Ladog;->b:I

    .line 242
    .line 243
    iput v5, v10, Ladog;->g:I

    .line 244
    .line 245
    :cond_4
    invoke-static {v9}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 246
    .line 247
    .line 248
    move-result-object v5

    .line 249
    new-instance v10, Lssl;

    .line 250
    .line 251
    const/4 v11, 0x2

    .line 252
    invoke-direct {v10, v11}, Lssl;-><init>(I)V

    .line 253
    .line 254
    .line 255
    invoke-interface {v5, v10}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    .line 256
    .line 257
    .line 258
    move-result-object v5

    .line 259
    new-instance v10, Lrvg;

    .line 260
    .line 261
    const/4 v11, 0x7

    .line 262
    invoke-direct {v10, v7, v11}, Lrvg;-><init>(Ljava/lang/Object;I)V

    .line 263
    .line 264
    .line 265
    invoke-interface {v5, v10}, Lj$/util/stream/Stream;->forEach(Ljava/util/function/Consumer;)V

    .line 266
    .line 267
    .line 268
    invoke-static {v9}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 269
    .line 270
    .line 271
    move-result-object v5

    .line 272
    new-instance v10, Lssl;

    .line 273
    .line 274
    const/4 v11, 0x3

    .line 275
    invoke-direct {v10, v11}, Lssl;-><init>(I)V

    .line 276
    .line 277
    .line 278
    invoke-interface {v5, v10}, Lj$/util/stream/Stream;->anyMatch(Ljava/util/function/Predicate;)Z

    .line 279
    .line 280
    .line 281
    move-result v5

    .line 282
    if-eqz v5, :cond_5

    .line 283
    .line 284
    invoke-static {v9}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 285
    .line 286
    .line 287
    move-result-object v5

    .line 288
    new-instance v9, Lpwx;

    .line 289
    .line 290
    const/16 v10, 0x14

    .line 291
    .line 292
    invoke-direct {v9, v10}, Lpwx;-><init>(I)V

    .line 293
    .line 294
    .line 295
    invoke-interface {v5, v9}, Lj$/util/stream/Stream;->anyMatch(Ljava/util/function/Predicate;)Z

    .line 296
    .line 297
    .line 298
    move-result v5

    .line 299
    iget-object v9, v7, Lssm;->e:Ltev;

    .line 300
    .line 301
    invoke-interface {v9, v5}, Ltev;->h(Z)V

    .line 302
    .line 303
    .line 304
    :cond_5
    iget v5, v4, Leto;->c:I

    .line 305
    .line 306
    and-int/lit8 v5, v5, 0x40

    .line 307
    .line 308
    if-eqz v5, :cond_7

    .line 309
    .line 310
    iget-object v3, v4, Leto;->h:Letw;

    .line 311
    .line 312
    if-nez v3, :cond_6

    .line 313
    .line 314
    sget-object v3, Letw;->a:Letw;

    .line 315
    .line 316
    :cond_6
    invoke-static {v3}, Lj$/util/Optional;->of(Ljava/lang/Object;)Lj$/util/Optional;

    .line 317
    .line 318
    .line 319
    move-result-object v3

    .line 320
    sget-object v4, Lssm;->a:Lxhg;

    .line 321
    .line 322
    invoke-virtual {v4}, Lxgw;->b()Lxhu;

    .line 323
    .line 324
    .line 325
    move-result-object v4

    .line 326
    check-cast v4, Lxhd;

    .line 327
    .line 328
    const/16 v5, 0x120

    .line 329
    .line 330
    const-string v9, "InteractiveFormatter.java"

    .line 331
    .line 332
    const-string v10, "com/google/android/libraries/inputmethod/voice/smartdictation/service/formatter/InteractiveFormatter"

    .line 333
    .line 334
    const-string v11, "buildFormattedCommit"

    .line 335
    .line 336
    invoke-interface {v4, v10, v11, v5, v9}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 337
    .line 338
    .line 339
    move-result-object v4

    .line 340
    check-cast v4, Lxhd;

    .line 341
    .line 342
    invoke-virtual {v3}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 343
    .line 344
    .line 345
    move-result-object v5

    .line 346
    check-cast v5, Letw;

    .line 347
    .line 348
    iget-object v5, v5, Letw;->b:Ljava/lang/String;

    .line 349
    .line 350
    const-string v9, "Found suffix command with label: %s [SD]"

    .line 351
    .line 352
    invoke-interface {v4, v9, v5}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 353
    .line 354
    .line 355
    :cond_7
    iget-object p0, p0, Lssi;->d:Lssd;

    .line 356
    .line 357
    iget-object v4, v0, Letv;->c:Ljava/lang/String;

    .line 358
    .line 359
    invoke-virtual {v4}, Ljava/lang/String;->isEmpty()Z

    .line 360
    .line 361
    .line 362
    move-result v4

    .line 363
    if-eqz v4, :cond_8

    .line 364
    .line 365
    sget-object v4, Lkxw;->a:Lkxw;

    .line 366
    .line 367
    goto :goto_1

    .line 368
    :cond_8
    iget-object v4, v0, Letv;->d:Labbn;

    .line 369
    .line 370
    if-nez v4, :cond_9

    .line 371
    .line 372
    sget-object v4, Labbn;->a:Labbn;

    .line 373
    .line 374
    :cond_9
    invoke-virtual {p0, v4}, Lssd;->c(Labbn;)Lssd;

    .line 375
    .line 376
    .line 377
    move-result-object v5

    .line 378
    invoke-virtual {v7, v4, v8, v5}, Lssm;->b(Labbn;ZLssd;)Lkxw;

    .line 379
    .line 380
    .line 381
    move-result-object v4

    .line 382
    :goto_1
    invoke-virtual {v7, v0, p0}, Lssm;->c(Letv;Lssd;)Lkxw;

    .line 383
    .line 384
    .line 385
    move-result-object v5

    .line 386
    iget-object v7, v0, Letv;->c:Ljava/lang/String;

    .line 387
    .line 388
    iget-object v0, v0, Letv;->e:Ljava/lang/String;

    .line 389
    .line 390
    new-instance v8, Lwrg;

    .line 391
    .line 392
    const-string v9, " "

    .line 393
    .line 394
    invoke-direct {v8, v9}, Lwrg;-><init>(Ljava/lang/String;)V

    .line 395
    .line 396
    .line 397
    invoke-virtual {v8, v1}, Lwrg;->b(Ljava/lang/Iterable;)Ljava/lang/String;

    .line 398
    .line 399
    .line 400
    move-result-object v8

    .line 401
    invoke-virtual {p0, v8}, Lssd;->d(Ljava/lang/String;)Lssd;

    .line 402
    .line 403
    .line 404
    move-result-object p0

    .line 405
    invoke-static {v1, p0}, Lssn;->a(Ljava/lang/Iterable;Lssd;)Lssn;

    .line 406
    .line 407
    .line 408
    move-result-object p0

    .line 409
    invoke-virtual {v6, v7, v0, p0}, Lssh;->a(Ljava/lang/String;Ljava/lang/String;Lssn;)Lssh;

    .line 410
    .line 411
    .line 412
    move-result-object p0

    .line 413
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    .line 414
    .line 415
    .line 416
    move-result-object v0

    .line 417
    check-cast v0, Ladog;

    .line 418
    .line 419
    invoke-static {v4, v5, p0, v0, v3}, Lsse;->r(Lkxw;Lkxw;Lssh;Ladog;Lj$/util/Optional;)Lsse;

    .line 420
    .line 421
    .line 422
    move-result-object p0

    .line 423
    return-object p0
.end method
