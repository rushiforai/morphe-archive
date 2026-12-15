.class public final Lsce;
.super Lpmi;
.source "PG"


# instance fields
.field public final synthetic a:Lscg;


# direct methods
.method public constructor <init>(Lscg;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lsce;->a:Lscg;

    .line 5
    .line 6
    invoke-direct {p0}, Lpmi;-><init>()V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final b()V
    .locals 6

    .line 1
    iget-object v0, p0, Lsce;->a:Lscg;

    .line 2
    .line 3
    iget-object v1, v0, Lscg;->d:Lycb;

    .line 4
    .line 5
    if-eqz v1, :cond_0

    .line 6
    .line 7
    const/4 v2, 0x0

    .line 8
    invoke-interface {v1, v2}, Lycb;->cancel(Z)Z

    .line 9
    .line 10
    .line 11
    :cond_0
    new-instance v1, Llxi;

    .line 12
    .line 13
    const/4 v2, 0x2

    .line 14
    invoke-direct {v1, p0, v2}, Llxi;-><init>(Ljava/lang/Object;I)V

    .line 15
    .line 16
    .line 17
    iget-object v2, v0, Lscg;->c:Ljava/util/concurrent/ScheduledExecutorService;

    .line 18
    .line 19
    const-wide/16 v3, 0xa

    .line 20
    .line 21
    sget-object v5, Ljava/util/concurrent/TimeUnit;->SECONDS:Ljava/util/concurrent/TimeUnit;

    .line 22
    .line 23
    invoke-static {v1, v3, v4, v5, v2}, Lxku;->ak(Lyag;JLjava/util/concurrent/TimeUnit;Ljava/util/concurrent/ScheduledExecutorService;)Lycb;

    .line 24
    .line 25
    .line 26
    move-result-object v1

    .line 27
    iput-object v1, v0, Lscg;->d:Lycb;

    .line 28
    .line 29
    iget-object v0, v0, Lscg;->d:Lycb;

    .line 30
    .line 31
    new-instance v1, Lgcr;

    .line 32
    .line 33
    const/4 v3, 0x5

    .line 34
    invoke-direct {v1, p0, v3}, Lgcr;-><init>(Lsce;I)V

    .line 35
    .line 36
    .line 37
    new-instance p0, Lybp;

    .line 38
    .line 39
    invoke-direct {p0, v0, v1}, Lybp;-><init>(Lycb;Lybn;)V

    .line 40
    .line 41
    .line 42
    invoke-interface {v0, p0, v2}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 43
    .line 44
    .line 45
    return-void
.end method

.method public final hw(Landroid/view/inputmethod/EditorInfo;Landroid/view/inputmethod/EditorInfo;ZZ)V
    .locals 0

    .line 1
    iget-object p0, p0, Lsce;->a:Lscg;

    .line 2
    .line 3
    iget-object p0, p0, Lscg;->d:Lycb;

    .line 4
    .line 5
    if-eqz p0, :cond_0

    .line 6
    .line 7
    const/4 p1, 0x0

    .line 8
    invoke-interface {p0, p1}, Lycb;->cancel(Z)Z

    .line 9
    .line 10
    .line 11
    :cond_0
    return-void
.end method
