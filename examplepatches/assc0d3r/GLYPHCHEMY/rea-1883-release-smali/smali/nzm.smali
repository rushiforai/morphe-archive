.class public final Lnzm;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lqhz;


# static fields
.field static final a:Ljava/util/TimeZone;

.field private static final f:[Lxty;

.field private static final k:[I


# instance fields
.field public final b:Lqzm;

.field public c:Z

.field public d:Z

.field public e:J

.field private final g:Landroid/content/Context;

.field private final h:Lqhs;

.field private final i:Lqia;

.field private final j:Lnch;


# direct methods
.method static constructor <clinit>()V
    .locals 3

    .line 1
    invoke-static {}, Ljava/util/TimeZone;->getDefault()Ljava/util/TimeZone;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    sput-object v0, Lnzm;->a:Ljava/util/TimeZone;

    .line 6
    .line 7
    const/16 v0, 0x9

    .line 8
    .line 9
    const/4 v1, 0x5

    .line 10
    const/4 v2, 0x2

    .line 11
    filled-new-array {v2, v0, v1}, [I

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    sput-object v0, Lnzm;->k:[I

    .line 16
    .line 17
    new-array v0, v2, [Lxty;

    .line 18
    .line 19
    const/4 v1, 0x0

    .line 20
    sget-object v2, Lxty;->b:Lxty;

    .line 21
    .line 22
    aput-object v2, v0, v1

    .line 23
    .line 24
    const/4 v1, 0x1

    .line 25
    sget-object v2, Lxty;->h:Lxty;

    .line 26
    .line 27
    aput-object v2, v0, v1

    .line 28
    .line 29
    sput-object v0, Lnzm;->f:[Lxty;

    .line 30
    .line 31
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lqzm;Lqhs;Lnch;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    invoke-virtual {p1}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 5
    .line 6
    .line 7
    move-result-object p1

    .line 8
    iput-object p1, p0, Lnzm;->g:Landroid/content/Context;

    .line 9
    .line 10
    iput-object p2, p0, Lnzm;->b:Lqzm;

    .line 11
    .line 12
    iput-object p3, p0, Lnzm;->h:Lqhs;

    .line 13
    .line 14
    iput-object p4, p0, Lnzm;->j:Lnch;

    .line 15
    .line 16
    new-instance p1, Lnzn;

    .line 17
    .line 18
    invoke-direct {p1, p0}, Lnzn;-><init>(Lnzm;)V

    .line 19
    .line 20
    .line 21
    iput-object p1, p0, Lnzm;->i:Lqia;

    .line 22
    .line 23
    return-void
.end method


# virtual methods
.method public final synthetic a()V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic b()V
    .locals 0

    .line 1
    return-void
.end method

.method public final c()V
    .locals 25

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    new-instance v1, Lskr;

    .line 4
    .line 5
    iget-object v2, v0, Lnzm;->g:Landroid/content/Context;

    .line 6
    .line 7
    invoke-direct {v1, v2}, Lskr;-><init>(Landroid/content/Context;)V

    .line 8
    .line 9
    .line 10
    sget-object v3, Lxtn;->a:Lxtn;

    .line 11
    .line 12
    invoke-virtual {v3}, Laaxe;->n()Laawz;

    .line 13
    .line 14
    .line 15
    move-result-object v3

    .line 16
    iget-object v4, v0, Lnzm;->b:Lqzm;

    .line 17
    .line 18
    const v5, 0x7f140976

    .line 19
    .line 20
    .line 21
    const/4 v6, 0x0

    .line 22
    invoke-virtual {v4, v5, v6}, Lcgm;->x(IZ)Z

    .line 23
    .line 24
    .line 25
    move-result v5

    .line 26
    invoke-virtual {v3}, Laawz;->O()V

    .line 27
    .line 28
    .line 29
    iget-object v7, v3, Laawz;->b:Laaxe;

    .line 30
    .line 31
    check-cast v7, Lxtn;

    .line 32
    .line 33
    iget v8, v7, Lxtn;->b:I

    .line 34
    .line 35
    const/4 v9, 0x1

    .line 36
    or-int/2addr v8, v9

    .line 37
    iput v8, v7, Lxtn;->b:I

    .line 38
    .line 39
    iput-boolean v5, v7, Lxtn;->c:Z

    .line 40
    .line 41
    invoke-virtual {v1}, Lskr;->q()Z

    .line 42
    .line 43
    .line 44
    move-result v1

    .line 45
    invoke-virtual {v3}, Laawz;->O()V

    .line 46
    .line 47
    .line 48
    iget-object v5, v3, Laawz;->b:Laaxe;

    .line 49
    .line 50
    check-cast v5, Lxtn;

    .line 51
    .line 52
    iget v7, v5, Lxtn;->b:I

    .line 53
    .line 54
    const/4 v8, 0x2

    .line 55
    or-int/2addr v7, v8

    .line 56
    iput v7, v5, Lxtn;->b:I

    .line 57
    .line 58
    iput-boolean v1, v5, Lxtn;->d:Z

    .line 59
    .line 60
    const-string v1, "pref_key_first_periodic_ping"

    .line 61
    .line 62
    const-wide/16 v10, -0x1

    .line 63
    .line 64
    invoke-virtual {v4, v1, v10, v11}, Lcgm;->c(Ljava/lang/String;J)J

    .line 65
    .line 66
    .line 67
    move-result-wide v12

    .line 68
    const-wide/16 v14, 0x0

    .line 69
    .line 70
    cmp-long v5, v12, v14

    .line 71
    .line 72
    const-wide/32 v16, 0x5265c00

    .line 73
    .line 74
    .line 75
    if-gez v5, :cond_0

    .line 76
    .line 77
    iget-wide v12, v0, Lnzm;->e:J

    .line 78
    .line 79
    invoke-virtual {v4, v1, v12, v13}, Lcgm;->h(Ljava/lang/String;J)V

    .line 80
    .line 81
    .line 82
    move v5, v6

    .line 83
    move-wide/from16 v18, v14

    .line 84
    .line 85
    goto :goto_0

    .line 86
    :cond_0
    sget-object v5, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 87
    .line 88
    move-wide/from16 v18, v14

    .line 89
    .line 90
    iget-wide v14, v0, Lnzm;->e:J

    .line 91
    .line 92
    sub-long/2addr v14, v12

    .line 93
    div-long v14, v14, v16

    .line 94
    .line 95
    long-to-int v5, v14

    .line 96
    :goto_0
    invoke-virtual {v3}, Laawz;->O()V

    .line 97
    .line 98
    .line 99
    iget-object v7, v3, Laawz;->b:Laaxe;

    .line 100
    .line 101
    check-cast v7, Lxtn;

    .line 102
    .line 103
    iget v12, v7, Lxtn;->b:I

    .line 104
    .line 105
    const/16 v13, 0x8

    .line 106
    .line 107
    or-int/2addr v12, v13

    .line 108
    iput v12, v7, Lxtn;->b:I

    .line 109
    .line 110
    iput v5, v7, Lxtn;->f:I

    .line 111
    .line 112
    const-string v5, "pref_key_latest_ime_activation_time"

    .line 113
    .line 114
    invoke-virtual {v4, v5, v10, v11}, Lcgm;->c(Ljava/lang/String;J)J

    .line 115
    .line 116
    .line 117
    move-result-wide v14

    .line 118
    cmp-long v7, v14, v18

    .line 119
    .line 120
    if-gez v7, :cond_1

    .line 121
    .line 122
    const/4 v6, -0x1

    .line 123
    goto :goto_1

    .line 124
    :cond_1
    sget-object v7, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 125
    .line 126
    iget-wide v6, v0, Lnzm;->e:J

    .line 127
    .line 128
    sub-long/2addr v6, v14

    .line 129
    div-long v6, v6, v16

    .line 130
    .line 131
    long-to-int v6, v6

    .line 132
    :goto_1
    invoke-virtual {v3}, Laawz;->O()V

    .line 133
    .line 134
    .line 135
    iget-object v7, v3, Laawz;->b:Laaxe;

    .line 136
    .line 137
    check-cast v7, Lxtn;

    .line 138
    .line 139
    iget v14, v7, Lxtn;->b:I

    .line 140
    .line 141
    const/4 v15, 0x4

    .line 142
    or-int/2addr v14, v15

    .line 143
    iput v14, v7, Lxtn;->b:I

    .line 144
    .line 145
    iput v6, v7, Lxtn;->e:I

    .line 146
    .line 147
    iget-boolean v6, v0, Lnzm;->c:Z

    .line 148
    .line 149
    invoke-virtual {v3}, Laawz;->O()V

    .line 150
    .line 151
    .line 152
    iget-object v7, v3, Laawz;->b:Laaxe;

    .line 153
    .line 154
    check-cast v7, Lxtn;

    .line 155
    .line 156
    iget v14, v7, Lxtn;->b:I

    .line 157
    .line 158
    or-int/lit8 v14, v14, 0x10

    .line 159
    .line 160
    iput v14, v7, Lxtn;->b:I

    .line 161
    .line 162
    iput-boolean v6, v7, Lxtn;->g:Z

    .line 163
    .line 164
    invoke-virtual {v4, v5, v10, v11}, Lcgm;->c(Ljava/lang/String;J)J

    .line 165
    .line 166
    .line 167
    move-result-wide v5

    .line 168
    invoke-virtual {v3}, Laawz;->O()V

    .line 169
    .line 170
    .line 171
    iget-object v7, v3, Laawz;->b:Laaxe;

    .line 172
    .line 173
    check-cast v7, Lxtn;

    .line 174
    .line 175
    iget v14, v7, Lxtn;->b:I

    .line 176
    .line 177
    or-int/lit8 v14, v14, 0x20

    .line 178
    .line 179
    iput v14, v7, Lxtn;->b:I

    .line 180
    .line 181
    iput-wide v5, v7, Lxtn;->h:J

    .line 182
    .line 183
    invoke-virtual {v4, v1, v10, v11}, Lcgm;->c(Ljava/lang/String;J)J

    .line 184
    .line 185
    .line 186
    move-result-wide v5

    .line 187
    invoke-virtual {v3}, Laawz;->O()V

    .line 188
    .line 189
    .line 190
    iget-object v1, v3, Laawz;->b:Laaxe;

    .line 191
    .line 192
    check-cast v1, Lxtn;

    .line 193
    .line 194
    iget v7, v1, Lxtn;->b:I

    .line 195
    .line 196
    or-int/lit8 v7, v7, 0x40

    .line 197
    .line 198
    iput v7, v1, Lxtn;->b:I

    .line 199
    .line 200
    iput-wide v5, v1, Lxtn;->i:J

    .line 201
    .line 202
    invoke-static {v2}, Lskm;->d(Landroid/content/Context;)Lj$/time/Instant;

    .line 203
    .line 204
    .line 205
    move-result-object v1

    .line 206
    invoke-virtual {v1}, Lj$/time/Instant;->toEpochMilli()J

    .line 207
    .line 208
    .line 209
    move-result-wide v5

    .line 210
    invoke-virtual {v3}, Laawz;->O()V

    .line 211
    .line 212
    .line 213
    iget-object v1, v3, Laawz;->b:Laaxe;

    .line 214
    .line 215
    check-cast v1, Lxtn;

    .line 216
    .line 217
    iget v7, v1, Lxtn;->b:I

    .line 218
    .line 219
    or-int/lit16 v7, v7, 0x80

    .line 220
    .line 221
    iput v7, v1, Lxtn;->b:I

    .line 222
    .line 223
    iput-wide v5, v1, Lxtn;->j:J

    .line 224
    .line 225
    invoke-static {}, Lpjh;->bc()Lnfp;

    .line 226
    .line 227
    .line 228
    move-result-object v1

    .line 229
    if-eqz v1, :cond_2

    .line 230
    .line 231
    iget-wide v5, v1, Lnfp;->c:J

    .line 232
    .line 233
    goto :goto_2

    .line 234
    :cond_2
    move-wide v5, v10

    .line 235
    :goto_2
    invoke-virtual {v3}, Laawz;->O()V

    .line 236
    .line 237
    .line 238
    iget-object v1, v3, Laawz;->b:Laaxe;

    .line 239
    .line 240
    check-cast v1, Lxtn;

    .line 241
    .line 242
    iget v7, v1, Lxtn;->b:I

    .line 243
    .line 244
    or-int/lit16 v7, v7, 0x100

    .line 245
    .line 246
    iput v7, v1, Lxtn;->b:I

    .line 247
    .line 248
    iput-wide v5, v1, Lxtn;->k:J

    .line 249
    .line 250
    invoke-static {v2}, Lrjw;->b(Landroid/content/Context;)Z

    .line 251
    .line 252
    .line 253
    move-result v1

    .line 254
    invoke-virtual {v3}, Laawz;->O()V

    .line 255
    .line 256
    .line 257
    iget-object v5, v3, Laawz;->b:Laaxe;

    .line 258
    .line 259
    check-cast v5, Lxtn;

    .line 260
    .line 261
    iget v6, v5, Lxtn;->b:I

    .line 262
    .line 263
    or-int/lit16 v6, v6, 0x1000

    .line 264
    .line 265
    iput v6, v5, Lxtn;->b:I

    .line 266
    .line 267
    iput-boolean v1, v5, Lxtn;->p:Z

    .line 268
    .line 269
    const-string v1, "last_stylus_active_timestamp_ms"

    .line 270
    .line 271
    invoke-virtual {v4, v1, v10, v11}, Lcgm;->c(Ljava/lang/String;J)J

    .line 272
    .line 273
    .line 274
    move-result-wide v5

    .line 275
    const-string v1, "last_stylus_disconnect_timestamp_ms"

    .line 276
    .line 277
    invoke-virtual {v4, v1, v10, v11}, Lcgm;->c(Ljava/lang/String;J)J

    .line 278
    .line 279
    .line 280
    move-result-wide v20

    .line 281
    cmp-long v1, v5, v18

    .line 282
    .line 283
    if-lez v1, :cond_4

    .line 284
    .line 285
    sget-object v1, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 286
    .line 287
    const/4 v7, -0x1

    .line 288
    iget-wide v12, v0, Lnzm;->e:J

    .line 289
    .line 290
    sub-long/2addr v12, v5

    .line 291
    div-long v12, v12, v16

    .line 292
    .line 293
    const-wide/16 v22, 0x1

    .line 294
    .line 295
    cmp-long v12, v12, v22

    .line 296
    .line 297
    if-ltz v12, :cond_3

    .line 298
    .line 299
    sget-object v12, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 300
    .line 301
    iget-wide v12, v0, Lnzm;->e:J

    .line 302
    .line 303
    sub-long v12, v12, v20

    .line 304
    .line 305
    div-long v12, v12, v16

    .line 306
    .line 307
    cmp-long v12, v12, v22

    .line 308
    .line 309
    if-ltz v12, :cond_3

    .line 310
    .line 311
    cmp-long v5, v20, v5

    .line 312
    .line 313
    if-gez v5, :cond_5

    .line 314
    .line 315
    :cond_3
    invoke-virtual {v3}, Laawz;->O()V

    .line 316
    .line 317
    .line 318
    iget-object v5, v3, Laawz;->b:Laaxe;

    .line 319
    .line 320
    check-cast v5, Lxtn;

    .line 321
    .line 322
    iget v6, v5, Lxtn;->b:I

    .line 323
    .line 324
    or-int/lit16 v6, v6, 0x2000

    .line 325
    .line 326
    iput v6, v5, Lxtn;->b:I

    .line 327
    .line 328
    iput-boolean v9, v5, Lxtn;->q:Z

    .line 329
    .line 330
    goto :goto_3

    .line 331
    :cond_4
    const/4 v7, -0x1

    .line 332
    :cond_5
    :goto_3
    sget-object v5, Lqvy;->a:Lomh;

    .line 333
    .line 334
    invoke-interface {v5}, Lomh;->g()Ljava/lang/Object;

    .line 335
    .line 336
    .line 337
    move-result-object v5

    .line 338
    check-cast v5, Ljava/lang/Boolean;

    .line 339
    .line 340
    invoke-virtual {v5}, Ljava/lang/Boolean;->booleanValue()Z

    .line 341
    .line 342
    .line 343
    move-result v5

    .line 344
    if-eqz v5, :cond_6

    .line 345
    .line 346
    invoke-static {v2}, Lrfl;->p(Landroid/content/Context;)Z

    .line 347
    .line 348
    .line 349
    move-result v5

    .line 350
    if-eqz v5, :cond_6

    .line 351
    .line 352
    invoke-virtual {v3}, Laawz;->O()V

    .line 353
    .line 354
    .line 355
    iget-object v5, v3, Laawz;->b:Laaxe;

    .line 356
    .line 357
    check-cast v5, Lxtn;

    .line 358
    .line 359
    iget v6, v5, Lxtn;->b:I

    .line 360
    .line 361
    const v12, 0x8000

    .line 362
    .line 363
    .line 364
    or-int/2addr v6, v12

    .line 365
    iput v6, v5, Lxtn;->b:I

    .line 366
    .line 367
    iput-boolean v9, v5, Lxtn;->s:Z

    .line 368
    .line 369
    :cond_6
    const-string v5, "last_federated_task_completed_timestamp"

    .line 370
    .line 371
    invoke-virtual {v4, v5, v10, v11}, Lcgm;->c(Ljava/lang/String;J)J

    .line 372
    .line 373
    .line 374
    move-result-wide v5

    .line 375
    cmp-long v12, v5, v18

    .line 376
    .line 377
    if-lez v12, :cond_7

    .line 378
    .line 379
    invoke-static {v5, v6}, Lj$/time/Instant;->ofEpochMilli(J)Lj$/time/Instant;

    .line 380
    .line 381
    .line 382
    move-result-object v5

    .line 383
    sget-object v6, Lj$/time/temporal/ChronoUnit;->MINUTES:Lj$/time/temporal/ChronoUnit;

    .line 384
    .line 385
    invoke-virtual {v5, v6}, Lj$/time/Instant;->truncatedTo(Lj$/time/temporal/TemporalUnit;)Lj$/time/Instant;

    .line 386
    .line 387
    .line 388
    move-result-object v5

    .line 389
    invoke-virtual {v5}, Lj$/time/Instant;->toEpochMilli()J

    .line 390
    .line 391
    .line 392
    move-result-wide v5

    .line 393
    invoke-virtual {v3}, Laawz;->O()V

    .line 394
    .line 395
    .line 396
    iget-object v12, v3, Laawz;->b:Laaxe;

    .line 397
    .line 398
    check-cast v12, Lxtn;

    .line 399
    .line 400
    iget v13, v12, Lxtn;->b:I

    .line 401
    .line 402
    or-int/lit16 v13, v13, 0x200

    .line 403
    .line 404
    iput v13, v12, Lxtn;->b:I

    .line 405
    .line 406
    iput-wide v5, v12, Lxtn;->l:J

    .line 407
    .line 408
    :cond_7
    const-string v5, "last_voice_dictate_time"

    .line 409
    .line 410
    invoke-virtual {v4, v5, v10, v11}, Lcgm;->c(Ljava/lang/String;J)J

    .line 411
    .line 412
    .line 413
    move-result-wide v5

    .line 414
    cmp-long v12, v5, v18

    .line 415
    .line 416
    if-lez v12, :cond_8

    .line 417
    .line 418
    invoke-virtual {v3}, Laawz;->O()V

    .line 419
    .line 420
    .line 421
    iget-object v12, v3, Laawz;->b:Laaxe;

    .line 422
    .line 423
    check-cast v12, Lxtn;

    .line 424
    .line 425
    iget v13, v12, Lxtn;->b:I

    .line 426
    .line 427
    or-int/lit16 v13, v13, 0x400

    .line 428
    .line 429
    iput v13, v12, Lxtn;->b:I

    .line 430
    .line 431
    iput-wide v5, v12, Lxtn;->m:J

    .line 432
    .line 433
    :cond_8
    const-string v5, "last_voice_toolbar_dictate_time"

    .line 434
    .line 435
    invoke-virtual {v4, v5, v10, v11}, Lcgm;->c(Ljava/lang/String;J)J

    .line 436
    .line 437
    .line 438
    move-result-wide v5

    .line 439
    cmp-long v12, v5, v18

    .line 440
    .line 441
    if-lez v12, :cond_9

    .line 442
    .line 443
    invoke-virtual {v3}, Laawz;->O()V

    .line 444
    .line 445
    .line 446
    iget-object v12, v3, Laawz;->b:Laaxe;

    .line 447
    .line 448
    check-cast v12, Lxtn;

    .line 449
    .line 450
    iget v13, v12, Lxtn;->b:I

    .line 451
    .line 452
    or-int/lit16 v13, v13, 0x800

    .line 453
    .line 454
    iput v13, v12, Lxtn;->b:I

    .line 455
    .line 456
    iput-wide v5, v12, Lxtn;->n:J

    .line 457
    .line 458
    :cond_9
    new-instance v5, Lskr;

    .line 459
    .line 460
    invoke-direct {v5, v2}, Lskr;-><init>(Landroid/content/Context;)V

    .line 461
    .line 462
    .line 463
    const-string v6, "com.google.android.gms"

    .line 464
    .line 465
    const-string v12, ""

    .line 466
    .line 467
    invoke-static {v5, v6, v12}, Lpjw;->a(Lskr;Ljava/lang/String;Ljava/lang/String;)Z

    .line 468
    .line 469
    .line 470
    move-result v5

    .line 471
    invoke-virtual {v3}, Laawz;->O()V

    .line 472
    .line 473
    .line 474
    iget-object v6, v3, Laawz;->b:Laaxe;

    .line 475
    .line 476
    check-cast v6, Lxtn;

    .line 477
    .line 478
    iget v12, v6, Lxtn;->b:I

    .line 479
    .line 480
    or-int/lit16 v12, v12, 0x4000

    .line 481
    .line 482
    iput v12, v6, Lxtn;->b:I

    .line 483
    .line 484
    iput-boolean v5, v6, Lxtn;->r:Z

    .line 485
    .line 486
    const-string v5, "pref_key_referrer_url"

    .line 487
    .line 488
    const/4 v6, 0x0

    .line 489
    invoke-virtual {v4, v5, v6}, Lcgm;->d(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 490
    .line 491
    .line 492
    move-result-object v5

    .line 493
    invoke-static {v5}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 494
    .line 495
    .line 496
    move-result v12

    .line 497
    if-nez v12, :cond_a

    .line 498
    .line 499
    invoke-virtual {v3}, Laawz;->O()V

    .line 500
    .line 501
    .line 502
    iget-object v12, v3, Laawz;->b:Laaxe;

    .line 503
    .line 504
    check-cast v12, Lxtn;

    .line 505
    .line 506
    invoke-static {v5}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 507
    .line 508
    .line 509
    iget v13, v12, Lxtn;->b:I

    .line 510
    .line 511
    const/high16 v14, 0x10000

    .line 512
    .line 513
    or-int/2addr v13, v14

    .line 514
    iput v13, v12, Lxtn;->b:I

    .line 515
    .line 516
    iput-object v5, v12, Lxtn;->t:Ljava/lang/String;

    .line 517
    .line 518
    :cond_a
    sget-object v5, Lnzm;->k:[I

    .line 519
    .line 520
    array-length v12, v5

    .line 521
    const/4 v12, 0x0

    .line 522
    :goto_4
    const/4 v13, 0x3

    .line 523
    if-ge v12, v13, :cond_15

    .line 524
    .line 525
    aget v13, v5, v12

    .line 526
    .line 527
    sget-object v1, Lnzm;->f:[Lxty;

    .line 528
    .line 529
    move-object/from16 v17, v6

    .line 530
    .line 531
    array-length v6, v1

    .line 532
    const/4 v6, 0x0

    .line 533
    :goto_5
    if-ge v6, v8, :cond_14

    .line 534
    .line 535
    move/from16 v20, v7

    .line 536
    .line 537
    aget-object v7, v1, v6

    .line 538
    .line 539
    move/from16 v21, v8

    .line 540
    .line 541
    add-int/lit8 v8, v13, -0x1

    .line 542
    .line 543
    if-eqz v13, :cond_13

    .line 544
    .line 545
    if-eq v8, v9, :cond_d

    .line 546
    .line 547
    if-eq v8, v15, :cond_c

    .line 548
    .line 549
    const/16 v14, 0x8

    .line 550
    .line 551
    const/high16 v22, 0x200000

    .line 552
    .line 553
    if-eq v8, v14, :cond_b

    .line 554
    .line 555
    move/from16 v24, v9

    .line 556
    .line 557
    goto :goto_7

    .line 558
    :cond_b
    const-string v16, "pref_proofread_click_"

    .line 559
    .line 560
    goto :goto_6

    .line 561
    :cond_c
    const/high16 v22, 0x200000

    .line 562
    .line 563
    const-string v16, "pref_proofread_accept_"

    .line 564
    .line 565
    goto :goto_6

    .line 566
    :cond_d
    const/high16 v22, 0x200000

    .line 567
    .line 568
    const-string v16, "pref_proofread_trigger_"

    .line 569
    .line 570
    :goto_6
    move-object/from16 v14, v16

    .line 571
    .line 572
    invoke-virtual {v7}, Lxty;->ordinal()I

    .line 573
    .line 574
    .line 575
    move-result v15

    .line 576
    move/from16 v24, v9

    .line 577
    .line 578
    if-eq v15, v9, :cond_f

    .line 579
    .line 580
    const/4 v9, 0x7

    .line 581
    if-eq v15, v9, :cond_e

    .line 582
    .line 583
    :goto_7
    move-object/from16 v9, v17

    .line 584
    .line 585
    goto :goto_9

    .line 586
    :cond_e
    const-string v9, "kb_"

    .line 587
    .line 588
    goto :goto_8

    .line 589
    :cond_f
    const-string v9, "chip_fix_"

    .line 590
    .line 591
    :goto_8
    invoke-virtual {v14, v9}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 592
    .line 593
    .line 594
    move-result-object v9

    .line 595
    const-string v14, "time"

    .line 596
    .line 597
    invoke-virtual {v9, v14}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 598
    .line 599
    .line 600
    move-result-object v9

    .line 601
    :goto_9
    invoke-static {v9}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 602
    .line 603
    .line 604
    move-result v14

    .line 605
    if-nez v14, :cond_10

    .line 606
    .line 607
    invoke-virtual {v4, v9, v10, v11}, Lcgm;->c(Ljava/lang/String;J)J

    .line 608
    .line 609
    .line 610
    move-result-wide v14

    .line 611
    cmp-long v9, v14, v18

    .line 612
    .line 613
    if-lez v9, :cond_10

    .line 614
    .line 615
    sget-object v9, Lxtz;->a:Lxtz;

    .line 616
    .line 617
    invoke-virtual {v9}, Laaxe;->n()Laawz;

    .line 618
    .line 619
    .line 620
    move-result-object v9

    .line 621
    invoke-virtual {v9}, Laawz;->O()V

    .line 622
    .line 623
    .line 624
    iget-object v10, v9, Laawz;->b:Laaxe;

    .line 625
    .line 626
    check-cast v10, Lxtz;

    .line 627
    .line 628
    iget v7, v7, Lxty;->k:I

    .line 629
    .line 630
    iput v7, v10, Lxtz;->l:I

    .line 631
    .line 632
    iget v7, v10, Lxtz;->b:I

    .line 633
    .line 634
    or-int/lit16 v7, v7, 0x200

    .line 635
    .line 636
    iput v7, v10, Lxtz;->b:I

    .line 637
    .line 638
    invoke-virtual {v9}, Laawz;->O()V

    .line 639
    .line 640
    .line 641
    iget-object v7, v9, Laawz;->b:Laaxe;

    .line 642
    .line 643
    check-cast v7, Lxtz;

    .line 644
    .line 645
    iput v8, v7, Lxtz;->d:I

    .line 646
    .line 647
    iget v8, v7, Lxtz;->b:I

    .line 648
    .line 649
    or-int/lit8 v8, v8, 0x1

    .line 650
    .line 651
    iput v8, v7, Lxtz;->b:I

    .line 652
    .line 653
    invoke-virtual {v9}, Laawz;->O()V

    .line 654
    .line 655
    .line 656
    iget-object v7, v9, Laawz;->b:Laaxe;

    .line 657
    .line 658
    check-cast v7, Lxtz;

    .line 659
    .line 660
    iget v8, v7, Lxtz;->b:I

    .line 661
    .line 662
    or-int v8, v8, v22

    .line 663
    .line 664
    iput v8, v7, Lxtz;->b:I

    .line 665
    .line 666
    iput-wide v14, v7, Lxtz;->x:J

    .line 667
    .line 668
    invoke-virtual {v9}, Laawz;->J()Laaxe;

    .line 669
    .line 670
    .line 671
    move-result-object v7

    .line 672
    check-cast v7, Lxtz;

    .line 673
    .line 674
    goto :goto_a

    .line 675
    :cond_10
    move-object/from16 v7, v17

    .line 676
    .line 677
    :goto_a
    if-eqz v7, :cond_12

    .line 678
    .line 679
    invoke-virtual {v3}, Laawz;->O()V

    .line 680
    .line 681
    .line 682
    iget-object v8, v3, Laawz;->b:Laaxe;

    .line 683
    .line 684
    check-cast v8, Lxtn;

    .line 685
    .line 686
    invoke-static {v7}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 687
    .line 688
    .line 689
    iget-object v9, v8, Lxtn;->o:Laaxu;

    .line 690
    .line 691
    invoke-interface {v9}, Laaxu;->c()Z

    .line 692
    .line 693
    .line 694
    move-result v10

    .line 695
    if-nez v10, :cond_11

    .line 696
    .line 697
    invoke-interface {v9}, Laaxu;->size()I

    .line 698
    .line 699
    .line 700
    move-result v10

    .line 701
    shl-int/lit8 v10, v10, 0x1

    .line 702
    .line 703
    invoke-interface {v9, v10}, Laaxu;->e(I)Laaxu;

    .line 704
    .line 705
    .line 706
    move-result-object v9

    .line 707
    iput-object v9, v8, Lxtn;->o:Laaxu;

    .line 708
    .line 709
    :cond_11
    iget-object v8, v8, Lxtn;->o:Laaxu;

    .line 710
    .line 711
    invoke-interface {v8, v7}, Laaxu;->add(Ljava/lang/Object;)Z

    .line 712
    .line 713
    .line 714
    :cond_12
    add-int/lit8 v6, v6, 0x1

    .line 715
    .line 716
    move/from16 v7, v20

    .line 717
    .line 718
    move/from16 v8, v21

    .line 719
    .line 720
    move/from16 v9, v24

    .line 721
    .line 722
    const-wide/16 v10, -0x1

    .line 723
    .line 724
    const/4 v15, 0x4

    .line 725
    goto/16 :goto_5

    .line 726
    .line 727
    :cond_13
    throw v17

    .line 728
    :cond_14
    add-int/lit8 v12, v12, 0x1

    .line 729
    .line 730
    move-object/from16 v6, v17

    .line 731
    .line 732
    const-wide/16 v10, -0x1

    .line 733
    .line 734
    const/4 v15, 0x4

    .line 735
    goto/16 :goto_4

    .line 736
    .line 737
    :cond_15
    move-object/from16 v17, v6

    .line 738
    .line 739
    move/from16 v20, v7

    .line 740
    .line 741
    move/from16 v21, v8

    .line 742
    .line 743
    move/from16 v24, v9

    .line 744
    .line 745
    const/high16 v22, 0x200000

    .line 746
    .line 747
    sget-object v1, Lxqz;->a:Lxqz;

    .line 748
    .line 749
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 750
    .line 751
    .line 752
    move-result-object v1

    .line 753
    invoke-virtual {v1}, Laawz;->O()V

    .line 754
    .line 755
    .line 756
    iget-object v5, v1, Laawz;->b:Laaxe;

    .line 757
    .line 758
    check-cast v5, Lxqz;

    .line 759
    .line 760
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    .line 761
    .line 762
    .line 763
    move-result-object v3

    .line 764
    check-cast v3, Lxtn;

    .line 765
    .line 766
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 767
    .line 768
    .line 769
    iput-object v3, v5, Lxqz;->U:Lxtn;

    .line 770
    .line 771
    iget v3, v5, Lxqz;->c:I

    .line 772
    .line 773
    const/high16 v6, -0x80000000

    .line 774
    .line 775
    or-int/2addr v3, v6

    .line 776
    iput v3, v5, Lxqz;->c:I

    .line 777
    .line 778
    invoke-static {v2}, Lqjq;->a(Landroid/content/Context;)Lqjq;

    .line 779
    .line 780
    .line 781
    move-result-object v3

    .line 782
    iget-object v3, v3, Lqjq;->b:Lxtr;

    .line 783
    .line 784
    invoke-virtual {v1}, Laawz;->O()V

    .line 785
    .line 786
    .line 787
    iget-object v5, v1, Laawz;->b:Laaxe;

    .line 788
    .line 789
    check-cast v5, Lxqz;

    .line 790
    .line 791
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 792
    .line 793
    .line 794
    iput-object v3, v5, Lxqz;->E:Lxtr;

    .line 795
    .line 796
    iget v3, v5, Lxqz;->b:I

    .line 797
    .line 798
    const/high16 v6, 0x40000000    # 2.0f

    .line 799
    .line 800
    or-int/2addr v3, v6

    .line 801
    iput v3, v5, Lxqz;->b:I

    .line 802
    .line 803
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 804
    .line 805
    .line 806
    move-result-object v3

    .line 807
    const-class v5, Lphf;

    .line 808
    .line 809
    invoke-virtual {v3, v5}, Lqpm;->b(Ljava/lang/Class;)Lqpi;

    .line 810
    .line 811
    .line 812
    move-result-object v3

    .line 813
    check-cast v3, Lphf;

    .line 814
    .line 815
    if-eqz v3, :cond_16

    .line 816
    .line 817
    iget-object v3, v3, Lphf;->a:Lpho;

    .line 818
    .line 819
    goto :goto_b

    .line 820
    :cond_16
    move-object/from16 v3, v17

    .line 821
    .line 822
    :goto_b
    if-eqz v3, :cond_17

    .line 823
    .line 824
    sget-object v5, Lxrn;->a:Lxrn;

    .line 825
    .line 826
    invoke-virtual {v5}, Laaxe;->n()Laawz;

    .line 827
    .line 828
    .line 829
    move-result-object v5

    .line 830
    invoke-interface {v3}, Lpho;->i()Lskw;

    .line 831
    .line 832
    .line 833
    move-result-object v6

    .line 834
    iget-object v6, v6, Lskw;->n:Ljava/lang/String;

    .line 835
    .line 836
    invoke-virtual {v5}, Laawz;->O()V

    .line 837
    .line 838
    .line 839
    iget-object v7, v5, Laawz;->b:Laaxe;

    .line 840
    .line 841
    check-cast v7, Lxrn;

    .line 842
    .line 843
    invoke-static {v6}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 844
    .line 845
    .line 846
    iget v8, v7, Lxrn;->b:I

    .line 847
    .line 848
    or-int/lit8 v8, v8, 0x1

    .line 849
    .line 850
    iput v8, v7, Lxrn;->b:I

    .line 851
    .line 852
    iput-object v6, v7, Lxrn;->c:Ljava/lang/String;

    .line 853
    .line 854
    invoke-interface {v3}, Lpho;->q()Ljava/lang/String;

    .line 855
    .line 856
    .line 857
    move-result-object v6

    .line 858
    invoke-virtual {v5}, Laawz;->O()V

    .line 859
    .line 860
    .line 861
    iget-object v7, v5, Laawz;->b:Laaxe;

    .line 862
    .line 863
    check-cast v7, Lxrn;

    .line 864
    .line 865
    invoke-static {v6}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 866
    .line 867
    .line 868
    iget v8, v7, Lxrn;->b:I

    .line 869
    .line 870
    or-int/lit8 v8, v8, 0x2

    .line 871
    .line 872
    iput v8, v7, Lxrn;->b:I

    .line 873
    .line 874
    iput-object v6, v7, Lxrn;->d:Ljava/lang/String;

    .line 875
    .line 876
    invoke-static {v2, v3}, Lqjq;->d(Landroid/content/Context;Lpho;)I

    .line 877
    .line 878
    .line 879
    move-result v3

    .line 880
    invoke-virtual {v5}, Laawz;->O()V

    .line 881
    .line 882
    .line 883
    iget-object v6, v5, Laawz;->b:Laaxe;

    .line 884
    .line 885
    check-cast v6, Lxrn;

    .line 886
    .line 887
    add-int/lit8 v3, v3, -0x1

    .line 888
    .line 889
    iput v3, v6, Lxrn;->g:I

    .line 890
    .line 891
    iget v3, v6, Lxrn;->b:I

    .line 892
    .line 893
    or-int/lit8 v3, v3, 0x20

    .line 894
    .line 895
    iput v3, v6, Lxrn;->b:I

    .line 896
    .line 897
    invoke-virtual {v1}, Laawz;->O()V

    .line 898
    .line 899
    .line 900
    iget-object v3, v1, Laawz;->b:Laaxe;

    .line 901
    .line 902
    check-cast v3, Lxqz;

    .line 903
    .line 904
    invoke-virtual {v5}, Laawz;->J()Laaxe;

    .line 905
    .line 906
    .line 907
    move-result-object v5

    .line 908
    check-cast v5, Lxrn;

    .line 909
    .line 910
    invoke-static {v5}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 911
    .line 912
    .line 913
    iput-object v5, v3, Lxqz;->V:Lxrn;

    .line 914
    .line 915
    iget v5, v3, Lxqz;->d:I

    .line 916
    .line 917
    or-int/lit8 v5, v5, 0x1

    .line 918
    .line 919
    iput v5, v3, Lxqz;->d:I

    .line 920
    .line 921
    :cond_17
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 922
    .line 923
    .line 924
    move-result-object v3

    .line 925
    invoke-virtual {v3}, Lj$/time/Instant;->toEpochMilli()J

    .line 926
    .line 927
    .line 928
    move-result-wide v5

    .line 929
    invoke-static {v5, v6}, Lj$/time/Duration;->ofMillis(J)Lj$/time/Duration;

    .line 930
    .line 931
    .line 932
    move-result-object v3

    .line 933
    invoke-static {v4}, Lmvk;->b(Lqzm;)Ljava/util/Map;

    .line 934
    .line 935
    .line 936
    move-result-object v5

    .line 937
    invoke-interface {v5}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 938
    .line 939
    .line 940
    move-result-object v5

    .line 941
    invoke-interface {v5}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 942
    .line 943
    .line 944
    move-result-object v5

    .line 945
    :goto_c
    invoke-interface {v5}, Ljava/util/Iterator;->hasNext()Z

    .line 946
    .line 947
    .line 948
    move-result v6

    .line 949
    if-eqz v6, :cond_1a

    .line 950
    .line 951
    invoke-interface {v5}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 952
    .line 953
    .line 954
    move-result-object v6

    .line 955
    check-cast v6, Ljava/util/Map$Entry;

    .line 956
    .line 957
    invoke-interface {v6}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 958
    .line 959
    .line 960
    move-result-object v7

    .line 961
    check-cast v7, Ljava/lang/String;

    .line 962
    .line 963
    invoke-static {v2, v7}, Lqjq;->c(Landroid/content/Context;Ljava/lang/String;)I

    .line 964
    .line 965
    .line 966
    move-result v7

    .line 967
    move/from16 v8, v24

    .line 968
    .line 969
    if-eq v7, v8, :cond_19

    .line 970
    .line 971
    sget-object v9, Lxpg;->a:Lxpg;

    .line 972
    .line 973
    invoke-virtual {v9}, Laaxe;->n()Laawz;

    .line 974
    .line 975
    .line 976
    move-result-object v9

    .line 977
    invoke-virtual {v9}, Laawz;->O()V

    .line 978
    .line 979
    .line 980
    iget-object v10, v9, Laawz;->b:Laaxe;

    .line 981
    .line 982
    check-cast v10, Lxpg;

    .line 983
    .line 984
    add-int/lit8 v7, v7, -0x1

    .line 985
    .line 986
    iput v7, v10, Lxpg;->c:I

    .line 987
    .line 988
    iget v7, v10, Lxpg;->b:I

    .line 989
    .line 990
    or-int/2addr v7, v8

    .line 991
    iput v7, v10, Lxpg;->b:I

    .line 992
    .line 993
    invoke-interface {v6}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 994
    .line 995
    .line 996
    move-result-object v6

    .line 997
    check-cast v6, Ljava/lang/Long;

    .line 998
    .line 999
    invoke-virtual {v6}, Ljava/lang/Long;->longValue()J

    .line 1000
    .line 1001
    .line 1002
    move-result-wide v6

    .line 1003
    invoke-virtual {v3, v6, v7}, Lj$/time/Duration;->minusMillis(J)Lj$/time/Duration;

    .line 1004
    .line 1005
    .line 1006
    move-result-object v6

    .line 1007
    invoke-virtual {v6}, Lj$/time/Duration;->toDays()J

    .line 1008
    .line 1009
    .line 1010
    move-result-wide v6

    .line 1011
    long-to-int v6, v6

    .line 1012
    invoke-virtual {v9}, Laawz;->O()V

    .line 1013
    .line 1014
    .line 1015
    iget-object v7, v9, Laawz;->b:Laaxe;

    .line 1016
    .line 1017
    check-cast v7, Lxpg;

    .line 1018
    .line 1019
    iget v8, v7, Lxpg;->b:I

    .line 1020
    .line 1021
    or-int/lit8 v8, v8, 0x2

    .line 1022
    .line 1023
    iput v8, v7, Lxpg;->b:I

    .line 1024
    .line 1025
    iput v6, v7, Lxpg;->d:I

    .line 1026
    .line 1027
    invoke-virtual {v1}, Laawz;->O()V

    .line 1028
    .line 1029
    .line 1030
    iget-object v6, v1, Laawz;->b:Laaxe;

    .line 1031
    .line 1032
    check-cast v6, Lxqz;

    .line 1033
    .line 1034
    invoke-virtual {v9}, Laawz;->J()Laaxe;

    .line 1035
    .line 1036
    .line 1037
    move-result-object v7

    .line 1038
    check-cast v7, Lxpg;

    .line 1039
    .line 1040
    invoke-static {v7}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1041
    .line 1042
    .line 1043
    iget-object v8, v6, Lxqz;->J:Laaxu;

    .line 1044
    .line 1045
    invoke-interface {v8}, Laaxu;->c()Z

    .line 1046
    .line 1047
    .line 1048
    move-result v9

    .line 1049
    if-nez v9, :cond_18

    .line 1050
    .line 1051
    invoke-interface {v8}, Laaxu;->size()I

    .line 1052
    .line 1053
    .line 1054
    move-result v9

    .line 1055
    const/16 v24, 0x1

    .line 1056
    .line 1057
    shl-int/lit8 v9, v9, 0x1

    .line 1058
    .line 1059
    invoke-interface {v8, v9}, Laaxu;->e(I)Laaxu;

    .line 1060
    .line 1061
    .line 1062
    move-result-object v8

    .line 1063
    iput-object v8, v6, Lxqz;->J:Laaxu;

    .line 1064
    .line 1065
    goto :goto_d

    .line 1066
    :cond_18
    const/16 v24, 0x1

    .line 1067
    .line 1068
    :goto_d
    iget-object v6, v6, Lxqz;->J:Laaxu;

    .line 1069
    .line 1070
    invoke-interface {v6, v7}, Laaxu;->add(Ljava/lang/Object;)Z

    .line 1071
    .line 1072
    .line 1073
    goto :goto_e

    .line 1074
    :cond_19
    move/from16 v24, v8

    .line 1075
    .line 1076
    :goto_e
    goto/16 :goto_c

    .line 1077
    .line 1078
    :cond_1a
    invoke-static {v2}, Lskm;->q(Landroid/content/Context;)Z

    .line 1079
    .line 1080
    .line 1081
    move-result v3

    .line 1082
    invoke-virtual {v1}, Laawz;->O()V

    .line 1083
    .line 1084
    .line 1085
    iget-object v5, v1, Laawz;->b:Laaxe;

    .line 1086
    .line 1087
    check-cast v5, Lxqz;

    .line 1088
    .line 1089
    iget v6, v5, Lxqz;->b:I

    .line 1090
    .line 1091
    const/high16 v7, 0x400000

    .line 1092
    .line 1093
    or-int/2addr v6, v7

    .line 1094
    iput v6, v5, Lxqz;->b:I

    .line 1095
    .line 1096
    iput-boolean v3, v5, Lxqz;->x:Z

    .line 1097
    .line 1098
    invoke-static {v2}, Lqjo;->a(Landroid/content/Context;)Lqjo;

    .line 1099
    .line 1100
    .line 1101
    move-result-object v2

    .line 1102
    invoke-virtual {v2}, Lqjo;->b()I

    .line 1103
    .line 1104
    .line 1105
    move-result v2

    .line 1106
    invoke-virtual {v1}, Laawz;->O()V

    .line 1107
    .line 1108
    .line 1109
    iget-object v3, v1, Laawz;->b:Laaxe;

    .line 1110
    .line 1111
    check-cast v3, Lxqz;

    .line 1112
    .line 1113
    add-int/lit8 v5, v2, -0x1

    .line 1114
    .line 1115
    if-eqz v2, :cond_1c

    .line 1116
    .line 1117
    iput v5, v3, Lxqz;->am:I

    .line 1118
    .line 1119
    iget v2, v3, Lxqz;->d:I

    .line 1120
    .line 1121
    const/high16 v5, 0x4000000

    .line 1122
    .line 1123
    or-int/2addr v2, v5

    .line 1124
    iput v2, v3, Lxqz;->d:I

    .line 1125
    .line 1126
    iget-object v2, v0, Lnzm;->j:Lnch;

    .line 1127
    .line 1128
    invoke-interface {v2}, Lnch;->b()Lnci;

    .line 1129
    .line 1130
    .line 1131
    move-result-object v2

    .line 1132
    if-eqz v2, :cond_1b

    .line 1133
    .line 1134
    invoke-virtual {v1}, Laawz;->O()V

    .line 1135
    .line 1136
    .line 1137
    iget-object v3, v1, Laawz;->b:Laaxe;

    .line 1138
    .line 1139
    check-cast v3, Lxqz;

    .line 1140
    .line 1141
    iget v5, v3, Lxqz;->b:I

    .line 1142
    .line 1143
    const/high16 v6, 0x100000

    .line 1144
    .line 1145
    or-int/2addr v5, v6

    .line 1146
    iput v5, v3, Lxqz;->b:I

    .line 1147
    .line 1148
    iget-object v5, v2, Lnci;->a:Lnbs;

    .line 1149
    .line 1150
    iget-boolean v5, v5, Lnbs;->f:Z

    .line 1151
    .line 1152
    iput-boolean v5, v3, Lxqz;->v:Z

    .line 1153
    .line 1154
    invoke-virtual {v1}, Laawz;->O()V

    .line 1155
    .line 1156
    .line 1157
    iget-object v3, v1, Laawz;->b:Laaxe;

    .line 1158
    .line 1159
    check-cast v3, Lxqz;

    .line 1160
    .line 1161
    iget v2, v2, Lnci;->b:I

    .line 1162
    .line 1163
    add-int/lit8 v2, v2, -0x1

    .line 1164
    .line 1165
    iput v2, v3, Lxqz;->w:I

    .line 1166
    .line 1167
    iget v2, v3, Lxqz;->b:I

    .line 1168
    .line 1169
    or-int v2, v2, v22

    .line 1170
    .line 1171
    iput v2, v3, Lxqz;->b:I

    .line 1172
    .line 1173
    :cond_1b
    iget-object v5, v0, Lnzm;->h:Lqhs;

    .line 1174
    .line 1175
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 1176
    .line 1177
    .line 1178
    move-result-object v1

    .line 1179
    move-object v6, v1

    .line 1180
    check-cast v6, Lxqz;

    .line 1181
    .line 1182
    iget-object v1, v0, Lnzm;->i:Lqia;

    .line 1183
    .line 1184
    check-cast v1, Lqhj;

    .line 1185
    .line 1186
    iget-wide v8, v1, Lqhj;->c:J

    .line 1187
    .line 1188
    iget-wide v10, v1, Lqhj;->d:J

    .line 1189
    .line 1190
    const/16 v7, 0x6f

    .line 1191
    .line 1192
    invoke-interface/range {v5 .. v11}, Lqhs;->f(Lxqz;IJJ)V

    .line 1193
    .line 1194
    .line 1195
    iget-boolean v1, v0, Lnzm;->c:Z

    .line 1196
    .line 1197
    iput-boolean v1, v0, Lnzm;->d:Z

    .line 1198
    .line 1199
    const/4 v1, 0x0

    .line 1200
    iput-boolean v1, v0, Lnzm;->c:Z

    .line 1201
    .line 1202
    iget-wide v0, v0, Lnzm;->e:J

    .line 1203
    .line 1204
    const-string v2, "pref_key_last_ping_time"

    .line 1205
    .line 1206
    invoke-virtual {v4, v2, v0, v1}, Lcgm;->h(Ljava/lang/String;J)V

    .line 1207
    .line 1208
    .line 1209
    return-void

    .line 1210
    :cond_1c
    throw v17
.end method

.method public final varargs f(Lqic;Lqii;JJ[Ljava/lang/Object;)V
    .locals 0

    .line 1
    iput-wide p3, p0, Lnzm;->e:J

    .line 2
    .line 3
    iget-object p0, p0, Lnzm;->i:Lqia;

    .line 4
    .line 5
    invoke-interface/range {p0 .. p7}, Lqia;->g(Lqic;Lqii;JJ[Ljava/lang/Object;)V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public final synthetic g(Lqhy;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic h()Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method

.method public final i()[Lqic;
    .locals 0

    .line 1
    sget-object p0, Lnzn;->a:[Lqic;

    .line 2
    .line 3
    return-object p0
.end method
