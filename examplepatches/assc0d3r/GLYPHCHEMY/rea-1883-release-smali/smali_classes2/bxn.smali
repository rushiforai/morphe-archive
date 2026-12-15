.class final Lbxn;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:[Lbxw;

.field public final b:I

.field public c:[J

.field public d:I

.field public final e:Labqk;


# direct methods
.method public constructor <init>(Labqk;[Lbxw;I)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lbxn;->e:Labqk;

    .line 5
    .line 6
    iput-object p2, p0, Lbxn;->a:[Lbxw;

    .line 7
    .line 8
    iput p3, p0, Lbxn;->b:I

    .line 9
    .line 10
    return-void
.end method

.method private final d(J)V
    .locals 3

    .line 1
    iget-object v0, p0, Lbxn;->c:[J

    .line 2
    .line 3
    iget v1, p0, Lbxn;->d:I

    .line 4
    .line 5
    add-int/lit8 v2, v1, 0x1

    .line 6
    .line 7
    iput v2, p0, Lbxn;->d:I

    .line 8
    .line 9
    aput-wide p1, v0, v1

    .line 10
    .line 11
    return-void
.end method

.method private final e(ILabqk;)I
    .locals 1

    .line 1
    iget v0, p0, Lbxn;->b:I

    .line 2
    .line 3
    if-ge p1, v0, :cond_0

    .line 4
    .line 5
    iget-object v0, p0, Lbxn;->a:[Lbxw;

    .line 6
    .line 7
    aget-object v0, v0, p1

    .line 8
    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    invoke-virtual {v0}, Lbxw;->b()I

    .line 12
    .line 13
    .line 14
    move-result p0

    .line 15
    goto :goto_0

    .line 16
    :cond_0
    iget-object p0, p0, Lbxn;->e:Labqk;

    .line 17
    .line 18
    invoke-virtual {p0, p2, p1}, Labqk;->n(Labqk;I)V

    .line 19
    .line 20
    .line 21
    invoke-virtual {p2}, Labqk;->i()I

    .line 22
    .line 23
    .line 24
    move-result p0

    .line 25
    :goto_0
    return p0
.end method


# virtual methods
.method public final a([IIIILabqk;)I
    .locals 7

    .line 1
    aget v0, p1, p2

    .line 2
    .line 3
    invoke-direct {p0, v0, p5}, Lbxn;->e(ILabqk;)I

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-ne v0, p4, :cond_0

    .line 8
    .line 9
    add-int/lit8 p2, p2, 0x1

    .line 10
    .line 11
    :cond_0
    const/4 v0, 0x1

    .line 12
    if-ge p2, p3, :cond_2

    .line 13
    .line 14
    move v2, p2

    .line 15
    :goto_0
    if-ge v2, p3, :cond_2

    .line 16
    .line 17
    aget p2, p1, v2

    .line 18
    .line 19
    invoke-virtual {p0, p2, p4, p5}, Lbxn;->b(IILabqk;)I

    .line 20
    .line 21
    .line 22
    move-result p2

    .line 23
    add-int/lit8 v6, v0, 0x1

    .line 24
    .line 25
    move v3, v2

    .line 26
    :goto_1
    if-ge v3, p3, :cond_1

    .line 27
    .line 28
    aget v0, p1, v3

    .line 29
    .line 30
    invoke-virtual {p0, v0, p4, p5}, Lbxn;->b(IILabqk;)I

    .line 31
    .line 32
    .line 33
    move-result v0

    .line 34
    if-ne v0, p2, :cond_1

    .line 35
    .line 36
    add-int/lit8 v3, v3, 0x1

    .line 37
    .line 38
    goto :goto_1

    .line 39
    :cond_1
    add-int/lit8 v4, p4, 0x1

    .line 40
    .line 41
    move-object v0, p0

    .line 42
    move-object v1, p1

    .line 43
    move-object v5, p5

    .line 44
    invoke-virtual/range {v0 .. v5}, Lbxn;->a([IIIILabqk;)I

    .line 45
    .line 46
    .line 47
    move-result p0

    .line 48
    move-object p1, v0

    .line 49
    add-int v0, v6, p0

    .line 50
    .line 51
    move-object p0, p1

    .line 52
    move-object p1, v1

    .line 53
    move v2, v3

    .line 54
    goto :goto_0

    .line 55
    :cond_2
    return v0
.end method

.method public final b(IILabqk;)I
    .locals 1

    .line 1
    iget v0, p0, Lbxn;->b:I

    .line 2
    .line 3
    if-ge p1, v0, :cond_0

    .line 4
    .line 5
    iget-object v0, p0, Lbxn;->a:[Lbxw;

    .line 6
    .line 7
    aget-object v0, v0, p1

    .line 8
    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    invoke-virtual {v0, p2}, Lbxw;->a(I)I

    .line 12
    .line 13
    .line 14
    move-result p0

    .line 15
    goto :goto_0

    .line 16
    :cond_0
    iget-object p0, p0, Lbxn;->e:Labqk;

    .line 17
    .line 18
    invoke-virtual {p0, p3, p1}, Labqk;->n(Labqk;I)V

    .line 19
    .line 20
    .line 21
    invoke-virtual {p3, p2}, Labqk;->h(I)I

    .line 22
    .line 23
    .line 24
    move-result p0

    .line 25
    :goto_0
    return p0
.end method

.method public final c([IIIIILabqk;Labql;)I
    .locals 16

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move/from16 v1, p3

    .line 4
    .line 5
    move/from16 v8, p4

    .line 6
    .line 7
    move-object/from16 v6, p6

    .line 8
    .line 9
    move-object/from16 v7, p7

    .line 10
    .line 11
    aget v2, p1, p2

    .line 12
    .line 13
    invoke-direct {v0, v2, v6}, Lbxn;->e(ILabqk;)I

    .line 14
    .line 15
    .line 16
    move-result v2

    .line 17
    if-ne v2, v8, :cond_0

    .line 18
    .line 19
    aget v2, p1, p2

    .line 20
    .line 21
    add-int/lit8 v3, p2, 0x1

    .line 22
    .line 23
    goto :goto_0

    .line 24
    :cond_0
    const/4 v2, -0x1

    .line 25
    move/from16 v3, p2

    .line 26
    .line 27
    :goto_0
    move v9, v2

    .line 28
    const/4 v10, 0x0

    .line 29
    move v11, v10

    .line 30
    :goto_1
    shl-int/lit8 v2, v11, 0x2

    .line 31
    .line 32
    add-int v5, p5, v2

    .line 33
    .line 34
    if-ge v3, v1, :cond_3

    .line 35
    .line 36
    aget v2, p1, v3

    .line 37
    .line 38
    invoke-virtual {v0, v2, v8, v6}, Lbxn;->b(IILabqk;)I

    .line 39
    .line 40
    .line 41
    move-result v2

    .line 42
    add-int/lit8 v4, v5, 0x4

    .line 43
    .line 44
    iget-object v12, v7, Labql;->a:Ljava/lang/Object;

    .line 45
    .line 46
    check-cast v12, [I

    .line 47
    .line 48
    array-length v12, v12

    .line 49
    if-le v4, v12, :cond_1

    .line 50
    .line 51
    shl-int/lit8 v12, v12, 0x1

    .line 52
    .line 53
    invoke-static {v12, v4}, Ljava/lang/Math;->max(II)I

    .line 54
    .line 55
    .line 56
    move-result v4

    .line 57
    iget-object v12, v7, Labql;->a:Ljava/lang/Object;

    .line 58
    .line 59
    check-cast v12, [I

    .line 60
    .line 61
    invoke-static {v12, v4}, Ljava/util/Arrays;->copyOf([II)[I

    .line 62
    .line 63
    .line 64
    move-result-object v4

    .line 65
    iput-object v4, v7, Labql;->a:Ljava/lang/Object;

    .line 66
    .line 67
    :cond_1
    iget-object v4, v7, Labql;->a:Ljava/lang/Object;

    .line 68
    .line 69
    check-cast v4, [I

    .line 70
    .line 71
    aput v2, v4, v5

    .line 72
    .line 73
    add-int/lit8 v12, v5, 0x1

    .line 74
    .line 75
    aput v3, v4, v12

    .line 76
    .line 77
    :goto_2
    if-ge v3, v1, :cond_2

    .line 78
    .line 79
    aget v4, p1, v3

    .line 80
    .line 81
    invoke-virtual {v0, v4, v8, v6}, Lbxn;->b(IILabqk;)I

    .line 82
    .line 83
    .line 84
    move-result v4

    .line 85
    if-ne v4, v2, :cond_2

    .line 86
    .line 87
    add-int/lit8 v3, v3, 0x1

    .line 88
    .line 89
    goto :goto_2

    .line 90
    :cond_2
    iget-object v2, v7, Labql;->a:Ljava/lang/Object;

    .line 91
    .line 92
    add-int/lit8 v5, v5, 0x2

    .line 93
    .line 94
    check-cast v2, [I

    .line 95
    .line 96
    aput v3, v2, v5

    .line 97
    .line 98
    add-int/lit8 v11, v11, 0x1

    .line 99
    .line 100
    goto :goto_1

    .line 101
    :cond_3
    move v12, v10

    .line 102
    :goto_3
    const/4 v1, 0x1

    .line 103
    if-ge v12, v11, :cond_4

    .line 104
    .line 105
    shl-int/lit8 v2, v12, 0x2

    .line 106
    .line 107
    add-int v13, p5, v2

    .line 108
    .line 109
    iget-object v2, v7, Labql;->a:Ljava/lang/Object;

    .line 110
    .line 111
    add-int/lit8 v3, v13, 0x1

    .line 112
    .line 113
    check-cast v2, [I

    .line 114
    .line 115
    aget v3, v2, v3

    .line 116
    .line 117
    add-int/lit8 v4, v13, 0x2

    .line 118
    .line 119
    aget v2, v2, v4

    .line 120
    .line 121
    add-int/lit8 v4, v8, 0x1

    .line 122
    .line 123
    move v1, v3

    .line 124
    move v3, v2

    .line 125
    move v2, v1

    .line 126
    move-object/from16 v1, p1

    .line 127
    .line 128
    invoke-virtual/range {v0 .. v7}, Lbxn;->c([IIIIILabqk;Labql;)I

    .line 129
    .line 130
    .line 131
    move-result v2

    .line 132
    iget-object v1, v7, Labql;->a:Ljava/lang/Object;

    .line 133
    .line 134
    add-int/lit8 v13, v13, 0x3

    .line 135
    .line 136
    check-cast v1, [I

    .line 137
    .line 138
    aput v2, v1, v13

    .line 139
    .line 140
    add-int/lit8 v12, v12, 0x1

    .line 141
    .line 142
    goto :goto_3

    .line 143
    :cond_4
    const v2, 0xfffe

    .line 144
    .line 145
    .line 146
    if-ge v9, v2, :cond_a

    .line 147
    .line 148
    iget v2, v0, Lbxn;->d:I

    .line 149
    .line 150
    add-int/lit8 v3, v9, 0x1

    .line 151
    .line 152
    int-to-char v4, v11

    .line 153
    int-to-long v12, v3

    .line 154
    const/16 v3, 0x10

    .line 155
    .line 156
    shl-long/2addr v12, v3

    .line 157
    int-to-long v3, v4

    .line 158
    or-long/2addr v12, v3

    .line 159
    const/16 v3, 0x20

    .line 160
    .line 161
    if-ltz v9, :cond_8

    .line 162
    .line 163
    iget v4, v0, Lbxn;->b:I

    .line 164
    .line 165
    if-ge v9, v4, :cond_5

    .line 166
    .line 167
    iget-object v5, v0, Lbxn;->a:[Lbxw;

    .line 168
    .line 169
    aget-object v5, v5, v9

    .line 170
    .line 171
    if-eqz v5, :cond_5

    .line 172
    .line 173
    invoke-virtual {v5}, Lbxw;->e()S

    .line 174
    .line 175
    .line 176
    move-result v5

    .line 177
    goto :goto_4

    .line 178
    :cond_5
    iget-object v5, v0, Lbxn;->e:Labqk;

    .line 179
    .line 180
    invoke-virtual {v5, v6, v9}, Labqk;->n(Labqk;I)V

    .line 181
    .line 182
    .line 183
    invoke-virtual {v6}, Labqk;->k()S

    .line 184
    .line 185
    .line 186
    move-result v5

    .line 187
    :goto_4
    if-ge v9, v4, :cond_6

    .line 188
    .line 189
    iget-object v4, v0, Lbxn;->a:[Lbxw;

    .line 190
    .line 191
    aget-object v4, v4, v9

    .line 192
    .line 193
    if-eqz v4, :cond_6

    .line 194
    .line 195
    invoke-virtual {v4}, Lbxw;->g()Labqk;

    .line 196
    .line 197
    .line 198
    move-result-object v4

    .line 199
    invoke-virtual {v4}, Labqk;->l()Z

    .line 200
    .line 201
    .line 202
    move-result v4

    .line 203
    goto :goto_5

    .line 204
    :cond_6
    iget-object v4, v0, Lbxn;->e:Labqk;

    .line 205
    .line 206
    invoke-virtual {v4, v6, v9}, Labqk;->n(Labqk;I)V

    .line 207
    .line 208
    .line 209
    invoke-virtual {v6}, Labqk;->l()Z

    .line 210
    .line 211
    .line 212
    move-result v4

    .line 213
    :goto_5
    int-to-long v5, v5

    .line 214
    if-eq v1, v4, :cond_7

    .line 215
    .line 216
    const-wide/16 v8, 0x0

    .line 217
    .line 218
    goto :goto_6

    .line 219
    :cond_7
    const-wide/16 v8, 0x1

    .line 220
    .line 221
    :goto_6
    const-wide/32 v14, 0xffff

    .line 222
    .line 223
    .line 224
    and-long/2addr v5, v14

    .line 225
    shl-long/2addr v5, v3

    .line 226
    or-long/2addr v12, v5

    .line 227
    const/16 v1, 0x30

    .line 228
    .line 229
    shl-long/2addr v8, v1

    .line 230
    or-long/2addr v12, v8

    .line 231
    :cond_8
    invoke-direct {v0, v12, v13}, Lbxn;->d(J)V

    .line 232
    .line 233
    .line 234
    :goto_7
    if-ge v10, v11, :cond_9

    .line 235
    .line 236
    shl-int/lit8 v1, v10, 0x2

    .line 237
    .line 238
    add-int v1, p5, v1

    .line 239
    .line 240
    iget-object v4, v7, Labql;->a:Ljava/lang/Object;

    .line 241
    .line 242
    check-cast v4, [I

    .line 243
    .line 244
    aget v5, v4, v1

    .line 245
    .line 246
    int-to-long v5, v5

    .line 247
    add-int/lit8 v1, v1, 0x3

    .line 248
    .line 249
    aget v1, v4, v1

    .line 250
    .line 251
    int-to-long v8, v1

    .line 252
    shl-long/2addr v5, v3

    .line 253
    const-wide v12, 0xffffffffL

    .line 254
    .line 255
    .line 256
    .line 257
    .line 258
    and-long/2addr v8, v12

    .line 259
    or-long/2addr v5, v8

    .line 260
    invoke-direct {v0, v5, v6}, Lbxn;->d(J)V

    .line 261
    .line 262
    .line 263
    add-int/lit8 v10, v10, 0x1

    .line 264
    .line 265
    goto :goto_7

    .line 266
    :cond_9
    return v2

    .line 267
    :cond_a
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 268
    .line 269
    const-string v1, "MetadataRepo dataIndex overflow: "

    .line 270
    .line 271
    const-string v2, ". Flat Trie serialization supports at most 65,534 emojis."

    .line 272
    .line 273
    invoke-static {v9, v1, v2}, La;->cb(ILjava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 274
    .line 275
    .line 276
    move-result-object v1

    .line 277
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 278
    .line 279
    .line 280
    throw v0
.end method
