.class public final Lkcw;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Landroid/view/ViewGroup;

.field public final b:Ljava/util/Set;

.field public final c:J

.field public d:Ljava/util/concurrent/ScheduledFuture;

.field public e:Z

.field public f:Z

.field public final synthetic g:Lkcy;

.field private final h:Ljava/util/Map;

.field private i:Z

.field private final j:Ljava/util/List;


# direct methods
.method public constructor <init>(Lkcy;Landroid/view/ViewGroup;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lkcw;->g:Lkcy;

    .line 5
    .line 6
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    new-instance p1, Ljava/util/HashMap;

    .line 10
    .line 11
    invoke-direct {p1}, Ljava/util/HashMap;-><init>()V

    .line 12
    .line 13
    .line 14
    iput-object p1, p0, Lkcw;->h:Ljava/util/Map;

    .line 15
    .line 16
    new-instance p1, Ljava/util/HashSet;

    .line 17
    .line 18
    invoke-direct {p1}, Ljava/util/HashSet;-><init>()V

    .line 19
    .line 20
    .line 21
    iput-object p1, p0, Lkcw;->b:Ljava/util/Set;

    .line 22
    .line 23
    const/4 p1, 0x0

    .line 24
    iput-boolean p1, p0, Lkcw;->e:Z

    .line 25
    .line 26
    iput-boolean p1, p0, Lkcw;->f:Z

    .line 27
    .line 28
    iput-boolean p1, p0, Lkcw;->i:Z

    .line 29
    .line 30
    new-instance p1, Ljava/util/ArrayList;

    .line 31
    .line 32
    invoke-direct {p1}, Ljava/util/ArrayList;-><init>()V

    .line 33
    .line 34
    .line 35
    iput-object p1, p0, Lkcw;->j:Ljava/util/List;

    .line 36
    .line 37
    iput-object p2, p0, Lkcw;->a:Landroid/view/ViewGroup;

    .line 38
    .line 39
    sget-object p1, Lkbm;->b:Lomh;

    .line 40
    .line 41
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 42
    .line 43
    .line 44
    move-result-object p1

    .line 45
    check-cast p1, Ljava/lang/Long;

    .line 46
    .line 47
    invoke-virtual {p1}, Ljava/lang/Long;->longValue()J

    .line 48
    .line 49
    .line 50
    move-result-wide p1

    .line 51
    iput-wide p1, p0, Lkcw;->c:J

    .line 52
    .line 53
    return-void
.end method


# virtual methods
.method public final a(Lkbl;Lwyx;)V
    .locals 2

    .line 1
    iget-object v0, p0, Lkcw;->b:Ljava/util/Set;

    .line 2
    .line 3
    invoke-interface {v0, p1}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    if-eqz v1, :cond_2

    .line 8
    .line 9
    invoke-interface {v0, p1}, Ljava/util/Set;->remove(Ljava/lang/Object;)Z

    .line 10
    .line 11
    .line 12
    iget-object v1, p0, Lkcw;->h:Ljava/util/Map;

    .line 13
    .line 14
    invoke-interface {v1, p1, p2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 15
    .line 16
    .line 17
    iget-boolean p2, p0, Lkcw;->e:Z

    .line 18
    .line 19
    if-nez p2, :cond_1

    .line 20
    .line 21
    invoke-interface {v0}, Ljava/util/Set;->isEmpty()Z

    .line 22
    .line 23
    .line 24
    move-result p1

    .line 25
    if-eqz p1, :cond_2

    .line 26
    .line 27
    iget-object p1, p0, Lkcw;->d:Ljava/util/concurrent/ScheduledFuture;

    .line 28
    .line 29
    if-eqz p1, :cond_0

    .line 30
    .line 31
    const/4 p2, 0x0

    .line 32
    invoke-interface {p1, p2}, Ljava/util/concurrent/ScheduledFuture;->cancel(Z)Z

    .line 33
    .line 34
    .line 35
    :cond_0
    invoke-virtual {p0}, Lkcw;->b()V

    .line 36
    .line 37
    .line 38
    goto :goto_0

    .line 39
    :cond_1
    iget-object p2, p0, Lkcw;->j:Ljava/util/List;

    .line 40
    .line 41
    invoke-interface {p2, p1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 42
    .line 43
    .line 44
    invoke-virtual {p0}, Lkcw;->b()V

    .line 45
    .line 46
    .line 47
    :cond_2
    :goto_0
    return-void
.end method

.method public final b()V
    .locals 28

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget-object v1, v0, Lkcw;->g:Lkcy;

    .line 4
    .line 5
    iget-object v2, v1, Lkcy;->b:Lkct;

    .line 6
    .line 7
    invoke-interface {v2}, Lkct;->am()Z

    .line 8
    .line 9
    .line 10
    move-result v3

    .line 11
    if-eqz v3, :cond_22

    .line 12
    .line 13
    sget-object v3, Lxed;->a:Lwyx;

    .line 14
    .line 15
    invoke-interface {v2}, Lkct;->ag()Lwyx;

    .line 16
    .line 17
    .line 18
    move-result-object v4

    .line 19
    new-instance v5, Ljava/util/ArrayList;

    .line 20
    .line 21
    invoke-direct {v5}, Ljava/util/ArrayList;-><init>()V

    .line 22
    .line 23
    .line 24
    invoke-interface {v4}, Ljava/util/List;->size()I

    .line 25
    .line 26
    .line 27
    move-result v6

    .line 28
    const/4 v8, 0x0

    .line 29
    :goto_0
    if-ge v8, v6, :cond_1

    .line 30
    .line 31
    invoke-interface {v4, v8}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 32
    .line 33
    .line 34
    move-result-object v9

    .line 35
    check-cast v9, Lkbl;

    .line 36
    .line 37
    iget-object v10, v0, Lkcw;->j:Ljava/util/List;

    .line 38
    .line 39
    invoke-interface {v10, v9}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 40
    .line 41
    .line 42
    move-result v10

    .line 43
    if-nez v10, :cond_0

    .line 44
    .line 45
    invoke-interface {v5, v9}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 46
    .line 47
    .line 48
    :cond_0
    add-int/lit8 v8, v8, 0x1

    .line 49
    .line 50
    goto :goto_0

    .line 51
    :cond_1
    invoke-static {v4}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 52
    .line 53
    .line 54
    move-result-object v6

    .line 55
    new-instance v8, Ljhj;

    .line 56
    .line 57
    const/16 v9, 0xa

    .line 58
    .line 59
    invoke-direct {v8, v0, v9}, Ljhj;-><init>(Ljava/lang/Object;I)V

    .line 60
    .line 61
    .line 62
    invoke-interface {v6, v8}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    .line 63
    .line 64
    .line 65
    move-result-object v6

    .line 66
    invoke-interface {v6}, Lj$/util/stream/Stream;->findFirst()Lj$/util/Optional;

    .line 67
    .line 68
    .line 69
    move-result-object v6

    .line 70
    const/4 v8, 0x0

    .line 71
    invoke-virtual {v6, v8}, Lj$/util/Optional;->orElse(Ljava/lang/Object;)Ljava/lang/Object;

    .line 72
    .line 73
    .line 74
    move-result-object v6

    .line 75
    check-cast v6, Lkbl;

    .line 76
    .line 77
    if-eqz v6, :cond_2

    .line 78
    .line 79
    iget-object v9, v0, Lkcw;->h:Ljava/util/Map;

    .line 80
    .line 81
    invoke-static {v9, v6, v3}, Lj$/util/Map$-EL;->getOrDefault(Ljava/util/Map;Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 82
    .line 83
    .line 84
    move-result-object v9

    .line 85
    check-cast v9, Lwyx;

    .line 86
    .line 87
    goto :goto_1

    .line 88
    :cond_2
    move-object v9, v3

    .line 89
    :goto_1
    invoke-virtual {v9}, Lwyx;->isEmpty()Z

    .line 90
    .line 91
    .line 92
    move-result v10

    .line 93
    if-eqz v6, :cond_3

    .line 94
    .line 95
    invoke-interface {v5, v6}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 96
    .line 97
    .line 98
    move-result v12

    .line 99
    if-eqz v12, :cond_3

    .line 100
    .line 101
    const/4 v12, 0x1

    .line 102
    goto :goto_2

    .line 103
    :cond_3
    const/4 v12, 0x0

    .line 104
    :goto_2
    if-eqz v6, :cond_4

    .line 105
    .line 106
    iget-object v13, v0, Lkcw;->b:Ljava/util/Set;

    .line 107
    .line 108
    invoke-interface {v13, v6}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 109
    .line 110
    .line 111
    move-result v13

    .line 112
    if-eqz v13, :cond_4

    .line 113
    .line 114
    const/4 v13, 0x1

    .line 115
    goto :goto_3

    .line 116
    :cond_4
    const/4 v13, 0x0

    .line 117
    :goto_3
    if-eqz v6, :cond_6

    .line 118
    .line 119
    if-nez v13, :cond_5

    .line 120
    .line 121
    if-nez v10, :cond_6

    .line 122
    .line 123
    :cond_5
    const/4 v6, 0x0

    .line 124
    goto :goto_4

    .line 125
    :cond_6
    const/4 v6, 0x1

    .line 126
    :goto_4
    if-eqz v12, :cond_7

    .line 127
    .line 128
    if-nez v10, :cond_7

    .line 129
    .line 130
    const/4 v10, 0x1

    .line 131
    goto :goto_5

    .line 132
    :cond_7
    const/4 v10, 0x0

    .line 133
    :goto_5
    move-object v14, v3

    .line 134
    const/4 v12, 0x0

    .line 135
    const/4 v13, 0x0

    .line 136
    :goto_6
    invoke-virtual {v4}, Lwyx;->size()I

    .line 137
    .line 138
    .line 139
    move-result v15

    .line 140
    const-string v8, "clipboard"

    .line 141
    .line 142
    const/16 v16, 0x0

    .line 143
    .line 144
    const-string v7, "browsing_history"

    .line 145
    .line 146
    if-ge v12, v15, :cond_b

    .line 147
    .line 148
    invoke-virtual {v4, v12}, Lwyx;->get(I)Ljava/lang/Object;

    .line 149
    .line 150
    .line 151
    move-result-object v15

    .line 152
    check-cast v15, Lkbl;

    .line 153
    .line 154
    invoke-interface {v2}, Lkct;->B()Landroid/content/Context;

    .line 155
    .line 156
    .line 157
    move-result-object v11

    .line 158
    invoke-interface {v15, v11}, Lkbl;->d(Landroid/content/Context;)Lkbh;

    .line 159
    .line 160
    .line 161
    move-result-object v11

    .line 162
    iget-object v11, v11, Lkbh;->b:Ljava/lang/String;

    .line 163
    .line 164
    invoke-virtual {v11, v7}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 165
    .line 166
    .line 167
    move-result v7

    .line 168
    if-eqz v7, :cond_8

    .line 169
    .line 170
    if-eqz v6, :cond_a

    .line 171
    .line 172
    :cond_8
    iget-object v7, v0, Lkcw;->h:Ljava/util/Map;

    .line 173
    .line 174
    invoke-static {v7, v15, v3}, Lj$/util/Map$-EL;->getOrDefault(Ljava/util/Map;Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 175
    .line 176
    .line 177
    move-result-object v7

    .line 178
    check-cast v7, Lwyx;

    .line 179
    .line 180
    invoke-virtual {v11, v8}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 181
    .line 182
    .line 183
    move-result v8

    .line 184
    if-eqz v8, :cond_9

    .line 185
    .line 186
    move-object v14, v7

    .line 187
    goto :goto_7

    .line 188
    :cond_9
    invoke-virtual {v7}, Lwyx;->size()I

    .line 189
    .line 190
    .line 191
    move-result v7

    .line 192
    add-int/2addr v13, v7

    .line 193
    :cond_a
    :goto_7
    add-int/lit8 v12, v12, 0x1

    .line 194
    .line 195
    goto :goto_6

    .line 196
    :cond_b
    rsub-int/lit8 v11, v13, 0x5

    .line 197
    .line 198
    invoke-virtual {v14}, Lwyx;->size()I

    .line 199
    .line 200
    .line 201
    move-result v12

    .line 202
    invoke-static {v11, v12}, Ljava/lang/Math;->min(II)I

    .line 203
    .line 204
    .line 205
    move-result v11

    .line 206
    const/4 v12, 0x1

    .line 207
    invoke-static {v12, v11}, Ljava/lang/Math;->max(II)I

    .line 208
    .line 209
    .line 210
    move-result v11

    .line 211
    new-instance v12, Lwys;

    .line 212
    .line 213
    const/4 v13, 0x4

    .line 214
    invoke-direct {v12, v13}, Lwym;-><init>(I)V

    .line 215
    .line 216
    .line 217
    iget-object v13, v0, Lkcw;->a:Landroid/view/ViewGroup;

    .line 218
    .line 219
    move-object v14, v2

    .line 220
    check-cast v14, Lkcb;

    .line 221
    .line 222
    iget-object v15, v14, Lkcb;->p:Lkbp;

    .line 223
    .line 224
    move/from16 v18, v6

    .line 225
    .line 226
    invoke-virtual {v13}, Landroid/view/ViewGroup;->getContext()Landroid/content/Context;

    .line 227
    .line 228
    .line 229
    move-result-object v6

    .line 230
    move/from16 v19, v10

    .line 231
    .line 232
    iget-object v10, v15, Lkbp;->b:Lwyx;

    .line 233
    .line 234
    invoke-virtual {v10}, Lwyx;->isEmpty()Z

    .line 235
    .line 236
    .line 237
    move-result v10

    .line 238
    move/from16 v20, v10

    .line 239
    .line 240
    const-string v10, ""

    .line 241
    .line 242
    if-eqz v20, :cond_c

    .line 243
    .line 244
    move-object/from16 v22, v1

    .line 245
    .line 246
    move-object/from16 v20, v2

    .line 247
    .line 248
    move-object/from16 v24, v5

    .line 249
    .line 250
    move-object/from16 v23, v13

    .line 251
    .line 252
    move-object/from16 v21, v14

    .line 253
    .line 254
    move/from16 v5, v16

    .line 255
    .line 256
    const/4 v6, 0x0

    .line 257
    goto :goto_8

    .line 258
    :cond_c
    move-object/from16 v20, v2

    .line 259
    .line 260
    iget-object v2, v15, Lkbp;->b:Lwyx;

    .line 261
    .line 262
    invoke-static {v2}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 263
    .line 264
    .line 265
    move-result-object v2

    .line 266
    move-object/from16 v21, v14

    .line 267
    .line 268
    new-instance v14, Livj;

    .line 269
    .line 270
    move-object/from16 v22, v1

    .line 271
    .line 272
    const/16 v1, 0x12

    .line 273
    .line 274
    invoke-direct {v14, v6, v1}, Livj;-><init>(Ljava/lang/Object;I)V

    .line 275
    .line 276
    .line 277
    invoke-interface {v2, v14}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 278
    .line 279
    .line 280
    move-result-object v1

    .line 281
    sget-object v2, Lwwd;->a:Lj$/util/stream/Collector;

    .line 282
    .line 283
    invoke-interface {v1, v2}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 284
    .line 285
    .line 286
    move-result-object v1

    .line 287
    check-cast v1, Lwyx;

    .line 288
    .line 289
    invoke-virtual {v6}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 290
    .line 291
    .line 292
    move-result-object v14

    .line 293
    invoke-virtual {v14}, Landroid/content/res/Resources;->getConfiguration()Landroid/content/res/Configuration;

    .line 294
    .line 295
    .line 296
    move-result-object v14

    .line 297
    iget-object v14, v14, Landroid/content/res/Configuration;->locale:Ljava/util/Locale;

    .line 298
    .line 299
    invoke-static {v14}, Lk$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/Locale;)Landroid/icu/text/ListFormatter;

    .line 300
    .line 301
    .line 302
    move-result-object v14

    .line 303
    invoke-static {v14, v1}, Lk$$ExternalSyntheticApiModelOutline1;->m(Landroid/icu/text/ListFormatter;Ljava/util/Collection;)Ljava/lang/String;

    .line 304
    .line 305
    .line 306
    move-result-object v1

    .line 307
    move-object/from16 v17, v1

    .line 308
    .line 309
    const/4 v14, 0x1

    .line 310
    new-array v1, v14, [Ljava/lang/Object;

    .line 311
    .line 312
    aput-object v17, v1, v16

    .line 313
    .line 314
    const v14, 0x7f140669

    .line 315
    .line 316
    .line 317
    invoke-virtual {v6, v14, v1}, Landroid/content/Context;->getString(I[Ljava/lang/Object;)Ljava/lang/String;

    .line 318
    .line 319
    .line 320
    move-result-object v1

    .line 321
    new-instance v6, Lkbi;

    .line 322
    .line 323
    iget-object v14, v15, Lkbp;->b:Lwyx;

    .line 324
    .line 325
    invoke-static {v14}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 326
    .line 327
    .line 328
    move-result-object v14

    .line 329
    move-object/from16 v23, v13

    .line 330
    .line 331
    new-instance v13, Lkdb;

    .line 332
    .line 333
    move-object/from16 v24, v5

    .line 334
    .line 335
    const/4 v5, 0x1

    .line 336
    invoke-direct {v13, v5}, Lkdb;-><init>(I)V

    .line 337
    .line 338
    .line 339
    invoke-interface {v14, v13}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 340
    .line 341
    .line 342
    move-result-object v5

    .line 343
    invoke-interface {v5, v2}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 344
    .line 345
    .line 346
    move-result-object v2

    .line 347
    check-cast v2, Lwyx;

    .line 348
    .line 349
    move/from16 v5, v16

    .line 350
    .line 351
    new-array v13, v5, [Ljava/lang/String;

    .line 352
    .line 353
    invoke-virtual {v2, v13}, Lwyn;->toArray([Ljava/lang/Object;)[Ljava/lang/Object;

    .line 354
    .line 355
    .line 356
    move-result-object v2

    .line 357
    check-cast v2, [Ljava/lang/String;

    .line 358
    .line 359
    new-instance v13, Lkdk;

    .line 360
    .line 361
    invoke-direct {v13, v1, v15, v2}, Lkdk;-><init>(Ljava/lang/String;Lqtc;[Ljava/lang/String;)V

    .line 362
    .line 363
    .line 364
    invoke-direct {v6, v13, v10}, Lkbi;-><init>(Lkbk;Ljava/lang/String;)V

    .line 365
    .line 366
    .line 367
    :goto_8
    if-eqz v6, :cond_d

    .line 368
    .line 369
    new-instance v1, Lkcf;

    .line 370
    .line 371
    const-string v2, "permission_banner"

    .line 372
    .line 373
    invoke-direct {v1, v6, v5, v5, v2}, Lkcf;-><init>(Lkbi;IILjava/lang/String;)V

    .line 374
    .line 375
    .line 376
    invoke-virtual {v12, v1}, Lwys;->h(Ljava/lang/Object;)V

    .line 377
    .line 378
    .line 379
    :cond_d
    new-instance v1, Lkbi;

    .line 380
    .line 381
    invoke-virtual/range {v23 .. v23}, Landroid/view/ViewGroup;->getContext()Landroid/content/Context;

    .line 382
    .line 383
    .line 384
    move-result-object v2

    .line 385
    const v6, 0x7f140694

    .line 386
    .line 387
    .line 388
    invoke-virtual {v2, v6}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 389
    .line 390
    .line 391
    move-result-object v2

    .line 392
    new-instance v6, Lkdf;

    .line 393
    .line 394
    const/4 v13, 0x0

    .line 395
    invoke-direct {v6, v2, v5, v13}, Lkdf;-><init>(Ljava/lang/String;ZLandroid/view/View$OnClickListener;)V

    .line 396
    .line 397
    .line 398
    const-string v2, "suggested"

    .line 399
    .line 400
    invoke-direct {v1, v6, v2}, Lkbi;-><init>(Lkbk;Ljava/lang/String;)V

    .line 401
    .line 402
    .line 403
    new-instance v6, Lkcf;

    .line 404
    .line 405
    invoke-direct {v6, v1, v5, v5, v2}, Lkcf;-><init>(Lkbi;IILjava/lang/String;)V

    .line 406
    .line 407
    .line 408
    invoke-virtual {v12, v6}, Lwys;->h(Ljava/lang/Object;)V

    .line 409
    .line 410
    .line 411
    const/4 v1, 0x0

    .line 412
    const/4 v2, 0x0

    .line 413
    :goto_9
    invoke-virtual {v4}, Lwyx;->size()I

    .line 414
    .line 415
    .line 416
    move-result v5

    .line 417
    if-ge v1, v5, :cond_11

    .line 418
    .line 419
    invoke-virtual {v4, v1}, Lwyx;->get(I)Ljava/lang/Object;

    .line 420
    .line 421
    .line 422
    move-result-object v5

    .line 423
    check-cast v5, Lkbl;

    .line 424
    .line 425
    invoke-interface/range {v20 .. v20}, Lkct;->B()Landroid/content/Context;

    .line 426
    .line 427
    .line 428
    move-result-object v6

    .line 429
    invoke-interface {v5, v6}, Lkbl;->d(Landroid/content/Context;)Lkbh;

    .line 430
    .line 431
    .line 432
    move-result-object v6

    .line 433
    iget-object v6, v6, Lkbh;->b:Ljava/lang/String;

    .line 434
    .line 435
    invoke-virtual {v6, v7}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 436
    .line 437
    .line 438
    move-result v13

    .line 439
    if-eqz v13, :cond_e

    .line 440
    .line 441
    if-eqz v18, :cond_10

    .line 442
    .line 443
    :cond_e
    iget-object v13, v0, Lkcw;->h:Ljava/util/Map;

    .line 444
    .line 445
    invoke-static {v13, v5, v3}, Lj$/util/Map$-EL;->getOrDefault(Ljava/util/Map;Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 446
    .line 447
    .line 448
    move-result-object v5

    .line 449
    check-cast v5, Lwyx;

    .line 450
    .line 451
    invoke-virtual {v6, v8}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 452
    .line 453
    .line 454
    move-result v6

    .line 455
    if-eqz v6, :cond_f

    .line 456
    .line 457
    invoke-virtual {v5}, Lwyx;->size()I

    .line 458
    .line 459
    .line 460
    move-result v5

    .line 461
    invoke-static {v11, v5}, Ljava/lang/Math;->min(II)I

    .line 462
    .line 463
    .line 464
    move-result v5

    .line 465
    goto :goto_a

    .line 466
    :cond_f
    invoke-virtual {v5}, Lwyx;->size()I

    .line 467
    .line 468
    .line 469
    move-result v5

    .line 470
    :goto_a
    add-int/2addr v2, v5

    .line 471
    :cond_10
    add-int/lit8 v1, v1, 0x1

    .line 472
    .line 473
    goto :goto_9

    .line 474
    :cond_11
    const-string v1, "nesta"

    .line 475
    .line 476
    if-eqz v19, :cond_12

    .line 477
    .line 478
    invoke-interface {v9}, Ljava/util/List;->size()I

    .line 479
    .line 480
    .line 481
    move-result v5

    .line 482
    const/4 v6, 0x0

    .line 483
    const/4 v13, 0x0

    .line 484
    :goto_b
    if-ge v6, v5, :cond_13

    .line 485
    .line 486
    invoke-interface {v9, v6}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 487
    .line 488
    .line 489
    move-result-object v14

    .line 490
    check-cast v14, Lkbi;

    .line 491
    .line 492
    new-instance v15, Lkcf;

    .line 493
    .line 494
    invoke-direct {v15, v14, v13, v2, v1}, Lkcf;-><init>(Lkbi;IILjava/lang/String;)V

    .line 495
    .line 496
    .line 497
    invoke-virtual {v12, v15}, Lwys;->h(Ljava/lang/Object;)V

    .line 498
    .line 499
    .line 500
    add-int/lit8 v6, v6, 0x1

    .line 501
    .line 502
    add-int/lit8 v13, v13, 0x1

    .line 503
    .line 504
    goto :goto_b

    .line 505
    :cond_12
    const/4 v13, 0x0

    .line 506
    :cond_13
    invoke-interface/range {v24 .. v24}, Ljava/util/List;->size()I

    .line 507
    .line 508
    .line 509
    move-result v5

    .line 510
    const/4 v6, 0x0

    .line 511
    :goto_c
    if-ge v6, v5, :cond_18

    .line 512
    .line 513
    move-object/from16 v9, v24

    .line 514
    .line 515
    invoke-interface {v9, v6}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 516
    .line 517
    .line 518
    move-result-object v14

    .line 519
    check-cast v14, Lkbl;

    .line 520
    .line 521
    invoke-interface/range {v20 .. v20}, Lkct;->B()Landroid/content/Context;

    .line 522
    .line 523
    .line 524
    move-result-object v15

    .line 525
    invoke-interface {v14, v15}, Lkbl;->d(Landroid/content/Context;)Lkbh;

    .line 526
    .line 527
    .line 528
    move-result-object v15

    .line 529
    iget-object v15, v15, Lkbh;->b:Ljava/lang/String;

    .line 530
    .line 531
    invoke-virtual {v15, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 532
    .line 533
    .line 534
    move-result v19

    .line 535
    if-nez v19, :cond_16

    .line 536
    .line 537
    invoke-virtual {v15, v7}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 538
    .line 539
    .line 540
    move-result v19

    .line 541
    if-eqz v19, :cond_14

    .line 542
    .line 543
    if-eqz v18, :cond_16

    .line 544
    .line 545
    :cond_14
    move-object/from16 v19, v1

    .line 546
    .line 547
    iget-object v1, v0, Lkcw;->h:Ljava/util/Map;

    .line 548
    .line 549
    invoke-static {v1, v14, v3}, Lj$/util/Map$-EL;->getOrDefault(Ljava/util/Map;Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 550
    .line 551
    .line 552
    move-result-object v1

    .line 553
    check-cast v1, Lwyx;

    .line 554
    .line 555
    invoke-virtual {v15, v8}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 556
    .line 557
    .line 558
    move-result v14

    .line 559
    if-eqz v14, :cond_15

    .line 560
    .line 561
    invoke-virtual {v1}, Lwyx;->size()I

    .line 562
    .line 563
    .line 564
    move-result v14

    .line 565
    invoke-static {v11, v14}, Ljava/lang/Math;->min(II)I

    .line 566
    .line 567
    .line 568
    move-result v14

    .line 569
    move/from16 v24, v5

    .line 570
    .line 571
    const/4 v5, 0x0

    .line 572
    invoke-virtual {v1, v5, v14}, Lwyx;->c(II)Lwyx;

    .line 573
    .line 574
    .line 575
    move-result-object v1

    .line 576
    goto :goto_d

    .line 577
    :cond_15
    move/from16 v24, v5

    .line 578
    .line 579
    :goto_d
    invoke-virtual {v1}, Lwyx;->size()I

    .line 580
    .line 581
    .line 582
    move-result v5

    .line 583
    const/4 v14, 0x0

    .line 584
    :goto_e
    if-ge v14, v5, :cond_17

    .line 585
    .line 586
    move/from16 v25, v5

    .line 587
    .line 588
    new-instance v5, Lkcf;

    .line 589
    .line 590
    invoke-virtual {v1, v14}, Lwyx;->get(I)Ljava/lang/Object;

    .line 591
    .line 592
    .line 593
    move-result-object v26

    .line 594
    move-object/from16 v27, v1

    .line 595
    .line 596
    move-object/from16 v1, v26

    .line 597
    .line 598
    check-cast v1, Lkbi;

    .line 599
    .line 600
    invoke-direct {v5, v1, v13, v2, v15}, Lkcf;-><init>(Lkbi;IILjava/lang/String;)V

    .line 601
    .line 602
    .line 603
    invoke-virtual {v12, v5}, Lwys;->h(Ljava/lang/Object;)V

    .line 604
    .line 605
    .line 606
    add-int/lit8 v13, v13, 0x1

    .line 607
    .line 608
    add-int/lit8 v14, v14, 0x1

    .line 609
    .line 610
    move/from16 v5, v25

    .line 611
    .line 612
    move-object/from16 v1, v27

    .line 613
    .line 614
    goto :goto_e

    .line 615
    :cond_16
    move-object/from16 v19, v1

    .line 616
    .line 617
    move/from16 v24, v5

    .line 618
    .line 619
    :cond_17
    add-int/lit8 v6, v6, 0x1

    .line 620
    .line 621
    move-object/from16 v1, v19

    .line 622
    .line 623
    move/from16 v5, v24

    .line 624
    .line 625
    move-object/from16 v24, v9

    .line 626
    .line 627
    goto :goto_c

    .line 628
    :cond_18
    iget-object v1, v0, Lkcw;->j:Ljava/util/List;

    .line 629
    .line 630
    invoke-interface {v1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 631
    .line 632
    .line 633
    move-result-object v1

    .line 634
    :goto_f
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 635
    .line 636
    .line 637
    move-result v5

    .line 638
    if-eqz v5, :cond_1c

    .line 639
    .line 640
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 641
    .line 642
    .line 643
    move-result-object v5

    .line 644
    check-cast v5, Lkbl;

    .line 645
    .line 646
    invoke-interface/range {v20 .. v20}, Lkct;->B()Landroid/content/Context;

    .line 647
    .line 648
    .line 649
    move-result-object v6

    .line 650
    invoke-interface {v5, v6}, Lkbl;->d(Landroid/content/Context;)Lkbh;

    .line 651
    .line 652
    .line 653
    move-result-object v6

    .line 654
    iget-object v6, v6, Lkbh;->b:Ljava/lang/String;

    .line 655
    .line 656
    invoke-virtual {v6, v7}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 657
    .line 658
    .line 659
    move-result v9

    .line 660
    if-eqz v9, :cond_19

    .line 661
    .line 662
    if-eqz v18, :cond_1b

    .line 663
    .line 664
    :cond_19
    iget-object v9, v0, Lkcw;->h:Ljava/util/Map;

    .line 665
    .line 666
    invoke-static {v9, v5, v3}, Lj$/util/Map$-EL;->getOrDefault(Ljava/util/Map;Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 667
    .line 668
    .line 669
    move-result-object v5

    .line 670
    check-cast v5, Lwyx;

    .line 671
    .line 672
    invoke-virtual {v6, v8}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 673
    .line 674
    .line 675
    move-result v9

    .line 676
    if-eqz v9, :cond_1a

    .line 677
    .line 678
    invoke-virtual {v5}, Lwyx;->size()I

    .line 679
    .line 680
    .line 681
    move-result v9

    .line 682
    invoke-static {v11, v9}, Ljava/lang/Math;->min(II)I

    .line 683
    .line 684
    .line 685
    move-result v9

    .line 686
    const/4 v14, 0x0

    .line 687
    invoke-virtual {v5, v14, v9}, Lwyx;->c(II)Lwyx;

    .line 688
    .line 689
    .line 690
    move-result-object v5

    .line 691
    :cond_1a
    invoke-virtual {v5}, Lwyx;->size()I

    .line 692
    .line 693
    .line 694
    move-result v9

    .line 695
    const/4 v14, 0x0

    .line 696
    :goto_10
    if-ge v14, v9, :cond_1b

    .line 697
    .line 698
    new-instance v15, Lkcf;

    .line 699
    .line 700
    invoke-virtual {v5, v14}, Lwyx;->get(I)Ljava/lang/Object;

    .line 701
    .line 702
    .line 703
    move-result-object v19

    .line 704
    move-object/from16 v24, v1

    .line 705
    .line 706
    move-object/from16 v1, v19

    .line 707
    .line 708
    check-cast v1, Lkbi;

    .line 709
    .line 710
    invoke-direct {v15, v1, v13, v2, v6}, Lkcf;-><init>(Lkbi;IILjava/lang/String;)V

    .line 711
    .line 712
    .line 713
    invoke-virtual {v12, v15}, Lwys;->h(Ljava/lang/Object;)V

    .line 714
    .line 715
    .line 716
    add-int/lit8 v13, v13, 0x1

    .line 717
    .line 718
    add-int/lit8 v14, v14, 0x1

    .line 719
    .line 720
    move-object/from16 v1, v24

    .line 721
    .line 722
    goto :goto_10

    .line 723
    :cond_1b
    move-object/from16 v24, v1

    .line 724
    .line 725
    move-object/from16 v1, v24

    .line 726
    .line 727
    goto :goto_f

    .line 728
    :cond_1c
    iget-boolean v1, v0, Lkcw;->e:Z

    .line 729
    .line 730
    if-eqz v1, :cond_1d

    .line 731
    .line 732
    iget-object v1, v0, Lkcw;->b:Ljava/util/Set;

    .line 733
    .line 734
    invoke-interface {v1}, Ljava/util/Set;->isEmpty()Z

    .line 735
    .line 736
    .line 737
    move-result v1

    .line 738
    if-nez v1, :cond_1d

    .line 739
    .line 740
    move-object/from16 v1, v23

    .line 741
    .line 742
    const/4 v5, 0x1

    .line 743
    invoke-static {v1, v5}, Lkcy;->c(Landroid/view/ViewGroup;Z)Lkcf;

    .line 744
    .line 745
    .line 746
    move-result-object v2

    .line 747
    invoke-virtual {v12, v2}, Lwys;->h(Ljava/lang/Object;)V

    .line 748
    .line 749
    .line 750
    goto :goto_11

    .line 751
    :cond_1d
    move-object/from16 v1, v23

    .line 752
    .line 753
    :goto_11
    invoke-interface/range {v20 .. v20}, Lkct;->J()Lcom/google/android/apps/inputmethod/libs/superinsert/impl/SuperInsertKeyboard;

    .line 754
    .line 755
    .line 756
    move-result-object v2

    .line 757
    invoke-virtual {v2}, Lcom/google/android/apps/inputmethod/libs/superinsert/impl/SuperInsertKeyboard;->J()Z

    .line 758
    .line 759
    .line 760
    move-result v2

    .line 761
    if-eqz v2, :cond_1e

    .line 762
    .line 763
    new-instance v2, Lkcf;

    .line 764
    .line 765
    new-instance v3, Lkbi;

    .line 766
    .line 767
    new-instance v5, Lkdf;

    .line 768
    .line 769
    const-string v6, "Search in types"

    .line 770
    .line 771
    const/4 v13, 0x0

    .line 772
    const/4 v14, 0x0

    .line 773
    invoke-direct {v5, v6, v14, v13}, Lkdf;-><init>(Ljava/lang/String;ZLandroid/view/View$OnClickListener;)V

    .line 774
    .line 775
    .line 776
    invoke-direct {v3, v5, v10}, Lkbi;-><init>(Lkbk;Ljava/lang/String;)V

    .line 777
    .line 778
    .line 779
    const-string v5, "search_in_types"

    .line 780
    .line 781
    invoke-direct {v2, v3, v14, v14, v5}, Lkcf;-><init>(Lkbi;IILjava/lang/String;)V

    .line 782
    .line 783
    .line 784
    invoke-virtual {v12, v2}, Lwys;->h(Ljava/lang/Object;)V

    .line 785
    .line 786
    .line 787
    invoke-interface {v4}, Ljava/util/List;->size()I

    .line 788
    .line 789
    .line 790
    move-result v2

    .line 791
    const/4 v3, 0x0

    .line 792
    :goto_12
    if-ge v3, v2, :cond_1e

    .line 793
    .line 794
    invoke-interface {v4, v3}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 795
    .line 796
    .line 797
    move-result-object v5

    .line 798
    check-cast v5, Lkbl;

    .line 799
    .line 800
    move-object/from16 v6, v22

    .line 801
    .line 802
    invoke-virtual {v6, v5, v1}, Lkcy;->b(Lkbl;Landroid/view/ViewGroup;)Lkcf;

    .line 803
    .line 804
    .line 805
    move-result-object v5

    .line 806
    invoke-virtual {v12, v5}, Lwys;->h(Ljava/lang/Object;)V

    .line 807
    .line 808
    .line 809
    add-int/lit8 v3, v3, 0x1

    .line 810
    .line 811
    goto :goto_12

    .line 812
    :cond_1e
    invoke-interface/range {v20 .. v20}, Lkct;->J()Lcom/google/android/apps/inputmethod/libs/superinsert/impl/SuperInsertKeyboard;

    .line 813
    .line 814
    .line 815
    move-result-object v2

    .line 816
    invoke-virtual {v2}, Lcom/google/android/apps/inputmethod/libs/superinsert/impl/SuperInsertKeyboard;->K()Z

    .line 817
    .line 818
    .line 819
    move-result v2

    .line 820
    if-eqz v2, :cond_1f

    .line 821
    .line 822
    invoke-virtual {v1}, Landroid/view/ViewGroup;->getContext()Landroid/content/Context;

    .line 823
    .line 824
    .line 825
    move-result-object v1

    .line 826
    new-instance v2, Lkcf;

    .line 827
    .line 828
    new-instance v3, Lkbi;

    .line 829
    .line 830
    const v4, 0x7f1410c7

    .line 831
    .line 832
    .line 833
    invoke-virtual {v1, v4}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 834
    .line 835
    .line 836
    move-result-object v1

    .line 837
    new-instance v4, Lkdf;

    .line 838
    .line 839
    const/4 v5, 0x0

    .line 840
    const/4 v13, 0x0

    .line 841
    invoke-direct {v4, v1, v5, v13}, Lkdf;-><init>(Ljava/lang/String;ZLandroid/view/View$OnClickListener;)V

    .line 842
    .line 843
    .line 844
    const-string v1, "tools"

    .line 845
    .line 846
    invoke-direct {v3, v4, v1}, Lkbi;-><init>(Lkbk;Ljava/lang/String;)V

    .line 847
    .line 848
    .line 849
    invoke-direct {v2, v3, v5, v5, v1}, Lkcf;-><init>(Lkbi;IILjava/lang/String;)V

    .line 850
    .line 851
    .line 852
    invoke-virtual {v12, v2}, Lwys;->h(Ljava/lang/Object;)V

    .line 853
    .line 854
    .line 855
    move-object/from16 v2, v21

    .line 856
    .line 857
    iget-object v1, v2, Lkcb;->l:Lkbx;

    .line 858
    .line 859
    new-instance v3, Lkcf;

    .line 860
    .line 861
    move-object/from16 v4, v20

    .line 862
    .line 863
    invoke-interface {v4, v1}, Lkct;->H(Lkbl;)Lkbf;

    .line 864
    .line 865
    .line 866
    move-result-object v6

    .line 867
    invoke-virtual {v1}, Lkbx;->a()Landroid/view/View;

    .line 868
    .line 869
    .line 870
    iget-object v7, v1, Lkbx;->d:Lkbv;

    .line 871
    .line 872
    iput-object v6, v7, Lkbv;->c:Lkbf;

    .line 873
    .line 874
    const-string v6, "entry_point"

    .line 875
    .line 876
    iget-object v1, v1, Lkbx;->c:Lkbi;

    .line 877
    .line 878
    invoke-direct {v3, v1, v5, v5, v6}, Lkcf;-><init>(Lkbi;IILjava/lang/String;)V

    .line 879
    .line 880
    .line 881
    invoke-virtual {v12, v3}, Lwys;->h(Ljava/lang/Object;)V

    .line 882
    .line 883
    .line 884
    goto :goto_13

    .line 885
    :cond_1f
    move-object/from16 v4, v20

    .line 886
    .line 887
    move-object/from16 v2, v21

    .line 888
    .line 889
    :goto_13
    invoke-virtual {v12}, Lwys;->g()Lwyx;

    .line 890
    .line 891
    .line 892
    move-result-object v1

    .line 893
    iget-boolean v3, v0, Lkcw;->i:Z

    .line 894
    .line 895
    if-eqz v3, :cond_20

    .line 896
    .line 897
    invoke-interface {v4, v1}, Lkct;->al(Lwyx;)V

    .line 898
    .line 899
    .line 900
    goto :goto_14

    .line 901
    :cond_20
    invoke-interface {v4, v1}, Lkct;->ak(Lwyx;)V

    .line 902
    .line 903
    .line 904
    :goto_14
    invoke-interface {v4}, Lkct;->J()Lcom/google/android/apps/inputmethod/libs/superinsert/impl/SuperInsertKeyboard;

    .line 905
    .line 906
    .line 907
    move-result-object v3

    .line 908
    const/4 v13, 0x0

    .line 909
    invoke-virtual {v3, v13}, Lcom/google/android/apps/inputmethod/libs/superinsert/impl/SuperInsertKeyboard;->G(Lkbl;)V

    .line 910
    .line 911
    .line 912
    iget-object v2, v2, Lkcb;->l:Lkbx;

    .line 913
    .line 914
    iget-object v2, v2, Lkbx;->d:Lkbv;

    .line 915
    .line 916
    if-eqz v2, :cond_21

    .line 917
    .line 918
    invoke-static {v1}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 919
    .line 920
    .line 921
    move-result-object v1

    .line 922
    new-instance v3, Lkam;

    .line 923
    .line 924
    const/4 v5, 0x2

    .line 925
    invoke-direct {v3, v5}, Lkam;-><init>(I)V

    .line 926
    .line 927
    .line 928
    invoke-interface {v1, v3}, Lj$/util/stream/Stream;->anyMatch(Ljava/util/function/Predicate;)Z

    .line 929
    .line 930
    .line 931
    move-result v1

    .line 932
    iput-boolean v1, v2, Lkbv;->d:Z

    .line 933
    .line 934
    :cond_21
    iget-boolean v1, v0, Lkcw;->i:Z

    .line 935
    .line 936
    if-nez v1, :cond_22

    .line 937
    .line 938
    const/4 v5, 0x1

    .line 939
    iput-boolean v5, v0, Lkcw;->i:Z

    .line 940
    .line 941
    const/4 v14, 0x0

    .line 942
    invoke-interface {v4, v5, v14}, Lkct;->aj(ZI)V

    .line 943
    .line 944
    .line 945
    :cond_22
    return-void
.end method
