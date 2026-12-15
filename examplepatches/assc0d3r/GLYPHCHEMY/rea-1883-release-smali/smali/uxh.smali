.class public final Luxh;
.super Luxe;
.source "PG"

# interfaces
.implements Luwi;
.implements Luux;
.implements Luun;


# instance fields
.field public volatile a:Lusg;

.field public final b:Labso;

.field public final c:Ljava/util/concurrent/atomic/AtomicBoolean;

.field public final d:Lactd;

.field public final e:Lactd;

.field public final f:Luww;

.field public final g:Lvay;

.field public final h:Lucg;

.field private final i:Ljava/util/concurrent/atomic/AtomicBoolean;

.field private final j:Ljava/util/concurrent/Executor;

.field private final k:Luwg;

.field private final l:Lwrk;

.field private final m:Luur;

.field private final n:Ljava/util/concurrent/atomic/AtomicInteger;

.field private final o:Ljava/util/concurrent/atomic/AtomicInteger;

.field private final p:Ljava/util/concurrent/atomic/AtomicInteger;

.field private final q:Ljava/util/concurrent/atomic/AtomicBoolean;

.field private final r:Lactd;

.field private final s:Lwrk;

.field private final t:Lactd;

.field private final u:Lactd;

.field private final v:Lucg;

.field private final w:Lucg;


