.class public final Lgjz;
.super Lojv;
.source "PG"

# interfaces
.implements Lojl;


# static fields
.field private static final a:Lxhg;


# instance fields
.field private final b:Lqhw;

.field private final c:Lgsq;

.field private final d:Lgsv;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/expression/candidatesupplier/ExpressionSelectCandidateConsumer"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lgjz;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Lqhw;Lgsq;Lgsv;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Lojv;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lgjz;->b:Lqhw;

    .line 5
    .line 6
    iput-object p2, p0, Lgjz;->c:Lgsq;

    .line 7
    .line 8
    iput-object p3, p0, Lgjz;->d:Lgsv;

    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method protected final c()V
    .locals 0

    .line 1
    return-void
.end method

.method protected final if()V
    .locals 0

    .line 1
    return-void
.end method

.method public final m(Lojj;)Z
    .locals 10

    .line 1
    iget-object v0, p1, Lojj;->a:Lqdz;

    .line 2
    .line 3
    sget-object v1, Lqdz;->a:Lqdz;

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    if-ne v0, v1, :cond_c

    .line 7
    .line 8
    invoke-virtual {p1}, Lojj;->g()Lqey;

    .line 9
    .line 10
    .line 11
    move-result-object v0

    .line 12
    if-eqz v0, :cond_c

    .line 13
    .line 14
    iget v1, v0, Lqey;->c:I

    .line 15
    .line 16
    const/16 v3, -0x2712

    .line 17
    .line 18
    if-ne v1, v3, :cond_c

    .line 19
    .line 20
    iget-object v0, v0, Lqey;->e:Ljava/lang/Object;

    .line 21
    .line 22
    instance-of v1, v0, Ltoi;

    .line 23
    .line 24
    if-eqz v1, :cond_c

    .line 25
    .line 26
    check-cast v0, Ltoi;

    .line 27
    .line 28
    iget-object v0, v0, Ltoi;->a:Lozm;

    .line 29
    .line 30
    iget-object v1, v0, Lozm;->e:Lozl;

    .line 31
    .line 32
    sget-object v3, Lozl;->h:Lozl;

    .line 33
    .line 34
    if-ne v1, v3, :cond_0

    .line 35
    .line 36
    iget-object v3, v0, Lozm;->a:Ljava/lang/CharSequence;

    .line 37
    .line 38
    if-eqz v3, :cond_0

    .line 39
    .line 40
    iget-object p0, p0, Lgjz;->c:Lgsq;

    .line 41
    .line 42
    invoke-interface {v3}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 43
    .line 44
    .line 45
    move-result-object p1

    .line 46
    invoke-virtual {p0, p1}, Lgsq;->d(Ljava/lang/String;)V

    .line 47
    .line 48
    .line 49
    return v2

    .line 50
    :cond_0
    sget-object v3, Lozl;->k:Lozl;

    .line 51
    .line 52
    if-ne v1, v3, :cond_c

    .line 53
    .line 54
    iget v1, v0, Lozm;->w:I

    .line 55
    .line 56
    const/4 v3, 0x6

    .line 57
    const/4 v4, 0x4

    .line 58
    const/4 v5, 0x5

    .line 59
    const/4 v6, 0x3

    .line 60
    const/4 v7, 0x2

    .line 61
    const/4 v8, 0x1

    .line 62
    if-eq v1, v8, :cond_4

    .line 63
    .line 64
    if-eq v1, v5, :cond_4

    .line 65
    .line 66
    if-eq v1, v4, :cond_4

    .line 67
    .line 68
    const/16 v9, 0x9

    .line 69
    .line 70
    if-eq v1, v9, :cond_4

    .line 71
    .line 72
    if-eq v1, v3, :cond_1

    .line 73
    .line 74
    const/16 v3, 0xa

    .line 75
    .line 76
    if-eq v1, v3, :cond_1

    .line 77
    .line 78
    new-array p0, v8, [Ljava/lang/Object;

    .line 79
    .line 80
    aput-object p1, p0, v2

    .line 81
    .line 82
    const-string p1, "Unhandled expression event %s"

    .line 83
    .line 84
    invoke-static {p1, p0}, Lskj;->a(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 85
    .line 86
    .line 87
    move-result-object p0

    .line 88
    invoke-static {p0}, Lskj;->c(Ljava/lang/String;)V

    .line 89
    .line 90
    .line 91
    goto/16 :goto_0

    .line 92
    .line 93
    :cond_1
    iget-object p1, p0, Lgjz;->b:Lqhw;

    .line 94
    .line 95
    sget-object v1, Lgjg;->e:Lgjg;

    .line 96
    .line 97
    invoke-static {v6}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 98
    .line 99
    .line 100
    move-result-object v3

    .line 101
    new-array v4, v8, [Ljava/lang/Object;

    .line 102
    .line 103
    aput-object v3, v4, v2

    .line 104
    .line 105
    invoke-interface {p1, v1, v4}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 106
    .line 107
    .line 108
    iget-object v1, v0, Lozm;->m:Ljava/lang/Object;

    .line 109
    .line 110
    const-class v3, Lgkc;

    .line 111
    .line 112
    invoke-static {v3, v1}, Lskj;->h(Ljava/lang/Class;Ljava/lang/Object;)Lwrk;

    .line 113
    .line 114
    .line 115
    move-result-object v1

    .line 116
    invoke-virtual {v1}, Lwrk;->f()Z

    .line 117
    .line 118
    .line 119
    move-result v3

    .line 120
    if-eqz v3, :cond_3

    .line 121
    .line 122
    sget-object v3, Lgjg;->f:Lgjg;

    .line 123
    .line 124
    invoke-virtual {v1}, Lwrk;->b()Ljava/lang/Object;

    .line 125
    .line 126
    .line 127
    move-result-object v4

    .line 128
    check-cast v4, Lgkc;

    .line 129
    .line 130
    invoke-virtual {v4}, Lgkc;->c()Lzeg;

    .line 131
    .line 132
    .line 133
    move-result-object v4

    .line 134
    new-array v5, v7, [Ljava/lang/Object;

    .line 135
    .line 136
    aput-object v0, v5, v2

    .line 137
    .line 138
    aput-object v4, v5, v8

    .line 139
    .line 140
    invoke-interface {p1, v3, v5}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 141
    .line 142
    .line 143
    invoke-virtual {v1}, Lwrk;->b()Ljava/lang/Object;

    .line 144
    .line 145
    .line 146
    move-result-object v0

    .line 147
    check-cast v0, Lgkc;

    .line 148
    .line 149
    invoke-virtual {v0}, Lgkc;->k()Z

    .line 150
    .line 151
    .line 152
    move-result v0

    .line 153
    if-nez v0, :cond_2

    .line 154
    .line 155
    invoke-virtual {v1}, Lwrk;->b()Ljava/lang/Object;

    .line 156
    .line 157
    .line 158
    move-result-object p0

    .line 159
    check-cast p0, Lgkc;

    .line 160
    .line 161
    sget-object p0, Lgjz;->a:Lxhg;

    .line 162
    .line 163
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 164
    .line 165
    .line 166
    move-result-object p0

    .line 167
    check-cast p0, Lxhd;

    .line 168
    .line 169
    const/16 p1, 0x91

    .line 170
    .line 171
    const-string v0, "ExpressionSelectCandidateConsumer.java"

    .line 172
    .line 173
    const-string v1, "com/google/android/apps/inputmethod/libs/expression/candidatesupplier/ExpressionSelectCandidateConsumer"

    .line 174
    .line 175
    const-string v2, "handleImageEvent"

    .line 176
    .line 177
    invoke-interface {p0, v1, v2, p1, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 178
    .line 179
    .line 180
    move-result-object p0

    .line 181
    check-cast p0, Lxhd;

    .line 182
    .line 183
    const-string p1, "Not expression moment or proactive creative sticker, but trigger expression candidate selection"

    .line 184
    .line 185
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 186
    .line 187
    .line 188
    goto :goto_0

    .line 189
    :cond_2
    invoke-virtual {v1}, Lwrk;->b()Ljava/lang/Object;

    .line 190
    .line 191
    .line 192
    move-result-object v0

    .line 193
    check-cast v0, Lgkc;

    .line 194
    .line 195
    const-class v1, Lcom/google/android/apps/inputmethod/libs/expression/expressionmoment/IExpressionMomentExtension;

    .line 196
    .line 197
    const-string v3, "query"

    .line 198
    .line 199
    const-string v4, "extension_interface"

    .line 200
    .line 201
    invoke-static {v4, v1, v3, v0}, Lwze;->l(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lwze;

    .line 202
    .line 203
    .line 204
    move-result-object v0

    .line 205
    new-instance v1, Lqey;

    .line 206
    .line 207
    const/4 v3, 0x0

    .line 208
    const v4, 0x7fffffff

    .line 209
    .line 210
    .line 211
    const/16 v5, -0x274b

    .line 212
    .line 213
    invoke-direct {v1, v5, v3, v0, v4}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 214
    .line 215
    .line 216
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 217
    .line 218
    .line 219
    move-result-object p0

    .line 220
    invoke-static {v1}, Lojj;->d(Lqey;)Lojj;

    .line 221
    .line 222
    .line 223
    move-result-object v0

    .line 224
    invoke-virtual {p0, v0}, Loki;->O(Lojj;)V

    .line 225
    .line 226
    .line 227
    sget-object p0, Lgyn;->P:Lgyn;

    .line 228
    .line 229
    new-array v0, v2, [Ljava/lang/Object;

    .line 230
    .line 231
    invoke-interface {p1, p0, v0}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 232
    .line 233
    .line 234
    :cond_3
    :goto_0
    move v2, v8

    .line 235
    return v2

    .line 236
    :cond_4
    iget-object p1, v0, Lozm;->m:Ljava/lang/Object;

    .line 237
    .line 238
    const-class v0, Lgkn;

    .line 239
    .line 240
    invoke-static {v0, p1}, Lskj;->h(Ljava/lang/Class;Ljava/lang/Object;)Lwrk;

    .line 241
    .line 242
    .line 243
    move-result-object p1

    .line 244
    invoke-virtual {p1}, Lwrk;->f()Z

    .line 245
    .line 246
    .line 247
    move-result v0

    .line 248
    if-eqz v0, :cond_c

    .line 249
    .line 250
    invoke-virtual {p1}, Lwrk;->b()Ljava/lang/Object;

    .line 251
    .line 252
    .line 253
    move-result-object v0

    .line 254
    check-cast v0, Lgkn;

    .line 255
    .line 256
    invoke-virtual {v0}, Lgkn;->f()I

    .line 257
    .line 258
    .line 259
    move-result v0

    .line 260
    if-ne v0, v7, :cond_5

    .line 261
    .line 262
    iget-object v0, p0, Lgjz;->c:Lgsq;

    .line 263
    .line 264
    invoke-virtual {p1}, Lwrk;->b()Ljava/lang/Object;

    .line 265
    .line 266
    .line 267
    move-result-object v1

    .line 268
    check-cast v1, Lgkn;

    .line 269
    .line 270
    iget-object v1, v1, Lgkn;->b:Lzeg;

    .line 271
    .line 272
    iget-object v1, v1, Lzeg;->e:Ljava/lang/String;

    .line 273
    .line 274
    invoke-virtual {v0, v1}, Lgsq;->d(Ljava/lang/String;)V

    .line 275
    .line 276
    .line 277
    goto :goto_1

    .line 278
    :cond_5
    invoke-virtual {p1}, Lwrk;->b()Ljava/lang/Object;

    .line 279
    .line 280
    .line 281
    move-result-object v0

    .line 282
    check-cast v0, Lgkn;

    .line 283
    .line 284
    invoke-virtual {v0}, Lgkn;->f()I

    .line 285
    .line 286
    .line 287
    move-result v0

    .line 288
    if-ne v0, v6, :cond_6

    .line 289
    .line 290
    iget-object v0, p0, Lgjz;->d:Lgsv;

    .line 291
    .line 292
    invoke-virtual {p1}, Lwrk;->b()Ljava/lang/Object;

    .line 293
    .line 294
    .line 295
    move-result-object v1

    .line 296
    check-cast v1, Lgkn;

    .line 297
    .line 298
    iget-object v1, v1, Lgkn;->b:Lzeg;

    .line 299
    .line 300
    iget-object v1, v1, Lzeg;->e:Ljava/lang/String;

    .line 301
    .line 302
    invoke-virtual {v0, v1}, Lgsv;->b(Ljava/lang/String;)V

    .line 303
    .line 304
    .line 305
    :cond_6
    :goto_1
    iget-object p0, p0, Lgjz;->b:Lqhw;

    .line 306
    .line 307
    sget-object v0, Lgjg;->c:Lgjg;

    .line 308
    .line 309
    invoke-virtual {p1}, Lwrk;->b()Ljava/lang/Object;

    .line 310
    .line 311
    .line 312
    move-result-object v1

    .line 313
    check-cast v1, Lgkn;

    .line 314
    .line 315
    iget-object v1, v1, Lgkn;->b:Lzeg;

    .line 316
    .line 317
    if-eqz v1, :cond_8

    .line 318
    .line 319
    iget v1, v1, Lzeg;->d:I

    .line 320
    .line 321
    invoke-static {v1}, Lzdq;->b(I)Lzdq;

    .line 322
    .line 323
    .line 324
    move-result-object v1

    .line 325
    if-nez v1, :cond_7

    .line 326
    .line 327
    sget-object v1, Lzdq;->a:Lzdq;

    .line 328
    .line 329
    :cond_7
    invoke-virtual {v1}, Lzdq;->ordinal()I

    .line 330
    .line 331
    .line 332
    move-result v1

    .line 333
    if-eq v1, v6, :cond_b

    .line 334
    .line 335
    const/16 v4, 0xf

    .line 336
    .line 337
    if-eq v1, v4, :cond_a

    .line 338
    .line 339
    const/16 v4, 0x16

    .line 340
    .line 341
    if-eq v1, v4, :cond_9

    .line 342
    .line 343
    packed-switch v1, :pswitch_data_0

    .line 344
    .line 345
    .line 346
    :cond_8
    move v3, v2

    .line 347
    goto :goto_2

    .line 348
    :pswitch_0
    move v3, v5

    .line 349
    goto :goto_2

    .line 350
    :pswitch_1
    move v3, v7

    .line 351
    goto :goto_2

    .line 352
    :cond_9
    const/4 v3, 0x7

    .line 353
    goto :goto_2

    .line 354
    :cond_a
    move v3, v8

    .line 355
    goto :goto_2

    .line 356
    :cond_b
    move v3, v4

    .line 357
    :goto_2
    :pswitch_2
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 358
    .line 359
    .line 360
    move-result-object v1

    .line 361
    new-array v3, v8, [Ljava/lang/Object;

    .line 362
    .line 363
    aput-object v1, v3, v2

    .line 364
    .line 365
    invoke-interface {p0, v0, v3}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 366
    .line 367
    .line 368
    invoke-virtual {p1}, Lwrk;->b()Ljava/lang/Object;

    .line 369
    .line 370
    .line 371
    move-result-object p1

    .line 372
    check-cast p1, Lgkn;

    .line 373
    .line 374
    iget-boolean p1, p1, Lgkn;->c:Z

    .line 375
    .line 376
    if-eqz p1, :cond_c

    .line 377
    .line 378
    sget-object p1, Lgyn;->W:Lgyn;

    .line 379
    .line 380
    new-array v0, v2, [Ljava/lang/Object;

    .line 381
    .line 382
    invoke-interface {p0, p1, v0}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 383
    .line 384
    .line 385
    :cond_c
    return v2

    .line 386
    nop

    .line 387
    :pswitch_data_0
    .packed-switch 0x11
        :pswitch_1
        :pswitch_0
        :pswitch_2
    .end packed-switch
.end method

.method public final n()Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method
