.class public Lcfm;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final b:Lcfo;

.field public final c:Ljava/util/List;

.field public final d:Ljava/util/List;

.field public e:Z

.field public f:Lcsv;


# direct methods
.method public constructor <init>(Lcfo;Z)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lcfm;->b:Lcfo;

    .line 5
    .line 6
    sget-object p1, Lacuo;->a:Lacuo;

    .line 7
    .line 8
    iput-object p1, p0, Lcfm;->c:Ljava/util/List;

    .line 9
    .line 10
    iput-object p1, p0, Lcfm;->d:Ljava/util/List;

    .line 11
    .line 12
    iput-boolean p2, p0, Lcfm;->e:Z

    .line 13
    .line 14
    return-void
.end method


# virtual methods
.method protected a()V
    .locals 0

    .line 1
    return-void
.end method

.method protected b()V
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method protected c(Lcfk;)V
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public e()V
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public final f()V
    .locals 19

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget-object v1, v0, Lcfm;->f:Lcsv;

    .line 4
    .line 5
    if-eqz v1, :cond_7

    .line 6
    .line 7
    invoke-virtual {v0}, Ljava/lang/Object;->hashCode()I

    .line 8
    .line 9
    .line 10
    move-result v2

    .line 11
    ushr-int/lit8 v3, v2, 0x10

    .line 12
    .line 13
    xor-int/2addr v2, v3

    .line 14
    iget-object v3, v1, Lcsv;->b:Ljava/lang/Object;

    .line 15
    .line 16
    const v4, -0x3361d2af    # -8.293031E7f

    .line 17
    .line 18
    .line 19
    mul-int/2addr v2, v4

    .line 20
    ushr-int/lit8 v4, v2, 0x10

    .line 21
    .line 22
    xor-int/2addr v2, v4

    .line 23
    check-cast v3, Lbam;

    .line 24
    .line 25
    ushr-int/lit8 v4, v2, 0x7

    .line 26
    .line 27
    iget v5, v3, Lbam;->f:I

    .line 28
    .line 29
    and-int/2addr v4, v5

    .line 30
    const/4 v6, 0x0

    .line 31
    move v7, v6

    .line 32
    :goto_0
    and-int/lit8 v8, v2, 0x7f

    .line 33
    .line 34
    iget-object v9, v3, Lbam;->a:[J

    .line 35
    .line 36
    and-int/lit8 v10, v4, 0x7

    .line 37
    .line 38
    ushr-int/lit8 v11, v4, 0x3

    .line 39
    .line 40
    aget-wide v12, v9, v11

    .line 41
    .line 42
    shl-int/lit8 v10, v10, 0x3

    .line 43
    .line 44
    ushr-long/2addr v12, v10

    .line 45
    const/4 v14, 0x1

    .line 46
    add-int/2addr v11, v14

    .line 47
    aget-wide v15, v9, v11

    .line 48
    .line 49
    shl-long/2addr v15, v14

    .line 50
    int-to-long v8, v8

    .line 51
    not-int v10, v10

    .line 52
    shl-long/2addr v15, v10

    .line 53
    or-long/2addr v12, v15

    .line 54
    const-wide v10, 0x101010101010101L

    .line 55
    .line 56
    .line 57
    .line 58
    .line 59
    mul-long/2addr v8, v10

    .line 60
    xor-long/2addr v8, v12

    .line 61
    const-wide v10, -0x101010101010101L

    .line 62
    .line 63
    .line 64
    .line 65
    .line 66
    add-long/2addr v10, v8

    .line 67
    not-long v8, v8

    .line 68
    and-long/2addr v10, v8

    .line 69
    const-wide v8, -0x7f7f7f7f7f7f7f80L    # -2.937446524422997E-306

    .line 70
    .line 71
    .line 72
    .line 73
    .line 74
    and-long/2addr v10, v8

    .line 75
    :goto_1
    const-wide/16 v14, 0x0

    .line 76
    .line 77
    cmp-long v16, v10, v14

    .line 78
    .line 79
    move-wide/from16 v17, v8

    .line 80
    .line 81
    const/4 v8, -0x1

    .line 82
    if-eqz v16, :cond_0

    .line 83
    .line 84
    invoke-static {v10, v11}, Ljava/lang/Long;->numberOfTrailingZeros(J)I

    .line 85
    .line 86
    .line 87
    move-result v9

    .line 88
    ushr-int/lit8 v9, v9, 0x3

    .line 89
    .line 90
    add-int/2addr v9, v4

    .line 91
    and-int/2addr v9, v5

    .line 92
    iget-object v14, v3, Lbam;->b:[Ljava/lang/Object;

    .line 93
    .line 94
    aget-object v14, v14, v9

    .line 95
    .line 96
    invoke-static {v14, v0}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 97
    .line 98
    .line 99
    move-result v14

    .line 100
    if-nez v14, :cond_1

    .line 101
    .line 102
    const-wide/16 v8, -0x1

    .line 103
    .line 104
    add-long/2addr v8, v10

    .line 105
    and-long/2addr v10, v8

    .line 106
    move-wide/from16 v8, v17

    .line 107
    .line 108
    goto :goto_1

    .line 109
    :cond_0
    not-long v9, v12

    .line 110
    const/4 v11, 0x6

    .line 111
    shl-long/2addr v9, v11

    .line 112
    and-long/2addr v12, v9

    .line 113
    and-long v12, v12, v17

    .line 114
    .line 115
    cmp-long v9, v12, v14

    .line 116
    .line 117
    if-eqz v9, :cond_6

    .line 118
    .line 119
    move v9, v8

    .line 120
    :cond_1
    if-ltz v9, :cond_7

    .line 121
    .line 122
    iget v2, v3, Lbam;->g:I

    .line 123
    .line 124
    add-int/2addr v2, v8

    .line 125
    iput v2, v3, Lbam;->g:I

    .line 126
    .line 127
    iget-object v2, v3, Lbam;->a:[J

    .line 128
    .line 129
    iget v4, v3, Lbam;->f:I

    .line 130
    .line 131
    ushr-int/lit8 v5, v9, 0x3

    .line 132
    .line 133
    and-int/lit8 v7, v9, 0x7

    .line 134
    .line 135
    aget-wide v10, v2, v5

    .line 136
    .line 137
    shl-int/lit8 v7, v7, 0x3

    .line 138
    .line 139
    const-wide/16 v12, 0xff

    .line 140
    .line 141
    shl-long/2addr v12, v7

    .line 142
    not-long v12, v12

    .line 143
    and-long/2addr v10, v12

    .line 144
    const-wide/16 v12, 0xfe

    .line 145
    .line 146
    shl-long/2addr v12, v7

    .line 147
    or-long/2addr v10, v12

    .line 148
    aput-wide v10, v2, v5

    .line 149
    .line 150
    add-int/lit8 v5, v9, -0x7

    .line 151
    .line 152
    and-int/2addr v5, v4

    .line 153
    add-int/lit8 v5, v5, 0x7

    .line 154
    .line 155
    shr-int/lit8 v5, v5, 0x3

    .line 156
    .line 157
    aput-wide v10, v2, v5

    .line 158
    .line 159
    iget-object v2, v3, Lbam;->b:[Ljava/lang/Object;

    .line 160
    .line 161
    const/4 v4, 0x0

    .line 162
    aput-object v4, v2, v9

    .line 163
    .line 164
    iget-object v2, v3, Lbam;->c:[J

    .line 165
    .line 166
    aget-wide v10, v2, v9

    .line 167
    .line 168
    const/16 v5, 0x1f

    .line 169
    .line 170
    shr-long v12, v10, v5

    .line 171
    .line 172
    const-wide/32 v14, 0x7fffffff

    .line 173
    .line 174
    .line 175
    and-long/2addr v10, v14

    .line 176
    long-to-int v7, v10

    .line 177
    and-long/2addr v12, v14

    .line 178
    long-to-int v10, v12

    .line 179
    const v11, 0x7fffffff

    .line 180
    .line 181
    .line 182
    if-eq v10, v11, :cond_2

    .line 183
    .line 184
    aget-wide v12, v2, v10

    .line 185
    .line 186
    const-wide/32 v14, -0x80000000

    .line 187
    .line 188
    .line 189
    and-long/2addr v12, v14

    .line 190
    int-to-long v14, v7

    .line 191
    or-long/2addr v12, v14

    .line 192
    aput-wide v12, v2, v10

    .line 193
    .line 194
    goto :goto_2

    .line 195
    :cond_2
    iput v7, v3, Lbam;->d:I

    .line 196
    .line 197
    :goto_2
    if-eq v7, v11, :cond_3

    .line 198
    .line 199
    aget-wide v11, v2, v7

    .line 200
    .line 201
    const-wide v13, -0x3fffffff80000001L    # -2.000000953674316

    .line 202
    .line 203
    .line 204
    .line 205
    .line 206
    and-long/2addr v11, v13

    .line 207
    int-to-long v13, v10

    .line 208
    shl-long/2addr v13, v5

    .line 209
    or-long/2addr v11, v13

    .line 210
    aput-wide v11, v2, v7

    .line 211
    .line 212
    goto :goto_3

    .line 213
    :cond_3
    iput v10, v3, Lbam;->e:I

    .line 214
    .line 215
    :goto_3
    const-wide v10, 0x3fffffffffffffffL    # 1.9999999999999998

    .line 216
    .line 217
    .line 218
    .line 219
    .line 220
    aput-wide v10, v2, v9

    .line 221
    .line 222
    iget-object v1, v1, Lcsv;->c:Ljava/lang/Object;

    .line 223
    .line 224
    check-cast v1, Lcfq;

    .line 225
    .line 226
    iget-object v2, v1, Lcfq;->c:Lcfm;

    .line 227
    .line 228
    invoke-static {v0, v2}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 229
    .line 230
    .line 231
    move-result v2

    .line 232
    if-eqz v2, :cond_5

    .line 233
    .line 234
    iget v2, v1, Lcfq;->d:I

    .line 235
    .line 236
    if-ne v2, v8, :cond_4

    .line 237
    .line 238
    invoke-virtual {v0}, Lcfm;->a()V

    .line 239
    .line 240
    .line 241
    :cond_4
    iput-object v4, v1, Lcfq;->c:Lcfm;

    .line 242
    .line 243
    iput v6, v1, Lcfq;->d:I

    .line 244
    .line 245
    iput-object v4, v1, Lcfq;->e:Lcfp;

    .line 246
    .line 247
    :cond_5
    iget-object v2, v1, Lcfq;->a:Lacul;

    .line 248
    .line 249
    invoke-virtual {v2, v0}, Lacul;->remove(Ljava/lang/Object;)Z

    .line 250
    .line 251
    .line 252
    iget-object v2, v1, Lcfq;->b:Lacul;

    .line 253
    .line 254
    invoke-virtual {v2, v0}, Lacul;->remove(Ljava/lang/Object;)Z

    .line 255
    .line 256
    .line 257
    iput-object v4, v0, Lcfm;->f:Lcsv;

    .line 258
    .line 259
    invoke-virtual {v1}, Lcfq;->b()V

    .line 260
    .line 261
    .line 262
    goto :goto_4

    .line 263
    :cond_6
    add-int/lit8 v7, v7, 0x8

    .line 264
    .line 265
    add-int/2addr v4, v7

    .line 266
    and-int/2addr v4, v5

    .line 267
    goto/16 :goto_0

    .line 268
    .line 269
    :cond_7
    :goto_4
    return-void
.end method

.method public final g(Z)V
    .locals 1

    .line 1
    iget-boolean v0, p0, Lcfm;->e:Z

    .line 2
    .line 3
    if-eq v0, p1, :cond_0

    .line 4
    .line 5
    iput-boolean p1, p0, Lcfm;->e:Z

    .line 6
    .line 7
    iget-object p0, p0, Lcfm;->f:Lcsv;

    .line 8
    .line 9
    if-eqz p0, :cond_0

    .line 10
    .line 11
    iget-object p0, p0, Lcsv;->c:Ljava/lang/Object;

    .line 12
    .line 13
    check-cast p0, Lcfq;

    .line 14
    .line 15
    invoke-virtual {p0}, Lcfq;->b()V

    .line 16
    .line 17
    .line 18
    :cond_0
    return-void
.end method
