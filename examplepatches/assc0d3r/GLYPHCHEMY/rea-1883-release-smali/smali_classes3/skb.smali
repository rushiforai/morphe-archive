.class public final Lskb;
.super Lqhj;
.source "PG"


# static fields
.field public static final a:[Lqic;

.field private static final f:Lxhg;


# instance fields
.field private final g:Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;


# direct methods
.method static constructor <clinit>()V
    .locals 3

    .line 1
    const/16 v0, 0x9

    .line 2
    .line 3
    new-array v0, v0, [Lqic;

    .line 4
    .line 5
    const/4 v1, 0x0

    .line 6
    sget-object v2, Lqij;->a:Lqij;

    .line 7
    .line 8
    aput-object v2, v0, v1

    .line 9
    .line 10
    const/4 v1, 0x1

    .line 11
    sget-object v2, Lsbl;->R:Lsbl;

    .line 12
    .line 13
    aput-object v2, v0, v1

    .line 14
    .line 15
    const/4 v1, 0x2

    .line 16
    sget-object v2, Lsbl;->h:Lsbl;

    .line 17
    .line 18
    aput-object v2, v0, v1

    .line 19
    .line 20
    const/4 v1, 0x3

    .line 21
    sget-object v2, Lsbl;->Q:Lsbl;

    .line 22
    .line 23
    aput-object v2, v0, v1

    .line 24
    .line 25
    const/4 v1, 0x4

    .line 26
    sget-object v2, Lsbl;->d:Lsbl;

    .line 27
    .line 28
    aput-object v2, v0, v1

    .line 29
    .line 30
    const/4 v1, 0x5

    .line 31
    sget-object v2, Lsbl;->g:Lsbl;

    .line 32
    .line 33
    aput-object v2, v0, v1

    .line 34
    .line 35
    const/4 v1, 0x6

    .line 36
    sget-object v2, Lsbl;->c:Lsbl;

    .line 37
    .line 38
    aput-object v2, v0, v1

    .line 39
    .line 40
    const/4 v1, 0x7

    .line 41
    sget-object v2, Lsbl;->f:Lsbl;

    .line 42
    .line 43
    aput-object v2, v0, v1

    .line 44
    .line 45
    const/16 v1, 0x8

    .line 46
    .line 47
    sget-object v2, Lsbl;->a:Lsbl;

    .line 48
    .line 49
    aput-object v2, v0, v1

    .line 50
    .line 51
    sput-object v0, Lskb;->a:[Lqic;

    .line 52
    .line 53
    const-string v0, "com/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessorHelper"

    .line 54
    .line 55
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 56
    .line 57
    .line 58
    move-result-object v0

    .line 59
    sput-object v0, Lskb;->f:Lxhg;

    .line 60
    .line 61
    return-void
.end method

.method public constructor <init>(Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Lqhj;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lskb;->g:Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a()[Lqic;
    .locals 0

    .line 1
    sget-object p0, Lskb;->a:[Lqic;

    .line 2
    .line 3
    return-object p0
.end method

.method protected final b(Lqic;[Ljava/lang/Object;)Z
    .locals 17

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    sget-object v2, Lqij;->a:Lqij;

    .line 6
    .line 7
    const-string v3, "InputActionsUserFeatureProcessor.java"

    .line 8
    .line 9
    const-string v4, "com/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor"

    .line 10
    .line 11
    const/4 v5, 0x1

    .line 12
    const/4 v6, 0x0

    .line 13
    if-ne v2, v1, :cond_1

    .line 14
    .line 15
    iget-object v0, v0, Lskb;->g:Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;

    .line 16
    .line 17
    aget-object v1, p2, v6

    .line 18
    .line 19
    check-cast v1, Lqid;

    .line 20
    .line 21
    aget-object v2, p2, v5

    .line 22
    .line 23
    check-cast v2, Lqih;

    .line 24
    .line 25
    sget-object v6, Lsbp;->a:Lsbp;

    .line 26
    .line 27
    if-ne v1, v6, :cond_14

    .line 28
    .line 29
    iget-object v1, v0, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->g:Laawz;

    .line 30
    .line 31
    iget-object v6, v1, Laawz;->b:Laaxe;

    .line 32
    .line 33
    check-cast v6, Lzcn;

    .line 34
    .line 35
    iget v6, v6, Lzcn;->b:I

    .line 36
    .line 37
    and-int/2addr v6, v5

    .line 38
    if-eqz v6, :cond_0

    .line 39
    .line 40
    sget-object v6, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->a:Lxhg;

    .line 41
    .line 42
    invoke-virtual {v6}, Lxgw;->d()Lxhu;

    .line 43
    .line 44
    .line 45
    move-result-object v6

    .line 46
    check-cast v6, Lxhd;

    .line 47
    .line 48
    const-string v7, "processBeginSession"

    .line 49
    .line 50
    const/16 v8, 0x1a4

    .line 51
    .line 52
    invoke-interface {v6, v4, v7, v8, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 53
    .line 54
    .line 55
    move-result-object v3

    .line 56
    check-cast v3, Lxhd;

    .line 57
    .line 58
    const-string v4, "Last session not ended."

    .line 59
    .line 60
    invoke-interface {v3, v4}, Lxhd;->t(Ljava/lang/String;)V

    .line 61
    .line 62
    .line 63
    :cond_0
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->m()V

    .line 64
    .line 65
    .line 66
    invoke-virtual {v2}, Lqih;->a()J

    .line 67
    .line 68
    .line 69
    move-result-wide v2

    .line 70
    invoke-virtual {v1}, Laawz;->O()V

    .line 71
    .line 72
    .line 73
    iget-object v1, v1, Laawz;->b:Laaxe;

    .line 74
    .line 75
    check-cast v1, Lzcn;

    .line 76
    .line 77
    iget v4, v1, Lzcn;->b:I

    .line 78
    .line 79
    or-int/2addr v4, v5

    .line 80
    iput v4, v1, Lzcn;->b:I

    .line 81
    .line 82
    iput-wide v2, v1, Lzcn;->c:J

    .line 83
    .line 84
    sget-object v1, Lska;->e:Lomh;

    .line 85
    .line 86
    invoke-interface {v1}, Lomh;->g()Ljava/lang/Object;

    .line 87
    .line 88
    .line 89
    move-result-object v1

    .line 90
    check-cast v1, Ljava/lang/Long;

    .line 91
    .line 92
    invoke-virtual {v1}, Ljava/lang/Long;->longValue()J

    .line 93
    .line 94
    .line 95
    move-result-wide v1

    .line 96
    iput-wide v1, v0, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->e:J

    .line 97
    .line 98
    goto/16 :goto_1

    .line 99
    .line 100
    :cond_1
    sget-object v2, Lsbl;->R:Lsbl;

    .line 101
    .line 102
    const-string v7, "doProcessMetrics"

    .line 103
    .line 104
    const-string v8, "com/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessorHelper"

    .line 105
    .line 106
    const/4 v9, 0x2

    .line 107
    const-string v10, "InputActionsUserFeatureProcessorHelper.java"

    .line 108
    .line 109
    if-ne v2, v1, :cond_5

    .line 110
    .line 111
    aget-object v1, p2, v6

    .line 112
    .line 113
    if-nez v1, :cond_2

    .line 114
    .line 115
    sget-object v0, Lskb;->f:Lxhg;

    .line 116
    .line 117
    sget-object v1, Lood;->a:Lood;

    .line 118
    .line 119
    invoke-virtual {v0, v1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 120
    .line 121
    .line 122
    move-result-object v0

    .line 123
    const/16 v1, 0x29

    .line 124
    .line 125
    invoke-interface {v0, v8, v7, v1, v10}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 126
    .line 127
    .line 128
    move-result-object v0

    .line 129
    check-cast v0, Lxhd;

    .line 130
    .line 131
    const-string v1, "the 0th argument is null!"

    .line 132
    .line 133
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 134
    .line 135
    .line 136
    move v5, v6

    .line 137
    return v5

    .line 138
    :cond_2
    iget-object v0, v0, Lskb;->g:Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;

    .line 139
    .line 140
    check-cast v1, Ljava/lang/Number;

    .line 141
    .line 142
    invoke-virtual {v1}, Ljava/lang/Number;->longValue()J

    .line 143
    .line 144
    .line 145
    move-result-wide v1

    .line 146
    iget-object v0, v0, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->g:Laawz;

    .line 147
    .line 148
    iget-object v3, v0, Laawz;->b:Laaxe;

    .line 149
    .line 150
    check-cast v3, Lzcn;

    .line 151
    .line 152
    iget-object v3, v3, Lzcn;->e:Lzcq;

    .line 153
    .line 154
    if-nez v3, :cond_3

    .line 155
    .line 156
    sget-object v3, Lzcq;->a:Lzcq;

    .line 157
    .line 158
    :cond_3
    invoke-virtual {v3}, Laaxe;->q()Laawz;

    .line 159
    .line 160
    .line 161
    move-result-object v3

    .line 162
    invoke-virtual {v3}, Laawz;->O()V

    .line 163
    .line 164
    .line 165
    iget-object v4, v3, Laawz;->b:Laaxe;

    .line 166
    .line 167
    check-cast v4, Lzcq;

    .line 168
    .line 169
    iget-object v6, v4, Lzcq;->c:Laaxo;

    .line 170
    .line 171
    invoke-interface {v6}, Laaxo;->c()Z

    .line 172
    .line 173
    .line 174
    move-result v7

    .line 175
    if-nez v7, :cond_4

    .line 176
    .line 177
    invoke-static {v6}, Laaxe;->D(Laaxo;)Laaxo;

    .line 178
    .line 179
    .line 180
    move-result-object v6

    .line 181
    iput-object v6, v4, Lzcq;->c:Laaxo;

    .line 182
    .line 183
    :cond_4
    iget-object v4, v4, Lzcq;->c:Laaxo;

    .line 184
    .line 185
    invoke-interface {v4, v1, v2}, Laaxo;->f(J)V

    .line 186
    .line 187
    .line 188
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    .line 189
    .line 190
    .line 191
    move-result-object v1

    .line 192
    check-cast v1, Lzcq;

    .line 193
    .line 194
    invoke-virtual {v0}, Laawz;->O()V

    .line 195
    .line 196
    .line 197
    iget-object v0, v0, Laawz;->b:Laaxe;

    .line 198
    .line 199
    check-cast v0, Lzcn;

    .line 200
    .line 201
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 202
    .line 203
    .line 204
    iput-object v1, v0, Lzcn;->e:Lzcq;

    .line 205
    .line 206
    iget v1, v0, Lzcn;->b:I

    .line 207
    .line 208
    or-int/2addr v1, v9

    .line 209
    iput v1, v0, Lzcn;->b:I

    .line 210
    .line 211
    goto/16 :goto_1

    .line 212
    .line 213
    :cond_5
    sget-object v2, Lsbl;->h:Lsbl;

    .line 214
    .line 215
    const/4 v11, 0x4

    .line 216
    if-ne v2, v1, :cond_7

    .line 217
    .line 218
    iget-object v0, v0, Lskb;->g:Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;

    .line 219
    .line 220
    aget-object v1, p2, v6

    .line 221
    .line 222
    check-cast v1, Lzbg;

    .line 223
    .line 224
    iget-boolean v2, v0, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->c:Z

    .line 225
    .line 226
    if-nez v2, :cond_14

    .line 227
    .line 228
    iget-object v0, v0, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->f:Laawz;

    .line 229
    .line 230
    iget-object v2, v0, Laawz;->b:Laaxe;

    .line 231
    .line 232
    check-cast v2, Lzkd;

    .line 233
    .line 234
    iget-object v2, v2, Lzkd;->e:Lzbg;

    .line 235
    .line 236
    if-nez v2, :cond_6

    .line 237
    .line 238
    sget-object v2, Lzbg;->a:Lzbg;

    .line 239
    .line 240
    :cond_6
    invoke-static {v2, v1}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 241
    .line 242
    .line 243
    move-result v2

    .line 244
    if-nez v2, :cond_14

    .line 245
    .line 246
    invoke-virtual {v0}, Laawz;->O()V

    .line 247
    .line 248
    .line 249
    iget-object v2, v0, Laawz;->b:Laaxe;

    .line 250
    .line 251
    check-cast v2, Lzkd;

    .line 252
    .line 253
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 254
    .line 255
    .line 256
    iput-object v1, v2, Lzkd;->e:Lzbg;

    .line 257
    .line 258
    iget v1, v2, Lzkd;->b:I

    .line 259
    .line 260
    or-int/2addr v1, v11

    .line 261
    iput v1, v2, Lzkd;->b:I

    .line 262
    .line 263
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 264
    .line 265
    .line 266
    move-result-object v0

    .line 267
    check-cast v0, Lzkd;

    .line 268
    .line 269
    invoke-virtual {v0}, Laavp;->j()[B

    .line 270
    .line 271
    .line 272
    move-result-object v0

    .line 273
    invoke-static {v0}, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->nativeUpdateUnifiedParams([B)V

    .line 274
    .line 275
    .line 276
    goto/16 :goto_1

    .line 277
    .line 278
    :cond_7
    sget-object v2, Lsbl;->Q:Lsbl;

    .line 279
    .line 280
    if-ne v2, v1, :cond_a

    .line 281
    .line 282
    iget-object v0, v0, Lskb;->g:Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;

    .line 283
    .line 284
    aget-object v1, p2, v6

    .line 285
    .line 286
    check-cast v1, Lzjz;

    .line 287
    .line 288
    iget-object v0, v0, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->g:Laawz;

    .line 289
    .line 290
    iget-object v2, v0, Laawz;->b:Laaxe;

    .line 291
    .line 292
    check-cast v2, Lzcn;

    .line 293
    .line 294
    iget-object v2, v2, Lzcn;->e:Lzcq;

    .line 295
    .line 296
    if-nez v2, :cond_8

    .line 297
    .line 298
    sget-object v2, Lzcq;->a:Lzcq;

    .line 299
    .line 300
    :cond_8
    invoke-virtual {v2}, Laaxe;->q()Laawz;

    .line 301
    .line 302
    .line 303
    move-result-object v2

    .line 304
    invoke-virtual {v2}, Laawz;->O()V

    .line 305
    .line 306
    .line 307
    iget-object v3, v2, Laawz;->b:Laaxe;

    .line 308
    .line 309
    check-cast v3, Lzcq;

    .line 310
    .line 311
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 312
    .line 313
    .line 314
    iget-object v4, v3, Lzcq;->b:Laaxu;

    .line 315
    .line 316
    invoke-interface {v4}, Laaxu;->c()Z

    .line 317
    .line 318
    .line 319
    move-result v6

    .line 320
    if-nez v6, :cond_9

    .line 321
    .line 322
    invoke-static {v4}, Laaxe;->E(Laaxu;)Laaxu;

    .line 323
    .line 324
    .line 325
    move-result-object v4

    .line 326
    iput-object v4, v3, Lzcq;->b:Laaxu;

    .line 327
    .line 328
    :cond_9
    iget-object v3, v3, Lzcq;->b:Laaxu;

    .line 329
    .line 330
    invoke-interface {v3, v1}, Laaxu;->add(Ljava/lang/Object;)Z

    .line 331
    .line 332
    .line 333
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    .line 334
    .line 335
    .line 336
    move-result-object v1

    .line 337
    check-cast v1, Lzcq;

    .line 338
    .line 339
    invoke-virtual {v0}, Laawz;->O()V

    .line 340
    .line 341
    .line 342
    iget-object v0, v0, Laawz;->b:Laaxe;

    .line 343
    .line 344
    check-cast v0, Lzcn;

    .line 345
    .line 346
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 347
    .line 348
    .line 349
    iput-object v1, v0, Lzcn;->e:Lzcq;

    .line 350
    .line 351
    iget v1, v0, Lzcn;->b:I

    .line 352
    .line 353
    or-int/2addr v1, v9

    .line 354
    iput v1, v0, Lzcn;->b:I

    .line 355
    .line 356
    goto/16 :goto_1

    .line 357
    .line 358
    :cond_a
    sget-object v2, Lsbl;->d:Lsbl;

    .line 359
    .line 360
    if-ne v2, v1, :cond_d

    .line 361
    .line 362
    iget-object v0, v0, Lskb;->g:Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;

    .line 363
    .line 364
    aget-object v1, p2, v6

    .line 365
    .line 366
    check-cast v1, Ljava/util/List;

    .line 367
    .line 368
    iget-boolean v2, v0, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->c:Z

    .line 369
    .line 370
    if-nez v2, :cond_14

    .line 371
    .line 372
    iget-object v2, v0, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->g:Laawz;

    .line 373
    .line 374
    iget-object v6, v2, Laawz;->b:Laaxe;

    .line 375
    .line 376
    check-cast v6, Lzcn;

    .line 377
    .line 378
    iget v6, v6, Lzcn;->b:I

    .line 379
    .line 380
    and-int/2addr v6, v5

    .line 381
    const-string v7, "processInputActions"

    .line 382
    .line 383
    if-eqz v6, :cond_c

    .line 384
    .line 385
    invoke-interface {v1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 386
    .line 387
    .line 388
    move-result-object v1

    .line 389
    :goto_0
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 390
    .line 391
    .line 392
    move-result v6

    .line 393
    if-eqz v6, :cond_b

    .line 394
    .line 395
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 396
    .line 397
    .line 398
    move-result-object v6

    .line 399
    check-cast v6, Lzhy;

    .line 400
    .line 401
    iget-object v6, v6, Lzhy;->b:Laawg;

    .line 402
    .line 403
    invoke-virtual {v2}, Laawz;->O()V

    .line 404
    .line 405
    .line 406
    iget-object v8, v2, Laawz;->b:Laaxe;

    .line 407
    .line 408
    check-cast v8, Lzcn;

    .line 409
    .line 410
    invoke-static {v6}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 411
    .line 412
    .line 413
    invoke-virtual {v8}, Lzcn;->b()V

    .line 414
    .line 415
    .line 416
    iget-object v8, v8, Lzcn;->d:Laaxu;

    .line 417
    .line 418
    invoke-interface {v8, v6}, Laaxu;->add(Ljava/lang/Object;)Z

    .line 419
    .line 420
    .line 421
    iget-wide v8, v0, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->b:J

    .line 422
    .line 423
    invoke-virtual {v6}, Laawg;->c()I

    .line 424
    .line 425
    .line 426
    move-result v6

    .line 427
    int-to-long v10, v6

    .line 428
    add-long/2addr v8, v10

    .line 429
    iput-wide v8, v0, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->b:J

    .line 430
    .line 431
    goto :goto_0

    .line 432
    :cond_b
    iget-wide v8, v0, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->e:J

    .line 433
    .line 434
    const-wide/16 v10, 0x0

    .line 435
    .line 436
    cmp-long v1, v8, v10

    .line 437
    .line 438
    if-lez v1, :cond_14

    .line 439
    .line 440
    iget-wide v8, v0, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->b:J

    .line 441
    .line 442
    iget-wide v10, v0, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->e:J

    .line 443
    .line 444
    cmp-long v1, v8, v10

    .line 445
    .line 446
    if-lez v1, :cond_14

    .line 447
    .line 448
    sget-object v1, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->a:Lxhg;

    .line 449
    .line 450
    invoke-virtual {v1}, Lxgw;->d()Lxhu;

    .line 451
    .line 452
    .line 453
    move-result-object v1

    .line 454
    check-cast v1, Lxhd;

    .line 455
    .line 456
    const/16 v6, 0x192

    .line 457
    .line 458
    invoke-interface {v1, v4, v7, v6, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 459
    .line 460
    .line 461
    move-result-object v1

    .line 462
    move-object v6, v1

    .line 463
    check-cast v6, Lxhd;

    .line 464
    .line 465
    iget-wide v8, v0, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->b:J

    .line 466
    .line 467
    iget-wide v10, v0, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->e:J

    .line 468
    .line 469
    const-string v7, "Input action event list size %d is larger than the max size %d, clear the request."

    .line 470
    .line 471
    invoke-interface/range {v6 .. v11}, Lxhd;->D(Ljava/lang/String;JJ)V

    .line 472
    .line 473
    .line 474
    iput-boolean v5, v0, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->c:Z

    .line 475
    .line 476
    invoke-virtual {v2}, Laawz;->O()V

    .line 477
    .line 478
    .line 479
    iget-object v0, v2, Laawz;->b:Laaxe;

    .line 480
    .line 481
    check-cast v0, Lzcn;

    .line 482
    .line 483
    sget-object v1, Laayr;->a:Laayr;

    .line 484
    .line 485
    iput-object v1, v0, Lzcn;->d:Laaxu;

    .line 486
    .line 487
    goto/16 :goto_1

    .line 488
    .line 489
    :cond_c
    sget-object v0, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->a:Lxhg;

    .line 490
    .line 491
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 492
    .line 493
    .line 494
    move-result-object v0

    .line 495
    check-cast v0, Lxhd;

    .line 496
    .line 497
    const/16 v1, 0x188

    .line 498
    .line 499
    invoke-interface {v0, v4, v7, v1, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 500
    .line 501
    .line 502
    move-result-object v0

    .line 503
    check-cast v0, Lxhd;

    .line 504
    .line 505
    const-string v1, "Session not started, ignore the input actions."

    .line 506
    .line 507
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 508
    .line 509
    .line 510
    goto/16 :goto_1

    .line 511
    .line 512
    :cond_d
    sget-object v2, Lsbl;->g:Lsbl;

    .line 513
    .line 514
    if-ne v2, v1, :cond_f

    .line 515
    .line 516
    iget-object v0, v0, Lskb;->g:Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;

    .line 517
    .line 518
    aget-object v1, p2, v6

    .line 519
    .line 520
    check-cast v1, Lzdk;

    .line 521
    .line 522
    iget-boolean v2, v0, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->c:Z

    .line 523
    .line 524
    if-nez v2, :cond_14

    .line 525
    .line 526
    iget-object v0, v0, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->f:Laawz;

    .line 527
    .line 528
    iget-object v2, v0, Laawz;->b:Laaxe;

    .line 529
    .line 530
    check-cast v2, Lzkd;

    .line 531
    .line 532
    iget-object v2, v2, Lzkd;->d:Lzdk;

    .line 533
    .line 534
    if-nez v2, :cond_e

    .line 535
    .line 536
    sget-object v2, Lzdk;->a:Lzdk;

    .line 537
    .line 538
    :cond_e
    invoke-static {v2, v1}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 539
    .line 540
    .line 541
    move-result v2

    .line 542
    if-nez v2, :cond_14

    .line 543
    .line 544
    invoke-virtual {v0}, Laawz;->O()V

    .line 545
    .line 546
    .line 547
    iget-object v2, v0, Laawz;->b:Laaxe;

    .line 548
    .line 549
    check-cast v2, Lzkd;

    .line 550
    .line 551
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 552
    .line 553
    .line 554
    iput-object v1, v2, Lzkd;->d:Lzdk;

    .line 555
    .line 556
    iget v1, v2, Lzkd;->b:I

    .line 557
    .line 558
    or-int/2addr v1, v9

    .line 559
    iput v1, v2, Lzkd;->b:I

    .line 560
    .line 561
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 562
    .line 563
    .line 564
    move-result-object v0

    .line 565
    check-cast v0, Lzkd;

    .line 566
    .line 567
    invoke-virtual {v0}, Laavp;->j()[B

    .line 568
    .line 569
    .line 570
    move-result-object v0

    .line 571
    invoke-static {v0}, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->nativeUpdateUnifiedParams([B)V

    .line 572
    .line 573
    .line 574
    goto/16 :goto_1

    .line 575
    .line 576
    :cond_f
    sget-object v2, Lsbl;->c:Lsbl;

    .line 577
    .line 578
    if-ne v2, v1, :cond_10

    .line 579
    .line 580
    iget-object v0, v0, Lskb;->g:Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;

    .line 581
    .line 582
    aget-object v1, p2, v6

    .line 583
    .line 584
    check-cast v1, Lzdi;

    .line 585
    .line 586
    iget-boolean v0, v0, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->c:Z

    .line 587
    .line 588
    if-nez v0, :cond_14

    .line 589
    .line 590
    sget-object v0, Ljava/util/Locale;->JAPAN:Ljava/util/Locale;

    .line 591
    .line 592
    invoke-static {v0}, Lskw;->e(Ljava/util/Locale;)Lskw;

    .line 593
    .line 594
    .line 595
    move-result-object v0

    .line 596
    invoke-static {}, Lphf;->d()Lskw;

    .line 597
    .line 598
    .line 599
    move-result-object v2

    .line 600
    invoke-virtual {v0, v2}, Lskw;->equals(Ljava/lang/Object;)Z

    .line 601
    .line 602
    .line 603
    move-result v0

    .line 604
    if-nez v0, :cond_14

    .line 605
    .line 606
    invoke-virtual {v1}, Laavp;->j()[B

    .line 607
    .line 608
    .line 609
    move-result-object v0

    .line 610
    invoke-static {v0}, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->nativeUpdateKeyboardLayout([B)V

    .line 611
    .line 612
    .line 613
    goto/16 :goto_1

    .line 614
    .line 615
    :cond_10
    sget-object v2, Lsbl;->f:Lsbl;

    .line 616
    .line 617
    if-ne v2, v1, :cond_12

    .line 618
    .line 619
    iget-object v0, v0, Lskb;->g:Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;

    .line 620
    .line 621
    aget-object v1, p2, v6

    .line 622
    .line 623
    check-cast v1, Lzii;

    .line 624
    .line 625
    iget-boolean v2, v0, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->c:Z

    .line 626
    .line 627
    if-nez v2, :cond_14

    .line 628
    .line 629
    iget-object v0, v0, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->f:Laawz;

    .line 630
    .line 631
    iget-object v2, v0, Laawz;->b:Laaxe;

    .line 632
    .line 633
    check-cast v2, Lzkd;

    .line 634
    .line 635
    iget-object v2, v2, Lzkd;->c:Lzii;

    .line 636
    .line 637
    if-nez v2, :cond_11

    .line 638
    .line 639
    sget-object v2, Lzii;->a:Lzii;

    .line 640
    .line 641
    :cond_11
    invoke-static {v2, v1}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 642
    .line 643
    .line 644
    move-result v2

    .line 645
    if-nez v2, :cond_14

    .line 646
    .line 647
    invoke-virtual {v0}, Laawz;->O()V

    .line 648
    .line 649
    .line 650
    iget-object v2, v0, Laawz;->b:Laaxe;

    .line 651
    .line 652
    check-cast v2, Lzkd;

    .line 653
    .line 654
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 655
    .line 656
    .line 657
    iput-object v1, v2, Lzkd;->c:Lzii;

    .line 658
    .line 659
    iget v1, v2, Lzkd;->b:I

    .line 660
    .line 661
    or-int/2addr v1, v5

    .line 662
    iput v1, v2, Lzkd;->b:I

    .line 663
    .line 664
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 665
    .line 666
    .line 667
    move-result-object v0

    .line 668
    check-cast v0, Lzkd;

    .line 669
    .line 670
    invoke-virtual {v0}, Laavp;->j()[B

    .line 671
    .line 672
    .line 673
    move-result-object v0

    .line 674
    invoke-static {v0}, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->nativeUpdateUnifiedParams([B)V

    .line 675
    .line 676
    .line 677
    goto :goto_1

    .line 678
    :cond_12
    sget-object v2, Lsbl;->a:Lsbl;

    .line 679
    .line 680
    if-ne v2, v1, :cond_1d

    .line 681
    .line 682
    iget-object v0, v0, Lskb;->g:Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;

    .line 683
    .line 684
    aget-object v1, p2, v6

    .line 685
    .line 686
    check-cast v1, Lzli;

    .line 687
    .line 688
    iget-object v2, v0, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->g:Laawz;

    .line 689
    .line 690
    iget-object v7, v2, Laawz;->b:Laaxe;

    .line 691
    .line 692
    check-cast v7, Lzcn;

    .line 693
    .line 694
    iget v8, v7, Lzcn;->b:I

    .line 695
    .line 696
    and-int/2addr v8, v5

    .line 697
    const-string v10, "processEndSession"

    .line 698
    .line 699
    if-eqz v8, :cond_1c

    .line 700
    .line 701
    iget-wide v12, v1, Lzli;->c:J

    .line 702
    .line 703
    iget-wide v7, v7, Lzcn;->c:J

    .line 704
    .line 705
    cmp-long v7, v12, v7

    .line 706
    .line 707
    if-nez v7, :cond_1c

    .line 708
    .line 709
    iget-object v7, v0, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->d:Lqhy;

    .line 710
    .line 711
    if-eqz v7, :cond_13

    .line 712
    .line 713
    sget-object v8, Lsjo;->c:Lsjo;

    .line 714
    .line 715
    iget-boolean v12, v0, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->c:Z

    .line 716
    .line 717
    invoke-static {v12}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 718
    .line 719
    .line 720
    move-result-object v12

    .line 721
    new-array v13, v5, [Ljava/lang/Object;

    .line 722
    .line 723
    aput-object v12, v13, v6

    .line 724
    .line 725
    invoke-interface {v7, v8, v13}, Lqhy;->k(Lqic;[Ljava/lang/Object;)V

    .line 726
    .line 727
    .line 728
    :cond_13
    iget-boolean v7, v0, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->c:Z

    .line 729
    .line 730
    if-eqz v7, :cond_15

    .line 731
    .line 732
    iget-wide v1, v1, Lzli;->c:J

    .line 733
    .line 734
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->m()V

    .line 735
    .line 736
    .line 737
    :cond_14
    :goto_1
    move v15, v5

    .line 738
    goto/16 :goto_5

    .line 739
    .line 740
    :cond_15
    iget-wide v7, v1, Lzli;->c:J

    .line 741
    .line 742
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    .line 743
    .line 744
    .line 745
    move-result-object v2

    .line 746
    check-cast v2, Lzcn;

    .line 747
    .line 748
    invoke-virtual {v2}, Laavp;->j()[B

    .line 749
    .line 750
    .line 751
    move-result-object v7

    .line 752
    iget-object v2, v2, Lzcn;->d:Laaxu;

    .line 753
    .line 754
    invoke-interface {v2}, Laaxu;->size()I

    .line 755
    .line 756
    .line 757
    move-result v2

    .line 758
    array-length v8, v7

    .line 759
    invoke-static {}, Lpgm;->a()Lpfx;

    .line 760
    .line 761
    .line 762
    move-result-object v12

    .line 763
    if-eqz v12, :cond_16

    .line 764
    .line 765
    invoke-virtual {v12}, Lpfx;->f()I

    .line 766
    .line 767
    .line 768
    move-result v12

    .line 769
    goto :goto_2

    .line 770
    :cond_16
    move v12, v6

    .line 771
    :goto_2
    int-to-long v13, v8

    .line 772
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 773
    .line 774
    .line 775
    move-result-object v2

    .line 776
    invoke-static {v12}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 777
    .line 778
    .line 779
    move-result-object v8

    .line 780
    invoke-static {v13, v14}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 781
    .line 782
    .line 783
    move-result-object v12

    .line 784
    iget-object v13, v0, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->d:Lqhy;

    .line 785
    .line 786
    if-eqz v13, :cond_17

    .line 787
    .line 788
    sget-object v13, Lska;->f:Lomh;

    .line 789
    .line 790
    invoke-interface {v13}, Lomh;->g()Ljava/lang/Object;

    .line 791
    .line 792
    .line 793
    move-result-object v13

    .line 794
    check-cast v13, Ljava/lang/Boolean;

    .line 795
    .line 796
    invoke-virtual {v13}, Ljava/lang/Boolean;->booleanValue()Z

    .line 797
    .line 798
    .line 799
    move-result v13

    .line 800
    if-eqz v13, :cond_17

    .line 801
    .line 802
    iget-object v13, v0, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->d:Lqhy;

    .line 803
    .line 804
    sget-object v14, Lsjo;->b:Lsjo;

    .line 805
    .line 806
    move v15, v5

    .line 807
    move/from16 v16, v6

    .line 808
    .line 809
    iget-wide v5, v0, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->b:J

    .line 810
    .line 811
    invoke-static {v5, v6}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 812
    .line 813
    .line 814
    move-result-object v5

    .line 815
    new-array v6, v11, [Ljava/lang/Object;

    .line 816
    .line 817
    aput-object v2, v6, v16

    .line 818
    .line 819
    aput-object v8, v6, v15

    .line 820
    .line 821
    aput-object v5, v6, v9

    .line 822
    .line 823
    const/4 v2, 0x3

    .line 824
    aput-object v12, v6, v2

    .line 825
    .line 826
    invoke-interface {v13, v14, v6}, Lqhy;->k(Lqic;[Ljava/lang/Object;)V

    .line 827
    .line 828
    .line 829
    goto :goto_3

    .line 830
    :cond_17
    move v15, v5

    .line 831
    :goto_3
    iget-object v2, v0, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->h:Lnrp;

    .line 832
    .line 833
    if-eqz v2, :cond_1b

    .line 834
    .line 835
    sget-object v2, Lzli;->a:Lzli;

    .line 836
    .line 837
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 838
    .line 839
    .line 840
    move-result-object v2

    .line 841
    iget-wide v3, v1, Lzli;->c:J

    .line 842
    .line 843
    invoke-virtual {v2}, Laawz;->O()V

    .line 844
    .line 845
    .line 846
    iget-object v5, v2, Laawz;->b:Laaxe;

    .line 847
    .line 848
    check-cast v5, Lzli;

    .line 849
    .line 850
    iget v6, v5, Lzli;->b:I

    .line 851
    .line 852
    or-int/2addr v6, v15

    .line 853
    iput v6, v5, Lzli;->b:I

    .line 854
    .line 855
    iput-wide v3, v5, Lzli;->c:J

    .line 856
    .line 857
    iget v3, v1, Lzli;->b:I

    .line 858
    .line 859
    and-int/lit16 v3, v3, 0x200

    .line 860
    .line 861
    if-eqz v3, :cond_18

    .line 862
    .line 863
    iget-object v3, v1, Lzli;->l:Ljava/lang/String;

    .line 864
    .line 865
    invoke-virtual {v3}, Ljava/lang/String;->isEmpty()Z

    .line 866
    .line 867
    .line 868
    move-result v3

    .line 869
    if-nez v3, :cond_18

    .line 870
    .line 871
    iget-object v3, v1, Lzli;->l:Ljava/lang/String;

    .line 872
    .line 873
    invoke-virtual {v2}, Laawz;->O()V

    .line 874
    .line 875
    .line 876
    iget-object v4, v2, Laawz;->b:Laaxe;

    .line 877
    .line 878
    check-cast v4, Lzli;

    .line 879
    .line 880
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 881
    .line 882
    .line 883
    iget v5, v4, Lzli;->b:I

    .line 884
    .line 885
    or-int/lit16 v5, v5, 0x200

    .line 886
    .line 887
    iput v5, v4, Lzli;->b:I

    .line 888
    .line 889
    iput-object v3, v4, Lzli;->l:Ljava/lang/String;

    .line 890
    .line 891
    :cond_18
    iget v3, v1, Lzli;->b:I

    .line 892
    .line 893
    const/high16 v4, 0x10000

    .line 894
    .line 895
    and-int/2addr v3, v4

    .line 896
    if-eqz v3, :cond_19

    .line 897
    .line 898
    iget-object v3, v1, Lzli;->w:Ljava/lang/String;

    .line 899
    .line 900
    invoke-virtual {v3}, Ljava/lang/String;->isEmpty()Z

    .line 901
    .line 902
    .line 903
    move-result v3

    .line 904
    if-nez v3, :cond_19

    .line 905
    .line 906
    iget-object v3, v1, Lzli;->w:Ljava/lang/String;

    .line 907
    .line 908
    invoke-virtual {v2}, Laawz;->O()V

    .line 909
    .line 910
    .line 911
    iget-object v5, v2, Laawz;->b:Laaxe;

    .line 912
    .line 913
    check-cast v5, Lzli;

    .line 914
    .line 915
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 916
    .line 917
    .line 918
    iget v6, v5, Lzli;->b:I

    .line 919
    .line 920
    or-int/2addr v6, v4

    .line 921
    iput v6, v5, Lzli;->b:I

    .line 922
    .line 923
    iput-object v3, v5, Lzli;->w:Ljava/lang/String;

    .line 924
    .line 925
    :cond_19
    iget v3, v1, Lzli;->b:I

    .line 926
    .line 927
    and-int/lit16 v3, v3, 0x400

    .line 928
    .line 929
    if-eqz v3, :cond_1a

    .line 930
    .line 931
    iget-object v3, v1, Lzli;->m:Ljava/lang/String;

    .line 932
    .line 933
    invoke-virtual {v3}, Ljava/lang/String;->isEmpty()Z

    .line 934
    .line 935
    .line 936
    move-result v3

    .line 937
    if-nez v3, :cond_1a

    .line 938
    .line 939
    iget-object v3, v1, Lzli;->m:Ljava/lang/String;

    .line 940
    .line 941
    invoke-virtual {v2}, Laawz;->O()V

    .line 942
    .line 943
    .line 944
    iget-object v4, v2, Laawz;->b:Laaxe;

    .line 945
    .line 946
    check-cast v4, Lzli;

    .line 947
    .line 948
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 949
    .line 950
    .line 951
    iget v5, v4, Lzli;->b:I

    .line 952
    .line 953
    or-int/lit16 v5, v5, 0x400

    .line 954
    .line 955
    iput v5, v4, Lzli;->b:I

    .line 956
    .line 957
    iput-object v3, v4, Lzli;->m:Ljava/lang/String;

    .line 958
    .line 959
    :cond_1a
    iget-object v1, v1, Lzli;->p:Laaxu;

    .line 960
    .line 961
    invoke-virtual {v2}, Laawz;->O()V

    .line 962
    .line 963
    .line 964
    iget-object v3, v2, Laawz;->b:Laaxe;

    .line 965
    .line 966
    check-cast v3, Lzli;

    .line 967
    .line 968
    invoke-virtual {v3}, Lzli;->b()V

    .line 969
    .line 970
    .line 971
    iget-object v3, v3, Lzli;->p:Laaxu;

    .line 972
    .line 973
    invoke-static {v1, v3}, Laavo;->C(Ljava/lang/Iterable;Ljava/util/List;)V

    .line 974
    .line 975
    .line 976
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    .line 977
    .line 978
    .line 979
    move-result-object v1

    .line 980
    check-cast v1, Lzli;

    .line 981
    .line 982
    invoke-virtual {v1}, Laavp;->j()[B

    .line 983
    .line 984
    .line 985
    move-result-object v1

    .line 986
    invoke-static {v1}, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->nativeUpdateSession([B)V

    .line 987
    .line 988
    .line 989
    invoke-static {v7}, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->nativeProcessRequest([B)V

    .line 990
    .line 991
    .line 992
    goto :goto_4

    .line 993
    :cond_1b
    sget-object v1, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->a:Lxhg;

    .line 994
    .line 995
    invoke-virtual {v1}, Lxgw;->c()Lxhu;

    .line 996
    .line 997
    .line 998
    move-result-object v1

    .line 999
    check-cast v1, Lxhd;

    .line 1000
    .line 1001
    const/16 v2, 0x1eb

    .line 1002
    .line 1003
    invoke-interface {v1, v4, v10, v2, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1004
    .line 1005
    .line 1006
    move-result-object v1

    .line 1007
    check-cast v1, Lxhd;

    .line 1008
    .line 1009
    const-string v2, "can\'t find nativeDelegate."

    .line 1010
    .line 1011
    invoke-interface {v1, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 1012
    .line 1013
    .line 1014
    :goto_4
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->m()V

    .line 1015
    .line 1016
    .line 1017
    goto :goto_5

    .line 1018
    :cond_1c
    move v15, v5

    .line 1019
    sget-object v5, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->a:Lxhg;

    .line 1020
    .line 1021
    invoke-virtual {v5}, Lxgw;->d()Lxhu;

    .line 1022
    .line 1023
    .line 1024
    move-result-object v5

    .line 1025
    check-cast v5, Lxhd;

    .line 1026
    .line 1027
    const/16 v6, 0x1b0

    .line 1028
    .line 1029
    invoke-interface {v5, v4, v10, v6, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1030
    .line 1031
    .line 1032
    move-result-object v3

    .line 1033
    check-cast v3, Lxhd;

    .line 1034
    .line 1035
    iget-wide v5, v1, Lzli;->c:J

    .line 1036
    .line 1037
    iget-object v1, v2, Laawz;->b:Laaxe;

    .line 1038
    .line 1039
    check-cast v1, Lzcn;

    .line 1040
    .line 1041
    iget-wide v7, v1, Lzcn;->c:J

    .line 1042
    .line 1043
    const-string v4, "Invalid session id, ignore this session. %s, %s"

    .line 1044
    .line 1045
    invoke-interface/range {v3 .. v8}, Lxhd;->D(Ljava/lang/String;JJ)V

    .line 1046
    .line 1047
    .line 1048
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->m()V

    .line 1049
    .line 1050
    .line 1051
    :goto_5
    move v5, v15

    .line 1052
    goto :goto_6

    .line 1053
    :cond_1d
    move/from16 v16, v6

    .line 1054
    .line 1055
    sget-object v0, Lskb;->f:Lxhg;

    .line 1056
    .line 1057
    sget-object v2, Lood;->a:Lood;

    .line 1058
    .line 1059
    invoke-virtual {v0, v2}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 1060
    .line 1061
    .line 1062
    move-result-object v0

    .line 1063
    const/16 v2, 0x44

    .line 1064
    .line 1065
    invoke-interface {v0, v8, v7, v2, v10}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1066
    .line 1067
    .line 1068
    move-result-object v0

    .line 1069
    check-cast v0, Lxhd;

    .line 1070
    .line 1071
    const-string v2, "unhandled metricsType: %s"

    .line 1072
    .line 1073
    invoke-interface {v0, v2, v1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 1074
    .line 1075
    .line 1076
    move/from16 v5, v16

    .line 1077
    .line 1078
    :goto_6
    return v5
.end method
