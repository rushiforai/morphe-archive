.class public final Ladlr;
.super Ladcf;
.source "PG"

# interfaces
.implements Ladcq;


# instance fields
.field public final a:Ladcf;

.field public final d:Ladbe;

.field public final e:Ljava/lang/Object;

.field private final synthetic f:Ladcq;

.field private final g:I

.field private final h:Lzxb;


# direct methods
.method public constructor <init>(Ladcf;I)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ladcf;-><init>()V

    .line 2
    .line 3
    .line 4
    instance-of v0, p1, Ladcq;

    .line 5
    .line 6
    if-eqz v0, :cond_0

    .line 7
    .line 8
    move-object v0, p1

    .line 9
    check-cast v0, Ladcq;

    .line 10
    .line 11
    goto :goto_0

    .line 12
    :cond_0
    const/4 v0, 0x0

    .line 13
    :goto_0
    if-nez v0, :cond_1

    .line 14
    .line 15
    sget-object v0, Ladcn;->a:Ladcq;

    .line 16
    .line 17
    :cond_1
    iput-object v0, p0, Ladlr;->f:Ladcq;

    .line 18
    .line 19
    iput-object p1, p0, Ladlr;->a:Ladcf;

    .line 20
    .line 21
    iput p2, p0, Ladlr;->g:I

    .line 22
    .line 23
    sget-object p1, Ladbh;->a:Ladbh;

    .line 24
    .line 25
    new-instance p2, Ladbe;

    .line 26
    .line 27
    const/4 v0, 0x0

    .line 28
    invoke-direct {p2, v0, p1}, Ladbe;-><init>(ILacyz;)V

    .line 29
    .line 30
    .line 31
    iput-object p2, p0, Ladlr;->d:Ladbe;

    .line 32
    .line 33
    new-instance p1, Lzxb;

    .line 34
    .line 35
    invoke-direct {p1}, Lzxb;-><init>()V

    .line 36
    .line 37
    .line 38
    iput-object p1, p0, Ladlr;->h:Lzxb;

    .line 39
    .line 40
    new-instance p1, Ljava/lang/Object;

    .line 41
    .line 42
    invoke-direct {p1}, Ljava/lang/Object;-><init>()V

    .line 43
    .line 44
    .line 45
    iput-object p1, p0, Ladlr;->e:Ljava/lang/Object;

    .line 46
    .line 47
    return-void
.end method

.method private final g()Z
    .locals 3

    .line 1
    iget-object v0, p0, Ladlr;->e:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    iget-object v1, p0, Ladlr;->d:Ladbe;

    .line 5
    .line 6
    iget v2, v1, Ladbe;->b:I

    .line 7
    .line 8
    iget p0, p0, Ladlr;->g:I

    .line 9
    .line 10
    if-ge v2, p0, :cond_0

    .line 11
    .line 12
    invoke-virtual {v1}, Ladbe;->c()I
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 13
    .line 14
    .line 15
    monitor-exit v0

    .line 16
    const/4 p0, 0x1

    .line 17
    goto :goto_0

    .line 18
    :cond_0
    monitor-exit v0

    .line 19
    const/4 p0, 0x0

    .line 20
    :goto_0
    return p0

    .line 21
    :catchall_0
    move-exception p0

    .line 22
    monitor-exit v0

    .line 23
    throw p0
.end method


