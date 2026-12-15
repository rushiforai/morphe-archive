.class public final Lihp;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lqhz;


# static fields
.field private static final m:Lxhg;


# instance fields
.field public a:I

.field public b:I

.field public c:I

.field public d:I

.field public e:I

.field public f:I

.field public g:I

.field public h:I

.field public i:J

.field public j:J

.field public k:Lpho;

.field public final l:Lqjw;

.field private final n:Landroid/content/Context;

.field private final o:Liho;

.field private final p:Lqia;

.field private q:Lqhy;

.field private r:Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;

.field private s:I


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/latin5/Latin5NativeMetricsProcessor"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lihp;->m:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lqhs;)V
    .locals 3

    .line 1
    new-instance v0, Lqjw;

    .line 2
    .line 3
    invoke-direct {v0}, Lqjw;-><init>()V

    .line 4
    .line 5
    .line 6
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    const-wide/16 v1, 0x0

    .line 10
    .line 11
    iput-wide v1, p0, Lihp;->i:J

    .line 12
    .line 13
    iput-wide v1, p0, Lihp;->j:J

    .line 14
    .line 15
    const/4 v1, 0x0

    .line 16
    iput v1, p0, Lihp;->s:I

    .line 17
    .line 18
    invoke-virtual {p1}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 19
    .line 20
    .line 21
    move-result-object p1

    .line 22
    iput-object p1, p0, Lihp;->n:Landroid/content/Context;

    .line 23
    .line 24
    new-instance v2, Liho;

    .line 25
    .line 26
    invoke-direct {v2, p1, p2}, Liho;-><init>(Landroid/content/Context;Lqhs;)V

    .line 27
    .line 28
    .line 29
    iput-object v2, p0, Lihp;->o:Liho;

    .line 30
    .line 31
    new-instance p2, Lihq;

    .line 32
    .line 33
    invoke-direct {p2, p0}, Lihq;-><init>(Lihp;)V

    .line 34
    .line 35
    .line 36
    iput-object p2, p0, Lihp;->p:Lqia;

    .line 37
    .line 38
    iput-object v0, p0, Lihp;->l:Lqjw;

    .line 39
    .line 40
    invoke-static {p1}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 41
    .line 42
    .line 43
    move-result-object p1

    .line 44
    const-string p2, "enable_ondevice_voice"

    .line 45
    .line 46
    invoke-virtual {p1, p2, v1, v1}, Lqzm;->am(Ljava/lang/String;ZZ)Z

    .line 47
    .line 48
    .line 49
    move-result p1

    .line 50
    if-eqz p1, :cond_0

    .line 51
    .line 52
    const/4 p1, -0x1

    .line 53
    iput p1, p0, Lihp;->s:I

    .line 54
    .line 55
    :cond_0
    return-void
.end method

