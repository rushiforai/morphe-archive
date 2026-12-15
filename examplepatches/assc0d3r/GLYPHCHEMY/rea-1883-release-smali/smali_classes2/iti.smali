.class final Liti;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lybn;


# instance fields
.field final synthetic a:Labna;

.field final synthetic b:Litj;


# direct methods
.method public constructor <init>(Litj;Labna;)V
    .locals 0

    .line 1
    iput-object p2, p0, Liti;->a:Labna;

    .line 2
    .line 3
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Liti;->b:Litj;

    .line 7
    .line 8
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 9
    .line 10
    .line 11
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Throwable;)V
    .locals 7

    .line 1
    sget-object p0, Litj;->a:Lxhg;

    .line 2
    .line 3
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    const/16 v4, 0xf5

    .line 8
    .line 9
    const-string v5, "NgaDataShareClient.java"

    .line 10
    .line 11
    const-string v1, "processInputContextSnapshot(): Task failed. [SDG]"

    .line 12
    .line 13
    const-string v2, "com/google/android/apps/inputmethod/libs/nga/impl/service/NgaDataShareClient$4"

    .line 14
    .line 15
    const-string v3, "onFailure"

    .line 16
    .line 17
    move-object v6, p1

    .line 18
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 19
    .line 20
    .line 21
    return-void
.end method

