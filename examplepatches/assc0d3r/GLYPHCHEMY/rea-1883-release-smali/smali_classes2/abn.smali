.class public final Labn;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Laby;

.field public final b:Ljava/util/Set;

.field public final c:Lahb;

.field private d:Laga;


# direct methods
.method public constructor <init>(Laby;Ljava/util/Set;Ladci;Lacxs;)V
    .locals 4

    .line 1
    const-string v0, "allCameraIds"

    .line 2
    .line 3
    invoke-static {p2, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v0, "scope"

    .line 7
    .line 8
    invoke-static {p3, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 12
    .line 13
    .line 14
    iput-object p1, p0, Labn;->a:Laby;

    .line 15
    .line 16
    iput-object p2, p0, Labn;->b:Ljava/util/Set;

    .line 17
    .line 18
    sget p1, Ladba;->b:I

    .line 19
    .line 20
    const/4 p1, 0x1

    .line 21
    sget-object p2, Ladbc;->d:Ladbc;

    .line 22
    .line 23
    invoke-static {p1, p2}, Lacyo;->M(ILadbc;)J

    .line 24
    .line 25
    .line 26
    move-result-wide p1

    .line 27
    new-instance v0, Lahb;

    .line 28
    .line 29
    new-instance v1, Lqm;

    .line 30
    .line 31
    const/4 v2, 0x2

    .line 32
    const/4 v3, 0x0

    .line 33
    invoke-direct {v1, p4, p0, v2, v3}, Lqm;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 34
    .line 35
    .line 36
    invoke-direct {v0, p3, p1, p2, v1}, Lahb;-><init>(Ladci;JLacxh;)V

    .line 37
    .line 38
    .line 39
    iput-object v0, p0, Labn;->c:Lahb;

    .line 40
    .line 41
    new-instance p1, Lpi;

    .line 42
    .line 43
    const/16 p2, 0x9

    .line 44
    .line 45
    invoke-direct {p1, p0, v3, p2}, Lpi;-><init>(Labn;Lacvx;I)V

    .line 46
    .line 47
    .line 48
    const/4 p0, 0x3

    .line 49
    const/4 p2, 0x0

    .line 50
    invoke-static {p3, v3, p2, p1, p0}, Lacyz;->n(Ladci;Lacwc;ILacxw;I)Ladds;

    .line 51
    .line 52
    .line 53
    return-void
.end method


# virtual methods
.method public final a()Lagy;
    .locals 4

    .line 1
    iget-object p0, p0, Labn;->c:Lahb;

    .line 2
    .line 3
    iget-object v0, p0, Lahb;->c:Ljava/lang/Object;

    .line 4
    .line 5
    monitor-enter v0

    .line 6
    :try_start_0
    iget-boolean v1, p0, Lahb;->f:Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 7
    .line 8
    const/4 v2, 0x0

    .line 9
    if-eqz v1, :cond_0

    .line 10
    .line 11
    monitor-exit v0

    .line 12
    goto :goto_0

    .line 13
    :cond_0
    :try_start_1
    iget v1, p0, Lahb;->d:I

    .line 14
    .line 15
    const/4 v3, 0x1

    .line 16
    add-int/2addr v1, v3

    .line 17
    iput v1, p0, Lahb;->d:I

    .line 18
    .line 19
    if-ne v1, v3, :cond_2

    .line 20
    .line 21
    iget-object v1, p0, Lahb;->e:Ladds;

    .line 22
    .line 23
    if-eqz v1, :cond_1

    .line 24
    .line 25
    invoke-interface {v1, v2}, Ladds;->t(Ljava/util/concurrent/CancellationException;)V

    .line 26
    .line 27
    .line 28
    :cond_1
    iput-object v2, p0, Lahb;->e:Ladds;
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 29
    .line 30
    :cond_2
    monitor-exit v0

    .line 31
    new-instance v2, Lagz;

    .line 32
    .line 33
    invoke-direct {v2, p0}, Lagz;-><init>(Lahb;)V

    .line 34
    .line 35
    .line 36
    :goto_0
    return-object v2

    .line 37
    :catchall_0
    move-exception p0

    .line 38
    monitor-exit v0

    .line 39
    throw p0
.end method

.method public final b(Lacvx;)Ljava/lang/Object;
    .locals 0

    .line 1
    iget-object p0, p0, Labn;->a:Laby;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Laby;->a(Lacvx;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    sget-object p1, Lacwf;->a:Lacwf;

    .line 8
    .line 9
    if-eq p0, p1, :cond_0

    .line 10
    .line 11
    sget-object p0, Lactx;->a:Lactx;

    .line 12
    .line 13
    :cond_0
    return-object p0
.end method

.method public final c()Ljava/lang/String;
    .locals 0

    .line 1
    iget-object p0, p0, Labn;->a:Laby;

    .line 2
    .line 3
    iget-object p0, p0, Laby;->a:Ljava/lang/String;

    .line 4
    .line 5
    return-object p0
.end method

.method public final d()V
    .locals 1

    .line 1
    iget-object v0, p0, Labn;->c:Lahb;

    .line 2
    .line 3
    invoke-virtual {v0}, Lahb;->b()V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Labn;->a:Laby;

    .line 7
    .line 8
    invoke-virtual {p0}, Laby;->b()V

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method public final e(Laga;Lagy;)Ljava/lang/Object;
    .locals 5

    .line 1
    iget-object v0, p0, Labn;->d:Laga;

    .line 2
    .line 3
    iput-object p1, p0, Labn;->d:Laga;

    .line 4
    .line 5
    const/4 v1, 0x0

    .line 6
    if-eqz v0, :cond_0

    .line 7
    .line 8
    invoke-virtual {v0, v1}, Laga;->a(Lza;)V

    .line 9
    .line 10
    .line 11
    :cond_0
    iget-object p0, p0, Labn;->a:Laby;

    .line 12
    .line 13
    iget-object v0, p1, Laga;->c:Ljava/lang/Object;

    .line 14
    .line 15
    iget-object p0, p0, Laby;->c:Ladjd;

    .line 16
    .line 17
    monitor-enter v0

    .line 18
    :try_start_0
    iget-boolean v2, p1, Laga;->d:Z

    .line 19
    .line 20
    if-eqz v2, :cond_1

    .line 21
    .line 22
    invoke-interface {p2}, Lagy;->b()V

    .line 23
    .line 24
    .line 25
    sget-object p0, Lactx;->a:Lactx;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 26
    .line 27
    monitor-exit v0

    .line 28
    goto :goto_0

    .line 29
    :cond_1
    :try_start_1
    iget-object v2, p1, Laga;->b:Ladci;

    .line 30
    .line 31
    new-instance v3, Lwi;

    .line 32
    .line 33
    const/4 v4, 0x3

    .line 34
    invoke-direct {v3, p0, p1, v1, v4}, Lwi;-><init>(Ladhd;Laga;Lacvx;I)V

    .line 35
    .line 36
    .line 37
    const/4 p0, 0x0

    .line 38
    invoke-static {v2, v1, p0, v3, v4}, Lacyz;->n(Ladci;Lacwc;ILacxw;I)Ladds;

    .line 39
    .line 40
    .line 41
    move-result-object p0

    .line 42
    iput-object p0, p1, Laga;->g:Ladds;

    .line 43
    .line 44
    iput-object p2, p1, Laga;->h:Lagy;
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 45
    .line 46
    monitor-exit v0

    .line 47
    sget-object p0, Lactx;->a:Lactx;

    .line 48
    .line 49
    :goto_0
    sget-object p1, Lacwf;->a:Lacwf;

    .line 50
    .line 51
    if-eq p0, p1, :cond_2

    .line 52
    .line 53
    sget-object p0, Lactx;->a:Lactx;

    .line 54
    .line 55
    :cond_2
    return-object p0

    .line 56
    :catchall_0
    move-exception p0

    .line 57
    monitor-exit v0

    .line 58
    throw p0
.end method

.method public final toString()Ljava/lang/String;
    .locals 3

    .line 1
    invoke-virtual {p0}, Labn;->c()Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-static {v0}, Laju;->a(Ljava/lang/String;)Ljava/lang/String;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    invoke-super {p0}, Ljava/lang/Object;->hashCode()I

    .line 10
    .line 11
    .line 12
    move-result p0

    .line 13
    const/16 v1, 0x10

    .line 14
    .line 15
    invoke-static {p0, v1}, Ljava/lang/Integer;->toString(II)Ljava/lang/String;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    const-string v1, "toString(...)"

    .line 20
    .line 21
    invoke-static {p0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 22
    .line 23
    .line 24
    new-instance v1, Ljava/lang/StringBuilder;

    .line 25
    .line 26
    const-string v2, "ActiveCamera(cameraId="

    .line 27
    .line 28
    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 29
    .line 30
    .line 31
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 32
    .line 33
    .line 34
    const-string v0, ")@"

    .line 35
    .line 36
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 37
    .line 38
    .line 39
    invoke-virtual {v1, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 40
    .line 41
    .line 42
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 43
    .line 44
    .line 45
    move-result-object p0

    .line 46
    return-object p0
.end method
