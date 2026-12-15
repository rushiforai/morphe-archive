.class public final Ljff;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljfa;


# static fields
.field static final b:Lomh;

.field public static final synthetic e:I


# instance fields
.field public final c:Ljava/util/concurrent/Executor;

.field public final d:Ljava/util/concurrent/Executor;

.field private final f:Lrfj;

.field private final g:Lrfj;

.field private final h:Lqhw;

.field private final i:Landroid/content/Context;

.field private final j:Ljfc;

.field private k:Ljfa;

.field private l:Ljfa;

.field private m:Ljfa;

.field private n:Ljfa;

.field private o:Z


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    const-string v0, "enable_emoji_search_engine_debug_toast"

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    sput-object v0, Ljff;->b:Lomh;

    .line 9
    .line 10
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Ljfc;Lqhw;)V
    .locals 3

    .line 1
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    iget-object v0, v0, Lnqa;->b:Lycf;

    .line 6
    .line 7
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 8
    .line 9
    .line 10
    move-result-object v1

    .line 11
    iget-object v1, v1, Lnqa;->c:Lycf;

    .line 12
    .line 13
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 14
    .line 15
    .line 16
    const/4 v2, 0x0

    .line 17
    iput-boolean v2, p0, Ljff;->o:Z

    .line 18
    .line 19
    iput-object p1, p0, Ljff;->i:Landroid/content/Context;

    .line 20
    .line 21
    iput-object p2, p0, Ljff;->j:Ljfc;

    .line 22
    .line 23
    iput-object p3, p0, Ljff;->h:Lqhw;

    .line 24
    .line 25
    iput-object v0, p0, Ljff;->c:Ljava/util/concurrent/Executor;

    .line 26
    .line 27
    iput-object v1, p0, Ljff;->d:Ljava/util/concurrent/Executor;

    .line 28
    .line 29
    const/4 p1, 0x0

    .line 30
    iput-object p1, p0, Ljff;->l:Ljfa;

    .line 31
    .line 32
    iput-object p1, p0, Ljff;->m:Ljfa;

    .line 33
    .line 34
    iput-object p1, p0, Ljff;->n:Ljfa;

    .line 35
    .line 36
    sget-object p1, Lgoj;->e:Lomh;

    .line 37
    .line 38
    new-instance p2, Lrfj;

    .line 39
    .line 40
    const/4 p3, 0x1

    .line 41
    invoke-direct {p2, p1, p3}, Lrfj;-><init>(Lomh;I)V

    .line 42
    .line 43
    .line 44
    invoke-virtual {p2}, Lrfh;->j()V

    .line 45
    .line 46
    .line 47
    iput-object p2, p0, Ljff;->f:Lrfj;

    .line 48
    .line 49
    sget-object p1, Lgoj;->n:Lomh;

    .line 50
    .line 51
    new-instance p2, Lrfj;

    .line 52
    .line 53
    invoke-direct {p2, p1, p3}, Lrfj;-><init>(Lomh;I)V

    .line 54
    .line 55
    .line 56
    invoke-virtual {p2}, Lrfh;->j()V

    .line 57
    .line 58
    .line 59
    iput-object p2, p0, Ljff;->g:Lrfj;

    .line 60
    .line 61
    return-void
.end method

