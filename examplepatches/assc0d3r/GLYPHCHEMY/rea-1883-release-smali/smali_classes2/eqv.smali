.class public final Leqv;
.super Leps;
.source "PG"

# interfaces
.implements Leph;


# static fields
.field public static final synthetic h:I = 0x0

.field private static final i:Ljava/lang/String; = "eqv"


# instance fields
.field private final j:Lj$/util/Optional;


# direct methods
.method static constructor <clinit>()V
    .locals 0

    .line 1
    return-void
.end method

.method public constructor <init>(Lepa;Lepi;Lepj;)V
    .locals 0

    .line 29
    invoke-direct {p0, p1, p2, p3}, Leps;-><init>(Lepa;Lepi;Lepj;)V

    check-cast p1, Leqb;

    iget-object p1, p1, Leqb;->e:Landroid/content/Context;

    .line 30
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    move-result-object p1

    iput-object p1, p0, Leqv;->j:Lj$/util/Optional;

    return-void
.end method

.method public constructor <init>(Lepa;Lepi;Lepj;Leql;)V
    .locals 0

    .line 1
    invoke-direct {p0, p1, p2, p3}, Leps;-><init>(Lepa;Lepi;Lepj;)V

    .line 2
    .line 3
    .line 4
    iget p2, p2, Lepi;->b:I

    .line 5
    .line 6
    const/16 p3, 0xc

    .line 7
    .line 8
    if-ne p2, p3, :cond_0

    .line 9
    .line 10
    const/4 p2, 0x1

    .line 11
    goto :goto_0

    .line 12
    :cond_0
    const/4 p2, 0x0

    .line 13
    :goto_0
    const-string p3, "Feature variant must be LEGION when legionServiceOptions is provided."

    .line 14
    .line 15
    invoke-static {p2, p3}, Lwcs;->bi(ZLjava/lang/Object;)V

    .line 16
    .line 17
    .line 18
    check-cast p1, Leqb;

    .line 19
    .line 20
    iget-object p1, p1, Leqb;->e:Landroid/content/Context;

    .line 21
    .line 22
    invoke-static {p4}, Lj$/util/Optional;->of(Ljava/lang/Object;)Lj$/util/Optional;

    .line 23
    .line 24
    .line 25
    move-result-object p1

    .line 26
    iput-object p1, p0, Leqv;->j:Lj$/util/Optional;

    .line 27
    .line 28
    return-void
.end method

.method public static h(Lemq;)Leqm;
    .locals 2

    .line 1
    if-nez p0, :cond_0

    .line 2
    .line 3
    const/4 p0, 0x0

    .line 4
    goto :goto_0

    .line 5
    :cond_0
    iget-object p0, p0, Lemq;->a:Lwyx;

    .line 6
    .line 7
    invoke-static {p0}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    new-instance v0, Leqt;

    .line 12
    .line 13
    const/4 v1, 0x0

    .line 14
    invoke-direct {v0, v1}, Leqt;-><init>(I)V

    .line 15
    .line 16
    .line 17
    invoke-interface {p0, v0}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    sget-object v0, Lwwd;->a:Lj$/util/stream/Collector;

    .line 22
    .line 23
    invoke-interface {p0, v0}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 24
    .line 25
    .line 26
    move-result-object p0

    .line 27
    check-cast p0, Ljava/util/List;

    .line 28
    .line 29
    new-instance v0, Leqm;

    .line 30
    .line 31
    invoke-static {p0}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 32
    .line 33
    .line 34
    move-result-object p0

    .line 35
    invoke-direct {v0, p0}, Leqm;-><init>(Lwyx;)V

    .line 36
    .line 37
    .line 38
    move-object p0, v0

    .line 39
    :goto_0
    return-object p0
.end method

.method public static i(Leqx;)Leqv;
    .locals 3

    .line 1
    new-instance v0, Leqv;

    .line 2
    .line 3
    iget-object v1, p0, Leqx;->a:Lepa;

    .line 4
    .line 5
    iget-object v2, p0, Leqx;->c:Lepi;

    .line 6
    .line 7
    iget-object p0, p0, Leqx;->b:Lepj;

    .line 8
    .line 9
    invoke-direct {v0, v1, v2, p0}, Leqv;-><init>(Lepa;Lepi;Lepj;)V

    .line 10
    .line 11
    .line 12
    return-object v0
.end method


