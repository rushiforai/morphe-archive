.class public final Lazx;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public a:[J

.field public b:[I

.field public c:[Ljava/lang/Object;

.field public d:I

.field public e:I

.field private f:I


# direct methods
.method public constructor <init>()V
    .locals 1

    .line 20
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    sget-object v0, Lbap;->a:[J

    iput-object v0, p0, Lazx;->a:[J

    .line 21
    sget-object v0, Lbaa;->a:[I

    iput-object v0, p0, Lazx;->b:[I

    sget-object v0, Lbav;->c:[Ljava/lang/Object;

    iput-object v0, p0, Lazx;->c:[Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(I)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    sget-object v0, Lbap;->a:[J

    .line 5
    .line 6
    iput-object v0, p0, Lazx;->a:[J

    .line 7
    .line 8
    sget-object v0, Lbaa;->a:[I

    .line 9
    .line 10
    iput-object v0, p0, Lazx;->b:[I

    .line 11
    .line 12
    sget-object v0, Lbav;->c:[Ljava/lang/Object;

    .line 13
    .line 14
    iput-object v0, p0, Lazx;->c:[Ljava/lang/Object;

    .line 15
    .line 16
    invoke-direct {p0, p1}, Lazx;->e(I)V

    .line 17
    .line 18
    .line 19
    return-void
.end method

.method private final d()V
    .locals 2

    .line 1
    iget v0, p0, Lazx;->d:I

    .line 2
    .line 3
    invoke-static {v0}, Lbap;->a(I)I

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    iget v1, p0, Lazx;->e:I

    .line 8
    .line 9
    sub-int/2addr v0, v1

    .line 10
    iput v0, p0, Lazx;->f:I

    .line 11
    .line 12
    return-void
.end method

.method private final e(I)V
    .locals 9

    .line 1
    const/4 v0, 0x0

    .line 2
    if-lez p1, :cond_0

    .line 3
    .line 4
    sget-object v1, Lbap;->a:[J

    .line 5
    .line 6
    const/4 v1, -0x1

    .line 7
    invoke-static {p1}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 8
    .line 9
    .line 10
    move-result p1

    .line 11
    ushr-int/2addr v1, p1

    .line 12
    const/4 p1, 0x7

    .line 13
    invoke-static {p1, v1}, Ljava/lang/Math;->max(II)I

    .line 14
    .line 15
    .line 16
    move-result p1

    .line 17
    goto :goto_0

    .line 18
    :cond_0
    move p1, v0

    .line 19
    :goto_0
    iput p1, p0, Lazx;->d:I

    .line 20
    .line 21
    if-nez p1, :cond_1

    .line 22
    .line 23
    sget-object v0, Lbap;->a:[J

    .line 24
    .line 25
    goto :goto_1

    .line 26
    :cond_1
    add-int/lit8 v1, p1, 0xf

    .line 27
    .line 28
    shr-int/lit8 v1, v1, 0x3

    .line 29
    .line 30
    new-array v2, v1, [J

    .line 31
    .line 32
    const-wide v3, -0x7f7f7f7f7f7f7f80L    # -2.937446524422997E-306

    .line 33
    .line 34
    .line 35
    .line 36
    .line 37
    invoke-static {v2, v0, v1, v3, v4}, Ljava/util/Arrays;->fill([JIIJ)V

    .line 38
    .line 39
    .line 40
    move-object v0, v2

    .line 41
    :goto_1
    iput-object v0, p0, Lazx;->a:[J

    .line 42
    .line 43
    ushr-int/lit8 v1, p1, 0x3

    .line 44
    .line 45
    and-int/lit8 v2, p1, 0x7

    .line 46
    .line 47
    shl-int/lit8 v2, v2, 0x3

    .line 48
    .line 49
    aget-wide v3, v0, v1

    .line 50
    .line 51
    const-wide/16 v5, 0xff

    .line 52
    .line 53
    shl-long/2addr v5, v2

    .line 54
    not-long v7, v5

    .line 55
    and-long/2addr v3, v7

    .line 56
    or-long/2addr v3, v5

    .line 57
    aput-wide v3, v0, v1

    .line 58
    .line 59
    invoke-direct {p0}, Lazx;->d()V

    .line 60
    .line 61
    .line 62
    new-array v0, p1, [I

    .line 63
    .line 64
    iput-object v0, p0, Lazx;->b:[I

    .line 65
    .line 66
    new-array p1, p1, [Ljava/lang/Object;

    .line 67
    .line 68
    iput-object p1, p0, Lazx;->c:[Ljava/lang/Object;

    .line 69
    .line 70
    return-void
.end method


# virtual methods
.method public final a(I)Ljava/lang/Object;
    .locals 13

    .line 1
    ushr-int/lit8 v0, p1, 0x10

    .line 2
    .line 3
    xor-int/2addr v0, p1

    .line 4
    const v1, -0x3361d2af    # -8.293031E7f

    .line 5
    .line 6
    .line 7
    mul-int/2addr v0, v1

    .line 8
    ushr-int/lit8 v1, v0, 0x10

    .line 9
    .line 10
    xor-int/2addr v0, v1

    .line 11
    ushr-int/lit8 v1, v0, 0x7

    .line 12
    .line 13
    iget v2, p0, Lazx;->d:I

    .line 14
    .line 15
    and-int/2addr v1, v2

    .line 16
    const/4 v3, 0x0

    .line 17
    :goto_0
    and-int/lit8 v4, v0, 0x7f

    .line 18
    .line 19
    iget-object v5, p0, Lazx;->a:[J

    .line 20
    .line 21
    and-int/lit8 v6, v1, 0x7

    .line 22
    .line 23
    ushr-int/lit8 v7, v1, 0x3

    .line 24
    .line 25
    aget-wide v8, v5, v7

    .line 26
    .line 27
    shl-int/lit8 v6, v6, 0x3

    .line 28
    .line 29
    ushr-long/2addr v8, v6

    .line 30
    const/4 v10, 0x1

    .line 31
    add-int/2addr v7, v10

    .line 32
    aget-wide v11, v5, v7

    .line 33
    .line 34
    shl-long/2addr v11, v10

    .line 35
    int-to-long v4, v4

    .line 36
    not-int v6, v6

    .line 37
    shl-long/2addr v11, v6

    .line 38
    or-long/2addr v8, v11

    .line 39
    const-wide v6, 0x101010101010101L

    .line 40
    .line 41
    .line 42
    .line 43
    .line 44
    mul-long/2addr v4, v6

    .line 45
    xor-long/2addr v4, v8

    .line 46
    const-wide v6, -0x101010101010101L

    .line 47
    .line 48
    .line 49
    .line 50
    .line 51
    add-long/2addr v6, v4

    .line 52
    not-long v4, v4

    .line 53
    and-long/2addr v6, v4

    .line 54
    const-wide v4, -0x7f7f7f7f7f7f7f80L    # -2.937446524422997E-306

    .line 55
    .line 56
    .line 57
    .line 58
    .line 59
    and-long/2addr v6, v4

    .line 60
    :goto_1
    const-wide/16 v10, 0x0

    .line 61
    .line 62
    cmp-long v12, v6, v10

    .line 63
    .line 64
    if-eqz v12, :cond_0

    .line 65
    .line 66
    invoke-static {v6, v7}, Ljava/lang/Long;->numberOfTrailingZeros(J)I

    .line 67
    .line 68
    .line 69
    move-result v10

    .line 70
    ushr-int/lit8 v10, v10, 0x3

    .line 71
    .line 72
    add-int/2addr v10, v1

    .line 73
    and-int/2addr v10, v2

    .line 74
    iget-object v11, p0, Lazx;->b:[I

    .line 75
    .line 76
    aget v11, v11, v10

    .line 77
    .line 78
    if-eq v11, p1, :cond_1

    .line 79
    .line 80
    const-wide/16 v10, -0x1

    .line 81
    .line 82
    add-long/2addr v10, v6

    .line 83
    and-long/2addr v6, v10

    .line 84
    goto :goto_1

    .line 85
    :cond_0
    not-long v6, v8

    .line 86
    const/4 v12, 0x6

    .line 87
    shl-long/2addr v6, v12

    .line 88
    and-long/2addr v8, v6

    .line 89
    and-long/2addr v8, v4

    .line 90
    cmp-long v4, v8, v10

    .line 91
    .line 92
    if-eqz v4, :cond_3

    .line 93
    .line 94
    const/4 v10, -0x1

    .line 95
    :cond_1
    if-ltz v10, :cond_2

    .line 96
    .line 97
    iget-object p0, p0, Lazx;->c:[Ljava/lang/Object;

    .line 98
    .line 99
    aget-object p0, p0, v10

    .line 100
    .line 101
    goto :goto_2

    .line 102
    :cond_2
    const/4 p0, 0x0

    .line 103
    :goto_2
    return-object p0

    .line 104
    :cond_3
    add-int/lit8 v3, v3, 0x8

    .line 105
    .line 106
    add-int/2addr v1, v3

    .line 107
    and-int/2addr v1, v2

    .line 108
    goto :goto_0
.end method

.method public final b(I)I
    .locals 40

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move/from16 v1, p1

    .line 4
    .line 5
    ushr-int/lit8 v2, v1, 0x10

    .line 6
    .line 7
    xor-int/2addr v2, v1

    .line 8
    const v3, -0x3361d2af    # -8.293031E7f

    .line 9
    .line 10
    .line 11
    mul-int/2addr v2, v3

    .line 12
    ushr-int/lit8 v4, v2, 0x10

    .line 13
    .line 14
    xor-int/2addr v2, v4

    .line 15
    ushr-int/lit8 v4, v2, 0x7

    .line 16
    .line 17
    iget v5, v0, Lazx;->d:I

    .line 18
    .line 19
    and-int v6, v4, v5

    .line 20
    .line 21
    const/4 v7, -0x1

    .line 22
    move v9, v7

    .line 23
    const/4 v10, 0x0

    .line 24
    :goto_0
    and-int/lit8 v11, v2, 0x7f

    .line 25
    .line 26
    iget-object v12, v0, Lazx;->a:[J

    .line 27
    .line 28
    and-int/lit8 v13, v6, 0x7

    .line 29
    .line 30
    ushr-int/lit8 v14, v6, 0x3

    .line 31
    .line 32
    aget-wide v15, v12, v14

    .line 33
    .line 34
    shl-int/lit8 v13, v13, 0x3

    .line 35
    .line 36
    ushr-long/2addr v15, v13

    .line 37
    const/16 v17, 0x1

    .line 38
    .line 39
    add-int/lit8 v14, v14, 0x1

    .line 40
    .line 41
    aget-wide v18, v12, v14

    .line 42
    .line 43
    shl-long v18, v18, v17

    .line 44
    .line 45
    not-int v12, v13

    .line 46
    int-to-long v13, v11

    .line 47
    shl-long v18, v18, v12

    .line 48
    .line 49
    or-long v11, v15, v18

    .line 50
    .line 51
    const-wide v15, 0x101010101010101L

    .line 52
    .line 53
    .line 54
    .line 55
    .line 56
    mul-long/2addr v15, v13

    .line 57
    move/from16 v18, v3

    .line 58
    .line 59
    move/from16 v19, v4

    .line 60
    .line 61
    xor-long v3, v11, v15

    .line 62
    .line 63
    const-wide v20, -0x101010101010101L

    .line 64
    .line 65
    .line 66
    .line 67
    .line 68
    add-long v20, v3, v20

    .line 69
    .line 70
    not-long v3, v3

    .line 71
    and-long v20, v20, v3

    .line 72
    .line 73
    const-wide v3, -0x7f7f7f7f7f7f7f80L    # -2.937446524422997E-306

    .line 74
    .line 75
    .line 76
    .line 77
    .line 78
    and-long v20, v20, v3

    .line 79
    .line 80
    :goto_1
    const-wide/16 v22, 0x0

    .line 81
    .line 82
    cmp-long v24, v20, v22

    .line 83
    .line 84
    const-wide/16 v25, -0x1

    .line 85
    .line 86
    if-eqz v24, :cond_0

    .line 87
    .line 88
    invoke-static/range {v20 .. v21}, Ljava/lang/Long;->numberOfTrailingZeros(J)I

    .line 89
    .line 90
    .line 91
    move-result v22

    .line 92
    ushr-int/lit8 v22, v22, 0x3

    .line 93
    .line 94
    add-int v22, v6, v22

    .line 95
    .line 96
    and-int v22, v22, v5

    .line 97
    .line 98
    move-wide/from16 v27, v3

    .line 99
    .line 100
    iget-object v3, v0, Lazx;->b:[I

    .line 101
    .line 102
    aget v3, v3, v22

    .line 103
    .line 104
    if-eq v3, v1, :cond_17

    .line 105
    .line 106
    add-long v25, v20, v25

    .line 107
    .line 108
    and-long v20, v20, v25

    .line 109
    .line 110
    move-wide/from16 v3, v27

    .line 111
    .line 112
    goto :goto_1

    .line 113
    :cond_0
    move-wide/from16 v27, v3

    .line 114
    .line 115
    not-long v3, v11

    .line 116
    const/16 v20, 0x7

    .line 117
    .line 118
    shl-long v29, v3, v20

    .line 119
    .line 120
    and-long v29, v11, v29

    .line 121
    .line 122
    and-long v29, v29, v27

    .line 123
    .line 124
    cmp-long v21, v29, v22

    .line 125
    .line 126
    const/16 v8, 0x8

    .line 127
    .line 128
    if-eqz v21, :cond_18

    .line 129
    .line 130
    if-ne v9, v7, :cond_1

    .line 131
    .line 132
    invoke-static/range {v29 .. v30}, Ljava/lang/Long;->numberOfTrailingZeros(J)I

    .line 133
    .line 134
    .line 135
    move-result v9

    .line 136
    ushr-int/lit8 v9, v9, 0x3

    .line 137
    .line 138
    add-int/2addr v9, v6

    .line 139
    and-int/2addr v9, v5

    .line 140
    :cond_1
    const/16 v21, 0x6

    .line 141
    .line 142
    shl-long v3, v3, v21

    .line 143
    .line 144
    and-long/2addr v11, v3

    .line 145
    and-long v11, v11, v27

    .line 146
    .line 147
    cmp-long v3, v11, v22

    .line 148
    .line 149
    if-eqz v3, :cond_18

    .line 150
    .line 151
    iget v1, v0, Lazx;->f:I

    .line 152
    .line 153
    iget-object v2, v0, Lazx;->a:[J

    .line 154
    .line 155
    shr-int/lit8 v3, v9, 0x3

    .line 156
    .line 157
    aget-wide v3, v2, v3

    .line 158
    .line 159
    and-int/lit8 v5, v9, 0x7

    .line 160
    .line 161
    shl-int/lit8 v5, v5, 0x3

    .line 162
    .line 163
    shr-long/2addr v3, v5

    .line 164
    const-wide/16 v6, 0xff

    .line 165
    .line 166
    and-long/2addr v3, v6

    .line 167
    const-wide/16 v10, 0xfe

    .line 168
    .line 169
    cmp-long v3, v3, v10

    .line 170
    .line 171
    if-nez v3, :cond_2

    .line 172
    .line 173
    move/from16 v3, v17

    .line 174
    .line 175
    goto :goto_2

    .line 176
    :cond_2
    const/4 v3, 0x0

    .line 177
    :goto_2
    if-nez v1, :cond_16

    .line 178
    .line 179
    if-nez v3, :cond_15

    .line 180
    .line 181
    iget v1, v0, Lazx;->d:I

    .line 182
    .line 183
    if-le v1, v8, :cond_e

    .line 184
    .line 185
    iget v3, v0, Lazx;->e:I

    .line 186
    .line 187
    int-to-long v4, v3

    .line 188
    move-wide/from16 v29, v6

    .line 189
    .line 190
    int-to-long v6, v1

    .line 191
    const/4 v9, 0x5

    .line 192
    shl-long/2addr v4, v9

    .line 193
    const-wide/16 v15, 0x19

    .line 194
    .line 195
    mul-long/2addr v6, v15

    .line 196
    cmp-long v4, v4, v6

    .line 197
    .line 198
    if-gtz v4, :cond_f

    .line 199
    .line 200
    if-nez v3, :cond_4

    .line 201
    .line 202
    array-length v1, v2

    .line 203
    if-nez v2, :cond_3

    .line 204
    .line 205
    const-string v3, "<this>"

    .line 206
    .line 207
    invoke-static {v3}, Lacyo;->i(Ljava/lang/String;)V

    .line 208
    .line 209
    .line 210
    :cond_3
    move-wide/from16 v3, v27

    .line 211
    .line 212
    const/4 v5, 0x0

    .line 213
    invoke-static {v2, v5, v1, v3, v4}, Ljava/util/Arrays;->fill([JIIJ)V

    .line 214
    .line 215
    .line 216
    iget-object v1, v0, Lazx;->a:[J

    .line 217
    .line 218
    iget v2, v0, Lazx;->d:I

    .line 219
    .line 220
    ushr-int/lit8 v3, v2, 0x3

    .line 221
    .line 222
    and-int/lit8 v2, v2, 0x7

    .line 223
    .line 224
    shl-int/lit8 v2, v2, 0x3

    .line 225
    .line 226
    aget-wide v4, v1, v3

    .line 227
    .line 228
    shl-long v6, v29, v2

    .line 229
    .line 230
    move v12, v8

    .line 231
    not-long v8, v6

    .line 232
    and-long/2addr v4, v8

    .line 233
    or-long/2addr v4, v6

    .line 234
    aput-wide v4, v1, v3

    .line 235
    .line 236
    invoke-direct {v0}, Lazx;->d()V

    .line 237
    .line 238
    .line 239
    move-wide/from16 v31, v10

    .line 240
    .line 241
    move/from16 v21, v12

    .line 242
    .line 243
    move-wide/from16 v35, v13

    .line 244
    .line 245
    const/16 v24, 0x0

    .line 246
    .line 247
    goto/16 :goto_c

    .line 248
    .line 249
    :cond_4
    move v12, v8

    .line 250
    iget-object v3, v0, Lazx;->b:[I

    .line 251
    .line 252
    iget-object v4, v0, Lazx;->c:[Ljava/lang/Object;

    .line 253
    .line 254
    add-int/lit8 v5, v1, 0x7

    .line 255
    .line 256
    const/4 v6, 0x0

    .line 257
    :goto_3
    shr-int/lit8 v7, v5, 0x3

    .line 258
    .line 259
    if-ge v6, v7, :cond_5

    .line 260
    .line 261
    aget-wide v7, v2, v6

    .line 262
    .line 263
    const-wide v27, -0x7f7f7f7f7f7f7f80L    # -2.937446524422997E-306

    .line 264
    .line 265
    .line 266
    .line 267
    .line 268
    and-long v7, v7, v27

    .line 269
    .line 270
    move-wide/from16 v31, v10

    .line 271
    .line 272
    not-long v10, v7

    .line 273
    ushr-long v7, v7, v20

    .line 274
    .line 275
    add-long/2addr v10, v7

    .line 276
    const-wide v7, -0x101010101010102L

    .line 277
    .line 278
    .line 279
    .line 280
    .line 281
    and-long/2addr v10, v7

    .line 282
    aput-wide v10, v2, v6

    .line 283
    .line 284
    add-int/lit8 v6, v6, 0x1

    .line 285
    .line 286
    move-wide/from16 v10, v31

    .line 287
    .line 288
    goto :goto_3

    .line 289
    :cond_5
    move-wide/from16 v31, v10

    .line 290
    .line 291
    invoke-static {v2}, Lacsp;->k([J)I

    .line 292
    .line 293
    .line 294
    move-result v5

    .line 295
    add-int/lit8 v6, v5, -0x1

    .line 296
    .line 297
    aget-wide v7, v2, v6

    .line 298
    .line 299
    const-wide v9, 0xffffffffffffffL

    .line 300
    .line 301
    .line 302
    .line 303
    .line 304
    and-long/2addr v7, v9

    .line 305
    const-wide/high16 v9, -0x100000000000000L

    .line 306
    .line 307
    or-long/2addr v7, v9

    .line 308
    aput-wide v7, v2, v6

    .line 309
    .line 310
    const/16 v24, 0x0

    .line 311
    .line 312
    aget-wide v6, v2, v24

    .line 313
    .line 314
    aput-wide v6, v2, v5

    .line 315
    .line 316
    iget v5, v0, Lazx;->e:I

    .line 317
    .line 318
    move v6, v5

    .line 319
    const/4 v5, 0x0

    .line 320
    :goto_4
    if-eq v5, v1, :cond_c

    .line 321
    .line 322
    shr-int/lit8 v7, v5, 0x3

    .line 323
    .line 324
    aget-wide v7, v2, v7

    .line 325
    .line 326
    and-int/lit8 v9, v5, 0x7

    .line 327
    .line 328
    shl-int/lit8 v9, v9, 0x3

    .line 329
    .line 330
    shr-long/2addr v7, v9

    .line 331
    and-long v7, v7, v29

    .line 332
    .line 333
    const-wide/16 v10, 0x80

    .line 334
    .line 335
    cmp-long v15, v7, v10

    .line 336
    .line 337
    if-eqz v15, :cond_6

    .line 338
    .line 339
    cmp-long v7, v7, v31

    .line 340
    .line 341
    if-eqz v7, :cond_7

    .line 342
    .line 343
    :cond_6
    add-int/lit8 v5, v5, 0x1

    .line 344
    .line 345
    move/from16 v21, v12

    .line 346
    .line 347
    move-wide/from16 v35, v13

    .line 348
    .line 349
    goto/16 :goto_7

    .line 350
    .line 351
    :cond_7
    add-int/lit8 v6, v6, -0x1

    .line 352
    .line 353
    aget v7, v3, v5

    .line 354
    .line 355
    ushr-int/lit8 v8, v7, 0x10

    .line 356
    .line 357
    xor-int/2addr v7, v8

    .line 358
    mul-int v7, v7, v18

    .line 359
    .line 360
    ushr-int/lit8 v8, v7, 0x10

    .line 361
    .line 362
    xor-int/2addr v7, v8

    .line 363
    and-int/lit8 v8, v7, 0x7f

    .line 364
    .line 365
    ushr-int/lit8 v7, v7, 0x7

    .line 366
    .line 367
    and-int/2addr v7, v1

    .line 368
    move/from16 v16, v7

    .line 369
    .line 370
    const/4 v15, 0x0

    .line 371
    :goto_5
    ushr-int/lit8 v21, v16, 0x3

    .line 372
    .line 373
    and-int/lit8 v25, v16, 0x7

    .line 374
    .line 375
    move-wide/from16 v33, v10

    .line 376
    .line 377
    shl-int/lit8 v10, v25, 0x3

    .line 378
    .line 379
    aget-wide v25, v2, v21

    .line 380
    .line 381
    ushr-long v25, v25, v10

    .line 382
    .line 383
    add-int/lit8 v21, v21, 0x1

    .line 384
    .line 385
    aget-wide v35, v2, v21

    .line 386
    .line 387
    shl-long v35, v35, v17

    .line 388
    .line 389
    not-int v10, v10

    .line 390
    shl-long v35, v35, v10

    .line 391
    .line 392
    or-long v10, v25, v35

    .line 393
    .line 394
    move-wide/from16 v35, v13

    .line 395
    .line 396
    move v14, v12

    .line 397
    not-long v12, v10

    .line 398
    shl-long v12, v12, v20

    .line 399
    .line 400
    and-long/2addr v10, v12

    .line 401
    const-wide v27, -0x7f7f7f7f7f7f7f80L    # -2.937446524422997E-306

    .line 402
    .line 403
    .line 404
    .line 405
    .line 406
    and-long v10, v10, v27

    .line 407
    .line 408
    cmp-long v12, v10, v22

    .line 409
    .line 410
    if-eqz v12, :cond_b

    .line 411
    .line 412
    int-to-long v12, v8

    .line 413
    invoke-static {v10, v11}, Ljava/lang/Long;->numberOfTrailingZeros(J)I

    .line 414
    .line 415
    .line 416
    move-result v8

    .line 417
    ushr-int/lit8 v8, v8, 0x3

    .line 418
    .line 419
    add-int v16, v16, v8

    .line 420
    .line 421
    and-int v16, v16, v1

    .line 422
    .line 423
    sub-int v8, v16, v7

    .line 424
    .line 425
    and-int/2addr v8, v1

    .line 426
    shr-int/lit8 v8, v8, 0x3

    .line 427
    .line 428
    sub-int v7, v5, v7

    .line 429
    .line 430
    and-int/2addr v7, v1

    .line 431
    shr-int/lit8 v7, v7, 0x3

    .line 432
    .line 433
    if-ne v8, v7, :cond_9

    .line 434
    .line 435
    shl-long v7, v29, v9

    .line 436
    .line 437
    ushr-int/lit8 v10, v5, 0x3

    .line 438
    .line 439
    not-long v7, v7

    .line 440
    aget-wide v15, v2, v10

    .line 441
    .line 442
    and-long/2addr v15, v7

    .line 443
    shl-long/2addr v12, v9

    .line 444
    or-long/2addr v15, v12

    .line 445
    aput-wide v15, v2, v10

    .line 446
    .line 447
    invoke-static {v2}, Lacsp;->k([J)I

    .line 448
    .line 449
    .line 450
    move-result v7

    .line 451
    const/16 v24, 0x0

    .line 452
    .line 453
    aget-wide v8, v2, v24

    .line 454
    .line 455
    aput-wide v8, v2, v7

    .line 456
    .line 457
    if-eqz v6, :cond_8

    .line 458
    .line 459
    add-int/lit8 v5, v5, 0x1

    .line 460
    .line 461
    move/from16 v21, v14

    .line 462
    .line 463
    goto :goto_7

    .line 464
    :cond_8
    move/from16 v21, v14

    .line 465
    .line 466
    goto/16 :goto_8

    .line 467
    .line 468
    :cond_9
    ushr-int/lit8 v7, v16, 0x3

    .line 469
    .line 470
    shr-int/lit8 v8, v16, 0x3

    .line 471
    .line 472
    aget-wide v10, v2, v8

    .line 473
    .line 474
    and-int/lit8 v8, v16, 0x7

    .line 475
    .line 476
    shl-int/lit8 v8, v8, 0x3

    .line 477
    .line 478
    shl-long/2addr v12, v8

    .line 479
    move/from16 v21, v14

    .line 480
    .line 481
    shl-long v14, v29, v8

    .line 482
    .line 483
    not-long v14, v14

    .line 484
    shr-long/2addr v10, v8

    .line 485
    and-long v10, v10, v29

    .line 486
    .line 487
    cmp-long v8, v10, v33

    .line 488
    .line 489
    if-nez v8, :cond_a

    .line 490
    .line 491
    shl-long v10, v29, v9

    .line 492
    .line 493
    ushr-int/lit8 v8, v5, 0x3

    .line 494
    .line 495
    not-long v10, v10

    .line 496
    aget-wide v25, v2, v7

    .line 497
    .line 498
    and-long v25, v25, v14

    .line 499
    .line 500
    or-long v25, v25, v12

    .line 501
    .line 502
    aput-wide v25, v2, v7

    .line 503
    .line 504
    aget-wide v12, v2, v8

    .line 505
    .line 506
    and-long/2addr v12, v10

    .line 507
    shl-long v10, v33, v9

    .line 508
    .line 509
    or-long/2addr v12, v10

    .line 510
    aput-wide v12, v2, v8

    .line 511
    .line 512
    aget v7, v3, v5

    .line 513
    .line 514
    aput v7, v3, v16

    .line 515
    .line 516
    const/16 v24, 0x0

    .line 517
    .line 518
    aput v24, v3, v5

    .line 519
    .line 520
    aget-object v7, v4, v5

    .line 521
    .line 522
    aput-object v7, v4, v16

    .line 523
    .line 524
    const/4 v7, 0x0

    .line 525
    aput-object v7, v4, v5

    .line 526
    .line 527
    goto :goto_6

    .line 528
    :cond_a
    aget-wide v8, v2, v7

    .line 529
    .line 530
    and-long/2addr v8, v14

    .line 531
    or-long/2addr v8, v12

    .line 532
    aput-wide v8, v2, v7

    .line 533
    .line 534
    aget v7, v3, v16

    .line 535
    .line 536
    aget v8, v3, v5

    .line 537
    .line 538
    aput v8, v3, v16

    .line 539
    .line 540
    aput v7, v3, v5

    .line 541
    .line 542
    aget-object v7, v4, v16

    .line 543
    .line 544
    aget-object v8, v4, v5

    .line 545
    .line 546
    aput-object v8, v4, v16

    .line 547
    .line 548
    aput-object v7, v4, v5

    .line 549
    .line 550
    add-int/lit8 v5, v5, -0x1

    .line 551
    .line 552
    :goto_6
    invoke-static {v2}, Lacsp;->k([J)I

    .line 553
    .line 554
    .line 555
    move-result v7

    .line 556
    const/16 v24, 0x0

    .line 557
    .line 558
    aget-wide v8, v2, v24

    .line 559
    .line 560
    aput-wide v8, v2, v7

    .line 561
    .line 562
    if-eqz v6, :cond_d

    .line 563
    .line 564
    add-int/lit8 v5, v5, 0x1

    .line 565
    .line 566
    :goto_7
    move/from16 v12, v21

    .line 567
    .line 568
    move-wide/from16 v13, v35

    .line 569
    .line 570
    goto/16 :goto_4

    .line 571
    .line 572
    :cond_b
    move/from16 v21, v14

    .line 573
    .line 574
    add-int/lit8 v15, v15, 0x8

    .line 575
    .line 576
    add-int v16, v16, v15

    .line 577
    .line 578
    and-int v16, v16, v1

    .line 579
    .line 580
    move/from16 v12, v21

    .line 581
    .line 582
    move-wide/from16 v10, v33

    .line 583
    .line 584
    move-wide/from16 v13, v35

    .line 585
    .line 586
    goto/16 :goto_5

    .line 587
    .line 588
    :cond_c
    move/from16 v21, v12

    .line 589
    .line 590
    move-wide/from16 v35, v13

    .line 591
    .line 592
    :goto_8
    const/16 v24, 0x0

    .line 593
    .line 594
    :cond_d
    invoke-direct {v0}, Lazx;->d()V

    .line 595
    .line 596
    .line 597
    goto/16 :goto_c

    .line 598
    .line 599
    :cond_e
    move-wide/from16 v29, v6

    .line 600
    .line 601
    :cond_f
    move/from16 v21, v8

    .line 602
    .line 603
    move-wide/from16 v31, v10

    .line 604
    .line 605
    move-wide/from16 v35, v13

    .line 606
    .line 607
    const/16 v24, 0x0

    .line 608
    .line 609
    sget-object v2, Lbap;->a:[J

    .line 610
    .line 611
    iget-object v2, v0, Lazx;->a:[J

    .line 612
    .line 613
    iget-object v3, v0, Lazx;->b:[I

    .line 614
    .line 615
    iget-object v4, v0, Lazx;->c:[Ljava/lang/Object;

    .line 616
    .line 617
    invoke-static {v1}, Lbap;->b(I)I

    .line 618
    .line 619
    .line 620
    move-result v1

    .line 621
    invoke-direct {v0, v1}, Lazx;->e(I)V

    .line 622
    .line 623
    .line 624
    iget-object v1, v0, Lazx;->a:[J

    .line 625
    .line 626
    iget-object v5, v0, Lazx;->b:[I

    .line 627
    .line 628
    iget-object v6, v0, Lazx;->c:[Ljava/lang/Object;

    .line 629
    .line 630
    iget v7, v0, Lazx;->d:I

    .line 631
    .line 632
    array-length v8, v2

    .line 633
    add-int/lit8 v8, v8, -0x2

    .line 634
    .line 635
    move/from16 v9, v24

    .line 636
    .line 637
    :goto_9
    if-gt v9, v8, :cond_12

    .line 638
    .line 639
    aget-wide v10, v2, v9

    .line 640
    .line 641
    not-long v10, v10

    .line 642
    const-wide v27, -0x7f7f7f7f7f7f7f80L    # -2.937446524422997E-306

    .line 643
    .line 644
    .line 645
    .line 646
    .line 647
    and-long v10, v10, v27

    .line 648
    .line 649
    :goto_a
    cmp-long v12, v10, v22

    .line 650
    .line 651
    if-eqz v12, :cond_11

    .line 652
    .line 653
    shl-int/lit8 v12, v9, 0x3

    .line 654
    .line 655
    invoke-static {v10, v11}, Ljava/lang/Long;->numberOfTrailingZeros(J)I

    .line 656
    .line 657
    .line 658
    move-result v13

    .line 659
    ushr-int/lit8 v13, v13, 0x3

    .line 660
    .line 661
    add-int/2addr v12, v13

    .line 662
    aget v13, v3, v12

    .line 663
    .line 664
    ushr-int/lit8 v14, v13, 0x10

    .line 665
    .line 666
    xor-int/2addr v14, v13

    .line 667
    mul-int v14, v14, v18

    .line 668
    .line 669
    ushr-int/lit8 v15, v14, 0x10

    .line 670
    .line 671
    xor-int/2addr v14, v15

    .line 672
    ushr-int/lit8 v15, v14, 0x7

    .line 673
    .line 674
    and-int/2addr v15, v7

    .line 675
    move/from16 v16, v15

    .line 676
    .line 677
    move/from16 v15, v24

    .line 678
    .line 679
    :goto_b
    ushr-int/lit8 v33, v16, 0x3

    .line 680
    .line 681
    and-int/lit8 v34, v16, 0x7

    .line 682
    .line 683
    move-object/from16 p1, v1

    .line 684
    .line 685
    shl-int/lit8 v1, v34, 0x3

    .line 686
    .line 687
    aget-wide v37, p1, v33

    .line 688
    .line 689
    ushr-long v37, v37, v1

    .line 690
    .line 691
    add-int/lit8 v33, v33, 0x1

    .line 692
    .line 693
    aget-wide v33, p1, v33

    .line 694
    .line 695
    shl-long v33, v33, v17

    .line 696
    .line 697
    not-int v1, v1

    .line 698
    shl-long v33, v33, v1

    .line 699
    .line 700
    move-object/from16 v39, v2

    .line 701
    .line 702
    or-long v1, v37, v33

    .line 703
    .line 704
    move-object/from16 v33, v3

    .line 705
    .line 706
    move-object/from16 v34, v4

    .line 707
    .line 708
    not-long v3, v1

    .line 709
    shl-long v3, v3, v20

    .line 710
    .line 711
    and-long/2addr v1, v3

    .line 712
    const-wide v27, -0x7f7f7f7f7f7f7f80L    # -2.937446524422997E-306

    .line 713
    .line 714
    .line 715
    .line 716
    .line 717
    and-long v1, v1, v27

    .line 718
    .line 719
    cmp-long v3, v1, v22

    .line 720
    .line 721
    if-eqz v3, :cond_10

    .line 722
    .line 723
    invoke-static {v1, v2}, Ljava/lang/Long;->numberOfTrailingZeros(J)I

    .line 724
    .line 725
    .line 726
    move-result v1

    .line 727
    ushr-int/lit8 v1, v1, 0x3

    .line 728
    .line 729
    add-int v16, v16, v1

    .line 730
    .line 731
    and-int v16, v16, v7

    .line 732
    .line 733
    and-int/lit8 v14, v14, 0x7f

    .line 734
    .line 735
    ushr-int/lit8 v1, v16, 0x3

    .line 736
    .line 737
    and-int/lit8 v2, v16, 0x7

    .line 738
    .line 739
    shl-int/lit8 v2, v2, 0x3

    .line 740
    .line 741
    aget-wide v3, p1, v1

    .line 742
    .line 743
    move v15, v1

    .line 744
    move/from16 v37, v2

    .line 745
    .line 746
    shl-long v1, v29, v37

    .line 747
    .line 748
    not-long v1, v1

    .line 749
    and-long/2addr v3, v1

    .line 750
    int-to-long v1, v14

    .line 751
    shl-long v1, v1, v37

    .line 752
    .line 753
    or-long/2addr v3, v1

    .line 754
    aput-wide v3, p1, v15

    .line 755
    .line 756
    add-int/lit8 v1, v16, -0x7

    .line 757
    .line 758
    and-int/2addr v1, v7

    .line 759
    add-int/lit8 v1, v1, 0x7

    .line 760
    .line 761
    shr-int/lit8 v1, v1, 0x3

    .line 762
    .line 763
    aput-wide v3, p1, v1

    .line 764
    .line 765
    aput v13, v5, v16

    .line 766
    .line 767
    aget-object v1, v34, v12

    .line 768
    .line 769
    aput-object v1, v6, v16

    .line 770
    .line 771
    add-long v1, v10, v25

    .line 772
    .line 773
    and-long/2addr v10, v1

    .line 774
    move-object/from16 v1, p1

    .line 775
    .line 776
    move-object/from16 v3, v33

    .line 777
    .line 778
    move-object/from16 v4, v34

    .line 779
    .line 780
    move-object/from16 v2, v39

    .line 781
    .line 782
    goto/16 :goto_a

    .line 783
    .line 784
    :cond_10
    add-int/lit8 v15, v15, 0x8

    .line 785
    .line 786
    add-int v16, v16, v15

    .line 787
    .line 788
    and-int v16, v16, v7

    .line 789
    .line 790
    move-object/from16 v1, p1

    .line 791
    .line 792
    move-object/from16 v3, v33

    .line 793
    .line 794
    move-object/from16 v4, v34

    .line 795
    .line 796
    move-object/from16 v2, v39

    .line 797
    .line 798
    goto :goto_b

    .line 799
    :cond_11
    add-int/lit8 v9, v9, 0x1

    .line 800
    .line 801
    goto/16 :goto_9

    .line 802
    .line 803
    :cond_12
    :goto_c
    iget-object v1, v0, Lazx;->a:[J

    .line 804
    .line 805
    iget v3, v0, Lazx;->d:I

    .line 806
    .line 807
    and-int v4, v19, v3

    .line 808
    .line 809
    move/from16 v5, v24

    .line 810
    .line 811
    :goto_d
    ushr-int/lit8 v2, v4, 0x3

    .line 812
    .line 813
    and-int/lit8 v6, v4, 0x7

    .line 814
    .line 815
    shl-int/lit8 v6, v6, 0x3

    .line 816
    .line 817
    aget-wide v7, v1, v2

    .line 818
    .line 819
    ushr-long/2addr v7, v6

    .line 820
    add-int/lit8 v2, v2, 0x1

    .line 821
    .line 822
    aget-wide v9, v1, v2

    .line 823
    .line 824
    shl-long v9, v9, v17

    .line 825
    .line 826
    not-int v2, v6

    .line 827
    shl-long/2addr v9, v2

    .line 828
    or-long/2addr v7, v9

    .line 829
    not-long v9, v7

    .line 830
    shl-long v9, v9, v20

    .line 831
    .line 832
    and-long/2addr v7, v9

    .line 833
    const-wide v27, -0x7f7f7f7f7f7f7f80L    # -2.937446524422997E-306

    .line 834
    .line 835
    .line 836
    .line 837
    .line 838
    and-long v7, v7, v27

    .line 839
    .line 840
    cmp-long v2, v7, v22

    .line 841
    .line 842
    if-eqz v2, :cond_14

    .line 843
    .line 844
    invoke-static {v7, v8}, Ljava/lang/Long;->numberOfTrailingZeros(J)I

    .line 845
    .line 846
    .line 847
    move-result v2

    .line 848
    ushr-int/lit8 v2, v2, 0x3

    .line 849
    .line 850
    add-int/2addr v4, v2

    .line 851
    and-int/2addr v4, v3

    .line 852
    shr-int/lit8 v2, v4, 0x3

    .line 853
    .line 854
    aget-wide v5, v1, v2

    .line 855
    .line 856
    and-int/lit8 v2, v4, 0x7

    .line 857
    .line 858
    shl-int/lit8 v2, v2, 0x3

    .line 859
    .line 860
    shr-long/2addr v5, v2

    .line 861
    and-long v5, v5, v29

    .line 862
    .line 863
    cmp-long v5, v5, v31

    .line 864
    .line 865
    if-nez v5, :cond_13

    .line 866
    .line 867
    move/from16 v8, v24

    .line 868
    .line 869
    goto :goto_e

    .line 870
    :cond_13
    move/from16 v8, v17

    .line 871
    .line 872
    :goto_e
    ushr-int/lit8 v5, v4, 0x3

    .line 873
    .line 874
    aget-wide v6, v1, v5

    .line 875
    .line 876
    shl-long v9, v29, v2

    .line 877
    .line 878
    not-long v9, v9

    .line 879
    and-long/2addr v6, v9

    .line 880
    shl-long v13, v35, v2

    .line 881
    .line 882
    or-long/2addr v6, v13

    .line 883
    aput-wide v6, v1, v5

    .line 884
    .line 885
    add-int/lit8 v2, v4, -0x7

    .line 886
    .line 887
    and-int/2addr v2, v3

    .line 888
    add-int/lit8 v2, v2, 0x7

    .line 889
    .line 890
    shr-int/lit8 v2, v2, 0x3

    .line 891
    .line 892
    aput-wide v6, v1, v2

    .line 893
    .line 894
    iget v1, v0, Lazx;->e:I

    .line 895
    .line 896
    add-int/lit8 v1, v1, 0x1

    .line 897
    .line 898
    iput v1, v0, Lazx;->e:I

    .line 899
    .line 900
    iget v1, v0, Lazx;->f:I

    .line 901
    .line 902
    sub-int/2addr v1, v8

    .line 903
    iput v1, v0, Lazx;->f:I

    .line 904
    .line 905
    not-int v0, v4

    .line 906
    goto :goto_10

    .line 907
    :cond_14
    add-int/lit8 v5, v5, 0x8

    .line 908
    .line 909
    add-int/2addr v4, v5

    .line 910
    and-int/2addr v4, v3

    .line 911
    goto :goto_d

    .line 912
    :cond_15
    const/16 v24, 0x0

    .line 913
    .line 914
    move/from16 v3, v17

    .line 915
    .line 916
    move/from16 v8, v24

    .line 917
    .line 918
    goto :goto_f

    .line 919
    :cond_16
    move v8, v1

    .line 920
    :goto_f
    move-wide/from16 v29, v6

    .line 921
    .line 922
    iget v1, v0, Lazx;->d:I

    .line 923
    .line 924
    const-wide/16 v6, 0x7f

    .line 925
    .line 926
    and-long/2addr v15, v6

    .line 927
    ushr-int/lit8 v4, v9, 0x3

    .line 928
    .line 929
    aget-wide v6, v2, v4

    .line 930
    .line 931
    shl-long v10, v29, v5

    .line 932
    .line 933
    not-long v10, v10

    .line 934
    and-long/2addr v6, v10

    .line 935
    shl-long/2addr v15, v5

    .line 936
    or-long/2addr v6, v15

    .line 937
    aput-wide v6, v2, v4

    .line 938
    .line 939
    add-int/lit8 v4, v9, -0x7

    .line 940
    .line 941
    and-int/2addr v4, v1

    .line 942
    add-int/lit8 v4, v4, 0x7

    .line 943
    .line 944
    shr-int/lit8 v4, v4, 0x3

    .line 945
    .line 946
    aput-wide v6, v2, v4

    .line 947
    .line 948
    iget v1, v0, Lazx;->e:I

    .line 949
    .line 950
    add-int/lit8 v1, v1, 0x1

    .line 951
    .line 952
    iput v1, v0, Lazx;->e:I

    .line 953
    .line 954
    xor-int/lit8 v3, v3, 0x1

    .line 955
    .line 956
    sub-int/2addr v8, v3

    .line 957
    iput v8, v0, Lazx;->f:I

    .line 958
    .line 959
    not-int v0, v9

    .line 960
    :goto_10
    move/from16 v22, v0

    .line 961
    .line 962
    :cond_17
    return v22

    .line 963
    :cond_18
    move/from16 v21, v8

    .line 964
    .line 965
    add-int/lit8 v10, v10, 0x8

    .line 966
    .line 967
    add-int/2addr v6, v10

    .line 968
    and-int/2addr v6, v5

    .line 969
    move/from16 v3, v18

    .line 970
    .line 971
    move/from16 v4, v19

    .line 972
    .line 973
    goto/16 :goto_0
.end method

.method public final c(ILjava/lang/Object;)V
    .locals 2

    .line 1
    invoke-virtual {p0, p1}, Lazx;->b(I)I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-gez v0, :cond_0

    .line 6
    .line 7
    not-int v0, v0

    .line 8
    :cond_0
    iget-object v1, p0, Lazx;->b:[I

    .line 9
    .line 10
    aput p1, v1, v0

    .line 11
    .line 12
    iget-object p0, p0, Lazx;->c:[Ljava/lang/Object;

    .line 13
    .line 14
    aput-object p2, p0, v0

    .line 15
    .line 16
    return-void
.end method

.method public final equals(Ljava/lang/Object;)Z
    .locals 28

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    if-ne v1, v0, :cond_0

    .line 6
    .line 7
    const/4 v2, 0x1

    .line 8
    return v2

    .line 9
    :cond_0
    instance-of v3, v1, Lazx;

    .line 10
    .line 11
    if-eqz v3, :cond_4

    .line 12
    .line 13
    check-cast v1, Lazx;

    .line 14
    .line 15
    iget v3, v1, Lazx;->e:I

    .line 16
    .line 17
    iget v5, v0, Lazx;->e:I

    .line 18
    .line 19
    if-ne v3, v5, :cond_4

    .line 20
    .line 21
    iget-object v3, v0, Lazx;->b:[I

    .line 22
    .line 23
    iget-object v5, v0, Lazx;->c:[Ljava/lang/Object;

    .line 24
    .line 25
    iget-object v0, v0, Lazx;->a:[J

    .line 26
    .line 27
    array-length v6, v0

    .line 28
    add-int/lit8 v6, v6, -0x2

    .line 29
    .line 30
    const/4 v7, 0x0

    .line 31
    :goto_0
    if-gt v7, v6, :cond_7

    .line 32
    .line 33
    aget-wide v8, v0, v7

    .line 34
    .line 35
    not-long v8, v8

    .line 36
    const-wide v10, -0x7f7f7f7f7f7f7f80L    # -2.937446524422997E-306

    .line 37
    .line 38
    .line 39
    .line 40
    .line 41
    and-long/2addr v8, v10

    .line 42
    :goto_1
    const-wide/16 v12, 0x0

    .line 43
    .line 44
    cmp-long v14, v8, v12

    .line 45
    .line 46
    if-eqz v14, :cond_6

    .line 47
    .line 48
    shl-int/lit8 v14, v7, 0x3

    .line 49
    .line 50
    invoke-static {v8, v9}, Ljava/lang/Long;->numberOfTrailingZeros(J)I

    .line 51
    .line 52
    .line 53
    move-result v15

    .line 54
    ushr-int/lit8 v15, v15, 0x3

    .line 55
    .line 56
    add-int/2addr v14, v15

    .line 57
    aget v15, v3, v14

    .line 58
    .line 59
    aget-object v14, v5, v14

    .line 60
    .line 61
    const-wide/16 v16, -0x1

    .line 62
    .line 63
    if-nez v14, :cond_3

    .line 64
    .line 65
    invoke-virtual {v1, v15}, Lazx;->a(I)Ljava/lang/Object;

    .line 66
    .line 67
    .line 68
    move-result-object v14

    .line 69
    if-nez v14, :cond_4

    .line 70
    .line 71
    ushr-int/lit8 v14, v15, 0x10

    .line 72
    .line 73
    xor-int/2addr v14, v15

    .line 74
    const/16 v18, 0x1

    .line 75
    .line 76
    iget v2, v1, Lazx;->d:I

    .line 77
    .line 78
    const v19, -0x3361d2af    # -8.293031E7f

    .line 79
    .line 80
    .line 81
    mul-int v14, v14, v19

    .line 82
    .line 83
    ushr-int/lit8 v19, v14, 0x10

    .line 84
    .line 85
    xor-int v14, v14, v19

    .line 86
    .line 87
    ushr-int/lit8 v19, v14, 0x7

    .line 88
    .line 89
    and-int v19, v19, v2

    .line 90
    .line 91
    const/16 v20, 0x0

    .line 92
    .line 93
    :goto_2
    and-int/lit8 v4, v14, 0x7f

    .line 94
    .line 95
    move-wide/from16 p0, v10

    .line 96
    .line 97
    iget-object v10, v1, Lazx;->a:[J

    .line 98
    .line 99
    ushr-int/lit8 v11, v19, 0x3

    .line 100
    .line 101
    and-int/lit8 v21, v19, 0x7

    .line 102
    .line 103
    move-wide/from16 v22, v12

    .line 104
    .line 105
    shl-int/lit8 v12, v21, 0x3

    .line 106
    .line 107
    aget-wide v24, v10, v11

    .line 108
    .line 109
    ushr-long v24, v24, v12

    .line 110
    .line 111
    add-int/lit8 v11, v11, 0x1

    .line 112
    .line 113
    aget-wide v26, v10, v11

    .line 114
    .line 115
    shl-long v26, v26, v18

    .line 116
    .line 117
    int-to-long v10, v4

    .line 118
    not-int v4, v12

    .line 119
    shl-long v26, v26, v4

    .line 120
    .line 121
    or-long v12, v24, v26

    .line 122
    .line 123
    const-wide v24, 0x101010101010101L

    .line 124
    .line 125
    .line 126
    .line 127
    .line 128
    mul-long v10, v10, v24

    .line 129
    .line 130
    xor-long/2addr v10, v12

    .line 131
    const-wide v24, -0x101010101010101L

    .line 132
    .line 133
    .line 134
    .line 135
    .line 136
    add-long v24, v10, v24

    .line 137
    .line 138
    not-long v10, v10

    .line 139
    and-long v24, v24, v10

    .line 140
    .line 141
    and-long v24, v24, p0

    .line 142
    .line 143
    :goto_3
    cmp-long v4, v24, v22

    .line 144
    .line 145
    if-eqz v4, :cond_2

    .line 146
    .line 147
    invoke-static/range {v24 .. v25}, Ljava/lang/Long;->numberOfTrailingZeros(J)I

    .line 148
    .line 149
    .line 150
    move-result v4

    .line 151
    ushr-int/lit8 v4, v4, 0x3

    .line 152
    .line 153
    add-int v4, v19, v4

    .line 154
    .line 155
    and-int/2addr v4, v2

    .line 156
    iget-object v10, v1, Lazx;->b:[I

    .line 157
    .line 158
    aget v10, v10, v4

    .line 159
    .line 160
    if-ne v10, v15, :cond_1

    .line 161
    .line 162
    if-ltz v4, :cond_4

    .line 163
    .line 164
    goto :goto_4

    .line 165
    :cond_1
    add-long v10, v24, v16

    .line 166
    .line 167
    and-long v24, v24, v10

    .line 168
    .line 169
    goto :goto_3

    .line 170
    :cond_2
    not-long v10, v12

    .line 171
    const/4 v4, 0x6

    .line 172
    shl-long/2addr v10, v4

    .line 173
    and-long/2addr v12, v10

    .line 174
    and-long v12, v12, p0

    .line 175
    .line 176
    cmp-long v4, v12, v22

    .line 177
    .line 178
    if-nez v4, :cond_4

    .line 179
    .line 180
    add-int/lit8 v20, v20, 0x8

    .line 181
    .line 182
    add-int v19, v19, v20

    .line 183
    .line 184
    and-int v19, v19, v2

    .line 185
    .line 186
    move-wide/from16 v10, p0

    .line 187
    .line 188
    move-wide/from16 v12, v22

    .line 189
    .line 190
    goto :goto_2

    .line 191
    :cond_3
    move-wide/from16 p0, v10

    .line 192
    .line 193
    invoke-virtual {v1, v15}, Lazx;->a(I)Ljava/lang/Object;

    .line 194
    .line 195
    .line 196
    move-result-object v2

    .line 197
    invoke-static {v14, v2}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 198
    .line 199
    .line 200
    move-result v2

    .line 201
    if-nez v2, :cond_5

    .line 202
    .line 203
    :cond_4
    const/4 v2, 0x0

    .line 204
    goto :goto_5

    .line 205
    :cond_5
    :goto_4
    add-long v16, v8, v16

    .line 206
    .line 207
    and-long v8, v8, v16

    .line 208
    .line 209
    move-wide/from16 v10, p0

    .line 210
    .line 211
    goto/16 :goto_1

    .line 212
    .line 213
    :cond_6
    add-int/lit8 v7, v7, 0x1

    .line 214
    .line 215
    goto/16 :goto_0

    .line 216
    .line 217
    :cond_7
    const/16 v18, 0x1

    .line 218
    .line 219
    move/from16 v2, v18

    .line 220
    .line 221
    :goto_5
    return v2
.end method

.method public final hashCode()I
    .locals 10

    .line 1
    iget-object v0, p0, Lazx;->b:[I

    .line 2
    .line 3
    iget-object v1, p0, Lazx;->c:[Ljava/lang/Object;

    .line 4
    .line 5
    iget-object p0, p0, Lazx;->a:[J

    .line 6
    .line 7
    array-length v2, p0

    .line 8
    add-int/lit8 v2, v2, -0x2

    .line 9
    .line 10
    const/4 v3, 0x0

    .line 11
    move v4, v3

    .line 12
    move v5, v4

    .line 13
    :goto_0
    if-gt v4, v2, :cond_2

    .line 14
    .line 15
    aget-wide v6, p0, v4

    .line 16
    .line 17
    not-long v6, v6

    .line 18
    const-wide v8, -0x7f7f7f7f7f7f7f80L    # -2.937446524422997E-306

    .line 19
    .line 20
    .line 21
    .line 22
    .line 23
    and-long/2addr v6, v8

    .line 24
    :goto_1
    const-wide/16 v8, 0x0

    .line 25
    .line 26
    cmp-long v8, v6, v8

    .line 27
    .line 28
    if-eqz v8, :cond_1

    .line 29
    .line 30
    shl-int/lit8 v8, v4, 0x3

    .line 31
    .line 32
    invoke-static {v6, v7}, Ljava/lang/Long;->numberOfTrailingZeros(J)I

    .line 33
    .line 34
    .line 35
    move-result v9

    .line 36
    ushr-int/lit8 v9, v9, 0x3

    .line 37
    .line 38
    add-int/2addr v8, v9

    .line 39
    aget v9, v0, v8

    .line 40
    .line 41
    aget-object v8, v1, v8

    .line 42
    .line 43
    if-eqz v8, :cond_0

    .line 44
    .line 45
    invoke-virtual {v8}, Ljava/lang/Object;->hashCode()I

    .line 46
    .line 47
    .line 48
    move-result v8

    .line 49
    goto :goto_2

    .line 50
    :cond_0
    move v8, v3

    .line 51
    :goto_2
    xor-int/2addr v9, v8

    .line 52
    add-int/2addr v5, v9

    .line 53
    const-wide/16 v8, -0x1

    .line 54
    .line 55
    add-long/2addr v8, v6

    .line 56
    and-long/2addr v6, v8

    .line 57
    goto :goto_1

    .line 58
    :cond_1
    add-int/lit8 v4, v4, 0x1

    .line 59
    .line 60
    goto :goto_0

    .line 61
    :cond_2
    return v5
.end method

.method public final toString()Ljava/lang/String;
    .locals 11

    .line 1
    iget v0, p0, Lazx;->e:I

    .line 2
    .line 3
    if-eqz v0, :cond_4

    .line 4
    .line 5
    new-instance v0, Ljava/lang/StringBuilder;

    .line 6
    .line 7
    const-string v1, "{"

    .line 8
    .line 9
    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 10
    .line 11
    .line 12
    iget-object v1, p0, Lazx;->b:[I

    .line 13
    .line 14
    iget-object v2, p0, Lazx;->c:[Ljava/lang/Object;

    .line 15
    .line 16
    iget-object v3, p0, Lazx;->a:[J

    .line 17
    .line 18
    array-length v4, v3

    .line 19
    add-int/lit8 v4, v4, -0x2

    .line 20
    .line 21
    const/4 v5, 0x0

    .line 22
    move v6, v5

    .line 23
    :goto_0
    if-gt v5, v4, :cond_3

    .line 24
    .line 25
    aget-wide v7, v3, v5

    .line 26
    .line 27
    not-long v7, v7

    .line 28
    const-wide v9, -0x7f7f7f7f7f7f7f80L    # -2.937446524422997E-306

    .line 29
    .line 30
    .line 31
    .line 32
    .line 33
    and-long/2addr v7, v9

    .line 34
    :goto_1
    const-wide/16 v9, 0x0

    .line 35
    .line 36
    cmp-long v9, v7, v9

    .line 37
    .line 38
    if-eqz v9, :cond_2

    .line 39
    .line 40
    shl-int/lit8 v9, v5, 0x3

    .line 41
    .line 42
    invoke-static {v7, v8}, Ljava/lang/Long;->numberOfTrailingZeros(J)I

    .line 43
    .line 44
    .line 45
    move-result v10

    .line 46
    ushr-int/lit8 v10, v10, 0x3

    .line 47
    .line 48
    add-int/2addr v9, v10

    .line 49
    aget v10, v1, v9

    .line 50
    .line 51
    aget-object v9, v2, v9

    .line 52
    .line 53
    invoke-virtual {v0, v10}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 54
    .line 55
    .line 56
    const/16 v10, 0x3d

    .line 57
    .line 58
    invoke-virtual {v0, v10}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 59
    .line 60
    .line 61
    if-ne v9, p0, :cond_0

    .line 62
    .line 63
    const-string v9, "(this)"

    .line 64
    .line 65
    :cond_0
    invoke-virtual {v0, v9}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 66
    .line 67
    .line 68
    add-int/lit8 v6, v6, 0x1

    .line 69
    .line 70
    iget v9, p0, Lazx;->e:I

    .line 71
    .line 72
    if-ge v6, v9, :cond_1

    .line 73
    .line 74
    const-string v9, ", "

    .line 75
    .line 76
    invoke-virtual {v0, v9}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 77
    .line 78
    .line 79
    :cond_1
    const-wide/16 v9, -0x1

    .line 80
    .line 81
    add-long/2addr v9, v7

    .line 82
    and-long/2addr v7, v9

    .line 83
    goto :goto_1

    .line 84
    :cond_2
    add-int/lit8 v5, v5, 0x1

    .line 85
    .line 86
    goto :goto_0

    .line 87
    :cond_3
    const/16 p0, 0x7d

    .line 88
    .line 89
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 90
    .line 91
    .line 92
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 93
    .line 94
    .line 95
    move-result-object p0

    .line 96
    goto :goto_2

    .line 97
    :cond_4
    const-string p0, "{}"

    .line 98
    .line 99
    :goto_2
    return-object p0
.end method
