.class public final Ljfg;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljfa;


# static fields
.field public static final b:Lxhg;


# instance fields
.field public final c:Lqhw;

.field private final d:Landroid/content/Context;

.field private final e:Lycf;

.field private final f:Ljev;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/search/emoji/search/EmojiSearchGemmaEngine"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Ljfg;->b:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lqhw;)V
    .locals 7

    .line 1
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    iget-object v3, v0, Lnqa;->b:Lycf;

    .line 6
    .line 7
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    iget-object v4, v0, Lnqa;->c:Lycf;

    .line 12
    .line 13
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 14
    .line 15
    .line 16
    iput-object p1, p0, Ljfg;->d:Landroid/content/Context;

    .line 17
    .line 18
    iput-object p2, p0, Ljfg;->c:Lqhw;

    .line 19
    .line 20
    iput-object v3, p0, Ljfg;->e:Lycf;

    .line 21
    .line 22
    new-instance v0, Ljev;

    .line 23
    .line 24
    sget-object v5, Lgyr;->X:Lgyr;

    .line 25
    .line 26
    sget-object v6, Lgyr;->W:Lgyr;

    .line 27
    .line 28
    move-object v1, p1

    .line 29
    move-object v2, p2

    .line 30
    invoke-direct/range {v0 .. v6}, Ljev;-><init>(Landroid/content/Context;Lqhw;Lycf;Lycf;Lqif;Lqif;)V

    .line 31
    .line 32
    .line 33
    iput-object v0, p0, Ljfg;->f:Ljev;

    .line 34
    .line 35
    return-void
.end method


# virtual methods
.method public final a()Lgmj;
    .locals 0

    .line 1
    invoke-virtual {p0}, Ljfg;->f()Z

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    if-eqz p0, :cond_0

    .line 6
    .line 7
    sget-object p0, Lgmj;->b:Lgmj;

    .line 8
    .line 9
    goto :goto_0

    .line 10
    :cond_0
    sget-object p0, Lgmj;->c:Lgmj;

    .line 11
    .line 12
    :goto_0
    return-object p0
.end method

