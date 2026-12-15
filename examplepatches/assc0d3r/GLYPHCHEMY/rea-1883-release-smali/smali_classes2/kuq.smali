.class public final Lkuq;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lino;


# static fields
.field public static final a:Lxhg;


# instance fields
.field public final b:Ltli;

.field public final c:Lsmi;

.field public final d:Lktt;

.field public volatile e:Z

.field private final f:Lkuh;

.field private final g:Lqhw;

.field private final h:Lkto;

.field private volatile i:Lktf;

.field private j:Z

.field private k:Z

.field private l:Z

.field private final m:Ljava/lang/Runnable;

.field private final n:Lipb;

.field private volatile o:Lycb;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/voiceime/news3/SpeechRecognizerListener"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lkuq;->a:Lxhg;

    .line 8
    .line 9
    const-wide/16 v0, 0x5

    .line 10
    .line 11
    invoke-static {v0, v1}, Lj$/time/Duration;->ofSeconds(J)Lj$/time/Duration;

    .line 12
    .line 13
    .line 14
    return-void
.end method

.method public constructor <init>(Lktf;Lkuh;Lqhw;Ltli;Lsmi;Lktt;Ljava/lang/Runnable;Lipb;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    iput-boolean v0, p0, Lkuq;->j:Z

    .line 6
    .line 7
    const/4 v1, 0x1

    .line 8
    iput-boolean v1, p0, Lkuq;->k:Z

    .line 9
    .line 10
    iput-boolean v0, p0, Lkuq;->l:Z

    .line 11
    .line 12
    iput-boolean v0, p0, Lkuq;->e:Z

    .line 13
    .line 14
    iput-object p1, p0, Lkuq;->i:Lktf;

    .line 15
    .line 16
    iput-object p2, p0, Lkuq;->f:Lkuh;

    .line 17
    .line 18
    iput-object p3, p0, Lkuq;->g:Lqhw;

    .line 19
    .line 20
    iput-object p4, p0, Lkuq;->b:Ltli;

    .line 21
    .line 22
    iput-object p5, p0, Lkuq;->c:Lsmi;

    .line 23
    .line 24
    iput-object p6, p0, Lkuq;->d:Lktt;

    .line 25
    .line 26
    iput-object p8, p0, Lkuq;->n:Lipb;

    .line 27
    .line 28
    iget-object p1, p6, Lktt;->f:Lpgo;

    .line 29
    .line 30
    if-eqz p8, :cond_0

    .line 31
    .line 32
    if-eqz p1, :cond_0

    .line 33
    .line 34
    invoke-virtual {p1}, Lpgo;->o()Ljava/lang/CharSequence;

    .line 35
    .line 36
    .line 37
    move-result-object p1

    .line 38
    invoke-interface {p1}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 39
    .line 40
    .line 41
    move-result-object p1

    .line 42
    invoke-virtual {p8, p1}, Lipb;->b(Ljava/lang/String;)V

    .line 43
    .line 44
    .line 45
    :cond_0
    const/4 p1, 0x0

    .line 46
    iput-object p1, p0, Lkuq;->h:Lkto;

    .line 47
    .line 48
    iput-boolean v1, p0, Lkuq;->k:Z

    .line 49
    .line 50
    iput-object p7, p0, Lkuq;->m:Ljava/lang/Runnable;

    .line 51
    .line 52
    return-void
.end method

.method private final q()V
    .locals 0

    .line 1
    iget-object p0, p0, Lkuq;->n:Lipb;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0}, Lipb;->close()V

    .line 6
    .line 7
    .line 8
    :cond_0
    return-void
.end method

.method private final r()V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-boolean v0, p0, Lkuq;->e:Z

    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    iput-object v0, p0, Lkuq;->o:Lycb;

    .line 6
    .line 7
    iget-object p0, p0, Lkuq;->n:Lipb;

    .line 8
    .line 9
    if-eqz p0, :cond_0

    .line 10
    .line 11
    iget-object p0, p0, Lipb;->f:Liow;

    .line 12
    .line 13
    invoke-virtual {p0}, Liow;->c()V

    .line 14
    .line 15
    .line 16
    :cond_0
    return-void
.end method

.method private final s()V
    .locals 5

    .line 1
    iget-object p0, p0, Lkuq;->n:Lipb;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    iget-object v0, p0, Lipb;->h:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 6
    .line 7
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    if-nez v0, :cond_0

    .line 12
    .line 13
    invoke-static {}, Liox;->b()Z

    .line 14
    .line 15
    .line 16
    move-result v0

    .line 17
    if-eqz v0, :cond_0

    .line 18
    .line 19
    iget-object v0, p0, Lipb;->g:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 20
    .line 21
    const/4 v1, 0x1

    .line 22
    invoke-virtual {v0, v1}, Ljava/util/concurrent/atomic/AtomicBoolean;->getAndSet(Z)Z

    .line 23
    .line 24
    .line 25
    move-result v0

    .line 26
    if-nez v0, :cond_0

    .line 27
    .line 28
    sget-object v0, Lipb;->a:Lxhg;

    .line 29
    .line 30
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 31
    .line 32
    .line 33
    move-result-object v0

    .line 34
    check-cast v0, Lxhd;

    .line 35
    .line 36
    const/16 v1, 0xf4

    .line 37
    .line 38
    const-string v2, "P13nPostProcessor.java"

    .line 39
    .line 40
    const-string v3, "com/google/android/apps/inputmethod/libs/news3/recognition/p13n/P13nPostProcessor"

    .line 41
    .line 42
    const-string v4, "preWarm"

    .line 43
    .line 44
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 45
    .line 46
    .line 47
    move-result-object v0

    .line 48
    check-cast v0, Lxhd;

    .line 49
    .line 50
    const-string v1, "Scheduling preWarm [news3]"

    .line 51
    .line 52
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 53
    .line 54
    .line 55
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 56
    .line 57
    .line 58
    move-result-object v0

    .line 59
    iget-object v0, v0, Lnqa;->c:Lycf;

    .line 60
    .line 61
    new-instance v1, Lilk;

    .line 62
    .line 63
    const/4 v2, 0x6

    .line 64
    invoke-direct {v1, p0, v2}, Lilk;-><init>(Ljava/lang/Object;I)V

    .line 65
    .line 66
    .line 67
    invoke-interface {v0, v1}, Lycf;->execute(Ljava/lang/Runnable;)V

    .line 68
    .line 69
    .line 70
    :cond_0
    return-void
.end method

.method private final t()V
    .locals 3

    .line 1
    iget-object v0, p0, Lkuq;->b:Ltli;

    .line 2
    .line 3
    invoke-virtual {v0}, Ltli;->f()Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    iget-boolean v0, p0, Lkuq;->l:Z

    .line 10
    .line 11
    if-nez v0, :cond_0

    .line 12
    .line 13
    const/4 v0, 0x1

    .line 14
    iput-boolean v0, p0, Lkuq;->l:Z

    .line 15
    .line 16
    sget-object v0, Lnqi;->b:Lnqi;

    .line 17
    .line 18
    new-instance v1, Lksa;

    .line 19
    .line 20
    const/16 v2, 0x9

    .line 21
    .line 22
    invoke-direct {v1, p0, v2}, Lksa;-><init>(Ljava/lang/Object;I)V

    .line 23
    .line 24
    .line 25
    invoke-interface {v0, v1}, Lycf;->execute(Ljava/lang/Runnable;)V

    .line 26
    .line 27
    .line 28
    :cond_0
    return-void
