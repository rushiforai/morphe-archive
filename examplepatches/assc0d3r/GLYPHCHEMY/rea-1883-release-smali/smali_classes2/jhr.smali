.class public final Ljhr;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final synthetic a:Ljhl;

.field public final synthetic b:Ljava/util/function/Supplier;

.field final synthetic c:Lgtt;

.field public final synthetic d:Lycf;

.field public final synthetic e:Ljhy;

.field public final synthetic f:Loee;

.field final synthetic g:Lmbk;


# direct methods
.method public constructor <init>(Ljhl;Ljava/util/function/Supplier;Lgtt;Lmbk;Lycf;Ljhy;Loee;)V
    .locals 0

    .line 1
    iput-object p1, p0, Ljhr;->a:Ljhl;

    .line 2
    .line 3
    iput-object p2, p0, Ljhr;->b:Ljava/util/function/Supplier;

    .line 4
    .line 5
    iput-object p3, p0, Ljhr;->c:Lgtt;

    .line 6
    .line 7
    iput-object p4, p0, Ljhr;->g:Lmbk;

    .line 8
    .line 9
    iput-object p5, p0, Ljhr;->d:Lycf;

    .line 10
    .line 11
    iput-object p6, p0, Ljhr;->e:Ljhy;

    .line 12
    .line 13
    iput-object p7, p0, Ljhr;->f:Loee;

    .line 14
    .line 15
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 16
    .line 17
    .line 18
    return-void
.end method


# virtual methods
.method public final a()Lorm;
    .locals 4

    .line 1
    new-instance v0, Ljcr;

    .line 2
    .line 3
    iget-object v1, p0, Ljhr;->g:Lmbk;

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    const/4 v3, 0x7

    .line 7
    invoke-direct {v0, v1, v2, v3}, Ljcr;-><init>(Lmbk;Lacvx;I)V

    .line 8
    .line 9
    .line 10
    iget-object v1, v1, Lmbk;->b:Ljava/lang/Object;

    .line 11
    .line 12
    invoke-static {v1, v0}, Lqua;->j(Ladci;Lacxw;)Lorm;

    .line 13
    .line 14
    .line 15
    move-result-object v0

    .line 16
    invoke-static {v0}, Lorm;->i(Lycb;)Lorm;

    .line 17
    .line 18
    .line 19
    move-result-object v0

    .line 20
    new-instance v1, Ljhi;

    .line 21
    .line 22
    invoke-direct {v1, v3}, Ljhi;-><init>(I)V

    .line 23
    .line 24
    .line 25
    iget-object p0, p0, Ljhr;->d:Lycf;

    .line 26
    .line 27
    invoke-virtual {v0, v1, p0}, Lorm;->s(Lwqz;Ljava/util/concurrent/Executor;)Lorm;

    .line 28
    .line 29
    .line 30
    move-result-object p0

    .line 31
    return-object p0
.end method

.method public final b()Lorm;
    .locals 2

    .line 1
    sget-object v0, Ljhs;->a:Lxaf;

    .line 2
    .line 3
    iget-object p0, p0, Ljhr;->c:Lgtt;

    .line 4
    .line 5
    const/4 v0, 0x1

    .line 6
    invoke-virtual {p0, v0}, Lgtt;->e(Z)Ljava/util/List;

    .line 7
    .line 8
    .line 9
    move-result-object p0

    .line 10
    invoke-static {p0}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 11
    .line 12
    .line 13
    move-result-object p0

    .line 14
    new-instance v0, Ljhb;

    .line 15
    .line 16
    const/16 v1, 0xf

    .line 17
    .line 18
    invoke-direct {v0, v1}, Ljhb;-><init>(I)V

    .line 19
    .line 20
    .line 21
    invoke-interface {p0, v0}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    new-instance v0, Ljhb;

    .line 26
    .line 27
    const/16 v1, 0x10

    .line 28
    .line 29
    invoke-direct {v0, v1}, Ljhb;-><init>(I)V

    .line 30
    .line 31
    .line 32
    invoke-interface {p0, v0}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 33
    .line 34
    .line 35
    move-result-object p0

    .line 36
    new-instance v0, Ljhb;

    .line 37
    .line 38
    const/16 v1, 0x11

    .line 39
    .line 40
    invoke-direct {v0, v1}, Ljhb;-><init>(I)V

    .line 41
    .line 42
    .line 43
    invoke-interface {p0, v0}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 44
    .line 45
    .line 46
    move-result-object p0

    .line 47
    sget-object v0, Lwwd;->a:Lj$/util/stream/Collector;

    .line 48
    .line 49
    invoke-interface {p0, v0}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 50
    .line 51
    .line 52
    move-result-object p0

    .line 53
    check-cast p0, Lwyx;

    .line 54
    .line 55
    invoke-static {p0}, Lorm;->l(Ljava/lang/Object;)Lorm;

    .line 56
    .line 57
    .line 58
    move-result-object p0

    .line 59
    return-object p0
.end method