.method private final j(Z)Ljfa;
    .locals 7

    .line 1
    iget-object v0, p0, Ljff;->k:Ljfa;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    if-eqz p1, :cond_c

    .line 6
    .line 7
    :cond_0
    iget-object p1, p0, Ljff;->j:Ljfc;

    .line 8
    .line 9
    iget-object p1, p1, Ljfc;->b:Ljfd;

    .line 10
    .line 11
    invoke-virtual {p1}, Ljfd;->ordinal()I

    .line 12
    .line 13
    .line 14
    move-result p1

    .line 15
    const/4 v0, 0x1

    .line 16
    if-eqz p1, :cond_2

    .line 17
    .line 18
    if-ne p1, v0, :cond_1

    .line 19
    .line 20
    invoke-virtual {p0}, Ljff;->h()Ljfa;

    .line 21
    .line 22
    .line 23
    move-result-object v0

    .line 24
    goto/16 :goto_4

    .line 25
    .line 26
    :cond_1
    new-instance p0, Ljava/lang/RuntimeException;

    .line 27
    .line 28
    const/4 p1, 0x0

    .line 29
    invoke-direct {p0, p1, p1}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 30
    .line 31
    .line 32
    throw p0

    .line 33
    :cond_2
    iget-object p1, p0, Ljff;->g:Lrfj;

    .line 34
    .line 35
    invoke-virtual {p1}, Lrfj;->m()Z

    .line 36
    .line 37
    .line 38
    move-result p1

    .line 39
    if-eqz p1, :cond_4

    .line 40
    .line 41
    iget-object p1, p0, Ljff;->i:Landroid/content/Context;

    .line 42
    .line 43
    invoke-static {p1}, Ljev;->c(Landroid/content/Context;)Z

    .line 44
    .line 45
    .line 46
    move-result v1

    .line 47
    if-eqz v1, :cond_4

    .line 48
    .line 49
    invoke-static {}, Ljff;->m()Z

    .line 50
    .line 51
    .line 52
    move-result v1

    .line 53
    if-eqz v1, :cond_3

    .line 54
    .line 55
    new-instance v1, Ljfi;

    .line 56
    .line 57
    invoke-virtual {p0}, Ljff;->h()Ljfa;

    .line 58
    .line 59
    .line 60
    move-result-object v2

    .line 61
    invoke-direct {p0}, Ljff;->k()Ljfa;

    .line 62
    .line 63
    .line 64
    move-result-object v3

    .line 65
    iget-object v4, p0, Ljff;->c:Ljava/util/concurrent/Executor;

    .line 66
    .line 67
    invoke-direct {v1, p1, v2, v3, v4}, Ljfi;-><init>(Landroid/content/Context;Ljfa;Ljfa;Ljava/util/concurrent/Executor;)V

    .line 68
    .line 69
    .line 70
    invoke-static {v1}, Lj$/util/Optional;->of(Ljava/lang/Object;)Lj$/util/Optional;

    .line 71
    .line 72
    .line 73
    move-result-object p1

    .line 74
    goto :goto_0

    .line 75
    :cond_3
    invoke-direct {p0}, Ljff;->k()Ljfa;

    .line 76
    .line 77
    .line 78
    move-result-object p1

    .line 79
    invoke-static {p1}, Lj$/util/Optional;->of(Ljava/lang/Object;)Lj$/util/Optional;

    .line 80
    .line 81
    .line 82
    move-result-object p1

    .line 83
    goto :goto_0

    .line 84
    :cond_4
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    .line 85
    .line 86
    .line 87
    move-result-object p1

    .line 88
    :goto_0
    new-instance v1, Lici;

    .line 89
    .line 90
    const/4 v2, 0x2

    .line 91
    invoke-direct {v1, p0, v2}, Lici;-><init>(Ljava/lang/Object;I)V

    .line 92
    .line 93
    .line 94
    invoke-virtual {p1}, Lj$/util/Optional;->isPresent()Z

    .line 95
    .line 96
    .line 97
    move-result v3

    .line 98
    if-ne v0, v3, :cond_7

    .line 99
    .line 100
    invoke-virtual {p1}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 101
    .line 102
    .line 103
    move-result-object p1

    .line 104
    iget-object v1, v1, Lici;->a:Ljava/lang/Object;

    .line 105
    .line 106
    sget-object v3, Lgoj;->r:Lomh;

    .line 107
    .line 108
    invoke-interface {v3}, Lomh;->g()Ljava/lang/Object;

    .line 109
    .line 110
    .line 111
    move-result-object v3

    .line 112
    check-cast v3, Ljava/lang/Boolean;

    .line 113
    .line 114
    invoke-virtual {v3}, Ljava/lang/Boolean;->booleanValue()Z

    .line 115
    .line 116
    .line 117
    move-result v3

    .line 118
    if-eqz v3, :cond_6

    .line 119
    .line 120
    sget-object v3, Lgoj;->s:Lomh;

    .line 121
    .line 122
    invoke-interface {v3}, Lomh;->g()Ljava/lang/Object;

    .line 123
    .line 124
    .line 125
    move-result-object v3

    .line 126
    check-cast v3, Ljava/lang/Boolean;

    .line 127
    .line 128
    invoke-virtual {v3}, Ljava/lang/Boolean;->booleanValue()Z

    .line 129
    .line 130
    .line 131
    move-result v3

    .line 132
    if-eqz v3, :cond_5

    .line 133
    .line 134
    move-object v3, v1

    .line 135
    check-cast v3, Ljff;

    .line 136
    .line 137
    invoke-virtual {v3}, Ljff;->i()Lj$/util/Optional;

    .line 138
    .line 139
    .line 140
    move-result-object v4

    .line 141
    invoke-virtual {v4}, Lj$/util/Optional;->isPresent()Z

    .line 142
    .line 143
    .line 144
    move-result v5

    .line 145
    if-eqz v5, :cond_5

    .line 146
    .line 147
    new-instance v1, Ljft;

    .line 148
    .line 149
    new-instance v5, Ljft;

    .line 150
    .line 151
    invoke-virtual {v4}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 152
    .line 153
    .line 154
    move-result-object v4

    .line 155
    invoke-virtual {v3}, Ljff;->h()Ljfa;

    .line 156
    .line 157
    .line 158
    move-result-object v6

    .line 159
    iget-object v3, v3, Ljff;->d:Ljava/util/concurrent/Executor;

    .line 160
    .line 161
    invoke-direct {v5, v4, v6, v3}, Ljft;-><init>(Ljfa;Ljfa;Ljava/util/concurrent/Executor;)V

    .line 162
    .line 163
    .line 164
    invoke-direct {v1, p1, v5, v3}, Ljft;-><init>(Ljfa;Ljfa;Ljava/util/concurrent/Executor;)V

    .line 165
    .line 166
    .line 167
    move-object p1, v1

    .line 168
    goto :goto_1

    .line 169
    :cond_5
    new-instance v3, Ljft;

    .line 170
    .line 171
    check-cast v1, Ljff;

    .line 172
    .line 173
    invoke-virtual {v1}, Ljff;->h()Ljfa;

    .line 174
    .line 175
    .line 176
    move-result-object v4

    .line 177
    iget-object v1, v1, Ljff;->d:Ljava/util/concurrent/Executor;

    .line 178
    .line 179
    invoke-direct {v3, p1, v4, v1}, Ljft;-><init>(Ljfa;Ljfa;Ljava/util/concurrent/Executor;)V

    .line 180
    .line 181
    .line 182
    move-object p1, v3

    .line 183
    :cond_6
    :goto_1
    invoke-static {p1}, Lj$/util/Optional;->ofNullable(Ljava/lang/Object;)Lj$/util/Optional;

    .line 184
    .line 185
    .line 186
    move-result-object p1

    .line 187
    :cond_7
    new-instance v1, Ljfb;

    .line 188
    .line 189
    const/4 v3, 0x0

    .line 190
    invoke-direct {v1, p0, v3}, Ljfb;-><init>(Ljava/lang/Object;I)V

    .line 191
    .line 192
    .line 193
    invoke-virtual {p1}, Lj$/util/Optional;->isPresent()Z

    .line 194
    .line 195
    .line 196
    move-result v3

    .line 197
    if-eq v0, v3, :cond_b

    .line 198
    .line 199
    iget-object p1, v1, Ljfb;->a:Ljava/lang/Object;

    .line 200
    .line 201
    move-object v1, p1

    .line 202
    check-cast v1, Ljff;

    .line 203
    .line 204
    invoke-virtual {v1}, Ljff;->i()Lj$/util/Optional;

    .line 205
    .line 206
    .line 207
    move-result-object v1

    .line 208
    new-instance v3, Lici;

    .line 209
    .line 210
    const/4 v4, 0x3

    .line 211
    invoke-direct {v3, p1, v4}, Lici;-><init>(Ljava/lang/Object;I)V

    .line 212
    .line 213
    .line 214
    invoke-virtual {v1}, Lj$/util/Optional;->isPresent()Z

    .line 215
    .line 216
    .line 217
    move-result v4

    .line 218
    if-ne v0, v4, :cond_9

    .line 219
    .line 220
    invoke-virtual {v1}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 221
    .line 222
    .line 223
    move-result-object v1

    .line 224
    iget-object v3, v3, Lici;->a:Ljava/lang/Object;

    .line 225
    .line 226
    sget-object v4, Lgoj;->p:Lomh;

    .line 227
    .line 228
    invoke-interface {v4}, Lomh;->g()Ljava/lang/Object;

    .line 229
    .line 230
    .line 231
    move-result-object v4

    .line 232
    check-cast v4, Ljava/lang/Boolean;

    .line 233
    .line 234
    invoke-virtual {v4}, Ljava/lang/Boolean;->booleanValue()Z

    .line 235
    .line 236
    .line 237
    move-result v4

    .line 238
    if-eqz v4, :cond_8

    .line 239
    .line 240
    new-instance v4, Ljft;

    .line 241
    .line 242
    check-cast v3, Ljff;

    .line 243
    .line 244
    invoke-virtual {v3}, Ljff;->h()Ljfa;

    .line 245
    .line 246
    .line 247
    move-result-object v5

    .line 248
    iget-object v3, v3, Ljff;->d:Ljava/util/concurrent/Executor;

    .line 249
    .line 250
    invoke-direct {v4, v1, v5, v3}, Ljft;-><init>(Ljfa;Ljfa;Ljava/util/concurrent/Executor;)V

    .line 251
    .line 252
    .line 253
    move-object v1, v4

    .line 254
    :cond_8
    invoke-static {v1}, Lj$/util/Optional;->ofNullable(Ljava/lang/Object;)Lj$/util/Optional;

    .line 255
    .line 256
    .line 257
    move-result-object v1

    .line 258
    :cond_9
    new-instance v3, Ljfb;

    .line 259
    .line 260
    invoke-direct {v3, p1, v2}, Ljfb;-><init>(Ljava/lang/Object;I)V

    .line 261
    .line 262
    .line 263
    invoke-virtual {v1}, Lj$/util/Optional;->isPresent()Z

    .line 264
    .line 265
    .line 266
    move-result p1

    .line 267
    if-eq v0, p1, :cond_a

    .line 268
    .line 269
    iget-object p1, v3, Ljfb;->a:Ljava/lang/Object;

    .line 270
    .line 271
    check-cast p1, Ljff;

    .line 272
    .line 273
    invoke-virtual {p1}, Ljff;->h()Ljfa;

    .line 274
    .line 275
    .line 276
    move-result-object p1

    .line 277
    goto :goto_2

    .line 278
    :cond_a
    invoke-virtual {v1}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 279
    .line 280
    .line 281
    move-result-object p1

    .line 282
    :goto_2
    check-cast p1, Ljfa;

    .line 283
    .line 284
    goto :goto_3

    .line 285
    :cond_b
    invoke-virtual {p1}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 286
    .line 287
    .line 288
    move-result-object p1

    .line 289
    :goto_3
    move-object v0, p1

    .line 290
    check-cast v0, Ljfa;

    .line 291
    .line 292
    :cond_c
    :goto_4
    iget-object p1, p0, Ljff;->k:Ljfa;

    .line 293
    .line 294
    if-eq v0, p1, :cond_f

    .line 295
    .line 296
    iget-boolean p1, p0, Ljff;->o:Z

    .line 297
    .line 298
    if-eqz p1, :cond_d

    .line 299
    .line 300
    iget-object p1, p0, Ljff;->i:Landroid/content/Context;

    .line 301
    .line 302
    invoke-interface {v0, p1}, Ljfa;->d(Landroid/content/Context;)V

    .line 303
    .line 304
    .line 305
    :cond_d
    iget-object p1, p0, Ljff;->k:Ljfa;

    .line 306
    .line 307
    if-eqz p1, :cond_e

    .line 308
    .line 309
    invoke-interface {p1}, Ljfa;->e()V

    .line 310
    .line 311
    .line 312
    :cond_e
    iput-object v0, p0, Ljff;->k:Ljfa;

    .line 313
    .line 314
    :cond_f
    return-object v0
