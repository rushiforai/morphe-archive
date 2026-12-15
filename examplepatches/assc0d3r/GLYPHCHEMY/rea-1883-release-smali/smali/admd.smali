.class public final Ladmd;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field private static final a:Ljava/lang/StackTraceElement;

.field private static final b:Ljava/lang/String;

.field private static final c:Ljava/lang/String;


# direct methods
.method static constructor <clinit>()V
    .locals 5

    .line 1
    new-instance v0, Ljava/lang/Exception;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Exception;-><init>()V

    .line 4
    .line 5
    .line 6
    const-class v1, La;

    .line 7
    .line 8
    invoke-virtual {v1}, Ljava/lang/Class;->getSimpleName()Ljava/lang/String;

    .line 9
    .line 10
    .line 11
    move-result-object v1

    .line 12
    const-string v2, "getSimpleName(...)"

    .line 13
    .line 14
    invoke-static {v1, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 15
    .line 16
    .line 17
    invoke-virtual {v0}, Ljava/lang/Throwable;->getStackTrace()[Ljava/lang/StackTraceElement;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    const/4 v2, 0x0

    .line 22
    aget-object v0, v0, v2

    .line 23
    .line 24
    invoke-static {v1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 25
    .line 26
    .line 27
    move-result-object v1

    .line 28
    new-instance v2, Ljava/lang/StackTraceElement;

    .line 29
    .line 30
    invoke-virtual {v0}, Ljava/lang/StackTraceElement;->getFileName()Ljava/lang/String;

    .line 31
    .line 32
    .line 33
    move-result-object v3

    .line 34
    invoke-virtual {v0}, Ljava/lang/StackTraceElement;->getLineNumber()I

    .line 35
    .line 36
    .line 37
    move-result v0

    .line 38
    const-string v4, "_COROUTINE."

    .line 39
    .line 40
    invoke-virtual {v4, v1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 41
    .line 42
    .line 43
    move-result-object v1

    .line 44
    const-string v4, "_"

    .line 45
    .line 46
    invoke-direct {v2, v1, v4, v3, v0}, Ljava/lang/StackTraceElement;-><init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;I)V

    .line 47
    .line 48
    .line 49
    sput-object v2, Ladmd;->a:Ljava/lang/StackTraceElement;

    .line 50
    .line 51
    :try_start_0
    const-string v0, "acwm"

    .line 52
    .line 53
    invoke-static {v0}, Ljava/lang/Class;->forName(Ljava/lang/String;)Ljava/lang/Class;

    .line 54
    .line 55
    .line 56
    move-result-object v0

    .line 57
    invoke-virtual {v0}, Ljava/lang/Class;->getCanonicalName()Ljava/lang/String;

    .line 58
    .line 59
    .line 60
    move-result-object v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 61
    goto :goto_0

    .line 62
    :catchall_0
    move-exception v0

    .line 63
    invoke-static {v0}, Lacsp;->O(Ljava/lang/Throwable;)Ljava/lang/Object;

    .line 64
    .line 65
    .line 66
    move-result-object v0

    .line 67
    :goto_0
    invoke-static {v0}, Lactm;->a(Ljava/lang/Object;)Ljava/lang/Throwable;

    .line 68
    .line 69
    .line 70
    move-result-object v1

    .line 71
    if-eqz v1, :cond_0

    .line 72
    .line 73
    const-string v0, "kotlin.coroutines.jvm.internal.BaseContinuationImpl"

    .line 74
    .line 75
    :cond_0
    check-cast v0, Ljava/lang/String;

    .line 76
    .line 77
    sput-object v0, Ladmd;->b:Ljava/lang/String;

    .line 78
    .line 79
    :try_start_1
    const-string v0, "admd"

    .line 80
    .line 81
    invoke-static {v0}, Ljava/lang/Class;->forName(Ljava/lang/String;)Ljava/lang/Class;

    .line 82
    .line 83
    .line 84
    move-result-object v0

    .line 85
    invoke-virtual {v0}, Ljava/lang/Class;->getCanonicalName()Ljava/lang/String;

    .line 86
    .line 87
    .line 88
    move-result-object v0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 89
    goto :goto_1

    .line 90
    :catchall_1
    move-exception v0

    .line 91
    invoke-static {v0}, Lacsp;->O(Ljava/lang/Throwable;)Ljava/lang/Object;

    .line 92
    .line 93
    .line 94
    move-result-object v0

    .line 95
    :goto_1
    invoke-static {v0}, Lactm;->a(Ljava/lang/Object;)Ljava/lang/Throwable;

    .line 96
    .line 97
    .line 98
    move-result-object v1

    .line 99
    if-eqz v1, :cond_1

    .line 100
    .line 101
    const-string v0, "kotlinx.coroutines.internal.StackTraceRecoveryKt"

    .line 102
    .line 103
    :cond_1
    check-cast v0, Ljava/lang/String;

    .line 104
    .line 105
    sput-object v0, Ladmd;->c:Ljava/lang/String;

    .line 106
    .line 107
    return-void
.end method

.method public static final a(Ljava/lang/Throwable;Lacwp;)Ljava/lang/Throwable;
    .locals 10

    .line 1
    sget-boolean v0, Ladkr;->b:Z

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_2

    .line 5
    .line 6
    const-string v0, "exception"

    .line 7
    .line 8
    invoke-static {p0, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    const-string v0, "topFrame"

    .line 12
    .line 13
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 14
    .line 15
    .line 16
    instance-of v2, p0, Ljava/util/concurrent/CancellationException;

    .line 17
    .line 18
    if-nez v2, :cond_11

    .line 19
    .line 20
    new-instance v2, Ladkn;

    .line 21
    .line 22
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 23
    .line 24
    .line 25
    const-string v0, "<this>"

    .line 26
    .line 27
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 28
    .line 29
    .line 30
    sget-object v0, Ladkp;->a:Ladkp;

    .line 31
    .line 32
    invoke-static {p1, v0}, Lzyr;->d(Ljava/lang/Object;Lacxs;)Ladah;

    .line 33
    .line 34
    .line 35
    move-result-object p1

    .line 36
    sget-object v0, Ladkq;->a:Ladkq;

    .line 37
    .line 38
    invoke-static {p1, v0}, Lzyr;->h(Ladah;Lacxs;)Ladah;

    .line 39
    .line 40
    .line 41
    move-result-object p1

    .line 42
    invoke-static {p1}, Lzyr;->f(Ladah;)Ljava/util/List;

    .line 43
    .line 44
    .line 45
    move-result-object p1

    .line 46
    invoke-direct {v2, p1}, Ladkn;-><init>(Ljava/util/List;)V

    .line 47
    .line 48
    .line 49
    invoke-virtual {p0}, Ljava/lang/Throwable;->getSuppressed()[Ljava/lang/Throwable;

    .line 50
    .line 51
    .line 52
    move-result-object p1

    .line 53
    const-string v0, "getSuppressed(...)"

    .line 54
    .line 55
    invoke-static {p1, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 56
    .line 57
    .line 58
    array-length v0, p1

    .line 59
    :goto_0
    if-ge v1, v0, :cond_1

    .line 60
    .line 61
    aget-object v3, p1, v1

    .line 62
    .line 63
    instance-of v4, v3, Ladkn;

    .line 64
    .line 65
    if-eqz v4, :cond_0

    .line 66
    .line 67
    check-cast v3, Ladkn;

    .line 68
    .line 69
    iget-object v4, v2, Ladkn;->a:Ljava/util/List;

    .line 70
    .line 71
    invoke-interface {v4}, Ljava/util/List;->size()I

    .line 72
    .line 73
    .line 74
    move-result v5

    .line 75
    iget-object v3, v3, Ladkn;->a:Ljava/util/List;

    .line 76
    .line 77
    invoke-interface {v3}, Ljava/util/List;->size()I

    .line 78
    .line 79
    .line 80
    move-result v6

    .line 81
    if-gt v5, v6, :cond_0

    .line 82
    .line 83
    invoke-interface {v3}, Ljava/util/List;->size()I

    .line 84
    .line 85
    .line 86
    move-result v5

    .line 87
    invoke-interface {v4}, Ljava/util/List;->size()I

    .line 88
    .line 89
    .line 90
    move-result v6

    .line 91
    sub-int/2addr v5, v6

    .line 92
    invoke-interface {v3}, Ljava/util/List;->size()I

    .line 93
    .line 94
    .line 95
    move-result v6

    .line 96
    invoke-interface {v3, v5, v6}, Ljava/util/List;->subList(II)Ljava/util/List;

    .line 97
    .line 98
    .line 99
    move-result-object v3

    .line 100
    invoke-static {v4, v3}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 101
    .line 102
    .line 103
    move-result v3

    .line 104
    if-nez v3, :cond_11

    .line 105
    .line 106
    :cond_0
    add-int/lit8 v1, v1, 0x1

    .line 107
    .line 108
    goto :goto_0

    .line 109
    :cond_1
    invoke-static {p0, v2}, Lzyn;->d(Ljava/lang/Throwable;Ljava/lang/Throwable;)V

    .line 110
    .line 111
    .line 112
    sget-object p1, Ladkr;->a:Ljava/util/concurrent/atomic/LongAdder;

    .line 113
    .line 114
    invoke-static {p1}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/concurrent/atomic/LongAdder;)V

    .line 115
    .line 116
    .line 117
    return-object p0

    .line 118
    :cond_2
    invoke-virtual {p0}, Ljava/lang/Throwable;->getCause()Ljava/lang/Throwable;

    .line 119
    .line 120
    .line 121
    move-result-object v0

    .line 122
    if-eqz v0, :cond_5

    .line 123
    .line 124
    invoke-virtual {p0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 125
    .line 126
    .line 127
    move-result-object v2

    .line 128
    invoke-virtual {v0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 129
    .line 130
    .line 131
    move-result-object v3

    .line 132
    invoke-static {v3, v2}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 133
    .line 134
    .line 135
    move-result v2

    .line 136
    if-eqz v2, :cond_5

    .line 137
    .line 138
    invoke-virtual {p0}, Ljava/lang/Throwable;->getStackTrace()[Ljava/lang/StackTraceElement;

    .line 139
    .line 140
    .line 141
    move-result-object v2

    .line 142
    array-length v3, v2

    .line 143
    move v4, v1

    .line 144
    :goto_1
    if-ge v4, v3, :cond_4

    .line 145
    .line 146
    aget-object v5, v2, v4

    .line 147
    .line 148
    invoke-static {v5}, Ladmd;->d(Ljava/lang/StackTraceElement;)Z

    .line 149
    .line 150
    .line 151
    move-result v5

    .line 152
    if-eqz v5, :cond_3

    .line 153
    .line 154
    new-instance v3, Lactk;

    .line 155
    .line 156
    invoke-direct {v3, v0, v2}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 157
    .line 158
    .line 159
    goto :goto_2

    .line 160
    :cond_3
    add-int/lit8 v4, v4, 0x1

    .line 161
    .line 162
    goto :goto_1

    .line 163
    :cond_4
    new-array v0, v1, [Ljava/lang/StackTraceElement;

    .line 164
    .line 165
    new-instance v3, Lactk;

    .line 166
    .line 167
    invoke-direct {v3, p0, v0}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 168
    .line 169
    .line 170
    goto :goto_2

    .line 171
    :cond_5
    new-array v0, v1, [Ljava/lang/StackTraceElement;

    .line 172
    .line 173
    new-instance v3, Lactk;

    .line 174
    .line 175
    invoke-direct {v3, p0, v0}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 176
    .line 177
    .line 178
    :goto_2
    iget-object v0, v3, Lactk;->b:Ljava/lang/Object;

    .line 179
    .line 180
    iget-object v2, v3, Lactk;->a:Ljava/lang/Object;

    .line 181
    .line 182
    check-cast v2, Ljava/lang/Throwable;

    .line 183
    .line 184
    check-cast v0, [Ljava/lang/StackTraceElement;

    .line 185
    .line 186
    invoke-static {v2}, Ladln;->a(Ljava/lang/Throwable;)Ljava/lang/Throwable;

    .line 187
    .line 188
    .line 189
    move-result-object v3

    .line 190
    if-eqz v3, :cond_11

    .line 191
    .line 192
    new-instance v4, Ljava/util/ArrayDeque;

    .line 193
    .line 194
    invoke-direct {v4}, Ljava/util/ArrayDeque;-><init>()V

    .line 195
    .line 196
    .line 197
    invoke-interface {p1}, Lacwp;->dn()Ljava/lang/StackTraceElement;

    .line 198
    .line 199
    .line 200
    move-result-object v5

    .line 201
    if-eqz v5, :cond_6

    .line 202
    .line 203
    invoke-virtual {v4, v5}, Ljava/util/ArrayDeque;->add(Ljava/lang/Object;)Z

    .line 204
    .line 205
    .line 206
    :cond_6
    :goto_3
    instance-of v5, p1, Lacwp;

    .line 207
    .line 208
    const/4 v6, 0x1

    .line 209
    if-eq v6, v5, :cond_7

    .line 210
    .line 211
    const/4 p1, 0x0

    .line 212
    :cond_7
    if-eqz p1, :cond_9

    .line 213
    .line 214
    invoke-interface {p1}, Lacwp;->do()Lacwp;

    .line 215
    .line 216
    .line 217
    move-result-object p1

    .line 218
    if-eqz p1, :cond_9

    .line 219
    .line 220
    invoke-interface {p1}, Lacwp;->dn()Ljava/lang/StackTraceElement;

    .line 221
    .line 222
    .line 223
    move-result-object v5

    .line 224
    if-eqz v5, :cond_8

    .line 225
    .line 226
    invoke-virtual {v4, v5}, Ljava/util/ArrayDeque;->add(Ljava/lang/Object;)Z

    .line 227
    .line 228
    .line 229
    :cond_8
    goto :goto_3

    .line 230
    :cond_9
    invoke-virtual {v4}, Ljava/util/ArrayDeque;->isEmpty()Z

    .line 231
    .line 232
    .line 233
    move-result p1

    .line 234
    if-nez p1, :cond_11

    .line 235
    .line 236
    const/4 p1, -0x1

    .line 237
    if-eq v2, p0, :cond_d

    .line 238
    .line 239
    array-length p0, v0

    .line 240
    move v5, v1

    .line 241
    :goto_4
    if-ge v5, p0, :cond_a

    .line 242
    .line 243
    aget-object v7, v0, v5

    .line 244
    .line 245
    invoke-static {v7}, Ladmd;->d(Ljava/lang/StackTraceElement;)Z

    .line 246
    .line 247
    .line 248
    move-result v7

    .line 249
    if-nez v7, :cond_b

    .line 250
    .line 251
    add-int/lit8 v5, v5, 0x1

    .line 252
    .line 253
    goto :goto_4

    .line 254
    :cond_a
    move v5, p1

    .line 255
    :cond_b
    add-int/2addr v5, v6

    .line 256
    add-int/2addr p0, p1

    .line 257
    if-gt v5, p0, :cond_d

    .line 258
    .line 259
    :goto_5
    aget-object v6, v0, p0

    .line 260
    .line 261
    invoke-virtual {v4}, Ljava/util/ArrayDeque;->getLast()Ljava/lang/Object;

    .line 262
    .line 263
    .line 264
    move-result-object v7

    .line 265
    check-cast v7, Ljava/lang/StackTraceElement;

    .line 266
    .line 267
    invoke-virtual {v6}, Ljava/lang/StackTraceElement;->getLineNumber()I

    .line 268
    .line 269
    .line 270
    move-result v8

    .line 271
    invoke-virtual {v7}, Ljava/lang/StackTraceElement;->getLineNumber()I

    .line 272
    .line 273
    .line 274
    move-result v9

    .line 275
    if-ne v8, v9, :cond_c

    .line 276
    .line 277
    invoke-virtual {v6}, Ljava/lang/StackTraceElement;->getMethodName()Ljava/lang/String;

    .line 278
    .line 279
    .line 280
    move-result-object v8

    .line 281
    invoke-virtual {v7}, Ljava/lang/StackTraceElement;->getMethodName()Ljava/lang/String;

    .line 282
    .line 283
    .line 284
    move-result-object v9

    .line 285
    invoke-static {v8, v9}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 286
    .line 287
    .line 288
    move-result v8

    .line 289
    if-eqz v8, :cond_c

    .line 290
    .line 291
    invoke-virtual {v6}, Ljava/lang/StackTraceElement;->getFileName()Ljava/lang/String;

    .line 292
    .line 293
    .line 294
    move-result-object v8

    .line 295
    invoke-virtual {v7}, Ljava/lang/StackTraceElement;->getFileName()Ljava/lang/String;

    .line 296
    .line 297
    .line 298
    move-result-object v9

    .line 299
    invoke-static {v8, v9}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 300
    .line 301
    .line 302
    move-result v8

    .line 303
    if-eqz v8, :cond_c

    .line 304
    .line 305
    invoke-virtual {v6}, Ljava/lang/StackTraceElement;->getClassName()Ljava/lang/String;

    .line 306
    .line 307
    .line 308
    move-result-object v6

    .line 309
    invoke-virtual {v7}, Ljava/lang/StackTraceElement;->getClassName()Ljava/lang/String;

    .line 310
    .line 311
    .line 312
    move-result-object v7

    .line 313
    invoke-static {v6, v7}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 314
    .line 315
    .line 316
    move-result v6

    .line 317
    if-eqz v6, :cond_c

    .line 318
    .line 319
    invoke-virtual {v4}, Ljava/util/ArrayDeque;->removeLast()Ljava/lang/Object;

    .line 320
    .line 321
    .line 322
    :cond_c
    aget-object v6, v0, p0

    .line 323
    .line 324
    invoke-virtual {v4, v6}, Ljava/util/ArrayDeque;->addFirst(Ljava/lang/Object;)V

    .line 325
    .line 326
    .line 327
    if-eq p0, v5, :cond_d

    .line 328
    .line 329
    add-int/lit8 p0, p0, -0x1

    .line 330
    .line 331
    goto :goto_5

    .line 332
    :cond_d
    sget-object p0, Ladmd;->a:Ljava/lang/StackTraceElement;

    .line 333
    .line 334
    invoke-virtual {v4, p0}, Ljava/util/ArrayDeque;->addFirst(Ljava/lang/Object;)V

    .line 335
    .line 336
    .line 337
    invoke-virtual {v2}, Ljava/lang/Throwable;->getStackTrace()[Ljava/lang/StackTraceElement;

    .line 338
    .line 339
    .line 340
    move-result-object p0

    .line 341
    sget-object v0, Ladmd;->b:Ljava/lang/String;

    .line 342
    .line 343
    invoke-static {p0, v0}, Ladmd;->e([Ljava/lang/StackTraceElement;Ljava/lang/String;)I

    .line 344
    .line 345
    .line 346
    move-result v0

    .line 347
    if-ne v0, p1, :cond_e

    .line 348
    .line 349
    new-array p0, v1, [Ljava/lang/StackTraceElement;

    .line 350
    .line 351
    invoke-interface {v4, p0}, Ljava/util/Collection;->toArray([Ljava/lang/Object;)[Ljava/lang/Object;

    .line 352
    .line 353
    .line 354
    move-result-object p0

    .line 355
    check-cast p0, [Ljava/lang/StackTraceElement;

    .line 356
    .line 357
    invoke-virtual {v3, p0}, Ljava/lang/Throwable;->setStackTrace([Ljava/lang/StackTraceElement;)V

    .line 358
    .line 359
    .line 360
    goto :goto_8

    .line 361
    :cond_e
    invoke-virtual {v4}, Ljava/util/ArrayDeque;->size()I

    .line 362
    .line 363
    .line 364
    move-result p1

    .line 365
    add-int/2addr p1, v0

    .line 366
    new-array p1, p1, [Ljava/lang/StackTraceElement;

    .line 367
    .line 368
    move v2, v1

    .line 369
    :goto_6
    if-ge v2, v0, :cond_f

    .line 370
    .line 371
    aget-object v5, p0, v2

    .line 372
    .line 373
    aput-object v5, p1, v2

    .line 374
    .line 375
    add-int/lit8 v2, v2, 0x1

    .line 376
    .line 377
    goto :goto_6

    .line 378
    :cond_f
    invoke-interface {v4}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 379
    .line 380
    .line 381
    move-result-object p0

    .line 382
    :goto_7
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 383
    .line 384
    .line 385
    move-result v2

    .line 386
    if-eqz v2, :cond_10

    .line 387
    .line 388
    add-int/lit8 v2, v1, 0x1

    .line 389
    .line 390
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 391
    .line 392
    .line 393
    move-result-object v4

    .line 394
    check-cast v4, Ljava/lang/StackTraceElement;

    .line 395
    .line 396
    add-int/2addr v1, v0

    .line 397
    aput-object v4, p1, v1

    .line 398
    .line 399
    move v1, v2

    .line 400
    goto :goto_7

    .line 401
    :cond_10
    invoke-virtual {v3, p1}, Ljava/lang/Throwable;->setStackTrace([Ljava/lang/StackTraceElement;)V

    .line 402
    .line 403
    .line 404
    :goto_8
    move-object p0, v3

    .line 405
    :cond_11
    return-object p0
.end method

.method public static final b(Ljava/lang/Throwable;)Ljava/lang/Throwable;
    .locals 7

    .line 1
    sget-boolean v0, Ladkr;->b:Z

    .line 2
    .line 3
    if-nez v0, :cond_5

    .line 4
    .line 5
    sget-boolean v0, Ladck;->b:Z

    .line 6
    .line 7
    if-eqz v0, :cond_5

    .line 8
    .line 9
    invoke-static {p0}, Ladln;->a(Ljava/lang/Throwable;)Ljava/lang/Throwable;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    if-eqz v0, :cond_5

    .line 14
    .line 15
    invoke-virtual {v0}, Ljava/lang/Throwable;->getStackTrace()[Ljava/lang/StackTraceElement;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    array-length v1, p0

    .line 20
    add-int/lit8 v2, v1, -0x1

    .line 21
    .line 22
    const/4 v3, -0x1

    .line 23
    if-ltz v2, :cond_0

    .line 24
    .line 25
    :goto_0
    add-int/lit8 v4, v2, -0x1

    .line 26
    .line 27
    aget-object v5, p0, v2

    .line 28
    .line 29
    sget-object v6, Ladmd;->c:Ljava/lang/String;

    .line 30
    .line 31
    invoke-virtual {v5}, Ljava/lang/StackTraceElement;->getClassName()Ljava/lang/String;

    .line 32
    .line 33
    .line 34
    move-result-object v5

    .line 35
    invoke-static {v6, v5}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 36
    .line 37
    .line 38
    move-result v5

    .line 39
    if-nez v5, :cond_1

    .line 40
    .line 41
    if-ltz v4, :cond_0

    .line 42
    .line 43
    move v2, v4

    .line 44
    goto :goto_0

    .line 45
    :cond_0
    move v2, v3

    .line 46
    :cond_1
    sget-object v4, Ladmd;->b:Ljava/lang/String;

    .line 47
    .line 48
    invoke-static {p0, v4}, Ladmd;->e([Ljava/lang/StackTraceElement;Ljava/lang/String;)I

    .line 49
    .line 50
    .line 51
    move-result v4

    .line 52
    const/4 v5, 0x0

    .line 53
    if-ne v4, v3, :cond_2

    .line 54
    .line 55
    move v4, v5

    .line 56
    goto :goto_1

    .line 57
    :cond_2
    sub-int v4, v1, v4

    .line 58
    .line 59
    :goto_1
    sub-int/2addr v1, v2

    .line 60
    sub-int/2addr v1, v4

    .line 61
    new-array v4, v1, [Ljava/lang/StackTraceElement;

    .line 62
    .line 63
    :goto_2
    if-ge v5, v1, :cond_4

    .line 64
    .line 65
    if-nez v5, :cond_3

    .line 66
    .line 67
    sget-object v6, Ladmd;->a:Ljava/lang/StackTraceElement;

    .line 68
    .line 69
    goto :goto_3

    .line 70
    :cond_3
    add-int/lit8 v6, v2, 0x1

    .line 71
    .line 72
    add-int/2addr v6, v5

    .line 73
    add-int/2addr v6, v3

    .line 74
    aget-object v6, p0, v6

    .line 75
    .line 76
    :goto_3
    aput-object v6, v4, v5

    .line 77
    .line 78
    add-int/lit8 v5, v5, 0x1

    .line 79
    .line 80
    goto :goto_2

    .line 81
    :cond_4
    invoke-virtual {v0, v4}, Ljava/lang/Throwable;->setStackTrace([Ljava/lang/StackTraceElement;)V

    .line 82
    .line 83
    .line 84
    move-object p0, v0

    .line 85
    :cond_5
    return-object p0
.end method

.method public static final c(Ljava/lang/Throwable;)Ljava/lang/Throwable;
    .locals 5

    .line 1
    invoke-virtual {p0}, Ljava/lang/Throwable;->getCause()Ljava/lang/Throwable;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    if-eqz v0, :cond_1

    .line 6
    .line 7
    invoke-virtual {p0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 8
    .line 9
    .line 10
    move-result-object v1

    .line 11
    invoke-virtual {v0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 12
    .line 13
    .line 14
    move-result-object v2

    .line 15
    invoke-static {v2, v1}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 16
    .line 17
    .line 18
    move-result v1

    .line 19
    if-eqz v1, :cond_1

    .line 20
    .line 21
    invoke-virtual {p0}, Ljava/lang/Throwable;->getStackTrace()[Ljava/lang/StackTraceElement;

    .line 22
    .line 23
    .line 24
    move-result-object v1

    .line 25
    array-length v2, v1

    .line 26
    const/4 v3, 0x0

    .line 27
    :goto_0
    if-ge v3, v2, :cond_1

    .line 28
    .line 29
    aget-object v4, v1, v3

    .line 30
    .line 31
    invoke-static {v4}, Ladmd;->d(Ljava/lang/StackTraceElement;)Z

    .line 32
    .line 33
    .line 34
    move-result v4

    .line 35
    if-eqz v4, :cond_0

    .line 36
    .line 37
    move-object p0, v0

    .line 38
    goto :goto_1

    .line 39
    :cond_0
    add-int/lit8 v3, v3, 0x1

    .line 40
    .line 41
    goto :goto_0

    .line 42
    :cond_1
    :goto_1
    return-object p0
.end method

.method public static final d(Ljava/lang/StackTraceElement;)Z
    .locals 2

    .line 1
    invoke-virtual {p0}, Ljava/lang/StackTraceElement;->getClassName()Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    const-string v0, "_COROUTINE"

    .line 6
    .line 7
    const/4 v1, 0x0

    .line 8
    invoke-static {p0, v0, v1}, Lacyo;->Y(Ljava/lang/String;Ljava/lang/String;Z)Z

    .line 9
    .line 10
    .line 11
    move-result p0

    .line 12
    return p0
.end method

.method private static final e([Ljava/lang/StackTraceElement;Ljava/lang/String;)I
    .locals 3

    .line 1
    array-length v0, p0

    .line 2
    const/4 v1, 0x0

    .line 3
    :goto_0
    if-ge v1, v0, :cond_0

    .line 4
    .line 5
    aget-object v2, p0, v1

    .line 6
    .line 7
    invoke-virtual {v2}, Ljava/lang/StackTraceElement;->getClassName()Ljava/lang/String;

    .line 8
    .line 9
    .line 10
    move-result-object v2

    .line 11
    invoke-static {p1, v2}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 12
    .line 13
    .line 14
    move-result v2

    .line 15
    if-nez v2, :cond_1

    .line 16
    .line 17
    add-int/lit8 v1, v1, 0x1

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    const/4 v1, -0x1

    .line 21
    :cond_1
    return v1
.end method
