.class public final Ladmt;
.super Ladbi;
.source "PG"

# interfaces
.implements Laein;


# instance fields
.field public final b:Ladhd;

.field public final c:Ladbf;

.field private volatile cancellationRequested:Z

.field public final f:Ladbg;

.field public final g:Lactb;


# direct methods
.method public constructor <init>(Ladhd;Lactb;Lacwc;)V
    .locals 2

    .line 1
    const/4 v0, 0x0

    .line 2
    const/4 v1, 0x1

    .line 3
    invoke-direct {p0, p3, v0, v1}, Ladbi;-><init>(Lacwc;ZZ)V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Ladmt;->b:Ladhd;

    .line 7
    .line 8
    iput-object p2, p0, Ladmt;->g:Lactb;

    .line 9
    .line 10
    sget-object p1, Ladbh;->a:Ladbh;

    .line 11
    .line 12
    new-instance p2, Ladbf;

    .line 13
    .line 14
    const-wide/16 v0, 0x0

    .line 15
    .line 16
    invoke-direct {p2, v0, v1, p1}, Ladbf;-><init>(JLacyz;)V

    .line 17
    .line 18
    .line 19
    iput-object p2, p0, Ladmt;->c:Ladbf;

    .line 20
    .line 21
    iget-object p2, p0, Ladbi;->a:Lacwc;

    .line 22
    .line 23
    new-instance p3, Ladmr;

    .line 24
    .line 25
    invoke-direct {p3, p2, p0}, Ladmr;-><init>(Lacwc;Ladmt;)V

    .line 26
    .line 27
    .line 28
    new-instance p2, Ladbg;

    .line 29
    .line 30
    invoke-direct {p2, p3, p1}, Ladbg;-><init>(Ljava/lang/Object;Lacyz;)V

    .line 31
    .line 32
    .line 33
    iput-object p2, p0, Ladmt;->f:Ladbg;

    .line 34
    .line 35
    return-void
.end method


# virtual methods
.method public final synthetic a()V
    .locals 1

    .line 1
    const/4 v0, 0x1

    .line 2
    iput-boolean v0, p0, Ladmt;->cancellationRequested:Z

    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    invoke-virtual {p0, v0}, Ladef;->t(Ljava/util/concurrent/CancellationException;)V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public final b()V
    .locals 10

    .line 1
    :goto_0
    iget-object v0, p0, Ladmt;->c:Ladbf;

    .line 2
    .line 3
    iget-wide v1, v0, Ladbf;->b:J

    .line 4
    .line 5
    const-wide v3, 0x7fffffffffffffffL

    .line 6
    .line 7
    .line 8
    .line 9
    .line 10
    add-long v5, v1, v3

    .line 11
    .line 12
    const-wide/16 v7, 0x0

    .line 13
    .line 14
    cmp-long v9, v5, v7

    .line 15
    .line 16
    if-lez v9, :cond_0

    .line 17
    .line 18
    move-wide v3, v5

    .line 19
    :cond_0
    invoke-virtual {v0, v1, v2, v3, v4}, Ladbf;->d(JJ)Z

    .line 20
    .line 21
    .line 22
    move-result v0

    .line 23
    if-eqz v0, :cond_3

    .line 24
    .line 25
    cmp-long v0, v1, v7

    .line 26
    .line 27
    if-gtz v0, :cond_2

    .line 28
    .line 29
    :goto_1
    iget-object v0, p0, Ladmt;->f:Ladbg;

    .line 30
    .line 31
    const/4 v1, 0x0

    .line 32
    invoke-virtual {v0, v1}, Ladbg;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 33
    .line 34
    .line 35
    move-result-object v0

    .line 36
    check-cast v0, Lacvx;

    .line 37
    .line 38
    if-eqz v0, :cond_1

    .line 39
    .line 40
    sget-object p0, Lactx;->a:Lactx;

    .line 41
    .line 42
    invoke-interface {v0, p0}, Lacvx;->dp(Ljava/lang/Object;)V

    .line 43
    .line 44
    .line 45
    goto :goto_2

    .line 46
    :cond_1
    goto :goto_1

    .line 47
    :cond_2
    :goto_2
    return-void

    .line 48
    :cond_3
    goto :goto_0
