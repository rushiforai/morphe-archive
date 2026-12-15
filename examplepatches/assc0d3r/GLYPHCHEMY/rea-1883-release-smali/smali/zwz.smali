.class public Lzwz;
.super Ljava/lang/Object;
.source "PG"


# direct methods
.method public constructor <init>()V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public constructor <init>([B)V
    .locals 0

    .line 5
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public static n(Laatw;)[Llhz;
    .locals 2

    .line 1
    invoke-interface {p0}, Laatw;->g()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    sget-object p0, Lzxo;->a:[Llhz;

    .line 8
    .line 9
    return-object p0

    .line 10
    :cond_0
    invoke-interface {p0}, Laatw;->h()V

    .line 11
    .line 12
    .line 13
    const/4 p0, 0x1

    .line 14
    new-array p0, p0, [Llhz;

    .line 15
    .line 16
    const/4 v0, 0x0

    .line 17
    sget-object v1, Lzxo;->f:Llhz;

    .line 18
    .line 19
    aput-object v1, p0, v0

    .line 20
    .line 21
    return-object p0
.end method

.method public static o([BII)Ljava/lang/String;
    .locals 0

    .line 1
    if-nez p2, :cond_0

    .line 2
    .line 3
    const-string p0, ""

    .line 4
    .line 5
    goto :goto_0

    .line 6
    :cond_0
    invoke-static {p0, p1, p2}, Lzwz;->q([BII)Ljava/lang/String;

    .line 7
    .line 8
    .line 9
    move-result-object p0

    .line 10
    :goto_0
    return-object p0
.end method

.method public static p([BII)Z
    .locals 8

    .line 1
    :goto_0
    const/4 v0, 0x1

    .line 2
    if-ge p1, p2, :cond_8

    .line 3
    .line 4
    aget-byte v1, p0, p1

    .line 5
    .line 6
    if-ltz v1, :cond_0

    .line 7
    .line 8
    add-int/lit8 p1, p1, 0x1

    .line 9
    .line 10
    goto :goto_0

    .line 11
    :cond_0
    :goto_1
    if-ge p1, p2, :cond_8

    .line 12
    .line 13
    add-int/lit8 v1, p1, 0x1

    .line 14
    .line 15
    aget-byte v2, p0, p1

    .line 16
    .line 17
    if-gez v2, :cond_6

    .line 18
    .line 19
    const/16 v3, -0x20

    .line 20
    .line 21
    const/16 v4, -0x41

    .line 22
    .line 23
    const/4 v5, 0x0

    .line 24
    if-ge v2, v3, :cond_1

    .line 25
    .line 26
    if-ge v1, p2, :cond_5

    .line 27
    .line 28
    const/16 v3, -0x3e

    .line 29
    .line 30
    if-lt v2, v3, :cond_5

    .line 31
    .line 32
    add-int/lit8 p1, p1, 0x2

    .line 33
    .line 34
    aget-byte v1, p0, v1

    .line 35
    .line 36
    if-le v1, v4, :cond_7

    .line 37
    .line 38
    goto :goto_2

    .line 39
    :cond_1
    const/16 v6, -0x10

    .line 40
    .line 41
    if-ge v2, v6, :cond_4

    .line 42
    .line 43
    add-int/lit8 v6, p2, -0x1

    .line 44
    .line 45
    if-ge v1, v6, :cond_5

    .line 46
    .line 47
    add-int/lit8 v6, p1, 0x2

    .line 48
    .line 49
    aget-byte v1, p0, v1

    .line 50
    .line 51
    if-gt v1, v4, :cond_5

    .line 52
    .line 53
    const/16 v7, -0x60

    .line 54
    .line 55
    if-ne v2, v3, :cond_2

    .line 56
    .line 57
    if-lt v1, v7, :cond_5

    .line 58
    .line 59
    :cond_2
    const/16 v3, -0x13

    .line 60
    .line 61
    if-ne v2, v3, :cond_3

    .line 62
    .line 63
    if-ge v1, v7, :cond_5

    .line 64
    .line 65
    :cond_3
    add-int/lit8 p1, p1, 0x3

    .line 66
    .line 67
    aget-byte v1, p0, v6

    .line 68
    .line 69
    if-le v1, v4, :cond_7

    .line 70
    .line 71
    goto :goto_2

    .line 72
    :cond_4
    add-int/lit8 v3, p2, -0x2

    .line 73
    .line 74
    if-ge v1, v3, :cond_5

    .line 75
    .line 76
    add-int/lit8 v3, p1, 0x2

    .line 77
    .line 78
    aget-byte v1, p0, v1

    .line 79
    .line 80
    if-gt v1, v4, :cond_5

    .line 81
    .line 82
    shl-int/lit8 v2, v2, 0x1c

    .line 83
    .line 84
    add-int/lit8 v1, v1, 0x70

    .line 85
    .line 86
    add-int/2addr v2, v1

    .line 87
    shr-int/lit8 v2, v2, 0x1e

    .line 88
    .line 89
    if-nez v2, :cond_5

    .line 90
    .line 91
    add-int/lit8 v1, p1, 0x3

    .line 92
    .line 93
    aget-byte v2, p0, v3

    .line 94
    .line 95
    if-gt v2, v4, :cond_5

    .line 96
    .line 97
    add-int/lit8 p1, p1, 0x4

    .line 98
    .line 99
    aget-byte v1, p0, v1

    .line 100
    .line 101
    if-le v1, v4, :cond_7

    .line 102
    .line 103
    :cond_5
    :goto_2
    move v0, v5

    .line 104
    goto :goto_3

    .line 105
    :cond_6
    move p1, v1

    .line 106
    :cond_7
    goto :goto_1

    .line 107
    :cond_8
    :goto_3
    return v0
.end method

.method public static q([BII)Ljava/lang/String;
    .locals 11

    .line 1
    array-length v0, p0

    .line 2
    sub-int v1, v0, p1

    .line 3
    .line 4
    or-int v2, p1, p2

    .line 5
    .line 6
    sub-int/2addr v1, p2

    .line 7
    or-int/2addr v2, v1

    .line 8
    const/4 v1, 0x0

    .line 9
    if-ltz v2, :cond_e

    .line 10
    .line 11
    add-int v0, p1, p2

    .line 12
    .line 13
    new-array p2, p2, [C

    .line 14
    .line 15
    move v2, v1

    .line 16
    :goto_0
    if-ge p1, v0, :cond_0

    .line 17
    .line 18
    aget-byte v3, p0, p1

    .line 19
    .line 20
    if-ltz v3, :cond_0

    .line 21
    .line 22
    add-int/lit8 p1, p1, 0x1

    .line 23
    .line 24
    add-int/lit8 v4, v2, 0x1

    .line 25
    .line 26
    int-to-char v3, v3

    .line 27
    aput-char v3, p2, v2

    .line 28
    .line 29
    move v2, v4

    .line 30
    goto :goto_0

    .line 31
    :cond_0
    :goto_1
    if-ge p1, v0, :cond_d

    .line 32
    .line 33
    add-int/lit8 v3, p1, 0x1

    .line 34
    .line 35
    aget-byte v4, p0, p1

    .line 36
    .line 37
    if-ltz v4, :cond_2

    .line 38
    .line 39
    add-int/lit8 p1, v2, 0x1

    .line 40
    .line 41
    int-to-char v4, v4

    .line 42
    aput-char v4, p2, v2

    .line 43
    .line 44
    :goto_2
    if-ge v3, v0, :cond_1

    .line 45
    .line 46
    aget-byte v2, p0, v3

    .line 47
    .line 48
    if-ltz v2, :cond_1

    .line 49
    .line 50
    add-int/lit8 v3, v3, 0x1

    .line 51
    .line 52
    add-int/lit8 v4, p1, 0x1

    .line 53
    .line 54
    int-to-char v2, v2

    .line 55
    aput-char v2, p2, p1

    .line 56
    .line 57
    move p1, v4

    .line 58
    goto :goto_2

    .line 59
    :cond_1
    move v2, p1

    .line 60
    move p1, v3

    .line 61
    goto/16 :goto_3

    .line 62
    .line 63
    :cond_2
    const/16 v5, -0x20

    .line 64
    .line 65
    const/16 v6, -0x41

    .line 66
    .line 67
    const-string v7, "Protocol message had invalid UTF-8."

    .line 68
    .line 69
    if-ge v4, v5, :cond_5

    .line 70
    .line 71
    if-ge v3, v0, :cond_4

    .line 72
    .line 73
    add-int/lit8 v5, v2, 0x1

    .line 74
    .line 75
    add-int/lit8 p1, p1, 0x2

    .line 76
    .line 77
    aget-byte v3, p0, v3

    .line 78
    .line 79
    const/16 v8, -0x3e

    .line 80
    .line 81
    if-lt v4, v8, :cond_3

    .line 82
    .line 83
    if-gt v3, v6, :cond_3

    .line 84
    .line 85
    and-int/lit8 v4, v4, 0x1f

    .line 86
    .line 87
    shl-int/lit8 v4, v4, 0x6

    .line 88
    .line 89
    and-int/lit8 v3, v3, 0x3f

    .line 90
    .line 91
    or-int/2addr v4, v3

    .line 92
    int-to-char v3, v4

    .line 93
    aput-char v3, p2, v2

    .line 94
    .line 95
    move v2, v5

    .line 96
    goto/16 :goto_3

    .line 97
    .line 98
    :cond_3
    new-instance p0, Laaya;

    .line 99
    .line 100
    invoke-direct {p0, v7}, Laaya;-><init>(Ljava/lang/String;)V

    .line 101
    .line 102
    .line 103
    throw p0

    .line 104
    :cond_4
    new-instance p0, Laaya;

    .line 105
    .line 106
    invoke-direct {p0, v7}, Laaya;-><init>(Ljava/lang/String;)V

    .line 107
    .line 108
    .line 109
    throw p0

    .line 110
    :cond_5
    const/16 v8, -0x10

    .line 111
    .line 112
    if-ge v4, v8, :cond_a

    .line 113
    .line 114
    add-int/lit8 v8, v0, -0x1

    .line 115
    .line 116
    if-ge v3, v8, :cond_9

    .line 117
    .line 118
    add-int/lit8 v8, v2, 0x1

    .line 119
    .line 120
    add-int/lit8 v9, p1, 0x2

    .line 121
    .line 122
    aget-byte v3, p0, v3

    .line 123
    .line 124
    add-int/lit8 p1, p1, 0x3

    .line 125
    .line 126
    aget-byte v9, p0, v9

    .line 127
    .line 128
    if-gt v3, v6, :cond_8

    .line 129
    .line 130
    const/16 v10, -0x60

    .line 131
    .line 132
    if-ne v4, v5, :cond_6

    .line 133
    .line 134
    if-lt v3, v10, :cond_8

    .line 135
    .line 136
    move v4, v5

    .line 137
    :cond_6
    const/16 v5, -0x13

    .line 138
    .line 139
    if-ne v4, v5, :cond_7

    .line 140
    .line 141
    if-ge v3, v10, :cond_8

    .line 142
    .line 143
    move v4, v5

    .line 144
    :cond_7
    if-gt v9, v6, :cond_8

    .line 145
    .line 146
    and-int/lit8 v4, v4, 0xf

    .line 147
    .line 148
    and-int/lit8 v3, v3, 0x3f

    .line 149
    .line 150
    shl-int/lit8 v4, v4, 0xc

    .line 151
    .line 152
    shl-int/lit8 v3, v3, 0x6

    .line 153
    .line 154
    or-int/2addr v4, v3

    .line 155
    and-int/lit8 v9, v9, 0x3f

    .line 156
    .line 157
    or-int/2addr v4, v9

    .line 158
    int-to-char v3, v4

    .line 159
    aput-char v3, p2, v2

    .line 160
    .line 161
    move v2, v8

    .line 162
    goto :goto_3

    .line 163
    :cond_8
    new-instance p0, Laaya;

    .line 164
    .line 165
    invoke-direct {p0, v7}, Laaya;-><init>(Ljava/lang/String;)V

    .line 166
    .line 167
    .line 168
    throw p0

    .line 169
    :cond_9
    new-instance p0, Laaya;

    .line 170
    .line 171
    invoke-direct {p0, v7}, Laaya;-><init>(Ljava/lang/String;)V

    .line 172
    .line 173
    .line 174
    throw p0

    .line 175
    :cond_a
    add-int/lit8 v5, v0, -0x2

    .line 176
    .line 177
    if-ge v3, v5, :cond_c

    .line 178
    .line 179
    add-int/lit8 v5, p1, 0x2

    .line 180
    .line 181
    aget-byte v3, p0, v3

    .line 182
    .line 183
    add-int/lit8 v8, p1, 0x3

    .line 184
    .line 185
    aget-byte v5, p0, v5

    .line 186
    .line 187
    add-int/lit8 p1, p1, 0x4

    .line 188
    .line 189
    aget-byte v8, p0, v8

    .line 190
    .line 191
    if-gt v3, v6, :cond_b

    .line 192
    .line 193
    shl-int/lit8 v9, v4, 0x1c

    .line 194
    .line 195
    add-int/lit8 v10, v3, 0x70

    .line 196
    .line 197
    add-int/2addr v9, v10

    .line 198
    shr-int/lit8 v9, v9, 0x1e

    .line 199
    .line 200
    if-nez v9, :cond_b

    .line 201
    .line 202
    if-gt v5, v6, :cond_b

    .line 203
    .line 204
    if-gt v8, v6, :cond_b

    .line 205
    .line 206
    add-int/lit8 v6, v2, 0x1

    .line 207
    .line 208
    and-int/lit8 v4, v4, 0x7

    .line 209
    .line 210
    and-int/lit8 v3, v3, 0x3f

    .line 211
    .line 212
    and-int/lit8 v5, v5, 0x3f

    .line 213
    .line 214
    shl-int/lit8 v4, v4, 0x12

    .line 215
    .line 216
    shl-int/lit8 v3, v3, 0xc

    .line 217
    .line 218
    or-int/2addr v4, v3

    .line 219
    shl-int/lit8 v5, v5, 0x6

    .line 220
    .line 221
    or-int/2addr v4, v5

    .line 222
    and-int/lit8 v8, v8, 0x3f

    .line 223
    .line 224
    or-int/2addr v4, v8

    .line 225
    ushr-int/lit8 v3, v4, 0xa

    .line 226
    .line 227
    const v5, 0xd7c0

    .line 228
    .line 229
    .line 230
    add-int/2addr v3, v5

    .line 231
    int-to-char v3, v3

    .line 232
    aput-char v3, p2, v2

    .line 233
    .line 234
    and-int/lit16 v4, v4, 0x3ff

    .line 235
    .line 236
    const v3, 0xdc00

    .line 237
    .line 238
    .line 239
    add-int/2addr v4, v3

    .line 240
    int-to-char v3, v4

    .line 241
    aput-char v3, p2, v6

    .line 242
    .line 243
    add-int/lit8 v2, v2, 0x2

    .line 244
    .line 245
    :goto_3
    goto/16 :goto_1

    .line 246
    .line 247
    :cond_b
    new-instance p0, Laaya;

    .line 248
    .line 249
    invoke-direct {p0, v7}, Laaya;-><init>(Ljava/lang/String;)V

    .line 250
    .line 251
    .line 252
    throw p0

    .line 253
    :cond_c
    new-instance p0, Laaya;

    .line 254
    .line 255
    invoke-direct {p0, v7}, Laaya;-><init>(Ljava/lang/String;)V

    .line 256
    .line 257
    .line 258
    throw p0

    .line 259
    :cond_d
    new-instance p0, Ljava/lang/String;

    .line 260
    .line 261
    invoke-direct {p0, p2, v1, v2}, Ljava/lang/String;-><init>([CII)V

    .line 262
    .line 263
    .line 264
    return-object p0

    .line 265
    :cond_e
    new-instance p0, Ljava/lang/ArrayIndexOutOfBoundsException;

    .line 266
    .line 267
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 268
    .line 269
    .line 270
    move-result-object v0

    .line 271
    const/4 v2, 0x3

    .line 272
    new-array v2, v2, [Ljava/lang/Object;

    .line 273
    .line 274
    aput-object v0, v2, v1

    .line 275
    .line 276
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 277
    .line 278
    .line 279
    move-result-object p1

    .line 280
    const/4 v0, 0x1

    .line 281
    aput-object p1, v2, v0

    .line 282
    .line 283
    invoke-static {p2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 284
    .line 285
    .line 286
    move-result-object p1

    .line 287
    const/4 p2, 0x2

    .line 288
    aput-object p1, v2, p2

    .line 289
    .line 290
    const-string p1, "buffer length=%d, index=%d, size=%d"

    .line 291
    .line 292
    invoke-static {p1, v2}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 293
    .line 294
    .line 295
    move-result-object p1

    .line 296
    invoke-direct {p0, p1}, Ljava/lang/ArrayIndexOutOfBoundsException;-><init>(Ljava/lang/String;)V

    .line 297
    .line 298
    .line 299
    throw p0
.end method

.method protected static r(Ljava/lang/String;[BII)I
    .locals 2

    .line 1
    sget-object v0, Ljava/nio/charset/StandardCharsets;->UTF_8:Ljava/nio/charset/Charset;

    .line 2
    .line 3
    invoke-virtual {p0, v0}, Ljava/lang/String;->getBytes(Ljava/nio/charset/Charset;)[B

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    array-length v0, p0

    .line 8
    sub-int v1, v0, p2

    .line 9
    .line 10
    if-gt v1, p3, :cond_0

    .line 11
    .line 12
    const/4 p3, 0x0

    .line 13
    invoke-static {p0, p3, p1, p2, v0}, Ljava/lang/System;->arraycopy(Ljava/lang/Object;ILjava/lang/Object;II)V

    .line 14
    .line 15
    .line 16
    add-int/2addr p2, v0

    .line 17
    return p2

    .line 18
    :cond_0
    new-instance p0, Ljava/lang/ArrayIndexOutOfBoundsException;

    .line 19
    .line 20
    const-string p1, "Not enough space in output buffer to encode UTF-8 string"

    .line 21
    .line 22
    invoke-direct {p0, p1}, Ljava/lang/ArrayIndexOutOfBoundsException;-><init>(Ljava/lang/String;)V

    .line 23
    .line 24
    .line 25
    throw p0
.end method

.method public static s(Ljava/lang/String;)I
    .locals 8

    .line 1
    invoke-virtual {p0}, Ljava/lang/String;->length()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, 0x0

    .line 6
    move v2, v1

    .line 7
    :goto_0
    if-ge v2, v0, :cond_0

    .line 8
    .line 9
    invoke-virtual {p0, v2}, Ljava/lang/String;->charAt(I)C

    .line 10
    .line 11
    .line 12
    move-result v3

    .line 13
    const/16 v4, 0x80

    .line 14
    .line 15
    if-ge v3, v4, :cond_0

    .line 16
    .line 17
    add-int/lit8 v2, v2, 0x1

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    move v3, v0

    .line 21
    :goto_1
    if-ge v2, v0, :cond_6

    .line 22
    .line 23
    invoke-virtual {p0, v2}, Ljava/lang/String;->charAt(I)C

    .line 24
    .line 25
    .line 26
    move-result v4

    .line 27
    const/16 v5, 0x800

    .line 28
    .line 29
    if-ge v4, v5, :cond_1

    .line 30
    .line 31
    rsub-int/lit8 v4, v4, 0x7f

    .line 32
    .line 33
    ushr-int/lit8 v4, v4, 0x1f

    .line 34
    .line 35
    add-int/2addr v3, v4

    .line 36
    add-int/lit8 v2, v2, 0x1

    .line 37
    .line 38
    goto :goto_1

    .line 39
    :cond_1
    :try_start_0
    invoke-virtual {p0}, Ljava/lang/String;->length()I

    .line 40
    .line 41
    .line 42
    move-result v4

    .line 43
    :goto_2
    if-ge v2, v4, :cond_5

    .line 44
    .line 45
    invoke-virtual {p0, v2}, Ljava/lang/String;->charAt(I)C

    .line 46
    .line 47
    .line 48
    move-result v6

    .line 49
    if-ge v6, v5, :cond_2

    .line 50
    .line 51
    rsub-int/lit8 v6, v6, 0x7f

    .line 52
    .line 53
    ushr-int/lit8 v6, v6, 0x1f

    .line 54
    .line 55
    add-int/2addr v1, v6

    .line 56
    goto :goto_3

    .line 57
    :cond_2
    add-int/lit8 v1, v1, 0x2

    .line 58
    .line 59
    const v7, 0xd800

    .line 60
    .line 61
    .line 62
    if-lt v6, v7, :cond_4

    .line 63
    .line 64
    const v7, 0xdfff

    .line 65
    .line 66
    .line 67
    if-gt v6, v7, :cond_4

    .line 68
    .line 69
    invoke-static {p0, v2}, Ljava/lang/Character;->codePointAt(Ljava/lang/CharSequence;I)I

    .line 70
    .line 71
    .line 72
    move-result v6

    .line 73
    const/high16 v7, 0x10000

    .line 74
    .line 75
    if-lt v6, v7, :cond_3

    .line 76
    .line 77
    add-int/lit8 v2, v2, 0x1

    .line 78
    .line 79
    goto :goto_3

    .line 80
    :cond_3
    new-instance v0, Laazo;

    .line 81
    .line 82
    invoke-direct {v0, v2, v4}, Laazo;-><init>(II)V

    .line 83
    .line 84
    .line 85
    throw v0
    :try_end_0
    .catch Laazo; {:try_start_0 .. :try_end_0} :catch_0

    .line 86
    :cond_4
    :goto_3
    add-int/lit8 v2, v2, 0x1

    .line 87
    .line 88
    goto :goto_2

    .line 89
    :cond_5
    add-int/2addr v3, v1

    .line 90
    goto :goto_4

    .line 91
    :catch_0
    sget-object v0, Ljava/nio/charset/StandardCharsets;->UTF_8:Ljava/nio/charset/Charset;

    .line 92
    .line 93
    invoke-virtual {p0, v0}, Ljava/lang/String;->getBytes(Ljava/nio/charset/Charset;)[B

    .line 94
    .line 95
    .line 96
    move-result-object p0

    .line 97
    array-length p0, p0

    .line 98
    goto :goto_5

    .line 99
    :cond_6
    :goto_4
    if-lt v3, v0, :cond_7

    .line 100
    .line 101
    move p0, v3

    .line 102
    :goto_5
    return p0

    .line 103
    :cond_7
    int-to-long v0, v3

    .line 104
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 105
    .line 106
    new-instance v2, Ljava/lang/StringBuilder;

    .line 107
    .line 108
    const-string v3, "UTF-8 length does not fit in int: "

    .line 109
    .line 110
    invoke-direct {v2, v3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 111
    .line 112
    .line 113
    const-wide v3, 0x100000000L

    .line 114
    .line 115
    .line 116
    .line 117
    .line 118
    add-long/2addr v0, v3

    .line 119
    invoke-virtual {v2, v0, v1}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    .line 120
    .line 121
    .line 122
    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 123
    .line 124
    .line 125
    move-result-object v0

    .line 126
    invoke-direct {p0, v0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 127
    .line 128
    .line 129
    throw p0
.end method

.method public static t(Ljava/lang/String;[BII)I
    .locals 10

    .line 1
    invoke-virtual {p0}, Ljava/lang/String;->length()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, 0x0

    .line 6
    :goto_0
    add-int v2, p2, p3

    .line 7
    .line 8
    const/16 v3, 0x80

    .line 9
    .line 10
    if-ge v1, v0, :cond_0

    .line 11
    .line 12
    add-int v4, v1, p2

    .line 13
    .line 14
    if-ge v4, v2, :cond_0

    .line 15
    .line 16
    invoke-virtual {p0, v1}, Ljava/lang/String;->charAt(I)C

    .line 17
    .line 18
    .line 19
    move-result v5

    .line 20
    if-ge v5, v3, :cond_0

    .line 21
    .line 22
    int-to-byte v2, v5

    .line 23
    aput-byte v2, p1, v4

    .line 24
    .line 25
    add-int/lit8 v1, v1, 0x1

    .line 26
    .line 27
    goto :goto_0

    .line 28
    :cond_0
    if-ne v1, v0, :cond_1

    .line 29
    .line 30
    add-int/2addr p2, v0

    .line 31
    return p2

    .line 32
    :cond_1
    add-int v4, p2, v1

    .line 33
    .line 34
    :goto_1
    if-ge v1, v0, :cond_a

    .line 35
    .line 36
    invoke-virtual {p0, v1}, Ljava/lang/String;->charAt(I)C

    .line 37
    .line 38
    .line 39
    move-result v5

    .line 40
    if-ge v5, v3, :cond_2

    .line 41
    .line 42
    if-ge v4, v2, :cond_2

    .line 43
    .line 44
    add-int/lit8 v6, v4, 0x1

    .line 45
    .line 46
    int-to-byte v5, v5

    .line 47
    aput-byte v5, p1, v4

    .line 48
    .line 49
    move v4, v6

    .line 50
    goto/16 :goto_2

    .line 51
    .line 52
    :cond_2
    const/16 v6, 0x800

    .line 53
    .line 54
    if-ge v5, v6, :cond_3

    .line 55
    .line 56
    add-int/lit8 v6, v2, -0x2

    .line 57
    .line 58
    if-gt v4, v6, :cond_3

    .line 59
    .line 60
    add-int/lit8 v6, v4, 0x1

    .line 61
    .line 62
    add-int/lit8 v7, v4, 0x2

    .line 63
    .line 64
    ushr-int/lit8 v8, v5, 0x6

    .line 65
    .line 66
    or-int/lit16 v8, v8, 0x3c0

    .line 67
    .line 68
    int-to-byte v8, v8

    .line 69
    aput-byte v8, p1, v4

    .line 70
    .line 71
    and-int/lit8 v5, v5, 0x3f

    .line 72
    .line 73
    or-int/2addr v5, v3

    .line 74
    int-to-byte v4, v5

    .line 75
    aput-byte v4, p1, v6

    .line 76
    .line 77
    move v4, v7

    .line 78
    goto :goto_2

    .line 79
    :cond_3
    const v6, 0xdfff

    .line 80
    .line 81
    .line 82
    const v7, 0xd800

    .line 83
    .line 84
    .line 85
    if-lt v5, v7, :cond_4

    .line 86
    .line 87
    if-le v5, v6, :cond_5

    .line 88
    .line 89
    :cond_4
    add-int/lit8 v8, v2, -0x3

    .line 90
    .line 91
    if-gt v4, v8, :cond_5

    .line 92
    .line 93
    add-int/lit8 v6, v4, 0x1

    .line 94
    .line 95
    add-int/lit8 v7, v4, 0x2

    .line 96
    .line 97
    add-int/lit8 v8, v4, 0x3

    .line 98
    .line 99
    ushr-int/lit8 v9, v5, 0xc

    .line 100
    .line 101
    or-int/lit16 v9, v9, 0x1e0

    .line 102
    .line 103
    int-to-byte v9, v9

    .line 104
    aput-byte v9, p1, v4

    .line 105
    .line 106
    ushr-int/lit8 v4, v5, 0x6

    .line 107
    .line 108
    and-int/lit8 v4, v4, 0x3f

    .line 109
    .line 110
    or-int/2addr v4, v3

    .line 111
    int-to-byte v4, v4

    .line 112
    aput-byte v4, p1, v6

    .line 113
    .line 114
    and-int/lit8 v5, v5, 0x3f

    .line 115
    .line 116
    or-int/2addr v5, v3

    .line 117
    int-to-byte v4, v5

    .line 118
    aput-byte v4, p1, v7

    .line 119
    .line 120
    move v4, v8

    .line 121
    goto :goto_2

    .line 122
    :cond_5
    add-int/lit8 v8, v2, -0x4

    .line 123
    .line 124
    if-gt v4, v8, :cond_7

    .line 125
    .line 126
    add-int/lit8 v1, v1, 0x1

    .line 127
    .line 128
    invoke-virtual {p0}, Ljava/lang/String;->length()I

    .line 129
    .line 130
    .line 131
    move-result v6

    .line 132
    if-eq v1, v6, :cond_6

    .line 133
    .line 134
    invoke-virtual {p0, v1}, Ljava/lang/String;->charAt(I)C

    .line 135
    .line 136
    .line 137
    move-result v6

    .line 138
    invoke-static {v5, v6}, Ljava/lang/Character;->isSurrogatePair(CC)Z

    .line 139
    .line 140
    .line 141
    move-result v7

    .line 142
    if-eqz v7, :cond_6

    .line 143
    .line 144
    add-int/lit8 v7, v4, 0x1

    .line 145
    .line 146
    add-int/lit8 v8, v4, 0x2

    .line 147
    .line 148
    add-int/lit8 v9, v4, 0x3

    .line 149
    .line 150
    invoke-static {v5, v6}, Ljava/lang/Character;->toCodePoint(CC)I

    .line 151
    .line 152
    .line 153
    move-result v5

    .line 154
    ushr-int/lit8 v6, v5, 0x12

    .line 155
    .line 156
    or-int/lit16 v6, v6, 0xf0

    .line 157
    .line 158
    int-to-byte v6, v6

    .line 159
    aput-byte v6, p1, v4

    .line 160
    .line 161
    ushr-int/lit8 v6, v5, 0xc

    .line 162
    .line 163
    and-int/lit8 v6, v6, 0x3f

    .line 164
    .line 165
    or-int/2addr v6, v3

    .line 166
    int-to-byte v6, v6

    .line 167
    aput-byte v6, p1, v7

    .line 168
    .line 169
    ushr-int/lit8 v6, v5, 0x6

    .line 170
    .line 171
    and-int/lit8 v6, v6, 0x3f

    .line 172
    .line 173
    or-int/2addr v6, v3

    .line 174
    int-to-byte v6, v6

    .line 175
    aput-byte v6, p1, v8

    .line 176
    .line 177
    add-int/lit8 v4, v4, 0x4

    .line 178
    .line 179
    and-int/lit8 v5, v5, 0x3f

    .line 180
    .line 181
    or-int/2addr v5, v3

    .line 182
    int-to-byte v5, v5

    .line 183
    aput-byte v5, p1, v9

    .line 184
    .line 185
    :goto_2
    add-int/lit8 v1, v1, 0x1

    .line 186
    .line 187
    goto/16 :goto_1

    .line 188
    .line 189
    :cond_6
    invoke-static {p0, p1, p2, p3}, Lzwz;->r(Ljava/lang/String;[BII)I

    .line 190
    .line 191
    .line 192
    move-result p2

    .line 193
    goto :goto_3

    .line 194
    :cond_7
    if-lt v5, v7, :cond_9

    .line 195
    .line 196
    if-gt v5, v6, :cond_9

    .line 197
    .line 198
    add-int/lit8 v1, v1, 0x1

    .line 199
    .line 200
    invoke-virtual {p0}, Ljava/lang/String;->length()I

    .line 201
    .line 202
    .line 203
    move-result v0

    .line 204
    if-eq v1, v0, :cond_8

    .line 205
    .line 206
    invoke-virtual {p0, v1}, Ljava/lang/String;->charAt(I)C

    .line 207
    .line 208
    .line 209
    move-result v0

    .line 210
    invoke-static {v5, v0}, Ljava/lang/Character;->isSurrogatePair(CC)Z

    .line 211
    .line 212
    .line 213
    move-result v0

    .line 214
    if-nez v0, :cond_9

    .line 215
    .line 216
    :cond_8
    invoke-static {p0, p1, p2, p3}, Lzwz;->r(Ljava/lang/String;[BII)I

    .line 217
    .line 218
    .line 219
    move-result p2

    .line 220
    goto :goto_3

    .line 221
    :cond_9
    new-instance p0, Ljava/lang/ArrayIndexOutOfBoundsException;

    .line 222
    .line 223
    const-string p1, "Not enough space in output buffer to encode UTF-8 string"

    .line 224
    .line 225
    invoke-direct {p0, p1}, Ljava/lang/ArrayIndexOutOfBoundsException;-><init>(Ljava/lang/String;)V

    .line 226
    .line 227
    .line 228
    throw p0

    .line 229
    :cond_a
    move p2, v4

    .line 230
    :goto_3
    return p2
.end method

.method public static u(Labza;Ljava/util/List;)Labza;
    .locals 2

    .line 1
    if-eqz p0, :cond_1

    .line 2
    .line 3
    invoke-interface {p1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 4
    .line 5
    .line 6
    move-result-object p1

    .line 7
    :goto_0
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    if-eqz v0, :cond_0

    .line 12
    .line 13
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    check-cast v0, Labzc;

    .line 18
    .line 19
    new-instance v1, Labzd;

    .line 20
    .line 21
    invoke-direct {v1, p0, v0}, Labzd;-><init>(Labza;Labzc;)V

    .line 22
    .line 23
    .line 24
    move-object p0, v1

    .line 25
    goto :goto_0

    .line 26
    :cond_0
    return-object p0

    .line 27
    :cond_1
    new-instance p0, Ljava/lang/NullPointerException;

    .line 28
    .line 29
    const-string p1, "channel"

    .line 30
    .line 31
    invoke-direct {p0, p1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 32
    .line 33
    .line 34
    throw p0
.end method

.method public static varargs v(Labza;[Labzc;)Labza;
    .locals 0

    .line 1
    invoke-static {p1}, Ljava/util/Arrays;->asList([Ljava/lang/Object;)Ljava/util/List;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    invoke-static {p0, p1}, Lzwz;->u(Labza;Ljava/util/List;)Labza;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    return-object p0
.end method

.method public static w(Labza;Ljava/util/List;)Labza;
    .locals 1

    .line 1
    new-instance v0, Ljava/util/ArrayList;

    .line 2
    .line 3
    invoke-direct {v0, p1}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

    .line 4
    .line 5
    .line 6
    invoke-static {v0}, Ljava/util/Collections;->reverse(Ljava/util/List;)V

    .line 7
    .line 8
    .line 9
    invoke-static {p0, v0}, Lzwz;->u(Labza;Ljava/util/List;)Labza;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    return-object p0
.end method

.method public static varargs x(Labza;[Labzc;)Labza;
    .locals 0

    .line 1
    invoke-static {p1}, Ljava/util/Arrays;->asList([Ljava/lang/Object;)Ljava/util/List;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    invoke-static {p0, p1}, Lzwz;->w(Labza;Ljava/util/List;)Labza;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    return-object p0
.end method


# virtual methods
.method public a(Lacdg;Lacca;)V
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public b(Lzwz;Lacca;)V
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public c(Labze;)Labzf;
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public d(Ljava/lang/String;Ljava/lang/Throwable;)V
    .locals 0

    .line 1
    return-void
.end method

.method public e()V
    .locals 0

    .line 1
    return-void
.end method

.method public f(I)V
    .locals 0

    .line 1
    return-void
.end method

.method public g(Ljava/lang/Object;)V
    .locals 0

    .line 1
    return-void
.end method

.method public h(Lacca;)V
    .locals 0

    .line 1
    return-void
.end method

.method public i(Ljava/lang/Object;)V
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public j()V
    .locals 0

    .line 1
    return-void
.end method

.method public y()Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method
