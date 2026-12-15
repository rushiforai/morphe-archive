.class public final Lmmo;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field private static final a:Lxhg;


# instance fields
.field private final b:Ladci;

.field private final c:Lmme;

.field private final d:Lacxs;

.field private final e:Lacxs;

.field private final f:Lwrk;

.field private final g:Lmmz;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/abuse/hades/download/PersephoneFileGroupPopulator"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lmmo;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Lmmz;Ladci;Lmme;Lacxs;Lacxs;Lwrk;)V
    .locals 1

    .line 1
    const-string v0, "manifestLogger"

    .line 2
    .line 3
    invoke-static {p6, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object p1, p0, Lmmo;->g:Lmmz;

    .line 10
    .line 11
    iput-object p2, p0, Lmmo;->b:Ladci;

    .line 12
    .line 13
    iput-object p3, p0, Lmmo;->c:Lmme;

    .line 14
    .line 15
    iput-object p4, p0, Lmmo;->d:Lacxs;

    .line 16
    .line 17
    iput-object p5, p0, Lmmo;->e:Lacxs;

    .line 18
    .line 19
    iput-object p6, p0, Lmmo;->f:Lwrk;

    .line 20
    .line 21
    return-void
.end method


# virtual methods
.method public final a(Ltyt;)Lycb;
    .locals 3

    .line 1
    const-string v0, "mobileDataDownload"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    new-instance v0, Lwi;

    .line 7
    .line 8
    const/4 v1, 0x0

    .line 9
    const/16 v2, 0x12

    .line 10
    .line 11
    invoke-direct {v0, p0, p1, v1, v2}, Lwi;-><init>(Lmmo;Ltyt;Lacvx;I)V

    .line 12
    .line 13
    .line 14
    iget-object p0, p0, Lmmo;->b:Ladci;

    .line 15
    .line 16
    const/4 p1, 0x0

    .line 17
    const/4 v1, 0x3

    .line 18
    invoke-static {p0, p1, v0, v1}, Lacyz;->t(Ladci;ILacxw;I)Lycb;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    return-object p0
.end method

.method public final b(Ltyt;Lacvx;)Ljava/lang/Object;
    .locals 20

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    move-object/from16 v0, p2

    .line 4
    .line 5
    instance-of v2, v0, Lmmn;

    .line 6
    .line 7
    if-eqz v2, :cond_0

    .line 8
    .line 9
    move-object v2, v0

    .line 10
    check-cast v2, Lmmn;

    .line 11
    .line 12
    iget v3, v2, Lmmn;->c:I

    .line 13
    .line 14
    const/high16 v4, -0x80000000

    .line 15
    .line 16
    and-int v5, v3, v4

    .line 17
    .line 18
    if-eqz v5, :cond_0

    .line 19
    .line 20
    sub-int/2addr v3, v4

    .line 21
    iput v3, v2, Lmmn;->c:I

    .line 22
    .line 23
    goto :goto_0

    .line 24
    :cond_0
    new-instance v2, Lmmn;

    .line 25
    .line 26
    invoke-direct {v2, v1, v0}, Lmmn;-><init>(Lmmo;Lacvx;)V

    .line 27
    .line 28
    .line 29
    :goto_0
    iget-object v0, v2, Lmmn;->a:Ljava/lang/Object;

    .line 30
    .line 31
    sget-object v3, Lacwf;->a:Lacwf;

    .line 32
    .line 33
    iget v4, v2, Lmmn;->c:I

    .line 34
    .line 35
    const/4 v5, 0x5

    .line 36
    const/4 v6, 0x4

    .line 37
    const/4 v7, 0x3

    .line 38
    const/4 v8, 0x0

    .line 39
    const/4 v9, 0x2

    .line 40
    const/4 v10, 0x1

    .line 41
    if-eqz v4, :cond_6

    .line 42
    .line 43
    if-eq v4, v10, :cond_5

    .line 44
    .line 45
    if-eq v4, v9, :cond_4

    .line 46
    .line 47
    if-eq v4, v7, :cond_3

    .line 48
    .line 49
    if-eq v4, v6, :cond_2

    .line 50
    .line 51
    if-ne v4, v5, :cond_1

    .line 52
    .line 53
    :try_start_0
    invoke-static {v0}, Lacsp;->P(Ljava/lang/Object;)V
    :try_end_0
    .catch Ltxe; {:try_start_0 .. :try_end_0} :catch_1
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    .line 54
    .line 55
    .line 56
    goto/16 :goto_d

    .line 57
    .line 58
    :cond_1
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 59
    .line 60
    const-string v1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 61
    .line 62
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 63
    .line 64
    .line 65
    throw v0

    .line 66
    :cond_2
    iget-object v4, v2, Lmmn;->e:Ltyt;

    .line 67
    .line 68
    :try_start_1
    invoke-static {v0}, Lacsp;->P(Ljava/lang/Object;)V
    :try_end_1
    .catch Ltxe; {:try_start_1 .. :try_end_1} :catch_1
    .catch Ljava/lang/Exception; {:try_start_1 .. :try_end_1} :catch_0

    .line 69
    .line 70
    .line 71
    goto/16 :goto_3

    .line 72
    .line 73
    :cond_3
    iget-object v4, v2, Lmmn;->d:Lmme;

    .line 74
    .line 75
    iget-object v7, v2, Lmmn;->f:Lmmz;

    .line 76
    .line 77
    iget-object v11, v2, Lmmn;->e:Ltyt;

    .line 78
    .line 79
    :try_start_2
    invoke-static {v0}, Lacsp;->P(Ljava/lang/Object;)V
    :try_end_2
    .catch Ltxe; {:try_start_2 .. :try_end_2} :catch_1
    .catch Ljava/lang/Exception; {:try_start_2 .. :try_end_2} :catch_0

    .line 80
    .line 81
    .line 82
    goto/16 :goto_2

    .line 83
    .line 84
    :cond_4
    invoke-static {v0}, Lacsp;->P(Ljava/lang/Object;)V

    .line 85
    .line 86
    .line 87
    goto/16 :goto_e

    .line 88
    .line 89
    :cond_5
    iget-object v4, v2, Lmmn;->e:Ltyt;

    .line 90
    .line 91
    invoke-static {v0}, Lacsp;->P(Ljava/lang/Object;)V

    .line 92
    .line 93
    .line 94
    goto :goto_1

    .line 95
    :cond_6
    invoke-static {v0}, Lacsp;->P(Ljava/lang/Object;)V

    .line 96
    .line 97
    .line 98
    iget-object v0, v1, Lmmo;->e:Lacxs;

    .line 99
    .line 100
    move-object/from16 v4, p1

    .line 101
    .line 102
    iput-object v4, v2, Lmmn;->e:Ltyt;

    .line 103
    .line 104
    iput v10, v2, Lmmn;->c:I

    .line 105
    .line 106
    invoke-interface {v0, v2}, Lacxs;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 107
    .line 108
    .line 109
    move-result-object v0

    .line 110
    if-eq v0, v3, :cond_21

    .line 111
    .line 112
    :goto_1
    check-cast v0, Ljava/lang/Boolean;

    .line 113
    .line 114
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 115
    .line 116
    .line 117
    move-result v0

    .line 118
    if-nez v0, :cond_7

    .line 119
    .line 120
    sget-object v0, Lmmo;->a:Lxhg;

    .line 121
    .line 122
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 123
    .line 124
    .line 125
    move-result-object v0

    .line 126
    const/16 v2, 0x4d

    .line 127
    .line 128
    const-string v3, "PersephoneFileGroupPopulator.kt"

    .line 129
    .line 130
    const-string v4, "com/google/android/libraries/abuse/hades/download/PersephoneFileGroupPopulator"

    .line 131
    .line 132
    const-string v5, "refreshFileGroupsInternal"

    .line 133
    .line 134
    invoke-interface {v0, v4, v5, v2, v3}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 135
    .line 136
    .line 137
    move-result-object v0

    .line 138
    check-cast v0, Lxhd;

    .line 139
    .line 140
    iget-object v1, v1, Lmmo;->c:Lmme;

    .line 141
    .line 142
    const-string v2, "populator is disabled for client %s, skipping manifest refresh"

    .line 143
    .line 144
    invoke-interface {v0, v2, v1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 145
    .line 146
    .line 147
    goto/16 :goto_e

    .line 148
    .line 149
    :cond_7
    :try_start_3
    iget-object v0, v1, Lmmo;->f:Lwrk;

    .line 150
    .line 151
    invoke-virtual {v0}, Lwrk;->e()Ljava/lang/Object;

    .line 152
    .line 153
    .line 154
    move-result-object v0

    .line 155
    check-cast v0, Lmnc;

    .line 156
    .line 157
    if-eqz v0, :cond_8

    .line 158
    .line 159
    invoke-interface {v0}, Lmnc;->b()V

    .line 160
    .line 161
    .line 162
    :cond_8
    iget-object v0, v1, Lmmo;->g:Lmmz;

    .line 163
    .line 164
    iget-object v11, v1, Lmmo;->c:Lmme;

    .line 165
    .line 166
    iget-object v12, v1, Lmmo;->d:Lacxs;

    .line 167
    .line 168
    iput-object v4, v2, Lmmn;->e:Ltyt;

    .line 169
    .line 170
    iput-object v0, v2, Lmmn;->f:Lmmz;

    .line 171
    .line 172
    iput-object v11, v2, Lmmn;->d:Lmme;

    .line 173
    .line 174
    iput v7, v2, Lmmn;->c:I

    .line 175
    .line 176
    invoke-interface {v12, v2}, Lacxs;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 177
    .line 178
    .line 179
    move-result-object v7

    .line 180
    if-eq v7, v3, :cond_21

    .line 181
    .line 182
    move-object/from16 v19, v7

    .line 183
    .line 184
    move-object v7, v0

    .line 185
    move-object/from16 v0, v19

    .line 186
    .line 187
    move-object/from16 v19, v11

    .line 188
    .line 189
    move-object v11, v4

    .line 190
    move-object/from16 v4, v19

    .line 191
    .line 192
    :goto_2
    check-cast v0, Ljava/util/Map;

    .line 193
    .line 194
    iput-object v11, v2, Lmmn;->e:Ltyt;

    .line 195
    .line 196
    iput-object v8, v2, Lmmn;->f:Lmmz;

    .line 197
    .line 198
    iput-object v8, v2, Lmmn;->d:Lmme;

    .line 199
    .line 200
    iput v6, v2, Lmmn;->c:I

    .line 201
    .line 202
    invoke-virtual {v7, v4, v0, v2}, Lmmz;->a(Lmme;Ljava/util/Map;Lacvx;)Ljava/lang/Object;

    .line 203
    .line 204
    .line 205
    move-result-object v0

    .line 206
    if-eq v0, v3, :cond_21

    .line 207
    .line 208
    move-object v4, v11

    .line 209
    :goto_3
    check-cast v0, Lmmv;

    .line 210
    .line 211
    iget v6, v0, Lmmv;->e:I

    .line 212
    .line 213
    if-ne v6, v9, :cond_a

    .line 214
    .line 215
    iget-object v0, v1, Lmmo;->f:Lwrk;

    .line 216
    .line 217
    invoke-virtual {v0}, Lwrk;->e()Ljava/lang/Object;

    .line 218
    .line 219
    .line 220
    move-result-object v0

    .line 221
    check-cast v0, Lmnc;

    .line 222
    .line 223
    if-eqz v0, :cond_9

    .line 224
    .line 225
    invoke-interface {v0}, Lmnc;->a()V

    .line 226
    .line 227
    .line 228
    :cond_9
    sget-object v3, Lactx;->a:Lactx;

    .line 229
    .line 230
    return-object v3

    .line 231
    :cond_a
    iget-object v0, v0, Lmmv;->d:Ltwz;

    .line 232
    .line 233
    new-instance v6, Lya;

    .line 234
    .line 235
    invoke-direct {v6, v4}, Lya;-><init>(Ljava/lang/Object;)V

    .line 236
    .line 237
    .line 238
    iget v4, v0, Ltwz;->b:I

    .line 239
    .line 240
    and-int/2addr v4, v10

    .line 241
    if-eqz v4, :cond_16

    .line 242
    .line 243
    iget-object v4, v0, Ltwz;->d:Ltwy;

    .line 244
    .line 245
    if-nez v4, :cond_b

    .line 246
    .line 247
    sget-object v4, Ltwy;->a:Ltwy;

    .line 248
    .line 249
    :cond_b
    iget-object v4, v4, Ltwy;->b:Ljava/lang/String;

    .line 250
    .line 251
    invoke-virtual {v4}, Ljava/lang/String;->isEmpty()Z

    .line 252
    .line 253
    .line 254
    move-result v4

    .line 255
    if-nez v4, :cond_16

    .line 256
    .line 257
    iget-object v4, v0, Ltwz;->d:Ltwy;

    .line 258
    .line 259
    if-nez v4, :cond_c

    .line 260
    .line 261
    sget-object v4, Ltwy;->a:Ltwy;

    .line 262
    .line 263
    :cond_c
    iget-object v4, v4, Ltwy;->b:Ljava/lang/String;

    .line 264
    .line 265
    invoke-virtual {v0}, Laaxe;->q()Laawz;

    .line 266
    .line 267
    .line 268
    move-result-object v7

    .line 269
    invoke-virtual {v7}, Laawz;->O()V

    .line 270
    .line 271
    .line 272
    iget-object v11, v7, Laawz;->b:Laaxe;

    .line 273
    .line 274
    check-cast v11, Ltwz;

    .line 275
    .line 276
    sget-object v12, Laayr;->a:Laayr;

    .line 277
    .line 278
    iput-object v12, v11, Ltwz;->c:Laaxu;

    .line 279
    .line 280
    iget-object v0, v0, Ltwz;->c:Laaxu;

    .line 281
    .line 282
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 283
    .line 284
    .line 285
    move-result-object v0

    .line 286
    :goto_4
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 287
    .line 288
    .line 289
    move-result v11

    .line 290
    if-eqz v11, :cond_15

    .line 291
    .line 292
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 293
    .line 294
    .line 295
    move-result-object v11

    .line 296
    check-cast v11, Ltwx;

    .line 297
    .line 298
    iget-object v13, v11, Ltwx;->c:Ltwu;

    .line 299
    .line 300
    if-nez v13, :cond_d

    .line 301
    .line 302
    sget-object v13, Ltwu;->a:Ltwu;

    .line 303
    .line 304
    :cond_d
    invoke-virtual {v13}, Laaxe;->q()Laawz;

    .line 305
    .line 306
    .line 307
    move-result-object v13

    .line 308
    invoke-virtual {v13}, Laawz;->O()V

    .line 309
    .line 310
    .line 311
    iget-object v14, v13, Laawz;->b:Laaxe;

    .line 312
    .line 313
    check-cast v14, Ltwu;

    .line 314
    .line 315
    iput-object v12, v14, Ltwu;->j:Laaxu;

    .line 316
    .line 317
    iget-object v14, v11, Ltwx;->c:Ltwu;

    .line 318
    .line 319
    if-nez v14, :cond_e

    .line 320
    .line 321
    sget-object v14, Ltwu;->a:Ltwu;

    .line 322
    .line 323
    :cond_e
    iget-object v14, v14, Ltwu;->j:Laaxu;

    .line 324
    .line 325
    invoke-interface {v14}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 326
    .line 327
    .line 328
    move-result-object v14

    .line 329
    :goto_5
    invoke-interface {v14}, Ljava/util/Iterator;->hasNext()Z

    .line 330
    .line 331
    .line 332
    move-result v15

    .line 333
    if-eqz v15, :cond_13

    .line 334
    .line 335
    invoke-interface {v14}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 336
    .line 337
    .line 338
    move-result-object v15

    .line 339
    check-cast v15, Ltwt;

    .line 340
    .line 341
    invoke-virtual {v15}, Laaxe;->q()Laawz;

    .line 342
    .line 343
    .line 344
    move-result-object v16

    .line 345
    move/from16 p2, v9

    .line 346
    .line 347
    move-object/from16 v9, v16

    .line 348
    .line 349
    check-cast v9, Laaxb;

    .line 350
    .line 351
    invoke-virtual {v9}, Laawz;->O()V

    .line 352
    .line 353
    .line 354
    iget-object v5, v9, Laaxb;->b:Laaxe;

    .line 355
    .line 356
    check-cast v5, Ltwt;

    .line 357
    .line 358
    iput-object v12, v5, Ltwt;->k:Laaxu;

    .line 359
    .line 360
    iget-object v5, v15, Ltwt;->d:Ljava/lang/String;

    .line 361
    .line 362
    invoke-virtual {v5}, Ljava/lang/String;->isEmpty()Z

    .line 363
    .line 364
    .line 365
    move-result v5
    :try_end_3
    .catch Ltxe; {:try_start_3 .. :try_end_3} :catch_1
    .catch Ljava/lang/Exception; {:try_start_3 .. :try_end_3} :catch_0

    .line 366
    const-string v8, "{checksum}"

    .line 367
    .line 368
    if-eqz v5, :cond_f

    .line 369
    .line 370
    :try_start_4
    iget-object v5, v15, Ltwt;->g:Ljava/lang/String;

    .line 371
    .line 372
    invoke-virtual {v4, v8, v5}, Ljava/lang/String;->replace(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Ljava/lang/String;

    .line 373
    .line 374
    .line 375
    move-result-object v5

    .line 376
    invoke-virtual {v9}, Laawz;->O()V

    .line 377
    .line 378
    .line 379
    move/from16 v17, v10

    .line 380
    .line 381
    iget-object v10, v9, Laaxb;->b:Laaxe;

    .line 382
    .line 383
    check-cast v10, Ltwt;

    .line 384
    .line 385
    invoke-static {v5}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 386
    .line 387
    .line 388
    move-object/from16 p1, v0

    .line 389
    .line 390
    iget v0, v10, Ltwt;->b:I

    .line 391
    .line 392
    or-int/lit8 v0, v0, 0x2

    .line 393
    .line 394
    iput v0, v10, Ltwt;->b:I

    .line 395
    .line 396
    iput-object v5, v10, Ltwt;->d:Ljava/lang/String;

    .line 397
    .line 398
    goto :goto_6

    .line 399
    :cond_f
    move-object/from16 p1, v0

    .line 400
    .line 401
    move/from16 v17, v10

    .line 402
    .line 403
    :goto_6
    iget-object v0, v15, Ltwt;->k:Laaxu;

    .line 404
    .line 405
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 406
    .line 407
    .line 408
    move-result-object v0

    .line 409
    :goto_7
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 410
    .line 411
    .line 412
    move-result v5

    .line 413
    if-eqz v5, :cond_12

    .line 414
    .line 415
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 416
    .line 417
    .line 418
    move-result-object v5

    .line 419
    check-cast v5, Ltwv;

    .line 420
    .line 421
    iget-object v10, v5, Ltwv;->c:Ljava/lang/String;

    .line 422
    .line 423
    invoke-virtual {v10}, Ljava/lang/String;->isEmpty()Z

    .line 424
    .line 425
    .line 426
    move-result v10

    .line 427
    if-eqz v10, :cond_10

    .line 428
    .line 429
    invoke-virtual {v5}, Laaxe;->q()Laawz;

    .line 430
    .line 431
    .line 432
    move-result-object v10

    .line 433
    iget-object v5, v5, Ltwv;->d:Ljava/lang/String;

    .line 434
    .line 435
    invoke-virtual {v4, v8, v5}, Ljava/lang/String;->replace(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Ljava/lang/String;

    .line 436
    .line 437
    .line 438
    move-result-object v5

    .line 439
    invoke-virtual {v10}, Laawz;->O()V

    .line 440
    .line 441
    .line 442
    iget-object v15, v10, Laawz;->b:Laaxe;

    .line 443
    .line 444
    check-cast v15, Ltwv;

    .line 445
    .line 446
    invoke-static {v5}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 447
    .line 448
    .line 449
    move-object/from16 v18, v0

    .line 450
    .line 451
    iget v0, v15, Ltwv;->b:I

    .line 452
    .line 453
    or-int/lit8 v0, v0, 0x1

    .line 454
    .line 455
    iput v0, v15, Ltwv;->b:I

    .line 456
    .line 457
    iput-object v5, v15, Ltwv;->c:Ljava/lang/String;

    .line 458
    .line 459
    invoke-virtual {v10}, Laawz;->J()Laaxe;

    .line 460
    .line 461
    .line 462
    move-result-object v0

    .line 463
    move-object v5, v0

    .line 464
    check-cast v5, Ltwv;

    .line 465
    .line 466
    goto :goto_8

    .line 467
    :cond_10
    move-object/from16 v18, v0

    .line 468
    .line 469
    :goto_8
    invoke-virtual {v9}, Laawz;->O()V

    .line 470
    .line 471
    .line 472
    iget-object v0, v9, Laaxb;->b:Laaxe;

    .line 473
    .line 474
    check-cast v0, Ltwt;

    .line 475
    .line 476
    invoke-static {v5}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 477
    .line 478
    .line 479
    iget-object v10, v0, Ltwt;->k:Laaxu;

    .line 480
    .line 481
    invoke-interface {v10}, Laaxu;->c()Z

    .line 482
    .line 483
    .line 484
    move-result v15

    .line 485
    if-nez v15, :cond_11

    .line 486
    .line 487
    invoke-static {v10}, Laaxe;->E(Laaxu;)Laaxu;

    .line 488
    .line 489
    .line 490
    move-result-object v10

    .line 491
    iput-object v10, v0, Ltwt;->k:Laaxu;

    .line 492
    .line 493
    :cond_11
    iget-object v0, v0, Ltwt;->k:Laaxu;

    .line 494
    .line 495
    invoke-interface {v0, v5}, Laaxu;->add(Ljava/lang/Object;)Z

    .line 496
    .line 497
    .line 498
    move-object/from16 v0, v18

    .line 499
    .line 500
    goto :goto_7

    .line 501
    :cond_12
    invoke-virtual {v13, v9}, Laawz;->bX(Laaxb;)V

    .line 502
    .line 503
    .line 504
    move-object/from16 v0, p1

    .line 505
    .line 506
    move/from16 v9, p2

    .line 507
    .line 508
    move/from16 v10, v17

    .line 509
    .line 510
    goto/16 :goto_5

    .line 511
    .line 512
    :cond_13
    move-object/from16 p1, v0

    .line 513
    .line 514
    move/from16 p2, v9

    .line 515
    .line 516
    move/from16 v17, v10

    .line 517
    .line 518
    invoke-virtual {v11}, Laaxe;->q()Laawz;

    .line 519
    .line 520
    .line 521
    move-result-object v0

    .line 522
    invoke-virtual {v0}, Laawz;->O()V

    .line 523
    .line 524
    .line 525
    iget-object v5, v0, Laawz;->b:Laaxe;

    .line 526
    .line 527
    check-cast v5, Ltwx;

    .line 528
    .line 529
    invoke-virtual {v13}, Laawz;->J()Laaxe;

    .line 530
    .line 531
    .line 532
    move-result-object v8

    .line 533
    check-cast v8, Ltwu;

    .line 534
    .line 535
    invoke-static {v8}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 536
    .line 537
    .line 538
    iput-object v8, v5, Ltwx;->c:Ltwu;

    .line 539
    .line 540
    iget v8, v5, Ltwx;->b:I

    .line 541
    .line 542
    or-int/lit8 v8, v8, 0x2

    .line 543
    .line 544
    iput v8, v5, Ltwx;->b:I

    .line 545
    .line 546
    invoke-virtual {v7}, Laawz;->O()V

    .line 547
    .line 548
    .line 549
    iget-object v5, v7, Laawz;->b:Laaxe;

    .line 550
    .line 551
    check-cast v5, Ltwz;

    .line 552
    .line 553
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 554
    .line 555
    .line 556
    move-result-object v0

    .line 557
    check-cast v0, Ltwx;

    .line 558
    .line 559
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 560
    .line 561
    .line 562
    iget-object v8, v5, Ltwz;->c:Laaxu;

    .line 563
    .line 564
    invoke-interface {v8}, Laaxu;->c()Z

    .line 565
    .line 566
    .line 567
    move-result v9

    .line 568
    if-nez v9, :cond_14

    .line 569
    .line 570
    invoke-static {v8}, Laaxe;->E(Laaxu;)Laaxu;

    .line 571
    .line 572
    .line 573
    move-result-object v8

    .line 574
    iput-object v8, v5, Ltwz;->c:Laaxu;

    .line 575
    .line 576
    :cond_14
    iget-object v5, v5, Ltwz;->c:Laaxu;

    .line 577
    .line 578
    invoke-interface {v5, v0}, Laaxu;->add(Ljava/lang/Object;)Z

    .line 579
    .line 580
    .line 581
    move-object/from16 v0, p1

    .line 582
    .line 583
    move/from16 v9, p2

    .line 584
    .line 585
    move/from16 v10, v17

    .line 586
    .line 587
    goto/16 :goto_4

    .line 588
    .line 589
    :cond_15
    invoke-virtual {v7}, Laawz;->J()Laaxe;

    .line 590
    .line 591
    .line 592
    move-result-object v0

    .line 593
    check-cast v0, Ltwz;

    .line 594
    .line 595
    goto/16 :goto_c

    .line 596
    .line 597
    :cond_16
    move/from16 v17, v10

    .line 598
    .line 599
    iget-object v4, v0, Ltwz;->c:Laaxu;

    .line 600
    .line 601
    invoke-interface {v4}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 602
    .line 603
    .line 604
    move-result-object v4

    .line 605
    :goto_9
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    .line 606
    .line 607
    .line 608
    move-result v5

    .line 609
    if-eqz v5, :cond_1c

    .line 610
    .line 611
    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 612
    .line 613
    .line 614
    move-result-object v5

    .line 615
    check-cast v5, Ltwx;

    .line 616
    .line 617
    iget-object v5, v5, Ltwx;->c:Ltwu;

    .line 618
    .line 619
    if-nez v5, :cond_17

    .line 620
    .line 621
    sget-object v5, Ltwu;->a:Ltwu;

    .line 622
    .line 623
    :cond_17
    iget-object v5, v5, Ltwu;->j:Laaxu;

    .line 624
    .line 625
    invoke-interface {v5}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 626
    .line 627
    .line 628
    move-result-object v5

    .line 629
    :goto_a
    invoke-interface {v5}, Ljava/util/Iterator;->hasNext()Z

    .line 630
    .line 631
    .line 632
    move-result v7

    .line 633
    if-eqz v7, :cond_1b

    .line 634
    .line 635
    invoke-interface {v5}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 636
    .line 637
    .line 638
    move-result-object v7

    .line 639
    check-cast v7, Ltwt;

    .line 640
    .line 641
    iget-object v8, v7, Ltwt;->d:Ljava/lang/String;

    .line 642
    .line 643
    invoke-virtual {v8}, Ljava/lang/String;->isEmpty()Z

    .line 644
    .line 645
    .line 646
    move-result v8

    .line 647
    const/4 v9, 0x0

    .line 648
    if-nez v8, :cond_1a

    .line 649
    .line 650
    iget-object v8, v7, Ltwt;->k:Laaxu;

    .line 651
    .line 652
    invoke-interface {v8}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 653
    .line 654
    .line 655
    move-result-object v8

    .line 656
    :goto_b
    invoke-interface {v8}, Ljava/util/Iterator;->hasNext()Z

    .line 657
    .line 658
    .line 659
    move-result v10

    .line 660
    if-eqz v10, :cond_19

    .line 661
    .line 662
    invoke-interface {v8}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 663
    .line 664
    .line 665
    move-result-object v10

    .line 666
    check-cast v10, Ltwv;

    .line 667
    .line 668
    iget-object v10, v10, Ltwv;->c:Ljava/lang/String;

    .line 669
    .line 670
    invoke-virtual {v10}, Ljava/lang/String;->isEmpty()Z

    .line 671
    .line 672
    .line 673
    move-result v10

    .line 674
    if-nez v10, :cond_18

    .line 675
    .line 676
    goto :goto_b

    .line 677
    :cond_18
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 678
    .line 679
    const-string v2, "DeltaFile for file %s url_to_download is missing."

    .line 680
    .line 681
    iget-object v3, v7, Ltwt;->c:Ljava/lang/String;

    .line 682
    .line 683
    move/from16 v4, v17

    .line 684
    .line 685
    new-array v4, v4, [Ljava/lang/Object;

    .line 686
    .line 687
    aput-object v3, v4, v9

    .line 688
    .line 689
    invoke-static {v2, v4}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 690
    .line 691
    .line 692
    move-result-object v2

    .line 693
    invoke-direct {v0, v2}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 694
    .line 695
    .line 696
    throw v0

    .line 697
    :cond_19
    const/16 v17, 0x1

    .line 698
    .line 699
    goto :goto_a

    .line 700
    :cond_1a
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 701
    .line 702
    const-string v2, "DataFile %s url_to_download is missing."

    .line 703
    .line 704
    iget-object v3, v7, Ltwt;->c:Ljava/lang/String;

    .line 705
    .line 706
    const/4 v5, 0x1

    .line 707
    new-array v4, v5, [Ljava/lang/Object;

    .line 708
    .line 709
    aput-object v3, v4, v9

    .line 710
    .line 711
    invoke-static {v2, v4}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 712
    .line 713
    .line 714
    move-result-object v2

    .line 715
    invoke-direct {v0, v2}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 716
    .line 717
    .line 718
    throw v0

    .line 719
    :cond_1b
    goto :goto_9

    .line 720
    :cond_1c
    :goto_c
    iget-object v0, v0, Ltwz;->c:Laaxu;

    .line 721
    .line 722
    invoke-static {v0}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 723
    .line 724
    .line 725
    move-result-object v0

    .line 726
    new-instance v4, Ltcj;

    .line 727
    .line 728
    const/16 v5, 0x11

    .line 729
    .line 730
    invoke-direct {v4, v5}, Ltcj;-><init>(I)V

    .line 731
    .line 732
    .line 733
    invoke-interface {v0, v4}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 734
    .line 735
    .line 736
    move-result-object v0

    .line 737
    new-instance v4, Lonv;

    .line 738
    .line 739
    const/16 v5, 0xb

    .line 740
    .line 741
    invoke-direct {v4, v5}, Lonv;-><init>(I)V

    .line 742
    .line 743
    .line 744
    invoke-static {v4}, Lj$/util/stream/Collectors;->toCollection(Ljava/util/function/Supplier;)Lj$/util/stream/Collector;

    .line 745
    .line 746
    .line 747
    move-result-object v4

    .line 748
    invoke-interface {v0, v4}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 749
    .line 750
    .line 751
    move-result-object v0

    .line 752
    check-cast v0, Ljava/util/List;

    .line 753
    .line 754
    invoke-static {v0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 755
    .line 756
    .line 757
    move-result-object v0

    .line 758
    invoke-static {v0}, Luds;->d(Lycb;)Luds;

    .line 759
    .line 760
    .line 761
    move-result-object v0

    .line 762
    invoke-static {v6}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 763
    .line 764
    .line 765
    new-instance v4, Lubi;

    .line 766
    .line 767
    invoke-direct {v4, v6, v5}, Lubi;-><init>(Ljava/lang/Object;I)V

    .line 768
    .line 769
    .line 770
    sget-object v5, Lyav;->a:Lyav;

    .line 771
    .line 772
    invoke-virtual {v0, v4, v5}, Luds;->g(Lyah;Ljava/util/concurrent/Executor;)Luds;

    .line 773
    .line 774
    .line 775
    move-result-object v0

    .line 776
    const-class v4, Ltwo;

    .line 777
    .line 778
    new-instance v6, Ltir;

    .line 779
    .line 780
    const/16 v7, 0xa

    .line 781
    .line 782
    invoke-direct {v6, v7}, Ltir;-><init>(I)V

    .line 783
    .line 784
    .line 785
    invoke-virtual {v0, v4, v6, v5}, Luds;->c(Ljava/lang/Class;Lyah;Ljava/util/concurrent/Executor;)Luds;

    .line 786
    .line 787
    .line 788
    move-result-object v0

    .line 789
    const/4 v4, 0x0

    .line 790
    iput-object v4, v2, Lmmn;->e:Ltyt;

    .line 791
    .line 792
    const/4 v4, 0x5

    .line 793
    iput v4, v2, Lmmn;->c:I

    .line 794
    .line 795
    invoke-static {v0, v2}, Lacyz;->q(Lycb;Lacvx;)Ljava/lang/Object;

    .line 796
    .line 797
    .line 798
    move-result-object v0

    .line 799
    if-eq v0, v3, :cond_21

    .line 800
    .line 801
    :goto_d
    iget-object v0, v1, Lmmo;->f:Lwrk;

    .line 802
    .line 803
    invoke-virtual {v0}, Lwrk;->e()Ljava/lang/Object;

    .line 804
    .line 805
    .line 806
    move-result-object v0

    .line 807
    check-cast v0, Lmnc;

    .line 808
    .line 809
    if-eqz v0, :cond_1d

    .line 810
    .line 811
    invoke-interface {v0}, Lmnc;->a()V
    :try_end_4
    .catch Ltxe; {:try_start_4 .. :try_end_4} :catch_1
    .catch Ljava/lang/Exception; {:try_start_4 .. :try_end_4} :catch_0

    .line 812
    .line 813
    .line 814
    :cond_1d
    :goto_e
    sget-object v3, Lactx;->a:Lactx;

    .line 815
    .line 816
    goto :goto_f

    .line 817
    :catch_0
    move-exception v0

    .line 818
    iget-object v1, v1, Lmmo;->f:Lwrk;

    .line 819
    .line 820
    invoke-virtual {v1}, Lwrk;->e()Ljava/lang/Object;

    .line 821
    .line 822
    .line 823
    move-result-object v1

    .line 824
    check-cast v1, Lmnc;

    .line 825
    .line 826
    if-eqz v1, :cond_1e

    .line 827
    .line 828
    invoke-interface {v1}, Lmnc;->a()V

    .line 829
    .line 830
    .line 831
    :cond_1e
    throw v0

    .line 832
    :catch_1
    move-exception v0

    .line 833
    iget-object v1, v1, Lmmo;->f:Lwrk;

    .line 834
    .line 835
    invoke-virtual {v1}, Lwrk;->f()Z

    .line 836
    .line 837
    .line 838
    move-result v2

    .line 839
    if-eqz v2, :cond_20

    .line 840
    .line 841
    iget-object v2, v0, Ltxe;->a:Ltxd;

    .line 842
    .line 843
    if-eqz v2, :cond_1f

    .line 844
    .line 845
    invoke-virtual {v2}, Ltxd;->ordinal()I

    .line 846
    .line 847
    .line 848
    :cond_1f
    invoke-virtual {v1}, Lwrk;->b()Ljava/lang/Object;

    .line 849
    .line 850
    .line 851
    move-result-object v1

    .line 852
    check-cast v1, Lmnc;

    .line 853
    .line 854
    invoke-interface {v1}, Lmnc;->a()V

    .line 855
    .line 856
    .line 857
    :cond_20
    throw v0

    .line 858
    :cond_21
    :goto_f
    return-object v3
.end method
