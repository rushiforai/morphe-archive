.class public final Lj$/util/stream/j9;
.super Lj$/util/stream/u5;
.source "r8-map-id-e330091b53118fb9da5e1fbaad7d132a147a25dc83061139301129787340e069"

# interfaces
.implements Lj$/util/stream/v9;


# instance fields
.field public final synthetic m:B

.field public final synthetic n:Ljava/util/function/Predicate;


# direct methods
.method public synthetic constructor <init>(Ljava/util/function/Predicate;Lj$/util/stream/v5;IB)V
    .locals 0

    .line 1
    iput-byte p4, p0, Lj$/util/stream/j9;->m:B

    .line 2
    .line 3
    iput-object p1, p0, Lj$/util/stream/j9;->n:Ljava/util/function/Predicate;

    .line 4
    .line 5
    const/4 p1, 0x0

    .line 6
    invoke-direct {p0, p2, p3, p1}, Lj$/util/stream/u5;-><init>(Lj$/util/stream/a;IB)V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final F(Lj$/util/stream/a;Lj$/util/Spliterator;Ljava/util/function/IntFunction;)Lj$/util/stream/s2;
    .locals 1

    .line 1
    iget-byte v0, p0, Lj$/util/stream/j9;->m:B

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    new-instance v0, Lj$/util/stream/x9;

    .line 6
    .line 7
    invoke-direct {v0, p0, p1, p2, p3}, Lj$/util/stream/x9;-><init>(Lj$/util/stream/a;Lj$/util/stream/a;Lj$/util/Spliterator;Ljava/util/function/IntFunction;)V

    .line 8
    .line 9
    .line 10
    invoke-virtual {v0}, Ljava/util/concurrent/ForkJoinTask;->invoke()Ljava/lang/Object;

    .line 11
    .line 12
    .line 13
    move-result-object p0

    .line 14
    check-cast p0, Lj$/util/stream/s2;

    .line 15
    .line 16
    goto :goto_0

    .line 17
    :cond_0
    new-instance v0, Lj$/util/stream/y9;

    .line 18
    .line 19
    invoke-direct {v0, p0, p1, p2, p3}, Lj$/util/stream/y9;-><init>(Lj$/util/stream/a;Lj$/util/stream/a;Lj$/util/Spliterator;Ljava/util/function/IntFunction;)V

    .line 20
    .line 21
    .line 22
    invoke-virtual {v0}, Ljava/util/concurrent/ForkJoinTask;->invoke()Ljava/lang/Object;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    check-cast p0, Lj$/util/stream/s2;

    .line 27
    .line 28
    :goto_0
    return-object p0
.end method

