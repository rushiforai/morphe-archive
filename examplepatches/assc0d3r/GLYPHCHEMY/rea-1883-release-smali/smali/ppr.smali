.class public final Lppr;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/AutoCloseable;
.implements Lobz;


# static fields
.field public static final a:Lbar;


# instance fields
.field public final b:Ljava/util/Set;

.field public final c:Landroid/util/LruCache;

.field public volatile d:Z

.field private final e:Lqzm;

.field private final f:Lqge;

.field private final g:Ljava/lang/String;

.field private final h:Ljava/lang/String;

.field private final i:Lqpd;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    new-instance v0, Lbar;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-direct {v0, v1}, Lbar;-><init>(I)V

    .line 5
    .line 6
    .line 7
    sput-object v0, Lppr;->a:Lbar;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Lqzm;Lqge;)V
    .locals 9

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Ljava/util/HashSet;

    .line 5
    .line 6
    invoke-direct {v0}, Ljava/util/HashSet;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lppr;->b:Ljava/util/Set;

    .line 10
    .line 11
    new-instance v0, Landroid/util/LruCache;

    .line 12
    .line 13
    const/16 v1, 0x44

    .line 14
    .line 15
    invoke-direct {v0, v1}, Landroid/util/LruCache;-><init>(I)V

    .line 16
    .line 17
    .line 18
    iput-object v0, p0, Lppr;->c:Landroid/util/LruCache;

    .line 19
    .line 20
    new-instance v1, Lpog;

    .line 21
    .line 22
    const/4 v2, 0x4

    .line 23
    invoke-direct {v1, p0, v2}, Lpog;-><init>(Ljava/lang/Object;I)V

    .line 24
    .line 25
    .line 26
    new-instance v3, Lpog;

    .line 27
    .line 28
    invoke-direct {v3, p0, v2}, Lpog;-><init>(Ljava/lang/Object;I)V

    .line 29
    .line 30
    .line 31
    sget-object v2, Lrjb;->a:Lqpc;

    .line 32
    .line 33
    invoke-static {v1, v3, v2}, Lqpg;->c(Ljava/lang/Runnable;Ljava/lang/Runnable;Lqpc;)Lqpd;

    .line 34
    .line 35
    .line 36
    move-result-object v1

    .line 37
    iput-object v1, p0, Lppr;->i:Lqpd;

    .line 38
    .line 39
    iput-object p2, p0, Lppr;->f:Lqge;

    .line 40
    .line 41
    invoke-static {p2}, Lppr;->c(Lqge;)Ljava/lang/String;

    .line 42
    .line 43
    .line 44
    move-result-object v2

    .line 45
    iput-object v2, p0, Lppr;->g:Ljava/lang/String;

    .line 46
    .line 47
    if-nez p2, :cond_0

    .line 48
    .line 49
    const-string p2, "default"

    .line 50
    .line 51
    goto :goto_0

    .line 52
    :cond_0
    iget-object p2, p2, Lqge;->m:Ljava/lang/String;

    .line 53
    .line 54
    sget-object v3, Ljava/util/Locale;->US:Ljava/util/Locale;

    .line 55
    .line 56
    invoke-virtual {p2, v3}, Ljava/lang/String;->toUpperCase(Ljava/util/Locale;)Ljava/lang/String;

    .line 57
    .line 58
    .line 59
    move-result-object p2

    .line 60
    :goto_0
    const-string v3, "recent_softkeys_"

    .line 61
    .line 62
    invoke-static {p2}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 63
    .line 64
    .line 65
    move-result-object p2

    .line 66
    invoke-virtual {v3, p2}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 67
    .line 68
    .line 69
    move-result-object p2

    .line 70
    iput-object p2, p0, Lppr;->h:Ljava/lang/String;

    .line 71
    .line 72
    iput-object p1, p0, Lppr;->e:Lqzm;

    .line 73
    .line 74
    sget-object v3, Lnqi;->b:Lnqi;

    .line 75
    .line 76
    invoke-virtual {v1, v3}, Lqpd;->e(Ljava/util/concurrent/Executor;)V

    .line 77
    .line 78
    .line 79
    invoke-virtual {v0}, Landroid/util/LruCache;->evictAll()V

    .line 80
    .line 81
    .line 82
    invoke-virtual {p1, v2}, Lqzm;->al(Ljava/lang/String;)Z

    .line 83
    .line 84
    .line 85
    move-result v0

    .line 86
    const-string v1, ""

    .line 87
    .line 88
    if-eqz v0, :cond_1

    .line 89
    .line 90
    invoke-virtual {p1, v2, v1}, Lcgm;->d(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 91
    .line 92
    .line 93
    move-result-object p1

    .line 94
    invoke-static {p1}, Lpor;->a(Ljava/lang/String;)Lwyx;

    .line 95
    .line 96
    .line 97
    move-result-object p1

    .line 98
    goto :goto_1

    .line 99
    :cond_1
    invoke-virtual {p1, p2}, Lqzm;->al(Ljava/lang/String;)Z

    .line 100
    .line 101
    .line 102
    move-result v0

    .line 103
    if-eqz v0, :cond_2

    .line 104
    .line 105
    invoke-virtual {p1, p2, v1}, Lcgm;->d(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 106
    .line 107
    .line 108
    move-result-object v0

    .line 109
    invoke-virtual {p1, v2, v0}, Lcgm;->i(Ljava/lang/String;Ljava/lang/String;)V

    .line 110
    .line 111
    .line 112
    invoke-virtual {p1, p2}, Lqzm;->w(Ljava/lang/String;)V

    .line 113
    .line 114
    .line 115
    invoke-static {v0}, Lpor;->a(Ljava/lang/String;)Lwyx;

    .line 116
    .line 117
    .line 118
    move-result-object p1

    .line 119
    goto :goto_1

    .line 120
    :cond_2
    const/4 p1, 0x0

    .line 121
    :goto_1
    if-eqz p1, :cond_7

    .line 122
    .line 123
    move-object p2, p1

    .line 124
    check-cast p2, Lxed;

    .line 125
    .line 126
    iget p2, p2, Lxed;->d:I

    .line 127
    .line 128
    const/4 v0, 0x0

    .line 129
    move v1, v0

    .line 130
    :goto_2
    if-ge v1, p2, :cond_7

    .line 131
    .line 132
    invoke-interface {p1, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 133
    .line 134
    .line 135
    move-result-object v2

    .line 136
    instance-of v3, v2, Ljava/lang/Integer;

    .line 137
    .line 138
    const v4, 0x7fffffff

    .line 139
    .line 140
    .line 141
    const/16 v5, -0x272b

    .line 142
    .line 143
    const/4 v6, 0x1

    .line 144
    if-eqz v3, :cond_3

    .line 145
    .line 146
    check-cast v2, Ljava/lang/Integer;

    .line 147
    .line 148
    new-instance v3, Lqey;

    .line 149
    .line 150
    sget-object v7, Lqex;->c:Lqex;

    .line 151
    .line 152
    new-instance v8, Ljava/lang/StringBuilder;

    .line 153
    .line 154
    invoke-direct {v8}, Ljava/lang/StringBuilder;-><init>()V

    .line 155
    .line 156
    .line 157
    invoke-virtual {v2}, Ljava/lang/Integer;->intValue()I

    .line 158
    .line 159
    .line 160
    move-result v2

    .line 161
    invoke-virtual {v8, v2}, Ljava/lang/StringBuilder;->appendCodePoint(I)Ljava/lang/StringBuilder;

    .line 162
    .line 163
    .line 164
    move-result-object v2

    .line 165
    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 166
    .line 167
    .line 168
    move-result-object v2

    .line 169
    invoke-direct {v3, v5, v7, v2, v4}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 170
    .line 171
    .line 172
    new-instance v2, Lqea;

    .line 173
    .line 174
    invoke-direct {v2}, Lqea;-><init>()V

    .line 175
    .line 176
    .line 177
    sget-object v4, Lqdz;->a:Lqdz;

    .line 178
    .line 179
    iput-object v4, v2, Lqea;->a:Lqdz;

    .line 180
    .line 181
    new-array v4, v6, [Lqey;

    .line 182
    .line 183
    aput-object v3, v4, v0

    .line 184
    .line 185
    invoke-virtual {v2, v4}, Lqea;->q([Lqey;)V

    .line 186
    .line 187
    .line 188
    invoke-virtual {v2}, Lqea;->b()Lcom/google/android/libraries/inputmethod/metadata/ActionDef;

    .line 189
    .line 190
    .line 191
    move-result-object v2

    .line 192
    if-eqz v2, :cond_6

    .line 193
    .line 194
    new-instance v4, Lppq;

    .line 195
    .line 196
    sget-object v5, Lqfq;->b:Lqfq;

    .line 197
    .line 198
    new-array v6, v6, [Lcom/google/android/libraries/inputmethod/metadata/ActionDef;

    .line 199
    .line 200
    aput-object v2, v6, v0

    .line 201
    .line 202
    invoke-direct {v4, v5, v3, v6}, Lppq;-><init>(Lqfq;Lqey;[Lcom/google/android/libraries/inputmethod/metadata/ActionDef;)V

    .line 203
    .line 204
    .line 205
    goto :goto_3

    .line 206
    :cond_3
    instance-of v3, v2, Ljava/lang/String;

    .line 207
    .line 208
    if-eqz v3, :cond_4

    .line 209
    .line 210
    new-instance v3, Lqey;

    .line 211
    .line 212
    sget-object v7, Lqex;->c:Lqex;

    .line 213
    .line 214
    invoke-direct {v3, v5, v7, v2, v4}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 215
    .line 216
    .line 217
    new-instance v2, Lqea;

    .line 218
    .line 219
    invoke-direct {v2}, Lqea;-><init>()V

    .line 220
    .line 221
    .line 222
    sget-object v4, Lqdz;->a:Lqdz;

    .line 223
    .line 224
    iput-object v4, v2, Lqea;->a:Lqdz;

    .line 225
    .line 226
    new-array v4, v6, [Lqey;

    .line 227
    .line 228
    aput-object v3, v4, v0

    .line 229
    .line 230
    invoke-virtual {v2, v4}, Lqea;->q([Lqey;)V

    .line 231
    .line 232
    .line 233
    invoke-virtual {v2}, Lqea;->b()Lcom/google/android/libraries/inputmethod/metadata/ActionDef;

    .line 234
    .line 235
    .line 236
    move-result-object v2

    .line 237
    if-eqz v2, :cond_6

    .line 238
    .line 239
    new-instance v4, Lppq;

    .line 240
    .line 241
    sget-object v5, Lqfq;->b:Lqfq;

    .line 242
    .line 243
    new-array v6, v6, [Lcom/google/android/libraries/inputmethod/metadata/ActionDef;

    .line 244
    .line 245
    aput-object v2, v6, v0

    .line 246
    .line 247
    invoke-direct {v4, v5, v3, v6}, Lppq;-><init>(Lqfq;Lqey;[Lcom/google/android/libraries/inputmethod/metadata/ActionDef;)V

    .line 248
    .line 249
    .line 250
    goto :goto_3

    .line 251
    :cond_4
    instance-of v3, v2, Lqey;

    .line 252
    .line 253
    if-eqz v3, :cond_5

    .line 254
    .line 255
    check-cast v2, Lqey;

    .line 256
    .line 257
    new-instance v3, Lqea;

    .line 258
    .line 259
    invoke-direct {v3}, Lqea;-><init>()V

    .line 260
    .line 261
    .line 262
    sget-object v4, Lqdz;->a:Lqdz;

    .line 263
    .line 264
    iput-object v4, v3, Lqea;->a:Lqdz;

    .line 265
    .line 266
    new-array v4, v6, [Lqey;

    .line 267
    .line 268
    aput-object v2, v4, v0

    .line 269
    .line 270
    invoke-virtual {v3, v4}, Lqea;->q([Lqey;)V

    .line 271
    .line 272
    .line 273
    invoke-virtual {v3}, Lqea;->b()Lcom/google/android/libraries/inputmethod/metadata/ActionDef;

    .line 274
    .line 275
    .line 276
    move-result-object v3

    .line 277
    if-eqz v3, :cond_6

    .line 278
    .line 279
    new-instance v4, Lppq;

    .line 280
    .line 281
    sget-object v5, Lqfq;->b:Lqfq;

    .line 282
    .line 283
    new-array v6, v6, [Lcom/google/android/libraries/inputmethod/metadata/ActionDef;

    .line 284
    .line 285
    aput-object v3, v6, v0

    .line 286
    .line 287
    invoke-direct {v4, v5, v2, v6}, Lppq;-><init>(Lqfq;Lqey;[Lcom/google/android/libraries/inputmethod/metadata/ActionDef;)V

    .line 288
    .line 289
    .line 290
    goto :goto_3

    .line 291
    :cond_5
    instance-of v3, v2, Lppq;

    .line 292
    .line 293
    if-eqz v3, :cond_6

    .line 294
    .line 295
    move-object v4, v2

    .line 296
    check-cast v4, Lppq;

    .line 297
    .line 298
    :goto_3
    invoke-virtual {v4}, Lppq;->a()Ljava/lang/String;

    .line 299
    .line 300
    .line 301
    move-result-object v2

    .line 302
    if-eqz v2, :cond_6

    .line 303
    .line 304
    iget-object v3, p0, Lppr;->c:Landroid/util/LruCache;

    .line 305
    .line 306
    invoke-virtual {v3, v2, v4}, Landroid/util/LruCache;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 307
    .line 308
    .line 309
    :cond_6
    add-int/lit8 v1, v1, 0x1

    .line 310
    .line 311
    goto/16 :goto_2

    .line 312
    .line 313
    :cond_7
    sget-object p1, Lobw;->b:Lobw;

    .line 314
    .line 315
    invoke-virtual {p1, p0}, Lobw;->a(Lobz;)V

    .line 316
    .line 317
    .line 318
    return-void
.end method

.method public static a(Landroid/content/Context;Lqge;)Lppr;
    .locals 3

    .line 1
    sget-object v0, Lppr;->a:Lbar;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    invoke-virtual {v0, p1}, Lbar;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 5
    .line 6
    .line 7
    move-result-object v1

    .line 8
    check-cast v1, Lppr;

    .line 9
    .line 10
    if-nez v1, :cond_0

    .line 11
    .line 12
    new-instance v1, Lppr;

    .line 13
    .line 14
    const/4 v2, 0x0

    .line 15
    invoke-static {p0, v2}, Lqzm;->H(Landroid/content/Context;Ljava/lang/String;)Lqzm;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    invoke-direct {v1, p0, p1}, Lppr;-><init>(Lqzm;Lqge;)V

    .line 20
    .line 21
    .line 22
    invoke-virtual {v0, p1, v1}, Lbar;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 23
    .line 24
    .line 25
    :cond_0
    monitor-exit v0

    .line 26
    return-object v1

    .line 27
    :goto_0
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 28
    throw p0

    .line 29
    :catchall_0
    move-exception p0

    .line 30
    goto :goto_0
.end method

.method public static c(Lqge;)Ljava/lang/String;
    .locals 1

    .line 1
    if-nez p0, :cond_0

    .line 2
    .line 3
    const-string p0, "default"

    .line 4
    .line 5
    goto :goto_0

    .line 6
    :cond_0
    iget-object p0, p0, Lqge;->m:Ljava/lang/String;

    .line 7
    .line 8
    :goto_0
    const-string v0, "recent_softkeys_"

    .line 9
    .line 10
    invoke-virtual {v0, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 11
    .line 12
    .line 13
    move-result-object p0

    .line 14
    return-object p0
.end method


# virtual methods
.method public final b()Lwyx;
    .locals 1

    .line 1
    invoke-static {}, Lrjb;->c()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    sget-object p0, Lxed;->a:Lwyx;

    .line 8
    .line 9
    goto :goto_0

    .line 10
    :cond_0
    iget-object p0, p0, Lppr;->c:Landroid/util/LruCache;

    .line 11
    .line 12
    invoke-virtual {p0}, Landroid/util/LruCache;->snapshot()Ljava/util/Map;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    invoke-interface {p0}, Ljava/util/Map;->values()Ljava/util/Collection;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    invoke-static {p0}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    invoke-virtual {p0}, Lwyx;->a()Lwyx;

    .line 25
    .line 26
    .line 27
    move-result-object p0

    .line 28
    :goto_0
    return-object p0
.end method

.method public final close()V
    .locals 1

    .line 1
    sget-object v0, Lobw;->b:Lobw;

    .line 2
    .line 3
    invoke-virtual {v0, p0}, Lobw;->c(Lobz;)V

    .line 4
    .line 5
    .line 6
    invoke-virtual {p0}, Lppr;->d()V

    .line 7
    .line 8
    .line 9
    iget-object v0, p0, Lppr;->c:Landroid/util/LruCache;

    .line 10
    .line 11
    invoke-virtual {v0}, Landroid/util/LruCache;->evictAll()V

    .line 12
    .line 13
    .line 14
    iget-object p0, p0, Lppr;->i:Lqpd;

    .line 15
    .line 16
    invoke-virtual {p0}, Lqpd;->g()V

    .line 17
    .line 18
    .line 19
    return-void
.end method

.method public final d()V
    .locals 18

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    iget-boolean v0, v1, Lppr;->d:Z

    .line 4
    .line 5
    if-eqz v0, :cond_e

    .line 6
    .line 7
    iget-object v2, v1, Lppr;->e:Lqzm;

    .line 8
    .line 9
    iget-object v3, v1, Lppr;->g:Ljava/lang/String;

    .line 10
    .line 11
    iget-object v0, v1, Lppr;->c:Landroid/util/LruCache;

    .line 12
    .line 13
    invoke-virtual {v0}, Landroid/util/LruCache;->snapshot()Ljava/util/Map;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    invoke-interface {v0}, Ljava/util/Map;->values()Ljava/util/Collection;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    invoke-interface {v0}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 22
    .line 23
    .line 24
    move-result-object v0

    .line 25
    sget-object v4, Lpor;->a:Lxhg;

    .line 26
    .line 27
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 28
    .line 29
    .line 30
    move-result v4

    .line 31
    const-string v10, "JsonUtils.java"

    .line 32
    .line 33
    const-string v13, ""

    .line 34
    .line 35
    if-eqz v4, :cond_d

    .line 36
    .line 37
    new-instance v4, Ljava/io/StringWriter;

    .line 38
    .line 39
    invoke-direct {v4}, Ljava/io/StringWriter;-><init>()V

    .line 40
    .line 41
    .line 42
    :try_start_0
    new-instance v5, Landroid/util/JsonWriter;

    .line 43
    .line 44
    invoke-direct {v5, v4}, Landroid/util/JsonWriter;-><init>(Ljava/io/Writer;)V
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_0

    .line 45
    .line 46
    .line 47
    :try_start_1
    invoke-virtual {v5}, Landroid/util/JsonWriter;->beginArray()Landroid/util/JsonWriter;

    .line 48
    .line 49
    .line 50
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 51
    .line 52
    .line 53
    move-result v6

    .line 54
    if-eqz v6, :cond_c

    .line 55
    .line 56
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 57
    .line 58
    .line 59
    move-result-object v6

    .line 60
    invoke-virtual {v5}, Landroid/util/JsonWriter;->beginObject()Landroid/util/JsonWriter;

    .line 61
    .line 62
    .line 63
    instance-of v7, v6, Ljava/lang/Integer;

    .line 64
    .line 65
    if-eqz v7, :cond_0

    .line 66
    .line 67
    check-cast v6, Ljava/lang/Integer;

    .line 68
    .line 69
    sget-object v7, Lpor;->c:Ljava/lang/String;

    .line 70
    .line 71
    invoke-virtual {v5, v7}, Landroid/util/JsonWriter;->name(Ljava/lang/String;)Landroid/util/JsonWriter;

    .line 72
    .line 73
    .line 74
    move-result-object v7

    .line 75
    invoke-virtual {v7, v6}, Landroid/util/JsonWriter;->value(Ljava/lang/Number;)Landroid/util/JsonWriter;

    .line 76
    .line 77
    .line 78
    goto/16 :goto_5

    .line 79
    .line 80
    :cond_0
    instance-of v7, v6, Ljava/lang/String;

    .line 81
    .line 82
    if-eqz v7, :cond_1

    .line 83
    .line 84
    check-cast v6, Ljava/lang/String;

    .line 85
    .line 86
    sget-object v7, Lpor;->b:Ljava/lang/String;

    .line 87
    .line 88
    invoke-virtual {v5, v7}, Landroid/util/JsonWriter;->name(Ljava/lang/String;)Landroid/util/JsonWriter;

    .line 89
    .line 90
    .line 91
    move-result-object v7

    .line 92
    invoke-virtual {v7, v6}, Landroid/util/JsonWriter;->value(Ljava/lang/String;)Landroid/util/JsonWriter;

    .line 93
    .line 94
    .line 95
    goto/16 :goto_5

    .line 96
    .line 97
    :cond_1
    instance-of v7, v6, Lqey;
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 98
    .line 99
    const-string v8, "KeyData::data"

    .line 100
    .line 101
    const-string v9, "KeyData::intention"

    .line 102
    .line 103
    const-string v11, "KeyData::keycode"

    .line 104
    .line 105
    if-eqz v7, :cond_3

    .line 106
    .line 107
    :try_start_2
    check-cast v6, Lqey;

    .line 108
    .line 109
    invoke-virtual {v5, v11}, Landroid/util/JsonWriter;->name(Ljava/lang/String;)Landroid/util/JsonWriter;

    .line 110
    .line 111
    .line 112
    move-result-object v7

    .line 113
    iget v11, v6, Lqey;->c:I

    .line 114
    .line 115
    int-to-long v14, v11

    .line 116
    invoke-virtual {v7, v14, v15}, Landroid/util/JsonWriter;->value(J)Landroid/util/JsonWriter;

    .line 117
    .line 118
    .line 119
    iget-object v7, v6, Lqey;->d:Lqex;

    .line 120
    .line 121
    if-eqz v7, :cond_2

    .line 122
    .line 123
    invoke-virtual {v5, v9}, Landroid/util/JsonWriter;->name(Ljava/lang/String;)Landroid/util/JsonWriter;

    .line 124
    .line 125
    .line 126
    move-result-object v9

    .line 127
    invoke-virtual {v7}, Lqex;->toString()Ljava/lang/String;

    .line 128
    .line 129
    .line 130
    move-result-object v7

    .line 131
    invoke-virtual {v9, v7}, Landroid/util/JsonWriter;->value(Ljava/lang/String;)Landroid/util/JsonWriter;

    .line 132
    .line 133
    .line 134
    :cond_2
    iget-object v6, v6, Lqey;->e:Ljava/lang/Object;

    .line 135
    .line 136
    if-eqz v6, :cond_b

    .line 137
    .line 138
    invoke-virtual {v5, v8}, Landroid/util/JsonWriter;->name(Ljava/lang/String;)Landroid/util/JsonWriter;

    .line 139
    .line 140
    .line 141
    move-result-object v7

    .line 142
    check-cast v6, Ljava/lang/String;

    .line 143
    .line 144
    invoke-virtual {v7, v6}, Landroid/util/JsonWriter;->value(Ljava/lang/String;)Landroid/util/JsonWriter;

    .line 145
    .line 146
    .line 147
    goto/16 :goto_5

    .line 148
    .line 149
    :cond_3
    instance-of v7, v6, Lppq;

    .line 150
    .line 151
    if-eqz v7, :cond_9

    .line 152
    .line 153
    check-cast v6, Lppq;

    .line 154
    .line 155
    const-string v7, "KeyHistory"

    .line 156
    .line 157
    invoke-virtual {v5, v7}, Landroid/util/JsonWriter;->name(Ljava/lang/String;)Landroid/util/JsonWriter;

    .line 158
    .line 159
    .line 160
    invoke-virtual {v5}, Landroid/util/JsonWriter;->beginObject()Landroid/util/JsonWriter;

    .line 161
    .line 162
    .line 163
    const-string v7, "actionDefs"

    .line 164
    .line 165
    invoke-virtual {v5, v7}, Landroid/util/JsonWriter;->name(Ljava/lang/String;)Landroid/util/JsonWriter;

    .line 166
    .line 167
    .line 168
    iget-object v6, v6, Lppq;->a:Lwyx;

    .line 169
    .line 170
    invoke-virtual {v5}, Landroid/util/JsonWriter;->beginArray()Landroid/util/JsonWriter;

    .line 171
    .line 172
    .line 173
    invoke-interface {v6}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 174
    .line 175
    .line 176
    move-result-object v6

    .line 177
    :goto_1
    invoke-interface {v6}, Ljava/util/Iterator;->hasNext()Z

    .line 178
    .line 179
    .line 180
    move-result v7

    .line 181
    if-eqz v7, :cond_8

    .line 182
    .line 183
    invoke-interface {v6}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 184
    .line 185
    .line 186
    move-result-object v7

    .line 187
    check-cast v7, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;

    .line 188
    .line 189
    invoke-virtual {v5}, Landroid/util/JsonWriter;->beginObject()Landroid/util/JsonWriter;

    .line 190
    .line 191
    .line 192
    const-string v14, "action"

    .line 193
    .line 194
    invoke-virtual {v5, v14}, Landroid/util/JsonWriter;->name(Ljava/lang/String;)Landroid/util/JsonWriter;

    .line 195
    .line 196
    .line 197
    move-result-object v14

    .line 198
    iget-object v15, v7, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->c:Lqdz;

    .line 199
    .line 200
    invoke-virtual {v15}, Lqdz;->toString()Ljava/lang/String;

    .line 201
    .line 202
    .line 203
    move-result-object v15

    .line 204
    invoke-virtual {v14, v15}, Landroid/util/JsonWriter;->value(Ljava/lang/String;)Landroid/util/JsonWriter;

    .line 205
    .line 206
    .line 207
    const-string v14, "popupLabels"

    .line 208
    .line 209
    invoke-virtual {v5, v14}, Landroid/util/JsonWriter;->name(Ljava/lang/String;)Landroid/util/JsonWriter;

    .line 210
    .line 211
    .line 212
    invoke-virtual {v5}, Landroid/util/JsonWriter;->beginArray()Landroid/util/JsonWriter;

    .line 213
    .line 214
    .line 215
    const/4 v14, 0x0

    .line 216
    :goto_2
    iget-object v15, v7, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->d:Lwyx;

    .line 217
    .line 218
    invoke-virtual {v15}, Lwyx;->size()I

    .line 219
    .line 220
    .line 221
    move-result v12

    .line 222
    if-ge v14, v12, :cond_4

    .line 223
    .line 224
    invoke-virtual {v7, v14}, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->c(I)Ljava/lang/String;

    .line 225
    .line 226
    .line 227
    move-result-object v12

    .line 228
    invoke-virtual {v5, v12}, Landroid/util/JsonWriter;->value(Ljava/lang/String;)Landroid/util/JsonWriter;

    .line 229
    .line 230
    .line 231
    add-int/lit8 v14, v14, 0x1

    .line 232
    .line 233
    goto :goto_2

    .line 234
    :cond_4
    invoke-virtual {v5}, Landroid/util/JsonWriter;->endArray()Landroid/util/JsonWriter;

    .line 235
    .line 236
    .line 237
    const-string v7, "keyDatas"

    .line 238
    .line 239
    invoke-virtual {v5, v7}, Landroid/util/JsonWriter;->name(Ljava/lang/String;)Landroid/util/JsonWriter;

    .line 240
    .line 241
    .line 242
    invoke-virtual {v5}, Landroid/util/JsonWriter;->beginArray()Landroid/util/JsonWriter;

    .line 243
    .line 244
    .line 245
    invoke-interface {v15}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 246
    .line 247
    .line 248
    move-result-object v7

    .line 249
    :goto_3
    invoke-interface {v7}, Ljava/util/Iterator;->hasNext()Z

    .line 250
    .line 251
    .line 252
    move-result v12

    .line 253
    if-eqz v12, :cond_7

    .line 254
    .line 255
    invoke-interface {v7}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 256
    .line 257
    .line 258
    move-result-object v12

    .line 259
    check-cast v12, Lqey;

    .line 260
    .line 261
    invoke-virtual {v5}, Landroid/util/JsonWriter;->beginObject()Landroid/util/JsonWriter;

    .line 262
    .line 263
    .line 264
    invoke-virtual {v5, v11}, Landroid/util/JsonWriter;->name(Ljava/lang/String;)Landroid/util/JsonWriter;

    .line 265
    .line 266
    .line 267
    move-result-object v14

    .line 268
    iget v15, v12, Lqey;->c:I

    .line 269
    .line 270
    move-object/from16 v16, v6

    .line 271
    .line 272
    move-object/from16 v17, v7

    .line 273
    .line 274
    int-to-long v6, v15

    .line 275
    invoke-virtual {v14, v6, v7}, Landroid/util/JsonWriter;->value(J)Landroid/util/JsonWriter;

    .line 276
    .line 277
    .line 278
    iget-object v6, v12, Lqey;->d:Lqex;

    .line 279
    .line 280
    if-eqz v6, :cond_5

    .line 281
    .line 282
    invoke-virtual {v5, v9}, Landroid/util/JsonWriter;->name(Ljava/lang/String;)Landroid/util/JsonWriter;

    .line 283
    .line 284
    .line 285
    move-result-object v7

    .line 286
    invoke-virtual {v6}, Lqex;->toString()Ljava/lang/String;

    .line 287
    .line 288
    .line 289
    move-result-object v6

    .line 290
    invoke-virtual {v7, v6}, Landroid/util/JsonWriter;->value(Ljava/lang/String;)Landroid/util/JsonWriter;

    .line 291
    .line 292
    .line 293
    :cond_5
    iget-object v6, v12, Lqey;->e:Ljava/lang/Object;

    .line 294
    .line 295
    if-eqz v6, :cond_6

    .line 296
    .line 297
    invoke-virtual {v5, v8}, Landroid/util/JsonWriter;->name(Ljava/lang/String;)Landroid/util/JsonWriter;

    .line 298
    .line 299
    .line 300
    move-result-object v7

    .line 301
    check-cast v6, Ljava/lang/String;

    .line 302
    .line 303
    invoke-virtual {v7, v6}, Landroid/util/JsonWriter;->value(Ljava/lang/String;)Landroid/util/JsonWriter;

    .line 304
    .line 305
    .line 306
    :cond_6
    invoke-virtual {v5}, Landroid/util/JsonWriter;->endObject()Landroid/util/JsonWriter;

    .line 307
    .line 308
    .line 309
    move-object/from16 v6, v16

    .line 310
    .line 311
    move-object/from16 v7, v17

    .line 312
    .line 313
    goto :goto_3

    .line 314
    :cond_7
    move-object/from16 v16, v6

    .line 315
    .line 316
    invoke-virtual {v5}, Landroid/util/JsonWriter;->endArray()Landroid/util/JsonWriter;

    .line 317
    .line 318
    .line 319
    invoke-virtual {v5}, Landroid/util/JsonWriter;->endObject()Landroid/util/JsonWriter;

    .line 320
    .line 321
    .line 322
    move-object/from16 v6, v16

    .line 323
    .line 324
    goto/16 :goto_1

    .line 325
    .line 326
    :cond_8
    invoke-virtual {v5}, Landroid/util/JsonWriter;->endArray()Landroid/util/JsonWriter;

    .line 327
    .line 328
    .line 329
    invoke-virtual {v5}, Landroid/util/JsonWriter;->endObject()Landroid/util/JsonWriter;

    .line 330
    .line 331
    .line 332
    goto :goto_5

    .line 333
    :cond_9
    sget-object v7, Lpor;->a:Lxhg;

    .line 334
    .line 335
    invoke-virtual {v7}, Lxgw;->c()Lxhu;

    .line 336
    .line 337
    .line 338
    move-result-object v7

    .line 339
    check-cast v7, Lxhd;

    .line 340
    .line 341
    const-string v8, "com/google/android/libraries/inputmethod/keyboard/impl/JsonUtils"

    .line 342
    .line 343
    const-string v9, "listToJsonStr"

    .line 344
    .line 345
    const/16 v11, 0x135

    .line 346
    .line 347
    invoke-interface {v7, v8, v9, v11, v10}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 348
    .line 349
    .line 350
    move-result-object v7

    .line 351
    check-cast v7, Lxhd;

    .line 352
    .line 353
    const-string v8, "Unsupported object type %s"

    .line 354
    .line 355
    if-nez v6, :cond_a

    .line 356
    .line 357
    const-string v6, "null"

    .line 358
    .line 359
    goto :goto_4

    .line 360
    :cond_a
    invoke-virtual {v6}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 361
    .line 362
    .line 363
    move-result-object v6

    .line 364
    invoke-virtual {v6}, Ljava/lang/Class;->getSimpleName()Ljava/lang/String;

    .line 365
    .line 366
    .line 367
    move-result-object v6

    .line 368
    :goto_4
    invoke-interface {v7, v8, v6}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 369
    .line 370
    .line 371
    :cond_b
    :goto_5
    invoke-virtual {v5}, Landroid/util/JsonWriter;->endObject()Landroid/util/JsonWriter;

    .line 372
    .line 373
    .line 374
    goto/16 :goto_0

    .line 375
    .line 376
    :cond_c
    invoke-virtual {v5}, Landroid/util/JsonWriter;->endArray()Landroid/util/JsonWriter;

    .line 377
    .line 378
    .line 379
    invoke-virtual {v4}, Ljava/io/StringWriter;->toString()Ljava/lang/String;

    .line 380
    .line 381
    .line 382
    move-result-object v0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 383
    :try_start_3
    invoke-virtual {v5}, Landroid/util/JsonWriter;->close()V
    :try_end_3
    .catch Ljava/io/IOException; {:try_start_3 .. :try_end_3} :catch_0

    .line 384
    .line 385
    .line 386
    move-object v13, v0

    .line 387
    goto :goto_7

    .line 388
    :catchall_0
    move-exception v0

    .line 389
    move-object v4, v0

    .line 390
    :try_start_4
    invoke-virtual {v5}, Landroid/util/JsonWriter;->close()V
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_1

    .line 391
    .line 392
    .line 393
    goto :goto_6

    .line 394
    :catchall_1
    move-exception v0

    .line 395
    :try_start_5
    invoke-virtual {v4, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 396
    .line 397
    .line 398
    :goto_6
    throw v4
    :try_end_5
    .catch Ljava/io/IOException; {:try_start_5 .. :try_end_5} :catch_0

    .line 399
    :catch_0
    move-exception v0

    .line 400
    move-object v11, v0

    .line 401
    sget-object v0, Lpor;->a:Lxhg;

    .line 402
    .line 403
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 404
    .line 405
    .line 406
    move-result-object v5

    .line 407
    const-string v8, "listToJsonStr"

    .line 408
    .line 409
    const/16 v9, 0x13d

    .line 410
    .line 411
    const-string v6, "Error saving json string"

    .line 412
    .line 413
    const-string v7, "com/google/android/libraries/inputmethod/keyboard/impl/JsonUtils"

    .line 414
    .line 415
    invoke-static/range {v5 .. v11}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 416
    .line 417
    .line 418
    :cond_d
    :goto_7
    invoke-virtual {v2, v3, v13}, Lcgm;->i(Ljava/lang/String;Ljava/lang/String;)V

    .line 419
    .line 420
    .line 421
    const/4 v2, 0x0

    .line 422
    iput-boolean v2, v1, Lppr;->d:Z

    .line 423
    .line 424
    :cond_e
    return-void
.end method

.method public final dump(Landroid/util/Printer;Z)V
    .locals 7

    .line 1
    iget-object p2, p0, Lppr;->b:Ljava/util/Set;

    .line 2
    .line 3
    monitor-enter p2

    .line 4
    :try_start_0
    invoke-interface {p2}, Ljava/util/Set;->size()I

    .line 5
    .line 6
    .line 7
    move-result v0

    .line 8
    monitor-exit p2
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 9
    iget-object p2, p0, Lppr;->f:Lqge;

    .line 10
    .line 11
    sget-object v1, Ljava/util/Locale;->US:Ljava/util/Locale;

    .line 12
    .line 13
    iget-object v2, p0, Lppr;->g:Ljava/lang/String;

    .line 14
    .line 15
    iget-object v3, p0, Lppr;->c:Landroid/util/LruCache;

    .line 16
    .line 17
    invoke-virtual {v3}, Landroid/util/LruCache;->size()I

    .line 18
    .line 19
    .line 20
    move-result v4

    .line 21
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 22
    .line 23
    .line 24
    move-result-object v4

    .line 25
    const/4 v5, 0x6

    .line 26
    new-array v5, v5, [Ljava/lang/Object;

    .line 27
    .line 28
    const/4 v6, 0x2

    .line 29
    aput-object v4, v5, v6

    .line 30
    .line 31
    invoke-virtual {v3}, Landroid/util/LruCache;->maxSize()I

    .line 32
    .line 33
    .line 34
    move-result v3

    .line 35
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 36
    .line 37
    .line 38
    move-result-object v3

    .line 39
    const/4 v4, 0x3

    .line 40
    aput-object v3, v5, v4

    .line 41
    .line 42
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 43
    .line 44
    .line 45
    move-result-object v0

    .line 46
    const/4 v3, 0x4

    .line 47
    aput-object v0, v5, v3

    .line 48
    .line 49
    iget-boolean p0, p0, Lppr;->d:Z

    .line 50
    .line 51
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 52
    .line 53
    .line 54
    move-result-object p0

    .line 55
    const/4 v0, 0x0

    .line 56
    aput-object p2, v5, v0

    .line 57
    .line 58
    const/4 p2, 0x1

    .line 59
    aput-object v2, v5, p2

    .line 60
    .line 61
    const/4 p2, 0x5

    .line 62
    aput-object p0, v5, p2

    .line 63
    .line 64
    const-string p0, "type=%s, prefKey=%s, lruSize=%d/%d, listeners=%d, changed=%b"

    .line 65
    .line 66
    invoke-static {v1, p0, v5}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 67
    .line 68
    .line 69
    move-result-object p0

    .line 70
    invoke-interface {p1, p0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 71
    .line 72
    .line 73
    return-void

    .line 74
    :goto_0
    :try_start_1
    monitor-exit p2
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 75
    throw p0

    .line 76
    :catchall_0
    move-exception p0

    .line 77
    goto :goto_0
.end method

.method public final synthetic dump(Loby;Landroid/util/Printer;Z)V
    .locals 0

    const/4 p1, 0x0

    .line 78
    invoke-interface {p0, p2, p1}, Lobz;->dump(Landroid/util/Printer;Z)V

    return-void
.end method

.method public final e()V
    .locals 11

    .line 1
    iget-object p0, p0, Lppr;->b:Ljava/util/Set;

    .line 2
    .line 3
    monitor-enter p0

    .line 4
    :try_start_0
    new-instance v0, Ljava/util/ArrayList;

    .line 5
    .line 6
    invoke-direct {v0, p0}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

    .line 7
    .line 8
    .line 9
    monitor-exit p0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 10
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 11
    .line 12
    .line 13
    move-result p0

    .line 14
    const/4 v1, 0x0

    .line 15
    move v2, v1

    .line 16
    :goto_0
    if-ge v2, p0, :cond_4

    .line 17
    .line 18
    invoke-interface {v0, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 19
    .line 20
    .line 21
    move-result-object v3

    .line 22
    check-cast v3, Lixs;

    .line 23
    .line 24
    iget-object v4, v3, Lixs;->a:Ljava/lang/Object;

    .line 25
    .line 26
    check-cast v4, Lppr;

    .line 27
    .line 28
    invoke-virtual {v4}, Lppr;->b()Lwyx;

    .line 29
    .line 30
    .line 31
    move-result-object v4

    .line 32
    invoke-virtual {v4}, Lwyx;->isEmpty()Z

    .line 33
    .line 34
    .line 35
    move-result v5

    .line 36
    const/4 v6, 0x0

    .line 37
    if-eqz v5, :cond_0

    .line 38
    .line 39
    iget-object v3, v3, Lixs;->b:Ljava/lang/Object;

    .line 40
    .line 41
    check-cast v3, Lixt;

    .line 42
    .line 43
    invoke-virtual {v3, v6}, Lixt;->c(Lcom/google/android/apps/inputmethod/libs/badwordchecker/AhoCorasickBadWordChecker;)V

    .line 44
    .line 45
    .line 46
    goto :goto_2

    .line 47
    :cond_0
    new-instance v5, Ljava/util/ArrayList;

    .line 48
    .line 49
    invoke-direct {v5}, Ljava/util/ArrayList;-><init>()V

    .line 50
    .line 51
    .line 52
    invoke-interface {v4}, Ljava/util/List;->size()I

    .line 53
    .line 54
    .line 55
    move-result v7

    .line 56
    move v8, v1

    .line 57
    :goto_1
    if-ge v8, v7, :cond_2

    .line 58
    .line 59
    invoke-interface {v4, v8}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 60
    .line 61
    .line 62
    move-result-object v9

    .line 63
    check-cast v9, Lppq;

    .line 64
    .line 65
    invoke-virtual {v9}, Lppq;->a()Ljava/lang/String;

    .line 66
    .line 67
    .line 68
    move-result-object v9

    .line 69
    invoke-static {v9}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 70
    .line 71
    .line 72
    move-result v10

    .line 73
    if-nez v10, :cond_1

    .line 74
    .line 75
    invoke-interface {v5, v9}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 76
    .line 77
    .line 78
    :cond_1
    add-int/lit8 v8, v8, 0x1

    .line 79
    .line 80
    goto :goto_1

    .line 81
    :cond_2
    invoke-interface {v5}, Ljava/util/List;->isEmpty()Z

    .line 82
    .line 83
    .line 84
    move-result v4

    .line 85
    if-eqz v4, :cond_3

    .line 86
    .line 87
    iget-object v3, v3, Lixs;->b:Ljava/lang/Object;

    .line 88
    .line 89
    check-cast v3, Lixt;

    .line 90
    .line 91
    invoke-virtual {v3, v6}, Lixt;->c(Lcom/google/android/apps/inputmethod/libs/badwordchecker/AhoCorasickBadWordChecker;)V

    .line 92
    .line 93
    .line 94
    goto :goto_2

    .line 95
    :cond_3
    iget-object v3, v3, Lixs;->b:Ljava/lang/Object;

    .line 96
    .line 97
    invoke-static {v5, v1}, Lcom/google/android/apps/inputmethod/libs/badwordchecker/AhoCorasickBadWordChecker;->b(Ljava/util/Collection;Z)Lcom/google/android/apps/inputmethod/libs/badwordchecker/AhoCorasickBadWordChecker;

    .line 98
    .line 99
    .line 100
    move-result-object v4

    .line 101
    check-cast v3, Lixt;

    .line 102
    .line 103
    invoke-virtual {v3, v4}, Lixt;->c(Lcom/google/android/apps/inputmethod/libs/badwordchecker/AhoCorasickBadWordChecker;)V

    .line 104
    .line 105
    .line 106
    :goto_2
    add-int/lit8 v2, v2, 0x1

    .line 107
    .line 108
    goto :goto_0

    .line 109
    :cond_4
    return-void

    .line 110
    :goto_3
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 111
    throw v0

    .line 112
    :catchall_0
    move-exception v0

    .line 113
    goto :goto_3
.end method

.method public final getDumpableTag()Ljava/lang/String;
    .locals 0

    .line 1
    const-string p0, "RecentKeyDataManager"

    .line 2
    .line 3
    return-object p0
.end method

.method public final synthetic supportDumpOnWorkerThread()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method
