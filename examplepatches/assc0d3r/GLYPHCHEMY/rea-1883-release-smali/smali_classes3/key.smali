.class public final synthetic Lkey;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lwqz;


# virtual methods
.method public final apply(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 13

    .line 1
    check-cast p1, Lscn;

    .line 2
    .line 3
    sget-object p0, Lkez;->a:Lxhg;

    .line 4
    .line 5
    const/4 p0, 0x0

    .line 6
    if-eqz p1, :cond_8

    .line 7
    .line 8
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 9
    .line 10
    .line 11
    move-result-object v0

    .line 12
    sget-object v1, Lkez;->b:Lomh;

    .line 13
    .line 14
    invoke-interface {v1}, Lomh;->g()Ljava/lang/Object;

    .line 15
    .line 16
    .line 17
    move-result-object v1

    .line 18
    check-cast v1, Ljava/lang/Long;

    .line 19
    .line 20
    invoke-virtual {v1}, Ljava/lang/Long;->intValue()I

    .line 21
    .line 22
    .line 23
    move-result v1

    .line 24
    int-to-long v2, v1

    .line 25
    invoke-static {v2, v3}, Lj$/time/Duration;->ofDays(J)Lj$/time/Duration;

    .line 26
    .line 27
    .line 28
    move-result-object v2

    .line 29
    invoke-virtual {v0, v2}, Lj$/time/Instant;->minus(Lj$/time/temporal/TemporalAmount;)Lj$/time/Instant;

    .line 30
    .line 31
    .line 32
    move-result-object v2

    .line 33
    sget-object v3, Lsac;->c:Lsac;

    .line 34
    .line 35
    invoke-virtual {p1, v3, v2, v0}, Lscn;->g(Lrdg;Lj$/time/Instant;Lj$/time/Instant;)Lscx;

    .line 36
    .line 37
    .line 38
    move-result-object v3

    .line 39
    new-instance v4, Ljava/util/ArrayList;

    .line 40
    .line 41
    invoke-direct {v4}, Ljava/util/ArrayList;-><init>()V

    .line 42
    .line 43
    .line 44
    const/4 v0, 0x0

    .line 45
    :goto_0
    if-lt v0, v1, :cond_9

    .line 46
    .line 47
    :goto_1
    invoke-interface {v3}, Lscx;->hasNext()Z

    .line 48
    .line 49
    .line 50
    move-result v0

    .line 51
    if-eqz v0, :cond_7

    .line 52
    .line 53
    invoke-interface {v3}, Lscx;->next()Ljava/lang/Object;

    .line 54
    .line 55
    .line 56
    move-result-object v0

    .line 57
    move-object v5, v0

    .line 58
    check-cast v5, Lscw;

    .line 59
    .line 60
    iget-object v5, v5, Lscw;->a:Lj$/time/Instant;

    .line 61
    .line 62
    invoke-static {v2, v5}, Lj$/time/Duration;->between(Lj$/time/temporal/Temporal;Lj$/time/temporal/Temporal;)Lj$/time/Duration;

    .line 63
    .line 64
    .line 65
    move-result-object v5

    .line 66
    invoke-virtual {v5}, Lj$/time/Duration;->toDays()J

    .line 67
    .line 68
    .line 69
    move-result-wide v5

    .line 70
    long-to-int v5, v5

    .line 71
    if-ltz v5, :cond_6

    .line 72
    .line 73
    if-ge v5, v1, :cond_6

    .line 74
    .line 75
    :try_start_0
    check-cast v0, Lscw;

    .line 76
    .line 77
    iget-object v0, v0, Lscw;->c:[B

    .line 78
    .line 79
    invoke-static {}, Laawt;->a()Laawt;

    .line 80
    .line 81
    .line 82
    move-result-object v6

    .line 83
    sget-object v7, Lzmf;->a:Lzmf;

    .line 84
    .line 85
    invoke-static {v7, v0, v6}, Laaxe;->x(Laaxe;[BLaawt;)Laaxe;

    .line 86
    .line 87
    .line 88
    move-result-object v0

    .line 89
    check-cast v0, Lzmf;
    :try_end_0
    .catch Laaya; {:try_start_0 .. :try_end_0} :catch_0

    .line 90
    .line 91
    goto :goto_2

    .line 92
    :catch_0
    move-exception v0

    .line 93
    move-object v12, v0

    .line 94
    sget-object v0, Lkez;->a:Lxhg;

    .line 95
    .line 96
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 97
    .line 98
    .line 99
    move-result-object v6

    .line 100
    const/16 v10, 0x4d

    .line 101
    .line 102
    const-string v11, "TypingQualityStatsFetcher.java"

    .line 103
    .line 104
    const-string v7, "Failed to parse Counts data."

    .line 105
    .line 106
    const-string v8, "com/google/android/apps/inputmethod/libs/swissarmyknife/reportfiller/TypingQualityStatsFetcher"

    .line 107
    .line 108
    const-string v9, "fetchTypingQualityStats"

    .line 109
    .line 110
    invoke-static/range {v6 .. v12}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 111
    .line 112
    .line 113
    move-object v0, p0

    .line 114
    :goto_2
    if-eqz v0, :cond_6

    .line 115
    .line 116
    iget-object v0, v0, Lzmf;->b:Lznr;

    .line 117
    .line 118
    if-nez v0, :cond_0

    .line 119
    .line 120
    sget-object v0, Lznr;->a:Lznr;

    .line 121
    .line 122
    :cond_0
    invoke-interface {v4, v5}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 123
    .line 124
    .line 125
    move-result-object v5

    .line 126
    check-cast v5, Laawz;

    .line 127
    .line 128
    iget v6, v0, Lznr;->b:I

    .line 129
    .line 130
    and-int/lit8 v6, v6, 0x1

    .line 131
    .line 132
    if-eqz v6, :cond_1

    .line 133
    .line 134
    iget-object v6, v5, Laawz;->b:Laaxe;

    .line 135
    .line 136
    check-cast v6, Lznr;

    .line 137
    .line 138
    iget v6, v6, Lznr;->c:I

    .line 139
    .line 140
    iget v7, v0, Lznr;->c:I

    .line 141
    .line 142
    add-int/2addr v6, v7

    .line 143
    invoke-virtual {v5}, Laawz;->O()V

    .line 144
    .line 145
    .line 146
    iget-object v7, v5, Laawz;->b:Laaxe;

    .line 147
    .line 148
    check-cast v7, Lznr;

    .line 149
    .line 150
    iget v8, v7, Lznr;->b:I

    .line 151
    .line 152
    or-int/lit8 v8, v8, 0x1

    .line 153
    .line 154
    iput v8, v7, Lznr;->b:I

    .line 155
    .line 156
    iput v6, v7, Lznr;->c:I

    .line 157
    .line 158
    :cond_1
    iget v6, v0, Lznr;->b:I

    .line 159
    .line 160
    and-int/lit8 v6, v6, 0x2

    .line 161
    .line 162
    if-eqz v6, :cond_2

    .line 163
    .line 164
    iget-object v6, v5, Laawz;->b:Laaxe;

    .line 165
    .line 166
    check-cast v6, Lznr;

    .line 167
    .line 168
    iget v6, v6, Lznr;->d:I

    .line 169
    .line 170
    iget v7, v0, Lznr;->d:I

    .line 171
    .line 172
    add-int/2addr v6, v7

    .line 173
    invoke-virtual {v5}, Laawz;->O()V

    .line 174
    .line 175
    .line 176
    iget-object v7, v5, Laawz;->b:Laaxe;

    .line 177
    .line 178
    check-cast v7, Lznr;

    .line 179
    .line 180
    iget v8, v7, Lznr;->b:I

    .line 181
    .line 182
    or-int/lit8 v8, v8, 0x2

    .line 183
    .line 184
    iput v8, v7, Lznr;->b:I

    .line 185
    .line 186
    iput v6, v7, Lznr;->d:I

    .line 187
    .line 188
    :cond_2
    iget v6, v0, Lznr;->b:I

    .line 189
    .line 190
    and-int/lit8 v6, v6, 0x4

    .line 191
    .line 192
    if-eqz v6, :cond_3

    .line 193
    .line 194
    iget-object v6, v5, Laawz;->b:Laaxe;

    .line 195
    .line 196
    check-cast v6, Lznr;

    .line 197
    .line 198
    iget v6, v6, Lznr;->e:I

    .line 199
    .line 200
    iget v7, v0, Lznr;->e:I

    .line 201
    .line 202
    add-int/2addr v6, v7

    .line 203
    invoke-virtual {v5}, Laawz;->O()V

    .line 204
    .line 205
    .line 206
    iget-object v7, v5, Laawz;->b:Laaxe;

    .line 207
    .line 208
    check-cast v7, Lznr;

    .line 209
    .line 210
    iget v8, v7, Lznr;->b:I

    .line 211
    .line 212
    or-int/lit8 v8, v8, 0x4

    .line 213
    .line 214
    iput v8, v7, Lznr;->b:I

    .line 215
    .line 216
    iput v6, v7, Lznr;->e:I

    .line 217
    .line 218
    :cond_3
    iget v6, v0, Lznr;->b:I

    .line 219
    .line 220
    and-int/lit8 v6, v6, 0x8

    .line 221
    .line 222
    if-eqz v6, :cond_4

    .line 223
    .line 224
    iget-object v6, v5, Laawz;->b:Laaxe;

    .line 225
    .line 226
    check-cast v6, Lznr;

    .line 227
    .line 228
    iget v6, v6, Lznr;->f:I

    .line 229
    .line 230
    iget v7, v0, Lznr;->f:I

    .line 231
    .line 232
    add-int/2addr v6, v7

    .line 233
    invoke-virtual {v5}, Laawz;->O()V

    .line 234
    .line 235
    .line 236
    iget-object v7, v5, Laawz;->b:Laaxe;

    .line 237
    .line 238
    check-cast v7, Lznr;

    .line 239
    .line 240
    iget v8, v7, Lznr;->b:I

    .line 241
    .line 242
    or-int/lit8 v8, v8, 0x8

    .line 243
    .line 244
    iput v8, v7, Lznr;->b:I

    .line 245
    .line 246
    iput v6, v7, Lznr;->f:I

    .line 247
    .line 248
    :cond_4
    iget v6, v0, Lznr;->b:I

    .line 249
    .line 250
    and-int/lit8 v6, v6, 0x10

    .line 251
    .line 252
    if-eqz v6, :cond_5

    .line 253
    .line 254
    iget-object v6, v5, Laawz;->b:Laaxe;

    .line 255
    .line 256
    check-cast v6, Lznr;

    .line 257
    .line 258
    iget v6, v6, Lznr;->g:I

    .line 259
    .line 260
    iget v7, v0, Lznr;->g:I

    .line 261
    .line 262
    add-int/2addr v6, v7

    .line 263
    invoke-virtual {v5}, Laawz;->O()V

    .line 264
    .line 265
    .line 266
    iget-object v7, v5, Laawz;->b:Laaxe;

    .line 267
    .line 268
    check-cast v7, Lznr;

    .line 269
    .line 270
    iget v8, v7, Lznr;->b:I

    .line 271
    .line 272
    or-int/lit8 v8, v8, 0x10

    .line 273
    .line 274
    iput v8, v7, Lznr;->b:I

    .line 275
    .line 276
    iput v6, v7, Lznr;->g:I

    .line 277
    .line 278
    :cond_5
    iget v6, v0, Lznr;->b:I

    .line 279
    .line 280
    and-int/lit8 v6, v6, 0x20

    .line 281
    .line 282
    if-eqz v6, :cond_6

    .line 283
    .line 284
    iget-object v6, v5, Laawz;->b:Laaxe;

    .line 285
    .line 286
    check-cast v6, Lznr;

    .line 287
    .line 288
    iget v6, v6, Lznr;->h:I

    .line 289
    .line 290
    iget v0, v0, Lznr;->h:I

    .line 291
    .line 292
    add-int/2addr v6, v0

    .line 293
    invoke-virtual {v5}, Laawz;->O()V

    .line 294
    .line 295
    .line 296
    iget-object v0, v5, Laawz;->b:Laaxe;

    .line 297
    .line 298
    check-cast v0, Lznr;

    .line 299
    .line 300
    iget v5, v0, Lznr;->b:I

    .line 301
    .line 302
    or-int/lit8 v5, v5, 0x20

    .line 303
    .line 304
    iput v5, v0, Lznr;->b:I

    .line 305
    .line 306
    iput v6, v0, Lznr;->h:I

    .line 307
    .line 308
    :cond_6
    goto/16 :goto_1

    .line 309
    .line 310
    :cond_7
    invoke-static {v3}, Lnia;->a(Ljava/lang/AutoCloseable;)V

    .line 311
    .line 312
    .line 313
    invoke-static {p1}, Lnia;->a(Ljava/lang/AutoCloseable;)V

    .line 314
    .line 315
    .line 316
    invoke-static {v4}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 317
    .line 318
    .line 319
    move-result-object p0

    .line 320
    new-instance p1, Lkdb;

    .line 321
    .line 322
    const/16 v0, 0xd

    .line 323
    .line 324
    invoke-direct {p1, v0}, Lkdb;-><init>(I)V

    .line 325
    .line 326
    .line 327
    invoke-interface {p0, p1}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 328
    .line 329
    .line 330
    move-result-object p0

    .line 331
    invoke-interface {p0}, Lj$/util/stream/Stream;->toList()Ljava/util/List;

    .line 332
    .line 333
    .line 334
    move-result-object p0

    .line 335
    :cond_8
    return-object p0

    .line 336
    :cond_9
    sget-object v5, Lznr;->a:Lznr;

    .line 337
    .line 338
    invoke-virtual {v5}, Laaxe;->n()Laawz;

    .line 339
    .line 340
    .line 341
    move-result-object v5

    .line 342
    invoke-interface {v4, v5}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 343
    .line 344
    .line 345
    add-int/lit8 v0, v0, 0x1

    .line 346
    .line 347
    goto/16 :goto_0
.end method
