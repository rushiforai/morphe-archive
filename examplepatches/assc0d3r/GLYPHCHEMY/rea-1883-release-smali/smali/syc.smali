.class public final Lsyc;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lxhg;

.field public static final e:Lvki;


# instance fields
.field public final b:Ladci;

.field public final c:Lqhw;

.field public final d:Landroid/content/Context;

.field private final f:Lacwc;

.field private final g:Ltjm;

.field private final h:Ltea;

.field private final i:Ltjc;

.field private final j:Ladci;

.field private final k:Lsqi;

.field private final l:Ltfc;

.field private final m:Lvon;

.field private final n:Luci;

.field private final o:Lvki;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    new-instance v0, Lvki;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lsyc;->e:Lvki;

    .line 7
    .line 8
    const-string v0, "com/google/android/libraries/inputmethod/voice/smartdictation/service/interaction/KeyboardStartDictationHandler"

    .line 9
    .line 10
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    sput-object v0, Lsyc;->a:Lxhg;

    .line 15
    .line 16
    return-void
.end method

.method public constructor <init>(Luci;Lsqi;Ladci;Lacwc;Lqhw;Lvki;Ltjm;Ltea;Ltfc;Ltjc;Lvon;Landroid/content/Context;)V
    .locals 1

    .line 1
    if-nez p1, :cond_0

    .line 2
    .line 3
    const-string v0, "keyboardStateManager"

    .line 4
    .line 5
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    if-nez p2, :cond_1

    .line 9
    .line 10
    const-string v0, "dictationStarter"

    .line 11
    .line 12
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 13
    .line 14
    .line 15
    :cond_1
    if-nez p3, :cond_2

    .line 16
    .line 17
    const-string v0, "lighweightScope"

    .line 18
    .line 19
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 20
    .line 21
    .line 22
    :cond_2
    if-nez p4, :cond_3

    .line 23
    .line 24
    const-string v0, "mainContext"

    .line 25
    .line 26
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 27
    .line 28
    .line 29
    :cond_3
    if-nez p6, :cond_4

    .line 30
    .line 31
    const-string v0, "dictationIdGenerator"

    .line 32
    .line 33
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 34
    .line 35
    .line 36
    :cond_4
    if-nez p7, :cond_5

    .line 37
    .line 38
    const-string v0, "defaultIdleTimeouts"

    .line 39
    .line 40
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 41
    .line 42
    .line 43
    :cond_5
    if-nez p8, :cond_6

    .line 44
    .line 45
    const-string v0, "dictationLogger"

    .line 46
    .line 47
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 48
    .line 49
    .line 50
    :cond_6
    if-nez p9, :cond_7

    .line 51
    .line 52
    const-string v0, "multilangConditionManager"

    .line 53
    .line 54
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 55
    .line 56
    .line 57
    :cond_7
    if-nez p10, :cond_8

    .line 58
    .line 59
    const-string v0, "asrProviderChoice"

    .line 60
    .line 61
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 62
    .line 63
    .line 64
    :cond_8
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 65
    .line 66
    .line 67
    iput-object p1, p0, Lsyc;->n:Luci;

    .line 68
    .line 69
    iput-object p2, p0, Lsyc;->k:Lsqi;

    .line 70
    .line 71
    iput-object p3, p0, Lsyc;->b:Ladci;

    .line 72
    .line 73
    iput-object p4, p0, Lsyc;->f:Lacwc;

    .line 74
    .line 75
    iput-object p5, p0, Lsyc;->c:Lqhw;

    .line 76
    .line 77
    iput-object p6, p0, Lsyc;->o:Lvki;

    .line 78
    .line 79
    iput-object p7, p0, Lsyc;->g:Ltjm;

    .line 80
    .line 81
    iput-object p8, p0, Lsyc;->h:Ltea;

    .line 82
    .line 83
    iput-object p9, p0, Lsyc;->l:Ltfc;

    .line 84
    .line 85
    iput-object p10, p0, Lsyc;->i:Ltjc;

    .line 86
    .line 87
    iput-object p11, p0, Lsyc;->m:Lvon;

    .line 88
    .line 89
    iput-object p12, p0, Lsyc;->d:Landroid/content/Context;

    .line 90
    .line 91
    invoke-static {p4}, Ladcl;->g(Lacwc;)Ladci;

    .line 92
    .line 93
    .line 94
    move-result-object p1

    .line 95
    iput-object p1, p0, Lsyc;->j:Ladci;

    .line 96
    .line 97
    return-void
