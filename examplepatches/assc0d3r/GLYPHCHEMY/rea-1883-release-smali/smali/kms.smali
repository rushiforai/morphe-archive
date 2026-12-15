.class public final Lkms;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lqpl;


# instance fields
.field private final synthetic $cid:I

.field final synthetic a:Ljava/lang/Object;

.field private b:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Limc;I)V
    .locals 0

    .line 17
    iput p2, p0, Lkms;->$cid:I

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Lkms;->a:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 18
    sget-object p1, Lxed;->a:Lwyx;

    iput-object p1, p0, Lkms;->b:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Lkme;I)V
    .locals 0

    .line 1
    iput p2, p0, Lkms;->$cid:I

    .line 2
    .line 3
    iput-object p1, p0, Lkms;->a:Ljava/lang/Object;

    .line 4
    .line 5
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 6
    .line 7
    .line 8
    new-instance p1, Lkmt;

    .line 9
    .line 10
    const/4 p2, 0x0

    .line 11
    invoke-direct {p1, p2}, Lkmt;-><init>(Z)V

    .line 12
    .line 13
    .line 14
    iput-object p1, p0, Lkms;->b:Ljava/lang/Object;

    .line 15
    .line 16
    return-void
.end method


# virtual methods
.method public final synthetic ei(Ljava/lang/Class;)V
    .locals 0

    .line 1
    iget p0, p0, Lkms;->$cid:I

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    const-string p0, "MozcCandidateListVisualMetricNotification$Listener.onClear"

    .line 6
    .line 7
    invoke-static {p0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 8
    .line 9
    .line 10
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 11
    .line 12
    .line 13
    goto :goto_0

    .line 14
    :cond_0
    const-string p0, "UndoStripNotification$Listener.onClear"

    .line 15
    .line 16
    invoke-static {p0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 17
    .line 18
    .line 19
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 20
    .line 21
    .line 22
    :goto_0
    return-void
.end method

.method public final synthetic ej(Lqph;)V
    .locals 4

    .line 1
    iget v0, p0, Lkms;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_2

    .line 4
    .line 5
    const-string v0, "MozcCandidateListVisualMetricNotification$Listener.onReceive"

    .line 6
    .line 7
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 8
    .line 9
    .line 10
    :try_start_0
    check-cast p1, Lilz;

    .line 11
    .line 12
    iget-object p1, p1, Lilz;->a:Lwyx;

    .line 13
    .line 14
    invoke-virtual {p1}, Lwyx;->isEmpty()Z

    .line 15
    .line 16
    .line 17
    move-result v0

    .line 18
    if-nez v0, :cond_1

    .line 19
    .line 20
    iget-object v0, p0, Lkms;->b:Ljava/lang/Object;

    .line 21
    .line 22
    check-cast v0, Lwyx;

    .line 23
    .line 24
    invoke-virtual {v0}, Lwyx;->isEmpty()Z

    .line 25
    .line 26
    .line 27
    move-result v0

    .line 28
    if-nez v0, :cond_0

    .line 29
    .line 30
    move-object v0, p1

    .line 31
    check-cast v0, Lxed;

    .line 32
    .line 33
    iget v0, v0, Lxed;->d:I

    .line 34
    .line 35
    iget-object v1, p0, Lkms;->b:Ljava/lang/Object;

    .line 36
    .line 37
    check-cast v1, Lxed;

    .line 38
    .line 39
    iget v1, v1, Lxed;->d:I

    .line 40
    .line 41
    if-lt v0, v1, :cond_0

    .line 42
    .line 43
    const/4 v0, 0x0

    .line 44
    invoke-virtual {p1, v0, v1}, Lwyx;->c(II)Lwyx;

    .line 45
    .line 46
    .line 47
    move-result-object v0

    .line 48
    iget-object v1, p0, Lkms;->b:Ljava/lang/Object;

    .line 49
    .line 50
    invoke-static {v0, v1}, Lwcs;->ae(Ljava/util/List;Ljava/lang/Object;)Z

    .line 51
    .line 52
    .line 53
    move-result v0

    .line 54
    if-nez v0, :cond_1

    .line 55
    .line 56
    :cond_0
    iget-object v0, p0, Lkms;->a:Ljava/lang/Object;

    .line 57
    .line 58
    move-object v1, v0

    .line 59
    check-cast v1, Limc;

    .line 60
    .line 61
    iget-object v1, v1, Limc;->h:Lmph;

    .line 62
    .line 63
    if-eqz v1, :cond_1

    .line 64
    .line 65
    monitor-enter v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 66
    :try_start_1
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 67
    .line 68
    .line 69
    move-result-object v1

    .line 70
    invoke-virtual {v1}, Lj$/time/Instant;->toEpochMilli()J

    .line 71
    .line 72
    .line 73
    move-result-wide v1

    .line 74
    move-object v3, v0

    .line 75
    check-cast v3, Limc;

    .line 76
    .line 77
    iput-wide v1, v3, Limc;->c:J

    .line 78
    .line 79
    monitor-exit v0

    .line 80
    goto :goto_1

    .line 81
    :goto_0
    monitor-exit v0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 82
    :try_start_2
    throw p0

    .line 83
    :catchall_0
    move-exception p0

    .line 84
    goto :goto_0

    .line 85
    :cond_1
    :goto_1
    iput-object p1, p0, Lkms;->b:Ljava/lang/Object;
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 86
    .line 87
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 88
    .line 89
    .line 90
    goto :goto_3

    .line 91
    :catchall_1
    move-exception p0

    .line 92
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 93
    .line 94
    .line 95
    throw p0

    .line 96
    :cond_2
    const-string v0, "UndoStripNotification$Listener.onReceive"

    .line 97
    .line 98
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 99
    .line 100
    .line 101
    :try_start_3
    check-cast p1, Lkmt;

    .line 102
    .line 103
    iget-object v0, p0, Lkms;->b:Ljava/lang/Object;

    .line 104
    .line 105
    invoke-static {v0, p1}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 106
    .line 107
    .line 108
    move-result v0

    .line 109
    if-nez v0, :cond_4

    .line 110
    .line 111
    iget-boolean v0, p1, Lkmt;->a:Z

    .line 112
    .line 113
    iget-object v1, p0, Lkms;->a:Ljava/lang/Object;

    .line 114
    .line 115
    if-eqz v0, :cond_3

    .line 116
    .line 117
    check-cast v1, Lmvt;

    .line 118
    .line 119
    invoke-virtual {v1}, Lmvt;->u()V

    .line 120
    .line 121
    .line 122
    goto :goto_2

    .line 123
    :cond_3
    check-cast v1, Lmvt;

    .line 124
    .line 125
    invoke-virtual {v1}, Lmvt;->t()V

    .line 126
    .line 127
    .line 128
    :goto_2
    iput-object p1, p0, Lkms;->b:Ljava/lang/Object;
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_2

    .line 129
    .line 130
    :cond_4
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 131
    .line 132
    .line 133
    :goto_3
    return-void

    .line 134
    :catchall_2
    move-exception p0

    .line 135
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 136
    .line 137
    .line 138
    throw p0
.end method
