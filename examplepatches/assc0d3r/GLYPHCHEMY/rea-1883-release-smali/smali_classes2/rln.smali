.class public final Lrln;
.super Lqhj;
.source "PG"


# static fields
.field public static final a:[Lqic;

.field private static final f:Lxhg;


# instance fields
.field private final g:Lrlm;


# direct methods
.method static constructor <clinit>()V
    .locals 3

    .line 1
    const/16 v0, 0x10

    .line 2
    .line 3
    new-array v0, v0, [Lqic;

    .line 4
    .line 5
    const/4 v1, 0x0

    .line 6
    sget-object v2, Lmsp;->a:Lmsp;

    .line 7
    .line 8
    aput-object v2, v0, v1

    .line 9
    .line 10
    const/4 v1, 0x1

    .line 11
    sget-object v2, Lojk;->b:Lojk;

    .line 12
    .line 13
    aput-object v2, v0, v1

    .line 14
    .line 15
    const/4 v1, 0x2

    .line 16
    sget-object v2, Lpjs;->h:Lpjs;

    .line 17
    .line 18
    aput-object v2, v0, v1

    .line 19
    .line 20
    const/4 v1, 0x3

    .line 21
    sget-object v2, Lpjs;->g:Lpjs;

    .line 22
    .line 23
    aput-object v2, v0, v1

    .line 24
    .line 25
    const/4 v1, 0x4

    .line 26
    sget-object v2, Lpjs;->f:Lpjs;

    .line 27
    .line 28
    aput-object v2, v0, v1

    .line 29
    .line 30
    const/4 v1, 0x5

    .line 31
    sget-object v2, Lpjs;->d:Lpjs;

    .line 32
    .line 33
    aput-object v2, v0, v1

    .line 34
    .line 35
    const/4 v1, 0x6

    .line 36
    sget-object v2, Lpyu;->a:Lpyu;

    .line 37
    .line 38
    aput-object v2, v0, v1

    .line 39
    .line 40
    const/4 v1, 0x7

    .line 41
    sget-object v2, Lrlj;->j:Lrlj;

    .line 42
    .line 43
    aput-object v2, v0, v1

    .line 44
    .line 45
    const/16 v1, 0x8

    .line 46
    .line 47
    sget-object v2, Lrlj;->e:Lrlj;

    .line 48
    .line 49
    aput-object v2, v0, v1

    .line 50
    .line 51
    const/16 v1, 0x9

    .line 52
    .line 53
    sget-object v2, Lrlj;->f:Lrlj;

    .line 54
    .line 55
    aput-object v2, v0, v1

    .line 56
    .line 57
    const/16 v1, 0xa

    .line 58
    .line 59
    sget-object v2, Lrlj;->d:Lrlj;

    .line 60
    .line 61
    aput-object v2, v0, v1

    .line 62
    .line 63
    const/16 v1, 0xb

    .line 64
    .line 65
    sget-object v2, Lrlj;->c:Lrlj;

    .line 66
    .line 67
    aput-object v2, v0, v1

    .line 68
    .line 69
    const/16 v1, 0xc

    .line 70
    .line 71
    sget-object v2, Lrlj;->a:Lrlj;

    .line 72
    .line 73
    aput-object v2, v0, v1

    .line 74
    .line 75
    const/16 v1, 0xd

    .line 76
    .line 77
    sget-object v2, Lrlj;->h:Lrlj;

    .line 78
    .line 79
    aput-object v2, v0, v1

    .line 80
    .line 81
    const/16 v1, 0xe

    .line 82
    .line 83
    sget-object v2, Lrlj;->i:Lrlj;

    .line 84
    .line 85
    aput-object v2, v0, v1

    .line 86
    .line 87
    const/16 v1, 0xf

    .line 88
    .line 89
    sget-object v2, Lrlj;->g:Lrlj;

    .line 90
    .line 91
    aput-object v2, v0, v1

    .line 92
    .line 93
    sput-object v0, Lrln;->a:[Lqic;

    .line 94
    .line 95
    const-string v0, "com/google/android/libraries/inputmethod/stylus/metricsprocessor/StylusMetricsProcessorHelper"

    .line 96
    .line 97
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 98
    .line 99
    .line 100
    move-result-object v0

    .line 101
    sput-object v0, Lrln;->f:Lxhg;

    .line 102
    .line 103
    return-void
.end method

.method public constructor <init>(Lrlm;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Lqhj;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lrln;->g:Lrlm;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a()[Lqic;
    .locals 0

    .line 1
    sget-object p0, Lrln;->a:[Lqic;

    .line 2
    .line 3
    return-object p0
.end method

.method protected final b(Lqic;[Ljava/lang/Object;)Z
    .locals 20

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    sget-object v2, Lmsp;->a:Lmsp;

    .line 6
    .line 7
    const/4 v3, 0x1

    .line 8
    const/4 v4, 0x0

    .line 9
    if-ne v2, v1, :cond_0

    .line 10
    .line 11
    iget-object v0, v0, Lrln;->g:Lrlm;

    .line 12
    .line 13
    aget-object v1, p2, v4

    .line 14
    .line 15
    check-cast v1, Lmsa;

    .line 16
    .line 17
    sget-object v2, Lmsa;->a:Lmsa;

    .line 18
    .line 19
    if-eq v1, v2, :cond_3c

    .line 20
    .line 21
    invoke-virtual {v0}, Lrlm;->d()V

    .line 22
    .line 23
    .line 24
    return v3

    .line 25
    :cond_0
    sget-object v2, Lojk;->b:Lojk;

    .line 26
    .line 27
    if-ne v2, v1, :cond_2

    .line 28
    .line 29
    iget-object v0, v0, Lrln;->g:Lrlm;

    .line 30
    .line 31
    aget-object v1, p2, v4

    .line 32
    .line 33
    check-cast v1, Lojj;

    .line 34
    .line 35
    if-eqz v1, :cond_3c

    .line 36
    .line 37
    iget-object v1, v1, Lojj;->b:[Lqey;

    .line 38
    .line 39
    if-eqz v1, :cond_3c

    .line 40
    .line 41
    array-length v2, v1

    .line 42
    if-eqz v2, :cond_3c

    .line 43
    .line 44
    aget-object v1, v1, v4

    .line 45
    .line 46
    if-eqz v1, :cond_3c

    .line 47
    .line 48
    iget v1, v1, Lqey;->c:I

    .line 49
    .line 50
    const/16 v2, -0x2747

    .line 51
    .line 52
    if-ne v1, v2, :cond_1

    .line 53
    .line 54
    invoke-static {}, Lrll;->a()Lrlk;

    .line 55
    .line 56
    .line 57
    move-result-object v1

    .line 58
    invoke-virtual {v1, v3}, Lrlk;->b(Z)V

    .line 59
    .line 60
    .line 61
    invoke-virtual {v1}, Lrlk;->a()Lrll;

    .line 62
    .line 63
    .line 64
    move-result-object v1

    .line 65
    invoke-virtual {v0, v1}, Lrlm;->c(Lrll;)V

    .line 66
    .line 67
    .line 68
    iput-boolean v4, v0, Lrlm;->c:Z

    .line 69
    .line 70
    return v3

    .line 71
    :cond_1
    const/16 v2, 0x3e

    .line 72
    .line 73
    if-ne v1, v2, :cond_3c

    .line 74
    .line 75
    invoke-static {}, Lrll;->a()Lrlk;

    .line 76
    .line 77
    .line 78
    move-result-object v1

    .line 79
    invoke-virtual {v1, v3}, Lrlk;->d(Z)V

    .line 80
    .line 81
    .line 82
    invoke-virtual {v1}, Lrlk;->a()Lrll;

    .line 83
    .line 84
    .line 85
    move-result-object v1

    .line 86
    invoke-virtual {v0, v1}, Lrlm;->c(Lrll;)V

    .line 87
    .line 88
    .line 89
    iput-boolean v4, v0, Lrlm;->c:Z

    .line 90
    .line 91
    return v3

    .line 92
    :cond_2
    sget-object v2, Lpjs;->h:Lpjs;

    .line 93
    .line 94
    const-string v5, "the 0th argument is null!"

    .line 95
    .line 96
    const-string v6, "doProcessMetrics"

    .line 97
    .line 98
    const-string v7, "com/google/android/libraries/inputmethod/stylus/metricsprocessor/StylusMetricsProcessorHelper"

    .line 99
    .line 100
    const-string v8, "StylusMetricsProcessorHelper.java"

    .line 101
    .line 102
    if-ne v2, v1, :cond_4

    .line 103
    .line 104
    aget-object v1, p2, v4

    .line 105
    .line 106
    if-nez v1, :cond_3

    .line 107
    .line 108
    sget-object v0, Lrln;->f:Lxhg;

    .line 109
    .line 110
    sget-object v1, Lood;->a:Lood;

    .line 111
    .line 112
    invoke-virtual {v0, v1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 113
    .line 114
    .line 115
    move-result-object v0

    .line 116
    const/16 v1, 0x2c

    .line 117
    .line 118
    invoke-interface {v0, v7, v6, v1, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 119
    .line 120
    .line 121
    move-result-object v0

    .line 122
    check-cast v0, Lxhd;

    .line 123
    .line 124
    invoke-interface {v0, v5}, Lxhd;->t(Ljava/lang/String;)V

    .line 125
    .line 126
    .line 127
    goto/16 :goto_4

    .line 128
    .line 129
    :cond_3
    iget-object v0, v0, Lrln;->g:Lrlm;

    .line 130
    .line 131
    check-cast v1, Ljava/lang/Boolean;

    .line 132
    .line 133
    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 134
    .line 135
    .line 136
    move-result v1

    .line 137
    if-eqz v1, :cond_3c

    .line 138
    .line 139
    invoke-virtual {v0}, Lrlm;->d()V

    .line 140
    .line 141
    .line 142
    return v3

    .line 143
    :cond_4
    sget-object v2, Lpjs;->g:Lpjs;

    .line 144
    .line 145
    const/4 v9, 0x0

    .line 146
    const-string v10, "the 1th argument is null!"

    .line 147
    .line 148
    const-wide/16 v11, 0x0

    .line 149
    .line 150
    const-string v13, "the 2th argument is null!"

    .line 151
    .line 152
    const/4 v14, 0x2

    .line 153
    if-ne v2, v1, :cond_8

    .line 154
    .line 155
    aget-object v1, p2, v4

    .line 156
    .line 157
    if-nez v1, :cond_5

    .line 158
    .line 159
    sget-object v0, Lrln;->f:Lxhg;

    .line 160
    .line 161
    sget-object v1, Lood;->a:Lood;

    .line 162
    .line 163
    invoke-virtual {v0, v1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 164
    .line 165
    .line 166
    move-result-object v0

    .line 167
    const/16 v1, 0x33

    .line 168
    .line 169
    invoke-interface {v0, v7, v6, v1, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 170
    .line 171
    .line 172
    move-result-object v0

    .line 173
    check-cast v0, Lxhd;

    .line 174
    .line 175
    invoke-interface {v0, v5}, Lxhd;->t(Ljava/lang/String;)V

    .line 176
    .line 177
    .line 178
    goto/16 :goto_4

    .line 179
    .line 180
    :cond_5
    aget-object v2, p2, v3

    .line 181
    .line 182
    if-nez v2, :cond_6

    .line 183
    .line 184
    sget-object v0, Lrln;->f:Lxhg;

    .line 185
    .line 186
    sget-object v1, Lood;->a:Lood;

    .line 187
    .line 188
    invoke-virtual {v0, v1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 189
    .line 190
    .line 191
    move-result-object v0

    .line 192
    const/16 v1, 0x37

    .line 193
    .line 194
    invoke-interface {v0, v7, v6, v1, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 195
    .line 196
    .line 197
    move-result-object v0

    .line 198
    check-cast v0, Lxhd;

    .line 199
    .line 200
    invoke-interface {v0, v10}, Lxhd;->t(Ljava/lang/String;)V

    .line 201
    .line 202
    .line 203
    goto/16 :goto_4

    .line 204
    .line 205
    :cond_6
    aget-object v2, p2, v14

    .line 206
    .line 207
    if-nez v2, :cond_7

    .line 208
    .line 209
    sget-object v0, Lrln;->f:Lxhg;

    .line 210
    .line 211
    sget-object v1, Lood;->a:Lood;

    .line 212
    .line 213
    invoke-virtual {v0, v1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 214
    .line 215
    .line 216
    move-result-object v0

    .line 217
    const/16 v1, 0x3b

    .line 218
    .line 219
    invoke-interface {v0, v7, v6, v1, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 220
    .line 221
    .line 222
    move-result-object v0

    .line 223
    check-cast v0, Lxhd;

    .line 224
    .line 225
    invoke-interface {v0, v13}, Lxhd;->t(Ljava/lang/String;)V

    .line 226
    .line 227
    .line 228
    goto/16 :goto_4

    .line 229
    .line 230
    :cond_7
    iget-object v0, v0, Lrln;->g:Lrlm;

    .line 231
    .line 232
    check-cast v1, Ljava/lang/Boolean;

    .line 233
    .line 234
    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 235
    .line 236
    .line 237
    move-result v1

    .line 238
    aget-object v2, p2, v3

    .line 239
    .line 240
    check-cast v2, Ljava/lang/Number;

    .line 241
    .line 242
    invoke-virtual {v2}, Ljava/lang/Number;->longValue()J

    .line 243
    .line 244
    .line 245
    aget-object v2, p2, v14

    .line 246
    .line 247
    check-cast v2, Ljava/lang/Number;

    .line 248
    .line 249
    invoke-virtual {v2}, Ljava/lang/Number;->longValue()J

    .line 250
    .line 251
    .line 252
    if-eqz v1, :cond_3c

    .line 253
    .line 254
    iput-wide v11, v0, Lrlm;->f:J

    .line 255
    .line 256
    iput-object v9, v0, Lrlm;->g:Ljava/lang/String;

    .line 257
    .line 258
    iput v4, v0, Lrlm;->i:I

    .line 259
    .line 260
    return v3

    .line 261
    :cond_8
    sget-object v2, Lpjs;->f:Lpjs;

    .line 262
    .line 263
    if-ne v2, v1, :cond_9

    .line 264
    .line 265
    iget-object v0, v0, Lrln;->g:Lrlm;

    .line 266
    .line 267
    aget-object v1, p2, v4

    .line 268
    .line 269
    check-cast v1, Lxtk;

    .line 270
    .line 271
    invoke-virtual {v0}, Lrlm;->j()V

    .line 272
    .line 273
    .line 274
    iput-boolean v4, v0, Lrlm;->c:Z

    .line 275
    .line 276
    iput-wide v11, v0, Lrlm;->j:J

    .line 277
    .line 278
    return v3

    .line 279
    :cond_9
    sget-object v2, Lpjs;->d:Lpjs;

    .line 280
    .line 281
    const-string v15, "the 4th argument is null!"

    .line 282
    .line 283
    move-wide/from16 v16, v11

    .line 284
    .line 285
    const-string v11, "the 3th argument is null!"

    .line 286
    .line 287
    const/4 v12, 0x3

    .line 288
    move/from16 v18, v14

    .line 289
    .line 290
    const/4 v14, 0x4

    .line 291
    if-ne v2, v1, :cond_e

    .line 292
    .line 293
    aget-object v1, p2, v3

    .line 294
    .line 295
    if-nez v1, :cond_a

    .line 296
    .line 297
    sget-object v0, Lrln;->f:Lxhg;

    .line 298
    .line 299
    sget-object v1, Lood;->a:Lood;

    .line 300
    .line 301
    invoke-virtual {v0, v1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 302
    .line 303
    .line 304
    move-result-object v0

    .line 305
    const/16 v1, 0x45

    .line 306
    .line 307
    invoke-interface {v0, v7, v6, v1, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 308
    .line 309
    .line 310
    move-result-object v0

    .line 311
    check-cast v0, Lxhd;

    .line 312
    .line 313
    invoke-interface {v0, v10}, Lxhd;->t(Ljava/lang/String;)V

    .line 314
    .line 315
    .line 316
    goto/16 :goto_4

    .line 317
    .line 318
    :cond_a
    aget-object v2, p2, v18

    .line 319
    .line 320
    if-nez v2, :cond_b

    .line 321
    .line 322
    sget-object v0, Lrln;->f:Lxhg;

    .line 323
    .line 324
    sget-object v1, Lood;->a:Lood;

    .line 325
    .line 326
    invoke-virtual {v0, v1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 327
    .line 328
    .line 329
    move-result-object v0

    .line 330
    const/16 v1, 0x49

    .line 331
    .line 332
    invoke-interface {v0, v7, v6, v1, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 333
    .line 334
    .line 335
    move-result-object v0

    .line 336
    check-cast v0, Lxhd;

    .line 337
    .line 338
    invoke-interface {v0, v13}, Lxhd;->t(Ljava/lang/String;)V

    .line 339
    .line 340
    .line 341
    goto/16 :goto_4

    .line 342
    .line 343
    :cond_b
    aget-object v2, p2, v12

    .line 344
    .line 345
    if-nez v2, :cond_c

    .line 346
    .line 347
    sget-object v0, Lrln;->f:Lxhg;

    .line 348
    .line 349
    sget-object v1, Lood;->a:Lood;

    .line 350
    .line 351
    invoke-virtual {v0, v1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 352
    .line 353
    .line 354
    move-result-object v0

    .line 355
    const/16 v1, 0x4d

    .line 356
    .line 357
    invoke-interface {v0, v7, v6, v1, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 358
    .line 359
    .line 360
    move-result-object v0

    .line 361
    check-cast v0, Lxhd;

    .line 362
    .line 363
    invoke-interface {v0, v11}, Lxhd;->t(Ljava/lang/String;)V

    .line 364
    .line 365
    .line 366
    goto/16 :goto_4

    .line 367
    .line 368
    :cond_c
    aget-object v2, p2, v14

    .line 369
    .line 370
    if-nez v2, :cond_d

    .line 371
    .line 372
    sget-object v0, Lrln;->f:Lxhg;

    .line 373
    .line 374
    sget-object v1, Lood;->a:Lood;

    .line 375
    .line 376
    invoke-virtual {v0, v1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 377
    .line 378
    .line 379
    move-result-object v0

    .line 380
    const/16 v1, 0x51

    .line 381
    .line 382
    invoke-interface {v0, v7, v6, v1, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 383
    .line 384
    .line 385
    move-result-object v0

    .line 386
    check-cast v0, Lxhd;

    .line 387
    .line 388
    invoke-interface {v0, v15}, Lxhd;->t(Ljava/lang/String;)V

    .line 389
    .line 390
    .line 391
    goto/16 :goto_4

    .line 392
    .line 393
    :cond_d
    iget-object v0, v0, Lrln;->g:Lrlm;

    .line 394
    .line 395
    aget-object v2, p2, v4

    .line 396
    .line 397
    check-cast v2, Landroid/view/inputmethod/EditorInfo;

    .line 398
    .line 399
    check-cast v1, Ljava/lang/Number;

    .line 400
    .line 401
    invoke-virtual {v1}, Ljava/lang/Number;->intValue()I

    .line 402
    .line 403
    .line 404
    aget-object v1, p2, v18

    .line 405
    .line 406
    check-cast v1, Ljava/lang/Boolean;

    .line 407
    .line 408
    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 409
    .line 410
    .line 411
    aget-object v1, p2, v12

    .line 412
    .line 413
    check-cast v1, Ljava/lang/Boolean;

    .line 414
    .line 415
    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 416
    .line 417
    .line 418
    aget-object v1, p2, v14

    .line 419
    .line 420
    check-cast v1, Ljava/lang/Boolean;

    .line 421
    .line 422
    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 423
    .line 424
    .line 425
    invoke-virtual {v0}, Lrlm;->j()V

    .line 426
    .line 427
    .line 428
    iput-boolean v4, v0, Lrlm;->c:Z

    .line 429
    .line 430
    return v3

    .line 431
    :cond_e
    sget-object v2, Lpyu;->a:Lpyu;

    .line 432
    .line 433
    move/from16 v19, v14

    .line 434
    .line 435
    const/4 v14, 0x5

    .line 436
    if-ne v2, v1, :cond_11

    .line 437
    .line 438
    aget-object v1, p2, v4

    .line 439
    .line 440
    if-nez v1, :cond_f

    .line 441
    .line 442
    sget-object v0, Lrln;->f:Lxhg;

    .line 443
    .line 444
    sget-object v1, Lood;->a:Lood;

    .line 445
    .line 446
    invoke-virtual {v0, v1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 447
    .line 448
    .line 449
    move-result-object v0

    .line 450
    const/16 v1, 0x58

    .line 451
    .line 452
    invoke-interface {v0, v7, v6, v1, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 453
    .line 454
    .line 455
    move-result-object v0

    .line 456
    check-cast v0, Lxhd;

    .line 457
    .line 458
    invoke-interface {v0, v5}, Lxhd;->t(Ljava/lang/String;)V

    .line 459
    .line 460
    .line 461
    goto/16 :goto_4

    .line 462
    .line 463
    :cond_f
    iget-object v0, v0, Lrln;->g:Lrlm;

    .line 464
    .line 465
    check-cast v1, Ljava/lang/Number;

    .line 466
    .line 467
    invoke-virtual {v1}, Ljava/lang/Number;->intValue()I

    .line 468
    .line 469
    .line 470
    move-result v1

    .line 471
    if-ne v1, v14, :cond_3c

    .line 472
    .line 473
    iget-boolean v1, v0, Lrlm;->c:Z

    .line 474
    .line 475
    if-eqz v1, :cond_10

    .line 476
    .line 477
    iput-boolean v4, v0, Lrlm;->c:Z

    .line 478
    .line 479
    return v3

    .line 480
    :cond_10
    invoke-static {}, Lrll;->a()Lrlk;

    .line 481
    .line 482
    .line 483
    move-result-object v1

    .line 484
    invoke-virtual {v1, v3}, Lrlk;->c(Z)V

    .line 485
    .line 486
    .line 487
    invoke-virtual {v1}, Lrlk;->a()Lrll;

    .line 488
    .line 489
    .line 490
    move-result-object v1

    .line 491
    invoke-virtual {v0, v1}, Lrlm;->c(Lrll;)V

    .line 492
    .line 493
    .line 494
    invoke-virtual {v0}, Lrlm;->j()V

    .line 495
    .line 496
    .line 497
    return v3

    .line 498
    :cond_11
    sget-object v2, Lrlj;->j:Lrlj;

    .line 499
    .line 500
    if-ne v2, v1, :cond_13

    .line 501
    .line 502
    iget-object v0, v0, Lrln;->g:Lrlm;

    .line 503
    .line 504
    iget-object v1, v0, Lrlm;->k:Lxur;

    .line 505
    .line 506
    if-eqz v1, :cond_12

    .line 507
    .line 508
    iget-boolean v2, v0, Lrlm;->l:Z

    .line 509
    .line 510
    if-nez v2, :cond_12

    .line 511
    .line 512
    sget-object v2, Lxqz;->a:Lxqz;

    .line 513
    .line 514
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 515
    .line 516
    .line 517
    move-result-object v2

    .line 518
    invoke-virtual {v2}, Laawz;->O()V

    .line 519
    .line 520
    .line 521
    iget-object v5, v2, Laawz;->b:Laaxe;

    .line 522
    .line 523
    check-cast v5, Lxqz;

    .line 524
    .line 525
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 526
    .line 527
    .line 528
    iput-object v1, v5, Lxqz;->aQ:Lxur;

    .line 529
    .line 530
    iget v1, v5, Lxqz;->f:I

    .line 531
    .line 532
    or-int/lit8 v1, v1, 0x20

    .line 533
    .line 534
    iput v1, v5, Lxqz;->f:I

    .line 535
    .line 536
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    .line 537
    .line 538
    .line 539
    move-result-object v1

    .line 540
    check-cast v1, Lxqz;

    .line 541
    .line 542
    const/16 v2, 0x13a

    .line 543
    .line 544
    invoke-virtual {v0, v1, v2}, Lrlm;->e(Lxqz;I)V

    .line 545
    .line 546
    .line 547
    :cond_12
    iput-object v9, v0, Lrlm;->k:Lxur;

    .line 548
    .line 549
    iput-boolean v4, v0, Lrlm;->l:Z

    .line 550
    .line 551
    return v3

    .line 552
    :cond_13
    sget-object v2, Lrlj;->e:Lrlj;

    .line 553
    .line 554
    if-ne v2, v1, :cond_14

    .line 555
    .line 556
    iget-object v0, v0, Lrln;->g:Lrlm;

    .line 557
    .line 558
    invoke-virtual {v0}, Lrlm;->d()V

    .line 559
    .line 560
    .line 561
    return v3

    .line 562
    :cond_14
    sget-object v2, Lrlj;->f:Lrlj;

    .line 563
    .line 564
    if-ne v2, v1, :cond_15

    .line 565
    .line 566
    iget-object v0, v0, Lrln;->g:Lrlm;

    .line 567
    .line 568
    invoke-virtual {v0}, Lrlm;->d()V

    .line 569
    .line 570
    .line 571
    return v3

    .line 572
    :cond_15
    sget-object v2, Lrlj;->d:Lrlj;

    .line 573
    .line 574
    const/4 v9, 0x6

    .line 575
    if-ne v2, v1, :cond_2e

    .line 576
    .line 577
    aget-object v1, p2, v3

    .line 578
    .line 579
    if-nez v1, :cond_16

    .line 580
    .line 581
    sget-object v0, Lrln;->f:Lxhg;

    .line 582
    .line 583
    sget-object v1, Lood;->a:Lood;

    .line 584
    .line 585
    invoke-virtual {v0, v1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 586
    .line 587
    .line 588
    move-result-object v0

    .line 589
    const/16 v1, 0x68

    .line 590
    .line 591
    invoke-interface {v0, v7, v6, v1, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 592
    .line 593
    .line 594
    move-result-object v0

    .line 595
    check-cast v0, Lxhd;

    .line 596
    .line 597
    invoke-interface {v0, v10}, Lxhd;->t(Ljava/lang/String;)V

    .line 598
    .line 599
    .line 600
    goto/16 :goto_4

    .line 601
    .line 602
    :cond_16
    aget-object v2, p2, v12

    .line 603
    .line 604
    if-nez v2, :cond_17

    .line 605
    .line 606
    sget-object v0, Lrln;->f:Lxhg;

    .line 607
    .line 608
    sget-object v1, Lood;->a:Lood;

    .line 609
    .line 610
    invoke-virtual {v0, v1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 611
    .line 612
    .line 613
    move-result-object v0

    .line 614
    const/16 v1, 0x6c

    .line 615
    .line 616
    invoke-interface {v0, v7, v6, v1, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 617
    .line 618
    .line 619
    move-result-object v0

    .line 620
    check-cast v0, Lxhd;

    .line 621
    .line 622
    invoke-interface {v0, v11}, Lxhd;->t(Ljava/lang/String;)V

    .line 623
    .line 624
    .line 625
    goto/16 :goto_4

    .line 626
    .line 627
    :cond_17
    aget-object v2, p2, v19

    .line 628
    .line 629
    if-nez v2, :cond_18

    .line 630
    .line 631
    sget-object v0, Lrln;->f:Lxhg;

    .line 632
    .line 633
    sget-object v1, Lood;->a:Lood;

    .line 634
    .line 635
    invoke-virtual {v0, v1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 636
    .line 637
    .line 638
    move-result-object v0

    .line 639
    const/16 v1, 0x70

    .line 640
    .line 641
    invoke-interface {v0, v7, v6, v1, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 642
    .line 643
    .line 644
    move-result-object v0

    .line 645
    check-cast v0, Lxhd;

    .line 646
    .line 647
    invoke-interface {v0, v15}, Lxhd;->t(Ljava/lang/String;)V

    .line 648
    .line 649
    .line 650
    goto/16 :goto_4

    .line 651
    .line 652
    :cond_18
    const/16 v2, 0x8

    .line 653
    .line 654
    aget-object v5, p2, v2

    .line 655
    .line 656
    if-nez v5, :cond_19

    .line 657
    .line 658
    sget-object v0, Lrln;->f:Lxhg;

    .line 659
    .line 660
    sget-object v1, Lood;->a:Lood;

    .line 661
    .line 662
    invoke-virtual {v0, v1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 663
    .line 664
    .line 665
    move-result-object v0

    .line 666
    const/16 v1, 0x74

    .line 667
    .line 668
    invoke-interface {v0, v7, v6, v1, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 669
    .line 670
    .line 671
    move-result-object v0

    .line 672
    check-cast v0, Lxhd;

    .line 673
    .line 674
    const-string v1, "the 8th argument is null!"

    .line 675
    .line 676
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 677
    .line 678
    .line 679
    goto/16 :goto_4

    .line 680
    .line 681
    :cond_19
    iget-object v0, v0, Lrln;->g:Lrlm;

    .line 682
    .line 683
    aget-object v5, p2, v4

    .line 684
    .line 685
    invoke-static {v5}, Laov$$ExternalSyntheticApiModelOutline0;->m(Ljava/lang/Object;)Landroid/view/inputmethod/HandwritingGesture;

    .line 686
    .line 687
    .line 688
    move-result-object v5

    .line 689
    check-cast v1, Ljava/lang/Number;

    .line 690
    .line 691
    invoke-virtual {v1}, Ljava/lang/Number;->intValue()I

    .line 692
    .line 693
    .line 694
    move-result v1

    .line 695
    aget-object v6, p2, v18

    .line 696
    .line 697
    check-cast v6, Lmqo;

    .line 698
    .line 699
    aget-object v6, p2, v12

    .line 700
    .line 701
    check-cast v6, Ljava/lang/Boolean;

    .line 702
    .line 703
    invoke-virtual {v6}, Ljava/lang/Boolean;->booleanValue()Z

    .line 704
    .line 705
    .line 706
    move-result v6

    .line 707
    aget-object v7, p2, v19

    .line 708
    .line 709
    check-cast v7, Ljava/lang/Boolean;

    .line 710
    .line 711
    invoke-virtual {v7}, Ljava/lang/Boolean;->booleanValue()Z

    .line 712
    .line 713
    .line 714
    aget-object v7, p2, v14

    .line 715
    .line 716
    check-cast v7, Ljava/util/ArrayList;

    .line 717
    .line 718
    aget-object v7, p2, v9

    .line 719
    .line 720
    check-cast v7, Lpgo;

    .line 721
    .line 722
    const/4 v8, 0x7

    .line 723
    aget-object v10, p2, v8

    .line 724
    .line 725
    check-cast v10, Lpgo;

    .line 726
    .line 727
    aget-object v11, p2, v2

    .line 728
    .line 729
    check-cast v11, Ljava/lang/Number;

    .line 730
    .line 731
    invoke-virtual {v11}, Ljava/lang/Number;->intValue()I

    .line 732
    .line 733
    .line 734
    move-result v11

    .line 735
    if-eqz v5, :cond_3c

    .line 736
    .line 737
    sget-object v13, Lxur;->a:Lxur;

    .line 738
    .line 739
    invoke-virtual {v13}, Laaxe;->n()Laawz;

    .line 740
    .line 741
    .line 742
    move-result-object v13

    .line 743
    invoke-virtual {v13}, Laawz;->O()V

    .line 744
    .line 745
    .line 746
    iget-object v15, v13, Laawz;->b:Laaxe;

    .line 747
    .line 748
    check-cast v15, Lxur;

    .line 749
    .line 750
    move/from16 p1, v2

    .line 751
    .line 752
    iget v2, v15, Lxur;->b:I

    .line 753
    .line 754
    or-int/2addr v2, v3

    .line 755
    iput v2, v15, Lxur;->b:I

    .line 756
    .line 757
    iput-boolean v6, v15, Lxur;->c:Z

    .line 758
    .line 759
    if-eqz v11, :cond_1e

    .line 760
    .line 761
    if-eq v11, v3, :cond_1d

    .line 762
    .line 763
    if-eq v11, v12, :cond_1c

    .line 764
    .line 765
    move/from16 v2, v19

    .line 766
    .line 767
    if-eq v11, v2, :cond_1b

    .line 768
    .line 769
    if-eq v11, v14, :cond_1a

    .line 770
    .line 771
    invoke-virtual {v13}, Laawz;->O()V

    .line 772
    .line 773
    .line 774
    iget-object v2, v13, Laawz;->b:Laaxe;

    .line 775
    .line 776
    check-cast v2, Lxur;

    .line 777
    .line 778
    move/from16 v12, v18

    .line 779
    .line 780
    iput v12, v2, Lxur;->g:I

    .line 781
    .line 782
    iget v12, v2, Lxur;->b:I

    .line 783
    .line 784
    or-int/lit8 v12, v12, 0x10

    .line 785
    .line 786
    iput v12, v2, Lxur;->b:I

    .line 787
    .line 788
    goto :goto_0

    .line 789
    :cond_1a
    invoke-virtual {v13}, Laawz;->O()V

    .line 790
    .line 791
    .line 792
    iget-object v2, v13, Laawz;->b:Laaxe;

    .line 793
    .line 794
    check-cast v2, Lxur;

    .line 795
    .line 796
    iput v14, v2, Lxur;->g:I

    .line 797
    .line 798
    iget v12, v2, Lxur;->b:I

    .line 799
    .line 800
    or-int/lit8 v12, v12, 0x10

    .line 801
    .line 802
    iput v12, v2, Lxur;->b:I

    .line 803
    .line 804
    goto :goto_0

    .line 805
    :cond_1b
    invoke-virtual {v13}, Laawz;->O()V

    .line 806
    .line 807
    .line 808
    iget-object v2, v13, Laawz;->b:Laaxe;

    .line 809
    .line 810
    check-cast v2, Lxur;

    .line 811
    .line 812
    const/4 v12, 0x4

    .line 813
    iput v12, v2, Lxur;->g:I

    .line 814
    .line 815
    iget v12, v2, Lxur;->b:I

    .line 816
    .line 817
    or-int/lit8 v12, v12, 0x10

    .line 818
    .line 819
    iput v12, v2, Lxur;->b:I

    .line 820
    .line 821
    goto :goto_0

    .line 822
    :cond_1c
    invoke-virtual {v13}, Laawz;->O()V

    .line 823
    .line 824
    .line 825
    iget-object v2, v13, Laawz;->b:Laaxe;

    .line 826
    .line 827
    check-cast v2, Lxur;

    .line 828
    .line 829
    iput v12, v2, Lxur;->g:I

    .line 830
    .line 831
    iget v12, v2, Lxur;->b:I

    .line 832
    .line 833
    or-int/lit8 v12, v12, 0x10

    .line 834
    .line 835
    iput v12, v2, Lxur;->b:I

    .line 836
    .line 837
    goto :goto_0

    .line 838
    :cond_1d
    invoke-virtual {v13}, Laawz;->O()V

    .line 839
    .line 840
    .line 841
    iget-object v2, v13, Laawz;->b:Laaxe;

    .line 842
    .line 843
    check-cast v2, Lxur;

    .line 844
    .line 845
    iput v3, v2, Lxur;->g:I

    .line 846
    .line 847
    iget v12, v2, Lxur;->b:I

    .line 848
    .line 849
    or-int/lit8 v12, v12, 0x10

    .line 850
    .line 851
    iput v12, v2, Lxur;->b:I

    .line 852
    .line 853
    goto :goto_0

    .line 854
    :cond_1e
    invoke-virtual {v13}, Laawz;->O()V

    .line 855
    .line 856
    .line 857
    iget-object v2, v13, Laawz;->b:Laaxe;

    .line 858
    .line 859
    check-cast v2, Lxur;

    .line 860
    .line 861
    iput v4, v2, Lxur;->g:I

    .line 862
    .line 863
    iget v12, v2, Lxur;->b:I

    .line 864
    .line 865
    or-int/lit8 v12, v12, 0x10

    .line 866
    .line 867
    iput v12, v2, Lxur;->b:I

    .line 868
    .line 869
    :goto_0
    invoke-static {v5}, Laov$$ExternalSyntheticApiModelOutline0;->m$4(Ljava/lang/Object;)Z

    .line 870
    .line 871
    .line 872
    move-result v2

    .line 873
    if-eqz v2, :cond_20

    .line 874
    .line 875
    invoke-static {v5}, Low$$ExternalSyntheticApiModelOutline1;->m(Ljava/lang/Object;)Landroid/view/inputmethod/SelectGesture;

    .line 876
    .line 877
    .line 878
    move-result-object v2

    .line 879
    invoke-static {v13, v7, v10, v3}, Lrlm;->k(Laawz;Lpgo;Lpgo;Z)V

    .line 880
    .line 881
    .line 882
    const/4 v12, 0x2

    .line 883
    if-ne v1, v12, :cond_1f

    .line 884
    .line 885
    const/16 v18, 0xa

    .line 886
    .line 887
    goto :goto_1

    .line 888
    :cond_1f
    move/from16 v18, v12

    .line 889
    .line 890
    :goto_1
    invoke-virtual {v13}, Laawz;->O()V

    .line 891
    .line 892
    .line 893
    iget-object v1, v13, Laawz;->b:Laaxe;

    .line 894
    .line 895
    check-cast v1, Lxur;

    .line 896
    .line 897
    add-int/lit8 v7, v18, -0x1

    .line 898
    .line 899
    iput v7, v1, Lxur;->d:I

    .line 900
    .line 901
    iget v7, v1, Lxur;->b:I

    .line 902
    .line 903
    or-int/2addr v7, v12

    .line 904
    iput v7, v1, Lxur;->b:I

    .line 905
    .line 906
    invoke-static {v2}, Low$$ExternalSyntheticApiModelOutline1;->m(Landroid/view/inputmethod/SelectGesture;)I

    .line 907
    .line 908
    .line 909
    move-result v1

    .line 910
    invoke-virtual {v13}, Laawz;->O()V

    .line 911
    .line 912
    .line 913
    iget-object v2, v13, Laawz;->b:Laaxe;

    .line 914
    .line 915
    check-cast v2, Lxur;

    .line 916
    .line 917
    iget v7, v2, Lxur;->b:I

    .line 918
    .line 919
    const/16 v19, 0x4

    .line 920
    .line 921
    or-int/lit8 v7, v7, 0x4

    .line 922
    .line 923
    iput v7, v2, Lxur;->b:I

    .line 924
    .line 925
    iput v1, v2, Lxur;->e:I

    .line 926
    .line 927
    invoke-virtual {v13}, Laawz;->J()Laaxe;

    .line 928
    .line 929
    .line 930
    move-result-object v1

    .line 931
    check-cast v1, Lxur;

    .line 932
    .line 933
    goto/16 :goto_3

    .line 934
    .line 935
    :cond_20
    invoke-static {v5}, Laov$$ExternalSyntheticApiModelOutline0;->m$3(Ljava/lang/Object;)Z

    .line 936
    .line 937
    .line 938
    move-result v2

    .line 939
    if-eqz v2, :cond_21

    .line 940
    .line 941
    invoke-static {v5}, Laov$$ExternalSyntheticApiModelOutline0;->m(Ljava/lang/Object;)Landroid/view/inputmethod/InsertGesture;

    .line 942
    .line 943
    .line 944
    move-result-object v1

    .line 945
    invoke-static {v13, v7, v10, v4}, Lrlm;->k(Laawz;Lpgo;Lpgo;Z)V

    .line 946
    .line 947
    .line 948
    invoke-virtual {v13}, Laawz;->O()V

    .line 949
    .line 950
    .line 951
    iget-object v2, v13, Laawz;->b:Laaxe;

    .line 952
    .line 953
    check-cast v2, Lxur;

    .line 954
    .line 955
    const/4 v12, 0x2

    .line 956
    iput v12, v2, Lxur;->d:I

    .line 957
    .line 958
    iget v7, v2, Lxur;->b:I

    .line 959
    .line 960
    or-int/2addr v7, v12

    .line 961
    iput v7, v2, Lxur;->b:I

    .line 962
    .line 963
    invoke-static {v1}, Laov$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/inputmethod/InsertGesture;)Ljava/lang/String;

    .line 964
    .line 965
    .line 966
    move-result-object v1

    .line 967
    invoke-virtual {v1}, Ljava/lang/String;->length()I

    .line 968
    .line 969
    .line 970
    move-result v1

    .line 971
    invoke-virtual {v13}, Laawz;->O()V

    .line 972
    .line 973
    .line 974
    iget-object v2, v13, Laawz;->b:Laaxe;

    .line 975
    .line 976
    check-cast v2, Lxur;

    .line 977
    .line 978
    iget v7, v2, Lxur;->b:I

    .line 979
    .line 980
    or-int/lit8 v7, v7, 0x8

    .line 981
    .line 982
    iput v7, v2, Lxur;->b:I

    .line 983
    .line 984
    iput v1, v2, Lxur;->f:I

    .line 985
    .line 986
    invoke-virtual {v13}, Laawz;->J()Laaxe;

    .line 987
    .line 988
    .line 989
    move-result-object v1

    .line 990
    check-cast v1, Lxur;

    .line 991
    .line 992
    goto/16 :goto_3

    .line 993
    .line 994
    :cond_21
    invoke-static {v5}, Laov$$ExternalSyntheticApiModelOutline0;->m$6(Ljava/lang/Object;)Z

    .line 995
    .line 996
    .line 997
    move-result v2

    .line 998
    if-eqz v2, :cond_23

    .line 999
    .line 1000
    invoke-static {v5}, Low$$ExternalSyntheticApiModelOutline1;->m(Ljava/lang/Object;)Landroid/view/inputmethod/DeleteGesture;

    .line 1001
    .line 1002
    .line 1003
    move-result-object v2

    .line 1004
    invoke-static {v13, v7, v10, v4}, Lrlm;->k(Laawz;Lpgo;Lpgo;Z)V

    .line 1005
    .line 1006
    .line 1007
    const/4 v12, 0x2

    .line 1008
    if-ne v1, v12, :cond_22

    .line 1009
    .line 1010
    const/16 v1, 0xb

    .line 1011
    .line 1012
    goto :goto_2

    .line 1013
    :cond_22
    const/4 v1, 0x4

    .line 1014
    :goto_2
    invoke-virtual {v13}, Laawz;->O()V

    .line 1015
    .line 1016
    .line 1017
    iget-object v7, v13, Laawz;->b:Laaxe;

    .line 1018
    .line 1019
    check-cast v7, Lxur;

    .line 1020
    .line 1021
    add-int/lit8 v1, v1, -0x1

    .line 1022
    .line 1023
    iput v1, v7, Lxur;->d:I

    .line 1024
    .line 1025
    iget v1, v7, Lxur;->b:I

    .line 1026
    .line 1027
    or-int/2addr v1, v12

    .line 1028
    iput v1, v7, Lxur;->b:I

    .line 1029
    .line 1030
    invoke-static {v2}, Low$$ExternalSyntheticApiModelOutline1;->m(Landroid/view/inputmethod/DeleteGesture;)I

    .line 1031
    .line 1032
    .line 1033
    move-result v1

    .line 1034
    invoke-virtual {v13}, Laawz;->O()V

    .line 1035
    .line 1036
    .line 1037
    iget-object v2, v13, Laawz;->b:Laaxe;

    .line 1038
    .line 1039
    check-cast v2, Lxur;

    .line 1040
    .line 1041
    iget v7, v2, Lxur;->b:I

    .line 1042
    .line 1043
    const/16 v19, 0x4

    .line 1044
    .line 1045
    or-int/lit8 v7, v7, 0x4

    .line 1046
    .line 1047
    iput v7, v2, Lxur;->b:I

    .line 1048
    .line 1049
    iput v1, v2, Lxur;->e:I

    .line 1050
    .line 1051
    invoke-virtual {v13}, Laawz;->J()Laaxe;

    .line 1052
    .line 1053
    .line 1054
    move-result-object v1

    .line 1055
    check-cast v1, Lxur;

    .line 1056
    .line 1057
    goto/16 :goto_3

    .line 1058
    .line 1059
    :cond_23
    invoke-static {v5}, Laov$$ExternalSyntheticApiModelOutline0;->m$2(Ljava/lang/Object;)Z

    .line 1060
    .line 1061
    .line 1062
    move-result v1

    .line 1063
    if-eqz v1, :cond_24

    .line 1064
    .line 1065
    invoke-static {v13, v7, v10, v4}, Lrlm;->k(Laawz;Lpgo;Lpgo;Z)V

    .line 1066
    .line 1067
    .line 1068
    invoke-virtual {v13}, Laawz;->O()V

    .line 1069
    .line 1070
    .line 1071
    iget-object v1, v13, Laawz;->b:Laaxe;

    .line 1072
    .line 1073
    check-cast v1, Lxur;

    .line 1074
    .line 1075
    const/4 v2, 0x4

    .line 1076
    iput v2, v1, Lxur;->d:I

    .line 1077
    .line 1078
    iget v2, v1, Lxur;->b:I

    .line 1079
    .line 1080
    const/16 v18, 0x2

    .line 1081
    .line 1082
    or-int/lit8 v2, v2, 0x2

    .line 1083
    .line 1084
    iput v2, v1, Lxur;->b:I

    .line 1085
    .line 1086
    invoke-virtual {v13}, Laawz;->J()Laaxe;

    .line 1087
    .line 1088
    .line 1089
    move-result-object v1

    .line 1090
    check-cast v1, Lxur;

    .line 1091
    .line 1092
    goto/16 :goto_3

    .line 1093
    .line 1094
    :cond_24
    invoke-static {v5}, Laov$$ExternalSyntheticApiModelOutline0;->m$1(Ljava/lang/Object;)Z

    .line 1095
    .line 1096
    .line 1097
    move-result v1

    .line 1098
    if-eqz v1, :cond_25

    .line 1099
    .line 1100
    invoke-static {v13, v7, v10, v4}, Lrlm;->k(Laawz;Lpgo;Lpgo;Z)V

    .line 1101
    .line 1102
    .line 1103
    invoke-virtual {v13}, Laawz;->O()V

    .line 1104
    .line 1105
    .line 1106
    iget-object v1, v13, Laawz;->b:Laaxe;

    .line 1107
    .line 1108
    check-cast v1, Lxur;

    .line 1109
    .line 1110
    iput v14, v1, Lxur;->d:I

    .line 1111
    .line 1112
    iget v2, v1, Lxur;->b:I

    .line 1113
    .line 1114
    const/16 v18, 0x2

    .line 1115
    .line 1116
    or-int/lit8 v2, v2, 0x2

    .line 1117
    .line 1118
    iput v2, v1, Lxur;->b:I

    .line 1119
    .line 1120
    invoke-virtual {v13}, Laawz;->J()Laaxe;

    .line 1121
    .line 1122
    .line 1123
    move-result-object v1

    .line 1124
    check-cast v1, Lxur;

    .line 1125
    .line 1126
    goto/16 :goto_3

    .line 1127
    .line 1128
    :cond_25
    invoke-static {v5}, Laov$$ExternalSyntheticApiModelOutline0;->m$5(Ljava/lang/Object;)Z

    .line 1129
    .line 1130
    .line 1131
    move-result v1

    .line 1132
    if-eqz v1, :cond_26

    .line 1133
    .line 1134
    invoke-static {v5}, Low$$ExternalSyntheticApiModelOutline1;->m(Ljava/lang/Object;)Landroid/view/inputmethod/SelectRangeGesture;

    .line 1135
    .line 1136
    .line 1137
    move-result-object v1

    .line 1138
    invoke-static {v13, v7, v10, v3}, Lrlm;->k(Laawz;Lpgo;Lpgo;Z)V

    .line 1139
    .line 1140
    .line 1141
    invoke-virtual {v13}, Laawz;->O()V

    .line 1142
    .line 1143
    .line 1144
    iget-object v2, v13, Laawz;->b:Laaxe;

    .line 1145
    .line 1146
    check-cast v2, Lxur;

    .line 1147
    .line 1148
    iput v9, v2, Lxur;->d:I

    .line 1149
    .line 1150
    iget v7, v2, Lxur;->b:I

    .line 1151
    .line 1152
    const/16 v18, 0x2

    .line 1153
    .line 1154
    or-int/lit8 v7, v7, 0x2

    .line 1155
    .line 1156
    iput v7, v2, Lxur;->b:I

    .line 1157
    .line 1158
    invoke-static {v1}, Low$$ExternalSyntheticApiModelOutline1;->m(Landroid/view/inputmethod/SelectRangeGesture;)I

    .line 1159
    .line 1160
    .line 1161
    move-result v1

    .line 1162
    invoke-virtual {v13}, Laawz;->O()V

    .line 1163
    .line 1164
    .line 1165
    iget-object v2, v13, Laawz;->b:Laaxe;

    .line 1166
    .line 1167
    check-cast v2, Lxur;

    .line 1168
    .line 1169
    iget v7, v2, Lxur;->b:I

    .line 1170
    .line 1171
    const/16 v19, 0x4

    .line 1172
    .line 1173
    or-int/lit8 v7, v7, 0x4

    .line 1174
    .line 1175
    iput v7, v2, Lxur;->b:I

    .line 1176
    .line 1177
    iput v1, v2, Lxur;->e:I

    .line 1178
    .line 1179
    invoke-virtual {v13}, Laawz;->J()Laaxe;

    .line 1180
    .line 1181
    .line 1182
    move-result-object v1

    .line 1183
    check-cast v1, Lxur;

    .line 1184
    .line 1185
    goto :goto_3

    .line 1186
    :cond_26
    invoke-static {v5}, Laov$$ExternalSyntheticApiModelOutline0;->m(Ljava/lang/Object;)Z

    .line 1187
    .line 1188
    .line 1189
    move-result v1

    .line 1190
    if-eqz v1, :cond_27

    .line 1191
    .line 1192
    invoke-static {v5}, Low$$ExternalSyntheticApiModelOutline1;->m(Ljava/lang/Object;)Landroid/view/inputmethod/DeleteRangeGesture;

    .line 1193
    .line 1194
    .line 1195
    move-result-object v1

    .line 1196
    invoke-static {v13, v7, v10, v4}, Lrlm;->k(Laawz;Lpgo;Lpgo;Z)V

    .line 1197
    .line 1198
    .line 1199
    invoke-virtual {v13}, Laawz;->O()V

    .line 1200
    .line 1201
    .line 1202
    iget-object v2, v13, Laawz;->b:Laaxe;

    .line 1203
    .line 1204
    check-cast v2, Lxur;

    .line 1205
    .line 1206
    iput v8, v2, Lxur;->d:I

    .line 1207
    .line 1208
    iget v7, v2, Lxur;->b:I

    .line 1209
    .line 1210
    const/16 v18, 0x2

    .line 1211
    .line 1212
    or-int/lit8 v7, v7, 0x2

    .line 1213
    .line 1214
    iput v7, v2, Lxur;->b:I

    .line 1215
    .line 1216
    invoke-static {v1}, Low$$ExternalSyntheticApiModelOutline1;->m(Landroid/view/inputmethod/DeleteRangeGesture;)I

    .line 1217
    .line 1218
    .line 1219
    move-result v1

    .line 1220
    invoke-virtual {v13}, Laawz;->O()V

    .line 1221
    .line 1222
    .line 1223
    iget-object v2, v13, Laawz;->b:Laaxe;

    .line 1224
    .line 1225
    check-cast v2, Lxur;

    .line 1226
    .line 1227
    iget v7, v2, Lxur;->b:I

    .line 1228
    .line 1229
    const/16 v19, 0x4

    .line 1230
    .line 1231
    or-int/lit8 v7, v7, 0x4

    .line 1232
    .line 1233
    iput v7, v2, Lxur;->b:I

    .line 1234
    .line 1235
    iput v1, v2, Lxur;->e:I

    .line 1236
    .line 1237
    invoke-virtual {v13}, Laawz;->J()Laaxe;

    .line 1238
    .line 1239
    .line 1240
    move-result-object v1

    .line 1241
    check-cast v1, Lxur;

    .line 1242
    .line 1243
    goto :goto_3

    .line 1244
    :cond_27
    invoke-static {v5}, Laov$$ExternalSyntheticApiModelOutline0;->m$7(Ljava/lang/Object;)Z

    .line 1245
    .line 1246
    .line 1247
    move-result v1

    .line 1248
    if-eqz v1, :cond_28

    .line 1249
    .line 1250
    invoke-static {v13, v7, v10, v4}, Lrlm;->k(Laawz;Lpgo;Lpgo;Z)V

    .line 1251
    .line 1252
    .line 1253
    invoke-virtual {v13}, Laawz;->O()V

    .line 1254
    .line 1255
    .line 1256
    iget-object v1, v13, Laawz;->b:Laaxe;

    .line 1257
    .line 1258
    check-cast v1, Lxur;

    .line 1259
    .line 1260
    move/from16 v2, p1

    .line 1261
    .line 1262
    iput v2, v1, Lxur;->d:I

    .line 1263
    .line 1264
    iget v2, v1, Lxur;->b:I

    .line 1265
    .line 1266
    const/16 v18, 0x2

    .line 1267
    .line 1268
    or-int/lit8 v2, v2, 0x2

    .line 1269
    .line 1270
    iput v2, v1, Lxur;->b:I

    .line 1271
    .line 1272
    invoke-virtual {v13}, Laawz;->J()Laaxe;

    .line 1273
    .line 1274
    .line 1275
    move-result-object v1

    .line 1276
    check-cast v1, Lxur;

    .line 1277
    .line 1278
    goto :goto_3

    .line 1279
    :cond_28
    invoke-virtual {v13}, Laawz;->J()Laaxe;

    .line 1280
    .line 1281
    .line 1282
    move-result-object v1

    .line 1283
    check-cast v1, Lxur;

    .line 1284
    .line 1285
    :goto_3
    sget-object v2, Lxqz;->a:Lxqz;

    .line 1286
    .line 1287
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 1288
    .line 1289
    .line 1290
    move-result-object v2

    .line 1291
    invoke-virtual {v2}, Laawz;->O()V

    .line 1292
    .line 1293
    .line 1294
    iget-object v7, v2, Laawz;->b:Laaxe;

    .line 1295
    .line 1296
    check-cast v7, Lxqz;

    .line 1297
    .line 1298
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1299
    .line 1300
    .line 1301
    iput-object v1, v7, Lxqz;->aQ:Lxur;

    .line 1302
    .line 1303
    iget v8, v7, Lxqz;->f:I

    .line 1304
    .line 1305
    or-int/lit8 v8, v8, 0x20

    .line 1306
    .line 1307
    iput v8, v7, Lxqz;->f:I

    .line 1308
    .line 1309
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    .line 1310
    .line 1311
    .line 1312
    move-result-object v2

    .line 1313
    check-cast v2, Lxqz;

    .line 1314
    .line 1315
    const/16 v7, 0x138

    .line 1316
    .line 1317
    invoke-virtual {v0, v2, v7}, Lrlm;->e(Lxqz;I)V

    .line 1318
    .line 1319
    .line 1320
    invoke-static {}, Lrll;->a()Lrlk;

    .line 1321
    .line 1322
    .line 1323
    move-result-object v2

    .line 1324
    iput-object v1, v2, Lrlk;->a:Lxur;

    .line 1325
    .line 1326
    invoke-virtual {v2}, Lrlk;->a()Lrll;

    .line 1327
    .line 1328
    .line 1329
    move-result-object v2

    .line 1330
    invoke-virtual {v0, v2}, Lrlm;->c(Lrll;)V

    .line 1331
    .line 1332
    .line 1333
    iget-object v2, v0, Lrlm;->a:Lqia;

    .line 1334
    .line 1335
    check-cast v2, Lqhj;

    .line 1336
    .line 1337
    iget-wide v7, v2, Lqhj;->c:J

    .line 1338
    .line 1339
    iget-wide v12, v0, Lrlm;->d:J

    .line 1340
    .line 1341
    sub-long/2addr v7, v12

    .line 1342
    invoke-static {v5}, Laov$$ExternalSyntheticApiModelOutline0;->m$6(Ljava/lang/Object;)Z

    .line 1343
    .line 1344
    .line 1345
    move-result v9

    .line 1346
    if-nez v9, :cond_29

    .line 1347
    .line 1348
    invoke-static {v5}, Laov$$ExternalSyntheticApiModelOutline0;->m(Ljava/lang/Object;)Z

    .line 1349
    .line 1350
    .line 1351
    move-result v9

    .line 1352
    if-nez v9, :cond_29

    .line 1353
    .line 1354
    invoke-static {v5}, Laov$$ExternalSyntheticApiModelOutline0;->m$2(Ljava/lang/Object;)Z

    .line 1355
    .line 1356
    .line 1357
    move-result v9

    .line 1358
    if-nez v9, :cond_29

    .line 1359
    .line 1360
    invoke-static {v5}, Laov$$ExternalSyntheticApiModelOutline0;->m$1(Ljava/lang/Object;)Z

    .line 1361
    .line 1362
    .line 1363
    move-result v9

    .line 1364
    if-eqz v9, :cond_2b

    .line 1365
    .line 1366
    :cond_29
    iget-object v9, v0, Lrlm;->b:Lqhs;

    .line 1367
    .line 1368
    const-string v12, "Scribe.edit-time"

    .line 1369
    .line 1370
    invoke-interface {v9, v12, v7, v8}, Lqhs;->e(Ljava/lang/String;J)V

    .line 1371
    .line 1372
    .line 1373
    if-eqz v10, :cond_2a

    .line 1374
    .line 1375
    iget v9, v10, Lpgo;->e:I

    .line 1376
    .line 1377
    if-nez v9, :cond_2a

    .line 1378
    .line 1379
    iget-wide v12, v0, Lrlm;->f:J

    .line 1380
    .line 1381
    add-long/2addr v12, v7

    .line 1382
    iput-wide v12, v0, Lrlm;->f:J

    .line 1383
    .line 1384
    invoke-virtual {v10}, Lpgo;->toString()Ljava/lang/String;

    .line 1385
    .line 1386
    .line 1387
    move-result-object v7

    .line 1388
    iput-object v7, v0, Lrlm;->h:Ljava/lang/String;

    .line 1389
    .line 1390
    :cond_2a
    invoke-static {v5}, Laov$$ExternalSyntheticApiModelOutline0;->m$1(Ljava/lang/Object;)Z

    .line 1391
    .line 1392
    .line 1393
    move-result v7

    .line 1394
    if-eqz v7, :cond_2b

    .line 1395
    .line 1396
    iget v7, v0, Lrlm;->i:I

    .line 1397
    .line 1398
    add-int/2addr v7, v3

    .line 1399
    iput v7, v0, Lrlm;->i:I

    .line 1400
    .line 1401
    :cond_2b
    iget-wide v7, v2, Lqhj;->c:J

    .line 1402
    .line 1403
    iput-wide v7, v0, Lrlm;->e:J

    .line 1404
    .line 1405
    if-nez v6, :cond_2c

    .line 1406
    .line 1407
    if-ne v11, v14, :cond_2d

    .line 1408
    .line 1409
    :cond_2c
    iput-boolean v3, v0, Lrlm;->c:Z

    .line 1410
    .line 1411
    :cond_2d
    invoke-static {v5}, Laov$$ExternalSyntheticApiModelOutline0;->m$7(Ljava/lang/Object;)Z

    .line 1412
    .line 1413
    .line 1414
    move-result v2

    .line 1415
    if-eqz v2, :cond_3c

    .line 1416
    .line 1417
    if-eqz v6, :cond_3c

    .line 1418
    .line 1419
    iput-object v1, v0, Lrlm;->k:Lxur;

    .line 1420
    .line 1421
    iput-boolean v4, v0, Lrlm;->l:Z

    .line 1422
    .line 1423
    return v3

    .line 1424
    :cond_2e
    sget-object v2, Lrlj;->c:Lrlj;

    .line 1425
    .line 1426
    if-ne v2, v1, :cond_33

    .line 1427
    .line 1428
    const/16 v18, 0x2

    .line 1429
    .line 1430
    aget-object v1, p2, v18

    .line 1431
    .line 1432
    if-nez v1, :cond_2f

    .line 1433
    .line 1434
    sget-object v0, Lrln;->f:Lxhg;

    .line 1435
    .line 1436
    sget-object v1, Lood;->a:Lood;

    .line 1437
    .line 1438
    invoke-virtual {v0, v1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 1439
    .line 1440
    .line 1441
    move-result-object v0

    .line 1442
    const/16 v1, 0x7b

    .line 1443
    .line 1444
    invoke-interface {v0, v7, v6, v1, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1445
    .line 1446
    .line 1447
    move-result-object v0

    .line 1448
    check-cast v0, Lxhd;

    .line 1449
    .line 1450
    invoke-interface {v0, v13}, Lxhd;->t(Ljava/lang/String;)V

    .line 1451
    .line 1452
    .line 1453
    goto/16 :goto_4

    .line 1454
    .line 1455
    :cond_2f
    const/16 v19, 0x4

    .line 1456
    .line 1457
    aget-object v2, p2, v19

    .line 1458
    .line 1459
    if-nez v2, :cond_30

    .line 1460
    .line 1461
    sget-object v0, Lrln;->f:Lxhg;

    .line 1462
    .line 1463
    sget-object v1, Lood;->a:Lood;

    .line 1464
    .line 1465
    invoke-virtual {v0, v1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 1466
    .line 1467
    .line 1468
    move-result-object v0

    .line 1469
    const/16 v1, 0x7f

    .line 1470
    .line 1471
    invoke-interface {v0, v7, v6, v1, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1472
    .line 1473
    .line 1474
    move-result-object v0

    .line 1475
    check-cast v0, Lxhd;

    .line 1476
    .line 1477
    invoke-interface {v0, v15}, Lxhd;->t(Ljava/lang/String;)V

    .line 1478
    .line 1479
    .line 1480
    goto/16 :goto_4

    .line 1481
    .line 1482
    :cond_30
    iget-object v0, v0, Lrln;->g:Lrlm;

    .line 1483
    .line 1484
    aget-object v2, p2, v4

    .line 1485
    .line 1486
    check-cast v2, Ljava/lang/String;

    .line 1487
    .line 1488
    aget-object v5, p2, v3

    .line 1489
    .line 1490
    check-cast v5, Lmqo;

    .line 1491
    .line 1492
    check-cast v1, Ljava/lang/Number;

    .line 1493
    .line 1494
    invoke-virtual {v1}, Ljava/lang/Number;->intValue()I

    .line 1495
    .line 1496
    .line 1497
    aget-object v1, p2, v12

    .line 1498
    .line 1499
    check-cast v1, Ljava/util/ArrayList;

    .line 1500
    .line 1501
    const/16 v19, 0x4

    .line 1502
    .line 1503
    aget-object v1, p2, v19

    .line 1504
    .line 1505
    check-cast v1, Ljava/lang/Boolean;

    .line 1506
    .line 1507
    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 1508
    .line 1509
    .line 1510
    move-result v1

    .line 1511
    aget-object v6, p2, v14

    .line 1512
    .line 1513
    check-cast v6, Lpgo;

    .line 1514
    .line 1515
    aget-object v7, p2, v9

    .line 1516
    .line 1517
    check-cast v7, Ljava/util/ArrayList;

    .line 1518
    .line 1519
    iget v8, v0, Lrlm;->i:I

    .line 1520
    .line 1521
    invoke-static {v2}, Lnrp;->ar(Ljava/lang/String;)I

    .line 1522
    .line 1523
    .line 1524
    move-result v9

    .line 1525
    add-int/2addr v8, v9

    .line 1526
    iput v8, v0, Lrlm;->i:I

    .line 1527
    .line 1528
    if-nez v1, :cond_32

    .line 1529
    .line 1530
    iget-object v1, v0, Lrlm;->a:Lqia;

    .line 1531
    .line 1532
    check-cast v1, Lqhj;

    .line 1533
    .line 1534
    iget-wide v8, v1, Lqhj;->c:J

    .line 1535
    .line 1536
    iget-wide v10, v0, Lrlm;->d:J

    .line 1537
    .line 1538
    sub-long/2addr v8, v10

    .line 1539
    iget-object v10, v0, Lrlm;->b:Lqhs;

    .line 1540
    .line 1541
    const-string v11, "Scribe.commit-time"

    .line 1542
    .line 1543
    invoke-interface {v10, v11, v8, v9}, Lqhs;->e(Ljava/lang/String;J)V

    .line 1544
    .line 1545
    .line 1546
    if-eqz v6, :cond_31

    .line 1547
    .line 1548
    iget v10, v6, Lpgo;->e:I

    .line 1549
    .line 1550
    if-nez v10, :cond_31

    .line 1551
    .line 1552
    iget-wide v10, v0, Lrlm;->f:J

    .line 1553
    .line 1554
    add-long/2addr v10, v8

    .line 1555
    iput-wide v10, v0, Lrlm;->f:J

    .line 1556
    .line 1557
    invoke-virtual {v6}, Lpgo;->toString()Ljava/lang/String;

    .line 1558
    .line 1559
    .line 1560
    move-result-object v6

    .line 1561
    iput-object v6, v0, Lrlm;->h:Ljava/lang/String;

    .line 1562
    .line 1563
    :cond_31
    iget-wide v8, v1, Lqhj;->c:J

    .line 1564
    .line 1565
    iput-wide v8, v0, Lrlm;->e:J

    .line 1566
    .line 1567
    :cond_32
    invoke-static {}, Lrll;->a()Lrlk;

    .line 1568
    .line 1569
    .line 1570
    move-result-object v1

    .line 1571
    new-instance v6, Laekn;

    .line 1572
    .line 1573
    invoke-virtual {v5}, Lmqo;->size()I

    .line 1574
    .line 1575
    .line 1576
    move-result v5

    .line 1577
    invoke-direct {v6, v5, v7}, Laekn;-><init>(ILjava/lang/Object;)V

    .line 1578
    .line 1579
    .line 1580
    iput-object v6, v1, Lrlk;->b:Laekn;

    .line 1581
    .line 1582
    invoke-virtual {v1}, Lrlk;->a()Lrll;

    .line 1583
    .line 1584
    .line 1585
    move-result-object v1

    .line 1586
    invoke-virtual {v0, v1}, Lrlm;->c(Lrll;)V

    .line 1587
    .line 1588
    .line 1589
    iput-boolean v4, v0, Lrlm;->c:Z

    .line 1590
    .line 1591
    iget-object v1, v0, Lrlm;->k:Lxur;

    .line 1592
    .line 1593
    if-eqz v1, :cond_3c

    .line 1594
    .line 1595
    invoke-static {v2}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 1596
    .line 1597
    .line 1598
    move-result v1

    .line 1599
    if-nez v1, :cond_3c

    .line 1600
    .line 1601
    iput-boolean v3, v0, Lrlm;->l:Z

    .line 1602
    .line 1603
    return v3

    .line 1604
    :cond_33
    sget-object v2, Lrlj;->a:Lrlj;

    .line 1605
    .line 1606
    if-ne v2, v1, :cond_37

    .line 1607
    .line 1608
    const/16 v18, 0x2

    .line 1609
    .line 1610
    aget-object v1, p2, v18

    .line 1611
    .line 1612
    if-nez v1, :cond_34

    .line 1613
    .line 1614
    sget-object v0, Lrln;->f:Lxhg;

    .line 1615
    .line 1616
    sget-object v1, Lood;->a:Lood;

    .line 1617
    .line 1618
    invoke-virtual {v0, v1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 1619
    .line 1620
    .line 1621
    move-result-object v0

    .line 1622
    const/16 v1, 0x86

    .line 1623
    .line 1624
    invoke-interface {v0, v7, v6, v1, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1625
    .line 1626
    .line 1627
    move-result-object v0

    .line 1628
    check-cast v0, Lxhd;

    .line 1629
    .line 1630
    invoke-interface {v0, v13}, Lxhd;->t(Ljava/lang/String;)V

    .line 1631
    .line 1632
    .line 1633
    goto/16 :goto_4

    .line 1634
    .line 1635
    :cond_34
    aget-object v2, p2, v12

    .line 1636
    .line 1637
    if-nez v2, :cond_35

    .line 1638
    .line 1639
    sget-object v0, Lrln;->f:Lxhg;

    .line 1640
    .line 1641
    sget-object v1, Lood;->a:Lood;

    .line 1642
    .line 1643
    invoke-virtual {v0, v1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 1644
    .line 1645
    .line 1646
    move-result-object v0

    .line 1647
    const/16 v1, 0x8a

    .line 1648
    .line 1649
    invoke-interface {v0, v7, v6, v1, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1650
    .line 1651
    .line 1652
    move-result-object v0

    .line 1653
    check-cast v0, Lxhd;

    .line 1654
    .line 1655
    invoke-interface {v0, v11}, Lxhd;->t(Ljava/lang/String;)V

    .line 1656
    .line 1657
    .line 1658
    goto/16 :goto_4

    .line 1659
    .line 1660
    :cond_35
    iget-object v0, v0, Lrln;->g:Lrlm;

    .line 1661
    .line 1662
    aget-object v2, p2, v4

    .line 1663
    .line 1664
    check-cast v2, Landroid/view/inputmethod/EditorInfo;

    .line 1665
    .line 1666
    aget-object v2, p2, v3

    .line 1667
    .line 1668
    check-cast v2, Lpgo;

    .line 1669
    .line 1670
    check-cast v1, Ljava/lang/Number;

    .line 1671
    .line 1672
    invoke-virtual {v1}, Ljava/lang/Number;->intValue()I

    .line 1673
    .line 1674
    .line 1675
    aget-object v1, p2, v12

    .line 1676
    .line 1677
    check-cast v1, Ljava/lang/Number;

    .line 1678
    .line 1679
    invoke-virtual {v1}, Ljava/lang/Number;->intValue()I

    .line 1680
    .line 1681
    .line 1682
    iget-object v1, v0, Lrlm;->a:Lqia;

    .line 1683
    .line 1684
    check-cast v1, Lqhj;

    .line 1685
    .line 1686
    iget-wide v4, v1, Lqhj;->c:J

    .line 1687
    .line 1688
    iput-wide v4, v0, Lrlm;->d:J

    .line 1689
    .line 1690
    iget-wide v6, v0, Lrlm;->e:J

    .line 1691
    .line 1692
    sub-long/2addr v4, v6

    .line 1693
    const-wide/16 v6, 0x7d0

    .line 1694
    .line 1695
    invoke-static {v6, v7, v4, v5}, Ljava/lang/Math;->min(JJ)J

    .line 1696
    .line 1697
    .line 1698
    move-result-wide v4

    .line 1699
    iget-object v1, v0, Lrlm;->g:Ljava/lang/String;

    .line 1700
    .line 1701
    if-eqz v1, :cond_36

    .line 1702
    .line 1703
    iget-wide v1, v0, Lrlm;->f:J

    .line 1704
    .line 1705
    add-long/2addr v1, v4

    .line 1706
    iput-wide v1, v0, Lrlm;->f:J

    .line 1707
    .line 1708
    return v3

    .line 1709
    :cond_36
    if-eqz v2, :cond_3c

    .line 1710
    .line 1711
    iget v1, v2, Lpgo;->e:I

    .line 1712
    .line 1713
    if-nez v1, :cond_3c

    .line 1714
    .line 1715
    invoke-virtual {v2}, Lpgo;->toString()Ljava/lang/String;

    .line 1716
    .line 1717
    .line 1718
    move-result-object v1

    .line 1719
    iput-object v1, v0, Lrlm;->g:Ljava/lang/String;

    .line 1720
    .line 1721
    goto :goto_5

    .line 1722
    :cond_37
    sget-object v2, Lrlj;->h:Lrlj;

    .line 1723
    .line 1724
    if-ne v2, v1, :cond_38

    .line 1725
    .line 1726
    iget-object v0, v0, Lrln;->g:Lrlm;

    .line 1727
    .line 1728
    iget-wide v1, v0, Lrlm;->j:J

    .line 1729
    .line 1730
    cmp-long v4, v1, v16

    .line 1731
    .line 1732
    if-lez v4, :cond_3c

    .line 1733
    .line 1734
    iget-object v4, v0, Lrlm;->a:Lqia;

    .line 1735
    .line 1736
    check-cast v4, Lqhj;

    .line 1737
    .line 1738
    iget-wide v4, v4, Lqhj;->c:J

    .line 1739
    .line 1740
    sub-long/2addr v4, v1

    .line 1741
    iget-object v0, v0, Lrlm;->b:Lqhs;

    .line 1742
    .line 1743
    const-wide/32 v1, 0x493e0

    .line 1744
    .line 1745
    .line 1746
    invoke-static {v1, v2, v4, v5}, Ljava/lang/Math;->min(JJ)J

    .line 1747
    .line 1748
    .line 1749
    move-result-wide v1

    .line 1750
    const-string v4, "Scribe.writing-interval"

    .line 1751
    .line 1752
    invoke-interface {v0, v4, v1, v2}, Lqhs;->e(Ljava/lang/String;J)V

    .line 1753
    .line 1754
    .line 1755
    goto :goto_5

    .line 1756
    :cond_38
    sget-object v2, Lrlj;->i:Lrlj;

    .line 1757
    .line 1758
    if-ne v2, v1, :cond_39

    .line 1759
    .line 1760
    iget-object v0, v0, Lrln;->g:Lrlm;

    .line 1761
    .line 1762
    iget-object v1, v0, Lrlm;->a:Lqia;

    .line 1763
    .line 1764
    check-cast v1, Lqhj;

    .line 1765
    .line 1766
    iget-wide v1, v1, Lqhj;->c:J

    .line 1767
    .line 1768
    iput-wide v1, v0, Lrlm;->j:J

    .line 1769
    .line 1770
    goto :goto_5

    .line 1771
    :cond_39
    sget-object v2, Lrlj;->g:Lrlj;

    .line 1772
    .line 1773
    if-ne v2, v1, :cond_3b

    .line 1774
    .line 1775
    aget-object v1, p2, v4

    .line 1776
    .line 1777
    if-nez v1, :cond_3a

    .line 1778
    .line 1779
    sget-object v0, Lrln;->f:Lxhg;

    .line 1780
    .line 1781
    sget-object v1, Lood;->a:Lood;

    .line 1782
    .line 1783
    invoke-virtual {v0, v1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 1784
    .line 1785
    .line 1786
    move-result-object v0

    .line 1787
    const/16 v1, 0x97

    .line 1788
    .line 1789
    invoke-interface {v0, v7, v6, v1, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1790
    .line 1791
    .line 1792
    move-result-object v0

    .line 1793
    check-cast v0, Lxhd;

    .line 1794
    .line 1795
    invoke-interface {v0, v5}, Lxhd;->t(Ljava/lang/String;)V

    .line 1796
    .line 1797
    .line 1798
    goto :goto_4

    .line 1799
    :cond_3a
    iget-object v0, v0, Lrln;->g:Lrlm;

    .line 1800
    .line 1801
    check-cast v1, Ljava/lang/Boolean;

    .line 1802
    .line 1803
    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 1804
    .line 1805
    .line 1806
    move-result v1

    .line 1807
    iget-object v0, v0, Lrlm;->b:Lqhs;

    .line 1808
    .line 1809
    const-string v2, "Scribe.TextInputSession"

    .line 1810
    .line 1811
    invoke-interface {v0, v2, v1}, Lqhs;->b(Ljava/lang/String;Z)V

    .line 1812
    .line 1813
    .line 1814
    goto :goto_5

    .line 1815
    :cond_3b
    sget-object v0, Lrln;->f:Lxhg;

    .line 1816
    .line 1817
    sget-object v2, Lood;->a:Lood;

    .line 1818
    .line 1819
    invoke-virtual {v0, v2}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 1820
    .line 1821
    .line 1822
    move-result-object v0

    .line 1823
    const/16 v2, 0x9d

    .line 1824
    .line 1825
    invoke-interface {v0, v7, v6, v2, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1826
    .line 1827
    .line 1828
    move-result-object v0

    .line 1829
    check-cast v0, Lxhd;

    .line 1830
    .line 1831
    const-string v2, "unhandled metricsType: %s"

    .line 1832
    .line 1833
    invoke-interface {v0, v2, v1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 1834
    .line 1835
    .line 1836
    :goto_4
    move v3, v4

    .line 1837
    :cond_3c
    :goto_5
    return v3
.end method
