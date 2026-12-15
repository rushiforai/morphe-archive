.class public final synthetic Lman;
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


# direct methods
.method public synthetic constructor <init>(Lmaw;Ljava/lang/String;Llxp;II)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lman;->a:Lmaw;

    .line 5
    .line 6
    iput-object p2, p0, Lman;->b:Ljava/lang/String;

    .line 7
    .line 8
    iput-object p3, p0, Lman;->c:Llxp;

    .line 9
    .line 10
    iput p4, p0, Lman;->d:I

    .line 11
    .line 12
    iput p5, p0, Lman;->e:I

    .line 13
    .line 14
    return-void
.end method


# virtual methods
.method public final a(Lufn;)Lwrl;
    .locals 18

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
    iget-object v2, v0, Lman;->b:Ljava/lang/String;

    .line 8
    .line 9
    iget-object v3, v0, Lman;->c:Llxp;

    .line 10
    .line 11
    iget v4, v0, Lman;->d:I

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
    iget-object v4, v0, Lman;->a:Lmaw;

    .line 30
    .line 31
    invoke-virtual {v3}, Llxp;->c()Lufi;

    .line 32
    .line 33
    .line 34
    move-result-object v5

    .line 35
    iget v6, v5, Lufi;->b:I

    .line 36
    .line 37
    const/4 v7, 0x1

    .line 38
    and-int/2addr v6, v7

    .line 39
    if-eqz v6, :cond_b

    .line 40
    .line 41
    iget v0, v0, Lman;->e:I

    .line 42
    .line 43
    invoke-static {v5}, Lmaw;->i(Lufi;)Z

    .line 44
    .line 45
    .line 46
    move-result v6

    .line 47
    if-eqz v6, :cond_1

    .line 48
    .line 49
    if-nez v0, :cond_1

    .line 50
    .line 51
    iget-object v0, v4, Lmaw;->f:Lmax;

    .line 52
    .line 53
    invoke-virtual {v0, v2}, Lmax;->b(Lufm;)V

    .line 54
    .line 55
    .line 56
    iget-object v0, v4, Lmaw;->d:Llug;

    .line 57
    .line 58
    sget-object v2, Lufj;->cV:Lufj;

    .line 59
    .line 60
    invoke-interface {v0, v2}, Llug;->e(Lufj;)V

    .line 61
    .line 62
    .line 63
    invoke-virtual {v4, v5}, Lmaw;->k(Lufi;)Z

    .line 64
    .line 65
    .line 66
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 67
    .line 68
    .line 69
    move-result-object v0

    .line 70
    check-cast v0, Lufn;

    .line 71
    .line 72
    sget-object v1, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 73
    .line 74
    new-instance v2, Lwrl;

    .line 75
    .line 76
    invoke-direct {v2, v0, v1}, Lwrl;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 77
    .line 78
    .line 79
    goto/16 :goto_3

    .line 80
    .line 81
    :cond_1
    invoke-virtual {v3}, Llxp;->c()Lufi;

    .line 82
    .line 83
    .line 84
    move-result-object v3

    .line 85
    invoke-static {v3}, Lmaw;->b(Lufi;)J

    .line 86
    .line 87
    .line 88
    move-result-wide v8

    .line 89
    iget-object v3, v4, Lmaw;->e:Luev;

    .line 90
    .line 91
    invoke-interface {v3}, Luev;->a()J

    .line 92
    .line 93
    .line 94
    move-result-wide v10

    .line 95
    iget-object v3, v5, Lufi;->f:Lufl;

    .line 96
    .line 97
    if-nez v3, :cond_2

    .line 98
    .line 99
    sget-object v3, Lufl;->a:Lufl;

    .line 100
    .line 101
    :cond_2
    iget v3, v3, Lufl;->c:I

    .line 102
    .line 103
    invoke-static {v3}, La;->au(I)I

    .line 104
    .line 105
    .line 106
    move-result v3

    .line 107
    if-nez v3, :cond_3

    .line 108
    .line 109
    move v3, v7

    .line 110
    :cond_3
    const/4 v5, 0x2

    .line 111
    if-ne v0, v5, :cond_4

    .line 112
    .line 113
    iget-object v3, v4, Lmaw;->c:Llty;

    .line 114
    .line 115
    sget-object v6, Ljava/util/concurrent/TimeUnit;->SECONDS:Ljava/util/concurrent/TimeUnit;

    .line 116
    .line 117
    invoke-interface {v3}, Llty;->u()J

    .line 118
    .line 119
    .line 120
    move-result-wide v8

    .line 121
    invoke-virtual {v6, v8, v9}, Ljava/util/concurrent/TimeUnit;->toMillis(J)J

    .line 122
    .line 123
    .line 124
    move-result-wide v8

    .line 125
    add-long/2addr v8, v10

    .line 126
    invoke-static {v8, v9}, Labak;->b(J)Laazg;

    .line 127
    .line 128
    .line 129
    move-result-object v3

    .line 130
    goto :goto_1

    .line 131
    :cond_4
    iget-object v6, v4, Lmaw;->c:Llty;

    .line 132
    .line 133
    sget-object v12, Ljava/util/concurrent/TimeUnit;->SECONDS:Ljava/util/concurrent/TimeUnit;

    .line 134
    .line 135
    invoke-interface {v6}, Llty;->D()J

    .line 136
    .line 137
    .line 138
    move-result-wide v13

    .line 139
    invoke-virtual {v12, v13, v14}, Ljava/util/concurrent/TimeUnit;->toMillis(J)J

    .line 140
    .line 141
    .line 142
    move-result-wide v12

    .line 143
    if-eqz v0, :cond_6

    .line 144
    .line 145
    invoke-interface {v6}, Llty;->aI()Z

    .line 146
    .line 147
    .line 148
    move-result v8

    .line 149
    if-eqz v8, :cond_5

    .line 150
    .line 151
    invoke-interface {v6}, Llty;->e()F

    .line 152
    .line 153
    .line 154
    move-result v6

    .line 155
    float-to-double v8, v6

    .line 156
    const-wide/16 v14, 0x0

    .line 157
    .line 158
    invoke-static {v14, v15, v8, v9}, Ljava/lang/Math;->max(DD)D

    .line 159
    .line 160
    .line 161
    move-result-wide v8

    .line 162
    const-wide/high16 v14, 0x3ff0000000000000L    # 1.0

    .line 163
    .line 164
    invoke-static {v14, v15, v8, v9}, Ljava/lang/Math;->min(DD)D

    .line 165
    .line 166
    .line 167
    move-result-wide v8

    .line 168
    long-to-double v12, v12

    .line 169
    sub-double v16, v14, v8

    .line 170
    .line 171
    add-double/2addr v8, v14

    .line 172
    mul-double/2addr v8, v12

    .line 173
    mul-double v12, v12, v16

    .line 174
    .line 175
    double-to-long v12, v12

    .line 176
    double-to-long v8, v8

    .line 177
    invoke-virtual {v4, v12, v13, v8, v9}, Lmaw;->a(JJ)J

    .line 178
    .line 179
    .line 180
    move-result-wide v8

    .line 181
    goto :goto_0

    .line 182
    :cond_5
    move-wide v8, v12

    .line 183
    :cond_6
    :goto_0
    const/4 v6, 0x0

    .line 184
    invoke-virtual {v4, v8, v9, v3, v6}, Lmaw;->m(JIZ)J

    .line 185
    .line 186
    .line 187
    move-result-wide v8

    .line 188
    add-long/2addr v8, v10

    .line 189
    invoke-static {v8, v9}, Labak;->b(J)Laazg;

    .line 190
    .line 191
    .line 192
    move-result-object v3

    .line 193
    :goto_1
    if-eqz v0, :cond_8

    .line 194
    .line 195
    if-eq v0, v7, :cond_7

    .line 196
    .line 197
    if-ne v0, v5, :cond_9

    .line 198
    .line 199
    const/4 v5, 0x7

    .line 200
    goto :goto_2

    .line 201
    :cond_7
    const/4 v5, 0x6

    .line 202
    goto :goto_2

    .line 203
    :cond_8
    const/4 v5, 0x5

    .line 204
    :cond_9
    :goto_2
    invoke-virtual {v2}, Laaxe;->q()Laawz;

    .line 205
    .line 206
    .line 207
    move-result-object v0

    .line 208
    invoke-static {v10, v11}, Labak;->b(J)Laazg;

    .line 209
    .line 210
    .line 211
    move-result-object v2

    .line 212
    invoke-virtual {v0}, Laawz;->O()V

    .line 213
    .line 214
    .line 215
    iget-object v6, v0, Laawz;->b:Laaxe;

    .line 216
    .line 217
    check-cast v6, Lufm;

    .line 218
    .line 219
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 220
    .line 221
    .line 222
    iput-object v2, v6, Lufm;->k:Laazg;

    .line 223
    .line 224
    iget v2, v6, Lufm;->b:I

    .line 225
    .line 226
    or-int/lit8 v2, v2, 0x8

    .line 227
    .line 228
    iput v2, v6, Lufm;->b:I

    .line 229
    .line 230
    invoke-virtual {v0}, Laawz;->O()V

    .line 231
    .line 232
    .line 233
    iget-object v2, v0, Laawz;->b:Laaxe;

    .line 234
    .line 235
    check-cast v2, Lufm;

    .line 236
    .line 237
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 238
    .line 239
    .line 240
    iput-object v3, v2, Lufm;->l:Laazg;

    .line 241
    .line 242
    iget v3, v2, Lufm;->b:I

    .line 243
    .line 244
    or-int/lit8 v3, v3, 0x10

    .line 245
    .line 246
    iput v3, v2, Lufm;->b:I

    .line 247
    .line 248
    invoke-virtual {v0}, Laawz;->O()V

    .line 249
    .line 250
    .line 251
    iget-object v2, v0, Laawz;->b:Laaxe;

    .line 252
    .line 253
    check-cast v2, Lufm;

    .line 254
    .line 255
    invoke-static {v5}, La;->an(I)I

    .line 256
    .line 257
    .line 258
    move-result v3

    .line 259
    iput v3, v2, Lufm;->o:I

    .line 260
    .line 261
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 262
    .line 263
    .line 264
    move-result-object v0

    .line 265
    check-cast v0, Lufm;

    .line 266
    .line 267
    invoke-virtual {v1, v0}, Laawz;->bf(Lufm;)V

    .line 268
    .line 269
    .line 270
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 271
    .line 272
    .line 273
    move-result-object v1

    .line 274
    check-cast v1, Lufn;

    .line 275
    .line 276
    iget-object v2, v4, Lmaw;->f:Lmax;

    .line 277
    .line 278
    const-wide/16 v3, 0x0

    .line 279
    .line 280
    invoke-virtual {v2, v0, v3, v4}, Lmax;->c(Lufm;J)Z

    .line 281
    .line 282
    .line 283
    move-result v0

    .line 284
    if-nez v0, :cond_a

    .line 285
    .line 286
    sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 287
    .line 288
    new-instance v2, Lwrl;

    .line 289
    .line 290
    invoke-direct {v2, v1, v0}, Lwrl;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 291
    .line 292
    .line 293
    goto :goto_3

    .line 294
    :cond_a
    sget-object v0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 295
    .line 296
    new-instance v2, Lwrl;

    .line 297
    .line 298
    invoke-direct {v2, v1, v0}, Lwrl;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 299
    .line 300
    .line 301
    goto :goto_3

    .line 302
    :cond_b
    iget-object v0, v4, Lmaw;->f:Lmax;

    .line 303
    .line 304
    invoke-virtual {v0, v2}, Lmax;->b(Lufm;)V

    .line 305
    .line 306
    .line 307
    iget-object v0, v4, Lmaw;->d:Llug;

    .line 308
    .line 309
    sget-object v2, Lufj;->cW:Lufj;

    .line 310
    .line 311
    invoke-interface {v0, v2}, Llug;->e(Lufj;)V

    .line 312
    .line 313
    .line 314
    invoke-virtual {v4, v5}, Lmaw;->k(Lufi;)Z

    .line 315
    .line 316
    .line 317
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 318
    .line 319
    .line 320
    move-result-object v0

    .line 321
    check-cast v0, Lufn;

    .line 322
    .line 323
    sget-object v1, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 324
    .line 325
    new-instance v2, Lwrl;

    .line 326
    .line 327
    invoke-direct {v2, v0, v1}, Lwrl;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 328
    .line 329
    .line 330
    :goto_3
    move-object v1, v2

    .line 331
    return-object v1
.end method
