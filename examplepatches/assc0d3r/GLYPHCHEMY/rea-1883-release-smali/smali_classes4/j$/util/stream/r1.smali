.class public final Lj$/util/stream/r1;
.super Lj$/util/stream/y5;
.source "r8-map-id-e330091b53118fb9da5e1fbaad7d132a147a25dc83061139301129787340e069"


# instance fields
.field public final synthetic b:B


# direct methods
.method public synthetic constructor <init>(Lj$/util/stream/d6;B)V
    .locals 0

    .line 1
    iput-byte p2, p0, Lj$/util/stream/r1;->b:B

    .line 2
    .line 3
    invoke-direct {p0, p1}, Lj$/util/stream/y5;-><init>(Lj$/util/stream/d6;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final accept(J)V
    .locals 1

    .line 1
    iget-byte v0, p0, Lj$/util/stream/r1;->b:B

    .line 2
    .line 3
    if-eqz v0, :cond_3

    .line 4
    .line 5
    const/4 p0, 0x1

    .line 6
    if-eq v0, p0, :cond_2

    .line 7
    .line 8
    const/4 p0, 0x2

    .line 9
    if-eq v0, p0, :cond_1

    .line 10
    .line 11
    const/4 p0, 0x3

    .line 12
    if-eq v0, p0, :cond_0

    .line 13
    .line 14
    const/4 p0, 0x0

    .line 15
    invoke-interface {p0, p1, p2}, Ljava/util/function/LongPredicate;->test(J)Z

    .line 16
    .line 17
    .line 18
    throw p0

    .line 19
    :cond_0
    const/4 p0, 0x0

    .line 20
    invoke-interface {p0, p1, p2}, Ljava/util/function/LongToDoubleFunction;->applyAsDouble(J)D

    .line 21
    .line 22
    .line 23
    throw p0

    .line 24
    :cond_1
    const/4 p0, 0x0

    .line 25
    invoke-interface {p0, p1, p2}, Ljava/util/function/LongToIntFunction;->applyAsInt(J)I

    .line 26
    .line 27
    .line 28
    throw p0

    .line 29
    :cond_2
    const/4 p0, 0x0

    .line 30
    invoke-interface {p0, p1, p2}, Ljava/util/function/LongUnaryOperator;->applyAsLong(J)J

    .line 31
    .line 32
    .line 33
    throw p0

    .line 34
    :cond_3
    iget-object p0, p0, Lj$/util/stream/y5;->a:Lj$/util/stream/d6;

    .line 35
    .line 36
    long-to-double p1, p1

    .line 37
    invoke-interface {p0, p1, p2}, Lj$/util/stream/d6;->accept(D)V

    .line 38
    .line 39
    .line 40
    return-void
.end method

.method public final c(J)V
    .locals 2

    .line 1
    iget-byte v0, p0, Lj$/util/stream/r1;->b:B

    .line 2
    .line 3
    const/4 v1, 0x4

    .line 4
    if-eq v0, v1, :cond_0

    .line 5
    .line 6
    invoke-super {p0, p1, p2}, Lj$/util/stream/y5;->c(J)V

    .line 7
    .line 8
    .line 9
    goto :goto_0

    .line 10
    :cond_0
    iget-object p0, p0, Lj$/util/stream/y5;->a:Lj$/util/stream/d6;

    .line 11
    .line 12
    const-wide/16 p1, -0x1

    .line 13
    .line 14
    invoke-interface {p0, p1, p2}, Lj$/util/stream/d6;->c(J)V

    .line 15
    .line 16
    .line 17
    :goto_0
    return-void
.end method
