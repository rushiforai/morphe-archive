.class public final Lvn;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Labc;


# instance fields
.field final synthetic a:Lvp;


# direct methods
.method public constructor <init>(Lvp;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lvn;->a:Lvp;

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final synthetic a(Labd;)V
    .locals 0

    .line 1
    const-string p0, "request"

    .line 2
    .line 3
    invoke-static {p1, p0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final synthetic b(Labf;JII)V
    .locals 0

    .line 1
    const-string p0, "requestMetadata"

    .line 2
    .line 3
    invoke-static {p1, p0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final synthetic c(Labf;I)V
    .locals 0

    .line 1
    const-string p0, "requestMetadata"

    .line 2
    .line 3
    invoke-static {p1, p0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final synthetic d(Labf;JLaad;)V
    .locals 0

    .line 1
    const-string p0, "requestMetadata"

    .line 2
    .line 3
    invoke-static {p1, p0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final synthetic e(Labf;JLabe;)V
    .locals 0

    .line 1
    const-string p0, "requestMetadata"

    .line 2
    .line 3
    invoke-static {p1, p0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final synthetic f(Labf;JLaae;)V
    .locals 0

    .line 1
    const-string p0, "requestMetadata"

    .line 2
    .line 3
    invoke-static {p1, p0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final synthetic g(Labf;JJ)V
    .locals 0

    .line 1
    const-string p0, "requestMetadata"

    .line 2
    .line 3
    invoke-static {p1, p0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final synthetic h(Labf;)V
    .locals 0

    .line 1
    const-string p0, "requestMetadata"

    .line 2
    .line 3
    invoke-static {p1, p0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final synthetic i(Labf;J)V
    .locals 0

    .line 1
    const-string p0, "requestMetadata"

    .line 2
    .line 3
    invoke-static {p1, p0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final synthetic j(Labf;)V
    .locals 0

    .line 1
    const-string p0, "requestMetadata"

    .line 2
    .line 3
    invoke-static {p1, p0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final synthetic k(Labf;)V
    .locals 0

    .line 1
    const-string p0, "requestMetadata"

    .line 2
    .line 3
    invoke-static {p1, p0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final synthetic l(Labf;JJ)V
    .locals 0

    .line 1
    const-string p0, "requestMetadata"

    .line 2
    .line 3
    invoke-static {p1, p0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final m(Labf;JLaad;)V
    .locals 2

    .line 1
    const-string p2, "requestMetadata"

    .line 2
    .line 3
    invoke-static {p1, p2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    sget p2, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 7
    .line 8
    const/16 p3, 0x23

    .line 9
    .line 10
    if-lt p2, p3, :cond_4

    .line 11
    .line 12
    iget-object p2, p0, Lvn;->a:Lvp;

    .line 13
    .line 14
    iget-object p3, p2, Lvp;->c:Lwu;

    .line 15
    .line 16
    if-eqz p3, :cond_4

    .line 17
    .line 18
    iget-boolean p3, p2, Lvp;->d:Z

    .line 19
    .line 20
    if-eqz p3, :cond_4

    .line 21
    .line 22
    iget-boolean p3, p2, Lvp;->e:Z

    .line 23
    .line 24
    if-nez p3, :cond_4

    .line 25
    .line 26
    sget-object p3, Landroid/hardware/camera2/CaptureRequest;->CONTROL_AE_MODE:Landroid/hardware/camera2/CaptureRequest$Key;

    .line 27
    .line 28
    const-string v0, "CONTROL_AE_MODE"

    .line 29
    .line 30
    invoke-static {p3, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 31
    .line 32
    .line 33
    invoke-interface {p1, p3}, Labf;->c(Landroid/hardware/camera2/CaptureRequest$Key;)Ljava/lang/Object;

    .line 34
    .line 35
    .line 36
    move-result-object p1

    .line 37
    check-cast p1, Ljava/lang/Integer;

    .line 38
    .line 39
    if-eqz p1, :cond_4

    .line 40
    .line 41
    invoke-virtual {p1}, Ljava/lang/Integer;->intValue()I

    .line 42
    .line 43
    .line 44
    move-result p1

    .line 45
    const/4 p3, 0x6

    .line 46
    if-ne p1, p3, :cond_4

    .line 47
    .line 48
    check-cast p4, Lacd;

    .line 49
    .line 50
    iget-object p1, p4, Lacd;->a:Lace;

    .line 51
    .line 52
    sget-object p4, Landroid/hardware/camera2/CaptureResult;->CONTROL_AE_MODE:Landroid/hardware/camera2/CaptureResult$Key;

    .line 53
    .line 54
    const-string v0, "CONTROL_AE_MODE"

    .line 55
    .line 56
    invoke-static {p4, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 57
    .line 58
    .line 59
    invoke-interface {p1, p4}, Laae;->b(Landroid/hardware/camera2/CaptureResult$Key;)Ljava/lang/Object;

    .line 60
    .line 61
    .line 62
    move-result-object p4

    .line 63
    check-cast p4, Ljava/lang/Integer;

    .line 64
    .line 65
    const/4 v0, 0x1

    .line 66
    const/4 v1, 0x0

    .line 67
    if-eqz p4, :cond_0

    .line 68
    .line 69
    invoke-virtual {p4}, Ljava/lang/Integer;->intValue()I

    .line 70
    .line 71
    .line 72
    move-result p4

    .line 73
    if-eq p4, p3, :cond_0

    .line 74
    .line 75
    const/4 p1, -0x1

    .line 76
    goto :goto_0

    .line 77
    :cond_0
    invoke-static {}, Lmr$$ExternalSyntheticApiModelOutline1;->m()Landroid/hardware/camera2/CaptureResult$Key;

    .line 78
    .line 79
    .line 80
    move-result-object p3

    .line 81
    const-string p4, "CONTROL_LOW_LIGHT_BOOST_STATE"

    .line 82
    .line 83
    invoke-static {p3, p4}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 84
    .line 85
    .line 86
    invoke-interface {p1, p3}, Laae;->b(Landroid/hardware/camera2/CaptureResult$Key;)Ljava/lang/Object;

    .line 87
    .line 88
    .line 89
    move-result-object p1

    .line 90
    check-cast p1, Ljava/lang/Integer;

    .line 91
    .line 92
    if-eqz p1, :cond_4

    .line 93
    .line 94
    invoke-virtual {p1}, Ljava/lang/Integer;->intValue()I

    .line 95
    .line 96
    .line 97
    move-result p1

    .line 98
    if-ne p1, v0, :cond_1

    .line 99
    .line 100
    move p1, v0

    .line 101
    goto :goto_0

    .line 102
    :cond_1
    move p1, v1

    .line 103
    :goto_0
    iget-object p3, p2, Lvp;->h:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 104
    .line 105
    invoke-virtual {p3}, Ljava/util/concurrent/atomic/AtomicInteger;->get()I

    .line 106
    .line 107
    .line 108
    move-result p3

    .line 109
    if-eq p3, p1, :cond_4

    .line 110
    .line 111
    iget-object p3, p2, Lvp;->b:Ljava/lang/Object;

    .line 112
    .line 113
    monitor-enter p3

    .line 114
    :try_start_0
    iget-object p4, p2, Lvp;->c:Lwu;

    .line 115
    .line 116
    if-eqz p4, :cond_2

    .line 117
    .line 118
    iget-boolean p4, p2, Lvp;->d:Z

    .line 119
    .line 120
    if-eqz p4, :cond_2

    .line 121
    .line 122
    iget-boolean p4, p2, Lvp;->e:Z

    .line 123
    .line 124
    if-nez p4, :cond_2

    .line 125
    .line 126
    invoke-virtual {p2, p1}, Lvp;->g(I)Z

    .line 127
    .line 128
    .line 129
    move-result p1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 130
    if-nez p1, :cond_3

    .line 131
    .line 132
    :cond_2
    move v0, v1

    .line 133
    :cond_3
    monitor-exit p3

    .line 134
    if-eqz v0, :cond_4

    .line 135
    .line 136
    iget-object p0, p0, Lvn;->a:Lvp;

    .line 137
    .line 138
    invoke-virtual {p0}, Lvp;->f()V

    .line 139
    .line 140
    .line 141
    goto :goto_1

    .line 142
    :catchall_0
    move-exception p0

    .line 143
    monitor-exit p3

    .line 144
    throw p0

    .line 145
    :cond_4
    :goto_1
    return-void
.end method

.method public final synthetic n(Labf;)V
    .locals 0

    .line 1
    const-string p0, "requestMetadata"

    .line 2
    .line 3
    invoke-static {p1, p0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method
