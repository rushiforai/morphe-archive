.class public final Lnry;
.super La;
.source "PG"


# instance fields
.field private final a:Lreh;

.field private final b:Lwsj;


# direct methods
.method public constructor <init>(Lreh;Lwsj;)V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    invoke-direct {p0, v0}, La;-><init>([B)V

    .line 3
    .line 4
    .line 5
    iput-object p1, p0, Lnry;->a:Lreh;

    .line 6
    .line 7
    iput-object p2, p0, Lnry;->b:Lwsj;

    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final bp(II)V
    .locals 2

    .line 1
    iget-object p1, p0, Lnry;->a:Lreh;

    .line 2
    .line 3
    invoke-virtual {p1}, Lreh;->B()Lj$/util/stream/Stream;

    .line 4
    .line 5
    .line 6
    move-result-object p2

    .line 7
    new-instance v0, Lkam;

    .line 8
    .line 9
    const/16 v1, 0x14

    .line 10
    .line 11
    invoke-direct {v0, v1}, Lkam;-><init>(I)V

    .line 12
    .line 13
    .line 14
    invoke-interface {p2, v0}, Lj$/util/stream/Stream;->noneMatch(Ljava/util/function/Predicate;)Z

    .line 15
    .line 16
    .line 17
    move-result p2

    .line 18
    if-eqz p2, :cond_0

    .line 19
    .line 20
    iget-object p0, p0, Lnry;->b:Lwsj;

    .line 21
    .line 22
    const/4 p2, 0x1

    .line 23
    new-array p2, p2, [Lnsd;

    .line 24
    .line 25
    invoke-interface {p0}, Lwsj;->get()Ljava/lang/Object;

    .line 26
    .line 27
    .line 28
    move-result-object p0

    .line 29
    check-cast p0, Lnsd;

    .line 30
    .line 31
    const/4 v0, 0x0

    .line 32
    aput-object p0, p2, v0

    .line 33
    .line 34
    const-class p0, Lnsd;

    .line 35
    .line 36
    invoke-virtual {p1, p0, p2}, Lreh;->U(Ljava/lang/Class;[Ljava/lang/Object;)V

    .line 37
    .line 38
    .line 39
    :cond_0
    return-void
.end method
