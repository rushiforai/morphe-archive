.class public final Lj$/util/stream/t1;
.super Lj$/util/stream/v1;
.source "r8-map-id-e330091b53118fb9da5e1fbaad7d132a147a25dc83061139301129787340e069"


# instance fields
.field public final synthetic m:B

.field public final synthetic n:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Lj$/util/stream/w1;Ljava/util/function/LongConsumer;)V
    .locals 1

    .line 1
    const/4 v0, 0x1

    .line 2
    iput-byte v0, p0, Lj$/util/stream/t1;->m:B

    .line 3
    .line 4
    iput-object p2, p0, Lj$/util/stream/t1;->n:Ljava/lang/Object;

    .line 5
    .line 6
    const/4 p2, 0x0

    .line 7
    invoke-direct {p0, p1, p2, v0}, Lj$/util/stream/v1;-><init>(Lj$/util/stream/a;IB)V

    .line 8
    .line 9
    .line 10
    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Lj$/util/stream/a;IB)V
    .locals 0

    .line 11
    iput-byte p4, p0, Lj$/util/stream/t1;->m:B

    iput-object p1, p0, Lj$/util/stream/t1;->n:Ljava/lang/Object;

    const/4 p1, 0x1

    invoke-direct {p0, p2, p3, p1}, Lj$/util/stream/v1;-><init>(Lj$/util/stream/a;IB)V

    return-void
.end method


# virtual methods
.method public final I(ILj$/util/stream/d6;)Lj$/util/stream/d6;
    .locals 1

    .line 1
    iget-object p1, p0, Lj$/util/stream/t1;->n:Ljava/lang/Object;

    .line 2
    .line 3
    iget-byte p0, p0, Lj$/util/stream/t1;->m:B

    .line 4
    .line 5
    if-eqz p0, :cond_2

    .line 6
    .line 7
    const/4 v0, 0x1

    .line 8
    if-eq p0, v0, :cond_1

    .line 9
    .line 10
    const/4 v0, 0x2

    .line 11
    if-eq p0, v0, :cond_0

    .line 12
    .line 13
    new-instance p0, Lj$/util/stream/n5;

    .line 14
    .line 15
    check-cast p1, Ljava/util/function/ToLongFunction;

    .line 16
    .line 17
    const/4 v0, 0x4

    .line 18
    invoke-direct {p0, p1, p2, v0}, Lj$/util/stream/n5;-><init>(Ljava/lang/Object;Lj$/util/stream/d6;B)V

    .line 19
    .line 20
    .line 21
    goto :goto_0

    .line 22
    :cond_0
    new-instance p0, Lj$/util/stream/m5;

    .line 23
    .line 24
    check-cast p1, Lj$/util/stream/i0;

    .line 25
    .line 26
    invoke-direct {p0, p2, p1}, Lj$/util/stream/m5;-><init>(Lj$/util/stream/d6;Lj$/util/stream/i0;)V

    .line 27
    .line 28
    .line 29
    goto :goto_0

    .line 30
    :cond_1
    new-instance p0, Lj$/util/stream/q1;

    .line 31
    .line 32
    check-cast p1, Ljava/util/function/LongConsumer;

    .line 33
    .line 34
    invoke-direct {p0, p1, p2, v0}, Lj$/util/stream/q1;-><init>(Ljava/lang/Object;Lj$/util/stream/d6;B)V

    .line 35
    .line 36
    .line 37
    goto :goto_0

    .line 38
    :cond_2
    new-instance p0, Lj$/util/stream/s1;

    .line 39
    .line 40
    check-cast p1, Lj$/util/stream/i0;

    .line 41
    .line 42
    invoke-direct {p0, p2, p1}, Lj$/util/stream/s1;-><init>(Lj$/util/stream/d6;Lj$/util/stream/i0;)V

    .line 43
    .line 44
    .line 45
    :goto_0
    return-object p0
.end method
