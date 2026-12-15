.class public final Lkkj;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lsbb;


# static fields
.field public static final a:Lxhg;

.field public static final b:Lj$/time/Duration;

.field private static final j:Lwyx;

.field private static final k:Lkki;


# instance fields
.field public final c:Landroid/content/Context;

.field public final d:Ljava/util/concurrent/Executor;

.field public final e:Lkki;

.field public final f:Lkvl;

.field public final g:Lkvl;

.field public final h:Lkvl;

.field public final i:Lkvl;


# direct methods
.method static constructor <clinit>()V
    .locals 5

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/trainingcache/resulthandler/UserDictionaryTypoLcResultHandler"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lkkj;->a:Lxhg;

    .line 8
    .line 9
    const-wide/16 v0, 0x1e

    .line 10
    .line 11
    invoke-static {v0, v1}, Lj$/time/Duration;->ofSeconds(J)Lj$/time/Duration;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    sput-object v0, Lkkj;->b:Lj$/time/Duration;

    .line 16
    .line 17
    const-string v0, "("

    .line 18
    .line 19
    const-string v1, "["

    .line 20
    .line 21
    const-string v2, "->"

    .line 22
    .line 23
    const-string v3, "\u2192"

    .line 24
    .line 25
    const-string v4, ":"

    .line 26
    .line 27
    invoke-static {v2, v3, v4, v0, v1}, Lwyx;->u(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lwyx;

    .line 28
    .line 29
    .line 30
    move-result-object v0

    .line 31
    sput-object v0, Lkkj;->j:Lwyx;

    .line 32
    .line 33
    new-instance v0, Lkke;

    .line 34
    .line 35
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 36
    .line 37
    .line 38
    sput-object v0, Lkkj;->k:Lkki;

    .line 39
    .line 40
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Ljava/util/concurrent/Executor;)V
    .locals 5

    .line 1
    new-instance v0, Lkvl;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    new-instance v1, Lkvl;

    .line 7
    .line 8
    invoke-direct {v1}, Ljava/lang/Object;-><init>()V

    .line 9
    .line 10
    .line 11
    new-instance v2, Lkvl;

    .line 12
    .line 13
    invoke-direct {v2}, Ljava/lang/Object;-><init>()V

    .line 14
    .line 15
    .line 16
    new-instance v3, Lkvl;

    .line 17
    .line 18
    invoke-direct {v3}, Ljava/lang/Object;-><init>()V

    .line 19
    .line 20
    .line 21
    new-instance v4, Lkke;

    .line 22
    .line 23
    invoke-direct {v4}, Ljava/lang/Object;-><init>()V

    .line 24
    .line 25
    .line 26
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 27
    .line 28
    .line 29
    iput-object p1, p0, Lkkj;->c:Landroid/content/Context;

    .line 30
    .line 31
    iput-object p2, p0, Lkkj;->d:Ljava/util/concurrent/Executor;

    .line 32
    .line 33
    iput-object v0, p0, Lkkj;->f:Lkvl;

    .line 34
    .line 35
    iput-object v1, p0, Lkkj;->i:Lkvl;

    .line 36
    .line 37
    iput-object v2, p0, Lkkj;->h:Lkvl;

    .line 38
    .line 39
    iput-object v3, p0, Lkkj;->g:Lkvl;

    .line 40
    .line 41
    iput-object v4, p0, Lkkj;->e:Lkki;

    .line 42
    .line 43
    return-void
.end method

.method public static a(J)I
    .locals 2

    .line 1
    const-wide/32 v0, 0x7fffffff

    .line 2
    .line 3
    .line 4
    invoke-static {p0, p1, v0, v1}, Ljava/lang/Math;->min(JJ)J

    .line 5
    .line 6
    .line 7
    move-result-wide p0

    .line 8
    const-wide/16 v0, 0x1

    .line 9
    .line 10
    invoke-static {v0, v1, p0, p1}, Ljava/lang/Math;->max(JJ)J

    .line 11
    .line 12
    .line 13
    move-result-wide p0

    .line 14
    long-to-int p0, p0

    .line 15
    return p0
