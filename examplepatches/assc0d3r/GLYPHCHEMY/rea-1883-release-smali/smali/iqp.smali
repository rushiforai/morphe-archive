.class public final Liqp;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lsmk;


# static fields
.field private static final a:Lxhg;


# instance fields
.field private final b:Liqm;

.field private final c:Lirj;

.field private final d:Lwsj;

.field private final e:Lwsj;

.field private final f:Litc;

.field private volatile g:Lsmk;

.field private h:Landroid/view/inputmethod/EditorInfo;

.field private i:Z

.field private j:Lqge;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/nga/impl/NgaVoiceInputHandlerSwitcher"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Liqp;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Liqm;Lirj;Lwsj;Lwsj;Litc;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Liqp;->b:Liqm;

    .line 5
    .line 6
    iput-object p2, p0, Liqp;->c:Lirj;

    .line 7
    .line 8
    iput-object p3, p0, Liqp;->d:Lwsj;

    .line 9
    .line 10
    iput-object p4, p0, Liqp;->e:Lwsj;

    .line 11
    .line 12
    iput-object p5, p0, Liqp;->f:Litc;

    .line 13
    .line 14
    return-void
.end method


# virtual methods
.method public final a(Landroid/view/inputmethod/EditorInfo;Z)V
    .locals 1

    .line 1
    iput-object p1, p0, Liqp;->h:Landroid/view/inputmethod/EditorInfo;

    .line 2
    .line 3
    iput-boolean p2, p0, Liqp;->i:Z

    .line 4
    .line 5
    iget-object v0, p0, Liqp;->g:Lsmk;

    .line 6
    .line 7
    if-nez v0, :cond_0

    .line 8
    .line 9
    iget-object p0, p0, Liqp;->c:Lirj;

    .line 10
    .line 11
    invoke-virtual {p0, p1, p2}, Lirj;->f(Landroid/view/inputmethod/EditorInfo;Z)V

    .line 12
    .line 13
    .line 14
    goto :goto_0

    .line 15
    :cond_0
    invoke-interface {v0, p1, p2}, Lsmk;->a(Landroid/view/inputmethod/EditorInfo;Z)V

    .line 16
    .line 17
    .line 18
    :goto_0
    return-void
.end method

.method public final synthetic b()V
    .locals 0

    .line 1
    return-void
.end method

.method public final c(Lsna;)V
    .locals 1

    .line 1
    iget-object v0, p0, Liqp;->g:Lsmk;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    iget-object p0, p0, Liqp;->c:Lirj;

    .line 6
    .line 7
    invoke-virtual {p0, p1}, Lirj;->g(Lsna;)V

    .line 8
    .line 9
    .line 10
    goto :goto_0

    .line 11
    :cond_0
    invoke-interface {v0, p1}, Lsmk;->c(Lsna;)V

    .line 12
    .line 13
    .line 14
    :goto_0
    return-void
.end method

.method public final d(Lqge;)V
    .locals 1

    .line 1
    iput-object p1, p0, Liqp;->j:Lqge;

    .line 2
    .line 3
    iget-object v0, p0, Liqp;->g:Lsmk;

    .line 4
    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    iget-object p0, p0, Liqp;->c:Lirj;

    .line 8
    .line 9
    invoke-virtual {p0}, Lirj;->d()V

    .line 10
    .line 11
    .line 12
    goto :goto_0

    .line 13
    :cond_0
    invoke-interface {v0, p1}, Lsmk;->d(Lqge;)V

    .line 14
    .line 15
    .line 16
    :goto_0
    return-void
.end method

.method public final e(Z)V
    .locals 1

    .line 1
    iget-object v0, p0, Liqp;->g:Lsmk;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    iget-object p0, p0, Liqp;->c:Lirj;

    .line 6
    .line 7
    iget-object p0, p0, Lirj;->h:Lcom/google/android/apps/inputmethod/libs/nga/impl/input/NgaInputManager;

    .line 8
    .line 9
    if-eqz p0, :cond_1

    .line 10
    .line 11
    iput-boolean p1, p0, Lcom/google/android/apps/inputmethod/libs/nga/impl/input/NgaInputManager;->s:Z

    .line 12
    .line 13
    goto :goto_0

    .line 14
    :cond_0
    invoke-interface {v0, p1}, Lsmk;->e(Z)V

    .line 15
    .line 16
    .line 17
    :cond_1
    :goto_0
    return-void
.end method

.method public final f(Lsmj;)V
    .locals 1

    .line 1
    iget-object v0, p0, Liqp;->g:Lsmk;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    iget-object p0, p0, Liqp;->c:Lirj;

    .line 6
    .line 7
    invoke-virtual {p0, p1}, Lirj;->i(Lsmj;)V

    .line 8
    .line 9
    .line 10
    goto :goto_0

    .line 11
    :cond_0
    invoke-interface {v0, p1}, Lsmk;->f(Lsmj;)V

    .line 12
    .line 13
    .line 14
    :goto_0
    return-void
.end method

