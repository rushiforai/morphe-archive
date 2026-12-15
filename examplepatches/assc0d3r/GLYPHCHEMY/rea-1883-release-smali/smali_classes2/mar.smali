.class public final synthetic Lmar;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lmav;


# instance fields
.field public final synthetic a:Lmaw;

.field public final synthetic b:Ljava/lang/String;

.field public final synthetic c:Llxp;

.field public final synthetic d:I

.field public final synthetic e:I

.field public final synthetic f:Lzrn;


# direct methods
.method public synthetic constructor <init>(Lmaw;Ljava/lang/String;Llxp;IILzrn;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lmar;->a:Lmaw;

    .line 5
    .line 6
    iput-object p2, p0, Lmar;->b:Ljava/lang/String;

    .line 7
    .line 8
    iput-object p3, p0, Lmar;->c:Llxp;

    .line 9
    .line 10
    iput p4, p0, Lmar;->d:I

    .line 11
    .line 12
    iput p5, p0, Lmar;->e:I

    .line 13
    .line 14
    iput-object p6, p0, Lmar;->f:Lzrn;

    .line 15
    .line 16
    return-void
.end method


# virtual methods
.method public final a(Lufn;)Lwrl;
    .locals 19

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    invoke-virtual/range {p1 .. p1}, Laaxe;->q()Laawz;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    iget-object v2, v0, Lmar;->b:Ljava/lang/String;

    .line 8
    .line 9
    iget-object v3, v0, Lmar;->c:Llxp;

    .line 10
    .line 11
    iget v4, v0, Lmar;->d:I

    .line 12
    .line 13
    invoke-static {v1, v2, v3, v4}, Lmaw;->q(Laawz;Ljava/lang/String;Llxp;I)Lufm;

    .line 14
    .line 15
    .line 16
    move-result-object v2

    .line 17
    if-nez v2, :cond_0

    .line 18
    .line 19
    sget-object v0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 20
    .line 21
    new-instance v1, Lwrl;

    .line 22
    .line 23
    move-object/from16 v2, p1

    .line 24
    .line 25
    invoke-direct {v1, v2, v0}, Lwrl;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 26
    .line 27
    .line 28
    return-object v1

    .line 29
    :cond_0
    iget v4, v0, Lmar;->e:I

    .line 30
    .line 31
    const/4 v5, 0x1

    .line 32
    if-nez v4, :cond_1

    .line 33
    .line 34
    move v4, v5

    .line 35
    goto :goto_0

    .line 36
    :cond_1
    const/4 v4, 0x0

    .line 37
    :goto_0
    invoke-virtual {v3}, Llxp;->a()Lufg;

    .line 38
    .line 39
    .line 40
    move-result-object v3

    .line 41
    iget-object v6, v3, Lufg;->e:Lufl;

    .line 42
    .line 43
    if-nez v6, :cond_2

    .line 44
    .line 45
    sget-object v6, Lufl;->a:Lufl;

    .line 46
    .line 47
    :cond_2
    iget-object v7, v0, Lmar;->a:Lmaw;

    .line 48
    .line 49
    iget v6, v6, Lufl;->c:I

    .line 50
    .line 51
    invoke-static {v6}, La;->au(I)I

    .line 52
    .line 53
    .line 54
    move-result v6

    .line 55
    const/4 v8, 0x4

    .line 56
    if-eqz v6, :cond_3

    .line 57
    .line 58
    if-ne v6, v8, :cond_3

    .line 59
    .line 60
    if-eqz v4, :cond_3

    .line 61
    .line 62
    iget-object v0, v7, Lmaw;->f:Lmax;

    .line 63
    .line 64
    invoke-virtual {v0, v2}, Lmax;->b(Lufm;)V

    .line 65
    .line 66
    .line 67
    iget-object v0, v7, Lmaw;->d:Llug;

    .line 68
    .line 69
    sget-object v2, Lufj;->cV:Lufj;

    .line 70
    .line 71
    invoke-interface {v0, v2}, Llug;->e(Lufj;)V

    .line 72
    .line 73
    .line 74
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 75
    .line 76
    .line 77
    move-result-object v0

    .line 78
    check-cast v0, Lufn;

    .line 79
    .line 80
    sget-object v1, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 81
    .line 82
    new-instance v2, Lwrl;

    .line 83
    .line 84
    invoke-direct {v2, v0, v1}, Lwrl;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 85
    .line 86
    .line 87
    goto/16 :goto_3

    .line 88
    .line 89
    :cond_3
    iget-object v0, v0, Lmar;->f:Lzrn;

    .line 90
    .line 91
    iget-object v6, v7, Lmaw;->e:Luev;

    .line 92
    .line 93
    invoke-interface {v6}, Luev;->a()J

    .line 94
    .line 95
    .line 96
    move-result-wide v9

    .line 97
    const-wide/16 v11, 0x0

    .line 98
    .line 99
    if-eqz v0, :cond_7

    .line 100
    .line 101
    iget-wide v13, v0, Lzrn;->c:J

    .line 102
    .line 103
    cmp-long v6, v13, v11

    .line 104
    .line 105
    move/from16 p1, v8

    .line 106
    .line 107
    move-wide v15, v9

    .line 108
    if-gtz v6, :cond_4

    .line 109
    .line 110
    iget-wide v8, v0, Lzrn;->d:J

    .line 111
    .line 112
    cmp-long v6, v8, v11

    .line 113
    .line 114
    if-lez v6, :cond_8

    .line 115
    .line 116
    :cond_4
    iget-object v3, v3, Lufg;->e:Lufl;

    .line 117
    .line 118
    if-nez v3, :cond_5

    .line 119
    .line 120
    sget-object v3, Lufl;->a:Lufl;

    .line 121
    .line 122
    :cond_5
    iget-wide v8, v0, Lzrn;->d:J

    .line 123
    .line 124
    invoke-virtual {v7, v13, v14, v8, v9}, Lmaw;->a(JJ)J

    .line 125
    .line 126
    .line 127
    move-result-wide v8

    .line 128
    const/4 v6, 0x2

    .line 129
    invoke-virtual {v7, v8, v9, v6, v5}, Lmaw;->m(JIZ)J

    .line 130
    .line 131
    .line 132
    move-result-wide v8

    .line 133
    iget v6, v3, Lufl;->c:I

    .line 134
    .line 135
    invoke-static {v6}, La;->au(I)I

    .line 136
    .line 137
    .line 138
    move-result v6

    .line 139
    if-eqz v6, :cond_9

    .line 140
    .line 141
    const/4 v10, 0x3

    .line 142
    if-ne v6, v10, :cond_9

    .line 143
    .line 144
    if-eqz v4, :cond_9

    .line 145
    .line 146
    iget-object v3, v3, Lufl;->d:Laawq;

    .line 147
    .line 148
    if-nez v3, :cond_6

    .line 149
    .line 150
    sget-object v3, Laawq;->a:Laawq;

    .line 151
    .line 152
    :cond_6
    invoke-static {v3}, Labai;->a(Laawq;)J

    .line 153
    .line 154
    .line 155
    move-result-wide v3

    .line 156
    invoke-virtual {v7, v3, v4, v10, v5}, Lmaw;->m(JIZ)J

    .line 157
    .line 158
    .line 159
    move-result-wide v3

    .line 160
    invoke-static {v3, v4, v8, v9}, Ljava/lang/Math;->max(JJ)J

    .line 161
    .line 162
    .line 163
    move-result-wide v8

    .line 164
    goto :goto_1

    .line 165
    :cond_7
    move/from16 p1, v8

    .line 166
    .line 167
    move-wide v15, v9

    .line 168
    :cond_8
    iget-object v3, v7, Lmaw;->c:Llty;

    .line 169
    .line 170
    invoke-interface {v3}, Llty;->d()F

    .line 171
    .line 172
    .line 173
    move-result v4

    .line 174
    float-to-double v4, v4

    .line 175
    const-wide/16 v8, 0x0

    .line 176
    .line 177
    invoke-static {v8, v9, v4, v5}, Ljava/lang/Math;->max(DD)D

    .line 178
    .line 179
    .line 180
    move-result-wide v4

    .line 181
    const-wide/high16 v8, 0x3ff0000000000000L    # 1.0

    .line 182
    .line 183
    invoke-static {v8, v9, v4, v5}, Ljava/lang/Math;->min(DD)D

    .line 184
    .line 185
    .line 186
    move-result-wide v4

    .line 187
    sget-object v6, Ljava/util/concurrent/TimeUnit;->SECONDS:Ljava/util/concurrent/TimeUnit;

    .line 188
    .line 189
    invoke-interface {v3}, Llty;->w()J

    .line 190
    .line 191
    .line 192
    move-result-wide v13

    .line 193
    invoke-virtual {v6, v13, v14}, Ljava/util/concurrent/TimeUnit;->toMillis(J)J

    .line 194
    .line 195
    .line 196
    move-result-wide v13

    .line 197
    long-to-double v13, v13

    .line 198
    sub-double v17, v8, v4

    .line 199
    .line 200
    add-double/2addr v4, v8

    .line 201
    mul-double/2addr v4, v13

    .line 202
    mul-double v13, v13, v17

    .line 203
    .line 204
    double-to-long v8, v13

    .line 205
    double-to-long v3, v4

    .line 206
    invoke-virtual {v7, v8, v9, v3, v4}, Lmaw;->a(JJ)J

    .line 207
    .line 208
    .line 209
    move-result-wide v8

    .line 210
    :cond_9
    :goto_1
    add-long v3, v15, v8

    .line 211
    .line 212
    invoke-static {v3, v4}, Labak;->b(J)Laazg;

    .line 213
    .line 214
    .line 215
    move-result-object v3

    .line 216
    invoke-virtual {v2}, Laaxe;->q()Laawz;

    .line 217
    .line 218
    .line 219
    move-result-object v2

    .line 220
    invoke-static/range {v15 .. v16}, Labak;->b(J)Laazg;

    .line 221
    .line 222
    .line 223
    move-result-object v4

    .line 224
    invoke-virtual {v2}, Laawz;->O()V

    .line 225
    .line 226
    .line 227
    iget-object v5, v2, Laawz;->b:Laaxe;

    .line 228
    .line 229
    check-cast v5, Lufm;

    .line 230
    .line 231
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 232
    .line 233
    .line 234
    iput-object v4, v5, Lufm;->k:Laazg;

    .line 235
    .line 236
    iget v4, v5, Lufm;->b:I

    .line 237
    .line 238
    or-int/lit8 v4, v4, 0x8

    .line 239
    .line 240
    iput v4, v5, Lufm;->b:I

    .line 241
    .line 242
    invoke-virtual {v2}, Laawz;->O()V

    .line 243
    .line 244
    .line 245
    iget-object v4, v2, Laawz;->b:Laaxe;

    .line 246
    .line 247
    check-cast v4, Lufm;

    .line 248
    .line 249
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 250
    .line 251
    .line 252
    iput-object v3, v4, Lufm;->l:Laazg;

    .line 253
    .line 254
    iget v3, v4, Lufm;->b:I

    .line 255
    .line 256
    or-int/lit8 v3, v3, 0x10

    .line 257
    .line 258
    iput v3, v4, Lufm;->b:I

    .line 259
    .line 260
    if-eqz v0, :cond_a

    .line 261
    .line 262
    iget-object v0, v0, Lzrn;->b:Ljava/lang/String;

    .line 263
    .line 264
    invoke-virtual {v2}, Laawz;->O()V

    .line 265
    .line 266
    .line 267
    iget-object v3, v2, Laawz;->b:Laaxe;

    .line 268
    .line 269
    check-cast v3, Lufm;

    .line 270
    .line 271
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 272
    .line 273
    .line 274
    iput-object v0, v3, Lufm;->m:Ljava/lang/String;

    .line 275
    .line 276
    invoke-virtual {v2}, Laawz;->O()V

    .line 277
    .line 278
    .line 279
    iget-object v0, v2, Laawz;->b:Laaxe;

    .line 280
    .line 281
    check-cast v0, Lufm;

    .line 282
    .line 283
    invoke-static/range {p1 .. p1}, La;->an(I)I

    .line 284
    .line 285
    .line 286
    move-result v3

    .line 287
    iput v3, v0, Lufm;->o:I

    .line 288
    .line 289
    goto :goto_2

    .line 290
    :cond_a
    invoke-virtual {v2}, Laawz;->O()V

    .line 291
    .line 292
    .line 293
    iget-object v0, v2, Laawz;->b:Laaxe;

    .line 294
    .line 295
    check-cast v0, Lufm;

    .line 296
    .line 297
    const/4 v3, 0x6

    .line 298
    invoke-static {v3}, La;->an(I)I

    .line 299
    .line 300
    .line 301
    move-result v3

    .line 302
    iput v3, v0, Lufm;->o:I

    .line 303
    .line 304
    :goto_2
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    .line 305
    .line 306
    .line 307
    move-result-object v0

    .line 308
    check-cast v0, Lufm;

    .line 309
    .line 310
    invoke-virtual {v1, v0}, Laawz;->bf(Lufm;)V

    .line 311
    .line 312
    .line 313
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 314
    .line 315
    .line 316
    move-result-object v1

    .line 317
    check-cast v1, Lufn;

    .line 318
    .line 319
    iget-object v2, v7, Lmaw;->f:Lmax;

    .line 320
    .line 321
    invoke-virtual {v2, v0, v11, v12}, Lmax;->c(Lufm;J)Z

    .line 322
    .line 323
    .line 324
    move-result v0

    .line 325
    if-nez v0, :cond_b

    .line 326
    .line 327
    sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 328
    .line 329
    new-instance v2, Lwrl;

    .line 330
    .line 331
    invoke-direct {v2, v1, v0}, Lwrl;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 332
    .line 333
    .line 334
    goto :goto_3

    .line 335
    :cond_b
    sget-object v0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 336
    .line 337
    new-instance v2, Lwrl;

    .line 338
    .line 339
    invoke-direct {v2, v1, v0}, Lwrl;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 340
    .line 341
    .line 342
    :goto_3
    move-object v1, v2

    .line 343
    return-object v1
.end method
