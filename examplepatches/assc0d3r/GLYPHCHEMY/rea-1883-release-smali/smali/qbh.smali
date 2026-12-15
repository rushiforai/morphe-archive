.class public final synthetic Lqbh;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lwsj;


# instance fields
.field public final synthetic a:Lqbj;

.field public final synthetic b:Landroid/content/Context;

.field public final synthetic c:Lycf;

.field public final synthetic d:Ludo;

.field public final synthetic e:Lvon;

.field public final synthetic f:Lysr;


# direct methods
.method public synthetic constructor <init>(Lqbj;Landroid/content/Context;Lycf;Lysr;Ludo;Lvon;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lqbh;->a:Lqbj;

    .line 5
    .line 6
    iput-object p2, p0, Lqbh;->b:Landroid/content/Context;

    .line 7
    .line 8
    iput-object p3, p0, Lqbh;->c:Lycf;

    .line 9
    .line 10
    iput-object p4, p0, Lqbh;->f:Lysr;

    .line 11
    .line 12
    iput-object p5, p0, Lqbh;->d:Ludo;

    .line 13
    .line 14
    iput-object p6, p0, Lqbh;->e:Lvon;

    .line 15
    .line 16
    return-void
.end method


# virtual methods
.method public final get()Ljava/lang/Object;
    .locals 13

    .line 1
    iget-object v2, p0, Lqbh;->f:Lysr;

    .line 2
    .line 3
    iget-object v1, p0, Lqbh;->e:Lvon;

    .line 4
    .line 5
    iget-object v3, p0, Lqbh;->d:Ludo;

    .line 6
    .line 7
    iget-object v4, p0, Lqbh;->b:Landroid/content/Context;

    .line 8
    .line 9
    move-object v5, v3

    .line 10
    iget-object v3, p0, Lqbh;->c:Lycf;

    .line 11
    .line 12
    :try_start_0
    const-string v11, "CronetWithOkhttpFallbackFileDownloaderSupplier.java"
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_1

    .line 13
    .line 14
    :try_start_1
    invoke-static {v4}, Lqoc;->a(Landroid/content/Context;)Lorg/chromium/net/CronetEngine;

    .line 15
    .line 16
    .line 17
    move-result-object v0

    .line 18
    new-instance v6, Llaq;

    .line 19
    .line 20
    invoke-direct {v6, v0, v3}, Llaq;-><init>(Lorg/chromium/net/CronetEngine;Ljava/util/concurrent/Executor;)V

    .line 21
    .line 22
    .line 23
    new-instance v0, Lqbe;

    .line 24
    .line 25
    invoke-direct {v0, v6}, Lqbe;-><init>(Llbq;)V

    .line 26
    .line 27
    .line 28
    invoke-static {v0}, Lwrk;->i(Ljava/lang/Object;)Lwrk;

    .line 29
    .line 30
    .line 31
    move-result-object v0

    .line 32
    new-instance v6, Lqbf;

    .line 33
    .line 34
    invoke-direct {v6}, Ljava/lang/Object;-><init>()V

    .line 35
    .line 36
    .line 37
    invoke-static {v6}, Lwrk;->i(Ljava/lang/Object;)Lwrk;

    .line 38
    .line 39
    .line 40
    move-result-object v6
    :try_end_1
    .catch Ljava/lang/RuntimeException; {:try_start_1 .. :try_end_1} :catch_0

    .line 41
    goto :goto_0

    .line 42
    :catch_0
    move-exception v0

    .line 43
    move-object v12, v0

    .line 44
    :try_start_2
    sget-object v0, Lqbj;->a:Lxhg;

    .line 45
    .line 46
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 47
    .line 48
    .line 49
    move-result-object v6

    .line 50
    const-string v8, "com/google/android/libraries/inputmethod/mdd/CronetWithOkhttpFallbackFileDownloaderSupplier"

    .line 51
    .line 52
    const-string v9, "createDownloader2"

    .line 53
    .line 54
    const-string v7, "Failed to create GMS Cronet FileDownloader (v2)"

    .line 55
    .line 56
    const/16 v10, 0x88

    .line 57
    .line 58
    invoke-static/range {v6 .. v12}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 59
    .line 60
    .line 61
    sget-object v0, Lwpr;->a:Lwpr;

    .line 62
    .line 63
    move-object v6, v0

    .line 64
    :goto_0
    sget-object v7, Lvmn;->a:Ljava/util/regex/Pattern;

    .line 65
    .line 66
    new-instance v7, Lvmm;

    .line 67
    .line 68
    invoke-direct {v7, v4}, Lvmm;-><init>(Landroid/content/Context;)V

    .line 69
    .line 70
    .line 71
    const-string v8, "datadownloadmanifest"

    .line 72
    .line 73
    invoke-virtual {v7, v8}, Lvmm;->d(Ljava/lang/String;)V

    .line 74
    .line 75
    .line 76
    const-string v8, "datadownload"

    .line 77
    .line 78
    invoke-virtual {v7, v8}, Lvmm;->e(Ljava/lang/String;)V

    .line 79
    .line 80
    .line 81
    invoke-virtual {v7}, Lvmm;->a()Landroid/net/Uri;

    .line 82
    .line 83
    .line 84
    move-result-object v7

    .line 85
    invoke-virtual {v7}, Landroid/net/Uri;->buildUpon()Landroid/net/Uri$Builder;

    .line 86
    .line 87
    .line 88
    move-result-object v7

    .line 89
    const-string v8, "download_metadata.pb"

    .line 90
    .line 91
    invoke-virtual {v7, v8}, Landroid/net/Uri$Builder;->appendPath(Ljava/lang/String;)Landroid/net/Uri$Builder;

    .line 92
    .line 93
    .line 94
    move-result-object v7

    .line 95
    invoke-virtual {v7}, Landroid/net/Uri$Builder;->build()Landroid/net/Uri;

    .line 96
    .line 97
    .line 98
    move-result-object v7

    .line 99
    invoke-static {}, Lvom;->a()Lvol;

    .line 100
    .line 101
    .line 102
    move-result-object v8

    .line 103
    invoke-virtual {v8, v7}, Lvol;->e(Landroid/net/Uri;)V

    .line 104
    .line 105
    .line 106
    sget-object v7, Ltzj;->a:Ltzj;

    .line 107
    .line 108
    invoke-virtual {v8, v7}, Lvol;->d(Laayi;)V

    .line 109
    .line 110
    .line 111
    invoke-virtual {v8}, Lvol;->a()Lvom;

    .line 112
    .line 113
    .line 114
    move-result-object v7

    .line 115
    invoke-virtual {v1, v7}, Lvon;->a(Lvom;)Lvow;

    .line 116
    .line 117
    .line 118
    move-result-object v1

    .line 119
    invoke-static {v5}, Lwrk;->i(Ljava/lang/Object;)Lwrk;

    .line 120
    .line 121
    .line 122
    move-result-object v5

    .line 123
    new-instance v7, Ltyp;

    .line 124
    .line 125
    const/4 v8, 0x2

    .line 126
    invoke-direct {v7, v8}, Ltyp;-><init>(I)V

    .line 127
    .line 128
    .line 129
    invoke-virtual {v6, v7}, Lwrk;->a(Lwqz;)Lwrk;

    .line 130
    .line 131
    .line 132
    move-result-object v6

    .line 133
    new-instance v7, Lya;

    .line 134
    .line 135
    new-instance v9, Ltzl;

    .line 136
    .line 137
    invoke-direct {v9}, Ljava/lang/Object;-><init>()V

    .line 138
    .line 139
    .line 140
    invoke-direct {v7, v9}, Lya;-><init>(Ljava/lang/Object;)V

    .line 141
    .line 142
    .line 143
    invoke-virtual {v6, v7}, Lwrk;->d(Ljava/lang/Object;)Ljava/lang/Object;

    .line 144
    .line 145
    .line 146
    move-result-object v6

    .line 147
    check-cast v6, Lya;

    .line 148
    .line 149
    invoke-virtual {v0}, Lwrk;->f()Z

    .line 150
    .line 151
    .line 152
    move-result v7

    .line 153
    if-eqz v7, :cond_0

    .line 154
    .line 155
    invoke-virtual {v0}, Lwrk;->b()Ljava/lang/Object;

    .line 156
    .line 157
    .line 158
    move-result-object v0

    .line 159
    check-cast v0, Lqbe;

    .line 160
    .line 161
    iget-object v0, v0, Lqbe;->a:Llbq;

    .line 162
    .line 163
    goto :goto_1

    .line 164
    :cond_0
    new-instance v0, Llbo;

    .line 165
    .line 166
    invoke-direct {v0, v3}, Llbo;-><init>(Lyce;)V

    .line 167
    .line 168
    .line 169
    :goto_1
    new-instance v7, Llak;

    .line 170
    .line 171
    invoke-direct {v7, v4, v3}, Llak;-><init>(Landroid/content/Context;Ljava/util/concurrent/ScheduledExecutorService;)V

    .line 172
    .line 173
    .line 174
    new-instance v4, Llbk;

    .line 175
    .line 176
    invoke-direct {v4}, Ljava/lang/Object;-><init>()V

    .line 177
    .line 178
    .line 179
    move-object v9, v4

    .line 180
    new-instance v4, Lylb;

    .line 181
    .line 182
    invoke-direct {v4, v1, v3}, Lylb;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 183
    .line 184
    .line 185
    new-instance v1, Llbf;

    .line 186
    .line 187
    invoke-direct {v1}, Llbf;-><init>()V

    .line 188
    .line 189
    .line 190
    iput-object v3, v1, Llbf;->b:Ljava/util/concurrent/Executor;

    .line 191
    .line 192
    iput-object v7, v1, Llbf;->e:Llak;

    .line 193
    .line 194
    iput v8, v1, Llbf;->c:I

    .line 195
    .line 196
    iput-object v9, v1, Llbf;->d:Llbk;

    .line 197
    .line 198
    const-string v7, "https"

    .line 199
    .line 200
    invoke-interface {v0}, Llbq;->b()Ljava/util/Set;

    .line 201
    .line 202
    .line 203
    move-result-object v8

    .line 204
    invoke-interface {v8, v7}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 205
    .line 206
    .line 207
    move-result v8

    .line 208
    const-string v9, "Provided UrlEngine must support URL scheme: %s"

    .line 209
    .line 210
    invoke-static {v8, v9, v7}, Lwcs;->bm(ZLjava/lang/String;Ljava/lang/Object;)V

    .line 211
    .line 212
    .line 213
    iget-object v8, v1, Llbf;->a:Ljava/util/Map;

    .line 214
    .line 215
    invoke-interface {v8, v7}, Ljava/util/Map;->containsKey(Ljava/lang/Object;)Z

    .line 216
    .line 217
    .line 218
    move-result v9

    .line 219
    xor-int/lit8 v9, v9, 0x1

    .line 220
    .line 221
    const-string v10, "Requested scheme already has a UrlEngine registered: %s"

    .line 222
    .line 223
    invoke-static {v9, v10, v7}, Lwcs;->bm(ZLjava/lang/String;Ljava/lang/Object;)V

    .line 224
    .line 225
    .line 226
    invoke-interface {v8, v7, v0}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 227
    .line 228
    .line 229
    move-object v0, v1

    .line 230
    new-instance v1, Llbi;

    .line 231
    .line 232
    invoke-direct {v1, v0}, Llbi;-><init>(Llbf;)V

    .line 233
    .line 234
    .line 235
    new-instance v0, Lacjv;

    .line 236
    .line 237
    invoke-direct {v0, v5}, Lacjv;-><init>(Ljava/lang/Object;)V

    .line 238
    .line 239
    .line 240
    iget-object v5, v1, Llbi;->f:Ljava/lang/Object;

    .line 241
    .line 242
    monitor-enter v5
    :try_end_2
    .catch Ljava/lang/RuntimeException; {:try_start_2 .. :try_end_2} :catch_1

    .line 243
    :try_start_3
    iget-object v7, v1, Llbi;->b:Ljava/util/IdentityHashMap;

    .line 244
    .line 245
    new-instance v8, Lycn;

    .line 246
    .line 247
    invoke-direct {v8, v3}, Lycn;-><init>(Ljava/util/concurrent/Executor;)V

    .line 248
    .line 249
    .line 250
    invoke-virtual {v7, v0, v8}, Ljava/util/IdentityHashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 251
    .line 252
    .line 253
    monitor-exit v5
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 254
    :try_start_4
    new-instance v0, Ltzn;

    .line 255
    .line 256
    move-object v5, v6

    .line 257
    invoke-direct/range {v0 .. v5}, Ltzn;-><init>(Llbi;Lysr;Ljava/util/concurrent/Executor;Lylb;Lya;)V
    :try_end_4
    .catch Ljava/lang/RuntimeException; {:try_start_4 .. :try_end_4} :catch_1

    .line 258
    .line 259
    .line 260
    goto :goto_3

    .line 261
    :goto_2
    :try_start_5
    monitor-exit v5
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_0

    .line 262
    :try_start_6
    throw v0
    :try_end_6
    .catch Ljava/lang/RuntimeException; {:try_start_6 .. :try_end_6} :catch_1

    .line 263
    :catchall_0
    move-exception v0

    .line 264
    goto :goto_2

    .line 265
    :catch_1
    move-exception v0

    .line 266
    move-object v6, v0

    .line 267
    iget-object p0, p0, Lqbh;->a:Lqbj;

    .line 268
    .line 269
    sget-object v0, Lqbj;->a:Lxhg;

    .line 270
    .line 271
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 272
    .line 273
    .line 274
    move-result-object v0

    .line 275
    const-string v1, "Failed to create Offroad2FileDownloader; falling back to v1"

    .line 276
    .line 277
    const-string v2, "com/google/android/libraries/inputmethod/mdd/CronetWithOkhttpFallbackFileDownloaderSupplier"

    .line 278
    .line 279
    const-string v3, "<init>"

    .line 280
    .line 281
    const/16 v4, 0x6e

    .line 282
    .line 283
    const-string v5, "CronetWithOkhttpFallbackFileDownloaderSupplier.java"

    .line 284
    .line 285
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 286
    .line 287
    .line 288
    iget-object p0, p0, Lqbj;->c:Lwsj;

    .line 289
    .line 290
    invoke-interface {p0}, Lwsj;->get()Ljava/lang/Object;

    .line 291
    .line 292
    .line 293
    move-result-object p0

    .line 294
    move-object v0, p0

    .line 295
    check-cast v0, Ltzg;

    .line 296
    .line 297
    :goto_3
    return-object v0
.end method
