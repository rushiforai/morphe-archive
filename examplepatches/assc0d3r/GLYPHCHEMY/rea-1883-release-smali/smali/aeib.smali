.class public final Laeib;
.super Ljava/lang/Object;
.source "PG"


# direct methods
.method public static a([BII)Ljava/lang/String;
    .locals 10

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
    const-string v6, "Protocol message had invalid UTF-8."

    .line 66
    .line 67
    if-ge v4, v5, :cond_5

    .line 68
    .line 69
    if-ge v3, v0, :cond_4

    .line 70
    .line 71
    add-int/lit8 v5, v2, 0x1

    .line 72
    .line 73
    add-int/lit8 p1, p1, 0x2

    .line 74
    .line 75
    aget-byte v3, p0, v3

    .line 76
    .line 77
    const/16 v7, -0x3e

    .line 78
    .line 79
    if-lt v4, v7, :cond_3

    .line 80
    .line 81
    invoke-static {v3}, Laeib;->c(B)Z

    .line 82
    .line 83
    .line 84
    move-result v7

    .line 85
    if-nez v7, :cond_3

    .line 86
    .line 87
    and-int/lit8 v4, v4, 0x1f

    .line 88
    .line 89
    shl-int/lit8 v4, v4, 0x6

    .line 90
    .line 91
    and-int/lit8 v3, v3, 0x3f

    .line 92
    .line 93
    or-int/2addr v4, v3

    .line 94
    int-to-char v3, v4

    .line 95
    aput-char v3, p2, v2

    .line 96
    .line 97
    move v2, v5

    .line 98
    goto/16 :goto_3

    .line 99
    .line 100
    :cond_3
    new-instance p0, Laegs;

    .line 101
    .line 102
    invoke-direct {p0, v6}, Laegs;-><init>(Ljava/lang/String;)V

    .line 103
    .line 104
    .line 105
    throw p0

    .line 106
    :cond_4
    new-instance p0, Laegs;

    .line 107
    .line 108
    invoke-direct {p0, v6}, Laegs;-><init>(Ljava/lang/String;)V

    .line 109
    .line 110
    .line 111
    throw p0

    .line 112
    :cond_5
    const/16 v7, -0x10

    .line 113
    .line 114
    if-ge v4, v7, :cond_a

    .line 115
    .line 116
    add-int/lit8 v7, v0, -0x1

    .line 117
    .line 118
    if-ge v3, v7, :cond_9

    .line 119
    .line 120
    add-int/lit8 v7, v2, 0x1

    .line 121
    .line 122
    add-int/lit8 v8, p1, 0x2

    .line 123
    .line 124
    aget-byte v3, p0, v3

    .line 125
    .line 126
    add-int/lit8 p1, p1, 0x3

    .line 127
    .line 128
    aget-byte v8, p0, v8

    .line 129
    .line 130
    invoke-static {v3}, Laeib;->c(B)Z

    .line 131
    .line 132
    .line 133
    move-result v9

    .line 134
    if-nez v9, :cond_8

    .line 135
    .line 136
    const/16 v9, -0x60

    .line 137
    .line 138
    if-ne v4, v5, :cond_6

    .line 139
    .line 140
    if-lt v3, v9, :cond_8

    .line 141
    .line 142
    move v4, v5

    .line 143
    :cond_6
    const/16 v5, -0x13

    .line 144
    .line 145
    if-ne v4, v5, :cond_7

    .line 146
    .line 147
    if-ge v3, v9, :cond_8

    .line 148
    .line 149
    move v4, v5

    .line 150
    :cond_7
    invoke-static {v8}, Laeib;->c(B)Z

    .line 151
    .line 152
    .line 153
    move-result v5

    .line 154
    if-nez v5, :cond_8

    .line 155
    .line 156
    and-int/lit8 v4, v4, 0xf

    .line 157
    .line 158
    and-int/lit8 v3, v3, 0x3f

    .line 159
    .line 160
    and-int/lit8 v8, v8, 0x3f

    .line 161
    .line 162
    shl-int/lit8 v4, v4, 0xc

    .line 163
    .line 164
    shl-int/lit8 v3, v3, 0x6

    .line 165
    .line 166
    or-int/2addr v4, v3

    .line 167
    or-int/2addr v4, v8

    .line 168
    int-to-char v3, v4

    .line 169
    aput-char v3, p2, v2

    .line 170
    .line 171
    move v2, v7

    .line 172
    goto :goto_3

    .line 173
    :cond_8
    new-instance p0, Laegs;

    .line 174
    .line 175
    invoke-direct {p0, v6}, Laegs;-><init>(Ljava/lang/String;)V

    .line 176
    .line 177
    .line 178
    throw p0

    .line 179
    :cond_9
    new-instance p0, Laegs;

    .line 180
    .line 181
    invoke-direct {p0, v6}, Laegs;-><init>(Ljava/lang/String;)V

    .line 182
    .line 183
    .line 184
    throw p0

    .line 185
    :cond_a
    add-int/lit8 v5, v0, -0x2

    .line 186
    .line 187
    if-ge v3, v5, :cond_c

    .line 188
    .line 189
    add-int/lit8 v5, p1, 0x2

    .line 190
    .line 191
    aget-byte v3, p0, v3

    .line 192
    .line 193
    add-int/lit8 v7, p1, 0x3

    .line 194
    .line 195
    aget-byte v5, p0, v5

    .line 196
    .line 197
    add-int/lit8 p1, p1, 0x4

    .line 198
    .line 199
    aget-byte v7, p0, v7

    .line 200
    .line 201
    invoke-static {v3}, Laeib;->c(B)Z

    .line 202
    .line 203
    .line 204
    move-result v8

    .line 205
    if-nez v8, :cond_b

    .line 206
    .line 207
    shl-int/lit8 v8, v4, 0x1c

    .line 208
    .line 209
    add-int/lit8 v9, v3, 0x70

    .line 210
    .line 211
    add-int/2addr v8, v9

    .line 212
    shr-int/lit8 v8, v8, 0x1e

    .line 213
    .line 214
    if-nez v8, :cond_b

    .line 215
    .line 216
    invoke-static {v5}, Laeib;->c(B)Z

    .line 217
    .line 218
    .line 219
    move-result v8

    .line 220
    if-nez v8, :cond_b

    .line 221
    .line 222
    invoke-static {v7}, Laeib;->c(B)Z

    .line 223
    .line 224
    .line 225
    move-result v8

    .line 226
    if-nez v8, :cond_b

    .line 227
    .line 228
    add-int/lit8 v6, v2, 0x1

    .line 229
    .line 230
    and-int/lit8 v4, v4, 0x7

    .line 231
    .line 232
    and-int/lit8 v3, v3, 0x3f

    .line 233
    .line 234
    and-int/lit8 v5, v5, 0x3f

    .line 235
    .line 236
    and-int/lit8 v7, v7, 0x3f

    .line 237
    .line 238
    shl-int/lit8 v4, v4, 0x12

    .line 239
    .line 240
    shl-int/lit8 v3, v3, 0xc

    .line 241
    .line 242
    or-int/2addr v4, v3

    .line 243
    shl-int/lit8 v5, v5, 0x6

    .line 244
    .line 245
    or-int/2addr v4, v5

    .line 246
    or-int/2addr v4, v7

    .line 247
    ushr-int/lit8 v3, v4, 0xa

    .line 248
    .line 249
    const v5, 0xd7c0

    .line 250
    .line 251
    .line 252
    add-int/2addr v3, v5

    .line 253
    int-to-char v3, v3

    .line 254
    aput-char v3, p2, v2

    .line 255
    .line 256
    and-int/lit16 v4, v4, 0x3ff

    .line 257
    .line 258
    const v3, 0xdc00

    .line 259
    .line 260
    .line 261
    add-int/2addr v4, v3

    .line 262
    int-to-char v3, v4

    .line 263
    aput-char v3, p2, v6

    .line 264
    .line 265
    add-int/lit8 v2, v2, 0x2

    .line 266
    .line 267
    :goto_3
    goto/16 :goto_1

    .line 268
    .line 269
    :cond_b
    new-instance p0, Laegs;

    .line 270
    .line 271
    invoke-direct {p0, v6}, Laegs;-><init>(Ljava/lang/String;)V

    .line 272
    .line 273
    .line 274
    throw p0

    .line 275
    :cond_c
    new-instance p0, Laegs;

    .line 276
    .line 277
    invoke-direct {p0, v6}, Laegs;-><init>(Ljava/lang/String;)V

    .line 278
    .line 279
    .line 280
    throw p0

    .line 281
    :cond_d
    new-instance p0, Ljava/lang/String;

    .line 282
    .line 283
    invoke-direct {p0, p2, v1, v2}, Ljava/lang/String;-><init>([CII)V

    .line 284
    .line 285
    .line 286
    return-object p0

    .line 287
    :cond_e
    new-instance p0, Ljava/lang/ArrayIndexOutOfBoundsException;

    .line 288
    .line 289
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 290
    .line 291
    .line 292
    move-result-object v0

    .line 293
    const/4 v2, 0x3

    .line 294
    new-array v2, v2, [Ljava/lang/Object;

    .line 295
    .line 296
    aput-object v0, v2, v1

    .line 297
    .line 298
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 299
    .line 300
    .line 301
    move-result-object p1

    .line 302
    const/4 v0, 0x1

    .line 303
    aput-object p1, v2, v0

    .line 304
    .line 305
    invoke-static {p2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 306
    .line 307
    .line 308
    move-result-object p1

    .line 309
    const/4 p2, 0x2

    .line 310
    aput-object p1, v2, p2

    .line 311
    .line 312
    const-string p1, "buffer length=%d, index=%d, size=%d"

    .line 313
    .line 314
    invoke-static {p1, v2}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 315
    .line 316
    .line 317
    move-result-object p1

    .line 318
    invoke-direct {p0, p1}, Ljava/lang/ArrayIndexOutOfBoundsException;-><init>(Ljava/lang/String;)V

    .line 319
    .line 320
    .line 321
    throw p0
.end method

.method protected static final b(Ljava/lang/String;[BII)I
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

.method public static c(B)Z
    .locals 1

    .line 1
    const/16 v0, -0x41

    .line 2
    .line 3
    if-le p0, v0, :cond_0

    .line 4
    .line 5
    const/4 p0, 0x1

    .line 6
    goto :goto_0

    .line 7
    :cond_0
    const/4 p0, 0x0

    .line 8
    :goto_0
    return p0
.end method

.method public static final d(Ladtd;)Ladtd;
    .locals 5

    .line 1
    if-nez p0, :cond_0

    .line 2
    .line 3
    const-string v0, "<this>"

    .line 4
    .line 5
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    new-instance v0, Ladtc;

    .line 9
    .line 10
    invoke-direct {v0, p0}, Ladtc;-><init>(Ladtd;)V

    .line 11
    .line 12
    .line 13
    iget-object p0, p0, Ladtd;->g:Ladtf;

    .line 14
    .line 15
    new-instance v1, Ladtm;

    .line 16
    .line 17
    invoke-virtual {p0}, Ladtf;->jU()Ladsu;

    .line 18
    .line 19
    .line 20
    move-result-object v2

    .line 21
    invoke-virtual {p0}, Ladtf;->a()J

    .line 22
    .line 23
    .line 24
    move-result-wide v3

    .line 25
    invoke-direct {v1, v2, v3, v4}, Ladtm;-><init>(Ladsu;J)V

    .line 26
    .line 27
    .line 28
    iput-object v1, v0, Ladtc;->d:Ladtf;

    .line 29
    .line 30
    invoke-virtual {v0}, Ladtc;->a()Ladtd;

    .line 31
    .line 32
    .line 33
    move-result-object p0

    .line 34
    return-object p0
.end method

.method public static final e(Ljava/lang/String;)Ladth;
    .locals 2

    .line 1
    if-nez p0, :cond_0

    .line 2
    .line 3
    const-string v0, "javaName"

    .line 4
    .line 5
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    invoke-virtual {p0}, Ljava/lang/String;->hashCode()I

    .line 9
    .line 10
    .line 11
    move-result v0

    .line 12
    const v1, 0x4b88569

    .line 13
    .line 14
    .line 15
    if-eq v0, v1, :cond_2

    .line 16
    .line 17
    const v1, 0x4c38896

    .line 18
    .line 19
    .line 20
    if-eq v0, v1, :cond_1

    .line 21
    .line 22
    packed-switch v0, :pswitch_data_0

    .line 23
    .line 24
    .line 25
    goto :goto_1

    .line 26
    :pswitch_0
    const-string v0, "TLSv1.3"

    .line 27
    .line 28
    invoke-virtual {p0, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 29
    .line 30
    .line 31
    move-result v0

    .line 32
    if-eqz v0, :cond_3

    .line 33
    .line 34
    sget-object p0, Ladth;->a:Ladth;

    .line 35
    .line 36
    goto :goto_0

    .line 37
    :pswitch_1
    const-string v0, "TLSv1.2"

    .line 38
    .line 39
    invoke-virtual {p0, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 40
    .line 41
    .line 42
    move-result v0

    .line 43
    if-eqz v0, :cond_3

    .line 44
    .line 45
    sget-object p0, Ladth;->b:Ladth;

    .line 46
    .line 47
    goto :goto_0

    .line 48
    :pswitch_2
    const-string v0, "TLSv1.1"

    .line 49
    .line 50
    invoke-virtual {p0, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 51
    .line 52
    .line 53
    move-result v0

    .line 54
    if-eqz v0, :cond_3

    .line 55
    .line 56
    sget-object p0, Ladth;->c:Ladth;

    .line 57
    .line 58
    goto :goto_0

    .line 59
    :cond_1
    const-string v0, "TLSv1"

    .line 60
    .line 61
    invoke-virtual {p0, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 62
    .line 63
    .line 64
    move-result v0

    .line 65
    if-eqz v0, :cond_3

    .line 66
    .line 67
    sget-object p0, Ladth;->d:Ladth;

    .line 68
    .line 69
    goto :goto_0

    .line 70
    :cond_2
    const-string v0, "SSLv3"

    .line 71
    .line 72
    invoke-virtual {p0, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 73
    .line 74
    .line 75
    move-result v0

    .line 76
    if-eqz v0, :cond_3

    .line 77
    .line 78
    sget-object p0, Ladth;->e:Ladth;

    .line 79
    .line 80
    :goto_0
    return-object p0

    .line 81
    :cond_3
    :goto_1
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 82
    .line 83
    .line 84
    move-result-object p0

    .line 85
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 86
    .line 87
    const-string v1, "Unexpected TLS version: "

    .line 88
    .line 89
    invoke-virtual {v1, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 90
    .line 91
    .line 92
    move-result-object p0

    .line 93
    invoke-direct {v0, p0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 94
    .line 95
    .line 96
    throw v0

    .line 97
    :pswitch_data_0
    .packed-switch -0x1dfc3f27
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method

.method public static final f(Ljava/lang/String;)Ladsu;
    .locals 14

    .line 1
    const-string v0, "toLowerCase(...)"

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    :try_start_0
    sget-object v2, Ladsu;->a:Laday;

    .line 5
    .line 6
    const/4 v3, 0x0

    .line 7
    invoke-virtual {v2, p0, v3}, Laday;->b(Ljava/lang/CharSequence;I)Ladas;

    .line 8
    .line 9
    .line 10
    move-result-object v2

    .line 11
    const/16 v4, 0x22

    .line 12
    .line 13
    if-eqz v2, :cond_8

    .line 14
    .line 15
    invoke-interface {v2}, Ladas;->b()Ljava/util/List;

    .line 16
    .line 17
    .line 18
    move-result-object v5

    .line 19
    const/4 v6, 0x1

    .line 20
    invoke-interface {v5, v6}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 21
    .line 22
    .line 23
    move-result-object v5

    .line 24
    check-cast v5, Ljava/lang/String;

    .line 25
    .line 26
    sget-object v7, Ljava/util/Locale;->ROOT:Ljava/util/Locale;

    .line 27
    .line 28
    invoke-virtual {v5, v7}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;

    .line 29
    .line 30
    .line 31
    move-result-object v5

    .line 32
    invoke-static {v5, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 33
    .line 34
    .line 35
    invoke-interface {v2}, Ladas;->b()Ljava/util/List;

    .line 36
    .line 37
    .line 38
    move-result-object v7

    .line 39
    const/4 v8, 0x2

    .line 40
    invoke-interface {v7, v8}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 41
    .line 42
    .line 43
    move-result-object v7

    .line 44
    check-cast v7, Ljava/lang/String;

    .line 45
    .line 46
    sget-object v9, Ljava/util/Locale;->ROOT:Ljava/util/Locale;

    .line 47
    .line 48
    invoke-virtual {v7, v9}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;

    .line 49
    .line 50
    .line 51
    move-result-object v7

    .line 52
    invoke-static {v7, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 53
    .line 54
    .line 55
    new-instance v0, Ljava/util/ArrayList;

    .line 56
    .line 57
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 58
    .line 59
    .line 60
    invoke-interface {v2}, Ladas;->c()Laczp;

    .line 61
    .line 62
    .line 63
    move-result-object v2

    .line 64
    iget v2, v2, Laczn;->b:I

    .line 65
    .line 66
    add-int/2addr v2, v6

    .line 67
    :goto_0
    invoke-virtual {p0}, Ljava/lang/String;->length()I

    .line 68
    .line 69
    .line 70
    move-result v9

    .line 71
    if-ge v2, v9, :cond_7

    .line 72
    .line 73
    sget-object v9, Ladsu;->b:Laday;

    .line 74
    .line 75
    invoke-virtual {v9, p0, v2}, Laday;->b(Ljava/lang/CharSequence;I)Ladas;

    .line 76
    .line 77
    .line 78
    move-result-object v9
    :try_end_0
    .catch Ljava/lang/IllegalArgumentException; {:try_start_0 .. :try_end_0} :catch_0

    .line 79
    const-string v10, "substring(...)"

    .line 80
    .line 81
    if-eqz v9, :cond_6

    .line 82
    .line 83
    :try_start_1
    move-object v2, v9

    .line 84
    check-cast v2, Ladav;

    .line 85
    .line 86
    iget-object v2, v2, Ladav;->b:Ladau;

    .line 87
    .line 88
    invoke-virtual {v2, v6}, Ladau;->b(I)Ladar;

    .line 89
    .line 90
    .line 91
    move-result-object v11

    .line 92
    if-eqz v11, :cond_0

    .line 93
    .line 94
    iget-object v11, v11, Ladar;->a:Ljava/lang/String;

    .line 95
    .line 96
    goto :goto_1

    .line 97
    :cond_0
    move-object v11, v1

    .line 98
    :goto_1
    if-nez v11, :cond_1

    .line 99
    .line 100
    invoke-interface {v9}, Ladas;->c()Laczp;

    .line 101
    .line 102
    .line 103
    move-result-object v2

    .line 104
    iget v2, v2, Laczn;->b:I

    .line 105
    .line 106
    goto :goto_4

    .line 107
    :cond_1
    invoke-virtual {v2, v8}, Ladau;->b(I)Ladar;

    .line 108
    .line 109
    .line 110
    move-result-object v12

    .line 111
    if-eqz v12, :cond_2

    .line 112
    .line 113
    iget-object v12, v12, Ladar;->a:Ljava/lang/String;

    .line 114
    .line 115
    goto :goto_2

    .line 116
    :cond_2
    move-object v12, v1

    .line 117
    :goto_2
    if-nez v12, :cond_4

    .line 118
    .line 119
    const/4 v10, 0x3

    .line 120
    invoke-virtual {v2, v10}, Ladau;->b(I)Ladar;

    .line 121
    .line 122
    .line 123
    move-result-object v2

    .line 124
    if-nez v2, :cond_3

    .line 125
    .line 126
    invoke-static {}, Lacyo;->g()V

    .line 127
    .line 128
    .line 129
    :cond_3
    iget-object v12, v2, Ladar;->a:Ljava/lang/String;

    .line 130
    .line 131
    goto :goto_3

    .line 132
    :cond_4
    invoke-interface {v12}, Ljava/lang/CharSequence;->length()I

    .line 133
    .line 134
    .line 135
    move-result v2

    .line 136
    if-lez v2, :cond_5

    .line 137
    .line 138
    invoke-interface {v12, v3}, Ljava/lang/CharSequence;->charAt(I)C

    .line 139
    .line 140
    .line 141
    move-result v2

    .line 142
    const/16 v13, 0x27

    .line 143
    .line 144
    invoke-static {v2, v13, v3}, Lacyz;->g(CCZ)Z

    .line 145
    .line 146
    .line 147
    move-result v2

    .line 148
    if-eqz v2, :cond_5

    .line 149
    .line 150
    invoke-interface {v12}, Ljava/lang/CharSequence;->length()I

    .line 151
    .line 152
    .line 153
    move-result v2

    .line 154
    if-lez v2, :cond_5

    .line 155
    .line 156
    invoke-interface {v12}, Ljava/lang/CharSequence;->length()I

    .line 157
    .line 158
    .line 159
    move-result v2

    .line 160
    add-int/lit8 v2, v2, -0x1

    .line 161
    .line 162
    invoke-interface {v12, v2}, Ljava/lang/CharSequence;->charAt(I)C

    .line 163
    .line 164
    .line 165
    move-result v2

    .line 166
    invoke-static {v2, v13, v3}, Lacyz;->g(CCZ)Z

    .line 167
    .line 168
    .line 169
    move-result v2

    .line 170
    if-eqz v2, :cond_5

    .line 171
    .line 172
    invoke-virtual {v12}, Ljava/lang/String;->length()I

    .line 173
    .line 174
    .line 175
    move-result v2

    .line 176
    if-le v2, v8, :cond_5

    .line 177
    .line 178
    invoke-virtual {v12}, Ljava/lang/String;->length()I

    .line 179
    .line 180
    .line 181
    move-result v2

    .line 182
    add-int/lit8 v2, v2, -0x1

    .line 183
    .line 184
    invoke-virtual {v12, v6, v2}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 185
    .line 186
    .line 187
    move-result-object v12

    .line 188
    invoke-static {v12, v10}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 189
    .line 190
    .line 191
    :cond_5
    :goto_3
    invoke-interface {v0, v11}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 192
    .line 193
    .line 194
    invoke-interface {v0, v12}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 195
    .line 196
    .line 197
    invoke-interface {v9}, Ladas;->c()Laczp;

    .line 198
    .line 199
    .line 200
    move-result-object v2

    .line 201
    iget v2, v2, Laczn;->b:I

    .line 202
    .line 203
    :goto_4
    add-int/2addr v2, v6

    .line 204
    goto/16 :goto_0

    .line 205
    .line 206
    :cond_6
    invoke-virtual {p0, v2}, Ljava/lang/String;->substring(I)Ljava/lang/String;

    .line 207
    .line 208
    .line 209
    move-result-object v0

    .line 210
    invoke-static {v0, v10}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 211
    .line 212
    .line 213
    new-instance v2, Ljava/lang/StringBuilder;

    .line 214
    .line 215
    invoke-direct {v2}, Ljava/lang/StringBuilder;-><init>()V

    .line 216
    .line 217
    .line 218
    const-string v3, "Parameter is not formatted correctly: \""

    .line 219
    .line 220
    invoke-virtual {v2, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 221
    .line 222
    .line 223
    invoke-virtual {v2, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 224
    .line 225
    .line 226
    const-string v0, "\" for: \""

    .line 227
    .line 228
    invoke-virtual {v2, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 229
    .line 230
    .line 231
    invoke-virtual {v2, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 232
    .line 233
    .line 234
    invoke-virtual {v2, v4}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 235
    .line 236
    .line 237
    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 238
    .line 239
    .line 240
    move-result-object p0

    .line 241
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 242
    .line 243
    invoke-direct {v0, p0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 244
    .line 245
    .line 246
    throw v0

    .line 247
    :cond_7
    new-instance v2, Ladsu;

    .line 248
    .line 249
    new-array v3, v3, [Ljava/lang/String;

    .line 250
    .line 251
    invoke-interface {v0, v3}, Ljava/util/Collection;->toArray([Ljava/lang/Object;)[Ljava/lang/Object;

    .line 252
    .line 253
    .line 254
    move-result-object v0

    .line 255
    check-cast v0, [Ljava/lang/String;

    .line 256
    .line 257
    invoke-direct {v2, p0, v5, v7, v0}, Ladsu;-><init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;[Ljava/lang/String;)V

    .line 258
    .line 259
    .line 260
    move-object v1, v2

    .line 261
    goto :goto_5

    .line 262
    :cond_8
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 263
    .line 264
    const-string v2, "No subtype found for: \""

    .line 265
    .line 266
    invoke-static {v4, p0, v2}, La;->ci(BLjava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 267
    .line 268
    .line 269
    move-result-object p0

    .line 270
    invoke-direct {v0, p0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 271
    .line 272
    .line 273
    throw v0
    :try_end_1
    .catch Ljava/lang/IllegalArgumentException; {:try_start_1 .. :try_end_1} :catch_0

    .line 274
    :catch_0
    :goto_5
    return-object v1
.end method

.method public static final g(Ljava/lang/String;)I
    .locals 1

    .line 1
    if-nez p0, :cond_0

    .line 2
    .line 3
    const-string v0, "scheme"

    .line 4
    .line 5
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    const-string v0, "http"

    .line 9
    .line 10
    invoke-static {p0, v0}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 11
    .line 12
    .line 13
    move-result v0

    .line 14
    if-eqz v0, :cond_1

    .line 15
    .line 16
    const/16 p0, 0x50

    .line 17
    .line 18
    goto :goto_0

    .line 19
    :cond_1
    const-string v0, "https"

    .line 20
    .line 21
    invoke-static {p0, v0}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 22
    .line 23
    .line 24
    move-result p0

    .line 25
    if-nez p0, :cond_2

    .line 26
    .line 27
    const/4 p0, -0x1

    .line 28
    goto :goto_0

    .line 29
    :cond_2
    const/16 p0, 0x1bb

    .line 30
    .line 31
    :goto_0
    return p0
.end method

.method public static final h(Ljava/lang/String;)Ladss;
    .locals 2

    .line 1
    if-nez p0, :cond_0

    .line 2
    .line 3
    const-string v0, "<this>"

    .line 4
    .line 5
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    new-instance v0, Ladsr;

    .line 9
    .line 10
    invoke-direct {v0}, Ladsr;-><init>()V

    .line 11
    .line 12
    .line 13
    const/4 v1, 0x0

    .line 14
    invoke-virtual {v0, v1, p0}, Ladsr;->c(Ladss;Ljava/lang/String;)V

    .line 15
    .line 16
    .line 17
    invoke-virtual {v0}, Ladsr;->a()Ladss;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    return-object p0
.end method

.method public static final i(Ljava/util/List;Ljava/lang/StringBuilder;)V
    .locals 6

    .line 1
    const/4 v0, 0x0

    .line 2
    invoke-interface {p0}, Ljava/util/List;->size()I

    .line 3
    .line 4
    .line 5
    move-result v1

    .line 6
    invoke-static {v0, v1}, Lacyo;->A(II)Laczp;

    .line 7
    .line 8
    .line 9
    move-result-object v0

    .line 10
    const/4 v1, 0x2

    .line 11
    invoke-static {v0, v1}, Lacyo;->z(Laczn;I)Laczn;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    iget v1, v0, Laczn;->a:I

    .line 16
    .line 17
    iget v2, v0, Laczn;->b:I

    .line 18
    .line 19
    iget v0, v0, Laczn;->c:I

    .line 20
    .line 21
    if-lez v0, :cond_0

    .line 22
    .line 23
    if-le v1, v2, :cond_1

    .line 24
    .line 25
    :cond_0
    if-gez v0, :cond_4

    .line 26
    .line 27
    if-gt v2, v1, :cond_4

    .line 28
    .line 29
    :cond_1
    :goto_0
    invoke-interface {p0, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 30
    .line 31
    .line 32
    move-result-object v3

    .line 33
    check-cast v3, Ljava/lang/String;

    .line 34
    .line 35
    add-int/lit8 v4, v1, 0x1

    .line 36
    .line 37
    invoke-interface {p0, v4}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 38
    .line 39
    .line 40
    move-result-object v4

    .line 41
    check-cast v4, Ljava/lang/String;

    .line 42
    .line 43
    if-lez v1, :cond_2

    .line 44
    .line 45
    const/16 v5, 0x26

    .line 46
    .line 47
    invoke-virtual {p1, v5}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 48
    .line 49
    .line 50
    :cond_2
    invoke-virtual {p1, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 51
    .line 52
    .line 53
    if-eqz v4, :cond_3

    .line 54
    .line 55
    const/16 v3, 0x3d

    .line 56
    .line 57
    invoke-virtual {p1, v3}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 58
    .line 59
    .line 60
    invoke-virtual {p1, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 61
    .line 62
    .line 63
    :cond_3
    if-eq v1, v2, :cond_4

    .line 64
    .line 65
    add-int/2addr v1, v0

    .line 66
    goto :goto_0

    .line 67
    :cond_4
    return-void
.end method

.method public static final j(Lmgt;Lacvx;)Ljava/lang/Object;
    .locals 2

    .line 1
    invoke-virtual {p0}, Lmgt;->f()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_2

    .line 6
    .line 7
    invoke-virtual {p0}, Lmgt;->d()Ljava/lang/Exception;

    .line 8
    .line 9
    .line 10
    move-result-object p1

    .line 11
    if-nez p1, :cond_1

    .line 12
    .line 13
    move-object p1, p0

    .line 14
    check-cast p1, Lmgy;

    .line 15
    .line 16
    iget-boolean p1, p1, Lmgy;->c:Z

    .line 17
    .line 18
    if-nez p1, :cond_0

    .line 19
    .line 20
    invoke-virtual {p0}, Lmgt;->e()Ljava/lang/Object;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    goto :goto_0

    .line 25
    :cond_0
    new-instance p1, Ljava/util/concurrent/CancellationException;

    .line 26
    .line 27
    const-string v0, "Task "

    .line 28
    .line 29
    const-string v1, " was cancelled normally."

    .line 30
    .line 31
    invoke-static {p0, v0, v1}, La;->ce(Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 32
    .line 33
    .line 34
    move-result-object p0

    .line 35
    invoke-direct {p1, p0}, Ljava/util/concurrent/CancellationException;-><init>(Ljava/lang/String;)V

    .line 36
    .line 37
    .line 38
    throw p1

    .line 39
    :cond_1
    throw p1

    .line 40
    :cond_2
    new-instance v0, Ladbs;

    .line 41
    .line 42
    invoke-static {p1}, Lzws;->D(Lacvx;)Lacvx;

    .line 43
    .line 44
    .line 45
    move-result-object p1

    .line 46
    const/4 v1, 0x1

    .line 47
    invoke-direct {v0, p1, v1}, Ladbs;-><init>(Lacvx;I)V

    .line 48
    .line 49
    .line 50
    invoke-virtual {v0}, Ladbs;->A()V

    .line 51
    .line 52
    .line 53
    sget-object p1, Ladnv;->a:Ladnv;

    .line 54
    .line 55
    new-instance v1, Ladnw;

    .line 56
    .line 57
    invoke-direct {v1, v0}, Ladnw;-><init>(Ladbr;)V

    .line 58
    .line 59
    .line 60
    invoke-virtual {p0, p1, v1}, Lmgt;->i(Ljava/util/concurrent/Executor;Lmgm;)V

    .line 61
    .line 62
    .line 63
    invoke-virtual {v0}, Ladbs;->n()Ljava/lang/Object;

    .line 64
    .line 65
    .line 66
    move-result-object p0

    .line 67
    :goto_0
    return-object p0
.end method

.method public static synthetic k(Ljava/lang/Object;)I
    .locals 1

    .line 1
    instance-of v0, p0, Ladbr;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    const/4 p0, 0x0

    .line 6
    goto :goto_0

    .line 7
    :cond_0
    instance-of p0, p0, Ladnk;

    .line 8
    .line 9
    if-eqz p0, :cond_1

    .line 10
    .line 11
    const/4 p0, 0x1

    .line 12
    goto :goto_0

    .line 13
    :cond_1
    const/4 p0, -0x2

    .line 14
    :goto_0
    return p0
.end method

.method public static final synthetic l(Laawz;)Lzxb;
    .locals 1

    .line 1
    if-nez p0, :cond_0

    .line 2
    .line 3
    const-string v0, "builder"

    .line 4
    .line 5
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    new-instance v0, Lzxb;

    .line 9
    .line 10
    invoke-direct {v0, p0}, Lzxb;-><init>(Ljava/lang/Object;)V

    .line 11
    .line 12
    .line 13
    return-object v0
.end method

.method public static final synthetic m(Laawz;)Lzxb;
    .locals 1

    .line 1
    if-nez p0, :cond_0

    .line 2
    .line 3
    const-string v0, "builder"

    .line 4
    .line 5
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    new-instance v0, Lzxb;

    .line 9
    .line 10
    invoke-direct {v0, p0}, Lzxb;-><init>(Ljava/lang/Object;)V

    .line 11
    .line 12
    .line 13
    return-object v0
.end method
