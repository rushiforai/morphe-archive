.class public final Lkrx;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lsmf;
.implements Ltlv;


# static fields
.field private static final G:Lj$/time/Duration;

.field public static final a:Lxhg;


# instance fields
.field public A:Z

.field public final B:Lsmi;

.field public C:Lycd;

.field public D:Landroid/view/inputmethod/EditorInfo;

.field public volatile E:Z

.field public volatile F:Z

.field private final H:Lkto;

.field private I:Z

.field private J:Ltlw;

.field private final K:Ladxy;

.field public final b:Lkrl;

.field public final c:Lycf;

.field public final d:Ljava/util/concurrent/Executor;

.field public final e:Lqhw;

.field public final f:Landroid/content/Context;

.field public final g:Lksf;

.field public final h:Lkqt;

.field public volatile i:Lkrw;

.field public final j:Lksl;

.field public final k:Ljava/lang/Object;

.field public final l:Lsmh;

.field public final m:Lkto;

.field public n:Lycd;

.field public final o:Lkqn;

.field public final p:Lqzm;

.field public final q:Ljava/util/function/Consumer;

.field public final r:Ltlm;

.field public final s:Lmrd;

.field public t:Ljava/util/List;

.field public u:Ljava/util/List;

.field public v:Lkrd;

.field public w:Lktt;

.field public volatile x:Lktg;

.field public y:Lmsa;

