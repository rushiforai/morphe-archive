.class public final Laejy;
.super Ljava/io/InputStream;
.source "PG"

# interfaces
.implements Lj$/io/InputStreamRetargetInterface;


# instance fields
.field private final a:Laeji;

.field private b:Ljava/io/DataInputStream;

.field private c:Laekp;

.field private d:I

.field private e:Z

.field private f:Z

.field private g:Z

.field private h:Z

.field private i:Ljava/io/IOException;

.field private final j:[B

.field private k:Laekv;

.field private l:Laekt;


# direct methods
.method public constructor <init>(Ljava/io/InputStream;ILaeji;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/io/InputStream;-><init>()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    iput v0, p0, Laejy;->d:I

    .line 6
    .line 7
    iput-boolean v0, p0, Laejy;->e:Z

    .line 8
    .line 9
    const/4 v1, 0x1

    .line 10
    iput-boolean v1, p0, Laejy;->f:Z

    .line 11
    .line 12
    iput-boolean v1, p0, Laejy;->g:Z

    .line 13
    .line 14
    iput-boolean v0, p0, Laejy;->h:Z

    .line 15
    .line 16
    const/4 v0, 0x0

    .line 17
    iput-object v0, p0, Laejy;->i:Ljava/io/IOException;

    .line 18
    .line 19
    new-array v0, v1, [B

    .line 20
    .line 21
    iput-object v0, p0, Laejy;->j:[B

    .line 22
    .line 23
    invoke-virtual {p1}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 24
    .line 25
    .line 26
    iput-object p3, p0, Laejy;->a:Laeji;

    .line 27
    .line 28
    new-instance v0, Ljava/io/DataInputStream;

    .line 29
    .line 30
    invoke-direct {v0, p1}, Ljava/io/DataInputStream;-><init>(Ljava/io/InputStream;)V

    .line 31
    .line 32
    .line 33
    iput-object v0, p0, Laejy;->b:Ljava/io/DataInputStream;

    .line 34
    .line 35
    new-instance p1, Laekv;

    .line 36
    .line 37
    invoke-direct {p1, p3}, Laekv;-><init>(Laeji;)V

    .line 38
    .line 39
    .line 40
    iput-object p1, p0, Laejy;->k:Laekv;

    .line 41
    .line 42
    new-instance p1, Laekp;

    .line 43
    .line 44
    invoke-static {p2}, Laejy;->a(I)I

    .line 45
    .line 46
    .line 47
    move-result p2

    .line 48
    invoke-direct {p1, p2, p3}, Laekp;-><init>(ILaeji;)V

    .line 49
    .line 50
    .line 51
    iput-object p1, p0, Laejy;->c:Laekp;

    .line 52
    .line 53
    return-void
.end method

.method public static a(I)I
    .locals 2

    .line 1
    const/16 v0, 0x1000

    .line 2
    .line 3
    if-lt p0, v0, :cond_0

    .line 4
    .line 5
    const v0, 0x7ffffff0

    .line 6
    .line 7
    .line 8
    if-gt p0, v0, :cond_0

    .line 9
    .line 10
    add-int/lit8 p0, p0, 0xf

    .line 11
    .line 12
    and-int/lit8 p0, p0, -0x10

    .line 13
    .line 14
    return p0

    .line 15
    :cond_0
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 16
    .line 17
    const-string v1, "Unsupported dictionary size "

    .line 18
    .line 19
    invoke-static {p0, v1}, La;->cd(ILjava/lang/String;)Ljava/lang/String;

    .line 20
    .line 21
    .line 22
    move-result-object p0

    .line 23
    invoke-direct {v0, p0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 24
    .line 25
    .line 26
    throw v0
.end method

.method private final b()V
    .locals 3

    .line 1
    iget-object v0, p0, Laejy;->c:Laekp;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object v1, p0, Laejy;->a:Laeji;

    .line 6
    .line 7
    iget-object v0, v0, Laekp;->a:[B

    .line 8
    .line 9
    invoke-virtual {v1, v0}, Laeji;->a([B)V

    .line 10
    .line 11
    .line 12
    const/4 v0, 0x0

    .line 13
    iput-object v0, p0, Laejy;->c:Laekp;

    .line 14
    .line 15
    iget-object v2, p0, Laejy;->k:Laekv;

    .line 16
    .line 17
    iget-object v2, v2, Laekv;->d:Ljava/lang/Object;

    .line 18
    .line 19
    check-cast v2, [B

    .line 20
    .line 21
    invoke-virtual {v1, v2}, Laeji;->a([B)V

    .line 22
    .line 23
    .line 24
    iput-object v0, p0, Laejy;->k:Laekv;

    .line 25
    .line 26
    :cond_0
    return-void
.end method


# virtual methods
.method public final available()I
    .locals 2

    .line 1
    iget-object v0, p0, Laejy;->b:Ljava/io/DataInputStream;

    .line 2
    .line 3
    if-eqz v0, :cond_2

    .line 4
    .line 5
    iget-object v1, p0, Laejy;->i:Ljava/io/IOException;

    .line 6
    .line 7
    if-nez v1, :cond_1

    .line 8
    .line 9
    iget-boolean v1, p0, Laejy;->e:Z

    .line 10
    .line 11
    iget p0, p0, Laejy;->d:I

    .line 12
    .line 13
    if-nez v1, :cond_0

    .line 14
    .line 15
    invoke-virtual {v0}, Ljava/io/DataInputStream;->available()I

    .line 16
    .line 17
    .line 18
    move-result v0

    .line 19
    invoke-static {p0, v0}, Ljava/lang/Math;->min(II)I

    .line 20
    .line 21
    .line 22
    move-result p0

    .line 23
    :cond_0
    return p0

    .line 24
    :cond_1
    throw v1

    .line 25
    :cond_2
    new-instance p0, Laekf;

    .line 26
    .line 27
    const-string v0, "Stream closed"

    .line 28
    .line 29
    invoke-direct {p0, v0}, Laekf;-><init>(Ljava/lang/String;)V

    .line 30
    .line 31
    .line 32
    throw p0
.end method

.method public final close()V
    .locals 2

    .line 1
    iget-object v0, p0, Laejy;->b:Ljava/io/DataInputStream;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-direct {p0}, Laejy;->b()V

    .line 6
    .line 7
    .line 8
    const/4 v0, 0x0

    .line 9
    :try_start_0
    iget-object v1, p0, Laejy;->b:Ljava/io/DataInputStream;

    .line 10
    .line 11
    invoke-virtual {v1}, Ljava/io/DataInputStream;->close()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 12
    .line 13
    .line 14
    iput-object v0, p0, Laejy;->b:Ljava/io/DataInputStream;

    .line 15
    .line 16
    goto :goto_0

    .line 17
    :catchall_0
    move-exception v1

    .line 18
    iput-object v0, p0, Laejy;->b:Ljava/io/DataInputStream;

    .line 19
    .line 20
    throw v1

    .line 21
    :cond_0
    :goto_0
    return-void
.end method

.method public final read()I
    .locals 3

    .line 910
    iget-object v0, p0, Laejy;->j:[B

    const/4 v1, 0x1

    const/4 v2, 0x0

    invoke-virtual {p0, v0, v2, v1}, Laejy;->read([BII)I

    move-result p0

    const/4 v1, -0x1

    if-eq p0, v1, :cond_0

    aget-byte p0, v0, v2

    and-int/lit16 v1, p0, 0xff

    :cond_0
    return v1
.end method

.method public final read([BII)I
    .locals 23

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    move-object/from16 v0, p1

    .line 4
    .line 5
    if-ltz p2, :cond_2d

    .line 6
    .line 7
    if-ltz p3, :cond_2d

    .line 8
    .line 9
    add-int v2, p2, p3

    .line 10
    .line 11
    if-ltz v2, :cond_2d

    .line 12
    .line 13
    array-length v3, v0

    .line 14
    if-gt v2, v3, :cond_2d

    .line 15
    .line 16
    const/4 v2, 0x0

    .line 17
    if-eqz p3, :cond_2a

    .line 18
    .line 19
    iget-object v3, v1, Laejy;->b:Ljava/io/DataInputStream;

    .line 20
    .line 21
    if-eqz v3, :cond_2c

    .line 22
    .line 23
    iget-object v3, v1, Laejy;->i:Ljava/io/IOException;

    .line 24
    .line 25
    if-nez v3, :cond_2b

    .line 26
    .line 27
    iget-boolean v3, v1, Laejy;->h:Z

    .line 28
    .line 29
    const/4 v4, -0x1

    .line 30
    if-nez v3, :cond_29

    .line 31
    .line 32
    move/from16 v3, p2

    .line 33
    .line 34
    move/from16 v5, p3

    .line 35
    .line 36
    move v6, v2

    .line 37
    :goto_0
    if-lez v5, :cond_28

    .line 38
    .line 39
    :try_start_0
    iget v7, v1, Laejy;->d:I

    .line 40
    .line 41
    const/4 v8, 0x4

    .line 42
    const/4 v9, 0x2

    .line 43
    const/4 v10, 0x1

    .line 44
    if-nez v7, :cond_b

    .line 45
    .line 46
    iget-object v7, v1, Laejy;->b:Ljava/io/DataInputStream;

    .line 47
    .line 48
    invoke-virtual {v7}, Ljava/io/DataInputStream;->readUnsignedByte()I

    .line 49
    .line 50
    .line 51
    move-result v7

    .line 52
    if-nez v7, :cond_0

    .line 53
    .line 54
    iput-boolean v10, v1, Laejy;->h:Z

    .line 55
    .line 56
    invoke-direct {v1}, Laejy;->b()V

    .line 57
    .line 58
    .line 59
    goto/16 :goto_2

    .line 60
    .line 61
    :cond_0
    const/16 v11, 0xe0

    .line 62
    .line 63
    if-ge v7, v11, :cond_1

    .line 64
    .line 65
    if-eq v7, v10, :cond_1

    .line 66
    .line 67
    iget-boolean v12, v1, Laejy;->f:Z

    .line 68
    .line 69
    if-eqz v12, :cond_2

    .line 70
    .line 71
    new-instance v0, Laejq;

    .line 72
    .line 73
    invoke-direct {v0}, Laejq;-><init>()V

    .line 74
    .line 75
    .line 76
    throw v0

    .line 77
    :cond_1
    iput-boolean v10, v1, Laejy;->g:Z

    .line 78
    .line 79
    iput-boolean v2, v1, Laejy;->f:Z

    .line 80
    .line 81
    iget-object v12, v1, Laejy;->c:Laekp;

    .line 82
    .line 83
    iput v2, v12, Laekp;->c:I

    .line 84
    .line 85
    iput v2, v12, Laekp;->d:I

    .line 86
    .line 87
    iput v2, v12, Laekp;->e:I

    .line 88
    .line 89
    iput v2, v12, Laekp;->f:I

    .line 90
    .line 91
    iget-object v13, v12, Laekp;->a:[B

    .line 92
    .line 93
    iget v12, v12, Laekp;->b:I

    .line 94
    .line 95
    add-int/2addr v12, v4

    .line 96
    aput-byte v2, v13, v12

    .line 97
    .line 98
    :cond_2
    const/16 v12, 0x80

    .line 99
    .line 100
    if-lt v7, v12, :cond_a

    .line 101
    .line 102
    iput-boolean v10, v1, Laejy;->e:Z

    .line 103
    .line 104
    and-int/lit8 v12, v7, 0x1f

    .line 105
    .line 106
    shl-int/lit8 v12, v12, 0x10

    .line 107
    .line 108
    iput v12, v1, Laejy;->d:I

    .line 109
    .line 110
    iget-object v13, v1, Laejy;->b:Ljava/io/DataInputStream;

    .line 111
    .line 112
    invoke-virtual {v13}, Ljava/io/DataInputStream;->readUnsignedShort()I

    .line 113
    .line 114
    .line 115
    move-result v13

    .line 116
    add-int/2addr v13, v10

    .line 117
    add-int/2addr v12, v13

    .line 118
    iput v12, v1, Laejy;->d:I

    .line 119
    .line 120
    iget-object v12, v1, Laejy;->b:Ljava/io/DataInputStream;

    .line 121
    .line 122
    invoke-virtual {v12}, Ljava/io/DataInputStream;->readUnsignedShort()I

    .line 123
    .line 124
    .line 125
    move-result v12

    .line 126
    add-int/lit8 v13, v12, 0x1

    .line 127
    .line 128
    const/16 v14, 0xc0

    .line 129
    .line 130
    if-lt v7, v14, :cond_5

    .line 131
    .line 132
    iput-boolean v2, v1, Laejy;->g:Z

    .line 133
    .line 134
    iget-object v7, v1, Laejy;->b:Ljava/io/DataInputStream;

    .line 135
    .line 136
    invoke-virtual {v7}, Ljava/io/DataInputStream;->readUnsignedByte()I

    .line 137
    .line 138
    .line 139
    move-result v7

    .line 140
    if-gt v7, v11, :cond_4

    .line 141
    .line 142
    div-int/lit8 v19, v7, 0x2d

    .line 143
    .line 144
    mul-int/lit8 v11, v19, 0x2d

    .line 145
    .line 146
    sub-int/2addr v7, v11

    .line 147
    div-int/lit8 v18, v7, 0x9

    .line 148
    .line 149
    mul-int/lit8 v11, v18, 0x9

    .line 150
    .line 151
    sub-int v17, v7, v11

    .line 152
    .line 153
    add-int v7, v17, v18

    .line 154
    .line 155
    if-gt v7, v8, :cond_3

    .line 156
    .line 157
    new-instance v14, Laekt;

    .line 158
    .line 159
    iget-object v15, v1, Laejy;->c:Laekp;

    .line 160
    .line 161
    iget-object v7, v1, Laejy;->k:Laekv;

    .line 162
    .line 163
    move-object/from16 v16, v7

    .line 164
    .line 165
    invoke-direct/range {v14 .. v19}, Laekt;-><init>(Laekp;Laekv;III)V

    .line 166
    .line 167
    .line 168
    iput-object v14, v1, Laejy;->l:Laekt;

    .line 169
    .line 170
    goto :goto_1

    .line 171
    :cond_3
    new-instance v0, Laejq;

    .line 172
    .line 173
    invoke-direct {v0}, Laejq;-><init>()V

    .line 174
    .line 175
    .line 176
    throw v0

    .line 177
    :cond_4
    new-instance v0, Laejq;

    .line 178
    .line 179
    invoke-direct {v0}, Laejq;-><init>()V

    .line 180
    .line 181
    .line 182
    throw v0

    .line 183
    :cond_5
    iget-boolean v11, v1, Laejy;->g:Z

    .line 184
    .line 185
    if-nez v11, :cond_9

    .line 186
    .line 187
    const/16 v11, 0xa0

    .line 188
    .line 189
    if-lt v7, v11, :cond_6

    .line 190
    .line 191
    iget-object v7, v1, Laejy;->l:Laekt;

    .line 192
    .line 193
    invoke-virtual {v7}, Laekt;->a()V

    .line 194
    .line 195
    .line 196
    :cond_6
    :goto_1
    iget-object v7, v1, Laejy;->k:Laekv;

    .line 197
    .line 198
    iget-object v11, v1, Laejy;->b:Ljava/io/DataInputStream;

    .line 199
    .line 200
    const/4 v14, 0x5

    .line 201
    if-lt v13, v14, :cond_8

    .line 202
    .line 203
    invoke-virtual {v11}, Ljava/io/DataInputStream;->readUnsignedByte()I

    .line 204
    .line 205
    .line 206
    move-result v13

    .line 207
    if-nez v13, :cond_7

    .line 208
    .line 209
    invoke-virtual {v11}, Ljava/io/DataInputStream;->readInt()I

    .line 210
    .line 211
    .line 212
    move-result v13

    .line 213
    iput v13, v7, Laekv;->b:I

    .line 214
    .line 215
    iput v4, v7, Laekv;->a:I

    .line 216
    .line 217
    add-int/lit8 v12, v12, -0x4

    .line 218
    .line 219
    iget-object v13, v7, Laekv;->d:Ljava/lang/Object;

    .line 220
    .line 221
    move-object v14, v13

    .line 222
    check-cast v14, [B

    .line 223
    .line 224
    array-length v14, v14

    .line 225
    sub-int/2addr v14, v12

    .line 226
    iput v14, v7, Laekv;->c:I

    .line 227
    .line 228
    check-cast v13, [B

    .line 229
    .line 230
    invoke-virtual {v11, v13, v14, v12}, Ljava/io/DataInputStream;->readFully([BII)V

    .line 231
    .line 232
    .line 233
    goto :goto_2

    .line 234
    :cond_7
    new-instance v0, Laejq;

    .line 235
    .line 236
    invoke-direct {v0}, Laejq;-><init>()V

    .line 237
    .line 238
    .line 239
    throw v0

    .line 240
    :cond_8
    new-instance v0, Laejq;

    .line 241
    .line 242
    invoke-direct {v0}, Laejq;-><init>()V

    .line 243
    .line 244
    .line 245
    throw v0

    .line 246
    :cond_9
    new-instance v0, Laejq;

    .line 247
    .line 248
    invoke-direct {v0}, Laejq;-><init>()V

    .line 249
    .line 250
    .line 251
    throw v0

    .line 252
    :cond_a
    if-gt v7, v9, :cond_27

    .line 253
    .line 254
    iput-boolean v2, v1, Laejy;->e:Z

    .line 255
    .line 256
    iget-object v7, v1, Laejy;->b:Ljava/io/DataInputStream;

    .line 257
    .line 258
    invoke-virtual {v7}, Ljava/io/DataInputStream;->readUnsignedShort()I

    .line 259
    .line 260
    .line 261
    move-result v7

    .line 262
    add-int/2addr v7, v10

    .line 263
    iput v7, v1, Laejy;->d:I

    .line 264
    .line 265
    :goto_2
    iget-boolean v7, v1, Laejy;->h:Z

    .line 266
    .line 267
    if-eqz v7, :cond_b

    .line 268
    .line 269
    if-nez v6, :cond_28

    .line 270
    .line 271
    move v2, v4

    .line 272
    return v2

    .line 273
    :cond_b
    iget v7, v1, Laejy;->d:I

    .line 274
    .line 275
    invoke-static {v7, v5}, Ljava/lang/Math;->min(II)I

    .line 276
    .line 277
    .line 278
    move-result v7

    .line 279
    iget-boolean v11, v1, Laejy;->e:Z

    .line 280
    .line 281
    iget-object v12, v1, Laejy;->c:Laekp;

    .line 282
    .line 283
    if-nez v11, :cond_d

    .line 284
    .line 285
    iget-object v8, v1, Laejy;->b:Ljava/io/DataInputStream;

    .line 286
    .line 287
    iget v9, v12, Laekp;->b:I

    .line 288
    .line 289
    iget v10, v12, Laekp;->d:I

    .line 290
    .line 291
    sub-int/2addr v9, v10

    .line 292
    invoke-static {v9, v7}, Ljava/lang/Math;->min(II)I

    .line 293
    .line 294
    .line 295
    move-result v7

    .line 296
    iget-object v9, v12, Laekp;->a:[B

    .line 297
    .line 298
    iget v10, v12, Laekp;->d:I

    .line 299
    .line 300
    invoke-virtual {v8, v9, v10, v7}, Ljava/io/DataInputStream;->readFully([BII)V

    .line 301
    .line 302
    .line 303
    iget v8, v12, Laekp;->d:I

    .line 304
    .line 305
    add-int/2addr v8, v7

    .line 306
    iput v8, v12, Laekp;->d:I

    .line 307
    .line 308
    iget v7, v12, Laekp;->e:I

    .line 309
    .line 310
    if-ge v7, v8, :cond_c

    .line 311
    .line 312
    iput v8, v12, Laekp;->e:I

    .line 313
    .line 314
    :cond_c
    move/from16 v16, v4

    .line 315
    .line 316
    goto/16 :goto_e

    .line 317
    .line 318
    :cond_d
    iget v11, v12, Laekp;->b:I

    .line 319
    .line 320
    iget v13, v12, Laekp;->d:I

    .line 321
    .line 322
    sub-int v14, v11, v13

    .line 323
    .line 324
    if-gt v14, v7, :cond_e

    .line 325
    .line 326
    iput v11, v12, Laekp;->f:I

    .line 327
    .line 328
    goto :goto_3

    .line 329
    :cond_e
    add-int/2addr v13, v7

    .line 330
    iput v13, v12, Laekp;->f:I

    .line 331
    .line 332
    :goto_3
    iget-object v7, v1, Laejy;->l:Laekt;

    .line 333
    .line 334
    iget-object v11, v7, Laekt;->m:Laekp;

    .line 335
    .line 336
    iget v12, v11, Laekp;->g:I

    .line 337
    .line 338
    if-lez v12, :cond_f

    .line 339
    .line 340
    iget v13, v11, Laekp;->h:I

    .line 341
    .line 342
    invoke-virtual {v11, v13, v12}, Laekp;->b(II)V

    .line 343
    .line 344
    .line 345
    :cond_f
    :goto_4
    iget v12, v11, Laekp;->d:I

    .line 346
    .line 347
    iget v13, v11, Laekp;->f:I

    .line 348
    .line 349
    if-ge v12, v13, :cond_23

    .line 350
    .line 351
    iget v13, v7, Laekt;->a:I

    .line 352
    .line 353
    and-int/2addr v12, v13

    .line 354
    iget-object v13, v7, Laekt;->n:Laekv;

    .line 355
    .line 356
    iget-object v14, v7, Laekt;->d:[[S

    .line 357
    .line 358
    iget-object v15, v7, Laekt;->c:Laeku;

    .line 359
    .line 360
    move/from16 v16, v4

    .line 361
    .line 362
    iget v4, v15, Laeku;->a:I

    .line 363
    .line 364
    aget-object v4, v14, v4

    .line 365
    .line 366
    invoke-virtual {v13, v4, v12}, Laekv;->a([SI)I

    .line 367
    .line 368
    .line 369
    move-result v4

    .line 370
    move/from16 p2, v9

    .line 371
    .line 372
    move/from16 p3, v10

    .line 373
    .line 374
    const/4 v10, 0x7

    .line 375
    if-nez v4, :cond_16

    .line 376
    .line 377
    iget-object v4, v7, Laekt;->o:Laeks;

    .line 378
    .line 379
    iget-object v12, v4, Laeks;->d:Laekt;

    .line 380
    .line 381
    iget-object v12, v12, Laekt;->m:Laekp;

    .line 382
    .line 383
    invoke-virtual {v12, v2}, Laekp;->a(I)I

    .line 384
    .line 385
    .line 386
    move-result v13

    .line 387
    iget v12, v12, Laekp;->d:I

    .line 388
    .line 389
    iget v15, v4, Laeks;->a:I

    .line 390
    .line 391
    rsub-int/lit8 v17, v15, 0x8

    .line 392
    .line 393
    shr-int v13, v13, v17

    .line 394
    .line 395
    iget v8, v4, Laeks;->b:I

    .line 396
    .line 397
    and-int/2addr v12, v8

    .line 398
    shl-int/2addr v12, v15

    .line 399
    add-int/2addr v13, v12

    .line 400
    iget-object v4, v4, Laeks;->c:[Laekr;

    .line 401
    .line 402
    aget-object v4, v4, v13

    .line 403
    .line 404
    iget-object v8, v4, Laekr;->b:Laeks;

    .line 405
    .line 406
    iget-object v8, v8, Laeks;->d:Laekt;

    .line 407
    .line 408
    iget-object v12, v8, Laekt;->c:Laeku;

    .line 409
    .line 410
    iget v13, v12, Laeku;->a:I

    .line 411
    .line 412
    const/16 v15, 0x100

    .line 413
    .line 414
    if-ge v13, v10, :cond_10

    .line 415
    .line 416
    move/from16 v10, p3

    .line 417
    .line 418
    :goto_5
    iget-object v13, v8, Laekt;->n:Laekv;

    .line 419
    .line 420
    iget-object v14, v4, Laekr;->a:[S

    .line 421
    .line 422
    invoke-virtual {v13, v14, v10}, Laekv;->a([SI)I

    .line 423
    .line 424
    .line 425
    move-result v13

    .line 426
    shl-int/lit8 v10, v10, 0x1

    .line 427
    .line 428
    or-int/2addr v10, v13

    .line 429
    if-ge v10, v15, :cond_11

    .line 430
    .line 431
    goto :goto_5

    .line 432
    :cond_10
    iget-object v10, v8, Laekt;->m:Laekp;

    .line 433
    .line 434
    iget-object v13, v8, Laekt;->b:[I

    .line 435
    .line 436
    aget v13, v13, v2

    .line 437
    .line 438
    invoke-virtual {v10, v13}, Laekp;->a(I)I

    .line 439
    .line 440
    .line 441
    move-result v10

    .line 442
    move/from16 v14, p3

    .line 443
    .line 444
    move v13, v15

    .line 445
    :goto_6
    iget-object v2, v8, Laekt;->n:Laekv;

    .line 446
    .line 447
    iget-object v9, v4, Laekr;->a:[S

    .line 448
    .line 449
    shl-int/lit8 v10, v10, 0x1

    .line 450
    .line 451
    and-int v15, v10, v13

    .line 452
    .line 453
    add-int v21, v13, v15

    .line 454
    .line 455
    move-object/from16 v22, v4

    .line 456
    .line 457
    add-int v4, v21, v14

    .line 458
    .line 459
    invoke-virtual {v2, v9, v4}, Laekv;->a([SI)I

    .line 460
    .line 461
    .line 462
    move-result v2

    .line 463
    shl-int/lit8 v14, v14, 0x1

    .line 464
    .line 465
    or-int/2addr v14, v2

    .line 466
    neg-int v2, v2

    .line 467
    not-int v4, v15

    .line 468
    xor-int/2addr v2, v4

    .line 469
    and-int/2addr v13, v2

    .line 470
    const/16 v2, 0x100

    .line 471
    .line 472
    if-lt v14, v2, :cond_15

    .line 473
    .line 474
    move v10, v14

    .line 475
    :cond_11
    iget-object v2, v8, Laekt;->m:Laekp;

    .line 476
    .line 477
    int-to-byte v4, v10

    .line 478
    iget-object v8, v2, Laekp;->a:[B

    .line 479
    .line 480
    iget v9, v2, Laekp;->d:I

    .line 481
    .line 482
    add-int/lit8 v10, v9, 0x1

    .line 483
    .line 484
    iput v10, v2, Laekp;->d:I

    .line 485
    .line 486
    aput-byte v4, v8, v9

    .line 487
    .line 488
    iget v4, v2, Laekp;->e:I

    .line 489
    .line 490
    if-ge v4, v10, :cond_12

    .line 491
    .line 492
    iput v10, v2, Laekp;->e:I

    .line 493
    .line 494
    :cond_12
    iget v2, v12, Laeku;->a:I

    .line 495
    .line 496
    const/4 v4, 0x3

    .line 497
    if-gt v2, v4, :cond_13

    .line 498
    .line 499
    const/4 v4, 0x0

    .line 500
    iput v4, v12, Laeku;->a:I

    .line 501
    .line 502
    goto/16 :goto_d

    .line 503
    .line 504
    :cond_13
    const/16 v4, 0x9

    .line 505
    .line 506
    if-gt v2, v4, :cond_14

    .line 507
    .line 508
    add-int/lit8 v2, v2, -0x3

    .line 509
    .line 510
    iput v2, v12, Laeku;->a:I

    .line 511
    .line 512
    goto/16 :goto_d

    .line 513
    .line 514
    :cond_14
    add-int/lit8 v2, v2, -0x6

    .line 515
    .line 516
    iput v2, v12, Laeku;->a:I

    .line 517
    .line 518
    goto/16 :goto_d

    .line 519
    .line 520
    :cond_15
    move-object/from16 v4, v22

    .line 521
    .line 522
    goto :goto_6

    .line 523
    :cond_16
    const/16 v4, 0x9

    .line 524
    .line 525
    iget-object v2, v7, Laekt;->e:[S

    .line 526
    .line 527
    iget v8, v15, Laeku;->a:I

    .line 528
    .line 529
    invoke-virtual {v13, v2, v8}, Laekv;->a([SI)I

    .line 530
    .line 531
    .line 532
    move-result v2

    .line 533
    if-nez v2, :cond_1c

    .line 534
    .line 535
    iget v2, v15, Laeku;->a:I

    .line 536
    .line 537
    if-lt v2, v10, :cond_17

    .line 538
    .line 539
    const/16 v10, 0xa

    .line 540
    .line 541
    :cond_17
    iput v10, v15, Laeku;->a:I

    .line 542
    .line 543
    iget-object v2, v7, Laekt;->b:[I

    .line 544
    .line 545
    aget v4, v2, p2

    .line 546
    .line 547
    const/16 v20, 0x3

    .line 548
    .line 549
    aput v4, v2, v20

    .line 550
    .line 551
    aget v4, v2, p3

    .line 552
    .line 553
    aput v4, v2, p2

    .line 554
    .line 555
    const/16 v19, 0x0

    .line 556
    .line 557
    aget v4, v2, v19

    .line 558
    .line 559
    aput v4, v2, p3

    .line 560
    .line 561
    iget-object v4, v7, Laekt;->p:Laekq;

    .line 562
    .line 563
    invoke-virtual {v4, v12}, Laekq;->b(I)I

    .line 564
    .line 565
    .line 566
    move-result v4

    .line 567
    iget-object v8, v7, Laekt;->j:[[S

    .line 568
    .line 569
    const/4 v9, 0x6

    .line 570
    if-ge v4, v9, :cond_18

    .line 571
    .line 572
    add-int/lit8 v9, v4, -0x2

    .line 573
    .line 574
    goto :goto_7

    .line 575
    :cond_18
    const/4 v9, 0x3

    .line 576
    :goto_7
    aget-object v8, v8, v9

    .line 577
    .line 578
    invoke-virtual {v13, v8}, Laekv;->b([S)I

    .line 579
    .line 580
    .line 581
    move-result v8

    .line 582
    const/4 v9, 0x4

    .line 583
    if-ge v8, v9, :cond_19

    .line 584
    .line 585
    const/16 v19, 0x0

    .line 586
    .line 587
    aput v8, v2, v19

    .line 588
    .line 589
    goto/16 :goto_c

    .line 590
    .line 591
    :cond_19
    shr-int/lit8 v10, v8, 0x1

    .line 592
    .line 593
    add-int/lit8 v12, v10, -0x1

    .line 594
    .line 595
    and-int/lit8 v14, v8, 0x1

    .line 596
    .line 597
    or-int/lit8 v14, v14, 0x2

    .line 598
    .line 599
    shl-int/2addr v14, v12

    .line 600
    const/16 v19, 0x0

    .line 601
    .line 602
    aput v14, v2, v19

    .line 603
    .line 604
    const/16 v12, 0xe

    .line 605
    .line 606
    if-ge v8, v12, :cond_1a

    .line 607
    .line 608
    iget-object v10, v7, Laekt;->k:[[S

    .line 609
    .line 610
    add-int/lit8 v8, v8, -0x4

    .line 611
    .line 612
    aget-object v8, v10, v8

    .line 613
    .line 614
    invoke-virtual {v13, v8}, Laekv;->c([S)I

    .line 615
    .line 616
    .line 617
    move-result v8

    .line 618
    or-int/2addr v14, v8

    .line 619
    const/16 v19, 0x0

    .line 620
    .line 621
    aput v14, v2, v19

    .line 622
    .line 623
    goto/16 :goto_c

    .line 624
    .line 625
    :cond_1a
    add-int/lit8 v10, v10, -0x5

    .line 626
    .line 627
    const/4 v8, 0x0

    .line 628
    :goto_8
    invoke-virtual {v13}, Laekv;->d()V

    .line 629
    .line 630
    .line 631
    iget v12, v13, Laekv;->a:I

    .line 632
    .line 633
    ushr-int/lit8 v12, v12, 0x1

    .line 634
    .line 635
    iput v12, v13, Laekv;->a:I

    .line 636
    .line 637
    iget v15, v13, Laekv;->b:I

    .line 638
    .line 639
    sub-int v17, v15, v12

    .line 640
    .line 641
    ushr-int/lit8 v17, v17, 0x1f

    .line 642
    .line 643
    add-int/lit8 v18, v17, -0x1

    .line 644
    .line 645
    and-int v12, v12, v18

    .line 646
    .line 647
    sub-int/2addr v15, v12

    .line 648
    iput v15, v13, Laekv;->b:I

    .line 649
    .line 650
    shl-int/lit8 v8, v8, 0x1

    .line 651
    .line 652
    rsub-int/lit8 v12, v17, 0x1

    .line 653
    .line 654
    add-int/lit8 v10, v10, -0x1

    .line 655
    .line 656
    or-int/2addr v8, v12

    .line 657
    if-nez v10, :cond_1b

    .line 658
    .line 659
    shl-int/lit8 v8, v8, 0x4

    .line 660
    .line 661
    or-int/2addr v14, v8

    .line 662
    const/16 v19, 0x0

    .line 663
    .line 664
    aput v14, v2, v19

    .line 665
    .line 666
    iget-object v8, v7, Laekt;->l:[S

    .line 667
    .line 668
    invoke-virtual {v13, v8}, Laekv;->c([S)I

    .line 669
    .line 670
    .line 671
    move-result v8

    .line 672
    or-int/2addr v14, v8

    .line 673
    aput v14, v2, v19

    .line 674
    .line 675
    goto/16 :goto_c

    .line 676
    .line 677
    :cond_1b
    goto :goto_8

    .line 678
    :cond_1c
    iget-object v2, v7, Laekt;->f:[S

    .line 679
    .line 680
    iget v8, v15, Laeku;->a:I

    .line 681
    .line 682
    invoke-virtual {v13, v2, v8}, Laekv;->a([SI)I

    .line 683
    .line 684
    .line 685
    move-result v2

    .line 686
    const/16 v8, 0xb

    .line 687
    .line 688
    if-nez v2, :cond_1e

    .line 689
    .line 690
    iget-object v2, v7, Laekt;->i:[[S

    .line 691
    .line 692
    iget v14, v15, Laeku;->a:I

    .line 693
    .line 694
    aget-object v2, v2, v14

    .line 695
    .line 696
    invoke-virtual {v13, v2, v12}, Laekv;->a([SI)I

    .line 697
    .line 698
    .line 699
    move-result v2

    .line 700
    if-nez v2, :cond_21

    .line 701
    .line 702
    iget v2, v15, Laeku;->a:I

    .line 703
    .line 704
    if-ge v2, v10, :cond_1d

    .line 705
    .line 706
    move v14, v4

    .line 707
    goto :goto_9

    .line 708
    :cond_1d
    move v14, v8

    .line 709
    :goto_9
    iput v14, v15, Laeku;->a:I

    .line 710
    .line 711
    move/from16 v4, p3

    .line 712
    .line 713
    goto :goto_c

    .line 714
    :cond_1e
    iget-object v2, v7, Laekt;->g:[S

    .line 715
    .line 716
    iget v4, v15, Laeku;->a:I

    .line 717
    .line 718
    invoke-virtual {v13, v2, v4}, Laekv;->a([SI)I

    .line 719
    .line 720
    .line 721
    move-result v2

    .line 722
    if-nez v2, :cond_1f

    .line 723
    .line 724
    iget-object v2, v7, Laekt;->b:[I

    .line 725
    .line 726
    aget v2, v2, p3

    .line 727
    .line 728
    goto :goto_b

    .line 729
    :cond_1f
    iget-object v2, v7, Laekt;->h:[S

    .line 730
    .line 731
    iget v4, v15, Laeku;->a:I

    .line 732
    .line 733
    invoke-virtual {v13, v2, v4}, Laekv;->a([SI)I

    .line 734
    .line 735
    .line 736
    move-result v2

    .line 737
    if-nez v2, :cond_20

    .line 738
    .line 739
    iget-object v2, v7, Laekt;->b:[I

    .line 740
    .line 741
    aget v2, v2, p2

    .line 742
    .line 743
    goto :goto_a

    .line 744
    :cond_20
    iget-object v2, v7, Laekt;->b:[I

    .line 745
    .line 746
    const/16 v20, 0x3

    .line 747
    .line 748
    aget v4, v2, v20

    .line 749
    .line 750
    aget v13, v2, p2

    .line 751
    .line 752
    aput v13, v2, v20

    .line 753
    .line 754
    move v2, v4

    .line 755
    :goto_a
    iget-object v4, v7, Laekt;->b:[I

    .line 756
    .line 757
    aget v13, v4, p3

    .line 758
    .line 759
    aput v13, v4, p2

    .line 760
    .line 761
    :goto_b
    iget-object v4, v7, Laekt;->b:[I

    .line 762
    .line 763
    const/16 v19, 0x0

    .line 764
    .line 765
    aget v13, v4, v19

    .line 766
    .line 767
    aput v13, v4, p3

    .line 768
    .line 769
    aput v2, v4, v19

    .line 770
    .line 771
    :cond_21
    iget v2, v15, Laeku;->a:I

    .line 772
    .line 773
    if-ge v2, v10, :cond_22

    .line 774
    .line 775
    const/16 v8, 0x8

    .line 776
    .line 777
    :cond_22
    iput v8, v15, Laeku;->a:I

    .line 778
    .line 779
    iget-object v2, v7, Laekt;->q:Laekq;

    .line 780
    .line 781
    invoke-virtual {v2, v12}, Laekq;->b(I)I

    .line 782
    .line 783
    .line 784
    move-result v4

    .line 785
    :goto_c
    iget-object v2, v7, Laekt;->b:[I

    .line 786
    .line 787
    const/16 v19, 0x0

    .line 788
    .line 789
    aget v2, v2, v19

    .line 790
    .line 791
    invoke-virtual {v11, v2, v4}, Laekp;->b(II)V

    .line 792
    .line 793
    .line 794
    :goto_d
    move/from16 v10, p3

    .line 795
    .line 796
    move/from16 v4, v16

    .line 797
    .line 798
    const/4 v2, 0x0

    .line 799
    move/from16 v9, p2

    .line 800
    .line 801
    goto/16 :goto_4

    .line 802
    .line 803
    :cond_23
    move/from16 v16, v4

    .line 804
    .line 805
    iget-object v2, v7, Laekt;->n:Laekv;

    .line 806
    .line 807
    invoke-virtual {v2}, Laekv;->d()V

    .line 808
    .line 809
    .line 810
    :goto_e
    iget-object v2, v1, Laejy;->c:Laekp;

    .line 811
    .line 812
    iget v4, v2, Laekp;->d:I

    .line 813
    .line 814
    iget v7, v2, Laekp;->c:I

    .line 815
    .line 816
    sub-int v8, v4, v7

    .line 817
    .line 818
    iget v9, v2, Laekp;->b:I

    .line 819
    .line 820
    if-ne v4, v9, :cond_24

    .line 821
    .line 822
    const/4 v4, 0x0

    .line 823
    iput v4, v2, Laekp;->d:I

    .line 824
    .line 825
    goto :goto_f

    .line 826
    :cond_24
    const/4 v4, 0x0

    .line 827
    :goto_f
    iget-object v9, v2, Laekp;->a:[B

    .line 828
    .line 829
    invoke-static {v9, v7, v0, v3, v8}, Ljava/lang/System;->arraycopy(Ljava/lang/Object;ILjava/lang/Object;II)V

    .line 830
    .line 831
    .line 832
    iget v7, v2, Laekp;->d:I

    .line 833
    .line 834
    iput v7, v2, Laekp;->c:I

    .line 835
    .line 836
    add-int/2addr v3, v8

    .line 837
    sub-int/2addr v5, v8

    .line 838
    add-int/2addr v6, v8

    .line 839
    iget v2, v1, Laejy;->d:I

    .line 840
    .line 841
    sub-int/2addr v2, v8

    .line 842
    iput v2, v1, Laejy;->d:I

    .line 843
    .line 844
    if-nez v2, :cond_26

    .line 845
    .line 846
    iget-object v2, v1, Laejy;->k:Laekv;

    .line 847
    .line 848
    iget v7, v2, Laekv;->c:I

    .line 849
    .line 850
    iget-object v8, v2, Laekv;->d:Ljava/lang/Object;

    .line 851
    .line 852
    check-cast v8, [B

    .line 853
    .line 854
    array-length v8, v8

    .line 855
    if-ne v7, v8, :cond_25

    .line 856
    .line 857
    iget v2, v2, Laekv;->b:I

    .line 858
    .line 859
    if-nez v2, :cond_25

    .line 860
    .line 861
    iget-object v2, v1, Laejy;->c:Laekp;

    .line 862
    .line 863
    iget v2, v2, Laekp;->g:I

    .line 864
    .line 865
    if-lez v2, :cond_26

    .line 866
    .line 867
    :cond_25
    new-instance v0, Laejq;

    .line 868
    .line 869
    invoke-direct {v0}, Laejq;-><init>()V

    .line 870
    .line 871
    .line 872
    throw v0

    .line 873
    :cond_26
    move v2, v4

    .line 874
    move/from16 v4, v16

    .line 875
    .line 876
    goto/16 :goto_0

    .line 877
    .line 878
    :cond_27
    new-instance v0, Laejq;

    .line 879
    .line 880
    invoke-direct {v0}, Laejq;-><init>()V

    .line 881
    .line 882
    .line 883
    throw v0
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_0

    .line 884
    :catch_0
    move-exception v0

    .line 885
    iput-object v0, v1, Laejy;->i:Ljava/io/IOException;

    .line 886
    .line 887
    throw v0

    .line 888
    :cond_28
    move v2, v6

    .line 889
    goto :goto_10

    .line 890
    :cond_29
    move/from16 v16, v4

    .line 891
    .line 892
    move/from16 v2, v16

    .line 893
    .line 894
    :cond_2a
    :goto_10
    return v2

    .line 895
    :cond_2b
    throw v3

    .line 896
    :cond_2c
    new-instance v0, Laekf;

    .line 897
    .line 898
    const-string v1, "Stream closed"

    .line 899
    .line 900
    invoke-direct {v0, v1}, Laekf;-><init>(Ljava/lang/String;)V

    .line 901
    .line 902
    .line 903
    throw v0

    .line 904
    :cond_2d
    new-instance v0, Ljava/lang/IndexOutOfBoundsException;

    .line 905
    .line 906
    invoke-direct {v0}, Ljava/lang/IndexOutOfBoundsException;-><init>()V

    .line 907
    .line 908
    .line 909
    throw v0
.end method

.method public final synthetic transferTo(Ljava/io/OutputStream;)J
    .locals 0

    .line 1
    invoke-static {p0, p1}, Lj$/io/DesugarInputStream;->transferTo(Ljava/io/InputStream;Ljava/io/OutputStream;)J

    .line 2
    .line 3
    .line 4
    move-result-wide p0

    .line 5
    return-wide p0
.end method
