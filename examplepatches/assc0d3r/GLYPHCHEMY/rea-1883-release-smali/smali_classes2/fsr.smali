.class public final Lfsr;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lxhg;

.field public static final b:Lxaf;

.field private static final c:Lwyx;


# direct methods
.method static constructor <clinit>()V
    .locals 5

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/clipboard/ClipboardImageFileProviderUtils"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lfsr;->a:Lxhg;

    .line 8
    .line 9
    const-string v0, "_data"

    .line 10
    .line 11
    invoke-static {v0}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    sput-object v0, Lfsr;->c:Lwyx;

    .line 16
    .line 17
    const-string v0, "gif"

    .line 18
    .line 19
    const-string v1, "webp"

    .line 20
    .line 21
    const-string v2, "jpg"

    .line 22
    .line 23
    const-string v3, "jpeg"

    .line 24
    .line 25
    const-string v4, "png"

    .line 26
    .line 27
    invoke-static {v2, v3, v4, v0, v1}, Lxaf;->t(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lxaf;

    .line 28
    .line 29
    .line 30
    move-result-object v0

    .line 31
    sput-object v0, Lfsr;->b:Lxaf;

    .line 32
    .line 33
    return-void
.end method

.method static a(Landroid/content/Context;Landroid/net/Uri;JLandroid/graphics/Bitmap$CompressFormat;)Landroid/net/Uri;
    .locals 8

    .line 1
    invoke-static {p4}, Lsld;->c(Landroid/graphics/Bitmap$CompressFormat;)Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-static {v0}, Lsld;->b(Ljava/lang/String;)Ljava/lang/String;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    invoke-static {p0, p2, p3, v0}, Lfsr;->c(Landroid/content/Context;JLjava/lang/String;)Ljava/io/File;

    .line 10
    .line 11
    .line 12
    move-result-object p2

    .line 13
    invoke-virtual {p2}, Ljava/io/File;->exists()Z

    .line 14
    .line 15
    .line 16
    move-result p3

    .line 17
    if-nez p3, :cond_0

    .line 18
    .line 19
    const-string v5, "ClipboardImageFileProviderUtils.java"

    .line 20
    .line 21
    :try_start_0
    new-instance p3, Ljava/io/FileOutputStream;

    .line 22
    .line 23
    invoke-direct {p3, p2}, Ljava/io/FileOutputStream;-><init>(Ljava/io/File;)V
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_2
    .catch Ljava/lang/SecurityException; {:try_start_0 .. :try_end_0} :catch_1
    .catch Ljava/lang/NullPointerException; {:try_start_0 .. :try_end_0} :catch_0

    .line 24
    .line 25
    .line 26
    :try_start_1
    invoke-virtual {p0}, Landroid/content/Context;->getContentResolver()Landroid/content/ContentResolver;

    .line 27
    .line 28
    .line 29
    move-result-object v0

    .line 30
    invoke-static {v0, p1}, Landroid/provider/MediaStore$Images$Media;->getBitmap(Landroid/content/ContentResolver;Landroid/net/Uri;)Landroid/graphics/Bitmap;

    .line 31
    .line 32
    .line 33
    move-result-object v0

    .line 34
    const/16 v1, 0x64

    .line 35
    .line 36
    invoke-virtual {v0, p4, v1, p3}, Landroid/graphics/Bitmap;->compress(Landroid/graphics/Bitmap$CompressFormat;ILjava/io/OutputStream;)Z
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 37
    .line 38
    .line 39
    :try_start_2
    invoke-virtual {p3}, Ljava/io/FileOutputStream;->close()V
    :try_end_2
    .catch Ljava/io/IOException; {:try_start_2 .. :try_end_2} :catch_2
    .catch Ljava/lang/SecurityException; {:try_start_2 .. :try_end_2} :catch_1
    .catch Ljava/lang/NullPointerException; {:try_start_2 .. :try_end_2} :catch_0

    .line 40
    .line 41
    .line 42
    goto :goto_2

    .line 43
    :catchall_0
    move-exception v0

    .line 44
    move-object p0, v0

    .line 45
    :try_start_3
    invoke-virtual {p3}, Ljava/io/FileOutputStream;->close()V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 46
    .line 47
    .line 48
    goto :goto_0

    .line 49
    :catchall_1
    move-exception v0

    .line 50
    move-object p2, v0

    .line 51
    :try_start_4
    invoke-virtual {p0, p2}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 52
    .line 53
    .line 54
    :goto_0
    throw p0
    :try_end_4
    .catch Ljava/io/IOException; {:try_start_4 .. :try_end_4} :catch_2
    .catch Ljava/lang/SecurityException; {:try_start_4 .. :try_end_4} :catch_1
    .catch Ljava/lang/NullPointerException; {:try_start_4 .. :try_end_4} :catch_0

    .line 55
    :catch_0
    move-exception v0

    .line 56
    move-object p0, v0

    .line 57
    move-object v7, p0

    .line 58
    sget-object p0, Lfsr;->a:Lxhg;

    .line 59
    .line 60
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 61
    .line 62
    .line 63
    move-result-object v0

    .line 64
    const-string v1, "Failed to get the bitmap from uri %s"

    .line 65
    .line 66
    move-object v6, v5

    .line 67
    const/16 v5, 0xf1

    .line 68
    .line 69
    const-string v3, "com/google/android/apps/inputmethod/libs/clipboard/ClipboardImageFileProviderUtils"

    .line 70
    .line 71
    const-string v4, "writeBitmapToFile"

    .line 72
    .line 73
    move-object v2, p1

    .line 74
    invoke-static/range {v0 .. v7}, La;->cl(Lxhu;Ljava/lang/String;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 75
    .line 76
    .line 77
    goto :goto_1

    .line 78
    :catch_1
    move-exception v0

    .line 79
    move-object p0, v0

    .line 80
    move-object v6, p0

    .line 81
    sget-object p0, Lfsr;->a:Lxhg;

    .line 82
    .line 83
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 84
    .line 85
    .line 86
    move-result-object v0

    .line 87
    const-string v3, "writeBitmapToFile"

    .line 88
    .line 89
    const/16 v4, 0xef

    .line 90
    .line 91
    const-string v1, "Permission Denial. Failed to read the image content."

    .line 92
    .line 93
    const-string v2, "com/google/android/apps/inputmethod/libs/clipboard/ClipboardImageFileProviderUtils"

    .line 94
    .line 95
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 96
    .line 97
    .line 98
    goto :goto_1

    .line 99
    :catch_2
    move-exception v0

    .line 100
    move-object p0, v0

    .line 101
    move-object v6, p0

    .line 102
    sget-object p0, Lfsr;->a:Lxhg;

    .line 103
    .line 104
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 105
    .line 106
    .line 107
    move-result-object v0

    .line 108
    const-string v3, "writeBitmapToFile"

    .line 109
    .line 110
    const/16 v4, 0xed

    .line 111
    .line 112
    const-string v1, "Error finding image output file."

    .line 113
    .line 114
    const-string v2, "com/google/android/apps/inputmethod/libs/clipboard/ClipboardImageFileProviderUtils"

    .line 115
    .line 116
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 117
    .line 118
    .line 119
    :goto_1
    const/4 p0, 0x0

    .line 120
    goto :goto_3

    .line 121
    :cond_0
    :goto_2
    invoke-static {p0, p2}, Lfsr;->p(Landroid/content/Context;Ljava/io/File;)Landroid/net/Uri;

    .line 122
    .line 123
    .line 124
    move-result-object p0

    .line 125
    :goto_3
    return-object p0
.end method

.method public static b(Landroid/content/Context;Landroid/net/Uri;JLjava/lang/String;)Landroid/net/Uri;
    .locals 16

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    move-object/from16 v2, p1

    .line 4
    .line 5
    move-wide/from16 v3, p2

    .line 6
    .line 7
    const-string v5, "writeImageBytesToFile"

    .line 8
    .line 9
    invoke-static {v1}, Lfsr;->j(Landroid/content/Context;)Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    const-string v6, "saveImageAndGetUri"

    .line 14
    .line 15
    const-string v8, "com/google/android/apps/inputmethod/libs/clipboard/ClipboardImageFileProviderUtils"

    .line 16
    .line 17
    const-string v9, "ClipboardImageFileProviderUtils.java"

    .line 18
    .line 19
    if-nez v0, :cond_0

    .line 20
    .line 21
    sget-object v0, Lfsr;->a:Lxhg;

    .line 22
    .line 23
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 24
    .line 25
    .line 26
    move-result-object v0

    .line 27
    check-cast v0, Lxhd;

    .line 28
    .line 29
    const/16 v1, 0x40

    .line 30
    .line 31
    invoke-interface {v0, v8, v6, v1, v9}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 32
    .line 33
    .line 34
    move-result-object v0

    .line 35
    check-cast v0, Lxhd;

    .line 36
    .line 37
    const-string v1, "Failed to create clipboard image directory"

    .line 38
    .line 39
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 40
    .line 41
    .line 42
    goto/16 :goto_f

    .line 43
    .line 44
    :cond_0
    invoke-virtual/range {p4 .. p4}, Ljava/lang/String;->isEmpty()Z

    .line 45
    .line 46
    .line 47
    move-result v0

    .line 48
    if-eqz v0, :cond_1

    .line 49
    .line 50
    sget-object v0, Landroid/graphics/Bitmap$CompressFormat;->JPEG:Landroid/graphics/Bitmap$CompressFormat;

    .line 51
    .line 52
    invoke-static {v1, v2, v3, v4, v0}, Lfsr;->a(Landroid/content/Context;Landroid/net/Uri;JLandroid/graphics/Bitmap$CompressFormat;)Landroid/net/Uri;

    .line 53
    .line 54
    .line 55
    move-result-object v7

    .line 56
    return-object v7

    .line 57
    :cond_1
    move-object/from16 v0, p4

    .line 58
    .line 59
    invoke-static {v1, v3, v4, v0}, Lfsr;->c(Landroid/content/Context;JLjava/lang/String;)Ljava/io/File;

    .line 60
    .line 61
    .line 62
    move-result-object v3

    .line 63
    invoke-virtual {v3}, Ljava/io/File;->exists()Z

    .line 64
    .line 65
    .line 66
    move-result v0

    .line 67
    const/4 v4, 0x1

    .line 68
    if-nez v0, :cond_9

    .line 69
    .line 70
    :try_start_0
    invoke-virtual {v1}, Landroid/content/Context;->getContentResolver()Landroid/content/ContentResolver;

    .line 71
    .line 72
    .line 73
    move-result-object v0

    .line 74
    invoke-virtual {v0, v2}, Landroid/content/ContentResolver;->openInputStream(Landroid/net/Uri;)Ljava/io/InputStream;

    .line 75
    .line 76
    .line 77
    move-result-object v11
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_5
    .catch Ljava/lang/IllegalStateException; {:try_start_0 .. :try_end_0} :catch_4
    .catch Ljava/lang/SecurityException; {:try_start_0 .. :try_end_0} :catch_3
    .catchall {:try_start_0 .. :try_end_0} :catchall_9

    .line 78
    :try_start_1
    new-instance v12, Ljava/io/FileOutputStream;

    .line 79
    .line 80
    invoke-direct {v12, v3}, Ljava/io/FileOutputStream;-><init>(Ljava/io/File;)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_7

    .line 81
    .line 82
    .line 83
    if-eqz v11, :cond_4

    .line 84
    .line 85
    const/16 v0, 0x2000

    .line 86
    .line 87
    :try_start_2
    new-array v0, v0, [B

    .line 88
    .line 89
    const-wide/16 v13, 0x0

    .line 90
    .line 91
    :goto_0
    invoke-virtual {v11, v0}, Ljava/io/InputStream;->read([B)I

    .line 92
    .line 93
    .line 94
    move-result v15
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_3

    .line 95
    const/4 v7, -0x1

    .line 96
    if-eq v15, v7, :cond_3

    .line 97
    .line 98
    move-object/from16 p3, v11

    .line 99
    .line 100
    int-to-long v10, v15

    .line 101
    add-long/2addr v13, v10

    .line 102
    const-wide/32 v10, 0x6000000

    .line 103
    .line 104
    .line 105
    cmp-long v7, v13, v10

    .line 106
    .line 107
    if-lez v7, :cond_2

    .line 108
    .line 109
    :try_start_3
    sget-object v0, Lfsr;->a:Lxhg;

    .line 110
    .line 111
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 112
    .line 113
    .line 114
    move-result-object v0

    .line 115
    check-cast v0, Lxhd;

    .line 116
    .line 117
    const/16 v7, 0xd1

    .line 118
    .line 119
    invoke-interface {v0, v8, v5, v7, v9}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 120
    .line 121
    .line 122
    move-result-object v0

    .line 123
    check-cast v0, Lxhd;

    .line 124
    .line 125
    const-string v7, "Image file size limit exceeded (%d bytes) for uri: %s"

    .line 126
    .line 127
    invoke-interface {v0, v7, v13, v14, v2}, Lxhd;->E(Ljava/lang/String;JLjava/lang/Object;)V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 128
    .line 129
    .line 130
    :try_start_4
    invoke-virtual {v12}, Ljava/io/OutputStream;->close()V
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_0

    .line 131
    .line 132
    .line 133
    :try_start_5
    invoke-virtual/range {p3 .. p3}, Ljava/io/InputStream;->close()V
    :try_end_5
    .catch Ljava/io/IOException; {:try_start_5 .. :try_end_5} :catch_5
    .catch Ljava/lang/IllegalStateException; {:try_start_5 .. :try_end_5} :catch_4
    .catch Ljava/lang/SecurityException; {:try_start_5 .. :try_end_5} :catch_3
    .catchall {:try_start_5 .. :try_end_5} :catchall_9

    .line 134
    .line 135
    .line 136
    invoke-virtual {v3}, Ljava/io/File;->exists()Z

    .line 137
    .line 138
    .line 139
    move-result v0

    .line 140
    if-eqz v0, :cond_b

    .line 141
    .line 142
    goto/16 :goto_c

    .line 143
    .line 144
    :catchall_0
    move-exception v0

    .line 145
    goto :goto_5

    .line 146
    :catchall_1
    move-exception v0

    .line 147
    move-object v10, v0

    .line 148
    const/4 v7, 0x0

    .line 149
    goto :goto_2

    .line 150
    :cond_2
    const/4 v7, 0x0

    .line 151
    :try_start_6
    invoke-virtual {v12, v0, v7, v15}, Ljava/io/OutputStream;->write([BII)V
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_2

    .line 152
    .line 153
    .line 154
    move-object/from16 v11, p3

    .line 155
    .line 156
    goto :goto_0

    .line 157
    :catchall_2
    move-exception v0

    .line 158
    goto :goto_1

    .line 159
    :cond_3
    move v10, v4

    .line 160
    goto :goto_4

    .line 161
    :catchall_3
    move-exception v0

    .line 162
    move-object/from16 p3, v11

    .line 163
    .line 164
    const/4 v7, 0x0

    .line 165
    :goto_1
    move-object v10, v0

    .line 166
    :goto_2
    :try_start_7
    invoke-virtual {v12}, Ljava/io/OutputStream;->close()V
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_4

    .line 167
    .line 168
    .line 169
    goto :goto_3

    .line 170
    :catchall_4
    move-exception v0

    .line 171
    :try_start_8
    invoke-virtual {v10, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 172
    .line 173
    .line 174
    :goto_3
    throw v10
    :try_end_8
    .catchall {:try_start_8 .. :try_end_8} :catchall_5

    .line 175
    :catchall_5
    move-exception v0

    .line 176
    goto :goto_6

    .line 177
    :cond_4
    const/4 v7, 0x0

    .line 178
    move v10, v7

    .line 179
    :goto_4
    move-object/from16 p3, v11

    .line 180
    .line 181
    :try_start_9
    invoke-virtual {v12}, Ljava/io/OutputStream;->close()V
    :try_end_9
    .catchall {:try_start_9 .. :try_end_9} :catchall_6

    .line 182
    .line 183
    .line 184
    if-eqz p3, :cond_5

    .line 185
    .line 186
    :try_start_a
    invoke-virtual/range {p3 .. p3}, Ljava/io/InputStream;->close()V
    :try_end_a
    .catch Ljava/io/IOException; {:try_start_a .. :try_end_a} :catch_2
    .catch Ljava/lang/IllegalStateException; {:try_start_a .. :try_end_a} :catch_1
    .catch Ljava/lang/SecurityException; {:try_start_a .. :try_end_a} :catch_0
    .catchall {:try_start_a .. :try_end_a} :catchall_a

    .line 187
    .line 188
    .line 189
    :cond_5
    if-nez v10, :cond_7

    .line 190
    .line 191
    invoke-virtual {v3}, Ljava/io/File;->exists()Z

    .line 192
    .line 193
    .line 194
    move-result v0

    .line 195
    if-eqz v0, :cond_7

    .line 196
    .line 197
    goto/16 :goto_c

    .line 198
    .line 199
    :catchall_6
    move-exception v0

    .line 200
    goto :goto_7

    .line 201
    :catchall_7
    move-exception v0

    .line 202
    move-object/from16 p3, v11

    .line 203
    .line 204
    :goto_5
    const/4 v7, 0x0

    .line 205
    :goto_6
    move v10, v7

    .line 206
    :goto_7
    move-object v7, v0

    .line 207
    if-eqz p3, :cond_6

    .line 208
    .line 209
    :try_start_b
    invoke-virtual/range {p3 .. p3}, Ljava/io/InputStream;->close()V
    :try_end_b
    .catchall {:try_start_b .. :try_end_b} :catchall_8

    .line 210
    .line 211
    .line 212
    goto :goto_8

    .line 213
    :catchall_8
    move-exception v0

    .line 214
    :try_start_c
    invoke-virtual {v7, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 215
    .line 216
    .line 217
    :cond_6
    :goto_8
    throw v7
    :try_end_c
    .catch Ljava/io/IOException; {:try_start_c .. :try_end_c} :catch_2
    .catch Ljava/lang/IllegalStateException; {:try_start_c .. :try_end_c} :catch_1
    .catch Ljava/lang/SecurityException; {:try_start_c .. :try_end_c} :catch_0
    .catchall {:try_start_c .. :try_end_c} :catchall_a

    .line 218
    :catch_0
    move-exception v0

    .line 219
    goto :goto_9

    .line 220
    :catch_1
    move-exception v0

    .line 221
    goto :goto_b

    .line 222
    :catch_2
    move-exception v0

    .line 223
    goto :goto_b

    .line 224
    :catchall_9
    move-exception v0

    .line 225
    const/4 v7, 0x0

    .line 226
    move v10, v7

    .line 227
    goto :goto_d

    .line 228
    :catch_3
    move-exception v0

    .line 229
    const/4 v7, 0x0

    .line 230
    move v10, v7

    .line 231
    :goto_9
    :try_start_d
    sget-object v7, Lfsr;->a:Lxhg;

    .line 232
    .line 233
    invoke-virtual {v7}, Lxgw;->d()Lxhu;

    .line 234
    .line 235
    .line 236
    move-result-object v7

    .line 237
    check-cast v7, Lxhd;

    .line 238
    .line 239
    invoke-interface {v7, v0}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 240
    .line 241
    .line 242
    move-result-object v0

    .line 243
    check-cast v0, Lxhd;

    .line 244
    .line 245
    const/16 v7, 0xdc

    .line 246
    .line 247
    invoke-interface {v0, v8, v5, v7, v9}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 248
    .line 249
    .line 250
    move-result-object v0

    .line 251
    check-cast v0, Lxhd;

    .line 252
    .line 253
    const-string v5, "Permission Denial. Failed to read the image content."

    .line 254
    .line 255
    invoke-interface {v0, v5}, Lxhd;->t(Ljava/lang/String;)V
    :try_end_d
    .catchall {:try_start_d .. :try_end_d} :catchall_a

    .line 256
    .line 257
    .line 258
    if-nez v10, :cond_7

    .line 259
    .line 260
    invoke-virtual {v3}, Ljava/io/File;->exists()Z

    .line 261
    .line 262
    .line 263
    move-result v0

    .line 264
    if-eqz v0, :cond_7

    .line 265
    .line 266
    goto :goto_c

    .line 267
    :catch_4
    move-exception v0

    .line 268
    goto :goto_a

    .line 269
    :catch_5
    move-exception v0

    .line 270
    :goto_a
    const/4 v7, 0x0

    .line 271
    move v10, v7

    .line 272
    :goto_b
    :try_start_e
    sget-object v7, Lfsr;->a:Lxhg;

    .line 273
    .line 274
    invoke-virtual {v7}, Lxgw;->d()Lxhu;

    .line 275
    .line 276
    .line 277
    move-result-object v7

    .line 278
    check-cast v7, Lxhd;

    .line 279
    .line 280
    invoke-interface {v7, v0}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 281
    .line 282
    .line 283
    move-result-object v0

    .line 284
    check-cast v0, Lxhd;

    .line 285
    .line 286
    const/16 v7, 0xda

    .line 287
    .line 288
    invoke-interface {v0, v8, v5, v7, v9}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 289
    .line 290
    .line 291
    move-result-object v0

    .line 292
    check-cast v0, Lxhd;

    .line 293
    .line 294
    const-string v5, "Error finding image output file."

    .line 295
    .line 296
    invoke-interface {v0, v5}, Lxhd;->t(Ljava/lang/String;)V
    :try_end_e
    .catchall {:try_start_e .. :try_end_e} :catchall_a

    .line 297
    .line 298
    .line 299
    if-nez v10, :cond_7

    .line 300
    .line 301
    invoke-virtual {v3}, Ljava/io/File;->exists()Z

    .line 302
    .line 303
    .line 304
    move-result v0

    .line 305
    if-eqz v0, :cond_7

    .line 306
    .line 307
    :goto_c
    invoke-virtual {v3}, Ljava/io/File;->delete()Z

    .line 308
    .line 309
    .line 310
    goto :goto_f

    .line 311
    :cond_7
    if-eqz v10, :cond_b

    .line 312
    .line 313
    goto :goto_e

    .line 314
    :catchall_a
    move-exception v0

    .line 315
    :goto_d
    if-nez v10, :cond_8

    .line 316
    .line 317
    invoke-virtual {v3}, Ljava/io/File;->exists()Z

    .line 318
    .line 319
    .line 320
    move-result v1

    .line 321
    if-eqz v1, :cond_8

    .line 322
    .line 323
    invoke-virtual {v3}, Ljava/io/File;->delete()Z

    .line 324
    .line 325
    .line 326
    :cond_8
    throw v0

    .line 327
    :cond_9
    :goto_e
    new-instance v0, Landroid/graphics/BitmapFactory$Options;

    .line 328
    .line 329
    invoke-direct {v0}, Landroid/graphics/BitmapFactory$Options;-><init>()V

    .line 330
    .line 331
    .line 332
    iput-boolean v4, v0, Landroid/graphics/BitmapFactory$Options;->inJustDecodeBounds:Z

    .line 333
    .line 334
    invoke-virtual {v3}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    .line 335
    .line 336
    .line 337
    move-result-object v4

    .line 338
    invoke-static {v4, v0}, Landroid/graphics/BitmapFactory;->decodeFile(Ljava/lang/String;Landroid/graphics/BitmapFactory$Options;)Landroid/graphics/Bitmap;

    .line 339
    .line 340
    .line 341
    iget v4, v0, Landroid/graphics/BitmapFactory$Options;->outWidth:I

    .line 342
    .line 343
    if-lez v4, :cond_a

    .line 344
    .line 345
    iget v0, v0, Landroid/graphics/BitmapFactory$Options;->outHeight:I

    .line 346
    .line 347
    if-lez v0, :cond_a

    .line 348
    .line 349
    invoke-static {v1, v3}, Lfsr;->p(Landroid/content/Context;Ljava/io/File;)Landroid/net/Uri;

    .line 350
    .line 351
    .line 352
    move-result-object v7

    .line 353
    goto :goto_10

    .line 354
    :cond_a
    sget-object v0, Lfsr;->a:Lxhg;

    .line 355
    .line 356
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 357
    .line 358
    .line 359
    move-result-object v0

    .line 360
    check-cast v0, Lxhd;

    .line 361
    .line 362
    const/16 v1, 0x4f

    .line 363
    .line 364
    invoke-interface {v0, v8, v6, v1, v9}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 365
    .line 366
    .line 367
    move-result-object v0

    .line 368
    check-cast v0, Lxhd;

    .line 369
    .line 370
    const-string v1, "Invalid image content from uri: %s"

    .line 371
    .line 372
    invoke-interface {v0, v1, v2}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 373
    .line 374
    .line 375
    invoke-virtual {v3}, Ljava/io/File;->delete()Z

    .line 376
    .line 377
    .line 378
    :cond_b
    :goto_f
    const/4 v7, 0x0

    .line 379
    :goto_10
    return-object v7
.end method

.method public static c(Landroid/content/Context;JLjava/lang/String;)Ljava/io/File;
    .locals 2

    .line 1
    new-instance v0, Ljava/io/File;

    .line 2
    .line 3
    invoke-static {p0}, Lfsr;->d(Landroid/content/Context;)Ljava/io/File;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    new-instance v1, Ljava/lang/StringBuilder;

    .line 8
    .line 9
    invoke-direct {v1}, Ljava/lang/StringBuilder;-><init>()V

    .line 10
    .line 11
    .line 12
    invoke-virtual {v1, p1, p2}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    .line 13
    .line 14
    .line 15
    const/16 p1, 0x2e

    .line 16
    .line 17
    invoke-virtual {v1, p1}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 18
    .line 19
    .line 20
    invoke-virtual {v1, p3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 21
    .line 22
    .line 23
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 24
    .line 25
    .line 26
    move-result-object p1

    .line 27
    invoke-direct {v0, p0, p1}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 28
    .line 29
    .line 30
    return-object v0
.end method

.method static d(Landroid/content/Context;)Ljava/io/File;
    .locals 2

    .line 1
    new-instance v0, Ljava/io/File;

    .line 2
    .line 3
    invoke-virtual {p0}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    invoke-virtual {p0}, Landroid/content/Context;->getFilesDir()Ljava/io/File;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    const-string v1, "clipboard_image"

    .line 12
    .line 13
    invoke-direct {v0, p0, v1}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 14
    .line 15
    .line 16
    return-object v0
.end method

.method static e(Landroid/content/Context;Ljava/lang/String;)Ljava/io/File;
    .locals 1

    .line 1
    invoke-static {p0, p1}, Lfsr;->l(Landroid/content/Context;Ljava/lang/String;)Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    const-string v0, "/"

    .line 8
    .line 9
    invoke-virtual {p1, v0}, Ljava/lang/String;->lastIndexOf(Ljava/lang/String;)I

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    add-int/lit8 v0, v0, 0x1

    .line 14
    .line 15
    invoke-virtual {p1, v0}, Ljava/lang/String;->substring(I)Ljava/lang/String;

    .line 16
    .line 17
    .line 18
    move-result-object p1

    .line 19
    new-instance v0, Ljava/io/File;

    .line 20
    .line 21
    invoke-static {p0}, Lfsr;->d(Landroid/content/Context;)Ljava/io/File;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    invoke-direct {v0, p0, p1}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 26
    .line 27
    .line 28
    goto :goto_0

    .line 29
    :cond_0
    const/4 v0, 0x0

    .line 30
    :goto_0
    return-object v0
.end method

.method public static f(Landroid/content/Context;Landroid/net/Uri;)Ljava/lang/String;
    .locals 8

    .line 1
    const-string v6, "ClipboardImageFileProviderUtils.java"

    .line 2
    .line 3
    :try_start_0
    invoke-virtual {p0}, Landroid/content/Context;->getContentResolver()Landroid/content/ContentResolver;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sget-object p0, Lfsr;->c:Lwyx;

    .line 8
    .line 9
    const/4 v1, 0x0

    .line 10
    new-array v1, v1, [Ljava/lang/String;

    .line 11
    .line 12
    invoke-virtual {p0, v1}, Lwyn;->toArray([Ljava/lang/Object;)[Ljava/lang/Object;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    move-object v2, p0

    .line 17
    check-cast v2, [Ljava/lang/String;

    .line 18
    .line 19
    const-string v5, "date_added DESC"
    :try_end_0
    .catch Ljava/lang/IllegalStateException; {:try_start_0 .. :try_end_0} :catch_7
    .catch Ljava/lang/IllegalArgumentException; {:try_start_0 .. :try_end_0} :catch_6
    .catch Ljava/lang/SecurityException; {:try_start_0 .. :try_end_0} :catch_5
    .catch Landroid/database/sqlite/SQLiteException; {:try_start_0 .. :try_end_0} :catch_4

    .line 20
    .line 21
    const/4 v3, 0x0

    .line 22
    const/4 v4, 0x0

    .line 23
    move-object v1, p1

    .line 24
    :try_start_1
    invoke-virtual/range {v0 .. v5}, Landroid/content/ContentResolver;->query(Landroid/net/Uri;[Ljava/lang/String;Ljava/lang/String;[Ljava/lang/String;Ljava/lang/String;)Landroid/database/Cursor;

    .line 25
    .line 26
    .line 27
    move-result-object p0
    :try_end_1
    .catch Ljava/lang/IllegalStateException; {:try_start_1 .. :try_end_1} :catch_3
    .catch Ljava/lang/IllegalArgumentException; {:try_start_1 .. :try_end_1} :catch_2
    .catch Ljava/lang/SecurityException; {:try_start_1 .. :try_end_1} :catch_1
    .catch Landroid/database/sqlite/SQLiteException; {:try_start_1 .. :try_end_1} :catch_0

    .line 28
    if-eqz p0, :cond_0

    .line 29
    .line 30
    :try_start_2
    invoke-interface {p0}, Landroid/database/Cursor;->moveToFirst()Z

    .line 31
    .line 32
    .line 33
    move-result p1

    .line 34
    if-eqz p1, :cond_0

    .line 35
    .line 36
    const-string p1, "_data"

    .line 37
    .line 38
    invoke-interface {p0, p1}, Landroid/database/Cursor;->getColumnIndex(Ljava/lang/String;)I

    .line 39
    .line 40
    .line 41
    move-result p1

    .line 42
    invoke-interface {p0, p1}, Landroid/database/Cursor;->getString(I)Ljava/lang/String;

    .line 43
    .line 44
    .line 45
    move-result-object p1
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 46
    :try_start_3
    invoke-interface {p0}, Landroid/database/Cursor;->close()V
    :try_end_3
    .catch Ljava/lang/IllegalStateException; {:try_start_3 .. :try_end_3} :catch_3
    .catch Ljava/lang/IllegalArgumentException; {:try_start_3 .. :try_end_3} :catch_2
    .catch Ljava/lang/SecurityException; {:try_start_3 .. :try_end_3} :catch_1
    .catch Landroid/database/sqlite/SQLiteException; {:try_start_3 .. :try_end_3} :catch_0

    .line 47
    .line 48
    .line 49
    goto :goto_4

    .line 50
    :cond_0
    :try_start_4
    sget-object p1, Lfsr;->a:Lxhg;

    .line 51
    .line 52
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 53
    .line 54
    .line 55
    move-result-object p1

    .line 56
    check-cast p1, Lxhd;

    .line 57
    .line 58
    const-string v0, "com/google/android/apps/inputmethod/libs/clipboard/ClipboardImageFileProviderUtils"

    .line 59
    .line 60
    const-string v2, "getImagePath"

    .line 61
    .line 62
    const/16 v3, 0x105

    .line 63
    .line 64
    invoke-interface {p1, v0, v2, v3, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 65
    .line 66
    .line 67
    move-result-object p1

    .line 68
    check-cast p1, Lxhd;

    .line 69
    .line 70
    const-string v0, "Failed to get path of the image %s."

    .line 71
    .line 72
    invoke-interface {p1, v0, v1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_0

    .line 73
    .line 74
    .line 75
    if-eqz p0, :cond_2

    .line 76
    .line 77
    :try_start_5
    invoke-interface {p0}, Landroid/database/Cursor;->close()V
    :try_end_5
    .catch Ljava/lang/IllegalStateException; {:try_start_5 .. :try_end_5} :catch_3
    .catch Ljava/lang/IllegalArgumentException; {:try_start_5 .. :try_end_5} :catch_2
    .catch Ljava/lang/SecurityException; {:try_start_5 .. :try_end_5} :catch_1
    .catch Landroid/database/sqlite/SQLiteException; {:try_start_5 .. :try_end_5} :catch_0

    .line 78
    .line 79
    .line 80
    goto :goto_3

    .line 81
    :catchall_0
    move-exception v0

    .line 82
    move-object p1, v0

    .line 83
    if-eqz p0, :cond_1

    .line 84
    .line 85
    :try_start_6
    invoke-interface {p0}, Landroid/database/Cursor;->close()V
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_1

    .line 86
    .line 87
    .line 88
    goto :goto_0

    .line 89
    :catchall_1
    move-exception v0

    .line 90
    move-object p0, v0

    .line 91
    :try_start_7
    invoke-virtual {p1, p0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 92
    .line 93
    .line 94
    :cond_1
    :goto_0
    throw p1
    :try_end_7
    .catch Ljava/lang/IllegalStateException; {:try_start_7 .. :try_end_7} :catch_3
    .catch Ljava/lang/IllegalArgumentException; {:try_start_7 .. :try_end_7} :catch_2
    .catch Ljava/lang/SecurityException; {:try_start_7 .. :try_end_7} :catch_1
    .catch Landroid/database/sqlite/SQLiteException; {:try_start_7 .. :try_end_7} :catch_0

    .line 95
    :catch_0
    move-exception v0

    .line 96
    goto :goto_2

    .line 97
    :catch_1
    move-exception v0

    .line 98
    goto :goto_2

    .line 99
    :catch_2
    move-exception v0

    .line 100
    goto :goto_2

    .line 101
    :catch_3
    move-exception v0

    .line 102
    goto :goto_2

    .line 103
    :catch_4
    move-exception v0

    .line 104
    goto :goto_1

    .line 105
    :catch_5
    move-exception v0

    .line 106
    goto :goto_1

    .line 107
    :catch_6
    move-exception v0

    .line 108
    goto :goto_1

    .line 109
    :catch_7
    move-exception v0

    .line 110
    :goto_1
    move-object v1, p1

    .line 111
    :goto_2
    move-object p0, v0

    .line 112
    move-object v7, p0

    .line 113
    sget-object p0, Lfsr;->a:Lxhg;

    .line 114
    .line 115
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 116
    .line 117
    .line 118
    move-result-object v0

    .line 119
    move-object v2, v1

    .line 120
    const-string v1, "Permission Denial. Failed to get data for the uri %s."

    .line 121
    .line 122
    const/16 v5, 0x10b

    .line 123
    .line 124
    const-string v3, "com/google/android/apps/inputmethod/libs/clipboard/ClipboardImageFileProviderUtils"

    .line 125
    .line 126
    const-string v4, "getImagePath"

    .line 127
    .line 128
    invoke-static/range {v0 .. v7}, La;->cl(Lxhu;Ljava/lang/String;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 129
    .line 130
    .line 131
    :cond_2
    :goto_3
    const/4 p1, 0x0

    .line 132
    :goto_4
    return-object p1
.end method

.method public static g(Landroid/content/Context;Ljava/lang/String;)Ljava/lang/String;
    .locals 3

    .line 1
    invoke-static {p1}, Landroid/net/Uri;->parse(Ljava/lang/String;)Landroid/net/Uri;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-static {v0}, Lsld;->d(Landroid/net/Uri;)Ljava/lang/String;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    invoke-virtual {v1}, Ljava/lang/String;->isEmpty()Z

    .line 10
    .line 11
    .line 12
    move-result v2

    .line 13
    if-eqz v2, :cond_0

    .line 14
    .line 15
    invoke-static {p0, p1}, Lfsr;->l(Landroid/content/Context;Ljava/lang/String;)Z

    .line 16
    .line 17
    .line 18
    move-result p1

    .line 19
    if-nez p1, :cond_0

    .line 20
    .line 21
    invoke-static {p0, v0}, Lfsr;->f(Landroid/content/Context;Landroid/net/Uri;)Ljava/lang/String;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    if-eqz p0, :cond_0

    .line 26
    .line 27
    new-instance p1, Ljava/io/File;

    .line 28
    .line 29
    invoke-direct {p1, p0}, Ljava/io/File;-><init>(Ljava/lang/String;)V

    .line 30
    .line 31
    .line 32
    invoke-static {p1}, Lsld;->e(Ljava/io/File;)Ljava/lang/String;

    .line 33
    .line 34
    .line 35
    move-result-object v1

    .line 36
    :cond_0
    return-object v1
.end method

.method static h(Landroid/content/Context;Ljava/lang/String;)V
    .locals 4

    .line 1
    invoke-static {p0, p1}, Lfsr;->e(Landroid/content/Context;Ljava/lang/String;)Ljava/io/File;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    if-eqz p0, :cond_0

    .line 6
    .line 7
    invoke-virtual {p0}, Ljava/io/File;->delete()Z

    .line 8
    .line 9
    .line 10
    move-result p1

    .line 11
    if-nez p1, :cond_0

    .line 12
    .line 13
    sget-object p1, Lfsr;->a:Lxhg;

    .line 14
    .line 15
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 16
    .line 17
    .line 18
    move-result-object p1

    .line 19
    check-cast p1, Lxhd;

    .line 20
    .line 21
    const/16 v0, 0x9d

    .line 22
    .line 23
    const-string v1, "ClipboardImageFileProviderUtils.java"

    .line 24
    .line 25
    const-string v2, "com/google/android/apps/inputmethod/libs/clipboard/ClipboardImageFileProviderUtils"

    .line 26
    .line 27
    const-string v3, "deleteImageFile"

    .line 28
    .line 29
    invoke-interface {p1, v2, v3, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 30
    .line 31
    .line 32
    move-result-object p1

    .line 33
    check-cast p1, Lxhd;

    .line 34
    .line 35
    const-string v0, "Failed to delete image clip file %s"

    .line 36
    .line 37
    invoke-interface {p1, v0, p0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 38
    .line 39
    .line 40
    :cond_0
    return-void
.end method

.method static i(Landroid/content/Context;JLjava/lang/String;)V
    .locals 6

    .line 1
    invoke-static {p0, p3}, Lfsr;->h(Landroid/content/Context;Ljava/lang/String;)V

    .line 2
    .line 3
    .line 4
    sget-object p3, Lfsr;->b:Lxaf;

    .line 5
    .line 6
    invoke-virtual {p3}, Lxaf;->k()Lxfo;

    .line 7
    .line 8
    .line 9
    move-result-object p3

    .line 10
    :goto_0
    invoke-interface {p3}, Ljava/util/Iterator;->hasNext()Z

    .line 11
    .line 12
    .line 13
    move-result v0

    .line 14
    if-eqz v0, :cond_1

    .line 15
    .line 16
    invoke-interface {p3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 17
    .line 18
    .line 19
    move-result-object v0

    .line 20
    check-cast v0, Ljava/lang/String;

    .line 21
    .line 22
    invoke-static {p0, p1, p2, v0}, Lfsr;->c(Landroid/content/Context;JLjava/lang/String;)Ljava/io/File;

    .line 23
    .line 24
    .line 25
    move-result-object v0

    .line 26
    invoke-virtual {v0}, Ljava/io/File;->exists()Z

    .line 27
    .line 28
    .line 29
    move-result v1

    .line 30
    if-eqz v1, :cond_0

    .line 31
    .line 32
    invoke-virtual {v0}, Ljava/io/File;->delete()Z

    .line 33
    .line 34
    .line 35
    move-result v1

    .line 36
    if-nez v1, :cond_0

    .line 37
    .line 38
    sget-object v1, Lfsr;->a:Lxhg;

    .line 39
    .line 40
    invoke-virtual {v1}, Lxgw;->d()Lxhu;

    .line 41
    .line 42
    .line 43
    move-result-object v1

    .line 44
    check-cast v1, Lxhd;

    .line 45
    .line 46
    const/16 v2, 0x91

    .line 47
    .line 48
    const-string v3, "ClipboardImageFileProviderUtils.java"

    .line 49
    .line 50
    const-string v4, "com/google/android/apps/inputmethod/libs/clipboard/ClipboardImageFileProviderUtils"

    .line 51
    .line 52
    const-string v5, "deleteImageFiles"

    .line 53
    .line 54
    invoke-interface {v1, v4, v5, v2, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 55
    .line 56
    .line 57
    move-result-object v1

    .line 58
    check-cast v1, Lxhd;

    .line 59
    .line 60
    const-string v2, "Failed to delete image clip file %s"

    .line 61
    .line 62
    invoke-interface {v1, v2, v0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 63
    .line 64
    .line 65
    :cond_0
    goto :goto_0

    .line 66
    :cond_1
    return-void
.end method

.method static j(Landroid/content/Context;)Z
    .locals 1

    .line 1
    sget-object v0, Lskp;->b:Lskp;

    .line 2
    .line 3
    invoke-static {p0}, Lfsr;->d(Landroid/content/Context;)Ljava/io/File;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    invoke-virtual {v0, p0}, Lskp;->g(Ljava/io/File;)Z

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    return p0
.end method

.method public static k(Landroid/content/Context;Landroid/net/Uri;)Z
    .locals 0

    .line 1
    invoke-virtual {p1}, Landroid/net/Uri;->toString()Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    invoke-static {p0, p1}, Lfsr;->l(Landroid/content/Context;Ljava/lang/String;)Z

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    return p0
.end method

.method public static l(Landroid/content/Context;Ljava/lang/String;)Z
    .locals 0

    .line 1
    invoke-virtual {p0}, Landroid/content/Context;->getPackageName()Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-virtual {p1, p0}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    return p0
.end method

.method public static m(Landroid/content/Context;Lfqz;)Z
    .locals 2

    .line 1
    const/4 v0, 0x0

    .line 2
    if-eqz p1, :cond_0

    .line 3
    .line 4
    invoke-virtual {p1}, Lfqz;->j()Ljava/lang/String;

    .line 5
    .line 6
    .line 7
    move-result-object p1

    .line 8
    invoke-static {p1}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 9
    .line 10
    .line 11
    move-result v1

    .line 12
    if-nez v1, :cond_0

    .line 13
    .line 14
    invoke-static {p0, p1}, Lfsr;->l(Landroid/content/Context;Ljava/lang/String;)Z

    .line 15
    .line 16
    .line 17
    move-result p0

    .line 18
    if-nez p0, :cond_0

    .line 19
    .line 20
    const/4 v0, 0x1

    .line 21
    :cond_0
    return v0
.end method

.method public static n(Ljava/lang/String;)Z
    .locals 1

    .line 1
    if-eqz p0, :cond_0

    .line 2
    .line 3
    invoke-static {p0}, Lwcs;->z(Ljava/lang/String;)Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    const-string v0, "trashed"

    .line 8
    .line 9
    invoke-virtual {p0, v0}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    .line 10
    .line 11
    .line 12
    move-result p0

    .line 13
    if-nez p0, :cond_0

    .line 14
    .line 15
    const/4 p0, 0x0

    .line 16
    goto :goto_0

    .line 17
    :cond_0
    const/4 p0, 0x1

    .line 18
    :goto_0
    return p0
.end method

.method public static o(Landroid/content/Context;Landroid/net/Uri;)Z
    .locals 0

    .line 1
    invoke-static {p0, p1}, Lfsr;->f(Landroid/content/Context;Landroid/net/Uri;)Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-static {p0}, Lfsr;->n(Ljava/lang/String;)Z

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    return p0
.end method

.method private static p(Landroid/content/Context;Ljava/io/File;)Landroid/net/Uri;
    .locals 1

    .line 1
    const-string v0, ".fileprovider"

    .line 2
    .line 3
    invoke-static {p0, v0}, Lslw;->u(Landroid/content/Context;Ljava/lang/String;)Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-static {p0, v0, p1}, Lbkk;->a(Landroid/content/Context;Ljava/lang/String;Ljava/io/File;)Landroid/net/Uri;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    return-object p0
.end method
