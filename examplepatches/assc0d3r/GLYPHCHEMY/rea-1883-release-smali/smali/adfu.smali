.class public final Ladfu;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ladfk;


# instance fields
.field public a:Ljava/lang/Object;

.field public b:Ladbs;

.field final synthetic c:Ladgb;


# direct methods
.method public constructor <init>(Ladgb;)V
    .locals 0

    .line 1
    iput-object p1, p0, Ladfu;->c:Ladgb;

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sget-object p1, Ladgd;->p:Ladme;

    .line 7
    .line 8
    iput-object p1, p0, Ladfu;->a:Ljava/lang/Object;

    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method public final F(Ladla;I)V
    .locals 0

    .line 1
    iget-object p0, p0, Ladfu;->b:Ladbs;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0, p1, p2}, Ladbs;->F(Ladla;I)V

    .line 6
    .line 7
    .line 8
    :cond_0
    return-void
.end method

.method public final a(Lacvx;)Ljava/lang/Object;
    .locals 19

    .line 1
    move-object/from16 v5, p0

    .line 2
    .line 3
    iget-object v0, v5, Ladfu;->a:Ljava/lang/Object;

    .line 4
    .line 5
    sget-object v1, Ladgd;->p:Ladme;

    .line 6
    .line 7
    const/4 v2, 0x1

    .line 8
    if-eq v0, v1, :cond_0

    .line 9
    .line 10
    iget-object v0, v5, Ladfu;->a:Ljava/lang/Object;

    .line 11
    .line 12
    sget-object v1, Ladgd;->l:Ladme;

    .line 13
    .line 14
    if-ne v0, v1, :cond_16

    .line 15
    .line 16
    :cond_0
    iget-object v0, v5, Ladfu;->c:Ladgb;

    .line 17
    .line 18
    iget-object v12, v0, Ladgb;->e:Ladbg;

    .line 19
    .line 20
    iget-object v1, v12, Ladbg;->a:Ljava/lang/Object;

    .line 21
    .line 22
    check-cast v1, Ladgk;

    .line 23
    .line 24
    :goto_0
    invoke-virtual {v0}, Ladgb;->x()Z

    .line 25
    .line 26
    .line 27
    move-result v3

    .line 28
    if-eqz v3, :cond_2

    .line 29
    .line 30
    sget-object v1, Ladgd;->l:Ladme;

    .line 31
    .line 32
    iput-object v1, v5, Ladfu;->a:Ljava/lang/Object;

    .line 33
    .line 34
    invoke-virtual {v0}, Ladgb;->l()Ljava/lang/Throwable;

    .line 35
    .line 36
    .line 37
    move-result-object v0

    .line 38
    if-nez v0, :cond_1

    .line 39
    .line 40
    const/4 v2, 0x0

    .line 41
    goto/16 :goto_8

    .line 42
    .line 43
    :cond_1
    invoke-static {v0}, Ladmd;->b(Ljava/lang/Throwable;)Ljava/lang/Throwable;

    .line 44
    .line 45
    .line 46
    move-result-object v0

    .line 47
    throw v0

    .line 48
    :cond_2
    iget-object v13, v0, Ladgb;->c:Ladbf;

    .line 49
    .line 50
    invoke-virtual {v13}, Ladbf;->b()J

    .line 51
    .line 52
    .line 53
    move-result-wide v3

    .line 54
    sget v6, Ladgd;->b:I

    .line 55
    .line 56
    int-to-long v14, v6

    .line 57
    div-long v6, v3, v14

    .line 58
    .line 59
    rem-long v8, v3, v14

    .line 60
    .line 61
    long-to-int v8, v8

    .line 62
    iget-wide v9, v1, Ladgk;->b:J

    .line 63
    .line 64
    cmp-long v9, v9, v6

    .line 65
    .line 66
    if-eqz v9, :cond_4

    .line 67
    .line 68
    invoke-virtual {v0, v6, v7, v1}, Ladgb;->o(JLadgk;)Ladgk;

    .line 69
    .line 70
    .line 71
    move-result-object v6

    .line 72
    if-eqz v6, :cond_3

    .line 73
    .line 74
    move-object v1, v6

    .line 75
    goto :goto_1

    .line 76
    :cond_3
    move-object v6, v0

    .line 77
    goto :goto_2

    .line 78
    :cond_4
    :goto_1
    const/4 v11, 0x0

    .line 79
    move-object v6, v0

    .line 80
    move-object v7, v1

    .line 81
    move-wide v9, v3

    .line 82
    invoke-virtual/range {v6 .. v11}, Ladgb;->k(Ladgk;IJLjava/lang/Object;)Ljava/lang/Object;

    .line 83
    .line 84
    .line 85
    move-result-object v0

    .line 86
    sget-object v7, Ladgd;->m:Ladme;

    .line 87
    .line 88
    if-eq v0, v7, :cond_18

    .line 89
    .line 90
    sget-object v9, Ladgd;->o:Ladme;

    .line 91
    .line 92
    if-ne v0, v9, :cond_6

    .line 93
    .line 94
    invoke-virtual {v6}, Ladgb;->c()J

    .line 95
    .line 96
    .line 97
    move-result-wide v7

    .line 98
    cmp-long v0, v3, v7

    .line 99
    .line 100
    if-gez v0, :cond_5

    .line 101
    .line 102
    invoke-virtual {v1}, Ladla;->o()V

    .line 103
    .line 104
    .line 105
    :cond_5
    :goto_2
    move-object v0, v6

    .line 106
    goto :goto_0

    .line 107
    :cond_6
    sget-object v10, Ladgd;->n:Ladme;

    .line 108
    .line 109
    if-ne v0, v10, :cond_15

    .line 110
    .line 111
    invoke-static/range {p1 .. p1}, Lzws;->D(Lacvx;)Lacvx;

    .line 112
    .line 113
    .line 114
    move-result-object v0

    .line 115
    invoke-static {v0}, Ladcl;->s(Lacvx;)Ladbs;

    .line 116
    .line 117
    .line 118
    move-result-object v11

    .line 119
    :try_start_0
    iput-object v11, v5, Ladfu;->b:Ladbs;

    .line 120
    .line 121
    move-object v0, v6

    .line 122
    move v2, v8

    .line 123
    invoke-virtual/range {v0 .. v5}, Ladgb;->k(Ladgk;IJLjava/lang/Object;)Ljava/lang/Object;

    .line 124
    .line 125
    .line 126
    move-result-object v6

    .line 127
    move v8, v2

    .line 128
    if-ne v6, v7, :cond_7

    .line 129
    .line 130
    invoke-interface {v5, v1, v8}, Ladfk;->F(Ladla;I)V

    .line 131
    .line 132
    .line 133
    goto/16 :goto_7

    .line 134
    .line 135
    :cond_7
    const/4 v8, 0x5

    .line 136
    const/4 v2, 0x0

    .line 137
    if-ne v6, v9, :cond_13

    .line 138
    .line 139
    invoke-virtual {v0}, Ladgb;->c()J

    .line 140
    .line 141
    .line 142
    move-result-wide v16

    .line 143
    cmp-long v3, v3, v16

    .line 144
    .line 145
    if-gez v3, :cond_8

    .line 146
    .line 147
    invoke-virtual {v1}, Ladla;->o()V

    .line 148
    .line 149
    .line 150
    :cond_8
    iget-object v1, v12, Ladbg;->a:Ljava/lang/Object;

    .line 151
    .line 152
    check-cast v1, Ladgk;

    .line 153
    .line 154
    :goto_3
    invoke-virtual {v0}, Ladgb;->x()Z

    .line 155
    .line 156
    .line 157
    move-result v3

    .line 158
    if-eqz v3, :cond_c

    .line 159
    .line 160
    iget-object v1, v5, Ladfu;->b:Ladbs;

    .line 161
    .line 162
    if-nez v1, :cond_9

    .line 163
    .line 164
    invoke-static {}, Lacyo;->g()V

    .line 165
    .line 166
    .line 167
    :cond_9
    iput-object v2, v5, Ladfu;->b:Ladbs;

    .line 168
    .line 169
    sget-object v2, Ladgd;->l:Ladme;

    .line 170
    .line 171
    iput-object v2, v5, Ladfu;->a:Ljava/lang/Object;

    .line 172
    .line 173
    invoke-virtual {v0}, Ladgb;->l()Ljava/lang/Throwable;

    .line 174
    .line 175
    .line 176
    move-result-object v0

    .line 177
    if-nez v0, :cond_a

    .line 178
    .line 179
    sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 180
    .line 181
    invoke-interface {v1, v0}, Lacvx;->dp(Ljava/lang/Object;)V

    .line 182
    .line 183
    .line 184
    goto/16 :goto_7

    .line 185
    .line 186
    :cond_a
    sget-boolean v2, Ladck;->b:Z

    .line 187
    .line 188
    if-eqz v2, :cond_b

    .line 189
    .line 190
    instance-of v2, v1, Lacwp;

    .line 191
    .line 192
    if-eqz v2, :cond_b

    .line 193
    .line 194
    invoke-static {v0, v1}, Ladmd;->a(Ljava/lang/Throwable;Lacwp;)Ljava/lang/Throwable;

    .line 195
    .line 196
    .line 197
    move-result-object v0

    .line 198
    :cond_b
    invoke-static {v0}, Lacsp;->O(Ljava/lang/Throwable;)Ljava/lang/Object;

    .line 199
    .line 200
    .line 201
    move-result-object v0

    .line 202
    invoke-interface {v1, v0}, Lacvx;->dp(Ljava/lang/Object;)V

    .line 203
    .line 204
    .line 205
    goto/16 :goto_7

    .line 206
    .line 207
    :cond_c
    invoke-virtual {v13}, Ladbf;->b()J

    .line 208
    .line 209
    .line 210
    move-result-wide v3

    .line 211
    move-wide/from16 v16, v3

    .line 212
    .line 213
    div-long v2, v16, v14

    .line 214
    .line 215
    move-object/from16 v18, v13

    .line 216
    .line 217
    rem-long v12, v16, v14

    .line 218
    .line 219
    long-to-int v6, v12

    .line 220
    iget-wide v12, v1, Ladgk;->b:J

    .line 221
    .line 222
    cmp-long v12, v12, v2

    .line 223
    .line 224
    if-eqz v12, :cond_e

    .line 225
    .line 226
    invoke-virtual {v0, v2, v3, v1}, Ladgb;->o(JLadgk;)Ladgk;

    .line 227
    .line 228
    .line 229
    move-result-object v2

    .line 230
    if-eqz v2, :cond_d

    .line 231
    .line 232
    move-object v1, v2

    .line 233
    goto :goto_4

    .line 234
    :cond_d
    const/4 v12, 0x0

    .line 235
    goto :goto_5

    .line 236
    :cond_e
    :goto_4
    move v2, v6

    .line 237
    move-wide/from16 v3, v16

    .line 238
    .line 239
    const/4 v12, 0x0

    .line 240
    invoke-virtual/range {v0 .. v5}, Ladgb;->k(Ladgk;IJLjava/lang/Object;)Ljava/lang/Object;

    .line 241
    .line 242
    .line 243
    move-result-object v6

    .line 244
    move-wide/from16 v16, v3

    .line 245
    .line 246
    if-ne v6, v7, :cond_f

    .line 247
    .line 248
    invoke-interface {v5, v1, v2}, Ladfk;->F(Ladla;I)V

    .line 249
    .line 250
    .line 251
    goto :goto_7

    .line 252
    :cond_f
    if-ne v6, v9, :cond_11

    .line 253
    .line 254
    invoke-virtual {v0}, Ladgb;->c()J

    .line 255
    .line 256
    .line 257
    move-result-wide v2

    .line 258
    cmp-long v2, v16, v2

    .line 259
    .line 260
    if-gez v2, :cond_10

    .line 261
    .line 262
    invoke-virtual {v1}, Ladla;->o()V

    .line 263
    .line 264
    .line 265
    :cond_10
    :goto_5
    move-object v2, v12

    .line 266
    move-object/from16 v13, v18

    .line 267
    .line 268
    goto :goto_3

    .line 269
    :cond_11
    if-eq v6, v10, :cond_12

    .line 270
    .line 271
    invoke-virtual {v1}, Ladla;->o()V

    .line 272
    .line 273
    .line 274
    iput-object v6, v5, Ladfu;->a:Ljava/lang/Object;

    .line 275
    .line 276
    iput-object v12, v5, Ladfu;->b:Ladbs;

    .line 277
    .line 278
    sget-object v1, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 279
    .line 280
    iget-object v0, v0, Ladgb;->a:Lacxs;

    .line 281
    .line 282
    if-eqz v0, :cond_14

    .line 283
    .line 284
    new-instance v2, Lzsd;

    .line 285
    .line 286
    invoke-direct {v2, v0, v6, v8}, Lzsd;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 287
    .line 288
    .line 289
    goto :goto_6

    .line 290
    :cond_12
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 291
    .line 292
    const-string v1, "unexpected"

    .line 293
    .line 294
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 295
    .line 296
    .line 297
    throw v0

    .line 298
    :cond_13
    move-object v12, v2

    .line 299
    invoke-virtual {v1}, Ladla;->o()V

    .line 300
    .line 301
    .line 302
    iput-object v6, v5, Ladfu;->a:Ljava/lang/Object;

    .line 303
    .line 304
    iput-object v12, v5, Ladfu;->b:Ladbs;

    .line 305
    .line 306
    sget-object v1, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 307
    .line 308
    iget-object v0, v0, Ladgb;->a:Lacxs;

    .line 309
    .line 310
    if-eqz v0, :cond_14

    .line 311
    .line 312
    new-instance v2, Lzsd;

    .line 313
    .line 314
    invoke-direct {v2, v0, v6, v8}, Lzsd;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 315
    .line 316
    .line 317
    goto :goto_6

    .line 318
    :cond_14
    move-object v2, v12

    .line 319
    :goto_6
    invoke-virtual {v11, v1, v2}, Ladbs;->h(Ljava/lang/Object;Lacxx;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 320
    .line 321
    .line 322
    :goto_7
    invoke-virtual {v11}, Ladbs;->n()Ljava/lang/Object;

    .line 323
    .line 324
    .line 325
    move-result-object v0

    .line 326
    sget-object v1, Lacwf;->a:Lacwf;

    .line 327
    .line 328
    if-ne v0, v1, :cond_17

    .line 329
    .line 330
    if-nez p1, :cond_17

    .line 331
    .line 332
    const-string v1, "frame"

    .line 333
    .line 334
    invoke-static {v1}, Lacyo;->i(Ljava/lang/String;)V

    .line 335
    .line 336
    .line 337
    goto :goto_9

    .line 338
    :catchall_0
    move-exception v0

    .line 339
    invoke-virtual {v11}, Ladbs;->C()V

    .line 340
    .line 341
    .line 342
    throw v0

    .line 343
    :cond_15
    invoke-virtual {v1}, Ladla;->o()V

    .line 344
    .line 345
    .line 346
    iput-object v0, v5, Ladfu;->a:Ljava/lang/Object;

    .line 347
    .line 348
    :cond_16
    :goto_8
    invoke-static {v2}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 349
    .line 350
    .line 351
    move-result-object v0

    .line 352
    :cond_17
    :goto_9
    return-object v0

    .line 353
    :cond_18
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 354
    .line 355
    const-string v1, "unreachable"

    .line 356
    .line 357
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 358
    .line 359
    .line 360
    throw v0
.end method

.method public final b()Ljava/lang/Object;
    .locals 2

    .line 1
    iget-object v0, p0, Ladfu;->a:Ljava/lang/Object;

    .line 2
    .line 3
    sget-object v1, Ladgd;->p:Ladme;

    .line 4
    .line 5
    if-eq v0, v1, :cond_1

    .line 6
    .line 7
    iput-object v1, p0, Ladfu;->a:Ljava/lang/Object;

    .line 8
    .line 9
    sget-object v1, Ladgd;->l:Ladme;

    .line 10
    .line 11
    if-eq v0, v1, :cond_0

    .line 12
    .line 13
    return-object v0

    .line 14
    :cond_0
    iget-object p0, p0, Ladfu;->c:Ladgb;

    .line 15
    .line 16
    invoke-virtual {p0}, Ladgb;->m()Ljava/lang/Throwable;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    invoke-static {p0}, Ladmd;->b(Ljava/lang/Throwable;)Ljava/lang/Throwable;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    throw p0

    .line 25
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 26
    .line 27
    const-string v0, "`hasNext()` has not been invoked"

    .line 28
    .line 29
    invoke-direct {p0, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 30
    .line 31
    .line 32
    throw p0
.end method
