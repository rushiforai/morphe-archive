.class public final synthetic Lj$/util/stream/c1;
.super Ljava/lang/Object;
.source "r8-map-id-e330091b53118fb9da5e1fbaad7d132a147a25dc83061139301129787340e069"

# interfaces
.implements Ljava/util/function/BinaryOperator;
.implements Ljava/util/function/Function;
.implements Ljava/util/function/IntFunction;
.implements Ljava/util/function/IntBinaryOperator;
.implements Ljava/util/function/ObjIntConsumer;
.implements Ljava/util/function/BiConsumer;
.implements Ljava/util/function/Supplier;
.implements Ljava/util/function/ToIntFunction;
.implements Ljava/util/function/ObjLongConsumer;
.implements Ljava/util/function/LongFunction;
.implements Ljava/util/function/LongBinaryOperator;
.implements Ljava/util/function/ToLongFunction;
.implements Ljava/util/function/Consumer;


# instance fields
.field public final synthetic a:B


# direct methods
.method public synthetic constructor <init>(B)V
    .locals 0

    .line 1
    iput-byte p1, p0, Lj$/util/stream/c1;->a:B

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final accept(Ljava/lang/Object;)V
    .locals 0

    .line 73
    return-void
.end method

.method public final accept(Ljava/lang/Object;I)V
    .locals 4

    iget-byte p0, p0, Lj$/util/stream/c1;->a:B

    const/4 v0, 0x4

    if-eq p0, v0, :cond_0

    check-cast p1, [J

    const/4 p0, 0x0

    .line 74
    aget-wide v0, p1, p0

    const-wide/16 v2, 0x1

    add-long/2addr v0, v2

    aput-wide v0, p1, p0

    const/4 p0, 0x1

    .line 75
    aget-wide v0, p1, p0

    int-to-long v2, p2

    add-long/2addr v0, v2

    aput-wide v0, p1, p0

    goto :goto_0

    .line 76
    :cond_0
    check-cast p1, Lj$/util/w;

    invoke-virtual {p1, p2}, Lj$/util/w;->accept(I)V

    :goto_0
    return-void
.end method

.method public final accept(Ljava/lang/Object;J)V
    .locals 4

    iget-byte p0, p0, Lj$/util/stream/c1;->a:B

    const/16 v0, 0xd

    if-eq p0, v0, :cond_0

    check-cast p1, [J

    const/4 p0, 0x0

    .line 70
    aget-wide v0, p1, p0

    const-wide/16 v2, 0x1

    add-long/2addr v0, v2

    aput-wide v0, p1, p0

    const/4 p0, 0x1

    .line 71
    aget-wide v0, p1, p0

    add-long/2addr v0, p2

    aput-wide v0, p1, p0

    goto :goto_0

    .line 72
    :cond_0
    check-cast p1, Lj$/util/y;

    invoke-virtual {p1, p2, p3}, Lj$/util/y;->accept(J)V

    :goto_0
    return-void
.end method

.method public final accept(Ljava/lang/Object;Ljava/lang/Object;)V
    .locals 7

    .line 1
    const/4 v0, 0x5

    .line 2
    iget-byte p0, p0, Lj$/util/stream/c1;->a:B

    .line 3
    .line 4
    if-eq p0, v0, :cond_2

    .line 5
    .line 6
    const/16 v0, 0xa

    .line 7
    .line 8
    const/4 v1, 0x1

    .line 9
    const/4 v2, 0x0

    .line 10
    if-eq p0, v0, :cond_1

    .line 11
    .line 12
    const/16 v0, 0xe

    .line 13
    .line 14
    if-eq p0, v0, :cond_0

    .line 15
    .line 16
    check-cast p1, [J

    .line 17
    .line 18
    check-cast p2, [J

    .line 19
    .line 20
    aget-wide v3, p1, v2

    .line 21
    .line 22
    aget-wide v5, p2, v2

    .line 23
    .line 24
    add-long/2addr v3, v5

    .line 25
    aput-wide v3, p1, v2

    .line 26
    .line 27
    aget-wide v2, p1, v1

    .line 28
    .line 29
    aget-wide v4, p2, v1

    .line 30
    .line 31
    add-long/2addr v2, v4

    .line 32
    aput-wide v2, p1, v1

    .line 33
    .line 34
    goto :goto_0

    .line 35
    :cond_0
    check-cast p1, Lj$/util/y;

    .line 36
    .line 37
    check-cast p2, Lj$/util/y;

    .line 38
    .line 39
    invoke-virtual {p1, p2}, Lj$/util/y;->a(Lj$/util/y;)V

    .line 40
    .line 41
    .line 42
    goto :goto_0

    .line 43
    :cond_1
    check-cast p1, [J

    .line 44
    .line 45
    check-cast p2, [J

    .line 46
    .line 47
    aget-wide v3, p1, v2

    .line 48
    .line 49
    aget-wide v5, p2, v2

    .line 50
    .line 51
    add-long/2addr v3, v5

    .line 52
    aput-wide v3, p1, v2

    .line 53
    .line 54
    aget-wide v2, p1, v1

    .line 55
    .line 56
    aget-wide v4, p2, v1

    .line 57
    .line 58
    add-long/2addr v2, v4

    .line 59
    aput-wide v2, p1, v1

    .line 60
    .line 61
    goto :goto_0

    .line 62
    :cond_2
    check-cast p1, Lj$/util/w;

    .line 63
    .line 64
    check-cast p2, Lj$/util/w;

    .line 65
    .line 66
    invoke-virtual {p1, p2}, Lj$/util/w;->a(Lj$/util/w;)V

    .line 67
    .line 68
    .line 69
    :goto_0
    return-void
.end method

.method public final synthetic andThen(Ljava/util/function/BiConsumer;)Ljava/util/function/BiConsumer;
    .locals 2

    .line 1
    const/4 v0, 0x5

    .line 2
    iget-byte v1, p0, Lj$/util/stream/c1;->a:B

    .line 3
    .line 4
    if-eq v1, v0, :cond_2

    .line 5
    .line 6
    const/16 v0, 0xa

    .line 7
    .line 8
    if-eq v1, v0, :cond_1

    .line 9
    .line 10
    const/16 v0, 0xe

    .line 11
    .line 12
    if-eq v1, v0, :cond_0

    .line 13
    .line 14
    invoke-static {p0, p1}, Lj$/util/function/BiConsumer$-CC;->$default$andThen(Ljava/util/function/BiConsumer;Ljava/util/function/BiConsumer;)Ljava/util/function/BiConsumer;

    .line 15
    .line 16
    .line 17
    move-result-object p0

    .line 18
    goto :goto_0

    .line 19
    :cond_0
    invoke-static {p0, p1}, Lj$/util/function/BiConsumer$-CC;->$default$andThen(Ljava/util/function/BiConsumer;Ljava/util/function/BiConsumer;)Ljava/util/function/BiConsumer;

    .line 20
    .line 21
    .line 22
    move-result-object p0

    .line 23
    goto :goto_0

    .line 24
    :cond_1
    invoke-static {p0, p1}, Lj$/util/function/BiConsumer$-CC;->$default$andThen(Ljava/util/function/BiConsumer;Ljava/util/function/BiConsumer;)Ljava/util/function/BiConsumer;

    .line 25
    .line 26
    .line 27
    move-result-object p0

    .line 28
    goto :goto_0

    .line 29
    :cond_2
    invoke-static {p0, p1}, Lj$/util/function/BiConsumer$-CC;->$default$andThen(Ljava/util/function/BiConsumer;Ljava/util/function/BiConsumer;)Ljava/util/function/BiConsumer;

    .line 30
    .line 31
    .line 32
    move-result-object p0

    .line 33
    :goto_0
    return-object p0
.end method

.method public final synthetic andThen(Ljava/util/function/Function;)Ljava/util/function/BiFunction;
    .locals 2

    iget-byte v0, p0, Lj$/util/stream/c1;->a:B

    if-eqz v0, :cond_1

    const/16 v1, 0x1b

    if-eq v0, v1, :cond_0

    .line 34
    invoke-static {p0, p1}, Lj$/util/function/BiFunction$-CC;->$default$andThen(Ljava/util/function/BiFunction;Ljava/util/function/Function;)Ljava/util/function/BiFunction;

    move-result-object p0

    goto :goto_0

    .line 35
    :cond_0
    invoke-static {p0, p1}, Lj$/util/function/BiFunction$-CC;->$default$andThen(Ljava/util/function/BiFunction;Ljava/util/function/Function;)Ljava/util/function/BiFunction;

    move-result-object p0

    goto :goto_0

    .line 36
    :cond_1
    invoke-static {p0, p1}, Lj$/util/function/BiFunction$-CC;->$default$andThen(Ljava/util/function/BiFunction;Ljava/util/function/Function;)Ljava/util/function/BiFunction;

    move-result-object p0

    :goto_0
    return-object p0
.end method

.method public final synthetic andThen(Ljava/util/function/Consumer;)Ljava/util/function/Consumer;
    .locals 0

    .line 37
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    move-result-object p0

    return-object p0
.end method

.method public final synthetic andThen(Ljava/util/function/Function;)Ljava/util/function/Function;
    .locals 0

    .line 38
    invoke-static {p0, p1}, Lj$/util/function/Function$-CC;->$default$andThen(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/function/Function;

    move-result-object p0

    return-object p0
.end method

.method public final apply(I)Ljava/lang/Object;
    .locals 1

    const/4 v0, 0x2

    iget-byte p0, p0, Lj$/util/stream/c1;->a:B

    if-eq p0, v0, :cond_2

    const/16 v0, 0xc

    if-eq p0, v0, :cond_1

    const/16 v0, 0xf

    if-eq p0, v0, :cond_0

    .line 98
    new-array p0, p1, [Ljava/lang/Object;

    goto :goto_0

    .line 99
    :cond_0
    new-array p0, p1, [Ljava/lang/Long;

    goto :goto_0

    .line 100
    :cond_1
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object p0

    goto :goto_0

    .line 101
    :cond_2
    new-array p0, p1, [Ljava/lang/Integer;

    :goto_0
    return-object p0
.end method

.method public final apply(J)Ljava/lang/Object;
    .locals 1

    const/16 v0, 0x10

    iget-byte p0, p0, Lj$/util/stream/c1;->a:B

    if-eq p0, v0, :cond_1

    const/16 v0, 0x1a

    if-eq p0, v0, :cond_0

    .line 102
    invoke-static {p1, p2}, Lj$/util/stream/l4;->K(J)Lj$/util/stream/i2;

    move-result-object p0

    goto :goto_0

    .line 103
    :cond_0
    invoke-static {p1, p2}, Lj$/util/stream/l4;->D(J)Lj$/util/stream/h2;

    move-result-object p0

    goto :goto_0

    .line 104
    :cond_1
    invoke-static {p1, p2}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    move-result-object p0

    :goto_0
    return-object p0
.end method

.method public final apply(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 0

    .line 97
    check-cast p1, Lj$/util/stream/f1;

    invoke-virtual {p1}, Lj$/util/stream/f1;->build()Lj$/util/stream/s2;

    move-result-object p0

    return-object p0
.end method

.method public final apply(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    .locals 4

    .line 1
    iget-byte p0, p0, Lj$/util/stream/c1;->a:B

    .line 2
    .line 3
    if-eqz p0, :cond_1

    .line 4
    .line 5
    const/16 v0, 0x1b

    .line 6
    .line 7
    if-eq p0, v0, :cond_0

    .line 8
    .line 9
    new-instance p0, Lj$/util/stream/b3;

    .line 10
    .line 11
    check-cast p1, Lj$/util/stream/o2;

    .line 12
    .line 13
    check-cast p2, Lj$/util/stream/o2;

    .line 14
    .line 15
    invoke-direct {p0, p1, p2}, Lj$/util/stream/u2;-><init>(Lj$/util/stream/s2;Lj$/util/stream/s2;)V

    .line 16
    .line 17
    .line 18
    goto :goto_0

    .line 19
    :cond_0
    new-instance p0, Lj$/util/stream/a3;

    .line 20
    .line 21
    check-cast p1, Lj$/util/stream/m2;

    .line 22
    .line 23
    check-cast p2, Lj$/util/stream/m2;

    .line 24
    .line 25
    invoke-direct {p0, p1, p2}, Lj$/util/stream/u2;-><init>(Lj$/util/stream/s2;Lj$/util/stream/s2;)V

    .line 26
    .line 27
    .line 28
    goto :goto_0

    .line 29
    :cond_1
    move-object p0, p1

    .line 30
    check-cast p0, Lj$/util/stream/f1;

    .line 31
    .line 32
    move-object p1, p2

    .line 33
    check-cast p1, Lj$/util/stream/f1;

    .line 34
    .line 35
    iget-object p2, p0, Lj$/util/stream/f1;->a:Lj$/util/stream/e1;

    .line 36
    .line 37
    if-nez p2, :cond_2

    .line 38
    .line 39
    iget-object p2, p0, Lj$/util/stream/f1;->b:Lj$/util/stream/s2;

    .line 40
    .line 41
    if-nez p2, :cond_2

    .line 42
    .line 43
    move-object p0, p1

    .line 44
    goto :goto_0

    .line 45
    :cond_2
    iget-object p2, p1, Lj$/util/stream/f1;->a:Lj$/util/stream/e1;

    .line 46
    .line 47
    if-nez p2, :cond_3

    .line 48
    .line 49
    iget-object p2, p1, Lj$/util/stream/f1;->b:Lj$/util/stream/s2;

    .line 50
    .line 51
    if-eqz p2, :cond_5

    .line 52
    .line 53
    :cond_3
    invoke-virtual {p1}, Lj$/util/stream/f1;->build()Lj$/util/stream/s2;

    .line 54
    .line 55
    .line 56
    move-result-object p1

    .line 57
    iget-object p2, p0, Lj$/util/stream/f1;->a:Lj$/util/stream/e1;

    .line 58
    .line 59
    if-eqz p2, :cond_4

    .line 60
    .line 61
    instance-of p2, p1, Lj$/util/stream/e1;

    .line 62
    .line 63
    if-eqz p2, :cond_4

    .line 64
    .line 65
    move-object p2, p1

    .line 66
    check-cast p2, Lj$/util/stream/c;

    .line 67
    .line 68
    invoke-virtual {p2}, Lj$/util/stream/c;->count()J

    .line 69
    .line 70
    .line 71
    move-result-wide v0

    .line 72
    const-wide/16 v2, 0x8

    .line 73
    .line 74
    cmp-long p2, v0, v2

    .line 75
    .line 76
    if-gez p2, :cond_4

    .line 77
    .line 78
    check-cast p1, Lj$/util/stream/o7;

    .line 79
    .line 80
    invoke-virtual {p1, p0}, Lj$/util/stream/o7;->forEach(Ljava/util/function/Consumer;)V

    .line 81
    .line 82
    .line 83
    goto :goto_0

    .line 84
    :cond_4
    sget-object p2, Lj$/util/stream/u7;->REFERENCE:Lj$/util/stream/u7;

    .line 85
    .line 86
    invoke-virtual {p0}, Lj$/util/stream/f1;->build()Lj$/util/stream/s2;

    .line 87
    .line 88
    .line 89
    move-result-object v0

    .line 90
    invoke-static {p2, v0, p1}, Lj$/util/stream/l4;->C(Lj$/util/stream/u7;Lj$/util/stream/s2;Lj$/util/stream/s2;)Lj$/util/stream/u2;

    .line 91
    .line 92
    .line 93
    move-result-object p1

    .line 94
    iput-object p1, p0, Lj$/util/stream/f1;->b:Lj$/util/stream/s2;

    .line 95
    .line 96
    :cond_5
    :goto_0
    return-object p0
.end method

.method public final applyAsInt(II)I
    .locals 1

    .line 1
    const/4 v0, 0x3

    .line 2
    iget-byte p0, p0, Lj$/util/stream/c1;->a:B

    .line 3
    .line 4
    if-eq p0, v0, :cond_1

    .line 5
    .line 6
    const/4 v0, 0x6

    .line 7
    if-eq p0, v0, :cond_0

    .line 8
    .line 9
    invoke-static {p1, p2}, Ljava/lang/Math;->max(II)I

    .line 10
    .line 11
    .line 12
    move-result p0

    .line 13
    goto :goto_0

    .line 14
    :cond_0
    add-int p0, p1, p2

    .line 15
    .line 16
    goto :goto_0

    .line 17
    :cond_1
    invoke-static {p1, p2}, Ljava/lang/Math;->min(II)I

    .line 18
    .line 19
    .line 20
    move-result p0

    .line 21
    :goto_0
    return p0
.end method

.method public final applyAsInt(Ljava/lang/Object;)I
    .locals 0

    check-cast p1, Ljava/lang/Integer;

    .line 22
    invoke-virtual {p1}, Ljava/lang/Integer;->intValue()I

    move-result p0

    return p0
.end method

.method public final applyAsLong(JJ)J
    .locals 1

    .line 1
    const/16 v0, 0x14

    .line 2
    .line 3
    iget-byte p0, p0, Lj$/util/stream/c1;->a:B

    .line 4
    .line 5
    if-eq p0, v0, :cond_1

    .line 6
    .line 7
    const/16 v0, 0x15

    .line 8
    .line 9
    if-eq p0, v0, :cond_0

    .line 10
    .line 11
    invoke-static {p1, p2, p3, p4}, Ljava/lang/Math;->min(JJ)J

    .line 12
    .line 13
    .line 14
    move-result-wide p0

    .line 15
    goto :goto_0

    .line 16
    :cond_0
    add-long/2addr p1, p3

    .line 17
    move-wide p0, p1

    .line 18
    goto :goto_0

    .line 19
    :cond_1
    invoke-static {p1, p2, p3, p4}, Ljava/lang/Math;->max(JJ)J

    .line 20
    .line 21
    .line 22
    move-result-wide p0

    .line 23
    :goto_0
    return-wide p0
.end method

.method public final applyAsLong(Ljava/lang/Object;)J
    .locals 0

    check-cast p1, Ljava/lang/Long;

    .line 24
    invoke-virtual {p1}, Ljava/lang/Long;->longValue()J

    move-result-wide p0

    return-wide p0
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

.method public final get()Ljava/lang/Object;
    .locals 1

    .line 1
    iget-byte p0, p0, Lj$/util/stream/c1;->a:B

    .line 2
    .line 3
    const/16 v0, 0x8

    .line 4
    .line 5
    if-eq p0, v0, :cond_0

    .line 6
    .line 7
    const/4 p0, 0x2

    .line 8
    new-array p0, p0, [J

    .line 9
    .line 10
    goto :goto_0

    .line 11
    :cond_0
    const/4 p0, 0x2

    .line 12
    new-array p0, p0, [J

    .line 13
    .line 14
    :goto_0
    return-object p0
.end method
