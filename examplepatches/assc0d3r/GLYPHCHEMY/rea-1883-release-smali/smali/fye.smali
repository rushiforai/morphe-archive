.class public final Lfye;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lyag;


# static fields
.field public static final a:Lxhg;


# instance fields
.field private final b:Lfxf;

.field private final c:Lfyh;

.field private final d:Ljava/util/List;

.field private final e:Landroid/content/Context;

.field private final f:Lyce;

.field private final g:Lqhw;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/crank/transformerexpression/TransformerExpressionEngineLoader"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lfye;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Lfxf;Lfyh;Ljava/util/List;Landroid/content/Context;Lqhw;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lfye;->b:Lfxf;

    .line 5
    .line 6
    iput-object p2, p0, Lfye;->c:Lfyh;

    .line 7
    .line 8
    iput-object p3, p0, Lfye;->d:Ljava/util/List;

    .line 9
    .line 10
    iput-object p4, p0, Lfye;->e:Landroid/content/Context;

    .line 11
    .line 12
    iput-object p5, p0, Lfye;->g:Lqhw;

    .line 13
    .line 14
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 15
    .line 16
    .line 17
    move-result-object p3

    .line 18
    iget-object p3, p3, Lnqa;->c:Lycf;

    .line 19
    .line 20
    iput-object p3, p0, Lfye;->f:Lyce;

    .line 21
    .line 22
    invoke-virtual {p2, p1}, Lfxw;->l(Lfxy;)V

    .line 23
    .line 24
    .line 25
    return-void
.end method

