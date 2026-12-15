.class public final Ljad;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lnvt;


# static fields
.field public static final a:Lxhg;


# instance fields
.field public final b:Landroid/content/Context;

.field public final c:Lqhw;

.field public final d:Lycf;

.field public final e:Lycf;

.field public final f:Ljaf;

.field private final g:Lntb;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/search/contentsuggestion/EmojiKitchenGemmaSearchEngineImpl"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Ljad;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lqhw;Lntb;)V
    .locals 3

    .line 1
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    iget-object v0, v0, Lnqa;->c:Lycf;

    .line 6
    .line 7
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 8
    .line 9
    .line 10
    move-result-object v1

    .line 11
    iget-object v1, v1, Lnqa;->b:Lycf;

    .line 12
    .line 13
    new-instance v2, Ljaf;

    .line 14
    .line 15
    invoke-direct {v2, p1, p3}, Ljaf;-><init>(Landroid/content/Context;Lntb;)V

    .line 16
    .line 17
    .line 18
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 19
    .line 20
    .line 21
    iput-object p1, p0, Ljad;->b:Landroid/content/Context;

    .line 22
    .line 23
    iput-object p2, p0, Ljad;->c:Lqhw;

    .line 24
    .line 25
    iput-object p3, p0, Ljad;->g:Lntb;

    .line 26
    .line 27
    iput-object v0, p0, Ljad;->d:Lycf;

    .line 28
    .line 29
    iput-object v1, p0, Ljad;->e:Lycf;

    .line 30
    .line 31
    iput-object v2, p0, Ljad;->f:Ljaf;

    .line 32
    .line 33
    return-void
.end method

.method public static c(Ljava/lang/Throwable;Lnvr;)Ljava/lang/Throwable;
    .locals 2

    .line 1
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    invoke-static {p0}, Lfhf;->aY(Ljava/lang/Throwable;)I

    .line 5
    .line 6
    .line 7
    move-result v0

    .line 8
    if-eqz v0, :cond_1

    .line 9
    .line 10
    const/4 v1, 0x1

    .line 11
    if-eq v0, v1, :cond_0

    .line 12
    .line 13
    new-instance v0, Lnvq;

    .line 14
    .line 15
    invoke-direct {v0, p1, p0}, Lnvq;-><init>(Lnvr;Ljava/lang/Throwable;)V

    .line 16
    .line 17
    .line 18
    goto :goto_0

    .line 19
    :cond_0
    move-object p1, p0

    .line 20
    check-cast p1, Ljava/util/concurrent/CancellationException;

    .line 21
    .line 22
    new-instance v0, Lnvq;

    .line 23
    .line 24
    sget-object p1, Lnvr;->b:Lnvr;

    .line 25
    .line 26
    invoke-direct {v0, p1, p0}, Lnvq;-><init>(Lnvr;Ljava/lang/Throwable;)V

    .line 27
    .line 28
    .line 29
    goto :goto_0

    .line 30
    :cond_1
    move-object v0, p0

    .line 31
    check-cast v0, Lnvq;

    .line 32
    .line 33
    :goto_0
    return-object v0
.end method


