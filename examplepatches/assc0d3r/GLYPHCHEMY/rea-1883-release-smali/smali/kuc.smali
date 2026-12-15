.class public Lkuc;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lktw;


# static fields
.field public static final a:Lxhg;


# instance fields
.field public final b:Landroid/content/Context;

.field public final c:Lkrl;

.field public final d:Lrfe;

.field public final e:Ljava/util/concurrent/atomic/AtomicBoolean;

.field public final f:Lqhw;

.field public final g:Ljava/util/concurrent/Executor;

.field public volatile h:Loki;

.field private i:Z

.field private final j:Lpju;

.field private final k:Lrjn;

.field private final l:Lpmi;

.field private final m:Lqpd;

.field private n:Lskw;

.field private o:Ljava/lang/String;

.field private p:Landroid/content/res/Configuration;

.field private final q:Lojl;

.field private final r:Lljj;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/voiceime/extension/VoiceImeExtension"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lkuc;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lqhw;)V
    .locals 6

    .line 1
    new-instance v0, Lkrl;

    .line 2
    .line 3
    invoke-direct {v0, p1}, Lkrl;-><init>(Landroid/content/Context;)V

    .line 4
    .line 5
    .line 6
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    sget-object v1, Lsms;->k:Lomh;

    .line 10
    .line 11
    sget-object v2, Lrfk;->a:Lrfk;

    .line 12
    .line 13
    new-instance v3, Lrfe;

    .line 14
    .line 15
    new-instance v4, Lwrt;

    .line 16
    .line 17
    invoke-virtual {v1}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 18
    .line 19
    .line 20
    invoke-direct {v4, v1}, Lwrt;-><init>(Ljava/lang/Object;)V

    .line 21
    .line 22
    .line 23
    const/4 v1, 0x3

    .line 24
    invoke-direct {v3, v4, v2, v1}, Lrfh;-><init>(Lwrk;Lrfk;I)V

    .line 25
    .line 26
    .line 27
    invoke-virtual {v3}, Lrfh;->j()V

    .line 28
    .line 29
    .line 30
    iput-object v3, p0, Lkuc;->d:Lrfe;

    .line 31
    .line 32
    new-instance v1, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 33
    .line 34
    invoke-direct {v1}, Ljava/util/concurrent/atomic/AtomicBoolean;-><init>()V

    .line 35
    .line 36
    .line 37
    iput-object v1, p0, Lkuc;->e:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 38
    .line 39
    new-instance v1, Lktx;

    .line 40
    .line 41
    invoke-direct {v1, p0}, Lktx;-><init>(Lkuc;)V

    .line 42
    .line 43
    .line 44
    iput-object v1, p0, Lkuc;->j:Lpju;

    .line 45
    .line 46
    new-instance v1, Lkty;

    .line 47
    .line 48
    invoke-direct {v1, p0}, Lkty;-><init>(Lkuc;)V

    .line 49
    .line 50
    .line 51
    iput-object v1, p0, Lkuc;->k:Lrjn;

    .line 52
    .line 53
    new-instance v1, Lktz;

    .line 54
    .line 55
    invoke-direct {v1, p0}, Lktz;-><init>(Lkuc;)V

    .line 56
    .line 57
    .line 58
    iput-object v1, p0, Lkuc;->l:Lpmi;

    .line 59
    .line 60
    new-instance v1, Lgjt;

    .line 61
    .line 62
    const/16 v2, 0xe

    .line 63
    .line 64
    invoke-direct {v1, p0, v2}, Lgjt;-><init>(Ljava/lang/Object;I)V

    .line 65
    .line 66
    .line 67
    new-instance v2, Lgjt;

    .line 68
    .line 69
    const/16 v3, 0xf

    .line 70
    .line 71
    invoke-direct {v2, p0, v3}, Lgjt;-><init>(Ljava/lang/Object;I)V

    .line 72
    .line 73
    .line 74
    sget-object v3, Lnbr;->a:Lqpc;

    .line 75
    .line 76
    invoke-virtual {v3}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 77
    .line 78
    .line 79
    move-result-object v3

    .line 80
    sget-object v4, Lqpg;->a:Ljava/util/Map;

    .line 81
    .line 82
    new-instance v4, Lqpf;

    .line 83
    .line 84
    const/4 v5, 0x0

    .line 85
    invoke-direct {v4, v5, v1, v2, v3}, Lqpf;-><init>(ZLjava/lang/Runnable;Ljava/lang/Runnable;Ljava/lang/Class;)V

    .line 86
    .line 87
    .line 88
    iput-object v4, p0, Lkuc;->m:Lqpd;

    .line 89
    .line 90
    new-instance v1, Lkub;

    .line 91
    .line 92
    invoke-direct {v1, p0}, Lkub;-><init>(Lkuc;)V

    .line 93
    .line 94
    .line 95
    iput-object v1, p0, Lkuc;->q:Lojl;

    .line 96
    .line 97
    iput-object p1, p0, Lkuc;->b:Landroid/content/Context;

    .line 98
    .line 99
    iput-object p2, p0, Lkuc;->f:Lqhw;

    .line 100
    .line 101
    iput-object v0, p0, Lkuc;->c:Lkrl;

    .line 102
    .line 103
    new-instance p1, Lljj;

    .line 104
    .line 105
    invoke-direct {p1}, Ljava/lang/Object;-><init>()V

    .line 106
    .line 107
    .line 108
    iput-object p1, p0, Lkuc;->r:Lljj;

    .line 109
    .line 110
    sget-boolean p1, Lskm;->b:Z

    .line 111
    .line 112
    if-eqz p1, :cond_0

    .line 113
    .line 114
    sget-object p1, Lyav;->a:Lyav;

    .line 115
    .line 116
    goto :goto_0

    .line 117
    :cond_0
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 118
    .line 119
    .line 120
    move-result-object p1

    .line 121
    iget-object p1, p1, Lnqa;->c:Lycf;

    .line 122
    .line 123
    :goto_0
    iput-object p1, p0, Lkuc;->g:Ljava/util/concurrent/Executor;

    .line 124
    .line 125
    return-void
