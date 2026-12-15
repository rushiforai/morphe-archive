.class public final Laccp;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Z

.field public final b:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Labzs;Z)V
    .locals 0

    .line 21
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Laccp;->b:Ljava/lang/Object;

    iput-boolean p2, p0, Laccp;->a:Z

    return-void
.end method

.method public constructor <init>(Lmph;Lwrk;)V
    .locals 0

    .line 20
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Laccp;->b:Ljava/lang/Object;

    invoke-virtual {p2}, Lwrk;->f()Z

    move-result p1

    iput-boolean p1, p0, Laccp;->a:Z

    return-void
.end method

.method public constructor <init>(ZLacbf;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-boolean p1, p0, Laccp;->a:Z

    .line 5
    .line 6
    if-eqz p2, :cond_0

    .line 7
    .line 8
    iput-object p2, p0, Laccp;->b:Ljava/lang/Object;

    .line 9
    .line 10
    return-void

    .line 11
    :cond_0
    new-instance p0, Ljava/lang/NullPointerException;

    .line 12
    .line 13
    const-string p1, "parser"

    .line 14
    .line 15
    invoke-direct {p0, p1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 16
    .line 17
    .line 18
    throw p0
.end method

.method public constructor <init>(ZLwyx;)V
    .locals 0

    .line 19
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-boolean p1, p0, Laccp;->a:Z

    iput-object p2, p0, Laccp;->b:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final a(Ljava/util/Map;)Laccm;
    .locals 14

    .line 1
    :try_start_0
    iget-object v0, p0, Laccp;->b:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast v0, Lacbf;

    .line 4
    .line 5
    invoke-virtual {v0, p1}, Lacbf;->b(Ljava/util/Map;)Laccm;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    const/4 v1, 0x0

    .line 10
    if-nez v0, :cond_0

    .line 11
    .line 12
    move-object v7, v1

    .line 13
    goto :goto_0

    .line 14
    :cond_0
    iget-object v2, v0, Laccm;->a:Lacdg;

    .line 15
    .line 16
    if-eqz v2, :cond_1

    .line 17
    .line 18
    new-instance p0, Laccm;

    .line 19
    .line 20
    invoke-direct {p0, v2}, Laccm;-><init>(Lacdg;)V

    .line 21
    .line 22
    .line 23
    return-object p0

    .line 24
    :cond_1
    iget-object v0, v0, Laccm;->b:Ljava/lang/Object;

    .line 25
    .line 26
    move-object v7, v0

    .line 27
    :goto_0
    iget-boolean p0, p0, Laccp;->a:Z

    .line 28
    .line 29
    const/4 v0, 0x0

    .line 30
    const/4 v2, 0x1

    .line 31
    if-eqz p0, :cond_4

    .line 32
    .line 33
    if-eqz p1, :cond_4

    .line 34
    .line 35
    const-string v3, "retryThrottling"

    .line 36
    .line 37
    invoke-static {p1, v3}, Lacfm;->l(Ljava/util/Map;Ljava/lang/String;)Ljava/util/Map;

    .line 38
    .line 39
    .line 40
    move-result-object v3

    .line 41
    if-eqz v3, :cond_4

    .line 42
    .line 43
    const-string v4, "maxTokens"

    .line 44
    .line 45
    invoke-static {v3, v4}, Lacfm;->e(Ljava/util/Map;Ljava/lang/String;)Ljava/lang/Double;

    .line 46
    .line 47
    .line 48
    move-result-object v4

    .line 49
    const-string v5, "maxTokens cannot be empty"

    .line 50
    .line 51
    invoke-static {v4, v5}, Lwcs;->bB(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 52
    .line 53
    .line 54
    invoke-virtual {v4}, Ljava/lang/Double;->floatValue()F

    .line 55
    .line 56
    .line 57
    move-result v4

    .line 58
    const-string v5, "tokenRatio"

    .line 59
    .line 60
    invoke-static {v3, v5}, Lacfm;->e(Ljava/util/Map;Ljava/lang/String;)Ljava/lang/Double;

    .line 61
    .line 62
    .line 63
    move-result-object v3

    .line 64
    const-string v5, "tokenRatio cannot be empty"

    .line 65
    .line 66
    invoke-static {v3, v5}, Lwcs;->bB(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 67
    .line 68
    .line 69
    invoke-virtual {v3}, Ljava/lang/Double;->floatValue()F

    .line 70
    .line 71
    .line 72
    move-result v3

    .line 73
    const/4 v5, 0x0

    .line 74
    cmpl-float v6, v4, v5

    .line 75
    .line 76
    if-lez v6, :cond_2

    .line 77
    .line 78
    move v6, v2

    .line 79
    goto :goto_1

    .line 80
    :cond_2
    move v6, v0

    .line 81
    :goto_1
    const-string v8, "maxToken should be greater than zero"

    .line 82
    .line 83
    invoke-static {v6, v8}, Lwcs;->bu(ZLjava/lang/Object;)V

    .line 84
    .line 85
    .line 86
    cmpl-float v5, v3, v5

    .line 87
    .line 88
    if-lez v5, :cond_3

    .line 89
    .line 90
    move v5, v2

    .line 91
    goto :goto_2

    .line 92
    :cond_3
    move v5, v0

    .line 93
    :goto_2
    const-string v6, "tokenRatio should be greater than zero"

    .line 94
    .line 95
    invoke-static {v5, v6}, Lwcs;->bu(ZLjava/lang/Object;)V

    .line 96
    .line 97
    .line 98
    new-instance v5, Lacnj;

    .line 99
    .line 100
    invoke-direct {v5, v4, v3}, Lacnj;-><init>(FF)V

    .line 101
    .line 102
    .line 103
    move-object v6, v5

    .line 104
    goto :goto_3

    .line 105
    :cond_4
    move-object v6, v1

    .line 106
    :goto_3
    new-instance v4, Ljava/util/HashMap;

    .line 107
    .line 108
    invoke-direct {v4}, Ljava/util/HashMap;-><init>()V

    .line 109
    .line 110
    .line 111
    new-instance v5, Ljava/util/HashMap;

    .line 112
    .line 113
    invoke-direct {v5}, Ljava/util/HashMap;-><init>()V

    .line 114
    .line 115
    .line 116
    if-nez p1, :cond_5

    .line 117
    .line 118
    move-object v8, v1

    .line 119
    goto :goto_4

    .line 120
    :cond_5
    const-string v3, "healthCheckConfig"

    .line 121
    .line 122
    invoke-static {p1, v3}, Lacfm;->l(Ljava/util/Map;Ljava/lang/String;)Ljava/util/Map;

    .line 123
    .line 124
    .line 125
    move-result-object v3

    .line 126
    move-object v8, v3

    .line 127
    :goto_4
    const-string v3, "methodConfig"

    .line 128
    .line 129
    invoke-static {p1, v3}, Lacfm;->j(Ljava/util/Map;Ljava/lang/String;)Ljava/util/List;

    .line 130
    .line 131
    .line 132
    move-result-object v3

    .line 133
    if-nez v3, :cond_6

    .line 134
    .line 135
    new-instance v2, Lacle;

    .line 136
    .line 137
    const/4 v3, 0x0

    .line 138
    invoke-direct/range {v2 .. v8}, Lacle;-><init>(Laclc;Ljava/util/Map;Ljava/util/Map;Lacnj;Ljava/lang/Object;Ljava/util/Map;)V

    .line 139
    .line 140
    .line 141
    goto/16 :goto_9

    .line 142
    .line 143
    :cond_6
    invoke-interface {v3}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 144
    .line 145
    .line 146
    move-result-object v3

    .line 147
    :goto_5
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 148
    .line 149
    .line 150
    move-result v9

    .line 151
    if-eqz v9, :cond_b

    .line 152
    .line 153
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 154
    .line 155
    .line 156
    move-result-object v9

    .line 157
    check-cast v9, Ljava/util/Map;

    .line 158
    .line 159
    new-instance v10, Laclc;

    .line 160
    .line 161
    invoke-direct {v10, v9, p0}, Laclc;-><init>(Ljava/util/Map;Z)V

    .line 162
    .line 163
    .line 164
    const-string v11, "name"

    .line 165
    .line 166
    invoke-static {v9, v11}, Lacfm;->j(Ljava/util/Map;Ljava/lang/String;)Ljava/util/List;

    .line 167
    .line 168
    .line 169
    move-result-object v9

    .line 170
    if-eqz v9, :cond_a

    .line 171
    .line 172
    invoke-interface {v9}, Ljava/util/List;->isEmpty()Z

    .line 173
    .line 174
    .line 175
    move-result v11

    .line 176
    if-nez v11, :cond_a

    .line 177
    .line 178
    invoke-interface {v9}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 179
    .line 180
    .line 181
    move-result-object v9

    .line 182
    :goto_6
    invoke-interface {v9}, Ljava/util/Iterator;->hasNext()Z

    .line 183
    .line 184
    .line 185
    move-result v11

    .line 186
    if-eqz v11, :cond_a

    .line 187
    .line 188
    invoke-interface {v9}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 189
    .line 190
    .line 191
    move-result-object v11

    .line 192
    check-cast v11, Ljava/util/Map;

    .line 193
    .line 194
    const-string v12, "service"

    .line 195
    .line 196
    invoke-static {v11, v12}, Lacfm;->h(Ljava/util/Map;Ljava/lang/String;)Ljava/lang/String;

    .line 197
    .line 198
    .line 199
    move-result-object v12

    .line 200
    const-string v13, "method"

    .line 201
    .line 202
    invoke-static {v11, v13}, Lacfm;->h(Ljava/util/Map;Ljava/lang/String;)Ljava/lang/String;

    .line 203
    .line 204
    .line 205
    move-result-object v11

    .line 206
    invoke-static {v12}, Lwcs;->bG(Ljava/lang/String;)Z

    .line 207
    .line 208
    .line 209
    move-result v13

    .line 210
    if-eqz v13, :cond_8

    .line 211
    .line 212
    invoke-static {v11}, Lwcs;->bG(Ljava/lang/String;)Z

    .line 213
    .line 214
    .line 215
    move-result v12

    .line 216
    const-string v13, "missing service name for method %s"

    .line 217
    .line 218
    invoke-static {v12, v13, v11}, Lwcs;->bm(ZLjava/lang/String;Ljava/lang/Object;)V

    .line 219
    .line 220
    .line 221
    if-nez v1, :cond_7

    .line 222
    .line 223
    move v1, v2

    .line 224
    goto :goto_7

    .line 225
    :cond_7
    move v1, v0

    .line 226
    :goto_7
    const-string v11, "Duplicate default method config in service config %s"

    .line 227
    .line 228
    invoke-static {v1, v11, p1}, Lwcs;->bm(ZLjava/lang/String;Ljava/lang/Object;)V

    .line 229
    .line 230
    .line 231
    move-object v1, v10

    .line 232
    goto :goto_8

    .line 233
    :cond_8
    invoke-static {v11}, Lwcs;->bG(Ljava/lang/String;)Z

    .line 234
    .line 235
    .line 236
    move-result v13

    .line 237
    if-eqz v13, :cond_9

    .line 238
    .line 239
    invoke-interface {v5, v12}, Ljava/util/Map;->containsKey(Ljava/lang/Object;)Z

    .line 240
    .line 241
    .line 242
    move-result v11

    .line 243
    xor-int/2addr v11, v2

    .line 244
    const-string v13, "Duplicate service %s"

    .line 245
    .line 246
    invoke-static {v11, v13, v12}, Lwcs;->bm(ZLjava/lang/String;Ljava/lang/Object;)V

    .line 247
    .line 248
    .line 249
    invoke-interface {v5, v12, v10}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 250
    .line 251
    .line 252
    goto :goto_8

    .line 253
    :cond_9
    invoke-static {v12, v11}, Lacce;->b(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 254
    .line 255
    .line 256
    move-result-object v11

    .line 257
    invoke-interface {v4, v11}, Ljava/util/Map;->containsKey(Ljava/lang/Object;)Z

    .line 258
    .line 259
    .line 260
    move-result v12

    .line 261
    xor-int/2addr v12, v2

    .line 262
    const-string v13, "Duplicate method name %s"

    .line 263
    .line 264
    invoke-static {v12, v13, v11}, Lwcs;->bm(ZLjava/lang/String;Ljava/lang/Object;)V

    .line 265
    .line 266
    .line 267
    invoke-interface {v4, v11, v10}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 268
    .line 269
    .line 270
    :goto_8
    goto :goto_6

    .line 271
    :cond_a
    goto :goto_5

    .line 272
    :cond_b
    new-instance v2, Lacle;

    .line 273
    .line 274
    move-object v3, v1

    .line 275
    invoke-direct/range {v2 .. v8}, Lacle;-><init>(Laclc;Ljava/util/Map;Ljava/util/Map;Lacnj;Ljava/lang/Object;Ljava/util/Map;)V

    .line 276
    .line 277
    .line 278
    :goto_9
    new-instance p0, Laccm;

    .line 279
    .line 280
    invoke-direct {p0, v2}, Laccm;-><init>(Ljava/lang/Object;)V
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 281
    .line 282
    .line 283
    goto :goto_b

    .line 284
    :catchall_0
    move-exception v0

    .line 285
    move-object p0, v0

    .line 286
    sget-object p1, Lacdg;->k:Lacdg;

    .line 287
    .line 288
    const-string v0, "Unexpected error parsing service config"

    .line 289
    .line 290
    invoke-virtual {p1, v0}, Lacdg;->e(Ljava/lang/String;)Lacdg;

    .line 291
    .line 292
    .line 293
    move-result-object p1

    .line 294
    invoke-virtual {p1, p0}, Lacdg;->d(Ljava/lang/Throwable;)Lacdg;

    .line 295
    .line 296
    .line 297
    move-result-object p0

    .line 298
    new-instance p1, Laccm;

    .line 299
    .line 300
    invoke-direct {p1, p0}, Laccm;-><init>(Lacdg;)V

    .line 301
    .line 302
    .line 303
    goto :goto_a

    .line 304
    :catch_0
    move-exception v0

    .line 305
    move-object p0, v0

    .line 306
    sget-object p1, Lacdg;->d:Lacdg;

    .line 307
    .line 308
    const-string v0, "failed to parse service config"

    .line 309
    .line 310
    invoke-virtual {p1, v0}, Lacdg;->e(Ljava/lang/String;)Lacdg;

    .line 311
    .line 312
    .line 313
    move-result-object p1

    .line 314
    invoke-virtual {p1, p0}, Lacdg;->d(Ljava/lang/Throwable;)Lacdg;

    .line 315
    .line 316
    .line 317
    move-result-object p0

    .line 318
    new-instance p1, Laccm;

    .line 319
    .line 320
    invoke-direct {p1, p0}, Laccm;-><init>(Lacdg;)V

    .line 321
    .line 322
    .line 323
    :goto_a
    move-object p0, p1

    .line 324
    :goto_b
    return-object p0
.end method

.method public final b(Ljava/util/concurrent/Callable;Ljava/util/concurrent/Executor;)Lycb;
    .locals 2

    .line 1
    iget-object v0, p0, Laccp;->b:Ljava/lang/Object;

    .line 2
    .line 3
    new-instance v1, Lyau;

    .line 4
    .line 5
    check-cast v0, Lwyn;

    .line 6
    .line 7
    iget-boolean p0, p0, Laccp;->a:Z

    .line 8
    .line 9
    invoke-direct {v1, v0, p0, p2, p1}, Lyau;-><init>(Lwyn;ZLjava/util/concurrent/Executor;Ljava/util/concurrent/Callable;)V

    .line 10
    .line 11
    .line 12
    return-object v1
.end method

.method public final c(Lyag;Ljava/util/concurrent/Executor;)Lycb;
    .locals 2

    .line 1
    iget-object v0, p0, Laccp;->b:Ljava/lang/Object;

    .line 2
    .line 3
    new-instance v1, Lyau;

    .line 4
    .line 5
    check-cast v0, Lwyn;

    .line 6
    .line 7
    iget-boolean p0, p0, Laccp;->a:Z

    .line 8
    .line 9
    invoke-direct {v1, v0, p0, p2, p1}, Lyau;-><init>(Lwyn;ZLjava/util/concurrent/Executor;Lyag;)V

    .line 10
    .line 11
    .line 12
    return-object v1
.end method
