.class final Lpxf;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lpxa;


# instance fields
.field private a:I


# virtual methods
.method public final a(I)Z
    .locals 0

    .line 1
    iget p0, p0, Lpxf;->a:I

    .line 2
    .line 3
    if-lt p1, p0, :cond_0

    .line 4
    .line 5
    const/4 p0, 0x1

    .line 6
    goto :goto_0

    .line 7
    :cond_0
    const/4 p0, 0x0

    .line 8
    :goto_0
    return p0
.end method

.method public final b(Lpwr;)Laawz;
    .locals 8

    .line 1
    sget-object v0, Lzdi;->a:Lzdi;

    .line 2
    .line 3
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-virtual {v0}, Laawz;->O()V

    .line 8
    .line 9
    .line 10
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 11
    .line 12
    check-cast v1, Lzdi;

    .line 13
    .line 14
    iget v2, v1, Lzdi;->b:I

    .line 15
    .line 16
    or-int/lit8 v2, v2, 0x1

    .line 17
    .line 18
    iput v2, v1, Lzdi;->b:I

    .line 19
    .line 20
    const/high16 v2, 0x43340000    # 180.0f

    .line 21
    .line 22
    iput v2, v1, Lzdi;->c:F

    .line 23
    .line 24
    invoke-virtual {v0}, Laawz;->O()V

    .line 25
    .line 26
    .line 27
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 28
    .line 29
    check-cast v1, Lzdi;

    .line 30
    .line 31
    iget v3, v1, Lzdi;->b:I

    .line 32
    .line 33
    or-int/lit8 v3, v3, 0x2

    .line 34
    .line 35
    iput v3, v1, Lzdi;->b:I

    .line 36
    .line 37
    iput v2, v1, Lzdi;->d:F

    .line 38
    .line 39
    invoke-virtual {v0}, Laawz;->O()V

    .line 40
    .line 41
    .line 42
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 43
    .line 44
    check-cast v1, Lzdi;

    .line 45
    .line 46
    iget v3, v1, Lzdi;->b:I

    .line 47
    .line 48
    or-int/lit8 v3, v3, 0x4

    .line 49
    .line 50
    iput v3, v1, Lzdi;->b:I

    .line 51
    .line 52
    const v3, 0x45329800    # 2857.5f

    .line 53
    .line 54
    .line 55
    iput v3, v1, Lzdi;->e:F

    .line 56
    .line 57
    invoke-virtual {v0}, Laawz;->O()V

    .line 58
    .line 59
    .line 60
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 61
    .line 62
    check-cast v1, Lzdi;

    .line 63
    .line 64
    iget v3, v1, Lzdi;->b:I

    .line 65
    .line 66
    or-int/lit8 v3, v3, 0x8

    .line 67
    .line 68
    iput v3, v1, Lzdi;->b:I

    .line 69
    .line 70
    const v3, 0x446e2000    # 952.5f

    .line 71
    .line 72
    .line 73
    iput v3, v1, Lzdi;->f:F

    .line 74
    .line 75
    invoke-virtual {v0}, Laawz;->O()V

    .line 76
    .line 77
    .line 78
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 79
    .line 80
    check-cast v1, Lzdi;

    .line 81
    .line 82
    iget v3, v1, Lzdi;->b:I

    .line 83
    .line 84
    or-int/lit16 v3, v3, 0x400

    .line 85
    .line 86
    iput v3, v1, Lzdi;->b:I

    .line 87
    .line 88
    const/4 v3, 0x0

    .line 89
    iput v3, v1, Lzdi;->o:F

    .line 90
    .line 91
    new-instance v1, Ljava/util/ArrayList;

    .line 92
    .line 93
    invoke-direct {v1}, Ljava/util/ArrayList;-><init>()V

    .line 94
    .line 95
    .line 96
    invoke-static {v1}, Lpxb;->b(Ljava/util/List;)V

    .line 97
    .line 98
    .line 99
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 100
    .line 101
    .line 102
    move-result v3

    .line 103
    iput v3, p0, Lpxf;->a:I

    .line 104
    .line 105
    invoke-static {p1}, Lnrp;->D(Lpwr;)Lpwq;

    .line 106
    .line 107
    .line 108
    move-result-object p0

    .line 109
    sget-object p1, Lzdh;->a:Lzdh;

    .line 110
    .line 111
    invoke-virtual {p1}, Laaxe;->n()Laawz;

    .line 112
    .line 113
    .line 114
    move-result-object v3

    .line 115
    invoke-virtual {v3}, Laawz;->O()V

    .line 116
    .line 117
    .line 118
    iget-object v4, v3, Laawz;->b:Laaxe;

    .line 119
    .line 120
    check-cast v4, Lzdh;

    .line 121
    .line 122
    iget v5, v4, Lzdh;->b:I

    .line 123
    .line 124
    or-int/lit16 v5, v5, 0x80

    .line 125
    .line 126
    iput v5, v4, Lzdh;->b:I

    .line 127
    .line 128
    iput v2, v4, Lzdh;->j:F

    .line 129
    .line 130
    invoke-virtual {v3}, Laawz;->O()V

    .line 131
    .line 132
    .line 133
    iget-object v4, v3, Laawz;->b:Laaxe;

    .line 134
    .line 135
    check-cast v4, Lzdh;

    .line 136
    .line 137
    iget v5, v4, Lzdh;->b:I

    .line 138
    .line 139
    or-int/lit16 v5, v5, 0x100

    .line 140
    .line 141
    iput v5, v4, Lzdh;->b:I

    .line 142
    .line 143
    iput v2, v4, Lzdh;->k:F

    .line 144
    .line 145
    invoke-virtual {v3}, Laawz;->O()V

    .line 146
    .line 147
    .line 148
    iget-object v4, v3, Laawz;->b:Laaxe;

    .line 149
    .line 150
    check-cast v4, Lzdh;

    .line 151
    .line 152
    iget v5, v4, Lzdh;->b:I

    .line 153
    .line 154
    or-int/lit8 v5, v5, 0x20

    .line 155
    .line 156
    iput v5, v4, Lzdh;->b:I

    .line 157
    .line 158
    const v5, 0x451dc200    # 2524.125f

    .line 159
    .line 160
    .line 161
    iput v5, v4, Lzdh;->h:F

    .line 162
    .line 163
    invoke-virtual {v3}, Laawz;->O()V

    .line 164
    .line 165
    .line 166
    iget-object v4, v3, Laawz;->b:Laaxe;

    .line 167
    .line 168
    check-cast v4, Lzdh;

    .line 169
    .line 170
    iget v5, v4, Lzdh;->b:I

    .line 171
    .line 172
    or-int/lit8 v5, v5, 0x40

    .line 173
    .line 174
    iput v5, v4, Lzdh;->b:I

    .line 175
    .line 176
    const v5, 0x43ee2000    # 476.25f

    .line 177
    .line 178
    .line 179
    iput v5, v4, Lzdh;->i:F

    .line 180
    .line 181
    const/16 v4, 0x49

    .line 182
    .line 183
    if-nez p0, :cond_0

    .line 184
    .line 185
    move v5, v4

    .line 186
    goto :goto_0

    .line 187
    :cond_0
    iget v5, p0, Lpwq;->a:I

    .line 188
    .line 189
    :goto_0
    invoke-virtual {v3}, Laawz;->O()V

    .line 190
    .line 191
    .line 192
    iget-object v6, v3, Laawz;->b:Laaxe;

    .line 193
    .line 194
    check-cast v6, Lzdh;

    .line 195
    .line 196
    iget v7, v6, Lzdh;->b:I

    .line 197
    .line 198
    or-int/lit8 v7, v7, 0x4

    .line 199
    .line 200
    iput v7, v6, Lzdh;->b:I

    .line 201
    .line 202
    iput v5, v6, Lzdh;->e:I

    .line 203
    .line 204
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    .line 205
    .line 206
    .line 207
    move-result-object v3

    .line 208
    check-cast v3, Lzdh;

    .line 209
    .line 210
    invoke-interface {v1, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 211
    .line 212
    .line 213
    invoke-virtual {p1}, Laaxe;->n()Laawz;

    .line 214
    .line 215
    .line 216
    move-result-object v3

    .line 217
    invoke-virtual {v3}, Laawz;->O()V

    .line 218
    .line 219
    .line 220
    iget-object v5, v3, Laawz;->b:Laaxe;

    .line 221
    .line 222
    check-cast v5, Lzdh;

    .line 223
    .line 224
    iget v6, v5, Lzdh;->b:I

    .line 225
    .line 226
    or-int/lit16 v6, v6, 0x80

    .line 227
    .line 228
    iput v6, v5, Lzdh;->b:I

    .line 229
    .line 230
    iput v2, v5, Lzdh;->j:F

    .line 231
    .line 232
    invoke-virtual {v3}, Laawz;->O()V

    .line 233
    .line 234
    .line 235
    iget-object v5, v3, Laawz;->b:Laaxe;

    .line 236
    .line 237
    check-cast v5, Lzdh;

    .line 238
    .line 239
    iget v6, v5, Lzdh;->b:I

    .line 240
    .line 241
    or-int/lit16 v6, v6, 0x100

    .line 242
    .line 243
    iput v6, v5, Lzdh;->b:I

    .line 244
    .line 245
    iput v2, v5, Lzdh;->k:F

    .line 246
    .line 247
    invoke-virtual {v3}, Laawz;->O()V

    .line 248
    .line 249
    .line 250
    iget-object v5, v3, Laawz;->b:Laaxe;

    .line 251
    .line 252
    check-cast v5, Lzdh;

    .line 253
    .line 254
    iget v6, v5, Lzdh;->b:I

    .line 255
    .line 256
    or-int/lit8 v6, v6, 0x20

    .line 257
    .line 258
    iput v6, v5, Lzdh;->b:I

    .line 259
    .line 260
    const v6, 0x43a6b000    # 333.375f

    .line 261
    .line 262
    .line 263
    iput v6, v5, Lzdh;->h:F

    .line 264
    .line 265
    invoke-virtual {v3}, Laawz;->O()V

    .line 266
    .line 267
    .line 268
    iget-object v5, v3, Laawz;->b:Laaxe;

    .line 269
    .line 270
    check-cast v5, Lzdh;

    .line 271
    .line 272
    iget v6, v5, Lzdh;->b:I

    .line 273
    .line 274
    or-int/lit8 v6, v6, 0x40

    .line 275
    .line 276
    iput v6, v5, Lzdh;->b:I

    .line 277
    .line 278
    const v6, 0x4426b000    # 666.75f

    .line 279
    .line 280
    .line 281
    iput v6, v5, Lzdh;->i:F

    .line 282
    .line 283
    if-eqz p0, :cond_1

    .line 284
    .line 285
    iget v4, p0, Lpwq;->b:I

    .line 286
    .line 287
    :cond_1
    invoke-virtual {v3}, Laawz;->O()V

    .line 288
    .line 289
    .line 290
    iget-object p0, v3, Laawz;->b:Laaxe;

    .line 291
    .line 292
    check-cast p0, Lzdh;

    .line 293
    .line 294
    iget v5, p0, Lzdh;->b:I

    .line 295
    .line 296
    or-int/lit8 v5, v5, 0x4

    .line 297
    .line 298
    iput v5, p0, Lzdh;->b:I

    .line 299
    .line 300
    iput v4, p0, Lzdh;->e:I

    .line 301
    .line 302
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    .line 303
    .line 304
    .line 305
    move-result-object p0

    .line 306
    check-cast p0, Lzdh;

    .line 307
    .line 308
    invoke-interface {v1, p0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 309
    .line 310
    .line 311
    invoke-virtual {p1}, Laaxe;->n()Laawz;

    .line 312
    .line 313
    .line 314
    move-result-object p0

    .line 315
    invoke-virtual {p0}, Laawz;->O()V

    .line 316
    .line 317
    .line 318
    iget-object p1, p0, Laawz;->b:Laaxe;

    .line 319
    .line 320
    check-cast p1, Lzdh;

    .line 321
    .line 322
    iget v3, p1, Lzdh;->b:I

    .line 323
    .line 324
    or-int/lit16 v3, v3, 0x80

    .line 325
    .line 326
    iput v3, p1, Lzdh;->b:I

    .line 327
    .line 328
    iput v2, p1, Lzdh;->j:F

    .line 329
    .line 330
    invoke-virtual {p0}, Laawz;->O()V

    .line 331
    .line 332
    .line 333
    iget-object p1, p0, Laawz;->b:Laaxe;

    .line 334
    .line 335
    check-cast p1, Lzdh;

    .line 336
    .line 337
    iget v3, p1, Lzdh;->b:I

    .line 338
    .line 339
    or-int/lit16 v3, v3, 0x100

    .line 340
    .line 341
    iput v3, p1, Lzdh;->b:I

    .line 342
    .line 343
    iput v2, p1, Lzdh;->k:F

    .line 344
    .line 345
    invoke-virtual {p0}, Laawz;->O()V

    .line 346
    .line 347
    .line 348
    iget-object p1, p0, Laawz;->b:Laaxe;

    .line 349
    .line 350
    check-cast p1, Lzdh;

    .line 351
    .line 352
    iget v2, p1, Lzdh;->b:I

    .line 353
    .line 354
    or-int/lit8 v2, v2, 0x20

    .line 355
    .line 356
    iput v2, p1, Lzdh;->b:I

    .line 357
    .line 358
    const v2, 0x4517ce00    # 2428.875f

    .line 359
    .line 360
    .line 361
    iput v2, p1, Lzdh;->h:F

    .line 362
    .line 363
    invoke-virtual {p0}, Laawz;->O()V

    .line 364
    .line 365
    .line 366
    iget-object p1, p0, Laawz;->b:Laaxe;

    .line 367
    .line 368
    check-cast p1, Lzdh;

    .line 369
    .line 370
    iget v2, p1, Lzdh;->b:I

    .line 371
    .line 372
    or-int/lit8 v2, v2, 0x40

    .line 373
    .line 374
    iput v2, p1, Lzdh;->b:I

    .line 375
    .line 376
    iput v6, p1, Lzdh;->i:F

    .line 377
    .line 378
    invoke-virtual {p0}, Laawz;->O()V

    .line 379
    .line 380
    .line 381
    iget-object p1, p0, Laawz;->b:Laaxe;

    .line 382
    .line 383
    check-cast p1, Lzdh;

    .line 384
    .line 385
    iget v2, p1, Lzdh;->b:I

    .line 386
    .line 387
    or-int/lit8 v2, v2, 0x4

    .line 388
    .line 389
    iput v2, p1, Lzdh;->b:I

    .line 390
    .line 391
    const/16 v2, 0xd9

    .line 392
    .line 393
    iput v2, p1, Lzdh;->e:I

    .line 394
    .line 395
    invoke-virtual {p0}, Laawz;->J()Laaxe;

    .line 396
    .line 397
    .line 398
    move-result-object p0

    .line 399
    check-cast p0, Lzdh;

    .line 400
    .line 401
    invoke-interface {v1, p0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 402
    .line 403
    .line 404
    invoke-static {v1}, Lpxb;->a(Ljava/util/List;)V

    .line 405
    .line 406
    .line 407
    invoke-virtual {v0, v1}, Laawz;->bQ(Ljava/lang/Iterable;)V

    .line 408
    .line 409
    .line 410
    return-object v0
.end method
