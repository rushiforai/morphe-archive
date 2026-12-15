.class public final Lj$/util/stream/z9;
.super Lj$/util/stream/ha;
.source "r8-map-id-e330091b53118fb9da5e1fbaad7d132a147a25dc83061139301129787340e069"

# interfaces
.implements Ljava/util/function/DoubleConsumer;
.implements Lj$/util/t0;


# instance fields
.field public e:D

.field public final synthetic f:B


# direct methods
.method public synthetic constructor <init>(Lj$/util/Spliterator;B)V
    .locals 0

    .line 1
    iput-byte p2, p0, Lj$/util/stream/z9;->f:B

    .line 2
    .line 3
    invoke-direct {p0, p1}, Lj$/util/stream/ha;-><init>(Lj$/util/Spliterator;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public synthetic constructor <init>(Lj$/util/Spliterator;Lj$/util/stream/ha;B)V
    .locals 0

    .line 7
    iput-byte p3, p0, Lj$/util/stream/z9;->f:B

    invoke-direct {p0, p1, p2}, Lj$/util/stream/ha;-><init>(Lj$/util/Spliterator;Lj$/util/stream/ha;)V

    return-void
.end method


# virtual methods
.method public final accept(D)V
    .locals 1

    .line 1
    iget v0, p0, Lj$/util/stream/ha;->d:I

    .line 2
    .line 3
    add-int/lit8 v0, v0, 0x1

    .line 4
    .line 5
    and-int/lit8 v0, v0, 0x3f

    .line 6
    .line 7
    iput v0, p0, Lj$/util/stream/ha;->d:I

    .line 8
    .line 9
    iput-wide p1, p0, Lj$/util/stream/z9;->e:D

    .line 10
    .line 11
    return-void
.end method

.method public final synthetic andThen(Ljava/util/function/DoubleConsumer;)Ljava/util/function/DoubleConsumer;
    .locals 0

    .line 1
    invoke-static {p0, p1}, Lj$/util/function/c;->a(Ljava/util/function/DoubleConsumer;Ljava/util/function/DoubleConsumer;)Lj$/util/function/d;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final b(Lj$/util/Spliterator;)Lj$/util/Spliterator;
    .locals 2

    .line 1
    iget-byte v0, p0, Lj$/util/stream/z9;->f:B

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    check-cast p1, Lj$/util/t0;

    .line 6
    .line 7
    new-instance v0, Lj$/util/stream/z9;

    .line 8
    .line 9
    const/4 v1, 0x1

    .line 10
    invoke-direct {v0, p1, p0, v1}, Lj$/util/stream/z9;-><init>(Lj$/util/Spliterator;Lj$/util/stream/ha;B)V

    .line 11
    .line 12
    .line 13
    goto :goto_0

    .line 14
    :cond_0
    check-cast p1, Lj$/util/t0;

    .line 15
    .line 16
    new-instance v0, Lj$/util/stream/z9;

    .line 17
    .line 18
    const/4 v1, 0x0

    .line 19
    invoke-direct {v0, p1, p0, v1}, Lj$/util/stream/z9;-><init>(Lj$/util/Spliterator;Lj$/util/stream/ha;B)V

    .line 20
    .line 21
    .line 22
    :goto_0
    return-object v0
.end method

.method public final bridge synthetic forEachRemaining(Ljava/lang/Object;)V
    .locals 0

    .line 9
    check-cast p1, Ljava/util/function/DoubleConsumer;

    invoke-virtual {p0, p1}, Lj$/util/stream/z9;->forEachRemaining(Ljava/util/function/DoubleConsumer;)V

    return-void
.end method

.method public final synthetic forEachRemaining(Ljava/util/function/Consumer;)V
    .locals 0

    .line 10
    invoke-static {p0, p1}, Lj$/com/android/tools/r8/c;->e(Lj$/util/t0;Ljava/util/function/Consumer;)V

    return-void
.end method

.method public final forEachRemaining(Ljava/util/function/DoubleConsumer;)V
    .locals 1

    .line 1
    :goto_0
    invoke-interface {p0, p1}, Lj$/util/t0;->tryAdvance(Ljava/util/function/DoubleConsumer;)Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    return-void

    .line 8
    :cond_0
    goto :goto_0
.end method

.method public final bridge synthetic tryAdvance(Ljava/lang/Object;)Z
    .locals 2

    iget-byte v0, p0, Lj$/util/stream/z9;->f:B

    const/4 v1, 0x1

    if-eq v0, v1, :cond_0

    .line 74
    check-cast p1, Ljava/util/function/DoubleConsumer;

    invoke-virtual {p0, p1}, Lj$/util/stream/z9;->tryAdvance(Ljava/util/function/DoubleConsumer;)Z

    move-result p0

    goto :goto_0

    .line 75
    :cond_0
    check-cast p1, Ljava/util/function/DoubleConsumer;

    invoke-virtual {p0, p1}, Lj$/util/stream/z9;->tryAdvance(Ljava/util/function/DoubleConsumer;)Z

    const/4 p0, 0x0

    :goto_0
    return p0
.end method

.method public final synthetic tryAdvance(Ljava/util/function/Consumer;)Z
    .locals 0

    .line 73
    invoke-static {p0, p1}, Lj$/com/android/tools/r8/c;->s(Lj$/util/t0;Ljava/util/function/Consumer;)Z

    move-result p0

    return p0
.end method

.method public final tryAdvance(Ljava/util/function/DoubleConsumer;)Z
    .locals 6

    .line 1
    iget-byte v0, p0, Lj$/util/stream/z9;->f:B

    .line 2
    .line 3
    iget-object v1, p0, Lj$/util/stream/ha;->a:Lj$/util/Spliterator;

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    const/4 v3, 0x0

    .line 7
    if-eqz v0, :cond_1

    .line 8
    .line 9
    iget-boolean p1, p0, Lj$/util/stream/ha;->c:Z

    .line 10
    .line 11
    if-eqz p1, :cond_0

    .line 12
    .line 13
    invoke-virtual {p0}, Lj$/util/stream/ha;->a()Z

    .line 14
    .line 15
    .line 16
    move-result p1

    .line 17
    if-eqz p1, :cond_0

    .line 18
    .line 19
    check-cast v1, Lj$/util/t0;

    .line 20
    .line 21
    invoke-interface {v1, p0}, Lj$/util/t0;->tryAdvance(Ljava/util/function/DoubleConsumer;)Z

    .line 22
    .line 23
    .line 24
    move-result p1

    .line 25
    if-eqz p1, :cond_0

    .line 26
    .line 27
    iget-wide p0, p0, Lj$/util/stream/z9;->e:D

    .line 28
    .line 29
    invoke-interface {v3, p0, p1}, Ljava/util/function/DoublePredicate;->test(D)Z

    .line 30
    .line 31
    .line 32
    throw v3

    .line 33
    :cond_0
    iput-boolean v2, p0, Lj$/util/stream/ha;->c:Z

    .line 34
    .line 35
    goto :goto_0

    .line 36
    :cond_1
    iget-boolean v0, p0, Lj$/util/stream/ha;->c:Z

    .line 37
    .line 38
    if-eqz v0, :cond_3

    .line 39
    .line 40
    iput-boolean v2, p0, Lj$/util/stream/ha;->c:Z

    .line 41
    .line 42
    check-cast v1, Lj$/util/t0;

    .line 43
    .line 44
    invoke-interface {v1, p0}, Lj$/util/t0;->tryAdvance(Ljava/util/function/DoubleConsumer;)Z

    .line 45
    .line 46
    .line 47
    move-result v2

    .line 48
    if-eqz v2, :cond_4

    .line 49
    .line 50
    invoke-virtual {p0}, Lj$/util/stream/ha;->a()Z

    .line 51
    .line 52
    .line 53
    move-result v0

    .line 54
    iget-wide v4, p0, Lj$/util/stream/z9;->e:D

    .line 55
    .line 56
    if-nez v0, :cond_2

    .line 57
    .line 58
    invoke-interface {p1, v4, v5}, Ljava/util/function/DoubleConsumer;->accept(D)V

    .line 59
    .line 60
    .line 61
    goto :goto_0

    .line 62
    :cond_2
    invoke-interface {v3, v4, v5}, Ljava/util/function/DoublePredicate;->test(D)Z

    .line 63
    .line 64
    .line 65
    throw v3

    .line 66
    :cond_3
    check-cast v1, Lj$/util/t0;

    .line 67
    .line 68
    invoke-interface {v1, p1}, Lj$/util/t0;->tryAdvance(Ljava/util/function/DoubleConsumer;)Z

    .line 69
    .line 70
    .line 71
    move-result v2

    .line 72
    :cond_4
    :goto_0
    return v2
.end method

.method public final bridge synthetic trySplit()Lj$/util/Spliterator;
    .locals 2

    iget-byte v0, p0, Lj$/util/stream/z9;->f:B

    const/4 v1, 0x1

    if-eq v0, v1, :cond_0

    invoke-super {p0}, Lj$/util/stream/ha;->trySplit()Lj$/util/Spliterator;

    move-result-object p0

    goto :goto_0

    .line 29
    :cond_0
    invoke-virtual {p0}, Lj$/util/stream/z9;->trySplit()Lj$/util/t0;

    move-result-object p0

    :goto_0
    return-object p0
.end method

.method public final bridge synthetic trySplit()Lj$/util/a1;
    .locals 1

    iget-byte v0, p0, Lj$/util/stream/z9;->f:B

    if-eqz v0, :cond_0

    .line 30
    invoke-virtual {p0}, Lj$/util/stream/z9;->trySplit()Lj$/util/t0;

    move-result-object p0

    goto :goto_0

    .line 31
    :cond_0
    invoke-virtual {p0}, Lj$/util/stream/ha;->trySplit()Lj$/util/Spliterator;

    move-result-object p0

    check-cast p0, Lj$/util/a1;

    :goto_0
    return-object p0
.end method

.method public final trySplit()Lj$/util/t0;
    .locals 1

    .line 1
    iget-byte v0, p0, Lj$/util/stream/z9;->f:B

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    iget-object v0, p0, Lj$/util/stream/ha;->b:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 6
    .line 7
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    if-eqz v0, :cond_0

    .line 12
    .line 13
    const/4 p0, 0x0

    .line 14
    goto :goto_0

    .line 15
    :cond_0
    invoke-super {p0}, Lj$/util/stream/ha;->trySplit()Lj$/util/Spliterator;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    check-cast p0, Lj$/util/t0;

    .line 20
    .line 21
    goto :goto_0

    .line 22
    :cond_1
    invoke-virtual {p0}, Lj$/util/stream/ha;->trySplit()Lj$/util/Spliterator;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    check-cast p0, Lj$/util/t0;

    .line 27
    .line 28
    :goto_0
    return-object p0
.end method
