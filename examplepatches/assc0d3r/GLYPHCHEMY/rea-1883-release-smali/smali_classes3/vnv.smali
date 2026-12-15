.class public final Lvnv;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lvmj;


# instance fields
.field private final synthetic $cid:I


# direct methods
.method public constructor <init>(I)V
    .locals 0

    .line 1
    iput p1, p0, Lvnv;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final synthetic a(Lvon;)Ljava/lang/Object;
    .locals 8

    .line 1
    iget p0, p0, Lvnv;->$cid:I

    .line 2
    .line 3
    if-eqz p0, :cond_c

    .line 4
    .line 5
    const/4 v0, 0x0

    .line 6
    const/4 v1, 0x1

    .line 7
    if-eq p0, v1, :cond_a

    .line 8
    .line 9
    const/4 v2, 0x2

    .line 10
    if-eq p0, v2, :cond_9

    .line 11
    .line 12
    const/4 v2, 0x3

    .line 13
    const/4 v3, 0x0

    .line 14
    const-wide/16 v4, 0x0

    .line 15
    .line 16
    if-eq p0, v2, :cond_3

    .line 17
    .line 18
    new-instance p0, Ljava/util/ArrayDeque;

    .line 19
    .line 20
    invoke-direct {p0}, Ljava/util/ArrayDeque;-><init>()V

    .line 21
    .line 22
    .line 23
    iget-object v2, p1, Lvon;->e:Ljava/lang/Object;

    .line 24
    .line 25
    check-cast v2, Landroid/net/Uri;

    .line 26
    .line 27
    invoke-virtual {v2}, Landroid/net/Uri;->buildUpon()Landroid/net/Uri$Builder;

    .line 28
    .line 29
    .line 30
    move-result-object v2

    .line 31
    invoke-virtual {v2, v0}, Landroid/net/Uri$Builder;->fragment(Ljava/lang/String;)Landroid/net/Uri$Builder;

    .line 32
    .line 33
    .line 34
    move-result-object v0

    .line 35
    invoke-virtual {v0}, Landroid/net/Uri$Builder;->build()Landroid/net/Uri;

    .line 36
    .line 37
    .line 38
    move-result-object v0

    .line 39
    iget-object p1, p1, Lvon;->a:Ljava/lang/Object;

    .line 40
    .line 41
    check-cast p1, Lysr;

    .line 42
    .line 43
    invoke-virtual {p1, v0}, Lysr;->h(Landroid/net/Uri;)Ljava/lang/Iterable;

    .line 44
    .line 45
    .line 46
    move-result-object v0

    .line 47
    invoke-static {p0, v0}, Lwcs;->aD(Ljava/util/Collection;Ljava/lang/Iterable;)Z

    .line 48
    .line 49
    .line 50
    :goto_0
    invoke-interface {p0}, Ljava/util/Deque;->isEmpty()Z

    .line 51
    .line 52
    .line 53
    move-result v0

    .line 54
    if-nez v0, :cond_2

    .line 55
    .line 56
    invoke-interface {p0}, Ljava/util/Deque;->remove()Ljava/lang/Object;

    .line 57
    .line 58
    .line 59
    move-result-object v0

    .line 60
    check-cast v0, Landroid/net/Uri;

    .line 61
    .line 62
    invoke-virtual {p1, v0}, Lysr;->o(Landroid/net/Uri;)Z

    .line 63
    .line 64
    .line 65
    move-result v2

    .line 66
    if-eqz v2, :cond_0

    .line 67
    .line 68
    invoke-virtual {p1, v0}, Lysr;->h(Landroid/net/Uri;)Ljava/lang/Iterable;

    .line 69
    .line 70
    .line 71
    move-result-object v0

    .line 72
    invoke-static {p0, v0}, Lwcs;->aD(Ljava/util/Collection;Ljava/lang/Iterable;)Z

    .line 73
    .line 74
    .line 75
    goto :goto_1

    .line 76
    :cond_0
    invoke-virtual {p1, v0}, Lysr;->n(Landroid/net/Uri;)Z

    .line 77
    .line 78
    .line 79
    move-result v2

    .line 80
    if-eqz v2, :cond_1

    .line 81
    .line 82
    invoke-virtual {p1, v0}, Lysr;->g(Landroid/net/Uri;)J

    .line 83
    .line 84
    .line 85
    move-result-wide v6

    .line 86
    add-long/2addr v4, v6

    .line 87
    :goto_1
    goto :goto_0

    .line 88
    :cond_1
    new-instance p0, Ljava/io/FileNotFoundException;

    .line 89
    .line 90
    new-array p1, v1, [Ljava/lang/Object;

    .line 91
    .line 92
    aput-object v0, p1, v3

    .line 93
    .line 94
    const-string v0, "Child %s could not be opened"

    .line 95
    .line 96
    invoke-static {v0, p1}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 97
    .line 98
    .line 99
    move-result-object p1

    .line 100
    invoke-direct {p0, p1}, Ljava/io/FileNotFoundException;-><init>(Ljava/lang/String;)V

    .line 101
    .line 102
    .line 103
    throw p0

    .line 104
    :cond_2
    invoke-static {v4, v5}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 105
    .line 106
    .line 107
    move-result-object v0

    .line 108
    return-object v0

    .line 109
    :cond_3
    new-instance p0, Lvny;

    .line 110
    .line 111
    invoke-direct {p0}, Lvny;-><init>()V

    .line 112
    .line 113
    .line 114
    invoke-virtual {p0, p1}, Lvny;->c(Lvon;)Ljava/io/InputStream;

    .line 115
    .line 116
    .line 117
    move-result-object p0

    .line 118
    :try_start_0
    instance-of v2, p0, Lvmz;

    .line 119
    .line 120
    if-eqz v2, :cond_4

    .line 121
    .line 122
    move-object v0, p0

    .line 123
    check-cast v0, Lvmz;

    .line 124
    .line 125
    invoke-interface {v0}, Lvmz;->a()Ljava/lang/Long;

    .line 126
    .line 127
    .line 128
    move-result-object v0

    .line 129
    :cond_4
    if-nez v0, :cond_5

    .line 130
    .line 131
    invoke-virtual {p1}, Lvon;->c()Z

    .line 132
    .line 133
    .line 134
    move-result v2
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 135
    if-nez v2, :cond_5

    .line 136
    .line 137
    :try_start_1
    iget-object v2, p1, Lvon;->a:Ljava/lang/Object;

    .line 138
    .line 139
    iget-object p1, p1, Lvon;->e:Ljava/lang/Object;

    .line 140
    .line 141
    check-cast p1, Landroid/net/Uri;

    .line 142
    .line 143
    check-cast v2, Lysr;

    .line 144
    .line 145
    invoke-virtual {v2, p1}, Lysr;->g(Landroid/net/Uri;)J

    .line 146
    .line 147
    .line 148
    move-result-wide v6

    .line 149
    cmp-long p1, v6, v4

    .line 150
    .line 151
    if-lez p1, :cond_5

    .line 152
    .line 153
    invoke-static {v6, v7}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 154
    .line 155
    .line 156
    move-result-object v0
    :try_end_1
    .catch Lvna; {:try_start_1 .. :try_end_1} :catch_0
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 157
    :catch_0
    :cond_5
    if-nez v0, :cond_6

    .line 158
    .line 159
    :try_start_2
    invoke-static {p0}, Lxns;->e(Ljava/io/InputStream;)[B

    .line 160
    .line 161
    .line 162
    move-result-object p1

    .line 163
    goto :goto_2

    .line 164
    :cond_6
    invoke-virtual {v0}, Ljava/lang/Long;->longValue()J

    .line 165
    .line 166
    .line 167
    move-result-wide v4

    .line 168
    long-to-int p1, v4

    .line 169
    const-string v0, "Out of range: %s"

    .line 170
    .line 171
    int-to-long v6, p1

    .line 172
    cmp-long v2, v6, v4

    .line 173
    .line 174
    if-eqz v2, :cond_7

    .line 175
    .line 176
    move v1, v3

    .line 177
    :cond_7
    invoke-static {v1, v0, v4, v5}, Lwcs;->bl(ZLjava/lang/String;J)V

    .line 178
    .line 179
    .line 180
    new-array p1, p1, [B

    .line 181
    .line 182
    invoke-static {p0, p1}, Lxns;->c(Ljava/io/InputStream;[B)V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 183
    .line 184
    .line 185
    :goto_2
    move-object v0, p1

    .line 186
    if-eqz p0, :cond_d

    .line 187
    .line 188
    invoke-virtual {p0}, Ljava/io/InputStream;->close()V

    .line 189
    .line 190
    .line 191
    goto :goto_5

    .line 192
    :catchall_0
    move-exception v0

    .line 193
    move-object p1, v0

    .line 194
    if-eqz p0, :cond_8

    .line 195
    .line 196
    :try_start_3
    invoke-virtual {p0}, Ljava/io/InputStream;->close()V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 197
    .line 198
    .line 199
    goto :goto_3

    .line 200
    :catchall_1
    move-exception v0

    .line 201
    move-object p0, v0

    .line 202
    invoke-virtual {p1, p0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 203
    .line 204
    .line 205
    :cond_8
    :goto_3
    throw p1

    .line 206
    :cond_9
    new-instance p0, Lvnw;

    .line 207
    .line 208
    invoke-direct {p0}, Lvnw;-><init>()V

    .line 209
    .line 210
    .line 211
    invoke-virtual {p0}, Lvnw;->b()V

    .line 212
    .line 213
    .line 214
    invoke-virtual {p0, p1}, Lvnw;->c(Lvon;)Ljava/io/File;

    .line 215
    .line 216
    .line 217
    move-result-object p0

    .line 218
    invoke-static {p0}, Lxku;->J(Ljava/io/File;)V

    .line 219
    .line 220
    .line 221
    new-instance v0, Ljava/io/RandomAccessFile;

    .line 222
    .line 223
    const-string p1, "rw"

    .line 224
    .line 225
    invoke-direct {v0, p0, p1}, Ljava/io/RandomAccessFile;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 226
    .line 227
    .line 228
    goto :goto_5

    .line 229
    :cond_a
    new-instance p0, Lvnw;

    .line 230
    .line 231
    invoke-direct {p0}, Lvnw;-><init>()V

    .line 232
    .line 233
    .line 234
    invoke-virtual {p0}, Lvnw;->b()V

    .line 235
    .line 236
    .line 237
    iget-object v1, p1, Lvon;->a:Ljava/lang/Object;

    .line 238
    .line 239
    iget-object p1, p1, Lvon;->f:Ljava/lang/Object;

    .line 240
    .line 241
    check-cast p1, Landroid/net/Uri;

    .line 242
    .line 243
    check-cast v1, Lysr;

    .line 244
    .line 245
    invoke-virtual {v1, p1, p0}, Lysr;->i(Landroid/net/Uri;Lvmj;)Ljava/lang/Object;

    .line 246
    .line 247
    .line 248
    move-result-object p0

    .line 249
    check-cast p0, Ljava/io/File;

    .line 250
    .line 251
    const/high16 p1, 0x30000000

    .line 252
    .line 253
    invoke-static {p0, p1}, Landroid/os/ParcelFileDescriptor;->open(Ljava/io/File;I)Landroid/os/ParcelFileDescriptor;

    .line 254
    .line 255
    .line 256
    move-result-object p0

    .line 257
    :try_start_4
    invoke-virtual {p0}, Landroid/os/ParcelFileDescriptor;->getFd()I
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_2

    .line 258
    .line 259
    .line 260
    if-eqz p0, :cond_d

    .line 261
    .line 262
    invoke-virtual {p0}, Landroid/os/ParcelFileDescriptor;->close()V

    .line 263
    .line 264
    .line 265
    goto :goto_5

    .line 266
    :catchall_2
    move-exception v0

    .line 267
    move-object p1, v0

    .line 268
    if-eqz p0, :cond_b

    .line 269
    .line 270
    :try_start_5
    invoke-virtual {p0}, Landroid/os/ParcelFileDescriptor;->close()V
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_3

    .line 271
    .line 272
    .line 273
    goto :goto_4

    .line 274
    :catchall_3
    move-exception v0

    .line 275
    move-object p0, v0

    .line 276
    invoke-virtual {p1, p0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 277
    .line 278
    .line 279
    :cond_b
    :goto_4
    throw p1

    .line 280
    :cond_c
    new-instance p0, Lvny;

    .line 281
    .line 282
    invoke-direct {p0}, Lvny;-><init>()V

    .line 283
    .line 284
    .line 285
    invoke-virtual {p0, p1}, Lvny;->c(Lvon;)Ljava/io/InputStream;

    .line 286
    .line 287
    .line 288
    move-result-object p0

    .line 289
    :try_start_6
    instance-of v0, p0, Lvmt;

    .line 290
    .line 291
    if-eqz v0, :cond_e

    .line 292
    .line 293
    move-object p1, p0

    .line 294
    check-cast p1, Lvmt;

    .line 295
    .line 296
    invoke-interface {p1}, Lvmt;->b()Ljava/nio/channels/FileChannel;

    .line 297
    .line 298
    .line 299
    move-result-object v0

    .line 300
    sget-object v1, Ljava/nio/channels/FileChannel$MapMode;->READ_ONLY:Ljava/nio/channels/FileChannel$MapMode;

    .line 301
    .line 302
    invoke-virtual {v0}, Ljava/nio/channels/FileChannel;->size()J

    .line 303
    .line 304
    .line 305
    move-result-wide v4

    .line 306
    const-wide/16 v2, 0x0

    .line 307
    .line 308
    invoke-virtual/range {v0 .. v5}, Ljava/nio/channels/FileChannel;->map(Ljava/nio/channels/FileChannel$MapMode;JJ)Ljava/nio/MappedByteBuffer;

    .line 309
    .line 310
    .line 311
    move-result-object v0
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_4

    .line 312
    if-eqz p0, :cond_d

    .line 313
    .line 314
    invoke-virtual {p0}, Ljava/io/InputStream;->close()V

    .line 315
    .line 316
    .line 317
    :cond_d
    :goto_5
    return-object v0

    .line 318
    :cond_e
    :try_start_7
    new-instance v0, Lvna;

    .line 319
    .line 320
    iget-object p1, p1, Lvon;->e:Ljava/lang/Object;

    .line 321
    .line 322
    const-string v1, "URI not convertible to FileChannel for mapping: "

    .line 323
    .line 324
    invoke-static {p1, v1}, Ldkc;->f(Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/String;

    .line 325
    .line 326
    .line 327
    move-result-object p1

    .line 328
    invoke-direct {v0, p1}, Lvna;-><init>(Ljava/lang/String;)V

    .line 329
    .line 330
    .line 331
    throw v0
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_4

    .line 332
    :catchall_4
    move-exception v0

    .line 333
    move-object p1, v0

    .line 334
    if-eqz p0, :cond_f

    .line 335
    .line 336
    :try_start_8
    invoke-virtual {p0}, Ljava/io/InputStream;->close()V
    :try_end_8
    .catchall {:try_start_8 .. :try_end_8} :catchall_5

    .line 337
    .line 338
    .line 339
    goto :goto_6

    .line 340
    :catchall_5
    move-exception v0

    .line 341
    move-object p0, v0

    .line 342
    invoke-virtual {p1, p0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 343
    .line 344
    .line 345
    :cond_f
    :goto_6
    throw p1
.end method
