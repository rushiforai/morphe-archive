.class public final Lege;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lefz;
.implements Lefx;


# instance fields
.field public volatile a:Lefx;

.field public volatile b:Lefx;

.field private final c:Lefz;

.field private final d:Ljava/lang/Object;

.field private e:Lefy;

.field private f:Lefy;

.field private g:Z


# direct methods
.method public constructor <init>(Ljava/lang/Object;Lefz;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    sget-object v0, Lefy;->c:Lefy;

    .line 5
    .line 6
    iput-object v0, p0, Lege;->e:Lefy;

    .line 7
    .line 8
    iput-object v0, p0, Lege;->f:Lefy;

    .line 9
    .line 10
    iput-object p1, p0, Lege;->d:Ljava/lang/Object;

    .line 11
    .line 12
    iput-object p2, p0, Lege;->c:Lefz;

    .line 13
    .line 14
    return-void
.end method


# virtual methods
.method public final a()Lefz;
    .locals 2

    .line 1
    iget-object v0, p0, Lege;->d:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    iget-object v1, p0, Lege;->c:Lefz;

    .line 5
    .line 6
    if-eqz v1, :cond_0

    .line 7
    .line 8
    invoke-interface {v1}, Lefz;->a()Lefz;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    :cond_0
    monitor-exit v0

    .line 13
    return-object p0

    .line 14
    :goto_0
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 15
    throw p0

    .line 16
    :catchall_0
    move-exception p0

    .line 17
    goto :goto_0
.end method

.method public final b()V
    .locals 4

    .line 1
    iget-object v0, p0, Lege;->d:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    const/4 v1, 0x1

    .line 5
    :try_start_0
    iput-boolean v1, p0, Lege;->g:Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 6
    .line 7
    const/4 v1, 0x0

    .line 8
    :try_start_1
    iget-object v2, p0, Lege;->e:Lefy;

    .line 9
    .line 10
    sget-object v3, Lefy;->d:Lefy;

    .line 11
    .line 12
    if-eq v2, v3, :cond_0

    .line 13
    .line 14
    iget-object v2, p0, Lege;->f:Lefy;

    .line 15
    .line 16
    sget-object v3, Lefy;->a:Lefy;

    .line 17
    .line 18
    if-eq v2, v3, :cond_0

    .line 19
    .line 20
    iput-object v3, p0, Lege;->f:Lefy;

    .line 21
    .line 22
    iget-object v2, p0, Lege;->b:Lefx;

    .line 23
    .line 24
    invoke-interface {v2}, Lefx;->b()V

    .line 25
    .line 26
    .line 27
    :cond_0
    iget-boolean v2, p0, Lege;->g:Z

    .line 28
    .line 29
    if-eqz v2, :cond_1

    .line 30
    .line 31
    iget-object v2, p0, Lege;->e:Lefy;

    .line 32
    .line 33
    sget-object v3, Lefy;->a:Lefy;

    .line 34
    .line 35
    if-eq v2, v3, :cond_1

    .line 36
    .line 37
    iput-object v3, p0, Lege;->e:Lefy;

    .line 38
    .line 39
    iget-object v2, p0, Lege;->a:Lefx;

    .line 40
    .line 41
    invoke-interface {v2}, Lefx;->b()V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 42
    .line 43
    .line 44
    :cond_1
    :try_start_2
    iput-boolean v1, p0, Lege;->g:Z

    .line 45
    .line 46
    monitor-exit v0

    .line 47
    return-void

    .line 48
    :catchall_0
    move-exception v2

    .line 49
    iput-boolean v1, p0, Lege;->g:Z

    .line 50
    .line 51
    throw v2

    .line 52
    :goto_0
    monitor-exit v0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 53
    throw p0

    .line 54
    :catchall_1
    move-exception p0

    .line 55
    goto :goto_0
.end method

.method public final c()V
    .locals 2

    .line 1
    iget-object v0, p0, Lege;->d:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    const/4 v1, 0x0

    .line 5
    :try_start_0
    iput-boolean v1, p0, Lege;->g:Z

    .line 6
    .line 7
    sget-object v1, Lefy;->c:Lefy;

    .line 8
    .line 9
    iput-object v1, p0, Lege;->e:Lefy;

    .line 10
    .line 11
    iput-object v1, p0, Lege;->f:Lefy;

    .line 12
    .line 13
    iget-object v1, p0, Lege;->b:Lefx;

    .line 14
    .line 15
    invoke-interface {v1}, Lefx;->c()V

    .line 16
    .line 17
    .line 18
    iget-object p0, p0, Lege;->a:Lefx;

    .line 19
    .line 20
    invoke-interface {p0}, Lefx;->c()V

    .line 21
    .line 22
    .line 23
    monitor-exit v0

    .line 24
    return-void

    .line 25
    :goto_0
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 26
    throw p0

    .line 27
    :catchall_0
    move-exception p0

    .line 28
    goto :goto_0
.end method

.method public final d(Lefx;)V
    .locals 2

    .line 1
    iget-object v0, p0, Lege;->d:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    iget-object v1, p0, Lege;->a:Lefx;

    .line 5
    .line 6
    invoke-virtual {p1, v1}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 7
    .line 8
    .line 9
    move-result p1

    .line 10
    if-nez p1, :cond_0

    .line 11
    .line 12
    sget-object p1, Lefy;->e:Lefy;

    .line 13
    .line 14
    iput-object p1, p0, Lege;->f:Lefy;

    .line 15
    .line 16
    monitor-exit v0

    .line 17
    goto :goto_0

    .line 18
    :cond_0
    sget-object p1, Lefy;->e:Lefy;

    .line 19
    .line 20
    iput-object p1, p0, Lege;->e:Lefy;

    .line 21
    .line 22
    iget-object p1, p0, Lege;->c:Lefz;

    .line 23
    .line 24
    if-eqz p1, :cond_1

    .line 25
    .line 26
    invoke-interface {p1, p0}, Lefz;->d(Lefx;)V

    .line 27
    .line 28
    .line 29
    :cond_1
    monitor-exit v0

    .line 30
    :goto_0
    return-void

    .line 31
    :goto_1
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 32
    throw p0

    .line 33
    :catchall_0
    move-exception p0

    .line 34
    goto :goto_1
.end method

.method public final e(Lefx;)V
    .locals 2

    .line 1
    iget-object v0, p0, Lege;->d:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    iget-object v1, p0, Lege;->b:Lefx;

    .line 5
    .line 6
    invoke-virtual {p1, v1}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 7
    .line 8
    .line 9
    move-result p1

    .line 10
    if-eqz p1, :cond_0

    .line 11
    .line 12
    sget-object p1, Lefy;->d:Lefy;

    .line 13
    .line 14
    iput-object p1, p0, Lege;->f:Lefy;

    .line 15
    .line 16
    monitor-exit v0

    .line 17
    goto :goto_0

    .line 18
    :cond_0
    sget-object p1, Lefy;->d:Lefy;

    .line 19
    .line 20
    iput-object p1, p0, Lege;->e:Lefy;

    .line 21
    .line 22
    iget-object p1, p0, Lege;->c:Lefz;

    .line 23
    .line 24
    if-eqz p1, :cond_1

    .line 25
    .line 26
    invoke-interface {p1, p0}, Lefz;->e(Lefx;)V

    .line 27
    .line 28
    .line 29
    :cond_1
    iget-object p1, p0, Lege;->f:Lefy;

    .line 30
    .line 31
    iget-boolean p1, p1, Lefy;->f:Z

    .line 32
    .line 33
    if-nez p1, :cond_2

    .line 34
    .line 35
    iget-object p0, p0, Lege;->b:Lefx;

    .line 36
    .line 37
    invoke-interface {p0}, Lefx;->c()V

    .line 38
    .line 39
    .line 40
    :cond_2
    monitor-exit v0

    .line 41
    :goto_0
    return-void

    .line 42
    :goto_1
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 43
    throw p0

    .line 44
    :catchall_0
    move-exception p0

    .line 45
    goto :goto_1
.end method

.method public final f()V
    .locals 2

    .line 1
    iget-object v0, p0, Lege;->d:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    iget-object v1, p0, Lege;->f:Lefy;

    .line 5
    .line 6
    iget-boolean v1, v1, Lefy;->f:Z

    .line 7
    .line 8
    if-nez v1, :cond_0

    .line 9
    .line 10
    sget-object v1, Lefy;->b:Lefy;

    .line 11
    .line 12
    iput-object v1, p0, Lege;->f:Lefy;

    .line 13
    .line 14
    iget-object v1, p0, Lege;->b:Lefx;

    .line 15
    .line 16
    invoke-interface {v1}, Lefx;->f()V

    .line 17
    .line 18
    .line 19
    :cond_0
    iget-object v1, p0, Lege;->e:Lefy;

    .line 20
    .line 21
    iget-boolean v1, v1, Lefy;->f:Z

    .line 22
    .line 23
    if-nez v1, :cond_1

    .line 24
    .line 25
    sget-object v1, Lefy;->b:Lefy;

    .line 26
    .line 27
    iput-object v1, p0, Lege;->e:Lefy;

    .line 28
    .line 29
    iget-object p0, p0, Lege;->a:Lefx;

    .line 30
    .line 31
    invoke-interface {p0}, Lefx;->f()V

    .line 32
    .line 33
    .line 34
    :cond_1
    monitor-exit v0

    .line 35
    return-void

    .line 36
    :goto_0
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 37
    throw p0

    .line 38
    :catchall_0
    move-exception p0

    .line 39
    goto :goto_0
.end method

.method public final g(Lefx;)Z
    .locals 3

    .line 1
    iget-object v0, p0, Lege;->d:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    iget-object v1, p0, Lege;->c:Lefz;

    .line 5
    .line 6
    const/4 v2, 0x0

    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    invoke-interface {v1, p0}, Lefz;->g(Lefx;)Z

    .line 10
    .line 11
    .line 12
    move-result v1

    .line 13
    if-eqz v1, :cond_1

    .line 14
    .line 15
    :cond_0
    iget-object v1, p0, Lege;->a:Lefx;

    .line 16
    .line 17
    invoke-virtual {p1, v1}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 18
    .line 19
    .line 20
    move-result p1

    .line 21
    if-eqz p1, :cond_1

    .line 22
    .line 23
    iget-object p0, p0, Lege;->e:Lefy;

    .line 24
    .line 25
    sget-object p1, Lefy;->b:Lefy;

    .line 26
    .line 27
    if-eq p0, p1, :cond_1

    .line 28
    .line 29
    const/4 v2, 0x1

    .line 30
    :cond_1
    monitor-exit v0

    .line 31
    return v2

    .line 32
    :goto_0
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 33
    throw p0

    .line 34
    :catchall_0
    move-exception p0

    .line 35
    goto :goto_0
.end method

.method public final h(Lefx;)Z
    .locals 3

    .line 1
    iget-object v0, p0, Lege;->d:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    iget-object v1, p0, Lege;->c:Lefz;

    .line 5
    .line 6
    const/4 v2, 0x0

    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    invoke-interface {v1, p0}, Lefz;->h(Lefx;)Z

    .line 10
    .line 11
    .line 12
    move-result v1

    .line 13
    if-eqz v1, :cond_1

    .line 14
    .line 15
    :cond_0
    iget-object v1, p0, Lege;->a:Lefx;

    .line 16
    .line 17
    invoke-virtual {p1, v1}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 18
    .line 19
    .line 20
    move-result p1

    .line 21
    if-eqz p1, :cond_1

    .line 22
    .line 23
    invoke-virtual {p0}, Lege;->j()Z

    .line 24
    .line 25
    .line 26
    move-result p0

    .line 27
    if-nez p0, :cond_1

    .line 28
    .line 29
    const/4 v2, 0x1

    .line 30
    :cond_1
    monitor-exit v0

    .line 31
    return v2

    .line 32
    :goto_0
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 33
    throw p0

    .line 34
    :catchall_0
    move-exception p0

    .line 35
    goto :goto_0
.end method

.method public final i(Lefx;)Z
    .locals 3

    .line 1
    iget-object v0, p0, Lege;->d:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    iget-object v1, p0, Lege;->c:Lefz;

    .line 5
    .line 6
    const/4 v2, 0x0

    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    invoke-interface {v1, p0}, Lefz;->i(Lefx;)Z

    .line 10
    .line 11
    .line 12
    move-result v1

    .line 13
    if-eqz v1, :cond_2

    .line 14
    .line 15
    :cond_0
    iget-object v1, p0, Lege;->a:Lefx;

    .line 16
    .line 17
    invoke-virtual {p1, v1}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 18
    .line 19
    .line 20
    move-result p1

    .line 21
    const/4 v1, 0x1

    .line 22
    if-nez p1, :cond_1

    .line 23
    .line 24
    iget-object p0, p0, Lege;->e:Lefy;

    .line 25
    .line 26
    sget-object p1, Lefy;->d:Lefy;

    .line 27
    .line 28
    if-eq p0, p1, :cond_2

    .line 29
    .line 30
    :cond_1
    move v2, v1

    .line 31
    :cond_2
    monitor-exit v0

    .line 32
    return v2

    .line 33
    :goto_0
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 34
    throw p0

    .line 35
    :catchall_0
    move-exception p0

    .line 36
    goto :goto_0
.end method

.method public final j()Z
    .locals 3

    .line 1
    iget-object v0, p0, Lege;->d:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    iget-object v1, p0, Lege;->b:Lefx;

    .line 5
    .line 6
    invoke-interface {v1}, Lefx;->j()Z

    .line 7
    .line 8
    .line 9
    move-result v1

    .line 10
    const/4 v2, 0x1

    .line 11
    if-nez v1, :cond_0

    .line 12
    .line 13
    iget-object p0, p0, Lege;->a:Lefx;

    .line 14
    .line 15
    invoke-interface {p0}, Lefx;->j()Z

    .line 16
    .line 17
    .line 18
    move-result p0

    .line 19
    if-nez p0, :cond_0

    .line 20
    .line 21
    const/4 v2, 0x0

    .line 22
    :cond_0
    monitor-exit v0

    .line 23
    return v2

    .line 24
    :goto_0
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 25
    throw p0

    .line 26
    :catchall_0
    move-exception p0

    .line 27
    goto :goto_0
.end method

.method public final k()Z
    .locals 2

    .line 1
    iget-object v0, p0, Lege;->d:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    iget-object p0, p0, Lege;->e:Lefy;

    .line 5
    .line 6
    sget-object v1, Lefy;->c:Lefy;

    .line 7
    .line 8
    if-ne p0, v1, :cond_0

    .line 9
    .line 10
    const/4 p0, 0x1

    .line 11
    goto :goto_0

    .line 12
    :cond_0
    const/4 p0, 0x0

    .line 13
    :goto_0
    monitor-exit v0

    .line 14
    return p0

    .line 15
    :goto_1
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 16
    throw p0

    .line 17
    :catchall_0
    move-exception p0

    .line 18
    goto :goto_1
.end method

.method public final l()Z
    .locals 2

    .line 1
    iget-object v0, p0, Lege;->d:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    iget-object p0, p0, Lege;->e:Lefy;

    .line 5
    .line 6
    sget-object v1, Lefy;->d:Lefy;

    .line 7
    .line 8
    if-ne p0, v1, :cond_0

    .line 9
    .line 10
    const/4 p0, 0x1

    .line 11
    goto :goto_0

    .line 12
    :cond_0
    const/4 p0, 0x0

    .line 13
    :goto_0
    monitor-exit v0

    .line 14
    return p0

    .line 15
    :goto_1
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 16
    throw p0

    .line 17
    :catchall_0
    move-exception p0

    .line 18
    goto :goto_1
.end method

.method public final m(Lefx;)Z
    .locals 3

    .line 1
    instance-of v0, p1, Lege;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_2

    .line 5
    .line 6
    check-cast p1, Lege;

    .line 7
    .line 8
    iget-object v0, p0, Lege;->a:Lefx;

    .line 9
    .line 10
    if-nez v0, :cond_0

    .line 11
    .line 12
    iget-object v0, p1, Lege;->a:Lefx;

    .line 13
    .line 14
    if-nez v0, :cond_2

    .line 15
    .line 16
    goto :goto_0

    .line 17
    :cond_0
    iget-object v0, p0, Lege;->a:Lefx;

    .line 18
    .line 19
    iget-object v2, p1, Lege;->a:Lefx;

    .line 20
    .line 21
    invoke-interface {v0, v2}, Lefx;->m(Lefx;)Z

    .line 22
    .line 23
    .line 24
    move-result v0

    .line 25
    if-eqz v0, :cond_2

    .line 26
    .line 27
    :goto_0
    iget-object v0, p0, Lege;->b:Lefx;

    .line 28
    .line 29
    if-nez v0, :cond_1

    .line 30
    .line 31
    iget-object p0, p1, Lege;->b:Lefx;

    .line 32
    .line 33
    if-nez p0, :cond_2

    .line 34
    .line 35
    goto :goto_1

    .line 36
    :cond_1
    iget-object p0, p0, Lege;->b:Lefx;

    .line 37
    .line 38
    iget-object p1, p1, Lege;->b:Lefx;

    .line 39
    .line 40
    invoke-interface {p0, p1}, Lefx;->m(Lefx;)Z

    .line 41
    .line 42
    .line 43
    move-result p0

    .line 44
    if-eqz p0, :cond_2

    .line 45
    .line 46
    :goto_1
    const/4 v1, 0x1

    .line 47
    :cond_2
    return v1
.end method

.method public final n()Z
    .locals 2

    .line 1
    iget-object v0, p0, Lege;->d:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    iget-object p0, p0, Lege;->e:Lefy;

    .line 5
    .line 6
    sget-object v1, Lefy;->a:Lefy;

    .line 7
    .line 8
    if-ne p0, v1, :cond_0

    .line 9
    .line 10
    const/4 p0, 0x1

    .line 11
    goto :goto_0

    .line 12
    :cond_0
    const/4 p0, 0x0

    .line 13
    :goto_0
    monitor-exit v0

    .line 14
    return p0

    .line 15
    :goto_1
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 16
    throw p0

    .line 17
    :catchall_0
    move-exception p0

    .line 18
    goto :goto_1
.end method
