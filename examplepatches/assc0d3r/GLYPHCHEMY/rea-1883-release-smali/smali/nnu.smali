.class public final Lnnu;
.super Lqhj;
.source "PG"


# static fields
.field public static final a:[Lqic;

.field private static final f:Lxhg;


# instance fields
.field private final g:Lnnt;


# direct methods
.method static constructor <clinit>()V
    .locals 3

    .line 1
    const/16 v0, 0x8

    .line 2
    .line 3
    new-array v0, v0, [Lqic;

    .line 4
    .line 5
    const/4 v1, 0x0

    .line 6
    sget-object v2, Lnns;->g:Lnns;

    .line 7
    .line 8
    aput-object v2, v0, v1

    .line 9
    .line 10
    const/4 v1, 0x1

    .line 11
    sget-object v2, Lnns;->b:Lnns;

    .line 12
    .line 13
    aput-object v2, v0, v1

    .line 14
    .line 15
    const/4 v1, 0x2

    .line 16
    sget-object v2, Lnns;->d:Lnns;

    .line 17
    .line 18
    aput-object v2, v0, v1

    .line 19
    .line 20
    const/4 v1, 0x3

    .line 21
    sget-object v2, Lnns;->a:Lnns;

    .line 22
    .line 23
    aput-object v2, v0, v1

    .line 24
    .line 25
    const/4 v1, 0x4

    .line 26
    sget-object v2, Lnns;->h:Lnns;

    .line 27
    .line 28
    aput-object v2, v0, v1

    .line 29
    .line 30
    const/4 v1, 0x5

    .line 31
    sget-object v2, Lnns;->c:Lnns;

    .line 32
    .line 33
    aput-object v2, v0, v1

    .line 34
    .line 35
    const/4 v1, 0x6

    .line 36
    sget-object v2, Lnns;->e:Lnns;

    .line 37
    .line 38
    aput-object v2, v0, v1

    .line 39
    .line 40
    const/4 v1, 0x7

    .line 41
    sget-object v2, Lnns;->f:Lnns;

    .line 42
    .line 43
    aput-object v2, v0, v1

    .line 44
    .line 45
    sput-object v0, Lnnu;->a:[Lqic;

    .line 46
    .line 47
    const-string v0, "com/google/android/libraries/inputmethod/companionwidget/metrics/processor/WidgetMetricsProcessorHelper"

    .line 48
    .line 49
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 50
    .line 51
    .line 52
    move-result-object v0

    .line 53
    sput-object v0, Lnnu;->f:Lxhg;

    .line 54
    .line 55
    return-void
.end method

.method public constructor <init>(Lnnt;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Lqhj;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lnnu;->g:Lnnt;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a()[Lqic;
    .locals 0

    .line 1
    sget-object p0, Lnnu;->a:[Lqic;

    .line 2
    .line 3
    return-object p0
.end method

.method protected final b(Lqic;[Ljava/lang/Object;)Z
    .locals 12

    .line 1
    sget-object v0, Lnns;->g:Lnns;

    .line 2
    .line 3
    const-string v1, "the 1th argument is null!"

    .line 4
    .line 5
    const-string v2, "doProcessMetrics"

    .line 6
    .line 7
    const-string v3, "com/google/android/libraries/inputmethod/companionwidget/metrics/processor/WidgetMetricsProcessorHelper"

    .line 8
    .line 9
    const/4 v4, 0x1

    .line 10
    const/4 v5, 0x0

    .line 11
    const-string v6, "WidgetMetricsProcessorHelper.java"

    .line 12
    .line 13
    if-ne v0, p1, :cond_1

    .line 14
    .line 15
    aget-object p1, p2, v4

    .line 16
    .line 17
    if-nez p1, :cond_0

    .line 18
    .line 19
    sget-object p0, Lnnu;->f:Lxhg;

    .line 20
    .line 21
    sget-object p1, Lood;->a:Lood;

    .line 22
    .line 23
    invoke-virtual {p0, p1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 24
    .line 25
    .line 26
    move-result-object p0

    .line 27
    const/16 p1, 0x1d

    .line 28
    .line 29
    invoke-interface {p0, v3, v2, p1, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 30
    .line 31
    .line 32
    move-result-object p0

    .line 33
    check-cast p0, Lxhd;

    .line 34
    .line 35
    invoke-interface {p0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 36
    .line 37
    .line 38
    goto/16 :goto_0

    .line 39
    .line 40
    :cond_0
    iget-object p0, p0, Lnnu;->g:Lnnt;

    .line 41
    .line 42
    aget-object p2, p2, v5

    .line 43
    .line 44
    check-cast p2, Lmsa;

    .line 45
    .line 46
    check-cast p1, Ljava/lang/Number;

    .line 47
    .line 48
    invoke-virtual {p1}, Ljava/lang/Number;->intValue()I

    .line 49
    .line 50
    .line 51
    move-result p1

    .line 52
    invoke-virtual {p0, p2, p1}, Lnnt;->k(Lmsa;I)V

    .line 53
    .line 54
    .line 55
    return v4

    .line 56
    :cond_1
    sget-object v0, Lnns;->b:Lnns;

    .line 57
    .line 58
    const-string v7, "the 2th argument is null!"

    .line 59
    .line 60
    const/4 v8, 0x2

    .line 61
    if-ne v0, p1, :cond_5

    .line 62
    .line 63
    aget-object p1, p2, v4

    .line 64
    .line 65
    if-nez p1, :cond_2

    .line 66
    .line 67
    sget-object p0, Lnnu;->f:Lxhg;

    .line 68
    .line 69
    sget-object p1, Lood;->a:Lood;

    .line 70
    .line 71
    invoke-virtual {p0, p1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 72
    .line 73
    .line 74
    move-result-object p0

    .line 75
    const/16 p1, 0x24

    .line 76
    .line 77
    invoke-interface {p0, v3, v2, p1, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 78
    .line 79
    .line 80
    move-result-object p0

    .line 81
    check-cast p0, Lxhd;

    .line 82
    .line 83
    invoke-interface {p0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 84
    .line 85
    .line 86
    goto/16 :goto_0

    .line 87
    .line 88
    :cond_2
    aget-object v1, p2, v8

    .line 89
    .line 90
    if-nez v1, :cond_3

    .line 91
    .line 92
    sget-object p0, Lnnu;->f:Lxhg;

    .line 93
    .line 94
    sget-object p1, Lood;->a:Lood;

    .line 95
    .line 96
    invoke-virtual {p0, p1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 97
    .line 98
    .line 99
    move-result-object p0

    .line 100
    const/16 p1, 0x28

    .line 101
    .line 102
    invoke-interface {p0, v3, v2, p1, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 103
    .line 104
    .line 105
    move-result-object p0

    .line 106
    check-cast p0, Lxhd;

    .line 107
    .line 108
    invoke-interface {p0, v7}, Lxhd;->t(Ljava/lang/String;)V

    .line 109
    .line 110
    .line 111
    goto/16 :goto_0

    .line 112
    .line 113
    :cond_3
    iget-object p0, p0, Lnnu;->g:Lnnt;

    .line 114
    .line 115
    aget-object v1, p2, v5

    .line 116
    .line 117
    check-cast v1, Lmsa;

    .line 118
    .line 119
    check-cast p1, Ljava/lang/Number;

    .line 120
    .line 121
    invoke-virtual {p1}, Ljava/lang/Number;->intValue()I

    .line 122
    .line 123
    .line 124
    move-result p1

    .line 125
    aget-object p2, p2, v8

    .line 126
    .line 127
    check-cast p2, Ljava/lang/Number;

    .line 128
    .line 129
    invoke-virtual {p2}, Ljava/lang/Number;->intValue()I

    .line 130
    .line 131
    .line 132
    move-result p2

    .line 133
    invoke-virtual {p0, v0, p1, v5}, Lnnt;->e(Lqic;IZ)V

    .line 134
    .line 135
    .line 136
    if-ne p1, v8, :cond_4

    .line 137
    .line 138
    move v5, v4

    .line 139
    :cond_4
    invoke-virtual {p0, v1, v5, p2}, Lnnt;->j(Lmsa;ZI)V

    .line 140
    .line 141
    .line 142
    return v4

    .line 143
    :cond_5
    sget-object v0, Lnns;->d:Lnns;

    .line 144
    .line 145
    if-ne v0, p1, :cond_a

    .line 146
    .line 147
    aget-object p1, p2, v4

    .line 148
    .line 149
    if-nez p1, :cond_6

    .line 150
    .line 151
    sget-object p0, Lnnu;->f:Lxhg;

    .line 152
    .line 153
    sget-object p1, Lood;->a:Lood;

    .line 154
    .line 155
    invoke-virtual {p0, p1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 156
    .line 157
    .line 158
    move-result-object p0

    .line 159
    const/16 p1, 0x2f

    .line 160
    .line 161
    invoke-interface {p0, v3, v2, p1, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 162
    .line 163
    .line 164
    move-result-object p0

    .line 165
    check-cast p0, Lxhd;

    .line 166
    .line 167
    invoke-interface {p0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 168
    .line 169
    .line 170
    goto/16 :goto_0

    .line 171
    .line 172
    :cond_6
    aget-object v0, p2, v8

    .line 173
    .line 174
    if-nez v0, :cond_7

    .line 175
    .line 176
    sget-object p0, Lnnu;->f:Lxhg;

    .line 177
    .line 178
    sget-object p1, Lood;->a:Lood;

    .line 179
    .line 180
    invoke-virtual {p0, p1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 181
    .line 182
    .line 183
    move-result-object p0

    .line 184
    const/16 p1, 0x33

    .line 185
    .line 186
    invoke-interface {p0, v3, v2, p1, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 187
    .line 188
    .line 189
    move-result-object p0

    .line 190
    check-cast p0, Lxhd;

    .line 191
    .line 192
    invoke-interface {p0, v7}, Lxhd;->t(Ljava/lang/String;)V

    .line 193
    .line 194
    .line 195
    goto/16 :goto_0

    .line 196
    .line 197
    :cond_7
    const/4 v0, 0x3

    .line 198
    aget-object v1, p2, v0

    .line 199
    .line 200
    if-nez v1, :cond_8

    .line 201
    .line 202
    sget-object p0, Lnnu;->f:Lxhg;

    .line 203
    .line 204
    sget-object p1, Lood;->a:Lood;

    .line 205
    .line 206
    invoke-virtual {p0, p1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 207
    .line 208
    .line 209
    move-result-object p0

    .line 210
    const/16 p1, 0x37

    .line 211
    .line 212
    invoke-interface {p0, v3, v2, p1, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 213
    .line 214
    .line 215
    move-result-object p0

    .line 216
    check-cast p0, Lxhd;

    .line 217
    .line 218
    const-string p1, "the 3th argument is null!"

    .line 219
    .line 220
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 221
    .line 222
    .line 223
    goto/16 :goto_0

    .line 224
    .line 225
    :cond_8
    const/4 v1, 0x4

    .line 226
    aget-object v7, p2, v1

    .line 227
    .line 228
    if-nez v7, :cond_9

    .line 229
    .line 230
    sget-object p0, Lnnu;->f:Lxhg;

    .line 231
    .line 232
    sget-object p1, Lood;->a:Lood;

    .line 233
    .line 234
    invoke-virtual {p0, p1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 235
    .line 236
    .line 237
    move-result-object p0

    .line 238
    const/16 p1, 0x3b

    .line 239
    .line 240
    invoke-interface {p0, v3, v2, p1, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 241
    .line 242
    .line 243
    move-result-object p0

    .line 244
    check-cast p0, Lxhd;

    .line 245
    .line 246
    const-string p1, "the 4th argument is null!"

    .line 247
    .line 248
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 249
    .line 250
    .line 251
    goto/16 :goto_0

    .line 252
    .line 253
    :cond_9
    iget-object p0, p0, Lnnu;->g:Lnnt;

    .line 254
    .line 255
    aget-object v2, p2, v5

    .line 256
    .line 257
    check-cast v2, Lmsa;

    .line 258
    .line 259
    check-cast p1, Ljava/lang/Boolean;

    .line 260
    .line 261
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 262
    .line 263
    .line 264
    move-result p1

    .line 265
    aget-object v3, p2, v8

    .line 266
    .line 267
    check-cast v3, Ljava/lang/Number;

    .line 268
    .line 269
    invoke-virtual {v3}, Ljava/lang/Number;->intValue()I

    .line 270
    .line 271
    .line 272
    move-result v3

    .line 273
    aget-object v0, p2, v0

    .line 274
    .line 275
    check-cast v0, Ljava/lang/Boolean;

    .line 276
    .line 277
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 278
    .line 279
    .line 280
    move-result v0

    .line 281
    aget-object p2, p2, v1

    .line 282
    .line 283
    check-cast p2, Ljava/lang/Number;

    .line 284
    .line 285
    invoke-virtual {p2}, Ljava/lang/Number;->intValue()I

    .line 286
    .line 287
    .line 288
    move-result p2

    .line 289
    sget-object v5, Lxwc;->a:Lxwc;

    .line 290
    .line 291
    invoke-virtual {v5}, Laaxe;->n()Laawz;

    .line 292
    .line 293
    .line 294
    move-result-object v6

    .line 295
    invoke-virtual {v6}, Laawz;->O()V

    .line 296
    .line 297
    .line 298
    iget-object v7, v6, Laawz;->b:Laaxe;

    .line 299
    .line 300
    check-cast v7, Lxwc;

    .line 301
    .line 302
    iget v9, v7, Lxwc;->b:I

    .line 303
    .line 304
    or-int/2addr v9, v4

    .line 305
    iput v9, v7, Lxwc;->b:I

    .line 306
    .line 307
    iput v3, v7, Lxwc;->c:I

    .line 308
    .line 309
    invoke-static {p1}, Lnnt;->l(Z)I

    .line 310
    .line 311
    .line 312
    move-result v7

    .line 313
    invoke-virtual {v6}, Laawz;->O()V

    .line 314
    .line 315
    .line 316
    iget-object v9, v6, Laawz;->b:Laaxe;

    .line 317
    .line 318
    check-cast v9, Lxwc;

    .line 319
    .line 320
    add-int/lit8 v7, v7, -0x1

    .line 321
    .line 322
    iput v7, v9, Lxwc;->d:I

    .line 323
    .line 324
    iget v7, v9, Lxwc;->b:I

    .line 325
    .line 326
    or-int/2addr v7, v8

    .line 327
    iput v7, v9, Lxwc;->b:I

    .line 328
    .line 329
    invoke-virtual {v6}, Laawz;->J()Laaxe;

    .line 330
    .line 331
    .line 332
    move-result-object v6

    .line 333
    check-cast v6, Lxwc;

    .line 334
    .line 335
    invoke-virtual {v5}, Laaxe;->n()Laawz;

    .line 336
    .line 337
    .line 338
    move-result-object v5

    .line 339
    invoke-virtual {v5}, Laawz;->O()V

    .line 340
    .line 341
    .line 342
    iget-object v7, v5, Laawz;->b:Laaxe;

    .line 343
    .line 344
    check-cast v7, Lxwc;

    .line 345
    .line 346
    iget v9, v7, Lxwc;->b:I

    .line 347
    .line 348
    or-int/2addr v9, v4

    .line 349
    iput v9, v7, Lxwc;->b:I

    .line 350
    .line 351
    iput p2, v7, Lxwc;->c:I

    .line 352
    .line 353
    invoke-static {v0}, Lnnt;->l(Z)I

    .line 354
    .line 355
    .line 356
    move-result p2

    .line 357
    invoke-virtual {v5}, Laawz;->O()V

    .line 358
    .line 359
    .line 360
    iget-object v0, v5, Laawz;->b:Laaxe;

    .line 361
    .line 362
    check-cast v0, Lxwc;

    .line 363
    .line 364
    add-int/lit8 p2, p2, -0x1

    .line 365
    .line 366
    iput p2, v0, Lxwc;->d:I

    .line 367
    .line 368
    iget p2, v0, Lxwc;->b:I

    .line 369
    .line 370
    or-int/2addr p2, v8

    .line 371
    iput p2, v0, Lxwc;->b:I

    .line 372
    .line 373
    invoke-virtual {v5}, Laawz;->J()Laaxe;

    .line 374
    .line 375
    .line 376
    move-result-object p2

    .line 377
    check-cast p2, Lxwc;

    .line 378
    .line 379
    sget-object v0, Lxwb;->a:Lxwb;

    .line 380
    .line 381
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 382
    .line 383
    .line 384
    move-result-object v0

    .line 385
    invoke-static {v2}, Lpjh;->ay(Lmsa;)I

    .line 386
    .line 387
    .line 388
    move-result v5

    .line 389
    invoke-virtual {v0}, Laawz;->O()V

    .line 390
    .line 391
    .line 392
    iget-object v7, v0, Laawz;->b:Laaxe;

    .line 393
    .line 394
    check-cast v7, Lxwb;

    .line 395
    .line 396
    add-int/lit8 v5, v5, -0x1

    .line 397
    .line 398
    iput v5, v7, Lxwb;->c:I

    .line 399
    .line 400
    iget v5, v7, Lxwb;->b:I

    .line 401
    .line 402
    or-int/2addr v5, v4

    .line 403
    iput v5, v7, Lxwb;->b:I

    .line 404
    .line 405
    invoke-virtual {v0}, Laawz;->O()V

    .line 406
    .line 407
    .line 408
    iget-object v5, v0, Laawz;->b:Laaxe;

    .line 409
    .line 410
    check-cast v5, Lxwb;

    .line 411
    .line 412
    invoke-static {v6}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 413
    .line 414
    .line 415
    iput-object v6, v5, Lxwb;->d:Lxwc;

    .line 416
    .line 417
    iget v6, v5, Lxwb;->b:I

    .line 418
    .line 419
    or-int/2addr v6, v8

    .line 420
    iput v6, v5, Lxwb;->b:I

    .line 421
    .line 422
    invoke-virtual {v0}, Laawz;->O()V

    .line 423
    .line 424
    .line 425
    iget-object v5, v0, Laawz;->b:Laaxe;

    .line 426
    .line 427
    check-cast v5, Lxwb;

    .line 428
    .line 429
    invoke-static {p2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 430
    .line 431
    .line 432
    iput-object p2, v5, Lxwb;->e:Lxwc;

    .line 433
    .line 434
    iget p2, v5, Lxwb;->b:I

    .line 435
    .line 436
    or-int/2addr p2, v1

    .line 437
    iput p2, v5, Lxwb;->b:I

    .line 438
    .line 439
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 440
    .line 441
    .line 442
    move-result-object p2

    .line 443
    check-cast p2, Lxwb;

    .line 444
    .line 445
    sget-object v0, Lxqz;->a:Lxqz;

    .line 446
    .line 447
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 448
    .line 449
    .line 450
    move-result-object v0

    .line 451
    invoke-virtual {v0}, Laawz;->O()V

    .line 452
    .line 453
    .line 454
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 455
    .line 456
    check-cast v1, Lxqz;

    .line 457
    .line 458
    invoke-static {p2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 459
    .line 460
    .line 461
    iput-object p2, v1, Lxqz;->aU:Lxwb;

    .line 462
    .line 463
    iget p2, v1, Lxqz;->f:I

    .line 464
    .line 465
    or-int/lit16 p2, p2, 0x400

    .line 466
    .line 467
    iput p2, v1, Lxqz;->f:I

    .line 468
    .line 469
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 470
    .line 471
    .line 472
    move-result-object p2

    .line 473
    move-object v6, p2

    .line 474
    check-cast v6, Lxqz;

    .line 475
    .line 476
    iget-object p2, p0, Lnnt;->a:Lqia;

    .line 477
    .line 478
    check-cast p2, Lqhj;

    .line 479
    .line 480
    iget-wide v8, p2, Lqhj;->c:J

    .line 481
    .line 482
    iget-object v5, p0, Lnnt;->b:Lqhs;

    .line 483
    .line 484
    const/16 v7, 0x149

    .line 485
    .line 486
    iget-wide v10, p2, Lqhj;->d:J

    .line 487
    .line 488
    invoke-interface/range {v5 .. v11}, Lqhs;->f(Lxqz;IJJ)V

    .line 489
    .line 490
    .line 491
    invoke-virtual {p0, v2, p1, v3}, Lnnt;->j(Lmsa;ZI)V

    .line 492
    .line 493
    .line 494
    const/4 p1, 0x5

    .line 495
    invoke-virtual {p0, v2, p1}, Lnnt;->k(Lmsa;I)V

    .line 496
    .line 497
    .line 498
    return v4

    .line 499
    :cond_a
    sget-object v0, Lnns;->a:Lnns;

    .line 500
    .line 501
    const-string v9, "the 0th argument is null!"

    .line 502
    .line 503
    if-ne v0, p1, :cond_c

    .line 504
    .line 505
    aget-object p1, p2, v5

    .line 506
    .line 507
    if-nez p1, :cond_b

    .line 508
    .line 509
    sget-object p0, Lnnu;->f:Lxhg;

    .line 510
    .line 511
    sget-object p1, Lood;->a:Lood;

    .line 512
    .line 513
    invoke-virtual {p0, p1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 514
    .line 515
    .line 516
    move-result-object p0

    .line 517
    const/16 p1, 0x42

    .line 518
    .line 519
    invoke-interface {p0, v3, v2, p1, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 520
    .line 521
    .line 522
    move-result-object p0

    .line 523
    check-cast p0, Lxhd;

    .line 524
    .line 525
    invoke-interface {p0, v9}, Lxhd;->t(Ljava/lang/String;)V

    .line 526
    .line 527
    .line 528
    goto/16 :goto_0

    .line 529
    .line 530
    :cond_b
    iget-object p0, p0, Lnnu;->g:Lnnt;

    .line 531
    .line 532
    check-cast p1, Ljava/lang/Number;

    .line 533
    .line 534
    invoke-virtual {p1}, Ljava/lang/Number;->intValue()I

    .line 535
    .line 536
    .line 537
    move-result p1

    .line 538
    invoke-virtual {p0, v0, p1, v4}, Lnnt;->e(Lqic;IZ)V

    .line 539
    .line 540
    .line 541
    invoke-virtual {p0}, Lnnt;->c()Lqia;

    .line 542
    .line 543
    .line 544
    move-result-object p1

    .line 545
    check-cast p1, Lqhj;

    .line 546
    .line 547
    iget-wide p1, p1, Lqhj;->c:J

    .line 548
    .line 549
    iput-wide p1, p0, Lnnt;->d:J

    .line 550
    .line 551
    return v4

    .line 552
    :cond_c
    sget-object v0, Lnns;->h:Lnns;

    .line 553
    .line 554
    if-ne v0, p1, :cond_d

    .line 555
    .line 556
    iget-object p0, p0, Lnnu;->g:Lnnt;

    .line 557
    .line 558
    iget-object p1, v0, Lnns;->i:Ljava/lang/String;

    .line 559
    .line 560
    iget-object p0, p0, Lnnt;->b:Lqhs;

    .line 561
    .line 562
    invoke-interface {p0, p1}, Lqhs;->c(Ljava/lang/String;)V

    .line 563
    .line 564
    .line 565
    return v4

    .line 566
    :cond_d
    sget-object v0, Lnns;->c:Lnns;

    .line 567
    .line 568
    if-ne v0, p1, :cond_12

    .line 569
    .line 570
    aget-object p1, p2, v4

    .line 571
    .line 572
    if-nez p1, :cond_e

    .line 573
    .line 574
    sget-object p0, Lnnu;->f:Lxhg;

    .line 575
    .line 576
    sget-object p1, Lood;->a:Lood;

    .line 577
    .line 578
    invoke-virtual {p0, p1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 579
    .line 580
    .line 581
    move-result-object p0

    .line 582
    const/16 p1, 0x4c

    .line 583
    .line 584
    invoke-interface {p0, v3, v2, p1, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 585
    .line 586
    .line 587
    move-result-object p0

    .line 588
    check-cast p0, Lxhd;

    .line 589
    .line 590
    invoke-interface {p0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 591
    .line 592
    .line 593
    goto/16 :goto_0

    .line 594
    .line 595
    :cond_e
    aget-object v1, p2, v8

    .line 596
    .line 597
    if-nez v1, :cond_f

    .line 598
    .line 599
    sget-object p0, Lnnu;->f:Lxhg;

    .line 600
    .line 601
    sget-object p1, Lood;->a:Lood;

    .line 602
    .line 603
    invoke-virtual {p0, p1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 604
    .line 605
    .line 606
    move-result-object p0

    .line 607
    const/16 p1, 0x50

    .line 608
    .line 609
    invoke-interface {p0, v3, v2, p1, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 610
    .line 611
    .line 612
    move-result-object p0

    .line 613
    check-cast p0, Lxhd;

    .line 614
    .line 615
    invoke-interface {p0, v7}, Lxhd;->t(Ljava/lang/String;)V

    .line 616
    .line 617
    .line 618
    goto/16 :goto_0

    .line 619
    .line 620
    :cond_f
    iget-object p0, p0, Lnnu;->g:Lnnt;

    .line 621
    .line 622
    aget-object v1, p2, v5

    .line 623
    .line 624
    check-cast v1, Lmsa;

    .line 625
    .line 626
    check-cast p1, Ljava/lang/Number;

    .line 627
    .line 628
    invoke-virtual {p1}, Ljava/lang/Number;->intValue()I

    .line 629
    .line 630
    .line 631
    move-result p1

    .line 632
    aget-object p2, p2, v8

    .line 633
    .line 634
    check-cast p2, Ljava/lang/Number;

    .line 635
    .line 636
    invoke-virtual {p2}, Ljava/lang/Number;->intValue()I

    .line 637
    .line 638
    .line 639
    move-result p2

    .line 640
    iget v2, p0, Lnnt;->c:I

    .line 641
    .line 642
    if-ne v2, v8, :cond_10

    .line 643
    .line 644
    move v5, v4

    .line 645
    :cond_10
    invoke-virtual {p0, v1, v5, p2}, Lnnt;->j(Lmsa;ZI)V

    .line 646
    .line 647
    .line 648
    invoke-virtual {p0, v0, p1, v4}, Lnnt;->e(Lqic;IZ)V

    .line 649
    .line 650
    .line 651
    if-eq p1, v8, :cond_11

    .line 652
    .line 653
    move v8, v4

    .line 654
    :cond_11
    invoke-virtual {p0, v1, v8}, Lnnt;->k(Lmsa;I)V

    .line 655
    .line 656
    .line 657
    return v4

    .line 658
    :cond_12
    sget-object v0, Lnns;->e:Lnns;

    .line 659
    .line 660
    if-ne v0, p1, :cond_15

    .line 661
    .line 662
    aget-object p1, p2, v4

    .line 663
    .line 664
    if-nez p1, :cond_13

    .line 665
    .line 666
    sget-object p0, Lnnu;->f:Lxhg;

    .line 667
    .line 668
    sget-object p1, Lood;->a:Lood;

    .line 669
    .line 670
    invoke-virtual {p0, p1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 671
    .line 672
    .line 673
    move-result-object p0

    .line 674
    const/16 p1, 0x57

    .line 675
    .line 676
    invoke-interface {p0, v3, v2, p1, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 677
    .line 678
    .line 679
    move-result-object p0

    .line 680
    check-cast p0, Lxhd;

    .line 681
    .line 682
    invoke-interface {p0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 683
    .line 684
    .line 685
    goto/16 :goto_0

    .line 686
    .line 687
    :cond_13
    aget-object v0, p2, v8

    .line 688
    .line 689
    if-nez v0, :cond_14

    .line 690
    .line 691
    sget-object p0, Lnnu;->f:Lxhg;

    .line 692
    .line 693
    sget-object p1, Lood;->a:Lood;

    .line 694
    .line 695
    invoke-virtual {p0, p1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 696
    .line 697
    .line 698
    move-result-object p0

    .line 699
    const/16 p1, 0x5b

    .line 700
    .line 701
    invoke-interface {p0, v3, v2, p1, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 702
    .line 703
    .line 704
    move-result-object p0

    .line 705
    check-cast p0, Lxhd;

    .line 706
    .line 707
    invoke-interface {p0, v7}, Lxhd;->t(Ljava/lang/String;)V

    .line 708
    .line 709
    .line 710
    goto/16 :goto_0

    .line 711
    .line 712
    :cond_14
    iget-object p0, p0, Lnnu;->g:Lnnt;

    .line 713
    .line 714
    aget-object v0, p2, v5

    .line 715
    .line 716
    check-cast v0, Lmsa;

    .line 717
    .line 718
    check-cast p1, Ljava/lang/Number;

    .line 719
    .line 720
    invoke-virtual {p1}, Ljava/lang/Number;->intValue()I

    .line 721
    .line 722
    .line 723
    move-result p1

    .line 724
    aget-object p2, p2, v8

    .line 725
    .line 726
    check-cast p2, Ljava/lang/Number;

    .line 727
    .line 728
    invoke-virtual {p2}, Ljava/lang/Number;->intValue()I

    .line 729
    .line 730
    .line 731
    move-result p2

    .line 732
    invoke-static {p1}, Lnnt;->d(I)Ljava/lang/String;

    .line 733
    .line 734
    .line 735
    move-result-object v0

    .line 736
    iget-object v1, p0, Lnnt;->b:Lqhs;

    .line 737
    .line 738
    const-string v2, ".ShowTimes"

    .line 739
    .line 740
    invoke-virtual {v0, v2}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 741
    .line 742
    .line 743
    move-result-object v0

    .line 744
    invoke-interface {v1, v0, p2}, Lqhs;->d(Ljava/lang/String;I)V

    .line 745
    .line 746
    .line 747
    iput p1, p0, Lnnt;->e:I

    .line 748
    .line 749
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 750
    .line 751
    .line 752
    move-result-object p1

    .line 753
    iput-object p1, p0, Lnnt;->f:Lj$/time/Instant;

    .line 754
    .line 755
    goto :goto_1

    .line 756
    :cond_15
    sget-object v0, Lnns;->f:Lnns;

    .line 757
    .line 758
    if-ne v0, p1, :cond_18

    .line 759
    .line 760
    aget-object p1, p2, v5

    .line 761
    .line 762
    if-nez p1, :cond_16

    .line 763
    .line 764
    sget-object p0, Lnnu;->f:Lxhg;

    .line 765
    .line 766
    sget-object p1, Lood;->a:Lood;

    .line 767
    .line 768
    invoke-virtual {p0, p1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 769
    .line 770
    .line 771
    move-result-object p0

    .line 772
    const/16 p1, 0x62

    .line 773
    .line 774
    invoke-interface {p0, v3, v2, p1, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 775
    .line 776
    .line 777
    move-result-object p0

    .line 778
    check-cast p0, Lxhd;

    .line 779
    .line 780
    invoke-interface {p0, v9}, Lxhd;->t(Ljava/lang/String;)V

    .line 781
    .line 782
    .line 783
    goto :goto_0

    .line 784
    :cond_16
    aget-object v0, p2, v4

    .line 785
    .line 786
    if-nez v0, :cond_17

    .line 787
    .line 788
    sget-object p0, Lnnu;->f:Lxhg;

    .line 789
    .line 790
    sget-object p1, Lood;->a:Lood;

    .line 791
    .line 792
    invoke-virtual {p0, p1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 793
    .line 794
    .line 795
    move-result-object p0

    .line 796
    const/16 p1, 0x66

    .line 797
    .line 798
    invoke-interface {p0, v3, v2, p1, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 799
    .line 800
    .line 801
    move-result-object p0

    .line 802
    check-cast p0, Lxhd;

    .line 803
    .line 804
    invoke-interface {p0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 805
    .line 806
    .line 807
    goto :goto_0

    .line 808
    :cond_17
    iget-object p0, p0, Lnnu;->g:Lnnt;

    .line 809
    .line 810
    check-cast p1, Ljava/lang/Number;

    .line 811
    .line 812
    invoke-virtual {p1}, Ljava/lang/Number;->intValue()I

    .line 813
    .line 814
    .line 815
    move-result p1

    .line 816
    aget-object p2, p2, v4

    .line 817
    .line 818
    check-cast p2, Ljava/lang/Number;

    .line 819
    .line 820
    invoke-virtual {p2}, Ljava/lang/Number;->intValue()I

    .line 821
    .line 822
    .line 823
    move-result p2

    .line 824
    invoke-static {p1}, Lnnt;->d(I)Ljava/lang/String;

    .line 825
    .line 826
    .line 827
    move-result-object p1

    .line 828
    iget-object p0, p0, Lnnt;->b:Lqhs;

    .line 829
    .line 830
    const-string v0, ".ShowTimesWhenAction"

    .line 831
    .line 832
    invoke-virtual {p1, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 833
    .line 834
    .line 835
    move-result-object p1

    .line 836
    invoke-interface {p0, p1, p2}, Lqhs;->d(Ljava/lang/String;I)V

    .line 837
    .line 838
    .line 839
    goto :goto_1

    .line 840
    :cond_18
    sget-object p0, Lnnu;->f:Lxhg;

    .line 841
    .line 842
    sget-object p2, Lood;->a:Lood;

    .line 843
    .line 844
    invoke-virtual {p0, p2}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 845
    .line 846
    .line 847
    move-result-object p0

    .line 848
    const/16 p2, 0x6c

    .line 849
    .line 850
    invoke-interface {p0, v3, v2, p2, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 851
    .line 852
    .line 853
    move-result-object p0

    .line 854
    check-cast p0, Lxhd;

    .line 855
    .line 856
    const-string p2, "unhandled metricsType: %s"

    .line 857
    .line 858
    invoke-interface {p0, p2, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 859
    .line 860
    .line 861
    :goto_0
    move v4, v5

    .line 862
    :goto_1
    return v4
.end method
