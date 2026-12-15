.class public final Lwov;
.super Ljava/lang/Object;
.source "PG"


# direct methods
.method public constructor <init>()V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public static a(Landroid/os/Bundle;Ljava/lang/String;)V
    .locals 1

    .line 1
    invoke-virtual {p0, p1}, Landroid/os/Bundle;->containsKey(Ljava/lang/String;)Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    invoke-virtual {p0, p1}, Landroid/os/Bundle;->getInt(Ljava/lang/String;)I

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    invoke-static {p0}, Ljava/lang/String;->valueOf(I)Ljava/lang/String;

    .line 12
    .line 13
    .line 14
    :cond_0
    return-void
.end method

.method public static b(Landroid/os/Bundle;Ljava/lang/String;)V
    .locals 1

    .line 1
    invoke-virtual {p0, p1}, Landroid/os/Bundle;->containsKey(Ljava/lang/String;)Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    invoke-virtual {p0, p1}, Landroid/os/Bundle;->getLong(Ljava/lang/String;)J

    .line 8
    .line 9
    .line 10
    move-result-wide p0

    .line 11
    invoke-static {p0, p1}, Ljava/lang/String;->valueOf(J)Ljava/lang/String;

    .line 12
    .line 13
    .line 14
    :cond_0
    return-void
.end method

.method public static final c()J
    .locals 2

    .line 1
    sget-object v0, Laczk;->a:Laczj;

    .line 2
    .line 3
    sget-object v0, Laczk;->b:Laczk;

    .line 4
    .line 5
    invoke-virtual {v0}, Laczk;->d()J

    .line 6
    .line 7
    .line 8
    move-result-wide v0

    .line 9
    return-wide v0
.end method

.method public static final d(FFF)F
    .locals 1

    .line 1
    mul-float/2addr p0, p1

    .line 2
    const/high16 v0, 0x3f000000    # 0.5f

    .line 3
    .line 4
    mul-float/2addr p2, v0

    .line 5
    sub-float/2addr p1, p2

    .line 6
    cmpl-float v0, p2, p1

    .line 7
    .line 8
    if-gtz v0, :cond_0

    .line 9
    .line 10
    invoke-static {p0, p2, p1}, Lacyo;->q(FFF)F

    .line 11
    .line 12
    .line 13
    move-result p0

    .line 14
    :cond_0
    return p0
.end method

