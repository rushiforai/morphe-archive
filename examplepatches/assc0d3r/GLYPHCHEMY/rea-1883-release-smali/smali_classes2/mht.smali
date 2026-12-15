.class final Lmht;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lmia;


# static fields
.field public static final e:Lueq;


# instance fields
.field public final a:Ljava/lang/String;

.field public final b:Lmhx;

.field public final c:Ljava/lang/Object;

.field public d:Z

.field private final f:Lmid;

.field private final g:Lmig;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    new-instance v0, Lueq;

    .line 2
    .line 3
    const-string v1, "DelegatingInternalTimeSignalSupplier"

    .line 4
    .line 5
    invoke-direct {v0, v1}, Lueq;-><init>(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    sput-object v0, Lmht;->e:Lueq;

    .line 9
    .line 10
    return-void
.end method

.method public constructor <init>(Lmig;)V
    .locals 5

    .line 1
    new-instance v0, Lmhx;

    .line 2
    .line 3
    sget-object v1, Lyav;->a:Lyav;

    .line 4
    .line 5
    new-instance v2, Lusg;

    .line 6
    .line 7
    const-string v3, "DelegatingInternalTimeSignalSupplier"

    .line 8
    .line 9
    invoke-direct {v2, v3}, Lusg;-><init>(Ljava/lang/String;)V

    .line 10
    .line 11
    .line 12
    invoke-direct {v0, v1, v2}, Lmic;-><init>(Ljava/util/concurrent/Executor;Lusg;)V

    .line 13
    .line 14
    .line 15
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 16
    .line 17
    .line 18
    invoke-static {p0}, Ljava/lang/System;->identityHashCode(Ljava/lang/Object;)I

    .line 19
    .line 20
    .line 21
    move-result v1

    .line 22
    new-instance v2, Ljava/lang/StringBuilder;

    .line 23
    .line 24
    const-string v3, "DelegatingInternalTimeSignalSupplier["

    .line 25
    .line 26
    invoke-direct {v2, v3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 27
    .line 28
    .line 29
    invoke-virtual {v2, v1}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 30
    .line 31
    .line 32
    const/16 v1, 0x5d

    .line 33
    .line 34
    invoke-virtual {v2, v1}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 35
    .line 36
    .line 37
    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 38
    .line 39
    .line 40
    move-result-object v1

    .line 41
    iput-object v1, p0, Lmht;->a:Ljava/lang/String;

    .line 42
    .line 43
    const/4 v2, 0x1

    .line 44
    new-array v3, v2, [Ljava/lang/Object;

    .line 45
    .line 46
    const/4 v4, 0x0

    .line 47
    aput-object v1, v3, v4

    .line 48
    .line 49
    new-instance v1, Ljava/lang/Object;

    .line 50
    .line 51
    invoke-direct {v1}, Ljava/lang/Object;-><init>()V

    .line 52
    .line 53
    .line 54
    iput-object v1, p0, Lmht;->c:Ljava/lang/Object;

    .line 55
    .line 56
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 57
    .line 58
    .line 59
    move-result-object v1

    .line 60
    check-cast v1, Lmig;

    .line 61
    .line 62
    iput-object v1, p0, Lmht;->g:Lmig;

    .line 63
    .line 64
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 65
    .line 66
    .line 67
    move-result-object v0

    .line 68
    check-cast v0, Lmhx;

    .line 69
    .line 70
    iput-object v0, p0, Lmht;->b:Lmhx;

    .line 71
    .line 72
    new-instance v0, Lmif;

    .line 73
    .line 74
    invoke-direct {v0, p0, v2}, Lmif;-><init>(Ljava/lang/Object;I)V

    .line 75
    .line 76
    .line 77
    iput-object v0, p0, Lmht;->f:Lmid;

    .line 78
    .line 79
    iget-object p0, p1, Lmig;->b:Lmhx;

    .line 80
    .line 81
    invoke-virtual {p0, v0}, Lmic;->d(Ljava/lang/Object;)V

    .line 82
    .line 83
    .line 84
    sget-object p0, Lmht;->e:Lueq;

    .line 85
    .line 86
    const-string p1, "%s: Construction complete"

    .line 87
    .line 88
    invoke-virtual {p0, p1, v3}, Lueq;->b(Ljava/lang/String;[Ljava/lang/Object;)V

    .line 89
    .line 90
    .line 91
    return-void
.end method


# virtual methods
.method public final a()Lmgt;
    .locals 6

    .line 1
    iget-object v0, p0, Lmht;->a:Ljava/lang/String;

    .line 2
    .line 3
    sget-object v1, Lmht;->e:Lueq;

    .line 4
    .line 5
    const/4 v2, 0x1

    .line 6
    new-array v3, v2, [Ljava/lang/Object;

    .line 7
    .line 8
    const/4 v4, 0x0

    .line 9
    aput-object v0, v3, v4

    .line 10
    .line 11
    const-string v0, "%s: dispose() called"

    .line 12
    .line 13
    invoke-virtual {v1, v0, v3}, Lueq;->b(Ljava/lang/String;[Ljava/lang/Object;)V

    .line 14
    .line 15
    .line 16
    iget-object v0, p0, Lmht;->c:Ljava/lang/Object;

    .line 17
    .line 18
    monitor-enter v0

    .line 19
    :try_start_0
    iget-boolean v1, p0, Lmht;->d:Z

    .line 20
    .line 21
    const/4 v3, 0x0

    .line 22
    if-eqz v1, :cond_0

    .line 23
    .line 24
    invoke-static {v3}, Lpjh;->bs(Ljava/lang/Object;)Lmgt;

    .line 25
    .line 26
    .line 27
    move-result-object p0

    .line 28
    monitor-exit v0

    .line 29
    goto :goto_1

    .line 30
    :cond_0
    iget-object v1, p0, Lmht;->b:Lmhx;

    .line 31
    .line 32
    invoke-virtual {v1}, Lmic;->e()V

    .line 33
    .line 34
    .line 35
    iput-boolean v2, p0, Lmht;->d:Z

    .line 36
    .line 37
    iget-object v1, p0, Lmht;->g:Lmig;

    .line 38
    .line 39
    iget-object p0, p0, Lmht;->f:Lmid;

    .line 40
    .line 41
    iget-object v2, v1, Lmig;->b:Lmhx;

    .line 42
    .line 43
    monitor-enter v2
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_2

    .line 44
    :try_start_1
    iget-object v5, v2, Lmic;->a:Ljava/util/Set;

    .line 45
    .line 46
    invoke-interface {v5, p0}, Ljava/util/Set;->remove(Ljava/lang/Object;)Z

    .line 47
    .line 48
    .line 49
    monitor-exit v2
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 50
    :try_start_2
    iget-object p0, v1, Lmig;->c:Lmih;

    .line 51
    .line 52
    iget-object v2, p0, Lmih;->b:Ljava/lang/Object;

    .line 53
    .line 54
    monitor-enter v2
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_2

    .line 55
    :try_start_3
    iget v5, p0, Lmih;->d:I

    .line 56
    .line 57
    add-int/lit8 v5, v5, -0x1

    .line 58
    .line 59
    iput v5, p0, Lmih;->d:I

    .line 60
    .line 61
    if-nez v5, :cond_1

    .line 62
    .line 63
    iput-object v3, p0, Lmih;->c:Lmgt;

    .line 64
    .line 65
    monitor-exit v2
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 66
    :try_start_4
    sget-object p0, Lmih;->e:Lueq;

    .line 67
    .line 68
    new-array v2, v4, [Ljava/lang/Object;

    .line 69
    .line 70
    const-string v3, "Disposing of shared InternalTimeSignalSupplier instance"

    .line 71
    .line 72
    invoke-virtual {p0, v3, v2}, Lueq;->b(Ljava/lang/String;[Ljava/lang/Object;)V

    .line 73
    .line 74
    .line 75
    iget-object p0, v1, Lmig;->b:Lmhx;

    .line 76
    .line 77
    invoke-virtual {p0}, Lmic;->e()V

    .line 78
    .line 79
    .line 80
    iget-object p0, v1, Lmig;->a:Lmia;

    .line 81
    .line 82
    invoke-interface {p0}, Lmia;->a()Lmgt;

    .line 83
    .line 84
    .line 85
    move-result-object p0
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_2

    .line 86
    goto :goto_0

    .line 87
    :cond_1
    :try_start_5
    monitor-exit v2
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_0

    .line 88
    :try_start_6
    invoke-static {v3}, Lpjh;->bs(Ljava/lang/Object;)Lmgt;

    .line 89
    .line 90
    .line 91
    move-result-object p0

    .line 92
    :goto_0
    monitor-exit v0
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_2

    .line 93
    :goto_1
    return-object p0

    .line 94
    :goto_2
    :try_start_7
    monitor-exit v2
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_0

    .line 95
    :try_start_8
    throw p0
    :try_end_8
    .catchall {:try_start_8 .. :try_end_8} :catchall_2

    .line 96
    :catchall_0
    move-exception p0

    .line 97
    goto :goto_2

    .line 98
    :goto_3
    :try_start_9
    monitor-exit v2
    :try_end_9
    .catchall {:try_start_9 .. :try_end_9} :catchall_1

    .line 99
    :try_start_a
    throw p0

    .line 100
    :catchall_1
    move-exception p0

    .line 101
    goto :goto_3

    .line 102
    :goto_4
    monitor-exit v0
    :try_end_a
    .catchall {:try_start_a .. :try_end_a} :catchall_2

    .line 103
    throw p0

    .line 104
    :catchall_2
    move-exception p0

    .line 105
    goto :goto_4
.end method

.method public final d(Lmid;)V
    .locals 4

    .line 1
    iget-object v0, p0, Lmht;->a:Ljava/lang/String;

    .line 2
    .line 3
    sget-object v1, Lmht;->e:Lueq;

    .line 4
    .line 5
    const/4 v2, 0x2

    .line 6
    new-array v2, v2, [Ljava/lang/Object;

    .line 7
    .line 8
    const/4 v3, 0x0

    .line 9
    aput-object v0, v2, v3

    .line 10
    .line 11
    const/4 v0, 0x1

    .line 12
    aput-object p1, v2, v0

    .line 13
    .line 14
    const-string v0, "%s: Adding listener %s"

    .line 15
    .line 16
    invoke-virtual {v1, v0, v2}, Lueq;->b(Ljava/lang/String;[Ljava/lang/Object;)V

    .line 17
    .line 18
    .line 19
    iget-object v0, p0, Lmht;->c:Ljava/lang/Object;

    .line 20
    .line 21
    monitor-enter v0

    .line 22
    :try_start_0
    iget-boolean v1, p0, Lmht;->d:Z

    .line 23
    .line 24
    if-nez v1, :cond_1

    .line 25
    .line 26
    iget-object p0, p0, Lmht;->b:Lmhx;

    .line 27
    .line 28
    invoke-virtual {p0}, Lmic;->b()I

    .line 29
    .line 30
    .line 31
    move-result v1

    .line 32
    if-nez v1, :cond_0

    .line 33
    .line 34
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 35
    .line 36
    .line 37
    move-result-object p1

    .line 38
    check-cast p1, Lmid;

    .line 39
    .line 40
    invoke-virtual {p0, p1}, Lmic;->d(Ljava/lang/Object;)V

    .line 41
    .line 42
    .line 43
    monitor-exit v0

    .line 44
    return-void

    .line 45
    :cond_0
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 46
    .line 47
    const-string p1, "listener already set"

    .line 48
    .line 49
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 50
    .line 51
    .line 52
    throw p0

    .line 53
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 54
    .line 55
    const-string p1, "dispose() has been called"

    .line 56
    .line 57
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 58
    .line 59
    .line 60
    throw p0

    .line 61
    :goto_0
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 62
    throw p0

    .line 63
    :catchall_0
    move-exception p0

    .line 64
    goto :goto_0
.end method

.method public final toString()Ljava/lang/String;
    .locals 7

    .line 1
    const-string v0, "DelegatingInternalTimeSignalSupplier{supplierIdentity=\'"

    .line 2
    .line 3
    iget-object v1, p0, Lmht;->c:Ljava/lang/Object;

    .line 4
    .line 5
    monitor-enter v1

    .line 6
    :try_start_0
    iget-object v2, p0, Lmht;->a:Ljava/lang/String;

    .line 7
    .line 8
    iget-object v3, p0, Lmht;->g:Lmig;

    .line 9
    .line 10
    invoke-static {v3}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 11
    .line 12
    .line 13
    move-result-object v3

    .line 14
    iget-object v4, p0, Lmht;->b:Lmhx;

    .line 15
    .line 16
    invoke-static {v4}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 17
    .line 18
    .line 19
    move-result-object v4

    .line 20
    iget-object v5, p0, Lmht;->f:Lmid;

    .line 21
    .line 22
    invoke-static {v5}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 23
    .line 24
    .line 25
    move-result-object v5

    .line 26
    iget-boolean p0, p0, Lmht;->d:Z

    .line 27
    .line 28
    new-instance v6, Ljava/lang/StringBuilder;

    .line 29
    .line 30
    invoke-direct {v6, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 31
    .line 32
    .line 33
    invoke-virtual {v6, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 34
    .line 35
    .line 36
    const-string v0, "\', sharedTimeSignalSupplier="

    .line 37
    .line 38
    invoke-virtual {v6, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 39
    .line 40
    .line 41
    invoke-virtual {v6, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 42
    .line 43
    .line 44
    const-string v0, ", internalListenersManager="

    .line 45
    .line 46
    invoke-virtual {v6, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 47
    .line 48
    .line 49
    invoke-virtual {v6, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 50
    .line 51
    .line 52
    const-string v0, ", sharedTimeSignalSupplierListener="

    .line 53
    .line 54
    invoke-virtual {v6, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 55
    .line 56
    .line 57
    invoke-virtual {v6, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 58
    .line 59
    .line 60
    const-string v0, ", disposed="

    .line 61
    .line 62
    invoke-virtual {v6, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 63
    .line 64
    .line 65
    invoke-virtual {v6, p0}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;

    .line 66
    .line 67
    .line 68
    const/16 p0, 0x7d

    .line 69
    .line 70
    invoke-virtual {v6, p0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 71
    .line 72
    .line 73
    invoke-virtual {v6}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 74
    .line 75
    .line 76
    move-result-object p0

    .line 77
    monitor-exit v1

    .line 78
    return-object p0

    .line 79
    :goto_0
    monitor-exit v1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 80
    throw p0

    .line 81
    :catchall_0
    move-exception p0

    .line 82
    goto :goto_0
.end method