.end method


# virtual methods
.method public final dump(Landroid/util/Printer;Z)V
    .locals 0

    .line 1
    invoke-static {}, Lkqu;->e()Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-static {p0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 6
    .line 7
    .line 8
    move-result p2

    .line 9
    if-nez p2, :cond_0

    .line 10
    .line 11
    const-string p2, "  "

    .line 12
    .line 13
    invoke-virtual {p2, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    invoke-interface {p1, p0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 18
    .line 19
    .line 20
    :cond_0
    return-void
.end method

.method public final synthetic dump(Loby;Landroid/util/Printer;Z)V
    .locals 0

    const/4 p1, 0x0

    .line 21
    invoke-interface {p0, p2, p1}, Lobz;->dump(Landroid/util/Printer;Z)V

    return-void
.end method

.method public final fH(Lpho;Landroid/view/inputmethod/EditorInfo;ZLjava/util/Map;Lojw;)Z
    .locals 1

    .line 1
    sget-object p2, Lsnk;->Q:Lomh;

    .line 2
    .line 3
    invoke-interface {p2}, Lomh;->g()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p2

    .line 7
    check-cast p2, Ljava/lang/Boolean;

    .line 8
    .line 9
    invoke-virtual {p2}, Ljava/lang/Boolean;->booleanValue()Z

    .line 10
    .line 11
    .line 12
    move-result p2

    .line 13
    const/4 p4, 0x1

    .line 14
    if-nez p2, :cond_1

    .line 15
    .line 16
    iget-object p2, p0, Lkuc;->r:Lljj;

    .line 17
    .line 18
    invoke-virtual {p2}, Lljj;->c()V

    .line 19
    .line 20
    .line 21
    invoke-interface {p1}, Lpho;->h()Lskw;

    .line 22
    .line 23
    .line 24
    move-result-object p2

    .line 25
    invoke-interface {p1}, Lpho;->q()Ljava/lang/String;

    .line 26
    .line 27
    .line 28
    move-result-object p1

    .line 29
    invoke-static {}, Lriw;->c()Landroid/content/res/Configuration;

    .line 30
    .line 31
    .line 32
    move-result-object p5

    .line 33
    iput-boolean p3, p0, Lkuc;->i:Z

    .line 34
    .line 35
    iget-object p3, p0, Lkuc;->e:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 36
    .line 37
    const/4 v0, 0x0

    .line 38
    invoke-virtual {p3, v0}, Ljava/util/concurrent/atomic/AtomicBoolean;->getAndSet(Z)Z

    .line 39
    .line 40
    .line 41
    move-result p3

    .line 42
    if-eqz p3, :cond_0

    .line 43
    .line 44
    iget-object p3, p0, Lkuc;->n:Lskw;

    .line 45
    .line 46
    invoke-virtual {p2, p3}, Lskw;->equals(Ljava/lang/Object;)Z

    .line 47
    .line 48
    .line 49
    move-result p3

    .line 50
    if-eqz p3, :cond_0

    .line 51
    .line 52
    iget-object p3, p0, Lkuc;->o:Ljava/lang/String;

    .line 53
    .line 54
    invoke-virtual {p1, p3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 55
    .line 56
    .line 57
    move-result p3

    .line 58
    if-eqz p3, :cond_0

    .line 59
    .line 60
    if-eqz p5, :cond_0

    .line 61
    .line 62
    iget-object p3, p0, Lkuc;->p:Landroid/content/res/Configuration;

    .line 63
    .line 64
    if-eqz p3, :cond_0

    .line 65
    .line 66
    invoke-virtual {p5, p3}, Landroid/content/res/Configuration;->equals(Landroid/content/res/Configuration;)Z

    .line 67
    .line 68
    .line 69
    move-result p3

    .line 70
    if-eqz p3, :cond_0

    .line 71
    .line 72
    new-instance p3, Lkak;

    .line 73
    .line 74
    const/16 v0, 0x14

    .line 75
    .line 76
    invoke-direct {p3, p0, v0}, Lkak;-><init>(Ljava/lang/Object;I)V

    .line 77
    .line 78
    .line 79
    const-string v0, ""

    .line 80
    .line 81
    invoke-static {v0, p3}, Lkrl;->g(Ljava/lang/String;Ljava/util/function/Consumer;)V

    .line 82
    .line 83
    .line 84
    :cond_0
    iput-object p2, p0, Lkuc;->n:Lskw;

    .line 85
    .line 86
    iput-object p1, p0, Lkuc;->o:Ljava/lang/String;

    .line 87
    .line 88
    iput-object p5, p0, Lkuc;->p:Landroid/content/res/Configuration;

    .line 89
    .line 90
    :cond_1
    return p4
.end method

.method public final synthetic ga()V
    .locals 0

    .line 1
    return-void
.end method

.method public final gb(Landroid/content/Context;Lqkv;)V
    .locals 2

    .line 1
    const-string p1, "VoiceImeExtension.onCreate"

    .line 2
    .line 3
    invoke-static {p1}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    :try_start_0
    new-instance p1, Lkrf;

    .line 7
    .line 8
    invoke-direct {p1}, Ljava/lang/Object;-><init>()V

    .line 9
    .line 10
    .line 11
    invoke-static {p1}, Lkqu;->k(Lktd;)V

    .line 12
    .line 13
    .line 14
    iget-object p1, p0, Lkuc;->j:Lpju;

    .line 15
    .line 16
    sget-object p2, Lyav;->a:Lyav;

    .line 17
    .line 18
    invoke-virtual {p1, p2}, Lpju;->g(Ljava/util/concurrent/Executor;)V

    .line 19
    .line 20
    .line 21
    iget-object p1, p0, Lkuc;->l:Lpmi;

    .line 22
    .line 23
    invoke-virtual {p1, p2}, Lpmi;->f(Ljava/util/concurrent/Executor;)V

    .line 24
    .line 25
    .line 26
    iget-object p1, p0, Lkuc;->k:Lrjn;

    .line 27
    .line 28
    sget-object p2, Lnqi;->b:Lnqi;

    .line 29
    .line 30
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 31
    .line 32
    .line 33
    move-result-object v0

    .line 34
    const-class v1, Lrjo;

    .line 35
    .line 36
    invoke-virtual {v0, p1, v1, p2}, Lqpm;->e(Lqpl;Ljava/lang/Class;Ljava/util/concurrent/Executor;)V

    .line 37
    .line 38
    .line 39
    iget-object p0, p0, Lkuc;->m:Lqpd;

    .line 40
    .line 41
    invoke-virtual {p0, p2}, Lqpd;->e(Ljava/util/concurrent/Executor;)V

    .line 42
    .line 43
    .line 44
    sget-object p0, Lsmx;->a:Lqpc;

    .line 45
    .line 46
    invoke-static {p0}, Lqpg;->g(Lqpc;)Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 47
    .line 48
    .line 49
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 50
    .line 51
    .line 52
    return-void

    .line 53
    :catchall_0
    move-exception p0

    .line 54
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 55
    .line 56
    .line 57
    throw p0
.end method

.method public final gc()V
    .locals 2

    .line 1
    const-string v0, "VoiceImeExtension.onDestroy"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    :try_start_0
    iget-object v0, p0, Lkuc;->j:Lpju;

    .line 7
    .line 8
    invoke-virtual {v0}, Lpju;->h()V

    .line 9
    .line 10
    .line 11
    iget-object v0, p0, Lkuc;->l:Lpmi;

    .line 12
    .line 13
    invoke-virtual {v0}, Lpmi;->g()V

    .line 14
    .line 15
    .line 16
    iget-object v0, p0, Lkuc;->k:Lrjn;

    .line 17
    .line 18
    invoke-virtual {v0}, Lrjn;->f()V

    .line 19
    .line 20
    .line 21
    iget-object v0, p0, Lkuc;->m:Lqpd;

    .line 22
    .line 23
    invoke-virtual {v0}, Lqpd;->g()V

    .line 24
    .line 25
    .line 26
    const-class v0, Lktq;

    .line 27
    .line 28
    monitor-enter v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 29
    const/4 v1, 0x0

    .line 30
    :try_start_1
    sput-object v1, Lktq;->k:Lsmo;

    .line 31
    .line 32
    monitor-exit v0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 33
    :try_start_2
    const-string v0, "VoiceImeExtension"

    .line 34
    .line 35
    invoke-static {v0}, Lsmu;->c(Ljava/lang/String;)V

    .line 36
    .line 37
    .line 38
    iget-object v0, p0, Lkuc;->h:Loki;

    .line 39
    .line 40
    if-eqz v0, :cond_0

    .line 41
    .line 42
    iget-object v0, p0, Lkuc;->h:Loki;

    .line 43
    .line 44
    iget-object p0, p0, Lkuc;->q:Lojl;

    .line 45
    .line 46
    invoke-virtual {v0, p0}, Loki;->ak(Lojl;)V

    .line 47
    .line 48
    .line 49
    :cond_0
    sget-object p0, Lsmx;->a:Lqpc;

    .line 50
    .line 51
    invoke-static {p0}, Lqpg;->h(Lqpc;)Z
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 52
    .line 53
    .line 54
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 55
    .line 56
    .line 57
    return-void

    .line 58
    :goto_0
    :try_start_3
    monitor-exit v0
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 59
    :try_start_4
    throw p0
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_1

    .line 60
    :catchall_0
    move-exception p0

    .line 61
    goto :goto_0

    .line 62
    :catchall_1
    move-exception p0

    .line 63
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 64
    .line 65
    .line 66
    throw p0
.end method

.method public final synthetic gd(JJ)V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic ge()V
    .locals 0

    .line 1
    return-void
.end method

.method public final getDumpableTag()Ljava/lang/String;
    .locals 0

    .line 1
    const-string p0, "VoiceImeExtension"

    .line 2
    .line 3
    return-object p0
.end method

.method public final gk(Lpho;Landroid/view/inputmethod/EditorInfo;)J
    .locals 3

    .line 1
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    const-class v0, Lpmj;

    .line 6
    .line 7
    invoke-virtual {p1, v0}, Lqpm;->b(Ljava/lang/Class;)Lqpi;

    .line 8
    .line 9
    .line 10
    move-result-object p1

    .line 11
    check-cast p1, Lpmj;

    .line 12
    .line 13
    const/4 v0, 0x0

    .line 14
    if-eqz p1, :cond_0

    .line 15
    .line 16
    iget-boolean p1, p1, Lpmj;->f:Z

    .line 17
    .line 18
    if-eqz p1, :cond_0

    .line 19
    .line 20
    const/4 v0, 0x1

    .line 21
    :cond_0
    iget-object p0, p0, Lkuc;->b:Landroid/content/Context;

    .line 22
    .line 23
    sget-object p1, Lrjb;->b:Lqpc;

    .line 24
    .line 25
    invoke-static {p1}, Lqpg;->f(Lqpc;)Z

    .line 26
    .line 27
    .line 28
    move-result p1

    .line 29
    invoke-static {p0, p2, p1}, Lvki;->aG(Landroid/content/Context;Landroid/view/inputmethod/EditorInfo;Z)Z

    .line 30
    .line 31
    .line 32
    move-result p1

    .line 33
    if-eqz p1, :cond_1

    .line 34
    .line 35
    const-wide/16 p0, 0x6000

    .line 36
    .line 37
    goto :goto_0

    .line 38
    :cond_1
    invoke-static {}, Ltly;->a()Z

    .line 39
    .line 40
    .line 41
    move-result p1

    .line 42
    const-wide/16 v1, 0x2000

    .line 43
    .line 44
    if-nez p1, :cond_3

    .line 45
    .line 46
    invoke-static {p0, p2}, Lvki;->aI(Landroid/content/Context;Landroid/view/inputmethod/EditorInfo;)Z

    .line 47
    .line 48
    .line 49
    move-result p1

    .line 50
    if-eqz p1, :cond_2

    .line 51
    .line 52
    const-wide/16 p0, 0x4000

    .line 53
    .line 54
    goto :goto_0

    .line 55
    :cond_2
    invoke-static {p0, p2, v0}, Lvki;->aH(Landroid/content/Context;Landroid/view/inputmethod/EditorInfo;Z)Z

    .line 56
    .line 57
    .line 58
    move-result p0

    .line 59
    if-eqz p0, :cond_4

    .line 60
    .line 61
    :cond_3
    move-wide p0, v1

    .line 62
    goto :goto_0

    .line 63
    :cond_4
    const-wide/16 p0, 0x0

    .line 64
    .line 65
    :goto_0
    return-wide p0
.end method

.method public final synthetic gy(Lqge;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic hD(Lpho;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic hE()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public final hF()Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method

.method public final hG(Loki;)V
    .locals 3

    .line 1
    iget-object v0, p0, Lkuc;->h:Loki;

    .line 2
    .line 3
    iput-object p1, p0, Lkuc;->h:Loki;

    .line 4
    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    iget-object v1, p0, Lkuc;->q:Lojl;

    .line 8
    .line 9
    invoke-virtual {v0, v1}, Loki;->ak(Lojl;)V

    .line 10
    .line 11
    .line 12
    const-string v0, "VoiceImeExtension"

    .line 13
    .line 14
    invoke-static {v0}, Lsmu;->c(Ljava/lang/String;)V

    .line 15
    .line 16
    .line 17
    const-class v0, Lktq;

    .line 18
    .line 19
    monitor-enter v0

    .line 20
    const/4 v1, 0x0

    .line 21
    :try_start_0
    sput-object v1, Lktq;->k:Lsmo;

    .line 22
    .line 23
    monitor-exit v0

    .line 24
    goto :goto_1

    .line 25
    :goto_0
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 26
    throw p0

    .line 27
    :catchall_0
    move-exception p0

    .line 28
    goto :goto_0

    .line 29
    :cond_0
    :goto_1
    if-eqz p1, :cond_1

    .line 30
    .line 31
    new-instance v0, Lkro;

    .line 32
    .line 33
    new-instance v1, Lgbb;

    .line 34
    .line 35
    const/16 v2, 0x11

    .line 36
    .line 37
    invoke-direct {v1, p0, v2}, Lgbb;-><init>(Ljava/lang/Object;I)V

    .line 38
    .line 39
    .line 40
    invoke-direct {v0, p1, v1}, Lkro;-><init>(Loki;Ljava/util/function/Consumer;)V

    .line 41
    .line 42
    .line 43
    const-string v1, "VoiceImeExtension"

    .line 44
    .line 45
    invoke-static {v1, v0}, Lsmu;->a(Ljava/lang/String;Lsml;)V

    .line 46
    .line 47
    .line 48
    new-instance v0, Lkqv;

    .line 49
    .line 50
    invoke-direct {v0, p1}, Lkqv;-><init>(Loki;)V

    .line 51
    .line 52
    .line 53
    const-class v1, Lktq;

    .line 54
    .line 55
    monitor-enter v1

    .line 56
    :try_start_1
    sput-object v0, Lktq;->k:Lsmo;

    .line 57
    .line 58
    monitor-exit v1
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 59
    iget-object p0, p0, Lkuc;->q:Lojl;

    .line 60
    .line 61
    const/16 v0, 0x44c

    .line 62
    .line 63
    invoke-virtual {p1, p0, v0}, Loki;->Y(Lojl;I)V

    .line 64
    .line 65
    .line 66
    goto :goto_3

    .line 67
    :goto_2
    :try_start_2
    monitor-exit v1
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 68
    throw p0

    .line 69
    :catchall_1
    move-exception p0

    .line 70
    goto :goto_2

    .line 71
    :cond_1
    :goto_3
    return-void
.end method

.method public final synthetic hH()V
    .locals 0

    .line 1
    return-void
.end method

.method public final hp()V
    .locals 1

    .line 1
    sget-object v0, Lsnk;->Q:Lomh;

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
    if-nez v0, :cond_0

    .line 14
    .line 15
    iget-object p0, p0, Lkuc;->r:Lljj;

    .line 16
    .line 17
    invoke-virtual {p0}, Lljj;->d()V

    .line 18
    .line 19
    .line 20
    :cond_0
    return-void
.end method

.method public final k(Landroid/view/inputmethod/EditorInfo;Z)V
    .locals 0

    .line 1
    iget-boolean p1, p0, Lkuc;->i:Z

    .line 2
    .line 3
    if-eq p2, p1, :cond_0

    .line 4
    .line 5
    iput-boolean p2, p0, Lkuc;->i:Z

    .line 6
    .line 7
    iget-object p0, p0, Lkuc;->e:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 8
    .line 9
    const/4 p1, 0x0

    .line 10
    invoke-virtual {p0, p1}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 11
    .line 12
    .line 13
    :cond_0
    return-void
.end method

.method public final m(Lojj;)Z
    .locals 3

    .line 1
    sget-object v0, Lsnk;->Q:Lomh;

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
    const/4 v1, 0x0

    .line 14
    if-nez v0, :cond_0

    .line 15
    .line 16
    iget-object p1, p1, Lojj;->b:[Lqey;

    .line 17
    .line 18
    aget-object p1, p1, v1

    .line 19
    .line 20
    iget p1, p1, Lqey;->c:I

    .line 21
    .line 22
    const/16 v0, -0x27ce

    .line 23
    .line 24
    if-ne p1, v0, :cond_0

    .line 25
    .line 26
    iget-object p1, p0, Lkuc;->r:Lljj;

    .line 27
    .line 28
    iget-object v0, p0, Lkuc;->b:Landroid/content/Context;

    .line 29
    .line 30
    new-instance v1, Lkak;

    .line 31
    .line 32
    const/16 v2, 0x14

    .line 33
    .line 34
    invoke-direct {v1, p0, v2}, Lkak;-><init>(Ljava/lang/Object;I)V

    .line 35
    .line 36
    .line 37
    iget-object p0, p0, Lkuc;->f:Lqhw;

    .line 38
    .line 39
    invoke-virtual {p1, v0, v1, p0}, Lljj;->b(Landroid/content/Context;Ljava/util/function/Consumer;Lqhw;)V

    .line 40
    .line 41
    .line 42
    const/4 v1, 0x1

    .line 43
    :cond_0
    return v1
.end method

.method public final n()Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method

.method public final synthetic supportDumpOnWorkerThread()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method
