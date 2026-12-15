.class public final Lxq;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Lru;

.field public final b:Ljava/lang/Object;

.field public c:Ladco;

.field public final d:Ljava/util/Map;

.field public e:Ljava/util/Map;

.field public f:Z

.field public g:Ladby;

.field public final h:Lzq;

.field public final i:Laalt;

.field private final j:Lql;


# direct methods
.method public constructor <init>(Laalt;Lzq;Lru;Lql;)V
    .locals 1

    .line 1
    const-string v0, "threads"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v0, "sessionConfigAdapter"

    .line 7
    .line 8
    invoke-static {p4, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 12
    .line 13
    .line 14
    iput-object p1, p0, Lxq;->i:Laalt;

    .line 15
    .line 16
    iput-object p2, p0, Lxq;->h:Lzq;

    .line 17
    .line 18
    iput-object p3, p0, Lxq;->a:Lru;

    .line 19
    .line 20
    iput-object p4, p0, Lxq;->j:Lql;

    .line 21
    .line 22
    new-instance p1, Ljava/lang/Object;

    .line 23
    .line 24
    invoke-direct {p1}, Ljava/lang/Object;-><init>()V

    .line 25
    .line 26
    .line 27
    iput-object p1, p0, Lxq;->b:Ljava/lang/Object;

    .line 28
    .line 29
    new-instance p1, Ljava/util/LinkedHashMap;

    .line 30
    .line 31
    invoke-direct {p1}, Ljava/util/LinkedHashMap;-><init>()V

    .line 32
    .line 33
    .line 34
    iput-object p1, p0, Lxq;->d:Ljava/util/Map;

    .line 35
    .line 36
    return-void
.end method

.method static synthetic a(Lxq;Lacvx;)Ljava/lang/Object;
    .locals 4

    .line 1
    instance-of v0, p1, Lxm;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    move-object v0, p1

    .line 6
    check-cast v0, Lxm;

    .line 7
    .line 8
    iget v1, v0, Lxm;->c:I

    .line 9
    .line 10
    const/high16 v2, -0x80000000

    .line 11
    .line 12
    and-int v3, v1, v2

    .line 13
    .line 14
    if-eqz v3, :cond_0

    .line 15
    .line 16
    sub-int/2addr v1, v2

    .line 17
    iput v1, v0, Lxm;->c:I

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    new-instance v0, Lxm;

    .line 21
    .line 22
    invoke-direct {v0, p0, p1}, Lxm;-><init>(Lxq;Lacvx;)V

    .line 23
    .line 24
    .line 25
    :goto_0
    iget-object p1, v0, Lxm;->a:Ljava/lang/Object;

    .line 26
    .line 27
    sget-object v1, Lacwf;->a:Lacwf;

    .line 28
    .line 29
    iget v2, v0, Lxm;->c:I

    .line 30
    .line 31
    const/4 v3, 0x1

    .line 32
    if-eqz v2, :cond_2

    .line 33
    .line 34
    if-ne v2, v3, :cond_1

    .line 35
    .line 36
    :try_start_0
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V
    :try_end_0
    .catch Ljava/util/concurrent/CancellationException; {:try_start_0 .. :try_end_0} :catch_0

    .line 37
    .line 38
    .line 39
    goto :goto_1

    .line 40
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 41
    .line 42
    const-string p1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 43
    .line 44
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 45
    .line 46
    .line 47
    throw p0

    .line 48
    :cond_2
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 49
    .line 50
    .line 51
    iget-object p1, p0, Lxq;->b:Ljava/lang/Object;

    .line 52
    .line 53
    monitor-enter p1

    .line 54
    :try_start_1
    iget-object v2, p0, Lxq;->c:Ladco;

    .line 55
    .line 56
    if-eqz v2, :cond_4

    .line 57
    .line 58
    iget-object p0, p0, Lxq;->g:Ladby;
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 59
    .line 60
    if-nez p0, :cond_4

    .line 61
    .line 62
    monitor-exit p1

    .line 63
    :try_start_2
    iput v3, v0, Lxm;->c:I

    .line 64
    .line 65
    invoke-interface {v2, v0}, Ladco;->a(Lacvx;)Ljava/lang/Object;

    .line 66
    .line 67
    .line 68
    move-result-object p1
    :try_end_2
    .catch Ljava/util/concurrent/CancellationException; {:try_start_2 .. :try_end_2} :catch_0

    .line 69
    if-ne p1, v1, :cond_5

    .line 70
    .line 71
    move-object p1, v1

    .line 72
    goto :goto_1

    .line 73
    :catch_0
    const-string p0, "CXCP"

    .line 74
    .line 75
    const/4 p1, 0x5

    .line 76
    invoke-static {p0, p1}, Lamq;->f(Ljava/lang/String;I)Z

    .line 77
    .line 78
    .line 79
    move-result p0

    .line 80
    if-eqz p0, :cond_3

    .line 81
    .line 82
    const-string p0, "CXCP"

    .line 83
    .line 84
    const-string p1, "Surface setup was cancelled"

    .line 85
    .line 86
    invoke-static {p0, p1}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 87
    .line 88
    .line 89
    :cond_3
    sget-object p1, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 90
    .line 91
    goto :goto_1

    .line 92
    :cond_4
    :try_start_3
    sget-object p0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 93
    .line 94
    monitor-exit p1

    .line 95
    move-object p1, p0

    .line 96
    :cond_5
    :goto_1
    return-object p1

    .line 97
    :catchall_0
    move-exception p0

    .line 98
    monitor-exit p1

    .line 99
    throw p0
.end method


# virtual methods
.method public final b(Ladci;Ljava/util/List;Lql;JLacvx;)Ljava/lang/Object;
    .locals 9

    .line 1
    instance-of v0, p6, Lxn;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    move-object v0, p6

    .line 6
    check-cast v0, Lxn;

    .line 7
    .line 8
    iget v1, v0, Lxn;->g:I

    .line 9
    .line 10
    const/high16 v2, -0x80000000

    .line 11
    .line 12
    and-int v3, v1, v2

    .line 13
    .line 14
    if-eqz v3, :cond_0

    .line 15
    .line 16
    sub-int/2addr v1, v2

    .line 17
    iput v1, v0, Lxn;->g:I

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    new-instance v0, Lxn;

    .line 21
    .line 22
    invoke-direct {v0, p0, p6}, Lxn;-><init>(Lxq;Lacvx;)V

    .line 23
    .line 24
    .line 25
    :goto_0
    iget-object p6, v0, Lxn;->e:Ljava/lang/Object;

    .line 26
    .line 27
    sget-object v1, Lacwf;->a:Lacwf;

    .line 28
    .line 29
    iget v2, v0, Lxn;->g:I

    .line 30
    .line 31
    const/4 v3, 0x1

    .line 32
    const/4 v4, 0x5

    .line 33
    const/4 v5, 0x0

    .line 34
    const-string v6, "CXCP"

    .line 35
    .line 36
    if-eqz v2, :cond_2

    .line 37
    .line 38
    if-ne v2, v3, :cond_1

    .line 39
    .line 40
    iget-wide p4, v0, Lxn;->d:J

    .line 41
    .line 42
    iget-object p0, v0, Lxn;->c:Ljava/lang/Object;

    .line 43
    .line 44
    iget-object p3, v0, Lxn;->h:Lql;

    .line 45
    .line 46
    iget-object p2, v0, Lxn;->b:Ljava/lang/Object;

    .line 47
    .line 48
    iget-object p1, v0, Lxn;->a:Ljava/lang/Object;

    .line 49
    .line 50
    :try_start_0
    invoke-static {p6}, Lacsp;->P(Ljava/lang/Object;)V
    :try_end_0
    .catch Larb; {:try_start_0 .. :try_end_0} :catch_2
    .catch Ladfe; {:try_start_0 .. :try_end_0} :catch_1

    .line 51
    .line 52
    .line 53
    goto :goto_2

    .line 54
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 55
    .line 56
    const-string p1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 57
    .line 58
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 59
    .line 60
    .line 61
    throw p0

    .line 62
    :cond_2
    invoke-static {p6}, Lacsp;->P(Ljava/lang/Object;)V

    .line 63
    .line 64
    .line 65
    new-instance p6, Ljava/util/ArrayList;

    .line 66
    .line 67
    const/16 v2, 0xa

    .line 68
    .line 69
    invoke-static {p2, v2}, Lzws;->aw(Ljava/lang/Iterable;I)I

    .line 70
    .line 71
    .line 72
    move-result v2

    .line 73
    invoke-direct {p6, v2}, Ljava/util/ArrayList;-><init>(I)V

    .line 74
    .line 75
    .line 76
    invoke-interface {p2}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 77
    .line 78
    .line 79
    move-result-object v2

    .line 80
    :goto_1
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 81
    .line 82
    .line 83
    move-result v7

    .line 84
    if-eqz v7, :cond_3

    .line 85
    .line 86
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 87
    .line 88
    .line 89
    move-result-object v7

    .line 90
    check-cast v7, Lard;

    .line 91
    .line 92
    invoke-virtual {v7}, Lard;->b()Lycb;

    .line 93
    .line 94
    .line 95
    move-result-object v7

    .line 96
    invoke-interface {p6, v7}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 97
    .line 98
    .line 99
    goto :goto_1

    .line 100
    :cond_3
    :try_start_1
    iput-object p1, v0, Lxn;->a:Ljava/lang/Object;

    .line 101
    .line 102
    iput-object p2, v0, Lxn;->b:Ljava/lang/Object;

    .line 103
    .line 104
    iput-object p3, v0, Lxn;->h:Lql;

    .line 105
    .line 106
    iput-object p6, v0, Lxn;->c:Ljava/lang/Object;

    .line 107
    .line 108
    iput-wide p4, v0, Lxn;->d:J

    .line 109
    .line 110
    iput v3, v0, Lxn;->g:I

    .line 111
    .line 112
    invoke-virtual {p0, p6, p4, p5, v0}, Lxq;->c(Ljava/util/List;JLacvx;)Ljava/lang/Object;

    .line 113
    .line 114
    .line 115
    move-result-object p0

    .line 116
    if-eq p0, v1, :cond_e

    .line 117
    .line 118
    move-object v8, p6

    .line 119
    move-object p6, p0

    .line 120
    move-object p0, v8

    .line 121
    :goto_2
    move-object v1, p6

    .line 122
    check-cast v1, Ljava/util/List;
    :try_end_1
    .catch Larb; {:try_start_1 .. :try_end_1} :catch_2
    .catch Ladfe; {:try_start_1 .. :try_end_1} :catch_1

    .line 123
    .line 124
    invoke-static {p1}, Ladcl;->l(Ladci;)Z

    .line 125
    .line 126
    .line 127
    move-result p4

    .line 128
    if-eqz p4, :cond_b

    .line 129
    .line 130
    invoke-interface {v1}, Ljava/util/List;->isEmpty()Z

    .line 131
    .line 132
    .line 133
    move-result p4

    .line 134
    if-nez p4, :cond_b

    .line 135
    .line 136
    invoke-interface {v1}, Ljava/util/Collection;->isEmpty()Z

    .line 137
    .line 138
    .line 139
    move-result p1

    .line 140
    if-nez p1, :cond_5

    .line 141
    .line 142
    invoke-interface {v1, v5}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 143
    .line 144
    .line 145
    move-result p1

    .line 146
    if-nez p1, :cond_5

    .line 147
    .line 148
    const-string p0, "<this>"

    .line 149
    .line 150
    invoke-static {v1, p0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 151
    .line 152
    .line 153
    invoke-interface {v1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 154
    .line 155
    .line 156
    move-result-object p0

    .line 157
    :goto_3
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 158
    .line 159
    .line 160
    move-result p1

    .line 161
    if-eqz p1, :cond_e

    .line 162
    .line 163
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 164
    .line 165
    .line 166
    move-result-object p1

    .line 167
    if-eqz p1, :cond_4

    .line 168
    .line 169
    goto :goto_3

    .line 170
    :cond_4
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 171
    .line 172
    const/16 p1, 0x2e

    .line 173
    .line 174
    const-string p2, "null element found in "

    .line 175
    .line 176
    invoke-static {p1, v1, p2}, La;->ck(BLjava/lang/Object;Ljava/lang/String;)Ljava/lang/String;

    .line 177
    .line 178
    .line 179
    move-result-object p1

    .line 180
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 181
    .line 182
    .line 183
    throw p0

    .line 184
    :cond_5
    invoke-static {p2}, Lzws;->aq(Ljava/util/Collection;)Laczp;

    .line 185
    .line 186
    .line 187
    move-result-object p1

    .line 188
    invoke-virtual {p1}, Laczn;->b()Lacuu;

    .line 189
    .line 190
    .line 191
    move-result-object p1

    .line 192
    :goto_4
    move-object p4, p1

    .line 193
    check-cast p4, Laczo;

    .line 194
    .line 195
    iget-boolean p4, p4, Laczo;->a:Z

    .line 196
    .line 197
    if-eqz p4, :cond_7

    .line 198
    .line 199
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 200
    .line 201
    .line 202
    move-result-object p4

    .line 203
    move-object p5, p4

    .line 204
    check-cast p5, Ljava/lang/Number;

    .line 205
    .line 206
    invoke-virtual {p5}, Ljava/lang/Number;->intValue()I

    .line 207
    .line 208
    .line 209
    move-result p5

    .line 210
    invoke-interface {v1, p5}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 211
    .line 212
    .line 213
    move-result-object p6

    .line 214
    if-nez p6, :cond_6

    .line 215
    .line 216
    invoke-interface {p0, p5}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 217
    .line 218
    .line 219
    move-result-object p5

    .line 220
    const-string p6, "get(...)"

    .line 221
    .line 222
    invoke-static {p5, p6}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 223
    .line 224
    .line 225
    check-cast p5, Lycb;

    .line 226
    .line 227
    invoke-interface {p5}, Lycb;->isDone()Z

    .line 228
    .line 229
    .line 230
    move-result p6

    .line 231
    if-eqz p6, :cond_8

    .line 232
    .line 233
    invoke-interface {p5}, Lycb;->isCancelled()Z

    .line 234
    .line 235
    .line 236
    move-result p6

    .line 237
    if-nez p6, :cond_8

    .line 238
    .line 239
    :try_start_2
    invoke-static {p5}, Laus;->s(Ljava/util/concurrent/Future;)Ljava/lang/Object;
    :try_end_2
    .catch Ljava/util/concurrent/ExecutionException; {:try_start_2 .. :try_end_2} :catch_0

    .line 240
    .line 241
    .line 242
    goto :goto_5

    .line 243
    :catch_0
    move-exception p5

    .line 244
    invoke-virtual {p5}, Ljava/util/concurrent/ExecutionException;->getCause()Ljava/lang/Throwable;

    .line 245
    .line 246
    .line 247
    move-result-object p5

    .line 248
    instance-of p5, p5, Larc;

    .line 249
    .line 250
    if-eqz p5, :cond_8

    .line 251
    .line 252
    :cond_6
    goto :goto_4

    .line 253
    :cond_7
    move-object p4, v5

    .line 254
    :cond_8
    :goto_5
    check-cast p4, Ljava/lang/Integer;

    .line 255
    .line 256
    if-nez p4, :cond_9

    .line 257
    .line 258
    invoke-static {v6, v4}, Lamq;->f(Ljava/lang/String;I)Z

    .line 259
    .line 260
    .line 261
    move-result p0

    .line 262
    if-eqz p0, :cond_d

    .line 263
    .line 264
    const-string p0, "Surface setup failed: Surfaces will not be provided"

    .line 265
    .line 266
    invoke-static {v6, p0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 267
    .line 268
    .line 269
    goto :goto_6

    .line 270
    :cond_9
    invoke-static {v6, v4}, Lamq;->f(Ljava/lang/String;I)Z

    .line 271
    .line 272
    .line 273
    move-result p0

    .line 274
    if-eqz p0, :cond_a

    .line 275
    .line 276
    const-string p0, "Surface setup failed: Some Surfaces are invalid"

    .line 277
    .line 278
    invoke-static {v6, p0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 279
    .line 280
    .line 281
    :cond_a
    invoke-virtual {p4}, Ljava/lang/Integer;->intValue()I

    .line 282
    .line 283
    .line 284
    move-result p0

    .line 285
    invoke-interface {p2, p0}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 286
    .line 287
    .line 288
    move-result-object p0

    .line 289
    check-cast p0, Lard;

    .line 290
    .line 291
    invoke-virtual {p3, p0}, Lql;->d(Lard;)V

    .line 292
    .line 293
    .line 294
    goto :goto_6

    .line 295
    :cond_b
    const/4 p0, 0x4

    .line 296
    invoke-static {v6, p0}, Lamq;->f(Ljava/lang/String;I)Z

    .line 297
    .line 298
    .line 299
    move-result p0

    .line 300
    if-eqz p0, :cond_d

    .line 301
    .line 302
    invoke-static {p1}, Ladcl;->l(Ladci;)Z

    .line 303
    .line 304
    .line 305
    move-result p0

    .line 306
    new-instance p1, Ljava/lang/StringBuilder;

    .line 307
    .line 308
    const-string p2, "Failed to get Surfaces: isActive="

    .line 309
    .line 310
    invoke-direct {p1, p2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 311
    .line 312
    .line 313
    invoke-virtual {p1, p0}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;

    .line 314
    .line 315
    .line 316
    const-string p0, ", surfaces="

    .line 317
    .line 318
    invoke-virtual {p1, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 319
    .line 320
    .line 321
    invoke-virtual {p1, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 322
    .line 323
    .line 324
    invoke-virtual {p1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 325
    .line 326
    .line 327
    move-result-object p0

    .line 328
    invoke-static {v6, p0}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I

    .line 329
    .line 330
    .line 331
    goto :goto_6

    .line 332
    :catch_1
    invoke-static {v6, v4}, Lamq;->f(Ljava/lang/String;I)Z

    .line 333
    .line 334
    .line 335
    move-result p0

    .line 336
    if-eqz p0, :cond_d

    .line 337
    .line 338
    const-string p0, "Failed to get Surfaces within "

    .line 339
    .line 340
    const-string p1, " ms"

    .line 341
    .line 342
    invoke-static {p4, p5, p0, p1}, La;->cp(JLjava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 343
    .line 344
    .line 345
    move-result-object p0

    .line 346
    invoke-static {v6, p0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 347
    .line 348
    .line 349
    goto :goto_6

    .line 350
    :catch_2
    move-exception p0

    .line 351
    invoke-static {v6, v4}, Lamq;->f(Ljava/lang/String;I)Z

    .line 352
    .line 353
    .line 354
    move-result p1

    .line 355
    if-eqz p1, :cond_c

    .line 356
    .line 357
    const-string p1, "Failed to get Surfaces: Surfaces closed"

    .line 358
    .line 359
    invoke-static {v6, p1, p0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 360
    .line 361
    .line 362
    :cond_c
    iget-object p0, p0, Larb;->a:Lard;

    .line 363
    .line 364
    const-string p1, "getDeferrableSurface(...)"

    .line 365
    .line 366
    invoke-static {p0, p1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 367
    .line 368
    .line 369
    invoke-virtual {p3, p0}, Lql;->d(Lard;)V

    .line 370
    .line 371
    .line 372
    :cond_d
    :goto_6
    move-object v1, v5

    .line 373
    :cond_e
    return-object v1
.end method

.method public final c(Ljava/util/List;JLacvx;)Ljava/lang/Object;
    .locals 4

    .line 1
    instance-of v0, p4, Lxo;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    move-object v0, p4

    .line 6
    check-cast v0, Lxo;

    .line 7
    .line 8
    iget v1, v0, Lxo;->c:I

    .line 9
    .line 10
    const/high16 v2, -0x80000000

    .line 11
    .line 12
    and-int v3, v1, v2

    .line 13
    .line 14
    if-eqz v3, :cond_0

    .line 15
    .line 16
    sub-int/2addr v1, v2

    .line 17
    iput v1, v0, Lxo;->c:I

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    new-instance v0, Lxo;

    .line 21
    .line 22
    invoke-direct {v0, p0, p4}, Lxo;-><init>(Lxq;Lacvx;)V

    .line 23
    .line 24
    .line 25
    :goto_0
    iget-object p0, v0, Lxo;->a:Ljava/lang/Object;

    .line 26
    .line 27
    sget-object p4, Lacwf;->a:Lacwf;

    .line 28
    .line 29
    iget v1, v0, Lxo;->c:I

    .line 30
    .line 31
    const/4 v2, 0x1

    .line 32
    if-eqz v1, :cond_2

    .line 33
    .line 34
    if-ne v1, v2, :cond_1

    .line 35
    .line 36
    invoke-static {p0}, Lacsp;->P(Ljava/lang/Object;)V

    .line 37
    .line 38
    .line 39
    goto :goto_1

    .line 40
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 41
    .line 42
    const-string p1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 43
    .line 44
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 45
    .line 46
    .line 47
    throw p0

    .line 48
    :cond_2
    invoke-static {p0}, Lacsp;->P(Ljava/lang/Object;)V

    .line 49
    .line 50
    .line 51
    new-instance p0, Lpi;

    .line 52
    .line 53
    const/4 v1, 0x0

    .line 54
    const/16 v3, 0x8

    .line 55
    .line 56
    invoke-direct {p0, p1, v1, v3}, Lpi;-><init>(Ljava/util/List;Lacvx;I)V

    .line 57
    .line 58
    .line 59
    iput v2, v0, Lxo;->c:I

    .line 60
    .line 61
    invoke-static {p2, p3, p0, v0}, Lzyx;->g(JLacxw;Lacvx;)Ljava/lang/Object;

    .line 62
    .line 63
    .line 64
    move-result-object p0

    .line 65
    if-eq p0, p4, :cond_3

    .line 66
    .line 67
    :goto_1
    move-object p4, p0

    .line 68
    check-cast p4, Ljava/util/List;

    .line 69
    .line 70
    if-nez p4, :cond_3

    .line 71
    .line 72
    sget-object p4, Lacuo;->a:Lacuo;

    .line 73
    .line 74
    :cond_3
    return-object p4
.end method

.method public final d(Landroid/view/Surface;)V
    .locals 5

    .line 1
    const-string v0, "surface"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-object v0, p0, Lxq;->b:Ljava/lang/Object;

    .line 7
    .line 8
    monitor-enter v0

    .line 9
    :try_start_0
    iget-object v1, p0, Lxq;->e:Ljava/util/Map;

    .line 10
    .line 11
    if-eqz v1, :cond_2

    .line 12
    .line 13
    invoke-interface {v1, p1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object v1

    .line 17
    check-cast v1, Lard;

    .line 18
    .line 19
    if-eqz v1, :cond_2

    .line 20
    .line 21
    iget-object v2, p0, Lxq;->d:Ljava/util/Map;

    .line 22
    .line 23
    invoke-interface {v2, p1}, Ljava/util/Map;->containsKey(Ljava/lang/Object;)Z

    .line 24
    .line 25
    .line 26
    move-result v3

    .line 27
    if-nez v3, :cond_2

    .line 28
    .line 29
    const-string v3, "CXCP"

    .line 30
    .line 31
    const/4 v4, 0x3

    .line 32
    invoke-static {v3, v4}, Lamq;->f(Ljava/lang/String;I)Z

    .line 33
    .line 34
    .line 35
    move-result v3

    .line 36
    if-eqz v3, :cond_0

    .line 37
    .line 38
    invoke-static {v1}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 39
    .line 40
    .line 41
    invoke-virtual {p0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 42
    .line 43
    .line 44
    :cond_0
    invoke-interface {v2, p1, v1}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 45
    .line 46
    .line 47
    :try_start_1
    invoke-virtual {v1}, Lard;->f()V
    :try_end_1
    .catch Larb; {:try_start_1 .. :try_end_1} :catch_0
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 48
    .line 49
    .line 50
    goto :goto_0

    .line 51
    :catch_0
    move-exception v1

    .line 52
    :try_start_2
    const-string v2, "CXCP"

    .line 53
    .line 54
    const/4 v3, 0x5

    .line 55
    invoke-static {v2, v3}, Lamq;->f(Ljava/lang/String;I)Z

    .line 56
    .line 57
    .line 58
    move-result v2

    .line 59
    if-eqz v2, :cond_1

    .line 60
    .line 61
    const-string v2, "CXCP"

    .line 62
    .line 63
    const-string v3, "Error when "

    .line 64
    .line 65
    const-string v4, " going to increase the use count."

    .line 66
    .line 67
    invoke-static {p1, v3, v4}, La;->ce(Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 68
    .line 69
    .line 70
    move-result-object p1

    .line 71
    invoke-static {v2, p1, v1}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 72
    .line 73
    .line 74
    :cond_1
    iget-object p0, p0, Lxq;->j:Lql;

    .line 75
    .line 76
    iget-object p1, v1, Larb;->a:Lard;

    .line 77
    .line 78
    const-string v1, "getDeferrableSurface(...)"

    .line 79
    .line 80
    invoke-static {p1, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 81
    .line 82
    .line 83
    invoke-virtual {p0, p1}, Lql;->d(Lard;)V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 84
    .line 85
    .line 86
    :cond_2
    :goto_0
    monitor-exit v0

    .line 87
    return-void

    .line 88
    :catchall_0
    move-exception p0

    .line 89
    monitor-exit v0

    .line 90
    throw p0
.end method

.method public final e()V
    .locals 3

    .line 1
    iget-object v0, p0, Lxq;->b:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    iget-object v1, p0, Lxq;->d:Ljava/util/Map;

    .line 5
    .line 6
    invoke-interface {v1}, Ljava/util/Map;->isEmpty()Z

    .line 7
    .line 8
    .line 9
    move-result v1

    .line 10
    if-eqz v1, :cond_1

    .line 11
    .line 12
    iget-object v1, p0, Lxq;->e:Ljava/util/Map;

    .line 13
    .line 14
    if-nez v1, :cond_1

    .line 15
    .line 16
    iget-boolean v1, p0, Lxq;->f:Z

    .line 17
    .line 18
    if-nez v1, :cond_1

    .line 19
    .line 20
    const-string v1, "CXCP"

    .line 21
    .line 22
    const/4 v2, 0x3

    .line 23
    invoke-static {v1, v2}, Lamq;->f(Ljava/lang/String;I)Z

    .line 24
    .line 25
    .line 26
    move-result v1

    .line 27
    if-eqz v1, :cond_0

    .line 28
    .line 29
    invoke-virtual {p0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 30
    .line 31
    .line 32
    :cond_0
    iget-object v1, p0, Lxq;->h:Lzq;

    .line 33
    .line 34
    invoke-virtual {v1}, Lzq;->a()Lzw;

    .line 35
    .line 36
    .line 37
    move-result-object v1

    .line 38
    iget-object v2, v1, Lzw;->b:Ljava/lang/Object;

    .line 39
    .line 40
    monitor-enter v2
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 41
    :try_start_1
    iget-object v1, v1, Lzw;->d:Ljava/util/Set;

    .line 42
    .line 43
    invoke-interface {v1, p0}, Ljava/util/Set;->remove(Ljava/lang/Object;)Z
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 44
    .line 45
    .line 46
    :try_start_2
    monitor-exit v2

    .line 47
    iget-object p0, p0, Lxq;->g:Ladby;

    .line 48
    .line 49
    if-eqz p0, :cond_1

    .line 50
    .line 51
    sget-object v1, Lactx;->a:Lactx;

    .line 52
    .line 53
    invoke-virtual {p0, v1}, Ladef;->S(Ljava/lang/Object;)Z

    .line 54
    .line 55
    .line 56
    goto :goto_0

    .line 57
    :catchall_0
    move-exception p0

    .line 58
    monitor-exit v2

    .line 59
    throw p0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 60
    :cond_1
    :goto_0
    monitor-exit v0

    .line 61
    return-void

    .line 62
    :catchall_1
    move-exception p0

    .line 63
    monitor-exit v0

    .line 64
    throw p0
.end method

.method public final f(Lahd;Ljava/util/List;)V
    .locals 2

    .line 1
    iget-object v0, p0, Lxq;->b:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    const/4 v1, 0x0

    .line 5
    :try_start_0
    iput-object v1, p0, Lxq;->e:Ljava/util/Map;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 6
    .line 7
    monitor-exit v0

    .line 8
    invoke-interface {p2}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 9
    .line 10
    .line 11
    move-result-object p2

    .line 12
    :goto_0
    invoke-interface {p2}, Ljava/util/Iterator;->hasNext()Z

    .line 13
    .line 14
    .line 15
    move-result v0

    .line 16
    if-eqz v0, :cond_0

    .line 17
    .line 18
    invoke-interface {p2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    check-cast v0, Labm;

    .line 23
    .line 24
    iget v0, v0, Labm;->a:I

    .line 25
    .line 26
    invoke-virtual {p1, v0, v1}, Lahd;->c(ILandroid/view/Surface;)V

    .line 27
    .line 28
    .line 29
    goto :goto_0

    .line 30
    :cond_0
    iget-object p1, p0, Lxq;->b:Ljava/lang/Object;

    .line 31
    .line 32
    monitor-enter p1

    .line 33
    const/4 p2, 0x0

    .line 34
    :try_start_1
    iput-boolean p2, p0, Lxq;->f:Z

    .line 35
    .line 36
    iput-object v1, p0, Lxq;->e:Ljava/util/Map;

    .line 37
    .line 38
    iget-object p2, p0, Lxq;->a:Lru;

    .line 39
    .line 40
    invoke-interface {p2}, Lru;->a()V

    .line 41
    .line 42
    .line 43
    invoke-virtual {p0}, Lxq;->e()V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 44
    .line 45
    .line 46
    monitor-exit p1

    .line 47
    return-void

    .line 48
    :catchall_0
    move-exception p0

    .line 49
    monitor-exit p1

    .line 50
    throw p0

    .line 51
    :catchall_1
    move-exception p0

    .line 52
    monitor-exit v0

    .line 53
    throw p0
.end method
