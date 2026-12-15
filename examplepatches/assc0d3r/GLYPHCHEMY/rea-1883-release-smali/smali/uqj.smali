.class public final Luqj;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lurb;


# instance fields
.field public final a:Lwyx;


# direct methods
.method public constructor <init>()V
    .locals 0

    .line 7
    const/4 p0, 0x0

    throw p0
.end method

.method public constructor <init>(Lwyx;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Luqj;->a:Lwyx;

    .line 5
    .line 6
    return-void
.end method

.method private final f(Lukl;)Lurb;
    .locals 3

    .line 1
    const/4 v0, 0x0

    .line 2
    :goto_0
    iget-object v1, p0, Luqj;->a:Lwyx;

    .line 3
    .line 4
    move-object v2, v1

    .line 5
    check-cast v2, Lxed;

    .line 6
    .line 7
    iget v2, v2, Lxed;->d:I

    .line 8
    .line 9
    if-ge v0, v2, :cond_1

    .line 10
    .line 11
    invoke-interface {v1, v0}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    move-result-object v1

    .line 15
    check-cast v1, Lucj;

    .line 16
    .line 17
    iget-object v2, v1, Lucj;->a:Ljava/lang/Object;

    .line 18
    .line 19
    invoke-interface {v2, p1}, Lwrm;->a(Ljava/lang/Object;)Z

    .line 20
    .line 21
    .line 22
    move-result v2

    .line 23
    add-int/lit8 v0, v0, 0x1

    .line 24
    .line 25
    if-eqz v2, :cond_0

    .line 26
    .line 27
    iget-object p0, v1, Lucj;->b:Ljava/lang/Object;

    .line 28
    .line 29
    return-object p0

    .line 30
    :cond_0
    goto :goto_0

    .line 31
    :cond_1
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 32
    .line 33
    invoke-static {p1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 34
    .line 35
    .line 36
    move-result-object p1

    .line 37
    invoke-static {p1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 38
    .line 39
    .line 40
    move-result-object p1

    .line 41
    const-string v0, "No scheduler found for params: "

    .line 42
    .line 43
    invoke-virtual {v0, p1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 44
    .line 45
    .line 46
    move-result-object p1

    .line 47
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 48
    .line 49
    .line 50
    throw p0
.end method


# virtual methods
.method public final a(Lukl;)V
    .locals 0

    .line 1
    invoke-direct {p0, p1}, Luqj;->f(Lukl;)Lurb;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-interface {p0, p1}, Lurb;->a(Lukl;)V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public final b()V
    .locals 4

    .line 1
    const/4 v0, 0x0

    .line 2
    const/4 v1, 0x0

    .line 3
    :goto_0
    iget-object v2, p0, Luqj;->a:Lwyx;

    .line 4
    .line 5
    move-object v3, v2

    .line 6
    check-cast v3, Lxed;

    .line 7
    .line 8
    iget v3, v3, Lxed;->d:I

    .line 9
    .line 10
    if-ge v1, v3, :cond_1

    .line 11
    .line 12
    invoke-interface {v2, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 13
    .line 14
    .line 15
    move-result-object v2

    .line 16
    check-cast v2, Lucj;

    .line 17
    .line 18
    :try_start_0
    iget-object v2, v2, Lucj;->b:Ljava/lang/Object;

    .line 19
    .line 20
    invoke-interface {v2}, Lurb;->b()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 21
    .line 22
    .line 23
    goto :goto_1

    .line 24
    :catchall_0
    move-exception v2

    .line 25
    if-nez v0, :cond_0

    .line 26
    .line 27
    new-instance v0, Lwys;

    .line 28
    .line 29
    const/4 v3, 0x4

    .line 30
    invoke-direct {v0, v3}, Lwym;-><init>(I)V

    .line 31
    .line 32
    .line 33
    :cond_0
    invoke-virtual {v0, v2}, Lwys;->h(Ljava/lang/Object;)V

    .line 34
    .line 35
    .line 36
    :goto_1
    add-int/lit8 v1, v1, 0x1

    .line 37
    .line 38
    goto :goto_0

    .line 39
    :cond_1
    if-nez v0, :cond_2

    .line 40
    .line 41
    return-void

    .line 42
    :cond_2
    new-instance p0, Lupt;

    .line 43
    .line 44
    const-string v1, "Some schedulers failed to cancel all tasks"

    .line 45
    .line 46
    invoke-virtual {v0}, Lwys;->g()Lwyx;

    .line 47
    .line 48
    .line 49
    move-result-object v0

    .line 50
    invoke-static {v1, v0}, Luje;->a(Ljava/lang/String;Lwyx;)Luje;

    .line 51
    .line 52
    .line 53
    move-result-object v0

    .line 54
    invoke-direct {p0, v0}, Lupt;-><init>(Ljava/lang/Throwable;)V

    .line 55
    .line 56
    .line 57
    throw p0
.end method

.method public final c(Lukl;)V
    .locals 0

    .line 1
    invoke-direct {p0, p1}, Luqj;->f(Lukl;)Lurb;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-interface {p0, p1}, Lurb;->c(Lukl;)V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public final d(Lukl;I)V
    .locals 0

    .line 1
    invoke-direct {p0, p1}, Luqj;->f(Lukl;)Lurb;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-interface {p0, p1, p2}, Lurb;->d(Lukl;I)V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public final e(Lukl;)Z
    .locals 4

    .line 1
    const/4 v0, 0x0

    .line 2
    move v1, v0

    .line 3
    :goto_0
    iget-object v2, p0, Luqj;->a:Lwyx;

    .line 4
    .line 5
    move-object v3, v2

    .line 6
    check-cast v3, Lxed;

    .line 7
    .line 8
    iget v3, v3, Lxed;->d:I

    .line 9
    .line 10
    if-ge v1, v3, :cond_1

    .line 11
    .line 12
    invoke-interface {v2, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 13
    .line 14
    .line 15
    move-result-object v2

    .line 16
    check-cast v2, Lucj;

    .line 17
    .line 18
    iget-object v2, v2, Lucj;->b:Ljava/lang/Object;

    .line 19
    .line 20
    invoke-interface {v2, p1}, Lurb;->e(Lukl;)Z

    .line 21
    .line 22
    .line 23
    move-result v2

    .line 24
    add-int/lit8 v1, v1, 0x1

    .line 25
    .line 26
    if-eqz v2, :cond_0

    .line 27
    .line 28
    const/4 v0, 0x1

    .line 29
    goto :goto_1

    .line 30
    :cond_0
    goto :goto_0

    .line 31
    :cond_1
    :goto_1
    return v0
.end method

.method public final equals(Ljava/lang/Object;)Z
    .locals 1

    .line 1
    if-ne p1, p0, :cond_0

    .line 2
    .line 3
    const/4 p0, 0x1

    .line 4
    goto :goto_0

    .line 5
    :cond_0
    instance-of v0, p1, Luqj;

    .line 6
    .line 7
    if-eqz v0, :cond_1

    .line 8
    .line 9
    check-cast p1, Luqj;

    .line 10
    .line 11
    iget-object p0, p0, Luqj;->a:Lwyx;

    .line 12
    .line 13
    iget-object p1, p1, Luqj;->a:Lwyx;

    .line 14
    .line 15
    invoke-static {p0, p1}, Lwcs;->ae(Ljava/util/List;Ljava/lang/Object;)Z

    .line 16
    .line 17
    .line 18
    move-result p0

    .line 19
    goto :goto_0

    .line 20
    :cond_1
    const/4 p0, 0x0

    .line 21
    :goto_0
    return p0
.end method

.method public final hashCode()I
    .locals 1

    .line 1
    iget-object p0, p0, Luqj;->a:Lwyx;

    .line 2
    .line 3
    invoke-virtual {p0}, Lwyx;->hashCode()I

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    const v0, 0xf4243

    .line 8
    .line 9
    .line 10
    xor-int/2addr p0, v0

    .line 11
    return p0
.end method

.method public final toString()Ljava/lang/String;
    .locals 2

    .line 1
    iget-object p0, p0, Luqj;->a:Lwyx;

    .line 2
    .line 3
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    new-instance v0, Ljava/lang/StringBuilder;

    .line 8
    .line 9
    const-string v1, "ForwardingTaskScheduler{schedulers="

    .line 10
    .line 11
    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 12
    .line 13
    .line 14
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 15
    .line 16
    .line 17
    const/16 p0, 0x7d

    .line 18
    .line 19
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 20
    .line 21
    .line 22
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    return-object p0
.end method
