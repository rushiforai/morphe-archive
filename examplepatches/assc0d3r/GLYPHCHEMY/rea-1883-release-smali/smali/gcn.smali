.class public final Lgcn;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final synthetic a:I

.field private static final b:Lxhg;


# direct methods
.method static constructor <clinit>()V
    .locals 3

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/delight5/InputContextUtils"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lgcn;->b:Lxhg;

    .line 8
    .line 9
    new-instance v0, Lxad;

    .line 10
    .line 11
    const/4 v1, 0x7

    .line 12
    const/4 v2, 0x1

    .line 13
    invoke-direct {v0, v1, v2}, Lxad;-><init>(IZ)V

    .line 14
    .line 15
    .line 16
    sget-object v1, Lzdp;->d:Lzdp;

    .line 17
    .line 18
    invoke-virtual {v0, v1}, Lxad;->h(Ljava/lang/Object;)V

    .line 19
    .line 20
    .line 21
    sget-object v1, Lzdp;->e:Lzdp;

    .line 22
    .line 23
    invoke-virtual {v0, v1}, Lxad;->h(Ljava/lang/Object;)V

    .line 24
    .line 25
    .line 26
    sget-object v1, Lzdp;->g:Lzdp;

    .line 27
    .line 28
    invoke-virtual {v0, v1}, Lxad;->h(Ljava/lang/Object;)V

    .line 29
    .line 30
    .line 31
    sget-object v1, Lzdp;->f:Lzdp;

    .line 32
    .line 33
    invoke-virtual {v0, v1}, Lxad;->h(Ljava/lang/Object;)V

    .line 34
    .line 35
    .line 36
    sget-object v1, Lzdp;->c:Lzdp;

    .line 37
    .line 38
    invoke-virtual {v0, v1}, Lxad;->h(Ljava/lang/Object;)V

    .line 39
    .line 40
    .line 41
    sget-object v1, Lzdp;->b:Lzdp;

    .line 42
    .line 43
    invoke-virtual {v0, v1}, Lxad;->h(Ljava/lang/Object;)V

    .line 44
    .line 45
    .line 46
    sget-object v1, Lzdp;->j:Lzdp;

    .line 47
    .line 48
    invoke-virtual {v0, v1}, Lxad;->h(Ljava/lang/Object;)V

    .line 49
    .line 50
    .line 51
    invoke-virtual {v0}, Lxad;->g()Lxaf;

    .line 52
    .line 53
    .line 54
    return-void
.end method

