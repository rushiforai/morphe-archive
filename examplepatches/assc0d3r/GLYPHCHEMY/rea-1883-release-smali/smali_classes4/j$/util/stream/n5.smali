.class public final Lj$/util/stream/n5;
.super Lj$/util/stream/z5;
.source "r8-map-id-e330091b53118fb9da5e1fbaad7d132a147a25dc83061139301129787340e069"


# instance fields
.field public final synthetic b:B

.field public final synthetic c:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;Lj$/util/stream/d6;B)V
    .locals 0

    .line 1
    iput-byte p3, p0, Lj$/util/stream/n5;->b:B

    .line 2
    .line 3
    iput-object p1, p0, Lj$/util/stream/n5;->c:Ljava/lang/Object;

    .line 4
    .line 5
    invoke-direct {p0, p2}, Lj$/util/stream/z5;-><init>(Lj$/util/stream/d6;)V

    .line 6
    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final accept(Ljava/lang/Object;)V
    .locals 3

    .line 1
    iget-byte v0, p0, Lj$/util/stream/n5;->b:B

    .line 2
    .line 3
    if-eqz v0, :cond_4

    .line 4
    .line 5
    const/4 v1, 0x1

    .line 6
    if-eq v0, v1, :cond_3

    .line 7
    .line 8
    const/4 v1, 0x2

    .line 9
    if-eq v0, v1, :cond_2

    .line 10
    .line 11
    const/4 v1, 0x3

    .line 12
    if-eq v0, v1, :cond_1

    .line 13
    .line 14
    const/4 v1, 0x4

    .line 15
    iget-object v2, p0, Lj$/util/stream/z5;->a:Lj$/util/stream/d6;

    .line 16
    .line 17
    if-eq v0, v1, :cond_0

    .line 18
    .line 19
    iget-object p0, p0, Lj$/util/stream/n5;->c:Ljava/lang/Object;

    .line 20
    .line 21
    check-cast p0, Ljava/util/function/ToDoubleFunction;

    .line 22
    .line 23
    invoke-interface {p0, p1}, Ljava/util/function/ToDoubleFunction;->applyAsDouble(Ljava/lang/Object;)D

    .line 24
    .line 25
    .line 26
    move-result-wide p0

    .line 27
    invoke-interface {v2, p0, p1}, Lj$/util/stream/d6;->accept(D)V

    .line 28
    .line 29
    .line 30
    goto :goto_0

    .line 31
    :cond_0
    iget-object p0, p0, Lj$/util/stream/n5;->c:Ljava/lang/Object;

    .line 32
    .line 33
    check-cast p0, Ljava/util/function/ToLongFunction;

    .line 34
    .line 35
    invoke-interface {p0, p1}, Ljava/util/function/ToLongFunction;->applyAsLong(Ljava/lang/Object;)J

    .line 36
    .line 37
    .line 38
    move-result-wide p0

    .line 39
    invoke-interface {v2, p0, p1}, Lj$/util/stream/d6;->accept(J)V

    .line 40
    .line 41
    .line 42
    goto :goto_0

    .line 43
    :cond_1
    iget-object v0, p0, Lj$/util/stream/n5;->c:Ljava/lang/Object;

    .line 44
    .line 45
    check-cast v0, Ljava/util/function/ToIntFunction;

    .line 46
    .line 47
    invoke-interface {v0, p1}, Ljava/util/function/ToIntFunction;->applyAsInt(Ljava/lang/Object;)I

    .line 48
    .line 49
    .line 50
    move-result p1

    .line 51
    iget-object p0, p0, Lj$/util/stream/z5;->a:Lj$/util/stream/d6;

    .line 52
    .line 53
    invoke-interface {p0, p1}, Lj$/util/stream/d6;->accept(I)V

    .line 54
    .line 55
    .line 56
    goto :goto_0

    .line 57
    :cond_2
    iget-object v0, p0, Lj$/util/stream/n5;->c:Ljava/lang/Object;

    .line 58
    .line 59
    check-cast v0, Ljava/util/function/Function;

    .line 60
    .line 61
    invoke-interface {v0, p1}, Ljava/util/function/Function;->apply(Ljava/lang/Object;)Ljava/lang/Object;

    .line 62
    .line 63
    .line 64
    move-result-object p1

    .line 65
    iget-object p0, p0, Lj$/util/stream/z5;->a:Lj$/util/stream/d6;

    .line 66
    .line 67
    invoke-interface {p0, p1}, Ljava/util/function/Consumer;->accept(Ljava/lang/Object;)V

    .line 68
    .line 69
    .line 70
    goto :goto_0

    .line 71
    :cond_3
    iget-object v0, p0, Lj$/util/stream/n5;->c:Ljava/lang/Object;

    .line 72
    .line 73
    check-cast v0, Ljava/util/function/Predicate;

    .line 74
    .line 75
    invoke-interface {v0, p1}, Ljava/util/function/Predicate;->test(Ljava/lang/Object;)Z

    .line 76
    .line 77
    .line 78
    move-result v0

    .line 79
    if-eqz v0, :cond_5

    .line 80
    .line 81
    iget-object p0, p0, Lj$/util/stream/z5;->a:Lj$/util/stream/d6;

    .line 82
    .line 83
    invoke-interface {p0, p1}, Ljava/util/function/Consumer;->accept(Ljava/lang/Object;)V

    .line 84
    .line 85
    .line 86
    goto :goto_0

    .line 87
    :cond_4
    iget-object v0, p0, Lj$/util/stream/n5;->c:Ljava/lang/Object;

    .line 88
    .line 89
    check-cast v0, Ljava/util/function/Consumer;

    .line 90
    .line 91
    invoke-interface {v0, p1}, Ljava/util/function/Consumer;->accept(Ljava/lang/Object;)V

    .line 92
    .line 93
    .line 94
    iget-object p0, p0, Lj$/util/stream/z5;->a:Lj$/util/stream/d6;

    .line 95
    .line 96
    invoke-interface {p0, p1}, Ljava/util/function/Consumer;->accept(Ljava/lang/Object;)V

    .line 97
    .line 98
    .line 99
    :cond_5
    :goto_0
    return-void
.end method

.method public final c(J)V
    .locals 2

    .line 1
    iget-byte v0, p0, Lj$/util/stream/n5;->b:B

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    if-eq v0, v1, :cond_0

    .line 5
    .line 6
    invoke-super {p0, p1, p2}, Lj$/util/stream/z5;->c(J)V

    .line 7
    .line 8
    .line 9
    goto :goto_0

    .line 10
    :cond_0
    iget-object p0, p0, Lj$/util/stream/z5;->a:Lj$/util/stream/d6;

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
