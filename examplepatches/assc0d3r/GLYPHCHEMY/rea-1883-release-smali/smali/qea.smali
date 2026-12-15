.class public final Lqea;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lqep;
.implements Ltuw;
.implements Lqem;


# instance fields
.field public a:Lqdz;

.field public b:Lwyx;

.field public c:[I

.field public d:Z

.field public e:Z

.field public f:I

.field public g:Z

.field public h:Z

.field public i:Z

.field public j:I

.field public k:I

.field public l:Ljava/lang/String;

.field public m:Lwsg;

.field public n:Z

.field public o:Lqej;

.field private p:Lwyx;


# direct methods
.method public constructor <init>()V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    sget-object v0, Lxed;->a:Lwyx;

    .line 5
    .line 6
    const-string v1, "of(...)"

    .line 7
    .line 8
    invoke-static {v0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    iput-object v0, p0, Lqea;->b:Lwyx;

    .line 12
    .line 13
    invoke-static {v0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 14
    .line 15
    .line 16
    iput-object v0, p0, Lqea;->p:Lwyx;

    .line 17
    .line 18
    sget-object v0, Lnih;->b:[I

    .line 19
    .line 20
    iput-object v0, p0, Lqea;->c:[I

    .line 21
    .line 22
    const/4 v0, 0x1

    .line 23
    iput-boolean v0, p0, Lqea;->h:Z

    .line 24
    .line 25
    iput-boolean v0, p0, Lqea;->i:Z

    .line 26
    .line 27
    const/4 v0, -0x1

    .line 28
    iput v0, p0, Lqea;->k:I

    .line 29
    .line 30
    return-void
.end method

.method private static final A([Ljava/lang/Object;I)Ljava/lang/Object;
    .locals 1

    .line 1
    if-eqz p0, :cond_1

    .line 2
    .line 3
    array-length v0, p0

    .line 4
    if-eqz v0, :cond_1

    .line 5
    .line 6
    if-lt p1, v0, :cond_0

    .line 7
    .line 8
    const/4 p1, 0x0

    .line 9
    :cond_0
    aget-object p0, p0, p1

    .line 10
    .line 11
    goto :goto_0

    .line 12
    :cond_1
    const/4 p0, 0x0

    .line 13
    :goto_0
    return-object p0
.end method

.method private final x(Lqey;)Z
    .locals 4

    .line 1
    iget-object p0, p0, Lqea;->b:Lwyx;

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    invoke-virtual {p0, v0}, Lwyx;->E(I)Lxfp;

    .line 5
    .line 6
    .line 7
    move-result-object p0

    .line 8
    const-string v1, "iterator(...)"

    .line 9
    .line 10
    invoke-static {p0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 11
    .line 12
    .line 13
    :goto_0
    invoke-virtual {p0}, Lxfo;->hasNext()Z

    .line 14
    .line 15
    .line 16
    move-result v1

    .line 17
    if-eqz v1, :cond_1

    .line 18
    .line 19
    invoke-virtual {p0}, Lxfo;->next()Ljava/lang/Object;

    .line 20
    .line 21
    .line 22
    move-result-object v1

    .line 23
    const-string v2, "next(...)"

    .line 24
    .line 25
    invoke-static {v1, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 26
    .line 27
    .line 28
    check-cast v1, Lqey;

    .line 29
    .line 30
    iget v2, v1, Lqey;->c:I

    .line 31
    .line 32
    iget v3, p1, Lqey;->c:I

    .line 33
    .line 34
    if-ne v2, v3, :cond_0

    .line 35
    .line 36
    iget-object v2, v1, Lqey;->d:Lqex;

    .line 37
    .line 38
    iget-object v3, p1, Lqey;->d:Lqex;

    .line 39
    .line 40
    if-ne v2, v3, :cond_0

    .line 41
    .line 42
    iget-object v1, v1, Lqey;->e:Ljava/lang/Object;

    .line 43
    .line 44
    iget-object v2, p1, Lqey;->e:Ljava/lang/Object;

    .line 45
    .line 46
    invoke-static {v1, v2}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 47
    .line 48
    .line 49
    move-result v1

    .line 50
    if-eqz v1, :cond_0

    .line 51
    .line 52
    const/4 v0, 0x1

    .line 53
    goto :goto_1

    .line 54
    :cond_0
    goto :goto_0

    .line 55
    :cond_1
    :goto_1
    return v0
.end method

.method private static final y([II)I
    .locals 2

    .line 1
    const/4 v0, 0x0

    .line 2
    if-eqz p0, :cond_1

    .line 3
    .line 4
    array-length v1, p0

    .line 5
    if-eqz v1, :cond_1

    .line 6
    .line 7
    if-lt p1, v1, :cond_0

    .line 8
    .line 9
    move p1, v0

    .line 10
    :cond_0
    aget v0, p0, p1

    .line 11
    .line 12
    :cond_1
    return v0
.end method

.method private static final z(Ljava/util/List;I)Ljava/lang/String;
    .locals 1

    .line 1
    invoke-interface {p0}, Ljava/util/List;->size()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-ge p1, v0, :cond_0

    .line 6
    .line 7
    invoke-interface {p0, p1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    check-cast p0, Ljava/lang/String;

    .line 12
    .line 13
    goto :goto_0

    .line 14
    :cond_0
    const-string p0, ""

    .line 15
    .line 16
    :goto_0
    return-object p0
.end method


# virtual methods
.method public final a(Ltux;)V
    .locals 1

    .line 1
    invoke-static {p1, p0}, Lqen;->a(Ltux;Lqem;)Z

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    if-eqz p0, :cond_0

    .line 6
    .line 7
    return-void

    .line 8
    :cond_0
    invoke-virtual {p1}, Ltux;->c()Ljava/lang/String;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    const-string v0, "Unexpected xml node:"

    .line 17
    .line 18
    invoke-virtual {v0, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    const/4 v0, 0x0

    .line 23
    new-array v0, v0, [Ljava/lang/Object;

    .line 24
    .line 25
    invoke-virtual {p1, p0, v0}, Ltux;->f(Ljava/lang/String;[Ljava/lang/Object;)Lorg/xmlpull/v1/XmlPullParserException;

    .line 26
    .line 27
    .line 28
    move-result-object p0

    .line 29
    throw p0
.end method

.method public final b()Lcom/google/android/libraries/inputmethod/metadata/ActionDef;
    .locals 36

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget-object v1, v0, Lqea;->a:Lqdz;

    .line 4
    .line 5
    if-eqz v1, :cond_18

    .line 6
    .line 7
    iget-object v1, v0, Lqea;->b:Lwyx;

    .line 8
    .line 9
    invoke-interface {v1}, Ljava/util/Collection;->isEmpty()Z

    .line 10
    .line 11
    .line 12
    move-result v1

    .line 13
    if-nez v1, :cond_18

    .line 14
    .line 15
    iget-object v1, v0, Lqea;->b:Lwyx;

    .line 16
    .line 17
    invoke-virtual {v1}, Lwyx;->size()I

    .line 18
    .line 19
    .line 20
    move-result v1

    .line 21
    const/4 v3, 0x0

    .line 22
    move v4, v3

    .line 23
    :goto_0
    const-string v5, "get(...)"

    .line 24
    .line 25
    if-ge v4, v1, :cond_1

    .line 26
    .line 27
    iget-object v6, v0, Lqea;->b:Lwyx;

    .line 28
    .line 29
    invoke-virtual {v6, v4}, Lwyx;->get(I)Ljava/lang/Object;

    .line 30
    .line 31
    .line 32
    move-result-object v6

    .line 33
    invoke-static {v6, v5}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 34
    .line 35
    .line 36
    check-cast v6, Lqey;

    .line 37
    .line 38
    sget-object v5, Lqfa;->a:Lqez;

    .line 39
    .line 40
    iget v5, v6, Lqey;->c:I

    .line 41
    .line 42
    invoke-static {v5}, Lqez;->e(I)Z

    .line 43
    .line 44
    .line 45
    move-result v5

    .line 46
    if-eqz v5, :cond_0

    .line 47
    .line 48
    iget-object v5, v6, Lqey;->e:Ljava/lang/Object;

    .line 49
    .line 50
    if-eqz v5, :cond_18

    .line 51
    .line 52
    :cond_0
    add-int/lit8 v4, v4, 0x1

    .line 53
    .line 54
    goto :goto_0

    .line 55
    :cond_1
    new-instance v6, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;

    .line 56
    .line 57
    iget-object v1, v0, Lqea;->a:Lqdz;

    .line 58
    .line 59
    if-nez v1, :cond_2

    .line 60
    .line 61
    sget-object v1, Lqdz;->a:Lqdz;

    .line 62
    .line 63
    :cond_2
    move-object v7, v1

    .line 64
    iget-object v8, v0, Lqea;->b:Lwyx;

    .line 65
    .line 66
    invoke-virtual {v0}, Lqea;->c()Lwyx;

    .line 67
    .line 68
    .line 69
    move-result-object v18

    .line 70
    invoke-virtual {v0}, Lqea;->j()[I

    .line 71
    .line 72
    .line 73
    move-result-object v19

    .line 74
    iget-boolean v9, v0, Lqea;->d:Z

    .line 75
    .line 76
    iget-boolean v10, v0, Lqea;->e:Z

    .line 77
    .line 78
    iget v11, v0, Lqea;->f:I

    .line 79
    .line 80
    iget-boolean v12, v0, Lqea;->g:Z

    .line 81
    .line 82
    iget-boolean v13, v0, Lqea;->h:Z

    .line 83
    .line 84
    iget-boolean v14, v0, Lqea;->i:Z

    .line 85
    .line 86
    iget v15, v0, Lqea;->j:I

    .line 87
    .line 88
    iget v1, v0, Lqea;->k:I

    .line 89
    .line 90
    iget-object v4, v0, Lqea;->l:Ljava/lang/String;

    .line 91
    .line 92
    iget-boolean v2, v0, Lqea;->n:Z

    .line 93
    .line 94
    move/from16 v16, v1

    .line 95
    .line 96
    move/from16 v20, v2

    .line 97
    .line 98
    move-object/from16 v17, v4

    .line 99
    .line 100
    invoke-direct/range {v6 .. v20}, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;-><init>(Lqdz;Lwyx;ZZIZZZIILjava/lang/String;Lwyx;[IZ)V

    .line 101
    .line 102
    .line 103
    iget-object v0, v0, Lqea;->o:Lqej;

    .line 104
    .line 105
    if-eqz v0, :cond_17

    .line 106
    .line 107
    iget-object v1, v0, Lqej;->d:Ljava/lang/Object;

    .line 108
    .line 109
    move-object v2, v1

    .line 110
    check-cast v2, Ljava/util/HashMap;

    .line 111
    .line 112
    invoke-virtual {v2, v6}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 113
    .line 114
    .line 115
    move-result-object v4

    .line 116
    instance-of v7, v4, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;

    .line 117
    .line 118
    if-eqz v7, :cond_3

    .line 119
    .line 120
    check-cast v4, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;

    .line 121
    .line 122
    goto :goto_1

    .line 123
    :cond_3
    const/4 v4, 0x0

    .line 124
    :goto_1
    if-nez v4, :cond_16

    .line 125
    .line 126
    iget-object v4, v6, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->d:Lwyx;

    .line 127
    .line 128
    const-string v7, "list"

    .line 129
    .line 130
    if-nez v4, :cond_4

    .line 131
    .line 132
    invoke-static {v7}, Lacyo;->i(Ljava/lang/String;)V

    .line 133
    .line 134
    .line 135
    :cond_4
    invoke-virtual {v4}, Lwyx;->isEmpty()Z

    .line 136
    .line 137
    .line 138
    move-result v8

    .line 139
    const-string v9, "expectedSize"

    .line 140
    .line 141
    const-string v10, "of(...)"

    .line 142
    .line 143
    if-eqz v8, :cond_5

    .line 144
    .line 145
    sget-object v8, Lxed;->a:Lwyx;

    .line 146
    .line 147
    invoke-static {v8, v10}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 148
    .line 149
    .line 150
    goto :goto_6

    .line 151
    :cond_5
    invoke-virtual {v2, v4}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 152
    .line 153
    .line 154
    move-result-object v8

    .line 155
    instance-of v11, v8, Lwyx;

    .line 156
    .line 157
    if-eqz v11, :cond_6

    .line 158
    .line 159
    check-cast v8, Lwyx;

    .line 160
    .line 161
    goto :goto_2

    .line 162
    :cond_6
    const/4 v8, 0x0

    .line 163
    :goto_2
    if-nez v8, :cond_b

    .line 164
    .line 165
    invoke-virtual {v4}, Lwyx;->size()I

    .line 166
    .line 167
    .line 168
    move-result v8

    .line 169
    move v11, v3

    .line 170
    :goto_3
    if-ge v11, v8, :cond_9

    .line 171
    .line 172
    invoke-virtual {v4, v11}, Lwyx;->get(I)Ljava/lang/Object;

    .line 173
    .line 174
    .line 175
    move-result-object v12

    .line 176
    invoke-static {v12, v5}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 177
    .line 178
    .line 179
    check-cast v12, Lqey;

    .line 180
    .line 181
    invoke-virtual {v0, v12}, Lqej;->a(Lqey;)Lqey;

    .line 182
    .line 183
    .line 184
    move-result-object v13

    .line 185
    if-eq v13, v12, :cond_8

    .line 186
    .line 187
    invoke-virtual {v4}, Lwyx;->size()I

    .line 188
    .line 189
    .line 190
    move-result v8

    .line 191
    invoke-static {v8, v9}, Lwcs;->aY(ILjava/lang/String;)V

    .line 192
    .line 193
    .line 194
    new-instance v11, Lwys;

    .line 195
    .line 196
    invoke-direct {v11, v8}, Lwym;-><init>(I)V

    .line 197
    .line 198
    .line 199
    invoke-virtual {v4}, Lwyx;->size()I

    .line 200
    .line 201
    .line 202
    move-result v8

    .line 203
    move v12, v3

    .line 204
    :goto_4
    if-ge v12, v8, :cond_7

    .line 205
    .line 206
    invoke-virtual {v4, v12}, Lwyx;->get(I)Ljava/lang/Object;

    .line 207
    .line 208
    .line 209
    move-result-object v13

    .line 210
    invoke-static {v13, v5}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 211
    .line 212
    .line 213
    check-cast v13, Lqey;

    .line 214
    .line 215
    invoke-virtual {v0, v13}, Lqej;->a(Lqey;)Lqey;

    .line 216
    .line 217
    .line 218
    move-result-object v13

    .line 219
    invoke-virtual {v11, v13}, Lwys;->h(Ljava/lang/Object;)V

    .line 220
    .line 221
    .line 222
    add-int/lit8 v12, v12, 0x1

    .line 223
    .line 224
    goto :goto_4

    .line 225
    :cond_7
    invoke-virtual {v11}, Lwys;->g()Lwyx;

    .line 226
    .line 227
    .line 228
    move-result-object v8

    .line 229
    goto :goto_5

    .line 230
    :cond_8
    add-int/lit8 v11, v11, 0x1

    .line 231
    .line 232
    goto :goto_3

    .line 233
    :cond_9
    move-object v8, v4

    .line 234
    :goto_5
    if-nez v8, :cond_a

    .line 235
    .line 236
    invoke-static {}, Lacyo;->g()V

    .line 237
    .line 238
    .line 239
    :cond_a
    invoke-interface {v1, v8, v8}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 240
    .line 241
    .line 242
    :cond_b
    :goto_6
    iget-object v11, v6, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->n:Lwyx;

    .line 243
    .line 244
    if-nez v11, :cond_c

    .line 245
    .line 246
    invoke-static {v7}, Lacyo;->i(Ljava/lang/String;)V

    .line 247
    .line 248
    .line 249
    :cond_c
    invoke-virtual {v11}, Lwyx;->isEmpty()Z

    .line 250
    .line 251
    .line 252
    move-result v7

    .line 253
    const-string v12, "intern(...)"

    .line 254
    .line 255
    if-eqz v7, :cond_d

    .line 256
    .line 257
    sget-object v2, Lxed;->a:Lwyx;

    .line 258
    .line 259
    invoke-static {v2, v10}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 260
    .line 261
    .line 262
    goto :goto_b

    .line 263
    :cond_d
    invoke-virtual {v2, v11}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 264
    .line 265
    .line 266
    move-result-object v2

    .line 267
    instance-of v7, v2, Lwyx;

    .line 268
    .line 269
    if-eqz v7, :cond_e

    .line 270
    .line 271
    check-cast v2, Lwyx;

    .line 272
    .line 273
    goto :goto_7

    .line 274
    :cond_e
    const/4 v2, 0x0

    .line 275
    :goto_7
    if-nez v2, :cond_13

    .line 276
    .line 277
    invoke-virtual {v11}, Lwyx;->size()I

    .line 278
    .line 279
    .line 280
    move-result v2

    .line 281
    move v7, v3

    .line 282
    :goto_8
    if-ge v7, v2, :cond_11

    .line 283
    .line 284
    invoke-virtual {v11, v7}, Lwyx;->get(I)Ljava/lang/Object;

    .line 285
    .line 286
    .line 287
    move-result-object v10

    .line 288
    invoke-static {v10, v5}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 289
    .line 290
    .line 291
    check-cast v10, Ljava/lang/String;

    .line 292
    .line 293
    invoke-virtual {v10}, Ljava/lang/String;->intern()Ljava/lang/String;

    .line 294
    .line 295
    .line 296
    move-result-object v13

    .line 297
    invoke-static {v13, v12}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 298
    .line 299
    .line 300
    if-eq v13, v10, :cond_10

    .line 301
    .line 302
    invoke-virtual {v11}, Lwyx;->size()I

    .line 303
    .line 304
    .line 305
    move-result v2

    .line 306
    invoke-static {v2, v9}, Lwcs;->aY(ILjava/lang/String;)V

    .line 307
    .line 308
    .line 309
    new-instance v7, Lwys;

    .line 310
    .line 311
    invoke-direct {v7, v2}, Lwym;-><init>(I)V

    .line 312
    .line 313
    .line 314
    invoke-virtual {v11}, Lwyx;->size()I

    .line 315
    .line 316
    .line 317
    move-result v2

    .line 318
    :goto_9
    if-ge v3, v2, :cond_f

    .line 319
    .line 320
    invoke-virtual {v11, v3}, Lwyx;->get(I)Ljava/lang/Object;

    .line 321
    .line 322
    .line 323
    move-result-object v9

    .line 324
    invoke-static {v9, v5}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 325
    .line 326
    .line 327
    check-cast v9, Ljava/lang/String;

    .line 328
    .line 329
    invoke-virtual {v9}, Ljava/lang/String;->intern()Ljava/lang/String;

    .line 330
    .line 331
    .line 332
    move-result-object v9

    .line 333
    invoke-static {v9, v12}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 334
    .line 335
    .line 336
    invoke-virtual {v7, v9}, Lwys;->h(Ljava/lang/Object;)V

    .line 337
    .line 338
    .line 339
    add-int/lit8 v3, v3, 0x1

    .line 340
    .line 341
    goto :goto_9

    .line 342
    :cond_f
    invoke-virtual {v7}, Lwys;->g()Lwyx;

    .line 343
    .line 344
    .line 345
    move-result-object v2

    .line 346
    goto :goto_a

    .line 347
    :cond_10
    add-int/lit8 v7, v7, 0x1

    .line 348
    .line 349
    goto :goto_8

    .line 350
    :cond_11
    move-object v2, v11

    .line 351
    :goto_a
    if-nez v2, :cond_12

    .line 352
    .line 353
    invoke-static {}, Lacyo;->g()V

    .line 354
    .line 355
    .line 356
    :cond_12
    invoke-interface {v1, v2, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 357
    .line 358
    .line 359
    :cond_13
    :goto_b
    iget-object v3, v6, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->o:[I

    .line 360
    .line 361
    invoke-virtual {v0, v3}, Lqej;->c([I)[I

    .line 362
    .line 363
    .line 364
    move-result-object v0

    .line 365
    iget-object v5, v6, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->m:Ljava/lang/String;

    .line 366
    .line 367
    if-eqz v5, :cond_14

    .line 368
    .line 369
    invoke-virtual {v5}, Ljava/lang/String;->intern()Ljava/lang/String;

    .line 370
    .line 371
    .line 372
    move-result-object v7

    .line 373
    invoke-static {v7, v12}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 374
    .line 375
    .line 376
    goto :goto_c

    .line 377
    :cond_14
    const/4 v7, 0x0

    .line 378
    :goto_c
    if-ne v8, v4, :cond_15

    .line 379
    .line 380
    if-ne v2, v11, :cond_15

    .line 381
    .line 382
    if-ne v0, v3, :cond_15

    .line 383
    .line 384
    if-ne v7, v5, :cond_15

    .line 385
    .line 386
    move-object v2, v6

    .line 387
    goto :goto_d

    .line 388
    :cond_15
    iget-object v3, v6, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->c:Lqdz;

    .line 389
    .line 390
    iget-boolean v4, v6, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->e:Z

    .line 391
    .line 392
    iget-boolean v5, v6, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->f:Z

    .line 393
    .line 394
    iget v9, v6, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->g:I

    .line 395
    .line 396
    iget-boolean v10, v6, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->h:Z

    .line 397
    .line 398
    iget-boolean v11, v6, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->i:Z

    .line 399
    .line 400
    iget-boolean v12, v6, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->j:Z

    .line 401
    .line 402
    iget v13, v6, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->k:I

    .line 403
    .line 404
    iget v14, v6, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->l:I

    .line 405
    .line 406
    iget-boolean v15, v6, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->p:Z

    .line 407
    .line 408
    new-instance v21, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;

    .line 409
    .line 410
    move-object/from16 v34, v0

    .line 411
    .line 412
    move-object/from16 v33, v2

    .line 413
    .line 414
    move-object/from16 v22, v3

    .line 415
    .line 416
    move/from16 v24, v4

    .line 417
    .line 418
    move/from16 v25, v5

    .line 419
    .line 420
    move-object/from16 v32, v7

    .line 421
    .line 422
    move-object/from16 v23, v8

    .line 423
    .line 424
    move/from16 v26, v9

    .line 425
    .line 426
    move/from16 v27, v10

    .line 427
    .line 428
    move/from16 v28, v11

    .line 429
    .line 430
    move/from16 v29, v12

    .line 431
    .line 432
    move/from16 v30, v13

    .line 433
    .line 434
    move/from16 v31, v14

    .line 435
    .line 436
    move/from16 v35, v15

    .line 437
    .line 438
    invoke-direct/range {v21 .. v35}, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;-><init>(Lqdz;Lwyx;ZZIZZZIILjava/lang/String;Lwyx;[IZ)V

    .line 439
    .line 440
    .line 441
    move-object/from16 v0, v21

    .line 442
    .line 443
    invoke-virtual {v6}, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->hashCode()I

    .line 444
    .line 445
    .line 446
    move-result v2

    .line 447
    iput v2, v0, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->q:I

    .line 448
    .line 449
    move-object v2, v0

    .line 450
    :goto_d
    invoke-interface {v1, v2, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 451
    .line 452
    .line 453
    goto :goto_e

    .line 454
    :cond_16
    move-object v2, v4

    .line 455
    goto :goto_e

    .line 456
    :cond_17
    move-object v2, v6

    .line 457
    goto :goto_e

    .line 458
    :cond_18
    const/4 v2, 0x0

    .line 459
    :goto_e
    return-object v2
.end method

.method public final c()Lwyx;
    .locals 6

    .line 1
    iget-object v0, p0, Lqea;->b:Lwyx;

    .line 2
    .line 3
    invoke-virtual {v0}, Lwyx;->size()I

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    iget-object v1, p0, Lqea;->p:Lwyx;

    .line 8
    .line 9
    invoke-virtual {v1}, Lwyx;->size()I

    .line 10
    .line 11
    .line 12
    move-result v1

    .line 13
    invoke-static {v0, v1}, Ljava/lang/Math;->min(II)I

    .line 14
    .line 15
    .line 16
    move-result v1

    .line 17
    const/4 v2, 0x0

    .line 18
    move v3, v2

    .line 19
    :goto_0
    if-ge v3, v1, :cond_5

    .line 20
    .line 21
    iget-object v4, p0, Lqea;->p:Lwyx;

    .line 22
    .line 23
    invoke-virtual {v4, v3}, Lwyx;->get(I)Ljava/lang/Object;

    .line 24
    .line 25
    .line 26
    move-result-object v4

    .line 27
    const-string v5, "get(...)"

    .line 28
    .line 29
    invoke-static {v4, v5}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 30
    .line 31
    .line 32
    check-cast v4, Ljava/lang/CharSequence;

    .line 33
    .line 34
    invoke-interface {v4}, Ljava/lang/CharSequence;->length()I

    .line 35
    .line 36
    .line 37
    move-result v4

    .line 38
    if-lez v4, :cond_4

    .line 39
    .line 40
    iget-object v1, p0, Lqea;->p:Lwyx;

    .line 41
    .line 42
    invoke-virtual {v1}, Lwyx;->size()I

    .line 43
    .line 44
    .line 45
    move-result v1

    .line 46
    if-eq v1, v0, :cond_3

    .line 47
    .line 48
    const-string v1, "expectedSize"

    .line 49
    .line 50
    invoke-static {v0, v1}, Lwcs;->aY(ILjava/lang/String;)V

    .line 51
    .line 52
    .line 53
    new-instance v1, Lwys;

    .line 54
    .line 55
    invoke-direct {v1, v0}, Lwym;-><init>(I)V

    .line 56
    .line 57
    .line 58
    iget-object v3, p0, Lqea;->p:Lwyx;

    .line 59
    .line 60
    invoke-virtual {v3}, Lwyx;->size()I

    .line 61
    .line 62
    .line 63
    move-result v3

    .line 64
    const/4 v4, 0x1

    .line 65
    if-ne v3, v4, :cond_0

    .line 66
    .line 67
    move v3, v2

    .line 68
    :goto_1
    if-ge v3, v0, :cond_2

    .line 69
    .line 70
    iget-object v4, p0, Lqea;->p:Lwyx;

    .line 71
    .line 72
    invoke-virtual {v4, v2}, Lwyx;->get(I)Ljava/lang/Object;

    .line 73
    .line 74
    .line 75
    move-result-object v4

    .line 76
    invoke-virtual {v1, v4}, Lwys;->h(Ljava/lang/Object;)V

    .line 77
    .line 78
    .line 79
    add-int/lit8 v3, v3, 0x1

    .line 80
    .line 81
    goto :goto_1

    .line 82
    :cond_0
    :goto_2
    if-ge v2, v0, :cond_2

    .line 83
    .line 84
    iget-object v3, p0, Lqea;->p:Lwyx;

    .line 85
    .line 86
    invoke-virtual {v3}, Lwyx;->size()I

    .line 87
    .line 88
    .line 89
    move-result v3

    .line 90
    if-ge v2, v3, :cond_1

    .line 91
    .line 92
    iget-object v3, p0, Lqea;->p:Lwyx;

    .line 93
    .line 94
    invoke-virtual {v3, v2}, Lwyx;->get(I)Ljava/lang/Object;

    .line 95
    .line 96
    .line 97
    move-result-object v3

    .line 98
    invoke-virtual {v1, v3}, Lwys;->h(Ljava/lang/Object;)V

    .line 99
    .line 100
    .line 101
    goto :goto_3

    .line 102
    :cond_1
    const-string v3, ""

    .line 103
    .line 104
    invoke-virtual {v1, v3}, Lwys;->h(Ljava/lang/Object;)V

    .line 105
    .line 106
    .line 107
    :goto_3
    add-int/lit8 v2, v2, 0x1

    .line 108
    .line 109
    goto :goto_2

    .line 110
    :cond_2
    invoke-virtual {v1}, Lwys;->g()Lwyx;

    .line 111
    .line 112
    .line 113
    move-result-object p0

    .line 114
    const-string v0, "build(...)"

    .line 115
    .line 116
    invoke-static {p0, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 117
    .line 118
    .line 119
    goto :goto_4

    .line 120
    :cond_3
    iget-object p0, p0, Lqea;->p:Lwyx;

    .line 121
    .line 122
    goto :goto_4

    .line 123
    :cond_4
    add-int/lit8 v3, v3, 0x1

    .line 124
    .line 125
    goto :goto_0

    .line 126
    :cond_5
    sget-object p0, Lxed;->a:Lwyx;

    .line 127
    .line 128
    const-string v0, "of(...)"

    .line 129
    .line 130
    invoke-static {p0, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 131
    .line 132
    .line 133
    :goto_4
    return-object p0
.end method

.method public final bridge synthetic d()Ljava/lang/Object;
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public final e(Ltux;)V
    .locals 9

    .line 1
    invoke-virtual {p1}, Ltux;->a()Landroid/util/AttributeSet;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    const-string v1, "getAttributeSet(...)"

    .line 6
    .line 7
    invoke-static {v0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 8
    .line 9
    .line 10
    invoke-interface {v0}, Landroid/util/AttributeSet;->getAttributeCount()I

    .line 11
    .line 12
    .line 13
    move-result v1

    .line 14
    const/4 v2, 0x0

    .line 15
    const/4 v3, 0x0

    .line 16
    move v6, v2

    .line 17
    move-object v4, v3

    .line 18
    move-object v5, v4

    .line 19
    :goto_0
    if-ge v6, v1, :cond_2

    .line 20
    .line 21
    invoke-interface {v0, v6}, Landroid/util/AttributeSet;->getAttributeName(I)Ljava/lang/String;

    .line 22
    .line 23
    .line 24
    move-result-object v7

    .line 25
    if-eqz v7, :cond_1

    .line 26
    .line 27
    invoke-virtual {v7}, Ljava/lang/String;->hashCode()I

    .line 28
    .line 29
    .line 30
    move-result v8

    .line 31
    sparse-switch v8, :sswitch_data_0

    .line 32
    .line 33
    .line 34
    goto/16 :goto_2

    .line 35
    .line 36
    :sswitch_0
    const-string v8, "popup_layout"

    .line 37
    .line 38
    invoke-virtual {v7, v8}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 39
    .line 40
    .line 41
    move-result v8

    .line 42
    if-eqz v8, :cond_1

    .line 43
    .line 44
    invoke-interface {v0, v6, v2}, Landroid/util/AttributeSet;->getAttributeResourceValue(II)I

    .line 45
    .line 46
    .line 47
    move-result v7

    .line 48
    iput v7, p0, Lqea;->f:I

    .line 49
    .line 50
    goto/16 :goto_1

    .line 51
    .line 52
    :sswitch_1
    const-string v8, "merge_insertion_index"

    .line 53
    .line 54
    invoke-virtual {v7, v8}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 55
    .line 56
    .line 57
    move-result v8

    .line 58
    if-eqz v8, :cond_1

    .line 59
    .line 60
    iget v7, p0, Lqea;->k:I

    .line 61
    .line 62
    invoke-interface {v0, v6, v7}, Landroid/util/AttributeSet;->getAttributeIntValue(II)I

    .line 63
    .line 64
    .line 65
    move-result v7

    .line 66
    iput v7, p0, Lqea;->k:I

    .line 67
    .line 68
    goto/16 :goto_1

    .line 69
    .line 70
    :sswitch_2
    const-string v8, "repeatable"

    .line 71
    .line 72
    invoke-virtual {v7, v8}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 73
    .line 74
    .line 75
    move-result v8

    .line 76
    if-eqz v8, :cond_1

    .line 77
    .line 78
    invoke-interface {v0, v6, v2}, Landroid/util/AttributeSet;->getAttributeBooleanValue(IZ)Z

    .line 79
    .line 80
    .line 81
    move-result v7

    .line 82
    iput-boolean v7, p0, Lqea;->e:Z

    .line 83
    .line 84
    goto/16 :goto_1

    .line 85
    .line 86
    :sswitch_3
    const-string v8, "action_on_down"

    .line 87
    .line 88
    invoke-virtual {v7, v8}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 89
    .line 90
    .line 91
    move-result v8

    .line 92
    if-eqz v8, :cond_1

    .line 93
    .line 94
    iget-boolean v7, p0, Lqea;->d:Z

    .line 95
    .line 96
    invoke-interface {v0, v6, v7}, Landroid/util/AttributeSet;->getAttributeBooleanValue(IZ)Z

    .line 97
    .line 98
    .line 99
    move-result v7

    .line 100
    iput-boolean v7, p0, Lqea;->d:Z

    .line 101
    .line 102
    goto/16 :goto_1

    .line 103
    .line 104
    :sswitch_4
    const-string v8, "popup_label"

    .line 105
    .line 106
    invoke-virtual {v7, v8}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 107
    .line 108
    .line 109
    move-result v8

    .line 110
    if-eqz v8, :cond_1

    .line 111
    .line 112
    iget-object v7, p1, Ltux;->b:Landroid/content/Context;

    .line 113
    .line 114
    iget-object v8, p0, Lqea;->m:Lwsg;

    .line 115
    .line 116
    invoke-static {v7, v0, v6, v8}, Lslx;->s(Landroid/content/Context;Landroid/util/AttributeSet;ILwsg;)[Ljava/lang/String;

    .line 117
    .line 118
    .line 119
    move-result-object v7

    .line 120
    const-string v8, "getStringArrayAttribute(...)"

    .line 121
    .line 122
    invoke-static {v7, v8}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 123
    .line 124
    .line 125
    invoke-static {v7}, Lslx;->l([Ljava/lang/String;)V

    .line 126
    .line 127
    .line 128
    if-nez v7, :cond_0

    .line 129
    .line 130
    const-string v8, "<this>"

    .line 131
    .line 132
    invoke-static {v8}, Lacyo;->i(Ljava/lang/String;)V

    .line 133
    .line 134
    .line 135
    :cond_0
    invoke-static {v7}, Ljava/util/Arrays;->asList([Ljava/lang/Object;)Ljava/util/List;

    .line 136
    .line 137
    .line 138
    move-result-object v7

    .line 139
    const-string v8, "asList(...)"

    .line 140
    .line 141
    invoke-static {v7, v8}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 142
    .line 143
    .line 144
    invoke-virtual {p0, v7}, Lqea;->s(Ljava/util/List;)V

    .line 145
    .line 146
    .line 147
    goto/16 :goto_1

    .line 148
    .line 149
    :sswitch_5
    const-string v4, "intention"

    .line 150
    .line 151
    invoke-virtual {v7, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 152
    .line 153
    .line 154
    move-result v4

    .line 155
    if-eqz v4, :cond_1

    .line 156
    .line 157
    iget-object v4, p1, Ltux;->b:Landroid/content/Context;

    .line 158
    .line 159
    iget-object v7, p0, Lqea;->m:Lwsg;

    .line 160
    .line 161
    invoke-static {v4, v0, v6}, Lslx;->j(Landroid/content/Context;Landroid/util/AttributeSet;I)Ljava/lang/String;

    .line 162
    .line 163
    .line 164
    move-result-object v4

    .line 165
    const-class v8, Lqex;

    .line 166
    .line 167
    invoke-static {v4, v7, v8}, Lslx;->r(Ljava/lang/String;Lwsg;Ljava/lang/Class;)[Ljava/lang/Enum;

    .line 168
    .line 169
    .line 170
    move-result-object v4

    .line 171
    check-cast v4, [Lqex;

    .line 172
    .line 173
    goto/16 :goto_1

    .line 174
    .line 175
    :sswitch_6
    const-string v8, "suppress_long_click"

    .line 176
    .line 177
    invoke-virtual {v7, v8}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 178
    .line 179
    .line 180
    move-result v8

    .line 181
    if-eqz v8, :cond_1

    .line 182
    .line 183
    invoke-interface {v0, v6, v2}, Landroid/util/AttributeSet;->getAttributeBooleanValue(IZ)Z

    .line 184
    .line 185
    .line 186
    move-result v7

    .line 187
    iput-boolean v7, p0, Lqea;->n:Z

    .line 188
    .line 189
    goto/16 :goto_1

    .line 190
    .line 191
    :sswitch_7
    const-string v8, "type"

    .line 192
    .line 193
    invoke-virtual {v7, v8}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 194
    .line 195
    .line 196
    move-result v8

    .line 197
    if-eqz v8, :cond_1

    .line 198
    .line 199
    invoke-interface {v0, v6}, Landroid/util/AttributeSet;->getAttributeValue(I)Ljava/lang/String;

    .line 200
    .line 201
    .line 202
    move-result-object v7

    .line 203
    const-class v8, Lqdz;

    .line 204
    .line 205
    invoke-static {v7, v8}, Lskk;->a(Ljava/lang/String;Ljava/lang/Class;)Ljava/lang/Enum;

    .line 206
    .line 207
    .line 208
    move-result-object v7

    .line 209
    check-cast v7, Lqdz;

    .line 210
    .line 211
    iput-object v7, p0, Lqea;->a:Lqdz;

    .line 212
    .line 213
    goto/16 :goto_1

    .line 214
    .line 215
    :sswitch_8
    const-string v5, "data"

    .line 216
    .line 217
    invoke-virtual {v7, v5}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 218
    .line 219
    .line 220
    move-result v5

    .line 221
    if-eqz v5, :cond_1

    .line 222
    .line 223
    iget-object v5, p1, Ltux;->b:Landroid/content/Context;

    .line 224
    .line 225
    iget-object v7, p0, Lqea;->m:Lwsg;

    .line 226
    .line 227
    invoke-static {v5, v0, v6, v7}, Lslx;->s(Landroid/content/Context;Landroid/util/AttributeSet;ILwsg;)[Ljava/lang/String;

    .line 228
    .line 229
    .line 230
    move-result-object v5

    .line 231
    invoke-static {v5}, Lslx;->l([Ljava/lang/String;)V

    .line 232
    .line 233
    .line 234
    goto/16 :goto_1

    .line 235
    .line 236
    :sswitch_9
    const-string v3, "keycode"

    .line 237
    .line 238
    invoke-virtual {v7, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 239
    .line 240
    .line 241
    move-result v3

    .line 242
    if-eqz v3, :cond_1

    .line 243
    .line 244
    iget-object v3, p1, Ltux;->b:Landroid/content/Context;

    .line 245
    .line 246
    invoke-static {v3, v0, v6}, Lslx;->j(Landroid/content/Context;Landroid/util/AttributeSet;I)Ljava/lang/String;

    .line 247
    .line 248
    .line 249
    move-result-object v3

    .line 250
    sget-object v7, Lqfa;->a:Lqez;

    .line 251
    .line 252
    iget-object v7, p0, Lqea;->m:Lwsg;

    .line 253
    .line 254
    invoke-static {v3, v7}, Lqez;->i(Ljava/lang/String;Lwsg;)[I

    .line 255
    .line 256
    .line 257
    move-result-object v3

    .line 258
    goto :goto_1

    .line 259
    :sswitch_a
    const-string v8, "icon_background_level"

    .line 260
    .line 261
    invoke-virtual {v7, v8}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 262
    .line 263
    .line 264
    move-result v8

    .line 265
    if-eqz v8, :cond_1

    .line 266
    .line 267
    iget v7, p0, Lqea;->j:I

    .line 268
    .line 269
    invoke-interface {v0, v6, v7}, Landroid/util/AttributeSet;->getAttributeIntValue(II)I

    .line 270
    .line 271
    .line 272
    move-result v7

    .line 273
    iput v7, p0, Lqea;->j:I

    .line 274
    .line 275
    goto :goto_1

    .line 276
    :sswitch_b
    const-string v8, "always_show_popup"

    .line 277
    .line 278
    invoke-virtual {v7, v8}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 279
    .line 280
    .line 281
    move-result v8

    .line 282
    if-eqz v8, :cond_1

    .line 283
    .line 284
    iget-boolean v7, p0, Lqea;->g:Z

    .line 285
    .line 286
    invoke-interface {v0, v6, v7}, Landroid/util/AttributeSet;->getAttributeBooleanValue(IZ)Z

    .line 287
    .line 288
    .line 289
    move-result v7

    .line 290
    iput-boolean v7, p0, Lqea;->g:Z

    .line 291
    .line 292
    goto :goto_1

    .line 293
    :sswitch_c
    const-string v8, "play_media_effect_on_release"

    .line 294
    .line 295
    invoke-virtual {v7, v8}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 296
    .line 297
    .line 298
    move-result v8

    .line 299
    if-eqz v8, :cond_1

    .line 300
    .line 301
    iget-boolean v7, p0, Lqea;->i:Z

    .line 302
    .line 303
    invoke-interface {v0, v6, v7}, Landroid/util/AttributeSet;->getAttributeBooleanValue(IZ)Z

    .line 304
    .line 305
    .line 306
    move-result v7

    .line 307
    iput-boolean v7, p0, Lqea;->i:Z

    .line 308
    .line 309
    goto :goto_1

    .line 310
    :sswitch_d
    const-string v8, "play_media_effect"

    .line 311
    .line 312
    invoke-virtual {v7, v8}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 313
    .line 314
    .line 315
    move-result v8

    .line 316
    if-eqz v8, :cond_1

    .line 317
    .line 318
    iget-boolean v7, p0, Lqea;->h:Z

    .line 319
    .line 320
    invoke-interface {v0, v6, v7}, Landroid/util/AttributeSet;->getAttributeBooleanValue(IZ)Z

    .line 321
    .line 322
    .line 323
    move-result v7

    .line 324
    iput-boolean v7, p0, Lqea;->h:Z

    .line 325
    .line 326
    goto :goto_1

    .line 327
    :sswitch_e
    const-string v8, "content_description"

    .line 328
    .line 329
    invoke-virtual {v7, v8}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 330
    .line 331
    .line 332
    move-result v8

    .line 333
    if-eqz v8, :cond_1

    .line 334
    .line 335
    invoke-interface {v0, v6}, Landroid/util/AttributeSet;->getAttributeValue(I)Ljava/lang/String;

    .line 336
    .line 337
    .line 338
    move-result-object v7

    .line 339
    iput-object v7, p0, Lqea;->l:Ljava/lang/String;

    .line 340
    .line 341
    goto :goto_1

    .line 342
    :sswitch_f
    const-string v8, "popup_icon"

    .line 343
    .line 344
    invoke-virtual {v7, v8}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 345
    .line 346
    .line 347
    move-result v8

    .line 348
    if-eqz v8, :cond_1

    .line 349
    .line 350
    iget-object v7, p1, Ltux;->b:Landroid/content/Context;

    .line 351
    .line 352
    iget-object v8, p0, Lqea;->m:Lwsg;

    .line 353
    .line 354
    invoke-static {v7, v0, v6, v8}, Lslx;->p(Landroid/content/Context;Landroid/util/AttributeSet;ILwsg;)[I

    .line 355
    .line 356
    .line 357
    move-result-object v7

    .line 358
    const-string v8, "getResourceIdArrayAttribute(...)"

    .line 359
    .line 360
    invoke-static {v7, v8}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 361
    .line 362
    .line 363
    iput-object v7, p0, Lqea;->c:[I

    .line 364
    .line 365
    :goto_1
    add-int/lit8 v6, v6, 0x1

    .line 366
    .line 367
    goto/16 :goto_0

    .line 368
    .line 369
    :cond_1
    :goto_2
    new-array p0, v2, [Ljava/lang/Object;

    .line 370
    .line 371
    const-string v0, "Unexpected attribute: "

    .line 372
    .line 373
    invoke-static {v7}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 374
    .line 375
    .line 376
    move-result-object v1

    .line 377
    invoke-virtual {v0, v1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 378
    .line 379
    .line 380
    move-result-object v0

    .line 381
    invoke-virtual {p1, v0, p0}, Ltux;->f(Ljava/lang/String;[Ljava/lang/Object;)Lorg/xmlpull/v1/XmlPullParserException;

    .line 382
    .line 383
    .line 384
    move-result-object p0

    .line 385
    throw p0

    .line 386
    :cond_2
    iget-object v0, p0, Lqea;->b:Lwyx;

    .line 387
    .line 388
    invoke-virtual {v0}, Lwyx;->isEmpty()Z

    .line 389
    .line 390
    .line 391
    move-result v0

    .line 392
    if-eqz v0, :cond_3

    .line 393
    .line 394
    invoke-virtual {p0, v3, v4, v5}, Lqea;->p([I[Lqex;[Ljava/lang/Object;)V

    .line 395
    .line 396
    .line 397
    goto :goto_3

    .line 398
    :cond_3
    if-nez v3, :cond_4

    .line 399
    .line 400
    if-nez v5, :cond_4

    .line 401
    .line 402
    if-nez v4, :cond_4

    .line 403
    .line 404
    :goto_3
    return-void

    .line 405
    :cond_4
    new-array p0, v2, [Ljava/lang/Object;

    .line 406
    .line 407
    const-string v0, "Don\'t redefine keyCode, data, and intention."

    .line 408
    .line 409
    invoke-virtual {p1, v0, p0}, Ltux;->f(Ljava/lang/String;[Ljava/lang/Object;)Lorg/xmlpull/v1/XmlPullParserException;

    .line 410
    .line 411
    .line 412
    move-result-object p0

    .line 413
    throw p0

    .line 414
    nop

    .line 415
    :sswitch_data_0
    .sparse-switch
        -0x71eaefd4 -> :sswitch_f
        -0x5466d6ca -> :sswitch_e
        -0x4a05ee89 -> :sswitch_d
        -0x46fbee91 -> :sswitch_c
        -0x378a0ee6 -> :sswitch_b
        -0x35333fc7 -> :sswitch_a
        -0x3093fb34 -> :sswitch_9
        0x2eefaa -> :sswitch_8
        0x368f3a -> :sswitch_7
        0x1ae2fdcf -> :sswitch_6
        0x1dc38bec -> :sswitch_5
        0x34b621a1 -> :sswitch_4
        0x3ec331f9 -> :sswitch_3
        0x45237d75 -> :sswitch_2
        0x47c6c53b -> :sswitch_1
        0x6218ae1d -> :sswitch_0
    .end sparse-switch
.end method

.method public final f(Lcom/google/android/libraries/inputmethod/metadata/ActionDef;IZ)V
    .locals 16

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    iget-object v2, v0, Lqea;->b:Lwyx;

    .line 6
    .line 7
    invoke-virtual {v2}, Lwyx;->size()I

    .line 8
    .line 9
    .line 10
    move-result v3

    .line 11
    iget-object v4, v1, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->d:Lwyx;

    .line 12
    .line 13
    const/4 v5, 0x0

    .line 14
    invoke-virtual {v4, v5}, Lwyx;->E(I)Lxfp;

    .line 15
    .line 16
    .line 17
    move-result-object v6

    .line 18
    const-string v7, "iterator(...)"

    .line 19
    .line 20
    invoke-static {v6, v7}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 21
    .line 22
    .line 23
    :goto_0
    invoke-virtual {v6}, Lxfo;->hasNext()Z

    .line 24
    .line 25
    .line 26
    move-result v7

    .line 27
    if-eqz v7, :cond_2

    .line 28
    .line 29
    invoke-virtual {v6}, Lxfo;->next()Ljava/lang/Object;

    .line 30
    .line 31
    .line 32
    move-result-object v7

    .line 33
    const-string v8, "next(...)"

    .line 34
    .line 35
    invoke-static {v7, v8}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 36
    .line 37
    .line 38
    check-cast v7, Lqey;

    .line 39
    .line 40
    if-eqz p3, :cond_0

    .line 41
    .line 42
    invoke-direct {v0, v7}, Lqea;->x(Lqey;)Z

    .line 43
    .line 44
    .line 45
    move-result v7

    .line 46
    if-nez v7, :cond_1

    .line 47
    .line 48
    :cond_0
    add-int/lit8 v3, v3, 0x1

    .line 49
    .line 50
    :cond_1
    goto :goto_0

    .line 51
    :cond_2
    invoke-virtual {v2}, Lwyx;->size()I

    .line 52
    .line 53
    .line 54
    move-result v6

    .line 55
    if-eq v3, v6, :cond_12

    .line 56
    .line 57
    invoke-virtual {v0}, Lqea;->c()Lwyx;

    .line 58
    .line 59
    .line 60
    move-result-object v6

    .line 61
    invoke-virtual {v0}, Lqea;->j()[I

    .line 62
    .line 63
    .line 64
    move-result-object v7

    .line 65
    invoke-interface {v6}, Ljava/util/Collection;->isEmpty()Z

    .line 66
    .line 67
    .line 68
    move-result v8

    .line 69
    const/4 v9, 0x1

    .line 70
    if-eqz v8, :cond_3

    .line 71
    .line 72
    iget-object v8, v1, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->n:Lwyx;

    .line 73
    .line 74
    invoke-interface {v8}, Ljava/util/Collection;->isEmpty()Z

    .line 75
    .line 76
    .line 77
    move-result v8

    .line 78
    if-nez v8, :cond_4

    .line 79
    .line 80
    :cond_3
    move v8, v9

    .line 81
    goto :goto_1

    .line 82
    :cond_4
    move v8, v5

    .line 83
    :goto_1
    const-string v10, "expectedSize"

    .line 84
    .line 85
    invoke-static {v3, v10}, Lwcs;->aY(ILjava/lang/String;)V

    .line 86
    .line 87
    .line 88
    new-instance v11, Lwys;

    .line 89
    .line 90
    invoke-direct {v11, v3}, Lwym;-><init>(I)V

    .line 91
    .line 92
    .line 93
    if-eq v9, v8, :cond_5

    .line 94
    .line 95
    move v9, v5

    .line 96
    goto :goto_2

    .line 97
    :cond_5
    move v9, v3

    .line 98
    :goto_2
    invoke-static {v9, v10}, Lwcs;->aY(ILjava/lang/String;)V

    .line 99
    .line 100
    .line 101
    new-instance v10, Lwys;

    .line 102
    .line 103
    invoke-direct {v10, v9}, Lwym;-><init>(I)V

    .line 104
    .line 105
    .line 106
    new-array v3, v3, [I

    .line 107
    .line 108
    move/from16 v9, p2

    .line 109
    .line 110
    move v12, v5

    .line 111
    move v13, v12

    .line 112
    :goto_3
    if-ge v12, v9, :cond_8

    .line 113
    .line 114
    invoke-virtual {v2, v12}, Lwyx;->get(I)Ljava/lang/Object;

    .line 115
    .line 116
    .line 117
    move-result-object v14

    .line 118
    invoke-virtual {v11, v14}, Lwys;->h(Ljava/lang/Object;)V

    .line 119
    .line 120
    .line 121
    if-eqz v8, :cond_6

    .line 122
    .line 123
    invoke-static {v6, v12}, Lqea;->z(Ljava/util/List;I)Ljava/lang/String;

    .line 124
    .line 125
    .line 126
    move-result-object v14

    .line 127
    invoke-virtual {v10, v14}, Lwys;->h(Ljava/lang/Object;)V

    .line 128
    .line 129
    .line 130
    :cond_6
    add-int/lit8 v14, v13, 0x1

    .line 131
    .line 132
    array-length v15, v7

    .line 133
    if-ge v12, v15, :cond_7

    .line 134
    .line 135
    aget v15, v7, v12

    .line 136
    .line 137
    goto :goto_4

    .line 138
    :cond_7
    move v15, v5

    .line 139
    :goto_4
    aput v15, v3, v13

    .line 140
    .line 141
    add-int/lit8 v12, v12, 0x1

    .line 142
    .line 143
    move v13, v14

    .line 144
    goto :goto_3

    .line 145
    :cond_8
    invoke-virtual {v4}, Lwyx;->size()I

    .line 146
    .line 147
    .line 148
    move-result v12

    .line 149
    move v14, v5

    .line 150
    :goto_5
    if-ge v14, v12, :cond_d

    .line 151
    .line 152
    invoke-virtual {v4, v14}, Lwyx;->get(I)Ljava/lang/Object;

    .line 153
    .line 154
    .line 155
    move-result-object v15

    .line 156
    const-string v5, "get(...)"

    .line 157
    .line 158
    invoke-static {v15, v5}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 159
    .line 160
    .line 161
    check-cast v15, Lqey;

    .line 162
    .line 163
    if-eqz p3, :cond_9

    .line 164
    .line 165
    invoke-direct {v0, v15}, Lqea;->x(Lqey;)Z

    .line 166
    .line 167
    .line 168
    move-result v5

    .line 169
    if-nez v5, :cond_c

    .line 170
    .line 171
    :cond_9
    invoke-virtual {v11, v15}, Lwys;->h(Ljava/lang/Object;)V

    .line 172
    .line 173
    .line 174
    if-eqz v8, :cond_a

    .line 175
    .line 176
    iget-object v5, v1, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->n:Lwyx;

    .line 177
    .line 178
    invoke-static {v5, v14}, Lqea;->z(Ljava/util/List;I)Ljava/lang/String;

    .line 179
    .line 180
    .line 181
    move-result-object v5

    .line 182
    invoke-virtual {v10, v5}, Lwys;->h(Ljava/lang/Object;)V

    .line 183
    .line 184
    .line 185
    :cond_a
    add-int/lit8 v5, v13, 0x1

    .line 186
    .line 187
    iget-object v15, v1, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->o:[I

    .line 188
    .line 189
    array-length v1, v15

    .line 190
    if-ge v14, v1, :cond_b

    .line 191
    .line 192
    aget v1, v15, v14

    .line 193
    .line 194
    goto :goto_6

    .line 195
    :cond_b
    const/4 v1, 0x0

    .line 196
    :goto_6
    aput v1, v3, v13

    .line 197
    .line 198
    move v13, v5

    .line 199
    :cond_c
    add-int/lit8 v14, v14, 0x1

    .line 200
    .line 201
    move-object/from16 v1, p1

    .line 202
    .line 203
    goto :goto_5

    .line 204
    :cond_d
    invoke-virtual {v2}, Lwyx;->size()I

    .line 205
    .line 206
    .line 207
    move-result v1

    .line 208
    :goto_7
    if-ge v9, v1, :cond_10

    .line 209
    .line 210
    invoke-virtual {v2, v9}, Lwyx;->get(I)Ljava/lang/Object;

    .line 211
    .line 212
    .line 213
    move-result-object v4

    .line 214
    invoke-virtual {v11, v4}, Lwys;->h(Ljava/lang/Object;)V

    .line 215
    .line 216
    .line 217
    if-eqz v8, :cond_e

    .line 218
    .line 219
    invoke-static {v6, v9}, Lqea;->z(Ljava/util/List;I)Ljava/lang/String;

    .line 220
    .line 221
    .line 222
    move-result-object v4

    .line 223
    invoke-virtual {v10, v4}, Lwys;->h(Ljava/lang/Object;)V

    .line 224
    .line 225
    .line 226
    :cond_e
    add-int/lit8 v4, v13, 0x1

    .line 227
    .line 228
    array-length v5, v7

    .line 229
    if-ge v9, v5, :cond_f

    .line 230
    .line 231
    aget v5, v7, v9

    .line 232
    .line 233
    goto :goto_8

    .line 234
    :cond_f
    const/4 v5, 0x0

    .line 235
    :goto_8
    aput v5, v3, v13

    .line 236
    .line 237
    add-int/lit8 v9, v9, 0x1

    .line 238
    .line 239
    move v13, v4

    .line 240
    goto :goto_7

    .line 241
    :cond_10
    invoke-virtual {v11}, Lwys;->g()Lwyx;

    .line 242
    .line 243
    .line 244
    move-result-object v1

    .line 245
    const-string v2, "build(...)"

    .line 246
    .line 247
    invoke-static {v1, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 248
    .line 249
    .line 250
    iput-object v1, v0, Lqea;->b:Lwyx;

    .line 251
    .line 252
    if-eqz v8, :cond_11

    .line 253
    .line 254
    invoke-virtual {v10}, Lwys;->g()Lwyx;

    .line 255
    .line 256
    .line 257
    move-result-object v1

    .line 258
    goto :goto_9

    .line 259
    :cond_11
    sget-object v1, Lxed;->a:Lwyx;

    .line 260
    .line 261
    const-string v2, "of(...)"

    .line 262
    .line 263
    :goto_9
    invoke-static {v1, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 264
    .line 265
    .line 266
    iput-object v1, v0, Lqea;->p:Lwyx;

    .line 267
    .line 268
    iput-object v3, v0, Lqea;->c:[I

    .line 269
    .line 270
    :cond_12
    return-void
.end method

.method public final g(Lcom/google/android/libraries/inputmethod/metadata/ActionDef;)V
    .locals 3

    .line 1
    iget-boolean v0, p1, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->e:Z

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    iput-boolean v1, p0, Lqea;->d:Z

    .line 7
    .line 8
    :cond_0
    iget-boolean v0, p1, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->f:Z

    .line 9
    .line 10
    if-eqz v0, :cond_1

    .line 11
    .line 12
    iput-boolean v1, p0, Lqea;->e:Z

    .line 13
    .line 14
    :cond_1
    iget v0, p1, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->g:I

    .line 15
    .line 16
    if-eqz v0, :cond_2

    .line 17
    .line 18
    iput v0, p0, Lqea;->f:I

    .line 19
    .line 20
    :cond_2
    iget-boolean v0, p1, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->h:Z

    .line 21
    .line 22
    if-eqz v0, :cond_3

    .line 23
    .line 24
    iput-boolean v1, p0, Lqea;->g:Z

    .line 25
    .line 26
    :cond_3
    iget-boolean v0, p1, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->i:Z

    .line 27
    .line 28
    const/4 v2, 0x0

    .line 29
    if-eq v0, v1, :cond_4

    .line 30
    .line 31
    iput-boolean v2, p0, Lqea;->h:Z

    .line 32
    .line 33
    :cond_4
    iget-boolean v0, p1, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->j:Z

    .line 34
    .line 35
    if-eq v0, v1, :cond_5

    .line 36
    .line 37
    iput-boolean v2, p0, Lqea;->i:Z

    .line 38
    .line 39
    :cond_5
    iget v0, p1, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->k:I

    .line 40
    .line 41
    if-eqz v0, :cond_6

    .line 42
    .line 43
    iput v0, p0, Lqea;->j:I

    .line 44
    .line 45
    :cond_6
    iget-boolean p1, p1, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->p:Z

    .line 46
    .line 47
    if-eqz p1, :cond_7

    .line 48
    .line 49
    iput-boolean v1, p0, Lqea;->n:Z

    .line 50
    .line 51
    :cond_7
    return-void
.end method

.method public final h(Ltux;)V
    .locals 0

    .line 1
    invoke-virtual {p0, p1}, Lqea;->e(Ltux;)V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public final i(Lcom/google/android/libraries/inputmethod/metadata/ActionDef;)Z
    .locals 5

    .line 1
    iget-object v0, p0, Lqea;->a:Lqdz;

    .line 2
    .line 3
    iget-object p1, p1, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->c:Lqdz;

    .line 4
    .line 5
    if-eq v0, p1, :cond_0

    .line 6
    .line 7
    sget-object v0, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->a:Lxhg;

    .line 8
    .line 9
    sget-object v1, Lood;->a:Lood;

    .line 10
    .line 11
    invoke-virtual {v0, v1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    const/16 v1, 0x42e

    .line 16
    .line 17
    const-string v2, "ActionDef.kt"

    .line 18
    .line 19
    const-string v3, "com/google/android/libraries/inputmethod/metadata/ActionDef$Builder"

    .line 20
    .line 21
    const-string v4, "checkMergePreconditions"

    .line 22
    .line 23
    invoke-interface {v0, v3, v4, v1, v2}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 24
    .line 25
    .line 26
    move-result-object v0

    .line 27
    check-cast v0, Lxhd;

    .line 28
    .line 29
    iget-object p0, p0, Lqea;->a:Lqdz;

    .line 30
    .line 31
    const-string v1, "Cannot merge action %s with %s."

    .line 32
    .line 33
    invoke-interface {v0, v1, p0, p1}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 34
    .line 35
    .line 36
    const/4 p0, 0x0

    .line 37
    goto :goto_0

    .line 38
    :cond_0
    const/4 p0, 0x1

    .line 39
    :goto_0
    return p0
.end method

.method public final j()[I
    .locals 3

    .line 1
    iget-object v0, p0, Lqea;->b:Lwyx;

    .line 2
    .line 3
    invoke-virtual {v0}, Lwyx;->size()I

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    iget-object p0, p0, Lqea;->c:[I

    .line 8
    .line 9
    array-length v1, p0

    .line 10
    if-ne v1, v0, :cond_0

    .line 11
    .line 12
    return-object p0

    .line 13
    :cond_0
    const/4 v2, 0x1

    .line 14
    if-ne v1, v2, :cond_1

    .line 15
    .line 16
    new-array v1, v0, [I

    .line 17
    .line 18
    const/4 v2, 0x0

    .line 19
    aget p0, p0, v2

    .line 20
    .line 21
    invoke-static {v1, v2, v0, p0}, Ljava/util/Arrays;->fill([IIII)V

    .line 22
    .line 23
    .line 24
    return-object v1

    .line 25
    :cond_1
    if-nez v1, :cond_2

    .line 26
    .line 27
    if-ne v0, v2, :cond_2

    .line 28
    .line 29
    sget-object p0, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->b:[I

    .line 30
    .line 31
    return-object p0

    .line 32
    :cond_2
    invoke-static {p0, v0}, Ljava/util/Arrays;->copyOf([II)[I

    .line 33
    .line 34
    .line 35
    move-result-object p0

    .line 36
    const-string v0, "copyOf(...)"

    .line 37
    .line 38
    invoke-static {p0, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 39
    .line 40
    .line 41
    return-object p0
.end method

.method public final k(Lcom/google/android/libraries/inputmethod/metadata/ActionDef;)V
    .locals 0

    .line 1
    invoke-virtual {p0, p1}, Lqea;->l(Lcom/google/android/libraries/inputmethod/metadata/ActionDef;)V

    .line 2
    .line 3
    .line 4
    iget-object p1, p1, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->d:Lwyx;

    .line 5
    .line 6
    iput-object p1, p0, Lqea;->b:Lwyx;

    .line 7
    .line 8
    return-void
.end method

.method public final l(Lcom/google/android/libraries/inputmethod/metadata/ActionDef;)V
    .locals 1

    .line 1
    if-nez p1, :cond_0

    .line 2
    .line 3
    const-string v0, "actionDef"

    .line 4
    .line 5
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    iget-object v0, p1, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->c:Lqdz;

    .line 9
    .line 10
    iput-object v0, p0, Lqea;->a:Lqdz;

    .line 11
    .line 12
    iget-boolean v0, p1, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->e:Z

    .line 13
    .line 14
    iput-boolean v0, p0, Lqea;->d:Z

    .line 15
    .line 16
    iget-boolean v0, p1, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->f:Z

    .line 17
    .line 18
    iput-boolean v0, p0, Lqea;->e:Z

    .line 19
    .line 20
    iget v0, p1, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->g:I

    .line 21
    .line 22
    iput v0, p0, Lqea;->f:I

    .line 23
    .line 24
    iget-boolean v0, p1, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->h:Z

    .line 25
    .line 26
    iput-boolean v0, p0, Lqea;->g:Z

    .line 27
    .line 28
    iget-boolean v0, p1, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->i:Z

    .line 29
    .line 30
    iput-boolean v0, p0, Lqea;->h:Z

    .line 31
    .line 32
    iget-boolean v0, p1, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->j:Z

    .line 33
    .line 34
    iput-boolean v0, p0, Lqea;->i:Z

    .line 35
    .line 36
    iget v0, p1, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->k:I

    .line 37
    .line 38
    iput v0, p0, Lqea;->j:I

    .line 39
    .line 40
    iget v0, p1, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->l:I

    .line 41
    .line 42
    iput v0, p0, Lqea;->k:I

    .line 43
    .line 44
    iget-object v0, p1, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->m:Ljava/lang/String;

    .line 45
    .line 46
    iput-object v0, p0, Lqea;->l:Ljava/lang/String;

    .line 47
    .line 48
    iget-boolean v0, p1, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->p:Z

    .line 49
    .line 50
    iput-boolean v0, p0, Lqea;->n:Z

    .line 51
    .line 52
    iget-object v0, p1, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->n:Lwyx;

    .line 53
    .line 54
    iput-object v0, p0, Lqea;->p:Lwyx;

    .line 55
    .line 56
    iget-object p1, p1, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->o:[I

    .line 57
    .line 58
    iput-object p1, p0, Lqea;->c:[I

    .line 59
    .line 60
    return-void
.end method

.method public final m()V
    .locals 4

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-object v0, p0, Lqea;->a:Lqdz;

    .line 3
    .line 4
    sget-object v1, Lxed;->a:Lwyx;

    .line 5
    .line 6
    const-string v2, "of(...)"

    .line 7
    .line 8
    invoke-static {v1, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    iput-object v1, p0, Lqea;->b:Lwyx;

    .line 12
    .line 13
    sget-object v3, Lnih;->b:[I

    .line 14
    .line 15
    iput-object v3, p0, Lqea;->c:[I

    .line 16
    .line 17
    invoke-static {v1, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 18
    .line 19
    .line 20
    iput-object v1, p0, Lqea;->p:Lwyx;

    .line 21
    .line 22
    const/4 v1, 0x0

    .line 23
    iput-boolean v1, p0, Lqea;->d:Z

    .line 24
    .line 25
    iput-boolean v1, p0, Lqea;->e:Z

    .line 26
    .line 27
    iput-object v0, p0, Lqea;->m:Lwsg;

    .line 28
    .line 29
    iput v1, p0, Lqea;->f:I

    .line 30
    .line 31
    iput-boolean v1, p0, Lqea;->g:Z

    .line 32
    .line 33
    const/4 v2, 0x1

    .line 34
    iput-boolean v2, p0, Lqea;->h:Z

    .line 35
    .line 36
    iput-boolean v2, p0, Lqea;->i:Z

    .line 37
    .line 38
    iput v1, p0, Lqea;->j:I

    .line 39
    .line 40
    const/4 v2, -0x1

    .line 41
    iput v2, p0, Lqea;->k:I

    .line 42
    .line 43
    iput-object v0, p0, Lqea;->l:Ljava/lang/String;

    .line 44
    .line 45
    iput-boolean v1, p0, Lqea;->n:Z

    .line 46
    .line 47
    return-void
.end method

.method public final n(ILqex;Ljava/lang/Object;)V
    .locals 2

    .line 1
    new-instance v0, Lqey;

    .line 2
    .line 3
    const v1, 0x7fffffff

    .line 4
    .line 5
    .line 6
    invoke-direct {v0, p1, p2, p3, v1}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 7
    .line 8
    .line 9
    const/4 p1, 0x1

    .line 10
    new-array p2, p1, [Ljava/lang/Object;

    .line 11
    .line 12
    const/4 p3, 0x0

    .line 13
    aput-object v0, p2, p3

    .line 14
    .line 15
    invoke-static {p2, p1}, Lxku;->y([Ljava/lang/Object;I)V

    .line 16
    .line 17
    .line 18
    new-instance p3, Lxed;

    .line 19
    .line 20
    invoke-direct {p3, p2, p1}, Lxed;-><init>([Ljava/lang/Object;I)V

    .line 21
    .line 22
    .line 23
    iput-object p3, p0, Lqea;->b:Lwyx;

    .line 24
    .line 25
    return-void
.end method

.method public final o(Ljava/util/List;)V
    .locals 1

    .line 1
    const-string v0, "keyDatas"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-static {p1}, Lwcs;->aL(Ljava/util/Collection;)Lwyx;

    .line 7
    .line 8
    .line 9
    move-result-object p1

    .line 10
    iput-object p1, p0, Lqea;->b:Lwyx;

    .line 11
    .line 12
    return-void
.end method

.method public final p([I[Lqex;[Ljava/lang/Object;)V
    .locals 8

    .line 1
    const/4 v0, 0x0

    .line 2
    if-eqz p1, :cond_0

    .line 3
    .line 4
    array-length v1, p1

    .line 5
    goto :goto_0

    .line 6
    :cond_0
    move v1, v0

    .line 7
    :goto_0
    if-eqz p3, :cond_1

    .line 8
    .line 9
    array-length v2, p3

    .line 10
    goto :goto_1

    .line 11
    :cond_1
    move v2, v0

    .line 12
    :goto_1
    invoke-static {v1, v2}, Ljava/lang/Math;->max(II)I

    .line 13
    .line 14
    .line 15
    move-result v1

    .line 16
    if-nez v1, :cond_2

    .line 17
    .line 18
    sget-object p1, Lxed;->a:Lwyx;

    .line 19
    .line 20
    const-string p2, "of(...)"

    .line 21
    .line 22
    invoke-static {p1, p2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 23
    .line 24
    .line 25
    iput-object p1, p0, Lqea;->b:Lwyx;

    .line 26
    .line 27
    goto :goto_3

    .line 28
    :cond_2
    const v2, 0x7fffffff

    .line 29
    .line 30
    .line 31
    const/4 v3, 0x1

    .line 32
    if-eq v1, v3, :cond_4

    .line 33
    .line 34
    const-string v3, "expectedSize"

    .line 35
    .line 36
    invoke-static {v1, v3}, Lwcs;->aY(ILjava/lang/String;)V

    .line 37
    .line 38
    .line 39
    new-instance v3, Lwys;

    .line 40
    .line 41
    invoke-direct {v3, v1}, Lwym;-><init>(I)V

    .line 42
    .line 43
    .line 44
    :goto_2
    if-ge v0, v1, :cond_3

    .line 45
    .line 46
    new-instance v4, Lqey;

    .line 47
    .line 48
    invoke-static {p1, v0}, Lqea;->y([II)I

    .line 49
    .line 50
    .line 51
    move-result v5

    .line 52
    invoke-static {p2, v0}, Lqea;->A([Ljava/lang/Object;I)Ljava/lang/Object;

    .line 53
    .line 54
    .line 55
    move-result-object v6

    .line 56
    check-cast v6, Lqex;

    .line 57
    .line 58
    invoke-static {p3, v0}, Lqea;->A([Ljava/lang/Object;I)Ljava/lang/Object;

    .line 59
    .line 60
    .line 61
    move-result-object v7

    .line 62
    invoke-direct {v4, v5, v6, v7, v2}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 63
    .line 64
    .line 65
    invoke-virtual {v3, v4}, Lwys;->h(Ljava/lang/Object;)V

    .line 66
    .line 67
    .line 68
    add-int/lit8 v0, v0, 0x1

    .line 69
    .line 70
    goto :goto_2

    .line 71
    :cond_3
    invoke-virtual {v3}, Lwys;->g()Lwyx;

    .line 72
    .line 73
    .line 74
    move-result-object p1

    .line 75
    const-string p2, "build(...)"

    .line 76
    .line 77
    invoke-static {p1, p2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 78
    .line 79
    .line 80
    iput-object p1, p0, Lqea;->b:Lwyx;

    .line 81
    .line 82
    goto :goto_3

    .line 83
    :cond_4
    new-instance v1, Lqey;

    .line 84
    .line 85
    invoke-static {p1, v0}, Lqea;->y([II)I

    .line 86
    .line 87
    .line 88
    move-result p1

    .line 89
    invoke-static {p2, v0}, Lqea;->A([Ljava/lang/Object;I)Ljava/lang/Object;

    .line 90
    .line 91
    .line 92
    move-result-object p2

    .line 93
    check-cast p2, Lqex;

    .line 94
    .line 95
    invoke-static {p3, v0}, Lqea;->A([Ljava/lang/Object;I)Ljava/lang/Object;

    .line 96
    .line 97
    .line 98
    move-result-object p3

    .line 99
    invoke-direct {v1, p1, p2, p3, v2}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 100
    .line 101
    .line 102
    new-array p1, v3, [Ljava/lang/Object;

    .line 103
    .line 104
    aput-object v1, p1, v0

    .line 105
    .line 106
    invoke-static {p1, v3}, Lxku;->y([Ljava/lang/Object;I)V

    .line 107
    .line 108
    .line 109
    new-instance p2, Lxed;

    .line 110
    .line 111
    invoke-direct {p2, p1, v3}, Lxed;-><init>([Ljava/lang/Object;I)V

    .line 112
    .line 113
    .line 114
    iput-object p2, p0, Lqea;->b:Lwyx;

    .line 115
    .line 116
    :goto_3
    return-void
.end method

.method public final varargs q([Lqey;)V
    .locals 1

    .line 1
    invoke-static {p1}, Lwyx;->p([Ljava/lang/Object;)Lwyx;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    const-string v0, "copyOf(...)"

    .line 6
    .line 7
    invoke-static {p1, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 8
    .line 9
    .line 10
    iput-object p1, p0, Lqea;->b:Lwyx;

    .line 11
    .line 12
    return-void
.end method

.method public final varargs r([I)V
    .locals 1

    .line 1
    const-string v0, "popupIcons"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lqea;->c:[I

    .line 7
    .line 8
    return-void
.end method

.method public final s(Ljava/util/List;)V
    .locals 3

    .line 1
    if-nez p1, :cond_0

    .line 2
    .line 3
    const-string v0, "popupLabels"

    .line 4
    .line 5
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    instance-of v0, p1, Lwyx;

    .line 9
    .line 10
    if-nez v0, :cond_6

    .line 11
    .line 12
    invoke-interface {p1}, Ljava/util/List;->isEmpty()Z

    .line 13
    .line 14
    .line 15
    move-result v0

    .line 16
    if-eqz v0, :cond_1

    .line 17
    .line 18
    sget-object p1, Lxed;->a:Lwyx;

    .line 19
    .line 20
    const-string v0, "of(...)"

    .line 21
    .line 22
    invoke-static {p1, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 23
    .line 24
    .line 25
    goto :goto_1

    .line 26
    :cond_1
    invoke-interface {p1}, Ljava/util/List;->size()I

    .line 27
    .line 28
    .line 29
    move-result v0

    .line 30
    const-string v1, ""

    .line 31
    .line 32
    const/4 v2, 0x1

    .line 33
    if-ne v0, v2, :cond_3

    .line 34
    .line 35
    const/4 v0, 0x0

    .line 36
    invoke-interface {p1, v0}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 37
    .line 38
    .line 39
    move-result-object p1

    .line 40
    check-cast p1, Ljava/lang/String;

    .line 41
    .line 42
    if-eqz p1, :cond_2

    .line 43
    .line 44
    move-object v1, p1

    .line 45
    :cond_2
    new-array p1, v2, [Ljava/lang/Object;

    .line 46
    .line 47
    aput-object v1, p1, v0

    .line 48
    .line 49
    invoke-static {p1, v2}, Lxku;->y([Ljava/lang/Object;I)V

    .line 50
    .line 51
    .line 52
    new-instance v0, Lxed;

    .line 53
    .line 54
    invoke-direct {v0, p1, v2}, Lxed;-><init>([Ljava/lang/Object;I)V

    .line 55
    .line 56
    .line 57
    move-object p1, v0

    .line 58
    goto :goto_1

    .line 59
    :cond_3
    invoke-interface {p1}, Ljava/util/List;->size()I

    .line 60
    .line 61
    .line 62
    move-result v0

    .line 63
    const-string v2, "expectedSize"

    .line 64
    .line 65
    invoke-static {v0, v2}, Lwcs;->aY(ILjava/lang/String;)V

    .line 66
    .line 67
    .line 68
    new-instance v2, Lwys;

    .line 69
    .line 70
    invoke-direct {v2, v0}, Lwym;-><init>(I)V

    .line 71
    .line 72
    .line 73
    invoke-interface {p1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 74
    .line 75
    .line 76
    move-result-object p1

    .line 77
    :goto_0
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 78
    .line 79
    .line 80
    move-result v0

    .line 81
    if-eqz v0, :cond_5

    .line 82
    .line 83
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 84
    .line 85
    .line 86
    move-result-object v0

    .line 87
    check-cast v0, Ljava/lang/String;

    .line 88
    .line 89
    if-nez v0, :cond_4

    .line 90
    .line 91
    move-object v0, v1

    .line 92
    :cond_4
    invoke-virtual {v2, v0}, Lwys;->h(Ljava/lang/Object;)V

    .line 93
    .line 94
    .line 95
    goto :goto_0

    .line 96
    :cond_5
    invoke-virtual {v2}, Lwys;->g()Lwyx;

    .line 97
    .line 98
    .line 99
    move-result-object p1

    .line 100
    const-string v0, "build(...)"

    .line 101
    .line 102
    invoke-static {p1, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 103
    .line 104
    .line 105
    :goto_1
    iput-object p1, p0, Lqea;->p:Lwyx;

    .line 106
    .line 107
    goto :goto_2

    .line 108
    :cond_6
    check-cast p1, Lwyx;

    .line 109
    .line 110
    iput-object p1, p0, Lqea;->p:Lwyx;

    .line 111
    .line 112
    :goto_2
    return-void
.end method

.method public final bridge synthetic t(Ltux;)V
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public final bridge synthetic u()V
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public final varargs v([Ljava/lang/String;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lacsp;->g([Ljava/lang/Object;)Ljava/util/List;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    invoke-virtual {p0, p1}, Lqea;->s(Ljava/util/List;)V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public final bridge synthetic w(Lwsg;)V
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method
