.class public final synthetic Ljzo;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Luhx;


# instance fields
.field private final synthetic $cid:I


# direct methods
.method public synthetic constructor <init>(I)V
    .locals 0

    .line 1
    iput p1, p0, Ljzo;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final synthetic a()V
    .locals 0

    .line 1
    return-void
.end method

.method public final b(Luhz;Lukc;Lucn;)Luhw;
    .locals 12

    .line 1
    iget p0, p0, Ljzo;->$cid:I

    .line 2
    .line 3
    const-string p3, "language_tags"

    .line 4
    .line 5
    const/4 v0, 0x0

    .line 6
    const/4 v1, 0x2

    .line 7
    if-eqz p0, :cond_6

    .line 8
    .line 9
    invoke-virtual {p2, p3}, Lukc;->a(Ljava/lang/String;)Ljava/lang/Object;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    check-cast p0, Lwyx;

    .line 14
    .line 15
    if-eqz p0, :cond_5

    .line 16
    .line 17
    invoke-virtual {p0}, Lwyx;->isEmpty()Z

    .line 18
    .line 19
    .line 20
    move-result p2

    .line 21
    if-nez p2, :cond_5

    .line 22
    .line 23
    new-instance p2, Ljava/util/HashSet;

    .line 24
    .line 25
    invoke-direct {p2}, Ljava/util/HashSet;-><init>()V

    .line 26
    .line 27
    .line 28
    new-instance p3, Ljava/util/HashMap;

    .line 29
    .line 30
    invoke-direct {p3}, Ljava/util/HashMap;-><init>()V

    .line 31
    .line 32
    .line 33
    invoke-virtual {p1}, Luhz;->i()Ljava/util/Collection;

    .line 34
    .line 35
    .line 36
    move-result-object p1

    .line 37
    check-cast p1, Lwyx;

    .line 38
    .line 39
    invoke-virtual {p1, v0}, Lwyx;->E(I)Lxfp;

    .line 40
    .line 41
    .line 42
    move-result-object p1

    .line 43
    :goto_0
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 44
    .line 45
    .line 46
    move-result v2

    .line 47
    if-eqz v2, :cond_1

    .line 48
    .line 49
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 50
    .line 51
    .line 52
    move-result-object v2

    .line 53
    check-cast v2, Lulo;

    .line 54
    .line 55
    invoke-virtual {v2}, Lulo;->n()Lukc;

    .line 56
    .line 57
    .line 58
    move-result-object v3

    .line 59
    const-string v4, "locale"

    .line 60
    .line 61
    const-string v5, ""

    .line 62
    .line 63
    invoke-virtual {v3, v4, v5}, Lukc;->b(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 64
    .line 65
    .line 66
    move-result-object v3

    .line 67
    invoke-static {v3}, Lwcs;->bG(Ljava/lang/String;)Z

    .line 68
    .line 69
    .line 70
    move-result v4

    .line 71
    if-nez v4, :cond_0

    .line 72
    .line 73
    invoke-static {v3}, Lskw;->f(Ljava/lang/String;)Lskw;

    .line 74
    .line 75
    .line 76
    move-result-object v3

    .line 77
    invoke-virtual {p3, v3, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 78
    .line 79
    .line 80
    :cond_0
    goto :goto_0

    .line 81
    :cond_1
    invoke-interface {p0}, Ljava/util/List;->size()I

    .line 82
    .line 83
    .line 84
    move-result p1

    .line 85
    :goto_1
    if-ge v0, p1, :cond_3

    .line 86
    .line 87
    invoke-interface {p0, v0}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 88
    .line 89
    .line 90
    move-result-object v2

    .line 91
    check-cast v2, Lskw;

    .line 92
    .line 93
    invoke-virtual {p3}, Ljava/util/HashMap;->keySet()Ljava/util/Set;

    .line 94
    .line 95
    .line 96
    move-result-object v3

    .line 97
    invoke-virtual {v2, v3}, Lskw;->j(Ljava/util/Collection;)Lskw;

    .line 98
    .line 99
    .line 100
    move-result-object v2

    .line 101
    if-eqz v2, :cond_2

    .line 102
    .line 103
    invoke-virtual {p3, v2}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 104
    .line 105
    .line 106
    move-result-object v2

    .line 107
    check-cast v2, Lulo;

    .line 108
    .line 109
    if-eqz v2, :cond_2

    .line 110
    .line 111
    invoke-interface {p2, v2}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 112
    .line 113
    .line 114
    :cond_2
    add-int/lit8 v0, v0, 0x1

    .line 115
    .line 116
    goto :goto_1

    .line 117
    :cond_3
    invoke-static {}, Luhw;->e()Luhv;

    .line 118
    .line 119
    .line 120
    move-result-object p0

    .line 121
    invoke-interface {p2}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 122
    .line 123
    .line 124
    move-result-object p1

    .line 125
    :goto_2
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 126
    .line 127
    .line 128
    move-result p2

    .line 129
    if-eqz p2, :cond_4

    .line 130
    .line 131
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 132
    .line 133
    .line 134
    move-result-object p2

    .line 135
    check-cast p2, Lulo;

    .line 136
    .line 137
    invoke-static {}, Luls;->g()Lulr;

    .line 138
    .line 139
    .line 140
    move-result-object p3

    .line 141
    invoke-virtual {p3, p2}, Lulr;->f(Lulo;)V

    .line 142
    .line 143
    .line 144
    invoke-virtual {p3, v1}, Lulr;->g(I)V

    .line 145
    .line 146
    .line 147
    invoke-virtual {p3, v1}, Lulr;->d(I)V

    .line 148
    .line 149
    .line 150
    invoke-virtual {p3, v1}, Lulr;->c(I)V

    .line 151
    .line 152
    .line 153
    invoke-virtual {p3}, Lulr;->a()Luls;

    .line 154
    .line 155
    .line 156
    move-result-object p2

    .line 157
    invoke-virtual {p0, p2}, Luhv;->c(Luls;)V

    .line 158
    .line 159
    .line 160
    goto :goto_2

    .line 161
    :cond_4
    invoke-virtual {p0}, Luhv;->a()Luhw;

    .line 162
    .line 163
    .line 164
    move-result-object p0

    .line 165
    return-object p0

    .line 166
    :cond_5
    sget-object p0, Luhw;->d:Luhw;

    .line 167
    .line 168
    return-object p0

    .line 169
    :cond_6
    sget-object p0, Ljzq;->a:Lxhg;

    .line 170
    .line 171
    invoke-virtual {p2, p3}, Lukc;->a(Ljava/lang/String;)Ljava/lang/Object;

    .line 172
    .line 173
    .line 174
    move-result-object p0

    .line 175
    check-cast p0, Lxaf;

    .line 176
    .line 177
    if-eqz p0, :cond_f

    .line 178
    .line 179
    invoke-virtual {p0}, Lxaf;->isEmpty()Z

    .line 180
    .line 181
    .line 182
    move-result p2

    .line 183
    if-nez p2, :cond_f

    .line 184
    .line 185
    new-instance p2, Ljava/util/HashSet;

    .line 186
    .line 187
    invoke-direct {p2}, Ljava/util/HashSet;-><init>()V

    .line 188
    .line 189
    .line 190
    invoke-virtual {p0}, Lxaf;->k()Lxfo;

    .line 191
    .line 192
    .line 193
    move-result-object p0

    .line 194
    :goto_3
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 195
    .line 196
    .line 197
    move-result p3

    .line 198
    const/4 v2, 0x1

    .line 199
    if-eqz p3, :cond_d

    .line 200
    .line 201
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 202
    .line 203
    .line 204
    move-result-object p3

    .line 205
    check-cast p3, Lskw;

    .line 206
    .line 207
    invoke-virtual {p1}, Luhz;->i()Ljava/util/Collection;

    .line 208
    .line 209
    .line 210
    move-result-object v3

    .line 211
    new-instance v4, Ljava/util/ArrayList;

    .line 212
    .line 213
    invoke-direct {v4}, Ljava/util/ArrayList;-><init>()V

    .line 214
    .line 215
    .line 216
    invoke-static {v3}, Lpjh;->aZ(Ljava/util/Collection;)Z

    .line 217
    .line 218
    .line 219
    move-result v5

    .line 220
    if-nez v5, :cond_c

    .line 221
    .line 222
    new-instance v5, Ljava/util/ArrayList;

    .line 223
    .line 224
    invoke-static {}, Ljzi;->values()[Ljzi;

    .line 225
    .line 226
    .line 227
    move-result-object v6

    .line 228
    array-length v6, v6

    .line 229
    invoke-direct {v5, v6}, Ljava/util/ArrayList;-><init>(I)V

    .line 230
    .line 231
    .line 232
    move v6, v0

    .line 233
    :goto_4
    invoke-static {}, Ljzi;->values()[Ljzi;

    .line 234
    .line 235
    .line 236
    move-result-object v7

    .line 237
    array-length v7, v7

    .line 238
    if-ge v6, v7, :cond_7

    .line 239
    .line 240
    new-instance v7, Ljava/util/LinkedHashMap;

    .line 241
    .line 242
    invoke-direct {v7}, Ljava/util/LinkedHashMap;-><init>()V

    .line 243
    .line 244
    .line 245
    invoke-interface {v5, v7}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 246
    .line 247
    .line 248
    add-int/lit8 v6, v6, 0x1

    .line 249
    .line 250
    goto :goto_4

    .line 251
    :cond_7
    check-cast v3, Lwyx;

    .line 252
    .line 253
    invoke-virtual {v3, v0}, Lwyx;->E(I)Lxfp;

    .line 254
    .line 255
    .line 256
    move-result-object v3

    .line 257
    :goto_5
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 258
    .line 259
    .line 260
    move-result v6

    .line 261
    if-eqz v6, :cond_9

    .line 262
    .line 263
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 264
    .line 265
    .line 266
    move-result-object v6

    .line 267
    check-cast v6, Lulo;

    .line 268
    .line 269
    invoke-static {v6}, Lkvl;->L(Lulo;)Lskw;

    .line 270
    .line 271
    .line 272
    move-result-object v7

    .line 273
    if-eqz v7, :cond_8

    .line 274
    .line 275
    invoke-static {v6}, Lkvl;->K(Lulo;)Ljzi;

    .line 276
    .line 277
    .line 278
    move-result-object v8

    .line 279
    sget-object v9, Ljzi;->a:Ljzi;

    .line 280
    .line 281
    if-eq v8, v9, :cond_8

    .line 282
    .line 283
    invoke-virtual {v6}, Lulo;->n()Lukc;

    .line 284
    .line 285
    .line 286
    move-result-object v9

    .line 287
    const-string v10, "tpu_revisions"

    .line 288
    .line 289
    const/4 v11, 0x0

    .line 290
    invoke-virtual {v9, v10, v11}, Lukc;->b(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 291
    .line 292
    .line 293
    move-result-object v9

    .line 294
    if-nez v9, :cond_8

    .line 295
    .line 296
    invoke-virtual {v8}, Ljzi;->ordinal()I

    .line 297
    .line 298
    .line 299
    move-result v8

    .line 300
    invoke-interface {v5, v8}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 301
    .line 302
    .line 303
    move-result-object v8

    .line 304
    check-cast v8, Ljava/util/Map;

    .line 305
    .line 306
    new-instance v9, Lhch;

    .line 307
    .line 308
    const/4 v10, 0x3

    .line 309
    invoke-direct {v9, v10}, Lhch;-><init>(I)V

    .line 310
    .line 311
    .line 312
    invoke-static {v8, v7, v6, v9}, Lj$/util/Map$-EL;->merge(Ljava/util/Map;Ljava/lang/Object;Ljava/lang/Object;Ljava/util/function/BiFunction;)Ljava/lang/Object;

    .line 313
    .line 314
    .line 315
    :cond_8
    goto :goto_5

    .line 316
    :cond_9
    move v3, v2

    .line 317
    :goto_6
    invoke-interface {v5}, Ljava/util/List;->size()I

    .line 318
    .line 319
    .line 320
    move-result v6

    .line 321
    if-ge v3, v6, :cond_c

    .line 322
    .line 323
    invoke-static {}, Ljzi;->values()[Ljzi;

    .line 324
    .line 325
    .line 326
    move-result-object v6

    .line 327
    aget-object v6, v6, v3

    .line 328
    .line 329
    invoke-static {v6}, Lkvl;->M(Ljzi;)Z

    .line 330
    .line 331
    .line 332
    move-result v7

    .line 333
    if-eqz v7, :cond_b

    .line 334
    .line 335
    invoke-interface {v5, v3}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 336
    .line 337
    .line 338
    move-result-object v7

    .line 339
    check-cast v7, Ljava/util/Map;

    .line 340
    .line 341
    invoke-interface {v7, p3}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 342
    .line 343
    .line 344
    move-result-object v8

    .line 345
    check-cast v8, Lulo;

    .line 346
    .line 347
    if-eqz v8, :cond_a

    .line 348
    .line 349
    invoke-interface {v4, v8}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 350
    .line 351
    .line 352
    goto :goto_7

    .line 353
    :cond_a
    invoke-static {v6}, Lkvl;->N(Ljzi;)I

    .line 354
    .line 355
    .line 356
    move-result v6

    .line 357
    if-ne v6, v2, :cond_b

    .line 358
    .line 359
    invoke-interface {v7}, Ljava/util/Map;->keySet()Ljava/util/Set;

    .line 360
    .line 361
    .line 362
    move-result-object v6

    .line 363
    invoke-virtual {p3, v6}, Lskw;->j(Ljava/util/Collection;)Lskw;

    .line 364
    .line 365
    .line 366
    move-result-object v6

    .line 367
    if-eqz v6, :cond_b

    .line 368
    .line 369
    invoke-interface {v7, v6}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 370
    .line 371
    .line 372
    move-result-object v6

    .line 373
    check-cast v6, Lulo;

    .line 374
    .line 375
    invoke-interface {v4, v6}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 376
    .line 377
    .line 378
    :cond_b
    :goto_7
    add-int/lit8 v3, v3, 0x1

    .line 379
    .line 380
    goto :goto_6

    .line 381
    :cond_c
    invoke-interface {p2, v4}, Ljava/util/Set;->addAll(Ljava/util/Collection;)Z

    .line 382
    .line 383
    .line 384
    goto/16 :goto_3

    .line 385
    .line 386
    :cond_d
    invoke-static {}, Luhw;->e()Luhv;

    .line 387
    .line 388
    .line 389
    move-result-object p0

    .line 390
    invoke-interface {p2}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 391
    .line 392
    .line 393
    move-result-object p1

    .line 394
    :goto_8
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 395
    .line 396
    .line 397
    move-result p2

    .line 398
    if-eqz p2, :cond_e

    .line 399
    .line 400
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 401
    .line 402
    .line 403
    move-result-object p2

    .line 404
    check-cast p2, Lulo;

    .line 405
    .line 406
    invoke-static {}, Luls;->g()Lulr;

    .line 407
    .line 408
    .line 409
    move-result-object p3

    .line 410
    invoke-virtual {p3, p2}, Lulr;->f(Lulo;)V

    .line 411
    .line 412
    .line 413
    invoke-virtual {p3, v1}, Lulr;->g(I)V

    .line 414
    .line 415
    .line 416
    invoke-virtual {p3, v2}, Lulr;->d(I)V

    .line 417
    .line 418
    .line 419
    invoke-virtual {p3, v1}, Lulr;->c(I)V

    .line 420
    .line 421
    .line 422
    invoke-virtual {p3}, Lulr;->a()Luls;

    .line 423
    .line 424
    .line 425
    move-result-object p2

    .line 426
    invoke-virtual {p0, p2}, Luhv;->c(Luls;)V

    .line 427
    .line 428
    .line 429
    goto :goto_8

    .line 430
    :cond_e
    invoke-virtual {p0}, Luhv;->a()Luhw;

    .line 431
    .line 432
    .line 433
    move-result-object p0

    .line 434
    goto :goto_9

    .line 435
    :cond_f
    sget-object p0, Luhw;->d:Luhw;

    .line 436
    .line 437
    :goto_9
    return-object p0
.end method