.end method


# virtual methods
.method public final a()V
    .locals 0

    .line 1
    iget-object p0, p0, Lkuq;->m:Ljava/lang/Runnable;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V

    .line 6
    .line 7
    .line 8
    :cond_0
    return-void
.end method

.method public final b()V
    .locals 5

    .line 1
    sget-object v0, Lkuq;->a:Lxhg;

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
    const/16 v1, 0x81

    .line 10
    .line 11
    const-string v2, "SpeechRecognizerListener.java"

    .line 12
    .line 13
    const-string v3, "com/google/android/apps/inputmethod/libs/voiceime/news3/SpeechRecognizerListener"

    .line 14
    .line 15
    const-string v4, "onEndOfSpeech"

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
    const-string v1, "onEndOfSpeech [news3]"

    .line 24
    .line 25
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 26
    .line 27
    .line 28
    iget-object v0, p0, Lkuq;->i:Lktf;

    .line 29
    .line 30
    if-eqz v0, :cond_0

    .line 31
    .line 32
    invoke-interface {v0}, Lktf;->c()V

    .line 33
    .line 34
    .line 35
    invoke-interface {v0}, Lktf;->a()V

    .line 36
    .line 37
    .line 38
    :cond_0
    iget-object p0, p0, Lkuq;->f:Lkuh;

    .line 39
    .line 40
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 41
    .line 42
    .line 43
    move-result-wide v0

    .line 44
    iget-boolean v2, p0, Lkuh;->r:Z

    .line 45
    .line 46
    if-nez v2, :cond_1

    .line 47
    .line 48
    iput-wide v0, p0, Lkuh;->n:J

    .line 49
    .line 50
    :cond_1
    return-void
.end method

.method public final c()V
    .locals 5

    .line 1
    sget-object v0, Lkuq;->a:Lxhg;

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
    const/16 v1, 0x8c

    .line 10
    .line 11
    const-string v2, "SpeechRecognizerListener.java"

    .line 12
    .line 13
    const-string v3, "com/google/android/apps/inputmethod/libs/voiceime/news3/SpeechRecognizerListener"

    .line 14
    .line 15
    const-string v4, "onEndOfUtterance"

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
    const-string v1, "onEndOfUtterance [news3]"

    .line 24
    .line 25
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 26
    .line 27
    .line 28
    iget-object p0, p0, Lkuq;->i:Lktf;

    .line 29
    .line 30
    if-eqz p0, :cond_0

    .line 31
    .line 32
    invoke-interface {p0}, Lktf;->a()V

    .line 33
    .line 34
    .line 35
    :cond_0
    return-void
.end method

