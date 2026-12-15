.class public final Lhaj;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ldwk;


# instance fields
.field public final a:Landroid/content/Context;

.field public b:Lorm;

.field public c:Ldwk;

.field public d:Z

.field private final e:Landroid/net/Uri;

.field private final f:Lwsj;

.field private final g:Lycf;


# direct methods
.method public constructor <init>(Landroid/content/Context;Landroid/net/Uri;Lwsj;Lycf;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lhaj;->a:Landroid/content/Context;

    .line 5
    .line 6
    iput-object p2, p0, Lhaj;->e:Landroid/net/Uri;

    .line 7
    .line 8
    iput-object p3, p0, Lhaj;->f:Lwsj;

    .line 9
    .line 10
    iput-object p4, p0, Lhaj;->g:Lycf;

    .line 11
    .line 12
    return-void
.end method


# virtual methods
.method public final a()Ljava/lang/Class;
    .locals 0

    .line 1
    const-class p0, Ljava/nio/ByteBuffer;

    .line 2
    .line 3
    return-object p0
.end method

.method public final b(Ljava/lang/Throwable;Ldwj;)V
    .locals 1

    .line 1
    monitor-enter p0

    .line 2
    const/4 v0, 0x0

    .line 3
    :try_start_0
    iput-object v0, p0, Lhaj;->b:Lorm;

    .line 4
    .line 5
    monitor-exit p0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 6
    instance-of p0, p1, Ljava/lang/Exception;

    .line 7
    .line 8
    if-eqz p0, :cond_0

    .line 9
    .line 10
    check-cast p1, Ljava/lang/Exception;

    .line 11
    .line 12
    invoke-interface {p2, p1}, Ldwj;->e(Ljava/lang/Exception;)V

    .line 13
    .line 14
    .line 15
    goto :goto_0

    .line 16
    :cond_0
    new-instance p0, Ljava/lang/RuntimeException;

    .line 17
    .line 18
    invoke-direct {p0, p1}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/Throwable;)V

    .line 19
    .line 20
    .line 21
    invoke-interface {p2, p0}, Ldwj;->e(Ljava/lang/Exception;)V

    .line 22
    .line 23
    .line 24
    :goto_0
    return-void

    .line 25
    :goto_1
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 26
    throw p1

    .line 27
    :catchall_0
    move-exception p1

    .line 28
    goto :goto_1
.end method

.method public final d()V
    .locals 2

    .line 1
    monitor-enter p0

    .line 2
    const/4 v0, 0x0

    .line 3
    :try_start_0
    iput-object v0, p0, Lhaj;->b:Lorm;

    .line 4
    .line 5
    iget-object v1, p0, Lhaj;->c:Ldwk;

    .line 6
    .line 7
    iput-object v0, p0, Lhaj;->c:Ldwk;

    .line 8
    .line 9
    monitor-exit p0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 10
    if-eqz v1, :cond_0

    .line 11
    .line 12
    invoke-interface {v1}, Ldwk;->d()V

    .line 13
    .line 14
    .line 15
    :cond_0
    return-void

    .line 16
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 17
    throw v0

    .line 18
    :catchall_0
    move-exception v0

    .line 19
    goto :goto_0
.end method

.method public final eo()V
    .locals 2

    .line 1
    monitor-enter p0

    .line 2
    const/4 v0, 0x1

    .line 3
    :try_start_0
    iput-boolean v0, p0, Lhaj;->d:Z

    .line 4
    .line 5
    iget-object v0, p0, Lhaj;->b:Lorm;

    .line 6
    .line 7
    const/4 v1, 0x0

    .line 8
    iput-object v1, p0, Lhaj;->b:Lorm;

    .line 9
    .line 10
    iget-object v1, p0, Lhaj;->c:Ldwk;

    .line 11
    .line 12
    monitor-exit p0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 13
    if-eqz v0, :cond_0

    .line 14
    .line 15
    const/4 p0, 0x0

    .line 16
    invoke-virtual {v0, p0}, Lybk;->cancel(Z)Z

    .line 17
    .line 18
    .line 19
    :cond_0
    if-eqz v1, :cond_1

    .line 20
    .line 21
    invoke-interface {v1}, Ldwk;->eo()V

    .line 22
    .line 23
    .line 24
    :cond_1
    return-void

    .line 25
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 26
    throw v0

    .line 27
    :catchall_0
    move-exception v0

    .line 28
    goto :goto_0
.end method

