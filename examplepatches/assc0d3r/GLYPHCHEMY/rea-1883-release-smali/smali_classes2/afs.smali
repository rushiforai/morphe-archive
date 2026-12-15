.class public final Lafs;
.super Lacws;
.source "PG"

# interfaces
.implements Lacxw;


# instance fields
.field private final synthetic $cid:I

.field a:Ljava/lang/Object;

.field b:I

.field final synthetic c:Ljava/lang/Object;

.field final synthetic d:Ljava/lang/Object;

.field final synthetic e:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Lafu;Ljava/lang/String;Ladm;Lacvx;I)V
    .locals 0

    .line 1
    iput p5, p0, Lafs;->$cid:I

    .line 2
    .line 3
    iput-object p1, p0, Lafs;->c:Ljava/lang/Object;

    .line 4
    .line 5
    iput-object p2, p0, Lafs;->d:Ljava/lang/Object;

    .line 6
    .line 7
    iput-object p3, p0, Lafs;->e:Ljava/lang/Object;

    .line 8
    .line 9
    const/4 p1, 0x2

    .line 10
    invoke-direct {p0, p1, p4}, Lacws;-><init>(ILacvx;)V

    .line 11
    .line 12
    .line 13
    return-void
.end method

.method public constructor <init>(Ljava/util/List;Ljcp;Lkwr;Lacvx;I)V
    .locals 0

    .line 14
    iput p5, p0, Lafs;->$cid:I

    iput-object p1, p0, Lafs;->d:Ljava/lang/Object;

    iput-object p2, p0, Lafs;->e:Ljava/lang/Object;

    iput-object p3, p0, Lafs;->c:Ljava/lang/Object;

    const/4 p1, 0x2

    invoke-direct {p0, p1, p4}, Lacws;-><init>(ILacvx;)V

    return-void
.end method

.method public constructor <init>(Lsup;Ljava/lang/String;Lssy;Lacvx;I)V
    .locals 0

    .line 15
    iput p5, p0, Lafs;->$cid:I

    iput-object p1, p0, Lafs;->c:Ljava/lang/Object;

    iput-object p2, p0, Lafs;->d:Ljava/lang/Object;

    iput-object p3, p0, Lafs;->e:Ljava/lang/Object;

    const/4 p1, 0x2

    invoke-direct {p0, p1, p4}, Lacws;-><init>(ILacvx;)V

    return-void
.end method

.method public constructor <init>(Luz;Lacvx;Ljava/util/List;Lwt;I)V
    .locals 0

    .line 16
    iput p5, p0, Lafs;->$cid:I

    iput-object p1, p0, Lafs;->e:Ljava/lang/Object;

    iput-object p3, p0, Lafs;->d:Ljava/lang/Object;

    iput-object p4, p0, Lafs;->c:Ljava/lang/Object;

    const/4 p1, 0x2

    invoke-direct {p0, p1, p2}, Lacws;-><init>(ILacvx;)V

    return-void
.end method


