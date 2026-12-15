.class public final Lcke;
.super Lacws;
.source "PG"

# interfaces
.implements Lacxw;


# instance fields
.field private final synthetic $cid:I

.field a:Ljava/lang/Object;

.field b:I

.field synthetic c:Ljava/lang/Object;

.field final synthetic d:Z

.field final synthetic e:Z

.field final synthetic f:Lcig;

.field final synthetic g:Lacxs;


# direct methods
.method public constructor <init>(ZZLcig;Lacvx;Lacxs;I)V
    .locals 0

    .line 1
    iput p6, p0, Lcke;->$cid:I

    .line 2
    .line 3
    iput-boolean p1, p0, Lcke;->d:Z

    .line 4
    .line 5
    iput-boolean p2, p0, Lcke;->e:Z

    .line 6
    .line 7
    iput-object p3, p0, Lcke;->f:Lcig;

    .line 8
    .line 9
    iput-object p5, p0, Lcke;->g:Lacxs;

    .line 10
    .line 11
    const/4 p1, 0x2

    .line 12
    invoke-direct {p0, p1, p4}, Lacws;-><init>(ILacvx;)V

    .line 13
    .line 14
    .line 15
    return-void
.end method

.method public constructor <init>(ZZLcig;Lacvx;Lacxs;I[B)V
    .locals 0

    .line 16
    iput p6, p0, Lcke;->$cid:I

    iput-boolean p1, p0, Lcke;->d:Z

    iput-boolean p2, p0, Lcke;->e:Z

    iput-object p3, p0, Lcke;->f:Lcig;

    iput-object p5, p0, Lcke;->g:Lacxs;

    const/4 p1, 0x2

    invoke-direct {p0, p1, p4}, Lacws;-><init>(ILacvx;)V

    return-void
.end method


# virtual methods
.method public final synthetic a(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    .locals 1

    .line 1
    iget v0, p0, Lcke;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    check-cast p1, Lcjn;

    .line 6
    .line 7
    check-cast p2, Lacvx;

    .line 8
    .line 9
    invoke-virtual {p0, p1, p2}, Lacwm;->c(Ljava/lang/Object;Lacvx;)Lacvx;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    sget-object p1, Lactx;->a:Lactx;

    .line 14
    .line 15
    check-cast p0, Lcke;

    .line 16
    .line 17
    invoke-virtual {p0, p1}, Lcke;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    goto :goto_0

    .line 22
    :cond_0
    check-cast p1, Lcjn;

    .line 23
    .line 24
    check-cast p2, Lacvx;

    .line 25
    .line 26
    invoke-virtual {p0, p1, p2}, Lacwm;->c(Ljava/lang/Object;Lacvx;)Lacvx;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    sget-object p1, Lactx;->a:Lactx;

    .line 31
    .line 32
    check-cast p0, Lcke;

    .line 33
    .line 34
    invoke-virtual {p0, p1}, Lcke;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 35
    .line 36
    .line 37
    move-result-object p0

    .line 38
    :goto_0
    return-object p0
.end method

.method public final b(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 8

    .line 1
    iget v0, p0, Lcke;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x4

    .line 4
    const-string v2, "null cannot be cast to non-null type androidx.room.coroutines.RawConnectionAccessor"

    .line 5
    .line 6
    const/4 v3, 0x0

    .line 7
    const/4 v4, 0x3

    .line 8
    const/4 v5, 0x1

    .line 9
    const/4 v6, 0x2

    .line 10
    if-eqz v0, :cond_9

    .line 11
    .line 12
    sget-object v0, Lacwf;->a:Lacwf;

    .line 13
    .line 14
    iget v7, p0, Lcke;->b:I

    .line 15
    .line 16
    if-eqz v7, :cond_3

    .line 17
    .line 18
    if-eq v7, v5, :cond_2

    .line 19
    .line 20
    if-eq v7, v6, :cond_1

    .line 21
    .line 22
    iget-object v2, p0, Lcke;->c:Ljava/lang/Object;

    .line 23
    .line 24
    if-eq v7, v4, :cond_0

    .line 25
    .line 26
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 27
    .line 28
    .line 29
    move-object v0, v2

    .line 30
    goto/16 :goto_5

    .line 31
    .line 32
    :cond_0
    check-cast v2, Lcjn;

    .line 33
    .line 34
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 35
    .line 36
    .line 37
    goto/16 :goto_4

    .line 38
    .line 39
    :cond_1
    iget-object v2, p0, Lcke;->a:Ljava/lang/Object;

    .line 40
    .line 41
    iget-object v5, p0, Lcke;->c:Ljava/lang/Object;

    .line 42
    .line 43
    check-cast v5, Lcjn;

    .line 44
    .line 45
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 46
    .line 47
    .line 48
    goto :goto_2

    .line 49
    :cond_2
    iget-object v2, p0, Lcke;->a:Ljava/lang/Object;

    .line 50
    .line 51
    iget-object v5, p0, Lcke;->c:Ljava/lang/Object;

    .line 52
    .line 53
    check-cast v5, Lcjn;

    .line 54
    .line 55
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 56
    .line 57
    .line 58
    goto :goto_1

    .line 59
    :cond_3
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 60
    .line 61
    .line 62
    iget-object p1, p0, Lcke;->c:Ljava/lang/Object;

    .line 63
    .line 64
    check-cast p1, Lcjn;

    .line 65
    .line 66
    iget-boolean v7, p0, Lcke;->d:Z

    .line 67
    .line 68
    if-eqz v7, :cond_7

    .line 69
    .line 70
    iget-boolean v2, p0, Lcke;->e:Z

    .line 71
    .line 72
    if-eqz v2, :cond_4

    .line 73
    .line 74
    sget-object v7, Lciq;->a:Lciq;

    .line 75
    .line 76
    goto :goto_0

    .line 77
    :cond_4
    sget-object v7, Lciq;->b:Lciq;

    .line 78
    .line 79
    :goto_0
    if-nez v2, :cond_6

    .line 80
    .line 81
    iput-object p1, p0, Lcke;->c:Ljava/lang/Object;

    .line 82
    .line 83
    iput-object v7, p0, Lcke;->a:Ljava/lang/Object;

    .line 84
    .line 85
    iput v5, p0, Lcke;->b:I

    .line 86
    .line 87
    invoke-virtual {p1}, Lcjn;->e()Ljava/lang/Object;

    .line 88
    .line 89
    .line 90
    move-result-object v2

    .line 91
    if-eq v2, v0, :cond_14

    .line 92
    .line 93
    move-object v5, p1

    .line 94
    move-object p1, v2

    .line 95
    move-object v2, v7

    .line 96
    :goto_1
    check-cast p1, Ljava/lang/Boolean;

    .line 97
    .line 98
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 99
    .line 100
    .line 101
    move-result p1

    .line 102
    if-nez p1, :cond_5

    .line 103
    .line 104
    iget-object p1, p0, Lcke;->f:Lcig;

    .line 105
    .line 106
    invoke-virtual {p1}, Lcig;->b()Lchs;

    .line 107
    .line 108
    .line 109
    move-result-object p1

    .line 110
    iput-object v5, p0, Lcke;->c:Ljava/lang/Object;

    .line 111
    .line 112
    iput-object v2, p0, Lcke;->a:Ljava/lang/Object;

    .line 113
    .line 114
    iput v6, p0, Lcke;->b:I

    .line 115
    .line 116
    invoke-virtual {p1, p0}, Lchs;->a(Lacvx;)Ljava/lang/Object;

    .line 117
    .line 118
    .line 119
    move-result-object p1

    .line 120
    if-eq p1, v0, :cond_14

    .line 121
    .line 122
    :cond_5
    :goto_2
    move-object v7, v2

    .line 123
    move-object v2, v5

    .line 124
    goto :goto_3

    .line 125
    :cond_6
    move-object v2, p1

    .line 126
    :goto_3
    iget-object p1, p0, Lcke;->g:Lacxs;

    .line 127
    .line 128
    new-instance v5, Lcjx;

    .line 129
    .line 130
    const/4 v6, 0x0

    .line 131
    invoke-direct {v5, v3, p1, v6}, Lcjx;-><init>(Lacvx;Lacxs;I)V

    .line 132
    .line 133
    .line 134
    iput-object v2, p0, Lcke;->c:Ljava/lang/Object;

    .line 135
    .line 136
    iput-object v3, p0, Lcke;->a:Ljava/lang/Object;

    .line 137
    .line 138
    iput v4, p0, Lcke;->b:I

    .line 139
    .line 140
    check-cast v7, Lciq;

    .line 141
    .line 142
    invoke-virtual {v2, v7, v5, p0}, Lcjn;->d(Lciq;Lacxw;Lacvx;)Ljava/lang/Object;

    .line 143
    .line 144
    .line 145
    move-result-object p1

    .line 146
    if-eq p1, v0, :cond_14

    .line 147
    .line 148
    :goto_4
    iget-boolean v3, p0, Lcke;->e:Z

    .line 149
    .line 150
    if-nez v3, :cond_11

    .line 151
    .line 152
    iput-object p1, p0, Lcke;->c:Ljava/lang/Object;

    .line 153
    .line 154
    iput v1, p0, Lcke;->b:I

    .line 155
    .line 156
    invoke-virtual {v2}, Lcjn;->e()Ljava/lang/Object;

    .line 157
    .line 158
    .line 159
    move-result-object v1

    .line 160
    if-eq v1, v0, :cond_14

    .line 161
    .line 162
    move-object v0, p1

    .line 163
    move-object p1, v1

    .line 164
    :goto_5
    check-cast p1, Ljava/lang/Boolean;

    .line 165
    .line 166
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 167
    .line 168
    .line 169
    move-result p1

    .line 170
    if-nez p1, :cond_14

    .line 171
    .line 172
    iget-object p0, p0, Lcke;->f:Lcig;

    .line 173
    .line 174
    invoke-virtual {p0}, Lcig;->b()Lchs;

    .line 175
    .line 176
    .line 177
    move-result-object p0

    .line 178
    invoke-virtual {p0}, Lchs;->b()V

    .line 179
    .line 180
    .line 181
    return-object v0

    .line 182
    :cond_7
    if-nez p1, :cond_8

    .line 183
    .line 184
    invoke-static {v2}, Lacyo;->h(Ljava/lang/String;)V

    .line 185
    .line 186
    .line 187
    :cond_8
    iget-object p0, p0, Lcke;->g:Lacxs;

    .line 188
    .line 189
    iget-object p1, p1, Lcjn;->a:Lclq;

    .line 190
    .line 191
    invoke-interface {p0, p1}, Lacxs;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 192
    .line 193
    .line 194
    move-result-object v0

    .line 195
    return-object v0

    .line 196
    :cond_9
    sget-object v0, Lacwf;->a:Lacwf;

    .line 197
    .line 198
    iget v7, p0, Lcke;->b:I

    .line 199
    .line 200
    if-eqz v7, :cond_d

    .line 201
    .line 202
    if-eq v7, v5, :cond_c

    .line 203
    .line 204
    if-eq v7, v6, :cond_b

    .line 205
    .line 206
    iget-object v2, p0, Lcke;->c:Ljava/lang/Object;

    .line 207
    .line 208
    if-eq v7, v4, :cond_a

    .line 209
    .line 210
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 211
    .line 212
    .line 213
    move-object v0, v2

    .line 214
    goto/16 :goto_b

    .line 215
    .line 216
    :cond_a
    check-cast v2, Lcjn;

    .line 217
    .line 218
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 219
    .line 220
    .line 221
    goto/16 :goto_a

    .line 222
    .line 223
    :cond_b
    iget-object v2, p0, Lcke;->a:Ljava/lang/Object;

    .line 224
    .line 225
    iget-object v5, p0, Lcke;->c:Ljava/lang/Object;

    .line 226
    .line 227
    check-cast v5, Lcjn;

    .line 228
    .line 229
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 230
    .line 231
    .line 232
    goto :goto_8

    .line 233
    :cond_c
    iget-object v2, p0, Lcke;->a:Ljava/lang/Object;

    .line 234
    .line 235
    iget-object v5, p0, Lcke;->c:Ljava/lang/Object;

    .line 236
    .line 237
    check-cast v5, Lcjn;

    .line 238
    .line 239
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 240
    .line 241
    .line 242
    goto :goto_7

    .line 243
    :cond_d
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 244
    .line 245
    .line 246
    iget-object p1, p0, Lcke;->c:Ljava/lang/Object;

    .line 247
    .line 248
    check-cast p1, Lcjn;

    .line 249
    .line 250
    iget-boolean v7, p0, Lcke;->d:Z

    .line 251
    .line 252
    if-eqz v7, :cond_12

    .line 253
    .line 254
    iget-boolean v2, p0, Lcke;->e:Z

    .line 255
    .line 256
    if-eqz v2, :cond_e

    .line 257
    .line 258
    sget-object v7, Lciq;->a:Lciq;

    .line 259
    .line 260
    goto :goto_6

    .line 261
    :cond_e
    sget-object v7, Lciq;->b:Lciq;

    .line 262
    .line 263
    :goto_6
    if-nez v2, :cond_10

    .line 264
    .line 265
    iput-object p1, p0, Lcke;->c:Ljava/lang/Object;

    .line 266
    .line 267
    iput-object v7, p0, Lcke;->a:Ljava/lang/Object;

    .line 268
    .line 269
    iput v5, p0, Lcke;->b:I

    .line 270
    .line 271
    invoke-virtual {p1}, Lcjn;->e()Ljava/lang/Object;

    .line 272
    .line 273
    .line 274
    move-result-object v2

    .line 275
    if-eq v2, v0, :cond_14

    .line 276
    .line 277
    move-object v5, p1

    .line 278
    move-object p1, v2

    .line 279
    move-object v2, v7

    .line 280
    :goto_7
    check-cast p1, Ljava/lang/Boolean;

    .line 281
    .line 282
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 283
    .line 284
    .line 285
    move-result p1

    .line 286
    if-nez p1, :cond_f

    .line 287
    .line 288
    iget-object p1, p0, Lcke;->f:Lcig;

    .line 289
    .line 290
    invoke-virtual {p1}, Lcig;->b()Lchs;

    .line 291
    .line 292
    .line 293
    move-result-object p1

    .line 294
    iput-object v5, p0, Lcke;->c:Ljava/lang/Object;

    .line 295
    .line 296
    iput-object v2, p0, Lcke;->a:Ljava/lang/Object;

    .line 297
    .line 298
    iput v6, p0, Lcke;->b:I

    .line 299
    .line 300
    invoke-virtual {p1, p0}, Lchs;->a(Lacvx;)Ljava/lang/Object;

    .line 301
    .line 302
    .line 303
    move-result-object p1

    .line 304
    if-eq p1, v0, :cond_14

    .line 305
    .line 306
    :cond_f
    :goto_8
    move-object v7, v2

    .line 307
    move-object v2, v5

    .line 308
    goto :goto_9

    .line 309
    :cond_10
    move-object v2, p1

    .line 310
    :goto_9
    iget-object p1, p0, Lcke;->g:Lacxs;

    .line 311
    .line 312
    new-instance v5, Laer;

    .line 313
    .line 314
    invoke-direct {v5, v3, p1, v6}, Laer;-><init>(Lacvx;Lacxs;I)V

    .line 315
    .line 316
    .line 317
    iput-object v2, p0, Lcke;->c:Ljava/lang/Object;

    .line 318
    .line 319
    iput-object v3, p0, Lcke;->a:Ljava/lang/Object;

    .line 320
    .line 321
    iput v4, p0, Lcke;->b:I

    .line 322
    .line 323
    check-cast v7, Lciq;

    .line 324
    .line 325
    invoke-virtual {v2, v7, v5, p0}, Lcjn;->d(Lciq;Lacxw;Lacvx;)Ljava/lang/Object;

    .line 326
    .line 327
    .line 328
    move-result-object p1

    .line 329
    if-eq p1, v0, :cond_14

    .line 330
    .line 331
    :goto_a
    iget-boolean v3, p0, Lcke;->e:Z

    .line 332
    .line 333
    if-nez v3, :cond_11

    .line 334
    .line 335
    iput-object p1, p0, Lcke;->c:Ljava/lang/Object;

    .line 336
    .line 337
    iput v1, p0, Lcke;->b:I

    .line 338
    .line 339
    invoke-virtual {v2}, Lcjn;->e()Ljava/lang/Object;

    .line 340
    .line 341
    .line 342
    move-result-object v1

    .line 343
    if-eq v1, v0, :cond_14

    .line 344
    .line 345
    move-object v0, p1

    .line 346
    move-object p1, v1

    .line 347
    :goto_b
    check-cast p1, Ljava/lang/Boolean;

    .line 348
    .line 349
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 350
    .line 351
    .line 352
    move-result p1

    .line 353
    if-nez p1, :cond_14

    .line 354
    .line 355
    iget-object p0, p0, Lcke;->f:Lcig;

    .line 356
    .line 357
    invoke-virtual {p0}, Lcig;->b()Lchs;

    .line 358
    .line 359
    .line 360
    move-result-object p0

    .line 361
    invoke-virtual {p0}, Lchs;->b()V

    .line 362
    .line 363
    .line 364
    goto :goto_c

    .line 365
    :cond_11
    move-object v0, p1

    .line 366
    goto :goto_c

    .line 367
    :cond_12
    if-nez p1, :cond_13

    .line 368
    .line 369
    invoke-static {v2}, Lacyo;->h(Ljava/lang/String;)V

    .line 370
    .line 371
    .line 372
    :cond_13
    iget-object p0, p0, Lcke;->g:Lacxs;

    .line 373
    .line 374
    iget-object p1, p1, Lcjn;->a:Lclq;

    .line 375
    .line 376
    invoke-interface {p0, p1}, Lacxs;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 377
    .line 378
    .line 379
    move-result-object v0

    .line 380
    :cond_14
    :goto_c
    return-object v0
.end method

.method public final c(Ljava/lang/Object;Lacvx;)Lacvx;
    .locals 8

    .line 1
    iget v0, p0, Lcke;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    new-instance v0, Lcke;

    .line 6
    .line 7
    iget-boolean v1, p0, Lcke;->d:Z

    .line 8
    .line 9
    iget-boolean v2, p0, Lcke;->e:Z

    .line 10
    .line 11
    iget-object v3, p0, Lcke;->f:Lcig;

    .line 12
    .line 13
    iget-object v5, p0, Lcke;->g:Lacxs;

    .line 14
    .line 15
    const/4 v6, 0x1

    .line 16
    const/4 v7, 0x0

    .line 17
    move-object v4, p2

    .line 18
    invoke-direct/range {v0 .. v7}, Lcke;-><init>(ZZLcig;Lacvx;Lacxs;I[B)V

    .line 19
    .line 20
    .line 21
    iput-object p1, v0, Lcke;->c:Ljava/lang/Object;

    .line 22
    .line 23
    goto :goto_0

    .line 24
    :cond_0
    move-object v4, p2

    .line 25
    new-instance v0, Lcke;

    .line 26
    .line 27
    iget-boolean v1, p0, Lcke;->d:Z

    .line 28
    .line 29
    iget-boolean v2, p0, Lcke;->e:Z

    .line 30
    .line 31
    iget-object v3, p0, Lcke;->f:Lcig;

    .line 32
    .line 33
    iget-object v5, p0, Lcke;->g:Lacxs;

    .line 34
    .line 35
    const/4 v6, 0x0

    .line 36
    invoke-direct/range {v0 .. v6}, Lcke;-><init>(ZZLcig;Lacvx;Lacxs;I)V

    .line 37
    .line 38
    .line 39
    iput-object p1, v0, Lcke;->c:Ljava/lang/Object;

    .line 40
    .line 41
    :goto_0
    return-object v0
.end method