.end method

.method private final k()Ljfa;
    .locals 4

    .line 1
    iget-object v0, p0, Ljff;->n:Ljfa;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    iget-object v0, p0, Ljff;->i:Landroid/content/Context;

    .line 6
    .line 7
    iget-object v1, p0, Ljff;->h:Lqhw;

    .line 8
    .line 9
    new-instance v2, Ljfe;

    .line 10
    .line 11
    new-instance v3, Ljfg;

    .line 12
    .line 13
    invoke-direct {v3, v0, v1}, Ljfg;-><init>(Landroid/content/Context;Lqhw;)V

    .line 14
    .line 15
    .line 16
    invoke-direct {v2, v3}, Ljfe;-><init>(Ljfa;)V

    .line 17
    .line 18
    .line 19
    iput-object v2, p0, Ljff;->n:Ljfa;

    .line 20
    .line 21
    :cond_0
    iget-object p0, p0, Ljff;->n:Ljfa;

    .line 22
    .line 23
    return-object p0
.end method

.method private final l()Ljfa;
    .locals 4

    .line 1
    iget-object v0, p0, Ljff;->m:Ljfa;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    iget-object v0, p0, Ljff;->i:Landroid/content/Context;

    .line 6
    .line 7
    iget-object v1, p0, Ljff;->h:Lqhw;

    .line 8
    .line 9
    new-instance v2, Ljfe;

    .line 10
    .line 11
    new-instance v3, Ljfs;

    .line 12
    .line 13
    invoke-direct {v3, v0, v1}, Ljfs;-><init>(Landroid/content/Context;Lqhw;)V

    .line 14
    .line 15
    .line 16
    invoke-direct {v2, v3}, Ljfe;-><init>(Ljfa;)V

    .line 17
    .line 18
    .line 19
    iput-object v2, p0, Ljff;->m:Ljfa;

    .line 20
    .line 21
    :cond_0
    iget-object p0, p0, Ljff;->m:Ljfa;

    .line 22
    .line 23
    return-object p0
