.class public final Litq;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lacsc;


# static fields
.field public static final a:Ljava/util/concurrent/atomic/AtomicReference;

.field static final b:Ljava/util/concurrent/atomic/AtomicReference;

.field public static final c:Lxhg;

.field private static final m:Lipn;


# instance fields
.field public final d:Lite;

.field public final e:Lacsc;

.field public final f:Lqhw;

.field public final g:Ljava/util/concurrent/Executor;

.field public final h:Ljava/util/concurrent/atomic/AtomicBoolean;

.field public final i:Ljava/util/concurrent/atomic/AtomicBoolean;

.field public final j:Ljava/util/concurrent/atomic/AtomicBoolean;

.field public final k:Ljava/util/concurrent/atomic/AtomicInteger;

.field public final l:Liqf;

.field private final n:Lipk;

.field private final o:Ldis;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    new-instance v0, Ljava/util/concurrent/atomic/AtomicReference;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/util/concurrent/atomic/AtomicReference;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Litq;->a:Ljava/util/concurrent/atomic/AtomicReference;

    .line 7
    .line 8
    new-instance v0, Ljava/util/concurrent/atomic/AtomicReference;

    .line 9
    .line 10
    sget-object v1, Lkxw;->a:Lkxw;

    .line 11
    .line 12
    invoke-direct {v0, v1}, Ljava/util/concurrent/atomic/AtomicReference;-><init>(Ljava/lang/Object;)V

    .line 13
    .line 14
    .line 15
    sput-object v0, Litq;->b:Ljava/util/concurrent/atomic/AtomicReference;

    .line 16
    .line 17
    new-instance v0, Litp;

    .line 18
    .line 19
    invoke-direct {v0}, Lipn;-><init>()V

    .line 20
    .line 21
    .line 22
    sput-object v0, Litq;->m:Lipn;

    .line 23
    .line 24
    const-string v0, "com/google/android/apps/inputmethod/libs/nga/impl/service/OrationRequestObserver"

    .line 25
    .line 26
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 27
    .line 28
    .line 29
    move-result-object v0

    .line 30
    sput-object v0, Litq;->c:Lxhg;

    .line 31
    .line 32
    return-void
.end method

