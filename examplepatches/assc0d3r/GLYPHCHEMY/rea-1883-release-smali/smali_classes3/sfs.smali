.class public final Lsfs;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public a:Ljava/lang/String;

.field public b:J

.field public c:J

.field private d:I

.field private e:Lj$/time/Instant;

.field private f:Lj$/time/Instant;

.field private final g:Ljava/util/List;


# direct methods
.method public constructor <init>()V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    const-string v0, ""

    .line 5
    .line 6
    iput-object v0, p0, Lsfs;->a:Ljava/lang/String;

    .line 7
    .line 8
    sget-object v0, Lj$/time/Instant;->EPOCH:Lj$/time/Instant;

    .line 9
    .line 10
    const-string v1, "EPOCH"

    .line 11
    .line 12
    invoke-static {v0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 13
    .line 14
    .line 15
    iput-object v0, p0, Lsfs;->e:Lj$/time/Instant;

    .line 16
    .line 17
    sget-object v0, Lj$/time/Instant;->EPOCH:Lj$/time/Instant;

    .line 18
    .line 19
    invoke-static {v0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 20
    .line 21
    .line 22
    iput-object v0, p0, Lsfs;->f:Lj$/time/Instant;

    .line 23
    .line 24
    new-instance v0, Ljava/util/ArrayList;

    .line 25
    .line 26
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 27
    .line 28
    .line 29
    iput-object v0, p0, Lsfs;->g:Ljava/util/List;

    .line 30
    .line 31
    return-void
.end method


# virtual methods
.method public final a()Lsft;
    .locals 10

    .line 1
    iget-object v0, p0, Lsfs;->a:Ljava/lang/String;

    .line 2
    .line 3
    invoke-interface {v0}, Ljava/lang/CharSequence;->length()I

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    const-string v1, "Failed requirement."

    .line 8
    .line 9
    if-lez v0, :cond_f

    .line 10
    .line 11
    iget-object v0, p0, Lsfs;->e:Lj$/time/Instant;

    .line 12
    .line 13
    sget-object v2, Lj$/time/Instant;->EPOCH:Lj$/time/Instant;

    .line 14
    .line 15
    invoke-static {v0, v2}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 16
    .line 17
    .line 18
    move-result v0

    .line 19
    if-nez v0, :cond_e

    .line 20
    .line 21
    iget-object v0, p0, Lsfs;->f:Lj$/time/Instant;

    .line 22
    .line 23
    sget-object v2, Lj$/time/Instant;->EPOCH:Lj$/time/Instant;

    .line 24
    .line 25
    invoke-static {v0, v2}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 26
    .line 27
    .line 28
    move-result v0

    .line 29
    if-nez v0, :cond_d

    .line 30
    .line 31
    iget-object v0, p0, Lsfs;->g:Ljava/util/List;

    .line 32
    .line 33
    invoke-interface {v0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 34
    .line 35
    .line 36
    move-result-object v2

    .line 37
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 38
    .line 39
    .line 40
    move-result v3

    .line 41
    if-eqz v3, :cond_c

    .line 42
    .line 43
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 44
    .line 45
    .line 46
    move-result-object v3

    .line 47
    check-cast v3, Ljava/lang/Comparable;

    .line 48
    .line 49
    :goto_0
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 50
    .line 51
    .line 52
    move-result v4

    .line 53
    if-eqz v4, :cond_1

    .line 54
    .line 55
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 56
    .line 57
    .line 58
    move-result-object v4

    .line 59
    check-cast v4, Ljava/lang/Comparable;

    .line 60
    .line 61
    invoke-interface {v3, v4}, Ljava/lang/Comparable;->compareTo(Ljava/lang/Object;)I

    .line 62
    .line 63
    .line 64
    move-result v5

    .line 65
    if-gez v5, :cond_0

    .line 66
    .line 67
    move-object v3, v4

    .line 68
    :cond_0
    goto :goto_0

    .line 69
    :cond_1
    check-cast v3, Lj$/time/Instant;

    .line 70
    .line 71
    iget-object v2, p0, Lsfs;->f:Lj$/time/Instant;

    .line 72
    .line 73
    invoke-static {v2, v3}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 74
    .line 75
    .line 76
    move-result v2

    .line 77
    if-nez v2, :cond_2

    .line 78
    .line 79
    iget-object v2, p0, Lsfs;->f:Lj$/time/Instant;

    .line 80
    .line 81
    invoke-virtual {v2, v3}, Lj$/time/Instant;->isAfter(Lj$/time/Instant;)Z

    .line 82
    .line 83
    .line 84
    move-result v2

    .line 85
    if-nez v2, :cond_2

    .line 86
    .line 87
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 88
    .line 89
    invoke-direct {p0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 90
    .line 91
    .line 92
    throw p0

    .line 93
    :cond_2
    sget-object v1, Lsgo;->a:Lsgo;

    .line 94
    .line 95
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 96
    .line 97
    .line 98
    move-result-object v1

    .line 99
    invoke-static {v1}, Lnrp;->Q(Laawz;)Lsgm;

    .line 100
    .line 101
    .line 102
    move-result-object v1

    .line 103
    iget-object v2, p0, Lsfs;->a:Ljava/lang/String;

    .line 104
    .line 105
    invoke-virtual {v1, v2}, Lsgm;->f(Ljava/lang/String;)V

    .line 106
    .line 107
    .line 108
    iget v2, p0, Lsfs;->d:I

    .line 109
    .line 110
    invoke-virtual {v1, v2}, Lsgm;->c(I)V

    .line 111
    .line 112
    .line 113
    iget-object v2, p0, Lsfs;->e:Lj$/time/Instant;

    .line 114
    .line 115
    invoke-static {v2}, Laats;->c(Lj$/time/Instant;)Laazg;

    .line 116
    .line 117
    .line 118
    move-result-object v2

    .line 119
    invoke-virtual {v1, v2}, Lsgm;->d(Laazg;)V

    .line 120
    .line 121
    .line 122
    iget-wide v2, p0, Lsfs;->b:J

    .line 123
    .line 124
    invoke-virtual {v1, v2, v3}, Lsgm;->e(J)V

    .line 125
    .line 126
    .line 127
    iget-object v2, p0, Lsfs;->f:Lj$/time/Instant;

    .line 128
    .line 129
    invoke-static {v2}, Laats;->c(Lj$/time/Instant;)Laazg;

    .line 130
    .line 131
    .line 132
    move-result-object v2

    .line 133
    invoke-virtual {v1, v2}, Lsgm;->g(Laazg;)V

    .line 134
    .line 135
    .line 136
    iget-wide v2, p0, Lsfs;->c:J

    .line 137
    .line 138
    invoke-virtual {v1, v2, v3}, Lsgm;->h(J)V

    .line 139
    .line 140
    .line 141
    const/16 v2, 0x23

    .line 142
    .line 143
    new-array v3, v2, [I

    .line 144
    .line 145
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 146
    .line 147
    .line 148
    move-result-object v0

    .line 149
    :goto_1
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 150
    .line 151
    .line 152
    move-result v4

    .line 153
    const/4 v5, 0x1

    .line 154
    if-eqz v4, :cond_4

    .line 155
    .line 156
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 157
    .line 158
    .line 159
    move-result-object v4

    .line 160
    check-cast v4, Lj$/time/Instant;

    .line 161
    .line 162
    iget-object v6, p0, Lsfs;->f:Lj$/time/Instant;

    .line 163
    .line 164
    invoke-static {v6}, Lnrp;->R(Lj$/time/Instant;)J

    .line 165
    .line 166
    .line 167
    move-result-wide v6

    .line 168
    invoke-static {v4}, Lnrp;->R(Lj$/time/Instant;)J

    .line 169
    .line 170
    .line 171
    move-result-wide v8

    .line 172
    sub-long/2addr v6, v8

    .line 173
    const-wide/16 v8, 0x0

    .line 174
    .line 175
    cmp-long v4, v6, v8

    .line 176
    .line 177
    if-ltz v4, :cond_3

    .line 178
    .line 179
    const-wide/16 v8, 0x23

    .line 180
    .line 181
    cmp-long v4, v6, v8

    .line 182
    .line 183
    if-gez v4, :cond_3

    .line 184
    .line 185
    long-to-int v4, v6

    .line 186
    aget v6, v3, v4

    .line 187
    .line 188
    add-int/2addr v6, v5

    .line 189
    aput v6, v3, v4

    .line 190
    .line 191
    :cond_3
    goto :goto_1

    .line 192
    :cond_4
    invoke-virtual {v1}, Lsgm;->j()V

    .line 193
    .line 194
    .line 195
    const/16 p0, 0x22

    .line 196
    .line 197
    :goto_2
    if-ltz p0, :cond_b

    .line 198
    .line 199
    aget v0, v3, p0

    .line 200
    .line 201
    if-nez v0, :cond_5

    .line 202
    .line 203
    add-int/lit8 p0, p0, -0x1

    .line 204
    .line 205
    goto :goto_2

    .line 206
    :cond_5
    add-int/2addr p0, v5

    .line 207
    if-ltz p0, :cond_a

    .line 208
    .line 209
    if-nez p0, :cond_6

    .line 210
    .line 211
    sget-object p0, Lacuo;->a:Lacuo;

    .line 212
    .line 213
    goto :goto_4

    .line 214
    :cond_6
    if-lt p0, v2, :cond_7

    .line 215
    .line 216
    invoke-static {v3}, Lacsp;->r([I)Ljava/util/List;

    .line 217
    .line 218
    .line 219
    move-result-object p0

    .line 220
    goto :goto_4

    .line 221
    :cond_7
    const/4 v0, 0x0

    .line 222
    if-ne p0, v5, :cond_8

    .line 223
    .line 224
    aget p0, v3, v0

    .line 225
    .line 226
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 227
    .line 228
    .line 229
    move-result-object p0

    .line 230
    invoke-static {p0}, Lzws;->aj(Ljava/lang/Object;)Ljava/util/List;

    .line 231
    .line 232
    .line 233
    move-result-object p0

    .line 234
    goto :goto_4

    .line 235
    :cond_8
    new-instance v4, Ljava/util/ArrayList;

    .line 236
    .line 237
    invoke-direct {v4, p0}, Ljava/util/ArrayList;-><init>(I)V

    .line 238
    .line 239
    .line 240
    move v6, v0

    .line 241
    :goto_3
    if-ge v0, v2, :cond_9

    .line 242
    .line 243
    aget v7, v3, v0

    .line 244
    .line 245
    invoke-static {v7}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 246
    .line 247
    .line 248
    move-result-object v7

    .line 249
    invoke-virtual {v4, v7}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 250
    .line 251
    .line 252
    add-int/2addr v6, v5

    .line 253
    if-eq v6, p0, :cond_9

    .line 254
    .line 255
    add-int/lit8 v0, v0, 0x1

    .line 256
    .line 257
    goto :goto_3

    .line 258
    :cond_9
    move-object p0, v4

    .line 259
    goto :goto_4

    .line 260
    :cond_a
    const-string v0, "Requested element count "

    .line 261
    .line 262
    const-string v1, " is less than zero."

    .line 263
    .line 264
    invoke-static {p0, v0, v1}, La;->cb(ILjava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 265
    .line 266
    .line 267
    move-result-object p0

    .line 268
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 269
    .line 270
    invoke-direct {v0, p0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 271
    .line 272
    .line 273
    throw v0

    .line 274
    :cond_b
    sget-object p0, Lacuo;->a:Lacuo;

    .line 275
    .line 276
    :goto_4
    invoke-virtual {v1, p0}, Lsgm;->i(Ljava/lang/Iterable;)V

    .line 277
    .line 278
    .line 279
    invoke-virtual {v1}, Lsgm;->a()Lsgo;

    .line 280
    .line 281
    .line 282
    move-result-object p0

    .line 283
    new-instance v0, Lsft;

    .line 284
    .line 285
    invoke-direct {v0, p0}, Lsft;-><init>(Lsgo;)V

    .line 286
    .line 287
    .line 288
    return-object v0

    .line 289
    :cond_c
    new-instance p0, Ljava/util/NoSuchElementException;

    .line 290
    .line 291
    invoke-direct {p0}, Ljava/util/NoSuchElementException;-><init>()V

    .line 292
    .line 293
    .line 294
    throw p0

    .line 295
    :cond_d
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 296
    .line 297
    invoke-direct {p0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 298
    .line 299
    .line 300
    throw p0

    .line 301
    :cond_e
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 302
    .line 303
    invoke-direct {p0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 304
    .line 305
    .line 306
    throw p0

    .line 307
    :cond_f
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 308
    .line 309
    invoke-direct {p0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 310
    .line 311
    .line 312
    throw p0
.end method

.method public final b(Lj$/time/Instant;)V
    .locals 1

    .line 1
    const-string v0, "usageAt"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Lsfs;->g:Ljava/util/List;

    .line 7
    .line 8
    invoke-interface {p0, p1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method public final c()V
    .locals 1

    .line 1
    const/4 v0, 0x1

    .line 2
    iput v0, p0, Lsfs;->d:I

    .line 3
    .line 4
    return-void
.end method

.method public final d(Lj$/time/Instant;)V
    .locals 1

    .line 1
    const-string v0, "firstUsageTimestamp"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lsfs;->e:Lj$/time/Instant;

    .line 7
    .line 8
    return-void
.end method

.method public final e(Lj$/time/Instant;)V
    .locals 1

    .line 1
    const-string v0, "lastUsageTimestamp"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lsfs;->f:Lj$/time/Instant;

    .line 7
    .line 8
    return-void
.end method
