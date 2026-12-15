.class public final synthetic Lkcu;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;

.field public final synthetic b:Ljava/lang/Object;

.field public final synthetic c:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I)V
    .locals 0

    .line 21
    iput p4, p0, Lkcu;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lkcu;->a:Ljava/lang/Object;

    iput-object p2, p0, Lkcu;->b:Ljava/lang/Object;

    iput-object p3, p0, Lkcu;->c:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[B)V
    .locals 0

    .line 16
    iput p4, p0, Lkcu;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lkcu;->c:Ljava/lang/Object;

    iput-object p2, p0, Lkcu;->a:Ljava/lang/Object;

    iput-object p3, p0, Lkcu;->b:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[C)V
    .locals 0

    .line 17
    iput p4, p0, Lkcu;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lkcu;->b:Ljava/lang/Object;

    iput-object p2, p0, Lkcu;->a:Ljava/lang/Object;

    iput-object p3, p0, Lkcu;->c:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[S)V
    .locals 0

    .line 18
    iput p4, p0, Lkcu;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lkcu;->a:Ljava/lang/Object;

    iput-object p2, p0, Lkcu;->c:Ljava/lang/Object;

    iput-object p3, p0, Lkcu;->b:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Lkrx;Lktt;Lktg;I)V
    .locals 0

    .line 19
    iput p4, p0, Lkcu;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lkcu;->b:Ljava/lang/Object;

    iput-object p2, p0, Lkcu;->c:Ljava/lang/Object;

    iput-object p3, p0, Lkcu;->a:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Llbi;Llaw;Llba;I)V
    .locals 0

    .line 20
    iput p4, p0, Lkcu;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lkcu;->c:Ljava/lang/Object;

    iput-object p2, p0, Lkcu;->b:Ljava/lang/Object;

    iput-object p3, p0, Lkcu;->a:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Lllm;Lllj;Ljava/lang/String;I)V
    .locals 0

    .line 1
    iput p4, p0, Lkcu;->$cid:I

    .line 2
    .line 3
    iput-object p2, p0, Lkcu;->b:Ljava/lang/Object;

    .line 4
    .line 5
    iput-object p3, p0, Lkcu;->c:Ljava/lang/Object;

    .line 6
    .line 7
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    iput-object p1, p0, Lkcu;->a:Ljava/lang/Object;

    .line 11
    .line 12
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 13
    .line 14
    .line 15
    return-void
.end method


