.class final Lfjo;
.super Lsej;
.source "PG"


# instance fields
.field final synthetic a:Lfjp;


# direct methods
.method public constructor <init>(Lfjp;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lfjo;->a:Lfjp;

    .line 5
    .line 6
    invoke-direct {p0}, Lsej;-><init>()V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final a(Lsei;Lsei;)V
    .locals 11

    .line 1
    iget-object p0, p0, Lfjo;->a:Lfjp;

    .line 2
    .line 3
    iput-object p2, p0, Lfjp;->f:Lsei;

    .line 4
    .line 5
    iget v0, p0, Lfjp;->i:I

    .line 6
    .line 7
    const/4 v1, 0x2

    .line 8
    const/4 v2, 0x1

    .line 9
    const-string v3, "handleUndoRangeChanged"

    .line 10
    .line 11
    const-string v4, "com/google/android/apps/inputmethod/libs/agenticdictation/extension/RamblerUndoStateMachine"

    .line 12
    .line 13
    const-string v5, "RamblerUndoStateMachine.java"

    .line 14
    .line 15
    if-ne v0, v1, :cond_0

    .line 16
    .line 17
    iput v2, p0, Lfjp;->i:I

    .line 18
    .line 19
    iget p1, p2, Lsei;->d:I

    .line 20
    .line 21
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 22
    .line 23
    .line 24
    move-result-object p1

    .line 25
    iput-object p1, p0, Lfjp;->b:Ljava/lang/Integer;

    .line 26
    .line 27
    sget-object p1, Lfjp;->a:Lxhg;

    .line 28
    .line 29
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 30
    .line 31
    .line 32
    move-result-object p1

    .line 33
    check-cast p1, Lxhd;

    .line 34
    .line 35
    const/16 p2, 0x9d

    .line 36
    .line 37
    invoke-interface {p1, v4, v3, p2, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 38
    .line 39
    .line 40
    move-result-object p1

    .line 41
    check-cast p1, Lxhd;

    .line 42
    .line 43
    iget-object p0, p0, Lfjp;->b:Ljava/lang/Integer;

    .line 44
    .line 45
    const-string p2, "Captured initial rewrittenChunkId: %d"

    .line 46
    .line 47
    invoke-interface {p1, p2, p0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 48
    .line 49
    .line 50
    return-void

    .line 51
    :cond_0
    iget-object v1, p0, Lfjp;->b:Ljava/lang/Integer;

    .line 52
    .line 53
    if-eqz v1, :cond_7

    .line 54
    .line 55
    iget-object v6, p0, Lfjp;->c:Ljava/lang/Integer;

    .line 56
    .line 57
    const/16 v7, 0xf

    .line 58
    .line 59
    const/4 v8, 0x0

    .line 60
    if-nez v6, :cond_2

    .line 61
    .line 62
    if-ne v0, v2, :cond_2

    .line 63
    .line 64
    invoke-virtual {v1}, Ljava/lang/Integer;->intValue()I

    .line 65
    .line 66
    .line 67
    move-result v0

    .line 68
    iget v6, p2, Lsei;->d:I

    .line 69
    .line 70
    if-eq v6, v0, :cond_2

    .line 71
    .line 72
    iget-object v9, p2, Lsei;->e:Ljava/util/Set;

    .line 73
    .line 74
    invoke-static {v9}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 75
    .line 76
    .line 77
    move-result-object v9

    .line 78
    new-instance v10, Lfjn;

    .line 79
    .line 80
    invoke-direct {v10, v0, v2}, Lfjn;-><init>(II)V

    .line 81
    .line 82
    .line 83
    invoke-interface {v9, v10}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    .line 84
    .line 85
    .line 86
    move-result-object v0

    .line 87
    new-instance v9, Lagm;

    .line 88
    .line 89
    invoke-direct {v9, v7}, Lagm;-><init>(I)V

    .line 90
    .line 91
    .line 92
    invoke-interface {v0, v9}, Lj$/util/stream/Stream;->max(Ljava/util/Comparator;)Lj$/util/Optional;

    .line 93
    .line 94
    .line 95
    move-result-object v0

    .line 96
    invoke-virtual {v0, v8}, Lj$/util/Optional;->orElse(Ljava/lang/Object;)Ljava/lang/Object;

    .line 97
    .line 98
    .line 99
    move-result-object v0

    .line 100
    check-cast v0, Ljava/lang/Integer;

    .line 101
    .line 102
    if-eqz v0, :cond_1

    .line 103
    .line 104
    invoke-virtual {v0}, Ljava/lang/Integer;->intValue()I

    .line 105
    .line 106
    .line 107
    move-result v9

    .line 108
    if-eq v6, v9, :cond_2

    .line 109
    .line 110
    :cond_1
    sget-object p1, Lfjp;->a:Lxhg;

    .line 111
    .line 112
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 113
    .line 114
    .line 115
    move-result-object p1

    .line 116
    check-cast p1, Lxhd;

    .line 117
    .line 118
    const/16 p2, 0xb1

    .line 119
    .line 120
    invoke-interface {p1, v4, v3, p2, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 121
    .line 122
    .line 123
    move-result-object p1

    .line 124
    check-cast p1, Lxhd;

    .line 125
    .line 126
    invoke-static {v6}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 127
    .line 128
    .line 129
    move-result-object p2

    .line 130
    const-string v2, "User exited State A (currentId=%d, rewrittenId=%d, originalId=%s). Resetting."

    .line 131
    .line 132
    invoke-interface {p1, v2, p2, v1, v0}, Lxhd;->O(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 133
    .line 134
    .line 135
    invoke-virtual {p0}, Lfjp;->b()V

    .line 136
    .line 137
    .line 138
    iput-object v8, p0, Lfjp;->b:Ljava/lang/Integer;

    .line 139
    .line 140
    return-void

    .line 141
    :cond_2
    iget v0, p0, Lfjp;->i:I

    .line 142
    .line 143
    const/4 v6, 0x3

    .line 144
    if-ne v0, v6, :cond_3

    .line 145
    .line 146
    iget-object v0, p0, Lfjp;->c:Ljava/lang/Integer;

    .line 147
    .line 148
    if-nez v0, :cond_3

    .line 149
    .line 150
    iget v0, p1, Lsei;->d:I

    .line 151
    .line 152
    invoke-virtual {v1}, Ljava/lang/Integer;->intValue()I

    .line 153
    .line 154
    .line 155
    move-result v6

    .line 156
    if-ne v0, v6, :cond_3

    .line 157
    .line 158
    iput v2, p0, Lfjp;->i:I

    .line 159
    .line 160
    iget p1, p2, Lsei;->d:I

    .line 161
    .line 162
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 163
    .line 164
    .line 165
    move-result-object p1

    .line 166
    iput-object p1, p0, Lfjp;->c:Ljava/lang/Integer;

    .line 167
    .line 168
    sget-object p1, Lfjp;->a:Lxhg;

    .line 169
    .line 170
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 171
    .line 172
    .line 173
    move-result-object p1

    .line 174
    check-cast p1, Lxhd;

    .line 175
    .line 176
    const/16 p2, 0xc1

    .line 177
    .line 178
    invoke-interface {p1, v4, v3, p2, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 179
    .line 180
    .line 181
    move-result-object p1

    .line 182
    check-cast p1, Lxhd;

    .line 183
    .line 184
    iget-object p0, p0, Lfjp;->c:Ljava/lang/Integer;

    .line 185
    .line 186
    const-string p2, "Captured transcriptChunkId: %d"

    .line 187
    .line 188
    invoke-interface {p1, p2, p0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 189
    .line 190
    .line 191
    return-void

    .line 192
    :cond_3
    iget-object v0, p0, Lfjp;->c:Ljava/lang/Integer;

    .line 193
    .line 194
    if-eqz v0, :cond_7

    .line 195
    .line 196
    invoke-virtual {v0}, Ljava/lang/Integer;->intValue()I

    .line 197
    .line 198
    .line 199
    move-result v0

    .line 200
    invoke-virtual {v1}, Ljava/lang/Integer;->intValue()I

    .line 201
    .line 202
    .line 203
    move-result v6

    .line 204
    iget v9, p2, Lsei;->d:I

    .line 205
    .line 206
    if-ne v9, v6, :cond_6

    .line 207
    .line 208
    iget v10, p1, Lsei;->d:I

    .line 209
    .line 210
    if-ne v10, v0, :cond_6

    .line 211
    .line 212
    sget-object p1, Lfjp;->a:Lxhg;

    .line 213
    .line 214
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 215
    .line 216
    .line 217
    move-result-object v0

    .line 218
    check-cast v0, Lxhd;

    .line 219
    .line 220
    const/16 v6, 0xcd

    .line 221
    .line 222
    invoke-interface {v0, v4, v3, v6, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 223
    .line 224
    .line 225
    move-result-object v0

    .line 226
    check-cast v0, Lxhd;

    .line 227
    .line 228
    const-string v6, "User reverted from Full Transcript to Cleaned up text."

    .line 229
    .line 230
    invoke-interface {v0, v6}, Lxhd;->t(Ljava/lang/String;)V

    .line 231
    .line 232
    .line 233
    invoke-virtual {v1}, Ljava/lang/Integer;->intValue()I

    .line 234
    .line 235
    .line 236
    move-result v0

    .line 237
    iget-object v6, p0, Lfjp;->d:Ljava/lang/String;

    .line 238
    .line 239
    sget-object v9, Lndf;->aA:Lomh;

    .line 240
    .line 241
    invoke-interface {v9}, Lomh;->g()Ljava/lang/Object;

    .line 242
    .line 243
    .line 244
    move-result-object v9

    .line 245
    check-cast v9, Ljava/lang/Boolean;

    .line 246
    .line 247
    invoke-virtual {v9}, Ljava/lang/Boolean;->booleanValue()Z

    .line 248
    .line 249
    .line 250
    move-result v9

    .line 251
    if-eqz v9, :cond_4

    .line 252
    .line 253
    iput-object v8, p0, Lfjp;->c:Ljava/lang/Integer;

    .line 254
    .line 255
    iput v2, p0, Lfjp;->i:I

    .line 256
    .line 257
    goto :goto_0

    .line 258
    :cond_4
    invoke-virtual {p0}, Lfjp;->b()V

    .line 259
    .line 260
    .line 261
    :goto_0
    iget-object p2, p2, Lsei;->e:Ljava/util/Set;

    .line 262
    .line 263
    invoke-static {p2}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 264
    .line 265
    .line 266
    move-result-object p2

    .line 267
    new-instance v2, Lfjn;

    .line 268
    .line 269
    const/4 v9, 0x0

    .line 270
    invoke-direct {v2, v0, v9}, Lfjn;-><init>(II)V

    .line 271
    .line 272
    .line 273
    invoke-interface {p2, v2}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    .line 274
    .line 275
    .line 276
    move-result-object p2

    .line 277
    new-instance v0, Lagm;

    .line 278
    .line 279
    invoke-direct {v0, v7}, Lagm;-><init>(I)V

    .line 280
    .line 281
    .line 282
    invoke-interface {p2, v0}, Lj$/util/stream/Stream;->max(Ljava/util/Comparator;)Lj$/util/Optional;

    .line 283
    .line 284
    .line 285
    move-result-object p2

    .line 286
    invoke-virtual {p2, v8}, Lj$/util/Optional;->orElse(Ljava/lang/Object;)Ljava/lang/Object;

    .line 287
    .line 288
    .line 289
    move-result-object p2

    .line 290
    check-cast p2, Ljava/lang/Integer;

    .line 291
    .line 292
    if-eqz p2, :cond_5

    .line 293
    .line 294
    const/16 p1, -0x27fe

    .line 295
    .line 296
    invoke-static {p1, v6}, Lojj;->e(ILjava/lang/Object;)Lojj;

    .line 297
    .line 298
    .line 299
    move-result-object v8

    .line 300
    iget-object p0, p0, Lfjp;->h:Loki;

    .line 301
    .line 302
    invoke-virtual {p2}, Ljava/lang/Integer;->intValue()I

    .line 303
    .line 304
    .line 305
    move-result v3

    .line 306
    invoke-virtual {v1}, Ljava/lang/Integer;->intValue()I

    .line 307
    .line 308
    .line 309
    move-result v4

    .line 310
    sget-object v5, Lxwj;->j:Lxwj;

    .line 311
    .line 312
    const p1, 0x7f140037

    .line 313
    .line 314
    .line 315
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 316
    .line 317
    .line 318
    move-result-object v6

    .line 319
    new-instance v2, Lsdy;

    .line 320
    .line 321
    const/4 v7, 0x2

    .line 322
    const/16 v9, 0x180

    .line 323
    .line 324
    invoke-direct/range {v2 .. v9}, Lsdy;-><init>(IILxwj;Ljava/lang/Integer;ILojj;I)V

    .line 325
    .line 326
    .line 327
    const/16 p1, -0x27cd

    .line 328
    .line 329
    invoke-static {p1, v2}, Lojj;->e(ILjava/lang/Object;)Lojj;

    .line 330
    .line 331
    .line 332
    move-result-object p1

    .line 333
    invoke-virtual {p0, p1}, Loki;->O(Lojj;)V

    .line 334
    .line 335
    .line 336
    goto :goto_1

    .line 337
    :cond_5
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 338
    .line 339
    .line 340
    move-result-object p0

    .line 341
    check-cast p0, Lxhd;

    .line 342
    .line 343
    const/16 p1, 0xf0

    .line 344
    .line 345
    invoke-interface {p0, v4, v3, p1, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 346
    .line 347
    .line 348
    move-result-object p0

    .line 349
    check-cast p0, Lxhd;

    .line 350
    .line 351
    const-string p1, "Could not find original chunk ID to restore State A."

    .line 352
    .line 353
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 354
    .line 355
    .line 356
    goto :goto_1

    .line 357
    :cond_6
    iget p1, p1, Lsei;->d:I

    .line 358
    .line 359
    if-ne p1, v0, :cond_7

    .line 360
    .line 361
    if-eq v9, v6, :cond_7

    .line 362
    .line 363
    sget-object p1, Lfjp;->a:Lxhg;

    .line 364
    .line 365
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 366
    .line 367
    .line 368
    move-result-object p1

    .line 369
    check-cast p1, Lxhd;

    .line 370
    .line 371
    const/16 p2, 0xf5

    .line 372
    .line 373
    invoke-interface {p1, v4, v3, p2, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 374
    .line 375
    .line 376
    move-result-object p1

    .line 377
    check-cast p1, Lxhd;

    .line 378
    .line 379
    const-string p2, "User edited text from Transcript state. Resetting session."

    .line 380
    .line 381
    invoke-interface {p1, p2}, Lxhd;->t(Ljava/lang/String;)V

    .line 382
    .line 383
    .line 384
    invoke-virtual {p0}, Lfjp;->b()V

    .line 385
    .line 386
    .line 387
    :cond_7
    :goto_1
    return-void
.end method