.field public z:Lqge;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/voiceime/VoiceInputManager"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lkrx;->a:Lxhg;

    .line 8
    .line 9
    const-wide/16 v0, 0x5

    .line 10
    .line 11
    invoke-static {v0, v1}, Lj$/time/Duration;->ofSeconds(J)Lj$/time/Duration;

    .line 12
    .line 13
    .line 14
    const-wide/16 v0, 0x28

    .line 15
    .line 16
    invoke-static {v0, v1}, Lj$/time/Duration;->ofSeconds(J)Lj$/time/Duration;

    .line 17
    .line 18
    .line 19
    move-result-object v0

    .line 20
    sput-object v0, Lkrx;->G:Lj$/time/Duration;

    .line 21
    .line 22
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lsmi;Lsmh;Lsmo;Ljava/util/function/Consumer;)V
    .locals 5

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Ljava/lang/Object;

    .line 5
    .line 6
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lkrx;->k:Ljava/lang/Object;

    .line 10
    .line 11
    const/4 v0, 0x0

    .line 12
    iput-boolean v0, p0, Lkrx;->I:Z

    .line 13
    .line 14
    iput-boolean v0, p0, Lkrx;->E:Z

    .line 15
    .line 16
    iput-boolean v0, p0, Lkrx;->F:Z

    .line 17
    .line 18
    iput-object p1, p0, Lkrx;->f:Landroid/content/Context;

    .line 19
    .line 20
    iput-object p2, p0, Lkrx;->B:Lsmi;

    .line 21
    .line 22
    invoke-interface {p2}, Lsmi;->b()Lmrd;

    .line 23
    .line 24
    .line 25
    move-result-object v0

    .line 26
    iput-object v0, p0, Lkrx;->s:Lmrd;

    .line 27
    .line 28
    new-instance v0, Lkrl;

    .line 29
    .line 30
    invoke-direct {v0, p1}, Lkrl;-><init>(Landroid/content/Context;)V

    .line 31
    .line 32
    .line 33
    iput-object v0, p0, Lkrx;->b:Lkrl;

    .line 34
    .line 35
    sget-object v1, Lnqi;->a:Lnqi;

    .line 36
    .line 37
    iput-object v1, p0, Lkrx;->c:Lycf;

    .line 38
    .line 39
    invoke-interface {p2}, Lsmi;->e()Lqhw;

    .line 40
    .line 41
    .line 42
    move-result-object v2

    .line 43
    iput-object v2, p0, Lkrx;->e:Lqhw;

    .line 44
    .line 45
    iput-object p3, p0, Lkrx;->l:Lsmh;

    .line 46
    .line 47
    new-instance v3, Ladxy;

    .line 48
    .line 49
    invoke-direct {v3, p0}, Ladxy;-><init>(Lkrx;)V

    .line 50
    .line 51
    .line 52
    iput-object v3, p0, Lkrx;->K:Ladxy;

    .line 53
    .line 54
    new-instance v4, Lksl;

    .line 55
    .line 56
    invoke-direct {v4, p3}, Lksl;-><init>(Lsmh;)V

    .line 57
    .line 58
    .line 59
    iput-object v4, p0, Lkrx;->j:Lksl;

    .line 60
    .line 61
    new-instance p3, Lksf;

    .line 62
    .line 63
    invoke-direct {p3, p1, v3, v4, p4}, Lksf;-><init>(Landroid/content/Context;Ladxy;Lksl;Lsmo;)V

    .line 64
    .line 65
    .line 66
    iput-object p3, p0, Lkrx;->g:Lksf;

    .line 67
    .line 68
    new-instance p3, Lkqt;

    .line 69
    .line 70
    invoke-direct {p3, p1, p2}, Lkqt;-><init>(Landroid/content/Context;Lsmi;)V

    .line 71
    .line 72
    .line 73
    iput-object p3, p0, Lkrx;->h:Lkqt;

    .line 74
    .line 75
    iput-object p5, p0, Lkrx;->q:Ljava/util/function/Consumer;

    .line 76
    .line 77
    new-instance p3, Lkto;

    .line 78
    .line 79
    new-instance p4, Lgjt;

    .line 80
    .line 81
    const/16 p5, 0xb

    .line 82
    .line 83
    invoke-direct {p4, p0, p5}, Lgjt;-><init>(Ljava/lang/Object;I)V

    .line 84
    .line 85
    .line 86
    const/4 p5, 0x0

    .line 87
    invoke-virtual {p0, p5}, Lkrx;->b(Lrjh;)Lj$/time/Duration;

    .line 88
    .line 89
    .line 90
    move-result-object v3

    .line 91
    invoke-direct {p3, v1, p4, v3}, Lkto;-><init>(Ljava/util/concurrent/ScheduledExecutorService;Ljava/lang/Runnable;Lj$/time/Duration;)V

    .line 92
    .line 93
    .line 94
    iput-object p3, p0, Lkrx;->m:Lkto;

    .line 95
    .line 96
    new-instance p3, Lkqn;

    .line 97
    .line 98
    invoke-static {p2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 99
    .line 100
    .line 101
    new-instance p4, Lgbb;

    .line 102
    .line 103
    const/16 v1, 0x10

    .line 104
    .line 105
    invoke-direct {p4, p2, v1}, Lgbb;-><init>(Ljava/lang/Object;I)V

    .line 106
    .line 107
    .line 108
    invoke-direct {p3, p1, v0, v2, p4}, Lkqn;-><init>(Landroid/content/Context;Lkrl;Lqhw;Ljava/util/function/Consumer;)V

    .line 109
    .line 110
    .line 111
    iput-object p3, p0, Lkrx;->o:Lkqn;

    .line 112
    .line 113
    invoke-static {p1, p5}, Lqzm;->H(Landroid/content/Context;Ljava/lang/String;)Lqzm;

    .line 114
    .line 115
    .line 116
    move-result-object p1

    .line 117
    iput-object p1, p0, Lkrx;->p:Lqzm;

    .line 118
    .line 119
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 120
    .line 121
    .line 122
    move-result-object p1

    .line 123
    const/4 p3, 0x5

    .line 124
    invoke-virtual {p1, p3}, Lnqa;->b(I)Lycf;

    .line 125
    .line 126
    .line 127
    move-result-object p1

    .line 128
    iput-object p1, p0, Lkrx;->d:Ljava/util/concurrent/Executor;

    .line 129
    .line 130
    iput-object p5, p0, Lkrx;->H:Lkto;

    .line 131
    .line 132
    new-instance p1, Ltlm;

    .line 133
    .line 134
    invoke-static {p2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 135
    .line 136
    .line 137
    new-instance p3, Lkrv;

    .line 138
    .line 139
    invoke-direct {p3, p2}, Lkrv;-><init>(Lsmi;)V

    .line 140
    .line 141
    .line 142
    invoke-direct {p1, p3}, Ltlm;-><init>(Ltlk;)V

    .line 143
    .line 144
    .line 145
    iput-object p1, p0, Lkrx;->r:Ltlm;

    .line 146
    .line 147
    return-void
.end method

.method public static c(Lqzm;)Ljava/util/List;
    .locals 5

    .line 1
    const v0, 0x7f140a5a

    .line 2
    .line 3
    .line 4
    const-string v1, ""

    .line 5
    .line 6
    invoke-virtual {p0, v0, v1}, Lcgm;->o(ILjava/lang/String;)Ljava/lang/String;

    .line 7
    .line 8
    .line 9
    move-result-object p0

    .line 10
    invoke-static {p0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 11
    .line 12
    .line 13
    move-result v0

    .line 14
    if-eqz v0, :cond_0

    .line 15
    .line 16
    new-instance p0, Ljava/util/ArrayList;

    .line 17
    .line 18
    invoke-direct {p0}, Ljava/util/ArrayList;-><init>()V

    .line 19
    .line 20
    .line 21
    goto :goto_2

    .line 22
    :cond_0
    new-instance v0, Ljava/util/ArrayList;

    .line 23
    .line 24
    const/4 v1, 0x5

    .line 25
    invoke-direct {v0, v1}, Ljava/util/ArrayList;-><init>(I)V

    .line 26
    .line 27
    .line 28
    new-instance v1, Lwqb;

    .line 29
    .line 30
    const/16 v2, 0x2c

    .line 31
    .line 32
    invoke-direct {v1, v2}, Lwqb;-><init>(C)V

    .line 33
    .line 34
    .line 35
    new-instance v2, Lwsg;

    .line 36
    .line 37
    new-instance v3, Lwsa;

    .line 38
    .line 39
    const/4 v4, 0x1

    .line 40
    invoke-direct {v3, v1, v4}, Lwsa;-><init>(Ljava/lang/Object;I)V

    .line 41
    .line 42
    .line 43
    invoke-direct {v2, v3}, Lwsg;-><init>(Lwsf;)V

    .line 44
    .line 45
    .line 46
    invoke-virtual {v2, p0}, Lwsg;->l(Ljava/lang/CharSequence;)Ljava/util/List;

    .line 47
    .line 48
    .line 49
    move-result-object p0

    .line 50
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 51
    .line 52
    .line 53
    move-result-object p0

    .line 54
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 55
    .line 56
    .line 57
    move-result v1

    .line 58
    if-eqz v1, :cond_2

    .line 59
    .line 60
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 61
    .line 62
    .line 63
    move-result-object v1

    .line 64
    check-cast v1, Ljava/lang/String;

    .line 65
    .line 66
    const-string v2, "S3"

    .line 67
    .line 68
    invoke-virtual {v1, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 69
    .line 70
    .line 71
    move-result v2

    .line 72
    if-eqz v2, :cond_1

    .line 73
    .line 74
    sget-object v1, Lktg;->d:Lktg;

    .line 75
    .line 76
    invoke-interface {v0, v1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 77
    .line 78
    .line 79
    goto :goto_1

    .line 80
    :cond_1
    const-class v2, Lktg;

    .line 81
    .line 82
    invoke-static {v2, v1}, Ljava/lang/Enum;->valueOf(Ljava/lang/Class;Ljava/lang/String;)Ljava/lang/Enum;

    .line 83
    .line 84
    .line 85
    move-result-object v1

    .line 86
    check-cast v1, Lktg;

    .line 87
    .line 88
    invoke-interface {v0, v1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 89
    .line 90
    .line 91
    :goto_1
    goto :goto_0

    .line 92
    :cond_2
    move-object p0, v0

    .line 93
    :goto_2
    return-object p0
.end method

.method public static d(Lqzm;)Ljava/util/List;
    .locals 10

    .line 1
    const-string v0, ""

    .line 2
    .line 3
    const v1, 0x7f140ab0

    .line 4
    .line 5
    .line 6
    invoke-virtual {p0, v1, v0}, Lcgm;->o(ILjava/lang/String;)Ljava/lang/String;

    .line 7
    .line 8
    .line 9
    move-result-object p0

    .line 10
    invoke-static {p0}, Lwcs;->bG(Ljava/lang/String;)Z

    .line 11
    .line 12
    .line 13
    move-result v0

    .line 14
    if-eqz v0, :cond_0

    .line 15
    .line 16
    new-instance p0, Ljava/util/ArrayList;

    .line 17
    .line 18
    invoke-direct {p0}, Ljava/util/ArrayList;-><init>()V

    .line 19
    .line 20
    .line 21
    goto :goto_2

    .line 22
    :cond_0
    new-instance v0, Ljava/util/ArrayList;

    .line 23
    .line 24
    const/4 v2, 0x5

    .line 25
    invoke-direct {v0, v2}, Ljava/util/ArrayList;-><init>(I)V

    .line 26
    .line 27
    .line 28
    new-instance v2, Lwqb;

    .line 29
    .line 30
    const/16 v3, 0x2c

    .line 31
    .line 32
    invoke-direct {v2, v3}, Lwqb;-><init>(C)V

    .line 33
    .line 34
    .line 35
    new-instance v3, Lwsg;

    .line 36
    .line 37
    new-instance v4, Lwsa;

    .line 38
    .line 39
    const/4 v5, 0x1

    .line 40
    invoke-direct {v4, v2, v5}, Lwsa;-><init>(Ljava/lang/Object;I)V

    .line 41
    .line 42
    .line 43
    invoke-direct {v3, v4}, Lwsg;-><init>(Lwsf;)V

    .line 44
    .line 45
    .line 46
    invoke-virtual {v3, p0}, Lwsg;->l(Ljava/lang/CharSequence;)Ljava/util/List;

    .line 47
    .line 48
    .line 49
    move-result-object v2

    .line 50
    invoke-interface {v2}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 51
    .line 52
    .line 53
    move-result-object v2

    .line 54
    :goto_0
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 55
    .line 56
    .line 57
    move-result v3

    .line 58
    if-eqz v3, :cond_2

    .line 59
    .line 60
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 61
    .line 62
    .line 63
    move-result-object v3

    .line 64
    check-cast v3, Ljava/lang/String;

    .line 65
    .line 66
    const-wide/16 v4, 0x0

    .line 67
    .line 68
    :try_start_0
    invoke-static {v3}, Ljava/lang/Long;->parseLong(Ljava/lang/String;)J

    .line 69
    .line 70
    .line 71
    move-result-wide v6
    :try_end_0
    .catch Ljava/lang/NumberFormatException; {:try_start_0 .. :try_end_0} :catch_0

    .line 72
    goto :goto_1

    .line 73
    :catch_0
    move-exception v3

    .line 74
    sget-object v6, Lkrx;->a:Lxhg;

    .line 75
    .line 76
    invoke-virtual {v6}, Lxgw;->d()Lxhu;

    .line 77
    .line 78
    .line 79
    move-result-object v6

    .line 80
    check-cast v6, Lxhd;

    .line 81
    .line 82
    invoke-interface {v6, v3}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 83
    .line 84
    .line 85
    move-result-object v3

    .line 86
    check-cast v3, Lxhd;

    .line 87
    .line 88
    const/16 v6, 0x1c9

    .line 89
    .line 90
    const-string v7, "VoiceInputManager.java"

    .line 91
    .line 92
    const-string v8, "com/google/android/apps/inputmethod/libs/voiceime/VoiceInputManager"

    .line 93
    .line 94
    const-string v9, "getVoiceUseTimes"

    .line 95
    .line 96
    invoke-interface {v3, v8, v9, v6, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 97
    .line 98
    .line 99
    move-result-object v3

    .line 100
    check-cast v3, Lxhd;

    .line 101
    .line 102
    const-string v6, "getVoiceUseTimes() : Invalid timestamp in pref %s : \'%s\'"

    .line 103
    .line 104
    invoke-interface {v3, v6, v1, p0}, Lxhd;->B(Ljava/lang/String;ILjava/lang/Object;)V

    .line 105
    .line 106
    .line 107
    move-wide v6, v4

    .line 108
    :goto_1
    cmp-long v3, v6, v4

    .line 109
    .line 110
    if-eqz v3, :cond_1

    .line 111
    .line 112
    invoke-static {v6, v7}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 113
    .line 114
    .line 115
    move-result-object v3

    .line 116
    invoke-interface {v0, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 117
    .line 118
    .line 119
    :cond_1
    goto :goto_0

    .line 120
    :cond_2
    move-object p0, v0

    .line 121
    :goto_2
    return-object p0
.end method

.method private final v(Lsna;)V
    .locals 3

    .line 1
    invoke-virtual {p0}, Lkrx;->t()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_1

    .line 6
    .line 7
    iget-object v0, p0, Lkrx;->l:Lsmh;

    .line 8
    .line 9
    invoke-interface {v0}, Lsmh;->r()V

    .line 10
    .line 11
    .line 12
    iget-object v0, p0, Lkrx;->j:Lksl;

    .line 13
    .line 14
    const/4 v1, 0x0

    .line 15
    invoke-virtual {v0, v1}, Lksl;->a(Z)V

    .line 16
    .line 17
    .line 18
    iget-object p0, p0, Lkrx;->h:Lkqt;

    .line 19
    .line 20
    iget-object v0, p0, Lkqt;->g:Lkth;

    .line 21
    .line 22
    if-eqz v0, :cond_0

    .line 23
    .line 24
    iget-object v0, p0, Lkqt;->g:Lkth;

    .line 25
    .line 26
    invoke-interface {v0}, Lkth;->a()Lktg;

    .line 27
    .line 28
    .line 29
    move-result-object v0

    .line 30
    sget-object v1, Lktg;->a:Lktg;

    .line 31
    .line 32
    if-ne v0, v1, :cond_0

    .line 33
    .line 34
    iget-object p0, p0, Lkqt;->g:Lkth;

    .line 35
    .line 36
    invoke-interface {p0, p1}, Lkth;->i(Lsna;)V

    .line 37
    .line 38
    .line 39
    goto :goto_0

    .line 40
    :cond_0
    iget-object v0, p0, Lkqt;->b:Ljava/util/concurrent/ExecutorService;

    .line 41
    .line 42
    new-instance v1, Ljxh;

    .line 43
    .line 44
    const/16 v2, 0x11

    .line 45
    .line 46
    invoke-direct {v1, p0, p1, v2}, Ljxh;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 47
    .line 48
    .line 49
    invoke-interface {v0, v1}, Ljava/util/concurrent/ExecutorService;->execute(Ljava/lang/Runnable;)V

    .line 50
    .line 51
    .line 52
    :cond_1
    :goto_0
    return-void
.end method

.method private final w()V
    .locals 3

    .line 1
    iget-object v0, p0, Lkrx;->j:Lksl;

    .line 2
    .line 3
    invoke-virtual {v0}, Lksl;->f()Z

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    if-eqz v1, :cond_1

    .line 8
    .line 9
    iget-object v1, p0, Lkrx;->l:Lsmh;

    .line 10
    .line 11
    invoke-interface {v1}, Lsmh;->r()V

    .line 12
    .line 13
    .line 14
    const/4 v1, 0x0

    .line 15
    invoke-virtual {v0, v1}, Lksl;->b(Z)V

    .line 16
    .line 17
    .line 18
    invoke-virtual {v0, v1}, Lksl;->d(Z)V

    .line 19
    .line 20
    .line 21
    iget-object p0, p0, Lkrx;->h:Lkqt;

    .line 22
    .line 23
    iget-object v0, p0, Lkqt;->g:Lkth;

    .line 24
    .line 25
    if-eqz v0, :cond_0

    .line 26
    .line 27
    iget-object v0, p0, Lkqt;->g:Lkth;

    .line 28
    .line 29
    invoke-interface {v0}, Lkth;->a()Lktg;

    .line 30
    .line 31
    .line 32
    move-result-object v0

    .line 33
    sget-object v1, Lktg;->a:Lktg;

    .line 34
    .line 35
    if-ne v0, v1, :cond_0

    .line 36
    .line 37
    iget-object v0, p0, Lkqt;->g:Lkth;

    .line 38
    .line 39
    invoke-interface {v0}, Lkth;->j()V

    .line 40
    .line 41
    .line 42
    iget-object p0, p0, Lkqt;->g:Lkth;

    .line 43
    .line 44
    invoke-interface {p0}, Lkth;->g()V

    .line 45
    .line 46
    .line 47
    goto :goto_0

    .line 48
    :cond_0
    iget-object v0, p0, Lkqt;->b:Ljava/util/concurrent/ExecutorService;

    .line 49
    .line 50
    new-instance v1, Lkpi;

    .line 51
    .line 52
    const/4 v2, 0x5

    .line 53
    invoke-direct {v1, p0, v2}, Lkpi;-><init>(Ljava/lang/Object;I)V

    .line 54
    .line 55
    .line 56
    invoke-interface {v0, v1}, Ljava/util/concurrent/ExecutorService;->execute(Ljava/lang/Runnable;)V

    .line 57
    .line 58
    .line 59
    :cond_1
    :goto_0
    return-void
.end method


# virtual methods
.method public final a()Lkrw;
    .locals 1

    .line 1
    new-instance v0, Lkrw;

    .line 2
    .line 3
    invoke-direct {v0, p0}, Lkrw;-><init>(Lkrx;)V

    .line 4
    .line 5
    .line 6
    iput-object v0, p0, Lkrx;->i:Lkrw;

    .line 7
    .line 8
    return-object v0
.end method

.method public final b(Lrjh;)Lj$/time/Duration;
    .locals 2

    .line 1
    iget-object v0, p0, Lkrx;->s:Lmrd;

    .line 2
    .line 3
    invoke-interface {v0}, Lmrd;->t()Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    sget-object p0, Lkrx;->G:Lj$/time/Duration;

    .line 10
    .line 11
    goto :goto_0

    .line 12
    :cond_0
    sget-object v0, Lsms;->o:Lomh;

    .line 13
    .line 14
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 15
    .line 16
    .line 17
    move-result-object v0

    .line 18
    check-cast v0, Ljava/lang/Long;

    .line 19
    .line 20
    invoke-virtual {v0}, Ljava/lang/Long;->longValue()J

    .line 21
    .line 22
    .line 23
    move-result-wide v0

    .line 24
    iget-object p0, p0, Lkrx;->f:Landroid/content/Context;

    .line 25
    .line 26
    invoke-static {p0}, Lskm;->s(Landroid/content/Context;)Z

    .line 27
    .line 28
    .line 29
    move-result p0

    .line 30
    if-eqz p0, :cond_2

    .line 31
    .line 32
    if-nez p1, :cond_1

    .line 33
    .line 34
    invoke-static {}, Lrji;->a()Lrjh;

    .line 35
    .line 36
    .line 37
    move-result-object p1

    .line 38
    :cond_1
    sget-object p0, Lrjh;->f:Lrjh;

    .line 39
    .line 40
    if-ne p1, p0, :cond_2

    .line 41
    .line 42
    sget-object p0, Lsms;->p:Lomh;

    .line 43
    .line 44
    invoke-interface {p0}, Lomh;->g()Ljava/lang/Object;

    .line 45
    .line 46
    .line 47
    move-result-object p0

    .line 48
    check-cast p0, Ljava/lang/Long;

    .line 49
    .line 50
    invoke-virtual {p0}, Ljava/lang/Long;->longValue()J

    .line 51
    .line 52
    .line 53
    move-result-wide v0

    .line 54
    :cond_2
    invoke-static {v0, v1}, Lj$/time/Duration;->ofMillis(J)Lj$/time/Duration;

    .line 55
    .line 56
    .line 57
    move-result-object p0

    .line 58
    :goto_0
    return-object p0
.end method

.method public final e()V
    .locals 2

    .line 1
    iget-object v0, p0, Lkrx;->n:Lycd;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    const/4 v1, 0x0

    .line 6
    invoke-interface {v0, v1}, Lycd;->cancel(Z)Z

    .line 7
    .line 8
    .line 9
    const/4 v0, 0x0

    .line 10
    iput-object v0, p0, Lkrx;->n:Lycd;

    .line 11
    .line 12
    :cond_0
    return-void
.end method

.method public final f()V
    .locals 6

    .line 1
    sget-object v0, Lkrx;->a:Lxhg;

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
    const-string v2, "com/google/android/apps/inputmethod/libs/voiceime/VoiceInputManager"

    .line 10
    .line 11
    const-string v3, "onTalkbackAudioPlaybackStarted"

    .line 12
    .line 13
    const-string v4, "VoiceInputManager.java"

    .line 14
    .line 15
    const/16 v5, 0x101

    .line 16
    .line 17
    invoke-interface {v1, v2, v3, v5, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 18
    .line 19
    .line 20
    move-result-object v1

    .line 21
    check-cast v1, Lxhd;

    .line 22
    .line 23
    const-string v2, "receive a11y talkback event, pause voice input"

    .line 24
    .line 25
    invoke-interface {v1, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 26
    .line 27
    .line 28
    iget-boolean v1, p0, Lkrx;->E:Z

    .line 29
    .line 30
    if-eqz v1, :cond_0

    .line 31
    .line 32
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 33
    .line 34
    .line 35
    move-result-object p0

    .line 36
    check-cast p0, Lxhd;

    .line 37
    .line 38
    const-string v0, "com/google/android/apps/inputmethod/libs/voiceime/VoiceInputManager"

    .line 39
    .line 40
    const-string v1, "onTalkbackAudioPlaybackStarted"

    .line 41
    .line 42
    const/16 v2, 0x105

    .line 43
    .line 44
    invoke-interface {p0, v0, v1, v2, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 45
    .line 46
    .line 47
    move-result-object p0

    .line 48
    check-cast p0, Lxhd;

    .line 49
    .line 50
    const-string v0, "Jetson session: not pausing voice input on TalkBack audio playback"

    .line 51
    .line 52
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 53
    .line 54
    .line 55
    goto :goto_0

    .line 56
    :cond_0
    sget-object v1, Lsna;->x:Lsna;

    .line 57
    .line 58
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 59
    .line 60
    .line 61
    move-result-object v0

    .line 62
    check-cast v0, Lxhd;

    .line 63
    .line 64
    const-string v2, "com/google/android/apps/inputmethod/libs/voiceime/VoiceInputManager"

    .line 65
    .line 66
    const-string v3, "pauseVoiceInput"

    .line 67
    .line 68
    const/16 v4, 0x27c

    .line 69
    .line 70
    const-string v5, "VoiceInputManager.java"

    .line 71
    .line 72
    invoke-interface {v0, v2, v3, v4, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 73
    .line 74
    .line 75
    move-result-object v0

    .line 76
    check-cast v0, Lxhd;

    .line 77
    .line 78
    iget-object v2, p0, Lkrx;->j:Lksl;

    .line 79
    .line 80
    const-string v3, "pauseVoiceInput() : %s"

    .line 81
    .line 82
    invoke-interface {v0, v3, v2}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 83
    .line 84
    .line 85
    iget-object v0, p0, Lkrx;->k:Ljava/lang/Object;

    .line 86
    .line 87
    monitor-enter v0

    .line 88
    :try_start_0
    invoke-virtual {p0}, Lkrx;->u()Z

    .line 89
    .line 90
    .line 91
    move-result v2

    .line 92
    if-eqz v2, :cond_1

    .line 93
    .line 94
    iget-object v2, p0, Lkrx;->l:Lsmh;

    .line 95
    .line 96
    invoke-interface {v2}, Lsmh;->r()V

    .line 97
    .line 98
    .line 99
    iget-object v2, p0, Lkrx;->g:Lksf;

    .line 100
    .line 101
    iget-object v3, v2, Lksf;->b:Ljava/util/concurrent/Executor;

    .line 102
    .line 103
    new-instance v4, Lksa;

    .line 104
    .line 105
    const/4 v5, 0x1

    .line 106
    invoke-direct {v4, v2, v5}, Lksa;-><init>(Ljava/lang/Object;I)V

    .line 107
    .line 108
    .line 109
    invoke-interface {v3, v4}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 110
    .line 111
    .line 112
    invoke-direct {p0, v1}, Lkrx;->v(Lsna;)V

    .line 113
    .line 114
    .line 115
    invoke-direct {p0}, Lkrx;->w()V

    .line 116
    .line 117
    .line 118
    iget-object v1, p0, Lkrx;->q:Ljava/util/function/Consumer;

    .line 119
    .line 120
    sget-object v2, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 121
    .line 122
    invoke-static {v1, v2}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Consumer;Ljava/lang/Object;)V

    .line 123
    .line 124
    .line 125
    iput-boolean v5, p0, Lkrx;->I:Z

    .line 126
    .line 127
    iget-object v1, p0, Lkrx;->m:Lkto;

    .line 128
    .line 129
    invoke-virtual {v1}, Lkto;->c()V

    .line 130
    .line 131
    .line 132
    invoke-virtual {p0}, Lkrx;->e()V

    .line 133
    .line 134
    .line 135
    :cond_1
    monitor-exit v0

    .line 136
    :goto_0
    return-void

    .line 137
    :goto_1
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 138
    throw p0

    .line 139
    :catchall_0
    move-exception p0

    .line 140
    goto :goto_1
.end method

.method public final g()V
    .locals 6

    .line 1
    sget-object v0, Lkrx;->a:Lxhg;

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
    const-string v2, "com/google/android/apps/inputmethod/libs/voiceime/VoiceInputManager"

    .line 10
    .line 11
    const-string v3, "onTalkbackAudioPlaybackStopped"

    .line 12
    .line 13
    const/16 v4, 0x10d

    .line 14
    .line 15
    const-string v5, "VoiceInputManager.java"

    .line 16
    .line 17
    invoke-interface {v1, v2, v3, v4, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 18
    .line 19
    .line 20
    move-result-object v1

    .line 21
    check-cast v1, Lxhd;

    .line 22
    .line 23
    const-string v2, "a11y talkback event over, resume voice input"

    .line 24
    .line 25
    invoke-interface {v1, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 26
    .line 27
    .line 28
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 29
    .line 30
    .line 31
    move-result-object v0

    .line 32
    check-cast v0, Lxhd;

    .line 33
    .line 34
    const-string v1, "com/google/android/apps/inputmethod/libs/voiceime/VoiceInputManager"

    .line 35
    .line 36
    const-string v2, "resumeVoiceInput"

    .line 37
    .line 38
    const/16 v3, 0x270

    .line 39
    .line 40
    const-string v4, "VoiceInputManager.java"

    .line 41
    .line 42
    invoke-interface {v0, v1, v2, v3, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 43
    .line 44
    .line 45
    move-result-object v0

    .line 46
    check-cast v0, Lxhd;

    .line 47
    .line 48
    const-string v1, "resumeVoiceInput() : %s : %s"

    .line 49
    .line 50
    iget-object v2, p0, Lkrx;->w:Lktt;

    .line 51
    .line 52
    iget-object v3, p0, Lkrx;->j:Lksl;

    .line 53
    .line 54
    invoke-interface {v0, v1, v2, v3}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 55
    .line 56
    .line 57
    iget-object v0, p0, Lkrx;->k:Ljava/lang/Object;

    .line 58
    .line 59
    monitor-enter v0

    .line 60
    :try_start_0
    invoke-virtual {p0}, Lkrx;->u()Z

    .line 61
    .line 62
    .line 63
    move-result v1

    .line 64
    if-eqz v1, :cond_0

    .line 65
    .line 66
    iget-boolean v1, p0, Lkrx;->I:Z

    .line 67
    .line 68
    if-eqz v1, :cond_0

    .line 69
    .line 70
    iget-object v1, p0, Lkrx;->g:Lksf;

    .line 71
    .line 72
    iget-object v2, v1, Lksf;->b:Ljava/util/concurrent/Executor;

    .line 73
    .line 74
    new-instance v3, Lksa;

    .line 75
    .line 76
    const/4 v4, 0x0

    .line 77
    invoke-direct {v3, v1, v4}, Lksa;-><init>(Ljava/lang/Object;I)V

    .line 78
    .line 79
    .line 80
    invoke-interface {v2, v3}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 81
    .line 82
    .line 83
    iget-object v1, p0, Lkrx;->w:Lktt;

    .line 84
    .line 85
    invoke-virtual {p0, v1, v4}, Lkrx;->p(Lktt;Z)V

    .line 86
    .line 87
    .line 88
    iget-object v1, p0, Lkrx;->q:Ljava/util/function/Consumer;

    .line 89
    .line 90
    sget-object v2, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 91
    .line 92
    invoke-static {v1, v2}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Consumer;Ljava/lang/Object;)V

    .line 93
    .line 94
    .line 95
    iput-boolean v4, p0, Lkrx;->I:Z

    .line 96
    .line 97
    :cond_0
    monitor-exit v0

    .line 98
    return-void

    .line 99
    :goto_0
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 100
    throw p0

    .line 101
    :catchall_0
    move-exception p0

    .line 102
    goto :goto_0
.end method

.method final h()V
    .locals 1

    .line 1
    iget-object v0, p0, Lkrx;->v:Lkrd;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {v0}, Lkrd;->b()V

    .line 6
    .line 7
    .line 8
    const/4 v0, 0x0

    .line 9
    iput-object v0, p0, Lkrx;->v:Lkrd;

    .line 10
    .line 11
    :cond_0
    return-void
.end method

.method final i()V
    .locals 3

    .line 1
    iget-object v0, p0, Lkrx;->j:Lksl;

    .line 2
    .line 3
    invoke-virtual {v0}, Lksl;->g()Z

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    const/4 v1, 0x0

    .line 10
    invoke-virtual {v0, v1}, Lksl;->c(Z)V

    .line 11
    .line 12
    .line 13
    iget-object v0, p0, Lkrx;->g:Lksf;

    .line 14
    .line 15
    new-instance v1, Lgjt;

    .line 16
    .line 17
    const/16 v2, 0xd

    .line 18
    .line 19
    invoke-direct {v1, v0, v2}, Lgjt;-><init>(Ljava/lang/Object;I)V

    .line 20
    .line 21
    .line 22
    iget-object v0, v0, Lksf;->b:Ljava/util/concurrent/Executor;

    .line 23
    .line 24
    invoke-interface {v0, v1}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 25
    .line 26
    .line 27
    invoke-virtual {p0}, Lkrx;->k()V

    .line 28
    .line 29
    .line 30
    iget-object v0, p0, Lkrx;->c:Lycf;

    .line 31
    .line 32
    new-instance v1, Lkpi;

    .line 33
    .line 34
    const/16 v2, 0x11

    .line 35
    .line 36
    invoke-direct {v1, p0, v2}, Lkpi;-><init>(Ljava/lang/Object;I)V

    .line 37
    .line 38
    .line 39
    invoke-interface {v0, v1}, Lycf;->execute(Ljava/lang/Runnable;)V

    .line 40
    .line 41
    .line 42
    :cond_0
    return-void
.end method

.method public final j(Lsna;)V
    .locals 5

    .line 1
    sget-object v0, Lkrx;->a:Lxhg;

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
    const/16 v1, 0x2fe

    .line 10
    .line 11
    const-string v2, "VoiceInputManager.java"

    .line 12
    .line 13
    const-string v3, "com/google/android/apps/inputmethod/libs/voiceime/VoiceInputManager"

    .line 14
    .line 15
    const-string v4, "logVoiceInputStop"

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
    const-string v1, "logVoiceInputStop() : %s"

    .line 24
    .line 25
    invoke-interface {v0, v1, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 26
    .line 27
    .line 28
    sget-object v0, Lsmt;->c:Lsmt;

    .line 29
    .line 30
    invoke-static {}, Lmtq;->a()Lmsa;

    .line 31
    .line 32
    .line 33
    move-result-object v1

    .line 34
    const/4 v2, 0x2

    .line 35
    new-array v2, v2, [Ljava/lang/Object;

    .line 36
    .line 37
    const/4 v3, 0x0

    .line 38
    aput-object v1, v2, v3

    .line 39
    .line 40
    const/4 v1, 0x1

    .line 41
    aput-object p1, v2, v1

    .line 42
    .line 43
    iget-object p0, p0, Lkrx;->e:Lqhw;

    .line 44
    .line 45
    invoke-interface {p0, v0, v2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 46
    .line 47
    .line 48
    return-void
.end method

.method public final k()V
    .locals 4

    .line 1
    iget-object v0, p0, Lkrx;->J:Ltlw;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {v0}, Ltlw;->b()V

    .line 6
    .line 7
    .line 8
    const/4 v0, 0x0

    .line 9
    iput-object v0, p0, Lkrx;->J:Ltlw;

    .line 10
    .line 11
    sget-object p0, Lkrx;->a:Lxhg;

    .line 12
    .line 13
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    check-cast p0, Lxhd;

    .line 18
    .line 19
    const/16 v0, 0x3b7

    .line 20
    .line 21
    const-string v1, "VoiceInputManager.java"

    .line 22
    .line 23
    const-string v2, "com/google/android/apps/inputmethod/libs/voiceime/VoiceInputManager"

    .line 24
    .line 25
    const-string v3, "maybeUnregisterTalkbackListener"

    .line 26
    .line 27
    invoke-interface {p0, v2, v3, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 28
    .line 29
    .line 30
    move-result-object p0

    .line 31
    check-cast p0, Lxhd;

    .line 32
    .line 33
    const-string v0, "unregistering TalkbackStateListener"

    .line 34
    .line 35
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 36
    .line 37
    .line 38
    :cond_0
    return-void
.end method

.method public final l()[B
    .locals 0

    .line 1
    iget-object p0, p0, Lkrx;->h:Lkqt;

    .line 2
    .line 3
    invoke-virtual {p0}, Lkqt;->g()[B

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final m(Lsme;)[B
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public final n(Lsna;)V
    .locals 2

    .line 1
    sget-object v0, Lsna;->b:Lsna;

    .line 2
    .line 3
    if-ne p1, v0, :cond_0

    .line 4
    .line 5
    sget-object p1, Ltll;->c:Ltll;

    .line 6
    .line 7
    goto :goto_0

    .line 8
    :cond_0
    sget-object p1, Ltll;->b:Ltll;

    .line 9
    .line 10
    :goto_0
    iget-object v0, p0, Lkrx;->r:Ltlm;

    .line 11
    .line 12
    iget-object v1, p0, Lkrx;->f:Landroid/content/Context;

    .line 13
    .line 14
    iget-object p0, p0, Lkrx;->D:Landroid/view/inputmethod/EditorInfo;

    .line 15
    .line 16
    invoke-virtual {v0, v1, p0, p1}, Ltlm;->b(Landroid/content/Context;Landroid/view/inputmethod/EditorInfo;Ltll;)V

    .line 17
    .line 18
    .line 19
    return-void
.end method

.method public final o(Lktt;)V
    .locals 6

    .line 1
    iget-object v0, p0, Lkrx;->J:Ltlw;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    iget-object v0, p0, Lkrx;->s:Lmrd;

    .line 6
    .line 7
    sget-object v1, Lkrx;->a:Lxhg;

    .line 8
    .line 9
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 10
    .line 11
    .line 12
    move-result-object v1

    .line 13
    check-cast v1, Lxhd;

    .line 14
    .line 15
    const/16 v2, 0x3ea

    .line 16
    .line 17
    const-string v3, "VoiceInputManager.java"

    .line 18
    .line 19
    const-string v4, "com/google/android/apps/inputmethod/libs/voiceime/VoiceInputManager"

    .line 20
    .line 21
    const-string v5, "registerTalkbackListener"

    .line 22
    .line 23
    invoke-interface {v1, v4, v5, v2, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 24
    .line 25
    .line 26
    move-result-object v1

    .line 27
    check-cast v1, Lxhd;

    .line 28
    .line 29
    const-string v2, "registering TalkbackStateListener"

    .line 30
    .line 31
    invoke-interface {v1, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 32
    .line 33
    .line 34
    iget-object v1, p0, Lkrx;->f:Landroid/content/Context;

    .line 35
    .line 36
    new-instance v2, Ltlw;

    .line 37
    .line 38
    sget-object v3, Lnqi;->b:Lnqi;

    .line 39
    .line 40
    invoke-direct {v2, v1, v0, p0, v3}, Ltlw;-><init>(Landroid/content/Context;Lmrd;Ltlv;Ljava/util/concurrent/Executor;)V

    .line 41
    .line 42
    .line 43
    iput-object v2, p0, Lkrx;->J:Ltlw;

    .line 44
    .line 45
    invoke-virtual {v2}, Ltlw;->a()V

    .line 46
    .line 47
    .line 48
    :cond_0
    iget-object v3, p0, Lkrx;->j:Lksl;

    .line 49
    .line 50
    const/4 v0, 0x1

    .line 51
    invoke-virtual {v3, v0}, Lksl;->a(Z)V

    .line 52
    .line 53
    .line 54
    invoke-virtual {v3, v0}, Lksl;->b(Z)V

    .line 55
    .line 56
    .line 57
    iget-object v1, p0, Lkrx;->h:Lkqt;

    .line 58
    .line 59
    invoke-virtual {p0}, Lkrx;->a()Lkrw;

    .line 60
    .line 61
    .line 62
    move-result-object p0

    .line 63
    iput-object p1, v1, Lkqt;->h:Lktt;

    .line 64
    .line 65
    new-instance v4, Lkqs;

    .line 66
    .line 67
    invoke-direct {v4, v1, p1, v3, p0}, Lkqs;-><init>(Lkqt;Lktt;Lksl;Lktf;)V

    .line 68
    .line 69
    .line 70
    new-instance v0, Lhpa;

    .line 71
    .line 72
    const/16 v5, 0x8

    .line 73
    .line 74
    move-object v2, p1

    .line 75
    invoke-direct/range {v0 .. v5}, Lhpa;-><init>(Lkqt;Lktt;Lksl;Lktf;I)V

    .line 76
    .line 77
    .line 78
    iget-object p0, v1, Lkqt;->b:Ljava/util/concurrent/ExecutorService;

    .line 79
    .line 80
    invoke-interface {p0, v0}, Ljava/util/concurrent/ExecutorService;->execute(Ljava/lang/Runnable;)V

    .line 81
    .line 82
    .line 83
    return-void
.end method

.method public final p(Lktt;Z)V
    .locals 7

    .line 1
    sget-object v0, Lkrx;->a:Lxhg;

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
    const/16 v2, 0x3c7

    .line 10
    .line 11
    const-string v3, "com/google/android/apps/inputmethod/libs/voiceime/VoiceInputManager"

    .line 12
    .line 13
    const-string v4, "startRecognizer"

    .line 14
    .line 15
    const-string v5, "VoiceInputManager.java"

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
    iget-object v2, p0, Lkrx;->j:Lksl;

    .line 24
    .line 25
    const-string v6, "startRecognizer() : %s"

    .line 26
    .line 27
    invoke-interface {v1, v6, v2}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 28
    .line 29
    .line 30
    invoke-virtual {v2}, Lksl;->f()Z

    .line 31
    .line 32
    .line 33
    move-result v1

    .line 34
    if-nez v1, :cond_1

    .line 35
    .line 36
    invoke-virtual {p0}, Lkrx;->t()Z

    .line 37
    .line 38
    .line 39
    move-result v1

    .line 40
    if-nez v1, :cond_1

    .line 41
    .line 42
    if-eqz p2, :cond_0

    .line 43
    .line 44
    iget-boolean p2, p1, Lktt;->i:Z

    .line 45
    .line 46
    if-eqz p2, :cond_0

    .line 47
    .line 48
    iget-object p2, p0, Lkrx;->s:Lmrd;

    .line 49
    .line 50
    invoke-interface {p2}, Lmrd;->t()Z

    .line 51
    .line 52
    .line 53
    move-result v0

    .line 54
    if-eqz v0, :cond_0

    .line 55
    .line 56
    const v0, 0x7f1416cf

    .line 57
    .line 58
    .line 59
    invoke-interface {p2, v0}, Lmrd;->f(I)V

    .line 60
    .line 61
    .line 62
    iget-object p2, p0, Lkrx;->c:Lycf;

    .line 63
    .line 64
    new-instance v0, Lbwq;

    .line 65
    .line 66
    const/16 v1, 0x12

    .line 67
    .line 68
    invoke-direct {v0, p0, p1, v1}, Lbwq;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 69
    .line 70
    .line 71
    sget-object p1, Lsms;->u:Lomh;

    .line 72
    .line 73
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 74
    .line 75
    .line 76
    move-result-object p1

    .line 77
    check-cast p1, Ljava/lang/Long;

    .line 78
    .line 79
    invoke-virtual {p1}, Ljava/lang/Long;->longValue()J

    .line 80
    .line 81
    .line 82
    move-result-wide v1

    .line 83
    sget-object p1, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 84
    .line 85
    invoke-interface {p2, v0, v1, v2, p1}, Lycf;->a(Ljava/lang/Runnable;JLjava/util/concurrent/TimeUnit;)Lycd;

    .line 86
    .line 87
    .line 88
    move-result-object p1

    .line 89
    iput-object p1, p0, Lkrx;->C:Lycd;

    .line 90
    .line 91
    goto :goto_0

    .line 92
    :cond_0
    invoke-virtual {p0, p1}, Lkrx;->o(Lktt;)V

    .line 93
    .line 94
    .line 95
    goto :goto_0

    .line 96
    :cond_1
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 97
    .line 98
    .line 99
    move-result-object p0

    .line 100
    check-cast p0, Lxhd;

    .line 101
    .line 102
    const/16 p1, 0x3ca

    .line 103
    .line 104
    invoke-interface {p0, v3, v4, p1, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 105
    .line 106
    .line 107
    move-result-object p0

    .line 108
    check-cast p0, Lxhd;

    .line 109
    .line 110
    const-string p1, "startRecognizer() : Cannot run with %s"

    .line 111
    .line 112
    invoke-interface {p0, p1, v2}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 113
    .line 114
    .line 115
    :goto_0
    return-void
.end method

.method public final q(Lsna;)V
    .locals 6

    .line 1
    sget-object v0, Lkrx;->a:Lxhg;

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
    const-string v2, "com/google/android/apps/inputmethod/libs/voiceime/VoiceInputManager"

    .line 10
    .line 11
    const-string v3, "stopListeningVoice"

    .line 12
    .line 13
    const-string v4, "VoiceInputManager.java"

    .line 14
    .line 15
    const/16 v5, 0x258

    .line 16
    .line 17
    invoke-interface {v1, v2, v3, v5, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 18
    .line 19
    .line 20
    move-result-object v1

    .line 21
    check-cast v1, Lxhd;

    .line 22
    .line 23
    iget-object v2, p0, Lkrx;->j:Lksl;

    .line 24
    .line 25
    const-string v3, "stopListeningVoice(%s) : %s"

    .line 26
    .line 27
    invoke-interface {v1, v3, p1, v2}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 28
    .line 29
    .line 30
    iget-object v1, p0, Lkrx;->k:Ljava/lang/Object;

    .line 31
    .line 32
    monitor-enter v1

    .line 33
    :try_start_0
    invoke-virtual {p0}, Lkrx;->t()Z

    .line 34
    .line 35
    .line 36
    move-result v3

    .line 37
    if-nez v3, :cond_0

    .line 38
    .line 39
    invoke-virtual {v2}, Lksl;->g()Z

    .line 40
    .line 41
    .line 42
    move-result v2

    .line 43
    if-nez v2, :cond_0

    .line 44
    .line 45
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 46
    .line 47
    .line 48
    move-result-object p0

    .line 49
    check-cast p0, Lxhd;

    .line 50
    .line 51
    const-string p1, "com/google/android/apps/inputmethod/libs/voiceime/VoiceInputManager"

    .line 52
    .line 53
    const-string v0, "stopListeningVoice"

    .line 54
    .line 55
    const/16 v2, 0x25d

    .line 56
    .line 57
    invoke-interface {p0, p1, v0, v2, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 58
    .line 59
    .line 60
    move-result-object p0

    .line 61
    check-cast p0, Lxhd;

    .line 62
    .line 63
    const-string p1, "Cannot stop when UI is closed or Mic is not listening"

    .line 64
    .line 65
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 66
    .line 67
    .line 68
    monitor-exit v1

    .line 69
    goto :goto_0

    .line 70
    :cond_0
    iget-object v0, p0, Lkrx;->g:Lksf;

    .line 71
    .line 72
    invoke-virtual {v0, p1}, Lksf;->d(Lsna;)V

    .line 73
    .line 74
    .line 75
    invoke-virtual {p0}, Lkrx;->i()V

    .line 76
    .line 77
    .line 78
    invoke-direct {p0, p1}, Lkrx;->v(Lsna;)V

    .line 79
    .line 80
    .line 81
    iget-object v0, p0, Lkrx;->m:Lkto;

    .line 82
    .line 83
    invoke-virtual {v0}, Lkto;->c()V

    .line 84
    .line 85
    .line 86
    invoke-virtual {p0}, Lkrx;->e()V

    .line 87
    .line 88
    .line 89
    iget-object v0, p0, Lkrx;->c:Lycf;

    .line 90
    .line 91
    new-instance v2, Lkpi;

    .line 92
    .line 93
    const/16 v3, 0x12

    .line 94
    .line 95
    invoke-direct {v2, p0, v3}, Lkpi;-><init>(Ljava/lang/Object;I)V

    .line 96
    .line 97
    .line 98
    invoke-interface {v0, v2}, Lycf;->execute(Ljava/lang/Runnable;)V

    .line 99
    .line 100
    .line 101
    iget-object v0, p0, Lkrx;->l:Lsmh;

    .line 102
    .line 103
    invoke-interface {v0}, Lsmh;->r()V

    .line 104
    .line 105
    .line 106
    iget-object v0, p0, Lkrx;->q:Ljava/util/function/Consumer;

    .line 107
    .line 108
    sget-object v2, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 109
    .line 110
    invoke-static {v0, v2}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Consumer;Ljava/lang/Object;)V

    .line 111
    .line 112
    .line 113
    monitor-exit v1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 114
    invoke-virtual {p0, p1}, Lkrx;->n(Lsna;)V

    .line 115
    .line 116
    .line 117
    :goto_0
    return-void

    .line 118
    :goto_1
    :try_start_1
    monitor-exit v1
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 119
    throw p0

    .line 120
    :catchall_0
    move-exception p0

    .line 121
    goto :goto_1
.end method

.method public final r(Lsna;)V
    .locals 5

    .line 1
    sget-object v0, Lkrx;->a:Lxhg;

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
    const-string v1, "com/google/android/apps/inputmethod/libs/voiceime/VoiceInputManager"

    .line 10
    .line 11
    const-string v2, "stopVoiceInput"

    .line 12
    .line 13
    const/16 v3, 0x2a7

    .line 14
    .line 15
    const-string v4, "VoiceInputManager.java"

    .line 16
    .line 17
    invoke-interface {v0, v1, v2, v3, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    check-cast v0, Lxhd;

    .line 22
    .line 23
    const-string v1, "stopVoiceInput() : %s, with reason: %s"

    .line 24
    .line 25
    iget-object v2, p0, Lkrx;->j:Lksl;

    .line 26
    .line 27
    invoke-interface {v0, v1, v2, p1}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 28
    .line 29
    .line 30
    iget-object v0, p0, Lkrx;->k:Ljava/lang/Object;

    .line 31
    .line 32
    monitor-enter v0

    .line 33
    :try_start_0
    invoke-virtual {p0}, Lkrx;->u()Z

    .line 34
    .line 35
    .line 36
    move-result v1

    .line 37
    if-nez v1, :cond_1

    .line 38
    .line 39
    invoke-virtual {p0}, Lkrx;->h()V

    .line 40
    .line 41
    .line 42
    invoke-virtual {p1}, Lsna;->a()Z

    .line 43
    .line 44
    .line 45
    move-result v1

    .line 46
    if-eqz v1, :cond_0

    .line 47
    .line 48
    iget-object p0, p0, Lkrx;->g:Lksf;

    .line 49
    .line 50
    invoke-virtual {p0, p1}, Lksf;->d(Lsna;)V

    .line 51
    .line 52
    .line 53
    :cond_0
    monitor-exit v0

    .line 54
    goto :goto_0

    .line 55
    :cond_1
    iget-object v1, p0, Lkrx;->g:Lksf;

    .line 56
    .line 57
    invoke-virtual {v1, p1}, Lksf;->d(Lsna;)V

    .line 58
    .line 59
    .line 60
    invoke-virtual {p0}, Lkrx;->i()V

    .line 61
    .line 62
    .line 63
    invoke-virtual {p0, p1}, Lkrx;->s(Lsna;)V

    .line 64
    .line 65
    .line 66
    iget-object v1, p0, Lkrx;->v:Lkrd;

    .line 67
    .line 68
    if-eqz v1, :cond_2

    .line 69
    .line 70
    invoke-virtual {v1}, Lkrd;->h()V

    .line 71
    .line 72
    .line 73
    :cond_2
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 74
    invoke-virtual {p0, p1}, Lkrx;->n(Lsna;)V

    .line 75
    .line 76
    .line 77
    iget-boolean v0, p0, Lkrx;->A:Z

    .line 78
    .line 79
    if-nez v0, :cond_3

    .line 80
    .line 81
    iget-object v0, p0, Lkrx;->l:Lsmh;

    .line 82
    .line 83
    invoke-interface {v0}, Lsmh;->r()V

    .line 84
    .line 85
    .line 86
    iget-object v0, p0, Lkrx;->q:Ljava/util/function/Consumer;

    .line 87
    .line 88
    sget-object v1, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 89
    .line 90
    invoke-static {v0, v1}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Consumer;Ljava/lang/Object;)V

    .line 91
    .line 92
    .line 93
    :cond_3
    invoke-virtual {p0, p1}, Lkrx;->j(Lsna;)V

    .line 94
    .line 95
    .line 96
    :goto_0
    return-void

    .line 97
    :goto_1
    :try_start_1
    monitor-exit v0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 98
    throw p0

    .line 99
    :catchall_0
    move-exception p0

    .line 100
    goto :goto_1
.end method

.method public final s(Lsna;)V
    .locals 2

    .line 1
    invoke-direct {p0, p1}, Lkrx;->v(Lsna;)V

    .line 2
    .line 3
    .line 4
    invoke-direct {p0}, Lkrx;->w()V

    .line 5
    .line 6
    .line 7
    iget-object p1, p0, Lkrx;->m:Lkto;

    .line 8
    .line 9
    invoke-virtual {p1}, Lkto;->c()V

    .line 10
    .line 11
    .line 12
    invoke-virtual {p0}, Lkrx;->e()V

    .line 13
    .line 14
    .line 15
    iget-object p1, p0, Lkrx;->b:Lkrl;

    .line 16
    .line 17
    const/4 v0, 0x0

    .line 18
    invoke-virtual {p1, v0}, Lkrl;->j(Z)V

    .line 19
    .line 20
    .line 21
    new-instance p1, Lkpi;

    .line 22
    .line 23
    const/16 v1, 0x13

    .line 24
    .line 25
    invoke-direct {p1, p0, v1}, Lkpi;-><init>(Ljava/lang/Object;I)V

    .line 26
    .line 27
    .line 28
    iget-object v1, p0, Lkrx;->c:Lycf;

    .line 29
    .line 30
    invoke-interface {v1, p1}, Lycf;->execute(Ljava/lang/Runnable;)V

    .line 31
    .line 32
    .line 33
    iput-boolean v0, p0, Lkrx;->I:Z

    .line 34
    .line 35
    return-void
.end method

.method final t()Z
    .locals 0

    .line 1
    iget-object p0, p0, Lkrx;->j:Lksl;

    .line 2
    .line 3
    invoke-virtual {p0}, Lksl;->e()Z

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method

.method public final u()Z
    .locals 0

    .line 1
    iget-object p0, p0, Lkrx;->j:Lksl;

    .line 2
    .line 3
    invoke-virtual {p0}, Lksl;->h()Z

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method
