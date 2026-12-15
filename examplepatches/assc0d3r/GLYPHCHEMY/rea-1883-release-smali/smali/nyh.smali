.class public final Lnyh;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lqkk;


# static fields
.field public static final a:Lqua;

.field private static final b:Lxhg;


# instance fields
.field private final c:Lacwc;

.field private final d:Lqhw;

.field private final e:Ladci;

.field private final f:Lnyd;

.field private g:Lnyk;

.field private h:Landroid/content/Context;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    new-instance v0, Lqua;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lnyh;->a:Lqua;

    .line 7
    .line 8
    const-string v0, "com/google/android/libraries/inputmethod/conversationid/impl/ConversationIdModule"

    .line 9
    .line 10
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    sput-object v0, Lnyh;->b:Lxhg;

    .line 15
    .line 16
    return-void
.end method

.method public constructor <init>(Lacwc;Lqhw;)V
    .locals 1

    .line 1
    const-string v0, "lightweightContext"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object p1, p0, Lnyh;->c:Lacwc;

    .line 10
    .line 11
    iput-object p2, p0, Lnyh;->d:Lqhw;

    .line 12
    .line 13
    invoke-static {p1}, Ladcl;->g(Lacwc;)Ladci;

    .line 14
    .line 15
    .line 16
    move-result-object p1

    .line 17
    iput-object p1, p0, Lnyh;->e:Ladci;

    .line 18
    .line 19
    new-instance v0, Lnyc;

    .line 20
    .line 21
    invoke-direct {v0, p1, p2}, Lnyc;-><init>(Ladci;Lqhw;)V

    .line 22
    .line 23
    .line 24
    iput-object v0, p0, Lnyh;->f:Lnyd;

    .line 25
    .line 26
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