.end method

.method public final l(Lacvx;)Ljava/lang/Object;
    .locals 7

    .line 1
    instance-of v0, p1, Ladms;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    move-object v0, p1

    .line 6
    check-cast v0, Ladms;

    .line 7
    .line 8
    iget v1, v0, Ladms;->c:I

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
    iput v1, v0, Ladms;->c:I

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    new-instance v0, Ladms;

    .line 21
    .line 22
    invoke-direct {v0, p0, p1}, Ladms;-><init>(Ladmt;Lacvx;)V

    .line 23
    .line 24
    .line 25
    :goto_0
    iget-object p1, v0, Ladms;->a:Ljava/lang/Object;

    .line 26
    .line 27
    sget-object v1, Lacwf;->a:Lacwf;

    .line 28
    .line 29
    iget v2, v0, Ladms;->c:I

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
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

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
    :try_start_1
    iput v3, v0, Ladms;->c:I

    .line 52
    .line 53
    iget-object p1, p0, Ladmt;->b:Ladhd;

    .line 54
    .line 55
    new-instance v2, Ladmq;

    .line 56
    .line 57
    invoke-direct {v2, p0}, Ladmq;-><init>(Ladmt;)V

    .line 58
    .line 59
    .line 60
    invoke-interface {p1, v2, v0}, Ladhd;->jS(Ladhe;Lacvx;)Ljava/lang/Object;

    .line 61
    .line 62
    .line 63
    move-result-object p1

    .line 64
    if-eq p1, v1, :cond_3

    .line 65
    .line 66
    sget-object p1, Lactx;->a:Lactx;
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 67
    .line 68
    :cond_3
    if-eq p1, v1, :cond_d

    .line 69
    .line 70
    :goto_1
    :try_start_2
    iget-object p1, p0, Ladmt;->g:Lactb;

    .line 71
    .line 72
    iget-object v0, p1, Lactb;->b:Ljava/util/Map;

    .line 73
    .line 74
    invoke-interface {v0}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 75
    .line 76
    .line 77
    move-result-object v0

    .line 78
    invoke-interface {v0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 79
    .line 80
    .line 81
    move-result-object v0

    .line 82
    :goto_2
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 83
    .line 84
    .line 85
    move-result v1

    .line 86
    if-nez v1, :cond_4

    .line 87
    .line 88
    iget-object v0, p1, Lactb;->f:Laawz;

    .line 89
    .line 90
    iget-object v1, p1, Lactb;->g:Laawz;

    .line 91
    .line 92
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 93
    .line 94
    .line 95
    move-result-object v1

    .line 96
    check-cast v1, Labhb;

    .line 97
    .line 98
    invoke-virtual {v0}, Laawz;->O()V

    .line 99
    .line 100
    .line 101
    iget-object v2, v0, Laawz;->b:Laaxe;

    .line 102
    .line 103
    check-cast v2, Labhg;

    .line 104
    .line 105
    sget-object v3, Labhg;->a:Labhg;

    .line 106
    .line 107
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 108
    .line 109
    .line 110
    iput-object v1, v2, Labhg;->d:Ljava/lang/Object;

    .line 111
    .line 112
    const/4 v1, 0x3

    .line 113
    iput v1, v2, Labhg;->c:I

    .line 114
    .line 115
    iget-object p1, p1, Lactb;->e:Lyco;

    .line 116
    .line 117
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 118
    .line 119
    .line 120
    move-result-object v0

    .line 121
    check-cast v0, Labhg;

    .line 122
    .line 123
    invoke-virtual {p1, v0}, Lyco;->n(Ljava/lang/Object;)Z

    .line 124
    .line 125
    .line 126
    goto/16 :goto_6

    .line 127
    .line 128
    :cond_4
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 129
    .line 130
    .line 131
    move-result-object v1

    .line 132
    check-cast v1, Ljava/util/Map$Entry;

    .line 133
    .line 134
    invoke-interface {v1}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 135
    .line 136
    .line 137
    move-result-object v2

    .line 138
    check-cast v2, Ljava/lang/Integer;

    .line 139
    .line 140
    invoke-virtual {v2}, Ljava/lang/Integer;->intValue()I

    .line 141
    .line 142
    .line 143
    invoke-interface {v1}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 144
    .line 145
    .line 146
    move-result-object v1

    .line 147
    check-cast v1, Laawz;

    .line 148
    .line 149
    iget-object v4, p1, Lactb;->c:Ljava/util/Map;

    .line 150
    .line 151
    invoke-interface {v4, v2}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 152
    .line 153
    .line 154
    move-result-object v2

    .line 155
    check-cast v2, Ljava/lang/StringBuilder;

    .line 156
    .line 157
    if-eqz v2, :cond_5

    .line 158
    .line 159
    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 160
    .line 161
    .line 162
    move-result-object v2

    .line 163
    goto :goto_3

    .line 164
    :cond_5
    const-string v2, ""

    .line 165
    .line 166
    :goto_3
    iget-object v4, v1, Laawz;->b:Laaxe;

    .line 167
    .line 168
    check-cast v4, Labgp;

    .line 169
    .line 170
    iget v5, v4, Labgp;->b:I

    .line 171
    .line 172
    and-int/lit8 v5, v5, 0x2

    .line 173
    .line 174
    if-eqz v5, :cond_7

    .line 175
    .line 176
    iget-object v4, v4, Labgp;->d:Labgs;

    .line 177
    .line 178
    if-nez v4, :cond_6

    .line 179
    .line 180
    sget-object v4, Labgs;->a:Labgs;

    .line 181
    .line 182
    :cond_6
    invoke-virtual {v4}, Laaxe;->q()Laawz;

    .line 183
    .line 184
    .line 185
    move-result-object v4

    .line 186
    goto :goto_4

    .line 187
    :cond_7
    sget-object v4, Labgs;->a:Labgs;

    .line 188
    .line 189
    invoke-virtual {v4}, Laaxe;->n()Laawz;

    .line 190
    .line 191
    .line 192
    move-result-object v4

    .line 193
    :goto_4
    invoke-virtual {v4}, Laawz;->O()V

    .line 194
    .line 195
    .line 196
    iget-object v5, v4, Laawz;->b:Laaxe;

    .line 197
    .line 198
    check-cast v5, Labgs;

    .line 199
    .line 200
    sget-object v6, Laayr;->a:Laayr;

    .line 201
    .line 202
    iput-object v6, v5, Labgs;->d:Laaxu;

    .line 203
    .line 204
    sget-object v5, Labhe;->a:Labhe;

    .line 205
    .line 206
    invoke-virtual {v5}, Laaxe;->n()Laawz;

    .line 207
    .line 208
    .line 209
    move-result-object v5

    .line 210
    invoke-virtual {v5}, Laawz;->O()V

    .line 211
    .line 212
    .line 213
    iget-object v6, v5, Laawz;->b:Laaxe;

    .line 214
    .line 215
    check-cast v6, Labhe;

    .line 216
    .line 217
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 218
    .line 219
    .line 220
    iput v3, v6, Labhe;->b:I

    .line 221
    .line 222
    iput-object v2, v6, Labhe;->c:Ljava/lang/Object;

    .line 223
    .line 224
    invoke-virtual {v4, v5}, Laawz;->cI(Laawz;)V

    .line 225
    .line 226
    .line 227
    invoke-virtual {v4}, Laawz;->J()Laaxe;

    .line 228
    .line 229
    .line 230
    move-result-object v2

    .line 231
    check-cast v2, Labgs;

    .line 232
    .line 233
    invoke-virtual {v1}, Laawz;->O()V

    .line 234
    .line 235
    .line 236
    iget-object v4, v1, Laawz;->b:Laaxe;

    .line 237
    .line 238
    check-cast v4, Labgp;

    .line 239
    .line 240
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 241
    .line 242
    .line 243
    iput-object v2, v4, Labgp;->d:Labgs;

    .line 244
    .line 245
    iget v2, v4, Labgp;->b:I

    .line 246
    .line 247
    or-int/lit8 v2, v2, 0x2

    .line 248
    .line 249
    iput v2, v4, Labgp;->b:I

    .line 250
    .line 251
    iget-object v2, p1, Lactb;->g:Laawz;

    .line 252
    .line 253
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 254
    .line 255
    .line 256
    move-result-object v1

    .line 257
    check-cast v1, Labgp;

    .line 258
    .line 259
    invoke-virtual {v2}, Laawz;->O()V

    .line 260
    .line 261
    .line 262
    iget-object v2, v2, Laawz;->b:Laaxe;

    .line 263
    .line 264
    check-cast v2, Labhb;

    .line 265
    .line 266
    sget-object v4, Labhb;->a:Labhb;

    .line 267
    .line 268
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 269
    .line 270
    .line 271
    iget-object v4, v2, Labhb;->c:Laaxu;

    .line 272
    .line 273
    invoke-interface {v4}, Laaxu;->c()Z

    .line 274
    .line 275
    .line 276
    move-result v5

    .line 277
    if-nez v5, :cond_8

    .line 278
    .line 279
    invoke-static {v4}, Laaxe;->E(Laaxu;)Laaxu;

    .line 280
    .line 281
    .line 282
    move-result-object v4

    .line 283
    iput-object v4, v2, Labhb;->c:Laaxu;

    .line 284
    .line 285
    :cond_8
    iget-object v2, v2, Labhb;->c:Laaxu;

    .line 286
    .line 287
    invoke-interface {v2, v1}, Laaxu;->add(Ljava/lang/Object;)Z
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 288
    .line 289
    .line 290
    goto/16 :goto_2

    .line 291
    .line 292
    :catchall_0
    move-exception p1

    .line 293
    iget-object p0, p0, Ladbi;->a:Lacwc;

    .line 294
    .line 295
    invoke-static {p0, p1}, Ladcl;->n(Lacwc;Ljava/lang/Throwable;)V

    .line 296
    .line 297
    .line 298
    goto :goto_6

    .line 299
    :catchall_1
    move-exception p1

    .line 300
    sget-boolean v0, Ladkr;->b:Z

    .line 301
    .line 302
    if-nez v0, :cond_9

    .line 303
    .line 304
    sget-boolean v0, Ladck;->b:Z

    .line 305
    .line 306
    if-nez v0, :cond_a

    .line 307
    .line 308
    :cond_9
    move-object v0, p1

    .line 309
    goto :goto_5

    .line 310
    :cond_a
    invoke-static {p1}, Ladmd;->c(Ljava/lang/Throwable;)Ljava/lang/Throwable;

    .line 311
    .line 312
    .line 313
    move-result-object v0

    .line 314
    :goto_5
    iget-boolean v1, p0, Ladmt;->cancellationRequested:Z

    .line 315
    .line 316
    if-eqz v1, :cond_b

    .line 317
    .line 318
    invoke-virtual {p0}, Ladef;->jO()Z

    .line 319
    .line 320
    .line 321
    move-result v1

    .line 322
    if-nez v1, :cond_b

    .line 323
    .line 324
    invoke-virtual {p0}, Ladef;->p()Ljava/util/concurrent/CancellationException;

    .line 325
    .line 326
    .line 327
    move-result-object v1

    .line 328
    if-eq v0, v1, :cond_c

    .line 329
    .line 330
    :cond_b
    :try_start_3
    iget-object v0, p0, Ladmt;->g:Lactb;

    .line 331
    .line 332
    iget-object v0, v0, Lactb;->e:Lyco;

    .line 333
    .line 334
    invoke-virtual {v0, p1}, Lyco;->o(Ljava/lang/Throwable;)Z
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_2

    .line 335
    .line 336
    .line 337
    goto :goto_6

    .line 338
    :catchall_2
    move-exception v0

    .line 339
    invoke-static {p1, v0}, Lzyn;->d(Ljava/lang/Throwable;Ljava/lang/Throwable;)V

    .line 340
    .line 341
    .line 342
    iget-object p0, p0, Ladbi;->a:Lacwc;

    .line 343
    .line 344
    invoke-static {p0, p1}, Ladcl;->n(Lacwc;Ljava/lang/Throwable;)V

    .line 345
    .line 346
    .line 347
    :cond_c
    :goto_6
    sget-object v1, Lactx;->a:Lactx;

    .line 348
    .line 349
    :cond_d
    return-object v1
.end method
