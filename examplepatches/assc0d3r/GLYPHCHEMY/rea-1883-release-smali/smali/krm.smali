.class public final Lkrm;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lsmk;


# static fields
.field public static final a:Lxhg;


# instance fields
.field protected final b:Landroid/content/Context;

.field public final c:Lsmh;

.field public final d:Lkrl;

.field public final e:Lkrz;

.field public f:Landroid/view/inputmethod/EditorInfo;

.field private final g:Lsmi;

.field private h:Z


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/voiceime/VoiceInputHandler"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lkrm;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lsmi;Lsmh;Lsmo;Ljava/util/function/Consumer;)V
    .locals 2

    .line 1
    new-instance v0, Lkrl;

    .line 2
    .line 3
    invoke-direct {v0, p1}, Lkrl;-><init>(Landroid/content/Context;)V

    .line 4
    .line 5
    .line 6
    new-instance v1, Lkrz;

    .line 7
    .line 8
    invoke-direct {v1, p1, p2, p4, p5}, Lkrz;-><init>(Landroid/content/Context;Lsmi;Lsmo;Ljava/util/function/Consumer;)V

    .line 9
    .line 10
    .line 11
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 12
    .line 13
    .line 14
    iput-object p1, p0, Lkrm;->b:Landroid/content/Context;

    .line 15
    .line 16
    iput-object p2, p0, Lkrm;->g:Lsmi;

    .line 17
    .line 18
    iput-object v0, p0, Lkrm;->d:Lkrl;

    .line 19
    .line 20
    iput-object p3, p0, Lkrm;->c:Lsmh;

    .line 21
    .line 22
    iput-object v1, p0, Lkrm;->e:Lkrz;

    .line 23
    .line 24
    return-void
.end method

.method private final n()V
    .locals 1

    .line 1
    sget-boolean v0, Lkrd;->c:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0}, Lkrm;->h()Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-nez v0, :cond_0

    .line 10
    .line 11
    iget-object p0, p0, Lkrm;->e:Lkrz;

    .line 12
    .line 13
    invoke-virtual {p0}, Lkrz;->b()Lkrx;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    if-eqz p0, :cond_0

    .line 18
    .line 19
    invoke-virtual {p0}, Lkrx;->h()V

    .line 20
    .line 21
    .line 22
    :cond_0
    return-void
.end method

.method private final o(Lsna;)V
    .locals 5

    .line 1
    invoke-virtual {p0}, Lkrm;->h()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    iget-object p0, p0, Lkrm;->e:Lkrz;

    .line 8
    .line 9
    sget-object v0, Lkrz;->a:Lxhg;

    .line 10
    .line 11
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    check-cast v0, Lxhd;

    .line 16
    .line 17
    const/16 v1, 0xdd

    .line 18
    .line 19
    const-string v2, "VoiceInputManagerWrapper.java"

    .line 20
    .line 21
    const-string v3, "com/google/android/apps/inputmethod/libs/voiceime/VoiceInputManagerWrapper"

    .line 22
    .line 23
    const-string v4, "stopVoiceInput"

    .line 24
    .line 25
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 26
    .line 27
    .line 28
    move-result-object v0

    .line 29
    check-cast v0, Lxhd;

    .line 30
    .line 31
    const-string v1, "stopVoiceInput() [RD]"

    .line 32
    .line 33
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 34
    .line 35
    .line 36
    invoke-virtual {p0}, Lkrz;->b()Lkrx;

    .line 37
    .line 38
    .line 39
    move-result-object p0

    .line 40
    if-eqz p0, :cond_0

    .line 41
    .line 42
    invoke-virtual {p0, p1}, Lkrx;->r(Lsna;)V

    .line 43
    .line 44
    .line 45
    :cond_0
    return-void
.end method


# virtual methods
.method public final a(Landroid/view/inputmethod/EditorInfo;Z)V
    .locals 5

    .line 1
    iput-object p1, p0, Lkrm;->f:Landroid/view/inputmethod/EditorInfo;

    .line 2
    .line 3
    iput-boolean p2, p0, Lkrm;->h:Z

    .line 4
    .line 5
    iget-object p2, p0, Lkrm;->e:Lkrz;

    .line 6
    .line 7
    invoke-virtual {p2}, Lkrz;->c()V

    .line 8
    .line 9
    .line 10
    sget-object v0, Lkrz;->a:Lxhg;

    .line 11
    .line 12
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 13
    .line 14
    .line 15
    move-result-object v0

    .line 16
    check-cast v0, Lxhd;

    .line 17
    .line 18
    const/16 v1, 0x7c

    .line 19
    .line 20
    const-string v2, "VoiceInputManagerWrapper.java"

    .line 21
    .line 22
    const-string v3, "com/google/android/apps/inputmethod/libs/voiceime/VoiceInputManagerWrapper"

    .line 23
    .line 24
    const-string v4, "syncLanguagePacks"

    .line 25
    .line 26
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 27
    .line 28
    .line 29
    move-result-object v0

    .line 30
    check-cast v0, Lxhd;

    .line 31
    .line 32
    const-string v1, "syncLanguagePacks() [RD]"

    .line 33
    .line 34
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 35
    .line 36
    .line 37
    invoke-virtual {p2}, Lkrz;->b()Lkrx;

    .line 38
    .line 39
    .line 40
    move-result-object v0

    .line 41
    if-nez v0, :cond_0

    .line 42
    .line 43
    iget-object p0, p0, Lkrm;->c:Lsmh;

    .line 44
    .line 45
    iget-object v0, p2, Lkrz;->b:Landroid/content/Context;

    .line 46
    .line 47
    invoke-virtual {p2, v0, p0}, Lkrz;->a(Landroid/content/Context;Lsmh;)Lkrx;

    .line 48
    .line 49
    .line 50
    move-result-object v0

    .line 51
    invoke-virtual {p2, v0}, Lkrz;->d(Lkrx;)V

    .line 52
    .line 53
    .line 54
    :cond_0
    iget-object p0, v0, Lkrx;->b:Lkrl;

    .line 55
    .line 56
    invoke-virtual {p0}, Lkrl;->a()Lktt;

    .line 57
    .line 58
    .line 59
    move-result-object p0

    .line 60
    new-instance v1, Lbwq;

    .line 61
    .line 62
    iget-object v0, v0, Lkrx;->h:Lkqt;

    .line 63
    .line 64
    const/16 v2, 0xf

    .line 65
    .line 66
    invoke-direct {v1, v0, p0, v2}, Lbwq;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 67
    .line 68
    .line 69
    iget-object p0, v0, Lkqt;->b:Ljava/util/concurrent/ExecutorService;

    .line 70
    .line 71
    invoke-interface {p0, v1}, Ljava/util/concurrent/ExecutorService;->execute(Ljava/lang/Runnable;)V

    .line 72
    .line 73
    .line 74
    invoke-virtual {p2}, Lkrz;->b()Lkrx;

    .line 75
    .line 76
    .line 77
    move-result-object p0

    .line 78
    if-eqz p0, :cond_1

    .line 79
    .line 80
    iput-object p1, p0, Lkrx;->D:Landroid/view/inputmethod/EditorInfo;

    .line 81
    .line 82
    iget-object p1, p0, Lkrx;->g:Lksf;

    .line 83
    .line 84
    if-eqz p1, :cond_1

    .line 85
    .line 86
    iget-object p0, p0, Lkrx;->B:Lsmi;

    .line 87
    .line 88
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 89
    .line 90
    .line 91
    new-instance p2, Ljng;

    .line 92
    .line 93
    const/16 v0, 0xb

    .line 94
    .line 95
    invoke-direct {p2, p0, v0}, Ljng;-><init>(Ljava/lang/Object;I)V

    .line 96
    .line 97
    .line 98
    new-instance p0, Lksb;

    .line 99
    .line 100
    invoke-direct {p0, p1, p2}, Lksb;-><init>(Lksf;Ljava/util/function/Supplier;)V

    .line 101
    .line 102
    .line 103
    iget-object p1, p1, Lksf;->b:Ljava/util/concurrent/Executor;

    .line 104
    .line 105
    invoke-interface {p1, p0}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 106
    .line 107
    .line 108
    :cond_1
    return-void
.end method

.method public final synthetic b()V
    .locals 0

    .line 1
    return-void
.end method

