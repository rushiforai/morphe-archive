.class public final Lpo;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Laru;


# instance fields
.field public final a:Ljava/lang/Object;

.field public b:Ljava/util/Map;

.field private final c:Ljava/lang/String;

.field private final d:Landroid/content/Context;

.field private final e:Lrt;

.field private final f:Laxn;


# direct methods
.method public constructor <init>(Landroid/content/Context;Ljava/lang/Object;Ljava/util/Set;Ljava/lang/String;)V
    .locals 1

    .line 1
    const-string v0, "context"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object p4, p0, Lpo;->c:Ljava/lang/String;

    .line 10
    .line 11
    invoke-static {p1}, Latu;->b(Landroid/content/Context;)Landroid/content/Context;

    .line 12
    .line 13
    .line 14
    move-result-object p1

    .line 15
    const-string v0, "getPersistentApplicationContext(...)"

    .line 16
    .line 17
    invoke-static {p1, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 18
    .line 19
    .line 20
    iput-object p1, p0, Lpo;->d:Landroid/content/Context;

    .line 21
    .line 22
    const-string p1, "null cannot be cast to non-null type androidx.camera.camera2.config.CameraAppComponent"

    .line 23
    .line 24
    invoke-static {p2, p1}, Lacyo;->d(Ljava/lang/Object;Ljava/lang/String;)V

    .line 25
    .line 26
    .line 27
    check-cast p2, Laxn;

    .line 28
    .line 29
    iput-object p2, p0, Lpo;->f:Laxn;

    .line 30
    .line 31
    new-instance p1, Ljava/lang/Object;

    .line 32
    .line 33
    invoke-direct {p1}, Ljava/lang/Object;-><init>()V

    .line 34
    .line 35
    .line 36
    iput-object p1, p0, Lpo;->a:Ljava/lang/Object;

    .line 37
    .line 38
    new-instance p1, Lrt;

    .line 39
    .line 40
    invoke-direct {p1, p4}, Lrt;-><init>(Ljava/lang/String;)V

    .line 41
    .line 42
    .line 43
    iput-object p1, p0, Lpo;->e:Lrt;

    .line 44
    .line 45
    sget-object p1, Lacup;->a:Lacup;

    .line 46
    .line 47
    iput-object p1, p0, Lpo;->b:Ljava/util/Map;

    .line 48
    .line 49
    :try_start_0
    invoke-static {p3}, Lzws;->bd(Ljava/lang/Iterable;)Ljava/util/List;

    .line 50
    .line 51
    .line 52
    move-result-object p1

    .line 53
    invoke-virtual {p0, p1}, Lpo;->a(Ljava/util/List;)V
    :try_end_0
    .catch Laqq; {:try_start_0 .. :try_end_0} :catch_0

    .line 54
    .line 55
    .line 56
    return-void

    .line 57
    :catch_0
    move-exception p0

    .line 58
    new-instance p1, Lamp;

    .line 59
    .line 60
    invoke-direct {p1, p0}, Lamp;-><init>(Ljava/lang/Throwable;)V

    .line 61
    .line 62
    .line 63
    throw p1
.end method


# virtual methods
.method public final a(Ljava/util/List;)V
    .locals 13

    .line 1
    const-string v0, "cameraIds"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-object v1, p0, Lpo;->a:Ljava/lang/Object;

    .line 7
    .line 8
    monitor-enter v1

    .line 9
    :try_start_0
    iget-object v0, p0, Lpo;->b:Ljava/util/Map;

    .line 10
    .line 11
    invoke-interface {v0}, Ljava/util/Map;->keySet()Ljava/util/Set;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    const-string v2, "<this>"

    .line 16
    .line 17
    invoke-static {p1, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 18
    .line 19
    .line 20
    const-string v2, "elements"

    .line 21
    .line 22
    invoke-static {v0, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 23
    .line 24
    .line 25
    invoke-static {v0}, Lzws;->az(Ljava/lang/Iterable;)Ljava/util/Collection;

    .line 26
    .line 27
    .line 28
    move-result-object v0

    .line 29
    invoke-interface {v0}, Ljava/util/Collection;->isEmpty()Z

    .line 30
    .line 31
    .line 32
    move-result v2

    .line 33
    if-eqz v2, :cond_0

    .line 34
    .line 35
    invoke-static {p1}, Lzws;->bd(Ljava/lang/Iterable;)Ljava/util/List;

    .line 36
    .line 37
    .line 38
    move-result-object v0

    .line 39
    goto :goto_1

    .line 40
    :cond_0
    new-instance v2, Ljava/util/ArrayList;

    .line 41
    .line 42
    invoke-direct {v2}, Ljava/util/ArrayList;-><init>()V

    .line 43
    .line 44
    .line 45
    invoke-interface {p1}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 46
    .line 47
    .line 48
    move-result-object v3

    .line 49
    :goto_0
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 50
    .line 51
    .line 52
    move-result v4

    .line 53
    if-eqz v4, :cond_2

    .line 54
    .line 55
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 56
    .line 57
    .line 58
    move-result-object v4

    .line 59
    invoke-interface {v0, v4}, Ljava/util/Collection;->contains(Ljava/lang/Object;)Z

    .line 60
    .line 61
    .line 62
    move-result v5

    .line 63
    if-nez v5, :cond_1

    .line 64
    .line 65
    invoke-interface {v2, v4}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 66
    .line 67
    .line 68
    :cond_1
    goto :goto_0

    .line 69
    :cond_2
    move-object v0, v2

    .line 70
    :goto_1
    monitor-exit v1

    .line 71
    invoke-interface {v0}, Ljava/util/Collection;->isEmpty()Z

    .line 72
    .line 73
    .line 74
    move-result v2

    .line 75
    const/4 v3, 0x3

    .line 76
    if-nez v2, :cond_3

    .line 77
    .line 78
    const-string v2, "CXCP"

    .line 79
    .line 80
    invoke-static {v2, v3}, Lamq;->f(Ljava/lang/String;I)Z

    .line 81
    .line 82
    .line 83
    move-result v2

    .line 84
    if-eqz v2, :cond_3

    .line 85
    .line 86
    invoke-static {v0}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 87
    .line 88
    .line 89
    :cond_3
    new-instance v2, Ljava/util/LinkedHashMap;

    .line 90
    .line 91
    invoke-direct {v2}, Ljava/util/LinkedHashMap;-><init>()V

    .line 92
    .line 93
    .line 94
    invoke-interface {v0}, Ljava/util/List;->isEmpty()Z

    .line 95
    .line 96
    .line 97
    move-result v4

    .line 98
    if-nez v4, :cond_5

    .line 99
    .line 100
    :try_start_1
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 101
    .line 102
    .line 103
    move-result-object v0

    .line 104
    :goto_2
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 105
    .line 106
    .line 107
    move-result v4

    .line 108
    if-eqz v4, :cond_5

    .line 109
    .line 110
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 111
    .line 112
    .line 113
    move-result-object v4

    .line 114
    check-cast v4, Ljava/lang/String;

    .line 115
    .line 116
    iget-object v5, p0, Lpo;->f:Laxn;

    .line 117
    .line 118
    invoke-virtual {v5}, Laxn;->r()Lya;

    .line 119
    .line 120
    .line 121
    move-result-object v6

    .line 122
    invoke-static {v4}, Laju;->b(Ljava/lang/String;)V

    .line 123
    .line 124
    .line 125
    invoke-static {v6, v4}, Ljz;->aa(Lya;Ljava/lang/String;)Lzk;

    .line 126
    .line 127
    .line 128
    move-result-object v8

    .line 129
    sget-object v6, Landroid/hardware/camera2/CameraCharacteristics;->SCALER_STREAM_CONFIGURATION_MAP:Landroid/hardware/camera2/CameraCharacteristics$Key;

    .line 130
    .line 131
    const-string v7, "SCALER_STREAM_CONFIGURATION_MAP"

    .line 132
    .line 133
    invoke-static {v6, v7}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 134
    .line 135
    .line 136
    invoke-interface {v8, v6}, Lzk;->ds(Landroid/hardware/camera2/CameraCharacteristics$Key;)Ljava/lang/Object;

    .line 137
    .line 138
    .line 139
    move-result-object v6

    .line 140
    check-cast v6, Landroid/hardware/camera2/params/StreamConfigurationMap;

    .line 141
    .line 142
    new-instance v7, Laxn;

    .line 143
    .line 144
    new-instance v9, Lagb;

    .line 145
    .line 146
    invoke-direct {v9, v6, v8}, Lagb;-><init>(Landroid/hardware/camera2/params/StreamConfigurationMap;Lzk;)V

    .line 147
    .line 148
    .line 149
    invoke-direct {v7, v8, v9}, Laxn;-><init>(Lzk;Lagb;)V

    .line 150
    .line 151
    .line 152
    new-instance v6, Lqr;

    .line 153
    .line 154
    move-object v9, v7

    .line 155
    iget-object v7, p0, Lpo;->d:Landroid/content/Context;

    .line 156
    .line 157
    move-object v10, v9

    .line 158
    invoke-static {v4, v10}, La;->ca(Ljava/lang/String;Laxn;)Lare;

    .line 159
    .line 160
    .line 161
    move-result-object v9

    .line 162
    sget v11, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 163
    .line 164
    const/16 v12, 0x23

    .line 165
    .line 166
    if-lt v11, v12, :cond_4

    .line 167
    .line 168
    new-instance v11, Lvc;

    .line 169
    .line 170
    iget-object v5, v5, Laxn;->c:Ljava/lang/Object;

    .line 171
    .line 172
    check-cast v5, Lagb;

    .line 173
    .line 174
    invoke-static {v5}, Lsk;->c(Lagb;)Lzq;

    .line 175
    .line 176
    .line 177
    move-result-object v5

    .line 178
    invoke-direct {v11, v8, v5, v10}, Lvc;-><init>(Lzk;Lzq;Laxn;)V

    .line 179
    .line 180
    .line 181
    goto :goto_3

    .line 182
    :cond_4
    sget-object v11, Lanx;->b:Lanx;

    .line 183
    .line 184
    :goto_3
    move-object v10, v11

    .line 185
    iget-object v11, p0, Lpo;->e:Lrt;

    .line 186
    .line 187
    invoke-direct/range {v6 .. v11}, Lqr;-><init>(Landroid/content/Context;Lzk;Lare;Lanx;Lrt;)V

    .line 188
    .line 189
    .line 190
    invoke-interface {v2, v4, v6}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    :try_end_1
    .catch Laab; {:try_start_1 .. :try_end_1} :catch_1
    .catch Ljava/lang/Exception; {:try_start_1 .. :try_end_1} :catch_0

    .line 191
    .line 192
    .line 193
    goto :goto_2

    .line 194
    :cond_5
    monitor-enter v1

    .line 195
    :try_start_2
    new-instance v0, Ljava/util/LinkedHashMap;

    .line 196
    .line 197
    invoke-direct {v0}, Ljava/util/LinkedHashMap;-><init>()V

    .line 198
    .line 199
    .line 200
    invoke-interface {p1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 201
    .line 202
    .line 203
    move-result-object p1

    .line 204
    :goto_4
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 205
    .line 206
    .line 207
    move-result v4

    .line 208
    if-eqz v4, :cond_7

    .line 209
    .line 210
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 211
    .line 212
    .line 213
    move-result-object v4

    .line 214
    check-cast v4, Ljava/lang/String;

    .line 215
    .line 216
    iget-object v5, p0, Lpo;->b:Ljava/util/Map;

    .line 217
    .line 218
    invoke-interface {v5, v4}, Ljava/util/Map;->containsKey(Ljava/lang/Object;)Z

    .line 219
    .line 220
    .line 221
    move-result v5

    .line 222
    if-eqz v5, :cond_6

    .line 223
    .line 224
    iget-object v5, p0, Lpo;->b:Ljava/util/Map;

    .line 225
    .line 226
    invoke-interface {v5, v4}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 227
    .line 228
    .line 229
    move-result-object v5

    .line 230
    invoke-static {v5}, Lacyo;->c(Ljava/lang/Object;)V

    .line 231
    .line 232
    .line 233
    invoke-interface {v0, v4, v5}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 234
    .line 235
    .line 236
    :cond_6
    goto :goto_4

    .line 237
    :cond_7
    invoke-interface {v0, v2}, Ljava/util/Map;->putAll(Ljava/util/Map;)V

    .line 238
    .line 239
    .line 240
    iput-object v0, p0, Lpo;->b:Ljava/util/Map;

    .line 241
    .line 242
    const-string p0, "CXCP"

    .line 243
    .line 244
    invoke-static {p0, v3}, Lamq;->f(Ljava/lang/String;I)Z

    .line 245
    .line 246
    .line 247
    move-result p0

    .line 248
    if-eqz p0, :cond_8

    .line 249
    .line 250
    invoke-interface {v0}, Ljava/util/Map;->size()I
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 251
    .line 252
    .line 253
    :cond_8
    monitor-exit v1

    .line 254
    return-void

    .line 255
    :catchall_0
    move-exception v0

    .line 256
    move-object p0, v0

    .line 257
    monitor-exit v1

    .line 258
    throw p0

    .line 259
    :catch_0
    move-exception v0

    .line 260
    move-object p0, v0

    .line 261
    new-instance p1, Laqq;

    .line 262
    .line 263
    const-string v0, "Failed to build surface combinations"

    .line 264
    .line 265
    invoke-direct {p1, v0, p0}, Laqq;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 266
    .line 267
    .line 268
    throw p1

    .line 269
    :catch_1
    move-exception v0

    .line 270
    move-object p0, v0

    .line 271
    new-instance p1, Laqq;

    .line 272
    .line 273
    const-string v0, "Failed to query camera metadata"

    .line 274
    .line 275
    invoke-direct {p1, v0, p0}, Laqq;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 276
    .line 277
    .line 278
    throw p1

    .line 279
    :catchall_1
    move-exception v0

    .line 280
    move-object p0, v0

    .line 281
    monitor-exit v1

    .line 282
    throw p0
.end method

.method public final b(Ljava/lang/String;)Z
    .locals 1

    .line 1
    const-string v0, "cameraId"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-object v0, p0, Lpo;->a:Ljava/lang/Object;

    .line 7
    .line 8
    monitor-enter v0

    .line 9
    :try_start_0
    iget-object p0, p0, Lpo;->b:Ljava/util/Map;

    .line 10
    .line 11
    invoke-interface {p0, p1}, Ljava/util/Map;->containsKey(Ljava/lang/Object;)Z

    .line 12
    .line 13
    .line 14
    move-result p0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 15
    monitor-exit v0

    .line 16
    return p0

    .line 17
    :catchall_0
    move-exception p0

    .line 18
    monitor-exit v0

    .line 19
    throw p0
.end method