.method public final gb(Landroid/content/Context;Lqkv;)V
    .locals 5

    .line 1
    const-string v0, "ConversationIdModule.onCreate"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v0, "ConversationIdModule.kt"

    .line 7
    .line 8
    const-string v1, "appContext"

    .line 9
    .line 10
    :try_start_0
    invoke-static {p1, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 11
    .line 12
    .line 13
    const-string v2, "def"

    .line 14
    .line 15
    invoke-static {p2, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 16
    .line 17
    .line 18
    iput-object p1, p0, Lnyh;->h:Landroid/content/Context;

    .line 19
    .line 20
    sget-object p2, Lnyk;->a:Lxhg;

    .line 21
    .line 22
    invoke-static {p1}, Lqua;->k(Landroid/content/Context;)Z

    .line 23
    .line 24
    .line 25
    move-result p2
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 26
    const-string v2, "onCreate"

    .line 27
    .line 28
    if-eqz p2, :cond_0

    .line 29
    .line 30
    :try_start_1
    new-instance p2, Landroid/content/IntentFilter;

    .line 31
    .line 32
    invoke-direct {p2}, Landroid/content/IntentFilter;-><init>()V

    .line 33
    .line 34
    .line 35
    const-string v3, "com.google.android.apps.miphone.astrea.ACTION_CONVERSATION_ENTERED"

    .line 36
    .line 37
    invoke-virtual {p2, v3}, Landroid/content/IntentFilter;->addAction(Ljava/lang/String;)V

    .line 38
    .line 39
    .line 40
    const-string v3, "com.google.android.apps.miphone.astrea.ACTION_CONVERSATION_EXITED"

    .line 41
    .line 42
    invoke-virtual {p2, v3}, Landroid/content/IntentFilter;->addAction(Ljava/lang/String;)V

    .line 43
    .line 44
    .line 45
    new-instance v3, Lnyk;

    .line 46
    .line 47
    iget-object v4, p0, Lnyh;->d:Lqhw;

    .line 48
    .line 49
    invoke-direct {v3, v4}, Lnyk;-><init>(Lqhw;)V

    .line 50
    .line 51
    .line 52
    iput-object v3, p0, Lnyh;->g:Lnyk;

    .line 53
    .line 54
    const/4 v4, 0x1

    .line 55
    invoke-static {p1, v3, p2, v4}, Lpjh;->aS(Landroid/content/Context;Landroid/content/BroadcastReceiver;Landroid/content/IntentFilter;Z)Landroid/content/Intent;

    .line 56
    .line 57
    .line 58
    sget-object p2, Lnyh;->b:Lxhg;

    .line 59
    .line 60
    invoke-virtual {p2}, Lxgw;->b()Lxhu;

    .line 61
    .line 62
    .line 63
    move-result-object p2

    .line 64
    const-string v3, "com/google/android/libraries/inputmethod/conversationid/impl/ConversationIdModule"

    .line 65
    .line 66
    const/16 v4, 0x2c

    .line 67
    .line 68
    invoke-interface {p2, v3, v2, v4, v0}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 69
    .line 70
    .line 71
    move-result-object p2

    .line 72
    check-cast p2, Lxhd;

    .line 73
    .line 74
    const-string v0, "Registered dynamic ConversationIdReceiver"

    .line 75
    .line 76
    invoke-interface {p2, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 77
    .line 78
    .line 79
    :cond_0
    iget-object p0, p0, Lnyh;->f:Lnyd;

    .line 80
    .line 81
    invoke-static {p1, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 82
    .line 83
    .line 84
    move-object p2, p0

    .line 85
    check-cast p2, Lnyc;

    .line 86
    .line 87
    iput-object p1, p2, Lnyc;->e:Landroid/content/Context;

    .line 88
    .line 89
    invoke-static {p1}, Lqua;->k(Landroid/content/Context;)Z

    .line 90
    .line 91
    .line 92
    move-result p1

    .line 93
    if-eqz p1, :cond_1

    .line 94
    .line 95
    sget-object p0, Lnyc;->b:Lxhg;

    .line 96
    .line 97
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 98
    .line 99
    .line 100
    move-result-object p0

    .line 101
    const-string p1, "com/google/android/libraries/inputmethod/conversationid/impl/AstreaConnection"

    .line 102
    .line 103
    const-string p2, "AstreaConnection.kt"

    .line 104
    .line 105
    const/16 v0, 0x32

    .line 106
    .line 107
    invoke-interface {p0, p1, v2, v0, p2}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 108
    .line 109
    .line 110
    move-result-object p0

    .line 111
    check-cast p0, Lxhd;

    .line 112
    .line 113
    const-string p1, "Using broadcast for conversation ID; skipping bindService()"

    .line 114
    .line 115
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 116
    .line 117
    .line 118
    goto :goto_0

    .line 119
    :cond_1
    check-cast p0, Lnyc;

    .line 120
    .line 121
    invoke-virtual {p0}, Lnyc;->a()V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 122
    .line 123
    .line 124
    :goto_0
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 125
    .line 126
    .line 127
    return-void

    .line 128
    :catchall_0
    move-exception p0

    .line 129
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 130
    .line 131
    .line 132
    throw p0
.end method

.method public final gc()V
    .locals 6

    .line 1
    const-string v0, "ConversationIdModule.onDestroy"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v0, "ConversationIdModule.kt"

    .line 7
    .line 8
    :try_start_0
    iget-object v1, p0, Lnyh;->g:Lnyk;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 9
    .line 10
    const/4 v2, 0x0

    .line 11
    if-eqz v1, :cond_1

    .line 12
    .line 13
    :try_start_1
    iget-object v3, p0, Lnyh;->h:Landroid/content/Context;

    .line 14
    .line 15
    if-eqz v3, :cond_0

    .line 16
    .line 17
    invoke-virtual {v3, v1}, Landroid/content/Context;->unregisterReceiver(Landroid/content/BroadcastReceiver;)V
    :try_end_1
    .catch Ljava/lang/IllegalArgumentException; {:try_start_1 .. :try_end_1} :catch_0
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 18
    .line 19
    .line 20
    goto :goto_0

    .line 21
    :catch_0
    move-exception v1

    .line 22
    :try_start_2
    sget-object v3, Lnyh;->b:Lxhg;

    .line 23
    .line 24
    invoke-virtual {v3}, Lxgw;->d()Lxhu;

    .line 25
    .line 26
    .line 27
    move-result-object v3

    .line 28
    check-cast v3, Lxhd;

    .line 29
    .line 30
    invoke-interface {v3, v1}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 31
    .line 32
    .line 33
    move-result-object v1

    .line 34
    const-string v3, "com/google/android/libraries/inputmethod/conversationid/impl/ConversationIdModule"

    .line 35
    .line 36
    const-string v4, "onDestroy$<anonymous>"

    .line 37
    .line 38
    const/16 v5, 0x36

    .line 39
    .line 40
    invoke-interface {v1, v3, v4, v5, v0}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 41
    .line 42
    .line 43
    move-result-object v0

    .line 44
    check-cast v0, Lxhd;

    .line 45
    .line 46
    const-string v1, "Receiver not registered when unregistering."

    .line 47
    .line 48
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 49
    .line 50
    .line 51
    :cond_0
    :goto_0
    iput-object v2, p0, Lnyh;->g:Lnyk;

    .line 52
    .line 53
    :cond_1
    iput-object v2, p0, Lnyh;->h:Landroid/content/Context;

    .line 54
    .line 55
    iget-object v0, p0, Lnyh;->f:Lnyd;

    .line 56
    .line 57
    move-object v1, v0

    .line 58
    check-cast v1, Lnyc;

    .line 59
    .line 60
    iget-object v1, v1, Lnyc;->d:Ladds;

    .line 61
    .line 62
    if-eqz v1, :cond_2

    .line 63
    .line 64
    invoke-interface {v1, v2}, Ladds;->t(Ljava/util/concurrent/CancellationException;)V

    .line 65
    .line 66
    .line 67
    :cond_2
    move-object v1, v0

    .line 68
    check-cast v1, Lnyc;

    .line 69
    .line 70
    iput-object v2, v1, Lnyc;->d:Ladds;

    .line 71
    .line 72
    check-cast v0, Lnyc;

    .line 73
    .line 74
    invoke-virtual {v0}, Lnyc;->b()V

    .line 75
    .line 76
    .line 77
    iget-object p0, p0, Lnyh;->e:Ladci;

    .line 78
    .line 79
    invoke-static {p0, v2}, Ladcl;->i(Ladci;Ljava/util/concurrent/CancellationException;)V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 80
    .line 81
    .line 82
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 83
    .line 84
    .line 85
    return-void

    .line 86
    :catchall_0
    move-exception p0

    .line 87
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 88
    .line 89
    .line 90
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
