.class public final Lnls;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lojl;


# static fields
.field public static final a:Lxhg;


# instance fields
.field public final b:Landroid/content/Context;

.field public final c:Lnlz;

.field public final d:Lqzm;

.field public final e:Landroid/util/SparseArray;

.field public final f:Lnkr;

.field public final g:Lnkv;

.field public final h:Lnku;

.field public final i:Lnoa;

.field public final j:Lnok;

.field public k:Z

.field public final l:Lqpd;

.field public m:Lmsa;

.field public n:Landroid/view/inputmethod/EditorInfo;

.field public o:Z

.field public final p:Lqpd;

.field public q:Lqqs;

.field public r:Ljava/lang/Runnable;

.field public s:Loki;

.field private t:Landroid/content/Context;

.field private final u:Lqhw;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/companionwidget/WidgetViewManager"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lnls;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lqhw;)V
    .locals 13

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Landroid/util/SparseArray;

    .line 5
    .line 6
    invoke-direct {v0}, Landroid/util/SparseArray;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lnls;->e:Landroid/util/SparseArray;

    .line 10
    .line 11
    new-instance v1, Lmvu;

    .line 12
    .line 13
    const/16 v2, 0xc

    .line 14
    .line 15
    invoke-direct {v1, p0, v2}, Lmvu;-><init>(Ljava/lang/Object;I)V

    .line 16
    .line 17
    .line 18
    new-instance v2, Leux;

    .line 19
    .line 20
    const/4 v3, 0x4

    .line 21
    invoke-direct {v2, v3}, Leux;-><init>(I)V

    .line 22
    .line 23
    .line 24
    sget-object v3, Lrjw;->b:Lqpc;

    .line 25
    .line 26
    invoke-virtual {v3}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 27
    .line 28
    .line 29
    move-result-object v3

    .line 30
    sget-object v4, Lqpg;->a:Ljava/util/Map;

    .line 31
    .line 32
    new-instance v4, Lqpf;

    .line 33
    .line 34
    const/4 v5, 0x0

    .line 35
    invoke-direct {v4, v5, v1, v2, v3}, Lqpf;-><init>(ZLjava/lang/Runnable;Ljava/lang/Runnable;Ljava/lang/Class;)V

    .line 36
    .line 37
    .line 38
    iput-object v4, p0, Lnls;->l:Lqpd;

    .line 39
    .line 40
    new-instance v1, Lmvu;

    .line 41
    .line 42
    const/16 v2, 0xd

    .line 43
    .line 44
    invoke-direct {v1, p0, v2}, Lmvu;-><init>(Ljava/lang/Object;I)V

    .line 45
    .line 46
    .line 47
    sget-object v2, Lmvj;->a:Lqpc;

    .line 48
    .line 49
    invoke-virtual {v2}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 50
    .line 51
    .line 52
    move-result-object v2

    .line 53
    new-instance v3, Lqpf;

    .line 54
    .line 55
    const/4 v6, 0x0

    .line 56
    invoke-direct {v3, v5, v1, v6, v2}, Lqpf;-><init>(ZLjava/lang/Runnable;Ljava/lang/Runnable;Ljava/lang/Class;)V

    .line 57
    .line 58
    .line 59
    iput-object v3, p0, Lnls;->p:Lqpd;

    .line 60
    .line 61
    iput-object p1, p0, Lnls;->b:Landroid/content/Context;

    .line 62
    .line 63
    iput-object p2, p0, Lnls;->u:Lqhw;

    .line 64
    .line 65
    new-instance v1, Lnok;

    .line 66
    .line 67
    invoke-direct {v1, p1}, Lnok;-><init>(Landroid/content/Context;)V

    .line 68
    .line 69
    .line 70
    iput-object v1, p0, Lnls;->j:Lnok;

    .line 71
    .line 72
    new-instance v1, Lnkr;

    .line 73
    .line 74
    invoke-direct {v1, p1, p2}, Lnkr;-><init>(Landroid/content/Context;Lqhw;)V

    .line 75
    .line 76
    .line 77
    iput-object v1, p0, Lnls;->f:Lnkr;

    .line 78
    .line 79
    invoke-static {p1}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 80
    .line 81
    .line 82
    move-result-object v2

    .line 83
    iput-object v2, p0, Lnls;->d:Lqzm;

    .line 84
    .line 85
    new-instance v7, Lnoa;

    .line 86
    .line 87
    invoke-direct {v7}, Lnoa;-><init>()V

    .line 88
    .line 89
    .line 90
    iput-object v7, p0, Lnls;->i:Lnoa;

    .line 91
    .line 92
    sget-object v8, Lnqi;->a:Lnqi;

    .line 93
    .line 94
    new-instance v9, Lmvu;

    .line 95
    .line 96
    const/16 v10, 0xe

    .line 97
    .line 98
    invoke-direct {v9, v7, v10}, Lmvu;-><init>(Ljava/lang/Object;I)V

    .line 99
    .line 100
    .line 101
    new-instance v10, Lmvu;

    .line 102
    .line 103
    const/16 v11, 0xf

    .line 104
    .line 105
    invoke-direct {v10, v7, v11}, Lmvu;-><init>(Ljava/lang/Object;I)V

    .line 106
    .line 107
    .line 108
    sget-object v11, Lsmx;->b:Lqpc;

    .line 109
    .line 110
    invoke-virtual {v11}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 111
    .line 112
    .line 113
    move-result-object v11

    .line 114
    new-instance v12, Lqpf;

    .line 115
    .line 116
    invoke-direct {v12, v5, v9, v10, v11}, Lqpf;-><init>(ZLjava/lang/Runnable;Ljava/lang/Runnable;Ljava/lang/Class;)V

    .line 117
    .line 118
    .line 119
    iput-object v12, v7, Lnoa;->d:Lqpd;

    .line 120
    .line 121
    iget-object v9, v7, Lnoa;->d:Lqpd;

    .line 122
    .line 123
    invoke-virtual {v9, v8}, Lqpd;->e(Ljava/util/concurrent/Executor;)V

    .line 124
    .line 125
    .line 126
    new-instance v9, Lmtr;

    .line 127
    .line 128
    const/4 v10, 0x6

    .line 129
    invoke-direct {v9, v7, v10, v6}, Lmtr;-><init>(Lnoa;I[B)V

    .line 130
    .line 131
    .line 132
    iput-object v9, v7, Lnoa;->g:Lmtr;

    .line 133
    .line 134
    iget-object v6, v7, Lnoa;->g:Lmtr;

    .line 135
    .line 136
    const-class v9, Lnny;

    .line 137
    .line 138
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 139
    .line 140
    .line 141
    move-result-object v10

    .line 142
    invoke-virtual {v10, v6, v9, v8}, Lqpm;->a(Lqpl;Ljava/lang/Class;Ljava/util/concurrent/Executor;)Lqph;

    .line 143
    .line 144
    .line 145
    new-instance v6, Lmtr;

    .line 146
    .line 147
    const/4 v9, 0x5

    .line 148
    invoke-direct {v6, v7, v9}, Lmtr;-><init>(Lnoa;I)V

    .line 149
    .line 150
    .line 151
    iput-object v6, v7, Lnoa;->h:Lmtr;

    .line 152
    .line 153
    iget-object v6, v7, Lnoa;->h:Lmtr;

    .line 154
    .line 155
    const-class v7, Lnnx;

    .line 156
    .line 157
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 158
    .line 159
    .line 160
    move-result-object v9

    .line 161
    invoke-virtual {v9, v6, v7, v8}, Lqpm;->a(Lqpl;Ljava/lang/Class;Ljava/util/concurrent/Executor;)Lqph;

    .line 162
    .line 163
    .line 164
    new-instance v6, Lnkv;

    .line 165
    .line 166
    new-instance v7, Lipx;

    .line 167
    .line 168
    const/16 v9, 0x9

    .line 169
    .line 170
    invoke-direct {v7, p0, v9}, Lipx;-><init>(Ljava/lang/Object;I)V

    .line 171
    .line 172
    .line 173
    invoke-direct {v6, v7}, Lnkv;-><init>(Ljava/util/function/Supplier;)V

    .line 174
    .line 175
    .line 176
    iput-object v6, p0, Lnls;->g:Lnkv;

    .line 177
    .line 178
    new-instance v6, Lnlz;

    .line 179
    .line 180
    new-instance v7, Lsqe;

    .line 181
    .line 182
    invoke-direct {v7, p0}, Lsqe;-><init>(Lnls;)V

    .line 183
    .line 184
    .line 185
    invoke-direct {v6, p1, p2, v7}, Lnlz;-><init>(Landroid/content/Context;Lqhw;Lsqe;)V

    .line 186
    .line 187
    .line 188
    iput-object v6, p0, Lnls;->c:Lnlz;

    .line 189
    .line 190
    new-instance p2, Lnlw;

    .line 191
    .line 192
    invoke-direct {p2, v6}, Lnlw;-><init>(Lnlz;)V

    .line 193
    .line 194
    .line 195
    iput-object p2, v6, Lnlz;->f:Lpoe;

    .line 196
    .line 197
    iget-object p2, v6, Lnlz;->f:Lpoe;

    .line 198
    .line 199
    sget-object v7, Lnqi;->b:Lnqi;

    .line 200
    .line 201
    invoke-virtual {p2, v7}, Lpoe;->c(Ljava/util/concurrent/Executor;)V

    .line 202
    .line 203
    .line 204
    new-instance p2, Lnlx;

    .line 205
    .line 206
    invoke-direct {p2, v6}, Lnlx;-><init>(Lnlz;)V

    .line 207
    .line 208
    .line 209
    iput-object p2, v6, Lnlz;->h:Lpmi;

    .line 210
    .line 211
    iget-object p2, v6, Lnlz;->h:Lpmi;

    .line 212
    .line 213
    sget-object v6, Lyav;->a:Lyav;

    .line 214
    .line 215
    invoke-virtual {p2, v6}, Lpmi;->e(Ljava/util/concurrent/Executor;)V

    .line 216
    .line 217
    .line 218
    const p2, 0x7f0b2a6b

    .line 219
    .line 220
    .line 221
    invoke-virtual {v0, p2, v1}, Landroid/util/SparseArray;->put(ILjava/lang/Object;)V

    .line 222
    .line 223
    .line 224
    new-instance p2, Lnmc;

    .line 225
    .line 226
    invoke-direct {p2, p1}, Lnmc;-><init>(Landroid/content/Context;)V

    .line 227
    .line 228
    .line 229
    const v1, 0x7f0b2a81

    .line 230
    .line 231
    .line 232
    invoke-virtual {v0, v1, p2}, Landroid/util/SparseArray;->put(ILjava/lang/Object;)V

    .line 233
    .line 234
    .line 235
    new-instance p2, Lnko;

    .line 236
    .line 237
    sget-object v1, Lmvg;->j:Lmvg;

    .line 238
    .line 239
    const/4 v7, 0x1

    .line 240
    const v9, 0x7f0b2a6d

    .line 241
    .line 242
    .line 243
    invoke-direct {p2, p1, v1, v9, v7}, Lnko;-><init>(Landroid/content/Context;Lmvg;IZ)V

    .line 244
    .line 245
    .line 246
    invoke-virtual {v0, v9, p2}, Landroid/util/SparseArray;->put(ILjava/lang/Object;)V

    .line 247
    .line 248
    .line 249
    new-instance p2, Lnko;

    .line 250
    .line 251
    sget-object v1, Lmvg;->l:Lmvg;

    .line 252
    .line 253
    const v7, 0x7f0b2a71

    .line 254
    .line 255
    .line 256
    invoke-direct {p2, p1, v1, v7, v5}, Lnko;-><init>(Landroid/content/Context;Lmvg;IZ)V

    .line 257
    .line 258
    .line 259
    invoke-virtual {v0, v7, p2}, Landroid/util/SparseArray;->put(ILjava/lang/Object;)V

    .line 260
    .line 261
    .line 262
    new-instance p2, Lnku;

    .line 263
    .line 264
    invoke-direct {p2, p1}, Lnku;-><init>(Landroid/content/Context;)V

    .line 265
    .line 266
    .line 267
    iput-object p2, p0, Lnls;->h:Lnku;

    .line 268
    .line 269
    invoke-virtual {v3, v6}, Lqpd;->e(Ljava/util/concurrent/Executor;)V

    .line 270
    .line 271
    .line 272
    invoke-virtual {v4, v8}, Lqpd;->e(Ljava/util/concurrent/Executor;)V

    .line 273
    .line 274
    .line 275
    sget-object p0, Lmsa;->b:Lmsa;

    .line 276
    .line 277
    invoke-static {}, Loap;->a()Loam;

    .line 278
    .line 279
    .line 280
    move-result-object p2

    .line 281
    invoke-static {}, Lriw;->f()Z

    .line 282
    .line 283
    .line 284
    move-result v0

    .line 285
    invoke-static {p0, p2, v0}, Lpjh;->ag(Lmsa;Loam;Z)Ljava/lang/String;

    .line 286
    .line 287
    .line 288
    move-result-object p2

    .line 289
    invoke-virtual {v2, p2}, Lqzm;->al(Ljava/lang/String;)Z

    .line 290
    .line 291
    .line 292
    move-result p2

    .line 293
    if-nez p2, :cond_0

    .line 294
    .line 295
    const-string p2, "has_checked_pk_orientation"

    .line 296
    .line 297
    invoke-virtual {v2, p2}, Lqzm;->al(Ljava/lang/String;)Z

    .line 298
    .line 299
    .line 300
    move-result v0

    .line 301
    if-nez v0, :cond_0

    .line 302
    .line 303
    sget-object v0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 304
    .line 305
    invoke-virtual {v2, p2, v0}, Lqzm;->U(Ljava/lang/String;Ljava/lang/Object;)V

    .line 306
    .line 307
    .line 308
    invoke-static {p1}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 309
    .line 310
    .line 311
    move-result-object p1

    .line 312
    const-string p2, "widget_candidate_selected_timestamp"

    .line 313
    .line 314
    const-wide/16 v0, 0x0

    .line 315
    .line 316
    invoke-virtual {p1, p2, v0, v1}, Lcgm;->c(Ljava/lang/String;J)J

    .line 317
    .line 318
    .line 319
    move-result-wide p1

    .line 320
    invoke-static {p1, p2}, Lj$/time/Instant;->ofEpochSecond(J)Lj$/time/Instant;

    .line 321
    .line 322
    .line 323
    move-result-object p1

    .line 324
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 325
    .line 326
    .line 327
    move-result-object p2

    .line 328
    invoke-static {p1, p2}, Lj$/time/Duration;->between(Lj$/time/temporal/Temporal;Lj$/time/temporal/Temporal;)Lj$/time/Duration;

    .line 329
    .line 330
    .line 331
    move-result-object p1

    .line 332
    const-wide/16 v0, 0x7

    .line 333
    .line 334
    invoke-static {v0, v1}, Lj$/time/Duration;->ofDays(J)Lj$/time/Duration;

    .line 335
    .line 336
    .line 337
    move-result-object p2

    .line 338
    invoke-virtual {p1, p2}, Lj$/time/Duration;->compareTo(Lj$/time/Duration;)I

    .line 339
    .line 340
    .line 341
    move-result p1

    .line 342
    if-gez p1, :cond_0

    .line 343
    .line 344
    invoke-static {}, Loap;->a()Loam;

    .line 345
    .line 346
    .line 347
    move-result-object p1

    .line 348
    invoke-static {}, Lriw;->f()Z

    .line 349
    .line 350
    .line 351
    move-result p2

    .line 352
    invoke-static {p0, p1, p2}, Lpjh;->ag(Lmsa;Loam;Z)Ljava/lang/String;

    .line 353
    .line 354
    .line 355
    move-result-object p0

    .line 356
    sget-object p1, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 357
    .line 358
    invoke-virtual {v2, p0, p1}, Lqzm;->U(Ljava/lang/String;Ljava/lang/Object;)V

    .line 359
    .line 360
    .line 361
    :cond_0
    return-void
.end method

.method private final p()I
    .locals 5

    .line 1
    iget-object p0, p0, Lnls;->c:Lnlz;

    .line 2
    .line 3
    invoke-virtual {p0}, Lnlz;->l()Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    invoke-virtual {p0}, Lnlz;->b()Landroid/view/View;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    if-eqz p0, :cond_0

    .line 14
    .line 15
    const/4 v0, 0x2

    .line 16
    new-array v0, v0, [I

    .line 17
    .line 18
    invoke-virtual {p0, v0}, Landroid/view/View;->getLocationOnScreen([I)V

    .line 19
    .line 20
    .line 21
    const/4 v1, 0x0

    .line 22
    aget v1, v0, v1

    .line 23
    .line 24
    int-to-float v1, v1

    .line 25
    invoke-virtual {p0}, Landroid/view/View;->getWidth()I

    .line 26
    .line 27
    .line 28
    move-result v2

    .line 29
    int-to-float v2, v2

    .line 30
    const/4 v3, 0x1

    .line 31
    aget v0, v0, v3

    .line 32
    .line 33
    int-to-float v0, v0

    .line 34
    invoke-virtual {p0}, Landroid/view/View;->getHeight()I

    .line 35
    .line 36
    .line 37
    move-result v3

    .line 38
    int-to-float v3, v3

    .line 39
    invoke-virtual {p0}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 40
    .line 41
    .line 42
    move-result-object p0

    .line 43
    const/high16 v4, 0x3f000000    # 0.5f

    .line 44
    .line 45
    mul-float/2addr v2, v4

    .line 46
    add-float/2addr v1, v2

    .line 47
    mul-float/2addr v3, v4

    .line 48
    add-float/2addr v0, v3

    .line 49
    invoke-static {p0, v1, v0}, Lpjh;->Z(Landroid/content/Context;FF)I

    .line 50
    .line 51
    .line 52
    move-result p0

    .line 53
    goto :goto_0

    .line 54
    :cond_0
    const/4 p0, -0x1

    .line 55
    :goto_0
    return p0
.end method

.method private final q()I
    .locals 0

    .line 1
    iget-boolean p0, p0, Lnls;->o:Z

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    const/4 p0, 0x2

    .line 6
    goto :goto_0

    .line 7
    :cond_0
    const/4 p0, 0x1

    .line 8
    :goto_0
    return p0
.end method

.method private final r(Lmsa;Lmsa;)V
    .locals 4

    .line 1
    invoke-virtual {p0}, Lnls;->a()V

    .line 2
    .line 3
    .line 4
    invoke-virtual {p0}, Lnls;->l()V

    .line 5
    .line 6
    .line 7
    sget-object v0, Lmsa;->c:Lmsa;

    .line 8
    .line 9
    if-ne p2, v0, :cond_0

    .line 10
    .line 11
    iget-object v1, p0, Lnls;->c:Lnlz;

    .line 12
    .line 13
    invoke-virtual {v1}, Lnlz;->l()Z

    .line 14
    .line 15
    .line 16
    move-result v1

    .line 17
    if-nez v1, :cond_1

    .line 18
    .line 19
    :cond_0
    invoke-virtual {p0}, Lnls;->d()V

    .line 20
    .line 21
    .line 22
    :cond_1
    iget-object v1, p0, Lnls;->c:Lnlz;

    .line 23
    .line 24
    iget-boolean v2, p0, Lnls;->o:Z

    .line 25
    .line 26
    invoke-virtual {v1, p1, p2, v2}, Lnlz;->j(Lmsa;Lmsa;Z)V

    .line 27
    .line 28
    .line 29
    iget-object p1, p0, Lnls;->h:Lnku;

    .line 30
    .line 31
    iget-object v1, p1, Lnku;->e:Lmsa;

    .line 32
    .line 33
    if-eq v1, p2, :cond_3

    .line 34
    .line 35
    iput-object p2, p1, Lnku;->e:Lmsa;

    .line 36
    .line 37
    iget-object v1, p1, Lnku;->b:Lnmg;

    .line 38
    .line 39
    iput-object p2, v1, Lnmg;->d:Lmsa;

    .line 40
    .line 41
    invoke-virtual {v1}, Lnmg;->b()V

    .line 42
    .line 43
    .line 44
    iget-object v1, p1, Lnku;->c:Lnmd;

    .line 45
    .line 46
    iput-object p2, v1, Lnmd;->b:Lmsa;

    .line 47
    .line 48
    invoke-virtual {v1}, Lnmd;->a()V

    .line 49
    .line 50
    .line 51
    iget-object v1, p1, Lnku;->d:Lnkg;

    .line 52
    .line 53
    iput-object p2, v1, Lnkg;->d:Lmsa;

    .line 54
    .line 55
    iget-object v2, v1, Lnkg;->b:Landroid/content/Context;

    .line 56
    .line 57
    if-eqz v2, :cond_2

    .line 58
    .line 59
    iget-object v3, v1, Lnkg;->d:Lmsa;

    .line 60
    .line 61
    invoke-virtual {v1, v2, v3}, Lnkg;->b(Landroid/content/Context;Lmsa;)Z

    .line 62
    .line 63
    .line 64
    invoke-virtual {v1}, Lnkg;->a()V

    .line 65
    .line 66
    .line 67
    :cond_2
    iget-object p1, p1, Lnku;->a:Lnmh;

    .line 68
    .line 69
    iget-object v1, p1, Lnmh;->e:Lmsa;

    .line 70
    .line 71
    if-eq p2, v1, :cond_3

    .line 72
    .line 73
    iput-object p2, p1, Lnmh;->e:Lmsa;

    .line 74
    .line 75
    invoke-virtual {p1}, Lnmh;->a()V

    .line 76
    .line 77
    .line 78
    :cond_3
    iget-boolean p1, p0, Lnls;->o:Z

    .line 79
    .line 80
    invoke-virtual {p0, p2, p1}, Lnls;->i(Lmsa;Z)V

    .line 81
    .line 82
    .line 83
    iget-object p1, p0, Lnls;->u:Lqhw;

    .line 84
    .line 85
    sget-object p2, Lnns;->a:Lnns;

    .line 86
    .line 87
    invoke-direct {p0}, Lnls;->q()I

    .line 88
    .line 89
    .line 90
    move-result v1

    .line 91
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 92
    .line 93
    .line 94
    move-result-object v1

    .line 95
    const/4 v2, 0x1

    .line 96
    new-array v2, v2, [Ljava/lang/Object;

    .line 97
    .line 98
    const/4 v3, 0x0

    .line 99
    aput-object v1, v2, v3

    .line 100
    .line 101
    invoke-interface {p1, p2, v2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 102
    .line 103
    .line 104
    iget-object p1, p0, Lnls;->m:Lmsa;

    .line 105
    .line 106
    if-ne p1, v0, :cond_4

    .line 107
    .line 108
    iget-object p0, p0, Lnls;->d:Lqzm;

    .line 109
    .line 110
    const p1, 0x7f140a40

    .line 111
    .line 112
    .line 113
    invoke-virtual {p0, p1, v3}, Lcgm;->q(IZ)V

    .line 114
    .line 115
    .line 116
    :cond_4
    return-void
.end method

.method private final s(Lmsa;)V
    .locals 8

    .line 1
    iget-object v0, p0, Lnls;->m:Lmsa;

    .line 2
    .line 3
    if-eq v0, p1, :cond_0

    .line 4
    .line 5
    iput-object p1, p0, Lnls;->m:Lmsa;

    .line 6
    .line 7
    :cond_0
    invoke-static {}, Lmtq;->D()Z

    .line 8
    .line 9
    .line 10
    move-result v1

    .line 11
    const/4 v2, 0x0

    .line 12
    if-nez v1, :cond_1

    .line 13
    .line 14
    invoke-direct {p0, v2}, Lnls;->t(Z)V

    .line 15
    .line 16
    .line 17
    return-void

    .line 18
    :cond_1
    sget-object v1, Lmsa;->c:Lmsa;

    .line 19
    .line 20
    const-string v3, ""

    .line 21
    .line 22
    const/4 v4, 0x1

    .line 23
    if-ne p1, v1, :cond_2

    .line 24
    .line 25
    iget-object v5, p0, Lnls;->d:Lqzm;

    .line 26
    .line 27
    invoke-static {v5}, Lqqs;->c(Lqzm;)Z

    .line 28
    .line 29
    .line 30
    move-result v6

    .line 31
    if-eqz v6, :cond_3

    .line 32
    .line 33
    invoke-direct {p0, v2}, Lnls;->t(Z)V

    .line 34
    .line 35
    .line 36
    iget-object p1, p0, Lnls;->t:Landroid/content/Context;

    .line 37
    .line 38
    invoke-static {p1, v1, v3}, Lpjh;->ah(Landroid/content/Context;Lmsa;Ljava/lang/String;)Ljava/lang/String;

    .line 39
    .line 40
    .line 41
    move-result-object v0

    .line 42
    invoke-virtual {v5, v0}, Lqzm;->w(Ljava/lang/String;)V

    .line 43
    .line 44
    .line 45
    invoke-static {p1, v1, v3}, Lpjh;->ai(Landroid/content/Context;Lmsa;Ljava/lang/String;)Ljava/lang/String;

    .line 46
    .line 47
    .line 48
    move-result-object p1

    .line 49
    invoke-virtual {v5, p1}, Lqzm;->w(Ljava/lang/String;)V

    .line 50
    .line 51
    .line 52
    iget-object p0, p0, Lnls;->b:Landroid/content/Context;

    .line 53
    .line 54
    invoke-static {p0, v1, v4}, Lpjh;->ak(Landroid/content/Context;Lmsa;Z)V

    .line 55
    .line 56
    .line 57
    goto :goto_1

    .line 58
    :cond_2
    sget-object v1, Lmsa;->e:Lmsa;

    .line 59
    .line 60
    if-ne p1, v1, :cond_a

    .line 61
    .line 62
    :cond_3
    sget-object v1, Lmsa;->b:Lmsa;

    .line 63
    .line 64
    if-eq v0, v1, :cond_4

    .line 65
    .line 66
    sget-object v1, Lmsa;->a:Lmsa;

    .line 67
    .line 68
    if-eq v0, v1, :cond_4

    .line 69
    .line 70
    sget-object v1, Lmsa;->f:Lmsa;

    .line 71
    .line 72
    if-ne v0, v1, :cond_a

    .line 73
    .line 74
    :cond_4
    iget-object v1, p0, Lnls;->d:Lqzm;

    .line 75
    .line 76
    invoke-direct {p0, v1, v0}, Lnls;->u(Lqzm;Lmsa;)Z

    .line 77
    .line 78
    .line 79
    move-result v1

    .line 80
    iget-object v5, p0, Lnls;->c:Lnlz;

    .line 81
    .line 82
    invoke-virtual {v5}, Lnlz;->k()Z

    .line 83
    .line 84
    .line 85
    move-result v6

    .line 86
    if-nez v6, :cond_9

    .line 87
    .line 88
    if-ne v4, v1, :cond_5

    .line 89
    .line 90
    const-string v3, "vertical_"

    .line 91
    .line 92
    :cond_5
    iget-object v6, v5, Lnlz;->g:Lnkf;

    .line 93
    .line 94
    if-nez v6, :cond_6

    .line 95
    .line 96
    const/4 v5, 0x0

    .line 97
    goto :goto_0

    .line 98
    :cond_6
    new-instance v7, Landroid/graphics/PointF;

    .line 99
    .line 100
    invoke-virtual {v6}, Lnkf;->a()F

    .line 101
    .line 102
    .line 103
    move-result v6

    .line 104
    iget-object v5, v5, Lnlz;->g:Lnkf;

    .line 105
    .line 106
    invoke-virtual {v5}, Lnkf;->b()F

    .line 107
    .line 108
    .line 109
    move-result v5

    .line 110
    invoke-direct {v7, v6, v5}, Landroid/graphics/PointF;-><init>(FF)V

    .line 111
    .line 112
    .line 113
    move-object v5, v7

    .line 114
    :goto_0
    if-eqz v5, :cond_7

    .line 115
    .line 116
    iget-object v6, p0, Lnls;->b:Landroid/content/Context;

    .line 117
    .line 118
    iget v7, v5, Landroid/graphics/PointF;->x:F

    .line 119
    .line 120
    iget v5, v5, Landroid/graphics/PointF;->y:F

    .line 121
    .line 122
    invoke-static {v6, p1, v3, v7, v5}, Lpjh;->al(Landroid/content/Context;Lmsa;Ljava/lang/String;FF)V

    .line 123
    .line 124
    .line 125
    :cond_7
    if-nez v1, :cond_9

    .line 126
    .line 127
    iget-object v3, p0, Lnls;->b:Landroid/content/Context;

    .line 128
    .line 129
    if-eqz v0, :cond_8

    .line 130
    .line 131
    invoke-static {v3}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 132
    .line 133
    .line 134
    move-result-object v5

    .line 135
    invoke-static {v0}, Lpjh;->aj(Lmsa;)Ljava/lang/String;

    .line 136
    .line 137
    .line 138
    move-result-object v0

    .line 139
    invoke-virtual {v5, v0, v2, v2}, Lqzm;->am(Ljava/lang/String;ZZ)Z

    .line 140
    .line 141
    .line 142
    move-result v0

    .line 143
    if-eqz v0, :cond_8

    .line 144
    .line 145
    move v2, v4

    .line 146
    :cond_8
    invoke-static {v3, p1, v2}, Lpjh;->ak(Landroid/content/Context;Lmsa;Z)V

    .line 147
    .line 148
    .line 149
    :cond_9
    invoke-direct {p0, v1}, Lnls;->t(Z)V

    .line 150
    .line 151
    .line 152
    goto :goto_1

    .line 153
    :cond_a
    if-eqz p1, :cond_b

    .line 154
    .line 155
    iget-object v0, p0, Lnls;->d:Lqzm;

    .line 156
    .line 157
    invoke-direct {p0, v0, p1}, Lnls;->u(Lqzm;Lmsa;)Z

    .line 158
    .line 159
    .line 160
    move-result v0

    .line 161
    if-eqz v0, :cond_b

    .line 162
    .line 163
    move v2, v4

    .line 164
    :cond_b
    iput-boolean v2, p0, Lnls;->o:Z

    .line 165
    .line 166
    if-eqz p1, :cond_c

    .line 167
    .line 168
    iget-object p1, p0, Lnls;->h:Lnku;

    .line 169
    .line 170
    iget-object p0, p0, Lnls;->u:Lqhw;

    .line 171
    .line 172
    invoke-virtual {p1, p0, v2}, Lnku;->a(Lqhw;Z)V

    .line 173
    .line 174
    .line 175
    :cond_c
    :goto_1
    return-void
.end method

.method private final t(Z)V
    .locals 2

    .line 1
    iput-boolean p1, p0, Lnls;->o:Z

    .line 2
    .line 3
    iget-object v0, p0, Lnls;->h:Lnku;

    .line 4
    .line 5
    iget-object v1, p0, Lnls;->u:Lqhw;

    .line 6
    .line 7
    invoke-virtual {v0, v1, p1}, Lnku;->a(Lqhw;Z)V

    .line 8
    .line 9
    .line 10
    invoke-virtual {p0, p1}, Lnls;->g(Z)V

    .line 11
    .line 12
    .line 13
    return-void
.end method

.method private final u(Lqzm;Lmsa;)Z
    .locals 1

    .line 1
    iget-object v0, p0, Lnls;->c:Lnlz;

    .line 2
    .line 3
    iget-object v0, v0, Lnlz;->e:Lnkl;

    .line 4
    .line 5
    iget-object p0, p0, Lnls;->b:Landroid/content/Context;

    .line 6
    .line 7
    invoke-static {p0, p1, p2}, Lpjh;->as(Landroid/content/Context;Lqzm;Lmsa;)Z

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    invoke-virtual {v0, p2}, Lnkl;->a(Lmsa;)Z

    .line 12
    .line 13
    .line 14
    move-result p1

    .line 15
    if-eqz p1, :cond_0

    .line 16
    .line 17
    iget-object p1, v0, Lnkl;->c:Lnkj;

    .line 18
    .line 19
    iget-boolean p2, p1, Lnkj;->h:Z

    .line 20
    .line 21
    if-nez p2, :cond_0

    .line 22
    .line 23
    iget-object p1, p1, Lnkj;->c:Ljava/lang/Boolean;

    .line 24
    .line 25
    if-eqz p1, :cond_0

    .line 26
    .line 27
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 28
    .line 29
    .line 30
    move-result p0

    .line 31
    :cond_0
    return p0
.end method


# virtual methods
.method public final a()V
    .locals 2

    .line 1
    iget-object v0, p0, Lnls;->r:Ljava/lang/Runnable;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-static {}, Lvmf;->a()Landroid/os/Handler;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    invoke-virtual {v1, v0}, Landroid/os/Handler;->removeCallbacks(Ljava/lang/Runnable;)V

    .line 10
    .line 11
    .line 12
    const/4 v0, 0x0

    .line 13
    iput-object v0, p0, Lnls;->r:Ljava/lang/Runnable;

    .line 14
    .line 15
    :cond_0
    return-void
.end method

.method public final b(Z)V
    .locals 5

    .line 1
    iget-boolean v0, p0, Lnls;->o:Z

    .line 2
    .line 3
    if-eq p1, v0, :cond_1

    .line 4
    .line 5
    invoke-direct {p0}, Lnls;->p()I

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    invoke-direct {p0, p1}, Lnls;->t(Z)V

    .line 10
    .line 11
    .line 12
    iget-object v1, p0, Lnls;->c:Lnlz;

    .line 13
    .line 14
    iget-object v2, v1, Lnlz;->p:Lmsa;

    .line 15
    .line 16
    if-eqz v2, :cond_0

    .line 17
    .line 18
    invoke-virtual {v1}, Lnlz;->l()Z

    .line 19
    .line 20
    .line 21
    move-result v3

    .line 22
    if-eqz v3, :cond_0

    .line 23
    .line 24
    invoke-virtual {v1, v2, v2, p1}, Lnlz;->j(Lmsa;Lmsa;Z)V

    .line 25
    .line 26
    .line 27
    iget-object v1, v1, Lnlz;->e:Lnkl;

    .line 28
    .line 29
    invoke-virtual {v1, v2}, Lnkl;->a(Lmsa;)Z

    .line 30
    .line 31
    .line 32
    move-result v2

    .line 33
    if-eqz v2, :cond_0

    .line 34
    .line 35
    iget-object v1, v1, Lnkl;->c:Lnkj;

    .line 36
    .line 37
    invoke-virtual {v1, p1}, Lnkj;->a(Z)V

    .line 38
    .line 39
    .line 40
    const/4 v2, 0x0

    .line 41
    invoke-virtual {v1, p1, v2}, Lnkj;->b(ZLandroid/graphics/Point;)V

    .line 42
    .line 43
    .line 44
    :cond_0
    iget-object v1, p0, Lnls;->m:Lmsa;

    .line 45
    .line 46
    invoke-virtual {p0, v1, p1}, Lnls;->i(Lmsa;Z)V

    .line 47
    .line 48
    .line 49
    invoke-virtual {p0}, Lnls;->l()V

    .line 50
    .line 51
    .line 52
    iget-object p1, p0, Lnls;->u:Lqhw;

    .line 53
    .line 54
    sget-object v1, Lnns;->c:Lnns;

    .line 55
    .line 56
    iget-object v2, p0, Lnls;->m:Lmsa;

    .line 57
    .line 58
    invoke-direct {p0}, Lnls;->q()I

    .line 59
    .line 60
    .line 61
    move-result p0

    .line 62
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 63
    .line 64
    .line 65
    move-result-object p0

    .line 66
    const/4 v3, 0x3

    .line 67
    new-array v3, v3, [Ljava/lang/Object;

    .line 68
    .line 69
    const/4 v4, 0x1

    .line 70
    aput-object p0, v3, v4

    .line 71
    .line 72
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 73
    .line 74
    .line 75
    move-result-object p0

    .line 76
    const/4 v0, 0x0

    .line 77
    aput-object v2, v3, v0

    .line 78
    .line 79
    const/4 v0, 0x2

    .line 80
    aput-object p0, v3, v0

    .line 81
    .line 82
    invoke-interface {p1, v1, v3}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 83
    .line 84
    .line 85
    :cond_1
    return-void
.end method

.method public final c()V
    .locals 3

    .line 1
    new-instance v0, Loej;

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    invoke-direct {v0, v1}, Loej;-><init>(I)V

    .line 5
    .line 6
    .line 7
    iget-object v1, p0, Lnls;->i:Lnoa;

    .line 8
    .line 9
    invoke-virtual {v1, v0}, Lnoa;->b(Lwrm;)V

    .line 10
    .line 11
    .line 12
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 13
    .line 14
    .line 15
    move-result-object v0

    .line 16
    iput-object v0, v1, Lnoa;->f:Lj$/time/Instant;

    .line 17
    .line 18
    iget-object v0, v1, Lnoa;->c:Lazo;

    .line 19
    .line 20
    invoke-virtual {v0}, Lazo;->keySet()Ljava/util/Set;

    .line 21
    .line 22
    .line 23
    move-result-object v0

    .line 24
    invoke-interface {v0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 25
    .line 26
    .line 27
    move-result-object v0

    .line 28
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 29
    .line 30
    .line 31
    move-result v2

    .line 32
    if-eqz v2, :cond_0

    .line 33
    .line 34
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 35
    .line 36
    .line 37
    move-result-object v2

    .line 38
    check-cast v2, Lnod;

    .line 39
    .line 40
    invoke-virtual {v1, v2}, Lnoa;->h(Lnod;)Z

    .line 41
    .line 42
    .line 43
    goto :goto_0

    .line 44
    :cond_0
    iget-boolean v0, v1, Lnoa;->e:Z

    .line 45
    .line 46
    if-eqz v0, :cond_1

    .line 47
    .line 48
    invoke-virtual {v1}, Lnoa;->d()V

    .line 49
    .line 50
    .line 51
    :cond_1
    iget-object p0, p0, Lnls;->f:Lnkr;

    .line 52
    .line 53
    iget-object p0, p0, Lnkr;->c:Lnli;

    .line 54
    .line 55
    invoke-virtual {p0}, Lnli;->c()V

    .line 56
    .line 57
    .line 58
    return-void
.end method

.method public final d()V
    .locals 2

    .line 1
    iget-object v0, p0, Lnls;->q:Lqqs;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    const/4 v1, 0x0

    .line 6
    invoke-virtual {v0, v1}, Lqqs;->a(Z)V

    .line 7
    .line 8
    .line 9
    const/4 v0, 0x0

    .line 10
    iput-object v0, p0, Lnls;->q:Lqqs;

    .line 11
    .line 12
    :cond_0
    return-void
.end method

.method public final e(Lmsa;ZLjava/lang/Runnable;)V
    .locals 18

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    move-object/from16 v2, p3

    .line 6
    .line 7
    invoke-virtual {v0}, Lnls;->a()V

    .line 8
    .line 9
    .line 10
    iget-object v3, v0, Lnls;->c:Lnlz;

    .line 11
    .line 12
    invoke-virtual {v3}, Lnlz;->d()V

    .line 13
    .line 14
    .line 15
    invoke-virtual {v3}, Lnlz;->l()Z

    .line 16
    .line 17
    .line 18
    move-result v4

    .line 19
    if-nez v4, :cond_0

    .line 20
    .line 21
    if-eqz v2, :cond_d

    .line 22
    .line 23
    invoke-interface {v2}, Ljava/lang/Runnable;->run()V

    .line 24
    .line 25
    .line 26
    return-void

    .line 27
    :cond_0
    invoke-direct {v0}, Lnls;->p()I

    .line 28
    .line 29
    .line 30
    move-result v4

    .line 31
    iget-object v5, v0, Lnls;->m:Lmsa;

    .line 32
    .line 33
    iget-object v6, v3, Lnlz;->i:Landroid/animation/Animator;

    .line 34
    .line 35
    if-eqz v6, :cond_1

    .line 36
    .line 37
    invoke-virtual {v6}, Landroid/animation/Animator;->isRunning()Z

    .line 38
    .line 39
    .line 40
    move-result v6

    .line 41
    if-eqz v6, :cond_1

    .line 42
    .line 43
    iget-object v6, v3, Lnlz;->i:Landroid/animation/Animator;

    .line 44
    .line 45
    invoke-virtual {v6}, Landroid/animation/Animator;->cancel()V

    .line 46
    .line 47
    .line 48
    :cond_1
    const/4 v6, 0x0

    .line 49
    iput-object v6, v3, Lnlz;->i:Landroid/animation/Animator;

    .line 50
    .line 51
    iget-object v7, v3, Lnlz;->j:Landroid/animation/Animator;

    .line 52
    .line 53
    if-eqz v7, :cond_2

    .line 54
    .line 55
    invoke-virtual {v7}, Landroid/animation/Animator;->isRunning()Z

    .line 56
    .line 57
    .line 58
    move-result v7

    .line 59
    if-eqz v7, :cond_2

    .line 60
    .line 61
    iget-object v7, v3, Lnlz;->j:Landroid/animation/Animator;

    .line 62
    .line 63
    invoke-virtual {v7}, Landroid/animation/Animator;->cancel()V

    .line 64
    .line 65
    .line 66
    :cond_2
    iput-object v6, v3, Lnlz;->j:Landroid/animation/Animator;

    .line 67
    .line 68
    iput-object v1, v3, Lnlz;->p:Lmsa;

    .line 69
    .line 70
    invoke-virtual {v3}, Lnlz;->f()V

    .line 71
    .line 72
    .line 73
    iget-object v7, v3, Lnlz;->r:Lsqe;

    .line 74
    .line 75
    const/4 v8, 0x0

    .line 76
    invoke-virtual {v7, v8}, Lsqe;->q(Z)V

    .line 77
    .line 78
    .line 79
    new-instance v13, Lnle;

    .line 80
    .line 81
    const/4 v9, 0x2

    .line 82
    invoke-direct {v13, v3, v2, v9, v6}, Lnle;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 83
    .line 84
    .line 85
    if-eqz p2, :cond_9

    .line 86
    .line 87
    invoke-virtual {v3}, Lnlz;->l()Z

    .line 88
    .line 89
    .line 90
    move-result v10

    .line 91
    if-eqz v10, :cond_3

    .line 92
    .line 93
    iget-object v10, v3, Lnlz;->g:Lnkf;

    .line 94
    .line 95
    if-eqz v10, :cond_9

    .line 96
    .line 97
    iget-object v12, v10, Lnkf;->b:Lcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetSoftKeyboardView;

    .line 98
    .line 99
    invoke-virtual {v12}, Lcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetSoftKeyboardView;->isShown()Z

    .line 100
    .line 101
    .line 102
    move-result v11

    .line 103
    if-eqz v11, :cond_3

    .line 104
    .line 105
    if-nez v1, :cond_8

    .line 106
    .line 107
    invoke-static {v7}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 108
    .line 109
    .line 110
    new-instance v15, Ljng;

    .line 111
    .line 112
    const/16 v1, 0xe

    .line 113
    .line 114
    invoke-direct {v15, v7, v1}, Ljng;-><init>(Ljava/lang/Object;I)V

    .line 115
    .line 116
    .line 117
    iget-boolean v1, v10, Lnkf;->c:Z

    .line 118
    .line 119
    invoke-virtual {v10}, Lnkf;->c()I

    .line 120
    .line 121
    .line 122
    move-result v7

    .line 123
    invoke-static {v15}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Supplier;)Ljava/lang/Object;

    .line 124
    .line 125
    .line 126
    move-result-object v10

    .line 127
    check-cast v10, Landroid/view/View;

    .line 128
    .line 129
    invoke-static {}, Lskm;->h()Z

    .line 130
    .line 131
    .line 132
    move-result v11

    .line 133
    if-eqz v11, :cond_9

    .line 134
    .line 135
    if-nez v10, :cond_4

    .line 136
    .line 137
    :cond_3
    move/from16 v17, v8

    .line 138
    .line 139
    move v1, v9

    .line 140
    const/16 p3, 0x1

    .line 141
    .line 142
    goto/16 :goto_2

    .line 143
    .line 144
    :cond_4
    invoke-virtual {v12}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 145
    .line 146
    .line 147
    move-result-object v11

    .line 148
    invoke-static {v11}, Lpvp;->a(Landroid/content/Context;)I

    .line 149
    .line 150
    .line 151
    move-result v11

    .line 152
    invoke-virtual {v10}, Landroid/view/View;->isShown()Z

    .line 153
    .line 154
    .line 155
    move-result v14

    .line 156
    if-eqz v14, :cond_5

    .line 157
    .line 158
    sget-object v11, Lnne;->a:Lxhg;

    .line 159
    .line 160
    invoke-virtual {v11}, Lxgw;->b()Lxhu;

    .line 161
    .line 162
    .line 163
    move-result-object v11

    .line 164
    check-cast v11, Lxhd;

    .line 165
    .line 166
    const/16 v14, 0x3d0

    .line 167
    .line 168
    const/16 p3, 0x1

    .line 169
    .line 170
    const-string v2, "WidgetAnimationUtils.java"

    .line 171
    .line 172
    const-string v6, "com/google/android/libraries/inputmethod/companionwidget/animation/WidgetAnimationUtils"

    .line 173
    .line 174
    move/from16 v17, v8

    .line 175
    .line 176
    const-string v8, "getAnimatedKeyboardAreaForExpand"

    .line 177
    .line 178
    invoke-interface {v11, v6, v8, v14, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 179
    .line 180
    .line 181
    move-result-object v2

    .line 182
    check-cast v2, Lxhd;

    .line 183
    .line 184
    const-string v6, "The keyboard area is already shown"

    .line 185
    .line 186
    invoke-interface {v2, v6}, Lxhd;->t(Ljava/lang/String;)V

    .line 187
    .line 188
    .line 189
    const/4 v11, 0x0

    .line 190
    goto :goto_0

    .line 191
    :cond_5
    move/from16 v17, v8

    .line 192
    .line 193
    const/16 p3, 0x1

    .line 194
    .line 195
    invoke-static {v11}, Lpvr;->u(I)Z

    .line 196
    .line 197
    .line 198
    move-result v2

    .line 199
    if-eqz v2, :cond_6

    .line 200
    .line 201
    move-object v11, v10

    .line 202
    goto :goto_0

    .line 203
    :cond_6
    invoke-virtual {v10}, Landroid/view/View;->getParent()Landroid/view/ViewParent;

    .line 204
    .line 205
    .line 206
    move-result-object v2

    .line 207
    check-cast v2, Landroid/view/View;

    .line 208
    .line 209
    move-object v11, v2

    .line 210
    :goto_0
    if-nez v11, :cond_7

    .line 211
    .line 212
    move v1, v9

    .line 213
    goto/16 :goto_1

    .line 214
    .line 215
    :cond_7
    invoke-static {v12, v1, v7}, Lnne;->a(Landroid/view/View;ZI)Landroid/animation/Animator;

    .line 216
    .line 217
    .line 218
    move-result-object v1

    .line 219
    invoke-virtual {v11}, Landroid/view/View;->getHeight()I

    .line 220
    .line 221
    .line 222
    move-result v2

    .line 223
    int-to-float v2, v2

    .line 224
    new-array v6, v9, [F

    .line 225
    .line 226
    aput v2, v6, v17

    .line 227
    .line 228
    const/4 v2, 0x0

    .line 229
    aput v2, v6, p3

    .line 230
    .line 231
    invoke-static {v6}, Landroid/animation/ValueAnimator;->ofFloat([F)Landroid/animation/ValueAnimator;

    .line 232
    .line 233
    .line 234
    move-result-object v2

    .line 235
    invoke-virtual {v11}, Landroid/view/View;->getResources()Landroid/content/res/Resources;

    .line 236
    .line 237
    .line 238
    move-result-object v6

    .line 239
    const v7, 0x7f0c006b

    .line 240
    .line 241
    .line 242
    invoke-virtual {v6, v7}, Landroid/content/res/Resources;->getInteger(I)I

    .line 243
    .line 244
    .line 245
    move-result v6

    .line 246
    int-to-long v6, v6

    .line 247
    invoke-virtual {v2, v6, v7}, Landroid/animation/ValueAnimator;->setDuration(J)Landroid/animation/ValueAnimator;

    .line 248
    .line 249
    .line 250
    invoke-virtual {v11}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 251
    .line 252
    .line 253
    move-result-object v6

    .line 254
    new-instance v7, Lcco;

    .line 255
    .line 256
    invoke-direct {v7}, Ljava/lang/Object;-><init>()V

    .line 257
    .line 258
    .line 259
    const v8, 0x7f04083f

    .line 260
    .line 261
    .line 262
    invoke-static {v6, v8, v7}, Lvzc;->c(Landroid/content/Context;ILandroid/animation/TimeInterpolator;)Landroid/animation/TimeInterpolator;

    .line 263
    .line 264
    .line 265
    move-result-object v6

    .line 266
    invoke-virtual {v2, v6}, Landroid/animation/ValueAnimator;->setInterpolator(Landroid/animation/TimeInterpolator;)V

    .line 267
    .line 268
    .line 269
    new-instance v14, Lfbq;

    .line 270
    .line 271
    const/16 v6, 0x13

    .line 272
    .line 273
    invoke-direct {v14, v2, v6}, Lfbq;-><init>(Ljava/lang/Object;I)V

    .line 274
    .line 275
    .line 276
    new-instance v6, Landroid/animation/AnimatorSet;

    .line 277
    .line 278
    invoke-direct {v6}, Landroid/animation/AnimatorSet;-><init>()V

    .line 279
    .line 280
    .line 281
    new-array v7, v9, [Landroid/animation/Animator;

    .line 282
    .line 283
    aput-object v1, v7, v17

    .line 284
    .line 285
    aput-object v2, v7, p3

    .line 286
    .line 287
    invoke-virtual {v6, v7}, Landroid/animation/AnimatorSet;->playSequentially([Landroid/animation/Animator;)V

    .line 288
    .line 289
    .line 290
    move v1, v9

    .line 291
    new-instance v9, Lnmv;

    .line 292
    .line 293
    move-object/from16 v16, v2

    .line 294
    .line 295
    invoke-direct/range {v9 .. v16}, Lnmv;-><init>(Landroid/view/View;Landroid/view/View;Landroid/view/View;Ljava/lang/Runnable;Landroid/view/View$OnLayoutChangeListener;Ljava/util/function/Supplier;Landroid/animation/ValueAnimator;)V

    .line 296
    .line 297
    .line 298
    invoke-virtual {v6, v9}, Landroid/animation/AnimatorSet;->addListener(Landroid/animation/Animator$AnimatorListener;)V

    .line 299
    .line 300
    .line 301
    new-instance v7, Lhth;

    .line 302
    .line 303
    const/16 v8, 0x14

    .line 304
    .line 305
    invoke-direct {v7, v9, v8}, Lhth;-><init>(Ljava/lang/Object;I)V

    .line 306
    .line 307
    .line 308
    invoke-virtual {v2, v7}, Landroid/animation/ValueAnimator;->addUpdateListener(Landroid/animation/ValueAnimator$AnimatorUpdateListener;)V

    .line 309
    .line 310
    .line 311
    new-instance v7, Lnmz;

    .line 312
    .line 313
    invoke-direct {v7, v9}, Lnmz;-><init>(Lnmv;)V

    .line 314
    .line 315
    .line 316
    invoke-virtual {v2, v7}, Landroid/animation/ValueAnimator;->addListener(Landroid/animation/Animator$AnimatorListener;)V

    .line 317
    .line 318
    .line 319
    goto :goto_2

    .line 320
    :cond_8
    move/from16 v17, v8

    .line 321
    .line 322
    move v1, v9

    .line 323
    const/16 p3, 0x1

    .line 324
    .line 325
    iget-boolean v2, v10, Lnkf;->c:Z

    .line 326
    .line 327
    invoke-virtual {v10}, Lnkf;->c()I

    .line 328
    .line 329
    .line 330
    move-result v6

    .line 331
    invoke-static {}, Lskm;->h()Z

    .line 332
    .line 333
    .line 334
    move-result v7

    .line 335
    if-eqz v7, :cond_a

    .line 336
    .line 337
    invoke-static {v12, v2, v6}, Lnne;->a(Landroid/view/View;ZI)Landroid/animation/Animator;

    .line 338
    .line 339
    .line 340
    move-result-object v6

    .line 341
    new-instance v2, Lnna;

    .line 342
    .line 343
    invoke-direct {v2, v13}, Lnna;-><init>(Ljava/lang/Runnable;)V

    .line 344
    .line 345
    .line 346
    invoke-virtual {v6, v2}, Landroid/animation/Animator;->addListener(Landroid/animation/Animator$AnimatorListener;)V

    .line 347
    .line 348
    .line 349
    goto :goto_2

    .line 350
    :cond_9
    move/from16 v17, v8

    .line 351
    .line 352
    move v1, v9

    .line 353
    const/16 p3, 0x1

    .line 354
    .line 355
    :cond_a
    :goto_1
    const/4 v6, 0x0

    .line 356
    :goto_2
    iput-object v6, v3, Lnlz;->j:Landroid/animation/Animator;

    .line 357
    .line 358
    if-eqz v6, :cond_b

    .line 359
    .line 360
    new-instance v2, Lnly;

    .line 361
    .line 362
    invoke-direct {v2, v3}, Lnly;-><init>(Lnlz;)V

    .line 363
    .line 364
    .line 365
    invoke-virtual {v6, v2}, Landroid/animation/Animator;->addListener(Landroid/animation/Animator$AnimatorListener;)V

    .line 366
    .line 367
    .line 368
    :cond_b
    iget-object v2, v3, Lnlz;->c:Lppl;

    .line 369
    .line 370
    move/from16 v7, v17

    .line 371
    .line 372
    invoke-virtual {v2, v6, v7}, Lppl;->e(Landroid/animation/Animator;Z)V

    .line 373
    .line 374
    .line 375
    if-nez v6, :cond_c

    .line 376
    .line 377
    invoke-interface {v13}, Ljava/lang/Runnable;->run()V

    .line 378
    .line 379
    .line 380
    :cond_c
    invoke-virtual {v3}, Lnlz;->e()V

    .line 381
    .line 382
    .line 383
    invoke-virtual {v3}, Lnlz;->h()V

    .line 384
    .line 385
    .line 386
    if-eqz v5, :cond_d

    .line 387
    .line 388
    if-ltz v4, :cond_d

    .line 389
    .line 390
    iget-object v2, v0, Lnls;->u:Lqhw;

    .line 391
    .line 392
    sget-object v3, Lnns;->b:Lnns;

    .line 393
    .line 394
    invoke-direct {v0}, Lnls;->q()I

    .line 395
    .line 396
    .line 397
    move-result v0

    .line 398
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 399
    .line 400
    .line 401
    move-result-object v0

    .line 402
    const/4 v6, 0x3

    .line 403
    new-array v6, v6, [Ljava/lang/Object;

    .line 404
    .line 405
    aput-object v0, v6, p3

    .line 406
    .line 407
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 408
    .line 409
    .line 410
    move-result-object v0

    .line 411
    const/16 v17, 0x0

    .line 412
    .line 413
    aput-object v5, v6, v17

    .line 414
    .line 415
    aput-object v0, v6, v1

    .line 416
    .line 417
    invoke-interface {v2, v3, v6}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 418
    .line 419
    .line 420
    :cond_d
    return-void
.end method

.method public final f(Landroid/view/inputmethod/EditorInfo;Z)V
    .locals 1

    .line 1
    invoke-virtual {p0, p1, p2}, Lnls;->j(Landroid/view/inputmethod/EditorInfo;Z)V

    .line 2
    .line 3
    .line 4
    iget-object p1, p0, Lnls;->m:Lmsa;

    .line 5
    .line 6
    invoke-virtual {p0, p1}, Lnls;->o(Lmsa;)Z

    .line 7
    .line 8
    .line 9
    move-result p1

    .line 10
    iget-object p2, p0, Lnls;->m:Lmsa;

    .line 11
    .line 12
    if-nez p1, :cond_0

    .line 13
    .line 14
    const/4 p1, 0x0

    .line 15
    const/4 v0, 0x0

    .line 16
    invoke-virtual {p0, p2, p1, v0}, Lnls;->e(Lmsa;ZLjava/lang/Runnable;)V

    .line 17
    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    if-eqz p2, :cond_1

    .line 21
    .line 22
    invoke-virtual {p0}, Lnls;->n()Z

    .line 23
    .line 24
    .line 25
    move-result p1

    .line 26
    if-nez p1, :cond_1

    .line 27
    .line 28
    iget-object p1, p0, Lnls;->m:Lmsa;

    .line 29
    .line 30
    invoke-direct {p0, p1, p1}, Lnls;->r(Lmsa;Lmsa;)V

    .line 31
    .line 32
    .line 33
    :cond_1
    :goto_0
    return-void
.end method

.method public final g(Z)V
    .locals 1

    .line 1
    iget-object v0, p0, Lnls;->m:Lmsa;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object p0, p0, Lnls;->d:Lqzm;

    .line 6
    .line 7
    invoke-static {v0}, Lpjh;->af(Lmsa;)Ljava/lang/String;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    invoke-virtual {p0, v0, p1}, Lcgm;->f(Ljava/lang/String;Z)V

    .line 12
    .line 13
    .line 14
    :cond_0
    return-void
.end method

.method public final h(Lmsa;Ljava/lang/Runnable;)V
    .locals 7

    .line 1
    iget-object v0, p0, Lnls;->n:Landroid/view/inputmethod/EditorInfo;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    sget-object p0, Lnls;->a:Lxhg;

    .line 6
    .line 7
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    check-cast p0, Lxhd;

    .line 12
    .line 13
    const/16 p1, 0x200

    .line 14
    .line 15
    const-string v0, "WidgetViewManager.java"

    .line 16
    .line 17
    const-string v1, "com/google/android/libraries/inputmethod/companionwidget/WidgetViewManager"

    .line 18
    .line 19
    const-string v2, "setAccessoryInputMode"

    .line 20
    .line 21
    invoke-interface {p0, v1, v2, p1, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    check-cast p0, Lxhd;

    .line 26
    .line 27
    const-string p1, "Set accessory input mode before activated"

    .line 28
    .line 29
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 30
    .line 31
    .line 32
    if-eqz p2, :cond_3

    .line 33
    .line 34
    invoke-interface {p2}, Ljava/lang/Runnable;->run()V

    .line 35
    .line 36
    .line 37
    goto :goto_1

    .line 38
    :cond_0
    iget-object v0, p0, Lnls;->m:Lmsa;

    .line 39
    .line 40
    invoke-virtual {p0, p1}, Lnls;->o(Lmsa;)Z

    .line 41
    .line 42
    .line 43
    move-result v1

    .line 44
    if-eqz v1, :cond_1

    .line 45
    .line 46
    if-eqz p1, :cond_1

    .line 47
    .line 48
    invoke-direct {p0, p1}, Lnls;->s(Lmsa;)V

    .line 49
    .line 50
    .line 51
    invoke-direct {p0, v0, p1}, Lnls;->r(Lmsa;Lmsa;)V

    .line 52
    .line 53
    .line 54
    goto :goto_1

    .line 55
    :cond_1
    iget-object v0, p0, Lnls;->r:Ljava/lang/Runnable;

    .line 56
    .line 57
    if-nez v0, :cond_2

    .line 58
    .line 59
    const/4 v0, 0x1

    .line 60
    goto :goto_0

    .line 61
    :cond_2
    const/4 v0, 0x0

    .line 62
    :goto_0
    new-instance v1, Lcyc;

    .line 63
    .line 64
    const/16 v5, 0xa

    .line 65
    .line 66
    const/4 v6, 0x0

    .line 67
    move-object v2, p0

    .line 68
    move-object v3, p1

    .line 69
    move-object v4, p2

    .line 70
    invoke-direct/range {v1 .. v6}, Lcyc;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[C)V

    .line 71
    .line 72
    .line 73
    invoke-virtual {v2, v3, v0, v1}, Lnls;->e(Lmsa;ZLjava/lang/Runnable;)V

    .line 74
    .line 75
    .line 76
    invoke-direct {v2, v3}, Lnls;->s(Lmsa;)V

    .line 77
    .line 78
    .line 79
    :cond_3
    :goto_1
    return-void
.end method

.method public final i(Lmsa;Z)V
    .locals 3

    .line 1
    iget-object p0, p0, Lnls;->e:Landroid/util/SparseArray;

    .line 2
    .line 3
    invoke-virtual {p0}, Landroid/util/SparseArray;->size()I

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    const/4 v1, 0x0

    .line 8
    :goto_0
    if-ge v1, v0, :cond_0

    .line 9
    .line 10
    invoke-virtual {p0, v1}, Landroid/util/SparseArray;->valueAt(I)Ljava/lang/Object;

    .line 11
    .line 12
    .line 13
    move-result-object v2

    .line 14
    check-cast v2, Lnkm;

    .line 15
    .line 16
    invoke-interface {v2, p1, p2}, Lnkm;->a(Lmsa;Z)V

    .line 17
    .line 18
    .line 19
    add-int/lit8 v1, v1, 0x1

    .line 20
    .line 21
    goto :goto_0

    .line 22
    :cond_0
    return-void
.end method

.method public final j(Landroid/view/inputmethod/EditorInfo;Z)V
    .locals 8

    .line 1
    iput-object p1, p0, Lnls;->n:Landroid/view/inputmethod/EditorInfo;

    .line 2
    .line 3
    iget-object v0, p0, Lnls;->h:Lnku;

    .line 4
    .line 5
    iget-object v1, v0, Lnku;->b:Lnmg;

    .line 6
    .line 7
    iget-object v2, v1, Lnmg;->a:Landroid/content/Context;

    .line 8
    .line 9
    invoke-static {v2, p1}, Lodi;->u(Landroid/content/Context;Landroid/view/inputmethod/EditorInfo;)Z

    .line 10
    .line 11
    .line 12
    move-result v2

    .line 13
    const/4 v3, 0x1

    .line 14
    if-eqz v2, :cond_0

    .line 15
    .line 16
    invoke-static {p1}, Lodi;->a(Landroid/view/inputmethod/EditorInfo;)I

    .line 17
    .line 18
    .line 19
    move-result v2

    .line 20
    goto :goto_0

    .line 21
    :cond_0
    move v2, v3

    .line 22
    :goto_0
    iget v4, v1, Lnmg;->f:I

    .line 23
    .line 24
    if-eq v4, v2, :cond_1

    .line 25
    .line 26
    iput v2, v1, Lnmg;->f:I

    .line 27
    .line 28
    invoke-virtual {v1}, Lnmg;->b()V

    .line 29
    .line 30
    .line 31
    :cond_1
    iget-object v0, v0, Lnku;->d:Lnkg;

    .line 32
    .line 33
    iget-object v1, v0, Lnkg;->a:Landroid/content/Context;

    .line 34
    .line 35
    invoke-static {v1, p1}, Lodi;->u(Landroid/content/Context;Landroid/view/inputmethod/EditorInfo;)Z

    .line 36
    .line 37
    .line 38
    move-result v1

    .line 39
    if-eqz v1, :cond_2

    .line 40
    .line 41
    invoke-static {p1}, Lodi;->a(Landroid/view/inputmethod/EditorInfo;)I

    .line 42
    .line 43
    .line 44
    move-result v3

    .line 45
    :cond_2
    iput v3, v0, Lnkg;->f:I

    .line 46
    .line 47
    invoke-virtual {v0}, Lnkg;->a()V

    .line 48
    .line 49
    .line 50
    iget-object v0, p0, Lnls;->f:Lnkr;

    .line 51
    .line 52
    invoke-static {p1, p2}, Lnoe;->d(Landroid/view/inputmethod/EditorInfo;Z)Z

    .line 53
    .line 54
    .line 55
    move-result v1

    .line 56
    iget-object v0, v0, Lnkr;->c:Lnli;

    .line 57
    .line 58
    iput-boolean v1, v0, Lnli;->l:Z

    .line 59
    .line 60
    if-nez v1, :cond_3

    .line 61
    .line 62
    invoke-virtual {v0}, Lnli;->d()V

    .line 63
    .line 64
    .line 65
    :cond_3
    if-eqz p2, :cond_c

    .line 66
    .line 67
    iget-object p0, p0, Lnls;->c:Lnlz;

    .line 68
    .line 69
    iget-object p2, p0, Lnlz;->q:Landroid/view/inputmethod/EditorInfo;

    .line 70
    .line 71
    if-eq p2, p1, :cond_c

    .line 72
    .line 73
    const/4 p2, 0x0

    .line 74
    iput-object p2, p0, Lnlz;->n:Landroid/graphics/Point;

    .line 75
    .line 76
    iput-object p1, p0, Lnlz;->q:Landroid/view/inputmethod/EditorInfo;

    .line 77
    .line 78
    iget-object p0, p0, Lnlz;->e:Lnkl;

    .line 79
    .line 80
    iget-object v0, p0, Lnkl;->c:Lnkj;

    .line 81
    .line 82
    if-eqz v0, :cond_4

    .line 83
    .line 84
    iget-object v0, v0, Lnkj;->a:Landroid/view/inputmethod/EditorInfo;

    .line 85
    .line 86
    if-ne v0, p1, :cond_4

    .line 87
    .line 88
    move-object v3, p1

    .line 89
    goto :goto_4

    .line 90
    :cond_4
    iget-object v0, p0, Lnkl;->d:Landroid/content/Context;

    .line 91
    .line 92
    invoke-virtual {v0}, Landroid/content/Context;->getPackageName()Ljava/lang/String;

    .line 93
    .line 94
    .line 95
    move-result-object v2

    .line 96
    iget-object v1, p0, Lnkl;->e:Lsqe;

    .line 97
    .line 98
    iget-object v0, p1, Landroid/view/inputmethod/EditorInfo;->extras:Landroid/os/Bundle;

    .line 99
    .line 100
    if-eqz v0, :cond_7

    .line 101
    .line 102
    const-string v3, "enable_sync_stylus_toolbar"

    .line 103
    .line 104
    invoke-virtual {v0, v3}, Landroid/os/Bundle;->getBoolean(Ljava/lang/String;)Z

    .line 105
    .line 106
    .line 107
    move-result v3

    .line 108
    if-eqz v3, :cond_7

    .line 109
    .line 110
    sget-object v3, Lnkl;->a:Lrfe;

    .line 111
    .line 112
    invoke-static {v3, p1}, Lodi;->y(Lrfe;Landroid/view/inputmethod/EditorInfo;)Z

    .line 113
    .line 114
    .line 115
    move-result v3

    .line 116
    if-eqz v3, :cond_7

    .line 117
    .line 118
    const-string v3, "app_canvas"

    .line 119
    .line 120
    invoke-virtual {v0, v3}, Landroid/os/Bundle;->containsKey(Ljava/lang/String;)Z

    .line 121
    .line 122
    .line 123
    move-result v4

    .line 124
    if-eqz v4, :cond_5

    .line 125
    .line 126
    invoke-virtual {v0, v3}, Landroid/os/Bundle;->getParcelable(Ljava/lang/String;)Landroid/os/Parcelable;

    .line 127
    .line 128
    .line 129
    move-result-object v3

    .line 130
    check-cast v3, Landroid/graphics/Rect;

    .line 131
    .line 132
    move-object v4, v3

    .line 133
    goto :goto_1

    .line 134
    :cond_5
    move-object v4, p2

    .line 135
    :goto_1
    const-string v3, "is_stylus_toolbar_vertical"

    .line 136
    .line 137
    invoke-virtual {v0, v3}, Landroid/os/Bundle;->containsKey(Ljava/lang/String;)Z

    .line 138
    .line 139
    .line 140
    move-result v5

    .line 141
    if-eqz v5, :cond_6

    .line 142
    .line 143
    invoke-virtual {v0, v3}, Landroid/os/Bundle;->getBoolean(Ljava/lang/String;)Z

    .line 144
    .line 145
    .line 146
    move-result v3

    .line 147
    invoke-static {v3}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 148
    .line 149
    .line 150
    move-result-object v3

    .line 151
    move-object v5, v3

    .line 152
    goto :goto_2

    .line 153
    :cond_6
    move-object v5, p2

    .line 154
    :goto_2
    const-string v3, "horizontal_stylus_toolbar_position"

    .line 155
    .line 156
    invoke-virtual {v0, v3}, Landroid/os/Bundle;->getParcelable(Ljava/lang/String;)Landroid/os/Parcelable;

    .line 157
    .line 158
    .line 159
    move-result-object v3

    .line 160
    move-object v6, v3

    .line 161
    check-cast v6, Landroid/graphics/Point;

    .line 162
    .line 163
    const-string v3, "vertical_stylus_toolbar_position"

    .line 164
    .line 165
    invoke-virtual {v0, v3}, Landroid/os/Bundle;->getParcelable(Ljava/lang/String;)Landroid/os/Parcelable;

    .line 166
    .line 167
    .line 168
    move-result-object v0

    .line 169
    move-object v7, v0

    .line 170
    check-cast v7, Landroid/graphics/Point;

    .line 171
    .line 172
    new-instance v0, Lnkj;

    .line 173
    .line 174
    move-object v3, p1

    .line 175
    invoke-direct/range {v0 .. v7}, Lnkj;-><init>(Lsqe;Ljava/lang/String;Landroid/view/inputmethod/EditorInfo;Landroid/graphics/Rect;Ljava/lang/Boolean;Landroid/graphics/Point;Landroid/graphics/Point;)V

    .line 176
    .line 177
    .line 178
    goto :goto_3

    .line 179
    :cond_7
    move-object v3, p1

    .line 180
    move-object v0, p2

    .line 181
    :goto_3
    iput-object v0, p0, Lnkl;->c:Lnkj;

    .line 182
    .line 183
    iget-object p1, p0, Lnkl;->c:Lnkj;

    .line 184
    .line 185
    :goto_4
    iget-object p0, p0, Lnkl;->b:Lnkh;

    .line 186
    .line 187
    iget-boolean p1, p0, Lnkh;->d:Z

    .line 188
    .line 189
    iget-object v0, p0, Lnkh;->c:Landroid/graphics/drawable/Icon;

    .line 190
    .line 191
    iget-object v1, v3, Landroid/view/inputmethod/EditorInfo;->extras:Landroid/os/Bundle;

    .line 192
    .line 193
    const/4 v2, 0x0

    .line 194
    if-eqz v1, :cond_9

    .line 195
    .line 196
    iget-object v1, p0, Lnkh;->b:Lrfe;

    .line 197
    .line 198
    invoke-static {v1, v3}, Lodi;->y(Lrfe;Landroid/view/inputmethod/EditorInfo;)Z

    .line 199
    .line 200
    .line 201
    move-result v1

    .line 202
    if-eqz v1, :cond_9

    .line 203
    .line 204
    iget-object v1, v3, Landroid/view/inputmethod/EditorInfo;->extras:Landroid/os/Bundle;

    .line 205
    .line 206
    const-string v4, "enable_markup_mode_entry_point"

    .line 207
    .line 208
    invoke-virtual {v1, v4, v2}, Landroid/os/Bundle;->getBoolean(Ljava/lang/String;Z)Z

    .line 209
    .line 210
    .line 211
    move-result v1

    .line 212
    iput-boolean v1, p0, Lnkh;->d:Z

    .line 213
    .line 214
    if-eqz v1, :cond_8

    .line 215
    .line 216
    iget-object p2, v3, Landroid/view/inputmethod/EditorInfo;->extras:Landroid/os/Bundle;

    .line 217
    .line 218
    const-string v1, "markup_mode_entry_point_icon"

    .line 219
    .line 220
    invoke-virtual {p2, v1}, Landroid/os/Bundle;->getParcelable(Ljava/lang/String;)Landroid/os/Parcelable;

    .line 221
    .line 222
    .line 223
    move-result-object p2

    .line 224
    check-cast p2, Landroid/graphics/drawable/Icon;

    .line 225
    .line 226
    :cond_8
    iput-object p2, p0, Lnkh;->c:Landroid/graphics/drawable/Icon;

    .line 227
    .line 228
    goto :goto_5

    .line 229
    :cond_9
    iput-boolean v2, p0, Lnkh;->d:Z

    .line 230
    .line 231
    iput-object p2, p0, Lnkh;->c:Landroid/graphics/drawable/Icon;

    .line 232
    .line 233
    :goto_5
    iget-boolean p2, p0, Lnkh;->d:Z

    .line 234
    .line 235
    if-ne p1, p2, :cond_a

    .line 236
    .line 237
    iget-object p1, p0, Lnkh;->c:Landroid/graphics/drawable/Icon;

    .line 238
    .line 239
    if-eq v0, p1, :cond_c

    .line 240
    .line 241
    :cond_a
    const p1, 0x7f1404d8

    .line 242
    .line 243
    .line 244
    const v0, 0x7f0b2a6d

    .line 245
    .line 246
    .line 247
    if-eqz p2, :cond_b

    .line 248
    .line 249
    iget-object p2, p0, Lnkh;->c:Landroid/graphics/drawable/Icon;

    .line 250
    .line 251
    iget-object v1, p0, Lnkh;->a:Landroid/content/Context;

    .line 252
    .line 253
    invoke-static {}, Lmvd;->c()Lmuy;

    .line 254
    .line 255
    .line 256
    move-result-object v3

    .line 257
    invoke-virtual {v1, p1}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 258
    .line 259
    .line 260
    move-result-object p1

    .line 261
    invoke-virtual {v3, p1}, Lmuy;->l(Ljava/lang/String;)V

    .line 262
    .line 263
    .line 264
    const p1, 0x7f0804e8

    .line 265
    .line 266
    .line 267
    invoke-virtual {v3, p1}, Lmuy;->i(I)V

    .line 268
    .line 269
    .line 270
    iput-object p2, v3, Lmuy;->c:Landroid/graphics/drawable/Icon;

    .line 271
    .line 272
    iget-object p0, p0, Lnkh;->e:Lnki;

    .line 273
    .line 274
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 275
    .line 276
    .line 277
    new-instance p1, Lnbe;

    .line 278
    .line 279
    const/4 p2, 0x4

    .line 280
    invoke-direct {p1, p0, p2}, Lnbe;-><init>(Ljava/lang/Object;I)V

    .line 281
    .line 282
    .line 283
    invoke-virtual {v3, p1}, Lmuy;->q(Ljava/lang/Runnable;)V

    .line 284
    .line 285
    .line 286
    const p0, 0x7f140084

    .line 287
    .line 288
    .line 289
    invoke-virtual {v3, p0}, Lmuy;->h(I)V

    .line 290
    .line 291
    .line 292
    sget-object p0, Lmsa;->a:Lmsa;

    .line 293
    .line 294
    sget-object p1, Lmsa;->f:Lmsa;

    .line 295
    .line 296
    invoke-static {p0, p1}, Lxaf;->q(Ljava/lang/Object;Ljava/lang/Object;)Lxaf;

    .line 297
    .line 298
    .line 299
    move-result-object p0

    .line 300
    const-string p1, "widget_modes"

    .line 301
    .line 302
    invoke-virtual {v3, p1, p0}, Lmuy;->c(Ljava/lang/String;Ljava/lang/Object;)V

    .line 303
    .line 304
    .line 305
    invoke-virtual {v3}, Lmuy;->a()Lmvd;

    .line 306
    .line 307
    .line 308
    move-result-object p0

    .line 309
    filled-new-array {v0}, [I

    .line 310
    .line 311
    .line 312
    move-result-object p1

    .line 313
    invoke-static {p0, v2, p1}, Lmvp;->c(Lmvd;Z[I)V

    .line 314
    .line 315
    .line 316
    goto :goto_6

    .line 317
    :cond_b
    iget-object p0, p0, Lnkh;->a:Landroid/content/Context;

    .line 318
    .line 319
    invoke-virtual {p0, p1}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 320
    .line 321
    .line 322
    move-result-object p0

    .line 323
    invoke-static {v0, p0}, Lmvr;->a(ILjava/lang/String;)V

    .line 324
    .line 325
    .line 326
    :cond_c
    :goto_6
    return-void
.end method

.method public final k(Lpho;)V
    .locals 4

    .line 1
    invoke-interface {p1}, Lpho;->a()Landroid/content/Context;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    iget-object v1, p0, Lnls;->t:Landroid/content/Context;

    .line 6
    .line 7
    if-eq v1, v0, :cond_0

    .line 8
    .line 9
    iput-object v0, p0, Lnls;->t:Landroid/content/Context;

    .line 10
    .line 11
    :cond_0
    iget-object v0, p0, Lnls;->h:Lnku;

    .line 12
    .line 13
    iput-object p1, v0, Lnku;->f:Lpho;

    .line 14
    .line 15
    invoke-interface {p1}, Lpho;->a()Landroid/content/Context;

    .line 16
    .line 17
    .line 18
    move-result-object v1

    .line 19
    iget-object v2, v0, Lnku;->d:Lnkg;

    .line 20
    .line 21
    iput-object v1, v2, Lnkg;->b:Landroid/content/Context;

    .line 22
    .line 23
    iget-object v3, v2, Lnkg;->d:Lmsa;

    .line 24
    .line 25
    invoke-virtual {v2, v1, v3}, Lnkg;->b(Landroid/content/Context;Lmsa;)Z

    .line 26
    .line 27
    .line 28
    move-result v1

    .line 29
    if-eqz v1, :cond_1

    .line 30
    .line 31
    invoke-virtual {v2}, Lnkg;->a()V

    .line 32
    .line 33
    .line 34
    :cond_1
    iget-object v0, v0, Lnku;->b:Lnmg;

    .line 35
    .line 36
    invoke-interface {p1}, Lpho;->a()Landroid/content/Context;

    .line 37
    .line 38
    .line 39
    move-result-object v1

    .line 40
    iget-object v2, v0, Lnmg;->b:Landroid/content/Context;

    .line 41
    .line 42
    if-eq v2, v1, :cond_2

    .line 43
    .line 44
    iput-object v1, v0, Lnmg;->b:Landroid/content/Context;

    .line 45
    .line 46
    invoke-virtual {v0}, Lnmg;->b()V

    .line 47
    .line 48
    .line 49
    :cond_2
    iget-object v0, p0, Lnls;->c:Lnlz;

    .line 50
    .line 51
    invoke-interface {p1}, Lpho;->i()Lskw;

    .line 52
    .line 53
    .line 54
    move-result-object v1

    .line 55
    iput-object v1, v0, Lnlz;->o:Lskw;

    .line 56
    .line 57
    invoke-interface {p1}, Lpho;->a()Landroid/content/Context;

    .line 58
    .line 59
    .line 60
    move-result-object v1

    .line 61
    iput-object v1, v0, Lnlz;->b:Landroid/content/Context;

    .line 62
    .line 63
    invoke-interface {p1}, Lpho;->v()Z

    .line 64
    .line 65
    .line 66
    move-result p1

    .line 67
    iput-boolean p1, p0, Lnls;->k:Z

    .line 68
    .line 69
    return-void
.end method

.method public final l()V
    .locals 2

    .line 1
    iget-boolean v0, p0, Lnls;->o:Z

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    xor-int/2addr v0, v1

    .line 5
    iget-object p0, p0, Lnls;->g:Lnkv;

    .line 6
    .line 7
    iput-boolean v0, p0, Lnkv;->b:Z

    .line 8
    .line 9
    iput-boolean v1, p0, Lnkv;->c:Z

    .line 10
    .line 11
    invoke-virtual {p0}, Lnkv;->a()V

    .line 12
    .line 13
    .line 14
    return-void
.end method

.method public final m(Lojj;)Z
    .locals 5

    .line 1
    invoke-virtual {p1}, Lojj;->g()Lqey;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    const/4 v1, 0x0

    .line 6
    if-eqz v0, :cond_3

    .line 7
    .line 8
    iget v2, v0, Lqey;->c:I

    .line 9
    .line 10
    const v3, -0x927c8

    .line 11
    .line 12
    .line 13
    const/4 v4, 0x1

    .line 14
    if-eq v2, v3, :cond_1

    .line 15
    .line 16
    const/16 v3, -0x2712

    .line 17
    .line 18
    if-eq v2, v3, :cond_0

    .line 19
    .line 20
    packed-switch v2, :pswitch_data_0

    .line 21
    .line 22
    .line 23
    goto :goto_1

    .line 24
    :pswitch_0
    iget-object p1, v0, Lqey;->e:Ljava/lang/Object;

    .line 25
    .line 26
    instance-of v0, p1, Ljava/lang/Boolean;

    .line 27
    .line 28
    if-eqz v0, :cond_2

    .line 29
    .line 30
    check-cast p1, Ljava/lang/Boolean;

    .line 31
    .line 32
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 33
    .line 34
    .line 35
    move-result p1

    .line 36
    invoke-virtual {p0, p1}, Lnls;->b(Z)V

    .line 37
    .line 38
    .line 39
    goto :goto_0

    .line 40
    :pswitch_1
    invoke-virtual {p0, v4}, Lnls;->b(Z)V

    .line 41
    .line 42
    .line 43
    goto :goto_0

    .line 44
    :pswitch_2
    invoke-virtual {p0, v1}, Lnls;->b(Z)V

    .line 45
    .line 46
    .line 47
    goto :goto_0

    .line 48
    :cond_0
    iget-object p1, p1, Lojj;->s:Lqgi;

    .line 49
    .line 50
    sget-object v0, Lqgi;->d:Lqgi;

    .line 51
    .line 52
    if-ne p1, v0, :cond_3

    .line 53
    .line 54
    iget-object p0, p0, Lnls;->j:Lnok;

    .line 55
    .line 56
    iget-object p1, p0, Lnok;->a:Ljava/lang/Object;

    .line 57
    .line 58
    move-object v0, p1

    .line 59
    check-cast v0, Lqzm;

    .line 60
    .line 61
    const-string v2, "widget_view_showing_duration_since_candidate_selected"

    .line 62
    .line 63
    invoke-virtual {v0, v2}, Lqzm;->w(Ljava/lang/String;)V

    .line 64
    .line 65
    .line 66
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 67
    .line 68
    .line 69
    move-result-object v0

    .line 70
    iput-object v0, p0, Lnok;->c:Ljava/lang/Object;

    .line 71
    .line 72
    iget-object p0, p0, Lnok;->c:Ljava/lang/Object;

    .line 73
    .line 74
    check-cast p0, Lj$/time/Instant;

    .line 75
    .line 76
    invoke-virtual {p0}, Lj$/time/Instant;->getEpochSecond()J

    .line 77
    .line 78
    .line 79
    move-result-wide v2

    .line 80
    check-cast p1, Lcgm;

    .line 81
    .line 82
    const-string p0, "widget_candidate_selected_timestamp"

    .line 83
    .line 84
    invoke-virtual {p1, p0, v2, v3}, Lcgm;->h(Ljava/lang/String;J)V

    .line 85
    .line 86
    .line 87
    goto :goto_1

    .line 88
    :cond_1
    iget-object p1, v0, Lqey;->e:Ljava/lang/Object;

    .line 89
    .line 90
    instance-of v0, p1, Ljava/lang/Boolean;

    .line 91
    .line 92
    if-eqz v0, :cond_2

    .line 93
    .line 94
    check-cast p1, Ljava/lang/Boolean;

    .line 95
    .line 96
    iget-object v0, p0, Lnls;->m:Lmsa;

    .line 97
    .line 98
    if-eqz v0, :cond_2

    .line 99
    .line 100
    iget-object p0, p0, Lnls;->g:Lnkv;

    .line 101
    .line 102
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 103
    .line 104
    .line 105
    move-result p1

    .line 106
    iput-boolean p1, p0, Lnkv;->a:Z

    .line 107
    .line 108
    invoke-virtual {p0}, Lnkv;->a()V

    .line 109
    .line 110
    .line 111
    :cond_2
    :goto_0
    move v1, v4

    .line 112
    :cond_3
    :goto_1
    return v1

    .line 113
    :pswitch_data_0
    .packed-switch -0x927c6
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method

.method public final n()Z
    .locals 0

    .line 1
    iget-object p0, p0, Lnls;->c:Lnlz;

    .line 2
    .line 3
    invoke-virtual {p0}, Lnlz;->l()Z

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method

.method public final o(Lmsa;)Z
    .locals 3

    .line 1
    iget-object v0, p0, Lnls;->n:Landroid/view/inputmethod/EditorInfo;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_4

    .line 5
    .line 6
    iget-object p0, p0, Lnls;->b:Landroid/content/Context;

    .line 7
    .line 8
    if-eqz p1, :cond_4

    .line 9
    .line 10
    sget-object v2, Lmsa;->b:Lmsa;

    .line 11
    .line 12
    if-eq p1, v2, :cond_0

    .line 13
    .line 14
    sget-object v2, Lmsa;->e:Lmsa;

    .line 15
    .line 16
    if-ne p1, v2, :cond_1

    .line 17
    .line 18
    :cond_0
    invoke-static {p0}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    const v2, 0x7f140a85

    .line 23
    .line 24
    .line 25
    invoke-virtual {p0, v2, v1}, Lcgm;->x(IZ)Z

    .line 26
    .line 27
    .line 28
    move-result p0

    .line 29
    if-eqz p0, :cond_4

    .line 30
    .line 31
    :cond_1
    sget-object p0, Lmsa;->a:Lmsa;

    .line 32
    .line 33
    sget-object v2, Lodi;->a:Landroid/view/inputmethod/EditorInfo;

    .line 34
    .line 35
    iget v2, v0, Landroid/view/inputmethod/EditorInfo;->inputType:I

    .line 36
    .line 37
    invoke-static {v2}, Lodi;->b(I)I

    .line 38
    .line 39
    .line 40
    move-result v2

    .line 41
    if-nez v2, :cond_2

    .line 42
    .line 43
    if-ne p1, p0, :cond_4

    .line 44
    .line 45
    :cond_2
    invoke-static {v0}, Lodi;->Q(Landroid/view/inputmethod/EditorInfo;)Z

    .line 46
    .line 47
    .line 48
    move-result p0

    .line 49
    if-eqz p0, :cond_3

    .line 50
    .line 51
    invoke-static {v0}, Lodi;->n(Landroid/view/inputmethod/EditorInfo;)Ljava/lang/String;

    .line 52
    .line 53
    .line 54
    move-result-object p0

    .line 55
    const-string p1, "com.android.systemui"

    .line 56
    .line 57
    invoke-static {p0, p1}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 58
    .line 59
    .line 60
    move-result p0

    .line 61
    if-nez p0, :cond_4

    .line 62
    .line 63
    :cond_3
    const/4 p0, 0x0

    .line 64
    const-string p1, "hideCompanionWidget"

    .line 65
    .line 66
    invoke-static {p0, p1, v0}, Lodi;->x(Ljava/lang/String;Ljava/lang/String;Landroid/view/inputmethod/EditorInfo;)Z

    .line 67
    .line 68
    .line 69
    move-result p0

    .line 70
    if-nez p0, :cond_4

    .line 71
    .line 72
    const/4 v1, 0x1

    .line 73
    :cond_4
    return v1
.end method
