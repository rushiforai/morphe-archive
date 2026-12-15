.class public final Lj$/util/stream/i1;
.super Lj$/util/stream/x5;
.source "r8-map-id-e330091b53118fb9da5e1fbaad7d132a147a25dc83061139301129787340e069"


# instance fields
.field public final synthetic b:B

.field public final synthetic c:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;Lj$/util/stream/d6;B)V
    .locals 0

    .line 1
    iput-byte p3, p0, Lj$/util/stream/i1;->b:B

    .line 2
    .line 3
    iput-object p1, p0, Lj$/util/stream/i1;->c:Ljava/lang/Object;

    .line 4
    .line 5
    invoke-direct {p0, p2}, Lj$/util/stream/x5;-><init>(Lj$/util/stream/d6;)V

    .line 6
    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final accept(I)V
    .locals 2

    .line 1
    iget-byte v0, p0, Lj$/util/stream/i1;->b:B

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
    const/4 v1, 0x2

    .line 9
    if-eq v0, v1, :cond_0

    .line 10
    .line 11
    iget-object v0, p0, Lj$/util/stream/i1;->c:Ljava/lang/Object;

    .line 12
    .line 13
    check-cast v0, Ljava/util/function/IntPredicate;

    .line 14
    .line 15
    invoke-interface {v0, p1}, Ljava/util/function/IntPredicate;->test(I)Z

    .line 16
    .line 17
    .line 18
    move-result v0

    .line 19
    if-eqz v0, :cond_3

    .line 20
    .line 21
    iget-object p0, p0, Lj$/util/stream/x5;->a:Lj$/util/stream/d6;

    .line 22
    .line 23
    invoke-interface {p0, p1}, Lj$/util/stream/d6;->accept(I)V

    .line 24
    .line 25
    .line 26
    goto :goto_0

    .line 27
    :cond_0
    iget-object v0, p0, Lj$/util/stream/i1;->c:Ljava/lang/Object;

    .line 28
    .line 29
    check-cast v0, Ljava/util/function/IntUnaryOperator;

    .line 30
    .line 31
    invoke-interface {v0, p1}, Ljava/util/function/IntUnaryOperator;->applyAsInt(I)I

    .line 32
    .line 33
    .line 34
    move-result p1

    .line 35
    iget-object p0, p0, Lj$/util/stream/x5;->a:Lj$/util/stream/d6;

    .line 36
    .line 37
    invoke-interface {p0, p1}, Lj$/util/stream/d6;->accept(I)V

    .line 38
    .line 39
    .line 40
    goto :goto_0

    .line 41
    :cond_1
    iget-object v0, p0, Lj$/util/stream/i1;->c:Ljava/lang/Object;

    .line 42
    .line 43
    check-cast v0, Ljava/util/function/IntConsumer;

    .line 44
    .line 45
    invoke-interface {v0, p1}, Ljava/util/function/IntConsumer;->accept(I)V

    .line 46
    .line 47
    .line 48
    iget-object p0, p0, Lj$/util/stream/x5;->a:Lj$/util/stream/d6;

    .line 49
    .line 50
    invoke-interface {p0, p1}, Lj$/util/stream/d6;->accept(I)V

    .line 51
    .line 52
    .line 53
    goto :goto_0

    .line 54
    :cond_2
    iget-object v0, p0, Lj$/util/stream/i1;->c:Ljava/lang/Object;

    .line 55
    .line 56
    check-cast v0, Ljava/util/function/IntFunction;

    .line 57
    .line 58
    invoke-interface {v0, p1}, Ljava/util/function/IntFunction;->apply(I)Ljava/lang/Object;

    .line 59
    .line 60
    .line 61
    move-result-object p1

    .line 62
    iget-object p0, p0, Lj$/util/stream/x5;->a:Lj$/util/stream/d6;

    .line 63
    .line 64
    invoke-interface {p0, p1}, Ljava/util/function/Consumer;->accept(Ljava/lang/Object;)V

    .line 65
    .line 66
    .line 67
    :cond_3
    :goto_0
    return-void
.end method

.method public final c(J)V
    .locals 2

    .line 1
    iget-byte v0, p0, Lj$/util/stream/i1;->b:B

    .line 2
    .line 3
    const/4 v1, 0x3

    .line 4
    if-eq v0, v1, :cond_0

    .line 5
    .line 6
    invoke-super {p0, p1, p2}, Lj$/util/stream/x5;->c(J)V

    .line 7
    .line 8
    .line 9
    goto :goto_0

    .line 10
    :cond_0
    iget-object p0, p0, Lj$/util/stream/x5;->a:Lj$/util/stream/d6;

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