.end method

.method static c(Ljava/util/List;Ljava/util/List;)Lwyx;
    .locals 14

    .line 1
    new-instance v0, Ljava/util/HashMap;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/util/HashMap;-><init>()V

    .line 4
    .line 5
    .line 6
    const/4 v1, 0x0

    .line 7
    const/4 v2, 0x1

    .line 8
    if-eqz p1, :cond_1

    .line 9
    .line 10
    invoke-static {}, Lqht;->b()Lqhw;

    .line 11
    .line 12
    .line 13
    move-result-object v3

    .line 14
    sget-object v4, Lsbl;->J:Lsbl;

    .line 15
    .line 16
    invoke-interface {p1}, Ljava/util/List;->size()I

    .line 17
    .line 18
    .line 19
    move-result v5

    .line 20
    invoke-static {v5}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 21
    .line 22
    .line 23
    move-result-object v5

    .line 24
    new-array v6, v2, [Ljava/lang/Object;

    .line 25
    .line 26
    aput-object v5, v6, v1

    .line 27
    .line 28
    invoke-interface {v3, v4, v6}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 29
    .line 30
    .line 31
    invoke-interface {p1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 32
    .line 33
    .line 34
    move-result-object p1

    .line 35
    :goto_0
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 36
    .line 37
    .line 38
    move-result v3

    .line 39
    if-eqz v3, :cond_1

    .line 40
    .line 41
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 42
    .line 43
    .line 44
    move-result-object v3

    .line 45
    check-cast v3, Laawg;

    .line 46
    .line 47
    invoke-virtual {v3}, Laawg;->w()Ljava/lang/String;

    .line 48
    .line 49
    .line 50
    move-result-object v3

    .line 51
    invoke-virtual {v3}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 52
    .line 53
    .line 54
    move-result-object v3

    .line 55
    invoke-virtual {v3}, Ljava/lang/String;->isEmpty()Z

    .line 56
    .line 57
    .line 58
    move-result v4

    .line 59
    if-nez v4, :cond_0

    .line 60
    .line 61
    invoke-static {v3}, Lwcs;->z(Ljava/lang/String;)Ljava/lang/String;

    .line 62
    .line 63
    .line 64
    move-result-object v4

    .line 65
    invoke-interface {v0, v4, v3}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 66
    .line 67
    .line 68
    :cond_0
    goto :goto_0

    .line 69
    :cond_1
    new-instance p1, Lwys;

    .line 70
    .line 71
    const/4 v3, 0x4

    .line 72
    invoke-direct {p1, v3}, Lwym;-><init>(I)V

    .line 73
    .line 74
    .line 75
    new-instance v3, Ljava/util/HashSet;

    .line 76
    .line 77
    invoke-direct {v3}, Ljava/util/HashSet;-><init>()V

    .line 78
    .line 79
    .line 80
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 81
    .line 82
    .line 83
    move-result-object p0

    .line 84
    :goto_1
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 85
    .line 86
    .line 87
    move-result v4

    .line 88
    if-eqz v4, :cond_b

    .line 89
    .line 90
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 91
    .line 92
    .line 93
    move-result-object v4

    .line 94
    check-cast v4, Laawg;

    .line 95
    .line 96
    invoke-virtual {v4}, Laawg;->w()Ljava/lang/String;

    .line 97
    .line 98
    .line 99
    move-result-object v4

    .line 100
    invoke-static {v4}, Lwcs;->bG(Ljava/lang/String;)Z

    .line 101
    .line 102
    .line 103
    move-result v5

    .line 104
    if-nez v5, :cond_a

    .line 105
    .line 106
    const/16 v5, 0xa

    .line 107
    .line 108
    invoke-static {v5}, Lwsg;->b(C)Lwsg;

    .line 109
    .line 110
    .line 111
    move-result-object v5

    .line 112
    invoke-virtual {v5}, Lwsg;->h()Lwsg;

    .line 113
    .line 114
    .line 115
    move-result-object v5

    .line 116
    invoke-virtual {v5}, Lwsg;->a()Lwsg;

    .line 117
    .line 118
    .line 119
    move-result-object v5

    .line 120
    invoke-virtual {v5, v4}, Lwsg;->l(Ljava/lang/CharSequence;)Ljava/util/List;

    .line 121
    .line 122
    .line 123
    move-result-object v4

    .line 124
    invoke-interface {v4}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 125
    .line 126
    .line 127
    move-result-object v4

    .line 128
    :goto_2
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    .line 129
    .line 130
    .line 131
    move-result v5

    .line 132
    if-eqz v5, :cond_a

    .line 133
    .line 134
    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 135
    .line 136
    .line 137
    move-result-object v5

    .line 138
    check-cast v5, Ljava/lang/String;

    .line 139
    .line 140
    invoke-virtual {v5}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 141
    .line 142
    .line 143
    move-result-object v5

    .line 144
    invoke-virtual {v5}, Ljava/lang/String;->isEmpty()Z

    .line 145
    .line 146
    .line 147
    move-result v6

    .line 148
    if-nez v6, :cond_9

    .line 149
    .line 150
    const-string v6, "NONE"

    .line 151
    .line 152
    invoke-static {v5, v6}, Lwcs;->B(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 153
    .line 154
    .line 155
    move-result v7

    .line 156
    if-nez v7, :cond_9

    .line 157
    .line 158
    const-string v7, "NONE."

    .line 159
    .line 160
    invoke-static {v5, v7}, Lwcs;->B(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 161
    .line 162
    .line 163
    move-result v7

    .line 164
    if-nez v7, :cond_9

    .line 165
    .line 166
    const-string v7, "N/A"

    .line 167
    .line 168
    invoke-static {v5, v7}, Lwcs;->B(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 169
    .line 170
    .line 171
    move-result v8

    .line 172
    if-nez v8, :cond_9

    .line 173
    .line 174
    const-string v8, "^(?:[-*\u2022]|\\d+[.)])\\s*"

    .line 175
    .line 176
    const-string v9, ""

    .line 177
    .line 178
    invoke-virtual {v5, v8, v9}, Ljava/lang/String;->replaceFirst(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 179
    .line 180
    .line 181
    move-result-object v5

    .line 182
    invoke-virtual {v5}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 183
    .line 184
    .line 185
    move-result-object v5

    .line 186
    sget-object v8, Lkkj;->j:Lwyx;

    .line 187
    .line 188
    move-object v10, v8

    .line 189
    check-cast v10, Lxed;

    .line 190
    .line 191
    iget v10, v10, Lxed;->d:I

    .line 192
    .line 193
    const/4 v11, -0x1

    .line 194
    move v12, v1

    .line 195
    :goto_3
    if-ge v12, v10, :cond_4

    .line 196
    .line 197
    invoke-interface {v8, v12}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 198
    .line 199
    .line 200
    move-result-object v13

    .line 201
    check-cast v13, Ljava/lang/String;

    .line 202
    .line 203
    invoke-virtual {v5, v13}, Ljava/lang/String;->indexOf(Ljava/lang/String;)I

    .line 204
    .line 205
    .line 206
    move-result v13

    .line 207
    if-ltz v13, :cond_3

    .line 208
    .line 209
    if-ltz v11, :cond_2

    .line 210
    .line 211
    if-ge v13, v11, :cond_3

    .line 212
    .line 213
    :cond_2
    move v11, v13

    .line 214
    :cond_3
    add-int/lit8 v12, v12, 0x1

    .line 215
    .line 216
    goto :goto_3

    .line 217
    :cond_4
    if-ltz v11, :cond_5

    .line 218
    .line 219
    invoke-virtual {v5, v1, v11}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 220
    .line 221
    .line 222
    move-result-object v5

    .line 223
    invoke-virtual {v5}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 224
    .line 225
    .line 226
    move-result-object v5

    .line 227
    :cond_5
    const-string v8, "^[`\"\'*#_]+|[`\"\'*#_]+$"

    .line 228
    .line 229
    invoke-virtual {v5, v8, v9}, Ljava/lang/String;->replaceAll(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 230
    .line 231
    .line 232
    move-result-object v5

    .line 233
    invoke-virtual {v5}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 234
    .line 235
    .line 236
    move-result-object v5

    .line 237
    const-string v8, " "

    .line 238
    .line 239
    invoke-virtual {v5, v8}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    .line 240
    .line 241
    .line 242
    move-result v8

    .line 243
    if-eqz v8, :cond_7

    .line 244
    .line 245
    invoke-interface {v0}, Ljava/util/Map;->isEmpty()Z

    .line 246
    .line 247
    .line 248
    move-result v8

    .line 249
    if-nez v8, :cond_6

    .line 250
    .line 251
    invoke-static {v5}, Lwcs;->z(Ljava/lang/String;)Ljava/lang/String;

    .line 252
    .line 253
    .line 254
    move-result-object v8

    .line 255
    invoke-interface {v0, v8}, Ljava/util/Map;->containsKey(Ljava/lang/Object;)Z

    .line 256
    .line 257
    .line 258
    move-result v8

    .line 259
    if-nez v8, :cond_7

    .line 260
    .line 261
    :cond_6
    const/16 v8, 0x20

    .line 262
    .line 263
    invoke-static {v8}, Lwsg;->b(C)Lwsg;

    .line 264
    .line 265
    .line 266
    move-result-object v8

    .line 267
    invoke-virtual {v8}, Lwsg;->a()Lwsg;

    .line 268
    .line 269
    .line 270
    move-result-object v8

    .line 271
    invoke-virtual {v8, v5}, Lwsg;->j(Ljava/lang/CharSequence;)Ljava/lang/Iterable;

    .line 272
    .line 273
    .line 274
    move-result-object v5

    .line 275
    invoke-interface {v5}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 276
    .line 277
    .line 278
    move-result-object v5

    .line 279
    invoke-interface {v5}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 280
    .line 281
    .line 282
    move-result-object v5

    .line 283
    check-cast v5, Ljava/lang/String;

    .line 284
    .line 285
    :cond_7
    const-string v8, "^[.,;!?]+|[.,;!?]+$"

    .line 286
    .line 287
    invoke-virtual {v5, v8, v9}, Ljava/lang/String;->replaceAll(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 288
    .line 289
    .line 290
    move-result-object v5

    .line 291
    invoke-virtual {v5}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 292
    .line 293
    .line 294
    move-result-object v5

    .line 295
    invoke-virtual {v5}, Ljava/lang/String;->isEmpty()Z

    .line 296
    .line 297
    .line 298
    move-result v8

    .line 299
    if-nez v8, :cond_9

    .line 300
    .line 301
    invoke-static {v5, v6}, Lwcs;->B(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 302
    .line 303
    .line 304
    move-result v6

    .line 305
    if-nez v6, :cond_9

    .line 306
    .line 307
    invoke-static {v5, v7}, Lwcs;->B(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 308
    .line 309
    .line 310
    move-result v6

    .line 311
    if-nez v6, :cond_9

    .line 312
    .line 313
    invoke-virtual {v5}, Ljava/lang/String;->length()I

    .line 314
    .line 315
    .line 316
    move-result v6

    .line 317
    if-le v6, v2, :cond_9

    .line 318
    .line 319
    invoke-static {v5}, Lwcs;->z(Ljava/lang/String;)Ljava/lang/String;

    .line 320
    .line 321
    .line 322
    move-result-object v6

    .line 323
    invoke-interface {v0}, Ljava/util/Map;->isEmpty()Z

    .line 324
    .line 325
    .line 326
    move-result v7

    .line 327
    if-nez v7, :cond_8

    .line 328
    .line 329
    invoke-interface {v0, v6}, Ljava/util/Map;->containsKey(Ljava/lang/Object;)Z

    .line 330
    .line 331
    .line 332
    move-result v7

    .line 333
    if-eqz v7, :cond_9

    .line 334
    .line 335
    :cond_8
    invoke-static {v0, v6, v5}, Lj$/util/Map$-EL;->getOrDefault(Ljava/util/Map;Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 336
    .line 337
    .line 338
    move-result-object v5

    .line 339
    check-cast v5, Ljava/lang/String;

    .line 340
    .line 341
    invoke-interface {v3, v6}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 342
    .line 343
    .line 344
    move-result v6

    .line 345
    if-eqz v6, :cond_9

    .line 346
    .line 347
    invoke-virtual {p1, v5}, Lwys;->h(Ljava/lang/Object;)V

    .line 348
    .line 349
    .line 350
    :cond_9
    goto/16 :goto_2

    .line 351
    .line 352
    :cond_a
    goto/16 :goto_1

    .line 353
    .line 354
    :cond_b
    invoke-virtual {p1}, Lwys;->g()Lwyx;

    .line 355
    .line 356
    .line 357
    move-result-object p0

    .line 358
    return-object p0
.end method

.method static d(Landroid/content/Context;)Lxaf;
    .locals 7

    .line 1
    new-instance v0, Ljava/util/LinkedHashSet;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/util/LinkedHashSet;-><init>()V

    .line 4
    .line 5
    .line 6
    :try_start_0
    invoke-static {p0}, Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;->g(Landroid/content/Context;)Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;

    .line 7
    .line 8
    .line 9
    move-result-object p0

    .line 10
    invoke-virtual {p0}, Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;->l()Ljava/util/List;

    .line 11
    .line 12
    .line 13
    move-result-object p0

    .line 14
    if-eqz p0, :cond_2

    .line 15
    .line 16
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 21
    .line 22
    .line 23
    move-result v1

    .line 24
    if-eqz v1, :cond_2

    .line 25
    .line 26
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 27
    .line 28
    .line 29
    move-result-object v1

    .line 30
    check-cast v1, Lzin;

    .line 31
    .line 32
    iget-object v2, v1, Lzin;->k:Laaxu;

    .line 33
    .line 34
    invoke-interface {v2}, Laaxu;->size()I

    .line 35
    .line 36
    .line 37
    move-result v2

    .line 38
    if-lez v2, :cond_0

    .line 39
    .line 40
    iget-object v1, v1, Lzin;->k:Laaxu;

    .line 41
    .line 42
    invoke-interface {v1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 43
    .line 44
    .line 45
    move-result-object v1

    .line 46
    :goto_1
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 47
    .line 48
    .line 49
    move-result v2

    .line 50
    if-eqz v2, :cond_1

    .line 51
    .line 52
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 53
    .line 54
    .line 55
    move-result-object v2

    .line 56
    check-cast v2, Ljava/lang/String;

    .line 57
    .line 58
    const-string v3, ""

    .line 59
    .line 60
    invoke-static {v0, v2, v3}, Lkkj;->f(Ljava/util/Set;Ljava/lang/String;Ljava/lang/String;)V

    .line 61
    .line 62
    .line 63
    goto :goto_1

    .line 64
    :cond_0
    iget-object v2, v1, Lzin;->i:Ljava/lang/String;

    .line 65
    .line 66
    iget-object v1, v1, Lzin;->j:Ljava/lang/String;

    .line 67
    .line 68
    invoke-static {v0, v2, v1}, Lkkj;->f(Ljava/util/Set;Ljava/lang/String;Ljava/lang/String;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 69
    .line 70
    .line 71
    :cond_1
    goto :goto_0

    .line 72
    :cond_2
    invoke-static {v0}, Lxaf;->n(Ljava/util/Collection;)Lxaf;

    .line 73
    .line 74
    .line 75
    move-result-object p0

    .line 76
    goto :goto_2

    .line 77
    :catchall_0
    move-exception v0

    .line 78
    move-object p0, v0

    .line 79
    move-object v6, p0

    .line 80
    sget-object p0, Lkkj;->a:Lxhg;

    .line 81
    .line 82
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 83
    .line 84
    .line 85
    move-result-object v0

    .line 86
    const/16 v4, 0x2ef

    .line 87
    .line 88
    const-string v5, "UserDictionaryTypoLcResultHandler.java"

    .line 89
    .line 90
    const-string v1, "[UserDictionaryTypoLc] Failed to resolve active decoder locales."

    .line 91
    .line 92
    const-string v2, "com/google/android/apps/inputmethod/libs/trainingcache/resulthandler/UserDictionaryTypoLcResultHandler"

    .line 93
    .line 94
    const-string v3, "getActiveDecoderLocales"

    .line 95
    .line 96
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 97
    .line 98
    .line 99
    sget-object p0, Lxej;->a:Lxej;

    .line 100
    .line 101
    :goto_2
    return-object p0
.end method

.method public static e(Lnrb;Ljava/util/function/Function;Ljava/util/List;ILjava/util/Set;Ljava/util/Set;Ljava/util/concurrent/Executor;)Lycb;
    .locals 16

    .line 1
    move-object/from16 v7, p0

    .line 2
    .line 3
    move/from16 v2, p3

    .line 4
    .line 5
    move-object/from16 v9, p6

    .line 6
    .line 7
    invoke-interface/range {p2 .. p2}, Ljava/util/List;->size()I

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    if-lt v2, v0, :cond_0

    .line 12
    .line 13
    new-instance v0, Lkkg;

    .line 14
    .line 15
    invoke-static/range {p4 .. p4}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 16
    .line 17
    .line 18
    move-result-object v1

    .line 19
    invoke-static/range {p5 .. p5}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 20
    .line 21
    .line 22
    move-result-object v2

    .line 23
    invoke-direct {v0, v1, v2}, Lkkg;-><init>(Lwyx;Lwyx;)V

    .line 24
    .line 25
    .line 26
    invoke-static {v0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 27
    .line 28
    .line 29
    move-result-object v0

    .line 30
    goto :goto_2

    .line 31
    :cond_0
    invoke-interface/range {p2 .. p3}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 32
    .line 33
    .line 34
    move-result-object v0

    .line 35
    move-object v6, v0

    .line 36
    check-cast v6, Ljava/util/List;

    .line 37
    .line 38
    const/16 v0, 0xa

    .line 39
    .line 40
    invoke-static {v0}, Lwrg;->d(C)Lwrg;

    .line 41
    .line 42
    .line 43
    move-result-object v0

    .line 44
    invoke-virtual {v0, v6}, Lwrg;->b(Ljava/lang/Iterable;)Ljava/lang/String;

    .line 45
    .line 46
    .line 47
    move-result-object v0

    .line 48
    const-string v1, "You are an expert spelling and typo auditor for a mobile keyboard.\nAnalyze the following list of candidate words typed by a user.\nIdentify any words that are typos, spelling mistakes, accidental letter transpositions, or accidental repeated letters of common standard words (for example: \"teh\", \"thiis\", \"freind\", \"recieve\", \"definately\", \"wierd\", \"seperate\").\nFlag obvious typos even if their first letter is capitalized due to sentence-start auto-capitalization (for example: \"Freind\", \"Teh\", \"Thiis\", \"Definately\").\nDo NOT flag slang, abbreviations, brand names, foreign words, technical terms, proper nouns, or valid common words (for example: \"y\'all\", \"idk\", \"brb\", \"Instagram\", \"Uber\", \"Pei\", \"k8s\", \"kubernetes\", \"Please\", \"call\", \"tomorrow\") as typos.\n\nOutput strictly the list of typo words, one per line, with no explanations or arrows.\nDo NOT output corrections, bullet points, numbering, or any introductory or concluding text.\n\nIf no typos are found, output: NONE.\n\nExample 1:\nInput:\n<words>\nFreind\nteh\nmeeting\nthiis\ndefinately\ntomorrow\n</words>\nOutput:\nFreind\nteh\nthiis\ndefinately\n\nExample 2:\nInput:\n<words>\nPlease\ncall\nBilly\ntomorrow\nidk\n</words>\nOutput:\nNONE\n\nInput:\n<words>\n{word_list}\n</words>\nOutput:\n"

    .line 49
    .line 50
    const-string v3, "{word_list}"

    .line 51
    .line 52
    invoke-virtual {v1, v3, v0}, Ljava/lang/String;->replace(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Ljava/lang/String;

    .line 53
    .line 54
    .line 55
    move-result-object v11

    .line 56
    new-instance v5, Ljava/util/ArrayList;

    .line 57
    .line 58
    invoke-interface {v6}, Ljava/util/List;->size()I

    .line 59
    .line 60
    .line 61
    move-result v0

    .line 62
    invoke-direct {v5, v0}, Ljava/util/ArrayList;-><init>(I)V

    .line 63
    .line 64
    .line 65
    invoke-interface {v6}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 66
    .line 67
    .line 68
    move-result-object v0

    .line 69
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 70
    .line 71
    .line 72
    move-result v1

    .line 73
    if-eqz v1, :cond_1

    .line 74
    .line 75
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 76
    .line 77
    .line 78
    move-result-object v1

    .line 79
    check-cast v1, Ljava/lang/String;

    .line 80
    .line 81
    invoke-static {v1}, Laawg;->u(Ljava/lang/String;)Laawg;

    .line 82
    .line 83
    .line 84
    move-result-object v1

    .line 85
    invoke-interface {v5, v1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 86
    .line 87
    .line 88
    goto :goto_0

    .line 89
    :cond_1
    :try_start_0
    iget-object v0, v7, Lnrb;->b:Ljava/lang/Object;

    .line 90
    .line 91
    iget-object v1, v7, Lnrb;->a:Ljava/lang/Object;

    .line 92
    .line 93
    sget-object v14, Lskw;->e:Lskw;

    .line 94
    .line 95
    sget-object v15, Lkkj;->b:Lj$/time/Duration;

    .line 96
    .line 97
    move-object v12, v1

    .line 98
    check-cast v12, Lzpg;

    .line 99
    .line 100
    move-object v10, v0

    .line 101
    check-cast v10, Livl;

    .line 102
    .line 103
    const/4 v13, 0x0

    .line 104
    invoke-virtual/range {v10 .. v15}, Livl;->e(Ljava/lang/String;Lzpg;Ljava/io/File;Lskw;Lj$/time/Duration;)Lycb;

    .line 105
    .line 106
    .line 107
    move-result-object v0
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_0

    .line 108
    goto :goto_1

    .line 109
    :catch_0
    move-exception v0

    .line 110
    invoke-static {v0}, Lxku;->ah(Ljava/lang/Throwable;)Lycb;

    .line 111
    .line 112
    .line 113
    move-result-object v0

    .line 114
    :goto_1
    invoke-static {v0}, Lorm;->i(Lycb;)Lorm;

    .line 115
    .line 116
    .line 117
    move-result-object v0

    .line 118
    new-instance v1, Lkka;

    .line 119
    .line 120
    const/4 v3, 0x0

    .line 121
    invoke-direct {v1, v3}, Lkka;-><init>(I)V

    .line 122
    .line 123
    .line 124
    invoke-virtual {v0, v1, v9}, Lorm;->s(Lwqz;Ljava/util/concurrent/Executor;)Lorm;

    .line 125
    .line 126
    .line 127
    move-result-object v0

    .line 128
    new-instance v1, Lkkb;

    .line 129
    .line 130
    move-object/from16 v8, p1

    .line 131
    .line 132
    invoke-direct {v1, v8, v2}, Lkkb;-><init>(Ljava/util/function/Function;I)V

    .line 133
    .line 134
    .line 135
    const-class v3, Ljava/lang/Throwable;

    .line 136
    .line 137
    invoke-virtual {v0, v3, v1, v9}, Lorm;->c(Ljava/lang/Class;Lwqz;Ljava/util/concurrent/Executor;)Lorm;

    .line 138
    .line 139
    .line 140
    move-result-object v10

    .line 141
    new-instance v0, Lkkc;

    .line 142
    .line 143
    move-object/from16 v1, p2

    .line 144
    .line 145
    move-object/from16 v3, p4

    .line 146
    .line 147
    move-object/from16 v4, p5

    .line 148
    .line 149
    invoke-direct/range {v0 .. v9}, Lkkc;-><init>(Ljava/util/List;ILjava/util/Set;Ljava/util/Set;Ljava/util/List;Ljava/util/List;Lnrb;Ljava/util/function/Function;Ljava/util/concurrent/Executor;)V

    .line 150
    .line 151
    .line 152
    invoke-virtual {v10, v0, v9}, Lorm;->t(Lyah;Ljava/util/concurrent/Executor;)Lorm;

    .line 153
    .line 154
    .line 155
    move-result-object v0

    .line 156
    :goto_2
    return-object v0
.end method

.method private static f(Ljava/util/Set;Ljava/lang/String;Ljava/lang/String;)V
    .locals 1

    .line 1
    invoke-static {p1}, Lwcs;->bG(Ljava/lang/String;)Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-nez v0, :cond_1

    .line 6
    .line 7
    invoke-static {p2}, Lwcs;->bG(Ljava/lang/String;)Z

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    if-nez v0, :cond_0

    .line 12
    .line 13
    const/16 v0, 0x2d

    .line 14
    .line 15
    invoke-static {p2, v0, p1}, La;->ct(Ljava/lang/String;BLjava/lang/String;)Ljava/lang/String;

    .line 16
    .line 17
    .line 18
    move-result-object p1

    .line 19
    :cond_0
    invoke-static {p1}, Ljava/util/Locale;->forLanguageTag(Ljava/lang/String;)Ljava/util/Locale;

    .line 20
    .line 21
    .line 22
    move-result-object p1

    .line 23
    invoke-virtual {p1}, Ljava/util/Locale;->getLanguage()Ljava/lang/String;

    .line 24
    .line 25
    .line 26
    move-result-object p2

    .line 27
    invoke-virtual {p2}, Ljava/lang/String;->isEmpty()Z

    .line 28
    .line 29
    .line 30
    move-result p2

    .line 31
    if-nez p2, :cond_1

    .line 32
    .line 33
    invoke-interface {p0, p1}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 34
    .line 35
    .line 36
    :cond_1
    return-void
.end method


# virtual methods
.method public final b(Llue;Lzlz;Z)Lycb;
    .locals 0

    .line 1
    new-instance p2, Lkkd;

    .line 2
    .line 3
    invoke-direct {p2, p0, p3, p1}, Lkkd;-><init>(Lkkj;ZLlue;)V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Lkkj;->d:Ljava/util/concurrent/Executor;

    .line 7
    .line 8
    invoke-static {p2, p0}, Lorm;->o(Lyag;Ljava/util/concurrent/Executor;)Lorm;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    return-object p0
.end method
