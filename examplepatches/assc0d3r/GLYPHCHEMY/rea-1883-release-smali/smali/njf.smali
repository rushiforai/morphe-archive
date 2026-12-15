.class final Lnjf;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lybn;


# instance fields
.field final synthetic a:Ljava/lang/String;

.field final synthetic b:Lycb;

.field final synthetic c:J

.field final synthetic d:Lnjj;


# direct methods
.method public constructor <init>(Lnjj;Ljava/lang/String;Lycb;J)V
    .locals 0

    .line 1
    iput-object p2, p0, Lnjf;->a:Ljava/lang/String;

    .line 2
    .line 3
    iput-object p3, p0, Lnjf;->b:Lycb;

    .line 4
    .line 5
    iput-wide p4, p0, Lnjf;->c:J

    .line 6
    .line 7
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    iput-object p1, p0, Lnjf;->d:Lnjj;

    .line 11
    .line 12
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 13
    .line 14
    .line 15
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Throwable;)V
    .locals 5

    .line 1
    iget-object v0, p0, Lnjf;->d:Lnjj;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    iget-object v1, v0, Lnjj;->d:Ljava/util/Map;

    .line 5
    .line 6
    iget-object v2, p0, Lnjf;->a:Ljava/lang/String;

    .line 7
    .line 8
    iget-object v3, p0, Lnjf;->b:Lycb;

    .line 9
    .line 10
    invoke-static {v1, v2, v3}, Lj$/util/Map$-EL;->remove(Ljava/util/Map;Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 11
    .line 12
    .line 13
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 14
    instance-of v0, p1, Ljava/util/concurrent/CancellationException;

    .line 15
    .line 16
    const-string v1, "MemoryFileCache.java"

    .line 17
    .line 18
    iget-object v2, p0, Lnjf;->d:Lnjj;

    .line 19
    .line 20
    if-eqz v0, :cond_0

    .line 21
    .line 22
    iget-object p1, v2, Lnjj;->g:Lxin;

    .line 23
    .line 24
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 25
    .line 26
    .line 27
    move-result-object p1

    .line 28
    check-cast p1, Lxij;

    .line 29
    .line 30
    const-string v0, "com/google/android/libraries/inputmethod/cache/MemoryFileCache$2"

    .line 31
    .line 32
    const-string v3, "onFailure"

    .line 33
    .line 34
    const/16 v4, 0x119

    .line 35
    .line 36
    invoke-interface {p1, v0, v3, v4, v1}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 37
    .line 38
    .line 39
    move-result-object p1

    .line 40
    check-cast p1, Lxij;

    .line 41
    .line 42
    iget-object p0, p0, Lnjf;->a:Ljava/lang/String;

    .line 43
    .line 44
    const-string v0, "Load data from cache for key: %s has been cancelled"

    .line 45
    .line 46
    invoke-interface {p1, v0, p0}, Lxij;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 47
    .line 48
    .line 49
    const-string p0, "Cancel"

    .line 50
    .line 51
    invoke-virtual {v2, p0}, Lnjj;->g(Ljava/lang/String;)V

    .line 52
    .line 53
    .line 54
    goto :goto_0

    .line 55
    :cond_0
    iget-object v0, v2, Lnjj;->g:Lxin;

    .line 56
    .line 57
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 58
    .line 59
    .line 60
    move-result-object v0

    .line 61
    check-cast v0, Lxij;

    .line 62
    .line 63
    invoke-interface {v0, p1}, Lxij;->i(Ljava/lang/Throwable;)Lxhu;

    .line 64
    .line 65
    .line 66
    move-result-object p1

    .line 67
    check-cast p1, Lxij;

    .line 68
    .line 69
    const-string v0, "com/google/android/libraries/inputmethod/cache/MemoryFileCache$2"

    .line 70
    .line 71
    const-string v3, "onFailure"

    .line 72
    .line 73
    const/16 v4, 0x11c

    .line 74
    .line 75
    invoke-interface {p1, v0, v3, v4, v1}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 76
    .line 77
    .line 78
    move-result-object p1

    .line 79
    check-cast p1, Lxij;

    .line 80
    .line 81
    iget-object p0, p0, Lnjf;->a:Ljava/lang/String;

    .line 82
    .line 83
    const-string v0, "Failed to load data from cache for key: %s"

    .line 84
    .line 85
    invoke-interface {p1, v0, p0}, Lxij;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 86
    .line 87
    .line 88
    const-string p0, "Failure"

    .line 89
    .line 90
    invoke-virtual {v2, p0}, Lnjj;->g(Ljava/lang/String;)V

    .line 91
    .line 92
    .line 93
    :goto_0
    return-void

    .line 94
    :goto_1
    :try_start_1
    monitor-exit v0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 95
    throw p0

    .line 96
    :catchall_0
    move-exception p0

    .line 97
    goto :goto_1
.end method

.method public final b(Ljava/lang/Object;)V
    .locals 4

    .line 1
    iget-object v0, p0, Lnjf;->d:Lnjj;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    iget-object v1, v0, Lnjj;->d:Ljava/util/Map;

    .line 5
    .line 6
    iget-object v2, p0, Lnjf;->a:Ljava/lang/String;

    .line 7
    .line 8
    iget-object v3, p0, Lnjf;->b:Lycb;

    .line 9
    .line 10
    invoke-static {v1, v2, v3}, Lj$/util/Map$-EL;->remove(Ljava/util/Map;Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 11
    .line 12
    .line 13
    if-eqz p1, :cond_0

    .line 14
    .line 15
    sget-object p1, Lnji;->e:Lnji;

    .line 16
    .line 17
    iget-wide v1, p0, Lnjf;->c:J

    .line 18
    .line 19
    invoke-virtual {v0, p1, v1, v2}, Lnjj;->i(Lnji;J)V

    .line 20
    .line 21
    .line 22
    const-string p0, "Success"

    .line 23
    .line 24
    invoke-virtual {v0, p0}, Lnjj;->g(Ljava/lang/String;)V

    .line 25
    .line 26
    .line 27
    :cond_0
    monitor-exit v0

    .line 28
    return-void

    .line 29
    :goto_0
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 30
    throw p0

    .line 31
    :catchall_0
    move-exception p0

    .line 32
    goto :goto_0
.end method
