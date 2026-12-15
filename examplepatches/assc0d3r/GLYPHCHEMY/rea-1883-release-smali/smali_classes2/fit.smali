.class final Lfit;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lfis;


# instance fields
.field private final synthetic $cid:I

.field final synthetic a:Lfiu;

.field private final b:[B

.field private final c:Lfib;

.field private final d:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Lfiu;[BLfib;Lkts;I)V
    .locals 0

    .line 18
    iput p5, p0, Lfit;->$cid:I

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Lfit;->a:Lfiu;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p2, p0, Lfit;->b:[B

    iput-object p3, p0, Lfit;->c:Lfib;

    iput-object p4, p0, Lfit;->d:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Lfiu;[B[BLfib;I)V
    .locals 0

    .line 1
    iput p5, p0, Lfit;->$cid:I

    .line 2
    .line 3
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lfit;->a:Lfiu;

    .line 7
    .line 8
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 9
    .line 10
    .line 11
    iput-object p2, p0, Lfit;->b:[B

    .line 12
    .line 13
    iput-object p3, p0, Lfit;->d:Ljava/lang/Object;

    .line 14
    .line 15
    iput-object p4, p0, Lfit;->c:Lfib;

    .line 16
    .line 17
    return-void
.end method


# virtual methods
.method public final a(Lfjh;Lflt;)V
    .locals 14

    .line 1
    move-object/from16 v2, p2

    .line 2
    .line 3
    iget v3, p0, Lfit;->$cid:I

    .line 4
    .line 5
    const/4 v4, 0x2

    .line 6
    const/4 v5, 0x3

    .line 7
    const-string v6, "AgenticDictationExtension.java"

    .line 8
    .line 9
    const-string v7, "execute"

    .line 10
    .line 11
    const/4 v8, 0x1

    .line 12
    const/4 v9, 0x0

    .line 13
    if-eqz v3, :cond_6

    .line 14
    .line 15
    iget-object v3, p0, Lfit;->a:Lfiu;

    .line 16
    .line 17
    iget-object v10, p0, Lfit;->c:Lfib;

    .line 18
    .line 19
    sget-object v11, Lfmg;->d:Lfmg;

    .line 20
    .line 21
    sget-object v12, Lkts;->a:Lkts;

    .line 22
    .line 23
    invoke-virtual {v3, v2, v11, v10, v12}, Lfiu;->A(Lflt;Lfmg;Lfib;Lkts;)V

    .line 24
    .line 25
    .line 26
    sget-object v2, Lfiu;->a:Lxhg;

    .line 27
    .line 28
    invoke-virtual {v2}, Lxgw;->b()Lxhu;

    .line 29
    .line 30
    .line 31
    move-result-object v2

    .line 32
    check-cast v2, Lxhd;

    .line 33
    .line 34
    const-string v11, "com/google/android/apps/inputmethod/libs/agenticdictation/extension/AgenticDictationExtension$ParallelRetryPlan"

    .line 35
    .line 36
    const/16 v13, 0x78a

    .line 37
    .line 38
    invoke-interface {v2, v11, v7, v13, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 39
    .line 40
    .line 41
    move-result-object v2

    .line 42
    check-cast v2, Lxhd;

    .line 43
    .line 44
    iget-object v6, p0, Lfit;->b:[B

    .line 45
    .line 46
    if-eqz v6, :cond_0

    .line 47
    .line 48
    array-length v7, v6

    .line 49
    goto :goto_0

    .line 50
    :cond_0
    move v7, v9

    .line 51
    :goto_0
    iget-object v0, p0, Lfit;->d:Ljava/lang/Object;

    .line 52
    .line 53
    invoke-static {v7}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 54
    .line 55
    .line 56
    move-result-object v7

    .line 57
    if-eqz v0, :cond_1

    .line 58
    .line 59
    move-object v11, v0

    .line 60
    check-cast v11, [B

    .line 61
    .line 62
    array-length v11, v11

    .line 63
    goto :goto_1

    .line 64
    :cond_1
    move v11, v9

    .line 65
    :goto_1
    invoke-static {v11}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 66
    .line 67
    .line 68
    move-result-object v11

    .line 69
    const-string v13, "Retrying parallel batch recognition: retryType=%s, s3AudioLength=%d, liteAudioLength=%d"

    .line 70
    .line 71
    invoke-interface {v2, v13, v10, v7, v11}, Lxhd;->O(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 72
    .line 73
    .line 74
    invoke-virtual {v3, v12}, Lfiu;->u(Lkts;)Landroid/os/Bundle;

    .line 75
    .line 76
    .line 77
    move-result-object v2

    .line 78
    iget-object v7, v3, Lfiu;->v:Lfkz;

    .line 79
    .line 80
    iget-object v3, v3, Lfiu;->l:Ljava/util/concurrent/CopyOnWriteArrayList;

    .line 81
    .line 82
    sget-object v11, Lfib;->c:Lfib;

    .line 83
    .line 84
    invoke-virtual {v3}, Ljava/util/concurrent/CopyOnWriteArrayList;->size()I

    .line 85
    .line 86
    .line 87
    move-result v3

    .line 88
    if-ne v10, v11, :cond_3

    .line 89
    .line 90
    iget-object v10, v7, Lfkz;->c:Lflb;

    .line 91
    .line 92
    if-eqz v10, :cond_2

    .line 93
    .line 94
    iget-object v11, v10, Lflb;->a:Lfla;

    .line 95
    .line 96
    iget-boolean v12, v10, Lflb;->h:Z

    .line 97
    .line 98
    if-nez v12, :cond_2

    .line 99
    .line 100
    iget-boolean v12, v10, Lflb;->f:Z

    .line 101
    .line 102
    if-nez v12, :cond_2

    .line 103
    .line 104
    iget v12, v10, Lflb;->i:I

    .line 105
    .line 106
    if-nez v12, :cond_2

    .line 107
    .line 108
    if-eqz v11, :cond_2

    .line 109
    .line 110
    iget-object v12, v10, Lflb;->j:Laawz;

    .line 111
    .line 112
    iget-object v13, v12, Laawz;->b:Laaxe;

    .line 113
    .line 114
    check-cast v13, Lxsf;

    .line 115
    .line 116
    iget v13, v13, Lxsf;->c:I

    .line 117
    .line 118
    invoke-static {v13}, La;->aC(I)I

    .line 119
    .line 120
    .line 121
    move-result v13

    .line 122
    if-eqz v13, :cond_2

    .line 123
    .line 124
    if-ne v13, v4, :cond_2

    .line 125
    .line 126
    invoke-virtual {v12}, Laawz;->O()V

    .line 127
    .line 128
    .line 129
    iget-object v4, v12, Laawz;->b:Laaxe;

    .line 130
    .line 131
    check-cast v4, Lxsf;

    .line 132
    .line 133
    iput v5, v4, Lxsf;->c:I

    .line 134
    .line 135
    iget v5, v4, Lxsf;->b:I

    .line 136
    .line 137
    or-int/2addr v5, v8

    .line 138
    iput v5, v4, Lxsf;->b:I

    .line 139
    .line 140
    invoke-virtual {v12}, Laawz;->O()V

    .line 141
    .line 142
    .line 143
    iget-object v4, v12, Laawz;->b:Laaxe;

    .line 144
    .line 145
    check-cast v4, Lxsf;

    .line 146
    .line 147
    iget v5, v4, Lxsf;->b:I

    .line 148
    .line 149
    or-int/lit8 v5, v5, 0x4

    .line 150
    .line 151
    iput v5, v4, Lxsf;->b:I

    .line 152
    .line 153
    iput v3, v4, Lxsf;->e:I

    .line 154
    .line 155
    invoke-virtual {v12}, Laawz;->O()V

    .line 156
    .line 157
    .line 158
    iget-object v3, v12, Laawz;->b:Laaxe;

    .line 159
    .line 160
    check-cast v3, Lxsf;

    .line 161
    .line 162
    iget v4, v3, Lxsf;->b:I

    .line 163
    .line 164
    and-int/lit8 v4, v4, -0x3

    .line 165
    .line 166
    iput v4, v3, Lxsf;->b:I

    .line 167
    .line 168
    iput v9, v3, Lxsf;->d:I

    .line 169
    .line 170
    iget-object v3, v11, Lfla;->a:Lsna;

    .line 171
    .line 172
    iput-object v3, v10, Lflb;->c:Lsna;

    .line 173
    .line 174
    iput-boolean v8, v10, Lflb;->b:Z

    .line 175
    .line 176
    const/4 v3, 0x0

    .line 177
    iput-object v3, v10, Lflb;->a:Lfla;

    .line 178
    .line 179
    iput-boolean v9, v10, Lflb;->d:Z

    .line 180
    .line 181
    iput-boolean v9, v10, Lflb;->e:Z

    .line 182
    .line 183
    iget-object v3, v7, Lfkz;->d:Lj$/time/Instant;

    .line 184
    .line 185
    if-nez v3, :cond_5

    .line 186
    .line 187
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 188
    .line 189
    .line 190
    move-result-object v3

    .line 191
    iput-object v3, v7, Lfkz;->d:Lj$/time/Instant;

    .line 192
    .line 193
    goto :goto_2

    .line 194
    :cond_2
    sget-object v3, Lfkz;->a:Lxhg;

    .line 195
    .line 196
    invoke-virtual {v3}, Lxgw;->d()Lxhu;

    .line 197
    .line 198
    .line 199
    move-result-object v3

    .line 200
    check-cast v3, Lxhd;

    .line 201
    .line 202
    const/16 v4, 0x9b

    .line 203
    .line 204
    const-string v5, "JetsonSessionLogger.java"

    .line 205
    .line 206
    const-string v8, "com/google/android/apps/inputmethod/libs/agenticdictation/metrics/JetsonSessionLogger"

    .line 207
    .line 208
    const-string v9, "onParallelRetryStart"

    .line 209
    .line 210
    invoke-interface {v3, v8, v9, v4, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 211
    .line 212
    .line 213
    move-result-object v3

    .line 214
    check-cast v3, Lxhd;

    .line 215
    .line 216
    const-string v4, "No session to continue with the automatic retry."

    .line 217
    .line 218
    invoke-interface {v3, v4}, Lxhd;->t(Ljava/lang/String;)V

    .line 219
    .line 220
    .line 221
    invoke-virtual {v7}, Lfkz;->e()V

    .line 222
    .line 223
    .line 224
    new-instance v10, Lfky;

    .line 225
    .line 226
    invoke-direct {v10}, Ljava/lang/Object;-><init>()V

    .line 227
    .line 228
    .line 229
    goto :goto_2

    .line 230
    :cond_3
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 231
    .line 232
    .line 233
    move-result-object v4

    .line 234
    iput-object v4, v7, Lfkz;->d:Lj$/time/Instant;

    .line 235
    .line 236
    iget-object v4, v7, Lfkz;->b:Lqhw;

    .line 237
    .line 238
    iget-object v5, v7, Lfkz;->f:Lj$/time/Duration;

    .line 239
    .line 240
    new-instance v10, Lflb;

    .line 241
    .line 242
    const/4 v9, 0x5

    .line 243
    invoke-direct {v10, v4, v9, v3}, Lflb;-><init>(Lqhw;II)V

    .line 244
    .line 245
    .line 246
    iput-boolean v8, v10, Lflb;->b:Z

    .line 247
    .line 248
    if-eqz v5, :cond_4

    .line 249
    .line 250
    invoke-virtual {v10, v5}, Lflb;->e(Lj$/time/Duration;)V

    .line 251
    .line 252
    .line 253
    :cond_4
    invoke-virtual {v7, v10}, Lfkz;->i(Lflb;)V

    .line 254
    .line 255
    .line 256
    :cond_5
    :goto_2
    move-object v5, v10

    .line 257
    iget-object v7, p1, Lfjh;->d:Lycf;

    .line 258
    .line 259
    move-object v3, v0

    .line 260
    new-instance v0, Lfkg;

    .line 261
    .line 262
    check-cast v3, [B

    .line 263
    .line 264
    move-object v4, v2

    .line 265
    move-object v2, v6

    .line 266
    const/4 v6, 0x1

    .line 267
    move-object v1, p1

    .line 268
    invoke-direct/range {v0 .. v6}, Lfkg;-><init>(Lfjh;[B[BLjava/lang/Object;Lkti;I)V

    .line 269
    .line 270
    .line 271
    invoke-interface {v7, v0}, Lycf;->execute(Ljava/lang/Runnable;)V

    .line 272
    .line 273
    .line 274
    return-void

    .line 275
    :cond_6
    iget-object v3, p0, Lfit;->d:Ljava/lang/Object;

    .line 276
    .line 277
    sget-object v10, Lkts;->a:Lkts;

    .line 278
    .line 279
    if-eq v3, v10, :cond_7

    .line 280
    .line 281
    sget-object v10, Lfiu;->a:Lxhg;

    .line 282
    .line 283
    invoke-virtual {v10}, Lxgw;->b()Lxhu;

    .line 284
    .line 285
    .line 286
    move-result-object v10

    .line 287
    check-cast v10, Lxhd;

    .line 288
    .line 289
    const-string v11, "com/google/android/apps/inputmethod/libs/agenticdictation/extension/AgenticDictationExtension$SingleRecognizerRetryPlan"

    .line 290
    .line 291
    const/16 v12, 0x7aa

    .line 292
    .line 293
    invoke-interface {v10, v11, v7, v12, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 294
    .line 295
    .line 296
    move-result-object v6

    .line 297
    check-cast v6, Lxhd;

    .line 298
    .line 299
    invoke-static {}, Lrji;->c()Z

    .line 300
    .line 301
    .line 302
    move-result v7

    .line 303
    invoke-static {v7}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 304
    .line 305
    .line 306
    move-result-object v7

    .line 307
    iget-object v10, p0, Lfit;->a:Lfiu;

    .line 308
    .line 309
    invoke-virtual {v10}, Lfiu;->t()I

    .line 310
    .line 311
    .line 312
    move-result v10

    .line 313
    invoke-static {v10}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 314
    .line 315
    .line 316
    move-result-object v10

    .line 317
    sget-object v11, Lndf;->f:Lomh;

    .line 318
    .line 319
    invoke-interface {v11}, Lomh;->g()Ljava/lang/Object;

    .line 320
    .line 321
    .line 322
    move-result-object v11

    .line 323
    const-string v12, "Forcing offline fallback: networkConnected=%b, consecutiveServerRetries=%d, maxServerRetries=%d"

    .line 324
    .line 325
    invoke-interface {v6, v12, v7, v10, v11}, Lxhd;->O(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 326
    .line 327
    .line 328
    :cond_7
    iget-object v6, p0, Lfit;->a:Lfiu;

    .line 329
    .line 330
    iget-object v7, p0, Lfit;->c:Lfib;

    .line 331
    .line 332
    sget-object v10, Lfmg;->e:Lfmg;

    .line 333
    .line 334
    check-cast v3, Lkts;

    .line 335
    .line 336
    invoke-virtual {v6, v2, v10, v7, v3}, Lfiu;->A(Lflt;Lfmg;Lfib;Lkts;)V

    .line 337
    .line 338
    .line 339
    sget-object v2, Lfib;->b:Lfib;

    .line 340
    .line 341
    if-eq v7, v2, :cond_8

    .line 342
    .line 343
    move v8, v9

    .line 344
    :cond_8
    iget-object v2, v6, Lfiu;->l:Ljava/util/concurrent/CopyOnWriteArrayList;

    .line 345
    .line 346
    iget-object v7, v6, Lfiu;->v:Lfkz;

    .line 347
    .line 348
    invoke-virtual {v2}, Ljava/util/concurrent/CopyOnWriteArrayList;->size()I

    .line 349
    .line 350
    .line 351
    move-result v2

    .line 352
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 353
    .line 354
    .line 355
    move-result-object v9

    .line 356
    iput-object v9, v7, Lfkz;->d:Lj$/time/Instant;

    .line 357
    .line 358
    invoke-static {v8}, Lfkz;->a(Z)Lxwq;

    .line 359
    .line 360
    .line 361
    move-result-object v8

    .line 362
    iget-object v9, v7, Lfkz;->f:Lj$/time/Duration;

    .line 363
    .line 364
    new-instance v10, Lflb;

    .line 365
    .line 366
    iget-object v11, v7, Lfkz;->b:Lqhw;

    .line 367
    .line 368
    invoke-direct {v10, v11, v5, v2}, Lflb;-><init>(Lqhw;II)V

    .line 369
    .line 370
    .line 371
    iget-object v2, v10, Lflb;->j:Laawz;

    .line 372
    .line 373
    invoke-virtual {v2}, Laawz;->O()V

    .line 374
    .line 375
    .line 376
    iget-object v2, v2, Laawz;->b:Laaxe;

    .line 377
    .line 378
    check-cast v2, Lxsf;

    .line 379
    .line 380
    sget-object v5, Lxsf;->a:Lxsf;

    .line 381
    .line 382
    iget v5, v8, Lxwq;->q:I

    .line 383
    .line 384
    iput v5, v2, Lxsf;->d:I

    .line 385
    .line 386
    iget v5, v2, Lxsf;->b:I

    .line 387
    .line 388
    or-int/2addr v5, v4

    .line 389
    iput v5, v2, Lxsf;->b:I

    .line 390
    .line 391
    if-eqz v9, :cond_9

    .line 392
    .line 393
    invoke-virtual {v10, v9}, Lflb;->e(Lj$/time/Duration;)V

    .line 394
    .line 395
    .line 396
    :cond_9
    invoke-virtual {v7, v10}, Lfkz;->i(Lflb;)V

    .line 397
    .line 398
    .line 399
    iget-object v2, p0, Lfit;->b:[B

    .line 400
    .line 401
    invoke-virtual {v6, v3}, Lfiu;->u(Lkts;)Landroid/os/Bundle;

    .line 402
    .line 403
    .line 404
    move-result-object v3

    .line 405
    iget-object v6, p1, Lfjh;->d:Lycf;

    .line 406
    .line 407
    new-instance v0, Lfeu;

    .line 408
    .line 409
    const/4 v4, 0x2

    .line 410
    const/4 v5, 0x0

    .line 411
    move-object v1, p1

    .line 412
    invoke-direct/range {v0 .. v5}, Lfeu;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 413
    .line 414
    .line 415
    invoke-interface {v6, v0}, Lycf;->execute(Ljava/lang/Runnable;)V

    .line 416
    .line 417
    .line 418
    return-void
.end method