.end method

.method private static m()Z
    .locals 1

    .line 1
    sget-object v0, Lgoj;->f:Lomh;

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
    return v0
.end method


# virtual methods
.method public final a()Lgmj;
    .locals 1

    .line 1
    const/4 v0, 0x1

    .line 2
    invoke-direct {p0, v0}, Ljff;->j(Z)Ljfa;

    .line 3
    .line 4
    .line 5
    move-result-object p0

    .line 6
    invoke-interface {p0}, Ljfa;->a()Lgmj;

    .line 7
    .line 8
    .line 9
    move-result-object p0

    .line 10
    return-object p0
.end method

.method public final b(Landroid/content/Context;Ljava/util/List;Ljex;)Lorm;
    .locals 6

    .line 1
    iget-object v0, p0, Ljff;->k:Ljfa;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-boolean v1, p0, Ljff;->o:Z

    .line 6
    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    invoke-interface {v0, p1, p2, p3}, Ljfa;->b(Landroid/content/Context;Ljava/util/List;Ljex;)Lorm;

    .line 10
    .line 11
    .line 12
    move-result-object p2

    .line 13
    new-instance v0, Lfnx;

    .line 14
    .line 15
    const/16 v4, 0x10

    .line 16
    .line 17
    const/4 v5, 0x0

    .line 18
    move-object v1, p0

    .line 19
    move-object v2, p1

    .line 20
    move-object v3, p3

    .line 21
    invoke-direct/range {v0 .. v5}, Lfnx;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[S)V

    .line 22
    .line 23
    .line 24
    iget-object p0, v1, Ljff;->c:Ljava/util/concurrent/Executor;

    .line 25
    .line 26
    invoke-virtual {p2, v0, p0}, Lorm;->t(Lyah;Ljava/util/concurrent/Executor;)Lorm;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    goto :goto_0

    .line 31
    :cond_0
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 32
    .line 33
    const-string p1, "No active emoji search engine to search emojis."

    .line 34
    .line 35
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 36
    .line 37
    .line 38
    invoke-static {p0}, Lorm;->k(Ljava/lang/Throwable;)Lorm;

    .line 39
    .line 40
    .line 41
    move-result-object p0

    .line 42
    :goto_0
    return-object p0