# virtual methods
.method public final synthetic c(Ljava/lang/Object;Ljava/lang/Object;Leqh;)Lene;
    .locals 34

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p3

    .line 4
    .line 5
    move-object/from16 v2, p1

    .line 6
    .line 7
    check-cast v2, Lenk;

    .line 8
    .line 9
    move-object/from16 v3, p2

    .line 10
    .line 11
    check-cast v3, Leqr;

    .line 12
    .line 13
    iget-object v4, v3, Leqr;->a:Lwyx;

    .line 14
    .line 15
    invoke-static {v4}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 16
    .line 17
    .line 18
    move-result-object v5

    .line 19
    new-instance v6, Lequ;

    .line 20
    .line 21
    const/4 v7, 0x0

    .line 22
    invoke-direct {v6, v7}, Lequ;-><init>(I)V

    .line 23
    .line 24
    .line 25
    invoke-interface {v5, v6}, Lj$/util/stream/Stream;->anyMatch(Ljava/util/function/Predicate;)Z

    .line 26
    .line 27
    .line 28
    move-result v5

    .line 29
    const/4 v6, 0x3

    .line 30
    if-eqz v5, :cond_0

    .line 31
    .line 32
    iget-object v5, v0, Leqv;->c:Lepi;

    .line 33
    .line 34
    iget v5, v5, Lepi;->b:I

    .line 35
    .line 36
    const/16 v8, 0xc

    .line 37
    .line 38
    if-eq v5, v8, :cond_0

    .line 39
    .line 40
    const/4 v8, 0x7

    .line 41
    if-eq v5, v8, :cond_0

    .line 42
    .line 43
    sget-object v0, Leqv;->i:Ljava/lang/String;

    .line 44
    .line 45
    const-string v2, "Audio input is only supported for LEGION or GOOGLE_EDGETPU features"

    .line 46
    .line 47
    invoke-static {v0, v2}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 48
    .line 49
    .line 50
    invoke-interface {v1, v6}, Leqh;->a(I)V

    .line 51
    .line 52
    .line 53
    new-instance v0, Lend;

    .line 54
    .line 55
    invoke-direct {v0}, Lend;-><init>()V

    .line 56
    .line 57
    .line 58
    return-object v0

    .line 59
    :cond_0
    sget-object v5, Leoc;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 60
    .line 61
    new-instance v5, Leqq;

    .line 62
    .line 63
    invoke-direct {v5}, Ljava/lang/Object;-><init>()V

    .line 64
    .line 65
    .line 66
    invoke-virtual {v5, v7}, Leqq;->o(I)V

    .line 67
    .line 68
    .line 69
    invoke-virtual {v5, v7}, Leqq;->n(I)V

    .line 70
    .line 71
    .line 72
    invoke-virtual {v5, v7}, Leqq;->m(I)V

    .line 73
    .line 74
    .line 75
    sget-object v8, Lxed;->a:Lwyx;

    .line 76
    .line 77
    invoke-virtual {v5, v8}, Leqq;->q(Ljava/util/List;)V

    .line 78
    .line 79
    .line 80
    const/16 v8, 0x7b

    .line 81
    .line 82
    invoke-virtual {v5, v8}, Leqq;->p(I)V

    .line 83
    .line 84
    .line 85
    sget-object v8, Leox;->a:Leox;

    .line 86
    .line 87
    iput-object v8, v5, Leqq;->n:Ljava/lang/Object;

    .line 88
    .line 89
    invoke-virtual {v5}, Leqq;->t()V

    .line 90
    .line 91
    .line 92
    const/high16 v8, 0x3f800000    # 1.0f

    .line 93
    .line 94
    invoke-virtual {v5, v8}, Leqq;->r(F)V

    .line 95
    .line 96
    .line 97
    invoke-virtual {v5}, Leqq;->s()V

    .line 98
    .line 99
    .line 100
    const/4 v8, 0x0

    .line 101
    iput-object v8, v5, Leqq;->s:Ljava/lang/Object;

    .line 102
    .line 103
    iput-object v8, v5, Leqq;->o:Ljava/lang/Object;

    .line 104
    .line 105
    iget-short v9, v5, Leqq;->m:S

    .line 106
    .line 107
    or-int/lit16 v9, v9, 0x2000

    .line 108
    .line 109
    int-to-short v9, v9

    .line 110
    iput-short v9, v5, Leqq;->m:S

    .line 111
    .line 112
    iget-object v9, v3, Leqr;->q:Lera;

    .line 113
    .line 114
    if-eqz v9, :cond_1

    .line 115
    .line 116
    iget v9, v9, Lera;->a:I

    .line 117
    .line 118
    new-instance v10, Leou;

    .line 119
    .line 120
    invoke-direct {v10, v9}, Leou;-><init>(I)V

    .line 121
    .line 122
    .line 123
    iput-object v10, v5, Leqq;->s:Ljava/lang/Object;

    .line 124
    .line 125
    :cond_1
    iget-object v9, v3, Leqr;->i:Leqy;

    .line 126
    .line 127
    if-eqz v9, :cond_2

    .line 128
    .line 129
    new-instance v10, Lenm;

    .line 130
    .line 131
    invoke-direct {v10, v3, v9}, Lenm;-><init>(Leqr;Leqy;)V

    .line 132
    .line 133
    .line 134
    iput-object v10, v5, Leqq;->r:Ljava/lang/Object;

    .line 135
    .line 136
    :cond_2
    iget-object v9, v3, Leqr;->n:Ljava/io/File;

    .line 137
    .line 138
    new-instance v10, Landroid/os/Bundle;

    .line 139
    .line 140
    invoke-direct {v10}, Landroid/os/Bundle;-><init>()V

    .line 141
    .line 142
    .line 143
    sget-object v11, Leoy;->a:Leoy;

    .line 144
    .line 145
    invoke-virtual {v11, v9, v10}, Leoy;->a(Ljava/io/File;Landroid/os/Bundle;)V

    .line 146
    .line 147
    .line 148
    sget-object v9, Leoy;->b:Leoy;

    .line 149
    .line 150
    invoke-virtual {v9, v8, v10}, Leoy;->a(Ljava/io/File;Landroid/os/Bundle;)V

    .line 151
    .line 152
    .line 153
    sget-object v9, Leoy;->c:Leoy;

    .line 154
    .line 155
    invoke-virtual {v9, v8, v10}, Leoy;->a(Ljava/io/File;Landroid/os/Bundle;)V

    .line 156
    .line 157
    .line 158
    new-instance v9, Lwys;

    .line 159
    .line 160
    const/4 v11, 0x4

    .line 161
    invoke-direct {v9, v11}, Lwym;-><init>(I)V

    .line 162
    .line 163
    .line 164
    invoke-interface {v4}, Ljava/util/List;->size()I

    .line 165
    .line 166
    .line 167
    move-result v12

    .line 168
    move v13, v7

    .line 169
    :goto_0
    const/4 v14, 0x1

    .line 170
    if-ge v13, v12, :cond_4

    .line 171
    .line 172
    invoke-interface {v4, v13}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 173
    .line 174
    .line 175
    move-result-object v15

    .line 176
    check-cast v15, Leqo;

    .line 177
    .line 178
    move/from16 p1, v6

    .line 179
    .line 180
    iget v6, v15, Leqo;->d:I

    .line 181
    .line 182
    if-eqz v6, :cond_3

    .line 183
    .line 184
    iget v6, v15, Leqo;->a:I

    .line 185
    .line 186
    move-object/from16 p2, v8

    .line 187
    .line 188
    invoke-static {}, Lenz;->a()Lzye;

    .line 189
    .line 190
    .line 191
    move-result-object v8

    .line 192
    invoke-virtual {v8, v6}, Lzye;->o(I)V

    .line 193
    .line 194
    .line 195
    invoke-virtual {v8, v14}, Lzye;->p(I)V

    .line 196
    .line 197
    .line 198
    iget-object v6, v15, Leqo;->c:Landroid/graphics/Bitmap;

    .line 199
    .line 200
    invoke-static {v6}, Lwcs;->bA(Ljava/lang/Object;)V

    .line 201
    .line 202
    .line 203
    invoke-static {v6}, Lht$$ExternalSyntheticApiModelOutline0;->m(Landroid/graphics/Bitmap;)Landroid/graphics/Bitmap;

    .line 204
    .line 205
    .line 206
    move-result-object v6

    .line 207
    iput-object v6, v8, Lzye;->e:Ljava/lang/Object;

    .line 208
    .line 209
    invoke-virtual {v8}, Lzye;->q()V

    .line 210
    .line 211
    .line 212
    invoke-virtual {v8}, Lzye;->n()Lenz;

    .line 213
    .line 214
    .line 215
    move-result-object v6

    .line 216
    invoke-virtual {v9, v6}, Lwys;->h(Ljava/lang/Object;)V

    .line 217
    .line 218
    .line 219
    goto :goto_1

    .line 220
    :cond_3
    move-object/from16 p2, v8

    .line 221
    .line 222
    iget v6, v15, Leqo;->a:I

    .line 223
    .line 224
    invoke-static {}, Lenz;->a()Lzye;

    .line 225
    .line 226
    .line 227
    move-result-object v8

    .line 228
    invoke-virtual {v8, v6}, Lzye;->o(I)V

    .line 229
    .line 230
    .line 231
    invoke-virtual {v8, v7}, Lzye;->p(I)V

    .line 232
    .line 233
    .line 234
    iget-object v6, v15, Leqo;->b:Ljava/lang/String;

    .line 235
    .line 236
    iput-object v6, v8, Lzye;->d:Ljava/lang/Object;

    .line 237
    .line 238
    invoke-virtual {v8}, Lzye;->n()Lenz;

    .line 239
    .line 240
    .line 241
    move-result-object v6

    .line 242
    invoke-virtual {v9, v6}, Lwys;->h(Ljava/lang/Object;)V

    .line 243
    .line 244
    .line 245
    :goto_1
    add-int/lit8 v13, v13, 0x1

    .line 246
    .line 247
    move/from16 v6, p1

    .line 248
    .line 249
    move-object/from16 v8, p2

    .line 250
    .line 251
    goto :goto_0

    .line 252
    :cond_4
    move/from16 p1, v6

    .line 253
    .line 254
    move-object/from16 p2, v8

    .line 255
    .line 256
    invoke-virtual {v10}, Landroid/os/Bundle;->hasFileDescriptors()Z

    .line 257
    .line 258
    .line 259
    move-result v4

    .line 260
    if-eqz v4, :cond_5

    .line 261
    .line 262
    iput-object v10, v5, Leqq;->q:Ljava/lang/Object;

    .line 263
    .line 264
    :cond_5
    invoke-virtual {v9}, Lwys;->g()Lwyx;

    .line 265
    .line 266
    .line 267
    move-result-object v4

    .line 268
    invoke-static {v4}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 269
    .line 270
    .line 271
    move-result-object v4

    .line 272
    iput-object v4, v5, Leqq;->d:Lwyx;

    .line 273
    .line 274
    iget v4, v3, Leqr;->b:F

    .line 275
    .line 276
    iput v4, v5, Leqq;->a:F

    .line 277
    .line 278
    iget-short v4, v5, Leqq;->m:S

    .line 279
    .line 280
    iget v6, v3, Leqr;->c:I

    .line 281
    .line 282
    iput v6, v5, Leqq;->b:I

    .line 283
    .line 284
    or-int/lit8 v4, v4, 0x3

    .line 285
    .line 286
    int-to-short v4, v4

    .line 287
    iput-short v4, v5, Leqq;->m:S

    .line 288
    .line 289
    iget v4, v3, Leqr;->d:F

    .line 290
    .line 291
    invoke-virtual {v5, v4}, Leqq;->r(F)V

    .line 292
    .line 293
    .line 294
    iget-object v4, v3, Leqr;->e:Lwyx;

    .line 295
    .line 296
    invoke-virtual {v5, v4}, Leqq;->q(Ljava/util/List;)V

    .line 297
    .line 298
    .line 299
    iget v4, v3, Leqr;->f:I

    .line 300
    .line 301
    iput v4, v5, Leqq;->e:I

    .line 302
    .line 303
    iget-short v4, v5, Leqq;->m:S

    .line 304
    .line 305
    iget v6, v3, Leqr;->g:I

    .line 306
    .line 307
    iput v6, v5, Leqq;->f:I

    .line 308
    .line 309
    iget-boolean v6, v3, Leqr;->j:Z

    .line 310
    .line 311
    iput-boolean v6, v5, Leqq;->h:Z

    .line 312
    .line 313
    iget v6, v3, Leqr;->h:I

    .line 314
    .line 315
    iput v6, v5, Leqq;->g:I

    .line 316
    .line 317
    or-int/lit8 v4, v4, 0x3c

    .line 318
    .line 319
    int-to-short v4, v4

    .line 320
    iput-short v4, v5, Leqq;->m:S

    .line 321
    .line 322
    iget v4, v3, Leqr;->k:I

    .line 323
    .line 324
    invoke-virtual {v5, v4}, Leqq;->o(I)V

    .line 325
    .line 326
    .line 327
    iget v4, v3, Leqr;->l:I

    .line 328
    .line 329
    invoke-virtual {v5, v4}, Leqq;->n(I)V

    .line 330
    .line 331
    .line 332
    iget v4, v3, Leqr;->m:I

    .line 333
    .line 334
    invoke-virtual {v5, v4}, Leqq;->m(I)V

    .line 335
    .line 336
    .line 337
    iget v4, v3, Leqr;->o:I

    .line 338
    .line 339
    invoke-virtual {v5, v4}, Leqq;->p(I)V

    .line 340
    .line 341
    .line 342
    new-instance v4, Leox;

    .line 343
    .line 344
    invoke-direct {v4, v7}, Leox;-><init>(Z)V

    .line 345
    .line 346
    .line 347
    iput-object v4, v5, Leqq;->n:Ljava/lang/Object;

    .line 348
    .line 349
    invoke-virtual {v5}, Leqq;->t()V

    .line 350
    .line 351
    .line 352
    invoke-virtual {v5}, Leqq;->s()V

    .line 353
    .line 354
    .line 355
    iget-object v3, v3, Leqr;->r:Lerm;

    .line 356
    .line 357
    iget-object v3, v3, Lerm;->b:Lwyx;

    .line 358
    .line 359
    invoke-virtual {v3}, Lwyx;->isEmpty()Z

    .line 360
    .line 361
    .line 362
    move-result v4

    .line 363
    if-eqz v4, :cond_6

    .line 364
    .line 365
    move-object/from16 v4, p2

    .line 366
    .line 367
    goto :goto_2

    .line 368
    :cond_6
    new-instance v4, Lwys;

    .line 369
    .line 370
    invoke-direct {v4, v11}, Lwym;-><init>(I)V

    .line 371
    .line 372
    .line 373
    invoke-interface {v3}, Ljava/util/List;->size()I

    .line 374
    .line 375
    .line 376
    move-result v6

    .line 377
    if-gtz v6, :cond_1d

    .line 378
    .line 379
    invoke-virtual {v4}, Lwys;->g()Lwyx;

    .line 380
    .line 381
    .line 382
    move-result-object v3

    .line 383
    new-instance v4, Lemy;

    .line 384
    .line 385
    invoke-direct {v4, v3}, Lemy;-><init>(Ljava/util/List;)V

    .line 386
    .line 387
    .line 388
    :goto_2
    iput-object v4, v5, Leqq;->o:Ljava/lang/Object;

    .line 389
    .line 390
    iget-short v3, v5, Leqq;->m:S

    .line 391
    .line 392
    const/16 v4, 0x3fff

    .line 393
    .line 394
    if-ne v3, v4, :cond_c

    .line 395
    .line 396
    iget-object v3, v5, Leqq;->d:Lwyx;

    .line 397
    .line 398
    if-eqz v3, :cond_c

    .line 399
    .line 400
    iget-object v4, v5, Leqq;->p:Ljava/lang/Object;

    .line 401
    .line 402
    if-eqz v4, :cond_c

    .line 403
    .line 404
    new-instance v15, Leoc;

    .line 405
    .line 406
    iget v6, v5, Leqq;->a:F

    .line 407
    .line 408
    iget v8, v5, Leqq;->b:I

    .line 409
    .line 410
    iget v9, v5, Leqq;->e:I

    .line 411
    .line 412
    iget v10, v5, Leqq;->f:I

    .line 413
    .line 414
    iget-object v11, v5, Leqq;->r:Ljava/lang/Object;

    .line 415
    .line 416
    iget-boolean v12, v5, Leqq;->h:Z

    .line 417
    .line 418
    iget v13, v5, Leqq;->g:I

    .line 419
    .line 420
    iget v14, v5, Leqq;->i:I

    .line 421
    .line 422
    iget v7, v5, Leqq;->j:I

    .line 423
    .line 424
    move-object/from16 v16, v3

    .line 425
    .line 426
    iget-object v3, v5, Leqq;->q:Ljava/lang/Object;

    .line 427
    .line 428
    move-object/from16 v17, v3

    .line 429
    .line 430
    iget v3, v5, Leqq;->l:I

    .line 431
    .line 432
    move/from16 v28, v3

    .line 433
    .line 434
    iget-object v3, v5, Leqq;->n:Ljava/lang/Object;

    .line 435
    .line 436
    move-object/from16 v18, v3

    .line 437
    .line 438
    iget v3, v5, Leqq;->k:I

    .line 439
    .line 440
    move/from16 v30, v3

    .line 441
    .line 442
    iget v3, v5, Leqq;->c:F

    .line 443
    .line 444
    move/from16 v31, v3

    .line 445
    .line 446
    iget-object v3, v5, Leqq;->o:Ljava/lang/Object;

    .line 447
    .line 448
    iget-object v5, v5, Leqq;->s:Ljava/lang/Object;

    .line 449
    .line 450
    move-object/from16 v33, v5

    .line 451
    .line 452
    check-cast v33, Leou;

    .line 453
    .line 454
    move-object/from16 v32, v3

    .line 455
    .line 456
    check-cast v32, Lemy;

    .line 457
    .line 458
    move-object/from16 v29, v18

    .line 459
    .line 460
    check-cast v29, Leox;

    .line 461
    .line 462
    move-object/from16 v27, v17

    .line 463
    .line 464
    check-cast v27, Landroid/os/Bundle;

    .line 465
    .line 466
    move-object/from16 v19, v4

    .line 467
    .line 468
    check-cast v19, Lwyx;

    .line 469
    .line 470
    move/from16 v17, v6

    .line 471
    .line 472
    move/from16 v26, v7

    .line 473
    .line 474
    move/from16 v18, v8

    .line 475
    .line 476
    move/from16 v20, v9

    .line 477
    .line 478
    move/from16 v21, v10

    .line 479
    .line 480
    move-object/from16 v22, v11

    .line 481
    .line 482
    move/from16 v23, v12

    .line 483
    .line 484
    move/from16 v24, v13

    .line 485
    .line 486
    move/from16 v25, v14

    .line 487
    .line 488
    invoke-direct/range {v15 .. v33}, Leoc;-><init>(Lwyx;FILwyx;IILenn;ZIIILandroid/os/Bundle;ILeox;IFLemy;Leou;)V

    .line 489
    .line 490
    .line 491
    iget-object v3, v2, Lemk;->a:Landroid/os/IBinder;

    .line 492
    .line 493
    instance-of v3, v3, Landroid/os/Binder;

    .line 494
    .line 495
    if-eqz v3, :cond_7

    .line 496
    .line 497
    new-instance v4, Lepp;

    .line 498
    .line 499
    invoke-direct {v4, v0, v1, v15}, Lepp;-><init>(Leps;Leqh;Ljava/lang/AutoCloseable;)V

    .line 500
    .line 501
    .line 502
    move-object v1, v4

    .line 503
    :cond_7
    :try_start_0
    new-instance v4, Lenj;

    .line 504
    .line 505
    const/4 v5, 0x0

    .line 506
    invoke-direct {v4, v0, v1, v5}, Lenj;-><init>(Leqv;Leqh;I)V

    .line 507
    .line 508
    .line 509
    invoke-virtual {v2}, Lemk;->a()Landroid/os/Parcel;

    .line 510
    .line 511
    .line 512
    move-result-object v0

    .line 513
    invoke-static {v0, v15}, Lemm;->c(Landroid/os/Parcel;Landroid/os/Parcelable;)V

    .line 514
    .line 515
    .line 516
    invoke-static {v0, v4}, Lemm;->d(Landroid/os/Parcel;Landroid/os/IInterface;)V

    .line 517
    .line 518
    .line 519
    const/4 v1, 0x6

    .line 520
    invoke-virtual {v2, v1, v0}, Lemk;->A(ILandroid/os/Parcel;)Landroid/os/Parcel;

    .line 521
    .line 522
    .line 523
    move-result-object v0

    .line 524
    invoke-virtual {v0}, Landroid/os/Parcel;->readStrongBinder()Landroid/os/IBinder;

    .line 525
    .line 526
    .line 527
    move-result-object v1

    .line 528
    if-nez v1, :cond_8

    .line 529
    .line 530
    move-object/from16 v2, p2

    .line 531
    .line 532
    goto :goto_3

    .line 533
    :cond_8
    const-string v2, "com.google.android.apps.aicore.aidl.ICancellationCallback"

    .line 534
    .line 535
    invoke-interface {v1, v2}, Landroid/os/IBinder;->queryLocalInterface(Ljava/lang/String;)Landroid/os/IInterface;

    .line 536
    .line 537
    .line 538
    move-result-object v2

    .line 539
    instance-of v4, v2, Lene;

    .line 540
    .line 541
    if-eqz v4, :cond_9

    .line 542
    .line 543
    check-cast v2, Lene;

    .line 544
    .line 545
    goto :goto_3

    .line 546
    :cond_9
    new-instance v2, Lenc;

    .line 547
    .line 548
    invoke-direct {v2, v1}, Lenc;-><init>(Landroid/os/IBinder;)V

    .line 549
    .line 550
    .line 551
    :goto_3
    invoke-virtual {v0}, Landroid/os/Parcel;->recycle()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 552
    .line 553
    .line 554
    if-nez v3, :cond_a

    .line 555
    .line 556
    invoke-static {v15}, Lfhf;->q(Ljava/lang/AutoCloseable;)V

    .line 557
    .line 558
    .line 559
    :cond_a
    move-object v0, v2

    .line 560
    return-object v0

    .line 561
    :catchall_0
    move-exception v0

    .line 562
    if-nez v3, :cond_b

    .line 563
    .line 564
    invoke-static {v15}, Lfhf;->q(Ljava/lang/AutoCloseable;)V

    .line 565
    .line 566
    .line 567
    :cond_b
    throw v0

    .line 568
    :cond_c
    new-instance v0, Ljava/lang/StringBuilder;

    .line 569
    .line 570
    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    .line 571
    .line 572
    .line 573
    iget-object v1, v5, Leqq;->d:Lwyx;

    .line 574
    .line 575
    if-nez v1, :cond_d

    .line 576
    .line 577
    const-string v1, " messages"

    .line 578
    .line 579
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 580
    .line 581
    .line 582
    :cond_d
    iget-short v1, v5, Leqq;->m:S

    .line 583
    .line 584
    and-int/2addr v1, v14

    .line 585
    if-nez v1, :cond_e

    .line 586
    .line 587
    const-string v1, " temperature"

    .line 588
    .line 589
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 590
    .line 591
    .line 592
    :cond_e
    iget-short v1, v5, Leqq;->m:S

    .line 593
    .line 594
    and-int/lit8 v1, v1, 0x2

    .line 595
    .line 596
    if-nez v1, :cond_f

    .line 597
    .line 598
    const-string v1, " topK"

    .line 599
    .line 600
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 601
    .line 602
    .line 603
    :cond_f
    iget-object v1, v5, Leqq;->p:Ljava/lang/Object;

    .line 604
    .line 605
    if-nez v1, :cond_10

    .line 606
    .line 607
    const-string v1, " stopTokensList"

    .line 608
    .line 609
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 610
    .line 611
    .line 612
    :cond_10
    iget-short v1, v5, Leqq;->m:S

    .line 613
    .line 614
    and-int/2addr v1, v11

    .line 615
    if-nez v1, :cond_11

    .line 616
    .line 617
    const-string v1, " targetReplyLengthMin"

    .line 618
    .line 619
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 620
    .line 621
    .line 622
    :cond_11
    iget-short v1, v5, Leqq;->m:S

    .line 623
    .line 624
    and-int/lit8 v1, v1, 0x8

    .line 625
    .line 626
    if-nez v1, :cond_12

    .line 627
    .line 628
    const-string v1, " targetReplyLengthMax"

    .line 629
    .line 630
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 631
    .line 632
    .line 633
    :cond_12
    iget-short v1, v5, Leqq;->m:S

    .line 634
    .line 635
    and-int/lit8 v1, v1, 0x10

    .line 636
    .line 637
    if-nez v1, :cond_13

    .line 638
    .line 639
    const-string v1, " applySafetyFilter"

    .line 640
    .line 641
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 642
    .line 643
    .line 644
    :cond_13
    iget-short v1, v5, Leqq;->m:S

    .line 645
    .line 646
    and-int/lit8 v1, v1, 0x20

    .line 647
    .line 648
    if-nez v1, :cond_14

    .line 649
    .line 650
    const-string v1, " numSamples"

    .line 651
    .line 652
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 653
    .line 654
    .line 655
    :cond_14
    iget-short v1, v5, Leqq;->m:S

    .line 656
    .line 657
    and-int/lit8 v1, v1, 0x40

    .line 658
    .line 659
    if-nez v1, :cond_15

    .line 660
    .line 661
    const-string v1, " preferredImageWidth"

    .line 662
    .line 663
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 664
    .line 665
    .line 666
    :cond_15
    iget-short v1, v5, Leqq;->m:S

    .line 667
    .line 668
    and-int/lit16 v1, v1, 0x80

    .line 669
    .line 670
    if-nez v1, :cond_16

    .line 671
    .line 672
    const-string v1, " preferredImageHeight"

    .line 673
    .line 674
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 675
    .line 676
    .line 677
    :cond_16
    iget-short v1, v5, Leqq;->m:S

    .line 678
    .line 679
    and-int/lit16 v1, v1, 0x100

    .line 680
    .line 681
    if-nez v1, :cond_17

    .line 682
    .line 683
    const-string v1, " rngSeed"

    .line 684
    .line 685
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 686
    .line 687
    .line 688
    :cond_17
    iget-short v1, v5, Leqq;->m:S

    .line 689
    .line 690
    and-int/lit16 v1, v1, 0x200

    .line 691
    .line 692
    if-nez v1, :cond_18

    .line 693
    .line 694
    const-string v1, " overrideRequestKind"

    .line 695
    .line 696
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 697
    .line 698
    .line 699
    :cond_18
    iget-short v1, v5, Leqq;->m:S

    .line 700
    .line 701
    and-int/lit16 v1, v1, 0x400

    .line 702
    .line 703
    if-nez v1, :cond_19

    .line 704
    .line 705
    const-string v1, " numSoftTokens"

    .line 706
    .line 707
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 708
    .line 709
    .line 710
    :cond_19
    iget-short v1, v5, Leqq;->m:S

    .line 711
    .line 712
    and-int/lit16 v1, v1, 0x800

    .line 713
    .line 714
    if-nez v1, :cond_1a

    .line 715
    .line 716
    const-string v1, " topP"

    .line 717
    .line 718
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 719
    .line 720
    .line 721
    :cond_1a
    iget-short v1, v5, Leqq;->m:S

    .line 722
    .line 723
    and-int/lit16 v1, v1, 0x1000

    .line 724
    .line 725
    if-nez v1, :cond_1b

    .line 726
    .line 727
    const-string v1, " enableThinking"

    .line 728
    .line 729
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 730
    .line 731
    .line 732
    :cond_1b
    iget-short v1, v5, Leqq;->m:S

    .line 733
    .line 734
    and-int/lit16 v1, v1, 0x2000

    .line 735
    .line 736
    if-nez v1, :cond_1c

    .line 737
    .line 738
    const-string v1, " isInferencePrivateLoggingEnabled"

    .line 739
    .line 740
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 741
    .line 742
    .line 743
    :cond_1c
    new-instance v1, Ljava/lang/IllegalStateException;

    .line 744
    .line 745
    invoke-virtual {v0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 746
    .line 747
    .line 748
    move-result-object v0

    .line 749
    const-string v2, "Missing required properties:"

    .line 750
    .line 751
    invoke-virtual {v2, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 752
    .line 753
    .line 754
    move-result-object v0

    .line 755
    invoke-direct {v1, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 756
    .line 757
    .line 758
    throw v1

    .line 759
    :cond_1d
    move v5, v7

    .line 760
    invoke-interface {v3, v5}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 761
    .line 762
    .line 763
    move-result-object v0

    .line 764
    check-cast v0, Lerl;

    .line 765
    .line 766
    throw p2
.end method

.method public final synthetic f(Ljava/lang/Object;Lens;)Lene;
    .locals 1

    .line 1
    check-cast p1, Lenk;

    .line 2
    .line 3
    const/4 p0, 0x4

    .line 4
    invoke-virtual {p1}, Lemk;->a()Landroid/os/Parcel;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    invoke-virtual {p1, p0, v0}, Lemk;->A(ILandroid/os/Parcel;)Landroid/os/Parcel;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    invoke-virtual {p0}, Landroid/os/Parcel;->readInt()I

    .line 13
    .line 14
    .line 15
    move-result v0

    .line 16
    invoke-virtual {p0}, Landroid/os/Parcel;->recycle()V

    .line 17
    .line 18
    .line 19
    if-gtz v0, :cond_0

    .line 20
    .line 21
    sget-object p0, Leqv;->i:Ljava/lang/String;

    .line 22
    .line 23
    const-string p1, "Ignoring prepareInferenceEngine because service is older than V2"

    .line 24
    .line 25
    invoke-static {p0, p1}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 26
    .line 27
    .line 28
    const/4 p0, 0x3

    .line 29
    invoke-virtual {p2, p0}, Lens;->b(I)V

    .line 30
    .line 31
    .line 32
    new-instance p0, Lend;

    .line 33
    .line 34
    invoke-direct {p0}, Lend;-><init>()V

    .line 35
    .line 36
    .line 37
    goto :goto_1

    .line 38
    :cond_0
    invoke-virtual {p1}, Lemk;->a()Landroid/os/Parcel;

    .line 39
    .line 40
    .line 41
    move-result-object p0

    .line 42
    invoke-static {p0, p2}, Lemm;->d(Landroid/os/Parcel;Landroid/os/IInterface;)V

    .line 43
    .line 44
    .line 45
    const/4 p2, 0x5

    .line 46
    invoke-virtual {p1, p2, p0}, Lemk;->A(ILandroid/os/Parcel;)Landroid/os/Parcel;

    .line 47
    .line 48
    .line 49
    move-result-object p0

    .line 50
    invoke-virtual {p0}, Landroid/os/Parcel;->readStrongBinder()Landroid/os/IBinder;

    .line 51
    .line 52
    .line 53
    move-result-object p1

    .line 54
    if-nez p1, :cond_1

    .line 55
    .line 56
    const/4 p1, 0x0

    .line 57
    move-object p2, p1

    .line 58
    goto :goto_0

    .line 59
    :cond_1
    const-string p2, "com.google.android.apps.aicore.aidl.ICancellationCallback"

    .line 60
    .line 61
    invoke-interface {p1, p2}, Landroid/os/IBinder;->queryLocalInterface(Ljava/lang/String;)Landroid/os/IInterface;

    .line 62
    .line 63
    .line 64
    move-result-object p2

    .line 65
    instance-of v0, p2, Lene;

    .line 66
    .line 67
    if-eqz v0, :cond_2

    .line 68
    .line 69
    check-cast p2, Lene;

    .line 70
    .line 71
    goto :goto_0

    .line 72
    :cond_2
    new-instance p2, Lenc;

    .line 73
    .line 74
    invoke-direct {p2, p1}, Lenc;-><init>(Landroid/os/IBinder;)V

    .line 75
    .line 76
    .line 77
    :goto_0
    invoke-virtual {p0}, Landroid/os/Parcel;->recycle()V

    .line 78
    .line 79
    .line 80
    move-object p0, p2

    .line 81
    :goto_1
    return-object p0
.end method

.method protected final synthetic g(Lena;)Ljava/lang/Object;
    .locals 12

    .line 1
    iget-object v0, p0, Leqv;->j:Lj$/util/Optional;

    .line 2
    .line 3
    invoke-virtual {v0}, Lj$/util/Optional;->isPresent()Z

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    const/4 v2, 0x0

    .line 8
    const-string v3, "com.google.android.apps.aicore.aidl.ILLMService"

    .line 9
    .line 10
    if-eqz v1, :cond_3

    .line 11
    .line 12
    invoke-virtual {p1}, Lena;->e()I

    .line 13
    .line 14
    .line 15
    move-result v1

    .line 16
    const/4 v4, 0x7

    .line 17
    if-lt v1, v4, :cond_0

    .line 18
    .line 19
    const/4 v1, 0x1

    .line 20
    goto :goto_0

    .line 21
    :cond_0
    const/4 v1, 0x0

    .line 22
    :goto_0
    const-string v4, "LEGION feature is not supported on AICore service older than V8."

    .line 23
    .line 24
    invoke-static {v1, v4}, Lwcs;->bu(ZLjava/lang/Object;)V

    .line 25
    .line 26
    .line 27
    iget-object p0, p0, Leqv;->c:Lepi;

    .line 28
    .line 29
    invoke-virtual {p0}, Lepi;->a()Lemn;

    .line 30
    .line 31
    .line 32
    move-result-object p0

    .line 33
    invoke-virtual {v0}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 34
    .line 35
    .line 36
    move-result-object v0

    .line 37
    check-cast v0, Leql;

    .line 38
    .line 39
    iget-object v1, v0, Leql;->f:Lj$/util/Optional;

    .line 40
    .line 41
    invoke-virtual {v1}, Lj$/util/Optional;->isPresent()Z

    .line 42
    .line 43
    .line 44
    iget-object v5, v0, Leql;->c:Ljava/lang/String;

    .line 45
    .line 46
    iget-object v7, v0, Leql;->d:Ljava/lang/String;

    .line 47
    .line 48
    iget-object v0, v0, Leql;->e:Leqi;

    .line 49
    .line 50
    iget-wide v9, v0, Leqi;->a:J

    .line 51
    .line 52
    new-instance v4, Leog;

    .line 53
    .line 54
    const/4 v8, 0x0

    .line 55
    const/4 v11, 0x0

    .line 56
    const/4 v6, 0x0

    .line 57
    invoke-direct/range {v4 .. v11}, Leog;-><init>(Ljava/lang/String;ILjava/lang/String;IJLemz;)V

    .line 58
    .line 59
    .line 60
    invoke-virtual {p1}, Lemk;->a()Landroid/os/Parcel;

    .line 61
    .line 62
    .line 63
    move-result-object v0

    .line 64
    invoke-static {v0, p0}, Lemm;->c(Landroid/os/Parcel;Landroid/os/Parcelable;)V

    .line 65
    .line 66
    .line 67
    invoke-static {v0, v4}, Lemm;->c(Landroid/os/Parcel;Landroid/os/Parcelable;)V

    .line 68
    .line 69
    .line 70
    const/16 p0, 0x22

    .line 71
    .line 72
    invoke-virtual {p1, p0, v0}, Lemk;->A(ILandroid/os/Parcel;)Landroid/os/Parcel;

    .line 73
    .line 74
    .line 75
    move-result-object p0

    .line 76
    invoke-virtual {p0}, Landroid/os/Parcel;->readStrongBinder()Landroid/os/IBinder;

    .line 77
    .line 78
    .line 79
    move-result-object p1

    .line 80
    if-eqz p1, :cond_2

    .line 81
    .line 82
    invoke-interface {p1, v3}, Landroid/os/IBinder;->queryLocalInterface(Ljava/lang/String;)Landroid/os/IInterface;

    .line 83
    .line 84
    .line 85
    move-result-object v0

    .line 86
    instance-of v1, v0, Lenk;

    .line 87
    .line 88
    if-eqz v1, :cond_1

    .line 89
    .line 90
    move-object v2, v0

    .line 91
    check-cast v2, Lenk;

    .line 92
    .line 93
    goto :goto_1

    .line 94
    :cond_1
    new-instance v2, Lenk;

    .line 95
    .line 96
    invoke-direct {v2, p1}, Lenk;-><init>(Landroid/os/IBinder;)V

    .line 97
    .line 98
    .line 99
    :cond_2
    :goto_1
    invoke-virtual {p0}, Landroid/os/Parcel;->recycle()V

    .line 100
    .line 101
    .line 102
    goto :goto_3

    .line 103
    :cond_3
    iget-object p0, p0, Leqv;->c:Lepi;

    .line 104
    .line 105
    invoke-virtual {p0}, Lepi;->a()Lemn;

    .line 106
    .line 107
    .line 108
    move-result-object p0

    .line 109
    invoke-virtual {p1}, Lemk;->a()Landroid/os/Parcel;

    .line 110
    .line 111
    .line 112
    move-result-object v0

    .line 113
    invoke-static {v0, p0}, Lemm;->c(Landroid/os/Parcel;Landroid/os/Parcelable;)V

    .line 114
    .line 115
    .line 116
    const/4 p0, 0x5

    .line 117
    invoke-virtual {p1, p0, v0}, Lemk;->A(ILandroid/os/Parcel;)Landroid/os/Parcel;

    .line 118
    .line 119
    .line 120
    move-result-object p0

    .line 121
    invoke-virtual {p0}, Landroid/os/Parcel;->readStrongBinder()Landroid/os/IBinder;

    .line 122
    .line 123
    .line 124
    move-result-object p1

    .line 125
    if-eqz p1, :cond_5

    .line 126
    .line 127
    invoke-interface {p1, v3}, Landroid/os/IBinder;->queryLocalInterface(Ljava/lang/String;)Landroid/os/IInterface;

    .line 128
    .line 129
    .line 130
    move-result-object v0

    .line 131
    instance-of v1, v0, Lenk;

    .line 132
    .line 133
    if-eqz v1, :cond_4

    .line 134
    .line 135
    move-object v2, v0

    .line 136
    check-cast v2, Lenk;

    .line 137
    .line 138
    goto :goto_2

    .line 139
    :cond_4
    new-instance v2, Lenk;

    .line 140
    .line 141
    invoke-direct {v2, p1}, Lenk;-><init>(Landroid/os/IBinder;)V

    .line 142
    .line 143
    .line 144
    :cond_5
    :goto_2
    invoke-virtual {p0}, Landroid/os/Parcel;->recycle()V

    .line 145
    .line 146
    .line 147
    :goto_3
    return-object v2
.end method
