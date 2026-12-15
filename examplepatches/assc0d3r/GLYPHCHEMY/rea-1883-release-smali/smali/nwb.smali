.class public final Lnwb;
.super Lqhj;
.source "PG"


# static fields
.field public static final a:[Lqic;

.field private static final f:Lxhg;


# instance fields
.field private final g:Lnwa;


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
    sget-object v2, Lnwc;->f:Lnwc;

    .line 6
    .line 7
    aput-object v2, v0, v1

    .line 8
    .line 9
    const/4 v1, 0x1

    .line 10
    sget-object v2, Lnwc;->e:Lnwc;

    .line 11
    .line 12
    aput-object v2, v0, v1

    .line 13
    .line 14
    const/4 v1, 0x2

    .line 15
    sget-object v2, Lnwc;->d:Lnwc;

    .line 16
    .line 17
    aput-object v2, v0, v1

    .line 18
    .line 19
    const/4 v1, 0x3

    .line 20
    sget-object v2, Lnwc;->c:Lnwc;

    .line 21
    .line 22
    aput-object v2, v0, v1

    .line 23
    .line 24
    const/4 v1, 0x4

    .line 25
    sget-object v2, Lnwc;->g:Lnwc;

    .line 26
    .line 27
    aput-object v2, v0, v1

    .line 28
    .line 29
    const/4 v1, 0x5

    .line 30
    sget-object v2, Lnwc;->b:Lnwc;

    .line 31
    .line 32
    aput-object v2, v0, v1

    .line 33
    .line 34
    const/4 v1, 0x6

    .line 35
    sget-object v2, Lnwc;->a:Lnwc;

    .line 36
    .line 37
    aput-object v2, v0, v1

    .line 38
    .line 39
    sput-object v0, Lnwb;->a:[Lqic;

    .line 40
    .line 41
    const-string v0, "com/google/android/libraries/inputmethod/contentsuggestion/metrics/ContentSuggestionMetricsProcessorHelper"

    .line 42
    .line 43
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 44
    .line 45
    .line 46
    move-result-object v0

    .line 47
    sput-object v0, Lnwb;->f:Lxhg;

    .line 48
    .line 49
    return-void
.end method

.method public constructor <init>(Lnwa;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Lqhj;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lnwb;->g:Lnwa;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a()[Lqic;
    .locals 0

    .line 1
    sget-object p0, Lnwb;->a:[Lqic;

    .line 2
    .line 3
    return-object p0
.end method

.method protected final b(Lqic;[Ljava/lang/Object;)Z
    .locals 13

    .line 1
    sget-object v0, Lnwc;->f:Lnwc;

    .line 2
    .line 3
    const/high16 v1, 0x8000000

    .line 4
    .line 5
    const/4 v2, 0x1

    .line 6
    const/4 v3, 0x0

    .line 7
    if-ne v0, p1, :cond_0

    .line 8
    .line 9
    iget-object p0, p0, Lnwb;->g:Lnwa;

    .line 10
    .line 11
    aget-object p1, p2, v3

    .line 12
    .line 13
    check-cast p1, Lxud;

    .line 14
    .line 15
    sget-object p2, Lxuh;->a:Lxuh;

    .line 16
    .line 17
    invoke-virtual {p2}, Laaxe;->n()Laawz;

    .line 18
    .line 19
    .line 20
    move-result-object p2

    .line 21
    invoke-virtual {p2}, Laawz;->O()V

    .line 22
    .line 23
    .line 24
    iget-object v0, p2, Laawz;->b:Laaxe;

    .line 25
    .line 26
    check-cast v0, Lxuh;

    .line 27
    .line 28
    iget p1, p1, Lxud;->c:I

    .line 29
    .line 30
    iput p1, v0, Lxuh;->h:I

    .line 31
    .line 32
    iget p1, v0, Lxuh;->b:I

    .line 33
    .line 34
    or-int/lit16 p1, p1, 0x800

    .line 35
    .line 36
    iput p1, v0, Lxuh;->b:I

    .line 37
    .line 38
    invoke-virtual {p2}, Laawz;->J()Laaxe;

    .line 39
    .line 40
    .line 41
    move-result-object p1

    .line 42
    check-cast p1, Lxuh;

    .line 43
    .line 44
    iget-object p2, p0, Lnwa;->b:Laawz;

    .line 45
    .line 46
    invoke-virtual {p2}, Laawz;->O()V

    .line 47
    .line 48
    .line 49
    iget-object v0, p2, Laawz;->b:Laaxe;

    .line 50
    .line 51
    check-cast v0, Lxqz;

    .line 52
    .line 53
    sget-object v3, Lxqz;->a:Lxqz;

    .line 54
    .line 55
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 56
    .line 57
    .line 58
    iput-object p1, v0, Lxqz;->an:Lxuh;

    .line 59
    .line 60
    iget p1, v0, Lxqz;->d:I

    .line 61
    .line 62
    or-int/2addr p1, v1

    .line 63
    iput p1, v0, Lxqz;->d:I

    .line 64
    .line 65
    const/16 p1, 0x132

    .line 66
    .line 67
    invoke-virtual {p0, p2, p1}, Lnwa;->d(Laawz;I)V

    .line 68
    .line 69
    .line 70
    return v2

    .line 71
    :cond_0
    sget-object v0, Lnwc;->e:Lnwc;

    .line 72
    .line 73
    if-ne v0, p1, :cond_2

    .line 74
    .line 75
    iget-object p0, p0, Lnwb;->g:Lnwa;

    .line 76
    .line 77
    aget-object p1, p2, v3

    .line 78
    .line 79
    check-cast p1, Ljava/lang/String;

    .line 80
    .line 81
    if-eqz p1, :cond_1

    .line 82
    .line 83
    iget-object p2, p0, Lnwa;->a:Landroid/content/Context;

    .line 84
    .line 85
    invoke-static {p2}, Lqjq;->a(Landroid/content/Context;)Lqjq;

    .line 86
    .line 87
    .line 88
    move-result-object p2

    .line 89
    invoke-virtual {p2, p1}, Lqjq;->b(Ljava/lang/String;)Ljava/lang/String;

    .line 90
    .line 91
    .line 92
    move-result-object p1

    .line 93
    invoke-virtual {p0, p1}, Lnwa;->c(Ljava/lang/String;)V

    .line 94
    .line 95
    .line 96
    :cond_1
    iget-object p1, p0, Lnwa;->b:Laawz;

    .line 97
    .line 98
    const/16 p2, 0x131

    .line 99
    .line 100
    invoke-virtual {p0, p1, p2}, Lnwa;->d(Laawz;I)V

    .line 101
    .line 102
    .line 103
    return v2

    .line 104
    :cond_2
    sget-object v0, Lnwc;->d:Lnwc;

    .line 105
    .line 106
    if-ne v0, p1, :cond_3

    .line 107
    .line 108
    iget-object p0, p0, Lnwb;->g:Lnwa;

    .line 109
    .line 110
    aget-object p1, p2, v3

    .line 111
    .line 112
    check-cast p1, Lxue;

    .line 113
    .line 114
    sget-object p2, Lxuh;->a:Lxuh;

    .line 115
    .line 116
    invoke-virtual {p2}, Laaxe;->n()Laawz;

    .line 117
    .line 118
    .line 119
    move-result-object p2

    .line 120
    invoke-virtual {p2}, Laawz;->O()V

    .line 121
    .line 122
    .line 123
    iget-object v0, p2, Laawz;->b:Laaxe;

    .line 124
    .line 125
    check-cast v0, Lxuh;

    .line 126
    .line 127
    iget p1, p1, Lxue;->c:I

    .line 128
    .line 129
    iput p1, v0, Lxuh;->e:I

    .line 130
    .line 131
    iget p1, v0, Lxuh;->b:I

    .line 132
    .line 133
    or-int/lit16 p1, p1, 0x100

    .line 134
    .line 135
    iput p1, v0, Lxuh;->b:I

    .line 136
    .line 137
    invoke-virtual {p2}, Laawz;->J()Laaxe;

    .line 138
    .line 139
    .line 140
    move-result-object p1

    .line 141
    check-cast p1, Lxuh;

    .line 142
    .line 143
    iget-object p2, p0, Lnwa;->b:Laawz;

    .line 144
    .line 145
    invoke-virtual {p2}, Laawz;->O()V

    .line 146
    .line 147
    .line 148
    iget-object v0, p2, Laawz;->b:Laaxe;

    .line 149
    .line 150
    check-cast v0, Lxqz;

    .line 151
    .line 152
    sget-object v3, Lxqz;->a:Lxqz;

    .line 153
    .line 154
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 155
    .line 156
    .line 157
    iput-object p1, v0, Lxqz;->an:Lxuh;

    .line 158
    .line 159
    iget p1, v0, Lxqz;->d:I

    .line 160
    .line 161
    or-int/2addr p1, v1

    .line 162
    iput p1, v0, Lxqz;->d:I

    .line 163
    .line 164
    const/16 p1, 0x10a

    .line 165
    .line 166
    invoke-virtual {p0, p2, p1}, Lnwa;->d(Laawz;I)V

    .line 167
    .line 168
    .line 169
    return v2

    .line 170
    :cond_3
    sget-object v0, Lnwc;->c:Lnwc;

    .line 171
    .line 172
    if-ne v0, p1, :cond_4

    .line 173
    .line 174
    iget-object p0, p0, Lnwb;->g:Lnwa;

    .line 175
    .line 176
    aget-object p1, p2, v3

    .line 177
    .line 178
    check-cast p1, Ljava/lang/String;

    .line 179
    .line 180
    invoke-virtual {p0, p1}, Lnwa;->c(Ljava/lang/String;)V

    .line 181
    .line 182
    .line 183
    iget-object p1, p0, Lnwa;->b:Laawz;

    .line 184
    .line 185
    const/16 p2, 0x109

    .line 186
    .line 187
    invoke-virtual {p0, p1, p2}, Lnwa;->d(Laawz;I)V

    .line 188
    .line 189
    .line 190
    return v2

    .line 191
    :cond_4
    sget-object v0, Lnwc;->g:Lnwc;

    .line 192
    .line 193
    const/16 v4, 0x40

    .line 194
    .line 195
    const-string v5, "doProcessMetrics"

    .line 196
    .line 197
    const-string v6, "com/google/android/libraries/inputmethod/contentsuggestion/metrics/ContentSuggestionMetricsProcessorHelper"

    .line 198
    .line 199
    const-string v7, "ContentSuggestionMetricsProcessorHelper.java"

    .line 200
    .line 201
    if-ne v0, p1, :cond_7

    .line 202
    .line 203
    aget-object p1, p2, v3

    .line 204
    .line 205
    if-nez p1, :cond_5

    .line 206
    .line 207
    sget-object p0, Lnwb;->f:Lxhg;

    .line 208
    .line 209
    sget-object p1, Lood;->a:Lood;

    .line 210
    .line 211
    invoke-virtual {p0, p1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 212
    .line 213
    .line 214
    move-result-object p0

    .line 215
    const/16 p1, 0x29

    .line 216
    .line 217
    invoke-interface {p0, v6, v5, p1, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 218
    .line 219
    .line 220
    move-result-object p0

    .line 221
    check-cast p0, Lxhd;

    .line 222
    .line 223
    const-string p1, "the 0th argument is null!"

    .line 224
    .line 225
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 226
    .line 227
    .line 228
    goto/16 :goto_0

    .line 229
    .line 230
    :cond_5
    aget-object v0, p2, v2

    .line 231
    .line 232
    if-nez v0, :cond_6

    .line 233
    .line 234
    sget-object p0, Lnwb;->f:Lxhg;

    .line 235
    .line 236
    sget-object p1, Lood;->a:Lood;

    .line 237
    .line 238
    invoke-virtual {p0, p1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 239
    .line 240
    .line 241
    move-result-object p0

    .line 242
    const/16 p1, 0x2d

    .line 243
    .line 244
    invoke-interface {p0, v6, v5, p1, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 245
    .line 246
    .line 247
    move-result-object p0

    .line 248
    check-cast p0, Lxhd;

    .line 249
    .line 250
    const-string p1, "the 1th argument is null!"

    .line 251
    .line 252
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 253
    .line 254
    .line 255
    goto/16 :goto_0

    .line 256
    .line 257
    :cond_6
    iget-object p0, p0, Lnwb;->g:Lnwa;

    .line 258
    .line 259
    check-cast p1, Ljava/lang/Number;

    .line 260
    .line 261
    invoke-virtual {p1}, Ljava/lang/Number;->intValue()I

    .line 262
    .line 263
    .line 264
    move-result p1

    .line 265
    aget-object p2, p2, v2

    .line 266
    .line 267
    check-cast p2, Ljava/lang/Number;

    .line 268
    .line 269
    invoke-virtual {p2}, Ljava/lang/Number;->intValue()I

    .line 270
    .line 271
    .line 272
    move-result p2

    .line 273
    sget-object v0, Lxuh;->a:Lxuh;

    .line 274
    .line 275
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 276
    .line 277
    .line 278
    move-result-object v0

    .line 279
    invoke-virtual {v0}, Laawz;->O()V

    .line 280
    .line 281
    .line 282
    iget-object v3, v0, Laawz;->b:Laaxe;

    .line 283
    .line 284
    check-cast v3, Lxuh;

    .line 285
    .line 286
    iget v5, v3, Lxuh;->b:I

    .line 287
    .line 288
    or-int/lit8 v5, v5, 0x20

    .line 289
    .line 290
    iput v5, v3, Lxuh;->b:I

    .line 291
    .line 292
    iput p1, v3, Lxuh;->c:I

    .line 293
    .line 294
    invoke-virtual {v0}, Laawz;->O()V

    .line 295
    .line 296
    .line 297
    iget-object p1, v0, Laawz;->b:Laaxe;

    .line 298
    .line 299
    check-cast p1, Lxuh;

    .line 300
    .line 301
    iget v3, p1, Lxuh;->b:I

    .line 302
    .line 303
    or-int/2addr v3, v4

    .line 304
    iput v3, p1, Lxuh;->b:I

    .line 305
    .line 306
    iput p2, p1, Lxuh;->d:I

    .line 307
    .line 308
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 309
    .line 310
    .line 311
    move-result-object p1

    .line 312
    check-cast p1, Lxuh;

    .line 313
    .line 314
    iget-object p2, p0, Lnwa;->b:Laawz;

    .line 315
    .line 316
    invoke-virtual {p2}, Laawz;->O()V

    .line 317
    .line 318
    .line 319
    iget-object v0, p2, Laawz;->b:Laaxe;

    .line 320
    .line 321
    check-cast v0, Lxqz;

    .line 322
    .line 323
    sget-object v3, Lxqz;->a:Lxqz;

    .line 324
    .line 325
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 326
    .line 327
    .line 328
    iput-object p1, v0, Lxqz;->an:Lxuh;

    .line 329
    .line 330
    iget p1, v0, Lxqz;->d:I

    .line 331
    .line 332
    or-int/2addr p1, v1

    .line 333
    iput p1, v0, Lxqz;->d:I

    .line 334
    .line 335
    const/16 p1, 0xd5

    .line 336
    .line 337
    invoke-virtual {p0, p2, p1}, Lnwa;->d(Laawz;I)V

    .line 338
    .line 339
    .line 340
    return v2

    .line 341
    :cond_7
    sget-object v0, Lnwc;->b:Lnwc;

    .line 342
    .line 343
    if-ne v0, p1, :cond_c

    .line 344
    .line 345
    const/4 p1, 0x2

    .line 346
    aget-object v0, p2, p1

    .line 347
    .line 348
    if-nez v0, :cond_8

    .line 349
    .line 350
    sget-object p0, Lnwb;->f:Lxhg;

    .line 351
    .line 352
    sget-object p1, Lood;->a:Lood;

    .line 353
    .line 354
    invoke-virtual {p0, p1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 355
    .line 356
    .line 357
    move-result-object p0

    .line 358
    const/16 p1, 0x34

    .line 359
    .line 360
    invoke-interface {p0, v6, v5, p1, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 361
    .line 362
    .line 363
    move-result-object p0

    .line 364
    check-cast p0, Lxhd;

    .line 365
    .line 366
    const-string p1, "the 2th argument is null!"

    .line 367
    .line 368
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 369
    .line 370
    .line 371
    goto/16 :goto_0

    .line 372
    .line 373
    :cond_8
    const/4 v8, 0x3

    .line 374
    aget-object v9, p2, v8

    .line 375
    .line 376
    if-nez v9, :cond_9

    .line 377
    .line 378
    sget-object p0, Lnwb;->f:Lxhg;

    .line 379
    .line 380
    sget-object p1, Lood;->a:Lood;

    .line 381
    .line 382
    invoke-virtual {p0, p1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 383
    .line 384
    .line 385
    move-result-object p0

    .line 386
    const/16 p1, 0x38

    .line 387
    .line 388
    invoke-interface {p0, v6, v5, p1, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 389
    .line 390
    .line 391
    move-result-object p0

    .line 392
    check-cast p0, Lxhd;

    .line 393
    .line 394
    const-string p1, "the 3th argument is null!"

    .line 395
    .line 396
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 397
    .line 398
    .line 399
    goto/16 :goto_0

    .line 400
    .line 401
    :cond_9
    const/4 v9, 0x4

    .line 402
    aget-object v10, p2, v9

    .line 403
    .line 404
    if-nez v10, :cond_a

    .line 405
    .line 406
    sget-object p0, Lnwb;->f:Lxhg;

    .line 407
    .line 408
    sget-object p1, Lood;->a:Lood;

    .line 409
    .line 410
    invoke-virtual {p0, p1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 411
    .line 412
    .line 413
    move-result-object p0

    .line 414
    const/16 p1, 0x3c

    .line 415
    .line 416
    invoke-interface {p0, v6, v5, p1, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 417
    .line 418
    .line 419
    move-result-object p0

    .line 420
    check-cast p0, Lxhd;

    .line 421
    .line 422
    const-string p1, "the 4th argument is null!"

    .line 423
    .line 424
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 425
    .line 426
    .line 427
    goto/16 :goto_0

    .line 428
    .line 429
    :cond_a
    const/4 v10, 0x5

    .line 430
    aget-object v11, p2, v10

    .line 431
    .line 432
    if-nez v11, :cond_b

    .line 433
    .line 434
    sget-object p0, Lnwb;->f:Lxhg;

    .line 435
    .line 436
    sget-object p1, Lood;->a:Lood;

    .line 437
    .line 438
    invoke-virtual {p0, p1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 439
    .line 440
    .line 441
    move-result-object p0

    .line 442
    invoke-interface {p0, v6, v5, v4, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 443
    .line 444
    .line 445
    move-result-object p0

    .line 446
    check-cast p0, Lxhd;

    .line 447
    .line 448
    const-string p1, "the 5th argument is null!"

    .line 449
    .line 450
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 451
    .line 452
    .line 453
    goto/16 :goto_0

    .line 454
    .line 455
    :cond_b
    iget-object p0, p0, Lnwb;->g:Lnwa;

    .line 456
    .line 457
    aget-object v3, p2, v3

    .line 458
    .line 459
    check-cast v3, Ljava/lang/String;

    .line 460
    .line 461
    aget-object v4, p2, v2

    .line 462
    .line 463
    check-cast v4, Lxug;

    .line 464
    .line 465
    check-cast v0, Ljava/lang/Number;

    .line 466
    .line 467
    invoke-virtual {v0}, Ljava/lang/Number;->longValue()J

    .line 468
    .line 469
    .line 470
    move-result-wide v5

    .line 471
    aget-object v0, p2, v8

    .line 472
    .line 473
    check-cast v0, Ljava/lang/Number;

    .line 474
    .line 475
    invoke-virtual {v0}, Ljava/lang/Number;->longValue()J

    .line 476
    .line 477
    .line 478
    move-result-wide v7

    .line 479
    aget-object v0, p2, v9

    .line 480
    .line 481
    check-cast v0, Ljava/lang/Number;

    .line 482
    .line 483
    invoke-virtual {v0}, Ljava/lang/Number;->longValue()J

    .line 484
    .line 485
    .line 486
    move-result-wide v11

    .line 487
    aget-object p2, p2, v10

    .line 488
    .line 489
    check-cast p2, Ljava/lang/Boolean;

    .line 490
    .line 491
    invoke-virtual {p2}, Ljava/lang/Boolean;->booleanValue()Z

    .line 492
    .line 493
    .line 494
    move-result p2

    .line 495
    invoke-virtual {p0, v3}, Lnwa;->c(Ljava/lang/String;)V

    .line 496
    .line 497
    .line 498
    sget-object v0, Lxuh;->a:Lxuh;

    .line 499
    .line 500
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 501
    .line 502
    .line 503
    move-result-object v0

    .line 504
    invoke-virtual {v0}, Laawz;->O()V

    .line 505
    .line 506
    .line 507
    iget-object v3, v0, Laawz;->b:Laaxe;

    .line 508
    .line 509
    check-cast v3, Lxuh;

    .line 510
    .line 511
    iget v4, v4, Lxug;->d:I

    .line 512
    .line 513
    iput v4, v3, Lxuh;->f:I

    .line 514
    .line 515
    iget v4, v3, Lxuh;->b:I

    .line 516
    .line 517
    or-int/lit16 v4, v4, 0x200

    .line 518
    .line 519
    iput v4, v3, Lxuh;->b:I

    .line 520
    .line 521
    sget-object v3, Lxpr;->a:Lxpr;

    .line 522
    .line 523
    invoke-virtual {v3}, Laaxe;->n()Laawz;

    .line 524
    .line 525
    .line 526
    move-result-object v3

    .line 527
    long-to-int v4, v5

    .line 528
    invoke-virtual {v3}, Laawz;->O()V

    .line 529
    .line 530
    .line 531
    iget-object v5, v3, Laawz;->b:Laaxe;

    .line 532
    .line 533
    check-cast v5, Lxpr;

    .line 534
    .line 535
    iget v6, v5, Lxpr;->b:I

    .line 536
    .line 537
    or-int/2addr v6, v2

    .line 538
    iput v6, v5, Lxpr;->b:I

    .line 539
    .line 540
    iput v4, v5, Lxpr;->c:I

    .line 541
    .line 542
    long-to-int v4, v7

    .line 543
    invoke-virtual {v3}, Laawz;->O()V

    .line 544
    .line 545
    .line 546
    iget-object v5, v3, Laawz;->b:Laaxe;

    .line 547
    .line 548
    check-cast v5, Lxpr;

    .line 549
    .line 550
    iget v6, v5, Lxpr;->b:I

    .line 551
    .line 552
    or-int/2addr v6, p1

    .line 553
    iput v6, v5, Lxpr;->b:I

    .line 554
    .line 555
    iput v4, v5, Lxpr;->d:I

    .line 556
    .line 557
    long-to-int p1, v11

    .line 558
    invoke-virtual {v3}, Laawz;->O()V

    .line 559
    .line 560
    .line 561
    iget-object v4, v3, Laawz;->b:Laaxe;

    .line 562
    .line 563
    check-cast v4, Lxpr;

    .line 564
    .line 565
    iget v5, v4, Lxpr;->b:I

    .line 566
    .line 567
    or-int/2addr v5, v9

    .line 568
    iput v5, v4, Lxpr;->b:I

    .line 569
    .line 570
    iput p1, v4, Lxpr;->e:I

    .line 571
    .line 572
    invoke-virtual {v3}, Laawz;->O()V

    .line 573
    .line 574
    .line 575
    iget-object p1, v3, Laawz;->b:Laaxe;

    .line 576
    .line 577
    check-cast p1, Lxpr;

    .line 578
    .line 579
    iget v4, p1, Lxpr;->b:I

    .line 580
    .line 581
    or-int/lit8 v4, v4, 0x8

    .line 582
    .line 583
    iput v4, p1, Lxpr;->b:I

    .line 584
    .line 585
    iput-boolean p2, p1, Lxpr;->f:Z

    .line 586
    .line 587
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    .line 588
    .line 589
    .line 590
    move-result-object p1

    .line 591
    check-cast p1, Lxpr;

    .line 592
    .line 593
    invoke-virtual {v0}, Laawz;->O()V

    .line 594
    .line 595
    .line 596
    iget-object p2, v0, Laawz;->b:Laaxe;

    .line 597
    .line 598
    check-cast p2, Lxuh;

    .line 599
    .line 600
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 601
    .line 602
    .line 603
    iput-object p1, p2, Lxuh;->g:Lxpr;

    .line 604
    .line 605
    iget p1, p2, Lxuh;->b:I

    .line 606
    .line 607
    or-int/lit16 p1, p1, 0x400

    .line 608
    .line 609
    iput p1, p2, Lxuh;->b:I

    .line 610
    .line 611
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 612
    .line 613
    .line 614
    move-result-object p1

    .line 615
    check-cast p1, Lxuh;

    .line 616
    .line 617
    iget-object p2, p0, Lnwa;->b:Laawz;

    .line 618
    .line 619
    invoke-virtual {p2}, Laawz;->O()V

    .line 620
    .line 621
    .line 622
    iget-object v0, p2, Laawz;->b:Laaxe;

    .line 623
    .line 624
    check-cast v0, Lxqz;

    .line 625
    .line 626
    sget-object v3, Lxqz;->a:Lxqz;

    .line 627
    .line 628
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 629
    .line 630
    .line 631
    iput-object p1, v0, Lxqz;->an:Lxuh;

    .line 632
    .line 633
    iget p1, v0, Lxqz;->d:I

    .line 634
    .line 635
    or-int/2addr p1, v1

    .line 636
    iput p1, v0, Lxqz;->d:I

    .line 637
    .line 638
    const/16 p1, 0xb4

    .line 639
    .line 640
    invoke-virtual {p0, p2, p1}, Lnwa;->d(Laawz;I)V

    .line 641
    .line 642
    .line 643
    goto :goto_1

    .line 644
    :cond_c
    sget-object v0, Lnwc;->a:Lnwc;

    .line 645
    .line 646
    if-ne v0, p1, :cond_d

    .line 647
    .line 648
    iget-object p0, p0, Lnwb;->g:Lnwa;

    .line 649
    .line 650
    aget-object p1, p2, v3

    .line 651
    .line 652
    check-cast p1, Ljava/lang/String;

    .line 653
    .line 654
    aget-object p1, p2, v2

    .line 655
    .line 656
    check-cast p1, Ljava/lang/String;

    .line 657
    .line 658
    invoke-virtual {p0, p1}, Lnwa;->c(Ljava/lang/String;)V

    .line 659
    .line 660
    .line 661
    iget-object p1, p0, Lnwa;->b:Laawz;

    .line 662
    .line 663
    const/16 p2, 0xb3

    .line 664
    .line 665
    invoke-virtual {p0, p1, p2}, Lnwa;->d(Laawz;I)V

    .line 666
    .line 667
    .line 668
    goto :goto_1

    .line 669
    :cond_d
    sget-object p0, Lnwb;->f:Lxhg;

    .line 670
    .line 671
    sget-object p2, Lood;->a:Lood;

    .line 672
    .line 673
    invoke-virtual {p0, p2}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 674
    .line 675
    .line 676
    move-result-object p0

    .line 677
    const/16 p2, 0x49

    .line 678
    .line 679
    invoke-interface {p0, v6, v5, p2, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 680
    .line 681
    .line 682
    move-result-object p0

    .line 683
    check-cast p0, Lxhd;

    .line 684
    .line 685
    const-string p2, "unhandled metricsType: %s"

    .line 686
    .line 687
    invoke-interface {p0, p2, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 688
    .line 689
    .line 690
    :goto_0
    move v2, v3

    .line 691
    :goto_1
    return v2
.end method