# virtual methods
.method public final a(Lacwc;Ljava/lang/Runnable;)V
    .locals 0

    .line 1
    iget-object p1, p0, Ladlr;->h:Lzxb;

    .line 2
    .line 3
    invoke-virtual {p1, p2}, Lzxb;->y(Ljava/lang/Object;)Z

    .line 4
    .line 5
    .line 6
    iget-object p1, p0, Ladlr;->d:Ladbe;

    .line 7
    .line 8
    iget p1, p1, Ladbe;->b:I

    .line 9
    .line 10
    iget p2, p0, Ladlr;->g:I

    .line 11
    .line 12
    if-ge p1, p2, :cond_0

    .line 13
    .line 14
    invoke-direct {p0}, Ladlr;->g()Z

    .line 15
    .line 16
    .line 17
    move-result p1

    .line 18
    if-eqz p1, :cond_0

    .line 19
    .line 20
    invoke-virtual {p0}, Ladlr;->c()Ljava/lang/Runnable;

    .line 21
    .line 22
    .line 23
    move-result-object p1

    .line 24
    if-eqz p1, :cond_0

    .line 25
    .line 26
    :try_start_0
    new-instance p2, Ladlq;

    .line 27
    .line 28
    invoke-direct {p2, p0, p1}, Ladlq;-><init>(Ladlr;Ljava/lang/Runnable;)V

    .line 29
    .line 30
    .line 31
    iget-object p1, p0, Ladlr;->a:Ladcf;

    .line 32
    .line 33
    invoke-static {p1, p0, p2}, Ladlg;->b(Ladcf;Lacwc;Ljava/lang/Runnable;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 34
    .line 35
    .line 36
    goto :goto_0

    .line 37
    :catchall_0
    move-exception p1

    .line 38
    iget-object p0, p0, Ladlr;->d:Ladbe;

    .line 39
    .line 40
    invoke-virtual {p0}, Ladbe;->a()I

    .line 41
    .line 42
    .line 43
    throw p1

    .line 44
    :cond_0
    :goto_0
    return-void
.end method

.method public final c()Ljava/lang/Runnable;
    .locals 3

    .line 1
    :goto_0
    iget-object v0, p0, Ladlr;->h:Lzxb;

    .line 2
    .line 3
    invoke-virtual {v0}, Lzxb;->w()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    check-cast v1, Ljava/lang/Runnable;

    .line 8
    .line 9
    if-nez v1, :cond_1

    .line 10
    .line 11
    iget-object v1, p0, Ladlr;->e:Ljava/lang/Object;

    .line 12
    .line 13
    monitor-enter v1

    .line 14
    :try_start_0
    iget-object v2, p0, Ladlr;->d:Ladbe;

    .line 15
    .line 16
    invoke-virtual {v2}, Ladbe;->a()I

    .line 17
    .line 18
    .line 19
    invoke-virtual {v0}, Lzxb;->v()I

    .line 20
    .line 21
    .line 22
    move-result v0

    .line 23
    if-eqz v0, :cond_0

    .line 24
    .line 25
    invoke-virtual {v2}, Ladbe;->c()I
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 26
    .line 27
    .line 28
    monitor-exit v1

    .line 29
    goto :goto_0

    .line 30
    :cond_0
    monitor-exit v1

    .line 31
    const/4 v1, 0x0

    .line 32
    goto :goto_1

    .line 33
    :catchall_0
    move-exception p0

    .line 34
    monitor-exit v1

    .line 35
    throw p0

    .line 36
    :cond_1
    :goto_1
    return-object v1
.end method

.method public final d(Lacwc;Ljava/lang/Runnable;)V
    .locals 0

    .line 1
    iget-object p1, p0, Ladlr;->h:Lzxb;

    .line 2
    .line 3
    invoke-virtual {p1, p2}, Lzxb;->y(Ljava/lang/Object;)Z

    .line 4
    .line 5
    .line 6
    iget-object p1, p0, Ladlr;->d:Ladbe;

    .line 7
    .line 8
    iget p1, p1, Ladbe;->b:I

    .line 9
    .line 10
    iget p2, p0, Ladlr;->g:I

    .line 11
    .line 12
    if-ge p1, p2, :cond_0

    .line 13
    .line 14
    invoke-direct {p0}, Ladlr;->g()Z

    .line 15
    .line 16
    .line 17
    move-result p1

    .line 18
    if-eqz p1, :cond_0

    .line 19
    .line 20
    invoke-virtual {p0}, Ladlr;->c()Ljava/lang/Runnable;

    .line 21
    .line 22
    .line 23
    move-result-object p1

    .line 24
    if-eqz p1, :cond_0

    .line 25
    .line 26
    :try_start_0
    new-instance p2, Ladlq;

    .line 27
    .line 28
    invoke-direct {p2, p0, p1}, Ladlq;-><init>(Ladlr;Ljava/lang/Runnable;)V

    .line 29
    .line 30
    .line 31
    iget-object p1, p0, Ladlr;->a:Ladcf;

    .line 32
    .line 33
    invoke-virtual {p1, p0, p2}, Ladcf;->d(Lacwc;Ljava/lang/Runnable;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 34
    .line 35
    .line 36
    goto :goto_0

    .line 37
    :catchall_0
    move-exception p1

    .line 38
    iget-object p0, p0, Ladlr;->d:Ladbe;

    .line 39
    .line 40
    invoke-virtual {p0}, Ladbe;->a()I

    .line 41
    .line 42
    .line 43
    throw p1

    .line 44
    :cond_0
    :goto_0
    return-void
.end method

.method public final e(I)Ladcf;
    .locals 1

    .line 1
    iget p1, p0, Ladlr;->g:I

    .line 2
    .line 3
    const/4 v0, 0x1

    .line 4
    if-le p1, v0, :cond_0

    .line 5
    .line 6
    invoke-super {p0, v0}, Ladcf;->e(I)Ladcf;

    .line 7
    .line 8
    .line 9
    move-result-object p0

    .line 10
    :cond_0
    return-object p0
.end method

.method public final f(JLjava/lang/Runnable;Lacwc;)Ladcz;
    .locals 0

    .line 1
    iget-object p0, p0, Ladlr;->f:Ladcq;

    .line 2
    .line 3
    invoke-interface {p0, p1, p2, p3, p4}, Ladcq;->f(JLjava/lang/Runnable;Lacwc;)Ladcz;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final j(JLadbr;)V
    .locals 0

    .line 1
    iget-object p0, p0, Ladlr;->f:Ladcq;

    .line 2
    .line 3
    invoke-interface {p0, p1, p2, p3}, Ladcq;->j(JLadbr;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final toString()Ljava/lang/String;
    .locals 2

    .line 1
    new-instance v0, Ljava/lang/StringBuilder;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    .line 4
    .line 5
    .line 6
    iget-object v1, p0, Ladlr;->a:Ladcf;

    .line 7
    .line 8
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 9
    .line 10
    .line 11
    const-string v1, ".limitedParallelism("

    .line 12
    .line 13
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 14
    .line 15
    .line 16
    iget p0, p0, Ladlr;->g:I

    .line 17
    .line 18
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 19
    .line 20
    .line 21
    const/16 p0, 0x29

    .line 22
    .line 23
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 24
    .line 25
    .line 26
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    return-object p0
.end method
