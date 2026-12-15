.class public final Lcjv;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lcld;
.implements Lchj;


# instance fields
.field public a:Lchi;

.field private final b:Landroid/content/Context;

.field private final c:Ljava/io/File;

.field private final d:Ljava/util/concurrent/Callable;

.field private final e:I

.field private final f:Lcld;

.field private g:Z


# direct methods
.method public constructor <init>(Landroid/content/Context;Ljava/io/File;Ljava/util/concurrent/Callable;ILcld;)V
    .locals 1

    .line 1
    if-nez p1, :cond_0

    .line 2
    .line 3
    const-string v0, "context"

    .line 4
    .line 5
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 9
    .line 10
    .line 11
    iput-object p1, p0, Lcjv;->b:Landroid/content/Context;

    .line 12
    .line 13
    iput-object p2, p0, Lcjv;->c:Ljava/io/File;

    .line 14
    .line 15
    iput-object p3, p0, Lcjv;->d:Ljava/util/concurrent/Callable;

    .line 16
    .line 17
    iput p4, p0, Lcjv;->e:I

    .line 18
    .line 19
    iput-object p5, p0, Lcjv;->f:Lcld;

    .line 20
    .line 21
    return-void
.end method

.method private final e(Ljava/io/File;)V
    .locals 8

    .line 1
    iget-object v0, p0, Lcjv;->c:Ljava/io/File;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    new-instance v1, Ljava/io/FileInputStream;

    .line 6
    .line 7
    invoke-direct {v1, v0}, Ljava/io/FileInputStream;-><init>(Ljava/io/File;)V

    .line 8
    .line 9
    .line 10
    invoke-virtual {v1}, Ljava/io/FileInputStream;->getChannel()Ljava/nio/channels/FileChannel;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    invoke-static {v0}, Lj$/nio/channels/DesugarChannels;->convertMaybeLegacyFileChannelFromLibrary(Ljava/nio/channels/FileChannel;)Ljava/nio/channels/FileChannel;

    .line 15
    .line 16
    .line 17
    move-result-object v0

    .line 18
    const-string v1, "getChannel(...)"

    .line 19
    .line 20
    invoke-static {v0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 21
    .line 22
    .line 23
    goto :goto_0

    .line 24
    :cond_0
    iget-object v0, p0, Lcjv;->d:Ljava/util/concurrent/Callable;

    .line 25
    .line 26
    if-eqz v0, :cond_c

    .line 27
    .line 28
    :try_start_0
    invoke-interface {v0}, Ljava/util/concurrent/Callable;->call()Ljava/lang/Object;

    .line 29
    .line 30
    .line 31
    move-result-object v0

    .line 32
    check-cast v0, Ljava/io/InputStream;
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_1

    .line 33
    .line 34
    invoke-static {v0}, Ljava/nio/channels/Channels;->newChannel(Ljava/io/InputStream;)Ljava/nio/channels/ReadableByteChannel;

    .line 35
    .line 36
    .line 37
    move-result-object v0

    .line 38
    const-string v1, "newChannel(...)"

    .line 39
    .line 40
    invoke-static {v0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 41
    .line 42
    .line 43
    :goto_0
    move-object v2, v0

    .line 44
    iget-object v0, p0, Lcjv;->b:Landroid/content/Context;

    .line 45
    .line 46
    const-string v1, ".tmp"

    .line 47
    .line 48
    invoke-virtual {v0}, Landroid/content/Context;->getCacheDir()Ljava/io/File;

    .line 49
    .line 50
    .line 51
    move-result-object v0

    .line 52
    const-string v3, "room-copy-helper"

    .line 53
    .line 54
    invoke-static {v3, v1, v0}, Ljava/io/File;->createTempFile(Ljava/lang/String;Ljava/lang/String;Ljava/io/File;)Ljava/io/File;

    .line 55
    .line 56
    .line 57
    move-result-object v0

    .line 58
    invoke-virtual {v0}, Ljava/io/File;->deleteOnExit()V

    .line 59
    .line 60
    .line 61
    new-instance v1, Ljava/io/FileOutputStream;

    .line 62
    .line 63
    invoke-direct {v1, v0}, Ljava/io/FileOutputStream;-><init>(Ljava/io/File;)V

    .line 64
    .line 65
    .line 66
    invoke-virtual {v1}, Ljava/io/FileOutputStream;->getChannel()Ljava/nio/channels/FileChannel;

    .line 67
    .line 68
    .line 69
    move-result-object v1

    .line 70
    invoke-static {v1}, Lj$/nio/channels/DesugarChannels;->convertMaybeLegacyFileChannelFromLibrary(Ljava/nio/channels/FileChannel;)Ljava/nio/channels/FileChannel;

    .line 71
    .line 72
    .line 73
    move-result-object v1

    .line 74
    if-nez v1, :cond_1

    .line 75
    .line 76
    invoke-static {}, Lacyo;->g()V

    .line 77
    .line 78
    .line 79
    :cond_1
    if-nez v2, :cond_2

    .line 80
    .line 81
    const-string v3, "input"

    .line 82
    .line 83
    invoke-static {v3}, Lacyo;->i(Ljava/lang/String;)V

    .line 84
    .line 85
    .line 86
    :cond_2
    if-nez v1, :cond_3

    .line 87
    .line 88
    const-string v3, "output"

    .line 89
    .line 90
    invoke-static {v3}, Lacyo;->i(Ljava/lang/String;)V

    .line 91
    .line 92
    .line 93
    :cond_3
    const-wide/16 v3, 0x0

    .line 94
    .line 95
    const-wide v5, 0x7fffffffffffffffL

    .line 96
    .line 97
    .line 98
    .line 99
    .line 100
    :try_start_1
    invoke-virtual/range {v1 .. v6}, Ljava/nio/channels/FileChannel;->transferFrom(Ljava/nio/channels/ReadableByteChannel;JJ)J

    .line 101
    .line 102
    .line 103
    const/4 v3, 0x0

    .line 104
    invoke-virtual {v1, v3}, Ljava/nio/channels/FileChannel;->force(Z)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_3

    .line 105
    .line 106
    .line 107
    invoke-interface {v2}, Ljava/nio/channels/ReadableByteChannel;->close()V

    .line 108
    .line 109
    .line 110
    invoke-virtual {v1}, Ljava/nio/channels/FileChannel;->close()V

    .line 111
    .line 112
    .line 113
    invoke-virtual {p1}, Ljava/io/File;->getParentFile()Ljava/io/File;

    .line 114
    .line 115
    .line 116
    move-result-object v1

    .line 117
    if-eqz v1, :cond_4

    .line 118
    .line 119
    invoke-virtual {v1}, Ljava/io/File;->exists()Z

    .line 120
    .line 121
    .line 122
    move-result v2

    .line 123
    if-nez v2, :cond_4

    .line 124
    .line 125
    invoke-virtual {v1}, Ljava/io/File;->mkdirs()Z

    .line 126
    .line 127
    .line 128
    move-result v1

    .line 129
    if-nez v1, :cond_4

    .line 130
    .line 131
    new-instance p0, Ljava/io/IOException;

    .line 132
    .line 133
    invoke-virtual {p1}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    .line 134
    .line 135
    .line 136
    move-result-object p1

    .line 137
    invoke-static {p1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 138
    .line 139
    .line 140
    move-result-object p1

    .line 141
    const-string v0, "Failed to create directories for "

    .line 142
    .line 143
    invoke-virtual {v0, p1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 144
    .line 145
    .line 146
    move-result-object p1

    .line 147
    invoke-direct {p0, p1}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 148
    .line 149
    .line 150
    throw p0

    .line 151
    :cond_4
    if-nez v0, :cond_5

    .line 152
    .line 153
    invoke-static {}, Lacyo;->g()V

    .line 154
    .line 155
    .line 156
    :cond_5
    iget-object v1, p0, Lcjv;->a:Lchi;

    .line 157
    .line 158
    const/4 v2, 0x0

    .line 159
    const-string v3, "databaseConfiguration"

    .line 160
    .line 161
    if-nez v1, :cond_6

    .line 162
    .line 163
    invoke-static {v3}, Lacyo;->j(Ljava/lang/String;)V

    .line 164
    .line 165
    .line 166
    move-object v1, v2

    .line 167
    :cond_6
    iget-object v1, v1, Lchi;->n:Lcid;

    .line 168
    .line 169
    if-eqz v1, :cond_a

    .line 170
    .line 171
    :try_start_2
    invoke-static {v0}, Lcii;->i(Ljava/io/File;)I

    .line 172
    .line 173
    .line 174
    move-result v1
    :try_end_2
    .catch Ljava/io/IOException; {:try_start_2 .. :try_end_2} :catch_0

    .line 175
    new-instance v4, Lcln;

    .line 176
    .line 177
    invoke-direct {v4}, Ljava/lang/Object;-><init>()V

    .line 178
    .line 179
    .line 180
    iget-object v5, p0, Lcjv;->b:Landroid/content/Context;

    .line 181
    .line 182
    invoke-static {v5}, Lcii;->C(Landroid/content/Context;)Lclb;

    .line 183
    .line 184
    .line 185
    move-result-object v5

    .line 186
    invoke-virtual {v0}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    .line 187
    .line 188
    .line 189
    move-result-object v6

    .line 190
    iput-object v6, v5, Lclb;->a:Ljava/lang/String;

    .line 191
    .line 192
    if-gtz v1, :cond_7

    .line 193
    .line 194
    const/4 v6, 0x1

    .line 195
    goto :goto_1

    .line 196
    :cond_7
    move v6, v1

    .line 197
    :goto_1
    new-instance v7, Lcju;

    .line 198
    .line 199
    invoke-direct {v7, v1, v6}, Lcju;-><init>(II)V

    .line 200
    .line 201
    .line 202
    iput-object v7, v5, Lclb;->b:Lcla;

    .line 203
    .line 204
    invoke-virtual {v5}, Lclb;->a()Lqkp;

    .line 205
    .line 206
    .line 207
    move-result-object v1

    .line 208
    invoke-virtual {v4, v1}, Lcln;->a(Lqkp;)Lcld;

    .line 209
    .line 210
    .line 211
    move-result-object v1

    .line 212
    :try_start_3
    invoke-interface {v1}, Lcld;->b()Lckz;

    .line 213
    .line 214
    .line 215
    move-result-object v4

    .line 216
    iget-object p0, p0, Lcjv;->a:Lchi;

    .line 217
    .line 218
    if-nez p0, :cond_8

    .line 219
    .line 220
    invoke-static {v3}, Lacyo;->j(Ljava/lang/String;)V

    .line 221
    .line 222
    .line 223
    goto :goto_2

    .line 224
    :cond_8
    move-object v2, p0

    .line 225
    :goto_2
    iget-object p0, v2, Lchi;->n:Lcid;

    .line 226
    .line 227
    if-nez p0, :cond_9

    .line 228
    .line 229
    invoke-static {}, Lacyo;->g()V

    .line 230
    .line 231
    .line 232
    :cond_9
    sget-object v2, Lcom/google/android/libraries/inputmethod/contentsuggestion/contentfetcher/sqlite/EmojiKitchenDatabase;->m:Locc;

    .line 233
    .line 234
    const-string v3, "Copied prepackaged database: %s (initialSchemaVersion=%d)."

    .line 235
    .line 236
    iget-object v5, p0, Lcid;->a:Ljava/lang/String;

    .line 237
    .line 238
    iget p0, p0, Lcid;->b:I

    .line 239
    .line 240
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 241
    .line 242
    .line 243
    move-result-object v6

    .line 244
    invoke-virtual {v2, v3, v5, v6}, Locc;->c(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 245
    .line 246
    .line 247
    invoke-interface {v4, p0}, Lckz;->j(I)V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 248
    .line 249
    .line 250
    invoke-interface {v1}, Ljava/io/Closeable;->close()V

    .line 251
    .line 252
    .line 253
    :cond_a
    invoke-virtual {v0, p1}, Ljava/io/File;->renameTo(Ljava/io/File;)Z

    .line 254
    .line 255
    .line 256
    move-result p0

    .line 257
    if-eqz p0, :cond_b

    .line 258
    .line 259
    return-void

    .line 260
    :cond_b
    new-instance p0, Ljava/io/IOException;

    .line 261
    .line 262
    new-instance v1, Ljava/lang/StringBuilder;

    .line 263
    .line 264
    const-string v2, "Failed to move intermediate file ("

    .line 265
    .line 266
    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 267
    .line 268
    .line 269
    invoke-virtual {v0}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    .line 270
    .line 271
    .line 272
    move-result-object v0

    .line 273
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 274
    .line 275
    .line 276
    const-string v0, ") to destination ("

    .line 277
    .line 278
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 279
    .line 280
    .line 281
    invoke-virtual {p1}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    .line 282
    .line 283
    .line 284
    move-result-object p1

    .line 285
    invoke-virtual {v1, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 286
    .line 287
    .line 288
    const-string p1, ")."

    .line 289
    .line 290
    invoke-virtual {v1, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 291
    .line 292
    .line 293
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 294
    .line 295
    .line 296
    move-result-object p1

    .line 297
    invoke-direct {p0, p1}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 298
    .line 299
    .line 300
    throw p0

    .line 301
    :catchall_0
    move-exception v0

    .line 302
    move-object p0, v0

    .line 303
    :try_start_4
    throw p0
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_1

    .line 304
    :catchall_1
    move-exception v0

    .line 305
    move-object p1, v0

    .line 306
    :try_start_5
    invoke-interface {v1}, Ljava/io/Closeable;->close()V
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_2

    .line 307
    .line 308
    .line 309
    goto :goto_3

    .line 310
    :catchall_2
    move-exception v0

    .line 311
    invoke-static {p0, v0}, Lzyn;->d(Ljava/lang/Throwable;Ljava/lang/Throwable;)V

    .line 312
    .line 313
    .line 314
    :goto_3
    throw p1

    .line 315
    :catch_0
    move-exception v0

    .line 316
    move-object p0, v0

    .line 317
    new-instance p1, Ljava/lang/RuntimeException;

    .line 318
    .line 319
    const-string v0, "Malformed database file, unable to read version."

    .line 320
    .line 321
    invoke-direct {p1, v0, p0}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 322
    .line 323
    .line 324
    throw p1

    .line 325
    :catchall_3
    move-exception v0

    .line 326
    move-object p0, v0

    .line 327
    invoke-interface {v2}, Ljava/nio/channels/ReadableByteChannel;->close()V

    .line 328
    .line 329
    .line 330
    invoke-virtual {v1}, Ljava/nio/channels/FileChannel;->close()V

    .line 331
    .line 332
    .line 333
    throw p0

    .line 334
    :catch_1
    move-exception v0

    .line 335
    move-object p0, v0

    .line 336
    new-instance p1, Ljava/io/IOException;

    .line 337
    .line 338
    const-string v0, "inputStreamCallable exception on call"

    .line 339
    .line 340
    invoke-direct {p1, v0, p0}, Ljava/io/IOException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 341
    .line 342
    .line 343
    throw p1

    .line 344
    :cond_c
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 345
    .line 346
    const-string p1, "copyFromAssetPath, copyFromFile and copyFromInputStream are all null!"

    .line 347
    .line 348
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 349
    .line 350
    .line 351
    throw p0
.end method


# virtual methods
.method public final a()Lcld;
    .locals 0

    .line 1
    iget-object p0, p0, Lcjv;->f:Lcld;

    .line 2
    .line 3
    return-object p0
.end method

.method public final b()Lckz;
    .locals 10

    .line 1
    iget-boolean v0, p0, Lcjv;->g:Z

    .line 2
    .line 3
    if-nez v0, :cond_9

    .line 4
    .line 5
    invoke-virtual {p0}, Lcjv;->c()Ljava/lang/String;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    if-eqz v0, :cond_8

    .line 10
    .line 11
    iget-object v1, p0, Lcjv;->b:Landroid/content/Context;

    .line 12
    .line 13
    invoke-virtual {v1, v0}, Landroid/content/Context;->getDatabasePath(Ljava/lang/String;)Ljava/io/File;

    .line 14
    .line 15
    .line 16
    move-result-object v2

    .line 17
    iget-object v3, p0, Lcjv;->a:Lchi;

    .line 18
    .line 19
    const-string v4, "databaseConfiguration"

    .line 20
    .line 21
    const/4 v5, 0x0

    .line 22
    if-nez v3, :cond_0

    .line 23
    .line 24
    invoke-static {v4}, Lacyo;->j(Ljava/lang/String;)V

    .line 25
    .line 26
    .line 27
    move-object v3, v5

    .line 28
    :cond_0
    iget-boolean v3, v3, Lchi;->s:Z

    .line 29
    .line 30
    new-instance v3, Lcly;

    .line 31
    .line 32
    invoke-virtual {v1}, Landroid/content/Context;->getFilesDir()Ljava/io/File;

    .line 33
    .line 34
    .line 35
    move-result-object v1

    .line 36
    invoke-direct {v3, v0, v1}, Lcly;-><init>(Ljava/lang/String;Ljava/io/File;)V

    .line 37
    .line 38
    .line 39
    const/4 v1, 0x0

    .line 40
    :try_start_0
    invoke-virtual {v3, v1}, Lcly;->a(Z)V

    .line 41
    .line 42
    .line 43
    invoke-virtual {v2}, Ljava/io/File;->exists()Z

    .line 44
    .line 45
    .line 46
    move-result v1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 47
    const-string v6, "Unable to copy database file."

    .line 48
    .line 49
    if-nez v1, :cond_2

    .line 50
    .line 51
    if-nez v2, :cond_1

    .line 52
    .line 53
    :try_start_1
    invoke-static {}, Lacyo;->g()V

    .line 54
    .line 55
    .line 56
    move-object v2, v5

    .line 57
    :cond_1
    invoke-direct {p0, v2}, Lcjv;->e(Ljava/io/File;)V
    :try_end_1
    .catch Ljava/io/IOException; {:try_start_1 .. :try_end_1} :catch_0
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 58
    .line 59
    .line 60
    goto :goto_1

    .line 61
    :catch_0
    move-exception p0

    .line 62
    :try_start_2
    new-instance v0, Ljava/lang/RuntimeException;

    .line 63
    .line 64
    invoke-direct {v0, v6, p0}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 65
    .line 66
    .line 67
    throw v0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 68
    :cond_2
    const-string v1, "ROOM"

    .line 69
    .line 70
    if-nez v2, :cond_3

    .line 71
    .line 72
    :try_start_3
    invoke-static {}, Lacyo;->g()V

    .line 73
    .line 74
    .line 75
    move-object v2, v5

    .line 76
    :cond_3
    invoke-static {v2}, Lcii;->i(Ljava/io/File;)I

    .line 77
    .line 78
    .line 79
    move-result v7
    :try_end_3
    .catch Ljava/io/IOException; {:try_start_3 .. :try_end_3} :catch_2
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 80
    :try_start_4
    iget v8, p0, Lcjv;->e:I

    .line 81
    .line 82
    if-eq v7, v8, :cond_7

    .line 83
    .line 84
    iget-object v9, p0, Lcjv;->a:Lchi;

    .line 85
    .line 86
    if-nez v9, :cond_4

    .line 87
    .line 88
    invoke-static {v4}, Lacyo;->j(Ljava/lang/String;)V

    .line 89
    .line 90
    .line 91
    move-object v9, v5

    .line 92
    :cond_4
    iget-object v9, v9, Lchi;->v:Llut;

    .line 93
    .line 94
    invoke-static {v9, v7, v8}, Lccz;->ab(Llut;II)Ljava/util/List;

    .line 95
    .line 96
    .line 97
    move-result-object v9

    .line 98
    if-nez v9, :cond_7

    .line 99
    .line 100
    iget-object v9, p0, Lcjv;->a:Lchi;

    .line 101
    .line 102
    if-nez v9, :cond_5

    .line 103
    .line 104
    invoke-static {v4}, Lacyo;->j(Ljava/lang/String;)V

    .line 105
    .line 106
    .line 107
    goto :goto_0

    .line 108
    :cond_5
    move-object v5, v9

    .line 109
    :goto_0
    invoke-static {v5, v7, v8}, Lccz;->t(Lchi;II)Z

    .line 110
    .line 111
    .line 112
    move-result v4

    .line 113
    if-nez v4, :cond_7

    .line 114
    .line 115
    iget-object v4, p0, Lcjv;->b:Landroid/content/Context;

    .line 116
    .line 117
    invoke-virtual {v4, v0}, Landroid/content/Context;->deleteDatabase(Ljava/lang/String;)Z

    .line 118
    .line 119
    .line 120
    move-result v4
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_0

    .line 121
    if-eqz v4, :cond_6

    .line 122
    .line 123
    :try_start_5
    invoke-direct {p0, v2}, Lcjv;->e(Ljava/io/File;)V
    :try_end_5
    .catch Ljava/io/IOException; {:try_start_5 .. :try_end_5} :catch_1
    .catchall {:try_start_5 .. :try_end_5} :catchall_0

    .line 124
    .line 125
    .line 126
    goto :goto_1

    .line 127
    :catch_1
    move-exception v0

    .line 128
    :try_start_6
    invoke-static {v1, v6, v0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 129
    .line 130
    .line 131
    goto :goto_1

    .line 132
    :cond_6
    const-string v2, "Failed to delete database file ("

    .line 133
    .line 134
    const-string v4, ") for a copy destructive migration."

    .line 135
    .line 136
    invoke-static {v0, v2, v4}, La;->cf(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 137
    .line 138
    .line 139
    move-result-object v0

    .line 140
    invoke-static {v1, v0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 141
    .line 142
    .line 143
    goto :goto_1

    .line 144
    :catch_2
    move-exception v0

    .line 145
    const-string v2, "Unable to read database version."

    .line 146
    .line 147
    invoke-static {v1, v2, v0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_0

    .line 148
    .line 149
    .line 150
    :cond_7
    :goto_1
    invoke-virtual {v3}, Lcly;->b()V

    .line 151
    .line 152
    .line 153
    const/4 v0, 0x1

    .line 154
    iput-boolean v0, p0, Lcjv;->g:Z

    .line 155
    .line 156
    goto :goto_2

    .line 157
    :catchall_0
    move-exception p0

    .line 158
    invoke-virtual {v3}, Lcly;->b()V

    .line 159
    .line 160
    .line 161
    throw p0

    .line 162
    :cond_8
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 163
    .line 164
    const-string v0, "Required value was null."

    .line 165
    .line 166
    invoke-direct {p0, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 167
    .line 168
    .line 169
    throw p0

    .line 170
    :cond_9
    :goto_2
    iget-object p0, p0, Lcjv;->f:Lcld;

    .line 171
    .line 172
    invoke-interface {p0}, Lcld;->b()Lckz;

    .line 173
    .line 174
    .line 175
    move-result-object p0

    .line 176
    return-object p0
.end method

.method public final c()Ljava/lang/String;
    .locals 0

    .line 1
    iget-object p0, p0, Lcjv;->f:Lcld;

    .line 2
    .line 3
    invoke-interface {p0}, Lcld;->c()Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final declared-synchronized close()V
    .locals 1

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Lcjv;->f:Lcld;

    .line 3
    .line 4
    invoke-interface {v0}, Lcld;->close()V

    .line 5
    .line 6
    .line 7
    const/4 v0, 0x0

    .line 8
    iput-boolean v0, p0, Lcjv;->g:Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 9
    .line 10
    monitor-exit p0

    .line 11
    return-void

    .line 12
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 13
    throw v0

    .line 14
    :catchall_0
    move-exception v0

    .line 15
    goto :goto_0
.end method

.method public final d(Z)V
    .locals 0

    .line 1
    iget-object p0, p0, Lcjv;->f:Lcld;

    .line 2
    .line 3
    invoke-interface {p0, p1}, Lcld;->d(Z)V

    .line 4
    .line 5
    .line 6
    return-void
.end method
