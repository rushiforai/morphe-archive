.class public final synthetic Lmif;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lmid;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Lmif;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lmif;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a(Lmhz;)V
    .locals 6

    .line 1
    iget v0, p0, Lmif;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_6

    .line 4
    .line 5
    const/4 v1, 0x0

    .line 6
    const/4 v2, 0x2

    .line 7
    const/4 v3, 0x1

    .line 8
    if-eq v0, v3, :cond_4

    .line 9
    .line 10
    iget-object p0, p0, Lmif;->a:Ljava/lang/Object;

    .line 11
    .line 12
    if-eq v0, v2, :cond_2

    .line 13
    .line 14
    move-object v0, p0

    .line 15
    check-cast v0, Lmir;

    .line 16
    .line 17
    iget-object v0, v0, Lmir;->a:Ljava/lang/Object;

    .line 18
    .line 19
    monitor-enter v0

    .line 20
    :try_start_0
    check-cast p0, Lmir;

    .line 21
    .line 22
    iget-object p0, p0, Lmir;->b:Ljava/lang/ref/WeakReference;

    .line 23
    .line 24
    if-nez p0, :cond_0

    .line 25
    .line 26
    monitor-exit v0

    .line 27
    return-void

    .line 28
    :cond_0
    invoke-virtual {p0}, Ljava/lang/ref/WeakReference;->get()Ljava/lang/Object;

    .line 29
    .line 30
    .line 31
    move-result-object p0

    .line 32
    check-cast p0, Lmid;

    .line 33
    .line 34
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 35
    if-nez p0, :cond_1

    .line 36
    .line 37
    sget-object p0, Lmir;->c:Lueq;

    .line 38
    .line 39
    const-string p1, "Not forwarding timeSignal: listener has been garbage collected"

    .line 40
    .line 41
    new-array v0, v1, [Ljava/lang/Object;

    .line 42
    .line 43
    invoke-virtual {p0, p1, v0}, Lueq;->b(Ljava/lang/String;[Ljava/lang/Object;)V

    .line 44
    .line 45
    .line 46
    goto :goto_3

    .line 47
    :cond_1
    invoke-interface {p0, p1}, Lmid;->a(Lmhz;)V

    .line 48
    .line 49
    .line 50
    goto :goto_3

    .line 51
    :goto_0
    :try_start_1
    monitor-exit v0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 52
    throw p0

    .line 53
    :catchall_0
    move-exception p0

    .line 54
    goto :goto_0

    .line 55
    :cond_2
    move-object v0, p0

    .line 56
    check-cast v0, Lmio;

    .line 57
    .line 58
    iget-object v4, v0, Lmio;->b:Ljava/lang/Object;

    .line 59
    .line 60
    monitor-enter v4

    .line 61
    :try_start_2
    check-cast p0, Lmio;

    .line 62
    .line 63
    iget-boolean p0, p0, Lmio;->c:Z

    .line 64
    .line 65
    if-eqz p0, :cond_3

    .line 66
    .line 67
    monitor-exit v4

    .line 68
    goto :goto_3

    .line 69
    :cond_3
    monitor-exit v4
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 70
    new-instance p0, Lmik;

    .line 71
    .line 72
    invoke-direct {p0, p1}, Lmik;-><init>(Lmhz;)V

    .line 73
    .line 74
    .line 75
    iget-object p1, v0, Lmio;->a:Lmhn;

    .line 76
    .line 77
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 78
    .line 79
    .line 80
    move-result-object p1

    .line 81
    check-cast p1, Lmhn;

    .line 82
    .line 83
    invoke-virtual {p1, p0}, Lmic;->f(Ljava/lang/Object;)V

    .line 84
    .line 85
    .line 86
    goto :goto_3

    .line 87
    :goto_1
    :try_start_3
    monitor-exit v4
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 88
    throw p0

    .line 89
    :catchall_1
    move-exception p0

    .line 90
    goto :goto_1

    .line 91
    :cond_4
    iget-object p0, p0, Lmif;->a:Ljava/lang/Object;

    .line 92
    .line 93
    move-object v0, p0

    .line 94
    check-cast v0, Lmht;

    .line 95
    .line 96
    iget-object v4, v0, Lmht;->c:Ljava/lang/Object;

    .line 97
    .line 98
    monitor-enter v4

    .line 99
    :try_start_4
    move-object v5, p0

    .line 100
    check-cast v5, Lmht;

    .line 101
    .line 102
    iget-boolean v5, v5, Lmht;->d:Z

    .line 103
    .line 104
    if-eqz v5, :cond_5

    .line 105
    .line 106
    sget-object v0, Lmht;->e:Lueq;

    .line 107
    .line 108
    const-string v5, "%s: Discarding timeSignal=%s, instance is disposed()"

    .line 109
    .line 110
    check-cast p0, Lmht;

    .line 111
    .line 112
    iget-object p0, p0, Lmht;->a:Ljava/lang/String;

    .line 113
    .line 114
    new-array v2, v2, [Ljava/lang/Object;

    .line 115
    .line 116
    aput-object p0, v2, v1

    .line 117
    .line 118
    aput-object p1, v2, v3

    .line 119
    .line 120
    invoke-virtual {v0, v5, v2}, Lueq;->b(Ljava/lang/String;[Ljava/lang/Object;)V

    .line 121
    .line 122
    .line 123
    monitor-exit v4

    .line 124
    goto :goto_3

    .line 125
    :cond_5
    monitor-exit v4
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_2

    .line 126
    sget-object p0, Lmht;->e:Lueq;

    .line 127
    .line 128
    iget-object v4, v0, Lmht;->a:Ljava/lang/String;

    .line 129
    .line 130
    new-array v2, v2, [Ljava/lang/Object;

    .line 131
    .line 132
    aput-object v4, v2, v1

    .line 133
    .line 134
    aput-object p1, v2, v3

    .line 135
    .line 136
    const-string v1, "%s: Notifying listener about timeSignal=%s"

    .line 137
    .line 138
    invoke-virtual {p0, v1, v2}, Lueq;->b(Ljava/lang/String;[Ljava/lang/Object;)V

    .line 139
    .line 140
    .line 141
    iget-object p0, v0, Lmht;->b:Lmhx;

    .line 142
    .line 143
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 144
    .line 145
    .line 146
    move-result-object p0

    .line 147
    check-cast p0, Lmhx;

    .line 148
    .line 149
    invoke-virtual {p0, p1}, Lmic;->f(Ljava/lang/Object;)V

    .line 150
    .line 151
    .line 152
    goto :goto_3

    .line 153
    :goto_2
    :try_start_5
    monitor-exit v4
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_2

    .line 154
    throw p0

    .line 155
    :catchall_2
    move-exception p0

    .line 156
    goto :goto_2

    .line 157
    :cond_6
    iget-object p0, p0, Lmif;->a:Ljava/lang/Object;

    .line 158
    .line 159
    check-cast p0, Lmic;

    .line 160
    .line 161
    invoke-virtual {p0, p1}, Lmic;->f(Ljava/lang/Object;)V

    .line 162
    .line 163
    .line 164
    :goto_3
    return-void
.end method
