.class public final Lphc;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lobz;


# static fields
.field public static final a:Lxhg;

.field static final b:Lphb;


# instance fields
.field public final c:Landroid/content/Context;

.field public final d:Ljava/util/concurrent/atomic/AtomicReference;

.field public volatile e:Lphp;

.field public volatile f:Lwyx;

.field public final g:Ljava/util/WeakHashMap;

.field public final h:Lazo;

.field private final i:Lqhw;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/inputmethodentry/AdditionalImeDefCache"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lphc;->a:Lxhg;

    .line 8
    .line 9
    new-instance v0, Lphb;

    .line 10
    .line 11
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 12
    .line 13
    .line 14
    sput-object v0, Lphc;->b:Lphb;

    .line 15
    .line 16
    const-string v1, "AdditionalImeDefCache_GlobalAdditionalImeDefsLoaded"

    .line 17
    .line 18
    invoke-static {v1, v0}, Lqpg;->e(Ljava/lang/String;Lqpc;)V

    .line 19
    .line 20
    .line 21
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lqhw;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Ljava/util/concurrent/atomic/AtomicReference;

    .line 5
    .line 6
    invoke-direct {v0}, Ljava/util/concurrent/atomic/AtomicReference;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lphc;->d:Ljava/util/concurrent/atomic/AtomicReference;

    .line 10
    .line 11
    new-instance v0, Ljava/util/WeakHashMap;

    .line 12
    .line 13
    invoke-direct {v0}, Ljava/util/WeakHashMap;-><init>()V

    .line 14
    .line 15
    .line 16
    iput-object v0, p0, Lphc;->g:Ljava/util/WeakHashMap;

    .line 17
    .line 18
    new-instance v0, Lazo;

    .line 19
    .line 20
    invoke-direct {v0}, Lazo;-><init>()V

    .line 21
    .line 22
    .line 23
    iput-object v0, p0, Lphc;->h:Lazo;

    .line 24
    .line 25
    iput-object p1, p0, Lphc;->c:Landroid/content/Context;

    .line 26
    .line 27
    iput-object p2, p0, Lphc;->i:Lqhw;

    .line 28
    .line 29
    return-void
.end method

