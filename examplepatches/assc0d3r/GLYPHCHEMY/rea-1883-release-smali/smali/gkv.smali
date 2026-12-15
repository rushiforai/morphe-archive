.class public final synthetic Lgkv;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/concurrent/Callable;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;

.field public final synthetic b:Ljava/lang/Object;

.field public final synthetic c:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p4, p0, Lgkv;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lgkv;->a:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Lgkv;->b:Ljava/lang/Object;

    .line 9
    .line 10
    iput-object p3, p0, Lgkv;->c:Ljava/lang/Object;

    .line 11
    .line 12
    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[B)V
    .locals 0

    .line 13
    iput p4, p0, Lgkv;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lgkv;->b:Ljava/lang/Object;

    iput-object p2, p0, Lgkv;->a:Ljava/lang/Object;

    iput-object p3, p0, Lgkv;->c:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[C)V
    .locals 0

    .line 14
    iput p4, p0, Lgkv;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lgkv;->c:Ljava/lang/Object;

    iput-object p2, p0, Lgkv;->b:Ljava/lang/Object;

    iput-object p3, p0, Lgkv;->a:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Lphv;Lcom/google/android/libraries/inputmethod/metadata/ImeListItem;Lysr;I)V
    .locals 0

    .line 15
    iput p4, p0, Lgkv;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lgkv;->b:Ljava/lang/Object;

    iput-object p2, p0, Lgkv;->c:Ljava/lang/Object;

    iput-object p3, p0, Lgkv;->a:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Lycb;Lycb;Ltxn;I)V
    .locals 0

    .line 16
    iput p4, p0, Lgkv;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lgkv;->c:Ljava/lang/Object;

    iput-object p2, p0, Lgkv;->a:Ljava/lang/Object;

    iput-object p3, p0, Lgkv;->b:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final call()Ljava/lang/Object;
    .locals 7

    .line 1
    iget v0, p0, Lgkv;->$cid:I

    .line 2
    .line 3
    packed-switch v0, :pswitch_data_0

    .line 4
    .line 5
    .line 6
    iget-object v0, p0, Lgkv;->b:Ljava/lang/Object;

    .line 7
    .line 8
    iget-object v1, p0, Lgkv;->c:Ljava/lang/Object;

    .line 9
    .line 10
    check-cast v1, Lupf;

    .line 11
    .line 12
    iget-object v2, v1, Lupf;->a:Ljava/lang/String;

    .line 13
    .line 14
    invoke-interface {v0, v2}, Lumn;->b(Ljava/lang/String;)Ljava/util/List;

    .line 15
    .line 16
    .line 17
    move-result-object v0

    .line 18
    sget-object v3, Lujt;->a:Lxin;

    .line 19
    .line 20
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 21
    .line 22
    .line 23
    move-result-object v0

    .line 24
    goto/16 :goto_2

    .line 25
    .line 26
    :pswitch_0
    iget-object v0, p0, Lgkv;->b:Ljava/lang/Object;

    .line 27
    .line 28
    iget-object v1, p0, Lgkv;->c:Ljava/lang/Object;

    .line 29
    .line 30
    check-cast v1, Lucv;

    .line 31
    .line 32
    iget-object v1, v1, Lucv;->f:Ljava/lang/Object;

    .line 33
    .line 34
    check-cast v1, Ljava/util/HashMap;

    .line 35
    .line 36
    invoke-virtual {v1, v0}, Ljava/util/HashMap;->containsKey(Ljava/lang/Object;)Z

    .line 37
    .line 38
    .line 39
    move-result v2

    .line 40
    if-eqz v2, :cond_0

    .line 41
    .line 42
    invoke-virtual {v1, v0}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 43
    .line 44
    .line 45
    move-result-object p0

    .line 46
    check-cast p0, Lycb;

    .line 47
    .line 48
    return-object p0

    .line 49
    :cond_0
    iget-object p0, p0, Lgkv;->a:Ljava/lang/Object;

    .line 50
    .line 51
    invoke-virtual {v1, v0, p0}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 52
    .line 53
    .line 54
    return-object p0

    .line 55
    :pswitch_1
    iget-object v0, p0, Lgkv;->c:Ljava/lang/Object;

    .line 56
    .line 57
    invoke-interface {v0}, Ljava/util/concurrent/Future;->isDone()Z

    .line 58
    .line 59
    .line 60
    move-result v1

    .line 61
    const-string v2, "Future was expected to be done: %s"

    .line 62
    .line 63
    invoke-static {v1, v2, v0}, Lwcs;->bx(ZLjava/lang/String;Ljava/lang/Object;)V

    .line 64
    .line 65
    .line 66
    invoke-static {v0}, La;->F(Ljava/util/concurrent/Future;)Ljava/lang/Object;

    .line 67
    .line 68
    .line 69
    move-result-object v0

    .line 70
    check-cast v0, Ltyb;

    .line 71
    .line 72
    iget-object v0, v0, Ltyb;->c:Ljava/lang/String;

    .line 73
    .line 74
    iget-object v1, p0, Lgkv;->a:Ljava/lang/Object;

    .line 75
    .line 76
    invoke-interface {v1}, Ljava/util/concurrent/Future;->isDone()Z

    .line 77
    .line 78
    .line 79
    move-result v3

    .line 80
    invoke-static {v3, v2, v1}, Lwcs;->bx(ZLjava/lang/String;Ljava/lang/Object;)V

    .line 81
    .line 82
    .line 83
    invoke-static {v1}, La;->F(Ljava/util/concurrent/Future;)Ljava/lang/Object;

    .line 84
    .line 85
    .line 86
    move-result-object v1

    .line 87
    check-cast v1, Ltxr;

    .line 88
    .line 89
    if-eqz v1, :cond_1

    .line 90
    .line 91
    iget-object p0, v1, Ltxr;->e:Ljava/lang/String;

    .line 92
    .line 93
    invoke-static {v0, p0}, La;->T(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 94
    .line 95
    .line 96
    move-result-object p0

    .line 97
    return-object p0

    .line 98
    :cond_1
    iget-object p0, p0, Lgkv;->b:Ljava/lang/Object;

    .line 99
    .line 100
    check-cast p0, Ltxn;

    .line 101
    .line 102
    iget v1, p0, Ltxn;->b:I

    .line 103
    .line 104
    and-int/lit8 v1, v1, 0x20

    .line 105
    .line 106
    if-eqz v1, :cond_2

    .line 107
    .line 108
    iget-object p0, p0, Ltxn;->i:Ljava/lang/String;

    .line 109
    .line 110
    invoke-static {v0, p0}, La;->T(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 111
    .line 112
    .line 113
    move-result-object p0

    .line 114
    return-object p0

    .line 115
    :cond_2
    move-object p0, v0

    .line 116
    return-object p0

    .line 117
    :pswitch_2
    const-string v0, "KeyboardDefManager.loadKeyboardDefFromXml"

    .line 118
    .line 119
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 120
    .line 121
    .line 122
    iget-object v0, p0, Lgkv;->c:Ljava/lang/Object;

    .line 123
    .line 124
    :try_start_0
    const-string v1, "context"
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_3

    .line 125
    .line 126
    iget-object p0, p0, Lgkv;->b:Ljava/lang/Object;

    .line 127
    .line 128
    if-nez p0, :cond_3

    .line 129
    .line 130
    :try_start_1
    invoke-static {v1}, Lacyo;->i(Ljava/lang/String;)V

    .line 131
    .line 132
    .line 133
    :cond_3
    const-string v1, "LoadKeyboardDefFromXml"

    .line 134
    .line 135
    move-object v2, v0

    .line 136
    check-cast v2, Lqfx;

    .line 137
    .line 138
    invoke-virtual {v2, v1}, Lqfx;->c(Ljava/lang/String;)Ljava/lang/String;

    .line 139
    .line 140
    .line 141
    move-result-object v1

    .line 142
    new-instance v2, Lrxm;

    .line 143
    .line 144
    invoke-direct {v2, v1}, Lrxm;-><init>(Ljava/lang/String;)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_3

    .line 145
    .line 146
    .line 147
    :try_start_2
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 148
    .line 149
    .line 150
    sget-object v1, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;->a:Lxhg;

    .line 151
    .line 152
    new-instance v1, Lqfo;

    .line 153
    .line 154
    invoke-direct {v1}, Lqfo;-><init>()V

    .line 155
    .line 156
    .line 157
    move-object v3, v0

    .line 158
    check-cast v3, Lqfx;

    .line 159
    .line 160
    iget-object v3, v3, Lqfx;->f:Lysr;

    .line 161
    .line 162
    iput-object v3, v1, Lqfo;->v:Lysr;

    .line 163
    .line 164
    move-object v3, v0

    .line 165
    check-cast v3, Lqfx;

    .line 166
    .line 167
    iget-object v3, v3, Lqfx;->c:Lwze;

    .line 168
    .line 169
    iput-object v3, v1, Lqfo;->r:Lwze;

    .line 170
    .line 171
    check-cast v0, Lqfx;

    .line 172
    .line 173
    iget-object v0, v0, Lqfx;->a:Ljava/util/List;

    .line 174
    .line 175
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 176
    .line 177
    .line 178
    move-result-object v0

    .line 179
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 180
    .line 181
    .line 182
    move-result v3

    .line 183
    if-eqz v3, :cond_4

    .line 184
    .line 185
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 186
    .line 187
    .line 188
    move-result-object v3

    .line 189
    check-cast v3, Lqga;

    .line 190
    .line 191
    invoke-virtual {v1, v3}, Lqfo;->e(Lqga;)V

    .line 192
    .line 193
    .line 194
    move-object v4, p0

    .line 195
    check-cast v4, Landroid/content/Context;

    .line 196
    .line 197
    iput-object v4, v1, Lqfo;->s:Landroid/content/Context;

    .line 198
    .line 199
    move-object v4, p0

    .line 200
    check-cast v4, Landroid/content/Context;

    .line 201
    .line 202
    invoke-interface {v3, v4, v1}, Lqga;->b(Landroid/content/Context;Lqfo;)V

    .line 203
    .line 204
    .line 205
    goto :goto_0

    .line 206
    :cond_4
    invoke-virtual {v1}, Lqfo;->b()Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;

    .line 207
    .line 208
    .line 209
    move-result-object p0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 210
    :try_start_3
    invoke-interface {v2}, Ljava/lang/AutoCloseable;->close()V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_3

    .line 211
    .line 212
    .line 213
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 214
    .line 215
    .line 216
    return-object p0

    .line 217
    :catchall_0
    move-exception p0

    .line 218
    :try_start_4
    throw p0
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_1

    .line 219
    :catchall_1
    move-exception v0

    .line 220
    :try_start_5
    invoke-interface {v2}, Ljava/lang/AutoCloseable;->close()V
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_2

    .line 221
    .line 222
    .line 223
    goto :goto_1

    .line 224
    :catchall_2
    move-exception v1

    .line 225
    :try_start_6
    invoke-static {p0, v1}, Lzyn;->d(Ljava/lang/Throwable;Ljava/lang/Throwable;)V

    .line 226
    .line 227
    .line 228
    :goto_1
    throw v0
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_3

    .line 229
    :catchall_3
    move-exception p0

    .line 230
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 231
    .line 232
    .line 233
    throw p0

    .line 234
    :pswitch_3
    iget-object v0, p0, Lgkv;->b:Ljava/lang/Object;

    .line 235
    .line 236
    check-cast v0, Lphv;

    .line 237
    .line 238
    iget-object v1, v0, Lphv;->b:Landroid/content/Context;

    .line 239
    .line 240
    iget-object v2, p0, Lgkv;->a:Ljava/lang/Object;

    .line 241
    .line 242
    iget-object p0, p0, Lgkv;->c:Ljava/lang/Object;

    .line 243
    .line 244
    check-cast p0, Lcom/google/android/libraries/inputmethod/metadata/ImeListItem;

    .line 245
    .line 246
    check-cast v2, Lysr;

    .line 247
    .line 248
    invoke-virtual {v0, v1, p0, v2}, Lphv;->e(Landroid/content/Context;Lcom/google/android/libraries/inputmethod/metadata/ImeListItem;Lysr;)Lwze;

    .line 249
    .line 250
    .line 251
    move-result-object p0

    .line 252
    return-object p0

    .line 253
    :pswitch_4
    iget-object v0, p0, Lgkv;->b:Ljava/lang/Object;

    .line 254
    .line 255
    check-cast v0, Lphv;

    .line 256
    .line 257
    iget-object v1, v0, Lphv;->b:Landroid/content/Context;

    .line 258
    .line 259
    iget-object v2, p0, Lgkv;->a:Ljava/lang/Object;

    .line 260
    .line 261
    iget-object p0, p0, Lgkv;->c:Ljava/lang/Object;

    .line 262
    .line 263
    check-cast p0, Lcom/google/android/libraries/inputmethod/metadata/ImeListItem;

    .line 264
    .line 265
    check-cast v2, Lysr;

    .line 266
    .line 267
    invoke-virtual {v0, v1, p0, v2}, Lphv;->e(Landroid/content/Context;Lcom/google/android/libraries/inputmethod/metadata/ImeListItem;Lysr;)Lwze;

    .line 268
    .line 269
    .line 270
    move-result-object p0

    .line 271
    return-object p0

    .line 272
    :pswitch_5
    iget-object v0, p0, Lgkv;->c:Ljava/lang/Object;

    .line 273
    .line 274
    iget-object v1, p0, Lgkv;->a:Ljava/lang/Object;

    .line 275
    .line 276
    iget-object p0, p0, Lgkv;->b:Ljava/lang/Object;

    .line 277
    .line 278
    check-cast p0, Lnja;

    .line 279
    .line 280
    check-cast v1, Ljava/lang/String;

    .line 281
    .line 282
    invoke-virtual {p0, v1, v0}, Lnja;->d(Ljava/lang/String;Ljava/lang/Object;)Ljava/lang/Object;

    .line 283
    .line 284
    .line 285
    move-result-object p0

    .line 286
    return-object p0

    .line 287
    :pswitch_6
    iget-object v0, p0, Lgkv;->b:Ljava/lang/Object;

    .line 288
    .line 289
    check-cast v0, Lcxc;

    .line 290
    .line 291
    iget-object v0, v0, Lcxc;->e:Landroidx/work/impl/WorkDatabase;

    .line 292
    .line 293
    iget-object v1, p0, Lgkv;->c:Ljava/lang/Object;

    .line 294
    .line 295
    invoke-virtual {v0}, Landroidx/work/impl/WorkDatabase;->F()Ldbt;

    .line 296
    .line 297
    .line 298
    move-result-object v2

    .line 299
    check-cast v1, Ljava/lang/String;

    .line 300
    .line 301
    invoke-interface {v2, v1}, Ldbt;->a(Ljava/lang/String;)Ljava/util/List;

    .line 302
    .line 303
    .line 304
    move-result-object v2

    .line 305
    iget-object p0, p0, Lgkv;->a:Ljava/lang/Object;

    .line 306
    .line 307
    check-cast p0, Ljava/util/ArrayList;

    .line 308
    .line 309
    invoke-virtual {p0, v2}, Ljava/util/ArrayList;->addAll(Ljava/util/Collection;)Z

    .line 310
    .line 311
    .line 312
    invoke-virtual {v0}, Landroidx/work/impl/WorkDatabase;->E()Ldbh;

    .line 313
    .line 314
    .line 315
    move-result-object p0

    .line 316
    invoke-interface {p0, v1}, Ldbh;->c(Ljava/lang/String;)Ldbg;

    .line 317
    .line 318
    .line 319
    move-result-object p0

    .line 320
    goto :goto_4

    .line 321
    :pswitch_7
    iget-object v0, p0, Lgkv;->a:Ljava/lang/Object;

    .line 322
    .line 323
    sget v1, Lgkw;->c:I

    .line 324
    .line 325
    iget-object v1, p0, Lgkv;->b:Ljava/lang/Object;

    .line 326
    .line 327
    sget-object v2, Lxej;->a:Lxej;

    .line 328
    .line 329
    check-cast v1, Lorm;

    .line 330
    .line 331
    invoke-virtual {v1, v2}, Lorm;->z(Ljava/lang/Object;)Ljava/lang/Object;

    .line 332
    .line 333
    .line 334
    move-result-object v1

    .line 335
    check-cast v1, Ljava/util/Set;

    .line 336
    .line 337
    iget-object p0, p0, Lgkv;->c:Ljava/lang/Object;

    .line 338
    .line 339
    check-cast p0, Lorm;

    .line 340
    .line 341
    invoke-virtual {p0, v2}, Lorm;->z(Ljava/lang/Object;)Ljava/lang/Object;

    .line 342
    .line 343
    .line 344
    move-result-object p0

    .line 345
    check-cast p0, Ljava/util/Set;

    .line 346
    .line 347
    invoke-static {v1, p0}, Lxku;->n(Ljava/util/Set;Ljava/util/Set;)Lxeu;

    .line 348
    .line 349
    .line 350
    move-result-object p0

    .line 351
    invoke-static {v0, p0}, Lxku;->n(Ljava/util/Set;Ljava/util/Set;)Lxeu;

    .line 352
    .line 353
    .line 354
    move-result-object p0

    .line 355
    invoke-virtual {p0}, Lxeu;->f()Lxaf;

    .line 356
    .line 357
    .line 358
    move-result-object p0

    .line 359
    goto :goto_4

    .line 360
    :goto_2
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 361
    .line 362
    .line 363
    move-result v3

    .line 364
    if-eqz v3, :cond_6

    .line 365
    .line 366
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 367
    .line 368
    .line 369
    move-result-object v3

    .line 370
    check-cast v3, Lumm;

    .line 371
    .line 372
    iget-object v4, v1, Lupf;->f:Lupa;

    .line 373
    .line 374
    iget-object v5, v1, Lupf;->c:Ljava/util/Set;

    .line 375
    .line 376
    iget-object v6, v3, Lumm;->a:Lukd;

    .line 377
    .line 378
    invoke-interface {v5, v6}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 379
    .line 380
    .line 381
    move-result v5

    .line 382
    const/4 v6, 0x1

    .line 383
    if-eq v6, v5, :cond_5

    .line 384
    .line 385
    const/4 v5, 0x2

    .line 386
    goto :goto_3

    .line 387
    :cond_5
    const/4 v5, 0x3

    .line 388
    :goto_3
    invoke-virtual {v4, v2, v3, v5}, Lupa;->i(Ljava/lang/String;Lumm;I)V

    .line 389
    .line 390
    .line 391
    goto :goto_2

    .line 392
    :cond_6
    iget-object p0, p0, Lgkv;->a:Ljava/lang/Object;

    .line 393
    .line 394
    invoke-interface {p0}, Ljava/util/Map;->values()Ljava/util/Collection;

    .line 395
    .line 396
    .line 397
    move-result-object v0

    .line 398
    invoke-interface {p0}, Ljava/util/Map;->size()I

    .line 399
    .line 400
    .line 401
    move-result p0

    .line 402
    new-instance v1, Ljava/lang/StringBuilder;

    .line 403
    .line 404
    const-string v3, "Request of "

    .line 405
    .line 406
    invoke-direct {v1, v3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 407
    .line 408
    .line 409
    invoke-virtual {v1, p0}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 410
    .line 411
    .line 412
    const-string p0, " packs for "

    .line 413
    .line 414
    invoke-virtual {v1, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 415
    .line 416
    .line 417
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 418
    .line 419
    .line 420
    const-string p0, " failed"

    .line 421
    .line 422
    invoke-virtual {v1, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 423
    .line 424
    .line 425
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 426
    .line 427
    .line 428
    move-result-object p0

    .line 429
    const/4 v1, 0x0

    .line 430
    new-array v1, v1, [Ljava/lang/Object;

    .line 431
    .line 432
    invoke-static {v0, p0, v1}, Luje;->b(Ljava/util/Collection;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 433
    .line 434
    .line 435
    const/4 p0, 0x0

    .line 436
    :goto_4
    return-object p0

    .line 437
    :pswitch_data_0
    .packed-switch 0x0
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
