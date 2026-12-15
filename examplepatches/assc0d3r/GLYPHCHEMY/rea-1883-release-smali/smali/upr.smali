.class public final Lupr;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public a:Lumg;

.field public b:Lukl;

.field public c:Lupm;

.field private final d:Luof;

.field private e:Lycb;


# direct methods
.method public constructor <init>(Lumg;Luof;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lupr;->a:Lumg;

    .line 5
    .line 6
    invoke-static {p1}, Luqz;->a(Lumg;)Lukl;

    .line 7
    .line 8
    .line 9
    move-result-object p1

    .line 10
    iput-object p1, p0, Lupr;->b:Lukl;

    .line 11
    .line 12
    iput-object p2, p0, Lupr;->d:Luof;

    .line 13
    .line 14
    sget-object p1, Lupm;->a:Lupm;

    .line 15
    .line 16
    iput-object p1, p0, Lupr;->c:Lupm;

    .line 17
    .line 18
    return-void
.end method


# virtual methods
.method final a()Z
    .locals 0

    .line 1
    iget-object p0, p0, Lupr;->e:Lycb;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    const/4 p0, 0x1

    .line 6
    goto :goto_0

    .line 7
    :cond_0
    const/4 p0, 0x0

    .line 8
    :goto_0
    return p0
.end method

.method public final b(Lupm;Lucg;)V
    .locals 7

    .line 1
    const-string v0, "ActiveDownloads.java"

    .line 2
    .line 3
    invoke-virtual {p0}, Lupr;->a()Z

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    if-nez v1, :cond_1

    .line 8
    .line 9
    const/4 v1, 0x1

    .line 10
    :try_start_0
    sget-object v2, Lujt;->a:Lxin;

    .line 11
    .line 12
    invoke-virtual {v2}, Lxgw;->b()Lxhu;

    .line 13
    .line 14
    .line 15
    move-result-object v2

    .line 16
    check-cast v2, Lxij;

    .line 17
    .line 18
    const-string v3, "com/google/android/libraries/micore/superpacks/scheduling/ActiveDownloads$DownloadContext"

    .line 19
    .line 20
    const-string v4, "pause"

    .line 21
    .line 22
    const/16 v5, 0x10c

    .line 23
    .line 24
    invoke-interface {v2, v3, v4, v5, v0}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 25
    .line 26
    .line 27
    move-result-object v2

    .line 28
    check-cast v2, Lxij;

    .line 29
    .line 30
    const-string v3, "Pausing download %s, reason: %s"

    .line 31
    .line 32
    iget-object v4, p0, Lupr;->a:Lumg;

    .line 33
    .line 34
    invoke-virtual {v4}, Lumg;->f()Lukd;

    .line 35
    .line 36
    .line 37
    move-result-object v4

    .line 38
    invoke-virtual {v4, v1}, Lukd;->e(Z)Ljava/lang/String;

    .line 39
    .line 40
    .line 41
    move-result-object v4

    .line 42
    invoke-virtual {p1}, Lupm;->name()Ljava/lang/String;

    .line 43
    .line 44
    .line 45
    move-result-object v5

    .line 46
    invoke-interface {v2, v3, v4, v5}, Lxij;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 47
    .line 48
    .line 49
    iget-object v2, p0, Lupr;->a:Lumg;

    .line 50
    .line 51
    invoke-virtual {v2}, Lumg;->l()Ljava/lang/String;

    .line 52
    .line 53
    .line 54
    move-result-object v2

    .line 55
    invoke-static {v2}, Lukd;->d(Ljava/lang/String;)Lukd;

    .line 56
    .line 57
    .line 58
    move-result-object v2

    .line 59
    iget-object v3, p0, Lupr;->d:Luof;

    .line 60
    .line 61
    monitor-enter v3
    :try_end_0
    .catch Ljava/lang/IllegalStateException; {:try_start_0 .. :try_end_0} :catch_0

    .line 62
    :try_start_1
    iget-object v4, v3, Luof;->d:Ljava/util/Map;

    .line 63
    .line 64
    invoke-interface {v4, v2}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 65
    .line 66
    .line 67
    move-result-object v4

    .line 68
    check-cast v4, Luoe;

    .line 69
    .line 70
    if-eqz v4, :cond_0

    .line 71
    .line 72
    invoke-virtual {v4}, Luoe;->a()Ljava/lang/String;

    .line 73
    .line 74
    .line 75
    move-result-object v4

    .line 76
    goto :goto_0

    .line 77
    :cond_0
    const/4 v4, 0x0

    .line 78
    :goto_0
    monitor-exit v3
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 79
    :try_start_2
    new-instance v5, Luil;

    .line 80
    .line 81
    const/4 v6, 0x3

    .line 82
    invoke-direct {v5, p0, v4, p1, v6}, Luil;-><init>(Ljava/lang/Object;Ljava/lang/String;Ljava/lang/Object;I)V

    .line 83
    .line 84
    .line 85
    invoke-virtual {p2, v5}, Lucg;->r(Luen;)V

    .line 86
    .line 87
    .line 88
    iput-object p1, p0, Lupr;->c:Lupm;

    .line 89
    .line 90
    invoke-virtual {v3, v2}, Luof;->b(Lukd;)Lycb;

    .line 91
    .line 92
    .line 93
    move-result-object p1

    .line 94
    iput-object p1, p0, Lupr;->e:Lycb;
    :try_end_2
    .catch Ljava/lang/IllegalStateException; {:try_start_2 .. :try_end_2} :catch_0

    .line 95
    .line 96
    goto :goto_2

    .line 97
    :goto_1
    :try_start_3
    monitor-exit v3
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 98
    :try_start_4
    throw p1
    :try_end_4
    .catch Ljava/lang/IllegalStateException; {:try_start_4 .. :try_end_4} :catch_0

    .line 99
    :catchall_0
    move-exception p1

    .line 100
    goto :goto_1

    .line 101
    :catch_0
    move-exception p1

    .line 102
    sget-object p2, Lujt;->a:Lxin;

    .line 103
    .line 104
    invoke-virtual {p2}, Lxgw;->c()Lxhu;

    .line 105
    .line 106
    .line 107
    move-result-object p2

    .line 108
    check-cast p2, Lxij;

    .line 109
    .line 110
    invoke-interface {p2, p1}, Lxij;->i(Ljava/lang/Throwable;)Lxhu;

    .line 111
    .line 112
    .line 113
    move-result-object p1

    .line 114
    check-cast p1, Lxij;

    .line 115
    .line 116
    const-string p2, "com/google/android/libraries/micore/superpacks/scheduling/ActiveDownloads$DownloadContext"

    .line 117
    .line 118
    const-string v2, "pause"

    .line 119
    .line 120
    const/16 v3, 0x124

    .line 121
    .line 122
    invoke-interface {p1, p2, v2, v3, v0}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 123
    .line 124
    .line 125
    move-result-object p1

    .line 126
    check-cast p1, Lxij;

    .line 127
    .line 128
    iget-object p0, p0, Lupr;->a:Lumg;

    .line 129
    .line 130
    invoke-virtual {p0}, Lumg;->f()Lukd;

    .line 131
    .line 132
    .line 133
    move-result-object p0

    .line 134
    invoke-virtual {p0, v1}, Lukd;->e(Z)Ljava/lang/String;

    .line 135
    .line 136
    .line 137
    move-result-object p0

    .line 138
    const-string p2, "Failed to parse download %s for canceling"

    .line 139
    .line 140
    invoke-interface {p1, p2, p0}, Lxij;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 141
    .line 142
    .line 143
    :cond_1
    :goto_2
    return-void
.end method

.method public final toString()Ljava/lang/String;
    .locals 3

    .line 1
    iget-object v0, p0, Lupr;->a:Lumg;

    .line 2
    .line 3
    invoke-virtual {v0}, Lumg;->l()Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    iget-object p0, p0, Lupr;->b:Lukl;

    .line 8
    .line 9
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    new-instance v1, Ljava/lang/StringBuilder;

    .line 14
    .line 15
    const-string v2, "{"

    .line 16
    .line 17
    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 18
    .line 19
    .line 20
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 21
    .line 22
    .line 23
    const-string v0, ", "

    .line 24
    .line 25
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 26
    .line 27
    .line 28
    invoke-virtual {v1, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 29
    .line 30
    .line 31
    const/16 p0, 0x7d

    .line 32
    .line 33
    invoke-virtual {v1, p0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 34
    .line 35
    .line 36
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 37
    .line 38
    .line 39
    move-result-object p0

    .line 40
    return-object p0
.end method
