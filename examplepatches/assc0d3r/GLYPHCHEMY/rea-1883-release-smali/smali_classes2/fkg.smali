.class public final synthetic Lfkg;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;

.field public final synthetic b:Ljava/lang/Object;

.field public final synthetic c:Ljava/lang/Object;

.field public final synthetic d:Ljava/lang/Object;

.field public final synthetic e:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Lcom/google/android/material/button/MaterialButton;Ljava/lang/Runnable;Ljava/lang/Runnable;Lbwe;Landroid/animation/ValueAnimator;I)V
    .locals 0

    .line 1
    iput p6, p0, Lfkg;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lfkg;->e:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Lfkg;->b:Ljava/lang/Object;

    .line 9
    .line 10
    iput-object p3, p0, Lfkg;->c:Ljava/lang/Object;

    .line 11
    .line 12
    iput-object p4, p0, Lfkg;->a:Ljava/lang/Object;

    .line 13
    .line 14
    iput-object p5, p0, Lfkg;->d:Ljava/lang/Object;

    .line 15
    .line 16
    return-void
.end method

.method public synthetic constructor <init>(Lfjh;[B[BLjava/lang/Object;Lkti;I)V
    .locals 0

    .line 17
    iput p6, p0, Lfkg;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lfkg;->d:Ljava/lang/Object;

    iput-object p2, p0, Lfkg;->b:Ljava/lang/Object;

    iput-object p3, p0, Lfkg;->c:Ljava/lang/Object;

    iput-object p4, p0, Lfkg;->e:Ljava/lang/Object;

    iput-object p5, p0, Lfkg;->a:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Lfkk;Lktt;Lpgo;Landroid/view/inputmethod/EditorInfo;Lktf;I)V
    .locals 0

    .line 18
    iput p6, p0, Lfkg;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lfkg;->a:Ljava/lang/Object;

    iput-object p2, p0, Lfkg;->b:Ljava/lang/Object;

    iput-object p3, p0, Lfkg;->c:Ljava/lang/Object;

    iput-object p4, p0, Lfkg;->d:Ljava/lang/Object;

    iput-object p5, p0, Lfkg;->e:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Lfsp;Landroid/content/Context;Lqxf;Landroid/view/View;Lfqz;I)V
    .locals 0

    .line 19
    iput p6, p0, Lfkg;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lfkg;->b:Ljava/lang/Object;

    iput-object p2, p0, Lfkg;->d:Ljava/lang/Object;

    iput-object p3, p0, Lfkg;->c:Ljava/lang/Object;

    iput-object p4, p0, Lfkg;->a:Ljava/lang/Object;

    iput-object p5, p0, Lfkg;->e:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Liqx;Lhfd;Lsmi;Lojj;Ljava/lang/Runnable;I)V
    .locals 0

    .line 20
    iput p6, p0, Lfkg;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lfkg;->a:Ljava/lang/Object;

    iput-object p2, p0, Lfkg;->d:Ljava/lang/Object;

    iput-object p3, p0, Lfkg;->b:Ljava/lang/Object;

    iput-object p4, p0, Lfkg;->e:Ljava/lang/Object;

    iput-object p5, p0, Lfkg;->c:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final run()V
    .locals 24

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget v1, v0, Lfkg;->$cid:I

    .line 4
    .line 5
    const/4 v2, 0x1

    .line 6
    if-eqz v1, :cond_6

    .line 7
    .line 8
    if-eq v1, v2, :cond_3

    .line 9
    .line 10
    const/4 v3, 0x2

    .line 11
    if-eq v1, v3, :cond_2

    .line 12
    .line 13
    const/4 v3, 0x3

    .line 14
    if-eq v1, v3, :cond_1

    .line 15
    .line 16
    iget-object v1, v0, Lfkg;->d:Ljava/lang/Object;

    .line 17
    .line 18
    if-eqz v1, :cond_0

    .line 19
    .line 20
    iget-object v3, v0, Lfkg;->a:Ljava/lang/Object;

    .line 21
    .line 22
    check-cast v1, Lhfd;

    .line 23
    .line 24
    iget-object v4, v1, Lhfd;->a:Lhgl;

    .line 25
    .line 26
    check-cast v3, Liqx;

    .line 27
    .line 28
    iput-object v4, v3, Liqx;->q:Lhgl;

    .line 29
    .line 30
    invoke-virtual {v3}, Liqx;->B()V

    .line 31
    .line 32
    .line 33
    sget-object v4, Liqx;->a:Lxhg;

    .line 34
    .line 35
    invoke-virtual {v4}, Lxgw;->b()Lxhu;

    .line 36
    .line 37
    .line 38
    move-result-object v4

    .line 39
    check-cast v4, Lxhd;

    .line 40
    .line 41
    const/16 v5, 0x251

    .line 42
    .line 43
    const-string v6, "GenAiVoiceEditManagerImpl.java"

    .line 44
    .line 45
    const-string v7, "com/google/android/apps/inputmethod/libs/nga/impl/input/GenAiVoiceEditManagerImpl"

    .line 46
    .line 47
    const-string v8, "triggerRewriteInJarvisKeyboard"

    .line 48
    .line 49
    invoke-interface {v4, v7, v8, v5, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 50
    .line 51
    .line 52
    move-result-object v4

    .line 53
    check-cast v4, Lxhd;

    .line 54
    .line 55
    iget-object v1, v1, Lhfd;->b:Lhfl;

    .line 56
    .line 57
    iget-object v1, v1, Lhfl;->g:Labbe;

    .line 58
    .line 59
    const-string v5, "Jarvis keyboard opened by voice command: rewite type = %s [SDG]"

    .line 60
    .line 61
    invoke-interface {v4, v5, v1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 62
    .line 63
    .line 64
    sget-object v4, Lisb;->d:Lisb;

    .line 65
    .line 66
    new-array v2, v2, [Ljava/lang/Object;

    .line 67
    .line 68
    const/4 v5, 0x0

    .line 69
    aput-object v1, v2, v5

    .line 70
    .line 71
    iget-object v1, v3, Liqx;->i:Lqhw;

    .line 72
    .line 73
    invoke-interface {v1, v4, v2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 74
    .line 75
    .line 76
    :cond_0
    iget-object v1, v0, Lfkg;->c:Ljava/lang/Object;

    .line 77
    .line 78
    iget-object v2, v0, Lfkg;->e:Ljava/lang/Object;

    .line 79
    .line 80
    iget-object v0, v0, Lfkg;->b:Ljava/lang/Object;

    .line 81
    .line 82
    check-cast v2, Lojj;

    .line 83
    .line 84
    invoke-interface {v0, v2}, Lsmi;->f(Lojj;)V

    .line 85
    .line 86
    .line 87
    if-eqz v1, :cond_b

    .line 88
    .line 89
    invoke-interface {v1}, Ljava/lang/Runnable;->run()V

    .line 90
    .line 91
    .line 92
    return-void

    .line 93
    :cond_1
    iget-object v1, v0, Lfkg;->e:Ljava/lang/Object;

    .line 94
    .line 95
    sget v2, Lhtt;->z:I

    .line 96
    .line 97
    iget-object v2, v0, Lfkg;->b:Ljava/lang/Object;

    .line 98
    .line 99
    move-object v3, v1

    .line 100
    check-cast v3, Lcom/google/android/material/button/MaterialButton;

    .line 101
    .line 102
    invoke-virtual {v3, v2}, Lcom/google/android/material/button/MaterialButton;->removeCallbacks(Ljava/lang/Runnable;)Z

    .line 103
    .line 104
    .line 105
    iget-object v2, v0, Lfkg;->c:Ljava/lang/Object;

    .line 106
    .line 107
    invoke-virtual {v3, v2}, Lcom/google/android/material/button/MaterialButton;->removeCallbacks(Ljava/lang/Runnable;)Z

    .line 108
    .line 109
    .line 110
    iget-object v2, v0, Lfkg;->a:Ljava/lang/Object;

    .line 111
    .line 112
    check-cast v2, Lbvz;

    .line 113
    .line 114
    invoke-virtual {v2}, Lbvz;->d()V

    .line 115
    .line 116
    .line 117
    iget-object v0, v0, Lfkg;->d:Ljava/lang/Object;

    .line 118
    .line 119
    check-cast v0, Landroid/animation/ValueAnimator;

    .line 120
    .line 121
    invoke-virtual {v0}, Landroid/animation/ValueAnimator;->removeAllListeners()V

    .line 122
    .line 123
    .line 124
    invoke-virtual {v0}, Landroid/animation/ValueAnimator;->cancel()V

    .line 125
    .line 126
    .line 127
    check-cast v1, Landroid/view/View;

    .line 128
    .line 129
    const/4 v0, -0x2

    .line 130
    invoke-static {v1, v0}, Lhtt;->O(Landroid/view/View;I)V

    .line 131
    .line 132
    .line 133
    return-void

    .line 134
    :cond_2
    iget-object v1, v0, Lfkg;->e:Ljava/lang/Object;

    .line 135
    .line 136
    iget-object v2, v0, Lfkg;->a:Ljava/lang/Object;

    .line 137
    .line 138
    iget-object v3, v0, Lfkg;->c:Ljava/lang/Object;

    .line 139
    .line 140
    iget-object v4, v0, Lfkg;->d:Ljava/lang/Object;

    .line 141
    .line 142
    iget-object v0, v0, Lfkg;->b:Ljava/lang/Object;

    .line 143
    .line 144
    check-cast v0, Lfsp;

    .line 145
    .line 146
    check-cast v4, Landroid/content/Context;

    .line 147
    .line 148
    check-cast v2, Landroid/view/View;

    .line 149
    .line 150
    check-cast v1, Lfqz;

    .line 151
    .line 152
    invoke-virtual {v0, v4, v3, v2, v1}, Lfsp;->E(Landroid/content/Context;Lqxf;Landroid/view/View;Lfqz;)V

    .line 153
    .line 154
    .line 155
    return-void

    .line 156
    :cond_3
    iget-object v1, v0, Lfkg;->d:Ljava/lang/Object;

    .line 157
    .line 158
    check-cast v1, Lfjh;

    .line 159
    .line 160
    iget-object v1, v1, Lfjh;->e:Lkrm;

    .line 161
    .line 162
    iget-object v3, v0, Lfkg;->a:Ljava/lang/Object;

    .line 163
    .line 164
    const-string v4, "retryParallelBatchRecognition"

    .line 165
    .line 166
    if-eqz v1, :cond_5

    .line 167
    .line 168
    iget-object v5, v0, Lfkg;->e:Ljava/lang/Object;

    .line 169
    .line 170
    sget-object v6, Lkrm;->a:Lxhg;

    .line 171
    .line 172
    invoke-virtual {v6}, Lxgw;->b()Lxhu;

    .line 173
    .line 174
    .line 175
    move-result-object v6

    .line 176
    check-cast v6, Lxhd;

    .line 177
    .line 178
    const/16 v7, 0x10e

    .line 179
    .line 180
    const-string v8, "VoiceInputHandler.java"

    .line 181
    .line 182
    const-string v9, "com/google/android/apps/inputmethod/libs/voiceime/VoiceInputHandler"

    .line 183
    .line 184
    invoke-interface {v6, v9, v4, v7, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 185
    .line 186
    .line 187
    move-result-object v6

    .line 188
    check-cast v6, Lxhd;

    .line 189
    .line 190
    const-string v7, "retryParallelBatchRecognition() [AD]"

    .line 191
    .line 192
    invoke-interface {v6, v7}, Lxhd;->t(Ljava/lang/String;)V

    .line 193
    .line 194
    .line 195
    iget-object v6, v1, Lkrm;->f:Landroid/view/inputmethod/EditorInfo;

    .line 196
    .line 197
    iget-object v8, v1, Lkrm;->d:Lkrl;

    .line 198
    .line 199
    invoke-virtual {v8, v6, v5}, Lkrl;->s(Landroid/view/inputmethod/EditorInfo;Ljava/lang/Object;)Lktt;

    .line 200
    .line 201
    .line 202
    move-result-object v5

    .line 203
    sget-object v6, Lkrz;->a:Lxhg;

    .line 204
    .line 205
    invoke-virtual {v6}, Lxgw;->b()Lxhu;

    .line 206
    .line 207
    .line 208
    move-result-object v6

    .line 209
    check-cast v6, Lxhd;

    .line 210
    .line 211
    const/16 v8, 0x11c

    .line 212
    .line 213
    const-string v9, "VoiceInputManagerWrapper.java"

    .line 214
    .line 215
    const-string v10, "com/google/android/apps/inputmethod/libs/voiceime/VoiceInputManagerWrapper"

    .line 216
    .line 217
    invoke-interface {v6, v10, v4, v8, v9}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 218
    .line 219
    .line 220
    move-result-object v4

    .line 221
    check-cast v4, Lxhd;

    .line 222
    .line 223
    invoke-interface {v4, v7}, Lxhd;->t(Ljava/lang/String;)V

    .line 224
    .line 225
    .line 226
    iget-object v4, v1, Lkrm;->e:Lkrz;

    .line 227
    .line 228
    invoke-virtual {v4}, Lkrz;->b()Lkrx;

    .line 229
    .line 230
    .line 231
    move-result-object v6

    .line 232
    if-nez v6, :cond_4

    .line 233
    .line 234
    iget-object v1, v1, Lkrm;->c:Lsmh;

    .line 235
    .line 236
    iget-object v6, v4, Lkrz;->b:Landroid/content/Context;

    .line 237
    .line 238
    invoke-virtual {v4, v6, v1}, Lkrz;->a(Landroid/content/Context;Lsmh;)Lkrx;

    .line 239
    .line 240
    .line 241
    move-result-object v6

    .line 242
    invoke-virtual {v4, v6}, Lkrz;->d(Lkrx;)V

    .line 243
    .line 244
    .line 245
    :cond_4
    iget-object v1, v0, Lfkg;->c:Ljava/lang/Object;

    .line 246
    .line 247
    iget-object v0, v0, Lfkg;->b:Ljava/lang/Object;

    .line 248
    .line 249
    iget-boolean v4, v5, Lktt;->g:Z

    .line 250
    .line 251
    iget-object v7, v6, Lkrx;->B:Lsmi;

    .line 252
    .line 253
    invoke-interface {v7}, Lsmi;->c()Lpfg;

    .line 254
    .line 255
    .line 256
    move-result-object v7

    .line 257
    invoke-static {v7, v4}, Lfhz;->a(Lpfg;Z)Lpgo;

    .line 258
    .line 259
    .line 260
    move-result-object v4

    .line 261
    new-instance v7, Lktr;

    .line 262
    .line 263
    invoke-direct {v7, v5}, Lktr;-><init>(Lktt;)V

    .line 264
    .line 265
    .line 266
    iput-object v4, v7, Lktr;->e:Lpgo;

    .line 267
    .line 268
    invoke-virtual {v7}, Lktr;->a()Lktt;

    .line 269
    .line 270
    .line 271
    move-result-object v9

    .line 272
    iput-object v9, v6, Lkrx;->w:Lktt;

    .line 273
    .line 274
    sget-object v4, Lktg;->d:Lktg;

    .line 275
    .line 276
    iput-object v4, v6, Lkrx;->x:Lktg;

    .line 277
    .line 278
    iget-boolean v4, v9, Lktt;->n:Z

    .line 279
    .line 280
    iput-boolean v4, v6, Lkrx;->E:Z

    .line 281
    .line 282
    iput-boolean v2, v6, Lkrx;->F:Z

    .line 283
    .line 284
    iget-object v13, v6, Lkrx;->j:Lksl;

    .line 285
    .line 286
    invoke-virtual {v13, v2}, Lksl;->b(Z)V

    .line 287
    .line 288
    .line 289
    invoke-virtual {v6}, Lkrx;->a()Lkrw;

    .line 290
    .line 291
    .line 292
    move-result-object v2

    .line 293
    new-instance v12, Lkrt;

    .line 294
    .line 295
    invoke-direct {v12, v6, v3}, Lkrt;-><init>(Lkrx;Lkti;)V

    .line 296
    .line 297
    .line 298
    iget-object v8, v6, Lkrx;->h:Lkqt;

    .line 299
    .line 300
    iput-object v9, v8, Lkqt;->h:Lktt;

    .line 301
    .line 302
    new-instance v14, Lkqs;

    .line 303
    .line 304
    invoke-direct {v14, v8, v9, v13, v2}, Lkqs;-><init>(Lkqt;Lktt;Lksl;Lktf;)V

    .line 305
    .line 306
    .line 307
    new-instance v7, Lkqp;

    .line 308
    .line 309
    move-object v10, v0

    .line 310
    check-cast v10, [B

    .line 311
    .line 312
    move-object v11, v1

    .line 313
    check-cast v11, [B

    .line 314
    .line 315
    invoke-direct/range {v7 .. v14}, Lkqp;-><init>(Lkqt;Lktt;[B[BLkti;Lksl;Lktf;)V

    .line 316
    .line 317
    .line 318
    iget-object v0, v8, Lkqt;->b:Ljava/util/concurrent/ExecutorService;

    .line 319
    .line 320
    invoke-interface {v0, v7}, Ljava/util/concurrent/ExecutorService;->execute(Ljava/lang/Runnable;)V

    .line 321
    .line 322
    .line 323
    return-void

    .line 324
    :cond_5
    sget-object v0, Lfjh;->a:Lxhg;

    .line 325
    .line 326
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 327
    .line 328
    .line 329
    move-result-object v0

    .line 330
    check-cast v0, Lxhd;

    .line 331
    .line 332
    const/16 v1, 0x14c

    .line 333
    .line 334
    const-string v2, "AgenticVoiceInputHandlerWrapper.java"

    .line 335
    .line 336
    const-string v5, "com/google/android/apps/inputmethod/libs/agenticdictation/extension/AgenticVoiceInputHandlerWrapper"

    .line 337
    .line 338
    invoke-interface {v0, v5, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 339
    .line 340
    .line 341
    move-result-object v0

    .line 342
    check-cast v0, Lxhd;

    .line 343
    .line 344
    const-string v1, "voiceInputHandler is null"

    .line 345
    .line 346
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 347
    .line 348
    .line 349
    new-instance v0, Lktn;

    .line 350
    .line 351
    sget-object v6, Lktj;->c:Lktj;

    .line 352
    .line 353
    new-instance v4, Lktk;

    .line 354
    .line 355
    sget-object v5, Lktl;->a:Lktl;

    .line 356
    .line 357
    const/4 v8, 0x0

    .line 358
    const/4 v9, 0x0

    .line 359
    const/4 v7, 0x0

    .line 360
    invoke-direct/range {v4 .. v9}, Lktk;-><init>(Lktl;Lktj;Lj$/time/Duration;Lj$/time/Duration;Lkte;)V

    .line 361
    .line 362
    .line 363
    move-object v1, v4

    .line 364
    new-instance v4, Lktk;

    .line 365
    .line 366
    invoke-direct/range {v4 .. v9}, Lktk;-><init>(Lktl;Lktj;Lj$/time/Duration;Lj$/time/Duration;Lkte;)V

    .line 367
    .line 368
    .line 369
    sget-object v2, Lktm;->e:Lktm;

    .line 370
    .line 371
    invoke-direct {v0, v1, v4, v2}, Lktn;-><init>(Lktk;Lktk;Lktm;)V

    .line 372
    .line 373
    .line 374
    invoke-interface {v3, v0}, Lkti;->a(Lktn;)V

    .line 375
    .line 376
    .line 377
    return-void

    .line 378
    :cond_6
    iget-object v1, v0, Lfkg;->a:Ljava/lang/Object;

    .line 379
    .line 380
    move-object v3, v1

    .line 381
    check-cast v3, Lfkk;

    .line 382
    .line 383
    iget-object v4, v3, Lfkk;->h:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 384
    .line 385
    iget-object v5, v0, Lfkg;->e:Ljava/lang/Object;

    .line 386
    .line 387
    iget-object v6, v0, Lfkg;->d:Ljava/lang/Object;

    .line 388
    .line 389
    iget-object v7, v0, Lfkg;->c:Ljava/lang/Object;

    .line 390
    .line 391
    invoke-virtual {v4}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 392
    .line 393
    .line 394
    move-result v4

    .line 395
    if-eqz v4, :cond_b

    .line 396
    .line 397
    const-string v13, "JetsonLiteRecognizer.java"

    .line 398
    .line 399
    :try_start_0
    move-object v4, v1

    .line 400
    check-cast v4, Lfkk;

    .line 401
    .line 402
    invoke-virtual {v4}, Lfkk;->c()V

    .line 403
    .line 404
    .line 405
    move-object v4, v1

    .line 406
    check-cast v4, Lfkk;

    .line 407
    .line 408
    invoke-virtual {v4}, Lfkk;->f()V

    .line 409
    .line 410
    .line 411
    invoke-static {}, Lswj;->b()Ljava/io/InputStream;

    .line 412
    .line 413
    .line 414
    move-result-object v16

    .line 415
    sget-object v4, Lsms;->B:Lomh;

    .line 416
    .line 417
    invoke-interface {v4}, Lomh;->g()Ljava/lang/Object;

    .line 418
    .line 419
    .line 420
    move-result-object v4

    .line 421
    check-cast v4, Ljava/lang/Boolean;

    .line 422
    .line 423
    invoke-virtual {v4}, Ljava/lang/Boolean;->booleanValue()Z

    .line 424
    .line 425
    .line 426
    move-result v4

    .line 427
    if-eqz v4, :cond_7

    .line 428
    .line 429
    move-object/from16 v4, v16

    .line 430
    .line 431
    check-cast v4, Labnj;

    .line 432
    .line 433
    invoke-virtual {v4}, Labnj;->a()I

    .line 434
    .line 435
    .line 436
    move-result v4

    .line 437
    if-lez v4, :cond_7

    .line 438
    .line 439
    new-instance v8, Lsmd;

    .line 440
    .line 441
    move-object v9, v1

    .line 442
    check-cast v9, Lfkk;

    .line 443
    .line 444
    iget-object v9, v9, Lfkk;->b:Landroid/content/Context;

    .line 445
    .line 446
    new-instance v10, Lkuk;

    .line 447
    .line 448
    invoke-direct {v10, v1, v2}, Lkuk;-><init>(Ljava/lang/Object;I)V

    .line 449
    .line 450
    .line 451
    invoke-direct {v8, v9, v4, v10}, Lsmd;-><init>(Landroid/content/Context;ILsmb;)V

    .line 452
    .line 453
    .line 454
    move-object v4, v1

    .line 455
    check-cast v4, Lfkk;

    .line 456
    .line 457
    iput-object v8, v4, Lfkk;->g:Lsmd;

    .line 458
    .line 459
    move-object v4, v1

    .line 460
    check-cast v4, Lfkk;

    .line 461
    .line 462
    iget-object v4, v4, Lfkk;->g:Lsmd;

    .line 463
    .line 464
    invoke-virtual {v4}, Lsmd;->b()V

    .line 465
    .line 466
    .line 467
    move-object v4, v1

    .line 468
    check-cast v4, Lfkk;

    .line 469
    .line 470
    iget-object v4, v4, Lfkk;->i:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 471
    .line 472
    invoke-virtual {v4}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 473
    .line 474
    .line 475
    move-result v4

    .line 476
    if-eqz v4, :cond_7

    .line 477
    .line 478
    move-object v0, v1

    .line 479
    check-cast v0, Lfkk;

    .line 480
    .line 481
    invoke-virtual {v0}, Lfkk;->k()V

    .line 482
    .line 483
    .line 484
    invoke-virtual/range {v16 .. v16}, Ljava/io/InputStream;->close()V

    .line 485
    .line 486
    .line 487
    move-object v0, v1

    .line 488
    check-cast v0, Lfkk;

    .line 489
    .line 490
    iget-object v0, v0, Lfkk;->m:Lslz;

    .line 491
    .line 492
    invoke-virtual {v0}, Lslz;->c()V

    .line 493
    .line 494
    .line 495
    check-cast v1, Lfkk;

    .line 496
    .line 497
    invoke-virtual {v1}, Lfkk;->e()V
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_2

    .line 498
    .line 499
    .line 500
    return-void

    .line 501
    :cond_7
    iget-object v4, v3, Lfkk;->m:Lslz;

    .line 502
    .line 503
    invoke-virtual {v4}, Lslz;->a()Ljava/io/OutputStream;

    .line 504
    .line 505
    .line 506
    move-result-object v17

    .line 507
    invoke-virtual {v4}, Lslz;->b()Ljava/io/OutputStream;

    .line 508
    .line 509
    .line 510
    move-result-object v18

    .line 511
    if-nez v17, :cond_8

    .line 512
    .line 513
    if-nez v18, :cond_8

    .line 514
    .line 515
    move-object/from16 v15, v16

    .line 516
    .line 517
    goto :goto_0

    .line 518
    :cond_8
    iget-object v15, v3, Lfkk;->b:Landroid/content/Context;

    .line 519
    .line 520
    new-instance v14, Lfjs;

    .line 521
    .line 522
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 523
    .line 524
    .line 525
    new-instance v8, Lffl;

    .line 526
    .line 527
    const/16 v9, 0x14

    .line 528
    .line 529
    invoke-direct {v8, v4, v9}, Lffl;-><init>(Ljava/lang/Object;I)V

    .line 530
    .line 531
    .line 532
    move-object/from16 v19, v8

    .line 533
    .line 534
    invoke-direct/range {v14 .. v19}, Lfjs;-><init>(Landroid/content/Context;Ljava/io/InputStream;Ljava/io/OutputStream;Ljava/io/OutputStream;Ljava/lang/Runnable;)V

    .line 535
    .line 536
    .line 537
    move-object v15, v14

    .line 538
    :goto_0
    iget-object v0, v0, Lfkg;->b:Ljava/lang/Object;

    .line 539
    .line 540
    iput-object v15, v3, Lfkk;->f:Ljava/io/InputStream;

    .line 541
    .line 542
    check-cast v0, Lktt;

    .line 543
    .line 544
    iget-object v4, v0, Lktt;->b:Lskw;

    .line 545
    .line 546
    if-eqz v4, :cond_9

    .line 547
    .line 548
    invoke-virtual {v4}, Lskw;->t()Ljava/util/Locale;

    .line 549
    .line 550
    .line 551
    move-result-object v4

    .line 552
    goto :goto_1

    .line 553
    :cond_9
    invoke-static {}, Ljava/util/Locale;->getDefault()Ljava/util/Locale;

    .line 554
    .line 555
    .line 556
    move-result-object v4

    .line 557
    :goto_1
    move-object/from16 v16, v4

    .line 558
    .line 559
    invoke-static {v0}, Lfkk;->b(Lktt;)Lwyx;

    .line 560
    .line 561
    .line 562
    move-result-object v17

    .line 563
    const/4 v4, 0x0

    .line 564
    :try_start_1
    new-instance v0, Ltli;

    .line 565
    .line 566
    move-object v8, v1

    .line 567
    check-cast v8, Lfkk;

    .line 568
    .line 569
    iget-object v8, v8, Lfkk;->b:Landroid/content/Context;

    .line 570
    .line 571
    invoke-direct {v0, v8}, Ltli;-><init>(Landroid/content/Context;)V

    .line 572
    .line 573
    .line 574
    move-object v8, v1

    .line 575
    check-cast v8, Lfkk;

    .line 576
    .line 577
    iput-object v0, v8, Lfkk;->l:Ltli;

    .line 578
    .line 579
    move-object v0, v1

    .line 580
    check-cast v0, Lfkk;

    .line 581
    .line 582
    iget-object v0, v0, Lfkk;->l:Ltli;

    .line 583
    .line 584
    const-string v8, "audio/wav"

    .line 585
    .line 586
    sget-object v9, Ltln;->f:Ltln;

    .line 587
    .line 588
    invoke-virtual {v0, v8, v9}, Ltli;->c(Ljava/lang/String;Ltln;)V
    :try_end_1
    .catch Ljava/lang/RuntimeException; {:try_start_1 .. :try_end_1} :catch_0

    .line 589
    .line 590
    .line 591
    goto :goto_2

    .line 592
    :catch_0
    move-exception v0

    .line 593
    move-object v14, v0

    .line 594
    sget-object v0, Lfkk;->a:Lxhg;

    .line 595
    .line 596
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 597
    .line 598
    .line 599
    move-result-object v8

    .line 600
    const-string v11, "startRecognitionInternal"

    .line 601
    .line 602
    const/16 v12, 0xc7

    .line 603
    .line 604
    const-string v9, "Failed to start audio dumper"

    .line 605
    .line 606
    const-string v10, "com/google/android/apps/inputmethod/libs/agenticdictation/lite/JetsonLiteRecognizer"

    .line 607
    .line 608
    invoke-static/range {v8 .. v14}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 609
    .line 610
    .line 611
    iput-object v4, v3, Lfkk;->l:Ltli;

    .line 612
    .line 613
    :goto_2
    :try_start_2
    move-object v0, v1

    .line 614
    check-cast v0, Lfkk;

    .line 615
    .line 616
    iget-object v14, v0, Lfkk;->d:Lfkd;

    .line 617
    .line 618
    new-instance v0, Lfkh;

    .line 619
    .line 620
    move-object v8, v1

    .line 621
    check-cast v8, Lfkk;

    .line 622
    .line 623
    invoke-direct {v0, v8, v5}, Lfkh;-><init>(Lfkk;Lktf;)V

    .line 624
    .line 625
    .line 626
    move-object v8, v1

    .line 627
    check-cast v8, Lfkk;

    .line 628
    .line 629
    iget-object v8, v8, Lfkk;->l:Ltli;

    .line 630
    .line 631
    move-object/from16 v18, v7

    .line 632
    .line 633
    check-cast v18, Lpgo;

    .line 634
    .line 635
    move-object/from16 v19, v6

    .line 636
    .line 637
    check-cast v19, Landroid/view/inputmethod/EditorInfo;

    .line 638
    .line 639
    const/16 v20, 0x1

    .line 640
    .line 641
    const/16 v21, 0x2

    .line 642
    .line 643
    move-object/from16 v22, v0

    .line 644
    .line 645
    move-object/from16 v23, v8

    .line 646
    .line 647
    invoke-virtual/range {v14 .. v23}, Lfkd;->b(Ljava/io/InputStream;Ljava/util/Locale;Lwyx;Lpgo;Landroid/view/inputmethod/EditorInfo;ZILfkc;Ltli;)Lycb;

    .line 648
    .line 649
    .line 650
    move-result-object v0

    .line 651
    check-cast v1, Lfkk;

    .line 652
    .line 653
    iput-object v0, v1, Lfkk;->k:Lycb;
    :try_end_2
    .catch Ljava/lang/RuntimeException; {:try_start_2 .. :try_end_2} :catch_1

    .line 654
    .line 655
    invoke-interface {v5}, Lktf;->g()V

    .line 656
    .line 657
    .line 658
    invoke-interface {v5}, Lktf;->a()V

    .line 659
    .line 660
    .line 661
    iget-object v1, v3, Lfkk;->j:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 662
    .line 663
    invoke-virtual {v1, v2}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 664
    .line 665
    .line 666
    iget-object v1, v3, Lfkk;->i:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 667
    .line 668
    invoke-virtual {v1}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 669
    .line 670
    .line 671
    move-result v1

    .line 672
    if-eqz v1, :cond_a

    .line 673
    .line 674
    invoke-virtual {v3}, Lfkk;->e()V

    .line 675
    .line 676
    .line 677
    :cond_a
    new-instance v1, Lfkj;

    .line 678
    .line 679
    invoke-direct {v1, v3, v5, v2, v4}, Lfkj;-><init>(Lfkk;Lktf;I[B)V

    .line 680
    .line 681
    .line 682
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 683
    .line 684
    .line 685
    move-result-object v2

    .line 686
    iget-object v2, v2, Lnqa;->c:Lycf;

    .line 687
    .line 688
    invoke-static {v0, v1, v2}, Lxku;->au(Lycb;Lybn;Ljava/util/concurrent/Executor;)V

    .line 689
    .line 690
    .line 691
    goto :goto_3

    .line 692
    :catch_1
    move-exception v0

    .line 693
    move-object v14, v0

    .line 694
    sget-object v0, Lfkk;->a:Lxhg;

    .line 695
    .line 696
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 697
    .line 698
    .line 699
    move-result-object v8

    .line 700
    const-string v11, "startRecognitionInternal"

    .line 701
    .line 702
    const/16 v12, 0xe4

    .line 703
    .line 704
    const-string v9, "Failed to start JetsonLite recognition."

    .line 705
    .line 706
    const-string v10, "com/google/android/apps/inputmethod/libs/agenticdictation/lite/JetsonLiteRecognizer"

    .line 707
    .line 708
    invoke-static/range {v8 .. v14}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 709
    .line 710
    .line 711
    invoke-virtual {v3}, Lfkk;->c()V

    .line 712
    .line 713
    .line 714
    invoke-virtual {v3}, Lfkk;->h()V

    .line 715
    .line 716
    .line 717
    sget-object v0, Lkte;->e:Lkte;

    .line 718
    .line 719
    invoke-interface {v5, v0}, Lktf;->b(Lkte;)V

    .line 720
    .line 721
    .line 722
    goto :goto_3

    .line 723
    :catch_2
    move-exception v0

    .line 724
    move-object v14, v0

    .line 725
    sget-object v0, Lfkk;->a:Lxhg;

    .line 726
    .line 727
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 728
    .line 729
    .line 730
    move-result-object v8

    .line 731
    const-string v11, "startRecognitionInternal"

    .line 732
    .line 733
    const/16 v12, 0xb2

    .line 734
    .line 735
    const-string v9, "Failed to create MicrophoneInputStream [Lite]"

    .line 736
    .line 737
    const-string v10, "com/google/android/apps/inputmethod/libs/agenticdictation/lite/JetsonLiteRecognizer"

    .line 738
    .line 739
    invoke-static/range {v8 .. v14}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 740
    .line 741
    .line 742
    sget-object v0, Lkte;->a:Lkte;

    .line 743
    .line 744
    invoke-interface {v5, v0}, Lktf;->b(Lkte;)V

    .line 745
    .line 746
    .line 747
    :cond_b
    :goto_3
    return-void
.end method
