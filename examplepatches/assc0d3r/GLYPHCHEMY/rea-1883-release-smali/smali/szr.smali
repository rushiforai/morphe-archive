.class public final Lszr;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Labub;


# instance fields
.field private final synthetic $cid:I

.field private final a:Labug;

.field private final b:Labug;

.field private final c:Labug;

.field private final d:Labug;


# direct methods
.method public constructor <init>(Labug;Labug;Labug;Labug;I)V
    .locals 0

    .line 1
    iput p5, p0, Lszr;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lszr;->a:Labug;

    .line 7
    .line 8
    iput-object p2, p0, Lszr;->b:Labug;

    .line 9
    .line 10
    iput-object p3, p0, Lszr;->c:Labug;

    .line 11
    .line 12
    iput-object p4, p0, Lszr;->d:Labug;

    .line 13
    .line 14
    return-void
.end method

.method public constructor <init>(Labug;Labug;Labug;Labug;I[B)V
    .locals 0

    .line 15
    iput p5, p0, Lszr;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lszr;->d:Labug;

    iput-object p2, p0, Lszr;->c:Labug;

    iput-object p3, p0, Lszr;->b:Labug;

    iput-object p4, p0, Lszr;->a:Labug;

    return-void
.end method

.method public constructor <init>(Labug;Labug;Labug;Labug;I[C)V
    .locals 0

    .line 16
    iput p5, p0, Lszr;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lszr;->b:Labug;

    iput-object p2, p0, Lszr;->a:Labug;

    iput-object p3, p0, Lszr;->c:Labug;

    iput-object p4, p0, Lszr;->d:Labug;

    return-void
.end method

.method public constructor <init>(Labug;Labug;Labug;Labug;I[F)V
    .locals 0

    .line 17
    iput p5, p0, Lszr;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lszr;->b:Labug;

    iput-object p2, p0, Lszr;->c:Labug;

    iput-object p3, p0, Lszr;->a:Labug;

    iput-object p4, p0, Lszr;->d:Labug;

    return-void
.end method

.method public constructor <init>(Labug;Labug;Labug;Labug;I[I)V
    .locals 0

    .line 18
    iput p5, p0, Lszr;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lszr;->d:Labug;

    iput-object p2, p0, Lszr;->a:Labug;

    iput-object p3, p0, Lszr;->c:Labug;

    iput-object p4, p0, Lszr;->b:Labug;

    return-void
.end method

.method public constructor <init>(Labug;Labug;Labug;Labug;I[S)V
    .locals 0

    .line 19
    iput p5, p0, Lszr;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lszr;->d:Labug;

    iput-object p2, p0, Lszr;->c:Labug;

    iput-object p3, p0, Lszr;->a:Labug;

    iput-object p4, p0, Lszr;->b:Labug;

    return-void
.end method

.method public constructor <init>(Labug;Labug;Labug;Labug;I[Z)V
    .locals 0

    .line 20
    iput p5, p0, Lszr;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lszr;->a:Labug;

    iput-object p2, p0, Lszr;->c:Labug;

    iput-object p3, p0, Lszr;->b:Labug;

    iput-object p4, p0, Lszr;->d:Labug;

    return-void
.end method

.method public constructor <init>(Labug;Labug;Labug;Labug;I[[Z)V
    .locals 0

    .line 21
    iput p5, p0, Lszr;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lszr;->c:Labug;

    iput-object p2, p0, Lszr;->d:Labug;

    iput-object p3, p0, Lszr;->b:Labug;

    iput-object p4, p0, Lszr;->a:Labug;

    return-void
.end method


# virtual methods
.method public final synthetic get()Ljava/lang/Object;
    .locals 6

    .line 1
    iget v0, p0, Lszr;->$cid:I

    .line 2
    .line 3
    const-string v1, "Cannot return null from a non-@Nullable @Provides method"

    .line 4
    .line 5
    packed-switch v0, :pswitch_data_0

    .line 6
    .line 7
    .line 8
    iget-object v0, p0, Lszr;->a:Labug;

    .line 9
    .line 10
    iget-object v1, p0, Lszr;->b:Labug;

    .line 11
    .line 12
    check-cast v1, Lqni;

    .line 13
    .line 14
    invoke-virtual {v1}, Lqni;->a()Lyut;

    .line 15
    .line 16
    .line 17
    move-result-object v1

    .line 18
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    check-cast v0, Lywi;

    .line 23
    .line 24
    iget-object v2, p0, Lszr;->d:Labug;

    .line 25
    .line 26
    check-cast v2, Labuc;

    .line 27
    .line 28
    iget-object v2, v2, Labuc;->a:Ljava/lang/Object;

    .line 29
    .line 30
    iget-object p0, p0, Lszr;->c:Labug;

    .line 31
    .line 32
    check-cast p0, Lyvm;

    .line 33
    .line 34
    invoke-virtual {p0}, Lyvm;->a()Lyvk;

    .line 35
    .line 36
    .line 37
    move-result-object p0

    .line 38
    check-cast v2, Ljava/util/Set;

    .line 39
    .line 40
    new-instance v3, Laalh;

    .line 41
    .line 42
    invoke-static {v2}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 43
    .line 44
    .line 45
    move-result-object v2

    .line 46
    invoke-direct {v3, v1, v0, p0, v2}, Laalh;-><init>(Lyut;Lywi;Lyvk;Ljava/util/List;)V

    .line 47
    .line 48
    .line 49
    return-object v3

    .line 50
    :pswitch_0
    iget-object v0, p0, Lszr;->c:Labug;

    .line 51
    .line 52
    check-cast v0, Labuc;

    .line 53
    .line 54
    iget-object v0, v0, Labuc;->a:Ljava/lang/Object;

    .line 55
    .line 56
    check-cast v0, Lwrk;

    .line 57
    .line 58
    iget-object v1, p0, Lszr;->d:Labug;

    .line 59
    .line 60
    invoke-interface {v1}, Labug;->get()Ljava/lang/Object;

    .line 61
    .line 62
    .line 63
    move-result-object v1

    .line 64
    check-cast v1, Ljava/util/Random;

    .line 65
    .line 66
    iget-object v2, p0, Lszr;->b:Labug;

    .line 67
    .line 68
    invoke-interface {v2}, Labug;->get()Ljava/lang/Object;

    .line 69
    .line 70
    .line 71
    move-result-object v2

    .line 72
    check-cast v2, Lvba;

    .line 73
    .line 74
    iget-object p0, p0, Lszr;->a:Labug;

    .line 75
    .line 76
    invoke-interface {p0}, Labug;->get()Ljava/lang/Object;

    .line 77
    .line 78
    .line 79
    move-result-object p0

    .line 80
    check-cast p0, Lxzd;

    .line 81
    .line 82
    new-instance v3, Lvbt;

    .line 83
    .line 84
    invoke-virtual {v0, v1}, Lwrk;->d(Ljava/lang/Object;)Ljava/lang/Object;

    .line 85
    .line 86
    .line 87
    move-result-object v0

    .line 88
    check-cast v0, Ljava/util/Random;

    .line 89
    .line 90
    invoke-direct {v3, v0, v2, p0}, Lvbt;-><init>(Ljava/util/Random;Lvba;Lxzd;)V

    .line 91
    .line 92
    .line 93
    return-object v3

    .line 94
    :pswitch_1
    iget-object v0, p0, Lszr;->a:Labug;

    .line 95
    .line 96
    check-cast v0, Leud;

    .line 97
    .line 98
    invoke-virtual {v0}, Leud;->a()Lwrk;

    .line 99
    .line 100
    .line 101
    iget-object v0, p0, Lszr;->c:Labug;

    .line 102
    .line 103
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 104
    .line 105
    .line 106
    move-result-object v0

    .line 107
    check-cast v0, Lycf;

    .line 108
    .line 109
    iget-object v0, p0, Lszr;->b:Labug;

    .line 110
    .line 111
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 112
    .line 113
    .line 114
    move-result-object v0

    .line 115
    check-cast v0, Lmph;

    .line 116
    .line 117
    new-instance v3, Luyb;

    .line 118
    .line 119
    iget-object p0, p0, Lszr;->d:Labug;

    .line 120
    .line 121
    invoke-direct {v3, p0}, Luyb;-><init>(Lactd;)V

    .line 122
    .line 123
    .line 124
    return-object v3

    .line 125
    :pswitch_2
    iget-object v0, p0, Lszr;->d:Labug;

    .line 126
    .line 127
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 128
    .line 129
    .line 130
    move-result-object v0

    .line 131
    check-cast v0, Lucg;

    .line 132
    .line 133
    iget-object v1, p0, Lszr;->c:Labug;

    .line 134
    .line 135
    invoke-interface {v1}, Labug;->get()Ljava/lang/Object;

    .line 136
    .line 137
    .line 138
    move-result-object v1

    .line 139
    check-cast v1, Luvd;

    .line 140
    .line 141
    iget-object v2, p0, Lszr;->b:Labug;

    .line 142
    .line 143
    iget-object p0, p0, Lszr;->a:Labug;

    .line 144
    .line 145
    new-instance v3, Luur;

    .line 146
    .line 147
    invoke-direct {v3, v0, v1, p0, v2}, Luur;-><init>(Lucg;Luvd;Lactd;Lactd;)V

    .line 148
    .line 149
    .line 150
    return-object v3

    .line 151
    :pswitch_3
    iget-object v0, p0, Lszr;->b:Labug;

    .line 152
    .line 153
    check-cast v0, Luch;

    .line 154
    .line 155
    invoke-virtual {v0}, Luch;->a()Landroid/content/Context;

    .line 156
    .line 157
    .line 158
    iget-object v0, p0, Lszr;->d:Labug;

    .line 159
    .line 160
    iget-object v1, p0, Lszr;->c:Labug;

    .line 161
    .line 162
    new-instance v3, Lutq;

    .line 163
    .line 164
    iget-object p0, p0, Lszr;->a:Labug;

    .line 165
    .line 166
    invoke-direct {v3, p0, v1, v0}, Lutq;-><init>(Lactd;Lactd;Lactd;)V

    .line 167
    .line 168
    .line 169
    return-object v3

    .line 170
    :pswitch_4
    iget-object v0, p0, Lszr;->d:Labug;

    .line 171
    .line 172
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 173
    .line 174
    .line 175
    move-result-object v0

    .line 176
    check-cast v0, Ljava/util/concurrent/Executor;

    .line 177
    .line 178
    iget-object v1, p0, Lszr;->b:Labug;

    .line 179
    .line 180
    iget-object v2, p0, Lszr;->c:Labug;

    .line 181
    .line 182
    iget-object p0, p0, Lszr;->a:Labug;

    .line 183
    .line 184
    check-cast p0, Labui;

    .line 185
    .line 186
    invoke-virtual {p0}, Labui;->a()Ljava/util/Set;

    .line 187
    .line 188
    .line 189
    move-result-object p0

    .line 190
    check-cast v2, Luth;

    .line 191
    .line 192
    invoke-virtual {v2}, Luth;->a()Lvbf;

    .line 193
    .line 194
    .line 195
    move-result-object v2

    .line 196
    invoke-interface {v1}, Labug;->get()Ljava/lang/Object;

    .line 197
    .line 198
    .line 199
    move-result-object v1

    .line 200
    check-cast v1, Lmph;

    .line 201
    .line 202
    new-instance v3, Lutk;

    .line 203
    .line 204
    invoke-direct {v3, v0, p0, v2, v1}, Lutk;-><init>(Ljava/util/concurrent/Executor;Ljava/util/Set;Lvbf;Lmph;)V

    .line 205
    .line 206
    .line 207
    return-object v3

    .line 208
    :pswitch_5
    iget-object v0, p0, Lszr;->a:Labug;

    .line 209
    .line 210
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 211
    .line 212
    .line 213
    move-result-object v0

    .line 214
    check-cast v0, Lusq;

    .line 215
    .line 216
    iget-object v2, p0, Lszr;->d:Labug;

    .line 217
    .line 218
    check-cast v2, Labuc;

    .line 219
    .line 220
    iget-object v2, v2, Labuc;->a:Ljava/lang/Object;

    .line 221
    .line 222
    check-cast v2, Lwrk;

    .line 223
    .line 224
    iget-boolean v0, v0, Lusq;->c:Z

    .line 225
    .line 226
    if-eqz v0, :cond_0

    .line 227
    .line 228
    invoke-virtual {v2}, Lwrk;->f()Z

    .line 229
    .line 230
    .line 231
    move-result v0

    .line 232
    if-nez v0, :cond_0

    .line 233
    .line 234
    iget-object p0, p0, Lszr;->b:Labug;

    .line 235
    .line 236
    invoke-interface {p0}, Lactd;->get()Ljava/lang/Object;

    .line 237
    .line 238
    .line 239
    move-result-object p0

    .line 240
    check-cast p0, Ljava/util/concurrent/Executor;

    .line 241
    .line 242
    goto :goto_0

    .line 243
    :cond_0
    iget-object p0, p0, Lszr;->c:Labug;

    .line 244
    .line 245
    invoke-interface {p0}, Lactd;->get()Ljava/lang/Object;

    .line 246
    .line 247
    .line 248
    move-result-object p0

    .line 249
    check-cast p0, Ljava/util/concurrent/Executor;

    .line 250
    .line 251
    :goto_0
    move-object v3, p0

    .line 252
    if-nez v3, :cond_2

    .line 253
    .line 254
    new-instance p0, Ljava/lang/NullPointerException;

    .line 255
    .line 256
    invoke-direct {p0, v1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 257
    .line 258
    .line 259
    throw p0

    .line 260
    :pswitch_6
    iget-object v0, p0, Lszr;->a:Labug;

    .line 261
    .line 262
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 263
    .line 264
    .line 265
    move-result-object v0

    .line 266
    check-cast v0, Lvkh;

    .line 267
    .line 268
    iget-object v1, p0, Lszr;->c:Labug;

    .line 269
    .line 270
    invoke-interface {v1}, Labug;->get()Ljava/lang/Object;

    .line 271
    .line 272
    .line 273
    move-result-object v1

    .line 274
    check-cast v1, Lvkg;

    .line 275
    .line 276
    iget-object v2, p0, Lszr;->d:Labug;

    .line 277
    .line 278
    iget-object p0, p0, Lszr;->b:Labug;

    .line 279
    .line 280
    check-cast p0, Ltjj;

    .line 281
    .line 282
    invoke-virtual {p0}, Ltjj;->a()Lvon;

    .line 283
    .line 284
    .line 285
    move-result-object p0

    .line 286
    invoke-interface {v2}, Labug;->get()Ljava/lang/Object;

    .line 287
    .line 288
    .line 289
    move-result-object v2

    .line 290
    check-cast v2, Ltjl;

    .line 291
    .line 292
    new-instance v3, Ltix;

    .line 293
    .line 294
    invoke-direct {v3, v0, v1, p0, v2}, Ltix;-><init>(Lvkh;Lvkg;Lvon;Ltjl;)V

    .line 295
    .line 296
    .line 297
    return-object v3

    .line 298
    :pswitch_7
    iget-object v0, p0, Lszr;->d:Labug;

    .line 299
    .line 300
    check-cast v0, Luch;

    .line 301
    .line 302
    invoke-virtual {v0}, Luch;->a()Landroid/content/Context;

    .line 303
    .line 304
    .line 305
    move-result-object v1

    .line 306
    iget-object v0, p0, Lszr;->a:Labug;

    .line 307
    .line 308
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 309
    .line 310
    .line 311
    move-result-object v0

    .line 312
    move-object v2, v0

    .line 313
    check-cast v2, Ltfc;

    .line 314
    .line 315
    iget-object v0, p0, Lszr;->c:Labug;

    .line 316
    .line 317
    invoke-static {v0}, Labua;->a(Labug;)Labso;

    .line 318
    .line 319
    .line 320
    move-result-object v3

    .line 321
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 322
    .line 323
    .line 324
    move-result-object v0

    .line 325
    iget-object v4, v0, Lnqa;->b:Lycf;

    .line 326
    .line 327
    iget-object p0, p0, Lszr;->b:Labug;

    .line 328
    .line 329
    invoke-interface {p0}, Labug;->get()Ljava/lang/Object;

    .line 330
    .line 331
    .line 332
    move-result-object p0

    .line 333
    move-object v5, p0

    .line 334
    check-cast v5, Lmph;

    .line 335
    .line 336
    new-instance v0, Ltip;

    .line 337
    .line 338
    invoke-direct/range {v0 .. v5}, Ltip;-><init>(Landroid/content/Context;Ltfc;Labso;Lycf;Lmph;)V

    .line 339
    .line 340
    .line 341
    goto/16 :goto_1

    .line 342
    .line 343
    :pswitch_8
    iget-object v0, p0, Lszr;->a:Labug;

    .line 344
    .line 345
    iget-object v1, p0, Lszr;->c:Labug;

    .line 346
    .line 347
    iget-object v2, p0, Lszr;->d:Labug;

    .line 348
    .line 349
    check-cast v2, Ltjv;

    .line 350
    .line 351
    invoke-virtual {v2}, Ltjv;->a()Ltju;

    .line 352
    .line 353
    .line 354
    move-result-object v2

    .line 355
    check-cast v1, Ltjx;

    .line 356
    .line 357
    invoke-virtual {v1}, Ltjx;->a()Lucg;

    .line 358
    .line 359
    .line 360
    move-result-object v1

    .line 361
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 362
    .line 363
    .line 364
    move-result-object v0

    .line 365
    check-cast v0, Ltkw;

    .line 366
    .line 367
    iget-object p0, p0, Lszr;->b:Labug;

    .line 368
    .line 369
    invoke-interface {p0}, Labug;->get()Ljava/lang/Object;

    .line 370
    .line 371
    .line 372
    move-result-object p0

    .line 373
    check-cast p0, Ltjc;

    .line 374
    .line 375
    new-instance v3, Ltfc;

    .line 376
    .line 377
    invoke-direct {v3, v2, v1, v0, p0}, Ltfc;-><init>(Ltju;Lucg;Ltkw;Ltjc;)V

    .line 378
    .line 379
    .line 380
    return-object v3

    .line 381
    :pswitch_9
    iget-object v0, p0, Lszr;->b:Labug;

    .line 382
    .line 383
    check-cast v0, Luch;

    .line 384
    .line 385
    invoke-virtual {v0}, Luch;->a()Landroid/content/Context;

    .line 386
    .line 387
    .line 388
    iget-object v0, p0, Lszr;->a:Labug;

    .line 389
    .line 390
    check-cast v0, Lteo;

    .line 391
    .line 392
    invoke-virtual {v0}, Lteo;->a()Lten;

    .line 393
    .line 394
    .line 395
    move-result-object v0

    .line 396
    iget-object v2, p0, Lszr;->c:Labug;

    .line 397
    .line 398
    check-cast v2, Lsqp;

    .line 399
    .line 400
    invoke-virtual {v2}, Lsqp;->a()Lsqo;

    .line 401
    .line 402
    .line 403
    move-result-object v2

    .line 404
    sget v3, Lqht;->a:I

    .line 405
    .line 406
    sget-object v3, Lqhw;->e:Ljava/util/concurrent/atomic/AtomicReference;

    .line 407
    .line 408
    invoke-virtual {v3}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 409
    .line 410
    .line 411
    move-result-object v3

    .line 412
    check-cast v3, Lqhw;

    .line 413
    .line 414
    const-string v4, "get(...)"

    .line 415
    .line 416
    invoke-static {v3, v4}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 417
    .line 418
    .line 419
    if-eqz v3, :cond_1

    .line 420
    .line 421
    iget-object p0, p0, Lszr;->d:Labug;

    .line 422
    .line 423
    check-cast p0, Ltjj;

    .line 424
    .line 425
    invoke-virtual {p0}, Ltjj;->a()Lvon;

    .line 426
    .line 427
    .line 428
    move-result-object p0

    .line 429
    new-instance v1, Ltei;

    .line 430
    .line 431
    invoke-direct {v1, v0, v2, v3, p0}, Ltei;-><init>(Lten;Lsqo;Lqhw;Lvon;)V

    .line 432
    .line 433
    .line 434
    move-object v3, v1

    .line 435
    goto :goto_2

    .line 436
    :cond_1
    new-instance p0, Ljava/lang/NullPointerException;

    .line 437
    .line 438
    invoke-direct {p0, v1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 439
    .line 440
    .line 441
    throw p0

    .line 442
    :pswitch_a
    iget-object v0, p0, Lszr;->c:Labug;

    .line 443
    .line 444
    iget-object v1, p0, Lszr;->d:Labug;

    .line 445
    .line 446
    check-cast v1, Luch;

    .line 447
    .line 448
    invoke-virtual {v1}, Luch;->a()Landroid/content/Context;

    .line 449
    .line 450
    .line 451
    move-result-object v1

    .line 452
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 453
    .line 454
    .line 455
    move-result-object v0

    .line 456
    check-cast v0, Lacwc;

    .line 457
    .line 458
    iget-object v2, p0, Lszr;->b:Labug;

    .line 459
    .line 460
    invoke-interface {v2}, Labug;->get()Ljava/lang/Object;

    .line 461
    .line 462
    .line 463
    move-result-object v2

    .line 464
    check-cast v2, Lmph;

    .line 465
    .line 466
    iget-object p0, p0, Lszr;->a:Labug;

    .line 467
    .line 468
    check-cast p0, Lqzt;

    .line 469
    .line 470
    invoke-virtual {p0}, Lqzt;->a()Lqzm;

    .line 471
    .line 472
    .line 473
    move-result-object p0

    .line 474
    new-instance v3, Lsfv;

    .line 475
    .line 476
    invoke-direct {v3, v1, v0, v2, p0}, Lsfv;-><init>(Landroid/content/Context;Lacwc;Lmph;Lqzm;)V

    .line 477
    .line 478
    .line 479
    goto :goto_2

    .line 480
    :pswitch_b
    iget-object v0, p0, Lszr;->a:Labug;

    .line 481
    .line 482
    check-cast v0, Lszo;

    .line 483
    .line 484
    invoke-virtual {v0}, Lszo;->a()Lszn;

    .line 485
    .line 486
    .line 487
    move-result-object v1

    .line 488
    iget-object v0, p0, Lszr;->b:Labug;

    .line 489
    .line 490
    iget-object v2, p0, Lszr;->c:Labug;

    .line 491
    .line 492
    move-object v3, v2

    .line 493
    invoke-static {}, Lnqj;->c()Lycf;

    .line 494
    .line 495
    .line 496
    move-result-object v2

    .line 497
    invoke-static {v0}, Labua;->a(Labug;)Labso;

    .line 498
    .line 499
    .line 500
    move-result-object v0

    .line 501
    check-cast v3, Ltcd;

    .line 502
    .line 503
    invoke-virtual {v3}, Ltcd;->a()Limy;

    .line 504
    .line 505
    .line 506
    move-result-object v4

    .line 507
    iget-object p0, p0, Lszr;->d:Labug;

    .line 508
    .line 509
    check-cast p0, Ltaz;

    .line 510
    .line 511
    invoke-virtual {p0}, Ltaz;->a()Lylb;

    .line 512
    .line 513
    .line 514
    move-result-object v5

    .line 515
    move-object v3, v0

    .line 516
    new-instance v0, Laalr;

    .line 517
    .line 518
    invoke-direct/range {v0 .. v5}, Laalr;-><init>(Ltaa;Ljava/util/concurrent/Executor;Labso;Limy;Lylb;)V

    .line 519
    .line 520
    .line 521
    :goto_1
    move-object v3, v0

    .line 522
    :cond_2
    :goto_2
    return-object v3

    .line 523
    :pswitch_data_0
    .packed-switch 0x0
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
