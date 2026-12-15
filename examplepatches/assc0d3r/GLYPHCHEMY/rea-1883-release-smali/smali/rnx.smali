.class public final Lrnx;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lqkk;
.implements Lqpl;


# static fields
.field public static final a:Lxhg;

.field private static c:Lswj;


# instance fields
.field private final b:Landroid/content/Context;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/survey/SurveyManager"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lrnx;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lrnx;->b:Landroid/content/Context;

    .line 5
    .line 6
    return-void
.end method

.method public static c()V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    sput-object v0, Lrnx;->c:Lswj;

    .line 3
    .line 4
    return-void
.end method

.method public static d(Landroid/content/Context;)V
    .locals 4

    .line 1
    sget-object v0, Lrnx;->c:Lswj;

    .line 2
    .line 3
    if-nez v0, :cond_2

    .line 4
    .line 5
    new-instance v0, Lswj;

    .line 6
    .line 7
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 8
    .line 9
    .line 10
    invoke-static {p0}, Lwcs;->bA(Ljava/lang/Object;)V

    .line 11
    .line 12
    .line 13
    sget-object v1, Lvqq;->a:Lvqq;

    .line 14
    .line 15
    new-instance v1, Lswj;

    .line 16
    .line 17
    invoke-direct {v1}, Ljava/lang/Object;-><init>()V

    .line 18
    .line 19
    .line 20
    invoke-static {p0}, Lwcs;->bA(Ljava/lang/Object;)V

    .line 21
    .line 22
    .line 23
    sget-object v2, Lvri;->b:Landroid/content/Context;

    .line 24
    .line 25
    if-nez v2, :cond_1

    .line 26
    .line 27
    sget-object v2, Lvri;->a:Ljava/lang/Object;

    .line 28
    .line 29
    monitor-enter v2

    .line 30
    :try_start_0
    sget-object v3, Lvri;->b:Landroid/content/Context;

    .line 31
    .line 32
    if-nez v3, :cond_0

    .line 33
    .line 34
    sput-object p0, Lvri;->b:Landroid/content/Context;

    .line 35
    .line 36
    :cond_0
    monitor-exit v2

    .line 37
    goto :goto_1

    .line 38
    :goto_0
    monitor-exit v2
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 39
    throw p0

    .line 40
    :catchall_0
    move-exception p0

    .line 41
    goto :goto_0

    .line 42
    :cond_1
    :goto_1
    sput-object v1, Lvri;->c:Lswj;

    .line 43
    .line 44
    sget-wide v1, Lvrk;->a:J

    .line 45
    .line 46
    new-instance v1, Lcdy;

    .line 47
    .line 48
    const/4 v2, 0x0

    .line 49
    invoke-direct {v1, p0, v2}, Lcdy;-><init>(Ljava/lang/Object;[B)V

    .line 50
    .line 51
    .line 52
    sget-object p0, Lvqo;->a:Lvqo;

    .line 53
    .line 54
    iput-object v1, p0, Lvqo;->d:Lcdy;

    .line 55
    .line 56
    new-instance v1, Labql;

    .line 57
    .line 58
    invoke-direct {v1}, Ljava/lang/Object;-><init>()V

    .line 59
    .line 60
    .line 61
    invoke-static {}, Lvrj;->a()Lvrj;

    .line 62
    .line 63
    .line 64
    move-result-object v2

    .line 65
    iput-object v1, v2, Lvrj;->a:Labql;

    .line 66
    .line 67
    iput-object v0, p0, Lvqo;->c:Lswj;

    .line 68
    .line 69
    new-instance p0, Lswj;

    .line 70
    .line 71
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 72
    .line 73
    .line 74
    sput-object p0, Lrnx;->c:Lswj;

    .line 75
    .line 76
    :cond_2
    return-void
.end method


# virtual methods
.method public final synthetic dump(Landroid/util/Printer;Z)V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic dump(Loby;Landroid/util/Printer;Z)V
    .locals 0

    .line 2
    return-void
.end method

.method public final synthetic ei(Ljava/lang/Class;)V
    .locals 0

    .line 1
    const-string p0, "SurveyManager.onClear"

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

.method public final synthetic ej(Lqph;)V
    .locals 4

    .line 1
    const-string v0, "SurveyManager.onReceive"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    :try_start_0
    check-cast p1, Lrnz;

    .line 7
    .line 8
    iget-object p0, p0, Lrnx;->b:Landroid/content/Context;

    .line 9
    .line 10
    iget-object v0, p1, Lrnz;->a:Ljava/lang/String;

    .line 11
    .line 12
    iget-object p1, p1, Lrnz;->b:Lroa;

    .line 13
    .line 14
    if-eqz p0, :cond_2

    .line 15
    .line 16
    invoke-static {v0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 17
    .line 18
    .line 19
    move-result v1

    .line 20
    if-nez v1, :cond_1

    .line 21
    .line 22
    new-instance v1, Lyld;

    .line 23
    .line 24
    invoke-direct {v1, p1, p0}, Lyld;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 25
    .line 26
    .line 27
    sget-object p1, Lrny;->a:Lomh;

    .line 28
    .line 29
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 30
    .line 31
    .line 32
    move-result-object p1

    .line 33
    check-cast p1, Ljava/lang/Boolean;

    .line 34
    .line 35
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 36
    .line 37
    .line 38
    move-result p1

    .line 39
    new-instance v2, Lvql;

    .line 40
    .line 41
    invoke-direct {v2, p0, v0, v1, p1}, Lvql;-><init>(Landroid/content/Context;Ljava/lang/String;Lyld;Z)V

    .line 42
    .line 43
    .line 44
    invoke-static {p0}, Lrnx;->d(Landroid/content/Context;)V

    .line 45
    .line 46
    .line 47
    iget-object p0, v2, Lvql;->d:Ljava/lang/Object;

    .line 48
    .line 49
    sget-object p1, Lvqq;->a:Lvqq;

    .line 50
    .line 51
    check-cast p0, Ljava/lang/String;

    .line 52
    .line 53
    iput-object p0, p1, Lvqq;->i:Ljava/lang/String;

    .line 54
    .line 55
    iget-object p0, p1, Lvqq;->i:Ljava/lang/String;

    .line 56
    .line 57
    invoke-static {p0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 58
    .line 59
    .line 60
    iget-object p0, p1, Lvqq;->i:Ljava/lang/String;

    .line 61
    .line 62
    invoke-virtual {p1, v2, p0}, Lvqq;->a(Lvql;Ljava/lang/String;)Lvrb;

    .line 63
    .line 64
    .line 65
    move-result-object p0

    .line 66
    sget-object v0, Labup;->a:Labup;

    .line 67
    .line 68
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 69
    .line 70
    .line 71
    move-result-object v0

    .line 72
    iget-object v1, p1, Lvqq;->i:Ljava/lang/String;

    .line 73
    .line 74
    invoke-virtual {v0}, Laawz;->O()V

    .line 75
    .line 76
    .line 77
    iget-object v3, v0, Laawz;->b:Laaxe;

    .line 78
    .line 79
    check-cast v3, Labup;

    .line 80
    .line 81
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 82
    .line 83
    .line 84
    iput-object v1, v3, Labup;->b:Ljava/lang/String;

    .line 85
    .line 86
    invoke-virtual {v0}, Laawz;->O()V

    .line 87
    .line 88
    .line 89
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 90
    .line 91
    check-cast v1, Labup;

    .line 92
    .line 93
    const/4 v3, 0x4

    .line 94
    invoke-static {v3}, La;->am(I)I

    .line 95
    .line 96
    .line 97
    move-result v3

    .line 98
    iput v3, v1, Labup;->c:I

    .line 99
    .line 100
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 101
    .line 102
    .line 103
    move-result-object v0

    .line 104
    check-cast v0, Labup;

    .line 105
    .line 106
    const-string v1, "AIzaSyBmGDOmYcGmylWMKTdQxmf5vXWAuybv7qA"

    .line 107
    .line 108
    invoke-virtual {p1, v2, v1}, Lvqq;->a(Lvql;Ljava/lang/String;)Lvrb;

    .line 109
    .line 110
    .line 111
    move-result-object v1

    .line 112
    new-instance v3, Lvqp;

    .line 113
    .line 114
    invoke-direct {v3, p1, v2, p0}, Lvqp;-><init>(Lvqq;Lvql;Lvrb;)V

    .line 115
    .line 116
    .line 117
    if-nez v0, :cond_0

    .line 118
    .line 119
    const-string p0, "Survey startup config request was null"

    .line 120
    .line 121
    const-string p1, "NetworkCallerGrpc"

    .line 122
    .line 123
    invoke-static {p1, p0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 124
    .line 125
    .line 126
    goto :goto_0

    .line 127
    :cond_0
    sget-wide p0, Lvrk;->a:J

    .line 128
    .line 129
    invoke-static {}, Lvqx;->a()Ljava/util/concurrent/Executor;

    .line 130
    .line 131
    .line 132
    move-result-object p0

    .line 133
    new-instance p1, Lnwf;

    .line 134
    .line 135
    const/16 v2, 0x14

    .line 136
    .line 137
    invoke-direct {p1, v1, v0, v3, v2}, Lnwf;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 138
    .line 139
    .line 140
    invoke-interface {p0, p1}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 141
    .line 142
    .line 143
    :goto_0
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 144
    .line 145
    .line 146
    return-void

    .line 147
    :cond_1
    :try_start_1
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 148
    .line 149
    const-string p1, "Trigger ID cannot be null or empty."

    .line 150
    .line 151
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 152
    .line 153
    .line 154
    throw p0

    .line 155
    :cond_2
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 156
    .line 157
    const-string p1, "Client context is not set."

    .line 158
    .line 159
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 160
    .line 161
    .line 162
    throw p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 163
    :catchall_0
    move-exception p0

    .line 164
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 165
    .line 166
    .line 167
    throw p0
.end method

.method public final gb(Landroid/content/Context;Lqkv;)V
    .locals 1

    .line 1
    const-string p1, "SurveyManager.onCreate"

    .line 2
    .line 3
    invoke-static {p1}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    :try_start_0
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 7
    .line 8
    .line 9
    move-result-object p1

    .line 10
    const-class p2, Lrnz;

    .line 11
    .line 12
    sget-object v0, Lyav;->a:Lyav;

    .line 13
    .line 14
    invoke-virtual {p1, p0, p2, v0}, Lqpm;->a(Lqpl;Ljava/lang/Class;Ljava/util/concurrent/Executor;)Lqph;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 15
    .line 16
    .line 17
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 18
    .line 19
    .line 20
    return-void

    .line 21
    :catchall_0
    move-exception p0

    .line 22
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 23
    .line 24
    .line 25
    throw p0
.end method

.method public final gc()V
    .locals 2

    .line 1
    const-string v0, "SurveyManager.onDestroy"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    :try_start_0
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 7
    .line 8
    .line 9
    move-result-object v0

    .line 10
    const-class v1, Lrnz;

    .line 11
    .line 12
    invoke-virtual {v0, p0, v1}, Lqpm;->g(Lqpl;Ljava/lang/Class;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 13
    .line 14
    .line 15
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 16
    .line 17
    .line 18
    return-void

    .line 19
    :catchall_0
    move-exception p0

    .line 20
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 21
    .line 22
    .line 23
    throw p0
.end method

.method public final synthetic getDumpableTag()Ljava/lang/String;
    .locals 0

    .line 1
    invoke-static {p0}, Lrfl;->B(Lobz;)Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final synthetic supportDumpOnWorkerThread()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method
