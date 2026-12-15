.class final Lxff;
.super Lxdi;
.source "PG"


# instance fields
.field final synthetic a:Lxfj;


# direct methods
.method public constructor <init>(Lxfj;Ljava/util/Map;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lxff;->a:Lxfj;

    .line 5
    .line 6
    invoke-direct {p0, p2}, Lxdi;-><init>(Ljava/util/Map;)V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final remove(Ljava/lang/Object;)Z
    .locals 0

    .line 1
    iget-object p0, p0, Lxff;->a:Lxfj;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Lxfj;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    if-eqz p0, :cond_0

    .line 8
    .line 9
    const/4 p0, 0x1

    .line 10
    goto :goto_0

    .line 11
    :cond_0
    const/4 p0, 0x0

    .line 12
    :goto_0
    return p0
.end method

.method public final retainAll(Ljava/util/Collection;)Z
    .locals 2

    .line 1
    new-instance v0, Lwrp;

    .line 2
    .line 3
    invoke-direct {v0, p1}, Lwrp;-><init>(Ljava/util/Collection;)V

    .line 4
    .line 5
    .line 6
    new-instance p1, Lwrr;

    .line 7
    .line 8
    invoke-direct {p1, v0}, Lwrr;-><init>(Lwrm;)V

    .line 9
    .line 10
    .line 11
    new-instance v0, Lvnj;

    .line 12
    .line 13
    const/4 v1, 0x5

    .line 14
    invoke-direct {v0, v1}, Lvnj;-><init>(I)V

    .line 15
    .line 16
    .line 17
    new-instance v1, Lwro;

    .line 18
    .line 19
    invoke-direct {v1, p1, v0}, Lwro;-><init>(Lwrm;Lwqz;)V

    .line 20
    .line 21
    .line 22
    iget-object p0, p0, Lxff;->a:Lxfj;

    .line 23
    .line 24
    invoke-virtual {p0, v1}, Lxfj;->a(Lwrm;)Z

    .line 25
    .line 26
    .line 27
    move-result p0

    .line 28
    return p0
.end method
