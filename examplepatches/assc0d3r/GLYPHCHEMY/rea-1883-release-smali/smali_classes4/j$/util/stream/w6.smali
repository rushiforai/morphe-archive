.class public final Lj$/util/stream/w6;
.super Lj$/util/stream/y;
.source "r8-map-id-e330091b53118fb9da5e1fbaad7d132a147a25dc83061139301129787340e069"

# interfaces
.implements Lj$/util/stream/v9;


# instance fields
.field public final synthetic m:B


# direct methods
.method public synthetic constructor <init>(Lj$/util/stream/a;IB)V
    .locals 0

    .line 1
    iput-byte p3, p0, Lj$/util/stream/w6;->m:B

    .line 2
    .line 3
    const/4 p3, 0x0

    .line 4
    invoke-direct {p0, p1, p2, p3}, Lj$/util/stream/y;-><init>(Lj$/util/stream/a;IB)V

    .line 5
    .line 6
    .line 7
    return-void
.end method


# virtual methods
.method public final F(Lj$/util/stream/a;Lj$/util/Spliterator;Ljava/util/function/IntFunction;)Lj$/util/stream/s2;
    .locals 2

    .line 1
    const/4 v0, 0x1

    .line 2
    iget-byte v1, p0, Lj$/util/stream/w6;->m:B

    .line 3
    .line 4
    if-eqz v1, :cond_1

    .line 5
    .line 6
    if-eq v1, v0, :cond_0

    .line 7
    .line 8
    new-instance v0, Lj$/util/stream/x9;

    .line 9
    .line 10
    invoke-direct {v0, p0, p1, p2, p3}, Lj$/util/stream/x9;-><init>(Lj$/util/stream/a;Lj$/util/stream/a;Lj$/util/Spliterator;Ljava/util/function/IntFunction;)V

    .line 11
    .line 12
    .line 13
    invoke-virtual {v0}, Ljava/util/concurrent/ForkJoinTask;->invoke()Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    check-cast p0, Lj$/util/stream/s2;

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    new-instance v0, Lj$/util/stream/y9;

    .line 21
    .line 22
    invoke-direct {v0, p0, p1, p2, p3}, Lj$/util/stream/y9;-><init>(Lj$/util/stream/a;Lj$/util/stream/a;Lj$/util/Spliterator;Ljava/util/function/IntFunction;)V

    .line 23
    .line 24
    .line 25
    invoke-virtual {v0}, Ljava/util/concurrent/ForkJoinTask;->invoke()Ljava/lang/Object;

    .line 26
    .line 27
    .line 28
    move-result-object p0

    .line 29
    check-cast p0, Lj$/util/stream/s2;

    .line 30
    .line 31
    goto :goto_0

    .line 32
    :cond_1
    sget-object p0, Lj$/util/stream/t7;->SORTED:Lj$/util/stream/t7;

    .line 33
    .line 34
    iget v1, p1, Lj$/util/stream/a;->f:I

    .line 35
    .line 36
    invoke-virtual {p0, v1}, Lj$/util/stream/t7;->k(I)Z

    .line 37
    .line 38
    .line 39
    move-result p0

    .line 40
    if-eqz p0, :cond_2

    .line 41
    .line 42
    const/4 p0, 0x0

    .line 43
    invoke-virtual {p1, p2, p0, p3}, Lj$/util/stream/a;->m(Lj$/util/Spliterator;ZLjava/util/function/IntFunction;)Lj$/util/stream/s2;

    .line 44
    .line 45
    .line 46
    move-result-object p0

    .line 47
    goto :goto_0

    .line 48
    :cond_2
    invoke-virtual {p1, p2, v0, p3}, Lj$/util/stream/a;->m(Lj$/util/Spliterator;ZLjava/util/function/IntFunction;)Lj$/util/stream/s2;

    .line 49
    .line 50
    .line 51
    move-result-object p0

    .line 52
    check-cast p0, Lj$/util/stream/m2;

    .line 53
    .line 54
    invoke-interface {p0}, Lj$/util/stream/r2;->b()Ljava/lang/Object;

    .line 55
    .line 56
    .line 57
    move-result-object p0

    .line 58
    check-cast p0, [D

    .line 59
    .line 60
    invoke-static {p0}, Ljava/util/Arrays;->sort([D)V

    .line 61
    .line 62
    .line 63
    new-instance p1, Lj$/util/stream/f3;

    .line 64
    .line 65
    invoke-direct {p1, p0}, Lj$/util/stream/f3;-><init>([D)V

    .line 66
    .line 67
    .line 68
    move-object p0, p1

    .line 69
    :goto_0
    return-object p0
.end method

.method public final G(Lj$/util/stream/a;Lj$/util/Spliterator;)Lj$/util/Spliterator;
    .locals 3

    .line 1
    iget-byte v0, p0, Lj$/util/stream/w6;->m:B

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    if-eq v0, v1, :cond_2

    .line 5
    .line 6
    const/4 v1, 0x2

    .line 7
    if-eq v0, v1, :cond_0

    .line 8
    .line 9
    invoke-super {p0, p1, p2}, Lj$/util/stream/a;->G(Lj$/util/stream/a;Lj$/util/Spliterator;)Lj$/util/Spliterator;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    goto :goto_0

    .line 14
    :cond_0
    sget-object v0, Lj$/util/stream/t7;->ORDERED:Lj$/util/stream/t7;

    .line 15
    .line 16
    iget v1, p1, Lj$/util/stream/a;->f:I

    .line 17
    .line 18
    invoke-virtual {v0, v1}, Lj$/util/stream/t7;->k(I)Z

    .line 19
    .line 20
    .line 21
    move-result v0

    .line 22
    if-eqz v0, :cond_1

    .line 23
    .line 24
    new-instance v0, Lj$/util/stream/y2;

    .line 25
    .line 26
    const/16 v1, 0xe

    .line 27
    .line 28
    invoke-direct {v0, v1}, Lj$/util/stream/y2;-><init>(B)V

    .line 29
    .line 30
    .line 31
    invoke-virtual {p0, p1, p2, v0}, Lj$/util/stream/w6;->F(Lj$/util/stream/a;Lj$/util/Spliterator;Ljava/util/function/IntFunction;)Lj$/util/stream/s2;

    .line 32
    .line 33
    .line 34
    move-result-object p0

    .line 35
    invoke-interface {p0}, Lj$/util/stream/s2;->spliterator()Lj$/util/Spliterator;

    .line 36
    .line 37
    .line 38
    move-result-object p0

    .line 39
    goto :goto_0

    .line 40
    :cond_1
    new-instance p0, Lj$/util/stream/z9;

    .line 41
    .line 42
    invoke-virtual {p1, p2}, Lj$/util/stream/a;->O(Lj$/util/Spliterator;)Lj$/util/Spliterator;

    .line 43
    .line 44
    .line 45
    move-result-object p1

    .line 46
    check-cast p1, Lj$/util/t0;

    .line 47
    .line 48
    const/4 p2, 0x0

    .line 49
    invoke-direct {p0, p1, p2}, Lj$/util/stream/z9;-><init>(Lj$/util/Spliterator;B)V

    .line 50
    .line 51
    .line 52
    goto :goto_0

    .line 53
    :cond_2
    sget-object v0, Lj$/util/stream/t7;->ORDERED:Lj$/util/stream/t7;

    .line 54
    .line 55
    iget v2, p1, Lj$/util/stream/a;->f:I

    .line 56
    .line 57
    invoke-virtual {v0, v2}, Lj$/util/stream/t7;->k(I)Z

    .line 58
    .line 59
    .line 60
    move-result v0

    .line 61
    if-eqz v0, :cond_3

    .line 62
    .line 63
    new-instance v0, Lj$/util/stream/y2;

    .line 64
    .line 65
    const/16 v1, 0xd

    .line 66
    .line 67
    invoke-direct {v0, v1}, Lj$/util/stream/y2;-><init>(B)V

    .line 68
    .line 69
    .line 70
    invoke-virtual {p0, p1, p2, v0}, Lj$/util/stream/w6;->F(Lj$/util/stream/a;Lj$/util/Spliterator;Ljava/util/function/IntFunction;)Lj$/util/stream/s2;

    .line 71
    .line 72
    .line 73
    move-result-object p0

    .line 74
    invoke-interface {p0}, Lj$/util/stream/s2;->spliterator()Lj$/util/Spliterator;

    .line 75
    .line 76
    .line 77
    move-result-object p0

    .line 78
    goto :goto_0

    .line 79
    :cond_3
    new-instance p0, Lj$/util/stream/z9;

    .line 80
    .line 81
    invoke-virtual {p1, p2}, Lj$/util/stream/a;->O(Lj$/util/Spliterator;)Lj$/util/Spliterator;

    .line 82
    .line 83
    .line 84
    move-result-object p1

    .line 85
    check-cast p1, Lj$/util/t0;

    .line 86
    .line 87
    invoke-direct {p0, p1, v1}, Lj$/util/stream/z9;-><init>(Lj$/util/Spliterator;B)V

    .line 88
    .line 89
    .line 90
    :goto_0
    return-object p0
.end method

.method public final I(ILj$/util/stream/d6;)Lj$/util/stream/d6;
    .locals 0

    .line 1
    iget-byte p0, p0, Lj$/util/stream/w6;->m:B

    .line 2
    .line 3
    if-eqz p0, :cond_1

    .line 4
    .line 5
    const/4 p1, 0x1

    .line 6
    if-eq p0, p1, :cond_0

    .line 7
    .line 8
    new-instance p0, Lj$/util/stream/u9;

    .line 9
    .line 10
    invoke-direct {p0, p2}, Lj$/util/stream/w5;-><init>(Lj$/util/stream/d6;)V

    .line 11
    .line 12
    .line 13
    goto :goto_0

    .line 14
    :cond_0
    new-instance p0, Lj$/util/stream/t9;

    .line 15
    .line 16
    invoke-direct {p0, p2}, Lj$/util/stream/w5;-><init>(Lj$/util/stream/d6;)V

    .line 17
    .line 18
    .line 19
    const/4 p1, 0x1

    .line 20
    iput-boolean p1, p0, Lj$/util/stream/t9;->b:Z

    .line 21
    .line 22
    goto :goto_0

    .line 23
    :cond_1
    invoke-static {p2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 24
    .line 25
    .line 26
    sget-object p0, Lj$/util/stream/t7;->SORTED:Lj$/util/stream/t7;

    .line 27
    .line 28
    invoke-virtual {p0, p1}, Lj$/util/stream/t7;->k(I)Z

    .line 29
    .line 30
    .line 31
    move-result p0

    .line 32
    if-nez p0, :cond_3

    .line 33
    .line 34
    sget-object p0, Lj$/util/stream/t7;->SIZED:Lj$/util/stream/t7;

    .line 35
    .line 36
    invoke-virtual {p0, p1}, Lj$/util/stream/t7;->k(I)Z

    .line 37
    .line 38
    .line 39
    move-result p0

    .line 40
    if-eqz p0, :cond_2

    .line 41
    .line 42
    new-instance p0, Lj$/util/stream/b7;

    .line 43
    .line 44
    invoke-direct {p0, p2}, Lj$/util/stream/w5;-><init>(Lj$/util/stream/d6;)V

    .line 45
    .line 46
    .line 47
    goto :goto_0

    .line 48
    :cond_2
    new-instance p0, Lj$/util/stream/t6;

    .line 49
    .line 50
    invoke-direct {p0, p2}, Lj$/util/stream/w5;-><init>(Lj$/util/stream/d6;)V

    .line 51
    .line 52
    .line 53
    :goto_0
    move-object p2, p0

    .line 54
    :cond_3
    return-object p2
.end method

.method public final e(Lj$/util/stream/d6;Z)Lj$/util/stream/w9;
    .locals 0

    .line 1
    new-instance p0, Lj$/util/stream/u9;

    .line 2
    .line 3
    invoke-direct {p0, p1}, Lj$/util/stream/w5;-><init>(Lj$/util/stream/d6;)V

    .line 4
    .line 5
    .line 6
    return-object p0
.end method