.method public final b(Landroid/content/Context;Ljava/util/List;Ljex;)Lorm;
    .locals 18

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    invoke-interface/range {p2 .. p2}, Ljava/util/List;->isEmpty()Z

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    sget-object v0, Lxed;->a:Lwyx;

    .line 10
    .line 11
    invoke-static {v0}, Lorm;->l(Ljava/lang/Object;)Lorm;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    return-object v0

    .line 16
    :cond_0
    const/4 v1, 0x0

    .line 17
    move-object/from16 v2, p2

    .line 18
    .line 19
    invoke-interface {v2, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 20
    .line 21
    .line 22
    move-result-object v1

    .line 23
    check-cast v1, Ljava/lang/String;

    .line 24
    .line 25
    invoke-virtual {v1}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 26
    .line 27
    .line 28
    move-result-object v1

    .line 29
    invoke-virtual {v1}, Ljava/lang/String;->isEmpty()Z

    .line 30
    .line 31
    .line 32
    move-result v2

    .line 33
    if-eqz v2, :cond_1

    .line 34
    .line 35
    sget-object v0, Lxed;->a:Lwyx;

    .line 36
    .line 37
    invoke-static {v0}, Lorm;->l(Ljava/lang/Object;)Lorm;

    .line 38
    .line 39
    .line 40
    move-result-object v0

    .line 41
    return-object v0

    .line 42
    :cond_1
    iget-object v2, v0, Ljfg;->c:Lqhw;

    .line 43
    .line 44
    const-string v3, "OnDeviceTextEmbedding.EmojiSearch"

    .line 45
    .line 46
    invoke-static {v3}, Lrxk;->a(Ljava/lang/String;)I

    .line 47
    .line 48
    .line 49
    move-result v3

    .line 50
    sget-object v4, Lgyr;->V:Lgyr;

    .line 51
    .line 52
    invoke-interface {v2, v4}, Lqhw;->e(Lqif;)Lqib;

    .line 53
    .line 54
    .line 55
    move-result-object v2

    .line 56
    iget-object v5, v0, Ljfg;->f:Ljev;

    .line 57
    .line 58
    invoke-static {}, Lphf;->g()Ljava/util/Locale;

    .line 59
    .line 60
    .line 61
    move-result-object v10

    .line 62
    sget-object v4, Lgoj;->m:Lomh;

    .line 63
    .line 64
    invoke-interface {v4}, Lomh;->g()Ljava/lang/Object;

    .line 65
    .line 66
    .line 67
    move-result-object v4

    .line 68
    check-cast v4, Ljava/lang/Long;

    .line 69
    .line 70
    invoke-virtual {v4}, Ljava/lang/Long;->intValue()I

    .line 71
    .line 72
    .line 73
    move-result v11

    .line 74
    sget-object v4, Lgoj;->l:Lomh;

    .line 75
    .line 76
    invoke-interface {v4}, Lomh;->g()Ljava/lang/Object;

    .line 77
    .line 78
    .line 79
    move-result-object v4

    .line 80
    check-cast v4, Ljava/lang/Double;

    .line 81
    .line 82
    invoke-virtual {v4}, Ljava/lang/Double;->floatValue()F

    .line 83
    .line 84
    .line 85
    move-result v12

    .line 86
    const/4 v4, 0x1

    .line 87
    invoke-static {v1, v4, v4}, Lyzm;->a(Ljava/lang/String;ZZ)Ljava/lang/String;

    .line 88
    .line 89
    .line 90
    move-result-object v13

    .line 91
    iget-object v4, v5, Ljev;->b:Landroid/content/Context;

    .line 92
    .line 93
    sget-object v6, Ljqu;->b:Ljqu;

    .line 94
    .line 95
    invoke-static {v4, v10, v13, v6}, Ljwl;->h(Landroid/content/Context;Ljava/util/Locale;Ljava/lang/String;Ljqu;)Z

    .line 96
    .line 97
    .line 98
    move-result v7

    .line 99
    const-class v14, Ljava/lang/Throwable;

    .line 100
    .line 101
    const/4 v8, 0x0

    .line 102
    if-eqz v7, :cond_2

    .line 103
    .line 104
    new-instance v1, Ljey;

    .line 105
    .line 106
    sget-object v4, Ljez;->a:Ljez;

    .line 107
    .line 108
    invoke-direct {v1, v4, v8}, Ljey;-><init>(Ljez;Ljava/lang/Throwable;)V

    .line 109
    .line 110
    .line 111
    invoke-static {v1}, Lorm;->k(Ljava/lang/Throwable;)Lorm;

    .line 112
    .line 113
    .line 114
    move-result-object v1

    .line 115
    goto/16 :goto_0

    .line 116
    .line 117
    :cond_2
    invoke-static {v4, v13}, Ljwl;->f(Landroid/content/Context;Ljava/lang/String;)Z

    .line 118
    .line 119
    .line 120
    move-result v7

    .line 121
    if-eqz v7, :cond_3

    .line 122
    .line 123
    new-instance v1, Ljey;

    .line 124
    .line 125
    sget-object v4, Ljez;->a:Ljez;

    .line 126
    .line 127
    invoke-direct {v1, v4, v8}, Ljey;-><init>(Ljez;Ljava/lang/Throwable;)V

    .line 128
    .line 129
    .line 130
    invoke-static {v1}, Lorm;->k(Ljava/lang/Throwable;)Lorm;

    .line 131
    .line 132
    .line 133
    move-result-object v1

    .line 134
    goto/16 :goto_0

    .line 135
    .line 136
    :cond_3
    invoke-static {v4}, Ljwl;->a(Landroid/content/Context;)Lfoe;

    .line 137
    .line 138
    .line 139
    move-result-object v7

    .line 140
    if-nez v7, :cond_4

    .line 141
    .line 142
    new-instance v1, Ljey;

    .line 143
    .line 144
    sget-object v4, Ljez;->h:Ljez;

    .line 145
    .line 146
    invoke-direct {v1, v4, v8}, Ljey;-><init>(Ljez;Ljava/lang/Throwable;)V

    .line 147
    .line 148
    .line 149
    invoke-static {v1}, Lorm;->k(Ljava/lang/Throwable;)Lorm;

    .line 150
    .line 151
    .line 152
    move-result-object v1

    .line 153
    goto/16 :goto_0

    .line 154
    .line 155
    :cond_4
    invoke-static {v4}, Ljev;->a(Landroid/content/Context;)Ljfv;

    .line 156
    .line 157
    .line 158
    move-result-object v15

    .line 159
    if-nez v15, :cond_5

    .line 160
    .line 161
    new-instance v1, Ljey;

    .line 162
    .line 163
    sget-object v4, Ljez;->g:Ljez;

    .line 164
    .line 165
    invoke-direct {v1, v4, v8}, Ljey;-><init>(Ljez;Ljava/lang/Throwable;)V

    .line 166
    .line 167
    .line 168
    invoke-static {v1}, Lorm;->k(Ljava/lang/Throwable;)Lorm;

    .line 169
    .line 170
    .line 171
    move-result-object v1

    .line 172
    goto/16 :goto_0

    .line 173
    .line 174
    :cond_5
    sget-object v8, Ljqv;->b:Ljqv;

    .line 175
    .line 176
    invoke-static {v4, v10, v1, v6, v8}, Ljwl;->e(Landroid/content/Context;Ljava/util/Locale;Ljava/lang/String;Ljqu;Ljqv;)Ljava/lang/String;

    .line 177
    .line 178
    .line 179
    move-result-object v1

    .line 180
    iget-object v4, v5, Ljev;->c:Lqhw;

    .line 181
    .line 182
    iget-object v6, v5, Ljev;->f:Lqif;

    .line 183
    .line 184
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 185
    .line 186
    .line 187
    move-result-object v8

    .line 188
    invoke-interface {v4, v6}, Lqhw;->e(Lqif;)Lqib;

    .line 189
    .line 190
    .line 191
    move-result-object v6

    .line 192
    new-instance v4, Lfoc;

    .line 193
    .line 194
    invoke-static {v1}, Ljwl;->d(Ljava/lang/String;)Ljava/lang/String;

    .line 195
    .line 196
    .line 197
    move-result-object v1

    .line 198
    invoke-static {v1}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 199
    .line 200
    .line 201
    move-result-object v1

    .line 202
    sget-object v9, Lgoj;->k:Lomh;

    .line 203
    .line 204
    invoke-interface {v9}, Lomh;->g()Ljava/lang/Object;

    .line 205
    .line 206
    .line 207
    move-result-object v9

    .line 208
    check-cast v9, Ljava/lang/Long;

    .line 209
    .line 210
    invoke-virtual {v9}, Ljava/lang/Long;->longValue()J

    .line 211
    .line 212
    .line 213
    move-result-wide v16

    .line 214
    invoke-static/range {v16 .. v17}, Lj$/time/Duration;->ofMillis(J)Lj$/time/Duration;

    .line 215
    .line 216
    .line 217
    move-result-object v9

    .line 218
    invoke-direct {v4, v1, v9}, Lfoc;-><init>(Lwyx;Lj$/time/Duration;)V

    .line 219
    .line 220
    .line 221
    invoke-interface {v7, v4}, Lfoe;->b(Lfoc;)Lycb;

    .line 222
    .line 223
    .line 224
    move-result-object v1

    .line 225
    invoke-static {v1}, Lorm;->i(Lycb;)Lorm;

    .line 226
    .line 227
    .line 228
    move-result-object v1

    .line 229
    new-instance v4, Lfyx;

    .line 230
    .line 231
    const/16 v7, 0x12

    .line 232
    .line 233
    invoke-direct {v4, v7}, Lfyx;-><init>(I)V

    .line 234
    .line 235
    .line 236
    sget-object v7, Lyav;->a:Lyav;

    .line 237
    .line 238
    invoke-virtual {v1, v4, v7}, Lorm;->t(Lyah;Ljava/util/concurrent/Executor;)Lorm;

    .line 239
    .line 240
    .line 241
    move-result-object v1

    .line 242
    new-instance v4, Lfyx;

    .line 243
    .line 244
    const/16 v9, 0x13

    .line 245
    .line 246
    invoke-direct {v4, v9}, Lfyx;-><init>(I)V

    .line 247
    .line 248
    .line 249
    invoke-virtual {v1, v14, v4, v7}, Lorm;->d(Ljava/lang/Class;Lyah;Ljava/util/concurrent/Executor;)Lorm;

    .line 250
    .line 251
    .line 252
    move-result-object v1

    .line 253
    new-instance v4, Lfir;

    .line 254
    .line 255
    move-object v9, v7

    .line 256
    move-object v7, v8

    .line 257
    const/16 v8, 0xd

    .line 258
    .line 259
    move-object/from16 v16, v9

    .line 260
    .line 261
    const/4 v9, 0x0

    .line 262
    move/from16 p1, v11

    .line 263
    .line 264
    move-object/from16 v11, v16

    .line 265
    .line 266
    invoke-direct/range {v4 .. v9}, Lfir;-><init>(Ljev;Lqib;Lj$/time/Instant;I[B)V

    .line 267
    .line 268
    .line 269
    invoke-virtual {v1, v4, v11}, Lorm;->F(Lybn;Ljava/util/concurrent/Executor;)V

    .line 270
    .line 271
    .line 272
    new-instance v4, Lkhf;

    .line 273
    .line 274
    const/4 v9, 0x1

    .line 275
    move/from16 v7, p1

    .line 276
    .line 277
    move v8, v12

    .line 278
    move-object v6, v15

    .line 279
    invoke-direct/range {v4 .. v9}, Lkhf;-><init>(Ljava/lang/Object;Ljava/lang/Object;IFI)V

    .line 280
    .line 281
    .line 282
    iget-object v6, v5, Ljev;->e:Lycf;

    .line 283
    .line 284
    invoke-virtual {v1, v4, v6}, Lorm;->t(Lyah;Ljava/util/concurrent/Executor;)Lorm;

    .line 285
    .line 286
    .line 287
    move-result-object v1

    .line 288
    new-instance v4, Lfnx;

    .line 289
    .line 290
    const/16 v7, 0xf

    .line 291
    .line 292
    invoke-direct {v4, v5, v10, v13, v7}, Lfnx;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 293
    .line 294
    .line 295
    invoke-virtual {v1, v4, v6}, Lorm;->t(Lyah;Ljava/util/concurrent/Executor;)Lorm;

    .line 296
    .line 297
    .line 298
    move-result-object v1

    .line 299
    new-instance v4, Lfyx;

    .line 300
    .line 301
    const/16 v5, 0x11

    .line 302
    .line 303
    invoke-direct {v4, v5}, Lfyx;-><init>(I)V

    .line 304
    .line 305
    .line 306
    invoke-virtual {v1, v14, v4, v6}, Lorm;->d(Ljava/lang/Class;Lyah;Ljava/util/concurrent/Executor;)Lorm;

    .line 307
    .line 308
    .line 309
    move-result-object v1

    .line 310
    :goto_0
    iget-object v4, v0, Ljfg;->e:Lycf;

    .line 311
    .line 312
    sget-object v5, Lgoj;->y:Lomh;

    .line 313
    .line 314
    sget-object v6, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 315
    .line 316
    invoke-virtual {v1, v5, v6, v4}, Lorm;->v(Lomh;Ljava/util/concurrent/TimeUnit;Ljava/util/concurrent/ScheduledExecutorService;)Lorm;

    .line 317
    .line 318
    .line 319
    move-result-object v1

    .line 320
    new-instance v4, Lfja;

    .line 321
    .line 322
    const/4 v5, 0x3

    .line 323
    invoke-direct {v4, v0, v3, v2, v5}, Lfja;-><init>(Ljfg;ILqib;I)V

    .line 324
    .line 325
    .line 326
    sget-object v0, Lyav;->a:Lyav;

    .line 327
    .line 328
    invoke-virtual {v1, v4, v0}, Lorm;->F(Lybn;Ljava/util/concurrent/Executor;)V

    .line 329
    .line 330
    .line 331
    new-instance v2, Lfyx;

    .line 332
    .line 333
    const/16 v3, 0x14

    .line 334
    .line 335
    invoke-direct {v2, v3}, Lfyx;-><init>(I)V

    .line 336
    .line 337
    .line 338
    invoke-virtual {v1, v14, v2, v0}, Lorm;->d(Ljava/lang/Class;Lyah;Ljava/util/concurrent/Executor;)Lorm;

    .line 339
    .line 340
    .line 341
    move-result-object v0

    .line 342
    return-object v0
.end method

.method public final c()Lj$/time/Duration;
    .locals 2

    .line 1
    sget-object p0, Lgoj;->u:Lomh;

    .line 2
    .line 3
    invoke-interface {p0}, Lomh;->g()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    check-cast p0, Ljava/lang/Long;

    .line 8
    .line 9
    invoke-virtual {p0}, Ljava/lang/Long;->longValue()J

    .line 10
    .line 11
    .line 12
    move-result-wide v0

    .line 13
    invoke-static {v0, v1}, Lj$/time/Duration;->ofMillis(J)Lj$/time/Duration;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    return-object p0
.end method

.method public final d(Landroid/content/Context;)V
    .locals 3

    .line 1
    sget-object p1, Lgoj;->o:Lomh;

    .line 2
    .line 3
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p1

    .line 7
    check-cast p1, Ljava/lang/Boolean;

    .line 8
    .line 9
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 10
    .line 11
    .line 12
    move-result p1

    .line 13
    if-eqz p1, :cond_0

    .line 14
    .line 15
    iget-object p0, p0, Ljfg;->d:Landroid/content/Context;

    .line 16
    .line 17
    invoke-static {p0}, Ljwl;->a(Landroid/content/Context;)Lfoe;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    if-eqz p0, :cond_0

    .line 22
    .line 23
    invoke-interface {p0}, Lfoe;->c()Lycb;

    .line 24
    .line 25
    .line 26
    move-result-object p0

    .line 27
    invoke-static {p0}, Lorm;->i(Lycb;)Lorm;

    .line 28
    .line 29
    .line 30
    move-result-object p0

    .line 31
    sget-object p1, Ljava/util/logging/Level;->FINE:Ljava/util/logging/Level;

    .line 32
    .line 33
    const-string v0, "TextEmbeddingServiceModule pre-warmed successfully"

    .line 34
    .line 35
    const/4 v1, 0x0

    .line 36
    new-array v2, v1, [Ljava/lang/Object;

    .line 37
    .line 38
    invoke-virtual {p0, p1, v0, v2}, Lorm;->J(Ljava/util/logging/Level;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 39
    .line 40
    .line 41
    sget-object p1, Ljava/util/logging/Level;->WARNING:Ljava/util/logging/Level;

    .line 42
    .line 43
    const-string v0, "TextEmbeddingServiceModule pre-warming failed"

    .line 44
    .line 45
    new-array v1, v1, [Ljava/lang/Object;

    .line 46
    .line 47
    invoke-virtual {p0, p1, v0, v1}, Lorm;->H(Ljava/util/logging/Level;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 48
    .line 49
    .line 50
    :cond_0
    return-void
.end method

.method public final e()V
    .locals 0

    .line 1
    return-void
.end method

.method public final f()Z
    .locals 0

    .line 1
    iget-object p0, p0, Ljfg;->d:Landroid/content/Context;

    .line 2
    .line 3
    invoke-static {p0}, Ljev;->c(Landroid/content/Context;)Z

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method

.method public final g()Z
    .locals 0

    .line 1
    invoke-static {}, Lkvl;->at()Z

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    return p0
.end method