.method public final bridge synthetic b(Ljava/lang/Object;)V
    .locals 11

    .line 1
    check-cast p1, Ljava/lang/Void;

    .line 2
    .line 3
    sget-object p1, Litj;->a:Lxhg;

    .line 4
    .line 5
    iget-object p1, p0, Liti;->a:Labna;

    .line 6
    .line 7
    sget-object v0, Labna;->c:Labna;

    .line 8
    .line 9
    if-ne p1, v0, :cond_6

    .line 10
    .line 11
    iget-object p0, p0, Liti;->b:Litj;

    .line 12
    .line 13
    iget-object p1, p0, Litj;->b:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 14
    .line 15
    invoke-virtual {p1}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 16
    .line 17
    .line 18
    move-result p1

    .line 19
    if-eqz p1, :cond_6

    .line 20
    .line 21
    sget-object p1, Litj;->a:Lxhg;

    .line 22
    .line 23
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 24
    .line 25
    .line 26
    move-result-object p1

    .line 27
    check-cast p1, Lxhd;

    .line 28
    .line 29
    const-string v0, "sendCorrectionsAndEndSession"

    .line 30
    .line 31
    const/16 v1, 0x1a9

    .line 32
    .line 33
    const-string v2, "com/google/android/apps/inputmethod/libs/nga/impl/service/NgaDataShareClient"

    .line 34
    .line 35
    const-string v3, "NgaDataShareClient.java"

    .line 36
    .line 37
    invoke-interface {p1, v2, v0, v1, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 38
    .line 39
    .line 40
    move-result-object p1

    .line 41
    check-cast p1, Lxhd;

    .line 42
    .line 43
    const-string v0, "endDataPushSession() [SDG]"

    .line 44
    .line 45
    invoke-interface {p1, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 46
    .line 47
    .line 48
    iget-object p1, p0, Litj;->j:Labso;

    .line 49
    .line 50
    invoke-interface {p1}, Labso;->get()Ljava/lang/Object;

    .line 51
    .line 52
    .line 53
    move-result-object p1

    .line 54
    check-cast p1, Lcom/google/android/apps/inputmethod/libs/nga/impl/corrections/CorrectionsControllerNative;

    .line 55
    .line 56
    sget-object p1, Lcom/google/android/apps/inputmethod/libs/nga/impl/corrections/CorrectionsControllerNative;->b:Lwsj;

    .line 57
    .line 58
    invoke-interface {p1}, Lwsj;->get()Ljava/lang/Object;

    .line 59
    .line 60
    .line 61
    move-result-object p1

    .line 62
    check-cast p1, Ljava/lang/Boolean;

    .line 63
    .line 64
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 65
    .line 66
    .line 67
    move-result p1

    .line 68
    if-nez p1, :cond_0

    .line 69
    .line 70
    sget-object p1, Lxed;->a:Lwyx;

    .line 71
    .line 72
    goto :goto_1

    .line 73
    :cond_0
    invoke-static {}, Lcom/google/android/apps/inputmethod/libs/nga/impl/corrections/CorrectionsControllerNative;->nativeGetNewlyLearnedCorrections()[B

    .line 74
    .line 75
    .line 76
    move-result-object p1

    .line 77
    if-eqz p1, :cond_1

    .line 78
    .line 79
    array-length v0, p1

    .line 80
    if-eqz v0, :cond_1

    .line 81
    .line 82
    :try_start_0
    invoke-static {}, Laawt;->a()Laawt;

    .line 83
    .line 84
    .line 85
    move-result-object v0

    .line 86
    sget-object v1, Labmx;->a:Labmx;

    .line 87
    .line 88
    invoke-static {v1, p1, v0}, Laaxe;->x(Laaxe;[BLaawt;)Laaxe;

    .line 89
    .line 90
    .line 91
    move-result-object p1

    .line 92
    check-cast p1, Labmx;
    :try_end_0
    .catch Laaya; {:try_start_0 .. :try_end_0} :catch_0

    .line 93
    .line 94
    goto :goto_0

    .line 95
    :catch_0
    move-exception v0

    .line 96
    move-object p1, v0

    .line 97
    move-object v10, p1

    .line 98
    sget-object p1, Lcom/google/android/apps/inputmethod/libs/nga/impl/corrections/CorrectionsControllerNative;->a:Lxhg;

    .line 99
    .line 100
    invoke-virtual {p1}, Lxgw;->c()Lxhu;

    .line 101
    .line 102
    .line 103
    move-result-object v4

    .line 104
    const/16 v8, 0x4e

    .line 105
    .line 106
    const-string v9, "CorrectionsControllerNative.java"

    .line 107
    .line 108
    const-string v5, "Failed to parse CorrectionList. [SDG]"

    .line 109
    .line 110
    const-string v6, "com/google/android/apps/inputmethod/libs/nga/impl/corrections/CorrectionsControllerNative"

    .line 111
    .line 112
    const-string v7, "parseCorrections"

    .line 113
    .line 114
    invoke-static/range {v4 .. v10}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 115
    .line 116
    .line 117
    sget-object p1, Labmx;->a:Labmx;

    .line 118
    .line 119
    goto :goto_0

    .line 120
    :cond_1
    sget-object p1, Labmx;->a:Labmx;

    .line 121
    .line 122
    :goto_0
    iget-object p1, p1, Labmx;->b:Laaxu;

    .line 123
    .line 124
    invoke-static {p1}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 125
    .line 126
    .line 127
    move-result-object p1

    .line 128
    :goto_1
    sget-object v0, Litj;->a:Lxhg;

    .line 129
    .line 130
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 131
    .line 132
    .line 133
    move-result-object v1

    .line 134
    check-cast v1, Lxhd;

    .line 135
    .line 136
    const-string v4, "sendCorrectionsList"

    .line 137
    .line 138
    const/16 v5, 0x1b1

    .line 139
    .line 140
    invoke-interface {v1, v2, v4, v5, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 141
    .line 142
    .line 143
    move-result-object v1

    .line 144
    check-cast v1, Lxhd;

    .line 145
    .line 146
    const-string v4, "sendCorrectionsList() [SDG]"

    .line 147
    .line 148
    invoke-interface {v1, v4}, Lxhd;->t(Ljava/lang/String;)V

    .line 149
    .line 150
    .line 151
    sget-object v1, Labmx;->a:Labmx;

    .line 152
    .line 153
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 154
    .line 155
    .line 156
    move-result-object v1

    .line 157
    invoke-virtual {v1}, Laawz;->O()V

    .line 158
    .line 159
    .line 160
    iget-object v4, v1, Laawz;->b:Laaxe;

    .line 161
    .line 162
    check-cast v4, Labmx;

    .line 163
    .line 164
    iget-object v5, v4, Labmx;->b:Laaxu;

    .line 165
    .line 166
    invoke-interface {v5}, Laaxu;->c()Z

    .line 167
    .line 168
    .line 169
    move-result v6

    .line 170
    if-nez v6, :cond_2

    .line 171
    .line 172
    invoke-static {v5}, Laaxe;->E(Laaxu;)Laaxu;

    .line 173
    .line 174
    .line 175
    move-result-object v5

    .line 176
    iput-object v5, v4, Labmx;->b:Laaxu;

    .line 177
    .line 178
    :cond_2
    iget-object v4, v4, Labmx;->b:Laaxu;

    .line 179
    .line 180
    invoke-static {p1, v4}, Laavo;->C(Ljava/lang/Iterable;Ljava/util/List;)V

    .line 181
    .line 182
    .line 183
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 184
    .line 185
    .line 186
    move-result-object p1

    .line 187
    check-cast p1, Labmx;

    .line 188
    .line 189
    sget-object v1, Lipj;->q:Lomh;

    .line 190
    .line 191
    invoke-interface {v1}, Lomh;->g()Ljava/lang/Object;

    .line 192
    .line 193
    .line 194
    move-result-object v1

    .line 195
    check-cast v1, Ljava/lang/Boolean;

    .line 196
    .line 197
    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 198
    .line 199
    .line 200
    move-result v1

    .line 201
    if-eqz v1, :cond_5

    .line 202
    .line 203
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 204
    .line 205
    .line 206
    move-result-object v1

    .line 207
    check-cast v1, Lxhd;

    .line 208
    .line 209
    const/16 v4, 0x1df

    .line 210
    .line 211
    const-string v5, "logCorrectionList"

    .line 212
    .line 213
    invoke-interface {v1, v2, v5, v4, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 214
    .line 215
    .line 216
    move-result-object v1

    .line 217
    check-cast v1, Lxhd;

    .line 218
    .line 219
    iget-object v4, p1, Labmx;->b:Laaxu;

    .line 220
    .line 221
    invoke-interface {v4}, Laaxu;->size()I

    .line 222
    .line 223
    .line 224
    move-result v4

    .line 225
    const-string v6, "Sharing Correction List of size: %d [SDG]"

    .line 226
    .line 227
    invoke-interface {v1, v6, v4}, Lxhd;->u(Ljava/lang/String;I)V

    .line 228
    .line 229
    .line 230
    iget-object v1, p1, Labmx;->b:Laaxu;

    .line 231
    .line 232
    invoke-interface {v1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 233
    .line 234
    .line 235
    move-result-object v1

    .line 236
    :goto_2
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 237
    .line 238
    .line 239
    move-result v4

    .line 240
    if-eqz v4, :cond_5

    .line 241
    .line 242
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 243
    .line 244
    .line 245
    move-result-object v4

    .line 246
    check-cast v4, Labmv;

    .line 247
    .line 248
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 249
    .line 250
    .line 251
    move-result-object v6

    .line 252
    check-cast v6, Lxhd;

    .line 253
    .line 254
    const/16 v7, 0x1e2

    .line 255
    .line 256
    invoke-interface {v6, v2, v5, v7, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 257
    .line 258
    .line 259
    move-result-object v6

    .line 260
    check-cast v6, Lxhd;

    .line 261
    .line 262
    iget-object v7, v4, Labmv;->c:Labmz;

    .line 263
    .line 264
    if-nez v7, :cond_3

    .line 265
    .line 266
    sget-object v7, Labmz;->a:Labmz;

    .line 267
    .line 268
    :cond_3
    iget-object v7, v7, Labmz;->b:Ljava/lang/String;

    .line 269
    .line 270
    iget-object v4, v4, Labmv;->d:Labmz;

    .line 271
    .line 272
    if-nez v4, :cond_4

    .line 273
    .line 274
    sget-object v4, Labmz;->a:Labmz;

    .line 275
    .line 276
    :cond_4
    iget-object v4, v4, Labmz;->b:Ljava/lang/String;

    .line 277
    .line 278
    const-string v8, "Sharing Correction: {Before: %s, After: %s} [SDG]"

    .line 279
    .line 280
    invoke-interface {v6, v8, v7, v4}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 281
    .line 282
    .line 283
    goto :goto_2

    .line 284
    :cond_5
    sget-object v0, Labhm;->a:Labhm;

    .line 285
    .line 286
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 287
    .line 288
    .line 289
    move-result-object v0

    .line 290
    invoke-virtual {v0}, Laawz;->O()V

    .line 291
    .line 292
    .line 293
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 294
    .line 295
    check-cast v1, Labhm;

    .line 296
    .line 297
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 298
    .line 299
    .line 300
    iput-object p1, v1, Labhm;->d:Labmx;

    .line 301
    .line 302
    iget p1, v1, Labhm;->b:I

    .line 303
    .line 304
    or-int/lit8 p1, p1, 0x2

    .line 305
    .line 306
    iput p1, v1, Labhm;->b:I

    .line 307
    .line 308
    iget-object p1, p0, Litj;->h:Landroid/content/Context;

    .line 309
    .line 310
    iget-object v1, p0, Litj;->c:Ljava/util/concurrent/atomic/AtomicReference;

    .line 311
    .line 312
    invoke-virtual {v1}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 313
    .line 314
    .line 315
    move-result-object v1

    .line 316
    check-cast v1, Ljava/lang/String;

    .line 317
    .line 318
    invoke-static {p1, v1}, Litj;->d(Landroid/content/Context;Ljava/lang/String;)Labmu;

    .line 319
    .line 320
    .line 321
    move-result-object p1

    .line 322
    invoke-virtual {v0}, Laawz;->O()V

    .line 323
    .line 324
    .line 325
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 326
    .line 327
    check-cast v1, Labhm;

    .line 328
    .line 329
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 330
    .line 331
    .line 332
    iput-object p1, v1, Labhm;->c:Labmu;

    .line 333
    .line 334
    iget p1, v1, Labhm;->b:I

    .line 335
    .line 336
    or-int/lit8 p1, p1, 0x1

    .line 337
    .line 338
    iput p1, v1, Labhm;->b:I

    .line 339
    .line 340
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 341
    .line 342
    .line 343
    move-result-object p1

    .line 344
    check-cast p1, Labhm;

    .line 345
    .line 346
    new-instance v0, Liov;

    .line 347
    .line 348
    const/16 v1, 0xd

    .line 349
    .line 350
    invoke-direct {v0, p0, p1, v1}, Liov;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 351
    .line 352
    .line 353
    const-string p1, "shareCorrections"

    .line 354
    .line 355
    invoke-virtual {p0, p1, v0}, Litj;->f(Ljava/lang/String;Ljava/lang/Runnable;)V

    .line 356
    .line 357
    .line 358
    iget-object p1, p0, Litj;->m:Lpmi;

    .line 359
    .line 360
    invoke-virtual {p1}, Lpmi;->g()V

    .line 361
    .line 362
    .line 363
    iget-object p1, p0, Litj;->l:Lpgl;

    .line 364
    .line 365
    invoke-virtual {p1}, Lpgl;->j()V

    .line 366
    .line 367
    .line 368
    iget-object p0, p0, Litj;->b:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 369
    .line 370
    const/4 p1, 0x0

    .line 371
    invoke-virtual {p0, p1}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 372
    .line 373
    .line 374
    :cond_6
    return-void
.end method
