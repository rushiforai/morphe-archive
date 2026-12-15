.class abstract Lacfe;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Lacoc;

.field private final b:Lacej;

.field private final c:I

.field private d:Z

.field private e:Ljava/io/InputStream;

.field private f:Ljava/util/Queue;

.field private g:Z

.field private h:I

.field private i:I

.field private j:I

.field private k:I


# direct methods
.method public constructor <init>(Lacej;ILacoc;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x1

    .line 5
    iput v0, p0, Lacfe;->k:I

    .line 6
    .line 7
    iput-object p1, p0, Lacfe;->b:Lacej;

    .line 8
    .line 9
    iput p2, p0, Lacfe;->c:I

    .line 10
    .line 11
    iput-object p3, p0, Lacfe;->a:Lacoc;

    .line 12
    .line 13
    return-void
.end method


# virtual methods
.method protected abstract a(Landroid/os/Parcel;)I
.end method

.method final c(Ljava/io/InputStream;)V
    .locals 1

    .line 1
    invoke-virtual {p0}, Lacfe;->d()V

    .line 2
    .line 3
    .line 4
    iget-object v0, p0, Lacfe;->f:Ljava/util/Queue;

    .line 5
    .line 6
    if-eqz v0, :cond_0

    .line 7
    .line 8
    invoke-interface {v0, p1}, Ljava/util/Queue;->add(Ljava/lang/Object;)Z

    .line 9
    .line 10
    .line 11
    goto :goto_0

    .line 12
    :cond_0
    iget-object v0, p0, Lacfe;->e:Ljava/io/InputStream;

    .line 13
    .line 14
    if-nez v0, :cond_1

    .line 15
    .line 16
    iput-object p1, p0, Lacfe;->e:Ljava/io/InputStream;

    .line 17
    .line 18
    goto :goto_0

    .line 19
    :cond_1
    new-instance v0, Lj$/util/concurrent/ConcurrentLinkedQueue;

    .line 20
    .line 21
    invoke-direct {v0}, Lj$/util/concurrent/ConcurrentLinkedQueue;-><init>()V

    .line 22
    .line 23
    .line 24
    iput-object v0, p0, Lacfe;->f:Ljava/util/Queue;

    .line 25
    .line 26
    invoke-interface {v0, p1}, Ljava/util/Queue;->add(Ljava/lang/Object;)Z

    .line 27
    .line 28
    .line 29
    :goto_0
    return-void
.end method

.method protected final d()V
    .locals 1

    .line 1
    const/4 v0, 0x1

    .line 2
    iput-boolean v0, p0, Lacfe;->d:Z

    .line 3
    .line 4
    return-void
.end method

.method protected final e()V
    .locals 1

    .line 1
    const/4 v0, 0x1

    .line 2
    iput-boolean v0, p0, Lacfe;->g:Z

    .line 3
    .line 4
    return-void
.end method

.method final f()V
    .locals 9

    .line 1
    :goto_0
    iget v0, p0, Lacfe;->k:I

    .line 2
    .line 3
    add-int/lit8 v1, v0, -0x1

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    if-eqz v0, :cond_13

    .line 7
    .line 8
    const/4 v0, 0x2

    .line 9
    const/4 v3, 0x1

    .line 10
    if-eqz v1, :cond_1

    .line 11
    .line 12
    if-eq v1, v3, :cond_0

    .line 13
    .line 14
    if-ne v1, v0, :cond_12

    .line 15
    .line 16
    iget-boolean v1, p0, Lacfe;->g:Z

    .line 17
    .line 18
    if-nez v1, :cond_2

    .line 19
    .line 20
    return-void

    .line 21
    :cond_0
    invoke-virtual {p0}, Lacfe;->h()Z

    .line 22
    .line 23
    .line 24
    move-result v1

    .line 25
    if-nez v1, :cond_2

    .line 26
    .line 27
    iget-boolean v1, p0, Lacfe;->g:Z

    .line 28
    .line 29
    if-nez v1, :cond_2

    .line 30
    .line 31
    return-void

    .line 32
    :cond_1
    iget-boolean v1, p0, Lacfe;->d:Z

    .line 33
    .line 34
    if-eqz v1, :cond_12

    .line 35
    .line 36
    :cond_2
    invoke-virtual {p0}, Lacfe;->g()Z

    .line 37
    .line 38
    .line 39
    move-result v1

    .line 40
    if-eqz v1, :cond_12

    .line 41
    .line 42
    :try_start_0
    invoke-static {}, Lacff;->c()Lacff;

    .line 43
    .line 44
    .line 45
    move-result-object v1
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_0
    .catch Lacdh; {:try_start_0 .. :try_end_0} :catch_1

    .line 46
    :try_start_1
    invoke-virtual {v1}, Lacff;->a()Landroid/os/Parcel;

    .line 47
    .line 48
    .line 49
    move-result-object v4

    .line 50
    const/4 v5, 0x0

    .line 51
    invoke-virtual {v4, v5}, Landroid/os/Parcel;->writeInt(I)V

    .line 52
    .line 53
    .line 54
    invoke-virtual {v1}, Lacff;->a()Landroid/os/Parcel;

    .line 55
    .line 56
    .line 57
    move-result-object v4

    .line 58
    iget v6, p0, Lacfe;->h:I

    .line 59
    .line 60
    add-int/lit8 v7, v6, 0x1

    .line 61
    .line 62
    iput v7, p0, Lacfe;->h:I

    .line 63
    .line 64
    invoke-virtual {v4, v6}, Landroid/os/Parcel;->writeInt(I)V

    .line 65
    .line 66
    .line 67
    iget v4, p0, Lacfe;->k:I

    .line 68
    .line 69
    add-int/lit8 v6, v4, -0x1

    .line 70
    .line 71
    if-eqz v4, :cond_11

    .line 72
    .line 73
    if-eqz v6, :cond_4

    .line 74
    .line 75
    if-eq v6, v3, :cond_3

    .line 76
    .line 77
    if-eq v6, v0, :cond_e

    .line 78
    .line 79
    new-instance v0, Ljava/lang/AssertionError;

    .line 80
    .line 81
    invoke-direct {v0}, Ljava/lang/AssertionError;-><init>()V

    .line 82
    .line 83
    .line 84
    throw v0

    .line 85
    :cond_3
    move v4, v5

    .line 86
    goto :goto_1

    .line 87
    :cond_4
    invoke-virtual {v1}, Lacff;->a()Landroid/os/Parcel;

    .line 88
    .line 89
    .line 90
    move-result-object v4

    .line 91
    invoke-virtual {p0, v4}, Lacfe;->a(Landroid/os/Parcel;)I

    .line 92
    .line 93
    .line 94
    move-result v4

    .line 95
    or-int/2addr v4, v3

    .line 96
    invoke-virtual {p0, v0}, Lacfe;->i(I)V

    .line 97
    .line 98
    .line 99
    invoke-virtual {p0}, Lacfe;->h()Z

    .line 100
    .line 101
    .line 102
    move-result v0

    .line 103
    if-nez v0, :cond_5

    .line 104
    .line 105
    iget-boolean v0, p0, Lacfe;->g:Z

    .line 106
    .line 107
    if-eqz v0, :cond_10

    .line 108
    .line 109
    :cond_5
    :goto_1
    iget v0, p0, Lacfe;->i:I

    .line 110
    .line 111
    if-nez v0, :cond_6

    .line 112
    .line 113
    iget-object v0, p0, Lacfe;->e:Ljava/io/InputStream;

    .line 114
    .line 115
    goto :goto_2

    .line 116
    :cond_6
    iget-object v0, p0, Lacfe;->f:Ljava/util/Queue;

    .line 117
    .line 118
    if-eqz v0, :cond_7

    .line 119
    .line 120
    invoke-interface {v0}, Ljava/util/Queue;->peek()Ljava/lang/Object;

    .line 121
    .line 122
    .line 123
    move-result-object v0

    .line 124
    check-cast v0, Ljava/io/InputStream;

    .line 125
    .line 126
    goto :goto_2

    .line 127
    :cond_7
    move-object v0, v2

    .line 128
    :goto_2
    if-eqz v0, :cond_d

    .line 129
    .line 130
    or-int/lit8 v4, v4, 0x2

    .line 131
    .line 132
    invoke-virtual {v1}, Lacff;->a()Landroid/os/Parcel;

    .line 133
    .line 134
    .line 135
    move-result-object v6

    .line 136
    instance-of v7, v0, Lacfg;

    .line 137
    .line 138
    if-eqz v7, :cond_8

    .line 139
    .line 140
    move-object v3, v0

    .line 141
    check-cast v3, Lacfg;

    .line 142
    .line 143
    invoke-virtual {v3, v6}, Lacfg;->a(Landroid/os/Parcel;)I

    .line 144
    .line 145
    .line 146
    move-result v3

    .line 147
    iput v3, p0, Lacfe;->j:I

    .line 148
    .line 149
    const/16 v3, 0x40

    .line 150
    .line 151
    move v6, v3

    .line 152
    move v3, v5

    .line 153
    goto :goto_5

    .line 154
    :cond_8
    invoke-static {}, Lacel;->b()[B

    .line 155
    .line 156
    .line 157
    move-result-object v7
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 158
    :try_start_2
    invoke-virtual {v0, v7}, Ljava/io/InputStream;->read([B)I

    .line 159
    .line 160
    .line 161
    move-result v8

    .line 162
    if-gtz v8, :cond_9

    .line 163
    .line 164
    invoke-virtual {v6, v5}, Landroid/os/Parcel;->writeInt(I)V

    .line 165
    .line 166
    .line 167
    goto :goto_3

    .line 168
    :cond_9
    invoke-virtual {v6, v8}, Landroid/os/Parcel;->writeInt(I)V

    .line 169
    .line 170
    .line 171
    invoke-virtual {v6, v7, v5, v8}, Landroid/os/Parcel;->writeByteArray([BII)V

    .line 172
    .line 173
    .line 174
    iget v6, p0, Lacfe;->j:I

    .line 175
    .line 176
    add-int/2addr v6, v8

    .line 177
    iput v6, p0, Lacfe;->j:I

    .line 178
    .line 179
    array-length v6, v7
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 180
    if-ne v8, v6, :cond_a

    .line 181
    .line 182
    const/16 v6, 0x80

    .line 183
    .line 184
    goto :goto_4

    .line 185
    :cond_a
    :goto_3
    move v3, v5

    .line 186
    move v6, v3

    .line 187
    :goto_4
    :try_start_3
    invoke-static {v7}, Lacel;->a([B)V

    .line 188
    .line 189
    .line 190
    :goto_5
    if-nez v3, :cond_c

    .line 191
    .line 192
    invoke-virtual {v0}, Ljava/io/InputStream;->close()V

    .line 193
    .line 194
    .line 195
    iget v0, p0, Lacfe;->i:I

    .line 196
    .line 197
    add-int/lit8 v3, v0, 0x1

    .line 198
    .line 199
    iput v3, p0, Lacfe;->i:I

    .line 200
    .line 201
    if-lez v0, :cond_b

    .line 202
    .line 203
    iget-object v0, p0, Lacfe;->f:Ljava/util/Queue;

    .line 204
    .line 205
    invoke-static {v0}, Lwcs;->bA(Ljava/lang/Object;)V

    .line 206
    .line 207
    .line 208
    invoke-interface {v0}, Ljava/util/Queue;->poll()Ljava/lang/Object;

    .line 209
    .line 210
    .line 211
    :cond_b
    iget-object v0, p0, Lacfe;->a:Lacoc;

    .line 212
    .line 213
    invoke-static {v0}, Lacoc;->g(Lacoc;)V

    .line 214
    .line 215
    .line 216
    invoke-static {v0}, Lacoc;->g(Lacoc;)V

    .line 217
    .line 218
    .line 219
    iput v5, p0, Lacfe;->j:I

    .line 220
    .line 221
    :cond_c
    or-int/2addr v4, v6

    .line 222
    goto :goto_6

    .line 223
    :catchall_0
    move-exception v0

    .line 224
    invoke-static {v7}, Lacel;->a([B)V

    .line 225
    .line 226
    .line 227
    throw v0

    .line 228
    :cond_d
    iget-boolean v0, p0, Lacfe;->g:Z

    .line 229
    .line 230
    invoke-static {v0}, Lwcs;->bt(Z)V

    .line 231
    .line 232
    .line 233
    :goto_6
    move v5, v4

    .line 234
    iget-boolean v0, p0, Lacfe;->g:Z

    .line 235
    .line 236
    if-eqz v0, :cond_f

    .line 237
    .line 238
    invoke-virtual {p0}, Lacfe;->h()Z

    .line 239
    .line 240
    .line 241
    move-result v0

    .line 242
    if-nez v0, :cond_f

    .line 243
    .line 244
    const/4 v0, 0x3

    .line 245
    invoke-virtual {p0, v0}, Lacfe;->i(I)V

    .line 246
    .line 247
    .line 248
    :cond_e
    invoke-virtual {v1}, Lacff;->a()Landroid/os/Parcel;

    .line 249
    .line 250
    .line 251
    const/4 v0, 0x4

    .line 252
    or-int/lit8 v4, v5, 0x4

    .line 253
    .line 254
    invoke-virtual {p0, v0}, Lacfe;->i(I)V

    .line 255
    .line 256
    .line 257
    goto :goto_7

    .line 258
    :cond_f
    move v4, v5

    .line 259
    :cond_10
    :goto_7
    invoke-virtual {v1}, Lacff;->a()Landroid/os/Parcel;

    .line 260
    .line 261
    .line 262
    move-result-object v0

    .line 263
    invoke-static {v0, v4}, Lacfm;->b(Landroid/os/Parcel;I)V

    .line 264
    .line 265
    .line 266
    invoke-virtual {v1}, Lacff;->a()Landroid/os/Parcel;

    .line 267
    .line 268
    .line 269
    move-result-object v0

    .line 270
    invoke-virtual {v0}, Landroid/os/Parcel;->dataSize()I

    .line 271
    .line 272
    .line 273
    move-result v0

    .line 274
    iget-object v3, p0, Lacfe;->b:Lacej;

    .line 275
    .line 276
    iget v4, p0, Lacfe;->c:I

    .line 277
    .line 278
    invoke-virtual {v3, v4, v1}, Lacej;->v(ILacff;)V

    .line 279
    .line 280
    .line 281
    iget-object v3, p0, Lacfe;->a:Lacoc;

    .line 282
    .line 283
    int-to-long v4, v0

    .line 284
    invoke-virtual {v3, v4, v5}, Lacoc;->c(J)V

    .line 285
    .line 286
    .line 287
    invoke-static {v3}, Lacoc;->g(Lacoc;)V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 288
    .line 289
    .line 290
    :try_start_4
    invoke-virtual {v1}, Lacff;->close()V
    :try_end_4
    .catch Ljava/io/IOException; {:try_start_4 .. :try_end_4} :catch_0
    .catch Lacdh; {:try_start_4 .. :try_end_4} :catch_1

    .line 291
    .line 292
    .line 293
    goto/16 :goto_0

    .line 294
    .line 295
    :cond_11
    :try_start_5
    throw v2
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_1

    .line 296
    :catchall_1
    move-exception v0

    .line 297
    :try_start_6
    invoke-virtual {v1}, Lacff;->close()V
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_2

    .line 298
    .line 299
    .line 300
    goto :goto_8

    .line 301
    :catchall_2
    move-exception v1

    .line 302
    :try_start_7
    invoke-virtual {v0, v1}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 303
    .line 304
    .line 305
    :goto_8
    throw v0
    :try_end_7
    .catch Ljava/io/IOException; {:try_start_7 .. :try_end_7} :catch_0
    .catch Lacdh; {:try_start_7 .. :try_end_7} :catch_1

    .line 306
    :catch_0
    move-exception v0

    .line 307
    :try_start_8
    sget-object v1, Lacdg;->k:Lacdg;

    .line 308
    .line 309
    invoke-virtual {v1, v0}, Lacdg;->d(Ljava/lang/Throwable;)Lacdg;

    .line 310
    .line 311
    .line 312
    move-result-object v0

    .line 313
    new-instance v1, Lacdh;

    .line 314
    .line 315
    invoke-direct {v1, v0, v2}, Lacdh;-><init>(Lacdg;Lacca;)V

    .line 316
    .line 317
    .line 318
    throw v1
    :try_end_8
    .catch Lacdh; {:try_start_8 .. :try_end_8} :catch_1

    .line 319
    :catch_1
    move-exception v0

    .line 320
    const/4 v1, 0x5

    .line 321
    invoke-virtual {p0, v1}, Lacfe;->i(I)V

    .line 322
    .line 323
    .line 324
    throw v0

    .line 325
    :cond_12
    return-void

    .line 326
    :cond_13
    throw v2
.end method

.method final g()Z
    .locals 0

    .line 1
    iget-object p0, p0, Lacfe;->b:Lacej;

    .line 2
    .line 3
    invoke-virtual {p0}, Lacej;->x()Z

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method

.method protected final h()Z
    .locals 3

    .line 1
    iget-object v0, p0, Lacfe;->f:Ljava/util/Queue;

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    const/4 v2, 0x0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    invoke-interface {v0}, Ljava/util/Queue;->isEmpty()Z

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    if-nez p0, :cond_1

    .line 12
    .line 13
    goto :goto_0

    .line 14
    :cond_0
    iget-object v0, p0, Lacfe;->e:Ljava/io/InputStream;

    .line 15
    .line 16
    if-eqz v0, :cond_1

    .line 17
    .line 18
    iget p0, p0, Lacfe;->i:I

    .line 19
    .line 20
    if-eqz p0, :cond_2

    .line 21
    .line 22
    :cond_1
    move v1, v2

    .line 23
    :cond_2
    :goto_0
    return v1
.end method

.method public final i(I)V
    .locals 5

    .line 1
    iget v0, p0, Lacfe;->k:I

    .line 2
    .line 3
    add-int/lit8 v1, p1, -0x1

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    const/4 v3, 0x1

    .line 7
    if-eq v1, v3, :cond_3

    .line 8
    .line 9
    const/4 v4, 0x2

    .line 10
    if-eq v1, v4, :cond_1

    .line 11
    .line 12
    const/4 v4, 0x3

    .line 13
    if-ne v1, v4, :cond_5

    .line 14
    .line 15
    if-ne v0, v4, :cond_0

    .line 16
    .line 17
    move v2, v3

    .line 18
    :cond_0
    invoke-static {v2}, Lwcs;->bt(Z)V

    .line 19
    .line 20
    .line 21
    goto :goto_0

    .line 22
    :cond_1
    if-ne v0, v4, :cond_2

    .line 23
    .line 24
    move v2, v3

    .line 25
    :cond_2
    invoke-static {v2}, Lwcs;->bt(Z)V

    .line 26
    .line 27
    .line 28
    goto :goto_0

    .line 29
    :cond_3
    if-ne v0, v3, :cond_4

    .line 30
    .line 31
    move v2, v3

    .line 32
    :cond_4
    invoke-static {v2}, Lwcs;->bt(Z)V

    .line 33
    .line 34
    .line 35
    :cond_5
    :goto_0
    iput p1, p0, Lacfe;->k:I

    .line 36
    .line 37
    return-void
.end method

.method public final declared-synchronized toString()Ljava/lang/String;
    .locals 4

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    invoke-virtual {p0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 3
    .line 4
    .line 5
    move-result-object v0

    .line 6
    invoke-virtual {v0}, Ljava/lang/Class;->getSimpleName()Ljava/lang/String;

    .line 7
    .line 8
    .line 9
    move-result-object v0

    .line 10
    iget v1, p0, Lacfe;->k:I

    .line 11
    .line 12
    const/4 v2, 0x1

    .line 13
    if-eq v1, v2, :cond_4

    .line 14
    .line 15
    const/4 v2, 0x2

    .line 16
    if-eq v1, v2, :cond_3

    .line 17
    .line 18
    const/4 v2, 0x3

    .line 19
    if-eq v1, v2, :cond_2

    .line 20
    .line 21
    const/4 v2, 0x4

    .line 22
    if-eq v1, v2, :cond_1

    .line 23
    .line 24
    const/4 v2, 0x5

    .line 25
    if-eq v1, v2, :cond_0

    .line 26
    .line 27
    const-string v1, "null"

    .line 28
    .line 29
    goto :goto_0

    .line 30
    :cond_0
    const-string v1, "CLOSED"

    .line 31
    .line 32
    goto :goto_0

    .line 33
    :cond_1
    const-string v1, "SUFFIX_SENT"

    .line 34
    .line 35
    goto :goto_0

    .line 36
    :cond_2
    const-string v1, "ALL_MESSAGES_SENT"

    .line 37
    .line 38
    goto :goto_0

    .line 39
    :cond_3
    const-string v1, "PREFIX_SENT"

    .line 40
    .line 41
    goto :goto_0

    .line 42
    :cond_4
    const-string v1, "INITIAL"

    .line 43
    .line 44
    :goto_0
    iget v2, p0, Lacfe;->i:I

    .line 45
    .line 46
    new-instance v3, Ljava/lang/StringBuilder;

    .line 47
    .line 48
    invoke-direct {v3}, Ljava/lang/StringBuilder;-><init>()V

    .line 49
    .line 50
    .line 51
    invoke-virtual {v3, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 52
    .line 53
    .line 54
    const-string v0, "[S="

    .line 55
    .line 56
    invoke-virtual {v3, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 57
    .line 58
    .line 59
    invoke-virtual {v3, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 60
    .line 61
    .line 62
    const-string v0, "/NDM="

    .line 63
    .line 64
    invoke-virtual {v3, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 65
    .line 66
    .line 67
    invoke-virtual {v3, v2}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 68
    .line 69
    .line 70
    const/16 v0, 0x5d

    .line 71
    .line 72
    invoke-virtual {v3, v0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 73
    .line 74
    .line 75
    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 76
    .line 77
    .line 78
    move-result-object v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 79
    monitor-exit p0

    .line 80
    return-object v0

    .line 81
    :goto_1
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 82
    throw v0

    .line 83
    :catchall_0
    move-exception v0

    .line 84
    goto :goto_1
.end method