# virtual methods
.method public final a()Lorm;
    .locals 6

    .line 1
    iget-object v0, p0, Ljad;->b:Landroid/content/Context;

    .line 2
    .line 3
    invoke-static {v0}, Ljaj;->f(Landroid/content/Context;)Z

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    if-nez v1, :cond_0

    .line 8
    .line 9
    sget-object p0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 10
    .line 11
    invoke-static {p0}, Lorm;->l(Ljava/lang/Object;)Lorm;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    goto :goto_1

    .line 16
    :cond_0
    sget-object v1, Ljwl;->b:Lomh;

    .line 17
    .line 18
    invoke-interface {v1}, Lomh;->g()Ljava/lang/Object;

    .line 19
    .line 20
    .line 21
    move-result-object v1

    .line 22
    check-cast v1, Ljava/lang/Boolean;

    .line 23
    .line 24
    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 25
    .line 26
    .line 27
    move-result v1

    .line 28
    if-eqz v1, :cond_1

    .line 29
    .line 30
    invoke-static {v0}, Ljwl;->i(Landroid/content/Context;)Z

    .line 31
    .line 32
    .line 33
    move-result v0

    .line 34
    if-nez v0, :cond_1

    .line 35
    .line 36
    sget-object p0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 37
    .line 38
    invoke-static {p0}, Lorm;->l(Ljava/lang/Object;)Lorm;

    .line 39
    .line 40
    .line 41
    move-result-object p0

    .line 42
    goto :goto_1

    .line 43
    :cond_1
    iget-object v0, p0, Ljad;->g:Lntb;

    .line 44
    .line 45
    invoke-interface {v0}, Lntb;->i()Lorm;

    .line 46
    .line 47
    .line 48
    move-result-object v0

    .line 49
    sget-object v1, Ljas;->u:Lomh;

    .line 50
    .line 51
    invoke-interface {v1}, Lomh;->g()Ljava/lang/Object;

    .line 52
    .line 53
    .line 54
    move-result-object v1

    .line 55
    check-cast v1, Ljava/lang/Boolean;

    .line 56
    .line 57
    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 58
    .line 59
    .line 60
    move-result v1

    .line 61
    if-eqz v1, :cond_2

    .line 62
    .line 63
    iget-object v1, p0, Ljad;->f:Ljaf;

    .line 64
    .line 65
    invoke-virtual {v1}, Ljaf;->a()Lorm;

    .line 66
    .line 67
    .line 68
    move-result-object v1

    .line 69
    goto :goto_0

    .line 70
    :cond_2
    sget-object v1, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 71
    .line 72
    invoke-static {v1}, Lorm;->l(Ljava/lang/Object;)Lorm;

    .line 73
    .line 74
    .line 75
    move-result-object v1

    .line 76
    :goto_0
    const/4 v2, 0x2

    .line 77
    new-array v2, v2, [Lycb;

    .line 78
    .line 79
    const/4 v3, 0x0

    .line 80
    aput-object v0, v2, v3

    .line 81
    .line 82
    const/4 v3, 0x1

    .line 83
    aput-object v1, v2, v3

    .line 84
    .line 85
    invoke-static {v2}, Lorm;->L([Lycb;)Llut;

    .line 86
    .line 87
    .line 88
    move-result-object v2

    .line 89
    new-instance v3, Lffi;

    .line 90
    .line 91
    const/16 v4, 0x10

    .line 92
    .line 93
    const/4 v5, 0x0

    .line 94
    invoke-direct {v3, v0, v1, v4, v5}, Lffi;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 95
    .line 96
    .line 97
    iget-object p0, p0, Ljad;->e:Lycf;

    .line 98
    .line 99
    invoke-virtual {v2, v3, p0}, Llut;->l(Ljava/util/concurrent/Callable;Ljava/util/concurrent/Executor;)Lorm;

    .line 100
    .line 101
    .line 102
    move-result-object p0

    .line 103
    :goto_1
    return-object p0
.end method

.method public final b(Ljava/lang/String;Lnvp;)Lorm;
    .locals 17

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    invoke-virtual/range {p1 .. p1}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object v6

    .line 7
    invoke-virtual {v6}, Ljava/lang/String;->isEmpty()Z

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    if-eqz v0, :cond_0

    .line 12
    .line 13
    sget-object v0, Lxed;->a:Lwyx;

    .line 14
    .line 15
    invoke-static {v0}, Lorm;->l(Ljava/lang/Object;)Lorm;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    return-object v0

    .line 20
    :cond_0
    iget-object v0, v1, Ljad;->c:Lqhw;

    .line 21
    .line 22
    const-string v2, "OnDeviceTextEmbedding.EmojiKitchenSearch"

    .line 23
    .line 24
    invoke-static {v2}, Lrxk;->a(Ljava/lang/String;)I

    .line 25
    .line 26
    .line 27
    move-result v8

    .line 28
    sget-object v2, Lgyr;->Y:Lgyr;

    .line 29
    .line 30
    invoke-interface {v0, v2}, Lqhw;->e(Lqif;)Lqib;

    .line 31
    .line 32
    .line 33
    move-result-object v9

    .line 34
    const/4 v2, 0x1

    .line 35
    invoke-static {v6, v2, v2}, Lyzm;->a(Ljava/lang/String;ZZ)Ljava/lang/String;

    .line 36
    .line 37
    .line 38
    move-result-object v7

    .line 39
    move-object/from16 v3, p2

    .line 40
    .line 41
    iget-object v2, v3, Lnvp;->d:Lnvs;

    .line 42
    .line 43
    iget-object v4, v1, Ljad;->b:Landroid/content/Context;

    .line 44
    .line 45
    invoke-static {}, Lphf;->g()Ljava/util/Locale;

    .line 46
    .line 47
    .line 48
    move-result-object v10

    .line 49
    invoke-static {v2}, Ljaj;->c(Lnvs;)Ljqu;

    .line 50
    .line 51
    .line 52
    move-result-object v11

    .line 53
    invoke-static {v4, v10, v7, v11}, Ljwl;->h(Landroid/content/Context;Ljava/util/Locale;Ljava/lang/String;Ljqu;)Z

    .line 54
    .line 55
    .line 56
    move-result v2

    .line 57
    const-class v12, Ljava/lang/Throwable;

    .line 58
    .line 59
    const/4 v5, 0x0

    .line 60
    if-nez v2, :cond_3

    .line 61
    .line 62
    invoke-static {v4, v7}, Ljwl;->f(Landroid/content/Context;Ljava/lang/String;)Z

    .line 63
    .line 64
    .line 65
    move-result v2

    .line 66
    if-nez v2, :cond_3

    .line 67
    .line 68
    invoke-static {v4}, Ljaj;->b(Landroid/content/Context;)Ljbb;

    .line 69
    .line 70
    .line 71
    move-result-object v2

    .line 72
    if-nez v2, :cond_1

    .line 73
    .line 74
    new-instance v0, Lnvq;

    .line 75
    .line 76
    sget-object v2, Lnvr;->f:Lnvr;

    .line 77
    .line 78
    invoke-direct {v0, v2, v5}, Lnvq;-><init>(Lnvr;Ljava/lang/Throwable;)V

    .line 79
    .line 80
    .line 81
    invoke-static {v0}, Lorm;->k(Ljava/lang/Throwable;)Lorm;

    .line 82
    .line 83
    .line 84
    move-result-object v0

    .line 85
    goto/16 :goto_0

    .line 86
    .line 87
    :cond_1
    invoke-static {v4}, Ljwl;->a(Landroid/content/Context;)Lfoe;

    .line 88
    .line 89
    .line 90
    move-result-object v13

    .line 91
    if-nez v13, :cond_2

    .line 92
    .line 93
    new-instance v0, Lnvq;

    .line 94
    .line 95
    sget-object v2, Lnvr;->g:Lnvr;

    .line 96
    .line 97
    invoke-direct {v0, v2, v5}, Lnvq;-><init>(Lnvr;Ljava/lang/Throwable;)V

    .line 98
    .line 99
    .line 100
    invoke-static {v0}, Lorm;->k(Ljava/lang/Throwable;)Lorm;

    .line 101
    .line 102
    .line 103
    move-result-object v0

    .line 104
    goto/16 :goto_0

    .line 105
    .line 106
    :cond_2
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 107
    .line 108
    .line 109
    move-result-object v5

    .line 110
    sget-object v14, Lgyr;->aa:Lgyr;

    .line 111
    .line 112
    invoke-interface {v0, v14}, Lqhw;->e(Lqif;)Lqib;

    .line 113
    .line 114
    .line 115
    move-result-object v0

    .line 116
    sget-object v14, Ljqv;->c:Ljqv;

    .line 117
    .line 118
    invoke-static {v4, v10, v6, v11, v14}, Ljwl;->e(Landroid/content/Context;Ljava/util/Locale;Ljava/lang/String;Ljqu;Ljqv;)Ljava/lang/String;

    .line 119
    .line 120
    .line 121
    move-result-object v4

    .line 122
    new-instance v14, Lfoc;

    .line 123
    .line 124
    invoke-static {v4}, Ljwl;->d(Ljava/lang/String;)Ljava/lang/String;

    .line 125
    .line 126
    .line 127
    move-result-object v4

    .line 128
    invoke-static {v4}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 129
    .line 130
    .line 131
    move-result-object v4

    .line 132
    sget-object v15, Ljas;->v:Lomh;

    .line 133
    .line 134
    invoke-interface {v15}, Lomh;->g()Ljava/lang/Object;

    .line 135
    .line 136
    .line 137
    move-result-object v15

    .line 138
    check-cast v15, Ljava/lang/Long;

    .line 139
    .line 140
    invoke-virtual {v15}, Ljava/lang/Long;->longValue()J

    .line 141
    .line 142
    .line 143
    move-result-wide v15

    .line 144
    invoke-static/range {v15 .. v16}, Lj$/time/Duration;->ofMillis(J)Lj$/time/Duration;

    .line 145
    .line 146
    .line 147
    move-result-object v15

    .line 148
    invoke-direct {v14, v4, v15}, Lfoc;-><init>(Lwyx;Lj$/time/Duration;)V

    .line 149
    .line 150
    .line 151
    invoke-interface {v13, v14}, Lfoe;->b(Lfoc;)Lycb;

    .line 152
    .line 153
    .line 154
    move-result-object v4

    .line 155
    invoke-static {v4}, Lorm;->i(Lycb;)Lorm;

    .line 156
    .line 157
    .line 158
    move-result-object v4

    .line 159
    new-instance v13, Lfyx;

    .line 160
    .line 161
    const/16 v14, 0xc

    .line 162
    .line 163
    invoke-direct {v13, v14}, Lfyx;-><init>(I)V

    .line 164
    .line 165
    .line 166
    sget-object v14, Lyav;->a:Lyav;

    .line 167
    .line 168
    invoke-virtual {v4, v13, v14}, Lorm;->t(Lyah;Ljava/util/concurrent/Executor;)Lorm;

    .line 169
    .line 170
    .line 171
    move-result-object v4

    .line 172
    new-instance v13, Lfyx;

    .line 173
    .line 174
    const/16 v15, 0xd

    .line 175
    .line 176
    invoke-direct {v13, v15}, Lfyx;-><init>(I)V

    .line 177
    .line 178
    .line 179
    invoke-virtual {v4, v12, v13, v14}, Lorm;->d(Ljava/lang/Class;Lyah;Ljava/util/concurrent/Executor;)Lorm;

    .line 180
    .line 181
    .line 182
    move-result-object v13

    .line 183
    new-instance v4, Lfir;

    .line 184
    .line 185
    const/16 v15, 0xa

    .line 186
    .line 187
    invoke-direct {v4, v1, v0, v5, v15}, Lfir;-><init>(Ljad;Lqib;Lj$/time/Instant;I)V

    .line 188
    .line 189
    .line 190
    invoke-virtual {v13, v4, v14}, Lorm;->F(Lybn;Ljava/util/concurrent/Executor;)V

    .line 191
    .line 192
    .line 193
    new-instance v0, Lfnx;

    .line 194
    .line 195
    const/16 v4, 0x9

    .line 196
    .line 197
    const/4 v5, 0x0

    .line 198
    invoke-direct/range {v0 .. v5}, Lfnx;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[C)V

    .line 199
    .line 200
    .line 201
    iget-object v14, v1, Ljad;->d:Lycf;

    .line 202
    .line 203
    invoke-virtual {v13, v0, v14}, Lorm;->t(Lyah;Ljava/util/concurrent/Executor;)Lorm;

    .line 204
    .line 205
    .line 206
    move-result-object v13

    .line 207
    new-instance v0, Ljab;

    .line 208
    .line 209
    move-object v3, v7

    .line 210
    const/4 v7, 0x0

    .line 211
    move-object v5, v6

    .line 212
    move-object v2, v10

    .line 213
    move-object v4, v11

    .line 214
    move-object/from16 v6, p2

    .line 215
    .line 216
    invoke-direct/range {v0 .. v7}, Ljab;-><init>(Ljad;Ljava/util/Locale;Ljava/lang/String;Ljqu;Ljava/lang/String;Lnvp;I)V

    .line 217
    .line 218
    .line 219
    invoke-virtual {v13, v0, v14}, Lorm;->t(Lyah;Ljava/util/concurrent/Executor;)Lorm;

    .line 220
    .line 221
    .line 222
    move-result-object v0

    .line 223
    new-instance v2, Lfyx;

    .line 224
    .line 225
    const/16 v3, 0xe

    .line 226
    .line 227
    invoke-direct {v2, v3}, Lfyx;-><init>(I)V

    .line 228
    .line 229
    .line 230
    invoke-virtual {v0, v12, v2, v14}, Lorm;->d(Ljava/lang/Class;Lyah;Ljava/util/concurrent/Executor;)Lorm;

    .line 231
    .line 232
    .line 233
    move-result-object v0

    .line 234
    goto :goto_0

    .line 235
    :cond_3
    new-instance v0, Lnvq;

    .line 236
    .line 237
    sget-object v2, Lnvr;->a:Lnvr;

    .line 238
    .line 239
    invoke-direct {v0, v2, v5}, Lnvq;-><init>(Lnvr;Ljava/lang/Throwable;)V

    .line 240
    .line 241
    .line 242
    invoke-static {v0}, Lorm;->k(Ljava/lang/Throwable;)Lorm;

    .line 243
    .line 244
    .line 245
    move-result-object v0

    .line 246
    :goto_0
    new-instance v2, Lfja;

    .line 247
    .line 248
    const/4 v3, 0x2

    .line 249
    invoke-direct {v2, v1, v8, v9, v3}, Lfja;-><init>(Ljad;ILqib;I)V

    .line 250
    .line 251
    .line 252
    sget-object v1, Lyav;->a:Lyav;

    .line 253
    .line 254
    invoke-virtual {v0, v2, v1}, Lorm;->F(Lybn;Ljava/util/concurrent/Executor;)V

    .line 255
    .line 256
    .line 257
    new-instance v2, Lfyx;

    .line 258
    .line 259
    const/16 v3, 0xf

    .line 260
    .line 261
    invoke-direct {v2, v3}, Lfyx;-><init>(I)V

    .line 262
    .line 263
    .line 264
    invoke-virtual {v0, v12, v2, v1}, Lorm;->d(Ljava/lang/Class;Lyah;Ljava/util/concurrent/Executor;)Lorm;

    .line 265
    .line 266
    .line 267
    move-result-object v0

    .line 268
    return-object v0
.end method

.method public final d()V
    .locals 0

    .line 1
    iget-object p0, p0, Ljad;->f:Ljaf;

    .line 2
    .line 3
    invoke-virtual {p0}, Ljaf;->c()V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final e()V
    .locals 0

    .line 1
    iget-object p0, p0, Ljad;->f:Ljaf;

    .line 2
    .line 3
    invoke-virtual {p0}, Ljaf;->d()V

    .line 4
    .line 5
    .line 6
    return-void
.end method
