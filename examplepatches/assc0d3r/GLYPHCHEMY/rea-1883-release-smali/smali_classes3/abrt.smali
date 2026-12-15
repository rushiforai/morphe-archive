.class public final Labrt;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Ljava/util/List;


# instance fields
.field public final b:Ljava/lang/ThreadLocal;

.field public final c:Ljava/util/LinkedHashMap;

.field private final d:Ljava/util/List;


# direct methods
.method static constructor <clinit>()V
    .locals 4

    .line 1
    new-instance v0, Lacvd;

    .line 2
    .line 3
    const/4 v1, 0x6

    .line 4
    invoke-direct {v0, v1}, Lacvd;-><init>(I)V

    .line 5
    .line 6
    .line 7
    sget-object v1, Labsf;->a:Labsf;

    .line 8
    .line 9
    invoke-interface {v0, v1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 10
    .line 11
    .line 12
    sget-object v1, Labqw;->a:Labqv;

    .line 13
    .line 14
    invoke-interface {v0, v1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 15
    .line 16
    .line 17
    sget-object v1, Labrq;->a:Labqv;

    .line 18
    .line 19
    invoke-interface {v0, v1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 20
    .line 21
    .line 22
    sget-object v1, Labqj;->a:Labqv;

    .line 23
    .line 24
    invoke-interface {v0, v1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 25
    .line 26
    .line 27
    const/4 v1, 0x0

    .line 28
    :try_start_0
    const-string v2, "com.squareup.moshi.RecordJsonAdapter"

    .line 29
    .line 30
    invoke-static {v2}, Ljava/lang/Class;->forName(Ljava/lang/String;)Ljava/lang/Class;

    .line 31
    .line 32
    .line 33
    move-result-object v2

    .line 34
    const-string v3, "Factory"

    .line 35
    .line 36
    invoke-virtual {v2, v3}, Ljava/lang/Class;->getField(Ljava/lang/String;)Ljava/lang/reflect/Field;

    .line 37
    .line 38
    .line 39
    move-result-object v2

    .line 40
    invoke-virtual {v2, v1}, Ljava/lang/reflect/Field;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 41
    .line 42
    .line 43
    move-result-object v2

    .line 44
    const-string v3, "null cannot be cast to non-null type com.squareup.moshi.JsonAdapter.Factory"

    .line 45
    .line 46
    invoke-static {v2, v3}, Lacyo;->d(Ljava/lang/Object;Ljava/lang/String;)V

    .line 47
    .line 48
    .line 49
    check-cast v2, Labqy;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 50
    .line 51
    move-object v1, v2

    .line 52
    :catchall_0
    if-eqz v1, :cond_0

    .line 53
    .line 54
    invoke-interface {v0, v1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 55
    .line 56
    .line 57
    :cond_0
    sget-object v1, Labqs;->a:Labqr;

    .line 58
    .line 59
    invoke-interface {v0, v1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 60
    .line 61
    .line 62
    invoke-virtual {v0}, Lacvd;->f()Ljava/util/List;

    .line 63
    .line 64
    .line 65
    move-result-object v0

    .line 66
    sput-object v0, Labrt;->a:Ljava/util/List;

    .line 67
    .line 68
    return-void
.end method

.method public constructor <init>(Laapd;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Lacvd;

    .line 5
    .line 6
    const/16 v1, 0xa

    .line 7
    .line 8
    invoke-direct {v0, v1}, Lacvd;-><init>(I)V

    .line 9
    .line 10
    .line 11
    iget-object p1, p1, Laapd;->a:Ljava/lang/Object;

    .line 12
    .line 13
    invoke-interface {v0, p1}, Ljava/util/List;->addAll(Ljava/util/Collection;)Z

    .line 14
    .line 15
    .line 16
    sget-object p1, Labrt;->a:Ljava/util/List;

    .line 17
    .line 18
    invoke-interface {v0, p1}, Ljava/util/List;->addAll(Ljava/util/Collection;)Z

    .line 19
    .line 20
    .line 21
    invoke-virtual {v0}, Lacvd;->f()Ljava/util/List;

    .line 22
    .line 23
    .line 24
    move-result-object p1

    .line 25
    iput-object p1, p0, Labrt;->d:Ljava/util/List;

    .line 26
    .line 27
    new-instance p1, Ljava/lang/ThreadLocal;

    .line 28
    .line 29
    invoke-direct {p1}, Ljava/lang/ThreadLocal;-><init>()V

    .line 30
    .line 31
    .line 32
    iput-object p1, p0, Labrt;->b:Ljava/lang/ThreadLocal;

    .line 33
    .line 34
    new-instance p1, Ljava/util/LinkedHashMap;

    .line 35
    .line 36
    invoke-direct {p1}, Ljava/util/LinkedHashMap;-><init>()V

    .line 37
    .line 38
    .line 39
    iput-object p1, p0, Labrt;->c:Ljava/util/LinkedHashMap;

    .line 40
    .line 41
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Class;)Labqz;
    .locals 1

    .line 1
    const-string v0, "type"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    sget-object v0, Labsj;->a:Ljava/util/Set;

    .line 7
    .line 8
    invoke-virtual {p0, p1, v0}, Labrt;->c(Ljava/lang/reflect/Type;Ljava/util/Set;)Labqz;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    return-object p0
.end method

.method public final b(Ljava/lang/reflect/Type;)Labqz;
    .locals 1

    .line 1
    const-string v0, "type"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    sget-object v0, Labsj;->a:Ljava/util/Set;

    .line 7
    .line 8
    invoke-virtual {p0, p1, v0}, Labrt;->c(Ljava/lang/reflect/Type;Ljava/util/Set;)Labqz;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    return-object p0
.end method

.method public final c(Ljava/lang/reflect/Type;Ljava/util/Set;)Labqz;
    .locals 1

    .line 1
    const-string v0, "type"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const/4 v0, 0x0

    .line 7
    invoke-virtual {p0, p1, p2, v0}, Labrt;->d(Ljava/lang/reflect/Type;Ljava/util/Set;Ljava/lang/String;)Labqz;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    return-object p0
.end method

.method public final d(Ljava/lang/reflect/Type;Ljava/util/Set;Ljava/lang/String;)Labqz;
    .locals 10

    .line 1
    const-string v0, "type"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v0, "annotations"

    .line 7
    .line 8
    invoke-static {p2, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    invoke-static {p1}, Labsj;->g(Ljava/lang/reflect/Type;)Ljava/lang/reflect/Type;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    const-string v1, "<this>"

    .line 16
    .line 17
    invoke-static {v0, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 18
    .line 19
    .line 20
    instance-of v1, v0, Ljava/lang/reflect/WildcardType;

    .line 21
    .line 22
    const/4 v2, 0x1

    .line 23
    const/4 v3, 0x0

    .line 24
    if-eqz v1, :cond_1

    .line 25
    .line 26
    move-object v1, v0

    .line 27
    check-cast v1, Ljava/lang/reflect/WildcardType;

    .line 28
    .line 29
    invoke-interface {v1}, Ljava/lang/reflect/WildcardType;->getLowerBounds()[Ljava/lang/reflect/Type;

    .line 30
    .line 31
    .line 32
    move-result-object v4

    .line 33
    invoke-static {v4}, Lacyo;->c(Ljava/lang/Object;)V

    .line 34
    .line 35
    .line 36
    array-length v4, v4

    .line 37
    if-nez v4, :cond_1

    .line 38
    .line 39
    invoke-interface {v1}, Ljava/lang/reflect/WildcardType;->getUpperBounds()[Ljava/lang/reflect/Type;

    .line 40
    .line 41
    .line 42
    move-result-object v0

    .line 43
    array-length v1, v0

    .line 44
    if-ne v1, v2, :cond_0

    .line 45
    .line 46
    aget-object v0, v0, v3

    .line 47
    .line 48
    const-string v1, "get(...)"

    .line 49
    .line 50
    invoke-static {v0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 51
    .line 52
    .line 53
    goto :goto_0

    .line 54
    :cond_0
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 55
    .line 56
    const-string p1, "Failed requirement."

    .line 57
    .line 58
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 59
    .line 60
    .line 61
    throw p0

    .line 62
    :cond_1
    :goto_0
    invoke-interface {p2}, Ljava/util/Set;->isEmpty()Z

    .line 63
    .line 64
    .line 65
    move-result v1

    .line 66
    if-eqz v1, :cond_2

    .line 67
    .line 68
    move-object v1, v0

    .line 69
    goto :goto_1

    .line 70
    :cond_2
    const/4 v1, 0x2

    .line 71
    new-array v1, v1, [Ljava/lang/Object;

    .line 72
    .line 73
    aput-object v0, v1, v3

    .line 74
    .line 75
    aput-object p2, v1, v2

    .line 76
    .line 77
    invoke-static {v1}, Lzws;->al([Ljava/lang/Object;)Ljava/util/List;

    .line 78
    .line 79
    .line 80
    move-result-object v1

    .line 81
    :goto_1
    iget-object v4, p0, Labrt;->c:Ljava/util/LinkedHashMap;

    .line 82
    .line 83
    monitor-enter v4

    .line 84
    :try_start_0
    invoke-virtual {v4, v1}, Ljava/util/LinkedHashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 85
    .line 86
    .line 87
    move-result-object v5

    .line 88
    check-cast v5, Labqz;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 89
    .line 90
    monitor-exit v4

    .line 91
    if-nez v5, :cond_f

    .line 92
    .line 93
    iget-object v4, p0, Labrt;->b:Ljava/lang/ThreadLocal;

    .line 94
    .line 95
    invoke-virtual {v4}, Ljava/lang/ThreadLocal;->get()Ljava/lang/Object;

    .line 96
    .line 97
    .line 98
    move-result-object v5

    .line 99
    check-cast v5, Labrs;

    .line 100
    .line 101
    if-nez v5, :cond_3

    .line 102
    .line 103
    new-instance v5, Labrs;

    .line 104
    .line 105
    invoke-direct {v5, p0}, Labrs;-><init>(Labrt;)V

    .line 106
    .line 107
    .line 108
    invoke-virtual {v4, v5}, Ljava/lang/ThreadLocal;->set(Ljava/lang/Object;)V

    .line 109
    .line 110
    .line 111
    :cond_3
    const-string v4, "type"

    .line 112
    .line 113
    invoke-static {v0, v4}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 114
    .line 115
    .line 116
    const-string v4, "cacheKey"

    .line 117
    .line 118
    invoke-static {v1, v4}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 119
    .line 120
    .line 121
    iget-object v4, v5, Labrs;->a:Ljava/util/List;

    .line 122
    .line 123
    invoke-interface {v4}, Ljava/util/List;->size()I

    .line 124
    .line 125
    .line 126
    move-result v6

    .line 127
    move v7, v3

    .line 128
    :goto_2
    if-ge v7, v6, :cond_5

    .line 129
    .line 130
    invoke-interface {v4, v7}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 131
    .line 132
    .line 133
    move-result-object v8

    .line 134
    check-cast v8, Labrr;

    .line 135
    .line 136
    iget-object v9, v8, Labrr;->c:Ljava/lang/Object;

    .line 137
    .line 138
    invoke-static {v9, v1}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 139
    .line 140
    .line 141
    move-result v9

    .line 142
    if-eqz v9, :cond_4

    .line 143
    .line 144
    const-string p3, "null cannot be cast to non-null type com.squareup.moshi.Moshi.Lookup<T of com.squareup.moshi.Moshi.LookupChain.push>"

    .line 145
    .line 146
    invoke-static {v8, p3}, Lacyo;->d(Ljava/lang/Object;Ljava/lang/String;)V

    .line 147
    .line 148
    .line 149
    iget-object p3, v5, Labrs;->b:Lacul;

    .line 150
    .line 151
    invoke-virtual {p3, v8}, Lacul;->addLast(Ljava/lang/Object;)V

    .line 152
    .line 153
    .line 154
    iget-object p3, v8, Labrr;->d:Labqz;

    .line 155
    .line 156
    if-nez p3, :cond_6

    .line 157
    .line 158
    move-object p3, v8

    .line 159
    goto :goto_3

    .line 160
    :cond_4
    add-int/lit8 v7, v7, 0x1

    .line 161
    .line 162
    goto :goto_2

    .line 163
    :cond_5
    new-instance v6, Labrr;

    .line 164
    .line 165
    invoke-direct {v6, v0, p3, v1}, Labrr;-><init>(Ljava/lang/reflect/Type;Ljava/lang/String;Ljava/lang/Object;)V

    .line 166
    .line 167
    .line 168
    invoke-interface {v4, v6}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 169
    .line 170
    .line 171
    iget-object p3, v5, Labrs;->b:Lacul;

    .line 172
    .line 173
    invoke-virtual {p3, v6}, Lacul;->addLast(Ljava/lang/Object;)V

    .line 174
    .line 175
    .line 176
    const/4 p3, 0x0

    .line 177
    :cond_6
    :goto_3
    if-eqz p3, :cond_7

    .line 178
    .line 179
    invoke-virtual {v5, v3}, Labrs;->a(Z)V

    .line 180
    .line 181
    .line 182
    move-object v5, p3

    .line 183
    return-object v5

    .line 184
    :cond_7
    :try_start_1
    iget-object p3, p0, Labrt;->d:Ljava/util/List;

    .line 185
    .line 186
    move-object v1, p3

    .line 187
    check-cast v1, Lacvd;

    .line 188
    .line 189
    iget v1, v1, Lacvd;->b:I

    .line 190
    .line 191
    move v4, v3

    .line 192
    :goto_4
    if-ge v4, v1, :cond_9

    .line 193
    .line 194
    invoke-interface {p3, v4}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 195
    .line 196
    .line 197
    move-result-object v6

    .line 198
    check-cast v6, Labqy;

    .line 199
    .line 200
    invoke-interface {v6, v0, p2, p0}, Labqy;->a(Ljava/lang/reflect/Type;Ljava/util/Set;Labrt;)Labqz;

    .line 201
    .line 202
    .line 203
    move-result-object v6

    .line 204
    if-nez v6, :cond_8

    .line 205
    .line 206
    add-int/lit8 v4, v4, 0x1

    .line 207
    .line 208
    goto :goto_4

    .line 209
    :cond_8
    iget-object p0, v5, Labrs;->b:Lacul;

    .line 210
    .line 211
    invoke-virtual {p0}, Lacul;->d()Ljava/lang/Object;

    .line 212
    .line 213
    .line 214
    move-result-object p0

    .line 215
    const-string p1, "null cannot be cast to non-null type com.squareup.moshi.Moshi.Lookup<T of com.squareup.moshi.Moshi.LookupChain.adapterFound>"

    .line 216
    .line 217
    invoke-static {p0, p1}, Lacyo;->d(Ljava/lang/Object;Ljava/lang/String;)V

    .line 218
    .line 219
    .line 220
    check-cast p0, Labrr;

    .line 221
    .line 222
    iput-object v6, p0, Labrr;->d:Labqz;
    :try_end_1
    .catch Ljava/lang/IllegalArgumentException; {:try_start_1 .. :try_end_1} :catch_0
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 223
    .line 224
    invoke-virtual {v5, v2}, Labrs;->a(Z)V

    .line 225
    .line 226
    .line 227
    move-object v5, v6

    .line 228
    return-object v5

    .line 229
    :cond_9
    :try_start_2
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 230
    .line 231
    const-string p3, "<this>"

    .line 232
    .line 233
    invoke-static {p1, p3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 234
    .line 235
    .line 236
    const-string p3, "annotations"

    .line 237
    .line 238
    invoke-static {p2, p3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 239
    .line 240
    .line 241
    invoke-interface {p2}, Ljava/util/Set;->isEmpty()Z

    .line 242
    .line 243
    .line 244
    move-result p3

    .line 245
    if-eqz p3, :cond_a

    .line 246
    .line 247
    const-string p2, " (with no annotations)"

    .line 248
    .line 249
    goto :goto_5

    .line 250
    :cond_a
    const-string p3, " annotated "

    .line 251
    .line 252
    invoke-static {p2}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 253
    .line 254
    .line 255
    invoke-static {p2}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 256
    .line 257
    .line 258
    move-result-object p2

    .line 259
    invoke-virtual {p3, p2}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 260
    .line 261
    .line 262
    move-result-object p2

    .line 263
    :goto_5
    invoke-static {p1}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 264
    .line 265
    .line 266
    invoke-static {p1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 267
    .line 268
    .line 269
    move-result-object p1

    .line 270
    invoke-virtual {p1, p2}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 271
    .line 272
    .line 273
    move-result-object p1

    .line 274
    const-string p2, "No JsonAdapter for "

    .line 275
    .line 276
    invoke-static {p1, p2}, La;->cn(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 277
    .line 278
    .line 279
    move-result-object p1

    .line 280
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 281
    .line 282
    .line 283
    throw p0
    :try_end_2
    .catch Ljava/lang/IllegalArgumentException; {:try_start_2 .. :try_end_2} :catch_0
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 284
    :catch_0
    move-exception p0

    .line 285
    :try_start_3
    iget-boolean p1, v5, Labrs;->c:Z

    .line 286
    .line 287
    if-nez p1, :cond_e

    .line 288
    .line 289
    iput-boolean v2, v5, Labrs;->c:Z

    .line 290
    .line 291
    iget-object p1, v5, Labrs;->b:Lacul;

    .line 292
    .line 293
    iget p2, p1, Lacul;->a:I

    .line 294
    .line 295
    if-ne p2, v2, :cond_b

    .line 296
    .line 297
    invoke-virtual {p1}, Lacul;->c()Ljava/lang/Object;

    .line 298
    .line 299
    .line 300
    move-result-object p2

    .line 301
    check-cast p2, Labrr;

    .line 302
    .line 303
    iget-object p2, p2, Labrr;->b:Ljava/lang/String;

    .line 304
    .line 305
    if-eqz p2, :cond_e

    .line 306
    .line 307
    :cond_b
    new-instance p2, Ljava/lang/StringBuilder;

    .line 308
    .line 309
    invoke-direct {p2}, Ljava/lang/StringBuilder;-><init>()V

    .line 310
    .line 311
    .line 312
    invoke-virtual {p0}, Ljava/lang/IllegalArgumentException;->getMessage()Ljava/lang/String;

    .line 313
    .line 314
    .line 315
    move-result-object p3

    .line 316
    invoke-virtual {p2, p3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 317
    .line 318
    .line 319
    new-instance p3, Lacuw;

    .line 320
    .line 321
    invoke-direct {p3, p1}, Lacuw;-><init>(Ljava/util/List;)V

    .line 322
    .line 323
    .line 324
    new-instance p1, Lacuv;

    .line 325
    .line 326
    invoke-direct {p1, p3, v3}, Lacuv;-><init>(Lacuw;I)V

    .line 327
    .line 328
    .line 329
    :goto_6
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 330
    .line 331
    .line 332
    move-result p3

    .line 333
    if-eqz p3, :cond_d

    .line 334
    .line 335
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 336
    .line 337
    .line 338
    move-result-object p3

    .line 339
    check-cast p3, Labrr;

    .line 340
    .line 341
    const-string v0, "\nfor "

    .line 342
    .line 343
    invoke-virtual {p2, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 344
    .line 345
    .line 346
    iget-object v0, p3, Labrr;->a:Ljava/lang/reflect/Type;

    .line 347
    .line 348
    invoke-virtual {p2, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 349
    .line 350
    .line 351
    iget-object p3, p3, Labrr;->b:Ljava/lang/String;

    .line 352
    .line 353
    if-eqz p3, :cond_c

    .line 354
    .line 355
    const/16 v0, 0x20

    .line 356
    .line 357
    invoke-virtual {p2, v0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 358
    .line 359
    .line 360
    invoke-virtual {p2, p3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 361
    .line 362
    .line 363
    :cond_c
    goto :goto_6

    .line 364
    :cond_d
    invoke-virtual {p2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 365
    .line 366
    .line 367
    move-result-object p1

    .line 368
    new-instance p2, Ljava/lang/IllegalArgumentException;

    .line 369
    .line 370
    invoke-direct {p2, p1, p0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 371
    .line 372
    .line 373
    move-object p0, p2

    .line 374
    :cond_e
    throw p0
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 375
    :catchall_0
    move-exception p0

    .line 376
    invoke-virtual {v5, v3}, Labrs;->a(Z)V

    .line 377
    .line 378
    .line 379
    throw p0

    .line 380
    :cond_f
    return-object v5

    .line 381
    :catchall_1
    move-exception p0

    .line 382
    monitor-exit v4

    .line 383
    throw p0
.end method
