.class public final Lqe;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lapp;
.implements Lakd;


# instance fields
.field public final a:Laae;

.field private final b:Labf;


# direct methods
.method public constructor <init>(Labf;Laae;)V
    .locals 1

    .line 1
    const-string v0, "requestMetadata"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v0, "result"

    .line 7
    .line 8
    invoke-static {p2, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 12
    .line 13
    .line 14
    iput-object p1, p0, Lqe;->b:Labf;

    .line 15
    .line 16
    iput-object p2, p0, Lqe;->a:Laae;

    .line 17
    .line 18
    return-void
.end method


# virtual methods
.method public final a()J
    .locals 2

    .line 1
    iget-object p0, p0, Lqe;->a:Laae;

    .line 2
    .line 3
    invoke-static {p0}, Lkz;->i(Laae;)J

    .line 4
    .line 5
    .line 6
    move-result-wide v0

    .line 7
    return-wide v0
.end method

.method public final b()Landroid/hardware/camera2/CaptureResult;
    .locals 2

    .line 1
    const-class v0, Landroid/hardware/camera2/CaptureResult;

    .line 2
    .line 3
    invoke-interface {p0, v0}, Lakd;->k(Ljava/lang/Class;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    check-cast v0, Landroid/hardware/camera2/CaptureResult;

    .line 10
    .line 11
    return-object v0

    .line 12
    :cond_0
    const-string v0, "Failed to unwrap "

    .line 13
    .line 14
    const-string v1, " as CaptureResult"

    .line 15
    .line 16
    invoke-static {p0, v0, v1}, La;->ce(Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 21
    .line 22
    invoke-direct {v0, p0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 23
    .line 24
    .line 25
    throw v0
.end method

.method public final c()Lapl;
    .locals 0

    .line 1
    iget-object p0, p0, Lqe;->a:Laae;

    .line 2
    .line 3
    invoke-static {p0}, Lkz;->j(Laae;)Lapl;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final d()Lapm;
    .locals 0

    .line 1
    iget-object p0, p0, Lqe;->a:Laae;

    .line 2
    .line 3
    invoke-static {p0}, Lkz;->k(Laae;)Lapm;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final e()Lapn;
    .locals 0

    .line 1
    iget-object p0, p0, Lqe;->a:Laae;

    .line 2
    .line 3
    invoke-static {p0}, Lkz;->l(Laae;)Lapn;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final f()Latg;
    .locals 3

    .line 1
    sget-object v0, Lwl;->a:Laka;

    .line 2
    .line 3
    sget-object v1, Latg;->a:Latg;

    .line 4
    .line 5
    const-string v2, "emptyBundle(...)"

    .line 6
    .line 7
    invoke-static {v1, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 8
    .line 9
    .line 10
    iget-object p0, p0, Lqe;->b:Labf;

    .line 11
    .line 12
    invoke-interface {p0, v0, v1}, Labf;->e(Laka;Ljava/lang/Object;)Ljava/lang/Object;

    .line 13
    .line 14
    .line 15
    return-object v1
.end method

.method public final g(Lauc;)V
    .locals 0

    .line 1
    invoke-static {p0, p1}, Lauh;->R(Lapp;Lauc;)V

    .line 2
    .line 3
    .line 4
    iget-object p0, p0, Lqe;->a:Laae;

    .line 5
    .line 6
    invoke-static {p0, p1}, Lkz;->m(Laae;Lauc;)V

    .line 7
    .line 8
    .line 9
    return-void
.end method

.method public final h()I
    .locals 0

    .line 1
    iget-object p0, p0, Lqe;->a:Laae;

    .line 2
    .line 3
    invoke-static {p0}, Lkz;->n(Laae;)I

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method

.method public final k(Ljava/lang/Class;)Ljava/lang/Object;
    .locals 0

    .line 1
    iget-object p0, p0, Lqe;->a:Laae;

    .line 2
    .line 3
    invoke-interface {p0, p1}, Laae;->k(Ljava/lang/Class;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method
