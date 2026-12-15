.class public final synthetic Lvos;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lyah;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Lvos;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lvos;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)Lycb;
    .locals 6

    .line 1
    iget v0, p0, Lvos;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_15

    .line 4
    .line 5
    const/4 v1, 0x0

    .line 6
    const/4 v2, 0x1

    .line 7
    if-eq v0, v2, :cond_14

    .line 8
    .line 9
    const/4 v2, 0x2

    .line 10
    if-eq v0, v2, :cond_13

    .line 11
    .line 12
    const/4 v2, 0x3

    .line 13
    if-eq v0, v2, :cond_12

    .line 14
    .line 15
    const/4 v2, 0x4

    .line 16
    if-eq v0, v2, :cond_11

    .line 17
    .line 18
    const/4 v2, 0x5

    .line 19
    const/4 v3, 0x0

    .line 20
    if-eq v0, v2, :cond_1

    .line 21
    .line 22
    check-cast p1, Lepi;

    .line 23
    .line 24
    if-eqz p1, :cond_0

    .line 25
    .line 26
    iget-object p0, p0, Lvos;->a:Ljava/lang/Object;

    .line 27
    .line 28
    check-cast p0, Laasx;

    .line 29
    .line 30
    iget-object p0, p0, Laasx;->b:Lepa;

    .line 31
    .line 32
    invoke-interface {p0, p1}, Lepa;->c(Lepi;)Lycb;

    .line 33
    .line 34
    .line 35
    move-result-object p0

    .line 36
    return-object p0

    .line 37
    :cond_0
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 38
    .line 39
    .line 40
    move-result-object p0

    .line 41
    invoke-static {p0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 42
    .line 43
    .line 44
    move-result-object p0

    .line 45
    return-object p0

    .line 46
    :cond_1
    check-cast p1, Ljava/lang/Throwable;

    .line 47
    .line 48
    sget v0, Laasx;->g:I

    .line 49
    .line 50
    if-nez p1, :cond_2

    .line 51
    .line 52
    new-instance p1, Lzxv;

    .line 53
    .line 54
    const-string v0, "Root cause is null"

    .line 55
    .line 56
    invoke-direct {p1, v0, v1, v3}, Lzxv;-><init>(Ljava/lang/String;Ljava/lang/Throwable;I)V

    .line 57
    .line 58
    .line 59
    goto/16 :goto_4

    .line 60
    .line 61
    :cond_2
    new-instance v0, Ljava/util/ArrayList;

    .line 62
    .line 63
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 64
    .line 65
    .line 66
    move-object v1, p1

    .line 67
    :goto_0
    if-eqz v1, :cond_3

    .line 68
    .line 69
    invoke-interface {v0, v1}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 70
    .line 71
    .line 72
    move-result v2

    .line 73
    if-nez v2, :cond_3

    .line 74
    .line 75
    invoke-interface {v0, v1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 76
    .line 77
    .line 78
    invoke-virtual {v1}, Ljava/lang/Throwable;->getCause()Ljava/lang/Throwable;

    .line 79
    .line 80
    .line 81
    move-result-object v1

    .line 82
    goto :goto_0

    .line 83
    :cond_3
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 84
    .line 85
    .line 86
    move-result v1

    .line 87
    move v2, v3

    .line 88
    :goto_1
    if-ge v2, v1, :cond_d

    .line 89
    .line 90
    invoke-interface {v0, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 91
    .line 92
    .line 93
    move-result-object v4

    .line 94
    check-cast v4, Ljava/lang/Throwable;

    .line 95
    .line 96
    instance-of v5, v4, Lzxv;

    .line 97
    .line 98
    if-eqz v5, :cond_4

    .line 99
    .line 100
    move-object p1, v4

    .line 101
    check-cast p1, Lzxv;

    .line 102
    .line 103
    goto/16 :goto_4

    .line 104
    .line 105
    :cond_4
    instance-of v5, v4, Lepg;

    .line 106
    .line 107
    if-eqz v5, :cond_6

    .line 108
    .line 109
    check-cast v4, Lepg;

    .line 110
    .line 111
    iget v5, v4, Lepg;->b:I

    .line 112
    .line 113
    if-eqz v5, :cond_5

    .line 114
    .line 115
    if-eqz v5, :cond_5

    .line 116
    .line 117
    move v3, v5

    .line 118
    goto :goto_2

    .line 119
    :cond_5
    invoke-virtual {v4}, Lepg;->getCause()Ljava/lang/Throwable;

    .line 120
    .line 121
    .line 122
    move-result-object v5

    .line 123
    if-nez v5, :cond_b

    .line 124
    .line 125
    :goto_2
    new-instance p1, Lzxv;

    .line 126
    .line 127
    invoke-virtual {v4}, Lepg;->a()V

    .line 128
    .line 129
    .line 130
    iget v0, v4, Lepg;->a:I

    .line 131
    .line 132
    invoke-direct {p1, v4, v3, v3, v0}, Lzxv;-><init>(Ljava/lang/Throwable;III)V

    .line 133
    .line 134
    .line 135
    goto/16 :goto_4

    .line 136
    .line 137
    :cond_6
    instance-of v5, v4, Ljava/util/concurrent/CancellationException;

    .line 138
    .line 139
    if-eqz v5, :cond_7

    .line 140
    .line 141
    new-instance p1, Lzxv;

    .line 142
    .line 143
    invoke-virtual {v4}, Ljava/lang/Throwable;->getMessage()Ljava/lang/String;

    .line 144
    .line 145
    .line 146
    move-result-object v0

    .line 147
    invoke-static {v0}, Lwcs;->bF(Ljava/lang/String;)Ljava/lang/String;

    .line 148
    .line 149
    .line 150
    move-result-object v0

    .line 151
    const/4 v1, 0x7

    .line 152
    invoke-direct {p1, v0, v4, v1}, Lzxv;-><init>(Ljava/lang/String;Ljava/lang/Throwable;I)V

    .line 153
    .line 154
    .line 155
    goto/16 :goto_4

    .line 156
    .line 157
    :cond_7
    instance-of v5, v4, Ljava/lang/OutOfMemoryError;

    .line 158
    .line 159
    if-eqz v5, :cond_8

    .line 160
    .line 161
    new-instance p1, Lzxv;

    .line 162
    .line 163
    const/16 v0, -0x6c

    .line 164
    .line 165
    invoke-direct {p1, v4, v0}, Lzxv;-><init>(Ljava/lang/Throwable;I)V

    .line 166
    .line 167
    .line 168
    goto :goto_4

    .line 169
    :cond_8
    instance-of v5, v4, Ljava/lang/IndexOutOfBoundsException;

    .line 170
    .line 171
    if-eqz v5, :cond_9

    .line 172
    .line 173
    new-instance p1, Lzxv;

    .line 174
    .line 175
    const/16 v0, -0x6f

    .line 176
    .line 177
    invoke-direct {p1, v4, v0}, Lzxv;-><init>(Ljava/lang/Throwable;I)V

    .line 178
    .line 179
    .line 180
    goto :goto_4

    .line 181
    :cond_9
    instance-of v5, v4, Landroid/os/TransactionTooLargeException;

    .line 182
    .line 183
    if-eqz v5, :cond_a

    .line 184
    .line 185
    new-instance p1, Lzxv;

    .line 186
    .line 187
    const/16 v0, -0x6d

    .line 188
    .line 189
    invoke-direct {p1, v4, v0}, Lzxv;-><init>(Ljava/lang/Throwable;I)V

    .line 190
    .line 191
    .line 192
    goto :goto_4

    .line 193
    :cond_a
    instance-of v5, v4, Ljava/lang/IllegalArgumentException;

    .line 194
    .line 195
    if-nez v5, :cond_c

    .line 196
    .line 197
    instance-of v5, v4, Ljava/lang/NullPointerException;

    .line 198
    .line 199
    if-nez v5, :cond_c

    .line 200
    .line 201
    :cond_b
    add-int/lit8 v2, v2, 0x1

    .line 202
    .line 203
    goto :goto_1

    .line 204
    :cond_c
    new-instance p1, Lzxv;

    .line 205
    .line 206
    const/16 v0, -0x6e

    .line 207
    .line 208
    invoke-direct {p1, v4, v0}, Lzxv;-><init>(Ljava/lang/Throwable;I)V

    .line 209
    .line 210
    .line 211
    goto :goto_4

    .line 212
    :cond_d
    invoke-interface {v0}, Ljava/util/List;->isEmpty()Z

    .line 213
    .line 214
    .line 215
    move-result v1

    .line 216
    if-nez v1, :cond_e

    .line 217
    .line 218
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 219
    .line 220
    .line 221
    move-result p1

    .line 222
    add-int/lit8 p1, p1, -0x1

    .line 223
    .line 224
    invoke-interface {v0, p1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 225
    .line 226
    .line 227
    move-result-object p1

    .line 228
    check-cast p1, Ljava/lang/Throwable;

    .line 229
    .line 230
    :cond_e
    if-eqz p1, :cond_10

    .line 231
    .line 232
    invoke-virtual {p1}, Ljava/lang/Throwable;->getMessage()Ljava/lang/String;

    .line 233
    .line 234
    .line 235
    move-result-object v0

    .line 236
    invoke-static {v0}, Lwcs;->bG(Ljava/lang/String;)Z

    .line 237
    .line 238
    .line 239
    move-result v0

    .line 240
    if-nez v0, :cond_f

    .line 241
    .line 242
    invoke-virtual {p1}, Ljava/lang/Throwable;->getMessage()Ljava/lang/String;

    .line 243
    .line 244
    .line 245
    move-result-object v0

    .line 246
    goto :goto_3

    .line 247
    :cond_f
    invoke-virtual {p1}, Ljava/lang/Throwable;->toString()Ljava/lang/String;

    .line 248
    .line 249
    .line 250
    move-result-object v0

    .line 251
    goto :goto_3

    .line 252
    :cond_10
    const-string v0, "Unknown root cause"

    .line 253
    .line 254
    :goto_3
    new-instance v1, Lzxv;

    .line 255
    .line 256
    invoke-direct {v1, v0, p1, v3}, Lzxv;-><init>(Ljava/lang/String;Ljava/lang/Throwable;I)V

    .line 257
    .line 258
    .line 259
    move-object p1, v1

    .line 260
    :goto_4
    iget-object p0, p0, Lvos;->a:Ljava/lang/Object;

    .line 261
    .line 262
    invoke-interface {p0, p1}, Laasw;->a(Lzxv;)V

    .line 263
    .line 264
    .line 265
    invoke-static {p1}, Lxku;->ah(Ljava/lang/Throwable;)Lycb;

    .line 266
    .line 267
    .line 268
    move-result-object p0

    .line 269
    goto :goto_5

    .line 270
    :cond_11
    check-cast p1, Ljava/io/IOException;

    .line 271
    .line 272
    iget-object p0, p0, Lvos;->a:Ljava/lang/Object;

    .line 273
    .line 274
    move-object v0, p0

    .line 275
    check-cast v0, Ljava/io/IOException;

    .line 276
    .line 277
    invoke-virtual {v0, p1}, Ljava/io/IOException;->addSuppressed(Ljava/lang/Throwable;)V

    .line 278
    .line 279
    .line 280
    check-cast p0, Ljava/lang/Throwable;

    .line 281
    .line 282
    throw p0

    .line 283
    :cond_12
    iget-object p0, p0, Lvos;->a:Ljava/lang/Object;

    .line 284
    .line 285
    check-cast p0, Lvow;

    .line 286
    .line 287
    iget-object p0, p0, Lvow;->e:Lvou;

    .line 288
    .line 289
    invoke-virtual {p0}, Lvou;->a()Lycb;

    .line 290
    .line 291
    .line 292
    move-result-object p0

    .line 293
    goto :goto_5

    .line 294
    :cond_13
    check-cast p1, Ljava/lang/Void;

    .line 295
    .line 296
    iget-object p0, p0, Lvos;->a:Ljava/lang/Object;

    .line 297
    .line 298
    check-cast p0, Lvou;

    .line 299
    .line 300
    iget-object p1, p0, Lvou;->b:Lycb;

    .line 301
    .line 302
    invoke-static {p1}, Lxku;->as(Ljava/util/concurrent/Future;)Ljava/lang/Object;

    .line 303
    .line 304
    .line 305
    move-result-object p1

    .line 306
    check-cast p1, Landroid/net/Uri;

    .line 307
    .line 308
    invoke-virtual {p0, p1}, Lvou;->b(Landroid/net/Uri;)Ljava/lang/Object;

    .line 309
    .line 310
    .line 311
    move-result-object p0

    .line 312
    invoke-static {p0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 313
    .line 314
    .line 315
    move-result-object p0

    .line 316
    goto :goto_5

    .line 317
    :cond_14
    check-cast p1, Laayi;

    .line 318
    .line 319
    iget-object p0, p0, Lvos;->a:Ljava/lang/Object;

    .line 320
    .line 321
    new-instance v0, Lcdy;

    .line 322
    .line 323
    check-cast p0, Lvoq;

    .line 324
    .line 325
    iget-object v2, p0, Lvoq;->e:Landroid/content/SharedPreferences;

    .line 326
    .line 327
    invoke-direct {v0, v2, v1}, Lcdy;-><init>(Ljava/lang/Object;[B)V

    .line 328
    .line 329
    .line 330
    iget-object p0, p0, Lvoq;->f:Ladxy;

    .line 331
    .line 332
    iget-object p0, p0, Ladxy;->a:Ljava/lang/Object;

    .line 333
    .line 334
    invoke-interface {p0, v0, p1}, Lvop;->a(Lcdy;Laayi;)Laayi;

    .line 335
    .line 336
    .line 337
    move-result-object p0

    .line 338
    invoke-static {p0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 339
    .line 340
    .line 341
    move-result-object p0

    .line 342
    goto :goto_5

    .line 343
    :cond_15
    iget-object p0, p0, Lvos;->a:Ljava/lang/Object;

    .line 344
    .line 345
    check-cast p0, Lvou;

    .line 346
    .line 347
    iget-object v0, p0, Lvou;->b:Lycb;

    .line 348
    .line 349
    invoke-static {v0}, Lxku;->as(Ljava/util/concurrent/Future;)Ljava/lang/Object;

    .line 350
    .line 351
    .line 352
    move-result-object v0

    .line 353
    check-cast v0, Landroid/net/Uri;

    .line 354
    .line 355
    invoke-virtual {p0, v0, p1}, Lvou;->c(Landroid/net/Uri;Ljava/lang/Object;)V

    .line 356
    .line 357
    .line 358
    sget-object p0, Lybx;->a:Lycb;

    .line 359
    .line 360
    :goto_5
    return-object p0
.end method
