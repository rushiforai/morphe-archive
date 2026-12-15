.class public final Lapv;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lapt;


# instance fields
.field public final h:Larl;


# direct methods
.method public constructor <init>()V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Ljava/lang/Object;

    .line 5
    .line 6
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    new-instance v1, Larl;

    .line 10
    .line 11
    invoke-direct {v1, v0}, Larl;-><init>(Ljava/lang/Object;)V

    .line 12
    .line 13
    .line 14
    iput-object v1, p0, Lapv;->h:Larl;

    .line 15
    .line 16
    return-void
.end method


# virtual methods
.method public final synthetic V(Laqw;)Laqy;
    .locals 0

    .line 1
    invoke-static {p0, p1}, Lauh;->C(Lask;Laqw;)Laqy;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final W()Laqz;
    .locals 0

    .line 1
    sget-object p0, Lasc;->b:Lasc;

    .line 2
    .line 3
    return-object p0
.end method

.method public final synthetic a()Lato;
    .locals 2

    .line 1
    sget v0, Lapr;->a:I

    .line 2
    .line 3
    sget-object v0, Lapt;->a:Laqw;

    .line 4
    .line 5
    sget-object v1, Lato;->a:Lato;

    .line 6
    .line 7
    invoke-static {p0, v0, v1}, Lauh;->E(Lask;Laqw;Ljava/lang/Object;)Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    check-cast p0, Lato;

    .line 12
    .line 13
    return-object p0
.end method

.method public final synthetic b()Lasv;
    .locals 2

    .line 1
    sget v0, Lapr;->a:I

    .line 2
    .line 3
    sget-object v0, Lapt;->c:Laqw;

    .line 4
    .line 5
    const/4 v1, 0x0

    .line 6
    invoke-static {p0, v0, v1}, Lauh;->E(Lask;Laqw;Ljava/lang/Object;)Ljava/lang/Object;

    .line 7
    .line 8
    .line 9
    move-result-object p0

    .line 10
    check-cast p0, Lasv;

    .line 11
    .line 12
    return-object p0
.end method

.method public final synthetic m(Laqw;)Ljava/lang/Object;
    .locals 0

    .line 1
    invoke-static {p0, p1}, Lauh;->D(Lask;Laqw;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final synthetic n(Laqw;Ljava/lang/Object;)Ljava/lang/Object;
    .locals 0

    .line 1
    invoke-static {p0, p1, p2}, Lauh;->E(Lask;Laqw;Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final synthetic o(Laqw;Laqy;)Ljava/lang/Object;
    .locals 0

    .line 1
    invoke-static {p0, p1, p2}, Lauh;->F(Lask;Laqw;Laqy;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final synthetic s(Laqw;)Ljava/util/Set;
    .locals 0

    .line 1
    invoke-static {p0, p1}, Lauh;->G(Lask;Laqw;)Ljava/util/Set;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final synthetic t()Ljava/util/Set;
    .locals 0

    .line 1
    invoke-static {p0}, Lauh;->H(Lask;)Ljava/util/Set;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final synthetic u(Ljava/lang/String;Laqx;)V
    .locals 0

    .line 1
    invoke-static {p0, p2}, Lauh;->J(Lask;Laqx;)V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public final synthetic v(Laqw;)Z
    .locals 0

    .line 1
    invoke-static {p0, p1}, Lauh;->I(Lask;Laqw;)Z

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    return p0
.end method
