.class public final Lj$/util/stream/k1;
.super Lj$/util/stream/x5;
.source "r8-map-id-e330091b53118fb9da5e1fbaad7d132a147a25dc83061139301129787340e069"


# instance fields
.field public final synthetic b:B


# direct methods
.method public synthetic constructor <init>(Lj$/util/stream/d6;B)V
    .locals 0

    .line 1
    iput-byte p2, p0, Lj$/util/stream/k1;->b:B

    .line 2
    .line 3
    invoke-direct {p0, p1}, Lj$/util/stream/x5;-><init>(Lj$/util/stream/d6;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final accept(I)V
    .locals 2

    .line 1
    iget-byte v0, p0, Lj$/util/stream/k1;->b:B

    .line 2
    .line 3
    if-eqz v0, :cond_2

    .line 4
    .line 5
    const/4 v1, 0x1

    .line 6
    if-eq v0, v1, :cond_1

    .line 7
    .line 8
    const/4 p0, 0x2

    .line 9
    if-eq v0, p0, :cond_0

    .line 10
    .line 11
    const/4 p0, 0x0

    .line 12
    invoke-interface {p0, p1}, Ljava/util/function/IntToDoubleFunction;->applyAsDouble(I)D

    .line 13
    .line 14
    .line 15
    throw p0

    .line 16
    :cond_0
    const/4 p0, 0x0

    .line 17
    invoke-interface {p0, p1}, Ljava/util/function/IntToLongFunction;->applyAsLong(I)J

    .line 18
    .line 19
    .line 20
    throw p0

    .line 21
    :cond_1
    iget-object p0, p0, Lj$/util/stream/x5;->a:Lj$/util/stream/d6;

    .line 22
    .line 23
    int-to-double v0, p1

    .line 24
    invoke-interface {p0, v0, v1}, Lj$/util/stream/d6;->accept(D)V

    .line 25
    .line 26
    .line 27
    goto :goto_0

    .line 28
    :cond_2
    iget-object p0, p0, Lj$/util/stream/x5;->a:Lj$/util/stream/d6;

    .line 29
    .line 30
    int-to-long v0, p1

    .line 31
    invoke-interface {p0, v0, v1}, Lj$/util/stream/d6;->accept(J)V

    .line 32
    .line 33
    .line 34
    :goto_0
    return-void
.end method
