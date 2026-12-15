.class public final Liur;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lotf;


# static fields
.field public static final a:Lxhg;

.field public static final b:Ljava/util/concurrent/atomic/AtomicInteger;


# instance fields
.field public final c:Liuw;

.field public volatile d:Livg;

.field public e:Lycb;

.field public final f:Lqhw;

.field public final g:Livf;

.field public final h:Lrfj;

.field private final i:Lycf;

.field private final j:Ljava/lang/Object;

.field private k:Lqco;

.field private l:Lycb;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/ondevicegenai/AiCoreHandler"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Liur;->a:Lxhg;

    .line 8
    .line 9
    new-instance v0, Ljava/util/concurrent/atomic/AtomicInteger;

    .line 10
    .line 11
    const/4 v1, 0x0

    .line 12
    invoke-direct {v0, v1}, Ljava/util/concurrent/atomic/AtomicInteger;-><init>(I)V

    .line 13
    .line 14
    .line 15
    sput-object v0, Liur;->b:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 16
    .line 17
    return-void
.end method

.method public constructor <init>(Lqhw;)V
    .locals 5

    .line 1
    new-instance v0, Liuw;

    .line 2
    .line 3
    invoke-direct {v0}, Liuw;-><init>()V

    .line 4
    .line 5
    .line 6
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 7
    .line 8
    .line 9
    move-result-object v1

    .line 10
    invoke-virtual {v1}, Lnqa;->f()Lycf;

    .line 11
    .line 12
    .line 13
    move-result-object v1

    .line 14
    new-instance v2, Livf;

    .line 15
    .line 16
    invoke-direct {v2}, Livf;-><init>()V

    .line 17
    .line 18
    .line 19
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 20
    .line 21
    .line 22
    new-instance v3, Ljava/lang/Object;

    .line 23
    .line 24
    invoke-direct {v3}, Ljava/lang/Object;-><init>()V

    .line 25
    .line 26
    .line 27
    iput-object v3, p0, Liur;->j:Ljava/lang/Object;

    .line 28
    .line 29
    sget-object v3, Lxed;->a:Lwyx;

    .line 30
    .line 31
    invoke-static {v3}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 32
    .line 33
    .line 34
    move-result-object v3

    .line 35
    iput-object v3, p0, Liur;->e:Lycb;

    .line 36
    .line 37
    sget-object v3, Lybx;->a:Lycb;

    .line 38
    .line 39
    iput-object v3, p0, Liur;->l:Lycb;

    .line 40
    .line 41
    sget-object v3, Livs;->s:Lomh;

    .line 42
    .line 43
    const/4 v4, 0x2

    .line 44
    invoke-static {v3, v4}, Lrfj;->n(Lomh;I)Lrfj;

    .line 45
    .line 46
    .line 47
    move-result-object v3

    .line 48
    iput-object v3, p0, Liur;->h:Lrfj;

    .line 49
    .line 50
    iput-object v1, p0, Liur;->i:Lycf;

    .line 51
    .line 52
    iput-object v0, p0, Liur;->c:Liuw;

    .line 53
    .line 54
    iput-object v2, p0, Liur;->g:Livf;

    .line 55
    .line 56
    iput-object p1, p0, Liur;->f:Lqhw;

    .line 57
    .line 58
    return-void
.end method

.method public static i(Ljava/lang/String;)Lovw;
    .locals 3

    .line 1
    invoke-virtual {p0}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-static {v0}, Lrqg;->a(Ljava/lang/String;)Lrqf;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    iget v1, v0, Lrqf;->a:I

    .line 10
    .line 11
    const/4 v2, 0x1

    .line 12
    if-ne v1, v2, :cond_0

    .line 13
    .line 14
    iget-boolean v0, v0, Lrqf;->b:Z

    .line 15
    .line 16
    if-eqz v0, :cond_0

    .line 17
    .line 18
    sget-object p0, Lovw;->x:Lovw;

    .line 19
    .line 20
    goto :goto_0

    .line 21
    :cond_0
    invoke-static {p0}, Lnrp;->ar(Ljava/lang/String;)I

    .line 22
    .line 23
    .line 24
    move-result p0

    .line 25
    const/16 v0, 0xc8

    .line 26
    .line 27
    if-gt p0, v0, :cond_1

    .line 28
    .line 29
    sget-object p0, Lovw;->a:Lovw;

    .line 30
    .line 31
    goto :goto_0

    .line 32
    :cond_1
    sget-object p0, Lovw;->q:Lovw;

    .line 33
    .line 34
    :goto_0
    return-object p0
.end method

.method public static k()Lskw;
    .locals 2

    .line 1
    invoke-static {}, Lphf;->d()Lskw;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    iget-object v1, v0, Lskw;->g:Ljava/lang/String;

    .line 8
    .line 9
    if-nez v1, :cond_1

    .line 10
    .line 11
    :cond_0
    sget-object v0, Lskw;->e:Lskw;

    .line 12
    .line 13
    :cond_1
    return-object v0
.end method

