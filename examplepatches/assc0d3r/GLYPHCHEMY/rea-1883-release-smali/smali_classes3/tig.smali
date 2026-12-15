.class public final synthetic Ltig;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field public final synthetic a:Ltil;

.field public final synthetic b:Ltii;

.field public final synthetic c:Lvld;


# direct methods
.method public synthetic constructor <init>(Ltil;Ltii;Lvld;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Ltig;->a:Ltil;

    .line 5
    .line 6
    iput-object p2, p0, Ltig;->b:Ltii;

    .line 7
    .line 8
    iput-object p3, p0, Ltig;->c:Lvld;

    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method public final run()V
    .locals 11

    .line 1
    iget-object v0, p0, Ltig;->b:Ltii;

    .line 2
    .line 3
    iget-boolean v1, v0, Ltii;->d:Z

    .line 4
    .line 5
    if-nez v1, :cond_7

    .line 6
    .line 7
    iget-object v1, p0, Ltig;->a:Ltil;

    .line 8
    .line 9
    iget-object v2, v1, Ltil;->z:Ljava/util/concurrent/atomic/AtomicReference;

    .line 10
    .line 11
    invoke-virtual {v2}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    move-result-object v2

    .line 15
    check-cast v2, Ltij;

    .line 16
    .line 17
    sget-object v3, Ltij;->d:Ltij;

    .line 18
    .line 19
    invoke-virtual {v2, v3}, Ltij;->equals(Ljava/lang/Object;)Z

    .line 20
    .line 21
    .line 22
    move-result v2

    .line 23
    const-string v3, "handleFinalRecognition"

    .line 24
    .line 25
    const-string v4, "com/google/android/libraries/inputmethod/voice/smartdictation/service/sbg/SbgAsrRunner"

    .line 26
    .line 27
    const-string v5, "SbgAsrRunner.java"

    .line 28
    .line 29
    if-eqz v2, :cond_6

    .line 30
    .line 31
    iget-object p0, p0, Ltig;->c:Lvld;

    .line 32
    .line 33
    iget-object v2, p0, Lvld;->c:Laaxu;

    .line 34
    .line 35
    invoke-static {v2}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 36
    .line 37
    .line 38
    move-result-object v6

    .line 39
    const/4 v7, 0x2

    .line 40
    invoke-virtual {v1, v6, v7}, Ltil;->h(Lwyx;I)Lwyx;

    .line 41
    .line 42
    .line 43
    move-result-object v6

    .line 44
    invoke-virtual {v6}, Lwyx;->isEmpty()Z

    .line 45
    .line 46
    .line 47
    move-result v8

    .line 48
    const/4 v9, 0x0

    .line 49
    const/4 v10, 0x1

    .line 50
    if-nez v8, :cond_2

    .line 51
    .line 52
    invoke-virtual {v6, v9}, Lwyx;->get(I)Ljava/lang/Object;

    .line 53
    .line 54
    .line 55
    move-result-object v8

    .line 56
    check-cast v8, Ljava/lang/String;

    .line 57
    .line 58
    invoke-virtual {v8}, Ljava/lang/String;->isEmpty()Z

    .line 59
    .line 60
    .line 61
    move-result v8

    .line 62
    if-nez v8, :cond_2

    .line 63
    .line 64
    iget-object v3, v1, Ltil;->u:Lqhw;

    .line 65
    .line 66
    sget-object v4, Lsni;->aG:Lsni;

    .line 67
    .line 68
    new-array v5, v10, [Ljava/lang/Object;

    .line 69
    .line 70
    sget-object v8, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 71
    .line 72
    aput-object v8, v5, v9

    .line 73
    .line 74
    invoke-interface {v3, v4, v5}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 75
    .line 76
    .line 77
    iput v9, v0, Ltii;->i:I

    .line 78
    .line 79
    invoke-virtual {v0}, Ltii;->b()V

    .line 80
    .line 81
    .line 82
    invoke-virtual {v1}, Ltil;->g()Z

    .line 83
    .line 84
    .line 85
    move-result v3

    .line 86
    if-eqz v3, :cond_0

    .line 87
    .line 88
    invoke-virtual {v6, v9}, Lwyx;->get(I)Ljava/lang/Object;

    .line 89
    .line 90
    .line 91
    :cond_0
    sget-object v3, Labib;->a:Labib;

    .line 92
    .line 93
    invoke-virtual {v3}, Laaxe;->n()Laawz;

    .line 94
    .line 95
    .line 96
    move-result-object v3

    .line 97
    invoke-virtual {v6, v9}, Lwyx;->get(I)Ljava/lang/Object;

    .line 98
    .line 99
    .line 100
    move-result-object v4

    .line 101
    check-cast v4, Ljava/lang/String;

    .line 102
    .line 103
    invoke-virtual {v3}, Laawz;->O()V

    .line 104
    .line 105
    .line 106
    iget-object v5, v3, Laawz;->b:Laaxe;

    .line 107
    .line 108
    check-cast v5, Labib;

    .line 109
    .line 110
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 111
    .line 112
    .line 113
    iget v8, v5, Labib;->b:I

    .line 114
    .line 115
    or-int/2addr v8, v10

    .line 116
    iput v8, v5, Labib;->b:I

    .line 117
    .line 118
    iput-object v4, v5, Labib;->c:Ljava/lang/String;

    .line 119
    .line 120
    iget-object v4, p0, Lvld;->b:Ljava/lang/String;

    .line 121
    .line 122
    invoke-virtual {v3}, Laawz;->O()V

    .line 123
    .line 124
    .line 125
    iget-object v5, v3, Laawz;->b:Laaxe;

    .line 126
    .line 127
    check-cast v5, Labib;

    .line 128
    .line 129
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 130
    .line 131
    .line 132
    iget v8, v5, Labib;->b:I

    .line 133
    .line 134
    or-int/lit8 v8, v8, 0x8

    .line 135
    .line 136
    iput v8, v5, Labib;->b:I

    .line 137
    .line 138
    iput-object v4, v5, Labib;->f:Ljava/lang/String;

    .line 139
    .line 140
    invoke-virtual {v3}, Laawz;->O()V

    .line 141
    .line 142
    .line 143
    iget-object v4, v3, Laawz;->b:Laaxe;

    .line 144
    .line 145
    check-cast v4, Labib;

    .line 146
    .line 147
    iget v5, v4, Labib;->b:I

    .line 148
    .line 149
    or-int/2addr v5, v7

    .line 150
    iput v5, v4, Labib;->b:I

    .line 151
    .line 152
    iput-boolean v10, v4, Labib;->d:Z

    .line 153
    .line 154
    invoke-virtual {v1}, Ltil;->f()Z

    .line 155
    .line 156
    .line 157
    move-result v4

    .line 158
    if-eqz v4, :cond_1

    .line 159
    .line 160
    iget-object v4, v1, Ltil;->k:Labso;

    .line 161
    .line 162
    invoke-interface {v4}, Labso;->get()Ljava/lang/Object;

    .line 163
    .line 164
    .line 165
    move-result-object v4

    .line 166
    check-cast v4, Ltgr;

    .line 167
    .line 168
    invoke-static {v2}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 169
    .line 170
    .line 171
    move-result-object v2

    .line 172
    iget-object p0, p0, Lvld;->b:Ljava/lang/String;

    .line 173
    .line 174
    invoke-interface {v4, v2, p0}, Ltgr;->a(Lwyx;Ljava/lang/String;)Labhw;

    .line 175
    .line 176
    .line 177
    move-result-object p0

    .line 178
    invoke-virtual {v3}, Laawz;->O()V

    .line 179
    .line 180
    .line 181
    iget-object v2, v3, Laawz;->b:Laaxe;

    .line 182
    .line 183
    check-cast v2, Labib;

    .line 184
    .line 185
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 186
    .line 187
    .line 188
    iput-object p0, v2, Labib;->i:Labhw;

    .line 189
    .line 190
    iget p0, v2, Labib;->b:I

    .line 191
    .line 192
    or-int/lit8 p0, p0, 0x20

    .line 193
    .line 194
    iput p0, v2, Labib;->b:I

    .line 195
    .line 196
    :cond_1
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    .line 197
    .line 198
    .line 199
    move-result-object p0

    .line 200
    check-cast p0, Labib;

    .line 201
    .line 202
    iget-object v0, v0, Ltii;->m:Lacjv;

    .line 203
    .line 204
    if-eqz v0, :cond_7

    .line 205
    .line 206
    sget-object v2, Lkxw;->a:Lkxw;

    .line 207
    .line 208
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 209
    .line 210
    .line 211
    move-result-object v2

    .line 212
    iget-object v3, v1, Ltil;->L:Labkn;

    .line 213
    .line 214
    invoke-virtual {v2}, Laawz;->O()V

    .line 215
    .line 216
    .line 217
    iget-object v4, v2, Laawz;->b:Laaxe;

    .line 218
    .line 219
    check-cast v4, Lkxw;

    .line 220
    .line 221
    iget v3, v3, Labkn;->f:I

    .line 222
    .line 223
    iput v3, v4, Lkxw;->f:I

    .line 224
    .line 225
    iget v3, v4, Lkxw;->b:I

    .line 226
    .line 227
    or-int/2addr v3, v7

    .line 228
    iput v3, v4, Lkxw;->b:I

    .line 229
    .line 230
    invoke-virtual {v2, p0}, Laawz;->aj(Labib;)V

    .line 231
    .line 232
    .line 233
    invoke-virtual {v2, v6}, Laawz;->ah(Ljava/lang/Iterable;)V

    .line 234
    .line 235
    .line 236
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    .line 237
    .line 238
    .line 239
    move-result-object v2

    .line 240
    check-cast v2, Lkxw;

    .line 241
    .line 242
    invoke-virtual {v0, v2, v10}, Lacjv;->u(Lkxw;Z)V

    .line 243
    .line 244
    .line 245
    iget-object v0, v1, Ltil;->G:Ljava/util/concurrent/atomic/AtomicReference;

    .line 246
    .line 247
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 248
    .line 249
    .line 250
    move-result-object v0

    .line 251
    check-cast v0, Ltli;

    .line 252
    .line 253
    if-eqz v0, :cond_7

    .line 254
    .line 255
    invoke-static {p0}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 256
    .line 257
    .line 258
    move-result-object p0

    .line 259
    const/4 v1, -0x1

    .line 260
    const/4 v2, 0x3

    .line 261
    invoke-virtual {v0, p0, v1, v2}, Ltli;->h(Ljava/util/List;II)V

    .line 262
    .line 263
    .line 264
    goto :goto_1

    .line 265
    :cond_2
    sget-object p0, Ltil;->a:Lxhg;

    .line 266
    .line 267
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 268
    .line 269
    .line 270
    move-result-object p0

    .line 271
    check-cast p0, Lxhd;

    .line 272
    .line 273
    const/16 v2, 0x533

    .line 274
    .line 275
    invoke-interface {p0, v4, v3, v2, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 276
    .line 277
    .line 278
    move-result-object p0

    .line 279
    check-cast p0, Lxhd;

    .line 280
    .line 281
    const-string v2, "#handleFinalRecognition: ignoring empty recognition. [SD]"

    .line 282
    .line 283
    invoke-interface {p0, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 284
    .line 285
    .line 286
    iget p0, v0, Ltii;->i:I

    .line 287
    .line 288
    add-int/2addr p0, v10

    .line 289
    iput p0, v0, Ltii;->i:I

    .line 290
    .line 291
    iget-boolean v2, v0, Ltii;->j:Z

    .line 292
    .line 293
    xor-int/lit8 v3, v2, 0x1

    .line 294
    .line 295
    if-eqz v2, :cond_3

    .line 296
    .line 297
    if-le p0, v10, :cond_5

    .line 298
    .line 299
    :cond_3
    iget-object v4, v1, Ltil;->l:Ltea;

    .line 300
    .line 301
    iget v5, v0, Ltii;->k:I

    .line 302
    .line 303
    if-le v5, v10, :cond_4

    .line 304
    .line 305
    move v5, v10

    .line 306
    goto :goto_0

    .line 307
    :cond_4
    move v5, v9

    .line 308
    :goto_0
    invoke-interface {v4, v5, v3, p0}, Ltea;->C(ZZI)V

    .line 309
    .line 310
    .line 311
    if-nez v2, :cond_5

    .line 312
    .line 313
    iget-object p0, v1, Ltil;->u:Lqhw;

    .line 314
    .line 315
    sget-object v1, Lsni;->aG:Lsni;

    .line 316
    .line 317
    new-array v2, v10, [Ljava/lang/Object;

    .line 318
    .line 319
    sget-object v3, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 320
    .line 321
    aput-object v3, v2, v9

    .line 322
    .line 323
    invoke-interface {p0, v1, v2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 324
    .line 325
    .line 326
    :cond_5
    invoke-virtual {v0}, Ltii;->b()V

    .line 327
    .line 328
    .line 329
    iget-object p0, v0, Ltii;->m:Lacjv;

    .line 330
    .line 331
    if-eqz p0, :cond_7

    .line 332
    .line 333
    sget-object v0, Lsnk;->Z:Lomh;

    .line 334
    .line 335
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 336
    .line 337
    .line 338
    move-result-object v0

    .line 339
    check-cast v0, Ljava/lang/Boolean;

    .line 340
    .line 341
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 342
    .line 343
    .line 344
    move-result v0

    .line 345
    if-eqz v0, :cond_7

    .line 346
    .line 347
    sget-object v0, Lkxw;->a:Lkxw;

    .line 348
    .line 349
    invoke-virtual {p0, v0, v10}, Lacjv;->u(Lkxw;Z)V

    .line 350
    .line 351
    .line 352
    goto :goto_1

    .line 353
    :cond_6
    sget-object p0, Ltil;->a:Lxhg;

    .line 354
    .line 355
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 356
    .line 357
    .line 358
    move-result-object p0

    .line 359
    check-cast p0, Lxhd;

    .line 360
    .line 361
    const/16 v0, 0x52a

    .line 362
    .line 363
    invoke-interface {p0, v4, v3, v0, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 364
    .line 365
    .line 366
    move-result-object p0

    .line 367
    check-cast p0, Lxhd;

    .line 368
    .line 369
    const-string v0, "Ignored recognition result because session is already finished. [SD]"

    .line 370
    .line 371
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 372
    .line 373
    .line 374
    :cond_7
    :goto_1
    return-void
.end method
