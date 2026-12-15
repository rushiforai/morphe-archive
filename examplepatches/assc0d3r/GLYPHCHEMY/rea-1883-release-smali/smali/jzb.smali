.class public final Ljzb;
.super Lqhj;
.source "PG"


# static fields
.field public static final a:[Lqic;

.field private static final f:Lxhg;


# instance fields
.field private final g:Ljza;


# direct methods
.method static constructor <clinit>()V
    .locals 3

    .line 1
    const/16 v0, 0xa

    .line 2
    .line 3
    new-array v0, v0, [Lqic;

    .line 4
    .line 5
    const/4 v1, 0x0

    .line 6
    sget-object v2, Lpjs;->f:Lpjs;

    .line 7
    .line 8
    aput-object v2, v0, v1

    .line 9
    .line 10
    const/4 v1, 0x1

    .line 11
    sget-object v2, Lrhz;->j:Lrhz;

    .line 12
    .line 13
    aput-object v2, v0, v1

    .line 14
    .line 15
    const/4 v1, 0x2

    .line 16
    sget-object v2, Lrhz;->k:Lrhz;

    .line 17
    .line 18
    aput-object v2, v0, v1

    .line 19
    .line 20
    const/4 v1, 0x3

    .line 21
    sget-object v2, Lrhz;->i:Lrhz;

    .line 22
    .line 23
    aput-object v2, v0, v1

    .line 24
    .line 25
    const/4 v1, 0x4

    .line 26
    sget-object v2, Lrhz;->h:Lrhz;

    .line 27
    .line 28
    aput-object v2, v0, v1

    .line 29
    .line 30
    const/4 v1, 0x5

    .line 31
    sget-object v2, Lrhz;->b:Lrhz;

    .line 32
    .line 33
    aput-object v2, v0, v1

    .line 34
    .line 35
    const/4 v1, 0x6

    .line 36
    sget-object v2, Lrhz;->e:Lrhz;

    .line 37
    .line 38
    aput-object v2, v0, v1

    .line 39
    .line 40
    const/4 v1, 0x7

    .line 41
    sget-object v2, Lrhz;->d:Lrhz;

    .line 42
    .line 43
    aput-object v2, v0, v1

    .line 44
    .line 45
    const/16 v1, 0x8

    .line 46
    .line 47
    sget-object v2, Lrhz;->c:Lrhz;

    .line 48
    .line 49
    aput-object v2, v0, v1

    .line 50
    .line 51
    const/16 v1, 0x9

    .line 52
    .line 53
    sget-object v2, Lrhz;->a:Lrhz;

    .line 54
    .line 55
    aput-object v2, v0, v1

    .line 56
    .line 57
    sput-object v0, Ljzb;->a:[Lqic;

    .line 58
    .line 59
    const-string v0, "com/google/android/apps/inputmethod/libs/spellchecker/metrics/SpellCheckerMetricsProcessorHelper"

    .line 60
    .line 61
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 62
    .line 63
    .line 64
    move-result-object v0

    .line 65
    sput-object v0, Ljzb;->f:Lxhg;

    .line 66
    .line 67
    return-void
.end method

.method public constructor <init>(Ljza;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Lqhj;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Ljzb;->g:Ljza;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a()[Lqic;
    .locals 0

    .line 1
    sget-object p0, Ljzb;->a:[Lqic;

    .line 2
    .line 3
    return-object p0
.end method

.method protected final b(Lqic;[Ljava/lang/Object;)Z
    .locals 12

    .line 1
    sget-object v0, Lpjs;->f:Lpjs;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const/4 v2, 0x1

    .line 5
    if-ne v0, p1, :cond_1

    .line 6
    .line 7
    iget-object v3, p0, Ljzb;->g:Ljza;

    .line 8
    .line 9
    aget-object p0, p2, v1

    .line 10
    .line 11
    check-cast p0, Lxtk;

    .line 12
    .line 13
    iget-object p0, v3, Ljza;->f:Laawz;

    .line 14
    .line 15
    iget-object p1, p0, Laawz;->b:Laaxe;

    .line 16
    .line 17
    check-cast p1, Lxvp;

    .line 18
    .line 19
    iget-object p1, p1, Lxvp;->d:Laaxu;

    .line 20
    .line 21
    invoke-interface {p1}, Laaxu;->size()I

    .line 22
    .line 23
    .line 24
    move-result p1

    .line 25
    if-lez p1, :cond_0

    .line 26
    .line 27
    iget-object v4, v3, Ljza;->e:Laawz;

    .line 28
    .line 29
    invoke-virtual {v4}, Laawz;->O()V

    .line 30
    .line 31
    .line 32
    iget-object p1, v4, Laawz;->b:Laaxe;

    .line 33
    .line 34
    check-cast p1, Lxqz;

    .line 35
    .line 36
    invoke-virtual {p0}, Laawz;->J()Laaxe;

    .line 37
    .line 38
    .line 39
    move-result-object p2

    .line 40
    check-cast p2, Lxvp;

    .line 41
    .line 42
    sget-object v0, Lxqz;->a:Lxqz;

    .line 43
    .line 44
    invoke-static {p2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 45
    .line 46
    .line 47
    iput-object p2, p1, Lxqz;->p:Lxvp;

    .line 48
    .line 49
    iget p2, p1, Lxqz;->b:I

    .line 50
    .line 51
    or-int/lit16 p2, p2, 0x800

    .line 52
    .line 53
    iput p2, p1, Lxqz;->b:I

    .line 54
    .line 55
    iget-wide v6, v3, Ljza;->b:J

    .line 56
    .line 57
    iget-wide v8, v3, Ljza;->c:J

    .line 58
    .line 59
    const/16 v5, 0x12d

    .line 60
    .line 61
    invoke-virtual/range {v3 .. v9}, Ljza;->e(Laawz;IJJ)V

    .line 62
    .line 63
    .line 64
    :cond_0
    invoke-virtual {p0}, Laawz;->R()V

    .line 65
    .line 66
    .line 67
    invoke-virtual {p0}, Laawz;->O()V

    .line 68
    .line 69
    .line 70
    iget-object p0, p0, Laawz;->b:Laaxe;

    .line 71
    .line 72
    check-cast p0, Lxvp;

    .line 73
    .line 74
    iget p1, p0, Lxvp;->b:I

    .line 75
    .line 76
    or-int/2addr p1, v2

    .line 77
    iput p1, p0, Lxvp;->b:I

    .line 78
    .line 79
    iput-boolean v2, p0, Lxvp;->c:Z

    .line 80
    .line 81
    iget-object p0, v3, Ljza;->d:Ljzf;

    .line 82
    .line 83
    invoke-virtual {p0}, Ljzf;->a()V

    .line 84
    .line 85
    .line 86
    goto/16 :goto_2

    .line 87
    .line 88
    :cond_1
    sget-object v0, Lrhz;->j:Lrhz;

    .line 89
    .line 90
    if-ne v0, p1, :cond_2

    .line 91
    .line 92
    iget-object p0, p0, Ljzb;->g:Ljza;

    .line 93
    .line 94
    aget-object p1, p2, v1

    .line 95
    .line 96
    check-cast p1, Lxvn;

    .line 97
    .line 98
    aget-object p2, p2, v2

    .line 99
    .line 100
    check-cast p2, Ljava/lang/String;

    .line 101
    .line 102
    invoke-virtual {p0, p1, p2}, Ljza;->c(Lxvn;Ljava/lang/String;)V

    .line 103
    .line 104
    .line 105
    goto/16 :goto_2

    .line 106
    .line 107
    :cond_2
    sget-object v0, Lrhz;->k:Lrhz;

    .line 108
    .line 109
    if-ne v0, p1, :cond_3

    .line 110
    .line 111
    iget-object p0, p0, Ljzb;->g:Ljza;

    .line 112
    .line 113
    aget-object p1, p2, v1

    .line 114
    .line 115
    check-cast p1, Lxvn;

    .line 116
    .line 117
    aget-object p2, p2, v2

    .line 118
    .line 119
    check-cast p2, Ljava/lang/String;

    .line 120
    .line 121
    invoke-virtual {p0, p1, p2}, Ljza;->c(Lxvn;Ljava/lang/String;)V

    .line 122
    .line 123
    .line 124
    goto/16 :goto_2

    .line 125
    .line 126
    :cond_3
    sget-object v0, Lrhz;->i:Lrhz;

    .line 127
    .line 128
    if-ne v0, p1, :cond_4

    .line 129
    .line 130
    iget-object p0, p0, Ljzb;->g:Ljza;

    .line 131
    .line 132
    aget-object p1, p2, v1

    .line 133
    .line 134
    check-cast p1, Lxvn;

    .line 135
    .line 136
    aget-object p2, p2, v2

    .line 137
    .line 138
    check-cast p2, Ljava/lang/String;

    .line 139
    .line 140
    invoke-virtual {p0, p1, p2}, Ljza;->c(Lxvn;Ljava/lang/String;)V

    .line 141
    .line 142
    .line 143
    goto/16 :goto_2

    .line 144
    .line 145
    :cond_4
    sget-object v0, Lrhz;->h:Lrhz;

    .line 146
    .line 147
    if-ne v0, p1, :cond_5

    .line 148
    .line 149
    iget-object p0, p0, Ljzb;->g:Ljza;

    .line 150
    .line 151
    aget-object p1, p2, v1

    .line 152
    .line 153
    check-cast p1, Lxvn;

    .line 154
    .line 155
    aget-object p2, p2, v2

    .line 156
    .line 157
    check-cast p2, Ljava/lang/String;

    .line 158
    .line 159
    invoke-virtual {p0, p1, p2}, Ljza;->c(Lxvn;Ljava/lang/String;)V

    .line 160
    .line 161
    .line 162
    goto/16 :goto_2

    .line 163
    .line 164
    :cond_5
    sget-object v0, Lrhz;->b:Lrhz;

    .line 165
    .line 166
    const-string v3, "the 3th argument is null!"

    .line 167
    .line 168
    const-string v4, "the 2th argument is null!"

    .line 169
    .line 170
    const-string v5, "the 1th argument is null!"

    .line 171
    .line 172
    const/4 v6, 0x3

    .line 173
    const/4 v7, 0x4

    .line 174
    const-string v8, "doProcessMetrics"

    .line 175
    .line 176
    const-string v9, "com/google/android/apps/inputmethod/libs/spellchecker/metrics/SpellCheckerMetricsProcessorHelper"

    .line 177
    .line 178
    const/4 v10, 0x2

    .line 179
    const-string v11, "SpellCheckerMetricsProcessorHelper.java"

    .line 180
    .line 181
    if-ne v0, p1, :cond_b

    .line 182
    .line 183
    aget-object p1, p2, v1

    .line 184
    .line 185
    if-nez p1, :cond_6

    .line 186
    .line 187
    sget-object p0, Ljzb;->f:Lxhg;

    .line 188
    .line 189
    sget-object p1, Lood;->a:Lood;

    .line 190
    .line 191
    invoke-virtual {p0, p1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 192
    .line 193
    .line 194
    move-result-object p0

    .line 195
    const/16 p1, 0x2d

    .line 196
    .line 197
    invoke-interface {p0, v9, v8, p1, v11}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 198
    .line 199
    .line 200
    move-result-object p0

    .line 201
    check-cast p0, Lxhd;

    .line 202
    .line 203
    const-string p1, "the 0th argument is null!"

    .line 204
    .line 205
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 206
    .line 207
    .line 208
    return v1

    .line 209
    :cond_6
    aget-object v0, p2, v2

    .line 210
    .line 211
    if-nez v0, :cond_7

    .line 212
    .line 213
    sget-object p0, Ljzb;->f:Lxhg;

    .line 214
    .line 215
    sget-object p1, Lood;->a:Lood;

    .line 216
    .line 217
    invoke-virtual {p0, p1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 218
    .line 219
    .line 220
    move-result-object p0

    .line 221
    const/16 p1, 0x31

    .line 222
    .line 223
    invoke-interface {p0, v9, v8, p1, v11}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 224
    .line 225
    .line 226
    move-result-object p0

    .line 227
    check-cast p0, Lxhd;

    .line 228
    .line 229
    invoke-interface {p0, v5}, Lxhd;->t(Ljava/lang/String;)V

    .line 230
    .line 231
    .line 232
    return v1

    .line 233
    :cond_7
    aget-object v0, p2, v10

    .line 234
    .line 235
    if-nez v0, :cond_8

    .line 236
    .line 237
    sget-object p0, Ljzb;->f:Lxhg;

    .line 238
    .line 239
    sget-object p1, Lood;->a:Lood;

    .line 240
    .line 241
    invoke-virtual {p0, p1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 242
    .line 243
    .line 244
    move-result-object p0

    .line 245
    const/16 p1, 0x35

    .line 246
    .line 247
    invoke-interface {p0, v9, v8, p1, v11}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 248
    .line 249
    .line 250
    move-result-object p0

    .line 251
    check-cast p0, Lxhd;

    .line 252
    .line 253
    invoke-interface {p0, v4}, Lxhd;->t(Ljava/lang/String;)V

    .line 254
    .line 255
    .line 256
    return v1

    .line 257
    :cond_8
    aget-object v0, p2, v6

    .line 258
    .line 259
    if-nez v0, :cond_9

    .line 260
    .line 261
    sget-object p0, Ljzb;->f:Lxhg;

    .line 262
    .line 263
    sget-object p1, Lood;->a:Lood;

    .line 264
    .line 265
    invoke-virtual {p0, p1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 266
    .line 267
    .line 268
    move-result-object p0

    .line 269
    const/16 p1, 0x39

    .line 270
    .line 271
    invoke-interface {p0, v9, v8, p1, v11}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 272
    .line 273
    .line 274
    move-result-object p0

    .line 275
    check-cast p0, Lxhd;

    .line 276
    .line 277
    invoke-interface {p0, v3}, Lxhd;->t(Ljava/lang/String;)V

    .line 278
    .line 279
    .line 280
    return v1

    .line 281
    :cond_9
    iget-object p0, p0, Ljzb;->g:Ljza;

    .line 282
    .line 283
    check-cast p1, Ljava/lang/Boolean;

    .line 284
    .line 285
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 286
    .line 287
    .line 288
    move-result p1

    .line 289
    aget-object v0, p2, v2

    .line 290
    .line 291
    check-cast v0, Ljava/lang/Number;

    .line 292
    .line 293
    invoke-virtual {v0}, Ljava/lang/Number;->intValue()I

    .line 294
    .line 295
    .line 296
    move-result v0

    .line 297
    aget-object v1, p2, v10

    .line 298
    .line 299
    check-cast v1, Ljava/lang/Number;

    .line 300
    .line 301
    invoke-virtual {v1}, Ljava/lang/Number;->intValue()I

    .line 302
    .line 303
    .line 304
    move-result v1

    .line 305
    aget-object p2, p2, v6

    .line 306
    .line 307
    check-cast p2, Ljava/lang/Number;

    .line 308
    .line 309
    invoke-virtual {p2}, Ljava/lang/Number;->longValue()J

    .line 310
    .line 311
    .line 312
    move-result-wide v3

    .line 313
    iget-object p2, p0, Ljza;->a:Lqia;

    .line 314
    .line 315
    check-cast p2, Lqhj;

    .line 316
    .line 317
    iget-wide v5, p2, Lqhj;->c:J

    .line 318
    .line 319
    iput-wide v5, p0, Ljza;->b:J

    .line 320
    .line 321
    iget-wide v5, p2, Lqhj;->d:J

    .line 322
    .line 323
    iput-wide v5, p0, Ljza;->c:J

    .line 324
    .line 325
    sget-object p2, Lxvr;->a:Lxvr;

    .line 326
    .line 327
    invoke-virtual {p2}, Laaxe;->n()Laawz;

    .line 328
    .line 329
    .line 330
    move-result-object p2

    .line 331
    invoke-virtual {p2}, Laawz;->O()V

    .line 332
    .line 333
    .line 334
    iget-object v5, p2, Laawz;->b:Laaxe;

    .line 335
    .line 336
    check-cast v5, Lxvr;

    .line 337
    .line 338
    iget v6, v5, Lxvr;->b:I

    .line 339
    .line 340
    or-int/2addr v6, v2

    .line 341
    iput v6, v5, Lxvr;->b:I

    .line 342
    .line 343
    iput-boolean p1, v5, Lxvr;->c:Z

    .line 344
    .line 345
    invoke-virtual {p2}, Laawz;->O()V

    .line 346
    .line 347
    .line 348
    iget-object p1, p2, Laawz;->b:Laaxe;

    .line 349
    .line 350
    check-cast p1, Lxvr;

    .line 351
    .line 352
    iget v5, p1, Lxvr;->b:I

    .line 353
    .line 354
    or-int/2addr v5, v7

    .line 355
    iput v5, p1, Lxvr;->b:I

    .line 356
    .line 357
    iput v1, p1, Lxvr;->e:I

    .line 358
    .line 359
    invoke-virtual {p2}, Laawz;->O()V

    .line 360
    .line 361
    .line 362
    iget-object p1, p2, Laawz;->b:Laaxe;

    .line 363
    .line 364
    check-cast p1, Lxvr;

    .line 365
    .line 366
    iget v1, p1, Lxvr;->b:I

    .line 367
    .line 368
    or-int/lit8 v1, v1, 0x8

    .line 369
    .line 370
    iput v1, p1, Lxvr;->b:I

    .line 371
    .line 372
    iput v0, p1, Lxvr;->f:I

    .line 373
    .line 374
    invoke-virtual {p2}, Laawz;->O()V

    .line 375
    .line 376
    .line 377
    iget-object p1, p2, Laawz;->b:Laaxe;

    .line 378
    .line 379
    check-cast p1, Lxvr;

    .line 380
    .line 381
    iget v0, p1, Lxvr;->b:I

    .line 382
    .line 383
    or-int/2addr v0, v10

    .line 384
    iput v0, p1, Lxvr;->b:I

    .line 385
    .line 386
    iput-wide v3, p1, Lxvr;->d:J

    .line 387
    .line 388
    invoke-virtual {p2}, Laawz;->J()Laaxe;

    .line 389
    .line 390
    .line 391
    move-result-object p1

    .line 392
    check-cast p1, Lxvr;

    .line 393
    .line 394
    iget-object p0, p0, Ljza;->f:Laawz;

    .line 395
    .line 396
    invoke-virtual {p0}, Laawz;->O()V

    .line 397
    .line 398
    .line 399
    iget-object p0, p0, Laawz;->b:Laaxe;

    .line 400
    .line 401
    check-cast p0, Lxvp;

    .line 402
    .line 403
    sget-object p2, Lxvp;->a:Lxvp;

    .line 404
    .line 405
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 406
    .line 407
    .line 408
    iget-object p2, p0, Lxvp;->d:Laaxu;

    .line 409
    .line 410
    invoke-interface {p2}, Laaxu;->c()Z

    .line 411
    .line 412
    .line 413
    move-result v0

    .line 414
    if-nez v0, :cond_a

    .line 415
    .line 416
    invoke-interface {p2}, Laaxu;->size()I

    .line 417
    .line 418
    .line 419
    move-result v0

    .line 420
    shl-int/2addr v0, v2

    .line 421
    invoke-interface {p2, v0}, Laaxu;->e(I)Laaxu;

    .line 422
    .line 423
    .line 424
    move-result-object p2

    .line 425
    iput-object p2, p0, Lxvp;->d:Laaxu;

    .line 426
    .line 427
    :cond_a
    iget-object p0, p0, Lxvp;->d:Laaxu;

    .line 428
    .line 429
    invoke-interface {p0, p1}, Laaxu;->add(Ljava/lang/Object;)Z

    .line 430
    .line 431
    .line 432
    goto/16 :goto_2

    .line 433
    .line 434
    :cond_b
    sget-object v0, Lrhz;->e:Lrhz;

    .line 435
    .line 436
    if-ne v0, p1, :cond_e

    .line 437
    .line 438
    aget-object p1, p2, v2

    .line 439
    .line 440
    if-nez p1, :cond_c

    .line 441
    .line 442
    sget-object p0, Ljzb;->f:Lxhg;

    .line 443
    .line 444
    sget-object p1, Lood;->a:Lood;

    .line 445
    .line 446
    invoke-virtual {p0, p1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 447
    .line 448
    .line 449
    move-result-object p0

    .line 450
    const/16 p1, 0x40

    .line 451
    .line 452
    invoke-interface {p0, v9, v8, p1, v11}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 453
    .line 454
    .line 455
    move-result-object p0

    .line 456
    check-cast p0, Lxhd;

    .line 457
    .line 458
    invoke-interface {p0, v5}, Lxhd;->t(Ljava/lang/String;)V

    .line 459
    .line 460
    .line 461
    return v1

    .line 462
    :cond_c
    iget-object p0, p0, Ljzb;->g:Ljza;

    .line 463
    .line 464
    aget-object v0, p2, v1

    .line 465
    .line 466
    check-cast v0, Lxvn;

    .line 467
    .line 468
    check-cast p1, Ljava/lang/Number;

    .line 469
    .line 470
    invoke-virtual {p1}, Ljava/lang/Number;->intValue()I

    .line 471
    .line 472
    .line 473
    move-result p1

    .line 474
    aget-object p2, p2, v10

    .line 475
    .line 476
    check-cast p2, Ljava/lang/String;

    .line 477
    .line 478
    sget-object v1, Lxvo;->a:Lxvo;

    .line 479
    .line 480
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 481
    .line 482
    .line 483
    move-result-object v1

    .line 484
    invoke-virtual {v1}, Laawz;->O()V

    .line 485
    .line 486
    .line 487
    iget-object v3, v1, Laawz;->b:Laaxe;

    .line 488
    .line 489
    check-cast v3, Lxvo;

    .line 490
    .line 491
    iput v7, v3, Lxvo;->d:I

    .line 492
    .line 493
    iget v4, v3, Lxvo;->b:I

    .line 494
    .line 495
    or-int/2addr v4, v10

    .line 496
    iput v4, v3, Lxvo;->b:I

    .line 497
    .line 498
    invoke-virtual {v1}, Laawz;->O()V

    .line 499
    .line 500
    .line 501
    iget-object v3, v1, Laawz;->b:Laaxe;

    .line 502
    .line 503
    check-cast v3, Lxvo;

    .line 504
    .line 505
    iget v4, v0, Lxvn;->d:I

    .line 506
    .line 507
    iput v4, v3, Lxvo;->e:I

    .line 508
    .line 509
    iget v4, v3, Lxvo;->b:I

    .line 510
    .line 511
    or-int/2addr v4, v7

    .line 512
    iput v4, v3, Lxvo;->b:I

    .line 513
    .line 514
    invoke-virtual {v1}, Laawz;->O()V

    .line 515
    .line 516
    .line 517
    iget-object v3, v1, Laawz;->b:Laaxe;

    .line 518
    .line 519
    check-cast v3, Lxvo;

    .line 520
    .line 521
    iget v4, v3, Lxvo;->b:I

    .line 522
    .line 523
    or-int/lit8 v4, v4, 0x10

    .line 524
    .line 525
    iput v4, v3, Lxvo;->b:I

    .line 526
    .line 527
    iput p1, v3, Lxvo;->g:I

    .line 528
    .line 529
    invoke-virtual {v1}, Laawz;->O()V

    .line 530
    .line 531
    .line 532
    iget-object p1, v1, Laawz;->b:Laaxe;

    .line 533
    .line 534
    check-cast p1, Lxvo;

    .line 535
    .line 536
    invoke-static {p2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 537
    .line 538
    .line 539
    iget v3, p1, Lxvo;->b:I

    .line 540
    .line 541
    or-int/lit8 v3, v3, 0x20

    .line 542
    .line 543
    iput v3, p1, Lxvo;->b:I

    .line 544
    .line 545
    iput-object p2, p1, Lxvo;->h:Ljava/lang/String;

    .line 546
    .line 547
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 548
    .line 549
    .line 550
    move-result-object p1

    .line 551
    check-cast p1, Lxvo;

    .line 552
    .line 553
    iget-object p2, p0, Ljza;->e:Laawz;

    .line 554
    .line 555
    invoke-virtual {p2}, Laawz;->O()V

    .line 556
    .line 557
    .line 558
    iget-object v1, p2, Laawz;->b:Laaxe;

    .line 559
    .line 560
    check-cast v1, Lxqz;

    .line 561
    .line 562
    sget-object v3, Lxqz;->a:Lxqz;

    .line 563
    .line 564
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 565
    .line 566
    .line 567
    iput-object p1, v1, Lxqz;->n:Lxvo;

    .line 568
    .line 569
    iget p1, v1, Lxqz;->b:I

    .line 570
    .line 571
    or-int/lit16 p1, p1, 0x200

    .line 572
    .line 573
    iput p1, v1, Lxqz;->b:I

    .line 574
    .line 575
    const/16 p1, 0x11e

    .line 576
    .line 577
    invoke-virtual {p0, p2, p1}, Ljza;->d(Laawz;I)V

    .line 578
    .line 579
    .line 580
    sget-object p1, Ljzf;->a:Lomh;

    .line 581
    .line 582
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 583
    .line 584
    .line 585
    move-result-object p1

    .line 586
    check-cast p1, Ljava/lang/Boolean;

    .line 587
    .line 588
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 589
    .line 590
    .line 591
    move-result p1

    .line 592
    if-eqz p1, :cond_17

    .line 593
    .line 594
    iget-object p0, p0, Ljza;->d:Ljzf;

    .line 595
    .line 596
    invoke-virtual {v0}, Lxvn;->ordinal()I

    .line 597
    .line 598
    .line 599
    move-result p1

    .line 600
    if-eq p1, v2, :cond_d

    .line 601
    .line 602
    if-ne p1, v10, :cond_17

    .line 603
    .line 604
    iget-object p0, p0, Ljzf;->g:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 605
    .line 606
    invoke-virtual {p0}, Ljava/util/concurrent/atomic/AtomicInteger;->incrementAndGet()I

    .line 607
    .line 608
    .line 609
    goto/16 :goto_2

    .line 610
    .line 611
    :cond_d
    iget-object p0, p0, Ljzf;->d:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 612
    .line 613
    invoke-virtual {p0}, Ljava/util/concurrent/atomic/AtomicInteger;->incrementAndGet()I

    .line 614
    .line 615
    .line 616
    goto/16 :goto_2

    .line 617
    .line 618
    :cond_e
    sget-object v0, Lrhz;->d:Lrhz;

    .line 619
    .line 620
    if-ne v0, p1, :cond_f

    .line 621
    .line 622
    iget-object p0, p0, Ljzb;->g:Ljza;

    .line 623
    .line 624
    aget-object p1, p2, v1

    .line 625
    .line 626
    check-cast p1, Lxvn;

    .line 627
    .line 628
    aget-object p2, p2, v2

    .line 629
    .line 630
    check-cast p2, Ljava/lang/String;

    .line 631
    .line 632
    invoke-virtual {p0, p1, p2}, Ljza;->c(Lxvn;Ljava/lang/String;)V

    .line 633
    .line 634
    .line 635
    goto/16 :goto_2

    .line 636
    .line 637
    :cond_f
    sget-object v0, Lrhz;->c:Lrhz;

    .line 638
    .line 639
    if-ne v0, p1, :cond_12

    .line 640
    .line 641
    aget-object p1, p2, v10

    .line 642
    .line 643
    if-nez p1, :cond_10

    .line 644
    .line 645
    sget-object p0, Ljzb;->f:Lxhg;

    .line 646
    .line 647
    sget-object p1, Lood;->a:Lood;

    .line 648
    .line 649
    invoke-virtual {p0, p1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 650
    .line 651
    .line 652
    move-result-object p0

    .line 653
    const/16 p1, 0x4a

    .line 654
    .line 655
    invoke-interface {p0, v9, v8, p1, v11}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 656
    .line 657
    .line 658
    move-result-object p0

    .line 659
    check-cast p0, Lxhd;

    .line 660
    .line 661
    invoke-interface {p0, v4}, Lxhd;->t(Ljava/lang/String;)V

    .line 662
    .line 663
    .line 664
    return v1

    .line 665
    :cond_10
    aget-object v0, p2, v6

    .line 666
    .line 667
    if-nez v0, :cond_11

    .line 668
    .line 669
    sget-object p0, Ljzb;->f:Lxhg;

    .line 670
    .line 671
    sget-object p1, Lood;->a:Lood;

    .line 672
    .line 673
    invoke-virtual {p0, p1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 674
    .line 675
    .line 676
    move-result-object p0

    .line 677
    const/16 p1, 0x4e

    .line 678
    .line 679
    invoke-interface {p0, v9, v8, p1, v11}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 680
    .line 681
    .line 682
    move-result-object p0

    .line 683
    check-cast p0, Lxhd;

    .line 684
    .line 685
    invoke-interface {p0, v3}, Lxhd;->t(Ljava/lang/String;)V

    .line 686
    .line 687
    .line 688
    return v1

    .line 689
    :cond_11
    iget-object p0, p0, Ljzb;->g:Ljza;

    .line 690
    .line 691
    aget-object v0, p2, v1

    .line 692
    .line 693
    check-cast v0, Lskw;

    .line 694
    .line 695
    aget-object v1, p2, v2

    .line 696
    .line 697
    check-cast v1, Ljava/lang/String;

    .line 698
    .line 699
    check-cast p1, Ljava/lang/Number;

    .line 700
    .line 701
    invoke-virtual {p1}, Ljava/lang/Number;->intValue()I

    .line 702
    .line 703
    .line 704
    move-result p1

    .line 705
    aget-object p2, p2, v6

    .line 706
    .line 707
    check-cast p2, Ljava/lang/Number;

    .line 708
    .line 709
    invoke-virtual {p2}, Ljava/lang/Number;->longValue()J

    .line 710
    .line 711
    .line 712
    move-result-wide v3

    .line 713
    sget-object p2, Lxvs;->a:Lxvs;

    .line 714
    .line 715
    invoke-virtual {p2}, Laaxe;->n()Laawz;

    .line 716
    .line 717
    .line 718
    move-result-object p2

    .line 719
    iget-object v0, v0, Lskw;->n:Ljava/lang/String;

    .line 720
    .line 721
    invoke-virtual {p2}, Laawz;->O()V

    .line 722
    .line 723
    .line 724
    iget-object v5, p2, Laawz;->b:Laaxe;

    .line 725
    .line 726
    check-cast v5, Lxvs;

    .line 727
    .line 728
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 729
    .line 730
    .line 731
    iget v6, v5, Lxvs;->b:I

    .line 732
    .line 733
    or-int/2addr v6, v7

    .line 734
    iput v6, v5, Lxvs;->b:I

    .line 735
    .line 736
    iput-object v0, v5, Lxvs;->e:Ljava/lang/String;

    .line 737
    .line 738
    invoke-virtual {p2}, Laawz;->O()V

    .line 739
    .line 740
    .line 741
    iget-object v0, p2, Laawz;->b:Laaxe;

    .line 742
    .line 743
    check-cast v0, Lxvs;

    .line 744
    .line 745
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 746
    .line 747
    .line 748
    iget v5, v0, Lxvs;->b:I

    .line 749
    .line 750
    or-int/2addr v5, v2

    .line 751
    iput v5, v0, Lxvs;->b:I

    .line 752
    .line 753
    iput-object v1, v0, Lxvs;->c:Ljava/lang/String;

    .line 754
    .line 755
    invoke-virtual {p2}, Laawz;->O()V

    .line 756
    .line 757
    .line 758
    iget-object v0, p2, Laawz;->b:Laaxe;

    .line 759
    .line 760
    check-cast v0, Lxvs;

    .line 761
    .line 762
    iget v1, v0, Lxvs;->b:I

    .line 763
    .line 764
    or-int/2addr v1, v10

    .line 765
    iput v1, v0, Lxvs;->b:I

    .line 766
    .line 767
    iput p1, v0, Lxvs;->d:I

    .line 768
    .line 769
    invoke-virtual {p2}, Laawz;->O()V

    .line 770
    .line 771
    .line 772
    iget-object p1, p2, Laawz;->b:Laaxe;

    .line 773
    .line 774
    check-cast p1, Lxvs;

    .line 775
    .line 776
    iget v0, p1, Lxvs;->b:I

    .line 777
    .line 778
    or-int/lit8 v0, v0, 0x8

    .line 779
    .line 780
    iput v0, p1, Lxvs;->b:I

    .line 781
    .line 782
    iput-wide v3, p1, Lxvs;->f:J

    .line 783
    .line 784
    invoke-virtual {p2}, Laawz;->J()Laaxe;

    .line 785
    .line 786
    .line 787
    move-result-object p1

    .line 788
    check-cast p1, Lxvs;

    .line 789
    .line 790
    sget-object p2, Lxvp;->a:Lxvp;

    .line 791
    .line 792
    invoke-virtual {p2}, Laaxe;->n()Laawz;

    .line 793
    .line 794
    .line 795
    move-result-object p2

    .line 796
    invoke-virtual {p2}, Laawz;->O()V

    .line 797
    .line 798
    .line 799
    iget-object v0, p2, Laawz;->b:Laaxe;

    .line 800
    .line 801
    check-cast v0, Lxvp;

    .line 802
    .line 803
    iget v1, v0, Lxvp;->b:I

    .line 804
    .line 805
    or-int/2addr v1, v2

    .line 806
    iput v1, v0, Lxvp;->b:I

    .line 807
    .line 808
    iput-boolean v2, v0, Lxvp;->c:Z

    .line 809
    .line 810
    invoke-virtual {p2}, Laawz;->O()V

    .line 811
    .line 812
    .line 813
    iget-object v0, p2, Laawz;->b:Laaxe;

    .line 814
    .line 815
    check-cast v0, Lxvp;

    .line 816
    .line 817
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 818
    .line 819
    .line 820
    iput-object p1, v0, Lxvp;->e:Lxvs;

    .line 821
    .line 822
    iget p1, v0, Lxvp;->b:I

    .line 823
    .line 824
    or-int/2addr p1, v10

    .line 825
    iput p1, v0, Lxvp;->b:I

    .line 826
    .line 827
    invoke-virtual {p2}, Laawz;->J()Laaxe;

    .line 828
    .line 829
    .line 830
    move-result-object p1

    .line 831
    check-cast p1, Lxvp;

    .line 832
    .line 833
    iget-object p2, p0, Ljza;->e:Laawz;

    .line 834
    .line 835
    invoke-virtual {p2}, Laawz;->O()V

    .line 836
    .line 837
    .line 838
    iget-object v0, p2, Laawz;->b:Laaxe;

    .line 839
    .line 840
    check-cast v0, Lxqz;

    .line 841
    .line 842
    sget-object v1, Lxqz;->a:Lxqz;

    .line 843
    .line 844
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 845
    .line 846
    .line 847
    iput-object p1, v0, Lxqz;->p:Lxvp;

    .line 848
    .line 849
    iget p1, v0, Lxqz;->b:I

    .line 850
    .line 851
    or-int/lit16 p1, p1, 0x800

    .line 852
    .line 853
    iput p1, v0, Lxqz;->b:I

    .line 854
    .line 855
    const/16 p1, 0x12d

    .line 856
    .line 857
    invoke-virtual {p0, p2, p1}, Ljza;->d(Laawz;I)V

    .line 858
    .line 859
    .line 860
    goto/16 :goto_2

    .line 861
    .line 862
    :cond_12
    sget-object v0, Lrhz;->a:Lrhz;

    .line 863
    .line 864
    if-ne v0, p1, :cond_18

    .line 865
    .line 866
    iget-object p0, p0, Ljzb;->g:Ljza;

    .line 867
    .line 868
    aget-object p1, p2, v1

    .line 869
    .line 870
    check-cast p1, Lxvq;

    .line 871
    .line 872
    iget-object p2, p0, Ljza;->e:Laawz;

    .line 873
    .line 874
    invoke-virtual {p2}, Laawz;->O()V

    .line 875
    .line 876
    .line 877
    iget-object v0, p2, Laawz;->b:Laaxe;

    .line 878
    .line 879
    check-cast v0, Lxqz;

    .line 880
    .line 881
    sget-object v1, Lxqz;->a:Lxqz;

    .line 882
    .line 883
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 884
    .line 885
    .line 886
    iput-object p1, v0, Lxqz;->o:Lxvq;

    .line 887
    .line 888
    iget v1, v0, Lxqz;->b:I

    .line 889
    .line 890
    or-int/lit16 v1, v1, 0x400

    .line 891
    .line 892
    iput v1, v0, Lxqz;->b:I

    .line 893
    .line 894
    const/16 v0, 0x11f

    .line 895
    .line 896
    invoke-virtual {p0, p2, v0}, Ljza;->d(Laawz;I)V

    .line 897
    .line 898
    .line 899
    sget-object p2, Ljzf;->a:Lomh;

    .line 900
    .line 901
    invoke-interface {p2}, Lomh;->g()Ljava/lang/Object;

    .line 902
    .line 903
    .line 904
    move-result-object p2

    .line 905
    check-cast p2, Ljava/lang/Boolean;

    .line 906
    .line 907
    invoke-virtual {p2}, Ljava/lang/Boolean;->booleanValue()Z

    .line 908
    .line 909
    .line 910
    move-result p2

    .line 911
    if-eqz p2, :cond_17

    .line 912
    .line 913
    iget-object p1, p1, Lxvq;->d:Laaxu;

    .line 914
    .line 915
    invoke-interface {p1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 916
    .line 917
    .line 918
    move-result-object p1

    .line 919
    :goto_0
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 920
    .line 921
    .line 922
    move-result p2

    .line 923
    if-eqz p2, :cond_17

    .line 924
    .line 925
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 926
    .line 927
    .line 928
    move-result-object p2

    .line 929
    check-cast p2, Lxvo;

    .line 930
    .line 931
    iget v0, p2, Lxvo;->d:I

    .line 932
    .line 933
    invoke-static {v0}, Laakf;->e(I)I

    .line 934
    .line 935
    .line 936
    move-result v0

    .line 937
    if-nez v0, :cond_13

    .line 938
    .line 939
    move v0, v2

    .line 940
    :cond_13
    if-ne v0, v10, :cond_16

    .line 941
    .line 942
    iget p2, p2, Lxvo;->e:I

    .line 943
    .line 944
    invoke-static {p2}, Lxvn;->b(I)Lxvn;

    .line 945
    .line 946
    .line 947
    move-result-object p2

    .line 948
    if-nez p2, :cond_14

    .line 949
    .line 950
    sget-object p2, Lxvn;->a:Lxvn;

    .line 951
    .line 952
    :cond_14
    iget-object v0, p0, Ljza;->d:Ljzf;

    .line 953
    .line 954
    invoke-virtual {p2}, Lxvn;->ordinal()I

    .line 955
    .line 956
    .line 957
    move-result p2

    .line 958
    if-eq p2, v2, :cond_15

    .line 959
    .line 960
    if-ne p2, v10, :cond_16

    .line 961
    .line 962
    iget-object p2, v0, Ljzf;->e:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 963
    .line 964
    invoke-virtual {p2}, Ljava/util/concurrent/atomic/AtomicInteger;->incrementAndGet()I

    .line 965
    .line 966
    .line 967
    goto :goto_1

    .line 968
    :cond_15
    iget-object p2, v0, Ljzf;->b:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 969
    .line 970
    invoke-virtual {p2}, Ljava/util/concurrent/atomic/AtomicInteger;->incrementAndGet()I

    .line 971
    .line 972
    .line 973
    :cond_16
    :goto_1
    goto :goto_0

    .line 974
    :cond_17
    :goto_2
    move v1, v2

    .line 975
    goto :goto_3

    .line 976
    :cond_18
    sget-object p0, Ljzb;->f:Lxhg;

    .line 977
    .line 978
    sget-object p2, Lood;->a:Lood;

    .line 979
    .line 980
    invoke-virtual {p0, p2}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 981
    .line 982
    .line 983
    move-result-object p0

    .line 984
    const/16 p2, 0x57

    .line 985
    .line 986
    invoke-interface {p0, v9, v8, p2, v11}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 987
    .line 988
    .line 989
    move-result-object p0

    .line 990
    check-cast p0, Lxhd;

    .line 991
    .line 992
    const-string p2, "unhandled metricsType: %s"

    .line 993
    .line 994
    invoke-interface {p0, p2, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 995
    .line 996
    .line 997
    :goto_3
    return v1
.end method
