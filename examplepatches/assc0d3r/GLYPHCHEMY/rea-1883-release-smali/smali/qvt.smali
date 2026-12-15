.class final Lqvt;
.super Lmtv;
.source "PG"


# instance fields
.field final synthetic a:Lqvu;


# direct methods
.method public constructor <init>(Lqvu;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lqvt;->a:Lqvu;

    .line 5
    .line 6
    invoke-direct {p0}, Lmtv;-><init>()V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final bridge synthetic ej(Lqph;)V
    .locals 1

    .line 1
    const-string v0, "PkSimulatorPreferenceDefaultValueSupplier$1.onReceive"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    :try_start_0
    check-cast p1, Lmtw;

    .line 7
    .line 8
    iget-object p0, p0, Lqvt;->a:Lqvu;

    .line 9
    .line 10
    iget-object p0, p0, Lqvu;->a:Ljava/lang/Runnable;

    .line 11
    .line 12
    if-eqz p0, :cond_0

    .line 13
    .line 14
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 15
    .line 16
    .line 17
    :cond_0
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 18
    .line 19
    .line 20
    return-void

    .line 21
    :catchall_0
    move-exception p0

    .line 22
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 23
    .line 24
    .line 25
    throw p0
.end method
