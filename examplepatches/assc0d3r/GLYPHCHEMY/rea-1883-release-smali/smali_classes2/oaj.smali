.class public final Loaj;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lxhg;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/deeplink/FirebaseDynamicLinkHelper"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Loaj;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public static a(Ljava/lang/String;)Loab;
    .locals 15

    .line 1
    const-string v0, "getDeeplinkInfo"

    .line 2
    .line 3
    const-string v1, "com/google/android/libraries/inputmethod/deeplink/FirebaseDynamicLinkHelper"

    .line 4
    .line 5
    const-string v2, "FirebaseDynamicLinkHelper.java"

    .line 6
    .line 7
    const/4 v3, 0x0

    .line 8
    if-eqz p0, :cond_7

    .line 9
    .line 10
    const/4 v4, 0x0

    .line 11
    :try_start_0
    invoke-static {p0, v4}, Landroid/util/Base64;->decode(Ljava/lang/String;I)[B

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    array-length v5, p0

    .line 16
    add-int/lit8 v6, v5, -0x4

    .line 17
    .line 18
    const/4 v7, 0x4

    .line 19
    if-ge v5, v7, :cond_0

    .line 20
    .line 21
    move v7, v4

    .line 22
    goto :goto_0

    .line 23
    :cond_0
    add-int/lit8 v7, v5, -0x1

    .line 24
    .line 25
    aget-byte v7, p0, v7

    .line 26
    .line 27
    and-int/lit16 v7, v7, 0xff

    .line 28
    .line 29
    add-int/lit8 v8, v5, -0x2

    .line 30
    .line 31
    aget-byte v8, p0, v8

    .line 32
    .line 33
    shl-int/lit8 v7, v7, 0x18

    .line 34
    .line 35
    and-int/lit16 v8, v8, 0xff

    .line 36
    .line 37
    add-int/lit8 v9, v5, -0x3

    .line 38
    .line 39
    aget-byte v9, p0, v9

    .line 40
    .line 41
    shl-int/lit8 v8, v8, 0x10

    .line 42
    .line 43
    add-int/2addr v7, v8

    .line 44
    and-int/lit16 v9, v9, 0xff

    .line 45
    .line 46
    aget-byte v6, p0, v6
    :try_end_0
    .catch Laaya; {:try_start_0 .. :try_end_0} :catch_3
    .catch Ljava/lang/IllegalArgumentException; {:try_start_0 .. :try_end_0} :catch_2
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_1

    .line 47
    .line 48
    shl-int/lit8 v9, v9, 0x8

    .line 49
    .line 50
    add-int/2addr v7, v9

    .line 51
    and-int/lit16 v6, v6, 0xff

    .line 52
    .line 53
    add-int/2addr v7, v6

    .line 54
    :goto_0
    :try_start_1
    new-instance v6, Ljava/io/ByteArrayInputStream;

    .line 55
    .line 56
    invoke-direct {v6, p0, v4, v5}, Ljava/io/ByteArrayInputStream;-><init>([BII)V

    .line 57
    .line 58
    .line 59
    invoke-static {v7, v5}, Ljava/lang/Math;->max(II)I

    .line 60
    .line 61
    .line 62
    move-result p0

    .line 63
    add-int/lit8 p0, p0, 0xa

    .line 64
    .line 65
    const/16 v5, 0x2000

    .line 66
    .line 67
    invoke-static {p0, v5}, Ljava/lang/Math;->min(II)I

    .line 68
    .line 69
    .line 70
    move-result p0

    .line 71
    new-instance v5, Ljava/util/zip/GZIPInputStream;

    .line 72
    .line 73
    invoke-direct {v5, v6, p0}, Ljava/util/zip/GZIPInputStream;-><init>(Ljava/io/InputStream;I)V
    :try_end_1
    .catch Ljava/io/IOException; {:try_start_1 .. :try_end_1} :catch_0
    .catch Ljava/lang/IllegalArgumentException; {:try_start_1 .. :try_end_1} :catch_2
    .catch Ljava/lang/RuntimeException; {:try_start_1 .. :try_end_1} :catch_1

    .line 74
    .line 75
    .line 76
    const p0, 0x989680

    .line 77
    .line 78
    .line 79
    if-gt v7, p0, :cond_5

    .line 80
    .line 81
    :try_start_2
    new-array p0, v7, [B

    .line 82
    .line 83
    move v6, v4

    .line 84
    :goto_1
    const/4 v8, -0x1

    .line 85
    if-ge v6, v7, :cond_2

    .line 86
    .line 87
    sub-int v9, v7, v6

    .line 88
    .line 89
    invoke-virtual {v5, p0, v6, v9}, Ljava/util/zip/GZIPInputStream;->read([BII)I

    .line 90
    .line 91
    .line 92
    move-result v9

    .line 93
    if-eq v9, v8, :cond_1

    .line 94
    .line 95
    add-int/2addr v6, v9

    .line 96
    goto :goto_1

    .line 97
    :cond_1
    invoke-static {p0, v6}, Ljava/util/Arrays;->copyOf([BI)[B

    .line 98
    .line 99
    .line 100
    move-result-object p0

    .line 101
    goto :goto_4

    .line 102
    :cond_2
    invoke-virtual {v5}, Ljava/util/zip/GZIPInputStream;->read()I

    .line 103
    .line 104
    .line 105
    move-result v6

    .line 106
    if-eq v6, v8, :cond_6

    .line 107
    .line 108
    int-to-byte v6, v6

    .line 109
    const/4 v7, 0x1

    .line 110
    new-array v8, v7, [B

    .line 111
    .line 112
    aput-byte v6, v8, v4

    .line 113
    .line 114
    invoke-static {v5}, Lxns;->e(Ljava/io/InputStream;)[B

    .line 115
    .line 116
    .line 117
    move-result-object v6

    .line 118
    const/4 v9, 0x3

    .line 119
    new-array v10, v9, [[B

    .line 120
    .line 121
    aput-object p0, v10, v4

    .line 122
    .line 123
    aput-object v8, v10, v7

    .line 124
    .line 125
    const/4 p0, 0x2

    .line 126
    aput-object v6, v10, p0

    .line 127
    .line 128
    const-wide/16 v11, 0x0

    .line 129
    .line 130
    move p0, v4

    .line 131
    :goto_2
    if-ge p0, v9, :cond_3

    .line 132
    .line 133
    aget-object v6, v10, p0

    .line 134
    .line 135
    array-length v6, v6

    .line 136
    int-to-long v13, v6

    .line 137
    add-long/2addr v11, v13

    .line 138
    add-int/lit8 p0, p0, 0x1

    .line 139
    .line 140
    goto :goto_2

    .line 141
    :cond_3
    long-to-int p0, v11

    .line 142
    const-string v6, "the total number of elements (%s) in the arrays must fit in an int"

    .line 143
    .line 144
    int-to-long v13, p0

    .line 145
    cmp-long v8, v11, v13

    .line 146
    .line 147
    if-eqz v8, :cond_4

    .line 148
    .line 149
    move v7, v4

    .line 150
    :cond_4
    invoke-static {v7, v6, v11, v12}, Lwcs;->bl(ZLjava/lang/String;J)V

    .line 151
    .line 152
    .line 153
    new-array p0, p0, [B

    .line 154
    .line 155
    move v6, v4

    .line 156
    move v7, v6

    .line 157
    :goto_3
    if-ge v6, v9, :cond_6

    .line 158
    .line 159
    aget-object v8, v10, v6

    .line 160
    .line 161
    array-length v11, v8

    .line 162
    invoke-static {v8, v4, p0, v7, v11}, Ljava/lang/System;->arraycopy(Ljava/lang/Object;ILjava/lang/Object;II)V

    .line 163
    .line 164
    .line 165
    add-int/2addr v7, v11

    .line 166
    add-int/lit8 v6, v6, 0x1

    .line 167
    .line 168
    goto :goto_3

    .line 169
    :cond_5
    invoke-static {v5}, Lxns;->e(Ljava/io/InputStream;)[B

    .line 170
    .line 171
    .line 172
    move-result-object p0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 173
    :cond_6
    :goto_4
    :try_start_3
    invoke-virtual {v5}, Ljava/util/zip/GZIPInputStream;->close()V
    :try_end_3
    .catch Ljava/io/IOException; {:try_start_3 .. :try_end_3} :catch_0
    .catch Ljava/lang/IllegalArgumentException; {:try_start_3 .. :try_end_3} :catch_2
    .catch Ljava/lang/RuntimeException; {:try_start_3 .. :try_end_3} :catch_1

    .line 174
    .line 175
    .line 176
    :try_start_4
    invoke-static {}, Laawt;->a()Laawt;

    .line 177
    .line 178
    .line 179
    move-result-object v4

    .line 180
    sget-object v5, Loab;->a:Loab;

    .line 181
    .line 182
    invoke-static {v5, p0, v4}, Laaxe;->x(Laaxe;[BLaawt;)Laaxe;

    .line 183
    .line 184
    .line 185
    move-result-object p0

    .line 186
    check-cast p0, Loab;
    :try_end_4
    .catch Laaya; {:try_start_4 .. :try_end_4} :catch_3
    .catch Ljava/lang/IllegalArgumentException; {:try_start_4 .. :try_end_4} :catch_2
    .catch Ljava/lang/RuntimeException; {:try_start_4 .. :try_end_4} :catch_1

    .line 187
    .line 188
    move-object v3, p0

    .line 189
    goto :goto_6

    .line 190
    :catchall_0
    move-exception p0

    .line 191
    :try_start_5
    invoke-virtual {v5}, Ljava/util/zip/GZIPInputStream;->close()V
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_1

    .line 192
    .line 193
    .line 194
    goto :goto_5

    .line 195
    :catchall_1
    move-exception v4

    .line 196
    :try_start_6
    invoke-virtual {p0, v4}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 197
    .line 198
    .line 199
    :goto_5
    throw p0
    :try_end_6
    .catch Ljava/io/IOException; {:try_start_6 .. :try_end_6} :catch_0
    .catch Ljava/lang/IllegalArgumentException; {:try_start_6 .. :try_end_6} :catch_2
    .catch Ljava/lang/RuntimeException; {:try_start_6 .. :try_end_6} :catch_1

    .line 200
    :catch_0
    move-exception p0

    .line 201
    :try_start_7
    new-instance v4, Ljava/lang/RuntimeException;

    .line 202
    .line 203
    invoke-direct {v4, p0}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/Throwable;)V

    .line 204
    .line 205
    .line 206
    throw v4
    :try_end_7
    .catch Laaya; {:try_start_7 .. :try_end_7} :catch_3
    .catch Ljava/lang/IllegalArgumentException; {:try_start_7 .. :try_end_7} :catch_2
    .catch Ljava/lang/RuntimeException; {:try_start_7 .. :try_end_7} :catch_1

    .line 207
    :catch_1
    move-exception p0

    .line 208
    sget-object v4, Loaj;->a:Lxhg;

    .line 209
    .line 210
    sget-object v5, Lood;->a:Lood;

    .line 211
    .line 212
    invoke-virtual {v4, v5}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 213
    .line 214
    .line 215
    move-result-object v4

    .line 216
    invoke-interface {v4, p0}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 217
    .line 218
    .line 219
    move-result-object p0

    .line 220
    check-cast p0, Lxhd;

    .line 221
    .line 222
    const/16 v4, 0xf8

    .line 223
    .line 224
    invoke-interface {p0, v1, v0, v4, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 225
    .line 226
    .line 227
    move-result-object p0

    .line 228
    check-cast p0, Lxhd;

    .line 229
    .line 230
    const-string v0, "Failed to decompress the zip content, it may be corrupted."

    .line 231
    .line 232
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 233
    .line 234
    .line 235
    goto :goto_6

    .line 236
    :catch_2
    move-exception p0

    .line 237
    sget-object v4, Loaj;->a:Lxhg;

    .line 238
    .line 239
    sget-object v5, Lood;->a:Lood;

    .line 240
    .line 241
    invoke-virtual {v4, v5}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 242
    .line 243
    .line 244
    move-result-object v4

    .line 245
    invoke-interface {v4, p0}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 246
    .line 247
    .line 248
    move-result-object p0

    .line 249
    check-cast p0, Lxhd;

    .line 250
    .line 251
    const/16 v4, 0xf5

    .line 252
    .line 253
    invoke-interface {p0, v1, v0, v4, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 254
    .line 255
    .line 256
    move-result-object p0

    .line 257
    check-cast p0, Lxhd;

    .line 258
    .line 259
    const-string v0, "Failed to decode the base64 content, it may be corrupted."

    .line 260
    .line 261
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 262
    .line 263
    .line 264
    goto :goto_6

    .line 265
    :catch_3
    move-exception p0

    .line 266
    sget-object v4, Loaj;->a:Lxhg;

    .line 267
    .line 268
    sget-object v5, Lood;->a:Lood;

    .line 269
    .line 270
    invoke-virtual {v4, v5}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 271
    .line 272
    .line 273
    move-result-object v4

    .line 274
    invoke-interface {v4, p0}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 275
    .line 276
    .line 277
    move-result-object p0

    .line 278
    check-cast p0, Lxhd;

    .line 279
    .line 280
    const/16 v4, 0xf3

    .line 281
    .line 282
    invoke-interface {p0, v1, v0, v4, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 283
    .line 284
    .line 285
    move-result-object p0

    .line 286
    check-cast p0, Lxhd;

    .line 287
    .line 288
    const-string v0, "Failed to parse the protocol buffer."

    .line 289
    .line 290
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 291
    .line 292
    .line 293
    :cond_7
    :goto_6
    return-object v3
.end method
