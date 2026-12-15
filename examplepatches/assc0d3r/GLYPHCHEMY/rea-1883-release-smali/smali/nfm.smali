.class public Lnfm;
.super Lpmy;
.source "PG"


# static fields
.field private static final a:Lxhg;

.field protected static final b:J

.field public static final synthetic e:I


# instance fields
.field public c:Z

.field public d:Lqpd;

.field private g:Lrjd;

.field private h:Z

.field private i:Lnfo;

.field private j:Lpzw;

.field private k:Lskd;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 2
    .line 3
    .line 4
    move-result-wide v0

    .line 5
    sput-wide v0, Lnfm;->b:J

    .line 6
    .line 7
    const-string v0, "com/google/android/libraries/inputmethod/application/impl/AppBase"

    .line 8
    .line 9
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    sput-object v0, Lnfm;->a:Lxhg;

    .line 14
    .line 15
    return-void
.end method

.method public constructor <init>()V
    .locals 0

    .line 1
    invoke-direct {p0}, Lpmy;-><init>()V

    .line 2
    .line 3
    .line 4
    return-void
.end method


# virtual methods
.method protected final attachBaseContext(Landroid/content/Context;)V
    .locals 0

    .line 1
    invoke-super {p0, p1}, Lpmy;->attachBaseContext(Landroid/content/Context;)V

    .line 2
    .line 3
    .line 4
    const/4 p1, 0x0

    .line 5
    invoke-static {p0, p1}, Lwhh;->b(Landroid/content/Context;Z)Z

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public d(Lqzm;)V
    .locals 0

    .line 1
    const-string p0, "AppBase.applyPreferenceValues"

    .line 2
    .line 3
    invoke-static {p0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 7
    .line 8
    .line 9
    return-void
.end method

.method protected e()V
    .locals 0

    .line 1
    return-void
.end method

.method public f()V
    .locals 0

    .line 1
    const-string p0, "AppBase.onUserUnlocked"

    .line 2
    .line 3
    invoke-static {p0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 7
    .line 8
    .line 9
    return-void
.end method

.method public final onConfigurationChanged(Landroid/content/res/Configuration;)V
    .locals 5

    .line 1
    sget-object v0, Lnfm;->a:Lxhg;

    .line 2
    .line 3
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Lxhd;

    .line 8
    .line 9
    const/16 v1, 0x11a

    .line 10
    .line 11
    const-string v2, "AppBase.java"

    .line 12
    .line 13
    const-string v3, "com/google/android/libraries/inputmethod/application/impl/AppBase"

    .line 14
    .line 15
    const-string v4, "onConfigurationChanged"

    .line 16
    .line 17
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    check-cast v0, Lxhd;

    .line 22
    .line 23
    const-string v1, "onConfigurationChanged() : NewConfig = %s"

    .line 24
    .line 25
    invoke-interface {v0, v1, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 26
    .line 27
    .line 28
    invoke-super {p0, p1}, Lpmy;->onConfigurationChanged(Landroid/content/res/Configuration;)V

    .line 29
    .line 30
    .line 31
    invoke-virtual {p0}, Lnfm;->getApplicationContext()Landroid/content/Context;

    .line 32
    .line 33
    .line 34
    move-result-object p0

    .line 35
    invoke-static {p0}, Lriw;->d(Landroid/content/Context;)V

    .line 36
    .line 37
    .line 38
    return-void
.end method

.method public onCreate()V
    .locals 11

    .line 1
    const-string v0, "AppBase.onCreate"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v0, "AppBase.java"

    .line 7
    .line 8
    :try_start_0
    invoke-virtual {p0}, Lnfm;->getApplicationContext()Landroid/content/Context;

    .line 9
    .line 10
    .line 11
    move-result-object v1

    .line 12
    invoke-static {v1}, Lslh;->b(Landroid/content/Context;)Z

    .line 13
    .line 14
    .line 15
    move-result v2

    .line 16
    iput-boolean v2, p0, Lnfm;->c:Z

    .line 17
    .line 18
    iget-boolean v2, p0, Lnfm;->h:Z

    .line 19
    .line 20
    if-nez v2, :cond_4

    .line 21
    .line 22
    const/4 v2, 0x1

    .line 23
    iput-boolean v2, p0, Lnfm;->h:Z

    .line 24
    .line 25
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 26
    .line 27
    .line 28
    move-result-wide v3

    .line 29
    invoke-super {p0}, Lpmy;->onCreate()V

    .line 30
    .line 31
    .line 32
    const-string v5, "train"

    .line 33
    .line 34
    invoke-static {v1, v5}, Lslh;->c(Landroid/content/Context;Ljava/lang/String;)Z

    .line 35
    .line 36
    .line 37
    move-result v5

    .line 38
    iget-boolean v6, p0, Lnfm;->c:Z

    .line 39
    .line 40
    if-nez v6, :cond_0

    .line 41
    .line 42
    if-nez v5, :cond_0

    .line 43
    .line 44
    sget-object p0, Lnfm;->a:Lxhg;

    .line 45
    .line 46
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 47
    .line 48
    .line 49
    move-result-object p0

    .line 50
    check-cast p0, Lxhd;

    .line 51
    .line 52
    const-string v1, "com/google/android/libraries/inputmethod/application/impl/AppBase"

    .line 53
    .line 54
    const-string v2, "onCreate"

    .line 55
    .line 56
    const/16 v3, 0x7b

    .line 57
    .line 58
    invoke-interface {p0, v1, v2, v3, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 59
    .line 60
    .line 61
    move-result-object p0

    .line 62
    check-cast p0, Lxhd;

    .line 63
    .line 64
    const-string v0, "Not running in main or train process, skipping further initialization."

    .line 65
    .line 66
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 67
    .line 68
    .line 69
    goto/16 :goto_1

    .line 70
    .line 71
    :cond_0
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 72
    .line 73
    .line 74
    move-result-object v0

    .line 75
    iget-object v0, v0, Lnqa;->c:Lycf;

    .line 76
    .line 77
    new-instance v5, Lmvu;

    .line 78
    .line 79
    const/4 v6, 0x5

    .line 80
    invoke-direct {v5, v1, v6}, Lmvu;-><init>(Ljava/lang/Object;I)V

    .line 81
    .line 82
    .line 83
    invoke-interface {v0, v5}, Lycf;->execute(Ljava/lang/Runnable;)V

    .line 84
    .line 85
    .line 86
    invoke-static {v1}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 87
    .line 88
    .line 89
    move-result-object v0

    .line 90
    invoke-static {}, Looc;->a()V

    .line 91
    .line 92
    .line 93
    new-instance v5, Lqjf;

    .line 94
    .line 95
    invoke-direct {v5}, Lqjf;-><init>()V

    .line 96
    .line 97
    .line 98
    sget v6, Lqht;->a:I

    .line 99
    .line 100
    sget-object v6, Lqhw;->e:Ljava/util/concurrent/atomic/AtomicReference;

    .line 101
    .line 102
    invoke-virtual {v6, v5}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 103
    .line 104
    .line 105
    invoke-virtual {v5}, Lqjf;->v()V

    .line 106
    .line 107
    .line 108
    invoke-virtual {v5, v0}, Lqjf;->m(Lqzm;)V

    .line 109
    .line 110
    .line 111
    invoke-static {}, Lskm;->r()Z

    .line 112
    .line 113
    .line 114
    move-result v7

    .line 115
    if-nez v7, :cond_1

    .line 116
    .line 117
    sget-boolean v7, Lskm;->b:Z

    .line 118
    .line 119
    if-eqz v7, :cond_2

    .line 120
    .line 121
    :cond_1
    invoke-virtual {v5}, Lqjf;->y()V

    .line 122
    .line 123
    .line 124
    :cond_2
    new-instance v5, Lskd;

    .line 125
    .line 126
    invoke-direct {v5}, Lskd;-><init>()V

    .line 127
    .line 128
    .line 129
    iput-object v5, p0, Lnfm;->k:Lskd;

    .line 130
    .line 131
    invoke-virtual {v5, v1}, Lskd;->c(Landroid/content/Context;)V

    .line 132
    .line 133
    .line 134
    new-instance v5, Lnfo;

    .line 135
    .line 136
    invoke-direct {v5, v1}, Lnfo;-><init>(Landroid/content/Context;)V

    .line 137
    .line 138
    .line 139
    iput-object v5, p0, Lnfm;->i:Lnfo;

    .line 140
    .line 141
    invoke-virtual {v5}, Lnfo;->a()V

    .line 142
    .line 143
    .line 144
    const-class v5, Lpzu;

    .line 145
    .line 146
    invoke-static {v1, v5}, Laats;->a(Ljava/lang/Object;Ljava/lang/Class;)Ljava/lang/Object;

    .line 147
    .line 148
    .line 149
    move-result-object v5

    .line 150
    check-cast v5, Lpzu;

    .line 151
    .line 152
    invoke-interface {v5}, Lpzu;->am()Lpzw;

    .line 153
    .line 154
    .line 155
    move-result-object v5

    .line 156
    iput-object v5, p0, Lnfm;->j:Lpzw;

    .line 157
    .line 158
    invoke-interface {v5}, Lpzw;->a()V

    .line 159
    .line 160
    .line 161
    new-instance v5, Lrjd;

    .line 162
    .line 163
    invoke-direct {v5, v1}, Lrjd;-><init>(Landroid/content/Context;)V

    .line 164
    .line 165
    .line 166
    iput-object v5, p0, Lnfm;->g:Lrjd;

    .line 167
    .line 168
    invoke-virtual {v5}, Lrjd;->c()V

    .line 169
    .line 170
    .line 171
    invoke-virtual {p0, v0}, Lnfm;->d(Lqzm;)V

    .line 172
    .line 173
    .line 174
    invoke-static {v1}, Lqqf;->a(Landroid/content/Context;)Lqqf;

    .line 175
    .line 176
    .line 177
    move-result-object v0

    .line 178
    invoke-virtual {v0}, Lqqf;->c()V

    .line 179
    .line 180
    .line 181
    invoke-static {v1}, Lnfg;->a(Landroid/content/Context;)V

    .line 182
    .line 183
    .line 184
    invoke-static {v1}, Lriw;->d(Landroid/content/Context;)V

    .line 185
    .line 186
    .line 187
    invoke-virtual {p0}, Lnfm;->e()V

    .line 188
    .line 189
    .line 190
    invoke-virtual {v6}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 191
    .line 192
    .line 193
    move-result-object v0

    .line 194
    check-cast v0, Lqhw;

    .line 195
    .line 196
    sget-object v1, Lnfh;->a:Lnfh;

    .line 197
    .line 198
    sget-wide v7, Lnfm;->b:J

    .line 199
    .line 200
    invoke-static {v7, v8}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 201
    .line 202
    .line 203
    move-result-object v5

    .line 204
    new-array v7, v2, [Ljava/lang/Object;

    .line 205
    .line 206
    const/4 v8, 0x0

    .line 207
    aput-object v5, v7, v8

    .line 208
    .line 209
    invoke-interface {v0, v1, v7}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 210
    .line 211
    .line 212
    sget-object v0, Lnfk;->a:Lqpc;

    .line 213
    .line 214
    invoke-static {v0}, Lqpg;->g(Lqpc;)Z

    .line 215
    .line 216
    .line 217
    invoke-static {}, Lskh;->a()Z

    .line 218
    .line 219
    .line 220
    move-result v0

    .line 221
    new-instance v1, Lkrp;

    .line 222
    .line 223
    const/4 v5, 0x2

    .line 224
    invoke-direct {v1, p0, v0, v5}, Lkrp;-><init>(Ljava/lang/Object;ZI)V

    .line 225
    .line 226
    .line 227
    sget-object v7, Lskh;->a:Lqpc;

    .line 228
    .line 229
    new-instance v9, Lqpf;

    .line 230
    .line 231
    invoke-virtual {v7}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 232
    .line 233
    .line 234
    move-result-object v7

    .line 235
    const/4 v10, 0x0

    .line 236
    invoke-direct {v9, v2, v1, v10, v7}, Lqpf;-><init>(ZLjava/lang/Runnable;Ljava/lang/Runnable;Ljava/lang/Class;)V

    .line 237
    .line 238
    .line 239
    iput-object v9, p0, Lnfm;->d:Lqpd;

    .line 240
    .line 241
    sget-object p0, Lnqi;->a:Lnqi;

    .line 242
    .line 243
    invoke-virtual {v9, p0}, Lqpd;->e(Ljava/util/concurrent/Executor;)V

    .line 244
    .line 245
    .line 246
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 247
    .line 248
    .line 249
    move-result-wide v9

    .line 250
    sub-long/2addr v9, v3

    .line 251
    invoke-virtual {v6}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 252
    .line 253
    .line 254
    move-result-object p0

    .line 255
    check-cast p0, Lqhw;

    .line 256
    .line 257
    if-eqz v0, :cond_3

    .line 258
    .line 259
    sget-object v0, Lnfl;->a:Lnfl;

    .line 260
    .line 261
    goto :goto_0

    .line 262
    :cond_3
    sget-object v0, Lnfl;->b:Lnfl;

    .line 263
    .line 264
    :goto_0
    invoke-interface {p0, v0, v9, v10}, Lqhw;->p(Lqif;J)V

    .line 265
    .line 266
    .line 267
    invoke-virtual {v6}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 268
    .line 269
    .line 270
    move-result-object p0

    .line 271
    check-cast p0, Lqhw;

    .line 272
    .line 273
    sget-object v0, Lnfh;->b:Lnfh;

    .line 274
    .line 275
    invoke-static {v3, v4}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 276
    .line 277
    .line 278
    move-result-object v1

    .line 279
    invoke-static {v9, v10}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 280
    .line 281
    .line 282
    move-result-object v3

    .line 283
    new-array v4, v5, [Ljava/lang/Object;

    .line 284
    .line 285
    aput-object v1, v4, v8

    .line 286
    .line 287
    aput-object v3, v4, v2

    .line 288
    .line 289
    invoke-interface {p0, v0, v4}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 290
    .line 291
    .line 292
    :cond_4
    :goto_1
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 293
    .line 294
    .line 295
    return-void

    .line 296
    :catchall_0
    move-exception p0

    .line 297
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 298
    .line 299
    .line 300
    throw p0
.end method

.method public final onTrimMemory(I)V
    .locals 4

    .line 1
    invoke-super {p0, p1}, Lpmy;->onTrimMemory(I)V

    .line 2
    .line 3
    .line 4
    const/16 p0, 0x14

    .line 5
    .line 6
    if-eq p1, p0, :cond_0

    .line 7
    .line 8
    sget p0, Lqht;->a:I

    .line 9
    .line 10
    sget-object p0, Lqhw;->e:Ljava/util/concurrent/atomic/AtomicReference;

    .line 11
    .line 12
    invoke-virtual {p0}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    check-cast p0, Lqhw;

    .line 17
    .line 18
    sget-object v0, Lqit;->x:Lqit;

    .line 19
    .line 20
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 21
    .line 22
    .line 23
    move-result-object v1

    .line 24
    const/4 v2, 0x1

    .line 25
    new-array v2, v2, [Ljava/lang/Object;

    .line 26
    .line 27
    const/4 v3, 0x0

    .line 28
    aput-object v1, v2, v3

    .line 29
    .line 30
    invoke-interface {p0, v0, v2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 31
    .line 32
    .line 33
    sget-object p0, Lnfm;->a:Lxhg;

    .line 34
    .line 35
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 36
    .line 37
    .line 38
    move-result-object p0

    .line 39
    check-cast p0, Lxhd;

    .line 40
    .line 41
    const/16 v0, 0x111

    .line 42
    .line 43
    const-string v1, "AppBase.java"

    .line 44
    .line 45
    const-string v2, "com/google/android/libraries/inputmethod/application/impl/AppBase"

    .line 46
    .line 47
    const-string v3, "onTrimMemory"

    .line 48
    .line 49
    invoke-interface {p0, v2, v3, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 50
    .line 51
    .line 52
    move-result-object p0

    .line 53
    check-cast p0, Lxhd;

    .line 54
    .line 55
    const-string v0, "onTrimMemory(): %d"

    .line 56
    .line 57
    invoke-interface {p0, v0, p1}, Lxhd;->u(Ljava/lang/String;I)V

    .line 58
    .line 59
    .line 60
    :cond_0
    invoke-static {p1}, Lqcp;->a(I)V

    .line 61
    .line 62
    .line 63
    return-void
.end method
