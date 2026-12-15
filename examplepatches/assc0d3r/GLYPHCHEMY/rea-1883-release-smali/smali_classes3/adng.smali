.class public final Ladng;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Ljava/lang/Object;

.field public final b:Ljava/lang/Object;

.field public final c:Ljava/lang/Object;

.field public final d:Ljava/lang/Object;


# direct methods
.method public constructor <init>()V
    .locals 1

    .line 44
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    new-instance v0, Ljava/util/HashMap;

    invoke-direct {v0}, Ljava/util/HashMap;-><init>()V

    iput-object v0, p0, Ladng;->b:Ljava/lang/Object;

    new-instance v0, Ljava/util/HashMap;

    .line 45
    invoke-direct {v0}, Ljava/util/HashMap;-><init>()V

    iput-object v0, p0, Ladng;->d:Ljava/lang/Object;

    new-instance v0, Ljava/util/HashMap;

    .line 46
    invoke-direct {v0}, Ljava/util/HashMap;-><init>()V

    iput-object v0, p0, Ladng;->a:Ljava/lang/Object;

    new-instance v0, Ljava/util/HashMap;

    .line 47
    invoke-direct {v0}, Ljava/util/HashMap;-><init>()V

    iput-object v0, p0, Ladng;->c:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Lacce;Labyz;Lacca;Ljava/lang/String;)V
    .locals 0

    .line 48
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p2, p0, Ladng;->d:Ljava/lang/Object;

    iput-object p1, p0, Ladng;->c:Ljava/lang/Object;

    iput-object p3, p0, Ladng;->b:Ljava/lang/Object;

    iput-object p4, p0, Ladng;->a:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Ljava/util/concurrent/Executor;Lwhk;Lwgz;)V
    .locals 0

    .line 41
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Ladng;->d:Ljava/lang/Object;

    iput-object p4, p0, Ladng;->c:Ljava/lang/Object;

    iput-object p3, p0, Ladng;->b:Ljava/lang/Object;

    iput-object p2, p0, Ladng;->a:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Ljava/lang/Object;Lacxx;Lacxx;Lacxx;)V
    .locals 0

    .line 42
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Ladng;->a:Ljava/lang/Object;

    iput-object p2, p0, Ladng;->b:Ljava/lang/Object;

    iput-object p3, p0, Ladng;->c:Ljava/lang/Object;

    iput-object p4, p0, Ladng;->d:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Ljava/lang/String;Lvhz;Ljava/lang/Boolean;Ljava/lang/Boolean;)V
    .locals 0

    .line 43
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Ladng;->a:Ljava/lang/Object;

    iput-object p2, p0, Ladng;->d:Ljava/lang/Object;

    iput-object p3, p0, Ladng;->b:Ljava/lang/Object;

    iput-object p4, p0, Ladng;->c:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Lylo;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Ljava/util/HashMap;

    .line 5
    .line 6
    iget-object v1, p1, Lylo;->a:Ljava/util/Map;

    .line 7
    .line 8
    invoke-direct {v0, v1}, Ljava/util/HashMap;-><init>(Ljava/util/Map;)V

    .line 9
    .line 10
    .line 11
    iput-object v0, p0, Ladng;->b:Ljava/lang/Object;

    .line 12
    .line 13
    new-instance v0, Ljava/util/HashMap;

    .line 14
    .line 15
    iget-object v1, p1, Lylo;->b:Ljava/util/Map;

    .line 16
    .line 17
    invoke-direct {v0, v1}, Ljava/util/HashMap;-><init>(Ljava/util/Map;)V

    .line 18
    .line 19
    .line 20
    iput-object v0, p0, Ladng;->d:Ljava/lang/Object;

    .line 21
    .line 22
    new-instance v0, Ljava/util/HashMap;

    .line 23
    .line 24
    iget-object v1, p1, Lylo;->c:Ljava/util/Map;

    .line 25
    .line 26
    invoke-direct {v0, v1}, Ljava/util/HashMap;-><init>(Ljava/util/Map;)V

    .line 27
    .line 28
    .line 29
    iput-object v0, p0, Ladng;->a:Ljava/lang/Object;

    .line 30
    .line 31
    new-instance v0, Ljava/util/HashMap;

    .line 32
    .line 33
    iget-object p1, p1, Lylo;->d:Ljava/util/Map;

    .line 34
    .line 35
    invoke-direct {v0, p1}, Ljava/util/HashMap;-><init>(Ljava/util/Map;)V

    .line 36
    .line 37
    .line 38
    iput-object v0, p0, Ladng;->c:Ljava/lang/Object;

    .line 39
    .line 40
    return-void
.end method


