.class final Lxlw;
.super Lxlu;
.source "PG"


# instance fields
.field private final a:[B

.field private b:I

.field private c:Z

.field private d:J

.field private e:J

.field private f:J

.field private g:J

.field private h:J

.field private i:J

.field private j:J


# direct methods
.method public constructor <init>()V
    .locals 1

    .line 1
    invoke-direct {p0}, Lxlu;-><init>()V

    .line 2
    .line 3
    .line 4
    const/16 v0, 0x80

    .line 5
    .line 6
    new-array v0, v0, [B

    .line 7
    .line 8
    iput-object v0, p0, Lxlw;->a:[B

    .line 9
    .line 10
    return-void
.end method

.method private final b([BII)V
    .locals 33

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    iget-boolean v2, v0, Lxlw;->c:Z

    .line 6
    .line 7
    if-nez v2, :cond_0

    .line 8
    .line 9
    invoke-static/range {p1 .. p2}, Lxmk;->b([BI)J

    .line 10
    .line 11
    .line 12
    move-result-wide v2

    .line 13
    const-wide v4, 0x1529cba0ca458ffL

    .line 14
    .line 15
    .line 16
    .line 17
    .line 18
    add-long/2addr v2, v4

    .line 19
    iput-wide v2, v0, Lxlw;->d:J

    .line 20
    .line 21
    const-wide v2, 0x226bb95b4e64b6d4L    # 7.104748899679321E-143

    .line 22
    .line 23
    .line 24
    .line 25
    .line 26
    iput-wide v2, v0, Lxlw;->e:J

    .line 27
    .line 28
    const-wide v2, 0x134a747f856d0526L    # 9.592726139023731E-216

    .line 29
    .line 30
    .line 31
    .line 32
    .line 33
    iput-wide v2, v0, Lxlw;->f:J

    .line 34
    .line 35
    const/4 v2, 0x1

    .line 36
    iput-boolean v2, v0, Lxlw;->c:Z

    .line 37
    .line 38
    :cond_0
    iget-wide v2, v0, Lxlw;->d:J

    .line 39
    .line 40
    iget-wide v4, v0, Lxlw;->e:J

    .line 41
    .line 42
    iget-wide v6, v0, Lxlw;->f:J

    .line 43
    .line 44
    iget-wide v8, v0, Lxlw;->g:J

    .line 45
    .line 46
    iget-wide v10, v0, Lxlw;->h:J

    .line 47
    .line 48
    iget-wide v12, v0, Lxlw;->i:J

    .line 49
    .line 50
    iget-wide v14, v0, Lxlw;->j:J

    .line 51
    .line 52
    move-wide v15, v14

    .line 53
    move-wide v13, v12

    .line 54
    move-wide v11, v10

    .line 55
    move-wide v9, v8

    .line 56
    move-wide v7, v6

    .line 57
    move-wide v5, v4

    .line 58
    move-wide v3, v2

    .line 59
    move/from16 v2, p2

    .line 60
    .line 61
    :goto_0
    move-wide/from16 v17, v3

    .line 62
    .line 63
    add-int/lit8 v3, v2, 0x8

    .line 64
    .line 65
    invoke-static {v1, v3}, Lxmk;->b([BI)J

    .line 66
    .line 67
    .line 68
    move-result-wide v3

    .line 69
    move-wide/from16 v19, v3

    .line 70
    .line 71
    add-int/lit8 v3, v2, 0x28

    .line 72
    .line 73
    invoke-static {v1, v3}, Lxmk;->b([BI)J

    .line 74
    .line 75
    .line 76
    move-result-wide v3

    .line 77
    move-wide/from16 v21, v3

    .line 78
    .line 79
    add-int/lit8 v3, v2, 0x30

    .line 80
    .line 81
    invoke-static {v1, v3}, Lxmk;->b([BI)J

    .line 82
    .line 83
    .line 84
    move-result-wide v3

    .line 85
    add-long v17, v17, v5

    .line 86
    .line 87
    add-long v17, v17, v9

    .line 88
    .line 89
    move-wide/from16 v23, v3

    .line 90
    .line 91
    add-long v3, v17, v19

    .line 92
    .line 93
    move-wide/from16 v17, v5

    .line 94
    .line 95
    const/16 v5, 0x25

    .line 96
    .line 97
    invoke-static {v3, v4, v5}, Ljava/lang/Long;->rotateRight(JI)J

    .line 98
    .line 99
    .line 100
    move-result-wide v3

    .line 101
    const-wide v5, -0x4b6d499041670d8dL    # -1.9079014105469082E-55

    .line 102
    .line 103
    .line 104
    .line 105
    .line 106
    mul-long/2addr v3, v5

    .line 107
    add-long v17, v17, v11

    .line 108
    .line 109
    move-wide/from16 v25, v5

    .line 110
    .line 111
    add-long v5, v17, v23

    .line 112
    .line 113
    move-wide/from16 v17, v3

    .line 114
    .line 115
    const/16 v3, 0x2a

    .line 116
    .line 117
    invoke-static {v5, v6, v3}, Ljava/lang/Long;->rotateRight(JI)J

    .line 118
    .line 119
    .line 120
    move-result-wide v3

    .line 121
    mul-long v3, v3, v25

    .line 122
    .line 123
    add-long v9, v9, v21

    .line 124
    .line 125
    add-long/2addr v7, v13

    .line 126
    const/16 v5, 0x21

    .line 127
    .line 128
    invoke-static {v7, v8, v5}, Ljava/lang/Long;->rotateRight(JI)J

    .line 129
    .line 130
    .line 131
    move-result-wide v5

    .line 132
    mul-long v5, v5, v25

    .line 133
    .line 134
    invoke-static {v1, v2}, Lxmk;->b([BI)J

    .line 135
    .line 136
    .line 137
    move-result-wide v7

    .line 138
    move/from16 p2, v2

    .line 139
    .line 140
    add-int/lit8 v2, p2, 0x10

    .line 141
    .line 142
    invoke-static {v1, v2}, Lxmk;->b([BI)J

    .line 143
    .line 144
    .line 145
    move-result-wide v27

    .line 146
    add-int/lit8 v2, p2, 0x18

    .line 147
    .line 148
    invoke-static {v1, v2}, Lxmk;->b([BI)J

    .line 149
    .line 150
    .line 151
    move-result-wide v29

    .line 152
    mul-long v11, v11, v25

    .line 153
    .line 154
    add-long/2addr v11, v7

    .line 155
    xor-long v7, v17, v15

    .line 156
    .line 157
    add-long/2addr v13, v7

    .line 158
    add-long/2addr v13, v11

    .line 159
    add-long v13, v13, v29

    .line 160
    .line 161
    add-long v17, v19, v27

    .line 162
    .line 163
    move-wide/from16 v19, v3

    .line 164
    .line 165
    add-long v2, v11, v17

    .line 166
    .line 167
    const/16 v4, 0x15

    .line 168
    .line 169
    invoke-static {v13, v14, v4}, Ljava/lang/Long;->rotateRight(JI)J

    .line 170
    .line 171
    .line 172
    move-result-wide v13

    .line 173
    const/16 v4, 0x2c

    .line 174
    .line 175
    invoke-static {v2, v3, v4}, Ljava/lang/Long;->rotateRight(JI)J

    .line 176
    .line 177
    .line 178
    move-result-wide v25

    .line 179
    add-long v13, v13, v25

    .line 180
    .line 181
    add-long v2, v2, v29

    .line 182
    .line 183
    add-int/lit8 v4, p2, 0x20

    .line 184
    .line 185
    invoke-static {v1, v4}, Lxmk;->b([BI)J

    .line 186
    .line 187
    .line 188
    move-result-wide v25

    .line 189
    add-int/lit8 v4, p2, 0x38

    .line 190
    .line 191
    invoke-static {v1, v4}, Lxmk;->b([BI)J

    .line 192
    .line 193
    .line 194
    move-result-wide v29

    .line 195
    add-long/2addr v15, v5

    .line 196
    add-long v15, v15, v25

    .line 197
    .line 198
    add-long v9, v19, v9

    .line 199
    .line 200
    add-long v27, v9, v27

    .line 201
    .line 202
    add-long v27, v27, v15

    .line 203
    .line 204
    move-wide/from16 v19, v11

    .line 205
    .line 206
    add-long v11, v27, v29

    .line 207
    .line 208
    add-long v21, v21, v23

    .line 209
    .line 210
    move-wide/from16 v23, v13

    .line 211
    .line 212
    add-long v13, v15, v21

    .line 213
    .line 214
    const/16 v4, 0x15

    .line 215
    .line 216
    invoke-static {v11, v12, v4}, Ljava/lang/Long;->rotateRight(JI)J

    .line 217
    .line 218
    .line 219
    move-result-wide v11

    .line 220
    const/16 v4, 0x2c

    .line 221
    .line 222
    invoke-static {v13, v14, v4}, Ljava/lang/Long;->rotateRight(JI)J

    .line 223
    .line 224
    .line 225
    move-result-wide v17

    .line 226
    add-long v11, v11, v17

    .line 227
    .line 228
    add-long v13, v13, v29

    .line 229
    .line 230
    add-long/2addr v11, v15

    .line 231
    move-wide v15, v11

    .line 232
    add-long v11, v23, v19

    .line 233
    .line 234
    add-int/lit8 v4, p2, 0x40

    .line 235
    .line 236
    move/from16 v1, p3

    .line 237
    .line 238
    if-eq v4, v1, :cond_1

    .line 239
    .line 240
    move-wide/from16 v31, v2

    .line 241
    .line 242
    move v2, v4

    .line 243
    move-wide v3, v5

    .line 244
    move-wide v5, v9

    .line 245
    move-wide/from16 v9, v31

    .line 246
    .line 247
    move-object/from16 v1, p1

    .line 248
    .line 249
    goto/16 :goto_0

    .line 250
    .line 251
    :cond_1
    iput-wide v5, v0, Lxlw;->d:J

    .line 252
    .line 253
    iput-wide v9, v0, Lxlw;->e:J

    .line 254
    .line 255
    iput-wide v7, v0, Lxlw;->f:J

    .line 256
    .line 257
    iput-wide v2, v0, Lxlw;->g:J

    .line 258
    .line 259
    iput-wide v11, v0, Lxlw;->h:J

    .line 260
    .line 261
    iput-wide v13, v0, Lxlw;->i:J

    .line 262
    .line 263
    move-wide v11, v15

    .line 264
    iput-wide v11, v0, Lxlw;->j:J

    .line 265
    .line 266
    return-void
.end method


# virtual methods
.method public final d(B)V
    .locals 3

    .line 1
    iget v0, p0, Lxlw;->b:I

    .line 2
    .line 3
    const/16 v1, 0x40

    .line 4
    .line 5
    if-ne v0, v1, :cond_0

    .line 6
    .line 7
    iget-object v0, p0, Lxlw;->a:[B

    .line 8
    .line 9
    const/4 v2, 0x0

    .line 10
    invoke-direct {p0, v0, v2, v1}, Lxlw;->b([BII)V

    .line 11
    .line 12
    .line 13
    move v0, v2

    .line 14
    :cond_0
    iget-object v1, p0, Lxlw;->a:[B

    .line 15
    .line 16
    add-int/lit8 v2, v0, 0x1

    .line 17
    .line 18
    iput v2, p0, Lxlw;->b:I

    .line 19
    .line 20
    aput-byte p1, v1, v0

    .line 21
    .line 22
    return-void
.end method

.method public final e(C)V
    .locals 4

    .line 1
    iget v0, p0, Lxlw;->b:I

    .line 2
    .line 3
    ushr-int/lit8 v1, p1, 0x8

    .line 4
    .line 5
    int-to-byte p1, p1

    .line 6
    const/16 v2, 0x3e

    .line 7
    .line 8
    if-le v0, v2, :cond_1

    .line 9
    .line 10
    const/16 v2, 0x40

    .line 11
    .line 12
    if-eq v0, v2, :cond_0

    .line 13
    .line 14
    int-to-byte v0, v1

    .line 15
    invoke-virtual {p0, p1}, Lxlu;->d(B)V

    .line 16
    .line 17
    .line 18
    invoke-virtual {p0, v0}, Lxlu;->d(B)V

    .line 19
    .line 20
    .line 21
    goto :goto_0

    .line 22
    :cond_0
    iget-object v0, p0, Lxlw;->a:[B

    .line 23
    .line 24
    const/4 v3, 0x0

    .line 25
    invoke-direct {p0, v0, v3, v2}, Lxlw;->b([BII)V

    .line 26
    .line 27
    .line 28
    iput v3, p0, Lxlw;->b:I

    .line 29
    .line 30
    move v0, v3

    .line 31
    :cond_1
    int-to-byte v1, v1

    .line 32
    iget-object v2, p0, Lxlw;->a:[B

    .line 33
    .line 34
    aput-byte p1, v2, v0

    .line 35
    .line 36
    add-int/lit8 p1, v0, 0x1

    .line 37
    .line 38
    aput-byte v1, v2, p1

    .line 39
    .line 40
    add-int/lit8 v0, v0, 0x2

    .line 41
    .line 42
    iput v0, p0, Lxlw;->b:I

    .line 43
    .line 44
    :goto_0
    return-void
.end method

.method public final h(Ljava/nio/ByteBuffer;)V
    .locals 6

    .line 1
    invoke-virtual {p1}, Ljava/nio/ByteBuffer;->hasArray()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    invoke-virtual {p1}, Ljava/nio/ByteBuffer;->array()[B

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    invoke-virtual {p1}, Ljava/nio/ByteBuffer;->arrayOffset()I

    .line 12
    .line 13
    .line 14
    move-result v1

    .line 15
    invoke-virtual {p1}, Ljava/nio/ByteBuffer;->position()I

    .line 16
    .line 17
    .line 18
    move-result v2

    .line 19
    add-int/2addr v1, v2

    .line 20
    invoke-virtual {p1}, Ljava/nio/ByteBuffer;->remaining()I

    .line 21
    .line 22
    .line 23
    move-result v2

    .line 24
    invoke-virtual {p0, v0, v1, v2}, Lxlu;->i([BII)V

    .line 25
    .line 26
    .line 27
    invoke-virtual {p1}, Ljava/nio/ByteBuffer;->limit()I

    .line 28
    .line 29
    .line 30
    move-result p0

    .line 31
    invoke-virtual {p1, p0}, Ljava/nio/Buffer;->position(I)Ljava/nio/Buffer;

    .line 32
    .line 33
    .line 34
    goto :goto_1

    .line 35
    :cond_0
    invoke-virtual {p1}, Ljava/nio/ByteBuffer;->remaining()I

    .line 36
    .line 37
    .line 38
    move-result v0

    .line 39
    if-eqz v0, :cond_4

    .line 40
    .line 41
    iget v1, p0, Lxlw;->b:I

    .line 42
    .line 43
    rsub-int/lit8 v2, v1, 0x40

    .line 44
    .line 45
    if-gt v0, v2, :cond_1

    .line 46
    .line 47
    iget-object v2, p0, Lxlw;->a:[B

    .line 48
    .line 49
    invoke-virtual {p1, v2, v1, v0}, Ljava/nio/ByteBuffer;->get([BII)Ljava/nio/ByteBuffer;

    .line 50
    .line 51
    .line 52
    iget p1, p0, Lxlw;->b:I

    .line 53
    .line 54
    add-int/2addr p1, v0

    .line 55
    iput p1, p0, Lxlw;->b:I

    .line 56
    .line 57
    goto :goto_1

    .line 58
    :cond_1
    const/4 v3, 0x0

    .line 59
    const/16 v4, 0x40

    .line 60
    .line 61
    if-lez v1, :cond_2

    .line 62
    .line 63
    iget-object v5, p0, Lxlw;->a:[B

    .line 64
    .line 65
    invoke-virtual {p1, v5, v1, v2}, Ljava/nio/ByteBuffer;->get([BII)Ljava/nio/ByteBuffer;

    .line 66
    .line 67
    .line 68
    sub-int/2addr v0, v2

    .line 69
    invoke-direct {p0, v5, v3, v4}, Lxlw;->b([BII)V

    .line 70
    .line 71
    .line 72
    iput v3, p0, Lxlw;->b:I

    .line 73
    .line 74
    :cond_2
    :goto_0
    iget-object v1, p0, Lxlw;->a:[B

    .line 75
    .line 76
    if-le v0, v4, :cond_3

    .line 77
    .line 78
    invoke-virtual {p1, v1, v3, v4}, Ljava/nio/ByteBuffer;->get([BII)Ljava/nio/ByteBuffer;

    .line 79
    .line 80
    .line 81
    invoke-direct {p0, v1, v3, v4}, Lxlw;->b([BII)V

    .line 82
    .line 83
    .line 84
    add-int/lit8 v0, v0, -0x40

    .line 85
    .line 86
    goto :goto_0

    .line 87
    :cond_3
    invoke-virtual {p1, v1, v3, v0}, Ljava/nio/ByteBuffer;->get([BII)Ljava/nio/ByteBuffer;

    .line 88
    .line 89
    .line 90
    iput v0, p0, Lxlw;->b:I

    .line 91
    .line 92
    :cond_4
    :goto_1
    return-void
.end method

.method public final i([BII)V
    .locals 5

    .line 1
    add-int v0, p2, p3

    .line 2
    .line 3
    array-length v1, p1

    .line 4
    invoke-static {p2, v0, v1}, Lwcs;->bs(III)V

    .line 5
    .line 6
    .line 7
    if-eqz p3, :cond_4

    .line 8
    .line 9
    iget v0, p0, Lxlw;->b:I

    .line 10
    .line 11
    rsub-int/lit8 v1, v0, 0x40

    .line 12
    .line 13
    if-gt p3, v1, :cond_0

    .line 14
    .line 15
    iget-object v1, p0, Lxlw;->a:[B

    .line 16
    .line 17
    invoke-static {p1, p2, v1, v0, p3}, Ljava/lang/System;->arraycopy(Ljava/lang/Object;ILjava/lang/Object;II)V

    .line 18
    .line 19
    .line 20
    iget p1, p0, Lxlw;->b:I

    .line 21
    .line 22
    add-int/2addr p1, p3

    .line 23
    iput p1, p0, Lxlw;->b:I

    .line 24
    .line 25
    goto :goto_0

    .line 26
    :cond_0
    const/4 v2, 0x0

    .line 27
    const/16 v3, 0x40

    .line 28
    .line 29
    if-lez v0, :cond_1

    .line 30
    .line 31
    iget-object v4, p0, Lxlw;->a:[B

    .line 32
    .line 33
    invoke-static {p1, p2, v4, v0, v1}, Ljava/lang/System;->arraycopy(Ljava/lang/Object;ILjava/lang/Object;II)V

    .line 34
    .line 35
    .line 36
    add-int/2addr p2, v1

    .line 37
    sub-int/2addr p3, v1

    .line 38
    invoke-direct {p0, v4, v2, v3}, Lxlw;->b([BII)V

    .line 39
    .line 40
    .line 41
    iput v2, p0, Lxlw;->b:I

    .line 42
    .line 43
    :cond_1
    if-le p3, v3, :cond_3

    .line 44
    .line 45
    add-int/lit8 v0, p3, -0x1

    .line 46
    .line 47
    and-int/lit8 v0, v0, -0x40

    .line 48
    .line 49
    add-int v1, p2, v0

    .line 50
    .line 51
    invoke-direct {p0, p1, p2, v1}, Lxlw;->b([BII)V

    .line 52
    .line 53
    .line 54
    iget-object p2, p0, Lxlw;->a:[B

    .line 55
    .line 56
    sub-int/2addr p3, v0

    .line 57
    invoke-static {p1, v1, p2, v2, p3}, Ljava/lang/System;->arraycopy(Ljava/lang/Object;ILjava/lang/Object;II)V

    .line 58
    .line 59
    .line 60
    if-ge p3, v3, :cond_2

    .line 61
    .line 62
    add-int/lit8 v1, v1, -0x40

    .line 63
    .line 64
    rsub-int/lit8 v0, p3, 0x40

    .line 65
    .line 66
    add-int/2addr v1, p3

    .line 67
    invoke-static {p1, v1, p2, p3, v0}, Ljava/lang/System;->arraycopy(Ljava/lang/Object;ILjava/lang/Object;II)V

    .line 68
    .line 69
    .line 70
    :cond_2
    iput p3, p0, Lxlw;->b:I

    .line 71
    .line 72
    goto :goto_0

    .line 73
    :cond_3
    iget-object v0, p0, Lxlw;->a:[B

    .line 74
    .line 75
    invoke-static {p1, p2, v0, v2, p3}, Ljava/lang/System;->arraycopy(Ljava/lang/Object;ILjava/lang/Object;II)V

    .line 76
    .line 77
    .line 78
    iput p3, p0, Lxlw;->b:I

    .line 79
    .line 80
    :cond_4
    :goto_0
    return-void
.end method

.method public final p()Lxmb;
    .locals 19

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget-boolean v1, v0, Lxlw;->c:Z

    .line 4
    .line 5
    if-nez v1, :cond_0

    .line 6
    .line 7
    iget-object v1, v0, Lxlw;->a:[B

    .line 8
    .line 9
    iget v0, v0, Lxlw;->b:I

    .line 10
    .line 11
    invoke-static {v1, v0}, Lxlx;->g([BI)J

    .line 12
    .line 13
    .line 14
    move-result-wide v0

    .line 15
    sget v2, Lxmb;->b:I

    .line 16
    .line 17
    new-instance v2, Lxma;

    .line 18
    .line 19
    invoke-direct {v2, v0, v1}, Lxma;-><init>(J)V

    .line 20
    .line 21
    .line 22
    goto :goto_1

    .line 23
    :cond_0
    iget v1, v0, Lxlw;->b:I

    .line 24
    .line 25
    const/4 v2, 0x0

    .line 26
    const/16 v3, 0x40

    .line 27
    .line 28
    if-ne v1, v3, :cond_1

    .line 29
    .line 30
    move/from16 v17, v2

    .line 31
    .line 32
    goto :goto_0

    .line 33
    :cond_1
    iget-object v4, v0, Lxlw;->a:[B

    .line 34
    .line 35
    invoke-static {v4, v2, v4, v3, v1}, Ljava/lang/System;->arraycopy(Ljava/lang/Object;ILjava/lang/Object;II)V

    .line 36
    .line 37
    .line 38
    iget v1, v0, Lxlw;->b:I

    .line 39
    .line 40
    move/from16 v17, v1

    .line 41
    .line 42
    :goto_0
    iget-wide v2, v0, Lxlw;->d:J

    .line 43
    .line 44
    iget-wide v4, v0, Lxlw;->e:J

    .line 45
    .line 46
    iget-wide v6, v0, Lxlw;->f:J

    .line 47
    .line 48
    iget-wide v8, v0, Lxlw;->g:J

    .line 49
    .line 50
    iget-wide v10, v0, Lxlw;->h:J

    .line 51
    .line 52
    iget-wide v12, v0, Lxlw;->i:J

    .line 53
    .line 54
    iget-wide v14, v0, Lxlw;->j:J

    .line 55
    .line 56
    iget-object v0, v0, Lxlw;->a:[B

    .line 57
    .line 58
    add-int/lit8 v18, v1, -0x1

    .line 59
    .line 60
    move-object/from16 v16, v0

    .line 61
    .line 62
    invoke-static/range {v2 .. v18}, Lxlx;->e(JJJJJJJ[BII)J

    .line 63
    .line 64
    .line 65
    move-result-wide v0

    .line 66
    sget v2, Lxmb;->b:I

    .line 67
    .line 68
    new-instance v2, Lxma;

    .line 69
    .line 70
    invoke-direct {v2, v0, v1}, Lxma;-><init>(J)V

    .line 71
    .line 72
    .line 73
    :goto_1
    return-object v2
.end method