.method public static q(Ljava/lang/String;)Lj$/time/Duration;
    .locals 2

    .line 1
    invoke-static {p0}, Lnrp;->ar(Ljava/lang/String;)I

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    mul-int/lit16 p0, p0, 0xc8

    .line 6
    .line 7
    div-int/lit16 p0, p0, 0xc8

    .line 8
    .line 9
    add-int/lit8 p0, p0, 0x64

    .line 10
    .line 11
    int-to-long v0, p0

    .line 12
    invoke-static {v0, v1}, Lj$/time/Duration;->ofSeconds(J)Lj$/time/Duration;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    return-object p0
.end method

.method private static t(Ljava/lang/String;Z)Lj$/time/Duration;
    .locals 0

    .line 1
    if-eqz p1, :cond_0

    .line 2
    .line 3
    sget-object p0, Livs;->h:Lomh;

    .line 4
    .line 5
    invoke-interface {p0}, Lomh;->g()Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    check-cast p0, Ljava/lang/Long;

    .line 10
    .line 11
    invoke-virtual {p0}, Ljava/lang/Long;->longValue()J

    .line 12
    .line 13
    .line 14
    move-result-wide p0

    .line 15
    invoke-static {p0, p1}, Lj$/time/Duration;->ofSeconds(J)Lj$/time/Duration;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    goto :goto_0

    .line 20
    :cond_0
    invoke-static {p0}, Lnrp;->ar(Ljava/lang/String;)I

    .line 21
    .line 22
    .line 23
    move-result p0

    .line 24
    mul-int/lit8 p0, p0, 0x14

    .line 25
    .line 26
    div-int/lit16 p0, p0, 0xc8

    .line 27
    .line 28
    add-int/lit8 p0, p0, 0xa

    .line 29
    .line 30
    int-to-long p0, p0

    .line 31
    invoke-static {p0, p1}, Lj$/time/Duration;->ofSeconds(J)Lj$/time/Duration;

    .line 32
    .line 33
    .line 34
    move-result-object p0

    .line 35
    :goto_0
    return-object p0
.end method


# virtual methods
.method public final synthetic a()Lovr;
    .locals 0

    .line 1
    sget-object p0, Lovr;->a:Lovr;

    .line 2
    .line 3
    return-object p0
.end method

