.class public final Ljzn;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lomj;


# static fields
.field public static final a:Lxhg;

.field public static volatile b:Ljzn;


# instance fields
.field public volatile c:Z

.field public final d:Ljava/lang/Object;

.field public volatile e:Lskw;

.field public final f:Lphm;

.field public final g:Ljzq;

.field public final h:Ljava/util/concurrent/ScheduledExecutorService;

.field public final i:Ljava/util/concurrent/atomic/AtomicLong;

.field public final j:Ljava/util/concurrent/atomic/AtomicBoolean;

.field public final k:Ljava/util/concurrent/atomic/AtomicBoolean;

.field public final l:Ljava/util/concurrent/atomic/AtomicBoolean;

.field public m:Lqpd;

.field public volatile n:Lycb;

.field private final o:Lj$/util/concurrent/ConcurrentHashMap;

.field private volatile p:Lxaf;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/spellchecker/superpacks/SpellCheckerDataManager"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Ljzn;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method private constructor <init>(Landroid/content/Context;Ljava/util/concurrent/ScheduledExecutorService;)V
    .locals 5

    .line 1
    invoke-static {p1}, Ljzq;->a(Landroid/content/Context;)Ljzq;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 6
    .line 7
    .line 8
    const/4 v1, 0x0

    .line 9
    iput-boolean v1, p0, Ljzn;->c:Z

    .line 10
    .line 11
    new-instance v2, Ljava/lang/Object;

    .line 12
    .line 13
    invoke-direct {v2}, Ljava/lang/Object;-><init>()V

    .line 14
    .line 15
    .line 16
    iput-object v2, p0, Ljzn;->d:Ljava/lang/Object;

    .line 17
    .line 18
    new-instance v2, Lj$/util/concurrent/ConcurrentHashMap;

    .line 19
    .line 20
    invoke-direct {v2}, Lj$/util/concurrent/ConcurrentHashMap;-><init>()V

    .line 21
    .line 22
    .line 23
    iput-object v2, p0, Ljzn;->o:Lj$/util/concurrent/ConcurrentHashMap;

    .line 24
    .line 25
    sget-object v2, Lxej;->a:Lxej;

    .line 26
    .line 27
    iput-object v2, p0, Ljzn;->p:Lxaf;

    .line 28
    .line 29
    new-instance v2, Ljzk;

    .line 30
    .line 31
    invoke-direct {v2, p0}, Ljzk;-><init>(Ljzn;)V

    .line 32
    .line 33
    .line 34
    iput-object v2, p0, Ljzn;->f:Lphm;

    .line 35
    .line 36
    new-instance v2, Ljava/util/concurrent/atomic/AtomicLong;

    .line 37
    .line 38
    const-wide/16 v3, 0x0

    .line 39
    .line 40
    invoke-direct {v2, v3, v4}, Ljava/util/concurrent/atomic/AtomicLong;-><init>(J)V

    .line 41
    .line 42
    .line 43
    iput-object v2, p0, Ljzn;->i:Ljava/util/concurrent/atomic/AtomicLong;

    .line 44
    .line 45
    new-instance v2, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 46
    .line 47
    const/4 v3, 0x1

    .line 48
    invoke-direct {v2, v3}, Ljava/util/concurrent/atomic/AtomicBoolean;-><init>(Z)V

    .line 49
    .line 50
    .line 51
    iput-object v2, p0, Ljzn;->j:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 52
    .line 53
    new-instance v2, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 54
    .line 55
    invoke-direct {v2, v3}, Ljava/util/concurrent/atomic/AtomicBoolean;-><init>(Z)V

    .line 56
    .line 57
    .line 58
    iput-object v2, p0, Ljzn;->k:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 59
    .line 60
    new-instance v2, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 61
    .line 62
    invoke-direct {v2, v1}, Ljava/util/concurrent/atomic/AtomicBoolean;-><init>(Z)V

    .line 63
    .line 64
    .line 65
    iput-object v2, p0, Ljzn;->l:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 66
    .line 67
    sget-object v1, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 68
    .line 69
    invoke-static {v1}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 70
    .line 71
    .line 72
    move-result-object v1

    .line 73
    iput-object v1, p0, Ljzn;->n:Lycb;

    .line 74
    .line 75
    invoke-virtual {p1}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 76
    .line 77
    .line 78
    iput-object p2, p0, Ljzn;->h:Ljava/util/concurrent/ScheduledExecutorService;

    .line 79
    .line 80
    iput-object v0, p0, Ljzn;->g:Ljzq;

    .line 81
    .line 82
    return-void
