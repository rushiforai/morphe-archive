.class public final Lpep;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lpdx;
.implements Lpew;
.implements Lobz;


# static fields
.field public static final a:Lxhg;

.field public static final b:Locc;

.field private static final v:Lwyx;


# instance fields
.field public final c:Lpeo;

.field public d:Lpnp;

.field public e:Lqgf;

.field public f:Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;

.field public g:Lqgf;

.field public h:Lpdy;

.field public i:Z

.field public j:J

.field public k:J

.field public l:Z

.field public final m:Lpeb;

.field public final n:Lcom/google/android/libraries/inputmethod/metadata/ImeDef;

.field public final o:Lqzm;

.field public final p:Lpea;

.field public final q:Lpdq;

.field public final r:Lpey;

.field public s:Lpni;

.field public t:Lpnl;

.field public u:Z

.field private final w:Lpnq;

.field private x:Lqgf;

.field private y:Z


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/inputbundle/KeyboardWrapper"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lpep;->a:Lxhg;

    .line 8
    .line 9
    new-instance v0, Locc;

    .line 10
    .line 11
    const-string v1, "KeyboardWrapper"

    .line 12
    .line 13
    invoke-direct {v0, v1}, Locc;-><init>(Ljava/lang/String;)V

    .line 14
    .line 15
    .line 16
    sput-object v0, Lpep;->b:Locc;

    .line 17
    .line 18
    sget-object v0, Lqge;->d:Lqge;

    .line 19
    .line 20
    sget-object v1, Lqge;->c:Lqge;

    .line 21
    .line 22
    invoke-static {v0, v1}, Lwyx;->r(Ljava/lang/Object;Ljava/lang/Object;)Lwyx;

    .line 23
    .line 24
    .line 25
    move-result-object v0

    .line 26
    sput-object v0, Lpep;->v:Lwyx;

    .line 27
    .line 28
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lpeb;Lcom/google/android/libraries/inputmethod/metadata/ImeDef;Lpnq;Lpea;Lpdq;)V
    .locals 7

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    sget-object v0, Lpdy;->a:Lpdy;

    .line 5
    .line 6
    iput-object v0, p0, Lpep;->h:Lpdy;

    .line 7
    .line 8
    const/4 v0, 0x1

    .line 9
    iput-boolean v0, p0, Lpep;->i:Z

    .line 10
    .line 11
    const-wide/16 v1, 0x0

    .line 12
    .line 13
    iput-wide v1, p0, Lpep;->j:J

    .line 14
    .line 15
    iput-wide v1, p0, Lpep;->k:J

    .line 16
    .line 17
    new-instance v1, Lpeo;

    .line 18
    .line 19
    new-instance v6, Lpjz;

    .line 20
    .line 21
    invoke-direct {v6, p0, v0}, Lpjz;-><init>(Ljava/lang/Object;I)V

    .line 22
    .line 23
    .line 24
    sget-object v0, Lqfy;->a:Lxhg;

    .line 25
    .line 26
    invoke-static {p1}, Lqev;->E(Landroid/content/Context;)Lqfy;

    .line 27
    .line 28
    .line 29
    move-result-object v5

    .line 30
    move-object v2, p1

    .line 31
    move-object v4, p2

    .line 32
    move-object v3, p3

    .line 33
    invoke-direct/range {v1 .. v6}, Lpeo;-><init>(Landroid/content/Context;Lcom/google/android/libraries/inputmethod/metadata/ImeDef;Lpeb;Lqfy;Ljava/util/function/Consumer;)V

    .line 34
    .line 35
    .line 36
    iput-object v1, p0, Lpep;->c:Lpeo;

    .line 37
    .line 38
    iput-object p4, p0, Lpep;->w:Lpnq;

    .line 39
    .line 40
    invoke-static {v2}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 41
    .line 42
    .line 43
    move-result-object p1

    .line 44
    iput-object p1, p0, Lpep;->o:Lqzm;

    .line 45
    .line 46
    iput-object v4, p0, Lpep;->m:Lpeb;

    .line 47
    .line 48
    iput-object v3, p0, Lpep;->n:Lcom/google/android/libraries/inputmethod/metadata/ImeDef;

    .line 49
    .line 50
    iput-object p5, p0, Lpep;->p:Lpea;

    .line 51
    .line 52
    iput-object p6, p0, Lpep;->q:Lpdq;

    .line 53
    .line 54
    new-instance p1, Lpey;

    .line 55
    .line 56
    invoke-direct {p1, v1, p0, p4}, Lpey;-><init>(Lpeo;Lpew;Lpnq;)V

    .line 57
    .line 58
    .line 59
    iput-object p1, p0, Lpep;->r:Lpey;

    .line 60
    .line 61
    return-void
.end method