.method public final G(Lj$/util/stream/a;Lj$/util/Spliterator;)Lj$/util/Spliterator;
    .locals 4

    .line 1
    iget-byte v0, p0, Lj$/util/stream/j9;->m:B

    .line 2
    .line 3
    iget-object v1, p0, Lj$/util/stream/j9;->n:Ljava/util/function/Predicate;

    .line 4
    .line 5
    const/16 v2, 0x19

    .line 6
    .line 7
    if-eqz v0, :cond_1

    .line 8
    .line 9
    sget-object v0, Lj$/util/stream/t7;->ORDERED:Lj$/util/stream/t7;

    .line 10
    .line 11
    iget v3, p1, Lj$/util/stream/a;->f:I

    .line 12
    .line 13
    invoke-virtual {v0, v3}, Lj$/util/stream/t7;->k(I)Z

    .line 14
    .line 15
    .line 16
    move-result v0

    .line 17
    if-eqz v0, :cond_0

    .line 18
    .line 19
    new-instance v0, Lj$/util/stream/c1;

    .line 20
    .line 21
    invoke-direct {v0, v2}, Lj$/util/stream/c1;-><init>(B)V

    .line 22
    .line 23
    .line 24
    invoke-virtual {p0, p1, p2, v0}, Lj$/util/stream/j9;->F(Lj$/util/stream/a;Lj$/util/Spliterator;Ljava/util/function/IntFunction;)Lj$/util/stream/s2;

    .line 25
    .line 26
    .line 27
    move-result-object p0

    .line 28
    invoke-interface {p0}, Lj$/util/stream/s2;->spliterator()Lj$/util/Spliterator;

    .line 29
    .line 30
    .line 31
    move-result-object p0

    .line 32
    goto :goto_0

    .line 33
    :cond_0
    new-instance p0, Lj$/util/stream/ga;

    .line 34
    .line 35
    invoke-virtual {p1, p2}, Lj$/util/stream/a;->O(Lj$/util/Spliterator;)Lj$/util/Spliterator;

    .line 36
    .line 37
    .line 38
    move-result-object p1

    .line 39
    const/4 p2, 0x0

    .line 40
    invoke-direct {p0, p1, v1, p2}, Lj$/util/stream/ga;-><init>(Lj$/util/Spliterator;Ljava/util/function/Predicate;B)V

    .line 41
    .line 42
    .line 43
    goto :goto_0

    .line 44
    :cond_1
    sget-object v0, Lj$/util/stream/t7;->ORDERED:Lj$/util/stream/t7;

    .line 45
    .line 46
    iget v3, p1, Lj$/util/stream/a;->f:I

    .line 47
    .line 48
    invoke-virtual {v0, v3}, Lj$/util/stream/t7;->k(I)Z

    .line 49
    .line 50
    .line 51
    move-result v0

    .line 52
    if-eqz v0, :cond_2

    .line 53
    .line 54
    new-instance v0, Lj$/util/stream/c1;

    .line 55
    .line 56
    invoke-direct {v0, v2}, Lj$/util/stream/c1;-><init>(B)V

    .line 57
    .line 58
    .line 59
    invoke-virtual {p0, p1, p2, v0}, Lj$/util/stream/j9;->F(Lj$/util/stream/a;Lj$/util/Spliterator;Ljava/util/function/IntFunction;)Lj$/util/stream/s2;

    .line 60
    .line 61
    .line 62
    move-result-object p0

    .line 63
    invoke-interface {p0}, Lj$/util/stream/s2;->spliterator()Lj$/util/Spliterator;

    .line 64
    .line 65
    .line 66
    move-result-object p0

    .line 67
    goto :goto_0

    .line 68
    :cond_2
    new-instance p0, Lj$/util/stream/ga;

    .line 69
    .line 70
    invoke-virtual {p1, p2}, Lj$/util/stream/a;->O(Lj$/util/Spliterator;)Lj$/util/Spliterator;

    .line 71
    .line 72
    .line 73
    move-result-object p1

    .line 74
    const/4 p2, 0x1

    .line 75
    invoke-direct {p0, p1, v1, p2}, Lj$/util/stream/ga;-><init>(Lj$/util/Spliterator;Ljava/util/function/Predicate;B)V

    .line 76
    .line 77
    .line 78
    :goto_0
    return-object p0
.end method

.method public final I(ILj$/util/stream/d6;)Lj$/util/stream/d6;
    .locals 0

    .line 1
    iget-byte p1, p0, Lj$/util/stream/j9;->m:B

    .line 2
    .line 3
    if-eqz p1, :cond_0

    .line 4
    .line 5
    const/4 p1, 0x0

    .line 6
    invoke-virtual {p0, p2, p1}, Lj$/util/stream/j9;->e(Lj$/util/stream/d6;Z)Lj$/util/stream/w9;

    .line 7
    .line 8
    .line 9
    move-result-object p0

    .line 10
    goto :goto_0

    .line 11
    :cond_0
    new-instance p1, Lj$/util/stream/q5;

    .line 12
    .line 13
    iget-object p0, p0, Lj$/util/stream/j9;->n:Ljava/util/function/Predicate;

    .line 14
    .line 15
    invoke-direct {p1, p2, p0}, Lj$/util/stream/q5;-><init>(Lj$/util/stream/d6;Ljava/util/function/Predicate;)V

    .line 16
    .line 17
    .line 18
    move-object p0, p1

    .line 19
    :goto_0
    return-object p0
.end method

.method public final e(Lj$/util/stream/d6;Z)Lj$/util/stream/w9;
    .locals 1

    .line 1
    new-instance v0, Lj$/util/stream/k9;

    .line 2
    .line 3
    iget-object p0, p0, Lj$/util/stream/j9;->n:Ljava/util/function/Predicate;

    .line 4
    .line 5
    invoke-direct {v0, p1, p0, p2}, Lj$/util/stream/k9;-><init>(Lj$/util/stream/d6;Ljava/util/function/Predicate;Z)V

    .line 6
    .line 7
    .line 8
    return-object v0
.end method
