.class public final Litb;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lxhg;


# instance fields
.field public final b:Litc;

.field public c:Z

.field public d:Lkyd;

.field public final e:Liqf;

.field private f:Lj$/util/Optional;

.field private g:Lj$/util/Optional;

.field private final h:Lsxj;

.field private final i:Ljava/util/concurrent/ScheduledExecutorService;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/nga/impl/service/KeyboardActiveSessionStreamManager"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Litb;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Litc;Liqf;Lsxj;Ljava/util/concurrent/ScheduledExecutorService;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    iput-object v0, p0, Litb;->f:Lj$/util/Optional;

    .line 9
    .line 10
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    iput-object v0, p0, Litb;->g:Lj$/util/Optional;

    .line 15
    .line 16
    const/4 v0, 0x0

    .line 17
    iput-boolean v0, p0, Litb;->c:Z

    .line 18
    .line 19
    sget-object v0, Lkyd;->a:Lkyd;

    .line 20
    .line 21
    iput-object v0, p0, Litb;->d:Lkyd;

    .line 22
    .line 23
    iput-object p1, p0, Litb;->b:Litc;

    .line 24
    .line 25
    iput-object p2, p0, Litb;->e:Liqf;

    .line 26
    .line 27
    iput-object p3, p0, Litb;->h:Lsxj;

    .line 28
    .line 29
    iput-object p4, p0, Litb;->i:Ljava/util/concurrent/ScheduledExecutorService;

    .line 30
    .line 31
    return-void
.end method

