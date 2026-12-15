.class public final Lj$/util/stream/x6;
.super Lj$/util/stream/n1;
.source "r8-map-id-e330091b53118fb9da5e1fbaad7d132a147a25dc83061139301129787340e069"


# virtual methods
.method public final F(Lj$/util/stream/a;Lj$/util/Spliterator;Ljava/util/function/IntFunction;)Lj$/util/stream/s2;
    .locals 1

    .line 1
    sget-object p0, Lj$/util/stream/t7;->SORTED:Lj$/util/stream/t7;

    .line 2
    .line 3
    iget v0, p1, Lj$/util/stream/a;->f:I

    .line 4
    .line 5
    invoke-virtual {p0, v0}, Lj$/util/stream/t7;->k(I)Z

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    if-eqz p0, :cond_0

    .line 10
    .line 11
    const/4 p0, 0x0

    .line 12
    invoke-virtual {p1, p2, p0, p3}, Lj$/util/stream/a;->m(Lj$/util/Spliterator;ZLjava/util/function/IntFunction;)Lj$/util/stream/s2;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    goto :goto_0

    .line 17
    :cond_0
    const/4 p0, 0x1

    .line 18
    invoke-virtual {p1, p2, p0, p3}, Lj$/util/stream/a;->m(Lj$/util/Spliterator;ZLjava/util/function/IntFunction;)Lj$/util/stream/s2;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    check-cast p0, Lj$/util/stream/o2;

    .line 23
    .line 24
    invoke-interface {p0}, Lj$/util/stream/r2;->b()Ljava/lang/Object;

    .line 25
    .line 26
    .line 27
    move-result-object p0

    .line 28
    check-cast p0, [I

    .line 29
    .line 30
    invoke-static {p0}, Ljava/util/Arrays;->sort([I)V

    .line 31
    .line 32
    .line 33
    new-instance p1, Lj$/util/stream/o3;

    .line 34
    .line 35
    invoke-direct {p1, p0}, Lj$/util/stream/o3;-><init>([I)V

    .line 36
    .line 37
    .line 38
    move-object p0, p1

    .line 39
    :goto_0
    return-object p0
.end method

.method public final I(ILj$/util/stream/d6;)Lj$/util/stream/d6;
    .locals 0

    .line 1
    invoke-static {p2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    sget-object p0, Lj$/util/stream/t7;->SORTED:Lj$/util/stream/t7;

    .line 5
    .line 6
    invoke-virtual {p0, p1}, Lj$/util/stream/t7;->k(I)Z

    .line 7
    .line 8
    .line 9
    move-result p0

    .line 10
    if-nez p0, :cond_1

    .line 11
    .line 12
    sget-object p0, Lj$/util/stream/t7;->SIZED:Lj$/util/stream/t7;

    .line 13
    .line 14
    invoke-virtual {p0, p1}, Lj$/util/stream/t7;->k(I)Z

    .line 15
    .line 16
    .line 17
    move-result p0

    .line 18
    if-eqz p0, :cond_0

    .line 19
    .line 20
    new-instance p0, Lj$/util/stream/c7;

    .line 21
    .line 22
    invoke-direct {p0, p2}, Lj$/util/stream/x5;-><init>(Lj$/util/stream/d6;)V

    .line 23
    .line 24
    .line 25
    goto :goto_0

    .line 26
    :cond_0
    new-instance p0, Lj$/util/stream/u6;

    .line 27
    .line 28
    invoke-direct {p0, p2}, Lj$/util/stream/x5;-><init>(Lj$/util/stream/d6;)V

    .line 29
    .line 30
    .line 31
    :goto_0
    move-object p2, p0

    .line 32
    :cond_1
    return-object p2
.end method
