.class public final Lzzj;
.super Ljava/lang/Object;
.source "PG"


# direct methods
.method public static a(I)I
    .locals 1

    .line 1
    if-eqz p0, :cond_1

    .line 2
    .line 3
    const/4 v0, 0x2

    .line 4
    if-eq p0, v0, :cond_0

    .line 5
    .line 6
    const/4 p0, 0x0

    .line 7
    goto :goto_0

    .line 8
    :cond_0
    const/4 p0, 0x3

    .line 9
    goto :goto_0

    .line 10
    :cond_1
    const/4 p0, 0x1

    .line 11
    :goto_0
    return p0
.end method

.method public static final b(Ljava/lang/String;IIZ)I
    .locals 4

    .line 1
    :goto_0
    if-ge p1, p2, :cond_6

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Ljava/lang/String;->charAt(I)C

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    const/16 v1, 0x20

    .line 8
    .line 9
    const/4 v2, 0x1

    .line 10
    if-ge v0, v1, :cond_0

    .line 11
    .line 12
    const/16 v1, 0x9

    .line 13
    .line 14
    if-ne v0, v1, :cond_4

    .line 15
    .line 16
    move v0, v1

    .line 17
    :cond_0
    const/16 v1, 0x7f

    .line 18
    .line 19
    if-ge v0, v1, :cond_4

    .line 20
    .line 21
    const/16 v1, 0x30

    .line 22
    .line 23
    const/16 v3, 0x3a

    .line 24
    .line 25
    if-lt v0, v1, :cond_1

    .line 26
    .line 27
    if-lt v0, v3, :cond_4

    .line 28
    .line 29
    :cond_1
    const/16 v1, 0x61

    .line 30
    .line 31
    if-lt v0, v1, :cond_2

    .line 32
    .line 33
    const/16 v1, 0x7b

    .line 34
    .line 35
    if-lt v0, v1, :cond_4

    .line 36
    .line 37
    :cond_2
    const/16 v1, 0x41

    .line 38
    .line 39
    if-lt v0, v1, :cond_3

    .line 40
    .line 41
    const/16 v1, 0x5b

    .line 42
    .line 43
    if-lt v0, v1, :cond_4

    .line 44
    .line 45
    :cond_3
    if-eq v0, v3, :cond_4

    .line 46
    .line 47
    const/4 v0, 0x0

    .line 48
    goto :goto_1

    .line 49
    :cond_4
    move v0, v2

    .line 50
    :goto_1
    xor-int/2addr v2, p3

    .line 51
    if-ne v0, v2, :cond_5

    .line 52
    .line 53
    move p2, p1

    .line 54
    goto :goto_2

    .line 55
    :cond_5
    add-int/lit8 p1, p1, 0x1

    .line 56
    .line 57
    goto :goto_0

    .line 58
    :cond_6
    :goto_2
    return p2
.end method

.method public static final c(Ladss;)Ljava/lang/String;
    .locals 1

    .line 1
    sget-object v0, Ladzj;->a:Ladzj;

    .line 2
    .line 3
    iget-object p0, p0, Ladss;->e:Ljava/lang/String;

    .line 4
    .line 5
    invoke-static {p0}, Ladzx;->f(Ljava/lang/String;)Ladzj;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    const-string v0, "MD5"

    .line 10
    .line 11
    invoke-virtual {p0, v0}, Ladzj;->j(Ljava/lang/String;)Ladzj;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    invoke-virtual {p0}, Ladzj;->g()Ljava/lang/String;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    return-object p0
.end method