.method public static final e(Ljava/util/Map;)Z
    .locals 7

    .line 1
    const-string v0, "<this>"

    .line 2
    .line 3
    invoke-static {p0, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    sget-object v0, Lwly;->a:Lwlp;

    .line 7
    .line 8
    sget-object v0, Lwly;->S:Lwlp;

    .line 9
    .line 10
    const/4 v1, 0x0

    .line 11
    invoke-static {v1}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 12
    .line 13
    .line 14
    move-result-object v2

    .line 15
    invoke-static {p0, v0, v2}, Lwhw;->i(Ljava/util/Map;Lwma;Ljava/lang/Object;)Ljava/lang/Object;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    check-cast v0, Ljava/lang/Number;

    .line 20
    .line 21
    invoke-virtual {v0}, Ljava/lang/Number;->floatValue()F

    .line 22
    .line 23
    .line 24
    move-result v0

    .line 25
    cmpl-float v0, v0, v1

    .line 26
    .line 27
    const/4 v3, 0x1

    .line 28
    if-gtz v0, :cond_a

    .line 29
    .line 30
    sget-object v0, Lwly;->bf:Lwlp;

    .line 31
    .line 32
    invoke-static {p0, v0, v2}, Lwhw;->i(Ljava/util/Map;Lwma;Ljava/lang/Object;)Ljava/lang/Object;

    .line 33
    .line 34
    .line 35
    move-result-object v0

    .line 36
    check-cast v0, Ljava/lang/Number;

    .line 37
    .line 38
    invoke-virtual {v0}, Ljava/lang/Number;->floatValue()F

    .line 39
    .line 40
    .line 41
    move-result v0

    .line 42
    cmpl-float v0, v0, v1

    .line 43
    .line 44
    if-gtz v0, :cond_a

    .line 45
    .line 46
    sget-object v0, Lwly;->s:Lwlp;

    .line 47
    .line 48
    invoke-static {p0, v0, v2}, Lwhw;->i(Ljava/util/Map;Lwma;Ljava/lang/Object;)Ljava/lang/Object;

    .line 49
    .line 50
    .line 51
    move-result-object v0

    .line 52
    check-cast v0, Ljava/lang/Number;

    .line 53
    .line 54
    invoke-virtual {v0}, Ljava/lang/Number;->floatValue()F

    .line 55
    .line 56
    .line 57
    move-result v0

    .line 58
    cmpl-float v0, v0, v1

    .line 59
    .line 60
    if-lez v0, :cond_0

    .line 61
    .line 62
    sget-object v0, Lwly;->x:Lwlp;

    .line 63
    .line 64
    invoke-static {p0, v0, v2}, Lwhw;->i(Ljava/util/Map;Lwma;Ljava/lang/Object;)Ljava/lang/Object;

    .line 65
    .line 66
    .line 67
    move-result-object v0

    .line 68
    check-cast v0, Ljava/lang/Number;

    .line 69
    .line 70
    invoke-virtual {v0}, Ljava/lang/Number;->floatValue()F

    .line 71
    .line 72
    .line 73
    move-result v0

    .line 74
    cmpl-float v0, v0, v1

    .line 75
    .line 76
    if-lez v0, :cond_0

    .line 77
    .line 78
    sget-object v0, Lwly;->v:Lwlm;

    .line 79
    .line 80
    invoke-static {p0, v0, v2}, Lwhw;->i(Ljava/util/Map;Lwma;Ljava/lang/Object;)Ljava/lang/Object;

    .line 81
    .line 82
    .line 83
    move-result-object v0

    .line 84
    check-cast v0, Ljava/lang/Number;

    .line 85
    .line 86
    invoke-virtual {v0}, Ljava/lang/Number;->floatValue()F

    .line 87
    .line 88
    .line 89
    move-result v0

    .line 90
    cmpl-float v0, v0, v1

    .line 91
    .line 92
    if-gtz v0, :cond_a

    .line 93
    .line 94
    :cond_0
    sget-object v0, Lwly;->E:Lwlp;

    .line 95
    .line 96
    invoke-static {p0, v0, v2}, Lwhw;->i(Ljava/util/Map;Lwma;Ljava/lang/Object;)Ljava/lang/Object;

    .line 97
    .line 98
    .line 99
    move-result-object v0

    .line 100
    check-cast v0, Ljava/lang/Number;

    .line 101
    .line 102
    invoke-virtual {v0}, Ljava/lang/Number;->floatValue()F

    .line 103
    .line 104
    .line 105
    move-result v0

    .line 106
    cmpl-float v0, v0, v1

    .line 107
    .line 108
    if-lez v0, :cond_1

    .line 109
    .line 110
    sget-object v0, Lwly;->N:Lwlp;

    .line 111
    .line 112
    invoke-static {p0, v0, v2}, Lwhw;->i(Ljava/util/Map;Lwma;Ljava/lang/Object;)Ljava/lang/Object;

    .line 113
    .line 114
    .line 115
    move-result-object v0

    .line 116
    check-cast v0, Ljava/lang/Number;

    .line 117
    .line 118
    invoke-virtual {v0}, Ljava/lang/Number;->floatValue()F

    .line 119
    .line 120
    .line 121
    move-result v0

    .line 122
    cmpl-float v0, v0, v1

    .line 123
    .line 124
    if-lez v0, :cond_1

    .line 125
    .line 126
    sget-object v0, Lwly;->L:Lwlm;

    .line 127
    .line 128
    invoke-static {p0, v0, v2}, Lwhw;->i(Ljava/util/Map;Lwma;Ljava/lang/Object;)Ljava/lang/Object;

    .line 129
    .line 130
    .line 131
    move-result-object v0

    .line 132
    check-cast v0, Ljava/lang/Number;

    .line 133
    .line 134
    invoke-virtual {v0}, Ljava/lang/Number;->floatValue()F

    .line 135
    .line 136
    .line 137
    move-result v0

    .line 138
    cmpl-float v0, v0, v1

    .line 139
    .line 140
    if-gtz v0, :cond_a

    .line 141
    .line 142
    :cond_1
    sget-object v0, Lwly;->P:Lwlp;

    .line 143
    .line 144
    invoke-static {p0, v0, v2}, Lwhw;->i(Ljava/util/Map;Lwma;Ljava/lang/Object;)Ljava/lang/Object;

    .line 145
    .line 146
    .line 147
    move-result-object v0

    .line 148
    check-cast v0, Ljava/lang/Number;

    .line 149
    .line 150
    invoke-virtual {v0}, Ljava/lang/Number;->floatValue()F

    .line 151
    .line 152
    .line 153
    move-result v0

    .line 154
    cmpl-float v0, v0, v1

    .line 155
    .line 156
    if-lez v0, :cond_2

    .line 157
    .line 158
    sget-object v0, Lwly;->R:Lwlp;

    .line 159
    .line 160
    invoke-static {p0, v0, v2}, Lwhw;->i(Ljava/util/Map;Lwma;Ljava/lang/Object;)Ljava/lang/Object;

    .line 161
    .line 162
    .line 163
    move-result-object v0

    .line 164
    check-cast v0, Ljava/lang/Number;

    .line 165
    .line 166
    invoke-virtual {v0}, Ljava/lang/Number;->floatValue()F

    .line 167
    .line 168
    .line 169
    move-result v0

    .line 170
    cmpl-float v0, v0, v1

    .line 171
    .line 172
    if-lez v0, :cond_2

    .line 173
    .line 174
    sget-object v0, Lwly;->Q:Lwlm;

    .line 175
    .line 176
    invoke-static {p0, v0, v2}, Lwhw;->i(Ljava/util/Map;Lwma;Ljava/lang/Object;)Ljava/lang/Object;

    .line 177
    .line 178
    .line 179
    move-result-object v0

    .line 180
    check-cast v0, Ljava/lang/Number;

    .line 181
    .line 182
    invoke-virtual {v0}, Ljava/lang/Number;->floatValue()F

    .line 183
    .line 184
    .line 185
    move-result v0

    .line 186
    cmpl-float v0, v0, v1

    .line 187
    .line 188
    if-gtz v0, :cond_a

    .line 189
    .line 190
    :cond_2
    sget-object v0, Lwly;->ab:Lwlj;

    .line 191
    .line 192
    sget-object v4, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 193
    .line 194
    invoke-static {p0, v0, v4}, Lwhw;->i(Ljava/util/Map;Lwma;Ljava/lang/Object;)Ljava/lang/Object;

    .line 195
    .line 196
    .line 197
    move-result-object v0

    .line 198
    check-cast v0, Ljava/lang/Boolean;

    .line 199
    .line 200
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 201
    .line 202
    .line 203
    move-result v0

    .line 204
    const/4 v5, 0x0

    .line 205
    if-eqz v0, :cond_3

    .line 206
    .line 207
    sget-object v0, Lwly;->ad:Lwlp;

    .line 208
    .line 209
    invoke-static {p0, v0, v2}, Lwhw;->i(Ljava/util/Map;Lwma;Ljava/lang/Object;)Ljava/lang/Object;

    .line 210
    .line 211
    .line 212
    move-result-object v0

    .line 213
    check-cast v0, Ljava/lang/Number;

    .line 214
    .line 215
    invoke-virtual {v0}, Ljava/lang/Number;->floatValue()F

    .line 216
    .line 217
    .line 218
    move-result v0

    .line 219
    cmpl-float v0, v0, v1

    .line 220
    .line 221
    if-gtz v0, :cond_4

    .line 222
    .line 223
    :cond_3
    sget-object v0, Lwly;->aa:Lwlj;

    .line 224
    .line 225
    invoke-static {p0, v0, v4}, Lwhw;->i(Ljava/util/Map;Lwma;Ljava/lang/Object;)Ljava/lang/Object;

    .line 226
    .line 227
    .line 228
    move-result-object v0

    .line 229
    check-cast v0, Ljava/lang/Boolean;

    .line 230
    .line 231
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 232
    .line 233
    .line 234
    move-result v0

    .line 235
    if-eqz v0, :cond_5

    .line 236
    .line 237
    sget-object v0, Lwly;->ac:Lwlp;

    .line 238
    .line 239
    invoke-static {p0, v0, v2}, Lwhw;->i(Ljava/util/Map;Lwma;Ljava/lang/Object;)Ljava/lang/Object;

    .line 240
    .line 241
    .line 242
    move-result-object v0

    .line 243
    check-cast v0, Ljava/lang/Number;

    .line 244
    .line 245
    invoke-virtual {v0}, Ljava/lang/Number;->floatValue()F

    .line 246
    .line 247
    .line 248
    move-result v0

    .line 249
    cmpl-float v0, v0, v1

    .line 250
    .line 251
    if-lez v0, :cond_5

    .line 252
    .line 253
    :cond_4
    move v0, v3

    .line 254
    goto :goto_0

    .line 255
    :cond_5
    move v0, v5

    .line 256
    :goto_0
    sget-object v4, Lwly;->ay:Lwlm;

    .line 257
    .line 258
    invoke-static {p0, v4, v2}, Lwhw;->i(Ljava/util/Map;Lwma;Ljava/lang/Object;)Ljava/lang/Object;

    .line 259
    .line 260
    .line 261
    move-result-object v4

    .line 262
    check-cast v4, Ljava/lang/Number;

    .line 263
    .line 264
    invoke-virtual {v4}, Ljava/lang/Number;->floatValue()F

    .line 265
    .line 266
    .line 267
    move-result v4

    .line 268
    cmpl-float v4, v4, v1

    .line 269
    .line 270
    if-lez v4, :cond_7

    .line 271
    .line 272
    sget-object v4, Lwly;->ad:Lwlp;

    .line 273
    .line 274
    invoke-static {p0, v4, v2}, Lwhw;->i(Ljava/util/Map;Lwma;Ljava/lang/Object;)Ljava/lang/Object;

    .line 275
    .line 276
    .line 277
    move-result-object v4

    .line 278
    check-cast v4, Ljava/lang/Number;

    .line 279
    .line 280
    invoke-virtual {v4}, Ljava/lang/Number;->floatValue()F

    .line 281
    .line 282
    .line 283
    move-result v4

    .line 284
    cmpl-float v4, v4, v1

    .line 285
    .line 286
    if-gtz v4, :cond_6

    .line 287
    .line 288
    sget-object v4, Lwly;->ac:Lwlp;

    .line 289
    .line 290
    invoke-static {p0, v4, v2}, Lwhw;->i(Ljava/util/Map;Lwma;Ljava/lang/Object;)Ljava/lang/Object;

    .line 291
    .line 292
    .line 293
    move-result-object v4

    .line 294
    check-cast v4, Ljava/lang/Number;

    .line 295
    .line 296
    invoke-virtual {v4}, Ljava/lang/Number;->floatValue()F

    .line 297
    .line 298
    .line 299
    move-result v4

    .line 300
    cmpl-float v4, v4, v1

    .line 301
    .line 302
    if-lez v4, :cond_7

    .line 303
    .line 304
    :cond_6
    move v4, v3

    .line 305
    goto :goto_1

    .line 306
    :cond_7
    move v4, v5

    .line 307
    :goto_1
    if-nez v0, :cond_8

    .line 308
    .line 309
    if-eqz v4, :cond_9

    .line 310
    .line 311
    move v4, v3

    .line 312
    :cond_8
    sget-object v0, Lwly;->ag:Lwlp;

    .line 313
    .line 314
    invoke-static {p0, v0, v2}, Lwhw;->i(Ljava/util/Map;Lwma;Ljava/lang/Object;)Ljava/lang/Object;

    .line 315
    .line 316
    .line 317
    move-result-object v0

    .line 318
    check-cast v0, Ljava/lang/Number;

    .line 319
    .line 320
    invoke-virtual {v0}, Ljava/lang/Number;->floatValue()F

    .line 321
    .line 322
    .line 323
    move-result v0

    .line 324
    cmpg-float v0, v0, v1

    .line 325
    .line 326
    if-nez v0, :cond_a

    .line 327
    .line 328
    if-eqz v4, :cond_9

    .line 329
    .line 330
    sget-object v0, Lwly;->aC:Lwlp;

    .line 331
    .line 332
    invoke-static {p0, v0, v2}, Lwhw;->i(Ljava/util/Map;Lwma;Ljava/lang/Object;)Ljava/lang/Object;

    .line 333
    .line 334
    .line 335
    move-result-object v0

    .line 336
    check-cast v0, Ljava/lang/Number;

    .line 337
    .line 338
    invoke-virtual {v0}, Ljava/lang/Number;->floatValue()F

    .line 339
    .line 340
    .line 341
    move-result v0

    .line 342
    cmpg-float v0, v0, v1

    .line 343
    .line 344
    if-eqz v0, :cond_9

    .line 345
    .line 346
    sget-object v0, Lwly;->az:Lwlp;

    .line 347
    .line 348
    const/high16 v4, 0x3f800000    # 1.0f

    .line 349
    .line 350
    invoke-static {v4}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 351
    .line 352
    .line 353
    move-result-object v6

    .line 354
    invoke-static {p0, v0, v6}, Lwhw;->i(Ljava/util/Map;Lwma;Ljava/lang/Object;)Ljava/lang/Object;

    .line 355
    .line 356
    .line 357
    move-result-object v0

    .line 358
    check-cast v0, Ljava/lang/Number;

    .line 359
    .line 360
    invoke-virtual {v0}, Ljava/lang/Number;->floatValue()F

    .line 361
    .line 362
    .line 363
    move-result v0

    .line 364
    cmpg-float v0, v0, v4

    .line 365
    .line 366
    if-ltz v0, :cond_a

    .line 367
    .line 368
    sget-object v0, Lwly;->aB:Lwlp;

    .line 369
    .line 370
    invoke-static {p0, v0, v2}, Lwhw;->i(Ljava/util/Map;Lwma;Ljava/lang/Object;)Ljava/lang/Object;

    .line 371
    .line 372
    .line 373
    move-result-object p0

    .line 374
    check-cast p0, Ljava/lang/Number;

    .line 375
    .line 376
    invoke-virtual {p0}, Ljava/lang/Number;->floatValue()F

    .line 377
    .line 378
    .line 379
    move-result p0

    .line 380
    cmpl-float p0, p0, v1

    .line 381
    .line 382
    if-gtz p0, :cond_a

    .line 383
    .line 384
    :cond_9
    move v3, v5

    .line 385
    :cond_a
    return v3
.end method

.method public static synthetic f(Landroid/graphics/RuntimeShader;Ljava/util/Map;)V
    .locals 8

    .line 1
    const-string v0, "shader"

    .line 2
    .line 3
    invoke-static {p0, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-interface {p1}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 7
    .line 8
    .line 9
    move-result-object p1

    .line 10
    invoke-interface {p1}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 11
    .line 12
    .line 13
    move-result-object p1

    .line 14
    :goto_0
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 15
    .line 16
    .line 17
    move-result v0

    .line 18
    if-eqz v0, :cond_11

    .line 19
    .line 20
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 21
    .line 22
    .line 23
    move-result-object v0

    .line 24
    check-cast v0, Ljava/util/Map$Entry;

    .line 25
    .line 26
    invoke-interface {v0}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 27
    .line 28
    .line 29
    move-result-object v1

    .line 30
    check-cast v1, Lwma;

    .line 31
    .line 32
    invoke-interface {v0}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 33
    .line 34
    .line 35
    move-result-object v0

    .line 36
    const/4 v2, 0x0

    .line 37
    if-eqz v0, :cond_0

    .line 38
    .line 39
    instance-of v3, v0, [F

    .line 40
    .line 41
    if-nez v3, :cond_1

    .line 42
    .line 43
    instance-of v3, v0, [I

    .line 44
    .line 45
    if-nez v3, :cond_1

    .line 46
    .line 47
    :cond_0
    invoke-static {v2, v0}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 48
    .line 49
    .line 50
    move-result v3

    .line 51
    if-nez v3, :cond_10

    .line 52
    .line 53
    :cond_1
    :try_start_0
    invoke-interface {v1}, Lwma;->a()Ljava/lang/String;

    .line 54
    .line 55
    .line 56
    move-result-object v3

    .line 57
    if-eqz v1, :cond_f

    .line 58
    .line 59
    instance-of v4, v1, Lwlj;

    .line 60
    .line 61
    if-eqz v4, :cond_2

    .line 62
    .line 63
    const-string v2, "null cannot be cast to non-null type kotlin.Boolean"

    .line 64
    .line 65
    invoke-static {v0, v2}, Lacyo;->d(Ljava/lang/Object;Ljava/lang/String;)V

    .line 66
    .line 67
    .line 68
    check-cast v0, Ljava/lang/Boolean;

    .line 69
    .line 70
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 71
    .line 72
    .line 73
    move-result v0

    .line 74
    invoke-static {p0, v3, v0}, Lan$$ExternalSyntheticApiModelOutline0;->m$1(Landroid/graphics/RuntimeShader;Ljava/lang/String;I)V

    .line 75
    .line 76
    .line 77
    goto/16 :goto_2

    .line 78
    .line 79
    :cond_2
    instance-of v4, v1, Lwlp;
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    .line 80
    .line 81
    const-string v5, "null cannot be cast to non-null type kotlin.Float"

    .line 82
    .line 83
    if-eqz v4, :cond_3

    .line 84
    .line 85
    :try_start_1
    invoke-static {v0, v5}, Lacyo;->d(Ljava/lang/Object;Ljava/lang/String;)V

    .line 86
    .line 87
    .line 88
    check-cast v0, Ljava/lang/Float;

    .line 89
    .line 90
    invoke-virtual {v0}, Ljava/lang/Float;->floatValue()F

    .line 91
    .line 92
    .line 93
    move-result v0

    .line 94
    invoke-static {p0, v3, v0}, Lan$$ExternalSyntheticApiModelOutline0;->m(Landroid/graphics/RuntimeShader;Ljava/lang/String;F)V

    .line 95
    .line 96
    .line 97
    goto/16 :goto_2

    .line 98
    .line 99
    :cond_3
    instance-of v4, v1, Lwlr;

    .line 100
    .line 101
    if-eqz v4, :cond_4

    .line 102
    .line 103
    const-string v2, "null cannot be cast to non-null type kotlin.Int"

    .line 104
    .line 105
    invoke-static {v0, v2}, Lacyo;->d(Ljava/lang/Object;Ljava/lang/String;)V

    .line 106
    .line 107
    .line 108
    check-cast v0, Ljava/lang/Integer;

    .line 109
    .line 110
    invoke-virtual {v0}, Ljava/lang/Integer;->intValue()I

    .line 111
    .line 112
    .line 113
    move-result v0

    .line 114
    invoke-static {p0, v3, v0}, Lan$$ExternalSyntheticApiModelOutline0;->m$1(Landroid/graphics/RuntimeShader;Ljava/lang/String;I)V

    .line 115
    .line 116
    .line 117
    goto/16 :goto_2

    .line 118
    .line 119
    :cond_4
    instance-of v4, v1, Lwlk;

    .line 120
    .line 121
    if-eqz v4, :cond_7

    .line 122
    .line 123
    if-eqz v0, :cond_6

    .line 124
    .line 125
    instance-of v2, v0, Lbbv;

    .line 126
    .line 127
    if-eqz v2, :cond_5

    .line 128
    .line 129
    check-cast v0, Lbbv;

    .line 130
    .line 131
    iget-wide v4, v0, Lbbv;->a:J

    .line 132
    .line 133
    invoke-static {v4, v5}, Lbjl;->z(J)I

    .line 134
    .line 135
    .line 136
    move-result v0

    .line 137
    goto :goto_1

    .line 138
    :cond_5
    instance-of v2, v0, Ljava/lang/Integer;

    .line 139
    .line 140
    if-eqz v2, :cond_6

    .line 141
    .line 142
    check-cast v0, Ljava/lang/Number;

    .line 143
    .line 144
    invoke-virtual {v0}, Ljava/lang/Number;->intValue()I

    .line 145
    .line 146
    .line 147
    move-result v0

    .line 148
    :goto_1
    invoke-static {p0, v3, v0}, Lan$$ExternalSyntheticApiModelOutline0;->m(Landroid/graphics/RuntimeShader;Ljava/lang/String;I)V

    .line 149
    .line 150
    .line 151
    goto/16 :goto_2

    .line 152
    .line 153
    :cond_6
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 154
    .line 155
    const-string v2, "Value set to ColorUniform "

    .line 156
    .line 157
    const-string v3, " has the unsupported type. "

    .line 158
    .line 159
    invoke-static {v1, v2, v3}, La;->ce(Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 160
    .line 161
    .line 162
    move-result-object v2

    .line 163
    invoke-direct {v0, v2}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 164
    .line 165
    .line 166
    throw v0

    .line 167
    :cond_7
    instance-of v4, v1, Lwlo;
    :try_end_1
    .catch Ljava/lang/Exception; {:try_start_1 .. :try_end_1} :catch_0

    .line 168
    .line 169
    const-string v6, "null cannot be cast to non-null type kotlin.FloatArray"

    .line 170
    .line 171
    if-eqz v4, :cond_8

    .line 172
    .line 173
    :try_start_2
    invoke-static {v0, v6}, Lacyo;->d(Ljava/lang/Object;Ljava/lang/String;)V

    .line 174
    .line 175
    .line 176
    check-cast v0, [F

    .line 177
    .line 178
    invoke-static {p0, v3, v0}, Lan$$ExternalSyntheticApiModelOutline0;->m(Landroid/graphics/RuntimeShader;Ljava/lang/String;[F)V

    .line 179
    .line 180
    .line 181
    goto/16 :goto_2

    .line 182
    .line 183
    :cond_8
    instance-of v4, v1, Lwlw;

    .line 184
    .line 185
    if-eqz v4, :cond_a

    .line 186
    .line 187
    instance-of v2, v0, Landroid/graphics/BitmapShader;

    .line 188
    .line 189
    if-eqz v2, :cond_9

    .line 190
    .line 191
    check-cast v0, Landroid/graphics/BitmapShader;

    .line 192
    .line 193
    invoke-static {p0, v3, v0}, Lan$$ExternalSyntheticApiModelOutline0;->m(Landroid/graphics/RuntimeShader;Ljava/lang/String;Landroid/graphics/BitmapShader;)V

    .line 194
    .line 195
    .line 196
    goto/16 :goto_2

    .line 197
    .line 198
    :cond_9
    const-string v2, "null cannot be cast to non-null type android.graphics.Shader"

    .line 199
    .line 200
    invoke-static {v0, v2}, Lacyo;->d(Ljava/lang/Object;Ljava/lang/String;)V

    .line 201
    .line 202
    .line 203
    check-cast v0, Landroid/graphics/Shader;

    .line 204
    .line 205
    invoke-static {p0, v3, v0}, Lan$$ExternalSyntheticApiModelOutline0;->m(Landroid/graphics/RuntimeShader;Ljava/lang/String;Landroid/graphics/Shader;)V

    .line 206
    .line 207
    .line 208
    goto/16 :goto_2

    .line 209
    .line 210
    :cond_a
    instance-of v4, v1, Lwlq;

    .line 211
    .line 212
    if-eqz v4, :cond_b

    .line 213
    .line 214
    const-string v2, "null cannot be cast to non-null type kotlin.IntArray"

    .line 215
    .line 216
    invoke-static {v0, v2}, Lacyo;->d(Ljava/lang/Object;Ljava/lang/String;)V

    .line 217
    .line 218
    .line 219
    check-cast v0, [I

    .line 220
    .line 221
    invoke-static {p0, v3, v0}, Lan$$ExternalSyntheticApiModelOutline0;->m(Landroid/graphics/RuntimeShader;Ljava/lang/String;[I)V

    .line 222
    .line 223
    .line 224
    goto/16 :goto_2

    .line 225
    .line 226
    :cond_b
    instance-of v4, v1, Lwls;

    .line 227
    .line 228
    if-eqz v4, :cond_c

    .line 229
    .line 230
    invoke-static {v0, v6}, Lacyo;->d(Ljava/lang/Object;Ljava/lang/String;)V

    .line 231
    .line 232
    .line 233
    check-cast v0, [F

    .line 234
    .line 235
    invoke-static {p0, v3, v0}, Lan$$ExternalSyntheticApiModelOutline0;->m(Landroid/graphics/RuntimeShader;Ljava/lang/String;[F)V

    .line 236
    .line 237
    .line 238
    goto :goto_2

    .line 239
    :cond_c
    instance-of v4, v1, Lwlt;

    .line 240
    .line 241
    if-eqz v4, :cond_d

    .line 242
    .line 243
    const-string v2, "null cannot be cast to non-null type androidx.compose.ui.geometry.Offset"

    .line 244
    .line 245
    invoke-static {v0, v2}, Lacyo;->d(Ljava/lang/Object;Ljava/lang/String;)V

    .line 246
    .line 247
    .line 248
    check-cast v0, Lbbt;

    .line 249
    .line 250
    iget-wide v4, v0, Lbbt;->a:J

    .line 251
    .line 252
    const/16 v0, 0x20

    .line 253
    .line 254
    shr-long v6, v4, v0

    .line 255
    .line 256
    long-to-int v0, v6

    .line 257
    invoke-static {v0}, Ljava/lang/Float;->intBitsToFloat(I)F

    .line 258
    .line 259
    .line 260
    move-result v0

    .line 261
    const-wide v6, 0xffffffffL

    .line 262
    .line 263
    .line 264
    .line 265
    .line 266
    and-long/2addr v4, v6

    .line 267
    long-to-int v2, v4

    .line 268
    invoke-static {v2}, Ljava/lang/Float;->intBitsToFloat(I)F

    .line 269
    .line 270
    .line 271
    move-result v2

    .line 272
    invoke-static {p0, v3, v0, v2}, Lan$$ExternalSyntheticApiModelOutline0;->m(Landroid/graphics/RuntimeShader;Ljava/lang/String;FF)V

    .line 273
    .line 274
    .line 275
    goto :goto_2

    .line 276
    :cond_d
    instance-of v4, v1, Lwlv;

    .line 277
    .line 278
    if-nez v4, :cond_e

    .line 279
    .line 280
    instance-of v2, v1, Lwlz;

    .line 281
    .line 282
    if-eqz v2, :cond_f

    .line 283
    .line 284
    invoke-static {v0, v5}, Lacyo;->d(Ljava/lang/Object;Ljava/lang/String;)V

    .line 285
    .line 286
    .line 287
    check-cast v0, Ljava/lang/Float;

    .line 288
    .line 289
    invoke-virtual {v0}, Ljava/lang/Float;->floatValue()F

    .line 290
    .line 291
    .line 292
    move-result v0

    .line 293
    invoke-static {p0, v3, v0}, Lan$$ExternalSyntheticApiModelOutline0;->m(Landroid/graphics/RuntimeShader;Ljava/lang/String;F)V

    .line 294
    .line 295
    .line 296
    goto :goto_2

    .line 297
    :cond_e
    const-string v3, "null cannot be cast to non-null type com.google.android.shaderlib.energyeffects.shader.Resolution"

    .line 298
    .line 299
    invoke-static {v0, v3}, Lacyo;->d(Ljava/lang/Object;Ljava/lang/String;)V

    .line 300
    .line 301
    .line 302
    check-cast v0, Lwlu;

    .line 303
    .line 304
    throw v2

    .line 305
    :cond_f
    new-instance v0, Lacti;

    .line 306
    .line 307
    invoke-direct {v0}, Lacti;-><init>()V

    .line 308
    .line 309
    .line 310
    throw v0
    :try_end_2
    .catch Ljava/lang/Exception; {:try_start_2 .. :try_end_2} :catch_0

    .line 311
    :catch_0
    move-exception v0

    .line 312
    invoke-interface {v1}, Lwma;->a()Ljava/lang/String;

    .line 313
    .line 314
    .line 315
    move-result-object v1

    .line 316
    new-instance v2, Ljava/lang/StringBuilder;

    .line 317
    .line 318
    const-string v3, "Failed to set uniform "

    .line 319
    .line 320
    invoke-direct {v2, v3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 321
    .line 322
    .line 323
    invoke-virtual {v2, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 324
    .line 325
    .line 326
    const-string v1, ": "

    .line 327
    .line 328
    invoke-virtual {v2, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 329
    .line 330
    .line 331
    invoke-virtual {v2, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 332
    .line 333
    .line 334
    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 335
    .line 336
    .line 337
    move-result-object v1

    .line 338
    const-string v2, "UniformShaderSetter"

    .line 339
    .line 340
    invoke-static {v2, v1, v0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 341
    .line 342
    .line 343
    :cond_10
    :goto_2
    goto/16 :goto_0

    .line 344
    .line 345
    :cond_11
    return-void
.end method

.method public static final g(Ladci;Lwin;Lacxw;)Ladco;
    .locals 4

    .line 1
    sget-object v0, Lacwd;->a:Lacwd;

    .line 2
    .line 3
    new-instance v1, Lckb;

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    const/4 v3, 0x2

    .line 7
    invoke-direct {v1, p1, p2, v2, v3}, Lckb;-><init>(Lwin;Lacxw;Lacvx;I)V

    .line 8
    .line 9
    .line 10
    const/4 p1, 0x4

    .line 11
    invoke-static {p0, v0, p1, v1}, Lacyz;->k(Ladci;Lacwc;ILacxw;)Ladco;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    return-object p0
.end method
