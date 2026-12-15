.class public final Lj$/util/stream/i0;
.super Ljava/lang/Object;
.source "r8-map-id-e330091b53118fb9da5e1fbaad7d132a147a25dc83061139301129787340e069"

# interfaces
.implements Ljava/util/function/DoubleFunction;
.implements Ljava/util/function/Function;
.implements Ljava/util/function/IntFunction;
.implements Ljava/util/function/LongFunction;


# instance fields
.field public a:Ljava/lang/Object;


# virtual methods
.method public final synthetic andThen(Ljava/util/function/Function;)Ljava/util/function/Function;
    .locals 0

    .line 1
    invoke-static {p0, p1}, Lj$/util/function/Function$-CC;->$default$andThen(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/function/Function;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final apply(D)Ljava/lang/Object;
    .locals 0

    .line 116
    iget-object p0, p0, Lj$/util/stream/i0;->a:Ljava/lang/Object;

    check-cast p0, Ljava/util/function/DoubleFunction;

    invoke-interface {p0, p1, p2}, Ljava/util/function/DoubleFunction;->apply(D)Ljava/lang/Object;

    move-result-object p0

    const/4 p1, 0x0

    if-eqz p0, :cond_1

    .line 117
    instance-of p2, p0, Lj$/util/stream/DoubleStream;

    if-eqz p2, :cond_0

    .line 118
    check-cast p0, Lj$/util/stream/DoubleStream;

    .line 119
    invoke-static {p0}, Lj$/util/stream/a0;->e(Lj$/util/stream/DoubleStream;)Ljava/util/stream/DoubleStream;

    move-result-object p1

    goto :goto_0

    .line 120
    :cond_0
    instance-of p2, p0, Ljava/util/stream/DoubleStream;

    if-eqz p2, :cond_2

    .line 121
    check-cast p0, Ljava/util/stream/DoubleStream;

    .line 122
    invoke-static {p0}, Lj$/util/stream/z;->e(Ljava/util/stream/DoubleStream;)Lj$/util/stream/DoubleStream;

    move-result-object p1

    :cond_1
    :goto_0
    return-object p1

    .line 123
    :cond_2
    const-string p2, "java.util.stream.DoubleStream"

    invoke-virtual {p0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    move-result-object p0

    invoke-static {p2, p0}, Lj$/util/e;->a(Ljava/lang/String;Ljava/io/Serializable;)V

    throw p1
.end method

.method public final apply(I)Ljava/lang/Object;
    .locals 1

    .line 110
    iget-object p0, p0, Lj$/util/stream/i0;->a:Ljava/lang/Object;

    check-cast p0, Ljava/util/function/IntFunction;

    invoke-interface {p0, p1}, Ljava/util/function/IntFunction;->apply(I)Ljava/lang/Object;

    move-result-object p0

    const/4 p1, 0x0

    if-eqz p0, :cond_1

    .line 111
    instance-of v0, p0, Lj$/util/stream/IntStream;

    if-eqz v0, :cond_0

    .line 112
    check-cast p0, Lj$/util/stream/IntStream;

    invoke-static {p0}, Lj$/util/stream/p1;->e(Lj$/util/stream/IntStream;)Ljava/util/stream/IntStream;

    move-result-object p1

    goto :goto_0

    .line 113
    :cond_0
    instance-of v0, p0, Ljava/util/stream/IntStream;

    if-eqz v0, :cond_2

    .line 114
    check-cast p0, Ljava/util/stream/IntStream;

    invoke-static {p0}, Lj$/util/stream/IntStream$VivifiedWrapper;->convert(Ljava/util/stream/IntStream;)Lj$/util/stream/IntStream;

    move-result-object p1

    :cond_1
    :goto_0
    return-object p1

    .line 115
    :cond_2
    const-string v0, "java.util.stream.IntStream"

    invoke-virtual {p0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    move-result-object p0

    invoke-static {v0, p0}, Lj$/util/e;->a(Ljava/lang/String;Ljava/io/Serializable;)V

    throw p1
.end method

.method public final apply(J)Ljava/lang/Object;
    .locals 0

    .line 124
    iget-object p0, p0, Lj$/util/stream/i0;->a:Ljava/lang/Object;

    check-cast p0, Ljava/util/function/LongFunction;

    invoke-interface {p0, p1, p2}, Ljava/util/function/LongFunction;->apply(J)Ljava/lang/Object;

    move-result-object p0

    const/4 p1, 0x0

    if-eqz p0, :cond_1

    .line 125
    instance-of p2, p0, Lj$/util/stream/LongStream;

    if-eqz p2, :cond_0

    .line 126
    check-cast p0, Lj$/util/stream/LongStream;

    .line 127
    invoke-static {p0}, Lj$/util/stream/y1;->e(Lj$/util/stream/LongStream;)Ljava/util/stream/LongStream;

    move-result-object p1

    goto :goto_0

    .line 128
    :cond_0
    instance-of p2, p0, Ljava/util/stream/LongStream;

    if-eqz p2, :cond_2

    .line 129
    check-cast p0, Ljava/util/stream/LongStream;

    invoke-static {p0}, Lj$/util/stream/x1;->e(Ljava/util/stream/LongStream;)Lj$/util/stream/LongStream;

    move-result-object p1

    :cond_1
    :goto_0
    return-object p1

    .line 130
    :cond_2
    const-string p2, "java.util.stream.LongStream"

    invoke-virtual {p0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    move-result-object p0

    invoke-static {p2, p0}, Lj$/util/e;->a(Ljava/lang/String;Ljava/io/Serializable;)V

    throw p1
.end method

.method public final apply(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 1

    .line 1
    iget-object p0, p0, Lj$/util/stream/i0;->a:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast p0, Ljava/util/function/Function;

    .line 4
    .line 5
    invoke-interface {p0, p1}, Ljava/util/function/Function;->apply(Ljava/lang/Object;)Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    const/4 p1, 0x0

    .line 10
    if-eqz p0, :cond_7

    .line 11
    .line 12
    instance-of v0, p0, Lj$/util/stream/Stream;

    .line 13
    .line 14
    if-eqz v0, :cond_0

    .line 15
    .line 16
    check-cast p0, Lj$/util/stream/Stream;

    .line 17
    .line 18
    invoke-static {p0}, Lj$/util/stream/q7;->e(Lj$/util/stream/Stream;)Ljava/util/stream/Stream;

    .line 19
    .line 20
    .line 21
    move-result-object p1

    .line 22
    goto :goto_0

    .line 23
    :cond_0
    instance-of v0, p0, Ljava/util/stream/Stream;

    .line 24
    .line 25
    if-eqz v0, :cond_1

    .line 26
    .line 27
    check-cast p0, Ljava/util/stream/Stream;

    .line 28
    .line 29
    invoke-static {p0}, Lj$/util/stream/p7;->e(Ljava/util/stream/Stream;)Lj$/util/stream/Stream;

    .line 30
    .line 31
    .line 32
    move-result-object p1

    .line 33
    goto :goto_0

    .line 34
    :cond_1
    instance-of v0, p0, Lj$/util/stream/IntStream;

    .line 35
    .line 36
    if-eqz v0, :cond_2

    .line 37
    .line 38
    check-cast p0, Lj$/util/stream/IntStream;

    .line 39
    .line 40
    invoke-static {p0}, Lj$/util/stream/p1;->e(Lj$/util/stream/IntStream;)Ljava/util/stream/IntStream;

    .line 41
    .line 42
    .line 43
    move-result-object p1

    .line 44
    goto :goto_0

    .line 45
    :cond_2
    instance-of v0, p0, Ljava/util/stream/IntStream;

    .line 46
    .line 47
    if-eqz v0, :cond_3

    .line 48
    .line 49
    check-cast p0, Ljava/util/stream/IntStream;

    .line 50
    .line 51
    invoke-static {p0}, Lj$/util/stream/IntStream$VivifiedWrapper;->convert(Ljava/util/stream/IntStream;)Lj$/util/stream/IntStream;

    .line 52
    .line 53
    .line 54
    move-result-object p1

    .line 55
    goto :goto_0

    .line 56
    :cond_3
    instance-of v0, p0, Lj$/util/stream/DoubleStream;

    .line 57
    .line 58
    if-eqz v0, :cond_4

    .line 59
    .line 60
    check-cast p0, Lj$/util/stream/DoubleStream;

    .line 61
    .line 62
    invoke-static {p0}, Lj$/util/stream/a0;->e(Lj$/util/stream/DoubleStream;)Ljava/util/stream/DoubleStream;

    .line 63
    .line 64
    .line 65
    move-result-object p1

    .line 66
    goto :goto_0

    .line 67
    :cond_4
    instance-of v0, p0, Ljava/util/stream/DoubleStream;

    .line 68
    .line 69
    if-eqz v0, :cond_5

    .line 70
    .line 71
    check-cast p0, Ljava/util/stream/DoubleStream;

    .line 72
    .line 73
    invoke-static {p0}, Lj$/util/stream/z;->e(Ljava/util/stream/DoubleStream;)Lj$/util/stream/DoubleStream;

    .line 74
    .line 75
    .line 76
    move-result-object p1

    .line 77
    goto :goto_0

    .line 78
    :cond_5
    instance-of v0, p0, Lj$/util/stream/LongStream;

    .line 79
    .line 80
    if-eqz v0, :cond_6

    .line 81
    .line 82
    check-cast p0, Lj$/util/stream/LongStream;

    .line 83
    .line 84
    invoke-static {p0}, Lj$/util/stream/y1;->e(Lj$/util/stream/LongStream;)Ljava/util/stream/LongStream;

    .line 85
    .line 86
    .line 87
    move-result-object p1

    .line 88
    goto :goto_0

    .line 89
    :cond_6
    instance-of v0, p0, Ljava/util/stream/LongStream;

    .line 90
    .line 91
    if-eqz v0, :cond_8

    .line 92
    .line 93
    check-cast p0, Ljava/util/stream/LongStream;

    .line 94
    .line 95
    invoke-static {p0}, Lj$/util/stream/x1;->e(Ljava/util/stream/LongStream;)Lj$/util/stream/LongStream;

    .line 96
    .line 97
    .line 98
    move-result-object p1

    .line 99
    :cond_7
    :goto_0
    return-object p1

    .line 100
    :cond_8
    const-string v0, "java.util.stream.*Stream"

    .line 101
    .line 102
    invoke-virtual {p0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 103
    .line 104
    .line 105
    move-result-object p0

    .line 106
    invoke-static {v0, p0}, Lj$/util/e;->a(Ljava/lang/String;Ljava/io/Serializable;)V

    .line 107
    .line 108
    .line 109
    throw p1
.end method

.method public final synthetic compose(Ljava/util/function/Function;)Ljava/util/function/Function;
    .locals 0

    .line 1
    invoke-static {p0, p1}, Lj$/util/function/Function$-CC;->$default$compose(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/function/Function;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method
