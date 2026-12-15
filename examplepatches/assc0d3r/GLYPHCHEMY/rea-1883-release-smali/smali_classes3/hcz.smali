.class public final Lhcz;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lryg;


# static fields
.field private static final a:Lxhg;

.field private static final b:Lzla;

.field private static final c:Lzku;

.field private static final d:Lzkr;


# instance fields
.field private final e:Lsda;

.field private f:Lzkv;

.field private g:Lscx;

.field private h:I

.field private final i:Lscn;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/expression/trainingcache/materializer/ExpressionPersonalizationMaterializer"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lhcz;->a:Lxhg;

    .line 8
    .line 9
    sget-object v0, Lzla;->a:Lzla;

    .line 10
    .line 11
    sput-object v0, Lhcz;->b:Lzla;

    .line 12
    .line 13
    sget-object v0, Lzku;->a:Lzku;

    .line 14
    .line 15
    sput-object v0, Lhcz;->c:Lzku;

    .line 16
    .line 17
    sget-object v0, Lzkr;->a:Lzkr;

    .line 18
    .line 19
    sput-object v0, Lhcz;->d:Lzkr;

    .line 20
    .line 21
    return-void
.end method

.method public constructor <init>(Lscn;)V
    .locals 4

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    iput-object v0, p0, Lhcz;->f:Lzkv;

    .line 6
    .line 7
    iput-object v0, p0, Lhcz;->g:Lscx;

    .line 8
    .line 9
    const/4 v0, 0x1

    .line 10
    iput v0, p0, Lhcz;->h:I

    .line 11
    .line 12
    iput-object p1, p0, Lhcz;->i:Lscn;

    .line 13
    .line 14
    new-instance p1, Lsda;

    .line 15
    .line 16
    sget-object v0, Lnhz;->a:Lmph;

    .line 17
    .line 18
    sget-object v1, Lrdz;->c:Lrdz;

    .line 19
    .line 20
    const-string v2, "0"

    .line 21
    .line 22
    filled-new-array {v2}, [Ljava/lang/String;

    .line 23
    .line 24
    .line 25
    move-result-object v2

    .line 26
    const-string v3, "__expression_data_count"

    .line 27
    .line 28
    invoke-static {v3, v1, v2}, Lrea;->b(Ljava/lang/String;Lrdz;[Ljava/lang/String;)Laalq;

    .line 29
    .line 30
    .line 31
    move-result-object v1

    .line 32
    new-instance v2, Lrea;

    .line 33
    .line 34
    invoke-direct {v2, v1}, Lrea;-><init>(Laalq;)V

    .line 35
    .line 36
    .line 37
    invoke-direct {p1, v0, v2}, Lscd;-><init>(Lmph;Lrea;)V

    .line 38
    .line 39
    .line 40
    iput-object p1, p0, Lhcz;->e:Lsda;

    .line 41
    .line 42
    return-void
.end method

.method private static f(Lhcf;)Ljava/lang/String;
    .locals 2

    .line 1
    new-instance v0, Ljava/lang/StringBuilder;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    .line 4
    .line 5
    .line 6
    iget-object v1, p0, Lhcf;->a:Ljava/lang/String;

    .line 7
    .line 8
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 9
    .line 10
    .line 11
    const/16 v1, 0x5f

    .line 12
    .line 13
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 14
    .line 15
    .line 16
    iget-object p0, p0, Lhcf;->b:Ljava/lang/String;

    .line 17
    .line 18
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 19
    .line 20
    .line 21
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    return-object p0
.end method

.method private static g(Ljava/lang/String;)Z
    .locals 1

    .line 1
    const-string v0, "<"

    .line 2
    .line 3
    invoke-virtual {p0, v0}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    const-string v0, ">"

    .line 10
    .line 11
    invoke-virtual {p0, v0}, Ljava/lang/String;->endsWith(Ljava/lang/String;)Z

    .line 12
    .line 13
    .line 14
    move-result p0

    .line 15
    if-eqz p0, :cond_0

    .line 16
    .line 17
    const/4 p0, 0x1

    .line 18
    goto :goto_0

    .line 19
    :cond_0
    const/4 p0, 0x0

    .line 20
    :goto_0
    return p0
.end method

.method private static h(Laawz;Ljava/lang/String;Ljava/util/List;)V
    .locals 0

    .line 1
    invoke-static {p2}, Lnrp;->Y(Ljava/util/List;)Laeir;

    .line 2
    .line 3
    .line 4
    move-result-object p2

    .line 5
    invoke-virtual {p0, p1, p2}, Laawz;->de(Ljava/lang/String;Laeir;)V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method private static varargs i(Laawz;Ljava/lang/String;[Ljava/lang/String;)V
    .locals 0

    .line 1
    invoke-static {p2}, Lwyx;->p([Ljava/lang/Object;)Lwyx;

    .line 2
    .line 3
    .line 4
    move-result-object p2

    .line 5
    invoke-static {p2}, Lnrp;->Y(Ljava/util/List;)Laeir;

    .line 6
    .line 7
    .line 8
    move-result-object p2

    .line 9
    invoke-virtual {p0, p1, p2}, Laawz;->de(Ljava/lang/String;Laeir;)V

    .line 10
    .line 11
    .line 12
    return-void
.end method

.method private static varargs j(Laawz;Ljava/lang/String;[J)V
    .locals 0

    .line 1
    invoke-static {p2}, Lj$/util/DesugarArrays;->stream([J)Lj$/util/stream/LongStream;

    .line 2
    .line 3
    .line 4
    move-result-object p2

    .line 5
    invoke-interface {p2}, Lj$/util/stream/LongStream;->boxed()Lj$/util/stream/Stream;

    .line 6
    .line 7
    .line 8
    move-result-object p2

    .line 9
    invoke-interface {p2}, Lj$/util/stream/Stream;->toList()Ljava/util/List;

    .line 10
    .line 11
    .line 12
    move-result-object p2

    .line 13
    invoke-static {p2}, Lnrp;->ab(Ljava/util/Collection;)Laeir;

    .line 14
    .line 15
    .line 16
    move-result-object p2

    .line 17
    invoke-virtual {p0, p1, p2}, Laawz;->de(Ljava/lang/String;Laeir;)V

    .line 18
    .line 19
    .line 20
    return-void
.end method


# virtual methods
.method public final a()Lwyx;
    .locals 32

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget-object v1, v0, Lhcz;->f:Lzkv;

    .line 4
    .line 5
    iget-object v2, v0, Lhcz;->g:Lscx;

    .line 6
    .line 7
    if-eqz v2, :cond_2f

    .line 8
    .line 9
    if-eqz v1, :cond_2f

    .line 10
    .line 11
    new-instance v3, Ljava/util/ArrayList;

    .line 12
    .line 13
    invoke-direct {v3}, Ljava/util/ArrayList;-><init>()V

    .line 14
    .line 15
    .line 16
    :goto_0
    invoke-interface {v2}, Lscx;->hasNext()Z

    .line 17
    .line 18
    .line 19
    move-result v4

    .line 20
    if-eqz v4, :cond_2e

    .line 21
    .line 22
    invoke-interface {v2}, Lscx;->next()Ljava/lang/Object;

    .line 23
    .line 24
    .line 25
    move-result-object v4

    .line 26
    iget-object v5, v0, Lhcz;->i:Lscn;

    .line 27
    .line 28
    move-object v6, v4

    .line 29
    check-cast v6, Lscw;

    .line 30
    .line 31
    iget-wide v7, v6, Lscw;->b:J

    .line 32
    .line 33
    sget-object v6, Lsac;->d:Lsac;

    .line 34
    .line 35
    iget-object v9, v1, Lzkv;->b:Lzkx;

    .line 36
    .line 37
    if-nez v9, :cond_0

    .line 38
    .line 39
    sget-object v9, Lzkx;->a:Lzkx;

    .line 40
    .line 41
    :cond_0
    iget-object v9, v9, Lzkx;->c:Laaxu;

    .line 42
    .line 43
    sget-object v10, Lrdz;->a:Lrdz;

    .line 44
    .line 45
    invoke-static {v7, v8}, Ljava/lang/String;->valueOf(J)Ljava/lang/String;

    .line 46
    .line 47
    .line 48
    move-result-object v11

    .line 49
    filled-new-array {v11}, [Ljava/lang/String;

    .line 50
    .line 51
    .line 52
    move-result-object v11

    .line 53
    const-string v12, "_session_id"

    .line 54
    .line 55
    invoke-static {v12, v10, v11}, Lrea;->b(Ljava/lang/String;Lrdz;[Ljava/lang/String;)Laalq;

    .line 56
    .line 57
    .line 58
    move-result-object v11

    .line 59
    const/4 v14, 0x0

    .line 60
    invoke-virtual {v11, v14}, Laalq;->j(Z)V

    .line 61
    .line 62
    .line 63
    iget v12, v0, Lhcz;->h:I

    .line 64
    .line 65
    const/4 v13, 0x2

    .line 66
    const/4 v15, 0x3

    .line 67
    if-ne v12, v15, :cond_1

    .line 68
    .line 69
    sget-object v12, Lhcz;->b:Lzla;

    .line 70
    .line 71
    iget-object v12, v12, Lzla;->f:Ljava/lang/String;

    .line 72
    .line 73
    const-string v16, "6"

    .line 74
    .line 75
    move/from16 v17, v14

    .line 76
    .line 77
    filled-new-array/range {v16 .. v16}, [Ljava/lang/String;

    .line 78
    .line 79
    .line 80
    move-result-object v14

    .line 81
    invoke-virtual {v11, v12, v10, v14}, Laalq;->l(Ljava/lang/String;Lrdz;[Ljava/lang/String;)V

    .line 82
    .line 83
    .line 84
    goto :goto_1

    .line 85
    :cond_1
    move/from16 v17, v14

    .line 86
    .line 87
    if-ne v12, v13, :cond_2

    .line 88
    .line 89
    sget-object v12, Lhcz;->b:Lzla;

    .line 90
    .line 91
    iget-object v12, v12, Lzla;->f:Ljava/lang/String;

    .line 92
    .line 93
    const-string v14, "8"

    .line 94
    .line 95
    filled-new-array {v14}, [Ljava/lang/String;

    .line 96
    .line 97
    .line 98
    move-result-object v14

    .line 99
    invoke-virtual {v11, v12, v10, v14}, Laalq;->l(Ljava/lang/String;Lrdz;[Ljava/lang/String;)V

    .line 100
    .line 101
    .line 102
    :cond_2
    :goto_1
    invoke-interface {v9}, Ljava/util/List;->isEmpty()Z

    .line 103
    .line 104
    .line 105
    move-result v12

    .line 106
    if-eqz v12, :cond_3

    .line 107
    .line 108
    new-instance v9, Lrea;

    .line 109
    .line 110
    invoke-direct {v9, v11}, Lrea;-><init>(Laalq;)V

    .line 111
    .line 112
    .line 113
    move-object/from16 v20, v2

    .line 114
    .line 115
    goto/16 :goto_4

    .line 116
    .line 117
    :cond_3
    new-instance v12, Lwys;

    .line 118
    .line 119
    move/from16 v16, v13

    .line 120
    .line 121
    const/4 v13, 0x4

    .line 122
    invoke-direct {v12, v13}, Lwym;-><init>(I)V

    .line 123
    .line 124
    .line 125
    invoke-interface {v9}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 126
    .line 127
    .line 128
    move-result-object v9

    .line 129
    :goto_2
    invoke-interface {v9}, Ljava/util/Iterator;->hasNext()Z

    .line 130
    .line 131
    .line 132
    move-result v18

    .line 133
    if-eqz v18, :cond_d

    .line 134
    .line 135
    invoke-interface {v9}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 136
    .line 137
    .line 138
    move-result-object v18

    .line 139
    move-object/from16 v15, v18

    .line 140
    .line 141
    check-cast v15, Lzkw;

    .line 142
    .line 143
    const/16 v18, 0x1

    .line 144
    .line 145
    new-instance v14, Lwys;

    .line 146
    .line 147
    invoke-direct {v14, v13}, Lwym;-><init>(I)V

    .line 148
    .line 149
    .line 150
    move/from16 v19, v13

    .line 151
    .line 152
    iget v13, v15, Lzkw;->b:I

    .line 153
    .line 154
    and-int/lit8 v13, v13, 0x1

    .line 155
    .line 156
    if-eqz v13, :cond_5

    .line 157
    .line 158
    sget-object v13, Lhcz;->b:Lzla;

    .line 159
    .line 160
    iget-object v13, v13, Lzla;->b:Ljava/lang/String;

    .line 161
    .line 162
    move-object/from16 v20, v2

    .line 163
    .line 164
    iget v2, v15, Lzkw;->c:I

    .line 165
    .line 166
    invoke-static {v2}, La;->aC(I)I

    .line 167
    .line 168
    .line 169
    move-result v2

    .line 170
    if-nez v2, :cond_4

    .line 171
    .line 172
    move/from16 v2, v18

    .line 173
    .line 174
    :cond_4
    add-int/lit8 v2, v2, -0x1

    .line 175
    .line 176
    invoke-static {v2}, Ljava/lang/String;->valueOf(I)Ljava/lang/String;

    .line 177
    .line 178
    .line 179
    move-result-object v2

    .line 180
    filled-new-array {v2}, [Ljava/lang/String;

    .line 181
    .line 182
    .line 183
    move-result-object v2

    .line 184
    invoke-static {v13, v10, v2}, Lrea;->b(Ljava/lang/String;Lrdz;[Ljava/lang/String;)Laalq;

    .line 185
    .line 186
    .line 187
    move-result-object v2

    .line 188
    new-instance v13, Lrea;

    .line 189
    .line 190
    invoke-direct {v13, v2}, Lrea;-><init>(Laalq;)V

    .line 191
    .line 192
    .line 193
    invoke-virtual {v14, v13}, Lwys;->h(Ljava/lang/Object;)V

    .line 194
    .line 195
    .line 196
    goto :goto_3

    .line 197
    :cond_5
    move-object/from16 v20, v2

    .line 198
    .line 199
    :goto_3
    iget v2, v15, Lzkw;->b:I

    .line 200
    .line 201
    and-int/lit8 v2, v2, 0x2

    .line 202
    .line 203
    if-eqz v2, :cond_7

    .line 204
    .line 205
    sget-object v2, Lhcz;->b:Lzla;

    .line 206
    .line 207
    iget-object v2, v2, Lzla;->c:Ljava/lang/String;

    .line 208
    .line 209
    iget v13, v15, Lzkw;->d:I

    .line 210
    .line 211
    invoke-static {v13}, Laakf;->c(I)I

    .line 212
    .line 213
    .line 214
    move-result v13

    .line 215
    if-nez v13, :cond_6

    .line 216
    .line 217
    move/from16 v13, v18

    .line 218
    .line 219
    :cond_6
    add-int/lit8 v13, v13, -0x1

    .line 220
    .line 221
    invoke-static {v13}, Ljava/lang/String;->valueOf(I)Ljava/lang/String;

    .line 222
    .line 223
    .line 224
    move-result-object v13

    .line 225
    filled-new-array {v13}, [Ljava/lang/String;

    .line 226
    .line 227
    .line 228
    move-result-object v13

    .line 229
    invoke-static {v2, v10, v13}, Lrea;->b(Ljava/lang/String;Lrdz;[Ljava/lang/String;)Laalq;

    .line 230
    .line 231
    .line 232
    move-result-object v2

    .line 233
    new-instance v13, Lrea;

    .line 234
    .line 235
    invoke-direct {v13, v2}, Lrea;-><init>(Laalq;)V

    .line 236
    .line 237
    .line 238
    invoke-virtual {v14, v13}, Lwys;->h(Ljava/lang/Object;)V

    .line 239
    .line 240
    .line 241
    :cond_7
    iget v2, v15, Lzkw;->b:I

    .line 242
    .line 243
    and-int/lit8 v2, v2, 0x4

    .line 244
    .line 245
    if-eqz v2, :cond_9

    .line 246
    .line 247
    sget-object v2, Lhcz;->b:Lzla;

    .line 248
    .line 249
    iget-object v2, v2, Lzla;->d:Ljava/lang/String;

    .line 250
    .line 251
    iget v13, v15, Lzkw;->e:I

    .line 252
    .line 253
    invoke-static {v13}, Lxqo;->b(I)Lxqo;

    .line 254
    .line 255
    .line 256
    move-result-object v13

    .line 257
    if-nez v13, :cond_8

    .line 258
    .line 259
    sget-object v13, Lxqo;->a:Lxqo;

    .line 260
    .line 261
    :cond_8
    iget v13, v13, Lxqo;->w:I

    .line 262
    .line 263
    invoke-static {v13}, Ljava/lang/String;->valueOf(I)Ljava/lang/String;

    .line 264
    .line 265
    .line 266
    move-result-object v13

    .line 267
    filled-new-array {v13}, [Ljava/lang/String;

    .line 268
    .line 269
    .line 270
    move-result-object v13

    .line 271
    invoke-static {v2, v10, v13}, Lrea;->b(Ljava/lang/String;Lrdz;[Ljava/lang/String;)Laalq;

    .line 272
    .line 273
    .line 274
    move-result-object v2

    .line 275
    new-instance v13, Lrea;

    .line 276
    .line 277
    invoke-direct {v13, v2}, Lrea;-><init>(Laalq;)V

    .line 278
    .line 279
    .line 280
    invoke-virtual {v14, v13}, Lwys;->h(Ljava/lang/Object;)V

    .line 281
    .line 282
    .line 283
    :cond_9
    iget v2, v15, Lzkw;->b:I

    .line 284
    .line 285
    and-int/lit8 v2, v2, 0x8

    .line 286
    .line 287
    if-eqz v2, :cond_b

    .line 288
    .line 289
    sget-object v2, Lhcz;->b:Lzla;

    .line 290
    .line 291
    iget-object v2, v2, Lzla;->e:Ljava/lang/String;

    .line 292
    .line 293
    iget v13, v15, Lzkw;->f:I

    .line 294
    .line 295
    invoke-static {v13}, La;->aG(I)I

    .line 296
    .line 297
    .line 298
    move-result v13

    .line 299
    if-nez v13, :cond_a

    .line 300
    .line 301
    move/from16 v13, v18

    .line 302
    .line 303
    :cond_a
    add-int/lit8 v13, v13, -0x1

    .line 304
    .line 305
    invoke-static {v13}, Ljava/lang/String;->valueOf(I)Ljava/lang/String;

    .line 306
    .line 307
    .line 308
    move-result-object v13

    .line 309
    filled-new-array {v13}, [Ljava/lang/String;

    .line 310
    .line 311
    .line 312
    move-result-object v13

    .line 313
    invoke-static {v2, v10, v13}, Lrea;->b(Ljava/lang/String;Lrdz;[Ljava/lang/String;)Laalq;

    .line 314
    .line 315
    .line 316
    move-result-object v2

    .line 317
    new-instance v13, Lrea;

    .line 318
    .line 319
    invoke-direct {v13, v2}, Lrea;-><init>(Laalq;)V

    .line 320
    .line 321
    .line 322
    invoke-virtual {v14, v13}, Lwys;->h(Ljava/lang/Object;)V

    .line 323
    .line 324
    .line 325
    :cond_b
    invoke-virtual {v14}, Lwys;->g()Lwyx;

    .line 326
    .line 327
    .line 328
    move-result-object v2

    .line 329
    invoke-virtual {v2}, Lwyx;->isEmpty()Z

    .line 330
    .line 331
    .line 332
    move-result v13

    .line 333
    if-eqz v13, :cond_c

    .line 334
    .line 335
    new-instance v9, Lrea;

    .line 336
    .line 337
    invoke-direct {v9, v11}, Lrea;-><init>(Laalq;)V

    .line 338
    .line 339
    .line 340
    goto :goto_4

    .line 341
    :cond_c
    invoke-static {}, Lrea;->a()Laalq;

    .line 342
    .line 343
    .line 344
    move-result-object v13

    .line 345
    invoke-virtual {v13, v2}, Laalq;->m(Ljava/util/Collection;)V

    .line 346
    .line 347
    .line 348
    new-instance v2, Lrea;

    .line 349
    .line 350
    invoke-direct {v2, v13}, Lrea;-><init>(Laalq;)V

    .line 351
    .line 352
    .line 353
    invoke-virtual {v12, v2}, Lwys;->h(Ljava/lang/Object;)V

    .line 354
    .line 355
    .line 356
    move/from16 v13, v19

    .line 357
    .line 358
    move-object/from16 v2, v20

    .line 359
    .line 360
    goto/16 :goto_2

    .line 361
    .line 362
    :cond_d
    move-object/from16 v20, v2

    .line 363
    .line 364
    const/16 v18, 0x1

    .line 365
    .line 366
    invoke-virtual {v12}, Lwys;->g()Lwyx;

    .line 367
    .line 368
    .line 369
    move-result-object v2

    .line 370
    invoke-virtual {v2}, Lwyx;->isEmpty()Z

    .line 371
    .line 372
    .line 373
    move-result v9

    .line 374
    if-nez v9, :cond_e

    .line 375
    .line 376
    move/from16 v9, v18

    .line 377
    .line 378
    new-array v10, v9, [Lrea;

    .line 379
    .line 380
    invoke-static {}, Lrea;->a()Laalq;

    .line 381
    .line 382
    .line 383
    move-result-object v9

    .line 384
    invoke-virtual {v9, v2}, Laalq;->o(Ljava/util/Collection;)V

    .line 385
    .line 386
    .line 387
    new-instance v2, Lrea;

    .line 388
    .line 389
    invoke-direct {v2, v9}, Lrea;-><init>(Laalq;)V

    .line 390
    .line 391
    .line 392
    aput-object v2, v10, v17

    .line 393
    .line 394
    invoke-virtual {v11, v10}, Laalq;->h([Lrea;)V

    .line 395
    .line 396
    .line 397
    :cond_e
    new-instance v9, Lrea;

    .line 398
    .line 399
    invoke-direct {v9, v11}, Lrea;-><init>(Laalq;)V

    .line 400
    .line 401
    .line 402
    :goto_4
    invoke-virtual {v5, v6, v9}, Lscn;->f(Lrdg;Lrea;)Lscx;

    .line 403
    .line 404
    .line 405
    move-result-object v2

    .line 406
    :goto_5
    :try_start_0
    invoke-interface {v2}, Lscx;->hasNext()Z

    .line 407
    .line 408
    .line 409
    move-result v6

    .line 410
    if-eqz v6, :cond_2d

    .line 411
    .line 412
    invoke-interface {v2}, Lscx;->next()Ljava/lang/Object;

    .line 413
    .line 414
    .line 415
    move-result-object v6

    .line 416
    sget-object v9, Laeiu;->a:Laeiu;

    .line 417
    .line 418
    invoke-virtual {v9}, Laaxe;->n()Laawz;

    .line 419
    .line 420
    .line 421
    move-result-object v14

    .line 422
    move-object v9, v6

    .line 423
    check-cast v9, Lscw;

    .line 424
    .line 425
    invoke-virtual {v9}, Lscw;->b()Laayi;

    .line 426
    .line 427
    .line 428
    move-result-object v9

    .line 429
    check-cast v9, Lzkz;

    .line 430
    .line 431
    const-string v10, "ExpressionPersonalizationMaterializer.java"

    .line 432
    .line 433
    iget v11, v9, Lzkz;->b:I
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_4

    .line 434
    .line 435
    const/high16 v12, 0x200000

    .line 436
    .line 437
    and-int/2addr v11, v12

    .line 438
    const-string v15, ""

    .line 439
    .line 440
    if-eqz v11, :cond_f

    .line 441
    .line 442
    :try_start_1
    iget v11, v9, Lzkz;->z:I

    .line 443
    .line 444
    if-ltz v11, :cond_f

    .line 445
    .line 446
    iget-object v12, v9, Lzkz;->A:Laaxu;

    .line 447
    .line 448
    invoke-interface {v12}, Laaxu;->size()I

    .line 449
    .line 450
    .line 451
    move-result v12

    .line 452
    if-ge v11, v12, :cond_f

    .line 453
    .line 454
    iget v11, v9, Lzkz;->z:I

    .line 455
    .line 456
    iget-object v12, v9, Lzkz;->A:Laaxu;

    .line 457
    .line 458
    invoke-interface {v12, v11}, Laaxu;->get(I)Ljava/lang/Object;

    .line 459
    .line 460
    .line 461
    move-result-object v11

    .line 462
    check-cast v11, Ljava/lang/String;
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 463
    .line 464
    goto :goto_6

    .line 465
    :cond_f
    :try_start_2
    iget v11, v9, Lzkz;->b:I
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_4

    .line 466
    .line 467
    const/high16 v12, 0x400000

    .line 468
    .line 469
    and-int/2addr v11, v12

    .line 470
    if-eqz v11, :cond_10

    .line 471
    .line 472
    :try_start_3
    iget-object v11, v9, Lzkz;->B:Ljava/lang/String;
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 473
    .line 474
    goto :goto_6

    .line 475
    :catchall_0
    move-exception v0

    .line 476
    move-object v1, v0

    .line 477
    move-object/from16 v16, v2

    .line 478
    .line 479
    goto/16 :goto_15

    .line 480
    .line 481
    :cond_10
    move-object v11, v15

    .line 482
    :goto_6
    :try_start_4
    iget-object v12, v9, Lzkz;->A:Laaxu;

    .line 483
    .line 484
    iget v13, v9, Lzkz;->z:I

    .line 485
    .line 486
    move-wide/from16 v21, v7

    .line 487
    .line 488
    move-object v8, v6

    .line 489
    int-to-long v6, v13

    .line 490
    iget-boolean v13, v1, Lzkv;->d:Z
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_4

    .line 491
    .line 492
    move-object/from16 v16, v2

    .line 493
    .line 494
    if-eqz v13, :cond_17

    .line 495
    .line 496
    :try_start_5
    invoke-static {v11}, Lhcz;->g(Ljava/lang/String;)Z

    .line 497
    .line 498
    .line 499
    move-result v13

    .line 500
    if-eqz v13, :cond_11

    .line 501
    .line 502
    sget-object v6, Lhcz;->a:Lxhg;

    .line 503
    .line 504
    invoke-virtual {v6}, Lxgw;->d()Lxhu;

    .line 505
    .line 506
    .line 507
    move-result-object v6

    .line 508
    check-cast v6, Lxhd;

    .line 509
    .line 510
    const-string v7, "com/google/android/apps/inputmethod/libs/expression/trainingcache/materializer/ExpressionPersonalizationMaterializer"

    .line 511
    .line 512
    const-string v12, "processCandidates"

    .line 513
    .line 514
    const/16 v13, 0xb2

    .line 515
    .line 516
    invoke-interface {v6, v7, v12, v13, v10}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 517
    .line 518
    .line 519
    move-result-object v6

    .line 520
    check-cast v6, Lxhd;

    .line 521
    .line 522
    const-string v7, "Skipping example with special selected candidate: %s, because filter_special_candidates is true."

    .line 523
    .line 524
    invoke-interface {v6, v7, v11}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 525
    .line 526
    .line 527
    move-object/from16 v27, v4

    .line 528
    .line 529
    const/4 v2, 0x0

    .line 530
    goto/16 :goto_b

    .line 531
    .line 532
    :cond_11
    new-instance v10, Ljava/util/ArrayList;

    .line 533
    .line 534
    invoke-direct {v10}, Ljava/util/ArrayList;-><init>()V

    .line 535
    .line 536
    .line 537
    const-wide/16 v23, -0x1

    .line 538
    .line 539
    move-object/from16 v27, v4

    .line 540
    .line 541
    move-wide/from16 v28, v6

    .line 542
    .line 543
    move/from16 v2, v17

    .line 544
    .line 545
    move v4, v2

    .line 546
    move v13, v4

    .line 547
    move-wide/from16 v25, v23

    .line 548
    .line 549
    :goto_7
    invoke-interface {v12}, Ljava/util/List;->size()I

    .line 550
    .line 551
    .line 552
    move-result v6

    .line 553
    if-ge v13, v6, :cond_14

    .line 554
    .line 555
    invoke-interface {v12, v13}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 556
    .line 557
    .line 558
    move-result-object v6

    .line 559
    check-cast v6, Ljava/lang/String;

    .line 560
    .line 561
    invoke-static {v6}, Lhcz;->g(Ljava/lang/String;)Z

    .line 562
    .line 563
    .line 564
    move-result v7

    .line 565
    if-nez v7, :cond_13

    .line 566
    .line 567
    invoke-interface {v10, v6}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 568
    .line 569
    .line 570
    int-to-long v6, v13

    .line 571
    cmp-long v6, v6, v28

    .line 572
    .line 573
    if-nez v6, :cond_12

    .line 574
    .line 575
    int-to-long v6, v4

    .line 576
    move-wide/from16 v25, v6

    .line 577
    .line 578
    :cond_12
    add-int/lit8 v4, v4, 0x1

    .line 579
    .line 580
    goto :goto_8

    .line 581
    :cond_13
    add-int/lit8 v2, v2, 0x1

    .line 582
    .line 583
    :goto_8
    add-int/lit8 v13, v13, 0x1

    .line 584
    .line 585
    goto :goto_7

    .line 586
    :cond_14
    cmp-long v4, v25, v23

    .line 587
    .line 588
    if-nez v4, :cond_16

    .line 589
    .line 590
    invoke-interface {v12}, Ljava/util/List;->size()I

    .line 591
    .line 592
    .line 593
    move-result v4

    .line 594
    int-to-long v6, v4

    .line 595
    cmp-long v4, v28, v6

    .line 596
    .line 597
    if-ltz v4, :cond_15

    .line 598
    .line 599
    int-to-long v6, v2

    .line 600
    sub-long v6, v28, v6

    .line 601
    .line 602
    goto :goto_9

    .line 603
    :cond_15
    move-wide/from16 v6, v28

    .line 604
    .line 605
    goto :goto_9

    .line 606
    :cond_16
    move-wide/from16 v6, v25

    .line 607
    .line 608
    :goto_9
    new-instance v2, Lhcx;

    .line 609
    .line 610
    invoke-static {v10}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 611
    .line 612
    .line 613
    move-result-object v4

    .line 614
    invoke-direct {v2, v4, v6, v7}, Lhcx;-><init>(Lwyx;J)V

    .line 615
    .line 616
    .line 617
    iget-object v12, v2, Lhcx;->a:Lwyx;

    .line 618
    .line 619
    iget-wide v6, v2, Lhcx;->b:J

    .line 620
    .line 621
    goto :goto_a

    .line 622
    :cond_17
    move-object/from16 v27, v4

    .line 623
    .line 624
    :goto_a
    new-instance v2, Lhcy;

    .line 625
    .line 626
    invoke-static {v12}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 627
    .line 628
    .line 629
    move-result-object v4

    .line 630
    invoke-direct {v2, v11, v4, v6, v7}, Lhcy;-><init>(Ljava/lang/String;Lwyx;J)V

    .line 631
    .line 632
    .line 633
    :goto_b
    if-nez v2, :cond_18

    .line 634
    .line 635
    move-object/from16 v24, v5

    .line 636
    .line 637
    move-wide/from16 v25, v21

    .line 638
    .line 639
    move-object/from16 v22, v1

    .line 640
    .line 641
    const/4 v1, 0x0

    .line 642
    goto/16 :goto_12

    .line 643
    .line 644
    :cond_18
    sget-object v4, Lhcz;->c:Lzku;

    .line 645
    .line 646
    iget-object v6, v4, Lzku;->l:Ljava/lang/String;

    .line 647
    .line 648
    move-object v7, v8

    .line 649
    check-cast v7, Lscw;

    .line 650
    .line 651
    iget-object v7, v7, Lscw;->a:Lj$/time/Instant;

    .line 652
    .line 653
    invoke-virtual {v7}, Lj$/time/Instant;->toEpochMilli()J

    .line 654
    .line 655
    .line 656
    move-result-wide v10

    .line 657
    const/4 v8, 0x1

    .line 658
    new-array v12, v8, [J

    .line 659
    .line 660
    aput-wide v10, v12, v17

    .line 661
    .line 662
    invoke-static {v14, v6, v12}, Lhcz;->j(Laawz;Ljava/lang/String;[J)V

    .line 663
    .line 664
    .line 665
    move-object/from16 v6, v27

    .line 666
    .line 667
    check-cast v6, Lscw;

    .line 668
    .line 669
    invoke-virtual {v6}, Lscw;->b()Laayi;

    .line 670
    .line 671
    .line 672
    move-result-object v6

    .line 673
    check-cast v6, Lzli;

    .line 674
    .line 675
    invoke-static {v7, v6}, Lsdb;->d(Lj$/time/Instant;Lzli;)Ljava/lang/String;

    .line 676
    .line 677
    .line 678
    move-result-object v6

    .line 679
    invoke-static {v14, v6}, Lsdb;->j(Laawz;Ljava/lang/String;)V

    .line 680
    .line 681
    .line 682
    iget-object v6, v4, Lzku;->k:Ljava/lang/String;

    .line 683
    .line 684
    iget-wide v7, v2, Lhcy;->c:J

    .line 685
    .line 686
    const/4 v10, 0x1

    .line 687
    new-array v11, v10, [J

    .line 688
    .line 689
    aput-wide v7, v11, v17

    .line 690
    .line 691
    invoke-static {v14, v6, v11}, Lhcz;->j(Laawz;Ljava/lang/String;[J)V

    .line 692
    .line 693
    .line 694
    iget-object v6, v4, Lzku;->j:Ljava/lang/String;

    .line 695
    .line 696
    iget-object v7, v2, Lhcy;->a:Ljava/lang/String;

    .line 697
    .line 698
    filled-new-array {v7}, [Ljava/lang/String;

    .line 699
    .line 700
    .line 701
    move-result-object v8

    .line 702
    invoke-static {v14, v6, v8}, Lhcz;->i(Laawz;Ljava/lang/String;[Ljava/lang/String;)V

    .line 703
    .line 704
    .line 705
    iget-object v6, v4, Lzku;->b:Ljava/lang/String;

    .line 706
    .line 707
    iget v8, v9, Lzkz;->e:I

    .line 708
    .line 709
    invoke-static {v8}, La;->aC(I)I

    .line 710
    .line 711
    .line 712
    move-result v8

    .line 713
    if-nez v8, :cond_19

    .line 714
    .line 715
    const/4 v8, 0x1

    .line 716
    :cond_19
    add-int/lit8 v8, v8, -0x1

    .line 717
    .line 718
    int-to-long v10, v8

    .line 719
    const/4 v8, 0x1

    .line 720
    new-array v12, v8, [J

    .line 721
    .line 722
    aput-wide v10, v12, v17

    .line 723
    .line 724
    invoke-static {v14, v6, v12}, Lhcz;->j(Laawz;Ljava/lang/String;[J)V

    .line 725
    .line 726
    .line 727
    iget-object v6, v4, Lzku;->c:Ljava/lang/String;

    .line 728
    .line 729
    iget v8, v9, Lzkz;->f:I

    .line 730
    .line 731
    invoke-static {v8}, Laakf;->c(I)I

    .line 732
    .line 733
    .line 734
    move-result v8

    .line 735
    if-nez v8, :cond_1a

    .line 736
    .line 737
    const/4 v8, 0x1

    .line 738
    :cond_1a
    add-int/lit8 v8, v8, -0x1

    .line 739
    .line 740
    int-to-long v10, v8

    .line 741
    const/4 v8, 0x1

    .line 742
    new-array v12, v8, [J

    .line 743
    .line 744
    aput-wide v10, v12, v17

    .line 745
    .line 746
    invoke-static {v14, v6, v12}, Lhcz;->j(Laawz;Ljava/lang/String;[J)V

    .line 747
    .line 748
    .line 749
    iget-object v6, v4, Lzku;->d:Ljava/lang/String;

    .line 750
    .line 751
    iget v8, v9, Lzkz;->g:I

    .line 752
    .line 753
    invoke-static {v8}, Lxqo;->b(I)Lxqo;

    .line 754
    .line 755
    .line 756
    move-result-object v8

    .line 757
    if-nez v8, :cond_1b

    .line 758
    .line 759
    sget-object v8, Lxqo;->a:Lxqo;

    .line 760
    .line 761
    :cond_1b
    iget v8, v8, Lxqo;->w:I

    .line 762
    .line 763
    int-to-long v10, v8

    .line 764
    const/4 v8, 0x1

    .line 765
    new-array v12, v8, [J

    .line 766
    .line 767
    aput-wide v10, v12, v17

    .line 768
    .line 769
    invoke-static {v14, v6, v12}, Lhcz;->j(Laawz;Ljava/lang/String;[J)V

    .line 770
    .line 771
    .line 772
    iget-object v6, v4, Lzku;->e:Ljava/lang/String;

    .line 773
    .line 774
    iget v8, v9, Lzkz;->h:I

    .line 775
    .line 776
    invoke-static {v8}, La;->aG(I)I

    .line 777
    .line 778
    .line 779
    move-result v8

    .line 780
    if-nez v8, :cond_1c

    .line 781
    .line 782
    const/4 v8, 0x1

    .line 783
    :cond_1c
    add-int/lit8 v8, v8, -0x1

    .line 784
    .line 785
    int-to-long v10, v8

    .line 786
    const/4 v8, 0x1

    .line 787
    new-array v12, v8, [J

    .line 788
    .line 789
    aput-wide v10, v12, v17

    .line 790
    .line 791
    invoke-static {v14, v6, v12}, Lhcz;->j(Laawz;Ljava/lang/String;[J)V

    .line 792
    .line 793
    .line 794
    iget-object v6, v4, Lzku;->f:Ljava/lang/String;

    .line 795
    .line 796
    iget v8, v9, Lzkz;->j:I

    .line 797
    .line 798
    invoke-static {v8}, Lxri;->b(I)Lxri;

    .line 799
    .line 800
    .line 801
    move-result-object v8

    .line 802
    if-nez v8, :cond_1d

    .line 803
    .line 804
    sget-object v8, Lxri;->a:Lxri;

    .line 805
    .line 806
    :cond_1d
    iget v8, v8, Lxri;->s:I

    .line 807
    .line 808
    int-to-long v10, v8

    .line 809
    const/4 v8, 0x1

    .line 810
    new-array v12, v8, [J

    .line 811
    .line 812
    aput-wide v10, v12, v17

    .line 813
    .line 814
    invoke-static {v14, v6, v12}, Lhcz;->j(Laawz;Ljava/lang/String;[J)V

    .line 815
    .line 816
    .line 817
    iget-object v6, v4, Lzku;->g:Ljava/lang/String;

    .line 818
    .line 819
    iget-object v8, v9, Lzkz;->d:Ljava/lang/String;

    .line 820
    .line 821
    filled-new-array {v8}, [Ljava/lang/String;

    .line 822
    .line 823
    .line 824
    move-result-object v8

    .line 825
    invoke-static {v14, v6, v8}, Lhcz;->i(Laawz;Ljava/lang/String;[Ljava/lang/String;)V

    .line 826
    .line 827
    .line 828
    iget-object v6, v1, Lzkv;->c:Lzkq;

    .line 829
    .line 830
    if-nez v6, :cond_1e

    .line 831
    .line 832
    sget-object v6, Lzkq;->a:Lzkq;

    .line 833
    .line 834
    :cond_1e
    iget v9, v6, Lzkq;->b:I

    .line 835
    .line 836
    iget v10, v6, Lzkq;->d:I

    .line 837
    .line 838
    iget-object v8, v6, Lzkq;->c:Laawq;

    .line 839
    .line 840
    if-nez v8, :cond_1f

    .line 841
    .line 842
    sget-object v8, Laawq;->a:Laawq;

    .line 843
    .line 844
    :cond_1f
    invoke-static {v8}, Laatr;->h(Laawq;)Lj$/time/Duration;

    .line 845
    .line 846
    .line 847
    move-result-object v11

    .line 848
    iget-object v8, v6, Lzkq;->e:Laawq;

    .line 849
    .line 850
    if-nez v8, :cond_20

    .line 851
    .line 852
    sget-object v8, Laawq;->a:Laawq;

    .line 853
    .line 854
    :cond_20
    invoke-static {v8}, Laatr;->h(Laawq;)Lj$/time/Duration;

    .line 855
    .line 856
    .line 857
    move-result-object v12

    .line 858
    move-object v8, v6

    .line 859
    new-instance v6, Lryj;

    .line 860
    .line 861
    sget-object v13, Lryt;->a:Lryt;

    .line 862
    .line 863
    move-wide/from16 v30, v21

    .line 864
    .line 865
    move-object/from16 v22, v1

    .line 866
    .line 867
    move-object/from16 v21, v7

    .line 868
    .line 869
    move-object v1, v8

    .line 870
    move-wide/from16 v7, v30

    .line 871
    .line 872
    invoke-direct/range {v6 .. v13}, Lryj;-><init>(JIILj$/time/Duration;Lj$/time/Duration;Lryt;)V

    .line 873
    .line 874
    .line 875
    sget-object v9, Lsac;->k:Lsac;

    .line 876
    .line 877
    new-instance v10, Lryk;

    .line 878
    .line 879
    invoke-direct {v10, v9, v5, v6}, Lryk;-><init>(Lrdg;Lscn;Lryj;)V
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_3

    .line 880
    .line 881
    .line 882
    :try_start_6
    iget-object v1, v1, Lzkq;->f:Ljava/lang/String;

    .line 883
    .line 884
    invoke-interface {v10}, Lryu;->hasNext()Z

    .line 885
    .line 886
    .line 887
    move-result v6

    .line 888
    if-eqz v6, :cond_27

    .line 889
    .line 890
    invoke-virtual {v10}, Lryk;->a()Lryq;

    .line 891
    .line 892
    .line 893
    move-result-object v6

    .line 894
    new-instance v9, Ljava/util/ArrayList;

    .line 895
    .line 896
    invoke-direct {v9}, Ljava/util/ArrayList;-><init>()V

    .line 897
    .line 898
    .line 899
    invoke-virtual {v1}, Ljava/lang/String;->isEmpty()Z

    .line 900
    .line 901
    .line 902
    move-result v11

    .line 903
    iget-object v6, v6, Lryq;->b:Lwyx;

    .line 904
    .line 905
    invoke-interface {v6}, Ljava/util/List;->size()I

    .line 906
    .line 907
    .line 908
    move-result v12

    .line 909
    move/from16 v13, v17

    .line 910
    .line 911
    :goto_c
    if-ge v13, v12, :cond_25

    .line 912
    .line 913
    invoke-interface {v6, v13}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 914
    .line 915
    .line 916
    move-result-object v23

    .line 917
    move-object/from16 v24, v5

    .line 918
    .line 919
    move-object/from16 v5, v23

    .line 920
    .line 921
    check-cast v5, Lryr;

    .line 922
    .line 923
    move-object/from16 v23, v6

    .line 924
    .line 925
    iget-object v6, v5, Lryr;->c:Lrys;

    .line 926
    .line 927
    move-wide/from16 v25, v7

    .line 928
    .line 929
    sget-object v7, Lrys;->a:Lrys;

    .line 930
    .line 931
    if-eq v6, v7, :cond_23

    .line 932
    .line 933
    sget-object v7, Lrys;->b:Lrys;

    .line 934
    .line 935
    if-eq v6, v7, :cond_23

    .line 936
    .line 937
    sget-object v7, Lrys;->c:Lrys;

    .line 938
    .line 939
    if-ne v6, v7, :cond_24

    .line 940
    .line 941
    if-nez v11, :cond_21

    .line 942
    .line 943
    invoke-interface {v9, v1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 944
    .line 945
    .line 946
    :cond_21
    iget-object v5, v5, Lryr;->a:Ljava/lang/String;

    .line 947
    .line 948
    invoke-virtual {v5}, Ljava/lang/String;->isEmpty()Z

    .line 949
    .line 950
    .line 951
    move-result v6

    .line 952
    if-nez v6, :cond_22

    .line 953
    .line 954
    invoke-interface {v9, v5}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 955
    .line 956
    .line 957
    :cond_22
    const/4 v11, 0x1

    .line 958
    goto :goto_d

    .line 959
    :cond_23
    iget-object v5, v5, Lryr;->a:Ljava/lang/String;

    .line 960
    .line 961
    invoke-virtual {v5}, Ljava/lang/String;->isEmpty()Z

    .line 962
    .line 963
    .line 964
    move-result v6

    .line 965
    if-nez v6, :cond_24

    .line 966
    .line 967
    invoke-interface {v9, v5}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 968
    .line 969
    .line 970
    :cond_24
    :goto_d
    add-int/lit8 v13, v13, 0x1

    .line 971
    .line 972
    move-object/from16 v6, v23

    .line 973
    .line 974
    move-object/from16 v5, v24

    .line 975
    .line 976
    move-wide/from16 v7, v25

    .line 977
    .line 978
    goto :goto_c

    .line 979
    :cond_25
    move-object/from16 v24, v5

    .line 980
    .line 981
    move-wide/from16 v25, v7

    .line 982
    .line 983
    if-nez v11, :cond_26

    .line 984
    .line 985
    invoke-interface {v9, v1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 986
    .line 987
    .line 988
    :cond_26
    invoke-static {v9}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 989
    .line 990
    .line 991
    move-result-object v1

    .line 992
    const-string v5, "\n"

    .line 993
    .line 994
    invoke-static {v5}, Lj$/util/stream/Collectors;->joining(Ljava/lang/CharSequence;)Lj$/util/stream/Collector;

    .line 995
    .line 996
    .line 997
    move-result-object v5

    .line 998
    invoke-interface {v1, v5}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 999
    .line 1000
    .line 1001
    move-result-object v1

    .line 1002
    check-cast v1, Ljava/lang/String;
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_1

    .line 1003
    .line 1004
    goto :goto_e

    .line 1005
    :cond_27
    move-object/from16 v24, v5

    .line 1006
    .line 1007
    move-wide/from16 v25, v7

    .line 1008
    .line 1009
    move-object v1, v15

    .line 1010
    :goto_e
    :try_start_7
    invoke-interface {v10}, Lryu;->close()V

    .line 1011
    .line 1012
    .line 1013
    iget-object v5, v4, Lzku;->h:Ljava/lang/String;

    .line 1014
    .line 1015
    filled-new-array {v1}, [Ljava/lang/String;

    .line 1016
    .line 1017
    .line 1018
    move-result-object v1

    .line 1019
    invoke-static {v14, v5, v1}, Lhcz;->i(Laawz;Ljava/lang/String;[Ljava/lang/String;)V

    .line 1020
    .line 1021
    .line 1022
    iget-object v1, v4, Lzku;->i:Ljava/lang/String;

    .line 1023
    .line 1024
    iget-object v2, v2, Lhcy;->b:Lwyx;

    .line 1025
    .line 1026
    invoke-static {v14, v1, v2}, Lhcz;->h(Laawz;Ljava/lang/String;Ljava/util/List;)V

    .line 1027
    .line 1028
    .line 1029
    iget v1, v0, Lhcz;->h:I

    .line 1030
    .line 1031
    const/4 v4, 0x3

    .line 1032
    if-ne v1, v4, :cond_2b

    .line 1033
    .line 1034
    invoke-static/range {v21 .. v21}, Lhcg;->a(Ljava/lang/String;)Lhcf;

    .line 1035
    .line 1036
    .line 1037
    move-result-object v1

    .line 1038
    if-eqz v1, :cond_28

    .line 1039
    .line 1040
    invoke-static {v1}, Lhcz;->f(Lhcf;)Ljava/lang/String;

    .line 1041
    .line 1042
    .line 1043
    move-result-object v1

    .line 1044
    goto :goto_f

    .line 1045
    :cond_28
    move-object v1, v15

    .line 1046
    :goto_f
    sget-object v5, Lhcz;->d:Lzkr;

    .line 1047
    .line 1048
    iget-object v6, v5, Lzkr;->b:Ljava/lang/String;

    .line 1049
    .line 1050
    filled-new-array {v1}, [Ljava/lang/String;

    .line 1051
    .line 1052
    .line 1053
    move-result-object v1

    .line 1054
    invoke-static {v14, v6, v1}, Lhcz;->i(Laawz;Ljava/lang/String;[Ljava/lang/String;)V

    .line 1055
    .line 1056
    .line 1057
    new-instance v1, Ljava/util/ArrayList;

    .line 1058
    .line 1059
    invoke-direct {v1}, Ljava/util/ArrayList;-><init>()V

    .line 1060
    .line 1061
    .line 1062
    invoke-interface {v2}, Ljava/util/List;->size()I

    .line 1063
    .line 1064
    .line 1065
    move-result v6

    .line 1066
    move/from16 v7, v17

    .line 1067
    .line 1068
    :goto_10
    if-ge v7, v6, :cond_2a

    .line 1069
    .line 1070
    invoke-interface {v2, v7}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 1071
    .line 1072
    .line 1073
    move-result-object v8

    .line 1074
    check-cast v8, Ljava/lang/String;

    .line 1075
    .line 1076
    invoke-static {v8}, Lhcg;->a(Ljava/lang/String;)Lhcf;

    .line 1077
    .line 1078
    .line 1079
    move-result-object v8

    .line 1080
    if-eqz v8, :cond_29

    .line 1081
    .line 1082
    invoke-static {v8}, Lhcz;->f(Lhcf;)Ljava/lang/String;

    .line 1083
    .line 1084
    .line 1085
    move-result-object v8

    .line 1086
    goto :goto_11

    .line 1087
    :cond_29
    move-object v8, v15

    .line 1088
    :goto_11
    invoke-interface {v1, v8}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 1089
    .line 1090
    .line 1091
    add-int/lit8 v7, v7, 0x1

    .line 1092
    .line 1093
    goto :goto_10

    .line 1094
    :cond_2a
    iget-object v2, v5, Lzkr;->c:Ljava/lang/String;

    .line 1095
    .line 1096
    invoke-static {v14, v2, v1}, Lhcz;->h(Laawz;Ljava/lang/String;Ljava/util/List;)V

    .line 1097
    .line 1098
    .line 1099
    :cond_2b
    sget-object v1, Laeip;->a:Laeip;

    .line 1100
    .line 1101
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 1102
    .line 1103
    .line 1104
    move-result-object v1

    .line 1105
    invoke-virtual {v1}, Laawz;->O()V

    .line 1106
    .line 1107
    .line 1108
    iget-object v2, v1, Laawz;->b:Laaxe;

    .line 1109
    .line 1110
    check-cast v2, Laeip;

    .line 1111
    .line 1112
    invoke-virtual {v14}, Laawz;->J()Laaxe;

    .line 1113
    .line 1114
    .line 1115
    move-result-object v5

    .line 1116
    check-cast v5, Laeiu;

    .line 1117
    .line 1118
    invoke-static {v5}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1119
    .line 1120
    .line 1121
    iput-object v5, v2, Laeip;->c:Laeiu;

    .line 1122
    .line 1123
    iget v5, v2, Laeip;->b:I

    .line 1124
    .line 1125
    const/16 v18, 0x1

    .line 1126
    .line 1127
    or-int/lit8 v5, v5, 0x1

    .line 1128
    .line 1129
    iput v5, v2, Laeip;->b:I

    .line 1130
    .line 1131
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 1132
    .line 1133
    .line 1134
    move-result-object v1

    .line 1135
    check-cast v1, Laeip;

    .line 1136
    .line 1137
    :goto_12
    if-eqz v1, :cond_2c

    .line 1138
    .line 1139
    new-instance v2, Lryf;

    .line 1140
    .line 1141
    invoke-virtual {v1}, Laavp;->j()[B

    .line 1142
    .line 1143
    .line 1144
    move-result-object v1

    .line 1145
    const/4 v5, 0x0

    .line 1146
    invoke-direct {v2, v5, v1}, Lryf;-><init>([B[B)V

    .line 1147
    .line 1148
    .line 1149
    invoke-interface {v3, v2}, Ljava/util/List;->add(Ljava/lang/Object;)Z
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_3

    .line 1150
    .line 1151
    .line 1152
    :cond_2c
    move-object/from16 v2, v16

    .line 1153
    .line 1154
    move-object/from16 v1, v22

    .line 1155
    .line 1156
    move-object/from16 v5, v24

    .line 1157
    .line 1158
    move-wide/from16 v7, v25

    .line 1159
    .line 1160
    move-object/from16 v4, v27

    .line 1161
    .line 1162
    goto/16 :goto_5

    .line 1163
    .line 1164
    :catchall_1
    move-exception v0

    .line 1165
    move-object v1, v0

    .line 1166
    :try_start_8
    invoke-interface {v10}, Lryu;->close()V
    :try_end_8
    .catchall {:try_start_8 .. :try_end_8} :catchall_2

    .line 1167
    .line 1168
    .line 1169
    goto :goto_13

    .line 1170
    :catchall_2
    move-exception v0

    .line 1171
    :try_start_9
    invoke-virtual {v1, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 1172
    .line 1173
    .line 1174
    :goto_13
    throw v1
    :try_end_9
    .catchall {:try_start_9 .. :try_end_9} :catchall_3

    .line 1175
    :catchall_3
    move-exception v0

    .line 1176
    goto :goto_14

    .line 1177
    :cond_2d
    move-object/from16 v22, v1

    .line 1178
    .line 1179
    move-object/from16 v16, v2

    .line 1180
    .line 1181
    invoke-interface/range {v16 .. v16}, Lscx;->close()V

    .line 1182
    .line 1183
    .line 1184
    invoke-interface {v3}, Ljava/util/List;->isEmpty()Z

    .line 1185
    .line 1186
    .line 1187
    move-result v1

    .line 1188
    if-eqz v1, :cond_2e

    .line 1189
    .line 1190
    move-object/from16 v2, v20

    .line 1191
    .line 1192
    move-object/from16 v1, v22

    .line 1193
    .line 1194
    goto/16 :goto_0

    .line 1195
    .line 1196
    :catchall_4
    move-exception v0

    .line 1197
    move-object/from16 v16, v2

    .line 1198
    .line 1199
    :goto_14
    move-object v1, v0

    .line 1200
    :goto_15
    :try_start_a
    invoke-interface/range {v16 .. v16}, Lscx;->close()V
    :try_end_a
    .catchall {:try_start_a .. :try_end_a} :catchall_5

    .line 1201
    .line 1202
    .line 1203
    goto :goto_16

    .line 1204
    :catchall_5
    move-exception v0

    .line 1205
    invoke-virtual {v1, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 1206
    .line 1207
    .line 1208
    :goto_16
    throw v1

    .line 1209
    :cond_2e
    invoke-static {v3}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 1210
    .line 1211
    .line 1212
    move-result-object v0

    .line 1213
    goto :goto_17

    .line 1214
    :cond_2f
    sget-object v0, Lxed;->a:Lwyx;

    .line 1215
    .line 1216
    :goto_17
    return-object v0
.end method

.method public final b(I)V
    .locals 0

    .line 1
    return-void
.end method

.method public final c(Ljava/lang/String;[B[B)V
    .locals 1

    .line 1
    invoke-virtual {p1}, Ljava/lang/String;->hashCode()I

    .line 2
    .line 3
    .line 4
    move-result p3

    .line 5
    const v0, -0x361c868f

    .line 6
    .line 7
    .line 8
    if-eq p3, v0, :cond_0

    .line 9
    .line 10
    const v0, 0x728bbc59

    .line 11
    .line 12
    .line 13
    if-ne p3, v0, :cond_1

    .line 14
    .line 15
    const-string p3, "/expression/p13n/gif"

    .line 16
    .line 17
    invoke-virtual {p1, p3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 18
    .line 19
    .line 20
    move-result p1

    .line 21
    if-eqz p1, :cond_1

    .line 22
    .line 23
    const/4 p1, 0x2

    .line 24
    goto :goto_0

    .line 25
    :cond_0
    const-string p3, "/expression/p13n/ek"

    .line 26
    .line 27
    invoke-virtual {p1, p3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 28
    .line 29
    .line 30
    move-result p1

    .line 31
    if-eqz p1, :cond_1

    .line 32
    .line 33
    const/4 p1, 0x3

    .line 34
    goto :goto_0

    .line 35
    :cond_1
    const/4 p1, 0x1

    .line 36
    :goto_0
    iput p1, p0, Lhcz;->h:I

    .line 37
    .line 38
    :try_start_0
    invoke-static {}, Laawt;->a()Laawt;

    .line 39
    .line 40
    .line 41
    move-result-object p1

    .line 42
    sget-object p3, Laavs;->a:Laavs;

    .line 43
    .line 44
    invoke-static {p3, p2, p1}, Laaxe;->x(Laaxe;[BLaawt;)Laaxe;

    .line 45
    .line 46
    .line 47
    move-result-object p1

    .line 48
    check-cast p1, Laavs;

    .line 49
    .line 50
    iget-object p1, p1, Laavs;->c:Laawg;

    .line 51
    .line 52
    invoke-static {}, Laawt;->a()Laawt;

    .line 53
    .line 54
    .line 55
    move-result-object p2

    .line 56
    sget-object p3, Lzkv;->a:Lzkv;

    .line 57
    .line 58
    invoke-static {p3, p1, p2}, Laaxe;->v(Laaxe;Laawg;Laawt;)Laaxe;

    .line 59
    .line 60
    .line 61
    move-result-object p1

    .line 62
    check-cast p1, Lzkv;
    :try_end_0
    .catch Laaya; {:try_start_0 .. :try_end_0} :catch_0

    .line 63
    .line 64
    iput-object p1, p0, Lhcz;->f:Lzkv;

    .line 65
    .line 66
    if-eqz p1, :cond_4

    .line 67
    .line 68
    iget-object p2, p0, Lhcz;->i:Lscn;

    .line 69
    .line 70
    sget-object p3, Lsac;->k:Lsac;

    .line 71
    .line 72
    iget-object p1, p1, Lzkv;->b:Lzkx;

    .line 73
    .line 74
    if-nez p1, :cond_2

    .line 75
    .line 76
    sget-object p1, Lzkx;->a:Lzkx;

    .line 77
    .line 78
    :cond_2
    iget-object p1, p1, Lzkx;->b:Lznh;

    .line 79
    .line 80
    if-nez p1, :cond_3

    .line 81
    .line 82
    sget-object p1, Lznh;->a:Lznh;

    .line 83
    .line 84
    :cond_3
    iget-object v0, p0, Lhcz;->e:Lsda;

    .line 85
    .line 86
    invoke-virtual {p2, p3, p1, v0}, Lscn;->n(Lrdg;Laayi;Lscd;)Lscx;

    .line 87
    .line 88
    .line 89
    move-result-object p1

    .line 90
    iput-object p1, p0, Lhcz;->g:Lscx;

    .line 91
    .line 92
    :cond_4
    return-void

    .line 93
    :catch_0
    move-exception p0

    .line 94
    new-instance p1, Ljava/lang/IllegalArgumentException;

    .line 95
    .line 96
    const-string p2, "Failed to parse criteria"

    .line 97
    .line 98
    invoke-direct {p1, p2, p0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 99
    .line 100
    .line 101
    throw p1
.end method

.method public final close()V
    .locals 1

    .line 1
    iget-object v0, p0, Lhcz;->g:Lscx;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-interface {v0}, Lscx;->close()V

    .line 6
    .line 7
    .line 8
    const/4 v0, 0x0

    .line 9
    iput-object v0, p0, Lhcz;->g:Lscx;

    .line 10
    .line 11
    :cond_0
    return-void
.end method

.method public final d()Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method

.method public final synthetic e(Ljava/lang/String;[B[BLsbo;)V
    .locals 0

    .line 1
    invoke-interface {p0, p1, p2, p3}, Lryg;->c(Ljava/lang/String;[B[B)V

    .line 2
    .line 3
    .line 4
    return-void
.end method
