.class public final synthetic Lqru;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lwqz;


# instance fields
.field public final synthetic a:Lcom/google/research/scam/android/Scorer;

.field public final synthetic b:[F

.field public final synthetic c:F

.field public final synthetic d:I

.field public final synthetic e:I


# direct methods
.method public synthetic constructor <init>(Lcom/google/research/scam/android/Scorer;[FFII)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lqru;->a:Lcom/google/research/scam/android/Scorer;

    .line 5
    .line 6
    iput-object p2, p0, Lqru;->b:[F

    .line 7
    .line 8
    iput p3, p0, Lqru;->c:F

    .line 9
    .line 10
    iput p4, p0, Lqru;->d:I

    .line 11
    .line 12
    iput p5, p0, Lqru;->e:I

    .line 13
    .line 14
    return-void
.end method


# virtual methods
.method public final apply(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 13

    .line 1
    check-cast p1, Lwyx;

    .line 2
    .line 3
    invoke-static {p1}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    new-instance v1, Lovl;

    .line 8
    .line 9
    const/16 v2, 0x9

    .line 10
    .line 11
    invoke-direct {v1, v2}, Lovl;-><init>(I)V

    .line 12
    .line 13
    .line 14
    invoke-interface {v0, v1}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 15
    .line 16
    .line 17
    move-result-object v0

    .line 18
    new-instance v1, Lhww;

    .line 19
    .line 20
    const/4 v2, 0x3

    .line 21
    invoke-direct {v1, v2}, Lhww;-><init>(I)V

    .line 22
    .line 23
    .line 24
    invoke-interface {v0, v1}, Lj$/util/stream/Stream;->toArray(Ljava/util/function/IntFunction;)[Ljava/lang/Object;

    .line 25
    .line 26
    .line 27
    move-result-object v0

    .line 28
    check-cast v0, [Labef;

    .line 29
    .line 30
    array-length v1, v0

    .line 31
    new-array v2, v1, [J

    .line 32
    .line 33
    const/4 v3, 0x0

    .line 34
    move v4, v3

    .line 35
    :goto_0
    if-ge v4, v1, :cond_0

    .line 36
    .line 37
    aget-object v5, v0, v4

    .line 38
    .line 39
    iget-wide v5, v5, Labef;->d:J

    .line 40
    .line 41
    aput-wide v5, v2, v4

    .line 42
    .line 43
    add-int/lit8 v4, v4, 0x1

    .line 44
    .line 45
    goto :goto_0

    .line 46
    :cond_0
    iget-object v4, p0, Lqru;->b:[F

    .line 47
    .line 48
    iget-object v5, p0, Lqru;->a:Lcom/google/research/scam/android/Scorer;

    .line 49
    .line 50
    iget-wide v6, v5, Lcom/google/research/scam/android/Scorer;->a:J

    .line 51
    .line 52
    invoke-virtual {v5, v6, v7, v4, v2}, Lcom/google/research/scam/android/Scorer;->computeScoreImpl(J[F[J)[F

    .line 53
    .line 54
    .line 55
    move-result-object v2

    .line 56
    new-instance v4, Ljava/util/LinkedHashMap;

    .line 57
    .line 58
    invoke-direct {v4}, Ljava/util/LinkedHashMap;-><init>()V

    .line 59
    .line 60
    .line 61
    move v5, v3

    .line 62
    :goto_1
    array-length v6, v2

    .line 63
    if-ge v5, v6, :cond_3

    .line 64
    .line 65
    move v6, v3

    .line 66
    :goto_2
    if-ge v6, v1, :cond_2

    .line 67
    .line 68
    aget-object v7, v0, v6

    .line 69
    .line 70
    move v8, v3

    .line 71
    :goto_3
    invoke-virtual {v7}, Labef;->a()I

    .line 72
    .line 73
    .line 74
    move-result v9

    .line 75
    if-ge v8, v9, :cond_1

    .line 76
    .line 77
    invoke-virtual {v7, v8}, Labef;->b(I)Ljava/lang/String;

    .line 78
    .line 79
    .line 80
    move-result-object v9

    .line 81
    aget v10, v2, v5

    .line 82
    .line 83
    invoke-static {v10}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 84
    .line 85
    .line 86
    move-result-object v10

    .line 87
    invoke-virtual {v4, v9, v10}, Ljava/util/LinkedHashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 88
    .line 89
    .line 90
    add-int/lit8 v5, v5, 0x1

    .line 91
    .line 92
    add-int/lit8 v8, v8, 0x1

    .line 93
    .line 94
    goto :goto_3

    .line 95
    :cond_1
    add-int/lit8 v6, v6, 0x1

    .line 96
    .line 97
    goto :goto_2

    .line 98
    :cond_2
    goto :goto_1

    .line 99
    :cond_3
    iget v0, p0, Lqru;->e:I

    .line 100
    .line 101
    iget v1, p0, Lqru;->d:I

    .line 102
    .line 103
    iget p0, p0, Lqru;->c:F

    .line 104
    .line 105
    invoke-virtual {v4}, Ljava/util/LinkedHashMap;->size()I

    .line 106
    .line 107
    .line 108
    new-instance v2, Lhsq;

    .line 109
    .line 110
    const/4 v5, 0x4

    .line 111
    invoke-direct {v2, p0, v5}, Lhsq;-><init>(FI)V

    .line 112
    .line 113
    .line 114
    invoke-static {}, Lj$/util/Map$Entry$-CC;->comparingByValue()Ljava/util/Comparator;

    .line 115
    .line 116
    .line 117
    move-result-object p0

    .line 118
    if-gtz v1, :cond_4

    .line 119
    .line 120
    invoke-virtual {v4}, Ljava/util/LinkedHashMap;->entrySet()Ljava/util/Set;

    .line 121
    .line 122
    .line 123
    move-result-object p1

    .line 124
    invoke-static {p1}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 125
    .line 126
    .line 127
    move-result-object p1

    .line 128
    invoke-interface {p1, v2}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    .line 129
    .line 130
    .line 131
    move-result-object p1

    .line 132
    invoke-static {v0, p0}, Lswq;->o(ILjava/util/Comparator;)Lj$/util/stream/Collector;

    .line 133
    .line 134
    .line 135
    move-result-object p0

    .line 136
    invoke-interface {p1, p0}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 137
    .line 138
    .line 139
    move-result-object p0

    .line 140
    check-cast p0, Ljava/util/List;

    .line 141
    .line 142
    invoke-static {p0}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 143
    .line 144
    .line 145
    move-result-object p0

    .line 146
    new-instance p1, Lovl;

    .line 147
    .line 148
    const/16 v0, 0x8

    .line 149
    .line 150
    invoke-direct {p1, v0}, Lovl;-><init>(I)V

    .line 151
    .line 152
    .line 153
    invoke-interface {p0, p1}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 154
    .line 155
    .line 156
    move-result-object p0

    .line 157
    sget-object p1, Lwwd;->a:Lj$/util/stream/Collector;

    .line 158
    .line 159
    invoke-interface {p0, p1}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 160
    .line 161
    .line 162
    move-result-object p0

    .line 163
    check-cast p0, Lwyx;

    .line 164
    .line 165
    return-object p0

    .line 166
    :cond_4
    invoke-virtual {v4}, Ljava/util/LinkedHashMap;->entrySet()Ljava/util/Set;

    .line 167
    .line 168
    .line 169
    move-result-object v4

    .line 170
    invoke-static {v4}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 171
    .line 172
    .line 173
    move-result-object v4

    .line 174
    invoke-interface {v4, v2}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    .line 175
    .line 176
    .line 177
    move-result-object v2

    .line 178
    invoke-interface {v2, p0}, Lj$/util/stream/Stream;->sorted(Ljava/util/Comparator;)Lj$/util/stream/Stream;

    .line 179
    .line 180
    .line 181
    move-result-object p0

    .line 182
    sget-object v2, Lwwd;->a:Lj$/util/stream/Collector;

    .line 183
    .line 184
    invoke-interface {p0, v2}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 185
    .line 186
    .line 187
    move-result-object p0

    .line 188
    check-cast p0, Lwyx;

    .line 189
    .line 190
    invoke-virtual {p0}, Lwyx;->size()I

    .line 191
    .line 192
    .line 193
    new-instance v2, Lwys;

    .line 194
    .line 195
    invoke-direct {v2, v5}, Lwym;-><init>(I)V

    .line 196
    .line 197
    .line 198
    new-instance v4, Ljava/util/HashMap;

    .line 199
    .line 200
    invoke-direct {v4}, Ljava/util/HashMap;-><init>()V

    .line 201
    .line 202
    .line 203
    invoke-interface {p0}, Ljava/util/List;->size()I

    .line 204
    .line 205
    .line 206
    move-result v5

    .line 207
    move v6, v3

    .line 208
    move v7, v6

    .line 209
    :goto_4
    if-ge v6, v5, :cond_8

    .line 210
    .line 211
    invoke-interface {p0, v6}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 212
    .line 213
    .line 214
    move-result-object v8

    .line 215
    check-cast v8, Ljava/util/Map$Entry;

    .line 216
    .line 217
    if-ge v7, v0, :cond_8

    .line 218
    .line 219
    invoke-interface {v8}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 220
    .line 221
    .line 222
    move-result-object v9

    .line 223
    check-cast v9, Ljava/lang/String;

    .line 224
    .line 225
    invoke-interface {p1}, Ljava/util/List;->size()I

    .line 226
    .line 227
    .line 228
    move-result v10

    .line 229
    move v11, v3

    .line 230
    :goto_5
    if-ge v11, v10, :cond_6

    .line 231
    .line 232
    invoke-interface {p1, v11}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 233
    .line 234
    .line 235
    move-result-object v12

    .line 236
    check-cast v12, Lqrs;

    .line 237
    .line 238
    iget-object v12, v12, Lqrs;->b:Lwze;

    .line 239
    .line 240
    invoke-virtual {v12, v9}, Lwze;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 241
    .line 242
    .line 243
    move-result-object v12

    .line 244
    check-cast v12, Ljava/lang/Long;

    .line 245
    .line 246
    add-int/lit8 v11, v11, 0x1

    .line 247
    .line 248
    if-eqz v12, :cond_5

    .line 249
    .line 250
    invoke-virtual {v12}, Ljava/lang/Long;->longValue()J

    .line 251
    .line 252
    .line 253
    move-result-wide v10

    .line 254
    goto :goto_6

    .line 255
    :cond_5
    goto :goto_5

    .line 256
    :cond_6
    const-wide/16 v10, 0x0

    .line 257
    .line 258
    :goto_6
    invoke-static {v10, v11}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 259
    .line 260
    .line 261
    move-result-object v10

    .line 262
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 263
    .line 264
    .line 265
    move-result-object v11

    .line 266
    invoke-static {v4, v10, v11}, Lj$/util/Map$-EL;->getOrDefault(Ljava/util/Map;Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 267
    .line 268
    .line 269
    move-result-object v11

    .line 270
    check-cast v11, Ljava/lang/Integer;

    .line 271
    .line 272
    invoke-virtual {v11}, Ljava/lang/Integer;->intValue()I

    .line 273
    .line 274
    .line 275
    move-result v11

    .line 276
    if-ge v11, v1, :cond_7

    .line 277
    .line 278
    new-instance v12, Lqrx;

    .line 279
    .line 280
    invoke-interface {v8}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 281
    .line 282
    .line 283
    move-result-object v8

    .line 284
    check-cast v8, Ljava/lang/Float;

    .line 285
    .line 286
    invoke-virtual {v8}, Ljava/lang/Float;->floatValue()F

    .line 287
    .line 288
    .line 289
    move-result v8

    .line 290
    invoke-direct {v12, v9, v8}, Lqrx;-><init>(Ljava/lang/String;F)V

    .line 291
    .line 292
    .line 293
    invoke-virtual {v2, v12}, Lwys;->h(Ljava/lang/Object;)V

    .line 294
    .line 295
    .line 296
    add-int/lit8 v11, v11, 0x1

    .line 297
    .line 298
    invoke-static {v11}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 299
    .line 300
    .line 301
    move-result-object v8

    .line 302
    invoke-virtual {v4, v10, v8}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 303
    .line 304
    .line 305
    add-int/lit8 v7, v7, 0x1

    .line 306
    .line 307
    :cond_7
    add-int/lit8 v6, v6, 0x1

    .line 308
    .line 309
    goto :goto_4

    .line 310
    :cond_8
    invoke-virtual {v2}, Lwys;->g()Lwyx;

    .line 311
    .line 312
    .line 313
    move-result-object p0

    .line 314
    return-object p0
.end method
