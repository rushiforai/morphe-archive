.class final Lixp;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lnqq;


# static fields
.field private static final b:Lxmc;


# instance fields
.field final synthetic a:Lixq;

.field private final c:Ljava/util/ArrayList;

.field private d:J

.field private e:J


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    sget v0, Lxmf;->a:I

    .line 2
    .line 3
    sget-object v0, Lxmp;->a:Lxmc;

    .line 4
    .line 5
    sput-object v0, Lixp;->b:Lxmc;

    .line 6
    .line 7
    return-void
.end method

.method public constructor <init>(Lixq;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lixp;->a:Lixq;

    .line 5
    .line 6
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    new-instance p1, Ljava/util/ArrayList;

    .line 10
    .line 11
    invoke-direct {p1}, Ljava/util/ArrayList;-><init>()V

    .line 12
    .line 13
    .line 14
    iput-object p1, p0, Lixp;->c:Ljava/util/ArrayList;

    .line 15
    .line 16
    return-void
.end method


# virtual methods
.method public final b()V
    .locals 2

    .line 1
    iget-object v0, p0, Lixp;->c:Ljava/util/ArrayList;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/util/ArrayList;->clear()V

    .line 4
    .line 5
    .line 6
    invoke-virtual {v0}, Ljava/util/ArrayList;->trimToSize()V

    .line 7
    .line 8
    .line 9
    const-wide/16 v0, 0x0

    .line 10
    .line 11
    iput-wide v0, p0, Lixp;->d:J

    .line 12
    .line 13
    iput-wide v0, p0, Lixp;->e:J

    .line 14
    .line 15
    return-void
.end method

.method public final c()V
    .locals 14

    .line 1
    :try_start_0
    iget-object v0, p0, Lixp;->c:Ljava/util/ArrayList;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/util/ArrayList;->isEmpty()Z

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    const/4 v2, 0x0

    .line 8
    if-eqz v1, :cond_2

    .line 9
    .line 10
    iget-object v1, p0, Lixp;->a:Lixq;

    .line 11
    .line 12
    iput-object v2, v1, Lixq;->e:[B

    .line 13
    .line 14
    iget-object v3, v1, Lixq;->c:Ljava/io/File;

    .line 15
    .line 16
    if-eqz v3, :cond_0

    .line 17
    .line 18
    invoke-virtual {v3}, Ljava/io/File;->exists()Z

    .line 19
    .line 20
    .line 21
    move-result v3

    .line 22
    if-eqz v3, :cond_0

    .line 23
    .line 24
    iget-object v3, v1, Lixq;->c:Ljava/io/File;

    .line 25
    .line 26
    invoke-virtual {v3}, Ljava/io/File;->delete()Z

    .line 27
    .line 28
    .line 29
    :cond_0
    iget-object v3, v1, Lixq;->d:Ljava/io/File;

    .line 30
    .line 31
    if-eqz v3, :cond_1

    .line 32
    .line 33
    invoke-virtual {v3}, Ljava/io/File;->exists()Z

    .line 34
    .line 35
    .line 36
    move-result v3

    .line 37
    if-eqz v3, :cond_1

    .line 38
    .line 39
    iget-object v3, v1, Lixq;->d:Ljava/io/File;

    .line 40
    .line 41
    invoke-virtual {v3}, Ljava/io/File;->delete()Z

    .line 42
    .line 43
    .line 44
    :cond_1
    invoke-virtual {v1, v2}, Lixq;->c(Lcom/google/android/apps/inputmethod/libs/badwordchecker/AhoCorasickBadWordChecker;)V

    .line 45
    .line 46
    .line 47
    goto :goto_0

    .line 48
    :cond_2
    const/16 v1, 0x10

    .line 49
    .line 50
    invoke-static {v1}, Ljava/nio/ByteBuffer;->allocate(I)Ljava/nio/ByteBuffer;

    .line 51
    .line 52
    .line 53
    move-result-object v3

    .line 54
    sget-object v4, Ljava/nio/ByteOrder;->LITTLE_ENDIAN:Ljava/nio/ByteOrder;

    .line 55
    .line 56
    invoke-virtual {v3, v4}, Ljava/nio/ByteBuffer;->order(Ljava/nio/ByteOrder;)Ljava/nio/ByteBuffer;

    .line 57
    .line 58
    .line 59
    move-result-object v3

    .line 60
    iget-wide v4, p0, Lixp;->d:J

    .line 61
    .line 62
    invoke-virtual {v3, v4, v5}, Ljava/nio/ByteBuffer;->putLong(J)Ljava/nio/ByteBuffer;

    .line 63
    .line 64
    .line 65
    move-result-object v3

    .line 66
    iget-wide v4, p0, Lixp;->e:J

    .line 67
    .line 68
    invoke-virtual {v3, v4, v5}, Ljava/nio/ByteBuffer;->putLong(J)Ljava/nio/ByteBuffer;

    .line 69
    .line 70
    .line 71
    move-result-object v3

    .line 72
    invoke-virtual {v3}, Ljava/nio/ByteBuffer;->array()[B

    .line 73
    .line 74
    .line 75
    move-result-object v3

    .line 76
    iget-object v4, p0, Lixp;->a:Lixq;

    .line 77
    .line 78
    iget-object v5, v4, Lixq;->b:Lcom/google/android/apps/inputmethod/libs/badwordchecker/AhoCorasickBadWordChecker;

    .line 79
    .line 80
    if-eqz v5, :cond_3

    .line 81
    .line 82
    iget-object v5, v4, Lixq;->e:[B

    .line 83
    .line 84
    invoke-static {v3, v5}, Ljava/util/Arrays;->equals([B[B)Z

    .line 85
    .line 86
    .line 87
    move-result v5
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_4

    .line 88
    if-eqz v5, :cond_3

    .line 89
    .line 90
    :goto_0
    invoke-virtual {v0}, Ljava/util/ArrayList;->clear()V

    .line 91
    .line 92
    .line 93
    invoke-virtual {v0}, Ljava/util/ArrayList;->trimToSize()V

    .line 94
    .line 95
    .line 96
    return-void

    .line 97
    :cond_3
    :try_start_1
    iget-object v5, v4, Lixq;->c:Ljava/io/File;

    .line 98
    .line 99
    iget-object v4, v4, Lixq;->d:Ljava/io/File;

    .line 100
    .line 101
    const/4 v6, 0x1

    .line 102
    if-eqz v5, :cond_6

    .line 103
    .line 104
    if-eqz v4, :cond_6

    .line 105
    .line 106
    invoke-virtual {v5}, Ljava/io/File;->exists()Z

    .line 107
    .line 108
    .line 109
    move-result v0

    .line 110
    if-eqz v0, :cond_6

    .line 111
    .line 112
    invoke-virtual {v4}, Ljava/io/File;->exists()Z

    .line 113
    .line 114
    .line 115
    move-result v0

    .line 116
    if-eqz v0, :cond_6

    .line 117
    .line 118
    const-string v12, "PersonalWordTracker.java"

    .line 119
    .line 120
    invoke-virtual {v4}, Ljava/io/File;->length()J

    .line 121
    .line 122
    .line 123
    move-result-wide v7

    .line 124
    const-wide/16 v9, 0x10

    .line 125
    .line 126
    cmp-long v0, v7, v9

    .line 127
    .line 128
    if-nez v0, :cond_5

    .line 129
    .line 130
    new-array v0, v1, [B
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_4

    .line 131
    .line 132
    :try_start_2
    new-instance v7, Ljava/io/FileInputStream;

    .line 133
    .line 134
    invoke-direct {v7, v4}, Ljava/io/FileInputStream;-><init>(Ljava/io/File;)V
    :try_end_2
    .catch Ljava/io/IOException; {:try_start_2 .. :try_end_2} :catch_0
    .catchall {:try_start_2 .. :try_end_2} :catchall_4

    .line 135
    .line 136
    .line 137
    :try_start_3
    invoke-virtual {v7, v0}, Ljava/io/FileInputStream;->read([B)I

    .line 138
    .line 139
    .line 140
    move-result v8
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 141
    if-eq v8, v1, :cond_4

    .line 142
    .line 143
    move-object v0, v2

    .line 144
    :cond_4
    :try_start_4
    invoke-virtual {v7}, Ljava/io/FileInputStream;->close()V
    :try_end_4
    .catch Ljava/io/IOException; {:try_start_4 .. :try_end_4} :catch_0
    .catchall {:try_start_4 .. :try_end_4} :catchall_4

    .line 145
    .line 146
    .line 147
    move-object v2, v0

    .line 148
    goto :goto_2

    .line 149
    :catchall_0
    move-exception v0

    .line 150
    move-object v1, v0

    .line 151
    :try_start_5
    invoke-virtual {v7}, Ljava/io/FileInputStream;->close()V
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_1

    .line 152
    .line 153
    .line 154
    goto :goto_1

    .line 155
    :catchall_1
    move-exception v0

    .line 156
    :try_start_6
    invoke-virtual {v1, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 157
    .line 158
    .line 159
    :goto_1
    throw v1
    :try_end_6
    .catch Ljava/io/IOException; {:try_start_6 .. :try_end_6} :catch_0
    .catchall {:try_start_6 .. :try_end_6} :catchall_4

    .line 160
    :catch_0
    move-exception v0

    .line 161
    move-object v13, v0

    .line 162
    :try_start_7
    sget-object v0, Lixq;->a:Lxhg;

    .line 163
    .line 164
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 165
    .line 166
    .line 167
    move-result-object v7

    .line 168
    const-string v9, "com/google/android/apps/inputmethod/libs/personalizationfilter/dataretriever/PersonalWordTracker"

    .line 169
    .line 170
    const-string v10, "readFingerprint"

    .line 171
    .line 172
    const-string v8, "Failed to read personal words fingerprint"

    .line 173
    .line 174
    const/16 v11, 0xd9

    .line 175
    .line 176
    invoke-static/range {v7 .. v13}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 177
    .line 178
    .line 179
    :cond_5
    :goto_2
    invoke-static {v3, v2}, Ljava/util/Arrays;->equals([B[B)Z

    .line 180
    .line 181
    .line 182
    move-result v0

    .line 183
    if-eqz v0, :cond_6

    .line 184
    .line 185
    invoke-virtual {v5}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    .line 186
    .line 187
    .line 188
    move-result-object v0

    .line 189
    invoke-static {v0, v6}, Lcom/google/android/apps/inputmethod/libs/badwordchecker/AhoCorasickBadWordChecker;->a(Ljava/lang/String;Z)Lcom/google/android/apps/inputmethod/libs/badwordchecker/AhoCorasickBadWordChecker;

    .line 190
    .line 191
    .line 192
    move-result-object v0

    .line 193
    if-eqz v0, :cond_6

    .line 194
    .line 195
    iget-object v1, p0, Lixp;->a:Lixq;

    .line 196
    .line 197
    iput-object v3, v1, Lixq;->e:[B

    .line 198
    .line 199
    invoke-virtual {v1, v0}, Lixq;->c(Lcom/google/android/apps/inputmethod/libs/badwordchecker/AhoCorasickBadWordChecker;)V

    .line 200
    .line 201
    .line 202
    goto :goto_6

    .line 203
    :cond_6
    iget-object v0, p0, Lixp;->c:Ljava/util/ArrayList;

    .line 204
    .line 205
    if-eqz v5, :cond_7

    .line 206
    .line 207
    invoke-static {v0, v5}, Lcom/google/android/apps/inputmethod/libs/badwordchecker/AhoCorasickBadWordChecker;->g(Ljava/util/Collection;Ljava/io/File;)Lcom/google/android/apps/inputmethod/libs/badwordchecker/AhoCorasickBadWordChecker;

    .line 208
    .line 209
    .line 210
    move-result-object v0

    .line 211
    goto :goto_3

    .line 212
    :cond_7
    invoke-static {v0, v6}, Lcom/google/android/apps/inputmethod/libs/badwordchecker/AhoCorasickBadWordChecker;->b(Ljava/util/Collection;Z)Lcom/google/android/apps/inputmethod/libs/badwordchecker/AhoCorasickBadWordChecker;

    .line 213
    .line 214
    .line 215
    move-result-object v0

    .line 216
    :goto_3
    move-object v1, v0

    .line 217
    if-eqz v1, :cond_9

    .line 218
    .line 219
    iget-object v0, p0, Lixp;->a:Lixq;

    .line 220
    .line 221
    iput-object v3, v0, Lixq;->e:[B

    .line 222
    .line 223
    if-eqz v5, :cond_9

    .line 224
    .line 225
    if-eqz v4, :cond_9

    .line 226
    .line 227
    invoke-virtual {v5}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    .line 228
    .line 229
    .line 230
    move-result-object v0

    .line 231
    iget-object v2, v1, Lcom/google/android/apps/inputmethod/libs/badwordchecker/AhoCorasickBadWordChecker;->b:Ljava/lang/String;

    .line 232
    .line 233
    invoke-virtual {v0, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 234
    .line 235
    .line 236
    move-result v0

    .line 237
    if-eqz v0, :cond_9

    .line 238
    .line 239
    const-string v10, "PersonalWordTracker.java"

    .line 240
    .line 241
    invoke-virtual {v4}, Ljava/io/File;->getParentFile()Ljava/io/File;

    .line 242
    .line 243
    .line 244
    move-result-object v0

    .line 245
    if-eqz v0, :cond_8

    .line 246
    .line 247
    invoke-virtual {v0}, Ljava/io/File;->exists()Z

    .line 248
    .line 249
    .line 250
    move-result v2

    .line 251
    if-nez v2, :cond_8

    .line 252
    .line 253
    invoke-virtual {v0}, Ljava/io/File;->mkdirs()Z
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_4

    .line 254
    .line 255
    .line 256
    :cond_8
    :try_start_8
    new-instance v2, Ljava/io/FileOutputStream;

    .line 257
    .line 258
    invoke-direct {v2, v4}, Ljava/io/FileOutputStream;-><init>(Ljava/io/File;)V
    :try_end_8
    .catch Ljava/io/IOException; {:try_start_8 .. :try_end_8} :catch_1
    .catchall {:try_start_8 .. :try_end_8} :catchall_4

    .line 259
    .line 260
    .line 261
    :try_start_9
    invoke-virtual {v2, v3}, Ljava/io/FileOutputStream;->write([B)V
    :try_end_9
    .catchall {:try_start_9 .. :try_end_9} :catchall_2

    .line 262
    .line 263
    .line 264
    :try_start_a
    invoke-virtual {v2}, Ljava/io/FileOutputStream;->close()V
    :try_end_a
    .catch Ljava/io/IOException; {:try_start_a .. :try_end_a} :catch_1
    .catchall {:try_start_a .. :try_end_a} :catchall_4

    .line 265
    .line 266
    .line 267
    goto :goto_5

    .line 268
    :catchall_2
    move-exception v0

    .line 269
    move-object v3, v0

    .line 270
    :try_start_b
    invoke-virtual {v2}, Ljava/io/FileOutputStream;->close()V
    :try_end_b
    .catchall {:try_start_b .. :try_end_b} :catchall_3

    .line 271
    .line 272
    .line 273
    goto :goto_4

    .line 274
    :catchall_3
    move-exception v0

    .line 275
    :try_start_c
    invoke-virtual {v3, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 276
    .line 277
    .line 278
    :goto_4
    throw v3
    :try_end_c
    .catch Ljava/io/IOException; {:try_start_c .. :try_end_c} :catch_1
    .catchall {:try_start_c .. :try_end_c} :catchall_4

    .line 279
    :catch_1
    move-exception v0

    .line 280
    move-object v11, v0

    .line 281
    :try_start_d
    sget-object v0, Lixq;->a:Lxhg;

    .line 282
    .line 283
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 284
    .line 285
    .line 286
    move-result-object v5

    .line 287
    const-string v7, "com/google/android/apps/inputmethod/libs/personalizationfilter/dataretriever/PersonalWordTracker"

    .line 288
    .line 289
    const-string v8, "writeFingerprint"

    .line 290
    .line 291
    const-string v6, "Failed to write personal words fingerprint"

    .line 292
    .line 293
    const/16 v9, 0xe6

    .line 294
    .line 295
    invoke-static/range {v5 .. v11}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 296
    .line 297
    .line 298
    :cond_9
    :goto_5
    iget-object v0, p0, Lixp;->a:Lixq;

    .line 299
    .line 300
    invoke-virtual {v0, v1}, Lixq;->c(Lcom/google/android/apps/inputmethod/libs/badwordchecker/AhoCorasickBadWordChecker;)V
    :try_end_d
    .catchall {:try_start_d .. :try_end_d} :catchall_4

    .line 301
    .line 302
    .line 303
    :goto_6
    iget-object p0, p0, Lixp;->c:Ljava/util/ArrayList;

    .line 304
    .line 305
    invoke-virtual {p0}, Ljava/util/ArrayList;->clear()V

    .line 306
    .line 307
    .line 308
    invoke-virtual {p0}, Ljava/util/ArrayList;->trimToSize()V

    .line 309
    .line 310
    .line 311
    return-void

    .line 312
    :catchall_4
    move-exception v0

    .line 313
    iget-object p0, p0, Lixp;->c:Ljava/util/ArrayList;

    .line 314
    .line 315
    invoke-virtual {p0}, Ljava/util/ArrayList;->clear()V

    .line 316
    .line 317
    .line 318
    invoke-virtual {p0}, Ljava/util/ArrayList;->trimToSize()V

    .line 319
    .line 320
    .line 321
    throw v0
.end method

.method public final d([Ljava/lang/Object;)V
    .locals 4

    .line 1
    invoke-static {p1}, Lnqz;->z([Ljava/lang/Object;)Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    invoke-static {p1}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-nez v0, :cond_0

    .line 10
    .line 11
    iget-object v0, p0, Lixp;->c:Ljava/util/ArrayList;

    .line 12
    .line 13
    invoke-virtual {v0, p1}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 14
    .line 15
    .line 16
    sget-object v0, Lixp;->b:Lxmc;

    .line 17
    .line 18
    sget-object v1, Ljava/nio/charset/StandardCharsets;->UTF_8:Ljava/nio/charset/Charset;

    .line 19
    .line 20
    invoke-interface {v0, p1, v1}, Lxmc;->b(Ljava/lang/CharSequence;Ljava/nio/charset/Charset;)Lxmb;

    .line 21
    .line 22
    .line 23
    move-result-object p1

    .line 24
    invoke-virtual {p1}, Lxmb;->e()[B

    .line 25
    .line 26
    .line 27
    move-result-object p1

    .line 28
    invoke-static {p1}, Ljava/nio/ByteBuffer;->wrap([B)Ljava/nio/ByteBuffer;

    .line 29
    .line 30
    .line 31
    move-result-object p1

    .line 32
    sget-object v0, Ljava/nio/ByteOrder;->LITTLE_ENDIAN:Ljava/nio/ByteOrder;

    .line 33
    .line 34
    invoke-virtual {p1, v0}, Ljava/nio/ByteBuffer;->order(Ljava/nio/ByteOrder;)Ljava/nio/ByteBuffer;

    .line 35
    .line 36
    .line 37
    move-result-object p1

    .line 38
    iget-wide v0, p0, Lixp;->d:J

    .line 39
    .line 40
    invoke-virtual {p1}, Ljava/nio/ByteBuffer;->getLong()J

    .line 41
    .line 42
    .line 43
    move-result-wide v2

    .line 44
    add-long/2addr v0, v2

    .line 45
    iput-wide v0, p0, Lixp;->d:J

    .line 46
    .line 47
    iget-wide v0, p0, Lixp;->e:J

    .line 48
    .line 49
    invoke-virtual {p1}, Ljava/nio/ByteBuffer;->getLong()J

    .line 50
    .line 51
    .line 52
    move-result-wide v2

    .line 53
    add-long/2addr v0, v2

    .line 54
    iput-wide v0, p0, Lixp;->e:J

    .line 55
    .line 56
    :cond_0
    return-void
.end method

.method public final g()V
    .locals 2

    .line 1
    iget-object v0, p0, Lixp;->c:Ljava/util/ArrayList;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/util/ArrayList;->clear()V

    .line 4
    .line 5
    .line 6
    const-wide/16 v0, 0x0

    .line 7
    .line 8
    iput-wide v0, p0, Lixp;->d:J

    .line 9
    .line 10
    iput-wide v0, p0, Lixp;->e:J

    .line 11
    .line 12
    return-void
.end method
