.class public final Lbad;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public a:[J

.field public b:[J

.field public c:[Ljava/lang/Object;

.field public d:I

.field public e:I

.field public f:I


# direct methods
.method public constructor <init>()V
    .locals 1

    .line 20
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    sget-object v0, Lbap;->a:[J

    iput-object v0, p0, Lbad;->a:[J

    .line 21
    sget-object v0, Lbag;->a:[J

    iput-object v0, p0, Lbad;->b:[J

    sget-object v0, Lbav;->c:[Ljava/lang/Object;

    iput-object v0, p0, Lbad;->c:[Ljava/lang/Object;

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
    iput-object v0, p0, Lbad;->a:[J

    .line 7
    .line 8
    sget-object v0, Lbag;->a:[J

    .line 9
    .line 10
    iput-object v0, p0, Lbad;->b:[J

    .line 11
    .line 12
    sget-object v0, Lbav;->c:[Ljava/lang/Object;

    .line 13
    .line 14
    iput-object v0, p0, Lbad;->c:[Ljava/lang/Object;

    .line 15
    .line 16
    invoke-virtual {p0, p1}, Lbad;->c(I)V

    .line 17
    .line 18
    .line 19
    return-void
.end method


# virtual methods
.method public final a(J)Ljava/lang/Object;
    .locals 14

    .line 1
    invoke-static/range {p1 .. p2}, La;->j(J)I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    ushr-int/lit8 v1, v0, 0x10

    .line 6
    .line 7
    xor-int/2addr v0, v1

    .line 8
    const v1, -0x3361d2af    # -8.293031E7f

    .line 9
    .line 10
    .line 11
    mul-int/2addr v0, v1

    .line 12
    ushr-int/lit8 v1, v0, 0x10

    .line 13
    .line 14
    xor-int/2addr v0, v1

    .line 15
    ushr-int/lit8 v1, v0, 0x7

    .line 16
    .line 17
    iget v2, p0, Lbad;->d:I

    .line 18
    .line 19
    and-int/2addr v1, v2

    .line 20
    const/4 v3, 0x0

    .line 21
    :goto_0
    and-int/lit8 v4, v0, 0x7f

    .line 22
    .line 23
    iget-object v5, p0, Lbad;->a:[J

    .line 24
    .line 25
    and-int/lit8 v6, v1, 0x7

    .line 26
    .line 27
    ushr-int/lit8 v7, v1, 0x3

    .line 28
    .line 29
    aget-wide v8, v5, v7

    .line 30
    .line 31
    shl-int/lit8 v6, v6, 0x3

    .line 32
    .line 33
    ushr-long/2addr v8, v6

    .line 34
    const/4 v10, 0x1

    .line 35
    add-int/2addr v7, v10

    .line 36
    aget-wide v11, v5, v7

    .line 37
    .line 38
    shl-long/2addr v11, v10

    .line 39
    int-to-long v4, v4

    .line 40
    not-int v6, v6

    .line 41
    shl-long/2addr v11, v6

    .line 42
    or-long/2addr v8, v11

    .line 43
    const-wide v6, 0x101010101010101L

    .line 44
    .line 45
    .line 46
    .line 47
    .line 48
    mul-long/2addr v4, v6

    .line 49
    xor-long/2addr v4, v8

    .line 50
    const-wide v6, -0x101010101010101L

    .line 51
    .line 52
    .line 53
    .line 54
    .line 55
    add-long/2addr v6, v4

    .line 56
    not-long v4, v4

    .line 57
    and-long/2addr v6, v4

    .line 58
    const-wide v4, -0x7f7f7f7f7f7f7f80L    # -2.937446524422997E-306

    .line 59
    .line 60
    .line 61
    .line 62
    .line 63
    and-long/2addr v6, v4

    .line 64
    :goto_1
    const-wide/16 v10, 0x0

    .line 65
    .line 66
    cmp-long v12, v6, v10

    .line 67
    .line 68
    if-eqz v12, :cond_0

    .line 69
    .line 70
    invoke-static {v6, v7}, Ljava/lang/Long;->numberOfTrailingZeros(J)I

    .line 71
    .line 72
    .line 73
    move-result v10

    .line 74
    ushr-int/lit8 v10, v10, 0x3

    .line 75
    .line 76
    add-int/2addr v10, v1

    .line 77
    and-int/2addr v10, v2

    .line 78
    iget-object v11, p0, Lbad;->b:[J

    .line 79
    .line 80
    aget-wide v12, v11, v10

    .line 81
    .line 82
    cmp-long v11, v12, p1

    .line 83
    .line 84
    if-eqz v11, :cond_1

    .line 85
    .line 86
    const-wide/16 v10, -0x1

    .line 87
    .line 88
    add-long/2addr v10, v6

    .line 89
    and-long/2addr v6, v10

    .line 90
    goto :goto_1

    .line 91
    :cond_0
    not-long v6, v8

    .line 92
    const/4 v12, 0x6

    .line 93
    shl-long/2addr v6, v12

    .line 94
    and-long/2addr v8, v6

    .line 95
    and-long/2addr v8, v4

    .line 96
    cmp-long v4, v8, v10

    .line 97
    .line 98
    if-eqz v4, :cond_3

    .line 99
    .line 100
    const/4 v10, -0x1

    .line 101
    :cond_1
    if-ltz v10, :cond_2

    .line 102
    .line 103
    iget-object p0, p0, Lbad;->c:[Ljava/lang/Object;

    .line 104
    .line 105
    aget-object p0, p0, v10

    .line 106
    .line 107
    goto :goto_2

    .line 108
    :cond_2
    const/4 p0, 0x0

    .line 109
    :goto_2
    return-object p0

    .line 110
    :cond_3
    add-int/lit8 v3, v3, 0x8

    .line 111
    .line 112
    add-int/2addr v1, v3

    .line 113
    and-int/2addr v1, v2

    .line 114
    goto :goto_0
.end method

.method public final b()V
    .locals 2

    .line 1
    iget v0, p0, Lbad;->d:I

    .line 2
    .line 3
    invoke-static {v0}, Lbap;->a(I)I

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    iget v1, p0, Lbad;->e:I

    .line 8
    .line 9
    sub-int/2addr v0, v1

    .line 10
    iput v0, p0, Lbad;->f:I

    .line 11
    .line 12
    return-void
.end method

.method public final c(I)V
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
    iput p1, p0, Lbad;->d:I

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
    iput-object v0, p0, Lbad;->a:[J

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
    invoke-virtual {p0}, Lbad;->b()V

    .line 60
    .line 61
    .line 62
    new-array v0, p1, [J

    .line 63
    .line 64
    iput-object v0, p0, Lbad;->b:[J

    .line 65
    .line 66
    new-array p1, p1, [Ljava/lang/Object;

    .line 67
    .line 68
    iput-object p1, p0, Lbad;->c:[Ljava/lang/Object;

    .line 69
    .line 70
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
    instance-of v3, v1, Lbad;

    .line 10
    .line 11
    if-eqz v3, :cond_4

    .line 12
    .line 13
    check-cast v1, Lbad;

    .line 14
    .line 15
    iget v3, v1, Lbad;->e:I

    .line 16
    .line 17
    iget v5, v0, Lbad;->e:I

    .line 18
    .line 19
    if-ne v3, v5, :cond_4

    .line 20
    .line 21
    iget-object v3, v0, Lbad;->b:[J

    .line 22
    .line 23
    iget-object v5, v0, Lbad;->c:[Ljava/lang/Object;

    .line 24
    .line 25
    iget-object v0, v0, Lbad;->a:[J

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
    move-object/from16 p1, v3

    .line 58
    .line 59
    const/4 v15, 0x1

    .line 60
    aget-wide v2, p1, v14

    .line 61
    .line 62
    aget-object v14, v5, v14

    .line 63
    .line 64
    const-wide/16 v16, -0x1

    .line 65
    .line 66
    if-nez v14, :cond_3

    .line 67
    .line 68
    invoke-virtual {v1, v2, v3}, Lbad;->a(J)Ljava/lang/Object;

    .line 69
    .line 70
    .line 71
    move-result-object v14

    .line 72
    if-nez v14, :cond_4

    .line 73
    .line 74
    invoke-static {v2, v3}, La;->j(J)I

    .line 75
    .line 76
    .line 77
    move-result v14

    .line 78
    iget v4, v1, Lbad;->d:I

    .line 79
    .line 80
    ushr-int/lit8 v18, v14, 0x10

    .line 81
    .line 82
    xor-int v14, v14, v18

    .line 83
    .line 84
    const v18, -0x3361d2af    # -8.293031E7f

    .line 85
    .line 86
    .line 87
    mul-int v14, v14, v18

    .line 88
    .line 89
    ushr-int/lit8 v18, v14, 0x10

    .line 90
    .line 91
    xor-int v14, v14, v18

    .line 92
    .line 93
    ushr-int/lit8 v18, v14, 0x7

    .line 94
    .line 95
    and-int v18, v18, v4

    .line 96
    .line 97
    const/16 v19, 0x0

    .line 98
    .line 99
    :goto_2
    move-wide/from16 v20, v10

    .line 100
    .line 101
    and-int/lit8 v10, v14, 0x7f

    .line 102
    .line 103
    iget-object v11, v1, Lbad;->a:[J

    .line 104
    .line 105
    ushr-int/lit8 v22, v18, 0x3

    .line 106
    .line 107
    and-int/lit8 v23, v18, 0x7

    .line 108
    .line 109
    move-wide/from16 v24, v12

    .line 110
    .line 111
    shl-int/lit8 v12, v23, 0x3

    .line 112
    .line 113
    aget-wide v26, v11, v22

    .line 114
    .line 115
    ushr-long v26, v26, v12

    .line 116
    .line 117
    add-int/lit8 v22, v22, 0x1

    .line 118
    .line 119
    aget-wide v22, v11, v22

    .line 120
    .line 121
    shl-long v22, v22, v15

    .line 122
    .line 123
    int-to-long v10, v10

    .line 124
    not-int v12, v12

    .line 125
    shl-long v22, v22, v12

    .line 126
    .line 127
    or-long v12, v26, v22

    .line 128
    .line 129
    const-wide v22, 0x101010101010101L

    .line 130
    .line 131
    .line 132
    .line 133
    .line 134
    mul-long v10, v10, v22

    .line 135
    .line 136
    xor-long/2addr v10, v12

    .line 137
    const-wide v22, -0x101010101010101L

    .line 138
    .line 139
    .line 140
    .line 141
    .line 142
    add-long v22, v10, v22

    .line 143
    .line 144
    not-long v10, v10

    .line 145
    and-long v22, v22, v10

    .line 146
    .line 147
    and-long v22, v22, v20

    .line 148
    .line 149
    :goto_3
    cmp-long v10, v22, v24

    .line 150
    .line 151
    if-eqz v10, :cond_2

    .line 152
    .line 153
    invoke-static/range {v22 .. v23}, Ljava/lang/Long;->numberOfTrailingZeros(J)I

    .line 154
    .line 155
    .line 156
    move-result v10

    .line 157
    ushr-int/lit8 v10, v10, 0x3

    .line 158
    .line 159
    add-int v10, v18, v10

    .line 160
    .line 161
    and-int/2addr v10, v4

    .line 162
    iget-object v11, v1, Lbad;->b:[J

    .line 163
    .line 164
    aget-wide v26, v11, v10

    .line 165
    .line 166
    cmp-long v11, v26, v2

    .line 167
    .line 168
    if-nez v11, :cond_1

    .line 169
    .line 170
    if-ltz v10, :cond_4

    .line 171
    .line 172
    goto :goto_4

    .line 173
    :cond_1
    add-long v10, v22, v16

    .line 174
    .line 175
    and-long v22, v22, v10

    .line 176
    .line 177
    goto :goto_3

    .line 178
    :cond_2
    not-long v10, v12

    .line 179
    const/16 v22, 0x6

    .line 180
    .line 181
    shl-long v10, v10, v22

    .line 182
    .line 183
    and-long/2addr v12, v10

    .line 184
    and-long v12, v12, v20

    .line 185
    .line 186
    cmp-long v10, v12, v24

    .line 187
    .line 188
    if-nez v10, :cond_4

    .line 189
    .line 190
    add-int/lit8 v19, v19, 0x8

    .line 191
    .line 192
    add-int v18, v18, v19

    .line 193
    .line 194
    and-int v18, v18, v4

    .line 195
    .line 196
    move-wide/from16 v10, v20

    .line 197
    .line 198
    move-wide/from16 v12, v24

    .line 199
    .line 200
    goto :goto_2

    .line 201
    :cond_3
    move-wide/from16 v20, v10

    .line 202
    .line 203
    invoke-virtual {v1, v2, v3}, Lbad;->a(J)Ljava/lang/Object;

    .line 204
    .line 205
    .line 206
    move-result-object v2

    .line 207
    invoke-static {v14, v2}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 208
    .line 209
    .line 210
    move-result v2

    .line 211
    if-nez v2, :cond_5

    .line 212
    .line 213
    :cond_4
    const/4 v2, 0x0

    .line 214
    goto :goto_5

    .line 215
    :cond_5
    :goto_4
    add-long v16, v8, v16

    .line 216
    .line 217
    and-long v8, v8, v16

    .line 218
    .line 219
    move-object/from16 v3, p1

    .line 220
    .line 221
    move-wide/from16 v10, v20

    .line 222
    .line 223
    goto/16 :goto_1

    .line 224
    .line 225
    :cond_6
    add-int/lit8 v7, v7, 0x1

    .line 226
    .line 227
    goto/16 :goto_0

    .line 228
    .line 229
    :cond_7
    const/4 v15, 0x1

    .line 230
    move v2, v15

    .line 231
    :goto_5
    return v2
.end method

.method public final hashCode()I
    .locals 11

    .line 1
    iget-object v0, p0, Lbad;->b:[J

    .line 2
    .line 3
    iget-object v1, p0, Lbad;->c:[Ljava/lang/Object;

    .line 4
    .line 5
    iget-object p0, p0, Lbad;->a:[J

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
    aget-wide v9, v0, v8

    .line 40
    .line 41
    aget-object v8, v1, v8

    .line 42
    .line 43
    invoke-static {v9, v10}, La;->j(J)I

    .line 44
    .line 45
    .line 46
    move-result v9

    .line 47
    if-eqz v8, :cond_0

    .line 48
    .line 49
    invoke-virtual {v8}, Ljava/lang/Object;->hashCode()I

    .line 50
    .line 51
    .line 52
    move-result v8

    .line 53
    goto :goto_2

    .line 54
    :cond_0
    move v8, v3

    .line 55
    :goto_2
    xor-int/2addr v9, v8

    .line 56
    add-int/2addr v5, v9

    .line 57
    const-wide/16 v8, -0x1

    .line 58
    .line 59
    add-long/2addr v8, v6

    .line 60
    and-long/2addr v6, v8

    .line 61
    goto :goto_1

    .line 62
    :cond_1
    add-int/lit8 v4, v4, 0x1

    .line 63
    .line 64
    goto :goto_0

    .line 65
    :cond_2
    return v5
.end method

.method public final toString()Ljava/lang/String;
    .locals 12

    .line 1
    iget v0, p0, Lbad;->e:I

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
    iget-object v1, p0, Lbad;->b:[J

    .line 13
    .line 14
    iget-object v2, p0, Lbad;->c:[Ljava/lang/Object;

    .line 15
    .line 16
    iget-object v3, p0, Lbad;->a:[J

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
    aget-wide v10, v1, v9

    .line 50
    .line 51
    aget-object v9, v2, v9

    .line 52
    .line 53
    invoke-virtual {v0, v10, v11}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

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
    iget v9, p0, Lbad;->e:I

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
