.class public final Lqhc;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Landroid/os/Parcelable;


# instance fields
.field public final a:[J

.field public final b:[Lqfm;

.field public final c:J

.field private transient d:Lbah;


# direct methods
.method public constructor <init>([J[Lqfm;J)V
    .locals 1

    .line 1
    if-nez p1, :cond_0

    .line 2
    .line 3
    const-string v0, "states"

    .line 4
    .line 5
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 9
    .line 10
    .line 11
    iput-object p1, p0, Lqhc;->a:[J

    .line 12
    .line 13
    iput-object p2, p0, Lqhc;->b:[Lqfm;

    .line 14
    .line 15
    iput-wide p3, p0, Lqhc;->c:J

    .line 16
    .line 17
    return-void
.end method

.method private final c(JZ)Lqhb;
    .locals 27

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    move-wide/from16 v2, p1

    .line 4
    .line 5
    iget-object v0, v1, Lqhc;->b:[Lqfm;

    .line 6
    .line 7
    array-length v4, v0

    .line 8
    if-eqz v4, :cond_17

    .line 9
    .line 10
    iget-object v4, v1, Lqhc;->a:[J

    .line 11
    .line 12
    array-length v6, v4

    .line 13
    add-int/lit8 v6, v6, -0x1

    .line 14
    .line 15
    if-ltz v6, :cond_17

    .line 16
    .line 17
    const-wide/16 v10, 0x0

    .line 18
    .line 19
    const-wide/16 v12, 0x0

    .line 20
    .line 21
    const/4 v14, 0x0

    .line 22
    :goto_0
    add-int/lit8 v15, v6, -0x1

    .line 23
    .line 24
    aget-wide v16, v4, v6

    .line 25
    .line 26
    and-long v18, v2, v16

    .line 27
    .line 28
    cmp-long v18, v18, v16

    .line 29
    .line 30
    if-nez v18, :cond_16

    .line 31
    .line 32
    aget-object v5, v0, v6

    .line 33
    .line 34
    if-eqz v5, :cond_16

    .line 35
    .line 36
    const-wide/16 v19, 0x0

    .line 37
    .line 38
    instance-of v8, v5, Lqfl;

    .line 39
    .line 40
    const-wide/16 v21, 0x1

    .line 41
    .line 42
    if-eqz v8, :cond_0

    .line 43
    .line 44
    check-cast v5, Lqfl;

    .line 45
    .line 46
    iget-object v5, v5, Lqfl;->b:[J

    .line 47
    .line 48
    invoke-static {v2, v3, v5}, Lqev;->i(J[J)Z

    .line 49
    .line 50
    .line 51
    move-result v5

    .line 52
    if-nez v5, :cond_16

    .line 53
    .line 54
    shl-long v21, v21, v6

    .line 55
    .line 56
    or-long v12, v12, v16

    .line 57
    .line 58
    or-long v10, v10, v21

    .line 59
    .line 60
    goto/16 :goto_8

    .line 61
    .line 62
    :cond_0
    instance-of v8, v5, Lqfj;

    .line 63
    .line 64
    const/4 v9, 0x1

    .line 65
    if-eqz v8, :cond_1

    .line 66
    .line 67
    if-nez v14, :cond_16

    .line 68
    .line 69
    shl-long v21, v21, v6

    .line 70
    .line 71
    or-long v12, v12, v16

    .line 72
    .line 73
    or-long v10, v10, v21

    .line 74
    .line 75
    move v14, v9

    .line 76
    goto/16 :goto_8

    .line 77
    .line 78
    :cond_1
    instance-of v8, v5, Lqfk;

    .line 79
    .line 80
    if-eqz v8, :cond_16

    .line 81
    .line 82
    or-long v12, v12, v16

    .line 83
    .line 84
    if-eqz p3, :cond_2

    .line 85
    .line 86
    cmp-long v0, v2, v12

    .line 87
    .line 88
    if-nez v0, :cond_17

    .line 89
    .line 90
    :cond_2
    check-cast v5, Lqfk;

    .line 91
    .line 92
    iget-object v0, v5, Lqfk;->a:Ljava/lang/Object;

    .line 93
    .line 94
    if-eqz v0, :cond_17

    .line 95
    .line 96
    shl-long v4, v21, v6

    .line 97
    .line 98
    or-long/2addr v10, v4

    .line 99
    invoke-direct {v1}, Lqhc;->d()Z

    .line 100
    .line 101
    .line 102
    move-result v0

    .line 103
    if-eq v9, v0, :cond_3

    .line 104
    .line 105
    move-wide v14, v2

    .line 106
    goto :goto_1

    .line 107
    :cond_3
    move-wide v14, v10

    .line 108
    :goto_1
    monitor-enter p0

    .line 109
    :try_start_0
    iget-object v0, v1, Lqhc;->d:Lbah;

    .line 110
    .line 111
    if-eqz v0, :cond_4

    .line 112
    .line 113
    invoke-virtual {v0, v14, v15}, Lbah;->d(J)Ljava/lang/Object;

    .line 114
    .line 115
    .line 116
    move-result-object v0

    .line 117
    check-cast v0, Lqhb;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 118
    .line 119
    if-eqz v0, :cond_4

    .line 120
    .line 121
    monitor-exit p0

    .line 122
    move-object v5, v0

    .line 123
    return-object v5

    .line 124
    :cond_4
    :try_start_1
    iget-object v0, v1, Lqhc;->b:[Lqfm;

    .line 125
    .line 126
    aget-object v8, v0, v6

    .line 127
    .line 128
    if-eqz v8, :cond_5

    .line 129
    .line 130
    invoke-virtual {v8}, Lqfm;->a()Ljava/lang/Object;

    .line 131
    .line 132
    .line 133
    move-result-object v8

    .line 134
    goto :goto_2

    .line 135
    :cond_5
    const/4 v8, 0x0

    .line 136
    :goto_2
    if-eqz v8, :cond_15

    .line 137
    .line 138
    instance-of v7, v8, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

    .line 139
    .line 140
    move/from16 v17, v9

    .line 141
    .line 142
    const/16 v9, 0xa

    .line 143
    .line 144
    if-eqz v7, :cond_13

    .line 145
    .line 146
    invoke-direct {v1}, Lqhc;->d()Z

    .line 147
    .line 148
    .line 149
    move-result v7

    .line 150
    if-eqz v7, :cond_6

    .line 151
    .line 152
    cmp-long v4, v10, v4

    .line 153
    .line 154
    if-eqz v4, :cond_13

    .line 155
    .line 156
    :cond_6
    new-instance v4, Lacvd;

    .line 157
    .line 158
    invoke-direct {v4, v9}, Lacvd;-><init>(I)V

    .line 159
    .line 160
    .line 161
    add-int/lit8 v6, v6, 0x1

    .line 162
    .line 163
    iget-object v5, v1, Lqhc;->a:[J

    .line 164
    .line 165
    array-length v7, v5

    .line 166
    const/16 v18, 0x0

    .line 167
    .line 168
    :goto_3
    if-ge v6, v7, :cond_e

    .line 169
    .line 170
    invoke-direct {v1}, Lqhc;->d()Z

    .line 171
    .line 172
    .line 173
    move-result v23

    .line 174
    if-eqz v23, :cond_7

    .line 175
    .line 176
    shl-long v23, v21, v6

    .line 177
    .line 178
    and-long v23, v10, v23

    .line 179
    .line 180
    cmp-long v23, v23, v19

    .line 181
    .line 182
    if-eqz v23, :cond_c

    .line 183
    .line 184
    move-object/from16 v24, v0

    .line 185
    .line 186
    goto :goto_4

    .line 187
    :cond_7
    aget-wide v23, v5, v6

    .line 188
    .line 189
    and-long v25, v2, v23

    .line 190
    .line 191
    cmp-long v23, v25, v23

    .line 192
    .line 193
    if-nez v23, :cond_c

    .line 194
    .line 195
    aget-object v23, v0, v6

    .line 196
    .line 197
    invoke-static/range {v23 .. v23}, Lpjh;->co(Ljava/lang/Object;)I

    .line 198
    .line 199
    .line 200
    move-result v9

    .line 201
    if-eqz v9, :cond_8

    .line 202
    .line 203
    move-object/from16 v24, v0

    .line 204
    .line 205
    move/from16 v0, v17

    .line 206
    .line 207
    if-eq v9, v0, :cond_9

    .line 208
    .line 209
    move v2, v0

    .line 210
    goto :goto_5

    .line 211
    :cond_8
    move-object/from16 v24, v0

    .line 212
    .line 213
    move-object/from16 v0, v23

    .line 214
    .line 215
    check-cast v0, Lqfl;

    .line 216
    .line 217
    iget-object v0, v0, Lqfl;->b:[J

    .line 218
    .line 219
    invoke-static {v2, v3, v0}, Lqev;->i(J[J)Z

    .line 220
    .line 221
    .line 222
    move-result v0

    .line 223
    if-nez v0, :cond_b

    .line 224
    .line 225
    :cond_9
    :goto_4
    aget-object v0, v24, v6

    .line 226
    .line 227
    invoke-static {v0}, Lpjh;->co(Ljava/lang/Object;)I

    .line 228
    .line 229
    .line 230
    move-result v9

    .line 231
    if-eqz v9, :cond_a

    .line 232
    .line 233
    const/4 v2, 0x1

    .line 234
    if-ne v9, v2, :cond_d

    .line 235
    .line 236
    move-object/from16 v18, v0

    .line 237
    .line 238
    goto :goto_5

    .line 239
    :cond_a
    const/4 v2, 0x1

    .line 240
    invoke-interface {v4, v0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 241
    .line 242
    .line 243
    goto :goto_5

    .line 244
    :cond_b
    const/4 v2, 0x1

    .line 245
    goto :goto_5

    .line 246
    :cond_c
    move-object/from16 v24, v0

    .line 247
    .line 248
    move/from16 v2, v17

    .line 249
    .line 250
    :cond_d
    :goto_5
    add-int/lit8 v6, v6, 0x1

    .line 251
    .line 252
    move/from16 v17, v2

    .line 253
    .line 254
    move-object/from16 v0, v24

    .line 255
    .line 256
    move-wide/from16 v2, p1

    .line 257
    .line 258
    goto :goto_3

    .line 259
    :cond_e
    invoke-virtual {v4}, Lacvd;->f()Ljava/util/List;

    .line 260
    .line 261
    .line 262
    move-result-object v0

    .line 263
    check-cast v8, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

    .line 264
    .line 265
    move-object/from16 v2, v18

    .line 266
    .line 267
    check-cast v2, Lqfj;

    .line 268
    .line 269
    invoke-interface {v0}, Ljava/util/List;->isEmpty()Z

    .line 270
    .line 271
    .line 272
    move-result v3

    .line 273
    if-eqz v3, :cond_f

    .line 274
    .line 275
    if-eqz v2, :cond_12

    .line 276
    .line 277
    :cond_f
    new-instance v3, Lqgs;

    .line 278
    .line 279
    invoke-direct {v3}, Lqgs;-><init>()V

    .line 280
    .line 281
    .line 282
    invoke-virtual {v3}, Lqgs;->s()V

    .line 283
    .line 284
    .line 285
    invoke-virtual {v3, v8}, Lqgs;->m(Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;)V

    .line 286
    .line 287
    .line 288
    check-cast v0, Lacvd;

    .line 289
    .line 290
    const/4 v5, 0x0

    .line 291
    invoke-virtual {v0, v5}, Lacvd;->listIterator(I)Ljava/util/ListIterator;

    .line 292
    .line 293
    .line 294
    move-result-object v0

    .line 295
    :goto_6
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 296
    .line 297
    .line 298
    move-result v4

    .line 299
    if-eqz v4, :cond_10

    .line 300
    .line 301
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 302
    .line 303
    .line 304
    move-result-object v4

    .line 305
    check-cast v4, Lqfl;

    .line 306
    .line 307
    iget-object v4, v4, Lqfl;->a:Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

    .line 308
    .line 309
    invoke-virtual {v3, v4}, Lqgs;->p(Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;)V

    .line 310
    .line 311
    .line 312
    goto :goto_6

    .line 313
    :cond_10
    if-eqz v2, :cond_11

    .line 314
    .line 315
    iget-object v0, v2, Lqfj;->a:Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

    .line 316
    .line 317
    iget-object v2, v0, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->f:Lwyx;

    .line 318
    .line 319
    invoke-virtual {v3, v2}, Lqgs;->o(Ljava/util/List;)V

    .line 320
    .line 321
    .line 322
    invoke-virtual {v3, v0}, Lqgs;->c(Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;)V

    .line 323
    .line 324
    .line 325
    :cond_11
    invoke-virtual {v3}, Lqgs;->b()Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

    .line 326
    .line 327
    .line 328
    move-result-object v8

    .line 329
    :cond_12
    new-instance v0, Lqhb;

    .line 330
    .line 331
    invoke-direct {v0, v8, v12, v13}, Lqhb;-><init>(Ljava/lang/Object;J)V

    .line 332
    .line 333
    .line 334
    goto :goto_7

    .line 335
    :cond_13
    new-instance v0, Lqhb;

    .line 336
    .line 337
    invoke-direct {v0, v8, v12, v13}, Lqhb;-><init>(Ljava/lang/Object;J)V

    .line 338
    .line 339
    .line 340
    :goto_7
    move-object v5, v0

    .line 341
    iget-object v0, v1, Lqhc;->d:Lbah;

    .line 342
    .line 343
    if-nez v0, :cond_14

    .line 344
    .line 345
    new-instance v0, Lbah;

    .line 346
    .line 347
    const/16 v2, 0xa

    .line 348
    .line 349
    invoke-direct {v0, v2}, Lbah;-><init>(I)V

    .line 350
    .line 351
    .line 352
    iput-object v0, v1, Lqhc;->d:Lbah;

    .line 353
    .line 354
    :cond_14
    invoke-virtual {v0, v14, v15, v5}, Lbah;->g(JLjava/lang/Object;)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 355
    .line 356
    .line 357
    monitor-exit p0

    .line 358
    goto :goto_9

    .line 359
    :cond_15
    :try_start_2
    const-string v0, "Required value was null."

    .line 360
    .line 361
    new-instance v2, Ljava/lang/IllegalStateException;

    .line 362
    .line 363
    invoke-direct {v2, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 364
    .line 365
    .line 366
    throw v2
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 367
    :catchall_0
    move-exception v0

    .line 368
    monitor-exit p0

    .line 369
    throw v0

    .line 370
    :cond_16
    :goto_8
    if-ltz v15, :cond_17

    .line 371
    .line 372
    move-wide/from16 v2, p1

    .line 373
    .line 374
    move v6, v15

    .line 375
    goto/16 :goto_0

    .line 376
    .line 377
    :cond_17
    const/4 v5, 0x0

    .line 378
    :goto_9
    return-object v5
.end method

.method private final d()Z
    .locals 1

    .line 1
    iget-object p0, p0, Lqhc;->a:[J

    .line 2
    .line 3
    array-length p0, p0

    .line 4
    const/16 v0, 0x40

    .line 5
    .line 6
    if-gt p0, v0, :cond_0

    .line 7
    .line 8
    const/4 p0, 0x1

    .line 9
    goto :goto_0

    .line 10
    :cond_0
    const/4 p0, 0x0

    .line 11
    :goto_0
    return p0
.end method


# virtual methods
.method public final a(J)Lqhb;
    .locals 2

    .line 1
    iget-wide v0, p0, Lqhc;->c:J

    .line 2
    .line 3
    and-long/2addr p1, v0

    .line 4
    const/4 v0, 0x0

    .line 5
    invoke-direct {p0, p1, p2, v0}, Lqhc;->c(JZ)Lqhb;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    return-object p0
.end method

.method public final b(J)Ljava/lang/Object;
    .locals 1

    .line 1
    const/4 v0, 0x1

    .line 2
    invoke-direct {p0, p1, p2, v0}, Lqhc;->c(JZ)Lqhb;

    .line 3
    .line 4
    .line 5
    move-result-object p0

    .line 6
    if-eqz p0, :cond_0

    .line 7
    .line 8
    iget-object p0, p0, Lqhb;->a:Ljava/lang/Object;

    .line 9
    .line 10
    goto :goto_0

    .line 11
    :cond_0
    const/4 p0, 0x0

    .line 12
    :goto_0
    return-object p0
.end method

.method public final describeContents()I
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public final equals(Ljava/lang/Object;)Z
    .locals 7

    .line 1
    const/4 v0, 0x1

    .line 2
    if-eq p0, p1, :cond_1

    .line 3
    .line 4
    instance-of v1, p1, Lqhc;

    .line 5
    .line 6
    const/4 v2, 0x0

    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    iget-wide v3, p0, Lqhc;->c:J

    .line 10
    .line 11
    check-cast p1, Lqhc;

    .line 12
    .line 13
    iget-wide v5, p1, Lqhc;->c:J

    .line 14
    .line 15
    cmp-long v1, v3, v5

    .line 16
    .line 17
    if-nez v1, :cond_0

    .line 18
    .line 19
    iget-object v1, p0, Lqhc;->a:[J

    .line 20
    .line 21
    iget-object v3, p1, Lqhc;->a:[J

    .line 22
    .line 23
    invoke-static {v1, v3}, Ljava/util/Arrays;->equals([J[J)Z

    .line 24
    .line 25
    .line 26
    move-result v1

    .line 27
    if-eqz v1, :cond_0

    .line 28
    .line 29
    iget-object p0, p0, Lqhc;->b:[Lqfm;

    .line 30
    .line 31
    iget-object p1, p1, Lqhc;->b:[Lqfm;

    .line 32
    .line 33
    invoke-static {p0, p1}, Ljava/util/Arrays;->equals([Ljava/lang/Object;[Ljava/lang/Object;)Z

    .line 34
    .line 35
    .line 36
    move-result p0

    .line 37
    if-nez p0, :cond_1

    .line 38
    .line 39
    :cond_0
    move v0, v2

    .line 40
    :cond_1
    return v0
.end method

.method public final hashCode()I
    .locals 2

    .line 1
    iget-wide v0, p0, Lqhc;->c:J

    .line 2
    .line 3
    invoke-static {v0, v1}, La;->j(J)I

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    mul-int/lit8 v0, v0, 0x1f

    .line 8
    .line 9
    iget-object v1, p0, Lqhc;->a:[J

    .line 10
    .line 11
    invoke-static {v1}, Ljava/util/Arrays;->hashCode([J)I

    .line 12
    .line 13
    .line 14
    move-result v1

    .line 15
    add-int/2addr v0, v1

    .line 16
    iget-object p0, p0, Lqhc;->b:[Lqfm;

    .line 17
    .line 18
    mul-int/lit8 v0, v0, 0x1f

    .line 19
    .line 20
    invoke-static {p0}, Ljava/util/Arrays;->hashCode([Ljava/lang/Object;)I

    .line 21
    .line 22
    .line 23
    move-result p0

    .line 24
    add-int/2addr v0, p0

    .line 25
    return v0
.end method

.method public final writeToParcel(Landroid/os/Parcel;I)V
    .locals 0

    .line 1
    const-string p0, "dest"

    .line 2
    .line 3
    invoke-static {p1, p0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method
