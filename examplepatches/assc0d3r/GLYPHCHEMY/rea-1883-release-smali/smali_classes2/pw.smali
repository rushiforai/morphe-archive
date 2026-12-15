.class public final synthetic Lpw;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lacxs;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;

.field public final synthetic b:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;I)V
    .locals 0

    .line 14
    iput p3, p0, Lpw;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lpw;->a:Ljava/lang/Object;

    iput-object p2, p0, Lpw;->b:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V
    .locals 0

    .line 13
    iput p3, p0, Lpw;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lpw;->b:Ljava/lang/Object;

    iput-object p2, p0, Lpw;->a:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/String;I[B)V
    .locals 0

    .line 1
    iput p2, p0, Lpw;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    const-string p2, "SELECT COUNT(*)=0 FROM dependency WHERE work_spec_id=? AND prerequisite_id IN (SELECT id FROM workspec WHERE state!=2)"

    .line 7
    .line 8
    iput-object p2, p0, Lpw;->a:Ljava/lang/Object;

    .line 9
    .line 10
    iput-object p1, p0, Lpw;->b:Ljava/lang/Object;

    .line 11
    .line 12
    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/String;I[C)V
    .locals 0

    .line 15
    iput p2, p0, Lpw;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    const-string p2, "SELECT name FROM workname WHERE work_spec_id=?"

    iput-object p2, p0, Lpw;->a:Ljava/lang/Object;

    iput-object p1, p0, Lpw;->b:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/String;I[F)V
    .locals 0

    .line 16
    iput p2, p0, Lpw;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    const-string p2, "SELECT COUNT(*) > 0 FROM workspec WHERE id=? AND state=0 AND schedule_requested_at<>-1"

    iput-object p2, p0, Lpw;->a:Ljava/lang/Object;

    iput-object p1, p0, Lpw;->b:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/String;I[I)V
    .locals 0

    .line 17
    iput p2, p0, Lpw;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    const-string p2, "UPDATE workspec SET period_count=period_count+1 WHERE id=?"

    iput-object p2, p0, Lpw;->a:Ljava/lang/Object;

    iput-object p1, p0, Lpw;->b:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/String;I[S)V
    .locals 0

    .line 18
    iput p2, p0, Lpw;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    const-string p2, "SELECT id FROM workspec WHERE state NOT IN (2, 3, 5) AND id IN (SELECT work_spec_id FROM workname WHERE name=?)"

    iput-object p2, p0, Lpw;->a:Ljava/lang/Object;

    iput-object p1, p0, Lpw;->b:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/String;I[Z)V
    .locals 0

    .line 19
    iput p2, p0, Lpw;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    const-string p2, "SELECT output FROM workspec WHERE id IN\n             (SELECT prerequisite_id FROM dependency WHERE work_spec_id=?)"

    iput-object p2, p0, Lpw;->a:Ljava/lang/Object;

    iput-object p1, p0, Lpw;->b:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 12

    .line 1
    iget v0, p0, Lpw;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const/4 v2, 0x1

    .line 5
    packed-switch v0, :pswitch_data_0

    .line 6
    .line 7
    .line 8
    check-cast p1, Lclq;

    .line 9
    .line 10
    if-nez p1, :cond_17

    .line 11
    .line 12
    const-string v0, "_connection"

    .line 13
    .line 14
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 15
    .line 16
    .line 17
    goto/16 :goto_a

    .line 18
    .line 19
    :pswitch_0
    check-cast p1, Lclq;

    .line 20
    .line 21
    iget-object v0, p0, Lpw;->b:Ljava/lang/Object;

    .line 22
    .line 23
    iget-object p0, p0, Lpw;->a:Ljava/lang/Object;

    .line 24
    .line 25
    check-cast p0, Ljava/lang/String;

    .line 26
    .line 27
    check-cast v0, Ljava/lang/String;

    .line 28
    .line 29
    invoke-static {p0, v0, p1}, Lgna;->J(Ljava/lang/String;Ljava/lang/String;Lclq;)Z

    .line 30
    .line 31
    .line 32
    move-result p0

    .line 33
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 34
    .line 35
    .line 36
    move-result-object p0

    .line 37
    return-object p0

    .line 38
    :pswitch_1
    check-cast p1, Lclq;

    .line 39
    .line 40
    iget-object v0, p0, Lpw;->b:Ljava/lang/Object;

    .line 41
    .line 42
    if-nez p1, :cond_0

    .line 43
    .line 44
    const-string v3, "_connection"

    .line 45
    .line 46
    invoke-static {v3}, Lacyo;->i(Ljava/lang/String;)V

    .line 47
    .line 48
    .line 49
    :cond_0
    iget-object p0, p0, Lpw;->a:Ljava/lang/Object;

    .line 50
    .line 51
    check-cast p0, Ljava/lang/String;

    .line 52
    .line 53
    invoke-virtual {p1, p0}, Lclq;->a(Ljava/lang/String;)Lckx;

    .line 54
    .line 55
    .line 56
    move-result-object p0

    .line 57
    :try_start_0
    check-cast v0, Ljava/lang/String;

    .line 58
    .line 59
    invoke-interface {p0, v2, v0}, Lckx;->j(ILjava/lang/String;)V

    .line 60
    .line 61
    .line 62
    new-instance p1, Ljava/util/ArrayList;

    .line 63
    .line 64
    invoke-direct {p1}, Ljava/util/ArrayList;-><init>()V

    .line 65
    .line 66
    .line 67
    :goto_0
    invoke-interface {p0}, Lckx;->m()Z

    .line 68
    .line 69
    .line 70
    move-result v0

    .line 71
    if-eqz v0, :cond_1

    .line 72
    .line 73
    invoke-interface {p0, v1}, Lckx;->n(I)[B

    .line 74
    .line 75
    .line 76
    move-result-object v0

    .line 77
    sget-object v2, Lcvl;->a:Lcvl;

    .line 78
    .line 79
    invoke-static {v0}, Lbou;->Y([B)Lcvl;

    .line 80
    .line 81
    .line 82
    move-result-object v0

    .line 83
    invoke-interface {p1, v0}, Ljava/util/List;->add(Ljava/lang/Object;)Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 84
    .line 85
    .line 86
    goto :goto_0

    .line 87
    :cond_1
    invoke-interface {p0}, Lckx;->close()V

    .line 88
    .line 89
    .line 90
    move-object p0, p1

    .line 91
    return-object p0

    .line 92
    :catchall_0
    move-exception p1

    .line 93
    invoke-interface {p0}, Lckx;->close()V

    .line 94
    .line 95
    .line 96
    throw p1

    .line 97
    :pswitch_2
    check-cast p1, Lclq;

    .line 98
    .line 99
    iget-object v0, p0, Lpw;->b:Ljava/lang/Object;

    .line 100
    .line 101
    iget-object p0, p0, Lpw;->a:Ljava/lang/Object;

    .line 102
    .line 103
    check-cast p0, Ljava/lang/String;

    .line 104
    .line 105
    check-cast v0, Ljava/lang/String;

    .line 106
    .line 107
    invoke-static {p0, v0, p1}, Lgna;->G(Ljava/lang/String;Ljava/lang/String;Lclq;)Lactx;

    .line 108
    .line 109
    .line 110
    move-result-object p0

    .line 111
    return-object p0

    .line 112
    :pswitch_3
    check-cast p1, Lclq;

    .line 113
    .line 114
    if-nez p1, :cond_2

    .line 115
    .line 116
    const-string v0, "_connection"

    .line 117
    .line 118
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 119
    .line 120
    .line 121
    :cond_2
    iget-object v0, p0, Lpw;->a:Ljava/lang/Object;

    .line 122
    .line 123
    iget-object p0, p0, Lpw;->b:Ljava/lang/Object;

    .line 124
    .line 125
    check-cast p0, Ldbs;

    .line 126
    .line 127
    iget-object p0, p0, Ldbs;->b:Lchk;

    .line 128
    .line 129
    invoke-virtual {p0, p1, v0}, Lchk;->c(Lclq;Ljava/lang/Object;)V

    .line 130
    .line 131
    .line 132
    sget-object p0, Lactx;->a:Lactx;

    .line 133
    .line 134
    return-object p0

    .line 135
    :pswitch_4
    check-cast p1, Lclq;

    .line 136
    .line 137
    iget-object v0, p0, Lpw;->b:Ljava/lang/Object;

    .line 138
    .line 139
    iget-object p0, p0, Lpw;->a:Ljava/lang/Object;

    .line 140
    .line 141
    check-cast p0, Ljava/lang/String;

    .line 142
    .line 143
    check-cast v0, Ljava/lang/String;

    .line 144
    .line 145
    invoke-static {p0, v0, p1}, Lgna;->F(Ljava/lang/String;Ljava/lang/String;Lclq;)Ljava/util/List;

    .line 146
    .line 147
    .line 148
    move-result-object p0

    .line 149
    return-object p0

    .line 150
    :pswitch_5
    check-cast p1, Lclq;

    .line 151
    .line 152
    iget-object v0, p0, Lpw;->b:Ljava/lang/Object;

    .line 153
    .line 154
    iget-object p0, p0, Lpw;->a:Ljava/lang/Object;

    .line 155
    .line 156
    check-cast p0, Ljava/lang/String;

    .line 157
    .line 158
    check-cast v0, Ljava/lang/String;

    .line 159
    .line 160
    invoke-static {p0, v0, p1}, Lgna;->F(Ljava/lang/String;Ljava/lang/String;Lclq;)Ljava/util/List;

    .line 161
    .line 162
    .line 163
    move-result-object p0

    .line 164
    return-object p0

    .line 165
    :pswitch_6
    check-cast p1, Lclq;

    .line 166
    .line 167
    iget-object v0, p0, Lpw;->b:Ljava/lang/Object;

    .line 168
    .line 169
    iget-object p0, p0, Lpw;->a:Ljava/lang/Object;

    .line 170
    .line 171
    check-cast p0, Ljava/lang/String;

    .line 172
    .line 173
    check-cast v0, Ljava/lang/String;

    .line 174
    .line 175
    invoke-static {p0, v0, p1}, Lgna;->J(Ljava/lang/String;Ljava/lang/String;Lclq;)Z

    .line 176
    .line 177
    .line 178
    move-result p0

    .line 179
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 180
    .line 181
    .line 182
    move-result-object p0

    .line 183
    return-object p0

    .line 184
    :pswitch_7
    check-cast p1, Lclq;

    .line 185
    .line 186
    iget-object v0, p0, Lpw;->b:Ljava/lang/Object;

    .line 187
    .line 188
    iget-object p0, p0, Lpw;->a:Ljava/lang/Object;

    .line 189
    .line 190
    check-cast p0, Ljava/lang/String;

    .line 191
    .line 192
    check-cast v0, Ljava/lang/String;

    .line 193
    .line 194
    invoke-static {p0, v0, p1}, Lgna;->J(Ljava/lang/String;Ljava/lang/String;Lclq;)Z

    .line 195
    .line 196
    .line 197
    move-result p0

    .line 198
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 199
    .line 200
    .line 201
    move-result-object p0

    .line 202
    return-object p0

    .line 203
    :pswitch_8
    check-cast p1, Lclq;

    .line 204
    .line 205
    const-string v0, "_connection"

    .line 206
    .line 207
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 208
    .line 209
    .line 210
    iget-object v0, p0, Lpw;->b:Ljava/lang/Object;

    .line 211
    .line 212
    check-cast v0, Ldap;

    .line 213
    .line 214
    iget-object v0, v0, Ldap;->a:Lchl;

    .line 215
    .line 216
    iget-object p0, p0, Lpw;->a:Ljava/lang/Object;

    .line 217
    .line 218
    invoke-virtual {v0, p1, p0}, Lchl;->d(Lclq;Ljava/lang/Object;)V

    .line 219
    .line 220
    .line 221
    sget-object p0, Lactx;->a:Lactx;

    .line 222
    .line 223
    return-object p0

    .line 224
    :pswitch_9
    check-cast p1, Ljava/util/List;

    .line 225
    .line 226
    const-string v0, "values"

    .line 227
    .line 228
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 229
    .line 230
    .line 231
    new-instance v0, Ljava/util/ArrayList;

    .line 232
    .line 233
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 234
    .line 235
    .line 236
    invoke-interface {p1}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 237
    .line 238
    .line 239
    move-result-object p1

    .line 240
    :goto_1
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 241
    .line 242
    .line 243
    move-result v1

    .line 244
    if-eqz v1, :cond_4

    .line 245
    .line 246
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 247
    .line 248
    .line 249
    move-result-object v1

    .line 250
    invoke-static {v1}, Lbv$$ExternalSyntheticApiModelOutline0;->m$5(Ljava/lang/Object;)Z

    .line 251
    .line 252
    .line 253
    move-result v2

    .line 254
    if-eqz v2, :cond_3

    .line 255
    .line 256
    invoke-interface {v0, v1}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 257
    .line 258
    .line 259
    :cond_3
    goto :goto_1

    .line 260
    :cond_4
    iget-object p1, p0, Lpw;->a:Ljava/lang/Object;

    .line 261
    .line 262
    iget-object p0, p0, Lpw;->b:Ljava/lang/Object;

    .line 263
    .line 264
    check-cast p1, Lcsv;

    .line 265
    .line 266
    iget-object p1, p1, Lcsv;->b:Ljava/lang/Object;

    .line 267
    .line 268
    check-cast p1, Lcse;

    .line 269
    .line 270
    invoke-virtual {p1, v0}, Lcse;->b(Ljava/util/List;)V

    .line 271
    .line 272
    .line 273
    invoke-interface {p0}, Lcsx;->b()V

    .line 274
    .line 275
    .line 276
    sget-object p0, Lactx;->a:Lactx;

    .line 277
    .line 278
    return-object p0

    .line 279
    :pswitch_a
    check-cast p1, Lcev;

    .line 280
    .line 281
    const-string v0, "$this$CreationExtras"

    .line 282
    .line 283
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 284
    .line 285
    .line 286
    iget-object v0, p0, Lpw;->a:Ljava/lang/Object;

    .line 287
    .line 288
    check-cast v0, Lced;

    .line 289
    .line 290
    iget-object v1, v0, Lced;->a:Lckr;

    .line 291
    .line 292
    sget-object v2, Lcec;->a:Lces;

    .line 293
    .line 294
    invoke-virtual {p1, v2, v1}, Lcev;->b(Lces;Ljava/lang/Object;)V

    .line 295
    .line 296
    .line 297
    iget-object v1, v0, Lced;->b:Lceo;

    .line 298
    .line 299
    sget-object v2, Lcec;->b:Lces;

    .line 300
    .line 301
    invoke-virtual {p1, v2, v1}, Lcev;->b(Lces;Ljava/lang/Object;)V

    .line 302
    .line 303
    .line 304
    sget-object v1, Lcem;->a:Lces;

    .line 305
    .line 306
    iget-object p0, p0, Lpw;->b:Ljava/lang/Object;

    .line 307
    .line 308
    invoke-virtual {p1, v1, p0}, Lcev;->b(Lces;Ljava/lang/Object;)V

    .line 309
    .line 310
    .line 311
    iget-object p0, v0, Lced;->c:Landroid/os/Bundle;

    .line 312
    .line 313
    if-eqz p0, :cond_5

    .line 314
    .line 315
    sget-object v0, Lcec;->c:Lces;

    .line 316
    .line 317
    invoke-virtual {p1, v0, p0}, Lcev;->b(Lces;Ljava/lang/Object;)V

    .line 318
    .line 319
    .line 320
    :cond_5
    sget-object p0, Lactx;->a:Lactx;

    .line 321
    .line 322
    return-object p0

    .line 323
    :pswitch_b
    check-cast p1, Ljava/util/Map$Entry;

    .line 324
    .line 325
    if-nez p1, :cond_6

    .line 326
    .line 327
    const-string v0, "<destruct>"

    .line 328
    .line 329
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 330
    .line 331
    .line 332
    :cond_6
    invoke-interface {p1}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 333
    .line 334
    .line 335
    move-result-object v0

    .line 336
    check-cast v0, Lcdg;

    .line 337
    .line 338
    invoke-interface {p1}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 339
    .line 340
    .line 341
    move-result-object p1

    .line 342
    check-cast p1, Lyay;

    .line 343
    .line 344
    :goto_2
    iget-object v1, p0, Lpw;->a:Ljava/lang/Object;

    .line 345
    .line 346
    iget-object v2, p1, Lyay;->c:Ljava/lang/Object;

    .line 347
    .line 348
    check-cast v1, Lcdc;

    .line 349
    .line 350
    iget-object v3, v1, Lcdc;->c:Lcdb;

    .line 351
    .line 352
    check-cast v2, Lcdb;

    .line 353
    .line 354
    invoke-virtual {v2, v3}, Lcdb;->compareTo(Ljava/lang/Enum;)I

    .line 355
    .line 356
    .line 357
    move-result v2

    .line 358
    if-gez v2, :cond_8

    .line 359
    .line 360
    iget-boolean v2, v1, Lcdc;->a:Z

    .line 361
    .line 362
    if-nez v2, :cond_8

    .line 363
    .line 364
    iget-object v2, v1, Lcdc;->e:Lnok;

    .line 365
    .line 366
    invoke-virtual {v2, v0}, Lnok;->d(Ljava/lang/Object;)Z

    .line 367
    .line 368
    .line 369
    move-result v2

    .line 370
    if-eqz v2, :cond_8

    .line 371
    .line 372
    iget-object v1, v1, Lcdc;->b:Ljava/util/List;

    .line 373
    .line 374
    iget-object v2, p1, Lyay;->c:Ljava/lang/Object;

    .line 375
    .line 376
    invoke-interface {v1, v2}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 377
    .line 378
    .line 379
    sget-object v2, Lcda;->Companion:Lccz;

    .line 380
    .line 381
    iget-object v2, p1, Lyay;->c:Ljava/lang/Object;

    .line 382
    .line 383
    check-cast v2, Lcdb;

    .line 384
    .line 385
    invoke-static {v2}, Lccz;->f(Lcdb;)Lcda;

    .line 386
    .line 387
    .line 388
    move-result-object v2

    .line 389
    if-eqz v2, :cond_7

    .line 390
    .line 391
    iget-object v3, p0, Lpw;->b:Ljava/lang/Object;

    .line 392
    .line 393
    invoke-virtual {p1, v3, v2}, Lyay;->a(Lcdh;Lcda;)V

    .line 394
    .line 395
    .line 396
    invoke-static {v1}, Lzws;->aG(Ljava/util/List;)V

    .line 397
    .line 398
    .line 399
    goto :goto_2

    .line 400
    :cond_7
    iget-object p0, p1, Lyay;->c:Ljava/lang/Object;

    .line 401
    .line 402
    const-string p1, "no event up from "

    .line 403
    .line 404
    invoke-static {p0}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 405
    .line 406
    .line 407
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 408
    .line 409
    .line 410
    move-result-object p0

    .line 411
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 412
    .line 413
    invoke-virtual {p1, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 414
    .line 415
    .line 416
    move-result-object p0

    .line 417
    invoke-direct {v0, p0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 418
    .line 419
    .line 420
    throw v0

    .line 421
    :cond_8
    sget-object p0, Lactx;->a:Lactx;

    .line 422
    .line 423
    return-object p0

    .line 424
    :pswitch_c
    check-cast p1, Ljava/util/Map$Entry;

    .line 425
    .line 426
    const-string v0, "<destruct>"

    .line 427
    .line 428
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 429
    .line 430
    .line 431
    invoke-interface {p1}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 432
    .line 433
    .line 434
    move-result-object v0

    .line 435
    check-cast v0, Lcdg;

    .line 436
    .line 437
    invoke-interface {p1}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 438
    .line 439
    .line 440
    move-result-object p1

    .line 441
    check-cast p1, Lyay;

    .line 442
    .line 443
    :goto_3
    iget-object v1, p0, Lpw;->a:Ljava/lang/Object;

    .line 444
    .line 445
    iget-object v2, p1, Lyay;->c:Ljava/lang/Object;

    .line 446
    .line 447
    check-cast v1, Lcdc;

    .line 448
    .line 449
    iget-object v3, v1, Lcdc;->c:Lcdb;

    .line 450
    .line 451
    check-cast v2, Lcdb;

    .line 452
    .line 453
    invoke-virtual {v2, v3}, Lcdb;->compareTo(Ljava/lang/Enum;)I

    .line 454
    .line 455
    .line 456
    move-result v2

    .line 457
    if-lez v2, :cond_a

    .line 458
    .line 459
    iget-boolean v2, v1, Lcdc;->a:Z

    .line 460
    .line 461
    if-nez v2, :cond_a

    .line 462
    .line 463
    iget-object v2, v1, Lcdc;->e:Lnok;

    .line 464
    .line 465
    invoke-virtual {v2, v0}, Lnok;->d(Ljava/lang/Object;)Z

    .line 466
    .line 467
    .line 468
    move-result v2

    .line 469
    if-eqz v2, :cond_a

    .line 470
    .line 471
    sget-object v2, Lcda;->Companion:Lccz;

    .line 472
    .line 473
    iget-object v2, p1, Lyay;->c:Ljava/lang/Object;

    .line 474
    .line 475
    check-cast v2, Lcdb;

    .line 476
    .line 477
    invoke-static {v2}, Lccz;->e(Lcdb;)Lcda;

    .line 478
    .line 479
    .line 480
    move-result-object v2

    .line 481
    if-eqz v2, :cond_9

    .line 482
    .line 483
    iget-object v3, p0, Lpw;->b:Ljava/lang/Object;

    .line 484
    .line 485
    iget-object v1, v1, Lcdc;->b:Ljava/util/List;

    .line 486
    .line 487
    invoke-virtual {v2}, Lcda;->a()Lcdb;

    .line 488
    .line 489
    .line 490
    move-result-object v4

    .line 491
    invoke-interface {v1, v4}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 492
    .line 493
    .line 494
    invoke-virtual {p1, v3, v2}, Lyay;->a(Lcdh;Lcda;)V

    .line 495
    .line 496
    .line 497
    invoke-static {v1}, Lzws;->aG(Ljava/util/List;)V

    .line 498
    .line 499
    .line 500
    goto :goto_3

    .line 501
    :cond_9
    iget-object p0, p1, Lyay;->c:Ljava/lang/Object;

    .line 502
    .line 503
    const-string p1, "no event down from "

    .line 504
    .line 505
    invoke-static {p0}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 506
    .line 507
    .line 508
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 509
    .line 510
    .line 511
    move-result-object p0

    .line 512
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 513
    .line 514
    invoke-virtual {p1, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 515
    .line 516
    .line 517
    move-result-object p0

    .line 518
    invoke-direct {v0, p0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 519
    .line 520
    .line 521
    throw v0

    .line 522
    :cond_a
    sget-object p0, Lactx;->a:Lactx;

    .line 523
    .line 524
    return-object p0

    .line 525
    :pswitch_d
    check-cast p1, Lans;

    .line 526
    .line 527
    const-string v0, "it"

    .line 528
    .line 529
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 530
    .line 531
    .line 532
    iget-object v0, p0, Lpw;->b:Ljava/lang/Object;

    .line 533
    .line 534
    invoke-interface {v0, p1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 535
    .line 536
    .line 537
    move-result-object v0

    .line 538
    if-eqz v0, :cond_b

    .line 539
    .line 540
    iget-object p0, p0, Lpw;->a:Ljava/lang/Object;

    .line 541
    .line 542
    check-cast v0, Lbxi;

    .line 543
    .line 544
    iget-object v1, v0, Lbxi;->b:Ljava/lang/Object;

    .line 545
    .line 546
    iget-object v0, v0, Lbxi;->a:Ljava/lang/Object;

    .line 547
    .line 548
    invoke-virtual {p1, p0, v1, v0}, Lans;->E(Laqd;Latk;Latk;)Latk;

    .line 549
    .line 550
    .line 551
    move-result-object p0

    .line 552
    return-object p0

    .line 553
    :cond_b
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 554
    .line 555
    const-string p1, "Required value was null."

    .line 556
    .line 557
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 558
    .line 559
    .line 560
    throw p0

    .line 561
    :pswitch_e
    check-cast p1, Ljava/lang/Throwable;

    .line 562
    .line 563
    iget-object p1, p0, Lpw;->a:Ljava/lang/Object;

    .line 564
    .line 565
    move-object v0, p1

    .line 566
    check-cast v0, Lxl;

    .line 567
    .line 568
    iget-object v0, v0, Lxl;->d:Ljava/lang/Object;

    .line 569
    .line 570
    iget-object p0, p0, Lpw;->b:Ljava/lang/Object;

    .line 571
    .line 572
    monitor-enter v0

    .line 573
    :try_start_1
    move-object v1, p1

    .line 574
    check-cast v1, Lxl;

    .line 575
    .line 576
    iget-object v1, v1, Lxl;->o:Ljava/util/List;

    .line 577
    .line 578
    invoke-interface {v1, p0}, Ljava/util/List;->remove(Ljava/lang/Object;)Z

    .line 579
    .line 580
    .line 581
    move-object p0, p1

    .line 582
    check-cast p0, Lxl;

    .line 583
    .line 584
    iget-boolean p0, p0, Lxl;->k:Z

    .line 585
    .line 586
    if-nez p0, :cond_c

    .line 587
    .line 588
    move-object p0, p1

    .line 589
    check-cast p0, Lxl;

    .line 590
    .line 591
    iget-object p0, p0, Lxl;->f:Ljava/util/Set;

    .line 592
    .line 593
    invoke-interface {p0}, Ljava/util/Set;->isEmpty()Z

    .line 594
    .line 595
    .line 596
    move-result p0

    .line 597
    if-eqz p0, :cond_d

    .line 598
    .line 599
    :cond_c
    check-cast p1, Lxl;

    .line 600
    .line 601
    iget-object p0, p1, Lxl;->a:Lqu;

    .line 602
    .line 603
    invoke-interface {p0, v2}, Lqu;->d(Z)V

    .line 604
    .line 605
    .line 606
    invoke-interface {p0}, Lqu;->b()V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 607
    .line 608
    .line 609
    :cond_d
    monitor-exit v0

    .line 610
    sget-object p0, Lactx;->a:Lactx;

    .line 611
    .line 612
    return-object p0

    .line 613
    :catchall_1
    move-exception p0

    .line 614
    monitor-exit v0

    .line 615
    throw p0

    .line 616
    :pswitch_f
    check-cast p1, Lqp;

    .line 617
    .line 618
    const-string v0, "featureSettings"

    .line 619
    .line 620
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 621
    .line 622
    .line 623
    new-instance v0, Ljava/util/ArrayList;

    .line 624
    .line 625
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 626
    .line 627
    .line 628
    iget-object v2, p0, Lpw;->b:Ljava/lang/Object;

    .line 629
    .line 630
    invoke-interface {v2}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 631
    .line 632
    .line 633
    move-result-object v2

    .line 634
    :goto_4
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 635
    .line 636
    .line 637
    move-result v3

    .line 638
    if-eqz v3, :cond_11

    .line 639
    .line 640
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 641
    .line 642
    .line 643
    move-result-object v3

    .line 644
    check-cast v3, Lans;

    .line 645
    .line 646
    iget-object v4, v3, Lans;->j:Latk;

    .line 647
    .line 648
    invoke-interface {v4}, Latk;->r()Ljava/util/List;

    .line 649
    .line 650
    .line 651
    move-result-object v4

    .line 652
    const-string v5, "getInputFormats(...)"

    .line 653
    .line 654
    invoke-static {v4, v5}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 655
    .line 656
    .line 657
    iget-object v5, v3, Lans;->q:Lasu;

    .line 658
    .line 659
    invoke-virtual {v5}, Lasu;->g()Ljava/util/List;

    .line 660
    .line 661
    .line 662
    move-result-object v5

    .line 663
    const-string v6, "getSurfaces(...)"

    .line 664
    .line 665
    invoke-static {v5, v6}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 666
    .line 667
    .line 668
    invoke-interface {v5}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 669
    .line 670
    .line 671
    move-result-object v5

    .line 672
    move v6, v1

    .line 673
    :goto_5
    invoke-interface {v5}, Ljava/util/Iterator;->hasNext()Z

    .line 674
    .line 675
    .line 676
    move-result v7

    .line 677
    if-eqz v7, :cond_10

    .line 678
    .line 679
    invoke-interface {v5}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 680
    .line 681
    .line 682
    move-result-object v7

    .line 683
    add-int/lit8 v8, v6, 0x1

    .line 684
    .line 685
    if-gez v6, :cond_e

    .line 686
    .line 687
    invoke-static {}, Lzws;->as()V

    .line 688
    .line 689
    .line 690
    :cond_e
    check-cast v7, Lard;

    .line 691
    .line 692
    if-ltz v6, :cond_f

    .line 693
    .line 694
    invoke-interface {v4}, Ljava/util/List;->size()I

    .line 695
    .line 696
    .line 697
    move-result v9

    .line 698
    if-ge v6, v9, :cond_f

    .line 699
    .line 700
    invoke-interface {v4, v6}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 701
    .line 702
    .line 703
    move-result-object v6

    .line 704
    goto :goto_6

    .line 705
    :cond_f
    invoke-static {v4}, Lzws;->aM(Ljava/util/List;)Ljava/lang/Object;

    .line 706
    .line 707
    .line 708
    move-result-object v6

    .line 709
    check-cast v6, Ljava/lang/Integer;

    .line 710
    .line 711
    :goto_6
    iget-object v9, p0, Lpw;->a:Ljava/lang/Object;

    .line 712
    .line 713
    check-cast v6, Ljava/lang/Integer;

    .line 714
    .line 715
    check-cast v9, Lxl;

    .line 716
    .line 717
    invoke-virtual {v9}, Lxl;->m()V

    .line 718
    .line 719
    .line 720
    invoke-static {v6}, Lacyo;->c(Ljava/lang/Object;)V

    .line 721
    .line 722
    .line 723
    invoke-virtual {v6}, Ljava/lang/Integer;->intValue()I

    .line 724
    .line 725
    .line 726
    move-result v6

    .line 727
    iget-object v7, v7, Lard;->l:Landroid/util/Size;

    .line 728
    .line 729
    const-string v10, "getPrescribedSize(...)"

    .line 730
    .line 731
    invoke-static {v7, v10}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 732
    .line 733
    .line 734
    iget-object v10, v3, Lans;->j:Latk;

    .line 735
    .line 736
    invoke-interface {v10}, Latk;->k()Lata;

    .line 737
    .line 738
    .line 739
    move-result-object v10

    .line 740
    const-string v11, "getStreamUseCase(...)"

    .line 741
    .line 742
    invoke-static {v10, v11}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 743
    .line 744
    .line 745
    iget-object v9, v9, Lxl;->c:Lqr;

    .line 746
    .line 747
    invoke-virtual {v9, v6, v7, v10, p1}, Lqr;->k(ILandroid/util/Size;Lata;Lqp;)Latd;

    .line 748
    .line 749
    .line 750
    move-result-object v6

    .line 751
    invoke-interface {v0, v6}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 752
    .line 753
    .line 754
    move v6, v8

    .line 755
    goto :goto_5

    .line 756
    :cond_10
    goto :goto_4

    .line 757
    :cond_11
    move-object p0, v0

    .line 758
    return-object p0

    .line 759
    :pswitch_10
    check-cast p1, Ljava/lang/Throwable;

    .line 760
    .line 761
    sget-object v0, Lxg;->j:Ladby;

    .line 762
    .line 763
    instance-of v0, p1, Ljava/util/concurrent/CancellationException;

    .line 764
    .line 765
    if-eqz v0, :cond_12

    .line 766
    .line 767
    iget-object v0, p0, Lpw;->a:Ljava/lang/Object;

    .line 768
    .line 769
    iget-object p0, p0, Lpw;->b:Ljava/lang/Object;

    .line 770
    .line 771
    check-cast p1, Ljava/util/concurrent/CancellationException;

    .line 772
    .line 773
    invoke-interface {p0, p1}, Ladds;->t(Ljava/util/concurrent/CancellationException;)V

    .line 774
    .line 775
    .line 776
    invoke-interface {v0, p1}, Ladco;->t(Ljava/util/concurrent/CancellationException;)V

    .line 777
    .line 778
    .line 779
    :cond_12
    sget-object p0, Lactx;->a:Lactx;

    .line 780
    .line 781
    return-object p0

    .line 782
    :pswitch_11
    check-cast p1, Ljava/lang/Throwable;

    .line 783
    .line 784
    iget-object v0, p0, Lpw;->b:Ljava/lang/Object;

    .line 785
    .line 786
    iget-object p0, p0, Lpw;->a:Ljava/lang/Object;

    .line 787
    .line 788
    if-eqz p1, :cond_13

    .line 789
    .line 790
    invoke-interface {v0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 791
    .line 792
    .line 793
    move-result-object v1

    .line 794
    :goto_7
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 795
    .line 796
    .line 797
    move-result v2

    .line 798
    if-eqz v2, :cond_14

    .line 799
    .line 800
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 801
    .line 802
    .line 803
    move-result-object v2

    .line 804
    check-cast v2, Ladby;

    .line 805
    .line 806
    invoke-virtual {v2, p1}, Ladby;->c(Ljava/lang/Throwable;)Z

    .line 807
    .line 808
    .line 809
    goto :goto_7

    .line 810
    :cond_13
    invoke-interface {v0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 811
    .line 812
    .line 813
    move-result-object p1

    .line 814
    :goto_8
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 815
    .line 816
    .line 817
    move-result v1

    .line 818
    if-eqz v1, :cond_14

    .line 819
    .line 820
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 821
    .line 822
    .line 823
    move-result-object v1

    .line 824
    check-cast v1, Ladby;

    .line 825
    .line 826
    sget-object v2, Lactx;->a:Lactx;

    .line 827
    .line 828
    invoke-virtual {v1, v2}, Ladef;->S(Ljava/lang/Object;)Z

    .line 829
    .line 830
    .line 831
    goto :goto_8

    .line 832
    :cond_14
    move-object p1, p0

    .line 833
    check-cast p1, Lwb;

    .line 834
    .line 835
    iget-object p1, p1, Lwb;->b:Ljava/lang/Object;

    .line 836
    .line 837
    monitor-enter p1

    .line 838
    :try_start_2
    check-cast p0, Lwb;

    .line 839
    .line 840
    iget-object p0, p0, Lwb;->d:Ljava/util/List;

    .line 841
    .line 842
    invoke-interface {p0, v0}, Ljava/util/List;->removeAll(Ljava/util/Collection;)Z
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_2

    .line 843
    .line 844
    .line 845
    monitor-exit p1

    .line 846
    sget-object p0, Lactx;->a:Lactx;

    .line 847
    .line 848
    goto :goto_b

    .line 849
    :catchall_2
    move-exception p0

    .line 850
    monitor-exit p1

    .line 851
    throw p0

    .line 852
    :pswitch_12
    check-cast p1, Ljava/lang/Throwable;

    .line 853
    .line 854
    iget-object v0, p0, Lpw;->a:Ljava/lang/Object;

    .line 855
    .line 856
    iget-object p0, p0, Lpw;->b:Ljava/lang/Object;

    .line 857
    .line 858
    check-cast v0, Ladby;

    .line 859
    .line 860
    invoke-static {p0, v0, p1}, Ljz;->F(Ladco;Ladby;Ljava/lang/Throwable;)V

    .line 861
    .line 862
    .line 863
    sget-object p0, Lactx;->a:Lactx;

    .line 864
    .line 865
    goto :goto_b

    .line 866
    :pswitch_13
    check-cast p1, Ljava/lang/Throwable;

    .line 867
    .line 868
    iget-object v0, p0, Lpw;->a:Ljava/lang/Object;

    .line 869
    .line 870
    if-eqz p1, :cond_16

    .line 871
    .line 872
    instance-of p0, p1, Ljava/util/concurrent/CancellationException;

    .line 873
    .line 874
    if-eqz p0, :cond_15

    .line 875
    .line 876
    check-cast v0, Lbdi;

    .line 877
    .line 878
    invoke-virtual {v0}, Lbdi;->c()Z

    .line 879
    .line 880
    .line 881
    goto :goto_9

    .line 882
    :cond_15
    check-cast v0, Lbdi;

    .line 883
    .line 884
    invoke-virtual {v0, p1}, Lbdi;->d(Ljava/lang/Throwable;)Z

    .line 885
    .line 886
    .line 887
    goto :goto_9

    .line 888
    :cond_16
    iget-object p0, p0, Lpw;->b:Ljava/lang/Object;

    .line 889
    .line 890
    check-cast p0, Ladef;

    .line 891
    .line 892
    invoke-virtual {p0}, Ladef;->E()Ljava/lang/Object;

    .line 893
    .line 894
    .line 895
    move-result-object p0

    .line 896
    check-cast v0, Lbdi;

    .line 897
    .line 898
    invoke-virtual {v0, p0}, Lbdi;->b(Ljava/lang/Object;)Z

    .line 899
    .line 900
    .line 901
    :goto_9
    sget-object p0, Lactx;->a:Lactx;

    .line 902
    .line 903
    goto :goto_b

    .line 904
    :cond_17
    :goto_a
    iget-object v0, p0, Lpw;->a:Ljava/lang/Object;

    .line 905
    .line 906
    iget-object p0, p0, Lpw;->b:Ljava/lang/Object;

    .line 907
    .line 908
    check-cast p0, Ldbs;

    .line 909
    .line 910
    iget-object p0, p0, Ldbs;->a:Lchl;

    .line 911
    .line 912
    invoke-virtual {p0, p1, v0}, Lchl;->d(Lclq;Ljava/lang/Object;)V

    .line 913
    .line 914
    .line 915
    sget-object p0, Lactx;->a:Lactx;

    .line 916
    .line 917
    :goto_b
    return-object p0

    .line 918
    nop

    .line 919
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_13
        :pswitch_12
        :pswitch_11
        :pswitch_10
        :pswitch_f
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
