.class public final Lcyp;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Ldbg;

.field public final b:Landroid/content/Context;

.field public final c:Ljava/lang/String;

.field public final d:Lcvf;

.field public final e:Landroidx/work/impl/WorkDatabase;

.field public final f:Ldbh;

.field public final g:Ldam;

.field public final h:Ljava/lang/String;

.field public final i:Ljava/util/List;

.field public final j:Ljava/util/List;

.field public final k:Laddu;

.field public final l:Lvet;

.field private final m:Ldai;

.field private final n:Ljava/util/List;


# direct methods
.method public constructor <init>(Luww;)V
    .locals 8

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iget-object v0, p1, Luww;->b:Ljava/lang/Object;

    .line 5
    .line 6
    check-cast v0, Ldbg;

    .line 7
    .line 8
    iput-object v0, p0, Lcyp;->a:Ldbg;

    .line 9
    .line 10
    iget-object v1, p1, Luww;->d:Ljava/lang/Object;

    .line 11
    .line 12
    check-cast v1, Landroid/content/Context;

    .line 13
    .line 14
    iput-object v1, p0, Lcyp;->b:Landroid/content/Context;

    .line 15
    .line 16
    iget-object v1, v0, Ldbg;->b:Ljava/lang/String;

    .line 17
    .line 18
    iput-object v1, p0, Lcyp;->c:Ljava/lang/String;

    .line 19
    .line 20
    iget-object v2, p1, Luww;->g:Ljava/lang/Object;

    .line 21
    .line 22
    check-cast v2, Lvet;

    .line 23
    .line 24
    iput-object v2, p0, Lcyp;->l:Lvet;

    .line 25
    .line 26
    iget-object v2, p1, Luww;->f:Ljava/lang/Object;

    .line 27
    .line 28
    check-cast v2, Lcvf;

    .line 29
    .line 30
    iput-object v2, p0, Lcyp;->d:Lcvf;

    .line 31
    .line 32
    iget-object v2, p1, Luww;->e:Ljava/lang/Object;

    .line 33
    .line 34
    iput-object v2, p0, Lcyp;->m:Ldai;

    .line 35
    .line 36
    iget-object v2, p1, Luww;->c:Ljava/lang/Object;

    .line 37
    .line 38
    check-cast v2, Landroidx/work/impl/WorkDatabase;

    .line 39
    .line 40
    iput-object v2, p0, Lcyp;->e:Landroidx/work/impl/WorkDatabase;

    .line 41
    .line 42
    invoke-virtual {v2}, Landroidx/work/impl/WorkDatabase;->E()Ldbh;

    .line 43
    .line 44
    .line 45
    move-result-object v3

    .line 46
    iput-object v3, p0, Lcyp;->f:Ldbh;

    .line 47
    .line 48
    invoke-virtual {v2}, Landroidx/work/impl/WorkDatabase;->z()Ldam;

    .line 49
    .line 50
    .line 51
    move-result-object v2

    .line 52
    iput-object v2, p0, Lcyp;->g:Ldam;

    .line 53
    .line 54
    iget-object v2, p1, Luww;->a:Ljava/lang/Object;

    .line 55
    .line 56
    iput-object v2, p0, Lcyp;->n:Ljava/util/List;

    .line 57
    .line 58
    iget-object p1, v0, Ldbg;->d:Ljava/lang/String;

    .line 59
    .line 60
    const/4 v6, 0x0

    .line 61
    const/16 v7, 0x3e

    .line 62
    .line 63
    const-string v3, ","

    .line 64
    .line 65
    const/4 v4, 0x0

    .line 66
    const/4 v5, 0x0

    .line 67
    invoke-static/range {v2 .. v7}, Lzws;->br(Ljava/lang/Iterable;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Lacxs;I)Ljava/lang/String;

    .line 68
    .line 69
    .line 70
    move-result-object v0

    .line 71
    new-instance v2, Ljava/lang/StringBuilder;

    .line 72
    .line 73
    const-string v3, "Work [ id="

    .line 74
    .line 75
    invoke-direct {v2, v3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 76
    .line 77
    .line 78
    invoke-virtual {v2, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 79
    .line 80
    .line 81
    const-string v1, ", class="

    .line 82
    .line 83
    invoke-virtual {v2, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 84
    .line 85
    .line 86
    invoke-virtual {v2, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 87
    .line 88
    .line 89
    const-string p1, ", tags={ "

    .line 90
    .line 91
    invoke-virtual {v2, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 92
    .line 93
    .line 94
    invoke-virtual {v2, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 95
    .line 96
    .line 97
    const-string p1, " } ]"

    .line 98
    .line 99
    invoke-virtual {v2, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 100
    .line 101
    .line 102
    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 103
    .line 104
    .line 105
    move-result-object p1

    .line 106
    iput-object p1, p0, Lcyp;->h:Ljava/lang/String;

    .line 107
    .line 108
    new-instance p1, Laddu;

    .line 109
    .line 110
    const/4 v0, 0x0

    .line 111
    invoke-direct {p1, v0}, Laddu;-><init>(Ladds;)V

    .line 112
    .line 113
    .line 114
    iput-object p1, p0, Lcyp;->k:Laddu;

    .line 115
    .line 116
    new-instance p1, Ljava/util/ArrayList;

    .line 117
    .line 118
    invoke-direct {p1}, Ljava/util/ArrayList;-><init>()V

    .line 119
    .line 120
    .line 121
    iput-object p1, p0, Lcyp;->i:Ljava/util/List;

    .line 122
    .line 123
    new-instance p1, Ljava/util/ArrayList;

    .line 124
    .line 125
    invoke-direct {p1}, Ljava/util/ArrayList;-><init>()V

    .line 126
    .line 127
    .line 128
    iput-object p1, p0, Lcyp;->j:Ljava/util/List;

    .line 129
    .line 130
    return-void
.end method


# virtual methods
.method public final a()Ldaz;
    .locals 0

    .line 1
    iget-object p0, p0, Lcyp;->a:Ldbg;

    .line 2
    .line 3
    invoke-static {p0}, Lbou;->S(Ldbg;)Ldaz;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final b(Lacvx;)Ljava/lang/Object;
    .locals 19

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    move-object/from16 v0, p1

    .line 4
    .line 5
    instance-of v2, v0, Lcyo;

    .line 6
    .line 7
    if-eqz v2, :cond_0

    .line 8
    .line 9
    move-object v2, v0

    .line 10
    check-cast v2, Lcyo;

    .line 11
    .line 12
    iget v3, v2, Lcyo;->c:I

    .line 13
    .line 14
    const/high16 v4, -0x80000000

    .line 15
    .line 16
    and-int v5, v3, v4

    .line 17
    .line 18
    if-eqz v5, :cond_0

    .line 19
    .line 20
    sub-int/2addr v3, v4

    .line 21
    iput v3, v2, Lcyo;->c:I

    .line 22
    .line 23
    goto :goto_0

    .line 24
    :cond_0
    new-instance v2, Lcyo;

    .line 25
    .line 26
    invoke-direct {v2, v1, v0}, Lcyo;-><init>(Lcyp;Lacvx;)V

    .line 27
    .line 28
    .line 29
    :goto_0
    move-object v6, v2

    .line 30
    iget-object v0, v6, Lcyo;->a:Ljava/lang/Object;

    .line 31
    .line 32
    sget-object v7, Lacwf;->a:Lacwf;

    .line 33
    .line 34
    iget v2, v6, Lcyo;->c:I

    .line 35
    .line 36
    const/4 v8, 0x1

    .line 37
    if-eqz v2, :cond_2

    .line 38
    .line 39
    if-ne v2, v8, :cond_1

    .line 40
    .line 41
    :try_start_0
    invoke-static {v0}, Lacsp;->P(Ljava/lang/Object;)V
    :try_end_0
    .catch Ljava/util/concurrent/CancellationException; {:try_start_0 .. :try_end_0} :catch_1
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 42
    .line 43
    .line 44
    goto/16 :goto_3

    .line 45
    .line 46
    :cond_1
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 47
    .line 48
    const-string v1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 49
    .line 50
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 51
    .line 52
    .line 53
    throw v0

    .line 54
    :cond_2
    invoke-static {v0}, Lacsp;->P(Ljava/lang/Object;)V

    .line 55
    .line 56
    .line 57
    iget-object v0, v1, Lcyp;->a:Ldbg;

    .line 58
    .line 59
    invoke-static {}, Lcii;->y()Z

    .line 60
    .line 61
    .line 62
    move-result v2

    .line 63
    iget-object v3, v0, Ldbg;->w:Ljava/lang/String;

    .line 64
    .line 65
    if-eqz v2, :cond_3

    .line 66
    .line 67
    if-eqz v3, :cond_3

    .line 68
    .line 69
    invoke-virtual {v0}, Ldbg;->hashCode()I

    .line 70
    .line 71
    .line 72
    move-result v4

    .line 73
    invoke-static {v3, v4}, Lcii;->u(Ljava/lang/String;I)V

    .line 74
    .line 75
    .line 76
    :cond_3
    iget-object v4, v1, Lcyp;->e:Landroidx/work/impl/WorkDatabase;

    .line 77
    .line 78
    new-instance v5, Lcyj;

    .line 79
    .line 80
    invoke-direct {v5, v1, v8}, Lcyj;-><init>(Ljava/lang/Object;I)V

    .line 81
    .line 82
    .line 83
    invoke-virtual {v4, v5}, Lcig;->f(Ljava/util/concurrent/Callable;)Ljava/lang/Object;

    .line 84
    .line 85
    .line 86
    move-result-object v4

    .line 87
    check-cast v4, Ljava/lang/Boolean;

    .line 88
    .line 89
    invoke-virtual {v4}, Ljava/lang/Boolean;->booleanValue()Z

    .line 90
    .line 91
    .line 92
    move-result v4

    .line 93
    if-nez v4, :cond_d

    .line 94
    .line 95
    invoke-virtual {v0}, Ldbg;->e()Z

    .line 96
    .line 97
    .line 98
    move-result v4

    .line 99
    const/4 v5, 0x0

    .line 100
    if-eqz v4, :cond_4

    .line 101
    .line 102
    iget-object v0, v0, Ldbg;->f:Lcvl;

    .line 103
    .line 104
    goto/16 :goto_2

    .line 105
    .line 106
    :cond_4
    iget-object v4, v0, Ldbg;->e:Ljava/lang/String;

    .line 107
    .line 108
    const-string v0, "className"

    .line 109
    .line 110
    if-nez v4, :cond_5

    .line 111
    .line 112
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 113
    .line 114
    .line 115
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 116
    .line 117
    .line 118
    :cond_5
    sget-object v9, Lcvs;->a:Ljava/lang/String;

    .line 119
    .line 120
    if-nez v4, :cond_6

    .line 121
    .line 122
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 123
    .line 124
    .line 125
    :cond_6
    const/4 v9, 0x0

    .line 126
    :try_start_1
    invoke-static {v4}, Ljava/lang/Class;->forName(Ljava/lang/String;)Ljava/lang/Class;

    .line 127
    .line 128
    .line 129
    move-result-object v0

    .line 130
    invoke-virtual {v0, v9}, Ljava/lang/Class;->getDeclaredConstructor([Ljava/lang/Class;)Ljava/lang/reflect/Constructor;

    .line 131
    .line 132
    .line 133
    move-result-object v0

    .line 134
    invoke-virtual {v0, v9}, Ljava/lang/reflect/Constructor;->newInstance([Ljava/lang/Object;)Ljava/lang/Object;

    .line 135
    .line 136
    .line 137
    move-result-object v0

    .line 138
    const-string v10, "null cannot be cast to non-null type androidx.work.InputMerger"

    .line 139
    .line 140
    if-nez v0, :cond_7

    .line 141
    .line 142
    invoke-static {v10}, Lacyo;->h(Ljava/lang/String;)V

    .line 143
    .line 144
    .line 145
    :cond_7
    check-cast v0, Lcvr;
    :try_end_1
    .catch Ljava/lang/Exception; {:try_start_1 .. :try_end_1} :catch_0

    .line 146
    .line 147
    move-object v9, v0

    .line 148
    goto :goto_1

    .line 149
    :catch_0
    move-exception v0

    .line 150
    invoke-static {}, Lcvy;->b()V

    .line 151
    .line 152
    .line 153
    invoke-static {v4}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 154
    .line 155
    .line 156
    move-result-object v4

    .line 157
    sget-object v10, Lcvs;->a:Ljava/lang/String;

    .line 158
    .line 159
    const-string v11, "Trouble instantiating "

    .line 160
    .line 161
    invoke-virtual {v11, v4}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 162
    .line 163
    .line 164
    move-result-object v4

    .line 165
    invoke-static {v10, v4, v0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 166
    .line 167
    .line 168
    :goto_1
    if-nez v9, :cond_8

    .line 169
    .line 170
    sget-object v0, Lcyr;->a:Ljava/lang/String;

    .line 171
    .line 172
    invoke-static {}, Lcvy;->b()V

    .line 173
    .line 174
    .line 175
    iget-object v1, v1, Lcyp;->a:Ldbg;

    .line 176
    .line 177
    iget-object v1, v1, Ldbg;->e:Ljava/lang/String;

    .line 178
    .line 179
    invoke-static {v1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 180
    .line 181
    .line 182
    move-result-object v1

    .line 183
    const-string v2, "Could not create Input Merger "

    .line 184
    .line 185
    invoke-virtual {v2, v1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 186
    .line 187
    .line 188
    move-result-object v1

    .line 189
    invoke-static {v0, v1}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 190
    .line 191
    .line 192
    new-instance v7, Lcyn;

    .line 193
    .line 194
    invoke-direct {v7, v5}, Lcyn;-><init>(Z)V

    .line 195
    .line 196
    .line 197
    return-object v7

    .line 198
    :cond_8
    iget-object v0, v1, Lcyp;->a:Ldbg;

    .line 199
    .line 200
    iget-object v0, v0, Ldbg;->f:Lcvl;

    .line 201
    .line 202
    invoke-static {v0}, Ljava/util/Collections;->singletonList(Ljava/lang/Object;)Ljava/util/List;

    .line 203
    .line 204
    .line 205
    move-result-object v0

    .line 206
    const-string v4, "singletonList(...)"

    .line 207
    .line 208
    invoke-static {v0, v4}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 209
    .line 210
    .line 211
    iget-object v4, v1, Lcyp;->f:Ldbh;

    .line 212
    .line 213
    iget-object v10, v1, Lcyp;->c:Ljava/lang/String;

    .line 214
    .line 215
    invoke-interface {v4, v10}, Ldbh;->e(Ljava/lang/String;)Ljava/util/List;

    .line 216
    .line 217
    .line 218
    move-result-object v4

    .line 219
    invoke-static {v0, v4}, Lzws;->aW(Ljava/util/Collection;Ljava/lang/Iterable;)Ljava/util/List;

    .line 220
    .line 221
    .line 222
    move-result-object v0

    .line 223
    invoke-virtual {v9, v0}, Lcvr;->a(Ljava/util/List;)Lcvl;

    .line 224
    .line 225
    .line 226
    move-result-object v0

    .line 227
    :goto_2
    move-object v11, v0

    .line 228
    iget-object v0, v1, Lcyp;->c:Ljava/lang/String;

    .line 229
    .line 230
    iget-object v12, v1, Lcyp;->n:Ljava/util/List;

    .line 231
    .line 232
    iget-object v4, v1, Lcyp;->a:Ldbg;

    .line 233
    .line 234
    iget-object v9, v1, Lcyp;->d:Lcvf;

    .line 235
    .line 236
    iget-object v10, v1, Lcyp;->l:Lvet;

    .line 237
    .line 238
    new-instance v13, Landroidx/work/WorkerParameters;

    .line 239
    .line 240
    invoke-static {v0}, Ljava/util/UUID;->fromString(Ljava/lang/String;)Ljava/util/UUID;

    .line 241
    .line 242
    .line 243
    move-result-object v0

    .line 244
    move-object v14, v13

    .line 245
    iget v13, v4, Ldbg;->l:I

    .line 246
    .line 247
    sget v15, Ldco;->a:I

    .line 248
    .line 249
    iget-object v15, v1, Lcyp;->e:Landroidx/work/impl/WorkDatabase;

    .line 250
    .line 251
    iget-object v5, v1, Lcyp;->m:Ldai;

    .line 252
    .line 253
    new-instance v8, Ldcn;

    .line 254
    .line 255
    invoke-direct {v8, v15, v5, v10}, Ldcn;-><init>(Landroidx/work/impl/WorkDatabase;Ldai;Lvet;)V

    .line 256
    .line 257
    .line 258
    iget-object v5, v9, Lcvf;->d:Lcwl;

    .line 259
    .line 260
    move-object v15, v14

    .line 261
    iget-object v14, v9, Lcvf;->a:Ljava/util/concurrent/Executor;

    .line 262
    .line 263
    iget-object v9, v9, Lcvf;->b:Lacwc;

    .line 264
    .line 265
    move-object/from16 v16, v15

    .line 266
    .line 267
    move-object v15, v9

    .line 268
    move-object/from16 v9, v16

    .line 269
    .line 270
    move-object/from16 v17, v5

    .line 271
    .line 272
    move-object/from16 v18, v8

    .line 273
    .line 274
    move-object/from16 v16, v10

    .line 275
    .line 276
    move-object v10, v0

    .line 277
    invoke-direct/range {v9 .. v18}, Landroidx/work/WorkerParameters;-><init>(Ljava/util/UUID;Lcvl;Ljava/util/Collection;ILjava/util/concurrent/Executor;Lacwc;Lvet;Lcwl;Lcvq;)V

    .line 278
    .line 279
    .line 280
    move-object v14, v9

    .line 281
    move-object/from16 v0, v17

    .line 282
    .line 283
    :try_start_2
    iget-object v5, v1, Lcyp;->b:Landroid/content/Context;

    .line 284
    .line 285
    iget-object v4, v4, Ldbg;->d:Ljava/lang/String;

    .line 286
    .line 287
    invoke-virtual {v0, v5, v4, v14}, Lcwl;->b(Landroid/content/Context;Ljava/lang/String;Landroidx/work/WorkerParameters;)Lcvx;

    .line 288
    .line 289
    .line 290
    move-result-object v0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 291
    const/4 v4, 0x1

    .line 292
    iput-boolean v4, v0, Lcvx;->c:Z

    .line 293
    .line 294
    invoke-interface {v6}, Lacvx;->dm()Lacwc;

    .line 295
    .line 296
    .line 297
    move-result-object v4

    .line 298
    sget-object v5, Ladds;->d:Lcin;

    .line 299
    .line 300
    invoke-interface {v4, v5}, Lacwc;->get(Lacwb;)Lacwa;

    .line 301
    .line 302
    .line 303
    move-result-object v4

    .line 304
    if-nez v4, :cond_9

    .line 305
    .line 306
    invoke-static {}, Lacyo;->g()V

    .line 307
    .line 308
    .line 309
    :cond_9
    check-cast v4, Ladds;

    .line 310
    .line 311
    new-instance v5, Lcyi;

    .line 312
    .line 313
    invoke-direct {v5, v0, v2, v3, v1}, Lcyi;-><init>(Lcvx;ZLjava/lang/String;Lcyp;)V

    .line 314
    .line 315
    .line 316
    invoke-interface {v4, v5}, Ladds;->z(Lacxs;)V

    .line 317
    .line 318
    .line 319
    iget-object v2, v1, Lcyp;->e:Landroidx/work/impl/WorkDatabase;

    .line 320
    .line 321
    new-instance v3, Lcyj;

    .line 322
    .line 323
    const/4 v5, 0x0

    .line 324
    invoke-direct {v3, v1, v5}, Lcyj;-><init>(Ljava/lang/Object;I)V

    .line 325
    .line 326
    .line 327
    invoke-virtual {v2, v3}, Lcig;->f(Ljava/util/concurrent/Callable;)Ljava/lang/Object;

    .line 328
    .line 329
    .line 330
    move-result-object v2

    .line 331
    const-string v3, "runInTransaction(...)"

    .line 332
    .line 333
    invoke-static {v2, v3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 334
    .line 335
    .line 336
    check-cast v2, Ljava/lang/Boolean;

    .line 337
    .line 338
    invoke-virtual {v2}, Ljava/lang/Boolean;->booleanValue()Z

    .line 339
    .line 340
    .line 341
    move-result v2

    .line 342
    if-eqz v2, :cond_a

    .line 343
    .line 344
    invoke-interface {v4}, Ladds;->v()Z

    .line 345
    .line 346
    .line 347
    move-result v2

    .line 348
    if-eqz v2, :cond_b

    .line 349
    .line 350
    :cond_a
    const/4 v8, 0x1

    .line 351
    goto :goto_4

    .line 352
    :cond_b
    iget-object v3, v14, Landroidx/work/WorkerParameters;->g:Lcvq;

    .line 353
    .line 354
    iget-object v2, v1, Lcyp;->l:Lvet;

    .line 355
    .line 356
    iget-object v2, v2, Lvet;->c:Ljava/lang/Object;

    .line 357
    .line 358
    const-string v4, "getMainThreadExecutor(...)"

    .line 359
    .line 360
    invoke-static {v2, v4}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 361
    .line 362
    .line 363
    invoke-static {v2}, Lacyo;->aN(Ljava/util/concurrent/Executor;)Ladcf;

    .line 364
    .line 365
    .line 366
    move-result-object v8

    .line 367
    move-object v2, v0

    .line 368
    :try_start_3
    new-instance v0, Lbta;

    .line 369
    .line 370
    const/4 v4, 0x0

    .line 371
    const/4 v5, 0x2

    .line 372
    invoke-direct/range {v0 .. v5}, Lbta;-><init>(Lcyp;Lcvx;Lcvq;Lacvx;I)V

    .line 373
    .line 374
    .line 375
    const/4 v4, 0x1

    .line 376
    iput v4, v6, Lcyo;->c:I

    .line 377
    .line 378
    invoke-static {v8, v0, v6}, Lacyz;->j(Lacwc;Lacxw;Lacvx;)Ljava/lang/Object;

    .line 379
    .line 380
    .line 381
    move-result-object v0

    .line 382
    if-eq v0, v7, :cond_e

    .line 383
    .line 384
    :goto_3
    check-cast v0, Lbou;

    .line 385
    .line 386
    new-instance v7, Lcyl;

    .line 387
    .line 388
    if-nez v0, :cond_c

    .line 389
    .line 390
    invoke-static {}, Lacyo;->g()V

    .line 391
    .line 392
    .line 393
    :cond_c
    invoke-direct {v7, v0}, Lcyl;-><init>(Lbou;)V
    :try_end_3
    .catch Ljava/util/concurrent/CancellationException; {:try_start_3 .. :try_end_3} :catch_1
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 394
    .line 395
    .line 396
    goto :goto_5

    .line 397
    :catchall_0
    move-exception v0

    .line 398
    sget-object v2, Lcyr;->a:Ljava/lang/String;

    .line 399
    .line 400
    invoke-static {}, Lcvy;->b()V

    .line 401
    .line 402
    .line 403
    iget-object v1, v1, Lcyp;->h:Ljava/lang/String;

    .line 404
    .line 405
    const-string v3, " failed because it threw an exception/error"

    .line 406
    .line 407
    invoke-virtual {v1, v3}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 408
    .line 409
    .line 410
    move-result-object v1

    .line 411
    invoke-static {v2, v1, v0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 412
    .line 413
    .line 414
    new-instance v7, Lcyk;

    .line 415
    .line 416
    invoke-direct {v7}, Lcyk;-><init>()V

    .line 417
    .line 418
    .line 419
    goto :goto_5

    .line 420
    :catch_1
    move-exception v0

    .line 421
    sget-object v2, Lcyr;->a:Ljava/lang/String;

    .line 422
    .line 423
    invoke-static {}, Lcvy;->b()V

    .line 424
    .line 425
    .line 426
    iget-object v1, v1, Lcyp;->h:Ljava/lang/String;

    .line 427
    .line 428
    const-string v3, " was cancelled"

    .line 429
    .line 430
    invoke-virtual {v1, v3}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 431
    .line 432
    .line 433
    move-result-object v1

    .line 434
    invoke-static {v2, v1, v0}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 435
    .line 436
    .line 437
    throw v0

    .line 438
    :catchall_1
    const/4 v5, 0x0

    .line 439
    sget-object v0, Lcyr;->a:Ljava/lang/String;

    .line 440
    .line 441
    invoke-static {}, Lcvy;->b()V

    .line 442
    .line 443
    .line 444
    iget-object v1, v1, Lcyp;->a:Ldbg;

    .line 445
    .line 446
    iget-object v1, v1, Ldbg;->d:Ljava/lang/String;

    .line 447
    .line 448
    invoke-static {v1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 449
    .line 450
    .line 451
    move-result-object v1

    .line 452
    const-string v2, "Could not create Worker "

    .line 453
    .line 454
    invoke-virtual {v2, v1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 455
    .line 456
    .line 457
    move-result-object v1

    .line 458
    invoke-static {v0, v1}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 459
    .line 460
    .line 461
    move v8, v5

    .line 462
    :cond_d
    :goto_4
    new-instance v7, Lcyn;

    .line 463
    .line 464
    invoke-direct {v7, v8}, Lcyn;-><init>(Z)V

    .line 465
    .line 466
    .line 467
    :cond_e
    :goto_5
    return-object v7
.end method

.method public final c(I)Z
    .locals 5

    .line 1
    iget-object v0, p0, Lcyp;->f:Ldbh;

    .line 2
    .line 3
    iget-object v1, p0, Lcyp;->c:Ljava/lang/String;

    .line 4
    .line 5
    invoke-interface {v0, v1}, Ldbh;->b(Ljava/lang/String;)Lcwi;

    .line 6
    .line 7
    .line 8
    move-result-object v2

    .line 9
    if-eqz v2, :cond_1

    .line 10
    .line 11
    invoke-virtual {v2}, Lcwi;->a()Z

    .line 12
    .line 13
    .line 14
    move-result v3

    .line 15
    if-nez v3, :cond_1

    .line 16
    .line 17
    iget-object v3, p0, Lcyp;->a:Ldbg;

    .line 18
    .line 19
    iget-object v3, v3, Ldbg;->x:Ljava/lang/Boolean;

    .line 20
    .line 21
    sget-object v4, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 22
    .line 23
    invoke-static {v3, v4}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 24
    .line 25
    .line 26
    move-result v3

    .line 27
    const/4 v4, 0x1

    .line 28
    if-eqz v3, :cond_0

    .line 29
    .line 30
    sget-object v0, Lcyr;->a:Ljava/lang/String;

    .line 31
    .line 32
    invoke-static {}, Lcvy;->b()V

    .line 33
    .line 34
    .line 35
    invoke-virtual {p0, p1}, Lcyp;->d(I)V

    .line 36
    .line 37
    .line 38
    goto :goto_0

    .line 39
    :cond_0
    sget-object p0, Lcyr;->a:Ljava/lang/String;

    .line 40
    .line 41
    invoke-static {}, Lcvy;->b()V

    .line 42
    .line 43
    .line 44
    invoke-static {v2}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 45
    .line 46
    .line 47
    sget-object p0, Lcwi;->a:Lcwi;

    .line 48
    .line 49
    invoke-interface {v0, p0, v1}, Ldbh;->B(Lcwi;Ljava/lang/String;)V

    .line 50
    .line 51
    .line 52
    invoke-interface {v0, v1, p1}, Ldbh;->r(Ljava/lang/String;I)V

    .line 53
    .line 54
    .line 55
    const-wide/16 p0, -0x1

    .line 56
    .line 57
    invoke-interface {v0, v1, p0, p1}, Ldbh;->x(Ljava/lang/String;J)V

    .line 58
    .line 59
    .line 60
    goto :goto_0

    .line 61
    :cond_1
    sget-object p0, Lcyr;->a:Ljava/lang/String;

    .line 62
    .line 63
    invoke-static {}, Lcvy;->b()V

    .line 64
    .line 65
    .line 66
    invoke-static {v2}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 67
    .line 68
    .line 69
    const/4 v4, 0x0

    .line 70
    :goto_0
    return v4
.end method

.method public final d(I)V
    .locals 5

    .line 1
    iget-object v0, p0, Lcyp;->f:Ldbh;

    .line 2
    .line 3
    sget-object v1, Lcwi;->a:Lcwi;

    .line 4
    .line 5
    iget-object v2, p0, Lcyp;->c:Ljava/lang/String;

    .line 6
    .line 7
    invoke-interface {v0, v1, v2}, Ldbh;->B(Lcwi;Ljava/lang/String;)V

    .line 8
    .line 9
    .line 10
    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    .line 11
    .line 12
    .line 13
    move-result-wide v3

    .line 14
    invoke-interface {v0, v2, v3, v4}, Ldbh;->p(Ljava/lang/String;J)V

    .line 15
    .line 16
    .line 17
    iget-object p0, p0, Lcyp;->a:Ldbg;

    .line 18
    .line 19
    iget p0, p0, Ldbg;->u:I

    .line 20
    .line 21
    invoke-interface {v0, v2, p0}, Ldbh;->o(Ljava/lang/String;I)V

    .line 22
    .line 23
    .line 24
    const-wide/16 v3, -0x1

    .line 25
    .line 26
    invoke-interface {v0, v2, v3, v4}, Ldbh;->x(Ljava/lang/String;J)V

    .line 27
    .line 28
    .line 29
    invoke-interface {v0, v2, p1}, Ldbh;->r(Ljava/lang/String;I)V

    .line 30
    .line 31
    .line 32
    return-void
.end method

.method public final e()V
    .locals 4

    .line 1
    iget-object v0, p0, Lcyp;->f:Ldbh;

    .line 2
    .line 3
    iget-object v1, p0, Lcyp;->c:Ljava/lang/String;

    .line 4
    .line 5
    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    .line 6
    .line 7
    .line 8
    move-result-wide v2

    .line 9
    invoke-interface {v0, v1, v2, v3}, Ldbh;->p(Ljava/lang/String;J)V

    .line 10
    .line 11
    .line 12
    sget-object v2, Lcwi;->a:Lcwi;

    .line 13
    .line 14
    invoke-interface {v0, v2, v1}, Ldbh;->B(Lcwi;Ljava/lang/String;)V

    .line 15
    .line 16
    .line 17
    invoke-interface {v0, v1}, Ldbh;->z(Ljava/lang/String;)V

    .line 18
    .line 19
    .line 20
    iget-object p0, p0, Lcyp;->a:Ldbg;

    .line 21
    .line 22
    iget p0, p0, Ldbg;->u:I

    .line 23
    .line 24
    invoke-interface {v0, v1, p0}, Ldbh;->o(Ljava/lang/String;I)V

    .line 25
    .line 26
    .line 27
    invoke-interface {v0, v1}, Ldbh;->m(Ljava/lang/String;)V

    .line 28
    .line 29
    .line 30
    const-wide/16 v2, -0x1

    .line 31
    .line 32
    invoke-interface {v0, v1, v2, v3}, Ldbh;->x(Ljava/lang/String;J)V

    .line 33
    .line 34
    .line 35
    return-void
.end method

.method public final f(Lbou;)V
    .locals 3

    .line 1
    sget-object v0, Lcyr;->a:Ljava/lang/String;

    .line 2
    .line 3
    invoke-static {}, Lcvy;->b()V

    .line 4
    .line 5
    .line 6
    const-string v1, "Worker result FAILURE for "

    .line 7
    .line 8
    iget-object v2, p0, Lcyp;->h:Ljava/lang/String;

    .line 9
    .line 10
    invoke-virtual {v1, v2}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 11
    .line 12
    .line 13
    move-result-object v1

    .line 14
    invoke-static {v0, v1}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I

    .line 15
    .line 16
    .line 17
    iget-object v0, p0, Lcyp;->a:Ldbg;

    .line 18
    .line 19
    invoke-virtual {v0}, Ldbg;->e()Z

    .line 20
    .line 21
    .line 22
    move-result v0

    .line 23
    if-eqz v0, :cond_0

    .line 24
    .line 25
    invoke-virtual {p0}, Lcyp;->e()V

    .line 26
    .line 27
    .line 28
    goto :goto_0

    .line 29
    :cond_0
    invoke-virtual {p0, p1}, Lcyp;->g(Lbou;)V

    .line 30
    .line 31
    .line 32
    :goto_0
    return-void
.end method

.method public final g(Lbou;)V
    .locals 6

    .line 1
    iget-object v0, p0, Lcyp;->c:Ljava/lang/String;

    .line 2
    .line 3
    filled-new-array {v0}, [Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    invoke-static {v1}, Lzws;->ao([Ljava/lang/Object;)Ljava/util/List;

    .line 8
    .line 9
    .line 10
    move-result-object v1

    .line 11
    iget-object v2, p0, Lcyp;->g:Ldam;

    .line 12
    .line 13
    invoke-static {v2, v0}, Lbou;->T(Ldam;Ljava/lang/String;)Ljava/util/List;

    .line 14
    .line 15
    .line 16
    move-result-object v2

    .line 17
    invoke-interface {v1, v2}, Ljava/util/List;->addAll(Ljava/util/Collection;)Z

    .line 18
    .line 19
    .line 20
    invoke-interface {v1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 21
    .line 22
    .line 23
    move-result-object v1

    .line 24
    :goto_0
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 25
    .line 26
    .line 27
    move-result v2

    .line 28
    if-eqz v2, :cond_1

    .line 29
    .line 30
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 31
    .line 32
    .line 33
    move-result-object v2

    .line 34
    check-cast v2, Ljava/lang/String;

    .line 35
    .line 36
    iget-object v3, p0, Lcyp;->f:Ldbh;

    .line 37
    .line 38
    invoke-interface {v3, v2}, Ldbh;->b(Ljava/lang/String;)Lcwi;

    .line 39
    .line 40
    .line 41
    move-result-object v4

    .line 42
    sget-object v5, Lcwi;->f:Lcwi;

    .line 43
    .line 44
    if-eq v4, v5, :cond_0

    .line 45
    .line 46
    sget-object v4, Lcwi;->d:Lcwi;

    .line 47
    .line 48
    invoke-interface {v3, v4, v2}, Ldbh;->B(Lcwi;Ljava/lang/String;)V

    .line 49
    .line 50
    .line 51
    invoke-static {v2, v0}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 52
    .line 53
    .line 54
    move-result v3

    .line 55
    if-nez v3, :cond_0

    .line 56
    .line 57
    iget-object v3, p0, Lcyp;->j:Ljava/util/List;

    .line 58
    .line 59
    invoke-interface {v3, v2}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 60
    .line 61
    .line 62
    :cond_0
    goto :goto_0

    .line 63
    :cond_1
    check-cast p1, Lcvu;

    .line 64
    .line 65
    iget-object p1, p1, Lcvu;->a:Lcvl;

    .line 66
    .line 67
    const-string v1, "getOutputData(...)"

    .line 68
    .line 69
    invoke-static {p1, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 70
    .line 71
    .line 72
    iget-object v1, p0, Lcyp;->f:Ldbh;

    .line 73
    .line 74
    iget-object p0, p0, Lcyp;->a:Ldbg;

    .line 75
    .line 76
    iget p0, p0, Ldbg;->u:I

    .line 77
    .line 78
    invoke-interface {v1, v0, p0}, Ldbh;->o(Ljava/lang/String;I)V

    .line 79
    .line 80
    .line 81
    invoke-interface {v1, v0, p1}, Ldbh;->q(Ljava/lang/String;Lcvl;)V

    .line 82
    .line 83
    .line 84
    return-void
.end method
