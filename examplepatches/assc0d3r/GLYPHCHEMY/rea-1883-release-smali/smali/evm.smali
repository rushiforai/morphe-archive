.class public final synthetic Levm;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lomj;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Lgey;I)V
    .locals 0

    .line 1
    iput p2, p0, Levm;->$cid:I

    .line 2
    .line 3
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Levm;->a:Ljava/lang/Object;

    .line 7
    .line 8
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 12
    iput p2, p0, Levm;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Levm;->a:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final gI(Ljava/util/Set;)V
    .locals 4

    .line 1
    iget v0, p0, Levm;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    packed-switch v0, :pswitch_data_0

    .line 5
    .line 6
    .line 7
    iget-object p0, p0, Levm;->a:Ljava/lang/Object;

    .line 8
    .line 9
    check-cast p0, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInitListener;

    .line 10
    .line 11
    invoke-static {p0, p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInitListener;->$r8$lambda$ky_dE2J--YQKtaZdqYeB21Lzsac(Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInitListener;Ljava/util/Set;)V

    .line 12
    .line 13
    .line 14
    return-void

    .line 15
    :pswitch_0
    iget-object p0, p0, Levm;->a:Ljava/lang/Object;

    .line 16
    .line 17
    check-cast p0, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInitListener;

    .line 18
    .line 19
    invoke-static {p0, p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInitListener;->$r8$lambda$rtj1Y2DFbndbr7j78hIRWWv237o(Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInitListener;Ljava/util/Set;)V

    .line 20
    .line 21
    .line 22
    return-void

    .line 23
    :pswitch_1
    iget-object p0, p0, Levm;->a:Ljava/lang/Object;

    .line 24
    .line 25
    check-cast p0, Lqjf;

    .line 26
    .line 27
    invoke-virtual {p0}, Lqjf;->w()V

    .line 28
    .line 29
    .line 30
    return-void

    .line 31
    :pswitch_2
    iget-object p0, p0, Levm;->a:Ljava/lang/Object;

    .line 32
    .line 33
    check-cast p0, Lpxp;

    .line 34
    .line 35
    invoke-virtual {p0}, Lpxp;->b()V

    .line 36
    .line 37
    .line 38
    invoke-virtual {p0}, Lpxp;->a()V

    .line 39
    .line 40
    .line 41
    return-void

    .line 42
    :pswitch_3
    iget-object p0, p0, Levm;->a:Ljava/lang/Object;

    .line 43
    .line 44
    check-cast p0, Loas;

    .line 45
    .line 46
    invoke-virtual {p0}, Loas;->b()V

    .line 47
    .line 48
    .line 49
    return-void

    .line 50
    :pswitch_4
    iget-object p0, p0, Levm;->a:Ljava/lang/Object;

    .line 51
    .line 52
    check-cast p0, Lmrb;

    .line 53
    .line 54
    invoke-virtual {p0}, Lmrb;->j()V

    .line 55
    .line 56
    .line 57
    return-void

    .line 58
    :pswitch_5
    sget-object p1, Lksp;->a:Lxhg;

    .line 59
    .line 60
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 61
    .line 62
    .line 63
    move-result-object p1

    .line 64
    check-cast p1, Lxhd;

    .line 65
    .line 66
    const/16 v0, 0x173

    .line 67
    .line 68
    const-string v1, "SpeechPackManager.java"

    .line 69
    .line 70
    const-string v2, "com/google/android/apps/inputmethod/libs/voiceime/backend/SpeechPackManager"

    .line 71
    .line 72
    const-string v3, "refreshManifest"

    .line 73
    .line 74
    invoke-interface {p1, v2, v3, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 75
    .line 76
    .line 77
    move-result-object p1

    .line 78
    check-cast p1, Lxhd;

    .line 79
    .line 80
    const-string v0, "refreshManifest()"

    .line 81
    .line 82
    invoke-interface {p1, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 83
    .line 84
    .line 85
    iget-object p0, p0, Levm;->a:Ljava/lang/Object;

    .line 86
    .line 87
    check-cast p0, Lksp;

    .line 88
    .line 89
    invoke-virtual {p0}, Lksp;->a()Landroid/util/Pair;

    .line 90
    .line 91
    .line 92
    move-result-object p1

    .line 93
    iget-object v0, p1, Landroid/util/Pair;->second:Ljava/lang/Object;

    .line 94
    .line 95
    check-cast v0, Lycb;

    .line 96
    .line 97
    new-instance v1, Liwe;

    .line 98
    .line 99
    const/4 v2, 0x7

    .line 100
    invoke-direct {v1, p0, p1, v2}, Liwe;-><init>(Lksp;Landroid/util/Pair;I)V

    .line 101
    .line 102
    .line 103
    new-instance p1, Lybp;

    .line 104
    .line 105
    invoke-direct {p1, v0, v1}, Lybp;-><init>(Lycb;Lybn;)V

    .line 106
    .line 107
    .line 108
    iget-object p0, p0, Lksp;->d:Ljava/util/concurrent/Executor;

    .line 109
    .line 110
    invoke-interface {v0, p1, p0}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 111
    .line 112
    .line 113
    return-void

    .line 114
    :pswitch_6
    sget-object p1, Ljek;->a:Lomh;

    .line 115
    .line 116
    iget-object p0, p0, Levm;->a:Ljava/lang/Object;

    .line 117
    .line 118
    check-cast p0, Landroid/content/Context;

    .line 119
    .line 120
    invoke-static {p0}, Lnzo;->a(Landroid/content/Context;)Lnzo;

    .line 121
    .line 122
    .line 123
    move-result-object p0

    .line 124
    const-string p1, "pek_blocklist"

    .line 125
    .line 126
    invoke-virtual {p0, p1}, Lnzo;->i(Ljava/lang/String;)V

    .line 127
    .line 128
    .line 129
    return-void

    .line 130
    :pswitch_7
    iget-object p0, p0, Levm;->a:Ljava/lang/Object;

    .line 131
    .line 132
    check-cast p0, Lgmu;

    .line 133
    .line 134
    invoke-virtual {p0, v1, v1}, Lgmu;->e(ZZ)V

    .line 135
    .line 136
    .line 137
    return-void

    .line 138
    :pswitch_8
    new-instance p1, Lfss;

    .line 139
    .line 140
    iget-object p0, p0, Levm;->a:Ljava/lang/Object;

    .line 141
    .line 142
    const/16 v0, 0xf

    .line 143
    .line 144
    invoke-direct {p1, p0, v0}, Lfss;-><init>(Ljava/lang/Object;I)V

    .line 145
    .line 146
    .line 147
    check-cast p0, Lgfh;

    .line 148
    .line 149
    iget-object p0, p0, Lgfh;->a:Lyce;

    .line 150
    .line 151
    invoke-interface {p0, p1}, Lyce;->execute(Ljava/lang/Runnable;)V

    .line 152
    .line 153
    .line 154
    return-void

    .line 155
    :pswitch_9
    new-instance v0, Lgew;

    .line 156
    .line 157
    invoke-direct {v0, p0, p1}, Lgew;-><init>(Levm;Ljava/util/Set;)V

    .line 158
    .line 159
    .line 160
    iget-object p0, p0, Levm;->a:Ljava/lang/Object;

    .line 161
    .line 162
    check-cast p0, Lgey;

    .line 163
    .line 164
    iget-object p0, p0, Lgey;->p:Lyce;

    .line 165
    .line 166
    invoke-interface {p0, v0}, Lyce;->execute(Ljava/lang/Runnable;)V

    .line 167
    .line 168
    .line 169
    return-void

    .line 170
    :pswitch_a
    iget-object p0, p0, Levm;->a:Ljava/lang/Object;

    .line 171
    .line 172
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;

    .line 173
    .line 174
    invoke-virtual {p0}, Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;->v()V

    .line 175
    .line 176
    .line 177
    return-void

    .line 178
    :pswitch_b
    iget-object p0, p0, Levm;->a:Ljava/lang/Object;

    .line 179
    .line 180
    check-cast p0, Lfxw;

    .line 181
    .line 182
    invoke-virtual {p0}, Lfxw;->c()Lomh;

    .line 183
    .line 184
    .line 185
    move-result-object p1

    .line 186
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 187
    .line 188
    .line 189
    move-result-object p1

    .line 190
    check-cast p1, Ljava/lang/Boolean;

    .line 191
    .line 192
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 193
    .line 194
    .line 195
    move-result p1

    .line 196
    if-eqz p1, :cond_b

    .line 197
    .line 198
    const/4 p1, 0x0

    .line 199
    invoke-virtual {p0, p1}, Lfxw;->k(Ljava/util/Locale;)Lycb;

    .line 200
    .line 201
    .line 202
    return-void

    .line 203
    :pswitch_c
    sget-object v0, Lfxj;->a:Lomh;

    .line 204
    .line 205
    invoke-interface {p1, v0}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 206
    .line 207
    .line 208
    move-result v2

    .line 209
    iget-object p0, p0, Levm;->a:Ljava/lang/Object;

    .line 210
    .line 211
    const/4 v3, 0x1

    .line 212
    if-eqz v2, :cond_1

    .line 213
    .line 214
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 215
    .line 216
    .line 217
    move-result-object v0

    .line 218
    check-cast v0, Ljava/lang/Boolean;

    .line 219
    .line 220
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 221
    .line 222
    .line 223
    move-result v0

    .line 224
    if-eqz v0, :cond_0

    .line 225
    .line 226
    move v1, v3

    .line 227
    goto :goto_0

    .line 228
    :cond_0
    move-object v0, p0

    .line 229
    check-cast v0, Lfxi;

    .line 230
    .line 231
    iget-object v0, v0, Lfxi;->f:Lfxg;

    .line 232
    .line 233
    sget-object v2, Lzav;->e:Lzav;

    .line 234
    .line 235
    invoke-virtual {v0, v2}, Lfxg;->f(Lzav;)V

    .line 236
    .line 237
    .line 238
    :cond_1
    :goto_0
    sget-object v0, Lfxj;->b:Lomh;

    .line 239
    .line 240
    invoke-interface {p1, v0}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 241
    .line 242
    .line 243
    move-result v2

    .line 244
    if-eqz v2, :cond_3

    .line 245
    .line 246
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 247
    .line 248
    .line 249
    move-result-object v0

    .line 250
    check-cast v0, Ljava/lang/Boolean;

    .line 251
    .line 252
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 253
    .line 254
    .line 255
    move-result v0

    .line 256
    if-eqz v0, :cond_2

    .line 257
    .line 258
    move v1, v3

    .line 259
    goto :goto_1

    .line 260
    :cond_2
    move-object v0, p0

    .line 261
    check-cast v0, Lfxi;

    .line 262
    .line 263
    iget-object v0, v0, Lfxi;->f:Lfxg;

    .line 264
    .line 265
    sget-object v2, Lzav;->h:Lzav;

    .line 266
    .line 267
    invoke-virtual {v0, v2}, Lfxg;->f(Lzav;)V

    .line 268
    .line 269
    .line 270
    :cond_3
    :goto_1
    sget-object v0, Lfxj;->d:Lomh;

    .line 271
    .line 272
    invoke-interface {p1, v0}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 273
    .line 274
    .line 275
    move-result v2

    .line 276
    if-eqz v2, :cond_5

    .line 277
    .line 278
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 279
    .line 280
    .line 281
    move-result-object v0

    .line 282
    check-cast v0, Ljava/lang/Boolean;

    .line 283
    .line 284
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 285
    .line 286
    .line 287
    move-result v0

    .line 288
    if-eqz v0, :cond_4

    .line 289
    .line 290
    move v1, v3

    .line 291
    goto :goto_2

    .line 292
    :cond_4
    move-object v0, p0

    .line 293
    check-cast v0, Lfxi;

    .line 294
    .line 295
    iget-object v0, v0, Lfxi;->f:Lfxg;

    .line 296
    .line 297
    sget-object v2, Lzav;->j:Lzav;

    .line 298
    .line 299
    invoke-virtual {v0, v2}, Lfxg;->f(Lzav;)V

    .line 300
    .line 301
    .line 302
    :cond_5
    :goto_2
    sget-object v0, Lojp;->c:Lomh;

    .line 303
    .line 304
    invoke-interface {p1, v0}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 305
    .line 306
    .line 307
    move-result v0

    .line 308
    if-eqz v0, :cond_7

    .line 309
    .line 310
    move-object v0, p0

    .line 311
    check-cast v0, Lfxi;

    .line 312
    .line 313
    iget-object v2, v0, Lfxi;->e:Landroid/content/Context;

    .line 314
    .line 315
    invoke-static {v2}, Lpjh;->J(Landroid/content/Context;)Z

    .line 316
    .line 317
    .line 318
    move-result v2

    .line 319
    if-eqz v2, :cond_6

    .line 320
    .line 321
    move v1, v3

    .line 322
    goto :goto_3

    .line 323
    :cond_6
    invoke-virtual {v0}, Lfxi;->a()V

    .line 324
    .line 325
    .line 326
    :cond_7
    :goto_3
    sget-object v0, Lfxi;->a:Lxaf;

    .line 327
    .line 328
    invoke-static {v0, p1}, Ljava/util/Collections;->disjoint(Ljava/util/Collection;Ljava/util/Collection;)Z

    .line 329
    .line 330
    .line 331
    move-result v0

    .line 332
    if-nez v0, :cond_8

    .line 333
    .line 334
    move-object v0, p0

    .line 335
    check-cast v0, Lfxi;

    .line 336
    .line 337
    iget-object v0, v0, Lfxi;->f:Lfxg;

    .line 338
    .line 339
    sget-object v1, Lzav;->i:Lzav;

    .line 340
    .line 341
    invoke-virtual {v0, v1}, Lfxg;->f(Lzav;)V

    .line 342
    .line 343
    .line 344
    move v1, v3

    .line 345
    :cond_8
    sget-object v0, Lfxi;->b:Lxaf;

    .line 346
    .line 347
    invoke-static {v0, p1}, Ljava/util/Collections;->disjoint(Ljava/util/Collection;Ljava/util/Collection;)Z

    .line 348
    .line 349
    .line 350
    move-result v0

    .line 351
    if-nez v0, :cond_9

    .line 352
    .line 353
    move-object v0, p0

    .line 354
    check-cast v0, Lfxi;

    .line 355
    .line 356
    iget-object v0, v0, Lfxi;->f:Lfxg;

    .line 357
    .line 358
    sget-object v1, Lzav;->k:Lzav;

    .line 359
    .line 360
    invoke-virtual {v0, v1}, Lfxg;->f(Lzav;)V

    .line 361
    .line 362
    .line 363
    goto :goto_4

    .line 364
    :cond_9
    move v3, v1

    .line 365
    :goto_4
    sget-object v0, Lfxj;->l:Lomh;

    .line 366
    .line 367
    invoke-interface {p1, v0}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 368
    .line 369
    .line 370
    move-result p1

    .line 371
    if-nez p1, :cond_a

    .line 372
    .line 373
    if-eqz v3, :cond_b

    .line 374
    .line 375
    :cond_a
    check-cast p0, Lfxi;

    .line 376
    .line 377
    iget-object p0, p0, Lfxi;->f:Lfxg;

    .line 378
    .line 379
    invoke-virtual {p0}, Lfxg;->d()V

    .line 380
    .line 381
    .line 382
    goto :goto_5

    .line 383
    :pswitch_d
    iget-object p0, p0, Levm;->a:Ljava/lang/Object;

    .line 384
    .line 385
    check-cast p0, Levl;

    .line 386
    .line 387
    invoke-virtual {p0}, Levl;->a()V

    .line 388
    .line 389
    .line 390
    goto :goto_5

    .line 391
    :pswitch_e
    iget-object p0, p0, Levm;->a:Ljava/lang/Object;

    .line 392
    .line 393
    check-cast p0, Levq;

    .line 394
    .line 395
    invoke-virtual {p0}, Levq;->a()V

    .line 396
    .line 397
    .line 398
    :cond_b
    :goto_5
    return-void

    .line 399
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_e
        :pswitch_d
        :pswitch_c
        :pswitch_b
        :pswitch_a
        :pswitch_9
        :pswitch_8
        :pswitch_7
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method