.method public static final d(Ladzi;)I
    .locals 23

    .line 1
    :try_start_0
    move-object/from16 v0, p0

    .line 2
    .line 3
    check-cast v0, Laeai;

    .line 4
    .line 5
    const-wide/16 v1, 0x1

    .line 6
    .line 7
    invoke-virtual {v0, v1, v2}, Laeai;->A(J)V

    .line 8
    .line 9
    .line 10
    const-wide/16 v3, 0x0

    .line 11
    .line 12
    move-wide v5, v3

    .line 13
    :goto_0
    add-long v7, v5, v1

    .line 14
    .line 15
    move-object/from16 v0, p0

    .line 16
    .line 17
    check-cast v0, Laeai;

    .line 18
    .line 19
    invoke-virtual {v0, v7, v8}, Laeai;->D(J)Z

    .line 20
    .line 21
    .line 22
    move-result v0

    .line 23
    const/16 v7, 0x2d

    .line 24
    .line 25
    const/16 v8, 0x39

    .line 26
    .line 27
    const/16 v9, 0x30

    .line 28
    .line 29
    if-eqz v0, :cond_3

    .line 30
    .line 31
    move-object/from16 v0, p0

    .line 32
    .line 33
    check-cast v0, Laeai;

    .line 34
    .line 35
    iget-object v0, v0, Laeai;->b:Ladzg;

    .line 36
    .line 37
    invoke-virtual {v0, v5, v6}, Ladzg;->c(J)B

    .line 38
    .line 39
    .line 40
    move-result v0

    .line 41
    if-lt v0, v9, :cond_0

    .line 42
    .line 43
    if-le v0, v8, :cond_1

    .line 44
    .line 45
    :cond_0
    cmp-long v10, v5, v3

    .line 46
    .line 47
    if-nez v10, :cond_2

    .line 48
    .line 49
    move-wide v5, v3

    .line 50
    if-ne v0, v7, :cond_2

    .line 51
    .line 52
    :cond_1
    add-long/2addr v5, v1

    .line 53
    goto :goto_0

    .line 54
    :cond_2
    cmp-long v1, v5, v3

    .line 55
    .line 56
    if-nez v1, :cond_3

    .line 57
    .line 58
    new-instance v1, Ljava/lang/NumberFormatException;

    .line 59
    .line 60
    const/16 v2, 0x10

    .line 61
    .line 62
    invoke-static {v0, v2}, Ljava/lang/Integer;->toString(II)Ljava/lang/String;

    .line 63
    .line 64
    .line 65
    move-result-object v0

    .line 66
    const-string v2, "toString(...)"

    .line 67
    .line 68
    invoke-static {v0, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 69
    .line 70
    .line 71
    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 72
    .line 73
    .line 74
    move-result-object v0

    .line 75
    const-string v2, "Expected a digit or \'-\' but was 0x"

    .line 76
    .line 77
    invoke-virtual {v2, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 78
    .line 79
    .line 80
    move-result-object v0

    .line 81
    invoke-direct {v1, v0}, Ljava/lang/NumberFormatException;-><init>(Ljava/lang/String;)V

    .line 82
    .line 83
    .line 84
    throw v1

    .line 85
    :cond_3
    move-object/from16 v0, p0

    .line 86
    .line 87
    check-cast v0, Laeai;

    .line 88
    .line 89
    iget-object v0, v0, Laeai;->b:Ladzg;

    .line 90
    .line 91
    iget-wide v1, v0, Ladzg;->b:J

    .line 92
    .line 93
    cmp-long v1, v1, v3

    .line 94
    .line 95
    if-eqz v1, :cond_12

    .line 96
    .line 97
    const-wide/16 v5, -0x7

    .line 98
    .line 99
    move-wide v10, v3

    .line 100
    const/4 v2, 0x0

    .line 101
    const/4 v12, 0x0

    .line 102
    const/4 v13, 0x0

    .line 103
    :goto_1
    iget-object v14, v0, Ladzg;->a:Laeaj;

    .line 104
    .line 105
    invoke-static {v14}, Lacyo;->c(Ljava/lang/Object;)V

    .line 106
    .line 107
    .line 108
    iget-object v15, v14, Laeaj;->a:[B

    .line 109
    .line 110
    iget v1, v14, Laeaj;->b:I

    .line 111
    .line 112
    move-wide/from16 v16, v3

    .line 113
    .line 114
    iget v3, v14, Laeaj;->c:I

    .line 115
    .line 116
    :goto_2
    if-ge v1, v3, :cond_9

    .line 117
    .line 118
    const/16 v18, 0x1

    .line 119
    .line 120
    aget-byte v4, v15, v1

    .line 121
    .line 122
    if-lt v4, v9, :cond_7

    .line 123
    .line 124
    if-gt v4, v8, :cond_7

    .line 125
    .line 126
    rsub-int/lit8 v8, v4, 0x30

    .line 127
    .line 128
    const-wide v19, -0xcccccccccccccccL

    .line 129
    .line 130
    .line 131
    .line 132
    .line 133
    cmp-long v19, v10, v19

    .line 134
    .line 135
    if-ltz v19, :cond_5

    .line 136
    .line 137
    int-to-long v7, v8

    .line 138
    if-nez v19, :cond_4

    .line 139
    .line 140
    cmp-long v19, v7, v5

    .line 141
    .line 142
    if-ltz v19, :cond_5

    .line 143
    .line 144
    :cond_4
    const-wide/16 v21, 0xa

    .line 145
    .line 146
    mul-long v10, v10, v21

    .line 147
    .line 148
    add-long/2addr v10, v7

    .line 149
    const/16 v7, 0x2d

    .line 150
    .line 151
    goto :goto_3

    .line 152
    :cond_5
    new-instance v0, Ladzg;

    .line 153
    .line 154
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 155
    .line 156
    .line 157
    invoke-virtual {v0, v10, v11}, Ladzg;->Y(J)V

    .line 158
    .line 159
    .line 160
    invoke-virtual {v0, v4}, Ladzg;->N(I)V

    .line 161
    .line 162
    .line 163
    if-nez v13, :cond_6

    .line 164
    .line 165
    invoke-virtual {v0}, Ladzg;->d()B

    .line 166
    .line 167
    .line 168
    :cond_6
    new-instance v1, Ljava/lang/NumberFormatException;

    .line 169
    .line 170
    invoke-virtual {v0}, Ladzg;->p()Ljava/lang/String;

    .line 171
    .line 172
    .line 173
    move-result-object v0

    .line 174
    const-string v2, "Number too large: "

    .line 175
    .line 176
    invoke-virtual {v2, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 177
    .line 178
    .line 179
    move-result-object v0

    .line 180
    invoke-direct {v1, v0}, Ljava/lang/NumberFormatException;-><init>(Ljava/lang/String;)V

    .line 181
    .line 182
    .line 183
    throw v1

    .line 184
    :cond_7
    if-ne v4, v7, :cond_8

    .line 185
    .line 186
    if-nez v2, :cond_8

    .line 187
    .line 188
    const-wide/16 v19, -0x1

    .line 189
    .line 190
    add-long v5, v5, v19

    .line 191
    .line 192
    move/from16 v13, v18

    .line 193
    .line 194
    const/4 v2, 0x0

    .line 195
    :goto_3
    add-int/lit8 v2, v2, 0x1

    .line 196
    .line 197
    add-int/lit8 v1, v1, 0x1

    .line 198
    .line 199
    const/16 v8, 0x39

    .line 200
    .line 201
    goto :goto_2

    .line 202
    :cond_8
    move/from16 v12, v18

    .line 203
    .line 204
    goto :goto_4

    .line 205
    :cond_9
    const/16 v18, 0x1

    .line 206
    .line 207
    :goto_4
    if-ne v1, v3, :cond_a

    .line 208
    .line 209
    invoke-virtual {v14}, Laeaj;->a()Laeaj;

    .line 210
    .line 211
    .line 212
    move-result-object v1

    .line 213
    iput-object v1, v0, Ladzg;->a:Laeaj;

    .line 214
    .line 215
    invoke-static {v14}, Laeak;->b(Laeaj;)V

    .line 216
    .line 217
    .line 218
    goto :goto_5

    .line 219
    :cond_a
    iput v1, v14, Laeaj;->b:I

    .line 220
    .line 221
    :goto_5
    if-nez v12, :cond_b

    .line 222
    .line 223
    iget-object v1, v0, Ladzg;->a:Laeaj;

    .line 224
    .line 225
    if-eqz v1, :cond_b

    .line 226
    .line 227
    move-wide/from16 v3, v16

    .line 228
    .line 229
    const/16 v8, 0x39

    .line 230
    .line 231
    goto :goto_1

    .line 232
    :cond_b
    iget-wide v3, v0, Ladzg;->b:J

    .line 233
    .line 234
    int-to-long v5, v2

    .line 235
    sub-long/2addr v3, v5

    .line 236
    iput-wide v3, v0, Ladzg;->b:J

    .line 237
    .line 238
    move/from16 v1, v18

    .line 239
    .line 240
    if-eq v1, v13, :cond_c

    .line 241
    .line 242
    move v5, v1

    .line 243
    goto :goto_6

    .line 244
    :cond_c
    const/4 v5, 0x2

    .line 245
    :goto_6
    if-ge v2, v5, :cond_f

    .line 246
    .line 247
    cmp-long v2, v3, v16

    .line 248
    .line 249
    if-eqz v2, :cond_e

    .line 250
    .line 251
    const-string v2, "Expected a digit or \'-\'"

    .line 252
    .line 253
    const-string v3, "Expected a digit"

    .line 254
    .line 255
    if-ne v1, v13, :cond_d

    .line 256
    .line 257
    move-object v2, v3

    .line 258
    :cond_d
    new-instance v1, Ljava/lang/NumberFormatException;

    .line 259
    .line 260
    move-wide/from16 v3, v16

    .line 261
    .line 262
    invoke-virtual {v0, v3, v4}, Ladzg;->c(J)B

    .line 263
    .line 264
    .line 265
    move-result v0

    .line 266
    invoke-static {v0}, Ladzx;->i(B)Ljava/lang/String;

    .line 267
    .line 268
    .line 269
    move-result-object v0

    .line 270
    new-instance v3, Ljava/lang/StringBuilder;

    .line 271
    .line 272
    invoke-direct {v3}, Ljava/lang/StringBuilder;-><init>()V

    .line 273
    .line 274
    .line 275
    invoke-virtual {v3, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 276
    .line 277
    .line 278
    const-string v2, " but was 0x"

    .line 279
    .line 280
    invoke-virtual {v3, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 281
    .line 282
    .line 283
    invoke-virtual {v3, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 284
    .line 285
    .line 286
    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 287
    .line 288
    .line 289
    move-result-object v0

    .line 290
    invoke-direct {v1, v0}, Ljava/lang/NumberFormatException;-><init>(Ljava/lang/String;)V

    .line 291
    .line 292
    .line 293
    throw v1

    .line 294
    :cond_e
    new-instance v0, Ljava/io/EOFException;

    .line 295
    .line 296
    invoke-direct {v0}, Ljava/io/EOFException;-><init>()V

    .line 297
    .line 298
    .line 299
    throw v0

    .line 300
    :cond_f
    if-nez v13, :cond_10

    .line 301
    .line 302
    neg-long v10, v10

    .line 303
    :cond_10
    move-object/from16 v0, p0

    .line 304
    .line 305
    check-cast v0, Laeai;

    .line 306
    .line 307
    const-wide v1, 0x7fffffffffffffffL

    .line 308
    .line 309
    .line 310
    .line 311
    .line 312
    invoke-virtual {v0, v1, v2}, Laeai;->r(J)Ljava/lang/String;

    .line 313
    .line 314
    .line 315
    move-result-object v0

    .line 316
    const-wide/16 v16, 0x0

    .line 317
    .line 318
    cmp-long v1, v10, v16

    .line 319
    .line 320
    if-ltz v1, :cond_11

    .line 321
    .line 322
    const-wide/32 v1, 0x7fffffff

    .line 323
    .line 324
    .line 325
    cmp-long v1, v10, v1

    .line 326
    .line 327
    if-gtz v1, :cond_11

    .line 328
    .line 329
    invoke-interface {v0}, Ljava/lang/CharSequence;->length()I

    .line 330
    .line 331
    .line 332
    move-result v1

    .line 333
    if-gtz v1, :cond_11

    .line 334
    .line 335
    long-to-int v0, v10

    .line 336
    return v0

    .line 337
    :cond_11
    new-instance v1, Ljava/io/IOException;

    .line 338
    .line 339
    new-instance v2, Ljava/lang/StringBuilder;

    .line 340
    .line 341
    invoke-direct {v2}, Ljava/lang/StringBuilder;-><init>()V

    .line 342
    .line 343
    .line 344
    const-string v3, "expected an int but was \""

    .line 345
    .line 346
    invoke-virtual {v2, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 347
    .line 348
    .line 349
    invoke-virtual {v2, v10, v11}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    .line 350
    .line 351
    .line 352
    invoke-virtual {v2, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 353
    .line 354
    .line 355
    const/16 v0, 0x22

    .line 356
    .line 357
    invoke-virtual {v2, v0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 358
    .line 359
    .line 360
    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 361
    .line 362
    .line 363
    move-result-object v0

    .line 364
    invoke-direct {v1, v0}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 365
    .line 366
    .line 367
    throw v1

    .line 368
    :cond_12
    new-instance v0, Ljava/io/EOFException;

    .line 369
    .line 370
    invoke-direct {v0}, Ljava/io/EOFException;-><init>()V

    .line 371
    .line 372
    .line 373
    throw v0
    :try_end_0
    .catch Ljava/lang/NumberFormatException; {:try_start_0 .. :try_end_0} :catch_0

    .line 374
    :catch_0
    move-exception v0

    .line 375
    new-instance v1, Ljava/io/IOException;

    .line 376
    .line 377
    invoke-virtual {v0}, Ljava/lang/NumberFormatException;->getMessage()Ljava/lang/String;

    .line 378
    .line 379
    .line 380
    move-result-object v0

    .line 381
    invoke-direct {v1, v0}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 382
    .line 383
    .line 384
    throw v1
.end method

.method public static final e(Ladsq;)Ljava/util/Set;
    .locals 7

    .line 1
    invoke-virtual {p0}, Ladsq;->a()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, 0x0

    .line 6
    const/4 v2, 0x0

    .line 7
    move v3, v1

    .line 8
    :goto_0
    if-ge v3, v0, :cond_2

    .line 9
    .line 10
    invoke-static {p0, v3}, Ladcl;->C(Ladsq;I)Ljava/lang/String;

    .line 11
    .line 12
    .line 13
    move-result-object v4

    .line 14
    const-string v5, "Vary"

    .line 15
    .line 16
    invoke-static {v5, v4}, Lacyo;->aq(Ljava/lang/String;Ljava/lang/String;)Z

    .line 17
    .line 18
    .line 19
    move-result v4

    .line 20
    if-eqz v4, :cond_1

    .line 21
    .line 22
    invoke-static {p0, v3}, Ladcl;->D(Ladsq;I)Ljava/lang/String;

    .line 23
    .line 24
    .line 25
    move-result-object v4

    .line 26
    if-nez v2, :cond_0

    .line 27
    .line 28
    new-instance v2, Ljava/util/TreeSet;

    .line 29
    .line 30
    invoke-static {}, Lacyo;->ar()Ljava/util/Comparator;

    .line 31
    .line 32
    .line 33
    move-result-object v5

    .line 34
    invoke-direct {v2, v5}, Ljava/util/TreeSet;-><init>(Ljava/util/Comparator;)V

    .line 35
    .line 36
    .line 37
    :cond_0
    const/4 v5, 0x1

    .line 38
    new-array v5, v5, [C

    .line 39
    .line 40
    const/16 v6, 0x2c

    .line 41
    .line 42
    aput-char v6, v5, v1

    .line 43
    .line 44
    invoke-static {v4, v5, v1}, Lacyo;->aw(Ljava/lang/CharSequence;[CI)Ljava/util/List;

    .line 45
    .line 46
    .line 47
    move-result-object v4

    .line 48
    invoke-interface {v4}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 49
    .line 50
    .line 51
    move-result-object v4

    .line 52
    :goto_1
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    .line 53
    .line 54
    .line 55
    move-result v5

    .line 56
    if-eqz v5, :cond_1

    .line 57
    .line 58
    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 59
    .line 60
    .line 61
    move-result-object v5

    .line 62
    check-cast v5, Ljava/lang/String;

    .line 63
    .line 64
    invoke-static {v5}, Lacyo;->ac(Ljava/lang/CharSequence;)Ljava/lang/CharSequence;

    .line 65
    .line 66
    .line 67
    move-result-object v5

    .line 68
    invoke-virtual {v5}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 69
    .line 70
    .line 71
    move-result-object v5

    .line 72
    invoke-interface {v2, v5}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 73
    .line 74
    .line 75
    goto :goto_1

    .line 76
    :cond_1
    add-int/lit8 v3, v3, 0x1

    .line 77
    .line 78
    goto :goto_0

    .line 79
    :cond_2
    if-nez v2, :cond_3

    .line 80
    .line 81
    sget-object v2, Lacuq;->a:Lacuq;

    .line 82
    .line 83
    :cond_3
    return-object v2
.end method