.end method

.method public final c()Lj$/time/Duration;
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    invoke-direct {p0, v0}, Ljff;->j(Z)Ljfa;

    .line 3
    .line 4
    .line 5
    move-result-object p0

    .line 6
    invoke-interface {p0}, Ljfa;->c()Lj$/time/Duration;

    .line 7
    .line 8
    .line 9
    move-result-object p0

    .line 10
    return-object p0
.end method

.method public final d(Landroid/content/Context;)V
    .locals 2

    .line 1
    const/4 v0, 0x1

    .line 2
    invoke-direct {p0, v0}, Ljff;->j(Z)Ljfa;

    .line 3
    .line 4
    .line 5
    move-result-object v1

    .line 6
    invoke-interface {v1, p1}, Ljfa;->d(Landroid/content/Context;)V

    .line 7
    .line 8
    .line 9
    iput-boolean v0, p0, Ljff;->o:Z

    .line 10
    .line 11
    return-void
.end method

.method public final e()V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-boolean v0, p0, Ljff;->o:Z

    .line 3
    .line 4
    iget-object v0, p0, Ljff;->k:Ljfa;

    .line 5
    .line 6
    if-eqz v0, :cond_0

    .line 7
    .line 8
    invoke-interface {v0}, Ljfa;->e()V

    .line 9
    .line 10
    .line 11
    :cond_0
    const/4 v0, 0x0

    .line 12
    iput-object v0, p0, Ljff;->k:Ljfa;

    .line 13
    .line 14
    return-void
