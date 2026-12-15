.class public final Laebi;
.super Laebg;
.source "PG"


# instance fields
.field private final b:[B

.field private final c:[B

.field private final d:I

.field private e:Z

.field private f:J

.field private g:J

.field private h:Ljava/util/List;

.field private i:I

.field private j:Laebh;

.field private final k:Laebo;

.field private l:Ljava/util/Map;

.field private final m:Ljava/util/List;


# direct methods
.method public constructor <init>(Ljava/io/InputStream;)V
    .locals 1

    .line 1
    invoke-direct {p0, p1}, Laebg;-><init>(Ljava/io/InputStream;)V

    .line 2
    .line 3
    .line 4
    const/16 p1, 0x100

    .line 5
    .line 6
    new-array p1, p1, [B

    .line 7
    .line 8
    iput-object p1, p0, Laebi;->b:[B

    .line 9
    .line 10
    new-instance p1, Ljava/util/HashMap;

    .line 11
    .line 12
    invoke-direct {p1}, Ljava/util/HashMap;-><init>()V

    .line 13
    .line 14
    .line 15
    iput-object p1, p0, Laebi;->l:Ljava/util/Map;

    .line 16
    .line 17
    new-instance p1, Ljava/util/ArrayList;

    .line 18
    .line 19
    invoke-direct {p1}, Ljava/util/ArrayList;-><init>()V

    .line 20
    .line 21
    .line 22
    iput-object p1, p0, Laebi;->m:Ljava/util/List;

    .line 23
    .line 24
    sget p1, Laebp;->a:I

    .line 25
    .line 26
    new-instance p1, Laebn;

    .line 27
    .line 28
    :try_start_0
    sget v0, Laebq;->a:I

    .line 29
    .line 30
    invoke-static {}, Ljava/nio/charset/Charset;->defaultCharset()Ljava/nio/charset/Charset;

    .line 31
    .line 32
    .line 33
    move-result-object v0
    :try_end_0
    .catch Ljava/lang/IllegalArgumentException; {:try_start_0 .. :try_end_0} :catch_0
    .catch Ljava/lang/NullPointerException; {:try_start_0 .. :try_end_0} :catch_0

    .line 34
    goto :goto_0

    .line 35
    :catch_0
    invoke-static {}, Ljava/nio/charset/Charset;->defaultCharset()Ljava/nio/charset/Charset;

    .line 36
    .line 37
    .line 38
    move-result-object v0

    .line 39
    :goto_0
    invoke-direct {p1, v0}, Laebn;-><init>(Ljava/nio/charset/Charset;)V

    .line 40
    .line 41
    .line 42
    iput-object p1, p0, Laebi;->k:Laebo;

    .line 43
    .line 44
    const/16 p1, 0x200

    .line 45
    .line 46
    new-array p1, p1, [B

    .line 47
    .line 48
    iput-object p1, p0, Laebi;->c:[B

    .line 49
    .line 50
    const/16 p1, 0x2800

    .line 51
    .line 52
    iput p1, p0, Laebi;->d:I

    .line 53
    .line 54
    return-void
.end method

.method private final i([BII)I
    .locals 4

    .line 1
    iget-object v0, p0, Laebi;->h:Ljava/util/List;

    .line 2
    .line 3
    if-eqz v0, :cond_2

    .line 4
    .line 5
    invoke-interface {v0}, Ljava/util/List;->isEmpty()Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-nez v0, :cond_2

    .line 10
    .line 11
    iget v0, p0, Laebi;->i:I

    .line 12
    .line 13
    iget-object v1, p0, Laebi;->h:Ljava/util/List;

    .line 14
    .line 15
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 16
    .line 17
    .line 18
    move-result v1

    .line 19
    const/4 v2, -0x1

    .line 20
    if-ge v0, v1, :cond_3

    .line 21
    .line 22
    iget-object v0, p0, Laebi;->h:Ljava/util/List;

    .line 23
    .line 24
    iget v1, p0, Laebi;->i:I

    .line 25
    .line 26
    invoke-interface {v0, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 27
    .line 28
    .line 29
    move-result-object v0

    .line 30
    check-cast v0, Ljava/io/InputStream;

    .line 31
    .line 32
    invoke-virtual {v0, p1, p2, p3}, Ljava/io/InputStream;->read([BII)I

    .line 33
    .line 34
    .line 35
    move-result v0

    .line 36
    iget v1, p0, Laebi;->i:I

    .line 37
    .line 38
    iget-object v3, p0, Laebi;->h:Ljava/util/List;

    .line 39
    .line 40
    invoke-interface {v3}, Ljava/util/List;->size()I

    .line 41
    .line 42
    .line 43
    move-result v3

    .line 44
    add-int/2addr v3, v2

    .line 45
    if-eq v1, v3, :cond_1

    .line 46
    .line 47
    if-ne v0, v2, :cond_0

    .line 48
    .line 49
    iget v0, p0, Laebi;->i:I

    .line 50
    .line 51
    add-int/lit8 v0, v0, 0x1

    .line 52
    .line 53
    iput v0, p0, Laebi;->i:I

    .line 54
    .line 55
    invoke-direct {p0, p1, p2, p3}, Laebi;->i([BII)I

    .line 56
    .line 57
    .line 58
    move-result v2

    .line 59
    goto :goto_0

    .line 60
    :cond_0
    if-ge v0, p3, :cond_1

    .line 61
    .line 62
    iget v1, p0, Laebi;->i:I

    .line 63
    .line 64
    add-int/lit8 v1, v1, 0x1

    .line 65
    .line 66
    iput v1, p0, Laebi;->i:I

    .line 67
    .line 68
    add-int/2addr p2, v0

    .line 69
    sub-int/2addr p3, v0

    .line 70
    invoke-direct {p0, p1, p2, p3}, Laebi;->i([BII)I

    .line 71
    .line 72
    .line 73
    move-result p0

    .line 74
    if-eq p0, v2, :cond_1

    .line 75
    .line 76
    add-int v2, v0, p0

    .line 77
    .line 78
    goto :goto_0

    .line 79
    :cond_1
    move v2, v0

    .line 80
    goto :goto_0

    .line 81
    :cond_2
    iget-object p0, p0, Laebi;->in:Ljava/io/InputStream;

    .line 82
    .line 83
    invoke-virtual {p0, p1, p2, p3}, Ljava/io/InputStream;->read([BII)I

    .line 84
    .line 85
    .line 86
    move-result v2

    .line 87
    :cond_3
    :goto_0
    return v2
.end method

.method private final j(JJJ)J
    .locals 0

    .line 1
    iget-object p0, p0, Laebi;->in:Ljava/io/InputStream;

    .line 2
    .line 3
    instance-of p0, p0, Ljava/io/FileInputStream;

    .line 4
    .line 5
    if-eqz p0, :cond_0

    .line 6
    .line 7
    invoke-static {p3, p4, p1, p2}, Ljava/lang/Math;->min(JJ)J

    .line 8
    .line 9
    .line 10
    move-result-wide p3

    .line 11
    :cond_0
    cmp-long p0, p3, p5

    .line 12
    .line 13
    if-nez p0, :cond_1

    .line 14
    .line 15
    return-wide p3

    .line 16
    :cond_1
    new-instance p0, Ljava/io/IOException;

    .line 17
    .line 18
    const-string p1, "Truncated TAR archive"

    .line 19
    .line 20
    invoke-direct {p0, p1}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 21
    .line 22
    .line 23
    throw p0
.end method

.method private final k(Ljava/util/Map;Ljava/util/List;)V
    .locals 8

    .line 1
    iget-object v0, p0, Laebi;->j:Laebh;

    .line 2
    .line 3
    invoke-interface {p1}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    invoke-interface {v1}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 8
    .line 9
    .line 10
    move-result-object v1

    .line 11
    :goto_0
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 12
    .line 13
    .line 14
    move-result v2

    .line 15
    if-eqz v2, :cond_4

    .line 16
    .line 17
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 18
    .line 19
    .line 20
    move-result-object v2

    .line 21
    check-cast v2, Ljava/util/Map$Entry;

    .line 22
    .line 23
    invoke-interface {v2}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 24
    .line 25
    .line 26
    move-result-object v3

    .line 27
    check-cast v3, Ljava/lang/String;

    .line 28
    .line 29
    invoke-interface {v2}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 30
    .line 31
    .line 32
    move-result-object v2

    .line 33
    check-cast v2, Ljava/lang/String;

    .line 34
    .line 35
    invoke-virtual {v3}, Ljava/lang/String;->hashCode()I

    .line 36
    .line 37
    .line 38
    move-result v4

    .line 39
    const-string v5, "GNU.sparse.name"

    .line 40
    .line 41
    const/4 v6, 0x1

    .line 42
    sparse-switch v4, :sswitch_data_0

    .line 43
    .line 44
    .line 45
    goto/16 :goto_1

    .line 46
    .line 47
    :sswitch_0
    const-string v4, "linkpath"

    .line 48
    .line 49
    invoke-virtual {v3, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 50
    .line 51
    .line 52
    move-result v4

    .line 53
    if-eqz v4, :cond_2

    .line 54
    .line 55
    goto/16 :goto_2

    .line 56
    .line 57
    :sswitch_1
    const-string v4, "SCHILY.filetype"

    .line 58
    .line 59
    invoke-virtual {v3, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 60
    .line 61
    .line 62
    move-result v4

    .line 63
    if-eqz v4, :cond_2

    .line 64
    .line 65
    const-string v3, "sparse"

    .line 66
    .line 67
    invoke-virtual {v3, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 68
    .line 69
    .line 70
    move-result v2

    .line 71
    if-eqz v2, :cond_3

    .line 72
    .line 73
    iput-boolean v6, v0, Laebh;->i:Z

    .line 74
    .line 75
    const-string v2, "SCHILY.realsize"

    .line 76
    .line 77
    invoke-interface {p1, v2}, Ljava/util/Map;->containsKey(Ljava/lang/Object;)Z

    .line 78
    .line 79
    .line 80
    move-result v3

    .line 81
    if-eqz v3, :cond_3

    .line 82
    .line 83
    invoke-interface {p1, v2}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 84
    .line 85
    .line 86
    move-result-object v2

    .line 87
    check-cast v2, Ljava/lang/String;

    .line 88
    .line 89
    invoke-static {v2}, Lzzv;->Y(Ljava/lang/String;)J

    .line 90
    .line 91
    .line 92
    move-result-wide v2

    .line 93
    iput-wide v2, v0, Laebh;->f:J

    .line 94
    .line 95
    goto/16 :goto_2

    .line 96
    .line 97
    :sswitch_2
    const-string v4, "LIBARCHIVE.creationtime"

    .line 98
    .line 99
    invoke-virtual {v3, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 100
    .line 101
    .line 102
    move-result v4

    .line 103
    if-eqz v4, :cond_2

    .line 104
    .line 105
    invoke-static {v2}, Laebh;->b(Ljava/lang/String;)J

    .line 106
    .line 107
    .line 108
    move-result-wide v2

    .line 109
    invoke-static {v2, v3}, Lj$/nio/file/attribute/FileTime;->fromMillis(J)Lj$/nio/file/attribute/FileTime;

    .line 110
    .line 111
    .line 112
    goto/16 :goto_2

    .line 113
    .line 114
    :sswitch_3
    const-string v4, "uname"

    .line 115
    .line 116
    invoke-virtual {v3, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 117
    .line 118
    .line 119
    move-result v4

    .line 120
    if-eqz v4, :cond_2

    .line 121
    .line 122
    goto/16 :goto_2

    .line 123
    .line 124
    :sswitch_4
    const-string v4, "mtime"

    .line 125
    .line 126
    invoke-virtual {v3, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 127
    .line 128
    .line 129
    move-result v4

    .line 130
    if-eqz v4, :cond_2

    .line 131
    .line 132
    invoke-static {v2}, Laebh;->b(Ljava/lang/String;)J

    .line 133
    .line 134
    .line 135
    move-result-wide v2

    .line 136
    invoke-static {v2, v3}, Lj$/nio/file/attribute/FileTime;->fromMillis(J)Lj$/nio/file/attribute/FileTime;

    .line 137
    .line 138
    .line 139
    move-result-object v2

    .line 140
    const-string v3, "time"

    .line 141
    .line 142
    invoke-static {v2, v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/Object;

    .line 143
    .line 144
    .line 145
    move-result-object v2

    .line 146
    check-cast v2, Lj$/nio/file/attribute/FileTime;

    .line 147
    .line 148
    goto/16 :goto_2

    .line 149
    .line 150
    :sswitch_5
    const-string v4, "gname"

    .line 151
    .line 152
    invoke-virtual {v3, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 153
    .line 154
    .line 155
    move-result v4

    .line 156
    if-eqz v4, :cond_2

    .line 157
    .line 158
    goto/16 :goto_2

    .line 159
    .line 160
    :sswitch_6
    const-string v4, "ctime"

    .line 161
    .line 162
    invoke-virtual {v3, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 163
    .line 164
    .line 165
    move-result v4

    .line 166
    if-eqz v4, :cond_2

    .line 167
    .line 168
    invoke-static {v2}, Laebh;->b(Ljava/lang/String;)J

    .line 169
    .line 170
    .line 171
    move-result-wide v2

    .line 172
    invoke-static {v2, v3}, Lj$/nio/file/attribute/FileTime;->fromMillis(J)Lj$/nio/file/attribute/FileTime;

    .line 173
    .line 174
    .line 175
    goto/16 :goto_2

    .line 176
    .line 177
    :sswitch_7
    const-string v4, "atime"

    .line 178
    .line 179
    invoke-virtual {v3, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 180
    .line 181
    .line 182
    move-result v4

    .line 183
    if-eqz v4, :cond_2

    .line 184
    .line 185
    invoke-static {v2}, Laebh;->b(Ljava/lang/String;)J

    .line 186
    .line 187
    .line 188
    move-result-wide v2

    .line 189
    invoke-static {v2, v3}, Lj$/nio/file/attribute/FileTime;->fromMillis(J)Lj$/nio/file/attribute/FileTime;

    .line 190
    .line 191
    .line 192
    goto/16 :goto_2

    .line 193
    .line 194
    :sswitch_8
    const-string v4, "size"

    .line 195
    .line 196
    invoke-virtual {v3, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 197
    .line 198
    .line 199
    move-result v4

    .line 200
    if-eqz v4, :cond_2

    .line 201
    .line 202
    invoke-static {v2}, Lzzv;->Y(Ljava/lang/String;)J

    .line 203
    .line 204
    .line 205
    move-result-wide v2

    .line 206
    const-wide/16 v4, 0x0

    .line 207
    .line 208
    cmp-long v4, v2, v4

    .line 209
    .line 210
    if-ltz v4, :cond_0

    .line 211
    .line 212
    iput-wide v2, v0, Laebh;->b:J

    .line 213
    .line 214
    goto/16 :goto_2

    .line 215
    .line 216
    :cond_0
    new-instance p0, Ljava/io/IOException;

    .line 217
    .line 218
    const-string p1, "Corrupted TAR archive. Entry size is negative"

    .line 219
    .line 220
    invoke-direct {p0, p1}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 221
    .line 222
    .line 223
    throw p0

    .line 224
    :sswitch_9
    const-string v4, "path"

    .line 225
    .line 226
    invoke-virtual {v3, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 227
    .line 228
    .line 229
    move-result v4

    .line 230
    if-eqz v4, :cond_2

    .line 231
    .line 232
    invoke-virtual {v0, v2}, Laebh;->c(Ljava/lang/String;)V

    .line 233
    .line 234
    .line 235
    goto/16 :goto_2

    .line 236
    .line 237
    :sswitch_a
    const-string v4, "uid"

    .line 238
    .line 239
    invoke-virtual {v3, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 240
    .line 241
    .line 242
    move-result v4

    .line 243
    if-eqz v4, :cond_2

    .line 244
    .line 245
    invoke-static {v2}, Lzzv;->Y(Ljava/lang/String;)J

    .line 246
    .line 247
    .line 248
    goto/16 :goto_2

    .line 249
    .line 250
    :sswitch_b
    const-string v4, "gid"

    .line 251
    .line 252
    invoke-virtual {v3, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 253
    .line 254
    .line 255
    move-result v4

    .line 256
    if-eqz v4, :cond_2

    .line 257
    .line 258
    invoke-static {v2}, Lzzv;->Y(Ljava/lang/String;)J

    .line 259
    .line 260
    .line 261
    goto/16 :goto_2

    .line 262
    .line 263
    :sswitch_c
    const-string v4, "GNU.sparse.size"

    .line 264
    .line 265
    invoke-virtual {v3, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 266
    .line 267
    .line 268
    move-result v7

    .line 269
    if-eqz v7, :cond_2

    .line 270
    .line 271
    iput-boolean v6, v0, Laebh;->g:Z

    .line 272
    .line 273
    invoke-interface {p1, v4}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 274
    .line 275
    .line 276
    move-result-object v2

    .line 277
    check-cast v2, Ljava/lang/String;

    .line 278
    .line 279
    invoke-static {v2}, Lzzv;->X(Ljava/lang/String;)I

    .line 280
    .line 281
    .line 282
    move-result v2

    .line 283
    int-to-long v2, v2

    .line 284
    iput-wide v2, v0, Laebh;->f:J

    .line 285
    .line 286
    invoke-interface {p1, v5}, Ljava/util/Map;->containsKey(Ljava/lang/Object;)Z

    .line 287
    .line 288
    .line 289
    move-result v2

    .line 290
    if-eqz v2, :cond_3

    .line 291
    .line 292
    invoke-interface {p1, v5}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 293
    .line 294
    .line 295
    move-result-object v2

    .line 296
    check-cast v2, Ljava/lang/String;

    .line 297
    .line 298
    iput-object v2, v0, Laebh;->a:Ljava/lang/String;

    .line 299
    .line 300
    goto :goto_2

    .line 301
    :sswitch_d
    const-string v4, "GNU.sparse.realsize"

    .line 302
    .line 303
    invoke-virtual {v3, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 304
    .line 305
    .line 306
    move-result v7

    .line 307
    if-eqz v7, :cond_2

    .line 308
    .line 309
    iput-boolean v6, v0, Laebh;->g:Z

    .line 310
    .line 311
    iput-boolean v6, v0, Laebh;->h:Z

    .line 312
    .line 313
    invoke-interface {p1, v5}, Ljava/util/Map;->containsKey(Ljava/lang/Object;)Z

    .line 314
    .line 315
    .line 316
    move-result v2

    .line 317
    if-eqz v2, :cond_1

    .line 318
    .line 319
    invoke-interface {p1, v5}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 320
    .line 321
    .line 322
    move-result-object v2

    .line 323
    check-cast v2, Ljava/lang/String;

    .line 324
    .line 325
    iput-object v2, v0, Laebh;->a:Ljava/lang/String;

    .line 326
    .line 327
    :cond_1
    invoke-interface {p1, v4}, Ljava/util/Map;->containsKey(Ljava/lang/Object;)Z

    .line 328
    .line 329
    .line 330
    move-result v2

    .line 331
    if-eqz v2, :cond_3

    .line 332
    .line 333
    invoke-interface {p1, v4}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 334
    .line 335
    .line 336
    move-result-object v2

    .line 337
    check-cast v2, Ljava/lang/String;

    .line 338
    .line 339
    invoke-static {v2}, Lzzv;->X(Ljava/lang/String;)I

    .line 340
    .line 341
    .line 342
    move-result v2

    .line 343
    int-to-long v2, v2

    .line 344
    iput-wide v2, v0, Laebh;->f:J

    .line 345
    .line 346
    goto :goto_2

    .line 347
    :sswitch_e
    const-string v4, "SCHILY.devminor"

    .line 348
    .line 349
    invoke-virtual {v3, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 350
    .line 351
    .line 352
    move-result v4

    .line 353
    if-eqz v4, :cond_2

    .line 354
    .line 355
    invoke-static {v2}, Lzzv;->X(Ljava/lang/String;)I

    .line 356
    .line 357
    .line 358
    move-result v2

    .line 359
    if-gez v2, :cond_3

    .line 360
    .line 361
    new-instance p0, Ljava/io/IOException;

    .line 362
    .line 363
    const-string p1, "Corrupted TAR archive. Dev-Minor is negative"

    .line 364
    .line 365
    invoke-direct {p0, p1}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 366
    .line 367
    .line 368
    throw p0

    .line 369
    :sswitch_f
    const-string v4, "SCHILY.devmajor"

    .line 370
    .line 371
    invoke-virtual {v3, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 372
    .line 373
    .line 374
    move-result v4

    .line 375
    if-eqz v4, :cond_2

    .line 376
    .line 377
    invoke-static {v2}, Lzzv;->X(Ljava/lang/String;)I

    .line 378
    .line 379
    .line 380
    move-result v2

    .line 381
    if-gez v2, :cond_3

    .line 382
    .line 383
    new-instance p0, Ljava/io/IOException;

    .line 384
    .line 385
    const-string p1, "Corrupted TAR archive. Dev-Major is negative"

    .line 386
    .line 387
    invoke-direct {p0, p1}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 388
    .line 389
    .line 390
    throw p0

    .line 391
    :cond_2
    :goto_1
    iget-object v4, v0, Laebh;->j:Ljava/util/Map;

    .line 392
    .line 393
    invoke-interface {v4, v3, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 394
    .line 395
    .line 396
    :cond_3
    :goto_2
    goto/16 :goto_0

    .line 397
    .line 398
    :cond_4
    iget-object p0, p0, Laebi;->j:Laebh;

    .line 399
    .line 400
    iput-object p2, p0, Laebh;->d:Ljava/util/List;

    .line 401
    .line 402
    return-void

    .line 403
    :sswitch_data_0
    .sparse-switch
        -0x7240fdec -> :sswitch_f
        -0x723d4bf0 -> :sswitch_e
        -0x108a42f3 -> :sswitch_d
        -0x98f3691 -> :sswitch_c
        0x18fc2 -> :sswitch_b
        0x1c450 -> :sswitch_a
        0x346425 -> :sswitch_9
        0x35e001 -> :sswitch_8
        0x58d3aae -> :sswitch_7
        0x5a969b0 -> :sswitch_6
        0x5deef72 -> :sswitch_5
        0x63654ba -> :sswitch_4
        0x6a43880 -> :sswitch_3
        0x122211dd -> :sswitch_2
        0x1fa1f206 -> :sswitch_1
        0x473a871f -> :sswitch_0
    .end sparse-switch
.end method

.method private final l()V
    .locals 12

    .line 1
    const/4 v0, -0x1

    .line 2
    iput v0, p0, Laebi;->i:I

    .line 3
    .line 4
    new-instance v0, Ljava/util/ArrayList;

    .line 5
    .line 6
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Laebi;->h:Ljava/util/List;

    .line 10
    .line 11
    iget-object v0, p0, Laebi;->j:Laebh;

    .line 12
    .line 13
    iget-object v1, v0, Laebh;->d:Ljava/util/List;

    .line 14
    .line 15
    const/4 v2, 0x0

    .line 16
    const-wide/16 v3, 0x0

    .line 17
    .line 18
    if-eqz v1, :cond_4

    .line 19
    .line 20
    invoke-interface {v1}, Ljava/util/List;->isEmpty()Z

    .line 21
    .line 22
    .line 23
    move-result v1

    .line 24
    if-nez v1, :cond_4

    .line 25
    .line 26
    new-instance v1, Ljava/util/ArrayList;

    .line 27
    .line 28
    invoke-direct {v1}, Ljava/util/ArrayList;-><init>()V

    .line 29
    .line 30
    .line 31
    iget-object v5, v0, Laebh;->d:Ljava/util/List;

    .line 32
    .line 33
    invoke-interface {v5}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 34
    .line 35
    .line 36
    move-result-object v5

    .line 37
    :goto_0
    invoke-interface {v5}, Ljava/util/Iterator;->hasNext()Z

    .line 38
    .line 39
    .line 40
    move-result v6

    .line 41
    if-eqz v6, :cond_2

    .line 42
    .line 43
    invoke-interface {v5}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 44
    .line 45
    .line 46
    move-result-object v6

    .line 47
    check-cast v6, Laebk;

    .line 48
    .line 49
    iget-wide v7, v6, Laebk;->a:J

    .line 50
    .line 51
    cmp-long v7, v7, v3

    .line 52
    .line 53
    if-gtz v7, :cond_0

    .line 54
    .line 55
    iget-wide v7, v6, Laebk;->b:J

    .line 56
    .line 57
    cmp-long v7, v7, v3

    .line 58
    .line 59
    if-lez v7, :cond_1

    .line 60
    .line 61
    :cond_0
    invoke-interface {v1, v6}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 62
    .line 63
    .line 64
    :cond_1
    goto :goto_0

    .line 65
    :cond_2
    new-instance v5, Lix;

    .line 66
    .line 67
    const/16 v6, 0x10

    .line 68
    .line 69
    invoke-direct {v5, v0, v6}, Lix;-><init>(Laebh;I)V

    .line 70
    .line 71
    .line 72
    invoke-static {v1, v5}, Ljava/util/Collections;->sort(Ljava/util/List;Ljava/util/Comparator;)V

    .line 73
    .line 74
    .line 75
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 76
    .line 77
    .line 78
    move-result v5

    .line 79
    move v6, v2

    .line 80
    :goto_1
    if-ge v6, v5, :cond_5

    .line 81
    .line 82
    invoke-interface {v1, v6}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 83
    .line 84
    .line 85
    move-result-object v7

    .line 86
    check-cast v7, Laebk;

    .line 87
    .line 88
    add-int/lit8 v6, v6, 0x1

    .line 89
    .line 90
    if-ge v6, v5, :cond_3

    .line 91
    .line 92
    iget-wide v8, v7, Laebk;->a:J

    .line 93
    .line 94
    iget-wide v10, v7, Laebk;->b:J

    .line 95
    .line 96
    add-long/2addr v8, v10

    .line 97
    invoke-interface {v1, v6}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 98
    .line 99
    .line 100
    move-result-object v7

    .line 101
    check-cast v7, Laebk;

    .line 102
    .line 103
    iget-wide v10, v7, Laebk;->a:J

    .line 104
    .line 105
    cmp-long v7, v8, v10

    .line 106
    .line 107
    if-lez v7, :cond_3

    .line 108
    .line 109
    new-instance p0, Ljava/io/IOException;

    .line 110
    .line 111
    iget-object v0, v0, Laebh;->a:Ljava/lang/String;

    .line 112
    .line 113
    new-instance v1, Ljava/lang/StringBuilder;

    .line 114
    .line 115
    const-string v2, "Corrupted TAR archive. Sparse blocks for "

    .line 116
    .line 117
    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 118
    .line 119
    .line 120
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 121
    .line 122
    .line 123
    const-string v0, " overlap each other."

    .line 124
    .line 125
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 126
    .line 127
    .line 128
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 129
    .line 130
    .line 131
    move-result-object v0

    .line 132
    invoke-direct {p0, v0}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 133
    .line 134
    .line 135
    throw p0

    .line 136
    :cond_3
    goto :goto_1

    .line 137
    :cond_4
    sget-object v1, Ljava/util/Collections;->EMPTY_LIST:Ljava/util/List;

    .line 138
    .line 139
    :cond_5
    new-instance v0, Laebj;

    .line 140
    .line 141
    invoke-direct {v0}, Ljava/io/InputStream;-><init>()V

    .line 142
    .line 143
    .line 144
    invoke-interface {v1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 145
    .line 146
    .line 147
    move-result-object v1

    .line 148
    move-wide v5, v3

    .line 149
    :goto_2
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 150
    .line 151
    .line 152
    move-result v7

    .line 153
    if-eqz v7, :cond_9

    .line 154
    .line 155
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 156
    .line 157
    .line 158
    move-result-object v7

    .line 159
    check-cast v7, Laebk;

    .line 160
    .line 161
    iget-wide v8, v7, Laebk;->a:J

    .line 162
    .line 163
    sub-long v5, v8, v5

    .line 164
    .line 165
    cmp-long v10, v5, v3

    .line 166
    .line 167
    if-ltz v10, :cond_8

    .line 168
    .line 169
    if-lez v10, :cond_6

    .line 170
    .line 171
    iget-object v10, p0, Laebi;->h:Ljava/util/List;

    .line 172
    .line 173
    sget v11, Laeca;->a:I

    .line 174
    .line 175
    new-instance v11, Laebx;

    .line 176
    .line 177
    invoke-direct {v11}, Laebx;-><init>()V

    .line 178
    .line 179
    .line 180
    invoke-virtual {v11, v0}, Laebw;->Z(Ljava/io/InputStream;)V

    .line 181
    .line 182
    .line 183
    invoke-virtual {v11, v5, v6}, Laebx;->aa(J)V

    .line 184
    .line 185
    .line 186
    new-instance v5, Laeca;

    .line 187
    .line 188
    invoke-direct {v5, v11}, Laeca;-><init>(Laebx;)V

    .line 189
    .line 190
    .line 191
    invoke-interface {v10, v5}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 192
    .line 193
    .line 194
    :cond_6
    iget-wide v5, v7, Laebk;->b:J

    .line 195
    .line 196
    cmp-long v7, v5, v3

    .line 197
    .line 198
    if-lez v7, :cond_7

    .line 199
    .line 200
    iget-object v7, p0, Laebi;->h:Ljava/util/List;

    .line 201
    .line 202
    sget v10, Laeca;->a:I

    .line 203
    .line 204
    new-instance v10, Laebx;

    .line 205
    .line 206
    invoke-direct {v10}, Laebx;-><init>()V

    .line 207
    .line 208
    .line 209
    iget-object v11, p0, Laebi;->in:Ljava/io/InputStream;

    .line 210
    .line 211
    invoke-virtual {v10, v11}, Laebw;->Z(Ljava/io/InputStream;)V

    .line 212
    .line 213
    .line 214
    invoke-virtual {v10, v5, v6}, Laebx;->aa(J)V

    .line 215
    .line 216
    .line 217
    new-instance v11, Laeca;

    .line 218
    .line 219
    invoke-direct {v11, v10}, Laeca;-><init>(Laebx;)V

    .line 220
    .line 221
    .line 222
    invoke-interface {v7, v11}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 223
    .line 224
    .line 225
    :cond_7
    add-long/2addr v5, v8

    .line 226
    goto :goto_2

    .line 227
    :cond_8
    new-instance p0, Ljava/io/IOException;

    .line 228
    .line 229
    const-string v0, "Corrupted struct sparse detected"

    .line 230
    .line 231
    invoke-direct {p0, v0}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 232
    .line 233
    .line 234
    throw p0

    .line 235
    :cond_9
    iget-object v0, p0, Laebi;->h:Ljava/util/List;

    .line 236
    .line 237
    invoke-interface {v0}, Ljava/util/List;->isEmpty()Z

    .line 238
    .line 239
    .line 240
    move-result v0

    .line 241
    if-nez v0, :cond_a

    .line 242
    .line 243
    iput v2, p0, Laebi;->i:I

    .line 244
    .line 245
    :cond_a
    return-void
.end method

.method private final m()Z
    .locals 0

    .line 1
    iget-object p0, p0, Laebi;->j:Laebh;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0}, Laebh;->d()Z

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    if-eqz p0, :cond_0

    .line 10
    .line 11
    const/4 p0, 0x1

    .line 12
    goto :goto_0

    .line 13
    :cond_0
    const/4 p0, 0x0

    .line 14
    :goto_0
    return p0
.end method

.method private final n()[B
    .locals 8

    .line 1
    invoke-virtual {p0}, Laebi;->g()[B

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-virtual {p0, v0}, Laebi;->e([B)Z

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    iput-boolean v1, p0, Laebi;->e:Z

    .line 10
    .line 11
    if-eqz v1, :cond_4

    .line 12
    .line 13
    const/4 v1, 0x0

    .line 14
    if-eqz v0, :cond_3

    .line 15
    .line 16
    iget-object v0, p0, Laebi;->in:Ljava/io/InputStream;

    .line 17
    .line 18
    invoke-virtual {v0}, Ljava/io/InputStream;->markSupported()Z

    .line 19
    .line 20
    .line 21
    move-result v0

    .line 22
    if-eqz v0, :cond_0

    .line 23
    .line 24
    iget-object v2, p0, Laebi;->in:Ljava/io/InputStream;

    .line 25
    .line 26
    invoke-virtual {p0}, Laebi;->h()V

    .line 27
    .line 28
    .line 29
    const/16 v3, 0x200

    .line 30
    .line 31
    invoke-virtual {v2, v3}, Ljava/io/InputStream;->mark(I)V

    .line 32
    .line 33
    .line 34
    :cond_0
    :try_start_0
    invoke-virtual {p0}, Laebi;->g()[B

    .line 35
    .line 36
    .line 37
    move-result-object v2

    .line 38
    invoke-virtual {p0, v2}, Laebi;->e([B)Z

    .line 39
    .line 40
    .line 41
    move-result v2
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 42
    if-nez v2, :cond_1

    .line 43
    .line 44
    if-eqz v0, :cond_1

    .line 45
    .line 46
    invoke-virtual {p0}, Laebi;->h()V

    .line 47
    .line 48
    .line 49
    invoke-virtual {p0}, Laebg;->c()V

    .line 50
    .line 51
    .line 52
    iget-object v0, p0, Laebi;->in:Ljava/io/InputStream;

    .line 53
    .line 54
    invoke-virtual {v0}, Ljava/io/InputStream;->reset()V

    .line 55
    .line 56
    .line 57
    :cond_1
    iget-wide v2, p0, Laebg;->a:J

    .line 58
    .line 59
    iget v0, p0, Laebi;->d:I

    .line 60
    .line 61
    int-to-long v4, v0

    .line 62
    rem-long/2addr v2, v4

    .line 63
    const-wide/16 v6, 0x0

    .line 64
    .line 65
    cmp-long v0, v2, v6

    .line 66
    .line 67
    if-lez v0, :cond_3

    .line 68
    .line 69
    iget-object v0, p0, Laebi;->in:Ljava/io/InputStream;

    .line 70
    .line 71
    sub-long/2addr v4, v2

    .line 72
    invoke-static {v0, v4, v5}, Lzzt;->d(Ljava/io/InputStream;J)J

    .line 73
    .line 74
    .line 75
    move-result-wide v2

    .line 76
    invoke-virtual {p0, v2, v3}, Laebg;->b(J)V

    .line 77
    .line 78
    .line 79
    goto :goto_0

    .line 80
    :catchall_0
    move-exception v1

    .line 81
    if-eqz v0, :cond_2

    .line 82
    .line 83
    invoke-virtual {p0}, Laebi;->h()V

    .line 84
    .line 85
    .line 86
    invoke-virtual {p0}, Laebg;->c()V

    .line 87
    .line 88
    .line 89
    iget-object p0, p0, Laebi;->in:Ljava/io/InputStream;

    .line 90
    .line 91
    invoke-virtual {p0}, Ljava/io/InputStream;->reset()V

    .line 92
    .line 93
    .line 94
    :cond_2
    throw v1

    .line 95
    :cond_3
    :goto_0
    return-object v1

    .line 96
    :cond_4
    return-object v0
.end method


# virtual methods
.method public final available()I
    .locals 4

    .line 1
    invoke-direct {p0}, Laebi;->m()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    const/4 p0, 0x0

    .line 8
    goto :goto_0

    .line 9
    :cond_0
    iget-object v0, p0, Laebi;->j:Laebh;

    .line 10
    .line 11
    invoke-virtual {v0}, Laebh;->a()J

    .line 12
    .line 13
    .line 14
    move-result-wide v0

    .line 15
    iget-wide v2, p0, Laebi;->g:J

    .line 16
    .line 17
    sub-long/2addr v0, v2

    .line 18
    const-wide/32 v2, 0x7fffffff

    .line 19
    .line 20
    .line 21
    cmp-long p0, v0, v2

    .line 22
    .line 23
    if-lez p0, :cond_1

    .line 24
    .line 25
    const p0, 0x7fffffff

    .line 26
    .line 27
    .line 28
    goto :goto_0

    .line 29
    :cond_1
    long-to-int p0, v0

    .line 30
    :goto_0
    return p0
.end method

.method public final close()V
    .locals 2

    .line 1
    iget-object v0, p0, Laebi;->h:Ljava/util/List;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 10
    .line 11
    .line 12
    move-result v1

    .line 13
    if-eqz v1, :cond_0

    .line 14
    .line 15
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 16
    .line 17
    .line 18
    move-result-object v1

    .line 19
    check-cast v1, Ljava/io/InputStream;

    .line 20
    .line 21
    invoke-virtual {v1}, Ljava/io/InputStream;->close()V

    .line 22
    .line 23
    .line 24
    goto :goto_0

    .line 25
    :cond_0
    iget-object p0, p0, Laebi;->in:Ljava/io/InputStream;

    .line 26
    .line 27
    invoke-virtual {p0}, Ljava/io/InputStream;->close()V

    .line 28
    .line 29
    .line 30
    return-void
.end method

.method public final d()Laebh;
    .locals 22
    .annotation runtime Ljava/lang/Deprecated;
    .end annotation

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    const-string v7, "GNU.sparse.map"

    .line 4
    .line 5
    iget-boolean v1, v0, Laebi;->e:Z

    .line 6
    .line 7
    const/4 v8, 0x0

    .line 8
    if-nez v1, :cond_15

    .line 9
    .line 10
    iget-object v1, v0, Laebi;->j:Laebh;

    .line 11
    .line 12
    const-wide/16 v9, 0x200

    .line 13
    .line 14
    const-wide/16 v11, 0x0

    .line 15
    .line 16
    if-eqz v1, :cond_0

    .line 17
    .line 18
    const-wide v1, 0x7fffffffffffffffL

    .line 19
    .line 20
    .line 21
    .line 22
    .line 23
    invoke-static {v0, v1, v2}, Lzzt;->d(Ljava/io/InputStream;J)J

    .line 24
    .line 25
    .line 26
    invoke-direct {v0}, Laebi;->m()Z

    .line 27
    .line 28
    .line 29
    move-result v1

    .line 30
    if-nez v1, :cond_0

    .line 31
    .line 32
    iget-wide v1, v0, Laebi;->f:J

    .line 33
    .line 34
    cmp-long v3, v1, v11

    .line 35
    .line 36
    if-lez v3, :cond_0

    .line 37
    .line 38
    invoke-virtual {v0}, Laebi;->h()V

    .line 39
    .line 40
    .line 41
    const-wide/16 v3, 0x1ff

    .line 42
    .line 43
    and-long/2addr v1, v3

    .line 44
    cmp-long v1, v1, v11

    .line 45
    .line 46
    if-eqz v1, :cond_0

    .line 47
    .line 48
    iget-object v1, v0, Laebi;->in:Ljava/io/InputStream;

    .line 49
    .line 50
    invoke-virtual {v1}, Ljava/io/InputStream;->available()I

    .line 51
    .line 52
    .line 53
    move-result v1

    .line 54
    int-to-long v1, v1

    .line 55
    iget-wide v3, v0, Laebi;->f:J

    .line 56
    .line 57
    invoke-virtual {v0}, Laebi;->h()V

    .line 58
    .line 59
    .line 60
    div-long/2addr v3, v9

    .line 61
    invoke-virtual {v0}, Laebi;->h()V

    .line 62
    .line 63
    .line 64
    iget-wide v5, v0, Laebi;->f:J

    .line 65
    .line 66
    const-wide/16 v13, 0x1

    .line 67
    .line 68
    add-long/2addr v3, v13

    .line 69
    const/16 v13, 0x9

    .line 70
    .line 71
    shl-long/2addr v3, v13

    .line 72
    sub-long v5, v3, v5

    .line 73
    .line 74
    iget-object v3, v0, Laebi;->in:Ljava/io/InputStream;

    .line 75
    .line 76
    invoke-static {v3, v5, v6}, Lzzt;->d(Ljava/io/InputStream;J)J

    .line 77
    .line 78
    .line 79
    move-result-wide v3

    .line 80
    invoke-direct/range {v0 .. v6}, Laebi;->j(JJJ)J

    .line 81
    .line 82
    .line 83
    move-result-wide v1

    .line 84
    invoke-virtual {v0, v1, v2}, Laebg;->b(J)V

    .line 85
    .line 86
    .line 87
    :cond_0
    invoke-direct {v0}, Laebi;->n()[B

    .line 88
    .line 89
    .line 90
    move-result-object v1

    .line 91
    if-nez v1, :cond_1

    .line 92
    .line 93
    iput-object v8, v0, Laebi;->j:Laebh;

    .line 94
    .line 95
    return-object v8

    .line 96
    :cond_1
    :try_start_0
    new-instance v2, Laebh;

    .line 97
    .line 98
    iget-object v3, v0, Laebi;->l:Ljava/util/Map;

    .line 99
    .line 100
    iget-object v4, v0, Laebi;->k:Laebo;

    .line 101
    .line 102
    invoke-direct {v2, v3, v1, v4}, Laebh;-><init>(Ljava/util/Map;[BLaebo;)V

    .line 103
    .line 104
    .line 105
    iput-object v2, v0, Laebi;->j:Laebh;
    :try_end_0
    .catch Ljava/lang/IllegalArgumentException; {:try_start_0 .. :try_end_0} :catch_1

    .line 106
    .line 107
    iput-wide v11, v0, Laebi;->g:J

    .line 108
    .line 109
    iget-wide v3, v2, Laebh;->b:J

    .line 110
    .line 111
    iput-wide v3, v0, Laebi;->f:J

    .line 112
    .line 113
    iget-byte v1, v2, Laebh;->c:B

    .line 114
    .line 115
    const/16 v2, 0x4b

    .line 116
    .line 117
    if-ne v1, v2, :cond_2

    .line 118
    .line 119
    invoke-virtual {v0}, Laebi;->f()[B

    .line 120
    .line 121
    .line 122
    move-result-object v1

    .line 123
    if-eqz v1, :cond_15

    .line 124
    .line 125
    iget-object v2, v0, Laebi;->k:Laebo;

    .line 126
    .line 127
    invoke-interface {v2, v1}, Laebo;->a([B)Ljava/lang/String;

    .line 128
    .line 129
    .line 130
    :cond_2
    iget-object v1, v0, Laebi;->j:Laebh;

    .line 131
    .line 132
    iget-byte v1, v1, Laebh;->c:B

    .line 133
    .line 134
    const/16 v2, 0x4c

    .line 135
    .line 136
    if-ne v1, v2, :cond_3

    .line 137
    .line 138
    invoke-virtual {v0}, Laebi;->f()[B

    .line 139
    .line 140
    .line 141
    move-result-object v1

    .line 142
    if-eqz v1, :cond_15

    .line 143
    .line 144
    iget-object v2, v0, Laebi;->k:Laebo;

    .line 145
    .line 146
    invoke-interface {v2, v1}, Laebo;->a([B)Ljava/lang/String;

    .line 147
    .line 148
    .line 149
    move-result-object v1

    .line 150
    iget-object v2, v0, Laebi;->j:Laebh;

    .line 151
    .line 152
    invoke-virtual {v2, v1}, Laebh;->c(Ljava/lang/String;)V

    .line 153
    .line 154
    .line 155
    iget-object v2, v0, Laebi;->j:Laebh;

    .line 156
    .line 157
    invoke-virtual {v2}, Laebh;->d()Z

    .line 158
    .line 159
    .line 160
    move-result v2

    .line 161
    if-eqz v2, :cond_3

    .line 162
    .line 163
    const-string v2, "/"

    .line 164
    .line 165
    invoke-virtual {v1, v2}, Ljava/lang/String;->endsWith(Ljava/lang/String;)Z

    .line 166
    .line 167
    .line 168
    move-result v3

    .line 169
    if-nez v3, :cond_3

    .line 170
    .line 171
    iget-object v3, v0, Laebi;->j:Laebh;

    .line 172
    .line 173
    invoke-static {v1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 174
    .line 175
    .line 176
    move-result-object v1

    .line 177
    invoke-virtual {v1, v2}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 178
    .line 179
    .line 180
    move-result-object v1

    .line 181
    invoke-virtual {v3, v1}, Laebh;->c(Ljava/lang/String;)V

    .line 182
    .line 183
    .line 184
    :cond_3
    iget-object v1, v0, Laebi;->j:Laebh;

    .line 185
    .line 186
    invoke-virtual {v1}, Laebh;->e()Z

    .line 187
    .line 188
    .line 189
    move-result v1

    .line 190
    const-string v2, "Error detected parsing the pax header"

    .line 191
    .line 192
    if-eqz v1, :cond_4

    .line 193
    .line 194
    iget-object v1, v0, Laebi;->m:Ljava/util/List;

    .line 195
    .line 196
    iget-object v3, v0, Laebi;->l:Ljava/util/Map;

    .line 197
    .line 198
    iget-wide v4, v0, Laebi;->f:J

    .line 199
    .line 200
    invoke-static {v0, v1, v3, v4, v5}, Laebm;->e(Ljava/io/InputStream;Ljava/util/List;Ljava/util/Map;J)Ljava/util/Map;

    .line 201
    .line 202
    .line 203
    move-result-object v1

    .line 204
    iput-object v1, v0, Laebi;->l:Ljava/util/Map;

    .line 205
    .line 206
    invoke-virtual {v0}, Laebi;->d()Laebh;

    .line 207
    .line 208
    .line 209
    iget-object v1, v0, Laebi;->j:Laebh;

    .line 210
    .line 211
    if-nez v1, :cond_4

    .line 212
    .line 213
    new-instance v0, Ljava/io/IOException;

    .line 214
    .line 215
    invoke-direct {v0, v2}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 216
    .line 217
    .line 218
    throw v0

    .line 219
    :cond_4
    :try_start_1
    iget-object v1, v0, Laebi;->j:Laebh;

    .line 220
    .line 221
    invoke-virtual {v1}, Laebh;->g()Z

    .line 222
    .line 223
    .line 224
    move-result v1

    .line 225
    const/4 v3, 0x0

    .line 226
    if-eqz v1, :cond_10

    .line 227
    .line 228
    new-instance v1, Ljava/util/ArrayList;

    .line 229
    .line 230
    invoke-direct {v1}, Ljava/util/ArrayList;-><init>()V

    .line 231
    .line 232
    .line 233
    iget-object v4, v0, Laebi;->l:Ljava/util/Map;

    .line 234
    .line 235
    iget-wide v5, v0, Laebi;->f:J

    .line 236
    .line 237
    invoke-static {v0, v1, v4, v5, v6}, Laebm;->e(Ljava/io/InputStream;Ljava/util/List;Ljava/util/Map;J)Ljava/util/Map;

    .line 238
    .line 239
    .line 240
    move-result-object v4

    .line 241
    invoke-interface {v4, v7}, Ljava/util/Map;->containsKey(Ljava/lang/Object;)Z

    .line 242
    .line 243
    .line 244
    move-result v5

    .line 245
    const/4 v6, 0x1

    .line 246
    if-eqz v5, :cond_9

    .line 247
    .line 248
    new-instance v1, Ljava/util/ArrayList;

    .line 249
    .line 250
    invoke-interface {v4, v7}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 251
    .line 252
    .line 253
    move-result-object v5

    .line 254
    check-cast v5, Ljava/lang/String;

    .line 255
    .line 256
    new-instance v7, Ljava/util/ArrayList;

    .line 257
    .line 258
    invoke-direct {v7}, Ljava/util/ArrayList;-><init>()V

    .line 259
    .line 260
    .line 261
    const-string v8, ","

    .line 262
    .line 263
    invoke-virtual {v5, v8}, Ljava/lang/String;->split(Ljava/lang/String;)[Ljava/lang/String;

    .line 264
    .line 265
    .line 266
    move-result-object v5

    .line 267
    array-length v8, v5

    .line 268
    and-int/2addr v8, v6

    .line 269
    if-eq v8, v6, :cond_8

    .line 270
    .line 271
    move v8, v3

    .line 272
    :goto_0
    array-length v13, v5

    .line 273
    if-ge v8, v13, :cond_7

    .line 274
    .line 275
    aget-object v13, v5, v8

    .line 276
    .line 277
    invoke-static {v13}, Lzzv;->Y(Ljava/lang/String;)J

    .line 278
    .line 279
    .line 280
    move-result-wide v13

    .line 281
    cmp-long v15, v13, v11

    .line 282
    .line 283
    if-ltz v15, :cond_6

    .line 284
    .line 285
    add-int/lit8 v15, v8, 0x1

    .line 286
    .line 287
    aget-object v15, v5, v15

    .line 288
    .line 289
    move-wide/from16 v16, v9

    .line 290
    .line 291
    invoke-static {v15}, Lzzv;->Y(Ljava/lang/String;)J

    .line 292
    .line 293
    .line 294
    move-result-wide v9

    .line 295
    cmp-long v15, v9, v11

    .line 296
    .line 297
    if-ltz v15, :cond_5

    .line 298
    .line 299
    new-instance v15, Laebk;

    .line 300
    .line 301
    invoke-direct {v15, v13, v14, v9, v10}, Laebk;-><init>(JJ)V

    .line 302
    .line 303
    .line 304
    invoke-interface {v7, v15}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 305
    .line 306
    .line 307
    add-int/lit8 v8, v8, 0x2

    .line 308
    .line 309
    move-wide/from16 v9, v16

    .line 310
    .line 311
    goto :goto_0

    .line 312
    :cond_5
    new-instance v0, Ljava/io/IOException;

    .line 313
    .line 314
    const-string v1, "Corrupted TAR archive. Sparse struct numbytes contains negative value"

    .line 315
    .line 316
    invoke-direct {v0, v1}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 317
    .line 318
    .line 319
    throw v0

    .line 320
    :cond_6
    new-instance v0, Ljava/io/IOException;

    .line 321
    .line 322
    const-string v1, "Corrupted TAR archive. Sparse struct offset contains negative value"

    .line 323
    .line 324
    invoke-direct {v0, v1}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 325
    .line 326
    .line 327
    throw v0

    .line 328
    :cond_7
    move-wide/from16 v16, v9

    .line 329
    .line 330
    invoke-static {v7}, Lj$/util/DesugarCollections;->unmodifiableList(Ljava/util/List;)Ljava/util/List;

    .line 331
    .line 332
    .line 333
    move-result-object v5

    .line 334
    invoke-direct {v1, v5}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

    .line 335
    .line 336
    .line 337
    goto :goto_1

    .line 338
    :cond_8
    new-instance v0, Ljava/io/IOException;

    .line 339
    .line 340
    const-string v1, "Corrupted TAR archive. Bad format in GNU.sparse.map PAX Header"

    .line 341
    .line 342
    invoke-direct {v0, v1}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 343
    .line 344
    .line 345
    throw v0

    .line 346
    :cond_9
    move-wide/from16 v16, v9

    .line 347
    .line 348
    :goto_1
    invoke-virtual {v0}, Laebi;->d()Laebh;

    .line 349
    .line 350
    .line 351
    iget-object v5, v0, Laebi;->j:Laebh;

    .line 352
    .line 353
    if-eqz v5, :cond_f

    .line 354
    .line 355
    invoke-direct {v0, v4, v1}, Laebi;->k(Ljava/util/Map;Ljava/util/List;)V

    .line 356
    .line 357
    .line 358
    iget-object v1, v0, Laebi;->j:Laebh;

    .line 359
    .line 360
    iget-boolean v1, v1, Laebh;->h:Z

    .line 361
    .line 362
    if-eqz v1, :cond_e

    .line 363
    .line 364
    iget-object v1, v0, Laebi;->in:Ljava/io/InputStream;

    .line 365
    .line 366
    invoke-virtual {v0}, Laebi;->h()V

    .line 367
    .line 368
    .line 369
    new-instance v4, Ljava/util/ArrayList;

    .line 370
    .line 371
    invoke-direct {v4}, Ljava/util/ArrayList;-><init>()V

    .line 372
    .line 373
    .line 374
    invoke-static {v1}, Laebm;->g(Ljava/io/InputStream;)[J

    .line 375
    .line 376
    .line 377
    move-result-object v5

    .line 378
    aget-wide v7, v5, v3

    .line 379
    .line 380
    cmp-long v9, v7, v11

    .line 381
    .line 382
    if-ltz v9, :cond_d

    .line 383
    .line 384
    aget-wide v9, v5, v6

    .line 385
    .line 386
    :goto_2
    cmp-long v5, v7, v11

    .line 387
    .line 388
    const-wide/16 v13, -0x1

    .line 389
    .line 390
    add-long/2addr v7, v13

    .line 391
    if-lez v5, :cond_c

    .line 392
    .line 393
    invoke-static {v1}, Laebm;->g(Ljava/io/InputStream;)[J

    .line 394
    .line 395
    .line 396
    move-result-object v5

    .line 397
    aget-wide v13, v5, v3

    .line 398
    .line 399
    cmp-long v15, v13, v11

    .line 400
    .line 401
    if-ltz v15, :cond_b

    .line 402
    .line 403
    aget-wide v18, v5, v6

    .line 404
    .line 405
    add-long v9, v9, v18

    .line 406
    .line 407
    invoke-static {v1}, Laebm;->g(Ljava/io/InputStream;)[J

    .line 408
    .line 409
    .line 410
    move-result-object v5

    .line 411
    move v15, v6

    .line 412
    move-wide/from16 v18, v7

    .line 413
    .line 414
    aget-wide v6, v5, v3

    .line 415
    .line 416
    cmp-long v8, v6, v11

    .line 417
    .line 418
    if-ltz v8, :cond_a

    .line 419
    .line 420
    aget-wide v20, v5, v15

    .line 421
    .line 422
    add-long v9, v9, v20

    .line 423
    .line 424
    new-instance v5, Laebk;

    .line 425
    .line 426
    invoke-direct {v5, v13, v14, v6, v7}, Laebk;-><init>(JJ)V

    .line 427
    .line 428
    .line 429
    invoke-interface {v4, v5}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 430
    .line 431
    .line 432
    move v6, v15

    .line 433
    move-wide/from16 v7, v18

    .line 434
    .line 435
    goto :goto_2

    .line 436
    :cond_a
    new-instance v0, Ljava/io/IOException;

    .line 437
    .line 438
    const-string v1, "Corrupted TAR archive. Sparse header block numbytes contains negative value"

    .line 439
    .line 440
    invoke-direct {v0, v1}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 441
    .line 442
    .line 443
    throw v0

    .line 444
    :cond_b
    new-instance v0, Ljava/io/IOException;

    .line 445
    .line 446
    const-string v1, "Corrupted TAR archive. Sparse header block offset contains negative value"

    .line 447
    .line 448
    invoke-direct {v0, v1}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 449
    .line 450
    .line 451
    throw v0

    .line 452
    :cond_c
    rem-long v9, v9, v16

    .line 453
    .line 454
    sub-long v9, v16, v9

    .line 455
    .line 456
    invoke-static {v1, v9, v10}, Lzzt;->d(Ljava/io/InputStream;J)J

    .line 457
    .line 458
    .line 459
    iget-object v1, v0, Laebi;->j:Laebh;

    .line 460
    .line 461
    iput-object v4, v1, Laebh;->d:Ljava/util/List;

    .line 462
    .line 463
    goto :goto_3

    .line 464
    :cond_d
    new-instance v0, Ljava/io/IOException;

    .line 465
    .line 466
    const-string v1, "Corrupted TAR archive. Negative value in sparse headers block"

    .line 467
    .line 468
    invoke-direct {v0, v1}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 469
    .line 470
    .line 471
    throw v0

    .line 472
    :cond_e
    :goto_3
    invoke-direct {v0}, Laebi;->l()V

    .line 473
    .line 474
    .line 475
    goto :goto_4

    .line 476
    :cond_f
    new-instance v0, Ljava/io/IOException;

    .line 477
    .line 478
    const-string v1, "premature end of tar archive. Didn\'t find any entry after PAX header."

    .line 479
    .line 480
    invoke-direct {v0, v1}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 481
    .line 482
    .line 483
    throw v0

    .line 484
    :cond_10
    iget-object v1, v0, Laebi;->l:Ljava/util/Map;

    .line 485
    .line 486
    invoke-interface {v1}, Ljava/util/Map;->isEmpty()Z

    .line 487
    .line 488
    .line 489
    move-result v1

    .line 490
    if-nez v1, :cond_11

    .line 491
    .line 492
    iget-object v1, v0, Laebi;->l:Ljava/util/Map;

    .line 493
    .line 494
    iget-object v4, v0, Laebi;->m:Ljava/util/List;

    .line 495
    .line 496
    invoke-direct {v0, v1, v4}, Laebi;->k(Ljava/util/Map;Ljava/util/List;)V
    :try_end_1
    .catch Ljava/lang/NumberFormatException; {:try_start_1 .. :try_end_1} :catch_0

    .line 497
    .line 498
    .line 499
    :cond_11
    :goto_4
    iget-object v1, v0, Laebi;->j:Laebh;

    .line 500
    .line 501
    invoke-virtual {v1}, Laebh;->f()Z

    .line 502
    .line 503
    .line 504
    move-result v1

    .line 505
    if-eqz v1, :cond_14

    .line 506
    .line 507
    iget-object v1, v0, Laebi;->j:Laebh;

    .line 508
    .line 509
    iget-boolean v1, v1, Laebh;->e:Z

    .line 510
    .line 511
    if-eqz v1, :cond_13

    .line 512
    .line 513
    :goto_5
    invoke-direct {v0}, Laebi;->n()[B

    .line 514
    .line 515
    .line 516
    move-result-object v1

    .line 517
    if-eqz v1, :cond_12

    .line 518
    .line 519
    new-instance v2, Ljava/util/ArrayList;

    .line 520
    .line 521
    const/16 v4, 0x15

    .line 522
    .line 523
    invoke-static {v1, v3, v4}, Laebm;->d([BII)Ljava/util/List;

    .line 524
    .line 525
    .line 526
    move-result-object v4

    .line 527
    invoke-direct {v2, v4}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

    .line 528
    .line 529
    .line 530
    const/16 v4, 0x1f8

    .line 531
    .line 532
    invoke-static {v1, v4}, Laebm;->f([BI)Z

    .line 533
    .line 534
    .line 535
    move-result v1

    .line 536
    iget-object v4, v0, Laebi;->j:Laebh;

    .line 537
    .line 538
    iget-object v4, v4, Laebh;->d:Ljava/util/List;

    .line 539
    .line 540
    invoke-interface {v4, v2}, Ljava/util/List;->addAll(Ljava/util/Collection;)Z

    .line 541
    .line 542
    .line 543
    if-eqz v1, :cond_13

    .line 544
    .line 545
    goto :goto_5

    .line 546
    :cond_12
    new-instance v0, Ljava/io/IOException;

    .line 547
    .line 548
    const-string v1, "premature end of tar archive. Didn\'t find extended_header after header with extended flag."

    .line 549
    .line 550
    invoke-direct {v0, v1}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 551
    .line 552
    .line 553
    throw v0

    .line 554
    :cond_13
    invoke-direct {v0}, Laebi;->l()V

    .line 555
    .line 556
    .line 557
    :cond_14
    iget-object v8, v0, Laebi;->j:Laebh;

    .line 558
    .line 559
    iget-wide v1, v8, Laebh;->b:J

    .line 560
    .line 561
    iput-wide v1, v0, Laebi;->f:J

    .line 562
    .line 563
    :cond_15
    return-object v8

    .line 564
    :catch_0
    move-exception v0

    .line 565
    new-instance v1, Ljava/io/IOException;

    .line 566
    .line 567
    invoke-direct {v1, v2, v0}, Ljava/io/IOException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 568
    .line 569
    .line 570
    throw v1

    .line 571
    :catch_1
    move-exception v0

    .line 572
    new-instance v1, Ljava/io/IOException;

    .line 573
    .line 574
    const-string v2, "Error detected parsing the header"

    .line 575
    .line 576
    invoke-direct {v1, v2, v0}, Ljava/io/IOException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 577
    .line 578
    .line 579
    throw v1
.end method

.method protected final e([B)Z
    .locals 2

    .line 1
    if-eqz p1, :cond_0

    .line 2
    .line 3
    invoke-virtual {p0}, Laebi;->h()V

    .line 4
    .line 5
    .line 6
    const/4 p0, 0x0

    .line 7
    move v0, p0

    .line 8
    :goto_0
    const/16 v1, 0x200

    .line 9
    .line 10
    if-ge v0, v1, :cond_0

    .line 11
    .line 12
    aget-byte v1, p1, v0

    .line 13
    .line 14
    if-nez v1, :cond_1

    .line 15
    .line 16
    add-int/lit8 v0, v0, 0x1

    .line 17
    .line 18
    goto :goto_0

    .line 19
    :cond_0
    const/4 p0, 0x1

    .line 20
    :cond_1
    return p0
.end method

.method protected final f()[B
    .locals 4

    .line 1
    new-instance v0, Ljava/io/ByteArrayOutputStream;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/io/ByteArrayOutputStream;-><init>()V

    .line 4
    .line 5
    .line 6
    :goto_0
    iget-object v1, p0, Laebi;->b:[B

    .line 7
    .line 8
    invoke-virtual {p0, v1}, Laebi;->read([B)I

    .line 9
    .line 10
    .line 11
    move-result v2

    .line 12
    if-ltz v2, :cond_0

    .line 13
    .line 14
    const/4 v3, 0x0

    .line 15
    invoke-virtual {v0, v1, v3, v2}, Ljava/io/ByteArrayOutputStream;->write([BII)V

    .line 16
    .line 17
    .line 18
    goto :goto_0

    .line 19
    :cond_0
    invoke-virtual {p0}, Laebi;->d()Laebh;

    .line 20
    .line 21
    .line 22
    iget-object p0, p0, Laebi;->j:Laebh;

    .line 23
    .line 24
    if-nez p0, :cond_1

    .line 25
    .line 26
    const/4 p0, 0x0

    .line 27
    return-object p0

    .line 28
    :cond_1
    invoke-virtual {v0}, Ljava/io/ByteArrayOutputStream;->toByteArray()[B

    .line 29
    .line 30
    .line 31
    move-result-object p0

    .line 32
    array-length v0, p0

    .line 33
    move v1, v0

    .line 34
    :goto_1
    if-lez v1, :cond_2

    .line 35
    .line 36
    add-int/lit8 v2, v1, -0x1

    .line 37
    .line 38
    aget-byte v3, p0, v2

    .line 39
    .line 40
    if-nez v3, :cond_2

    .line 41
    .line 42
    move v1, v2

    .line 43
    goto :goto_1

    .line 44
    :cond_2
    if-eq v1, v0, :cond_3

    .line 45
    .line 46
    invoke-static {p0, v1}, Ljava/util/Arrays;->copyOf([BI)[B

    .line 47
    .line 48
    .line 49
    move-result-object p0

    .line 50
    return-object p0

    .line 51
    :cond_3
    return-object p0
.end method

.method protected final g()[B
    .locals 6

    .line 1
    iget-object v0, p0, Laebi;->in:Ljava/io/InputStream;

    .line 2
    .line 3
    iget-object v1, p0, Laebi;->c:[B

    .line 4
    .line 5
    array-length v2, v1

    .line 6
    const/4 v2, 0x0

    .line 7
    const/16 v3, 0x200

    .line 8
    .line 9
    invoke-static {v1, v2, v3}, Laebt;->a([BII)V

    .line 10
    .line 11
    .line 12
    move v2, v3

    .line 13
    :goto_0
    if-lez v2, :cond_0

    .line 14
    .line 15
    rsub-int v4, v2, 0x200

    .line 16
    .line 17
    invoke-virtual {v0, v1, v4, v2}, Ljava/io/InputStream;->read([BII)I

    .line 18
    .line 19
    .line 20
    move-result v4

    .line 21
    const/4 v5, -0x1

    .line 22
    if-eq v4, v5, :cond_0

    .line 23
    .line 24
    sub-int/2addr v2, v4

    .line 25
    goto :goto_0

    .line 26
    :cond_0
    rsub-int v0, v2, 0x200

    .line 27
    .line 28
    invoke-virtual {p0, v0}, Laebg;->a(I)V

    .line 29
    .line 30
    .line 31
    invoke-virtual {p0}, Laebi;->h()V

    .line 32
    .line 33
    .line 34
    if-eq v0, v3, :cond_1

    .line 35
    .line 36
    const/4 p0, 0x0

    .line 37
    return-object p0

    .line 38
    :cond_1
    return-object v1
.end method

.method public final h()V
    .locals 0

    .line 1
    iget-object p0, p0, Laebi;->c:[B

    .line 2
    .line 3
    array-length p0, p0

    .line 4
    return-void
.end method

.method public final declared-synchronized mark(I)V
    .locals 0

    .line 1
    monitor-enter p0

    .line 2
    monitor-exit p0

    .line 3
    return-void
.end method

.method public final markSupported()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public final read([BII)I
    .locals 6

    .line 1
    if-eqz p3, :cond_4

    .line 2
    .line 3
    iget-boolean v0, p0, Laebi;->e:Z

    .line 4
    .line 5
    const/4 v1, -0x1

    .line 6
    if-nez v0, :cond_5

    .line 7
    .line 8
    invoke-direct {p0}, Laebi;->m()Z

    .line 9
    .line 10
    .line 11
    move-result v0

    .line 12
    if-nez v0, :cond_5

    .line 13
    .line 14
    iget-object v0, p0, Laebi;->j:Laebh;

    .line 15
    .line 16
    if-eqz v0, :cond_3

    .line 17
    .line 18
    iget-wide v2, p0, Laebi;->g:J

    .line 19
    .line 20
    invoke-virtual {v0}, Laebh;->a()J

    .line 21
    .line 22
    .line 23
    move-result-wide v4

    .line 24
    cmp-long v0, v2, v4

    .line 25
    .line 26
    if-gez v0, :cond_5

    .line 27
    .line 28
    invoke-virtual {p0}, Laebi;->available()I

    .line 29
    .line 30
    .line 31
    move-result v0

    .line 32
    invoke-static {p3, v0}, Ljava/lang/Math;->min(II)I

    .line 33
    .line 34
    .line 35
    move-result p3

    .line 36
    iget-object v0, p0, Laebi;->j:Laebh;

    .line 37
    .line 38
    invoke-virtual {v0}, Laebh;->h()Z

    .line 39
    .line 40
    .line 41
    move-result v0

    .line 42
    if-eqz v0, :cond_0

    .line 43
    .line 44
    invoke-direct {p0, p1, p2, p3}, Laebi;->i([BII)I

    .line 45
    .line 46
    .line 47
    move-result p1

    .line 48
    goto :goto_0

    .line 49
    :cond_0
    iget-object v0, p0, Laebi;->in:Ljava/io/InputStream;

    .line 50
    .line 51
    invoke-virtual {v0, p1, p2, p3}, Ljava/io/InputStream;->read([BII)I

    .line 52
    .line 53
    .line 54
    move-result p1

    .line 55
    :goto_0
    if-ne p1, v1, :cond_2

    .line 56
    .line 57
    if-gtz p3, :cond_1

    .line 58
    .line 59
    const/4 p2, 0x1

    .line 60
    iput-boolean p2, p0, Laebi;->e:Z

    .line 61
    .line 62
    goto :goto_1

    .line 63
    :cond_1
    new-instance p0, Ljava/io/IOException;

    .line 64
    .line 65
    const-string p1, "Truncated TAR archive"

    .line 66
    .line 67
    invoke-direct {p0, p1}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 68
    .line 69
    .line 70
    throw p0

    .line 71
    :cond_2
    invoke-virtual {p0, p1}, Laebg;->a(I)V

    .line 72
    .line 73
    .line 74
    iget-wide p2, p0, Laebi;->g:J

    .line 75
    .line 76
    int-to-long v0, p1

    .line 77
    add-long/2addr p2, v0

    .line 78
    iput-wide p2, p0, Laebi;->g:J

    .line 79
    .line 80
    :goto_1
    move v1, p1

    .line 81
    goto :goto_2

    .line 82
    :cond_3
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 83
    .line 84
    const-string p1, "No current tar entry"

    .line 85
    .line 86
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 87
    .line 88
    .line 89
    throw p0

    .line 90
    :cond_4
    const/4 v1, 0x0

    .line 91
    :cond_5
    :goto_2
    return v1
.end method

.method public final declared-synchronized reset()V
    .locals 0

    .line 1
    monitor-enter p0

    .line 2
    monitor-exit p0

    .line 3
    return-void
.end method

.method public final skip(J)J
    .locals 9

    .line 1
    const-wide/16 v0, 0x0

    .line 2
    .line 3
    cmp-long v2, p1, v0

    .line 4
    .line 5
    if-lez v2, :cond_4

    .line 6
    .line 7
    invoke-direct {p0}, Laebi;->m()Z

    .line 8
    .line 9
    .line 10
    move-result v2

    .line 11
    if-nez v2, :cond_4

    .line 12
    .line 13
    iget-object v2, p0, Laebi;->in:Ljava/io/InputStream;

    .line 14
    .line 15
    invoke-virtual {v2}, Ljava/io/InputStream;->available()I

    .line 16
    .line 17
    .line 18
    move-result v2

    .line 19
    int-to-long v3, v2

    .line 20
    iget-object v2, p0, Laebi;->j:Laebh;

    .line 21
    .line 22
    invoke-virtual {v2}, Laebh;->a()J

    .line 23
    .line 24
    .line 25
    move-result-wide v5

    .line 26
    iget-wide v7, p0, Laebi;->g:J

    .line 27
    .line 28
    sub-long/2addr v5, v7

    .line 29
    invoke-static {p1, p2, v5, v6}, Ljava/lang/Math;->min(JJ)J

    .line 30
    .line 31
    .line 32
    move-result-wide v7

    .line 33
    iget-object p1, p0, Laebi;->j:Laebh;

    .line 34
    .line 35
    invoke-virtual {p1}, Laebh;->h()Z

    .line 36
    .line 37
    .line 38
    move-result p1

    .line 39
    if-nez p1, :cond_0

    .line 40
    .line 41
    iget-object p1, p0, Laebi;->in:Ljava/io/InputStream;

    .line 42
    .line 43
    invoke-static {p1, v7, v8}, Lzzt;->d(Ljava/io/InputStream;J)J

    .line 44
    .line 45
    .line 46
    move-result-wide v5

    .line 47
    move-object v2, p0

    .line 48
    invoke-direct/range {v2 .. v8}, Laebi;->j(JJJ)J

    .line 49
    .line 50
    .line 51
    move-result-wide p0

    .line 52
    move-wide v0, p0

    .line 53
    goto :goto_1

    .line 54
    :cond_0
    move-object v2, p0

    .line 55
    iget-object p0, v2, Laebi;->h:Ljava/util/List;

    .line 56
    .line 57
    if-eqz p0, :cond_2

    .line 58
    .line 59
    invoke-interface {p0}, Ljava/util/List;->isEmpty()Z

    .line 60
    .line 61
    .line 62
    move-result p0

    .line 63
    if-nez p0, :cond_2

    .line 64
    .line 65
    :goto_0
    cmp-long p0, v0, v7

    .line 66
    .line 67
    if-gez p0, :cond_3

    .line 68
    .line 69
    iget p0, v2, Laebi;->i:I

    .line 70
    .line 71
    iget-object p1, v2, Laebi;->h:Ljava/util/List;

    .line 72
    .line 73
    invoke-interface {p1}, Ljava/util/List;->size()I

    .line 74
    .line 75
    .line 76
    move-result p1

    .line 77
    if-ge p0, p1, :cond_3

    .line 78
    .line 79
    iget-object p0, v2, Laebi;->h:Ljava/util/List;

    .line 80
    .line 81
    iget p1, v2, Laebi;->i:I

    .line 82
    .line 83
    invoke-interface {p0, p1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 84
    .line 85
    .line 86
    move-result-object p0

    .line 87
    check-cast p0, Ljava/io/InputStream;

    .line 88
    .line 89
    sub-long p1, v7, v0

    .line 90
    .line 91
    invoke-virtual {p0, p1, p2}, Ljava/io/InputStream;->skip(J)J

    .line 92
    .line 93
    .line 94
    move-result-wide p0

    .line 95
    add-long/2addr v0, p0

    .line 96
    cmp-long p0, v0, v7

    .line 97
    .line 98
    if-gez p0, :cond_1

    .line 99
    .line 100
    iget p0, v2, Laebi;->i:I

    .line 101
    .line 102
    add-int/lit8 p0, p0, 0x1

    .line 103
    .line 104
    iput p0, v2, Laebi;->i:I

    .line 105
    .line 106
    :cond_1
    goto :goto_0

    .line 107
    :cond_2
    iget-object p0, v2, Laebi;->in:Ljava/io/InputStream;

    .line 108
    .line 109
    invoke-virtual {p0, v7, v8}, Ljava/io/InputStream;->skip(J)J

    .line 110
    .line 111
    .line 112
    move-result-wide v0

    .line 113
    :cond_3
    :goto_1
    invoke-virtual {v2, v0, v1}, Laebg;->b(J)V

    .line 114
    .line 115
    .line 116
    iget-wide p0, v2, Laebi;->g:J

    .line 117
    .line 118
    add-long/2addr p0, v0

    .line 119
    iput-wide p0, v2, Laebi;->g:J

    .line 120
    .line 121
    :cond_4
    return-wide v0
.end method
