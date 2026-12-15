.class public final synthetic Losm;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lwqz;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/String;

.field public final synthetic b:Ljava/lang/Object;

.field public final synthetic c:Ljava/lang/Object;

.field public final synthetic d:Ljava/lang/Object;

.field public final synthetic e:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Lhnh;Lwyx;Ljava/lang/String;Lrmc;Lwyx;I)V
    .locals 0

    .line 1
    iput p6, p0, Losm;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Losm;->b:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Losm;->e:Ljava/lang/Object;

    .line 9
    .line 10
    iput-object p3, p0, Losm;->a:Ljava/lang/String;

    .line 11
    .line 12
    iput-object p4, p0, Losm;->d:Ljava/lang/Object;

    .line 13
    .line 14
    iput-object p5, p0, Losm;->c:Ljava/lang/Object;

    .line 15
    .line 16
    return-void
.end method

.method public synthetic constructor <init>(Loso;Ljava/lang/String;Ljava/lang/String;Lqib;Lqib;I)V
    .locals 0

    .line 17
    iput p6, p0, Losm;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Losm;->b:Ljava/lang/Object;

    iput-object p2, p0, Losm;->c:Ljava/lang/Object;

    iput-object p3, p0, Losm;->a:Ljava/lang/String;

    iput-object p4, p0, Losm;->d:Ljava/lang/Object;

    iput-object p5, p0, Losm;->e:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Loso;Ljava/lang/String;Lwyx;Ljava/lang/String;Lqib;I)V
    .locals 0

    .line 18
    iput p6, p0, Losm;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Losm;->b:Ljava/lang/Object;

    iput-object p2, p0, Losm;->c:Ljava/lang/Object;

    iput-object p3, p0, Losm;->e:Ljava/lang/Object;

    iput-object p4, p0, Losm;->a:Ljava/lang/String;

    iput-object p5, p0, Losm;->d:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Lotn;Landroid/content/Context;Loux;Ljava/lang/String;Ljava/lang/String;I)V
    .locals 0

    .line 19
    iput p6, p0, Losm;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Losm;->d:Ljava/lang/Object;

    iput-object p2, p0, Losm;->b:Ljava/lang/Object;

    iput-object p3, p0, Losm;->e:Ljava/lang/Object;

    iput-object p4, p0, Losm;->c:Ljava/lang/Object;

    iput-object p5, p0, Losm;->a:Ljava/lang/String;

    return-void
.end method


