.class public final Lgkd;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lgjm;


# static fields
.field public static final synthetic a:I

.field private static final b:Lxhg;

.field private static final c:Lxaf;


# instance fields
.field private final d:Landroid/content/Context;

.field private final e:Lqhw;

.field private final f:Lactd;

.field private final g:Lactd;

.field private final h:Labso;

.field private final i:Labso;

.field private final j:Lwyx;

.field private final k:Lgkj;


# direct methods
.method static constructor <clinit>()V
    .locals 3

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/expression/candidatesupplier/ImageCandidateSupplier"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lgkd;->b:Lxhg;

    .line 8
    .line 9
    new-instance v0, Lxad;

    .line 10
    .line 11
    const/4 v1, 0x4

    .line 12
    const/4 v2, 0x1

    .line 13
    invoke-direct {v0, v1, v2}, Lxad;-><init>(IZ)V

    .line 14
    .line 15
    .line 16
    const-string v1, "image/gif"

    .line 17
    .line 18
    invoke-virtual {v0, v1}, Lxad;->h(Ljava/lang/Object;)V

    .line 19
    .line 20
    .line 21
    const-string v1, "image/png"

    .line 22
    .line 23
    invoke-virtual {v0, v1}, Lxad;->h(Ljava/lang/Object;)V

    .line 24
    .line 25
    .line 26
    const-string v1, "image/jpeg"

    .line 27
    .line 28
    invoke-virtual {v0, v1}, Lxad;->h(Ljava/lang/Object;)V

    .line 29
    .line 30
    .line 31
    const-string v1, "image/webp"

    .line 32
    .line 33
    invoke-virtual {v0, v1}, Lxad;->h(Ljava/lang/Object;)V

    .line 34
    .line 35
    .line 36
    invoke-virtual {v0}, Lxad;->g()Lxaf;

    .line 37
    .line 38
    .line 39
    move-result-object v0

    .line 40
    sput-object v0, Lgkd;->c:Lxaf;

    .line 41
    .line 42
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lqhw;Labso;Labso;Labso;Labso;Labso;Labso;Labso;Labso;Lactd;Lactd;Lgkj;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lgkd;->d:Landroid/content/Context;

    .line 5
    .line 6
    iput-object p2, p0, Lgkd;->e:Lqhw;

    .line 7
    .line 8
    iput-object p11, p0, Lgkd;->f:Lactd;

    .line 9
    .line 10
    iput-object p12, p0, Lgkd;->g:Lactd;

    .line 11
    .line 12
    iput-object p3, p0, Lgkd;->h:Labso;

    .line 13
    .line 14
    iput-object p5, p0, Lgkd;->i:Labso;

    .line 15
    .line 16
    move-object p2, p3

    .line 17
    move-object p3, p4

    .line 18
    move-object p4, p5

    .line 19
    move-object p1, p8

    .line 20
    move-object p5, p9

    .line 21
    move-object p8, p6

    .line 22
    move-object p6, p10

    .line 23
    invoke-static/range {p1 .. p8}, Lwyx;->x(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lwyx;

    .line 24
    .line 25
    .line 26
    move-result-object p1

    .line 27
    iput-object p1, p0, Lgkd;->j:Lwyx;

    .line 28
    .line 29
    iput-object p13, p0, Lgkd;->k:Lgkj;

    .line 30
    .line 31
    return-void
.end method

.method private static b(Lwyx;)Z
    .locals 2

    .line 1
    new-instance v0, Lgko;

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    invoke-direct {v0, v1}, Lgko;-><init>(I)V

    .line 5
    .line 6
    .line 7
    invoke-static {p0, v0}, Lwcs;->aF(Ljava/lang/Iterable;Lwrm;)Z

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    return p0
.end method


# virtual methods
.method public final synthetic a(Landroid/view/inputmethod/EditorInfo;Lwyx;ILgju;)Lgjl;
    .locals 17

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    move-object/from16 v2, p4

    .line 6
    .line 7
    invoke-static {}, Lskh;->a()Z

    .line 8
    .line 9
    .line 10
    move-result v3

    .line 11
    const/4 v4, 0x0

    .line 12
    if-eqz v3, :cond_16

    .line 13
    .line 14
    iget-object v3, v2, Lgju;->c:Loki;

    .line 15
    .line 16
    if-eqz v3, :cond_0

    .line 17
    .line 18
    invoke-virtual {v3}, Loki;->f()I

    .line 19
    .line 20
    .line 21
    move-result v3

    .line 22
    goto :goto_0

    .line 23
    :cond_0
    const/4 v3, 0x1

    .line 24
    :goto_0
    iget-object v6, v2, Lgju;->c:Loki;

    .line 25
    .line 26
    if-eqz v6, :cond_1

    .line 27
    .line 28
    invoke-virtual {v6}, Loki;->as()Z

    .line 29
    .line 30
    .line 31
    move-result v6

    .line 32
    if-nez v6, :cond_16

    .line 33
    .line 34
    :cond_1
    invoke-static {v3}, Lpvr;->u(I)Z

    .line 35
    .line 36
    .line 37
    move-result v6

    .line 38
    if-nez v6, :cond_16

    .line 39
    .line 40
    const/4 v6, 0x2

    .line 41
    if-eq v3, v6, :cond_16

    .line 42
    .line 43
    iget-object v3, v0, Lgkd;->f:Lactd;

    .line 44
    .line 45
    check-cast v3, Lqzt;

    .line 46
    .line 47
    invoke-virtual {v3}, Lqzt;->a()Lqzm;

    .line 48
    .line 49
    .line 50
    move-result-object v3

    .line 51
    const v6, 0x7f140975

    .line 52
    .line 53
    .line 54
    const/4 v7, 0x0

    .line 55
    invoke-virtual {v3, v6, v7}, Lcgm;->x(IZ)Z

    .line 56
    .line 57
    .line 58
    move-result v3

    .line 59
    if-eqz v3, :cond_16

    .line 60
    .line 61
    invoke-static {v1}, Lodi;->o(Landroid/view/inputmethod/EditorInfo;)Ljava/util/List;

    .line 62
    .line 63
    .line 64
    move-result-object v3

    .line 65
    invoke-interface {v3}, Ljava/util/List;->isEmpty()Z

    .line 66
    .line 67
    .line 68
    move-result v6

    .line 69
    if-nez v6, :cond_15

    .line 70
    .line 71
    sget-object v6, Lgkd;->c:Lxaf;

    .line 72
    .line 73
    invoke-virtual {v6}, Lxaf;->k()Lxfo;

    .line 74
    .line 75
    .line 76
    move-result-object v6

    .line 77
    :goto_1
    invoke-interface {v6}, Ljava/util/Iterator;->hasNext()Z

    .line 78
    .line 79
    .line 80
    move-result v8

    .line 81
    if-eqz v8, :cond_15

    .line 82
    .line 83
    invoke-interface {v6}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 84
    .line 85
    .line 86
    move-result-object v8

    .line 87
    check-cast v8, Ljava/lang/String;

    .line 88
    .line 89
    invoke-static {v8, v3}, Lsld;->f(Ljava/lang/String;Ljava/lang/Iterable;)Z

    .line 90
    .line 91
    .line 92
    move-result v8

    .line 93
    if-eqz v8, :cond_14

    .line 94
    .line 95
    invoke-static {}, Lriw;->f()Z

    .line 96
    .line 97
    .line 98
    move-result v3

    .line 99
    if-eqz v3, :cond_2

    .line 100
    .line 101
    invoke-static {}, Loaq;->g()Z

    .line 102
    .line 103
    .line 104
    move-result v3

    .line 105
    if-nez v3, :cond_2

    .line 106
    .line 107
    invoke-static {}, Loaq;->b()Z

    .line 108
    .line 109
    .line 110
    move-result v3

    .line 111
    if-eqz v3, :cond_16

    .line 112
    .line 113
    :cond_2
    invoke-static {}, Lmtq;->a()Lmsa;

    .line 114
    .line 115
    .line 116
    move-result-object v3

    .line 117
    if-nez v3, :cond_16

    .line 118
    .line 119
    iget-object v3, v0, Lgkd;->g:Lactd;

    .line 120
    .line 121
    check-cast v3, Lgjj;

    .line 122
    .line 123
    invoke-virtual {v3}, Lgjj;->a()Ljava/lang/Boolean;

    .line 124
    .line 125
    .line 126
    move-result-object v3

    .line 127
    invoke-virtual {v3}, Ljava/lang/Boolean;->booleanValue()Z

    .line 128
    .line 129
    .line 130
    move-result v3

    .line 131
    if-eqz v3, :cond_13

    .line 132
    .line 133
    invoke-static/range {p2 .. p2}, Lgkd;->b(Lwyx;)Z

    .line 134
    .line 135
    .line 136
    move-result v3

    .line 137
    if-eqz v3, :cond_13

    .line 138
    .line 139
    sget-object v3, Lgjf;->v:Lona;

    .line 140
    .line 141
    invoke-virtual {v3}, Lona;->l()Laayi;

    .line 142
    .line 143
    .line 144
    move-result-object v3

    .line 145
    check-cast v3, Lgkg;

    .line 146
    .line 147
    invoke-static {v1}, Lodi;->o(Landroid/view/inputmethod/EditorInfo;)Ljava/util/List;

    .line 148
    .line 149
    .line 150
    move-result-object v4

    .line 151
    new-instance v6, Ljava/util/LinkedHashMap;

    .line 152
    .line 153
    invoke-direct {v6}, Ljava/util/LinkedHashMap;-><init>()V

    .line 154
    .line 155
    .line 156
    iget-object v8, v0, Lgkd;->j:Lwyx;

    .line 157
    .line 158
    move v9, v7

    .line 159
    :goto_2
    move-object v10, v8

    .line 160
    check-cast v10, Lxed;

    .line 161
    .line 162
    iget v10, v10, Lxed;->d:I

    .line 163
    .line 164
    if-ge v9, v10, :cond_8

    .line 165
    .line 166
    invoke-interface {v8, v9}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 167
    .line 168
    .line 169
    move-result-object v10

    .line 170
    check-cast v10, Labso;

    .line 171
    .line 172
    invoke-interface {v10}, Labso;->get()Ljava/lang/Object;

    .line 173
    .line 174
    .line 175
    move-result-object v10

    .line 176
    check-cast v10, Lgkf;

    .line 177
    .line 178
    sget-object v11, Lxed;->a:Lwyx;

    .line 179
    .line 180
    invoke-interface {v10, v1}, Lgkf;->c(Landroid/view/inputmethod/EditorInfo;)Z

    .line 181
    .line 182
    .line 183
    move-result v12

    .line 184
    if-eqz v12, :cond_7

    .line 185
    .line 186
    invoke-static/range {p2 .. p2}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 187
    .line 188
    .line 189
    move-result-object v11

    .line 190
    invoke-static {v10}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 191
    .line 192
    .line 193
    new-instance v12, Lfum;

    .line 194
    .line 195
    const/4 v13, 0x6

    .line 196
    invoke-direct {v12, v10, v13}, Lfum;-><init>(Ljava/lang/Object;I)V

    .line 197
    .line 198
    .line 199
    invoke-interface {v11, v12}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    .line 200
    .line 201
    .line 202
    move-result-object v11

    .line 203
    sget-object v12, Lwwd;->a:Lj$/util/stream/Collector;

    .line 204
    .line 205
    invoke-interface {v11, v12}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 206
    .line 207
    .line 208
    move-result-object v11

    .line 209
    check-cast v11, Lwyx;

    .line 210
    .line 211
    invoke-interface {v10, v4, v11, v2}, Lgkf;->d(Ljava/util/List;Lwyx;Lgju;)Lwyx;

    .line 212
    .line 213
    .line 214
    move-result-object v13

    .line 215
    invoke-static {v13}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 216
    .line 217
    .line 218
    move-result-object v13

    .line 219
    invoke-interface {v10}, Lgkf;->a()Lgkh;

    .line 220
    .line 221
    .line 222
    move-result-object v14

    .line 223
    iget-object v15, v3, Lgkg;->b:Laaxu;

    .line 224
    .line 225
    invoke-interface {v15}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 226
    .line 227
    .line 228
    move-result-object v15

    .line 229
    :goto_3
    invoke-interface {v15}, Ljava/util/Iterator;->hasNext()Z

    .line 230
    .line 231
    .line 232
    move-result v16

    .line 233
    if-eqz v16, :cond_5

    .line 234
    .line 235
    invoke-interface {v15}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 236
    .line 237
    .line 238
    move-result-object v16

    .line 239
    move/from16 p3, v7

    .line 240
    .line 241
    move-object/from16 v7, v16

    .line 242
    .line 243
    check-cast v7, Lgki;

    .line 244
    .line 245
    iget v5, v7, Lgki;->c:I

    .line 246
    .line 247
    invoke-static {v5}, Lgkh;->b(I)Lgkh;

    .line 248
    .line 249
    .line 250
    move-result-object v5

    .line 251
    if-nez v5, :cond_3

    .line 252
    .line 253
    sget-object v5, Lgkh;->a:Lgkh;

    .line 254
    .line 255
    :cond_3
    if-ne v5, v14, :cond_4

    .line 256
    .line 257
    iget v5, v7, Lgki;->e:I

    .line 258
    .line 259
    goto :goto_4

    .line 260
    :cond_4
    move/from16 v7, p3

    .line 261
    .line 262
    goto :goto_3

    .line 263
    :cond_5
    move/from16 p3, v7

    .line 264
    .line 265
    const/16 v5, 0x32

    .line 266
    .line 267
    :goto_4
    int-to-long v14, v5

    .line 268
    invoke-interface {v13, v14, v15}, Lj$/util/stream/Stream;->limit(J)Lj$/util/stream/Stream;

    .line 269
    .line 270
    .line 271
    move-result-object v5

    .line 272
    invoke-interface {v5, v12}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 273
    .line 274
    .line 275
    move-result-object v5

    .line 276
    check-cast v5, Lwyx;

    .line 277
    .line 278
    invoke-virtual {v11}, Lwyx;->isEmpty()Z

    .line 279
    .line 280
    .line 281
    move-result v7

    .line 282
    if-nez v7, :cond_6

    .line 283
    .line 284
    invoke-virtual {v5}, Lwyx;->isEmpty()Z

    .line 285
    .line 286
    .line 287
    move-result v7

    .line 288
    if-eqz v7, :cond_6

    .line 289
    .line 290
    iget-object v7, v0, Lgkd;->e:Lqhw;

    .line 291
    .line 292
    sget-object v11, Lgyn;->Z:Lgyn;

    .line 293
    .line 294
    invoke-interface {v10}, Lgkf;->a()Lgkh;

    .line 295
    .line 296
    .line 297
    move-result-object v12

    .line 298
    iget v12, v12, Lgkh;->p:I

    .line 299
    .line 300
    invoke-static {v12}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 301
    .line 302
    .line 303
    move-result-object v12

    .line 304
    const/4 v13, 0x1

    .line 305
    new-array v14, v13, [Ljava/lang/Object;

    .line 306
    .line 307
    aput-object v12, v14, p3

    .line 308
    .line 309
    invoke-interface {v7, v11, v14}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 310
    .line 311
    .line 312
    :cond_6
    move-object v11, v5

    .line 313
    goto :goto_5

    .line 314
    :cond_7
    move/from16 p3, v7

    .line 315
    .line 316
    iget-object v5, v0, Lgkd;->e:Lqhw;

    .line 317
    .line 318
    sget-object v7, Lgyn;->Y:Lgyn;

    .line 319
    .line 320
    invoke-interface {v10}, Lgkf;->a()Lgkh;

    .line 321
    .line 322
    .line 323
    move-result-object v12

    .line 324
    iget v12, v12, Lgkh;->p:I

    .line 325
    .line 326
    invoke-static {v12}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 327
    .line 328
    .line 329
    move-result-object v12

    .line 330
    const/4 v13, 0x1

    .line 331
    new-array v14, v13, [Ljava/lang/Object;

    .line 332
    .line 333
    aput-object v12, v14, p3

    .line 334
    .line 335
    invoke-interface {v5, v7, v14}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 336
    .line 337
    .line 338
    :goto_5
    invoke-interface {v10}, Lgkf;->a()Lgkh;

    .line 339
    .line 340
    .line 341
    move-result-object v5

    .line 342
    invoke-interface {v6, v5, v11}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 343
    .line 344
    .line 345
    add-int/lit8 v9, v9, 0x1

    .line 346
    .line 347
    move/from16 v7, p3

    .line 348
    .line 349
    goto/16 :goto_2

    .line 350
    .line 351
    :cond_8
    move/from16 p3, v7

    .line 352
    .line 353
    invoke-static/range {p2 .. p2}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 354
    .line 355
    .line 356
    move-result-object v1

    .line 357
    new-instance v2, Lequ;

    .line 358
    .line 359
    const/16 v4, 0x12

    .line 360
    .line 361
    invoke-direct {v2, v4}, Lequ;-><init>(I)V

    .line 362
    .line 363
    .line 364
    invoke-interface {v1, v2}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    .line 365
    .line 366
    .line 367
    move-result-object v1

    .line 368
    sget-object v2, Lwwd;->a:Lj$/util/stream/Collector;

    .line 369
    .line 370
    invoke-interface {v1, v2}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 371
    .line 372
    .line 373
    move-result-object v1

    .line 374
    check-cast v1, Lwyx;

    .line 375
    .line 376
    invoke-virtual {v1}, Lwyx;->size()I

    .line 377
    .line 378
    .line 379
    move-result v4

    .line 380
    const/4 v13, 0x1

    .line 381
    if-ne v4, v13, :cond_a

    .line 382
    .line 383
    iget-object v4, v0, Lgkd;->h:Labso;

    .line 384
    .line 385
    invoke-interface {v4}, Labso;->get()Ljava/lang/Object;

    .line 386
    .line 387
    .line 388
    move-result-object v4

    .line 389
    check-cast v4, Lgje;

    .line 390
    .line 391
    sget-object v4, Lgkh;->h:Lgkh;

    .line 392
    .line 393
    invoke-interface {v6, v4}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 394
    .line 395
    .line 396
    move-result-object v4

    .line 397
    check-cast v4, Lwyx;

    .line 398
    .line 399
    iget-object v5, v0, Lgkd;->i:Labso;

    .line 400
    .line 401
    invoke-interface {v5}, Labso;->get()Ljava/lang/Object;

    .line 402
    .line 403
    .line 404
    move-result-object v5

    .line 405
    check-cast v5, Lgkf;

    .line 406
    .line 407
    invoke-interface {v5}, Lgkf;->a()Lgkh;

    .line 408
    .line 409
    .line 410
    move-result-object v5

    .line 411
    invoke-interface {v6, v5}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 412
    .line 413
    .line 414
    move-result-object v7

    .line 415
    check-cast v7, Lwyx;

    .line 416
    .line 417
    if-nez v7, :cond_9

    .line 418
    .line 419
    sget-object v1, Lxed;->a:Lwyx;

    .line 420
    .line 421
    goto :goto_6

    .line 422
    :cond_9
    invoke-static {v7}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 423
    .line 424
    .line 425
    move-result-object v8

    .line 426
    new-instance v9, Lfum;

    .line 427
    .line 428
    const/4 v10, 0x7

    .line 429
    invoke-direct {v9, v1, v10}, Lfum;-><init>(Ljava/lang/Object;I)V

    .line 430
    .line 431
    .line 432
    invoke-interface {v8, v9}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    .line 433
    .line 434
    .line 435
    move-result-object v1

    .line 436
    invoke-interface {v1, v2}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 437
    .line 438
    .line 439
    move-result-object v1

    .line 440
    check-cast v1, Lwyx;

    .line 441
    .line 442
    :goto_6
    if-eqz v4, :cond_b

    .line 443
    .line 444
    invoke-virtual {v4}, Lwyx;->isEmpty()Z

    .line 445
    .line 446
    .line 447
    move-result v4

    .line 448
    if-nez v4, :cond_b

    .line 449
    .line 450
    invoke-virtual {v1}, Lwyx;->isEmpty()Z

    .line 451
    .line 452
    .line 453
    move-result v4

    .line 454
    if-nez v4, :cond_b

    .line 455
    .line 456
    if-eqz v7, :cond_b

    .line 457
    .line 458
    invoke-static {v7}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 459
    .line 460
    .line 461
    move-result-object v4

    .line 462
    new-instance v7, Lfum;

    .line 463
    .line 464
    const/16 v8, 0x8

    .line 465
    .line 466
    invoke-direct {v7, v1, v8}, Lfum;-><init>(Ljava/lang/Object;I)V

    .line 467
    .line 468
    .line 469
    invoke-interface {v4, v7}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    .line 470
    .line 471
    .line 472
    move-result-object v1

    .line 473
    invoke-interface {v1, v2}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 474
    .line 475
    .line 476
    move-result-object v1

    .line 477
    check-cast v1, Lwyx;

    .line 478
    .line 479
    invoke-interface {v6, v5, v1}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 480
    .line 481
    .line 482
    goto :goto_7

    .line 483
    :cond_a
    invoke-virtual {v1}, Lwyx;->isEmpty()Z

    .line 484
    .line 485
    .line 486
    move-result v1

    .line 487
    if-nez v1, :cond_b

    .line 488
    .line 489
    sget-object v1, Lgkd;->b:Lxhg;

    .line 490
    .line 491
    invoke-virtual {v1}, Lxgw;->d()Lxhu;

    .line 492
    .line 493
    .line 494
    move-result-object v1

    .line 495
    check-cast v1, Lxhd;

    .line 496
    .line 497
    const/16 v4, 0x173

    .line 498
    .line 499
    const-string v5, "ImageCandidateSupplier.java"

    .line 500
    .line 501
    const-string v7, "com/google/android/apps/inputmethod/libs/expression/candidatesupplier/ImageCandidateSupplier"

    .line 502
    .line 503
    const-string v8, "getSupplierToImageCandidateMap"

    .line 504
    .line 505
    invoke-interface {v1, v7, v8, v4, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 506
    .line 507
    .line 508
    move-result-object v1

    .line 509
    check-cast v1, Lxhd;

    .line 510
    .line 511
    const-string v4, "More than one dynamic art text candidates are generated "

    .line 512
    .line 513
    invoke-interface {v1, v4}, Lxhd;->t(Ljava/lang/String;)V

    .line 514
    .line 515
    .line 516
    :cond_b
    :goto_7
    new-instance v1, Ljava/util/ArrayList;

    .line 517
    .line 518
    invoke-direct {v1}, Ljava/util/ArrayList;-><init>()V

    .line 519
    .line 520
    .line 521
    iget-object v3, v3, Lgkg;->b:Laaxu;

    .line 522
    .line 523
    invoke-interface {v3}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 524
    .line 525
    .line 526
    move-result-object v3

    .line 527
    move/from16 v4, p3

    .line 528
    .line 529
    :goto_8
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 530
    .line 531
    .line 532
    move-result v5

    .line 533
    if-eqz v5, :cond_e

    .line 534
    .line 535
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 536
    .line 537
    .line 538
    move-result-object v5

    .line 539
    check-cast v5, Lgki;

    .line 540
    .line 541
    iget v7, v5, Lgki;->c:I

    .line 542
    .line 543
    invoke-static {v7}, Lgkh;->b(I)Lgkh;

    .line 544
    .line 545
    .line 546
    move-result-object v7

    .line 547
    if-nez v7, :cond_c

    .line 548
    .line 549
    sget-object v7, Lgkh;->a:Lgkh;

    .line 550
    .line 551
    :cond_c
    iget v5, v5, Lgki;->d:I

    .line 552
    .line 553
    invoke-interface {v6, v7}, Ljava/util/Map;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 554
    .line 555
    .line 556
    move-result-object v7

    .line 557
    check-cast v7, Lwyx;

    .line 558
    .line 559
    if-eqz v7, :cond_d

    .line 560
    .line 561
    invoke-virtual {v7}, Lwyx;->isEmpty()Z

    .line 562
    .line 563
    .line 564
    move-result v8

    .line 565
    if-nez v8, :cond_d

    .line 566
    .line 567
    invoke-virtual {v7}, Lwyx;->size()I

    .line 568
    .line 569
    .line 570
    move-result v8

    .line 571
    invoke-static {v5, v8}, Ljava/lang/Math;->min(II)I

    .line 572
    .line 573
    .line 574
    move-result v5

    .line 575
    move/from16 v8, p3

    .line 576
    .line 577
    invoke-virtual {v7, v8, v5}, Lwyx;->c(II)Lwyx;

    .line 578
    .line 579
    .line 580
    move-result-object v9

    .line 581
    invoke-virtual {v1, v4, v9}, Ljava/util/ArrayList;->addAll(ILjava/util/Collection;)Z

    .line 582
    .line 583
    .line 584
    add-int/2addr v4, v5

    .line 585
    invoke-virtual {v7}, Lwyx;->size()I

    .line 586
    .line 587
    .line 588
    move-result v8

    .line 589
    invoke-virtual {v7, v5, v8}, Lwyx;->c(II)Lwyx;

    .line 590
    .line 591
    .line 592
    move-result-object v5

    .line 593
    invoke-virtual {v1, v5}, Ljava/util/ArrayList;->addAll(Ljava/util/Collection;)Z

    .line 594
    .line 595
    .line 596
    :cond_d
    const/16 p3, 0x0

    .line 597
    .line 598
    goto :goto_8

    .line 599
    :cond_e
    invoke-static {v1}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 600
    .line 601
    .line 602
    move-result-object v1

    .line 603
    new-instance v3, Lgja;

    .line 604
    .line 605
    const/4 v4, 0x4

    .line 606
    invoke-direct {v3, v4}, Lgja;-><init>(I)V

    .line 607
    .line 608
    .line 609
    invoke-static {v3}, Lswa;->n(Ljava/util/function/Function;)Ljava/util/function/Predicate;

    .line 610
    .line 611
    .line 612
    move-result-object v3

    .line 613
    invoke-interface {v1, v3}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    .line 614
    .line 615
    .line 616
    move-result-object v1

    .line 617
    invoke-interface {v1, v2}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 618
    .line 619
    .line 620
    move-result-object v1

    .line 621
    check-cast v1, Lwyx;

    .line 622
    .line 623
    invoke-virtual {v1}, Lwyx;->isEmpty()Z

    .line 624
    .line 625
    .line 626
    move-result v2

    .line 627
    if-eqz v2, :cond_f

    .line 628
    .line 629
    iget-object v0, v0, Lgkd;->e:Lqhw;

    .line 630
    .line 631
    sget-object v1, Lgyn;->aa:Lgyn;

    .line 632
    .line 633
    const/4 v8, 0x0

    .line 634
    new-array v2, v8, [Ljava/lang/Object;

    .line 635
    .line 636
    invoke-interface {v0, v1, v2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 637
    .line 638
    .line 639
    sget-object v0, Lwpr;->a:Lwpr;

    .line 640
    .line 641
    goto/16 :goto_a

    .line 642
    .line 643
    :cond_f
    const/4 v8, 0x0

    .line 644
    invoke-virtual {v1, v8}, Lwyx;->get(I)Ljava/lang/Object;

    .line 645
    .line 646
    .line 647
    move-result-object v2

    .line 648
    check-cast v2, Lgkc;

    .line 649
    .line 650
    invoke-virtual {v2}, Lgkc;->h()Lozf;

    .line 651
    .line 652
    .line 653
    move-result-object v3

    .line 654
    iget-object v3, v3, Lozf;->q:Lxri;

    .line 655
    .line 656
    sget-object v4, Lxri;->e:Lxri;

    .line 657
    .line 658
    if-eq v3, v4, :cond_10

    .line 659
    .line 660
    invoke-virtual {v2}, Lgkc;->g()Lgkh;

    .line 661
    .line 662
    .line 663
    move-result-object v3

    .line 664
    sget-object v4, Lgkh;->o:Lgkh;

    .line 665
    .line 666
    if-ne v3, v4, :cond_12

    .line 667
    .line 668
    :cond_10
    iget-object v3, v0, Lgkd;->d:Landroid/content/Context;

    .line 669
    .line 670
    invoke-static {v3}, Lowi;->b(Landroid/content/Context;)Lduw;

    .line 671
    .line 672
    .line 673
    move-result-object v4

    .line 674
    const v5, 0x7f0804e5

    .line 675
    .line 676
    .line 677
    invoke-static {v5}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 678
    .line 679
    .line 680
    move-result-object v5

    .line 681
    invoke-virtual {v4, v5}, Lduw;->g(Ljava/lang/Integer;)Ldut;

    .line 682
    .line 683
    .line 684
    move-result-object v4

    .line 685
    sget-object v5, Lowm;->a:Legb;

    .line 686
    .line 687
    invoke-virtual {v4, v5}, Ldut;->a(Legb;)Ldut;

    .line 688
    .line 689
    .line 690
    move-result-object v4

    .line 691
    iget-object v0, v0, Lgkd;->k:Lgkj;

    .line 692
    .line 693
    invoke-virtual {v4, v0}, Ldut;->a(Legb;)Ldut;

    .line 694
    .line 695
    .line 696
    move-result-object v4

    .line 697
    invoke-static {v1}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 698
    .line 699
    .line 700
    move-result-object v6

    .line 701
    new-instance v7, Lequ;

    .line 702
    .line 703
    const/16 v8, 0x11

    .line 704
    .line 705
    invoke-direct {v7, v8}, Lequ;-><init>(I)V

    .line 706
    .line 707
    .line 708
    invoke-interface {v6, v7}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    .line 709
    .line 710
    .line 711
    move-result-object v6

    .line 712
    invoke-interface {v6}, Lj$/util/stream/Stream;->findFirst()Lj$/util/Optional;

    .line 713
    .line 714
    .line 715
    move-result-object v6

    .line 716
    invoke-virtual {v6}, Lj$/util/Optional;->isPresent()Z

    .line 717
    .line 718
    .line 719
    move-result v7

    .line 720
    if-eqz v7, :cond_11

    .line 721
    .line 722
    invoke-virtual {v2}, Lgkc;->e()Ldut;

    .line 723
    .line 724
    .line 725
    move-result-object v7

    .line 726
    invoke-static {v3}, Lowi;->b(Landroid/content/Context;)Lduw;

    .line 727
    .line 728
    .line 729
    move-result-object v3

    .line 730
    invoke-virtual {v6}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 731
    .line 732
    .line 733
    move-result-object v6

    .line 734
    check-cast v6, Lgkc;

    .line 735
    .line 736
    invoke-virtual {v6}, Lgkc;->h()Lozf;

    .line 737
    .line 738
    .line 739
    move-result-object v6

    .line 740
    iget-object v6, v6, Lozf;->j:Landroid/net/Uri;

    .line 741
    .line 742
    invoke-virtual {v3, v6}, Lduw;->f(Landroid/net/Uri;)Ldut;

    .line 743
    .line 744
    .line 745
    move-result-object v3

    .line 746
    invoke-virtual {v3, v5}, Ldut;->a(Legb;)Ldut;

    .line 747
    .line 748
    .line 749
    move-result-object v3

    .line 750
    invoke-virtual {v3, v0}, Ldut;->a(Legb;)Ldut;

    .line 751
    .line 752
    .line 753
    move-result-object v0

    .line 754
    invoke-virtual {v0, v4}, Ldut;->d(Ldut;)Ldut;

    .line 755
    .line 756
    .line 757
    move-result-object v0

    .line 758
    invoke-virtual {v7, v0}, Ldut;->d(Ldut;)Ldut;

    .line 759
    .line 760
    .line 761
    goto :goto_9

    .line 762
    :cond_11
    invoke-virtual {v2}, Lgkc;->e()Ldut;

    .line 763
    .line 764
    .line 765
    move-result-object v0

    .line 766
    invoke-virtual {v0, v4}, Ldut;->d(Ldut;)Ldut;

    .line 767
    .line 768
    .line 769
    :cond_12
    :goto_9
    invoke-virtual {v2}, Lgkc;->f()Lgkb;

    .line 770
    .line 771
    .line 772
    move-result-object v0

    .line 773
    invoke-virtual {v0}, Lgkb;->g()V

    .line 774
    .line 775
    .line 776
    invoke-static {v1}, Lwrk;->h(Ljava/lang/Object;)Lwrk;

    .line 777
    .line 778
    .line 779
    move-result-object v1

    .line 780
    iput-object v1, v0, Lgkb;->a:Lwrk;

    .line 781
    .line 782
    invoke-static/range {p2 .. p2}, Lgkd;->b(Lwyx;)Z

    .line 783
    .line 784
    .line 785
    move-result v1

    .line 786
    invoke-virtual {v0, v1}, Lgkb;->f(Z)V

    .line 787
    .line 788
    .line 789
    invoke-virtual {v0}, Lgkb;->a()Lgkc;

    .line 790
    .line 791
    .line 792
    move-result-object v0

    .line 793
    invoke-static {v0}, Lwrk;->i(Ljava/lang/Object;)Lwrk;

    .line 794
    .line 795
    .line 796
    move-result-object v0

    .line 797
    goto :goto_a

    .line 798
    :cond_13
    sget-object v0, Lwpr;->a:Lwpr;

    .line 799
    .line 800
    :goto_a
    invoke-virtual {v0}, Lwrk;->e()Ljava/lang/Object;

    .line 801
    .line 802
    .line 803
    move-result-object v0

    .line 804
    move-object v4, v0

    .line 805
    check-cast v4, Lgkc;

    .line 806
    .line 807
    goto :goto_b

    .line 808
    :cond_14
    goto/16 :goto_1

    .line 809
    .line 810
    :cond_15
    iget-object v0, v1, Landroid/view/inputmethod/EditorInfo;->packageName:Ljava/lang/String;

    .line 811
    .line 812
    :cond_16
    :goto_b
    return-object v4
.end method

.method public final close()V
    .locals 0

    .line 1
    return-void
.end method
