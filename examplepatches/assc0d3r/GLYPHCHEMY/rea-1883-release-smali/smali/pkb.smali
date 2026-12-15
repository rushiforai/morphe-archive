.class final Lpkb;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lpox;


# instance fields
.field final synthetic a:Lpki;


# direct methods
.method public constructor <init>(Lpki;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lpkb;->a:Lpki;

    .line 5
    .line 6
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final a(Lqge;Lqgi;Landroid/view/View;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lpkb;->a:Lpki;

    .line 2
    .line 3
    iget-object p0, p0, Lpki;->J:Lpwo;

    .line 4
    .line 5
    invoke-virtual {p0, p1, p2, p3}, Lpwo;->b(Lqge;Lqgi;Landroid/view/View;)V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public final b(Lqge;Lqgi;Landroid/view/View;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lpkb;->a:Lpki;

    .line 2
    .line 3
    iget-object p0, p0, Lpki;->J:Lpwo;

    .line 4
    .line 5
    invoke-virtual {p0, p1, p2, p3}, Lpwo;->c(Lqge;Lqgi;Landroid/view/View;)V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public final c(Lqge;Lqgi;Landroid/view/View;Z)V
    .locals 0

    .line 1
    iget-object p0, p0, Lpkb;->a:Lpki;

    .line 2
    .line 3
    iget-object p0, p0, Lpki;->J:Lpwo;

    .line 4
    .line 5
    invoke-virtual {p0, p1, p2, p3, p4}, Lpwo;->d(Lqge;Lqgi;Landroid/view/View;Z)V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public final d(Lqge;Lqgi;Landroid/view/View;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lpkb;->a:Lpki;

    .line 2
    .line 3
    iget-object p0, p0, Lpki;->J:Lpwo;

    .line 4
    .line 5
    invoke-virtual {p0, p1, p2, p3}, Lpwo;->e(Lqge;Lqgi;Landroid/view/View;)V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public final e(Lqge;Lqgi;Landroid/view/View;)V
    .locals 17

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    move-object/from16 v2, p2

    .line 6
    .line 7
    move-object/from16 v3, p3

    .line 8
    .line 9
    sget-object v4, Lpki;->d:Lxhg;

    .line 10
    .line 11
    invoke-virtual {v4}, Lxgw;->b()Lxhu;

    .line 12
    .line 13
    .line 14
    move-result-object v4

    .line 15
    check-cast v4, Lxhd;

    .line 16
    .line 17
    const-string v5, "com/google/android/libraries/inputmethod/inputservice/impl/GoogleInputMethodService$1"

    .line 18
    .line 19
    const-string v6, "onKeyboardViewShown"

    .line 20
    .line 21
    const/16 v7, 0x16a

    .line 22
    .line 23
    const-string v8, "GoogleInputMethodService.java"

    .line 24
    .line 25
    invoke-interface {v4, v5, v6, v7, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 26
    .line 27
    .line 28
    move-result-object v4

    .line 29
    check-cast v4, Lxhd;

    .line 30
    .line 31
    const-string v5, "onKeyboardViewShown: keyboardType=%s, keyboardViewType=%s keyboardView=%s"

    .line 32
    .line 33
    invoke-interface {v4, v5, v1, v2, v3}, Lxhd;->O(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 34
    .line 35
    .line 36
    sget-object v4, Lpki;->e:Locc;

    .line 37
    .line 38
    const/4 v5, 0x1

    .line 39
    new-array v6, v5, [Ljava/lang/Object;

    .line 40
    .line 41
    const/4 v7, 0x0

    .line 42
    aput-object v3, v6, v7

    .line 43
    .line 44
    const-string v8, "onKeyboardViewShown(): keyboardType=%s, keyboardViewType=%s keyboardView=%s"

    .line 45
    .line 46
    invoke-virtual {v4, v8, v1, v2, v6}, Locc;->d(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;[Ljava/lang/Object;)V

    .line 47
    .line 48
    .line 49
    iget-object v4, v0, Lpkb;->a:Lpki;

    .line 50
    .line 51
    iget-object v6, v4, Lpki;->k:Lcom/google/android/libraries/inputmethod/inputview/InputView;

    .line 52
    .line 53
    invoke-virtual {v4}, Lpki;->ah()Lpea;

    .line 54
    .line 55
    .line 56
    move-result-object v8

    .line 57
    if-eqz v6, :cond_0

    .line 58
    .line 59
    invoke-virtual {v4}, Lpki;->updateFullscreenMode()V

    .line 60
    .line 61
    .line 62
    invoke-virtual {v4}, Lpki;->isFullscreenMode()Z

    .line 63
    .line 64
    .line 65
    move-result v9

    .line 66
    invoke-virtual {v6, v9}, Lcom/google/android/libraries/inputmethod/inputview/InputView;->b(Z)V

    .line 67
    .line 68
    .line 69
    if-eqz v8, :cond_0

    .line 70
    .line 71
    invoke-virtual {v8}, Lpea;->M()V

    .line 72
    .line 73
    .line 74
    :cond_0
    if-eqz v8, :cond_2

    .line 75
    .line 76
    if-eqz v2, :cond_2

    .line 77
    .line 78
    if-eqz v3, :cond_2

    .line 79
    .line 80
    iget-object v6, v8, Lpea;->k:Lpep;

    .line 81
    .line 82
    iget-object v8, v6, Lpep;->d:Lpnp;

    .line 83
    .line 84
    if-eqz v8, :cond_1

    .line 85
    .line 86
    invoke-interface {v8, v2, v3}, Lpnp;->u(Lqgi;Landroid/view/View;)V

    .line 87
    .line 88
    .line 89
    sget-object v8, Lqgi;->b:Lqgi;

    .line 90
    .line 91
    if-ne v2, v8, :cond_1

    .line 92
    .line 93
    sget-object v8, Lpef;->a:Lpef;

    .line 94
    .line 95
    iget-wide v9, v6, Lpep;->j:J

    .line 96
    .line 97
    invoke-virtual {v6, v8, v9, v10}, Lpep;->n(Lqif;J)V

    .line 98
    .line 99
    .line 100
    sget-object v8, Lpef;->d:Lpef;

    .line 101
    .line 102
    iget-wide v9, v6, Lpep;->k:J

    .line 103
    .line 104
    invoke-virtual {v6, v8, v9, v10}, Lpep;->n(Lqif;J)V

    .line 105
    .line 106
    .line 107
    invoke-virtual {v6}, Lpep;->l()V

    .line 108
    .line 109
    .line 110
    :cond_1
    if-eqz v1, :cond_2

    .line 111
    .line 112
    iget-object v4, v4, Lpki;->J:Lpwo;

    .line 113
    .line 114
    invoke-virtual {v4, v1, v2, v3}, Lpwo;->f(Lqge;Lqgi;Landroid/view/View;)V

    .line 115
    .line 116
    .line 117
    :cond_2
    sget-object v1, Lqgi;->b:Lqgi;

    .line 118
    .line 119
    if-ne v2, v1, :cond_d

    .line 120
    .line 121
    sget-object v1, Lqju;->a:Lqju;

    .line 122
    .line 123
    const-class v1, Lqju;

    .line 124
    .line 125
    monitor-enter v1

    .line 126
    :try_start_0
    sget-object v2, Lqju;->j:Lqju;

    .line 127
    .line 128
    const-wide/16 v3, 0x0

    .line 129
    .line 130
    if-eqz v2, :cond_b

    .line 131
    .line 132
    sget-wide v8, Lqju;->k:J

    .line 133
    .line 134
    cmp-long v2, v8, v3

    .line 135
    .line 136
    if-lez v2, :cond_b

    .line 137
    .line 138
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 139
    .line 140
    .line 141
    move-result-wide v8

    .line 142
    sget-wide v10, Lqju;->k:J

    .line 143
    .line 144
    sub-long/2addr v8, v10

    .line 145
    sget v2, Lqht;->a:I

    .line 146
    .line 147
    sget-object v2, Lqhw;->e:Ljava/util/concurrent/atomic/AtomicReference;

    .line 148
    .line 149
    invoke-virtual {v2}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 150
    .line 151
    .line 152
    move-result-object v6

    .line 153
    check-cast v6, Lqhw;

    .line 154
    .line 155
    sget-object v10, Lqjt;->a:Lqjt;

    .line 156
    .line 157
    invoke-static {v8, v9}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 158
    .line 159
    .line 160
    move-result-object v11

    .line 161
    const/4 v12, 0x2

    .line 162
    new-array v13, v12, [Ljava/lang/Object;

    .line 163
    .line 164
    sget-object v14, Lqju;->j:Lqju;

    .line 165
    .line 166
    aput-object v14, v13, v7

    .line 167
    .line 168
    aput-object v11, v13, v5

    .line 169
    .line 170
    invoke-interface {v6, v10, v13}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 171
    .line 172
    .line 173
    sget-boolean v6, Lqju;->n:Z

    .line 174
    .line 175
    if-nez v6, :cond_3

    .line 176
    .line 177
    sget-boolean v13, Lqju;->o:Z

    .line 178
    .line 179
    if-eqz v13, :cond_3

    .line 180
    .line 181
    move v13, v5

    .line 182
    goto :goto_0

    .line 183
    :cond_3
    move v13, v7

    .line 184
    :goto_0
    sget-object v14, Lqju;->j:Lqju;

    .line 185
    .line 186
    sget-object v15, Lqju;->a:Lqju;

    .line 187
    .line 188
    if-ne v14, v15, :cond_6

    .line 189
    .line 190
    if-eqz v6, :cond_4

    .line 191
    .line 192
    sget-object v14, Lqju;->b:Lqju;

    .line 193
    .line 194
    goto :goto_1

    .line 195
    :cond_4
    if-eqz v13, :cond_5

    .line 196
    .line 197
    sget-object v14, Lqju;->c:Lqju;

    .line 198
    .line 199
    goto :goto_1

    .line 200
    :cond_5
    sget-object v14, Lqju;->d:Lqju;

    .line 201
    .line 202
    :goto_1
    invoke-virtual {v2}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 203
    .line 204
    .line 205
    move-result-object v16

    .line 206
    move-wide/from16 p1, v3

    .line 207
    .line 208
    move-object/from16 v3, v16

    .line 209
    .line 210
    check-cast v3, Lqhw;

    .line 211
    .line 212
    new-array v4, v12, [Ljava/lang/Object;

    .line 213
    .line 214
    aput-object v14, v4, v7

    .line 215
    .line 216
    aput-object v11, v4, v5

    .line 217
    .line 218
    invoke-interface {v3, v10, v4}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 219
    .line 220
    .line 221
    sput-boolean v7, Lqju;->n:Z

    .line 222
    .line 223
    sput-boolean v7, Lqju;->o:Z

    .line 224
    .line 225
    goto :goto_2

    .line 226
    :cond_6
    move-wide/from16 p1, v3

    .line 227
    .line 228
    :goto_2
    sget-object v3, Lqju;->j:Lqju;

    .line 229
    .line 230
    if-ne v3, v15, :cond_c

    .line 231
    .line 232
    if-eqz v6, :cond_7

    .line 233
    .line 234
    sget-object v3, Lqju;->g:Lomh;

    .line 235
    .line 236
    invoke-interface {v3}, Lomh;->g()Ljava/lang/Object;

    .line 237
    .line 238
    .line 239
    move-result-object v3

    .line 240
    check-cast v3, Ljava/lang/Long;

    .line 241
    .line 242
    goto :goto_3

    .line 243
    :cond_7
    if-eqz v13, :cond_8

    .line 244
    .line 245
    sget-object v3, Lqju;->h:Lomh;

    .line 246
    .line 247
    invoke-interface {v3}, Lomh;->g()Ljava/lang/Object;

    .line 248
    .line 249
    .line 250
    move-result-object v3

    .line 251
    check-cast v3, Ljava/lang/Long;

    .line 252
    .line 253
    goto :goto_3

    .line 254
    :cond_8
    sget-object v3, Lqju;->i:Lomh;

    .line 255
    .line 256
    invoke-interface {v3}, Lomh;->g()Ljava/lang/Object;

    .line 257
    .line 258
    .line 259
    move-result-object v3

    .line 260
    check-cast v3, Ljava/lang/Long;

    .line 261
    .line 262
    :goto_3
    invoke-virtual {v3}, Ljava/lang/Long;->longValue()J

    .line 263
    .line 264
    .line 265
    move-result-wide v3

    .line 266
    cmp-long v5, v3, p1

    .line 267
    .line 268
    if-lez v5, :cond_c

    .line 269
    .line 270
    cmp-long v3, v8, v3

    .line 271
    .line 272
    if-lez v3, :cond_c

    .line 273
    .line 274
    if-eqz v6, :cond_9

    .line 275
    .line 276
    invoke-virtual {v2}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 277
    .line 278
    .line 279
    move-result-object v2

    .line 280
    check-cast v2, Lqhw;

    .line 281
    .line 282
    sget-object v3, Lqsv;->a:Lqsv;

    .line 283
    .line 284
    new-array v4, v7, [Ljava/lang/Object;

    .line 285
    .line 286
    invoke-interface {v2, v3, v4}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 287
    .line 288
    .line 289
    goto :goto_4

    .line 290
    :cond_9
    if-eqz v13, :cond_a

    .line 291
    .line 292
    invoke-virtual {v2}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 293
    .line 294
    .line 295
    move-result-object v2

    .line 296
    check-cast v2, Lqhw;

    .line 297
    .line 298
    sget-object v3, Lqsv;->b:Lqsv;

    .line 299
    .line 300
    new-array v4, v7, [Ljava/lang/Object;

    .line 301
    .line 302
    invoke-interface {v2, v3, v4}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 303
    .line 304
    .line 305
    goto :goto_4

    .line 306
    :cond_a
    invoke-virtual {v2}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 307
    .line 308
    .line 309
    move-result-object v2

    .line 310
    check-cast v2, Lqhw;

    .line 311
    .line 312
    sget-object v3, Lqsv;->c:Lqsv;

    .line 313
    .line 314
    new-array v4, v7, [Ljava/lang/Object;

    .line 315
    .line 316
    invoke-interface {v2, v3, v4}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 317
    .line 318
    .line 319
    goto :goto_4

    .line 320
    :cond_b
    move-wide/from16 p1, v3

    .line 321
    .line 322
    :cond_c
    :goto_4
    const/4 v2, 0x0

    .line 323
    sput-object v2, Lqju;->j:Lqju;

    .line 324
    .line 325
    sput-wide p1, Lqju;->k:J

    .line 326
    .line 327
    monitor-exit v1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 328
    const-string v1, "GIMS_COLD_START"

    .line 329
    .line 330
    invoke-static {v1, v7}, Lrxk;->c(Ljava/lang/String;I)V

    .line 331
    .line 332
    .line 333
    sget v1, Lqht;->a:I

    .line 334
    .line 335
    sget-object v1, Lqhw;->e:Ljava/util/concurrent/atomic/AtomicReference;

    .line 336
    .line 337
    invoke-virtual {v1}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 338
    .line 339
    .line 340
    move-result-object v1

    .line 341
    check-cast v1, Lqhw;

    .line 342
    .line 343
    sget-object v2, Lpjs;->l:Lpjs;

    .line 344
    .line 345
    new-array v3, v7, [Ljava/lang/Object;

    .line 346
    .line 347
    invoke-interface {v1, v2, v3}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 348
    .line 349
    .line 350
    iget-object v0, v0, Lpkb;->a:Lpki;

    .line 351
    .line 352
    iget-boolean v1, v0, Lpki;->C:Z

    .line 353
    .line 354
    if-eqz v1, :cond_d

    .line 355
    .line 356
    iput-boolean v7, v0, Lpki;->C:Z

    .line 357
    .line 358
    sget-object v0, Lpmd;->c:Lqpc;

    .line 359
    .line 360
    invoke-static {v0}, Lqpg;->g(Lqpc;)Z

    .line 361
    .line 362
    .line 363
    goto :goto_6

    .line 364
    :goto_5
    :try_start_1
    monitor-exit v1
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 365
    throw v0

    .line 366
    :catchall_0
    move-exception v0

    .line 367
    goto :goto_5

    .line 368
    :cond_d
    :goto_6
    return-void
.end method