.method public constructor <init>(Lite;Liqf;Lacsc;Lipk;Ldis;Lqhw;Ljava/util/concurrent/Executor;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 5
    .line 6
    invoke-direct {v0}, Ljava/util/concurrent/atomic/AtomicBoolean;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Litq;->h:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 10
    .line 11
    new-instance v0, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 12
    .line 13
    invoke-direct {v0}, Ljava/util/concurrent/atomic/AtomicBoolean;-><init>()V

    .line 14
    .line 15
    .line 16
    iput-object v0, p0, Litq;->i:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 17
    .line 18
    new-instance v0, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 19
    .line 20
    invoke-direct {v0}, Ljava/util/concurrent/atomic/AtomicBoolean;-><init>()V

    .line 21
    .line 22
    .line 23
    iput-object v0, p0, Litq;->j:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 24
    .line 25
    new-instance v0, Ljava/util/concurrent/atomic/AtomicInteger;

    .line 26
    .line 27
    const/4 v1, 0x0

    .line 28
    invoke-direct {v0, v1}, Ljava/util/concurrent/atomic/AtomicInteger;-><init>(I)V

    .line 29
    .line 30
    .line 31
    iput-object v0, p0, Litq;->k:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 32
    .line 33
    iput-object p1, p0, Litq;->d:Lite;

    .line 34
    .line 35
    iput-object p2, p0, Litq;->l:Liqf;

    .line 36
    .line 37
    new-instance p1, Litr;

    .line 38
    .line 39
    invoke-direct {p1, p3}, Litr;-><init>(Lacsc;)V

    .line 40
    .line 41
    .line 42
    iput-object p1, p0, Litq;->e:Lacsc;

    .line 43
    .line 44
    iput-object p4, p0, Litq;->n:Lipk;

    .line 45
    .line 46
    iput-object p5, p0, Litq;->o:Ldis;

    .line 47
    .line 48
    iput-object p6, p0, Litq;->f:Lqhw;

    .line 49
    .line 50
    iput-object p7, p0, Litq;->g:Ljava/util/concurrent/Executor;

    .line 51
    .line 52
    return-void
.end method

.method public static d()Litq;
    .locals 1

    .line 1
    sget-object v0, Litq;->a:Ljava/util/concurrent/atomic/AtomicReference;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Litq;

    .line 8
    .line 9
    return-object v0
.end method

.method private static i(Ljava/lang/Runnable;)V
    .locals 1

    .line 1
    sget-object v0, Lnqi;->b:Lnqi;

    .line 2
    .line 3
    invoke-interface {v0, p0}, Lycf;->execute(Ljava/lang/Runnable;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method private final j(ZLjava/lang/Runnable;)V
    .locals 6

    .line 1
    iget-object v0, p0, Litq;->k:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicInteger;->incrementAndGet()I

    .line 4
    .line 5
    .line 6
    new-instance v0, Lfjf;

    .line 7
    .line 8
    const/4 v4, 0x5

    .line 9
    const/4 v5, 0x0

    .line 10
    move-object v1, p0

    .line 11
    move v3, p1

    .line 12
    move-object v2, p2

    .line 13
    invoke-direct/range {v0 .. v5}, Lfjf;-><init>(Ljava/lang/Object;Ljava/lang/Object;ZI[B)V

    .line 14
    .line 15
    .line 16
    invoke-static {v0}, Litq;->i(Ljava/lang/Runnable;)V

    .line 17
    .line 18
    .line 19
    return-void
.end method

.method private final k()V
    .locals 1

    .line 1
    sget-object v0, Litq;->a:Ljava/util/concurrent/atomic/AtomicReference;

    .line 2
    .line 3
    invoke-static {v0, p0}, La;->y(Ljava/util/concurrent/atomic/AtomicReference;Ljava/lang/Object;)Z

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a()V
    .locals 1

    .line 1
    iget-object v0, p0, Litq;->k:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicInteger;->get()I

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-lez v0, :cond_0

    .line 8
    .line 9
    invoke-direct {p0}, Litq;->k()V

    .line 10
    .line 11
    .line 12
    goto :goto_0

    .line 13
    :cond_0
    sget-object v0, Lkyp;->k:Lkyp;

    .line 14
    .line 15
    invoke-virtual {p0, v0}, Litq;->e(Lkyp;)V

    .line 16
    .line 17
    .line 18
    :goto_0
    return-void
.end method

.method public final b(Ljava/lang/Throwable;)V
    .locals 7

    .line 1
    sget-object v0, Litq;->c:Lxhg;

    .line 2
    .line 3
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    const/16 v4, 0x177

    .line 8
    .line 9
    const-string v5, "OrationRequestObserver.java"

    .line 10
    .line 11
    const-string v1, "gRPC error [SDG]"

    .line 12
    .line 13
    const-string v2, "com/google/android/apps/inputmethod/libs/nga/impl/service/OrationRequestObserver"

    .line 14
    .line 15
    const-string v3, "onError"

    .line 16
    .line 17
    move-object v6, p1

    .line 18
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 19
    .line 20
    .line 21
    sget-object p1, Lkyp;->l:Lkyp;

    .line 22
    .line 23
    invoke-virtual {p0, p1}, Litq;->e(Lkyp;)V

    .line 24
    .line 25
    .line 26
    return-void
.end method

.method public final synthetic c(Ljava/lang/Object;)V
    .locals 9

    .line 1
    check-cast p1, Lkza;

    .line 2
    .line 3
    iget v0, p1, Lkza;->c:I

    .line 4
    .line 5
    invoke-static {v0}, Lkvl;->g(I)I

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    const/4 v2, 0x0

    .line 10
    if-eqz v1, :cond_9

    .line 11
    .line 12
    add-int/lit8 v1, v1, -0x1

    .line 13
    .line 14
    const-string v3, "OrationRequestObserver.java"

    .line 15
    .line 16
    const-string v4, "com/google/android/apps/inputmethod/libs/nga/impl/service/OrationRequestObserver"

    .line 17
    .line 18
    const/4 v5, 0x2

    .line 19
    const/4 v6, 0x1

    .line 20
    packed-switch v1, :pswitch_data_0

    .line 21
    .line 22
    .line 23
    sget-object p0, Litq;->c:Lxhg;

    .line 24
    .line 25
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 26
    .line 27
    .line 28
    move-result-object p0

    .line 29
    check-cast p0, Lxhd;

    .line 30
    .line 31
    const-string p1, "onNext"

    .line 32
    .line 33
    const/16 v0, 0xe8

    .line 34
    .line 35
    invoke-interface {p0, v4, p1, v0, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 36
    .line 37
    .line 38
    move-result-object p0

    .line 39
    check-cast p0, Lxhd;

    .line 40
    .line 41
    const-string p1, "Received OrationRequest message without update. [SDG]"

    .line 42
    .line 43
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 44
    .line 45
    .line 46
    return-void

    .line 47
    :pswitch_0
    new-instance v0, Liov;

    .line 48
    .line 49
    const/16 v1, 0x11

    .line 50
    .line 51
    invoke-direct {v0, p0, p1, v1}, Liov;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 52
    .line 53
    .line 54
    invoke-static {v0}, Litq;->i(Ljava/lang/Runnable;)V

    .line 55
    .line 56
    .line 57
    return-void

    .line 58
    :pswitch_1
    const/16 v1, 0x8

    .line 59
    .line 60
    if-ne v0, v1, :cond_0

    .line 61
    .line 62
    iget-object v0, p1, Lkza;->d:Ljava/lang/Object;

    .line 63
    .line 64
    check-cast v0, Lkzm;

    .line 65
    .line 66
    goto :goto_0

    .line 67
    :cond_0
    sget-object v0, Lkzm;->a:Lkzm;

    .line 68
    .line 69
    :goto_0
    iget-object v1, p0, Litq;->o:Ldis;

    .line 70
    .line 71
    sget-object v2, Lsni;->p:Lsni;

    .line 72
    .line 73
    iget v3, v0, Lkzm;->c:I

    .line 74
    .line 75
    invoke-static {v3}, Lkzn;->b(I)Lkzn;

    .line 76
    .line 77
    .line 78
    move-result-object v3

    .line 79
    if-nez v3, :cond_1

    .line 80
    .line 81
    sget-object v3, Lkzn;->z:Lkzn;

    .line 82
    .line 83
    :cond_1
    iget-object v1, v1, Ldis;->a:Ljava/lang/Object;

    .line 84
    .line 85
    iget-boolean v0, v0, Lkzm;->d:Z

    .line 86
    .line 87
    invoke-static {v0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 88
    .line 89
    .line 90
    move-result-object v0

    .line 91
    new-array v4, v5, [Ljava/lang/Object;

    .line 92
    .line 93
    const/4 v5, 0x0

    .line 94
    aput-object v3, v4, v5

    .line 95
    .line 96
    aput-object v0, v4, v6

    .line 97
    .line 98
    invoke-interface {v1, v2, v4}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 99
    .line 100
    .line 101
    invoke-virtual {p0, p1}, Litq;->g(Lkza;)V

    .line 102
    .line 103
    .line 104
    return-void

    .line 105
    :pswitch_2
    new-instance v0, Liov;

    .line 106
    .line 107
    const/16 v1, 0x10

    .line 108
    .line 109
    invoke-direct {v0, p0, p1, v1}, Liov;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 110
    .line 111
    .line 112
    invoke-static {v0}, Litq;->i(Ljava/lang/Runnable;)V

    .line 113
    .line 114
    .line 115
    return-void

    .line 116
    :pswitch_3
    const/4 v1, 0x4

    .line 117
    if-ne v0, v1, :cond_2

    .line 118
    .line 119
    iget-object v0, p1, Lkza;->d:Ljava/lang/Object;

    .line 120
    .line 121
    check-cast v0, Lkyz;

    .line 122
    .line 123
    goto :goto_1

    .line 124
    :cond_2
    sget-object v0, Lkyz;->a:Lkyz;

    .line 125
    .line 126
    :goto_1
    iget v1, v0, Lkyz;->b:I

    .line 127
    .line 128
    invoke-static {v1}, La;->at(I)I

    .line 129
    .line 130
    .line 131
    move-result v7

    .line 132
    add-int/lit8 v8, v7, -0x1

    .line 133
    .line 134
    if-eqz v7, :cond_8

    .line 135
    .line 136
    if-eqz v8, :cond_6

    .line 137
    .line 138
    const-wide/16 v2, 0x0

    .line 139
    .line 140
    if-eq v8, v6, :cond_4

    .line 141
    .line 142
    if-ne v8, v5, :cond_7

    .line 143
    .line 144
    iget-object v4, p0, Litq;->n:Lipk;

    .line 145
    .line 146
    if-ne v1, v5, :cond_3

    .line 147
    .line 148
    iget-object v0, v0, Lkyz;->c:Ljava/lang/Object;

    .line 149
    .line 150
    check-cast v0, Ljava/lang/Long;

    .line 151
    .line 152
    invoke-virtual {v0}, Ljava/lang/Long;->longValue()J

    .line 153
    .line 154
    .line 155
    move-result-wide v2

    .line 156
    :cond_3
    invoke-virtual {v4, v2, v3}, Lipk;->a(J)V

    .line 157
    .line 158
    .line 159
    goto :goto_3

    .line 160
    :cond_4
    iget-object v4, p0, Litq;->n:Lipk;

    .line 161
    .line 162
    if-ne v1, v6, :cond_5

    .line 163
    .line 164
    iget-object v0, v0, Lkyz;->c:Ljava/lang/Object;

    .line 165
    .line 166
    check-cast v0, Ljava/lang/Long;

    .line 167
    .line 168
    invoke-virtual {v0}, Ljava/lang/Long;->longValue()J

    .line 169
    .line 170
    .line 171
    move-result-wide v0

    .line 172
    goto :goto_2

    .line 173
    :cond_5
    move-wide v0, v2

    .line 174
    :goto_2
    iget-wide v5, v4, Lipk;->d:J

    .line 175
    .line 176
    cmp-long v2, v5, v2

    .line 177
    .line 178
    if-gez v2, :cond_7

    .line 179
    .line 180
    iput-wide v0, v4, Lipk;->d:J

    .line 181
    .line 182
    goto :goto_3

    .line 183
    :cond_6
    sget-object v0, Litq;->c:Lxhg;

    .line 184
    .line 185
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 186
    .line 187
    .line 188
    move-result-object v0

    .line 189
    check-cast v0, Lxhd;

    .line 190
    .line 191
    const-string v1, "handleLatencyEvent"

    .line 192
    .line 193
    const/16 v2, 0x156

    .line 194
    .line 195
    invoke-interface {v0, v4, v1, v2, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 196
    .line 197
    .line 198
    move-result-object v0

    .line 199
    check-cast v0, Lxhd;

    .line 200
    .line 201
    const-string v1, "Received empty OrationLatencyEvent [SDG]"

    .line 202
    .line 203
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 204
    .line 205
    .line 206
    :cond_7
    :goto_3
    invoke-virtual {p0, p1}, Litq;->g(Lkza;)V

    .line 207
    .line 208
    .line 209
    goto :goto_4

    .line 210
    :cond_8
    throw v2

    .line 211
    :pswitch_4
    iget-boolean v0, p1, Lkza;->e:Z

    .line 212
    .line 213
    new-instance v1, Liov;

    .line 214
    .line 215
    const/16 v2, 0xf

    .line 216
    .line 217
    invoke-direct {v1, p0, p1, v2}, Liov;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 218
    .line 219
    .line 220
    invoke-direct {p0, v0, v1}, Litq;->j(ZLjava/lang/Runnable;)V

    .line 221
    .line 222
    .line 223
    goto :goto_4

    .line 224
    :pswitch_5
    iget-boolean v0, p1, Lkza;->e:Z

    .line 225
    .line 226
    new-instance v1, Lito;

    .line 227
    .line 228
    invoke-direct {v1, p0, p1}, Lito;-><init>(Litq;Lkza;)V

    .line 229
    .line 230
    .line 231
    invoke-direct {p0, v0, v1}, Litq;->j(ZLjava/lang/Runnable;)V

    .line 232
    .line 233
    .line 234
    goto :goto_4

    .line 235
    :pswitch_6
    iget-object v0, p0, Litq;->g:Ljava/util/concurrent/Executor;

    .line 236
    .line 237
    sget-object v1, Litq;->m:Lipn;

    .line 238
    .line 239
    invoke-virtual {v1, v0}, Lipn;->c(Ljava/util/concurrent/Executor;)V

    .line 240
    .line 241
    .line 242
    iget-boolean v0, p1, Lkza;->e:Z

    .line 243
    .line 244
    new-instance v1, Litn;

    .line 245
    .line 246
    invoke-direct {v1, p0, p1}, Litn;-><init>(Litq;Lkza;)V

    .line 247
    .line 248
    .line 249
    invoke-direct {p0, v0, v1}, Litq;->j(ZLjava/lang/Runnable;)V

    .line 250
    .line 251
    .line 252
    :goto_4
    return-void

    .line 253
    :cond_9
    throw v2

    .line 254
    nop

    .line 255
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method

.method public final e(Lkyp;)V
    .locals 1

    .line 1
    sget-object v0, Lacdg;->b:Lacdg;

    .line 2
    .line 3
    invoke-virtual {p0, p1, v0}, Litq;->f(Lkyp;Lacdg;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final f(Lkyp;Lacdg;)V
    .locals 6

    .line 1
    sget-object v0, Litq;->c:Lxhg;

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
    const/16 v1, 0x1b3

    .line 10
    .line 11
    const-string v2, "OrationRequestObserver.java"

    .line 12
    .line 13
    const-string v3, "com/google/android/apps/inputmethod/libs/nga/impl/service/OrationRequestObserver"

    .line 14
    .line 15
    const-string v4, "finishOration"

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
    const-string v1, "finishOration for %s [SDG]"

    .line 24
    .line 25
    invoke-virtual {p1}, Lkyp;->name()Ljava/lang/String;

    .line 26
    .line 27
    .line 28
    move-result-object v2

    .line 29
    invoke-interface {v0, v1, v2}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 30
    .line 31
    .line 32
    invoke-virtual {p0}, Litq;->h()V

    .line 33
    .line 34
    .line 35
    iget-object v0, p0, Litq;->i:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 36
    .line 37
    const/4 v1, 0x0

    .line 38
    const/4 v2, 0x1

    .line 39
    invoke-virtual {v0, v1, v2}, Ljava/util/concurrent/atomic/AtomicBoolean;->compareAndSet(ZZ)Z

    .line 40
    .line 41
    .line 42
    move-result v0

    .line 43
    if-eqz v0, :cond_0

    .line 44
    .line 45
    invoke-direct {p0}, Litq;->k()V

    .line 46
    .line 47
    .line 48
    new-instance v0, Lhrg;

    .line 49
    .line 50
    const/16 v4, 0xe

    .line 51
    .line 52
    const/4 v5, 0x0

    .line 53
    move-object v1, p0

    .line 54
    move-object v2, p1

    .line 55
    move-object v3, p2

    .line 56
    invoke-direct/range {v0 .. v5}, Lhrg;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[S)V

    .line 57
    .line 58
    .line 59
    iget-object p0, v1, Litq;->g:Ljava/util/concurrent/Executor;

    .line 60
    .line 61
    invoke-static {v0, p0}, Lxku;->al(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)Lycb;

    .line 62
    .line 63
    .line 64
    move-result-object p0

    .line 65
    const-string p1, "sending oration done"

    .line 66
    .line 67
    invoke-static {p1, p0}, Lirp;->a(Ljava/lang/String;Lycb;)V

    .line 68
    .line 69
    .line 70
    :cond_0
    return-void
.end method

.method public final g(Lkza;)V
    .locals 4

    .line 1
    iget v0, p1, Lkza;->b:I

    .line 2
    .line 3
    and-int/lit8 v0, v0, 0x1

    .line 4
    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    iget-object p0, p0, Litq;->e:Lacsc;

    .line 8
    .line 9
    sget-object v0, Lkzc;->a:Lkzc;

    .line 10
    .line 11
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    sget-object v1, Lkzb;->a:Lkzb;

    .line 16
    .line 17
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 18
    .line 19
    .line 20
    move-result-object v1

    .line 21
    iget-wide v2, p1, Lkza;->f:J

    .line 22
    .line 23
    invoke-virtual {v1}, Laawz;->O()V

    .line 24
    .line 25
    .line 26
    iget-object p1, v1, Laawz;->b:Laaxe;

    .line 27
    .line 28
    check-cast p1, Lkzb;

    .line 29
    .line 30
    iput-wide v2, p1, Lkzb;->b:J

    .line 31
    .line 32
    invoke-virtual {v0}, Laawz;->O()V

    .line 33
    .line 34
    .line 35
    iget-object p1, v0, Laawz;->b:Laaxe;

    .line 36
    .line 37
    check-cast p1, Lkzc;

    .line 38
    .line 39
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 40
    .line 41
    .line 42
    move-result-object v1

    .line 43
    check-cast v1, Lkzb;

    .line 44
    .line 45
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 46
    .line 47
    .line 48
    iput-object v1, p1, Lkzc;->c:Ljava/lang/Object;

    .line 49
    .line 50
    const/4 v1, 0x5

    .line 51
    iput v1, p1, Lkzc;->b:I

    .line 52
    .line 53
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 54
    .line 55
    .line 56
    move-result-object p1

    .line 57
    check-cast p1, Lkzc;

    .line 58
    .line 59
    invoke-interface {p0, p1}, Lacsc;->c(Ljava/lang/Object;)V

    .line 60
    .line 61
    .line 62
    :cond_0
    return-void
.end method

.method public final h()V
    .locals 4

    .line 1
    iget-object p0, p0, Litq;->h:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 2
    .line 3
    const/4 v0, 0x1

    .line 4
    invoke-virtual {p0, v0}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 5
    .line 6
    .line 7
    sget-object p0, Litq;->c:Lxhg;

    .line 8
    .line 9
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    check-cast p0, Lxhd;

    .line 14
    .line 15
    const/16 v0, 0x1c3

    .line 16
    .line 17
    const-string v1, "OrationRequestObserver.java"

    .line 18
    .line 19
    const-string v2, "com/google/android/apps/inputmethod/libs/nga/impl/service/OrationRequestObserver"

    .line 20
    .line 21
    const-string v3, "stopHandlingCommands"

    .line 22
    .line 23
    invoke-interface {p0, v2, v3, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 24
    .line 25
    .line 26
    move-result-object p0

    .line 27
    check-cast p0, Lxhd;

    .line 28
    .line 29
    const-string v0, "Oration is invalidated [SDG]"

    .line 30
    .line 31
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 32
    .line 33
    .line 34
    return-void
.end method
