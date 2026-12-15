.class public final Lxlx;
.super Lxlt;
.source "PG"


# static fields
.field public static final a:Lxmc;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    new-instance v0, Lxlx;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lxlx;->a:Lxmc;

    .line 7
    .line 8
    return-void
.end method

.method public static e(JJJJJJJ[BII)J
    .locals 30

    move-object/from16 v0, p14

    add-long v1, p0, p2

    move/from16 v3, p16

    int-to-long v3, v3

    add-long v3, p10, v3

    add-long v5, p6, v3

    add-long/2addr v1, v5

    add-int/lit8 v7, p15, 0x8

    .line 1
    invoke-static/range {p14 .. p15}, Lxmk;->b([BI)J

    move-result-wide v8

    .line 2
    invoke-static {v0, v7}, Lxmk;->b([BI)J

    move-result-wide v10

    add-long/2addr v1, v10

    const-wide/16 v12, 0xff

    and-long v12, p4, v12

    const/4 v7, 0x1

    shl-long/2addr v12, v7

    add-int/lit8 v7, p15, 0x38

    add-int/lit8 v14, p15, 0x30

    add-int/lit8 v15, p15, 0x28

    move-wide/from16 p0, v3

    add-int/lit8 v3, p15, 0x20

    add-int/lit8 v4, p15, 0x18

    move-wide/from16 p6, v5

    add-int/lit8 v5, p15, 0x10

    .line 3
    invoke-static {v0, v5}, Lxmk;->b([BI)J

    move-result-wide v5

    .line 4
    invoke-static {v0, v4}, Lxmk;->b([BI)J

    move-result-wide v16

    .line 5
    invoke-static {v0, v3}, Lxmk;->b([BI)J

    move-result-wide v3

    .line 6
    invoke-static {v0, v15}, Lxmk;->b([BI)J

    move-result-wide v18

    .line 7
    invoke-static {v0, v14}, Lxmk;->b([BI)J

    move-result-wide v14

    .line 8
    invoke-static {v0, v7}, Lxmk;->b([BI)J

    move-result-wide v20

    const/16 v0, 0x25

    .line 9
    invoke-static {v1, v2, v0}, Ljava/lang/Long;->rotateRight(JI)J

    move-result-wide v0

    const-wide v22, -0x4b6d499041670d8dL    # -1.9079014105469082E-55

    add-long v12, v12, v22

    mul-long/2addr v0, v12

    add-long v22, p2, p8

    move-wide/from16 p10, v0

    add-long v0, v22, v14

    const/16 v2, 0x2a

    .line 10
    invoke-static {v0, v1, v2}, Ljava/lang/Long;->rotateRight(JI)J

    move-result-wide v0

    mul-long/2addr v0, v12

    const-wide/16 v22, 0x9

    mul-long v24, p6, v22

    add-long v24, v24, v18

    add-long v26, p0, p6

    move-wide/from16 p0, v0

    add-long v0, p4, v26

    const/16 v2, 0x21

    .line 11
    invoke-static {v0, v1, v2}, Ljava/lang/Long;->rotateRight(JI)J

    move-result-wide v0

    mul-long/2addr v0, v12

    mul-long v28, p8, v12

    add-long v28, v28, v8

    mul-long v22, v22, p12

    xor-long v7, p10, v22

    add-long v26, v7, v26

    add-long v26, v26, v28

    move-wide/from16 p2, v0

    add-long v0, v26, v16

    add-long/2addr v10, v5

    add-long v10, v28, v10

    const/16 v2, 0x15

    .line 12
    invoke-static {v0, v1, v2}, Ljava/lang/Long;->rotateRight(JI)J

    move-result-wide v0

    const/16 v9, 0x2c

    .line 13
    invoke-static {v10, v11, v9}, Ljava/lang/Long;->rotateRight(JI)J

    move-result-wide v22

    add-long v0, v0, v22

    add-long v10, v10, v16

    add-long v16, p2, p12

    add-long v16, v16, v3

    add-long v3, p0, v24

    add-long/2addr v5, v3

    add-long v5, v5, v16

    add-long v5, v5, v20

    add-long v18, v18, v14

    add-long v14, v16, v18

    .line 14
    invoke-static {v5, v6, v2}, Ljava/lang/Long;->rotateRight(JI)J

    move-result-wide v5

    .line 15
    invoke-static {v14, v15, v9}, Ljava/lang/Long;->rotateRight(JI)J

    move-result-wide v18

    add-long v5, v5, v18

    add-long v14, v14, v20

    add-long v0, v0, v28

    add-long v5, v5, v16

    xor-long/2addr v0, v5

    mul-long/2addr v0, v12

    xor-long/2addr v10, v14

    mul-long/2addr v10, v12

    const/16 v2, 0x2f

    ushr-long v16, v3, v2

    xor-long v3, v3, v16

    ushr-long v16, v0, v2

    xor-long v0, v0, v16

    xor-long/2addr v5, v0

    mul-long/2addr v5, v12

    ushr-long v0, v5, v2

    xor-long/2addr v5, v0

    mul-long/2addr v5, v12

    ushr-long v0, v10, v2

    xor-long/2addr v10, v0

    xor-long/2addr v14, v10

    mul-long/2addr v14, v12

    ushr-long v0, v14, v2

    xor-long/2addr v14, v0

    mul-long/2addr v14, v12

    const-wide v0, -0x3c5a37a36834ced9L    # -7.848031385787155E17

    mul-long/2addr v3, v0

    add-long/2addr v14, v3

    add-long/2addr v14, v7

    add-long v5, v5, p2

    xor-long/2addr v14, v5

    mul-long/2addr v14, v12

    ushr-long v0, v14, v2

    xor-long/2addr v14, v0

    xor-long/2addr v5, v14

    mul-long/2addr v5, v12

    ushr-long v0, v5, v2

    xor-long/2addr v5, v0

    mul-long/2addr v5, v12

    return-wide v5
.end method

.method public static g([BI)J
    .locals 27

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move/from16 v1, p1

    .line 4
    .line 5
    const/16 v2, 0x20

    .line 6
    .line 7
    const/16 v3, 0x10

    .line 8
    .line 9
    const/16 v4, 0x12

    .line 10
    .line 11
    const/16 v5, 0x1e

    .line 12
    .line 13
    const/16 v6, 0x2b

    .line 14
    .line 15
    const/16 v7, 0x8

    .line 16
    .line 17
    const/4 v8, 0x1

    .line 18
    const/4 v9, 0x0

    .line 19
    const/16 v10, 0x2f

    .line 20
    .line 21
    const-wide v11, -0x651e95c4d06fbfb1L    # -3.35749372464804E-179

    .line 22
    .line 23
    .line 24
    .line 25
    .line 26
    if-gt v1, v2, :cond_3

    .line 27
    .line 28
    if-gt v1, v3, :cond_2

    .line 29
    .line 30
    if-lt v1, v7, :cond_0

    .line 31
    .line 32
    int-to-long v2, v1

    .line 33
    shl-long/2addr v2, v8

    .line 34
    add-long/2addr v2, v11

    .line 35
    sget-object v4, Lxmk;->a:Lxmh;

    .line 36
    .line 37
    invoke-interface {v4, v0, v9}, Lxmh;->a([BI)J

    .line 38
    .line 39
    .line 40
    move-result-wide v5

    .line 41
    add-long/2addr v5, v11

    .line 42
    add-int/lit8 v1, v1, -0x8

    .line 43
    .line 44
    invoke-interface {v4, v0, v1}, Lxmh;->a([BI)J

    .line 45
    .line 46
    .line 47
    move-result-wide v0

    .line 48
    const/16 v4, 0x25

    .line 49
    .line 50
    invoke-static {v0, v1, v4}, Ljava/lang/Long;->rotateRight(JI)J

    .line 51
    .line 52
    .line 53
    move-result-wide v7

    .line 54
    mul-long/2addr v7, v2

    .line 55
    const/16 v4, 0x19

    .line 56
    .line 57
    invoke-static {v5, v6, v4}, Ljava/lang/Long;->rotateRight(JI)J

    .line 58
    .line 59
    .line 60
    move-result-wide v11

    .line 61
    add-long/2addr v11, v0

    .line 62
    add-long/2addr v7, v5

    .line 63
    mul-long/2addr v11, v2

    .line 64
    xor-long/2addr v7, v11

    .line 65
    mul-long/2addr v7, v2

    .line 66
    ushr-long v0, v7, v10

    .line 67
    .line 68
    xor-long/2addr v7, v0

    .line 69
    xor-long/2addr v11, v7

    .line 70
    mul-long/2addr v11, v2

    .line 71
    ushr-long v0, v11, v10

    .line 72
    .line 73
    xor-long/2addr v11, v0

    .line 74
    mul-long/2addr v11, v2

    .line 75
    return-wide v11

    .line 76
    :cond_0
    const/4 v2, 0x4

    .line 77
    if-lt v1, v2, :cond_1

    .line 78
    .line 79
    shl-int/lit8 v2, v1, 0x1

    .line 80
    .line 81
    int-to-long v2, v2

    .line 82
    add-long/2addr v2, v11

    .line 83
    invoke-static {v0, v9}, Lxmk;->a([BI)I

    .line 84
    .line 85
    .line 86
    move-result v4

    .line 87
    int-to-long v4, v4

    .line 88
    add-int/lit8 v6, v1, -0x4

    .line 89
    .line 90
    invoke-static {v0, v6}, Lxmk;->a([BI)I

    .line 91
    .line 92
    .line 93
    move-result v0

    .line 94
    int-to-long v6, v0

    .line 95
    int-to-long v0, v1

    .line 96
    const-wide v8, 0xffffffffL

    .line 97
    .line 98
    .line 99
    .line 100
    .line 101
    and-long/2addr v4, v8

    .line 102
    const/4 v11, 0x3

    .line 103
    shl-long/2addr v4, v11

    .line 104
    add-long/2addr v0, v4

    .line 105
    and-long/2addr v6, v8

    .line 106
    xor-long/2addr v0, v6

    .line 107
    mul-long/2addr v0, v2

    .line 108
    ushr-long v4, v0, v10

    .line 109
    .line 110
    xor-long/2addr v0, v4

    .line 111
    xor-long/2addr v6, v0

    .line 112
    mul-long/2addr v6, v2

    .line 113
    ushr-long v0, v6, v10

    .line 114
    .line 115
    xor-long/2addr v6, v0

    .line 116
    mul-long v11, v6, v2

    .line 117
    .line 118
    return-wide v11

    .line 119
    :cond_1
    if-lez v1, :cond_4

    .line 120
    .line 121
    aget-byte v2, v0, v9

    .line 122
    .line 123
    shr-int/lit8 v3, v1, 0x1

    .line 124
    .line 125
    aget-byte v3, v0, v3

    .line 126
    .line 127
    add-int/lit8 v4, v1, -0x1

    .line 128
    .line 129
    aget-byte v0, v0, v4

    .line 130
    .line 131
    and-int/lit16 v2, v2, 0xff

    .line 132
    .line 133
    and-int/lit16 v3, v3, 0xff

    .line 134
    .line 135
    shl-int/2addr v3, v7

    .line 136
    and-int/lit16 v0, v0, 0xff

    .line 137
    .line 138
    add-int/2addr v2, v3

    .line 139
    int-to-long v2, v2

    .line 140
    mul-long/2addr v2, v11

    .line 141
    shl-int/lit8 v0, v0, 0x2

    .line 142
    .line 143
    add-int/2addr v0, v1

    .line 144
    int-to-long v0, v0

    .line 145
    const-wide v4, -0x3c5a37a36834ced9L    # -7.848031385787155E17

    .line 146
    .line 147
    .line 148
    .line 149
    .line 150
    mul-long/2addr v0, v4

    .line 151
    xor-long/2addr v2, v0

    .line 152
    ushr-long v0, v2, v10

    .line 153
    .line 154
    xor-long/2addr v2, v0

    .line 155
    mul-long/2addr v11, v2

    .line 156
    return-wide v11

    .line 157
    :cond_2
    sget-object v2, Lxmk;->a:Lxmh;

    .line 158
    .line 159
    invoke-interface {v2, v0, v9}, Lxmh;->a([BI)J

    .line 160
    .line 161
    .line 162
    move-result-wide v13

    .line 163
    const-wide v15, -0x4b6d499041670d8dL    # -1.9079014105469082E-55

    .line 164
    .line 165
    .line 166
    .line 167
    .line 168
    mul-long/2addr v13, v15

    .line 169
    invoke-interface {v2, v0, v7}, Lxmh;->a([BI)J

    .line 170
    .line 171
    .line 172
    move-result-wide v15

    .line 173
    add-int/lit8 v3, v1, -0x8

    .line 174
    .line 175
    invoke-interface {v2, v0, v3}, Lxmh;->a([BI)J

    .line 176
    .line 177
    .line 178
    move-result-wide v17

    .line 179
    move/from16 v19, v8

    .line 180
    .line 181
    int-to-long v8, v1

    .line 182
    shl-long v8, v8, v19

    .line 183
    .line 184
    add-long/2addr v8, v11

    .line 185
    move/from16 v20, v10

    .line 186
    .line 187
    move-wide/from16 v21, v11

    .line 188
    .line 189
    mul-long v10, v17, v8

    .line 190
    .line 191
    add-int/lit8 v1, v1, -0x10

    .line 192
    .line 193
    invoke-interface {v2, v0, v1}, Lxmh;->a([BI)J

    .line 194
    .line 195
    .line 196
    move-result-wide v0

    .line 197
    mul-long v0, v0, v21

    .line 198
    .line 199
    add-long v2, v13, v15

    .line 200
    .line 201
    invoke-static {v2, v3, v6}, Ljava/lang/Long;->rotateRight(JI)J

    .line 202
    .line 203
    .line 204
    move-result-wide v2

    .line 205
    invoke-static {v10, v11, v5}, Ljava/lang/Long;->rotateRight(JI)J

    .line 206
    .line 207
    .line 208
    move-result-wide v5

    .line 209
    add-long/2addr v2, v5

    .line 210
    add-long v5, v15, v21

    .line 211
    .line 212
    invoke-static {v5, v6, v4}, Ljava/lang/Long;->rotateRight(JI)J

    .line 213
    .line 214
    .line 215
    move-result-wide v4

    .line 216
    add-long/2addr v13, v4

    .line 217
    add-long/2addr v2, v0

    .line 218
    add-long/2addr v13, v10

    .line 219
    xor-long/2addr v2, v13

    .line 220
    mul-long/2addr v2, v8

    .line 221
    ushr-long v0, v2, v20

    .line 222
    .line 223
    xor-long/2addr v2, v0

    .line 224
    xor-long/2addr v13, v2

    .line 225
    mul-long/2addr v13, v8

    .line 226
    ushr-long v0, v13, v20

    .line 227
    .line 228
    xor-long/2addr v13, v0

    .line 229
    mul-long v11, v13, v8

    .line 230
    .line 231
    return-wide v11

    .line 232
    :cond_3
    move/from16 v19, v8

    .line 233
    .line 234
    move/from16 v20, v10

    .line 235
    .line 236
    move-wide/from16 v21, v11

    .line 237
    .line 238
    sget-object v2, Lxmk;->a:Lxmh;

    .line 239
    .line 240
    invoke-interface {v2, v0, v9}, Lxmh;->a([BI)J

    .line 241
    .line 242
    .line 243
    move-result-wide v8

    .line 244
    mul-long v8, v8, v21

    .line 245
    .line 246
    invoke-interface {v2, v0, v7}, Lxmh;->a([BI)J

    .line 247
    .line 248
    .line 249
    move-result-wide v10

    .line 250
    add-int/lit8 v7, v1, -0x8

    .line 251
    .line 252
    invoke-interface {v2, v0, v7}, Lxmh;->a([BI)J

    .line 253
    .line 254
    .line 255
    move-result-wide v12

    .line 256
    int-to-long v14, v1

    .line 257
    shl-long v14, v14, v19

    .line 258
    .line 259
    add-long v14, v14, v21

    .line 260
    .line 261
    mul-long/2addr v12, v14

    .line 262
    add-int/lit8 v7, v1, -0x10

    .line 263
    .line 264
    invoke-interface {v2, v0, v7}, Lxmh;->a([BI)J

    .line 265
    .line 266
    .line 267
    move-result-wide v16

    .line 268
    mul-long v16, v16, v21

    .line 269
    .line 270
    add-long v3, v8, v10

    .line 271
    .line 272
    invoke-static {v3, v4, v6}, Ljava/lang/Long;->rotateRight(JI)J

    .line 273
    .line 274
    .line 275
    move-result-wide v3

    .line 276
    invoke-static {v12, v13, v5}, Ljava/lang/Long;->rotateRight(JI)J

    .line 277
    .line 278
    .line 279
    move-result-wide v23

    .line 280
    add-long v3, v3, v23

    .line 281
    .line 282
    add-long v10, v10, v21

    .line 283
    .line 284
    const/16 v7, 0x12

    .line 285
    .line 286
    invoke-static {v10, v11, v7}, Ljava/lang/Long;->rotateRight(JI)J

    .line 287
    .line 288
    .line 289
    move-result-wide v10

    .line 290
    add-long/2addr v10, v8

    .line 291
    const/16 v7, 0x10

    .line 292
    .line 293
    invoke-interface {v2, v0, v7}, Lxmh;->a([BI)J

    .line 294
    .line 295
    .line 296
    move-result-wide v21

    .line 297
    mul-long v21, v21, v14

    .line 298
    .line 299
    const/16 v7, 0x18

    .line 300
    .line 301
    invoke-interface {v2, v0, v7}, Lxmh;->a([BI)J

    .line 302
    .line 303
    .line 304
    move-result-wide v23

    .line 305
    add-int/lit8 v7, v1, -0x20

    .line 306
    .line 307
    invoke-interface {v2, v0, v7}, Lxmh;->a([BI)J

    .line 308
    .line 309
    .line 310
    move-result-wide v25

    .line 311
    add-long v3, v3, v16

    .line 312
    .line 313
    add-long v25, v3, v25

    .line 314
    .line 315
    add-int/lit8 v1, v1, -0x18

    .line 316
    .line 317
    invoke-interface {v2, v0, v1}, Lxmh;->a([BI)J

    .line 318
    .line 319
    .line 320
    move-result-wide v0

    .line 321
    add-long/2addr v10, v12

    .line 322
    xor-long/2addr v3, v10

    .line 323
    mul-long/2addr v3, v14

    .line 324
    ushr-long v12, v3, v20

    .line 325
    .line 326
    xor-long/2addr v3, v12

    .line 327
    xor-long/2addr v10, v3

    .line 328
    mul-long/2addr v10, v14

    .line 329
    ushr-long v2, v10, v20

    .line 330
    .line 331
    xor-long/2addr v10, v2

    .line 332
    mul-long/2addr v10, v14

    .line 333
    add-long/2addr v10, v0

    .line 334
    add-long v0, v21, v23

    .line 335
    .line 336
    invoke-static {v0, v1, v6}, Ljava/lang/Long;->rotateRight(JI)J

    .line 337
    .line 338
    .line 339
    move-result-wide v0

    .line 340
    mul-long v2, v25, v14

    .line 341
    .line 342
    invoke-static {v2, v3, v5}, Ljava/lang/Long;->rotateRight(JI)J

    .line 343
    .line 344
    .line 345
    move-result-wide v4

    .line 346
    add-long/2addr v0, v4

    .line 347
    add-long v4, v23, v8

    .line 348
    .line 349
    const/16 v7, 0x12

    .line 350
    .line 351
    invoke-static {v4, v5, v7}, Ljava/lang/Long;->rotateRight(JI)J

    .line 352
    .line 353
    .line 354
    move-result-wide v4

    .line 355
    add-long v21, v21, v4

    .line 356
    .line 357
    mul-long/2addr v10, v14

    .line 358
    add-long/2addr v0, v10

    .line 359
    add-long v21, v21, v2

    .line 360
    .line 361
    xor-long v0, v0, v21

    .line 362
    .line 363
    mul-long/2addr v0, v14

    .line 364
    ushr-long v2, v0, v20

    .line 365
    .line 366
    xor-long/2addr v0, v2

    .line 367
    xor-long v21, v21, v0

    .line 368
    .line 369
    mul-long v21, v21, v14

    .line 370
    .line 371
    ushr-long v0, v21, v20

    .line 372
    .line 373
    xor-long v21, v21, v0

    .line 374
    .line 375
    mul-long v11, v21, v14

    .line 376
    .line 377
    :cond_4
    return-wide v11
.end method


# virtual methods
.method public final d([BI)Lxmb;
    .locals 36

    .line 1
    move-object/from16 v0, p1

    .line 2
    .line 3
    move/from16 v1, p2

    .line 4
    .line 5
    array-length v2, v0

    .line 6
    const/4 v3, 0x0

    .line 7
    invoke-static {v3, v1, v2}, Lwcs;->bs(III)V

    .line 8
    .line 9
    .line 10
    const/16 v2, 0x40

    .line 11
    .line 12
    if-gt v1, v2, :cond_0

    .line 13
    .line 14
    invoke-static/range {p1 .. p2}, Lxlx;->g([BI)J

    .line 15
    .line 16
    .line 17
    move-result-wide v0

    .line 18
    goto/16 :goto_1

    .line 19
    .line 20
    :cond_0
    sget-object v4, Lxmk;->a:Lxmh;

    .line 21
    .line 22
    invoke-interface {v4, v0, v3}, Lxmh;->a([BI)J

    .line 23
    .line 24
    .line 25
    move-result-wide v5

    .line 26
    const-wide v7, 0x1529cba0ca458ffL

    .line 27
    .line 28
    .line 29
    .line 30
    .line 31
    add-long/2addr v5, v7

    .line 32
    const-wide/16 v7, 0x0

    .line 33
    .line 34
    const-wide v9, 0x134a747f856d0526L    # 9.592726139023731E-216

    .line 35
    .line 36
    .line 37
    .line 38
    .line 39
    const-wide v11, 0x226bb95b4e64b6d4L    # 7.104748899679321E-143

    .line 40
    .line 41
    .line 42
    .line 43
    .line 44
    move-wide v13, v7

    .line 45
    move-wide v15, v9

    .line 46
    move-wide/from16 v17, v11

    .line 47
    .line 48
    move-wide v9, v13

    .line 49
    move-wide v11, v9

    .line 50
    :goto_0
    add-int/lit8 v19, v1, -0x1

    .line 51
    .line 52
    move/from16 p0, v2

    .line 53
    .line 54
    add-int/lit8 v2, v3, 0x8

    .line 55
    .line 56
    invoke-interface {v4, v0, v2}, Lxmh;->a([BI)J

    .line 57
    .line 58
    .line 59
    move-result-wide v20

    .line 60
    add-int/lit8 v2, v3, 0x28

    .line 61
    .line 62
    invoke-interface {v4, v0, v2}, Lxmh;->a([BI)J

    .line 63
    .line 64
    .line 65
    move-result-wide v22

    .line 66
    add-int/lit8 v2, v3, 0x30

    .line 67
    .line 68
    invoke-interface {v4, v0, v2}, Lxmh;->a([BI)J

    .line 69
    .line 70
    .line 71
    move-result-wide v24

    .line 72
    add-long v5, v5, v17

    .line 73
    .line 74
    add-long/2addr v5, v7

    .line 75
    add-long v5, v5, v20

    .line 76
    .line 77
    const/16 v2, 0x25

    .line 78
    .line 79
    invoke-static {v5, v6, v2}, Ljava/lang/Long;->rotateRight(JI)J

    .line 80
    .line 81
    .line 82
    move-result-wide v5

    .line 83
    const-wide v26, -0x4b6d499041670d8dL    # -1.9079014105469082E-55

    .line 84
    .line 85
    .line 86
    .line 87
    .line 88
    mul-long v5, v5, v26

    .line 89
    .line 90
    add-long v17, v17, v9

    .line 91
    .line 92
    add-long v1, v17, v24

    .line 93
    .line 94
    move-wide/from16 v17, v5

    .line 95
    .line 96
    const/16 v5, 0x2a

    .line 97
    .line 98
    invoke-static {v1, v2, v5}, Ljava/lang/Long;->rotateRight(JI)J

    .line 99
    .line 100
    .line 101
    move-result-wide v1

    .line 102
    mul-long v1, v1, v26

    .line 103
    .line 104
    add-long v7, v7, v22

    .line 105
    .line 106
    add-long v5, v15, v11

    .line 107
    .line 108
    const/16 v15, 0x21

    .line 109
    .line 110
    invoke-static {v5, v6, v15}, Ljava/lang/Long;->rotateRight(JI)J

    .line 111
    .line 112
    .line 113
    move-result-wide v5

    .line 114
    mul-long v5, v5, v26

    .line 115
    .line 116
    invoke-interface {v4, v0, v3}, Lxmh;->a([BI)J

    .line 117
    .line 118
    .line 119
    move-result-wide v15

    .line 120
    move-wide/from16 v28, v1

    .line 121
    .line 122
    add-int/lit8 v1, v3, 0x10

    .line 123
    .line 124
    invoke-interface {v4, v0, v1}, Lxmh;->a([BI)J

    .line 125
    .line 126
    .line 127
    move-result-wide v1

    .line 128
    move-wide/from16 v30, v1

    .line 129
    .line 130
    add-int/lit8 v1, v3, 0x18

    .line 131
    .line 132
    invoke-interface {v4, v0, v1}, Lxmh;->a([BI)J

    .line 133
    .line 134
    .line 135
    move-result-wide v1

    .line 136
    mul-long v9, v9, v26

    .line 137
    .line 138
    add-long/2addr v9, v15

    .line 139
    xor-long v15, v17, v13

    .line 140
    .line 141
    add-long/2addr v11, v15

    .line 142
    add-long/2addr v11, v9

    .line 143
    add-long/2addr v11, v1

    .line 144
    add-long v20, v20, v30

    .line 145
    .line 146
    move-wide/from16 v17, v1

    .line 147
    .line 148
    add-long v1, v9, v20

    .line 149
    .line 150
    move/from16 v20, v3

    .line 151
    .line 152
    const/16 v3, 0x15

    .line 153
    .line 154
    invoke-static {v11, v12, v3}, Ljava/lang/Long;->rotateRight(JI)J

    .line 155
    .line 156
    .line 157
    move-result-wide v11

    .line 158
    const/16 v3, 0x2c

    .line 159
    .line 160
    invoke-static {v1, v2, v3}, Ljava/lang/Long;->rotateRight(JI)J

    .line 161
    .line 162
    .line 163
    move-result-wide v26

    .line 164
    add-long v11, v11, v26

    .line 165
    .line 166
    add-long v1, v1, v17

    .line 167
    .line 168
    add-int/lit8 v3, v20, 0x20

    .line 169
    .line 170
    invoke-interface {v4, v0, v3}, Lxmh;->a([BI)J

    .line 171
    .line 172
    .line 173
    move-result-wide v26

    .line 174
    add-int/lit8 v3, v20, 0x38

    .line 175
    .line 176
    invoke-interface {v4, v0, v3}, Lxmh;->a([BI)J

    .line 177
    .line 178
    .line 179
    move-result-wide v32

    .line 180
    add-long/2addr v13, v5

    .line 181
    add-long v13, v13, v26

    .line 182
    .line 183
    add-long v7, v28, v7

    .line 184
    .line 185
    add-long v26, v7, v30

    .line 186
    .line 187
    add-long v26, v26, v13

    .line 188
    .line 189
    move-wide/from16 v28, v1

    .line 190
    .line 191
    add-long v0, v26, v32

    .line 192
    .line 193
    add-long v22, v22, v24

    .line 194
    .line 195
    add-long v2, v13, v22

    .line 196
    .line 197
    move-object/from16 v18, v4

    .line 198
    .line 199
    const/16 v4, 0x15

    .line 200
    .line 201
    invoke-static {v0, v1, v4}, Ljava/lang/Long;->rotateRight(JI)J

    .line 202
    .line 203
    .line 204
    move-result-wide v0

    .line 205
    const/16 v4, 0x2c

    .line 206
    .line 207
    invoke-static {v2, v3, v4}, Ljava/lang/Long;->rotateRight(JI)J

    .line 208
    .line 209
    .line 210
    move-result-wide v21

    .line 211
    add-long v0, v0, v21

    .line 212
    .line 213
    add-long v2, v2, v32

    .line 214
    .line 215
    add-int/lit8 v4, v20, 0x40

    .line 216
    .line 217
    add-long/2addr v0, v13

    .line 218
    add-long/2addr v11, v9

    .line 219
    and-int/lit8 v9, v19, -0x40

    .line 220
    .line 221
    if-ne v4, v9, :cond_1

    .line 222
    .line 223
    and-int/lit8 v18, v19, 0x3f

    .line 224
    .line 225
    add-int v9, v9, v18

    .line 226
    .line 227
    add-int/lit8 v17, v9, -0x3f

    .line 228
    .line 229
    move-wide v10, v11

    .line 230
    move-wide v12, v2

    .line 231
    move-wide v2, v5

    .line 232
    move-wide v4, v7

    .line 233
    move-wide v6, v15

    .line 234
    move-wide/from16 v8, v28

    .line 235
    .line 236
    move-object/from16 v16, p1

    .line 237
    .line 238
    move-wide v14, v0

    .line 239
    invoke-static/range {v2 .. v18}, Lxlx;->e(JJJJJJJ[BII)J

    .line 240
    .line 241
    .line 242
    move-result-wide v0

    .line 243
    :goto_1
    sget v2, Lxmb;->b:I

    .line 244
    .line 245
    new-instance v2, Lxma;

    .line 246
    .line 247
    invoke-direct {v2, v0, v1}, Lxma;-><init>(J)V

    .line 248
    .line 249
    .line 250
    return-object v2

    .line 251
    :cond_1
    move-wide v10, v11

    .line 252
    move-wide v12, v2

    .line 253
    move-wide v2, v5

    .line 254
    move-wide/from16 v34, v15

    .line 255
    .line 256
    move-wide v14, v0

    .line 257
    move-wide v0, v7

    .line 258
    move-wide/from16 v6, v34

    .line 259
    .line 260
    move-wide/from16 v8, v28

    .line 261
    .line 262
    move-wide/from16 v34, v14

    .line 263
    .line 264
    move-wide v15, v6

    .line 265
    move-wide v7, v8

    .line 266
    move-wide v9, v10

    .line 267
    move-wide v11, v12

    .line 268
    move-wide/from16 v13, v34

    .line 269
    .line 270
    move-wide v5, v2

    .line 271
    move v3, v4

    .line 272
    move-object/from16 v4, v18

    .line 273
    .line 274
    move/from16 v2, p0

    .line 275
    .line 276
    move-wide/from16 v17, v0

    .line 277
    .line 278
    move-object/from16 v0, p1

    .line 279
    .line 280
    move/from16 v1, p2

    .line 281
    .line 282
    goto/16 :goto_0
.end method

.method public final f()Lxmd;
    .locals 0

    .line 1
    new-instance p0, Lxlw;

    .line 2
    .line 3
    invoke-direct {p0}, Lxlw;-><init>()V

    .line 4
    .line 5
    .line 6
    return-object p0
.end method

.method public final toString()Ljava/lang/String;
    .locals 0

    .line 1
    const-string p0, "Hashing.farmHashFingerprint64()"

    .line 2
    .line 3
    return-object p0
.end method
