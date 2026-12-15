.class final Luts;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Luti;


# instance fields
.field final synthetic a:Lutt;


# direct methods
.method public constructor <init>(Lutt;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Luts;->a:Lutt;

    .line 5
    .line 6
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final a(Laawz;)Z
    .locals 10

    .line 1
    iget-object p0, p0, Luts;->a:Lutt;

    .line 2
    .line 3
    iget-object v0, p0, Lutt;->c:Lactd;

    .line 4
    .line 5
    invoke-interface {v0}, Lactd;->get()Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    check-cast v0, Ljava/lang/Boolean;

    .line 10
    .line 11
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 12
    .line 13
    .line 14
    move-result v0

    .line 15
    const/4 v1, 0x0

    .line 16
    if-eqz v0, :cond_5

    .line 17
    .line 18
    iget-object v0, p0, Lutt;->a:Lwrk;

    .line 19
    .line 20
    invoke-virtual {v0}, Lwrk;->f()Z

    .line 21
    .line 22
    .line 23
    move-result v2

    .line 24
    if-eqz v2, :cond_5

    .line 25
    .line 26
    move v2, v1

    .line 27
    :goto_0
    iget-object v3, p1, Laawz;->b:Laaxe;

    .line 28
    .line 29
    check-cast v3, Lutd;

    .line 30
    .line 31
    iget-object v3, v3, Lutd;->e:Laaxu;

    .line 32
    .line 33
    invoke-interface {v3}, Laaxu;->size()I

    .line 34
    .line 35
    .line 36
    move-result v3

    .line 37
    const/4 v4, -0x1

    .line 38
    const/4 v5, 0x3

    .line 39
    if-ge v2, v3, :cond_0

    .line 40
    .line 41
    iget-object v3, p1, Laawz;->b:Laaxe;

    .line 42
    .line 43
    check-cast v3, Lutd;

    .line 44
    .line 45
    iget-object v3, v3, Lutd;->e:Laaxu;

    .line 46
    .line 47
    invoke-interface {v3, v2}, Laaxu;->get(I)Ljava/lang/Object;

    .line 48
    .line 49
    .line 50
    move-result-object v3

    .line 51
    check-cast v3, Lusz;

    .line 52
    .line 53
    iget v3, v3, Lusz;->b:I

    .line 54
    .line 55
    if-eq v3, v5, :cond_1

    .line 56
    .line 57
    add-int/lit8 v2, v2, 0x1

    .line 58
    .line 59
    goto :goto_0

    .line 60
    :cond_0
    move v2, v4

    .line 61
    :cond_1
    if-eq v2, v4, :cond_2

    .line 62
    .line 63
    invoke-virtual {p1}, Laawz;->O()V

    .line 64
    .line 65
    .line 66
    iget-object v3, p1, Laawz;->b:Laaxe;

    .line 67
    .line 68
    check-cast v3, Lutd;

    .line 69
    .line 70
    invoke-virtual {v3}, Lutd;->b()V

    .line 71
    .line 72
    .line 73
    iget-object v3, v3, Lutd;->e:Laaxu;

    .line 74
    .line 75
    invoke-interface {v3, v2}, Laaxu;->remove(I)Ljava/lang/Object;

    .line 76
    .line 77
    .line 78
    :cond_2
    sget-object v2, Lutb;->a:Lutb;

    .line 79
    .line 80
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 81
    .line 82
    .line 83
    move-result-object v2

    .line 84
    invoke-virtual {v2}, Laawz;->O()V

    .line 85
    .line 86
    .line 87
    iget-object v3, v2, Laawz;->b:Laaxe;

    .line 88
    .line 89
    check-cast v3, Lutb;

    .line 90
    .line 91
    const/4 v4, 0x1

    .line 92
    iput v4, v3, Lutb;->e:I

    .line 93
    .line 94
    iget v6, v3, Lutb;->b:I

    .line 95
    .line 96
    or-int/lit8 v6, v6, 0x2

    .line 97
    .line 98
    iput v6, v3, Lutb;->b:I

    .line 99
    .line 100
    iget-object v3, p0, Lutt;->b:Lmph;

    .line 101
    .line 102
    invoke-interface {v3}, Lmph;->e()Lj$/time/Instant;

    .line 103
    .line 104
    .line 105
    move-result-object v3

    .line 106
    invoke-static {v3}, Laatr;->g(Lj$/time/Instant;)Laazg;

    .line 107
    .line 108
    .line 109
    move-result-object v3

    .line 110
    invoke-virtual {v2}, Laawz;->O()V

    .line 111
    .line 112
    .line 113
    iget-object v6, v2, Laawz;->b:Laaxe;

    .line 114
    .line 115
    check-cast v6, Lutb;

    .line 116
    .line 117
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 118
    .line 119
    .line 120
    iput-object v3, v6, Lutb;->d:Laazg;

    .line 121
    .line 122
    iget v3, v6, Lutb;->b:I

    .line 123
    .line 124
    or-int/2addr v3, v4

    .line 125
    iput v3, v6, Lutb;->b:I

    .line 126
    .line 127
    iget-object v3, p0, Lutt;->f:Lactd;

    .line 128
    .line 129
    invoke-interface {v3}, Lactd;->get()Ljava/lang/Object;

    .line 130
    .line 131
    .line 132
    move-result-object v3

    .line 133
    check-cast v3, Ljava/lang/Boolean;

    .line 134
    .line 135
    invoke-virtual {v3}, Ljava/lang/Boolean;->booleanValue()Z

    .line 136
    .line 137
    .line 138
    move-result v3

    .line 139
    if-eqz v3, :cond_3

    .line 140
    .line 141
    invoke-virtual {v0}, Lwrk;->b()Ljava/lang/Object;

    .line 142
    .line 143
    .line 144
    move-result-object v0

    .line 145
    check-cast v0, Lvas;

    .line 146
    .line 147
    invoke-interface {v0}, Lvas;->a()Lwyx;

    .line 148
    .line 149
    .line 150
    move-result-object v0

    .line 151
    iget-object v3, p0, Lutt;->d:Lactd;

    .line 152
    .line 153
    invoke-interface {v3}, Lactd;->get()Ljava/lang/Object;

    .line 154
    .line 155
    .line 156
    move-result-object v3

    .line 157
    check-cast v3, Ljava/lang/Long;

    .line 158
    .line 159
    invoke-virtual {v3}, Ljava/lang/Long;->longValue()J

    .line 160
    .line 161
    .line 162
    move-result-wide v6

    .line 163
    iget-object p0, p0, Lutt;->e:Lactd;

    .line 164
    .line 165
    invoke-interface {p0}, Lactd;->get()Ljava/lang/Object;

    .line 166
    .line 167
    .line 168
    move-result-object p0

    .line 169
    check-cast p0, Ljava/lang/Long;

    .line 170
    .line 171
    invoke-virtual {p0}, Ljava/lang/Long;->longValue()J

    .line 172
    .line 173
    .line 174
    move-result-wide v8

    .line 175
    invoke-static {v0}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 176
    .line 177
    .line 178
    move-result-object p0

    .line 179
    new-instance v0, Lutv;

    .line 180
    .line 181
    invoke-direct {v0, v4}, Lutv;-><init>(I)V

    .line 182
    .line 183
    .line 184
    invoke-interface {p0, v0}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 185
    .line 186
    .line 187
    move-result-object p0

    .line 188
    sget-object v0, Lwwd;->a:Lj$/util/stream/Collector;

    .line 189
    .line 190
    invoke-interface {p0, v0}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 191
    .line 192
    .line 193
    move-result-object p0

    .line 194
    check-cast p0, Ljava/util/List;

    .line 195
    .line 196
    invoke-static {p0, v6, v7, v8, v9}, Lvae;->a(Ljava/util/List;JJ)Lwyx;

    .line 197
    .line 198
    .line 199
    move-result-object p0

    .line 200
    invoke-interface {p0}, Ljava/util/List;->size()I

    .line 201
    .line 202
    .line 203
    move-result v0

    .line 204
    :goto_1
    if-ge v1, v0, :cond_4

    .line 205
    .line 206
    invoke-interface {p0, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 207
    .line 208
    .line 209
    move-result-object v3

    .line 210
    check-cast v3, Ladrm;

    .line 211
    .line 212
    sget-object v6, Ladrh;->a:Ladrh;

    .line 213
    .line 214
    invoke-virtual {v6}, Laaxe;->n()Laawz;

    .line 215
    .line 216
    .line 217
    move-result-object v6

    .line 218
    invoke-virtual {v6}, Laawz;->O()V

    .line 219
    .line 220
    .line 221
    iget-object v7, v6, Laawz;->b:Laaxe;

    .line 222
    .line 223
    check-cast v7, Ladrh;

    .line 224
    .line 225
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 226
    .line 227
    .line 228
    iput-object v3, v7, Ladrh;->d:Ljava/lang/Object;

    .line 229
    .line 230
    iput v5, v7, Ladrh;->c:I

    .line 231
    .line 232
    sget-object v3, Ladrj;->a:Ladrj;

    .line 233
    .line 234
    invoke-virtual {v3}, Laaxe;->n()Laawz;

    .line 235
    .line 236
    .line 237
    move-result-object v3

    .line 238
    invoke-virtual {v3}, Laawz;->O()V

    .line 239
    .line 240
    .line 241
    iget-object v7, v3, Laawz;->b:Laaxe;

    .line 242
    .line 243
    check-cast v7, Ladrj;

    .line 244
    .line 245
    iget v8, v7, Ladrj;->b:I

    .line 246
    .line 247
    or-int/lit8 v8, v8, 0x2

    .line 248
    .line 249
    iput v8, v7, Ladrj;->b:I

    .line 250
    .line 251
    iput-boolean v4, v7, Ladrj;->c:Z

    .line 252
    .line 253
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    .line 254
    .line 255
    .line 256
    move-result-object v3

    .line 257
    check-cast v3, Ladrj;

    .line 258
    .line 259
    invoke-virtual {v6}, Laawz;->O()V

    .line 260
    .line 261
    .line 262
    iget-object v7, v6, Laawz;->b:Laaxe;

    .line 263
    .line 264
    check-cast v7, Ladrh;

    .line 265
    .line 266
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 267
    .line 268
    .line 269
    iput-object v3, v7, Ladrh;->e:Ladrj;

    .line 270
    .line 271
    iget v3, v7, Ladrh;->b:I

    .line 272
    .line 273
    or-int/2addr v3, v4

    .line 274
    iput v3, v7, Ladrh;->b:I

    .line 275
    .line 276
    invoke-virtual {v2, v6}, Laawz;->bZ(Laawz;)V

    .line 277
    .line 278
    .line 279
    add-int/lit8 v1, v1, 0x1

    .line 280
    .line 281
    goto :goto_1

    .line 282
    :cond_3
    invoke-virtual {v0}, Lwrk;->b()Ljava/lang/Object;

    .line 283
    .line 284
    .line 285
    move-result-object v0

    .line 286
    check-cast v0, Lvas;

    .line 287
    .line 288
    invoke-interface {v0}, Lvas;->b()Lwyx;

    .line 289
    .line 290
    .line 291
    move-result-object v0

    .line 292
    iget-object v3, p0, Lutt;->d:Lactd;

    .line 293
    .line 294
    invoke-interface {v3}, Lactd;->get()Ljava/lang/Object;

    .line 295
    .line 296
    .line 297
    move-result-object v3

    .line 298
    check-cast v3, Ljava/lang/Long;

    .line 299
    .line 300
    invoke-virtual {v3}, Ljava/lang/Long;->longValue()J

    .line 301
    .line 302
    .line 303
    move-result-wide v6

    .line 304
    iget-object p0, p0, Lutt;->e:Lactd;

    .line 305
    .line 306
    invoke-interface {p0}, Lactd;->get()Ljava/lang/Object;

    .line 307
    .line 308
    .line 309
    move-result-object p0

    .line 310
    check-cast p0, Ljava/lang/Long;

    .line 311
    .line 312
    invoke-virtual {p0}, Ljava/lang/Long;->longValue()J

    .line 313
    .line 314
    .line 315
    move-result-wide v8

    .line 316
    invoke-static {v0}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 317
    .line 318
    .line 319
    move-result-object p0

    .line 320
    new-instance v0, Ltcj;

    .line 321
    .line 322
    const/16 v3, 0x13

    .line 323
    .line 324
    invoke-direct {v0, v3}, Ltcj;-><init>(I)V

    .line 325
    .line 326
    .line 327
    invoke-interface {p0, v0}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 328
    .line 329
    .line 330
    move-result-object p0

    .line 331
    sget-object v0, Lwwd;->a:Lj$/util/stream/Collector;

    .line 332
    .line 333
    invoke-interface {p0, v0}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 334
    .line 335
    .line 336
    move-result-object p0

    .line 337
    check-cast p0, Ljava/util/List;

    .line 338
    .line 339
    invoke-static {p0, v6, v7, v8, v9}, Lvae;->a(Ljava/util/List;JJ)Lwyx;

    .line 340
    .line 341
    .line 342
    move-result-object p0

    .line 343
    invoke-interface {p0}, Ljava/util/List;->size()I

    .line 344
    .line 345
    .line 346
    move-result v0

    .line 347
    :goto_2
    if-ge v1, v0, :cond_4

    .line 348
    .line 349
    invoke-interface {p0, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 350
    .line 351
    .line 352
    move-result-object v3

    .line 353
    check-cast v3, Ladqc;

    .line 354
    .line 355
    sget-object v6, Ladrh;->a:Ladrh;

    .line 356
    .line 357
    invoke-virtual {v6}, Laaxe;->n()Laawz;

    .line 358
    .line 359
    .line 360
    move-result-object v6

    .line 361
    invoke-virtual {v6}, Laawz;->O()V

    .line 362
    .line 363
    .line 364
    iget-object v7, v6, Laawz;->b:Laaxe;

    .line 365
    .line 366
    check-cast v7, Ladrh;

    .line 367
    .line 368
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 369
    .line 370
    .line 371
    iput-object v3, v7, Ladrh;->d:Ljava/lang/Object;

    .line 372
    .line 373
    iput v4, v7, Ladrh;->c:I

    .line 374
    .line 375
    sget-object v3, Ladrj;->a:Ladrj;

    .line 376
    .line 377
    invoke-virtual {v3}, Laaxe;->n()Laawz;

    .line 378
    .line 379
    .line 380
    move-result-object v3

    .line 381
    invoke-virtual {v3}, Laawz;->O()V

    .line 382
    .line 383
    .line 384
    iget-object v7, v3, Laawz;->b:Laaxe;

    .line 385
    .line 386
    check-cast v7, Ladrj;

    .line 387
    .line 388
    iget v8, v7, Ladrj;->b:I

    .line 389
    .line 390
    or-int/lit8 v8, v8, 0x2

    .line 391
    .line 392
    iput v8, v7, Ladrj;->b:I

    .line 393
    .line 394
    iput-boolean v4, v7, Ladrj;->c:Z

    .line 395
    .line 396
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    .line 397
    .line 398
    .line 399
    move-result-object v3

    .line 400
    check-cast v3, Ladrj;

    .line 401
    .line 402
    invoke-virtual {v6}, Laawz;->O()V

    .line 403
    .line 404
    .line 405
    iget-object v7, v6, Laawz;->b:Laaxe;

    .line 406
    .line 407
    check-cast v7, Ladrh;

    .line 408
    .line 409
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 410
    .line 411
    .line 412
    iput-object v3, v7, Ladrh;->e:Ladrj;

    .line 413
    .line 414
    iget v3, v7, Ladrh;->b:I

    .line 415
    .line 416
    or-int/2addr v3, v4

    .line 417
    iput v3, v7, Ladrh;->b:I

    .line 418
    .line 419
    invoke-virtual {v2, v6}, Laawz;->bZ(Laawz;)V

    .line 420
    .line 421
    .line 422
    add-int/lit8 v1, v1, 0x1

    .line 423
    .line 424
    goto :goto_2

    .line 425
    :cond_4
    sget-object p0, Lusz;->a:Lusz;

    .line 426
    .line 427
    invoke-virtual {p0}, Laaxe;->n()Laawz;

    .line 428
    .line 429
    .line 430
    move-result-object p0

    .line 431
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    .line 432
    .line 433
    .line 434
    move-result-object v0

    .line 435
    check-cast v0, Lutb;

    .line 436
    .line 437
    invoke-virtual {p0}, Laawz;->O()V

    .line 438
    .line 439
    .line 440
    iget-object v1, p0, Laawz;->b:Laaxe;

    .line 441
    .line 442
    check-cast v1, Lusz;

    .line 443
    .line 444
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 445
    .line 446
    .line 447
    iput-object v0, v1, Lusz;->c:Ljava/lang/Object;

    .line 448
    .line 449
    iput v5, v1, Lusz;->b:I

    .line 450
    .line 451
    invoke-virtual {p1, p0}, Laawz;->bY(Laawz;)V

    .line 452
    .line 453
    .line 454
    move v1, v4

    .line 455
    :cond_5
    return v1
.end method
