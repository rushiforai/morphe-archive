.class public final Lffz;
.super Lqhj;
.source "PG"


# static fields
.field public static final a:[Lqic;

.field private static final f:Lxhg;


# instance fields
.field private final g:Lffy;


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
    sget-object v2, Lfhh;->e:Lfhh;

    .line 6
    .line 7
    aput-object v2, v0, v1

    .line 8
    .line 9
    const/4 v1, 0x1

    .line 10
    sget-object v2, Lfhh;->b:Lfhh;

    .line 11
    .line 12
    aput-object v2, v0, v1

    .line 13
    .line 14
    const/4 v1, 0x2

    .line 15
    sget-object v2, Lfhh;->a:Lfhh;

    .line 16
    .line 17
    aput-object v2, v0, v1

    .line 18
    .line 19
    const/4 v1, 0x3

    .line 20
    sget-object v2, Lfhh;->c:Lfhh;

    .line 21
    .line 22
    aput-object v2, v0, v1

    .line 23
    .line 24
    const/4 v1, 0x4

    .line 25
    sget-object v2, Lfhh;->d:Lfhh;

    .line 26
    .line 27
    aput-object v2, v0, v1

    .line 28
    .line 29
    const/4 v1, 0x5

    .line 30
    sget-object v2, Lfhh;->f:Lfhh;

    .line 31
    .line 32
    aput-object v2, v0, v1

    .line 33
    .line 34
    const/4 v1, 0x6

    .line 35
    sget-object v2, Lfhh;->g:Lfhh;

    .line 36
    .line 37
    aput-object v2, v0, v1

    .line 38
    .line 39
    sput-object v0, Lffz;->a:[Lqic;

    .line 40
    .line 41
    const-string v0, "com/google/android/apps/inputmethod/latin/signboard/SignboardMetricsProcessorHelper"

    .line 42
    .line 43
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 44
    .line 45
    .line 46
    move-result-object v0

    .line 47
    sput-object v0, Lffz;->f:Lxhg;

    .line 48
    .line 49
    return-void
.end method

.method public constructor <init>(Lffy;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Lqhj;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lffz;->g:Lffy;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a()[Lqic;
    .locals 0

    .line 1
    sget-object p0, Lffz;->a:[Lqic;

    .line 2
    .line 3
    return-object p0
.end method

.method protected final b(Lqic;[Ljava/lang/Object;)Z
    .locals 13

    .line 1
    sget-object v0, Lfhh;->e:Lfhh;

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    const/4 v2, 0x0

    .line 5
    if-ne v0, p1, :cond_3

    .line 6
    .line 7
    iget-object p0, p0, Lffz;->g:Lffy;

    .line 8
    .line 9
    aget-object p1, p2, v2

    .line 10
    .line 11
    check-cast p1, Ljava/lang/String;

    .line 12
    .line 13
    iget p2, p0, Lffy;->d:I

    .line 14
    .line 15
    invoke-static {}, La$$ExternalSyntheticApiModelOutline1;->m$1()Landroid/icu/text/BreakIterator;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    invoke-static {v0, p1}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/icu/text/BreakIterator;Ljava/lang/String;)V

    .line 20
    .line 21
    .line 22
    invoke-virtual {p1}, Ljava/lang/String;->length()I

    .line 23
    .line 24
    .line 25
    move-result v3

    .line 26
    move v4, v2

    .line 27
    :goto_0
    if-ge v2, v3, :cond_2

    .line 28
    .line 29
    invoke-static {v0}, La$$ExternalSyntheticApiModelOutline1;->m$2(Landroid/icu/text/BreakIterator;)I

    .line 30
    .line 31
    .line 32
    move-result v5

    .line 33
    if-gt v5, v3, :cond_2

    .line 34
    .line 35
    if-ltz v5, :cond_2

    .line 36
    .line 37
    :goto_1
    if-ge v2, v5, :cond_1

    .line 38
    .line 39
    invoke-virtual {p1, v2}, Ljava/lang/String;->codePointAt(I)I

    .line 40
    .line 41
    .line 42
    move-result v6

    .line 43
    invoke-static {v6}, Ljava/lang/Character;->charCount(I)I

    .line 44
    .line 45
    .line 46
    move-result v7

    .line 47
    add-int/2addr v2, v7

    .line 48
    invoke-static {v6}, Ljava/lang/Character;->isLetterOrDigit(I)Z

    .line 49
    .line 50
    .line 51
    move-result v6

    .line 52
    if-eqz v6, :cond_0

    .line 53
    .line 54
    add-int/lit8 v4, v4, 0x1

    .line 55
    .line 56
    goto :goto_2

    .line 57
    :cond_0
    goto :goto_1

    .line 58
    :cond_1
    :goto_2
    move v2, v5

    .line 59
    goto :goto_0

    .line 60
    :cond_2
    add-int/2addr p2, v4

    .line 61
    iput p2, p0, Lffy;->d:I

    .line 62
    .line 63
    return v1

    .line 64
    :cond_3
    sget-object v0, Lfhh;->b:Lfhh;

    .line 65
    .line 66
    const-wide/16 v3, 0x0

    .line 67
    .line 68
    if-ne v0, p1, :cond_6

    .line 69
    .line 70
    iget-object p0, p0, Lffz;->g:Lffy;

    .line 71
    .line 72
    invoke-virtual {p0}, Lffy;->c()V

    .line 73
    .line 74
    .line 75
    iget-wide p1, p0, Lffy;->j:J

    .line 76
    .line 77
    cmp-long v0, p1, v3

    .line 78
    .line 79
    if-lez v0, :cond_4

    .line 80
    .line 81
    iget-object v0, p0, Lffy;->a:Lqia;

    .line 82
    .line 83
    check-cast v0, Lqhj;

    .line 84
    .line 85
    iget-wide v3, v0, Lqhj;->c:J

    .line 86
    .line 87
    sub-long/2addr v3, p1

    .line 88
    long-to-int p1, v3

    .line 89
    goto :goto_3

    .line 90
    :cond_4
    move p1, v2

    .line 91
    :goto_3
    iget-object v3, p0, Lffy;->b:Lqhs;

    .line 92
    .line 93
    sget-object p2, Lxqz;->a:Lxqz;

    .line 94
    .line 95
    invoke-virtual {p2}, Laaxe;->n()Laawz;

    .line 96
    .line 97
    .line 98
    move-result-object p2

    .line 99
    iget-object v0, p0, Lffy;->c:Landroid/content/Context;

    .line 100
    .line 101
    invoke-static {v0}, Lqjq;->a(Landroid/content/Context;)Lqjq;

    .line 102
    .line 103
    .line 104
    move-result-object v4

    .line 105
    iget-object v4, v4, Lqjq;->a:Lxtr;

    .line 106
    .line 107
    invoke-virtual {p2}, Laawz;->O()V

    .line 108
    .line 109
    .line 110
    iget-object v5, p2, Laawz;->b:Laaxe;

    .line 111
    .line 112
    check-cast v5, Lxqz;

    .line 113
    .line 114
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 115
    .line 116
    .line 117
    iput-object v4, v5, Lxqz;->E:Lxtr;

    .line 118
    .line 119
    iget v4, v5, Lxqz;->b:I

    .line 120
    .line 121
    const/high16 v6, 0x40000000    # 2.0f

    .line 122
    .line 123
    or-int/2addr v4, v6

    .line 124
    iput v4, v5, Lxqz;->b:I

    .line 125
    .line 126
    sget-object v4, Lxvh;->a:Lxvh;

    .line 127
    .line 128
    invoke-virtual {v4}, Laaxe;->n()Laawz;

    .line 129
    .line 130
    .line 131
    move-result-object v4

    .line 132
    iget v5, p0, Lffy;->d:I

    .line 133
    .line 134
    invoke-virtual {v4}, Laawz;->O()V

    .line 135
    .line 136
    .line 137
    iget-object v7, v4, Laawz;->b:Laaxe;

    .line 138
    .line 139
    check-cast v7, Lxvh;

    .line 140
    .line 141
    iget v8, v7, Lxvh;->b:I

    .line 142
    .line 143
    const/4 v10, 0x2

    .line 144
    or-int/2addr v8, v10

    .line 145
    iput v8, v7, Lxvh;->b:I

    .line 146
    .line 147
    iput v5, v7, Lxvh;->d:I

    .line 148
    .line 149
    iget v5, p0, Lffy;->g:I

    .line 150
    .line 151
    invoke-virtual {v4}, Laawz;->O()V

    .line 152
    .line 153
    .line 154
    iget-object v7, v4, Laawz;->b:Laaxe;

    .line 155
    .line 156
    check-cast v7, Lxvh;

    .line 157
    .line 158
    iget v8, v7, Lxvh;->b:I

    .line 159
    .line 160
    const/4 v11, 0x4

    .line 161
    or-int/2addr v8, v11

    .line 162
    iput v8, v7, Lxvh;->b:I

    .line 163
    .line 164
    iput v5, v7, Lxvh;->e:I

    .line 165
    .line 166
    iget v5, p0, Lffy;->e:I

    .line 167
    .line 168
    invoke-virtual {v4}, Laawz;->O()V

    .line 169
    .line 170
    .line 171
    iget-object v7, v4, Laawz;->b:Laaxe;

    .line 172
    .line 173
    check-cast v7, Lxvh;

    .line 174
    .line 175
    iget v8, v7, Lxvh;->b:I

    .line 176
    .line 177
    or-int/2addr v8, v1

    .line 178
    iput v8, v7, Lxvh;->b:I

    .line 179
    .line 180
    iput v5, v7, Lxvh;->c:I

    .line 181
    .line 182
    iget v5, p0, Lffy;->h:I

    .line 183
    .line 184
    invoke-virtual {v4}, Laawz;->O()V

    .line 185
    .line 186
    .line 187
    iget-object v7, v4, Laawz;->b:Laaxe;

    .line 188
    .line 189
    check-cast v7, Lxvh;

    .line 190
    .line 191
    iget v8, v7, Lxvh;->b:I

    .line 192
    .line 193
    or-int/lit8 v8, v8, 0x8

    .line 194
    .line 195
    iput v8, v7, Lxvh;->b:I

    .line 196
    .line 197
    iput v5, v7, Lxvh;->f:I

    .line 198
    .line 199
    iget v5, p0, Lffy;->f:I

    .line 200
    .line 201
    invoke-virtual {v4}, Laawz;->O()V

    .line 202
    .line 203
    .line 204
    iget-object v7, v4, Laawz;->b:Laaxe;

    .line 205
    .line 206
    check-cast v7, Lxvh;

    .line 207
    .line 208
    iget v8, v7, Lxvh;->b:I

    .line 209
    .line 210
    or-int/lit8 v8, v8, 0x10

    .line 211
    .line 212
    iput v8, v7, Lxvh;->b:I

    .line 213
    .line 214
    iput v5, v7, Lxvh;->g:I

    .line 215
    .line 216
    iget-boolean v5, p0, Lffy;->k:Z

    .line 217
    .line 218
    invoke-virtual {v4}, Laawz;->O()V

    .line 219
    .line 220
    .line 221
    iget-object v7, v4, Laawz;->b:Laaxe;

    .line 222
    .line 223
    check-cast v7, Lxvh;

    .line 224
    .line 225
    iget v8, v7, Lxvh;->b:I

    .line 226
    .line 227
    or-int/lit8 v8, v8, 0x20

    .line 228
    .line 229
    iput v8, v7, Lxvh;->b:I

    .line 230
    .line 231
    iput-boolean v5, v7, Lxvh;->h:Z

    .line 232
    .line 233
    invoke-virtual {v4}, Laawz;->O()V

    .line 234
    .line 235
    .line 236
    iget-object v5, v4, Laawz;->b:Laaxe;

    .line 237
    .line 238
    check-cast v5, Lxvh;

    .line 239
    .line 240
    iget v7, v5, Lxvh;->b:I

    .line 241
    .line 242
    or-int/lit8 v7, v7, 0x40

    .line 243
    .line 244
    iput v7, v5, Lxvh;->b:I

    .line 245
    .line 246
    iput p1, v5, Lxvh;->i:I

    .line 247
    .line 248
    invoke-virtual {v4}, Laawz;->J()Laaxe;

    .line 249
    .line 250
    .line 251
    move-result-object v4

    .line 252
    check-cast v4, Lxvh;

    .line 253
    .line 254
    invoke-virtual {p2}, Laawz;->O()V

    .line 255
    .line 256
    .line 257
    iget-object v5, p2, Laawz;->b:Laaxe;

    .line 258
    .line 259
    check-cast v5, Lxqz;

    .line 260
    .line 261
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 262
    .line 263
    .line 264
    iput-object v4, v5, Lxqz;->bm:Lxvh;

    .line 265
    .line 266
    iget v4, v5, Lxqz;->f:I

    .line 267
    .line 268
    or-int/2addr v4, v6

    .line 269
    iput v4, v5, Lxqz;->f:I

    .line 270
    .line 271
    invoke-virtual {p2}, Laawz;->J()Laaxe;

    .line 272
    .line 273
    .line 274
    move-result-object p2

    .line 275
    move-object v4, p2

    .line 276
    check-cast v4, Lxqz;

    .line 277
    .line 278
    iget-object p2, p0, Lffy;->a:Lqia;

    .line 279
    .line 280
    check-cast p2, Lqhj;

    .line 281
    .line 282
    iget-wide v6, p2, Lqhj;->c:J

    .line 283
    .line 284
    iget-wide v8, p2, Lqhj;->d:J

    .line 285
    .line 286
    const/16 v5, 0x1dd

    .line 287
    .line 288
    invoke-interface/range {v3 .. v9}, Lqhs;->f(Lxqz;IJJ)V

    .line 289
    .line 290
    .line 291
    invoke-static {v0}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 292
    .line 293
    .line 294
    move-result-object p2

    .line 295
    const-string v3, "signboard_show_metrics_toast"

    .line 296
    .line 297
    invoke-virtual {p2, v3, v2, v2}, Lqzm;->am(Ljava/lang/String;ZZ)Z

    .line 298
    .line 299
    .line 300
    move-result p2

    .line 301
    if-eqz p2, :cond_5

    .line 302
    .line 303
    sget-object p2, Ljava/util/Locale;->US:Ljava/util/Locale;

    .line 304
    .line 305
    iget v3, p0, Lffy;->d:I

    .line 306
    .line 307
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 308
    .line 309
    .line 310
    move-result-object v3

    .line 311
    const/4 v4, 0x7

    .line 312
    new-array v4, v4, [Ljava/lang/Object;

    .line 313
    .line 314
    aput-object v3, v4, v2

    .line 315
    .line 316
    iget v3, p0, Lffy;->g:I

    .line 317
    .line 318
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 319
    .line 320
    .line 321
    move-result-object v3

    .line 322
    aput-object v3, v4, v1

    .line 323
    .line 324
    iget v3, p0, Lffy;->e:I

    .line 325
    .line 326
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 327
    .line 328
    .line 329
    move-result-object v3

    .line 330
    aput-object v3, v4, v10

    .line 331
    .line 332
    iget v3, p0, Lffy;->h:I

    .line 333
    .line 334
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 335
    .line 336
    .line 337
    move-result-object v3

    .line 338
    const/4 v5, 0x3

    .line 339
    aput-object v3, v4, v5

    .line 340
    .line 341
    iget v3, p0, Lffy;->f:I

    .line 342
    .line 343
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 344
    .line 345
    .line 346
    move-result-object v3

    .line 347
    aput-object v3, v4, v11

    .line 348
    .line 349
    iget-boolean v3, p0, Lffy;->k:Z

    .line 350
    .line 351
    invoke-static {v3}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 352
    .line 353
    .line 354
    move-result-object v3

    .line 355
    const/4 v5, 0x5

    .line 356
    aput-object v3, v4, v5

    .line 357
    .line 358
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 359
    .line 360
    .line 361
    move-result-object p1

    .line 362
    const/4 v3, 0x6

    .line 363
    aput-object p1, v4, v3

    .line 364
    .line 365
    const-string p1, "Metrics:\nWord Committed: %d\nWord Deleted: %d\nSigning Duration: %d ms\nWord Modified: %d\nSessions Exceed 60s: %d\nIn Sign Language Editor: %b\nSession Duration: %d ms"

    .line 366
    .line 367
    invoke-static {p2, p1, v4}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 368
    .line 369
    .line 370
    move-result-object p1

    .line 371
    invoke-static {v0, v1, p1, v1}, Lnrp;->ak(Landroid/content/Context;ILjava/lang/CharSequence;Z)V

    .line 372
    .line 373
    .line 374
    :cond_5
    iput v2, p0, Lffy;->h:I

    .line 375
    .line 376
    iput v2, p0, Lffy;->g:I

    .line 377
    .line 378
    iput v2, p0, Lffy;->e:I

    .line 379
    .line 380
    iput v2, p0, Lffy;->d:I

    .line 381
    .line 382
    const-wide/16 p1, -0x1

    .line 383
    .line 384
    iput-wide p1, p0, Lffy;->i:J

    .line 385
    .line 386
    iput-wide p1, p0, Lffy;->j:J

    .line 387
    .line 388
    iput v2, p0, Lffy;->f:I

    .line 389
    .line 390
    iput-boolean v2, p0, Lffy;->k:Z

    .line 391
    .line 392
    return v1

    .line 393
    :cond_6
    sget-object v0, Lfhh;->a:Lfhh;

    .line 394
    .line 395
    if-ne v0, p1, :cond_7

    .line 396
    .line 397
    iget-object p0, p0, Lffz;->g:Lffy;

    .line 398
    .line 399
    iget-object p1, p0, Lffy;->c:Landroid/content/Context;

    .line 400
    .line 401
    const-string p2, "signLanguage"

    .line 402
    .line 403
    invoke-static {}, Lpmj;->a()Landroid/view/inputmethod/EditorInfo;

    .line 404
    .line 405
    .line 406
    move-result-object v0

    .line 407
    invoke-static {p1, p2, v0}, Lodi;->w(Landroid/content/Context;Ljava/lang/String;Landroid/view/inputmethod/EditorInfo;)Z

    .line 408
    .line 409
    .line 410
    move-result p1

    .line 411
    iput-boolean p1, p0, Lffy;->k:Z

    .line 412
    .line 413
    iget-wide p1, p0, Lffy;->j:J

    .line 414
    .line 415
    cmp-long p1, p1, v3

    .line 416
    .line 417
    if-gez p1, :cond_18

    .line 418
    .line 419
    iget-object p1, p0, Lffy;->a:Lqia;

    .line 420
    .line 421
    check-cast p1, Lqhj;

    .line 422
    .line 423
    iget-wide p1, p1, Lqhj;->c:J

    .line 424
    .line 425
    iput-wide p1, p0, Lffy;->j:J

    .line 426
    .line 427
    return v1

    .line 428
    :cond_7
    sget-object v0, Lfhh;->c:Lfhh;

    .line 429
    .line 430
    if-ne v0, p1, :cond_8

    .line 431
    .line 432
    iget-object p0, p0, Lffz;->g:Lffy;

    .line 433
    .line 434
    iget-wide p1, p0, Lffy;->i:J

    .line 435
    .line 436
    cmp-long p1, p1, v3

    .line 437
    .line 438
    if-gez p1, :cond_18

    .line 439
    .line 440
    iget-object p1, p0, Lffy;->a:Lqia;

    .line 441
    .line 442
    check-cast p1, Lqhj;

    .line 443
    .line 444
    iget-wide p1, p1, Lqhj;->c:J

    .line 445
    .line 446
    iput-wide p1, p0, Lffy;->i:J

    .line 447
    .line 448
    return v1

    .line 449
    :cond_8
    sget-object v0, Lfhh;->d:Lfhh;

    .line 450
    .line 451
    if-ne v0, p1, :cond_9

    .line 452
    .line 453
    iget-object p0, p0, Lffz;->g:Lffy;

    .line 454
    .line 455
    invoke-virtual {p0}, Lffy;->c()V

    .line 456
    .line 457
    .line 458
    return v1

    .line 459
    :cond_9
    sget-object v0, Lfhh;->f:Lfhh;

    .line 460
    .line 461
    if-ne v0, p1, :cond_16

    .line 462
    .line 463
    iget-object p0, p0, Lffz;->g:Lffy;

    .line 464
    .line 465
    aget-object p1, p2, v2

    .line 466
    .line 467
    check-cast p1, Ljava/lang/CharSequence;

    .line 468
    .line 469
    aget-object p2, p2, v1

    .line 470
    .line 471
    check-cast p2, Landroid/util/Range;

    .line 472
    .line 473
    sget-object v0, Lfhg;->a:Landroid/icu/text/BreakIterator;

    .line 474
    .line 475
    new-instance v0, Ljava/util/ArrayList;

    .line 476
    .line 477
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 478
    .line 479
    .line 480
    instance-of v3, p1, Landroid/text/Spanned;

    .line 481
    .line 482
    if-eqz v3, :cond_e

    .line 483
    .line 484
    move-object v4, p1

    .line 485
    check-cast v4, Landroid/text/Spanned;

    .line 486
    .line 487
    invoke-virtual {p2}, Landroid/util/Range;->getLower()Ljava/lang/Comparable;

    .line 488
    .line 489
    .line 490
    move-result-object v5

    .line 491
    check-cast v5, Ljava/lang/Integer;

    .line 492
    .line 493
    invoke-virtual {v5}, Ljava/lang/Integer;->intValue()I

    .line 494
    .line 495
    .line 496
    move-result v5

    .line 497
    invoke-virtual {p2}, Landroid/util/Range;->getUpper()Ljava/lang/Comparable;

    .line 498
    .line 499
    .line 500
    move-result-object v6

    .line 501
    check-cast v6, Ljava/lang/Integer;

    .line 502
    .line 503
    invoke-virtual {v6}, Ljava/lang/Integer;->intValue()I

    .line 504
    .line 505
    .line 506
    move-result v6

    .line 507
    invoke-static {p1, v5}, Lfhg;->a(Ljava/lang/CharSequence;I)Landroid/util/Range;

    .line 508
    .line 509
    .line 510
    move-result-object v7

    .line 511
    invoke-static {p1, v6}, Lfhg;->a(Ljava/lang/CharSequence;I)Landroid/util/Range;

    .line 512
    .line 513
    .line 514
    move-result-object v8

    .line 515
    if-eqz v7, :cond_a

    .line 516
    .line 517
    invoke-static {v4, v7}, Lfhg;->i(Landroid/text/Spanned;Landroid/util/Range;)Z

    .line 518
    .line 519
    .line 520
    move-result v9

    .line 521
    if-eqz v9, :cond_a

    .line 522
    .line 523
    move v9, v1

    .line 524
    goto :goto_4

    .line 525
    :cond_a
    move v9, v2

    .line 526
    :goto_4
    if-eqz v8, :cond_b

    .line 527
    .line 528
    invoke-static {v4, v8}, Lfhg;->i(Landroid/text/Spanned;Landroid/util/Range;)Z

    .line 529
    .line 530
    .line 531
    move-result v10

    .line 532
    if-eqz v10, :cond_b

    .line 533
    .line 534
    move v10, v1

    .line 535
    goto :goto_5

    .line 536
    :cond_b
    move v10, v2

    .line 537
    :goto_5
    if-eqz v9, :cond_c

    .line 538
    .line 539
    invoke-virtual {v7}, Landroid/util/Range;->getUpper()Ljava/lang/Comparable;

    .line 540
    .line 541
    .line 542
    move-result-object v9

    .line 543
    check-cast v9, Ljava/lang/Integer;

    .line 544
    .line 545
    invoke-virtual {v9}, Ljava/lang/Integer;->intValue()I

    .line 546
    .line 547
    .line 548
    move-result v9

    .line 549
    invoke-static {v9, v6}, Ljava/lang/Math;->min(II)I

    .line 550
    .line 551
    .line 552
    move-result v9

    .line 553
    if-ge v5, v9, :cond_c

    .line 554
    .line 555
    invoke-interface {v4, v5, v9}, Landroid/text/Spanned;->subSequence(II)Ljava/lang/CharSequence;

    .line 556
    .line 557
    .line 558
    move-result-object v9

    .line 559
    invoke-interface {v9}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 560
    .line 561
    .line 562
    move-result-object v9

    .line 563
    invoke-interface {v0, v9}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 564
    .line 565
    .line 566
    :cond_c
    if-eqz v10, :cond_e

    .line 567
    .line 568
    if-eqz v7, :cond_d

    .line 569
    .line 570
    invoke-virtual {v7, v8}, Landroid/util/Range;->equals(Ljava/lang/Object;)Z

    .line 571
    .line 572
    .line 573
    move-result v7

    .line 574
    if-nez v7, :cond_e

    .line 575
    .line 576
    :cond_d
    invoke-virtual {v8}, Landroid/util/Range;->getLower()Ljava/lang/Comparable;

    .line 577
    .line 578
    .line 579
    move-result-object v7

    .line 580
    check-cast v7, Ljava/lang/Integer;

    .line 581
    .line 582
    invoke-virtual {v7}, Ljava/lang/Integer;->intValue()I

    .line 583
    .line 584
    .line 585
    move-result v7

    .line 586
    invoke-static {v7, v5}, Ljava/lang/Math;->max(II)I

    .line 587
    .line 588
    .line 589
    move-result v5

    .line 590
    if-ge v5, v6, :cond_e

    .line 591
    .line 592
    invoke-interface {v4, v5, v6}, Landroid/text/Spanned;->subSequence(II)Ljava/lang/CharSequence;

    .line 593
    .line 594
    .line 595
    move-result-object v4

    .line 596
    invoke-interface {v4}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 597
    .line 598
    .line 599
    move-result-object v4

    .line 600
    invoke-interface {v0, v4}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 601
    .line 602
    .line 603
    :cond_e
    new-instance v4, Ljava/util/ArrayList;

    .line 604
    .line 605
    invoke-direct {v4}, Ljava/util/ArrayList;-><init>()V

    .line 606
    .line 607
    .line 608
    if-eqz v3, :cond_11

    .line 609
    .line 610
    check-cast p1, Landroid/text/Spanned;

    .line 611
    .line 612
    invoke-virtual {p2}, Landroid/util/Range;->getLower()Ljava/lang/Comparable;

    .line 613
    .line 614
    .line 615
    move-result-object v3

    .line 616
    check-cast v3, Ljava/lang/Integer;

    .line 617
    .line 618
    invoke-virtual {v3}, Ljava/lang/Integer;->intValue()I

    .line 619
    .line 620
    .line 621
    move-result v3

    .line 622
    invoke-virtual {p2}, Landroid/util/Range;->getUpper()Ljava/lang/Comparable;

    .line 623
    .line 624
    .line 625
    move-result-object p2

    .line 626
    check-cast p2, Ljava/lang/Integer;

    .line 627
    .line 628
    invoke-virtual {p2}, Ljava/lang/Integer;->intValue()I

    .line 629
    .line 630
    .line 631
    move-result p2

    .line 632
    const-class v5, Lfhf;

    .line 633
    .line 634
    invoke-interface {p1, v3, p2, v5}, Landroid/text/Spanned;->getSpans(IILjava/lang/Class;)[Ljava/lang/Object;

    .line 635
    .line 636
    .line 637
    move-result-object v5

    .line 638
    check-cast v5, [Lfhf;

    .line 639
    .line 640
    new-instance v6, Ljava/util/ArrayList;

    .line 641
    .line 642
    invoke-direct {v6}, Ljava/util/ArrayList;-><init>()V

    .line 643
    .line 644
    .line 645
    array-length v7, v5

    .line 646
    move v8, v2

    .line 647
    :goto_6
    if-ge v8, v7, :cond_10

    .line 648
    .line 649
    aget-object v9, v5, v8

    .line 650
    .line 651
    invoke-interface {p1, v9}, Landroid/text/Spanned;->getSpanStart(Ljava/lang/Object;)I

    .line 652
    .line 653
    .line 654
    move-result v10

    .line 655
    invoke-interface {p1, v9}, Landroid/text/Spanned;->getSpanEnd(Ljava/lang/Object;)I

    .line 656
    .line 657
    .line 658
    move-result v9

    .line 659
    invoke-static {v10, v3}, Ljava/lang/Math;->max(II)I

    .line 660
    .line 661
    .line 662
    move-result v10

    .line 663
    invoke-static {v9, p2}, Ljava/lang/Math;->min(II)I

    .line 664
    .line 665
    .line 666
    move-result v9

    .line 667
    if-ge v10, v9, :cond_f

    .line 668
    .line 669
    new-instance v11, Lfhe;

    .line 670
    .line 671
    invoke-interface {p1, v10, v9}, Landroid/text/Spanned;->subSequence(II)Ljava/lang/CharSequence;

    .line 672
    .line 673
    .line 674
    move-result-object v9

    .line 675
    invoke-interface {v9}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 676
    .line 677
    .line 678
    move-result-object v9

    .line 679
    invoke-direct {v11, v10, v9}, Lfhe;-><init>(ILjava/lang/String;)V

    .line 680
    .line 681
    .line 682
    invoke-interface {v6, v11}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 683
    .line 684
    .line 685
    :cond_f
    add-int/lit8 v8, v8, 0x1

    .line 686
    .line 687
    goto :goto_6

    .line 688
    :cond_10
    new-instance p1, Lagm;

    .line 689
    .line 690
    const/16 p2, 0xe

    .line 691
    .line 692
    invoke-direct {p1, p2}, Lagm;-><init>(I)V

    .line 693
    .line 694
    .line 695
    invoke-static {v6, p1}, Lj$/util/List$-EL;->sort(Ljava/util/List;Ljava/util/Comparator;)V

    .line 696
    .line 697
    .line 698
    invoke-interface {v6}, Ljava/util/List;->size()I

    .line 699
    .line 700
    .line 701
    move-result p1

    .line 702
    move p2, v2

    .line 703
    :goto_7
    if-ge p2, p1, :cond_11

    .line 704
    .line 705
    invoke-interface {v6, p2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 706
    .line 707
    .line 708
    move-result-object v3

    .line 709
    check-cast v3, Lfhe;

    .line 710
    .line 711
    iget-object v3, v3, Lfhe;->b:Ljava/lang/String;

    .line 712
    .line 713
    invoke-interface {v4, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 714
    .line 715
    .line 716
    add-int/lit8 p2, p2, 0x1

    .line 717
    .line 718
    goto :goto_7

    .line 719
    :cond_11
    invoke-interface {v4}, Ljava/util/List;->isEmpty()Z

    .line 720
    .line 721
    .line 722
    move-result p1

    .line 723
    if-nez p1, :cond_15

    .line 724
    .line 725
    invoke-interface {v4}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 726
    .line 727
    .line 728
    move-result-object p1

    .line 729
    :goto_8
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 730
    .line 731
    .line 732
    move-result p2

    .line 733
    if-eqz p2, :cond_15

    .line 734
    .line 735
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 736
    .line 737
    .line 738
    move-result-object p2

    .line 739
    check-cast p2, Ljava/lang/String;

    .line 740
    .line 741
    invoke-static {p2}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 742
    .line 743
    .line 744
    move-result v3

    .line 745
    if-nez v3, :cond_14

    .line 746
    .line 747
    sget-object v3, Lfhg;->a:Landroid/icu/text/BreakIterator;

    .line 748
    .line 749
    invoke-static {v3, p2}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/icu/text/BreakIterator;Ljava/lang/String;)V

    .line 750
    .line 751
    .line 752
    invoke-static {v3}, La$$ExternalSyntheticApiModelOutline1;->m$3(Landroid/icu/text/BreakIterator;)I

    .line 753
    .line 754
    .line 755
    move-result v4

    .line 756
    invoke-static {v3}, La$$ExternalSyntheticApiModelOutline1;->m$2(Landroid/icu/text/BreakIterator;)I

    .line 757
    .line 758
    .line 759
    move-result v5

    .line 760
    move v12, v5

    .line 761
    move v5, v4

    .line 762
    move v4, v12

    .line 763
    :goto_9
    const/4 v6, -0x1

    .line 764
    if-eq v4, v6, :cond_14

    .line 765
    .line 766
    :goto_a
    if-ge v5, v4, :cond_13

    .line 767
    .line 768
    invoke-virtual {p2, v5}, Ljava/lang/String;->charAt(I)C

    .line 769
    .line 770
    .line 771
    move-result v6

    .line 772
    invoke-static {v6}, Ljava/lang/Character;->isLetterOrDigit(C)Z

    .line 773
    .line 774
    .line 775
    move-result v6

    .line 776
    if-eqz v6, :cond_12

    .line 777
    .line 778
    add-int/lit8 v2, v2, 0x1

    .line 779
    .line 780
    goto :goto_b

    .line 781
    :cond_12
    add-int/lit8 v5, v5, 0x1

    .line 782
    .line 783
    goto :goto_a

    .line 784
    :cond_13
    :goto_b
    invoke-static {v3}, La$$ExternalSyntheticApiModelOutline1;->m$2(Landroid/icu/text/BreakIterator;)I

    .line 785
    .line 786
    .line 787
    move-result v5

    .line 788
    move v12, v5

    .line 789
    move v5, v4

    .line 790
    move v4, v12

    .line 791
    goto :goto_9

    .line 792
    :cond_14
    goto :goto_8

    .line 793
    :cond_15
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 794
    .line 795
    .line 796
    move-result p1

    .line 797
    iget p2, p0, Lffy;->h:I

    .line 798
    .line 799
    add-int/2addr p2, p1

    .line 800
    iput p2, p0, Lffy;->h:I

    .line 801
    .line 802
    iget p2, p0, Lffy;->g:I

    .line 803
    .line 804
    sub-int/2addr v2, p1

    .line 805
    add-int/2addr p2, v2

    .line 806
    iput p2, p0, Lffy;->g:I

    .line 807
    .line 808
    goto :goto_c

    .line 809
    :cond_16
    sget-object p2, Lfhh;->g:Lfhh;

    .line 810
    .line 811
    if-ne p2, p1, :cond_17

    .line 812
    .line 813
    iget-object p0, p0, Lffz;->g:Lffy;

    .line 814
    .line 815
    iget p1, p0, Lffy;->h:I

    .line 816
    .line 817
    add-int/2addr p1, v1

    .line 818
    iput p1, p0, Lffy;->h:I

    .line 819
    .line 820
    goto :goto_c

    .line 821
    :cond_17
    sget-object p0, Lffz;->f:Lxhg;

    .line 822
    .line 823
    sget-object p2, Lood;->a:Lood;

    .line 824
    .line 825
    invoke-virtual {p0, p2}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 826
    .line 827
    .line 828
    move-result-object p0

    .line 829
    const/16 p2, 0x31

    .line 830
    .line 831
    const-string v0, "SignboardMetricsProcessorHelper.java"

    .line 832
    .line 833
    const-string v1, "com/google/android/apps/inputmethod/latin/signboard/SignboardMetricsProcessorHelper"

    .line 834
    .line 835
    const-string v3, "doProcessMetrics"

    .line 836
    .line 837
    invoke-interface {p0, v1, v3, p2, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 838
    .line 839
    .line 840
    move-result-object p0

    .line 841
    check-cast p0, Lxhd;

    .line 842
    .line 843
    const-string p2, "unhandled metricsType: %s"

    .line 844
    .line 845
    invoke-interface {p0, p2, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 846
    .line 847
    .line 848
    move v1, v2

    .line 849
    :cond_18
    :goto_c
    return v1
.end method
