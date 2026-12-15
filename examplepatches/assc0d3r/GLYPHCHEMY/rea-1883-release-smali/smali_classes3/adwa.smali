.class final Ladwa;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Laeam;


# instance fields
.field final synthetic a:Ladwf;

.field private final b:Ladzr;

.field private c:Z


# direct methods
.method public constructor <init>(Ladwf;)V
    .locals 1

    .line 1
    iput-object p1, p0, Ladwa;->a:Ladwf;

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    new-instance v0, Ladzr;

    .line 7
    .line 8
    iget-object p1, p1, Ladwf;->f:Ladug;

    .line 9
    .line 10
    iget-object p1, p1, Ladug;->c:Ladzh;

    .line 11
    .line 12
    invoke-interface {p1}, Ladzh;->jV()Laeaq;

    .line 13
    .line 14
    .line 15
    move-result-object p1

    .line 16
    invoke-direct {v0, p1}, Ladzr;-><init>(Laeaq;)V

    .line 17
    .line 18
    .line 19
    iput-object v0, p0, Ladwa;->b:Ladzr;

    .line 20
    .line 21
    return-void
.end method


# virtual methods
.method public final declared-synchronized close()V
    .locals 3

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-boolean v0, p0, Ladwa;->c:Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 3
    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    monitor-exit p0

    .line 7
    goto :goto_0

    .line 8
    :cond_0
    const/4 v0, 0x1

    .line 9
    :try_start_1
    iput-boolean v0, p0, Ladwa;->c:Z

    .line 10
    .line 11
    iget-object v0, p0, Ladwa;->a:Ladwf;

    .line 12
    .line 13
    iget-object v1, v0, Ladwf;->f:Ladug;

    .line 14
    .line 15
    iget-object v1, v1, Ladug;->c:Ladzh;

    .line 16
    .line 17
    const-string v2, "0\r\n\r\n"

    .line 18
    .line 19
    invoke-interface {v1, v2}, Ladzh;->aa(Ljava/lang/String;)V

    .line 20
    .line 21
    .line 22
    invoke-interface {v1}, Ladzh;->flush()V

    .line 23
    .line 24
    .line 25
    iget-object v1, p0, Ladwa;->b:Ladzr;

    .line 26
    .line 27
    invoke-static {v1}, Ladwf;->n(Ladzr;)V

    .line 28
    .line 29
    .line 30
    const/4 v1, 0x3

    .line 31
    iput v1, v0, Ladwf;->d:I
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 32
    .line 33
    monitor-exit p0

    .line 34
    :goto_0
    return-void

    .line 35
    :goto_1
    :try_start_2
    monitor-exit p0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 36
    throw v0

    .line 37
    :catchall_0
    move-exception v0

    .line 38
    goto :goto_1
.end method

.method public final declared-synchronized flush()V
    .locals 1

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-boolean v0, p0, Ladwa;->c:Z

    .line 3
    .line 4
    if-nez v0, :cond_0

    .line 5
    .line 6
    iget-object v0, p0, Ladwa;->a:Ladwf;

    .line 7
    .line 8
    iget-object v0, v0, Ladwf;->f:Ladug;

    .line 9
    .line 10
    iget-object v0, v0, Ladug;->c:Ladzh;

    .line 11
    .line 12
    invoke-interface {v0}, Ladzh;->flush()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 13
    .line 14
    .line 15
    :cond_0
    monitor-exit p0

    .line 16
    return-void

    .line 17
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 18
    throw v0

    .line 19
    :catchall_0
    move-exception v0

    .line 20
    goto :goto_0
.end method

.method public final jV()Laeaq;
    .locals 0

    .line 1
    iget-object p0, p0, Ladwa;->b:Ladzr;

    .line 2
    .line 3
    return-object p0
.end method

.method public final jW(Ladzg;J)V
    .locals 3

    .line 1
    iget-boolean v0, p0, Ladwa;->c:Z

    .line 2
    .line 3
    const-string v1, "closed"

    .line 4
    .line 5
    if-nez v0, :cond_1

    .line 6
    .line 7
    iget-object p0, p0, Ladwa;->a:Ladwf;

    .line 8
    .line 9
    iget-object p0, p0, Ladwf;->f:Ladug;

    .line 10
    .line 11
    iget-object p0, p0, Ladug;->c:Ladzh;

    .line 12
    .line 13
    move-object v0, p0

    .line 14
    check-cast v0, Laeag;

    .line 15
    .line 16
    iget-boolean v2, v0, Laeag;->c:Z

    .line 17
    .line 18
    if-nez v2, :cond_0

    .line 19
    .line 20
    iget-object v1, v0, Laeag;->b:Ladzg;

    .line 21
    .line 22
    invoke-virtual {v1, p2, p3}, Ladzg;->V(J)V

    .line 23
    .line 24
    .line 25
    invoke-virtual {v0}, Laeag;->U()V

    .line 26
    .line 27
    .line 28
    const-string v0, "\r\n"

    .line 29
    .line 30
    invoke-interface {p0, v0}, Ladzh;->aa(Ljava/lang/String;)V

    .line 31
    .line 32
    .line 33
    invoke-interface {p0, p1, p2, p3}, Ladzh;->jW(Ladzg;J)V

    .line 34
    .line 35
    .line 36
    invoke-interface {p0, v0}, Ladzh;->aa(Ljava/lang/String;)V

    .line 37
    .line 38
    .line 39
    return-void

    .line 40
    :cond_0
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 41
    .line 42
    invoke-direct {p0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 43
    .line 44
    .line 45
    throw p0

    .line 46
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 47
    .line 48
    invoke-direct {p0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 49
    .line 50
    .line 51
    throw p0
.end method
