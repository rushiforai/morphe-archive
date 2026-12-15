.class public final Laclc;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field static final a:Labyy;


# instance fields
.field final b:Ljava/lang/Long;

.field final c:Ljava/lang/Boolean;

.field final d:Ljava/lang/Integer;

.field final e:Ljava/lang/Integer;

.field final f:Lacnl;

.field final g:Lacjd;


# direct methods
.method static constructor <clinit>()V
    .locals 3

    .line 1
    new-instance v0, Labyy;

    .line 2
    .line 3
    const-string v1, "io.grpc.internal.ManagedChannelServiceConfig.MethodInfo"

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    invoke-direct {v0, v1, v2}, Labyy;-><init>(Ljava/lang/String;Ljava/lang/Object;)V

    .line 7
    .line 8
    .line 9
    sput-object v0, Laclc;->a:Labyy;

    .line 10
    .line 11
    return-void
.end method

.method public constructor <init>(Ljava/util/Map;Z)V
    .locals 27

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 6
    .line 7
    .line 8
    const-string v2, "timeout"

    .line 9
    .line 10
    invoke-static {v1, v2}, Lacfm;->g(Ljava/util/Map;Ljava/lang/String;)Ljava/lang/Long;

    .line 11
    .line 12
    .line 13
    move-result-object v2

    .line 14
    iput-object v2, v0, Laclc;->b:Ljava/lang/Long;

    .line 15
    .line 16
    const-string v2, "waitForReady"

    .line 17
    .line 18
    invoke-static {v1, v2}, Lacfm;->d(Ljava/util/Map;Ljava/lang/String;)Ljava/lang/Boolean;

    .line 19
    .line 20
    .line 21
    move-result-object v2

    .line 22
    iput-object v2, v0, Laclc;->c:Ljava/lang/Boolean;

    .line 23
    .line 24
    const-string v2, "maxResponseMessageBytes"

    .line 25
    .line 26
    invoke-static {v1, v2}, Lacfm;->f(Ljava/util/Map;Ljava/lang/String;)Ljava/lang/Integer;

    .line 27
    .line 28
    .line 29
    move-result-object v2

    .line 30
    iput-object v2, v0, Laclc;->d:Ljava/lang/Integer;

    .line 31
    .line 32
    if-eqz v2, :cond_0

    .line 33
    .line 34
    invoke-virtual {v2}, Ljava/lang/Integer;->intValue()I

    .line 35
    .line 36
    .line 37
    move-result v3

    .line 38
    not-int v3, v3

    .line 39
    ushr-int/lit8 v3, v3, 0x1f

    .line 40
    .line 41
    const-string v4, "maxInboundMessageSize %s exceeds bounds"

    .line 42
    .line 43
    invoke-static {v3, v4, v2}, Lwcs;->bm(ZLjava/lang/String;Ljava/lang/Object;)V

    .line 44
    .line 45
    .line 46
    :cond_0
    const-string v2, "maxRequestMessageBytes"

    .line 47
    .line 48
    invoke-static {v1, v2}, Lacfm;->f(Ljava/util/Map;Ljava/lang/String;)Ljava/lang/Integer;

    .line 49
    .line 50
    .line 51
    move-result-object v2

    .line 52
    iput-object v2, v0, Laclc;->e:Ljava/lang/Integer;

    .line 53
    .line 54
    if-eqz v2, :cond_1

    .line 55
    .line 56
    invoke-virtual {v2}, Ljava/lang/Integer;->intValue()I

    .line 57
    .line 58
    .line 59
    move-result v3

    .line 60
    not-int v3, v3

    .line 61
    ushr-int/lit8 v3, v3, 0x1f

    .line 62
    .line 63
    const-string v4, "maxOutboundMessageSize %s exceeds bounds"

    .line 64
    .line 65
    invoke-static {v3, v4, v2}, Lwcs;->bm(ZLjava/lang/String;Ljava/lang/Object;)V

    .line 66
    .line 67
    .line 68
    :cond_1
    if-eqz p2, :cond_2

    .line 69
    .line 70
    const-string v3, "retryPolicy"

    .line 71
    .line 72
    invoke-static {v1, v3}, Lacfm;->l(Ljava/util/Map;Ljava/lang/String;)Ljava/util/Map;

    .line 73
    .line 74
    .line 75
    move-result-object v3

    .line 76
    goto :goto_0

    .line 77
    :cond_2
    const/4 v3, 0x0

    .line 78
    :goto_0
    const-string v4, "%s must not contain OK"

    .line 79
    .line 80
    const/4 v5, 0x5

    .line 81
    const-string v6, "maxAttempts must be greater than 1: %s"

    .line 82
    .line 83
    const/4 v7, 0x2

    .line 84
    const-string v8, "maxAttempts cannot be empty"

    .line 85
    .line 86
    const-string v9, "maxAttempts"

    .line 87
    .line 88
    if-nez v3, :cond_3

    .line 89
    .line 90
    const/4 v14, 0x0

    .line 91
    const-wide/16 v24, 0x0

    .line 92
    .line 93
    const/16 v26, 0x1

    .line 94
    .line 95
    goto/16 :goto_8

    .line 96
    .line 97
    :cond_3
    invoke-static {v3, v9}, Lacfm;->f(Ljava/util/Map;Ljava/lang/String;)Ljava/lang/Integer;

    .line 98
    .line 99
    .line 100
    move-result-object v14

    .line 101
    invoke-static {v14, v8}, Lwcs;->bB(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 102
    .line 103
    .line 104
    invoke-virtual {v14}, Ljava/lang/Integer;->intValue()I

    .line 105
    .line 106
    .line 107
    move-result v14

    .line 108
    if-lt v14, v7, :cond_4

    .line 109
    .line 110
    const/4 v15, 0x1

    .line 111
    goto :goto_1

    .line 112
    :cond_4
    const/4 v15, 0x0

    .line 113
    :goto_1
    invoke-static {v15, v6, v14}, Lwcs;->bk(ZLjava/lang/String;I)V

    .line 114
    .line 115
    .line 116
    invoke-static {v14, v5}, Ljava/lang/Math;->min(II)I

    .line 117
    .line 118
    .line 119
    move-result v15

    .line 120
    const-string v14, "initialBackoff"

    .line 121
    .line 122
    invoke-static {v3, v14}, Lacfm;->g(Ljava/util/Map;Ljava/lang/String;)Ljava/lang/Long;

    .line 123
    .line 124
    .line 125
    move-result-object v14

    .line 126
    const-string v2, "initialBackoff cannot be empty"

    .line 127
    .line 128
    invoke-static {v14, v2}, Lwcs;->bB(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 129
    .line 130
    .line 131
    const-wide/16 v24, 0x0

    .line 132
    .line 133
    invoke-virtual {v14}, Ljava/lang/Long;->longValue()J

    .line 134
    .line 135
    .line 136
    move-result-wide v10

    .line 137
    cmp-long v2, v10, v24

    .line 138
    .line 139
    if-lez v2, :cond_5

    .line 140
    .line 141
    const/4 v2, 0x1

    .line 142
    goto :goto_2

    .line 143
    :cond_5
    const/4 v2, 0x0

    .line 144
    :goto_2
    const-string v14, "initialBackoffNanos must be greater than 0: %s"

    .line 145
    .line 146
    invoke-static {v2, v14, v10, v11}, Lwcs;->bl(ZLjava/lang/String;J)V

    .line 147
    .line 148
    .line 149
    const-string v2, "maxBackoff"

    .line 150
    .line 151
    invoke-static {v3, v2}, Lacfm;->g(Ljava/util/Map;Ljava/lang/String;)Ljava/lang/Long;

    .line 152
    .line 153
    .line 154
    move-result-object v2

    .line 155
    const-string v14, "maxBackoff cannot be empty"

    .line 156
    .line 157
    invoke-static {v2, v14}, Lwcs;->bB(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 158
    .line 159
    .line 160
    const/16 v26, 0x1

    .line 161
    .line 162
    invoke-virtual {v2}, Ljava/lang/Long;->longValue()J

    .line 163
    .line 164
    .line 165
    move-result-wide v12

    .line 166
    cmp-long v2, v12, v24

    .line 167
    .line 168
    if-lez v2, :cond_6

    .line 169
    .line 170
    move/from16 v2, v26

    .line 171
    .line 172
    goto :goto_3

    .line 173
    :cond_6
    const/4 v2, 0x0

    .line 174
    :goto_3
    const-string v14, "maxBackoff must be greater than 0: %s"

    .line 175
    .line 176
    invoke-static {v2, v14, v12, v13}, Lwcs;->bl(ZLjava/lang/String;J)V

    .line 177
    .line 178
    .line 179
    const-string v2, "backoffMultiplier"

    .line 180
    .line 181
    invoke-static {v3, v2}, Lacfm;->e(Ljava/util/Map;Ljava/lang/String;)Ljava/lang/Double;

    .line 182
    .line 183
    .line 184
    move-result-object v2

    .line 185
    const-string v14, "backoffMultiplier cannot be empty"

    .line 186
    .line 187
    invoke-static {v2, v14}, Lwcs;->bB(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 188
    .line 189
    .line 190
    invoke-virtual {v2}, Ljava/lang/Double;->doubleValue()D

    .line 191
    .line 192
    .line 193
    move-result-wide v20

    .line 194
    const-wide/16 v16, 0x0

    .line 195
    .line 196
    cmpl-double v14, v20, v16

    .line 197
    .line 198
    if-lez v14, :cond_7

    .line 199
    .line 200
    move/from16 v14, v26

    .line 201
    .line 202
    goto :goto_4

    .line 203
    :cond_7
    const/4 v14, 0x0

    .line 204
    :goto_4
    const-string v5, "backoffMultiplier must be greater than 0: %s"

    .line 205
    .line 206
    invoke-static {v14, v5, v2}, Lwcs;->bm(ZLjava/lang/String;Ljava/lang/Object;)V

    .line 207
    .line 208
    .line 209
    const-string v2, "perAttemptRecvTimeout"

    .line 210
    .line 211
    invoke-static {v3, v2}, Lacfm;->g(Ljava/util/Map;Ljava/lang/String;)Ljava/lang/Long;

    .line 212
    .line 213
    .line 214
    move-result-object v2

    .line 215
    if-eqz v2, :cond_8

    .line 216
    .line 217
    invoke-virtual {v2}, Ljava/lang/Long;->longValue()J

    .line 218
    .line 219
    .line 220
    move-result-wide v16

    .line 221
    cmp-long v5, v16, v24

    .line 222
    .line 223
    if-gez v5, :cond_8

    .line 224
    .line 225
    const/4 v5, 0x0

    .line 226
    goto :goto_5

    .line 227
    :cond_8
    move/from16 v5, v26

    .line 228
    .line 229
    :goto_5
    const-string v14, "perAttemptRecvTimeout cannot be negative: %s"

    .line 230
    .line 231
    invoke-static {v5, v14, v2}, Lwcs;->bm(ZLjava/lang/String;Ljava/lang/Object;)V

    .line 232
    .line 233
    .line 234
    const-string v5, "retryableStatusCodes"

    .line 235
    .line 236
    invoke-static {v3, v5}, Lacnw;->a(Ljava/util/Map;Ljava/lang/String;)Ljava/util/Set;

    .line 237
    .line 238
    .line 239
    move-result-object v3

    .line 240
    if-eqz v3, :cond_9

    .line 241
    .line 242
    move/from16 v14, v26

    .line 243
    .line 244
    goto :goto_6

    .line 245
    :cond_9
    const/4 v14, 0x0

    .line 246
    :goto_6
    const-string v7, "%s is required in retry policy"

    .line 247
    .line 248
    invoke-static {v14, v7, v5}, Lwcs;->aZ(ZLjava/lang/String;Ljava/lang/Object;)V

    .line 249
    .line 250
    .line 251
    sget-object v7, Lacdd;->a:Lacdd;

    .line 252
    .line 253
    invoke-interface {v3, v7}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 254
    .line 255
    .line 256
    move-result v7

    .line 257
    xor-int/lit8 v7, v7, 0x1

    .line 258
    .line 259
    invoke-static {v7, v4, v5}, Lwcs;->aZ(ZLjava/lang/String;Ljava/lang/Object;)V

    .line 260
    .line 261
    .line 262
    if-nez v2, :cond_a

    .line 263
    .line 264
    invoke-interface {v3}, Ljava/util/Set;->isEmpty()Z

    .line 265
    .line 266
    .line 267
    move-result v5

    .line 268
    if-eqz v5, :cond_a

    .line 269
    .line 270
    const/4 v5, 0x0

    .line 271
    goto :goto_7

    .line 272
    :cond_a
    move/from16 v5, v26

    .line 273
    .line 274
    :goto_7
    const-string v7, "retryableStatusCodes cannot be empty without perAttemptRecvTimeout"

    .line 275
    .line 276
    invoke-static {v5, v7}, Lwcs;->bi(ZLjava/lang/Object;)V

    .line 277
    .line 278
    .line 279
    new-instance v14, Lacnl;

    .line 280
    .line 281
    move-object/from16 v22, v2

    .line 282
    .line 283
    move-object/from16 v23, v3

    .line 284
    .line 285
    move-wide/from16 v16, v10

    .line 286
    .line 287
    move-wide/from16 v18, v12

    .line 288
    .line 289
    invoke-direct/range {v14 .. v23}, Lacnl;-><init>(IJJDLjava/lang/Long;Ljava/util/Set;)V

    .line 290
    .line 291
    .line 292
    :goto_8
    iput-object v14, v0, Laclc;->f:Lacnl;

    .line 293
    .line 294
    if-eqz p2, :cond_b

    .line 295
    .line 296
    const-string v2, "hedgingPolicy"

    .line 297
    .line 298
    invoke-static {v1, v2}, Lacfm;->l(Ljava/util/Map;Ljava/lang/String;)Ljava/util/Map;

    .line 299
    .line 300
    .line 301
    move-result-object v1

    .line 302
    goto :goto_9

    .line 303
    :cond_b
    const/4 v1, 0x0

    .line 304
    :goto_9
    if-nez v1, :cond_c

    .line 305
    .line 306
    const/4 v2, 0x0

    .line 307
    goto :goto_c

    .line 308
    :cond_c
    invoke-static {v1, v9}, Lacfm;->f(Ljava/util/Map;Ljava/lang/String;)Ljava/lang/Integer;

    .line 309
    .line 310
    .line 311
    move-result-object v2

    .line 312
    invoke-static {v2, v8}, Lwcs;->bB(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 313
    .line 314
    .line 315
    invoke-virtual {v2}, Ljava/lang/Integer;->intValue()I

    .line 316
    .line 317
    .line 318
    move-result v2

    .line 319
    const/4 v3, 0x2

    .line 320
    if-lt v2, v3, :cond_d

    .line 321
    .line 322
    move/from16 v12, v26

    .line 323
    .line 324
    goto :goto_a

    .line 325
    :cond_d
    const/4 v12, 0x0

    .line 326
    :goto_a
    invoke-static {v12, v6, v2}, Lwcs;->bk(ZLjava/lang/String;I)V

    .line 327
    .line 328
    .line 329
    const/4 v3, 0x5

    .line 330
    invoke-static {v2, v3}, Ljava/lang/Math;->min(II)I

    .line 331
    .line 332
    .line 333
    move-result v2

    .line 334
    const-string v3, "hedgingDelay"

    .line 335
    .line 336
    invoke-static {v1, v3}, Lacfm;->g(Ljava/util/Map;Ljava/lang/String;)Ljava/lang/Long;

    .line 337
    .line 338
    .line 339
    move-result-object v3

    .line 340
    const-string v5, "hedgingDelay cannot be empty"

    .line 341
    .line 342
    invoke-static {v3, v5}, Lwcs;->bB(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 343
    .line 344
    .line 345
    invoke-virtual {v3}, Ljava/lang/Long;->longValue()J

    .line 346
    .line 347
    .line 348
    move-result-wide v5

    .line 349
    cmp-long v3, v5, v24

    .line 350
    .line 351
    not-int v3, v3

    .line 352
    ushr-int/lit8 v3, v3, 0x1f

    .line 353
    .line 354
    const-string v7, "hedgingDelay must not be negative: %s"

    .line 355
    .line 356
    invoke-static {v3, v7, v5, v6}, Lwcs;->bl(ZLjava/lang/String;J)V

    .line 357
    .line 358
    .line 359
    new-instance v3, Lacjd;

    .line 360
    .line 361
    const-string v7, "nonFatalStatusCodes"

    .line 362
    .line 363
    invoke-static {v1, v7}, Lacnw;->a(Ljava/util/Map;Ljava/lang/String;)Ljava/util/Set;

    .line 364
    .line 365
    .line 366
    move-result-object v1

    .line 367
    if-nez v1, :cond_e

    .line 368
    .line 369
    const-class v1, Lacdd;

    .line 370
    .line 371
    invoke-static {v1}, Ljava/util/EnumSet;->noneOf(Ljava/lang/Class;)Ljava/util/EnumSet;

    .line 372
    .line 373
    .line 374
    move-result-object v1

    .line 375
    invoke-static {v1}, Lj$/util/DesugarCollections;->unmodifiableSet(Ljava/util/Set;)Ljava/util/Set;

    .line 376
    .line 377
    .line 378
    move-result-object v1

    .line 379
    goto :goto_b

    .line 380
    :cond_e
    sget-object v8, Lacdd;->a:Lacdd;

    .line 381
    .line 382
    invoke-interface {v1, v8}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 383
    .line 384
    .line 385
    move-result v8

    .line 386
    xor-int/lit8 v8, v8, 0x1

    .line 387
    .line 388
    invoke-static {v8, v4, v7}, Lwcs;->aZ(ZLjava/lang/String;Ljava/lang/Object;)V

    .line 389
    .line 390
    .line 391
    :goto_b
    invoke-direct {v3, v2, v5, v6, v1}, Lacjd;-><init>(IJLjava/util/Set;)V

    .line 392
    .line 393
    .line 394
    move-object v2, v3

    .line 395
    :goto_c
    iput-object v2, v0, Laclc;->g:Lacjd;

    .line 396
    .line 397
    return-void
.end method


# virtual methods
.method public final equals(Ljava/lang/Object;)Z
    .locals 3

    .line 1
    instance-of v0, p1, Laclc;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    check-cast p1, Laclc;

    .line 7
    .line 8
    iget-object v0, p0, Laclc;->b:Ljava/lang/Long;

    .line 9
    .line 10
    iget-object v2, p1, Laclc;->b:Ljava/lang/Long;

    .line 11
    .line 12
    invoke-static {v0, v2}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 13
    .line 14
    .line 15
    move-result v0

    .line 16
    if-eqz v0, :cond_0

    .line 17
    .line 18
    iget-object v0, p0, Laclc;->c:Ljava/lang/Boolean;

    .line 19
    .line 20
    iget-object v2, p1, Laclc;->c:Ljava/lang/Boolean;

    .line 21
    .line 22
    invoke-static {v0, v2}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 23
    .line 24
    .line 25
    move-result v0

    .line 26
    if-eqz v0, :cond_0

    .line 27
    .line 28
    iget-object v0, p0, Laclc;->d:Ljava/lang/Integer;

    .line 29
    .line 30
    iget-object v2, p1, Laclc;->d:Ljava/lang/Integer;

    .line 31
    .line 32
    invoke-static {v0, v2}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 33
    .line 34
    .line 35
    move-result v0

    .line 36
    if-eqz v0, :cond_0

    .line 37
    .line 38
    iget-object v0, p0, Laclc;->e:Ljava/lang/Integer;

    .line 39
    .line 40
    iget-object v2, p1, Laclc;->e:Ljava/lang/Integer;

    .line 41
    .line 42
    invoke-static {v0, v2}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 43
    .line 44
    .line 45
    move-result v0

    .line 46
    if-eqz v0, :cond_0

    .line 47
    .line 48
    iget-object v0, p0, Laclc;->f:Lacnl;

    .line 49
    .line 50
    iget-object v2, p1, Laclc;->f:Lacnl;

    .line 51
    .line 52
    invoke-static {v0, v2}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 53
    .line 54
    .line 55
    move-result v0

    .line 56
    if-eqz v0, :cond_0

    .line 57
    .line 58
    iget-object p0, p0, Laclc;->g:Lacjd;

    .line 59
    .line 60
    iget-object p1, p1, Laclc;->g:Lacjd;

    .line 61
    .line 62
    invoke-static {p0, p1}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 63
    .line 64
    .line 65
    move-result p0

    .line 66
    if-eqz p0, :cond_0

    .line 67
    .line 68
    const/4 v1, 0x1

    .line 69
    :cond_0
    return v1
.end method

.method public final hashCode()I
    .locals 7

    .line 1
    iget-object v0, p0, Laclc;->b:Ljava/lang/Long;

    .line 2
    .line 3
    iget-object v1, p0, Laclc;->c:Ljava/lang/Boolean;

    .line 4
    .line 5
    iget-object v2, p0, Laclc;->d:Ljava/lang/Integer;

    .line 6
    .line 7
    iget-object v3, p0, Laclc;->e:Ljava/lang/Integer;

    .line 8
    .line 9
    iget-object v4, p0, Laclc;->f:Lacnl;

    .line 10
    .line 11
    iget-object p0, p0, Laclc;->g:Lacjd;

    .line 12
    .line 13
    const/4 v5, 0x6

    .line 14
    new-array v5, v5, [Ljava/lang/Object;

    .line 15
    .line 16
    const/4 v6, 0x0

    .line 17
    aput-object v0, v5, v6

    .line 18
    .line 19
    const/4 v0, 0x1

    .line 20
    aput-object v1, v5, v0

    .line 21
    .line 22
    const/4 v0, 0x2

    .line 23
    aput-object v2, v5, v0

    .line 24
    .line 25
    const/4 v0, 0x3

    .line 26
    aput-object v3, v5, v0

    .line 27
    .line 28
    const/4 v0, 0x4

    .line 29
    aput-object v4, v5, v0

    .line 30
    .line 31
    const/4 v0, 0x5

    .line 32
    aput-object p0, v5, v0

    .line 33
    .line 34
    invoke-static {v5}, Lj$/util/Objects;->hash([Ljava/lang/Object;)I

    .line 35
    .line 36
    .line 37
    move-result p0

    .line 38
    return p0
.end method

.method public final toString()Ljava/lang/String;
    .locals 3

    .line 1
    invoke-static {p0}, Lwcs;->bI(Ljava/lang/Object;)Lwrj;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    const-string v1, "timeoutNanos"

    .line 6
    .line 7
    iget-object v2, p0, Laclc;->b:Ljava/lang/Long;

    .line 8
    .line 9
    invoke-virtual {v0, v1, v2}, Lwrj;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 10
    .line 11
    .line 12
    const-string v1, "waitForReady"

    .line 13
    .line 14
    iget-object v2, p0, Laclc;->c:Ljava/lang/Boolean;

    .line 15
    .line 16
    invoke-virtual {v0, v1, v2}, Lwrj;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 17
    .line 18
    .line 19
    const-string v1, "maxInboundMessageSize"

    .line 20
    .line 21
    iget-object v2, p0, Laclc;->d:Ljava/lang/Integer;

    .line 22
    .line 23
    invoke-virtual {v0, v1, v2}, Lwrj;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 24
    .line 25
    .line 26
    const-string v1, "maxOutboundMessageSize"

    .line 27
    .line 28
    iget-object v2, p0, Laclc;->e:Ljava/lang/Integer;

    .line 29
    .line 30
    invoke-virtual {v0, v1, v2}, Lwrj;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 31
    .line 32
    .line 33
    const-string v1, "retryPolicy"

    .line 34
    .line 35
    iget-object v2, p0, Laclc;->f:Lacnl;

    .line 36
    .line 37
    invoke-virtual {v0, v1, v2}, Lwrj;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 38
    .line 39
    .line 40
    const-string v1, "hedgingPolicy"

    .line 41
    .line 42
    iget-object p0, p0, Laclc;->g:Lacjd;

    .line 43
    .line 44
    invoke-virtual {v0, v1, p0}, Lwrj;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 45
    .line 46
    .line 47
    invoke-virtual {v0}, Lwrj;->toString()Ljava/lang/String;

    .line 48
    .line 49
    .line 50
    move-result-object p0

    .line 51
    return-object p0
.end method
