.class public final synthetic Lkmo;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lojl;


# instance fields
.field public final synthetic a:Lkmr;


# direct methods
.method public synthetic constructor <init>(Lkmr;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lkmo;->a:Lkmr;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final m(Lojj;)Z
    .locals 17

    .line 1
    move-object/from16 v0, p1

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    const-string v1, "it"

    .line 6
    .line 7
    invoke-static {v1}, Lacyo;->i(Ljava/lang/String;)V

    .line 8
    .line 9
    .line 10
    :cond_0
    move-object/from16 v1, p0

    .line 11
    .line 12
    iget-object v1, v1, Lkmo;->a:Lkmr;

    .line 13
    .line 14
    iget-boolean v2, v1, Lkmr;->k:Z

    .line 15
    .line 16
    const/4 v3, 0x0

    .line 17
    if-nez v2, :cond_15

    .line 18
    .line 19
    invoke-virtual {v0}, Lojj;->a()I

    .line 20
    .line 21
    .line 22
    move-result v2

    .line 23
    const/16 v4, 0x43

    .line 24
    .line 25
    const/4 v5, 0x2

    .line 26
    const/4 v6, 0x3

    .line 27
    const/4 v7, 0x1

    .line 28
    if-ne v2, v4, :cond_5

    .line 29
    .line 30
    iget-boolean v2, v1, Lkmr;->c:Z

    .line 31
    .line 32
    iget-object v2, v1, Lkmr;->e:Ljava/lang/Integer;

    .line 33
    .line 34
    iget v2, v0, Lojj;->k:I

    .line 35
    .line 36
    if-nez v2, :cond_3

    .line 37
    .line 38
    iget-object v2, v1, Lkmr;->l:Lsei;

    .line 39
    .line 40
    iget v2, v2, Lsei;->d:I

    .line 41
    .line 42
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 43
    .line 44
    .line 45
    move-result-object v2

    .line 46
    iput-object v2, v1, Lkmr;->e:Ljava/lang/Integer;

    .line 47
    .line 48
    iget-boolean v2, v1, Lkmr;->c:Z

    .line 49
    .line 50
    if-eqz v2, :cond_1

    .line 51
    .line 52
    iput v6, v1, Lkmr;->m:I

    .line 53
    .line 54
    sget-object v2, Lxwj;->d:Lxwj;

    .line 55
    .line 56
    iput-object v2, v1, Lkmr;->i:Lxwj;

    .line 57
    .line 58
    invoke-virtual {v0}, Lojj;->k()Z

    .line 59
    .line 60
    .line 61
    move-result v2

    .line 62
    if-eqz v2, :cond_2

    .line 63
    .line 64
    iput-boolean v7, v1, Lkmr;->g:Z

    .line 65
    .line 66
    goto :goto_0

    .line 67
    :cond_1
    iput v7, v1, Lkmr;->m:I

    .line 68
    .line 69
    :cond_2
    :goto_0
    iget-wide v4, v0, Lojj;->i:J

    .line 70
    .line 71
    iput-wide v4, v1, Lkmr;->h:J

    .line 72
    .line 73
    return v3

    .line 74
    :cond_3
    iget-wide v8, v0, Lojj;->i:J

    .line 75
    .line 76
    iget-wide v10, v1, Lkmr;->h:J

    .line 77
    .line 78
    sub-long/2addr v8, v10

    .line 79
    sget-object v2, Lkmr;->a:Lomh;

    .line 80
    .line 81
    invoke-interface {v2}, Lomh;->g()Ljava/lang/Object;

    .line 82
    .line 83
    .line 84
    move-result-object v2

    .line 85
    check-cast v2, Ljava/lang/Number;

    .line 86
    .line 87
    invoke-virtual {v2}, Ljava/lang/Number;->longValue()J

    .line 88
    .line 89
    .line 90
    move-result-wide v10

    .line 91
    cmp-long v2, v8, v10

    .line 92
    .line 93
    if-ltz v2, :cond_15

    .line 94
    .line 95
    iget-object v2, v1, Lkmr;->e:Ljava/lang/Integer;

    .line 96
    .line 97
    iget-object v4, v1, Lkmr;->l:Lsei;

    .line 98
    .line 99
    iget v4, v4, Lsei;->d:I

    .line 100
    .line 101
    if-eqz v2, :cond_4

    .line 102
    .line 103
    invoke-virtual {v2}, Ljava/lang/Integer;->intValue()I

    .line 104
    .line 105
    .line 106
    move-result v2

    .line 107
    if-eq v2, v4, :cond_15

    .line 108
    .line 109
    :cond_4
    iput v5, v1, Lkmr;->m:I

    .line 110
    .line 111
    sget-object v2, Lxwj;->c:Lxwj;

    .line 112
    .line 113
    iput-object v2, v1, Lkmr;->i:Lxwj;

    .line 114
    .line 115
    invoke-virtual {v0}, Lojj;->k()Z

    .line 116
    .line 117
    .line 118
    move-result v0

    .line 119
    if-eqz v0, :cond_15

    .line 120
    .line 121
    iput-boolean v7, v1, Lkmr;->g:Z

    .line 122
    .line 123
    return v3

    .line 124
    :cond_5
    sget-object v4, Lkmr;->b:Ljava/util/Set;

    .line 125
    .line 126
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 127
    .line 128
    .line 129
    move-result-object v8

    .line 130
    invoke-interface {v4, v8}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 131
    .line 132
    .line 133
    move-result v4

    .line 134
    if-eqz v4, :cond_6

    .line 135
    .line 136
    iget-object v0, v1, Lkmr;->l:Lsei;

    .line 137
    .line 138
    iget v0, v0, Lsei;->d:I

    .line 139
    .line 140
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 141
    .line 142
    .line 143
    move-result-object v0

    .line 144
    iput-object v0, v1, Lkmr;->e:Ljava/lang/Integer;

    .line 145
    .line 146
    sget-object v0, Lxwj;->f:Lxwj;

    .line 147
    .line 148
    iput-object v0, v1, Lkmr;->i:Lxwj;

    .line 149
    .line 150
    iput v7, v1, Lkmr;->m:I

    .line 151
    .line 152
    iput-boolean v7, v1, Lkmr;->g:Z

    .line 153
    .line 154
    return v3

    .line 155
    :cond_6
    const/16 v4, -0x2747

    .line 156
    .line 157
    const/4 v8, 0x0

    .line 158
    if-ne v2, v4, :cond_9

    .line 159
    .line 160
    iget-object v0, v1, Lkmr;->e:Ljava/lang/Integer;

    .line 161
    .line 162
    if-eqz v0, :cond_7

    .line 163
    .line 164
    invoke-virtual {v0}, Ljava/lang/Number;->intValue()I

    .line 165
    .line 166
    .line 167
    move-result v0

    .line 168
    iget-object v2, v1, Lkmr;->l:Lsei;

    .line 169
    .line 170
    invoke-static {v2, v0}, Lktq;->a(Lsei;I)Ljava/lang/Integer;

    .line 171
    .line 172
    .line 173
    move-result-object v8

    .line 174
    :cond_7
    iget v0, v1, Lkmr;->m:I

    .line 175
    .line 176
    if-eq v0, v7, :cond_15

    .line 177
    .line 178
    if-eqz v8, :cond_15

    .line 179
    .line 180
    iget v0, v1, Lkmr;->m:I

    .line 181
    .line 182
    if-ne v0, v6, :cond_8

    .line 183
    .line 184
    iput-boolean v7, v1, Lkmr;->g:Z

    .line 185
    .line 186
    return v3

    .line 187
    :cond_8
    iget v0, v1, Lkmr;->m:I

    .line 188
    .line 189
    if-ne v0, v5, :cond_15

    .line 190
    .line 191
    invoke-virtual {v1}, Lojv;->aj()Loki;

    .line 192
    .line 193
    .line 194
    move-result-object v0

    .line 195
    if-eqz v0, :cond_15

    .line 196
    .line 197
    new-instance v9, Lsdy;

    .line 198
    .line 199
    invoke-virtual {v8}, Ljava/lang/Integer;->intValue()I

    .line 200
    .line 201
    .line 202
    move-result v10

    .line 203
    iget-object v2, v1, Lkmr;->l:Lsei;

    .line 204
    .line 205
    iget v11, v2, Lsei;->d:I

    .line 206
    .line 207
    iget-object v12, v1, Lkmr;->i:Lxwj;

    .line 208
    .line 209
    const/4 v15, 0x0

    .line 210
    const/16 v16, 0x3f0

    .line 211
    .line 212
    const/4 v13, 0x0

    .line 213
    const/4 v14, 0x0

    .line 214
    invoke-direct/range {v9 .. v16}, Lsdy;-><init>(IILxwj;Ljava/lang/Integer;ILojj;I)V

    .line 215
    .line 216
    .line 217
    const/16 v1, -0x27cd

    .line 218
    .line 219
    invoke-static {v1, v9}, Lojj;->e(ILjava/lang/Object;)Lojj;

    .line 220
    .line 221
    .line 222
    move-result-object v1

    .line 223
    invoke-virtual {v0, v1}, Loki;->O(Lojj;)V

    .line 224
    .line 225
    .line 226
    return v3

    .line 227
    :cond_9
    const/16 v4, -0x2742

    .line 228
    .line 229
    if-ne v2, v4, :cond_a

    .line 230
    .line 231
    iget-object v0, v1, Lkmr;->l:Lsei;

    .line 232
    .line 233
    iget v0, v0, Lsei;->d:I

    .line 234
    .line 235
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 236
    .line 237
    .line 238
    move-result-object v0

    .line 239
    iput-object v0, v1, Lkmr;->e:Ljava/lang/Integer;

    .line 240
    .line 241
    iput v7, v1, Lkmr;->m:I

    .line 242
    .line 243
    iget-object v0, v1, Lkmr;->e:Ljava/lang/Integer;

    .line 244
    .line 245
    return v3

    .line 246
    :cond_a
    const/16 v4, -0x2744

    .line 247
    .line 248
    if-ne v2, v4, :cond_e

    .line 249
    .line 250
    invoke-virtual {v0}, Lojj;->g()Lqey;

    .line 251
    .line 252
    .line 253
    move-result-object v2

    .line 254
    if-eqz v2, :cond_b

    .line 255
    .line 256
    iget-object v2, v2, Lqey;->e:Ljava/lang/Object;

    .line 257
    .line 258
    goto :goto_1

    .line 259
    :cond_b
    move-object v2, v8

    .line 260
    :goto_1
    instance-of v2, v2, Ljava/lang/Integer;

    .line 261
    .line 262
    if-eqz v2, :cond_15

    .line 263
    .line 264
    invoke-virtual {v0}, Lojj;->g()Lqey;

    .line 265
    .line 266
    .line 267
    move-result-object v2

    .line 268
    if-eqz v2, :cond_c

    .line 269
    .line 270
    iget-object v8, v2, Lqey;->e:Ljava/lang/Object;

    .line 271
    .line 272
    :cond_c
    if-nez v8, :cond_d

    .line 273
    .line 274
    const-string v2, "null cannot be cast to non-null type kotlin.Int"

    .line 275
    .line 276
    invoke-static {v2}, Lacyo;->h(Ljava/lang/String;)V

    .line 277
    .line 278
    .line 279
    :cond_d
    check-cast v8, Ljava/lang/Integer;

    .line 280
    .line 281
    invoke-virtual {v8}, Ljava/lang/Integer;->intValue()I

    .line 282
    .line 283
    .line 284
    move-result v2

    .line 285
    if-eqz v2, :cond_15

    .line 286
    .line 287
    iget v2, v1, Lkmr;->d:I

    .line 288
    .line 289
    if-lez v2, :cond_15

    .line 290
    .line 291
    invoke-virtual {v0}, Lojj;->g()Lqey;

    .line 292
    .line 293
    .line 294
    iget-object v0, v1, Lkmr;->e:Ljava/lang/Integer;

    .line 295
    .line 296
    iput-boolean v7, v1, Lkmr;->g:Z

    .line 297
    .line 298
    sget-object v0, Lxwj;->e:Lxwj;

    .line 299
    .line 300
    iput-object v0, v1, Lkmr;->i:Lxwj;

    .line 301
    .line 302
    goto :goto_6

    .line 303
    :cond_e
    const/16 v4, -0x27d3

    .line 304
    .line 305
    const/16 v5, -0x27dd

    .line 306
    .line 307
    if-eq v2, v4, :cond_f

    .line 308
    .line 309
    if-ne v2, v5, :cond_15

    .line 310
    .line 311
    :cond_f
    invoke-virtual {v0}, Lojj;->g()Lqey;

    .line 312
    .line 313
    .line 314
    move-result-object v2

    .line 315
    if-eqz v2, :cond_10

    .line 316
    .line 317
    iget-object v2, v2, Lqey;->e:Ljava/lang/Object;

    .line 318
    .line 319
    goto :goto_2

    .line 320
    :cond_10
    move-object v2, v8

    .line 321
    :goto_2
    instance-of v4, v2, Lsea;

    .line 322
    .line 323
    if-eqz v4, :cond_11

    .line 324
    .line 325
    check-cast v2, Lsea;

    .line 326
    .line 327
    goto :goto_3

    .line 328
    :cond_11
    move-object v2, v8

    .line 329
    :goto_3
    if-eqz v2, :cond_13

    .line 330
    .line 331
    iput-object v2, v1, Lkmr;->f:Lsea;

    .line 332
    .line 333
    iget-object v4, v2, Lsea;->f:Ljava/lang/Integer;

    .line 334
    .line 335
    if-nez v4, :cond_12

    .line 336
    .line 337
    iget-object v4, v1, Lkmr;->l:Lsei;

    .line 338
    .line 339
    iget v4, v4, Lsei;->d:I

    .line 340
    .line 341
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 342
    .line 343
    .line 344
    move-result-object v4

    .line 345
    :cond_12
    iput-object v4, v1, Lkmr;->e:Ljava/lang/Integer;

    .line 346
    .line 347
    iget-object v2, v2, Lsea;->a:Lxwj;

    .line 348
    .line 349
    iput-object v2, v1, Lkmr;->i:Lxwj;

    .line 350
    .line 351
    goto :goto_4

    .line 352
    :cond_13
    iput-object v8, v1, Lkmr;->f:Lsea;

    .line 353
    .line 354
    iget-object v2, v1, Lkmr;->l:Lsei;

    .line 355
    .line 356
    iget v2, v2, Lsei;->d:I

    .line 357
    .line 358
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 359
    .line 360
    .line 361
    move-result-object v2

    .line 362
    iput-object v2, v1, Lkmr;->e:Ljava/lang/Integer;

    .line 363
    .line 364
    sget-object v2, Lxwj;->a:Lxwj;

    .line 365
    .line 366
    iput-object v2, v1, Lkmr;->i:Lxwj;

    .line 367
    .line 368
    :goto_4
    invoke-virtual {v0}, Lojj;->a()I

    .line 369
    .line 370
    .line 371
    move-result v0

    .line 372
    if-ne v0, v5, :cond_14

    .line 373
    .line 374
    move v0, v7

    .line 375
    goto :goto_5

    .line 376
    :cond_14
    move v0, v3

    .line 377
    :goto_5
    iput-boolean v0, v1, Lkmr;->j:Z

    .line 378
    .line 379
    iput-boolean v7, v1, Lkmr;->g:Z

    .line 380
    .line 381
    iget-object v0, v1, Lkmr;->e:Ljava/lang/Integer;

    .line 382
    .line 383
    iget-object v0, v1, Lkmr;->i:Lxwj;

    .line 384
    .line 385
    iget-boolean v0, v1, Lkmr;->j:Z

    .line 386
    .line 387
    :cond_15
    :goto_6
    return v3
.end method