.end method

.method public final f()Z
    .locals 1

    .line 1
    const/4 v0, 0x1

    .line 2
    invoke-direct {p0, v0}, Ljff;->j(Z)Ljfa;

    .line 3
    .line 4
    .line 5
    move-result-object p0

    .line 6
    invoke-interface {p0}, Ljfa;->f()Z

    .line 7
    .line 8
    .line 9
    move-result p0

    .line 10
    return p0
.end method

.method public final g()Z
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    invoke-direct {p0, v0}, Ljff;->j(Z)Ljfa;

    .line 3
    .line 4
    .line 5
    move-result-object p0

    .line 6
    invoke-interface {p0}, Ljfa;->g()Z

    .line 7
    .line 8
    .line 9
    move-result p0

    .line 10
    return p0
.end method

.method public final h()Ljfa;
    .locals 3

    .line 1
    iget-object v0, p0, Ljff;->l:Ljfa;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    iget-object v0, p0, Ljff;->i:Landroid/content/Context;

    .line 6
    .line 7
    new-instance v1, Ljfe;

    .line 8
    .line 9
    new-instance v2, Ljfk;

    .line 10
    .line 11
    invoke-direct {v2, v0}, Ljfk;-><init>(Landroid/content/Context;)V

    .line 12
    .line 13
    .line 14
    invoke-direct {v1, v2}, Ljfe;-><init>(Ljfa;)V

    .line 15
    .line 16
    .line 17
    iput-object v1, p0, Ljff;->l:Ljfa;

    .line 18
    .line 19
    :cond_0
    iget-object p0, p0, Ljff;->l:Ljfa;

    .line 20
    .line 21
    return-object p0
.end method

.method public final i()Lj$/util/Optional;
    .locals 4

    .line 1
    iget-object v0, p0, Ljff;->f:Lrfj;

    .line 2
    .line 3
    invoke-virtual {v0}, Lrfj;->m()Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-eqz v0, :cond_1

    .line 8
    .line 9
    iget-object v0, p0, Ljff;->i:Landroid/content/Context;

    .line 10
    .line 11
    invoke-static {v0}, Ljfs;->i(Landroid/content/Context;)Z

    .line 12
    .line 13
    .line 14
    move-result v1

    .line 15
    if-eqz v1, :cond_1

    .line 16
    .line 17
    invoke-static {}, Ljff;->m()Z

    .line 18
    .line 19
    .line 20
    move-result v1

    .line 21
    if-eqz v1, :cond_0

    .line 22
    .line 23
    new-instance v1, Ljfi;

    .line 24
    .line 25
    invoke-virtual {p0}, Ljff;->h()Ljfa;

    .line 26
    .line 27
    .line 28
    move-result-object v2

    .line 29
    invoke-direct {p0}, Ljff;->l()Ljfa;

    .line 30
    .line 31
    .line 32
    move-result-object v3

    .line 33
    iget-object p0, p0, Ljff;->c:Ljava/util/concurrent/Executor;

    .line 34
    .line 35
    invoke-direct {v1, v0, v2, v3, p0}, Ljfi;-><init>(Landroid/content/Context;Ljfa;Ljfa;Ljava/util/concurrent/Executor;)V

    .line 36
    .line 37
    .line 38
    invoke-static {v1}, Lj$/util/Optional;->of(Ljava/lang/Object;)Lj$/util/Optional;

    .line 39
    .line 40
    .line 41
    move-result-object p0

    .line 42
    goto :goto_0

    .line 43
    :cond_0
    invoke-direct {p0}, Ljff;->l()Ljfa;

    .line 44
    .line 45
    .line 46
    move-result-object p0

    .line 47
    invoke-static {p0}, Lj$/util/Optional;->of(Ljava/lang/Object;)Lj$/util/Optional;

    .line 48
    .line 49
    .line 50
    move-result-object p0

    .line 51
    goto :goto_0

    .line 52
    :cond_1
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    .line 53
    .line 54
    .line 55
    move-result-object p0

    .line 56
    :goto_0
    return-object p0
.end method
