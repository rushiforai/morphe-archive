.class public final Ljfx;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljwr;


# instance fields
.field private final synthetic $cid:I


# direct methods
.method public constructor <init>(Ljbi;I)V
    .locals 0

    .line 1
    iput p2, p0, Ljfx;->$cid:I

    .line 2
    .line 3
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Ljfy;I)V
    .locals 0

    .line 10
    iput p2, p0, Ljfx;->$cid:I

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method


# virtual methods
.method public final a()Lona;
    .locals 0

    .line 1
    iget p0, p0, Ljfx;->$cid:I

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    sget-object p0, Ljbh;->c:Lona;

    .line 6
    .line 7
    goto :goto_0

    .line 8
    :cond_0
    sget-object p0, Ljfz;->c:Lona;

    .line 9
    .line 10
    :goto_0
    return-object p0
.end method

.method public final b()Lqic;
    .locals 0

    .line 1
    iget p0, p0, Ljfx;->$cid:I

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    sget-object p0, Lgyq;->u:Lgyq;

    .line 6
    .line 7
    goto :goto_0

    .line 8
    :cond_0
    sget-object p0, Lgyq;->t:Lgyq;

    .line 9
    .line 10
    :goto_0
    return-object p0
.end method

.method public final synthetic c(Ltwi;Lqbu;)Ljava/lang/Object;
    .locals 11

    .line 1
    iget p0, p0, Ljfx;->$cid:I

    .line 2
    .line 3
    const-string v0, "getIndexData"

    .line 4
    .line 5
    const/4 v1, 0x0

    .line 6
    if-eqz p0, :cond_5

    .line 7
    .line 8
    sget-object p0, Ljbi;->a:Lxhg;

    .line 9
    .line 10
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 11
    .line 12
    .line 13
    move-result-object v2

    .line 14
    check-cast v2, Lxhd;

    .line 15
    .line 16
    const/16 v3, 0x3d

    .line 17
    .line 18
    const-string v4, "com/google/android/apps/inputmethod/libs/search/contentsuggestion/scamindex/impl/EmojiKitchenScamIndexDownloaderImpl$1"

    .line 19
    .line 20
    const-string v5, "EmojiKitchenScamIndexDownloaderImpl.java"

    .line 21
    .line 22
    invoke-interface {v2, v4, v0, v3, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 23
    .line 24
    .line 25
    move-result-object v2

    .line 26
    check-cast v2, Lxhd;

    .line 27
    .line 28
    const-string v3, "Getting partition info data from client file group with version: %d"

    .line 29
    .line 30
    iget v6, p1, Ltwi;->f:I

    .line 31
    .line 32
    invoke-interface {v2, v3, v6}, Lxhd;->u(Ljava/lang/String;I)V

    .line 33
    .line 34
    .line 35
    iget-object p1, p1, Ltwi;->h:Laaxu;

    .line 36
    .line 37
    invoke-interface {p1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 38
    .line 39
    .line 40
    move-result-object p1

    .line 41
    move-object v2, v1

    .line 42
    move-object v3, v2

    .line 43
    move-object v6, v3

    .line 44
    :goto_0
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 45
    .line 46
    .line 47
    move-result v7

    .line 48
    if-eqz v7, :cond_3

    .line 49
    .line 50
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 51
    .line 52
    .line 53
    move-result-object v7

    .line 54
    check-cast v7, Ltwh;

    .line 55
    .line 56
    iget-object v8, v7, Ltwh;->c:Ljava/lang/String;

    .line 57
    .line 58
    iget-object v9, v7, Ltwh;->d:Ljava/lang/String;

    .line 59
    .line 60
    iget-wide v9, v7, Ltwh;->e:J

    .line 61
    .line 62
    const-string v9, "ek_embedding_scam_ondevice_config.pb"

    .line 63
    .line 64
    invoke-virtual {v8, v9}, Ljava/lang/String;->contentEquals(Ljava/lang/CharSequence;)Z

    .line 65
    .line 66
    .line 67
    move-result v8

    .line 68
    if-eqz v8, :cond_0

    .line 69
    .line 70
    invoke-static {p2, v7}, Ljws;->a(Lqbu;Ltwh;)Ljava/lang/String;

    .line 71
    .line 72
    .line 73
    move-result-object v6

    .line 74
    goto :goto_1

    .line 75
    :cond_0
    iget-object v8, v7, Ltwh;->c:Ljava/lang/String;

    .line 76
    .line 77
    const-string v9, "ek_embedding_offsets.pb"

    .line 78
    .line 79
    invoke-virtual {v8, v9}, Ljava/lang/String;->contentEquals(Ljava/lang/CharSequence;)Z

    .line 80
    .line 81
    .line 82
    move-result v8

    .line 83
    if-eqz v8, :cond_1

    .line 84
    .line 85
    invoke-static {p2, v7}, Ljws;->a(Lqbu;Ltwh;)Ljava/lang/String;

    .line 86
    .line 87
    .line 88
    move-result-object v3

    .line 89
    goto :goto_1

    .line 90
    :cond_1
    iget-object v8, v7, Ltwh;->c:Ljava/lang/String;

    .line 91
    .line 92
    const-string v9, "ek_embedding_partitions"

    .line 93
    .line 94
    invoke-virtual {v8, v9}, Ljava/lang/String;->contentEquals(Ljava/lang/CharSequence;)Z

    .line 95
    .line 96
    .line 97
    move-result v8

    .line 98
    if-eqz v8, :cond_2

    .line 99
    .line 100
    invoke-static {p2, v7}, Ljws;->a(Lqbu;Ltwh;)Ljava/lang/String;

    .line 101
    .line 102
    .line 103
    move-result-object v2

    .line 104
    :cond_2
    :goto_1
    goto :goto_0

    .line 105
    :cond_3
    if-eqz v2, :cond_4

    .line 106
    .line 107
    if-eqz v3, :cond_4

    .line 108
    .line 109
    if-eqz v6, :cond_4

    .line 110
    .line 111
    new-instance v1, Lqsa;

    .line 112
    .line 113
    invoke-direct {v1, v2, v3, v6}, Lqsa;-><init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V

    .line 114
    .line 115
    .line 116
    return-object v1

    .line 117
    :cond_4
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 118
    .line 119
    .line 120
    move-result-object p0

    .line 121
    check-cast p0, Lxhd;

    .line 122
    .line 123
    const/16 p1, 0x55

    .line 124
    .line 125
    invoke-interface {p0, v4, v0, p1, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 126
    .line 127
    .line 128
    move-result-object p0

    .line 129
    check-cast p0, Lxhd;

    .line 130
    .line 131
    const-string p1, "Failed to get config or partition files."

    .line 132
    .line 133
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 134
    .line 135
    .line 136
    goto :goto_4

    .line 137
    :cond_5
    iget-object p0, p1, Ltwi;->h:Laaxu;

    .line 138
    .line 139
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 140
    .line 141
    .line 142
    move-result-object p0

    .line 143
    move-object v4, v1

    .line 144
    :goto_2
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 145
    .line 146
    .line 147
    move-result p1

    .line 148
    if-eqz p1, :cond_7

    .line 149
    .line 150
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 151
    .line 152
    .line 153
    move-result-object p1

    .line 154
    check-cast p1, Ltwh;

    .line 155
    .line 156
    iget-object v2, p1, Ltwh;->c:Ljava/lang/String;

    .line 157
    .line 158
    const-string v3, "emoji_embedding_map.pb"

    .line 159
    .line 160
    invoke-virtual {v2, v3}, Ljava/lang/String;->contentEquals(Ljava/lang/CharSequence;)Z

    .line 161
    .line 162
    .line 163
    move-result v2

    .line 164
    if-eqz v2, :cond_6

    .line 165
    .line 166
    invoke-static {p2, p1}, Ljws;->a(Lqbu;Ltwh;)Ljava/lang/String;

    .line 167
    .line 168
    .line 169
    move-result-object v4

    .line 170
    :cond_6
    goto :goto_2

    .line 171
    :cond_7
    if-nez v4, :cond_8

    .line 172
    .line 173
    sget-object p0, Ljfy;->a:Lxhg;

    .line 174
    .line 175
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 176
    .line 177
    .line 178
    move-result-object p0

    .line 179
    check-cast p0, Lxhd;

    .line 180
    .line 181
    const/16 p1, 0x43

    .line 182
    .line 183
    const-string p2, "EmojiEmbeddingIndexDownloaderImpl.java"

    .line 184
    .line 185
    const-string v2, "com/google/android/apps/inputmethod/libs/search/emoji/search/embedding/impl/EmojiEmbeddingIndexDownloaderImpl$1"

    .line 186
    .line 187
    invoke-interface {p0, v2, v0, p1, p2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 188
    .line 189
    .line 190
    move-result-object p0

    .line 191
    check-cast p0, Lxhd;

    .line 192
    .line 193
    const-string p1, "Failed to get text embedding map file."

    .line 194
    .line 195
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 196
    .line 197
    .line 198
    goto :goto_4

    .line 199
    :cond_8
    :try_start_0
    new-instance p0, Ljava/io/FileInputStream;

    .line 200
    .line 201
    invoke-direct {p0, v4}, Ljava/io/FileInputStream;-><init>(Ljava/lang/String;)V
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_0

    .line 202
    .line 203
    .line 204
    :try_start_1
    invoke-static {}, Laawt;->a()Laawt;

    .line 205
    .line 206
    .line 207
    move-result-object p1

    .line 208
    sget-object p2, Lyxa;->a:Lyxa;

    .line 209
    .line 210
    invoke-static {p2, p0, p1}, Laaxe;->w(Laaxe;Ljava/io/InputStream;Laawt;)Laaxe;

    .line 211
    .line 212
    .line 213
    move-result-object p1

    .line 214
    check-cast p1, Lyxa;
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 215
    .line 216
    :try_start_2
    invoke-virtual {p0}, Ljava/io/FileInputStream;->close()V
    :try_end_2
    .catch Ljava/io/IOException; {:try_start_2 .. :try_end_2} :catch_0

    .line 217
    .line 218
    .line 219
    move-object v1, p1

    .line 220
    goto :goto_4

    .line 221
    :catchall_0
    move-exception v0

    .line 222
    move-object p1, v0

    .line 223
    :try_start_3
    invoke-virtual {p0}, Ljava/io/FileInputStream;->close()V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 224
    .line 225
    .line 226
    goto :goto_3

    .line 227
    :catchall_1
    move-exception v0

    .line 228
    move-object p0, v0

    .line 229
    :try_start_4
    invoke-virtual {p1, p0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 230
    .line 231
    .line 232
    :goto_3
    throw p1
    :try_end_4
    .catch Ljava/io/IOException; {:try_start_4 .. :try_end_4} :catch_0

    .line 233
    :catch_0
    move-exception v0

    .line 234
    move-object p0, v0

    .line 235
    move-object v9, p0

    .line 236
    sget-object p0, Ljgf;->a:Lxhg;

    .line 237
    .line 238
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 239
    .line 240
    .line 241
    move-result-object v2

    .line 242
    const/16 v7, 0x1d

    .line 243
    .line 244
    const-string v8, "EmojiEmbeddingIndexUtils.java"

    .line 245
    .line 246
    const-string v3, "Failed to parse TextEmbeddingMap from %s"

    .line 247
    .line 248
    const-string v5, "com/google/android/apps/inputmethod/libs/search/emoji/search/embedding/impl/EmojiEmbeddingIndexUtils"

    .line 249
    .line 250
    const-string v6, "getTextEmbeddingMap"

    .line 251
    .line 252
    invoke-static/range {v2 .. v9}, La;->cl(Lxhu;Ljava/lang/String;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 253
    .line 254
    .line 255
    :goto_4
    return-object v1
.end method

.method public final d()Ljava/lang/String;
    .locals 0

    .line 1
    iget p0, p0, Ljfx;->$cid:I

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    const-string p0, "ek_embedding_gemma_index"

    .line 6
    .line 7
    goto :goto_0

    .line 8
    :cond_0
    const-string p0, "emoji_embedding_gemma_index"

    .line 9
    .line 10
    :goto_0
    return-object p0
.end method

.method public final e(Ltwu;)Z
    .locals 0

    .line 1
    iget p0, p0, Ljfx;->$cid:I

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-static {p1}, Ljbi;->a(Ltwu;)Z

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    goto :goto_0

    .line 10
    :cond_0
    invoke-static {p1}, Ljfy;->a(Ltwu;)Z

    .line 11
    .line 12
    .line 13
    move-result p0

    .line 14
    :goto_0
    return p0
.end method
