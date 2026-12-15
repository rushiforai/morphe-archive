.class final Lkby;
.super Lqki;
.source "PG"


# instance fields
.field final synthetic a:Lkcb;


# direct methods
.method public constructor <init>(Lkcb;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lkby;->a:Lkcb;

    .line 5
    .line 6
    invoke-direct {p0}, Lqki;-><init>()V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final bridge synthetic ej(Lqph;)V
    .locals 2

    .line 1
    const-string v0, "SuperInsertExtension$1.onReceive"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    :try_start_0
    check-cast p1, Lqkj;

    .line 7
    .line 8
    iget-object p0, p0, Lkby;->a:Lkcb;

    .line 9
    .line 10
    iget-object v0, p0, Lkcb;->n:Lxaf;

    .line 11
    .line 12
    const-class v1, Lkbl;

    .line 13
    .line 14
    invoke-virtual {p1, v1}, Lqkj;->c(Ljava/lang/Class;)Lxaf;

    .line 15
    .line 16
    .line 17
    move-result-object p1

    .line 18
    invoke-static {v0, p1}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 19
    .line 20
    .line 21
    move-result p1

    .line 22
    if-nez p1, :cond_0

    .line 23
    .line 24
    invoke-virtual {p0}, Lkcb;->ai()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 25
    .line 26
    .line 27
    :cond_0
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 28
    .line 29
    .line 30
    return-void

    .line 31
    :catchall_0
    move-exception p0

    .line 32
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 33
    .line 34
    .line 35
    throw p0
.end method
