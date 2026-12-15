.class public final Lihq;
.super Lqhj;
.source "PG"


# static fields
.field public static final a:[Lqic;

.field private static final f:Lxhg;


# instance fields
.field private final g:Lihp;


# direct methods
.method static constructor <clinit>()V
    .locals 3

    .line 1
    const/4 v0, 0x7

    .line 2
    new-array v0, v0, [Lqic;

    .line 3
    .line 4
    const/4 v1, 0x0

    .line 5
    sget-object v2, Lgbi;->K:Lgbi;

    .line 6
    .line 7
    aput-object v2, v0, v1

    .line 8
    .line 9
    const/4 v1, 0x1

    .line 10
    sget-object v2, Lgbi;->I:Lgbi;

    .line 11
    .line 12
    aput-object v2, v0, v1

    .line 13
    .line 14
    const/4 v1, 0x2

    .line 15
    sget-object v2, Lgbi;->L:Lgbi;

    .line 16
    .line 17
    aput-object v2, v0, v1

    .line 18
    .line 19
    const/4 v1, 0x3

    .line 20
    sget-object v2, Lgbi;->J:Lgbi;

    .line 21
    .line 22
    aput-object v2, v0, v1

    .line 23
    .line 24
    const/4 v1, 0x4

    .line 25
    sget-object v2, Lojk;->b:Lojk;

    .line 26
    .line 27
    aput-object v2, v0, v1

    .line 28
    .line 29
    const/4 v1, 0x5

    .line 30
    sget-object v2, Lpir;->a:Lpir;

    .line 31
    .line 32
    aput-object v2, v0, v1

    .line 33
    .line 34
    const/4 v1, 0x6

    .line 35
    sget-object v2, Lpjs;->g:Lpjs;

    .line 36
    .line 37
    aput-object v2, v0, v1

    .line 38
    .line 39
    sput-object v0, Lihq;->a:[Lqic;

    .line 40
    .line 41
    const-string v0, "com/google/android/apps/inputmethod/libs/latin5/Latin5NativeMetricsProcessorHelper"

    .line 42
    .line 43
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 44
    .line 45
    .line 46
    move-result-object v0

    .line 47
    sput-object v0, Lihq;->f:Lxhg;

    .line 48
    .line 49
    return-void
.end method

.method public constructor <init>(Lihp;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Lqhj;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lihq;->g:Lihp;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a()[Lqic;
    .locals 0

    .line 1
    sget-object p0, Lihq;->a:[Lqic;

    .line 2
    .line 3
    return-object p0
.end method

.method protected final b(Lqic;[Ljava/lang/Object;)Z
    .locals 10

    .line 1
    sget-object v0, Lgbi;->K:Lgbi;

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    if-ne v0, p1, :cond_0

    .line 5
    .line 6
    iget-object p0, p0, Lihq;->g:Lihp;

    .line 7
    .line 8
    const-class v0, Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;

    .line 9
    .line 10
    monitor-enter v0

    .line 11
    :try_start_0
    sget-object p1, Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;->b:Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;

    .line 12
    .line 13
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 14
    if-eqz p1, :cond_1b

    .line 15
    .line 16
    iget-object p1, p1, Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;->k:Lgba;

    .line 17
    .line 18
    iget-object p1, p1, Lgba;->g:Lgct;

    .line 19
    .line 20
    iget-object p1, p1, Lgct;->a:Lcom/google/android/keyboard/client/delight5/Decoder;

    .line 21
    .line 22
    invoke-virtual {p1}, Lcom/google/android/keyboard/client/delight5/Decoder;->getAllPendingMetrics()Lzic;

    .line 23
    .line 24
    .line 25
    move-result-object p1

    .line 26
    invoke-virtual {p0, p1}, Lihp;->d(Lzic;)V

    .line 27
    .line 28
    .line 29
    return v1

    .line 30
    :goto_0
    :try_start_1
    monitor-exit v0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 31
    throw p0

    .line 32
    :catchall_0
    move-exception p0

    .line 33
    goto :goto_0

    .line 34
    :cond_0
    const-string v0, "Latin5NativeMetricsProcessorHelper.java"

    .line 35
    .line 36
    sget-object v2, Lgbi;->I:Lgbi;

    .line 37
    .line 38
    const/4 v3, 0x0

    .line 39
    if-ne v2, p1, :cond_2

    .line 40
    .line 41
    aget-object p1, p2, v3

    .line 42
    .line 43
    if-nez p1, :cond_1

    .line 44
    .line 45
    sget-object p0, Lihq;->f:Lxhg;

    .line 46
    .line 47
    sget-object p1, Lood;->a:Lood;

    .line 48
    .line 49
    invoke-virtual {p0, p1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 50
    .line 51
    .line 52
    move-result-object p0

    .line 53
    const-string p1, "com/google/android/apps/inputmethod/libs/latin5/Latin5NativeMetricsProcessorHelper"

    .line 54
    .line 55
    const-string p2, "doProcessMetrics"

    .line 56
    .line 57
    const/16 v1, 0x25

    .line 58
    .line 59
    invoke-interface {p0, p1, p2, v1, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 60
    .line 61
    .line 62
    move-result-object p0

    .line 63
    check-cast p0, Lxhd;

    .line 64
    .line 65
    const-string p1, "the 0th argument is null!"

    .line 66
    .line 67
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 68
    .line 69
    .line 70
    goto/16 :goto_3

    .line 71
    .line 72
    :cond_1
    iget-object p0, p0, Lihq;->g:Lihp;

    .line 73
    .line 74
    check-cast p1, Ljava/lang/Number;

    .line 75
    .line 76
    invoke-virtual {p1}, Ljava/lang/Number;->longValue()J

    .line 77
    .line 78
    .line 79
    move-result-wide p1

    .line 80
    invoke-virtual {p0, p1, p2}, Lihp;->e(J)V

    .line 81
    .line 82
    .line 83
    return v1

    .line 84
    :cond_2
    sget-object v2, Lgbi;->L:Lgbi;

    .line 85
    .line 86
    if-ne v2, p1, :cond_3

    .line 87
    .line 88
    iget-object p0, p0, Lihq;->g:Lihp;

    .line 89
    .line 90
    aget-object p1, p2, v3

    .line 91
    .line 92
    check-cast p1, Lzic;

    .line 93
    .line 94
    invoke-virtual {p0, p1}, Lihp;->d(Lzic;)V

    .line 95
    .line 96
    .line 97
    return v1

    .line 98
    :cond_3
    sget-object v2, Lgbi;->J:Lgbi;

    .line 99
    .line 100
    const/4 v4, 0x3

    .line 101
    const/4 v5, 0x2

    .line 102
    if-ne v2, p1, :cond_a

    .line 103
    .line 104
    aget-object p1, p2, v3

    .line 105
    .line 106
    if-nez p1, :cond_4

    .line 107
    .line 108
    sget-object p0, Lihq;->f:Lxhg;

    .line 109
    .line 110
    sget-object p1, Lood;->a:Lood;

    .line 111
    .line 112
    invoke-virtual {p0, p1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 113
    .line 114
    .line 115
    move-result-object p0

    .line 116
    const-string p1, "com/google/android/apps/inputmethod/libs/latin5/Latin5NativeMetricsProcessorHelper"

    .line 117
    .line 118
    const-string p2, "doProcessMetrics"

    .line 119
    .line 120
    const/16 v1, 0x2f

    .line 121
    .line 122
    invoke-interface {p0, p1, p2, v1, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 123
    .line 124
    .line 125
    move-result-object p0

    .line 126
    check-cast p0, Lxhd;

    .line 127
    .line 128
    const-string p1, "the 0th argument is null!"

    .line 129
    .line 130
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 131
    .line 132
    .line 133
    goto/16 :goto_3

    .line 134
    .line 135
    :cond_4
    aget-object v2, p2, v5

    .line 136
    .line 137
    if-nez v2, :cond_5

    .line 138
    .line 139
    sget-object p0, Lihq;->f:Lxhg;

    .line 140
    .line 141
    sget-object p1, Lood;->a:Lood;

    .line 142
    .line 143
    invoke-virtual {p0, p1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 144
    .line 145
    .line 146
    move-result-object p0

    .line 147
    const-string p1, "com/google/android/apps/inputmethod/libs/latin5/Latin5NativeMetricsProcessorHelper"

    .line 148
    .line 149
    const-string p2, "doProcessMetrics"

    .line 150
    .line 151
    const/16 v1, 0x33

    .line 152
    .line 153
    invoke-interface {p0, p1, p2, v1, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 154
    .line 155
    .line 156
    move-result-object p0

    .line 157
    check-cast p0, Lxhd;

    .line 158
    .line 159
    const-string p1, "the 2th argument is null!"

    .line 160
    .line 161
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 162
    .line 163
    .line 164
    goto/16 :goto_3

    .line 165
    .line 166
    :cond_5
    aget-object v2, p2, v4

    .line 167
    .line 168
    if-nez v2, :cond_6

    .line 169
    .line 170
    sget-object p0, Lihq;->f:Lxhg;

    .line 171
    .line 172
    sget-object p1, Lood;->a:Lood;

    .line 173
    .line 174
    invoke-virtual {p0, p1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 175
    .line 176
    .line 177
    move-result-object p0

    .line 178
    const-string p1, "com/google/android/apps/inputmethod/libs/latin5/Latin5NativeMetricsProcessorHelper"

    .line 179
    .line 180
    const-string p2, "doProcessMetrics"

    .line 181
    .line 182
    const/16 v1, 0x37

    .line 183
    .line 184
    invoke-interface {p0, p1, p2, v1, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 185
    .line 186
    .line 187
    move-result-object p0

    .line 188
    check-cast p0, Lxhd;

    .line 189
    .line 190
    const-string p1, "the 3th argument is null!"

    .line 191
    .line 192
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 193
    .line 194
    .line 195
    goto/16 :goto_3

    .line 196
    .line 197
    :cond_6
    const/4 v2, 0x4

    .line 198
    aget-object v6, p2, v2

    .line 199
    .line 200
    if-nez v6, :cond_7

    .line 201
    .line 202
    sget-object p0, Lihq;->f:Lxhg;

    .line 203
    .line 204
    sget-object p1, Lood;->a:Lood;

    .line 205
    .line 206
    invoke-virtual {p0, p1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 207
    .line 208
    .line 209
    move-result-object p0

    .line 210
    const-string p1, "com/google/android/apps/inputmethod/libs/latin5/Latin5NativeMetricsProcessorHelper"

    .line 211
    .line 212
    const-string p2, "doProcessMetrics"

    .line 213
    .line 214
    const/16 v1, 0x3b

    .line 215
    .line 216
    invoke-interface {p0, p1, p2, v1, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 217
    .line 218
    .line 219
    move-result-object p0

    .line 220
    check-cast p0, Lxhd;

    .line 221
    .line 222
    const-string p1, "the 4th argument is null!"

    .line 223
    .line 224
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 225
    .line 226
    .line 227
    goto/16 :goto_3

    .line 228
    .line 229
    :cond_7
    iget-object p0, p0, Lihq;->g:Lihp;

    .line 230
    .line 231
    check-cast p1, Ljava/lang/Number;

    .line 232
    .line 233
    invoke-virtual {p1}, Ljava/lang/Number;->longValue()J

    .line 234
    .line 235
    .line 236
    move-result-wide v6

    .line 237
    aget-object p1, p2, v1

    .line 238
    .line 239
    check-cast p1, Lxwg;

    .line 240
    .line 241
    aget-object v0, p2, v5

    .line 242
    .line 243
    check-cast v0, Ljava/lang/Number;

    .line 244
    .line 245
    invoke-virtual {v0}, Ljava/lang/Number;->longValue()J

    .line 246
    .line 247
    .line 248
    move-result-wide v8

    .line 249
    aget-object v0, p2, v4

    .line 250
    .line 251
    check-cast v0, Ljava/lang/Boolean;

    .line 252
    .line 253
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 254
    .line 255
    .line 256
    aget-object p2, p2, v2

    .line 257
    .line 258
    check-cast p2, Ljava/lang/Boolean;

    .line 259
    .line 260
    invoke-virtual {p2}, Ljava/lang/Boolean;->booleanValue()Z

    .line 261
    .line 262
    .line 263
    move-result p2

    .line 264
    const-wide/16 v2, 0x0

    .line 265
    .line 266
    cmp-long v0, v8, v2

    .line 267
    .line 268
    if-lez v0, :cond_8

    .line 269
    .line 270
    if-eqz p2, :cond_8

    .line 271
    .line 272
    iget-wide v4, p0, Lihp;->i:J

    .line 273
    .line 274
    cmp-long p2, v4, v2

    .line 275
    .line 276
    if-gtz p2, :cond_8

    .line 277
    .line 278
    iput-wide v8, p0, Lihp;->i:J

    .line 279
    .line 280
    :cond_8
    iput-wide v8, p0, Lihp;->j:J

    .line 281
    .line 282
    if-eqz p1, :cond_9

    .line 283
    .line 284
    iget p2, p0, Lihp;->a:I

    .line 285
    .line 286
    iget v0, p1, Lxwg;->c:I

    .line 287
    .line 288
    add-int/2addr p2, v0

    .line 289
    iput p2, p0, Lihp;->a:I

    .line 290
    .line 291
    iget p2, p0, Lihp;->b:I

    .line 292
    .line 293
    iget v0, p1, Lxwg;->d:I

    .line 294
    .line 295
    add-int/2addr p2, v0

    .line 296
    iput p2, p0, Lihp;->b:I

    .line 297
    .line 298
    iget p2, p0, Lihp;->c:I

    .line 299
    .line 300
    iget v0, p1, Lxwg;->e:I

    .line 301
    .line 302
    add-int/2addr p2, v0

    .line 303
    iput p2, p0, Lihp;->c:I

    .line 304
    .line 305
    iget p2, p0, Lihp;->d:I

    .line 306
    .line 307
    iget v0, p1, Lxwg;->f:I

    .line 308
    .line 309
    add-int/2addr p2, v0

    .line 310
    iput p2, p0, Lihp;->d:I

    .line 311
    .line 312
    iget p2, p0, Lihp;->e:I

    .line 313
    .line 314
    iget v0, p1, Lxwg;->g:I

    .line 315
    .line 316
    add-int/2addr p2, v0

    .line 317
    iput p2, p0, Lihp;->e:I

    .line 318
    .line 319
    iget p2, p0, Lihp;->f:I

    .line 320
    .line 321
    iget v0, p1, Lxwg;->h:I

    .line 322
    .line 323
    add-int/2addr p2, v0

    .line 324
    iput p2, p0, Lihp;->f:I

    .line 325
    .line 326
    iget p2, p0, Lihp;->g:I

    .line 327
    .line 328
    iget v0, p1, Lxwg;->i:I

    .line 329
    .line 330
    add-int/2addr p2, v0

    .line 331
    iput p2, p0, Lihp;->g:I

    .line 332
    .line 333
    iget p2, p0, Lihp;->h:I

    .line 334
    .line 335
    iget p1, p1, Lxwg;->j:I

    .line 336
    .line 337
    add-int/2addr p2, p1

    .line 338
    iput p2, p0, Lihp;->h:I

    .line 339
    .line 340
    :cond_9
    invoke-virtual {p0, v6, v7}, Lihp;->e(J)V

    .line 341
    .line 342
    .line 343
    return v1

    .line 344
    :cond_a
    sget-object v2, Lojk;->b:Lojk;

    .line 345
    .line 346
    if-ne v2, p1, :cond_14

    .line 347
    .line 348
    iget-object p0, p0, Lihq;->g:Lihp;

    .line 349
    .line 350
    aget-object p1, p2, v3

    .line 351
    .line 352
    check-cast p1, Lojj;

    .line 353
    .line 354
    if-eqz p1, :cond_1b

    .line 355
    .line 356
    invoke-virtual {p1}, Lojj;->g()Lqey;

    .line 357
    .line 358
    .line 359
    move-result-object p2

    .line 360
    if-eqz p2, :cond_1b

    .line 361
    .line 362
    iget-object p2, p1, Lojj;->a:Lqdz;

    .line 363
    .line 364
    sget-object v0, Lqdz;->a:Lqdz;

    .line 365
    .line 366
    if-eq p2, v0, :cond_b

    .line 367
    .line 368
    sget-object v0, Lqdz;->b:Lqdz;

    .line 369
    .line 370
    if-eq p2, v0, :cond_b

    .line 371
    .line 372
    move p2, v3

    .line 373
    goto :goto_1

    .line 374
    :cond_b
    move p2, v1

    .line 375
    :goto_1
    iget v0, p1, Lojj;->w:I

    .line 376
    .line 377
    if-eq v0, v5, :cond_c

    .line 378
    .line 379
    if-eq v0, v4, :cond_c

    .line 380
    .line 381
    if-ne v0, v1, :cond_d

    .line 382
    .line 383
    :cond_c
    move v3, v1

    .line 384
    :cond_d
    if-eqz p2, :cond_1b

    .line 385
    .line 386
    if-eqz v3, :cond_1b

    .line 387
    .line 388
    iget-object p0, p0, Lihp;->l:Lqjw;

    .line 389
    .line 390
    invoke-virtual {p1}, Lojj;->a()I

    .line 391
    .line 392
    .line 393
    move-result p1

    .line 394
    invoke-static {p1}, Lqjw;->d(I)Z

    .line 395
    .line 396
    .line 397
    move-result p2

    .line 398
    if-eqz p2, :cond_e

    .line 399
    .line 400
    invoke-virtual {p0}, Lqjw;->a()V

    .line 401
    .line 402
    .line 403
    iget p1, p0, Lqjw;->d:I

    .line 404
    .line 405
    add-int/2addr p1, v1

    .line 406
    iput p1, p0, Lqjw;->d:I

    .line 407
    .line 408
    iget p1, p0, Lqjw;->a:I

    .line 409
    .line 410
    add-int/2addr p1, v1

    .line 411
    iput p1, p0, Lqjw;->a:I

    .line 412
    .line 413
    return v1

    .line 414
    :cond_e
    invoke-static {p1}, Lqjw;->c(I)Z

    .line 415
    .line 416
    .line 417
    move-result p2

    .line 418
    if-eqz p2, :cond_11

    .line 419
    .line 420
    iget p1, p0, Lqjw;->a:I

    .line 421
    .line 422
    add-int/2addr p1, v1

    .line 423
    iput p1, p0, Lqjw;->a:I

    .line 424
    .line 425
    iget p1, p0, Lqjw;->b:I

    .line 426
    .line 427
    add-int/2addr p1, v1

    .line 428
    iput p1, p0, Lqjw;->b:I

    .line 429
    .line 430
    iget p1, p0, Lqjw;->f:I

    .line 431
    .line 432
    add-int/2addr p1, v1

    .line 433
    iput p1, p0, Lqjw;->f:I

    .line 434
    .line 435
    iget-boolean p2, p0, Lqjw;->e:Z

    .line 436
    .line 437
    if-nez p2, :cond_f

    .line 438
    .line 439
    iput-boolean v1, p0, Lqjw;->e:Z

    .line 440
    .line 441
    iget p2, p0, Lqjw;->g:I

    .line 442
    .line 443
    add-int/2addr p2, v1

    .line 444
    iput p2, p0, Lqjw;->g:I

    .line 445
    .line 446
    :cond_f
    if-ne p1, v5, :cond_10

    .line 447
    .line 448
    iget p1, p0, Lqjw;->i:I

    .line 449
    .line 450
    add-int/2addr p1, v1

    .line 451
    iput p1, p0, Lqjw;->i:I

    .line 452
    .line 453
    goto :goto_2

    .line 454
    :cond_10
    move v5, p1

    .line 455
    :goto_2
    iget p1, p0, Lqjw;->h:I

    .line 456
    .line 457
    if-le v5, p1, :cond_1b

    .line 458
    .line 459
    iput v5, p0, Lqjw;->h:I

    .line 460
    .line 461
    return v1

    .line 462
    :cond_11
    invoke-static {p1}, Lqjw;->e(I)Z

    .line 463
    .line 464
    .line 465
    move-result p2

    .line 466
    if-eqz p2, :cond_12

    .line 467
    .line 468
    invoke-virtual {p0}, Lqjw;->a()V

    .line 469
    .line 470
    .line 471
    iget p1, p0, Lqjw;->c:I

    .line 472
    .line 473
    add-int/2addr p1, v1

    .line 474
    iput p1, p0, Lqjw;->c:I

    .line 475
    .line 476
    iget p1, p0, Lqjw;->a:I

    .line 477
    .line 478
    add-int/2addr p1, v1

    .line 479
    iput p1, p0, Lqjw;->a:I

    .line 480
    .line 481
    return v1

    .line 482
    :cond_12
    invoke-static {p1}, Lqjw;->e(I)Z

    .line 483
    .line 484
    .line 485
    move-result p2

    .line 486
    if-nez p2, :cond_1b

    .line 487
    .line 488
    invoke-static {p1}, Lqjw;->c(I)Z

    .line 489
    .line 490
    .line 491
    move-result p2

    .line 492
    if-nez p2, :cond_1b

    .line 493
    .line 494
    invoke-static {p1}, Lqjw;->d(I)Z

    .line 495
    .line 496
    .line 497
    move-result p2

    .line 498
    if-nez p2, :cond_1b

    .line 499
    .line 500
    sget-object p2, Lqfa;->a:Lqez;

    .line 501
    .line 502
    invoke-static {p1}, Lqez;->e(I)Z

    .line 503
    .line 504
    .line 505
    move-result p2

    .line 506
    if-nez p2, :cond_13

    .line 507
    .line 508
    if-lez p1, :cond_1b

    .line 509
    .line 510
    invoke-static {p1}, Lqfa;->b(I)Z

    .line 511
    .line 512
    .line 513
    move-result p1

    .line 514
    if-nez p1, :cond_1b

    .line 515
    .line 516
    :cond_13
    invoke-virtual {p0}, Lqjw;->a()V

    .line 517
    .line 518
    .line 519
    iget p1, p0, Lqjw;->a:I

    .line 520
    .line 521
    add-int/2addr p1, v1

    .line 522
    iput p1, p0, Lqjw;->a:I

    .line 523
    .line 524
    return v1

    .line 525
    :cond_14
    sget-object v2, Lpir;->a:Lpir;

    .line 526
    .line 527
    if-ne v2, p1, :cond_16

    .line 528
    .line 529
    aget-object p1, p2, v4

    .line 530
    .line 531
    if-nez p1, :cond_15

    .line 532
    .line 533
    sget-object p0, Lihq;->f:Lxhg;

    .line 534
    .line 535
    sget-object p1, Lood;->a:Lood;

    .line 536
    .line 537
    invoke-virtual {p0, p1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 538
    .line 539
    .line 540
    move-result-object p0

    .line 541
    const-string p1, "com/google/android/apps/inputmethod/libs/latin5/Latin5NativeMetricsProcessorHelper"

    .line 542
    .line 543
    const-string p2, "doProcessMetrics"

    .line 544
    .line 545
    const/16 v1, 0x45

    .line 546
    .line 547
    invoke-interface {p0, p1, p2, v1, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 548
    .line 549
    .line 550
    move-result-object p0

    .line 551
    check-cast p0, Lxhd;

    .line 552
    .line 553
    const-string p1, "the 3th argument is null!"

    .line 554
    .line 555
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 556
    .line 557
    .line 558
    goto/16 :goto_3

    .line 559
    .line 560
    :cond_15
    iget-object p0, p0, Lihq;->g:Lihp;

    .line 561
    .line 562
    aget-object v0, p2, v3

    .line 563
    .line 564
    check-cast v0, Lpho;

    .line 565
    .line 566
    aget-object v0, p2, v1

    .line 567
    .line 568
    check-cast v0, Lpho;

    .line 569
    .line 570
    aget-object p2, p2, v5

    .line 571
    .line 572
    check-cast p2, Ljava/util/Collection;

    .line 573
    .line 574
    check-cast p1, Ljava/lang/Boolean;

    .line 575
    .line 576
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 577
    .line 578
    .line 579
    iput-object v0, p0, Lihp;->k:Lpho;

    .line 580
    .line 581
    invoke-virtual {p0}, Lihp;->j()V

    .line 582
    .line 583
    .line 584
    iget-object p0, p0, Lihp;->l:Lqjw;

    .line 585
    .line 586
    invoke-virtual {p0}, Lqjw;->b()V

    .line 587
    .line 588
    .line 589
    return v1

    .line 590
    :cond_16
    sget-object v2, Lpjs;->g:Lpjs;

    .line 591
    .line 592
    if-ne v2, p1, :cond_1a

    .line 593
    .line 594
    aget-object p1, p2, v3

    .line 595
    .line 596
    if-nez p1, :cond_17

    .line 597
    .line 598
    sget-object p0, Lihq;->f:Lxhg;

    .line 599
    .line 600
    sget-object p1, Lood;->a:Lood;

    .line 601
    .line 602
    invoke-virtual {p0, p1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 603
    .line 604
    .line 605
    move-result-object p0

    .line 606
    const-string p1, "com/google/android/apps/inputmethod/libs/latin5/Latin5NativeMetricsProcessorHelper"

    .line 607
    .line 608
    const-string p2, "doProcessMetrics"

    .line 609
    .line 610
    const/16 v1, 0x4c

    .line 611
    .line 612
    invoke-interface {p0, p1, p2, v1, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 613
    .line 614
    .line 615
    move-result-object p0

    .line 616
    check-cast p0, Lxhd;

    .line 617
    .line 618
    const-string p1, "the 0th argument is null!"

    .line 619
    .line 620
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 621
    .line 622
    .line 623
    goto :goto_3

    .line 624
    :cond_17
    aget-object v2, p2, v1

    .line 625
    .line 626
    if-nez v2, :cond_18

    .line 627
    .line 628
    sget-object p0, Lihq;->f:Lxhg;

    .line 629
    .line 630
    sget-object p1, Lood;->a:Lood;

    .line 631
    .line 632
    invoke-virtual {p0, p1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 633
    .line 634
    .line 635
    move-result-object p0

    .line 636
    const-string p1, "com/google/android/apps/inputmethod/libs/latin5/Latin5NativeMetricsProcessorHelper"

    .line 637
    .line 638
    const-string p2, "doProcessMetrics"

    .line 639
    .line 640
    const/16 v1, 0x50

    .line 641
    .line 642
    invoke-interface {p0, p1, p2, v1, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 643
    .line 644
    .line 645
    move-result-object p0

    .line 646
    check-cast p0, Lxhd;

    .line 647
    .line 648
    const-string p1, "the 1th argument is null!"

    .line 649
    .line 650
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 651
    .line 652
    .line 653
    goto :goto_3

    .line 654
    :cond_18
    aget-object v2, p2, v5

    .line 655
    .line 656
    if-nez v2, :cond_19

    .line 657
    .line 658
    sget-object p0, Lihq;->f:Lxhg;

    .line 659
    .line 660
    sget-object p1, Lood;->a:Lood;

    .line 661
    .line 662
    invoke-virtual {p0, p1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 663
    .line 664
    .line 665
    move-result-object p0

    .line 666
    const-string p1, "com/google/android/apps/inputmethod/libs/latin5/Latin5NativeMetricsProcessorHelper"

    .line 667
    .line 668
    const-string p2, "doProcessMetrics"

    .line 669
    .line 670
    const/16 v1, 0x54

    .line 671
    .line 672
    invoke-interface {p0, p1, p2, v1, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 673
    .line 674
    .line 675
    move-result-object p0

    .line 676
    check-cast p0, Lxhd;

    .line 677
    .line 678
    const-string p1, "the 2th argument is null!"

    .line 679
    .line 680
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 681
    .line 682
    .line 683
    goto :goto_3

    .line 684
    :cond_19
    iget-object p0, p0, Lihq;->g:Lihp;

    .line 685
    .line 686
    check-cast p1, Ljava/lang/Boolean;

    .line 687
    .line 688
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 689
    .line 690
    .line 691
    aget-object p1, p2, v1

    .line 692
    .line 693
    check-cast p1, Ljava/lang/Number;

    .line 694
    .line 695
    invoke-virtual {p1}, Ljava/lang/Number;->longValue()J

    .line 696
    .line 697
    .line 698
    aget-object p1, p2, v5

    .line 699
    .line 700
    check-cast p1, Ljava/lang/Number;

    .line 701
    .line 702
    invoke-virtual {p1}, Ljava/lang/Number;->longValue()J

    .line 703
    .line 704
    .line 705
    invoke-virtual {p0}, Lihp;->j()V

    .line 706
    .line 707
    .line 708
    iget-object p0, p0, Lihp;->l:Lqjw;

    .line 709
    .line 710
    invoke-virtual {p0}, Lqjw;->b()V

    .line 711
    .line 712
    .line 713
    goto :goto_4

    .line 714
    :cond_1a
    sget-object p0, Lihq;->f:Lxhg;

    .line 715
    .line 716
    sget-object p2, Lood;->a:Lood;

    .line 717
    .line 718
    invoke-virtual {p0, p2}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 719
    .line 720
    .line 721
    move-result-object p0

    .line 722
    const-string p2, "com/google/android/apps/inputmethod/libs/latin5/Latin5NativeMetricsProcessorHelper"

    .line 723
    .line 724
    const-string v1, "doProcessMetrics"

    .line 725
    .line 726
    const/16 v2, 0x5a

    .line 727
    .line 728
    invoke-interface {p0, p2, v1, v2, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 729
    .line 730
    .line 731
    move-result-object p0

    .line 732
    check-cast p0, Lxhd;

    .line 733
    .line 734
    const-string p2, "unhandled metricsType: %s"

    .line 735
    .line 736
    invoke-interface {p0, p2, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 737
    .line 738
    .line 739
    :goto_3
    move v1, v3

    .line 740
    :cond_1b
    :goto_4
    return v1
.end method