# virtual methods
.method public final a(Lpnp;Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;Lqge;)V
    .locals 19

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    move-object/from16 v6, p1

    .line 4
    .line 5
    move-object/from16 v7, p2

    .line 6
    .line 7
    move-object/from16 v5, p3

    .line 8
    .line 9
    const-string v0, "The returned keyboard %s is not expected: %s"

    .line 10
    .line 11
    const-string v2, "onKeyboardReady"

    .line 12
    .line 13
    const-string v3, "com/google/android/libraries/inputmethod/inputbundle/KeyboardWrapper"

    .line 14
    .line 15
    const-string v4, "KeyboardWrapper.onKeyboardReady"

    .line 16
    .line 17
    invoke-static {v4}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 18
    .line 19
    .line 20
    const-string v4, "KeyboardWrapper.java"

    .line 21
    .line 22
    :try_start_0
    iget-object v8, v1, Lpep;->g:Lqgf;

    .line 23
    .line 24
    const/4 v9, 0x0

    .line 25
    if-eqz v8, :cond_0

    .line 26
    .line 27
    iget-object v8, v8, Lqgf;->a:Lqge;

    .line 28
    .line 29
    goto :goto_0

    .line 30
    :cond_0
    move-object v8, v9

    .line 31
    :goto_0
    sget-object v10, Lpep;->a:Lxhg;

    .line 32
    .line 33
    invoke-virtual {v10}, Lxgw;->b()Lxhu;

    .line 34
    .line 35
    .line 36
    move-result-object v11

    .line 37
    check-cast v11, Lxhd;

    .line 38
    .line 39
    const/16 v12, 0xe2

    .line 40
    .line 41
    invoke-interface {v11, v3, v2, v12, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 42
    .line 43
    .line 44
    move-result-object v11

    .line 45
    check-cast v11, Lxhd;

    .line 46
    .line 47
    const-string v12, "onKeyboardReady(): type=%s(%s), kb=%s"

    .line 48
    .line 49
    invoke-virtual {v1}, Lpep;->b()Lqge;

    .line 50
    .line 51
    .line 52
    move-result-object v13

    .line 53
    invoke-interface {v11, v12, v13, v8, v6}, Lxhd;->O(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 54
    .line 55
    .line 56
    sget-object v11, Lpep;->b:Locc;

    .line 57
    .line 58
    const-string v12, "onKeyboardReady(): currentType=%s, targetType=%s, kbType=%s, kb=%s, kbDef=%s"

    .line 59
    .line 60
    invoke-virtual {v1}, Lpep;->b()Lqge;

    .line 61
    .line 62
    .line 63
    move-result-object v13

    .line 64
    const/4 v14, 0x3

    .line 65
    new-array v15, v14, [Ljava/lang/Object;

    .line 66
    .line 67
    move/from16 v16, v14

    .line 68
    .line 69
    const/4 v14, 0x0

    .line 70
    aput-object v5, v15, v14

    .line 71
    .line 72
    const/4 v14, 0x1

    .line 73
    aput-object v6, v15, v14

    .line 74
    .line 75
    const/16 v18, 0x2

    .line 76
    .line 77
    aput-object v7, v15, v18

    .line 78
    .line 79
    invoke-virtual {v11, v12, v13, v8, v15}, Locc;->d(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;[Ljava/lang/Object;)V

    .line 80
    .line 81
    .line 82
    if-eqz v6, :cond_17

    .line 83
    .line 84
    if-eqz v7, :cond_17

    .line 85
    .line 86
    if-ne v8, v5, :cond_17

    .line 87
    .line 88
    iget-object v0, v1, Lpep;->d:Lpnp;

    .line 89
    .line 90
    const-string v8, "KeyboardWrapper.onKeyboardReadyInternal"

    .line 91
    .line 92
    invoke-static {v8}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_3

    .line 93
    .line 94
    .line 95
    :try_start_1
    iget-object v8, v1, Lpep;->d:Lpnp;

    .line 96
    .line 97
    if-ne v6, v8, :cond_1

    .line 98
    .line 99
    invoke-interface {v6}, Lpnp;->eJ()Z

    .line 100
    .line 101
    .line 102
    move-result v12

    .line 103
    if-eqz v12, :cond_1

    .line 104
    .line 105
    invoke-virtual {v10}, Lxgw;->d()Lxhu;

    .line 106
    .line 107
    .line 108
    move-result-object v2

    .line 109
    check-cast v2, Lxhd;

    .line 110
    .line 111
    const-string v6, "onKeyboardReadyInternal"

    .line 112
    .line 113
    const/16 v7, 0x126

    .line 114
    .line 115
    invoke-interface {v2, v3, v6, v7, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 116
    .line 117
    .line 118
    move-result-object v2

    .line 119
    check-cast v2, Lxhd;

    .line 120
    .line 121
    const-string v3, "The same keyboard is already active."

    .line 122
    .line 123
    invoke-interface {v2, v3}, Lxhd;->t(Ljava/lang/String;)V

    .line 124
    .line 125
    .line 126
    iput-object v9, v1, Lpep;->g:Lqgf;
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_2

    .line 127
    .line 128
    :try_start_2
    invoke-static {}, Landroid/os/Trace;->endSection()V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_3

    .line 129
    .line 130
    .line 131
    goto/16 :goto_3

    .line 132
    .line 133
    :cond_1
    if-eqz v8, :cond_4

    .line 134
    .line 135
    :try_start_3
    invoke-interface {v8}, Lpnp;->eJ()Z

    .line 136
    .line 137
    .line 138
    move-result v12

    .line 139
    if-eqz v12, :cond_4

    .line 140
    .line 141
    iget-object v12, v1, Lpep;->s:Lpni;

    .line 142
    .line 143
    invoke-interface {v8}, Lpnp;->Z()Lpni;

    .line 144
    .line 145
    .line 146
    move-result-object v8

    .line 147
    if-ne v12, v8, :cond_2

    .line 148
    .line 149
    iput-object v9, v1, Lpep;->s:Lpni;

    .line 150
    .line 151
    :cond_2
    iget-object v8, v1, Lpep;->t:Lpnl;

    .line 152
    .line 153
    iget-object v12, v1, Lpep;->d:Lpnp;

    .line 154
    .line 155
    invoke-interface {v12}, Lpnp;->aa()Lpnl;

    .line 156
    .line 157
    .line 158
    move-result-object v12

    .line 159
    if-ne v8, v12, :cond_3

    .line 160
    .line 161
    iput-object v9, v1, Lpep;->t:Lpnl;

    .line 162
    .line 163
    :cond_3
    iget-object v8, v1, Lpep;->d:Lpnp;

    .line 164
    .line 165
    invoke-interface {v8}, Lpnp;->f()V

    .line 166
    .line 167
    .line 168
    iget-object v8, v1, Lpep;->d:Lpnp;

    .line 169
    .line 170
    instance-of v8, v8, Lcom/google/android/apps/inputmethod/libs/clipboard/ClipboardAddEntryKeyboard;

    .line 171
    .line 172
    if-eqz v8, :cond_4

    .line 173
    .line 174
    iget-object v8, v1, Lpep;->m:Lpeb;

    .line 175
    .line 176
    invoke-interface {v8, v9}, Lpeb;->dY(Lpfs;)V

    .line 177
    .line 178
    .line 179
    :cond_4
    iput-object v6, v1, Lpep;->d:Lpnp;

    .line 180
    .line 181
    iput-object v7, v1, Lpep;->f:Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;

    .line 182
    .line 183
    iget-object v8, v1, Lpep;->e:Lqgf;

    .line 184
    .line 185
    iget-object v12, v1, Lpep;->g:Lqgf;

    .line 186
    .line 187
    invoke-static {v8, v12}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 188
    .line 189
    .line 190
    move-result v8

    .line 191
    iget-object v12, v1, Lpep;->g:Lqgf;

    .line 192
    .line 193
    iput-object v12, v1, Lpep;->e:Lqgf;

    .line 194
    .line 195
    iput-object v9, v1, Lpep;->g:Lqgf;

    .line 196
    .line 197
    if-nez v8, :cond_7

    .line 198
    .line 199
    if-eqz v12, :cond_7

    .line 200
    .line 201
    iget-object v8, v1, Lpep;->h:Lpdy;

    .line 202
    .line 203
    sget-object v13, Lpdy;->b:Lpdy;

    .line 204
    .line 205
    if-ne v8, v13, :cond_7

    .line 206
    .line 207
    iget-object v8, v1, Lpep;->p:Lpea;

    .line 208
    .line 209
    iget-object v13, v12, Lqgf;->a:Lqge;

    .line 210
    .line 211
    iget-boolean v15, v8, Lpea;->q:Z

    .line 212
    .line 213
    if-eqz v15, :cond_5

    .line 214
    .line 215
    invoke-virtual {v8, v13}, Lpea;->P(Lqge;)Z

    .line 216
    .line 217
    .line 218
    move-result v15

    .line 219
    if-eqz v15, :cond_5

    .line 220
    .line 221
    iput-object v12, v8, Lpea;->w:Lqgf;

    .line 222
    .line 223
    :cond_5
    iget-object v8, v8, Lpea;->g:Lpeb;

    .line 224
    .line 225
    invoke-interface {v8, v13}, Lpeb;->dT(Lqge;)V

    .line 226
    .line 227
    .line 228
    iget-object v8, v1, Lpep;->e:Lqgf;

    .line 229
    .line 230
    iget-object v8, v8, Lqgf;->a:Lqge;

    .line 231
    .line 232
    sget-object v12, Lqge;->d:Lqge;

    .line 233
    .line 234
    if-eq v8, v12, :cond_6

    .line 235
    .line 236
    sget-object v12, Lqge;->c:Lqge;

    .line 237
    .line 238
    if-ne v8, v12, :cond_7

    .line 239
    .line 240
    :cond_6
    iget-object v12, v1, Lpep;->o:Lqzm;

    .line 241
    .line 242
    invoke-virtual {v1}, Lpep;->e()Ljava/lang/String;

    .line 243
    .line 244
    .line 245
    move-result-object v13

    .line 246
    iget-object v8, v8, Lqge;->m:Ljava/lang/String;

    .line 247
    .line 248
    invoke-virtual {v12, v13, v8}, Lcgm;->i(Ljava/lang/String;Ljava/lang/String;)V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_2

    .line 249
    .line 250
    .line 251
    :cond_7
    :try_start_4
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 252
    .line 253
    .line 254
    iget-object v8, v1, Lpep;->h:Lpdy;

    .line 255
    .line 256
    sget-object v12, Lpdy;->b:Lpdy;

    .line 257
    .line 258
    if-ne v8, v12, :cond_14

    .line 259
    .line 260
    iput-boolean v14, v1, Lpep;->y:Z
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_3

    .line 261
    .line 262
    :try_start_5
    const-string v2, "KeyboardWrapper.doActivateKeyboard"

    .line 263
    .line 264
    invoke-static {v2}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_1

    .line 265
    .line 266
    .line 267
    :try_start_6
    iget-object v2, v1, Lpep;->e:Lqgf;

    .line 268
    .line 269
    if-eqz v2, :cond_8

    .line 270
    .line 271
    iget-object v6, v2, Lqgf;->a:Lqge;

    .line 272
    .line 273
    iget-object v2, v2, Lqgf;->b:Ljava/lang/Object;

    .line 274
    .line 275
    instance-of v7, v2, Lpnm;

    .line 276
    .line 277
    if-eqz v7, :cond_9

    .line 278
    .line 279
    check-cast v2, Lpnm;

    .line 280
    .line 281
    iget-object v2, v2, Lpnm;->b:Ljava/lang/Object;

    .line 282
    .line 283
    goto :goto_1

    .line 284
    :cond_8
    move-object v2, v9

    .line 285
    move-object v6, v2

    .line 286
    :cond_9
    :goto_1
    invoke-virtual {v10}, Lxgw;->b()Lxhu;

    .line 287
    .line 288
    .line 289
    move-result-object v7

    .line 290
    check-cast v7, Lxhd;

    .line 291
    .line 292
    const-string v8, "doActivateKeyboard"

    .line 293
    .line 294
    const/16 v10, 0x26a

    .line 295
    .line 296
    invoke-interface {v7, v3, v8, v10, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 297
    .line 298
    .line 299
    move-result-object v3

    .line 300
    check-cast v3, Lxhd;

    .line 301
    .line 302
    const-string v4, "doActivateKeyboard(): %s"

    .line 303
    .line 304
    invoke-interface {v3, v4, v6}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 305
    .line 306
    .line 307
    const-string v3, "doActivateKeyboard(): keyboardType=%s"

    .line 308
    .line 309
    invoke-virtual {v11, v3, v6}, Locc;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 310
    .line 311
    .line 312
    iget-object v3, v1, Lpep;->m:Lpeb;

    .line 313
    .line 314
    invoke-interface {v3}, Lpeb;->j()V

    .line 315
    .line 316
    .line 317
    sget-object v4, Lqgi;->a:Lqgi;

    .line 318
    .line 319
    invoke-virtual {v1, v4}, Lpep;->k(Lqgi;)V

    .line 320
    .line 321
    .line 322
    sget-object v4, Lqgi;->b:Lqgi;

    .line 323
    .line 324
    invoke-virtual {v1, v4}, Lpep;->k(Lqgi;)V

    .line 325
    .line 326
    .line 327
    invoke-interface {v3}, Lpeb;->q()V

    .line 328
    .line 329
    .line 330
    iget-object v4, v1, Lpep;->q:Lpdq;

    .line 331
    .line 332
    iget-object v7, v1, Lpep;->d:Lpnp;

    .line 333
    .line 334
    iget-object v8, v4, Lpdq;->e:Lpds;

    .line 335
    .line 336
    invoke-interface {v8, v7}, Lpds;->d(Lpnp;)V

    .line 337
    .line 338
    .line 339
    const/4 v7, 0x0

    .line 340
    iput-boolean v7, v4, Lpdq;->f:Z

    .line 341
    .line 342
    iget-object v7, v1, Lpep;->d:Lpnp;

    .line 343
    .line 344
    if-eqz v7, :cond_a

    .line 345
    .line 346
    invoke-interface {v7}, Lpnp;->eD()V

    .line 347
    .line 348
    .line 349
    :cond_a
    invoke-interface {v3}, Lpeb;->dA()Landroid/view/inputmethod/EditorInfo;

    .line 350
    .line 351
    .line 352
    move-result-object v7

    .line 353
    if-eqz v7, :cond_e

    .line 354
    .line 355
    iget-object v8, v1, Lpep;->d:Lpnp;

    .line 356
    .line 357
    if-eqz v8, :cond_b

    .line 358
    .line 359
    invoke-interface {v8, v7, v2}, Lpnp;->e(Landroid/view/inputmethod/EditorInfo;Ljava/lang/Object;)V

    .line 360
    .line 361
    .line 362
    invoke-interface {v3}, Lpeb;->dB()Lmrd;

    .line 363
    .line 364
    .line 365
    move-result-object v2

    .line 366
    invoke-interface {v2}, Lmrd;->u()Z

    .line 367
    .line 368
    .line 369
    move-result v2

    .line 370
    if-eqz v2, :cond_b

    .line 371
    .line 372
    iget-object v2, v1, Lpep;->d:Lpnp;

    .line 373
    .line 374
    invoke-interface {v2}, Lpnp;->eB()Ljava/lang/String;

    .line 375
    .line 376
    .line 377
    move-result-object v2

    .line 378
    invoke-interface {v3, v2}, Lpeb;->dZ(Ljava/lang/CharSequence;)V

    .line 379
    .line 380
    .line 381
    :cond_b
    iget-object v2, v1, Lpep;->r:Lpey;

    .line 382
    .line 383
    iget-boolean v8, v2, Lpey;->e:Z

    .line 384
    .line 385
    if-nez v8, :cond_d

    .line 386
    .line 387
    iput-boolean v14, v2, Lpey;->e:Z

    .line 388
    .line 389
    iput-object v7, v2, Lpey;->d:Landroid/view/inputmethod/EditorInfo;

    .line 390
    .line 391
    iget-object v7, v2, Lpey;->b:Ljava/util/HashMap;

    .line 392
    .line 393
    invoke-virtual {v7}, Ljava/util/HashMap;->entrySet()Ljava/util/Set;

    .line 394
    .line 395
    .line 396
    move-result-object v7

    .line 397
    invoke-interface {v7}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 398
    .line 399
    .line 400
    move-result-object v7

    .line 401
    :goto_2
    invoke-interface {v7}, Ljava/util/Iterator;->hasNext()Z

    .line 402
    .line 403
    .line 404
    move-result v8

    .line 405
    if-eqz v8, :cond_d

    .line 406
    .line 407
    invoke-interface {v7}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 408
    .line 409
    .line 410
    move-result-object v8

    .line 411
    check-cast v8, Ljava/util/Map$Entry;

    .line 412
    .line 413
    invoke-interface {v8}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 414
    .line 415
    .line 416
    move-result-object v10

    .line 417
    check-cast v10, Lqge;

    .line 418
    .line 419
    invoke-interface {v8}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 420
    .line 421
    .line 422
    move-result-object v8

    .line 423
    check-cast v8, Lpex;

    .line 424
    .line 425
    iget-object v11, v8, Lpex;->b:Ljava/lang/Object;

    .line 426
    .line 427
    if-nez v11, :cond_c

    .line 428
    .line 429
    iget-boolean v8, v8, Lpex;->a:Z

    .line 430
    .line 431
    if-eqz v8, :cond_c

    .line 432
    .line 433
    iget-object v8, v2, Lpey;->a:Lpeo;

    .line 434
    .line 435
    iget-object v11, v2, Lpey;->c:Lpnq;

    .line 436
    .line 437
    const/4 v13, 0x0

    .line 438
    invoke-virtual {v8, v10, v2, v11, v13}, Lpeo;->g(Lqge;Lpdx;Lpnq;Z)V

    .line 439
    .line 440
    .line 441
    :cond_c
    goto :goto_2

    .line 442
    :cond_d
    invoke-virtual {v1}, Lpep;->g()V

    .line 443
    .line 444
    .line 445
    invoke-virtual {v1}, Lpep;->h()V

    .line 446
    .line 447
    .line 448
    :cond_e
    invoke-virtual {v1, v14}, Lpep;->o(Z)V

    .line 449
    .line 450
    .line 451
    iget-object v2, v1, Lpep;->p:Lpea;

    .line 452
    .line 453
    iget-object v7, v2, Lpea;->s:Lpdy;

    .line 454
    .line 455
    if-ne v7, v12, :cond_f

    .line 456
    .line 457
    if-eqz v6, :cond_f

    .line 458
    .line 459
    invoke-virtual {v2}, Lpea;->c()Lozy;

    .line 460
    .line 461
    .line 462
    move-result-object v2

    .line 463
    invoke-interface {v2, v6}, Lozy;->fQ(Lqge;)V

    .line 464
    .line 465
    .line 466
    :cond_f
    iget-boolean v2, v4, Lpdq;->f:Z

    .line 467
    .line 468
    if-nez v2, :cond_10

    .line 469
    .line 470
    invoke-virtual {v4}, Lpdq;->e()V

    .line 471
    .line 472
    .line 473
    invoke-virtual {v4}, Lpdq;->b()V

    .line 474
    .line 475
    .line 476
    :cond_10
    iget-object v2, v1, Lpep;->d:Lpnp;

    .line 477
    .line 478
    if-eqz v2, :cond_11

    .line 479
    .line 480
    invoke-interface {v2}, Lpnp;->eG()V

    .line 481
    .line 482
    .line 483
    :cond_11
    iget-object v2, v1, Lpep;->d:Lpnp;

    .line 484
    .line 485
    instance-of v4, v2, Lcom/google/android/apps/inputmethod/libs/clipboard/ClipboardAddEntryKeyboard;

    .line 486
    .line 487
    if-eqz v4, :cond_13

    .line 488
    .line 489
    check-cast v2, Lcom/google/android/apps/inputmethod/libs/clipboard/ClipboardAddEntryKeyboard;

    .line 490
    .line 491
    iget-object v2, v2, Lcom/google/android/apps/inputmethod/libs/clipboard/ClipboardAddEntryKeyboard;->a:Lcom/google/android/libraries/inputmethod/widgets/EditTextOnKeyboard;

    .line 492
    .line 493
    if-nez v2, :cond_12

    .line 494
    .line 495
    move-object v2, v9

    .line 496
    :cond_12
    invoke-interface {v3, v2}, Lpeb;->dY(Lpfs;)V

    .line 497
    .line 498
    .line 499
    :cond_13
    invoke-virtual {v1}, Lpep;->d()Lqhw;

    .line 500
    .line 501
    .line 502
    move-result-object v2

    .line 503
    sget-object v3, Lpee;->h:Lpee;

    .line 504
    .line 505
    iget-object v4, v1, Lpep;->d:Lpnp;

    .line 506
    .line 507
    iget-object v7, v1, Lpep;->n:Lcom/google/android/libraries/inputmethod/metadata/ImeDef;

    .line 508
    .line 509
    iget-object v8, v7, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->c:Ljava/lang/String;

    .line 510
    .line 511
    iget-object v7, v7, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->f:Lskw;

    .line 512
    .line 513
    const/4 v10, 0x4

    .line 514
    new-array v10, v10, [Ljava/lang/Object;

    .line 515
    .line 516
    const/16 v17, 0x0

    .line 517
    .line 518
    aput-object v4, v10, v17

    .line 519
    .line 520
    aput-object v6, v10, v14

    .line 521
    .line 522
    aput-object v8, v10, v18

    .line 523
    .line 524
    aput-object v7, v10, v16

    .line 525
    .line 526
    invoke-interface {v2, v3, v10}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_0

    .line 527
    .line 528
    .line 529
    :try_start_7
    invoke-static {}, Landroid/os/Trace;->endSection()V
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_1

    .line 530
    .line 531
    .line 532
    const/4 v13, 0x0

    .line 533
    :try_start_8
    iput-boolean v13, v1, Lpep;->y:Z

    .line 534
    .line 535
    sget-object v2, Lpef;->b:Lpef;

    .line 536
    .line 537
    iget-wide v3, v1, Lpep;->j:J

    .line 538
    .line 539
    invoke-virtual {v1, v2, v3, v4}, Lpep;->n(Lqif;J)V

    .line 540
    .line 541
    .line 542
    sget-object v2, Lpef;->c:Lpef;

    .line 543
    .line 544
    iget-wide v3, v1, Lpep;->k:J

    .line 545
    .line 546
    invoke-virtual {v1, v2, v3, v4}, Lpep;->n(Lqif;J)V
    :try_end_8
    .catchall {:try_start_8 .. :try_end_8} :catchall_3

    .line 547
    .line 548
    .line 549
    goto :goto_3

    .line 550
    :catchall_0
    move-exception v0

    .line 551
    :try_start_9
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 552
    .line 553
    .line 554
    throw v0
    :try_end_9
    .catchall {:try_start_9 .. :try_end_9} :catchall_1

    .line 555
    :catchall_1
    move-exception v0

    .line 556
    const/4 v13, 0x0

    .line 557
    :try_start_a
    iput-boolean v13, v1, Lpep;->y:Z

    .line 558
    .line 559
    throw v0

    .line 560
    :cond_14
    invoke-virtual {v10}, Lxgw;->d()Lxhu;

    .line 561
    .line 562
    .line 563
    move-result-object v8

    .line 564
    check-cast v8, Lxhd;

    .line 565
    .line 566
    const/16 v10, 0xf4

    .line 567
    .line 568
    invoke-interface {v8, v3, v2, v10, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 569
    .line 570
    .line 571
    move-result-object v2

    .line 572
    check-cast v2, Lxhd;

    .line 573
    .line 574
    const-string v3, "Keyboard was switched but not activated. keyboardStatus: %s, kbtype: %s, kb:%s, kbDef:%s"

    .line 575
    .line 576
    iget-object v4, v1, Lpep;->h:Lpdy;

    .line 577
    .line 578
    invoke-interface/range {v2 .. v7}, Lxhd;->P(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 579
    .line 580
    .line 581
    :goto_3
    iget-boolean v2, v1, Lpep;->l:Z

    .line 582
    .line 583
    if-eqz v2, :cond_16

    .line 584
    .line 585
    const/4 v13, 0x0

    .line 586
    iput-boolean v13, v1, Lpep;->l:Z

    .line 587
    .line 588
    if-nez v0, :cond_16

    .line 589
    .line 590
    iget-boolean v0, v1, Lpep;->i:Z

    .line 591
    .line 592
    if-eqz v0, :cond_16

    .line 593
    .line 594
    sget-object v0, Lpep;->v:Lwyx;

    .line 595
    .line 596
    move-object v2, v0

    .line 597
    check-cast v2, Lxed;

    .line 598
    .line 599
    iget v2, v2, Lxed;->d:I

    .line 600
    .line 601
    const/4 v14, 0x0

    .line 602
    :goto_4
    if-ge v14, v2, :cond_16

    .line 603
    .line 604
    invoke-interface {v0, v14}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 605
    .line 606
    .line 607
    move-result-object v3

    .line 608
    check-cast v3, Lqge;

    .line 609
    .line 610
    if-eq v3, v5, :cond_15

    .line 611
    .line 612
    invoke-virtual {v1, v3}, Lpep;->i(Lqge;)V

    .line 613
    .line 614
    .line 615
    :cond_15
    add-int/lit8 v14, v14, 0x1

    .line 616
    .line 617
    goto :goto_4

    .line 618
    :cond_16
    iget-object v0, v1, Lpep;->x:Lqgf;

    .line 619
    .line 620
    if-eqz v0, :cond_1b

    .line 621
    .line 622
    iput-object v9, v1, Lpep;->x:Lqgf;

    .line 623
    .line 624
    invoke-virtual {v1, v0}, Lpep;->m(Lqgf;)V

    .line 625
    .line 626
    .line 627
    goto :goto_5

    .line 628
    :catchall_2
    move-exception v0

    .line 629
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 630
    .line 631
    .line 632
    throw v0

    .line 633
    :cond_17
    if-eq v8, v5, :cond_18

    .line 634
    .line 635
    invoke-virtual {v10}, Lxgw;->b()Lxhu;

    .line 636
    .line 637
    .line 638
    move-result-object v1

    .line 639
    check-cast v1, Lxhd;

    .line 640
    .line 641
    const/16 v6, 0x108

    .line 642
    .line 643
    invoke-interface {v1, v3, v2, v6, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 644
    .line 645
    .line 646
    move-result-object v1

    .line 647
    check-cast v1, Lxhd;

    .line 648
    .line 649
    invoke-interface {v1, v0, v5, v8}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 650
    .line 651
    .line 652
    invoke-virtual {v11, v0, v5, v8}, Locc;->c(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 653
    .line 654
    .line 655
    goto :goto_5

    .line 656
    :cond_18
    iput-object v9, v1, Lpep;->g:Lqgf;

    .line 657
    .line 658
    const-string v0, "onKeyboardReady(): null kb or kbDef for targetType=%s"

    .line 659
    .line 660
    invoke-virtual {v11, v0, v8}, Locc;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 661
    .line 662
    .line 663
    iget-boolean v0, v1, Lpep;->l:Z
    :try_end_a
    .catchall {:try_start_a .. :try_end_a} :catchall_3

    .line 664
    .line 665
    const-string v6, "onKeyboardReady(): Failed to fetch keyboard for %s"

    .line 666
    .line 667
    if-eqz v0, :cond_1a

    .line 668
    .line 669
    :try_start_b
    iget-object v0, v1, Lpep;->p:Lpea;

    .line 670
    .line 671
    invoke-virtual {v0}, Lpea;->j()Lqge;

    .line 672
    .line 673
    .line 674
    move-result-object v0

    .line 675
    if-eq v5, v0, :cond_19

    .line 676
    .line 677
    new-instance v2, Lqgf;

    .line 678
    .line 679
    invoke-direct {v2, v0, v9}, Lqgf;-><init>(Lqge;Ljava/lang/Object;)V

    .line 680
    .line 681
    .line 682
    iput-object v2, v1, Lpep;->g:Lqgf;

    .line 683
    .line 684
    invoke-virtual {v1, v0, v1}, Lpep;->j(Lqge;Lpdx;)V

    .line 685
    .line 686
    .line 687
    goto :goto_5

    .line 688
    :cond_19
    invoke-virtual {v11, v6, v5}, Locc;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 689
    .line 690
    .line 691
    new-instance v0, Lwsr;

    .line 692
    .line 693
    const-string v1, "Failed to fetch keyboard for %s when activating"

    .line 694
    .line 695
    new-array v2, v14, [Ljava/lang/Object;

    .line 696
    .line 697
    const/16 v17, 0x0

    .line 698
    .line 699
    aput-object v5, v2, v17

    .line 700
    .line 701
    invoke-static {v1, v2}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 702
    .line 703
    .line 704
    move-result-object v1

    .line 705
    invoke-direct {v0, v1}, Lwsr;-><init>(Ljava/lang/String;)V

    .line 706
    .line 707
    .line 708
    throw v0

    .line 709
    :cond_1a
    invoke-virtual {v10}, Lxgw;->c()Lxhu;

    .line 710
    .line 711
    .line 712
    move-result-object v0

    .line 713
    check-cast v0, Lxhd;

    .line 714
    .line 715
    const/16 v1, 0x11b

    .line 716
    .line 717
    invoke-interface {v0, v3, v2, v1, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 718
    .line 719
    .line 720
    move-result-object v0

    .line 721
    check-cast v0, Lxhd;

    .line 722
    .line 723
    const-string v1, "Failed to fetch keyboard for %s"

    .line 724
    .line 725
    invoke-interface {v0, v1, v5}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 726
    .line 727
    .line 728
    invoke-virtual {v11, v6, v5}, Locc;->b(Ljava/lang/String;Ljava/lang/Object;)V
    :try_end_b
    .catchall {:try_start_b .. :try_end_b} :catchall_3

    .line 729
    .line 730
    .line 731
    :cond_1b
    :goto_5
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 732
    .line 733
    .line 734
    return-void

    .line 735
    :catchall_3
    move-exception v0

    .line 736
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 737
    .line 738
    .line 739
    throw v0
.end method

.method public final b()Lqge;
    .locals 0

    .line 1
    iget-object p0, p0, Lpep;->e:Lqgf;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    iget-object p0, p0, Lqgf;->a:Lqge;

    .line 6
    .line 7
    goto :goto_0

    .line 8
    :cond_0
    const/4 p0, 0x0

    .line 9
    :goto_0
    return-object p0
.end method

.method final c()Lqgf;
    .locals 3

    .line 1
    iget-object v0, p0, Lpep;->e:Lqgf;

    .line 2
    .line 3
    iget-object v1, p0, Lpep;->d:Lpnp;

    .line 4
    .line 5
    if-eqz v1, :cond_0

    .line 6
    .line 7
    invoke-interface {v1}, Lpnp;->eJ()Z

    .line 8
    .line 9
    .line 10
    move-result v2

    .line 11
    if-eqz v2, :cond_0

    .line 12
    .line 13
    if-eqz v0, :cond_0

    .line 14
    .line 15
    invoke-interface {v1}, Lpnp;->eA()Ljava/lang/Object;

    .line 16
    .line 17
    .line 18
    move-result-object v1

    .line 19
    iget-object v2, v0, Lqgf;->b:Ljava/lang/Object;

    .line 20
    .line 21
    if-eq v1, v2, :cond_0

    .line 22
    .line 23
    iget-object v0, v0, Lqgf;->a:Lqge;

    .line 24
    .line 25
    new-instance v2, Lqgf;

    .line 26
    .line 27
    invoke-direct {v2, v0, v1}, Lqgf;-><init>(Lqge;Ljava/lang/Object;)V

    .line 28
    .line 29
    .line 30
    iput-object v2, p0, Lpep;->e:Lqgf;

    .line 31
    .line 32
    :cond_0
    iget-object p0, p0, Lpep;->e:Lqgf;

    .line 33
    .line 34
    return-object p0
.end method

.method public final d()Lqhw;
    .locals 0

    .line 1
    iget-object p0, p0, Lpep;->m:Lpeb;

    .line 2
    .line 3
    invoke-interface {p0}, Lpeb;->dK()Lqhw;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final dump(Landroid/util/Printer;Z)V
    .locals 3

    .line 1
    iget-object v0, p0, Lpep;->d:Lpnp;

    .line 2
    .line 3
    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    const-string v1, "keyboard = "

    .line 12
    .line 13
    invoke-virtual {v1, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    invoke-interface {p1, v0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 18
    .line 19
    .line 20
    iget-object v0, p0, Lpep;->f:Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;

    .line 21
    .line 22
    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 23
    .line 24
    .line 25
    move-result-object v0

    .line 26
    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 27
    .line 28
    .line 29
    move-result-object v0

    .line 30
    const-string v1, "keyboardDef = "

    .line 31
    .line 32
    invoke-virtual {v1, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 33
    .line 34
    .line 35
    move-result-object v0

    .line 36
    invoke-interface {p1, v0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 37
    .line 38
    .line 39
    iget-boolean v0, p0, Lpep;->i:Z

    .line 40
    .line 41
    new-instance v1, Ljava/lang/StringBuilder;

    .line 42
    .line 43
    const-string v2, "shouldPrefetchNonPrimeKeyboardDef = "

    .line 44
    .line 45
    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 46
    .line 47
    .line 48
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;

    .line 49
    .line 50
    .line 51
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 52
    .line 53
    .line 54
    move-result-object v0

    .line 55
    invoke-interface {p1, v0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 56
    .line 57
    .line 58
    iget-boolean v0, p0, Lpep;->l:Z

    .line 59
    .line 60
    new-instance v1, Ljava/lang/StringBuilder;

    .line 61
    .line 62
    const-string v2, "isActivatingWaitForKeyboard = "

    .line 63
    .line 64
    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 65
    .line 66
    .line 67
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;

    .line 68
    .line 69
    .line 70
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 71
    .line 72
    .line 73
    move-result-object v0

    .line 74
    invoke-interface {p1, v0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 75
    .line 76
    .line 77
    iget-boolean v0, p0, Lpep;->y:Z

    .line 78
    .line 79
    new-instance v1, Ljava/lang/StringBuilder;

    .line 80
    .line 81
    const-string v2, "isInOnKeyboardReady = "

    .line 82
    .line 83
    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 84
    .line 85
    .line 86
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;

    .line 87
    .line 88
    .line 89
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 90
    .line 91
    .line 92
    move-result-object v0

    .line 93
    invoke-interface {p1, v0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 94
    .line 95
    .line 96
    iget-object v0, p0, Lpep;->x:Lqgf;

    .line 97
    .line 98
    invoke-static {v0, p2}, Lqgf;->a(Lqgf;Z)Ljava/lang/String;

    .line 99
    .line 100
    .line 101
    move-result-object v0

    .line 102
    const-string v1, "pendingRecursiveKeyboardSwitch = "

    .line 103
    .line 104
    invoke-virtual {v1, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 105
    .line 106
    .line 107
    move-result-object v0

    .line 108
    invoke-interface {p1, v0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 109
    .line 110
    .line 111
    iget-object v0, p0, Lpep;->e:Lqgf;

    .line 112
    .line 113
    invoke-static {v0, p2}, Lqgf;->a(Lqgf;Z)Ljava/lang/String;

    .line 114
    .line 115
    .line 116
    move-result-object v0

    .line 117
    const-string v1, "currentKeyboardTypeAndPayload = "

    .line 118
    .line 119
    invoke-virtual {v1, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 120
    .line 121
    .line 122
    move-result-object v0

    .line 123
    invoke-interface {p1, v0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 124
    .line 125
    .line 126
    iget-object v0, p0, Lpep;->g:Lqgf;

    .line 127
    .line 128
    invoke-static {v0, p2}, Lqgf;->a(Lqgf;Z)Ljava/lang/String;

    .line 129
    .line 130
    .line 131
    move-result-object v0

    .line 132
    const-string v1, "targetKeyboardTypeAndPayload = "

    .line 133
    .line 134
    invoke-virtual {v1, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 135
    .line 136
    .line 137
    move-result-object v0

    .line 138
    invoke-interface {p1, v0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 139
    .line 140
    .line 141
    iget-object v0, p0, Lpep;->h:Lpdy;

    .line 142
    .line 143
    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 144
    .line 145
    .line 146
    move-result-object v0

    .line 147
    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 148
    .line 149
    .line 150
    move-result-object v0

    .line 151
    const-string v1, "keyboardStatus = "

    .line 152
    .line 153
    invoke-virtual {v1, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 154
    .line 155
    .line 156
    move-result-object v0

    .line 157
    invoke-interface {p1, v0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 158
    .line 159
    .line 160
    iget-object p0, p0, Lpep;->c:Lpeo;

    .line 161
    .line 162
    invoke-virtual {p0, p1, p2}, Lpeo;->dump(Landroid/util/Printer;Z)V

    .line 163
    .line 164
    .line 165
    return-void
.end method

.method public final synthetic dump(Loby;Landroid/util/Printer;Z)V
    .locals 0

    const/4 p1, 0x0

    .line 166
    invoke-interface {p0, p2, p1}, Lobz;->dump(Landroid/util/Printer;Z)V

    return-void
.end method

.method public final e()Ljava/lang/String;
    .locals 1

    .line 1
    iget-object p0, p0, Lpep;->n:Lcom/google/android/libraries/inputmethod/metadata/ImeDef;

    .line 2
    .line 3
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->c:Ljava/lang/String;

    .line 4
    .line 5
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    const-string v0, "RECENT_SYMBOL_DIGIT_KEYBOARD_"

    .line 10
    .line 11
    invoke-virtual {v0, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    return-object p0
.end method

.method public final f(Lojj;)V
    .locals 4

    .line 1
    iget-object v0, p0, Lpep;->d:Lpnp;

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    iget-object v1, p0, Lpep;->p:Lpea;

    .line 6
    .line 7
    invoke-virtual {v1}, Lpea;->j()Lqge;

    .line 8
    .line 9
    .line 10
    move-result-object v2

    .line 11
    sget-object v3, Lqge;->b:Lqge;

    .line 12
    .line 13
    if-ne v2, v3, :cond_0

    .line 14
    .line 15
    invoke-virtual {p0}, Lpep;->b()Lqge;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    if-eq p0, v3, :cond_0

    .line 20
    .line 21
    invoke-interface {v0, p1}, Lpnp;->eL(Lojj;)Z

    .line 22
    .line 23
    .line 24
    move-result p0

    .line 25
    if-eqz p0, :cond_0

    .line 26
    .line 27
    invoke-virtual {v1, v3}, Lpea;->H(Lqge;)V

    .line 28
    .line 29
    .line 30
    :cond_0
    invoke-interface {v0}, Lpnp;->eG()V

    .line 31
    .line 32
    .line 33
    :cond_1
    return-void
.end method

.method public final g()V
    .locals 3

    .line 1
    invoke-virtual {p0}, Lpep;->p()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, 0x0

    .line 6
    if-eqz v0, :cond_2

    .line 7
    .line 8
    iget-object v0, p0, Lpep;->r:Lpey;

    .line 9
    .line 10
    iget-boolean v2, v0, Lpey;->e:Z

    .line 11
    .line 12
    if-eqz v2, :cond_1

    .line 13
    .line 14
    iget-object v0, v0, Lpey;->b:Ljava/util/HashMap;

    .line 15
    .line 16
    invoke-virtual {v0}, Ljava/util/HashMap;->values()Ljava/util/Collection;

    .line 17
    .line 18
    .line 19
    move-result-object v0

    .line 20
    invoke-interface {v0}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 21
    .line 22
    .line 23
    move-result-object v0

    .line 24
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 25
    .line 26
    .line 27
    move-result v2

    .line 28
    if-eqz v2, :cond_1

    .line 29
    .line 30
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 31
    .line 32
    .line 33
    move-result-object v2

    .line 34
    check-cast v2, Lpex;

    .line 35
    .line 36
    iget-object v2, v2, Lpex;->b:Ljava/lang/Object;

    .line 37
    .line 38
    if-eqz v2, :cond_0

    .line 39
    .line 40
    invoke-interface {v2}, Lpnp;->Z()Lpni;

    .line 41
    .line 42
    .line 43
    move-result-object v2

    .line 44
    if-eqz v2, :cond_0

    .line 45
    .line 46
    move-object v1, v2

    .line 47
    goto :goto_1

    .line 48
    :cond_0
    goto :goto_0

    .line 49
    :cond_1
    :goto_1
    if-nez v1, :cond_2

    .line 50
    .line 51
    iget-object v0, p0, Lpep;->d:Lpnp;

    .line 52
    .line 53
    invoke-interface {v0}, Lpnp;->Z()Lpni;

    .line 54
    .line 55
    .line 56
    move-result-object v1

    .line 57
    :cond_2
    iget-object v0, p0, Lpep;->s:Lpni;

    .line 58
    .line 59
    if-eq v0, v1, :cond_5

    .line 60
    .line 61
    if-eqz v0, :cond_3

    .line 62
    .line 63
    const/4 v2, 0x0

    .line 64
    invoke-interface {v0, v2}, Lpni;->l(Z)V

    .line 65
    .line 66
    .line 67
    :cond_3
    iput-object v1, p0, Lpep;->s:Lpni;

    .line 68
    .line 69
    iget-object p0, p0, Lpep;->p:Lpea;

    .line 70
    .line 71
    if-eqz v1, :cond_4

    .line 72
    .line 73
    invoke-interface {v1}, Lpni;->b()Lqec;

    .line 74
    .line 75
    .line 76
    move-result-object v0

    .line 77
    goto :goto_2

    .line 78
    :cond_4
    sget-object v0, Lqec;->a:Lqec;

    .line 79
    .line 80
    :goto_2
    invoke-virtual {p0, v0}, Lpea;->z(Lqec;)V

    .line 81
    .line 82
    .line 83
    :cond_5
    return-void
.end method

.method public final synthetic getDumpableTag()Ljava/lang/String;
    .locals 0

    .line 1
    invoke-static {p0}, Lrfl;->B(Lobz;)Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final h()V
    .locals 3

    .line 1
    invoke-virtual {p0}, Lpep;->p()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, 0x0

    .line 6
    if-eqz v0, :cond_2

    .line 7
    .line 8
    iget-object v0, p0, Lpep;->r:Lpey;

    .line 9
    .line 10
    iget-boolean v2, v0, Lpey;->e:Z

    .line 11
    .line 12
    if-eqz v2, :cond_1

    .line 13
    .line 14
    iget-object v0, v0, Lpey;->b:Ljava/util/HashMap;

    .line 15
    .line 16
    invoke-virtual {v0}, Ljava/util/HashMap;->values()Ljava/util/Collection;

    .line 17
    .line 18
    .line 19
    move-result-object v0

    .line 20
    invoke-interface {v0}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 21
    .line 22
    .line 23
    move-result-object v0

    .line 24
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 25
    .line 26
    .line 27
    move-result v2

    .line 28
    if-eqz v2, :cond_1

    .line 29
    .line 30
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 31
    .line 32
    .line 33
    move-result-object v2

    .line 34
    check-cast v2, Lpex;

    .line 35
    .line 36
    iget-object v2, v2, Lpex;->b:Ljava/lang/Object;

    .line 37
    .line 38
    if-eqz v2, :cond_0

    .line 39
    .line 40
    invoke-interface {v2}, Lpnp;->aa()Lpnl;

    .line 41
    .line 42
    .line 43
    move-result-object v2

    .line 44
    if-eqz v2, :cond_0

    .line 45
    .line 46
    move-object v1, v2

    .line 47
    goto :goto_1

    .line 48
    :cond_0
    goto :goto_0

    .line 49
    :cond_1
    :goto_1
    if-nez v1, :cond_2

    .line 50
    .line 51
    iget-object v0, p0, Lpep;->d:Lpnp;

    .line 52
    .line 53
    invoke-interface {v0}, Lpnp;->aa()Lpnl;

    .line 54
    .line 55
    .line 56
    move-result-object v1

    .line 57
    :cond_2
    iget-object v0, p0, Lpep;->t:Lpnl;

    .line 58
    .line 59
    if-eq v0, v1, :cond_4

    .line 60
    .line 61
    iput-object v1, p0, Lpep;->t:Lpnl;

    .line 62
    .line 63
    iget-object p0, p0, Lpep;->p:Lpea;

    .line 64
    .line 65
    if-eqz v1, :cond_3

    .line 66
    .line 67
    const/4 v0, 0x1

    .line 68
    goto :goto_2

    .line 69
    :cond_3
    const/4 v0, 0x0

    .line 70
    :goto_2
    invoke-virtual {p0, v0}, Lpea;->A(Z)V

    .line 71
    .line 72
    .line 73
    :cond_4
    return-void
.end method

.method public final i(Lqge;)V
    .locals 10

    .line 1
    iget-object v0, p0, Lpep;->c:Lpeo;

    .line 2
    .line 3
    iget-boolean v1, v0, Lpeo;->h:Z

    .line 4
    .line 5
    if-nez v1, :cond_1

    .line 6
    .line 7
    iget-object v1, v0, Lpeo;->g:Lpeb;

    .line 8
    .line 9
    invoke-interface {v1}, Lpeb;->dG()Lpho;

    .line 10
    .line 11
    .line 12
    move-result-object v1

    .line 13
    if-eqz v1, :cond_0

    .line 14
    .line 15
    invoke-virtual {v0, p1}, Lpeo;->b(Lqge;)Lpns;

    .line 16
    .line 17
    .line 18
    move-result-object v2

    .line 19
    if-eqz v2, :cond_0

    .line 20
    .line 21
    iget-object v4, p0, Lpep;->w:Lpnq;

    .line 22
    .line 23
    invoke-virtual {v0}, Lpeo;->d()Ljava/lang/String;

    .line 24
    .line 25
    .line 26
    move-result-object v7

    .line 27
    iget-object v3, v0, Lpeo;->e:Landroid/content/Context;

    .line 28
    .line 29
    iget-object v5, v0, Lpeo;->f:Lcom/google/android/libraries/inputmethod/metadata/ImeDef;

    .line 30
    .line 31
    invoke-virtual {v0, v1}, Lpeo;->h(Lpho;)Lysr;

    .line 32
    .line 33
    .line 34
    move-result-object v8

    .line 35
    invoke-virtual {v0, p1}, Lpeo;->a(Lqge;)I

    .line 36
    .line 37
    .line 38
    move-result p0

    .line 39
    new-instance v9, Lpem;

    .line 40
    .line 41
    const/4 v1, 0x1

    .line 42
    invoke-direct {v9, v0, p0, v1}, Lpem;-><init>(Lpeo;IZ)V

    .line 43
    .line 44
    .line 45
    move-object v6, p1

    .line 46
    invoke-interface/range {v2 .. v9}, Lpns;->K(Landroid/content/Context;Lpnq;Lcom/google/android/libraries/inputmethod/metadata/ImeDef;Lqge;Ljava/lang/String;Lysr;Lpnr;)V

    .line 47
    .line 48
    .line 49
    :cond_0
    return-void

    .line 50
    :cond_1
    new-instance p0, Lwsr;

    .line 51
    .line 52
    const-string p1, "prefetchKeyboardDef is called after all keyboards are closed."

    .line 53
    .line 54
    invoke-direct {p0, p1}, Lwsr;-><init>(Ljava/lang/String;)V

    .line 55
    .line 56
    .line 57
    throw p0
.end method

.method final j(Lqge;Lpdx;)V
    .locals 2

    .line 1
    const-string v0, "KeyboardWrapper.requestKeyboard"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    :try_start_0
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 7
    .line 8
    .line 9
    move-result-wide v0

    .line 10
    iput-wide v0, p0, Lpep;->k:J

    .line 11
    .line 12
    iget-object v0, p0, Lpep;->c:Lpeo;

    .line 13
    .line 14
    iget-object p0, p0, Lpep;->w:Lpnq;

    .line 15
    .line 16
    const/4 v1, 0x1

    .line 17
    invoke-virtual {v0, p1, p2, p0, v1}, Lpeo;->g(Lqge;Lpdx;Lpnq;Z)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 18
    .line 19
    .line 20
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 21
    .line 22
    .line 23
    return-void

    .line 24
    :catchall_0
    move-exception p0

    .line 25
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 26
    .line 27
    .line 28
    throw p0
.end method

.method final k(Lqgi;)V
    .locals 6

    .line 1
    const-string v0, "KeyboardWrapper.requestKeyboardView"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    :try_start_0
    iget-object v0, p0, Lpep;->m:Lpeb;

    .line 7
    .line 8
    invoke-interface {v0}, Lpeb;->dE()Lpdr;

    .line 9
    .line 10
    .line 11
    move-result-object v0

    .line 12
    const-string v1, "KeyboardWrapper.java"

    .line 13
    .line 14
    const-string v2, "KeyboardWrapper.getActiveKeyboardView"

    .line 15
    .line 16
    invoke-static {v2}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 17
    .line 18
    .line 19
    :try_start_1
    iget-object v2, p0, Lpep;->d:Lpnp;

    .line 20
    .line 21
    if-eqz v2, :cond_0

    .line 22
    .line 23
    invoke-interface {v2, p1}, Lpnp;->eW(Lqgi;)Landroid/view/View;

    .line 24
    .line 25
    .line 26
    move-result-object v1
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 27
    :try_start_2
    invoke-static {}, Landroid/os/Trace;->endSection()V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 28
    .line 29
    .line 30
    goto :goto_0

    .line 31
    :cond_0
    :try_start_3
    sget-object v2, Lpep;->a:Lxhg;

    .line 32
    .line 33
    invoke-virtual {v2}, Lxgw;->d()Lxhu;

    .line 34
    .line 35
    .line 36
    move-result-object v2

    .line 37
    check-cast v2, Lxhd;

    .line 38
    .line 39
    const-string v3, "com/google/android/libraries/inputmethod/inputbundle/KeyboardWrapper"

    .line 40
    .line 41
    const-string v4, "getActiveKeyboardView"

    .line 42
    .line 43
    const/16 v5, 0x151

    .line 44
    .line 45
    invoke-interface {v2, v3, v4, v5, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 46
    .line 47
    .line 48
    move-result-object v1

    .line 49
    check-cast v1, Lxhd;

    .line 50
    .line 51
    const-string v2, "keyboard is null imeDef=%s, keyboardDef=%s, type=%s"

    .line 52
    .line 53
    iget-object v3, p0, Lpep;->n:Lcom/google/android/libraries/inputmethod/metadata/ImeDef;

    .line 54
    .line 55
    iget-object v4, p0, Lpep;->f:Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;

    .line 56
    .line 57
    invoke-virtual {p0}, Lpep;->b()Lqge;

    .line 58
    .line 59
    .line 60
    move-result-object v5

    .line 61
    invoke-interface {v1, v2, v3, v4, v5}, Lxhd;->O(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 62
    .line 63
    .line 64
    :try_start_4
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 65
    .line 66
    .line 67
    const/4 v1, 0x0

    .line 68
    :goto_0
    iget-object v2, p0, Lpep;->p:Lpea;

    .line 69
    .line 70
    invoke-virtual {p0}, Lpep;->b()Lqge;

    .line 71
    .line 72
    .line 73
    move-result-object p0

    .line 74
    invoke-interface {v0, p1, v1, v2, p0}, Lpdr;->E(Lqgi;Landroid/view/View;Lpea;Lqge;)V
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_1

    .line 75
    .line 76
    .line 77
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 78
    .line 79
    .line 80
    return-void

    .line 81
    :catchall_0
    move-exception p0

    .line 82
    :try_start_5
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 83
    .line 84
    .line 85
    throw p0
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_1

    .line 86
    :catchall_1
    move-exception p0

    .line 87
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 88
    .line 89
    .line 90
    throw p0
.end method

.method public final l()V
    .locals 2

    .line 1
    const-wide/16 v0, 0x0

    .line 2
    .line 3
    iput-wide v0, p0, Lpep;->j:J

    .line 4
    .line 5
    iput-wide v0, p0, Lpep;->k:J

    .line 6
    .line 7
    return-void
.end method

.method public final m(Lqgf;)V
    .locals 11

    .line 1
    const-string v0, "switchToKeyboard(): requesting %s"

    .line 2
    .line 3
    const-string v1, "switchToKeyboard"

    .line 4
    .line 5
    const-string v2, "com/google/android/libraries/inputmethod/inputbundle/KeyboardWrapper"

    .line 6
    .line 7
    const-string v3, "KeyboardWrapper.switchToKeyboard"

    .line 8
    .line 9
    invoke-static {v3}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 10
    .line 11
    .line 12
    const-string v3, "KeyboardWrapper.java"

    .line 13
    .line 14
    :try_start_0
    iget-boolean v4, p0, Lpep;->y:Z

    .line 15
    .line 16
    if-eqz v4, :cond_0

    .line 17
    .line 18
    iput-object p1, p0, Lpep;->x:Lqgf;

    .line 19
    .line 20
    goto/16 :goto_0

    .line 21
    .line 22
    :cond_0
    iget-object v9, p1, Lqgf;->a:Lqge;

    .line 23
    .line 24
    sget-object v10, Lpep;->a:Lxhg;

    .line 25
    .line 26
    invoke-virtual {v10}, Lxgw;->b()Lxhu;

    .line 27
    .line 28
    .line 29
    move-result-object v4

    .line 30
    check-cast v4, Lxhd;

    .line 31
    .line 32
    const/16 v5, 0x2aa

    .line 33
    .line 34
    invoke-interface {v4, v2, v1, v5, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 35
    .line 36
    .line 37
    move-result-object v4

    .line 38
    check-cast v4, Lxhd;

    .line 39
    .line 40
    const-string v5, "switchToKeyboard(): type=%s, status=%s"

    .line 41
    .line 42
    iget-object v6, p0, Lpep;->h:Lpdy;

    .line 43
    .line 44
    invoke-interface {v4, v5, v9, v6}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 45
    .line 46
    .line 47
    iget-object v4, p0, Lpep;->h:Lpdy;

    .line 48
    .line 49
    sget-object v5, Lpdy;->b:Lpdy;

    .line 50
    .line 51
    if-eq v4, v5, :cond_1

    .line 52
    .line 53
    invoke-virtual {v10}, Lxgw;->b()Lxhu;

    .line 54
    .line 55
    .line 56
    move-result-object p1

    .line 57
    check-cast p1, Lxhd;

    .line 58
    .line 59
    const/16 v0, 0x2ac

    .line 60
    .line 61
    invoke-interface {p1, v2, v1, v0, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 62
    .line 63
    .line 64
    move-result-object p1

    .line 65
    check-cast p1, Lxhd;

    .line 66
    .line 67
    const-string v0, "switchToKeyboard does nothing as keyboardStatus is not ACTIVE but %s"

    .line 68
    .line 69
    iget-object p0, p0, Lpep;->h:Lpdy;

    .line 70
    .line 71
    invoke-interface {p1, v0, p0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 72
    .line 73
    .line 74
    goto :goto_0

    .line 75
    :cond_1
    iget-object v4, p0, Lpep;->g:Lqgf;

    .line 76
    .line 77
    invoke-static {p1, v4}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 78
    .line 79
    .line 80
    move-result v4

    .line 81
    if-eqz v4, :cond_2

    .line 82
    .line 83
    invoke-virtual {v10}, Lxgw;->b()Lxhu;

    .line 84
    .line 85
    .line 86
    move-result-object p0

    .line 87
    check-cast p0, Lxhd;

    .line 88
    .line 89
    const/16 v0, 0x2b1

    .line 90
    .line 91
    invoke-interface {p0, v2, v1, v0, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 92
    .line 93
    .line 94
    move-result-object p0

    .line 95
    check-cast p0, Lxhd;

    .line 96
    .line 97
    const-string v0, "switchToKeyboard does nothing as the parameters are identical (type=%s, payload=%s)"

    .line 98
    .line 99
    iget-object p1, p1, Lqgf;->b:Ljava/lang/Object;

    .line 100
    .line 101
    invoke-interface {p0, v0, v9, p1}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 102
    .line 103
    .line 104
    goto :goto_0

    .line 105
    :cond_2
    iget-object v4, p0, Lpep;->e:Lqgf;

    .line 106
    .line 107
    if-eqz v4, :cond_3

    .line 108
    .line 109
    iget-object v8, v4, Lqgf;->a:Lqge;

    .line 110
    .line 111
    new-instance v4, Lqju;

    .line 112
    .line 113
    const/4 v6, 0x0

    .line 114
    const/4 v7, 0x0

    .line 115
    const/4 v5, 0x0

    .line 116
    invoke-direct/range {v4 .. v9}, Lqju;-><init>(Ljava/lang/String;Lqif;ZLqge;Lqge;)V

    .line 117
    .line 118
    .line 119
    invoke-static {v4}, Lqju;->c(Lqju;)V

    .line 120
    .line 121
    .line 122
    :cond_3
    iget-object v4, p0, Lpep;->g:Lqgf;

    .line 123
    .line 124
    if-eqz v4, :cond_4

    .line 125
    .line 126
    iget-object v5, p0, Lpep;->c:Lpeo;

    .line 127
    .line 128
    iget-object v4, v4, Lqgf;->a:Lqge;

    .line 129
    .line 130
    invoke-virtual {v5, v4, p0}, Lpeo;->f(Lqge;Lpdx;)V

    .line 131
    .line 132
    .line 133
    :cond_4
    iput-object p1, p0, Lpep;->g:Lqgf;

    .line 134
    .line 135
    invoke-virtual {v10}, Lxgw;->b()Lxhu;

    .line 136
    .line 137
    .line 138
    move-result-object p1

    .line 139
    check-cast p1, Lxhd;

    .line 140
    .line 141
    const/16 v4, 0x2be

    .line 142
    .line 143
    invoke-interface {p1, v2, v1, v4, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 144
    .line 145
    .line 146
    move-result-object p1

    .line 147
    check-cast p1, Lxhd;

    .line 148
    .line 149
    invoke-interface {p1, v0, v9}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 150
    .line 151
    .line 152
    sget-object p1, Lpep;->b:Locc;

    .line 153
    .line 154
    invoke-virtual {p1, v0, v9}, Locc;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 155
    .line 156
    .line 157
    invoke-virtual {p0, v9, p0}, Lpep;->j(Lqge;Lpdx;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 158
    .line 159
    .line 160
    :goto_0
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 161
    .line 162
    .line 163
    return-void

    .line 164
    :catchall_0
    move-exception v0

    .line 165
    move-object p0, v0

    .line 166
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 167
    .line 168
    .line 169
    throw p0
.end method

.method public final n(Lqif;J)V
    .locals 2

    .line 1
    const-wide/16 v0, 0x0

    .line 2
    .line 3
    cmp-long v0, p2, v0

    .line 4
    .line 5
    if-lez v0, :cond_0

    .line 6
    .line 7
    invoke-virtual {p0}, Lpep;->d()Lqhw;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 12
    .line 13
    .line 14
    move-result-wide v0

    .line 15
    sub-long/2addr v0, p2

    .line 16
    invoke-interface {p0, p1, v0, v1}, Lqhw;->p(Lqif;J)V

    .line 17
    .line 18
    .line 19
    :cond_0
    return-void
.end method

.method public final o(Z)V
    .locals 4

    .line 1
    iget-object v0, p0, Lpep;->d:Lpnp;

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    const/4 v1, 0x0

    .line 6
    if-eqz p1, :cond_0

    .line 7
    .line 8
    iget-object p0, p0, Lpep;->m:Lpeb;

    .line 9
    .line 10
    sget-object p1, Lpgb;->b:Lpgb;

    .line 11
    .line 12
    new-instance v2, Lwza;

    .line 13
    .line 14
    const/4 v3, 0x4

    .line 15
    invoke-direct {v2, v3}, Lwza;-><init>(I)V

    .line 16
    .line 17
    .line 18
    invoke-static {p1, v2}, Lpjh;->k(Lpgb;Lwza;)Lpgc;

    .line 19
    .line 20
    .line 21
    move-result-object p1

    .line 22
    invoke-interface {p0, p1, v1}, Lpeb;->dF(Lpgc;Z)Lpfg;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    const/4 p1, 0x1

    .line 27
    invoke-interface {p0, p1, p1, v1}, Lpfg;->m(III)Lpgo;

    .line 28
    .line 29
    .line 30
    move-result-object p0

    .line 31
    invoke-virtual {p0}, Lpgo;->q()Z

    .line 32
    .line 33
    .line 34
    move-result v1

    .line 35
    :cond_0
    const-wide p0, 0x2000000000L

    .line 36
    .line 37
    .line 38
    .line 39
    .line 40
    invoke-interface {v0, p0, p1, v1}, Lpnp;->eE(JZ)V

    .line 41
    .line 42
    .line 43
    :cond_1
    return-void
.end method

.method public final p()Z
    .locals 2

    .line 1
    iget-object v0, p0, Lpep;->h:Lpdy;

    .line 2
    .line 3
    sget-object v1, Lpdy;->b:Lpdy;

    .line 4
    .line 5
    if-ne v0, v1, :cond_0

    .line 6
    .line 7
    iget-object p0, p0, Lpep;->d:Lpnp;

    .line 8
    .line 9
    if-eqz p0, :cond_0

    .line 10
    .line 11
    const/4 p0, 0x1

    .line 12
    goto :goto_0

    .line 13
    :cond_0
    const/4 p0, 0x0

    .line 14
    :goto_0
    return p0
.end method

.method final q(Ljava/lang/CharSequence;)Z
    .locals 1

    .line 1
    invoke-virtual {p0}, Lpep;->p()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    iget-object p0, p0, Lpep;->t:Lpnl;

    .line 8
    .line 9
    if-eqz p0, :cond_0

    .line 10
    .line 11
    invoke-interface {p0, p1}, Lpnl;->w(Ljava/lang/CharSequence;)Z

    .line 12
    .line 13
    .line 14
    move-result p0

    .line 15
    goto :goto_0

    .line 16
    :cond_0
    const/4 p0, 0x0

    .line 17
    :goto_0
    return p0
.end method

.method public final synthetic supportDumpOnWorkerThread()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method
