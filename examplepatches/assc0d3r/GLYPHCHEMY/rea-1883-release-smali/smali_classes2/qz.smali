.class public final Lqz;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Labc;


# instance fields
.field public final a:Ljava/lang/Object;

.field public final b:Ljava/lang/Object;

.field public c:Lsx;

.field public d:Lri;

.field public e:Lri;

.field private f:J


# direct methods
.method public constructor <init>()V
    .locals 1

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
    iput-object v0, p0, Lqz;->a:Ljava/lang/Object;

    .line 10
    .line 11
    new-instance v0, Ljava/lang/Object;

    .line 12
    .line 13
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 14
    .line 15
    .line 16
    iput-object v0, p0, Lqz;->b:Ljava/lang/Object;

    .line 17
    .line 18
    new-instance v0, Lsx;

    .line 19
    .line 20
    invoke-direct {v0}, Lsx;-><init>()V

    .line 21
    .line 22
    .line 23
    iput-object v0, p0, Lqz;->c:Lsx;

    .line 24
    .line 25
    return-void
.end method

.method public static final p(Ladby;Ljava/lang/String;)V
    .locals 1

    .line 1
    new-instance v0, Lakk;

    .line 2
    .line 3
    invoke-direct {v0, p1}, Lakk;-><init>(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-virtual {p0, v0}, Ladby;->c(Ljava/lang/Throwable;)Z

    .line 7
    .line 8
    .line 9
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

.method public final d(Labf;JLaad;)V
    .locals 4

    .line 1
    const-string p2, "requestMetadata"

    .line 2
    .line 3
    invoke-static {p1, p2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-object p2, p0, Lqz;->b:Ljava/lang/Object;

    .line 7
    .line 8
    monitor-enter p2

    .line 9
    :try_start_0
    iget-object p3, p0, Lqz;->d:Lri;

    .line 10
    .line 11
    if-eqz p3, :cond_0

    .line 12
    .line 13
    iget-wide v0, p3, Lri;->a:J

    .line 14
    .line 15
    iget-object p3, p3, Lri;->b:Ladby;

    .line 16
    .line 17
    invoke-static {v0, v1}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 18
    .line 19
    .line 20
    move-result-object p4

    .line 21
    const-string v0, "<this>"

    .line 22
    .line 23
    const-string v1, "Camera2CameraControl.tag"

    .line 24
    .line 25
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 26
    .line 27
    .line 28
    sget-object v0, Lwl;->a:Laka;

    .line 29
    .line 30
    sget-object v2, Latg;->a:Latg;

    .line 31
    .line 32
    const-string v3, "emptyBundle(...)"

    .line 33
    .line 34
    invoke-static {v2, v3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 35
    .line 36
    .line 37
    invoke-interface {p1, v0, v2}, Labf;->e(Laka;Ljava/lang/Object;)Ljava/lang/Object;

    .line 38
    .line 39
    .line 40
    move-result-object p1

    .line 41
    check-cast p1, Latg;

    .line 42
    .line 43
    invoke-virtual {p1, v1}, Latg;->a(Ljava/lang/String;)Ljava/lang/Object;

    .line 44
    .line 45
    .line 46
    move-result-object p1

    .line 47
    invoke-static {p1, p4}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 48
    .line 49
    .line 50
    move-result p1

    .line 51
    if-eqz p1, :cond_0

    .line 52
    .line 53
    const/4 p1, 0x0

    .line 54
    invoke-virtual {p3, p1}, Ladef;->S(Ljava/lang/Object;)Z

    .line 55
    .line 56
    .line 57
    iput-object p1, p0, Lqz;->d:Lri;

    .line 58
    .line 59
    iget-object p3, p0, Lqz;->e:Lri;

    .line 60
    .line 61
    if-eqz p3, :cond_0

    .line 62
    .line 63
    iget-object p3, p3, Lri;->b:Ladby;

    .line 64
    .line 65
    invoke-virtual {p3, p1}, Ladef;->S(Ljava/lang/Object;)Z

    .line 66
    .line 67
    .line 68
    iput-object p1, p0, Lqz;->e:Lri;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 69
    .line 70
    :cond_0
    monitor-exit p2

    .line 71
    return-void

    .line 72
    :catchall_0
    move-exception p0

    .line 73
    monitor-exit p2

    .line 74
    throw p0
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

.method public final synthetic m(Labf;JLaad;)V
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

.method public final o(Lwu;Z)Ladco;
    .locals 7

    .line 1
    new-instance v0, Ladby;

    .line 2
    .line 3
    invoke-direct {v0}, Ladby;-><init>()V

    .line 4
    .line 5
    .line 6
    iget-object v1, p0, Lqz;->a:Ljava/lang/Object;

    .line 7
    .line 8
    monitor-enter v1

    .line 9
    :try_start_0
    iget-object v2, p0, Lqz;->c:Lsx;

    .line 10
    .line 11
    invoke-virtual {v2}, Lsx;->a()Lsy;

    .line 12
    .line 13
    .line 14
    move-result-object v2
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 15
    monitor-exit v1

    .line 16
    iget-object v1, p0, Lqz;->b:Ljava/lang/Object;

    .line 17
    .line 18
    monitor-enter v1

    .line 19
    :try_start_1
    iget-wide v3, p0, Lqz;->f:J

    .line 20
    .line 21
    const-wide/16 v5, 0x1

    .line 22
    .line 23
    add-long/2addr v5, v3

    .line 24
    iput-wide v5, p0, Lqz;->f:J

    .line 25
    .line 26
    if-eqz p1, :cond_2

    .line 27
    .line 28
    iget-object v5, p0, Lqz;->d:Lri;

    .line 29
    .line 30
    if-eqz p2, :cond_0

    .line 31
    .line 32
    if-eqz v5, :cond_1

    .line 33
    .line 34
    iget-object p2, v5, Lri;->b:Ladby;

    .line 35
    .line 36
    const-string v5, "Camera2CameraControl was updated with new options."

    .line 37
    .line 38
    invoke-static {p2, v5}, Lqz;->p(Ladby;Ljava/lang/String;)V

    .line 39
    .line 40
    .line 41
    goto :goto_0

    .line 42
    :cond_0
    if-eqz v5, :cond_1

    .line 43
    .line 44
    iget-object p2, v5, Lri;->b:Ladby;

    .line 45
    .line 46
    invoke-static {v0, p2}, Ljz;->G(Ladco;Ladby;)V

    .line 47
    .line 48
    .line 49
    :cond_1
    :goto_0
    new-instance p2, Lri;

    .line 50
    .line 51
    invoke-direct {p2, v3, v4, v0}, Lri;-><init>(JLadby;)V

    .line 52
    .line 53
    .line 54
    iput-object p2, p0, Lqz;->d:Lri;

    .line 55
    .line 56
    const-string p2, "Camera2CameraControl.tag"

    .line 57
    .line 58
    invoke-static {v3, v4}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 59
    .line 60
    .line 61
    move-result-object v3

    .line 62
    new-instance v4, Lactk;

    .line 63
    .line 64
    invoke-direct {v4, p2, v3}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 65
    .line 66
    .line 67
    invoke-static {v4}, Lzws;->Z(Lactk;)Ljava/util/Map;

    .line 68
    .line 69
    .line 70
    move-result-object p2

    .line 71
    invoke-static {p0}, Lzws;->S(Ljava/lang/Object;)Ljava/util/Set;

    .line 72
    .line 73
    .line 74
    move-result-object p0

    .line 75
    invoke-interface {p1, v2, p2, p0}, Lwu;->g(Laqz;Ljava/util/Map;Ljava/util/Set;)Ladco;

    .line 76
    .line 77
    .line 78
    goto :goto_1

    .line 79
    :cond_2
    iget-object p1, p0, Lqz;->e:Lri;

    .line 80
    .line 81
    if-eqz p1, :cond_3

    .line 82
    .line 83
    iget-object p1, p1, Lri;->b:Ladby;

    .line 84
    .line 85
    const-string p2, "Camera2CameraControl was updated with new options."

    .line 86
    .line 87
    invoke-static {p1, p2}, Lqz;->p(Ladby;Ljava/lang/String;)V

    .line 88
    .line 89
    .line 90
    :cond_3
    new-instance p1, Lri;

    .line 91
    .line 92
    invoke-direct {p1, v3, v4, v0}, Lri;-><init>(JLadby;)V

    .line 93
    .line 94
    .line 95
    iput-object p1, p0, Lqz;->e:Lri;
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 96
    .line 97
    :goto_1
    monitor-exit v1

    .line 98
    return-object v0

    .line 99
    :catchall_0
    move-exception p0

    .line 100
    monitor-exit v1

    .line 101
    throw p0

    .line 102
    :catchall_1
    move-exception p0

    .line 103
    monitor-exit v1

    .line 104
    throw p0
.end method