.end method

.method public static b(Landroid/content/Context;)Ljzn;
    .locals 3

    .line 1
    sget-object v0, Ljzn;->b:Ljzn;

    .line 2
    .line 3
    if-nez v0, :cond_1

    .line 4
    .line 5
    const-class v0, Ljzn;

    .line 6
    .line 7
    monitor-enter v0

    .line 8
    :try_start_0
    sget-object v1, Ljzn;->b:Ljzn;

    .line 9
    .line 10
    if-nez v1, :cond_0

    .line 11
    .line 12
    new-instance v1, Ljzn;

    .line 13
    .line 14
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 15
    .line 16
    .line 17
    move-result-object v2

    .line 18
    iget-object v2, v2, Lnqa;->d:Lycf;

    .line 19
    .line 20
    invoke-direct {v1, p0, v2}, Ljzn;-><init>(Landroid/content/Context;Ljava/util/concurrent/ScheduledExecutorService;)V

    .line 21
    .line 22
    .line 23
    sput-object v1, Ljzn;->b:Ljzn;

    .line 24
    .line 25
    :cond_0
    monitor-exit v0

    .line 26
    goto :goto_1

    .line 27
    :goto_0
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 28
    throw p0

    .line 29
    :catchall_0
    move-exception p0

    .line 30
    goto :goto_0

    .line 31
    :cond_1
    :goto_1
    sget-object p0, Ljzn;->b:Ljzn;

    .line 32
    .line 33
    return-object p0
.end method