.method public final c(Lsna;)V
    .locals 7

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-object v0, p0, Lkrm;->f:Landroid/view/inputmethod/EditorInfo;

    .line 3
    .line 4
    const/4 v1, 0x0

    .line 5
    iput-boolean v1, p0, Lkrm;->h:Z

    .line 6
    .line 7
    iget-object p0, p0, Lkrm;->e:Lkrz;

    .line 8
    .line 9
    invoke-virtual {p0}, Lkrz;->b()Lkrx;

    .line 10
    .line 11
    .line 12
    move-result-object v2

    .line 13
    if-eqz v2, :cond_1

    .line 14
    .line 15
    iget-object v3, v2, Lkrx;->g:Lksf;

    .line 16
    .line 17
    if-eqz v3, :cond_0

    .line 18
    .line 19
    iget-object v4, v2, Lkrx;->B:Lsmi;

    .line 20
    .line 21
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 22
    .line 23
    .line 24
    new-instance v5, Ljng;

    .line 25
    .line 26
    const/16 v6, 0xb

    .line 27
    .line 28
    invoke-direct {v5, v4, v6}, Ljng;-><init>(Ljava/lang/Object;I)V

    .line 29
    .line 30
    .line 31
    new-instance v4, Lksd;

    .line 32
    .line 33
    invoke-direct {v4, v3, v5}, Lksd;-><init>(Lksf;Ljava/util/function/Supplier;)V

    .line 34
    .line 35
    .line 36
    iget-object v3, v3, Lksf;->b:Ljava/util/concurrent/Executor;

    .line 37
    .line 38
    invoke-interface {v3, v4}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 39
    .line 40
    .line 41
    :cond_0
    iget-object v3, v2, Lkrx;->C:Lycd;

    .line 42
    .line 43
    if-eqz v3, :cond_1

    .line 44
    .line 45
    invoke-interface {v3, v1}, Lycd;->cancel(Z)Z

    .line 46
    .line 47
    .line 48
    iput-object v0, v2, Lkrx;->C:Lycd;

    .line 49
    .line 50
    :cond_1
    sget-object v0, Lkrz;->a:Lxhg;

    .line 51
    .line 52
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 53
    .line 54
    .line 55
    move-result-object v0

    .line 56
    check-cast v0, Lxhd;

    .line 57
    .line 58
    const-string v2, "com/google/android/apps/inputmethod/libs/voiceime/VoiceInputManagerWrapper"

    .line 59
    .line 60
    const-string v3, "shutdown"

    .line 61
    .line 62
    const/16 v4, 0x8a

    .line 63
    .line 64
    const-string v5, "VoiceInputManagerWrapper.java"

    .line 65
    .line 66
    invoke-interface {v0, v2, v3, v4, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 67
    .line 68
    .line 69
    move-result-object v0

    .line 70
    check-cast v0, Lxhd;

    .line 71
    .line 72
    const-string v2, "shutdown() : %s [RD]"

    .line 73
    .line 74
    invoke-interface {v0, v2, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 75
    .line 76
    .line 77
    invoke-virtual {p0}, Lkrz;->b()Lkrx;

    .line 78
    .line 79
    .line 80
    move-result-object v0

    .line 81
    if-eqz v0, :cond_3

    .line 82
    .line 83
    invoke-virtual {v0}, Lkrx;->u()Z

    .line 84
    .line 85
    .line 86
    move-result v2

    .line 87
    if-eqz v2, :cond_2

    .line 88
    .line 89
    const/4 v2, 0x1

    .line 90
    iput-boolean v2, v0, Lkrx;->A:Z

    .line 91
    .line 92
    invoke-virtual {v0, p1}, Lkrx;->r(Lsna;)V

    .line 93
    .line 94
    .line 95
    iput-boolean v1, v0, Lkrx;->A:Z

    .line 96
    .line 97
    :cond_2
    invoke-virtual {p0}, Lkrz;->c()V

    .line 98
    .line 99
    .line 100
    sget-object p1, Lnqi;->a:Lnqi;

    .line 101
    .line 102
    new-instance v0, Lgjt;

    .line 103
    .line 104
    const/16 v1, 0xc

    .line 105
    .line 106
    invoke-direct {v0, p0, v1}, Lgjt;-><init>(Ljava/lang/Object;I)V

    .line 107
    .line 108
    .line 109
    const-wide/16 v1, 0x14

    .line 110
    .line 111
    sget-object v3, Ljava/util/concurrent/TimeUnit;->SECONDS:Ljava/util/concurrent/TimeUnit;

    .line 112
    .line 113
    invoke-interface {p1, v0, v1, v2, v3}, Lycf;->a(Ljava/lang/Runnable;JLjava/util/concurrent/TimeUnit;)Lycd;

    .line 114
    .line 115
    .line 116
    move-result-object p1

    .line 117
    iget-object v0, p0, Lkrz;->e:Ljava/lang/Object;

    .line 118
    .line 119
    monitor-enter v0

    .line 120
    :try_start_0
    iget-object p0, p0, Lkrz;->d:Ljava/util/concurrent/atomic/AtomicReference;

    .line 121
    .line 122
    invoke-virtual {p0, p1}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 123
    .line 124
    .line 125
    monitor-exit v0

    .line 126
    goto :goto_1

    .line 127
    :goto_0
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 128
    throw p0

    .line 129
    :catchall_0
    move-exception p0

    .line 130
    goto :goto_0

    .line 131
    :cond_3
    :goto_1
    return-void
.end method

.method public final d(Lqge;)V
    .locals 5

    .line 1
    sget-object v0, Lqge;->b:Lqge;

    .line 2
    .line 3
    if-eq p1, v0, :cond_0

    .line 4
    .line 5
    invoke-direct {p0}, Lkrm;->n()V

    .line 6
    .line 7
    .line 8
    :cond_0
    iget-object p0, p0, Lkrm;->e:Lkrz;

    .line 9
    .line 10
    invoke-virtual {p0}, Lkrz;->b()Lkrx;

    .line 11
    .line 12
    .line 13
    move-result-object p0

    .line 14
    if-eqz p0, :cond_3

    .line 15
    .line 16
    sget-object v0, Lkrx;->a:Lxhg;

    .line 17
    .line 18
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    check-cast v0, Lxhd;

    .line 23
    .line 24
    const/16 v1, 0x567

    .line 25
    .line 26
    const-string v2, "VoiceInputManager.java"

    .line 27
    .line 28
    const-string v3, "com/google/android/apps/inputmethod/libs/voiceime/VoiceInputManager"

    .line 29
    .line 30
    const-string v4, "onKeyboardActivated"

    .line 31
    .line 32
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 33
    .line 34
    .line 35
    move-result-object v0

    .line 36
    check-cast v0, Lxhd;

    .line 37
    .line 38
    const-string v1, "onKeyboardActivated() [UD]"

    .line 39
    .line 40
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 41
    .line 42
    .line 43
    iget-object v0, p0, Lkrx;->y:Lmsa;

    .line 44
    .line 45
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 46
    .line 47
    .line 48
    move-result-object v1

    .line 49
    const-class v2, Lmtq;

    .line 50
    .line 51
    invoke-virtual {v1, v2}, Lqpm;->b(Ljava/lang/Class;)Lqpi;

    .line 52
    .line 53
    .line 54
    move-result-object v1

    .line 55
    check-cast v1, Lmtq;

    .line 56
    .line 57
    if-nez v1, :cond_1

    .line 58
    .line 59
    const/4 v1, 0x0

    .line 60
    goto :goto_0

    .line 61
    :cond_1
    invoke-virtual {v1}, Lmtq;->c()Lmsa;

    .line 62
    .line 63
    .line 64
    move-result-object v1

    .line 65
    :goto_0
    iput-object v1, p0, Lkrx;->y:Lmsa;

    .line 66
    .line 67
    iget-object v1, p0, Lkrx;->z:Lqge;

    .line 68
    .line 69
    iput-object p1, p0, Lkrx;->z:Lqge;

    .line 70
    .line 71
    invoke-virtual {p0}, Lkrx;->t()Z

    .line 72
    .line 73
    .line 74
    move-result p1

    .line 75
    if-eqz p1, :cond_3

    .line 76
    .line 77
    iget-object p1, p0, Lkrx;->f:Landroid/content/Context;

    .line 78
    .line 79
    invoke-static {p1}, Lskm;->s(Landroid/content/Context;)Z

    .line 80
    .line 81
    .line 82
    move-result p1

    .line 83
    if-nez p1, :cond_3

    .line 84
    .line 85
    if-nez v0, :cond_2

    .line 86
    .line 87
    iget-object p1, p0, Lkrx;->y:Lmsa;

    .line 88
    .line 89
    if-nez p1, :cond_2

    .line 90
    .line 91
    iget-object p1, p0, Lkrx;->z:Lqge;

    .line 92
    .line 93
    if-eq p1, v1, :cond_2

    .line 94
    .line 95
    if-eqz v1, :cond_2

    .line 96
    .line 97
    sget-object p1, Lsna;->W:Lsna;

    .line 98
    .line 99
    invoke-virtual {p0, p1}, Lkrx;->r(Lsna;)V

    .line 100
    .line 101
    .line 102
    goto :goto_1

    .line 103
    :cond_2
    iget-object p1, p0, Lkrx;->g:Lksf;

    .line 104
    .line 105
    new-instance v0, Lkak;

    .line 106
    .line 107
    const/16 v1, 0x13

    .line 108
    .line 109
    invoke-direct {v0, p0, v1}, Lkak;-><init>(Ljava/lang/Object;I)V

    .line 110
    .line 111
    .line 112
    invoke-virtual {p1, v0}, Lksf;->c(Ljava/util/function/Consumer;)V

    .line 113
    .line 114
    .line 115
    :cond_3
    :goto_1
    return-void
.end method

.method public final synthetic e(Z)V
    .locals 0

    .line 1
    return-void
.end method

.method public final f(Lsmj;)V
    .locals 1

    .line 1
    sget-object v0, Lsmj;->b:Lsmj;

    .line 2
    .line 3
    if-eq p1, v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p1}, Lsmj;->ordinal()I

    .line 6
    .line 7
    .line 8
    move-result p1

    .line 9
    packed-switch p1, :pswitch_data_0

    .line 10
    .line 11
    .line 12
    new-instance p0, Ljava/lang/RuntimeException;

    .line 13
    .line 14
    const/4 p1, 0x0

    .line 15
    invoke-direct {p0, p1, p1}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 16
    .line 17
    .line 18
    throw p0

    .line 19
    :pswitch_0
    sget-object p1, Lsna;->t:Lsna;

    .line 20
    .line 21
    goto :goto_0

    .line 22
    :pswitch_1
    sget-object p1, Lsna;->u:Lsna;

    .line 23
    .line 24
    goto :goto_0

    .line 25
    :pswitch_2
    sget-object p1, Lsna;->s:Lsna;

    .line 26
    .line 27
    goto :goto_0

    .line 28
    :pswitch_3
    sget-object p1, Lsna;->r:Lsna;

    .line 29
    .line 30
    goto :goto_0

    .line 31
    :pswitch_4
    sget-object p1, Lsna;->q:Lsna;

    .line 32
    .line 33
    goto :goto_0

    .line 34
    :pswitch_5
    sget-object p1, Lsna;->o:Lsna;

    .line 35
    .line 36
    goto :goto_0

    .line 37
    :pswitch_6
    sget-object p1, Lsna;->p:Lsna;

    .line 38
    .line 39
    :goto_0
    invoke-direct {p0, p1}, Lkrm;->o(Lsna;)V

    .line 40
    .line 41
    .line 42
    :cond_0
    return-void

    .line 43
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

.method public final g(Lojj;)Z
    .locals 16

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    iget-object v2, v1, Lojj;->b:[Lqey;

    .line 6
    .line 7
    const/4 v3, 0x0

    .line 8
    aget-object v2, v2, v3

    .line 9
    .line 10
    iget v4, v2, Lqey;->c:I

    .line 11
    .line 12
    iget-object v5, v2, Lqey;->d:Lqex;

    .line 13
    .line 14
    const/16 v6, -0x273a

    .line 15
    .line 16
    if-eq v4, v6, :cond_0

    .line 17
    .line 18
    const/16 v7, -0x273b

    .line 19
    .line 20
    if-eq v4, v7, :cond_0

    .line 21
    .line 22
    const/16 v7, -0x2747

    .line 23
    .line 24
    if-eq v4, v7, :cond_0

    .line 25
    .line 26
    const/16 v7, -0x2742

    .line 27
    .line 28
    if-eq v4, v7, :cond_0

    .line 29
    .line 30
    const/16 v7, -0x2744

    .line 31
    .line 32
    if-eq v4, v7, :cond_0

    .line 33
    .line 34
    const/16 v7, 0x43

    .line 35
    .line 36
    if-eq v4, v7, :cond_0

    .line 37
    .line 38
    const/16 v7, 0x3b

    .line 39
    .line 40
    if-eq v4, v7, :cond_0

    .line 41
    .line 42
    const/16 v7, 0x37

    .line 43
    .line 44
    if-eq v4, v7, :cond_0

    .line 45
    .line 46
    const/16 v7, 0x38

    .line 47
    .line 48
    if-eq v4, v7, :cond_0

    .line 49
    .line 50
    const/16 v7, 0x3e

    .line 51
    .line 52
    if-eq v4, v7, :cond_0

    .line 53
    .line 54
    const/16 v7, 0x42

    .line 55
    .line 56
    if-eq v4, v7, :cond_0

    .line 57
    .line 58
    sget-object v7, Lqex;->b:Lqex;

    .line 59
    .line 60
    if-eq v5, v7, :cond_0

    .line 61
    .line 62
    sget-object v7, Lqex;->c:Lqex;

    .line 63
    .line 64
    if-ne v5, v7, :cond_1

    .line 65
    .line 66
    :cond_0
    invoke-direct {v0}, Lkrm;->n()V

    .line 67
    .line 68
    .line 69
    :cond_1
    const v5, -0x493e8

    .line 70
    .line 71
    .line 72
    const/16 v7, 0x10

    .line 73
    .line 74
    const/4 v8, 0x1

    .line 75
    if-eq v4, v5, :cond_1d

    .line 76
    .line 77
    const v5, -0x493e6

    .line 78
    .line 79
    .line 80
    if-eq v4, v5, :cond_1c

    .line 81
    .line 82
    const v5, -0x30d4f

    .line 83
    .line 84
    .line 85
    if-eq v4, v5, :cond_1b

    .line 86
    .line 87
    const/16 v5, -0x277c

    .line 88
    .line 89
    if-eq v4, v5, :cond_1a

    .line 90
    .line 91
    const/16 v5, -0x2752

    .line 92
    .line 93
    if-eq v4, v5, :cond_19

    .line 94
    .line 95
    if-eq v4, v6, :cond_2

    .line 96
    .line 97
    iget-wide v1, v1, Lojj;->j:J

    .line 98
    .line 99
    const-wide/16 v4, 0x0

    .line 100
    .line 101
    cmp-long v1, v1, v4

    .line 102
    .line 103
    if-lez v1, :cond_21

    .line 104
    .line 105
    sget-object v1, Lsna;->S:Lsna;

    .line 106
    .line 107
    invoke-direct {v0, v1}, Lkrm;->o(Lsna;)V

    .line 108
    .line 109
    .line 110
    return v3

    .line 111
    :cond_2
    sget-object v1, Lkrm;->a:Lxhg;

    .line 112
    .line 113
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 114
    .line 115
    .line 116
    move-result-object v1

    .line 117
    check-cast v1, Lxhd;

    .line 118
    .line 119
    const-string v4, "com/google/android/apps/inputmethod/libs/voiceime/VoiceInputHandler"

    .line 120
    .line 121
    const-string v5, "handle"

    .line 122
    .line 123
    const/16 v6, 0x8a

    .line 124
    .line 125
    const-string v10, "VoiceInputHandler.java"

    .line 126
    .line 127
    invoke-interface {v1, v4, v5, v6, v10}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 128
    .line 129
    .line 130
    move-result-object v1

    .line 131
    check-cast v1, Lxhd;

    .line 132
    .line 133
    iget-object v4, v2, Lqey;->e:Ljava/lang/Object;

    .line 134
    .line 135
    const-string v5, "handling LAUNCH_VOICE_IME, data=%s [RD]"

    .line 136
    .line 137
    invoke-interface {v1, v5, v4}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 138
    .line 139
    .line 140
    const-string v1, "auto start voice"

    .line 141
    .line 142
    invoke-static {v4, v1}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 143
    .line 144
    .line 145
    move-result v1

    .line 146
    if-eqz v1, :cond_3

    .line 147
    .line 148
    iget-object v1, v0, Lkrm;->f:Landroid/view/inputmethod/EditorInfo;

    .line 149
    .line 150
    invoke-static {v1}, Lodi;->E(Landroid/view/inputmethod/EditorInfo;)Z

    .line 151
    .line 152
    .line 153
    move-result v1

    .line 154
    if-nez v1, :cond_20

    .line 155
    .line 156
    :cond_3
    iget-object v1, v0, Lkrm;->b:Landroid/content/Context;

    .line 157
    .line 158
    invoke-static {v1}, Lkrd;->f(Landroid/content/Context;)V

    .line 159
    .line 160
    .line 161
    iget-object v1, v0, Lkrm;->e:Lkrz;

    .line 162
    .line 163
    invoke-virtual {v1}, Lkrz;->b()Lkrx;

    .line 164
    .line 165
    .line 166
    move-result-object v5

    .line 167
    if-eqz v5, :cond_4

    .line 168
    .line 169
    invoke-virtual {v5}, Lkrx;->t()Z

    .line 170
    .line 171
    .line 172
    move-result v5

    .line 173
    if-eqz v5, :cond_4

    .line 174
    .line 175
    sget-object v1, Lkrs;->a:Lkrs;

    .line 176
    .line 177
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 178
    .line 179
    .line 180
    move-result-wide v2

    .line 181
    iput-wide v2, v1, Lkrs;->c:J

    .line 182
    .line 183
    invoke-virtual {v0}, Lkrm;->k()V

    .line 184
    .line 185
    .line 186
    goto/16 :goto_d

    .line 187
    .line 188
    :cond_4
    sget-object v5, Lkrs;->a:Lkrs;

    .line 189
    .line 190
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 191
    .line 192
    .line 193
    move-result-wide v10

    .line 194
    invoke-virtual {v5, v10, v11}, Lkrs;->a(J)V

    .line 195
    .line 196
    .line 197
    iget-object v5, v0, Lkrm;->d:Lkrl;

    .line 198
    .line 199
    iget-object v6, v0, Lkrm;->f:Landroid/view/inputmethod/EditorInfo;

    .line 200
    .line 201
    invoke-virtual {v5, v6, v4}, Lkrl;->s(Landroid/view/inputmethod/EditorInfo;Ljava/lang/Object;)Lktt;

    .line 202
    .line 203
    .line 204
    move-result-object v4

    .line 205
    iget-object v0, v0, Lkrm;->c:Lsmh;

    .line 206
    .line 207
    sget-object v5, Lkrz;->a:Lxhg;

    .line 208
    .line 209
    invoke-virtual {v5}, Lxgw;->b()Lxhu;

    .line 210
    .line 211
    .line 212
    move-result-object v5

    .line 213
    check-cast v5, Lxhd;

    .line 214
    .line 215
    const-string v6, "com/google/android/apps/inputmethod/libs/voiceime/VoiceInputManagerWrapper"

    .line 216
    .line 217
    const-string v10, "startVoiceInput"

    .line 218
    .line 219
    const/16 v11, 0xc3

    .line 220
    .line 221
    const-string v12, "VoiceInputManagerWrapper.java"

    .line 222
    .line 223
    invoke-interface {v5, v6, v10, v11, v12}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 224
    .line 225
    .line 226
    move-result-object v5

    .line 227
    check-cast v5, Lxhd;

    .line 228
    .line 229
    const-string v6, "Starting voice input with sessionParams=%s [RD]"

    .line 230
    .line 231
    invoke-interface {v5, v6, v4}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 232
    .line 233
    .line 234
    invoke-virtual {v1}, Lkrz;->b()Lkrx;

    .line 235
    .line 236
    .line 237
    move-result-object v5

    .line 238
    if-nez v5, :cond_5

    .line 239
    .line 240
    iget-object v5, v1, Lkrz;->b:Landroid/content/Context;

    .line 241
    .line 242
    invoke-virtual {v1, v5, v0}, Lkrz;->a(Landroid/content/Context;Lsmh;)Lkrx;

    .line 243
    .line 244
    .line 245
    move-result-object v5

    .line 246
    invoke-virtual {v1, v5}, Lkrz;->d(Lkrx;)V

    .line 247
    .line 248
    .line 249
    :cond_5
    const-string v0, "VoiceInputManager.startVoiceInput"

    .line 250
    .line 251
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 252
    .line 253
    .line 254
    const-string v0, "VoiceInputManager.java"

    .line 255
    .line 256
    :try_start_0
    iget-boolean v1, v5, Lkrx;->E:Z

    .line 257
    .line 258
    iget-boolean v6, v4, Lktt;->n:Z

    .line 259
    .line 260
    iput-boolean v6, v5, Lkrx;->E:Z

    .line 261
    .line 262
    iput-boolean v3, v5, Lkrx;->F:Z

    .line 263
    .line 264
    iget-boolean v6, v5, Lkrx;->E:Z

    .line 265
    .line 266
    const/4 v10, 0x0

    .line 267
    if-eqz v6, :cond_6

    .line 268
    .line 269
    iget-object v1, v5, Lkrx;->m:Lkto;

    .line 270
    .line 271
    sget-object v6, Lndf;->ag:Lomh;

    .line 272
    .line 273
    invoke-interface {v6}, Lomh;->g()Ljava/lang/Object;

    .line 274
    .line 275
    .line 276
    move-result-object v6

    .line 277
    check-cast v6, Ljava/lang/Long;

    .line 278
    .line 279
    invoke-virtual {v6}, Ljava/lang/Long;->longValue()J

    .line 280
    .line 281
    .line 282
    move-result-wide v11

    .line 283
    invoke-static {v11, v12}, Lj$/time/Duration;->ofSeconds(J)Lj$/time/Duration;

    .line 284
    .line 285
    .line 286
    move-result-object v6

    .line 287
    invoke-virtual {v1, v6}, Lkto;->d(Lj$/time/Duration;)V

    .line 288
    .line 289
    .line 290
    goto :goto_0

    .line 291
    :cond_6
    if-eqz v1, :cond_7

    .line 292
    .line 293
    iget-object v1, v5, Lkrx;->m:Lkto;

    .line 294
    .line 295
    invoke-virtual {v5, v10}, Lkrx;->b(Lrjh;)Lj$/time/Duration;

    .line 296
    .line 297
    .line 298
    move-result-object v6

    .line 299
    invoke-virtual {v1, v6}, Lkto;->d(Lj$/time/Duration;)V

    .line 300
    .line 301
    .line 302
    :cond_7
    :goto_0
    sget-object v1, Lkrx;->a:Lxhg;

    .line 303
    .line 304
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 305
    .line 306
    .line 307
    move-result-object v6

    .line 308
    check-cast v6, Lxhd;

    .line 309
    .line 310
    const-string v11, "com/google/android/apps/inputmethod/libs/voiceime/VoiceInputManager"

    .line 311
    .line 312
    const-string v12, "startVoiceInput"

    .line 313
    .line 314
    const/16 v13, 0x14b

    .line 315
    .line 316
    invoke-interface {v6, v11, v12, v13, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 317
    .line 318
    .line 319
    move-result-object v6

    .line 320
    check-cast v6, Lxhd;

    .line 321
    .line 322
    const-string v11, "startVoiceInput() : %s : %s"

    .line 323
    .line 324
    iget-object v12, v5, Lkrx;->j:Lksl;

    .line 325
    .line 326
    invoke-interface {v6, v11, v4, v12}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 327
    .line 328
    .line 329
    iget-object v6, v5, Lkrx;->k:Ljava/lang/Object;

    .line 330
    .line 331
    monitor-enter v6
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_2

    .line 332
    :try_start_1
    invoke-virtual {v5}, Lkrx;->u()Z

    .line 333
    .line 334
    .line 335
    move-result v11

    .line 336
    if-eqz v11, :cond_8

    .line 337
    .line 338
    invoke-virtual {v1}, Lxgw;->d()Lxhu;

    .line 339
    .line 340
    .line 341
    move-result-object v11

    .line 342
    check-cast v11, Lxhd;

    .line 343
    .line 344
    const-string v13, "com/google/android/apps/inputmethod/libs/voiceime/VoiceInputManager"

    .line 345
    .line 346
    const-string v14, "startVoiceInput"

    .line 347
    .line 348
    const/16 v15, 0x151

    .line 349
    .line 350
    invoke-interface {v11, v13, v14, v15, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 351
    .line 352
    .line 353
    move-result-object v0

    .line 354
    check-cast v0, Lxhd;

    .line 355
    .line 356
    const-string v11, "startVoiceInput() : Stopping the previous voice session."

    .line 357
    .line 358
    invoke-interface {v0, v11}, Lxhd;->t(Ljava/lang/String;)V

    .line 359
    .line 360
    .line 361
    sget-object v0, Lsna;->v:Lsna;

    .line 362
    .line 363
    invoke-virtual {v5, v0}, Lkrx;->r(Lsna;)V

    .line 364
    .line 365
    .line 366
    :cond_8
    iget-object v0, v5, Lkrx;->h:Lkqt;

    .line 367
    .line 368
    invoke-virtual {v0, v4}, Lkqt;->b(Lktt;)Lktg;

    .line 369
    .line 370
    .line 371
    move-result-object v0

    .line 372
    invoke-virtual {v0}, Lktg;->name()Ljava/lang/String;

    .line 373
    .line 374
    .line 375
    sget-object v11, Lktg;->g:Lktg;

    .line 376
    .line 377
    if-eq v0, v11, :cond_d

    .line 378
    .line 379
    iget-boolean v11, v4, Lktt;->l:Z

    .line 380
    .line 381
    if-nez v11, :cond_d

    .line 382
    .line 383
    iget-object v11, v5, Lkrx;->o:Lkqn;

    .line 384
    .line 385
    invoke-virtual {v11}, Lkqn;->g()Z

    .line 386
    .line 387
    .line 388
    move-result v13

    .line 389
    if-eqz v13, :cond_9

    .line 390
    .line 391
    invoke-virtual {v11}, Lkqn;->a()V

    .line 392
    .line 393
    .line 394
    goto :goto_3

    .line 395
    :cond_9
    new-instance v0, Lkqg;

    .line 396
    .line 397
    iget-object v1, v5, Lkrx;->f:Landroid/content/Context;

    .line 398
    .line 399
    iget-object v4, v5, Lkrx;->b:Lkrl;

    .line 400
    .line 401
    iget-object v9, v5, Lkrx;->e:Lqhw;

    .line 402
    .line 403
    iget-object v12, v5, Lkrx;->B:Lsmi;

    .line 404
    .line 405
    invoke-static {v12}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 406
    .line 407
    .line 408
    new-instance v13, Lgbb;

    .line 409
    .line 410
    invoke-direct {v13, v12, v7}, Lgbb;-><init>(Ljava/lang/Object;I)V

    .line 411
    .line 412
    .line 413
    invoke-direct {v0, v1, v4, v9, v13}, Lkqg;-><init>(Landroid/content/Context;Lkrl;Lqhw;Ljava/util/function/Consumer;)V

    .line 414
    .line 415
    .line 416
    invoke-virtual {v0}, Lkqg;->e()Z

    .line 417
    .line 418
    .line 419
    move-result v7

    .line 420
    if-eqz v7, :cond_a

    .line 421
    .line 422
    invoke-virtual {v0}, Lkqg;->b()V

    .line 423
    .line 424
    .line 425
    :cond_a
    sget-object v12, Lsms;->i:Lomh;

    .line 426
    .line 427
    invoke-interface {v12}, Lomh;->g()Ljava/lang/Object;

    .line 428
    .line 429
    .line 430
    move-result-object v12

    .line 431
    check-cast v12, Ljava/lang/Boolean;

    .line 432
    .line 433
    invoke-virtual {v12}, Ljava/lang/Boolean;->booleanValue()Z

    .line 434
    .line 435
    .line 436
    move-result v12

    .line 437
    if-eqz v12, :cond_b

    .line 438
    .line 439
    if-nez v7, :cond_b

    .line 440
    .line 441
    invoke-static {v1}, Lvki;->aL(Landroid/content/Context;)Lskw;

    .line 442
    .line 443
    .line 444
    move-result-object v1

    .line 445
    invoke-virtual {v1}, Lskw;->t()Ljava/util/Locale;

    .line 446
    .line 447
    .line 448
    move-result-object v1

    .line 449
    sget-object v7, Ltlq;->a:Ljava/util/Set;

    .line 450
    .line 451
    invoke-interface {v7, v1}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 452
    .line 453
    .line 454
    move-result v1

    .line 455
    if-eqz v1, :cond_b

    .line 456
    .line 457
    iget-boolean v1, v5, Lkrx;->E:Z

    .line 458
    .line 459
    if-nez v1, :cond_b

    .line 460
    .line 461
    new-instance v1, Lkru;

    .line 462
    .line 463
    invoke-direct {v1, v5, v0, v8, v10}, Lkru;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 464
    .line 465
    .line 466
    invoke-virtual {v11, v1}, Lkqn;->d(Ljava/lang/Runnable;)V

    .line 467
    .line 468
    .line 469
    goto :goto_2

    .line 470
    :cond_b
    iget-boolean v0, v5, Lkrx;->E:Z

    .line 471
    .line 472
    if-eqz v0, :cond_c

    .line 473
    .line 474
    sget-object v0, Lkrl;->d:Lqey;

    .line 475
    .line 476
    goto :goto_1

    .line 477
    :cond_c
    sget-object v0, Lkrl;->b:Lqey;

    .line 478
    .line 479
    :goto_1
    iget-boolean v1, v5, Lkrx;->E:Z

    .line 480
    .line 481
    invoke-virtual {v4, v11, v0, v9, v1}, Lkrl;->e(Lkqn;Lqey;Lqhw;Z)V

    .line 482
    .line 483
    .line 484
    :goto_2
    monitor-exit v6

    .line 485
    goto/16 :goto_8

    .line 486
    .line 487
    :cond_d
    :goto_3
    sget-object v7, Lktg;->f:Lktg;

    .line 488
    .line 489
    const/4 v11, 0x5

    .line 490
    if-ne v0, v7, :cond_e

    .line 491
    .line 492
    iget-object v7, v5, Lkrx;->p:Lqzm;

    .line 493
    .line 494
    const v13, 0x7f140a3a

    .line 495
    .line 496
    .line 497
    invoke-virtual {v7, v13, v3}, Lcgm;->x(IZ)Z

    .line 498
    .line 499
    .line 500
    move-result v7

    .line 501
    if-eqz v7, :cond_e

    .line 502
    .line 503
    iget-object v7, v5, Lkrx;->b:Lkrl;

    .line 504
    .line 505
    iget-object v13, v5, Lkrx;->e:Lqhw;

    .line 506
    .line 507
    iget-object v7, v7, Lkrl;->g:Landroid/content/Context;

    .line 508
    .line 509
    const-string v14, "ondevice_banner"

    .line 510
    .line 511
    invoke-static {v7, v10}, Lqzm;->H(Landroid/content/Context;Ljava/lang/String;)Lqzm;

    .line 512
    .line 513
    .line 514
    move-result-object v15

    .line 515
    invoke-virtual {v15, v14, v3, v3}, Lqzm;->am(Ljava/lang/String;ZZ)Z

    .line 516
    .line 517
    .line 518
    move-result v14

    .line 519
    if-nez v14, :cond_e

    .line 520
    .line 521
    const-string v14, "ondevice_banner"

    .line 522
    .line 523
    invoke-static {}, Loyz;->a()Loyq;

    .line 524
    .line 525
    .line 526
    move-result-object v9

    .line 527
    invoke-virtual {v9, v14}, Loyq;->s(Ljava/lang/String;)V

    .line 528
    .line 529
    .line 530
    sget-object v14, Loyw;->b:Loyw;

    .line 531
    .line 532
    iput-object v14, v9, Loyq;->a:Loyw;

    .line 533
    .line 534
    const v14, 0x7f0e0600

    .line 535
    .line 536
    .line 537
    invoke-virtual {v9, v14}, Loyq;->A(I)V

    .line 538
    .line 539
    .line 540
    sget-object v14, Lj$/time/Duration;->ZERO:Lj$/time/Duration;

    .line 541
    .line 542
    invoke-virtual {v9, v14}, Loyq;->p(Lj$/time/Duration;)V

    .line 543
    .line 544
    .line 545
    invoke-virtual {v9, v8}, Loyq;->n(Z)V

    .line 546
    .line 547
    .line 548
    const v14, 0x7f14084a

    .line 549
    .line 550
    .line 551
    invoke-virtual {v7, v14}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 552
    .line 553
    .line 554
    move-result-object v7

    .line 555
    invoke-virtual {v9, v7}, Loyq;->h(Ljava/lang/CharSequence;)V

    .line 556
    .line 557
    .line 558
    new-instance v7, Lhoc;

    .line 559
    .line 560
    const/4 v14, 0x3

    .line 561
    invoke-direct {v7, v14}, Lhoc;-><init>(I)V

    .line 562
    .line 563
    .line 564
    iput-object v7, v9, Loyq;->b:Loyy;

    .line 565
    .line 566
    const v7, 0x7f02001a

    .line 567
    .line 568
    .line 569
    invoke-virtual {v9, v7}, Loyq;->o(I)V

    .line 570
    .line 571
    .line 572
    new-instance v7, Lozb;

    .line 573
    .line 574
    invoke-direct {v7, v8}, Lozb;-><init>(I)V

    .line 575
    .line 576
    .line 577
    iput-object v7, v9, Loyq;->f:Loys;

    .line 578
    .line 579
    const v7, 0x7f020019

    .line 580
    .line 581
    .line 582
    invoke-virtual {v9, v7}, Loyq;->k(I)V

    .line 583
    .line 584
    .line 585
    new-instance v7, Lozb;

    .line 586
    .line 587
    invoke-direct {v7, v8}, Lozb;-><init>(I)V

    .line 588
    .line 589
    .line 590
    iput-object v7, v9, Loyq;->g:Loys;

    .line 591
    .line 592
    new-instance v7, Lkru;

    .line 593
    .line 594
    invoke-direct {v7, v15, v13, v11, v10}, Lkru;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 595
    .line 596
    .line 597
    iput-object v7, v9, Loyq;->k:Ljava/lang/Runnable;

    .line 598
    .line 599
    invoke-virtual {v9}, Loyq;->a()Loyz;

    .line 600
    .line 601
    .line 602
    move-result-object v7

    .line 603
    invoke-static {v7}, Loyi;->a(Loyz;)V

    .line 604
    .line 605
    .line 606
    :cond_e
    iput-object v4, v5, Lkrx;->w:Lktt;

    .line 607
    .line 608
    iput-object v0, v5, Lkrx;->x:Lktg;

    .line 609
    .line 610
    iget-object v7, v5, Lkrx;->p:Lqzm;

    .line 611
    .line 612
    iget-object v9, v5, Lkrx;->u:Ljava/util/List;

    .line 613
    .line 614
    if-nez v9, :cond_f

    .line 615
    .line 616
    invoke-static {v7}, Lkrx;->d(Lqzm;)Ljava/util/List;

    .line 617
    .line 618
    .line 619
    move-result-object v9

    .line 620
    iput-object v9, v5, Lkrx;->u:Ljava/util/List;

    .line 621
    .line 622
    :cond_f
    iget-object v9, v5, Lkrx;->u:Ljava/util/List;

    .line 623
    .line 624
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 625
    .line 626
    .line 627
    move-result-object v13

    .line 628
    invoke-virtual {v13}, Lj$/time/Instant;->toEpochMilli()J

    .line 629
    .line 630
    .line 631
    move-result-wide v13

    .line 632
    invoke-static {v13, v14}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 633
    .line 634
    .line 635
    move-result-object v13

    .line 636
    invoke-interface {v9, v13}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 637
    .line 638
    .line 639
    :goto_4
    iget-object v9, v5, Lkrx;->u:Ljava/util/List;

    .line 640
    .line 641
    invoke-interface {v9}, Ljava/util/List;->size()I

    .line 642
    .line 643
    .line 644
    move-result v9

    .line 645
    if-le v9, v11, :cond_10

    .line 646
    .line 647
    iget-object v9, v5, Lkrx;->u:Ljava/util/List;

    .line 648
    .line 649
    invoke-interface {v9, v3}, Ljava/util/List;->remove(I)Ljava/lang/Object;

    .line 650
    .line 651
    .line 652
    goto :goto_4

    .line 653
    :cond_10
    const-string v9, ","

    .line 654
    .line 655
    iget-object v13, v5, Lkrx;->u:Ljava/util/List;

    .line 656
    .line 657
    invoke-static {v9, v13}, Landroid/text/TextUtils;->join(Ljava/lang/CharSequence;Ljava/lang/Iterable;)Ljava/lang/String;

    .line 658
    .line 659
    .line 660
    move-result-object v9

    .line 661
    const v13, 0x7f140ab0

    .line 662
    .line 663
    .line 664
    invoke-virtual {v7, v13, v9}, Lcgm;->t(ILjava/lang/String;)V

    .line 665
    .line 666
    .line 667
    iget-object v9, v5, Lkrx;->t:Ljava/util/List;

    .line 668
    .line 669
    if-nez v9, :cond_11

    .line 670
    .line 671
    invoke-static {v7}, Lkrx;->c(Lqzm;)Ljava/util/List;

    .line 672
    .line 673
    .line 674
    move-result-object v9

    .line 675
    iput-object v9, v5, Lkrx;->t:Ljava/util/List;

    .line 676
    .line 677
    :cond_11
    iget-object v9, v5, Lkrx;->t:Ljava/util/List;

    .line 678
    .line 679
    invoke-interface {v9, v0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 680
    .line 681
    .line 682
    :goto_5
    iget-object v9, v5, Lkrx;->t:Ljava/util/List;

    .line 683
    .line 684
    invoke-interface {v9}, Ljava/util/List;->size()I

    .line 685
    .line 686
    .line 687
    move-result v9

    .line 688
    if-le v9, v11, :cond_12

    .line 689
    .line 690
    iget-object v9, v5, Lkrx;->t:Ljava/util/List;

    .line 691
    .line 692
    invoke-interface {v9, v3}, Ljava/util/List;->remove(I)Ljava/lang/Object;

    .line 693
    .line 694
    .line 695
    goto :goto_5

    .line 696
    :cond_12
    const-string v9, ","

    .line 697
    .line 698
    iget-object v11, v5, Lkrx;->t:Ljava/util/List;

    .line 699
    .line 700
    invoke-static {v9, v11}, Landroid/text/TextUtils;->join(Ljava/lang/CharSequence;Ljava/lang/Iterable;)Ljava/lang/String;

    .line 701
    .line 702
    .line 703
    move-result-object v9

    .line 704
    const v11, 0x7f140a5a

    .line 705
    .line 706
    .line 707
    invoke-virtual {v7, v11, v9}, Lcgm;->t(ILjava/lang/String;)V

    .line 708
    .line 709
    .line 710
    sget-object v7, Lktg;->d:Lktg;

    .line 711
    .line 712
    if-ne v0, v7, :cond_13

    .line 713
    .line 714
    iget-object v7, v5, Lkrx;->w:Lktt;

    .line 715
    .line 716
    iget-object v7, v7, Lktt;->c:Ljava/util/Collection;

    .line 717
    .line 718
    if-eqz v7, :cond_13

    .line 719
    .line 720
    invoke-interface {v7}, Ljava/util/Collection;->isEmpty()Z

    .line 721
    .line 722
    .line 723
    move-result v7

    .line 724
    if-nez v7, :cond_13

    .line 725
    .line 726
    move v7, v8

    .line 727
    goto :goto_6

    .line 728
    :cond_13
    move v7, v3

    .line 729
    :goto_6
    invoke-virtual {v12}, Lksl;->g()Z

    .line 730
    .line 731
    .line 732
    move-result v9

    .line 733
    if-nez v9, :cond_14

    .line 734
    .line 735
    invoke-virtual {v12, v8}, Lksl;->c(Z)V

    .line 736
    .line 737
    .line 738
    iget-object v9, v5, Lkrx;->g:Lksf;

    .line 739
    .line 740
    iput-boolean v7, v9, Lksf;->i:Z

    .line 741
    .line 742
    iget-object v7, v9, Lksf;->b:Ljava/util/concurrent/Executor;

    .line 743
    .line 744
    new-instance v11, Lksa;

    .line 745
    .line 746
    const/4 v13, 0x2

    .line 747
    invoke-direct {v11, v9, v13}, Lksa;-><init>(Ljava/lang/Object;I)V

    .line 748
    .line 749
    .line 750
    invoke-interface {v7, v11}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 751
    .line 752
    .line 753
    :cond_14
    const-string v7, "VoiceInputManager.java"

    .line 754
    .line 755
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 756
    .line 757
    .line 758
    move-result-object v9

    .line 759
    check-cast v9, Lxhd;

    .line 760
    .line 761
    const-string v11, "com/google/android/apps/inputmethod/libs/voiceime/VoiceInputManager"

    .line 762
    .line 763
    const-string v13, "resumeRecognition"

    .line 764
    .line 765
    const/16 v14, 0x1fd

    .line 766
    .line 767
    invoke-interface {v9, v11, v13, v14, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 768
    .line 769
    .line 770
    move-result-object v9

    .line 771
    check-cast v9, Lxhd;

    .line 772
    .line 773
    const-string v11, "resumeRecognition() : %s"

    .line 774
    .line 775
    invoke-interface {v9, v11, v12}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 776
    .line 777
    .line 778
    invoke-virtual {v12}, Lksl;->g()Z

    .line 779
    .line 780
    .line 781
    move-result v9

    .line 782
    if-nez v9, :cond_15

    .line 783
    .line 784
    invoke-virtual {v1}, Lxgw;->d()Lxhu;

    .line 785
    .line 786
    .line 787
    move-result-object v1

    .line 788
    check-cast v1, Lxhd;

    .line 789
    .line 790
    const-string v4, "com/google/android/apps/inputmethod/libs/voiceime/VoiceInputManager"

    .line 791
    .line 792
    const-string v9, "resumeRecognition"

    .line 793
    .line 794
    const/16 v11, 0x1ff

    .line 795
    .line 796
    invoke-interface {v1, v4, v9, v11, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 797
    .line 798
    .line 799
    move-result-object v1

    .line 800
    check-cast v1, Lxhd;

    .line 801
    .line 802
    const-string v4, "resumeRecognition() : Cannot start when UI is closed"

    .line 803
    .line 804
    invoke-interface {v1, v4}, Lxhd;->t(Ljava/lang/String;)V

    .line 805
    .line 806
    .line 807
    sget-object v1, Lsna;->w:Lsna;

    .line 808
    .line 809
    invoke-virtual {v5, v1}, Lkrx;->r(Lsna;)V

    .line 810
    .line 811
    .line 812
    goto :goto_7

    .line 813
    :cond_15
    monitor-enter v6
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 814
    :try_start_2
    iget-object v1, v5, Lkrx;->b:Lkrl;

    .line 815
    .line 816
    invoke-virtual {v1, v8}, Lkrl;->j(Z)V

    .line 817
    .line 818
    .line 819
    invoke-virtual {v5, v4, v8}, Lkrx;->p(Lktt;Z)V

    .line 820
    .line 821
    .line 822
    monitor-exit v6
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 823
    :try_start_3
    new-instance v1, Lkcu;

    .line 824
    .line 825
    const/16 v7, 0xa

    .line 826
    .line 827
    invoke-direct {v1, v5, v4, v0, v7}, Lkcu;-><init>(Lkrx;Lktt;Lktg;I)V

    .line 828
    .line 829
    .line 830
    iget-object v7, v5, Lkrx;->d:Ljava/util/concurrent/Executor;

    .line 831
    .line 832
    new-instance v9, Lycw;

    .line 833
    .line 834
    invoke-static {v1, v10}, Ljava/util/concurrent/Executors;->callable(Ljava/lang/Runnable;Ljava/lang/Object;)Ljava/util/concurrent/Callable;

    .line 835
    .line 836
    .line 837
    move-result-object v1

    .line 838
    invoke-direct {v9, v1}, Lycw;-><init>(Ljava/util/concurrent/Callable;)V

    .line 839
    .line 840
    .line 841
    invoke-interface {v7, v9}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 842
    .line 843
    .line 844
    new-instance v1, Ljap;

    .line 845
    .line 846
    const/16 v11, 0xd

    .line 847
    .line 848
    invoke-direct {v1, v5, v4, v11}, Ljap;-><init>(Lkrx;Lktt;I)V

    .line 849
    .line 850
    .line 851
    new-instance v4, Lybp;

    .line 852
    .line 853
    invoke-direct {v4, v9, v1}, Lybp;-><init>(Lycb;Lybn;)V

    .line 854
    .line 855
    .line 856
    invoke-interface {v9, v4, v7}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 857
    .line 858
    .line 859
    :goto_7
    const-string v1, "VoiceInputManager.java"

    .line 860
    .line 861
    iput-object v10, v5, Lkrx;->v:Lkrd;

    .line 862
    .line 863
    sget-object v4, Lktg;->d:Lktg;

    .line 864
    .line 865
    if-ne v0, v4, :cond_18

    .line 866
    .line 867
    iget-object v0, v5, Lkrx;->f:Landroid/content/Context;

    .line 868
    .line 869
    invoke-static {v0}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 870
    .line 871
    .line 872
    move-result-object v4

    .line 873
    const v7, 0x7f14095e

    .line 874
    .line 875
    .line 876
    invoke-virtual {v4, v7, v3}, Lcgm;->x(IZ)Z

    .line 877
    .line 878
    .line 879
    move-result v4

    .line 880
    if-nez v4, :cond_18

    .line 881
    .line 882
    invoke-static {v0}, Lkvl;->x(Landroid/content/Context;)Z

    .line 883
    .line 884
    .line 885
    move-result v4

    .line 886
    if-nez v4, :cond_16

    .line 887
    .line 888
    invoke-static {v0}, Lkvl;->v(Landroid/content/Context;)Z

    .line 889
    .line 890
    .line 891
    move-result v4

    .line 892
    if-nez v4, :cond_16

    .line 893
    .line 894
    iget-boolean v4, v5, Lkrx;->E:Z

    .line 895
    .line 896
    if-eqz v4, :cond_17

    .line 897
    .line 898
    :cond_16
    invoke-static {v0}, Lkvl;->x(Landroid/content/Context;)Z

    .line 899
    .line 900
    .line 901
    move-result v4

    .line 902
    if-eqz v4, :cond_18

    .line 903
    .line 904
    invoke-static {v0}, Lkvl;->w(Landroid/content/Context;)Z

    .line 905
    .line 906
    .line 907
    move-result v4

    .line 908
    if-nez v4, :cond_18

    .line 909
    .line 910
    const-wide v9, 0x1cf7c5800L

    .line 911
    .line 912
    .line 913
    .line 914
    .line 915
    invoke-static {v0, v9, v10}, Lkvl;->u(Landroid/content/Context;J)Z

    .line 916
    .line 917
    .line 918
    move-result v4

    .line 919
    if-eqz v4, :cond_18

    .line 920
    .line 921
    iget-boolean v4, v5, Lkrx;->E:Z

    .line 922
    .line 923
    if-nez v4, :cond_18

    .line 924
    .line 925
    :cond_17
    sget-object v4, Lkrx;->a:Lxhg;

    .line 926
    .line 927
    invoke-virtual {v4}, Lxgw;->b()Lxhu;

    .line 928
    .line 929
    .line 930
    move-result-object v4

    .line 931
    check-cast v4, Lxhd;

    .line 932
    .line 933
    const-string v7, "com/google/android/apps/inputmethod/libs/voiceime/VoiceInputManager"

    .line 934
    .line 935
    const-string v9, "maybeInitializeVoiceDonationPromoManager"

    .line 936
    .line 937
    const/16 v10, 0x434

    .line 938
    .line 939
    invoke-interface {v4, v7, v9, v10, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 940
    .line 941
    .line 942
    move-result-object v1

    .line 943
    check-cast v1, Lxhd;

    .line 944
    .line 945
    const-string v4, "should show voice donation banner"

    .line 946
    .line 947
    invoke-interface {v1, v4}, Lxhd;->t(Ljava/lang/String;)V

    .line 948
    .line 949
    .line 950
    new-instance v1, Lkrd;

    .line 951
    .line 952
    iget-object v4, v5, Lkrx;->B:Lsmi;

    .line 953
    .line 954
    invoke-direct {v1, v0, v4}, Lkrd;-><init>(Landroid/content/Context;Lsmi;)V

    .line 955
    .line 956
    .line 957
    iput-object v1, v5, Lkrx;->v:Lkrd;

    .line 958
    .line 959
    :cond_18
    invoke-static {}, Lmtq;->a()Lmsa;

    .line 960
    .line 961
    .line 962
    move-result-object v0

    .line 963
    iput-object v0, v5, Lkrx;->y:Lmsa;

    .line 964
    .line 965
    iget-object v0, v5, Lkrx;->q:Ljava/util/function/Consumer;

    .line 966
    .line 967
    sget-object v1, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 968
    .line 969
    invoke-static {v0, v1}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Consumer;Ljava/lang/Object;)V

    .line 970
    .line 971
    .line 972
    monitor-exit v6
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 973
    :goto_8
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 974
    .line 975
    .line 976
    iget-object v0, v2, Lqey;->e:Ljava/lang/Object;

    .line 977
    .line 978
    const-string v1, "connect only"

    .line 979
    .line 980
    invoke-static {v0, v1}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 981
    .line 982
    .line 983
    move-result v0

    .line 984
    if-nez v0, :cond_21

    .line 985
    .line 986
    goto/16 :goto_d

    .line 987
    .line 988
    :goto_9
    :try_start_4
    monitor-exit v6
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_0

    .line 989
    :try_start_5
    throw v0

    .line 990
    :catchall_0
    move-exception v0

    .line 991
    goto :goto_9

    .line 992
    :goto_a
    monitor-exit v6
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_1

    .line 993
    :try_start_6
    throw v0
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_2

    .line 994
    :catchall_1
    move-exception v0

    .line 995
    goto :goto_a

    .line 996
    :catchall_2
    move-exception v0

    .line 997
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 998
    .line 999
    .line 1000
    throw v0

    .line 1001
    :cond_19
    sget-object v1, Lsna;->c:Lsna;

    .line 1002
    .line 1003
    invoke-direct {v0, v1}, Lkrm;->o(Lsna;)V

    .line 1004
    .line 1005
    .line 1006
    goto/16 :goto_d

    .line 1007
    .line 1008
    :cond_1a
    iget-object v1, v0, Lkrm;->d:Lkrl;

    .line 1009
    .line 1010
    iget-object v2, v0, Lkrm;->f:Landroid/view/inputmethod/EditorInfo;

    .line 1011
    .line 1012
    iget-boolean v3, v0, Lkrm;->h:Z

    .line 1013
    .line 1014
    iget-object v0, v0, Lkrm;->g:Lsmi;

    .line 1015
    .line 1016
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1017
    .line 1018
    .line 1019
    new-instance v4, Ljsg;

    .line 1020
    .line 1021
    const/16 v7, 0xa

    .line 1022
    .line 1023
    invoke-direct {v4, v0, v7}, Ljsg;-><init>(Ljava/lang/Object;I)V

    .line 1024
    .line 1025
    .line 1026
    invoke-virtual {v1, v2, v3, v4}, Lkrl;->t(Landroid/view/inputmethod/EditorInfo;ZLwsj;)V

    .line 1027
    .line 1028
    .line 1029
    goto/16 :goto_d

    .line 1030
    .line 1031
    :cond_1b
    invoke-virtual {v0}, Lkrm;->k()V

    .line 1032
    .line 1033
    .line 1034
    goto/16 :goto_d

    .line 1035
    .line 1036
    :cond_1c
    sget-object v1, Lsna;->n:Lsna;

    .line 1037
    .line 1038
    invoke-direct {v0, v1}, Lkrm;->o(Lsna;)V

    .line 1039
    .line 1040
    .line 1041
    return v3

    .line 1042
    :cond_1d
    invoke-virtual {v0}, Lkrm;->h()Z

    .line 1043
    .line 1044
    .line 1045
    move-result v1

    .line 1046
    if-eqz v1, :cond_20

    .line 1047
    .line 1048
    iget-object v0, v0, Lkrm;->e:Lkrz;

    .line 1049
    .line 1050
    sget-object v1, Lkrz;->a:Lxhg;

    .line 1051
    .line 1052
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 1053
    .line 1054
    .line 1055
    move-result-object v1

    .line 1056
    check-cast v1, Lxhd;

    .line 1057
    .line 1058
    const-string v2, "com/google/android/apps/inputmethod/libs/voiceime/VoiceInputManagerWrapper"

    .line 1059
    .line 1060
    const-string v4, "stopVoiceInputAndBack"

    .line 1061
    .line 1062
    const/16 v5, 0xe6

    .line 1063
    .line 1064
    const-string v6, "VoiceInputManagerWrapper.java"

    .line 1065
    .line 1066
    invoke-interface {v1, v2, v4, v5, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1067
    .line 1068
    .line 1069
    move-result-object v1

    .line 1070
    check-cast v1, Lxhd;

    .line 1071
    .line 1072
    invoke-interface {v1}, Lxhd;->r()V

    .line 1073
    .line 1074
    .line 1075
    invoke-virtual {v0}, Lkrz;->b()Lkrx;

    .line 1076
    .line 1077
    .line 1078
    move-result-object v0

    .line 1079
    if-eqz v0, :cond_20

    .line 1080
    .line 1081
    sget-object v1, Lsna;->c:Lsna;

    .line 1082
    .line 1083
    sget-object v2, Lkrx;->a:Lxhg;

    .line 1084
    .line 1085
    invoke-virtual {v2}, Lxgw;->b()Lxhu;

    .line 1086
    .line 1087
    .line 1088
    move-result-object v2

    .line 1089
    check-cast v2, Lxhd;

    .line 1090
    .line 1091
    const-string v4, "com/google/android/apps/inputmethod/libs/voiceime/VoiceInputManager"

    .line 1092
    .line 1093
    const-string v5, "stopVoiceInputAndBack"

    .line 1094
    .line 1095
    const/16 v6, 0x2c7

    .line 1096
    .line 1097
    const-string v9, "VoiceInputManager.java"

    .line 1098
    .line 1099
    invoke-interface {v2, v4, v5, v6, v9}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1100
    .line 1101
    .line 1102
    move-result-object v2

    .line 1103
    check-cast v2, Lxhd;

    .line 1104
    .line 1105
    const-string v4, "stopVoiceInputAndBack() : %s"

    .line 1106
    .line 1107
    iget-object v5, v0, Lkrx;->j:Lksl;

    .line 1108
    .line 1109
    invoke-interface {v2, v4, v5}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 1110
    .line 1111
    .line 1112
    iget-object v2, v0, Lkrx;->k:Ljava/lang/Object;

    .line 1113
    .line 1114
    monitor-enter v2

    .line 1115
    :try_start_7
    iget-object v4, v0, Lkrx;->g:Lksf;

    .line 1116
    .line 1117
    invoke-virtual {v4, v1}, Lksf;->d(Lsna;)V

    .line 1118
    .line 1119
    .line 1120
    invoke-virtual {v5}, Lksl;->g()Z

    .line 1121
    .line 1122
    .line 1123
    move-result v6

    .line 1124
    if-eqz v6, :cond_1f

    .line 1125
    .line 1126
    invoke-virtual {v5, v3}, Lksl;->c(Z)V

    .line 1127
    .line 1128
    .line 1129
    iget-object v3, v0, Lkrx;->w:Lktt;

    .line 1130
    .line 1131
    if-eqz v3, :cond_1e

    .line 1132
    .line 1133
    iget-boolean v3, v3, Lktt;->i:Z

    .line 1134
    .line 1135
    if-eqz v3, :cond_1e

    .line 1136
    .line 1137
    iget-object v3, v0, Lkrx;->b:Lkrl;

    .line 1138
    .line 1139
    iget-object v4, v0, Lkrx;->B:Lsmi;

    .line 1140
    .line 1141
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1142
    .line 1143
    .line 1144
    new-instance v5, Lgbb;

    .line 1145
    .line 1146
    invoke-direct {v5, v4, v7}, Lgbb;-><init>(Ljava/lang/Object;I)V

    .line 1147
    .line 1148
    .line 1149
    const-string v4, ""

    .line 1150
    .line 1151
    const/16 v6, -0x2728

    .line 1152
    .line 1153
    invoke-static {v6, v4}, Lojj;->e(ILjava/lang/Object;)Lojj;

    .line 1154
    .line 1155
    .line 1156
    move-result-object v4

    .line 1157
    invoke-virtual {v3, v4, v5}, Lkrl;->f(Lojj;Ljava/util/function/Consumer;)V

    .line 1158
    .line 1159
    .line 1160
    goto :goto_b

    .line 1161
    :cond_1e
    iget-object v3, v4, Lksf;->b:Ljava/util/concurrent/Executor;

    .line 1162
    .line 1163
    new-instance v5, Lksa;

    .line 1164
    .line 1165
    const/4 v6, 0x4

    .line 1166
    invoke-direct {v5, v4, v6}, Lksa;-><init>(Ljava/lang/Object;I)V

    .line 1167
    .line 1168
    .line 1169
    invoke-interface {v3, v5}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 1170
    .line 1171
    .line 1172
    :goto_b
    invoke-virtual {v0}, Lkrx;->k()V

    .line 1173
    .line 1174
    .line 1175
    iget-object v3, v0, Lkrx;->c:Lycf;

    .line 1176
    .line 1177
    new-instance v4, Lkpi;

    .line 1178
    .line 1179
    const/16 v5, 0x11

    .line 1180
    .line 1181
    invoke-direct {v4, v0, v5}, Lkpi;-><init>(Ljava/lang/Object;I)V

    .line 1182
    .line 1183
    .line 1184
    invoke-interface {v3, v4}, Lycf;->execute(Ljava/lang/Runnable;)V

    .line 1185
    .line 1186
    .line 1187
    :cond_1f
    invoke-virtual {v0, v1}, Lkrx;->s(Lsna;)V

    .line 1188
    .line 1189
    .line 1190
    monitor-exit v2
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_3

    .line 1191
    invoke-virtual {v0, v1}, Lkrx;->n(Lsna;)V

    .line 1192
    .line 1193
    .line 1194
    invoke-virtual {v0, v1}, Lkrx;->j(Lsna;)V

    .line 1195
    .line 1196
    .line 1197
    goto :goto_d

    .line 1198
    :goto_c
    :try_start_8
    monitor-exit v2
    :try_end_8
    .catchall {:try_start_8 .. :try_end_8} :catchall_3

    .line 1199
    throw v0

    .line 1200
    :catchall_3
    move-exception v0

    .line 1201
    goto :goto_c

    .line 1202
    :cond_20
    :goto_d
    move v3, v8

    .line 1203
    :cond_21
    return v3
.end method

.method public final h()Z
    .locals 0

    .line 1
    iget-object p0, p0, Lkrm;->e:Lkrz;

    .line 2
    .line 3
    invoke-virtual {p0}, Lkrz;->b()Lkrx;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    if-eqz p0, :cond_0

    .line 8
    .line 9
    invoke-virtual {p0}, Lkrx;->u()Z

    .line 10
    .line 11
    .line 12
    move-result p0

    .line 13
    if-eqz p0, :cond_0

    .line 14
    .line 15
    const/4 p0, 0x1

    .line 16
    goto :goto_0

    .line 17
    :cond_0
    const/4 p0, 0x0

    .line 18
    :goto_0
    return p0
.end method

.method public final i(I)Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public final synthetic j()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method final k()V
    .locals 5

    .line 1
    sget-object v0, Lkrz;->a:Lxhg;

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
    const/16 v1, 0xd4

    .line 10
    .line 11
    const-string v2, "VoiceInputManagerWrapper.java"

    .line 12
    .line 13
    const-string v3, "com/google/android/apps/inputmethod/libs/voiceime/VoiceInputManagerWrapper"

    .line 14
    .line 15
    const-string v4, "stopListeningVoice"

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
    const-string v1, "stopListeningVoice() [RD]"

    .line 24
    .line 25
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 26
    .line 27
    .line 28
    iget-object p0, p0, Lkrm;->e:Lkrz;

    .line 29
    .line 30
    invoke-virtual {p0}, Lkrz;->b()Lkrx;

    .line 31
    .line 32
    .line 33
    move-result-object p0

    .line 34
    if-eqz p0, :cond_0

    .line 35
    .line 36
    sget-object v0, Lsna;->Q:Lsna;

    .line 37
    .line 38
    invoke-virtual {p0, v0}, Lkrx;->q(Lsna;)V

    .line 39
    .line 40
    .line 41
    :cond_0
    return-void
.end method

.method public final l()[B
    .locals 0

    .line 1
    iget-object p0, p0, Lkrm;->e:Lkrz;

    .line 2
    .line 3
    invoke-virtual {p0}, Lkrz;->l()[B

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