.method public final g(Lojj;)Z
    .locals 25

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    iget-object v2, v1, Lojj;->b:[Lqey;

    .line 6
    .line 7
    const/4 v3, 0x0

    .line 8
    aget-object v2, v2, v3

    .line 9
    .line 10
    iget v2, v2, Lqey;->c:I

    .line 11
    .line 12
    iget-object v4, v0, Liqp;->e:Lwsj;

    .line 13
    .line 14
    invoke-interface {v4}, Lwsj;->get()Ljava/lang/Object;

    .line 15
    .line 16
    .line 17
    move-result-object v4

    .line 18
    const/16 v6, -0x273a

    .line 19
    .line 20
    if-ne v2, v6, :cond_0

    .line 21
    .line 22
    const/4 v2, 0x1

    .line 23
    goto :goto_0

    .line 24
    :cond_0
    move v2, v3

    .line 25
    :goto_0
    if-eqz v2, :cond_1

    .line 26
    .line 27
    iget-object v7, v0, Liqp;->c:Lirj;

    .line 28
    .line 29
    move-object v8, v4

    .line 30
    check-cast v8, Lipm;

    .line 31
    .line 32
    invoke-virtual {v7, v8}, Lirj;->k(Lipm;)Z

    .line 33
    .line 34
    .line 35
    move-result v7

    .line 36
    if-eqz v7, :cond_1

    .line 37
    .line 38
    invoke-virtual {v0}, Liqp;->k()V

    .line 39
    .line 40
    .line 41
    :cond_1
    iget-object v7, v0, Liqp;->g:Lsmk;

    .line 42
    .line 43
    const-string v8, "NgaVoiceInputHandlerSwitcher.java"

    .line 44
    .line 45
    const-string v9, "com/google/android/apps/inputmethod/libs/nga/impl/NgaVoiceInputHandlerSwitcher"

    .line 46
    .line 47
    const-string v10, "handle"

    .line 48
    .line 49
    if-nez v7, :cond_1d

    .line 50
    .line 51
    iget-object v12, v0, Liqp;->c:Lirj;

    .line 52
    .line 53
    iget-object v4, v1, Lojj;->b:[Lqey;

    .line 54
    .line 55
    aget-object v14, v4, v3

    .line 56
    .line 57
    iget v4, v14, Lqey;->c:I

    .line 58
    .line 59
    const/16 v7, -0x277c

    .line 60
    .line 61
    if-eq v4, v7, :cond_16

    .line 62
    .line 63
    const/16 v7, -0x2752

    .line 64
    .line 65
    const-string v15, "NgaVoiceInputHandler.java"

    .line 66
    .line 67
    const-string v13, "com/google/android/apps/inputmethod/libs/nga/impl/input/NgaVoiceInputHandler"

    .line 68
    .line 69
    if-eq v4, v7, :cond_15

    .line 70
    .line 71
    if-ne v4, v6, :cond_2

    .line 72
    .line 73
    sget-object v4, Lirj;->a:Lxhg;

    .line 74
    .line 75
    invoke-virtual {v4}, Lxgw;->b()Lxhu;

    .line 76
    .line 77
    .line 78
    move-result-object v6

    .line 79
    check-cast v6, Lxhd;

    .line 80
    .line 81
    const/16 v7, 0x1bf

    .line 82
    .line 83
    invoke-interface {v6, v13, v10, v7, v15}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 84
    .line 85
    .line 86
    move-result-object v6

    .line 87
    check-cast v6, Lxhd;

    .line 88
    .line 89
    const-string v7, "Handling LAUNCH_VOICE_IME [SDG]"

    .line 90
    .line 91
    invoke-interface {v6, v7}, Lxhd;->t(Ljava/lang/String;)V

    .line 92
    .line 93
    .line 94
    iget-object v6, v12, Lirj;->e:Lwsj;

    .line 95
    .line 96
    invoke-interface {v6}, Lwsj;->get()Ljava/lang/Object;

    .line 97
    .line 98
    .line 99
    move-result-object v6

    .line 100
    sget-object v7, Lsnk;->Q:Lomh;

    .line 101
    .line 102
    invoke-interface {v7}, Lomh;->g()Ljava/lang/Object;

    .line 103
    .line 104
    .line 105
    move-result-object v10

    .line 106
    check-cast v10, Ljava/lang/Boolean;

    .line 107
    .line 108
    invoke-virtual {v10}, Ljava/lang/Boolean;->booleanValue()Z

    .line 109
    .line 110
    .line 111
    move-result v10

    .line 112
    const-string v5, "handleLaunchVoice"

    .line 113
    .line 114
    if-nez v10, :cond_3

    .line 115
    .line 116
    iget-object v10, v12, Lirj;->n:Llut;

    .line 117
    .line 118
    invoke-virtual {v10}, Llut;->H()Z

    .line 119
    .line 120
    .line 121
    move-result v10

    .line 122
    if-nez v10, :cond_3

    .line 123
    .line 124
    invoke-virtual {v4}, Lxgw;->b()Lxhu;

    .line 125
    .line 126
    .line 127
    move-result-object v4

    .line 128
    check-cast v4, Lxhd;

    .line 129
    .line 130
    const/16 v6, 0x226

    .line 131
    .line 132
    invoke-interface {v4, v13, v5, v6, v15}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 133
    .line 134
    .line 135
    move-result-object v4

    .line 136
    check-cast v4, Lxhd;

    .line 137
    .line 138
    const-string v5, "handleLaunchVoice - Enhanced voice typing is disabled. [SDG]"

    .line 139
    .line 140
    invoke-interface {v4, v5}, Lxhd;->t(Ljava/lang/String;)V

    .line 141
    .line 142
    .line 143
    :cond_2
    move/from16 v17, v2

    .line 144
    .line 145
    move v7, v3

    .line 146
    const/4 v3, 0x2

    .line 147
    const/4 v6, 0x3

    .line 148
    goto :goto_2

    .line 149
    :cond_3
    iget-object v10, v14, Lqey;->e:Ljava/lang/Object;

    .line 150
    .line 151
    const-string v3, "auto start voice"

    .line 152
    .line 153
    invoke-static {v10, v3}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 154
    .line 155
    .line 156
    move-result v3

    .line 157
    if-eqz v3, :cond_4

    .line 158
    .line 159
    move-object/from16 v18, v6

    .line 160
    .line 161
    check-cast v18, Lipm;

    .line 162
    .line 163
    invoke-virtual/range {v18 .. v18}, Lipm;->c()Z

    .line 164
    .line 165
    .line 166
    move-result v18

    .line 167
    if-eqz v18, :cond_5

    .line 168
    .line 169
    invoke-virtual {v4}, Lxgw;->b()Lxhu;

    .line 170
    .line 171
    .line 172
    move-result-object v3

    .line 173
    check-cast v3, Lxhd;

    .line 174
    .line 175
    const/16 v4, 0x22d

    .line 176
    .line 177
    invoke-interface {v3, v13, v5, v4, v15}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 178
    .line 179
    .line 180
    move-result-object v3

    .line 181
    check-cast v3, Lxhd;

    .line 182
    .line 183
    const-string v4, "handleLaunchVoice - not eligible [SDG]"

    .line 184
    .line 185
    invoke-interface {v3, v4}, Lxhd;->t(Ljava/lang/String;)V

    .line 186
    .line 187
    .line 188
    goto :goto_1

    .line 189
    :cond_4
    move-object v11, v6

    .line 190
    check-cast v11, Lipm;

    .line 191
    .line 192
    invoke-virtual {v12, v11}, Lirj;->k(Lipm;)Z

    .line 193
    .line 194
    .line 195
    move-result v19

    .line 196
    if-nez v19, :cond_5

    .line 197
    .line 198
    invoke-virtual {v4}, Lxgw;->b()Lxhu;

    .line 199
    .line 200
    .line 201
    move-result-object v3

    .line 202
    check-cast v3, Lxhd;

    .line 203
    .line 204
    const/16 v4, 0x233

    .line 205
    .line 206
    invoke-interface {v3, v13, v5, v4, v15}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 207
    .line 208
    .line 209
    move-result-object v3

    .line 210
    move-object/from16 v19, v3

    .line 211
    .line 212
    check-cast v19, Lxhd;

    .line 213
    .line 214
    iget-boolean v3, v11, Lipm;->d:Z

    .line 215
    .line 216
    invoke-static {v3}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 217
    .line 218
    .line 219
    move-result-object v21

    .line 220
    iget-boolean v3, v11, Lipm;->e:Z

    .line 221
    .line 222
    invoke-static {v3}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 223
    .line 224
    .line 225
    move-result-object v22

    .line 226
    iget-boolean v3, v11, Lipm;->b:Z

    .line 227
    .line 228
    invoke-static {v3}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 229
    .line 230
    .line 231
    move-result-object v23

    .line 232
    iget-boolean v3, v11, Lipm;->c:Z

    .line 233
    .line 234
    invoke-static {v3}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 235
    .line 236
    .line 237
    move-result-object v24

    .line 238
    const-string v20, "handleLaunchVoice - not for sure eligible; isEligible=%s, isEligibilityUpToDate=%s, isConnected=%s, isVisible=%s [SDG]"

    .line 239
    .line 240
    invoke-interface/range {v19 .. v24}, Lxhd;->P(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 241
    .line 242
    .line 243
    :goto_1
    move/from16 v17, v2

    .line 244
    .line 245
    const/4 v3, 0x2

    .line 246
    const/4 v6, 0x3

    .line 247
    const/4 v7, 0x0

    .line 248
    :goto_2
    const/4 v11, 0x4

    .line 249
    goto/16 :goto_9

    .line 250
    .line 251
    :cond_5
    iget-object v11, v12, Lirj;->g:Lkqn;

    .line 252
    .line 253
    if-nez v11, :cond_6

    .line 254
    .line 255
    new-instance v11, Lkqn;

    .line 256
    .line 257
    move/from16 v17, v2

    .line 258
    .line 259
    iget-object v2, v12, Lirj;->b:Landroid/content/Context;

    .line 260
    .line 261
    move/from16 v19, v3

    .line 262
    .line 263
    iget-object v3, v12, Lirj;->f:Lkrl;

    .line 264
    .line 265
    move-object/from16 v20, v4

    .line 266
    .line 267
    iget-object v4, v12, Lirj;->c:Lsmi;

    .line 268
    .line 269
    move-object/from16 v21, v6

    .line 270
    .line 271
    invoke-interface {v4}, Lsmi;->e()Lqhw;

    .line 272
    .line 273
    .line 274
    move-result-object v6

    .line 275
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 276
    .line 277
    .line 278
    move-object/from16 v22, v7

    .line 279
    .line 280
    new-instance v7, Lirf;

    .line 281
    .line 282
    move-object/from16 v23, v14

    .line 283
    .line 284
    const/4 v14, 0x2

    .line 285
    invoke-direct {v7, v4, v14}, Lirf;-><init>(Ljava/lang/Object;I)V

    .line 286
    .line 287
    .line 288
    invoke-direct {v11, v2, v3, v6, v7}, Lkqn;-><init>(Landroid/content/Context;Lkrl;Lqhw;Ljava/util/function/Consumer;)V

    .line 289
    .line 290
    .line 291
    iput-object v11, v12, Lirj;->g:Lkqn;

    .line 292
    .line 293
    goto :goto_3

    .line 294
    :cond_6
    move/from16 v17, v2

    .line 295
    .line 296
    move/from16 v19, v3

    .line 297
    .line 298
    move-object/from16 v20, v4

    .line 299
    .line 300
    move-object/from16 v21, v6

    .line 301
    .line 302
    move-object/from16 v22, v7

    .line 303
    .line 304
    move-object/from16 v23, v14

    .line 305
    .line 306
    :goto_3
    move-object v2, v11

    .line 307
    invoke-virtual {v2}, Lkqn;->g()Z

    .line 308
    .line 309
    .line 310
    move-result v3

    .line 311
    if-eqz v3, :cond_12

    .line 312
    .line 313
    invoke-virtual {v2}, Lkqn;->a()V

    .line 314
    .line 315
    .line 316
    invoke-virtual {v12}, Lirj;->l()Z

    .line 317
    .line 318
    .line 319
    move-result v2

    .line 320
    const-string v3, "talkback_sticky_or_language_picker"

    .line 321
    .line 322
    if-eqz v2, :cond_7

    .line 323
    .line 324
    invoke-static {v10, v3}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 325
    .line 326
    .line 327
    move-result v2

    .line 328
    if-eqz v2, :cond_7

    .line 329
    .line 330
    move-object/from16 v6, v21

    .line 331
    .line 332
    check-cast v6, Lipm;

    .line 333
    .line 334
    iget-boolean v2, v6, Lipm;->g:Z

    .line 335
    .line 336
    if-eqz v2, :cond_7

    .line 337
    .line 338
    iget-object v2, v12, Lirj;->c:Lsmi;

    .line 339
    .line 340
    const/16 v4, -0x2726

    .line 341
    .line 342
    invoke-static {v4, v3}, Lojj;->e(ILjava/lang/Object;)Lojj;

    .line 343
    .line 344
    .line 345
    move-result-object v3

    .line 346
    invoke-interface {v2, v3}, Lsmi;->f(Lojj;)V

    .line 347
    .line 348
    .line 349
    goto :goto_6

    .line 350
    :cond_7
    const-string v2, "sticky"

    .line 351
    .line 352
    invoke-static {v10, v2}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 353
    .line 354
    .line 355
    move-result v2

    .line 356
    invoke-static {v10, v3}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 357
    .line 358
    .line 359
    move-result v3

    .line 360
    if-eqz v3, :cond_8

    .line 361
    .line 362
    iget-object v3, v12, Lirj;->c:Lsmi;

    .line 363
    .line 364
    check-cast v3, Lkrn;

    .line 365
    .line 366
    iget-object v3, v3, Lkrn;->a:Lmrd;

    .line 367
    .line 368
    invoke-interface {v3}, Lmrd;->v()Z

    .line 369
    .line 370
    .line 371
    move-result v3

    .line 372
    if-eqz v3, :cond_8

    .line 373
    .line 374
    const/4 v3, 0x1

    .line 375
    goto :goto_4

    .line 376
    :cond_8
    const/4 v3, 0x0

    .line 377
    :goto_4
    move-object/from16 v6, v21

    .line 378
    .line 379
    check-cast v6, Lipm;

    .line 380
    .line 381
    iget-object v4, v6, Lipm;->j:Lkyd;

    .line 382
    .line 383
    invoke-static {v4}, Lvki;->bf(Lkyd;)Z

    .line 384
    .line 385
    .line 386
    move-result v7

    .line 387
    if-eqz v7, :cond_a

    .line 388
    .line 389
    if-nez v2, :cond_9

    .line 390
    .line 391
    if-eqz v3, :cond_a

    .line 392
    .line 393
    :cond_9
    const/4 v2, 0x1

    .line 394
    goto :goto_5

    .line 395
    :cond_a
    const/4 v2, 0x0

    .line 396
    :goto_5
    if-nez v2, :cond_b

    .line 397
    .line 398
    if-nez v19, :cond_b

    .line 399
    .line 400
    invoke-virtual {v12}, Lirj;->l()Z

    .line 401
    .line 402
    .line 403
    move-result v3

    .line 404
    if-eqz v3, :cond_b

    .line 405
    .line 406
    iget-object v2, v12, Lirj;->f:Lkrl;

    .line 407
    .line 408
    iget-object v3, v12, Lirj;->c:Lsmi;

    .line 409
    .line 410
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 411
    .line 412
    .line 413
    new-instance v4, Lirf;

    .line 414
    .line 415
    const/4 v14, 0x2

    .line 416
    invoke-direct {v4, v3, v14}, Lirf;-><init>(Ljava/lang/Object;I)V

    .line 417
    .line 418
    .line 419
    invoke-virtual {v2, v4}, Lkrl;->h(Ljava/util/function/Consumer;)V

    .line 420
    .line 421
    .line 422
    goto :goto_6

    .line 423
    :cond_b
    if-eqz v19, :cond_e

    .line 424
    .line 425
    invoke-virtual {v12}, Lirj;->l()Z

    .line 426
    .line 427
    .line 428
    move-result v3

    .line 429
    if-eqz v3, :cond_c

    .line 430
    .line 431
    :goto_6
    const/4 v3, 0x2

    .line 432
    const/4 v6, 0x3

    .line 433
    const/4 v7, 0x0

    .line 434
    const/4 v11, 0x3

    .line 435
    goto/16 :goto_9

    .line 436
    .line 437
    :cond_c
    invoke-interface/range {v22 .. v22}, Lomh;->g()Ljava/lang/Object;

    .line 438
    .line 439
    .line 440
    move-result-object v3

    .line 441
    check-cast v3, Ljava/lang/Boolean;

    .line 442
    .line 443
    invoke-virtual {v3}, Ljava/lang/Boolean;->booleanValue()Z

    .line 444
    .line 445
    .line 446
    move-result v3

    .line 447
    if-eqz v3, :cond_d

    .line 448
    .line 449
    invoke-virtual {v6}, Lipm;->b()Z

    .line 450
    .line 451
    .line 452
    move-result v3

    .line 453
    if-nez v3, :cond_e

    .line 454
    .line 455
    :cond_d
    const/4 v3, 0x2

    .line 456
    const/4 v6, 0x3

    .line 457
    const/4 v7, 0x0

    .line 458
    const/4 v11, 0x2

    .line 459
    goto/16 :goto_9

    .line 460
    .line 461
    :cond_e
    invoke-static {v4}, Lvki;->bf(Lkyd;)Z

    .line 462
    .line 463
    .line 464
    move-result v3

    .line 465
    if-eqz v3, :cond_10

    .line 466
    .line 467
    iget-object v3, v12, Lirj;->c:Lsmi;

    .line 468
    .line 469
    invoke-interface {v3}, Lsmi;->e()Lqhw;

    .line 470
    .line 471
    .line 472
    move-result-object v3

    .line 473
    if-eqz v2, :cond_f

    .line 474
    .line 475
    sget-object v6, Lsni;->g:Lsni;

    .line 476
    .line 477
    goto :goto_7

    .line 478
    :cond_f
    sget-object v6, Lsni;->f:Lsni;

    .line 479
    .line 480
    :goto_7
    const/4 v7, 0x0

    .line 481
    new-array v10, v7, [Ljava/lang/Object;

    .line 482
    .line 483
    invoke-interface {v3, v6, v10}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 484
    .line 485
    .line 486
    :cond_10
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 487
    .line 488
    .line 489
    move-result-wide v6

    .line 490
    sget-object v3, Lkrs;->a:Lkrs;

    .line 491
    .line 492
    invoke-virtual {v3, v6, v7}, Lkrs;->a(J)V

    .line 493
    .line 494
    .line 495
    iget-object v3, v12, Lirj;->b:Landroid/content/Context;

    .line 496
    .line 497
    invoke-virtual {v3}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 498
    .line 499
    .line 500
    move-result-object v10

    .line 501
    const-class v11, Liri;

    .line 502
    .line 503
    invoke-static {v10, v11}, Laats;->a(Ljava/lang/Object;Ljava/lang/Class;)Ljava/lang/Object;

    .line 504
    .line 505
    .line 506
    move-result-object v10

    .line 507
    check-cast v10, Liri;

    .line 508
    .line 509
    invoke-interface {v10}, Liri;->aF()Ltjc;

    .line 510
    .line 511
    .line 512
    move-result-object v10

    .line 513
    iget-object v11, v12, Lirj;->m:Lvon;

    .line 514
    .line 515
    if-nez v11, :cond_11

    .line 516
    .line 517
    new-instance v11, Lvon;

    .line 518
    .line 519
    new-instance v14, Liud;

    .line 520
    .line 521
    invoke-direct {v14}, Ljava/lang/Object;-><init>()V

    .line 522
    .line 523
    .line 524
    invoke-direct {v11, v3, v14}, Lvon;-><init>(Landroid/content/Context;Ltjg;)V

    .line 525
    .line 526
    .line 527
    iput-object v11, v12, Lirj;->m:Lvon;

    .line 528
    .line 529
    :cond_11
    invoke-virtual {v11}, Lvon;->g()Z

    .line 530
    .line 531
    .line 532
    move-result v3

    .line 533
    invoke-static {v3, v4, v10}, Lswj;->a(ZLkyd;Ltjc;)Lxwq;

    .line 534
    .line 535
    .line 536
    move-result-object v3

    .line 537
    sget-object v10, Lipk;->a:Lipk;

    .line 538
    .line 539
    invoke-virtual {v10}, Lipk;->b()V

    .line 540
    .line 541
    .line 542
    iput-wide v6, v10, Lipk;->b:J

    .line 543
    .line 544
    iput-object v3, v10, Lipk;->g:Lxwq;

    .line 545
    .line 546
    invoke-virtual/range {v20 .. v20}, Lxgw;->b()Lxhu;

    .line 547
    .line 548
    .line 549
    move-result-object v3

    .line 550
    check-cast v3, Lxhd;

    .line 551
    .line 552
    const/16 v6, 0x298

    .line 553
    .line 554
    invoke-interface {v3, v13, v5, v6, v15}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 555
    .line 556
    .line 557
    move-result-object v3

    .line 558
    check-cast v3, Lxhd;

    .line 559
    .line 560
    const-string v5, "handleLaunchVoice - Sending dictation start request. [SDG]"

    .line 561
    .line 562
    invoke-interface {v3, v5}, Lxhd;->t(Ljava/lang/String;)V

    .line 563
    .line 564
    .line 565
    iget-object v3, v12, Lirj;->d:Litc;

    .line 566
    .line 567
    new-instance v5, Liso;

    .line 568
    .line 569
    invoke-direct {v5, v2, v4}, Liso;-><init>(ZLkyd;)V

    .line 570
    .line 571
    .line 572
    check-cast v3, Lisv;

    .line 573
    .line 574
    const-string v2, "sending dictation start request"

    .line 575
    .line 576
    invoke-virtual {v3, v2, v5}, Lisv;->d(Ljava/lang/String;Lisu;)V

    .line 577
    .line 578
    .line 579
    const/4 v3, 0x2

    .line 580
    const/4 v6, 0x3

    .line 581
    const/4 v7, 0x0

    .line 582
    const/4 v11, 0x1

    .line 583
    goto/16 :goto_9

    .line 584
    .line 585
    :cond_12
    new-instance v13, Lkqg;

    .line 586
    .line 587
    iget-object v3, v12, Lirj;->b:Landroid/content/Context;

    .line 588
    .line 589
    iget-object v4, v12, Lirj;->f:Lkrl;

    .line 590
    .line 591
    iget-object v5, v12, Lirj;->c:Lsmi;

    .line 592
    .line 593
    invoke-interface {v5}, Lsmi;->e()Lqhw;

    .line 594
    .line 595
    .line 596
    move-result-object v6

    .line 597
    invoke-static {v5}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 598
    .line 599
    .line 600
    new-instance v7, Lirf;

    .line 601
    .line 602
    const/4 v14, 0x2

    .line 603
    invoke-direct {v7, v5, v14}, Lirf;-><init>(Ljava/lang/Object;I)V

    .line 604
    .line 605
    .line 606
    invoke-direct {v13, v3, v4, v6, v7}, Lkqg;-><init>(Landroid/content/Context;Lkrl;Lqhw;Ljava/util/function/Consumer;)V

    .line 607
    .line 608
    .line 609
    invoke-virtual {v13}, Lkqg;->e()Z

    .line 610
    .line 611
    .line 612
    move-result v3

    .line 613
    if-eqz v3, :cond_13

    .line 614
    .line 615
    invoke-virtual {v13}, Lkqg;->b()V

    .line 616
    .line 617
    .line 618
    :cond_13
    sget-object v6, Lipj;->u:Lomh;

    .line 619
    .line 620
    invoke-interface {v6}, Lomh;->g()Ljava/lang/Object;

    .line 621
    .line 622
    .line 623
    move-result-object v6

    .line 624
    check-cast v6, Ljava/lang/Boolean;

    .line 625
    .line 626
    invoke-virtual {v6}, Ljava/lang/Boolean;->booleanValue()Z

    .line 627
    .line 628
    .line 629
    move-result v6

    .line 630
    if-eqz v6, :cond_14

    .line 631
    .line 632
    if-nez v3, :cond_14

    .line 633
    .line 634
    new-instance v11, Lhrg;

    .line 635
    .line 636
    const/16 v15, 0xd

    .line 637
    .line 638
    const/4 v3, 0x3

    .line 639
    const/16 v16, 0x0

    .line 640
    .line 641
    move v6, v3

    .line 642
    move v3, v14

    .line 643
    move-object/from16 v14, v23

    .line 644
    .line 645
    invoke-direct/range {v11 .. v16}, Lhrg;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[S)V

    .line 646
    .line 647
    .line 648
    invoke-virtual {v2, v11}, Lkqn;->d(Ljava/lang/Runnable;)V

    .line 649
    .line 650
    .line 651
    move v11, v6

    .line 652
    const/4 v7, 0x0

    .line 653
    goto :goto_9

    .line 654
    :cond_14
    move v3, v14

    .line 655
    move-object/from16 v14, v23

    .line 656
    .line 657
    const/4 v6, 0x3

    .line 658
    invoke-interface {v5}, Lsmi;->e()Lqhw;

    .line 659
    .line 660
    .line 661
    move-result-object v5

    .line 662
    const/4 v7, 0x0

    .line 663
    invoke-virtual {v4, v2, v14, v5, v7}, Lkrl;->e(Lkqn;Lqey;Lqhw;Z)V

    .line 664
    .line 665
    .line 666
    goto :goto_8

    .line 667
    :cond_15
    move/from16 v17, v2

    .line 668
    .line 669
    move v7, v3

    .line 670
    const/4 v3, 0x2

    .line 671
    const/4 v6, 0x3

    .line 672
    sget-object v2, Lirj;->a:Lxhg;

    .line 673
    .line 674
    invoke-virtual {v2}, Lxgw;->b()Lxhu;

    .line 675
    .line 676
    .line 677
    move-result-object v2

    .line 678
    check-cast v2, Lxhd;

    .line 679
    .line 680
    const/16 v4, 0x1c2

    .line 681
    .line 682
    invoke-interface {v2, v13, v10, v4, v15}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 683
    .line 684
    .line 685
    move-result-object v2

    .line 686
    check-cast v2, Lxhd;

    .line 687
    .line 688
    const-string v4, "Handling STOP_VOICE_IME [SDG]"

    .line 689
    .line 690
    invoke-interface {v2, v4}, Lxhd;->t(Ljava/lang/String;)V

    .line 691
    .line 692
    .line 693
    iget-object v2, v12, Lirj;->d:Litc;

    .line 694
    .line 695
    invoke-interface {v2}, Litc;->g()V

    .line 696
    .line 697
    .line 698
    goto :goto_8

    .line 699
    :cond_16
    move/from16 v17, v2

    .line 700
    .line 701
    move v7, v3

    .line 702
    const/4 v3, 0x2

    .line 703
    const/4 v6, 0x3

    .line 704
    iget-object v2, v12, Lirj;->f:Lkrl;

    .line 705
    .line 706
    iget-object v4, v12, Lirj;->j:Landroid/view/inputmethod/EditorInfo;

    .line 707
    .line 708
    iget-boolean v5, v12, Lirj;->k:Z

    .line 709
    .line 710
    iget-object v10, v12, Lirj;->c:Lsmi;

    .line 711
    .line 712
    invoke-static {v10}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 713
    .line 714
    .line 715
    new-instance v11, Lfue;

    .line 716
    .line 717
    const/16 v12, 0x12

    .line 718
    .line 719
    invoke-direct {v11, v10, v12}, Lfue;-><init>(Ljava/lang/Object;I)V

    .line 720
    .line 721
    .line 722
    invoke-virtual {v2, v4, v5, v11}, Lkrl;->t(Landroid/view/inputmethod/EditorInfo;ZLwsj;)V

    .line 723
    .line 724
    .line 725
    :goto_8
    move v11, v6

    .line 726
    :goto_9
    add-int/lit8 v11, v11, -0x1

    .line 727
    .line 728
    if-eqz v17, :cond_1a

    .line 729
    .line 730
    if-eqz v11, :cond_18

    .line 731
    .line 732
    const/4 v2, 0x1

    .line 733
    if-eq v11, v2, :cond_17

    .line 734
    .line 735
    if-ne v11, v6, :cond_19

    .line 736
    .line 737
    sget-object v2, Liqp;->a:Lxhg;

    .line 738
    .line 739
    invoke-virtual {v2}, Lxgw;->b()Lxhu;

    .line 740
    .line 741
    .line 742
    move-result-object v2

    .line 743
    check-cast v2, Lxhd;

    .line 744
    .line 745
    const-string v3, "reactToLaunchVoiceImeResult"

    .line 746
    .line 747
    const/16 v4, 0x9c

    .line 748
    .line 749
    invoke-interface {v2, v9, v3, v4, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 750
    .line 751
    .line 752
    move-result-object v2

    .line 753
    check-cast v2, Lxhd;

    .line 754
    .line 755
    const-string v3, "NGA did not handle LAUNCH_VOICE_IME, enabling fallback [SDG]"

    .line 756
    .line 757
    invoke-interface {v2, v3}, Lxhd;->t(Ljava/lang/String;)V

    .line 758
    .line 759
    .line 760
    invoke-virtual {v0}, Liqp;->n()V

    .line 761
    .line 762
    .line 763
    iget-object v2, v0, Liqp;->g:Lsmk;

    .line 764
    .line 765
    if-eqz v2, :cond_1b

    .line 766
    .line 767
    iget-object v0, v0, Liqp;->f:Litc;

    .line 768
    .line 769
    sget-object v3, Lkyl;->b:Lkyl;

    .line 770
    .line 771
    invoke-interface {v0, v3}, Litc;->j(Lkyl;)V

    .line 772
    .line 773
    .line 774
    invoke-interface {v2, v1}, Lsmk;->g(Lojj;)Z

    .line 775
    .line 776
    .line 777
    move-result v3

    .line 778
    goto :goto_b

    .line 779
    :cond_17
    iget-object v0, v0, Liqp;->b:Liqm;

    .line 780
    .line 781
    const/4 v2, 0x1

    .line 782
    iput-boolean v2, v0, Liqm;->c:Z

    .line 783
    .line 784
    sget-object v1, Lipj;->c:Lomh;

    .line 785
    .line 786
    invoke-interface {v1}, Lomh;->g()Ljava/lang/Object;

    .line 787
    .line 788
    .line 789
    move-result-object v1

    .line 790
    check-cast v1, Ljava/lang/Long;

    .line 791
    .line 792
    invoke-virtual {v1}, Ljava/lang/Long;->longValue()J

    .line 793
    .line 794
    .line 795
    move-result-wide v1

    .line 796
    invoke-virtual {v0, v1, v2}, Liqm;->a(J)V

    .line 797
    .line 798
    .line 799
    goto :goto_a

    .line 800
    :cond_18
    iget-object v0, v0, Liqp;->b:Liqm;

    .line 801
    .line 802
    invoke-virtual {v0}, Liqm;->b()V

    .line 803
    .line 804
    .line 805
    sget-object v1, Lipj;->b:Lomh;

    .line 806
    .line 807
    invoke-interface {v1}, Lomh;->g()Ljava/lang/Object;

    .line 808
    .line 809
    .line 810
    move-result-object v1

    .line 811
    check-cast v1, Ljava/lang/Long;

    .line 812
    .line 813
    invoke-virtual {v1}, Ljava/lang/Long;->longValue()J

    .line 814
    .line 815
    .line 816
    move-result-wide v1

    .line 817
    invoke-virtual {v0, v1, v2}, Liqm;->a(J)V

    .line 818
    .line 819
    .line 820
    :cond_19
    :goto_a
    const/4 v3, 0x1

    .line 821
    goto :goto_b

    .line 822
    :cond_1a
    const/4 v2, 0x1

    .line 823
    if-eqz v11, :cond_1c

    .line 824
    .line 825
    if-eq v11, v2, :cond_1c

    .line 826
    .line 827
    if-eq v11, v3, :cond_1c

    .line 828
    .line 829
    :cond_1b
    move v3, v7

    .line 830
    goto :goto_b

    .line 831
    :cond_1c
    move v3, v2

    .line 832
    goto :goto_b

    .line 833
    :cond_1d
    move/from16 v17, v2

    .line 834
    .line 835
    if-eqz v17, :cond_1e

    .line 836
    .line 837
    iget-object v0, v0, Liqp;->f:Litc;

    .line 838
    .line 839
    sget-object v2, Lkyl;->b:Lkyl;

    .line 840
    .line 841
    invoke-interface {v0, v2}, Litc;->j(Lkyl;)V

    .line 842
    .line 843
    .line 844
    sget-object v0, Liqp;->a:Lxhg;

    .line 845
    .line 846
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 847
    .line 848
    .line 849
    move-result-object v0

    .line 850
    check-cast v0, Lxhd;

    .line 851
    .line 852
    const/16 v2, 0x82

    .line 853
    .line 854
    invoke-interface {v0, v9, v10, v2, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 855
    .line 856
    .line 857
    move-result-object v0

    .line 858
    move-object v8, v0

    .line 859
    check-cast v8, Lxhd;

    .line 860
    .line 861
    check-cast v4, Lipm;

    .line 862
    .line 863
    iget-boolean v0, v4, Lipm;->d:Z

    .line 864
    .line 865
    invoke-static {v0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 866
    .line 867
    .line 868
    move-result-object v10

    .line 869
    iget-boolean v0, v4, Lipm;->e:Z

    .line 870
    .line 871
    invoke-static {v0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 872
    .line 873
    .line 874
    move-result-object v11

    .line 875
    iget-boolean v0, v4, Lipm;->b:Z

    .line 876
    .line 877
    invoke-static {v0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 878
    .line 879
    .line 880
    move-result-object v12

    .line 881
    iget-boolean v0, v4, Lipm;->c:Z

    .line 882
    .line 883
    invoke-static {v0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 884
    .line 885
    .line 886
    move-result-object v13

    .line 887
    const-string v9, "handleLaunchVoice - not for sure eligible; isEligible=%s, isEligibilityUpToDate=%s, isConnected=%s, isVisible=%s [SDG]"

    .line 888
    .line 889
    invoke-interface/range {v8 .. v13}, Lxhd;->P(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 890
    .line 891
    .line 892
    :cond_1e
    invoke-interface {v7, v1}, Lsmk;->g(Lojj;)Z

    .line 893
    .line 894
    .line 895
    move-result v3

    .line 896
    :goto_b
    return v3
.end method

.method public final h()Z
    .locals 1

    .line 1
    iget-object v0, p0, Liqp;->g:Lsmk;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    iget-object p0, p0, Liqp;->c:Lirj;

    .line 6
    .line 7
    invoke-virtual {p0}, Lirj;->l()Z

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    goto :goto_0

    .line 12
    :cond_0
    invoke-interface {v0}, Lsmk;->h()Z

    .line 13
    .line 14
    .line 15
    move-result p0

    .line 16
    :goto_0
    return p0
.end method

.method public final i(I)Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public final j()Z
    .locals 1

    .line 1
    iget-object v0, p0, Liqp;->g:Lsmk;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    iget-object p0, p0, Liqp;->c:Lirj;

    .line 6
    .line 7
    invoke-virtual {p0}, Lirj;->l()Z

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    goto :goto_0

    .line 12
    :cond_0
    invoke-interface {v0}, Lsmk;->j()Z

    .line 13
    .line 14
    .line 15
    move-result p0

    .line 16
    :goto_0
    return p0
.end method

.method public final k()V
    .locals 6

    .line 1
    sget-object v0, Lsnk;->Q:Lomh;

    .line 2
    .line 3
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Ljava/lang/Boolean;

    .line 8
    .line 9
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    const-string v1, "restorePrimary"

    .line 14
    .line 15
    const-string v2, "com/google/android/apps/inputmethod/libs/nga/impl/NgaVoiceInputHandlerSwitcher"

    .line 16
    .line 17
    const-string v3, "NgaVoiceInputHandlerSwitcher.java"

    .line 18
    .line 19
    if-eqz v0, :cond_0

    .line 20
    .line 21
    sget-object p0, Liqp;->a:Lxhg;

    .line 22
    .line 23
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 24
    .line 25
    .line 26
    move-result-object p0

    .line 27
    check-cast p0, Lxhd;

    .line 28
    .line 29
    const/16 v0, 0xf5

    .line 30
    .line 31
    invoke-interface {p0, v2, v1, v0, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 32
    .line 33
    .line 34
    move-result-object p0

    .line 35
    check-cast p0, Lxhd;

    .line 36
    .line 37
    const-string v0, "not restoring primary. fallback is inside SD stack [SDG]"

    .line 38
    .line 39
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 40
    .line 41
    .line 42
    goto :goto_0

    .line 43
    :cond_0
    iget-object v0, p0, Liqp;->g:Lsmk;

    .line 44
    .line 45
    if-nez v0, :cond_1

    .line 46
    .line 47
    sget-object p0, Liqp;->a:Lxhg;

    .line 48
    .line 49
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 50
    .line 51
    .line 52
    move-result-object p0

    .line 53
    check-cast p0, Lxhd;

    .line 54
    .line 55
    const/16 v0, 0xfb

    .line 56
    .line 57
    invoke-interface {p0, v2, v1, v0, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 58
    .line 59
    .line 60
    move-result-object p0

    .line 61
    check-cast p0, Lxhd;

    .line 62
    .line 63
    const-string v0, "not switching to primary. fallback is null [SDG]"

    .line 64
    .line 65
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 66
    .line 67
    .line 68
    goto :goto_0

    .line 69
    :cond_1
    iget-object v4, p0, Liqp;->e:Lwsj;

    .line 70
    .line 71
    invoke-interface {v4}, Lwsj;->get()Ljava/lang/Object;

    .line 72
    .line 73
    .line 74
    move-result-object v4

    .line 75
    check-cast v4, Lipm;

    .line 76
    .line 77
    iget-object v4, v4, Lipm;->i:Lkxf;

    .line 78
    .line 79
    iget-boolean v4, v4, Lkxf;->h:Z

    .line 80
    .line 81
    if-eqz v4, :cond_2

    .line 82
    .line 83
    invoke-interface {v0}, Lsmk;->h()Z

    .line 84
    .line 85
    .line 86
    move-result v4

    .line 87
    if-eqz v4, :cond_2

    .line 88
    .line 89
    sget-object p0, Liqp;->a:Lxhg;

    .line 90
    .line 91
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 92
    .line 93
    .line 94
    move-result-object p0

    .line 95
    check-cast p0, Lxhd;

    .line 96
    .line 97
    const/16 v0, 0x101

    .line 98
    .line 99
    invoke-interface {p0, v2, v1, v0, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 100
    .line 101
    .line 102
    move-result-object p0

    .line 103
    check-cast p0, Lxhd;

    .line 104
    .line 105
    const-string v0, "not switching to primary. fallback dictation is currently active [SDG]"

    .line 106
    .line 107
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 108
    .line 109
    .line 110
    goto :goto_0

    .line 111
    :cond_2
    sget-object v4, Liqp;->a:Lxhg;

    .line 112
    .line 113
    invoke-virtual {v4}, Lxgw;->b()Lxhu;

    .line 114
    .line 115
    .line 116
    move-result-object v4

    .line 117
    check-cast v4, Lxhd;

    .line 118
    .line 119
    const/16 v5, 0x104

    .line 120
    .line 121
    invoke-interface {v4, v2, v1, v5, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 122
    .line 123
    .line 124
    move-result-object v1

    .line 125
    check-cast v1, Lxhd;

    .line 126
    .line 127
    const-string v2, "switching to primary [SDG]"

    .line 128
    .line 129
    invoke-interface {v1, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 130
    .line 131
    .line 132
    sget-object v1, Lsmj;->e:Lsmj;

    .line 133
    .line 134
    invoke-interface {v0, v1}, Lsmk;->f(Lsmj;)V

    .line 135
    .line 136
    .line 137
    sget-object v1, Lsna;->J:Lsna;

    .line 138
    .line 139
    invoke-interface {v0, v1}, Lsmk;->c(Lsna;)V

    .line 140
    .line 141
    .line 142
    const/4 v0, 0x0

    .line 143
    iput-object v0, p0, Liqp;->g:Lsmk;

    .line 144
    .line 145
    iget-object v0, p0, Liqp;->h:Landroid/view/inputmethod/EditorInfo;

    .line 146
    .line 147
    if-eqz v0, :cond_3

    .line 148
    .line 149
    iget-object v1, p0, Liqp;->c:Lirj;

    .line 150
    .line 151
    iget-boolean v2, p0, Liqp;->i:Z

    .line 152
    .line 153
    invoke-virtual {v1, v0, v2}, Lirj;->f(Landroid/view/inputmethod/EditorInfo;Z)V

    .line 154
    .line 155
    .line 156
    :cond_3
    iget-object v0, p0, Liqp;->j:Lqge;

    .line 157
    .line 158
    if-eqz v0, :cond_4

    .line 159
    .line 160
    iget-object p0, p0, Liqp;->c:Lirj;

    .line 161
    .line 162
    invoke-virtual {p0}, Lirj;->d()V

    .line 163
    .line 164
    .line 165
    :cond_4
    :goto_0
    return-void
.end method

.method public final l()[B
    .locals 0

    .line 1
    iget-object p0, p0, Liqp;->g:Lsmk;

    .line 2
    .line 3
    if-nez p0, :cond_0

    .line 4
    .line 5
    const/4 p0, 0x0

    .line 6
    new-array p0, p0, [B

    .line 7
    .line 8
    return-object p0

    .line 9
    :cond_0
    invoke-interface {p0}, Lsmk;->l()[B

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    return-object p0
.end method

.method public final synthetic m(Lsme;)[B
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public final n()V
    .locals 6

    .line 1
    sget-object v0, Lsnk;->Q:Lomh;

    .line 2
    .line 3
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Ljava/lang/Boolean;

    .line 8
    .line 9
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    const-string v1, "switchToFallback"

    .line 14
    .line 15
    const-string v2, "com/google/android/apps/inputmethod/libs/nga/impl/NgaVoiceInputHandlerSwitcher"

    .line 16
    .line 17
    const-string v3, "NgaVoiceInputHandlerSwitcher.java"

    .line 18
    .line 19
    if-eqz v0, :cond_0

    .line 20
    .line 21
    sget-object p0, Liqp;->a:Lxhg;

    .line 22
    .line 23
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 24
    .line 25
    .line 26
    move-result-object p0

    .line 27
    check-cast p0, Lxhd;

    .line 28
    .line 29
    const/16 v0, 0xd7

    .line 30
    .line 31
    invoke-interface {p0, v2, v1, v0, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 32
    .line 33
    .line 34
    move-result-object p0

    .line 35
    check-cast p0, Lxhd;

    .line 36
    .line 37
    const-string v0, "not switching to fallback. fallback is inside SD stack [SDG]"

    .line 38
    .line 39
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 40
    .line 41
    .line 42
    goto :goto_0

    .line 43
    :cond_0
    iget-object v0, p0, Liqp;->d:Lwsj;

    .line 44
    .line 45
    if-nez v0, :cond_1

    .line 46
    .line 47
    sget-object p0, Liqp;->a:Lxhg;

    .line 48
    .line 49
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 50
    .line 51
    .line 52
    move-result-object p0

    .line 53
    check-cast p0, Lxhd;

    .line 54
    .line 55
    const/16 v0, 0xdc

    .line 56
    .line 57
    invoke-interface {p0, v2, v1, v0, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 58
    .line 59
    .line 60
    move-result-object p0

    .line 61
    check-cast p0, Lxhd;

    .line 62
    .line 63
    const-string v0, "not switching to fallback. fallback supplier is null [SDG]"

    .line 64
    .line 65
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 66
    .line 67
    .line 68
    goto :goto_0

    .line 69
    :cond_1
    iget-object v4, p0, Liqp;->g:Lsmk;

    .line 70
    .line 71
    sget-object v5, Liqp;->a:Lxhg;

    .line 72
    .line 73
    if-eqz v4, :cond_2

    .line 74
    .line 75
    invoke-virtual {v5}, Lxgw;->b()Lxhu;

    .line 76
    .line 77
    .line 78
    move-result-object p0

    .line 79
    check-cast p0, Lxhd;

    .line 80
    .line 81
    const/16 v0, 0xe1

    .line 82
    .line 83
    invoke-interface {p0, v2, v1, v0, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 84
    .line 85
    .line 86
    move-result-object p0

    .line 87
    check-cast p0, Lxhd;

    .line 88
    .line 89
    const-string v0, "not switching to fallback. fallback is already non-null [SDG]"

    .line 90
    .line 91
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 92
    .line 93
    .line 94
    goto :goto_0

    .line 95
    :cond_2
    invoke-virtual {v5}, Lxgw;->b()Lxhu;

    .line 96
    .line 97
    .line 98
    move-result-object v4

    .line 99
    check-cast v4, Lxhd;

    .line 100
    .line 101
    const/16 v5, 0xe4

    .line 102
    .line 103
    invoke-interface {v4, v2, v1, v5, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 104
    .line 105
    .line 106
    move-result-object v1

    .line 107
    check-cast v1, Lxhd;

    .line 108
    .line 109
    const-string v2, "switching to fallback [SDG]"

    .line 110
    .line 111
    invoke-interface {v1, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 112
    .line 113
    .line 114
    iget-object v1, p0, Liqp;->c:Lirj;

    .line 115
    .line 116
    sget-object v2, Lsmj;->e:Lsmj;

    .line 117
    .line 118
    invoke-virtual {v1, v2}, Lirj;->i(Lsmj;)V

    .line 119
    .line 120
    .line 121
    sget-object v2, Lsna;->I:Lsna;

    .line 122
    .line 123
    invoke-virtual {v1, v2}, Lirj;->g(Lsna;)V

    .line 124
    .line 125
    .line 126
    invoke-interface {v0}, Lwsj;->get()Ljava/lang/Object;

    .line 127
    .line 128
    .line 129
    move-result-object v0

    .line 130
    iput-object v0, p0, Liqp;->g:Lsmk;

    .line 131
    .line 132
    iget-object v1, p0, Liqp;->h:Landroid/view/inputmethod/EditorInfo;

    .line 133
    .line 134
    if-eqz v1, :cond_3

    .line 135
    .line 136
    iget-boolean v2, p0, Liqp;->i:Z

    .line 137
    .line 138
    invoke-interface {v0, v1, v2}, Lsmk;->a(Landroid/view/inputmethod/EditorInfo;Z)V

    .line 139
    .line 140
    .line 141
    :cond_3
    iget-object p0, p0, Liqp;->j:Lqge;

    .line 142
    .line 143
    if-eqz p0, :cond_4

    .line 144
    .line 145
    invoke-interface {v0, p0}, Lsmk;->d(Lqge;)V

    .line 146
    .line 147
    .line 148
    :cond_4
    :goto_0
    return-void
.end method
