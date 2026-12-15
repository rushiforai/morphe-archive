.class public final Lrrw;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final synthetic a:I

.field private static final b:Ljava/util/Map;

.field private static final c:Lwsg;

.field private static final d:Ljava/util/function/Function;


# instance fields
.field private final e:Lrsc;

.field private final f:Lwyx;

.field private final g:Lqot;

.field private final h:Ljava/util/Map;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    new-instance v0, Lj$/util/concurrent/ConcurrentHashMap;

    .line 2
    .line 3
    invoke-direct {v0}, Lj$/util/concurrent/ConcurrentHashMap;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lrrw;->b:Ljava/util/Map;

    .line 7
    .line 8
    const/16 v0, 0x2e

    .line 9
    .line 10
    invoke-static {v0}, Lwsg;->b(C)Lwsg;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    invoke-virtual {v0}, Lwsg;->a()Lwsg;

    .line 15
    .line 16
    .line 17
    move-result-object v0

    .line 18
    sput-object v0, Lrrw;->c:Lwsg;

    .line 19
    .line 20
    new-instance v0, Lrrf;

    .line 21
    .line 22
    const/4 v1, 0x2

    .line 23
    invoke-direct {v0, v1}, Lrrf;-><init>(I)V

    .line 24
    .line 25
    .line 26
    sput-object v0, Lrrw;->d:Ljava/util/function/Function;

    .line 27
    .line 28
    return-void
.end method

