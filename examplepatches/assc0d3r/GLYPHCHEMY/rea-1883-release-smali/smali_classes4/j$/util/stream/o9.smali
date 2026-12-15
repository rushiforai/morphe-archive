.class public final Lj$/util/stream/o9;
.super Lj$/util/stream/n1;
.source "r8-map-id-e330091b53118fb9da5e1fbaad7d132a147a25dc83061139301129787340e069"

# interfaces
.implements Lj$/util/stream/v9;


# instance fields
.field public final synthetic m:Ljava/util/function/IntPredicate;


# direct methods
.method public constructor <init>(Lj$/util/stream/o1;ILjava/util/function/IntPredicate;)V
    .locals 0

    .line 1
    iput-object p3, p0, Lj$/util/stream/o9;->m:Ljava/util/function/IntPredicate;

    .line 2
    .line 3
    const/4 p3, 0x0

    .line 4
    invoke-direct {p0, p1, p2, p3}, Lj$/util/stream/n1;-><init>(Lj$/util/stream/a;IB)V

    .line 5
    .line 6
    .line 7
    return-void
.end method


# virtual methods
.method public final F(Lj$/util/stream/a;Lj$/util/Spliterator;Ljava/util/function/IntFunction;)Lj$/util/stream/s2;
    .locals 1

    .line 1
    new-instance v0, Lj$/util/stream/x9;

    .line 2
    .line 3
    invoke-direct {v0, p0, p1, p2, p3}, Lj$/util/stream/x9;-><init>(Lj$/util/stream/a;Lj$/util/stream/a;Lj$/util/Spliterator;Ljava/util/function/IntFunction;)V

    .line 4
    .line 5
    .line 6
    invoke-virtual {v0}, Ljava/util/concurrent/ForkJoinTask;->invoke()Ljava/lang/Object;

    .line 7
    .line 8
    .line 9
    move-result-object p0

    .line 10
    check-cast p0, Lj$/util/stream/s2;

    .line 11
    .line 12
    return-object p0
.end method

.method public final G(Lj$/util/stream/a;Lj$/util/Spliterator;)Lj$/util/Spliterator;
    .locals 2

    .line 1
    sget-object v0, Lj$/util/stream/t7;->ORDERED:Lj$/util/stream/t7;

    .line 2
    .line 3
    iget v1, p1, Lj$/util/stream/a;->f:I

    .line 4
    .line 5
    invoke-virtual {v0, v1}, Lj$/util/stream/t7;->k(I)Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    new-instance v0, Lj$/util/stream/y2;

    .line 12
    .line 13
    const/16 v1, 0xa

    .line 14
    .line 15
    invoke-direct {v0, v1}, Lj$/util/stream/y2;-><init>(B)V

    .line 16
    .line 17
    .line 18
    invoke-virtual {p0, p1, p2, v0}, Lj$/util/stream/o9;->F(Lj$/util/stream/a;Lj$/util/Spliterator;Ljava/util/function/IntFunction;)Lj$/util/stream/s2;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    invoke-interface {p0}, Lj$/util/stream/s2;->spliterator()Lj$/util/Spliterator;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    goto :goto_0

    .line 27
    :cond_0
    new-instance v0, Lj$/util/stream/aa;

    .line 28
    .line 29
    invoke-virtual {p1, p2}, Lj$/util/stream/a;->O(Lj$/util/Spliterator;)Lj$/util/Spliterator;

    .line 30
    .line 31
    .line 32
    move-result-object p1

    .line 33
    check-cast p1, Lj$/util/Spliterator$OfInt;

    .line 34
    .line 35
    iget-object p0, p0, Lj$/util/stream/o9;->m:Ljava/util/function/IntPredicate;

    .line 36
    .line 37
    invoke-direct {v0, p1, p0}, Lj$/util/stream/ca;-><init>(Lj$/util/Spliterator$OfInt;Ljava/util/function/IntPredicate;)V

    .line 38
    .line 39
    .line 40
    move-object p0, v0

    .line 41
    :goto_0
    return-object p0
.end method

.method public final I(ILj$/util/stream/d6;)Lj$/util/stream/d6;
    .locals 0

    .line 1
    const/4 p1, 0x0

    .line 2
    invoke-virtual {p0, p2, p1}, Lj$/util/stream/o9;->e(Lj$/util/stream/d6;Z)Lj$/util/stream/w9;

    .line 3
    .line 4
    .line 5
    move-result-object p0

    .line 6
    return-object p0
.end method

.method public final e(Lj$/util/stream/d6;Z)Lj$/util/stream/w9;
    .locals 1

    .line 1
    new-instance v0, Lj$/util/stream/n9;

    .line 2
    .line 3
    iget-object p0, p0, Lj$/util/stream/o9;->m:Ljava/util/function/IntPredicate;

    .line 4
    .line 5
    invoke-direct {v0, p1, p0, p2}, Lj$/util/stream/n9;-><init>(Lj$/util/stream/d6;Ljava/util/function/IntPredicate;Z)V

    .line 6
    .line 7
    .line 8
    return-object v0
.end method