.method public final b(Landroid/content/Context;)Lycb;
    .locals 3

    .line 1
    iget-object v0, p0, Liur;->h:Lrfj;

    .line 2
    .line 3
    invoke-static {}, Liur;->k()Lskw;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    invoke-virtual {v0, v1}, Lrfh;->k(Ljava/lang/Object;)Z

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    if-nez v0, :cond_0

    .line 12
    .line 13
    sget-object p0, Losd;->c:Losd;

    .line 14
    .line 15
    invoke-static {p0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    goto :goto_0

    .line 20
    :cond_0
    iget-object v0, p0, Liur;->c:Liuw;

    .line 21
    .line 22
    iget-object v1, p0, Liur;->f:Lqhw;

    .line 23
    .line 24
    iget-object p0, p0, Liur;->i:Lycf;

    .line 25
    .line 26
    invoke-virtual {v0, p1, v1, p0}, Liuw;->a(Landroid/content/Context;Lqhw;Lycf;)Livg;

    .line 27
    .line 28
    .line 29
    move-result-object p1

    .line 30
    invoke-static {}, Liur;->k()Lskw;

    .line 31
    .line 32
    .line 33
    move-result-object v0

    .line 34
    invoke-interface {p1, v0}, Livg;->a(Lskw;)Lycb;

    .line 35
    .line 36
    .line 37
    move-result-object v0

    .line 38
    new-instance v1, Liup;

    .line 39
    .line 40
    const/4 v2, 0x2

    .line 41
    invoke-direct {v1, p1, v2}, Liup;-><init>(Ljava/lang/Object;I)V

    .line 42
    .line 43
    .line 44
    invoke-interface {v0, v1, p0}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 45
    .line 46
    .line 47
    move-object p0, v0

    .line 48
    :goto_0
    return-object p0
.end method

.method public final c(Landroid/content/Context;Lwyx;Landroid/view/inputmethod/EditorInfo;Lotd;)Lycb;
    .locals 0

    .line 1
    invoke-static {}, Lovv;->r()Lovt;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    sget-object p1, Lovw;->b:Lovw;

    .line 6
    .line 7
    invoke-virtual {p0, p1}, Lovt;->c(Lovw;)V

    .line 8
    .line 9
    .line 10
    sget-object p1, Lovr;->c:Lovr;

    .line 11
    .line 12
    invoke-virtual {p0, p1}, Lovt;->b(Lovr;)V

    .line 13
    .line 14
    .line 15
    invoke-virtual {p0}, Lovt;->a()Lovv;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    invoke-static {p0}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 20
    .line 21
    .line 22
    move-result-object p0

    .line 23
    invoke-static {p0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 24
    .line 25
    .line 26
    move-result-object p0

    .line 27
    return-object p0
.end method

.method public final close()V
    .locals 1

    .line 1
    iget-object v0, p0, Liur;->g:Livf;

    .line 2
    .line 3
    invoke-virtual {v0}, Livf;->f()V

    .line 4
    .line 5
    .line 6
    invoke-virtual {p0}, Liur;->p()V

    .line 7
    .line 8
    .line 9
    iget-object v0, p0, Liur;->k:Lqco;

    .line 10
    .line 11
    if-eqz v0, :cond_0

    .line 12
    .line 13
    invoke-virtual {v0}, Lqco;->e()V

    .line 14
    .line 15
    .line 16
    :cond_0
    iget-object p0, p0, Liur;->h:Lrfj;

    .line 17
    .line 18
    invoke-static {p0}, Lnia;->a(Ljava/lang/AutoCloseable;)V

    .line 19
    .line 20
    .line 21
    return-void
.end method

.method public final synthetic d(Landroid/content/Context;Lwyx;Landroid/view/inputmethod/EditorInfo;Lotd;Lote;)Lycb;
    .locals 0

    .line 1
    invoke-interface {p0, p1, p2, p3, p4}, Lotf;->c(Landroid/content/Context;Lwyx;Landroid/view/inputmethod/EditorInfo;Lotd;)Lycb;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final e(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;Landroid/view/inputmethod/EditorInfo;Lskw;Lyxf;Lrmc;Lote;)Lycb;
    .locals 12

    .line 1
    iget-object p3, p0, Liur;->h:Lrfj;

    .line 2
    .line 3
    invoke-static {}, Liur;->k()Lskw;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-virtual {p3, v0}, Lrfh;->k(Ljava/lang/Object;)Z

    .line 8
    .line 9
    .line 10
    move-result p3

    .line 11
    if-nez p3, :cond_0

    .line 12
    .line 13
    invoke-static {}, Lovv;->r()Lovt;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    sget-object p1, Lovw;->k:Lovw;

    .line 18
    .line 19
    invoke-virtual {p0, p1}, Lovt;->c(Lovw;)V

    .line 20
    .line 21
    .line 22
    sget-object p1, Lovr;->c:Lovr;

    .line 23
    .line 24
    invoke-virtual {p0, p1}, Lovt;->b(Lovr;)V

    .line 25
    .line 26
    .line 27
    invoke-virtual {p0}, Lovt;->a()Lovv;

    .line 28
    .line 29
    .line 30
    move-result-object p0

    .line 31
    invoke-static {p0}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 32
    .line 33
    .line 34
    move-result-object p0

    .line 35
    invoke-static {p0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 36
    .line 37
    .line 38
    move-result-object p0

    .line 39
    return-object p0

    .line 40
    :cond_0
    invoke-static {p2}, Liur;->i(Ljava/lang/String;)Lovw;

    .line 41
    .line 42
    .line 43
    move-result-object p3

    .line 44
    sget-object v0, Lovw;->a:Lovw;

    .line 45
    .line 46
    if-eq p3, v0, :cond_1

    .line 47
    .line 48
    invoke-static {}, Lovv;->r()Lovt;

    .line 49
    .line 50
    .line 51
    move-result-object p0

    .line 52
    invoke-virtual {p0, p3}, Lovt;->c(Lovw;)V

    .line 53
    .line 54
    .line 55
    sget-object p1, Lovr;->c:Lovr;

    .line 56
    .line 57
    invoke-virtual {p0, p1}, Lovt;->b(Lovr;)V

    .line 58
    .line 59
    .line 60
    invoke-virtual {p0}, Lovt;->a()Lovv;

    .line 61
    .line 62
    .line 63
    move-result-object p0

    .line 64
    invoke-static {p0}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 65
    .line 66
    .line 67
    move-result-object p0

    .line 68
    invoke-static {p0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 69
    .line 70
    .line 71
    move-result-object p0

    .line 72
    return-object p0

    .line 73
    :cond_1
    invoke-static {p1}, Liuz;->d(Landroid/content/Context;)V

    .line 74
    .line 75
    .line 76
    const-string p3, "OnDeviceProofread.GenerateResponse"

    .line 77
    .line 78
    invoke-static {p3}, Lrxk;->a(Ljava/lang/String;)I

    .line 79
    .line 80
    .line 81
    move-result v4

    .line 82
    invoke-virtual/range {p0 .. p1}, Liur;->h(Landroid/content/Context;)Livg;

    .line 83
    .line 84
    .line 85
    iget-object p1, p0, Liur;->e:Lycb;

    .line 86
    .line 87
    const/4 v0, 0x0

    .line 88
    if-eqz p1, :cond_2

    .line 89
    .line 90
    invoke-interface {p1}, Lycb;->isDone()Z

    .line 91
    .line 92
    .line 93
    move-result p1

    .line 94
    if-nez p1, :cond_2

    .line 95
    .line 96
    iget-object p1, p0, Liur;->e:Lycb;

    .line 97
    .line 98
    invoke-interface {p1, v0}, Lycb;->cancel(Z)Z

    .line 99
    .line 100
    .line 101
    :cond_2
    iget-object p1, p0, Liur;->g:Livf;

    .line 102
    .line 103
    sget-object v1, Lovu;->e:Lovu;

    .line 104
    .line 105
    move-object/from16 v3, p7

    .line 106
    .line 107
    invoke-virtual {p1, p2, v1, v3}, Livf;->a(Ljava/lang/String;Lovu;Lrmc;)Lwyx;

    .line 108
    .line 109
    .line 110
    move-result-object p1

    .line 111
    if-nez p1, :cond_5

    .line 112
    .line 113
    iget-object p1, p0, Liur;->f:Lqhw;

    .line 114
    .line 115
    sget-object v2, Loss;->d:Loss;

    .line 116
    .line 117
    const/4 v5, 0x1

    .line 118
    new-array v6, v5, [Ljava/lang/Object;

    .line 119
    .line 120
    sget-object v7, Lovr;->c:Lovr;

    .line 121
    .line 122
    aput-object v7, v6, v0

    .line 123
    .line 124
    invoke-interface {p1, v2, v6}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 125
    .line 126
    .line 127
    iget-object v6, p0, Liur;->d:Livg;

    .line 128
    .line 129
    if-nez v6, :cond_3

    .line 130
    .line 131
    invoke-static {p3, v0}, Lrxk;->c(Ljava/lang/String;I)V

    .line 132
    .line 133
    .line 134
    invoke-static {}, Lovv;->r()Lovt;

    .line 135
    .line 136
    .line 137
    move-result-object p1

    .line 138
    sget-object p3, Lovw;->k:Lovw;

    .line 139
    .line 140
    invoke-virtual {p1, p3}, Lovt;->c(Lovw;)V

    .line 141
    .line 142
    .line 143
    invoke-virtual {p1}, Lovt;->a()Lovv;

    .line 144
    .line 145
    .line 146
    move-result-object p1

    .line 147
    invoke-static {p1}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 148
    .line 149
    .line 150
    move-result-object p1

    .line 151
    invoke-static {p1}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 152
    .line 153
    .line 154
    move-result-object p1

    .line 155
    goto :goto_0

    .line 156
    :cond_3
    sget-object p3, Lota;->c:Lota;

    .line 157
    .line 158
    invoke-interface {p1, p3}, Lqhw;->e(Lqif;)Lqib;

    .line 159
    .line 160
    .line 161
    move-result-object p1

    .line 162
    if-eqz p8, :cond_4

    .line 163
    .line 164
    move v0, v5

    .line 165
    :cond_4
    invoke-static {}, Liur;->k()Lskw;

    .line 166
    .line 167
    .line 168
    move-result-object v8

    .line 169
    invoke-static {p2, v0}, Liur;->t(Ljava/lang/String;Z)Lj$/time/Duration;

    .line 170
    .line 171
    .line 172
    move-result-object v10

    .line 173
    move-object v7, p2

    .line 174
    move-object/from16 v9, p6

    .line 175
    .line 176
    move-object/from16 v11, p8

    .line 177
    .line 178
    invoke-interface/range {v6 .. v11}, Livg;->c(Ljava/lang/String;Lskw;Lyxf;Lj$/time/Duration;Lote;)Lycb;

    .line 179
    .line 180
    .line 181
    move-result-object p3

    .line 182
    invoke-virtual {p0, p2, p3, p1, v1}, Liur;->o(Ljava/lang/String;Lycb;Lqib;Lovu;)Lybv;

    .line 183
    .line 184
    .line 185
    move-result-object p1

    .line 186
    :goto_0
    iput-object p1, p0, Liur;->e:Lycb;

    .line 187
    .line 188
    invoke-virtual {p0}, Liur;->n()V

    .line 189
    .line 190
    .line 191
    iget-object p1, p0, Liur;->e:Lycb;

    .line 192
    .line 193
    new-instance v0, Lfsu;

    .line 194
    .line 195
    const/4 v5, 0x2

    .line 196
    move-object v1, p0

    .line 197
    move-object v2, p2

    .line 198
    invoke-direct/range {v0 .. v5}, Lfsu;-><init>(Liur;Ljava/lang/String;Lrmc;II)V

    .line 199
    .line 200
    .line 201
    sget-object p2, Lyav;->a:Lyav;

    .line 202
    .line 203
    invoke-static {p1, v0, p2}, Lxku;->au(Lycb;Lybn;Ljava/util/concurrent/Executor;)V

    .line 204
    .line 205
    .line 206
    iget-object p0, p0, Liur;->e:Lycb;

    .line 207
    .line 208
    goto :goto_1

    .line 209
    :cond_5
    invoke-static {p1}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 210
    .line 211
    .line 212
    move-result-object p0

    .line 213
    :goto_1
    return-object p0
.end method

.method public final f(Ljava/lang/String;Lwyx;Landroid/view/inputmethod/EditorInfo;Lyxf;Landroid/content/Context;Lrmc;Lote;)Lycb;
    .locals 13

    .line 1
    iget-object v2, p0, Liur;->h:Lrfj;

    .line 2
    .line 3
    invoke-static {}, Liur;->k()Lskw;

    .line 4
    .line 5
    .line 6
    move-result-object v3

    .line 7
    invoke-virtual {v2, v3}, Lrfh;->k(Ljava/lang/Object;)Z

    .line 8
    .line 9
    .line 10
    move-result v2

    .line 11
    if-eqz v2, :cond_6

    .line 12
    .line 13
    move-object v2, p2

    .line 14
    check-cast v2, Lxed;

    .line 15
    .line 16
    iget v2, v2, Lxed;->d:I

    .line 17
    .line 18
    const/4 v3, 0x1

    .line 19
    if-eq v2, v3, :cond_0

    .line 20
    .line 21
    invoke-static {}, Lovv;->r()Lovt;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    sget-object v0, Lovw;->q:Lovw;

    .line 26
    .line 27
    invoke-virtual {p0, v0}, Lovt;->c(Lovw;)V

    .line 28
    .line 29
    .line 30
    sget-object v0, Lovr;->c:Lovr;

    .line 31
    .line 32
    invoke-virtual {p0, v0}, Lovt;->b(Lovr;)V

    .line 33
    .line 34
    .line 35
    invoke-virtual {p0}, Lovt;->a()Lovv;

    .line 36
    .line 37
    .line 38
    move-result-object p0

    .line 39
    invoke-static {p0}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 40
    .line 41
    .line 42
    move-result-object p0

    .line 43
    invoke-static {p0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 44
    .line 45
    .line 46
    move-result-object p0

    .line 47
    return-object p0

    .line 48
    :cond_0
    invoke-static {p1}, Liur;->i(Ljava/lang/String;)Lovw;

    .line 49
    .line 50
    .line 51
    move-result-object v2

    .line 52
    sget-object v4, Lovw;->a:Lovw;

    .line 53
    .line 54
    if-eq v2, v4, :cond_1

    .line 55
    .line 56
    invoke-static {}, Lovv;->r()Lovt;

    .line 57
    .line 58
    .line 59
    move-result-object p0

    .line 60
    invoke-virtual {p0, v2}, Lovt;->c(Lovw;)V

    .line 61
    .line 62
    .line 63
    sget-object v0, Lovr;->c:Lovr;

    .line 64
    .line 65
    invoke-virtual {p0, v0}, Lovt;->b(Lovr;)V

    .line 66
    .line 67
    .line 68
    invoke-virtual {p0}, Lovt;->a()Lovv;

    .line 69
    .line 70
    .line 71
    move-result-object p0

    .line 72
    invoke-static {p0}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 73
    .line 74
    .line 75
    move-result-object p0

    .line 76
    invoke-static {p0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 77
    .line 78
    .line 79
    move-result-object p0

    .line 80
    return-object p0

    .line 81
    :cond_1
    invoke-static/range {p5 .. p5}, Liuz;->d(Landroid/content/Context;)V

    .line 82
    .line 83
    .line 84
    const-string v2, "OnDeviceProofread.GenerateResponse"

    .line 85
    .line 86
    invoke-static {v2}, Lrxk;->a(Ljava/lang/String;)I

    .line 87
    .line 88
    .line 89
    move-result v7

    .line 90
    move-object/from16 v4, p5

    .line 91
    .line 92
    invoke-virtual {p0, v4}, Liur;->h(Landroid/content/Context;)Livg;

    .line 93
    .line 94
    .line 95
    iget-object v4, p0, Liur;->e:Lycb;

    .line 96
    .line 97
    const/4 v5, 0x0

    .line 98
    if-eqz v4, :cond_2

    .line 99
    .line 100
    invoke-interface {v4}, Lycb;->isDone()Z

    .line 101
    .line 102
    .line 103
    move-result v4

    .line 104
    if-nez v4, :cond_2

    .line 105
    .line 106
    iget-object v4, p0, Liur;->e:Lycb;

    .line 107
    .line 108
    invoke-interface {v4, v5}, Lycb;->cancel(Z)Z

    .line 109
    .line 110
    .line 111
    :cond_2
    invoke-virtual {p2, v5}, Lwyx;->get(I)Ljava/lang/Object;

    .line 112
    .line 113
    .line 114
    move-result-object v0

    .line 115
    move-object v4, v0

    .line 116
    check-cast v4, Lovu;

    .line 117
    .line 118
    iget-object v0, p0, Liur;->g:Livf;

    .line 119
    .line 120
    move-object/from16 v8, p6

    .line 121
    .line 122
    invoke-virtual {v0, p1, v4, v8}, Livf;->a(Ljava/lang/String;Lovu;Lrmc;)Lwyx;

    .line 123
    .line 124
    .line 125
    move-result-object v0

    .line 126
    if-nez v0, :cond_5

    .line 127
    .line 128
    iget-object v0, p0, Liur;->f:Lqhw;

    .line 129
    .line 130
    sget-object v6, Loss;->d:Loss;

    .line 131
    .line 132
    new-array v9, v3, [Ljava/lang/Object;

    .line 133
    .line 134
    sget-object v10, Lovr;->c:Lovr;

    .line 135
    .line 136
    aput-object v10, v9, v5

    .line 137
    .line 138
    invoke-interface {v0, v6, v9}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 139
    .line 140
    .line 141
    iget-object v6, p0, Liur;->d:Livg;

    .line 142
    .line 143
    if-nez v6, :cond_3

    .line 144
    .line 145
    invoke-static {v2, v5}, Lrxk;->c(Ljava/lang/String;I)V

    .line 146
    .line 147
    .line 148
    invoke-static {}, Lovv;->r()Lovt;

    .line 149
    .line 150
    .line 151
    move-result-object v0

    .line 152
    sget-object v2, Lovw;->k:Lovw;

    .line 153
    .line 154
    invoke-virtual {v0, v2}, Lovt;->c(Lovw;)V

    .line 155
    .line 156
    .line 157
    invoke-virtual {v0}, Lovt;->a()Lovv;

    .line 158
    .line 159
    .line 160
    move-result-object v0

    .line 161
    invoke-static {v0}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 162
    .line 163
    .line 164
    move-result-object v0

    .line 165
    invoke-static {v0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 166
    .line 167
    .line 168
    move-result-object v0

    .line 169
    move-object v3, v4

    .line 170
    goto :goto_1

    .line 171
    :cond_3
    sget-object v2, Lovu;->a:Lovu;

    .line 172
    .line 173
    invoke-virtual {v4}, Lovu;->ordinal()I

    .line 174
    .line 175
    .line 176
    move-result v2

    .line 177
    packed-switch v2, :pswitch_data_0

    .line 178
    .line 179
    .line 180
    sget-object v2, Liur;->a:Lxhg;

    .line 181
    .line 182
    invoke-virtual {v2}, Lxgw;->d()Lxhu;

    .line 183
    .line 184
    .line 185
    move-result-object v2

    .line 186
    check-cast v2, Lxhd;

    .line 187
    .line 188
    const/16 v9, 0x1c4

    .line 189
    .line 190
    const-string v10, "AiCoreHandler.java"

    .line 191
    .line 192
    const-string v11, "com/google/android/apps/inputmethod/libs/ondevicegenai/AiCoreHandler"

    .line 193
    .line 194
    const-string v12, "getRespondTimerTypeForStyle"

    .line 195
    .line 196
    invoke-interface {v2, v11, v12, v9, v10}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 197
    .line 198
    .line 199
    move-result-object v2

    .line 200
    check-cast v2, Lxhd;

    .line 201
    .line 202
    iget v9, v4, Lovu;->p:I

    .line 203
    .line 204
    const-string v10, "Unsupported rewrite style: %d"

    .line 205
    .line 206
    invoke-interface {v2, v10, v9}, Lxhd;->u(Ljava/lang/String;I)V

    .line 207
    .line 208
    .line 209
    sget-object v2, Lota;->c:Lota;

    .line 210
    .line 211
    goto :goto_0

    .line 212
    :pswitch_0
    sget-object v2, Lota;->i:Lota;

    .line 213
    .line 214
    goto :goto_0

    .line 215
    :pswitch_1
    sget-object v2, Lota;->f:Lota;

    .line 216
    .line 217
    goto :goto_0

    .line 218
    :pswitch_2
    sget-object v2, Lota;->j:Lota;

    .line 219
    .line 220
    goto :goto_0

    .line 221
    :pswitch_3
    sget-object v2, Lota;->e:Lota;

    .line 222
    .line 223
    goto :goto_0

    .line 224
    :pswitch_4
    sget-object v2, Lota;->g:Lota;

    .line 225
    .line 226
    goto :goto_0

    .line 227
    :pswitch_5
    sget-object v2, Lota;->h:Lota;

    .line 228
    .line 229
    :goto_0
    invoke-interface {v0, v2}, Lqhw;->e(Lqif;)Lqib;

    .line 230
    .line 231
    .line 232
    move-result-object v9

    .line 233
    if-nez p7, :cond_4

    .line 234
    .line 235
    move v3, v5

    .line 236
    :cond_4
    invoke-static {}, Liur;->k()Lskw;

    .line 237
    .line 238
    .line 239
    move-result-object v2

    .line 240
    invoke-static {p1, v3}, Liur;->t(Ljava/lang/String;Z)Lj$/time/Duration;

    .line 241
    .line 242
    .line 243
    move-result-object v5

    .line 244
    move-object v1, p1

    .line 245
    move-object/from16 v3, p4

    .line 246
    .line 247
    move-object v0, v6

    .line 248
    move-object/from16 v6, p7

    .line 249
    .line 250
    invoke-interface/range {v0 .. v6}, Livg;->d(Ljava/lang/String;Lskw;Lyxf;Lovu;Lj$/time/Duration;Lote;)Lycb;

    .line 251
    .line 252
    .line 253
    move-result-object v0

    .line 254
    move-object v3, v4

    .line 255
    invoke-virtual {p0, p1, v0, v9, v3}, Liur;->o(Ljava/lang/String;Lycb;Lqib;Lovu;)Lybv;

    .line 256
    .line 257
    .line 258
    move-result-object v0

    .line 259
    :goto_1
    iput-object v0, p0, Liur;->e:Lycb;

    .line 260
    .line 261
    invoke-virtual {p0}, Liur;->n()V

    .line 262
    .line 263
    .line 264
    iget-object v9, p0, Liur;->e:Lycb;

    .line 265
    .line 266
    new-instance v0, Liuq;

    .line 267
    .line 268
    const/4 v6, 0x0

    .line 269
    move-object v1, p0

    .line 270
    move-object v2, p1

    .line 271
    move v5, v7

    .line 272
    move-object v4, v8

    .line 273
    invoke-direct/range {v0 .. v6}, Liuq;-><init>(Liur;Ljava/lang/String;Lovu;Lrmc;II)V

    .line 274
    .line 275
    .line 276
    sget-object v2, Lyav;->a:Lyav;

    .line 277
    .line 278
    invoke-static {v9, v0, v2}, Lxku;->au(Lycb;Lybn;Ljava/util/concurrent/Executor;)V

    .line 279
    .line 280
    .line 281
    iget-object p0, p0, Liur;->e:Lycb;

    .line 282
    .line 283
    goto :goto_2

    .line 284
    :cond_5
    invoke-static {v0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 285
    .line 286
    .line 287
    move-result-object p0

    .line 288
    goto :goto_2

    .line 289
    :cond_6
    invoke-static {}, Lovv;->r()Lovt;

    .line 290
    .line 291
    .line 292
    move-result-object p0

    .line 293
    sget-object v0, Lovw;->k:Lovw;

    .line 294
    .line 295
    invoke-virtual {p0, v0}, Lovt;->c(Lovw;)V

    .line 296
    .line 297
    .line 298
    sget-object v0, Lovr;->c:Lovr;

    .line 299
    .line 300
    invoke-virtual {p0, v0}, Lovt;->b(Lovr;)V

    .line 301
    .line 302
    .line 303
    invoke-virtual {p0}, Lovt;->a()Lovv;

    .line 304
    .line 305
    .line 306
    move-result-object p0

    .line 307
    invoke-static {p0}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 308
    .line 309
    .line 310
    move-result-object p0

    .line 311
    invoke-static {p0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 312
    .line 313
    .line 314
    move-result-object p0

    .line 315
    :goto_2
    return-object p0

    .line 316
    nop

    .line 317
    :pswitch_data_0
    .packed-switch 0x5
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method

.method public final synthetic g(Ljava/lang/String;Lwyx;Landroid/view/inputmethod/EditorInfo;Lyxf;Landroid/content/Context;Lrmc;Lwyx;Lote;)Lycb;
    .locals 0

    .line 1
    move-object p7, p8

    .line 2
    invoke-interface/range {p0 .. p7}, Lotf;->f(Ljava/lang/String;Lwyx;Landroid/view/inputmethod/EditorInfo;Lyxf;Landroid/content/Context;Lrmc;Lote;)Lycb;

    .line 3
    .line 4
    .line 5
    move-result-object p0

    .line 6
    return-object p0
.end method

.method public final h(Landroid/content/Context;)Livg;
    .locals 4

    .line 1
    iget-object v0, p0, Liur;->d:Livg;

    .line 2
    .line 3
    if-nez v0, :cond_1

    .line 4
    .line 5
    iget-object v1, p0, Liur;->j:Ljava/lang/Object;

    .line 6
    .line 7
    monitor-enter v1

    .line 8
    :try_start_0
    iget-object v0, p0, Liur;->d:Livg;

    .line 9
    .line 10
    if-nez v0, :cond_0

    .line 11
    .line 12
    iget-object v0, p0, Liur;->c:Liuw;

    .line 13
    .line 14
    iget-object v2, p0, Liur;->f:Lqhw;

    .line 15
    .line 16
    iget-object v3, p0, Liur;->i:Lycf;

    .line 17
    .line 18
    invoke-virtual {v0, p1, v2, v3}, Liuw;->a(Landroid/content/Context;Lqhw;Lycf;)Livg;

    .line 19
    .line 20
    .line 21
    move-result-object p1

    .line 22
    iput-object p1, p0, Liur;->d:Livg;

    .line 23
    .line 24
    move-object v0, p1

    .line 25
    :cond_0
    monitor-exit v1

    .line 26
    goto :goto_1

    .line 27
    :goto_0
    monitor-exit v1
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
    return-object v0
.end method

.method public final j()Ljava/lang/String;
    .locals 2

    .line 1
    iget-object p0, p0, Liur;->d:Livg;

    .line 2
    .line 3
    if-nez p0, :cond_0

    .line 4
    .line 5
    const-string p0, "null"

    .line 6
    .line 7
    goto :goto_0

    .line 8
    :cond_0
    invoke-virtual {p0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    invoke-virtual {p0}, Ljava/lang/Class;->getSimpleName()Ljava/lang/String;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    :goto_0
    const/4 v0, 0x1

    .line 17
    new-array v0, v0, [Ljava/lang/Object;

    .line 18
    .line 19
    const/4 v1, 0x0

    .line 20
    aput-object p0, v0, v1

    .line 21
    .line 22
    const-string p0, "AiCoreService: %s"

    .line 23
    .line 24
    invoke-static {p0, v0}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 25
    .line 26
    .line 27
    move-result-object p0

    .line 28
    return-object p0
.end method

.method public final l(Landroid/content/Context;)Lycb;
    .locals 1

    .line 1
    invoke-virtual {p0, p1}, Liur;->h(Landroid/content/Context;)Livg;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-static {}, Liur;->k()Lskw;

    .line 6
    .line 7
    .line 8
    move-result-object p1

    .line 9
    const/4 v0, 0x1

    .line 10
    invoke-interface {p0, p1, v0}, Livg;->b(Lskw;Z)Lycb;

    .line 11
    .line 12
    .line 13
    move-result-object p0

    .line 14
    return-object p0
.end method

.method public final m()V
    .locals 2

    .line 1
    new-instance v0, Lirf;

    .line 2
    .line 3
    const/16 v1, 0x8

    .line 4
    .line 5
    invoke-direct {v0, p0, v1}, Lirf;-><init>(Ljava/lang/Object;I)V

    .line 6
    .line 7
    .line 8
    invoke-static {v0}, Lpjh;->o(Ljava/util/function/Consumer;)Lqco;

    .line 9
    .line 10
    .line 11
    move-result-object v0

    .line 12
    iput-object v0, p0, Liur;->k:Lqco;

    .line 13
    .line 14
    return-void
.end method

.method public final n()V
    .locals 6

    .line 1
    iget-object v0, p0, Liur;->l:Lycb;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-interface {v0, v1}, Lycb;->cancel(Z)Z

    .line 5
    .line 6
    .line 7
    sget-object v0, Livs;->o:Lomh;

    .line 8
    .line 9
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    check-cast v0, Ljava/lang/Long;

    .line 14
    .line 15
    invoke-virtual {v0}, Ljava/lang/Long;->longValue()J

    .line 16
    .line 17
    .line 18
    move-result-wide v2

    .line 19
    const-wide/16 v4, 0x0

    .line 20
    .line 21
    cmp-long v0, v2, v4

    .line 22
    .line 23
    if-gtz v0, :cond_0

    .line 24
    .line 25
    iget-object v0, p0, Liur;->e:Lycb;

    .line 26
    .line 27
    if-eqz v0, :cond_1

    .line 28
    .line 29
    new-instance v1, Liup;

    .line 30
    .line 31
    const/4 v2, 0x1

    .line 32
    invoke-direct {v1, p0, v2}, Liup;-><init>(Ljava/lang/Object;I)V

    .line 33
    .line 34
    .line 35
    sget-object p0, Lnqi;->b:Lnqi;

    .line 36
    .line 37
    invoke-interface {v0, v1, p0}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 38
    .line 39
    .line 40
    goto :goto_0

    .line 41
    :cond_0
    sget-object v0, Lnqi;->b:Lnqi;

    .line 42
    .line 43
    new-instance v4, Liuo;

    .line 44
    .line 45
    invoke-direct {v4, p0, v1}, Liuo;-><init>(Ljava/lang/Object;I)V

    .line 46
    .line 47
    .line 48
    sget-object v1, Ljava/util/concurrent/TimeUnit;->SECONDS:Ljava/util/concurrent/TimeUnit;

    .line 49
    .line 50
    invoke-interface {v0, v4, v2, v3, v1}, Lycf;->b(Ljava/util/concurrent/Callable;JLjava/util/concurrent/TimeUnit;)Lycd;

    .line 51
    .line 52
    .line 53
    move-result-object v0

    .line 54
    iput-object v0, p0, Liur;->l:Lycb;

    .line 55
    .line 56
    :cond_1
    :goto_0
    return-void
.end method

.method public final o(Ljava/lang/String;Lycb;Lqib;Lovu;)Lybv;
    .locals 6

    .line 1
    invoke-static {p2}, Lybv;->v(Lycb;)Lybv;

    .line 2
    .line 3
    .line 4
    move-result-object p2

    .line 5
    new-instance v0, Lgql;

    .line 6
    .line 7
    const/16 v4, 0x8

    .line 8
    .line 9
    const/4 v5, 0x0

    .line 10
    move-object v2, p1

    .line 11
    move-object v1, p3

    .line 12
    move-object v3, p4

    .line 13
    invoke-direct/range {v0 .. v5}, Lgql;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[S)V

    .line 14
    .line 15
    .line 16
    sget-object p1, Lyav;->a:Lyav;

    .line 17
    .line 18
    invoke-virtual {p2, v0, p1}, Lybv;->w(Lwqz;Ljava/util/concurrent/Executor;)Lybv;

    .line 19
    .line 20
    .line 21
    move-result-object p2

    .line 22
    new-instance p3, Lepo;

    .line 23
    .line 24
    const/16 p4, 0x13

    .line 25
    .line 26
    invoke-direct {p3, p0, v1, p4}, Lepo;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 27
    .line 28
    .line 29
    const-class p0, Ljava/lang/Throwable;

    .line 30
    .line 31
    invoke-virtual {p2, p0, p3, p1}, Lybv;->u(Ljava/lang/Class;Lyah;Ljava/util/concurrent/Executor;)Lybv;

    .line 32
    .line 33
    .line 34
    move-result-object p0

    .line 35
    return-object p0
.end method

.method public final p()V
    .locals 2

    .line 1
    iget-object v0, p0, Liur;->j:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    iget-object v1, p0, Liur;->d:Livg;

    .line 5
    .line 6
    if-eqz v1, :cond_0

    .line 7
    .line 8
    iget-object v1, p0, Liur;->d:Livg;

    .line 9
    .line 10
    invoke-static {v1}, Lnia;->a(Ljava/lang/AutoCloseable;)V

    .line 11
    .line 12
    .line 13
    const/4 v1, 0x0

    .line 14
    iput-object v1, p0, Liur;->d:Livg;

    .line 15
    .line 16
    :cond_0
    monitor-exit v0

    .line 17
    return-void

    .line 18
    :goto_0
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 19
    throw p0

    .line 20
    :catchall_0
    move-exception p0

    .line 21
    goto :goto_0
.end method

.method public final r()V
    .locals 0

    .line 1
    iget-object p0, p0, Liur;->g:Livf;

    .line 2
    .line 3
    invoke-virtual {p0}, Livf;->f()V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final synthetic s(Landroid/content/Context;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final v()Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method
