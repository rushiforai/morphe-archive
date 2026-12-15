.class final Lmwt;
.super Lmvl;
.source "PG"


# instance fields
.field final synthetic a:Lmwu;


# direct methods
.method public constructor <init>(Lmwu;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lmwt;->a:Lmwu;

    .line 5
    .line 6
    invoke-direct {p0}, Lmvl;-><init>()V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final c(Z)V
    .locals 4

    .line 1
    iget-object p0, p0, Lmwt;->a:Lmwu;

    .line 2
    .line 3
    invoke-virtual {p0}, Lmwu;->a()V

    .line 4
    .line 5
    .line 6
    invoke-virtual {p0}, Lmwu;->n()Z

    .line 7
    .line 8
    .line 9
    move-result p1

    .line 10
    if-eqz p1, :cond_0

    .line 11
    .line 12
    sget-object p1, Lmwu;->a:Lxhg;

    .line 13
    .line 14
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 15
    .line 16
    .line 17
    move-result-object p1

    .line 18
    check-cast p1, Lxhd;

    .line 19
    .line 20
    const/16 v0, 0xd9

    .line 21
    .line 22
    const-string v1, "AbstractPersonalizeTopBarHandler.java"

    .line 23
    .line 24
    const-string v2, "com/google/android/libraries/inputmethod/accesspoint/impl/AbstractPersonalizeTopBarHandler$1"

    .line 25
    .line 26
    const-string v3, "onAccessPointsBarClosed"

    .line 27
    .line 28
    invoke-interface {p1, v2, v3, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 29
    .line 30
    .line 31
    move-result-object p1

    .line 32
    check-cast p1, Lxhd;

    .line 33
    .line 34
    const-string v0, "access points closed before waiting banner shown"

    .line 35
    .line 36
    invoke-interface {p1, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 37
    .line 38
    .line 39
    invoke-virtual {p0}, Lmwu;->f()V

    .line 40
    .line 41
    .line 42
    :cond_0
    return-void
.end method

.method public final f(Z)V
    .locals 0

    .line 1
    iget-object p0, p0, Lmwt;->a:Lmwu;

    .line 2
    .line 3
    invoke-virtual {p0}, Lmwu;->a()V

    .line 4
    .line 5
    .line 6
    invoke-virtual {p0}, Lmwu;->f()V

    .line 7
    .line 8
    .line 9
    return-void
.end method