.method private final k(Lzid;)V
    .locals 22

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    if-eqz v1, :cond_24

    .line 6
    .line 7
    iget-object v2, v1, Lzid;->b:Laaxu;

    .line 8
    .line 9
    invoke-interface {v2}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 10
    .line 11
    .line 12
    move-result-object v2

    .line 13
    :goto_0
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 14
    .line 15
    .line 16
    move-result v3

    .line 17
    if-eqz v3, :cond_1

    .line 18
    .line 19
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 20
    .line 21
    .line 22
    move-result-object v3

    .line 23
    check-cast v3, Lzhx;

    .line 24
    .line 25
    iget-object v4, v3, Lzhx;->b:Ljava/lang/String;

    .line 26
    .line 27
    invoke-static {v4}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 28
    .line 29
    .line 30
    move-result v4

    .line 31
    if-nez v4, :cond_0

    .line 32
    .line 33
    iget-object v4, v0, Lihp;->o:Liho;

    .line 34
    .line 35
    iget-object v3, v3, Lzhx;->b:Ljava/lang/String;

    .line 36
    .line 37
    iget-boolean v5, v4, Liho;->b:Z

    .line 38
    .line 39
    if-eqz v5, :cond_0

    .line 40
    .line 41
    iget-object v4, v4, Liho;->a:Lqhs;

    .line 42
    .line 43
    invoke-interface {v4, v3}, Lqhs;->c(Ljava/lang/String;)V

    .line 44
    .line 45
    .line 46
    :cond_0
    goto :goto_0

    .line 47
    :cond_1
    iget-object v2, v1, Lzid;->c:Laaxu;

    .line 48
    .line 49
    invoke-interface {v2}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 50
    .line 51
    .line 52
    move-result-object v2

    .line 53
    :goto_1
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 54
    .line 55
    .line 56
    move-result v3

    .line 57
    if-eqz v3, :cond_3

    .line 58
    .line 59
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 60
    .line 61
    .line 62
    move-result-object v3

    .line 63
    check-cast v3, Lzhv;

    .line 64
    .line 65
    iget-object v4, v3, Lzhv;->c:Ljava/lang/String;

    .line 66
    .line 67
    invoke-static {v4}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 68
    .line 69
    .line 70
    move-result v5

    .line 71
    if-nez v5, :cond_2

    .line 72
    .line 73
    iget-object v5, v0, Lihp;->o:Liho;

    .line 74
    .line 75
    iget-boolean v3, v3, Lzhv;->b:Z

    .line 76
    .line 77
    iget-boolean v6, v5, Liho;->b:Z

    .line 78
    .line 79
    if-eqz v6, :cond_2

    .line 80
    .line 81
    iget-object v5, v5, Liho;->a:Lqhs;

    .line 82
    .line 83
    invoke-interface {v5, v4, v3}, Lqhs;->b(Ljava/lang/String;Z)V

    .line 84
    .line 85
    .line 86
    :cond_2
    goto :goto_1

    .line 87
    :cond_3
    iget-object v2, v1, Lzid;->d:Laaxu;

    .line 88
    .line 89
    invoke-interface {v2}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 90
    .line 91
    .line 92
    move-result-object v2

    .line 93
    :goto_2
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 94
    .line 95
    .line 96
    move-result v3

    .line 97
    if-eqz v3, :cond_5

    .line 98
    .line 99
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 100
    .line 101
    .line 102
    move-result-object v3

    .line 103
    check-cast v3, Lzhz;

    .line 104
    .line 105
    iget-object v4, v3, Lzhz;->c:Ljava/lang/String;

    .line 106
    .line 107
    invoke-static {v4}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 108
    .line 109
    .line 110
    move-result v5

    .line 111
    if-nez v5, :cond_4

    .line 112
    .line 113
    iget-object v5, v0, Lihp;->o:Liho;

    .line 114
    .line 115
    iget v3, v3, Lzhz;->b:I

    .line 116
    .line 117
    iget-boolean v6, v5, Liho;->b:Z

    .line 118
    .line 119
    if-eqz v6, :cond_4

    .line 120
    .line 121
    iget-object v5, v5, Liho;->a:Lqhs;

    .line 122
    .line 123
    invoke-interface {v5, v4, v3}, Lqhs;->d(Ljava/lang/String;I)V

    .line 124
    .line 125
    .line 126
    :cond_4
    goto :goto_2

    .line 127
    :cond_5
    iget-object v2, v1, Lzid;->e:Laaxu;

    .line 128
    .line 129
    invoke-interface {v2}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 130
    .line 131
    .line 132
    move-result-object v2

    .line 133
    :goto_3
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 134
    .line 135
    .line 136
    move-result v3

    .line 137
    if-eqz v3, :cond_7

    .line 138
    .line 139
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 140
    .line 141
    .line 142
    move-result-object v3

    .line 143
    check-cast v3, Lzia;

    .line 144
    .line 145
    iget-object v4, v3, Lzia;->c:Ljava/lang/String;

    .line 146
    .line 147
    invoke-static {v4}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 148
    .line 149
    .line 150
    move-result v5

    .line 151
    if-nez v5, :cond_6

    .line 152
    .line 153
    iget-object v5, v0, Lihp;->o:Liho;

    .line 154
    .line 155
    iget-wide v6, v3, Lzia;->b:J

    .line 156
    .line 157
    iget-boolean v3, v5, Liho;->b:Z

    .line 158
    .line 159
    if-eqz v3, :cond_6

    .line 160
    .line 161
    iget-object v3, v5, Liho;->a:Lqhs;

    .line 162
    .line 163
    invoke-interface {v3, v4, v6, v7}, Lqhs;->e(Ljava/lang/String;J)V

    .line 164
    .line 165
    .line 166
    :cond_6
    goto :goto_3

    .line 167
    :cond_7
    iget-object v2, v1, Lzid;->f:Laaxu;

    .line 168
    .line 169
    invoke-interface {v2}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 170
    .line 171
    .line 172
    move-result-object v2

    .line 173
    :goto_4
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 174
    .line 175
    .line 176
    move-result v3

    .line 177
    if-eqz v3, :cond_23

    .line 178
    .line 179
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 180
    .line 181
    .line 182
    move-result-object v3

    .line 183
    check-cast v3, Lzhw;

    .line 184
    .line 185
    iget v6, v3, Lzhw;->b:I

    .line 186
    .line 187
    and-int/lit8 v6, v6, 0x2

    .line 188
    .line 189
    if-eqz v6, :cond_9

    .line 190
    .line 191
    iget-object v6, v3, Lzhw;->d:Lxqz;

    .line 192
    .line 193
    if-nez v6, :cond_8

    .line 194
    .line 195
    sget-object v6, Lxqz;->a:Lxqz;

    .line 196
    .line 197
    :cond_8
    invoke-virtual {v6}, Laaxe;->q()Laawz;

    .line 198
    .line 199
    .line 200
    move-result-object v6

    .line 201
    goto :goto_5

    .line 202
    :cond_9
    sget-object v6, Lxqz;->a:Lxqz;

    .line 203
    .line 204
    invoke-virtual {v6}, Laaxe;->n()Laawz;

    .line 205
    .line 206
    .line 207
    move-result-object v6

    .line 208
    :goto_5
    iget-object v7, v0, Lihp;->n:Landroid/content/Context;

    .line 209
    .line 210
    invoke-static {v7}, Lqjq;->a(Landroid/content/Context;)Lqjq;

    .line 211
    .line 212
    .line 213
    move-result-object v8

    .line 214
    iget-object v8, v8, Lqjq;->b:Lxtr;

    .line 215
    .line 216
    invoke-virtual {v8}, Laaxe;->q()Laawz;

    .line 217
    .line 218
    .line 219
    move-result-object v8

    .line 220
    iget-object v9, v0, Lihp;->k:Lpho;

    .line 221
    .line 222
    if-eqz v9, :cond_a

    .line 223
    .line 224
    invoke-interface {v9}, Lpho;->i()Lskw;

    .line 225
    .line 226
    .line 227
    move-result-object v9

    .line 228
    iget-object v9, v9, Lskw;->n:Ljava/lang/String;

    .line 229
    .line 230
    invoke-virtual {v8}, Laawz;->O()V

    .line 231
    .line 232
    .line 233
    iget-object v10, v8, Laawz;->b:Laaxe;

    .line 234
    .line 235
    check-cast v10, Lxtr;

    .line 236
    .line 237
    invoke-static {v9}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 238
    .line 239
    .line 240
    iget v11, v10, Lxtr;->b:I

    .line 241
    .line 242
    or-int/lit8 v11, v11, 0x8

    .line 243
    .line 244
    iput v11, v10, Lxtr;->b:I

    .line 245
    .line 246
    iput-object v9, v10, Lxtr;->f:Ljava/lang/String;

    .line 247
    .line 248
    :cond_a
    invoke-virtual {v6}, Laawz;->O()V

    .line 249
    .line 250
    .line 251
    iget-object v9, v6, Laawz;->b:Laaxe;

    .line 252
    .line 253
    check-cast v9, Lxqz;

    .line 254
    .line 255
    invoke-virtual {v8}, Laawz;->J()Laaxe;

    .line 256
    .line 257
    .line 258
    move-result-object v8

    .line 259
    check-cast v8, Lxtr;

    .line 260
    .line 261
    invoke-static {v8}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 262
    .line 263
    .line 264
    iput-object v8, v9, Lxqz;->E:Lxtr;

    .line 265
    .line 266
    iget v8, v9, Lxqz;->b:I

    .line 267
    .line 268
    const/high16 v10, 0x40000000    # 2.0f

    .line 269
    .line 270
    or-int/2addr v8, v10

    .line 271
    iput v8, v9, Lxqz;->b:I

    .line 272
    .line 273
    iget v8, v3, Lzhw;->c:I

    .line 274
    .line 275
    const/4 v9, 0x3

    .line 276
    const/4 v10, 0x4

    .line 277
    if-eq v8, v9, :cond_b

    .line 278
    .line 279
    const/16 v9, 0x1a

    .line 280
    .line 281
    if-eq v8, v9, :cond_b

    .line 282
    .line 283
    const/16 v9, 0x19

    .line 284
    .line 285
    if-eq v8, v9, :cond_b

    .line 286
    .line 287
    if-eq v8, v10, :cond_b

    .line 288
    .line 289
    const/16 v9, 0xb

    .line 290
    .line 291
    if-eq v8, v9, :cond_b

    .line 292
    .line 293
    const/16 v9, 0x123

    .line 294
    .line 295
    if-eq v8, v9, :cond_b

    .line 296
    .line 297
    const/4 v8, 0x0

    .line 298
    goto :goto_7

    .line 299
    :cond_b
    iget-wide v8, v0, Lihp;->j:J

    .line 300
    .line 301
    const-wide/16 v11, 0x0

    .line 302
    .line 303
    cmp-long v13, v8, v11

    .line 304
    .line 305
    if-lez v13, :cond_c

    .line 306
    .line 307
    iget-wide v13, v0, Lihp;->i:J

    .line 308
    .line 309
    cmp-long v11, v13, v11

    .line 310
    .line 311
    if-lez v11, :cond_c

    .line 312
    .line 313
    sub-long/2addr v8, v13

    .line 314
    long-to-int v8, v8

    .line 315
    goto :goto_6

    .line 316
    :cond_c
    const/4 v8, 0x0

    .line 317
    :goto_6
    sget-object v9, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 318
    .line 319
    invoke-virtual {v0}, Lihp;->j()V

    .line 320
    .line 321
    .line 322
    :goto_7
    iget-object v9, v6, Laawz;->b:Laaxe;

    .line 323
    .line 324
    check-cast v9, Lxqz;

    .line 325
    .line 326
    iget v11, v9, Lxqz;->b:I

    .line 327
    .line 328
    and-int/lit8 v12, v11, 0x2

    .line 329
    .line 330
    if-eqz v12, :cond_14

    .line 331
    .line 332
    iget-object v9, v9, Lxqz;->i:Lxwu;

    .line 333
    .line 334
    if-nez v9, :cond_d

    .line 335
    .line 336
    sget-object v9, Lxwu;->a:Lxwu;

    .line 337
    .line 338
    :cond_d
    invoke-virtual {v9}, Laaxe;->q()Laawz;

    .line 339
    .line 340
    .line 341
    move-result-object v9

    .line 342
    iget v11, v0, Lihp;->a:I

    .line 343
    .line 344
    iget v12, v0, Lihp;->b:I

    .line 345
    .line 346
    iget v13, v0, Lihp;->c:I

    .line 347
    .line 348
    iget v14, v0, Lihp;->d:I

    .line 349
    .line 350
    iget v15, v0, Lihp;->e:I

    .line 351
    .line 352
    move/from16 v19, v10

    .line 353
    .line 354
    iget v10, v0, Lihp;->f:I

    .line 355
    .line 356
    iget v5, v0, Lihp;->g:I

    .line 357
    .line 358
    iget v4, v0, Lihp;->h:I

    .line 359
    .line 360
    move/from16 v18, v4

    .line 361
    .line 362
    move/from16 v17, v5

    .line 363
    .line 364
    move/from16 v16, v10

    .line 365
    .line 366
    invoke-static/range {v11 .. v18}, Lqua;->h(IIIIIIII)Lxwg;

    .line 367
    .line 368
    .line 369
    move-result-object v4

    .line 370
    invoke-virtual {v9}, Laawz;->O()V

    .line 371
    .line 372
    .line 373
    iget-object v5, v9, Laawz;->b:Laaxe;

    .line 374
    .line 375
    check-cast v5, Lxwu;

    .line 376
    .line 377
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 378
    .line 379
    .line 380
    iput-object v4, v5, Lxwu;->x:Lxwg;

    .line 381
    .line 382
    iget v4, v5, Lxwu;->b:I

    .line 383
    .line 384
    const/high16 v10, 0x8000000

    .line 385
    .line 386
    or-int/2addr v4, v10

    .line 387
    iput v4, v5, Lxwu;->b:I

    .line 388
    .line 389
    invoke-direct {v0}, Lihp;->l()V

    .line 390
    .line 391
    .line 392
    if-lez v8, :cond_e

    .line 393
    .line 394
    invoke-virtual {v9}, Laawz;->O()V

    .line 395
    .line 396
    .line 397
    iget-object v4, v9, Laawz;->b:Laaxe;

    .line 398
    .line 399
    check-cast v4, Lxwu;

    .line 400
    .line 401
    iget v5, v4, Lxwu;->b:I

    .line 402
    .line 403
    const/high16 v11, 0x20000000

    .line 404
    .line 405
    or-int/2addr v5, v11

    .line 406
    iput v5, v4, Lxwu;->b:I

    .line 407
    .line 408
    iput v8, v4, Lxwu;->z:I

    .line 409
    .line 410
    :cond_e
    iget-object v4, v0, Lihp;->l:Lqjw;

    .line 411
    .line 412
    iget v5, v4, Lqjw;->a:I

    .line 413
    .line 414
    if-lez v5, :cond_f

    .line 415
    .line 416
    invoke-virtual {v9}, Laawz;->O()V

    .line 417
    .line 418
    .line 419
    iget-object v8, v9, Laawz;->b:Laaxe;

    .line 420
    .line 421
    check-cast v8, Lxwu;

    .line 422
    .line 423
    iget v11, v8, Lxwu;->c:I

    .line 424
    .line 425
    const/high16 v12, 0x200000

    .line 426
    .line 427
    or-int/2addr v11, v12

    .line 428
    iput v11, v8, Lxwu;->c:I

    .line 429
    .line 430
    iput v5, v8, Lxwu;->I:I

    .line 431
    .line 432
    :cond_f
    iget v5, v4, Lqjw;->b:I

    .line 433
    .line 434
    if-lez v5, :cond_10

    .line 435
    .line 436
    invoke-virtual {v9}, Laawz;->O()V

    .line 437
    .line 438
    .line 439
    iget-object v8, v9, Laawz;->b:Laaxe;

    .line 440
    .line 441
    check-cast v8, Lxwu;

    .line 442
    .line 443
    iget v11, v8, Lxwu;->c:I

    .line 444
    .line 445
    const/high16 v12, 0x400000

    .line 446
    .line 447
    or-int/2addr v11, v12

    .line 448
    iput v11, v8, Lxwu;->c:I

    .line 449
    .line 450
    iput v5, v8, Lxwu;->J:I

    .line 451
    .line 452
    :cond_10
    iget v5, v4, Lqjw;->d:I

    .line 453
    .line 454
    if-lez v5, :cond_11

    .line 455
    .line 456
    invoke-virtual {v9}, Laawz;->O()V

    .line 457
    .line 458
    .line 459
    iget-object v8, v9, Laawz;->b:Laaxe;

    .line 460
    .line 461
    check-cast v8, Lxwu;

    .line 462
    .line 463
    iget v11, v8, Lxwu;->c:I

    .line 464
    .line 465
    const/high16 v12, 0x800000

    .line 466
    .line 467
    or-int/2addr v11, v12

    .line 468
    iput v11, v8, Lxwu;->c:I

    .line 469
    .line 470
    iput v5, v8, Lxwu;->K:I

    .line 471
    .line 472
    :cond_11
    iget v5, v4, Lqjw;->c:I

    .line 473
    .line 474
    if-lez v5, :cond_12

    .line 475
    .line 476
    invoke-virtual {v9}, Laawz;->O()V

    .line 477
    .line 478
    .line 479
    iget-object v8, v9, Laawz;->b:Laaxe;

    .line 480
    .line 481
    check-cast v8, Lxwu;

    .line 482
    .line 483
    iget v11, v8, Lxwu;->c:I

    .line 484
    .line 485
    const/high16 v12, 0x1000000

    .line 486
    .line 487
    or-int/2addr v11, v12

    .line 488
    iput v11, v8, Lxwu;->c:I

    .line 489
    .line 490
    iput v5, v8, Lxwu;->L:I

    .line 491
    .line 492
    :cond_12
    iget v5, v4, Lqjw;->g:I

    .line 493
    .line 494
    if-lez v5, :cond_13

    .line 495
    .line 496
    invoke-virtual {v9}, Laawz;->O()V

    .line 497
    .line 498
    .line 499
    iget-object v8, v9, Laawz;->b:Laaxe;

    .line 500
    .line 501
    check-cast v8, Lxwu;

    .line 502
    .line 503
    iget v11, v8, Lxwu;->c:I

    .line 504
    .line 505
    const/high16 v12, 0x2000000

    .line 506
    .line 507
    or-int/2addr v11, v12

    .line 508
    iput v11, v8, Lxwu;->c:I

    .line 509
    .line 510
    iput v5, v8, Lxwu;->M:I

    .line 511
    .line 512
    iget v5, v4, Lqjw;->h:I

    .line 513
    .line 514
    invoke-virtual {v9}, Laawz;->O()V

    .line 515
    .line 516
    .line 517
    iget-object v8, v9, Laawz;->b:Laaxe;

    .line 518
    .line 519
    check-cast v8, Lxwu;

    .line 520
    .line 521
    iget v11, v8, Lxwu;->c:I

    .line 522
    .line 523
    const/high16 v12, 0x4000000

    .line 524
    .line 525
    or-int/2addr v11, v12

    .line 526
    iput v11, v8, Lxwu;->c:I

    .line 527
    .line 528
    iput v5, v8, Lxwu;->N:I

    .line 529
    .line 530
    iget v5, v4, Lqjw;->i:I

    .line 531
    .line 532
    invoke-virtual {v9}, Laawz;->O()V

    .line 533
    .line 534
    .line 535
    iget-object v8, v9, Laawz;->b:Laaxe;

    .line 536
    .line 537
    check-cast v8, Lxwu;

    .line 538
    .line 539
    iget v11, v8, Lxwu;->c:I

    .line 540
    .line 541
    or-int/2addr v11, v10

    .line 542
    iput v11, v8, Lxwu;->c:I

    .line 543
    .line 544
    iput v5, v8, Lxwu;->O:I

    .line 545
    .line 546
    :cond_13
    invoke-virtual {v4}, Lqjw;->b()V

    .line 547
    .line 548
    .line 549
    invoke-virtual {v6}, Laawz;->O()V

    .line 550
    .line 551
    .line 552
    iget-object v4, v6, Laawz;->b:Laaxe;

    .line 553
    .line 554
    check-cast v4, Lxqz;

    .line 555
    .line 556
    invoke-virtual {v9}, Laawz;->J()Laaxe;

    .line 557
    .line 558
    .line 559
    move-result-object v5

    .line 560
    check-cast v5, Lxwu;

    .line 561
    .line 562
    invoke-static {v5}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 563
    .line 564
    .line 565
    iput-object v5, v4, Lxqz;->i:Lxwu;

    .line 566
    .line 567
    iget v5, v4, Lxqz;->b:I

    .line 568
    .line 569
    or-int/lit8 v5, v5, 0x2

    .line 570
    .line 571
    iput v5, v4, Lxqz;->b:I

    .line 572
    .line 573
    iget v4, v0, Lihp;->s:I

    .line 574
    .line 575
    if-ltz v4, :cond_16

    .line 576
    .line 577
    iget-object v5, v9, Laawz;->b:Laaxe;

    .line 578
    .line 579
    check-cast v5, Lxwu;

    .line 580
    .line 581
    iget-boolean v5, v5, Lxwu;->j:Z

    .line 582
    .line 583
    if-eqz v5, :cond_16

    .line 584
    .line 585
    add-int/lit8 v4, v4, 0x1

    .line 586
    .line 587
    iput v4, v0, Lihp;->s:I

    .line 588
    .line 589
    const/16 v5, 0xa

    .line 590
    .line 591
    if-le v4, v5, :cond_16

    .line 592
    .line 593
    const/4 v4, 0x0

    .line 594
    invoke-static {v7, v4}, Lqzm;->H(Landroid/content/Context;Ljava/lang/String;)Lqzm;

    .line 595
    .line 596
    .line 597
    move-result-object v4

    .line 598
    const-string v5, "voice_word_commit_number_meets_target"

    .line 599
    .line 600
    const/4 v7, 0x1

    .line 601
    invoke-virtual {v4, v5, v7}, Lcgm;->f(Ljava/lang/String;Z)V

    .line 602
    .line 603
    .line 604
    const/4 v4, -0x1

    .line 605
    iput v4, v0, Lihp;->s:I

    .line 606
    .line 607
    goto :goto_8

    .line 608
    :cond_14
    move/from16 v19, v10

    .line 609
    .line 610
    and-int/lit8 v11, v11, 0x40

    .line 611
    .line 612
    if-eqz v11, :cond_16

    .line 613
    .line 614
    if-lez v8, :cond_16

    .line 615
    .line 616
    iget-object v4, v9, Lxqz;->l:Lxpj;

    .line 617
    .line 618
    if-nez v4, :cond_15

    .line 619
    .line 620
    sget-object v4, Lxpj;->a:Lxpj;

    .line 621
    .line 622
    :cond_15
    invoke-virtual {v4}, Laaxe;->q()Laawz;

    .line 623
    .line 624
    .line 625
    move-result-object v4

    .line 626
    invoke-virtual {v4}, Laawz;->O()V

    .line 627
    .line 628
    .line 629
    iget-object v5, v4, Laawz;->b:Laaxe;

    .line 630
    .line 631
    check-cast v5, Lxpj;

    .line 632
    .line 633
    iget v7, v5, Lxpj;->b:I

    .line 634
    .line 635
    or-int/lit16 v7, v7, 0x200

    .line 636
    .line 637
    iput v7, v5, Lxpj;->b:I

    .line 638
    .line 639
    iput v8, v5, Lxpj;->f:I

    .line 640
    .line 641
    invoke-virtual {v6}, Laawz;->O()V

    .line 642
    .line 643
    .line 644
    iget-object v5, v6, Laawz;->b:Laaxe;

    .line 645
    .line 646
    check-cast v5, Lxqz;

    .line 647
    .line 648
    invoke-virtual {v4}, Laawz;->J()Laaxe;

    .line 649
    .line 650
    .line 651
    move-result-object v4

    .line 652
    check-cast v4, Lxpj;

    .line 653
    .line 654
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 655
    .line 656
    .line 657
    iput-object v4, v5, Lxqz;->l:Lxpj;

    .line 658
    .line 659
    iget v4, v5, Lxqz;->b:I

    .line 660
    .line 661
    or-int/lit8 v4, v4, 0x40

    .line 662
    .line 663
    iput v4, v5, Lxqz;->b:I

    .line 664
    .line 665
    :cond_16
    :goto_8
    iget-object v4, v0, Lihp;->o:Liho;

    .line 666
    .line 667
    invoke-virtual {v6}, Laawz;->J()Laaxe;

    .line 668
    .line 669
    .line 670
    move-result-object v5

    .line 671
    check-cast v5, Lxqz;

    .line 672
    .line 673
    iget v8, v3, Lzhw;->c:I

    .line 674
    .line 675
    iget-wide v9, v3, Lzhw;->e:J

    .line 676
    .line 677
    iget-object v3, v0, Lihp;->p:Lqia;

    .line 678
    .line 679
    check-cast v3, Lqhj;

    .line 680
    .line 681
    iget-wide v6, v3, Lqhj;->d:J

    .line 682
    .line 683
    iget-wide v11, v3, Lqhj;->c:J

    .line 684
    .line 685
    sub-long/2addr v11, v9

    .line 686
    sub-long v11, v6, v11

    .line 687
    .line 688
    new-instance v3, Lhiz;

    .line 689
    .line 690
    const/16 v6, 0x12

    .line 691
    .line 692
    invoke-direct {v3, v0, v6}, Lhiz;-><init>(Ljava/lang/Object;I)V

    .line 693
    .line 694
    .line 695
    iget-boolean v6, v4, Liho;->b:Z

    .line 696
    .line 697
    if-eqz v6, :cond_22

    .line 698
    .line 699
    sget-object v6, Lzhw;->a:Lzhw;

    .line 700
    .line 701
    invoke-virtual {v6}, Laaxe;->n()Laawz;

    .line 702
    .line 703
    .line 704
    move-result-object v6

    .line 705
    invoke-virtual {v6}, Laawz;->O()V

    .line 706
    .line 707
    .line 708
    iget-object v7, v6, Laawz;->b:Laaxe;

    .line 709
    .line 710
    check-cast v7, Lzhw;

    .line 711
    .line 712
    invoke-static {v5}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 713
    .line 714
    .line 715
    iput-object v5, v7, Lzhw;->d:Lxqz;

    .line 716
    .line 717
    iget v13, v7, Lzhw;->b:I

    .line 718
    .line 719
    or-int/lit8 v13, v13, 0x2

    .line 720
    .line 721
    iput v13, v7, Lzhw;->b:I

    .line 722
    .line 723
    invoke-virtual {v6}, Laawz;->O()V

    .line 724
    .line 725
    .line 726
    iget-object v7, v6, Laawz;->b:Laaxe;

    .line 727
    .line 728
    check-cast v7, Lzhw;

    .line 729
    .line 730
    iget v13, v7, Lzhw;->b:I

    .line 731
    .line 732
    const/16 v21, 0x1

    .line 733
    .line 734
    or-int/lit8 v13, v13, 0x1

    .line 735
    .line 736
    iput v13, v7, Lzhw;->b:I

    .line 737
    .line 738
    iput v8, v7, Lzhw;->c:I

    .line 739
    .line 740
    invoke-virtual {v6}, Laawz;->O()V

    .line 741
    .line 742
    .line 743
    iget-object v7, v6, Laawz;->b:Laaxe;

    .line 744
    .line 745
    check-cast v7, Lzhw;

    .line 746
    .line 747
    iget v13, v7, Lzhw;->b:I

    .line 748
    .line 749
    or-int/lit8 v13, v13, 0x4

    .line 750
    .line 751
    iput v13, v7, Lzhw;->b:I

    .line 752
    .line 753
    iput-wide v9, v7, Lzhw;->e:J

    .line 754
    .line 755
    invoke-virtual {v6}, Laawz;->O()V

    .line 756
    .line 757
    .line 758
    iget-object v7, v6, Laawz;->b:Laaxe;

    .line 759
    .line 760
    check-cast v7, Lzhw;

    .line 761
    .line 762
    iget v13, v7, Lzhw;->b:I

    .line 763
    .line 764
    or-int/lit8 v13, v13, 0x8

    .line 765
    .line 766
    iput v13, v7, Lzhw;->b:I

    .line 767
    .line 768
    iput-wide v11, v7, Lzhw;->f:J

    .line 769
    .line 770
    invoke-virtual {v6}, Laawz;->J()Laaxe;

    .line 771
    .line 772
    .line 773
    move-result-object v6

    .line 774
    check-cast v6, Lzhw;

    .line 775
    .line 776
    invoke-static {v3, v6}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Consumer;Ljava/lang/Object;)V

    .line 777
    .line 778
    .line 779
    sget-object v3, Lihw;->cC:Lomh;

    .line 780
    .line 781
    invoke-interface {v3}, Lomh;->g()Ljava/lang/Object;

    .line 782
    .line 783
    .line 784
    move-result-object v3

    .line 785
    check-cast v3, Ljava/lang/Boolean;

    .line 786
    .line 787
    invoke-virtual {v3}, Ljava/lang/Boolean;->booleanValue()Z

    .line 788
    .line 789
    .line 790
    move-result v3

    .line 791
    if-eqz v3, :cond_18

    .line 792
    .line 793
    sget-object v3, Lihw;->cD:Lona;

    .line 794
    .line 795
    invoke-virtual {v3}, Lona;->l()Laayi;

    .line 796
    .line 797
    .line 798
    move-result-object v3

    .line 799
    check-cast v3, Labao;

    .line 800
    .line 801
    iget-object v3, v3, Labao;->b:Laaxl;

    .line 802
    .line 803
    invoke-interface {v3}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 804
    .line 805
    .line 806
    move-result-object v3

    .line 807
    :goto_9
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 808
    .line 809
    .line 810
    move-result v6

    .line 811
    if-eqz v6, :cond_17

    .line 812
    .line 813
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 814
    .line 815
    .line 816
    move-result-object v6

    .line 817
    check-cast v6, Ljava/lang/Integer;

    .line 818
    .line 819
    invoke-virtual {v6}, Ljava/lang/Integer;->intValue()I

    .line 820
    .line 821
    .line 822
    move-result v6

    .line 823
    if-eq v6, v8, :cond_18

    .line 824
    .line 825
    goto :goto_9

    .line 826
    :cond_17
    sget-object v3, Lihw;->cE:Lomh;

    .line 827
    .line 828
    invoke-interface {v3}, Lomh;->g()Ljava/lang/Object;

    .line 829
    .line 830
    .line 831
    move-result-object v3

    .line 832
    check-cast v3, Ljava/lang/Boolean;

    .line 833
    .line 834
    invoke-virtual {v3}, Ljava/lang/Boolean;->booleanValue()Z

    .line 835
    .line 836
    .line 837
    move-result v3

    .line 838
    if-eqz v3, :cond_22

    .line 839
    .line 840
    :cond_18
    sget-object v3, Lihw;->cE:Lomh;

    .line 841
    .line 842
    invoke-interface {v3}, Lomh;->g()Ljava/lang/Object;

    .line 843
    .line 844
    .line 845
    move-result-object v3

    .line 846
    check-cast v3, Ljava/lang/Boolean;

    .line 847
    .line 848
    invoke-virtual {v3}, Ljava/lang/Boolean;->booleanValue()Z

    .line 849
    .line 850
    .line 851
    move-result v3

    .line 852
    if-eqz v3, :cond_21

    .line 853
    .line 854
    invoke-virtual {v5}, Laaxe;->q()Laawz;

    .line 855
    .line 856
    .line 857
    move-result-object v3

    .line 858
    iget-object v5, v3, Laawz;->b:Laaxe;

    .line 859
    .line 860
    check-cast v5, Lxqz;

    .line 861
    .line 862
    iget v6, v5, Lxqz;->b:I

    .line 863
    .line 864
    and-int/lit8 v6, v6, 0x2

    .line 865
    .line 866
    if-eqz v6, :cond_1a

    .line 867
    .line 868
    iget-object v5, v5, Lxqz;->i:Lxwu;

    .line 869
    .line 870
    if-nez v5, :cond_19

    .line 871
    .line 872
    sget-object v5, Lxwu;->a:Lxwu;

    .line 873
    .line 874
    :cond_19
    invoke-virtual {v5}, Laaxe;->q()Laawz;

    .line 875
    .line 876
    .line 877
    move-result-object v5

    .line 878
    invoke-static {v5}, Liho;->c(Laawz;)Lxwu;

    .line 879
    .line 880
    .line 881
    move-result-object v5

    .line 882
    invoke-virtual {v3}, Laawz;->O()V

    .line 883
    .line 884
    .line 885
    iget-object v6, v3, Laawz;->b:Laaxe;

    .line 886
    .line 887
    check-cast v6, Lxqz;

    .line 888
    .line 889
    invoke-static {v5}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 890
    .line 891
    .line 892
    iput-object v5, v6, Lxqz;->i:Lxwu;

    .line 893
    .line 894
    iget v5, v6, Lxqz;->b:I

    .line 895
    .line 896
    or-int/lit8 v5, v5, 0x2

    .line 897
    .line 898
    iput v5, v6, Lxqz;->b:I

    .line 899
    .line 900
    :cond_1a
    iget-object v5, v3, Laawz;->b:Laaxe;

    .line 901
    .line 902
    check-cast v5, Lxqz;

    .line 903
    .line 904
    iget v6, v5, Lxqz;->b:I

    .line 905
    .line 906
    and-int/lit8 v6, v6, 0x40

    .line 907
    .line 908
    if-eqz v6, :cond_1e

    .line 909
    .line 910
    iget-object v5, v5, Lxqz;->l:Lxpj;

    .line 911
    .line 912
    if-nez v5, :cond_1b

    .line 913
    .line 914
    sget-object v5, Lxpj;->a:Lxpj;

    .line 915
    .line 916
    :cond_1b
    invoke-virtual {v5}, Laaxe;->q()Laawz;

    .line 917
    .line 918
    .line 919
    move-result-object v5

    .line 920
    invoke-virtual {v5}, Laawz;->O()V

    .line 921
    .line 922
    .line 923
    iget-object v6, v5, Laawz;->b:Laaxe;

    .line 924
    .line 925
    check-cast v6, Lxpj;

    .line 926
    .line 927
    iget v7, v6, Lxpj;->b:I

    .line 928
    .line 929
    and-int/lit8 v13, v7, -0x2

    .line 930
    .line 931
    iput v13, v6, Lxpj;->b:I

    .line 932
    .line 933
    const/4 v13, 0x0

    .line 934
    iput v13, v6, Lxpj;->c:I

    .line 935
    .line 936
    and-int/lit8 v7, v7, 0x40

    .line 937
    .line 938
    if-eqz v7, :cond_1d

    .line 939
    .line 940
    iget-object v6, v6, Lxpj;->d:Lxpk;

    .line 941
    .line 942
    if-nez v6, :cond_1c

    .line 943
    .line 944
    sget-object v6, Lxpk;->a:Lxpk;

    .line 945
    .line 946
    :cond_1c
    invoke-virtual {v6}, Laaxe;->q()Laawz;

    .line 947
    .line 948
    .line 949
    move-result-object v6

    .line 950
    invoke-static {v6}, Liho;->a(Laawz;)Lxpk;

    .line 951
    .line 952
    .line 953
    move-result-object v6

    .line 954
    invoke-virtual {v5}, Laawz;->O()V

    .line 955
    .line 956
    .line 957
    iget-object v7, v5, Laawz;->b:Laaxe;

    .line 958
    .line 959
    check-cast v7, Lxpj;

    .line 960
    .line 961
    invoke-static {v6}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 962
    .line 963
    .line 964
    iput-object v6, v7, Lxpj;->d:Lxpk;

    .line 965
    .line 966
    iget v6, v7, Lxpj;->b:I

    .line 967
    .line 968
    or-int/lit8 v6, v6, 0x40

    .line 969
    .line 970
    iput v6, v7, Lxpj;->b:I

    .line 971
    .line 972
    :cond_1d
    invoke-virtual {v5}, Laawz;->J()Laaxe;

    .line 973
    .line 974
    .line 975
    move-result-object v5

    .line 976
    check-cast v5, Lxpj;

    .line 977
    .line 978
    invoke-virtual {v3}, Laawz;->O()V

    .line 979
    .line 980
    .line 981
    iget-object v6, v3, Laawz;->b:Laaxe;

    .line 982
    .line 983
    check-cast v6, Lxqz;

    .line 984
    .line 985
    invoke-static {v5}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 986
    .line 987
    .line 988
    iput-object v5, v6, Lxqz;->l:Lxpj;

    .line 989
    .line 990
    iget v5, v6, Lxqz;->b:I

    .line 991
    .line 992
    or-int/lit8 v5, v5, 0x40

    .line 993
    .line 994
    iput v5, v6, Lxqz;->b:I

    .line 995
    .line 996
    :cond_1e
    iget-object v5, v3, Laawz;->b:Laaxe;

    .line 997
    .line 998
    check-cast v5, Lxqz;

    .line 999
    .line 1000
    iget v6, v5, Lxqz;->b:I

    .line 1001
    .line 1002
    const/high16 v7, 0x40000

    .line 1003
    .line 1004
    and-int/2addr v6, v7

    .line 1005
    if-eqz v6, :cond_20

    .line 1006
    .line 1007
    iget-object v5, v5, Lxqz;->t:Lxwu;

    .line 1008
    .line 1009
    if-nez v5, :cond_1f

    .line 1010
    .line 1011
    sget-object v5, Lxwu;->a:Lxwu;

    .line 1012
    .line 1013
    :cond_1f
    invoke-virtual {v5}, Laaxe;->q()Laawz;

    .line 1014
    .line 1015
    .line 1016
    move-result-object v5

    .line 1017
    invoke-static {v5}, Liho;->c(Laawz;)Lxwu;

    .line 1018
    .line 1019
    .line 1020
    move-result-object v5

    .line 1021
    invoke-virtual {v3}, Laawz;->O()V

    .line 1022
    .line 1023
    .line 1024
    iget-object v6, v3, Laawz;->b:Laaxe;

    .line 1025
    .line 1026
    check-cast v6, Lxqz;

    .line 1027
    .line 1028
    invoke-static {v5}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1029
    .line 1030
    .line 1031
    iput-object v5, v6, Lxqz;->t:Lxwu;

    .line 1032
    .line 1033
    iget v5, v6, Lxqz;->b:I

    .line 1034
    .line 1035
    or-int/2addr v5, v7

    .line 1036
    iput v5, v6, Lxqz;->b:I

    .line 1037
    .line 1038
    :cond_20
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    .line 1039
    .line 1040
    .line 1041
    move-result-object v3

    .line 1042
    move-object v5, v3

    .line 1043
    check-cast v5, Lxqz;

    .line 1044
    .line 1045
    :cond_21
    move-object v7, v5

    .line 1046
    iget-object v6, v4, Liho;->a:Lqhs;

    .line 1047
    .line 1048
    invoke-interface/range {v6 .. v12}, Lqhs;->f(Lxqz;IJJ)V

    .line 1049
    .line 1050
    .line 1051
    :cond_22
    goto/16 :goto_4

    .line 1052
    .line 1053
    :cond_23
    iget-object v1, v1, Lzid;->g:Laaxu;

    .line 1054
    .line 1055
    invoke-interface {v1}, Ljava/util/List;->isEmpty()Z

    .line 1056
    .line 1057
    .line 1058
    move-result v2

    .line 1059
    if-nez v2, :cond_24

    .line 1060
    .line 1061
    sget-object v2, Lsbl;->d:Lsbl;

    .line 1062
    .line 1063
    const/4 v7, 0x1

    .line 1064
    new-array v3, v7, [Ljava/lang/Object;

    .line 1065
    .line 1066
    const/16 v20, 0x0

    .line 1067
    .line 1068
    aput-object v1, v3, v20

    .line 1069
    .line 1070
    invoke-virtual {v0, v2, v3}, Lihp;->c(Lqic;[Ljava/lang/Object;)V

    .line 1071
    .line 1072
    .line 1073
    :cond_24
    return-void
.end method

.method private final l()V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    iput v0, p0, Lihp;->a:I

    .line 3
    .line 4
    iput v0, p0, Lihp;->b:I

    .line 5
    .line 6
    iput v0, p0, Lihp;->c:I

    .line 7
    .line 8
    iput v0, p0, Lihp;->d:I

    .line 9
    .line 10
    iput v0, p0, Lihp;->e:I

    .line 11
    .line 12
    iput v0, p0, Lihp;->f:I

    .line 13
    .line 14
    iput v0, p0, Lihp;->g:I

    .line 15
    .line 16
    iput v0, p0, Lihp;->h:I

    .line 17
    .line 18
    return-void
.end method


# virtual methods
.method public final synthetic a()V
    .locals 0

    .line 1
    return-void
.end method

.method public final b()V
    .locals 0

    .line 1
    iget-object p0, p0, Lihp;->o:Liho;

    .line 2
    .line 3
    iget-object p0, p0, Liho;->a:Lqhs;

    .line 4
    .line 5
    invoke-interface {p0}, Lqhs;->a()V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public final varargs c(Lqic;[Ljava/lang/Object;)V
    .locals 2

    .line 1
    iget-object p0, p0, Lihp;->q:Lqhy;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-interface {p0, p1, p2}, Lqhy;->k(Lqic;[Ljava/lang/Object;)V

    .line 6
    .line 7
    .line 8
    goto :goto_0

    .line 9
    :cond_0
    sget-object p0, Lihp;->m:Lxhg;

    .line 10
    .line 11
    sget-object p1, Lood;->a:Lood;

    .line 12
    .line 13
    invoke-virtual {p0, p1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    const/16 p1, 0x183

    .line 18
    .line 19
    const-string p2, "Latin5NativeMetricsProcessor.java"

    .line 20
    .line 21
    const-string v0, "com/google/android/apps/inputmethod/libs/latin5/Latin5NativeMetricsProcessor"

    .line 22
    .line 23
    const-string v1, "logMetricsInSitu"

    .line 24
    .line 25
    invoke-interface {p0, v0, v1, p1, p2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 26
    .line 27
    .line 28
    move-result-object p0

    .line 29
    check-cast p0, Lxhd;

    .line 30
    .line 31
    const-string p1, "metricsDelegate is not set."

    .line 32
    .line 33
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 34
    .line 35
    .line 36
    :goto_0
    return-void
.end method

.method public final d(Lzic;)V
    .locals 1

    .line 1
    iget-object p1, p1, Lzic;->b:Laaxu;

    .line 2
    .line 3
    invoke-interface {p1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 4
    .line 5
    .line 6
    move-result-object p1

    .line 7
    :goto_0
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    if-eqz v0, :cond_0

    .line 12
    .line 13
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    check-cast v0, Lzid;

    .line 18
    .line 19
    invoke-direct {p0, v0}, Lihp;->k(Lzid;)V

    .line 20
    .line 21
    .line 22
    goto :goto_0

    .line 23
    :cond_0
    invoke-virtual {p0}, Lihp;->j()V

    .line 24
    .line 25
    .line 26
    invoke-direct {p0}, Lihp;->l()V

    .line 27
    .line 28
    .line 29
    return-void
.end method

.method public final e(J)V
    .locals 2

    .line 1
    const-class v0, Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    sget-object v1, Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;->b:Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;

    .line 5
    .line 6
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    iget-object v0, v1, Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;->k:Lgba;

    .line 10
    .line 11
    iget-object v0, v0, Lgba;->g:Lgct;

    .line 12
    .line 13
    iget-object v0, v0, Lgct;->a:Lcom/google/android/keyboard/client/delight5/Decoder;

    .line 14
    .line 15
    invoke-virtual {v0, p1, p2}, Lcom/google/android/keyboard/client/delight5/Decoder;->getMetricsByClientId(J)Lzid;

    .line 16
    .line 17
    .line 18
    move-result-object p1

    .line 19
    invoke-direct {p0, p1}, Lihp;->k(Lzid;)V

    .line 20
    .line 21
    .line 22
    :cond_0
    return-void

    .line 23
    :goto_0
    :try_start_1
    monitor-exit v0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 24
    throw p0

    .line 25
    :catchall_0
    move-exception p0

    .line 26
    goto :goto_0
.end method

.method public final varargs f(Lqic;Lqii;JJ[Ljava/lang/Object;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lihp;->p:Lqia;

    .line 2
    .line 3
    invoke-interface/range {p0 .. p7}, Lqia;->g(Lqic;Lqii;JJ[Ljava/lang/Object;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final g(Lqhy;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lihp;->q:Lqhy;

    .line 2
    .line 3
    return-void
.end method

.method public final h()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public final i()[Lqic;
    .locals 0

    .line 1
    sget-object p0, Lihq;->a:[Lqic;

    .line 2
    .line 3
    return-object p0
.end method

.method public final j()V
    .locals 2

    .line 1
    const-wide/16 v0, 0x0

    .line 2
    .line 3
    iput-wide v0, p0, Lihp;->i:J

    .line 4
    .line 5
    iput-wide v0, p0, Lihp;->j:J

    .line 6
    .line 7
    return-void
.end method