# direct methods
.method public constructor <init>(Lvet;Ljava/util/concurrent/Executor;Labso;Lwrk;Lucg;Luur;Lucg;Lactd;Lactd;Lactd;Luww;Lvay;Lwrk;Lactd;Lactd;Lucg;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Luxe;-><init>()V

    new-instance v0, Ljava/util/concurrent/atomic/AtomicBoolean;

    invoke-direct {v0}, Ljava/util/concurrent/atomic/AtomicBoolean;-><init>()V

    iput-object v0, p0, Luxh;->i:Ljava/util/concurrent/atomic/AtomicBoolean;

    new-instance v0, Ljava/util/concurrent/atomic/AtomicInteger;

    .line 2
    invoke-direct {v0}, Ljava/util/concurrent/atomic/AtomicInteger;-><init>()V

    iput-object v0, p0, Luxh;->n:Ljava/util/concurrent/atomic/AtomicInteger;

    new-instance v0, Ljava/util/concurrent/atomic/AtomicInteger;

    .line 3
    invoke-direct {v0}, Ljava/util/concurrent/atomic/AtomicInteger;-><init>()V

    iput-object v0, p0, Luxh;->o:Ljava/util/concurrent/atomic/AtomicInteger;

    new-instance v0, Ljava/util/concurrent/atomic/AtomicInteger;

    .line 4
    invoke-direct {v0}, Ljava/util/concurrent/atomic/AtomicInteger;-><init>()V

    iput-object v0, p0, Luxh;->p:Ljava/util/concurrent/atomic/AtomicInteger;

    new-instance v0, Ljava/util/concurrent/atomic/AtomicBoolean;

    const/4 v1, 0x0

    .line 5
    invoke-direct {v0, v1}, Ljava/util/concurrent/atomic/AtomicBoolean;-><init>(Z)V

    iput-object v0, p0, Luxh;->q:Ljava/util/concurrent/atomic/AtomicBoolean;

    new-instance v0, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 6
    invoke-direct {v0, v1}, Ljava/util/concurrent/atomic/AtomicBoolean;-><init>(Z)V

    iput-object v0, p0, Luxh;->c:Ljava/util/concurrent/atomic/AtomicBoolean;

    iput-object p3, p0, Luxh;->b:Labso;

    iput-object p4, p0, Luxh;->l:Lwrk;

    iput-object p5, p0, Luxh;->w:Lucg;

    iput-object p6, p0, Luxh;->m:Luur;

    iput-object p7, p0, Luxh;->v:Lucg;

    sget-object p4, Lyav;->a:Lyav;

    const/4 p5, 0x0

    .line 7
    invoke-virtual {p1, p4, p3, p5}, Lvet;->d(Ljava/util/concurrent/Executor;Labso;Lactd;)Luwg;

    move-result-object p1

    iput-object p1, p0, Luxh;->k:Luwg;

    iput-object p2, p0, Luxh;->j:Ljava/util/concurrent/Executor;

    iput-object p8, p0, Luxh;->r:Lactd;

    iput-object p9, p0, Luxh;->d:Lactd;

    iput-object p10, p0, Luxh;->e:Lactd;

    iput-object p11, p0, Luxh;->f:Luww;

    iput-object p12, p0, Luxh;->g:Lvay;

    iput-object p13, p0, Luxh;->s:Lwrk;

    move-object/from16 p1, p14

    iput-object p1, p0, Luxh;->t:Lactd;

    move-object/from16 p1, p15

    iput-object p1, p0, Luxh;->u:Lactd;

    move-object/from16 p1, p16

    iput-object p1, p0, Luxh;->h:Lucg;

    return-void
.end method

.method private final q(ILjava/util/concurrent/atomic/AtomicInteger;)V
    .locals 2

    .line 1
    invoke-virtual {p2}, Ljava/util/concurrent/atomic/AtomicInteger;->getAndIncrement()I

    .line 2
    .line 3
    .line 4
    new-instance v0, Luxf;

    .line 5
    .line 6
    const/4 v1, 0x0

    .line 7
    invoke-direct {v0, p0, p2, p1, v1}, Luxf;-><init>(Ljava/lang/Object;Ljava/lang/Object;II)V

    .line 8
    .line 9
    .line 10
    new-instance p1, Lycw;

    .line 11
    .line 12
    invoke-direct {p1, v0}, Lycw;-><init>(Lyag;)V

    .line 13
    .line 14
    .line 15
    iget-object p0, p0, Luxh;->j:Ljava/util/concurrent/Executor;

    .line 16
    .line 17
    invoke-interface {p0, p1}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 18
    .line 19
    .line 20
    return-void
.end method


# virtual methods
.method public final synthetic a(Landroid/app/Activity;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic b(Landroid/app/Activity;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final c(Landroid/app/Activity;)V
    .locals 1

    .line 1
    new-instance p1, Lgqq;

    .line 2
    .line 3
    const/16 v0, 0x14

    .line 4
    .line 5
    invoke-direct {p1, p0, v0}, Lgqq;-><init>(Ljava/lang/Object;I)V

    .line 6
    .line 7
    .line 8
    iget-object p0, p0, Luxh;->j:Ljava/util/concurrent/Executor;

    .line 9
    .line 10
    invoke-static {p1, p0}, Lxku;->an(Lyag;Ljava/util/concurrent/Executor;)Lycb;

    .line 11
    .line 12
    .line 13
    return-void
.end method

.method public final d(Landroid/app/Activity;)V
    .locals 0

    .line 1
    invoke-virtual {p1}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    invoke-static {p1}, Lusg;->b(Ljava/lang/Class;)Lusg;

    .line 6
    .line 7
    .line 8
    move-result-object p1

    .line 9
    iput-object p1, p0, Luxh;->a:Lusg;

    .line 10
    .line 11
    return-void
.end method

.method public final synthetic e(Landroid/app/Activity;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic f(I)V
    .locals 0

    .line 1
    return-void
.end method

.method public final g(Lusg;)V
    .locals 0

    .line 1
    const/4 p1, 0x0

    .line 2
    iput-object p1, p0, Luxh;->a:Lusg;

    .line 3
    .line 4
    return-void
.end method

.method public final h()V
    .locals 2

    .line 1
    iget-object v0, p0, Luxh;->q:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    invoke-virtual {v0, v1}, Ljava/util/concurrent/atomic/AtomicBoolean;->getAndSet(Z)Z

    .line 5
    .line 6
    .line 7
    move-result v0

    .line 8
    if-nez v0, :cond_0

    .line 9
    .line 10
    const/4 v0, 0x4

    .line 11
    iget-object v1, p0, Luxh;->o:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 12
    .line 13
    invoke-direct {p0, v0, v1}, Luxh;->q(ILjava/util/concurrent/atomic/AtomicInteger;)V

    .line 14
    .line 15
    .line 16
    :cond_0
    return-void
.end method

.method public final synthetic i()V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic j(Lusg;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final k()V
    .locals 2

    .line 1
    iget-object v0, p0, Luxh;->l:Lwrk;

    .line 2
    .line 3
    check-cast v0, Lwrt;

    .line 4
    .line 5
    iget-object v0, v0, Lwrt;->a:Ljava/lang/Object;

    .line 6
    .line 7
    invoke-interface {v0}, Lactd;->get()Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    check-cast v0, Lcom/google/android/libraries/performance/primes/metrics/crash/NativeCrashHandlerImpl;

    .line 12
    .line 13
    invoke-virtual {v0, p0}, Lcom/google/android/libraries/performance/primes/metrics/crash/NativeCrashHandlerImpl;->a(Luxe;)V

    .line 14
    .line 15
    .line 16
    iget-object v0, p0, Luxh;->w:Lucg;

    .line 17
    .line 18
    invoke-virtual {v0, p0}, Lucg;->p(Luux;)V

    .line 19
    .line 20
    .line 21
    iget-object v0, p0, Luxh;->m:Luur;

    .line 22
    .line 23
    invoke-virtual {v0, p0}, Luur;->a(Luun;)V

    .line 24
    .line 25
    .line 26
    const/4 v0, 0x3

    .line 27
    iget-object v1, p0, Luxh;->n:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 28
    .line 29
    invoke-direct {p0, v0, v1}, Luxh;->q(ILjava/util/concurrent/atomic/AtomicInteger;)V

    .line 30
    .line 31
    .line 32
    new-instance v0, Llxi;

    .line 33
    .line 34
    const/4 v1, 0x5

    .line 35
    invoke-direct {v0, p0, v1}, Llxi;-><init>(Ljava/lang/Object;I)V

    .line 36
    .line 37
    .line 38
    new-instance v1, Lycw;

    .line 39
    .line 40
    invoke-direct {v1, v0}, Lycw;-><init>(Lyag;)V

    .line 41
    .line 42
    .line 43
    iget-object p0, p0, Luxh;->j:Ljava/util/concurrent/Executor;

    .line 44
    .line 45
    invoke-interface {p0, v1}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 46
    .line 47
    .line 48
    return-void
.end method

.method public final l()V
    .locals 3

    .line 1
    iget-object v0, p0, Luxh;->i:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const/4 v2, 0x1

    .line 5
    invoke-virtual {v0, v1, v2}, Ljava/util/concurrent/atomic/AtomicBoolean;->compareAndSet(ZZ)Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    invoke-static {}, Ljava/lang/Thread;->getDefaultUncaughtExceptionHandler()Ljava/lang/Thread$UncaughtExceptionHandler;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    new-instance v1, Luxg;

    .line 16
    .line 17
    invoke-direct {v1, p0, v0}, Luxg;-><init>(Luxh;Ljava/lang/Thread$UncaughtExceptionHandler;)V

    .line 18
    .line 19
    .line 20
    invoke-static {v1}, Ljava/lang/Thread;->setDefaultUncaughtExceptionHandler(Ljava/lang/Thread$UncaughtExceptionHandler;)V

    .line 21
    .line 22
    .line 23
    :cond_0
    return-void
.end method

.method public final m(Ladqt;Luxx;)V
    .locals 25

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    iget-object v0, v1, Luxh;->b:Labso;

    .line 4
    .line 5
    invoke-interface {v0}, Labso;->get()Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    move-object v2, v0

    .line 10
    check-cast v2, Luwu;

    .line 11
    .line 12
    invoke-virtual {v2}, Luwu;->b()Z

    .line 13
    .line 14
    .line 15
    move-result v0

    .line 16
    if-eqz v0, :cond_e

    .line 17
    .line 18
    iget-object v0, v1, Luxh;->s:Lwrk;

    .line 19
    .line 20
    invoke-virtual {v0}, Lwrk;->f()Z

    .line 21
    .line 22
    .line 23
    move-result v3

    .line 24
    if-eqz v3, :cond_0

    .line 25
    .line 26
    invoke-virtual {v0}, Lwrk;->b()Ljava/lang/Object;

    .line 27
    .line 28
    .line 29
    move-result-object v0

    .line 30
    check-cast v0, Luub;

    .line 31
    .line 32
    invoke-interface {v0}, Luub;->a()Luua;

    .line 33
    .line 34
    .line 35
    move-result-object v0

    .line 36
    goto :goto_0

    .line 37
    :cond_0
    sget-object v0, Luua;->a:Luua;

    .line 38
    .line 39
    :goto_0
    move-object v3, v0

    .line 40
    invoke-virtual {v1}, Luxh;->n()Z

    .line 41
    .line 42
    .line 43
    move-result v0

    .line 44
    const/4 v4, 0x4

    .line 45
    const/4 v5, 0x3

    .line 46
    const/4 v6, 0x6

    .line 47
    const/4 v7, 0x5

    .line 48
    const/4 v8, 0x0

    .line 49
    const/4 v9, 0x1

    .line 50
    if-eqz v0, :cond_8

    .line 51
    .line 52
    iget-object v0, v1, Luxh;->f:Luww;

    .line 53
    .line 54
    iget-object v10, v0, Luww;->f:Ljava/lang/Object;

    .line 55
    .line 56
    check-cast v10, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 57
    .line 58
    invoke-virtual {v10, v8}, Ljava/util/concurrent/atomic/AtomicBoolean;->getAndSet(Z)Z

    .line 59
    .line 60
    .line 61
    move-result v10

    .line 62
    if-nez v10, :cond_1

    .line 63
    .line 64
    sget-object v0, Ladqq;->a:Ladqq;

    .line 65
    .line 66
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 67
    .line 68
    .line 69
    move-result-object v0

    .line 70
    invoke-virtual {v0}, Laawz;->O()V

    .line 71
    .line 72
    .line 73
    iget-object v10, v0, Laawz;->b:Laaxe;

    .line 74
    .line 75
    check-cast v10, Ladqq;

    .line 76
    .line 77
    iput v9, v10, Ladqq;->c:I

    .line 78
    .line 79
    iget v11, v10, Ladqq;->b:I

    .line 80
    .line 81
    or-int/2addr v11, v9

    .line 82
    iput v11, v10, Ladqq;->b:I

    .line 83
    .line 84
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 85
    .line 86
    .line 87
    move-result-object v0

    .line 88
    check-cast v0, Ladqq;

    .line 89
    .line 90
    goto/16 :goto_1

    .line 91
    .line 92
    :cond_1
    iget-object v0, v0, Luww;->a:Ljava/lang/Object;

    .line 93
    .line 94
    sget-object v10, Ladqq;->a:Ladqq;

    .line 95
    .line 96
    invoke-virtual {v10}, Laaxe;->n()Laawz;

    .line 97
    .line 98
    .line 99
    move-result-object v10

    .line 100
    check-cast v0, Luxl;

    .line 101
    .line 102
    iget-object v11, v0, Luxl;->c:Lactd;

    .line 103
    .line 104
    invoke-interface {v11}, Lactd;->get()Ljava/lang/Object;

    .line 105
    .line 106
    .line 107
    move-result-object v11

    .line 108
    check-cast v11, Luwx;

    .line 109
    .line 110
    invoke-static {}, Landroid/os/SystemClock;->uptimeMillis()J

    .line 111
    .line 112
    .line 113
    move-result-wide v12

    .line 114
    iget-wide v14, v0, Luxl;->d:J

    .line 115
    .line 116
    sub-long/2addr v12, v14

    .line 117
    iget v14, v11, Luwx;->e:I

    .line 118
    .line 119
    int-to-long v14, v14

    .line 120
    cmp-long v12, v12, v14

    .line 121
    .line 122
    const/4 v13, 0x2

    .line 123
    if-lez v12, :cond_2

    .line 124
    .line 125
    invoke-virtual {v10}, Laawz;->O()V

    .line 126
    .line 127
    .line 128
    iget-object v0, v10, Laawz;->b:Laaxe;

    .line 129
    .line 130
    check-cast v0, Ladqq;

    .line 131
    .line 132
    iput v13, v0, Ladqq;->c:I

    .line 133
    .line 134
    iget v11, v0, Ladqq;->b:I

    .line 135
    .line 136
    or-int/2addr v11, v9

    .line 137
    iput v11, v0, Ladqq;->b:I

    .line 138
    .line 139
    invoke-virtual {v10}, Laawz;->J()Laaxe;

    .line 140
    .line 141
    .line 142
    move-result-object v0

    .line 143
    check-cast v0, Ladqq;

    .line 144
    .line 145
    goto :goto_1

    .line 146
    :cond_2
    iget-object v12, v0, Luxl;->a:Lwsj;

    .line 147
    .line 148
    iget-object v0, v0, Luxl;->b:Lwsj;

    .line 149
    .line 150
    invoke-interface {v12}, Lwsj;->get()Ljava/lang/Object;

    .line 151
    .line 152
    .line 153
    move-result-object v12

    .line 154
    check-cast v12, Lwrk;

    .line 155
    .line 156
    invoke-virtual {v12}, Lwrk;->f()Z

    .line 157
    .line 158
    .line 159
    move-result v14

    .line 160
    invoke-interface {v0}, Lwsj;->get()Ljava/lang/Object;

    .line 161
    .line 162
    .line 163
    move-result-object v0

    .line 164
    if-eqz v14, :cond_7

    .line 165
    .line 166
    check-cast v0, Lwrk;

    .line 167
    .line 168
    invoke-virtual {v0}, Lwrk;->f()Z

    .line 169
    .line 170
    .line 171
    move-result v14

    .line 172
    if-eqz v14, :cond_7

    .line 173
    .line 174
    new-instance v14, Luwv;

    .line 175
    .line 176
    invoke-virtual {v12}, Lwrk;->b()Ljava/lang/Object;

    .line 177
    .line 178
    .line 179
    move-result-object v12

    .line 180
    invoke-virtual {v0}, Lwrk;->b()Ljava/lang/Object;

    .line 181
    .line 182
    .line 183
    move-result-object v0

    .line 184
    check-cast v0, Ljava/lang/String;

    .line 185
    .line 186
    check-cast v12, Ljava/io/File;

    .line 187
    .line 188
    invoke-direct {v14, v12, v0}, Luwv;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 189
    .line 190
    .line 191
    invoke-virtual {v14}, Luwv;->a()I

    .line 192
    .line 193
    .line 194
    move-result v0

    .line 195
    invoke-virtual {v10}, Laawz;->O()V

    .line 196
    .line 197
    .line 198
    iget-object v12, v10, Laawz;->b:Laaxe;

    .line 199
    .line 200
    check-cast v12, Ladqq;

    .line 201
    .line 202
    iget v15, v12, Ladqq;->b:I

    .line 203
    .line 204
    or-int/2addr v15, v13

    .line 205
    iput v15, v12, Ladqq;->b:I

    .line 206
    .line 207
    iput v0, v12, Ladqq;->d:I

    .line 208
    .line 209
    add-int/lit8 v12, v0, 0x1

    .line 210
    .line 211
    iget v0, v11, Luwx;->d:I

    .line 212
    .line 213
    if-lt v12, v0, :cond_3

    .line 214
    .line 215
    invoke-virtual {v10}, Laawz;->O()V

    .line 216
    .line 217
    .line 218
    iget-object v0, v10, Laawz;->b:Laaxe;

    .line 219
    .line 220
    check-cast v0, Ladqq;

    .line 221
    .line 222
    iput v7, v0, Ladqq;->c:I

    .line 223
    .line 224
    iget v11, v0, Ladqq;->b:I

    .line 225
    .line 226
    or-int/2addr v11, v9

    .line 227
    iput v11, v0, Ladqq;->b:I

    .line 228
    .line 229
    invoke-virtual {v10}, Laawz;->J()Laaxe;

    .line 230
    .line 231
    .line 232
    move-result-object v0

    .line 233
    check-cast v0, Ladqq;

    .line 234
    .line 235
    :goto_1
    move/from16 v17, v9

    .line 236
    .line 237
    goto/16 :goto_8

    .line 238
    .line 239
    :cond_3
    invoke-virtual {v14}, Luwv;->c()Z

    .line 240
    .line 241
    .line 242
    move-result v0

    .line 243
    if-eqz v0, :cond_4

    .line 244
    .line 245
    iget v0, v14, Luwv;->b:I

    .line 246
    .line 247
    add-int/2addr v0, v9

    .line 248
    iput v0, v14, Luwv;->b:I

    .line 249
    .line 250
    sget-object v0, Luxc;->a:Luxc;

    .line 251
    .line 252
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 253
    .line 254
    .line 255
    move-result-object v0

    .line 256
    iget v13, v14, Luwv;->b:I

    .line 257
    .line 258
    invoke-virtual {v0}, Laawz;->O()V

    .line 259
    .line 260
    .line 261
    iget-object v15, v0, Laawz;->b:Laaxe;

    .line 262
    .line 263
    check-cast v15, Luxc;

    .line 264
    .line 265
    iget v8, v15, Luxc;->b:I

    .line 266
    .line 267
    or-int/2addr v8, v9

    .line 268
    iput v8, v15, Luxc;->b:I

    .line 269
    .line 270
    iput v13, v15, Luxc;->c:I

    .line 271
    .line 272
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 273
    .line 274
    .line 275
    move-result-object v0

    .line 276
    move-object v8, v0

    .line 277
    check-cast v8, Luxc;

    .line 278
    .line 279
    const/4 v13, 0x0

    .line 280
    :goto_2
    :try_start_0
    new-instance v15, Ljava/io/FileOutputStream;

    .line 281
    .line 282
    invoke-virtual {v14}, Luwv;->b()Ljava/io/File;

    .line 283
    .line 284
    .line 285
    move-result-object v0

    .line 286
    invoke-direct {v15, v0}, Ljava/io/FileOutputStream;-><init>(Ljava/io/File;)V
    :try_end_0
    .catch Ljava/io/FileNotFoundException; {:try_start_0 .. :try_end_0} :catch_3
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_2

    .line 287
    .line 288
    .line 289
    :try_start_1
    invoke-virtual {v8, v15}, Laavp;->i(Ljava/io/OutputStream;)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 290
    .line 291
    .line 292
    :try_start_2
    invoke-virtual {v15}, Ljava/io/FileOutputStream;->close()V
    :try_end_2
    .catch Ljava/io/FileNotFoundException; {:try_start_2 .. :try_end_2} :catch_3
    .catch Ljava/io/IOException; {:try_start_2 .. :try_end_2} :catch_0

    .line 293
    .line 294
    .line 295
    goto :goto_6

    .line 296
    :catch_0
    move-exception v0

    .line 297
    move-object/from16 v24, v0

    .line 298
    .line 299
    move/from16 v17, v9

    .line 300
    .line 301
    goto :goto_5

    .line 302
    :catchall_0
    move-exception v0

    .line 303
    move/from16 v17, v9

    .line 304
    .line 305
    move-object v9, v0

    .line 306
    :try_start_3
    invoke-virtual {v15}, Ljava/io/FileOutputStream;->close()V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 307
    .line 308
    .line 309
    goto :goto_3

    .line 310
    :catchall_1
    move-exception v0

    .line 311
    :try_start_4
    invoke-virtual {v9, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 312
    .line 313
    .line 314
    :goto_3
    throw v9
    :try_end_4
    .catch Ljava/io/FileNotFoundException; {:try_start_4 .. :try_end_4} :catch_4
    .catch Ljava/io/IOException; {:try_start_4 .. :try_end_4} :catch_1

    .line 315
    :catch_1
    move-exception v0

    .line 316
    goto :goto_4

    .line 317
    :catch_2
    move-exception v0

    .line 318
    move/from16 v17, v9

    .line 319
    .line 320
    :goto_4
    move-object/from16 v24, v0

    .line 321
    .line 322
    :goto_5
    sget-object v0, Lusp;->a:Lxhg;

    .line 323
    .line 324
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 325
    .line 326
    .line 327
    move-result-object v18

    .line 328
    const/16 v22, 0x44

    .line 329
    .line 330
    const-string v23, "CrashCounter.java"

    .line 331
    .line 332
    const-string v19, "failed to write counter to disk."

    .line 333
    .line 334
    const-string v20, "com/google/android/libraries/performance/primes/metrics/crash/CrashCounter"

    .line 335
    .line 336
    const-string v21, "increment"

    .line 337
    .line 338
    invoke-static/range {v18 .. v24}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 339
    .line 340
    .line 341
    goto :goto_7

    .line 342
    :catch_3
    move/from16 v17, v9

    .line 343
    .line 344
    :catch_4
    if-nez v13, :cond_5

    .line 345
    .line 346
    iget-object v0, v14, Luwv;->a:Ljava/io/File;

    .line 347
    .line 348
    invoke-virtual {v0}, Ljava/io/File;->mkdirs()Z

    .line 349
    .line 350
    .line 351
    move/from16 v9, v17

    .line 352
    .line 353
    move v13, v9

    .line 354
    goto :goto_2

    .line 355
    :cond_4
    :goto_6
    move/from16 v17, v9

    .line 356
    .line 357
    :cond_5
    :goto_7
    iget v0, v11, Luwx;->c:I

    .line 358
    .line 359
    if-lt v12, v0, :cond_6

    .line 360
    .line 361
    invoke-virtual {v10}, Laawz;->O()V

    .line 362
    .line 363
    .line 364
    iget-object v0, v10, Laawz;->b:Laaxe;

    .line 365
    .line 366
    check-cast v0, Ladqq;

    .line 367
    .line 368
    iput v4, v0, Ladqq;->c:I

    .line 369
    .line 370
    iget v8, v0, Ladqq;->b:I

    .line 371
    .line 372
    or-int/lit8 v8, v8, 0x1

    .line 373
    .line 374
    iput v8, v0, Ladqq;->b:I

    .line 375
    .line 376
    invoke-virtual {v10}, Laawz;->J()Laaxe;

    .line 377
    .line 378
    .line 379
    move-result-object v0

    .line 380
    check-cast v0, Ladqq;

    .line 381
    .line 382
    goto :goto_8

    .line 383
    :cond_6
    invoke-virtual {v10}, Laawz;->O()V

    .line 384
    .line 385
    .line 386
    iget-object v0, v10, Laawz;->b:Laaxe;

    .line 387
    .line 388
    check-cast v0, Ladqq;

    .line 389
    .line 390
    iput v5, v0, Ladqq;->c:I

    .line 391
    .line 392
    iget v8, v0, Ladqq;->b:I

    .line 393
    .line 394
    or-int/lit8 v8, v8, 0x1

    .line 395
    .line 396
    iput v8, v0, Ladqq;->b:I

    .line 397
    .line 398
    invoke-virtual {v10}, Laawz;->J()Laaxe;

    .line 399
    .line 400
    .line 401
    move-result-object v0

    .line 402
    check-cast v0, Ladqq;

    .line 403
    .line 404
    goto :goto_8

    .line 405
    :cond_7
    move/from16 v17, v9

    .line 406
    .line 407
    invoke-virtual {v10}, Laawz;->O()V

    .line 408
    .line 409
    .line 410
    iget-object v0, v10, Laawz;->b:Laaxe;

    .line 411
    .line 412
    check-cast v0, Ladqq;

    .line 413
    .line 414
    iput v6, v0, Ladqq;->c:I

    .line 415
    .line 416
    iget v8, v0, Ladqq;->b:I

    .line 417
    .line 418
    or-int/lit8 v8, v8, 0x1

    .line 419
    .line 420
    iput v8, v0, Ladqq;->b:I

    .line 421
    .line 422
    invoke-virtual {v10}, Laawz;->J()Laaxe;

    .line 423
    .line 424
    .line 425
    move-result-object v0

    .line 426
    check-cast v0, Ladqq;

    .line 427
    .line 428
    :goto_8
    invoke-virtual/range {p1 .. p1}, Laaxe;->q()Laawz;

    .line 429
    .line 430
    .line 431
    move-result-object v8

    .line 432
    invoke-virtual {v8}, Laawz;->O()V

    .line 433
    .line 434
    .line 435
    iget-object v9, v8, Laawz;->b:Laaxe;

    .line 436
    .line 437
    check-cast v9, Ladqt;

    .line 438
    .line 439
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 440
    .line 441
    .line 442
    iput-object v0, v9, Ladqt;->l:Ladqq;

    .line 443
    .line 444
    iget v10, v9, Ladqt;->b:I

    .line 445
    .line 446
    or-int/lit16 v10, v10, 0x800

    .line 447
    .line 448
    iput v10, v9, Ladqt;->b:I

    .line 449
    .line 450
    invoke-virtual {v8}, Laawz;->J()Laaxe;

    .line 451
    .line 452
    .line 453
    move-result-object v8

    .line 454
    check-cast v8, Ladqt;

    .line 455
    .line 456
    iget v0, v0, Ladqq;->c:I

    .line 457
    .line 458
    invoke-static {v0}, La;->ay(I)I

    .line 459
    .line 460
    .line 461
    move-result v0

    .line 462
    if-eqz v0, :cond_9

    .line 463
    .line 464
    if-ne v0, v7, :cond_9

    .line 465
    .line 466
    move/from16 v16, v17

    .line 467
    .line 468
    goto :goto_9

    .line 469
    :cond_8
    move/from16 v17, v9

    .line 470
    .line 471
    move-object/from16 v8, p1

    .line 472
    .line 473
    :cond_9
    const/16 v16, 0x0

    .line 474
    .line 475
    :goto_9
    :try_start_5
    invoke-static {}, Lvmf;->g()Z

    .line 476
    .line 477
    .line 478
    move-result v0

    .line 479
    iget-object v9, v1, Luxh;->r:Lactd;

    .line 480
    .line 481
    if-eqz v0, :cond_a

    .line 482
    .line 483
    invoke-interface {v9}, Lactd;->get()Ljava/lang/Object;

    .line 484
    .line 485
    .line 486
    move-result-object v0

    .line 487
    check-cast v0, Luxj;

    .line 488
    .line 489
    iget v0, v0, Luxj;->b:I

    .line 490
    .line 491
    goto :goto_a

    .line 492
    :cond_a
    invoke-interface {v9}, Lactd;->get()Ljava/lang/Object;

    .line 493
    .line 494
    .line 495
    move-result-object v0

    .line 496
    check-cast v0, Luxj;

    .line 497
    .line 498
    iget v0, v0, Luxj;->c:I

    .line 499
    .line 500
    :goto_a
    int-to-long v9, v0

    .line 501
    iget-object v0, v1, Luxh;->k:Luwg;

    .line 502
    .line 503
    invoke-static {}, Luwd;->a()Luwc;

    .line 504
    .line 505
    .line 506
    move-result-object v11

    .line 507
    sget-object v12, Ladrf;->a:Ladrf;

    .line 508
    .line 509
    invoke-virtual {v12}, Laaxe;->n()Laawz;

    .line 510
    .line 511
    .line 512
    move-result-object v12

    .line 513
    invoke-virtual {v12}, Laawz;->O()V

    .line 514
    .line 515
    .line 516
    iget-object v13, v12, Laawz;->b:Laaxe;

    .line 517
    .line 518
    check-cast v13, Ladrf;

    .line 519
    .line 520
    invoke-static {v8}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 521
    .line 522
    .line 523
    iput-object v8, v13, Ladrf;->h:Ladqt;

    .line 524
    .line 525
    iget v8, v13, Ladrf;->b:I

    .line 526
    .line 527
    or-int/lit8 v8, v8, 0x40

    .line 528
    .line 529
    iput v8, v13, Ladrf;->b:I

    .line 530
    .line 531
    invoke-virtual {v12}, Laawz;->J()Laaxe;

    .line 532
    .line 533
    .line 534
    move-result-object v8

    .line 535
    check-cast v8, Ladrf;

    .line 536
    .line 537
    invoke-virtual {v11, v8}, Luwc;->g(Ladrf;)V

    .line 538
    .line 539
    .line 540
    iput-object v3, v11, Luwc;->g:Luua;

    .line 541
    .line 542
    iget v3, v2, Luwu;->b:I

    .line 543
    .line 544
    invoke-virtual {v11, v3}, Luwc;->c(I)V

    .line 545
    .line 546
    .line 547
    iget-object v3, v1, Luxh;->t:Lactd;

    .line 548
    .line 549
    invoke-interface {v3}, Lactd;->get()Ljava/lang/Object;

    .line 550
    .line 551
    .line 552
    move-result-object v3

    .line 553
    check-cast v3, Ljava/lang/Boolean;

    .line 554
    .line 555
    invoke-virtual {v3}, Ljava/lang/Boolean;->booleanValue()Z

    .line 556
    .line 557
    .line 558
    move-result v3

    .line 559
    invoke-virtual {v11, v3}, Luwc;->i(Z)V

    .line 560
    .line 561
    .line 562
    iget-object v3, v1, Luxh;->u:Lactd;

    .line 563
    .line 564
    invoke-interface {v3}, Lactd;->get()Ljava/lang/Object;

    .line 565
    .line 566
    .line 567
    move-result-object v3

    .line 568
    check-cast v3, Ljava/lang/Long;

    .line 569
    .line 570
    invoke-virtual {v3}, Ljava/lang/Long;->intValue()I

    .line 571
    .line 572
    .line 573
    move-result v3

    .line 574
    invoke-virtual {v11, v3}, Luwc;->f(I)V

    .line 575
    .line 576
    .line 577
    move-object/from16 v3, p2

    .line 578
    .line 579
    iput-object v3, v11, Luwc;->e:Luxx;

    .line 580
    .line 581
    invoke-virtual {v11}, Luwc;->a()Luwd;

    .line 582
    .line 583
    .line 584
    move-result-object v3

    .line 585
    invoke-virtual {v0, v3}, Luwg;->a(Luwd;)Lycb;

    .line 586
    .line 587
    .line 588
    move-result-object v0

    .line 589
    sget-object v3, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 590
    .line 591
    invoke-interface {v0, v9, v10, v3}, Lycb;->get(JLjava/util/concurrent/TimeUnit;)Ljava/lang/Object;
    :try_end_5
    .catch Ljava/lang/InterruptedException; {:try_start_5 .. :try_end_5} :catch_5
    .catch Ljava/util/concurrent/TimeoutException; {:try_start_5 .. :try_end_5} :catch_6
    .catchall {:try_start_5 .. :try_end_5} :catchall_2

    .line 592
    .line 593
    .line 594
    goto :goto_b

    .line 595
    :catch_5
    invoke-static {}, Ljava/lang/Thread;->currentThread()Ljava/lang/Thread;

    .line 596
    .line 597
    .line 598
    move-result-object v0

    .line 599
    invoke-virtual {v0}, Ljava/lang/Thread;->interrupt()V

    .line 600
    .line 601
    .line 602
    :catch_6
    :catchall_2
    :goto_b
    iget-object v0, v1, Luxh;->n:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 603
    .line 604
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicInteger;->getAndDecrement()I

    .line 605
    .line 606
    .line 607
    move-result v0

    .line 608
    if-lez v0, :cond_b

    .line 609
    .line 610
    invoke-virtual {v1, v5, v2}, Luxh;->o(ILuwu;)Lycb;

    .line 611
    .line 612
    .line 613
    goto :goto_b

    .line 614
    :cond_b
    invoke-virtual {v1}, Luxh;->n()Z

    .line 615
    .line 616
    .line 617
    move-result v0

    .line 618
    if-eqz v0, :cond_c

    .line 619
    .line 620
    iget-object v0, v1, Luxh;->c:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 621
    .line 622
    move/from16 v3, v17

    .line 623
    .line 624
    invoke-virtual {v0, v3}, Ljava/util/concurrent/atomic/AtomicBoolean;->getAndSet(Z)Z

    .line 625
    .line 626
    .line 627
    move-result v0

    .line 628
    if-nez v0, :cond_c

    .line 629
    .line 630
    iget-object v0, v1, Luxh;->e:Lactd;

    .line 631
    .line 632
    invoke-interface {v0}, Lactd;->get()Ljava/lang/Object;

    .line 633
    .line 634
    .line 635
    move-result-object v0

    .line 636
    check-cast v0, Luwx;

    .line 637
    .line 638
    iget v0, v0, Luwx;->f:F

    .line 639
    .line 640
    invoke-virtual {v1, v6, v2, v0}, Luxh;->p(ILuwu;F)Lycb;

    .line 641
    .line 642
    .line 643
    :cond_c
    :goto_c
    iget-object v0, v1, Luxh;->o:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 644
    .line 645
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicInteger;->getAndDecrement()I

    .line 646
    .line 647
    .line 648
    move-result v0

    .line 649
    if-gtz v0, :cond_f

    .line 650
    .line 651
    :goto_d
    iget-object v0, v1, Luxh;->p:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 652
    .line 653
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicInteger;->getAndDecrement()I

    .line 654
    .line 655
    .line 656
    move-result v0

    .line 657
    if-lez v0, :cond_d

    .line 658
    .line 659
    invoke-virtual {v1, v7, v2}, Luxh;->o(ILuwu;)Lycb;

    .line 660
    .line 661
    .line 662
    goto :goto_d

    .line 663
    :cond_d
    if-eqz v16, :cond_e

    .line 664
    .line 665
    iget-object v0, v2, Luwu;->c:Lwrk;

    .line 666
    .line 667
    :cond_e
    return-void

    .line 668
    :cond_f
    invoke-virtual {v1, v4, v2}, Luxh;->o(ILuwu;)Lycb;

    .line 669
    .line 670
    .line 671
    goto :goto_c
.end method

.method public final n()Z
    .locals 0

    .line 1
    iget-object p0, p0, Luxh;->e:Lactd;

    .line 2
    .line 3
    invoke-interface {p0}, Lactd;->get()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    check-cast p0, Luwx;

    .line 8
    .line 9
    iget-boolean p0, p0, Luwx;->b:Z

    .line 10
    .line 11
    return p0
.end method

.method public final o(ILuwu;)Lycb;
    .locals 2

    .line 1
    iget v0, p2, Luwu;->a:F

    .line 2
    .line 3
    const/high16 v1, 0x42c80000    # 100.0f

    .line 4
    .line 5
    div-float/2addr v0, v1

    .line 6
    invoke-virtual {p0, p1, p2, v0}, Luxh;->p(ILuwu;F)Lycb;

    .line 7
    .line 8
    .line 9
    move-result-object p0

    .line 10
    return-object p0
.end method

.method public final p(ILuwu;F)Lycb;
    .locals 4

    .line 1
    invoke-virtual {p2}, Luwu;->b()Z

    .line 2
    .line 3
    .line 4
    move-result p2

    .line 5
    if-nez p2, :cond_0

    .line 6
    .line 7
    sget-object p0, Lybx;->a:Lycb;

    .line 8
    .line 9
    goto :goto_0

    .line 10
    :cond_0
    iget-object p2, p0, Luxh;->v:Lucg;

    .line 11
    .line 12
    invoke-virtual {p2, p3}, Lucg;->o(F)Lvbh;

    .line 13
    .line 14
    .line 15
    move-result-object p2

    .line 16
    iget-object v0, p2, Lvbh;->b:Ljava/lang/Object;

    .line 17
    .line 18
    iget p2, p2, Lvbh;->a:F

    .line 19
    .line 20
    check-cast v0, Ljava/util/Random;

    .line 21
    .line 22
    invoke-virtual {v0}, Ljava/util/Random;->nextFloat()F

    .line 23
    .line 24
    .line 25
    move-result v0

    .line 26
    cmpg-float p2, v0, p2

    .line 27
    .line 28
    if-gez p2, :cond_1

    .line 29
    .line 30
    iget-object p0, p0, Luxh;->k:Luwg;

    .line 31
    .line 32
    invoke-static {}, Luwd;->a()Luwc;

    .line 33
    .line 34
    .line 35
    move-result-object p2

    .line 36
    sget-object v0, Ladrf;->a:Ladrf;

    .line 37
    .line 38
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 39
    .line 40
    .line 41
    move-result-object v0

    .line 42
    sget-object v1, Ladre;->a:Ladre;

    .line 43
    .line 44
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 45
    .line 46
    .line 47
    move-result-object v1

    .line 48
    const/high16 v2, 0x3f800000    # 1.0f

    .line 49
    .line 50
    div-float/2addr v2, p3

    .line 51
    invoke-virtual {v1}, Laawz;->O()V

    .line 52
    .line 53
    .line 54
    iget-object p3, v1, Laawz;->b:Laaxe;

    .line 55
    .line 56
    check-cast p3, Ladre;

    .line 57
    .line 58
    iget v3, p3, Ladre;->b:I

    .line 59
    .line 60
    or-int/lit8 v3, v3, 0x2

    .line 61
    .line 62
    iput v3, p3, Ladre;->b:I

    .line 63
    .line 64
    float-to-int v2, v2

    .line 65
    iput v2, p3, Ladre;->d:I

    .line 66
    .line 67
    invoke-virtual {v1}, Laawz;->O()V

    .line 68
    .line 69
    .line 70
    iget-object p3, v1, Laawz;->b:Laaxe;

    .line 71
    .line 72
    check-cast p3, Ladre;

    .line 73
    .line 74
    add-int/lit8 p1, p1, -0x1

    .line 75
    .line 76
    iput p1, p3, Ladre;->c:I

    .line 77
    .line 78
    iget p1, p3, Ladre;->b:I

    .line 79
    .line 80
    or-int/lit8 p1, p1, 0x1

    .line 81
    .line 82
    iput p1, p3, Ladre;->b:I

    .line 83
    .line 84
    invoke-virtual {v0}, Laawz;->O()V

    .line 85
    .line 86
    .line 87
    iget-object p1, v0, Laawz;->b:Laaxe;

    .line 88
    .line 89
    check-cast p1, Ladrf;

    .line 90
    .line 91
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 92
    .line 93
    .line 94
    move-result-object p3

    .line 95
    check-cast p3, Ladre;

    .line 96
    .line 97
    invoke-static {p3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 98
    .line 99
    .line 100
    iput-object p3, p1, Ladrf;->u:Ladre;

    .line 101
    .line 102
    iget p3, p1, Ladrf;->b:I

    .line 103
    .line 104
    const/high16 v1, 0x1000000

    .line 105
    .line 106
    or-int/2addr p3, v1

    .line 107
    iput p3, p1, Ladrf;->b:I

    .line 108
    .line 109
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 110
    .line 111
    .line 112
    move-result-object p1

    .line 113
    check-cast p1, Ladrf;

    .line 114
    .line 115
    invoke-virtual {p2, p1}, Luwc;->g(Ladrf;)V

    .line 116
    .line 117
    .line 118
    invoke-virtual {p2}, Luwc;->a()Luwd;

    .line 119
    .line 120
    .line 121
    move-result-object p1

    .line 122
    invoke-virtual {p0, p1}, Luwg;->a(Luwd;)Lycb;

    .line 123
    .line 124
    .line 125
    move-result-object p0

    .line 126
    goto :goto_0

    .line 127
    :cond_1
    sget-object p0, Lybx;->a:Lycb;

    .line 128
    .line 129
    :goto_0
    return-object p0
.end method