.method private final i()V
    .locals 4

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Lphc;->h:Lazo;

    .line 3
    .line 4
    invoke-virtual {v0}, Lazo;->values()Ljava/util/Collection;

    .line 5
    .line 6
    .line 7
    move-result-object v1

    .line 8
    invoke-static {v1}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 9
    .line 10
    .line 11
    move-result-object v1

    .line 12
    invoke-virtual {v0}, Lbar;->clear()V

    .line 13
    .line 14
    .line 15
    monitor-exit p0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 16
    invoke-virtual {v1}, Lwyx;->size()I

    .line 17
    .line 18
    .line 19
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 20
    .line 21
    .line 22
    move-result p0

    .line 23
    const/4 v0, 0x0

    .line 24
    move v2, v0

    .line 25
    :goto_0
    if-ge v2, p0, :cond_1

    .line 26
    .line 27
    invoke-interface {v1, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 28
    .line 29
    .line 30
    move-result-object v3

    .line 31
    check-cast v3, Lycb;

    .line 32
    .line 33
    if-eqz v3, :cond_0

    .line 34
    .line 35
    invoke-interface {v3, v0}, Lycb;->cancel(Z)Z

    .line 36
    .line 37
    .line 38
    :cond_0
    add-int/lit8 v2, v2, 0x1

    .line 39
    .line 40
    goto :goto_0

    .line 41
    :cond_1
    return-void

    .line 42
    :goto_1
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 43
    throw v0

    .line 44
    :catchall_0
    move-exception v0

    .line 45
    goto :goto_1
.end method


# virtual methods
.method public final a(Lpho;)Lwyx;
    .locals 4

    .line 1
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 2
    .line 3
    .line 4
    move-result-wide v0

    .line 5
    invoke-virtual {p0, p1}, Lphc;->b(Lpho;)Lwyx;

    .line 6
    .line 7
    .line 8
    move-result-object p1

    .line 9
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 10
    .line 11
    .line 12
    move-result-wide v2

    .line 13
    sub-long/2addr v2, v0

    .line 14
    invoke-virtual {p1}, Lwyx;->isEmpty()Z

    .line 15
    .line 16
    .line 17
    move-result v0

    .line 18
    if-nez v0, :cond_0

    .line 19
    .line 20
    sget-object v0, Lpis;->h:Lpis;

    .line 21
    .line 22
    goto :goto_0

    .line 23
    :cond_0
    sget-object v0, Lpis;->i:Lpis;

    .line 24
    .line 25
    :goto_0
    iget-object p0, p0, Lphc;->i:Lqhw;

    .line 26
    .line 27
    invoke-interface {p0, v0, v2, v3}, Lqhw;->p(Lqif;J)V

    .line 28
    .line 29
    .line 30
    return-object p1
.end method

.method public final declared-synchronized b(Lpho;)Lwyx;
    .locals 1

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Lphc;->g:Ljava/util/WeakHashMap;

    .line 3
    .line 4
    invoke-virtual {v0, p1}, Ljava/util/WeakHashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 5
    .line 6
    .line 7
    move-result-object p1

    .line 8
    check-cast p1, Lwyx;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 9
    .line 10
    if-eqz p1, :cond_0

    .line 11
    .line 12
    monitor-exit p0

    .line 13
    goto :goto_0

    .line 14
    :cond_0
    :try_start_1
    sget-object p1, Lxed;->a:Lwyx;
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 15
    .line 16
    monitor-exit p0

    .line 17
    :goto_0
    return-object p1

    .line 18
    :goto_1
    :try_start_2
    monitor-exit p0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 19
    throw p1

    .line 20
    :catchall_0
    move-exception p1

    .line 21
    goto :goto_1
.end method

.method final declared-synchronized c(Lpho;ZLyce;)Lycb;
    .locals 18

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    move-object/from16 v4, p1

    .line 4
    .line 5
    monitor-enter p0

    .line 6
    :try_start_0
    iget-object v0, v1, Lphc;->g:Ljava/util/WeakHashMap;

    .line 7
    .line 8
    invoke-virtual {v0, v4}, Ljava/util/WeakHashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 9
    .line 10
    .line 11
    move-result-object v0

    .line 12
    check-cast v0, Lwyx;

    .line 13
    .line 14
    if-eqz v0, :cond_0

    .line 15
    .line 16
    new-instance v2, Lybx;

    .line 17
    .line 18
    invoke-direct {v2, v0}, Lybx;-><init>(Ljava/lang/Object;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 19
    .line 20
    .line 21
    monitor-exit p0

    .line 22
    return-object v2

    .line 23
    :cond_0
    :try_start_1
    iget-object v0, v1, Lphc;->h:Lazo;

    .line 24
    .line 25
    invoke-virtual {v0, v4}, Lbar;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 26
    .line 27
    .line 28
    move-result-object v2

    .line 29
    check-cast v2, Lycb;

    .line 30
    .line 31
    const-string v10, "AdditionalImeDefCache.java"

    .line 32
    .line 33
    if-nez v2, :cond_5

    .line 34
    .line 35
    iget-object v2, v1, Lphc;->e:Lphp;

    .line 36
    .line 37
    const/4 v11, 0x1

    .line 38
    if-nez v2, :cond_2

    .line 39
    .line 40
    sget-object v2, Lxed;->a:Lwyx;

    .line 41
    .line 42
    if-nez v2, :cond_1

    .line 43
    .line 44
    sget-object v2, Lybx;->a:Lycb;

    .line 45
    .line 46
    goto/16 :goto_1

    .line 47
    .line 48
    :cond_1
    new-instance v3, Lybx;

    .line 49
    .line 50
    invoke-direct {v3, v2}, Lybx;-><init>(Ljava/lang/Object;)V

    .line 51
    .line 52
    .line 53
    move-object v2, v3

    .line 54
    goto/16 :goto_1

    .line 55
    .line 56
    :cond_2
    iget-object v2, v1, Lphc;->e:Lphp;

    .line 57
    .line 58
    new-instance v6, Ljava/util/ArrayList;

    .line 59
    .line 60
    invoke-direct {v6}, Ljava/util/ArrayList;-><init>()V

    .line 61
    .line 62
    .line 63
    invoke-interface {v4}, Lpho;->i()Lskw;

    .line 64
    .line 65
    .line 66
    move-result-object v3

    .line 67
    invoke-static {v3}, Lphj;->a(Lskw;)V

    .line 68
    .line 69
    .line 70
    invoke-interface {v4}, Lpho;->q()Ljava/lang/String;

    .line 71
    .line 72
    .line 73
    move-result-object v5

    .line 74
    invoke-interface {v4}, Lpho;->b()Lysr;

    .line 75
    .line 76
    .line 77
    move-result-object v9

    .line 78
    move-object v3, v2

    .line 79
    check-cast v3, Lphj;

    .line 80
    .line 81
    iget-object v3, v3, Lphj;->b:Landroid/content/Context;

    .line 82
    .line 83
    const v7, 0x7f14095d

    .line 84
    .line 85
    .line 86
    invoke-virtual {v3, v7}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 87
    .line 88
    .line 89
    move-result-object v8

    .line 90
    invoke-static {v3}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 91
    .line 92
    .line 93
    move-result-object v12

    .line 94
    const/4 v13, 0x0

    .line 95
    invoke-virtual {v12, v7, v13}, Lcgm;->x(IZ)Z

    .line 96
    .line 97
    .line 98
    move-result v12

    .line 99
    invoke-static {v12}, Ljava/lang/String;->valueOf(Z)Ljava/lang/String;

    .line 100
    .line 101
    .line 102
    move-result-object v12

    .line 103
    invoke-static {v8, v12}, Lwze;->k(Ljava/lang/Object;Ljava/lang/Object;)Lwze;

    .line 104
    .line 105
    .line 106
    move-result-object v8

    .line 107
    invoke-static {v3}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 108
    .line 109
    .line 110
    move-result-object v12

    .line 111
    const v14, 0x7f14095c

    .line 112
    .line 113
    .line 114
    invoke-virtual {v12, v14, v13}, Lcgm;->x(IZ)Z

    .line 115
    .line 116
    .line 117
    move-result v12

    .line 118
    invoke-static {v3}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 119
    .line 120
    .line 121
    move-result-object v14

    .line 122
    invoke-virtual {v14, v7, v13}, Lcgm;->x(IZ)Z

    .line 123
    .line 124
    .line 125
    move-result v14

    .line 126
    if-nez v12, :cond_3

    .line 127
    .line 128
    if-eqz v14, :cond_3

    .line 129
    .line 130
    invoke-static {v3}, Lpiq;->F(Landroid/content/Context;)Lpiq;

    .line 131
    .line 132
    .line 133
    move-result-object v12

    .line 134
    invoke-interface {v4}, Lpho;->i()Lskw;

    .line 135
    .line 136
    .line 137
    move-result-object v14

    .line 138
    invoke-interface {v4}, Lpho;->q()Ljava/lang/String;

    .line 139
    .line 140
    .line 141
    move-result-object v15

    .line 142
    move/from16 v16, v13

    .line 143
    .line 144
    const/4 v13, 0x2

    .line 145
    new-array v13, v13, [Ltuh;

    .line 146
    .line 147
    new-instance v7, Ltub;

    .line 148
    .line 149
    move-object/from16 v17, v2

    .line 150
    .line 151
    const-string v2, "enable_number_row"

    .line 152
    .line 153
    invoke-direct {v7, v2, v11}, Ltub;-><init>(Ljava/lang/String;Z)V

    .line 154
    .line 155
    .line 156
    aput-object v7, v13, v16

    .line 157
    .line 158
    new-instance v2, Ltub;

    .line 159
    .line 160
    const v7, 0x7f14095d

    .line 161
    .line 162
    .line 163
    invoke-virtual {v3, v7}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 164
    .line 165
    .line 166
    move-result-object v3

    .line 167
    invoke-direct {v2, v3, v11}, Ltub;-><init>(Ljava/lang/String;Z)V

    .line 168
    .line 169
    .line 170
    aput-object v2, v13, v11

    .line 171
    .line 172
    invoke-virtual {v12, v14, v15, v13}, Lpiq;->i(Lskw;Ljava/lang/String;[Ltuh;)Lycb;

    .line 173
    .line 174
    .line 175
    move-result-object v2

    .line 176
    goto :goto_0

    .line 177
    :cond_3
    move-object/from16 v17, v2

    .line 178
    .line 179
    if-nez v4, :cond_4

    .line 180
    .line 181
    sget-object v2, Lybx;->a:Lycb;

    .line 182
    .line 183
    goto :goto_0

    .line 184
    :cond_4
    new-instance v2, Lybx;

    .line 185
    .line 186
    invoke-direct {v2, v4}, Lybx;-><init>(Ljava/lang/Object;)V

    .line 187
    .line 188
    .line 189
    :goto_0
    move-object v12, v2

    .line 190
    new-instance v2, Lphi;

    .line 191
    .line 192
    move-object/from16 v3, v17

    .line 193
    .line 194
    check-cast v3, Lphj;

    .line 195
    .line 196
    move-object v7, v8

    .line 197
    move/from16 v8, p2

    .line 198
    .line 199
    invoke-direct/range {v2 .. v9}, Lphi;-><init>(Lphj;Lpho;Ljava/lang/String;Ljava/util/List;Lwze;ZLysr;)V

    .line 200
    .line 201
    .line 202
    sget v3, Lyab;->c:I

    .line 203
    .line 204
    new-instance v3, Lyaa;

    .line 205
    .line 206
    invoke-direct {v3, v12, v2}, Lyaa;-><init>(Lycb;Lwqz;)V

    .line 207
    .line 208
    .line 209
    move-object/from16 v2, p3

    .line 210
    .line 211
    invoke-static {v2, v3}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 212
    .line 213
    .line 214
    move-result-object v2

    .line 215
    invoke-interface {v12, v3, v2}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 216
    .line 217
    .line 218
    new-instance v2, Llwz;

    .line 219
    .line 220
    const/16 v5, 0x8

    .line 221
    .line 222
    invoke-direct {v2, v1, v4, v5}, Llwz;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 223
    .line 224
    .line 225
    sget-object v5, Lyav;->a:Lyav;

    .line 226
    .line 227
    new-instance v6, Lyaa;

    .line 228
    .line 229
    invoke-direct {v6, v3, v2}, Lyaa;-><init>(Lycb;Lwqz;)V

    .line 230
    .line 231
    .line 232
    invoke-static {v5, v6}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 233
    .line 234
    .line 235
    move-result-object v2

    .line 236
    invoke-interface {v3, v6, v2}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 237
    .line 238
    .line 239
    move-object v2, v6

    .line 240
    :goto_1
    invoke-virtual {v0, v4, v2}, Lbar;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 241
    .line 242
    .line 243
    move-result-object v0

    .line 244
    check-cast v0, Lycb;

    .line 245
    .line 246
    new-instance v0, Lphu;

    .line 247
    .line 248
    invoke-direct {v0, v1, v4, v2, v11}, Lphu;-><init>(Lphc;Lpho;Lycb;I)V

    .line 249
    .line 250
    .line 251
    sget-object v3, Lnqi;->a:Lnqi;

    .line 252
    .line 253
    new-instance v5, Lybp;

    .line 254
    .line 255
    invoke-direct {v5, v2, v0}, Lybp;-><init>(Lycb;Lybn;)V

    .line 256
    .line 257
    .line 258
    invoke-interface {v2, v5, v3}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 259
    .line 260
    .line 261
    sget-object v0, Lphc;->a:Lxhg;

    .line 262
    .line 263
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 264
    .line 265
    .line 266
    move-result-object v0

    .line 267
    check-cast v0, Lxhd;

    .line 268
    .line 269
    const-string v3, "com/google/android/libraries/inputmethod/inputmethodentry/AdditionalImeDefCache"

    .line 270
    .line 271
    const-string v5, "loadAdditionalImeDefsForEntry"

    .line 272
    .line 273
    const/16 v6, 0x95

    .line 274
    .line 275
    invoke-interface {v0, v3, v5, v6, v10}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 276
    .line 277
    .line 278
    move-result-object v0

    .line 279
    check-cast v0, Lxhd;

    .line 280
    .line 281
    const-string v3, "Start loading additional ime defs for entry: %s"

    .line 282
    .line 283
    invoke-interface {v0, v3, v4}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 284
    .line 285
    .line 286
    monitor-exit p0

    .line 287
    goto :goto_2

    .line 288
    :cond_5
    :try_start_2
    sget-object v0, Lphc;->a:Lxhg;

    .line 289
    .line 290
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 291
    .line 292
    .line 293
    move-result-object v0

    .line 294
    check-cast v0, Lxhd;

    .line 295
    .line 296
    const-string v3, "com/google/android/libraries/inputmethod/inputmethodentry/AdditionalImeDefCache"

    .line 297
    .line 298
    const-string v4, "loadAdditionalImeDefsForEntry"

    .line 299
    .line 300
    const/16 v5, 0x8e

    .line 301
    .line 302
    invoke-interface {v0, v3, v4, v5, v10}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 303
    .line 304
    .line 305
    move-result-object v0

    .line 306
    check-cast v0, Lxhd;

    .line 307
    .line 308
    const-string v3, "The additional ime defs task is loading"

    .line 309
    .line 310
    invoke-interface {v0, v3}, Lxhd;->t(Ljava/lang/String;)V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 311
    .line 312
    .line 313
    monitor-exit p0

    .line 314
    :goto_2
    return-object v2

    .line 315
    :goto_3
    :try_start_3
    monitor-exit p0
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 316
    throw v0

    .line 317
    :catchall_0
    move-exception v0

    .line 318
    goto :goto_3
.end method

.method public final declared-synchronized d(Ljava/util/Collection;Ljava/lang/String;)V
    .locals 10

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    new-instance v0, Ljava/util/HashSet;

    .line 3
    .line 4
    invoke-direct {v0}, Ljava/util/HashSet;-><init>()V

    .line 5
    .line 6
    .line 7
    const-string v1, "AdditionalImeDefCache.java"

    .line 8
    .line 9
    const/4 v2, 0x0

    .line 10
    if-nez p1, :cond_0

    .line 11
    .line 12
    invoke-direct {p0}, Lphc;->i()V

    .line 13
    .line 14
    .line 15
    goto :goto_2

    .line 16
    :cond_0
    iget-object v3, p0, Lphc;->h:Lazo;

    .line 17
    .line 18
    invoke-virtual {v3}, Lazo;->keySet()Ljava/util/Set;

    .line 19
    .line 20
    .line 21
    move-result-object v4

    .line 22
    invoke-interface {v4}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 23
    .line 24
    .line 25
    move-result-object v4

    .line 26
    :goto_0
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    .line 27
    .line 28
    .line 29
    move-result v5

    .line 30
    if-eqz v5, :cond_2

    .line 31
    .line 32
    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 33
    .line 34
    .line 35
    move-result-object v5

    .line 36
    check-cast v5, Lpho;

    .line 37
    .line 38
    invoke-interface {v5}, Lpho;->i()Lskw;

    .line 39
    .line 40
    .line 41
    move-result-object v6

    .line 42
    invoke-interface {p1, v6}, Ljava/util/Collection;->contains(Ljava/lang/Object;)Z

    .line 43
    .line 44
    .line 45
    move-result v6

    .line 46
    if-eqz v6, :cond_1

    .line 47
    .line 48
    invoke-interface {v0, v5}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 49
    .line 50
    .line 51
    :cond_1
    goto :goto_0

    .line 52
    :cond_2
    sget-object v4, Lphc;->a:Lxhg;

    .line 53
    .line 54
    invoke-virtual {v4}, Lxgw;->b()Lxhu;

    .line 55
    .line 56
    .line 57
    move-result-object v4

    .line 58
    check-cast v4, Lxhd;

    .line 59
    .line 60
    const-string v5, "com/google/android/libraries/inputmethod/inputmethodentry/AdditionalImeDefCache"

    .line 61
    .line 62
    const-string v6, "clearAdditionalImeDefsForCondition"

    .line 63
    .line 64
    const/16 v7, 0x11b

    .line 65
    .line 66
    invoke-interface {v4, v5, v6, v7, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 67
    .line 68
    .line 69
    move-result-object v4

    .line 70
    check-cast v4, Lxhd;

    .line 71
    .line 72
    const-string v5, "clearAdditionalImeDefsForCondition() clear tasks: %s"

    .line 73
    .line 74
    invoke-interface {v4, v5, v0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 75
    .line 76
    .line 77
    invoke-interface {v0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 78
    .line 79
    .line 80
    move-result-object v4

    .line 81
    :goto_1
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    .line 82
    .line 83
    .line 84
    move-result v5

    .line 85
    if-eqz v5, :cond_4

    .line 86
    .line 87
    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 88
    .line 89
    .line 90
    move-result-object v5

    .line 91
    check-cast v5, Lpho;

    .line 92
    .line 93
    invoke-virtual {v3, v5}, Lbar;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 94
    .line 95
    .line 96
    move-result-object v5

    .line 97
    check-cast v5, Lycb;

    .line 98
    .line 99
    if-eqz v5, :cond_3

    .line 100
    .line 101
    invoke-interface {v5, v2}, Lycb;->cancel(Z)Z

    .line 102
    .line 103
    .line 104
    :cond_3
    goto :goto_1

    .line 105
    :cond_4
    :goto_2
    invoke-interface {v0}, Ljava/util/Set;->clear()V

    .line 106
    .line 107
    .line 108
    iget-object v3, p0, Lphc;->g:Ljava/util/WeakHashMap;

    .line 109
    .line 110
    invoke-virtual {v3}, Ljava/util/WeakHashMap;->entrySet()Ljava/util/Set;

    .line 111
    .line 112
    .line 113
    move-result-object v4

    .line 114
    invoke-interface {v4}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 115
    .line 116
    .line 117
    move-result-object v4

    .line 118
    :goto_3
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    .line 119
    .line 120
    .line 121
    move-result v5

    .line 122
    if-eqz v5, :cond_9

    .line 123
    .line 124
    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 125
    .line 126
    .line 127
    move-result-object v5

    .line 128
    check-cast v5, Ljava/util/Map$Entry;

    .line 129
    .line 130
    invoke-interface {v5}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 131
    .line 132
    .line 133
    move-result-object v6

    .line 134
    check-cast v6, Lpho;

    .line 135
    .line 136
    if-eqz p1, :cond_5

    .line 137
    .line 138
    invoke-interface {v6}, Lpho;->i()Lskw;

    .line 139
    .line 140
    .line 141
    move-result-object v7

    .line 142
    invoke-interface {p1, v7}, Ljava/util/Collection;->contains(Ljava/lang/Object;)Z

    .line 143
    .line 144
    .line 145
    move-result v7

    .line 146
    if-eqz v7, :cond_8

    .line 147
    .line 148
    :cond_5
    invoke-interface {v6}, Lpho;->g()Lcom/google/android/libraries/inputmethod/metadata/ImeDef;

    .line 149
    .line 150
    .line 151
    move-result-object v7

    .line 152
    invoke-interface {v5}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 153
    .line 154
    .line 155
    move-result-object v5

    .line 156
    check-cast v5, Lwyx;

    .line 157
    .line 158
    iget-object v7, v7, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->x:Lwze;

    .line 159
    .line 160
    invoke-virtual {v7, p2}, Lwze;->containsKey(Ljava/lang/Object;)Z

    .line 161
    .line 162
    .line 163
    move-result v7

    .line 164
    if-nez v7, :cond_6

    .line 165
    .line 166
    invoke-interface {v5}, Ljava/util/List;->size()I

    .line 167
    .line 168
    .line 169
    move-result v7

    .line 170
    move v8, v2

    .line 171
    :goto_4
    if-ge v8, v7, :cond_8

    .line 172
    .line 173
    invoke-interface {v5, v8}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 174
    .line 175
    .line 176
    move-result-object v9

    .line 177
    check-cast v9, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;

    .line 178
    .line 179
    iget-object v9, v9, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->x:Lwze;

    .line 180
    .line 181
    invoke-virtual {v9, p2}, Lwze;->containsKey(Ljava/lang/Object;)Z

    .line 182
    .line 183
    .line 184
    move-result v9

    .line 185
    add-int/lit8 v8, v8, 0x1

    .line 186
    .line 187
    if-eqz v9, :cond_7

    .line 188
    .line 189
    :cond_6
    invoke-interface {v0, v6}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 190
    .line 191
    .line 192
    goto :goto_5

    .line 193
    :cond_7
    goto :goto_4

    .line 194
    :cond_8
    :goto_5
    goto :goto_3

    .line 195
    :cond_9
    invoke-virtual {v3}, Ljava/util/WeakHashMap;->keySet()Ljava/util/Set;

    .line 196
    .line 197
    .line 198
    move-result-object p1

    .line 199
    invoke-interface {p1, v0}, Ljava/util/Set;->removeAll(Ljava/util/Collection;)Z

    .line 200
    .line 201
    .line 202
    sget-object p1, Lphc;->a:Lxhg;

    .line 203
    .line 204
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 205
    .line 206
    .line 207
    move-result-object p1

    .line 208
    check-cast p1, Lxhd;

    .line 209
    .line 210
    const-string p2, "com/google/android/libraries/inputmethod/inputmethodentry/AdditionalImeDefCache"

    .line 211
    .line 212
    const-string v2, "clearAdditionalImeDefsForCondition"

    .line 213
    .line 214
    const/16 v3, 0x12f

    .line 215
    .line 216
    invoke-interface {p1, p2, v2, v3, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 217
    .line 218
    .line 219
    move-result-object p1

    .line 220
    check-cast p1, Lxhd;

    .line 221
    .line 222
    const-string p2, "clearAdditionalImeDefsForCondition() clear additional ImeDefs: %s"

    .line 223
    .line 224
    invoke-interface {p1, p2, v0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 225
    .line 226
    .line 227
    monitor-exit p0

    .line 228
    return-void

    .line 229
    :goto_6
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 230
    throw p1

    .line 231
    :catchall_0
    move-exception p1

    .line 232
    goto :goto_6
.end method

.method public final declared-synchronized dump(Landroid/util/Printer;Z)V
    .locals 1

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object p2, p0, Lphc;->g:Ljava/util/WeakHashMap;

    .line 3
    .line 4
    invoke-virtual {p2}, Ljava/util/WeakHashMap;->isEmpty()Z

    .line 5
    .line 6
    .line 7
    move-result v0

    .line 8
    if-nez v0, :cond_0

    .line 9
    .line 10
    invoke-virtual {p2}, Ljava/util/WeakHashMap;->keySet()Ljava/util/Set;

    .line 11
    .line 12
    .line 13
    move-result-object p2

    .line 14
    invoke-static {p2}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 15
    .line 16
    .line 17
    move-result-object p2

    .line 18
    invoke-static {p2}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 19
    .line 20
    .line 21
    move-result-object p2

    .line 22
    const-string v0, "Additional ImeDefs:"

    .line 23
    .line 24
    invoke-virtual {v0, p2}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 25
    .line 26
    .line 27
    move-result-object p2

    .line 28
    invoke-interface {p1, p2}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 29
    .line 30
    .line 31
    :cond_0
    iget-object p2, p0, Lphc;->h:Lazo;

    .line 32
    .line 33
    invoke-virtual {p2}, Lbar;->isEmpty()Z

    .line 34
    .line 35
    .line 36
    move-result v0

    .line 37
    if-nez v0, :cond_1

    .line 38
    .line 39
    invoke-virtual {p2}, Lazo;->keySet()Ljava/util/Set;

    .line 40
    .line 41
    .line 42
    move-result-object p2

    .line 43
    invoke-virtual {p2}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 44
    .line 45
    .line 46
    move-result-object p2

    .line 47
    const-string v0, "Additional ImeDefs loading task:"

    .line 48
    .line 49
    invoke-virtual {v0, p2}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 50
    .line 51
    .line 52
    move-result-object p2

    .line 53
    invoke-interface {p1, p2}, Landroid/util/Printer;->println(Ljava/lang/String;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 54
    .line 55
    .line 56
    :cond_1
    monitor-exit p0

    .line 57
    return-void

    .line 58
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 59
    throw p1

    .line 60
    :catchall_0
    move-exception p1

    .line 61
    goto :goto_0
.end method

.method public final synthetic dump(Loby;Landroid/util/Printer;Z)V
    .locals 0

    const/4 p1, 0x0

    .line 62
    invoke-interface {p0, p2, p1}, Lobz;->dump(Landroid/util/Printer;Z)V

    return-void
.end method

.method public final e(Lwyx;)V
    .locals 1

    .line 1
    const-string v0, "AdditionalImeDefCache.onGlobalImeDefsLoaded"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    :try_start_0
    iput-object p1, p0, Lphc;->f:Lwyx;

    .line 7
    .line 8
    sget-object p0, Lphc;->b:Lphb;

    .line 9
    .line 10
    invoke-static {p0}, Lqpg;->g(Lqpc;)Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 11
    .line 12
    .line 13
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 14
    .line 15
    .line 16
    return-void

    .line 17
    :catchall_0
    move-exception p0

    .line 18
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 19
    .line 20
    .line 21
    throw p0
.end method

.method public final declared-synchronized f()V
    .locals 1

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    invoke-direct {p0}, Lphc;->i()V

    .line 3
    .line 4
    .line 5
    iget-object v0, p0, Lphc;->g:Ljava/util/WeakHashMap;

    .line 6
    .line 7
    invoke-virtual {v0}, Ljava/util/WeakHashMap;->clear()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 8
    .line 9
    .line 10
    monitor-exit p0

    .line 11
    return-void

    .line 12
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 13
    throw v0

    .line 14
    :catchall_0
    move-exception v0

    .line 15
    goto :goto_0
.end method

.method final declared-synchronized g(Lwyx;)V
    .locals 5

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    invoke-interface {p1}, Ljava/util/List;->size()I

    .line 3
    .line 4
    .line 5
    move-result v0

    .line 6
    const/4 v1, 0x0

    .line 7
    :goto_0
    if-ge v1, v0, :cond_1

    .line 8
    .line 9
    invoke-interface {p1, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 10
    .line 11
    .line 12
    move-result-object v2

    .line 13
    check-cast v2, Lpho;

    .line 14
    .line 15
    iget-object v3, p0, Lphc;->g:Ljava/util/WeakHashMap;

    .line 16
    .line 17
    invoke-virtual {v3, v2}, Ljava/util/WeakHashMap;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 18
    .line 19
    .line 20
    move-result-object v4

    .line 21
    check-cast v4, Lwyx;

    .line 22
    .line 23
    if-eqz v4, :cond_0

    .line 24
    .line 25
    invoke-virtual {v3, v2, v4}, Ljava/util/WeakHashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 26
    .line 27
    .line 28
    :cond_0
    add-int/lit8 v1, v1, 0x1

    .line 29
    .line 30
    goto :goto_0

    .line 31
    :cond_1
    monitor-exit p0

    .line 32
    return-void

    .line 33
    :goto_1
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 34
    throw p1

    .line 35
    :catchall_0
    move-exception p1

    .line 36
    goto :goto_1
.end method

.method public final synthetic getDumpableTag()Ljava/lang/String;
    .locals 0

    .line 1
    invoke-static {p0}, Lrfl;->B(Lobz;)Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final declared-synchronized h(Lpho;)Z
    .locals 1

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Lphc;->g:Ljava/util/WeakHashMap;

    .line 3
    .line 4
    invoke-virtual {v0, p1}, Ljava/util/WeakHashMap;->containsKey(Ljava/lang/Object;)Z

    .line 5
    .line 6
    .line 7
    move-result p1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 8
    monitor-exit p0

    .line 9
    return p1

    .line 10
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 11
    throw p1

    .line 12
    :catchall_0
    move-exception p1

    .line 13
    goto :goto_0
.end method

.method public final synthetic supportDumpOnWorkerThread()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method
