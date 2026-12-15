.class public final synthetic Lsfa;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lojl;


# instance fields
.field public final synthetic a:Lsfd;


# direct methods
.method public synthetic constructor <init>(Lsfd;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lsfa;->a:Lsfd;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final m(Lojj;)Z
    .locals 12

    .line 1
    if-nez p1, :cond_0

    .line 2
    .line 3
    const-string v0, "event"

    .line 4
    .line 5
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    iget v0, p1, Lojj;->w:I

    .line 9
    .line 10
    add-int/lit8 v1, v0, -0x1

    .line 11
    .line 12
    const/4 v2, 0x0

    .line 13
    if-eqz v0, :cond_1d

    .line 14
    .line 15
    iget-object p0, p0, Lsfa;->a:Lsfd;

    .line 16
    .line 17
    const/16 v0, -0x273d

    .line 18
    .line 19
    const/16 v3, -0x27a3

    .line 20
    .line 21
    const/16 v4, -0x27e1

    .line 22
    .line 23
    const/16 v5, 0x35

    .line 24
    .line 25
    const/16 v6, 0x36

    .line 26
    .line 27
    const/4 v7, 0x1

    .line 28
    const/4 v8, 0x0

    .line 29
    if-eq v1, v7, :cond_e

    .line 30
    .line 31
    const/16 v9, 0x8

    .line 32
    .line 33
    if-ne v1, v9, :cond_1b

    .line 34
    .line 35
    iget-object p1, p1, Lojj;->u:Landroid/view/KeyEvent;

    .line 36
    .line 37
    if-eqz p1, :cond_1b

    .line 38
    .line 39
    invoke-virtual {p1}, Landroid/view/KeyEvent;->getKeyCode()I

    .line 40
    .line 41
    .line 42
    move-result v1

    .line 43
    if-eq v1, v6, :cond_1

    .line 44
    .line 45
    if-ne v1, v5, :cond_1b

    .line 46
    .line 47
    move v1, v5

    .line 48
    :cond_1
    invoke-virtual {p1}, Landroid/view/KeyEvent;->getAction()I

    .line 49
    .line 50
    .line 51
    move-result v9

    .line 52
    if-ne v9, v7, :cond_2

    .line 53
    .line 54
    sget-object v9, Lsex;->a:Ljava/util/EnumSet;

    .line 55
    .line 56
    sget-object v9, Lsew;->c:Lsew;

    .line 57
    .line 58
    invoke-static {v9, v7}, Lqev;->M(Lsew;Z)V

    .line 59
    .line 60
    .line 61
    :cond_2
    invoke-virtual {p1}, Landroid/view/KeyEvent;->isCtrlPressed()Z

    .line 62
    .line 63
    .line 64
    move-result v9

    .line 65
    if-eqz v9, :cond_1b

    .line 66
    .line 67
    invoke-virtual {p1}, Landroid/view/KeyEvent;->isAltPressed()Z

    .line 68
    .line 69
    .line 70
    move-result v9

    .line 71
    if-nez v9, :cond_1b

    .line 72
    .line 73
    invoke-virtual {p1}, Landroid/view/KeyEvent;->isSymPressed()Z

    .line 74
    .line 75
    .line 76
    move-result v9

    .line 77
    if-nez v9, :cond_1b

    .line 78
    .line 79
    invoke-virtual {p1}, Landroid/view/KeyEvent;->isShiftPressed()Z

    .line 80
    .line 81
    .line 82
    move-result v9

    .line 83
    invoke-virtual {p1}, Landroid/view/KeyEvent;->getAction()I

    .line 84
    .line 85
    .line 86
    move-result v10

    .line 87
    if-ne v1, v6, :cond_3

    .line 88
    .line 89
    if-nez v9, :cond_3

    .line 90
    .line 91
    move v11, v7

    .line 92
    goto :goto_0

    .line 93
    :cond_3
    move v11, v8

    .line 94
    :goto_0
    if-ne v1, v6, :cond_4

    .line 95
    .line 96
    if-nez v9, :cond_5

    .line 97
    .line 98
    :cond_4
    if-ne v1, v5, :cond_6

    .line 99
    .line 100
    if-nez v9, :cond_6

    .line 101
    .line 102
    :cond_5
    move v1, v7

    .line 103
    goto :goto_1

    .line 104
    :cond_6
    move v1, v8

    .line 105
    :goto_1
    if-nez v11, :cond_8

    .line 106
    .line 107
    if-eqz v1, :cond_1b

    .line 108
    .line 109
    if-nez v10, :cond_7

    .line 110
    .line 111
    move v1, v8

    .line 112
    goto :goto_2

    .line 113
    :cond_7
    move v1, v7

    .line 114
    :goto_2
    move v5, v1

    .line 115
    move v1, v7

    .line 116
    goto :goto_3

    .line 117
    :cond_8
    if-nez v10, :cond_9

    .line 118
    .line 119
    move v5, v8

    .line 120
    goto :goto_3

    .line 121
    :cond_9
    move v5, v7

    .line 122
    :goto_3
    invoke-static {}, Lqev;->O()Lsei;

    .line 123
    .line 124
    .line 125
    move-result-object v6

    .line 126
    if-eqz v11, :cond_a

    .line 127
    .line 128
    if-eqz v6, :cond_a

    .line 129
    .line 130
    iget v9, v6, Lsei;->b:I

    .line 131
    .line 132
    if-nez v9, :cond_a

    .line 133
    .line 134
    move v9, v7

    .line 135
    goto :goto_4

    .line 136
    :cond_a
    move v9, v8

    .line 137
    :goto_4
    if-eqz v1, :cond_b

    .line 138
    .line 139
    if-eqz v6, :cond_b

    .line 140
    .line 141
    iget v1, v6, Lsei;->c:I

    .line 142
    .line 143
    if-nez v1, :cond_b

    .line 144
    .line 145
    move v1, v7

    .line 146
    goto :goto_5

    .line 147
    :cond_b
    move v1, v8

    .line 148
    :goto_5
    if-nez v9, :cond_d

    .line 149
    .line 150
    if-nez v1, :cond_d

    .line 151
    .line 152
    if-eq v7, v5, :cond_1c

    .line 153
    .line 154
    if-eqz v11, :cond_c

    .line 155
    .line 156
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 157
    .line 158
    .line 159
    move-result-object p0

    .line 160
    invoke-static {v0, v2}, Lojj;->e(ILjava/lang/Object;)Lojj;

    .line 161
    .line 162
    .line 163
    move-result-object p1

    .line 164
    invoke-virtual {p0, p1}, Loki;->O(Lojj;)V

    .line 165
    .line 166
    .line 167
    return v7

    .line 168
    :cond_c
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 169
    .line 170
    .line 171
    move-result-object p0

    .line 172
    invoke-static {v3, v2}, Lojj;->e(ILjava/lang/Object;)Lojj;

    .line 173
    .line 174
    .line 175
    move-result-object p1

    .line 176
    invoke-virtual {p0, p1}, Loki;->O(Lojj;)V

    .line 177
    .line 178
    .line 179
    return v7

    .line 180
    :cond_d
    sget-object v0, Lqfa;->a:Lqez;

    .line 181
    .line 182
    invoke-virtual {p1}, Landroid/view/KeyEvent;->getKeyCode()I

    .line 183
    .line 184
    .line 185
    invoke-virtual {p1}, Landroid/view/KeyEvent;->isShiftPressed()Z

    .line 186
    .line 187
    .line 188
    if-eq v7, v5, :cond_1b

    .line 189
    .line 190
    sget-object p1, Lsex;->a:Ljava/util/EnumSet;

    .line 191
    .line 192
    sget-object p1, Lsew;->c:Lsew;

    .line 193
    .line 194
    invoke-static {p1}, Lqev;->N(Lsew;)V

    .line 195
    .line 196
    .line 197
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 198
    .line 199
    .line 200
    move-result-object p0

    .line 201
    invoke-static {v4, v2}, Lojj;->e(ILjava/lang/Object;)Lojj;

    .line 202
    .line 203
    .line 204
    move-result-object p1

    .line 205
    invoke-virtual {p0, p1}, Loki;->O(Lojj;)V

    .line 206
    .line 207
    .line 208
    goto/16 :goto_b

    .line 209
    .line 210
    :cond_e
    invoke-virtual {p1}, Lojj;->a()I

    .line 211
    .line 212
    .line 213
    move-result v1

    .line 214
    if-eq v1, v6, :cond_f

    .line 215
    .line 216
    if-ne v1, v5, :cond_1b

    .line 217
    .line 218
    move v1, v5

    .line 219
    :cond_f
    iget p1, p1, Lojj;->h:I

    .line 220
    .line 221
    and-int/lit16 v9, p1, 0x7000

    .line 222
    .line 223
    if-eqz v9, :cond_1b

    .line 224
    .line 225
    and-int/lit8 v9, p1, 0x32

    .line 226
    .line 227
    if-nez v9, :cond_1b

    .line 228
    .line 229
    and-int/lit8 v9, p1, 0x4

    .line 230
    .line 231
    if-nez v9, :cond_1b

    .line 232
    .line 233
    and-int/lit16 p1, p1, 0xc1

    .line 234
    .line 235
    if-eqz p1, :cond_10

    .line 236
    .line 237
    move p1, v7

    .line 238
    goto :goto_6

    .line 239
    :cond_10
    move p1, v8

    .line 240
    :goto_6
    if-ne v1, v6, :cond_11

    .line 241
    .line 242
    if-nez p1, :cond_11

    .line 243
    .line 244
    move v9, v7

    .line 245
    goto :goto_7

    .line 246
    :cond_11
    move v9, v8

    .line 247
    :goto_7
    if-ne v1, v6, :cond_12

    .line 248
    .line 249
    if-nez p1, :cond_13

    .line 250
    .line 251
    :cond_12
    if-ne v1, v5, :cond_14

    .line 252
    .line 253
    if-nez p1, :cond_14

    .line 254
    .line 255
    :cond_13
    move p1, v7

    .line 256
    goto :goto_8

    .line 257
    :cond_14
    move p1, v8

    .line 258
    :goto_8
    if-nez v9, :cond_15

    .line 259
    .line 260
    if-eqz p1, :cond_1b

    .line 261
    .line 262
    move p1, v7

    .line 263
    :cond_15
    invoke-static {}, Lqev;->O()Lsei;

    .line 264
    .line 265
    .line 266
    move-result-object v1

    .line 267
    if-eqz v9, :cond_16

    .line 268
    .line 269
    if-eqz v1, :cond_16

    .line 270
    .line 271
    iget v5, v1, Lsei;->b:I

    .line 272
    .line 273
    if-nez v5, :cond_16

    .line 274
    .line 275
    move v5, v7

    .line 276
    goto :goto_9

    .line 277
    :cond_16
    move v5, v8

    .line 278
    :goto_9
    if-eqz p1, :cond_17

    .line 279
    .line 280
    if-eqz v1, :cond_17

    .line 281
    .line 282
    iget p1, v1, Lsei;->c:I

    .line 283
    .line 284
    if-nez p1, :cond_17

    .line 285
    .line 286
    move p1, v7

    .line 287
    goto :goto_a

    .line 288
    :cond_17
    move p1, v8

    .line 289
    :goto_a
    if-nez v5, :cond_19

    .line 290
    .line 291
    if-nez p1, :cond_19

    .line 292
    .line 293
    if-eqz v9, :cond_18

    .line 294
    .line 295
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 296
    .line 297
    .line 298
    move-result-object p0

    .line 299
    invoke-static {v0, v2}, Lojj;->e(ILjava/lang/Object;)Lojj;

    .line 300
    .line 301
    .line 302
    move-result-object p1

    .line 303
    invoke-virtual {p0, p1}, Loki;->O(Lojj;)V

    .line 304
    .line 305
    .line 306
    goto :goto_c

    .line 307
    :cond_18
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 308
    .line 309
    .line 310
    move-result-object p0

    .line 311
    invoke-static {v3, v2}, Lojj;->e(ILjava/lang/Object;)Lojj;

    .line 312
    .line 313
    .line 314
    move-result-object p1

    .line 315
    invoke-virtual {p0, p1}, Loki;->O(Lojj;)V

    .line 316
    .line 317
    .line 318
    goto :goto_c

    .line 319
    :cond_19
    sget-object p1, Lsex;->a:Ljava/util/EnumSet;

    .line 320
    .line 321
    sget-object p1, Lsew;->c:Lsew;

    .line 322
    .line 323
    invoke-static {p1}, Lqev;->N(Lsew;)V

    .line 324
    .line 325
    .line 326
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 327
    .line 328
    .line 329
    move-result-object p1

    .line 330
    invoke-static {v4, v2}, Lojj;->e(ILjava/lang/Object;)Lojj;

    .line 331
    .line 332
    .line 333
    move-result-object v0

    .line 334
    invoke-virtual {p1, v0}, Loki;->O(Lojj;)V

    .line 335
    .line 336
    .line 337
    iget-object p1, p0, Lsfd;->d:Ladds;

    .line 338
    .line 339
    if-eqz p1, :cond_1a

    .line 340
    .line 341
    invoke-interface {p1, v2}, Ladds;->t(Ljava/util/concurrent/CancellationException;)V

    .line 342
    .line 343
    .line 344
    :cond_1a
    iget-object p1, p0, Lsfd;->b:Ladci;

    .line 345
    .line 346
    new-instance v0, Lsfb;

    .line 347
    .line 348
    invoke-direct {v0, v2, v8}, Lsfb;-><init>(Lacvx;I)V

    .line 349
    .line 350
    .line 351
    const/4 v1, 0x3

    .line 352
    invoke-static {p1, v2, v8, v0, v1}, Lacyz;->n(Ladci;Lacwc;ILacxw;I)Ladds;

    .line 353
    .line 354
    .line 355
    move-result-object p1

    .line 356
    iput-object p1, p0, Lsfd;->d:Ladds;

    .line 357
    .line 358
    :cond_1b
    :goto_b
    move v7, v8

    .line 359
    :cond_1c
    :goto_c
    return v7

    .line 360
    :cond_1d
    throw v2
.end method