# virtual methods
.method public final apply(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 14

    .line 1
    iget v0, p0, Losm;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x2

    .line 4
    const/4 v2, 0x1

    .line 5
    const/4 v3, 0x0

    .line 6
    if-eqz v0, :cond_8

    .line 7
    .line 8
    if-eq v0, v2, :cond_6

    .line 9
    .line 10
    if-eq v0, v1, :cond_4

    .line 11
    .line 12
    const/4 v1, 0x3

    .line 13
    if-eq v0, v1, :cond_2

    .line 14
    .line 15
    iget-object v0, p0, Losm;->d:Ljava/lang/Object;

    .line 16
    .line 17
    iget-object v1, p0, Losm;->b:Ljava/lang/Object;

    .line 18
    .line 19
    iget-object v3, p0, Losm;->e:Ljava/lang/Object;

    .line 20
    .line 21
    check-cast p1, Lj$/util/Optional;

    .line 22
    .line 23
    new-instance v4, Lotk;

    .line 24
    .line 25
    move-object v10, v3

    .line 26
    check-cast v10, Loux;

    .line 27
    .line 28
    move-object v9, v1

    .line 29
    check-cast v9, Landroid/content/Context;

    .line 30
    .line 31
    move-object v6, v0

    .line 32
    check-cast v6, Lotn;

    .line 33
    .line 34
    invoke-direct {v4, v6, v9, v10}, Lotk;-><init>(Lotn;Landroid/content/Context;Loux;)V

    .line 35
    .line 36
    .line 37
    invoke-virtual {p1}, Lj$/util/Optional;->isPresent()Z

    .line 38
    .line 39
    .line 40
    move-result v0

    .line 41
    const-string v1, "PromptTemplateManager.java"

    .line 42
    .line 43
    const-string v3, "populateOpenPromptTemplate"

    .line 44
    .line 45
    const-string v11, "com/google/android/libraries/inputmethod/genai/PromptTemplateManager"

    .line 46
    .line 47
    if-ne v2, v0, :cond_0

    .line 48
    .line 49
    invoke-virtual {p1}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 50
    .line 51
    .line 52
    move-result-object p1

    .line 53
    iget-object v0, v4, Lotk;->b:Landroid/content/Context;

    .line 54
    .line 55
    iget-object v4, v4, Lotk;->c:Loux;

    .line 56
    .line 57
    check-cast p1, Ljava/lang/String;

    .line 58
    .line 59
    sget-object v5, Lotn;->a:Lxhg;

    .line 60
    .line 61
    invoke-virtual {v5}, Lxgw;->b()Lxhu;

    .line 62
    .line 63
    .line 64
    move-result-object v5

    .line 65
    check-cast v5, Lxhd;

    .line 66
    .line 67
    const/16 v7, 0x154

    .line 68
    .line 69
    invoke-interface {v5, v11, v3, v7, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 70
    .line 71
    .line 72
    move-result-object v5

    .line 73
    check-cast v5, Lxhd;

    .line 74
    .line 75
    const-string v7, "Using downloaded open prompt template"

    .line 76
    .line 77
    invoke-interface {v5, v7}, Lxhd;->t(Ljava/lang/String;)V

    .line 78
    .line 79
    .line 80
    invoke-static {v0, v4, p1}, Lcom/google/android/libraries/inputmethod/genai/conversational/ModularPromptTemplates;->a(Landroid/content/Context;Loux;Ljava/lang/String;)Ljava/lang/String;

    .line 81
    .line 82
    .line 83
    move-result-object p1

    .line 84
    invoke-static {p1}, Lj$/util/Optional;->ofNullable(Ljava/lang/Object;)Lj$/util/Optional;

    .line 85
    .line 86
    .line 87
    move-result-object p1

    .line 88
    :cond_0
    iget-object v8, p0, Losm;->a:Ljava/lang/String;

    .line 89
    .line 90
    iget-object p0, p0, Losm;->c:Ljava/lang/Object;

    .line 91
    .line 92
    new-instance v5, Lotl;

    .line 93
    .line 94
    move-object v7, p0

    .line 95
    check-cast v7, Ljava/lang/String;

    .line 96
    .line 97
    invoke-direct/range {v5 .. v10}, Lotl;-><init>(Lotn;Ljava/lang/String;Ljava/lang/String;Landroid/content/Context;Loux;)V

    .line 98
    .line 99
    .line 100
    invoke-virtual {p1}, Lj$/util/Optional;->isPresent()Z

    .line 101
    .line 102
    .line 103
    move-result p0

    .line 104
    if-eq v2, p0, :cond_1

    .line 105
    .line 106
    iget-object p0, v5, Lotl;->b:Ljava/lang/String;

    .line 107
    .line 108
    iget-object p1, v5, Lotl;->c:Ljava/lang/String;

    .line 109
    .line 110
    iget-object v0, v5, Lotl;->d:Landroid/content/Context;

    .line 111
    .line 112
    iget-object v2, v5, Lotl;->e:Loux;

    .line 113
    .line 114
    sget-object v4, Lotn;->a:Lxhg;

    .line 115
    .line 116
    invoke-virtual {v4}, Lxgw;->b()Lxhu;

    .line 117
    .line 118
    .line 119
    move-result-object v4

    .line 120
    check-cast v4, Lxhd;

    .line 121
    .line 122
    const/16 v5, 0x15a

    .line 123
    .line 124
    invoke-interface {v4, v11, v3, v5, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 125
    .line 126
    .line 127
    move-result-object v1

    .line 128
    check-cast v1, Lxhd;

    .line 129
    .line 130
    const-string v3, "Downloaded open prompt template %s is not found, falling back to built-in template: %s"

    .line 131
    .line 132
    invoke-interface {v1, v3, p0, p1}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 133
    .line 134
    .line 135
    invoke-static {v0, p1, v2}, Lcom/google/android/libraries/inputmethod/genai/conversational/ModularPromptTemplates;->b(Landroid/content/Context;Ljava/lang/String;Loux;)Ljava/lang/String;

    .line 136
    .line 137
    .line 138
    move-result-object p0

    .line 139
    goto :goto_0

    .line 140
    :cond_1
    invoke-virtual {p1}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 141
    .line 142
    .line 143
    move-result-object p0

    .line 144
    :goto_0
    check-cast p0, Ljava/lang/String;

    .line 145
    .line 146
    return-object p0

    .line 147
    :cond_2
    check-cast p1, Lyxo;

    .line 148
    .line 149
    iget-object v0, p0, Losm;->a:Ljava/lang/String;

    .line 150
    .line 151
    iget-object v1, p0, Losm;->e:Ljava/lang/Object;

    .line 152
    .line 153
    iget-object v4, p0, Losm;->c:Ljava/lang/Object;

    .line 154
    .line 155
    iget-object v5, p0, Losm;->b:Ljava/lang/Object;

    .line 156
    .line 157
    check-cast v5, Loso;

    .line 158
    .line 159
    check-cast v4, Ljava/lang/String;

    .line 160
    .line 161
    check-cast v1, Lwyx;

    .line 162
    .line 163
    invoke-virtual {v5, p1, v4, v1, v0}, Loso;->k(Lyxo;Ljava/lang/String;Lwyx;Ljava/lang/String;)Lwyx;

    .line 164
    .line 165
    .line 166
    move-result-object p1

    .line 167
    iget-object p0, p0, Losm;->d:Ljava/lang/Object;

    .line 168
    .line 169
    invoke-interface {p0}, Lqib;->b()V

    .line 170
    .line 171
    .line 172
    invoke-virtual {p1, v3}, Lwyx;->get(I)Ljava/lang/Object;

    .line 173
    .line 174
    .line 175
    move-result-object v0

    .line 176
    check-cast v0, Lovv;

    .line 177
    .line 178
    iget-object v0, v0, Lovv;->h:Lovw;

    .line 179
    .line 180
    sget-object v4, Lovw;->a:Lovw;

    .line 181
    .line 182
    if-ne v0, v4, :cond_3

    .line 183
    .line 184
    invoke-virtual {v1, v3}, Lwyx;->get(I)Ljava/lang/Object;

    .line 185
    .line 186
    .line 187
    move-result-object v0

    .line 188
    check-cast v0, Lovu;

    .line 189
    .line 190
    invoke-static {v0}, Loso;->h(Lovu;)Lota;

    .line 191
    .line 192
    .line 193
    move-result-object v0

    .line 194
    invoke-interface {p0, v0}, Lqib;->c(Lqif;)V

    .line 195
    .line 196
    .line 197
    :cond_3
    iget-object p0, v5, Loso;->b:Lqhw;

    .line 198
    .line 199
    sget-object v0, Loss;->a:Loss;

    .line 200
    .line 201
    invoke-virtual {p1, v3}, Lwyx;->get(I)Ljava/lang/Object;

    .line 202
    .line 203
    .line 204
    move-result-object v1

    .line 205
    check-cast v1, Lovv;

    .line 206
    .line 207
    iget-object v1, v1, Lovv;->h:Lovw;

    .line 208
    .line 209
    new-array v2, v2, [Ljava/lang/Object;

    .line 210
    .line 211
    aput-object v1, v2, v3

    .line 212
    .line 213
    invoke-interface {p0, v0, v2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 214
    .line 215
    .line 216
    sget-object p0, Loso;->a:Locc;

    .line 217
    .line 218
    invoke-virtual {p1, v3}, Lwyx;->get(I)Ljava/lang/Object;

    .line 219
    .line 220
    .line 221
    move-result-object v0

    .line 222
    check-cast v0, Lovv;

    .line 223
    .line 224
    iget-object v0, v0, Lovv;->h:Lovw;

    .line 225
    .line 226
    const-string v1, "generateResponse response: errorCode: %s."

    .line 227
    .line 228
    invoke-virtual {p0, v1, v0}, Locc;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 229
    .line 230
    .line 231
    goto/16 :goto_3

    .line 232
    .line 233
    :cond_4
    check-cast p1, Lyxo;

    .line 234
    .line 235
    iget-object v0, p0, Losm;->a:Ljava/lang/String;

    .line 236
    .line 237
    iget-object v1, p0, Losm;->e:Ljava/lang/Object;

    .line 238
    .line 239
    iget-object v4, p0, Losm;->c:Ljava/lang/Object;

    .line 240
    .line 241
    iget-object v5, p0, Losm;->b:Ljava/lang/Object;

    .line 242
    .line 243
    check-cast v5, Loso;

    .line 244
    .line 245
    check-cast v4, Ljava/lang/String;

    .line 246
    .line 247
    check-cast v1, Lwyx;

    .line 248
    .line 249
    invoke-virtual {v5, p1, v4, v1, v0}, Loso;->k(Lyxo;Ljava/lang/String;Lwyx;Ljava/lang/String;)Lwyx;

    .line 250
    .line 251
    .line 252
    move-result-object p1

    .line 253
    iget-object p0, p0, Losm;->d:Ljava/lang/Object;

    .line 254
    .line 255
    invoke-interface {p0}, Lqib;->b()V

    .line 256
    .line 257
    .line 258
    invoke-virtual {p1, v3}, Lwyx;->get(I)Ljava/lang/Object;

    .line 259
    .line 260
    .line 261
    move-result-object v0

    .line 262
    check-cast v0, Lovv;

    .line 263
    .line 264
    iget-object v0, v0, Lovv;->h:Lovw;

    .line 265
    .line 266
    sget-object v4, Lovw;->a:Lovw;

    .line 267
    .line 268
    if-ne v0, v4, :cond_5

    .line 269
    .line 270
    invoke-virtual {v1, v3}, Lwyx;->get(I)Ljava/lang/Object;

    .line 271
    .line 272
    .line 273
    move-result-object v0

    .line 274
    check-cast v0, Lovu;

    .line 275
    .line 276
    invoke-static {v0}, Loso;->h(Lovu;)Lota;

    .line 277
    .line 278
    .line 279
    move-result-object v0

    .line 280
    invoke-interface {p0, v0}, Lqib;->c(Lqif;)V

    .line 281
    .line 282
    .line 283
    :cond_5
    iget-object p0, v5, Loso;->b:Lqhw;

    .line 284
    .line 285
    sget-object v0, Loss;->a:Loss;

    .line 286
    .line 287
    invoke-virtual {p1, v3}, Lwyx;->get(I)Ljava/lang/Object;

    .line 288
    .line 289
    .line 290
    move-result-object v1

    .line 291
    check-cast v1, Lovv;

    .line 292
    .line 293
    iget-object v1, v1, Lovv;->h:Lovw;

    .line 294
    .line 295
    new-array v2, v2, [Ljava/lang/Object;

    .line 296
    .line 297
    aput-object v1, v2, v3

    .line 298
    .line 299
    invoke-interface {p0, v0, v2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 300
    .line 301
    .line 302
    sget-object p0, Loso;->a:Locc;

    .line 303
    .line 304
    invoke-virtual {p1, v3}, Lwyx;->get(I)Ljava/lang/Object;

    .line 305
    .line 306
    .line 307
    move-result-object v0

    .line 308
    check-cast v0, Lovv;

    .line 309
    .line 310
    iget-object v0, v0, Lovv;->h:Lovw;

    .line 311
    .line 312
    const-string v1, "generateResponseForTextStylization response: errorCode: %s."

    .line 313
    .line 314
    invoke-virtual {p0, v1, v0}, Locc;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 315
    .line 316
    .line 317
    goto/16 :goto_3

    .line 318
    .line 319
    :cond_6
    iget-object v0, p0, Losm;->e:Ljava/lang/Object;

    .line 320
    .line 321
    move-object v1, v0

    .line 322
    check-cast v1, Lxed;

    .line 323
    .line 324
    iget v1, v1, Lxed;->d:I

    .line 325
    .line 326
    move-object v9, p1

    .line 327
    check-cast v9, Lwyx;

    .line 328
    .line 329
    if-ne v1, v2, :cond_7

    .line 330
    .line 331
    iget-object p1, p0, Losm;->c:Ljava/lang/Object;

    .line 332
    .line 333
    iget-object v1, p0, Losm;->d:Ljava/lang/Object;

    .line 334
    .line 335
    iget-object v5, p0, Losm;->a:Ljava/lang/String;

    .line 336
    .line 337
    iget-object p0, p0, Losm;->b:Ljava/lang/Object;

    .line 338
    .line 339
    check-cast v0, Lwyx;

    .line 340
    .line 341
    invoke-virtual {v0, v3}, Lwyx;->get(I)Ljava/lang/Object;

    .line 342
    .line 343
    .line 344
    move-result-object v0

    .line 345
    move-object v6, v0

    .line 346
    check-cast v6, Lovu;

    .line 347
    .line 348
    check-cast p0, Lhnh;

    .line 349
    .line 350
    iget-object v4, p0, Lhnh;->f:Livf;

    .line 351
    .line 352
    move-object v7, v1

    .line 353
    check-cast v7, Lrmc;

    .line 354
    .line 355
    move-object v8, p1

    .line 356
    check-cast v8, Lwyx;

    .line 357
    .line 358
    invoke-virtual/range {v4 .. v9}, Livf;->e(Ljava/lang/String;Lovu;Lrmc;Lwyx;Lwyx;)V

    .line 359
    .line 360
    .line 361
    :cond_7
    move-object p0, v9

    .line 362
    return-object p0

    .line 363
    :cond_8
    check-cast p1, Lyxi;

    .line 364
    .line 365
    iget v0, p1, Lyxi;->b:I

    .line 366
    .line 367
    const/4 v4, 0x4

    .line 368
    and-int/2addr v0, v4

    .line 369
    iget-object v5, p0, Losm;->b:Ljava/lang/Object;

    .line 370
    .line 371
    if-eqz v0, :cond_c

    .line 372
    .line 373
    sget-object v0, Lovu;->a:Lovu;

    .line 374
    .line 375
    iget p1, p1, Lyxi;->e:I

    .line 376
    .line 377
    invoke-static {p1}, La;->at(I)I

    .line 378
    .line 379
    .line 380
    move-result p1

    .line 381
    if-nez p1, :cond_9

    .line 382
    .line 383
    move p1, v2

    .line 384
    :cond_9
    add-int/lit8 p1, p1, -0x1

    .line 385
    .line 386
    if-eq p1, v2, :cond_b

    .line 387
    .line 388
    if-eq p1, v1, :cond_a

    .line 389
    .line 390
    sget-object p1, Lovw;->l:Lovw;

    .line 391
    .line 392
    invoke-static {p1}, Lotb;->a(Lovw;)Lwyx;

    .line 393
    .line 394
    .line 395
    move-result-object p1

    .line 396
    goto/16 :goto_2

    .line 397
    .line 398
    :cond_a
    sget-object p1, Lovw;->h:Lovw;

    .line 399
    .line 400
    invoke-static {p1}, Lotb;->a(Lovw;)Lwyx;

    .line 401
    .line 402
    .line 403
    move-result-object p1

    .line 404
    goto/16 :goto_2

    .line 405
    .line 406
    :cond_b
    sget-object p1, Lovw;->m:Lovw;

    .line 407
    .line 408
    invoke-static {p1}, Lotb;->a(Lovw;)Lwyx;

    .line 409
    .line 410
    .line 411
    move-result-object p1

    .line 412
    goto/16 :goto_2

    .line 413
    .line 414
    :cond_c
    iget-object v0, p1, Lyxi;->d:Ljava/lang/String;

    .line 415
    .line 416
    new-instance v1, Lwys;

    .line 417
    .line 418
    invoke-direct {v1, v4}, Lwym;-><init>(I)V

    .line 419
    .line 420
    .line 421
    move v4, v3

    .line 422
    :goto_1
    iget-object v6, p0, Losm;->c:Ljava/lang/Object;

    .line 423
    .line 424
    iget-object v7, p1, Lyxi;->c:Laaxu;

    .line 425
    .line 426
    invoke-interface {v7}, Laaxu;->size()I

    .line 427
    .line 428
    .line 429
    move-result v7

    .line 430
    if-ge v4, v7, :cond_10

    .line 431
    .line 432
    iget-object v7, p1, Lyxi;->c:Laaxu;

    .line 433
    .line 434
    invoke-interface {v7, v4}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 435
    .line 436
    .line 437
    move-result-object v7

    .line 438
    check-cast v7, Lyxh;

    .line 439
    .line 440
    iget v8, p1, Lyxi;->e:I

    .line 441
    .line 442
    invoke-static {v8}, La;->at(I)I

    .line 443
    .line 444
    .line 445
    move-result v8

    .line 446
    if-nez v8, :cond_d

    .line 447
    .line 448
    move v8, v2

    .line 449
    :cond_d
    iget-object v9, p0, Losm;->a:Ljava/lang/String;

    .line 450
    .line 451
    iget-object v10, v7, Lyxh;->b:Ljava/lang/String;

    .line 452
    .line 453
    invoke-static {v10}, Lotb;->c(Ljava/lang/String;)Ljava/lang/String;

    .line 454
    .line 455
    .line 456
    move-result-object v10

    .line 457
    invoke-static {}, Lovv;->a()Lovt;

    .line 458
    .line 459
    .line 460
    move-result-object v11

    .line 461
    iget-object v12, v7, Lyxh;->b:Ljava/lang/String;

    .line 462
    .line 463
    invoke-virtual {v11, v12}, Lovt;->i(Ljava/lang/String;)V

    .line 464
    .line 465
    .line 466
    iget v12, v7, Lyxh;->d:I

    .line 467
    .line 468
    invoke-virtual {v11, v12}, Lovt;->d(I)V

    .line 469
    .line 470
    .line 471
    iget-wide v12, v7, Lyxh;->c:D

    .line 472
    .line 473
    invoke-virtual {v11, v12, v13}, Lovt;->g(D)V

    .line 474
    .line 475
    .line 476
    invoke-virtual {v11, v0}, Lovt;->h(Ljava/lang/String;)V

    .line 477
    .line 478
    .line 479
    sget-object v7, Lovr;->b:Lovr;

    .line 480
    .line 481
    invoke-virtual {v11, v7}, Lovt;->b(Lovr;)V

    .line 482
    .line 483
    .line 484
    sget-object v7, Lovu;->e:Lovu;

    .line 485
    .line 486
    invoke-static {v7}, Lj$/util/Optional;->of(Ljava/lang/Object;)Lj$/util/Optional;

    .line 487
    .line 488
    .line 489
    move-result-object v7

    .line 490
    invoke-virtual {v11, v7}, Lovt;->k(Lj$/util/Optional;)V

    .line 491
    .line 492
    .line 493
    check-cast v6, Ljava/lang/String;

    .line 494
    .line 495
    invoke-static {v6, v10, v8}, Lotb;->d(Ljava/lang/String;Ljava/lang/String;I)Lovw;

    .line 496
    .line 497
    .line 498
    move-result-object v6

    .line 499
    invoke-virtual {v11, v6}, Lovt;->c(Lovw;)V

    .line 500
    .line 501
    .line 502
    invoke-virtual {v11, v9}, Lovt;->f(Ljava/lang/String;)V

    .line 503
    .line 504
    .line 505
    invoke-virtual {v11}, Lovt;->a()Lovv;

    .line 506
    .line 507
    .line 508
    move-result-object v6

    .line 509
    iget-object v7, v6, Lovv;->h:Lovw;

    .line 510
    .line 511
    sget-object v8, Lovw;->c:Lovw;

    .line 512
    .line 513
    if-ne v7, v8, :cond_e

    .line 514
    .line 515
    if-nez v4, :cond_f

    .line 516
    .line 517
    move v4, v3

    .line 518
    :cond_e
    invoke-virtual {v1, v6}, Lwys;->h(Ljava/lang/Object;)V

    .line 519
    .line 520
    .line 521
    :cond_f
    add-int/2addr v4, v2

    .line 522
    goto :goto_1

    .line 523
    :cond_10
    invoke-virtual {v1}, Lwys;->g()Lwyx;

    .line 524
    .line 525
    .line 526
    move-result-object p1

    .line 527
    sget-object v0, Lovu;->e:Lovu;

    .line 528
    .line 529
    invoke-static {v0}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 530
    .line 531
    .line 532
    move-result-object v0

    .line 533
    check-cast v6, Ljava/lang/String;

    .line 534
    .line 535
    move-object v1, v5

    .line 536
    check-cast v1, Loso;

    .line 537
    .line 538
    invoke-virtual {v1, v6, p1, v0}, Loso;->l(Ljava/lang/String;Lwyx;Lwyx;)V

    .line 539
    .line 540
    .line 541
    invoke-virtual {p1}, Lwyx;->isEmpty()Z

    .line 542
    .line 543
    .line 544
    move-result v0

    .line 545
    if-eqz v0, :cond_11

    .line 546
    .line 547
    sget-object p1, Lovw;->b:Lovw;

    .line 548
    .line 549
    invoke-static {p1}, Lotb;->a(Lovw;)Lwyx;

    .line 550
    .line 551
    .line 552
    move-result-object p1

    .line 553
    :cond_11
    :goto_2
    iget-object v0, p0, Losm;->d:Ljava/lang/Object;

    .line 554
    .line 555
    invoke-interface {v0}, Lqib;->b()V

    .line 556
    .line 557
    .line 558
    invoke-virtual {p1, v3}, Lwyx;->get(I)Ljava/lang/Object;

    .line 559
    .line 560
    .line 561
    move-result-object v0

    .line 562
    check-cast v0, Lovv;

    .line 563
    .line 564
    iget-object v0, v0, Lovv;->h:Lovw;

    .line 565
    .line 566
    sget-object v1, Lovw;->a:Lovw;

    .line 567
    .line 568
    if-ne v0, v1, :cond_12

    .line 569
    .line 570
    iget-object p0, p0, Losm;->e:Ljava/lang/Object;

    .line 571
    .line 572
    invoke-interface {p0}, Lqib;->b()V

    .line 573
    .line 574
    .line 575
    :cond_12
    check-cast v5, Loso;

    .line 576
    .line 577
    iget-object p0, v5, Loso;->b:Lqhw;

    .line 578
    .line 579
    sget-object v1, Loss;->a:Loss;

    .line 580
    .line 581
    new-array v2, v2, [Ljava/lang/Object;

    .line 582
    .line 583
    aput-object v0, v2, v3

    .line 584
    .line 585
    invoke-interface {p0, v1, v2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 586
    .line 587
    .line 588
    sget-object p0, Loso;->a:Locc;

    .line 589
    .line 590
    const-string v1, "generateResponseForProofread response: errorCode: %s."

    .line 591
    .line 592
    invoke-virtual {p0, v1, v0}, Locc;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 593
    .line 594
    .line 595
    :goto_3
    move-object p0, p1

    .line 596
    return-object p0
.end method
