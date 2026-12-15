.class public final Lacuy;
.super Lacwr;
.source "PG"

# interfaces
.implements Lacxw;


# instance fields
.field a:Ljava/lang/Object;

.field b:Ljava/lang/Object;

.field c:I

.field d:I

.field final synthetic e:I

.field final synthetic f:I

.field final synthetic g:Ljava/util/Iterator;

.field private synthetic h:Ljava/lang/Object;


# direct methods
.method public constructor <init>(IILjava/util/Iterator;Lacvx;)V
    .locals 0

    .line 1
    iput p1, p0, Lacuy;->e:I

    .line 2
    .line 3
    iput p2, p0, Lacuy;->f:I

    .line 4
    .line 5
    iput-object p3, p0, Lacuy;->g:Ljava/util/Iterator;

    .line 6
    .line 7
    invoke-direct {p0, p4}, Lacwr;-><init>(Lacvx;)V

    .line 8
    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method public final bridge synthetic a(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    .locals 0

    .line 1
    check-cast p1, Ladaj;

    .line 2
    .line 3
    check-cast p2, Lacvx;

    .line 4
    .line 5
    invoke-virtual {p0, p1, p2}, Lacwm;->c(Ljava/lang/Object;Lacvx;)Lacvx;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    sget-object p1, Lactx;->a:Lactx;

    .line 10
    .line 11
    check-cast p0, Lacuy;

    .line 12
    .line 13
    invoke-virtual {p0, p1}, Lacuy;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    return-object p0
.end method

.method public final b(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 12

    .line 1
    sget-object v0, Lacwf;->a:Lacwf;

    .line 2
    .line 3
    iget v1, p0, Lacuy;->d:I

    .line 4
    .line 5
    const/4 v2, 0x4

    .line 6
    const/4 v3, 0x3

    .line 7
    const/4 v4, 0x2

    .line 8
    const/4 v5, 0x1

    .line 9
    const/4 v6, 0x0

    .line 10
    if-eqz v1, :cond_3

    .line 11
    .line 12
    if-eq v1, v5, :cond_2

    .line 13
    .line 14
    if-eq v1, v4, :cond_1

    .line 15
    .line 16
    if-eq v1, v3, :cond_0

    .line 17
    .line 18
    if-ne v1, v2, :cond_1

    .line 19
    .line 20
    iget-object v1, p0, Lacuy;->a:Ljava/lang/Object;

    .line 21
    .line 22
    check-cast v1, Lacux;

    .line 23
    .line 24
    iget-object v3, p0, Lacuy;->h:Ljava/lang/Object;

    .line 25
    .line 26
    check-cast v3, Ladaj;

    .line 27
    .line 28
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 29
    .line 30
    .line 31
    goto/16 :goto_8

    .line 32
    .line 33
    :cond_0
    iget-object v1, p0, Lacuy;->b:Ljava/lang/Object;

    .line 34
    .line 35
    iget-object v4, p0, Lacuy;->a:Ljava/lang/Object;

    .line 36
    .line 37
    check-cast v4, Lacux;

    .line 38
    .line 39
    iget-object v7, p0, Lacuy;->h:Ljava/lang/Object;

    .line 40
    .line 41
    check-cast v7, Ladaj;

    .line 42
    .line 43
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 44
    .line 45
    .line 46
    goto/16 :goto_5

    .line 47
    .line 48
    :cond_1
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 49
    .line 50
    .line 51
    goto/16 :goto_9

    .line 52
    .line 53
    :cond_2
    iget v1, p0, Lacuy;->c:I

    .line 54
    .line 55
    iget-object v2, p0, Lacuy;->b:Ljava/lang/Object;

    .line 56
    .line 57
    iget-object v3, p0, Lacuy;->a:Ljava/lang/Object;

    .line 58
    .line 59
    check-cast v3, Ljava/util/ArrayList;

    .line 60
    .line 61
    iget-object v3, p0, Lacuy;->h:Ljava/lang/Object;

    .line 62
    .line 63
    check-cast v3, Ladaj;

    .line 64
    .line 65
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 66
    .line 67
    .line 68
    goto :goto_1

    .line 69
    :cond_3
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 70
    .line 71
    .line 72
    iget-object p1, p0, Lacuy;->h:Ljava/lang/Object;

    .line 73
    .line 74
    check-cast p1, Ladaj;

    .line 75
    .line 76
    iget v1, p0, Lacuy;->e:I

    .line 77
    .line 78
    iget v7, p0, Lacuy;->f:I

    .line 79
    .line 80
    sub-int/2addr v7, v1

    .line 81
    const/16 v8, 0x400

    .line 82
    .line 83
    invoke-static {v1, v8}, Lacyo;->s(II)I

    .line 84
    .line 85
    .line 86
    move-result v1

    .line 87
    const/4 v8, 0x0

    .line 88
    if-ltz v7, :cond_7

    .line 89
    .line 90
    new-instance v2, Ljava/util/ArrayList;

    .line 91
    .line 92
    invoke-direct {v2, v1}, Ljava/util/ArrayList;-><init>(I)V

    .line 93
    .line 94
    .line 95
    iget-object v1, p0, Lacuy;->g:Ljava/util/Iterator;

    .line 96
    .line 97
    move-object v3, p1

    .line 98
    move-object p1, v2

    .line 99
    move-object v2, v1

    .line 100
    move v1, v7

    .line 101
    :goto_0
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 102
    .line 103
    .line 104
    move-result v7

    .line 105
    if-eqz v7, :cond_6

    .line 106
    .line 107
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 108
    .line 109
    .line 110
    move-result-object v7

    .line 111
    if-lez v8, :cond_4

    .line 112
    .line 113
    add-int/lit8 v8, v8, -0x1

    .line 114
    .line 115
    goto :goto_2

    .line 116
    :cond_4
    invoke-virtual {p1, v7}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 117
    .line 118
    .line 119
    invoke-virtual {p1}, Ljava/util/ArrayList;->size()I

    .line 120
    .line 121
    .line 122
    move-result v7

    .line 123
    iget v9, p0, Lacuy;->e:I

    .line 124
    .line 125
    if-ne v7, v9, :cond_5

    .line 126
    .line 127
    iput-object v3, p0, Lacuy;->h:Ljava/lang/Object;

    .line 128
    .line 129
    iput-object p1, p0, Lacuy;->a:Ljava/lang/Object;

    .line 130
    .line 131
    iput-object v2, p0, Lacuy;->b:Ljava/lang/Object;

    .line 132
    .line 133
    iput v1, p0, Lacuy;->c:I

    .line 134
    .line 135
    iput v5, p0, Lacuy;->d:I

    .line 136
    .line 137
    invoke-virtual {v3, p1, p0}, Ladaj;->b(Ljava/lang/Object;Lacvx;)Ljava/lang/Object;

    .line 138
    .line 139
    .line 140
    move-result-object p1

    .line 141
    if-eq p1, v0, :cond_f

    .line 142
    .line 143
    :goto_1
    new-instance p1, Ljava/util/ArrayList;

    .line 144
    .line 145
    iget v7, p0, Lacuy;->e:I

    .line 146
    .line 147
    invoke-direct {p1, v7}, Ljava/util/ArrayList;-><init>(I)V

    .line 148
    .line 149
    .line 150
    move v8, v1

    .line 151
    :cond_5
    :goto_2
    goto :goto_0

    .line 152
    :cond_6
    invoke-interface {p1}, Ljava/util/Collection;->isEmpty()Z

    .line 153
    .line 154
    .line 155
    move-result v1

    .line 156
    if-nez v1, :cond_e

    .line 157
    .line 158
    iput-object v6, p0, Lacuy;->h:Ljava/lang/Object;

    .line 159
    .line 160
    iput-object v6, p0, Lacuy;->a:Ljava/lang/Object;

    .line 161
    .line 162
    iput-object v6, p0, Lacuy;->b:Ljava/lang/Object;

    .line 163
    .line 164
    iput v4, p0, Lacuy;->d:I

    .line 165
    .line 166
    invoke-virtual {v3, p1, p0}, Ladaj;->b(Ljava/lang/Object;Lacvx;)Ljava/lang/Object;

    .line 167
    .line 168
    .line 169
    move-result-object p0

    .line 170
    if-ne p0, v0, :cond_e

    .line 171
    .line 172
    return-object v0

    .line 173
    :cond_7
    new-instance v4, Lacux;

    .line 174
    .line 175
    new-array v1, v1, [Ljava/lang/Object;

    .line 176
    .line 177
    invoke-direct {v4, v1, v8}, Lacux;-><init>([Ljava/lang/Object;I)V

    .line 178
    .line 179
    .line 180
    iget-object v1, p0, Lacuy;->g:Ljava/util/Iterator;

    .line 181
    .line 182
    move-object v7, p1

    .line 183
    :goto_3
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 184
    .line 185
    .line 186
    move-result p1

    .line 187
    if-eqz p1, :cond_c

    .line 188
    .line 189
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 190
    .line 191
    .line 192
    move-result-object p1

    .line 193
    invoke-virtual {v4}, Lacux;->c()Z

    .line 194
    .line 195
    .line 196
    move-result v8

    .line 197
    if-nez v8, :cond_b

    .line 198
    .line 199
    iget-object v8, v4, Lacux;->a:[Ljava/lang/Object;

    .line 200
    .line 201
    iget v9, v4, Lacux;->c:I

    .line 202
    .line 203
    iget v10, v4, Lacux;->d:I

    .line 204
    .line 205
    add-int/2addr v9, v10

    .line 206
    iget v11, v4, Lacux;->b:I

    .line 207
    .line 208
    rem-int/2addr v9, v11

    .line 209
    aput-object p1, v8, v9

    .line 210
    .line 211
    add-int/2addr v10, v5

    .line 212
    iput v10, v4, Lacux;->d:I

    .line 213
    .line 214
    invoke-virtual {v4}, Lacux;->c()Z

    .line 215
    .line 216
    .line 217
    move-result p1

    .line 218
    if-eqz p1, :cond_a

    .line 219
    .line 220
    iget p1, v4, Lacux;->d:I

    .line 221
    .line 222
    iget v9, p0, Lacuy;->e:I

    .line 223
    .line 224
    if-ge p1, v9, :cond_9

    .line 225
    .line 226
    shr-int/lit8 p1, v11, 0x1

    .line 227
    .line 228
    add-int/2addr v11, p1

    .line 229
    add-int/2addr v11, v5

    .line 230
    iget p1, v4, Lacux;->c:I

    .line 231
    .line 232
    invoke-static {v11, v9}, Lacyo;->s(II)I

    .line 233
    .line 234
    .line 235
    move-result v9

    .line 236
    if-nez p1, :cond_8

    .line 237
    .line 238
    invoke-static {v8, v9}, Ljava/util/Arrays;->copyOf([Ljava/lang/Object;I)[Ljava/lang/Object;

    .line 239
    .line 240
    .line 241
    move-result-object p1

    .line 242
    const-string v8, "copyOf(...)"

    .line 243
    .line 244
    invoke-static {p1, v8}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 245
    .line 246
    .line 247
    goto :goto_4

    .line 248
    :cond_8
    new-array p1, v9, [Ljava/lang/Object;

    .line 249
    .line 250
    invoke-virtual {v4, p1}, Lactz;->toArray([Ljava/lang/Object;)[Ljava/lang/Object;

    .line 251
    .line 252
    .line 253
    move-result-object p1

    .line 254
    :goto_4
    new-instance v8, Lacux;

    .line 255
    .line 256
    iget v4, v4, Lacux;->d:I

    .line 257
    .line 258
    invoke-direct {v8, p1, v4}, Lacux;-><init>([Ljava/lang/Object;I)V

    .line 259
    .line 260
    .line 261
    move-object v4, v8

    .line 262
    goto :goto_6

    .line 263
    :cond_9
    new-instance p1, Ljava/util/ArrayList;

    .line 264
    .line 265
    invoke-direct {p1, v4}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

    .line 266
    .line 267
    .line 268
    iput-object v7, p0, Lacuy;->h:Ljava/lang/Object;

    .line 269
    .line 270
    iput-object v4, p0, Lacuy;->a:Ljava/lang/Object;

    .line 271
    .line 272
    iput-object v1, p0, Lacuy;->b:Ljava/lang/Object;

    .line 273
    .line 274
    iput v3, p0, Lacuy;->d:I

    .line 275
    .line 276
    invoke-virtual {v7, p1, p0}, Ladaj;->b(Ljava/lang/Object;Lacvx;)Ljava/lang/Object;

    .line 277
    .line 278
    .line 279
    move-result-object p1

    .line 280
    if-eq p1, v0, :cond_f

    .line 281
    .line 282
    :goto_5
    iget p1, p0, Lacuy;->f:I

    .line 283
    .line 284
    invoke-virtual {v4, p1}, Lacux;->b(I)V

    .line 285
    .line 286
    .line 287
    :cond_a
    :goto_6
    goto :goto_3

    .line 288
    :cond_b
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 289
    .line 290
    const-string p1, "ring buffer is full"

    .line 291
    .line 292
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 293
    .line 294
    .line 295
    throw p0

    .line 296
    :cond_c
    move-object v1, v4

    .line 297
    move-object v3, v7

    .line 298
    :goto_7
    iget p1, v1, Lacux;->d:I

    .line 299
    .line 300
    iget v4, p0, Lacuy;->f:I

    .line 301
    .line 302
    if-le p1, v4, :cond_d

    .line 303
    .line 304
    new-instance p1, Ljava/util/ArrayList;

    .line 305
    .line 306
    invoke-direct {p1, v1}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

    .line 307
    .line 308
    .line 309
    iput-object v3, p0, Lacuy;->h:Ljava/lang/Object;

    .line 310
    .line 311
    iput-object v1, p0, Lacuy;->a:Ljava/lang/Object;

    .line 312
    .line 313
    iput-object v6, p0, Lacuy;->b:Ljava/lang/Object;

    .line 314
    .line 315
    iput v2, p0, Lacuy;->d:I

    .line 316
    .line 317
    invoke-virtual {v3, p1, p0}, Ladaj;->b(Ljava/lang/Object;Lacvx;)Ljava/lang/Object;

    .line 318
    .line 319
    .line 320
    move-result-object p1

    .line 321
    if-eq p1, v0, :cond_f

    .line 322
    .line 323
    :goto_8
    iget p1, p0, Lacuy;->f:I

    .line 324
    .line 325
    invoke-virtual {v1, p1}, Lacux;->b(I)V

    .line 326
    .line 327
    .line 328
    goto :goto_7

    .line 329
    :cond_d
    invoke-interface {v1}, Ljava/util/Collection;->isEmpty()Z

    .line 330
    .line 331
    .line 332
    move-result p1

    .line 333
    if-nez p1, :cond_e

    .line 334
    .line 335
    iput-object v6, p0, Lacuy;->h:Ljava/lang/Object;

    .line 336
    .line 337
    iput-object v6, p0, Lacuy;->a:Ljava/lang/Object;

    .line 338
    .line 339
    iput-object v6, p0, Lacuy;->b:Ljava/lang/Object;

    .line 340
    .line 341
    const/4 p1, 0x5

    .line 342
    iput p1, p0, Lacuy;->d:I

    .line 343
    .line 344
    invoke-virtual {v3, v1, p0}, Ladaj;->b(Ljava/lang/Object;Lacvx;)Ljava/lang/Object;

    .line 345
    .line 346
    .line 347
    move-result-object p0

    .line 348
    if-eq p0, v0, :cond_f

    .line 349
    .line 350
    :cond_e
    :goto_9
    sget-object v0, Lactx;->a:Lactx;

    .line 351
    .line 352
    :cond_f
    return-object v0
.end method

.method public final c(Ljava/lang/Object;Lacvx;)Lacvx;
    .locals 3

    .line 1
    new-instance v0, Lacuy;

    .line 2
    .line 3
    iget v1, p0, Lacuy;->e:I

    .line 4
    .line 5
    iget v2, p0, Lacuy;->f:I

    .line 6
    .line 7
    iget-object p0, p0, Lacuy;->g:Ljava/util/Iterator;

    .line 8
    .line 9
    invoke-direct {v0, v1, v2, p0, p2}, Lacuy;-><init>(IILjava/util/Iterator;Lacvx;)V

    .line 10
    .line 11
    .line 12
    iput-object p1, v0, Lacuy;->h:Ljava/lang/Object;

    .line 13
    .line 14
    return-object v0
.end method
