.class public final Ltdq;
.super Lacws;
.source "PG"

# interfaces
.implements Lacxw;


# instance fields
.field private final synthetic $cid:I

.field synthetic a:Ljava/lang/Object;

.field final synthetic b:Ljava/lang/String;

.field final synthetic c:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Ljava/lang/String;Lj$/time/Instant;Lacvx;I)V
    .locals 0

    .line 1
    iput p4, p0, Ltdq;->$cid:I

    .line 2
    .line 3
    iput-object p1, p0, Ltdq;->b:Ljava/lang/String;

    .line 4
    .line 5
    iput-object p2, p0, Ltdq;->c:Ljava/lang/Object;

    .line 6
    .line 7
    const/4 p1, 0x2

    .line 8
    invoke-direct {p0, p1, p3}, Lacws;-><init>(ILacvx;)V

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method public constructor <init>(Ljava/lang/String;Lj$/time/Instant;Lacvx;I[B)V
    .locals 0

    .line 12
    iput p4, p0, Ltdq;->$cid:I

    iput-object p1, p0, Ltdq;->b:Ljava/lang/String;

    iput-object p2, p0, Ltdq;->c:Ljava/lang/Object;

    const/4 p1, 0x2

    invoke-direct {p0, p1, p3}, Lacws;-><init>(ILacvx;)V

    return-void
.end method

.method public constructor <init>(Lsgf;Ljava/lang/String;Lacvx;I)V
    .locals 0

    .line 13
    iput p4, p0, Ltdq;->$cid:I

    iput-object p1, p0, Ltdq;->c:Ljava/lang/Object;

    iput-object p2, p0, Ltdq;->b:Ljava/lang/String;

    const/4 p1, 0x2

    invoke-direct {p0, p1, p3}, Lacws;-><init>(ILacvx;)V

    return-void
.end method


# virtual methods
.method public final synthetic a(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    .locals 2

    .line 1
    iget v0, p0, Ltdq;->$cid:I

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
    check-cast p1, Ltcy;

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
    check-cast p0, Ltdq;

    .line 19
    .line 20
    invoke-virtual {p0, p1}, Ltdq;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    goto :goto_0

    .line 25
    :cond_0
    check-cast p1, Lsgp;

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
    check-cast p0, Ltdq;

    .line 36
    .line 37
    invoke-virtual {p0, p1}, Ltdq;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 38
    .line 39
    .line 40
    move-result-object p0

    .line 41
    goto :goto_0

    .line 42
    :cond_1
    check-cast p1, Ltcy;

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
    check-cast p0, Ltdq;

    .line 53
    .line 54
    invoke-virtual {p0, p1}, Ltdq;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 55
    .line 56
    .line 57
    move-result-object p0

    .line 58
    :goto_0
    return-object p0
.end method

.method public final b(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 13

    .line 1
    iget v0, p0, Ltdq;->$cid:I

    .line 2
    .line 3
    const-string v1, "build(...)"

    .line 4
    .line 5
    if-eqz v0, :cond_e

    .line 6
    .line 7
    const/4 v2, 0x1

    .line 8
    if-eq v0, v2, :cond_1

    .line 9
    .line 10
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 11
    .line 12
    .line 13
    iget-object p1, p0, Ltdq;->a:Ljava/lang/Object;

    .line 14
    .line 15
    check-cast p1, Ltcy;

    .line 16
    .line 17
    invoke-virtual {p1}, Laaxe;->q()Laawz;

    .line 18
    .line 19
    .line 20
    move-result-object p1

    .line 21
    iget-object v0, p0, Ltdq;->c:Ljava/lang/Object;

    .line 22
    .line 23
    check-cast v0, Lj$/time/Instant;

    .line 24
    .line 25
    invoke-virtual {v0}, Lj$/time/Instant;->toEpochMilli()J

    .line 26
    .line 27
    .line 28
    move-result-wide v2

    .line 29
    iget-object p0, p0, Ltdq;->b:Ljava/lang/String;

    .line 30
    .line 31
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 32
    .line 33
    .line 34
    invoke-virtual {p1}, Laawz;->O()V

    .line 35
    .line 36
    .line 37
    iget-object v0, p1, Laawz;->b:Laaxe;

    .line 38
    .line 39
    check-cast v0, Ltcy;

    .line 40
    .line 41
    iget-object v4, v0, Ltcy;->c:Laayf;

    .line 42
    .line 43
    iget-boolean v5, v4, Laayf;->b:Z

    .line 44
    .line 45
    if-nez v5, :cond_0

    .line 46
    .line 47
    invoke-virtual {v4}, Laayf;->a()Laayf;

    .line 48
    .line 49
    .line 50
    move-result-object v4

    .line 51
    iput-object v4, v0, Ltcy;->c:Laayf;

    .line 52
    .line 53
    :cond_0
    iget-object v0, v0, Ltcy;->c:Laayf;

    .line 54
    .line 55
    invoke-static {v2, v3}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 56
    .line 57
    .line 58
    move-result-object v2

    .line 59
    invoke-interface {v0, p0, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 60
    .line 61
    .line 62
    invoke-virtual {p1}, Laawz;->J()Laaxe;

    .line 63
    .line 64
    .line 65
    move-result-object p0

    .line 66
    invoke-static {p0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 67
    .line 68
    .line 69
    return-object p0

    .line 70
    :cond_1
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 71
    .line 72
    .line 73
    iget-object p1, p0, Ltdq;->a:Ljava/lang/Object;

    .line 74
    .line 75
    check-cast p1, Lsgp;

    .line 76
    .line 77
    iget-object v0, p0, Ltdq;->c:Ljava/lang/Object;

    .line 78
    .line 79
    check-cast v0, Lsgf;

    .line 80
    .line 81
    iget-object v3, v0, Lsgf;->b:Lmph;

    .line 82
    .line 83
    invoke-interface {v3}, Lmph;->e()Lj$/time/Instant;

    .line 84
    .line 85
    .line 86
    move-result-object v3

    .line 87
    invoke-static {v3}, Lacyo;->c(Ljava/lang/Object;)V

    .line 88
    .line 89
    .line 90
    invoke-static {v3}, Laats;->c(Lj$/time/Instant;)Laazg;

    .line 91
    .line 92
    .line 93
    move-result-object v4

    .line 94
    iget-object v5, p1, Lsgp;->b:Laayf;

    .line 95
    .line 96
    invoke-static {v5}, Lj$/util/DesugarCollections;->unmodifiableMap(Ljava/util/Map;)Ljava/util/Map;

    .line 97
    .line 98
    .line 99
    move-result-object v5

    .line 100
    iget-object p0, p0, Ltdq;->b:Ljava/lang/String;

    .line 101
    .line 102
    invoke-interface {v5, p0}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 103
    .line 104
    .line 105
    move-result-object v5

    .line 106
    check-cast v5, Lsgo;

    .line 107
    .line 108
    if-eqz v5, :cond_c

    .line 109
    .line 110
    sget-object v6, Lsgo;->a:Lsgo;

    .line 111
    .line 112
    invoke-virtual {v6}, Laaxe;->n()Laawz;

    .line 113
    .line 114
    .line 115
    move-result-object v6

    .line 116
    invoke-static {v6}, Lnrp;->Q(Laawz;)Lsgm;

    .line 117
    .line 118
    .line 119
    move-result-object v6

    .line 120
    invoke-virtual {v6, p0}, Lsgm;->f(Ljava/lang/String;)V

    .line 121
    .line 122
    .line 123
    iget v7, v5, Lsgo;->d:I

    .line 124
    .line 125
    add-int/2addr v7, v2

    .line 126
    invoke-virtual {v6, v7}, Lsgm;->c(I)V

    .line 127
    .line 128
    .line 129
    iget-object v7, v5, Lsgo;->e:Laazg;

    .line 130
    .line 131
    if-nez v7, :cond_2

    .line 132
    .line 133
    sget-object v7, Laazg;->a:Laazg;

    .line 134
    .line 135
    :cond_2
    const-string v8, "getFirstUsageTimestamp(...)"

    .line 136
    .line 137
    invoke-static {v7, v8}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 138
    .line 139
    .line 140
    invoke-virtual {v6, v7}, Lsgm;->d(Laazg;)V

    .line 141
    .line 142
    .line 143
    iget-wide v7, v5, Lsgo;->f:J

    .line 144
    .line 145
    invoke-virtual {v6, v7, v8}, Lsgm;->e(J)V

    .line 146
    .line 147
    .line 148
    invoke-virtual {v6, v4}, Lsgm;->g(Laazg;)V

    .line 149
    .line 150
    .line 151
    iget-wide v7, v0, Lsgf;->a:J

    .line 152
    .line 153
    invoke-virtual {v6, v7, v8}, Lsgm;->h(J)V

    .line 154
    .line 155
    .line 156
    invoke-virtual {v6}, Lsgm;->j()V

    .line 157
    .line 158
    .line 159
    invoke-static {v3}, Lnrp;->R(Lj$/time/Instant;)J

    .line 160
    .line 161
    .line 162
    move-result-wide v7

    .line 163
    iget-object v3, v5, Lsgo;->g:Laazg;

    .line 164
    .line 165
    if-nez v3, :cond_3

    .line 166
    .line 167
    sget-object v3, Laazg;->a:Laazg;

    .line 168
    .line 169
    :cond_3
    const-string v9, "getLastUsageTimestamp(...)"

    .line 170
    .line 171
    invoke-static {v3, v9}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 172
    .line 173
    .line 174
    invoke-static {v3}, Laats;->e(Laazg;)Lj$/time/Instant;

    .line 175
    .line 176
    .line 177
    move-result-object v3

    .line 178
    invoke-static {v3}, Lnrp;->R(Lj$/time/Instant;)J

    .line 179
    .line 180
    .line 181
    move-result-wide v9

    .line 182
    sub-long/2addr v7, v9

    .line 183
    long-to-int v3, v7

    .line 184
    const-string v7, "getDailyCountersList(...)"

    .line 185
    .line 186
    const/4 v8, 0x0

    .line 187
    if-nez v3, :cond_6

    .line 188
    .line 189
    iget-object v3, v5, Lsgo;->i:Laaxl;

    .line 190
    .line 191
    invoke-static {v3, v7}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 192
    .line 193
    .line 194
    invoke-static {v3}, Lzws;->bf(Ljava/util/Collection;)Ljava/util/List;

    .line 195
    .line 196
    .line 197
    move-result-object v3

    .line 198
    invoke-interface {v3}, Ljava/util/List;->isEmpty()Z

    .line 199
    .line 200
    .line 201
    move-result v5

    .line 202
    if-eqz v5, :cond_4

    .line 203
    .line 204
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 205
    .line 206
    .line 207
    move-result-object v5

    .line 208
    invoke-interface {v3, v5}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 209
    .line 210
    .line 211
    goto/16 :goto_4

    .line 212
    .line 213
    :cond_4
    invoke-static {v3, v8}, Lzws;->aP(Ljava/util/List;I)Ljava/lang/Object;

    .line 214
    .line 215
    .line 216
    move-result-object v5

    .line 217
    check-cast v5, Ljava/lang/Integer;

    .line 218
    .line 219
    if-eqz v5, :cond_5

    .line 220
    .line 221
    invoke-virtual {v5}, Ljava/lang/Integer;->intValue()I

    .line 222
    .line 223
    .line 224
    move-result v5

    .line 225
    goto :goto_0

    .line 226
    :cond_5
    move v5, v8

    .line 227
    :goto_0
    add-int/2addr v5, v2

    .line 228
    invoke-static {v5}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 229
    .line 230
    .line 231
    move-result-object v5

    .line 232
    invoke-interface {v3, v8, v5}, Ljava/util/List;->set(ILjava/lang/Object;)Ljava/lang/Object;

    .line 233
    .line 234
    .line 235
    goto/16 :goto_4

    .line 236
    .line 237
    :cond_6
    if-gez v3, :cond_9

    .line 238
    .line 239
    iget-object v5, v5, Lsgo;->i:Laaxl;

    .line 240
    .line 241
    invoke-static {v5, v7}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 242
    .line 243
    .line 244
    neg-int v3, v3

    .line 245
    invoke-static {v3, v8}, Lacyo;->r(II)I

    .line 246
    .line 247
    .line 248
    move-result v3

    .line 249
    invoke-static {v5, v3}, Lzws;->aV(Ljava/lang/Iterable;I)Ljava/util/List;

    .line 250
    .line 251
    .line 252
    move-result-object v3

    .line 253
    invoke-static {v3}, Lzws;->bf(Ljava/util/Collection;)Ljava/util/List;

    .line 254
    .line 255
    .line 256
    move-result-object v3

    .line 257
    invoke-interface {v3}, Ljava/util/List;->isEmpty()Z

    .line 258
    .line 259
    .line 260
    move-result v5

    .line 261
    if-eqz v5, :cond_7

    .line 262
    .line 263
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 264
    .line 265
    .line 266
    move-result-object v5

    .line 267
    invoke-interface {v3, v5}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 268
    .line 269
    .line 270
    goto :goto_4

    .line 271
    :cond_7
    invoke-static {v3, v8}, Lzws;->aP(Ljava/util/List;I)Ljava/lang/Object;

    .line 272
    .line 273
    .line 274
    move-result-object v5

    .line 275
    check-cast v5, Ljava/lang/Integer;

    .line 276
    .line 277
    if-eqz v5, :cond_8

    .line 278
    .line 279
    invoke-virtual {v5}, Ljava/lang/Integer;->intValue()I

    .line 280
    .line 281
    .line 282
    move-result v5

    .line 283
    goto :goto_1

    .line 284
    :cond_8
    move v5, v8

    .line 285
    :goto_1
    add-int/2addr v5, v2

    .line 286
    invoke-static {v5}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 287
    .line 288
    .line 289
    move-result-object v5

    .line 290
    invoke-interface {v3, v8, v5}, Ljava/util/List;->set(ILjava/lang/Object;)Ljava/lang/Object;

    .line 291
    .line 292
    .line 293
    goto :goto_4

    .line 294
    :cond_9
    new-instance v9, Lacvd;

    .line 295
    .line 296
    const/16 v10, 0xa

    .line 297
    .line 298
    invoke-direct {v9, v10}, Lacvd;-><init>(I)V

    .line 299
    .line 300
    .line 301
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 302
    .line 303
    .line 304
    move-result-object v10

    .line 305
    invoke-interface {v9, v10}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 306
    .line 307
    .line 308
    add-int/lit8 v3, v3, -0x1

    .line 309
    .line 310
    move v10, v8

    .line 311
    :goto_2
    const/16 v11, 0x22

    .line 312
    .line 313
    invoke-static {v3, v11}, Lacyo;->s(II)I

    .line 314
    .line 315
    .line 316
    move-result v12

    .line 317
    if-ge v10, v12, :cond_a

    .line 318
    .line 319
    invoke-static {v8}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 320
    .line 321
    .line 322
    move-result-object v11

    .line 323
    invoke-interface {v9, v11}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 324
    .line 325
    .line 326
    add-int/lit8 v10, v10, 0x1

    .line 327
    .line 328
    goto :goto_2

    .line 329
    :cond_a
    iget-object v3, v5, Lsgo;->i:Laaxl;

    .line 330
    .line 331
    invoke-static {v3, v7}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 332
    .line 333
    .line 334
    sub-int/2addr v11, v12

    .line 335
    invoke-static {v3, v11}, Lzws;->bb(Ljava/lang/Iterable;I)Ljava/util/List;

    .line 336
    .line 337
    .line 338
    move-result-object v3

    .line 339
    invoke-interface {v9, v3}, Ljava/util/List;->addAll(Ljava/util/Collection;)Z

    .line 340
    .line 341
    .line 342
    :goto_3
    invoke-interface {v9}, Ljava/util/Collection;->isEmpty()Z

    .line 343
    .line 344
    .line 345
    move-result v3

    .line 346
    if-nez v3, :cond_b

    .line 347
    .line 348
    iget v3, v9, Lacvd;->b:I

    .line 349
    .line 350
    add-int/lit8 v3, v3, -0x1

    .line 351
    .line 352
    invoke-interface {v9, v3}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 353
    .line 354
    .line 355
    move-result-object v3

    .line 356
    check-cast v3, Ljava/lang/Number;

    .line 357
    .line 358
    invoke-virtual {v3}, Ljava/lang/Number;->intValue()I

    .line 359
    .line 360
    .line 361
    move-result v3

    .line 362
    if-nez v3, :cond_b

    .line 363
    .line 364
    iget v3, v9, Lacvd;->b:I

    .line 365
    .line 366
    add-int/lit8 v3, v3, -0x1

    .line 367
    .line 368
    invoke-virtual {v9, v3}, Lacug;->b(I)Ljava/lang/Object;

    .line 369
    .line 370
    .line 371
    goto :goto_3

    .line 372
    :cond_b
    invoke-virtual {v9}, Lacvd;->f()Ljava/util/List;

    .line 373
    .line 374
    .line 375
    move-result-object v3

    .line 376
    :goto_4
    invoke-virtual {v6, v3}, Lsgm;->i(Ljava/lang/Iterable;)V

    .line 377
    .line 378
    .line 379
    invoke-virtual {v6}, Lsgm;->a()Lsgo;

    .line 380
    .line 381
    .line 382
    move-result-object v3

    .line 383
    if-nez v3, :cond_d

    .line 384
    .line 385
    :cond_c
    sget-object v3, Lsgo;->a:Lsgo;

    .line 386
    .line 387
    invoke-virtual {v3}, Laaxe;->n()Laawz;

    .line 388
    .line 389
    .line 390
    move-result-object v3

    .line 391
    invoke-static {v3}, Lnrp;->Q(Laawz;)Lsgm;

    .line 392
    .line 393
    .line 394
    move-result-object v3

    .line 395
    invoke-virtual {v3, p0}, Lsgm;->f(Ljava/lang/String;)V

    .line 396
    .line 397
    .line 398
    invoke-virtual {v3, v2}, Lsgm;->c(I)V

    .line 399
    .line 400
    .line 401
    invoke-virtual {v3, v4}, Lsgm;->d(Laazg;)V

    .line 402
    .line 403
    .line 404
    iget-wide v5, v0, Lsgf;->a:J

    .line 405
    .line 406
    invoke-virtual {v3, v5, v6}, Lsgm;->e(J)V

    .line 407
    .line 408
    .line 409
    invoke-virtual {v3, v4}, Lsgm;->g(Laazg;)V

    .line 410
    .line 411
    .line 412
    invoke-virtual {v3, v5, v6}, Lsgm;->h(J)V

    .line 413
    .line 414
    .line 415
    invoke-virtual {v3}, Lsgm;->j()V

    .line 416
    .line 417
    .line 418
    iget-object v0, v3, Lsgm;->a:Laawz;

    .line 419
    .line 420
    invoke-virtual {v0}, Laawz;->O()V

    .line 421
    .line 422
    .line 423
    iget-object v0, v0, Laawz;->b:Laaxe;

    .line 424
    .line 425
    check-cast v0, Lsgo;

    .line 426
    .line 427
    invoke-virtual {v0}, Lsgo;->b()V

    .line 428
    .line 429
    .line 430
    iget-object v0, v0, Lsgo;->i:Laaxl;

    .line 431
    .line 432
    invoke-interface {v0, v2}, Laaxl;->g(I)V

    .line 433
    .line 434
    .line 435
    invoke-virtual {v3}, Lsgm;->a()Lsgo;

    .line 436
    .line 437
    .line 438
    move-result-object v3

    .line 439
    :cond_d
    invoke-virtual {p1}, Laaxe;->q()Laawz;

    .line 440
    .line 441
    .line 442
    move-result-object p1

    .line 443
    invoke-virtual {p1, p0, v3}, Laawz;->aJ(Ljava/lang/String;Lsgo;)V

    .line 444
    .line 445
    .line 446
    invoke-virtual {p1}, Laawz;->J()Laaxe;

    .line 447
    .line 448
    .line 449
    move-result-object p0

    .line 450
    invoke-static {p0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 451
    .line 452
    .line 453
    goto :goto_5

    .line 454
    :cond_e
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 455
    .line 456
    .line 457
    iget-object p1, p0, Ltdq;->a:Ljava/lang/Object;

    .line 458
    .line 459
    check-cast p1, Ltcy;

    .line 460
    .line 461
    invoke-virtual {p1}, Laaxe;->q()Laawz;

    .line 462
    .line 463
    .line 464
    move-result-object p1

    .line 465
    iget-object v0, p0, Ltdq;->c:Ljava/lang/Object;

    .line 466
    .line 467
    check-cast v0, Lj$/time/Instant;

    .line 468
    .line 469
    invoke-virtual {v0}, Lj$/time/Instant;->toEpochMilli()J

    .line 470
    .line 471
    .line 472
    move-result-wide v2

    .line 473
    iget-object p0, p0, Ltdq;->b:Ljava/lang/String;

    .line 474
    .line 475
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 476
    .line 477
    .line 478
    invoke-virtual {p1}, Laawz;->O()V

    .line 479
    .line 480
    .line 481
    iget-object v0, p1, Laawz;->b:Laaxe;

    .line 482
    .line 483
    check-cast v0, Ltcy;

    .line 484
    .line 485
    iget-object v4, v0, Ltcy;->b:Laayf;

    .line 486
    .line 487
    iget-boolean v5, v4, Laayf;->b:Z

    .line 488
    .line 489
    if-nez v5, :cond_f

    .line 490
    .line 491
    invoke-virtual {v4}, Laayf;->a()Laayf;

    .line 492
    .line 493
    .line 494
    move-result-object v4

    .line 495
    iput-object v4, v0, Ltcy;->b:Laayf;

    .line 496
    .line 497
    :cond_f
    iget-object v0, v0, Ltcy;->b:Laayf;

    .line 498
    .line 499
    invoke-static {v2, v3}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 500
    .line 501
    .line 502
    move-result-object v2

    .line 503
    invoke-interface {v0, p0, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 504
    .line 505
    .line 506
    invoke-virtual {p1}, Laawz;->J()Laaxe;

    .line 507
    .line 508
    .line 509
    move-result-object p0

    .line 510
    invoke-static {p0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 511
    .line 512
    .line 513
    :goto_5
    return-object p0
.end method

.method public final c(Ljava/lang/Object;Lacvx;)Lacvx;
    .locals 6

    .line 1
    iget v0, p0, Ltdq;->$cid:I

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
    new-instance v0, Ltdq;

    .line 9
    .line 10
    iget-object v1, p0, Ltdq;->b:Ljava/lang/String;

    .line 11
    .line 12
    iget-object p0, p0, Ltdq;->c:Ljava/lang/Object;

    .line 13
    .line 14
    move-object v2, p0

    .line 15
    check-cast v2, Lj$/time/Instant;

    .line 16
    .line 17
    const/4 v4, 0x2

    .line 18
    const/4 v5, 0x0

    .line 19
    move-object v3, p2

    .line 20
    invoke-direct/range {v0 .. v5}, Ltdq;-><init>(Ljava/lang/String;Lj$/time/Instant;Lacvx;I[B)V

    .line 21
    .line 22
    .line 23
    iput-object p1, v0, Ltdq;->a:Ljava/lang/Object;

    .line 24
    .line 25
    goto :goto_0

    .line 26
    :cond_0
    move-object v3, p2

    .line 27
    iget-object p2, p0, Ltdq;->c:Ljava/lang/Object;

    .line 28
    .line 29
    iget-object p0, p0, Ltdq;->b:Ljava/lang/String;

    .line 30
    .line 31
    new-instance v0, Ltdq;

    .line 32
    .line 33
    check-cast p2, Lsgf;

    .line 34
    .line 35
    invoke-direct {v0, p2, p0, v3, v1}, Ltdq;-><init>(Lsgf;Ljava/lang/String;Lacvx;I)V

    .line 36
    .line 37
    .line 38
    iput-object p1, v0, Ltdq;->a:Ljava/lang/Object;

    .line 39
    .line 40
    goto :goto_0

    .line 41
    :cond_1
    move-object v3, p2

    .line 42
    new-instance v0, Ltdq;

    .line 43
    .line 44
    iget-object p2, p0, Ltdq;->b:Ljava/lang/String;

    .line 45
    .line 46
    iget-object p0, p0, Ltdq;->c:Ljava/lang/Object;

    .line 47
    .line 48
    check-cast p0, Lj$/time/Instant;

    .line 49
    .line 50
    const/4 v1, 0x0

    .line 51
    invoke-direct {v0, p2, p0, v3, v1}, Ltdq;-><init>(Ljava/lang/String;Lj$/time/Instant;Lacvx;I)V

    .line 52
    .line 53
    .line 54
    iput-object p1, v0, Ltdq;->a:Ljava/lang/Object;

    .line 55
    .line 56
    :goto_0
    return-object v0
.end method
