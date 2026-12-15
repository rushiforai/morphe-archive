.class public final Lhmg;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field private static final b:Lxhg;


# instance fields
.field public final a:Lhkr;

.field private final c:Lskp;

.field private final d:Ljava/io/File;

.field private final e:Ljava/util/function/Consumer;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/hmm/superpacks/DownloadDictionaryDataProvider"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lhmg;->b:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Ljava/io/File;IILjava/util/function/Consumer;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lhmg;->d:Ljava/io/File;

    .line 5
    .line 6
    sget-object p1, Lskp;->b:Lskp;

    .line 7
    .line 8
    iput-object p1, p0, Lhmg;->c:Lskp;

    .line 9
    .line 10
    new-instance p1, Lhkr;

    .line 11
    .line 12
    invoke-direct {p1, p3, p2}, Lhkr;-><init>(II)V

    .line 13
    .line 14
    .line 15
    iput-object p1, p0, Lhmg;->a:Lhkr;

    .line 16
    .line 17
    iput-object p4, p0, Lhmg;->e:Ljava/util/function/Consumer;

    .line 18
    .line 19
    return-void
.end method

.method private final f(Ljava/lang/String;)Lyyn;
    .locals 13

    .line 1
    new-instance v0, Ljava/io/File;

    .line 2
    .line 3
    iget-object v1, p0, Lhmg;->d:Ljava/io/File;

    .line 4
    .line 5
    invoke-direct {v0, v1, p1}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    const-string v2, "loadDataScheme"

    .line 9
    .line 10
    const-string v3, "com/google/android/apps/inputmethod/libs/hmm/superpacks/DownloadDictionaryDataProvider"

    .line 11
    .line 12
    const/4 v4, 0x0

    .line 13
    const-string v11, "DownloadDictionaryDataProvider.java"

    .line 14
    .line 15
    if-eqz v1, :cond_2

    .line 16
    .line 17
    iget-object v1, p0, Lhmg;->c:Lskp;

    .line 18
    .line 19
    invoke-virtual {v1, v0}, Lskp;->f(Ljava/io/File;)Z

    .line 20
    .line 21
    .line 22
    move-result v1

    .line 23
    if-eqz v1, :cond_2

    .line 24
    .line 25
    :try_start_0
    new-instance v1, Ljava/io/FileInputStream;

    .line 26
    .line 27
    invoke-direct {v1, v0}, Ljava/io/FileInputStream;-><init>(Ljava/io/File;)V
    :try_end_0
    .catch Ljava/io/FileNotFoundException; {:try_start_0 .. :try_end_0} :catch_3
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_2

    .line 28
    .line 29
    .line 30
    :try_start_1
    invoke-virtual {v0}, Ljava/io/File;->length()J

    .line 31
    .line 32
    .line 33
    move-result-wide v5

    .line 34
    long-to-int v0, v5

    .line 35
    new-array v0, v0, [B

    .line 36
    .line 37
    invoke-virtual {v1, v0}, Ljava/io/InputStream;->read([B)I
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 38
    .line 39
    .line 40
    :try_start_2
    invoke-virtual {v1}, Ljava/io/InputStream;->close()V
    :try_end_2
    .catch Ljava/io/FileNotFoundException; {:try_start_2 .. :try_end_2} :catch_3
    .catch Ljava/io/IOException; {:try_start_2 .. :try_end_2} :catch_2

    .line 41
    .line 42
    .line 43
    :try_start_3
    sget-object v1, Lyyn;->a:Lyyn;

    .line 44
    .line 45
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 46
    .line 47
    .line 48
    move-result-object v1

    .line 49
    invoke-static {}, Laawt;->a()Laawt;

    .line 50
    .line 51
    .line 52
    move-result-object v2

    .line 53
    invoke-virtual {v1, v0, v2}, Laavo;->z([BLaawt;)Laavo;

    .line 54
    .line 55
    .line 56
    move-result-object p1
    :try_end_3
    .catch Laaya; {:try_start_3 .. :try_end_3} :catch_0

    .line 57
    iget-object p0, p0, Lhmg;->d:Ljava/io/File;

    .line 58
    .line 59
    invoke-virtual {p0}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    .line 60
    .line 61
    .line 62
    move-result-object p0

    .line 63
    check-cast p1, Laawz;

    .line 64
    .line 65
    invoke-virtual {p1}, Laawz;->O()V

    .line 66
    .line 67
    .line 68
    iget-object v0, p1, Laawz;->b:Laaxe;

    .line 69
    .line 70
    check-cast v0, Lyyn;

    .line 71
    .line 72
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 73
    .line 74
    .line 75
    iget v1, v0, Lyyn;->b:I

    .line 76
    .line 77
    or-int/lit8 v1, v1, 0x2

    .line 78
    .line 79
    iput v1, v0, Lyyn;->b:I

    .line 80
    .line 81
    iput-object p0, v0, Lyyn;->e:Ljava/lang/String;

    .line 82
    .line 83
    invoke-virtual {p1}, Laawz;->O()V

    .line 84
    .line 85
    .line 86
    iget-object p0, p1, Laawz;->b:Laaxe;

    .line 87
    .line 88
    check-cast p0, Lyyn;

    .line 89
    .line 90
    const-string v0, ""

    .line 91
    .line 92
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 93
    .line 94
    .line 95
    iget v1, p0, Lyyn;->b:I

    .line 96
    .line 97
    or-int/lit8 v1, v1, 0x1

    .line 98
    .line 99
    iput v1, p0, Lyyn;->b:I

    .line 100
    .line 101
    iput-object v0, p0, Lyyn;->d:Ljava/lang/String;

    .line 102
    .line 103
    iget-object p0, p1, Laawz;->b:Laaxe;

    .line 104
    .line 105
    check-cast p0, Lyyn;

    .line 106
    .line 107
    iget-object p0, p0, Lyyn;->c:Laaxu;

    .line 108
    .line 109
    invoke-interface {p0}, Laaxu;->size()I

    .line 110
    .line 111
    .line 112
    move-result p0

    .line 113
    const/4 v0, 0x0

    .line 114
    :goto_0
    if-ge v0, p0, :cond_1

    .line 115
    .line 116
    iget-object v1, p1, Laawz;->b:Laaxe;

    .line 117
    .line 118
    check-cast v1, Lyyn;

    .line 119
    .line 120
    iget-object v1, v1, Lyyn;->c:Laaxu;

    .line 121
    .line 122
    invoke-interface {v1, v0}, Laaxu;->get(I)Ljava/lang/Object;

    .line 123
    .line 124
    .line 125
    move-result-object v1

    .line 126
    check-cast v1, Lyym;

    .line 127
    .line 128
    invoke-virtual {v1}, Laaxe;->q()Laawz;

    .line 129
    .line 130
    .line 131
    move-result-object v1

    .line 132
    invoke-virtual {v1}, Laawz;->O()V

    .line 133
    .line 134
    .line 135
    iget-object v2, v1, Laawz;->b:Laaxe;

    .line 136
    .line 137
    check-cast v2, Lyym;

    .line 138
    .line 139
    const/4 v3, 0x5

    .line 140
    iput v3, v2, Lyym;->c:I

    .line 141
    .line 142
    iget v3, v2, Lyym;->b:I

    .line 143
    .line 144
    or-int/lit8 v3, v3, 0x10

    .line 145
    .line 146
    iput v3, v2, Lyym;->b:I

    .line 147
    .line 148
    invoke-virtual {p1}, Laawz;->O()V

    .line 149
    .line 150
    .line 151
    iget-object v2, p1, Laawz;->b:Laaxe;

    .line 152
    .line 153
    check-cast v2, Lyyn;

    .line 154
    .line 155
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 156
    .line 157
    .line 158
    move-result-object v1

    .line 159
    check-cast v1, Lyym;

    .line 160
    .line 161
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 162
    .line 163
    .line 164
    iget-object v3, v2, Lyyn;->c:Laaxu;

    .line 165
    .line 166
    invoke-interface {v3}, Laaxu;->c()Z

    .line 167
    .line 168
    .line 169
    move-result v4

    .line 170
    if-nez v4, :cond_0

    .line 171
    .line 172
    invoke-static {v3}, Laaxe;->E(Laaxu;)Laaxu;

    .line 173
    .line 174
    .line 175
    move-result-object v3

    .line 176
    iput-object v3, v2, Lyyn;->c:Laaxu;

    .line 177
    .line 178
    :cond_0
    iget-object v2, v2, Lyyn;->c:Laaxu;

    .line 179
    .line 180
    invoke-interface {v2, v0, v1}, Laaxu;->set(ILjava/lang/Object;)Ljava/lang/Object;

    .line 181
    .line 182
    .line 183
    add-int/lit8 v0, v0, 0x1

    .line 184
    .line 185
    goto :goto_0

    .line 186
    :cond_1
    invoke-virtual {p1}, Laawz;->J()Laaxe;

    .line 187
    .line 188
    .line 189
    move-result-object p0

    .line 190
    move-object v4, p0

    .line 191
    check-cast v4, Lyyn;

    .line 192
    .line 193
    goto :goto_3

    .line 194
    :catch_0
    move-exception v0

    .line 195
    move-object p0, v0

    .line 196
    move-object v12, p0

    .line 197
    sget-object p0, Lhmg;->b:Lxhg;

    .line 198
    .line 199
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 200
    .line 201
    .line 202
    move-result-object v5

    .line 203
    const-string v6, "Error parsing data scheme file %s"

    .line 204
    .line 205
    const/16 v10, 0x51

    .line 206
    .line 207
    const-string v8, "com/google/android/apps/inputmethod/libs/hmm/superpacks/DownloadDictionaryDataProvider"

    .line 208
    .line 209
    const-string v9, "loadDataScheme"

    .line 210
    .line 211
    move-object v7, p1

    .line 212
    invoke-static/range {v5 .. v12}, La;->cl(Lxhu;Ljava/lang/String;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 213
    .line 214
    .line 215
    goto :goto_3

    .line 216
    :catchall_0
    move-exception v0

    .line 217
    move-object v7, p1

    .line 218
    move-object p0, v0

    .line 219
    :try_start_4
    invoke-virtual {v1}, Ljava/io/InputStream;->close()V
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_1

    .line 220
    .line 221
    .line 222
    goto :goto_1

    .line 223
    :catchall_1
    move-exception v0

    .line 224
    move-object p1, v0

    .line 225
    :try_start_5
    invoke-virtual {p0, p1}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 226
    .line 227
    .line 228
    :goto_1
    throw p0
    :try_end_5
    .catch Ljava/io/FileNotFoundException; {:try_start_5 .. :try_end_5} :catch_4
    .catch Ljava/io/IOException; {:try_start_5 .. :try_end_5} :catch_1

    .line 229
    :catch_1
    move-exception v0

    .line 230
    goto :goto_2

    .line 231
    :catch_2
    move-exception v0

    .line 232
    move-object v7, p1

    .line 233
    :goto_2
    move-object p0, v0

    .line 234
    move-object v12, p0

    .line 235
    sget-object p0, Lhmg;->b:Lxhg;

    .line 236
    .line 237
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 238
    .line 239
    .line 240
    move-result-object v5

    .line 241
    const-string v6, "Failed to read data scheme file %s"

    .line 242
    .line 243
    const/16 v10, 0x48

    .line 244
    .line 245
    const-string v8, "com/google/android/apps/inputmethod/libs/hmm/superpacks/DownloadDictionaryDataProvider"

    .line 246
    .line 247
    const-string v9, "loadDataScheme"

    .line 248
    .line 249
    invoke-static/range {v5 .. v12}, La;->cl(Lxhu;Ljava/lang/String;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 250
    .line 251
    .line 252
    goto :goto_3

    .line 253
    :catch_3
    move-object v7, p1

    .line 254
    :catch_4
    sget-object p0, Lhmg;->b:Lxhg;

    .line 255
    .line 256
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 257
    .line 258
    .line 259
    move-result-object p0

    .line 260
    check-cast p0, Lxhd;

    .line 261
    .line 262
    const/16 p1, 0x45

    .line 263
    .line 264
    invoke-interface {p0, v3, v2, p1, v11}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 265
    .line 266
    .line 267
    move-result-object p0

    .line 268
    check-cast p0, Lxhd;

    .line 269
    .line 270
    const-string p1, "Data scheme file %s not found!"

    .line 271
    .line 272
    invoke-interface {p0, p1, v7}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 273
    .line 274
    .line 275
    goto :goto_3

    .line 276
    :cond_2
    sget-object p0, Lhmg;->b:Lxhg;

    .line 277
    .line 278
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 279
    .line 280
    .line 281
    move-result-object p0

    .line 282
    check-cast p0, Lxhd;

    .line 283
    .line 284
    const/16 p1, 0x3c

    .line 285
    .line 286
    invoke-interface {p0, v3, v2, p1, v11}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 287
    .line 288
    .line 289
    move-result-object p0

    .line 290
    check-cast p0, Lxhd;

    .line 291
    .line 292
    const-string p1, "Missing data scheme file from Superpacks"

    .line 293
    .line 294
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 295
    .line 296
    .line 297
    :goto_3
    return-object v4
.end method


# virtual methods
.method public final a(Ljava/lang/String;)Lyyx;
    .locals 12

    .line 1
    new-instance v0, Ljava/io/File;

    .line 2
    .line 3
    iget-object v1, p0, Lhmg;->d:Ljava/io/File;

    .line 4
    .line 5
    invoke-direct {v0, v1, p1}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    iget-object p0, p0, Lhmg;->c:Lskp;

    .line 9
    .line 10
    invoke-virtual {p0, v0}, Lskp;->f(Ljava/io/File;)Z

    .line 11
    .line 12
    .line 13
    move-result p0

    .line 14
    const-string v1, "loadSettingScheme"

    .line 15
    .line 16
    const-string v2, "com/google/android/apps/inputmethod/libs/hmm/superpacks/DownloadDictionaryDataProvider"

    .line 17
    .line 18
    const/4 v3, 0x0

    .line 19
    const-string v10, "DownloadDictionaryDataProvider.java"

    .line 20
    .line 21
    if-nez p0, :cond_0

    .line 22
    .line 23
    sget-object p0, Lhmg;->b:Lxhg;

    .line 24
    .line 25
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 26
    .line 27
    .line 28
    move-result-object p0

    .line 29
    check-cast p0, Lxhd;

    .line 30
    .line 31
    const/16 v0, 0x65

    .line 32
    .line 33
    invoke-interface {p0, v2, v1, v0, v10}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 34
    .line 35
    .line 36
    move-result-object p0

    .line 37
    check-cast p0, Lxhd;

    .line 38
    .line 39
    const-string v0, "Missing setting scheme file %s from Superpacks"

    .line 40
    .line 41
    invoke-interface {p0, v0, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 42
    .line 43
    .line 44
    goto :goto_2

    .line 45
    :cond_0
    :try_start_0
    new-instance p0, Ljava/io/FileInputStream;

    .line 46
    .line 47
    invoke-direct {p0, v0}, Ljava/io/FileInputStream;-><init>(Ljava/io/File;)V
    :try_end_0
    .catch Ljava/io/FileNotFoundException; {:try_start_0 .. :try_end_0} :catch_3
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_2

    .line 48
    .line 49
    .line 50
    :try_start_1
    invoke-virtual {v0}, Ljava/io/File;->length()J

    .line 51
    .line 52
    .line 53
    move-result-wide v4

    .line 54
    long-to-int v0, v4

    .line 55
    new-array v0, v0, [B

    .line 56
    .line 57
    invoke-virtual {p0, v0}, Ljava/io/InputStream;->read([B)I
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 58
    .line 59
    .line 60
    :try_start_2
    invoke-virtual {p0}, Ljava/io/InputStream;->close()V
    :try_end_2
    .catch Ljava/io/FileNotFoundException; {:try_start_2 .. :try_end_2} :catch_3
    .catch Ljava/io/IOException; {:try_start_2 .. :try_end_2} :catch_2

    .line 61
    .line 62
    .line 63
    :try_start_3
    invoke-static {}, Laawt;->a()Laawt;

    .line 64
    .line 65
    .line 66
    move-result-object p0

    .line 67
    sget-object v1, Lyyx;->a:Lyyx;

    .line 68
    .line 69
    invoke-static {v1, v0, p0}, Laaxe;->x(Laaxe;[BLaawt;)Laaxe;

    .line 70
    .line 71
    .line 72
    move-result-object p0

    .line 73
    check-cast p0, Lyyx;
    :try_end_3
    .catch Laaya; {:try_start_3 .. :try_end_3} :catch_0

    .line 74
    .line 75
    move-object v3, p0

    .line 76
    goto :goto_2

    .line 77
    :catch_0
    move-exception v0

    .line 78
    move-object p0, v0

    .line 79
    move-object v11, p0

    .line 80
    sget-object p0, Lhmg;->b:Lxhg;

    .line 81
    .line 82
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 83
    .line 84
    .line 85
    move-result-object v4

    .line 86
    const-string v5, "Error parsing setting scheme file %s"

    .line 87
    .line 88
    const/16 v9, 0x79

    .line 89
    .line 90
    const-string v7, "com/google/android/apps/inputmethod/libs/hmm/superpacks/DownloadDictionaryDataProvider"

    .line 91
    .line 92
    const-string v8, "loadSettingScheme"

    .line 93
    .line 94
    move-object v6, p1

    .line 95
    invoke-static/range {v4 .. v11}, La;->cl(Lxhu;Ljava/lang/String;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 96
    .line 97
    .line 98
    goto :goto_2

    .line 99
    :catchall_0
    move-exception v0

    .line 100
    move-object v6, p1

    .line 101
    move-object p1, v0

    .line 102
    :try_start_4
    invoke-virtual {p0}, Ljava/io/InputStream;->close()V
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_1

    .line 103
    .line 104
    .line 105
    goto :goto_0

    .line 106
    :catchall_1
    move-exception v0

    .line 107
    move-object p0, v0

    .line 108
    :try_start_5
    invoke-virtual {p1, p0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 109
    .line 110
    .line 111
    :goto_0
    throw p1
    :try_end_5
    .catch Ljava/io/FileNotFoundException; {:try_start_5 .. :try_end_5} :catch_4
    .catch Ljava/io/IOException; {:try_start_5 .. :try_end_5} :catch_1

    .line 112
    :catch_1
    move-exception v0

    .line 113
    goto :goto_1

    .line 114
    :catch_2
    move-exception v0

    .line 115
    move-object v6, p1

    .line 116
    :goto_1
    move-object p0, v0

    .line 117
    move-object v11, p0

    .line 118
    sget-object p0, Lhmg;->b:Lxhg;

    .line 119
    .line 120
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 121
    .line 122
    .line 123
    move-result-object v4

    .line 124
    const-string v5, "Failed to read setting scheme file %s"

    .line 125
    .line 126
    const/16 v9, 0x71

    .line 127
    .line 128
    const-string v7, "com/google/android/apps/inputmethod/libs/hmm/superpacks/DownloadDictionaryDataProvider"

    .line 129
    .line 130
    const-string v8, "loadSettingScheme"

    .line 131
    .line 132
    invoke-static/range {v4 .. v11}, La;->cl(Lxhu;Ljava/lang/String;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 133
    .line 134
    .line 135
    goto :goto_2

    .line 136
    :catch_3
    move-object v6, p1

    .line 137
    :catch_4
    sget-object p0, Lhmg;->b:Lxhg;

    .line 138
    .line 139
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 140
    .line 141
    .line 142
    move-result-object p0

    .line 143
    check-cast p0, Lxhd;

    .line 144
    .line 145
    const/16 p1, 0x6e

    .line 146
    .line 147
    invoke-interface {p0, v2, v1, p1, v10}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 148
    .line 149
    .line 150
    move-result-object p0

    .line 151
    check-cast p0, Lxhd;

    .line 152
    .line 153
    const-string p1, "Setting scheme file %s not found!"

    .line 154
    .line 155
    invoke-interface {p0, p1, v6}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 156
    .line 157
    .line 158
    :goto_2
    return-object v3
.end method

.method public final b(Ljava/lang/String;)Ljava/io/InputStream;
    .locals 7

    .line 1
    new-instance v0, Ljava/io/File;

    .line 2
    .line 3
    iget-object p0, p0, Lhmg;->d:Ljava/io/File;

    .line 4
    .line 5
    invoke-direct {v0, p0, p1}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    invoke-virtual {v0}, Ljava/io/File;->exists()Z

    .line 9
    .line 10
    .line 11
    move-result p0

    .line 12
    const/4 p1, 0x0

    .line 13
    if-eqz p0, :cond_0

    .line 14
    .line 15
    :try_start_0
    new-instance p0, Ljava/io/FileInputStream;

    .line 16
    .line 17
    invoke-direct {p0, v0}, Ljava/io/FileInputStream;-><init>(Ljava/io/File;)V
    :try_end_0
    .catch Ljava/io/FileNotFoundException; {:try_start_0 .. :try_end_0} :catch_0

    .line 18
    .line 19
    .line 20
    move-object p1, p0

    .line 21
    goto :goto_0

    .line 22
    :catch_0
    move-exception v0

    .line 23
    move-object p0, v0

    .line 24
    move-object v6, p0

    .line 25
    sget-object p0, Lhmg;->b:Lxhg;

    .line 26
    .line 27
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 28
    .line 29
    .line 30
    move-result-object v0

    .line 31
    const/16 v4, 0x88

    .line 32
    .line 33
    const-string v5, "DownloadDictionaryDataProvider.java"

    .line 34
    .line 35
    const-string v1, "Cannot open data"

    .line 36
    .line 37
    const-string v2, "com/google/android/apps/inputmethod/libs/hmm/superpacks/DownloadDictionaryDataProvider"

    .line 38
    .line 39
    const-string v3, "openStreamForFile"

    .line 40
    .line 41
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 42
    .line 43
    .line 44
    :cond_0
    :goto_0
    return-object p1
.end method

.method public final c()V
    .locals 1

    .line 1
    iget-object v0, p0, Lhmg;->e:Ljava/util/function/Consumer;

    .line 2
    .line 3
    invoke-static {v0, p0}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Consumer;Ljava/lang/Object;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final d(Ljava/lang/String;Lcom/google/android/apps/inputmethod/libs/hmm/DataManagerImpl;)Z
    .locals 0

    .line 1
    invoke-direct {p0, p1}, Lhmg;->f(Ljava/lang/String;)Lyyn;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    if-nez p0, :cond_0

    .line 6
    .line 7
    const/4 p0, 0x0

    .line 8
    goto :goto_0

    .line 9
    :cond_0
    iget-wide p1, p2, Lcom/google/android/apps/inputmethod/libs/hmm/DataManagerImpl;->a:J

    .line 10
    .line 11
    invoke-virtual {p0}, Laavp;->j()[B

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    invoke-static {p1, p2, p0}, Lcom/google/android/apps/inputmethod/libs/hmm/DataManagerImpl;->nativeEnrollDataScheme(J[B)Z

    .line 16
    .line 17
    .line 18
    move-result p0

    .line 19
    :goto_0
    return p0
.end method

.method public final e(Ljava/lang/String;Lcom/google/android/apps/inputmethod/libs/hmm/DataManagerImpl;)V
    .locals 0

    .line 1
    invoke-direct {p0, p1}, Lhmg;->f(Ljava/lang/String;)Lyyn;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    if-eqz p0, :cond_0

    .line 6
    .line 7
    iget-wide p1, p2, Lcom/google/android/apps/inputmethod/libs/hmm/DataManagerImpl;->a:J

    .line 8
    .line 9
    invoke-virtual {p0}, Laavp;->j()[B

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    invoke-static {p1, p2, p0}, Lcom/google/android/apps/inputmethod/libs/hmm/DataManagerImpl;->nativeWithdrawDataScheme(J[B)Z

    .line 14
    .line 15
    .line 16
    :cond_0
    return-void
.end method

.method public final equals(Ljava/lang/Object;)Z
    .locals 3

    .line 1
    instance-of v0, p1, Lhmg;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    check-cast p1, Lhmg;

    .line 7
    .line 8
    iget-object v0, p0, Lhmg;->d:Ljava/io/File;

    .line 9
    .line 10
    if-eqz v0, :cond_0

    .line 11
    .line 12
    iget-object v2, p1, Lhmg;->d:Ljava/io/File;

    .line 13
    .line 14
    invoke-virtual {v0, v2}, Ljava/io/File;->equals(Ljava/lang/Object;)Z

    .line 15
    .line 16
    .line 17
    move-result v0

    .line 18
    if-eqz v0, :cond_0

    .line 19
    .line 20
    iget-object p0, p0, Lhmg;->a:Lhkr;

    .line 21
    .line 22
    iget-object p1, p1, Lhmg;->a:Lhkr;

    .line 23
    .line 24
    iget p1, p1, Lhkr;->b:I

    .line 25
    .line 26
    iget p0, p0, Lhkr;->b:I

    .line 27
    .line 28
    if-ne p0, p1, :cond_0

    .line 29
    .line 30
    const/4 v1, 0x1

    .line 31
    :cond_0
    return v1
.end method

.method public final hashCode()I
    .locals 0

    .line 1
    iget-object p0, p0, Lhmg;->d:Ljava/io/File;

    .line 2
    .line 3
    if-nez p0, :cond_0

    .line 4
    .line 5
    const/4 p0, 0x0

    .line 6
    goto :goto_0

    .line 7
    :cond_0
    invoke-virtual {p0}, Ljava/io/File;->hashCode()I

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    :goto_0
    return p0
.end method

.method public final toString()Ljava/lang/String;
    .locals 4

    .line 1
    iget-object v0, p0, Lhmg;->a:Lhkr;

    .line 2
    .line 3
    iget v1, v0, Lhkr;->c:I

    .line 4
    .line 5
    invoke-static {v1}, Lgqi;->w(I)Ljava/lang/String;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    const/4 v2, 0x3

    .line 10
    new-array v2, v2, [Ljava/lang/Object;

    .line 11
    .line 12
    const/4 v3, 0x0

    .line 13
    aput-object v1, v2, v3

    .line 14
    .line 15
    sget-object v1, Ljava/util/Locale;->US:Ljava/util/Locale;

    .line 16
    .line 17
    iget-object p0, p0, Lhmg;->d:Ljava/io/File;

    .line 18
    .line 19
    iget v0, v0, Lhkr;->b:I

    .line 20
    .line 21
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 22
    .line 23
    .line 24
    move-result-object v0

    .line 25
    const/4 v3, 0x1

    .line 26
    aput-object p0, v2, v3

    .line 27
    .line 28
    const/4 p0, 0x2

    .line 29
    aput-object v0, v2, p0

    .line 30
    .line 31
    const-string p0, "DataFileProvider[source=%s path=%s version=%d]"

    .line 32
    .line 33
    invoke-static {v1, p0, v2}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 34
    .line 35
    .line 36
    move-result-object p0

    .line 37
    return-object p0
.end method