.method public constructor <init>(Lrsc;Lwyx;Lqot;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Ljava/util/HashMap;

    .line 5
    .line 6
    invoke-direct {v0}, Ljava/util/HashMap;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lrrw;->h:Ljava/util/Map;

    .line 10
    .line 11
    iput-object p1, p0, Lrrw;->e:Lrsc;

    .line 12
    .line 13
    iput-object p2, p0, Lrrw;->f:Lwyx;

    .line 14
    .line 15
    iput-object p3, p0, Lrrw;->g:Lqot;

    .line 16
    .line 17
    return-void
.end method

.method public static a(Ljava/lang/String;)Lxaf;
    .locals 2

    .line 1
    invoke-static {p0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    sget-object p0, Lxej;->a:Lxej;

    .line 8
    .line 9
    goto :goto_1

    .line 10
    :cond_0
    sget-object v0, Lrrw;->b:Ljava/util/Map;

    .line 11
    .line 12
    invoke-interface {v0, p0}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 13
    .line 14
    .line 15
    move-result-object v1

    .line 16
    check-cast v1, Lxaf;

    .line 17
    .line 18
    if-nez v1, :cond_1

    .line 19
    .line 20
    const-string v1, "StylePropertyManager.parseTagImpl"

    .line 21
    .line 22
    invoke-static {v1}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 23
    .line 24
    .line 25
    :try_start_0
    sget-object v1, Lrrw;->c:Lwsg;

    .line 26
    .line 27
    invoke-virtual {v1, p0}, Lwsg;->j(Ljava/lang/CharSequence;)Ljava/lang/Iterable;

    .line 28
    .line 29
    .line 30
    move-result-object v1

    .line 31
    invoke-static {v1}, Lxaf;->j(Ljava/lang/Iterable;)Lxaf;

    .line 32
    .line 33
    .line 34
    move-result-object v1

    .line 35
    invoke-interface {v0, p0, v1}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 36
    .line 37
    .line 38
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 39
    .line 40
    .line 41
    goto :goto_0

    .line 42
    :catchall_0
    move-exception p0

    .line 43
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 44
    .line 45
    .line 46
    throw p0

    .line 47
    :cond_1
    :goto_0
    move-object p0, v1

    .line 48
    :goto_1
    return-object p0
.end method

.method private final e(Ljava/lang/String;)Z
    .locals 1

    .line 1
    invoke-static {p1}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-nez v0, :cond_1

    .line 6
    .line 7
    iget-object p0, p0, Lrrw;->e:Lrsc;

    .line 8
    .line 9
    invoke-static {p1}, Lrrw;->a(Ljava/lang/String;)Lxaf;

    .line 10
    .line 11
    .line 12
    move-result-object p1

    .line 13
    invoke-interface {p1}, Ljava/util/Set;->isEmpty()Z

    .line 14
    .line 15
    .line 16
    move-result v0

    .line 17
    if-nez v0, :cond_1

    .line 18
    .line 19
    iget-object p0, p0, Lrsc;->d:Lxaf;

    .line 20
    .line 21
    invoke-virtual {p0}, Lxaf;->k()Lxfo;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 26
    .line 27
    .line 28
    move-result v0

    .line 29
    if-eqz v0, :cond_1

    .line 30
    .line 31
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 32
    .line 33
    .line 34
    move-result-object v0

    .line 35
    check-cast v0, Lrru;

    .line 36
    .line 37
    invoke-virtual {v0, p1}, Lrru;->c(Ljava/util/Set;)Z

    .line 38
    .line 39
    .line 40
    move-result v0

    .line 41
    if-eqz v0, :cond_0

    .line 42
    .line 43
    const/4 p0, 0x1

    .line 44
    goto :goto_1

    .line 45
    :cond_0
    goto :goto_0

    .line 46
    :cond_1
    const/4 p0, 0x0

    .line 47
    :goto_1
    return p0
.end method


# virtual methods
.method public final b(Ljava/lang/String;Ljava/util/List;)Ljava/util/List;
    .locals 21

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    new-instance v1, Lrrv;

    .line 4
    .line 5
    move-object/from16 v2, p1

    .line 6
    .line 7
    move-object/from16 v3, p2

    .line 8
    .line 9
    invoke-direct {v1, v3, v2}, Lrrv;-><init>(Ljava/util/List;Ljava/lang/String;)V

    .line 10
    .line 11
    .line 12
    iget-object v4, v0, Lrrw;->h:Ljava/util/Map;

    .line 13
    .line 14
    invoke-interface {v4, v1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 15
    .line 16
    .line 17
    move-result-object v5

    .line 18
    check-cast v5, Ljava/util/List;

    .line 19
    .line 20
    if-nez v5, :cond_13

    .line 21
    .line 22
    sget-object v5, Lrrw;->d:Ljava/util/function/Function;

    .line 23
    .line 24
    invoke-static {v2}, Lrrw;->a(Ljava/lang/String;)Lxaf;

    .line 25
    .line 26
    .line 27
    move-result-object v2

    .line 28
    invoke-static {v3}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 29
    .line 30
    .line 31
    move-result-object v3

    .line 32
    new-instance v6, Lrrf;

    .line 33
    .line 34
    const/4 v7, 0x3

    .line 35
    invoke-direct {v6, v7}, Lrrf;-><init>(I)V

    .line 36
    .line 37
    .line 38
    invoke-interface {v3, v6}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 39
    .line 40
    .line 41
    move-result-object v3

    .line 42
    sget-object v6, Lwwd;->a:Lj$/util/stream/Collector;

    .line 43
    .line 44
    invoke-interface {v3, v6}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 45
    .line 46
    .line 47
    move-result-object v3

    .line 48
    check-cast v3, Lwyx;

    .line 49
    .line 50
    new-instance v6, Landroid/util/SparseArray;

    .line 51
    .line 52
    invoke-direct {v6}, Landroid/util/SparseArray;-><init>()V

    .line 53
    .line 54
    .line 55
    iget-object v7, v0, Lrrw;->e:Lrsc;

    .line 56
    .line 57
    iget-object v8, v7, Lrsc;->c:Lwyx;

    .line 58
    .line 59
    invoke-interface {v8}, Ljava/util/List;->size()I

    .line 60
    .line 61
    .line 62
    move-result v9

    .line 63
    const/4 v11, 0x0

    .line 64
    :goto_0
    if-ge v11, v9, :cond_e

    .line 65
    .line 66
    invoke-interface {v8, v11}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 67
    .line 68
    .line 69
    move-result-object v12

    .line 70
    check-cast v12, Lrws;

    .line 71
    .line 72
    iget-object v13, v7, Lrsc;->b:Ljava/util/EnumMap;

    .line 73
    .line 74
    invoke-virtual {v13, v12}, Ljava/util/EnumMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 75
    .line 76
    .line 77
    move-result-object v13

    .line 78
    check-cast v13, Lrsb;

    .line 79
    .line 80
    if-nez v13, :cond_0

    .line 81
    .line 82
    move-object/from16 v18, v2

    .line 83
    .line 84
    move-object/from16 v17, v7

    .line 85
    .line 86
    move-object/from16 v16, v8

    .line 87
    .line 88
    goto/16 :goto_7

    .line 89
    .line 90
    :cond_0
    invoke-interface {v2}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 91
    .line 92
    .line 93
    move-result-object v15

    .line 94
    const/4 v10, 0x0

    .line 95
    const/4 v14, 0x0

    .line 96
    :goto_1
    invoke-interface {v15}, Ljava/util/Iterator;->hasNext()Z

    .line 97
    .line 98
    .line 99
    move-result v16

    .line 100
    if-eqz v16, :cond_4

    .line 101
    .line 102
    invoke-interface {v15}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 103
    .line 104
    .line 105
    move-result-object v16

    .line 106
    move-object/from16 v17, v7

    .line 107
    .line 108
    move-object/from16 v7, v16

    .line 109
    .line 110
    check-cast v7, Ljava/lang/String;

    .line 111
    .line 112
    move-object/from16 v16, v8

    .line 113
    .line 114
    iget-object v8, v13, Lrsb;->a:Lwyz;

    .line 115
    .line 116
    invoke-virtual {v8, v7}, Lwyz;->c(Ljava/lang/Object;)Lwyx;

    .line 117
    .line 118
    .line 119
    move-result-object v7

    .line 120
    invoke-virtual {v7}, Lwyx;->isEmpty()Z

    .line 121
    .line 122
    .line 123
    move-result v8

    .line 124
    if-nez v8, :cond_3

    .line 125
    .line 126
    if-nez v14, :cond_1

    .line 127
    .line 128
    move-object v14, v7

    .line 129
    goto :goto_2

    .line 130
    :cond_1
    if-nez v10, :cond_2

    .line 131
    .line 132
    new-instance v10, Ljava/util/ArrayList;

    .line 133
    .line 134
    invoke-virtual {v14}, Lwyx;->size()I

    .line 135
    .line 136
    .line 137
    move-result v8

    .line 138
    invoke-virtual {v7}, Lwyx;->size()I

    .line 139
    .line 140
    .line 141
    move-result v18

    .line 142
    add-int v8, v8, v18

    .line 143
    .line 144
    invoke-direct {v10, v8}, Ljava/util/ArrayList;-><init>(I)V

    .line 145
    .line 146
    .line 147
    invoke-interface {v10, v14}, Ljava/util/List;->addAll(Ljava/util/Collection;)Z

    .line 148
    .line 149
    .line 150
    :cond_2
    invoke-interface {v10, v7}, Ljava/util/List;->addAll(Ljava/util/Collection;)Z

    .line 151
    .line 152
    .line 153
    :cond_3
    :goto_2
    move-object/from16 v8, v16

    .line 154
    .line 155
    move-object/from16 v7, v17

    .line 156
    .line 157
    goto :goto_1

    .line 158
    :cond_4
    move-object/from16 v17, v7

    .line 159
    .line 160
    move-object/from16 v16, v8

    .line 161
    .line 162
    if-eqz v10, :cond_5

    .line 163
    .line 164
    sget-object v7, Lrsc;->a:Ljava/util/Comparator;

    .line 165
    .line 166
    invoke-static {v10, v7}, Ljava/util/Collections;->sort(Ljava/util/List;Ljava/util/Comparator;)V

    .line 167
    .line 168
    .line 169
    goto :goto_3

    .line 170
    :cond_5
    if-eqz v14, :cond_b

    .line 171
    .line 172
    move-object v10, v14

    .line 173
    :goto_3
    new-instance v7, Ljava/util/ArrayList;

    .line 174
    .line 175
    invoke-direct {v7}, Ljava/util/ArrayList;-><init>()V

    .line 176
    .line 177
    .line 178
    invoke-interface {v10}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 179
    .line 180
    .line 181
    move-result-object v8

    .line 182
    :goto_4
    invoke-interface {v8}, Ljava/util/Iterator;->hasNext()Z

    .line 183
    .line 184
    .line 185
    move-result v10

    .line 186
    if-eqz v10, :cond_a

    .line 187
    .line 188
    invoke-interface {v8}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 189
    .line 190
    .line 191
    move-result-object v10

    .line 192
    check-cast v10, Lrsa;

    .line 193
    .line 194
    iget-object v13, v10, Lrsa;->a:Lrru;

    .line 195
    .line 196
    invoke-virtual {v13, v2}, Lrru;->c(Ljava/util/Set;)Z

    .line 197
    .line 198
    .line 199
    move-result v14

    .line 200
    if-eqz v14, :cond_8

    .line 201
    .line 202
    iget-object v14, v10, Lrsa;->b:Lrru;

    .line 203
    .line 204
    if-eqz v14, :cond_6

    .line 205
    .line 206
    invoke-interface {v3}, Ljava/util/List;->size()I

    .line 207
    .line 208
    .line 209
    move-result v15

    .line 210
    move-object/from16 v18, v2

    .line 211
    .line 212
    const/4 v2, 0x0

    .line 213
    :goto_5
    if-ge v2, v15, :cond_9

    .line 214
    .line 215
    invoke-interface {v3, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 216
    .line 217
    .line 218
    move-result-object v19

    .line 219
    move/from16 v20, v2

    .line 220
    .line 221
    move-object/from16 v2, v19

    .line 222
    .line 223
    check-cast v2, Ljava/util/Set;

    .line 224
    .line 225
    invoke-virtual {v14, v2}, Lrru;->c(Ljava/util/Set;)Z

    .line 226
    .line 227
    .line 228
    move-result v2

    .line 229
    add-int/lit8 v19, v20, 0x1

    .line 230
    .line 231
    if-nez v2, :cond_7

    .line 232
    .line 233
    move/from16 v2, v19

    .line 234
    .line 235
    goto :goto_5

    .line 236
    :cond_6
    move-object/from16 v18, v2

    .line 237
    .line 238
    :cond_7
    invoke-static {v5, v10}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Function;Ljava/lang/Object;)Ljava/lang/Object;

    .line 239
    .line 240
    .line 241
    move-result-object v2

    .line 242
    invoke-interface {v7, v2}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 243
    .line 244
    .line 245
    iget-object v2, v13, Lrru;->b:[I

    .line 246
    .line 247
    array-length v2, v2

    .line 248
    if-nez v2, :cond_9

    .line 249
    .line 250
    goto :goto_6

    .line 251
    :cond_8
    move-object/from16 v18, v2

    .line 252
    .line 253
    :cond_9
    move-object/from16 v2, v18

    .line 254
    .line 255
    goto :goto_4

    .line 256
    :cond_a
    move-object/from16 v18, v2

    .line 257
    .line 258
    :goto_6
    invoke-interface {v7}, Ljava/util/List;->isEmpty()Z

    .line 259
    .line 260
    .line 261
    move-result v2

    .line 262
    if-nez v2, :cond_c

    .line 263
    .line 264
    move-object v14, v7

    .line 265
    goto :goto_8

    .line 266
    :cond_b
    move-object/from16 v18, v2

    .line 267
    .line 268
    :cond_c
    :goto_7
    const/4 v14, 0x0

    .line 269
    :goto_8
    if-eqz v14, :cond_d

    .line 270
    .line 271
    iget v2, v12, Lrws;->aw:I

    .line 272
    .line 273
    invoke-virtual {v6, v2, v14}, Landroid/util/SparseArray;->put(ILjava/lang/Object;)V

    .line 274
    .line 275
    .line 276
    :cond_d
    add-int/lit8 v11, v11, 0x1

    .line 277
    .line 278
    move-object/from16 v8, v16

    .line 279
    .line 280
    move-object/from16 v7, v17

    .line 281
    .line 282
    move-object/from16 v2, v18

    .line 283
    .line 284
    goto/16 :goto_0

    .line 285
    .line 286
    :cond_e
    new-instance v2, Landroid/util/SparseArray;

    .line 287
    .line 288
    invoke-virtual {v6}, Landroid/util/SparseArray;->size()I

    .line 289
    .line 290
    .line 291
    move-result v3

    .line 292
    invoke-direct {v2, v3}, Landroid/util/SparseArray;-><init>(I)V

    .line 293
    .line 294
    .line 295
    const/4 v3, 0x0

    .line 296
    :goto_9
    invoke-virtual {v6}, Landroid/util/SparseArray;->size()I

    .line 297
    .line 298
    .line 299
    move-result v5

    .line 300
    if-ge v3, v5, :cond_f

    .line 301
    .line 302
    invoke-virtual {v6, v3}, Landroid/util/SparseArray;->keyAt(I)I

    .line 303
    .line 304
    .line 305
    move-result v5

    .line 306
    new-instance v7, Lruk;

    .line 307
    .line 308
    invoke-virtual {v6, v3}, Landroid/util/SparseArray;->valueAt(I)Ljava/lang/Object;

    .line 309
    .line 310
    .line 311
    move-result-object v8

    .line 312
    check-cast v8, Ljava/util/List;

    .line 313
    .line 314
    invoke-direct {v7, v8}, Lruk;-><init>(Ljava/util/List;)V

    .line 315
    .line 316
    .line 317
    invoke-virtual {v2, v5, v7}, Landroid/util/SparseArray;->put(ILjava/lang/Object;)V

    .line 318
    .line 319
    .line 320
    add-int/lit8 v3, v3, 0x1

    .line 321
    .line 322
    goto :goto_9

    .line 323
    :cond_f
    new-instance v5, Ljava/util/ArrayList;

    .line 324
    .line 325
    invoke-direct {v5}, Ljava/util/ArrayList;-><init>()V

    .line 326
    .line 327
    .line 328
    iget-object v0, v0, Lrrw;->f:Lwyx;

    .line 329
    .line 330
    const/4 v10, 0x0

    .line 331
    :goto_a
    move-object v3, v0

    .line 332
    check-cast v3, Lxed;

    .line 333
    .line 334
    iget v3, v3, Lxed;->d:I

    .line 335
    .line 336
    if-ge v10, v3, :cond_11

    .line 337
    .line 338
    invoke-interface {v0, v10}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 339
    .line 340
    .line 341
    move-result-object v3

    .line 342
    check-cast v3, Lrux;

    .line 343
    .line 344
    invoke-interface {v3, v2}, Lrux;->a(Landroid/util/SparseArray;)Lruw;

    .line 345
    .line 346
    .line 347
    move-result-object v3

    .line 348
    if-eqz v3, :cond_10

    .line 349
    .line 350
    invoke-interface {v5, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 351
    .line 352
    .line 353
    :cond_10
    add-int/lit8 v10, v10, 0x1

    .line 354
    .line 355
    goto :goto_a

    .line 356
    :cond_11
    iget-object v0, v1, Lrrv;->a:Ljava/util/List;

    .line 357
    .line 358
    instance-of v2, v0, Lwyx;

    .line 359
    .line 360
    if-nez v2, :cond_12

    .line 361
    .line 362
    iget-object v1, v1, Lrrv;->b:Ljava/lang/String;

    .line 363
    .line 364
    new-instance v2, Lrrv;

    .line 365
    .line 366
    invoke-static {v0}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 367
    .line 368
    .line 369
    move-result-object v0

    .line 370
    invoke-direct {v2, v0, v1}, Lrrv;-><init>(Ljava/util/List;Ljava/lang/String;)V

    .line 371
    .line 372
    .line 373
    move-object v1, v2

    .line 374
    :cond_12
    invoke-interface {v4, v1, v5}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 375
    .line 376
    .line 377
    :cond_13
    return-object v5
.end method

.method public final c(Ljava/util/List;Landroid/view/ViewParent;)V
    .locals 1

    .line 1
    instance-of v0, p2, Landroid/view/View;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    check-cast p2, Landroid/view/View;

    .line 6
    .line 7
    invoke-virtual {p2}, Landroid/view/View;->getParent()Landroid/view/ViewParent;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    invoke-virtual {p0, p1, v0}, Lrrw;->c(Ljava/util/List;Landroid/view/ViewParent;)V

    .line 12
    .line 13
    .line 14
    invoke-static {p2}, Lpjh;->bA(Landroid/view/View;)Ljava/lang/String;

    .line 15
    .line 16
    .line 17
    move-result-object p2

    .line 18
    invoke-direct {p0, p2}, Lrrw;->e(Ljava/lang/String;)Z

    .line 19
    .line 20
    .line 21
    move-result p0

    .line 22
    if-eqz p0, :cond_0

    .line 23
    .line 24
    invoke-interface {p1, p2}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 25
    .line 26
    .line 27
    :cond_0
    return-void
.end method

.method public final d(Landroid/view/View;Ljava/util/List;)V
    .locals 5

    .line 1
    if-eqz p1, :cond_8

    .line 2
    .line 3
    const v0, 0x7f0b2978

    .line 4
    .line 5
    .line 6
    invoke-virtual {p1, v0}, Landroid/view/View;->getTag(I)Ljava/lang/Object;

    .line 7
    .line 8
    .line 9
    move-result-object v1

    .line 10
    if-nez v1, :cond_8

    .line 11
    .line 12
    sget-object v1, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 13
    .line 14
    invoke-virtual {p1, v0, v1}, Landroid/view/View;->setTag(ILjava/lang/Object;)V

    .line 15
    .line 16
    .line 17
    invoke-static {p1}, Lpjh;->bA(Landroid/view/View;)Ljava/lang/String;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    instance-of v1, p1, Landroid/view/ViewGroup;

    .line 22
    .line 23
    if-eqz v1, :cond_3

    .line 24
    .line 25
    move-object v1, p1

    .line 26
    check-cast v1, Landroid/view/ViewGroup;

    .line 27
    .line 28
    invoke-direct {p0, v0}, Lrrw;->e(Ljava/lang/String;)Z

    .line 29
    .line 30
    .line 31
    move-result v2

    .line 32
    const/4 v3, 0x1

    .line 33
    if-eq v3, v2, :cond_0

    .line 34
    .line 35
    const/4 v2, 0x0

    .line 36
    goto :goto_0

    .line 37
    :cond_0
    move-object v2, v0

    .line 38
    :goto_0
    const/4 v3, 0x0

    .line 39
    if-eqz v2, :cond_1

    .line 40
    .line 41
    invoke-interface {p2, v2}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 42
    .line 43
    .line 44
    :cond_1
    :goto_1
    invoke-virtual {v1}, Landroid/view/ViewGroup;->getChildCount()I

    .line 45
    .line 46
    .line 47
    move-result v4

    .line 48
    if-ge v3, v4, :cond_2

    .line 49
    .line 50
    invoke-virtual {v1, v3}, Landroid/view/ViewGroup;->getChildAt(I)Landroid/view/View;

    .line 51
    .line 52
    .line 53
    move-result-object v4

    .line 54
    invoke-virtual {p0, v4, p2}, Lrrw;->d(Landroid/view/View;Ljava/util/List;)V

    .line 55
    .line 56
    .line 57
    add-int/lit8 v3, v3, 0x1

    .line 58
    .line 59
    goto :goto_1

    .line 60
    :cond_2
    if-eqz v2, :cond_4

    .line 61
    .line 62
    invoke-interface {p2}, Ljava/util/List;->size()I

    .line 63
    .line 64
    .line 65
    move-result v1

    .line 66
    add-int/lit8 v1, v1, -0x1

    .line 67
    .line 68
    invoke-interface {p2, v1}, Ljava/util/List;->remove(I)Ljava/lang/Object;

    .line 69
    .line 70
    .line 71
    goto :goto_2

    .line 72
    :cond_3
    instance-of v1, p1, Landroid/view/ViewStub;

    .line 73
    .line 74
    if-eqz v1, :cond_4

    .line 75
    .line 76
    move-object v1, p1

    .line 77
    check-cast v1, Landroid/view/ViewStub;

    .line 78
    .line 79
    invoke-virtual {p1}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 80
    .line 81
    .line 82
    move-result-object v2

    .line 83
    invoke-static {v2}, Landroid/view/LayoutInflater;->from(Landroid/content/Context;)Landroid/view/LayoutInflater;

    .line 84
    .line 85
    .line 86
    move-result-object v2

    .line 87
    invoke-virtual {v1, v2}, Landroid/view/ViewStub;->setLayoutInflater(Landroid/view/LayoutInflater;)V

    .line 88
    .line 89
    .line 90
    :cond_4
    :goto_2
    if-eqz v0, :cond_5

    .line 91
    .line 92
    invoke-virtual {p0, v0, p2}, Lrrw;->b(Ljava/lang/String;Ljava/util/List;)Ljava/util/List;

    .line 93
    .line 94
    .line 95
    move-result-object p2

    .line 96
    invoke-interface {p2}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 97
    .line 98
    .line 99
    move-result-object p2

    .line 100
    :goto_3
    invoke-interface {p2}, Ljava/util/Iterator;->hasNext()Z

    .line 101
    .line 102
    .line 103
    move-result v0

    .line 104
    if-eqz v0, :cond_5

    .line 105
    .line 106
    invoke-interface {p2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 107
    .line 108
    .line 109
    move-result-object v0

    .line 110
    check-cast v0, Lruw;

    .line 111
    .line 112
    invoke-interface {v0, p1}, Lruw;->e(Landroid/view/View;)V

    .line 113
    .line 114
    .line 115
    goto :goto_3

    .line 116
    :cond_5
    iget-object p0, p0, Lrrw;->g:Lqot;

    .line 117
    .line 118
    if-eqz p0, :cond_8

    .line 119
    .line 120
    instance-of p2, p1, Landroid/widget/TextView;

    .line 121
    .line 122
    if-eqz p2, :cond_8

    .line 123
    .line 124
    move-object p2, p1

    .line 125
    check-cast p2, Landroid/widget/TextView;

    .line 126
    .line 127
    invoke-virtual {p1}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 128
    .line 129
    .line 130
    move-result-object v0

    .line 131
    const v1, 0x7f040299

    .line 132
    .line 133
    .line 134
    invoke-static {v0, v1}, Lslw;->z(Landroid/content/Context;I)Z

    .line 135
    .line 136
    .line 137
    move-result v0

    .line 138
    if-eqz v0, :cond_8

    .line 139
    .line 140
    const v0, 0x7f0b0402

    .line 141
    .line 142
    .line 143
    invoke-virtual {p1, v0}, Landroid/view/View;->getTag(I)Ljava/lang/Object;

    .line 144
    .line 145
    .line 146
    move-result-object p1

    .line 147
    instance-of v0, p1, Ljava/lang/Boolean;

    .line 148
    .line 149
    if-eqz v0, :cond_6

    .line 150
    .line 151
    check-cast p1, Ljava/lang/Boolean;

    .line 152
    .line 153
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 154
    .line 155
    .line 156
    move-result p1

    .line 157
    if-nez p1, :cond_8

    .line 158
    .line 159
    :cond_6
    sget p1, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 160
    .line 161
    const/16 v0, 0x1e

    .line 162
    .line 163
    if-lt p1, v0, :cond_7

    .line 164
    .line 165
    invoke-static {p2}, Lqy$$ExternalSyntheticApiModelOutline0;->m(Landroid/widget/TextView;)I

    .line 166
    .line 167
    .line 168
    move-result p1

    .line 169
    const/4 v0, 0x2

    .line 170
    if-eq p1, v0, :cond_8

    .line 171
    .line 172
    :cond_7
    const/high16 p1, 0x3f800000    # 1.0f

    .line 173
    .line 174
    invoke-static {p2, p0, p1}, Lpjh;->bB(Landroid/widget/TextView;Lqot;F)V

    .line 175
    .line 176
    .line 177
    :cond_8
    return-void
.end method
