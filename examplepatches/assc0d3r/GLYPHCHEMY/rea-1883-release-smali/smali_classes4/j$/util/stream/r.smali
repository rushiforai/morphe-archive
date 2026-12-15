.class public final Lj$/util/stream/r;
.super Lj$/util/stream/u5;
.source "r8-map-id-e330091b53118fb9da5e1fbaad7d132a147a25dc83061139301129787340e069"


# instance fields
.field public final synthetic m:B

.field public final synthetic n:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Lj$/util/stream/v5;Ljava/util/function/Consumer;)V
    .locals 1

    .line 1
    const/4 v0, 0x3

    .line 2
    iput-byte v0, p0, Lj$/util/stream/r;->m:B

    .line 3
    .line 4
    iput-object p2, p0, Lj$/util/stream/r;->n:Ljava/lang/Object;

    .line 5
    .line 6
    const/4 p2, 0x1

    .line 7
    const/4 v0, 0x0

    .line 8
    invoke-direct {p0, p1, v0, p2}, Lj$/util/stream/u5;-><init>(Lj$/util/stream/a;IB)V

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Lj$/util/stream/a;IB)V
    .locals 0

    .line 12
    iput-byte p4, p0, Lj$/util/stream/r;->m:B

    iput-object p1, p0, Lj$/util/stream/r;->n:Ljava/lang/Object;

    const/4 p1, 0x1

    invoke-direct {p0, p2, p3, p1}, Lj$/util/stream/u5;-><init>(Lj$/util/stream/a;IB)V

    return-void
.end method


# virtual methods
.method public final I(ILj$/util/stream/d6;)Lj$/util/stream/d6;
    .locals 1

    .line 1
    iget-byte p1, p0, Lj$/util/stream/r;->m:B

    .line 2
    .line 3
    if-eqz p1, :cond_3

    .line 4
    .line 5
    const/4 v0, 0x1

    .line 6
    if-eq p1, v0, :cond_2

    .line 7
    .line 8
    const/4 v0, 0x2

    .line 9
    if-eq p1, v0, :cond_1

    .line 10
    .line 11
    const/4 v0, 0x3

    .line 12
    iget-object p0, p0, Lj$/util/stream/r;->n:Ljava/lang/Object;

    .line 13
    .line 14
    if-eq p1, v0, :cond_0

    .line 15
    .line 16
    new-instance p1, Lj$/util/stream/n5;

    .line 17
    .line 18
    check-cast p0, Ljava/util/function/Predicate;

    .line 19
    .line 20
    const/4 v0, 0x1

    .line 21
    invoke-direct {p1, p0, p2, v0}, Lj$/util/stream/n5;-><init>(Ljava/lang/Object;Lj$/util/stream/d6;B)V

    .line 22
    .line 23
    .line 24
    goto :goto_0

    .line 25
    :cond_0
    new-instance p1, Lj$/util/stream/n5;

    .line 26
    .line 27
    check-cast p0, Ljava/util/function/Consumer;

    .line 28
    .line 29
    const/4 v0, 0x0

    .line 30
    invoke-direct {p1, p0, p2, v0}, Lj$/util/stream/n5;-><init>(Ljava/lang/Object;Lj$/util/stream/d6;B)V

    .line 31
    .line 32
    .line 33
    goto :goto_0

    .line 34
    :cond_1
    new-instance p1, Lj$/util/stream/q1;

    .line 35
    .line 36
    iget-object p0, p0, Lj$/util/stream/r;->n:Ljava/lang/Object;

    .line 37
    .line 38
    check-cast p0, Ljava/util/function/LongFunction;

    .line 39
    .line 40
    const/4 v0, 0x0

    .line 41
    invoke-direct {p1, p0, p2, v0}, Lj$/util/stream/q1;-><init>(Ljava/lang/Object;Lj$/util/stream/d6;B)V

    .line 42
    .line 43
    .line 44
    goto :goto_0

    .line 45
    :cond_2
    new-instance p1, Lj$/util/stream/i1;

    .line 46
    .line 47
    iget-object p0, p0, Lj$/util/stream/r;->n:Ljava/lang/Object;

    .line 48
    .line 49
    check-cast p0, Ljava/util/function/IntFunction;

    .line 50
    .line 51
    const/4 v0, 0x0

    .line 52
    invoke-direct {p1, p0, p2, v0}, Lj$/util/stream/i1;-><init>(Ljava/lang/Object;Lj$/util/stream/d6;B)V

    .line 53
    .line 54
    .line 55
    goto :goto_0

    .line 56
    :cond_3
    new-instance p1, Lj$/util/stream/p;

    .line 57
    .line 58
    iget-object p0, p0, Lj$/util/stream/r;->n:Ljava/lang/Object;

    .line 59
    .line 60
    check-cast p0, Ljava/util/function/DoubleFunction;

    .line 61
    .line 62
    const/4 v0, 0x0

    .line 63
    invoke-direct {p1, p0, p2, v0}, Lj$/util/stream/p;-><init>(Ljava/lang/Object;Lj$/util/stream/d6;B)V

    .line 64
    .line 65
    .line 66
    :goto_0
    return-object p1
.end method
