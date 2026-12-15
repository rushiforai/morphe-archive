.class public final synthetic Lunm;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lwqz;


# instance fields
.field private final synthetic $cid:I


# direct methods
.method public synthetic constructor <init>(I)V
    .locals 0

    .line 1
    iput p1, p0, Lunm;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final apply(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 5

    .line 1
    iget p0, p0, Lunm;->$cid:I

    .line 2
    .line 3
    const/4 v0, 0x1

    .line 4
    const/4 v1, 0x0

    .line 5
    packed-switch p0, :pswitch_data_0

    .line 6
    .line 7
    .line 8
    check-cast p1, Lvog;

    .line 9
    .line 10
    invoke-virtual {p1}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 11
    .line 12
    .line 13
    move-result-object p0

    .line 14
    invoke-virtual {p0}, Ljava/lang/Class;->getSimpleName()Ljava/lang/String;

    .line 15
    .line 16
    .line 17
    move-result-object v1

    .line 18
    return-object v1

    .line 19
    :pswitch_0
    check-cast p1, Ljava/util/LinkedHashMap;

    .line 20
    .line 21
    return-object v1

    .line 22
    :pswitch_1
    check-cast p1, Ljava/util/LinkedHashMap;

    .line 23
    .line 24
    return-object v1

    .line 25
    :pswitch_2
    check-cast p1, Ljava/util/LinkedHashMap;

    .line 26
    .line 27
    return-object v1

    .line 28
    :pswitch_3
    check-cast p1, Ljava/util/LinkedHashMap;

    .line 29
    .line 30
    return-object v1

    .line 31
    :pswitch_4
    check-cast p1, Lzvq;

    .line 32
    .line 33
    iget-object p0, p1, Lzvq;->b:Laaxu;

    .line 34
    .line 35
    invoke-interface {p0}, Laaxu;->size()I

    .line 36
    .line 37
    .line 38
    move-result p0

    .line 39
    invoke-static {p0}, Lwcs;->W(I)Ljava/util/LinkedHashMap;

    .line 40
    .line 41
    .line 42
    move-result-object v1

    .line 43
    iget-object p0, p1, Lzvq;->b:Laaxu;

    .line 44
    .line 45
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 46
    .line 47
    .line 48
    move-result-object p0

    .line 49
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 50
    .line 51
    .line 52
    move-result p1

    .line 53
    if-eqz p1, :cond_5

    .line 54
    .line 55
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 56
    .line 57
    .line 58
    move-result-object p1

    .line 59
    check-cast p1, Lzvv;

    .line 60
    .line 61
    iget-object p1, p1, Lzvv;->b:Lzvu;

    .line 62
    .line 63
    if-nez p1, :cond_0

    .line 64
    .line 65
    sget-object p1, Lzvu;->a:Lzvu;

    .line 66
    .line 67
    :cond_0
    iget v2, p1, Lzvu;->d:I

    .line 68
    .line 69
    invoke-static {v2}, La;->au(I)I

    .line 70
    .line 71
    .line 72
    move-result v2

    .line 73
    if-nez v2, :cond_1

    .line 74
    .line 75
    move v2, v0

    .line 76
    :cond_1
    const/4 v3, 0x4

    .line 77
    if-eq v2, v3, :cond_2

    .line 78
    .line 79
    iget-object v2, p1, Lzvu;->c:Ljava/lang/String;

    .line 80
    .line 81
    invoke-virtual {v1, v2, p1}, Ljava/util/LinkedHashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 82
    .line 83
    .line 84
    :cond_2
    goto :goto_0

    .line 85
    :pswitch_5
    check-cast p1, [B

    .line 86
    .line 87
    if-eqz p1, :cond_3

    .line 88
    .line 89
    :try_start_0
    sget-object p0, Lzvq;->a:Lzvq;

    .line 90
    .line 91
    invoke-virtual {p0}, Laaxe;->n()Laawz;

    .line 92
    .line 93
    .line 94
    move-result-object p0

    .line 95
    array-length v0, p1

    .line 96
    sget-object v1, Laawt;->a:Laawt;

    .line 97
    .line 98
    invoke-virtual {p0, p1, v0, v1}, Laawz;->U([BILaawt;)V

    .line 99
    .line 100
    .line 101
    invoke-virtual {p0}, Laawz;->J()Laaxe;

    .line 102
    .line 103
    .line 104
    move-result-object p0

    .line 105
    move-object v1, p0

    .line 106
    check-cast v1, Lzvq;
    :try_end_0
    .catch Laaya; {:try_start_0 .. :try_end_0} :catch_0

    .line 107
    .line 108
    return-object v1

    .line 109
    :catch_0
    move-exception p0

    .line 110
    new-instance p1, Ljava/lang/IllegalArgumentException;

    .line 111
    .line 112
    const-string v0, "Response has protocol buffer issue."

    .line 113
    .line 114
    invoke-direct {p1, v0, p0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 115
    .line 116
    .line 117
    throw p1

    .line 118
    :cond_3
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 119
    .line 120
    const-string p1, "Response content data cannot be empty."

    .line 121
    .line 122
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 123
    .line 124
    .line 125
    throw p0

    .line 126
    :pswitch_6
    check-cast p1, Ljava/lang/Throwable;

    .line 127
    .line 128
    const-string p0, "ExpressiveStickerClient"

    .line 129
    .line 130
    const-string v0, "Fetch failed."

    .line 131
    .line 132
    invoke-static {p0, v0, p1}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 133
    .line 134
    .line 135
    return-object v1

    .line 136
    :pswitch_7
    check-cast p1, Ljava/util/LinkedHashMap;

    .line 137
    .line 138
    new-instance v1, Ljava/util/ArrayList;

    .line 139
    .line 140
    invoke-virtual {p1}, Ljava/util/LinkedHashMap;->values()Ljava/util/Collection;

    .line 141
    .line 142
    .line 143
    move-result-object p0

    .line 144
    invoke-direct {v1, p0}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

    .line 145
    .line 146
    .line 147
    return-object v1

    .line 148
    :pswitch_8
    check-cast p1, Lvdl;

    .line 149
    .line 150
    iget p0, p1, Lvdl;->a:I

    .line 151
    .line 152
    const/16 v1, 0x734a

    .line 153
    .line 154
    if-ne p0, v1, :cond_4

    .line 155
    .line 156
    sget-object p0, Lvea;->a:Lvea;

    .line 157
    .line 158
    invoke-virtual {p0}, Laaxe;->n()Laawz;

    .line 159
    .line 160
    .line 161
    move-result-object p0

    .line 162
    sget-object p1, Lvdx;->b:Lvdx;

    .line 163
    .line 164
    invoke-virtual {p1}, Laaxe;->n()Laawz;

    .line 165
    .line 166
    .line 167
    move-result-object p1

    .line 168
    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    .line 169
    .line 170
    .line 171
    move-result-wide v1

    .line 172
    invoke-virtual {p1}, Laawz;->O()V

    .line 173
    .line 174
    .line 175
    iget-object v3, p1, Laawz;->b:Laaxe;

    .line 176
    .line 177
    check-cast v3, Lvdx;

    .line 178
    .line 179
    iget v4, v3, Lvdx;->c:I

    .line 180
    .line 181
    or-int/lit8 v4, v4, 0x8

    .line 182
    .line 183
    iput v4, v3, Lvdx;->c:I

    .line 184
    .line 185
    iput-wide v1, v3, Lvdx;->g:J

    .line 186
    .line 187
    invoke-virtual {p0}, Laawz;->O()V

    .line 188
    .line 189
    .line 190
    iget-object v1, p0, Laawz;->b:Laaxe;

    .line 191
    .line 192
    check-cast v1, Lvea;

    .line 193
    .line 194
    invoke-virtual {p1}, Laawz;->J()Laaxe;

    .line 195
    .line 196
    .line 197
    move-result-object p1

    .line 198
    check-cast p1, Lvdx;

    .line 199
    .line 200
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 201
    .line 202
    .line 203
    iput-object p1, v1, Lvea;->c:Lvdx;

    .line 204
    .line 205
    iget p1, v1, Lvea;->b:I

    .line 206
    .line 207
    or-int/2addr p1, v0

    .line 208
    iput p1, v1, Lvea;->b:I

    .line 209
    .line 210
    invoke-virtual {p0}, Laawz;->J()Laaxe;

    .line 211
    .line 212
    .line 213
    move-result-object p0

    .line 214
    move-object v1, p0

    .line 215
    check-cast v1, Lvea;

    .line 216
    .line 217
    return-object v1

    .line 218
    :cond_4
    throw p1

    .line 219
    :pswitch_9
    check-cast p1, Lvdj;

    .line 220
    .line 221
    invoke-static {p1}, Lvfu;->b(Lvdj;)Lvfv;

    .line 222
    .line 223
    .line 224
    move-result-object v1

    .line 225
    return-object v1

    .line 226
    :pswitch_a
    check-cast p1, Ljava/lang/Throwable;

    .line 227
    .line 228
    return-object v1

    .line 229
    :pswitch_b
    check-cast p1, Ljava/lang/Void;

    .line 230
    .line 231
    return-object v1

    .line 232
    :pswitch_c
    check-cast p1, Ljava/lang/Exception;

    .line 233
    .line 234
    sget-object v1, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 235
    .line 236
    return-object v1

    .line 237
    :pswitch_d
    check-cast p1, Ljava/io/IOException;

    .line 238
    .line 239
    const-string p0, "AccountRemovedRecv"

    .line 240
    .line 241
    const-string v0, "Failed to remove account snapshot: "

    .line 242
    .line 243
    invoke-static {p0, v0, p1}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 244
    .line 245
    .line 246
    move-result p0

    .line 247
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 248
    .line 249
    .line 250
    move-result-object v1

    .line 251
    goto :goto_1

    .line 252
    :pswitch_e
    check-cast p1, Ljava/lang/String;

    .line 253
    .line 254
    invoke-static {p1}, Lyxc;->j(Ljava/lang/String;)Ljava/lang/Long;

    .line 255
    .line 256
    .line 257
    move-result-object v1

    .line 258
    goto :goto_1

    .line 259
    :pswitch_f
    check-cast p1, Ljava/lang/Throwable;

    .line 260
    .line 261
    const-string p0, "CheckboxChecker"

    .line 262
    .line 263
    const-string v0, "fetching usage reporting opt-in failed"

    .line 264
    .line 265
    invoke-static {p0, v0, p1}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 266
    .line 267
    .line 268
    sget-object v1, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 269
    .line 270
    goto :goto_1

    .line 271
    :pswitch_10
    check-cast p1, Ljava/util/List;

    .line 272
    .line 273
    invoke-static {p1}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 274
    .line 275
    .line 276
    move-result-object v1

    .line 277
    goto :goto_1

    .line 278
    :pswitch_11
    check-cast p1, Ladrm;

    .line 279
    .line 280
    sget-object p0, Ladrh;->a:Ladrh;

    .line 281
    .line 282
    invoke-virtual {p0}, Laaxe;->n()Laawz;

    .line 283
    .line 284
    .line 285
    move-result-object p0

    .line 286
    invoke-virtual {p0}, Laawz;->O()V

    .line 287
    .line 288
    .line 289
    iget-object v1, p0, Laawz;->b:Laaxe;

    .line 290
    .line 291
    check-cast v1, Ladrh;

    .line 292
    .line 293
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 294
    .line 295
    .line 296
    iput-object p1, v1, Ladrh;->d:Ljava/lang/Object;

    .line 297
    .line 298
    const/4 p1, 0x3

    .line 299
    iput p1, v1, Ladrh;->c:I

    .line 300
    .line 301
    sget-object p1, Ladrj;->a:Ladrj;

    .line 302
    .line 303
    invoke-virtual {p1}, Laaxe;->n()Laawz;

    .line 304
    .line 305
    .line 306
    move-result-object p1

    .line 307
    invoke-virtual {p1}, Laawz;->O()V

    .line 308
    .line 309
    .line 310
    iget-object v1, p1, Laawz;->b:Laaxe;

    .line 311
    .line 312
    check-cast v1, Ladrj;

    .line 313
    .line 314
    iget v2, v1, Ladrj;->b:I

    .line 315
    .line 316
    or-int/lit8 v2, v2, 0x2

    .line 317
    .line 318
    iput v2, v1, Ladrj;->b:I

    .line 319
    .line 320
    iput-boolean v0, v1, Ladrj;->c:Z

    .line 321
    .line 322
    invoke-virtual {p1}, Laawz;->J()Laaxe;

    .line 323
    .line 324
    .line 325
    move-result-object p1

    .line 326
    check-cast p1, Ladrj;

    .line 327
    .line 328
    invoke-virtual {p0}, Laawz;->O()V

    .line 329
    .line 330
    .line 331
    iget-object v1, p0, Laawz;->b:Laaxe;

    .line 332
    .line 333
    check-cast v1, Ladrh;

    .line 334
    .line 335
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 336
    .line 337
    .line 338
    iput-object p1, v1, Ladrh;->e:Ladrj;

    .line 339
    .line 340
    iget p1, v1, Ladrh;->b:I

    .line 341
    .line 342
    or-int/2addr p1, v0

    .line 343
    iput p1, v1, Ladrh;->b:I

    .line 344
    .line 345
    invoke-virtual {p0}, Laawz;->J()Laaxe;

    .line 346
    .line 347
    .line 348
    move-result-object p0

    .line 349
    move-object v1, p0

    .line 350
    check-cast v1, Ladrh;

    .line 351
    .line 352
    goto :goto_1

    .line 353
    :pswitch_12
    check-cast p1, Landroid/database/Cursor;

    .line 354
    .line 355
    sget p0, Lumu;->c:I

    .line 356
    .line 357
    invoke-static {p1}, Lwcs;->bA(Ljava/lang/Object;)V

    .line 358
    .line 359
    .line 360
    const/4 p0, 0x0

    .line 361
    invoke-interface {p1, p0}, Landroid/database/Cursor;->getString(I)Ljava/lang/String;

    .line 362
    .line 363
    .line 364
    move-result-object v1

    .line 365
    goto :goto_1

    .line 366
    :pswitch_13
    check-cast p1, Ljava/lang/Throwable;

    .line 367
    .line 368
    invoke-static {p1}, Lunn;->a(Ljava/lang/Throwable;)Lxwy;

    .line 369
    .line 370
    .line 371
    move-result-object v1

    .line 372
    :cond_5
    :goto_1
    return-object v1

    .line 373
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