.method private final f()V
    .locals 8

    .line 1
    iget-object v0, p0, Ljzn;->n:Lycb;

    .line 2
    .line 3
    invoke-interface {v0}, Lycb;->isDone()Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-eqz v0, :cond_7

    .line 8
    .line 9
    iget-object v0, p0, Ljzn;->p:Lxaf;

    .line 10
    .line 11
    invoke-virtual {v0}, Lxaf;->isEmpty()Z

    .line 12
    .line 13
    .line 14
    move-result v0

    .line 15
    if-nez v0, :cond_7

    .line 16
    .line 17
    iget-object v0, p0, Ljzn;->i:Ljava/util/concurrent/atomic/AtomicLong;

    .line 18
    .line 19
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicLong;->get()J

    .line 20
    .line 21
    .line 22
    move-result-wide v0

    .line 23
    const-wide/32 v2, 0x493e0

    .line 24
    .line 25
    .line 26
    add-long/2addr v0, v2

    .line 27
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 28
    .line 29
    .line 30
    move-result-object v2

    .line 31
    invoke-virtual {v2}, Lj$/time/Instant;->toEpochMilli()J

    .line 32
    .line 33
    .line 34
    move-result-wide v2

    .line 35
    cmp-long v0, v0, v2

    .line 36
    .line 37
    if-gtz v0, :cond_7

    .line 38
    .line 39
    iget-object v0, p0, Ljzn;->k:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 40
    .line 41
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 42
    .line 43
    .line 44
    move-result v0

    .line 45
    const/4 v1, 0x0

    .line 46
    if-nez v0, :cond_2

    .line 47
    .line 48
    iget-object v0, p0, Ljzn;->l:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 49
    .line 50
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 51
    .line 52
    .line 53
    move-result v0

    .line 54
    if-nez v0, :cond_2

    .line 55
    .line 56
    iget-object v0, p0, Ljzn;->j:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 57
    .line 58
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 59
    .line 60
    .line 61
    move-result v0

    .line 62
    if-eqz v0, :cond_7

    .line 63
    .line 64
    iget-object v0, p0, Ljzn;->p:Lxaf;

    .line 65
    .line 66
    invoke-virtual {v0}, Lxaf;->k()Lxfo;

    .line 67
    .line 68
    .line 69
    move-result-object v0

    .line 70
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 71
    .line 72
    .line 73
    move-result v2

    .line 74
    if-eqz v2, :cond_7

    .line 75
    .line 76
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 77
    .line 78
    .line 79
    move-result-object v2

    .line 80
    check-cast v2, Lskw;

    .line 81
    .line 82
    invoke-static {}, Ljzi;->values()[Ljzi;

    .line 83
    .line 84
    .line 85
    move-result-object v3

    .line 86
    array-length v4, v3

    .line 87
    move v5, v1

    .line 88
    :goto_1
    if-ge v5, v4, :cond_1

    .line 89
    .line 90
    aget-object v6, v3, v5

    .line 91
    .line 92
    invoke-static {v6}, Lkvl;->M(Ljzi;)Z

    .line 93
    .line 94
    .line 95
    move-result v7

    .line 96
    if-eqz v7, :cond_0

    .line 97
    .line 98
    invoke-direct {p0, v2, v6}, Ljzn;->g(Lskw;Ljzi;)Ljzl;

    .line 99
    .line 100
    .line 101
    move-result-object v6

    .line 102
    if-eqz v6, :cond_2

    .line 103
    .line 104
    :cond_0
    add-int/lit8 v5, v5, 0x1

    .line 105
    .line 106
    goto :goto_1

    .line 107
    :cond_1
    goto :goto_0

    .line 108
    :cond_2
    iget-object v0, p0, Ljzn;->g:Ljzq;

    .line 109
    .line 110
    iget-object v2, p0, Ljzn;->p:Lxaf;

    .line 111
    .line 112
    invoke-static {}, Lrji;->c()Z

    .line 113
    .line 114
    .line 115
    move-result v3

    .line 116
    const/4 v4, 0x1

    .line 117
    if-nez v3, :cond_3

    .line 118
    .line 119
    sget-object v0, Ljzq;->a:Lxhg;

    .line 120
    .line 121
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 122
    .line 123
    .line 124
    move-result-object v0

    .line 125
    check-cast v0, Lxhd;

    .line 126
    .line 127
    const/16 v2, 0x77

    .line 128
    .line 129
    const-string v3, "SpellCheckerSuperpacksManager.java"

    .line 130
    .line 131
    const-string v5, "com/google/android/apps/inputmethod/libs/spellchecker/superpacks/SpellCheckerSuperpacksManager"

    .line 132
    .line 133
    const-string v6, "sync"

    .line 134
    .line 135
    invoke-interface {v0, v5, v6, v2, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 136
    .line 137
    .line 138
    move-result-object v0

    .line 139
    check-cast v0, Lxhd;

    .line 140
    .line 141
    const-string v2, "Failed to sync due to network disconnected."

    .line 142
    .line 143
    invoke-interface {v0, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 144
    .line 145
    .line 146
    invoke-static {}, Lxku;->ag()Lycb;

    .line 147
    .line 148
    .line 149
    move-result-object v0

    .line 150
    goto/16 :goto_4

    .line 151
    .line 152
    :cond_3
    iget-boolean v3, v0, Ljzq;->f:Z

    .line 153
    .line 154
    if-nez v3, :cond_4

    .line 155
    .line 156
    invoke-virtual {v0}, Ljzq;->b()V

    .line 157
    .line 158
    .line 159
    :cond_4
    sget-object v3, Ljyp;->d:Lomh;

    .line 160
    .line 161
    invoke-interface {v3}, Lomh;->g()Ljava/lang/Object;

    .line 162
    .line 163
    .line 164
    move-result-object v3

    .line 165
    check-cast v3, Ljava/lang/String;

    .line 166
    .line 167
    sget-object v5, Ljzq;->b:Ljava/util/regex/Pattern;

    .line 168
    .line 169
    invoke-virtual {v5, v3}, Ljava/util/regex/Pattern;->matcher(Ljava/lang/CharSequence;)Ljava/util/regex/Matcher;

    .line 170
    .line 171
    .line 172
    move-result-object v5

    .line 173
    invoke-virtual {v5}, Ljava/util/regex/Matcher;->find()Z

    .line 174
    .line 175
    .line 176
    move-result v6

    .line 177
    if-eqz v6, :cond_5

    .line 178
    .line 179
    new-instance v6, Ljzp;

    .line 180
    .line 181
    invoke-virtual {v5, v4}, Ljava/util/regex/Matcher;->group(I)Ljava/lang/String;

    .line 182
    .line 183
    .line 184
    move-result-object v5

    .line 185
    invoke-static {v5}, Ljava/lang/Integer;->parseInt(Ljava/lang/String;)I

    .line 186
    .line 187
    .line 188
    move-result v5

    .line 189
    invoke-direct {v6, v3, v5}, Ljzp;-><init>(Ljava/lang/String;I)V

    .line 190
    .line 191
    .line 192
    goto :goto_2

    .line 193
    :cond_5
    new-instance v6, Ljzp;

    .line 194
    .line 195
    invoke-direct {v6, v3, v1}, Ljzp;-><init>(Ljava/lang/String;I)V

    .line 196
    .line 197
    .line 198
    :goto_2
    iget-object v3, v6, Ljzp;->a:Ljava/lang/String;

    .line 199
    .line 200
    invoke-static {v3}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 201
    .line 202
    .line 203
    move-result v5

    .line 204
    if-nez v5, :cond_6

    .line 205
    .line 206
    iget v5, v6, Ljzp;->b:I

    .line 207
    .line 208
    if-eqz v5, :cond_6

    .line 209
    .line 210
    invoke-static {}, Lukh;->j()Lukg;

    .line 211
    .line 212
    .line 213
    move-result-object v6

    .line 214
    iput-object v3, v6, Lukg;->a:Ljava/lang/String;

    .line 215
    .line 216
    const/4 v3, 0x2

    .line 217
    invoke-virtual {v6, v3}, Lukg;->g(I)V

    .line 218
    .line 219
    .line 220
    invoke-virtual {v6, v3}, Lukg;->d(I)V

    .line 221
    .line 222
    .line 223
    invoke-virtual {v6}, Lukg;->a()Lukh;

    .line 224
    .line 225
    .line 226
    move-result-object v3

    .line 227
    iget-object v6, v0, Ljzq;->d:Lfza;

    .line 228
    .line 229
    iget-object v7, v0, Ljzq;->c:Ljava/lang/String;

    .line 230
    .line 231
    invoke-interface {v6, v7, v5, v3}, Lfza;->i(Ljava/lang/String;ILukh;)Lycb;

    .line 232
    .line 233
    .line 234
    move-result-object v3

    .line 235
    goto :goto_3

    .line 236
    :cond_6
    invoke-static {}, Lxku;->ag()Lycb;

    .line 237
    .line 238
    .line 239
    move-result-object v3

    .line 240
    :goto_3
    sget-object v5, Lukc;->a:Lukc;

    .line 241
    .line 242
    new-instance v5, Labyt;

    .line 243
    .line 244
    invoke-direct {v5}, Ljava/lang/Object;-><init>()V

    .line 245
    .line 246
    .line 247
    const-string v6, "language_tags"

    .line 248
    .line 249
    invoke-virtual {v5, v6, v2}, Labyt;->h(Ljava/lang/String;Ljava/lang/Object;)V

    .line 250
    .line 251
    .line 252
    invoke-virtual {v5}, Labyt;->e()Lukc;

    .line 253
    .line 254
    .line 255
    move-result-object v2

    .line 256
    invoke-static {v3}, Lybv;->v(Lycb;)Lybv;

    .line 257
    .line 258
    .line 259
    move-result-object v3

    .line 260
    new-instance v5, Livy;

    .line 261
    .line 262
    const/16 v6, 0xc

    .line 263
    .line 264
    invoke-direct {v5, v0, v2, v6}, Livy;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 265
    .line 266
    .line 267
    iget-object v2, v0, Ljzq;->e:Ljava/util/concurrent/ExecutorService;

    .line 268
    .line 269
    invoke-virtual {v3, v5, v2}, Lybv;->x(Lyah;Ljava/util/concurrent/Executor;)Lybv;

    .line 270
    .line 271
    .line 272
    move-result-object v3

    .line 273
    new-instance v5, Lied;

    .line 274
    .line 275
    const/16 v6, 0x11

    .line 276
    .line 277
    invoke-direct {v5, v0, v6}, Lied;-><init>(Ljava/lang/Object;I)V

    .line 278
    .line 279
    .line 280
    invoke-virtual {v3, v5, v2}, Lybv;->x(Lyah;Ljava/util/concurrent/Executor;)Lybv;

    .line 281
    .line 282
    .line 283
    move-result-object v0

    .line 284
    :goto_4
    invoke-static {v0}, Lybv;->v(Lycb;)Lybv;

    .line 285
    .line 286
    .line 287
    move-result-object v0

    .line 288
    new-instance v2, Ljzj;

    .line 289
    .line 290
    invoke-direct {v2, p0, v4}, Ljzj;-><init>(Ljava/lang/Object;I)V

    .line 291
    .line 292
    .line 293
    iget-object v3, p0, Ljzn;->h:Ljava/util/concurrent/ScheduledExecutorService;

    .line 294
    .line 295
    invoke-virtual {v0, v2, v3}, Lybv;->w(Lwqz;Ljava/util/concurrent/Executor;)Lybv;

    .line 296
    .line 297
    .line 298
    move-result-object v0

    .line 299
    new-instance v2, Ljzj;

    .line 300
    .line 301
    invoke-direct {v2, p0, v1}, Ljzj;-><init>(Ljava/lang/Object;I)V

    .line 302
    .line 303
    .line 304
    sget-object v1, Lyav;->a:Lyav;

    .line 305
    .line 306
    const-class v3, Ljava/lang/Throwable;

    .line 307
    .line 308
    invoke-virtual {v0, v3, v2, v1}, Lybv;->t(Ljava/lang/Class;Lwqz;Ljava/util/concurrent/Executor;)Lybv;

    .line 309
    .line 310
    .line 311
    move-result-object v0

    .line 312
    iput-object v0, p0, Ljzn;->n:Lycb;

    .line 313
    .line 314
    :cond_7
    return-void
.end method

.method private final g(Lskw;Ljzi;)Ljzl;
    .locals 4

    .line 1
    new-instance v0, Ljzm;

    .line 2
    .line 3
    invoke-direct {v0, p1, p2}, Ljzm;-><init>(Lskw;Ljzi;)V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Ljzn;->o:Lj$/util/concurrent/ConcurrentHashMap;

    .line 7
    .line 8
    invoke-virtual {p0, v0}, Lj$/util/concurrent/ConcurrentHashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 9
    .line 10
    .line 11
    move-result-object v0

    .line 12
    check-cast v0, Ljzl;

    .line 13
    .line 14
    if-nez v0, :cond_3

    .line 15
    .line 16
    invoke-static {p2}, Lkvl;->N(Ljzi;)I

    .line 17
    .line 18
    .line 19
    move-result v1

    .line 20
    const/4 v2, 0x2

    .line 21
    if-eq v1, v2, :cond_3

    .line 22
    .line 23
    sget-object v0, Lskw;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 24
    .line 25
    new-instance v1, Lsku;

    .line 26
    .line 27
    invoke-direct {v1, p1}, Lsku;-><init>(Lskw;)V

    .line 28
    .line 29
    .line 30
    :goto_0
    invoke-virtual {v1}, Lsku;->a()Lskw;

    .line 31
    .line 32
    .line 33
    move-result-object p1

    .line 34
    const/4 v0, 0x1

    .line 35
    new-array v0, v0, [Lskw;

    .line 36
    .line 37
    const/4 v2, 0x0

    .line 38
    aput-object p1, v0, v2

    .line 39
    .line 40
    invoke-static {v0}, Ljava/util/Arrays;->asList([Ljava/lang/Object;)Ljava/util/List;

    .line 41
    .line 42
    .line 43
    move-result-object p1

    .line 44
    invoke-virtual {p0}, Lj$/util/concurrent/ConcurrentHashMap;->keySet()Ljava/util/Set;

    .line 45
    .line 46
    .line 47
    move-result-object v0

    .line 48
    invoke-interface {v0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 49
    .line 50
    .line 51
    move-result-object v0

    .line 52
    :goto_1
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 53
    .line 54
    .line 55
    move-result v2

    .line 56
    if-eqz v2, :cond_1

    .line 57
    .line 58
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 59
    .line 60
    .line 61
    move-result-object v2

    .line 62
    check-cast v2, Ljzm;

    .line 63
    .line 64
    iget-object v3, v2, Ljzm;->b:Ljzi;

    .line 65
    .line 66
    if-ne v3, p2, :cond_0

    .line 67
    .line 68
    iget-object v3, v2, Ljzm;->a:Lskw;

    .line 69
    .line 70
    invoke-virtual {v3, p1}, Lskw;->i(Ljava/util/Collection;)Lskw;

    .line 71
    .line 72
    .line 73
    move-result-object v3

    .line 74
    if-eqz v3, :cond_0

    .line 75
    .line 76
    invoke-virtual {p0, v2}, Lj$/util/concurrent/ConcurrentHashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 77
    .line 78
    .line 79
    move-result-object v2

    .line 80
    check-cast v2, Ljzl;

    .line 81
    .line 82
    if-eqz v2, :cond_0

    .line 83
    .line 84
    move-object v0, v2

    .line 85
    goto :goto_2

    .line 86
    :cond_0
    goto :goto_1

    .line 87
    :cond_1
    invoke-virtual {v1}, Lsku;->e()Z

    .line 88
    .line 89
    .line 90
    move-result p1

    .line 91
    if-nez p1, :cond_2

    .line 92
    .line 93
    const/4 v0, 0x0

    .line 94
    goto :goto_2

    .line 95
    :cond_2
    goto :goto_0

    .line 96
    :cond_3
    :goto_2
    return-object v0
.end method


# virtual methods
.method public final c()V
    .locals 5

    .line 1
    new-instance v0, Lxad;

    .line 2
    .line 3
    invoke-direct {v0}, Lxad;-><init>()V

    .line 4
    .line 5
    .line 6
    invoke-static {}, Lphn;->a()Lwyx;

    .line 7
    .line 8
    .line 9
    move-result-object v1

    .line 10
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 11
    .line 12
    .line 13
    move-result v2

    .line 14
    const/4 v3, 0x0

    .line 15
    :goto_0
    if-ge v3, v2, :cond_0

    .line 16
    .line 17
    invoke-interface {v1, v3}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 18
    .line 19
    .line 20
    move-result-object v4

    .line 21
    check-cast v4, Lpho;

    .line 22
    .line 23
    invoke-interface {v4}, Lpho;->i()Lskw;

    .line 24
    .line 25
    .line 26
    move-result-object v4

    .line 27
    invoke-virtual {v0, v4}, Lxad;->h(Ljava/lang/Object;)V

    .line 28
    .line 29
    .line 30
    add-int/lit8 v3, v3, 0x1

    .line 31
    .line 32
    goto :goto_0

    .line 33
    :cond_0
    iget-object v1, p0, Ljzn;->e:Lskw;

    .line 34
    .line 35
    if-eqz v1, :cond_1

    .line 36
    .line 37
    iget-object v1, p0, Ljzn;->e:Lskw;

    .line 38
    .line 39
    invoke-virtual {v0, v1}, Lxad;->h(Ljava/lang/Object;)V

    .line 40
    .line 41
    .line 42
    :cond_1
    invoke-virtual {v0}, Lxad;->g()Lxaf;

    .line 43
    .line 44
    .line 45
    move-result-object v0

    .line 46
    iget-object v1, p0, Ljzn;->p:Lxaf;

    .line 47
    .line 48
    invoke-virtual {v1, v0}, Lxaf;->equals(Ljava/lang/Object;)Z

    .line 49
    .line 50
    .line 51
    move-result v1

    .line 52
    if-nez v1, :cond_2

    .line 53
    .line 54
    iget-object v1, p0, Ljzn;->j:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 55
    .line 56
    const/4 v2, 0x1

    .line 57
    invoke-virtual {v1, v2}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 58
    .line 59
    .line 60
    iput-object v0, p0, Ljzn;->p:Lxaf;

    .line 61
    .line 62
    :cond_2
    invoke-direct {p0}, Ljzn;->f()V

    .line 63
    .line 64
    .line 65
    return-void
.end method

.method public final d(Ljava/util/Collection;)V
    .locals 7

    .line 1
    new-instance v0, Ljava/util/HashSet;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/util/HashSet;-><init>()V

    .line 4
    .line 5
    .line 6
    invoke-interface {p1}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 7
    .line 8
    .line 9
    move-result-object p1

    .line 10
    :goto_0
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 11
    .line 12
    .line 13
    move-result v1

    .line 14
    if-eqz v1, :cond_2

    .line 15
    .line 16
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 17
    .line 18
    .line 19
    move-result-object v1

    .line 20
    check-cast v1, Lulo;

    .line 21
    .line 22
    new-instance v2, Ljzl;

    .line 23
    .line 24
    invoke-direct {v2, p0, v1}, Ljzl;-><init>(Ljzn;Lulo;)V

    .line 25
    .line 26
    .line 27
    iget-object v1, v2, Ljzl;->a:Lskw;

    .line 28
    .line 29
    iget-object v3, v2, Ljzl;->b:Ljzi;

    .line 30
    .line 31
    new-instance v4, Ljzm;

    .line 32
    .line 33
    invoke-direct {v4, v1, v3}, Ljzm;-><init>(Lskw;Ljzi;)V

    .line 34
    .line 35
    .line 36
    invoke-virtual {v0, v4}, Ljava/util/HashSet;->add(Ljava/lang/Object;)Z

    .line 37
    .line 38
    .line 39
    iget-object v1, p0, Ljzn;->o:Lj$/util/concurrent/ConcurrentHashMap;

    .line 40
    .line 41
    invoke-virtual {v1, v4}, Lj$/util/concurrent/ConcurrentHashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 42
    .line 43
    .line 44
    move-result-object v3

    .line 45
    check-cast v3, Ljzl;

    .line 46
    .line 47
    if-eqz v3, :cond_0

    .line 48
    .line 49
    invoke-virtual {v3}, Ljzl;->b()Ljava/lang/String;

    .line 50
    .line 51
    .line 52
    move-result-object v5

    .line 53
    invoke-virtual {v2}, Ljzl;->b()Ljava/lang/String;

    .line 54
    .line 55
    .line 56
    move-result-object v6

    .line 57
    invoke-virtual {v5, v6}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 58
    .line 59
    .line 60
    move-result v5

    .line 61
    if-nez v5, :cond_1

    .line 62
    .line 63
    invoke-virtual {v3}, Ljzl;->close()V

    .line 64
    .line 65
    .line 66
    :cond_0
    invoke-virtual {v1, v4, v2}, Lj$/util/concurrent/ConcurrentHashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 67
    .line 68
    .line 69
    :cond_1
    goto :goto_0

    .line 70
    :cond_2
    new-instance p1, Ljava/util/ArrayList;

    .line 71
    .line 72
    invoke-direct {p1}, Ljava/util/ArrayList;-><init>()V

    .line 73
    .line 74
    .line 75
    iget-object p0, p0, Ljzn;->o:Lj$/util/concurrent/ConcurrentHashMap;

    .line 76
    .line 77
    invoke-virtual {p0}, Lj$/util/concurrent/ConcurrentHashMap;->keySet()Ljava/util/Set;

    .line 78
    .line 79
    .line 80
    move-result-object v1

    .line 81
    invoke-interface {v1}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 82
    .line 83
    .line 84
    move-result-object v1

    .line 85
    :goto_1
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 86
    .line 87
    .line 88
    move-result v2

    .line 89
    if-eqz v2, :cond_4

    .line 90
    .line 91
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 92
    .line 93
    .line 94
    move-result-object v2

    .line 95
    check-cast v2, Ljzm;

    .line 96
    .line 97
    invoke-virtual {v0, v2}, Ljava/util/HashSet;->contains(Ljava/lang/Object;)Z

    .line 98
    .line 99
    .line 100
    move-result v3

    .line 101
    if-nez v3, :cond_3

    .line 102
    .line 103
    invoke-virtual {p1, v2}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 104
    .line 105
    .line 106
    :cond_3
    goto :goto_1

    .line 107
    :cond_4
    invoke-interface {p1}, Ljava/util/List;->size()I

    .line 108
    .line 109
    .line 110
    move-result v0

    .line 111
    const/4 v1, 0x0

    .line 112
    :goto_2
    if-ge v1, v0, :cond_6

    .line 113
    .line 114
    invoke-interface {p1, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 115
    .line 116
    .line 117
    move-result-object v2

    .line 118
    check-cast v2, Ljzm;

    .line 119
    .line 120
    invoke-virtual {p0, v2}, Lj$/util/concurrent/ConcurrentHashMap;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 121
    .line 122
    .line 123
    move-result-object v2

    .line 124
    check-cast v2, Ljzl;

    .line 125
    .line 126
    if-eqz v2, :cond_5

    .line 127
    .line 128
    invoke-virtual {v2}, Ljzl;->close()V

    .line 129
    .line 130
    .line 131
    :cond_5
    add-int/lit8 v1, v1, 0x1

    .line 132
    .line 133
    goto :goto_2

    .line 134
    :cond_6
    return-void
.end method

.method public final e(Lskw;Ljzi;)Ljzl;
    .locals 4

    .line 1
    invoke-direct {p0, p1, p2}, Ljzn;->g(Lskw;Ljzi;)Ljzl;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-direct {p0}, Ljzn;->f()V

    .line 6
    .line 7
    .line 8
    if-nez v0, :cond_1

    .line 9
    .line 10
    iget-object v0, p0, Ljzn;->n:Lycb;

    .line 11
    .line 12
    invoke-interface {v0}, Lycb;->isDone()Z

    .line 13
    .line 14
    .line 15
    move-result v0

    .line 16
    if-nez v0, :cond_0

    .line 17
    .line 18
    :try_start_0
    iget-object v0, p0, Ljzn;->n:Lycb;

    .line 19
    .line 20
    sget-object v1, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 21
    .line 22
    const-wide/16 v2, 0x64

    .line 23
    .line 24
    invoke-interface {v0, v2, v3, v1}, Lycb;->get(JLjava/util/concurrent/TimeUnit;)Ljava/lang/Object;
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    .line 25
    .line 26
    .line 27
    :catch_0
    :cond_0
    invoke-direct {p0, p1, p2}, Ljzn;->g(Lskw;Ljzi;)Ljzl;

    .line 28
    .line 29
    .line 30
    move-result-object v0

    .line 31
    :cond_1
    return-object v0
.end method

.method public final gI(Ljava/util/Set;)V
    .locals 0

    .line 1
    iget-object p0, p0, Ljzn;->k:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 2
    .line 3
    const/4 p1, 0x1

    .line 4
    invoke-virtual {p0, p1}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 5
    .line 6
    .line 7
    return-void
.end method