# virtual methods
.method public final synthetic a(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    .locals 2

    .line 1
    iget v0, p0, Lafs;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_2

    .line 4
    .line 5
    const/4 v1, 0x1

    .line 6
    if-eq v0, v1, :cond_1

    .line 7
    .line 8
    const/4 v1, 0x2

    .line 9
    if-eq v0, v1, :cond_0

    .line 10
    .line 11
    check-cast p1, Ladci;

    .line 12
    .line 13
    check-cast p2, Lacvx;

    .line 14
    .line 15
    invoke-virtual {p0, p1, p2}, Lacwm;->c(Ljava/lang/Object;Lacvx;)Lacvx;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    sget-object p1, Lactx;->a:Lactx;

    .line 20
    .line 21
    check-cast p0, Lafs;

    .line 22
    .line 23
    invoke-virtual {p0, p1}, Lafs;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 24
    .line 25
    .line 26
    move-result-object p0

    .line 27
    goto :goto_0

    .line 28
    :cond_0
    check-cast p1, Ladci;

    .line 29
    .line 30
    check-cast p2, Lacvx;

    .line 31
    .line 32
    invoke-virtual {p0, p1, p2}, Lacwm;->c(Ljava/lang/Object;Lacvx;)Lacvx;

    .line 33
    .line 34
    .line 35
    move-result-object p0

    .line 36
    sget-object p1, Lactx;->a:Lactx;

    .line 37
    .line 38
    check-cast p0, Lafs;

    .line 39
    .line 40
    invoke-virtual {p0, p1}, Lafs;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 41
    .line 42
    .line 43
    move-result-object p0

    .line 44
    goto :goto_0

    .line 45
    :cond_1
    check-cast p1, Ladci;

    .line 46
    .line 47
    check-cast p2, Lacvx;

    .line 48
    .line 49
    invoke-virtual {p0, p1, p2}, Lacwm;->c(Ljava/lang/Object;Lacvx;)Lacvx;

    .line 50
    .line 51
    .line 52
    move-result-object p0

    .line 53
    sget-object p1, Lactx;->a:Lactx;

    .line 54
    .line 55
    check-cast p0, Lafs;

    .line 56
    .line 57
    invoke-virtual {p0, p1}, Lafs;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 58
    .line 59
    .line 60
    move-result-object p0

    .line 61
    goto :goto_0

    .line 62
    :cond_2
    check-cast p1, Ladci;

    .line 63
    .line 64
    check-cast p2, Lacvx;

    .line 65
    .line 66
    invoke-virtual {p0, p1, p2}, Lacwm;->c(Ljava/lang/Object;Lacvx;)Lacvx;

    .line 67
    .line 68
    .line 69
    move-result-object p0

    .line 70
    sget-object p1, Lactx;->a:Lactx;

    .line 71
    .line 72
    check-cast p0, Lafs;

    .line 73
    .line 74
    invoke-virtual {p0, p1}, Lafs;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 75
    .line 76
    .line 77
    move-result-object p0

    .line 78
    :goto_0
    return-object p0
.end method

.method public final b(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 12

    .line 1
    iget v0, p0, Lafs;->$cid:I

    .line 2
    .line 3
    const/4 v6, 0x2

    .line 4
    const/4 v1, 0x1

    .line 5
    if-eqz v0, :cond_e

    .line 6
    .line 7
    if-eq v0, v1, :cond_b

    .line 8
    .line 9
    const/16 v2, 0xa

    .line 10
    .line 11
    if-eq v0, v6, :cond_4

    .line 12
    .line 13
    sget-object v0, Lacwf;->a:Lacwf;

    .line 14
    .line 15
    iget v3, p0, Lafs;->b:I

    .line 16
    .line 17
    const-string v4, "await(...)"

    .line 18
    .line 19
    if-eqz v3, :cond_1

    .line 20
    .line 21
    if-eq v3, v1, :cond_0

    .line 22
    .line 23
    iget-object v1, p0, Lafs;->a:Ljava/lang/Object;

    .line 24
    .line 25
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 26
    .line 27
    .line 28
    move-object v2, p1

    .line 29
    goto/16 :goto_3

    .line 30
    .line 31
    :cond_0
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 32
    .line 33
    .line 34
    move-object v1, p1

    .line 35
    goto :goto_0

    .line 36
    :cond_1
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 37
    .line 38
    .line 39
    iget-object v3, p0, Lafs;->c:Ljava/lang/Object;

    .line 40
    .line 41
    iget-object v7, p0, Lafs;->d:Ljava/lang/Object;

    .line 42
    .line 43
    iget-object v8, p0, Lafs;->e:Ljava/lang/Object;

    .line 44
    .line 45
    check-cast v3, Lsup;

    .line 46
    .line 47
    iget-object v3, v3, Lsup;->a:Lsuc;

    .line 48
    .line 49
    check-cast v8, Lssy;

    .line 50
    .line 51
    check-cast v7, Ljava/lang/String;

    .line 52
    .line 53
    invoke-interface {v3, v7, v8}, Lsuc;->b(Ljava/lang/String;Lssy;)Lycb;

    .line 54
    .line 55
    .line 56
    move-result-object v3

    .line 57
    iput v1, p0, Lafs;->b:I

    .line 58
    .line 59
    invoke-static {v3, p0}, Lacyz;->q(Lycb;Lacvx;)Ljava/lang/Object;

    .line 60
    .line 61
    .line 62
    move-result-object v1

    .line 63
    if-eq v1, v0, :cond_16

    .line 64
    .line 65
    :goto_0
    invoke-static {v1, v4}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 66
    .line 67
    .line 68
    check-cast v1, Ljava/util/List;

    .line 69
    .line 70
    invoke-interface {v1}, Ljava/util/Collection;->isEmpty()Z

    .line 71
    .line 72
    .line 73
    move-result v3

    .line 74
    if-eqz v3, :cond_d

    .line 75
    .line 76
    iget-object v1, p0, Lafs;->c:Ljava/lang/Object;

    .line 77
    .line 78
    iget-object v3, p0, Lafs;->d:Ljava/lang/Object;

    .line 79
    .line 80
    iget-object v7, p0, Lafs;->e:Ljava/lang/Object;

    .line 81
    .line 82
    check-cast v1, Lsup;

    .line 83
    .line 84
    iget-object v1, v1, Lsup;->b:Ljava/util/List;

    .line 85
    .line 86
    new-instance v8, Ljava/util/ArrayList;

    .line 87
    .line 88
    invoke-static {v1, v2}, Lzws;->aw(Ljava/lang/Iterable;I)I

    .line 89
    .line 90
    .line 91
    move-result v2

    .line 92
    invoke-direct {v8, v2}, Ljava/util/ArrayList;-><init>(I)V

    .line 93
    .line 94
    .line 95
    invoke-interface {v1}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 96
    .line 97
    .line 98
    move-result-object v1

    .line 99
    :goto_1
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 100
    .line 101
    .line 102
    move-result v2

    .line 103
    if-eqz v2, :cond_2

    .line 104
    .line 105
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 106
    .line 107
    .line 108
    move-result-object v2

    .line 109
    check-cast v2, Lsuc;

    .line 110
    .line 111
    move-object v9, v7

    .line 112
    check-cast v9, Lssy;

    .line 113
    .line 114
    move-object v10, v3

    .line 115
    check-cast v10, Ljava/lang/String;

    .line 116
    .line 117
    invoke-interface {v2, v10, v9}, Lsuc;->b(Ljava/lang/String;Lssy;)Lycb;

    .line 118
    .line 119
    .line 120
    move-result-object v2

    .line 121
    invoke-interface {v8, v2}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 122
    .line 123
    .line 124
    goto :goto_1

    .line 125
    :cond_2
    invoke-interface {v8}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 126
    .line 127
    .line 128
    move-result-object v1

    .line 129
    :goto_2
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 130
    .line 131
    .line 132
    move-result v2

    .line 133
    if-eqz v2, :cond_3

    .line 134
    .line 135
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 136
    .line 137
    .line 138
    move-result-object v2

    .line 139
    const-string v3, "next(...)"

    .line 140
    .line 141
    invoke-static {v2, v3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 142
    .line 143
    .line 144
    check-cast v2, Lycb;

    .line 145
    .line 146
    iput-object v1, p0, Lafs;->a:Ljava/lang/Object;

    .line 147
    .line 148
    iput v6, p0, Lafs;->b:I

    .line 149
    .line 150
    invoke-static {v2, p0}, Lacyz;->q(Lycb;Lacvx;)Ljava/lang/Object;

    .line 151
    .line 152
    .line 153
    move-result-object v2

    .line 154
    if-eq v2, v0, :cond_16

    .line 155
    .line 156
    :goto_3
    invoke-static {v2, v4}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 157
    .line 158
    .line 159
    check-cast v2, Ljava/util/List;

    .line 160
    .line 161
    invoke-interface {v2}, Ljava/util/Collection;->isEmpty()Z

    .line 162
    .line 163
    .line 164
    move-result v3

    .line 165
    if-eqz v3, :cond_14

    .line 166
    .line 167
    goto :goto_2

    .line 168
    :cond_3
    sget-object v0, Lacuo;->a:Lacuo;

    .line 169
    .line 170
    return-object v0

    .line 171
    :cond_4
    sget-object v0, Lacwf;->a:Lacwf;

    .line 172
    .line 173
    iget v3, p0, Lafs;->b:I

    .line 174
    .line 175
    if-eqz v3, :cond_5

    .line 176
    .line 177
    iget-object v2, p0, Lafs;->a:Ljava/lang/Object;

    .line 178
    .line 179
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 180
    .line 181
    .line 182
    if-ne v3, v1, :cond_9

    .line 183
    .line 184
    move-object v1, p1

    .line 185
    goto/16 :goto_6

    .line 186
    .line 187
    :cond_5
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 188
    .line 189
    .line 190
    iget-object v3, p0, Lafs;->d:Ljava/lang/Object;

    .line 191
    .line 192
    iget-object v4, p0, Lafs;->c:Ljava/lang/Object;

    .line 193
    .line 194
    new-instance v7, Ljava/util/ArrayList;

    .line 195
    .line 196
    invoke-direct {v7}, Ljava/util/ArrayList;-><init>()V

    .line 197
    .line 198
    .line 199
    invoke-interface {v3}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 200
    .line 201
    .line 202
    move-result-object v3

    .line 203
    :goto_4
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 204
    .line 205
    .line 206
    move-result v8

    .line 207
    if-eqz v8, :cond_7

    .line 208
    .line 209
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 210
    .line 211
    .line 212
    move-result-object v8

    .line 213
    move-object v9, v8

    .line 214
    check-cast v9, Lgve;

    .line 215
    .line 216
    move-object v10, v4

    .line 217
    check-cast v10, Lkwr;

    .line 218
    .line 219
    iget-object v10, v10, Lkwr;->c:Ljava/util/List;

    .line 220
    .line 221
    iget-object v9, v9, Lgve;->a:Lgvd;

    .line 222
    .line 223
    iget-object v9, v9, Lgvd;->a:Landroid/net/Uri;

    .line 224
    .line 225
    invoke-interface {v10, v9}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 226
    .line 227
    .line 228
    move-result v9

    .line 229
    if-nez v9, :cond_6

    .line 230
    .line 231
    invoke-interface {v7, v8}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 232
    .line 233
    .line 234
    :cond_6
    goto :goto_4

    .line 235
    :cond_7
    new-instance v3, Ljava/util/ArrayList;

    .line 236
    .line 237
    invoke-static {v7, v2}, Lzws;->aw(Ljava/lang/Iterable;I)I

    .line 238
    .line 239
    .line 240
    move-result v2

    .line 241
    invoke-direct {v3, v2}, Ljava/util/ArrayList;-><init>(I)V

    .line 242
    .line 243
    .line 244
    invoke-interface {v7}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 245
    .line 246
    .line 247
    move-result-object v2

    .line 248
    :goto_5
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 249
    .line 250
    .line 251
    move-result v4

    .line 252
    if-eqz v4, :cond_8

    .line 253
    .line 254
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 255
    .line 256
    .line 257
    move-result-object v4

    .line 258
    check-cast v4, Lgve;

    .line 259
    .line 260
    iget-object v4, v4, Lgve;->a:Lgvd;

    .line 261
    .line 262
    iget-object v4, v4, Lgvd;->a:Landroid/net/Uri;

    .line 263
    .line 264
    invoke-interface {v3, v4}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 265
    .line 266
    .line 267
    goto :goto_5

    .line 268
    :cond_8
    invoke-interface {v3}, Ljava/util/Collection;->isEmpty()Z

    .line 269
    .line 270
    .line 271
    move-result v2

    .line 272
    if-nez v2, :cond_a

    .line 273
    .line 274
    iget-object v2, p0, Lafs;->e:Ljava/lang/Object;

    .line 275
    .line 276
    iput-object v3, p0, Lafs;->a:Ljava/lang/Object;

    .line 277
    .line 278
    iput v1, p0, Lafs;->b:I

    .line 279
    .line 280
    new-instance v4, Ljava/lang/StringBuilder;

    .line 281
    .line 282
    invoke-direct {v4}, Ljava/lang/StringBuilder;-><init>()V

    .line 283
    .line 284
    .line 285
    const-string v7, "UPDATE external_image_metadata SET deleted = 1 WHERE uri in ("

    .line 286
    .line 287
    invoke-virtual {v4, v7}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 288
    .line 289
    .line 290
    invoke-interface {v3}, Ljava/util/List;->size()I

    .line 291
    .line 292
    .line 293
    move-result v7

    .line 294
    invoke-static {v4, v7}, Lbow;->g(Ljava/lang/StringBuilder;I)V

    .line 295
    .line 296
    .line 297
    const/16 v7, 0x29

    .line 298
    .line 299
    invoke-virtual {v4, v7}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 300
    .line 301
    .line 302
    invoke-virtual {v4}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 303
    .line 304
    .line 305
    move-result-object v4

    .line 306
    new-instance v7, Lwv;

    .line 307
    .line 308
    check-cast v2, Ljcp;

    .line 309
    .line 310
    iget-object v2, v2, Ljcp;->e:Lguw;

    .line 311
    .line 312
    const/4 v8, 0x4

    .line 313
    invoke-direct {v7, v2, v4, v3, v8}, Lwv;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 314
    .line 315
    .line 316
    iget-object v2, v2, Lguw;->a:Lcig;

    .line 317
    .line 318
    const/4 v4, 0x0

    .line 319
    invoke-static {v2, v4, v1, v7, p0}, Lcii;->m(Lcig;ZZLacxs;Lacvx;)Ljava/lang/Object;

    .line 320
    .line 321
    .line 322
    move-result-object v1

    .line 323
    if-eq v1, v0, :cond_16

    .line 324
    .line 325
    move-object v2, v3

    .line 326
    :goto_6
    check-cast v1, Ljava/lang/Number;

    .line 327
    .line 328
    invoke-virtual {v1}, Ljava/lang/Number;->intValue()I

    .line 329
    .line 330
    .line 331
    iget-object v1, p0, Lafs;->e:Ljava/lang/Object;

    .line 332
    .line 333
    sget-object v3, Lcom/google/android/apps/inputmethod/libs/expression/image/storage/ImageFileCleanupWorker;->d:Lgqi;

    .line 334
    .line 335
    iput-object v2, p0, Lafs;->a:Ljava/lang/Object;

    .line 336
    .line 337
    iput v6, p0, Lafs;->b:I

    .line 338
    .line 339
    check-cast v1, Ljcp;

    .line 340
    .line 341
    iget-object v1, v1, Ljcp;->b:Landroid/content/Context;

    .line 342
    .line 343
    invoke-virtual {v3, v1, p0}, Lgqi;->l(Landroid/content/Context;Lacvx;)Ljava/lang/Object;

    .line 344
    .line 345
    .line 346
    move-result-object v1

    .line 347
    if-eq v1, v0, :cond_16

    .line 348
    .line 349
    :cond_9
    invoke-interface {v2}, Ljava/util/List;->size()I

    .line 350
    .line 351
    .line 352
    :cond_a
    sget-object v0, Lactx;->a:Lactx;

    .line 353
    .line 354
    return-object v0

    .line 355
    :cond_b
    sget-object v0, Lacwf;->a:Lacwf;

    .line 356
    .line 357
    iget v2, p0, Lafs;->b:I

    .line 358
    .line 359
    if-eqz v2, :cond_c

    .line 360
    .line 361
    iget-object v1, p0, Lafs;->a:Ljava/lang/Object;

    .line 362
    .line 363
    :try_start_0
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V
    :try_end_0
    .catch Ljava/util/concurrent/CancellationException; {:try_start_0 .. :try_end_0} :catch_0

    .line 364
    .line 365
    .line 366
    move-object v0, p1

    .line 367
    return-object v0

    .line 368
    :catch_0
    move-exception v0

    .line 369
    goto :goto_7

    .line 370
    :cond_c
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 371
    .line 372
    .line 373
    iget-object v2, p0, Lafs;->e:Ljava/lang/Object;

    .line 374
    .line 375
    iget-object v3, p0, Lafs;->d:Ljava/lang/Object;

    .line 376
    .line 377
    iget-object v4, p0, Lafs;->c:Ljava/lang/Object;

    .line 378
    .line 379
    check-cast v2, Luz;

    .line 380
    .line 381
    invoke-virtual {v2}, Luz;->a()Lxg;

    .line 382
    .line 383
    .line 384
    move-result-object v2

    .line 385
    check-cast v4, Lwt;

    .line 386
    .line 387
    invoke-interface {v2, v3, v4}, Lwu;->e(Ljava/util/List;Lwt;)Ladco;

    .line 388
    .line 389
    .line 390
    move-result-object v2

    .line 391
    :try_start_1
    iput-object v2, p0, Lafs;->a:Ljava/lang/Object;

    .line 392
    .line 393
    iput v1, p0, Lafs;->b:I

    .line 394
    .line 395
    move-object v1, v2

    .line 396
    check-cast v1, Ladef;

    .line 397
    .line 398
    invoke-virtual {v1, p0}, Ladef;->C(Lacvx;)Ljava/lang/Object;

    .line 399
    .line 400
    .line 401
    move-result-object v1
    :try_end_1
    .catch Ljava/util/concurrent/CancellationException; {:try_start_1 .. :try_end_1} :catch_1

    .line 402
    if-eq v1, v0, :cond_16

    .line 403
    .line 404
    :cond_d
    move-object v0, v1

    .line 405
    return-object v0

    .line 406
    :catch_1
    move-exception v0

    .line 407
    move-object v1, v2

    .line 408
    :goto_7
    invoke-interface {v1, v0}, Ladco;->t(Ljava/util/concurrent/CancellationException;)V

    .line 409
    .line 410
    .line 411
    throw v0

    .line 412
    :cond_e
    sget-object v7, Lacwf;->a:Lacwf;

    .line 413
    .line 414
    iget v0, p0, Lafs;->b:I

    .line 415
    .line 416
    const/16 v8, 0x21

    .line 417
    .line 418
    const-string v9, "Failed to open "

    .line 419
    .line 420
    const-string v10, "CXCP"

    .line 421
    .line 422
    const/4 v11, 0x0

    .line 423
    if-eqz v0, :cond_10

    .line 424
    .line 425
    if-eq v0, v1, :cond_f

    .line 426
    .line 427
    iget-object v0, p0, Lafs;->a:Ljava/lang/Object;

    .line 428
    .line 429
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 430
    .line 431
    .line 432
    move-object v1, p1

    .line 433
    goto :goto_9

    .line 434
    :cond_f
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 435
    .line 436
    .line 437
    move-object v0, p1

    .line 438
    goto :goto_8

    .line 439
    :cond_10
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 440
    .line 441
    .line 442
    iget-object v0, p0, Lafs;->c:Ljava/lang/Object;

    .line 443
    .line 444
    iget-object v2, p0, Lafs;->d:Ljava/lang/Object;

    .line 445
    .line 446
    move-object v3, v2

    .line 447
    iget-object v2, p0, Lafs;->e:Ljava/lang/Object;

    .line 448
    .line 449
    iput v1, p0, Lafs;->b:I

    .line 450
    .line 451
    move-object v1, v3

    .line 452
    new-instance v3, Lpl;

    .line 453
    .line 454
    const/16 v4, 0x8

    .line 455
    .line 456
    invoke-direct {v3, v4}, Lpl;-><init>(I)V

    .line 457
    .line 458
    .line 459
    new-instance v4, Ladby;

    .line 460
    .line 461
    invoke-direct {v4}, Ladby;-><init>()V

    .line 462
    .line 463
    .line 464
    check-cast v1, Ljava/lang/String;

    .line 465
    .line 466
    check-cast v0, Lafu;

    .line 467
    .line 468
    move-object v5, p0

    .line 469
    invoke-virtual/range {v0 .. v5}, Lafu;->a(Ljava/lang/String;Ladm;Lacxs;Ladco;Lacvx;)Ljava/lang/Object;

    .line 470
    .line 471
    .line 472
    move-result-object v0

    .line 473
    if-eq v0, v7, :cond_12

    .line 474
    .line 475
    :goto_8
    check-cast v0, Lafm;

    .line 476
    .line 477
    iget-object v0, v0, Lafm;->a:Laby;

    .line 478
    .line 479
    if-nez v0, :cond_11

    .line 480
    .line 481
    iget-object v0, p0, Lafs;->d:Ljava/lang/Object;

    .line 482
    .line 483
    new-instance v1, Ljava/lang/StringBuilder;

    .line 484
    .line 485
    invoke-direct {v1, v9}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 486
    .line 487
    .line 488
    check-cast v0, Ljava/lang/String;

    .line 489
    .line 490
    invoke-static {v0}, Laju;->a(Ljava/lang/String;)Ljava/lang/String;

    .line 491
    .line 492
    .line 493
    move-result-object v0

    .line 494
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 495
    .line 496
    .line 497
    invoke-virtual {v1, v8}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 498
    .line 499
    .line 500
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 501
    .line 502
    .line 503
    move-result-object v0

    .line 504
    invoke-static {v10, v0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 505
    .line 506
    .line 507
    new-instance v0, Lack;

    .line 508
    .line 509
    invoke-direct {v0, v11, v11}, Lack;-><init>(Laek;Laby;)V

    .line 510
    .line 511
    .line 512
    goto :goto_a

    .line 513
    :cond_11
    new-instance v1, Labx;

    .line 514
    .line 515
    const/4 v2, 0x3

    .line 516
    invoke-direct {v1, v11, v2, v11}, Labx;-><init>(Lacvx;I[S)V

    .line 517
    .line 518
    .line 519
    iput-object v0, p0, Lafs;->a:Ljava/lang/Object;

    .line 520
    .line 521
    iput v6, p0, Lafs;->b:I

    .line 522
    .line 523
    iget-object v2, v0, Laby;->c:Ladjd;

    .line 524
    .line 525
    invoke-static {v2, v1, p0}, Lacyo;->aG(Ladhd;Lacxw;Lacvx;)Ljava/lang/Object;

    .line 526
    .line 527
    .line 528
    move-result-object v1

    .line 529
    if-ne v1, v7, :cond_13

    .line 530
    .line 531
    :cond_12
    move-object v0, v7

    .line 532
    goto :goto_a

    .line 533
    :cond_13
    :goto_9
    check-cast v1, Lagq;

    .line 534
    .line 535
    instance-of v2, v1, Laeo;

    .line 536
    .line 537
    iget-object v3, p0, Lafs;->d:Ljava/lang/Object;

    .line 538
    .line 539
    if-eqz v2, :cond_15

    .line 540
    .line 541
    check-cast v3, Ljava/lang/String;

    .line 542
    .line 543
    invoke-static {v3}, Laju;->a(Ljava/lang/String;)Ljava/lang/String;

    .line 544
    .line 545
    .line 546
    move-result-object v2

    .line 547
    const-string v3, " opened successfully."

    .line 548
    .line 549
    invoke-virtual {v2, v3}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 550
    .line 551
    .line 552
    move-result-object v2

    .line 553
    invoke-static {v10, v2}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I

    .line 554
    .line 555
    .line 556
    new-instance v2, Lack;

    .line 557
    .line 558
    check-cast v1, Laeo;

    .line 559
    .line 560
    iget-object v1, v1, Laeo;->a:Laek;

    .line 561
    .line 562
    check-cast v0, Laby;

    .line 563
    .line 564
    invoke-direct {v2, v1, v0}, Lack;-><init>(Laek;Laby;)V

    .line 565
    .line 566
    .line 567
    :cond_14
    move-object v0, v2

    .line 568
    goto :goto_a

    .line 569
    :cond_15
    new-instance v0, Ljava/lang/StringBuilder;

    .line 570
    .line 571
    invoke-direct {v0, v9}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 572
    .line 573
    .line 574
    check-cast v3, Ljava/lang/String;

    .line 575
    .line 576
    invoke-static {v3}, Laju;->a(Ljava/lang/String;)Ljava/lang/String;

    .line 577
    .line 578
    .line 579
    move-result-object v1

    .line 580
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 581
    .line 582
    .line 583
    invoke-virtual {v0, v8}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 584
    .line 585
    .line 586
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 587
    .line 588
    .line 589
    move-result-object v0

    .line 590
    invoke-static {v10, v0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 591
    .line 592
    .line 593
    new-instance v0, Lack;

    .line 594
    .line 595
    invoke-direct {v0, v11, v11}, Lack;-><init>(Laek;Laby;)V

    .line 596
    .line 597
    .line 598
    :cond_16
    :goto_a
    return-object v0
.end method

.method public final c(Ljava/lang/Object;Lacvx;)Lacvx;
    .locals 7

    .line 1
    iget p1, p0, Lafs;->$cid:I

    .line 2
    .line 3
    if-eqz p1, :cond_2

    .line 4
    .line 5
    const/4 v0, 0x1

    .line 6
    if-eq p1, v0, :cond_1

    .line 7
    .line 8
    const/4 v0, 0x2

    .line 9
    if-eq p1, v0, :cond_0

    .line 10
    .line 11
    iget-object p1, p0, Lafs;->c:Ljava/lang/Object;

    .line 12
    .line 13
    iget-object v0, p0, Lafs;->d:Ljava/lang/Object;

    .line 14
    .line 15
    iget-object p0, p0, Lafs;->e:Ljava/lang/Object;

    .line 16
    .line 17
    new-instance v1, Lafs;

    .line 18
    .line 19
    move-object v4, p0

    .line 20
    check-cast v4, Lssy;

    .line 21
    .line 22
    move-object v3, v0

    .line 23
    check-cast v3, Ljava/lang/String;

    .line 24
    .line 25
    move-object v2, p1

    .line 26
    check-cast v2, Lsup;

    .line 27
    .line 28
    const/4 v6, 0x3

    .line 29
    move-object v5, p2

    .line 30
    invoke-direct/range {v1 .. v6}, Lafs;-><init>(Lsup;Ljava/lang/String;Lssy;Lacvx;I)V

    .line 31
    .line 32
    .line 33
    goto :goto_1

    .line 34
    :cond_0
    move-object v4, p2

    .line 35
    new-instance v0, Lafs;

    .line 36
    .line 37
    iget-object v1, p0, Lafs;->d:Ljava/lang/Object;

    .line 38
    .line 39
    iget-object p1, p0, Lafs;->e:Ljava/lang/Object;

    .line 40
    .line 41
    iget-object p0, p0, Lafs;->c:Ljava/lang/Object;

    .line 42
    .line 43
    move-object v3, p0

    .line 44
    check-cast v3, Lkwr;

    .line 45
    .line 46
    move-object v2, p1

    .line 47
    check-cast v2, Ljcp;

    .line 48
    .line 49
    const/4 v5, 0x2

    .line 50
    invoke-direct/range {v0 .. v5}, Lafs;-><init>(Ljava/util/List;Ljcp;Lkwr;Lacvx;I)V

    .line 51
    .line 52
    .line 53
    goto :goto_0

    .line 54
    :cond_1
    move-object v4, p2

    .line 55
    iget-object p1, p0, Lafs;->e:Ljava/lang/Object;

    .line 56
    .line 57
    iget-object v3, p0, Lafs;->d:Ljava/lang/Object;

    .line 58
    .line 59
    iget-object p0, p0, Lafs;->c:Ljava/lang/Object;

    .line 60
    .line 61
    new-instance v0, Lafs;

    .line 62
    .line 63
    check-cast p0, Lwt;

    .line 64
    .line 65
    move-object v1, p1

    .line 66
    check-cast v1, Luz;

    .line 67
    .line 68
    const/4 v5, 0x1

    .line 69
    move-object v2, v4

    .line 70
    move-object v4, p0

    .line 71
    invoke-direct/range {v0 .. v5}, Lafs;-><init>(Luz;Lacvx;Ljava/util/List;Lwt;I)V

    .line 72
    .line 73
    .line 74
    goto :goto_0

    .line 75
    :cond_2
    move-object v4, p2

    .line 76
    iget-object p1, p0, Lafs;->c:Ljava/lang/Object;

    .line 77
    .line 78
    iget-object p2, p0, Lafs;->d:Ljava/lang/Object;

    .line 79
    .line 80
    iget-object v3, p0, Lafs;->e:Ljava/lang/Object;

    .line 81
    .line 82
    new-instance v0, Lafs;

    .line 83
    .line 84
    move-object v2, p2

    .line 85
    check-cast v2, Ljava/lang/String;

    .line 86
    .line 87
    move-object v1, p1

    .line 88
    check-cast v1, Lafu;

    .line 89
    .line 90
    const/4 v5, 0x0

    .line 91
    invoke-direct/range {v0 .. v5}, Lafs;-><init>(Lafu;Ljava/lang/String;Ladm;Lacvx;I)V

    .line 92
    .line 93
    .line 94
    :goto_0
    move-object v1, v0

    .line 95
    :goto_1
    return-object v1
.end method
