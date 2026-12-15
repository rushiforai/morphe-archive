.class public final Lrbc;
.super Lqhj;
.source "PG"


# static fields
.field public static final a:[Lqic;

.field private static final f:Lxhg;


# instance fields
.field private final g:Lrbb;


# direct methods
.method static constructor <clinit>()V
    .locals 3

    .line 1
    const/4 v0, 0x3

    .line 2
    new-array v0, v0, [Lqic;

    .line 3
    .line 4
    const/4 v1, 0x0

    .line 5
    sget-object v2, Lojk;->b:Lojk;

    .line 6
    .line 7
    aput-object v2, v0, v1

    .line 8
    .line 9
    const/4 v1, 0x1

    .line 10
    sget-object v2, Lpjs;->b:Lpjs;

    .line 11
    .line 12
    aput-object v2, v0, v1

    .line 13
    .line 14
    const/4 v1, 0x2

    .line 15
    sget-object v2, Lqcz;->b:Lqcz;

    .line 16
    .line 17
    aput-object v2, v0, v1

    .line 18
    .line 19
    sput-object v0, Lrbc;->a:[Lqic;

    .line 20
    .line 21
    const-string v0, "com/google/android/libraries/inputmethod/primes2/common/metricsprocessor/PrimesMetricsProcessorHelper"

    .line 22
    .line 23
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 24
    .line 25
    .line 26
    move-result-object v0

    .line 27
    sput-object v0, Lrbc;->f:Lxhg;

    .line 28
    .line 29
    return-void
.end method

.method public constructor <init>(Lrbb;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Lqhj;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lrbc;->g:Lrbb;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a()[Lqic;
    .locals 0

    .line 1
    sget-object p0, Lrbc;->a:[Lqic;

    .line 2
    .line 3
    return-object p0
.end method

.method protected final b(Lqic;[Ljava/lang/Object;)Z
    .locals 10

    .line 1
    sget-object v0, Lojk;->b:Lojk;

    .line 2
    .line 3
    const/4 v1, 0x5

    .line 4
    const/4 v2, 0x2

    .line 5
    const/4 v3, 0x1

    .line 6
    const/4 v4, 0x0

    .line 7
    if-ne v0, p1, :cond_2

    .line 8
    .line 9
    iget-object p0, p0, Lrbc;->g:Lrbb;

    .line 10
    .line 11
    aget-object p1, p2, v4

    .line 12
    .line 13
    check-cast p1, Lojj;

    .line 14
    .line 15
    if-nez p1, :cond_0

    .line 16
    .line 17
    const-string p2, "event"

    .line 18
    .line 19
    invoke-static {p2}, Lacyo;->i(Ljava/lang/String;)V

    .line 20
    .line 21
    .line 22
    :cond_0
    iget p1, p1, Lojj;->w:I

    .line 23
    .line 24
    const-wide v4, 0x3f847ae147ae147bL    # 0.01

    .line 25
    .line 26
    .line 27
    .line 28
    .line 29
    if-ne p1, v2, :cond_1

    .line 30
    .line 31
    new-instance p1, Lusg;

    .line 32
    .line 33
    const-string p2, "KEY_EVENT_TAP"

    .line 34
    .line 35
    invoke-direct {p1, p2}, Lusg;-><init>(Ljava/lang/String;)V

    .line 36
    .line 37
    .line 38
    invoke-virtual {p0, p1, v4, v5}, Lrbb;->c(Lusg;D)V

    .line 39
    .line 40
    .line 41
    return v3

    .line 42
    :cond_1
    if-ne p1, v1, :cond_11

    .line 43
    .line 44
    new-instance p1, Lusg;

    .line 45
    .line 46
    const-string p2, "KEY_EVENT_GESTURE"

    .line 47
    .line 48
    invoke-direct {p1, p2}, Lusg;-><init>(Ljava/lang/String;)V

    .line 49
    .line 50
    .line 51
    invoke-virtual {p0, p1, v4, v5}, Lrbb;->c(Lusg;D)V

    .line 52
    .line 53
    .line 54
    return v3

    .line 55
    :cond_2
    sget-object v0, Lpjs;->b:Lpjs;

    .line 56
    .line 57
    const-string v5, "the 1th argument is null!"

    .line 58
    .line 59
    const-string v6, "doProcessMetrics"

    .line 60
    .line 61
    const-string v7, "com/google/android/libraries/inputmethod/primes2/common/metricsprocessor/PrimesMetricsProcessorHelper"

    .line 62
    .line 63
    const-string v8, "PrimesMetricsProcessorHelper.java"

    .line 64
    .line 65
    if-ne v0, p1, :cond_5

    .line 66
    .line 67
    aget-object p1, p2, v4

    .line 68
    .line 69
    if-nez p1, :cond_3

    .line 70
    .line 71
    sget-object p0, Lrbc;->f:Lxhg;

    .line 72
    .line 73
    sget-object p1, Lood;->a:Lood;

    .line 74
    .line 75
    invoke-virtual {p0, p1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 76
    .line 77
    .line 78
    move-result-object p0

    .line 79
    const/16 p1, 0x21

    .line 80
    .line 81
    invoke-interface {p0, v7, v6, p1, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 82
    .line 83
    .line 84
    move-result-object p0

    .line 85
    check-cast p0, Lxhd;

    .line 86
    .line 87
    const-string p1, "the 0th argument is null!"

    .line 88
    .line 89
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 90
    .line 91
    .line 92
    goto/16 :goto_1

    .line 93
    .line 94
    :cond_3
    aget-object v0, p2, v3

    .line 95
    .line 96
    if-nez v0, :cond_4

    .line 97
    .line 98
    sget-object p0, Lrbc;->f:Lxhg;

    .line 99
    .line 100
    sget-object p1, Lood;->a:Lood;

    .line 101
    .line 102
    invoke-virtual {p0, p1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 103
    .line 104
    .line 105
    move-result-object p0

    .line 106
    const/16 p1, 0x25

    .line 107
    .line 108
    invoke-interface {p0, v7, v6, p1, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 109
    .line 110
    .line 111
    move-result-object p0

    .line 112
    check-cast p0, Lxhd;

    .line 113
    .line 114
    invoke-interface {p0, v5}, Lxhd;->t(Ljava/lang/String;)V

    .line 115
    .line 116
    .line 117
    goto/16 :goto_1

    .line 118
    .line 119
    :cond_4
    iget-object p0, p0, Lrbc;->g:Lrbb;

    .line 120
    .line 121
    check-cast p1, Ljava/lang/Number;

    .line 122
    .line 123
    invoke-virtual {p1}, Ljava/lang/Number;->longValue()J

    .line 124
    .line 125
    .line 126
    aget-object p1, p2, v3

    .line 127
    .line 128
    check-cast p1, Ljava/lang/Number;

    .line 129
    .line 130
    invoke-virtual {p1}, Ljava/lang/Number;->longValue()J

    .line 131
    .line 132
    .line 133
    new-instance p1, Lusg;

    .line 134
    .line 135
    const-string p2, "IMS_ON_CREATE"

    .line 136
    .line 137
    invoke-direct {p1, p2}, Lusg;-><init>(Ljava/lang/String;)V

    .line 138
    .line 139
    .line 140
    const-wide v0, 0x3fd999999999999aL    # 0.4

    .line 141
    .line 142
    .line 143
    .line 144
    .line 145
    invoke-virtual {p0, p1, v0, v1}, Lrbb;->c(Lusg;D)V

    .line 146
    .line 147
    .line 148
    return v3

    .line 149
    :cond_5
    sget-object v0, Lqcz;->b:Lqcz;

    .line 150
    .line 151
    if-ne v0, p1, :cond_10

    .line 152
    .line 153
    aget-object p1, p2, v3

    .line 154
    .line 155
    if-nez p1, :cond_6

    .line 156
    .line 157
    sget-object p0, Lrbc;->f:Lxhg;

    .line 158
    .line 159
    sget-object p1, Lood;->a:Lood;

    .line 160
    .line 161
    invoke-virtual {p0, p1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 162
    .line 163
    .line 164
    move-result-object p0

    .line 165
    const/16 p1, 0x2c

    .line 166
    .line 167
    invoke-interface {p0, v7, v6, p1, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 168
    .line 169
    .line 170
    move-result-object p0

    .line 171
    check-cast p0, Lxhd;

    .line 172
    .line 173
    invoke-interface {p0, v5}, Lxhd;->t(Ljava/lang/String;)V

    .line 174
    .line 175
    .line 176
    goto/16 :goto_1

    .line 177
    .line 178
    :cond_6
    aget-object v0, p2, v2

    .line 179
    .line 180
    if-nez v0, :cond_7

    .line 181
    .line 182
    sget-object p0, Lrbc;->f:Lxhg;

    .line 183
    .line 184
    sget-object p1, Lood;->a:Lood;

    .line 185
    .line 186
    invoke-virtual {p0, p1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 187
    .line 188
    .line 189
    move-result-object p0

    .line 190
    const/16 p1, 0x30

    .line 191
    .line 192
    invoke-interface {p0, v7, v6, p1, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 193
    .line 194
    .line 195
    move-result-object p0

    .line 196
    check-cast p0, Lxhd;

    .line 197
    .line 198
    const-string p1, "the 2th argument is null!"

    .line 199
    .line 200
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 201
    .line 202
    .line 203
    goto/16 :goto_1

    .line 204
    .line 205
    :cond_7
    const/4 v0, 0x3

    .line 206
    aget-object v5, p2, v0

    .line 207
    .line 208
    if-nez v5, :cond_8

    .line 209
    .line 210
    sget-object p0, Lrbc;->f:Lxhg;

    .line 211
    .line 212
    sget-object p1, Lood;->a:Lood;

    .line 213
    .line 214
    invoke-virtual {p0, p1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 215
    .line 216
    .line 217
    move-result-object p0

    .line 218
    const/16 p1, 0x34

    .line 219
    .line 220
    invoke-interface {p0, v7, v6, p1, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 221
    .line 222
    .line 223
    move-result-object p0

    .line 224
    check-cast p0, Lxhd;

    .line 225
    .line 226
    const-string p1, "the 3th argument is null!"

    .line 227
    .line 228
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 229
    .line 230
    .line 231
    goto/16 :goto_1

    .line 232
    .line 233
    :cond_8
    const/4 v5, 0x4

    .line 234
    aget-object v9, p2, v5

    .line 235
    .line 236
    if-nez v9, :cond_9

    .line 237
    .line 238
    sget-object p0, Lrbc;->f:Lxhg;

    .line 239
    .line 240
    sget-object p1, Lood;->a:Lood;

    .line 241
    .line 242
    invoke-virtual {p0, p1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 243
    .line 244
    .line 245
    move-result-object p0

    .line 246
    const/16 p1, 0x38

    .line 247
    .line 248
    invoke-interface {p0, v7, v6, p1, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 249
    .line 250
    .line 251
    move-result-object p0

    .line 252
    check-cast p0, Lxhd;

    .line 253
    .line 254
    const-string p1, "the 4th argument is null!"

    .line 255
    .line 256
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 257
    .line 258
    .line 259
    goto/16 :goto_1

    .line 260
    .line 261
    :cond_9
    aget-object v9, p2, v1

    .line 262
    .line 263
    if-nez v9, :cond_a

    .line 264
    .line 265
    sget-object p0, Lrbc;->f:Lxhg;

    .line 266
    .line 267
    sget-object p1, Lood;->a:Lood;

    .line 268
    .line 269
    invoke-virtual {p0, p1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 270
    .line 271
    .line 272
    move-result-object p0

    .line 273
    const/16 p1, 0x3c

    .line 274
    .line 275
    invoke-interface {p0, v7, v6, p1, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 276
    .line 277
    .line 278
    move-result-object p0

    .line 279
    check-cast p0, Lxhd;

    .line 280
    .line 281
    const-string p1, "the 5th argument is null!"

    .line 282
    .line 283
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 284
    .line 285
    .line 286
    goto/16 :goto_1

    .line 287
    .line 288
    :cond_a
    iget-object p0, p0, Lrbc;->g:Lrbb;

    .line 289
    .line 290
    aget-object v4, p2, v4

    .line 291
    .line 292
    check-cast v4, Lqcr;

    .line 293
    .line 294
    check-cast p1, Ljava/lang/Number;

    .line 295
    .line 296
    invoke-virtual {p1}, Ljava/lang/Number;->intValue()I

    .line 297
    .line 298
    .line 299
    aget-object p1, p2, v2

    .line 300
    .line 301
    check-cast p1, Ljava/lang/Number;

    .line 302
    .line 303
    invoke-virtual {p1}, Ljava/lang/Number;->intValue()I

    .line 304
    .line 305
    .line 306
    aget-object p1, p2, v0

    .line 307
    .line 308
    check-cast p1, Ljava/lang/Number;

    .line 309
    .line 310
    invoke-virtual {p1}, Ljava/lang/Number;->longValue()J

    .line 311
    .line 312
    .line 313
    move-result-wide v6

    .line 314
    aget-object p1, p2, v5

    .line 315
    .line 316
    check-cast p1, Ljava/lang/Number;

    .line 317
    .line 318
    invoke-virtual {p1}, Ljava/lang/Number;->intValue()I

    .line 319
    .line 320
    .line 321
    aget-object p1, p2, v1

    .line 322
    .line 323
    check-cast p1, Ljava/lang/Boolean;

    .line 324
    .line 325
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 326
    .line 327
    .line 328
    if-nez v4, :cond_b

    .line 329
    .line 330
    const-string p1, "feature"

    .line 331
    .line 332
    invoke-static {p1}, Lacyo;->i(Ljava/lang/String;)V

    .line 333
    .line 334
    .line 335
    :cond_b
    const-wide/16 p1, 0x7d0

    .line 336
    .line 337
    cmp-long p1, v6, p1

    .line 338
    .line 339
    if-ltz p1, :cond_11

    .line 340
    .line 341
    sget-object p1, Lqcr;->a:Ljava/util/Map;

    .line 342
    .line 343
    invoke-virtual {v4}, Lqcr;->ordinal()I

    .line 344
    .line 345
    .line 346
    move-result p1

    .line 347
    if-eqz p1, :cond_f

    .line 348
    .line 349
    if-eq p1, v3, :cond_e

    .line 350
    .line 351
    if-eq p1, v2, :cond_d

    .line 352
    .line 353
    if-ne p1, v0, :cond_c

    .line 354
    .line 355
    new-instance p1, Lusg;

    .line 356
    .line 357
    const-string p2, "MemoryBudget.OverBudget.DefaultInvisible"

    .line 358
    .line 359
    invoke-direct {p1, p2}, Lusg;-><init>(Ljava/lang/String;)V

    .line 360
    .line 361
    .line 362
    goto :goto_0

    .line 363
    :cond_c
    new-instance p0, Lacti;

    .line 364
    .line 365
    invoke-direct {p0}, Lacti;-><init>()V

    .line 366
    .line 367
    .line 368
    throw p0

    .line 369
    :cond_d
    new-instance p1, Lusg;

    .line 370
    .line 371
    const-string p2, "MemoryBudget.OverBudget.DefaultVisible"

    .line 372
    .line 373
    invoke-direct {p1, p2}, Lusg;-><init>(Ljava/lang/String;)V

    .line 374
    .line 375
    .line 376
    goto :goto_0

    .line 377
    :cond_e
    new-instance p1, Lusg;

    .line 378
    .line 379
    const-string p2, "MemoryBudget.OverBudget.Default"

    .line 380
    .line 381
    invoke-direct {p1, p2}, Lusg;-><init>(Ljava/lang/String;)V

    .line 382
    .line 383
    .line 384
    goto :goto_0

    .line 385
    :cond_f
    new-instance p1, Lusg;

    .line 386
    .line 387
    const-string p2, "MemoryBudget.OverBudget.Unknown"

    .line 388
    .line 389
    invoke-direct {p1, p2}, Lusg;-><init>(Ljava/lang/String;)V

    .line 390
    .line 391
    .line 392
    :goto_0
    sget-object p2, Lrbb;->a:Lomh;

    .line 393
    .line 394
    invoke-interface {p2}, Lomh;->g()Ljava/lang/Object;

    .line 395
    .line 396
    .line 397
    move-result-object p2

    .line 398
    const-string v0, "getValue(...)"

    .line 399
    .line 400
    invoke-static {p2, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 401
    .line 402
    .line 403
    check-cast p2, Ljava/lang/Number;

    .line 404
    .line 405
    invoke-virtual {p2}, Ljava/lang/Number;->doubleValue()D

    .line 406
    .line 407
    .line 408
    move-result-wide v0

    .line 409
    invoke-virtual {p0, p1, v0, v1}, Lrbb;->c(Lusg;D)V

    .line 410
    .line 411
    .line 412
    goto :goto_2

    .line 413
    :cond_10
    sget-object p0, Lrbc;->f:Lxhg;

    .line 414
    .line 415
    sget-object p2, Lood;->a:Lood;

    .line 416
    .line 417
    invoke-virtual {p0, p2}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 418
    .line 419
    .line 420
    move-result-object p0

    .line 421
    const/16 p2, 0x42

    .line 422
    .line 423
    invoke-interface {p0, v7, v6, p2, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 424
    .line 425
    .line 426
    move-result-object p0

    .line 427
    check-cast p0, Lxhd;

    .line 428
    .line 429
    const-string p2, "unhandled metricsType: %s"

    .line 430
    .line 431
    invoke-interface {p0, p2, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 432
    .line 433
    .line 434
    :goto_1
    move v3, v4

    .line 435
    :cond_11
    :goto_2
    return v3
.end method
