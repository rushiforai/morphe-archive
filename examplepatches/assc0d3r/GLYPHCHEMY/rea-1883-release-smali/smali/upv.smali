.class public final Lupv;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Lupx;

.field public final b:Lupw;

.field public c:J


# direct methods
.method public constructor <init>(Lupx;Lupw;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    const-wide/16 v0, 0x0

    .line 5
    .line 6
    iput-wide v0, p0, Lupv;->c:J

    .line 7
    .line 8
    iput-object p1, p0, Lupv;->a:Lupx;

    .line 9
    .line 10
    iput-object p2, p0, Lupv;->b:Lupw;

    .line 11
    .line 12
    return-void
.end method


# virtual methods
.method public final a(Lukl;Ljava/lang/Object;)V
    .locals 5

    .line 1
    sget-object v0, Lujt;->a:Lxin;

    .line 2
    .line 3
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Lxij;

    .line 8
    .line 9
    const/16 v1, 0xae

    .line 10
    .line 11
    const-string v2, "DownloadJob.java"

    .line 12
    .line 13
    const-string v3, "com/google/android/libraries/micore/superpacks/scheduling/DownloadJob"

    .line 14
    .line 15
    const-string v4, "finishJob"

    .line 16
    .line 17
    invoke-interface {v0, v3, v4, v1, v2}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    check-cast v0, Lxij;

    .line 22
    .line 23
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 24
    .line 25
    .line 26
    move-result-wide v1

    .line 27
    iget-wide v3, p0, Lupv;->c:J

    .line 28
    .line 29
    sub-long/2addr v1, v3

    .line 30
    const-string v3, "<==== Finishing job %s, %d ms. elapsed since start"

    .line 31
    .line 32
    invoke-interface {v0, v3, p1, v1, v2}, Lxij;->H(Ljava/lang/String;Ljava/lang/Object;J)V

    .line 33
    .line 34
    .line 35
    sget-object v0, Lujr;->a:Lujr;

    .line 36
    .line 37
    const-string v1, "scheduling"

    .line 38
    .line 39
    invoke-virtual {v0, v1}, Lujr;->b(Ljava/lang/String;)Lujm;

    .line 40
    .line 41
    .line 42
    move-result-object v0

    .line 43
    invoke-virtual {p1}, Lukl;->toString()Ljava/lang/String;

    .line 44
    .line 45
    .line 46
    move-result-object p1

    .line 47
    const/4 v1, 0x0

    .line 48
    new-array v1, v1, [Ljava/lang/Object;

    .line 49
    .line 50
    const-string v2, "jf"

    .line 51
    .line 52
    invoke-interface {v0, p1, v2, v1}, Lujm;->b(Ljava/lang/String;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 53
    .line 54
    .line 55
    iget-object p0, p0, Lupv;->b:Lupw;

    .line 56
    .line 57
    invoke-interface {p0, p2}, Lupw;->a(Ljava/lang/Object;)V

    .line 58
    .line 59
    .line 60
    return-void
.end method

.method final b(Lukl;ZLjava/lang/Object;)V
    .locals 9

    .line 1
    sget-object v0, Lujt;->a:Lxin;

    .line 2
    .line 3
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Lxij;

    .line 8
    .line 9
    const/16 v1, 0x33

    .line 10
    .line 11
    const-string v2, "DownloadJob.java"

    .line 12
    .line 13
    const-string v3, "com/google/android/libraries/micore/superpacks/scheduling/DownloadJob"

    .line 14
    .line 15
    const-string v4, "onStartJob"

    .line 16
    .line 17
    invoke-interface {v0, v3, v4, v1, v2}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    check-cast v0, Lxij;

    .line 22
    .line 23
    const-string v1, "====> Starting job %s"

    .line 24
    .line 25
    invoke-interface {v0, v1, p1}, Lxij;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 26
    .line 27
    .line 28
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 29
    .line 30
    .line 31
    move-result-wide v0

    .line 32
    iput-wide v0, p0, Lupv;->c:J

    .line 33
    .line 34
    sget-object v0, Lujr;->a:Lujr;

    .line 35
    .line 36
    const-string v1, "scheduling"

    .line 37
    .line 38
    invoke-virtual {v0, v1}, Lujr;->b(Ljava/lang/String;)Lujm;

    .line 39
    .line 40
    .line 41
    move-result-object v2

    .line 42
    invoke-virtual {p1}, Lukl;->toString()Ljava/lang/String;

    .line 43
    .line 44
    .line 45
    move-result-object v3

    .line 46
    const/4 v4, 0x0

    .line 47
    new-array v5, v4, [Ljava/lang/Object;

    .line 48
    .line 49
    const-string v6, "scheduled"

    .line 50
    .line 51
    invoke-interface {v2, v3, v6, v5}, Lujm;->b(Ljava/lang/String;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 52
    .line 53
    .line 54
    invoke-virtual {v0, v1}, Lujr;->b(Ljava/lang/String;)Lujm;

    .line 55
    .line 56
    .line 57
    move-result-object v0

    .line 58
    invoke-virtual {p1}, Lukl;->toString()Ljava/lang/String;

    .line 59
    .line 60
    .line 61
    move-result-object v1

    .line 62
    const-string v2, "job"

    .line 63
    .line 64
    new-array v3, v4, [Ljava/lang/Object;

    .line 65
    .line 66
    invoke-interface {v0, v1, v2, v3}, Lujm;->a(Ljava/lang/String;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 67
    .line 68
    .line 69
    new-instance v0, Lupu;

    .line 70
    .line 71
    iget-object v7, p0, Lupv;->a:Lupx;

    .line 72
    .line 73
    iget-object v5, v7, Lupx;->a:Lurb;

    .line 74
    .line 75
    iget-object v6, v7, Lupx;->e:Lucj;

    .line 76
    .line 77
    move-object v1, p0

    .line 78
    move-object v2, p1

    .line 79
    move v3, p2

    .line 80
    move-object v4, p3

    .line 81
    invoke-direct/range {v0 .. v6}, Lupu;-><init>(Lupv;Lukl;ZLjava/lang/Object;Lurb;Lucj;)V

    .line 82
    .line 83
    .line 84
    move v8, v3

    .line 85
    move-object v3, v2

    .line 86
    move v2, v8

    .line 87
    iget-object p0, v7, Lupx;->c:Lycf;

    .line 88
    .line 89
    invoke-interface {p0, v0}, Lycf;->hW(Ljava/util/concurrent/Callable;)Lycb;

    .line 90
    .line 91
    .line 92
    move-result-object p1

    .line 93
    new-instance v0, Luae;

    .line 94
    .line 95
    const/4 v5, 0x2

    .line 96
    invoke-direct/range {v0 .. v5}, Luae;-><init>(Lupv;ZLukl;Ljava/lang/Object;I)V

    .line 97
    .line 98
    .line 99
    sget p2, Lxzi;->d:I

    .line 100
    .line 101
    new-instance p2, Lxzg;

    .line 102
    .line 103
    const-class p3, Ljava/lang/Throwable;

    .line 104
    .line 105
    invoke-direct {p2, p1, p3, v0}, Lxzg;-><init>(Lycb;Ljava/lang/Class;Lyah;)V

    .line 106
    .line 107
    .line 108
    invoke-static {p0, p2}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 109
    .line 110
    .line 111
    move-result-object p3

    .line 112
    invoke-interface {p1, p2, p3}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 113
    .line 114
    .line 115
    new-instance v0, Luib;

    .line 116
    .line 117
    invoke-direct/range {v0 .. v5}, Luib;-><init>(Lupv;ZLukl;Ljava/lang/Object;I)V

    .line 118
    .line 119
    .line 120
    invoke-static {p2, v0, p0}, Lvki;->H(Lycb;Ljava/util/concurrent/Callable;Ljava/util/concurrent/Executor;)Lycb;

    .line 121
    .line 122
    .line 123
    return-void
.end method

.method final c(Lukl;)V
    .locals 7

    .line 1
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 2
    .line 3
    .line 4
    move-result-wide v0

    .line 5
    iget-wide v2, p0, Lupv;->c:J

    .line 6
    .line 7
    sub-long/2addr v0, v2

    .line 8
    sget-object v2, Lujt;->a:Lxin;

    .line 9
    .line 10
    invoke-virtual {v2}, Lxgw;->b()Lxhu;

    .line 11
    .line 12
    .line 13
    move-result-object v2

    .line 14
    check-cast v2, Lxij;

    .line 15
    .line 16
    const/16 v3, 0x87

    .line 17
    .line 18
    const-string v4, "DownloadJob.java"

    .line 19
    .line 20
    const-string v5, "com/google/android/libraries/micore/superpacks/scheduling/DownloadJob"

    .line 21
    .line 22
    const-string v6, "onStopJob"

    .line 23
    .line 24
    invoke-interface {v2, v5, v6, v3, v4}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 25
    .line 26
    .line 27
    move-result-object v2

    .line 28
    check-cast v2, Lxij;

    .line 29
    .line 30
    const-string v3, "<<<<< Stopping job %s, %d ms. elapsed since start"

    .line 31
    .line 32
    invoke-interface {v2, v3, p1, v0, v1}, Lxij;->H(Ljava/lang/String;Ljava/lang/Object;J)V

    .line 33
    .line 34
    .line 35
    sget-object v2, Lujr;->a:Lujr;

    .line 36
    .line 37
    const-string v3, "scheduling"

    .line 38
    .line 39
    invoke-virtual {v2, v3}, Lujr;->b(Ljava/lang/String;)Lujm;

    .line 40
    .line 41
    .line 42
    move-result-object v2

    .line 43
    const/4 v3, 0x2

    .line 44
    invoke-interface {v2, v3}, Lujm;->f(I)V

    .line 45
    .line 46
    .line 47
    invoke-virtual {p1}, Lukl;->toString()Ljava/lang/String;

    .line 48
    .line 49
    .line 50
    move-result-object v3

    .line 51
    invoke-static {v0, v1}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 52
    .line 53
    .line 54
    move-result-object v0

    .line 55
    const/4 v1, 0x1

    .line 56
    new-array v1, v1, [Ljava/lang/Object;

    .line 57
    .line 58
    const/4 v4, 0x0

    .line 59
    aput-object v0, v1, v4

    .line 60
    .line 61
    const-string v0, "je"

    .line 62
    .line 63
    invoke-interface {v2, v3, v0, v1}, Lujm;->c(Ljava/lang/String;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 64
    .line 65
    .line 66
    new-instance v0, Lryv;

    .line 67
    .line 68
    const/16 v1, 0x9

    .line 69
    .line 70
    invoke-direct {v0, p1, v1}, Lryv;-><init>(Ljava/lang/Object;I)V

    .line 71
    .line 72
    .line 73
    iget-object p0, p0, Lupv;->a:Lupx;

    .line 74
    .line 75
    iget-object p0, p0, Lupx;->c:Lycf;

    .line 76
    .line 77
    invoke-interface {p0, v0}, Lycf;->hW(Ljava/util/concurrent/Callable;)Lycb;

    .line 78
    .line 79
    .line 80
    return-void
.end method
