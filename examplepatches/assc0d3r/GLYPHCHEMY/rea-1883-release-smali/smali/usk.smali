.class final Lusk;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lusj;


# instance fields
.field private final a:Lust;

.field private final b:Lactd;

.field private final c:Lactd;

.field private final d:Lactd;

.field private final e:Luuv;


# direct methods
.method public constructor <init>(Lust;Lactd;Lactd;Lactd;Lwrk;Lwrk;Luuv;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lusk;->a:Lust;

    .line 5
    .line 6
    iput-object p2, p0, Lusk;->b:Lactd;

    .line 7
    .line 8
    iput-object p3, p0, Lusk;->c:Lactd;

    .line 9
    .line 10
    iput-object p4, p0, Lusk;->d:Lactd;

    .line 11
    .line 12
    iput-object p7, p0, Lusk;->e:Luuv;

    .line 13
    .line 14
    sget-object p1, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 15
    .line 16
    invoke-virtual {p5, p1}, Lwrk;->d(Ljava/lang/Object;)Ljava/lang/Object;

    .line 17
    .line 18
    .line 19
    move-result-object p3

    .line 20
    check-cast p3, Ljava/lang/Boolean;

    .line 21
    .line 22
    invoke-virtual {p3}, Ljava/lang/Boolean;->booleanValue()Z

    .line 23
    .line 24
    .line 25
    move-result p3

    .line 26
    if-nez p3, :cond_0

    .line 27
    .line 28
    invoke-virtual {p6, p1}, Lwrk;->d(Ljava/lang/Object;)Ljava/lang/Object;

    .line 29
    .line 30
    .line 31
    move-result-object p1

    .line 32
    check-cast p1, Ljava/lang/Boolean;

    .line 33
    .line 34
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 35
    .line 36
    .line 37
    move-result p1

    .line 38
    if-nez p1, :cond_0

    .line 39
    .line 40
    :try_start_0
    sget-object p1, Lwmz;->a:Ljava/util/concurrent/atomic/AtomicReference;

    .line 41
    .line 42
    check-cast p2, Labui;

    .line 43
    .line 44
    invoke-virtual {p2}, Labui;->a()Ljava/util/Set;

    .line 45
    .line 46
    .line 47
    move-result-object p1

    .line 48
    invoke-interface {p1}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 49
    .line 50
    .line 51
    move-result-object p1

    .line 52
    :goto_0
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 53
    .line 54
    .line 55
    move-result p2

    .line 56
    if-eqz p2, :cond_0

    .line 57
    .line 58
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 59
    .line 60
    .line 61
    move-result-object p2

    .line 62
    check-cast p2, Luwi;

    .line 63
    .line 64
    invoke-interface {p2}, Luwi;->k()V
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_0

    .line 65
    .line 66
    .line 67
    goto :goto_0

    .line 68
    :catch_0
    move-exception v0

    .line 69
    move-object p1, v0

    .line 70
    move-object p7, p1

    .line 71
    sget-object p1, Lusp;->a:Lxhg;

    .line 72
    .line 73
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 74
    .line 75
    .line 76
    move-result-object p1

    .line 77
    const/16 p5, 0x8a

    .line 78
    .line 79
    const-string p6, "PrimesApiImpl.java"

    .line 80
    .line 81
    const-string p2, "Primes failed to initialize"

    .line 82
    .line 83
    const-string p3, "com/google/android/libraries/performance/primes/PrimesApiImpl"

    .line 84
    .line 85
    const-string p4, "initializeMetricServices"

    .line 86
    .line 87
    invoke-static/range {p1 .. p7}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 88
    .line 89
    .line 90
    iget-object p0, p0, Lusk;->a:Lust;

    .line 91
    .line 92
    invoke-virtual {p0}, Lust;->a()V

    .line 93
    .line 94
    .line 95
    :cond_0
    return-void
.end method


# virtual methods
.method public final a()V
    .locals 7

    .line 1
    iget-object p0, p0, Lusk;->e:Luuv;

    .line 2
    .line 3
    iget-object v0, p0, Luuv;->a:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 4
    .line 5
    const/4 v1, 0x1

    .line 6
    invoke-virtual {v0, v1}, Ljava/util/concurrent/atomic/AtomicBoolean;->getAndSet(Z)Z

    .line 7
    .line 8
    .line 9
    move-result v0

    .line 10
    if-nez v0, :cond_4

    .line 11
    .line 12
    iget-object v0, p0, Luuv;->f:Lwrk;

    .line 13
    .line 14
    sget-object v2, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 15
    .line 16
    invoke-virtual {v0, v2}, Lwrk;->d(Ljava/lang/Object;)Ljava/lang/Object;

    .line 17
    .line 18
    .line 19
    move-result-object v0

    .line 20
    check-cast v0, Ljava/lang/Boolean;

    .line 21
    .line 22
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 23
    .line 24
    .line 25
    move-result v0

    .line 26
    if-nez v0, :cond_1

    .line 27
    .line 28
    iget-object v0, p0, Luuv;->d:Lwrk;

    .line 29
    .line 30
    invoke-virtual {v0}, Lwrk;->f()Z

    .line 31
    .line 32
    .line 33
    move-result v0

    .line 34
    if-nez v0, :cond_0

    .line 35
    .line 36
    iget-object v0, p0, Luuv;->c:Lwrk;

    .line 37
    .line 38
    check-cast v0, Lwrt;

    .line 39
    .line 40
    iget-object v0, v0, Lwrt;->a:Ljava/lang/Object;

    .line 41
    .line 42
    invoke-interface {v0}, Lactd;->get()Ljava/lang/Object;

    .line 43
    .line 44
    .line 45
    move-result-object v0

    .line 46
    check-cast v0, Luxe;

    .line 47
    .line 48
    invoke-virtual {v0}, Luxe;->l()V

    .line 49
    .line 50
    .line 51
    iput-boolean v1, p0, Luuv;->h:Z

    .line 52
    .line 53
    :cond_0
    iget-object v0, p0, Luuv;->e:Lwrk;

    .line 54
    .line 55
    check-cast v0, Lwrt;

    .line 56
    .line 57
    iget-object v0, v0, Lwrt;->a:Ljava/lang/Object;

    .line 58
    .line 59
    invoke-interface {v0}, Lactd;->get()Ljava/lang/Object;

    .line 60
    .line 61
    .line 62
    move-result-object v0

    .line 63
    check-cast v0, Luzm;

    .line 64
    .line 65
    invoke-virtual {v0}, Luzm;->a()V

    .line 66
    .line 67
    .line 68
    iput-boolean v1, p0, Luuv;->i:Z

    .line 69
    .line 70
    goto :goto_0

    .line 71
    :cond_1
    iget-object v0, p0, Luuv;->c:Lwrk;

    .line 72
    .line 73
    :try_start_0
    check-cast v0, Lwrt;

    .line 74
    .line 75
    iget-object v0, v0, Lwrt;->a:Ljava/lang/Object;

    .line 76
    .line 77
    invoke-interface {v0}, Lactd;->get()Ljava/lang/Object;

    .line 78
    .line 79
    .line 80
    move-result-object v0

    .line 81
    check-cast v0, Luxe;

    .line 82
    .line 83
    invoke-virtual {v0}, Luxe;->k()V
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_0

    .line 84
    .line 85
    .line 86
    iget-object v0, p0, Luuv;->d:Lwrk;

    .line 87
    .line 88
    invoke-virtual {v0}, Lwrk;->f()Z

    .line 89
    .line 90
    .line 91
    move-result v0

    .line 92
    if-nez v0, :cond_2

    .line 93
    .line 94
    iget-object v0, p0, Luuv;->c:Lwrk;

    .line 95
    .line 96
    check-cast v0, Lwrt;

    .line 97
    .line 98
    iget-object v0, v0, Lwrt;->a:Ljava/lang/Object;

    .line 99
    .line 100
    invoke-interface {v0}, Lactd;->get()Ljava/lang/Object;

    .line 101
    .line 102
    .line 103
    move-result-object v0

    .line 104
    check-cast v0, Luxe;

    .line 105
    .line 106
    invoke-virtual {v0}, Luxe;->l()V

    .line 107
    .line 108
    .line 109
    iput-boolean v1, p0, Luuv;->h:Z

    .line 110
    .line 111
    :cond_2
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 112
    .line 113
    const/16 v2, 0x1d

    .line 114
    .line 115
    if-lt v0, v2, :cond_3

    .line 116
    .line 117
    iget-object v0, p0, Luuv;->g:Landroid/content/Context;

    .line 118
    .line 119
    new-instance v2, Luuu;

    .line 120
    .line 121
    invoke-direct {v2, p0}, Luuu;-><init>(Luuv;)V

    .line 122
    .line 123
    .line 124
    iput-object v2, p0, Luuv;->j:Landroid/app/Application$ActivityLifecycleCallbacks;

    .line 125
    .line 126
    check-cast v0, Landroid/app/Application;

    .line 127
    .line 128
    invoke-virtual {v0, v2}, Landroid/app/Application;->registerActivityLifecycleCallbacks(Landroid/app/Application$ActivityLifecycleCallbacks;)V

    .line 129
    .line 130
    .line 131
    invoke-static {}, Landroid/os/Looper;->getMainLooper()Landroid/os/Looper;

    .line 132
    .line 133
    .line 134
    move-result-object v0

    .line 135
    invoke-virtual {v0}, Landroid/os/Looper;->getQueue()Landroid/os/MessageQueue;

    .line 136
    .line 137
    .line 138
    move-result-object v0

    .line 139
    new-instance v2, Luut;

    .line 140
    .line 141
    const/4 v3, 0x0

    .line 142
    invoke-direct {v2, p0, v3}, Luut;-><init>(Ljava/lang/Object;I)V

    .line 143
    .line 144
    .line 145
    invoke-virtual {v0, v2}, Landroid/os/MessageQueue;->addIdleHandler(Landroid/os/MessageQueue$IdleHandler;)V

    .line 146
    .line 147
    .line 148
    new-instance p0, Lvfh;

    .line 149
    .line 150
    invoke-direct {p0, v1}, Lvfh;-><init>(I)V

    .line 151
    .line 152
    .line 153
    invoke-static {}, Lvmf;->a()Landroid/os/Handler;

    .line 154
    .line 155
    .line 156
    move-result-object v0

    .line 157
    invoke-virtual {v0, p0}, Landroid/os/Handler;->post(Ljava/lang/Runnable;)Z

    .line 158
    .line 159
    .line 160
    goto :goto_0

    .line 161
    :cond_3
    invoke-virtual {p0}, Luuv;->a()V

    .line 162
    .line 163
    .line 164
    goto :goto_0

    .line 165
    :catch_0
    move-exception v0

    .line 166
    move-object v6, v0

    .line 167
    sget-object v0, Lusp;->a:Lxhg;

    .line 168
    .line 169
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 170
    .line 171
    .line 172
    move-result-object v0

    .line 173
    const/16 v4, 0x69

    .line 174
    .line 175
    const-string v5, "PrimesInitializerImpl.java"

    .line 176
    .line 177
    const-string v1, "Primes failed to initialize crash service"

    .line 178
    .line 179
    const-string v2, "com/google/android/libraries/performance/primes/initialization/PrimesInitializerImpl"

    .line 180
    .line 181
    const-string v3, "initialize"

    .line 182
    .line 183
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 184
    .line 185
    .line 186
    iget-object p0, p0, Luuv;->b:Lust;

    .line 187
    .line 188
    invoke-virtual {p0}, Lust;->a()V

    .line 189
    .line 190
    .line 191
    :cond_4
    :goto_0
    return-void
.end method

.method public final b(Luzw;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lusk;->d:Lactd;

    .line 2
    .line 3
    check-cast p0, Lvab;

    .line 4
    .line 5
    invoke-virtual {p0}, Lvab;->a()Luzy;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    invoke-virtual {p0, p1}, Luzy;->a(Luzw;)V

    .line 10
    .line 11
    .line 12
    return-void
.end method

.method public final c()V
    .locals 0

    .line 1
    iget-object p0, p0, Lusk;->c:Lactd;

    .line 2
    .line 3
    invoke-interface {p0}, Lactd;->get()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    check-cast p0, Luzm;

    .line 8
    .line 9
    invoke-virtual {p0}, Luzm;->a()V

    .line 10
    .line 11
    .line 12
    return-void
.end method

.method public final d(Lusg;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lusk;->c:Lactd;

    .line 2
    .line 3
    invoke-interface {p0}, Lactd;->get()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    check-cast p0, Luzm;

    .line 8
    .line 9
    invoke-virtual {p0, p1}, Luzm;->b(Lusg;)V

    .line 10
    .line 11
    .line 12
    return-void
.end method
