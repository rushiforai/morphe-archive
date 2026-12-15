.class public final Laekb;
.super Ljava/io/InputStream;
.source "PG"

# interfaces
.implements Lj$/io/InputStreamRetargetInterface;


# instance fields
.field private a:Ljava/io/InputStream;

.field private final b:Laeji;

.field private final c:I

.field private final d:Laekm;

.field private final e:Laekj;

.field private final f:Z

.field private g:Laejo;

.field private h:Z

.field private i:Ljava/io/IOException;

.field private final j:[B

.field private final k:Laeko;


# direct methods
.method public constructor <init>(Ljava/io/InputStream;IZ[BLaeji;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/io/InputStream;-><init>()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    iput-object v0, p0, Laekb;->g:Laejo;

    .line 6
    .line 7
    new-instance v1, Laeko;

    .line 8
    .line 9
    invoke-direct {v1}, Laeko;-><init>()V

    .line 10
    .line 11
    .line 12
    iput-object v1, p0, Laekb;->k:Laeko;

    .line 13
    .line 14
    const/4 v1, 0x0

    .line 15
    iput-boolean v1, p0, Laekb;->h:Z

    .line 16
    .line 17
    iput-object v0, p0, Laekb;->i:Ljava/io/IOException;

    .line 18
    .line 19
    const/4 v0, 0x1

    .line 20
    new-array v0, v0, [B

    .line 21
    .line 22
    iput-object v0, p0, Laekb;->j:[B

    .line 23
    .line 24
    iput-object p5, p0, Laekb;->b:Laeji;

    .line 25
    .line 26
    iput-object p1, p0, Laekb;->a:Ljava/io/InputStream;

    .line 27
    .line 28
    iput p2, p0, Laekb;->c:I

    .line 29
    .line 30
    iput-boolean p3, p0, Laekb;->f:Z

    .line 31
    .line 32
    :goto_0
    sget-object p1, Laekd;->a:[B

    .line 33
    .line 34
    const/4 p1, 0x6

    .line 35
    if-ge v1, p1, :cond_1

    .line 36
    .line 37
    aget-byte p1, p4, v1

    .line 38
    .line 39
    sget-object p2, Laekd;->a:[B

    .line 40
    .line 41
    aget-byte p2, p2, v1

    .line 42
    .line 43
    if-ne p1, p2, :cond_0

    .line 44
    .line 45
    add-int/lit8 v1, v1, 0x1

    .line 46
    .line 47
    goto :goto_0

    .line 48
    :cond_0
    new-instance p0, Laeke;

    .line 49
    .line 50
    invoke-direct {p0}, Laeke;-><init>()V

    .line 51
    .line 52
    .line 53
    throw p0

    .line 54
    :cond_1
    const/4 p2, 0x2

    .line 55
    const/16 p3, 0x8

    .line 56
    .line 57
    invoke-static {p4, p1, p2, p3}, Laajy;->e([BIII)Z

    .line 58
    .line 59
    .line 60
    move-result p2

    .line 61
    if-eqz p2, :cond_2

    .line 62
    .line 63
    :try_start_0
    invoke-static {p4, p1}, Laajy;->d([BI)Laekm;

    .line 64
    .line 65
    .line 66
    move-result-object p1
    :try_end_0
    .catch Laekc; {:try_start_0 .. :try_end_0} :catch_0

    .line 67
    iput-object p1, p0, Laekb;->d:Laekm;

    .line 68
    .line 69
    iget p1, p1, Laekm;->a:I

    .line 70
    .line 71
    invoke-static {p1}, Laekj;->c(I)Laekj;

    .line 72
    .line 73
    .line 74
    move-result-object p1

    .line 75
    iput-object p1, p0, Laekb;->e:Laekj;

    .line 76
    .line 77
    return-void

    .line 78
    :catch_0
    new-instance p0, Laekc;

    .line 79
    .line 80
    const-string p1, "Unsupported options in XZ Stream Header"

    .line 81
    .line 82
    invoke-direct {p0, p1}, Laekc;-><init>(Ljava/lang/String;)V

    .line 83
    .line 84
    .line 85
    throw p0

    .line 86
    :cond_2
    new-instance p0, Laejq;

    .line 87
    .line 88
    const-string p1, "XZ Stream Header is corrupt"

    .line 89
    .line 90
    invoke-direct {p0, p1}, Laejq;-><init>(Ljava/lang/String;)V

    .line 91
    .line 92
    .line 93
    throw p0
.end method


# virtual methods
.method public final a(Z)V
    .locals 2

    .line 1
    iget-object v0, p0, Laekb;->a:Ljava/io/InputStream;

    .line 2
    .line 3
    if-eqz v0, :cond_2

    .line 4
    .line 5
    iget-object v0, p0, Laekb;->g:Laejo;

    .line 6
    .line 7
    const/4 v1, 0x0

    .line 8
    if-eqz v0, :cond_0

    .line 9
    .line 10
    invoke-virtual {v0}, Laejo;->close()V

    .line 11
    .line 12
    .line 13
    iput-object v1, p0, Laekb;->g:Laejo;

    .line 14
    .line 15
    :cond_0
    if-eqz p1, :cond_1

    .line 16
    .line 17
    :try_start_0
    iget-object p1, p0, Laekb;->a:Ljava/io/InputStream;

    .line 18
    .line 19
    invoke-virtual {p1}, Ljava/io/InputStream;->close()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 20
    .line 21
    .line 22
    goto :goto_0

    .line 23
    :catchall_0
    move-exception p1

    .line 24
    iput-object v1, p0, Laekb;->a:Ljava/io/InputStream;

    .line 25
    .line 26
    throw p1

    .line 27
    :cond_1
    :goto_0
    iput-object v1, p0, Laekb;->a:Ljava/io/InputStream;

    .line 28
    .line 29
    :cond_2
    return-void
.end method

.method public final available()I
    .locals 1

    .line 1
    iget-object v0, p0, Laekb;->a:Ljava/io/InputStream;

    .line 2
    .line 3
    if-eqz v0, :cond_2

    .line 4
    .line 5
    iget-object v0, p0, Laekb;->i:Ljava/io/IOException;

    .line 6
    .line 7
    if-nez v0, :cond_1

    .line 8
    .line 9
    iget-object p0, p0, Laekb;->g:Laejo;

    .line 10
    .line 11
    if-nez p0, :cond_0

    .line 12
    .line 13
    const/4 p0, 0x0

    .line 14
    goto :goto_0

    .line 15
    :cond_0
    invoke-virtual {p0}, Laejo;->available()I

    .line 16
    .line 17
    .line 18
    move-result p0

    .line 19
    :goto_0
    return p0

    .line 20
    :cond_1
    throw v0

    .line 21
    :cond_2
    new-instance p0, Laekf;

    .line 22
    .line 23
    const-string v0, "Stream closed"

    .line 24
    .line 25
    invoke-direct {p0, v0}, Laekf;-><init>(Ljava/lang/String;)V

    .line 26
    .line 27
    .line 28
    throw p0
.end method

.method public final close()V
    .locals 1

    .line 1
    const/4 v0, 0x1

    .line 2
    invoke-virtual {p0, v0}, Laekb;->a(Z)V

    .line 3
    .line 4
    .line 5
    return-void
.end method

.method public final read()I
    .locals 3

    .line 497
    iget-object v0, p0, Laekb;->j:[B

    const/4 v1, 0x1

    const/4 v2, 0x0

    invoke-virtual {p0, v0, v2, v1}, Laekb;->read([BII)I

    move-result p0

    const/4 v1, -0x1

    if-eq p0, v1, :cond_0

    aget-byte p0, v0, v2

    and-int/lit16 v1, p0, 0xff

    :cond_0
    return v1
.end method

.method public final read([BII)I
    .locals 18

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    move-object/from16 v0, p1

    .line 4
    .line 5
    if-ltz p2, :cond_14

    .line 6
    .line 7
    if-ltz p3, :cond_14

    .line 8
    .line 9
    add-int v2, p2, p3

    .line 10
    .line 11
    if-ltz v2, :cond_14

    .line 12
    .line 13
    array-length v3, v0

    .line 14
    if-gt v2, v3, :cond_14

    .line 15
    .line 16
    const/4 v2, 0x0

    .line 17
    if-eqz p3, :cond_11

    .line 18
    .line 19
    iget-object v3, v1, Laekb;->a:Ljava/io/InputStream;

    .line 20
    .line 21
    if-eqz v3, :cond_13

    .line 22
    .line 23
    iget-object v3, v1, Laekb;->i:Ljava/io/IOException;

    .line 24
    .line 25
    if-nez v3, :cond_12

    .line 26
    .line 27
    iget-boolean v3, v1, Laekb;->h:Z

    .line 28
    .line 29
    if-nez v3, :cond_10

    .line 30
    .line 31
    move/from16 v3, p2

    .line 32
    .line 33
    move/from16 v5, p3

    .line 34
    .line 35
    move v6, v2

    .line 36
    :goto_0
    if-lez v5, :cond_f

    .line 37
    .line 38
    :try_start_0
    iget-object v7, v1, Laekb;->g:Laejo;
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_3

    .line 39
    .line 40
    if-nez v7, :cond_c

    .line 41
    .line 42
    :try_start_1
    new-instance v7, Laejo;

    .line 43
    .line 44
    iget-object v8, v1, Laekb;->a:Ljava/io/InputStream;

    .line 45
    .line 46
    iget-object v9, v1, Laekb;->e:Laekj;

    .line 47
    .line 48
    iget-boolean v10, v1, Laekb;->f:Z

    .line 49
    .line 50
    iget v11, v1, Laekb;->c:I

    .line 51
    .line 52
    iget-object v12, v1, Laekb;->b:Laeji;

    .line 53
    .line 54
    invoke-direct/range {v7 .. v12}, Laejo;-><init>(Ljava/io/InputStream;Laekj;ZILaeji;)V

    .line 55
    .line 56
    .line 57
    iput-object v7, v1, Laekb;->g:Laejo;
    :try_end_1
    .catch Laejw; {:try_start_1 .. :try_end_1} :catch_0
    .catch Ljava/io/IOException; {:try_start_1 .. :try_end_1} :catch_3

    .line 58
    .line 59
    goto/16 :goto_5

    .line 60
    .line 61
    :catch_0
    :try_start_2
    iget-object v0, v1, Laekb;->k:Laeko;

    .line 62
    .line 63
    iget-object v3, v1, Laekb;->a:Ljava/io/InputStream;

    .line 64
    .line 65
    new-instance v5, Ljava/util/zip/CRC32;

    .line 66
    .line 67
    invoke-direct {v5}, Ljava/util/zip/CRC32;-><init>()V

    .line 68
    .line 69
    .line 70
    invoke-virtual {v5, v2}, Ljava/util/zip/CRC32;->update(I)V

    .line 71
    .line 72
    .line 73
    new-instance v7, Ljava/util/zip/CheckedInputStream;

    .line 74
    .line 75
    invoke-direct {v7, v3, v5}, Ljava/util/zip/CheckedInputStream;-><init>(Ljava/io/InputStream;Ljava/util/zip/Checksum;)V

    .line 76
    .line 77
    .line 78
    invoke-static {v7}, Laajy;->c(Ljava/io/InputStream;)J

    .line 79
    .line 80
    .line 81
    move-result-wide v8

    .line 82
    iget-wide v10, v0, Laeko;->e:J

    .line 83
    .line 84
    cmp-long v3, v8, v10

    .line 85
    .line 86
    if-nez v3, :cond_b

    .line 87
    .line 88
    new-instance v3, Laeko;

    .line 89
    .line 90
    invoke-direct {v3}, Laeko;-><init>()V

    .line 91
    .line 92
    .line 93
    const-wide/16 v8, 0x0

    .line 94
    .line 95
    move-wide v10, v8

    .line 96
    :goto_1
    iget-wide v12, v0, Laeko;->e:J
    :try_end_2
    .catch Ljava/io/IOException; {:try_start_2 .. :try_end_2} :catch_3

    .line 97
    .line 98
    cmp-long v12, v10, v12

    .line 99
    .line 100
    const-string v15, "XZ Index is corrupt"

    .line 101
    .line 102
    if-gez v12, :cond_1

    .line 103
    .line 104
    const-wide/16 p1, 0x1

    .line 105
    .line 106
    :try_start_3
    invoke-static {v7}, Laajy;->c(Ljava/io/InputStream;)J

    .line 107
    .line 108
    .line 109
    move-result-wide v13

    .line 110
    move-object/from16 p3, v5

    .line 111
    .line 112
    invoke-static {v7}, Laajy;->c(Ljava/io/InputStream;)J

    .line 113
    .line 114
    .line 115
    move-result-wide v4
    :try_end_3
    .catch Ljava/io/IOException; {:try_start_3 .. :try_end_3} :catch_3

    .line 116
    :try_start_4
    invoke-virtual {v3, v13, v14, v4, v5}, Laeko;->b(JJ)V
    :try_end_4
    .catch Laekf; {:try_start_4 .. :try_end_4} :catch_1
    .catch Ljava/io/IOException; {:try_start_4 .. :try_end_4} :catch_3

    .line 117
    .line 118
    .line 119
    :try_start_5
    iget-wide v4, v3, Laeko;->b:J

    .line 120
    .line 121
    iget-wide v13, v0, Laeko;->b:J

    .line 122
    .line 123
    cmp-long v4, v4, v13

    .line 124
    .line 125
    if-gtz v4, :cond_0

    .line 126
    .line 127
    iget-wide v4, v3, Laeko;->c:J

    .line 128
    .line 129
    iget-wide v13, v0, Laeko;->c:J

    .line 130
    .line 131
    cmp-long v4, v4, v13

    .line 132
    .line 133
    if-gtz v4, :cond_0

    .line 134
    .line 135
    iget-wide v4, v3, Laeko;->d:J

    .line 136
    .line 137
    iget-wide v13, v0, Laeko;->d:J

    .line 138
    .line 139
    cmp-long v4, v4, v13

    .line 140
    .line 141
    if-gtz v4, :cond_0

    .line 142
    .line 143
    add-long v10, v10, p1

    .line 144
    .line 145
    move-object/from16 v5, p3

    .line 146
    .line 147
    goto :goto_1

    .line 148
    :cond_0
    new-instance v0, Laejq;

    .line 149
    .line 150
    invoke-direct {v0, v15}, Laejq;-><init>(Ljava/lang/String;)V

    .line 151
    .line 152
    .line 153
    throw v0

    .line 154
    :catch_1
    new-instance v0, Laejq;

    .line 155
    .line 156
    invoke-direct {v0, v15}, Laejq;-><init>(Ljava/lang/String;)V

    .line 157
    .line 158
    .line 159
    throw v0

    .line 160
    :cond_1
    move-object/from16 p3, v5

    .line 161
    .line 162
    const-wide/16 p1, 0x1

    .line 163
    .line 164
    iget-wide v4, v3, Laeko;->b:J

    .line 165
    .line 166
    iget-wide v10, v0, Laeko;->b:J

    .line 167
    .line 168
    cmp-long v4, v4, v10

    .line 169
    .line 170
    if-nez v4, :cond_a

    .line 171
    .line 172
    iget-wide v4, v3, Laeko;->c:J

    .line 173
    .line 174
    iget-wide v10, v0, Laeko;->c:J

    .line 175
    .line 176
    cmp-long v4, v4, v10

    .line 177
    .line 178
    if-nez v4, :cond_a

    .line 179
    .line 180
    iget-wide v4, v3, Laeko;->d:J

    .line 181
    .line 182
    iget-wide v10, v0, Laeko;->d:J

    .line 183
    .line 184
    cmp-long v4, v4, v10

    .line 185
    .line 186
    if-nez v4, :cond_a

    .line 187
    .line 188
    iget-object v3, v3, Laeko;->f:Laekj;

    .line 189
    .line 190
    invoke-virtual {v3}, Laekj;->b()[B

    .line 191
    .line 192
    .line 193
    move-result-object v3

    .line 194
    iget-object v4, v0, Laeko;->f:Laekj;

    .line 195
    .line 196
    invoke-virtual {v4}, Laekj;->b()[B

    .line 197
    .line 198
    .line 199
    move-result-object v4

    .line 200
    invoke-static {v3, v4}, Ljava/util/Arrays;->equals([B[B)Z

    .line 201
    .line 202
    .line 203
    move-result v3

    .line 204
    if-eqz v3, :cond_a

    .line 205
    .line 206
    new-instance v3, Ljava/io/DataInputStream;

    .line 207
    .line 208
    invoke-direct {v3, v7}, Ljava/io/DataInputStream;-><init>(Ljava/io/InputStream;)V

    .line 209
    .line 210
    .line 211
    invoke-virtual {v0}, Laeko;->a()J

    .line 212
    .line 213
    .line 214
    move-result-wide v4

    .line 215
    const-wide/16 v10, 0x4

    .line 216
    .line 217
    sub-long/2addr v10, v4

    .line 218
    const-wide/16 v4, 0x3

    .line 219
    .line 220
    and-long/2addr v10, v4

    .line 221
    long-to-int v0, v10

    .line 222
    :goto_2
    if-lez v0, :cond_3

    .line 223
    .line 224
    invoke-virtual {v3}, Ljava/io/DataInputStream;->readUnsignedByte()I

    .line 225
    .line 226
    .line 227
    move-result v7

    .line 228
    if-nez v7, :cond_2

    .line 229
    .line 230
    add-int/lit8 v0, v0, -0x1

    .line 231
    .line 232
    goto :goto_2

    .line 233
    :cond_2
    new-instance v0, Laejq;

    .line 234
    .line 235
    invoke-direct {v0, v15}, Laejq;-><init>(Ljava/lang/String;)V

    .line 236
    .line 237
    .line 238
    throw v0

    .line 239
    :cond_3
    invoke-virtual/range {p3 .. p3}, Ljava/util/zip/CRC32;->getValue()J

    .line 240
    .line 241
    .line 242
    move-result-wide v10

    .line 243
    move v0, v2

    .line 244
    :goto_3
    const/4 v7, 0x4

    .line 245
    if-ge v0, v7, :cond_5

    .line 246
    .line 247
    shl-int/lit8 v7, v0, 0x3

    .line 248
    .line 249
    ushr-long v13, v10, v7

    .line 250
    .line 251
    invoke-virtual {v3}, Ljava/io/DataInputStream;->readUnsignedByte()I

    .line 252
    .line 253
    .line 254
    move-result v7

    .line 255
    const-wide/16 v16, 0xff

    .line 256
    .line 257
    and-long v13, v13, v16

    .line 258
    .line 259
    move-wide/from16 v16, v4

    .line 260
    .line 261
    int-to-long v4, v7

    .line 262
    cmp-long v4, v13, v4

    .line 263
    .line 264
    if-nez v4, :cond_4

    .line 265
    .line 266
    add-int/lit8 v0, v0, 0x1

    .line 267
    .line 268
    move-wide/from16 v4, v16

    .line 269
    .line 270
    goto :goto_3

    .line 271
    :cond_4
    new-instance v0, Laejq;

    .line 272
    .line 273
    invoke-direct {v0, v15}, Laejq;-><init>(Ljava/lang/String;)V

    .line 274
    .line 275
    .line 276
    throw v0

    .line 277
    :cond_5
    move-wide/from16 v16, v4

    .line 278
    .line 279
    const/16 v0, 0xc

    .line 280
    .line 281
    new-array v0, v0, [B

    .line 282
    .line 283
    new-instance v3, Ljava/io/DataInputStream;

    .line 284
    .line 285
    iget-object v4, v1, Laekb;->a:Ljava/io/InputStream;

    .line 286
    .line 287
    invoke-direct {v3, v4}, Ljava/io/DataInputStream;-><init>(Ljava/io/InputStream;)V

    .line 288
    .line 289
    .line 290
    invoke-virtual {v3, v0}, Ljava/io/DataInputStream;->readFully([B)V

    .line 291
    .line 292
    .line 293
    const/16 v3, 0xa

    .line 294
    .line 295
    aget-byte v3, v0, v3

    .line 296
    .line 297
    sget-object v4, Laekd;->b:[B

    .line 298
    .line 299
    aget-byte v5, v4, v2
    :try_end_5
    .catch Ljava/io/IOException; {:try_start_5 .. :try_end_5} :catch_3

    .line 300
    .line 301
    const-string v10, "XZ Stream Footer is corrupt"

    .line 302
    .line 303
    if-ne v3, v5, :cond_9

    .line 304
    .line 305
    const/16 v3, 0xb

    .line 306
    .line 307
    :try_start_6
    aget-byte v3, v0, v3

    .line 308
    .line 309
    const/4 v5, 0x1

    .line 310
    aget-byte v4, v4, v5

    .line 311
    .line 312
    if-ne v3, v4, :cond_9

    .line 313
    .line 314
    const/4 v3, 0x6

    .line 315
    invoke-static {v0, v7, v3, v2}, Laajy;->e([BIII)Z

    .line 316
    .line 317
    .line 318
    move-result v3
    :try_end_6
    .catch Ljava/io/IOException; {:try_start_6 .. :try_end_6} :catch_3

    .line 319
    if-eqz v3, :cond_8

    .line 320
    .line 321
    const/16 v3, 0x8

    .line 322
    .line 323
    :try_start_7
    invoke-static {v0, v3}, Laajy;->d([BI)Laekm;

    .line 324
    .line 325
    .line 326
    move-result-object v3
    :try_end_7
    .catch Laekc; {:try_start_7 .. :try_end_7} :catch_2
    .catch Ljava/io/IOException; {:try_start_7 .. :try_end_7} :catch_3

    .line 327
    :try_start_8
    iput-wide v8, v3, Laekm;->b:J

    .line 328
    .line 329
    :goto_4
    if-ge v2, v7, :cond_6

    .line 330
    .line 331
    iget-wide v8, v3, Laekm;->b:J

    .line 332
    .line 333
    add-int/lit8 v4, v2, 0x4

    .line 334
    .line 335
    aget-byte v4, v0, v4

    .line 336
    .line 337
    and-int/lit16 v4, v4, 0xff

    .line 338
    .line 339
    shl-int/lit8 v10, v2, 0x3

    .line 340
    .line 341
    shl-int/2addr v4, v10

    .line 342
    int-to-long v10, v4

    .line 343
    or-long/2addr v8, v10

    .line 344
    iput-wide v8, v3, Laekm;->b:J

    .line 345
    .line 346
    add-int/lit8 v2, v2, 0x1

    .line 347
    .line 348
    goto :goto_4

    .line 349
    :cond_6
    iget-wide v7, v3, Laekm;->b:J

    .line 350
    .line 351
    add-long v7, v7, p1

    .line 352
    .line 353
    const/4 v0, 0x2

    .line 354
    shl-long/2addr v7, v0

    .line 355
    iput-wide v7, v3, Laekm;->b:J

    .line 356
    .line 357
    iget-object v0, v1, Laekb;->d:Laekm;

    .line 358
    .line 359
    iget v0, v0, Laekm;->a:I

    .line 360
    .line 361
    iget v2, v3, Laekm;->a:I

    .line 362
    .line 363
    if-ne v0, v2, :cond_7

    .line 364
    .line 365
    iget-object v0, v1, Laekb;->k:Laeko;

    .line 366
    .line 367
    invoke-virtual {v0}, Laeko;->a()J

    .line 368
    .line 369
    .line 370
    move-result-wide v7

    .line 371
    add-long v7, v7, v16

    .line 372
    .line 373
    const-wide/16 v9, -0x4

    .line 374
    .line 375
    and-long/2addr v7, v9

    .line 376
    iget-wide v2, v3, Laekm;->b:J

    .line 377
    .line 378
    cmp-long v0, v7, v2

    .line 379
    .line 380
    if-nez v0, :cond_7

    .line 381
    .line 382
    iput-boolean v5, v1, Laekb;->h:Z

    .line 383
    .line 384
    if-gtz v6, :cond_f

    .line 385
    .line 386
    const/4 v2, -0x1

    .line 387
    goto :goto_7

    .line 388
    :cond_7
    new-instance v0, Laejq;

    .line 389
    .line 390
    const-string v2, "XZ Stream Footer does not match Stream Header"

    .line 391
    .line 392
    invoke-direct {v0, v2}, Laejq;-><init>(Ljava/lang/String;)V

    .line 393
    .line 394
    .line 395
    throw v0

    .line 396
    :catch_2
    new-instance v0, Laekc;

    .line 397
    .line 398
    const-string v2, "Unsupported options in XZ Stream Footer"

    .line 399
    .line 400
    invoke-direct {v0, v2}, Laekc;-><init>(Ljava/lang/String;)V

    .line 401
    .line 402
    .line 403
    throw v0

    .line 404
    :cond_8
    new-instance v0, Laejq;

    .line 405
    .line 406
    invoke-direct {v0, v10}, Laejq;-><init>(Ljava/lang/String;)V

    .line 407
    .line 408
    .line 409
    throw v0

    .line 410
    :cond_9
    new-instance v0, Laejq;

    .line 411
    .line 412
    invoke-direct {v0, v10}, Laejq;-><init>(Ljava/lang/String;)V

    .line 413
    .line 414
    .line 415
    throw v0

    .line 416
    :cond_a
    new-instance v0, Laejq;

    .line 417
    .line 418
    invoke-direct {v0, v15}, Laejq;-><init>(Ljava/lang/String;)V

    .line 419
    .line 420
    .line 421
    throw v0

    .line 422
    :cond_b
    new-instance v0, Laejq;

    .line 423
    .line 424
    const-string v2, "XZ Block Header or the start of XZ Index is corrupt"

    .line 425
    .line 426
    invoke-direct {v0, v2}, Laejq;-><init>(Ljava/lang/String;)V

    .line 427
    .line 428
    .line 429
    throw v0

    .line 430
    :cond_c
    :goto_5
    invoke-virtual {v7, v0, v3, v5}, Laejo;->read([BII)I

    .line 431
    .line 432
    .line 433
    move-result v4

    .line 434
    if-lez v4, :cond_d

    .line 435
    .line 436
    add-int/2addr v6, v4

    .line 437
    add-int/2addr v3, v4

    .line 438
    sub-int/2addr v5, v4

    .line 439
    goto :goto_6

    .line 440
    :cond_d
    const/4 v12, -0x1

    .line 441
    if-ne v4, v12, :cond_e

    .line 442
    .line 443
    iget-object v4, v1, Laekb;->k:Laeko;

    .line 444
    .line 445
    iget-object v7, v1, Laekb;->g:Laejo;

    .line 446
    .line 447
    iget v8, v7, Laejo;->c:I

    .line 448
    .line 449
    int-to-long v8, v8

    .line 450
    iget-object v10, v7, Laejo;->a:Laejr;

    .line 451
    .line 452
    iget-wide v10, v10, Laejr;->a:J

    .line 453
    .line 454
    add-long/2addr v8, v10

    .line 455
    iget-object v10, v7, Laejo;->b:Laekj;

    .line 456
    .line 457
    iget v10, v10, Laekj;->a:I

    .line 458
    .line 459
    int-to-long v10, v10

    .line 460
    add-long/2addr v8, v10

    .line 461
    iget-wide v10, v7, Laejo;->d:J

    .line 462
    .line 463
    invoke-virtual {v4, v8, v9, v10, v11}, Laeko;->b(JJ)V

    .line 464
    .line 465
    .line 466
    const/4 v4, 0x0

    .line 467
    iput-object v4, v1, Laekb;->g:Laejo;
    :try_end_8
    .catch Ljava/io/IOException; {:try_start_8 .. :try_end_8} :catch_3

    .line 468
    .line 469
    :cond_e
    :goto_6
    goto/16 :goto_0

    .line 470
    .line 471
    :catch_3
    move-exception v0

    .line 472
    iput-object v0, v1, Laekb;->i:Ljava/io/IOException;

    .line 473
    .line 474
    if-nez v6, :cond_f

    .line 475
    .line 476
    throw v0

    .line 477
    :cond_f
    move v2, v6

    .line 478
    goto :goto_7

    .line 479
    :cond_10
    const/4 v12, -0x1

    .line 480
    move v2, v12

    .line 481
    :cond_11
    :goto_7
    return v2

    .line 482
    :cond_12
    throw v3

    .line 483
    :cond_13
    new-instance v0, Laekf;

    .line 484
    .line 485
    const-string v1, "Stream closed"

    .line 486
    .line 487
    invoke-direct {v0, v1}, Laekf;-><init>(Ljava/lang/String;)V

    .line 488
    .line 489
    .line 490
    throw v0

    .line 491
    :cond_14
    new-instance v0, Ljava/lang/IndexOutOfBoundsException;

    .line 492
    .line 493
    invoke-direct {v0}, Ljava/lang/IndexOutOfBoundsException;-><init>()V

    .line 494
    .line 495
    .line 496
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