# virtual methods
.method public final a(Ljava/util/List;)Ljava/lang/Integer;
    .locals 21

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    const-string v1, "http://schemas.android.com/apk/res/android"

    .line 4
    .line 5
    const-string v2, " is not signed."

    .line 6
    .line 7
    const-string v3, "Downloaded split "

    .line 8
    .line 9
    const-string v4, "SplitCompat"

    .line 10
    .line 11
    :try_start_0
    new-instance v6, Ljava/io/RandomAccessFile;

    .line 12
    .line 13
    iget-object v7, v0, Ladng;->c:Ljava/lang/Object;

    .line 14
    .line 15
    new-instance v8, Ljava/io/File;

    .line 16
    .line 17
    check-cast v7, Lwgz;

    .line 18
    .line 19
    invoke-virtual {v7}, Lwgz;->g()Ljava/io/File;

    .line 20
    .line 21
    .line 22
    move-result-object v7

    .line 23
    const-string v9, "lock.tmp"

    .line 24
    .line 25
    invoke-direct {v8, v7, v9}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 26
    .line 27
    .line 28
    const-string v7, "rw"

    .line 29
    .line 30
    invoke-direct {v6, v8, v7}, Ljava/io/RandomAccessFile;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 31
    .line 32
    .line 33
    invoke-virtual {v6}, Ljava/io/RandomAccessFile;->getChannel()Ljava/nio/channels/FileChannel;

    .line 34
    .line 35
    .line 36
    move-result-object v6

    .line 37
    invoke-static {v6}, Lj$/nio/channels/DesugarChannels;->convertMaybeLegacyFileChannelFromLibrary(Ljava/nio/channels/FileChannel;)Ljava/nio/channels/FileChannel;

    .line 38
    .line 39
    .line 40
    move-result-object v6
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_e

    .line 41
    :try_start_1
    invoke-virtual {v6}, Ljava/nio/channels/FileChannel;->tryLock()Ljava/nio/channels/FileLock;

    .line 42
    .line 43
    .line 44
    move-result-object v8
    :try_end_1
    .catch Ljava/nio/channels/OverlappingFileLockException; {:try_start_1 .. :try_end_1} :catch_0
    .catchall {:try_start_1 .. :try_end_1} :catchall_6

    .line 45
    goto :goto_0

    .line 46
    :catch_0
    const/4 v8, 0x0

    .line 47
    :goto_0
    if-eqz v8, :cond_1d

    .line 48
    .line 49
    :try_start_2
    const-string v9, "Copying splits."

    .line 50
    .line 51
    invoke-static {v4, v9}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I

    .line 52
    .line 53
    .line 54
    invoke-interface/range {p1 .. p1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 55
    .line 56
    .line 57
    move-result-object v9

    .line 58
    :goto_1
    invoke-interface {v9}, Ljava/util/Iterator;->hasNext()Z

    .line 59
    .line 60
    .line 61
    move-result v10
    :try_end_2
    .catch Ljava/lang/Exception; {:try_start_2 .. :try_end_2} :catch_c
    .catchall {:try_start_2 .. :try_end_2} :catchall_7

    .line 62
    const/4 v11, 0x0

    .line 63
    if-eqz v10, :cond_6

    .line 64
    .line 65
    :try_start_3
    invoke-interface {v9}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 66
    .line 67
    .line 68
    move-result-object v10

    .line 69
    check-cast v10, Landroid/content/Intent;

    .line 70
    .line 71
    const-string v12, "split_id"

    .line 72
    .line 73
    invoke-virtual {v10, v12}, Landroid/content/Intent;->getStringExtra(Ljava/lang/String;)Ljava/lang/String;

    .line 74
    .line 75
    .line 76
    move-result-object v12

    .line 77
    iget-object v13, v0, Ladng;->d:Ljava/lang/Object;

    .line 78
    .line 79
    check-cast v13, Landroid/content/Context;

    .line 80
    .line 81
    invoke-virtual {v13}, Landroid/content/Context;->getContentResolver()Landroid/content/ContentResolver;

    .line 82
    .line 83
    .line 84
    move-result-object v13

    .line 85
    invoke-virtual {v10}, Landroid/content/Intent;->getData()Landroid/net/Uri;

    .line 86
    .line 87
    .line 88
    move-result-object v10

    .line 89
    const-string v14, "r"

    .line 90
    .line 91
    invoke-virtual {v13, v10, v14}, Landroid/content/ContentResolver;->openAssetFileDescriptor(Landroid/net/Uri;Ljava/lang/String;)Landroid/content/res/AssetFileDescriptor;

    .line 92
    .line 93
    .line 94
    move-result-object v10
    :try_end_3
    .catch Ljava/lang/Exception; {:try_start_3 .. :try_end_3} :catch_c
    .catchall {:try_start_3 .. :try_end_3} :catchall_6

    .line 95
    :try_start_4
    iget-object v13, v0, Ladng;->c:Ljava/lang/Object;

    .line 96
    .line 97
    move-object v14, v13

    .line 98
    check-cast v14, Lwgz;

    .line 99
    .line 100
    invoke-virtual {v14}, Lwgz;->d()Ljava/io/File;

    .line 101
    .line 102
    .line 103
    move-result-object v14

    .line 104
    invoke-static {v12}, Lwgz;->h(Ljava/lang/String;)Ljava/lang/String;

    .line 105
    .line 106
    .line 107
    move-result-object v15

    .line 108
    invoke-static {v14, v15}, Lwgz;->a(Ljava/io/File;Ljava/lang/String;)Ljava/io/File;

    .line 109
    .line 110
    .line 111
    move-result-object v14

    .line 112
    invoke-virtual {v14}, Ljava/io/File;->exists()Z

    .line 113
    .line 114
    .line 115
    move-result v15

    .line 116
    if-eqz v15, :cond_0

    .line 117
    .line 118
    invoke-virtual {v14}, Ljava/io/File;->length()J

    .line 119
    .line 120
    .line 121
    move-result-wide v15

    .line 122
    invoke-virtual {v10}, Landroid/content/res/AssetFileDescriptor;->getLength()J

    .line 123
    .line 124
    .line 125
    move-result-wide v17

    .line 126
    cmp-long v15, v15, v17

    .line 127
    .line 128
    if-nez v15, :cond_1

    .line 129
    .line 130
    :cond_0
    invoke-virtual {v14}, Ljava/io/File;->exists()Z

    .line 131
    .line 132
    .line 133
    move-result v15

    .line 134
    if-nez v15, :cond_3

    .line 135
    .line 136
    :cond_1
    check-cast v13, Lwgz;

    .line 137
    .line 138
    invoke-virtual {v13, v12}, Lwgz;->f(Ljava/lang/String;)Ljava/io/File;

    .line 139
    .line 140
    .line 141
    move-result-object v12

    .line 142
    invoke-virtual {v12}, Ljava/io/File;->exists()Z

    .line 143
    .line 144
    .line 145
    move-result v12

    .line 146
    if-nez v12, :cond_3

    .line 147
    .line 148
    new-instance v12, Ljava/io/BufferedInputStream;

    .line 149
    .line 150
    invoke-virtual {v10}, Landroid/content/res/AssetFileDescriptor;->createInputStream()Ljava/io/FileInputStream;

    .line 151
    .line 152
    .line 153
    move-result-object v13

    .line 154
    invoke-direct {v12, v13}, Ljava/io/BufferedInputStream;-><init>(Ljava/io/InputStream;)V
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_4

    .line 155
    .line 156
    .line 157
    :try_start_5
    new-instance v13, Ljava/io/FileOutputStream;

    .line 158
    .line 159
    invoke-direct {v13, v14}, Ljava/io/FileOutputStream;-><init>(Ljava/io/File;)V
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_2

    .line 160
    .line 161
    .line 162
    const/16 v14, 0x1000

    .line 163
    .line 164
    :try_start_6
    new-array v14, v14, [B

    .line 165
    .line 166
    :goto_2
    invoke-virtual {v12, v14}, Ljava/io/InputStream;->read([B)I

    .line 167
    .line 168
    .line 169
    move-result v15

    .line 170
    if-lez v15, :cond_2

    .line 171
    .line 172
    invoke-virtual {v13, v14, v11, v15}, Ljava/io/OutputStream;->write([BII)V
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_0

    .line 173
    .line 174
    .line 175
    goto :goto_2

    .line 176
    :cond_2
    :try_start_7
    invoke-virtual {v13}, Ljava/io/OutputStream;->close()V
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_2

    .line 177
    .line 178
    .line 179
    :try_start_8
    invoke-virtual {v12}, Ljava/io/InputStream;->close()V
    :try_end_8
    .catchall {:try_start_8 .. :try_end_8} :catchall_4

    .line 180
    .line 181
    .line 182
    goto :goto_5

    .line 183
    :catchall_0
    move-exception v0

    .line 184
    move-object v1, v0

    .line 185
    :try_start_9
    invoke-virtual {v13}, Ljava/io/OutputStream;->close()V
    :try_end_9
    .catchall {:try_start_9 .. :try_end_9} :catchall_1

    .line 186
    .line 187
    .line 188
    goto :goto_3

    .line 189
    :catchall_1
    move-exception v0

    .line 190
    :try_start_a
    invoke-virtual {v1, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 191
    .line 192
    .line 193
    :goto_3
    throw v1
    :try_end_a
    .catchall {:try_start_a .. :try_end_a} :catchall_2

    .line 194
    :catchall_2
    move-exception v0

    .line 195
    move-object v1, v0

    .line 196
    :try_start_b
    invoke-virtual {v12}, Ljava/io/InputStream;->close()V
    :try_end_b
    .catchall {:try_start_b .. :try_end_b} :catchall_3

    .line 197
    .line 198
    .line 199
    goto :goto_4

    .line 200
    :catchall_3
    move-exception v0

    .line 201
    :try_start_c
    invoke-virtual {v1, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 202
    .line 203
    .line 204
    :goto_4
    throw v1
    :try_end_c
    .catchall {:try_start_c .. :try_end_c} :catchall_4

    .line 205
    :cond_3
    :goto_5
    if-eqz v10, :cond_4

    .line 206
    .line 207
    :try_start_d
    invoke-virtual {v10}, Landroid/content/res/AssetFileDescriptor;->close()V
    :try_end_d
    .catch Ljava/lang/Exception; {:try_start_d .. :try_end_d} :catch_c
    .catchall {:try_start_d .. :try_end_d} :catchall_6

    .line 208
    .line 209
    .line 210
    :cond_4
    goto/16 :goto_1

    .line 211
    .line 212
    :catchall_4
    move-exception v0

    .line 213
    move-object v1, v0

    .line 214
    if-eqz v10, :cond_5

    .line 215
    .line 216
    :try_start_e
    invoke-virtual {v10}, Landroid/content/res/AssetFileDescriptor;->close()V
    :try_end_e
    .catchall {:try_start_e .. :try_end_e} :catchall_5

    .line 217
    .line 218
    .line 219
    goto :goto_6

    .line 220
    :catchall_5
    move-exception v0

    .line 221
    :try_start_f
    invoke-virtual {v1, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 222
    .line 223
    .line 224
    :cond_5
    :goto_6
    throw v1
    :try_end_f
    .catch Ljava/lang/Exception; {:try_start_f .. :try_end_f} :catch_c
    .catchall {:try_start_f .. :try_end_f} :catchall_6

    .line 225
    :catchall_6
    move-exception v0

    .line 226
    move-object v1, v0

    .line 227
    const/16 v16, -0xd

    .line 228
    .line 229
    goto/16 :goto_1a

    .line 230
    .line 231
    :cond_6
    :try_start_10
    const-string v9, "Splits copied."

    .line 232
    .line 233
    invoke-static {v4, v9}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I
    :try_end_10
    .catch Ljava/lang/Exception; {:try_start_10 .. :try_end_10} :catch_c
    .catchall {:try_start_10 .. :try_end_10} :catchall_7

    .line 234
    .line 235
    .line 236
    :try_start_11
    iget-object v9, v0, Ladng;->c:Ljava/lang/Object;

    .line 237
    .line 238
    check-cast v9, Lwgz;

    .line 239
    .line 240
    invoke-virtual {v9}, Lwgz;->d()Ljava/io/File;

    .line 241
    .line 242
    .line 243
    move-result-object v9

    .line 244
    invoke-virtual {v9}, Ljava/io/File;->listFiles()[Ljava/io/File;

    .line 245
    .line 246
    .line 247
    move-result-object v9
    :try_end_11
    .catch Ljava/io/IOException; {:try_start_11 .. :try_end_11} :catch_b
    .catchall {:try_start_11 .. :try_end_11} :catchall_7

    .line 248
    :try_start_12
    iget-object v12, v0, Ladng;->b:Ljava/lang/Object;

    .line 249
    .line 250
    move-object v13, v12

    .line 251
    check-cast v13, Lwhk;

    .line 252
    .line 253
    invoke-virtual {v13}, Lwhk;->a()Landroid/content/pm/PackageInfo;

    .line 254
    .line 255
    .line 256
    move-result-object v13
    :try_end_12
    .catch Ljava/lang/Exception; {:try_start_12 .. :try_end_12} :catch_a
    .catchall {:try_start_12 .. :try_end_12} :catchall_7

    .line 257
    if-eqz v13, :cond_9

    .line 258
    .line 259
    :try_start_13
    iget-object v14, v13, Landroid/content/pm/PackageInfo;->signatures:[Landroid/content/pm/Signature;

    .line 260
    .line 261
    if-nez v14, :cond_7

    .line 262
    .line 263
    const/4 v14, 0x0

    .line 264
    const/16 v16, -0xd

    .line 265
    .line 266
    goto :goto_8

    .line 267
    :cond_7
    new-instance v14, Ljava/util/ArrayList;

    .line 268
    .line 269
    invoke-direct {v14}, Ljava/util/ArrayList;-><init>()V

    .line 270
    .line 271
    .line 272
    iget-object v13, v13, Landroid/content/pm/PackageInfo;->signatures:[Landroid/content/pm/Signature;

    .line 273
    .line 274
    array-length v15, v13
    :try_end_13
    .catch Ljava/lang/Exception; {:try_start_13 .. :try_end_13} :catch_1
    .catchall {:try_start_13 .. :try_end_13} :catchall_7

    .line 275
    move v5, v11

    .line 276
    const/16 v16, -0xd

    .line 277
    .line 278
    :goto_7
    if-ge v5, v15, :cond_a

    .line 279
    .line 280
    :try_start_14
    aget-object v17, v13, v5

    .line 281
    .line 282
    invoke-static/range {v17 .. v17}, Lwhk;->b(Landroid/content/pm/Signature;)Ljava/security/cert/X509Certificate;

    .line 283
    .line 284
    .line 285
    move-result-object v10

    .line 286
    if-eqz v10, :cond_8

    .line 287
    .line 288
    invoke-interface {v14, v10}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 289
    .line 290
    .line 291
    :cond_8
    add-int/lit8 v5, v5, 0x1

    .line 292
    .line 293
    goto :goto_7

    .line 294
    :catch_1
    move-exception v0

    .line 295
    const/16 v16, -0xd

    .line 296
    .line 297
    goto/16 :goto_13

    .line 298
    .line 299
    :cond_9
    const/16 v16, -0xd

    .line 300
    .line 301
    const/4 v14, 0x0

    .line 302
    :cond_a
    :goto_8
    if-eqz v14, :cond_1a

    .line 303
    .line 304
    invoke-interface {v14}, Ljava/util/List;->isEmpty()Z

    .line 305
    .line 306
    .line 307
    move-result v5

    .line 308
    if-nez v5, :cond_1a

    .line 309
    .line 310
    array-length v5, v9

    .line 311
    add-int/lit8 v5, v5, -0x1

    .line 312
    .line 313
    :goto_9
    if-ltz v5, :cond_10

    .line 314
    .line 315
    aget-object v10, v9, v5
    :try_end_14
    .catch Ljava/lang/Exception; {:try_start_14 .. :try_end_14} :catch_8
    .catchall {:try_start_14 .. :try_end_14} :catchall_8

    .line 316
    .line 317
    :try_start_15
    invoke-virtual {v10}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    .line 318
    .line 319
    .line 320
    move-result-object v10
    :try_end_15
    .catch Ljava/lang/Exception; {:try_start_15 .. :try_end_15} :catch_3
    .catchall {:try_start_15 .. :try_end_15} :catchall_8

    .line 321
    :try_start_16
    invoke-static {v10}, Lfhf;->aj(Ljava/lang/String;)[[Ljava/security/cert/X509Certificate;

    .line 322
    .line 323
    .line 324
    move-result-object v13
    :try_end_16
    .catch Ljava/lang/Exception; {:try_start_16 .. :try_end_16} :catch_2
    .catchall {:try_start_16 .. :try_end_16} :catchall_8

    .line 325
    if-eqz v13, :cond_f

    .line 326
    .line 327
    :try_start_17
    array-length v15, v13

    .line 328
    if-eqz v15, :cond_f

    .line 329
    .line 330
    aget-object v15, v13, v11

    .line 331
    .line 332
    array-length v15, v15

    .line 333
    if-eqz v15, :cond_f

    .line 334
    .line 335
    invoke-interface {v14}, Ljava/util/List;->isEmpty()Z

    .line 336
    .line 337
    .line 338
    move-result v10

    .line 339
    if-eqz v10, :cond_b

    .line 340
    .line 341
    const-string v0, "No certificates found for app."

    .line 342
    .line 343
    invoke-static {v4, v0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 344
    .line 345
    .line 346
    goto :goto_c

    .line 347
    :cond_b
    invoke-interface {v14}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 348
    .line 349
    .line 350
    move-result-object v10

    .line 351
    :goto_a
    invoke-interface {v10}, Ljava/util/Iterator;->hasNext()Z

    .line 352
    .line 353
    .line 354
    move-result v15

    .line 355
    if-eqz v15, :cond_e

    .line 356
    .line 357
    invoke-interface {v10}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 358
    .line 359
    .line 360
    move-result-object v15

    .line 361
    check-cast v15, Ljava/security/cert/X509Certificate;

    .line 362
    .line 363
    move/from16 v17, v11

    .line 364
    .line 365
    array-length v11, v13

    .line 366
    move/from16 v7, v17

    .line 367
    .line 368
    :goto_b
    if-ge v7, v11, :cond_d

    .line 369
    .line 370
    aget-object v19, v13, v7

    .line 371
    .line 372
    move/from16 v20, v5

    .line 373
    .line 374
    aget-object v5, v19, v17

    .line 375
    .line 376
    invoke-virtual {v5, v15}, Ljava/security/cert/X509Certificate;->equals(Ljava/lang/Object;)Z

    .line 377
    .line 378
    .line 379
    move-result v5

    .line 380
    if-nez v5, :cond_c

    .line 381
    .line 382
    add-int/lit8 v7, v7, 0x1

    .line 383
    .line 384
    move/from16 v5, v20

    .line 385
    .line 386
    goto :goto_b

    .line 387
    :cond_c
    move/from16 v11, v17

    .line 388
    .line 389
    move/from16 v5, v20

    .line 390
    .line 391
    goto :goto_a

    .line 392
    :cond_d
    const-string v0, "There\'s an app certificate that doesn\'t sign the split."

    .line 393
    .line 394
    invoke-static {v4, v0}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I

    .line 395
    .line 396
    .line 397
    goto :goto_c

    .line 398
    :cond_e
    move/from16 v20, v5

    .line 399
    .line 400
    add-int/lit8 v5, v20, -0x1

    .line 401
    .line 402
    goto :goto_9

    .line 403
    :cond_f
    invoke-static {v10, v3, v2}, La;->cf(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 404
    .line 405
    .line 406
    move-result-object v0

    .line 407
    invoke-static {v4, v0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 408
    .line 409
    .line 410
    goto :goto_c

    .line 411
    :catch_2
    move-exception v0

    .line 412
    invoke-static {v10, v3, v2}, La;->cf(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 413
    .line 414
    .line 415
    move-result-object v1

    .line 416
    invoke-static {v4, v1, v0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 417
    .line 418
    .line 419
    :goto_c
    const-string v0, "Split verification failure."

    .line 420
    .line 421
    invoke-static {v4, v0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I
    :try_end_17
    .catch Ljava/lang/Exception; {:try_start_17 .. :try_end_17} :catch_3
    .catchall {:try_start_17 .. :try_end_17} :catchall_8

    .line 422
    .line 423
    .line 424
    goto :goto_d

    .line 425
    :catch_3
    move-exception v0

    .line 426
    :try_start_18
    const-string v1, "Split verification error."

    .line 427
    .line 428
    invoke-static {v4, v1, v0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 429
    .line 430
    .line 431
    :goto_d
    move-object v15, v8

    .line 432
    goto/16 :goto_14

    .line 433
    .line 434
    :cond_10
    move/from16 v17, v11

    .line 435
    .line 436
    move-object v2, v12

    .line 437
    check-cast v2, Lwhk;

    .line 438
    .line 439
    invoke-virtual {v2}, Lwhk;->a()Landroid/content/pm/PackageInfo;

    .line 440
    .line 441
    .line 442
    move-result-object v2

    .line 443
    sget v3, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 444
    .line 445
    const/16 v5, 0x1c

    .line 446
    .line 447
    if-lt v3, v5, :cond_11

    .line 448
    .line 449
    invoke-static {v2}, Lfe$$ExternalSyntheticApiModelOutline0;->m(Landroid/content/pm/PackageInfo;)J

    .line 450
    .line 451
    .line 452
    move-result-wide v2

    .line 453
    goto :goto_e

    .line 454
    :cond_11
    iget v2, v2, Landroid/content/pm/PackageInfo;->versionCode:I

    .line 455
    .line 456
    int-to-long v2, v2

    .line 457
    :goto_e
    const-class v5, Landroid/content/res/AssetManager;
    :try_end_18
    .catch Ljava/lang/Exception; {:try_start_18 .. :try_end_18} :catch_8
    .catchall {:try_start_18 .. :try_end_18} :catchall_8

    .line 458
    .line 459
    const/4 v7, 0x1

    .line 460
    const/4 v10, 0x0

    .line 461
    :try_start_19
    invoke-virtual {v5, v10}, Ljava/lang/Class;->getDeclaredConstructor([Ljava/lang/Class;)Ljava/lang/reflect/Constructor;

    .line 462
    .line 463
    .line 464
    move-result-object v11

    .line 465
    invoke-virtual {v11}, Ljava/lang/reflect/Constructor;->isAccessible()Z

    .line 466
    .line 467
    .line 468
    move-result v10

    .line 469
    if-nez v10, :cond_12

    .line 470
    .line 471
    invoke-virtual {v11, v7}, Ljava/lang/reflect/Constructor;->setAccessible(Z)V

    .line 472
    .line 473
    .line 474
    :cond_12
    const/4 v10, 0x0

    .line 475
    invoke-virtual {v11, v10}, Ljava/lang/reflect/Constructor;->newInstance([Ljava/lang/Object;)Ljava/lang/Object;

    .line 476
    .line 477
    .line 478
    move-result-object v5
    :try_end_19
    .catch Ljava/lang/Exception; {:try_start_19 .. :try_end_19} :catch_7
    .catchall {:try_start_19 .. :try_end_19} :catchall_8

    .line 479
    :try_start_1a
    check-cast v5, Landroid/content/res/AssetManager;

    .line 480
    .line 481
    array-length v10, v9

    .line 482
    add-int/lit8 v10, v10, -0x1

    .line 483
    .line 484
    :goto_f
    if-ltz v10, :cond_18

    .line 485
    .line 486
    move-object v11, v12

    .line 487
    check-cast v11, Lwhk;

    .line 488
    .line 489
    iget-object v11, v11, Lwhk;->b:Labql;

    .line 490
    .line 491
    aget-object v13, v9, v10

    .line 492
    .line 493
    invoke-static {v5, v13}, Lvxw;->l(Landroid/content/res/AssetManager;Ljava/io/File;)I

    .line 494
    .line 495
    .line 496
    move-result v13

    .line 497
    const-string v14, "AndroidManifest.xml"

    .line 498
    .line 499
    invoke-virtual {v5, v13, v14}, Landroid/content/res/AssetManager;->openXmlResourceParser(ILjava/lang/String;)Landroid/content/res/XmlResourceParser;

    .line 500
    .line 501
    .line 502
    move-result-object v13

    .line 503
    iput-object v13, v11, Labql;->a:Ljava/lang/Object;

    .line 504
    .line 505
    iget-object v13, v11, Labql;->a:Ljava/lang/Object;

    .line 506
    .line 507
    if-eqz v13, :cond_17

    .line 508
    .line 509
    :goto_10
    iget-object v13, v11, Labql;->a:Ljava/lang/Object;

    .line 510
    .line 511
    invoke-interface {v13}, Lorg/xmlpull/v1/XmlPullParser;->next()I

    .line 512
    .line 513
    .line 514
    move-result v13

    .line 515
    const/4 v14, 0x2

    .line 516
    if-eq v13, v14, :cond_13

    .line 517
    .line 518
    if-eq v13, v7, :cond_16

    .line 519
    .line 520
    goto :goto_10

    .line 521
    :cond_13
    iget-object v13, v11, Labql;->a:Ljava/lang/Object;

    .line 522
    .line 523
    invoke-interface {v13}, Lorg/xmlpull/v1/XmlPullParser;->getName()Ljava/lang/String;

    .line 524
    .line 525
    .line 526
    move-result-object v13

    .line 527
    const-string v14, "manifest"

    .line 528
    .line 529
    invoke-virtual {v13, v14}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 530
    .line 531
    .line 532
    move-result v13

    .line 533
    if-eqz v13, :cond_16

    .line 534
    .line 535
    iget-object v13, v11, Labql;->a:Ljava/lang/Object;

    .line 536
    .line 537
    const-string v14, "versionCode"

    .line 538
    .line 539
    invoke-interface {v13, v1, v14}, Lorg/xmlpull/v1/XmlPullParser;->getAttributeValue(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 540
    .line 541
    .line 542
    move-result-object v13

    .line 543
    iget-object v11, v11, Labql;->a:Ljava/lang/Object;

    .line 544
    .line 545
    const-string v14, "versionCodeMajor"

    .line 546
    .line 547
    invoke-interface {v11, v1, v14}, Lorg/xmlpull/v1/XmlPullParser;->getAttributeValue(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 548
    .line 549
    .line 550
    move-result-object v11
    :try_end_1a
    .catch Ljava/lang/Exception; {:try_start_1a .. :try_end_1a} :catch_8
    .catchall {:try_start_1a .. :try_end_1a} :catchall_8

    .line 551
    if-eqz v13, :cond_15

    .line 552
    .line 553
    :try_start_1b
    invoke-static {v13}, Ljava/lang/Integer;->parseInt(Ljava/lang/String;)I

    .line 554
    .line 555
    .line 556
    move-result v13
    :try_end_1b
    .catch Ljava/lang/NumberFormatException; {:try_start_1b .. :try_end_1b} :catch_5
    .catch Ljava/lang/Exception; {:try_start_1b .. :try_end_1b} :catch_8
    .catchall {:try_start_1b .. :try_end_1b} :catchall_8

    .line 557
    if-nez v11, :cond_14

    .line 558
    .line 559
    int-to-long v13, v13

    .line 560
    move-object v15, v8

    .line 561
    goto :goto_11

    .line 562
    :cond_14
    :try_start_1c
    invoke-static {v11}, Ljava/lang/Integer;->parseInt(Ljava/lang/String;)I

    .line 563
    .line 564
    .line 565
    move-result v11
    :try_end_1c
    .catch Ljava/lang/NumberFormatException; {:try_start_1c .. :try_end_1c} :catch_4
    .catch Ljava/lang/Exception; {:try_start_1c .. :try_end_1c} :catch_8
    .catchall {:try_start_1c .. :try_end_1c} :catchall_8

    .line 566
    int-to-long v13, v13

    .line 567
    move-object v15, v8

    .line 568
    int-to-long v7, v11

    .line 569
    const/16 v11, 0x20

    .line 570
    .line 571
    shl-long/2addr v7, v11

    .line 572
    const-wide v19, 0xffffffffL

    .line 573
    .line 574
    .line 575
    .line 576
    .line 577
    and-long v13, v13, v19

    .line 578
    .line 579
    or-long/2addr v13, v7

    .line 580
    :goto_11
    cmp-long v7, v2, v13

    .line 581
    .line 582
    if-nez v7, :cond_1b

    .line 583
    .line 584
    add-int/lit8 v10, v10, -0x1

    .line 585
    .line 586
    move-object v8, v15

    .line 587
    const/4 v7, 0x1

    .line 588
    goto :goto_f

    .line 589
    :catch_4
    move-exception v0

    .line 590
    move-object v15, v8

    .line 591
    :try_start_1d
    new-instance v1, Lorg/xmlpull/v1/XmlPullParserException;

    .line 592
    .line 593
    const-string v2, "Couldn\'t parse versionCodeMajor to int: %s"

    .line 594
    .line 595
    invoke-virtual {v0}, Ljava/lang/NumberFormatException;->getMessage()Ljava/lang/String;

    .line 596
    .line 597
    .line 598
    move-result-object v0

    .line 599
    const/4 v3, 0x1

    .line 600
    new-array v3, v3, [Ljava/lang/Object;

    .line 601
    .line 602
    aput-object v0, v3, v17

    .line 603
    .line 604
    invoke-static {v2, v3}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 605
    .line 606
    .line 607
    move-result-object v0

    .line 608
    invoke-direct {v1, v0}, Lorg/xmlpull/v1/XmlPullParserException;-><init>(Ljava/lang/String;)V

    .line 609
    .line 610
    .line 611
    throw v1

    .line 612
    :catch_5
    move-exception v0

    .line 613
    move-object v15, v8

    .line 614
    new-instance v1, Lorg/xmlpull/v1/XmlPullParserException;

    .line 615
    .line 616
    const-string v2, "Couldn\'t parse versionCode to int: %s"

    .line 617
    .line 618
    invoke-virtual {v0}, Ljava/lang/NumberFormatException;->getMessage()Ljava/lang/String;

    .line 619
    .line 620
    .line 621
    move-result-object v0

    .line 622
    const/4 v3, 0x1

    .line 623
    new-array v3, v3, [Ljava/lang/Object;

    .line 624
    .line 625
    aput-object v0, v3, v17

    .line 626
    .line 627
    invoke-static {v2, v3}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 628
    .line 629
    .line 630
    move-result-object v0

    .line 631
    invoke-direct {v1, v0}, Lorg/xmlpull/v1/XmlPullParserException;-><init>(Ljava/lang/String;)V

    .line 632
    .line 633
    .line 634
    throw v1

    .line 635
    :cond_15
    move-object v15, v8

    .line 636
    new-instance v0, Lorg/xmlpull/v1/XmlPullParserException;

    .line 637
    .line 638
    const-string v1, "Manifest entry doesn\'t contain \'versionCode\' attribute."

    .line 639
    .line 640
    invoke-direct {v0, v1}, Lorg/xmlpull/v1/XmlPullParserException;-><init>(Ljava/lang/String;)V

    .line 641
    .line 642
    .line 643
    throw v0

    .line 644
    :cond_16
    move-object v15, v8

    .line 645
    new-instance v0, Lorg/xmlpull/v1/XmlPullParserException;

    .line 646
    .line 647
    const-string v1, "Couldn\'t find manifest entry at top-level."

    .line 648
    .line 649
    invoke-direct {v0, v1}, Lorg/xmlpull/v1/XmlPullParserException;-><init>(Ljava/lang/String;)V

    .line 650
    .line 651
    .line 652
    throw v0

    .line 653
    :cond_17
    move-object v15, v8

    .line 654
    new-instance v0, Lorg/xmlpull/v1/XmlPullParserException;

    .line 655
    .line 656
    const-string v1, "Manifest file needs to be loaded before parsing."

    .line 657
    .line 658
    invoke-direct {v0, v1}, Lorg/xmlpull/v1/XmlPullParserException;-><init>(Ljava/lang/String;)V

    .line 659
    .line 660
    .line 661
    throw v0
    :try_end_1d
    .catch Ljava/lang/Exception; {:try_start_1d .. :try_end_1d} :catch_9
    .catchall {:try_start_1d .. :try_end_1d} :catchall_8

    .line 662
    :cond_18
    move-object v15, v8

    .line 663
    :try_start_1e
    iget-object v0, v0, Ladng;->c:Ljava/lang/Object;

    .line 664
    .line 665
    move-object v1, v0

    .line 666
    check-cast v1, Lwgz;

    .line 667
    .line 668
    invoke-virtual {v1}, Lwgz;->d()Ljava/io/File;

    .line 669
    .line 670
    .line 671
    move-result-object v1

    .line 672
    invoke-virtual {v1}, Ljava/io/File;->listFiles()[Ljava/io/File;

    .line 673
    .line 674
    .line 675
    move-result-object v1

    .line 676
    invoke-static {v1}, Ljava/util/Arrays;->sort([Ljava/lang/Object;)V

    .line 677
    .line 678
    .line 679
    array-length v2, v1

    .line 680
    add-int/lit8 v2, v2, -0x1

    .line 681
    .line 682
    :goto_12
    if-ltz v2, :cond_19

    .line 683
    .line 684
    aget-object v3, v1, v2

    .line 685
    .line 686
    invoke-static {v3}, Lwgz;->l(Ljava/io/File;)V

    .line 687
    .line 688
    .line 689
    aget-object v3, v1, v2

    .line 690
    .line 691
    move-object v5, v0

    .line 692
    check-cast v5, Lwgz;

    .line 693
    .line 694
    invoke-virtual {v5}, Lwgz;->e()Ljava/io/File;

    .line 695
    .line 696
    .line 697
    move-result-object v5

    .line 698
    invoke-virtual {v3}, Ljava/io/File;->getName()Ljava/lang/String;

    .line 699
    .line 700
    .line 701
    move-result-object v7

    .line 702
    invoke-static {v5, v7}, Lwgz;->a(Ljava/io/File;Ljava/lang/String;)Ljava/io/File;

    .line 703
    .line 704
    .line 705
    move-result-object v5

    .line 706
    invoke-virtual {v3, v5}, Ljava/io/File;->renameTo(Ljava/io/File;)Z
    :try_end_1e
    .catch Ljava/io/IOException; {:try_start_1e .. :try_end_1e} :catch_6
    .catchall {:try_start_1e .. :try_end_1e} :catchall_8

    .line 707
    .line 708
    .line 709
    add-int/lit8 v2, v2, -0x1

    .line 710
    .line 711
    goto :goto_12

    .line 712
    :cond_19
    :try_start_1f
    const-string v0, "Splits verified."

    .line 713
    .line 714
    invoke-static {v4, v0}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I

    .line 715
    .line 716
    .line 717
    move/from16 v11, v17

    .line 718
    .line 719
    goto :goto_18

    .line 720
    :catch_6
    move-exception v0

    .line 721
    const-string v1, "Cannot write verified split."

    .line 722
    .line 723
    invoke-static {v4, v1, v0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I
    :try_end_1f
    .catchall {:try_start_1f .. :try_end_1f} :catchall_8

    .line 724
    .line 725
    .line 726
    goto :goto_17

    .line 727
    :catch_7
    move-exception v0

    .line 728
    move-object v15, v8

    .line 729
    :try_start_20
    new-instance v1, Lwhq;

    .line 730
    .line 731
    const-string v2, "Failed to invoke default constructor on class %s"

    .line 732
    .line 733
    invoke-virtual {v5}, Ljava/lang/Class;->getName()Ljava/lang/String;

    .line 734
    .line 735
    .line 736
    move-result-object v3

    .line 737
    const/4 v5, 0x1

    .line 738
    new-array v5, v5, [Ljava/lang/Object;

    .line 739
    .line 740
    aput-object v3, v5, v17

    .line 741
    .line 742
    invoke-static {v2, v5}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 743
    .line 744
    .line 745
    move-result-object v2

    .line 746
    invoke-direct {v1, v2, v0}, Lwhq;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 747
    .line 748
    .line 749
    throw v1

    .line 750
    :catch_8
    move-exception v0

    .line 751
    :goto_13
    move-object v15, v8

    .line 752
    goto :goto_15

    .line 753
    :cond_1a
    move-object v15, v8

    .line 754
    const-string v0, "No app certificates found."

    .line 755
    .line 756
    invoke-static {v4, v0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I
    :try_end_20
    .catch Ljava/lang/Exception; {:try_start_20 .. :try_end_20} :catch_9
    .catchall {:try_start_20 .. :try_end_20} :catchall_8

    .line 757
    .line 758
    .line 759
    :cond_1b
    :goto_14
    :try_start_21
    const-string v0, "Split verification failed."

    .line 760
    .line 761
    invoke-static {v4, v0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 762
    .line 763
    .line 764
    goto :goto_16

    .line 765
    :catch_9
    move-exception v0

    .line 766
    goto :goto_15

    .line 767
    :catch_a
    move-exception v0

    .line 768
    move-object v15, v8

    .line 769
    const/16 v16, -0xd

    .line 770
    .line 771
    :goto_15
    const-string v1, "Error verifying splits."

    .line 772
    .line 773
    invoke-static {v4, v1, v0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 774
    .line 775
    .line 776
    :goto_16
    const/16 v11, -0xb

    .line 777
    .line 778
    goto :goto_18

    .line 779
    :catch_b
    move-exception v0

    .line 780
    move-object v15, v8

    .line 781
    const/16 v16, -0xd

    .line 782
    .line 783
    const-string v1, "Cannot access directory for unverified splits."

    .line 784
    .line 785
    invoke-static {v4, v1, v0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 786
    .line 787
    .line 788
    goto :goto_17

    .line 789
    :catchall_7
    move-exception v0

    .line 790
    const/16 v16, -0xd

    .line 791
    .line 792
    goto :goto_19

    .line 793
    :catch_c
    move-exception v0

    .line 794
    move-object v15, v8

    .line 795
    const/16 v16, -0xd

    .line 796
    .line 797
    const-string v1, "Error copying splits."

    .line 798
    .line 799
    invoke-static {v4, v1, v0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 800
    .line 801
    .line 802
    :goto_17
    move/from16 v11, v16

    .line 803
    .line 804
    :goto_18
    invoke-static {v11}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 805
    .line 806
    .line 807
    move-result-object v7

    .line 808
    invoke-virtual {v15}, Ljava/nio/channels/FileLock;->release()V
    :try_end_21
    .catchall {:try_start_21 .. :try_end_21} :catchall_8

    .line 809
    .line 810
    .line 811
    goto :goto_1c

    .line 812
    :catchall_8
    move-exception v0

    .line 813
    :goto_19
    move-object v1, v0

    .line 814
    :goto_1a
    if-eqz v6, :cond_1c

    .line 815
    .line 816
    :try_start_22
    invoke-virtual {v6}, Ljava/nio/channels/FileChannel;->close()V
    :try_end_22
    .catchall {:try_start_22 .. :try_end_22} :catchall_9

    .line 817
    .line 818
    .line 819
    goto :goto_1b

    .line 820
    :catchall_9
    move-exception v0

    .line 821
    :try_start_23
    invoke-virtual {v1, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 822
    .line 823
    .line 824
    :cond_1c
    :goto_1b
    throw v1

    .line 825
    :cond_1d
    const/4 v10, 0x0

    .line 826
    const/16 v16, -0xd

    .line 827
    .line 828
    move-object v7, v10

    .line 829
    :goto_1c
    if-eqz v6, :cond_1e

    .line 830
    .line 831
    invoke-virtual {v6}, Ljava/nio/channels/FileChannel;->close()V
    :try_end_23
    .catch Ljava/lang/Exception; {:try_start_23 .. :try_end_23} :catch_d

    .line 832
    .line 833
    .line 834
    goto :goto_1e

    .line 835
    :catch_d
    move-exception v0

    .line 836
    goto :goto_1d

    .line 837
    :catch_e
    move-exception v0

    .line 838
    const/16 v16, -0xd

    .line 839
    .line 840
    :goto_1d
    const-string v1, "Error locking files."

    .line 841
    .line 842
    invoke-static {v4, v1, v0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 843
    .line 844
    .line 845
    invoke-static/range {v16 .. v16}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 846
    .line 847
    .line 848
    move-result-object v7

    .line 849
    :cond_1e
    :goto_1e
    return-object v7
.end method

.method public final b(Ljava/util/List;Lwhs;)V
    .locals 3

    .line 1
    sget-object v0, Lwhh;->a:Ljava/util/concurrent/atomic/AtomicReference;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    iget-object v0, p0, Ladng;->a:Ljava/lang/Object;

    .line 10
    .line 11
    new-instance v1, Lwhj;

    .line 12
    .line 13
    const/4 v2, 0x0

    .line 14
    invoke-direct {v1, p0, p1, p2, v2}, Lwhj;-><init>(Ladng;Ljava/util/List;Lwhs;I)V

    .line 15
    .line 16
    .line 17
    invoke-interface {v0, v1}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 18
    .line 19
    .line 20
    return-void

    .line 21
    :cond_0
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 22
    .line 23
    const-string p1, "Ingestion should only be called in SplitCompat mode."

    .line 24
    .line 25
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 26
    .line 27
    .line 28
    throw p0
.end method

.method public final c(Landroid/content/Intent;Z)Lvia;
    .locals 11

    .line 1
    new-instance v0, Lwcx;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sget-object v1, Lxej;->a:Lxej;

    .line 7
    .line 8
    invoke-virtual {v0, v1}, Lwcx;->a(Lxaf;)V

    .line 9
    .line 10
    .line 11
    new-instance v1, Ljava/util/ArrayList;

    .line 12
    .line 13
    invoke-direct {v1}, Ljava/util/ArrayList;-><init>()V

    .line 14
    .line 15
    .line 16
    new-instance v2, Ljava/util/HashSet;

    .line 17
    .line 18
    invoke-direct {v2}, Ljava/util/HashSet;-><init>()V

    .line 19
    .line 20
    .line 21
    iget-object p0, p0, Ladng;->d:Ljava/lang/Object;

    .line 22
    .line 23
    invoke-virtual {p1}, Landroid/content/Intent;->getAction()Ljava/lang/String;

    .line 24
    .line 25
    .line 26
    move-result-object v3

    .line 27
    check-cast p0, Lvhz;

    .line 28
    .line 29
    iget-object v4, p0, Lvhz;->b:Lwze;

    .line 30
    .line 31
    iget-object p0, p0, Lvhz;->c:Lcdy;

    .line 32
    .line 33
    invoke-virtual {v4, v3, p0}, Lwze;->getOrDefault(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 34
    .line 35
    .line 36
    move-result-object p0

    .line 37
    check-cast p0, Lcdy;

    .line 38
    .line 39
    new-instance v3, Landroid/content/Intent;

    .line 40
    .line 41
    invoke-direct {v3, p1}, Landroid/content/Intent;-><init>(Landroid/content/Intent;)V

    .line 42
    .line 43
    .line 44
    invoke-virtual {p1}, Landroid/content/Intent;->getData()Landroid/net/Uri;

    .line 45
    .line 46
    .line 47
    move-result-object v4

    .line 48
    const/4 v5, 0x0

    .line 49
    if-eqz v4, :cond_0

    .line 50
    .line 51
    const-string v4, "_DATA"

    .line 52
    .line 53
    invoke-static {v4, v1, v2}, Luyg;->c(Ljava/lang/String;Ljava/util/List;Ljava/util/Set;)V

    .line 54
    .line 55
    .line 56
    invoke-virtual {v3, v5}, Landroid/content/Intent;->setData(Landroid/net/Uri;)Landroid/content/Intent;

    .line 57
    .line 58
    .line 59
    :cond_0
    invoke-virtual {p1}, Landroid/content/Intent;->getClipData()Landroid/content/ClipData;

    .line 60
    .line 61
    .line 62
    move-result-object v4

    .line 63
    if-eqz v4, :cond_1

    .line 64
    .line 65
    const-string v4, "_CLIP_DATA"

    .line 66
    .line 67
    invoke-static {v4, v1, v2}, Luyg;->c(Ljava/lang/String;Ljava/util/List;Ljava/util/Set;)V

    .line 68
    .line 69
    .line 70
    invoke-virtual {v3, v5}, Landroid/content/Intent;->setClipData(Landroid/content/ClipData;)V

    .line 71
    .line 72
    .line 73
    :cond_1
    invoke-virtual {p1}, Landroid/content/Intent;->getExtras()Landroid/os/Bundle;

    .line 74
    .line 75
    .line 76
    move-result-object v4

    .line 77
    if-eqz v4, :cond_6

    .line 78
    .line 79
    iget-object p0, p0, Lcdy;->a:Ljava/lang/Object;

    .line 80
    .line 81
    new-instance v6, Landroid/os/Bundle;

    .line 82
    .line 83
    invoke-direct {v6}, Landroid/os/Bundle;-><init>()V

    .line 84
    .line 85
    .line 86
    check-cast p0, Lvhx;

    .line 87
    .line 88
    iget-object v7, p0, Lvhx;->c:Lxaf;

    .line 89
    .line 90
    invoke-interface {v7}, Ljava/util/Set;->isEmpty()Z

    .line 91
    .line 92
    .line 93
    move-result v8

    .line 94
    if-nez v8, :cond_3

    .line 95
    .line 96
    invoke-virtual {v6, v4}, Landroid/os/Bundle;->putAll(Landroid/os/Bundle;)V

    .line 97
    .line 98
    .line 99
    invoke-virtual {v4}, Landroid/os/Bundle;->keySet()Ljava/util/Set;

    .line 100
    .line 101
    .line 102
    move-result-object v8

    .line 103
    invoke-interface {v8}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 104
    .line 105
    .line 106
    move-result-object v8

    .line 107
    :goto_0
    invoke-interface {v8}, Ljava/util/Iterator;->hasNext()Z

    .line 108
    .line 109
    .line 110
    move-result v9

    .line 111
    if-eqz v9, :cond_3

    .line 112
    .line 113
    invoke-interface {v8}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 114
    .line 115
    .line 116
    move-result-object v9

    .line 117
    check-cast v9, Ljava/lang/String;

    .line 118
    .line 119
    invoke-interface {v7, v9}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 120
    .line 121
    .line 122
    move-result v10

    .line 123
    if-nez v10, :cond_2

    .line 124
    .line 125
    invoke-virtual {v6, v9}, Landroid/os/Bundle;->remove(Ljava/lang/String;)V

    .line 126
    .line 127
    .line 128
    :cond_2
    goto :goto_0

    .line 129
    :cond_3
    invoke-virtual {v4}, Landroid/os/Bundle;->keySet()Ljava/util/Set;

    .line 130
    .line 131
    .line 132
    move-result-object v4

    .line 133
    invoke-static {v4, v7}, Lxku;->l(Ljava/util/Set;Ljava/util/Set;)Lxeu;

    .line 134
    .line 135
    .line 136
    move-result-object v4

    .line 137
    check-cast v4, Lxes;

    .line 138
    .line 139
    invoke-virtual {v4}, Lxes;->c()Lxfo;

    .line 140
    .line 141
    .line 142
    move-result-object v4

    .line 143
    :goto_1
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    .line 144
    .line 145
    .line 146
    move-result v7

    .line 147
    if-eqz v7, :cond_5

    .line 148
    .line 149
    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 150
    .line 151
    .line 152
    move-result-object v7

    .line 153
    check-cast v7, Ljava/lang/String;

    .line 154
    .line 155
    iget-object v8, p0, Lvhx;->b:Lwze;

    .line 156
    .line 157
    invoke-virtual {v8, v7}, Lwze;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 158
    .line 159
    .line 160
    move-result-object v8

    .line 161
    check-cast v8, Lvhw;

    .line 162
    .line 163
    if-nez v8, :cond_4

    .line 164
    .line 165
    invoke-static {v7, v1, v2}, Luyg;->c(Ljava/lang/String;Ljava/util/List;Ljava/util/Set;)V

    .line 166
    .line 167
    .line 168
    goto :goto_2

    .line 169
    :cond_4
    invoke-interface {v1, v7}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 170
    .line 171
    .line 172
    invoke-interface {v8}, Lvhw;->a()V

    .line 173
    .line 174
    .line 175
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 176
    .line 177
    .line 178
    move-result v7

    .line 179
    add-int/lit8 v7, v7, -0x1

    .line 180
    .line 181
    invoke-interface {v1, v7}, Ljava/util/List;->remove(I)Ljava/lang/Object;

    .line 182
    .line 183
    .line 184
    :goto_2
    goto :goto_1

    .line 185
    :cond_5
    invoke-virtual {v3, v6}, Landroid/content/Intent;->replaceExtras(Landroid/os/Bundle;)Landroid/content/Intent;

    .line 186
    .line 187
    .line 188
    :cond_6
    invoke-virtual {p1}, Landroid/content/Intent;->getSelector()Landroid/content/Intent;

    .line 189
    .line 190
    .line 191
    move-result-object p0

    .line 192
    if-eqz p0, :cond_7

    .line 193
    .line 194
    const-string p0, "_SELECTOR"

    .line 195
    .line 196
    invoke-static {p0, v1, v2}, Luyg;->c(Ljava/lang/String;Ljava/util/List;Ljava/util/Set;)V

    .line 197
    .line 198
    .line 199
    invoke-virtual {v3, v5}, Landroid/content/Intent;->setSelector(Landroid/content/Intent;)V

    .line 200
    .line 201
    .line 202
    :cond_7
    const/4 p0, 0x1

    .line 203
    if-eq p0, p2, :cond_8

    .line 204
    .line 205
    move-object p1, v3

    .line 206
    :cond_8
    iput-object p1, v0, Lwcx;->a:Ljava/lang/Object;

    .line 207
    .line 208
    invoke-static {v2}, Lxaf;->n(Ljava/util/Collection;)Lxaf;

    .line 209
    .line 210
    .line 211
    move-result-object p0

    .line 212
    invoke-virtual {v0, p0}, Lwcx;->a(Lxaf;)V

    .line 213
    .line 214
    .line 215
    iget-object p0, v0, Lwcx;->a:Ljava/lang/Object;

    .line 216
    .line 217
    if-eqz p0, :cond_9

    .line 218
    .line 219
    iget-object p1, v0, Lwcx;->b:Ljava/lang/Object;

    .line 220
    .line 221
    if-eqz p1, :cond_9

    .line 222
    .line 223
    new-instance p2, Lvia;

    .line 224
    .line 225
    check-cast p1, Lxaf;

    .line 226
    .line 227
    check-cast p0, Landroid/content/Intent;

    .line 228
    .line 229
    invoke-direct {p2, p0, p1}, Lvia;-><init>(Landroid/content/Intent;Lxaf;)V

    .line 230
    .line 231
    .line 232
    return-object p2

    .line 233
    :cond_9
    new-instance p0, Ljava/lang/StringBuilder;

    .line 234
    .line 235
    invoke-direct {p0}, Ljava/lang/StringBuilder;-><init>()V

    .line 236
    .line 237
    .line 238
    iget-object p1, v0, Lwcx;->a:Ljava/lang/Object;

    .line 239
    .line 240
    if-nez p1, :cond_a

    .line 241
    .line 242
    const-string p1, " intent"

    .line 243
    .line 244
    invoke-virtual {p0, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 245
    .line 246
    .line 247
    :cond_a
    iget-object p1, v0, Lwcx;->b:Ljava/lang/Object;

    .line 248
    .line 249
    if-nez p1, :cond_b

    .line 250
    .line 251
    const-string p1, " removedExtras"

    .line 252
    .line 253
    invoke-virtual {p0, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 254
    .line 255
    .line 256
    :cond_b
    new-instance p1, Ljava/lang/IllegalStateException;

    .line 257
    .line 258
    invoke-virtual {p0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 259
    .line 260
    .line 261
    move-result-object p0

    .line 262
    const-string p2, "Missing required properties:"

    .line 263
    .line 264
    invoke-virtual {p2, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 265
    .line 266
    .line 267
    move-result-object p0

    .line 268
    invoke-direct {p1, p0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 269
    .line 270
    .line 271
    throw p1
.end method
