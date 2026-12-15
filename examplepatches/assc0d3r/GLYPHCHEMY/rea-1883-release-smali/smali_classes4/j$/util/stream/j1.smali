.class public final Lj$/util/stream/j1;
.super Lj$/util/stream/n1;
.source "r8-map-id-e330091b53118fb9da5e1fbaad7d132a147a25dc83061139301129787340e069"


# instance fields
.field public final synthetic m:B

.field public final synthetic n:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Lj$/util/stream/o1;Ljava/util/function/IntConsumer;)V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-byte v0, p0, Lj$/util/stream/j1;->m:B

    .line 3
    .line 4
    iput-object p2, p0, Lj$/util/stream/j1;->n:Ljava/lang/Object;

    .line 5
    .line 6
    const/4 p2, 0x1

    .line 7
    invoke-direct {p0, p1, v0, p2}, Lj$/util/stream/n1;-><init>(Lj$/util/stream/a;IB)V

    .line 8
    .line 9
    .line 10
    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Lj$/util/stream/a;IB)V
    .locals 0

    .line 11
    iput-byte p4, p0, Lj$/util/stream/j1;->m:B

    iput-object p1, p0, Lj$/util/stream/j1;->n:Ljava/lang/Object;

    const/4 p1, 0x1

    invoke-direct {p0, p2, p3, p1}, Lj$/util/stream/n1;-><init>(Lj$/util/stream/a;IB)V

    return-void
.end method


# virtual methods
.method public final I(ILj$/util/stream/d6;)Lj$/util/stream/d6;
    .locals 2

    .line 1
    const/4 p1, 0x1

    .line 2
    iget-object v0, p0, Lj$/util/stream/j1;->n:Ljava/lang/Object;

    .line 3
    .line 4
    iget-byte p0, p0, Lj$/util/stream/j1;->m:B

    .line 5
    .line 6
    if-eqz p0, :cond_4

    .line 7
    .line 8
    const/4 v1, 0x2

    .line 9
    if-eq p0, p1, :cond_3

    .line 10
    .line 11
    if-eq p0, v1, :cond_2

    .line 12
    .line 13
    const/4 p1, 0x3

    .line 14
    if-eq p0, p1, :cond_1

    .line 15
    .line 16
    const/4 v1, 0x4

    .line 17
    if-eq p0, v1, :cond_0

    .line 18
    .line 19
    new-instance p0, Lj$/util/stream/r5;

    .line 20
    .line 21
    check-cast v0, Ljava/util/function/Function;

    .line 22
    .line 23
    invoke-direct {p0, p2, v0}, Lj$/util/stream/r5;-><init>(Lj$/util/stream/d6;Ljava/util/function/Function;)V

    .line 24
    .line 25
    .line 26
    goto :goto_0

    .line 27
    :cond_0
    new-instance p0, Lj$/util/stream/n5;

    .line 28
    .line 29
    check-cast v0, Ljava/util/function/ToIntFunction;

    .line 30
    .line 31
    invoke-direct {p0, v0, p2, p1}, Lj$/util/stream/n5;-><init>(Ljava/lang/Object;Lj$/util/stream/d6;B)V

    .line 32
    .line 33
    .line 34
    goto :goto_0

    .line 35
    :cond_1
    new-instance p0, Lj$/util/stream/i1;

    .line 36
    .line 37
    check-cast v0, Ljava/util/function/IntPredicate;

    .line 38
    .line 39
    invoke-direct {p0, v0, p2, p1}, Lj$/util/stream/i1;-><init>(Ljava/lang/Object;Lj$/util/stream/d6;B)V

    .line 40
    .line 41
    .line 42
    goto :goto_0

    .line 43
    :cond_2
    new-instance p0, Lj$/util/stream/l1;

    .line 44
    .line 45
    check-cast v0, Lj$/util/stream/i0;

    .line 46
    .line 47
    invoke-direct {p0, p2, v0}, Lj$/util/stream/l1;-><init>(Lj$/util/stream/d6;Lj$/util/stream/i0;)V

    .line 48
    .line 49
    .line 50
    goto :goto_0

    .line 51
    :cond_3
    new-instance p0, Lj$/util/stream/i1;

    .line 52
    .line 53
    check-cast v0, Ljava/util/function/IntUnaryOperator;

    .line 54
    .line 55
    invoke-direct {p0, v0, p2, v1}, Lj$/util/stream/i1;-><init>(Ljava/lang/Object;Lj$/util/stream/d6;B)V

    .line 56
    .line 57
    .line 58
    goto :goto_0

    .line 59
    :cond_4
    new-instance p0, Lj$/util/stream/i1;

    .line 60
    .line 61
    check-cast v0, Ljava/util/function/IntConsumer;

    .line 62
    .line 63
    invoke-direct {p0, v0, p2, p1}, Lj$/util/stream/i1;-><init>(Ljava/lang/Object;Lj$/util/stream/d6;B)V

    .line 64
    .line 65
    .line 66
    :goto_0
    return-object p0
.end method