.end method


# virtual methods
.method public final a(Lkye;Lkxc;Lj$/time/Duration;Lacvx;)Ljava/lang/Object;
    .locals 24

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    move-object/from16 v0, p1

    .line 4
    .line 5
    move-object/from16 v2, p2

    .line 6
    .line 7
    move-object/from16 v3, p4

    .line 8
    .line 9
    instance-of v4, v3, Lsya;

    .line 10
    .line 11
    if-eqz v4, :cond_0

    .line 12
    .line 13
    move-object v4, v3

    .line 14
    check-cast v4, Lsya;

    .line 15
    .line 16
    iget v5, v4, Lsya;->c:I

    .line 17
    .line 18
    const/high16 v6, -0x80000000

    .line 19
    .line 20
    and-int v7, v5, v6

    .line 21
    .line 22
    if-eqz v7, :cond_0

    .line 23
    .line 24
    sub-int/2addr v5, v6

    .line 25
    iput v5, v4, Lsya;->c:I

    .line 26
    .line 27
    goto :goto_0

    .line 28
    :cond_0
    new-instance v4, Lsya;

    .line 29
    .line 30
    invoke-direct {v4, v1, v3}, Lsya;-><init>(Lsyc;Lacvx;)V

    .line 31
    .line 32
    .line 33
    :goto_0
    iget-object v3, v4, Lsya;->a:Ljava/lang/Object;

    .line 34
    .line 35
    sget-object v5, Lacwf;->a:Lacwf;

    .line 36
    .line 37
    iget v6, v4, Lsya;->c:I

    .line 38
    .line 39
    const/4 v7, 0x1

    .line 40
    const-string v8, "startDictationImpl"

    .line 41
    .line 42
    const-string v9, "com/google/android/libraries/inputmethod/voice/smartdictation/service/interaction/KeyboardStartDictationHandler"

    .line 43
    .line 44
    const/4 v10, 0x0

    .line 45
    const-string v11, "KeyboardStartDictationHandler.kt"

    .line 46
    .line 47
    if-eqz v6, :cond_2

    .line 48
    .line 49
    if-ne v6, v7, :cond_1

    .line 50
    .line 51
    iget-object v2, v4, Lsya;->f:Lxwq;

    .line 52
    .line 53
    iget-object v5, v4, Lsya;->e:Ljava/lang/String;

    .line 54
    .line 55
    iget-object v0, v4, Lsya;->d:Lkye;

    .line 56
    .line 57
    :try_start_0
    invoke-static {v3}, Lacsp;->P(Ljava/lang/Object;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 58
    .line 59
    .line 60
    move-object/from16 v23, v5

    .line 61
    .line 62
    move-object v5, v2

    .line 63
    move-object/from16 v2, v23

    .line 64
    .line 65
    goto/16 :goto_3

    .line 66
    .line 67
    :catchall_0
    move-exception v0

    .line 68
    goto/16 :goto_7

    .line 69
    .line 70
    :cond_1
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 71
    .line 72
    const-string v1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 73
    .line 74
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 75
    .line 76
    .line 77
    throw v0

    .line 78
    :cond_2
    invoke-static {v3}, Lacsp;->P(Ljava/lang/Object;)V

    .line 79
    .line 80
    .line 81
    iget v3, v0, Lkye;->c:I

    .line 82
    .line 83
    invoke-static {v3}, Lkyd;->b(I)Lkyd;

    .line 84
    .line 85
    .line 86
    move-result-object v3

    .line 87
    if-nez v3, :cond_3

    .line 88
    .line 89
    sget-object v3, Lkyd;->e:Lkyd;

    .line 90
    .line 91
    :cond_3
    sget-object v6, Lkyd;->c:Lkyd;

    .line 92
    .line 93
    const/4 v12, 0x0

    .line 94
    if-ne v3, v6, :cond_4

    .line 95
    .line 96
    iget-object v3, v1, Lsyc;->i:Ltjc;

    .line 97
    .line 98
    invoke-virtual {v3}, Ltjc;->c()Lkxe;

    .line 99
    .line 100
    .line 101
    move-result-object v3

    .line 102
    sget-object v6, Lkxe;->g:Lkxe;

    .line 103
    .line 104
    if-ne v3, v6, :cond_4

    .line 105
    .line 106
    sget-object v0, Lsyc;->a:Lxhg;

    .line 107
    .line 108
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 109
    .line 110
    .line 111
    move-result-object v0

    .line 112
    const/16 v2, 0x58

    .line 113
    .line 114
    invoke-interface {v0, v9, v8, v2, v11}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 115
    .line 116
    .line 117
    move-result-object v0

    .line 118
    check-cast v0, Lxhd;

    .line 119
    .line 120
    const-string v2, "Launching Voice IME directly. [SD]"

    .line 121
    .line 122
    invoke-interface {v0, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 123
    .line 124
    .line 125
    iget-object v0, v1, Lsyc;->j:Ladci;

    .line 126
    .line 127
    new-instance v2, Lsyb;

    .line 128
    .line 129
    invoke-direct {v2, v1, v10}, Lsyb;-><init>(Lsyc;Lacvx;)V

    .line 130
    .line 131
    .line 132
    const/4 v1, 0x3

    .line 133
    invoke-static {v0, v10, v12, v2, v1}, Lacyz;->n(Ladci;Lacwc;ILacxw;I)Ladds;

    .line 134
    .line 135
    .line 136
    move-object v5, v10

    .line 137
    return-object v5

    .line 138
    :cond_4
    invoke-static {}, Ljava/util/UUID;->randomUUID()Ljava/util/UUID;

    .line 139
    .line 140
    .line 141
    move-result-object v3

    .line 142
    invoke-virtual {v3}, Ljava/util/UUID;->toString()Ljava/lang/String;

    .line 143
    .line 144
    .line 145
    move-result-object v3

    .line 146
    const-string v6, "toString(...)"

    .line 147
    .line 148
    invoke-static {v3, v6}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 149
    .line 150
    .line 151
    iget-object v6, v1, Lsyc;->n:Luci;

    .line 152
    .line 153
    invoke-virtual {v6}, Luci;->q()Ltjz;

    .line 154
    .line 155
    .line 156
    move-result-object v6

    .line 157
    invoke-virtual {v6}, Ltjz;->e()Ljava/util/Locale;

    .line 158
    .line 159
    .line 160
    move-result-object v6

    .line 161
    iget-boolean v13, v0, Lkye;->b:Z

    .line 162
    .line 163
    if-eqz v13, :cond_5

    .line 164
    .line 165
    sget-object v13, Lkxd;->c:Lkxd;

    .line 166
    .line 167
    goto :goto_1

    .line 168
    :cond_5
    sget-object v13, Lkxd;->b:Lkxd;

    .line 169
    .line 170
    :goto_1
    new-instance v14, Lyjr;

    .line 171
    .line 172
    invoke-direct {v14, v10}, Lyjr;-><init>([B)V

    .line 173
    .line 174
    .line 175
    const-string v15, ""

    .line 176
    .line 177
    iput-object v15, v14, Lyjr;->a:Ljava/lang/String;

    .line 178
    .line 179
    sget-object v15, Lkxd;->b:Lkxd;

    .line 180
    .line 181
    iput-object v15, v14, Lyjr;->e:Ljava/lang/Object;

    .line 182
    .line 183
    sget-object v10, Lkyd;->a:Lkyd;

    .line 184
    .line 185
    iput-object v10, v14, Lyjr;->f:Ljava/lang/Object;

    .line 186
    .line 187
    invoke-virtual {v14, v3}, Lyjr;->c(Ljava/lang/String;)V

    .line 188
    .line 189
    .line 190
    if-eqz v6, :cond_13

    .line 191
    .line 192
    iput-object v6, v14, Lyjr;->d:Ljava/lang/Object;

    .line 193
    .line 194
    invoke-virtual {v14, v6}, Lyjr;->d(Ljava/util/Locale;)V

    .line 195
    .line 196
    .line 197
    iput-object v13, v14, Lyjr;->e:Ljava/lang/Object;

    .line 198
    .line 199
    iget-object v6, v1, Lsyc;->g:Ltjm;

    .line 200
    .line 201
    iget-object v6, v6, Ltjm;->d:Landroid/view/accessibility/AccessibilityManager;

    .line 202
    .line 203
    if-eqz v6, :cond_6

    .line 204
    .line 205
    invoke-virtual {v6}, Landroid/view/accessibility/AccessibilityManager;->isTouchExplorationEnabled()Z

    .line 206
    .line 207
    .line 208
    move-result v6

    .line 209
    if-eqz v6, :cond_6

    .line 210
    .line 211
    sget-object v6, Ltjm;->c:Lj$/time/Duration;

    .line 212
    .line 213
    goto :goto_2

    .line 214
    :cond_6
    sget-object v6, Lkxd;->c:Lkxd;

    .line 215
    .line 216
    invoke-virtual {v13, v6}, Lkxd;->equals(Ljava/lang/Object;)Z

    .line 217
    .line 218
    .line 219
    move-result v6

    .line 220
    if-eqz v6, :cond_7

    .line 221
    .line 222
    sget-object v6, Ltjm;->a:Lj$/time/Duration;

    .line 223
    .line 224
    goto :goto_2

    .line 225
    :cond_7
    sget-object v6, Ltjm;->b:Lj$/time/Duration;

    .line 226
    .line 227
    :goto_2
    if-eqz v6, :cond_12

    .line 228
    .line 229
    iput-object v6, v14, Lyjr;->g:Ljava/lang/Object;

    .line 230
    .line 231
    if-eqz v2, :cond_11

    .line 232
    .line 233
    iput-object v2, v14, Lyjr;->b:Ljava/lang/Object;

    .line 234
    .line 235
    iget v2, v0, Lkye;->c:I

    .line 236
    .line 237
    invoke-static {v2}, Lkyd;->b(I)Lkyd;

    .line 238
    .line 239
    .line 240
    move-result-object v2

    .line 241
    if-nez v2, :cond_8

    .line 242
    .line 243
    sget-object v2, Lkyd;->e:Lkyd;

    .line 244
    .line 245
    :cond_8
    iput-object v2, v14, Lyjr;->f:Ljava/lang/Object;

    .line 246
    .line 247
    invoke-virtual {v14}, Lyjr;->b()Ltjn;

    .line 248
    .line 249
    .line 250
    move-result-object v2

    .line 251
    iget-object v6, v1, Lsyc;->h:Ltea;

    .line 252
    .line 253
    iget-object v10, v2, Ltjn;->g:Ljava/lang/String;

    .line 254
    .line 255
    iget-object v13, v2, Ltjn;->f:Lkxc;

    .line 256
    .line 257
    iget-object v14, v2, Ltjn;->d:Lkxd;

    .line 258
    .line 259
    iget-object v7, v1, Lsyc;->l:Ltfc;

    .line 260
    .line 261
    invoke-virtual {v7}, Ltfc;->a()Ltfd;

    .line 262
    .line 263
    .line 264
    move-result-object v21

    .line 265
    iget v7, v0, Lkye;->c:I

    .line 266
    .line 267
    invoke-static {v7}, Lkyd;->b(I)Lkyd;

    .line 268
    .line 269
    .line 270
    move-result-object v7

    .line 271
    if-nez v7, :cond_9

    .line 272
    .line 273
    sget-object v7, Lkyd;->e:Lkyd;

    .line 274
    .line 275
    :cond_9
    move-object/from16 v19, p3

    .line 276
    .line 277
    move-object/from16 v16, v6

    .line 278
    .line 279
    move-object/from16 v22, v7

    .line 280
    .line 281
    move-object/from16 v17, v10

    .line 282
    .line 283
    move-object/from16 v18, v13

    .line 284
    .line 285
    move-object/from16 v20, v14

    .line 286
    .line 287
    invoke-interface/range {v16 .. v22}, Ltea;->J(Ljava/lang/String;Lkxc;Lj$/time/Duration;Lkxd;Ltfd;Lkyd;)V

    .line 288
    .line 289
    .line 290
    iget-object v6, v1, Lsyc;->m:Lvon;

    .line 291
    .line 292
    invoke-virtual {v6}, Lvon;->g()Z

    .line 293
    .line 294
    .line 295
    move-result v6

    .line 296
    iget v7, v0, Lkye;->c:I

    .line 297
    .line 298
    invoke-static {v7}, Lkyd;->b(I)Lkyd;

    .line 299
    .line 300
    .line 301
    move-result-object v7

    .line 302
    if-nez v7, :cond_a

    .line 303
    .line 304
    sget-object v7, Lkyd;->e:Lkyd;

    .line 305
    .line 306
    :cond_a
    iget-object v10, v1, Lsyc;->i:Ltjc;

    .line 307
    .line 308
    invoke-static {v6, v7, v10}, Lswj;->a(ZLkyd;Ltjc;)Lxwq;

    .line 309
    .line 310
    .line 311
    move-result-object v6

    .line 312
    :try_start_1
    iget-object v7, v1, Lsyc;->k:Lsqi;

    .line 313
    .line 314
    new-instance v10, Lswf;

    .line 315
    .line 316
    invoke-direct {v10}, Ljava/lang/Object;-><init>()V

    .line 317
    .line 318
    .line 319
    iget-object v13, v7, Lsqi;->d:Luci;

    .line 320
    .line 321
    invoke-virtual {v13}, Luci;->q()Ltjz;

    .line 322
    .line 323
    .line 324
    move-result-object v13

    .line 325
    invoke-virtual {v13}, Ltjz;->l()Z

    .line 326
    .line 327
    .line 328
    move-result v13

    .line 329
    if-nez v13, :cond_b

    .line 330
    .line 331
    new-instance v13, Lyjr;

    .line 332
    .line 333
    invoke-direct {v13, v2}, Lyjr;-><init>(Ltjn;)V

    .line 334
    .line 335
    .line 336
    iput-object v15, v13, Lyjr;->e:Ljava/lang/Object;

    .line 337
    .line 338
    invoke-virtual {v13}, Lyjr;->b()Ltjn;

    .line 339
    .line 340
    .line 341
    move-result-object v2

    .line 342
    :cond_b
    new-instance v13, Lsqh;

    .line 343
    .line 344
    invoke-direct {v13, v7, v2, v10, v12}, Lsqh;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 345
    .line 346
    .line 347
    iget-object v2, v7, Lsqi;->b:Ljava/util/concurrent/Executor;

    .line 348
    .line 349
    invoke-static {v13, v2}, Lxku;->an(Lyag;Ljava/util/concurrent/Executor;)Lycb;

    .line 350
    .line 351
    .line 352
    move-result-object v2

    .line 353
    iput-object v0, v4, Lsya;->d:Lkye;

    .line 354
    .line 355
    iput-object v3, v4, Lsya;->e:Ljava/lang/String;

    .line 356
    .line 357
    iput-object v6, v4, Lsya;->f:Lxwq;

    .line 358
    .line 359
    const/4 v7, 0x1

    .line 360
    iput v7, v4, Lsya;->c:I

    .line 361
    .line 362
    invoke-static {v2, v4}, Lacyz;->q(Lycb;Lacvx;)Ljava/lang/Object;

    .line 363
    .line 364
    .line 365
    move-result-object v2
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_3

    .line 366
    if-eq v2, v5, :cond_10

    .line 367
    .line 368
    move-object v5, v3

    .line 369
    move-object v3, v2

    .line 370
    move-object v2, v5

    .line 371
    move-object v5, v6

    .line 372
    :goto_3
    :try_start_2
    const-string v4, "await(...)"

    .line 373
    .line 374
    invoke-static {v3, v4}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 375
    .line 376
    .line 377
    check-cast v3, Ltjo;

    .line 378
    .line 379
    iget-object v4, v3, Ltjo;->a:Labat;

    .line 380
    .line 381
    sget-object v6, Labat;->K:Labat;

    .line 382
    .line 383
    invoke-virtual {v4, v6}, Labat;->equals(Ljava/lang/Object;)Z

    .line 384
    .line 385
    .line 386
    move-result v6

    .line 387
    if-eqz v6, :cond_c

    .line 388
    .line 389
    sget-object v6, Labat;->b:Labat;

    .line 390
    .line 391
    goto :goto_4

    .line 392
    :cond_c
    move-object v6, v4

    .line 393
    :goto_4
    sget-object v7, Labat;->b:Labat;

    .line 394
    .line 395
    invoke-virtual {v6, v7}, Labat;->equals(Ljava/lang/Object;)Z

    .line 396
    .line 397
    .line 398
    move-result v6

    .line 399
    if-eqz v6, :cond_d

    .line 400
    .line 401
    iget-object v3, v3, Ltjo;->b:Lacjv;

    .line 402
    .line 403
    if-nez v3, :cond_e

    .line 404
    .line 405
    :cond_d
    sget-object v3, Lsyc;->a:Lxhg;

    .line 406
    .line 407
    invoke-virtual {v3}, Lxgw;->c()Lxhu;

    .line 408
    .line 409
    .line 410
    move-result-object v3

    .line 411
    const/16 v6, 0x93

    .line 412
    .line 413
    invoke-interface {v3, v9, v8, v6, v11}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 414
    .line 415
    .line 416
    move-result-object v3

    .line 417
    check-cast v3, Lxhd;

    .line 418
    .line 419
    const-string v6, "Failed to start dictation %s on request from the keyboard with: %s [SD]"

    .line 420
    .line 421
    new-instance v7, Luuk;

    .line 422
    .line 423
    invoke-direct {v7, v4}, Luuk;-><init>(Ljava/lang/Enum;)V

    .line 424
    .line 425
    .line 426
    invoke-interface {v3, v6, v2, v7}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 427
    .line 428
    .line 429
    :cond_e
    iget-object v3, v1, Lsyc;->d:Landroid/content/Context;

    .line 430
    .line 431
    invoke-static {v3}, Lmrb;->b(Landroid/content/Context;)Lmrb;

    .line 432
    .line 433
    .line 434
    move-result-object v3

    .line 435
    iget-boolean v6, v3, Lmrb;->g:Z
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_2

    .line 436
    .line 437
    move-object v3, v2

    .line 438
    :try_start_3
    iget-object v2, v1, Lsyc;->h:Ltea;

    .line 439
    .line 440
    iget v0, v0, Lkye;->c:I

    .line 441
    .line 442
    invoke-static {v0}, Lkyd;->b(I)Lkyd;

    .line 443
    .line 444
    .line 445
    move-result-object v0

    .line 446
    if-nez v0, :cond_f

    .line 447
    .line 448
    sget-object v0, Lkyd;->e:Lkyd;

    .line 449
    .line 450
    :cond_f
    move-object v7, v0

    .line 451
    invoke-interface/range {v2 .. v7}, Ltea;->o(Ljava/lang/String;Labat;Lxwq;ZLkyd;)V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 452
    .line 453
    .line 454
    const/4 v5, 0x0

    .line 455
    goto :goto_6

    .line 456
    :catchall_1
    move-exception v0

    .line 457
    goto :goto_5

    .line 458
    :catchall_2
    move-exception v0

    .line 459
    move-object v3, v2

    .line 460
    :goto_5
    move-object v2, v5

    .line 461
    move-object v5, v3

    .line 462
    goto :goto_7

    .line 463
    :cond_10
    :goto_6
    return-object v5

    .line 464
    :catchall_3
    move-exception v0

    .line 465
    move-object v5, v3

    .line 466
    move-object v2, v6

    .line 467
    :goto_7
    sget-object v3, Lsyc;->a:Lxhg;

    .line 468
    .line 469
    invoke-virtual {v3}, Lxgw;->c()Lxhu;

    .line 470
    .line 471
    .line 472
    move-result-object v3

    .line 473
    check-cast v3, Lxhd;

    .line 474
    .line 475
    invoke-interface {v3, v0}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 476
    .line 477
    .line 478
    move-result-object v3

    .line 479
    const/16 v4, 0xa6

    .line 480
    .line 481
    invoke-interface {v3, v9, v8, v4, v11}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 482
    .line 483
    .line 484
    move-result-object v3

    .line 485
    check-cast v3, Lxhd;

    .line 486
    .line 487
    const-string v4, "Failed to start dictation %s on request from the keyboard [SD]"

    .line 488
    .line 489
    invoke-interface {v3, v4, v5}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 490
    .line 491
    .line 492
    iget-object v1, v1, Lsyc;->h:Ltea;

    .line 493
    .line 494
    sget-object v3, Labat;->V:Labat;

    .line 495
    .line 496
    invoke-interface {v1, v5, v3, v0, v2}, Ltea;->n(Ljava/lang/String;Labat;Ljava/lang/Throwable;Lxwq;)V

    .line 497
    .line 498
    .line 499
    throw v0

    .line 500
    :cond_11
    new-instance v0, Ljava/lang/NullPointerException;

    .line 501
    .line 502
    const-string v1, "Null requester"

    .line 503
    .line 504
    invoke-direct {v0, v1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 505
    .line 506
    .line 507
    throw v0

    .line 508
    :cond_12
    new-instance v0, Ljava/lang/NullPointerException;

    .line 509
    .line 510
    const-string v1, "Null idleTimeout"

    .line 511
    .line 512
    invoke-direct {v0, v1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 513
    .line 514
    .line 515
    throw v0

    .line 516
    :cond_13
    new-instance v0, Ljava/lang/NullPointerException;

    .line 517
    .line 518
    const-string v1, "Null initialSpokenLocale"

    .line 519
    .line 520
    invoke-direct {v0, v1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 521
    .line 522
    .line 523
    throw v0
.end method
