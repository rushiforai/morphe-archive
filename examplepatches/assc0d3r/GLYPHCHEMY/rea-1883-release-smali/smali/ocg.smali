.class public final Locg;
.super Lqhj;
.source "PG"


# static fields
.field public static final a:[Lqic;

.field private static final f:Lxhg;


# instance fields
.field private final g:Locf;


# direct methods
.method static constructor <clinit>()V
    .locals 3

    .line 1
    const/4 v0, 0x5

    .line 2
    new-array v0, v0, [Lqic;

    .line 3
    .line 4
    const/4 v1, 0x0

    .line 5
    sget-object v2, Locd;->a:Locd;

    .line 6
    .line 7
    aput-object v2, v0, v1

    .line 8
    .line 9
    const/4 v1, 0x1

    .line 10
    sget-object v2, Locd;->b:Locd;

    .line 11
    .line 12
    aput-object v2, v0, v1

    .line 13
    .line 14
    const/4 v1, 0x2

    .line 15
    sget-object v2, Locd;->c:Locd;

    .line 16
    .line 17
    aput-object v2, v0, v1

    .line 18
    .line 19
    const/4 v1, 0x3

    .line 20
    sget-object v2, Locd;->d:Locd;

    .line 21
    .line 22
    aput-object v2, v0, v1

    .line 23
    .line 24
    const/4 v1, 0x4

    .line 25
    sget-object v2, Locd;->e:Locd;

    .line 26
    .line 27
    aput-object v2, v0, v1

    .line 28
    .line 29
    sput-object v0, Locg;->a:[Lqic;

    .line 30
    .line 31
    const-string v0, "com/google/android/libraries/inputmethod/dumplogger/metricsprocessor/DumpableMetricsProcessorHelper"

    .line 32
    .line 33
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 34
    .line 35
    .line 36
    move-result-object v0

    .line 37
    sput-object v0, Locg;->f:Lxhg;

    .line 38
    .line 39
    return-void
.end method

.method public constructor <init>(Locf;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Lqhj;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Locg;->g:Locf;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a()[Lqic;
    .locals 0

    .line 1
    sget-object p0, Locg;->a:[Lqic;

    .line 2
    .line 3
    return-object p0
.end method

.method protected final b(Lqic;[Ljava/lang/Object;)Z
    .locals 11

    .line 1
    const-string v0, "DumpableMetricsProcessorHelper.java"

    .line 2
    .line 3
    sget-object v1, Locd;->a:Locd;

    .line 4
    .line 5
    const/4 v2, 0x2

    .line 6
    const/4 v3, 0x1

    .line 7
    const/4 v4, 0x0

    .line 8
    if-ne v1, p1, :cond_1

    .line 9
    .line 10
    aget-object p1, p2, v4

    .line 11
    .line 12
    if-nez p1, :cond_0

    .line 13
    .line 14
    sget-object p0, Locg;->f:Lxhg;

    .line 15
    .line 16
    sget-object p1, Lood;->a:Lood;

    .line 17
    .line 18
    invoke-virtual {p0, p1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    const-string p1, "com/google/android/libraries/inputmethod/dumplogger/metricsprocessor/DumpableMetricsProcessorHelper"

    .line 23
    .line 24
    const-string p2, "doProcessMetrics"

    .line 25
    .line 26
    const/16 v1, 0x1c

    .line 27
    .line 28
    invoke-interface {p0, p1, p2, v1, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 29
    .line 30
    .line 31
    move-result-object p0

    .line 32
    check-cast p0, Lxhd;

    .line 33
    .line 34
    const-string p1, "the 0th argument is null!"

    .line 35
    .line 36
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 37
    .line 38
    .line 39
    goto/16 :goto_6

    .line 40
    .line 41
    :cond_0
    iget-object v1, p0, Locg;->g:Locf;

    .line 42
    .line 43
    check-cast p1, Ljava/lang/Number;

    .line 44
    .line 45
    invoke-virtual {p1}, Ljava/lang/Number;->intValue()I

    .line 46
    .line 47
    .line 48
    move-result p0

    .line 49
    aget-object p1, p2, v3

    .line 50
    .line 51
    check-cast p1, Ljava/lang/String;

    .line 52
    .line 53
    aget-object p2, p2, v2

    .line 54
    .line 55
    check-cast p2, Ljava/lang/String;

    .line 56
    .line 57
    monitor-enter v1

    .line 58
    :try_start_0
    invoke-virtual {v1, p0, p1, p2}, Locf;->d(ILjava/lang/String;Ljava/lang/String;)V

    .line 59
    .line 60
    .line 61
    monitor-exit v1

    .line 62
    return v3

    .line 63
    :goto_0
    monitor-exit v1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 64
    throw p0

    .line 65
    :catchall_0
    move-exception v0

    .line 66
    move-object p0, v0

    .line 67
    goto :goto_0

    .line 68
    :cond_1
    sget-object v1, Locd;->b:Locd;

    .line 69
    .line 70
    if-ne v1, p1, :cond_4

    .line 71
    .line 72
    aget-object p1, p2, v4

    .line 73
    .line 74
    if-nez p1, :cond_2

    .line 75
    .line 76
    sget-object p0, Locg;->f:Lxhg;

    .line 77
    .line 78
    sget-object p1, Lood;->a:Lood;

    .line 79
    .line 80
    invoke-virtual {p0, p1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 81
    .line 82
    .line 83
    move-result-object p0

    .line 84
    const-string p1, "com/google/android/libraries/inputmethod/dumplogger/metricsprocessor/DumpableMetricsProcessorHelper"

    .line 85
    .line 86
    const-string p2, "doProcessMetrics"

    .line 87
    .line 88
    const/16 v1, 0x23

    .line 89
    .line 90
    invoke-interface {p0, p1, p2, v1, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 91
    .line 92
    .line 93
    move-result-object p0

    .line 94
    check-cast p0, Lxhd;

    .line 95
    .line 96
    const-string p1, "the 0th argument is null!"

    .line 97
    .line 98
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 99
    .line 100
    .line 101
    goto/16 :goto_6

    .line 102
    .line 103
    :cond_2
    iget-object v1, p0, Locg;->g:Locf;

    .line 104
    .line 105
    check-cast p1, Ljava/lang/Number;

    .line 106
    .line 107
    invoke-virtual {p1}, Ljava/lang/Number;->intValue()I

    .line 108
    .line 109
    .line 110
    move-result p0

    .line 111
    aget-object p1, p2, v3

    .line 112
    .line 113
    check-cast p1, Ljava/lang/String;

    .line 114
    .line 115
    aget-object p2, p2, v2

    .line 116
    .line 117
    move-object v9, p2

    .line 118
    check-cast v9, Ljava/lang/String;

    .line 119
    .line 120
    monitor-enter v1

    .line 121
    :try_start_1
    invoke-virtual {v1, p1}, Locf;->c(Ljava/lang/String;)Ljava/util/Deque;

    .line 122
    .line 123
    .line 124
    move-result-object p2

    .line 125
    invoke-interface {p2}, Ljava/util/Deque;->peekLast()Ljava/lang/Object;

    .line 126
    .line 127
    .line 128
    move-result-object v0

    .line 129
    check-cast v0, Loce;

    .line 130
    .line 131
    if-eqz v0, :cond_3

    .line 132
    .line 133
    iget-wide v4, v0, Loce;->b:J

    .line 134
    .line 135
    int-to-long v7, p0

    .line 136
    cmp-long v2, v4, v7

    .line 137
    .line 138
    if-nez v2, :cond_3

    .line 139
    .line 140
    iget-object v2, v0, Loce;->c:Ljava/lang/String;

    .line 141
    .line 142
    invoke-static {v2, v9}, Landroid/text/TextUtils;->equals(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 143
    .line 144
    .line 145
    move-result v2

    .line 146
    if-eqz v2, :cond_3

    .line 147
    .line 148
    invoke-interface {p2}, Ljava/util/Deque;->removeLast()Ljava/lang/Object;

    .line 149
    .line 150
    .line 151
    new-instance v4, Loce;

    .line 152
    .line 153
    iget-object p0, v1, Locf;->a:Lqia;

    .line 154
    .line 155
    check-cast p0, Lqhj;

    .line 156
    .line 157
    iget-wide v5, p0, Lqhj;->c:J

    .line 158
    .line 159
    iget p0, v0, Loce;->d:I

    .line 160
    .line 161
    add-int/lit8 v10, p0, 0x1

    .line 162
    .line 163
    invoke-direct/range {v4 .. v10}, Loce;-><init>(JJLjava/lang/String;I)V

    .line 164
    .line 165
    .line 166
    invoke-interface {p2, v4}, Ljava/util/Deque;->add(Ljava/lang/Object;)Z

    .line 167
    .line 168
    .line 169
    goto :goto_1

    .line 170
    :cond_3
    invoke-virtual {v1, p0, p1, v9}, Locf;->d(ILjava/lang/String;Ljava/lang/String;)V

    .line 171
    .line 172
    .line 173
    :goto_1
    monitor-exit v1

    .line 174
    return v3

    .line 175
    :goto_2
    monitor-exit v1
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 176
    throw p0

    .line 177
    :catchall_1
    move-exception v0

    .line 178
    move-object p0, v0

    .line 179
    goto :goto_2

    .line 180
    :cond_4
    sget-object v1, Locd;->c:Locd;

    .line 181
    .line 182
    const/4 v5, 0x3

    .line 183
    if-ne v1, p1, :cond_6

    .line 184
    .line 185
    aget-object p1, p2, v4

    .line 186
    .line 187
    if-nez p1, :cond_5

    .line 188
    .line 189
    sget-object p0, Locg;->f:Lxhg;

    .line 190
    .line 191
    sget-object p1, Lood;->a:Lood;

    .line 192
    .line 193
    invoke-virtual {p0, p1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 194
    .line 195
    .line 196
    move-result-object p0

    .line 197
    const-string p1, "com/google/android/libraries/inputmethod/dumplogger/metricsprocessor/DumpableMetricsProcessorHelper"

    .line 198
    .line 199
    const-string p2, "doProcessMetrics"

    .line 200
    .line 201
    const/16 v1, 0x2a

    .line 202
    .line 203
    invoke-interface {p0, p1, p2, v1, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 204
    .line 205
    .line 206
    move-result-object p0

    .line 207
    check-cast p0, Lxhd;

    .line 208
    .line 209
    const-string p1, "the 0th argument is null!"

    .line 210
    .line 211
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 212
    .line 213
    .line 214
    goto/16 :goto_6

    .line 215
    .line 216
    :cond_5
    iget-object v1, p0, Locg;->g:Locf;

    .line 217
    .line 218
    check-cast p1, Ljava/lang/Number;

    .line 219
    .line 220
    invoke-virtual {p1}, Ljava/lang/Number;->intValue()I

    .line 221
    .line 222
    .line 223
    move-result p0

    .line 224
    aget-object p1, p2, v3

    .line 225
    .line 226
    check-cast p1, Ljava/lang/String;

    .line 227
    .line 228
    aget-object v0, p2, v2

    .line 229
    .line 230
    check-cast v0, Ljava/lang/String;

    .line 231
    .line 232
    aget-object p2, p2, v5

    .line 233
    .line 234
    new-array v2, v3, [Ljava/lang/Object;

    .line 235
    .line 236
    aput-object p2, v2, v4

    .line 237
    .line 238
    invoke-static {v0, v2}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 239
    .line 240
    .line 241
    move-result-object p2

    .line 242
    monitor-enter v1

    .line 243
    :try_start_2
    invoke-virtual {v1, p0, p1, p2}, Locf;->d(ILjava/lang/String;Ljava/lang/String;)V

    .line 244
    .line 245
    .line 246
    monitor-exit v1

    .line 247
    return v3

    .line 248
    :goto_3
    monitor-exit v1
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_2

    .line 249
    throw p0

    .line 250
    :catchall_2
    move-exception v0

    .line 251
    move-object p0, v0

    .line 252
    goto :goto_3

    .line 253
    :cond_6
    sget-object v1, Locd;->d:Locd;

    .line 254
    .line 255
    const/4 v6, 0x4

    .line 256
    if-ne v1, p1, :cond_8

    .line 257
    .line 258
    aget-object p1, p2, v4

    .line 259
    .line 260
    if-nez p1, :cond_7

    .line 261
    .line 262
    sget-object p0, Locg;->f:Lxhg;

    .line 263
    .line 264
    sget-object p1, Lood;->a:Lood;

    .line 265
    .line 266
    invoke-virtual {p0, p1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 267
    .line 268
    .line 269
    move-result-object p0

    .line 270
    const-string p1, "com/google/android/libraries/inputmethod/dumplogger/metricsprocessor/DumpableMetricsProcessorHelper"

    .line 271
    .line 272
    const-string p2, "doProcessMetrics"

    .line 273
    .line 274
    const/16 v1, 0x31

    .line 275
    .line 276
    invoke-interface {p0, p1, p2, v1, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 277
    .line 278
    .line 279
    move-result-object p0

    .line 280
    check-cast p0, Lxhd;

    .line 281
    .line 282
    const-string p1, "the 0th argument is null!"

    .line 283
    .line 284
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 285
    .line 286
    .line 287
    goto/16 :goto_6

    .line 288
    .line 289
    :cond_7
    iget-object v1, p0, Locg;->g:Locf;

    .line 290
    .line 291
    check-cast p1, Ljava/lang/Number;

    .line 292
    .line 293
    invoke-virtual {p1}, Ljava/lang/Number;->intValue()I

    .line 294
    .line 295
    .line 296
    move-result p0

    .line 297
    aget-object p1, p2, v3

    .line 298
    .line 299
    check-cast p1, Ljava/lang/String;

    .line 300
    .line 301
    aget-object v0, p2, v2

    .line 302
    .line 303
    check-cast v0, Ljava/lang/String;

    .line 304
    .line 305
    aget-object v5, p2, v5

    .line 306
    .line 307
    aget-object p2, p2, v6

    .line 308
    .line 309
    new-array v2, v2, [Ljava/lang/Object;

    .line 310
    .line 311
    aput-object v5, v2, v4

    .line 312
    .line 313
    aput-object p2, v2, v3

    .line 314
    .line 315
    invoke-static {v0, v2}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 316
    .line 317
    .line 318
    move-result-object p2

    .line 319
    monitor-enter v1

    .line 320
    :try_start_3
    invoke-virtual {v1, p0, p1, p2}, Locf;->d(ILjava/lang/String;Ljava/lang/String;)V

    .line 321
    .line 322
    .line 323
    monitor-exit v1

    .line 324
    goto :goto_7

    .line 325
    :goto_4
    monitor-exit v1
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_3

    .line 326
    throw p0

    .line 327
    :catchall_3
    move-exception v0

    .line 328
    move-object p0, v0

    .line 329
    goto :goto_4

    .line 330
    :cond_8
    sget-object v1, Locd;->e:Locd;

    .line 331
    .line 332
    if-ne v1, p1, :cond_a

    .line 333
    .line 334
    aget-object p1, p2, v4

    .line 335
    .line 336
    if-nez p1, :cond_9

    .line 337
    .line 338
    sget-object p0, Locg;->f:Lxhg;

    .line 339
    .line 340
    sget-object p1, Lood;->a:Lood;

    .line 341
    .line 342
    invoke-virtual {p0, p1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 343
    .line 344
    .line 345
    move-result-object p0

    .line 346
    const-string p1, "com/google/android/libraries/inputmethod/dumplogger/metricsprocessor/DumpableMetricsProcessorHelper"

    .line 347
    .line 348
    const-string p2, "doProcessMetrics"

    .line 349
    .line 350
    const/16 v1, 0x38

    .line 351
    .line 352
    invoke-interface {p0, p1, p2, v1, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 353
    .line 354
    .line 355
    move-result-object p0

    .line 356
    check-cast p0, Lxhd;

    .line 357
    .line 358
    const-string p1, "the 0th argument is null!"

    .line 359
    .line 360
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 361
    .line 362
    .line 363
    goto :goto_6

    .line 364
    :cond_9
    iget-object p0, p0, Locg;->g:Locf;

    .line 365
    .line 366
    check-cast p1, Ljava/lang/Number;

    .line 367
    .line 368
    invoke-virtual {p1}, Ljava/lang/Number;->intValue()I

    .line 369
    .line 370
    .line 371
    move-result p1

    .line 372
    aget-object v0, p2, v3

    .line 373
    .line 374
    check-cast v0, Ljava/lang/String;

    .line 375
    .line 376
    aget-object v1, p2, v2

    .line 377
    .line 378
    check-cast v1, Ljava/lang/String;

    .line 379
    .line 380
    aget-object v5, p2, v5

    .line 381
    .line 382
    aget-object v6, p2, v6

    .line 383
    .line 384
    const/4 v7, 0x5

    .line 385
    aget-object p2, p2, v7

    .line 386
    .line 387
    check-cast p2, [Ljava/lang/Object;

    .line 388
    .line 389
    array-length v7, p2

    .line 390
    add-int/lit8 v8, v7, 0x2

    .line 391
    .line 392
    new-array v8, v8, [Ljava/lang/Object;

    .line 393
    .line 394
    aput-object v5, v8, v4

    .line 395
    .line 396
    aput-object v6, v8, v3

    .line 397
    .line 398
    invoke-static {p2, v4, v8, v2, v7}, Ljava/lang/System;->arraycopy(Ljava/lang/Object;ILjava/lang/Object;II)V

    .line 399
    .line 400
    .line 401
    invoke-static {v1, v8}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 402
    .line 403
    .line 404
    move-result-object p2

    .line 405
    monitor-enter p0

    .line 406
    :try_start_4
    invoke-virtual {p0, p1, v0, p2}, Locf;->d(ILjava/lang/String;Ljava/lang/String;)V

    .line 407
    .line 408
    .line 409
    monitor-exit p0

    .line 410
    goto :goto_7

    .line 411
    :goto_5
    monitor-exit p0
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_4

    .line 412
    throw p1

    .line 413
    :catchall_4
    move-exception v0

    .line 414
    move-object p1, v0

    .line 415
    goto :goto_5

    .line 416
    :cond_a
    sget-object p0, Locg;->f:Lxhg;

    .line 417
    .line 418
    sget-object p2, Lood;->a:Lood;

    .line 419
    .line 420
    invoke-virtual {p0, p2}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 421
    .line 422
    .line 423
    move-result-object p0

    .line 424
    const-string p2, "com/google/android/libraries/inputmethod/dumplogger/metricsprocessor/DumpableMetricsProcessorHelper"

    .line 425
    .line 426
    const-string v1, "doProcessMetrics"

    .line 427
    .line 428
    const/16 v2, 0x3e

    .line 429
    .line 430
    invoke-interface {p0, p2, v1, v2, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 431
    .line 432
    .line 433
    move-result-object p0

    .line 434
    check-cast p0, Lxhd;

    .line 435
    .line 436
    const-string p2, "unhandled metricsType: %s"

    .line 437
    .line 438
    invoke-interface {p0, p2, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 439
    .line 440
    .line 441
    :goto_6
    move v3, v4

    .line 442
    :goto_7
    return v3
.end method