# virtual methods
.method public final run()V
    .locals 15

    .line 1
    iget v0, p0, Lkcu;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x2

    .line 4
    const/4 v2, -0x1

    .line 5
    const/16 v3, 0x40

    .line 6
    .line 7
    const/4 v4, 0x3

    .line 8
    const/4 v5, 0x4

    .line 9
    const/4 v6, 0x0

    .line 10
    const/4 v7, 0x0

    .line 11
    const/4 v8, 0x1

    .line 12
    packed-switch v0, :pswitch_data_0

    .line 13
    .line 14
    .line 15
    iget-object v0, p0, Lkcu;->b:Ljava/lang/Object;

    .line 16
    .line 17
    check-cast v0, Lnlj;

    .line 18
    .line 19
    iput-object v7, v0, Lnlj;->c:Lnmi;

    .line 20
    .line 21
    iget-object v1, p0, Lkcu;->a:Ljava/lang/Object;

    .line 22
    .line 23
    check-cast v1, Lnkf;

    .line 24
    .line 25
    iget-object v2, v1, Lnkf;->a:Lmsa;

    .line 26
    .line 27
    sget-object v3, Lmsa;->c:Lmsa;

    .line 28
    .line 29
    iget-object v4, v0, Lnlj;->d:Lsqe;

    .line 30
    .line 31
    iget-object v4, v4, Lsqe;->a:Ljava/lang/Object;

    .line 32
    .line 33
    if-ne v2, v3, :cond_1b

    .line 34
    .line 35
    iget-object v1, v1, Lnkf;->b:Lcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetSoftKeyboardView;

    .line 36
    .line 37
    move-object v2, v4

    .line 38
    check-cast v2, Lsqe;

    .line 39
    .line 40
    invoke-virtual {v2, v1}, Lsqe;->p(Landroid/view/View;)V

    .line 41
    .line 42
    .line 43
    goto/16 :goto_9

    .line 44
    .line 45
    :pswitch_0
    iget-object v0, p0, Lkcu;->b:Ljava/lang/Object;

    .line 46
    .line 47
    check-cast v0, Lnag;

    .line 48
    .line 49
    iget-object v1, v0, Lnag;->b:Lj$/time/Instant;

    .line 50
    .line 51
    iput-object v7, v0, Lnag;->b:Lj$/time/Instant;

    .line 52
    .line 53
    if-eqz v1, :cond_0

    .line 54
    .line 55
    iget-object v2, p0, Lkcu;->a:Ljava/lang/Object;

    .line 56
    .line 57
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 58
    .line 59
    .line 60
    move-result-object v3

    .line 61
    invoke-virtual {v3, v2}, Lj$/time/Instant;->minus(Lj$/time/temporal/TemporalAmount;)Lj$/time/Instant;

    .line 62
    .line 63
    .line 64
    move-result-object v2

    .line 65
    invoke-virtual {v2, v1}, Lj$/time/Instant;->compareTo(Lj$/time/Instant;)I

    .line 66
    .line 67
    .line 68
    move-result v1

    .line 69
    if-ltz v1, :cond_0

    .line 70
    .line 71
    iget-object p0, p0, Lkcu;->c:Ljava/lang/Object;

    .line 72
    .line 73
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V

    .line 74
    .line 75
    .line 76
    return-void

    .line 77
    :cond_0
    iget-object p0, v0, Lnag;->a:Lnao;

    .line 78
    .line 79
    if-eqz p0, :cond_1c

    .line 80
    .line 81
    iput-boolean v6, p0, Lnao;->m:Z

    .line 82
    .line 83
    return-void

    .line 84
    :pswitch_1
    iget-object v0, p0, Lkcu;->c:Ljava/lang/Object;

    .line 85
    .line 86
    iget-object v1, p0, Lkcu;->b:Ljava/lang/Object;

    .line 87
    .line 88
    iget-object p0, p0, Lkcu;->a:Ljava/lang/Object;

    .line 89
    .line 90
    check-cast p0, Lmyu;

    .line 91
    .line 92
    check-cast v1, Lmyt;

    .line 93
    .line 94
    check-cast v0, Ljava/lang/String;

    .line 95
    .line 96
    invoke-virtual {p0, v1, v0}, Lmyu;->s(Lmyt;Ljava/lang/String;)V

    .line 97
    .line 98
    .line 99
    return-void

    .line 100
    :pswitch_2
    iget-object v0, p0, Lkcu;->c:Ljava/lang/Object;

    .line 101
    .line 102
    iget-object v1, p0, Lkcu;->a:Ljava/lang/Object;

    .line 103
    .line 104
    iget-object p0, p0, Lkcu;->b:Ljava/lang/Object;

    .line 105
    .line 106
    check-cast p0, Lmic;

    .line 107
    .line 108
    invoke-virtual {p0, v1, v0}, Lmic;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 109
    .line 110
    .line 111
    return-void

    .line 112
    :pswitch_3
    iget-object v0, p0, Lkcu;->c:Ljava/lang/Object;

    .line 113
    .line 114
    iget-object v1, p0, Lkcu;->a:Ljava/lang/Object;

    .line 115
    .line 116
    iget-object p0, p0, Lkcu;->b:Ljava/lang/Object;

    .line 117
    .line 118
    check-cast p0, Lmic;

    .line 119
    .line 120
    invoke-virtual {p0, v1, v0}, Lmic;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 121
    .line 122
    .line 123
    return-void

    .line 124
    :pswitch_4
    iget-object v0, p0, Lkcu;->b:Ljava/lang/Object;

    .line 125
    .line 126
    iget-object v1, p0, Lkcu;->a:Ljava/lang/Object;

    .line 127
    .line 128
    iget-object p0, p0, Lkcu;->c:Ljava/lang/Object;

    .line 129
    .line 130
    check-cast p0, Lcom/google/android/gms/learning/internal/training/InAppJobService;

    .line 131
    .line 132
    check-cast v1, Landroid/content/Context;

    .line 133
    .line 134
    check-cast v0, Landroid/app/job/JobParameters;

    .line 135
    .line 136
    invoke-static {p0, v1, v0}, Lcom/google/android/gms/learning/internal/training/InAppJobService;->$r8$lambda$wGTbZvGEx-6IMYqXNyFkbKAd_QQ(Lcom/google/android/gms/learning/internal/training/InAppJobService;Landroid/content/Context;Landroid/app/job/JobParameters;)V

    .line 137
    .line 138
    .line 139
    return-void

    .line 140
    :pswitch_5
    iget-object v0, p0, Lkcu;->b:Ljava/lang/Object;

    .line 141
    .line 142
    iget-object v1, p0, Lkcu;->c:Ljava/lang/Object;

    .line 143
    .line 144
    iget-object p0, p0, Lkcu;->a:Ljava/lang/Object;

    .line 145
    .line 146
    check-cast p0, Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;

    .line 147
    .line 148
    invoke-static {p0, v1, v0}, Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;->$r8$lambda$7yFM7fFTrbxxIw4saooezJO5994(Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;Lycb;Llwx;)V

    .line 149
    .line 150
    .line 151
    return-void

    .line 152
    :pswitch_6
    iget-object v0, p0, Lkcu;->a:Ljava/lang/Object;

    .line 153
    .line 154
    check-cast v0, Lllm;

    .line 155
    .line 156
    iget v2, v0, Lllm;->a:I

    .line 157
    .line 158
    if-lez v2, :cond_2

    .line 159
    .line 160
    iget-object v2, p0, Lkcu;->b:Ljava/lang/Object;

    .line 161
    .line 162
    iget-object v3, v0, Lllm;->b:Landroid/os/Bundle;

    .line 163
    .line 164
    if-eqz v3, :cond_1

    .line 165
    .line 166
    iget-object v6, p0, Lkcu;->c:Ljava/lang/Object;

    .line 167
    .line 168
    check-cast v6, Ljava/lang/String;

    .line 169
    .line 170
    invoke-virtual {v3, v6}, Landroid/os/Bundle;->getBundle(Ljava/lang/String;)Landroid/os/Bundle;

    .line 171
    .line 172
    .line 173
    move-result-object v7

    .line 174
    :cond_1
    check-cast v2, Lllj;

    .line 175
    .line 176
    invoke-virtual {v2, v7}, Lllj;->d(Landroid/os/Bundle;)V

    .line 177
    .line 178
    .line 179
    :cond_2
    iget v2, v0, Lllm;->a:I

    .line 180
    .line 181
    if-lt v2, v1, :cond_3

    .line 182
    .line 183
    iget-object v1, p0, Lkcu;->b:Ljava/lang/Object;

    .line 184
    .line 185
    check-cast v1, Lllj;

    .line 186
    .line 187
    invoke-virtual {v1}, Lllj;->i()V

    .line 188
    .line 189
    .line 190
    :cond_3
    iget v1, v0, Lllm;->a:I

    .line 191
    .line 192
    if-lt v1, v4, :cond_4

    .line 193
    .line 194
    iget-object v1, p0, Lkcu;->b:Ljava/lang/Object;

    .line 195
    .line 196
    check-cast v1, Lllj;

    .line 197
    .line 198
    invoke-virtual {v1}, Lllj;->h()V

    .line 199
    .line 200
    .line 201
    :cond_4
    iget v0, v0, Lllm;->a:I

    .line 202
    .line 203
    if-lt v0, v5, :cond_1c

    .line 204
    .line 205
    iget-object p0, p0, Lkcu;->b:Ljava/lang/Object;

    .line 206
    .line 207
    check-cast p0, Lllj;

    .line 208
    .line 209
    invoke-virtual {p0}, Lllj;->j()V

    .line 210
    .line 211
    .line 212
    return-void

    .line 213
    :pswitch_7
    iget-object v0, p0, Lkcu;->b:Ljava/lang/Object;

    .line 214
    .line 215
    check-cast v0, Llcd;

    .line 216
    .line 217
    iget-object v0, v0, Llcd;->k:Ljava/util/Map;

    .line 218
    .line 219
    iget-object v1, p0, Lkcu;->a:Ljava/lang/Object;

    .line 220
    .line 221
    invoke-interface {v0, v1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 222
    .line 223
    .line 224
    move-result-object v2

    .line 225
    check-cast v2, Ljava/util/Set;

    .line 226
    .line 227
    if-nez v2, :cond_5

    .line 228
    .line 229
    new-instance v2, Ljava/util/WeakHashMap;

    .line 230
    .line 231
    invoke-direct {v2}, Ljava/util/WeakHashMap;-><init>()V

    .line 232
    .line 233
    .line 234
    invoke-static {v2}, Ljava/util/Collections;->newSetFromMap(Ljava/util/Map;)Ljava/util/Set;

    .line 235
    .line 236
    .line 237
    move-result-object v2

    .line 238
    :cond_5
    iget-object p0, p0, Lkcu;->c:Ljava/lang/Object;

    .line 239
    .line 240
    invoke-interface {v2, p0}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 241
    .line 242
    .line 243
    invoke-interface {v0, v1, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 244
    .line 245
    .line 246
    return-void

    .line 247
    :pswitch_8
    iget-object v0, p0, Lkcu;->b:Ljava/lang/Object;

    .line 248
    .line 249
    iget-object v1, p0, Lkcu;->a:Ljava/lang/Object;

    .line 250
    .line 251
    iget-object p0, p0, Lkcu;->c:Ljava/lang/Object;

    .line 252
    .line 253
    move-object v2, p0

    .line 254
    check-cast v2, Llbi;

    .line 255
    .line 256
    iget-object v2, v2, Llbi;->f:Ljava/lang/Object;

    .line 257
    .line 258
    monitor-enter v2

    .line 259
    :try_start_0
    check-cast p0, Llbi;

    .line 260
    .line 261
    iget-object p0, p0, Llbi;->e:Ljava/util/Map;

    .line 262
    .line 263
    check-cast v0, Llaw;

    .line 264
    .line 265
    iget-object v0, v0, Llaw;->f:Lvnn;

    .line 266
    .line 267
    invoke-interface {p0, v0}, Ljava/util/Map;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 268
    .line 269
    .line 270
    move-result-object p0

    .line 271
    if-ne p0, v1, :cond_6

    .line 272
    .line 273
    move v6, v8

    .line 274
    :cond_6
    invoke-static {v6}, Lwcs;->bt(Z)V

    .line 275
    .line 276
    .line 277
    monitor-exit v2

    .line 278
    return-void

    .line 279
    :goto_0
    monitor-exit v2
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 280
    throw p0

    .line 281
    :catchall_0
    move-exception v0

    .line 282
    move-object p0, v0

    .line 283
    goto :goto_0

    .line 284
    :pswitch_9
    iget-object v0, p0, Lkcu;->b:Ljava/lang/Object;

    .line 285
    .line 286
    check-cast v0, Lkrx;

    .line 287
    .line 288
    iget-object v2, v0, Lkrx;->h:Lkqt;

    .line 289
    .line 290
    iget-object v9, p0, Lkcu;->c:Ljava/lang/Object;

    .line 291
    .line 292
    check-cast v9, Lktt;

    .line 293
    .line 294
    invoke-virtual {v2, v9}, Lkqt;->b(Lktt;)Lktg;

    .line 295
    .line 296
    .line 297
    move-result-object v10

    .line 298
    sget-object v11, Lktg;->f:Lktg;

    .line 299
    .line 300
    if-ne v10, v11, :cond_7

    .line 301
    .line 302
    sget-object v10, Lkqu;->b:Lktc;

    .line 303
    .line 304
    :cond_7
    sget-object v10, Lxwr;->a:Lxwr;

    .line 305
    .line 306
    invoke-virtual {v10}, Laaxe;->n()Laawz;

    .line 307
    .line 308
    .line 309
    move-result-object v10

    .line 310
    invoke-virtual {v2, v9}, Lkqt;->b(Lktt;)Lktg;

    .line 311
    .line 312
    .line 313
    move-result-object v12

    .line 314
    if-ne v12, v11, :cond_8

    .line 315
    .line 316
    iget-object v12, v9, Lktt;->b:Lskw;

    .line 317
    .line 318
    if-eqz v12, :cond_9

    .line 319
    .line 320
    invoke-static {v12}, Lkqu;->f(Lskw;)Ljava/lang/String;

    .line 321
    .line 322
    .line 323
    move-result-object v12

    .line 324
    goto :goto_2

    .line 325
    :cond_8
    invoke-virtual {v2, v9}, Lkqt;->b(Lktt;)Lktg;

    .line 326
    .line 327
    .line 328
    move-result-object v12

    .line 329
    sget-object v13, Lktg;->b:Lktg;

    .line 330
    .line 331
    if-ne v12, v13, :cond_9

    .line 332
    .line 333
    iget-object v12, v9, Lktt;->b:Lskw;

    .line 334
    .line 335
    iget-object v13, v9, Lktt;->c:Ljava/util/Collection;

    .line 336
    .line 337
    invoke-static {v12}, Lkqu;->f(Lskw;)Ljava/lang/String;

    .line 338
    .line 339
    .line 340
    move-result-object v12

    .line 341
    if-nez v12, :cond_a

    .line 342
    .line 343
    invoke-static {v13}, Lpjh;->aZ(Ljava/util/Collection;)Z

    .line 344
    .line 345
    .line 346
    move-result v14

    .line 347
    if-nez v14, :cond_a

    .line 348
    .line 349
    invoke-interface {v13}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 350
    .line 351
    .line 352
    move-result-object v13

    .line 353
    :goto_1
    invoke-interface {v13}, Ljava/util/Iterator;->hasNext()Z

    .line 354
    .line 355
    .line 356
    move-result v14

    .line 357
    if-eqz v14, :cond_a

    .line 358
    .line 359
    invoke-interface {v13}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 360
    .line 361
    .line 362
    move-result-object v12

    .line 363
    check-cast v12, Lskw;

    .line 364
    .line 365
    invoke-static {v12}, Lkqu;->f(Lskw;)Ljava/lang/String;

    .line 366
    .line 367
    .line 368
    move-result-object v12

    .line 369
    if-nez v12, :cond_a

    .line 370
    .line 371
    goto :goto_1

    .line 372
    :cond_9
    move-object v12, v7

    .line 373
    :cond_a
    :goto_2
    if-eqz v12, :cond_b

    .line 374
    .line 375
    invoke-virtual {v10}, Laawz;->O()V

    .line 376
    .line 377
    .line 378
    iget-object v13, v10, Laawz;->b:Laaxe;

    .line 379
    .line 380
    check-cast v13, Lxwr;

    .line 381
    .line 382
    invoke-static {v12}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 383
    .line 384
    .line 385
    iget v14, v13, Lxwr;->b:I

    .line 386
    .line 387
    or-int/2addr v14, v3

    .line 388
    iput v14, v13, Lxwr;->b:I

    .line 389
    .line 390
    iput-object v12, v13, Lxwr;->h:Ljava/lang/String;

    .line 391
    .line 392
    :cond_b
    iget-object p0, p0, Lkcu;->a:Ljava/lang/Object;

    .line 393
    .line 394
    if-ne p0, v11, :cond_d

    .line 395
    .line 396
    invoke-virtual {v2, v9}, Lkqt;->i(Lktt;)V

    .line 397
    .line 398
    .line 399
    invoke-virtual {v10}, Laawz;->O()V

    .line 400
    .line 401
    .line 402
    iget-object v3, v10, Laawz;->b:Laaxe;

    .line 403
    .line 404
    check-cast v3, Lxwr;

    .line 405
    .line 406
    iget v12, v3, Lxwr;->b:I

    .line 407
    .line 408
    or-int/lit16 v12, v12, 0x800

    .line 409
    .line 410
    iput v12, v3, Lxwr;->b:I

    .line 411
    .line 412
    iput-boolean v6, v3, Lxwr;->i:Z

    .line 413
    .line 414
    invoke-virtual {v2, v9}, Lkqt;->b(Lktt;)Lktg;

    .line 415
    .line 416
    .line 417
    move-result-object v3

    .line 418
    if-ne v3, v11, :cond_c

    .line 419
    .line 420
    sget-object v3, Lkqu;->b:Lktc;

    .line 421
    .line 422
    :cond_c
    invoke-virtual {v10}, Laawz;->O()V

    .line 423
    .line 424
    .line 425
    iget-object v3, v10, Laawz;->b:Laaxe;

    .line 426
    .line 427
    check-cast v3, Lxwr;

    .line 428
    .line 429
    iget v11, v3, Lxwr;->b:I

    .line 430
    .line 431
    or-int/lit16 v11, v11, 0x2000

    .line 432
    .line 433
    iput v11, v3, Lxwr;->b:I

    .line 434
    .line 435
    iput v6, v3, Lxwr;->j:I

    .line 436
    .line 437
    invoke-virtual {v2, v9}, Lkqt;->i(Lktt;)V

    .line 438
    .line 439
    .line 440
    sget-object v3, Lj$/time/Instant;->EPOCH:Lj$/time/Instant;

    .line 441
    .line 442
    invoke-virtual {v3}, Lj$/time/Instant;->toEpochMilli()J

    .line 443
    .line 444
    .line 445
    move-result-wide v11

    .line 446
    invoke-virtual {v10}, Laawz;->O()V

    .line 447
    .line 448
    .line 449
    iget-object v3, v10, Laawz;->b:Laaxe;

    .line 450
    .line 451
    check-cast v3, Lxwr;

    .line 452
    .line 453
    iget v13, v3, Lxwr;->b:I

    .line 454
    .line 455
    const v14, 0x8000

    .line 456
    .line 457
    .line 458
    or-int/2addr v13, v14

    .line 459
    iput v13, v3, Lxwr;->b:I

    .line 460
    .line 461
    iput-wide v11, v3, Lxwr;->l:J

    .line 462
    .line 463
    invoke-virtual {v2, v9}, Lkqt;->i(Lktt;)V

    .line 464
    .line 465
    .line 466
    sget-object v2, Lj$/time/Instant;->EPOCH:Lj$/time/Instant;

    .line 467
    .line 468
    invoke-virtual {v2}, Lj$/time/Instant;->toEpochMilli()J

    .line 469
    .line 470
    .line 471
    move-result-wide v2

    .line 472
    invoke-virtual {v10}, Laawz;->O()V

    .line 473
    .line 474
    .line 475
    iget-object v11, v10, Laawz;->b:Laaxe;

    .line 476
    .line 477
    check-cast v11, Lxwr;

    .line 478
    .line 479
    iget v12, v11, Lxwr;->b:I

    .line 480
    .line 481
    const/high16 v13, 0x10000

    .line 482
    .line 483
    or-int/2addr v12, v13

    .line 484
    iput v12, v11, Lxwr;->b:I

    .line 485
    .line 486
    iput-wide v2, v11, Lxwr;->m:J

    .line 487
    .line 488
    :cond_d
    iget-object v2, v0, Lkrx;->e:Lqhw;

    .line 489
    .line 490
    sget-object v3, Lsmt;->b:Lsmt;

    .line 491
    .line 492
    iget-object v11, v9, Lktt;->b:Lskw;

    .line 493
    .line 494
    iget-object v9, v9, Lktt;->c:Ljava/util/Collection;

    .line 495
    .line 496
    check-cast p0, Lktg;

    .line 497
    .line 498
    invoke-virtual {p0}, Lktg;->ordinal()I

    .line 499
    .line 500
    .line 501
    move-result p0

    .line 502
    packed-switch p0, :pswitch_data_1

    .line 503
    .line 504
    .line 505
    new-instance p0, Ljava/lang/RuntimeException;

    .line 506
    .line 507
    invoke-direct {p0, v7, v7}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 508
    .line 509
    .line 510
    throw p0

    .line 511
    :pswitch_a
    sget-object p0, Lxwq;->e:Lxwq;

    .line 512
    .line 513
    goto :goto_3

    .line 514
    :pswitch_b
    sget-object p0, Lxwq;->d:Lxwq;

    .line 515
    .line 516
    goto :goto_3

    .line 517
    :pswitch_c
    sget-object p0, Lxwq;->g:Lxwq;

    .line 518
    .line 519
    goto :goto_3

    .line 520
    :pswitch_d
    iget-boolean p0, v0, Lkrx;->E:Z

    .line 521
    .line 522
    if-eqz p0, :cond_e

    .line 523
    .line 524
    sget-object p0, Lxwq;->o:Lxwq;

    .line 525
    .line 526
    goto :goto_3

    .line 527
    :cond_e
    sget-object p0, Lxwq;->i:Lxwq;

    .line 528
    .line 529
    goto :goto_3

    .line 530
    :pswitch_e
    sget-object p0, Lxwq;->p:Lxwq;

    .line 531
    .line 532
    goto :goto_3

    .line 533
    :pswitch_f
    sget-object p0, Lxwq;->f:Lxwq;

    .line 534
    .line 535
    goto :goto_3

    .line 536
    :pswitch_10
    sget-object p0, Lxwq;->h:Lxwq;

    .line 537
    .line 538
    :goto_3
    invoke-virtual {v10}, Laawz;->J()Laaxe;

    .line 539
    .line 540
    .line 541
    move-result-object v0

    .line 542
    invoke-static {}, Lpgm;->a()Lpfx;

    .line 543
    .line 544
    .line 545
    move-result-object v7

    .line 546
    if-eqz v7, :cond_f

    .line 547
    .line 548
    invoke-virtual {v7}, Lpfx;->n()Z

    .line 549
    .line 550
    .line 551
    move-result v7

    .line 552
    if-nez v7, :cond_f

    .line 553
    .line 554
    move v7, v6

    .line 555
    goto :goto_4

    .line 556
    :cond_f
    move v7, v8

    .line 557
    :goto_4
    invoke-static {v7}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 558
    .line 559
    .line 560
    move-result-object v7

    .line 561
    const/4 v10, 0x6

    .line 562
    new-array v10, v10, [Ljava/lang/Object;

    .line 563
    .line 564
    aput-object v7, v10, v5

    .line 565
    .line 566
    invoke-static {}, Lmtq;->a()Lmsa;

    .line 567
    .line 568
    .line 569
    move-result-object v5

    .line 570
    aput-object v11, v10, v6

    .line 571
    .line 572
    aput-object v9, v10, v8

    .line 573
    .line 574
    aput-object p0, v10, v1

    .line 575
    .line 576
    aput-object v0, v10, v4

    .line 577
    .line 578
    const/4 p0, 0x5

    .line 579
    aput-object v5, v10, p0

    .line 580
    .line 581
    invoke-interface {v2, v3, v10}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 582
    .line 583
    .line 584
    return-void

    .line 585
    :pswitch_11
    iget-object v0, p0, Lkcu;->a:Ljava/lang/Object;

    .line 586
    .line 587
    check-cast v0, Lkqa;

    .line 588
    .line 589
    iput-boolean v8, v0, Lkqa;->e:Z

    .line 590
    .line 591
    iget-object v1, v0, Lkqa;->d:Lnoi;

    .line 592
    .line 593
    iget-object v2, p0, Lkcu;->b:Ljava/lang/Object;

    .line 594
    .line 595
    check-cast v2, Landroid/view/View;

    .line 596
    .line 597
    invoke-virtual {v1, v2}, Lnoi;->b(Landroid/view/View;)V

    .line 598
    .line 599
    .line 600
    iput v6, v0, Lkqa;->f:I

    .line 601
    .line 602
    iget-object p0, p0, Lkcu;->c:Ljava/lang/Object;

    .line 603
    .line 604
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V

    .line 605
    .line 606
    .line 607
    return-void

    .line 608
    :pswitch_12
    iget-object v0, p0, Lkcu;->b:Ljava/lang/Object;

    .line 609
    .line 610
    iget-object v1, p0, Lkcu;->c:Ljava/lang/Object;

    .line 611
    .line 612
    iget-object p0, p0, Lkcu;->a:Ljava/lang/Object;

    .line 613
    .line 614
    check-cast p0, Lkle;

    .line 615
    .line 616
    check-cast v1, Lklt;

    .line 617
    .line 618
    invoke-virtual {p0, v1, v0}, Lkle;->b(Lklt;Lkkp;)V

    .line 619
    .line 620
    .line 621
    return-void

    .line 622
    :pswitch_13
    iget-object v0, p0, Lkcu;->a:Ljava/lang/Object;

    .line 623
    .line 624
    move-object v1, v0

    .line 625
    check-cast v1, Lcom/google/android/apps/inputmethod/libs/translate/SystemTranslateProvider;

    .line 626
    .line 627
    iget-object v1, v1, Lcom/google/android/apps/inputmethod/libs/translate/SystemTranslateProvider;->c:Landroid/view/translation/TranslationManager;

    .line 628
    .line 629
    iget-object v2, p0, Lkcu;->c:Ljava/lang/Object;

    .line 630
    .line 631
    iget-object v10, p0, Lkcu;->b:Ljava/lang/Object;

    .line 632
    .line 633
    if-eqz v1, :cond_17

    .line 634
    .line 635
    :try_start_1
    invoke-static {v1, v8, v8}, Lht$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/translation/TranslationManager;II)Ljava/util/Set;

    .line 636
    .line 637
    .line 638
    move-result-object p0

    .line 639
    move-object v1, v0

    .line 640
    check-cast v1, Lcom/google/android/apps/inputmethod/libs/translate/SystemTranslateProvider;

    .line 641
    .line 642
    iput-object p0, v1, Lcom/google/android/apps/inputmethod/libs/translate/SystemTranslateProvider;->e:Ljava/util/Set;

    .line 643
    .line 644
    new-instance v1, Ljava/util/HashSet;

    .line 645
    .line 646
    invoke-direct {v1}, Ljava/util/HashSet;-><init>()V

    .line 647
    .line 648
    .line 649
    invoke-interface {p0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 650
    .line 651
    .line 652
    move-result-object p0

    .line 653
    :goto_5
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 654
    .line 655
    .line 656
    move-result v3

    .line 657
    if-eqz v3, :cond_12

    .line 658
    .line 659
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 660
    .line 661
    .line 662
    move-result-object v3

    .line 663
    invoke-static {v3}, Lht$$ExternalSyntheticApiModelOutline0;->m(Ljava/lang/Object;)Landroid/view/translation/TranslationCapability;

    .line 664
    .line 665
    .line 666
    move-result-object v3

    .line 667
    invoke-static {v3}, Lht$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/translation/TranslationCapability;)I

    .line 668
    .line 669
    .line 670
    move-result v6

    .line 671
    if-ne v6, v4, :cond_11

    .line 672
    .line 673
    invoke-static {v3}, Lht$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/translation/TranslationCapability;)Landroid/view/translation/TranslationSpec;

    .line 674
    .line 675
    .line 676
    move-result-object v6

    .line 677
    invoke-static {v6}, Lht$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/translation/TranslationSpec;)Landroid/icu/util/ULocale;

    .line 678
    .line 679
    .line 680
    move-result-object v6

    .line 681
    invoke-static {v6}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/icu/util/ULocale;)Ljava/lang/String;

    .line 682
    .line 683
    .line 684
    move-result-object v6

    .line 685
    invoke-static {v3}, Lht$$ExternalSyntheticApiModelOutline0;->m$1(Landroid/view/translation/TranslationCapability;)Landroid/view/translation/TranslationSpec;

    .line 686
    .line 687
    .line 688
    move-result-object v3

    .line 689
    invoke-static {v3}, Lht$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/translation/TranslationSpec;)Landroid/icu/util/ULocale;

    .line 690
    .line 691
    .line 692
    move-result-object v3

    .line 693
    invoke-static {v3}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/icu/util/ULocale;)Ljava/lang/String;

    .line 694
    .line 695
    .line 696
    move-result-object v3

    .line 697
    const-string v7, "en"

    .line 698
    .line 699
    invoke-virtual {v6, v7}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 700
    .line 701
    .line 702
    move-result v7

    .line 703
    if-eqz v7, :cond_10

    .line 704
    .line 705
    invoke-virtual {v1, v3}, Ljava/util/HashSet;->add(Ljava/lang/Object;)Z

    .line 706
    .line 707
    .line 708
    goto :goto_6

    .line 709
    :cond_10
    invoke-virtual {v1, v6}, Ljava/util/HashSet;->add(Ljava/lang/Object;)Z

    .line 710
    .line 711
    .line 712
    :cond_11
    :goto_6
    goto :goto_5

    .line 713
    :cond_12
    invoke-virtual {v1}, Ljava/util/HashSet;->isEmpty()Z

    .line 714
    .line 715
    .line 716
    move-result p0

    .line 717
    if-nez p0, :cond_16

    .line 718
    .line 719
    const-string p0, "en"

    .line 720
    .line 721
    invoke-virtual {v1, p0}, Ljava/util/HashSet;->add(Ljava/lang/Object;)Z

    .line 722
    .line 723
    .line 724
    new-instance p0, Ljava/util/ArrayList;

    .line 725
    .line 726
    invoke-direct {p0, v1}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

    .line 727
    .line 728
    .line 729
    new-instance v11, Lwza;

    .line 730
    .line 731
    invoke-direct {v11, v5}, Lwza;-><init>(I)V

    .line 732
    .line 733
    .line 734
    new-instance v12, Lwza;

    .line 735
    .line 736
    invoke-direct {v12, v5}, Lwza;-><init>(I)V

    .line 737
    .line 738
    .line 739
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 740
    .line 741
    .line 742
    move-result-object p0

    .line 743
    :goto_7
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 744
    .line 745
    .line 746
    move-result v1

    .line 747
    if-eqz v1, :cond_15

    .line 748
    .line 749
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 750
    .line 751
    .line 752
    move-result-object v1

    .line 753
    check-cast v1, Ljava/lang/String;

    .line 754
    .line 755
    invoke-static {v1}, Lskw;->f(Ljava/lang/String;)Lskw;

    .line 756
    .line 757
    .line 758
    move-result-object v3

    .line 759
    move-object v4, v0

    .line 760
    check-cast v4, Lcom/google/android/apps/inputmethod/libs/translate/SystemTranslateProvider;

    .line 761
    .line 762
    iget-object v4, v4, Lcom/google/android/apps/inputmethod/libs/translate/SystemTranslateProvider;->b:Landroid/content/Context;

    .line 763
    .line 764
    move-object v5, v2

    .line 765
    check-cast v5, Ljava/util/Locale;

    .line 766
    .line 767
    invoke-virtual {v3, v4, v5}, Lskw;->o(Landroid/content/Context;Ljava/util/Locale;)Ljava/lang/CharSequence;

    .line 768
    .line 769
    .line 770
    move-result-object v3

    .line 771
    invoke-interface {v3}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 772
    .line 773
    .line 774
    move-result-object v3

    .line 775
    invoke-virtual {v11, v1, v3}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 776
    .line 777
    .line 778
    const-string v5, "zh"

    .line 779
    .line 780
    invoke-virtual {v1, v5}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 781
    .line 782
    .line 783
    move-result v5

    .line 784
    if-eqz v5, :cond_13

    .line 785
    .line 786
    const-string v1, "zh-CN"

    .line 787
    .line 788
    const-string v3, "zh-hans"

    .line 789
    .line 790
    invoke-static {v3}, Lskw;->f(Ljava/lang/String;)Lskw;

    .line 791
    .line 792
    .line 793
    move-result-object v3

    .line 794
    move-object v5, v2

    .line 795
    check-cast v5, Ljava/util/Locale;

    .line 796
    .line 797
    invoke-virtual {v3, v4, v5}, Lskw;->o(Landroid/content/Context;Ljava/util/Locale;)Ljava/lang/CharSequence;

    .line 798
    .line 799
    .line 800
    move-result-object v3

    .line 801
    invoke-interface {v3}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 802
    .line 803
    .line 804
    move-result-object v3

    .line 805
    invoke-virtual {v12, v1, v3}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 806
    .line 807
    .line 808
    goto :goto_8

    .line 809
    :cond_13
    const-string v5, "zh-Hant"

    .line 810
    .line 811
    invoke-virtual {v1, v5}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 812
    .line 813
    .line 814
    move-result v5

    .line 815
    if-eqz v5, :cond_14

    .line 816
    .line 817
    const-string v1, "zh-TW"

    .line 818
    .line 819
    const-string v3, "zh-Hant"

    .line 820
    .line 821
    invoke-static {v3}, Lskw;->f(Ljava/lang/String;)Lskw;

    .line 822
    .line 823
    .line 824
    move-result-object v3

    .line 825
    move-object v5, v2

    .line 826
    check-cast v5, Ljava/util/Locale;

    .line 827
    .line 828
    invoke-virtual {v3, v4, v5}, Lskw;->o(Landroid/content/Context;Ljava/util/Locale;)Ljava/lang/CharSequence;

    .line 829
    .line 830
    .line 831
    move-result-object v3

    .line 832
    invoke-interface {v3}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 833
    .line 834
    .line 835
    move-result-object v3

    .line 836
    invoke-virtual {v12, v1, v3}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 837
    .line 838
    .line 839
    goto :goto_8

    .line 840
    :cond_14
    invoke-virtual {v12, v1, v3}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 841
    .line 842
    .line 843
    :goto_8
    goto :goto_7

    .line 844
    :cond_15
    sget-object p0, Lnqi;->b:Lnqi;

    .line 845
    .line 846
    new-instance v9, Lkcu;

    .line 847
    .line 848
    const/4 v13, 0x6

    .line 849
    const/4 v14, 0x0

    .line 850
    invoke-direct/range {v9 .. v14}, Lkcu;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[C)V

    .line 851
    .line 852
    .line 853
    invoke-interface {p0, v9}, Lycf;->execute(Ljava/lang/Runnable;)V
    :try_end_1
    .catch Ljava/lang/RuntimeException; {:try_start_1 .. :try_end_1} :catch_0

    .line 854
    .line 855
    .line 856
    return-void

    .line 857
    :catch_0
    move-exception v0

    .line 858
    move-object p0, v0

    .line 859
    move-object v5, p0

    .line 860
    sget-object p0, Lcom/google/android/apps/inputmethod/libs/translate/SystemTranslateProvider;->a:Lxhg;

    .line 861
    .line 862
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 863
    .line 864
    .line 865
    move-result-object v0

    .line 866
    const-string v1, "com/google/android/apps/inputmethod/libs/translate/SystemTranslateProvider"

    .line 867
    .line 868
    const-string v2, "getLanguagesUsingApi"

    .line 869
    .line 870
    const/16 v3, 0x11f

    .line 871
    .line 872
    const-string v4, "SystemTranslateProvider.java"

    .line 873
    .line 874
    invoke-static/range {v0 .. v5}, Ldkc;->g(Lxhu;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 875
    .line 876
    .line 877
    :cond_16
    sget-object p0, Lnqi;->b:Lnqi;

    .line 878
    .line 879
    new-instance v0, Lkfa;

    .line 880
    .line 881
    const/16 v1, 0x8

    .line 882
    .line 883
    invoke-direct {v0, v10, v1}, Lkfa;-><init>(Ljava/lang/Object;I)V

    .line 884
    .line 885
    .line 886
    invoke-interface {p0, v0}, Lycf;->execute(Ljava/lang/Runnable;)V

    .line 887
    .line 888
    .line 889
    return-void

    .line 890
    :cond_17
    sget-object p0, Lxei;->b:Lwze;

    .line 891
    .line 892
    invoke-interface {v10, p0, p0}, Lkko;->a(Ljava/util/Map;Ljava/util/Map;)V

    .line 893
    .line 894
    .line 895
    return-void

    .line 896
    :pswitch_14
    sget-object v0, Lcom/google/android/apps/inputmethod/libs/translate/SystemTranslateProvider;->a:Lxhg;

    .line 897
    .line 898
    iget-object v0, p0, Lkcu;->a:Ljava/lang/Object;

    .line 899
    .line 900
    check-cast v0, Lwza;

    .line 901
    .line 902
    invoke-virtual {v0, v8}, Lwza;->f(Z)Lwze;

    .line 903
    .line 904
    .line 905
    move-result-object v0

    .line 906
    iget-object v1, p0, Lkcu;->c:Ljava/lang/Object;

    .line 907
    .line 908
    check-cast v1, Lwza;

    .line 909
    .line 910
    invoke-virtual {v1, v8}, Lwza;->f(Z)Lwze;

    .line 911
    .line 912
    .line 913
    move-result-object v1

    .line 914
    iget-object p0, p0, Lkcu;->b:Ljava/lang/Object;

    .line 915
    .line 916
    invoke-interface {p0, v0, v1}, Lkko;->a(Ljava/util/Map;Ljava/util/Map;)V

    .line 917
    .line 918
    .line 919
    return-void

    .line 920
    :pswitch_15
    iget-object v0, p0, Lkcu;->a:Ljava/lang/Object;

    .line 921
    .line 922
    iget-object v1, p0, Lkcu;->c:Ljava/lang/Object;

    .line 923
    .line 924
    iget-object p0, p0, Lkcu;->b:Ljava/lang/Object;

    .line 925
    .line 926
    if-nez v0, :cond_18

    .line 927
    .line 928
    check-cast v1, Ljava/lang/String;

    .line 929
    .line 930
    invoke-interface {p0, v1}, Lkgj;->b(Ljava/lang/String;)V

    .line 931
    .line 932
    .line 933
    return-void

    .line 934
    :cond_18
    check-cast v1, Ljava/lang/String;

    .line 935
    .line 936
    check-cast v0, Ljava/io/File;

    .line 937
    .line 938
    invoke-interface {p0, v1, v0}, Lkgj;->c(Ljava/lang/String;Ljava/io/File;)V

    .line 939
    .line 940
    .line 941
    return-void

    .line 942
    :pswitch_16
    iget-object v0, p0, Lkcu;->c:Ljava/lang/Object;

    .line 943
    .line 944
    iget-object v1, p0, Lkcu;->a:Ljava/lang/Object;

    .line 945
    .line 946
    check-cast v1, Lkgf;

    .line 947
    .line 948
    check-cast v0, Ljava/io/File;

    .line 949
    .line 950
    invoke-virtual {v1, v0}, Lkgf;->j(Ljava/io/File;)Z

    .line 951
    .line 952
    .line 953
    move-result v1

    .line 954
    iget-object p0, p0, Lkcu;->b:Ljava/lang/Object;

    .line 955
    .line 956
    if-nez v1, :cond_19

    .line 957
    .line 958
    sget-object v0, Lcom/google/android/apps/inputmethod/libs/theme/builder/ThemeEditorActivity;->q:Lxhg;

    .line 959
    .line 960
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 961
    .line 962
    .line 963
    move-result-object v0

    .line 964
    check-cast v0, Lxhd;

    .line 965
    .line 966
    const-string v1, "com/google/android/apps/inputmethod/libs/theme/builder/ThemeEditorActivity"

    .line 967
    .line 968
    const-string v2, "finishAndBuildTheme"

    .line 969
    .line 970
    const/16 v3, 0x68

    .line 971
    .line 972
    const-string v4, "ThemeEditorActivity.java"

    .line 973
    .line 974
    invoke-interface {v0, v1, v2, v3, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 975
    .line 976
    .line 977
    move-result-object v0

    .line 978
    check-cast v0, Lxhd;

    .line 979
    .line 980
    const-string v1, "Failed to save user theme"

    .line 981
    .line 982
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 983
    .line 984
    .line 985
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/theme/builder/ThemeEditorActivity;

    .line 986
    .line 987
    invoke-virtual {p0}, Lcom/google/android/apps/inputmethod/libs/theme/builder/ThemeEditorActivity;->B()V

    .line 988
    .line 989
    .line 990
    return-void

    .line 991
    :cond_19
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/theme/builder/ThemeEditorActivity;

    .line 992
    .line 993
    iget-object v1, p0, Lcom/google/android/apps/inputmethod/libs/theme/builder/ThemeEditorActivity;->r:Ljava/io/File;

    .line 994
    .line 995
    invoke-virtual {v1}, Ljava/io/File;->delete()Z

    .line 996
    .line 997
    .line 998
    new-instance v1, Landroid/content/Intent;

    .line 999
    .line 1000
    invoke-direct {v1}, Landroid/content/Intent;-><init>()V

    .line 1001
    .line 1002
    .line 1003
    invoke-virtual {v0}, Ljava/io/File;->getName()Ljava/lang/String;

    .line 1004
    .line 1005
    .line 1006
    move-result-object v0

    .line 1007
    const-string v3, "intent_extra_key_new_theme_file_name"

    .line 1008
    .line 1009
    invoke-virtual {v1, v3, v0}, Landroid/content/Intent;->putExtra(Ljava/lang/String;Ljava/lang/String;)Landroid/content/Intent;

    .line 1010
    .line 1011
    .line 1012
    iget-object v0, p0, Lcom/google/android/apps/inputmethod/libs/theme/builder/ThemeEditorActivity;->r:Ljava/io/File;

    .line 1013
    .line 1014
    invoke-virtual {v0}, Ljava/io/File;->getName()Ljava/lang/String;

    .line 1015
    .line 1016
    .line 1017
    move-result-object v0

    .line 1018
    const-string v3, "intent_extra_key_deleted_theme_file_name"

    .line 1019
    .line 1020
    invoke-virtual {v1, v3, v0}, Landroid/content/Intent;->putExtra(Ljava/lang/String;Ljava/lang/String;)Landroid/content/Intent;

    .line 1021
    .line 1022
    .line 1023
    invoke-virtual {p0, v2, v1}, Lcom/google/android/apps/inputmethod/libs/theme/builder/ThemeEditorActivity;->setResult(ILandroid/content/Intent;)V

    .line 1024
    .line 1025
    .line 1026
    invoke-virtual {p0}, Lcom/google/android/apps/inputmethod/libs/theme/builder/ThemeEditorActivity;->finish()V

    .line 1027
    .line 1028
    .line 1029
    return-void

    .line 1030
    :pswitch_17
    iget-object v0, p0, Lkcu;->c:Ljava/lang/Object;

    .line 1031
    .line 1032
    iget-object v1, p0, Lkcu;->a:Ljava/lang/Object;

    .line 1033
    .line 1034
    check-cast v1, Lkgf;

    .line 1035
    .line 1036
    check-cast v0, Ljava/io/File;

    .line 1037
    .line 1038
    invoke-virtual {v1, v0}, Lkgf;->j(Ljava/io/File;)Z

    .line 1039
    .line 1040
    .line 1041
    move-result v1

    .line 1042
    iget-object p0, p0, Lkcu;->b:Ljava/lang/Object;

    .line 1043
    .line 1044
    if-nez v1, :cond_1a

    .line 1045
    .line 1046
    sget-object v0, Lcom/google/android/apps/inputmethod/libs/theme/builder/ThemeBuilderActivity;->q:Lxhg;

    .line 1047
    .line 1048
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 1049
    .line 1050
    .line 1051
    move-result-object v0

    .line 1052
    check-cast v0, Lxhd;

    .line 1053
    .line 1054
    const-string v1, "com/google/android/apps/inputmethod/libs/theme/builder/ThemeBuilderActivity"

    .line 1055
    .line 1056
    const-string v2, "finishAndBuildTheme"

    .line 1057
    .line 1058
    const/16 v3, 0xf2

    .line 1059
    .line 1060
    const-string v4, "ThemeBuilderActivity.java"

    .line 1061
    .line 1062
    invoke-interface {v0, v1, v2, v3, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1063
    .line 1064
    .line 1065
    move-result-object v0

    .line 1066
    check-cast v0, Lxhd;

    .line 1067
    .line 1068
    const-string v1, "Failed to save user theme"

    .line 1069
    .line 1070
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 1071
    .line 1072
    .line 1073
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/theme/builder/ThemeBuilderActivity;

    .line 1074
    .line 1075
    invoke-virtual {p0}, Lcom/google/android/apps/inputmethod/libs/theme/builder/ThemeBuilderActivity;->E()V

    .line 1076
    .line 1077
    .line 1078
    goto :goto_a

    .line 1079
    :cond_1a
    new-instance v1, Landroid/content/Intent;

    .line 1080
    .line 1081
    invoke-direct {v1}, Landroid/content/Intent;-><init>()V

    .line 1082
    .line 1083
    .line 1084
    invoke-virtual {v0}, Ljava/io/File;->getName()Ljava/lang/String;

    .line 1085
    .line 1086
    .line 1087
    move-result-object v0

    .line 1088
    const-string v3, "intent_extra_key_new_theme_file_name"

    .line 1089
    .line 1090
    invoke-virtual {v1, v3, v0}, Landroid/content/Intent;->putExtra(Ljava/lang/String;Ljava/lang/String;)Landroid/content/Intent;

    .line 1091
    .line 1092
    .line 1093
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/theme/builder/ThemeBuilderActivity;

    .line 1094
    .line 1095
    invoke-virtual {p0, v2, v1}, Lcom/google/android/apps/inputmethod/libs/theme/builder/ThemeBuilderActivity;->setResult(ILandroid/content/Intent;)V

    .line 1096
    .line 1097
    .line 1098
    invoke-virtual {p0}, Lcom/google/android/apps/inputmethod/libs/theme/builder/ThemeBuilderActivity;->D()V

    .line 1099
    .line 1100
    .line 1101
    invoke-virtual {p0}, Lcom/google/android/apps/inputmethod/libs/theme/builder/ThemeBuilderActivity;->finish()V

    .line 1102
    .line 1103
    .line 1104
    goto :goto_a

    .line 1105
    :pswitch_18
    iget-object v0, p0, Lkcu;->a:Ljava/lang/Object;

    .line 1106
    .line 1107
    check-cast v0, Lkcw;

    .line 1108
    .line 1109
    iget-boolean v1, v0, Lkcw;->f:Z

    .line 1110
    .line 1111
    if-nez v1, :cond_1c

    .line 1112
    .line 1113
    iget-object v1, p0, Lkcu;->c:Ljava/lang/Object;

    .line 1114
    .line 1115
    iget-object p0, p0, Lkcu;->b:Ljava/lang/Object;

    .line 1116
    .line 1117
    check-cast v1, Lwyx;

    .line 1118
    .line 1119
    invoke-virtual {v0, p0, v1}, Lkcw;->a(Lkbl;Lwyx;)V

    .line 1120
    .line 1121
    .line 1122
    goto :goto_a

    .line 1123
    :pswitch_19
    iget-object v0, p0, Lkcu;->a:Ljava/lang/Object;

    .line 1124
    .line 1125
    iget-object v1, p0, Lkcu;->c:Ljava/lang/Object;

    .line 1126
    .line 1127
    check-cast v0, Landroid/view/View;

    .line 1128
    .line 1129
    invoke-interface {v1, v0}, Lqxf;->A(Landroid/view/View;)Z

    .line 1130
    .line 1131
    .line 1132
    move-result v0

    .line 1133
    if-eqz v0, :cond_1c

    .line 1134
    .line 1135
    iget-object p0, p0, Lkcu;->b:Ljava/lang/Object;

    .line 1136
    .line 1137
    check-cast p0, Landroid/view/View;

    .line 1138
    .line 1139
    invoke-virtual {p0, v3, v7}, Landroid/view/View;->performAccessibilityAction(ILandroid/os/Bundle;)Z

    .line 1140
    .line 1141
    .line 1142
    goto :goto_a

    .line 1143
    :pswitch_1a
    iget-object v0, p0, Lkcu;->a:Ljava/lang/Object;

    .line 1144
    .line 1145
    check-cast v0, Lkcv;

    .line 1146
    .line 1147
    iget-boolean v1, v0, Lkcv;->g:Z

    .line 1148
    .line 1149
    if-nez v1, :cond_1c

    .line 1150
    .line 1151
    iget-object v1, p0, Lkcu;->c:Ljava/lang/Object;

    .line 1152
    .line 1153
    iget-object p0, p0, Lkcu;->b:Ljava/lang/Object;

    .line 1154
    .line 1155
    check-cast v1, Lwyx;

    .line 1156
    .line 1157
    invoke-virtual {v0, p0, v1}, Lkcv;->a(Lkbl;Lwyx;)V

    .line 1158
    .line 1159
    .line 1160
    goto :goto_a

    .line 1161
    :cond_1b
    :goto_9
    iget-object p0, p0, Lkcu;->c:Ljava/lang/Object;

    .line 1162
    .line 1163
    check-cast v4, Lsqe;

    .line 1164
    .line 1165
    iget-object v1, v4, Lsqe;->a:Ljava/lang/Object;

    .line 1166
    .line 1167
    check-cast v1, Lnls;

    .line 1168
    .line 1169
    iget-object v1, v1, Lnls;->i:Lnoa;

    .line 1170
    .line 1171
    invoke-virtual {v1, v8}, Lnoa;->e(Z)V

    .line 1172
    .line 1173
    .line 1174
    invoke-virtual {v0, p0}, Lnlj;->a(Ljava/lang/Runnable;)V

    .line 1175
    .line 1176
    .line 1177
    :cond_1c
    :goto_a
    return-void

    .line 1178
    nop

    .line 1179
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_1a
        :pswitch_19
        :pswitch_18
        :pswitch_17
        :pswitch_16
        :pswitch_15
        :pswitch_14
        :pswitch_13
        :pswitch_12
        :pswitch_11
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

    .line 1180
    .line 1181
    .line 1182
    .line 1183
    .line 1184
    .line 1185
    .line 1186
    .line 1187
    .line 1188
    .line 1189
    .line 1190
    .line 1191
    .line 1192
    .line 1193
    .line 1194
    .line 1195
    .line 1196
    .line 1197
    .line 1198
    .line 1199
    .line 1200
    .line 1201
    .line 1202
    .line 1203
    .line 1204
    .line 1205
    .line 1206
    .line 1207
    .line 1208
    .line 1209
    .line 1210
    .line 1211
    .line 1212
    .line 1213
    .line 1214
    .line 1215
    .line 1216
    .line 1217
    .line 1218
    .line 1219
    .line 1220
    .line 1221
    .line 1222
    .line 1223
    :pswitch_data_1
    .packed-switch 0x0
        :pswitch_10
        :pswitch_f
        :pswitch_e
        :pswitch_d
        :pswitch_c
        :pswitch_b
        :pswitch_a
    .end packed-switch
.end method