.method private final declared-synchronized f()Litr;
    .locals 8

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Litb;->f:Lj$/util/Optional;

    .line 3
    .line 4
    invoke-virtual {v0}, Lj$/util/Optional;->isPresent()Z

    .line 5
    .line 6
    .line 7
    move-result v0

    .line 8
    if-eqz v0, :cond_0

    .line 9
    .line 10
    iget-object v0, p0, Litb;->f:Lj$/util/Optional;

    .line 11
    .line 12
    invoke-virtual {v0}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 13
    .line 14
    .line 15
    move-result-object v0

    .line 16
    check-cast v0, Litr;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 17
    .line 18
    monitor-exit p0

    .line 19
    goto :goto_0

    .line 20
    :cond_0
    :try_start_1
    iget-object v0, p0, Litb;->h:Lsxj;

    .line 21
    .line 22
    new-instance v1, Litr;

    .line 23
    .line 24
    new-instance v2, Lita;

    .line 25
    .line 26
    invoke-direct {v2, p0}, Lita;-><init>(Litb;)V

    .line 27
    .line 28
    .line 29
    sget-object v3, Lsxj;->a:Lxhg;

    .line 30
    .line 31
    invoke-virtual {v3}, Lxgw;->b()Lxhu;

    .line 32
    .line 33
    .line 34
    move-result-object v3

    .line 35
    check-cast v3, Lxhd;

    .line 36
    .line 37
    const-string v4, "com/google/android/libraries/inputmethod/voice/smartdictation/service/incoming/DictationHelper"

    .line 38
    .line 39
    const-string v5, "keyboardActiveSession"

    .line 40
    .line 41
    const-string v6, "DictationHelper.java"

    .line 42
    .line 43
    const/16 v7, 0x62

    .line 44
    .line 45
    invoke-interface {v3, v4, v5, v7, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 46
    .line 47
    .line 48
    move-result-object v3

    .line 49
    check-cast v3, Lxhd;

    .line 50
    .line 51
    const-string v4, "#keyboardActiveSession [SD]"

    .line 52
    .line 53
    invoke-interface {v3, v4}, Lxhd;->t(Ljava/lang/String;)V

    .line 54
    .line 55
    .line 56
    iget-object v0, v0, Lsxj;->d:Lsxq;

    .line 57
    .line 58
    iget-object v3, v0, Lsxq;->b:Ladci;

    .line 59
    .line 60
    new-instance v4, Lpjz;

    .line 61
    .line 62
    const/16 v5, 0xb

    .line 63
    .line 64
    invoke-direct {v4, v2, v5}, Lpjz;-><init>(Ljava/lang/Object;I)V

    .line 65
    .line 66
    .line 67
    new-instance v5, Lsxp;

    .line 68
    .line 69
    const/4 v6, 0x0

    .line 70
    invoke-direct {v5, v0, v2, v6}, Lsxp;-><init>(Lsxq;Lacsc;Lacvx;)V

    .line 71
    .line 72
    .line 73
    if-nez v3, :cond_1

    .line 74
    .line 75
    const-string v0, "<this>"

    .line 76
    .line 77
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 78
    .line 79
    .line 80
    :cond_1
    const/4 v0, 0x0

    .line 81
    const/4 v2, 0x3

    .line 82
    invoke-static {v3, v6, v0, v5, v2}, Lacyz;->m(Ladci;Lacwc;ILacxw;I)Ladco;

    .line 83
    .line 84
    .line 85
    move-result-object v0

    .line 86
    new-instance v2, Lsns;

    .line 87
    .line 88
    invoke-direct {v2, v3, v0, v4}, Lsns;-><init>(Ladci;Ladco;Ljava/util/function/Consumer;)V

    .line 89
    .line 90
    .line 91
    invoke-direct {v1, v2}, Litr;-><init>(Lacsc;)V

    .line 92
    .line 93
    .line 94
    invoke-static {v1}, Lj$/util/Optional;->of(Ljava/lang/Object;)Lj$/util/Optional;

    .line 95
    .line 96
    .line 97
    move-result-object v0

    .line 98
    iput-object v0, p0, Litb;->f:Lj$/util/Optional;
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 99
    .line 100
    monitor-exit p0

    .line 101
    move-object v0, v1

    .line 102
    :goto_0
    return-object v0

    .line 103
    :goto_1
    :try_start_2
    monitor-exit p0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 104
    throw v0

    .line 105
    :catchall_0
    move-exception v0

    .line 106
    goto :goto_1
.end method

.method private final declared-synchronized g()V
    .locals 2

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Litb;->f:Lj$/util/Optional;

    .line 3
    .line 4
    invoke-virtual {v0}, Lj$/util/Optional;->isPresent()Z

    .line 5
    .line 6
    .line 7
    move-result v0

    .line 8
    if-eqz v0, :cond_0

    .line 9
    .line 10
    iget-object v0, p0, Litb;->f:Lj$/util/Optional;

    .line 11
    .line 12
    invoke-virtual {v0}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 13
    .line 14
    .line 15
    move-result-object v0

    .line 16
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    .line 17
    .line 18
    .line 19
    move-result-object v1

    .line 20
    iput-object v1, p0, Litb;->f:Lj$/util/Optional;

    .line 21
    .line 22
    invoke-interface {v0}, Lacsc;->a()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 23
    .line 24
    .line 25
    :cond_0
    monitor-exit p0

    .line 26
    return-void

    .line 27
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 28
    throw v0

    .line 29
    :catchall_0
    move-exception v0

    .line 30
    goto :goto_0
.end method


# virtual methods
.method public final a()V
    .locals 5

    .line 1
    sget-object v0, Litb;->a:Lxhg;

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
    const/16 v1, 0x6e

    .line 10
    .line 11
    const-string v2, "KeyboardActiveSessionStreamManager.java"

    .line 12
    .line 13
    const-string v3, "com/google/android/apps/inputmethod/libs/nga/impl/service/KeyboardActiveSessionStreamManager"

    .line 14
    .line 15
    const-string v4, "closeStream"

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
    const-string v1, "Closing stream. [SDG]"

    .line 24
    .line 25
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 26
    .line 27
    .line 28
    invoke-direct {p0}, Litb;->g()V

    .line 29
    .line 30
    .line 31
    return-void
.end method

.method public final declared-synchronized b(Lesx;)V
    .locals 9

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Litb;->g:Lj$/util/Optional;

    .line 3
    .line 4
    invoke-virtual {v0}, Lj$/util/Optional;->isPresent()Z

    .line 5
    .line 6
    .line 7
    move-result v1

    .line 8
    const/4 v2, 0x1

    .line 9
    if-ne v2, v1, :cond_0

    .line 10
    .line 11
    invoke-virtual {v0}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    const/4 v1, 0x0

    .line 16
    invoke-interface {v0, v1}, Lycb;->cancel(Z)Z

    .line 17
    .line 18
    .line 19
    :cond_0
    sget-object v0, Lkyo;->a:Lkyo;

    .line 20
    .line 21
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 22
    .line 23
    .line 24
    move-result-object v0

    .line 25
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtimeNanos()J

    .line 26
    .line 27
    .line 28
    move-result-wide v3

    .line 29
    const-wide/32 v5, 0x3b9aca00

    .line 30
    .line 31
    .line 32
    div-long v7, v3, v5

    .line 33
    .line 34
    rem-long/2addr v3, v5

    .line 35
    long-to-int v1, v3

    .line 36
    invoke-static {v7, v8, v1}, Labai;->c(JI)Laawq;

    .line 37
    .line 38
    .line 39
    move-result-object v1

    .line 40
    invoke-virtual {v0}, Laawz;->O()V

    .line 41
    .line 42
    .line 43
    iget-object v3, v0, Laawz;->b:Laaxe;

    .line 44
    .line 45
    check-cast v3, Lkyo;

    .line 46
    .line 47
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 48
    .line 49
    .line 50
    iput-object v1, v3, Lkyo;->e:Laawq;

    .line 51
    .line 52
    iget v1, v3, Lkyo;->b:I

    .line 53
    .line 54
    or-int/2addr v1, v2

    .line 55
    iput v1, v3, Lkyo;->b:I

    .line 56
    .line 57
    sget-object v1, Lkyn;->a:Lkyn;

    .line 58
    .line 59
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 60
    .line 61
    .line 62
    move-result-object v1

    .line 63
    sget-object v3, Lkyj;->a:Lkyj;

    .line 64
    .line 65
    invoke-virtual {v3}, Laaxe;->n()Laawz;

    .line 66
    .line 67
    .line 68
    move-result-object v3

    .line 69
    invoke-virtual {v3}, Laawz;->O()V

    .line 70
    .line 71
    .line 72
    iget-object v4, v3, Laawz;->b:Laaxe;

    .line 73
    .line 74
    check-cast v4, Lkyj;

    .line 75
    .line 76
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 77
    .line 78
    .line 79
    iput-object p1, v4, Lkyj;->c:Lesx;

    .line 80
    .line 81
    iget p1, v4, Lkyj;->b:I

    .line 82
    .line 83
    or-int/2addr p1, v2

    .line 84
    iput p1, v4, Lkyj;->b:I

    .line 85
    .line 86
    invoke-virtual {v1}, Laawz;->O()V

    .line 87
    .line 88
    .line 89
    iget-object p1, v1, Laawz;->b:Laaxe;

    .line 90
    .line 91
    check-cast p1, Lkyn;

    .line 92
    .line 93
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    .line 94
    .line 95
    .line 96
    move-result-object v3

    .line 97
    check-cast v3, Lkyj;

    .line 98
    .line 99
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 100
    .line 101
    .line 102
    iput-object v3, p1, Lkyn;->c:Ljava/lang/Object;

    .line 103
    .line 104
    iput v2, p1, Lkyn;->b:I

    .line 105
    .line 106
    invoke-virtual {v0}, Laawz;->O()V

    .line 107
    .line 108
    .line 109
    iget-object p1, v0, Laawz;->b:Laaxe;

    .line 110
    .line 111
    check-cast p1, Lkyo;

    .line 112
    .line 113
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 114
    .line 115
    .line 116
    move-result-object v1

    .line 117
    check-cast v1, Lkyn;

    .line 118
    .line 119
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 120
    .line 121
    .line 122
    iput-object v1, p1, Lkyo;->d:Ljava/lang/Object;

    .line 123
    .line 124
    iput v2, p1, Lkyo;->c:I

    .line 125
    .line 126
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 127
    .line 128
    .line 129
    move-result-object p1

    .line 130
    check-cast p1, Lkyo;

    .line 131
    .line 132
    invoke-virtual {p0, p1}, Litb;->e(Lkyo;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 133
    .line 134
    .line 135
    monitor-exit p0

    .line 136
    return-void

    .line 137
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 138
    throw p1

    .line 139
    :catchall_0
    move-exception p1

    .line 140
    goto :goto_0
.end method

.method public final c(ZLkyd;)V
    .locals 3

    .line 1
    iput-boolean p1, p0, Litb;->c:Z

    .line 2
    .line 3
    iput-object p2, p0, Litb;->d:Lkyd;

    .line 4
    .line 5
    invoke-static {}, Lkii;->i()Laawz;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    sget-object v1, Lkye;->a:Lkye;

    .line 10
    .line 11
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 12
    .line 13
    .line 14
    move-result-object v1

    .line 15
    invoke-virtual {v1}, Laawz;->O()V

    .line 16
    .line 17
    .line 18
    iget-object v2, v1, Laawz;->b:Laaxe;

    .line 19
    .line 20
    check-cast v2, Lkye;

    .line 21
    .line 22
    iput-boolean p1, v2, Lkye;->b:Z

    .line 23
    .line 24
    invoke-virtual {v1}, Laawz;->O()V

    .line 25
    .line 26
    .line 27
    iget-object p1, v1, Laawz;->b:Laaxe;

    .line 28
    .line 29
    check-cast p1, Lkye;

    .line 30
    .line 31
    invoke-virtual {p2}, Lkyd;->a()I

    .line 32
    .line 33
    .line 34
    move-result p2

    .line 35
    iput p2, p1, Lkye;->c:I

    .line 36
    .line 37
    invoke-virtual {v0}, Laawz;->O()V

    .line 38
    .line 39
    .line 40
    iget-object p1, v0, Laawz;->b:Laaxe;

    .line 41
    .line 42
    check-cast p1, Lkyo;

    .line 43
    .line 44
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 45
    .line 46
    .line 47
    move-result-object p2

    .line 48
    check-cast p2, Lkye;

    .line 49
    .line 50
    sget-object v1, Lkyo;->a:Lkyo;

    .line 51
    .line 52
    invoke-static {p2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 53
    .line 54
    .line 55
    iput-object p2, p1, Lkyo;->d:Ljava/lang/Object;

    .line 56
    .line 57
    const/4 p2, 0x4

    .line 58
    iput p2, p1, Lkyo;->c:I

    .line 59
    .line 60
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 61
    .line 62
    .line 63
    move-result-object p1

    .line 64
    check-cast p1, Lkyo;

    .line 65
    .line 66
    invoke-virtual {p0, p1}, Litb;->e(Lkyo;)V

    .line 67
    .line 68
    .line 69
    return-void
.end method

.method public final declared-synchronized d()V
    .locals 7

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    sget-object v0, Lkyo;->a:Lkyo;

    .line 3
    .line 4
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtimeNanos()J

    .line 9
    .line 10
    .line 11
    move-result-wide v1

    .line 12
    const-wide/32 v3, 0x3b9aca00

    .line 13
    .line 14
    .line 15
    div-long v5, v1, v3

    .line 16
    .line 17
    rem-long/2addr v1, v3

    .line 18
    long-to-int v1, v1

    .line 19
    invoke-static {v5, v6, v1}, Labai;->c(JI)Laawq;

    .line 20
    .line 21
    .line 22
    move-result-object v1

    .line 23
    invoke-virtual {v0}, Laawz;->O()V

    .line 24
    .line 25
    .line 26
    iget-object v2, v0, Laawz;->b:Laaxe;

    .line 27
    .line 28
    check-cast v2, Lkyo;

    .line 29
    .line 30
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 31
    .line 32
    .line 33
    iput-object v1, v2, Lkyo;->e:Laawq;

    .line 34
    .line 35
    iget v1, v2, Lkyo;->b:I

    .line 36
    .line 37
    const/4 v3, 0x1

    .line 38
    or-int/2addr v1, v3

    .line 39
    iput v1, v2, Lkyo;->b:I

    .line 40
    .line 41
    sget-object v1, Lkyn;->a:Lkyn;

    .line 42
    .line 43
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 44
    .line 45
    .line 46
    move-result-object v1

    .line 47
    sget-object v2, Laawr;->a:Laawr;

    .line 48
    .line 49
    invoke-virtual {v1}, Laawz;->O()V

    .line 50
    .line 51
    .line 52
    iget-object v4, v1, Laawz;->b:Laaxe;

    .line 53
    .line 54
    check-cast v4, Lkyn;

    .line 55
    .line 56
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 57
    .line 58
    .line 59
    iput-object v2, v4, Lkyn;->c:Ljava/lang/Object;

    .line 60
    .line 61
    const/4 v2, 0x2

    .line 62
    iput v2, v4, Lkyn;->b:I

    .line 63
    .line 64
    invoke-virtual {v0}, Laawz;->O()V

    .line 65
    .line 66
    .line 67
    iget-object v2, v0, Laawz;->b:Laaxe;

    .line 68
    .line 69
    check-cast v2, Lkyo;

    .line 70
    .line 71
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 72
    .line 73
    .line 74
    move-result-object v1

    .line 75
    check-cast v1, Lkyn;

    .line 76
    .line 77
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 78
    .line 79
    .line 80
    iput-object v1, v2, Lkyo;->d:Ljava/lang/Object;

    .line 81
    .line 82
    iput v3, v2, Lkyo;->c:I

    .line 83
    .line 84
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 85
    .line 86
    .line 87
    move-result-object v0

    .line 88
    check-cast v0, Lkyo;

    .line 89
    .line 90
    invoke-virtual {p0, v0}, Litb;->e(Lkyo;)V

    .line 91
    .line 92
    .line 93
    iget-object v0, p0, Litb;->g:Lj$/util/Optional;

    .line 94
    .line 95
    invoke-virtual {v0}, Lj$/util/Optional;->isPresent()Z

    .line 96
    .line 97
    .line 98
    move-result v1

    .line 99
    if-ne v3, v1, :cond_0

    .line 100
    .line 101
    invoke-virtual {v0}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 102
    .line 103
    .line 104
    move-result-object v0

    .line 105
    const/4 v1, 0x0

    .line 106
    invoke-interface {v0, v1}, Lycb;->cancel(Z)Z

    .line 107
    .line 108
    .line 109
    :cond_0
    new-instance v0, Llxi;

    .line 110
    .line 111
    invoke-direct {v0, p0, v3}, Llxi;-><init>(Ljava/lang/Object;I)V

    .line 112
    .line 113
    .line 114
    iget-object v1, p0, Litb;->i:Ljava/util/concurrent/ScheduledExecutorService;

    .line 115
    .line 116
    sget-object v2, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 117
    .line 118
    const-wide/16 v3, 0x3e8

    .line 119
    .line 120
    invoke-static {v0, v3, v4, v2, v1}, Lxku;->ak(Lyag;JLjava/util/concurrent/TimeUnit;Ljava/util/concurrent/ScheduledExecutorService;)Lycb;

    .line 121
    .line 122
    .line 123
    move-result-object v0

    .line 124
    invoke-static {v0}, Lj$/util/Optional;->of(Ljava/lang/Object;)Lj$/util/Optional;

    .line 125
    .line 126
    .line 127
    move-result-object v0

    .line 128
    iput-object v0, p0, Litb;->g:Lj$/util/Optional;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 129
    .line 130
    monitor-exit p0

    .line 131
    return-void

    .line 132
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 133
    throw v0

    .line 134
    :catchall_0
    move-exception v0

    .line 135
    goto :goto_0
.end method

.method public final e(Lkyo;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Litb;->f()Litr;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-virtual {p0, p1}, Litr;->c(Ljava/lang/Object;)V

    .line 6
    .line 7
    .line 8
    return-void
.end method
