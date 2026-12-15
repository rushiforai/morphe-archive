.class public final synthetic Lrya;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/concurrent/Callable;


# instance fields
.field public final synthetic a:Lrye;

.field public final synthetic b:Lryh;

.field public final synthetic c:Ljava/lang/String;

.field public final synthetic d:[B

.field public final synthetic e:[B

.field public final synthetic f:Lycf;

.field public final synthetic g:Lscn;

.field public final synthetic h:Lsbo;


# direct methods
.method public synthetic constructor <init>(Lrye;Lryh;Lscn;Ljava/lang/String;[B[BLsbo;Lycf;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lrya;->a:Lrye;

    .line 5
    .line 6
    iput-object p2, p0, Lrya;->b:Lryh;

    .line 7
    .line 8
    iput-object p3, p0, Lrya;->g:Lscn;

    .line 9
    .line 10
    iput-object p4, p0, Lrya;->c:Ljava/lang/String;

    .line 11
    .line 12
    iput-object p5, p0, Lrya;->d:[B

    .line 13
    .line 14
    iput-object p6, p0, Lrya;->e:[B

    .line 15
    .line 16
    iput-object p7, p0, Lrya;->h:Lsbo;

    .line 17
    .line 18
    iput-object p8, p0, Lrya;->f:Lycf;

    .line 19
    .line 20
    return-void
.end method


# virtual methods
.method public final call()Ljava/lang/Object;
    .locals 7

    .line 1
    new-instance v0, Lwys;

    .line 2
    .line 3
    const/4 v1, 0x4

    .line 4
    invoke-direct {v0, v1}, Lwym;-><init>(I)V

    .line 5
    .line 6
    .line 7
    iget-object v1, p0, Lrya;->b:Lryh;

    .line 8
    .line 9
    iget-object v2, p0, Lrya;->g:Lscn;

    .line 10
    .line 11
    iget-object v3, p0, Lrya;->c:Ljava/lang/String;

    .line 12
    .line 13
    iget-object v4, p0, Lrya;->d:[B

    .line 14
    .line 15
    iget-object v5, p0, Lrya;->e:[B

    .line 16
    .line 17
    iget-object v6, p0, Lrya;->h:Lsbo;

    .line 18
    .line 19
    iget-object p0, p0, Lrya;->f:Lycf;

    .line 20
    .line 21
    :try_start_0
    invoke-static/range {v1 .. v6}, Lrye;->h(Lryh;Lscn;Ljava/lang/String;[B[BLsbo;)Lryg;

    .line 22
    .line 23
    .line 24
    move-result-object v1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_2

    .line 25
    :goto_0
    :try_start_1
    invoke-interface {v1}, Lryg;->a()Lwyx;

    .line 26
    .line 27
    .line 28
    move-result-object v2

    .line 29
    invoke-virtual {v2}, Lwyx;->isEmpty()Z

    .line 30
    .line 31
    .line 32
    move-result v3
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 33
    if-eqz v3, :cond_1

    .line 34
    .line 35
    if-eqz v1, :cond_0

    .line 36
    .line 37
    :try_start_2
    invoke-interface {v1}, Ljava/lang/AutoCloseable;->close()V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_2

    .line 38
    .line 39
    .line 40
    :cond_0
    invoke-interface {p0}, Lycf;->shutdown()V

    .line 41
    .line 42
    .line 43
    invoke-virtual {v0}, Lwys;->g()Lwyx;

    .line 44
    .line 45
    .line 46
    move-result-object p0

    .line 47
    return-object p0

    .line 48
    :cond_1
    :try_start_3
    invoke-virtual {v0, v2}, Lwys;->j(Ljava/lang/Iterable;)V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 49
    .line 50
    .line 51
    goto :goto_0

    .line 52
    :catchall_0
    move-exception v0

    .line 53
    move-object v2, v0

    .line 54
    if-eqz v1, :cond_2

    .line 55
    .line 56
    :try_start_4
    invoke-interface {v1}, Ljava/lang/AutoCloseable;->close()V
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_1

    .line 57
    .line 58
    .line 59
    goto :goto_1

    .line 60
    :catchall_1
    move-exception v0

    .line 61
    :try_start_5
    invoke-virtual {v2, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 62
    .line 63
    .line 64
    :cond_2
    :goto_1
    throw v2
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_2

    .line 65
    :catchall_2
    move-exception v0

    .line 66
    invoke-interface {p0}, Lycf;->shutdown()V

    .line 67
    .line 68
    .line 69
    throw v0
.end method