.method public final f(Lduk;Ldwj;)V
    .locals 7

    .line 1
    invoke-static {}, Lskh;->a()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_2

    .line 6
    .line 7
    iget-object v0, p0, Lhaj;->e:Landroid/net/Uri;

    .line 8
    .line 9
    iget-object v1, p0, Lhaj;->f:Lwsj;

    .line 10
    .line 11
    invoke-static {v0}, Lhah;->r(Landroid/net/Uri;)Lhah;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    iget-object v2, v0, Lhah;->d:Ljava/lang/String;

    .line 16
    .line 17
    iget v0, v0, Lhah;->e:I

    .line 18
    .line 19
    invoke-interface {v1}, Lwsj;->get()Ljava/lang/Object;

    .line 20
    .line 21
    .line 22
    move-result-object v1

    .line 23
    new-instance v3, Lnvp;

    .line 24
    .line 25
    sget-object v4, Ljas;->y:Lomh;

    .line 26
    .line 27
    invoke-interface {v4}, Lomh;->g()Ljava/lang/Object;

    .line 28
    .line 29
    .line 30
    move-result-object v4

    .line 31
    check-cast v4, Ljava/lang/Double;

    .line 32
    .line 33
    invoke-virtual {v4}, Ljava/lang/Double;->floatValue()F

    .line 34
    .line 35
    .line 36
    move-result v4

    .line 37
    sget-object v5, Lnvs;->b:Lnvs;

    .line 38
    .line 39
    const/4 v6, 0x0

    .line 40
    invoke-direct {v3, v6, v0, v4, v5}, Lnvp;-><init>(IIFLnvs;)V

    .line 41
    .line 42
    .line 43
    invoke-interface {v1, v2, v3}, Lnvt;->b(Ljava/lang/String;Lnvp;)Lorm;

    .line 44
    .line 45
    .line 46
    move-result-object v0

    .line 47
    monitor-enter p0

    .line 48
    :try_start_0
    iget-boolean v1, p0, Lhaj;->d:Z

    .line 49
    .line 50
    if-nez v1, :cond_0

    .line 51
    .line 52
    iput-object v0, p0, Lhaj;->b:Lorm;

    .line 53
    .line 54
    :cond_0
    monitor-exit p0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 55
    if-eqz v1, :cond_1

    .line 56
    .line 57
    invoke-virtual {v0, v6}, Lybk;->cancel(Z)Z

    .line 58
    .line 59
    .line 60
    new-instance p0, Ljava/util/concurrent/CancellationException;

    .line 61
    .line 62
    const-string p1, "Glide request cancelled while starting Emoji Kitchen search"

    .line 63
    .line 64
    invoke-direct {p0, p1}, Ljava/util/concurrent/CancellationException;-><init>(Ljava/lang/String;)V

    .line 65
    .line 66
    .line 67
    invoke-interface {p2, p0}, Ldwj;->e(Ljava/lang/Exception;)V

    .line 68
    .line 69
    .line 70
    goto :goto_1

    .line 71
    :cond_1
    new-instance v1, Lorv;

    .line 72
    .line 73
    invoke-direct {v1}, Lorv;-><init>()V

    .line 74
    .line 75
    .line 76
    new-instance v2, Lgnr;

    .line 77
    .line 78
    const/4 v3, 0x2

    .line 79
    invoke-direct {v2, p0, p1, p2, v3}, Lgnr;-><init>(Lhaj;Lduk;Ldwj;I)V

    .line 80
    .line 81
    .line 82
    invoke-virtual {v1, v2}, Lorv;->d(Ljava/util/function/Consumer;)V

    .line 83
    .line 84
    .line 85
    new-instance p1, Lght;

    .line 86
    .line 87
    const/4 v2, 0x4

    .line 88
    invoke-direct {p1, p0, p2, v2}, Lght;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 89
    .line 90
    .line 91
    invoke-virtual {v1, p1}, Lorv;->c(Ljava/util/function/Consumer;)V

    .line 92
    .line 93
    .line 94
    new-instance p1, Lght;

    .line 95
    .line 96
    const/4 v2, 0x5

    .line 97
    invoke-direct {p1, p0, p2, v2}, Lght;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 98
    .line 99
    .line 100
    invoke-virtual {v1, p1}, Lorv;->b(Ljava/util/function/Consumer;)V

    .line 101
    .line 102
    .line 103
    iget-object p0, p0, Lhaj;->g:Lycf;

    .line 104
    .line 105
    iput-object p0, v1, Lorv;->a:Ljava/util/concurrent/Executor;

    .line 106
    .line 107
    invoke-virtual {v1}, Lorv;->a()Lorh;

    .line 108
    .line 109
    .line 110
    move-result-object p0

    .line 111
    invoke-virtual {v0, p0}, Lorm;->E(Lorh;)V

    .line 112
    .line 113
    .line 114
    goto :goto_1

    .line 115
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 116
    throw p1

    .line 117
    :catchall_0
    move-exception p1

    .line 118
    goto :goto_0

    .line 119
    :cond_2
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 120
    .line 121
    const-string p1, "User is locked"

    .line 122
    .line 123
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 124
    .line 125
    .line 126
    invoke-interface {p2, p0}, Ldwj;->e(Ljava/lang/Exception;)V

    .line 127
    .line 128
    .line 129
    :goto_1
    return-void
.end method

.method public final g()I
    .locals 0

    .line 1
    const/4 p0, 0x2

    .line 2
    return p0
.end method