.method public final d(Ljava/lang/Throwable;)V
    .locals 12

    .line 1
    sget-object v0, Lkuq;->a:Lxhg;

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
    invoke-interface {v0, p1}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    check-cast v0, Lxhd;

    .line 14
    .line 15
    const/16 v1, 0x95

    .line 16
    .line 17
    const-string v2, "com/google/android/apps/inputmethod/libs/voiceime/news3/SpeechRecognizerListener"

    .line 18
    .line 19
    const-string v3, "onError"

    .line 20
    .line 21
    const-string v4, "SpeechRecognizerListener.java"

    .line 22
    .line 23
    invoke-interface {v0, v2, v3, v1, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 24
    .line 25
    .line 26
    move-result-object v0

    .line 27
    check-cast v0, Lxhd;

    .line 28
    .line 29
    const-string v1, "onError: error=%s [news3]"

    .line 30
    .line 31
    invoke-interface {v0, v1, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 32
    .line 33
    .line 34
    invoke-direct {p0}, Lkuq;->r()V

    .line 35
    .line 36
    .line 37
    invoke-direct {p0}, Lkuq;->t()V

    .line 38
    .line 39
    .line 40
    instance-of v0, p1, Lacdj;

    .line 41
    .line 42
    if-eqz v0, :cond_0

    .line 43
    .line 44
    sget-object p1, Lkte;->b:Lkte;

    .line 45
    .line 46
    goto/16 :goto_3

    .line 47
    .line 48
    :cond_0
    instance-of v0, p1, Liog;

    .line 49
    .line 50
    if-eqz v0, :cond_6

    .line 51
    .line 52
    check-cast p1, Liog;

    .line 53
    .line 54
    iget-object v0, p0, Lkuq;->d:Lktt;

    .line 55
    .line 56
    iget-boolean v0, v0, Lktt;->n:Z

    .line 57
    .line 58
    if-eqz v0, :cond_5

    .line 59
    .line 60
    sget-object v0, Lndf;->I:Lomh;

    .line 61
    .line 62
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 63
    .line 64
    .line 65
    move-result-object v0

    .line 66
    check-cast v0, Ljava/lang/Boolean;

    .line 67
    .line 68
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 69
    .line 70
    .line 71
    move-result v0

    .line 72
    if-eqz v0, :cond_5

    .line 73
    .line 74
    if-eqz p1, :cond_5

    .line 75
    .line 76
    sget v0, Lmpx;->a:I

    .line 77
    .line 78
    :goto_0
    if-eqz p1, :cond_3

    .line 79
    .line 80
    instance-of v0, p1, Lacdh;

    .line 81
    .line 82
    if-eqz v0, :cond_1

    .line 83
    .line 84
    check-cast p1, Lacdh;

    .line 85
    .line 86
    iget-object v0, p1, Lacdh;->a:Lacdg;

    .line 87
    .line 88
    iget-object p1, p1, Lacdh;->b:Lacca;

    .line 89
    .line 90
    invoke-static {v0, p1}, Lmpx;->a(Lacdg;Lacca;)Labeh;

    .line 91
    .line 92
    .line 93
    move-result-object p1

    .line 94
    goto :goto_1

    .line 95
    :cond_1
    instance-of v0, p1, Lacdj;

    .line 96
    .line 97
    if-eqz v0, :cond_2

    .line 98
    .line 99
    check-cast p1, Lacdj;

    .line 100
    .line 101
    iget-object v0, p1, Lacdj;->a:Lacdg;

    .line 102
    .line 103
    iget-object p1, p1, Lacdj;->b:Lacca;

    .line 104
    .line 105
    invoke-static {v0, p1}, Lmpx;->a(Lacdg;Lacca;)Labeh;

    .line 106
    .line 107
    .line 108
    move-result-object p1

    .line 109
    goto :goto_1

    .line 110
    :cond_2
    invoke-virtual {p1}, Ljava/lang/Throwable;->getCause()Ljava/lang/Throwable;

    .line 111
    .line 112
    .line 113
    move-result-object p1

    .line 114
    goto :goto_0

    .line 115
    :cond_3
    const/4 p1, 0x0

    .line 116
    :goto_1
    if-eqz p1, :cond_5

    .line 117
    .line 118
    invoke-static {}, Laawt;->a()Laawt;

    .line 119
    .line 120
    .line 121
    move-result-object v1

    .line 122
    iget-object p1, p1, Labeh;->d:Laaxu;

    .line 123
    .line 124
    invoke-interface {p1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 125
    .line 126
    .line 127
    move-result-object p1

    .line 128
    :goto_2
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 129
    .line 130
    .line 131
    move-result v0

    .line 132
    if-eqz v0, :cond_5

    .line 133
    .line 134
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 135
    .line 136
    .line 137
    move-result-object v0

    .line 138
    check-cast v0, Laavs;

    .line 139
    .line 140
    iget-object v5, v0, Laavs;->b:Ljava/lang/String;

    .line 141
    .line 142
    const-string v6, "type.googleapis.com/google.rpc.ErrorInfo"

    .line 143
    .line 144
    invoke-virtual {v5, v6}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 145
    .line 146
    .line 147
    move-result v5

    .line 148
    if-eqz v5, :cond_4

    .line 149
    .line 150
    :try_start_0
    iget-object v0, v0, Laavs;->c:Laawg;

    .line 151
    .line 152
    sget-object v5, Labeg;->a:Labeg;

    .line 153
    .line 154
    invoke-static {v5, v0, v1}, Laaxe;->v(Laaxe;Laawg;Laawt;)Laaxe;

    .line 155
    .line 156
    .line 157
    move-result-object v0

    .line 158
    check-cast v0, Labeg;

    .line 159
    .line 160
    iget-object v0, v0, Labeg;->b:Ljava/lang/String;

    .line 161
    .line 162
    const-string v5, "PER_DEVICE_QUOTA_EXCEEDED"

    .line 163
    .line 164
    invoke-virtual {v0, v5}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 165
    .line 166
    .line 167
    move-result v0
    :try_end_0
    .catch Laaya; {:try_start_0 .. :try_end_0} :catch_0

    .line 168
    if-eqz v0, :cond_4

    .line 169
    .line 170
    sget-object p1, Lkte;->d:Lkte;

    .line 171
    .line 172
    goto :goto_3

    .line 173
    :catch_0
    move-exception v0

    .line 174
    move-object v11, v0

    .line 175
    sget-object v0, Lkuq;->a:Lxhg;

    .line 176
    .line 177
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 178
    .line 179
    .line 180
    move-result-object v5

    .line 181
    const/16 v9, 0x1dd

    .line 182
    .line 183
    const-string v10, "SpeechRecognizerListener.java"

    .line 184
    .line 185
    const-string v6, "Failed to parse ErrorInfo from Status detail."

    .line 186
    .line 187
    const-string v7, "com/google/android/apps/inputmethod/libs/voiceime/news3/SpeechRecognizerListener"

    .line 188
    .line 189
    const-string v8, "isPerDeviceQuotaExhaustedError"

    .line 190
    .line 191
    invoke-static/range {v5 .. v11}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 192
    .line 193
    .line 194
    :cond_4
    goto :goto_2

    .line 195
    :cond_5
    sget-object p1, Lkte;->c:Lkte;

    .line 196
    .line 197
    goto :goto_3

    .line 198
    :cond_6
    invoke-virtual {p1}, Ljava/lang/Throwable;->getMessage()Ljava/lang/String;

    .line 199
    .line 200
    .line 201
    move-result-object p1

    .line 202
    const-string v0, "AUDIO"

    .line 203
    .line 204
    invoke-static {p1, v0}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 205
    .line 206
    .line 207
    move-result p1

    .line 208
    if-eqz p1, :cond_7

    .line 209
    .line 210
    sget-object p1, Lkte;->a:Lkte;

    .line 211
    .line 212
    goto :goto_3

    .line 213
    :cond_7
    sget-object p1, Lkte;->e:Lkte;

    .line 214
    .line 215
    :goto_3
    sget-object v0, Lkte;->e:Lkte;

    .line 216
    .line 217
    if-ne p1, v0, :cond_8

    .line 218
    .line 219
    iget-boolean v0, p0, Lkuq;->j:Z

    .line 220
    .line 221
    if-nez v0, :cond_8

    .line 222
    .line 223
    sget-object p1, Lkuq;->a:Lxhg;

    .line 224
    .line 225
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 226
    .line 227
    .line 228
    move-result-object p1

    .line 229
    check-cast p1, Lxhd;

    .line 230
    .line 231
    const-string v0, "handleStartFailure"

    .line 232
    .line 233
    const/16 v1, 0x198

    .line 234
    .line 235
    invoke-interface {p1, v2, v0, v1, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 236
    .line 237
    .line 238
    move-result-object p1

    .line 239
    check-cast p1, Lxhd;

    .line 240
    .line 241
    const-string v0, "Recognizer initialization failed [news3]"

    .line 242
    .line 243
    invoke-interface {p1, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 244
    .line 245
    .line 246
    iget-object p0, p0, Lkuq;->i:Lktf;

    .line 247
    .line 248
    if-eqz p0, :cond_a

    .line 249
    .line 250
    invoke-interface {p0}, Lktf;->f()V

    .line 251
    .line 252
    .line 253
    goto :goto_4

    .line 254
    :cond_8
    iget-object p0, p0, Lkuq;->i:Lktf;

    .line 255
    .line 256
    if-nez p0, :cond_9

    .line 257
    .line 258
    sget-object p0, Lkuq;->a:Lxhg;

    .line 259
    .line 260
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 261
    .line 262
    .line 263
    move-result-object p0

    .line 264
    check-cast p0, Lxhd;

    .line 265
    .line 266
    const/16 v0, 0xa1

    .line 267
    .line 268
    invoke-interface {p0, v2, v3, v0, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 269
    .line 270
    .line 271
    move-result-object p0

    .line 272
    check-cast p0, Lxhd;

    .line 273
    .line 274
    const-string v0, "Ignoring error %s after recognition terminated [news3]"

    .line 275
    .line 276
    invoke-interface {p0, v0, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 277
    .line 278
    .line 279
    goto :goto_4

    .line 280
    :cond_9
    invoke-interface {p0, p1}, Lktf;->b(Lkte;)V

    .line 281
    .line 282
    .line 283
    :cond_a
    :goto_4
    return-void
.end method

.method public final e()V
    .locals 7

    .line 1
    sget-object v0, Lkuq;->a:Lxhg;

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
    const/16 v1, 0x171

    .line 10
    .line 11
    const-string v2, "SpeechRecognizerListener.java"

    .line 12
    .line 13
    const-string v3, "com/google/android/apps/inputmethod/libs/voiceime/news3/SpeechRecognizerListener"

    .line 14
    .line 15
    const-string v4, "onHeartbeat"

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
    const-string v1, "onHeartbeat [news3]"

    .line 24
    .line 25
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 26
    .line 27
    .line 28
    iget-boolean v0, p0, Lkuq;->j:Z

    .line 29
    .line 30
    if-nez v0, :cond_1

    .line 31
    .line 32
    const/4 v0, 0x1

    .line 33
    iput-boolean v0, p0, Lkuq;->j:Z

    .line 34
    .line 35
    iget-object v0, p0, Lkuq;->f:Lkuh;

    .line 36
    .line 37
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 38
    .line 39
    .line 40
    move-result-wide v1

    .line 41
    iget-wide v3, v0, Lkuh;->e:J

    .line 42
    .line 43
    const-wide/16 v5, 0x0

    .line 44
    .line 45
    cmp-long v3, v3, v5

    .line 46
    .line 47
    if-lez v3, :cond_0

    .line 48
    .line 49
    iget-wide v3, v0, Lkuh;->f:J

    .line 50
    .line 51
    cmp-long v3, v3, v5

    .line 52
    .line 53
    if-gez v3, :cond_0

    .line 54
    .line 55
    iget-wide v3, v0, Lkuh;->e:J

    .line 56
    .line 57
    sub-long/2addr v1, v3

    .line 58
    iput-wide v1, v0, Lkuh;->f:J

    .line 59
    .line 60
    iget-object v1, v0, Lkuh;->p:Lqhw;

    .line 61
    .line 62
    sget-object v2, Lkrh;->x:Lkrh;

    .line 63
    .line 64
    iget-wide v3, v0, Lkuh;->f:J

    .line 65
    .line 66
    invoke-interface {v1, v2, v3, v4}, Lqhw;->p(Lqif;J)V

    .line 67
    .line 68
    .line 69
    :cond_0
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 70
    .line 71
    .line 72
    move-result-object v0

    .line 73
    new-instance v1, Lkqo;

    .line 74
    .line 75
    invoke-direct {v1}, Ljava/lang/Object;-><init>()V

    .line 76
    .line 77
    .line 78
    const-string v2, "S3FirstHeartbeatNotification.notifyFirstHeartbeat->NotificationCenter.notify"

    .line 79
    .line 80
    invoke-static {v2}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 81
    .line 82
    .line 83
    :try_start_0
    invoke-virtual {v0, v1}, Lqpm;->k(Lqph;)Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 84
    .line 85
    .line 86
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 87
    .line 88
    .line 89
    iget-object p0, p0, Lkuq;->i:Lktf;

    .line 90
    .line 91
    if-eqz p0, :cond_1

    .line 92
    .line 93
    invoke-interface {p0}, Lktf;->a()V

    .line 94
    .line 95
    .line 96
    goto :goto_0

    .line 97
    :catchall_0
    move-exception p0

    .line 98
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 99
    .line 100
    .line 101
    throw p0

    .line 102
    :cond_1
    :goto_0
    return-void
.end method

.method public final f(Lwyx;)V
    .locals 5

    .line 1
    sget-object v0, Lkuq;->a:Lxhg;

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
    const/16 v1, 0x117

    .line 10
    .line 11
    const-string v2, "SpeechRecognizerListener.java"

    .line 12
    .line 13
    const-string v3, "com/google/android/apps/inputmethod/libs/voiceime/news3/SpeechRecognizerListener"

    .line 14
    .line 15
    const-string v4, "onPartialResults"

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
    const-string v1, "onPartialResults [news3]"

    .line 24
    .line 25
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 26
    .line 27
    .line 28
    invoke-direct {p0}, Lkuq;->s()V

    .line 29
    .line 30
    .line 31
    invoke-virtual {p1}, Lwyx;->isEmpty()Z

    .line 32
    .line 33
    .line 34
    move-result v0

    .line 35
    if-nez v0, :cond_0

    .line 36
    .line 37
    const/4 v0, 0x0

    .line 38
    iput-boolean v0, p0, Lkuq;->k:Z

    .line 39
    .line 40
    iget-object v0, p0, Lkuq;->f:Lkuh;

    .line 41
    .line 42
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 43
    .line 44
    .line 45
    move-result-wide v1

    .line 46
    iget-boolean v3, v0, Lkuh;->r:Z

    .line 47
    .line 48
    if-nez v3, :cond_0

    .line 49
    .line 50
    iput-wide v1, v0, Lkuh;->m:J

    .line 51
    .line 52
    :cond_0
    invoke-virtual {p0, p1}, Lkuq;->o(Lwyx;)V

    .line 53
    .line 54
    .line 55
    return-void
.end method

.method public final g()V
    .locals 6

    .line 1
    sget-object v0, Lkuq;->a:Lxhg;

    .line 2
    .line 3
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    check-cast v1, Lxhd;

    .line 8
    .line 9
    const/16 v2, 0x132

    .line 10
    .line 11
    const-string v3, "com/google/android/apps/inputmethod/libs/voiceime/news3/SpeechRecognizerListener"

    .line 12
    .line 13
    const-string v4, "onRecognitionFinished"

    .line 14
    .line 15
    const-string v5, "SpeechRecognizerListener.java"

    .line 16
    .line 17
    invoke-interface {v1, v3, v4, v2, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 18
    .line 19
    .line 20
    move-result-object v1

    .line 21
    check-cast v1, Lxhd;

    .line 22
    .line 23
    const-string v2, "onRecognitionFinished [news3]"

    .line 24
    .line 25
    invoke-interface {v1, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 26
    .line 27
    .line 28
    iget-object v1, p0, Lkuq;->o:Lycb;

    .line 29
    .line 30
    if-eqz v1, :cond_0

    .line 31
    .line 32
    invoke-interface {v1}, Lycb;->isDone()Z

    .line 33
    .line 34
    .line 35
    move-result v2

    .line 36
    if-nez v2, :cond_0

    .line 37
    .line 38
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 39
    .line 40
    .line 41
    move-result-object v0

    .line 42
    check-cast v0, Lxhd;

    .line 43
    .line 44
    const/16 v2, 0x135

    .line 45
    .line 46
    invoke-interface {v0, v3, v4, v2, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 47
    .line 48
    .line 49
    move-result-object v0

    .line 50
    check-cast v0, Lxhd;

    .line 51
    .line 52
    const-string v2, "Deferring onRecognitionFinished until p13n completes [news3]"

    .line 53
    .line 54
    invoke-interface {v0, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 55
    .line 56
    .line 57
    const/4 v0, 0x1

    .line 58
    iput-boolean v0, p0, Lkuq;->e:Z

    .line 59
    .line 60
    new-instance v0, Lksa;

    .line 61
    .line 62
    const/16 v2, 0xa

    .line 63
    .line 64
    invoke-direct {v0, p0, v2}, Lksa;-><init>(Ljava/lang/Object;I)V

    .line 65
    .line 66
    .line 67
    sget-object p0, Lyav;->a:Lyav;

    .line 68
    .line 69
    invoke-interface {v1, v0, p0}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 70
    .line 71
    .line 72
    goto :goto_0

    .line 73
    :cond_0
    invoke-virtual {p0}, Lkuq;->n()V

    .line 74
    .line 75
    .line 76
    :goto_0
    return-void
.end method

.method public final h()V
    .locals 5

    .line 1
    invoke-direct {p0}, Lkuq;->r()V

    .line 2
    .line 3
    .line 4
    invoke-direct {p0}, Lkuq;->q()V

    .line 5
    .line 6
    .line 7
    invoke-direct {p0}, Lkuq;->t()V

    .line 8
    .line 9
    .line 10
    iget-object v0, p0, Lkuq;->i:Lktf;

    .line 11
    .line 12
    if-eqz v0, :cond_0

    .line 13
    .line 14
    sget-object v0, Lkuq;->a:Lxhg;

    .line 15
    .line 16
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 17
    .line 18
    .line 19
    move-result-object v0

    .line 20
    check-cast v0, Lxhd;

    .line 21
    .line 22
    const/16 v1, 0x18f

    .line 23
    .line 24
    const-string v2, "SpeechRecognizerListener.java"

    .line 25
    .line 26
    const-string v3, "com/google/android/apps/inputmethod/libs/voiceime/news3/SpeechRecognizerListener"

    .line 27
    .line 28
    const-string v4, "onRecognitionTerminated"

    .line 29
    .line 30
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 31
    .line 32
    .line 33
    move-result-object v0

    .line 34
    check-cast v0, Lxhd;

    .line 35
    .line 36
    const-string v1, "onRecognitionTerminated [newS3]"

    .line 37
    .line 38
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 39
    .line 40
    .line 41
    const/4 v0, 0x0

    .line 42
    iput-object v0, p0, Lkuq;->i:Lktf;

    .line 43
    .line 44
    :cond_0
    return-void
.end method

.method public final i(Lwyx;)V
    .locals 13

    .line 1
    sget-object v0, Lkuq;->a:Lxhg;

    .line 2
    .line 3
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    check-cast v1, Lxhd;

    .line 8
    .line 9
    const/16 v2, 0xaa

    .line 10
    .line 11
    const-string v3, "com/google/android/apps/inputmethod/libs/voiceime/news3/SpeechRecognizerListener"

    .line 12
    .line 13
    const-string v4, "onResults"

    .line 14
    .line 15
    const-string v5, "SpeechRecognizerListener.java"

    .line 16
    .line 17
    invoke-interface {v1, v3, v4, v2, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 18
    .line 19
    .line 20
    move-result-object v1

    .line 21
    check-cast v1, Lxhd;

    .line 22
    .line 23
    const-string v2, "onResult [news3]"

    .line 24
    .line 25
    invoke-interface {v1, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 26
    .line 27
    .line 28
    iget-object v1, p0, Lkuq;->d:Lktt;

    .line 29
    .line 30
    iget-boolean v1, v1, Lktt;->n:Z

    .line 31
    .line 32
    invoke-virtual {p1}, Lwyx;->isEmpty()Z

    .line 33
    .line 34
    .line 35
    move-result v2

    .line 36
    const/4 v6, 0x3

    .line 37
    const-wide/16 v7, -0x1

    .line 38
    .line 39
    const/4 v9, 0x0

    .line 40
    const/4 v10, 0x1

    .line 41
    if-eqz v2, :cond_3

    .line 42
    .line 43
    if-eqz v1, :cond_0

    .line 44
    .line 45
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 46
    .line 47
    .line 48
    move-result-object v0

    .line 49
    check-cast v0, Lxhd;

    .line 50
    .line 51
    const/16 v1, 0xae

    .line 52
    .line 53
    invoke-interface {v0, v3, v4, v1, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 54
    .line 55
    .line 56
    move-result-object v0

    .line 57
    check-cast v0, Lxhd;

    .line 58
    .line 59
    const-string v1, "Illegal final response received: Empty text without VoiceEditingResult [jetson][news3]"

    .line 60
    .line 61
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 62
    .line 63
    .line 64
    iget-object v0, p0, Lkuq;->g:Lqhw;

    .line 65
    .line 66
    sget-object v1, Lsmt;->H:Lsmt;

    .line 67
    .line 68
    new-array v2, v10, [Ljava/lang/Object;

    .line 69
    .line 70
    sget-object v3, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 71
    .line 72
    aput-object v3, v2, v9

    .line 73
    .line 74
    invoke-interface {v0, v1, v2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 75
    .line 76
    .line 77
    move v0, v10

    .line 78
    goto :goto_0

    .line 79
    :cond_0
    iget-boolean v1, p0, Lkuq;->k:Z

    .line 80
    .line 81
    if-nez v1, :cond_1

    .line 82
    .line 83
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 84
    .line 85
    .line 86
    move-result-object v0

    .line 87
    check-cast v0, Lxhd;

    .line 88
    .line 89
    const/16 v1, 0xb3

    .line 90
    .line 91
    invoke-interface {v0, v3, v4, v1, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 92
    .line 93
    .line 94
    move-result-object v0

    .line 95
    check-cast v0, Lxhd;

    .line 96
    .line 97
    const-string v1, "Empty final recognition after non-empty partial [news3]"

    .line 98
    .line 99
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 100
    .line 101
    .line 102
    iget-object v0, p0, Lkuq;->g:Lqhw;

    .line 103
    .line 104
    sget-object v1, Lsmt;->F:Lsmt;

    .line 105
    .line 106
    new-array v2, v10, [Ljava/lang/Object;

    .line 107
    .line 108
    sget-object v3, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 109
    .line 110
    aput-object v3, v2, v9

    .line 111
    .line 112
    invoke-interface {v0, v1, v2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 113
    .line 114
    .line 115
    :cond_1
    move v0, v9

    .line 116
    :goto_0
    iget-object v1, p0, Lkuq;->c:Lsmi;

    .line 117
    .line 118
    if-eqz v1, :cond_2

    .line 119
    .line 120
    if-eqz v0, :cond_2

    .line 121
    .line 122
    invoke-virtual {p0, p1, v6}, Lkuq;->p(Lwyx;I)V

    .line 123
    .line 124
    .line 125
    :cond_2
    iget-object v0, p0, Lkuq;->f:Lkuh;

    .line 126
    .line 127
    iput-wide v7, v0, Lkuh;->m:J

    .line 128
    .line 129
    iput-wide v7, v0, Lkuh;->n:J

    .line 130
    .line 131
    goto :goto_2

    .line 132
    :cond_3
    iget-object v0, p0, Lkuq;->g:Lqhw;

    .line 133
    .line 134
    if-eqz v1, :cond_4

    .line 135
    .line 136
    sget-object v1, Lsmt;->H:Lsmt;

    .line 137
    .line 138
    goto :goto_1

    .line 139
    :cond_4
    sget-object v1, Lsmt;->F:Lsmt;

    .line 140
    .line 141
    :goto_1
    new-array v2, v10, [Ljava/lang/Object;

    .line 142
    .line 143
    sget-object v3, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 144
    .line 145
    aput-object v3, v2, v9

    .line 146
    .line 147
    invoke-interface {v0, v1, v2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 148
    .line 149
    .line 150
    invoke-virtual {p0, p1, v6}, Lkuq;->p(Lwyx;I)V

    .line 151
    .line 152
    .line 153
    iget-object v0, p0, Lkuq;->f:Lkuh;

    .line 154
    .line 155
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 156
    .line 157
    .line 158
    move-result-wide v1

    .line 159
    iget-boolean v3, v0, Lkuh;->r:Z

    .line 160
    .line 161
    if-nez v3, :cond_7

    .line 162
    .line 163
    iget-wide v3, v0, Lkuh;->m:J

    .line 164
    .line 165
    const-wide/16 v5, 0x0

    .line 166
    .line 167
    cmp-long v11, v3, v5

    .line 168
    .line 169
    if-lez v11, :cond_5

    .line 170
    .line 171
    cmp-long v11, v1, v3

    .line 172
    .line 173
    if-ltz v11, :cond_5

    .line 174
    .line 175
    iget-object v11, v0, Lkuh;->p:Lqhw;

    .line 176
    .line 177
    sget-object v12, Lkrh;->B:Lkrh;

    .line 178
    .line 179
    sub-long v3, v1, v3

    .line 180
    .line 181
    invoke-interface {v11, v12, v3, v4}, Lqhw;->p(Lqif;J)V

    .line 182
    .line 183
    .line 184
    :cond_5
    iget-wide v3, v0, Lkuh;->n:J

    .line 185
    .line 186
    cmp-long v5, v3, v5

    .line 187
    .line 188
    if-lez v5, :cond_6

    .line 189
    .line 190
    cmp-long v5, v1, v3

    .line 191
    .line 192
    if-ltz v5, :cond_6

    .line 193
    .line 194
    iget-object v5, v0, Lkuh;->p:Lqhw;

    .line 195
    .line 196
    sget-object v6, Lkrh;->C:Lkrh;

    .line 197
    .line 198
    sub-long/2addr v1, v3

    .line 199
    invoke-interface {v5, v6, v1, v2}, Lqhw;->p(Lqif;J)V

    .line 200
    .line 201
    .line 202
    :cond_6
    iput-wide v7, v0, Lkuh;->m:J

    .line 203
    .line 204
    iput-wide v7, v0, Lkuh;->n:J

    .line 205
    .line 206
    :cond_7
    :goto_2
    iput-boolean v10, p0, Lkuq;->k:Z

    .line 207
    .line 208
    iget-object v0, p0, Lkuq;->n:Lipb;

    .line 209
    .line 210
    if-nez v0, :cond_8

    .line 211
    .line 212
    invoke-virtual {p0, p1}, Lkuq;->o(Lwyx;)V

    .line 213
    .line 214
    .line 215
    return-void

    .line 216
    :cond_8
    iget-object v1, v0, Lipb;->h:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 217
    .line 218
    invoke-virtual {v1}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 219
    .line 220
    .line 221
    move-result v1

    .line 222
    const-class v2, Ljava/lang/Throwable;

    .line 223
    .line 224
    if-nez v1, :cond_10

    .line 225
    .line 226
    invoke-static {}, Liox;->c()Z

    .line 227
    .line 228
    .line 229
    move-result v1

    .line 230
    if-eqz v1, :cond_10

    .line 231
    .line 232
    invoke-virtual {p1}, Lwyx;->isEmpty()Z

    .line 233
    .line 234
    .line 235
    move-result v1

    .line 236
    if-nez v1, :cond_10

    .line 237
    .line 238
    iget-object v1, v0, Lipb;->i:Ljava/lang/String;

    .line 239
    .line 240
    invoke-virtual {p1}, Lwyx;->size()I

    .line 241
    .line 242
    .line 243
    move-result v3

    .line 244
    if-ne v3, v10, :cond_c

    .line 245
    .line 246
    invoke-virtual {p1, v9}, Lwyx;->get(I)Ljava/lang/Object;

    .line 247
    .line 248
    .line 249
    move-result-object v3

    .line 250
    check-cast v3, Labib;

    .line 251
    .line 252
    iget-object v3, v3, Labib;->j:Labia;

    .line 253
    .line 254
    if-nez v3, :cond_9

    .line 255
    .line 256
    sget-object v3, Labia;->a:Labia;

    .line 257
    .line 258
    :cond_9
    iget v3, v3, Labia;->b:I

    .line 259
    .line 260
    and-int/lit8 v3, v3, 0x10

    .line 261
    .line 262
    if-eqz v3, :cond_c

    .line 263
    .line 264
    invoke-virtual {v1}, Ljava/lang/String;->isEmpty()Z

    .line 265
    .line 266
    .line 267
    move-result v3

    .line 268
    if-nez v3, :cond_c

    .line 269
    .line 270
    invoke-virtual {p1, v9}, Lwyx;->get(I)Ljava/lang/Object;

    .line 271
    .line 272
    .line 273
    move-result-object v3

    .line 274
    check-cast v3, Labib;

    .line 275
    .line 276
    iget-object v3, v3, Labib;->j:Labia;

    .line 277
    .line 278
    if-nez v3, :cond_a

    .line 279
    .line 280
    sget-object v3, Labia;->a:Labia;

    .line 281
    .line 282
    :cond_a
    iget-object v3, v3, Labia;->e:Labiz;

    .line 283
    .line 284
    if-nez v3, :cond_b

    .line 285
    .line 286
    sget-object v3, Labiz;->a:Labiz;

    .line 287
    .line 288
    :cond_b
    iget-object v3, v3, Labiz;->c:Ljava/lang/String;

    .line 289
    .line 290
    invoke-virtual {v3, v1}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 291
    .line 292
    .line 293
    move-result v3

    .line 294
    if-eqz v3, :cond_10

    .line 295
    .line 296
    :cond_c
    invoke-static {p1, v1}, Lipb;->a(Lwyx;Ljava/lang/String;)Ljava/lang/String;

    .line 297
    .line 298
    .line 299
    move-result-object v1

    .line 300
    iget-object v3, v0, Lipb;->e:Lwyx;

    .line 301
    .line 302
    move v4, v9

    .line 303
    :goto_3
    move-object v5, v3

    .line 304
    check-cast v5, Lxed;

    .line 305
    .line 306
    iget v5, v5, Lxed;->d:I

    .line 307
    .line 308
    if-ge v4, v5, :cond_10

    .line 309
    .line 310
    invoke-interface {v3, v4}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 311
    .line 312
    .line 313
    move-result-object v6

    .line 314
    check-cast v6, Lipc;

    .line 315
    .line 316
    invoke-interface {v6}, Lipc;->e()Z

    .line 317
    .line 318
    .line 319
    move-result v7

    .line 320
    if-eqz v7, :cond_f

    .line 321
    .line 322
    invoke-interface {v6, p1}, Lipc;->g(Lwyx;)Z

    .line 323
    .line 324
    .line 325
    move-result v7

    .line 326
    if-eqz v7, :cond_f

    .line 327
    .line 328
    invoke-interface {v6, v1}, Lipc;->f(Ljava/lang/String;)Z

    .line 329
    .line 330
    .line 331
    move-result v6

    .line 332
    if-eqz v6, :cond_f

    .line 333
    .line 334
    iget-object v1, v0, Lipb;->i:Ljava/lang/String;

    .line 335
    .line 336
    invoke-static {p1, v1}, Lipb;->a(Lwyx;Ljava/lang/String;)Ljava/lang/String;

    .line 337
    .line 338
    .line 339
    move-result-object v4

    .line 340
    invoke-static {v4}, Lorm;->l(Ljava/lang/Object;)Lorm;

    .line 341
    .line 342
    .line 343
    move-result-object v6

    .line 344
    move v7, v9

    .line 345
    :goto_4
    if-ge v7, v5, :cond_e

    .line 346
    .line 347
    invoke-interface {v3, v7}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 348
    .line 349
    .line 350
    move-result-object v8

    .line 351
    check-cast v8, Lipc;

    .line 352
    .line 353
    invoke-interface {v8}, Lipc;->e()Z

    .line 354
    .line 355
    .line 356
    move-result v11

    .line 357
    if-eqz v11, :cond_d

    .line 358
    .line 359
    invoke-interface {v8, p1}, Lipc;->g(Lwyx;)Z

    .line 360
    .line 361
    .line 362
    move-result v11

    .line 363
    if-eqz v11, :cond_d

    .line 364
    .line 365
    new-instance v11, Lepo;

    .line 366
    .line 367
    const/16 v12, 0x12

    .line 368
    .line 369
    invoke-direct {v11, v0, v8, v12}, Lepo;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 370
    .line 371
    .line 372
    invoke-interface {v8}, Lipc;->b()Ljava/util/concurrent/Executor;

    .line 373
    .line 374
    .line 375
    move-result-object v8

    .line 376
    invoke-virtual {v6, v11, v8}, Lorm;->t(Lyah;Ljava/util/concurrent/Executor;)Lorm;

    .line 377
    .line 378
    .line 379
    move-result-object v6

    .line 380
    :cond_d
    add-int/lit8 v7, v7, 0x1

    .line 381
    .line 382
    goto :goto_4

    .line 383
    :cond_e
    invoke-virtual {v6, v2, v4}, Lorm;->a(Ljava/lang/Class;Ljava/lang/Object;)Lorm;

    .line 384
    .line 385
    .line 386
    move-result-object v0

    .line 387
    new-instance v3, Lioz;

    .line 388
    .line 389
    invoke-direct {v3, p1, v4, v1}, Lioz;-><init>(Lwyx;Ljava/lang/String;Ljava/lang/String;)V

    .line 390
    .line 391
    .line 392
    sget-object v1, Lyav;->a:Lyav;

    .line 393
    .line 394
    invoke-virtual {v0, v3, v1}, Lorm;->s(Lwqz;Ljava/util/concurrent/Executor;)Lorm;

    .line 395
    .line 396
    .line 397
    move-result-object v0

    .line 398
    goto :goto_5

    .line 399
    :cond_f
    add-int/lit8 v4, v4, 0x1

    .line 400
    .line 401
    goto :goto_3

    .line 402
    :cond_10
    invoke-static {p1}, Lorm;->l(Ljava/lang/Object;)Lorm;

    .line 403
    .line 404
    .line 405
    move-result-object v0

    .line 406
    :goto_5
    invoke-virtual {v0, v2, p1}, Lorm;->a(Ljava/lang/Class;Ljava/lang/Object;)Lorm;

    .line 407
    .line 408
    .line 409
    move-result-object p1

    .line 410
    iget-object v0, p0, Lkuq;->o:Lycb;

    .line 411
    .line 412
    if-eqz v0, :cond_11

    .line 413
    .line 414
    invoke-interface {v0}, Lycb;->isDone()Z

    .line 415
    .line 416
    .line 417
    move-result v1

    .line 418
    if-nez v1, :cond_11

    .line 419
    .line 420
    new-array v1, v10, [Lycb;

    .line 421
    .line 422
    aput-object v0, v1, v9

    .line 423
    .line 424
    invoke-static {v1}, Lorm;->L([Lycb;)Llut;

    .line 425
    .line 426
    .line 427
    move-result-object v0

    .line 428
    invoke-virtual {v0}, Llut;->n()Lorm;

    .line 429
    .line 430
    .line 431
    move-result-object v0

    .line 432
    goto :goto_6

    .line 433
    :cond_11
    const/4 v0, 0x0

    .line 434
    invoke-static {v0}, Lorm;->l(Ljava/lang/Object;)Lorm;

    .line 435
    .line 436
    .line 437
    move-result-object v0

    .line 438
    :goto_6
    new-instance v1, Lkpu;

    .line 439
    .line 440
    const/4 v2, 0x2

    .line 441
    invoke-direct {v1, p1, v2}, Lkpu;-><init>(Ljava/lang/Object;I)V

    .line 442
    .line 443
    .line 444
    sget-object p1, Lyav;->a:Lyav;

    .line 445
    .line 446
    invoke-virtual {v0, v1, p1}, Lorm;->t(Lyah;Ljava/util/concurrent/Executor;)Lorm;

    .line 447
    .line 448
    .line 449
    move-result-object v0

    .line 450
    new-instance v1, Lmap;

    .line 451
    .line 452
    invoke-direct {v1, p0, v10}, Lmap;-><init>(Ljava/lang/Object;I)V

    .line 453
    .line 454
    .line 455
    invoke-virtual {v0, v1, p1}, Lorm;->e(Ljava/util/function/Consumer;Ljava/util/concurrent/Executor;)Lorm;

    .line 456
    .line 457
    .line 458
    move-result-object p1

    .line 459
    iput-object p1, p0, Lkuq;->o:Lycb;

    .line 460
    .line 461
    return-void
.end method

.method public final j(I)V
    .locals 0

    .line 1
    iget-object p0, p0, Lkuq;->i:Lktf;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-interface {p0, p1}, Lktf;->e(I)V

    .line 6
    .line 7
    .line 8
    :cond_0
    return-void
.end method

.method public final k()V
    .locals 6

    .line 1
    sget-object v0, Lkuq;->a:Lxhg;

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
    const/16 v1, 0x76

    .line 10
    .line 11
    const-string v2, "SpeechRecognizerListener.java"

    .line 12
    .line 13
    const-string v3, "com/google/android/apps/inputmethod/libs/voiceime/news3/SpeechRecognizerListener"

    .line 14
    .line 15
    const-string v4, "onStartOfSpeech"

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
    const-string v1, "onStartOfSpeech [news3]"

    .line 24
    .line 25
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 26
    .line 27
    .line 28
    invoke-direct {p0}, Lkuq;->s()V

    .line 29
    .line 30
    .line 31
    iget-object v0, p0, Lkuq;->i:Lktf;

    .line 32
    .line 33
    if-eqz v0, :cond_0

    .line 34
    .line 35
    invoke-interface {v0}, Lktf;->d()V

    .line 36
    .line 37
    .line 38
    :cond_0
    iget-object p0, p0, Lkuq;->f:Lkuh;

    .line 39
    .line 40
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 41
    .line 42
    .line 43
    move-result-wide v0

    .line 44
    const-wide/16 v2, -0x1

    .line 45
    .line 46
    iput-wide v2, p0, Lkuh;->m:J

    .line 47
    .line 48
    iput-wide v2, p0, Lkuh;->n:J

    .line 49
    .line 50
    sget-object v2, Lktg;->d:Lktg;

    .line 51
    .line 52
    iget-object v3, p0, Lkuh;->q:Lkrs;

    .line 53
    .line 54
    invoke-virtual {v3, v0, v1, v2}, Lkrs;->c(JLktg;)V

    .line 55
    .line 56
    .line 57
    iget-wide v2, p0, Lkuh;->a:J

    .line 58
    .line 59
    const-wide/16 v4, 0x0

    .line 60
    .line 61
    cmp-long v2, v2, v4

    .line 62
    .line 63
    if-lez v2, :cond_2

    .line 64
    .line 65
    iget-wide v2, p0, Lkuh;->b:J

    .line 66
    .line 67
    cmp-long v2, v2, v4

    .line 68
    .line 69
    if-gez v2, :cond_2

    .line 70
    .line 71
    iput-wide v0, p0, Lkuh;->b:J

    .line 72
    .line 73
    iget-wide v0, p0, Lkuh;->b:J

    .line 74
    .line 75
    iget-wide v2, p0, Lkuh;->a:J

    .line 76
    .line 77
    sub-long/2addr v0, v2

    .line 78
    iput-wide v0, p0, Lkuh;->h:J

    .line 79
    .line 80
    iget-object v0, p0, Lkuh;->p:Lqhw;

    .line 81
    .line 82
    iget-boolean v1, p0, Lkuh;->r:Z

    .line 83
    .line 84
    if-eqz v1, :cond_1

    .line 85
    .line 86
    sget-object v1, Lkrh;->P:Lkrh;

    .line 87
    .line 88
    goto :goto_0

    .line 89
    :cond_1
    sget-object v1, Lkrh;->y:Lkrh;

    .line 90
    .line 91
    :goto_0
    iget-wide v2, p0, Lkuh;->h:J

    .line 92
    .line 93
    invoke-interface {v0, v1, v2, v3}, Lqhw;->p(Lqif;J)V

    .line 94
    .line 95
    .line 96
    :cond_2
    return-void
.end method

.method public final l(Ljava/lang/String;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lkuq;->n:Lipb;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0, p1}, Lipb;->b(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    return-void
.end method

.method public final m()Z
    .locals 0

    .line 1
    iget-boolean p0, p0, Lkuq;->j:Z

    .line 2
    .line 3
    return p0
.end method

.method public final n()V
    .locals 2

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-object v0, p0, Lkuq;->o:Lycb;

    .line 3
    .line 4
    const/4 v1, 0x0

    .line 5
    iput-boolean v1, p0, Lkuq;->e:Z

    .line 6
    .line 7
    invoke-direct {p0}, Lkuq;->q()V

    .line 8
    .line 9
    .line 10
    invoke-direct {p0}, Lkuq;->t()V

    .line 11
    .line 12
    .line 13
    iget-object v1, p0, Lkuq;->i:Lktf;

    .line 14
    .line 15
    if-eqz v1, :cond_0

    .line 16
    .line 17
    invoke-interface {v1}, Lktf;->j()V

    .line 18
    .line 19
    .line 20
    iput-object v0, p0, Lkuq;->i:Lktf;

    .line 21
    .line 22
    :cond_0
    const/4 v0, 0x1

    .line 23
    iput-boolean v0, p0, Lkuq;->k:Z

    .line 24
    .line 25
    iget-object p0, p0, Lkuq;->m:Ljava/lang/Runnable;

    .line 26
    .line 27
    if-eqz p0, :cond_1

    .line 28
    .line 29
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V

    .line 30
    .line 31
    .line 32
    :cond_1
    return-void
.end method

.method public final o(Lwyx;)V
    .locals 8

    .line 1
    iget-object v0, p0, Lkuq;->i:Lktf;

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    sget-object v1, Labhx;->a:Labhx;

    .line 6
    .line 7
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 8
    .line 9
    .line 10
    move-result-object v1

    .line 11
    invoke-virtual {v1, p1}, Laawz;->cK(Ljava/lang/Iterable;)V

    .line 12
    .line 13
    .line 14
    iget-object p1, v1, Laawz;->b:Laaxe;

    .line 15
    .line 16
    check-cast p1, Labhx;

    .line 17
    .line 18
    iget-object p1, p1, Labhx;->b:Laaxu;

    .line 19
    .line 20
    invoke-interface {p1}, Laaxu;->size()I

    .line 21
    .line 22
    .line 23
    move-result p1

    .line 24
    if-nez p1, :cond_0

    .line 25
    .line 26
    sget-object p0, Lkuq;->a:Lxhg;

    .line 27
    .line 28
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 29
    .line 30
    .line 31
    move-result-object p0

    .line 32
    check-cast p0, Lxhd;

    .line 33
    .line 34
    const/16 p1, 0x128

    .line 35
    .line 36
    const-string v0, "SpeechRecognizerListener.java"

    .line 37
    .line 38
    const-string v1, "com/google/android/apps/inputmethod/libs/voiceime/news3/SpeechRecognizerListener"

    .line 39
    .line 40
    const-string v2, "handleRecognitionText"

    .line 41
    .line 42
    invoke-interface {p0, v1, v2, p1, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 43
    .line 44
    .line 45
    move-result-object p0

    .line 46
    check-cast p0, Lxhd;

    .line 47
    .line 48
    const-string p1, "Ignoring empty partial/final recognition text. [news3]"

    .line 49
    .line 50
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 51
    .line 52
    .line 53
    goto :goto_0

    .line 54
    :cond_0
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 55
    .line 56
    .line 57
    move-result-object p1

    .line 58
    check-cast p1, Labhx;

    .line 59
    .line 60
    invoke-interface {v0, p1}, Lktf;->k(Labhx;)V

    .line 61
    .line 62
    .line 63
    :cond_1
    iget-object p0, p0, Lkuq;->f:Lkuh;

    .line 64
    .line 65
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 66
    .line 67
    .line 68
    move-result-wide v0

    .line 69
    iget-boolean p1, p0, Lkuh;->r:Z

    .line 70
    .line 71
    if-eqz p1, :cond_2

    .line 72
    .line 73
    iput-wide v0, p0, Lkuh;->o:J

    .line 74
    .line 75
    goto :goto_0

    .line 76
    :cond_2
    iget-wide v2, p0, Lkuh;->a:J

    .line 77
    .line 78
    const-wide/16 v4, 0x0

    .line 79
    .line 80
    cmp-long p1, v2, v4

    .line 81
    .line 82
    if-lez p1, :cond_4

    .line 83
    .line 84
    iget-wide v2, p0, Lkuh;->g:J

    .line 85
    .line 86
    cmp-long p1, v2, v4

    .line 87
    .line 88
    if-gez p1, :cond_4

    .line 89
    .line 90
    iget-wide v2, p0, Lkuh;->a:J

    .line 91
    .line 92
    sub-long v2, v0, v2

    .line 93
    .line 94
    iput-wide v2, p0, Lkuh;->g:J

    .line 95
    .line 96
    iget-object p1, p0, Lkuh;->p:Lqhw;

    .line 97
    .line 98
    sget-object v2, Lkrh;->z:Lkrh;

    .line 99
    .line 100
    iget-wide v6, p0, Lkuh;->g:J

    .line 101
    .line 102
    invoke-interface {p1, v2, v6, v7}, Lqhw;->p(Lqif;J)V

    .line 103
    .line 104
    .line 105
    iget-wide v2, p0, Lkuh;->b:J

    .line 106
    .line 107
    cmp-long v2, v2, v4

    .line 108
    .line 109
    if-lez v2, :cond_3

    .line 110
    .line 111
    iget-wide v2, p0, Lkuh;->i:J

    .line 112
    .line 113
    cmp-long v2, v2, v4

    .line 114
    .line 115
    if-gez v2, :cond_3

    .line 116
    .line 117
    iget-wide v2, p0, Lkuh;->b:J

    .line 118
    .line 119
    sub-long v2, v0, v2

    .line 120
    .line 121
    iput-wide v2, p0, Lkuh;->i:J

    .line 122
    .line 123
    sget-object v2, Lkrh;->A:Lkrh;

    .line 124
    .line 125
    iget-wide v6, p0, Lkuh;->i:J

    .line 126
    .line 127
    invoke-interface {p1, v2, v6, v7}, Lqhw;->p(Lqif;J)V

    .line 128
    .line 129
    .line 130
    :cond_3
    iget-wide v2, p0, Lkuh;->c:J

    .line 131
    .line 132
    cmp-long v2, v2, v4

    .line 133
    .line 134
    if-lez v2, :cond_4

    .line 135
    .line 136
    iget-wide v2, p0, Lkuh;->l:J

    .line 137
    .line 138
    cmp-long v2, v2, v4

    .line 139
    .line 140
    if-gez v2, :cond_4

    .line 141
    .line 142
    iget-wide v2, p0, Lkuh;->c:J

    .line 143
    .line 144
    sub-long/2addr v0, v2

    .line 145
    iput-wide v0, p0, Lkuh;->l:J

    .line 146
    .line 147
    sget-object v0, Lkrh;->D:Lkrh;

    .line 148
    .line 149
    iget-wide v1, p0, Lkuh;->l:J

    .line 150
    .line 151
    invoke-interface {p1, v0, v1, v2}, Lqhw;->p(Lqif;J)V

    .line 152
    .line 153
    .line 154
    :cond_4
    :goto_0
    return-void
.end method

.method public final p(Lwyx;I)V
    .locals 3

    .line 1
    iget-object v0, p0, Lkuq;->b:Ltli;

    .line 2
    .line 3
    invoke-virtual {v0}, Ltli;->f()Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    sget-object v0, Lnqi;->b:Lnqi;

    .line 10
    .line 11
    new-instance v1, Lmp;

    .line 12
    .line 13
    const/16 v2, 0x11

    .line 14
    .line 15
    invoke-direct {v1, p0, p1, p2, v2}, Lmp;-><init>(Ljava/lang/Object;Ljava/lang/Object;II)V

    .line 16
    .line 17
    .line 18
    invoke-interface {v0, v1}, Lycf;->execute(Ljava/lang/Runnable;)V

    .line 19
    .line 20
    .line 21
    :cond_0
    return-void
.end method