.method public static c(Landroid/content/Context;Ljava/util/List;)Lzau;
    .locals 11

    .line 1
    invoke-static {p0}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    sget-object v0, Lzax;->a:Lzax;

    .line 6
    .line 7
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    const/4 v1, 0x3

    .line 12
    new-array v2, v1, [Lomh;

    .line 13
    .line 14
    sget-object v3, Lfxj;->O:Lomh;

    .line 15
    .line 16
    const/4 v4, 0x0

    .line 17
    aput-object v3, v2, v4

    .line 18
    .line 19
    sget-object v3, Lgjf;->j:Lomh;

    .line 20
    .line 21
    const/4 v5, 0x1

    .line 22
    aput-object v3, v2, v5

    .line 23
    .line 24
    sget-object v3, Lgjf;->k:Lomh;

    .line 25
    .line 26
    const/4 v6, 0x2

    .line 27
    aput-object v3, v2, v6

    .line 28
    .line 29
    invoke-static {v0, v2}, Lccz;->Z(Laawz;[Lomh;)V

    .line 30
    .line 31
    .line 32
    sget-object v2, Lzaw;->a:Lzaw;

    .line 33
    .line 34
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 35
    .line 36
    .line 37
    move-result-object v3

    .line 38
    invoke-virtual {v3}, Laawz;->O()V

    .line 39
    .line 40
    .line 41
    iget-object v7, v3, Laawz;->b:Laaxe;

    .line 42
    .line 43
    check-cast v7, Lzaw;

    .line 44
    .line 45
    iget v8, v7, Lzaw;->b:I

    .line 46
    .line 47
    or-int/2addr v8, v6

    .line 48
    iput v8, v7, Lzaw;->b:I

    .line 49
    .line 50
    const/16 v8, 0x8

    .line 51
    .line 52
    iput v8, v7, Lzaw;->d:I

    .line 53
    .line 54
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    .line 55
    .line 56
    .line 57
    move-result-object v3

    .line 58
    check-cast v3, Lzaw;

    .line 59
    .line 60
    const-string v7, "dynamic_art_max_sentence_word_num"

    .line 61
    .line 62
    invoke-virtual {v0, v7, v3}, Laawz;->bN(Ljava/lang/String;Lzaw;)V

    .line 63
    .line 64
    .line 65
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 66
    .line 67
    .line 68
    move-result-object v3

    .line 69
    invoke-virtual {v3}, Laawz;->O()V

    .line 70
    .line 71
    .line 72
    iget-object v7, v3, Laawz;->b:Laaxe;

    .line 73
    .line 74
    check-cast v7, Lzaw;

    .line 75
    .line 76
    iget v9, v7, Lzaw;->b:I

    .line 77
    .line 78
    or-int/2addr v9, v6

    .line 79
    iput v9, v7, Lzaw;->b:I

    .line 80
    .line 81
    iput v8, v7, Lzaw;->d:I

    .line 82
    .line 83
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    .line 84
    .line 85
    .line 86
    move-result-object v3

    .line 87
    check-cast v3, Lzaw;

    .line 88
    .line 89
    const-string v7, "customoji_max_sentence_word_num"

    .line 90
    .line 91
    invoke-virtual {v0, v7, v3}, Laawz;->bN(Ljava/lang/String;Lzaw;)V

    .line 92
    .line 93
    .line 94
    const/4 v3, 0x7

    .line 95
    new-array v3, v3, [Lomh;

    .line 96
    .line 97
    sget-object v7, Lfxj;->R:Lomh;

    .line 98
    .line 99
    aput-object v7, v3, v4

    .line 100
    .line 101
    sget-object v7, Lfxj;->S:Lomh;

    .line 102
    .line 103
    aput-object v7, v3, v5

    .line 104
    .line 105
    sget-object v7, Lfxj;->T:Lomh;

    .line 106
    .line 107
    aput-object v7, v3, v6

    .line 108
    .line 109
    sget-object v7, Lfxj;->U:Lomh;

    .line 110
    .line 111
    aput-object v7, v3, v1

    .line 112
    .line 113
    const/4 v1, 0x4

    .line 114
    sget-object v7, Lfxj;->Q:Lomh;

    .line 115
    .line 116
    aput-object v7, v3, v1

    .line 117
    .line 118
    const/4 v1, 0x5

    .line 119
    sget-object v7, Lgjf;->z:Lomh;

    .line 120
    .line 121
    aput-object v7, v3, v1

    .line 122
    .line 123
    const/4 v1, 0x6

    .line 124
    sget-object v7, Lgjf;->e:Lomh;

    .line 125
    .line 126
    aput-object v7, v3, v1

    .line 127
    .line 128
    invoke-static {v0, v3}, Lccz;->X(Laawz;[Lomh;)V

    .line 129
    .line 130
    .line 131
    sget-object v1, Lfxj;->as:Lomh;

    .line 132
    .line 133
    invoke-interface {v1}, Lomh;->h()Ljava/lang/String;

    .line 134
    .line 135
    .line 136
    move-result-object v3

    .line 137
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 138
    .line 139
    .line 140
    move-result-object v7

    .line 141
    invoke-interface {v1}, Lomh;->g()Ljava/lang/Object;

    .line 142
    .line 143
    .line 144
    move-result-object v1

    .line 145
    check-cast v1, Ljava/lang/String;

    .line 146
    .line 147
    invoke-virtual {v7, v1}, Laawz;->bM(Ljava/lang/String;)V

    .line 148
    .line 149
    .line 150
    invoke-virtual {v7}, Laawz;->J()Laaxe;

    .line 151
    .line 152
    .line 153
    move-result-object v1

    .line 154
    check-cast v1, Lzaw;

    .line 155
    .line 156
    invoke-virtual {v0, v3, v1}, Laawz;->bN(Ljava/lang/String;Lzaw;)V

    .line 157
    .line 158
    .line 159
    const v1, 0x7f140975

    .line 160
    .line 161
    .line 162
    invoke-virtual {p0, v1, v4}, Lcgm;->x(IZ)Z

    .line 163
    .line 164
    .line 165
    move-result v1

    .line 166
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 167
    .line 168
    .line 169
    move-result-object v3

    .line 170
    sget-object v7, Lgjf;->r:Lomh;

    .line 171
    .line 172
    new-instance v8, Lrfj;

    .line 173
    .line 174
    invoke-direct {v8, v7, v5}, Lrfj;-><init>(Lomh;I)V

    .line 175
    .line 176
    .line 177
    invoke-virtual {v8, p1}, Lrfj;->g(Ljava/lang/Iterable;)Z

    .line 178
    .line 179
    .line 180
    move-result v8

    .line 181
    invoke-virtual {v3}, Laawz;->O()V

    .line 182
    .line 183
    .line 184
    iget-object v9, v3, Laawz;->b:Laaxe;

    .line 185
    .line 186
    check-cast v9, Lzaw;

    .line 187
    .line 188
    iget v10, v9, Lzaw;->b:I

    .line 189
    .line 190
    or-int/2addr v10, v5

    .line 191
    iput v10, v9, Lzaw;->b:I

    .line 192
    .line 193
    iput-boolean v8, v9, Lzaw;->c:Z

    .line 194
    .line 195
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    .line 196
    .line 197
    .line 198
    move-result-object v3

    .line 199
    check-cast v3, Lzaw;

    .line 200
    .line 201
    const-string v8, "enable_expression_moment"

    .line 202
    .line 203
    invoke-virtual {v0, v8, v3}, Laawz;->bN(Ljava/lang/String;Lzaw;)V

    .line 204
    .line 205
    .line 206
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 207
    .line 208
    .line 209
    move-result-object v3

    .line 210
    sget-object v8, Lgjf;->u:Lomh;

    .line 211
    .line 212
    new-instance v9, Lrfj;

    .line 213
    .line 214
    invoke-direct {v9, v8, v5}, Lrfj;-><init>(Lomh;I)V

    .line 215
    .line 216
    .line 217
    invoke-virtual {v9, p1}, Lrfj;->g(Ljava/lang/Iterable;)Z

    .line 218
    .line 219
    .line 220
    move-result v8

    .line 221
    invoke-virtual {v3}, Laawz;->O()V

    .line 222
    .line 223
    .line 224
    iget-object v9, v3, Laawz;->b:Laaxe;

    .line 225
    .line 226
    check-cast v9, Lzaw;

    .line 227
    .line 228
    iget v10, v9, Lzaw;->b:I

    .line 229
    .line 230
    or-int/2addr v10, v5

    .line 231
    iput v10, v9, Lzaw;->b:I

    .line 232
    .line 233
    iput-boolean v8, v9, Lzaw;->c:Z

    .line 234
    .line 235
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    .line 236
    .line 237
    .line 238
    move-result-object v3

    .line 239
    check-cast v3, Lzaw;

    .line 240
    .line 241
    const-string v8, "enable_proactive_emoji_kitchen"

    .line 242
    .line 243
    invoke-virtual {v0, v8, v3}, Laawz;->bN(Ljava/lang/String;Lzaw;)V

    .line 244
    .line 245
    .line 246
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 247
    .line 248
    .line 249
    move-result-object v3

    .line 250
    sget-object v8, Lhcd;->a:Lomh;

    .line 251
    .line 252
    new-instance v9, Lrfj;

    .line 253
    .line 254
    invoke-direct {v9, v8, v5}, Lrfj;-><init>(Lomh;I)V

    .line 255
    .line 256
    .line 257
    invoke-virtual {v9, p1}, Lrfj;->g(Ljava/lang/Iterable;)Z

    .line 258
    .line 259
    .line 260
    move-result v8

    .line 261
    invoke-virtual {v3}, Laawz;->O()V

    .line 262
    .line 263
    .line 264
    iget-object v9, v3, Laawz;->b:Laaxe;

    .line 265
    .line 266
    check-cast v9, Lzaw;

    .line 267
    .line 268
    iget v10, v9, Lzaw;->b:I

    .line 269
    .line 270
    or-int/2addr v10, v5

    .line 271
    iput v10, v9, Lzaw;->b:I

    .line 272
    .line 273
    iput-boolean v8, v9, Lzaw;->c:Z

    .line 274
    .line 275
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    .line 276
    .line 277
    .line 278
    move-result-object v3

    .line 279
    check-cast v3, Lzaw;

    .line 280
    .line 281
    const-string v8, "enable_dynamic_art"

    .line 282
    .line 283
    invoke-virtual {v0, v8, v3}, Laawz;->bN(Ljava/lang/String;Lzaw;)V

    .line 284
    .line 285
    .line 286
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 287
    .line 288
    .line 289
    move-result-object v3

    .line 290
    if-eqz v1, :cond_0

    .line 291
    .line 292
    new-instance v8, Lrfj;

    .line 293
    .line 294
    invoke-direct {v8, v7, v5}, Lrfj;-><init>(Lomh;I)V

    .line 295
    .line 296
    .line 297
    invoke-virtual {v8, p1}, Lrfj;->g(Ljava/lang/Iterable;)Z

    .line 298
    .line 299
    .line 300
    move-result p1

    .line 301
    if-eqz p1, :cond_0

    .line 302
    .line 303
    move p1, v5

    .line 304
    goto :goto_0

    .line 305
    :cond_0
    move p1, v4

    .line 306
    :goto_0
    invoke-virtual {v3}, Laawz;->O()V

    .line 307
    .line 308
    .line 309
    iget-object v7, v3, Laawz;->b:Laaxe;

    .line 310
    .line 311
    check-cast v7, Lzaw;

    .line 312
    .line 313
    iget v8, v7, Lzaw;->b:I

    .line 314
    .line 315
    or-int/2addr v8, v5

    .line 316
    iput v8, v7, Lzaw;->b:I

    .line 317
    .line 318
    iput-boolean p1, v7, Lzaw;->c:Z

    .line 319
    .line 320
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    .line 321
    .line 322
    .line 323
    move-result-object p1

    .line 324
    check-cast p1, Lzaw;

    .line 325
    .line 326
    const-string v3, "t2e_enabled"

    .line 327
    .line 328
    invoke-virtual {v0, v3, p1}, Laawz;->bN(Ljava/lang/String;Lzaw;)V

    .line 329
    .line 330
    .line 331
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 332
    .line 333
    .line 334
    move-result-object p1

    .line 335
    if-eqz v1, :cond_1

    .line 336
    .line 337
    sget-object v1, Lgjf;->h:Lomh;

    .line 338
    .line 339
    invoke-interface {v1}, Lomh;->g()Ljava/lang/Object;

    .line 340
    .line 341
    .line 342
    move-result-object v1

    .line 343
    check-cast v1, Ljava/lang/Boolean;

    .line 344
    .line 345
    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 346
    .line 347
    .line 348
    move-result v1

    .line 349
    if-eqz v1, :cond_1

    .line 350
    .line 351
    move v4, v5

    .line 352
    :cond_1
    invoke-virtual {p1}, Laawz;->O()V

    .line 353
    .line 354
    .line 355
    iget-object v1, p1, Laawz;->b:Laaxe;

    .line 356
    .line 357
    check-cast v1, Lzaw;

    .line 358
    .line 359
    iget v3, v1, Lzaw;->b:I

    .line 360
    .line 361
    or-int/2addr v3, v5

    .line 362
    iput v3, v1, Lzaw;->b:I

    .line 363
    .line 364
    iput-boolean v4, v1, Lzaw;->c:Z

    .line 365
    .line 366
    invoke-virtual {p1}, Laawz;->J()Laaxe;

    .line 367
    .line 368
    .line 369
    move-result-object p1

    .line 370
    check-cast p1, Lzaw;

    .line 371
    .line 372
    const-string v1, "return_concept"

    .line 373
    .line 374
    invoke-virtual {v0, v1, p1}, Laawz;->bN(Ljava/lang/String;Lzaw;)V

    .line 375
    .line 376
    .line 377
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 378
    .line 379
    .line 380
    move-result-object p1

    .line 381
    invoke-static {p0}, Lpjh;->K(Lqzm;)Z

    .line 382
    .line 383
    .line 384
    move-result p0

    .line 385
    invoke-virtual {p1}, Laawz;->O()V

    .line 386
    .line 387
    .line 388
    iget-object v1, p1, Laawz;->b:Laaxe;

    .line 389
    .line 390
    check-cast v1, Lzaw;

    .line 391
    .line 392
    iget v3, v1, Lzaw;->b:I

    .line 393
    .line 394
    or-int/2addr v3, v5

    .line 395
    iput v3, v1, Lzaw;->b:I

    .line 396
    .line 397
    iput-boolean p0, v1, Lzaw;->c:Z

    .line 398
    .line 399
    invoke-virtual {p1}, Laawz;->J()Laaxe;

    .line 400
    .line 401
    .line 402
    move-result-object p0

    .line 403
    check-cast p0, Lzaw;

    .line 404
    .line 405
    const-string p1, "emoji_preference_on"

    .line 406
    .line 407
    invoke-virtual {v0, p1, p0}, Laawz;->bN(Ljava/lang/String;Lzaw;)V

    .line 408
    .line 409
    .line 410
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 411
    .line 412
    .line 413
    move-result-object p0

    .line 414
    sget-object p1, Lgjf;->B:Lomh;

    .line 415
    .line 416
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 417
    .line 418
    .line 419
    move-result-object p1

    .line 420
    check-cast p1, Ljava/lang/Boolean;

    .line 421
    .line 422
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 423
    .line 424
    .line 425
    move-result p1

    .line 426
    invoke-virtual {p0}, Laawz;->O()V

    .line 427
    .line 428
    .line 429
    iget-object v1, p0, Laawz;->b:Laaxe;

    .line 430
    .line 431
    check-cast v1, Lzaw;

    .line 432
    .line 433
    iget v2, v1, Lzaw;->b:I

    .line 434
    .line 435
    or-int/2addr v2, v5

    .line 436
    iput v2, v1, Lzaw;->b:I

    .line 437
    .line 438
    iput-boolean p1, v1, Lzaw;->c:Z

    .line 439
    .line 440
    invoke-virtual {p0}, Laawz;->J()Laaxe;

    .line 441
    .line 442
    .line 443
    move-result-object p0

    .line 444
    check-cast p0, Lzaw;

    .line 445
    .line 446
    const-string p1, "enable_add_punctuation_into_dynamic_art_sticker"

    .line 447
    .line 448
    invoke-virtual {v0, p1, p0}, Laawz;->bN(Ljava/lang/String;Lzaw;)V

    .line 449
    .line 450
    .line 451
    sget-object p0, Lzau;->a:Lzau;

    .line 452
    .line 453
    invoke-virtual {p0}, Laaxe;->n()Laawz;

    .line 454
    .line 455
    .line 456
    move-result-object p0

    .line 457
    sget-object p1, Lzav;->k:Lzav;

    .line 458
    .line 459
    invoke-virtual {p0}, Laawz;->O()V

    .line 460
    .line 461
    .line 462
    iget-object v1, p0, Laawz;->b:Laaxe;

    .line 463
    .line 464
    check-cast v1, Lzau;

    .line 465
    .line 466
    iget p1, p1, Lzav;->l:I

    .line 467
    .line 468
    iput p1, v1, Lzau;->c:I

    .line 469
    .line 470
    iget p1, v1, Lzau;->b:I

    .line 471
    .line 472
    or-int/2addr p1, v5

    .line 473
    iput p1, v1, Lzau;->b:I

    .line 474
    .line 475
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 476
    .line 477
    .line 478
    move-result-object p1

    .line 479
    check-cast p1, Lzax;

    .line 480
    .line 481
    invoke-virtual {p0}, Laawz;->O()V

    .line 482
    .line 483
    .line 484
    iget-object v0, p0, Laawz;->b:Laaxe;

    .line 485
    .line 486
    check-cast v0, Lzau;

    .line 487
    .line 488
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 489
    .line 490
    .line 491
    iput-object p1, v0, Lzau;->d:Lzax;

    .line 492
    .line 493
    iget p1, v0, Lzau;->b:I

    .line 494
    .line 495
    or-int/2addr p1, v6

    .line 496
    iput p1, v0, Lzau;->b:I

    .line 497
    .line 498
    invoke-virtual {p0}, Laawz;->J()Laaxe;

    .line 499
    .line 500
    .line 501
    move-result-object p0

    .line 502
    check-cast p0, Lzau;

    .line 503
    .line 504
    return-object p0
.end method

.method public static d(Ljava/util/List;)Ljava/util/Locale;
    .locals 4

    .line 1
    sget-object v0, Lfxj;->e:Lomh;

    .line 2
    .line 3
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Ljava/lang/Boolean;

    .line 8
    .line 9
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    if-nez v0, :cond_0

    .line 14
    .line 15
    const/4 p0, 0x0

    .line 16
    goto :goto_0

    .line 17
    :cond_0
    sget-object v0, Lfxj;->ar:Lomh;

    .line 18
    .line 19
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 20
    .line 21
    .line 22
    move-result-object v0

    .line 23
    check-cast v0, Ljava/lang/String;

    .line 24
    .line 25
    invoke-static {p0, v0}, Lfyi;->a(Ljava/util/List;Ljava/lang/String;)Ljava/util/Locale;

    .line 26
    .line 27
    .line 28
    move-result-object v1

    .line 29
    if-nez v1, :cond_1

    .line 30
    .line 31
    const-class v2, Lfye;

    .line 32
    .line 33
    invoke-static {v2}, Lwcs;->bH(Ljava/lang/Class;)Lwrj;

    .line 34
    .line 35
    .line 36
    move-result-object v2

    .line 37
    const-string v3, "keyboard locales"

    .line 38
    .line 39
    invoke-virtual {v2, v3, p0}, Lwrj;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 40
    .line 41
    .line 42
    const-string p0, "supported locales"

    .line 43
    .line 44
    invoke-virtual {v2, p0, v0}, Lwrj;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 45
    .line 46
    .line 47
    :cond_1
    move-object p0, v1

    .line 48
    :goto_0
    return-object p0
.end method


# virtual methods
.method public final a()Lycb;
    .locals 11

    .line 1
    iget-object v0, p0, Lfye;->d:Ljava/util/List;

    .line 2
    .line 3
    invoke-static {v0}, Lfye;->d(Ljava/util/List;)Ljava/util/Locale;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    const/4 v1, 0x1

    .line 8
    if-nez v0, :cond_0

    .line 9
    .line 10
    sget-object v0, Lzat;->a:Lzat;

    .line 11
    .line 12
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 13
    .line 14
    .line 15
    move-result-object v0

    .line 16
    sget-object v2, Lzav;->k:Lzav;

    .line 17
    .line 18
    invoke-virtual {v0}, Laawz;->O()V

    .line 19
    .line 20
    .line 21
    iget-object v3, v0, Laawz;->b:Laaxe;

    .line 22
    .line 23
    check-cast v3, Lzat;

    .line 24
    .line 25
    iget v2, v2, Lzav;->l:I

    .line 26
    .line 27
    iput v2, v3, Lzat;->c:I

    .line 28
    .line 29
    iget v2, v3, Lzat;->b:I

    .line 30
    .line 31
    or-int/2addr v2, v1

    .line 32
    iput v2, v3, Lzat;->b:I

    .line 33
    .line 34
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 35
    .line 36
    .line 37
    move-result-object v0

    .line 38
    check-cast v0, Lzat;

    .line 39
    .line 40
    iget-object v1, p0, Lfye;->b:Lfxf;

    .line 41
    .line 42
    invoke-interface {v1, v0}, Lfxf;->c(Lzat;)Lycb;

    .line 43
    .line 44
    .line 45
    move-result-object v0

    .line 46
    iget-object p0, p0, Lfye;->c:Lfyh;

    .line 47
    .line 48
    invoke-virtual {p0, v1}, Lfxw;->n(Lfxy;)V

    .line 49
    .line 50
    .line 51
    return-object v0

    .line 52
    :cond_0
    iget-object v2, p0, Lfye;->c:Lfyh;

    .line 53
    .line 54
    invoke-virtual {v2, v0}, Lfyh;->a(Ljava/util/Locale;)Lfyg;

    .line 55
    .line 56
    .line 57
    move-result-object v0

    .line 58
    invoke-virtual {v0}, Lfyg;->r()Z

    .line 59
    .line 60
    .line 61
    move-result v2

    .line 62
    const/4 v3, 0x0

    .line 63
    if-eqz v2, :cond_5

    .line 64
    .line 65
    iget-object v2, p0, Lfye;->e:Landroid/content/Context;

    .line 66
    .line 67
    :try_start_0
    new-instance v4, Ljava/io/FileInputStream;

    .line 68
    .line 69
    iget-object v5, v0, Lfyg;->h:Ljava/lang/String;

    .line 70
    .line 71
    invoke-direct {v4, v5}, Ljava/io/FileInputStream;-><init>(Ljava/lang/String;)V
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_0

    .line 72
    .line 73
    .line 74
    :try_start_1
    invoke-static {}, Laawt;->a()Laawt;

    .line 75
    .line 76
    .line 77
    move-result-object v5

    .line 78
    sget-object v6, Lzkh;->a:Lzkh;

    .line 79
    .line 80
    sget v7, Laawj;->l:I

    .line 81
    .line 82
    new-instance v7, Laawi;

    .line 83
    .line 84
    const/16 v8, 0x1000

    .line 85
    .line 86
    invoke-direct {v7, v4, v8}, Laawi;-><init>(Ljava/io/InputStream;I)V

    .line 87
    .line 88
    .line 89
    invoke-static {v6, v7, v5}, Laaxe;->z(Laaxe;Laawj;Laawt;)Laaxe;

    .line 90
    .line 91
    .line 92
    move-result-object v5

    .line 93
    invoke-static {v5}, Laaxe;->S(Laaxe;)V

    .line 94
    .line 95
    .line 96
    check-cast v5, Lzkh;

    .line 97
    .line 98
    new-instance v6, Ljava/util/HashSet;

    .line 99
    .line 100
    invoke-direct {v6}, Ljava/util/HashSet;-><init>()V

    .line 101
    .line 102
    .line 103
    iget-object v5, v5, Lzkh;->b:Laaxu;

    .line 104
    .line 105
    invoke-interface {v5}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 106
    .line 107
    .line 108
    move-result-object v5

    .line 109
    :goto_0
    invoke-interface {v5}, Ljava/util/Iterator;->hasNext()Z

    .line 110
    .line 111
    .line 112
    move-result v7

    .line 113
    if-eqz v7, :cond_4

    .line 114
    .line 115
    invoke-interface {v5}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 116
    .line 117
    .line 118
    move-result-object v7

    .line 119
    check-cast v7, Lzkg;

    .line 120
    .line 121
    iget-object v7, v7, Lzkg;->b:Laaxu;

    .line 122
    .line 123
    invoke-interface {v7}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 124
    .line 125
    .line 126
    move-result-object v7

    .line 127
    :goto_1
    invoke-interface {v7}, Ljava/util/Iterator;->hasNext()Z

    .line 128
    .line 129
    .line 130
    move-result v8

    .line 131
    if-eqz v8, :cond_3

    .line 132
    .line 133
    invoke-interface {v7}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 134
    .line 135
    .line 136
    move-result-object v8

    .line 137
    check-cast v8, Lzki;

    .line 138
    .line 139
    iget v9, v8, Lzki;->b:I

    .line 140
    .line 141
    and-int/lit8 v9, v9, 0x2

    .line 142
    .line 143
    if-eqz v9, :cond_2

    .line 144
    .line 145
    iget v9, v8, Lzki;->c:I

    .line 146
    .line 147
    invoke-static {v9}, La;->aC(I)I

    .line 148
    .line 149
    .line 150
    move-result v9

    .line 151
    if-nez v9, :cond_1

    .line 152
    .line 153
    move v9, v1

    .line 154
    :cond_1
    const/4 v10, 0x3

    .line 155
    if-ne v9, v10, :cond_2

    .line 156
    .line 157
    iget-object v8, v8, Lzki;->d:Ljava/lang/String;

    .line 158
    .line 159
    invoke-interface {v6, v8}, Ljava/util/Set;->add(Ljava/lang/Object;)Z
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 160
    .line 161
    .line 162
    :cond_2
    goto :goto_1

    .line 163
    :cond_3
    goto :goto_0

    .line 164
    :cond_4
    :try_start_2
    invoke-virtual {v4}, Ljava/io/FileInputStream;->close()V
    :try_end_2
    .catch Ljava/io/IOException; {:try_start_2 .. :try_end_2} :catch_0

    .line 165
    .line 166
    .line 167
    goto :goto_3

    .line 168
    :catchall_0
    move-exception v5

    .line 169
    :try_start_3
    invoke-virtual {v4}, Ljava/io/FileInputStream;->close()V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 170
    .line 171
    .line 172
    goto :goto_2

    .line 173
    :catchall_1
    move-exception v4

    .line 174
    :try_start_4
    invoke-virtual {v5, v4}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 175
    .line 176
    .line 177
    :goto_2
    throw v5
    :try_end_4
    .catch Ljava/io/IOException; {:try_start_4 .. :try_end_4} :catch_0

    .line 178
    :catch_0
    sget-object v4, Lfye;->a:Lxhg;

    .line 179
    .line 180
    invoke-virtual {v4}, Lxgw;->d()Lxhu;

    .line 181
    .line 182
    .line 183
    move-result-object v4

    .line 184
    check-cast v4, Lxhd;

    .line 185
    .line 186
    const/16 v5, 0x9a

    .line 187
    .line 188
    const-string v6, "TransformerExpressionEngineLoader.java"

    .line 189
    .line 190
    const-string v7, "com/google/android/apps/inputmethod/libs/crank/transformerexpression/TransformerExpressionEngineLoader"

    .line 191
    .line 192
    const-string v8, "allEmojisInMapping"

    .line 193
    .line 194
    invoke-interface {v4, v7, v8, v5, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 195
    .line 196
    .line 197
    move-result-object v4

    .line 198
    check-cast v4, Lxhd;

    .line 199
    .line 200
    const-string v5, "cannot parse the emoji mapping"

    .line 201
    .line 202
    invoke-interface {v4, v5}, Lxhd;->t(Ljava/lang/String;)V

    .line 203
    .line 204
    .line 205
    new-instance v6, Ljava/util/HashSet;

    .line 206
    .line 207
    invoke-direct {v6}, Ljava/util/HashSet;-><init>()V

    .line 208
    .line 209
    .line 210
    :goto_3
    invoke-static {v2, v6}, Lccz;->O(Landroid/content/Context;Ljava/util/Set;)Lorm;

    .line 211
    .line 212
    .line 213
    move-result-object v2

    .line 214
    new-instance v4, Lfyd;

    .line 215
    .line 216
    invoke-direct {v4, p0, v0, v1}, Lfyd;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 217
    .line 218
    .line 219
    iget-object v1, p0, Lfye;->f:Lyce;

    .line 220
    .line 221
    invoke-virtual {v2, v4, v1}, Lorm;->t(Lyah;Ljava/util/concurrent/Executor;)Lorm;

    .line 222
    .line 223
    .line 224
    move-result-object v2

    .line 225
    new-instance v4, Lfyd;

    .line 226
    .line 227
    invoke-direct {v4, p0, v0, v3}, Lfyd;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 228
    .line 229
    .line 230
    const-class v0, Ljava/lang/Throwable;

    .line 231
    .line 232
    invoke-virtual {v2, v0, v4, v1}, Lorm;->d(Ljava/lang/Class;Lyah;Ljava/util/concurrent/Executor;)Lorm;

    .line 233
    .line 234
    .line 235
    move-result-object v0

    .line 236
    invoke-virtual {v0}, Lorm;->r()Lorm;

    .line 237
    .line 238
    .line 239
    move-result-object v0

    .line 240
    iget-object p0, p0, Lfye;->g:Lqhw;

    .line 241
    .line 242
    sget-object v1, Lgyn;->ab:Lgyn;

    .line 243
    .line 244
    new-array v2, v3, [Ljava/lang/Object;

    .line 245
    .line 246
    invoke-interface {p0, v1, v2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 247
    .line 248
    .line 249
    goto :goto_4

    .line 250
    :cond_5
    iget-object v0, p0, Lfye;->c:Lfyh;

    .line 251
    .line 252
    iget-object p0, p0, Lfye;->g:Lqhw;

    .line 253
    .line 254
    const/4 v1, 0x0

    .line 255
    invoke-virtual {v0, v1}, Lfxw;->k(Ljava/util/Locale;)Lycb;

    .line 256
    .line 257
    .line 258
    move-result-object v0

    .line 259
    sget-object v1, Lgyn;->ac:Lgyn;

    .line 260
    .line 261
    new-array v2, v3, [Ljava/lang/Object;

    .line 262
    .line 263
    invoke-interface {p0, v1, v2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 264
    .line 265
    .line 266
    :goto_4
    return-object v0
.end method

.method public final b(Lfyg;Ljava/util/Set;)Lycb;
    .locals 9

    .line 1
    invoke-interface {p2}, Ljava/util/Set;->size()I

    .line 2
    .line 3
    .line 4
    sget-object v0, Lzat;->a:Lzat;

    .line 5
    .line 6
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 7
    .line 8
    .line 9
    move-result-object v0

    .line 10
    sget-object v1, Lzav;->k:Lzav;

    .line 11
    .line 12
    invoke-virtual {v0}, Laawz;->O()V

    .line 13
    .line 14
    .line 15
    iget-object v2, v0, Laawz;->b:Laaxe;

    .line 16
    .line 17
    check-cast v2, Lzat;

    .line 18
    .line 19
    iget v1, v1, Lzav;->l:I

    .line 20
    .line 21
    iput v1, v2, Lzat;->c:I

    .line 22
    .line 23
    iget v1, v2, Lzat;->b:I

    .line 24
    .line 25
    or-int/lit8 v1, v1, 0x1

    .line 26
    .line 27
    iput v1, v2, Lzat;->b:I

    .line 28
    .line 29
    sget-object v1, Lzax;->a:Lzax;

    .line 30
    .line 31
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 32
    .line 33
    .line 34
    move-result-object v1

    .line 35
    sget-object v2, Lzaw;->a:Lzaw;

    .line 36
    .line 37
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 38
    .line 39
    .line 40
    move-result-object v3

    .line 41
    invoke-virtual {v3}, Laawz;->O()V

    .line 42
    .line 43
    .line 44
    iget-object v4, v3, Laawz;->b:Laaxe;

    .line 45
    .line 46
    check-cast v4, Lzaw;

    .line 47
    .line 48
    iget v5, v4, Lzaw;->b:I

    .line 49
    .line 50
    const/4 v6, 0x2

    .line 51
    or-int/2addr v5, v6

    .line 52
    iput v5, v4, Lzaw;->b:I

    .line 53
    .line 54
    iput v6, v4, Lzaw;->d:I

    .line 55
    .line 56
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    .line 57
    .line 58
    .line 59
    move-result-object v3

    .line 60
    check-cast v3, Lzaw;

    .line 61
    .line 62
    const-string v4, "concept_prediction_num_query_predictions"

    .line 63
    .line 64
    invoke-virtual {v1, v4, v3}, Laawz;->bN(Ljava/lang/String;Lzaw;)V

    .line 65
    .line 66
    .line 67
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 68
    .line 69
    .line 70
    move-result-object v3

    .line 71
    invoke-virtual {v3}, Laawz;->O()V

    .line 72
    .line 73
    .line 74
    iget-object v4, v3, Laawz;->b:Laaxe;

    .line 75
    .line 76
    check-cast v4, Lzaw;

    .line 77
    .line 78
    iget v5, v4, Lzaw;->b:I

    .line 79
    .line 80
    or-int/2addr v5, v6

    .line 81
    iput v5, v4, Lzaw;->b:I

    .line 82
    .line 83
    iput v6, v4, Lzaw;->d:I

    .line 84
    .line 85
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    .line 86
    .line 87
    .line 88
    move-result-object v3

    .line 89
    check-cast v3, Lzaw;

    .line 90
    .line 91
    const-string v4, "concept_prediction_max_word_num_suffix_match"

    .line 92
    .line 93
    invoke-virtual {v1, v4, v3}, Laawz;->bN(Ljava/lang/String;Lzaw;)V

    .line 94
    .line 95
    .line 96
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 97
    .line 98
    .line 99
    move-result-object v3

    .line 100
    invoke-virtual {v3}, Laawz;->O()V

    .line 101
    .line 102
    .line 103
    iget-object v4, v3, Laawz;->b:Laaxe;

    .line 104
    .line 105
    check-cast v4, Lzaw;

    .line 106
    .line 107
    iget v5, v4, Lzaw;->b:I

    .line 108
    .line 109
    or-int/2addr v5, v6

    .line 110
    iput v5, v4, Lzaw;->b:I

    .line 111
    .line 112
    const/4 v5, 0x3

    .line 113
    iput v5, v4, Lzaw;->d:I

    .line 114
    .line 115
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    .line 116
    .line 117
    .line 118
    move-result-object v3

    .line 119
    check-cast v3, Lzaw;

    .line 120
    .line 121
    const-string v4, "concept_prediction_num_predictions"

    .line 122
    .line 123
    invoke-virtual {v1, v4, v3}, Laawz;->bN(Ljava/lang/String;Lzaw;)V

    .line 124
    .line 125
    .line 126
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 127
    .line 128
    .line 129
    move-result-object v3

    .line 130
    invoke-virtual {v3}, Laawz;->O()V

    .line 131
    .line 132
    .line 133
    iget-object v4, v3, Laawz;->b:Laaxe;

    .line 134
    .line 135
    check-cast v4, Lzaw;

    .line 136
    .line 137
    iget v5, v4, Lzaw;->b:I

    .line 138
    .line 139
    or-int/lit8 v5, v5, 0x4

    .line 140
    .line 141
    iput v5, v4, Lzaw;->b:I

    .line 142
    .line 143
    iget v5, p1, Lfyg;->n:F

    .line 144
    .line 145
    iput v5, v4, Lzaw;->e:F

    .line 146
    .line 147
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    .line 148
    .line 149
    .line 150
    move-result-object v3

    .line 151
    check-cast v3, Lzaw;

    .line 152
    .line 153
    const-string v4, "transformer_expression_triggering_threshold"

    .line 154
    .line 155
    invoke-virtual {v1, v4, v3}, Laawz;->bN(Ljava/lang/String;Lzaw;)V

    .line 156
    .line 157
    .line 158
    invoke-virtual {v2}, Laaxe;->n()Laawz;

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
    check-cast v4, Lzaw;

    .line 168
    .line 169
    iget v5, v4, Lzaw;->b:I

    .line 170
    .line 171
    or-int/lit8 v5, v5, 0x4

    .line 172
    .line 173
    iput v5, v4, Lzaw;->b:I

    .line 174
    .line 175
    iget v5, p1, Lfyg;->o:F

    .line 176
    .line 177
    iput v5, v4, Lzaw;->e:F

    .line 178
    .line 179
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    .line 180
    .line 181
    .line 182
    move-result-object v3

    .line 183
    check-cast v3, Lzaw;

    .line 184
    .line 185
    const-string v4, "concept_threshold"

    .line 186
    .line 187
    invoke-virtual {v1, v4, v3}, Laawz;->bN(Ljava/lang/String;Lzaw;)V

    .line 188
    .line 189
    .line 190
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 191
    .line 192
    .line 193
    move-result-object v3

    .line 194
    invoke-virtual {v3}, Laawz;->O()V

    .line 195
    .line 196
    .line 197
    iget-object v4, v3, Laawz;->b:Laaxe;

    .line 198
    .line 199
    check-cast v4, Lzaw;

    .line 200
    .line 201
    iget v5, v4, Lzaw;->b:I

    .line 202
    .line 203
    or-int/lit8 v5, v5, 0x4

    .line 204
    .line 205
    iput v5, v4, Lzaw;->b:I

    .line 206
    .line 207
    iget v5, p1, Lfyg;->p:F

    .line 208
    .line 209
    iput v5, v4, Lzaw;->e:F

    .line 210
    .line 211
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    .line 212
    .line 213
    .line 214
    move-result-object v3

    .line 215
    check-cast v3, Lzaw;

    .line 216
    .line 217
    const-string v4, "tenor_query_threshold"

    .line 218
    .line 219
    invoke-virtual {v1, v4, v3}, Laawz;->bN(Ljava/lang/String;Lzaw;)V

    .line 220
    .line 221
    .line 222
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 223
    .line 224
    .line 225
    move-result-object v3

    .line 226
    invoke-virtual {v3}, Laawz;->O()V

    .line 227
    .line 228
    .line 229
    iget-object v4, v3, Laawz;->b:Laaxe;

    .line 230
    .line 231
    check-cast v4, Lzaw;

    .line 232
    .line 233
    iget v5, p1, Lfyg;->q:F

    .line 234
    .line 235
    iget v7, v4, Lzaw;->b:I

    .line 236
    .line 237
    or-int/lit8 v7, v7, 0x4

    .line 238
    .line 239
    iput v7, v4, Lzaw;->b:I

    .line 240
    .line 241
    iput v5, v4, Lzaw;->e:F

    .line 242
    .line 243
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    .line 244
    .line 245
    .line 246
    move-result-object v3

    .line 247
    check-cast v3, Lzaw;

    .line 248
    .line 249
    const-string v4, "dynamic_art_threshold"

    .line 250
    .line 251
    invoke-virtual {v1, v4, v3}, Laawz;->bN(Ljava/lang/String;Lzaw;)V

    .line 252
    .line 253
    .line 254
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 255
    .line 256
    .line 257
    move-result-object v3

    .line 258
    iget v4, p1, Lfyg;->r:F

    .line 259
    .line 260
    invoke-virtual {v3}, Laawz;->O()V

    .line 261
    .line 262
    .line 263
    iget-object v5, v3, Laawz;->b:Laaxe;

    .line 264
    .line 265
    check-cast v5, Lzaw;

    .line 266
    .line 267
    iget v7, v5, Lzaw;->b:I

    .line 268
    .line 269
    or-int/lit8 v7, v7, 0x4

    .line 270
    .line 271
    iput v7, v5, Lzaw;->b:I

    .line 272
    .line 273
    iput v4, v5, Lzaw;->e:F

    .line 274
    .line 275
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    .line 276
    .line 277
    .line 278
    move-result-object v3

    .line 279
    check-cast v3, Lzaw;

    .line 280
    .line 281
    const-string v4, "semantic_emoji_threshold"

    .line 282
    .line 283
    invoke-virtual {v1, v4, v3}, Laawz;->bN(Ljava/lang/String;Lzaw;)V

    .line 284
    .line 285
    .line 286
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 287
    .line 288
    .line 289
    move-result-object v3

    .line 290
    iget v4, p1, Lfyg;->s:F

    .line 291
    .line 292
    invoke-virtual {v3}, Laawz;->O()V

    .line 293
    .line 294
    .line 295
    iget-object v5, v3, Laawz;->b:Laaxe;

    .line 296
    .line 297
    check-cast v5, Lzaw;

    .line 298
    .line 299
    iget v7, v5, Lzaw;->b:I

    .line 300
    .line 301
    or-int/lit8 v7, v7, 0x4

    .line 302
    .line 303
    iput v7, v5, Lzaw;->b:I

    .line 304
    .line 305
    iput v4, v5, Lzaw;->e:F

    .line 306
    .line 307
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    .line 308
    .line 309
    .line 310
    move-result-object v3

    .line 311
    check-cast v3, Lzaw;

    .line 312
    .line 313
    const-string v4, "semantic_emoji_for_search_threshold"

    .line 314
    .line 315
    invoke-virtual {v1, v4, v3}, Laawz;->bN(Ljava/lang/String;Lzaw;)V

    .line 316
    .line 317
    .line 318
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 319
    .line 320
    .line 321
    move-result-object v3

    .line 322
    iget v4, p1, Lfyg;->t:F

    .line 323
    .line 324
    invoke-virtual {v3}, Laawz;->O()V

    .line 325
    .line 326
    .line 327
    iget-object v5, v3, Laawz;->b:Laaxe;

    .line 328
    .line 329
    check-cast v5, Lzaw;

    .line 330
    .line 331
    iget v7, v5, Lzaw;->b:I

    .line 332
    .line 333
    or-int/lit8 v7, v7, 0x4

    .line 334
    .line 335
    iput v7, v5, Lzaw;->b:I

    .line 336
    .line 337
    iput v4, v5, Lzaw;->e:F

    .line 338
    .line 339
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    .line 340
    .line 341
    .line 342
    move-result-object v3

    .line 343
    check-cast v3, Lzaw;

    .line 344
    .line 345
    const-string v4, "contextual_emoji_kitchen_threshold"

    .line 346
    .line 347
    invoke-virtual {v1, v4, v3}, Laawz;->bN(Ljava/lang/String;Lzaw;)V

    .line 348
    .line 349
    .line 350
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 351
    .line 352
    .line 353
    move-result-object v3

    .line 354
    iget-object v4, p0, Lfye;->e:Landroid/content/Context;

    .line 355
    .line 356
    sget v5, Lslw;->a:I

    .line 357
    .line 358
    invoke-static {v4}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/content/Context;)Z

    .line 359
    .line 360
    .line 361
    move-result v5

    .line 362
    if-eqz v5, :cond_0

    .line 363
    .line 364
    move-object v5, v4

    .line 365
    goto :goto_0

    .line 366
    :cond_0
    invoke-static {v4}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/content/Context;)Landroid/content/Context;

    .line 367
    .line 368
    .line 369
    move-result-object v5

    .line 370
    :goto_0
    if-nez v5, :cond_1

    .line 371
    .line 372
    move-object v5, v4

    .line 373
    :cond_1
    invoke-virtual {v5}, Landroid/content/Context;->getFilesDir()Ljava/io/File;

    .line 374
    .line 375
    .line 376
    move-result-object v5

    .line 377
    invoke-static {v5}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 378
    .line 379
    .line 380
    move-result-object v5

    .line 381
    sget-object v7, Ljava/io/File;->separator:Ljava/lang/String;

    .line 382
    .line 383
    new-instance v8, Ljava/lang/StringBuilder;

    .line 384
    .line 385
    invoke-direct {v8}, Ljava/lang/StringBuilder;-><init>()V

    .line 386
    .line 387
    .line 388
    invoke-virtual {v8, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 389
    .line 390
    .line 391
    invoke-virtual {v8, v7}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 392
    .line 393
    .line 394
    const-string v5, "expression_user_perference"

    .line 395
    .line 396
    invoke-virtual {v8, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 397
    .line 398
    .line 399
    invoke-virtual {v8}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 400
    .line 401
    .line 402
    move-result-object v5

    .line 403
    invoke-virtual {v3, v5}, Laawz;->bM(Ljava/lang/String;)V

    .line 404
    .line 405
    .line 406
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    .line 407
    .line 408
    .line 409
    move-result-object v3

    .line 410
    check-cast v3, Lzaw;

    .line 411
    .line 412
    const-string v5, "user_perference_file"

    .line 413
    .line 414
    invoke-virtual {v1, v5, v3}, Laawz;->bN(Ljava/lang/String;Lzaw;)V

    .line 415
    .line 416
    .line 417
    invoke-interface {p2}, Ljava/util/Set;->isEmpty()Z

    .line 418
    .line 419
    .line 420
    move-result v3

    .line 421
    if-nez v3, :cond_2

    .line 422
    .line 423
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 424
    .line 425
    .line 426
    move-result-object v2

    .line 427
    invoke-virtual {v2, p2}, Laawz;->bL(Ljava/lang/Iterable;)V

    .line 428
    .line 429
    .line 430
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    .line 431
    .line 432
    .line 433
    move-result-object p2

    .line 434
    check-cast p2, Lzaw;

    .line 435
    .line 436
    const-string v2, "renderable_emojis"

    .line 437
    .line 438
    invoke-virtual {v1, v2, p2}, Laawz;->bN(Ljava/lang/String;Lzaw;)V

    .line 439
    .line 440
    .line 441
    :cond_2
    iget-object p2, p1, Lfyg;->c:Ljava/lang/String;

    .line 442
    .line 443
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 444
    .line 445
    .line 446
    move-result-object v1

    .line 447
    check-cast v1, Lzax;

    .line 448
    .line 449
    invoke-virtual {v0}, Laawz;->O()V

    .line 450
    .line 451
    .line 452
    iget-object v2, v0, Laawz;->b:Laaxe;

    .line 453
    .line 454
    check-cast v2, Lzat;

    .line 455
    .line 456
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 457
    .line 458
    .line 459
    iput-object v1, v2, Lzat;->e:Lzax;

    .line 460
    .line 461
    iget v1, v2, Lzat;->b:I

    .line 462
    .line 463
    or-int/2addr v1, v6

    .line 464
    iput v1, v2, Lzat;->b:I

    .line 465
    .line 466
    iget-object v1, p0, Lfye;->d:Ljava/util/List;

    .line 467
    .line 468
    invoke-static {v4, v1}, Lfye;->c(Landroid/content/Context;Ljava/util/List;)Lzau;

    .line 469
    .line 470
    .line 471
    move-result-object v1

    .line 472
    invoke-virtual {v0}, Laawz;->O()V

    .line 473
    .line 474
    .line 475
    iget-object v2, v0, Laawz;->b:Laaxe;

    .line 476
    .line 477
    check-cast v2, Lzat;

    .line 478
    .line 479
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 480
    .line 481
    .line 482
    iput-object v1, v2, Lzat;->f:Lzau;

    .line 483
    .line 484
    iget v1, v2, Lzat;->b:I

    .line 485
    .line 486
    or-int/lit8 v1, v1, 0x4

    .line 487
    .line 488
    iput v1, v2, Lzat;->b:I

    .line 489
    .line 490
    sget-object v1, Lziq;->a:Lziq;

    .line 491
    .line 492
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 493
    .line 494
    .line 495
    move-result-object v2

    .line 496
    invoke-virtual {v2}, Laawz;->O()V

    .line 497
    .line 498
    .line 499
    iget-object v3, v2, Laawz;->b:Laaxe;

    .line 500
    .line 501
    check-cast v3, Lziq;

    .line 502
    .line 503
    invoke-static {p2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 504
    .line 505
    .line 506
    iget v4, v3, Lziq;->b:I

    .line 507
    .line 508
    or-int/lit8 v4, v4, 0x1

    .line 509
    .line 510
    iput v4, v3, Lziq;->b:I

    .line 511
    .line 512
    iput-object p2, v3, Lziq;->c:Ljava/lang/String;

    .line 513
    .line 514
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    .line 515
    .line 516
    .line 517
    move-result-object p2

    .line 518
    check-cast p2, Lziq;

    .line 519
    .line 520
    invoke-virtual {v0, p2}, Laawz;->bK(Lziq;)V

    .line 521
    .line 522
    .line 523
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 524
    .line 525
    .line 526
    move-result-object p2

    .line 527
    iget-object v2, p1, Lfyg;->b:Ljava/lang/String;

    .line 528
    .line 529
    invoke-virtual {p2}, Laawz;->O()V

    .line 530
    .line 531
    .line 532
    iget-object v3, p2, Laawz;->b:Laaxe;

    .line 533
    .line 534
    check-cast v3, Lziq;

    .line 535
    .line 536
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 537
    .line 538
    .line 539
    iget v4, v3, Lziq;->b:I

    .line 540
    .line 541
    or-int/lit8 v4, v4, 0x1

    .line 542
    .line 543
    iput v4, v3, Lziq;->b:I

    .line 544
    .line 545
    iput-object v2, v3, Lziq;->c:Ljava/lang/String;

    .line 546
    .line 547
    invoke-virtual {p2}, Laawz;->J()Laaxe;

    .line 548
    .line 549
    .line 550
    move-result-object p2

    .line 551
    check-cast p2, Lziq;

    .line 552
    .line 553
    invoke-virtual {v0, p2}, Laawz;->bK(Lziq;)V

    .line 554
    .line 555
    .line 556
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 557
    .line 558
    .line 559
    move-result-object p2

    .line 560
    iget-object v2, p1, Lfyg;->d:Ljava/lang/String;

    .line 561
    .line 562
    invoke-virtual {p2}, Laawz;->O()V

    .line 563
    .line 564
    .line 565
    iget-object v3, p2, Laawz;->b:Laaxe;

    .line 566
    .line 567
    check-cast v3, Lziq;

    .line 568
    .line 569
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 570
    .line 571
    .line 572
    iget v4, v3, Lziq;->b:I

    .line 573
    .line 574
    or-int/lit8 v4, v4, 0x1

    .line 575
    .line 576
    iput v4, v3, Lziq;->b:I

    .line 577
    .line 578
    iput-object v2, v3, Lziq;->c:Ljava/lang/String;

    .line 579
    .line 580
    invoke-virtual {p2}, Laawz;->J()Laaxe;

    .line 581
    .line 582
    .line 583
    move-result-object p2

    .line 584
    check-cast p2, Lziq;

    .line 585
    .line 586
    invoke-virtual {v0, p2}, Laawz;->bK(Lziq;)V

    .line 587
    .line 588
    .line 589
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 590
    .line 591
    .line 592
    move-result-object p2

    .line 593
    iget-object v2, p1, Lfyg;->e:Ljava/lang/String;

    .line 594
    .line 595
    invoke-virtual {p2}, Laawz;->O()V

    .line 596
    .line 597
    .line 598
    iget-object v3, p2, Laawz;->b:Laaxe;

    .line 599
    .line 600
    check-cast v3, Lziq;

    .line 601
    .line 602
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 603
    .line 604
    .line 605
    iget v4, v3, Lziq;->b:I

    .line 606
    .line 607
    or-int/lit8 v4, v4, 0x1

    .line 608
    .line 609
    iput v4, v3, Lziq;->b:I

    .line 610
    .line 611
    iput-object v2, v3, Lziq;->c:Ljava/lang/String;

    .line 612
    .line 613
    invoke-virtual {p2}, Laawz;->J()Laaxe;

    .line 614
    .line 615
    .line 616
    move-result-object p2

    .line 617
    check-cast p2, Lziq;

    .line 618
    .line 619
    invoke-virtual {v0, p2}, Laawz;->bK(Lziq;)V

    .line 620
    .line 621
    .line 622
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 623
    .line 624
    .line 625
    move-result-object p2

    .line 626
    iget-object v2, p1, Lfyg;->f:Ljava/lang/String;

    .line 627
    .line 628
    invoke-virtual {p2}, Laawz;->O()V

    .line 629
    .line 630
    .line 631
    iget-object v3, p2, Laawz;->b:Laaxe;

    .line 632
    .line 633
    check-cast v3, Lziq;

    .line 634
    .line 635
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 636
    .line 637
    .line 638
    iget v4, v3, Lziq;->b:I

    .line 639
    .line 640
    or-int/lit8 v4, v4, 0x1

    .line 641
    .line 642
    iput v4, v3, Lziq;->b:I

    .line 643
    .line 644
    iput-object v2, v3, Lziq;->c:Ljava/lang/String;

    .line 645
    .line 646
    invoke-virtual {p2}, Laawz;->J()Laaxe;

    .line 647
    .line 648
    .line 649
    move-result-object p2

    .line 650
    check-cast p2, Lziq;

    .line 651
    .line 652
    invoke-virtual {v0, p2}, Laawz;->bK(Lziq;)V

    .line 653
    .line 654
    .line 655
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 656
    .line 657
    .line 658
    move-result-object p2

    .line 659
    iget-object v2, p1, Lfyg;->g:Ljava/lang/String;

    .line 660
    .line 661
    invoke-virtual {p2}, Laawz;->O()V

    .line 662
    .line 663
    .line 664
    iget-object v3, p2, Laawz;->b:Laaxe;

    .line 665
    .line 666
    check-cast v3, Lziq;

    .line 667
    .line 668
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 669
    .line 670
    .line 671
    iget v4, v3, Lziq;->b:I

    .line 672
    .line 673
    or-int/lit8 v4, v4, 0x1

    .line 674
    .line 675
    iput v4, v3, Lziq;->b:I

    .line 676
    .line 677
    iput-object v2, v3, Lziq;->c:Ljava/lang/String;

    .line 678
    .line 679
    invoke-virtual {p2}, Laawz;->J()Laaxe;

    .line 680
    .line 681
    .line 682
    move-result-object p2

    .line 683
    check-cast p2, Lziq;

    .line 684
    .line 685
    invoke-virtual {v0, p2}, Laawz;->bK(Lziq;)V

    .line 686
    .line 687
    .line 688
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 689
    .line 690
    .line 691
    move-result-object p2

    .line 692
    iget-object v2, p1, Lfyg;->h:Ljava/lang/String;

    .line 693
    .line 694
    invoke-virtual {p2}, Laawz;->O()V

    .line 695
    .line 696
    .line 697
    iget-object v3, p2, Laawz;->b:Laaxe;

    .line 698
    .line 699
    check-cast v3, Lziq;

    .line 700
    .line 701
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 702
    .line 703
    .line 704
    iget v4, v3, Lziq;->b:I

    .line 705
    .line 706
    or-int/lit8 v4, v4, 0x1

    .line 707
    .line 708
    iput v4, v3, Lziq;->b:I

    .line 709
    .line 710
    iput-object v2, v3, Lziq;->c:Ljava/lang/String;

    .line 711
    .line 712
    invoke-virtual {p2}, Laawz;->J()Laaxe;

    .line 713
    .line 714
    .line 715
    move-result-object p2

    .line 716
    check-cast p2, Lziq;

    .line 717
    .line 718
    invoke-virtual {v0, p2}, Laawz;->bK(Lziq;)V

    .line 719
    .line 720
    .line 721
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 722
    .line 723
    .line 724
    move-result-object p2

    .line 725
    iget-object v2, p1, Lfyg;->i:Ljava/lang/String;

    .line 726
    .line 727
    invoke-virtual {p2}, Laawz;->O()V

    .line 728
    .line 729
    .line 730
    iget-object v3, p2, Laawz;->b:Laaxe;

    .line 731
    .line 732
    check-cast v3, Lziq;

    .line 733
    .line 734
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 735
    .line 736
    .line 737
    iget v4, v3, Lziq;->b:I

    .line 738
    .line 739
    or-int/lit8 v4, v4, 0x1

    .line 740
    .line 741
    iput v4, v3, Lziq;->b:I

    .line 742
    .line 743
    iput-object v2, v3, Lziq;->c:Ljava/lang/String;

    .line 744
    .line 745
    invoke-virtual {p2}, Laawz;->J()Laaxe;

    .line 746
    .line 747
    .line 748
    move-result-object p2

    .line 749
    check-cast p2, Lziq;

    .line 750
    .line 751
    invoke-virtual {v0, p2}, Laawz;->bK(Lziq;)V

    .line 752
    .line 753
    .line 754
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 755
    .line 756
    .line 757
    move-result-object p2

    .line 758
    iget-object v2, p1, Lfyg;->j:Ljava/lang/String;

    .line 759
    .line 760
    invoke-virtual {p2}, Laawz;->O()V

    .line 761
    .line 762
    .line 763
    iget-object v3, p2, Laawz;->b:Laaxe;

    .line 764
    .line 765
    check-cast v3, Lziq;

    .line 766
    .line 767
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 768
    .line 769
    .line 770
    iget v4, v3, Lziq;->b:I

    .line 771
    .line 772
    or-int/lit8 v4, v4, 0x1

    .line 773
    .line 774
    iput v4, v3, Lziq;->b:I

    .line 775
    .line 776
    iput-object v2, v3, Lziq;->c:Ljava/lang/String;

    .line 777
    .line 778
    invoke-virtual {p2}, Laawz;->J()Laaxe;

    .line 779
    .line 780
    .line 781
    move-result-object p2

    .line 782
    check-cast p2, Lziq;

    .line 783
    .line 784
    invoke-virtual {v0, p2}, Laawz;->bK(Lziq;)V

    .line 785
    .line 786
    .line 787
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 788
    .line 789
    .line 790
    move-result-object p2

    .line 791
    iget-object v2, p1, Lfyg;->k:Ljava/lang/String;

    .line 792
    .line 793
    invoke-virtual {p2}, Laawz;->O()V

    .line 794
    .line 795
    .line 796
    iget-object v3, p2, Laawz;->b:Laaxe;

    .line 797
    .line 798
    check-cast v3, Lziq;

    .line 799
    .line 800
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 801
    .line 802
    .line 803
    iget v4, v3, Lziq;->b:I

    .line 804
    .line 805
    or-int/lit8 v4, v4, 0x1

    .line 806
    .line 807
    iput v4, v3, Lziq;->b:I

    .line 808
    .line 809
    iput-object v2, v3, Lziq;->c:Ljava/lang/String;

    .line 810
    .line 811
    invoke-virtual {p2}, Laawz;->J()Laaxe;

    .line 812
    .line 813
    .line 814
    move-result-object p2

    .line 815
    check-cast p2, Lziq;

    .line 816
    .line 817
    invoke-virtual {v0, p2}, Laawz;->bK(Lziq;)V

    .line 818
    .line 819
    .line 820
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 821
    .line 822
    .line 823
    move-result-object p2

    .line 824
    iget-object v2, p1, Lfyg;->l:Ljava/lang/String;

    .line 825
    .line 826
    invoke-virtual {p2}, Laawz;->O()V

    .line 827
    .line 828
    .line 829
    iget-object v3, p2, Laawz;->b:Laaxe;

    .line 830
    .line 831
    check-cast v3, Lziq;

    .line 832
    .line 833
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 834
    .line 835
    .line 836
    iget v4, v3, Lziq;->b:I

    .line 837
    .line 838
    or-int/lit8 v4, v4, 0x1

    .line 839
    .line 840
    iput v4, v3, Lziq;->b:I

    .line 841
    .line 842
    iput-object v2, v3, Lziq;->c:Ljava/lang/String;

    .line 843
    .line 844
    invoke-virtual {p2}, Laawz;->J()Laaxe;

    .line 845
    .line 846
    .line 847
    move-result-object p2

    .line 848
    check-cast p2, Lziq;

    .line 849
    .line 850
    invoke-virtual {v0, p2}, Laawz;->bK(Lziq;)V

    .line 851
    .line 852
    .line 853
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 854
    .line 855
    .line 856
    move-result-object p2

    .line 857
    iget-object p1, p1, Lfyg;->m:Ljava/lang/String;

    .line 858
    .line 859
    invoke-virtual {p2}, Laawz;->O()V

    .line 860
    .line 861
    .line 862
    iget-object v1, p2, Laawz;->b:Laaxe;

    .line 863
    .line 864
    check-cast v1, Lziq;

    .line 865
    .line 866
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 867
    .line 868
    .line 869
    iget v2, v1, Lziq;->b:I

    .line 870
    .line 871
    or-int/lit8 v2, v2, 0x1

    .line 872
    .line 873
    iput v2, v1, Lziq;->b:I

    .line 874
    .line 875
    iput-object p1, v1, Lziq;->c:Ljava/lang/String;

    .line 876
    .line 877
    invoke-virtual {p2}, Laawz;->J()Laaxe;

    .line 878
    .line 879
    .line 880
    move-result-object p1

    .line 881
    check-cast p1, Lziq;

    .line 882
    .line 883
    invoke-virtual {v0, p1}, Laawz;->bK(Lziq;)V

    .line 884
    .line 885
    .line 886
    iget-object p0, p0, Lfye;->b:Lfxf;

    .line 887
    .line 888
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 889
    .line 890
    .line 891
    move-result-object p1

    .line 892
    check-cast p1, Lzat;

    .line 893
    .line 894
    invoke-interface {p0, p1}, Lfxf;->a(Lzat;)Lycb;

    .line 895
    .line 896
    .line 897
    move-result-object p0

    .line 898
    return-object p0
.end method
