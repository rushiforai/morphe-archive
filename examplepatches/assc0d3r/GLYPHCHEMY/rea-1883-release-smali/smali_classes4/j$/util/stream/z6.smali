.class public final Lj$/util/stream/z6;
.super Lj$/util/stream/u5;
.source "r8-map-id-e330091b53118fb9da5e1fbaad7d132a147a25dc83061139301129787340e069"


# instance fields
.field public final m:Z

.field public final n:Ljava/util/Comparator;


# direct methods
.method public constructor <init>(Lj$/util/stream/v5;)V
    .locals 2

    .line 21
    sget v0, Lj$/util/stream/t7;->q:I

    sget v1, Lj$/util/stream/t7;->o:I

    or-int/2addr v0, v1

    const/4 v1, 0x0

    .line 22
    invoke-direct {p0, p1, v0, v1}, Lj$/util/stream/u5;-><init>(Lj$/util/stream/a;IB)V

    const/4 p1, 0x1

    .line 23
    iput-boolean p1, p0, Lj$/util/stream/z6;->m:Z

    .line 24
    invoke-static {}, Lj$/util/Comparator$-CC;->naturalOrder()Ljava/util/Comparator;

    move-result-object p1

    .line 25
    iput-object p1, p0, Lj$/util/stream/z6;->n:Ljava/util/Comparator;

    return-void
.end method

.method public constructor <init>(Lj$/util/stream/v5;Ljava/util/Comparator;)V
    .locals 2

    .line 1
    sget v0, Lj$/util/stream/t7;->q:I

    .line 2
    .line 3
    sget v1, Lj$/util/stream/t7;->p:I

    .line 4
    .line 5
    or-int/2addr v0, v1

    .line 6
    const/4 v1, 0x0

    .line 7
    invoke-direct {p0, p1, v0, v1}, Lj$/util/stream/u5;-><init>(Lj$/util/stream/a;IB)V

    .line 8
    .line 9
    .line 10
    iput-boolean v1, p0, Lj$/util/stream/z6;->m:Z

    .line 11
    .line 12
    invoke-static {p2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 13
    .line 14
    .line 15
    move-result-object p1

    .line 16
    check-cast p1, Ljava/util/Comparator;

    .line 17
    .line 18
    iput-object p1, p0, Lj$/util/stream/z6;->n:Ljava/util/Comparator;

    .line 19
    .line 20
    return-void
.end method


# virtual methods
.method public final F(Lj$/util/stream/a;Lj$/util/Spliterator;Ljava/util/function/IntFunction;)Lj$/util/stream/s2;
    .locals 2

    .line 1
    sget-object v0, Lj$/util/stream/t7;->SORTED:Lj$/util/stream/t7;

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
    iget-boolean v0, p0, Lj$/util/stream/z6;->m:Z

    .line 12
    .line 13
    if-eqz v0, :cond_0

    .line 14
    .line 15
    const/4 p0, 0x0

    .line 16
    invoke-virtual {p1, p2, p0, p3}, Lj$/util/stream/a;->m(Lj$/util/Spliterator;ZLjava/util/function/IntFunction;)Lj$/util/stream/s2;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    goto :goto_0

    .line 21
    :cond_0
    const/4 v0, 0x1

    .line 22
    invoke-virtual {p1, p2, v0, p3}, Lj$/util/stream/a;->m(Lj$/util/Spliterator;ZLjava/util/function/IntFunction;)Lj$/util/stream/s2;

    .line 23
    .line 24
    .line 25
    move-result-object p1

    .line 26
    invoke-interface {p1, p3}, Lj$/util/stream/s2;->r(Ljava/util/function/IntFunction;)[Ljava/lang/Object;

    .line 27
    .line 28
    .line 29
    move-result-object p1

    .line 30
    iget-object p0, p0, Lj$/util/stream/z6;->n:Ljava/util/Comparator;

    .line 31
    .line 32
    invoke-static {p1, p0}, Ljava/util/Arrays;->sort([Ljava/lang/Object;Ljava/util/Comparator;)V

    .line 33
    .line 34
    .line 35
    new-instance p0, Lj$/util/stream/v2;

    .line 36
    .line 37
    invoke-direct {p0, p1}, Lj$/util/stream/v2;-><init>([Ljava/lang/Object;)V

    .line 38
    .line 39
    .line 40
    :goto_0
    return-object p0
.end method

.method public final I(ILj$/util/stream/d6;)Lj$/util/stream/d6;
    .locals 1

    .line 1
    invoke-static {p2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    sget-object v0, Lj$/util/stream/t7;->SORTED:Lj$/util/stream/t7;

    .line 5
    .line 6
    invoke-virtual {v0, p1}, Lj$/util/stream/t7;->k(I)Z

    .line 7
    .line 8
    .line 9
    move-result v0

    .line 10
    if-eqz v0, :cond_0

    .line 11
    .line 12
    iget-boolean v0, p0, Lj$/util/stream/z6;->m:Z

    .line 13
    .line 14
    if-nez v0, :cond_2

    .line 15
    .line 16
    :cond_0
    sget-object v0, Lj$/util/stream/t7;->SIZED:Lj$/util/stream/t7;

    .line 17
    .line 18
    invoke-virtual {v0, p1}, Lj$/util/stream/t7;->k(I)Z

    .line 19
    .line 20
    .line 21
    move-result p1

    .line 22
    iget-object p0, p0, Lj$/util/stream/z6;->n:Ljava/util/Comparator;

    .line 23
    .line 24
    if-eqz p1, :cond_1

    .line 25
    .line 26
    new-instance p1, Lj$/util/stream/e7;

    .line 27
    .line 28
    invoke-direct {p1, p2, p0}, Lj$/util/stream/s6;-><init>(Lj$/util/stream/d6;Ljava/util/Comparator;)V

    .line 29
    .line 30
    .line 31
    goto :goto_0

    .line 32
    :cond_1
    new-instance p1, Lj$/util/stream/a7;

    .line 33
    .line 34
    invoke-direct {p1, p2, p0}, Lj$/util/stream/s6;-><init>(Lj$/util/stream/d6;Ljava/util/Comparator;)V

    .line 35
    .line 36
    .line 37
    :goto_0
    move-object p2, p1

    .line 38
    :cond_2
    return-object p2
.end method
