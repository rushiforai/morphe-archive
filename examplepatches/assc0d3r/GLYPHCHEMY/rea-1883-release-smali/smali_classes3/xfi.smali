.class final Lxfi;
.super Lxdj;
.source "PG"


# instance fields
.field final synthetic b:Lxfj;


# direct methods
.method public constructor <init>(Lxfj;Ljava/util/Map;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lxfi;->b:Lxfj;

    .line 5
    .line 6
    invoke-direct {p0, p2}, Lxdj;-><init>(Ljava/util/Map;)V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final removeAll(Ljava/util/Collection;)Z
    .locals 2

    .line 1
    new-instance v0, Lwrp;

    .line 2
    .line 3
    invoke-direct {v0, p1}, Lwrp;-><init>(Ljava/util/Collection;)V

    .line 4
    .line 5
    .line 6
    new-instance p1, Lvnj;

    .line 7
    .line 8
    const/4 v1, 0x6

    .line 9
    invoke-direct {p1, v1}, Lvnj;-><init>(I)V

    .line 10
    .line 11
    .line 12
    new-instance v1, Lwro;

    .line 13
    .line 14
    invoke-direct {v1, v0, p1}, Lwro;-><init>(Lwrm;Lwqz;)V

    .line 15
    .line 16
    .line 17
    iget-object p0, p0, Lxfi;->b:Lxfj;

    .line 18
    .line 19
    invoke-virtual {p0, v1}, Lxfj;->a(Lwrm;)Z

    .line 20
    .line 21
    .line 22
    move-result p0

    .line 23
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
    const/4 v1, 0x6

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
    iget-object p0, p0, Lxfi;->b:Lxfj;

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