.method public static a(Lzdz;Lzdz;)Lzdz;
    .locals 9

    .line 1
    if-eqz p0, :cond_13

    .line 2
    .line 3
    iget v0, p0, Lzdz;->b:I

    .line 4
    .line 5
    and-int/lit8 v0, v0, 0x2

    .line 6
    .line 7
    if-eqz v0, :cond_13

    .line 8
    .line 9
    iget v0, p1, Lzdz;->b:I

    .line 10
    .line 11
    and-int/lit8 v0, v0, 0x2

    .line 12
    .line 13
    if-eqz v0, :cond_14

    .line 14
    .line 15
    iget-object v0, p0, Lzdz;->g:Ljava/lang/String;

    .line 16
    .line 17
    iget-object v1, p0, Lzdz;->h:Ljava/lang/String;

    .line 18
    .line 19
    new-instance v2, Ljava/lang/StringBuilder;

    .line 20
    .line 21
    iget-object v3, p1, Lzdz;->d:Lzgx;

    .line 22
    .line 23
    if-nez v3, :cond_0

    .line 24
    .line 25
    sget-object v3, Lzgx;->a:Lzgx;

    .line 26
    .line 27
    :cond_0
    iget-object v3, v3, Lzgx;->c:Ljava/lang/String;

    .line 28
    .line 29
    iget-object v4, p0, Lzdz;->d:Lzgx;

    .line 30
    .line 31
    if-nez v4, :cond_1

    .line 32
    .line 33
    sget-object v4, Lzgx;->a:Lzgx;

    .line 34
    .line 35
    :cond_1
    iget-object v4, v4, Lzgx;->e:Ljava/lang/String;

    .line 36
    .line 37
    invoke-static {v3, v4}, Lgcn;->c(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 38
    .line 39
    .line 40
    move-result-object v3

    .line 41
    iget-object v4, p0, Lzdz;->d:Lzgx;

    .line 42
    .line 43
    if-nez v4, :cond_2

    .line 44
    .line 45
    sget-object v4, Lzgx;->a:Lzgx;

    .line 46
    .line 47
    :cond_2
    invoke-static {v3}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 48
    .line 49
    .line 50
    move-result-object v3

    .line 51
    iget-object v4, v4, Lzgx;->c:Ljava/lang/String;

    .line 52
    .line 53
    invoke-static {v4}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 54
    .line 55
    .line 56
    move-result-object v4

    .line 57
    invoke-virtual {v3, v4}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 58
    .line 59
    .line 60
    move-result-object v3

    .line 61
    invoke-direct {v2, v3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 62
    .line 63
    .line 64
    new-instance v3, Ljava/lang/StringBuilder;

    .line 65
    .line 66
    iget-object v4, p0, Lzdz;->d:Lzgx;

    .line 67
    .line 68
    if-nez v4, :cond_3

    .line 69
    .line 70
    sget-object v5, Lzgx;->a:Lzgx;

    .line 71
    .line 72
    goto :goto_0

    .line 73
    :cond_3
    move-object v5, v4

    .line 74
    :goto_0
    iget-object v5, v5, Lzgx;->d:Ljava/lang/String;

    .line 75
    .line 76
    iget-object v6, p1, Lzdz;->d:Lzgx;

    .line 77
    .line 78
    if-nez v6, :cond_4

    .line 79
    .line 80
    sget-object v6, Lzgx;->a:Lzgx;

    .line 81
    .line 82
    :cond_4
    iget-object v6, v6, Lzgx;->d:Ljava/lang/String;

    .line 83
    .line 84
    if-nez v4, :cond_5

    .line 85
    .line 86
    sget-object v4, Lzgx;->a:Lzgx;

    .line 87
    .line 88
    :cond_5
    iget-object v4, v4, Lzgx;->g:Ljava/lang/String;

    .line 89
    .line 90
    invoke-static {v6, v4}, Lgcn;->b(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 91
    .line 92
    .line 93
    move-result-object v4

    .line 94
    invoke-static {v5}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 95
    .line 96
    .line 97
    move-result-object v5

    .line 98
    invoke-static {v4}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 99
    .line 100
    .line 101
    move-result-object v4

    .line 102
    invoke-virtual {v5, v4}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 103
    .line 104
    .line 105
    move-result-object v4

    .line 106
    invoke-direct {v3, v4}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 107
    .line 108
    .line 109
    new-instance v4, Ljava/lang/StringBuilder;

    .line 110
    .line 111
    iget-object v5, p0, Lzdz;->d:Lzgx;

    .line 112
    .line 113
    if-nez v5, :cond_6

    .line 114
    .line 115
    sget-object v5, Lzgx;->a:Lzgx;

    .line 116
    .line 117
    :cond_6
    iget-object v5, v5, Lzgx;->e:Ljava/lang/String;

    .line 118
    .line 119
    iget-object v6, p1, Lzdz;->d:Lzgx;

    .line 120
    .line 121
    if-nez v6, :cond_7

    .line 122
    .line 123
    sget-object v6, Lzgx;->a:Lzgx;

    .line 124
    .line 125
    :cond_7
    iget-object v6, v6, Lzgx;->c:Ljava/lang/String;

    .line 126
    .line 127
    invoke-static {v5, v6}, Lgcn;->c(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 128
    .line 129
    .line 130
    move-result-object v5

    .line 131
    iget-object v6, p1, Lzdz;->d:Lzgx;

    .line 132
    .line 133
    if-nez v6, :cond_8

    .line 134
    .line 135
    sget-object v6, Lzgx;->a:Lzgx;

    .line 136
    .line 137
    :cond_8
    invoke-static {v5}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 138
    .line 139
    .line 140
    move-result-object v5

    .line 141
    iget-object v6, v6, Lzgx;->e:Ljava/lang/String;

    .line 142
    .line 143
    invoke-static {v6}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 144
    .line 145
    .line 146
    move-result-object v6

    .line 147
    invoke-virtual {v5, v6}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 148
    .line 149
    .line 150
    move-result-object v5

    .line 151
    invoke-direct {v4, v5}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 152
    .line 153
    .line 154
    new-instance v5, Ljava/lang/StringBuilder;

    .line 155
    .line 156
    iget-object v6, p1, Lzdz;->d:Lzgx;

    .line 157
    .line 158
    if-nez v6, :cond_9

    .line 159
    .line 160
    sget-object v7, Lzgx;->a:Lzgx;

    .line 161
    .line 162
    goto :goto_1

    .line 163
    :cond_9
    move-object v7, v6

    .line 164
    :goto_1
    iget-object v7, v7, Lzgx;->g:Ljava/lang/String;

    .line 165
    .line 166
    iget-object p0, p0, Lzdz;->d:Lzgx;

    .line 167
    .line 168
    if-nez p0, :cond_a

    .line 169
    .line 170
    sget-object p0, Lzgx;->a:Lzgx;

    .line 171
    .line 172
    :cond_a
    iget-object p0, p0, Lzgx;->g:Ljava/lang/String;

    .line 173
    .line 174
    if-nez v6, :cond_b

    .line 175
    .line 176
    sget-object v6, Lzgx;->a:Lzgx;

    .line 177
    .line 178
    :cond_b
    iget-object v6, v6, Lzgx;->d:Ljava/lang/String;

    .line 179
    .line 180
    invoke-static {p0, v6}, Lgcn;->b(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 181
    .line 182
    .line 183
    move-result-object p0

    .line 184
    invoke-static {v7}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 185
    .line 186
    .line 187
    move-result-object v6

    .line 188
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 189
    .line 190
    .line 191
    move-result-object p0

    .line 192
    invoke-virtual {v6, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 193
    .line 194
    .line 195
    move-result-object p0

    .line 196
    invoke-direct {v5, p0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 197
    .line 198
    .line 199
    const/4 p0, 0x0

    .line 200
    move v6, p0

    .line 201
    :goto_2
    invoke-virtual {v2}, Ljava/lang/StringBuilder;->length()I

    .line 202
    .line 203
    .line 204
    move-result v7

    .line 205
    if-ge v6, v7, :cond_c

    .line 206
    .line 207
    invoke-virtual {v4}, Ljava/lang/StringBuilder;->length()I

    .line 208
    .line 209
    .line 210
    move-result v7

    .line 211
    if-ge v6, v7, :cond_c

    .line 212
    .line 213
    invoke-virtual {v2, v6}, Ljava/lang/StringBuilder;->charAt(I)C

    .line 214
    .line 215
    .line 216
    move-result v7

    .line 217
    invoke-virtual {v4, v6}, Ljava/lang/StringBuilder;->charAt(I)C

    .line 218
    .line 219
    .line 220
    move-result v8

    .line 221
    if-ne v7, v8, :cond_c

    .line 222
    .line 223
    add-int/lit8 v6, v6, 0x1

    .line 224
    .line 225
    goto :goto_2

    .line 226
    :cond_c
    if-lez v6, :cond_d

    .line 227
    .line 228
    invoke-virtual {v2, p0, v6}, Ljava/lang/StringBuilder;->delete(II)Ljava/lang/StringBuilder;

    .line 229
    .line 230
    .line 231
    invoke-virtual {v4, p0, v6}, Ljava/lang/StringBuilder;->delete(II)Ljava/lang/StringBuilder;

    .line 232
    .line 233
    .line 234
    :cond_d
    invoke-virtual {v3}, Ljava/lang/StringBuilder;->length()I

    .line 235
    .line 236
    .line 237
    move-result p0

    .line 238
    add-int/lit8 p0, p0, -0x1

    .line 239
    .line 240
    invoke-virtual {v5}, Ljava/lang/StringBuilder;->length()I

    .line 241
    .line 242
    .line 243
    move-result v6

    .line 244
    add-int/lit8 v6, v6, -0x1

    .line 245
    .line 246
    :goto_3
    if-ltz p0, :cond_e

    .line 247
    .line 248
    if-ltz v6, :cond_e

    .line 249
    .line 250
    invoke-virtual {v3, p0}, Ljava/lang/StringBuilder;->charAt(I)C

    .line 251
    .line 252
    .line 253
    move-result v7

    .line 254
    invoke-virtual {v5, v6}, Ljava/lang/StringBuilder;->charAt(I)C

    .line 255
    .line 256
    .line 257
    move-result v8

    .line 258
    if-ne v7, v8, :cond_e

    .line 259
    .line 260
    add-int/lit8 p0, p0, -0x1

    .line 261
    .line 262
    add-int/lit8 v6, v6, -0x1

    .line 263
    .line 264
    goto :goto_3

    .line 265
    :cond_e
    invoke-virtual {v3}, Ljava/lang/StringBuilder;->length()I

    .line 266
    .line 267
    .line 268
    move-result v7

    .line 269
    add-int/lit8 v7, v7, -0x1

    .line 270
    .line 271
    if-ge p0, v7, :cond_f

    .line 272
    .line 273
    invoke-virtual {v5}, Ljava/lang/StringBuilder;->length()I

    .line 274
    .line 275
    .line 276
    move-result v7

    .line 277
    add-int/lit8 v7, v7, -0x1

    .line 278
    .line 279
    if-ge v6, v7, :cond_f

    .line 280
    .line 281
    add-int/lit8 p0, p0, 0x1

    .line 282
    .line 283
    invoke-virtual {v3}, Ljava/lang/StringBuilder;->length()I

    .line 284
    .line 285
    .line 286
    move-result v7

    .line 287
    invoke-virtual {v3, p0, v7}, Ljava/lang/StringBuilder;->delete(II)Ljava/lang/StringBuilder;

    .line 288
    .line 289
    .line 290
    add-int/lit8 v6, v6, 0x1

    .line 291
    .line 292
    invoke-virtual {v5}, Ljava/lang/StringBuilder;->length()I

    .line 293
    .line 294
    .line 295
    move-result p0

    .line 296
    invoke-virtual {v5, v6, p0}, Ljava/lang/StringBuilder;->delete(II)Ljava/lang/StringBuilder;

    .line 297
    .line 298
    .line 299
    :cond_f
    sget-object p0, Lzdz;->a:Lzdz;

    .line 300
    .line 301
    invoke-virtual {p0, p1}, Laaxe;->o(Laaxe;)Laawz;

    .line 302
    .line 303
    .line 304
    move-result-object p0

    .line 305
    invoke-virtual {p0}, Laawz;->O()V

    .line 306
    .line 307
    .line 308
    iget-object v6, p0, Laawz;->b:Laaxe;

    .line 309
    .line 310
    check-cast v6, Lzdz;

    .line 311
    .line 312
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 313
    .line 314
    .line 315
    iget v7, v6, Lzdz;->b:I

    .line 316
    .line 317
    or-int/lit8 v7, v7, 0x10

    .line 318
    .line 319
    iput v7, v6, Lzdz;->b:I

    .line 320
    .line 321
    iput-object v0, v6, Lzdz;->g:Ljava/lang/String;

    .line 322
    .line 323
    invoke-virtual {p0}, Laawz;->O()V

    .line 324
    .line 325
    .line 326
    iget-object v0, p0, Laawz;->b:Laaxe;

    .line 327
    .line 328
    check-cast v0, Lzdz;

    .line 329
    .line 330
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 331
    .line 332
    .line 333
    iget v6, v0, Lzdz;->b:I

    .line 334
    .line 335
    or-int/lit8 v6, v6, 0x20

    .line 336
    .line 337
    iput v6, v0, Lzdz;->b:I

    .line 338
    .line 339
    iput-object v1, v0, Lzdz;->h:Ljava/lang/String;

    .line 340
    .line 341
    iget-object v0, p1, Lzdz;->d:Lzgx;

    .line 342
    .line 343
    if-nez v0, :cond_10

    .line 344
    .line 345
    sget-object v0, Lzgx;->a:Lzgx;

    .line 346
    .line 347
    :cond_10
    sget-object v1, Lzgx;->a:Lzgx;

    .line 348
    .line 349
    invoke-virtual {v1, v0}, Laaxe;->o(Laaxe;)Laawz;

    .line 350
    .line 351
    .line 352
    move-result-object v0

    .line 353
    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 354
    .line 355
    .line 356
    move-result-object v2

    .line 357
    invoke-virtual {v0}, Laawz;->O()V

    .line 358
    .line 359
    .line 360
    iget-object v6, v0, Laawz;->b:Laaxe;

    .line 361
    .line 362
    check-cast v6, Lzgx;

    .line 363
    .line 364
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 365
    .line 366
    .line 367
    iget v7, v6, Lzgx;->b:I

    .line 368
    .line 369
    or-int/lit8 v7, v7, 0x1

    .line 370
    .line 371
    iput v7, v6, Lzgx;->b:I

    .line 372
    .line 373
    iput-object v2, v6, Lzgx;->c:Ljava/lang/String;

    .line 374
    .line 375
    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 376
    .line 377
    .line 378
    move-result-object v2

    .line 379
    invoke-virtual {v0}, Laawz;->O()V

    .line 380
    .line 381
    .line 382
    iget-object v3, v0, Laawz;->b:Laaxe;

    .line 383
    .line 384
    check-cast v3, Lzgx;

    .line 385
    .line 386
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 387
    .line 388
    .line 389
    iget v6, v3, Lzgx;->b:I

    .line 390
    .line 391
    or-int/lit8 v6, v6, 0x2

    .line 392
    .line 393
    iput v6, v3, Lzgx;->b:I

    .line 394
    .line 395
    iput-object v2, v3, Lzgx;->d:Ljava/lang/String;

    .line 396
    .line 397
    invoke-virtual {v4}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 398
    .line 399
    .line 400
    move-result-object v2

    .line 401
    invoke-virtual {v0}, Laawz;->O()V

    .line 402
    .line 403
    .line 404
    iget-object v3, v0, Laawz;->b:Laaxe;

    .line 405
    .line 406
    check-cast v3, Lzgx;

    .line 407
    .line 408
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 409
    .line 410
    .line 411
    iget v4, v3, Lzgx;->b:I

    .line 412
    .line 413
    or-int/lit8 v4, v4, 0x4

    .line 414
    .line 415
    iput v4, v3, Lzgx;->b:I

    .line 416
    .line 417
    iput-object v2, v3, Lzgx;->e:Ljava/lang/String;

    .line 418
    .line 419
    invoke-virtual {v5}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 420
    .line 421
    .line 422
    move-result-object v2

    .line 423
    invoke-virtual {v0}, Laawz;->O()V

    .line 424
    .line 425
    .line 426
    iget-object v3, v0, Laawz;->b:Laaxe;

    .line 427
    .line 428
    check-cast v3, Lzgx;

    .line 429
    .line 430
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 431
    .line 432
    .line 433
    iget v4, v3, Lzgx;->b:I

    .line 434
    .line 435
    or-int/lit8 v4, v4, 0x10

    .line 436
    .line 437
    iput v4, v3, Lzgx;->b:I

    .line 438
    .line 439
    iput-object v2, v3, Lzgx;->g:Ljava/lang/String;

    .line 440
    .line 441
    iget-object v2, p1, Lzdz;->d:Lzgx;

    .line 442
    .line 443
    if-nez v2, :cond_11

    .line 444
    .line 445
    move-object v2, v1

    .line 446
    :cond_11
    iget-object v2, v2, Lzgx;->h:Ljava/lang/String;

    .line 447
    .line 448
    invoke-virtual {v0}, Laawz;->O()V

    .line 449
    .line 450
    .line 451
    iget-object v3, v0, Laawz;->b:Laaxe;

    .line 452
    .line 453
    check-cast v3, Lzgx;

    .line 454
    .line 455
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 456
    .line 457
    .line 458
    iget v4, v3, Lzgx;->b:I

    .line 459
    .line 460
    or-int/lit8 v4, v4, 0x20

    .line 461
    .line 462
    iput v4, v3, Lzgx;->b:I

    .line 463
    .line 464
    iput-object v2, v3, Lzgx;->h:Ljava/lang/String;

    .line 465
    .line 466
    iget-object p1, p1, Lzdz;->d:Lzgx;

    .line 467
    .line 468
    if-eqz p1, :cond_12

    .line 469
    .line 470
    move-object v1, p1

    .line 471
    :cond_12
    iget-object p1, v1, Lzgx;->i:Ljava/lang/String;

    .line 472
    .line 473
    invoke-virtual {v0}, Laawz;->O()V

    .line 474
    .line 475
    .line 476
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 477
    .line 478
    check-cast v1, Lzgx;

    .line 479
    .line 480
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 481
    .line 482
    .line 483
    iget v2, v1, Lzgx;->b:I

    .line 484
    .line 485
    or-int/lit8 v2, v2, 0x40

    .line 486
    .line 487
    iput v2, v1, Lzgx;->b:I

    .line 488
    .line 489
    iput-object p1, v1, Lzgx;->i:Ljava/lang/String;

    .line 490
    .line 491
    invoke-virtual {p0}, Laawz;->O()V

    .line 492
    .line 493
    .line 494
    iget-object p1, p0, Laawz;->b:Laaxe;

    .line 495
    .line 496
    check-cast p1, Lzdz;

    .line 497
    .line 498
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 499
    .line 500
    .line 501
    move-result-object v0

    .line 502
    check-cast v0, Lzgx;

    .line 503
    .line 504
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 505
    .line 506
    .line 507
    iput-object v0, p1, Lzdz;->d:Lzgx;

    .line 508
    .line 509
    iget v0, p1, Lzdz;->b:I

    .line 510
    .line 511
    or-int/lit8 v0, v0, 0x2

    .line 512
    .line 513
    iput v0, p1, Lzdz;->b:I

    .line 514
    .line 515
    invoke-virtual {p0}, Laawz;->J()Laaxe;

    .line 516
    .line 517
    .line 518
    move-result-object p0

    .line 519
    check-cast p0, Lzdz;

    .line 520
    .line 521
    goto :goto_4

    .line 522
    :cond_13
    move-object p0, p1

    .line 523
    :cond_14
    :goto_4
    return-object p0
.end method

.method static b(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
    .locals 5

    .line 1
    invoke-virtual {p0}, Ljava/lang/String;->length()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    invoke-virtual {p1}, Ljava/lang/String;->length()I

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    invoke-static {v0, v1}, Ljava/lang/Math;->min(II)I

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    const/4 v1, 0x0

    .line 14
    invoke-virtual {p0, v1, v0}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 15
    .line 16
    .line 17
    move-result-object v2

    .line 18
    invoke-virtual {p1, v1, v0}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    invoke-virtual {v2, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 23
    .line 24
    .line 25
    move-result v0

    .line 26
    if-nez v0, :cond_0

    .line 27
    .line 28
    sget-object v0, Lgcn;->b:Lxhg;

    .line 29
    .line 30
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 31
    .line 32
    .line 33
    move-result-object v0

    .line 34
    check-cast v0, Lxhd;

    .line 35
    .line 36
    const/16 v1, 0x159

    .line 37
    .line 38
    const-string v2, "InputContextUtils.java"

    .line 39
    .line 40
    const-string v3, "com/google/android/apps/inputmethod/libs/delight5/InputContextUtils"

    .line 41
    .line 42
    const-string v4, "deletePrefixOfString"

    .line 43
    .line 44
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 45
    .line 46
    .line 47
    move-result-object v0

    .line 48
    check-cast v0, Lxhd;

    .line 49
    .line 50
    const-string v1, "%s is not prefix of %s"

    .line 51
    .line 52
    invoke-interface {v0, v1, p1, p0}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 53
    .line 54
    .line 55
    :cond_0
    invoke-virtual {p0}, Ljava/lang/String;->length()I

    .line 56
    .line 57
    .line 58
    move-result v0

    .line 59
    invoke-virtual {p1}, Ljava/lang/String;->length()I

    .line 60
    .line 61
    .line 62
    move-result v1

    .line 63
    if-gt v0, v1, :cond_1

    .line 64
    .line 65
    const-string p0, ""

    .line 66
    .line 67
    goto :goto_0

    .line 68
    :cond_1
    invoke-virtual {p1}, Ljava/lang/String;->length()I

    .line 69
    .line 70
    .line 71
    move-result p1

    .line 72
    invoke-virtual {p0, p1}, Ljava/lang/String;->substring(I)Ljava/lang/String;

    .line 73
    .line 74
    .line 75
    move-result-object p0

    .line 76
    :goto_0
    return-object p0
.end method

.method static c(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
    .locals 5

    .line 1
    invoke-virtual {p0}, Ljava/lang/String;->length()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    invoke-virtual {p1}, Ljava/lang/String;->length()I

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    invoke-static {v0, v1}, Ljava/lang/Math;->min(II)I

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    invoke-virtual {p0}, Ljava/lang/String;->length()I

    .line 14
    .line 15
    .line 16
    move-result v1

    .line 17
    sub-int/2addr v1, v0

    .line 18
    invoke-virtual {p0, v1}, Ljava/lang/String;->substring(I)Ljava/lang/String;

    .line 19
    .line 20
    .line 21
    move-result-object v1

    .line 22
    invoke-virtual {p1}, Ljava/lang/String;->length()I

    .line 23
    .line 24
    .line 25
    move-result v2

    .line 26
    sub-int/2addr v2, v0

    .line 27
    invoke-virtual {p1, v2}, Ljava/lang/String;->substring(I)Ljava/lang/String;

    .line 28
    .line 29
    .line 30
    move-result-object v0

    .line 31
    invoke-virtual {v1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 32
    .line 33
    .line 34
    move-result v0

    .line 35
    if-nez v0, :cond_0

    .line 36
    .line 37
    sget-object v0, Lgcn;->b:Lxhg;

    .line 38
    .line 39
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 40
    .line 41
    .line 42
    move-result-object v0

    .line 43
    check-cast v0, Lxhd;

    .line 44
    .line 45
    const/16 v1, 0x16f

    .line 46
    .line 47
    const-string v2, "InputContextUtils.java"

    .line 48
    .line 49
    const-string v3, "com/google/android/apps/inputmethod/libs/delight5/InputContextUtils"

    .line 50
    .line 51
    const-string v4, "deleteSuffixOfString"

    .line 52
    .line 53
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 54
    .line 55
    .line 56
    move-result-object v0

    .line 57
    check-cast v0, Lxhd;

    .line 58
    .line 59
    const-string v1, "\"%s\" is not suffix of \"%s\". "

    .line 60
    .line 61
    invoke-interface {v0, v1, p1, p0}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 62
    .line 63
    .line 64
    :cond_0
    invoke-virtual {p0}, Ljava/lang/String;->length()I

    .line 65
    .line 66
    .line 67
    move-result v0

    .line 68
    invoke-virtual {p1}, Ljava/lang/String;->length()I

    .line 69
    .line 70
    .line 71
    move-result v1

    .line 72
    if-gt v0, v1, :cond_1

    .line 73
    .line 74
    const-string p0, ""

    .line 75
    .line 76
    goto :goto_0

    .line 77
    :cond_1
    invoke-virtual {p0}, Ljava/lang/String;->length()I

    .line 78
    .line 79
    .line 80
    move-result v0

    .line 81
    invoke-virtual {p1}, Ljava/lang/String;->length()I

    .line 82
    .line 83
    .line 84
    move-result p1

    .line 85
    sub-int/2addr v0, p1

    .line 86
    const/4 p1, 0x0

    .line 87
    invoke-virtual {p0, p1, v0}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 88
    .line 89
    .line 90
    move-result-object p0

    .line 91
    :goto_0
    return-object p0
.end method
