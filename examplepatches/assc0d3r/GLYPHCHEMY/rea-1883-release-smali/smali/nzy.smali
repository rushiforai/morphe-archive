.class public final Lnzy;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lozp;


# instance fields
.field private final a:Lozo;

.field private final b:Ljava/util/ArrayDeque;


# direct methods
.method public constructor <init>(Lozo;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Ljava/util/ArrayDeque;

    .line 5
    .line 6
    invoke-direct {v0}, Ljava/util/ArrayDeque;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lnzy;->b:Ljava/util/ArrayDeque;

    .line 10
    .line 11
    iput-object p1, p0, Lnzy;->a:Lozo;

    .line 12
    .line 13
    return-void
.end method

.method private static g(Lqey;)C
    .locals 2

    .line 1
    iget-object p0, p0, Lqey;->e:Ljava/lang/Object;

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    if-eqz p0, :cond_0

    .line 5
    .line 6
    invoke-virtual {p0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 7
    .line 8
    .line 9
    move-result-object p0

    .line 10
    invoke-virtual {p0}, Ljava/lang/String;->isEmpty()Z

    .line 11
    .line 12
    .line 13
    move-result v1

    .line 14
    if-nez v1, :cond_0

    .line 15
    .line 16
    invoke-virtual {p0, v0}, Ljava/lang/String;->charAt(I)C

    .line 17
    .line 18
    .line 19
    move-result v0

    .line 20
    :cond_0
    return v0
.end method

.method private final h()Ljava/lang/String;
    .locals 2

    .line 1
    new-instance v0, Ljava/lang/StringBuilder;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Lnzy;->b:Ljava/util/ArrayDeque;

    .line 7
    .line 8
    invoke-virtual {p0}, Ljava/util/ArrayDeque;->iterator()Ljava/util/Iterator;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 13
    .line 14
    .line 15
    move-result v1

    .line 16
    if-eqz v1, :cond_0

    .line 17
    .line 18
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 19
    .line 20
    .line 21
    move-result-object v1

    .line 22
    check-cast v1, Ljava/lang/Character;

    .line 23
    .line 24
    invoke-virtual {v1}, Ljava/lang/Character;->charValue()C

    .line 25
    .line 26
    .line 27
    move-result v1

    .line 28
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 29
    .line 30
    .line 31
    goto :goto_0

    .line 32
    :cond_0
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 33
    .line 34
    .line 35
    move-result-object p0

    .line 36
    return-object p0
.end method

.method private final i()Z
    .locals 0

    .line 1
    iget-object p0, p0, Lnzy;->b:Ljava/util/ArrayDeque;

    .line 2
    .line 3
    invoke-virtual {p0}, Ljava/util/ArrayDeque;->isEmpty()Z

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    if-nez p0, :cond_0

    .line 8
    .line 9
    const/4 p0, 0x1

    .line 10
    goto :goto_0

    .line 11
    :cond_0
    const/4 p0, 0x0

    .line 12
    :goto_0
    return p0
.end method


# virtual methods
.method public final hY()V
    .locals 1

    .line 1
    iget-object v0, p0, Lnzy;->b:Ljava/util/ArrayDeque;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/util/ArrayDeque;->clear()V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Lnzy;->a:Lozo;

    .line 7
    .line 8
    const-string v0, ""

    .line 9
    .line 10
    invoke-interface {p0, v0}, Lozo;->e(Ljava/lang/String;)V

    .line 11
    .line 12
    .line 13
    return-void
.end method

.method public final hZ(Lpgc;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Lnzy;->i()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    invoke-static {p1}, Lpgc;->c(Lpgc;)Z

    .line 8
    .line 9
    .line 10
    move-result p1

    .line 11
    if-nez p1, :cond_0

    .line 12
    .line 13
    iget-object p1, p0, Lnzy;->a:Lozo;

    .line 14
    .line 15
    invoke-interface {p1, p0}, Lozo;->d(Lozp;)V

    .line 16
    .line 17
    .line 18
    iget-object p0, p0, Lnzy;->b:Ljava/util/ArrayDeque;

    .line 19
    .line 20
    invoke-virtual {p0}, Ljava/util/ArrayDeque;->clear()V

    .line 21
    .line 22
    .line 23
    :cond_0
    return-void
.end method

.method public final ia(Lojj;)Z
    .locals 7

    .line 1
    iget v0, p1, Lojj;->h:I

    .line 2
    .line 3
    and-int/lit16 v0, v0, 0x7000

    .line 4
    .line 5
    const/4 v1, 0x1

    .line 6
    if-nez v0, :cond_10

    .line 7
    .line 8
    invoke-virtual {p1}, Lojj;->a()I

    .line 9
    .line 10
    .line 11
    move-result v0

    .line 12
    const/16 v2, 0x3b

    .line 13
    .line 14
    if-eq v0, v2, :cond_10

    .line 15
    .line 16
    const/16 v2, 0x3c

    .line 17
    .line 18
    if-eq v0, v2, :cond_10

    .line 19
    .line 20
    invoke-virtual {p1}, Lojj;->a()I

    .line 21
    .line 22
    .line 23
    move-result v0

    .line 24
    const/16 v2, 0x73

    .line 25
    .line 26
    if-eq v0, v2, :cond_10

    .line 27
    .line 28
    invoke-virtual {p1}, Lojj;->g()Lqey;

    .line 29
    .line 30
    .line 31
    move-result-object v0

    .line 32
    const/4 v2, 0x0

    .line 33
    if-eqz v0, :cond_1

    .line 34
    .line 35
    invoke-virtual {p1}, Lojj;->a()I

    .line 36
    .line 37
    .line 38
    move-result v3

    .line 39
    invoke-direct {p0}, Lnzy;->i()Z

    .line 40
    .line 41
    .line 42
    move-result v4

    .line 43
    if-eqz v4, :cond_0

    .line 44
    .line 45
    const/16 v4, 0x3e

    .line 46
    .line 47
    if-ne v3, v4, :cond_0

    .line 48
    .line 49
    move v3, v4

    .line 50
    move v4, v1

    .line 51
    goto :goto_0

    .line 52
    :cond_0
    move v4, v2

    .line 53
    :goto_0
    const/16 v5, -0x279e

    .line 54
    .line 55
    if-eq v3, v5, :cond_b

    .line 56
    .line 57
    if-eqz v4, :cond_1

    .line 58
    .line 59
    move v4, v1

    .line 60
    goto/16 :goto_5

    .line 61
    .line 62
    :cond_1
    invoke-virtual {p1}, Lojj;->g()Lqey;

    .line 63
    .line 64
    .line 65
    move-result-object v0

    .line 66
    if-eqz v0, :cond_3

    .line 67
    .line 68
    iget-object v3, p1, Lojj;->a:Lqdz;

    .line 69
    .line 70
    sget-object v4, Lqdz;->a:Lqdz;

    .line 71
    .line 72
    if-ne v3, v4, :cond_3

    .line 73
    .line 74
    invoke-direct {p0}, Lnzy;->i()Z

    .line 75
    .line 76
    .line 77
    move-result v3

    .line 78
    if-eqz v3, :cond_3

    .line 79
    .line 80
    iget v0, v0, Lqey;->c:I

    .line 81
    .line 82
    const/16 v3, -0x2795

    .line 83
    .line 84
    if-eq v0, v3, :cond_2

    .line 85
    .line 86
    const/16 v3, 0x43

    .line 87
    .line 88
    if-ne v0, v3, :cond_3

    .line 89
    .line 90
    iget-object p1, p0, Lnzy;->b:Ljava/util/ArrayDeque;

    .line 91
    .line 92
    invoke-virtual {p1}, Ljava/util/ArrayDeque;->removeLast()Ljava/lang/Object;

    .line 93
    .line 94
    .line 95
    goto :goto_1

    .line 96
    :cond_2
    iget-object p1, p0, Lnzy;->b:Ljava/util/ArrayDeque;

    .line 97
    .line 98
    invoke-virtual {p1}, Ljava/util/ArrayDeque;->clear()V

    .line 99
    .line 100
    .line 101
    :goto_1
    iget-object p1, p0, Lnzy;->a:Lozo;

    .line 102
    .line 103
    invoke-direct {p0}, Lnzy;->h()Ljava/lang/String;

    .line 104
    .line 105
    .line 106
    move-result-object v0

    .line 107
    invoke-interface {p1, v0}, Lozo;->e(Ljava/lang/String;)V

    .line 108
    .line 109
    .line 110
    iget-object v0, p0, Lnzy;->b:Ljava/util/ArrayDeque;

    .line 111
    .line 112
    invoke-virtual {v0}, Ljava/util/ArrayDeque;->isEmpty()Z

    .line 113
    .line 114
    .line 115
    move-result v0

    .line 116
    if-eqz v0, :cond_10

    .line 117
    .line 118
    invoke-interface {p1, p0}, Lozo;->d(Lozp;)V

    .line 119
    .line 120
    .line 121
    return v1

    .line 122
    :cond_3
    invoke-virtual {p1}, Lojj;->g()Lqey;

    .line 123
    .line 124
    .line 125
    move-result-object v0

    .line 126
    if-eqz v0, :cond_7

    .line 127
    .line 128
    invoke-direct {p0}, Lnzy;->i()Z

    .line 129
    .line 130
    .line 131
    move-result v1

    .line 132
    if-eqz v1, :cond_7

    .line 133
    .line 134
    invoke-virtual {p1}, Lojj;->k()Z

    .line 135
    .line 136
    .line 137
    move-result v1

    .line 138
    if-eqz v1, :cond_4

    .line 139
    .line 140
    invoke-virtual {p1}, Lojj;->g()Lqey;

    .line 141
    .line 142
    .line 143
    move-result-object v1

    .line 144
    if-eqz v1, :cond_7

    .line 145
    .line 146
    iget-object v1, v1, Lqey;->e:Ljava/lang/Object;

    .line 147
    .line 148
    check-cast v1, Ljava/lang/String;

    .line 149
    .line 150
    invoke-static {v1}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 151
    .line 152
    .line 153
    move-result v1

    .line 154
    if-nez v1, :cond_7

    .line 155
    .line 156
    goto :goto_2

    .line 157
    :cond_4
    invoke-virtual {p1}, Lojj;->a()I

    .line 158
    .line 159
    .line 160
    move-result v1

    .line 161
    sget-object v3, Lqfa;->a:Lqez;

    .line 162
    .line 163
    invoke-static {v1}, Lqez;->e(I)Z

    .line 164
    .line 165
    .line 166
    move-result v1

    .line 167
    if-eqz v1, :cond_7

    .line 168
    .line 169
    :goto_2
    invoke-static {v0}, Lnzy;->g(Lqey;)C

    .line 170
    .line 171
    .line 172
    move-result v1

    .line 173
    move v3, v1

    .line 174
    :goto_3
    invoke-direct {p0}, Lnzy;->i()Z

    .line 175
    .line 176
    .line 177
    move-result v4

    .line 178
    if-eqz v4, :cond_5

    .line 179
    .line 180
    iget-object v4, p0, Lnzy;->b:Ljava/util/ArrayDeque;

    .line 181
    .line 182
    invoke-virtual {v4}, Ljava/util/ArrayDeque;->getLast()Ljava/lang/Object;

    .line 183
    .line 184
    .line 185
    move-result-object v5

    .line 186
    check-cast v5, Ljava/lang/Character;

    .line 187
    .line 188
    invoke-virtual {v5}, Ljava/lang/Character;->charValue()C

    .line 189
    .line 190
    .line 191
    move-result v5

    .line 192
    invoke-static {v5, v3}, Landroid/view/KeyCharacterMap;->getDeadChar(II)I

    .line 193
    .line 194
    .line 195
    move-result v5

    .line 196
    if-eqz v5, :cond_5

    .line 197
    .line 198
    int-to-char v3, v5

    .line 199
    invoke-virtual {v4}, Ljava/util/ArrayDeque;->removeLast()Ljava/lang/Object;

    .line 200
    .line 201
    .line 202
    goto :goto_3

    .line 203
    :cond_5
    invoke-direct {p0}, Lnzy;->i()Z

    .line 204
    .line 205
    .line 206
    move-result v4

    .line 207
    if-eqz v4, :cond_6

    .line 208
    .line 209
    iget-object v4, p0, Lnzy;->a:Lozo;

    .line 210
    .line 211
    invoke-direct {p0}, Lnzy;->h()Ljava/lang/String;

    .line 212
    .line 213
    .line 214
    move-result-object v5

    .line 215
    invoke-interface {v4, v5}, Lozo;->b(Ljava/lang/String;)V

    .line 216
    .line 217
    .line 218
    iget-object v4, p0, Lnzy;->b:Ljava/util/ArrayDeque;

    .line 219
    .line 220
    invoke-virtual {v4}, Ljava/util/ArrayDeque;->clear()V

    .line 221
    .line 222
    .line 223
    :cond_6
    if-eq v3, v1, :cond_7

    .line 224
    .line 225
    invoke-static {p1}, Lojj;->c(Lojj;)Lojj;

    .line 226
    .line 227
    .line 228
    move-result-object v1

    .line 229
    iget v4, v0, Lqey;->c:I

    .line 230
    .line 231
    iget-object v0, v0, Lqey;->d:Lqex;

    .line 232
    .line 233
    new-instance v5, Lqey;

    .line 234
    .line 235
    invoke-static {v3}, Ljava/lang/String;->valueOf(C)Ljava/lang/String;

    .line 236
    .line 237
    .line 238
    move-result-object v3

    .line 239
    const v6, 0x7fffffff

    .line 240
    .line 241
    .line 242
    invoke-direct {v5, v4, v0, v3, v6}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 243
    .line 244
    .line 245
    invoke-virtual {v1, v5}, Lojj;->o(Lqey;)V

    .line 246
    .line 247
    .line 248
    goto :goto_4

    .line 249
    :cond_7
    move-object v1, p1

    .line 250
    :goto_4
    if-eq v1, p1, :cond_8

    .line 251
    .line 252
    iget-object p1, p0, Lnzy;->a:Lozo;

    .line 253
    .line 254
    invoke-interface {p1, v1}, Lozo;->f(Lojj;)Z

    .line 255
    .line 256
    .line 257
    move-result v1

    .line 258
    invoke-interface {p1, p0}, Lozo;->d(Lozp;)V

    .line 259
    .line 260
    .line 261
    return v1

    .line 262
    :cond_8
    iget-wide v0, p1, Lojj;->j:J

    .line 263
    .line 264
    const-wide/16 v3, 0x0

    .line 265
    .line 266
    cmp-long p1, v0, v3

    .line 267
    .line 268
    if-lez p1, :cond_a

    .line 269
    .line 270
    invoke-direct {p0}, Lnzy;->i()Z

    .line 271
    .line 272
    .line 273
    move-result p1

    .line 274
    if-eqz p1, :cond_9

    .line 275
    .line 276
    iget-object p1, p0, Lnzy;->a:Lozo;

    .line 277
    .line 278
    invoke-direct {p0}, Lnzy;->h()Ljava/lang/String;

    .line 279
    .line 280
    .line 281
    move-result-object v0

    .line 282
    invoke-interface {p1, v0}, Lozo;->b(Ljava/lang/String;)V

    .line 283
    .line 284
    .line 285
    :cond_9
    iget-object p1, p0, Lnzy;->b:Ljava/util/ArrayDeque;

    .line 286
    .line 287
    invoke-virtual {p1}, Ljava/util/ArrayDeque;->clear()V

    .line 288
    .line 289
    .line 290
    iget-object p1, p0, Lnzy;->a:Lozo;

    .line 291
    .line 292
    invoke-interface {p1, p0}, Lozo;->d(Lozp;)V

    .line 293
    .line 294
    .line 295
    :cond_a
    move v1, v2

    .line 296
    goto :goto_6

    .line 297
    :cond_b
    :goto_5
    invoke-static {v0}, Lnzy;->g(Lqey;)C

    .line 298
    .line 299
    .line 300
    move-result p1

    .line 301
    invoke-direct {p0}, Lnzy;->i()Z

    .line 302
    .line 303
    .line 304
    move-result v0

    .line 305
    if-eqz v0, :cond_c

    .line 306
    .line 307
    iget-object v0, p0, Lnzy;->b:Ljava/util/ArrayDeque;

    .line 308
    .line 309
    invoke-virtual {v0}, Ljava/util/ArrayDeque;->getLast()Ljava/lang/Object;

    .line 310
    .line 311
    .line 312
    move-result-object v0

    .line 313
    check-cast v0, Ljava/lang/Character;

    .line 314
    .line 315
    invoke-virtual {v0}, Ljava/lang/Character;->charValue()C

    .line 316
    .line 317
    .line 318
    move-result v0

    .line 319
    if-eq p1, v0, :cond_f

    .line 320
    .line 321
    :cond_c
    if-nez v4, :cond_f

    .line 322
    .line 323
    iget-object v0, p0, Lnzy;->b:Ljava/util/ArrayDeque;

    .line 324
    .line 325
    invoke-virtual {v0}, Ljava/util/ArrayDeque;->size()I

    .line 326
    .line 327
    .line 328
    move-result v2

    .line 329
    const/4 v3, 0x2

    .line 330
    if-lt v2, v3, :cond_d

    .line 331
    .line 332
    iget-object v2, p0, Lnzy;->a:Lozo;

    .line 333
    .line 334
    invoke-virtual {v0}, Ljava/util/ArrayDeque;->removeFirst()Ljava/lang/Object;

    .line 335
    .line 336
    .line 337
    move-result-object v3

    .line 338
    check-cast v3, Ljava/lang/Character;

    .line 339
    .line 340
    invoke-virtual {v3}, Ljava/lang/Character;->toString()Ljava/lang/String;

    .line 341
    .line 342
    .line 343
    move-result-object v3

    .line 344
    invoke-interface {v2, v3}, Lozo;->b(Ljava/lang/String;)V

    .line 345
    .line 346
    .line 347
    :cond_d
    invoke-virtual {v0}, Ljava/util/ArrayDeque;->isEmpty()Z

    .line 348
    .line 349
    .line 350
    move-result v2

    .line 351
    if-eqz v2, :cond_e

    .line 352
    .line 353
    iget-object v2, p0, Lnzy;->a:Lozo;

    .line 354
    .line 355
    invoke-interface {v2}, Lozo;->a()V

    .line 356
    .line 357
    .line 358
    :cond_e
    invoke-static {p1}, Ljava/lang/Character;->valueOf(C)Ljava/lang/Character;

    .line 359
    .line 360
    .line 361
    move-result-object p1

    .line 362
    invoke-virtual {v0, p1}, Ljava/util/ArrayDeque;->addLast(Ljava/lang/Object;)V

    .line 363
    .line 364
    .line 365
    iget-object p1, p0, Lnzy;->a:Lozo;

    .line 366
    .line 367
    invoke-direct {p0}, Lnzy;->h()Ljava/lang/String;

    .line 368
    .line 369
    .line 370
    move-result-object p0

    .line 371
    invoke-interface {p1, p0}, Lozo;->e(Ljava/lang/String;)V

    .line 372
    .line 373
    .line 374
    goto :goto_6

    .line 375
    :cond_f
    iget-object p1, p0, Lnzy;->a:Lozo;

    .line 376
    .line 377
    invoke-direct {p0}, Lnzy;->h()Ljava/lang/String;

    .line 378
    .line 379
    .line 380
    move-result-object v0

    .line 381
    invoke-interface {p1, v0}, Lozo;->b(Ljava/lang/String;)V

    .line 382
    .line 383
    .line 384
    invoke-interface {p1, p0}, Lozo;->d(Lozp;)V

    .line 385
    .line 386
    .line 387
    iget-object p0, p0, Lnzy;->b:Ljava/util/ArrayDeque;

    .line 388
    .line 389
    invoke-virtual {p0}, Ljava/util/ArrayDeque;->clear()V

    .line 390
    .line 391
    .line 392
    :cond_10
    :goto_6
    return v1
.end method

.method public final ib()Z
    .locals 0

    .line 1
    iget-object p0, p0, Lnzy;->b:Ljava/util/ArrayDeque;

    .line 2
    .line 3
    invoke-virtual {p0}, Ljava/util/ArrayDeque;->isEmpty()Z

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    if-nez p0, :cond_0

    .line 8
    .line 9
    const/4 p0, 0x1

    .line 10
    goto :goto_0

    .line 11
    :cond_0
    const/4 p0, 0x0

    .line 12
    :goto_0
    return p0
.end method

.method public final ic(Lojj;)Z
    .locals 1

    .line 1
    invoke-virtual {p1}, Lojj;->a()I

    .line 2
    .line 3
    .line 4
    move-result p1

    .line 5
    const/16 v0, -0x279e

    .line 6
    .line 7
    if-eq p1, v0, :cond_0

    .line 8
    .line 9
    invoke-direct {p0}, Lnzy;->i()Z

    .line 10
    .line 11
    .line 12
    move-result p0

    .line 13
    if-nez p0, :cond_0

    .line 14
    .line 15
    const/4 p0, 0x0

    .line 16
    goto :goto_0

    .line 17
    :cond_0
    const/4 p0, 0x1

    .line 18
    :goto_0
    return p0
.end method

.method public final synthetic id(Lojj;)Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method
